package com.newuniverse.nusmp.shishou.system;

/**
 * Why (owner request 5, 7.x): Potential Release is only for a wielder who has fully mastered the Shinso System skill, and the first mastered release is what evolves the Unique into the Ultimate (the System Lady).
 * These are the pure rules (no game classes): when a release is allowed, when it starts the story, and how much mastery each thing earns, as a share of the skill's own max so it holds whatever the max is.
 * Everything is a small compare or multiply; nothing ticks. A server setting ({@code progress.requireShinsoMastery}) restores the old behaviour (release always allowed, story only at a quarter of the health).
 */
public final class SystemGate {
    private SystemGate() {}

    /** Mastery shares (of the skill's max). A rank-up is the big one: ranks 5 to 30 alone fill the bar, presses and kills only make it quicker. */
    public static final double PER_RANK = 0.04, PER_PRESS = 0.001, PER_KILL = 0.0005, PER_BOSS = 0.004, PER_STONE_VALUE = 1.0 / 110_000.0, MEAL_CAP = 0.01;

    /** May Potential Release be used? With the gate off (old behaviour) always; with it on only when the Shinso System is mastered. */
    public static boolean releaseAllowed(boolean gateOn, boolean mastered) { return !gateOn || mastered; }

    /** Does this release start the story that evolves the Unique into the Ultimate. Old behaviour (gate off): only at or below a quarter of the health. Gate on: any release of a mastered System. */
    public static boolean startsStory(boolean gateOn, boolean mastered, int stage, boolean sceneRunning, double healthFraction) {
        if (stage != SystemState.STAGE_SHINSO || sceneRunning) return false;
        return gateOn ? mastered : healthFraction <= 0.25;
    }

    /** Mastery gained for a meal of this stone value (small, capped). */
    public static double mealShare(long value) { return Math.max(0.0, Math.min(MEAL_CAP, value * PER_STONE_VALUE)); }

    /** Mastery points for a share of the max (never negative, never more than the max itself). */
    public static double points(double share, double max) { return Math.max(0.0, Math.min(max, share * Math.max(0.0, max))); }

    /** Whole percent of mastery for the screens and the refusal line (0 to 100). */
    public static int percent(double mastery, double max) { return max <= 0.0 ? 0 : (int) Math.max(0.0, Math.min(100.0, Math.floor(mastery * 100.0 / max))); }

    /** The refusal line for a locked release. */
    public static String lockedLine(int percent) { return "《Potential Release is locked: master the Shinso System first (" + percent + "%).》"; }
}
