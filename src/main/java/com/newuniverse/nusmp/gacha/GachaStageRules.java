package com.newuniverse.nusmp.gacha;

/**
 * Why: the Unlimited Gacha has two stages, like the anime: the clumsy "garbage" Gift of the first episode (the Unique skill) and the overpowered one it grows into (the Ultimate skill, reached by the normal
 * Unique to Ultimate evolution). This is the pure table of what each stage allows, Minecraft-free and unit tested. {@link Stage#LEGACY} is the old single stage (full ladder, the old costs and caps): it is what
 * everyone gets while the server setting {@code gachaStages} is off, so the old behaviour is one setting away (rule 12). The Unique's ceiling and price multiplier are server settings (the owner can soften the weak stage).
 */
public final class GachaStageRules {
    private GachaStageRules() {}

    public enum Stage { UNIQUE, ULTIMATE, LEGACY }

    /**
     * One stage's numbers. {@code ceiling} is the highest rarity ordinal the stage can give (everything above becomes E, Error), {@code costMult} multiplies the roll price, {@code tenPays} is how many single
     * rolls a ten-roll costs, {@code dailyCap} the rolls a day, the three caps the followers out at once, {@code epShare} scales the owner EP a follower's power is clamped to (stronger or weaker followers).
     */
    public record Table(Stage stage, int ceiling, double costMult, int tenPays, int dailyCap, int capTotal, int capHigh, int capLow, double epShare, String label) { }

    public static final int DEFAULT_UNIQUE_CEILING = GachaRules.Rarity.SR.ordinal();
    public static final double DEFAULT_UNIQUE_COST_MULT = 2.0;

    public static Table table(Stage s, int uniqueCeiling, double uniqueCostMult) {
        return switch (s) {
            case UNIQUE -> new Table(s, Math.max(0, Math.min(GachaRules.Rarity.EX.ordinal(), uniqueCeiling)), Math.max(0.0, uniqueCostMult), GachaRules.TEN, 30, 2, 1, 2, 0.6, "Unique: the Gift, still clumsy");
            case ULTIMATE -> new Table(s, GachaRules.Rarity.EX.ordinal(), 1.0, 3, 200, 6, 2, 4, 1.5, "Ultimate: the Gift unbound");
            case LEGACY -> new Table(s, GachaRules.Rarity.EX.ordinal(), 1.0, 9, GachaRules.DAILY_CAP, GachaRules.CAP_TOTAL, GachaRules.CAP_HIGH, GachaRules.CAP_LOW, 1.0, "Unlimited Gacha");
        };
    }

    /** 6.69.0 (owner): the odds of a single roll at density 6 per 10000 (index = rarity ordinal E, N, R, SR, SSR, SSSR, UR, SUR, EX; E is the remainder). Unique: garbage-heavy, tops out at SSR. Ultimate: never E/N/R. LEGACY keeps the old table. */
    public static final int[] UNIQUE_RATES = {0, 1700, 2500, 4000, 1000, 0, 0, 0, 0};
    public static final int[] ULTIMATE_RATES = {0, 0, 0, 3400, 2800, 2000, 1100, 500, 200};

    public static int[] rates(Stage s) { return s == Stage.UNIQUE ? UNIQUE_RATES : s == Stage.ULTIMATE ? ULTIMATE_RATES : GachaRules.RATE; }

    /** Which stage a holder plays at: the old single stage while the setting is off, else the Ultimate when held, else the Unique. */
    public static Stage stageOf(boolean stagesOn, boolean hasUltimate) { return !stagesOn ? Stage.LEGACY : hasUltimate ? Stage.ULTIMATE : Stage.UNIQUE; }

    /** A roll above the stage's ceiling becomes Error (the same rule as the mana-density cap). */
    public static GachaRules.Rarity clamp(GachaRules.Rarity r, Table t) { return r.ordinal() > t.ceiling() ? GachaRules.Rarity.E : r; }

    /** Magicule price of {@code rolls} rolls (10 = a ten-roll) for a max magicule pool. */
    public static double cost(Table t, double maxMana, int rolls) {
        int charged = rolls == GachaRules.TEN ? t.tenPays() : Math.max(1, rolls);
        return Math.max(0.0, maxMana) * GachaRules.COST_FRACTION * t.costMult() * charged;
    }

    /** Whether a follower of rarity {@code r} fits the stage's caps, given how many of each kind are out. */
    public static boolean fits(Table t, GachaRules.Rarity r, int high, int low) {
        boolean isHigh = r.ordinal() >= GachaRules.Rarity.UR.ordinal();
        if (high + low >= t.capTotal()) return false;
        return isHigh ? high < t.capHigh() : low < t.capLow();
    }

    /** The owner EP a follower's power is measured against at this stage. */
    public static double effectiveEp(Table t, double ownerEp) { return Math.max(0.0, ownerEp) * t.epShare(); }

    /** 6.70.0 (owner): stage pity. {rarity ordinal, every N rolls}: when N rolls in a row stayed below the rarity, the next one is lifted to it. Unique: SSR every 30. Ultimate: SSSR 9, UR 25, SUR 55, EX 135. */
    public static int[][] pity(Stage st) {
        return switch (st) {
            case UNIQUE -> new int[][]{{4, 30}};
            case ULTIMATE -> new int[][]{{5, 9}, {6, 25}, {7, 55}, {8, 135}};
            default -> new int[0][];
        };
    }

    /** The roll after stage pity; {@code counters[k]} = rolls since the k-th tier was last reached, updated in place. Pure. */
    public static int applyPity(Stage st, int rarity, int[] counters) {
        int[][] t = pity(st);
        int out = rarity;
        for (int k = t.length - 1; k >= 0; k--) if (out < t[k][0] && counters[k] + 1 >= t[k][1]) { out = t[k][0]; break; }
        for (int k = 0; k < t.length; k++) counters[k] = out >= t[k][0] ? 0 : counters[k] + 1;
        return out;
    }
}
