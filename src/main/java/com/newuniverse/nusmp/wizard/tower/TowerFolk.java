package com.newuniverse.nusmp.wizard.tower;

import java.util.List;

/** 7.41.0 (owner): the nine approved people of the great tower and the magic of the grimoire each of them carries. Pure table (no game class), so the unit test reads it. */
public final class TowerFolk {
    private TowerFolk() {}

    /** Look ids of Mage A to H, in the order of {@link TowerMage#look()}; painted by {@code docs/previews/avatar_looks/bodies/make_tower_npcs.py}. */
    public static final List<String> LOOKS = List.of("tower_mage_a", "tower_mage_b", "tower_mage_c", "tower_mage_d", "tower_mage_e", "tower_mage_f", "tower_mage_g", "tower_mage_h");
    /** The magic (a name of {@code MagicType}) of each mage's book, then the Tower Wizard's. All differ. */
    public static final List<String> MAGICS = List.of("WATER", "FLAME", "SHADOW", "STAR", "PLANT", "WIND", "SAND", "LIGHTNING", "CREATION");
    /** The Tower Wizard's place in {@link #MAGICS}; the one mage whose book has four leaves. */
    public static final int WIZARD = 8, FOUR_LEAVES = 3;
}
