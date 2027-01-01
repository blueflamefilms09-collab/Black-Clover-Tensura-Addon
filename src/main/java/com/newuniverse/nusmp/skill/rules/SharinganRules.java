package com.newuniverse.nusmp.skill.rules;

/** 5.61.0: the Sharingan's tomoe stages as pure numbers. 1-Tomoe 20 % dodge / +15 % mastery, 2-Tomoe 25 % / +20 %, mastered 3-Tomoe 50 % / +25 %; open eyes drain 0.244 % of Aura and Magicules per second. */
public final class SharinganRules {
    private SharinganRules() {}

    public static final double DRAIN_PERCENT_PER_SECOND = 0.244;
    private static final double[] DODGE = {0.20, 0.25, 0.50}, GAIN = {0.15, 0.20, 0.25};

    /** 1, 2 or 3 tomoe: 3 once mastered, 2 from 40 % mastery, else 1. */
    public static int stage(double masteryFrac, boolean mastered) { return mastered ? 3 : masteryFrac >= 0.4 ? 2 : 1; }

    /** The passive toggle gives the 2-Tomoe buff for free, so it counts as stage 2 when the eyes are closed. */
    public static int effectiveStage(int stage, boolean eyesOpen, boolean passiveOn) { return eyesOpen ? stage : (passiveOn && stage >= 3 ? 2 : 0); }

    public static double dodge(int stage) { return stage <= 0 ? 0.0 : DODGE[Math.min(stage, 3) - 1]; }

    public static double masteryGain(int stage) { return stage <= 0 ? 0.0 : GAIN[Math.min(stage, 3) - 1]; }

    /** Points taken from a pool of {@code max} in one second. */
    public static double drain(double max) { return Math.max(0.0, max) * DRAIN_PERCENT_PER_SECOND / 100.0; }
}
