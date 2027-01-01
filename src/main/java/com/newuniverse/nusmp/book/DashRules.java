package com.newuniverse.nusmp.book;

/** How far a dash gets: walked outwards from the caster, so a wall ends it (before, only the landing place was looked at). Pure, tested by {@code DashRulesTest}. */
public final class DashRules {
    private DashRules() {}

    /** The step, thinner than a player is wide: not even a glass pane fits between two places looked at. */
    public static final double STEP = 0.5;
    /** Over a single block a dash still runs, so rough ground does not end it. */
    static final double[] LIFTS = {0, 0.5, 1};

    @FunctionalInterface public interface Free { boolean at(double along, double lift); }

    /** {distance, lift} of the furthest place that is reached without a wall in between, or null when that is less than {@code min}. */
    public static double[] reach(double dist, double min, Free free) {
        double[] best = null;
        for (double d = Math.min(STEP, dist); ; d = Math.min(d + STEP, dist)) {
            double lift = -1;
            for (double l : LIFTS) if (free.at(d, l)) { lift = l; break; }
            if (lift < 0) break;
            best = new double[]{d, lift};
            if (d >= dist) break;
        }
        return best == null || best[0] < min ? null : best;
    }

    /** The old rule: the furthest place with room, whatever stands in between. */
    static double[] landing(double dist, double min, Free free) {
        for (double d = dist; d >= min; d -= STEP) if (free.at(d, 0)) return new double[]{d, 0};
        return null;
    }
}
