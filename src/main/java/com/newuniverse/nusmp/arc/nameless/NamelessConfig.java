package com.newuniverse.nusmp.arc.nameless;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Why: the settings of Nameless, King of the Dead, {@code anime_multiverse/nameless-boss-server.toml}, section {@code [nameless_boss]}. All of them change gameplay, so they are SERVER settings
 * (rule 9). Every reader goes through {@link #get}, which answers the default while the spec is not loaded yet. The difficulty defaults are the owner's "brutal Souls" setting (a hit may take
 * half of a player's health); a server that finds him too hard lowers {@code maxHitPercent} and {@code damageMultiplier} instead of switching him off.
 */
public final class NamelessConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue ENABLED, UNTOUCHABLE, LAST_GRUDGE, SPEAK, JITTER, SKILLS_BY_DIFFICULTY;
    public static final ModConfigSpec.DoubleValue HEALTH_MULTIPLIER, DAMAGE_MULTIPLIER, MAX_HIT_PERCENT, POISE_MAX, SCEPTRE_CHANCE;
    public static final ModConfigSpec.IntValue GLOBAL_CAP, UNDEAD_CAP, AUTO_BREAK_SECONDS, STAGGER_TICKS, SKILL_PICKS, JEAN_KILLS, JEAN_PARTY_RANGE;

    public static final double DEFAULT_MAX_HIT = 0.50;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.push("nameless_boss");
        ENABLED = b.comment("Nameless may be summoned (command, spawn egg, arc summon). False: he does not spawn and everything else stays as it was.").define("enabled", true);
        HEALTH_MULTIPLIER = b.comment("Multiplies his health (24,000 base, rank S).").defineInRange("healthMultiplier", 1.0, 0.1, 50.0);
        DAMAGE_MULTIPLIER = b.comment("Multiplies his damage (one hit on a player still ends at maxHitPercent of their health).").defineInRange("damageMultiplier", 1.0, 0.1, 20.0);
        MAX_HIT_PERCENT = b.comment("One hit of his takes at most this share of a player's maximum health. Default 0.50 = brutal Souls-like; 0.35 = hard but fair; 0.20 = forgiving.")
                .defineInRange("maxHitPercent", DEFAULT_MAX_HIT, 0.05, 0.9);
        UNTOUCHABLE = b.comment("The Untouchable lock: every attack passes through him until Space-Time Magic is stolen or the grudge furnace is broken. False: no lock, phase 2 from the start.")
                .define("untouchable", true);
        AUTO_BREAK_SECONDS = b.comment("Safety net until the furnace room exists: the lock breaks by itself after this many seconds of fight (0 = never). The fight must always be finishable without the sword.")
                .defineInRange("autoBreakSeconds", 300, 0, 7200);
        LAST_GRUDGE = b.comment("The Last Grudge ending: at 0 health he holds on for 12 s and a blast hits everyone outside the lights. False: he simply dies.").define("lastGrudge", true);
        POISE_MAX = b.comment("The poise bar of his guard: hits fill it, a full bar staggers him (he starts nothing and takes 50% more).").defineInRange("poiseMax", 100.0, 10.0, 1000.0);
        STAGGER_TICKS = b.comment("How long a broken guard lasts (20 ticks = 1 s).").defineInRange("staggerTicks", 50, 10, 200);
        UNDEAD_CAP = b.comment("The most undead he may have standing from his summonings (hard cap 10).").defineInRange("undeadCap", 10, 0, 10);
        JITTER = b.comment("A random 0-12 tick delay before each move so his rhythm cannot be memorised. False: a fixed rhythm.").define("jitter", true);
        SPEAK = b.comment("He speaks (chat lines). False: silent; the fight is unchanged.").define("speak", true);
        GLOBAL_CAP = b.comment("How many Nameless bosses may stand in the whole server at once (a hard cap so it cannot lag).").defineInRange("globalCap", 1, 1, 3);
        b.pop();
        SCEPTRE_CHANCE = b.comment("Each fighter's chance (once per kill) to get the Hollow Sovereign's Sceptre. 0 = never.").defineInRange("sceptreChance", NamelessLoot.SCEPTRE_CHANCE, 0.0, 1.0);
        SKILL_PICKS = b.comment("How many Veldanava menu picks (one skill each) every qualifying fighter earns per kill. 0 = no menu.").defineInRange("skillPicks", 1, 0, 3);
        SKILLS_BY_DIFFICULTY = b.comment("7.49.0: Veldanava's hall opens after the win and offers 2 to 4 skills that fit the player's difficulty (mode ladder), one more after a great fight. False: the old list with all its skills.").define("skillsByDifficulty", true);
        JEAN_KILLS = b.comment("Jean du Vix's favour: how many undead a player must put down before he takes them up to the island. 0 = no favour, he offers the way up at once.").defineInRange("jeanKills", 12, 0, 200);
        JEAN_PARTY_RANGE = b.comment("Players within this many blocks of Jean when he takes the group up (at most 8 travel together).").defineInRange("jeanPartyRange", 12, 2, 48);
        SPEC = b.build();
    }

    private NamelessConfig() {}

    /** The value, or its default while the config is not loaded yet. */
    public static <T> T get(ModConfigSpec.ConfigValue<T> v) {
        try { return v.get(); } catch (IllegalStateException notLoaded) { return v.getDefault(); }
    }

    public static boolean enabled() { return get(ENABLED); }

    public static boolean untouchable() { return get(UNTOUCHABLE); }

    public static int autoBreakSeconds() { return get(AUTO_BREAK_SECONDS); }

    public static boolean lastGrudge() { return get(LAST_GRUDGE); }

    public static float poiseMax() { return get(POISE_MAX).floatValue(); }

    public static int staggerTicks() { return get(STAGGER_TICKS); }

    public static int undeadCap() { return get(UNDEAD_CAP); }

    public static boolean jitter() { return get(JITTER); }

    public static boolean speak() { return get(SPEAK); }

    public static double maxHitPercent() { return get(MAX_HIT_PERCENT); }

    public static double healthMultiplier() { return get(HEALTH_MULTIPLIER); }

    public static double damageMultiplier() { return get(DAMAGE_MULTIPLIER); }

    public static double sceptreChance() { return get(SCEPTRE_CHANCE); }

    public static int skillPicks() { return get(SKILL_PICKS); }

    public static boolean skillsByDifficulty() { return get(SKILLS_BY_DIFFICULTY); }

    public static int jeanKills() { return get(JEAN_KILLS); }

    public static int jeanPartyRange() { return get(JEAN_PARTY_RANGE); }

    public static int globalCap() { return get(GLOBAL_CAP); }
}
