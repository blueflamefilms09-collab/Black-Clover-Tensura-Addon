package com.newuniverse.nusmp.cloak;

/** The squad armour the Cloak Table can sew: a robe set for each squad, in the order of {@code SquadStyle}. The price of a piece is its own crafting recipe. Pure. */
public final class SquadGear {
    private SquadGear() {}

    private static final String[] SETS = {"golden_dawn_mantle", "silver_eagle_cloak", "crimson_lion_mantle", "blue_rose_robe", "black_bull_robe", "aqua_deer_robe", "green_mantis_robe", "purple_orca_robe", "coral_peacock_robe"};
    private static final String[] PIECES = {"_hood", "", "_leggings", "_boots"};

    public static int squads() { return SETS.length; }
    public static boolean exists(int squad, int piece) { return squad >= 0 && squad < SETS.length && piece >= 0 && piece < PIECES.length; }
    /** The id (without the namespace) of a piece, which is also its recipe's: 0 hood, 1 robe, 2 leggings, 3 boots. */
    public static String item(int squad, int piece) { return SETS[squad] + PIECES[piece]; }
}
