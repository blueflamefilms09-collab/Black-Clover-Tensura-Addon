package com.newuniverse.nusmp.skill.ofa;

/** The numbers of One For All (docs/owner/mha/one_for_all/design), free of game classes so a plain test can check them. */
public final class OfaRules {
    private OfaRules() {}

    public enum Move { PUNCH, KICK, UPPERCUT, HEADBUTT }

    public static final int MIN = 5, MAX = 100, STEP = 5, REST_TICKS = 60, CHAIN_TICKS = 120, AIR_FORCE_HOLD = 12, FALL_FREE_FROM = 20, WHIP_MOST = 3, FLOAT_TICKS = 400, FLOAT_REST = 40, OVERLOAD_FOES = 4;
    public static final int FX_BLAST = 0, FX_COWL = 1, FX_AIR = 2, FX_SPIN = 3, FX_DROP = 4, FX_BREAK = 5, FX_WHIP = 6, FX_WHIP3 = 7, FX_FLOAT = 8, FX_HOVER = 9, FX_DASH = 10, FX_SENSE = 11, FX_SMOKE = 12, FX_FAJIN = 13, FX_GEAR = 14, FX_SHIFT = 15, FX_DRIVE = 16, FX_OVERLAY = 17, FX_FEINT = 18;

    /** The highest power that costs no health, by mastery 0..1. */
    public static int safe(double mastery) {
        double m = mastery * 100 + 1e-6;
        return m >= 90 ? 45 : m >= 70 ? 38 : m >= 55 ? 30 : m >= 40 ? 20 : m >= 25 ? 15 : m >= 10 ? 8 : 5;
    }

    /** Evolved: 45% at the start, then 60, 80 and 100% at 25, 50 and 75% mastery. */
    public static int safeEvolved(double mastery) {
        double m = mastery * 100 + 1e-6;
        return m >= 75 ? 100 : m >= 50 ? 80 : m >= 25 ? 60 : 45;
    }

    public static int clamp(int power) { return Math.max(MIN, Math.min(MAX, power)); }

    /** One press of the power key and wheel: 5 at a time, so from the odd safe steps (8, 38) it lands on the fives again. */
    public static int step(int power, int up) { return clamp(up > 0 ? (power / STEP + 1) * STEP : ((power + STEP - 1) / STEP - 1) * STEP); }

    public static double smash(int power) { return 3 + 0.15 * power; }
    public static double cost(int power) { return 100 + 500.0 * (power - MIN) / (MAX - MIN); }
    public static double cowlMelee(int power) { return (5 + 0.55 * power) / 100; }
    public static double cowlSpeed(int power) { return 0.6 * power / 100; }
    public static int bullets(double mastery) { return mastery >= 0.70 ? 4 : mastery >= 0.25 ? 2 : 1; }

    /** Health paid for a Smash over the safe power: 0.2% of max health a point. */
    public static float healthCost(int power, int safe, float maxHealth) { return Math.max(0, power - safe) * 0.002f * maxHealth; }

    /** How many parts the toggle of modes offers: Smash, then Blackwhip from 10% mastery, Float from 25%, Danger Sense from 40%, Smokescreen from 55%, Fa Jin from 70%, Gearshift from 90%. */
    /** The next Smash for {@code quarters} of Fa Jin spent: +19, 38, 56, 75%. */
    public static float faJinBonus(int quarters) { return new float[]{0f, 0.19f, 0.38f, 0.56f, 0.75f}[Math.max(0, Math.min(4, quarters))]; }

    public static final int DODGES = 3, DODGE_REFILL = 160;

    /** Danger Sense's charges. {@code full} is the game time at which all are back; one returns every 8 s. A time too far ahead (the world clock was set back) counts as full. */
    public static int dodges(long full, long now) {
        long wait = full - now;
        return wait <= 0 || wait > (long) DODGES * DODGE_REFILL ? DODGES : DODGES - (int) ((wait + DODGE_REFILL - 1) / DODGE_REFILL);
    }

    public static int parts(double mastery) { double m = mastery * 100 + 1e-6; return m >= 90 ? 7 : m >= 70 ? 6 : m >= 55 ? 5 : m >= 40 ? 4 : m >= 25 ? 3 : m >= 10 ? 2 : 1; }
    public static int whips(boolean mastered) { return mastered ? WHIP_MOST : 1; }

    public static Move move(int step) { return Move.values()[Math.floorMod(step, Move.values().length)]; }
    /** Kick and headbutt use no arm: they still work with a Sore Arm and give none. */
    public static boolean usesArm(Move m) { return m == Move.PUNCH || m == Move.UPPERCUT; }
    /** 3 to 6 s, longer the further over the limit. */
    public static int soreTicks(int over) { return 60 + Math.min(60, over * 60 / 55); }
}
