package com.newuniverse.nusmp.gacha;

/**
 * Why (6.11.0): the pure rules of the Unlimited Gacha: rarity ladder E..EX, rates, the mana-density cap, pity, the roll cost and caps, the rank-up shards and how strong a follower is. No Minecraft types, so every number is
 * unit tested. Rates are in 1/10000 and are the dossier's density-6 table; a place with lower density turns anything above its cap into E (Error), as in the anime.
 */
public final class GachaRules {
    private GachaRules() {}

    public enum Rarity {
        E, N, R, SR, SSR, SSSR, UR, SUR, EX;
        public static Rarity of(int i) { return values()[Math.max(0, Math.min(values().length - 1, i))]; }
    }

    /** Base rates at density 6 (1/10000), index = rarity ordinal. Sums to 10000. */
    public static final int[] RATE = {2000, 3000, 2500, 1400, 700, 269, 100, 30, 1};
    /** Highest rarity ordinal each density (1..6) can give. */
    public static final int[] DENSITY_CAP = {Rarity.R.ordinal(), Rarity.SR.ordinal(), Rarity.SSR.ordinal(), Rarity.SSSR.ordinal(), Rarity.UR.ordinal(), Rarity.EX.ordinal()};
    public static final int UR_HARD_PITY = 60, SUR_SOFT_PITY = 150, SUR_HARD_PITY = 200;
    public static final int DAILY_CAP = 100, SINGLE_COOLDOWN_TICKS = 200, TEN_COOLDOWN_TICKS = 1200, TEN = 10;
    public static final double COST_FRACTION = 0.02;
    public static final int CAP_HIGH = 1, CAP_LOW = 3, CAP_TOTAL = 4, SERVER_MAX = 60;
    public static final double EP_CLAMP = 0.5;
    public static final int MAX_STARS = 5;
    /** A follower exists only from this rarity up (owner: followers start at single S rank). */
    public static final Rarity FIRST_FOLLOWER = Rarity.SR;
    public static final int[] SHARDS = {0, 1, 2, 5, 10, 25, 100, 400, 0};
    public static final int[] RECOVER_TICKS = {0, 2400, 2400, 2400, 2400, 3600, 12000, 72000, 0};

    /** 6.63.0 (owner): the wait after a fall depends on the player's mastery of the Gift (0..1) and the follower's trust (0..99): none of both = the full base (one hour for the top rarity), both maxed = a tenth. */
    public static long recoverTicks(int rarityOrdinal, double mastery, int trust) {
        int i = Math.max(0, Math.min(RECOVER_TICKS.length - 1, rarityOrdinal));
        double m = Math.max(0.0, Math.min(1.0, mastery)), t = Math.max(0, Math.min(99, trust)) / 99.0;
        double factor = Math.max(0.1, 1.0 - 0.55 * m - 0.35 * t);
        return Math.max(1200L, Math.round(RECOVER_TICKS[i] * factor));
    }

    public static int density(int density) { return Math.max(1, Math.min(6, density)); }
    public static int cap(int density) { return DENSITY_CAP[density(density) - 1]; }

    /** Result of one roll. {@code r} is a uniform number in [0, 10000); {@code pityUr}/{@code pitySur} are rolls since the last UR+/SUR+ (counted only at the matching density). */
    public static Rarity roll(int r, int density, int pityUr, int pitySur) { return roll(r, density, pityUr, pitySur, 10_000); }

    /** 6.64.0 (owner): the top rarities are not locked behind density any more: a roll above the place's cap survives with this chance (per 10000) at density 1..6; at the cap or below it is irrelevant. Whole percentages (owner, 6.65.2): 10, 25, 40, 55, 70 and 80 percent at density 1..6 (density 6 has no cap, so its 80 only matters if a tier above EX is ever added). */
    public static final int[] LUCKY = {1000, 2500, 4000, 5500, 7000, 8000};

    /** Same, with {@code luck} in [0, 10000): a second draw that decides whether an above-cap result survives (10000 = never, the old behaviour). */
    public static Rarity roll(int r, int density, int pityUr, int pitySur, int luck) { return roll(r, density, pityUr, pitySur, luck, RATE); }

    /** Same with the stage's own rate table (per 10000, index = rarity ordinal; E is the remainder). */
    public static Rarity roll(int r, int density, int pityUr, int pitySur, int luck, int[] rates) {
        Rarity got = ladder(r, density, pitySur, luck, rates);
        if (density(density) >= 5 && pityUr + 1 >= UR_HARD_PITY && got.ordinal() < Rarity.UR.ordinal()) return Rarity.UR;
        return got;
    }

    private static Rarity ladder(int r, int density, int pitySur, int luck, int[] rates) {
        int d = density(density);
        int sur = rates[Rarity.SUR.ordinal()];
        if (d >= 6 && pitySur >= SUR_SOFT_PITY) sur = Math.min(10000, sur + 200 * (pitySur - SUR_SOFT_PITY + 1));
        if (d >= 6 && pitySur + 1 >= SUR_HARD_PITY) sur = 10000;
        int[] rate = rates.clone();
        rate[Rarity.SUR.ordinal()] = sur;
        int edge = 10000;
        for (int i = rate.length - 1; i >= 1; i--) {
            edge -= rate[i];
            if (r >= edge) return luck < LUCKY[d - 1] ? Rarity.of(i) : clampToCap(Rarity.of(i), d);
        }
        return Rarity.E;
    }

    public static Rarity clampToCap(Rarity r, int density) { return r.ordinal() > cap(density) ? Rarity.E : r; }

    /** The 10th roll of a ten-pull is at least SR when the place can give it. */
    public static Rarity tenGuarantee(Rarity r, int density) {
        if (r.ordinal() >= Rarity.SR.ordinal() || cap(density) < Rarity.SR.ordinal()) return r;
        return Rarity.SR;
    }

    /** 6.69.0 (owner): the last roll of an Ultimate ten-roll is at least {@code min} (SSR) when the place can give it. */
    public static Rarity tenGuarantee(Rarity r, int density, Rarity min) {
        if (r.ordinal() >= min.ordinal() || cap(density) < min.ordinal()) return r;
        return min;
    }

    public static boolean isFollower(Rarity r) { return r.ordinal() >= FIRST_FOLLOWER.ordinal() && r != Rarity.EX; }

    public static int[] nextPity(Rarity r, int density, int pityUr, int pitySur) {
        int ur = r.ordinal() >= Rarity.UR.ordinal() ? 0 : (density >= 5 ? pityUr + 1 : pityUr);
        int sur = r.ordinal() >= Rarity.SUR.ordinal() ? 0 : (density >= 6 ? pitySur + 1 : pitySur);
        return new int[] {ur, sur};
    }

    public static double cost(double maxMana, int rolls) { return maxMana * COST_FRACTION * Math.max(1, rolls == TEN ? 9 : rolls); }

    /** A card level's EP (level x 1000) clamped to a share of the owner's EP. */
    public static double power(int level, double ownerEp) {
        double raw = level * 1000.0;
        return ownerEp <= 0 ? Math.min(raw, 50_000.0) : Math.min(raw, ownerEp * EP_CLAMP);
    }

    public static double hp(double power, int stars) { return (20.0 + 40.0 * Math.log10(1.0 + power / 1000.0)) * (1.0 + 0.1 * stars); }
    public static double damage(double power, int stars) { return (3.0 + 5.0 * Math.log10(1.0 + power / 1000.0)) * (1.0 + 0.1 * stars); }

    public static int capHigh(Rarity r) { return r.ordinal() >= Rarity.UR.ordinal() ? CAP_HIGH : CAP_LOW; }

    /** Whether a new follower of rarity {@code r} fits the owner's caps, given how many of each kind are out. */
    public static boolean fits(Rarity r, int high, int low) {
        boolean isHigh = r.ordinal() >= Rarity.UR.ordinal();
        if (high + low >= CAP_TOTAL) return false;
        return isHigh ? high < CAP_HIGH : low < CAP_LOW;
    }

    public static int dayOf(long millis) { return (int) (millis / 86_400_000L); }

    /** 6.77.3 (owner: mastery of the Gift is too easy to farm): the mastery a roll batch gives, never more than dailyPct percent of the skill's maximum per day. */
    public static double masteryGain(double perRoll, int rolls, double maxMastery, double gainedToday, double dailyPct) {
        double want = Math.max(0.0, perRoll) * Math.max(0, rolls);
        double room = Math.max(0.0, maxMastery * Math.max(0.0, dailyPct) / 100.0 - Math.max(0.0, gainedToday));
        return Math.min(want, room);
    }
}
