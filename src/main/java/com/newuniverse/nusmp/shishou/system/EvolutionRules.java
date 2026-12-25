package com.newuniverse.nusmp.shishou.system;

/**
 * Why (owner, 7.x): Evolution points also come from kills. The worth of a kill depends on how strong the victim is compared with the wielder (EP ratio; a victim far above him pays a lot, a weak one almost nothing), and
 * killing the same kind of creature again and again pays less: each repeat is worth 10 % less, after 10 counted kills of one kind it pays nothing until 2 in-game days have passed since the last counted one. Points
 * are counted in hundredths and carried, so small kills add up. Pure, no game classes; the per-kind tracker is one long (tick of the last counted kill << 4 | count).
 */
public final class EvolutionRules {
    private EvolutionRules() {}

    public static final int REPEAT_LIMIT = 10, MAX_TYPES = 64;
    public static final long LOCK_TICKS = 48_000L;                         // 2 in-game days
    public static final int MAX_KILL_HUNDREDTHS = 2_000;                   // one kill never pays more than 20 points

    /** Victim strength against the wielder: EP when both are known, else health (a victim at the wielder's own health reads as 1). */
    public static double ratio(double victimEp, double wielderEp, double victimHealth, double wielderHealth) {
        if (victimEp > 0.0 && wielderEp > 0.0) return victimEp / wielderEp;
        return Math.max(0.0, victimHealth) / Math.max(20.0, wielderHealth);
    }

    /** Hundredths of a point for a first kill of a victim this strong (a mouse nothing, an equal one a point, a giant 20). */
    public static int baseHundredths(double ratio) {
        if (ratio < 0.1) return 0;
        if (ratio < 0.5) return 10;
        if (ratio < 1.0) return 40;
        if (ratio < 2.0) return 100;
        if (ratio < 5.0) return 300;
        if (ratio < 20.0) return 800;
        return MAX_KILL_HUNDREDTHS;
    }

    /** Percent of the base paid for the (count+1)-th kill of one kind: 100, 90, ... 10, then 0 from the 10th counted kill on. */
    public static int repeatPercent(int count) { return count >= REPEAT_LIMIT ? 0 : Math.max(0, 100 - 10 * Math.max(0, count)); }

    public static long pack(long tick, int count) { return (Math.max(0L, tick) << 4) | (Math.max(0, Math.min(15, count))); }
    public static long tickOf(long packed) { return packed >>> 4; }
    public static int countOf(long packed) { return (int) (packed & 15L); }

    /** The result of one kill: the new tracker value and the hundredths it paid. */
    public record Result(long packed, int hundredths) {}

    /** Applies one kill of a kind whose tracker is {@code packed} (0 = never): resets after 2 days of quiet, pays the repeat share, and does not refresh the lock when nothing is paid. */
    public static Result kill(long packed, long now, int baseHundredths) {
        int count = packed == 0L || now - tickOf(packed) >= LOCK_TICKS ? 0 : countOf(packed);
        int pct = repeatPercent(count);
        int gained = Math.min(MAX_KILL_HUNDREDTHS, baseHundredths * pct / 100);
        if (pct <= 0 || baseHundredths <= 0) return new Result(count == 0 ? 0L : packed, 0);
        return new Result(pack(now, count + 1), gained);
    }
}
