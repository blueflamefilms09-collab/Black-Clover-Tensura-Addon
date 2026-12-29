package com.newuniverse.nusmp.book;

/**
 * Why (owner): Black Asta comes in two steps. From half Anti-Magic mastery on the page gives the HALF Devil Union (the times and limits the page always had); with full mastery Nacht Faust teaches the
 * FULL one: talk to him, the devil-binding (beat Liebe), the training (stay standing against his Unite Mode while in the half form). Pure, so the unit test plays every step.
 */
public final class AstaUnionRules {
    private AstaUnionRules() {}

    /** CLASSIC = the rule is off, everything as before it. */
    public enum Stage { CLASSIC, LOCKED, HALF, FULL }

    /** The steps of Nacht's quest. */
    public static final int NONE = 0, BINDING = 1, TRAINING = 2, DONE = 3;

    /** The share of the Anti-Magic mastery that opens the half form and marks the right hand. */
    public static final double HALF_AT = 0.5;

    /** The training: how long the half form may be let go in one go before the fight ends, and the length bounds. */
    public static final int FORM_GRACE_TICKS = 60;

    public enum Training { RUN, WON, LET_GO }

    public static Stage stage(boolean on, double mastery, boolean lord, boolean keptHalf, boolean full) {
        if (!on) return Stage.CLASSIC;
        if (full && lord) return Stage.FULL;
        return lord || keptHalf || full || mastery + 1e-9 >= HALF_AT ? Stage.HALF : Stage.LOCKED;
    }

    /** Does Nacht have something to say about the union: a mastered book, and the full form not learned yet. */
    public static boolean nachtHelps(Stage stage, boolean lord) { return stage == Stage.HALF && lord; }

    /** The step after a won fight; a fight that does not belong to the step changes nothing. */
    public static int won(int step, int fight) { return step == fight && (step == BINDING || step == TRAINING) ? step + 1 : step; }

    /** One second of the training. */
    public static Training training(int foughtTicks, int goalTicks, int outOfFormTicks) {
        if (outOfFormTicks > FORM_GRACE_TICKS) return Training.LET_GO;
        return foughtTicks >= goalTicks ? Training.WON : Training.RUN;
    }

    /** The right hand turns black and red at the half mark and stays so, whatever the mastery does afterwards. */
    public static boolean hand(boolean had, double mastery, boolean lord) { return had || lord || mastery + 1e-9 >= HALF_AT; }

    /** What the client needs for the page's text, in one number: bit 0 kept half, bit 1 full, from bit 2 on the step. */
    public static int pack(boolean keptHalf, boolean full, int step) { return (keptHalf ? 1 : 0) | (full ? 2 : 0) | step << 2; }
    public static boolean packedHalf(int bits) { return (bits & 1) != 0; }
    public static boolean packedFull(int bits) { return (bits & 2) != 0; }
    public static int packedStep(int bits) { return bits >> 2 & 3; }
}
