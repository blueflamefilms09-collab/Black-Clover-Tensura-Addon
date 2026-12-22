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
        INFERNO_BURST("inferno_burst", "Inferno Burst", SystemRules.Node.INFERNO_BURST, 8_000, 200, 24.0, 5.0, 12),
        CONVERGENCE("convergence", "Convergence", SystemRules.Node.DOPPELGANGER_SP, 10_000, 240, 110.0, 5.0, 16),
        DIMENSION_JUMP("dimension_jump", "Dimension Jump", SystemRules.Node.SPACE_TIME, 5_000, 100, 0.0, 32.0, 0),
        DIMENSION_SWORD("dimension_sword", "Dimension Sword", SystemRules.Node.SPACE_TIME, 6_000, 120, 40.0, 24.0, 12),
        CORE_PIERCE("core_pierce", "Core Pierce", SystemRules.Node.HEAVENSIGHT, 25_000, 1_200, 0.0, 48.0, 1),
        GUARDIAN_ARMOUR("guardian_armour", "Guardian Armour", SystemRules.Node.FORM_TRANSFORMATION, 20_000, 2_400, 0.0, 0.0, 0),
        QUICK_ZONE("quick_zone", "Quick Zone", SystemRules.Node.SPACE_TIME, 15_000, 900, 0.0, 12.0, 24),
        FINISHING_FLASH("finishing_flash", "Finishing Flash", SystemRules.Node.FINISHING_FLASH, 8_000, 300, 60.0, 12.0, 8),
        /** Shinso Sensory (owner 6.60.0): a custom Analytical Appraisal read-out of the creature in sight; costs little, harms nothing. Appended last. */
        SENSORY("sensory", "Shinso Sensory", SystemRules.Node.HEAVENSIGHT, 1_500, 60, 0.0, 40.0, 1),
        /** Lane shinso-ui (owner): the five nodes that had no use of their own get a cast each. Appended last: a cast index is a position and a bit of the "she may use it" mask. */
        PARALLEL_THOUGHT("parallel_thought", "Parallel Thought", SystemRules.Node.PARALLEL_THOUGHT, 6_000, 900, 0.0, 0.0, 0),
        FORM_CHANGE("form_change", "Form Transformation", SystemRules.Node.FORM_TRANSFORMATION, 4_000, 400, 0.0, 0.0, 0),
        MANA_DOPPELGANGER("mana_doppelganger", "Doppelganger Creation", SystemRules.Node.DOPPELGANGER_MAX, 6_000, 300, 18.0, 24.0, 1),
        SKILL_TAKER("skill_taker", "Skill Taker", SystemRules.Node.SKILL_TAKER_SP, 12_000, 2_400, 0.0, 24.0, 1),
        HIGH_SPEED_THOUGHT("high_speed_thought", "High-Speed Thought", SystemRules.Node.HIGH_SPEED_THOUGHT, 5_000, 1_200, 0.0, 0.0, 0),
        /** Shinso rework (research D.3, owner 2026-12-19): Heavenly Eye marks up to 64 creatures within 35 blocks (glowing through walls, a read-out of the strongest); Slow Shield slows every projectile near the wielder for 6 s. Appended last. */
        HEAVENLY_EYE("heavenly_eye", "Heavenly Eye", SystemRules.Node.HEAVENSIGHT, 4_000, 600, 0.0, 35.0, 64),
        SLOW_SHIELD("slow_shield", "Slow Shield", SystemRules.Node.SPACE_TIME, 6_000, 900, 0.0, 6.0, 32);

        public final String id, english;
        public final SystemRules.Node node;
        public final long cost;
        public final int cooldownTicks, cap;
        public final double raw, range;

        Cast(String id, String english, SystemRules.Node node, long cost, int cooldownTicks, double raw, double range, int cap) {
            this.id = id; this.english = english; this.node = node; this.cost = cost; this.cooldownTicks = cooldownTicks; this.raw = raw; this.range = range; this.cap = cap;
        }

        /** Owner: not a cast any more; it is the passive of the armour form. The constant stays (saved switches and rests go by position). */
        public boolean passive() { return this == GUARDIAN_ARMOUR; }

        public static Cast byIndex(int i) { Cast[] v = values(); return i >= 0 && i < v.length ? v[i] : null; }
    }

    /** Mastery (owner): a use is one point, 100 is mastered. The rest is full when the skill is new and a fifth of it when mastered. */
    public static final int MASTERY_MAX = 100;

    public static double masteryRest(int mastery) { return 1.0 - 0.8 * Math.max(0, Math.min(MASTERY_MAX, mastery)) / MASTERY_MAX; }

    /** Owner: what costs this much or more, she does not use on her own until you switch it on. */
    public static final long EXPENSIVE = 10_000L;

    public static long defaultOff() {
        long m = 0L;
        for (Cast c : Cast.values()) if (c.cost >= EXPENSIVE) m |= 1L << c.ordinal();
        return m;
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

    /** Lane shinso-ui: how long Parallel Thought and High-Speed Thought (ticks) shorten the rests of every cast, and by what share (Parallel Thought halves them, High-Speed Thought takes a further quarter). */
    public static final int PARALLEL_TICKS = 240, FAST_TICKS = 200;

    /** The factor on a cast's rest while the thought casts run: 1 when none, 0.5 Parallel Thought, 0.75 High-Speed Thought, both multiply (never below a quarter). */
    public static double thoughtFactor(boolean parallel, boolean highSpeed) { return (parallel ? 0.5 : 1.0) * (highSpeed ? 0.75 : 1.0); }

    /** The three forms of Form Transformation, in the order a press changes them: id, name and the effect each gives (Strength + resistance, Speed + haste, Jump + reach by slow fall). */
    public static final String[] FORMS = {"Katana", "Rapier", "Spear"};

    /** The next form after {@code now} (wraps; a negative or unknown value starts at the first). */
    public static int nextForm(int now) { return now < 0 || now + 1 >= FORMS.length ? 0 : now + 1; }

    /** Authority a Potential Release costs: nothing for the Unique (it has the sword's mana price), 20,000 once she is The System Lady (design A1). */
    public static long releaseAuthorityCost(int stage) { return stage >= SystemState.STAGE_LADY ? 20_000L : 0L; }

    /** Authority one Authority Transfer costs (the Lady only). */
    public static final long TRANSFER_COST = 10_000L;

    /** The "she may use this on her own" switches: one bit per cast (bit = cast ordinal), set = OFF. Default all on (mask 0). */
    public static boolean autoOff(long mask, int castIndex) { return castIndex >= 0 && castIndex < Cast.values().length && (mask >>> castIndex & 1L) != 0L; }

    /** The behaviour switches share the mask (bits 56 to 59, set = off): 0 her chatter, 1 Top Priority, 2 Forecast, 3 the sword AI (lane shinso-ui). */
    public static final int SW_CHATTER = 0, SW_TOP_PRIORITY = 1, SW_FORECAST = 2, SW_SWORD_AI = 3, SW_COUNT = 4, SW_BASE = 56;
    public static boolean switchOff(long mask, int sw) { return sw >= 0 && sw < SW_COUNT && (mask >>> (SW_BASE + sw) & 1L) != 0L; }
    public static long toggleSwitch(long mask, int sw) { return sw >= 0 && sw < SW_COUNT ? mask ^ (1L << (SW_BASE + sw)) : mask; }

    public static long toggleAuto(long mask, int castIndex) { return castIndex >= 0 && castIndex < Cast.values().length ? mask ^ (1L << castIndex) : mask; }

    /** The EP ratio target / wielder; a wielder with no EP reads as ratio 1 (a 5 % hit) so nothing is ever erased by accident. */
    public static double epRatio(double targetEp, double wielderEp) { return wielderEp <= 0.0 ? 1.0 : Math.max(0.0, targetEp) / wielderEp; }
}
