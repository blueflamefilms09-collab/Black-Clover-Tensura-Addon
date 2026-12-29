package com.newuniverse.nusmp.book;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.newuniverse.nusmp.NUSMP;
import com.newuniverse.nusmp.blackclover.MagicType;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests.Result;
import com.newuniverse.nusmp.shadow.UniteKind;
import com.newuniverse.nusmp.shadow.UniteState;
import com.newuniverse.nusmp.skill.NUSkills;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import io.github.manasmods.tensura.storage.TensuraStorages;
import io.github.manasmods.tensura.util.EnergyHelper;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/** Why: how long a spell armour ({@link ArmourState}) may be worn: the settings, the limit of one armour, the text line, the admin command and the self-test around {@link ArmourTimeRules}. */
public final class ArmourTimes {
    private ArmourTimes() {}

    /** The key in {@link ArmourState}'s tag: how many ticks this armour may be worn, 0 = no limit. */
    static final String LIMIT = "L";

    private static final ModConfigSpec SPEC;
    private static final ModConfigSpec.BooleanValue ENABLED;
    private static final ModConfigSpec.IntValue NORMAL, MASTERED;
    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.push("spellArmour");
        ENABLED = b.comment("Spell armours and spirit forms last a limited time, and Yuno's spirit forms are worn. false = the old way: worn until taken off or the mana runs out, Spirit of Zephyr for 30 seconds.")
                .define("timed", true);
        NORMAL = b.comment("Seconds a spell armour lasts.").defineInRange("seconds", ArmourTimeRules.NORMAL_SECONDS, 1, 86400);
        MASTERED = b.comment("Seconds it lasts with a mastered grimoire (75% mastery).").defineInRange("secondsMastered", ArmourTimeRules.MASTERED_SECONDS, 1, 86400);
        b.pop();
        SPEC = b.build();
    }

    static boolean on() { return read(ENABLED); }

    private static <T> T read(ModConfigSpec.ConfigValue<T> v) {
        try { return v.get(); } catch (IllegalStateException notLoaded) { return v.getDefault(); }
    }

    public static void init(ModContainer container) {
        container.registerConfig(ModConfig.Type.SERVER, SPEC, "anime_multiverse/armour-times-server.toml");
        SelfTests.register("armourtime.forms", ArmourTimes::selfTest);
    }

    // ---------------------------------------------------------------- the limit
    private static final class Table {
        static final Map<String, Integer> OWN = load();

        private static Map<String, Integer> load() {
            try (InputStream in = ArmourTimes.class.getResourceAsStream("/data/anime_multiverse/armour_limits.json")) {
                return in == null ? Map.of() : ArmourTimeRules.parse(new String(in.readAllBytes(), StandardCharsets.UTF_8));
            } catch (IOException | RuntimeException e) {
                org.slf4j.LoggerFactory.getLogger("anime_multiverse").error("[anime_multiverse] armour_limits.json is unreadable: the normal times are used", e);
                return Map.of();
            }
        }
    }

    /** How long the armour that is being put on may stay, in ticks; 0 = no limit (the times are off). */
    static int limit(ServerPlayer p, ArmourPolicy.Entry e, int style, boolean form) {
        if (!on()) return 0;
        return ArmourTimeRules.ticks(Table.OWN.get(e.magic() + ":" + page(e, style, form)), mastery(p, e.magic()) >= ArmourTimeRules.MASTERED, read(NORMAL), read(MASTERED));
    }

    private static String page(ArmourPolicy.Entry e, int style, boolean form) {
        if (form) return e.formPages().isEmpty() ? "" : e.formPages().get(0);
        int base = "character".equals(e.styleBy()) ? style & ~NoelleFormRules.CHARACTER_BIT : style;
        for (var pg : e.armourPages().entrySet()) if (pg.getValue() == base) return pg.getKey();
        return "";
    }

    private static double mastery(Player p, String magic) {
        MagicType m = MagicType.lookup(magic);
        GrimoireBook book = m == null ? null : NUSkills.bookFor(m);
        return book == null ? 0 : SkillAPI.getSkillsFrom(p).getSkill(book.getRegistryName()).map(book::masteryFrac).orElse(0.0);
    }

    /** Has the worn armour had its time? An armour from before this rule gets its limit now. */
    static boolean over(ServerPlayer p, ArmourPolicy.Entry e, ArmourRules.Held h, long now) {
        if (!on() || e == null) return false;
        CompoundTag a = p.getPersistentData().getCompound(ArmourState.KEY);
        if (!a.contains(LIMIT)) {
            a.putLong("T", now);
            a.putInt(LIMIT, limit(p, e, h.style(), h.form()));
        }
        return ArmourTimeRules.over(a.getLong("T"), now, a.getInt(LIMIT));
    }

    // ---------------------------------------------------------------- Nacht's Unite modes (shadow.UniteState keeps them; the times and the upkeep are the ones of every spell armour)
    private static final String SHADOW = "SHADOW";
    /** The share of the pool a Unite mode costs every second: what the other spell armours cost. */
    private static final double UNITE_UPKEEP = 0.004;

    static boolean unitePage(String magic, String pageId) {
        ArmourPolicy.Entry e = SHADOW.equals(magic) && on() ? ArmourPolicy.get().entry(magic) : null;
        return e != null && e.externalPages().contains(pageId);
    }

    public static int uniteTicks(ServerPlayer p, UniteKind kind) {
        if (!on()) return UniteKind.TICKS;
        return ArmourTimeRules.ticks(Table.OWN.get(SHADOW + ":unite_" + kind.id), mastery(p, SHADOW) >= ArmourTimeRules.MASTERED, read(NORMAL), read(MASTERED));
    }

    /** Sneaking and casting the page of the running mode leaves it, free. */
    static boolean leaveUnite(ServerPlayer p, String pageId) {
        UniteKind k = UniteState.active(p);
        if (k == null || !pageId.startsWith("unite_" + k.id)) return false;
        UniteState.stop(p);
        return true;
    }

    /** Once a second while a mode runs: pays for it; false = the mana cannot. */
    public static boolean payUnite(ServerPlayer p) {
        var ex = on() && !p.isCreative() ? TensuraStorages.getExistenceFrom(p) : null;
        if (ex == null) return true;
        double max = EnergyHelper.getMaxMagicule(p), cost = max * UNITE_UPKEEP * ArmourConfig.upkeepScale(), mana = ex.getMagicule();
        if (cost <= 0) return true;
        if (mana < cost) return false;
        ex.setMagicule(ArmourRules.manaAfterSecond(mana, max, cost, 0.0));
        ex.markDirty();
        return true;
    }

    // ---------------------------------------------------------------- the text
    /** The line a spell armour's description ends with, or null for any other page. */
    public static Component line(Player p, String key) {
        String[] part = key.split("\\.");                              // anime_multiverse.page.book_fire.flame_armour
        if (p == null || part.length != 4 || !on()) return null;
        ManasSkillInstance i = SkillAPI.getSkillsFrom(p).getSkill(ResourceLocation.fromNamespaceAndPath(NUSMP.MODID, part[2])).orElse(null);
        if (i == null || !(i.getSkill() instanceof GrimoireBook book)) return null;
        String magic = book.magicNow().name();
        if (ArmourPolicy.get().forCast(magic, part[3]) == ArmourPolicy.Instruction.NONE && !unitePage(magic, part[3]) || "black_dragon_form".equals(part[3])) return null;      // that form has its own ninety seconds
        Integer own = Table.OWN.get(magic + ":" + part[3]);
        if (own != null) return Component.translatableWithFallback("anime_multiverse.armour_time.own", "Lasts at most %s, or until your mana runs out.", span(own));
        return Component.translatableWithFallback("anime_multiverse.armour_time.line", "Lasts at most %1$s, %2$s from %3$s%% mastery on (yours: %4$s%%), or until your mana runs out.",
                span(read(NORMAL)), span(read(MASTERED)), (int) (ArmourTimeRules.MASTERED * 100), (int) Math.floor(book.masteryFrac(i) * 100 + 1e-6));
    }

    private static Component span(int seconds) {
        return seconds % 60 == 0 ? Component.translatableWithFallback("anime_multiverse.armour_time.minutes", "%s minutes", seconds / 60)
                : Component.translatableWithFallback("anime_multiverse.armour_time.seconds", "%s seconds", seconds);
    }

    // ---------------------------------------------------------------- admin: /multiverse armour left <player> | set <player> <seconds>
    public static LiteralArgumentBuilder<CommandSourceStack> node() {
        return Commands.literal("armour").requires(s -> s.hasPermission(2))
                .then(Commands.literal("left").then(Commands.argument("player", EntityArgument.player()).executes(ctx -> left(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"), -1))))
                .then(Commands.literal("set").then(Commands.argument("player", EntityArgument.player()).then(Commands.argument("seconds", IntegerArgumentType.integer(1, 86400))
                        .executes(ctx -> left(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"), IntegerArgumentType.getInteger(ctx, "seconds"))))));
    }

    private static int left(CommandSourceStack src, ServerPlayer p, int set) {
        ArmourRules.Held h = ArmourState.held(p);
        String who = p.getGameProfile().getName();
        UniteKind unite = UniteState.active(p);
        if (h == null && unite != null) {
            if (set > 0) UniteState.start(p, unite, set * 20, UniteState.fromOldPage(p));
            int s = UniteState.slot(p).ticksLeft(p.level().getGameTime()) / 20;
            src.sendSuccess(() -> Component.literal(who + ": Unite " + unite.id + ", " + s + " seconds left."), set > 0);
            return 1;
        }
        if (h == null) { src.sendFailure(Component.literal(who + " wears no spell armour.")); return 0; }
        CompoundTag a = p.getPersistentData().getCompound(ArmourState.KEY);
        long now = p.level().getGameTime();
        if (set > 0) { a.putLong("T", now); a.putInt(LIMIT, set * 20); }
        int limit = a.getInt(LIMIT);
        String time = limit <= 0 ? "no limit" : Math.max(0, (a.getLong("T") + limit - now) / 20) + " seconds left of " + limit / 20;
        src.sendSuccess(() -> Component.literal(who + ": " + h.magic() + " style " + h.style() + (h.form() ? " (form)" : "") + ", " + time + "."), set > 0);
        return 1;
    }

    // ---------------------------------------------------------------- self-test
    private static Result selfTest(MinecraftServer server) {
        if (!on() || read(NORMAL) != 180 || read(MASTERED) != 900) return Result.fail("the shipped times are not 3 and 15 minutes");
        ArmourPolicy.Entry wind = ArmourPolicy.get().entry(WindForms.MAGIC), flame = ArmourPolicy.get().entry("FLAME");
        if (wind == null || !wind.armourPages().keySet().equals(java.util.Set.copyOf(List.of("spirit_of_zephyr", "spirit_of_boreas", "spirit_of_euros", "spirit_of_notos", "saint_spirit_of_zephyr"))))
            return Result.fail("Yuno's five spirit forms are not worn forms");
        ServerPlayer fp = SelfTests.player(server.overworld(), "armour_times", 0.5, 100, 0.5);
        GrimoireBook book = NUSkills.bookFor(MagicType.WIND);
        ManasSkillInstance i = book.createDefaultInstance();
        long now = server.overworld().getGameTime();
        try {
            ArmourState.takeOff(fp);
            ArmourCast.afterCast(fp, book, i, "spirit_of_boreas", 1);
            ArmourRules.Held h = ArmourState.held(fp);
            if (h == null || !WindForms.name(h.style()).equals("Spirit of Boreas")) return Result.fail("Boreas was cast but is not worn");
            if (over(fp, wind, h, now + 3599) || !over(fp, wind, h, now + 3600)) return Result.fail("an unmastered form does not last exactly 3 minutes");
            if (!ArmourCast.beforeCast(fp, book, i, "spirit_of_boreas") || ArmourState.held(fp) != null) return Result.fail("the same page does not take the form off");
            ArmourState.putOn(fp, flame, 0, false, 1f);
            fp.getPersistentData().getCompound(ArmourState.KEY).remove(LIMIT);
            if (over(fp, flame, ArmourState.held(fp), now) || fp.getPersistentData().getCompound(ArmourState.KEY).getInt(LIMIT) != 3600) return Result.fail("an armour from an older version got no limit");
        } finally {
            ArmourState.end(fp, ArmourRules.Drop.DEATH);
        }
        return Result.ok("3 minutes, 15 mastered; Boreas worn and taken off; an old armour gets its limit");
    }
}
