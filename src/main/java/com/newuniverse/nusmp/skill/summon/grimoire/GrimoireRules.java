package com.newuniverse.nusmp.skill.summon.grimoire;

/**
 * Why: the grimoire's server rules are pure numbers and checks, kept free of Minecraft classes so they are unit-tested: how fast a player may click, what a card costs to create, how many cards a Create
 * click may make (never more than asked, than the free slots or than the magicules allow), and what two cards make when they fuse (two different types of the same rank whose types fit in the recipe table of
 * chapter 876; the result is the first card of the story with the result's type and that rank).
 */
public final class GrimoireRules {
    private GrimoireRules() {}

    /** At most one click every 5 ticks per player (the server ignores the rest). A clock that went backwards allows the click. */
    public static final int CLICK_GAP_TICKS = 5, MAX_CREATE = 10;

    public static boolean clickAllowed(long now, long last) { return now < last || now - last >= CLICK_GAP_TICKS; }

    /**
     * Why Make is grey, the one rule for the server's "ok" and the book's red line (owner: "grey even with plenty of magicules"): the book used to say "Not found yet" for every card not made before,
     * which hid the real reason, most often missing Summoning Crystals (Rank E and up). Checked in the server's own order: book space, crystals, magicules.
     */
    public static final int MAKE_OK = 0, MAKE_BOOK_FULL = 1, MAKE_CRYSTALS = 2, MAKE_MAGICULES = 3;

    public static int makeBlock(int freeSlots, double magicules, double cost, int crystalsHeld, int crystalsNeeded) {
        if (freeSlots <= 0) return MAKE_BOOK_FULL;
        if (crystalsHeld < crystalsNeeded) return MAKE_CRYSTALS;
        return magicules >= cost ? MAKE_OK : MAKE_MAGICULES;
    }

    /** Magicules to create one card of this rank: the base card price, half as much again for each rank above H. */
    public static double createCost(double baseCost, int rank) {
        double b = Double.isFinite(baseCost) ? Math.max(0.0, baseCost) : 0.0;
        return b * (1.0 + 0.5 * Math.max(0, Math.min(8, rank)));
    }

    /** How many cards one Create click makes: the asked number (1 to 10), cut to the free slots and to what the magicules pay for. */
    public static int createCount(int asked, int freeSlots, double magicules, double unitCost) {
        int want = Math.max(1, Math.min(MAX_CREATE, asked));
        int afford = unitCost > 0 && Double.isFinite(magicules) ? (int) Math.min(Integer.MAX_VALUE, Math.floor(Math.max(0.0, magicules) / unitCost)) : want;
        return Math.max(0, Math.min(want, Math.min(Math.max(0, freeSlots), afford)));
    }

    /** Pages open with the mastery of the skill (owner: not every page at once, like Allen learning his book): Cards and Create from the start, Fuse at 10 %, Army at 20 %, Power (the page that shows your stat buffs and blessings) open from the start, the God page for the Ultimate only. Tabs: 0 cards, 1 create, 2 fuse, 3 army, 4 power, 5 god. */
    public static final double FUSE_AT = 0.10, ARMY_AT = 0.20, POWER_AT = 0.0, OWN_AT = 0.60;
    public static boolean pageOpen(int tab, double mastery, boolean ultimate) {
        return switch (tab) { case 2 -> ultimate || mastery >= FUSE_AT; case 3 -> ultimate || mastery >= ARMY_AT; case 4 -> ultimate || mastery >= POWER_AT; case 5 -> ultimate; default -> true; };
    }

    /** What can be made directly (the anime: Insect and Beast are made, every other kind comes from fusing; the owner's own followers, which are not in the anime, only at 60 % mastery). */
    public static boolean mayCreate(int index, double mastery) {
        if (index < 0 || index >= GrimoireCatalog.TYPE.length) return false;
        return index < GrimoireCatalog.STORY ? GrimoireCatalog.TYPE[index] <= 1 : mastery >= OWN_AT;
    }

    /** Magic stones one card of this rank needs: none up to Rank F, then 1 (E), 2 (D), 3 (C), 4 (B), 5 (A), 6 (S). */
    public static int stones(int rank) { return rank < 3 ? 0 : Math.min(6, rank - 2); }

    /** The same as {@link #createCount(int, int, double, double)} but also cut to the magic stones held. */
    public static int createCount(int asked, int freeSlots, double magicules, double unitCost, int stonesHeld, int stonesPer) {
        int k = createCount(asked, freeSlots, magicules, unitCost);
        return stonesPer > 0 ? Math.min(k, Math.max(0, stonesHeld) / stonesPer) : k;
    }

    /** Per-card Strengthening: the level goes 0 to 6, never more. */
    public static final int MAX_PLUS = 6;
    public static int nextPlus(int now) { return Math.max(0, Math.min(MAX_PLUS, now + 1)); }

    /** The card two free cards make (a catalogue index), or -1: different types of the same rank, a recipe for the types, and a card of the result type and rank in the story. */
    public static int fuseResult(String a, String b) {
        int i = GrimoireCatalog.index(a), j = GrimoireCatalog.index(b);
        if (i < 0 || j < 0 || GrimoireCatalog.RANK[i] != GrimoireCatalog.RANK[j] || GrimoireCatalog.TYPE[i] == GrimoireCatalog.TYPE[j]) return -1;
        if (GrimoireView.named(a, b) != null) return -1;   // the secret fusions come with their own step
        int t = GrimoireView.fuse(GrimoireCatalog.TYPE[i], GrimoireCatalog.TYPE[j]);
        return t < 0 ? -1 : GrimoireCatalog.first(t, GrimoireCatalog.RANK[i]);
    }

    /** A number from a packet is never an index: it must be inside {@code [0, size)} to be used. */
    public static boolean inRange(int n, int size) { return n >= 0 && n < size; }

    /** The order stored for a player: 0 Follow, 1 Attack, 2 Guard, 3 Scout; anything else is Follow. */
    public static int cleanOrder(int n) { return n >= 0 && n <= 3 ? n : 0; }

    /** How far from its owner a follower looks for foes under each order (blocks): Follow 16 as before, Attack 28, Guard 8, Scout 16. */
    public static double engageRange(int order) {
        return switch (cleanOrder(order)) { case 1 -> 28.0; case 2 -> 8.0; default -> 16.0; };
    }
}
