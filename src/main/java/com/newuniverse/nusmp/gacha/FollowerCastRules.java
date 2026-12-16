package com.newuniverse.nusmp.gacha;

import com.newuniverse.nusmp.skill.rules.TidecallerRules;

/**
 * Why (6.16.0): which of its skills the Wavecaller Adept follower casts and how often, pure and tested. The follower uses the same six moves, ranges and damage factors as the player's Tidecaller's Dominion
 * ({@link TidecallerRules}) but pays no magicules; instead one global gap of {@link #GAP} ticks between any two casts and the move's own cooldown (x{@link #SLOW} slower than the player's). Worst case
 * per cast: {@link #MAX_FOES} damage calls and {@link #MAX_PACKETS} effect packets; at most one cast per 40 ticks per follower, one follower of this card per owner.
 */
public final class FollowerCastRules {
    private FollowerCastRules() {}

    public static final int GAP = 40, MAX_FOES = 8, MAX_PACKETS = 4;
    public static final double SLOW = 1.5, SEARCH = 18.0;

    public static int cooldown(int mode) { return (int) Math.round(TidecallerRules.cooldownTicks(mode, false) * SLOW); }

    /** Damage of a cast: the follower's own hit damage x the move's factor x the server scale. */
    public static double damage(int mode, double followerDamage, double scale) {
        return Math.max(0, followerDamage) * TidecallerRules.damage(mode, 1.0, 1.0, false) * Math.max(0, scale);
    }

    /**
     * The move to cast, or -1. {@code cd} holds the ticks left per mode; {@code dist} is the distance to the target, {@code foesNear} how many foes stand within 5 blocks of it, {@code ownerHp} the owner's
     * health share. Order: shield a hurt owner, sweep a pack, close a gap, pearls at range, lash by default.
     */
    public static int pick(int[] cd, double dist, int foesNear, float ownerHp, int gapLeft) {
        if (gapLeft > 0) return -1;
        if (ownerHp < 0.5f && cd[TidecallerRules.BARRIER] <= 0) return TidecallerRules.BARRIER;
        if (foesNear >= 3 && cd[TidecallerRules.TSUNAMI] <= 0 && dist <= TidecallerRules.range(TidecallerRules.TSUNAMI, false)) return TidecallerRules.TSUNAMI;
        if (foesNear >= 2 && cd[TidecallerRules.MAELSTROM] <= 0 && dist <= TidecallerRules.range(TidecallerRules.MAELSTROM, false)) return TidecallerRules.MAELSTROM;
        if (dist > 10 && dist <= 18 && cd[TidecallerRules.DASH] <= 0) return TidecallerRules.DASH;
        if (dist > 5 && dist <= TidecallerRules.range(TidecallerRules.SALVO, false) && cd[TidecallerRules.SALVO] <= 0) return TidecallerRules.SALVO;
        if (dist <= TidecallerRules.range(TidecallerRules.LASH, false) && cd[TidecallerRules.LASH] <= 0) return TidecallerRules.LASH;
        return -1;
    }
}
