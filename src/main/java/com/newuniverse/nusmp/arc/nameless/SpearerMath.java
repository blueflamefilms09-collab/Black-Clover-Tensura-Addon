package com.newuniverse.nusmp.arc.nameless;

import java.util.List;

/**
 * Why: the pure rules of floor 8, the Elder Zombie Greater Spearer (a red-haired, scarred undead spear woman of the Floating Island): three phases (spear, chains at 60% health, fury at 25%), undead
 * regeneration that only works while nobody has hurt her for a while (a stalling player is punished, an attacking one is not), and the pull of her chain. No Minecraft type: unit tested.
 */
public final class SpearerMath {
    private SpearerMath() {}

    public static final int P_SPEAR = 0, P_CHAINS = 1, P_FURY = 2, PHASES = 3;
    public static final String[] PHASE_NAMES = {"Spear", "Chains", "Fury"};
    public static final int REGEN_QUIET_TICKS = 160;
    public static final double REGEN_SHARE_PER_SECOND = 0.003, PULL_MAX = 14.0;

    public static final String THRUST = "spearer_thrust", TRIPLE = "spearer_triple", SWEEP = "spearer_sweep", LEAP = "spearer_leap", CHAIN_SWEEP = "spearer_chain_sweep",
            CHAIN_PULL = "spearer_chain_pull", RAIN = "spearer_rain", SNARE = "spearer_snare";
    public static final List<String> BOOK = List.of(THRUST, TRIPLE, SWEEP, LEAP, CHAIN_SWEEP, CHAIN_PULL, RAIN, SNARE);

    public static int openingPhase(String id) {
        return switch (id) {
            case CHAIN_SWEEP, CHAIN_PULL, SNARE -> P_CHAINS;
            case RAIN -> P_FURY;
            default -> P_SPEAR;
        };
    }

    /** The phase from health; phases never go back. */
    public static int phaseOf(float healthShare, int current) {
        int want = healthShare <= 0.25f ? P_FURY : healthShare <= 0.60f ? P_CHAINS : P_SPEAR;
        return Math.max(current, want);
    }

    public static float damageFactor(int phase) { return phase >= P_FURY ? 1.35f : 1.0f; }

    public static double pace(int phase) { return phase >= P_FURY ? 0.6 : phase == P_CHAINS ? 0.85 : 1.0; }

    /** Health she regains in one second: only when she has not been hurt for {@link #REGEN_QUIET_TICKS}, a small share of her maximum, never above full. */
    public static float regenStep(float health, float max, long now, long lastHurt) {
        if (now - lastHurt < REGEN_QUIET_TICKS || health >= max) return 0f;
        return Math.min(max - health, max * (float) REGEN_SHARE_PER_SECOND);
    }

    /** How far a chain pull drags a target towards her: all the way to 2 blocks of her, never more than {@link #PULL_MAX}; 0 when already close. */
    public static double pullDistance(double distance) {
        if (distance <= 2.5) return 0.0;
        return Math.min(PULL_MAX, distance - 2.0);
    }
}
