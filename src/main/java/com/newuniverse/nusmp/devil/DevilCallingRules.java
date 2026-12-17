package com.newuniverse.nusmp.devil;

/**
 * Why (5.7.0, owner request): once in a while a devil speaks to a player on its own and offers a contract: a small chance, rolled rarely, never for a player who is busy. All the numbers and decisions
 * are here with no Minecraft type, so they are unit tested; {@link DevilCalling} only asks them. Cost: one roll per eligible player every {@link #DEFAULT_INTERVAL_MINUTES} minutes, nothing else.
 */
public final class DevilCallingRules {
    private DevilCallingRules() {}

    /** The owner asked for 2 percent. */
    public static final double DEFAULT_PERCENT = 2.0;
    public static final int DEFAULT_INTERVAL_MINUTES = 20;
    public static final int MAX_INTERVAL_MINUTES = 1440;
    /** The server looks at its players once a minute (1200 ticks): the interval is counted in these steps. */
    public static final int SWEEP_TICKS = 1200;

    public static double clampPercent(double p) { return Double.isNaN(p) ? DEFAULT_PERCENT : Math.max(0.0, Math.min(100.0, p)); }

    public static int clampMinutes(int m) { return Math.max(1, Math.min(MAX_INTERVAL_MINUTES, m)); }

    public static long intervalTicks(int minutes) { return clampMinutes(minutes) * 1200L; }

    /** True when it is time for this player's next roll: {@code last} is the game time of the last one (0 = never; then the clock starts now and nothing is rolled). */
    public static boolean due(long last, long now, long intervalTicks) { return last > 0 && now >= last && now - last >= intervalTicks; }

    /** The roll: {@code r} is a random number in [0, 1). A percent of 0 never wins and 100 always does. */
    public static boolean wins(double percent, double r) { return r * 100.0 < clampPercent(percent); }

    /** A devil only asks a player who is free: alive, playing (not spectating), with no contract, no ritual running and no offer open. */
    public static boolean eligible(boolean alive, boolean spectator, boolean hasContract, boolean ritual, boolean offerOpen) {
        return alive && !spectator && !hasContract && !ritual && !offerOpen;
    }

    /** Which of {@code n} candidates a random number {@code r} in [0, 1) picks (-1 when there is none). */
    public static int pick(int n, double r) { return n <= 0 ? -1 : Math.min(n - 1, (int) (Math.max(0.0, Math.min(0.999999, r)) * n)); }

    // ---- 6.36.0 (owner request): a call is a held offer, a book that stays an hour, with a chat reminder every 20 minutes (DevilOfferHold)
    public static final int HOLD_MINUTES = 60, REMIND_MINUTES = 20;

    public static long holdTicks() { return HOLD_MINUTES * 1200L; }

    /** True when the held offer ran out: {@code heldAt} is the game time it was made (0 or less = nothing held counts as expired). A clock that went back is not expired (the caller re-anchors it). */
    public static boolean heldExpired(long heldAt, long now) { return heldAt <= 0 || (now >= heldAt && now - heldAt >= holdTicks()); }

    /** True when the next chat reminder is due; {@code lastRemind} is the game time of the last one or of the offer itself. */
    public static boolean remindDue(long lastRemind, long now) { return lastRemind > 0 && now >= lastRemind && now - lastRemind >= REMIND_MINUTES * 1200L; }

    /** Whole minutes left of the hold, rounded up, never below 0. */
    public static int minutesLeft(long heldAt, long now) {
        long left = holdTicks() - Math.max(0, now - heldAt);
        return (int) Math.max(0, (left + 1199) / 1200);
    }

    /** A devil may hold an offer for a player who is free: alive, playing, no ritual, no offer window open and no offer held yet. A player who already has a devil may be called too (the capacity gate is checked by the caller). */
    public static boolean eligibleToHold(boolean alive, boolean spectator, boolean ritual, boolean offerOpen, boolean held) {
        return alive && !spectator && !ritual && !offerOpen && !held;
    }
}
