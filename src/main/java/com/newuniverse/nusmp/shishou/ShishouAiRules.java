package com.newuniverse.nusmp.shishou;

/**
 * Why (owner, lane shinso-ui, item 10): the numbers of the sword AI: when his wielder is not controlling him (he is thrown by Telekinesis or flies as a minion) he picks the hostile creature with the HIGHEST EP in reach as his own
 * target and attacks it. Pure, no game classes. Bounded: one look (one box query, at most {@link #CAP} creatures kept) every {@link #GAP} ticks per sword, within {@link #range} blocks (never more than {@link #MAX_RANGE}); a target
 * is only picked while he has none that is still valid, so it never flips between foes.
 */
public final class ShishouAiRules {
    private ShishouAiRules() {}

    public static final int GAP = 10, CAP = 24, MIN_RANGE = 16, MAX_RANGE = 48, TELL_GAP = 100;

    /** The reach of the look: at least the thought-link reach of {@link #MIN_RANGE} blocks, otherwise the minion leash of the settings, never more than {@link #MAX_RANGE}. */
    public static int range(int minionLeash) { return Math.max(MIN_RANGE, Math.min(MAX_RANGE, minionLeash)); }

    /** The index of the strongest candidate: the highest EP, the nearest of equal ones; -1 when there are none. */
    public static int best(double[] ep, double[] distSq) {
        int n = Math.min(ep.length, distSq.length), at = -1;
        for (int i = 0; i < n; i++) {
            if (at < 0 || ep[i] > ep[at] || ep[i] == ep[at] && distSq[i] < distSq[at]) at = i;
        }
        return at;
    }

    /** A creature Tensura does not know gets an EP read from its health, so a boss still beats a pig: five per hit point. */
    public static double fallbackEp(double maxHealth) { return Math.max(0.0, maxHealth) * 5.0; }
}
