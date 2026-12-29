package com.newuniverse.nusmp.book;

/** The numbers of Time Magic's gifts, its ward and its theft (owner, 2026-12-29). Pure, tested. */
final class TimeRules {
    private TimeRules() {}

    /** The buff pages that became passives; the bit is their place in the saved "switched off" mask, so only append. */
    enum Gift {
        ACCELERATION("acceleration"), FUTURE("future_sight"), SECOND("borrowed_second");

        final String page;

        Gift(String page) { this.page = page; }

        int bit() { return 1 << ordinal(); }

        String key() { return "Gift_" + page; }

        static Gift of(String page) {
            for (Gift g : values()) if (g.page.equals(page)) return g;
            return null;
        }
    }

    /** Runs a gift now? Below full mastery until its time is over, with full mastery always, unless the player switched it off. */
    static boolean active(boolean mastered, boolean off, long until, long now) { return mastered ? !off : now < until; }

    static final int SECOND_EVERY = 80, SECOND_EVERY_MASTERED = 60;
    static final int WARD_TICKS = 120, WARD_TICKS_MASTERED = 200, SWORDS = 12, RETURN_WAIT = 200, MEMORY = 600;
    static final int RETURN_FOES = 10, RETURN_BLOWS = 6;
    static final float RETURN_RAW = 4.5f;

    /** What each foe takes when {@code blows} remembered blows go back: six at most, together one signature hit (27 against the usual 26). */
    static float returned(int blows) { return RETURN_RAW * Math.min(RETURN_BLOWS, Math.max(0, blows)); }

    /** The blows of the last thirty seconds, newest last, at most {@link #SWORDS}. */
    static long[] remember(long[] old, long now) {
        int from = 0;
        while (from < old.length && old[from] < now - MEMORY) from++;
        from = Math.max(from, old.length - SWORDS + 1);
        long[] out = new long[old.length - from + 1];
        System.arraycopy(old, from, out, 0, old.length - from);
        out[out.length - 1] = now;
        return out;
    }

    static int fresh(long[] blows, long now) {
        int n = 0;
        for (long b : blows) if (b >= now - MEMORY && b <= now) n++;
        return n;
    }

    /** A cooldown that stands is made longer, one that is over stays over. */
    static int later(int cooldown, int seconds) { return cooldown <= 0 ? 0 : cooldown + seconds; }

    static int sooner(int cooldown, int seconds) { return Math.max(0, cooldown - seconds); }
}
