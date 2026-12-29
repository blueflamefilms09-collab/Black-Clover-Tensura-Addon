package com.newuniverse.nusmp.vfx;

/** The seven cores of Blast Ward: where each hovers, and which are gone, packed into one number that travels as the colour of the drawing. Used on both sides; no Minecraft here. */
public final class WardCores {
    private WardCores() {}
    public static final int COUNT = 7, TICKS = 200;
    private static final int MARK = 1 << 12;

    /** Angle of core {@code i}, {@code t} ticks after the cast: 0 = +x, a quarter turn = +z. */
    public static float way(int i, float t) { return 6.2832f * (i + 0.5f * rnd(i, 860)) / COUNT + 0.006f * t * (0.7f + 0.8f * rnd(i, 861)) + 0.30f * (float) Math.sin(0.031f * t * (1 + rnd(i, 862)) + 2 * i); }

    /** The core that is left and nearest to that angle, or -1. */
    public static int nearest(int gone, double angle, float t) {
        int best = -1; double most = -2;
        for (int i = 0; i < COUNT; i++) { double c = Math.cos(way(i, t) - angle); if ((gone >> i & 1) == 0 && c > most) { most = c; best = i; } }
        return best;
    }
    public static int pack(int gone, int last) { return MARK | last << 8 | gone; }
    public static boolean gone(int packed, int i) { return (packed >> i & 1) != 0; }
    public static int last(int packed) { return packed >> 8 & 7; }

    private static float rnd(int n, int salt) { float x = (float) Math.sin(n * 12.9898 + salt * 78.233) * 43758.547f; return x - (float) Math.floor(x); }
}
