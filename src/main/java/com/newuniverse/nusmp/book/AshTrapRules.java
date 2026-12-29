package com.newuniverse.nusmp.book;

/** Why: the arithmetic of a waiting ash trap ({@link AshTraps}), without the game. */
public final class AshTrapRules {
    private AshTrapRules() {}

    public static final int LIFE_SECONDS = 300, PER_PLAYER = 3, SERVER_CAP = 120;

    /** How many of the oldest traps go so that one more fits. */
    public static int makeRoom(int have, int allowed) { return Math.max(0, have + 1 - Math.max(1, allowed)); }

    /** A trap has {@code charges} left and {@code spells} enter while a foe does or does not set it off: how many charges go now. */
    public static int spent(int charges, int spells, boolean set) { return Math.min(Math.max(0, charges), spells > 0 ? spells : set ? 1 : 0); }

    /** Does a spell that covers {@code r} blocks round its centre touch the trap? A spell round the caster's own body is a shield or a search, not a strike. */
    public static boolean covers(double distToTrap, double distToCaster, double r) { return r <= 8 && distToCaster > 1.5 && distToTrap <= r; }

    /** Distance of point p to the segment a-b, squared. */
    public static double toSegmentSqr(double px, double py, double pz, double ax, double ay, double az, double bx, double by, double bz) {
        double dx = bx - ax, dy = by - ay, dz = bz - az, len = dx * dx + dy * dy + dz * dz;
        double t = len < 1e-9 ? 0 : Math.max(0, Math.min(1, ((px - ax) * dx + (py - ay) * dy + (pz - az) * dz) / len));
        double x = ax + dx * t - px, y = ay + dy * t - py, z = az + dz * t - pz;
        return x * x + y * y + z * z;
    }
}
