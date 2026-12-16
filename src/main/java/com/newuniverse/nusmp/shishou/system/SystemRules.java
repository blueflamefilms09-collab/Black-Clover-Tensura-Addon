package com.newuniverse.nusmp.shishou.system;

/**
 * Why: the numbers of Shishou's Self-Evolution System (the anime's "Evolution points", given by the announcer, "Announce-san" / "System Lady") in one pure place, no game classes. Magic-stone value raises the sword's rank;
 * every rank gives points; points buy the nodes below (their costs are the anime's / novel's: 5, 5, 6, 18, 10, 8, 10). Scrapping an unused node gives half back. The Potential Release numbers and the System Lady's
 * Authority window live here too. Everything is a small int/long; nothing ticks.
 */
public final class SystemRules {
    private SystemRules() {}

    public static final int START_POINTS = 25, POINTS_PER_RANK = 55, BASE_RANK = 5, MAX_RANK = 30;
    public static final long RANK_STEP = 1100L;                           // canon: rank 10 at 5500, rank 11 at 6600
    public static final int DURABILITY_MAX = 2800, RELEASE_DURABILITY = 300, RELEASE_TICKS = 600, RELEASE_COOLDOWN_TICKS = 24000;
    public static final double RELEASE_MANA_SHARE = 0.4;
    public static final int AUTHORITY_TICKS = 600, AUTHORITY_TARGET_CAP = 12, AUTHORITY_PULSE_TICKS = 20, AUTHORITY_DAY_TICKS = 24000;
    public static final double AUTHORITY_RANGE = 16.0, AUTHORITY_RAW = 20.0;
    public static final int LOG_MAX = 40, VIEW_LOG = 40, ACTION_GAP_TICKS = 5;
    public static final int ECHO_PERCENT = 2;                             // canon: a later Potential Release has a 2% chance of bringing her voice back

    /** Rank for a total magic-stone value (never below the base rank, never above the cap). */
    public static int rankFor(long stoneValue) { return (int) Math.min((long) MAX_RANK, BASE_RANK + Math.max(0L, stoneValue) / RANK_STEP); }

    /** The stone value at which {@code rank} is reached. */
    public static long stoneFor(int rank) { return Math.max(0, Math.min(MAX_RANK, rank) - BASE_RANK) * RANK_STEP; }

    /** Points granted for climbing from rank {@code from} to rank {@code to}. */
    public static int pointsFor(int from, int to) { return Math.max(0, to - from) * POINTS_PER_RANK; }

    /** The nodes (skills) points buy. Ordinals are saved as bits: only ever append. */
    public enum Node {
        FORM_TRANSFORMATION("form_transformation", "Form Transformation", "形態変形", 5, -1, "Teacher changes shape: katana, rapier, spear, armour on the wielder."),
        PARALLEL_THOUGHT("parallel_thought", "Parallel Thought", "並列思考", 5, -1, "A second line of thought: the wielder's casts and the sword's run side by side."),
        HEAVENSIGHT("heavensight", "Heavensight", "天眼", 6, -1, "Appraisal Max. The world turns to a grey sketch and every weak point is marked."),
        DOPPELGANGER_MAX("doppelganger_max", "Doppelganger Creation (Max)", "分体創造", 18, -1, "Copies of the sword made of mana."),
        DOPPELGANGER_SP("doppelganger_sp", "Complex Doppelganger SP", "複数分体創造:SP", 10, 3, "Every copy casts at once: five spells on one point."),
        INFERNO_BURST("inferno_burst", "Inferno Burst", "インフェルノ・バースト", 8, -1, "Fire magic Lv5: a golden flame."),
        SKILL_TAKER_SP("skill_taker_sp", "Skill Taker SP", "スキルテイカー:SP", 10, -1, "Takes a skill from a foe, even an Extra skill."),
        SPACE_TIME("space_time", "Space-Time Magic", "時空魔術", 12, -1, "Quick Zone and Dimension Jump."),
        FINISHING_FLASH("finishing_flash", "Finishing Flash", "終の閃光", 8, 7, "One straight cut through everything in a line."),
        HIGH_SPEED_THOUGHT("high_speed_thought", "High-Speed Thought", "高速思考", 4, 1, "Thinks faster: shorter rests.");

        public final String id, english, japanese, blurb;
        public final int cost;
        /** The ordinal of the node needed first, or -1. */
        public final int requires;

        Node(String id, String english, String japanese, int cost, int requires, String blurb) {
            this.id = id; this.english = english; this.japanese = japanese; this.cost = cost; this.requires = requires; this.blurb = blurb;
        }

        public long bit() { return 1L << ordinal(); }

        public static Node byOrdinal(int i) { Node[] v = values(); return i >= 0 && i < v.length ? v[i] : null; }
    }

    /** Points back for scrapping an owned node (half, rounded down). */
    public static int scrapValue(Node n) { return n.cost / 2; }

    /** The nodes the System Lady buys by herself in the story (in the anime's order). */
    public static final Node[] STORY_ORDER = {Node.FORM_TRANSFORMATION, Node.PARALLEL_THOUGHT, Node.HEAVENSIGHT, Node.DOPPELGANGER_MAX, Node.DOPPELGANGER_SP, Node.INFERNO_BURST, Node.SKILL_TAKER_SP};

    /** A time in game ticks to seconds for the screens. */
    public static int seconds(long ticks) { return (int) Math.max(0L, ticks / 20L); }
}
