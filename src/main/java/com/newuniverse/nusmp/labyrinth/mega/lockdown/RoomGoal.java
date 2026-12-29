package com.newuniverse.nusmp.labyrinth.mega.lockdown;

import java.util.Locale;

/**
 * Why: a room that locks used to ask the same thing every time, "kill all of it". The goal says what opens its doors instead: beat the waves (as before), stand in a circle, break the
 * crystals, stay alive for a time, or kill the marked elite. It is drawn once from the sector's seed and the room's id, so a room asks the same thing after a restart. Pure.
 */
public enum RoomGoal {
    WAVES, HOLD, CRYSTALS, SURVIVE, HUNT;

    /** How long the circle must be held, and how long a party must last, in ticks. */
    public static final int HOLD_TICKS = 400, SURVIVE_TICKS = 900;
    public static final int CRYSTALS_MOST = 3, CRYSTAL_HITS = 4, CIRCLE = 4;
    /** New groups that may come while the goal is open; after them the room stays quiet. */
    public static final int MORE_GROUPS = 3;
    /** The share of each of the four new goals: usually, and on the floors where every locked room has one. */
    static final double SHARE = 0.15, ALWAYS = 0.25;

    /** {@code each} is the share of each new goal (0: always the waves); normally four rooms in ten keep the waves. The room of the floor's marked elite keeps the waves: that elite must be killed, not sent away. */
    static RoomGoal pick(long sectorSeed, int roomId, double each, boolean holdsMarkedElite) {
        if (holdsMarkedElite) return WAVES;
        for (int i = 1; i < 5; i++) if (LockdownMath.chanceOk(sectorSeed ^ 0x60A1L, roomId, each * i)) return values()[i];
        return WAVES;
    }

    /** Ticks this goal counts, 0 when it does not count time. */
    public int ticks() { return this == HOLD ? HOLD_TICKS : this == SURVIVE ? SURVIVE_TICKS : 0; }

    public static RoomGoal byName(String s) {
        for (RoomGoal g : values()) if (g.id().equals(s)) return g;
        return WAVES;
    }

    public String id() { return name().toLowerCase(Locale.ROOT); }

    static boolean inCircle(double cx, double cz, double x, double z) { return (x - cx) * (x - cx) + (z - cz) * (z - cz) <= CIRCLE * CIRCLE; }
}
