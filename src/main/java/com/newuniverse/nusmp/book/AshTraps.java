package com.newuniverse.nusmp.book;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.newuniverse.nusmp.blackclover.MagicType;
import com.newuniverse.nusmp.core.magic.profile.SafeCast;
import com.newuniverse.nusmp.heroweapon.weapon.kit.Foes;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests.Result;
import com.newuniverse.nusmp.labyrinth.mega.party.PartyService;
import com.newuniverse.nusmp.prop.AirPropKit;
import com.newuniverse.nusmp.prop.MagicPropEntity;
import com.newuniverse.nusmp.prop.MagicProps;
import com.newuniverse.nusmp.prop.PropKind;
import com.newuniverse.nusmp.skill.NUSkills;
import com.newuniverse.nusmp.vfx.SpellArts;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Why (owner): an ash trap is laid once and then works by itself. It waits up to five minutes wherever its page went since, and goes off when a foe steps on it, strikes it or hits it with a spell.
 * This list is the traps; the prop in the ground (ASH_1, variant {@link #PROP}) is only what is seen and struck, and is put back when its chunk was away. Never saved, gone with the owner's logout
 * or dimension change. Never a foe: the owner, their team, party, pets and summons ({@link #foe}).
 * Cost: every {@link #EVERY} ticks one small box per trap in a loaded chunk (the counter trap two), at most {@link AshTrapRules#SERVER_CAP} traps; nothing at all while none lies.
 */
public final class AshTraps {
    private AshTraps() {}

    /** The prop's variant (0 to 2 belong to prop.AshProps). */
    public static final int PROP = 3;
    private static final int EVERY = 5;

    /** What a trap does. {@code by}: who set it off (null when only a spell flew in), {@code count}: how many charges went off. */
    @FunctionalInterface public interface Blast { void go(ServerPlayer owner, ManasSkillInstance inst, Vec3 at, LivingEntity by, int count); }

    /** {@code swallow}: the radius in which shots are taken out of the air (0 = none); {@code charges}: how often it goes off. */
    public record Kind(String name, float scale, double trigger, double swallow, int charges, Blast blast) {}

    private static final class Trap {
        UUID owner;
        ResourceKey<Level> dim;
        Vec3 at;
        Kind kind;
        GrimoireBook book;
        ManasSkillInstance inst;
        SpellArts.Cast art;
        long until, quiet;
        int charges, swallowed;
        boolean struck;
        LivingEntity by;
        MagicPropEntity prop;
    }

    private static final List<Trap> TRAPS = new ArrayList<>();       // the oldest first

    private static final ModConfigSpec SPEC;
    private static final ModConfigSpec.BooleanValue ENABLED;
    private static final ModConfigSpec.IntValue LIFE, PER_PLAYER, CAP;
    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.push("ashTraps");
        ENABLED = b.comment("Ash traps wait by themselves until a foe sets them off. false = the old way: 5 to 30 seconds, tied to the cast.").define("waiting", true);
        LIFE = b.comment("Seconds a trap waits.").defineInRange("seconds", AshTrapRules.LIFE_SECONDS, 5, 3600);
        PER_PLAYER = b.comment("Traps one player can have; one more replaces the oldest.").defineInRange("perPlayer", AshTrapRules.PER_PLAYER, 1, 16);
        CAP = b.comment("Traps on the whole server.").defineInRange("serverCap", AshTrapRules.SERVER_CAP, 1, 1000);
        b.pop();
        SPEC = b.build();
    }

    private static <T> T read(ModConfigSpec.ConfigValue<T> v) {
        try { return v.get(); } catch (IllegalStateException notLoaded) { return v.getDefault(); }
    }

    public static boolean on() { return read(ENABLED); }

    /** How long a trap waits, in ticks. */
    static int life() { return read(LIFE) * 20; }

    public static void init(ModContainer container) {
        container.registerConfig(ModConfig.Type.SERVER, SPEC, "anime_multiverse/ash-traps-server.toml");
        NeoForge.EVENT_BUS.addListener(AshTraps::tick);
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> { if (e.getEntity() instanceof ServerPlayer p) forget(p); });
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerChangedDimensionEvent e) -> { if (e.getEntity() instanceof ServerPlayer p) forget(p); });
        NeoForge.EVENT_BUS.addListener((ServerStoppingEvent e) -> TRAPS.clear());
        SelfTests.register("ashtrap.waiting", AshTraps::selfTest);
    }

    // ---------------------------------------------------------------- laying
    /** Lays a trap; false (and a word to the caster) when the server is full. */
    public static boolean lay(GrimoireBook book, ManasSkillInstance inst, ServerPlayer p, Vec3 at, Kind kind) {
        List<Trap> mine = of(p.getUUID());
        for (int k = AshTrapRules.makeRoom(mine.size(), read(PER_PLAYER)); k > 0; k--) remove(mine.remove(0));
        if (TRAPS.size() >= read(CAP)) {
            if (mine.isEmpty()) { GrimoireBook.fail(p, "Too many ash traps lie in this world already."); return false; }
            remove(mine.remove(0));
        }
        Trap t = new Trap();
        t.owner = p.getUUID();
        t.dim = p.level().dimension();
        t.at = at;
        t.kind = kind;
        t.book = book;
        t.inst = inst;
        t.art = SpellArts.now();
        t.until = p.server.overworld().getGameTime() + life();
        t.charges = kind.charges();
        TRAPS.add(t);
        show(t, p.serverLevel(), p);
        try {
            p.displayClientMessage(Component.translatableWithFallback("anime_multiverse.ash_trap.laid", "%1$s waits (%2$s of %3$s).", kind.name(), mine.size() + 1, read(PER_PLAYER)).withStyle(ChatFormatting.GRAY), true);
        } catch (NullPointerException noConnection) { /* a stand-in player: the trap lies anyway */ }
        return true;
    }

    private static List<Trap> of(UUID owner) {
        List<Trap> out = new ArrayList<>();
        for (Trap t : TRAPS) if (t.owner.equals(owner)) out.add(t);
        return out;
    }

    private static void show(Trap t, ServerLevel sl, ServerPlayer p) {
        int left = (int) Math.max(20, t.until - sl.getServer().overworld().getGameTime() + 40);
        t.prop = MagicProps.spawn(sl, PropKind.ASH_1, t.at, 0f, t.kind.scale(), left, AirPropKit.pack(PROP, 0, 0), p);
        if (t.prop != null) t.prop.setHittable(1f);
    }

    private static void remove(Trap t) {
        TRAPS.remove(t);
        if (t.prop != null && !t.prop.isRemoved()) t.prop.expire();
    }

    /** Logout, dimension change: the traps go, and so do the ones Revelation of the Cowardly holds ready. */
    static void forget(ServerPlayer p) {
        for (Trap t : of(p.getUUID())) remove(t);
        GrimoireBook ash = on() ? NUSkills.bookFor(MagicType.ASH) : null;
        if (ash != null) SkillAPI.getSkillsFrom(p).getSkill(ash.getRegistryName()).ifPresent(i -> {
            if (i.getOrCreateTag().getInt("AshTraps") > 0) { i.getOrCreateTag().putInt("AshTraps", 0); i.markDirty(); }
        });
    }

    // ---------------------------------------------------------------- what sets one off
    /** Whom a trap of {@code p} may harm: the hero weapons' rule, and nobody of the same dungeon party. */
    public static boolean foe(ServerPlayer p, LivingEntity e) {
        if (!Foes.isFoe(p, e)) return false;
        if (!(e instanceof ServerPlayer o)) return true;
        Integer party = PartyService.assigned(p);
        return party == null || !party.equals(PartyService.assigned(o));
    }

    private static ServerPlayer owner(Trap t, ServerLevel sl) { return sl.getServer().getPlayerList().getPlayer(t.owner); }

    private static void strike(Trap t, LivingEntity by) {
        t.struck = true;                                             // it goes off at the next look, never inside the spell that struck it
        t.by = by;
    }

    /** The prop was hit (a blow, an arrow, a flying spell, an explosion). */
    public static void hit(MagicPropEntity prop, LivingEntity by) {
        if (by == null || !(prop.level() instanceof ServerLevel sl)) return;
        for (Trap t : TRAPS) if (t.prop == prop) {
            ServerPlayer p = owner(t, sl);
            if (p != null && foe(p, by)) strike(t, by);
            return;
        }
    }

    /** A bolt of {@code by} flies from a to b: 0 = nothing in its way, 1 = it bursts on a trap, 2 = a counter trap swallowed it. */
    static int bolt(ServerLevel sl, Vec3 a, Vec3 b, ServerPlayer by) {
        for (Trap t : TRAPS) {
            double r = Math.max(1.0, t.kind.swallow());
            if (t.dim != sl.dimension() || t.charges <= t.swallowed || near(t, a, b) > r * r) continue;
            ServerPlayer p = owner(t, sl);
            if (p == null || !foe(p, by)) continue;
            if (t.kind.swallow() > 0) { t.swallowed++; return 2; }
            strike(t, by);
            return 1;
        }
        return 0;
    }

    /** A beam of {@code by}. */
    static void beam(ServerPlayer by, Vec3 a, Vec3 b, double width) {
        if (TRAPS.isEmpty()) return;
        double w = width + 0.7;
        for (Trap t : TRAPS) if (t.dim == by.level().dimension() && near(t, a, b) <= w * w) spell(t, by);
    }

    /** A spell of {@code by} that covers a place. */
    static void area(ServerPlayer by, Vec3 c, double r) {
        if (TRAPS.isEmpty()) return;
        for (Trap t : TRAPS) if (t.dim == by.level().dimension() && AshTrapRules.covers(t.at.distanceTo(c), c.distanceTo(by.position()), r)) spell(t, by);
    }

    private static void spell(Trap t, ServerPlayer by) {
        ServerPlayer p = owner(t, by.serverLevel());
        if (p != null && foe(p, by)) strike(t, by);
    }

    private static double near(Trap t, Vec3 a, Vec3 b) { return AshTrapRules.toSegmentSqr(t.at.x, t.at.y + 0.3, t.at.z, a.x, a.y, a.z, b.x, b.y, b.z); }

    // ---------------------------------------------------------------- the clock
    private static void tick(ServerTickEvent.Post e) {
        if (TRAPS.isEmpty() || e.getServer().getTickCount() % EVERY != 0) return;
        for (Trap t : new ArrayList<>(TRAPS)) if (TRAPS.contains(t) && !SafeCast.tick("ash-trap", () -> look(e.getServer(), t))) remove(t);
    }

    private static void look(MinecraftServer server, Trap t) {
        ServerPlayer p = server.getPlayerList().getPlayer(t.owner);
        ServerLevel sl = server.getLevel(t.dim);
        long now = server.overworld().getGameTime();
        if (p == null || sl == null || p.level() != sl || now >= t.until) { remove(t); return; }
        if (!p.isAlive() || !sl.isLoaded(BlockPos.containing(t.at))) return;
        if (t.prop == null || t.prop.isRemoved()) show(t, sl, p);
        LivingEntity by = t.struck ? t.by : null;
        boolean set = t.struck;
        t.struck = false;
        t.by = null;
        if (!set && now >= t.quiet) {
            double r = t.kind.trigger();
            var near = sl.getEntitiesOfClass(LivingEntity.class, new AABB(t.at, t.at).inflate(r), x -> x.distanceToSqr(t.at) <= r * r && foe(p, x));
            if (!near.isEmpty()) { by = near.get(0); set = true; }
        }
        int spells = t.swallowed;
        t.swallowed = 0;
        if (t.kind.swallow() > 0) for (Projectile pr : sl.getEntitiesOfClass(Projectile.class, new AABB(t.at, t.at).inflate(t.kind.swallow()))) {
            if (spells >= t.charges) break;
            if (pr.getOwner() == p || pr.getOwner() instanceof LivingEntity o && !foe(p, o)) continue;
            pr.discard();
            spells++;
        }
        int n = AshTrapRules.spent(t.charges, spells, set);
        if (n > 0) spring(t, p, by, n, now);
    }

    private static void spring(Trap t, ServerPlayer p, LivingEntity by, int n, long now) {
        t.charges -= n;
        t.quiet = now + 20;                                          // one step is one charge, not four a second
        if (t.charges <= 0) {
            TRAPS.remove(t);
            if (t.prop != null) AirPropKit.setState(t.prop, AirPropKit.ACT);      // the branches rise; the prop ends itself (AshProps)
        }
        ManasSkillInstance i = SkillAPI.getSkillsFrom(p).getSkill(t.book.getRegistryName()).orElse(t.inst);
        Runnable blast = () -> t.kind.blast().go(p, i, t.at, by, n);
        if (t.art == null) blast.run(); else SpellArts.during(t.art, () -> { blast.run(); return true; });
    }

    // ---------------------------------------------------------------- admin: /multiverse ashtraps list | clear <player> | age <player> <seconds left>
    public static LiteralArgumentBuilder<CommandSourceStack> node() {
        return Commands.literal("ashtraps").requires(s -> s.hasPermission(2))
                .then(Commands.literal("list").executes(ctx -> {
                    long now = ctx.getSource().getServer().overworld().getGameTime();
                    ctx.getSource().sendSuccess(() -> Component.literal(TRAPS.size() + " of " + read(CAP) + " ash traps"), false);
                    for (Trap t : TRAPS) ctx.getSource().sendSuccess(() -> Component.literal(t.owner + ": " + t.kind.name() + " at " + BlockPos.containing(t.at).toShortString() + " in " + t.dim.location()
                            + ", " + t.charges + " left, " + (t.until - now) / 20 + " s"), false);
                    return TRAPS.size();
                }))
                .then(Commands.literal("clear").then(Commands.argument("player", EntityArgument.player()).executes(ctx -> {
                    forget(EntityArgument.getPlayer(ctx, "player"));
                    ctx.getSource().sendSuccess(() -> Component.literal("Ash traps cleared."), true);
                    return 1;
                })))
                .then(Commands.literal("age").then(Commands.argument("player", EntityArgument.player()).then(Commands.argument("seconds", IntegerArgumentType.integer(0, 3600)).executes(ctx -> {
                    List<Trap> mine = of(EntityArgument.getPlayer(ctx, "player").getUUID());
                    for (Trap t : mine) t.until = ctx.getSource().getServer().overworld().getGameTime() + IntegerArgumentType.getInteger(ctx, "seconds") * 20L;
                    ctx.getSource().sendSuccess(() -> Component.literal(mine.size() + " traps aged."), true);
                    return mine.size();
                }))));
    }

    // ---------------------------------------------------------------- self-test
    private static Result selfTest(MinecraftServer server) {
        ServerPlayer fp = SelfTests.player(server.overworld(), "ash_traps", 0.5, 100, 0.5);
        GrimoireBook ash = NUSkills.bookFor(MagicType.ASH);
        int[] went = {0};
        Kind k = new Kind("Test Trap", 1f, 1, 0, 1, (p, i, at, by, n) -> went[0] += n);
        try {
            if (!on()) return Result.fail("waiting traps are off by default");
            if (foe(fp, fp)) return Result.fail("the owner is a foe of their own trap");
            for (int n = 0; n < 4; n++) if (!lay(ash, ash.createDefaultInstance(), fp, new Vec3(n, 100, 0), k)) return Result.fail("trap " + n + " was refused");
            List<Trap> mine = of(fp.getUUID());
            if (mine.size() != 3 || mine.get(0).at.x != 1) return Result.fail("a fourth trap does not replace the oldest: " + mine.size());
            Trap t = mine.get(0);
            if (t.prop == null || !t.prop.isPickable()) return Result.fail("the trap cannot be struck");
            spring(t, fp, null, 1, 0);
            if (went[0] != 1 || of(fp.getUUID()).size() != 2) return Result.fail("a sprung trap did not go off once and leave");
            forget(fp);
            if (!of(fp.getUUID()).isEmpty()) return Result.fail("logout leaves traps behind");
        } finally {
            for (Trap t : of(fp.getUUID())) remove(t);
        }
        return Result.ok("three per player, the oldest replaced, sprung once, gone with the owner");
    }
}
