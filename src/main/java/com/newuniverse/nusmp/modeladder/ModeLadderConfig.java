package com.newuniverse.nusmp.modeladder;

import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

/**
 * Why: the settings of the mode ladder, {@code anime_multiverse/mode-ladder-server.toml}, section {@code [modeLadder]}. Gameplay settings, so SERVER (rule 9). {@code enabled = false} is the old game
 * exactly: no damage, growth, drop or weakness change, and the commands only answer that the ladder is off. Every player starts on Normal, which is also the old game.
 */
public final class ModeLadderConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue ENABLED, THREE, HALL;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> EXTRA, HELL, HEAVEN;
    public static final ModConfigSpec.IntValue MAX_STEP;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.push("modeLadder");
        ENABLED = b.comment("The mode ladder (Normal, Trial, Purgatory, Abyss, Hell): each player may climb to harder steps for more drops and faster late EP growth. False = the old game for everyone.")
                .define("enabled", true);
        MAX_STEP = b.comment("Highest step a player may climb to on this server: 0 Normal, 1 Trial, 2 Purgatory, 3 Abyss, 4 Hell. Players above it keep their step until an admin changes it.")
                .defineInRange("maxStep", LadderRules.TOP, LadderRules.NORMAL, LadderRules.TOP);
        THREE = b.comment("Three difficulties: Normal, Extra, then Hell or Heaven (Trial, Purgatory and Abyss count as Extra). false = the five steps, as before; nothing is pushed by skills then.").define("threeModes", true);
        EXTRA = skills(b, "extraSkills", "Holding one of these skills lifts a player from Normal to Extra (game rule animeMultiverseModeSkillPush). Skill ids without anime_multiverse:", "shishou sharingan mangekyo_sharingan kamui new_order one_for_all "
                + "half_cold_half_hot nen gate_of_babylon ki saiyan_prodigy unlimited_gacha creator_of_avatars adaptability silver_tongue");
        HELL = skills(b, "hellSkills", "Holding one of these skills puts a player on Hell.", "summoner lord_of_summons shinso_system system_lady unlimited_gacha_ultimate god_of_avatars anti_magic_spirit_lord devil_awakening "
                + "lord_of_gluttonous_greed lord_of_slothful_weight lord_of_green_eyed_envy lord_of_empty_vanity lord_of_the_twin_rings mephisto themis all_fiction");
        HEAVEN = skills(b, "heavenSkills", "Holding one of these skills puts a player on Heaven (Hell wins when both apply).", "sandalphon israfil jibril solomon hercules seifort_holy_judgement holy_emperor wizard_king spirit_lord "
                + "one_for_all_plus_ultra the_almighty the_visionary");
        HALL = b.comment("/multiverse mode, and a boss that opens a higher difficulty, open Veldanava's hall with the four difficulties. false = only the lines in chat, as before 7.67.0.").define("hallScreen", true);
        b.pop();
        SPEC = b.build();
    }

    private ModeLadderConfig() {}

    private static ModConfigSpec.ConfigValue<List<? extends String>> skills(ModConfigSpec.Builder b, String key, String comment, String ids) {
        return b.comment(comment).defineListAllowEmpty(key, List.of(ids.split(" ")), () -> "", o -> o instanceof String);
    }

    private static <T> T get(ModConfigSpec.ConfigValue<T> v) {
        try { return v.get(); } catch (IllegalStateException notLoaded) { return v.getDefault(); }
    }

    public static boolean hall() { return get(HALL); }
    public static boolean three() { return get(THREE); }
    public static List<? extends String> list(ModConfigSpec.ConfigValue<List<? extends String>> v) { return get(v); }
    public static boolean enabled() { return get(ENABLED); }

    public static int maxStep() { return LadderRules.clamp(get(MAX_STEP)); }
}
