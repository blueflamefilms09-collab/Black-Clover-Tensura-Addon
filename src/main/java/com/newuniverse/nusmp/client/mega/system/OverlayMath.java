package com.newuniverse.nusmp.client.mega.system;

/** The small colour and scanline arithmetic shared by the dungeon's pop-up lines and floor report. Pure. */
public final class OverlayMath {
    private OverlayMath() {}

    /** The vertical creep of the scanlines: one pixel every three ticks, wrapped to the line spacing. */
    public static int scanOffset(float time, int spacing) {
        int s = Math.max(1, spacing);
        int v = (int) Math.floor(time / 3f) % s;
        return v < 0 ? v + s : v;
    }

    /** A colour at a given opacity (0..1) as an ARGB int. */
    public static int withAlpha(int rgb, float a) {
        return Math.round(Math.max(0f, Math.min(1f, a)) * 255f) << 24 | (rgb & 0xFFFFFF);
    }

    /** Vanilla draws text whose alpha byte is under 4 as fully opaque, so such a colour must not be drawn at all. */
    public static boolean drawable(int argb) { return (argb >>> 24) >= 8; }
}
