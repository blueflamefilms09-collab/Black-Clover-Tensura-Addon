package com.newuniverse.nusmp.wizard;

import com.newuniverse.nusmp.blackclover.Kingdom;
import com.newuniverse.nusmp.blackclover.MagicType;
import com.newuniverse.nusmp.multiverse.Race;
import com.newuniverse.nusmp.multiverse.SocialClass;
import net.minecraft.util.RandomSource;

import java.util.List;
import java.util.Locale;

/** 7.25.0: the odds of the three roads to a grimoire ({@code docs/tower_choice.md}), as pure numbers. The Full Trial keeps {@link Questionnaire}; the other two roads roll here. The game side is {@link WizardSystem}. */
public final class TowerChoice {
    private TowerChoice() {}

    /** The packet sends the ordinal: append only. */
    public enum Road {
        FULL, CHOSEN, FATE;

        public String id() { return name().toLowerCase(Locale.ROOT); }
    }

    /** 7.57.0: the roads an admin left open, one bit per {@link Road}. Never none: with every road shut the Full Trial stays. */
    public static int mask(boolean full, boolean chosen, boolean fate) { return Math.max(1, (full ? 1 : 0) | (chosen ? 2 : 0) | (fate ? 4 : 0)); }

    /** The open roads of a mask, in their usual order; a mask without a known road means all three (a server from before 7.57.0 sends none). */
    public static List<Road> open(int mask) {
        List<Road> out = java.util.Arrays.stream(Road.values()).filter(r -> (mask >> r.ordinal() & 1) != 0).toList();
        return out.isEmpty() ? List.of(Road.values()) : out;
    }

    /** What Fate pays back. {@code percent} more mastery for {@code hours} of play; the big one is EP for good instead. */
    public enum Gift {
        SMALL(10, 1), MEDIUM(25, 3), BIG(0, 0);

        public final int percent, hours;
        Gift(int percent, int hours) { this.percent = percent; this.hours = hours; }

        public String id() { return name().toLowerCase(Locale.ROOT); }
    }

    /** Four leaves in 100 grimoires of the two short roads; the rest have three, never five. */
    public static final int FOUR_LEAVES = 22;
    /** Fate's big gift: this much more EP gained, for good. */
    public static final double BIG_EP = 0.05;

    /** The result of the Chosen Path ({@code wish}) or of Fate ({@code wish} null); null when the wish is not in the pool or the pool is empty. */
    public static Questionnaire.Result result(MagicType wish, List<MagicType> pool, RandomSource rng) {
        if (pool.isEmpty() || wish != null && !pool.contains(wish)) return null;
        MagicType magic = wish != null ? wish : pool.get(rng.nextInt(pool.size()));
        Kingdom kingdom = Kingdom.values()[rng.nextInt(Kingdom.values().length)];
        Race blood = Race.values()[rng.nextInt(Race.values().length)];
        int leaves = rng.nextDouble() < fourChance(kingdom) ? 4 : 3;
        return new Questionnaire.Result(magic, null, null, false, kingdom, blood == Race.DEVIL ? Race.HUMAN : blood, leaves, socialClass(rng.nextInt(100)));
    }

    /** The Heart Kingdom has no four-leaf cover, so the others carry its share: over all grimoires the 22 in 100 the screen promises stays true. */
    static double fourChance(Kingdom k) {
        int able = 0;
        for (Kingdom x : Kingdom.values()) if (hasFour(x)) able++;
        return hasFour(k) ? FOUR_LEAVES / 100.0 * Kingdom.values().length / able : 0;
    }

    private static boolean hasFour(Kingdom k) { return k.coverFor(4) != k.coverFor(3); }

    /** {@code roll} 0..99: Royalty 5, Noble 20, Commoner 45, Peasant 30. */
    static SocialClass socialClass(int roll) { return roll < 5 ? SocialClass.ROYALTY : roll < 25 ? SocialClass.NOBLE : roll < 70 ? SocialClass.COMMONER : SocialClass.PEASANT; }

    /** {@code roll} 0..99: big 5, medium 25, small 70. The big gift comes once per player; after that its share is the medium one. */
    public static Gift gift(int roll, boolean hadBig) { return roll < 5 && !hadBig ? Gift.BIG : roll < 30 ? Gift.MEDIUM : Gift.SMALL; }

    /** For the admin command: the same result with 3 or 4 leaves (a kingdom with no four-leaf cover becomes Clover). */
    static Questionnaire.Result withLeaves(Questionnaire.Result r, int leaves) {
        Kingdom k = leaves == 4 && !hasFour(r.kingdom()) ? Kingdom.CLOVER : r.kingdom();
        return new Questionnaire.Result(r.primary(), r.parentA(), r.parentB(), r.born(), k, r.blood(), leaves, r.social(), r.detail());
    }
}
