package com.newuniverse.nusmp.client.ui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;

/**
 * Why: one scroll helper for the mod's screens (the Gacha grid first, others adopt it one by one): a vertical offset that follows the mouse wheel, is
 * clamped to the content, and a slim scrollbar. The maths is pure ({@link #clamp}, {@link #thumb}) and unit tested; only {@link #bar} touches drawing.
 * Client only, no state beyond one int per screen.
 */
public final class UiScroll {
    private int offset;
    public static final int STEP = 18;

    public int offset() { return offset; }

    public void reset() { offset = 0; }

    /** Applies a wheel turn (positive wheel = up) and clamps to the content; returns true when the view moved. */
    public boolean wheel(double wheel, int contentH, int viewH) {
        int before = offset;
        offset = clamp(offset - (int) Math.signum(wheel) * STEP, contentH, viewH);
        return offset != before;
    }

    public void limit(int contentH, int viewH) { offset = clamp(offset, contentH, viewH); }

    public static int clamp(int off, int contentH, int viewH) { return Mth.clamp(off, 0, Math.max(0, contentH - viewH)); }

    /** {top offset, height} of the bar thumb inside a track of {@code viewH}; height at least 12. Content that fits has a thumb as tall as the track. */
    public static int[] thumb(int off, int contentH, int viewH) {
        if (contentH <= viewH || contentH <= 0) return new int[]{0, viewH};
        int h = Math.max(12, viewH * viewH / contentH), span = viewH - h;
        return new int[]{span * off / (contentH - viewH), h};
    }

    private boolean grabbed;
    private int grabDy;

    /** The offset that puts the thumb's top at {@code thumbTop} (pixels from the track top); pure, so the drag maths is tested. */
    public static int offsetFor(int thumbTop, int contentH, int viewH) {
        if (contentH <= viewH) return 0;
        int span = viewH - thumb(0, contentH, viewH)[1];
        if (span <= 0) return 0;
        return clamp((int) Math.round(thumbTop * (double) (contentH - viewH) / span), contentH, viewH);
    }

    /** A press on the bar (a little wider than it is drawn): grabs the thumb, or jumps there when the track was hit. True when the press was on the bar. */
    public boolean press(double mx, double my, int barX, int top, int viewH, int contentH) {
        if (contentH <= viewH || mx < barX - 4 || mx > barX + 8 || my < top || my >= top + viewH) return false;
        int[] t = thumb(offset, contentH, viewH);
        grabDy = my >= top + t[0] && my < top + t[0] + t[1] ? (int) my - (top + t[0]) : t[1] / 2;
        grabbed = true;
        offset = offsetFor((int) my - grabDy - top, contentH, viewH);
        return true;
    }

    /** A mouse drag after {@link #press}: moves the view with the thumb. True while the thumb is held. */
    public boolean drag(double my, int top, int viewH, int contentH) {
        if (!grabbed) return false;
        offset = offsetFor((int) my - grabDy - top, contentH, viewH);
        return true;
    }

    public boolean release() { boolean was = grabbed; grabbed = false; return was; }

    /** Draws the bar on the right edge of the view (nothing when the content fits). */
    public void bar(GuiGraphics g, int x, int y, int viewH, int contentH) {
        if (contentH <= viewH) return;
        int[] t = thumb(offset, contentH, viewH);
        g.fill(x, y, x + 3, y + viewH, 0x55000000);
        g.fill(x, y + t[0], x + 3, y + t[0] + t[1], 0xCCFFD070);
    }
}
