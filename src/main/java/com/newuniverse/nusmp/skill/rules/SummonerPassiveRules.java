package com.newuniverse.nusmp.skill.rules;

/**
 * Why: the 14 passives of the Summoner (pack file 4) open at fixed shares of mastery and each has an on/off switch on the Power page. Which passive opens when, who has it, the numbers of each
 * (+4 % per type in the field, one star per 100 kills, +5 % a star, the 25 % shared with Stone followers, 8 followers for the Unbroken Line, 30 % health for First Summoner) and the switch bits are pure,
 * so they are unit-tested. Passives 1 to 5 belong to the Unique (the Ultimate keeps them), 6 to 14 to Summoner of Beginnings. The order and ids are the pack's and the grimoire's. Append-only.
 */
public final class SummonerPassiveRules {
    private SummonerPassiveRules() {}

    public enum P {
        OPEN_BOOK("open_book", 0.0, false), QUIET_HANDS("quiet_hands", 0.10, false), SPARE_PAGE("spare_page", 0.25, false), MANY_EYES("many_eyes", 0.40, false), SHARED_BURDEN("shared_burden", 0.70, false),
        MARCHING_ORDER("marching_order", 0.0, true), HARMONY("harmony", 0.10, true), VETERANS("veterans", 0.20, true), LAST_WORD("last_word", 0.30, true), CHAIN("chain", 0.40, true),
        ECHO("echo", 0.50, true), WINGS("wings", 0.60, true), UNBROKEN("unbroken", 0.80, true), FIRST("first", 1.0, true);

        public final String id;
        public final double opensAt;
        public final boolean ultimateOnly;

        P(String id, double opensAt, boolean ultimateOnly) { this.id = id; this.opensAt = opensAt; this.ultimateOnly = ultimateOnly; }
    }

    public static P byId(String id) {
        if (id == null) return null;
        for (P p : P.values()) if (p.id.equals(id)) return p;
        return null;
    }

    /** Whether the passive is open: the Ultimate-only ones need the Ultimate, and all need their share of the skill's own mastery ({@code mastered} opens the last one). */
    public static boolean open(P p, boolean ultimate, double masteryFrac, boolean mastered) {
        if (p.ultimateOnly && !ultimate) return false;
        if (p == P.FIRST) return mastered;
        return masteryFrac >= p.opensAt - 1.0e-9;
    }

    /** The switches are stored as the bits of the passives that are OFF, so a new player has everything on. */
    public static boolean on(int offMask, P p) { return (offMask & (1 << p.ordinal())) == 0; }

    public static int toggled(int offMask, P p, boolean wantOn) { return wantOn ? offMask & ~(1 << p.ordinal()) : offMask | (1 << p.ordinal()); }

    // ---- numbers
    public static final double MARCH_PER_TYPE = 0.04, STAR_BONUS = 0.05, SHARED_SHARE = 0.25, FIRST_HEALTH = 0.30;
    public static final int MAX_TYPES = 10, KILLS_PER_STAR = 100, MAX_STARS = 5, UNBROKEN_FOLLOWERS = 8;
    public static final int SPARE_PAGE_TICKS = 600, KING_TICKS = 1200, HARMONY_TICKS = 400, FIRST_TICKS = 200, FIRST_WAIT_TICKS = 1200, QUIET_RADIUS = 8, EYES_RADIUS = 48;
    public static final double HARMONY_HIT = 8.0, HARMONY_RANGE = 10.0, ECHO_HIT = 1.5;

    /** Marching Order: +4 % damage for each different type in the field, at most +40 %. */
    public static double marching(int distinctTypes) { return 1.0 + MARCH_PER_TYPE * Math.max(0, Math.min(MAX_TYPES, distinctTypes)); }

    /** Veteran Cards: one star per 100 kills, at most five. */
    public static int stars(int kills) { return Math.max(0, Math.min(MAX_STARS, kills / KILLS_PER_STAR)); }

    public static double starFactor(int stars) { return 1.0 + STAR_BONUS * Math.max(0, Math.min(MAX_STARS, stars)); }

    /** Shared Burden: how much of a blow goes to the Stone followers (0 when there are none). */
    public static float sharedPart(float amount, boolean stoneFollowers) { return stoneFollowers && amount > 0f ? amount * (float) SHARED_SHARE : 0f; }

    /** First Summoner: under 30 % health after the blow, and not again for a minute. */
    public static boolean firstTriggers(float healthAfter, float maxHealth, long now, long readyAt) {
        return maxHealth > 0f && healthAfter / maxHealth < FIRST_HEALTH && (now >= readyAt || readyAt - now > 40_000L);
    }
}
