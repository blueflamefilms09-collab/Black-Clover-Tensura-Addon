package com.newuniverse.nusmp.client.ui.art;

import com.newuniverse.nusmp.client.gacha.menu.GachaCanvas;

/**
 * Brushes for menus drawn from baked pictures: lights in any colour, turned pictures and a menu's own lettering. A menu is 480 x 270 units, scaled to the window. The pictures and the tables come from the menu's bake script.
 * Pure numbers, no game class, so previews and tests run the same code. Colours are 0xRRGGBB.
 */
public class ArtInk {
    /** A picture sheet and its size. */
    public record Sheet(String tex, int w, int h) { }
    /** A baked alphabet (characters 33 to 126) in several sizes: per size its height, the height of its capitals and the width of a space (1/64 pixel); per letter nine numbers: fill x y, edge x y, width, height, left, top (from the pen on the line), advance (1/64 pixel). */
    public record Letters(Sheet sheet, int[] size, int[] cap, int[] space, int[][] font) { }

    public static final float W = 480, H = 270, TAU = (float) (Math.PI * 2);
    public final GachaCanvas c;
    public final Letters letters;
    /** The real edges of the window in menu units. */
    public float left = 0, top = 0, right = W, bottom = H;
    /** Multiplies everything drawn. */
    public float alpha = 1;
    private final float[] xs = new float[4], ys = new float[4];

    public ArtInk(GachaCanvas c, Letters letters) { this.c = c; this.letters = letters; }

    public static float clamp(float t) { return t < 0 ? 0 : t > 1 ? 1 : t; }
    public static float smooth(float t) { t = clamp(t); return t * t * (3 - 2 * t); }
    public static float sin(double a) { return (float) Math.sin(a); }
    public static float cos(double a) { return (float) Math.cos(a); }
    public static float frac(double v) { return (float) (v - Math.floor(v)); }
    public static int mix(int a, int b, float t) { t = clamp(t); int r = 0; for (int s = 16; s >= 0; s -= 8) { int p = a >> s & 255, q = b >> s & 255; r |= Math.round(p + (q - p) * t) << s; } return r; }
    private int argb(int rgb, float a) { return Math.round(255 * clamp(a * alpha)) << 24 | rgb & 0xFFFFFF; }

    /** A straight picture: u, v, uw, vh are pixels of the sheet. */
    public void pic(Sheet s, boolean add, float x, float y, float w, float h, float u, float v, float uw, float vh, int rgb, float a) {
        if (a <= .004f || w <= 0 || h <= 0) return;
        xs[0] = xs[1] = x; xs[2] = xs[3] = x + w; ys[0] = ys[3] = y; ys[1] = ys[2] = y + h; int k = argb(rgb, a);
        c.quad(s.tex, add, xs, ys, u / s.w, v / s.h, (u + uw) / s.w, (v + vh) / s.h, k, k, k, k);
    }
    /** A light around (x, y); {@code k} above 1 is drawn twice. */
    public void light(Sheet s, int[] r, float x, float y, float w, float h, int rgb, float k) { pic(s, true, x - w / 2, y - h / 2, w, h, r[0], r[1], r[2], r[3], rgb, Math.min(1, k)); if (k > 1) pic(s, true, x - w / 2, y - h / 2, w, h, r[0], r[1], r[2], r[3], rgb, k - 1); }
    /** A light turned by {@code a}: half width along it, half height across it. */
    public void turned(Sheet s, int[] r, float cx, float cy, float hw, float hh, double a, int rgb, float k) {
        if (k <= .004f) return;
        float dx = cos(a) * hw, dy = sin(a) * hw, ex = -sin(a) * hh, ey = cos(a) * hh; int col = argb(rgb, k);
        xs[0] = cx - dx - ex; ys[0] = cy - dy - ey; xs[1] = cx - dx + ex; ys[1] = cy - dy + ey; xs[2] = cx + dx + ex; ys[2] = cy + dy + ey; xs[3] = cx + dx - ex; ys[3] = cy + dy - ey;
        c.quad(s.tex, true, xs, ys, r[0] / (float) s.w, r[1] / (float) s.h, (r[0] + r[2]) / (float) s.w, (r[1] + r[3]) / (float) s.h, col, col, col, col);
    }
    /** A picture of its own (a skill's icon), {@code size} big, its middle at (cx, cy). */
    public void icon(String tex, float cx, float cy, float size, int tint, float a) {
        float q = size / 2; int k = argb(tint, a); xs[0] = xs[1] = cx - q; xs[2] = xs[3] = cx + q; ys[0] = ys[3] = cy - q; ys[1] = ys[2] = cy + q;
        c.quad(tex, false, xs, ys, 0, 0, 1, 1, k, k, k, k);
    }

    // ---------------------------------------------------------------- letters
    private static String tidy(String s) { return s.replace('’', '\'').replace('‘', '\'').replace('“', '"').replace('”', '"').replace('–', '-').replace('—', '-').replace('\u00A0', ' ').replace('\u202F', ' '); }
    private static boolean known(String s) { for (int i = 0; i < s.length(); i++) if (s.charAt(i) != ' ' && (s.charAt(i) < 33 || s.charAt(i) > 126)) return false; return true; }
    public float width(String s, float size) {
        s = tidy(s); if (!known(s)) return c.plainWidth(s, size * 1.05f);
        int f = 1; long w = 0; for (int i = 0; i < s.length(); i++) w += s.charAt(i) == ' ' ? letters.space[f] : letters.font[f][(s.charAt(i) - 33) * 9 + 8];
        return w / 64f * size / letters.size[f];
    }
    /** One line on the base line {@code y}; {@code at}: -1 from x, 0 around x, 1 up to x; {@code room}: made smaller until it fits. A text our letters cannot write uses the game's own. */
    public void text(String s, float x, float y, float size, int rgb, int at, float a, float room) {
        if (a <= .01f || s.isEmpty()) return;
        s = tidy(s); float w = width(s, size); if (w > room) { size *= room / w; w = room; }
        x -= at < 0 ? 0 : at == 0 ? w / 2 : w;
        if (!known(s)) { c.plain(s, x, y - size * .85f, size * 1.05f, argb(rgb, a)); return; }
        float px = size * c.pixels(); int f = 0; while (f < letters.size.length - 1 && letters.size[f] < px * .9f) f++;
        glyphs(s, x, y, size, f, true, 0x05020C, 0x05020C, a); glyphs(s, x, y, size, f, false, mix(rgb, 0xFFFFFF, .35f), mix(rgb, 0, .16f), a);
    }
    /** Like {@link #text} without the dark edge and the shine: ink on cloth or paper. */
    public void ink(String s, float x, float y, float size, int rgb, int at, float a, float room) {
        if (a <= .01f || s.isEmpty()) return;
        s = tidy(s); float w = width(s, size); if (w > room) { size *= room / w; w = room; }
        x -= at < 0 ? 0 : at == 0 ? w / 2 : w;
        if (!known(s)) { c.plain(s, x, y - size * .85f, size * 1.05f, argb(rgb, a)); return; }
        float px = size * c.pixels(); int f = 0; while (f < letters.size.length - 1 && letters.size[f] < px * .9f) f++;
        glyphs(s, x, y, size, f, false, rgb, rgb, a);
    }
    private void glyphs(String s, float x, float y, float size, int f, boolean edge, int hi, int lo, float a) {
        int[] g = letters.font[f]; float k = size / letters.size[f], cap = letters.cap[f]; Sheet t = letters.sheet;
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            if (ch == ' ') { x += letters.space[f] / 64f * k; continue; }
            int o = (ch - 33) * 9, u = g[o + (edge ? 2 : 0)], v = g[o + (edge ? 3 : 1)], w = g[o + 4], h = g[o + 5]; float X = x + g[o + 6] * k, Y = y + g[o + 7] * k;
            int c0 = argb(mix(hi, lo, 1 + g[o + 7] / cap), a), c1 = argb(mix(hi, lo, 1 + (g[o + 7] + h) / cap), a);
            xs[0] = xs[1] = X; xs[2] = xs[3] = X + w * k; ys[0] = ys[3] = Y; ys[1] = ys[2] = Y + h * k;
            c.quad(t.tex, false, xs, ys, u / (float) t.w, v / (float) t.h, (u + w) / (float) t.w, (v + h) / (float) t.h, c0, c1, c1, c0);
            x += g[o + 8] / 64f * k;
        }
    }
}
