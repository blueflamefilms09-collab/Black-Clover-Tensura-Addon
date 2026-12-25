package com.newuniverse.nusmp.skill.rules;

import com.newuniverse.nusmp.skill.rules.SummonerRules.Family;

/**
 * Why: in Allen's story every card in the grimoire makes him stronger, used or not (pack files 2 and 3). A card gives points by rank (H 1 up to S 9, double with Growth) to the two stats of its type, and
 * a stat's bonus gets close to its top value and never passes it ({@link SummonerPowerRules#blessing}). Which type gives which stats, the top values and the sums are pure numbers, so they are unit-tested here.
 * The Angel gives all six. Luck (the Grass type's second stat) has no top value in the pack: +10 is this mod's choice, in one constant.
 */
public final class SummonerBlessingRules {
    private SummonerBlessingRules() {}

    public enum Stat {
        HEALTH(1.5), ATTACK(1.0), ARMOUR(20.0), SPEED(0.5), MAX_MAGICULE(0.6), MAGICULE_REGEN(1.0), LUCK(10.0);

        /** The top value: +150 % health, +100 % attack, +20 armour, +50 % speed, +60 % max magicules, +100 % magicule regeneration, +10 luck (the pack names no value for luck: ten is this mod's choice, the owner may change it). */
        public final double cap;

        Stat(double cap) { this.cap = cap; }
    }

    /** The stats a type of card gives (file 2: "cards give ..."). */
    public static Stat[] stats(Family f) {
        return switch (f) {
            case INSECT -> new Stat[]{Stat.ARMOUR, Stat.SPEED};
            case BEAST -> new Stat[]{Stat.HEALTH, Stat.ATTACK};
            case BIRD -> new Stat[]{Stat.SPEED, Stat.MAX_MAGICULE};
            case GRASS -> new Stat[]{Stat.MAGICULE_REGEN, Stat.LUCK};
            case STONE -> new Stat[]{Stat.HEALTH, Stat.ARMOUR};
            case FISH -> new Stat[]{Stat.MAX_MAGICULE, Stat.MAGICULE_REGEN};
            case SPIRIT -> new Stat[]{Stat.ARMOUR, Stat.MAX_MAGICULE};
            case DRAGON -> new Stat[]{Stat.ATTACK, Stat.SPEED};
            case ANGEL -> Stat.values();
        };
    }

    /**
     * Points per stat from the cards held: {@code ranks[f.ordinal()]} is the rank index (0 = H ... 8 = S) of the card the player holds for that type, or -1 for none; one card per type for now.
     * The result is indexed by {@link Stat#ordinal()}.
     */
    public static double[] points(int[] ranks, boolean growth) {
        double[] p = new double[Stat.values().length];
        for (Family f : Family.values()) {
            int r = f.ordinal() < ranks.length ? ranks[f.ordinal()] : -1;
            if (r < 0) continue;
            int pts = SummonerPowerRules.cardPoints(r, growth);
            for (Stat s : stats(f)) p[s.ordinal()] += pts;
        }
        return p;
    }

    /** Adds {@code count} cards of one type (0 insect .. 8 angel, 9 god = all stats, as in the grimoire) and rank to the points of each stat. A bad type or count adds nothing. */
    public static void addCards(double[] pts, int type, int rank, int count, boolean growth) {
        if (pts == null || pts.length < Stat.values().length || count <= 0 || type < 0 || type > 9) return;
        Stat[] st = type < Family.values().length ? stats(Family.values()[type]) : Stat.values();
        int per = SummonerPowerRules.cardPoints(rank, growth);
        for (Stat s : st) pts[s.ordinal()] += (double) per * Math.min(count, 1000);
    }

    /** The bonus of one stat: close to its top value, never above it, 0 for no points. */
    public static double bonus(Stat s, double points) { return SummonerPowerRules.blessing(points, s.cap); }
}
