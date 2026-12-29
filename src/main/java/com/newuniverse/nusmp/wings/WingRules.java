package com.newuniverse.nusmp.wings;

/**
 * Why: the owner wants armour with wings to fly like a flying race of Tensura, but slower and weaker until it is upgraded. The numbers and the tiring of the wings without the game; {@link WingFlight} is the
 * game side. Creative flight has a speed of 0.05. Pure, unit tested.
 */
public final class WingRules {
    private WingRules() {}

    public static final int MAX_LEVEL = 3;
    private static final float[] SPEED = {0.020f, 0.028f, 0.036f, 0.045f};
    private static final int[] SECONDS = {10, 20, 40, 0};
    /** What one step costs at the anvil: the item, how many, and the experience levels. */
    private static final String[] ITEM = {"minecraft:phantom_membrane", "minecraft:breeze_rod", "minecraft:elytra"};
    private static final int[] COUNT = {8, 8, 1}, XP = {5, 10, 20};
    /** Rest on the ground gives the air time back this many times as fast as flying spends it. */
    public static final int REST = 4;

    public static int level(int l) { return Math.max(0, Math.min(MAX_LEVEL, l)); }

    public static float speed(int level) { return SPEED[level(level)]; }

    /** Seconds in the air before the wings tire; 0 = they never do. */
    public static int seconds(int level) { return SECONDS[level(level)]; }

    /** What the step from this level to the next costs; null, 0 and 0 at the top. */
    public static String item(int level) { return level(level) == MAX_LEVEL ? null : ITEM[level(level)]; }

    public static int count(int level) { return level(level) == MAX_LEVEL ? 0 : COUNT[level(level)]; }

    public static int xp(int level) { return level(level) == MAX_LEVEL ? 0 : XP[level(level)]; }

    /** How tired the wings are: ticks of air time spent. {@code out}: they gave way and must rest completely before they lift again. */
    public record Air(int used, boolean out) {
        public static final Air FRESH = new Air(0, false);

        public Air step(boolean flying, boolean grounded, int ticks, int level) {
            int limit = seconds(level) * 20;
            if (limit == 0) return FRESH;
            int u = flying ? used + ticks : grounded ? Math.max(0, used - ticks * REST) : used;
            return u == 0 ? FRESH : new Air(Math.min(u, limit), out || u >= limit);
        }

        /** Whole seconds left in the air. */
        public int left(int level) { return Math.max(0, (seconds(level) * 20 - used + 19) / 20); }
    }
}
