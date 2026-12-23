package com.newuniverse.nusmp.skill.avatarpath;

import net.neoforged.neoforge.common.ModConfigSpec;

/** SERVER settings of Creator of Avatars ({@code nusmp/nusmp-avatars-server.toml}): gameplay, so the server owner decides. */
public final class AvatarPathConfig {
    private AvatarPathConfig() {}

    public static final ModConfigSpec SPEC;
    private static final ModConfigSpec.BooleanValue PATH, FAST_TEST;
    private static final ModConfigSpec.IntValue MAX_SLOTS, AWAKE, FOCUS_RANGE, LOSS_DAYS, PROJECT_SECONDS, CLOUD_SLOTS;
    private static final ModConfigSpec.DoubleValue POWER;
    private static final ModConfigSpec.BooleanValue PERSONA_CHAT, PICK_ANY, NOVEL, PAINTED;
    private static final ModConfigSpec.ConfigValue<java.util.List<? extends Long>> LADDER;
    private static final ModConfigSpec.ConfigValue<java.util.List<? extends String>> SHARED, TRAITS;

    private static java.util.List<String> tensura(String... ids) { return java.util.Arrays.stream(ids).map(s -> "tensura:" + s).toList(); }

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.push("avatars");
        PATH = b.comment("Creator of Avatars (one mind, many real bodies). false = the skill does nothing; stored avatars are kept.").define("avatarsPath", true);
        MAX_SLOTS = b.comment("Most avatars one player may own. 0 = as the skill's own rules say.").defineInRange("avatarMaxSlots", 0, 0, 64);
        AWAKE = b.comment("Most avatars of one player that may be out in the world at once; the others wait, stored.").defineInRange("avatarAwake", AvatarRules.awake(false), 1, 12);
        FOCUS_RANGE = b.comment("How far (blocks) an avatar may be from your real body for you to focus on it. It cannot be further than the server sends entities.").defineInRange("avatarFocusRange", 48, 16, 64);
        FAST_TEST = b.comment("Test numbers for admins: at least 2 places, a destroyed avatar's place opens after 60 seconds.").define("avatarFastTest", false);
        LADDER = b.comment("Karma price of the nine ladder steps, in order: carry, mind hub, second, third, persona, customize, projection, cloud, trait choice.")
                .defineList("avatarLadder", java.util.Arrays.stream(AvatarRules.Unlock.values()).map(u -> u.price).toList(), () -> 0L, o -> o instanceof Number);
        LOSS_DAYS = b.comment("Real days before a destroyed avatar's place opens again.").defineInRange("avatarLossDays", 7, 0, 365);
        PROJECT_SECONDS = b.comment("Seconds a Projection lasts; full mastery adds up to 600 more.").defineInRange("avatarProjectSeconds", 600, 10, 3600);
        CLOUD_SLOTS = b.comment("Item slots of the Avatar Cloud.").defineInRange("avatarCloudSlots", AvatarRules.cloudSlots(true, false), 1, 27);
        POWER = b.comment("Multiplies all damage dealt by avatars.").defineInRange("avatarPower", 1.0, 0.0, 5.0);
        PERSONA_CHAT = b.comment("Avatars with a persona say short lines to their maker.").define("avatarPersonaChat", true);
        PICK_ANY = b.comment("You may also pick any Common, Extra or Resistance skill you have for an avatar. false = only the list below.").define("avatarPickCommonExtra", true);
        NOVEL = b.comment("Powers from the later novel: Convergence (God of Avatars).").define("avatarNovel", false);
        PAINTED = b.comment("Avatars of painted races wear that race's body; false = every avatar wears your own skin, as before.").define("avatarPaintedBodies", true);
        SHARED = b.comment("Skills of yours that your avatars also get.").defineListAllowEmpty("avatarSharedSkills", tensura(
                "physical_attack_resistance", "pain_resistance", "poison_resistance", "paralysis_resistance", "cold_resistance", "heat_resistance",
                "spiritual_attack_resistance", "magic_resistance", "abnormal_condition_resistance", "magic_sense", "sense_heat_source", "sense_soundwave", "danger_sense"), () -> "tensura:magic_sense", o -> o instanceof String);
        TRAITS = b.comment("Personal traits a new avatar may be born with (from the 500,000 step; three to choose from at 1,100,000).").defineListAllowEmpty("avatarTraits", tensura(
                "self_regeneration", "strength", "steel_strength", "strengthen_body", "thought_acceleration", "water_breathing", "eye_of_truth", "farsight", "sense_heat_source", "cold_resistance", "coercion"), () -> "tensura:strength", o -> o instanceof String);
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
    public static int projectSeconds() { return get(PROJECT_SECONDS); }
    public static int cloudSlots() { return get(CLOUD_SLOTS); }
    public static double power() { return get(POWER); }
    public static boolean painted() { return get(PAINTED); }
    public static boolean novel() { return get(NOVEL); }
    public static int awake(boolean god) { return god ? awake() * 2 : awake(); }
    public static int cloudSlots(boolean god) { return god ? AvatarRules.cloudSlots(true, true) : cloudSlots(); }
    public static boolean pickAny() { return get(PICK_ANY); }
    public static boolean personaChat() { return get(PERSONA_CHAT); }
    public static java.util.List<? extends String> shared() { return get(SHARED); }
    public static java.util.List<? extends String> traits() { return get(TRAITS); }

    public static long price(AvatarRules.Unlock u) {
        java.util.List<? extends Number> l = get(LADDER);
        return u.ordinal() < l.size() ? ((Number) l.get(u.ordinal())).longValue() : u.price;
    }

    /** Milliseconds a destroyed avatar's place stays closed. */
    public static long lossMillis(boolean god) { return fastTest() ? 60_000L : (god ? Math.min(2, get(LOSS_DAYS)) : get(LOSS_DAYS)) * 86_400_000L; }
}
