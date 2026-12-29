package com.newuniverse.nusmp.devil;

/**
 * Why (5.53.0): the owner's rule that a player cannot hold more devils than a fixed value allows. Every devil has a point value by rank, a player has a capacity, at most 6 Low and 3 Mid may be held, and a contract that
 * would go past the capacity is refused. Pure (no game type), so it is a unit test; the signing code reads the facts and asks here.
 */
public final class DevilCapacity {
    private DevilCapacity() {}

    public static final int DEFAULT_CAPACITY = 10, MAX_LOW = 6, MAX_MID = 3;

    /** Points of a rank: Low 1, Mid 2, High 5, Supreme 7 (NONE 0). */
    public static int points(DevilTier t) {
        return switch (t) { case LOW -> 1; case MID -> 2; case HIGH -> 5; case SUPREME -> 7; default -> 0; };
    }

    /** Null when a devil of rank {@code next} may be added to {@code lows} Low, {@code mids} Mid and {@code used} points already held; else the reason, in words. */
    public static String refusal(DevilTier next, int lows, int mids, int used, int capacity) {
        if (next == DevilTier.LOW && lows >= MAX_LOW) return "you already hold " + MAX_LOW + " Low devils, the most there can be";
        if (next == DevilTier.MID && mids >= MAX_MID) return "you already hold " + MAX_MID + " Mid devils, the most there can be";
        int add = points(next);
        if (used + add > capacity) return "it is worth " + add + " and you hold " + used + " of " + capacity + " (" + Math.max(0, capacity - used) + " free)";
        return null;
    }
}
