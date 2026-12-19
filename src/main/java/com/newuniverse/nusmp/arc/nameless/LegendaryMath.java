package com.newuniverse.nusmp.arc.nameless;

import java.util.List;
import java.util.function.DoubleSupplier;

/**
 * Why: the pure rules of floor 9, the Legendary Skeleton (the skeleton knight of the Floating Island): three phases (mounted, on foot, Unleash Potential), the guard that stands for his horse in
 * phase 1 (break it and he is thrown down), the rage that drains his own health in phase 3, and Death Gaze (a 3% heavy bleed, never an instant kill). No Minecraft type: unit tested.
 */
public final class LegendaryMath {
    private LegendaryMath() {}

    public static final int P_MOUNTED = 0, P_FOOT = 1, P_UNLEASHED = 2, PHASES = 3;
    public static final String[] PHASE_NAMES = {"Mounted", "On Foot", "Unleash Potential"};
    public static final float GUARD_MAX = 120f;
    public static final double DEATH_GAZE_CHANCE = 0.03, DRAIN_SHARE_PER_SECOND = 0.004, DRAIN_FLOOR = 0.03;
    public static final int GAZE_TICKS = 160;

    public static final String CHARGE = "knight_charge", TRAMPLE = "knight_trample", LANCE = "knight_lance", COMBO = "knight_combo", CLEAVE = "knight_cleave", WHIRL = "knight_whirl",
            STRIKE = "knight_magic_strike", RUSH = "knight_rush", GAZE = "knight_gaze";
    public static final List<String> BOOK = List.of(CHARGE, TRAMPLE, LANCE, COMBO, CLEAVE, WHIRL, STRIKE, RUSH, GAZE);

    /** The earliest phase a move may be used in. */
    public static int openingPhase(String id) {
        return switch (id) {
            case CHARGE, TRAMPLE, LANCE -> P_MOUNTED;
            case COMBO, CLEAVE, WHIRL, STRIKE, GAZE -> P_FOOT;
            case RUSH -> P_UNLEASHED;
            default -> P_MOUNTED;
        };
    }

    /** The last phase a move may be used in (the mounted moves end when he is thrown down). */
    public static int closingPhase(String id) { return openingPhase(id) == P_MOUNTED ? P_MOUNTED : P_UNLEASHED; }

    /** The phase from health and the guard: the guard breaking (or 75% health) ends phase 1; 30% health starts the rage. Phases never go back. */
    public static int phaseOf(float healthShare, boolean guardBroken, int current) {
        int want = healthShare <= 0.30f ? P_UNLEASHED : (guardBroken || healthShare <= 0.75f) ? P_FOOT : P_MOUNTED;
        return Math.max(current, want);
    }

    /** The damage factor of his blows by phase. */
    public static float damageFactor(int phase) { return phase >= P_UNLEASHED ? 1.5f : 1.0f; }

    /** The pause factor between moves: 1 normally, 0.6 in the rage. */
    public static double pace(int phase) { return phase >= P_UNLEASHED ? 0.6 : 1.0; }

    /** The horse's guard: hits fill it (weighted like the poise of Nameless), a full bar breaks it once. */
    public static final class Guard {
        private float value;
        private boolean broken;

        public boolean hit(float amount) {
            if (broken || !(amount > 0f)) return false;
            value += amount;
            if (value >= GUARD_MAX) { broken = true; return true; }
            return false;
        }

        public boolean broken() { return broken; }
        public float value() { return value; }
        public void restore(boolean wasBroken) { broken = wasBroken; if (wasBroken) value = GUARD_MAX; }
        public void reset() { value = 0f; broken = false; }
    }

    /** The guard weight of a hit: a heavy hit (over 0.4% of his health) counts double, never more than a quarter of the bar. */
    public static float guardOf(float dealt, boolean heavy) { return Math.min(GUARD_MAX * 0.25f, Math.max(0f, dealt) * (heavy ? 2f : 1f) * 0.02f + (heavy ? 6f : 3f)); }

    /** The health he burns in one second of the rage: a share of his maximum, and never below the floor (so he can always be finished). */
    public static float drainStep(float health, float max) {
        float floor = max * (float) DRAIN_FLOOR;
        if (health <= floor) return 0f;
        return Math.min(health - floor, max * (float) DRAIN_SHARE_PER_SECOND);
    }

    /** Death Gaze: one roll per sword hit; chance 0 or less never, NaN never. */
    public static boolean deathGaze(double chance, DoubleSupplier rng) { return chance > 0.0 && rng.getAsDouble() < chance; }
}
