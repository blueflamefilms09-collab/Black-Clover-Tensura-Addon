package com.newuniverse.nusmp.client.ui.kit;

/**
 * Why: the one silhouette of the "World Seal" look (docs/owner/handoff/ui/DESIGN_LANGUAGE.md) as pure numbers, so it is unit tested without the game: a plate whose top-left and bottom-right corners are cut deep
 * and the other two nearly square, and a ribbon tab with a swallow tail. Drawn row by row with flat fills ({@link SealKit}); no texture, no allocation.
 */
public final class SealGeom {
    private SealGeom() {}

    /** The small cut that goes with a deep cut {@code c}. */
    public static int small(int c) { return Math.max(2, c / 4); }

    /** How far row {@code y} (0..h-1) of a plate with deep cut {@code c} is pulled in on the left. */
    public static int insetLeft(int y, int h, int c) {
        if (y < c) return c - y;                                   // top-left: deep
        int d = small(c);
        return y >= h - d ? y - (h - d) + 1 : 0;                   // bottom-left: small
    }

    /** The same on the right. */
    public static int insetRight(int y, int h, int c) {
        int d = small(c);
        if (y < d) return d - y;                                   // top-right: small
        return y >= h - c ? y - (h - c) + 1 : 0;                   // bottom-right: deep
    }

    /** How far row {@code y} of a ribbon of height {@code h} is pulled in at its right end (the swallow tail, deepest in the middle). */
    public static int tail(int y, int h) {
        int mid = (h - 1) / 2;
        return Math.max(0, (mid - Math.abs(y - mid)) / 2);
    }
}
