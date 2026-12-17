package com.newuniverse.nusmp.shishou.system;

/**
 * Why: the System Lady's own resource, Authority (design "SYSTEM_LADY_ULTIMATE" section 4), as pure numbers with no game classes. It is computed lazily from a timestamp (nothing ticks): the value stored plus the
 * passive gain since the stamp. Kills and meals add to it; at 0 the lady's modes lock until it is back at {@link #LOCK_UNTIL}. Costs for the modes arrive in the next stages; this stage only earns and shows it.
 */
public final class AuthorityRules {
    private AuthorityRules() {}

    public static final long MAX = 100_000L, LOCK_UNTIL = 10_000L, KILL_GAIN = 2_000L, BOSS_GAIN = 20_000L, STONE_MIN = 500L, STONE_MAX = 5_000L;
    public static final int PASSIVE_PER_SEC = 100, PASSIVE_PER_SEC_MASTERED = 250;

    /** Authority for a meal worth {@code exp}: 500 to 5,000 by grade (the stone's experience value). */
    public static long stoneGain(long exp) { return Math.max(STONE_MIN, Math.min(STONE_MAX, exp)); }

    public static long clamp(long v) { return Math.max(0L, Math.min(MAX, v)); }

    /**
     * The value at {@code now}: {@code base} at {@code stamp}, plus the passive gain of the ticks between them that are not inside the released window [{@code relFrom}, {@code relTo}] (no passive gain while
     * Potential Release runs). Time going backwards or an empty window changes nothing.
     */
    public static long value(long base, long stamp, long now, long relFrom, long relTo, boolean mastered) {
        if (now <= stamp) return clamp(base);
        long ticks = now - stamp;
        long overlap = Math.max(0L, Math.min(now, relTo) - Math.max(stamp, relFrom));
        ticks -= Math.min(ticks, overlap);
        long perSec = mastered ? PASSIVE_PER_SEC_MASTERED : PASSIVE_PER_SEC;
        return clamp(base + ticks * perSec / 20L);
    }

    /** A bar that reached 0 is locked until it climbs back to {@link #LOCK_UNTIL}. */
    public static boolean locked(boolean wasLocked, long value) { return value <= 0L || (wasLocked && value < LOCK_UNTIL); }
}
