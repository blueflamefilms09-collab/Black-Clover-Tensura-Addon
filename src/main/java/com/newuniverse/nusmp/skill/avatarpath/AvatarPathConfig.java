package com.newuniverse.nusmp.skill.avatarpath;

import net.neoforged.neoforge.common.ModConfigSpec;

/** SERVER settings of Creator of Avatars ({@code nusmp/nusmp-avatars-server.toml}): gameplay, so the server owner decides. */
public final class AvatarPathConfig {
    private AvatarPathConfig() {}

    public static final ModConfigSpec SPEC;
    private static final ModConfigSpec.BooleanValue PATH, FAST_TEST;
    private static final ModConfigSpec.IntValue MAX_SLOTS, AWAKE, FOCUS_RANGE;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.push("avatars");
        PATH = b.comment("Creator of Avatars (one mind, many real bodies). false = the skill does nothing; stored avatars are kept.").define("avatarsPath", true);
        MAX_SLOTS = b.comment("Most avatars one player may own. 0 = as the skill's own rules say.").defineInRange("avatarMaxSlots", 0, 0, 64);
        AWAKE = b.comment("Most avatars of one player that may be out in the world at once; the others wait, stored.").defineInRange("avatarAwake", AvatarRules.awake(false), 1, 12);
        FOCUS_RANGE = b.comment("How far (blocks) an avatar may be from your real body for you to focus on it. It cannot be further than the server sends entities.").defineInRange("avatarFocusRange", 48, 16, 64);
        FAST_TEST = b.comment("Test numbers for admins: at least 2 places, a destroyed avatar's place opens after 60 seconds.").define("avatarFastTest", false);
        b.pop();
        SPEC = b.build();
    }

    private static <T> T get(ModConfigSpec.ConfigValue<T> v) {
        try { return v.get(); } catch (IllegalStateException notLoaded) { return v.getDefault(); }
    }

    public static boolean enabled() { return get(PATH); }
    public static int maxSlots() { return get(MAX_SLOTS); }
    public static int awake() { return get(AWAKE); }
    public static int focusRange() { return get(FOCUS_RANGE); }
    public static boolean fastTest() { return get(FAST_TEST); }
}
