package com.newuniverse.nusmp.skill.rules;

/**
 * Why: the God arts of Summoner of Beginnings (pack file 3) cost Spirit Power, not magicules, and wait. Their price, wait, the God step they need and their fixed numbers are pure, so they live here and are
 * unit-tested. An art needs the step where the bar is big enough for its price (1,000 per step), and King's Territory is also fixed to the 75 % step by the pack. Append-only: the id is used in commands.
 */
public final class SummonerArtRules {
    private SummonerArtRules() {}

    public enum Art {
        GRAND_MUSTER("grand_muster", 800, 1200, 0, false),
        KINGS_TERRITORY("kings_territory", 2000, 3600, 3, false),
        ALL_AWAKEN("all_awaken", 2500, 4800, 0, false),
        PHOENIX_PACT("phoenix_pact", 3000, 36000, 0, true),
        DESCENT_OF_RION("descent_of_rion", 5000, 24000, 0, false);

        public final String id;
        public final int cost, waitTicks, fixedStep;
        public final boolean passive;

        Art(String id, int cost, int waitTicks, int fixedStep, boolean passive) { this.id = id; this.cost = cost; this.waitTicks = waitTicks; this.fixedStep = fixedStep; this.passive = passive; }

        /** The lowest God step whose bar holds the price, or the pack's fixed step if that is higher. */
        public int requiredStep() { return Math.max(fixedStep, (cost + 999) / 1000 - 1); }
    }

    public static Art byId(String id) {
        if (id == null) return null;
        for (Art a : Art.values()) if (a.id.equalsIgnoreCase(id.trim())) return a;
        return null;
    }

    public enum Check { OK, NO_ULTIMATE, STEP_TOO_LOW, NOT_ENOUGH_SPIRIT, WAITING, PASSIVE }

    /** Whether the art may be cast now: {@code waitLeft} ticks still to wait (0 or less = ready). */
    public static Check check(Art art, int godStep, int spirit, long waitLeft) {
        if (godStep < 0) return Check.NO_ULTIMATE;
        if (art.passive) return Check.PASSIVE;
        if (godStep < art.requiredStep()) return Check.STEP_TOO_LOW;
        if (waitLeft > 0) return Check.WAITING;
        if (spirit < art.cost) return Check.NOT_ENOUGH_SPIRIT;
        return Check.OK;
    }

    public static final int MUSTER_MAX = 12, MUSTER_TICKS = 1200;
    public static final double TERRITORY_RADIUS = 30.0, TERRITORY_DAMAGE = 1.3, TERRITORY_COOLDOWN = 0.5;
    public static final int TERRITORY_TICKS = 600, AWAKEN_GAP_TICKS = 4, AWAKEN_MAX = 24;
    public static final double PHOENIX_HEALTH = 0.5;
    public static final int PHOENIX_PROTECT_TICKS = 60;

    /** Whether the Phoenix Pact catches this blow: it is deadly, the bar holds the price, the step is high enough and the wait is over. */
    public static boolean phoenixCatches(float incoming, float healthAndAbsorb, int godStep, int spirit, long waitLeft) {
        return incoming >= healthAndAbsorb && check(Art.PHOENIX_PACT, godStep, spirit, waitLeft) == Check.PASSIVE
                && godStep >= Art.PHOENIX_PACT.requiredStep() && waitLeft <= 0 && spirit >= Art.PHOENIX_PACT.cost;
    }
}
