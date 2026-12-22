package com.newuniverse.nusmp.client.ui.kit;

import com.newuniverse.nusmp.client.ui.theme.UiMath;
import com.newuniverse.nusmp.client.ui.theme.UiThemeOptions;
import net.minecraft.client.gui.GuiGraphics;

/**
 * Why: the shared kit of the new look ({@code visual.newUi}): the notched plate, the World Seal, the ribbon tab, the star-track bar and the boot-up ({@link GrimoireBoot}), core skin "Night Slate". Flat fills only (rule 26: our own
 * shapes, no texture, nothing from another mod), stateless, no per-frame allocation. Cost per call, in fills: plate about h + 6 (the fills of a row merge into one outside the cut rows), seal about 100,
 * ribbon about 3 x its height, bar about its width / 6.
 */
public final class SealKit {
    private SealKit() {}

    public static final int BG = 0x0B1020, PLATE = 0x141C34, PLATE2 = 0x1D294A, LINE = 0xD9B36A, HI = 0xFFF1C9, TEXT = 0xECF0FA, DIM = 0x9EAAC6, ACCENT = 0x48D4FF, ACCENT2 = 0x7C5CE0, RIBBON = 0x212F56;
    /** The length of the boot-up in ticks (2.4 s). */
    public static final float BOOT = GrimoireBoot.LENGTH;

    private static final float[] COS = new float[48], SIN = new float[48];

    static {
        for (int i = 0; i < 48; i++) {
            COS[i] = (float) Math.cos(i * Math.PI / 24);
            SIN[i] = (float) Math.sin(i * Math.PI / 24);
        }
    }

    public static boolean on() { return UiThemeOptions.newUi(); }

    private static int argb(int rgb, float a) { return UiMath.withAlpha(rgb, a); }

    /** The plate: fill, a 1 px line round the whole silhouette. */
    public static void plate(GuiGraphics g, int x, int y, int w, int h, int c, int fill, int line, float a) {
        c = Math.max(2, Math.min(c, Math.min(w, h) / 2));
        int d = SealGeom.small(c), f = argb(fill, a), l = argb(line, a);
        int flat0 = c, flat1 = h - c;                                              // the rows with no cut at all: one fill and two edges
        if (flat1 > flat0) {
            g.fill(x, y + flat0, x + w, y + flat1, f);
            g.fill(x, y + flat0, x + 1, y + flat1, l);
            g.fill(x + w - 1, y + flat0, x + w, y + flat1, l);
        }
        for (int row = 0; row < h; row++) {
            if (row == flat0 && flat1 > flat0) row = flat1;
            int x0 = x + SealGeom.insetLeft(row, h, c), x1 = x + w - SealGeom.insetRight(row, h, c);
            g.fill(x0, y + row, x1, y + row + 1, f);
            g.fill(x0, y + row, x0 + 1, y + row + 1, l);
            g.fill(x1 - 1, y + row, x1, y + row + 1, l);
        }
        g.fill(x + c, y, x + w - d, y + 1, l);
        g.fill(x + d, y + h - 1, x + w - c, y + h, l);
    }

    /** A small diamond of radius {@code r}. */
    public static void jewel(GuiGraphics g, int cx, int cy, int r, int rgb, float a) {
        for (int i = -r; i <= r; i++) g.fill(cx - (r - Math.abs(i)), cy + i, cx + (r - Math.abs(i)) + 1, cy + i + 1, argb(i < 0 ? HI : rgb, a));
    }

    /** The World Seal: two rings of dots and an eight-point star, turned by {@code rot} steps of 7.5 degrees. */
    public static void seal(GuiGraphics g, int cx, int cy, int r, float rot, float a) {
        if (a <= 0.02f || r < 4) return;
        for (int row = -r; row <= r; row++) {
            int half = (int) Math.sqrt(r * r - row * row);
            g.fill(cx - half, cy + row, cx + half + 1, cy + row + 1, argb(BG, a));
        }
        int turn = Math.floorMod((int) rot, 48);
        for (int i = 0; i < 48; i++) {
            int px = cx + Math.round(COS[i] * r), py = cy + Math.round(SIN[i] * r);
            g.fill(px, py, px + 1, py + 1, argb(LINE, a));
            int k = (i + turn) % 48, qx = cx + Math.round(COS[k] * r * 0.66f), qy = cy + Math.round(SIN[k] * r * 0.66f);
            if (i % 2 == 0) g.fill(qx, qy, qx + 1, qy + 1, argb(ACCENT, a));
        }
        int p = Math.max(3, Math.round(r * 0.5f));
        for (int i = 0; i <= p; i++) {
            int t = Math.max(0, (p - i) / 4);
            g.fill(cx - t, cy - i, cx + t + 1, cy - i + 1, argb(HI, a));
            g.fill(cx - t, cy + i, cx + t + 1, cy + i + 1, argb(HI, a));
            g.fill(cx - i, cy - t, cx - i + 1, cy + t + 1, argb(HI, a));
            g.fill(cx + i, cy - t, cx + i + 1, cy + t + 1, argb(HI, a));
        }
    }

    /** A tab: a ribbon bookmark with a swallow tail. */
    public static void ribbon(GuiGraphics g, int x, int y, int w, int h, boolean active, float hover, float a) {
        ribbon(g, x, y, w, h, argb(active ? ACCENT2 : UiMath.mix(0xFF000000 | RIBBON, 0xFF000000 | ACCENT2, hover * 0.5f), a), argb(active ? HI : LINE, a));
    }

    /** The same ribbon in the given ARGB colours (the skins). */
    public static void ribbon(GuiGraphics g, int x, int y, int w, int h, int fill, int line) {
        for (int row = 0; row < h; row++) {
            int x1 = x + w - SealGeom.tail(row, h);
            g.fill(x, y + row, x1, y + row + 1, row == 0 || row == h - 1 ? line : fill);
            g.fill(x1 - 1, y + row, x1, y + row + 1, line);
        }
        g.fill(x, y, x + 1, y + h, line);
    }

    /** A bar of slanted segments filled from the left, with a diamond head on the leading one. {@code frac} 0..1. */
    public static void track(GuiGraphics g, int x, int y, int w, float frac, int rgb, float a) {
        int n = Math.max(4, w / 8), done = Math.round(Math.max(0f, Math.min(1f, frac)) * n);
        float sw = w / (float) n;
        for (int i = 0; i < n; i++) {
            int x0 = x + Math.round(i * sw), x1 = x + Math.round((i + 1) * sw) - 1, c = i < done ? argb(rgb, a) : argb(LINE, 0.22f * a);
            g.fill(x0 + 1, y, x1 + 1, y + 2, c);
            g.fill(x0, y + 2, x1, y + 4, c);
        }
        if (done > 0 && done < n) jewel(g, x + Math.round(done * sw), y + 2, 2, rgb, a);
    }

    /** The boot-up at {@code age} ticks (0..{@link #BOOT}) in stage coordinates, over the window (x, y, w, h): {@link GrimoireBoot}. */
    public static void boot(GuiGraphics g, int x, int y, int w, int h, float age) {
        g.drawManaged(() -> GrimoireBoot.draw(g::fill, x, y, x + w, y + h, age));       // one batch for the few thousand fills
    }
}
