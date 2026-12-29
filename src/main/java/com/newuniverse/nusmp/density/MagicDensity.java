package com.newuniverse.nusmp.density;

/**
 * Why (owner, 6.42.0): mana density is one idea for the whole mod, not a private number of the Unlimited Gacha. This is its shared, pure home (no Minecraft types): the density of a place
 * (1 to 6), the server override (game rule {@code animeMultiverseDensityOverride}, 0 = off), the player's own "wide" switch, and what they resolve to. Any system that wants a density
 * (gacha rarity cap today, others later) calls {@link #resolve}. Pure and unit tested.
 */
public final class MagicDensity {
    private MagicDensity() {}

    public static final int MIN = 1, MAX = 6;
    /** A player who opens the gift wide (ignores the place) pays this many times the magicule. */
    public static final int WIDE_COST_MULT = 3;

    /** The density of a place: Mega-Dungeon and linked worlds 6, End 5, Nether 4, deep dark 4, other dimensions 2, overworld by height (surface 1, y 0-49 2, deeper 3). */
    public static int placeTier(String dimensionPath, boolean deepDark, int y) {
        if (dimensionPath.equals("linked_worlds") || dimensionPath.equals("mega_dungeon")) return 6;
        if (dimensionPath.equals("the_end")) return 5;
        if (dimensionPath.equals("the_nether")) return 4;
        if (!dimensionPath.equals("overworld")) return 2;
        if (deepDark) return 4;
        return y >= 50 ? 1 : y >= 0 ? 2 : 3;
    }

    /** The density that applies: a server override of 1..6 wins, else the player's wide switch gives 6, else the place. */
    public static int resolve(int place, int serverOverride, boolean wide) {
        if (serverOverride >= MIN && serverOverride <= MAX) return serverOverride;
        return wide ? MAX : clamp(place);
    }

    /** True when the wide switch is actually changing something (it costs extra only then). */
    public static boolean widePays(int place, int serverOverride, boolean wide) {
        return wide && !(serverOverride >= MIN && serverOverride <= MAX) && clamp(place) < MAX;
    }

    public static int clamp(int d) { return Math.max(MIN, Math.min(MAX, d)); }
}
