package com.newuniverse.nusmp.labyrinth.mega.system;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Why: server config of the Shadow Core, {@code world/serverconfig/anime_multiverse/labyrinth-mega-system-server.toml}, section {@code [system]}: whether it works, how long and how far a death
 * stays extractable, and the strength, number and lifetime of the shadows. The keys of the floor quests and stat points went with them in 7.90.0. Every reader goes through {@link #get}, which
 * answers the default while the spec is not loaded yet (item registration runs before SERVER configs are read).
 */
public final class SystemConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue ENABLED;
    public static final ModConfigSpec.DoubleValue MINION_STRENGTH;
    public static final ModConfigSpec.IntValue EXTRACT_WINDOW_TICKS, EXTRACT_RADIUS, MAX_MINIONS, MINION_MINUTES;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.push("system");
        ENABLED = b.comment("The Shadow Core and its shadows. false = a held core raises nothing.")
                .define("enabled", true);
        EXTRACT_WINDOW_TICKS = b.comment("How long (ticks) a slain creature stays extractable by its killer. 100 = five seconds.")
                .defineInRange("extractWindowTicks", 100, 20, 600);
        EXTRACT_RADIUS = b.comment("How close (blocks) the player must be to the spot where the creature fell.")
                .defineInRange("extractRadius", 12, 2, 32);
        MAX_MINIONS = b.comment("The most shadows one player can have. Raising another releases the oldest. 0 = the core cannot raise any.")
                .defineInRange("maxMinions", 3, 0, 10);
        MINION_STRENGTH = b.comment("A shadow's health and attack damage as a share of what the creature had when it fell.")
                .defineInRange("minionStrength", 0.7, 0.1, 2.0);
        MINION_MINUTES = b.comment("Minutes a shadow lives on after its owner left (logged out, or went out of the Mega-Dungeon). It lives until it dies while the owner is there.")
                .defineInRange("minionMinutes", 30, 1, 1440);
        b.pop();
        SPEC = b.build();
    }

    private SystemConfig() {}

    /** The value, or its default while the config is not loaded yet. */
    public static <T> T get(ModConfigSpec.ConfigValue<T> v) {
        try { return v.get(); } catch (IllegalStateException notLoaded) { return v.getDefault(); }
    }

    /** Convenience: does the Shadow Core work? */
    public static boolean enabled() { return get(ENABLED); }
}
