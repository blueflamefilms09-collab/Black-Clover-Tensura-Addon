package com.newuniverse.nusmp.realm.game;

/** Why (5.44.0): the numbers and arena table of the Temple Battle Royale (design pack, section 5), pure so a test pins them. Coordinates are relative to the Hidden Sea Temple's origin. */
public final class TempleGameRules {
    private TempleGameRules() {}

    public static final int LOBBY_TICKS = 600, GAME_TICKS = 12000, MAX_PLAYERS = 8;
    public static final int DESPAIR_FROM = 3600, DESPAIR_SPAN = 3600;
    public static final double DESPAIR_CHANCE = 0.30;
    public static final int STONES_WIN = 8, STONES_DESPAIR = 24;

    /** An arena of the maze (x, z of the centre, floor stand y, radius the sealed player may roam) and the priest who waits there. */
    public record Arena(String name, String priest, int x, int y, int z, int radius) {}

    public static final Arena[] ARENAS = {
            new Arena("Sand Garden", "Anglerfish Priest", -32, 2, 65, 16),
            new Arena("Solution Cave", "Dolphin Priest", -32, 2, 88, 14),
            new Arena("Mangrove Forest", "Swordfish Priest", 32, 2, 65, 16),
            new Arena("Tide Pool", "Hammerhead Priest", 32, 2, 88, 14)};

    /** The Rest Hall in the priests' quarters: defeated players sleep here, out of the game, at 1 health. */
    public static final int[] REST = {0, 1, -66};
    /** Where the invaders appear: the board of Gifso's arena. */
    public static final int[] INVASION = {0, 2, 65};

    /** 5.49.0: the wish a winner may make (one pick, within five minutes). The ids are what the clickable buttons send. */
    public static final String[] WISHES = {"stones", "gear", "vitality", "sigil"};
    public static final int WISH_TICKS = 6000;

    public static boolean validWish(String id) { for (String w : WISHES) if (w.equals(id)) return true; return false; }

    public static Arena arenaFor(int playerIndex) { return ARENAS[Math.floorMod(playerIndex, ARENAS.length)]; }

    /** Players sealed in their arena may not stray beyond its radius (plus a little). */
    public static boolean outside(Arena a, double dx, double dz) { return Math.hypot(dx, dz) > a.radius() + 2; }

    /** A priest's health grows with the number of players in his arena (1 = 120, up to 4 = 300). */
    public static float priestHealth(int players) { return 120f + 60f * Math.min(Math.max(players, 1) - 1, 3); }

    /** The tick (from the start) at which the Despair Night invasion falls, or -1 for none; {@code roll} and {@code spanRoll} are 0..1. */
    public static int despairAt(double roll, double spanRoll) { return roll < DESPAIR_CHANCE ? DESPAIR_FROM + (int) (spanRoll * DESPAIR_SPAN) : -1; }

    public static int stones(boolean despair) { return despair ? STONES_DESPAIR : STONES_WIN; }

    /** 5.51.0: Vetto's Despair form starts when his health is at or below this share of the maximum. */
    public static final float DESPAIR_FORM_BELOW = 0.5f;
    /** The roar weakens players within this many blocks, for this many ticks. */
    public static final double ROAR_RADIUS = 40.0;
    public static final int ROAR_TICKS = 200;

    /** True when Beast Magic should give way to the Despair form (once). */
    public static boolean despairForm(boolean already, float health, float max) { return !already && max > 0f && health <= max * DESPAIR_FORM_BELOW; }
}
