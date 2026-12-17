package com.newuniverse.nusmp.multiverse.sections;

import com.newuniverse.nusmp.multiverse.sections.SectionRules.Section;

/**
 * Why (6.32.0, owner: "Build Hage village"): the pure plan of Hage, the small farming village at the edge of the Clover Kingdom: a stone well in the middle, two dirt
 * paths, the little church on the north path with its bell tower (the orphanage Asta grew up in), six cottages and four wheat plots with a water row. No Minecraft types.
 */
public final class HageLayout {
    private HageLayout() {}

    public static final int GRID = 12, HOUSE = 7, CH_W = 11, CH_D = 12;

    public static boolean well(Section s, int x, int z) { return d2(x - s.cx(), z - s.cz()) <= 4; }
    public static boolean water(Section s, int x, int z) { return d2(x - s.cx(), z - s.cz()) <= 1; }
    public static boolean path(Section s, int x, int z) { return Math.abs(x - s.cx()) <= 1 || Math.abs(z - s.cz()) <= 1; }

    /** {ox 0..10, oz 0..11} inside the church's footprint (north of the well, door on its south side), or null. */
    public static int[] church(Section s, int x, int z) {
        int ox = x - (s.cx() - CH_W / 2), oz = z - (s.cz() - 6 - CH_D);
        return ox < 0 || oz < 0 || ox >= CH_W || oz >= CH_D ? null : new int[]{ox, oz};
    }

    public static boolean churchDoor(int[] c) { return c[1] == CH_D - 1 && c[0] >= CH_W / 2 - 1 && c[0] <= CH_W / 2 + 1; }
    public static boolean tower(int[] c) { return c[0] >= 4 && c[0] <= 6 && c[1] <= 2; }
    public static int churchHeight(int[] c) { return tower(c) ? 11 : 6; }

    /** Cottage cell like TownLayout.house: {gx, gz, ox, oz}. Six cottages: the south row and the two corners of the north row. */
    public static int[] house(Section s, int x, int z) {
        int gx = Math.floorDiv(x - s.cx() + GRID / 2, GRID), gz = Math.floorDiv(z - s.cz() + GRID / 2, GRID);
        boolean ok = (gz == 1 && (gx == -2 || gx == -1 || gx == 1 || gx == 2)) || (gz == -1 && (gx == -2 || gx == 2));
        if (!ok) return null;
        int ox = x - (s.cx() + gx * GRID - HOUSE / 2), oz = z - (s.cz() + gz * GRID - HOUSE / 2);
        if (ox < 0 || oz < 0 || ox >= HOUSE || oz >= HOUSE) return null;
        return new int[]{gx, gz, ox, oz};
    }

    /** {ox 0..8, oz 0..6} of a wheat plot (row gz=2, columns gx = -2,-1,1,2), or null. */
    public static int[] plot(Section s, int x, int z) {
        int gx = Math.floorDiv(x - s.cx() + GRID / 2, GRID);
        if (gx == 0 || Math.abs(gx) > 2) return null;
        int ox = x - (s.cx() + gx * GRID - 4), oz = z - (s.cz() + 2 * GRID - 3);
        return ox < 0 || oz < 0 || ox >= 9 || oz >= 7 ? null : new int[]{ox, oz};
    }

    private static double d2(double a, double b) { return a * a + b * b; }
}
