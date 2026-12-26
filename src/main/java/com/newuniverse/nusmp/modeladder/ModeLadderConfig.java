package com.newuniverse.nusmp.modeladder;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Why: the settings of the mode ladder, {@code anime_multiverse/mode-ladder-server.toml}, section {@code [modeLadder]}. Gameplay settings, so SERVER (rule 9). {@code enabled = false} is the old game
 * exactly: no damage, growth, drop or weakness change, and the commands only answer that the ladder is off. Every player starts on Normal, which is also the old game.
 */
public final class ModeLadderConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue ENABLED;
    public static final ModConfigSpec.IntValue MAX_STEP;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.push("modeLadder");
        ENABLED = b.comment("The mode ladder (Normal, Trial, Purgatory, Abyss, Hell): each player may climb to harder steps for more drops and faster late EP growth. False = the old game for everyone.")
                .define("enabled", true);
        MAX_STEP = b.comment("Highest step a player may climb to on this server: 0 Normal, 1 Trial, 2 Purgatory, 3 Abyss, 4 Hell. Players above it keep their step until an admin changes it.")
                .defineInRange("maxStep", LadderRules.TOP, LadderRules.NORMAL, LadderRules.TOP);
        b.pop();
        SPEC = b.build();
    }

    private ModeLadderConfig() {}

    private static <T> T get(ModConfigSpec.ConfigValue<T> v) {
        try { return v.get(); } catch (IllegalStateException notLoaded) { return v.getDefault(); }
    }

    public static boolean enabled() { return get(ENABLED); }

    public static int maxStep() { return LadderRules.clamp(get(MAX_STEP)); }
}
