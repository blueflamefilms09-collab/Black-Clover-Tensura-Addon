package com.newuniverse.nusmp.shishou.system;

/**
 * Why (owner: the nodes must DO something, design A3 to A7): the casts behind the bought nodes, as pure numbers and rules. Each cast needs its node, is locked until the wielder has released Potential Release (running) or
 * evolved into the System Lady, costs Authority (design section 6) and has its own rest. Bounded: every cast is one query, at most {@link Cast#cap} targets. Player targets never take more than 40 % of their health from one
 * cast and bosses never more than 10 % of the health Core Pierce removes (design sections 6 and 9).
 */
public final class SystemCastRules {
    private SystemCastRules() {}

    public static final double PLAYER_CAP = 0.40, BOSS_PIERCE_CAP = 0.10;

    /** The casts, in wheel order (append only). */
    public enum Cast {
        INFERNO_BURST("inferno_burst", "Inferno Burst", SystemRules.Node.INFERNO_BURST, 8_000, 200, 24.0, 9.0, 16),
        CONVERGENCE("convergence", "Convergence", SystemRules.Node.DOPPELGANGER_SP, 10_000, 240, 110.0, 5.0, 16),
        DIMENSION_JUMP("dimension_jump", "Dimension Jump", SystemRules.Node.SPACE_TIME, 5_000, 100, 0.0, 32.0, 0),
        DIMENSION_SWORD("dimension_sword", "Dimension Sword", SystemRules.Node.SPACE_TIME, 6_000, 120, 40.0, 24.0, 12),
        CORE_PIERCE("core_pierce", "Core Pierce", SystemRules.Node.HEAVENSIGHT, 25_000, 1_200, 0.0, 48.0, 1),
        GUARDIAN_ARMOUR("guardian_armour", "Guardian Armour", SystemRules.Node.FORM_TRANSFORMATION, 20_000, 2_400, 0.0, 0.0, 0),
        QUICK_ZONE("quick_zone", "Quick Zone", SystemRules.Node.SPACE_TIME, 15_000, 900, 0.0, 12.0, 24),
        FINISHING_FLASH("finishing_flash", "Finishing Flash", SystemRules.Node.FINISHING_FLASH, 8_000, 300, 60.0, 32.0, 12),
        /** Shinso Sensory (owner 6.60.0): a custom Analytical Appraisal read-out of the creature in sight; costs little, harms nothing. Appended last. */
        SENSORY("sensory", "Shinso Sensory", SystemRules.Node.HEAVENSIGHT, 1_500, 60, 0.0, 40.0, 1);

        public final String id, english;
        public final SystemRules.Node node;
        public final long cost;
        public final int cooldownTicks, cap;
        public final double raw, range;

        Cast(String id, String english, SystemRules.Node node, long cost, int cooldownTicks, double raw, double range, int cap) {
            this.id = id; this.english = english; this.node = node; this.cost = cost; this.cooldownTicks = cooldownTicks; this.raw = raw; this.range = range; this.cap = cap;
        }

        public static Cast byIndex(int i) { Cast[] v = values(); return i >= 0 && i < v.length ? v[i] : null; }
    }

    /** May this cast be used: the node is owned and the wielder is the System Lady or Potential Release is running. */
    public static boolean unlocked(boolean ownsNode, int stage, boolean released) { return unlocked(true, ownsNode, stage, released); }

    /** Same, with the server setting {@code lockCastsBehindRelease}: off = the node alone is enough. */
    public static boolean unlocked(boolean lockOn, boolean ownsNode, int stage, boolean released) { return ownsNode && (!lockOn || stage >= SystemState.STAGE_LADY || released); }

    /** The reason line for a locked cast. */
    public static String lockedLine(Cast c, boolean ownsNode) {
        return ownsNode ? "《" + c.english + " answers only while Potential Release runs, or to the System Lady.》" : "《" + c.english + " is not learned yet: buy " + c.node.english + " in the System.》";
    }

    /** Share of the target's max health Core Pierce removes (1.0 = erased) by the target's EP compared with the wielder's (design A6). Bosses lose at most 10 %, players at most 40 %. */
    public static double pierceShare(double epRatio, boolean boss, boolean player) {
        double share;
        if (epRatio < 0.6) share = 1.0;
        else if (epRatio < 0.8) share = 0.40;
        else if (epRatio < 1.0) share = 0.15;
        else if (epRatio <= 1.4) share = 0.05;
        else share = 0.0;
        if (boss) share = Math.min(share, BOSS_PIERCE_CAP);
        if (player) share = Math.min(share, PLAYER_CAP);
        return share;
    }

    /** One cast never takes more than 40 % of a player's max health. */
    public static float playerCapped(float damage, float maxHealth) { return Math.max(0f, Math.min(damage, (float) (maxHealth * PLAYER_CAP))); }

    /** The rest of a cast in ticks: High-Speed Thought (the node) shortens every rest by a quarter. */
    public static int restTicks(Cast c, boolean highSpeedThought) { return (int) Math.round(c.cooldownTicks * (highSpeedThought ? 0.75 : 1.0)); }

    /** Authority a Potential Release costs: nothing for the Unique (it has the sword's mana price), 20,000 once she is The System Lady (design A1). */
    public static long releaseAuthorityCost(int stage) { return stage >= SystemState.STAGE_LADY ? 20_000L : 0L; }

    /** Authority one Authority Transfer costs (the Lady only). */
    public static final long TRANSFER_COST = 10_000L;

    /** The "she may use this on her own" switches: one bit per cast (bit = cast ordinal), set = OFF. Default all on (mask 0). */
    public static boolean autoOff(long mask, int castIndex) { return castIndex >= 0 && castIndex < Cast.values().length && (mask >>> castIndex & 1L) != 0L; }

    /** The three behaviour switches share the mask (bits 56 to 58, set = off): 0 her chatter, 1 Top Priority, 2 Forecast. */
    public static final int SW_CHATTER = 0, SW_TOP_PRIORITY = 1, SW_FORECAST = 2, SW_COUNT = 3, SW_BASE = 56;
    public static boolean switchOff(long mask, int sw) { return sw >= 0 && sw < SW_COUNT && (mask >>> (SW_BASE + sw) & 1L) != 0L; }
    public static long toggleSwitch(long mask, int sw) { return sw >= 0 && sw < SW_COUNT ? mask ^ (1L << (SW_BASE + sw)) : mask; }

    public static long toggleAuto(long mask, int castIndex) { return castIndex >= 0 && castIndex < Cast.values().length ? mask ^ (1L << castIndex) : mask; }

    /** The EP ratio target / wielder; a wielder with no EP reads as ratio 1 (a 5 % hit) so nothing is ever erased by accident. */
    public static double epRatio(double targetEp, double wielderEp) { return wielderEp <= 0.0 ? 1.0 : Math.max(0.0, targetEp) / wielderEp; }
}
