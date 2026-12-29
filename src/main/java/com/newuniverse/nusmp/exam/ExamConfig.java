package com.newuniverse.nusmp.exam;

import net.neoforged.neoforge.common.ModConfigSpec;

/** The exam's server settings, {@code anime_multiverse/exam-server.toml}. */
public final class ExamConfig {
    private ExamConfig() {}

    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue ENABLED, COLISEUM, UNBREAKABLE, GIFTS;
    public static final ModConfigSpec.IntValue MIN_EP, MIN_CASTS, BLOCKS_PER_TICK, MAX_AT_ONCE, RETRY_MINUTES, EMPTY_ROAD, GIFT_PERCENT;
    public static final ModConfigSpec.DoubleValue RIVAL_POWER;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.push("exam");
        ENABLED = b.comment("The Magic Knights Entrance Exam (/multiverse exam). false = there is none, and nobody is called Applicant.").define("enabled", true);
        MIN_EP = b.comment("Existence Points a player needs to enter. 0 = no EP rule.").defineInRange("minEp", 25000, 0, 100000000);
        MIN_CASTS = b.comment("Spells of the grimoire a player must have cast (counted from 25 down, only until the exam is passed).").defineInRange("minCasts", 25, 0, 1000);
        BLOCKS_PER_TICK = b.comment("How fast a copy of the coliseum is built: only once for each of the four copies.").defineInRange("buildBlocksPerTick", 2000, 200, 8000);
        MAX_AT_ONCE = b.comment("How many exams may run at the same time (8 players each).").defineInRange("maxAtOnce", 4, 1, 4);
        RETRY_MINUTES = b.comment("Minutes until the next try.").defineInRange("retryMinutes", 20, 0, 1440);
        RIVAL_POWER = b.comment("The rival's EP against the player's.").defineInRange("rivalPower", 1.0, 0.3, 2.0);
        EMPTY_ROAD = b.comment("Of 100 players, how many have no feeling for mana (the empty road, rolled once). 0 = nobody, and who took it is a normal player.").defineInRange("emptyRoadPercent", 3, 0, 100);
        COLISEUM = b.comment("One coliseum stands in the Overworld (only in land nobody has been to yet). false = none is made; the exam works without it.").define("coliseum", true);
        UNBREAKABLE = b.comment("Nobody can break or build in the coliseum of the Overworld, and no monster appears in it.").define("coliseumUnbreakable", true);
        GIFTS = b.comment("Every squad has a small gift for whoever took its captain's hand.").define("squadGifts", true);
        GIFT_PERCENT = b.comment("How strong the gifts are. 0 = none, 200 = double.").defineInRange("squadGiftPercent", 100, 0, 200);
        b.pop();
        SPEC = b.build();
    }

    static <T> T get(ModConfigSpec.ConfigValue<T> v) {
        try { return v.get(); } catch (IllegalStateException notLoaded) { return v.getDefault(); }
    }

    public static boolean enabled() { return get(ENABLED); }
}
