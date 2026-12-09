package com.newuniverse.nusmp.realm;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Why (5.33.0): the switches of the realm gates, server side because they change what happens in the world ({@code nusmp/nusmp-realms-server.toml}, section {@code [realms]}). Plain
 * {@code define} / {@code defineInRange} only, every reader goes through {@link #get}, which answers the default while the spec is not loaded yet.
 */
public final class RealmConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue ENABLED, TEARS, BUILD_ON_ENTRY;
    public static final ModConfigSpec.DoubleValue TEAR_CHANCE;
    public static final ModConfigSpec.IntValue BOSS_RESPAWN_MINUTES;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.push("realms");
        ENABLED = b.comment("The Witches' Forest and the Hidden Sea Temple: the gates, the tears and the dimensions. Off: nobody can go in (those already inside can still walk out).")
                .define("enabled", true);
        TEARS = b.comment("Little tears open near players in forests and oceans of the Overworld and lead to the realms. Off: only a Gate Sigil (or an admin) opens a way.")
                .define("tears", true);
        TEAR_CHANCE = b.comment("The chance that a tear opens at one roll (one roll per player every three minutes, in a matching biome, when no tear is already near).")
                .defineInRange("tearChance", 0.35, 0.0, 1.0);
        BUILD_ON_ENTRY = b.comment("The first player to enter a realm builds its village or temple (once, about 20 chunks, a few seconds). Off: nothing is built and the realm is bare terrain.")
                .define("buildOnEntry", true);
        BOSS_RESPAWN_MINUTES = b.comment("Minutes before the boss of a realm stands again after it fell.")
                .defineInRange("bossRespawnMinutes", 60, 5, 1440);
        b.pop();
        SPEC = b.build();
    }

    private RealmConfig() {}

    public static <T> T get(ModConfigSpec.ConfigValue<T> v) {
        try { return v.get(); } catch (IllegalStateException notLoaded) { return v.getDefault(); }
    }
}
