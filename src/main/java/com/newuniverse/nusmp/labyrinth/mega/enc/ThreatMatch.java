package com.newuniverse.nusmp.labyrinth.mega.enc;

import com.newuniverse.nusmp.balance.LateGameScaling;

/**
 * Why: Threat Match (docs/labyrinth/threat_match.md): nothing compared a player's power with the floor, so a 1M EP player erased floors made for 10k EP. This is the arithmetic only: the power of a
 * player (the same EP scale and late-game factor their spells already use), the power a floor expects, and what the difference does to monster toughness, monster damage, drops and minds.
 * It only ever goes UP, and a player at or below {@code guardEp} (20,000) is never matched on any floor: the reference is never below the power of that EP. No Minecraft type, unit-tested.
 */
public final class ThreatMatch {
    private ThreatMatch() {}

    /** The deepest floor looked at when asking "where would this party be a fair fight". */
    static final int DEEPEST = 1000;
    /** A matched monster thinks at most this many mind levels above its own floor. */
    public static final int MIND_LEAD = 2;

    public record Params(double share, double healthCap, double damageShare, double damageCap, double dropShare, double guardEp, double epPerFloor, boolean lateOn, double lateBaseline, double lateCap) {
        /** The shipped defaults. */
        public static final Params DEFAULTS = new Params(0.7, 8.0, 0.15, 2.0, 0.5, 20_000, 1_000, true, LateGameScaling.DEFAULT_BASELINE, LateGameScaling.DEFAULT_CAP);
    }

    /** A player's power. Magicule is part of EP, so it never counts for more than the EP: that is what keeps the {@code guardEp} promise exact. */
    public static double power(double ep, double magicule, Params p) {
        double e = Double.isFinite(ep) ? Math.max(0, ep) : 0, m = Double.isFinite(magicule) ? Math.min(e, Math.max(0, magicule)) : 0;
        return BalanceExpect.epScale(e) * LateGameScaling.factor(p.lateOn(), m, p.lateBaseline(), p.lateCap());
    }

    /** The power of a group: half the strongest, half the average, so a weak friend does not hide a strong one and a strong one does not count twice. */
    public static double party(double strongest, double average) { return 0.5 * strongest + 0.5 * average; }

    /** The EP a floor is made for (shown on the floor report). */
    public static double recommendedEp(int floor, Params p) { return p.epPerFloor() * DepthRules.depthOf(floor); }

    /** The power a floor expects; never below the power of {@code guardEp}. */
    public static double reference(int floor, Params p) {
        double ep = Math.max(recommendedEp(floor, p), p.guardEp());
        return power(ep, ep, p);
    }

    public static double ratio(double power, int floor, Params p) { return power / reference(floor, p); }

    /** How many times longer a monster lasts (1 = unchanged). */
    public static double health(double ratio, Params p) { return ratio > 1.0 ? Math.max(1.0, Math.min(p.healthCap(), 1.0 + p.share() * (ratio - 1.0))) : 1.0; }

    /** How many times harder a monster hits a player of this ratio (1 = unchanged). */
    public static double damage(double ratio, Params p) { return ratio > 1.0 ? Math.max(1.0, Math.min(p.damageCap(), 1.0 + p.damageShare() * (ratio - 1.0))) : 1.0; }

    /** The whole number of extra loot rolls for a kill ({@code r} is a uniform 0..1: the fraction is a chance). */
    public static int extraRolls(double health, Params p, double r) {
        double b = Math.max(0.0, p.dropShare() * (health - 1.0));
        int n = (int) Math.floor(b);
        return n + (r < b - n ? 1 : 0);
    }

    /** The shallowest floor whose reference reaches this power ({@link #DEEPEST} when none does). */
    public static int fairFloor(double power, Params p) {
        int lo = 1, hi = DEEPEST;
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            if (reference(mid, p) >= power) hi = mid; else lo = mid + 1;
        }
        return lo;
    }

    /** The mind level of a matched monster: that of the party's fair floor, never below its own and at most {@link #MIND_LEAD} above. */
    public static int mind(int own, int fairMind) { return Math.min(DepthRules.MAX_MIND, Math.max(own, Math.min(own + MIND_LEAD, fairMind))); }
}
