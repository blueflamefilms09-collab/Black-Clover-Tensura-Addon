package com.newuniverse.nusmp.arc.nameless;

import java.util.List;

/**
 * Why: the pure rules of floor 2, the Ogre Zombie (a huge horned undead brute of the Floating Island who calls zombie soldiers): two phases (the brute, and ENRAGED at 50% health when his horn
 * cracks), how many soldiers he may have standing, and the rest. No Minecraft type: unit tested.
 */
public final class OgreMath {
    private OgreMath() {}

    public static final int P_BRUTE = 0, P_ENRAGED = 1, PHASES = 2;
    public static final String[] PHASE_NAMES = {"Brute", "Enraged"};
    public static final int SOLDIER_CAP = 4;

    public static final String GORE = "ogre_gore", CHARGE = "ogre_charge", STOMP = "ogre_stomp", SWIPE = "ogre_swipe", ROAR = "ogre_roar", CALL = "ogre_call", RUBBLE = "ogre_rubble", SLAM = "ogre_slam";
    public static final List<String> BOOK = List.of(GORE, CHARGE, STOMP, SWIPE, ROAR, CALL, RUBBLE, SLAM);

    public static int openingPhase(String id) { return RUBBLE.equals(id) ? P_ENRAGED : P_BRUTE; }

    /** The phase from health; never goes back. */
    public static int phaseOf(float healthShare, int current) { return Math.max(current, healthShare <= 0.50f ? P_ENRAGED : P_BRUTE); }

    public static float damageFactor(int phase) { return phase >= P_ENRAGED ? 1.3f : 1.0f; }

    public static double pace(int phase) { return phase >= P_ENRAGED ? 0.7 : 1.0; }

    /** How many soldiers one call raises: up to 3 (4 when enraged), never past the cap in all, never below 0. */
    public static int callCount(int alive, int phase) {
        int want = phase >= P_ENRAGED ? 4 : 3;
        return Math.max(0, Math.min(want, SOLDIER_CAP - Math.max(0, alive)));
    }

    /** The horn charge: how far he runs (to the target, at most 16 blocks, at least 4). */
    public static double chargeDistance(double toTarget) { return Math.max(4.0, Math.min(16.0, toTarget + 2.0)); }
}
