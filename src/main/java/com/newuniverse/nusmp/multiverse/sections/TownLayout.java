package com.newuniverse.nusmp.multiverse.sections;

import com.newuniverse.nusmp.multiverse.sections.SectionRules.Section;

/**
 * Why (6.31.0): the pure plan of Clover Town: a plaza with a fountain, two crossing streets and a ring road, houses on a 16-block grid, the Black Bulls' crooked
 * hideout and the Knights' hall. No Minecraft types (TownLayoutTest checks it without a game).
 */
public final class TownLayout {
    private TownLayout() {}

    public static final int GRID = 16, HOUSE = 7, PLAZA = 12, STREET_HALF = 2, RING_IN = 40, RING_OUT = 42;
    /** Lot offsets (in grid cells from the middle) of the two landmarks. */
    public static final int[] HIDEOUT = {-2, -3}, KNIGHTS = {2, -3};

    public static boolean plaza(Section s, int x, int z) { return d2(x - s.cx(), z - s.cz()) <= PLAZA * PLAZA; }

    public static boolean fountain(Section s, int x, int z) { return d2(x - s.cx(), z - s.cz()) <= 9; }

    public static boolean street(Section s, int x, int z) {
        int dx = Math.abs(x - s.cx()), dz = Math.abs(z - s.cz());
        double r = Math.sqrt(d2(dx, dz));
        return dx <= STREET_HALF || dz <= STREET_HALF || (r >= RING_IN && r <= RING_OUT);
    }

    /** The house a column belongs to: {lotX, lotZ, localX 0..6, localZ 0..6}, or null. Lots on the two street axes and the plaza stay free. */
    public static int[] house(Section s, int x, int z) {
        int gx = Math.floorDiv(x - s.cx() + GRID / 2, GRID), gz = Math.floorDiv(z - s.cz() + GRID / 2, GRID);
        if (gx == 0 || gz == 0) return null;
        int lx = s.cx() + gx * GRID - HOUSE / 2, lz = s.cz() + gz * GRID - HOUSE / 2;
        int ox = x - lx, oz = z - lz;
        if (ox < 0 || oz < 0 || ox >= HOUSE || oz >= HOUSE) return null;
        double cx = s.cx() + gx * GRID, cz = s.cz() + gz * GRID;
        if (d2(cx - s.cx(), cz - s.cz()) <= (PLAZA + 6) * (PLAZA + 6)) return null;
        double r = Math.sqrt(d2(cx - s.cx(), cz - s.cz()));
        if (r + HOUSE > s.radius() - 2 || (r >= RING_IN - 5 && r <= RING_OUT + 5)) return null;
        return new int[]{gx, gz, ox, oz};
    }

    public static boolean isHideout(int[] h) { return h[0] == HIDEOUT[0] && h[1] == HIDEOUT[1]; }
    public static boolean isKnights(int[] h) { return h[0] == KNIGHTS[0] && h[1] == KNIGHTS[1]; }

    /** 0 oak, 1 stone brick, 2 white terracotta: by lot. */
    public static int style(int[] h) { return Math.floorMod(h[0] * 31 + h[1] * 17, 3); }

    /** Wall height above the floor: houses 4, the hideout 8, the hall 6. */
    public static int height(int[] h) { return isHideout(h) ? 8 : isKnights(h) ? 6 : 4; }

    /** The door gap: the middle of the side that faces the nearest street (north side when the lot is south of the axis, else south). */
    public static boolean doorGap(int[] h) {
        boolean southSide = h[1] > 0;
        return h[2] == HOUSE / 2 && h[3] == (southSide ? 0 : HOUSE - 1);
    }

    /** The posts where the town's folk stand: on the cross streets, away from the fountain. */
    public static int[][] posts(Section s) {
        return new int[][]{{s.cx() + 16, s.cz() + 3}, {s.cx() - 16, s.cz() - 3}, {s.cx() + 3, s.cz() + 18}, {s.cx() - 3, s.cz() - 18},
                {s.cx() + 30, s.cz() - 3}, {s.cx() - 30, s.cz() + 3}, {s.cx() + 3, s.cz() - 30}, {s.cx() - 3, s.cz() + 30}};
    }

    private static double d2(double a, double b) { return a * a + b * b; }
}
