package com.newuniverse.nusmp.modeladder;

import com.newuniverse.nusmp.NUGameRules;
import com.newuniverse.nusmp.skill.SkillAcquire;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.ModConfigSpec;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.newuniverse.nusmp.balance.BalanceLaw;
import com.newuniverse.nusmp.hall.HallServer;
import com.newuniverse.nusmp.quests.NusmpEvents;
import com.newuniverse.nusmp.skill.SummonerSkill;
import io.github.manasmods.tensura.registry.attribute.TensuraAttributes;
import io.github.manasmods.tensura.storage.TensuraStorages;
import io.github.manasmods.tensura.util.EnergyHelper;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Why: ties {@link LadderRules} to the game (docs/mode_ladder.md). Per player, keyed by UUID, saved in the player's persisted data (survives death and logout; an old save has no entry = Normal).
 * SERVER ONLY, no client class. With {@code modeLadder.enabled = false} every hook does nothing and the growth modifier is taken off: the old game.
 * <ul>
 *   <li>once a second per player: the EP growth modifier on Tensura's MAGICULE_GAIN and AURA_GAIN (never cuts EP; never multiplies with the Summoner's Hell Mode modifier);</li>
 *   <li>damage (HIGH priority, before the mod's ceiling at LOWEST): a non-player foe hitting the player x taken, the player's own hit on a non-player foe x dealt; PvP untouched;</li>
 *   <li>a kill by the player: bar points (the Summoner's Hell point rule), the trial seal for a strong boss, and a chance of the stackable drops twice;</li>
 *   <li>respawn: Weakness and Slowness for the step's seconds.</li>
 * </ul>
 * Worst case: per player per second two attribute reads/writes; per hit one map read; per kill one EP read and at most one copy of the drop list (stackable items only); no world scan, no packet.
 */
public final class ModeLadder {
    private ModeLadder() {}

    private static final String KEY = "anime_multiverse_mode_ladder";
    private static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "mode_ladder");
    private static final ResourceLocation HELL_ID = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "hell_mode");
    private static final Map<UUID, LadderRules.State> CACHE = new ConcurrentHashMap<>();

    public static void init(ModContainer container) {
        container.registerConfig(ModConfig.Type.SERVER, ModeLadderConfig.SPEC, "anime_multiverse/mode-ladder-server.toml");
        var bus = NeoForge.EVENT_BUS;
        bus.addListener(ModeLadder::onPlayerTick);
        bus.addListener(EventPriority.HIGH, ModeLadder::onDamage);
        bus.addListener(ModeLadder::onDeath);
        bus.addListener(ModeLadder::onDrops);
        bus.addListener(ModeLadder::onRespawn);
        bus.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> { CACHE.remove(e.getEntity().getUUID()); EARNED.remove(e.getEntity().getUUID()); });
        bus.addListener(ModeLadder::onCommands);
        ModeLadderSelfTests.register();
    }

    // ------------------------------------------------------------------ state

    public static LadderRules.State state(ServerPlayer p) { return CACHE.computeIfAbsent(p.getUUID(), u -> read(p)); }

    private static LadderRules.State read(ServerPlayer p) {
        CompoundTag t = p.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG).getCompound(KEY);
        if (t.isEmpty()) return LadderRules.State.FRESH;
        int step = LadderRules.as(t.getInt("step"), ModeLadderConfig.three());
        return new LadderRules.State(step, t.getInt("level"), t.getDouble("points"), t.getBoolean("seal"), t.getLong("lastDown"), t.contains("since") ? t.getInt("from") : step, t.getLong("since"));
    }

    static void save(ServerPlayer p, LadderRules.State s) {
        LadderRules.State old = state(p);
        CACHE.put(p.getUUID(), s);
        CompoundTag root = p.getPersistentData(), all = root.getCompound(Player.PERSISTED_NBT_TAG), t = new CompoundTag();
        t.putInt("step", s.step()); t.putInt("level", s.level()); t.putDouble("points", s.points()); t.putBoolean("seal", s.seal()); t.putLong("lastDown", s.lastDown()); t.putInt("from", s.from()); t.putLong("since", s.since());
        all.put(KEY, t); root.put(Player.PERSISTED_NBT_TAG, all);
        if (s.step() != old.step()) {
            if (s.step() > LadderRules.NORMAL) NusmpEvents.fireOnce(p, "mode.entered", LadderRules.name(s.step()).toLowerCase(Locale.ROOT));
            refresh(p);
        }
    }

    private static boolean on(Level l) { return ModeLadderConfig.enabled() && NUGameRules.modes(l); }

    // ------------------------------------------------------------------ where a player starts, and which skills push them up
    /** Every five seconds: a player without an entry gets the difficulty of the game rule animeMultiverseStartMode; one who holds a skill of a higher difficulty is moved there. At most ~45 map reads. */
    private static void place(ServerPlayer p) {
        if (!on(p.level()) || !ModeLadderConfig.three() || p instanceof net.neoforged.neoforge.common.util.FakePlayer) return;
        long now = System.currentTimeMillis();
        LadderRules.State s = state(p);
        if (p.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG).getCompound(KEY).isEmpty()) {
            int rule = NUGameRules.startMode(p.level()), pick = START[rule >= START.length ? p.getRandom().nextInt(START.length) : Math.max(0, rule)];
            if (LadderRules.height(pick) > ModeLadderConfig.maxStep()) pick = LadderRules.NORMAL;
            save(p, pick == LadderRules.NORMAL ? s : LadderRules.enter(s, pick, now));
            s = state(p);
            p.sendSystemMessage(entered(s, "Your difficulty: "));
        }
        int to = wanted(p, s.step());
        if (to == s.step()) return;
        save(p, LadderRules.enter(s, to, now));
        p.sendSystemMessage(entered(state(p), "The skill you carry is too strong for " + LadderRules.name(s.step()) + ". You are on "));
    }

    private static final int[] START = {LadderRules.NORMAL, LadderRules.EXTRA, LadderRules.HELL, LadderRules.HEAVEN};

    /** The difficulty a player at {@code step} belongs to with the skills they hold. */
    static int wanted(ServerPlayer p, int step) {
        if (!ModeLadderConfig.three() || !NUGameRules.modeSkillPush(p.level()) || LadderRules.height(step) >= LadderRules.TOP) return step;
        return LadderRules.pushed(step, holds(p, ModeLadderConfig.EXTRA), holds(p, ModeLadderConfig.HELL), holds(p, ModeLadderConfig.HEAVEN), ModeLadderConfig.maxStep());
    }

    private static boolean holds(ServerPlayer p, ModConfigSpec.ConfigValue<List<? extends String>> list) {
        var skills = SkillAPI.getSkillsFrom(p);
        for (String path : ModeLadderConfig.list(list)) {
            ResourceLocation id = ResourceLocation.tryBuild("anime_multiverse", path);
            if (id != null && skills.getSkill(id).filter(i -> !i.getOrCreateTag().getBoolean(SkillAcquire.LENT)).isPresent() && NUGameRules.skillOn(p.level(), id)) return true;
        }
        return false;
    }

    private static Component entered(LadderRules.State s, String before) {
        return Component.literal(before + describe(s) + ". /multiverse mode shows this again.").withStyle(ChatFormatting.GOLD);
    }

    /** "Trial passed", with one word to click for each difficulty that is open now. */
    private static Component climbLine(LadderRules.State s) {
        MutableComponent line = Component.literal("Trial passed. Click to go on: ").withStyle(ChatFormatting.GOLD);
        boolean three = ModeLadderConfig.three(), choice = three && s.step() == LadderRules.EXTRA;
        for (int heaven = 0; heaven < (choice ? 2 : 1); heaven++) {
            int to = LadderRules.above(s.step(), three, heaven == 1);
            LadderRules.State then = new LadderRules.State(to, 1, 0, false, 0);
            String cmd = "/multiverse mode climb" + (choice ? heaven == 1 ? " heaven" : " hell" : "");
            line.append(Component.literal("[" + LadderRules.name(to) + "] ").withStyle(st -> st.withColor(to == LadderRules.HELL ? ChatFormatting.RED : ChatFormatting.AQUA).withBold(true)
                    .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, cmd)).withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal(describe(then))))));
        }
        return line;
    }

    // ------------------------------------------------------------------ the hall with the four difficulties
    /** Players who just earned the next difficulty: the hall opens for them once the fight is over. */
    private static final java.util.Set<UUID> EARNED = ConcurrentHashMap.newKeySet();

    /** Five seconds without a blow given or taken, and nothing else open. */
    private static boolean calm(ServerPlayer p) {
        return p.isAlive() && p.tickCount - p.getLastHurtByMobTimestamp() > 100 && p.tickCount - p.getLastHurtMobTimestamp() > 100 && p.containerMenu == p.inventoryMenu && !HallServer.busy(p);
    }

    private static String door(ServerPlayer p, int to) {
        LadderRules.State s = state(p);
        String d = LadderRules.door(s, to, ModeLadderConfig.maxStep(), System.currentTimeMillis());
        return d.equals("open") && LadderRules.height(to) < LadderRules.height(s.step()) && wanted(p, to) != to ? "skill" : d;
    }

    private static void hall(ServerPlayer p) {
        if (!ModeLadderConfig.hall() || !ModeLadderConfig.three() || !on(p.level())) return;
        List<String> doors = new ArrayList<>();
        for (int to : LadderRules.DOORS) doors.add(door(p, to));
        HallServer.modes(p, doors, false);
    }

    /** The choice made in the hall, by the rules of {@code /multiverse mode climb} and {@code down}. */
    public static boolean fromHall(ServerPlayer p, String step) {
        int to = LadderRules.parse(step);
        if (to < 0 || !ModeLadderConfig.three() || !on(p.level()) || !door(p, to).equals("open")) return false;
        CommandSourceStack src = p.createCommandSourceStack();
        return (LadderRules.height(to) > LadderRules.height(state(p).step()) ? climb(src, p, to == LadderRules.HEAVEN) : down(src, p)) == 1;
    }

    // ------------------------------------------------------------------ growth

    private static void onPlayerTick(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || p.tickCount % 20 != 0) return;
        if (p.tickCount % 100 == 0) place(p);
        if (EARNED.contains(p.getUUID()) && calm(p)) { EARNED.remove(p.getUUID()); if (state(p).seal()) hall(p); }
        refresh(p);
    }

    /** Sets the ladder's growth modifier (0 = none). */
    static void refresh(ServerPlayer p) {
        double ladder = on(p.level()) ? LadderRules.growth(state(p)) : 1;
        put(p, TensuraAttributes.MAGICULE_GAIN, ladder);
        put(p, TensuraAttributes.AURA_GAIN, ladder);
    }

    private static void put(LivingEntity e, Holder<Attribute> a, double ladder) {
        AttributeInstance i = e.getAttribute(a);
        if (i == null) return;
        AttributeModifier hell = i.getModifier(HELL_ID);
        double f = LadderRules.modifier(ladder, hell != null, hell == null ? 0 : 1 + hell.amount());
        AttributeModifier had = i.getModifier(ID);
        if (had == null ? f == 0 : had.amount() == f) return;
        i.removeModifier(ID);
        if (f != 0) i.addTransientModifier(new AttributeModifier(ID, f, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    }

    // ------------------------------------------------------------------ fights

    private static boolean playerOwned(Entity e) {
        var d = e.getPersistentData();
        return d.hasUUID(SummonerSkill.OWNER_KEY) || d.hasUUID("nusmp_relic_owner");
    }

    private static void onDamage(LivingIncomingDamageEvent e) {
        if (e.getEntity().level().isClientSide || !on(e.getEntity().level())) return;
        Entity by = e.getSource().getEntity();
        if (e.getEntity() instanceof ServerPlayer p) {
            if (by instanceof LivingEntity foe && !(foe instanceof Player) && !playerOwned(foe)) e.setAmount((float) (e.getAmount() * LadderRules.taken(state(p), System.currentTimeMillis())));
        } else if (by instanceof ServerPlayer p && !(e.getEntity() instanceof Player) && !playerOwned(e.getEntity())) {
            e.setAmount((float) (e.getAmount() * LadderRules.dealt(state(p), System.currentTimeMillis())));
        }
    }

    private static boolean countable(LivingEntity dead) {
        if (dead instanceof Player || playerOwned(dead)) return false;
        try {
            var ex = TensuraStorages.getExistenceFrom(dead);
            if (ex != null && ex.getSpawnType() == MobSpawnType.SPAWNER) return false;
        } catch (RuntimeException ignored) { /* a creature without an existence counts */ }
        return true;
    }

    private static void onDeath(LivingDeathEvent e) {
        if (!on(e.getEntity().level()) || !(e.getSource().getEntity() instanceof ServerPlayer p) || e.getEntity() == p || !countable(e.getEntity())) return;
        LivingEntity dead = e.getEntity();
        LadderRules.State s = state(p);
        double foe = EnergyHelper.getMaxEP(dead), own = EnergyHelper.getMaxEP(p);
        boolean boss = BalanceLaw.isBoss(dead);
        LadderRules.State n = LadderRules.add(s, com.newuniverse.nusmp.skill.summon.hell.HellRules.points(foe, own, boss));
        if (LadderRules.earnsSeal(n, boss, foe, own)) {
            n = n.sealed(true);
            p.sendSystemMessage(climbLine(n));
            EARNED.add(p.getUUID());
        }
        if (!n.equals(s)) save(p, n);
        if (n.step() == LadderRules.HELL && n.level() > s.level()) {
            p.displayClientMessage(Component.literal("Hell: level " + n.level()), true);
            if (n.level() >= com.newuniverse.nusmp.skill.summon.hell.HellRules.CLEAR) NusmpEvents.fireOnce(p, "mode.hell_level", "100");
        }
    }

    private static void onDrops(LivingDropsEvent e) {
        if (!on(e.getEntity().level()) || !(e.getSource().getEntity() instanceof ServerPlayer p) || !countable(e.getEntity())) return;
        double chance = LadderRules.dropChance(state(p).step());
        if (chance <= 0 || p.getRandom().nextDouble() >= chance) return;
        List<ItemEntity> extra = new ArrayList<>();
        for (ItemEntity it : e.getDrops()) {
            ItemStack st = it.getItem();
            if (st.isEmpty() || st.getMaxStackSize() <= 1) continue;   // never copy gear, relics or other one-of-a-kind items
            extra.add(new ItemEntity(it.level(), it.getX(), it.getY(), it.getZ(), st.copy()));
        }
        e.getDrops().addAll(extra);
    }

    private static void onRespawn(PlayerEvent.PlayerRespawnEvent e) {
        if (e.isEndConquered() || !(e.getEntity() instanceof ServerPlayer p) || !on(p.level())) return;
        LadderRules.State was = state(p), now = LadderRules.death(was);
        if (!now.equals(was)) {
            save(p, now);
            p.sendSystemMessage(Component.literal("Heaven takes its price: half of your progress to the next blessing is gone.").withStyle(ChatFormatting.YELLOW));
        }
        int ticks = LadderRules.weakSeconds(state(p).step()) * 20;
        if (ticks <= 0) return;
        p.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, ticks, 0));
        p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ticks, 0));
    }

    // ------------------------------------------------------------------ commands

    private static void onCommands(RegisterCommandsEvent e) {
        LiteralArgumentBuilder<CommandSourceStack> mode = Commands.literal("mode")
                .executes(c -> info(c.getSource(), c.getSource().getPlayerOrException()))
                .then(Commands.literal("climb").executes(c -> climb(c.getSource(), c.getSource().getPlayerOrException(), null))
                        .then(Commands.literal("hell").executes(c -> climb(c.getSource(), c.getSource().getPlayerOrException(), false)))
                        .then(Commands.literal("heaven").executes(c -> climb(c.getSource(), c.getSource().getPlayerOrException(), true))))
                .then(Commands.literal("down").executes(c -> down(c.getSource(), c.getSource().getPlayerOrException())))
                .then(Commands.literal("get").requires(s -> s.hasPermission(2))
                        .then(Commands.argument("player", EntityArgument.player()).executes(c -> info(c.getSource(), EntityArgument.getPlayer(c, "player")))))
                .then(Commands.literal("set").requires(s -> s.hasPermission(2))
                        .then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.argument("step", StringArgumentType.word())
                                        .suggests((c, b) -> { for (int i = 0; i <= LadderRules.HEAVEN; i++) if (LadderRules.as(i, ModeLadderConfig.three()) == i) b.suggest(LadderRules.name(i).toLowerCase(Locale.ROOT)); return b.buildFuture(); })
                                        .executes(c -> set(c.getSource(), EntityArgument.getPlayer(c, "player"), StringArgumentType.getString(c, "step"))))))
                .then(Commands.literal("reset").requires(s -> s.hasPermission(2))
                        .then(Commands.argument("player", EntityArgument.player()).executes(c -> reset(c.getSource(), EntityArgument.getPlayer(c, "player")))))
                .then(Commands.literal("seal").requires(s -> s.hasPermission(2))
                        .then(Commands.argument("player", EntityArgument.player()).executes(c -> seal(c.getSource(), EntityArgument.getPlayer(c, "player")))));
        e.getDispatcher().register(Commands.literal("multiverse").then(mode));
    }

    private static boolean off(CommandSourceStack src) {
        if (on(src.getLevel())) return false;
        src.sendFailure(Component.literal("The mode ladder is off on this server (game rule animeMultiverseModes, setting modeLadder.enabled)."));
        return true;
    }

    static String describe(LadderRules.State s) {
        String bar = s.step() == LadderRules.NORMAL ? "" : s.step() == LadderRules.HELL ? ", level " + s.level() + " (" + Math.round(LadderRules.part(s) * 100) + "% to the next)"
                : ", bar " + Math.round(LadderRules.part(s) * 100) + "%";
        boolean three = ModeLadderConfig.three();
        int up = LadderRules.above(s.step(), three, false);
        String higher = up < 0 ? "" : three && s.step() == LadderRules.EXTRA ? "Hell or Heaven" : LadderRules.name(up);
        String next = up < 0 ? "" : s.seal() ? "; trial passed, /multiverse mode climb opens " + higher : "; beat a boss with at least half your EP to open " + higher;
        if (LadderRules.ease(s, System.currentTimeMillis()) < 1) next += "; the new strength of your foes comes in over " + LadderRules.EASE_MS / 60000 + " minutes";
        return LadderRules.name(s.step()) + bar + ", EP growth " + Math.round(LadderRules.growth(s) * 100) + "%, foes hit x" + LadderRules.taken(s.step())
                + ", your hits x" + LadderRules.dealt(s.step()) + ", extra drops " + Math.round(LadderRules.dropChance(s.step()) * 100) + "%" + next;
    }

    private static int info(CommandSourceStack src, ServerPlayer p) {
        if (off(src)) return 0;
        src.sendSuccess(() -> Component.literal(p.getGameProfile().getName() + ": " + describe(state(p))), false);
        if (src.getEntity() == p) hall(p);
        return 1;
    }

    private static int climb(CommandSourceStack src, ServerPlayer p, Boolean heaven) {
        if (off(src)) return 0;
        LadderRules.State s = state(p);
        if (!LadderRules.canClimb(s, ModeLadderConfig.maxStep())) {
            src.sendFailure(Component.literal(LadderRules.height(s.step()) >= ModeLadderConfig.maxStep() ? "You are on the highest step this server allows."
                    : "Not yet: beat a boss with at least half your EP on this step first."));
            return 0;
        }
        boolean three = ModeLadderConfig.three();
        if (three && s.step() == LadderRules.EXTRA && heaven == null) {
            src.sendSuccess(() -> climbLine(s), false);
            return 1;
        }
        save(p, LadderRules.enter(s, LadderRules.above(s.step(), three, heaven != null && heaven), System.currentTimeMillis()));
        src.sendSuccess(() -> Component.literal("You entered " + LadderRules.name(state(p).step()) + "."), false);
        return 1;
    }

    private static int down(CommandSourceStack src, ServerPlayer p) {
        if (off(src)) return 0;
        LadderRules.State s = state(p);
        long now = System.currentTimeMillis();
        if (!LadderRules.canDown(s, now)) {
            long h = (LadderRules.downWait(s, now) + 3_599_999) / 3_600_000;
            src.sendFailure(Component.literal(s.step() == LadderRules.NORMAL ? "You are on Normal already." : "You can step down again in about " + h + " h."));
            return 0;
        }
        int to = LadderRules.below(s.step());
        if (wanted(p, to) != to) {
            src.sendFailure(Component.literal("One of your skills belongs to " + LadderRules.name(wanted(p, to)) + ": you cannot step below it while you hold it."));
            return 0;
        }
        save(p, LadderRules.down(s, now));
        src.sendSuccess(() -> Component.literal("You stepped down to " + LadderRules.name(state(p).step()) + ". The progress of the step you left is gone; your EP is not touched."), false);
        return 1;
    }

    private static int set(CommandSourceStack src, ServerPlayer p, String step) {
        int s = LadderRules.parse(step);
        if (s < 0) { src.sendFailure(Component.literal("Unknown step: " + step + " (normal, extra, hell, heaven; with threeModes off normal, trial, purgatory, abyss, hell).")); return 0; }
        LadderRules.State old = state(p);
        s = LadderRules.as(s, ModeLadderConfig.three());
        save(p, new LadderRules.State(s, 1, 0, false, old.lastDown()));
        src.sendSuccess(() -> Component.literal(p.getGameProfile().getName() + " is now on " + LadderRules.name(state(p).step()) + "."), true);
        return 1;
    }

    private static int reset(CommandSourceStack src, ServerPlayer p) {
        save(p, LadderRules.State.FRESH);
        src.sendSuccess(() -> Component.literal(p.getGameProfile().getName() + " is back on Normal (cooldown cleared)."), true);
        return 1;
    }

    private static int seal(CommandSourceStack src, ServerPlayer p) {
        giveSeal(p);
        src.sendSuccess(() -> Component.literal(p.getGameProfile().getName() + " has the trial seal (and no step-down wait)."), true);
        return 1;
    }

    /** As if a boss had been beaten, and no wait after a step down (admins and the self-test). */
    public static void giveSeal(ServerPlayer p) { LadderRules.State s = state(p); save(p, new LadderRules.State(s.step(), s.level(), s.points(), true, 0, s.from(), s.since())); }

    /** For the self-test only. */
    static int cached() { return CACHE.size(); }
}
