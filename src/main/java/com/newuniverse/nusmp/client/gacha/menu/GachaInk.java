package com.newuniverse.nusmp.client.gacha.menu;

/**
 * The brushes of the Gacha menu (tools/gacha_ui/kit.py is where the look comes from): gold lettering, shaped boxes, gems, lights, beams and the star gate, drawn from one picture sheet ({@link GachaMenuAtlas}).
 * Pure numbers, no game class, so the preview and the tests use the same code. Cost: a page is 1,500 to 3,500 quads, only on the screen of the player who has the menu open.
 */
final class GachaInk {
    static final int[] COL = {0x9696A0, 0xCDCDD7, 0x6EE178, 0x5AAAFF, 0xBE78FF, 0xFFB03C, 0xFF5440, 0xFF54BE, 0xC8FFE6};      // E N R SR SSR SSSR UR SUR EX
    static final String[] NAME = {"E", "N", "R", "SR", "SSR", "SSSR", "UR", "SUR", "EX"};
    static final int[] PRISM = {0xFFBAAA, 0xFFECB4, 0xA0FFCD, 0x8CD7FF, 0xCEA0FF};
    static final int[] GOLD = {0xFFFDE8, 0xFFE28C, 0xD68E34, 0xFFDC8C}, PEARL = {0xFFFFFF, 0xE2E8FF, 0xBECCFA}, DIM = {0xC4CCF0, 0x9EA8D8, 0x8A94C8}, RED = {0xFFE0D8, 0xFF9A8A, 0xE0665C}, GREEN = {0xF0FFF4, 0x82FFAA, 0x5CD88A};
    static final float W = 480, H = 270;
    private static final float TAU = (float) (Math.PI * 2);

    final GachaCanvas c;
    boolean ult;                 // the colours of the Ultimate, else of the Unique
    float alpha = 1;             // multiplies everything drawn
    float left = 0, top = 0, right = W, bottom = H;      // the real edges of the window in menu units (the sky and the leaf corners reach them)
    private final float[] xs = new float[4], ys = new float[4];

    GachaInk(GachaCanvas c) { this.c = c; }

    // ---------------------------------------------------------------- numbers
    static float clamp(float t) { return t < 0 ? 0 : t > 1 ? 1 : t; }
    static float ease(float t) { t = 1 - clamp(t); return 1 - t * t * t; }
    static float smooth(float t) { t = clamp(t); return t * t * (3 - 2 * t); }
    static float pop(float t) { t = clamp(t) - 1; return 1 + 2.2f * t * t * t + 1.2f * t * t; }
    static float sin(double a) { return (float) Math.sin(a); }
    static float cos(double a) { return (float) Math.cos(a); }
    static float frac(float v) { return v - (float) Math.floor(v); }
    static int mix(int a, int b, float t) {
        t = clamp(t);
        int r = 0;
        for (int s = 16; s >= 0; s -= 8) { int p = a >> s & 255, q = b >> s & 255; r |= Math.round(p + (q - p) * t) << s; }
        return r;
    }
    static float[] rnd(int n, int seed) { java.util.Random r = new java.util.Random(seed); float[] o = new float[n]; for (int i = 0; i < n; i++) o[i] = r.nextFloat(); return o; }

    private int argb(int rgb, float a) { return Math.round(255 * clamp(a * alpha)) << 24 | rgb & 0xFFFFFF; }

    // ---------------------------------------------------------------- pictures
    private void rect(String tex, float tw, float th, boolean add, float x, float y, float w, float h, float u, float v, float uw, float vh, int c0, int c1, int c2, int c3) {
        xs[0] = xs[1] = x; xs[2] = xs[3] = x + w; ys[0] = ys[3] = y; ys[1] = ys[2] = y + h;
        c.quad(tex, add, xs, ys, u / tw, v / th, (u + uw) / tw, (v + vh) / th, c0, c1, c2, c3);
    }
    private void atlas(boolean add, float x, float y, float w, float h, float u, float v, float uw, float vh, int col) { rect("atlas", GachaMenuAtlas.W, GachaMenuAtlas.H, add, x, y, w, h, u, v, uw, vh, col, col, col, col); }

    /** A piece of the sheet, its middle at (cx, cy). */
    void put(int[] r, float cx, float cy, float w, float h, float a) { if (a > 0) atlas(false, cx - w / 2, cy - h / 2, w, h, r[0], r[1], r[2], r[3], argb(0xFFFFFF, a)); }
    /** A light from the sheet: {@code k} may be above 1 (drawn twice). */
    void light(int[] r, float cx, float cy, float w, float h, int rgb, float k) {
        if (k <= .01f || w <= 0 || h <= 0) return;
        atlas(true, cx - w / 2, cy - h / 2, w, h, r[0], r[1], r[2], r[3], argb(rgb, Math.min(1, k)));
        if (k > 1.01f) atlas(true, cx - w / 2, cy - h / 2, w, h, r[0], r[1], r[2], r[3], argb(rgb, k - 1));
    }
    void orb(float r, int rgb, float x, float y, float k) { light(GachaMenuAtlas.ORB, x, y, 2 * r, 2 * r, rgb, k); }
    void core(float r, int rgb, float x, float y, float k) { light(GachaMenuAtlas.ORB_HARD, x, y, 2 * r, 2 * r, rgb, k); }
    void spark(float r, int rgb, float x, float y, float k) { light(GachaMenuAtlas.SPARK, x, y, 2 * r, 2 * r, rgb, k); }
    void fill(float x, float y, float w, float h, int rgb, float a) { if (a > 0) atlas(false, x, y, w, h, GachaMenuAtlas.WHITE[0] + 4, GachaMenuAtlas.WHITE[1] + 4, 8, 8, argb(rgb, a)); }
    void fade(int rgb, float a) { fill(left, top, right - left, bottom - top, rgb, clamp(a)); }

    /** A turned picture: middle, half width along the angle, half height across it. */
    private void turned(String tex, float tw, float th, boolean add, float cx, float cy, float hw, float hh, double a, float u, float v, float uw, float vh, int col) {
        float dx = cos(a) * hw, dy = sin(a) * hw, ex = -sin(a) * hh, ey = cos(a) * hh;
        xs[0] = cx - dx - ex; ys[0] = cy - dy - ey; xs[1] = cx - dx + ex; ys[1] = cy - dy + ey; xs[2] = cx + dx + ex; ys[2] = cy + dy + ey; xs[3] = cx + dx - ex; ys[3] = cy + dy - ey;
        c.quad(tex, add, xs, ys, u / tw, v / th, (u + uw) / tw, (v + vh) / th, col, col, col, col);
    }
    void streak(float x, float y, float len, float wide, double a, int rgb, float k) { int[] r = GachaMenuAtlas.ORB; if (k > .01f) turned("atlas", GachaMenuAtlas.W, GachaMenuAtlas.H, true, x, y, len / 2, wide, a, r[0], r[1], r[2], r[3], argb(rgb, k)); }
    /** The beams a gate throws, turning slowly. */
    void rays(int[] cs, float x, float y, double t, float k) {
        int[] r = GachaMenuAtlas.RAY; float R = 310;
        for (int i = 0; i < 26; i++) {
            float q = .03f + .062f * BEAM[i], g = (.16f + .18f * BEAM[i + 26]) * 1.25f * k; double a = i * TAU / 26 + BEAM[i + 52] * .08 + t * 5 * TAU / 360;
            turned("atlas", GachaMenuAtlas.W, GachaMenuAtlas.H, true, x + cos(a) * R / 2, y + sin(a) * R / 2, R * (float) Math.tan(q), R / 2, a - Math.PI / 2, r[0], r[1], r[2], r[3], argb(cs[i % cs.length], g));
        }
    }
    private static final float[] BEAM = rnd(78, 1);
    void line(float x0, float y0, float x1, float y1, float wide, int rgb, float a) {
        int[] r = GachaMenuAtlas.LINE;
        turned("atlas", GachaMenuAtlas.W, GachaMenuAtlas.H, false, (x0 + x1) / 2, (y0 + y1) / 2, (float) Math.hypot(x1 - x0, y1 - y0) / 2 + .1f, wide, Math.atan2(y1 - y0, x1 - x0), r[0] + 4, r[1], 8, 16, argb(rgb, a));
    }
    void arc(float x, float y, float r, double a0, double a1, float a) {
        int n = 36; double s = Math.toRadians(a1 - a0) / n, b = Math.toRadians(a0);
        for (int i = 0; i < n; i++) line(x + r * cos(b + s * i), y + r * sin(b + s * i), x + r * cos(b + s * (i + 1)), y + r * sin(b + s * (i + 1)), .9f, 0xE2AC54, a);
    }

    /** A box whose corners keep their shape while its middle stretches. {@code e}: corner size in pixels of the sheet, {@code k}: menu units per pixel, {@code cut}: nothing right of this x. */
    private void nine(int[] r, float x, float y, float w, float h, float ex, float ey, float k, boolean add, int col, float cut) {
        float dx = Math.min(ex * k, w / 2), dy = Math.min(ey * k, h / 2);
        for (int i = 0; i < 3; i++) {
            float X = i == 0 ? x : i == 1 ? x + dx : x + w - dx, ww = i == 1 ? w - 2 * dx : dx, U = i == 0 ? r[0] : i == 1 ? r[0] + ex : r[0] + r[2] - ex, uw = i == 1 ? r[2] - 2 * ex : ex;
            if (ww <= 0 || X >= cut) continue;
            if (X + ww > cut) { uw *= (cut - X) / ww; ww = cut - X; }
            if (ey <= 0) { atlas(add, X, y, ww, h, U, r[1], uw, r[3], col); continue; }
            for (int j = 0; j < 3; j++) {
                float Y = j == 0 ? y : j == 1 ? y + dy : y + h - dy, hh = j == 1 ? h - 2 * dy : dy, V = j == 0 ? r[1] : j == 1 ? r[1] + ey : r[1] + r[3] - ey, vh = j == 1 ? r[3] - 2 * ey : ey;
                if (hh > 0) atlas(add, X, Y, ww, hh, U, V, uw, vh, col);
            }
        }
    }
    void box(float x, float y, float w, float h, float a) {
        if (a <= 0) return;
        nine(ult ? GachaMenuAtlas.PANEL_X : GachaMenuAtlas.PANEL_U, x - 1, y - 1, w + 2, h + 2, 56, 56, .25f, false, argb(0xFFFFFF, a), 1e9f);
        for (int i = 0; i < 9; i++) { float s = frac(DUST[i] + w * .37f + h * .13f), v = frac(DUST[i + 9] + h * .29f); dust[0] = x + 10 + s * (w - 20); dust[1] = y + 10 + v * (h - 20); spark(1.3f + DUST[i + 18], 0xBECDFF, dust[0], dust[1], a * (.25f + .35f * sin(clock * 1.7 + i * 2.1))); }      // the sparkles in the glass
    }
    private static final float[] DUST = rnd(27, 7);
    private final float[] dust = new float[2];
    double clock;               // seconds, set once per frame

    /** A pointed plate: from the four baked heights the nearest one, so its rim keeps its width. */
    void plate(float cx, float cy, float w, float h, boolean hot, float a) {
        if (a <= 0) return;
        int[] r = h < 17.5f ? pick(hot, GachaMenuAtlas.PLAQUE15_U, GachaMenuAtlas.PLAQUE15_HOT_U, GachaMenuAtlas.PLAQUE15_X, GachaMenuAtlas.PLAQUE15_HOT_X) : h < 24 ? pick(hot, GachaMenuAtlas.PLAQUE20_U, GachaMenuAtlas.PLAQUE20_HOT_U, GachaMenuAtlas.PLAQUE20_X, GachaMenuAtlas.PLAQUE20_HOT_X)
                : h < 36 ? pick(hot, GachaMenuAtlas.PLAQUE29_U, GachaMenuAtlas.PLAQUE29_HOT_U, GachaMenuAtlas.PLAQUE29_X, GachaMenuAtlas.PLAQUE29_HOT_X) : pick(hot, GachaMenuAtlas.PLAQUE44_U, GachaMenuAtlas.PLAQUE44_HOT_U, GachaMenuAtlas.PLAQUE44_X, GachaMenuAtlas.PLAQUE44_HOT_X);
        float k = (h + 2) / r[3];
        nine(r, cx - w / 2 - 1, cy - h / 2 - 1, w + 2, h + 2, r[3] * .62f, 0, k, false, argb(0xFFFFFF, a), 1e9f);
    }
    private int[] pick(boolean hot, int[] u, int[] uh, int[] x, int[] xh) { return ult ? hot ? xh : x : hot ? uh : u; }
    void slot(float cx, float cy, boolean hot) { put(pick(hot, GachaMenuAtlas.SLOT_U, GachaMenuAtlas.SLOT_HOT_U, GachaMenuAtlas.SLOT_X, GachaMenuAtlas.SLOT_HOT_X), cx, cy, 25, 25, 1); }
    /** The glow around a card or a box. */
    void glow(float cx, float cy, float w, float h, float r, int rgb, float k) { if (k > .01f) nine(GachaMenuAtlas.GLOW_CARD, cx - w / 2 - 2.5f * r, cy - h / 2 - 2.5f * r, w + 5 * r, h + 5 * r, 128, 128, r / 32, true, argb(rgb, k), 1e9f); }
    void glowPlate(float cx, float cy, float w, float h, int rgb, float k) { float s = h / 20; if (k > .01f) nine(GachaMenuAtlas.GLOW_PLAQUE, cx - w / 2 - 17.5f * s, cy - h / 2 - 17.5f * s, w + 35 * s, h + 35 * s, 126, 0, s / 4, true, argb(rgb, k), 1e9f); }
    int lit() { return ult ? 0xC8AAFF : 0x3C8CFF; }

    /** A gem of a rarity; -1 is an unlit one. */
    void gem(int rarity, float cx, float cy, float h, float a) {
        put(switch (rarity) { case -1 -> GachaMenuAtlas.GEM_OFF; case 0, 1, 2 -> GachaMenuAtlas.GEM_R; case 3 -> GachaMenuAtlas.GEM_SR; case 4 -> GachaMenuAtlas.GEM_SSR; case 5 -> GachaMenuAtlas.GEM_SSSR; case 6 -> GachaMenuAtlas.GEM_UR; case 7 -> GachaMenuAtlas.GEM_SUR; default -> GachaMenuAtlas.GEM_EX; }, cx, cy, h * 77 / 96, h, a);
    }
    int deco() { return ult ? 8 : 3; }

    void panel(float x, float y, float w, float h, String title, float a) {
        box(x, y, w, h, a);
        for (int i = 0; i < 4; i++) gem(deco(), i % 2 == 0 ? x + 3.2f : x + w - 3.2f, i < 2 ? y + 3.2f : y + h - 3.2f, 9.6f, a);
        if (title != null) { float tw = Math.min(w - 18, 90); plate(x + w / 2, y + 1, tw, 15, false, a); text(title, x + w / 2, y + 1 - 6.2f * .36f, 6.2f, GOLD, 0, a, tw - 12); }
    }
    void bar(float x, float y, float w, float h, float k, int rgb) {
        int[] b = h < 6 ? GachaMenuAtlas.BAR4_BACK : h < 10 ? GachaMenuAtlas.BAR9_BACK : GachaMenuAtlas.BAR11_BACK, f = h < 6 ? GachaMenuAtlas.BAR4_FILL : h < 10 ? GachaMenuAtlas.BAR9_FILL : GachaMenuAtlas.BAR11_FILL, r = h < 6 ? GachaMenuAtlas.BAR4_RIM : h < 10 ? GachaMenuAtlas.BAR9_RIM : GachaMenuAtlas.BAR11_RIM;
        float e = r[3] * .7f, s = (h + 1.2f) / r[3]; k = clamp(k);
        nine(b, x - .6f, y - .6f, w + 1.2f, h + 1.2f, e, 0, s, false, argb(0xFFFFFF, 1), 1e9f);
        if (k > 0) nine(f, x - .6f, y - .6f, w + 1.2f, h + 1.2f, e, 0, s, false, argb(rgb, 1), k >= 1 ? 1e9f : x + w * k);
        nine(r, x - .6f, y - .6f, w + 1.2f, h + 1.2f, e, 0, s, false, argb(0xFFFFFF, 1), 1e9f);
        if (k > .01f && h < 6) orb(3.4f, rgb, x + w * k, y + h / 2, .8f);
    }
    void stars(float cx, float y, int n, float r) {
        for (int i = 0; i < 5; i++) { float x = cx + (i - 2) * r * 2.1f; put(i < n ? GachaMenuAtlas.STAR_ON : GachaMenuAtlas.STAR_OFF, x, y + r, 2 * r, 2 * r, 1); if (i < n) orb(r * 1.6f, 0xFFC85A, x, y + r, .35f + .3f * sin(clock * 4 - i * .9)); }
    }

    // ---------------------------------------------------------------- cards: the art itself is only ever drawn whole and unchanged (owner)
    void card(String tex, float cx, float cy, float w, float h, float a) { if (a > 0) { int k = argb(0xFFFFFF, a); rect(tex, 1024, 1024, false, cx - w / 2, cy - h / 2, w, h, 0, 0, 640, 896, k, k, k, k); } }

    // ---------------------------------------------------------------- the gate
    private void part(int[] r, float cx, float cy, float s, float k, double turn) {
        float q = s / 600, w = r[2] * q, h = r[3] * q, x = cx + (r[4] * q + w / 2), y = cy + (r[5] * q + h / 2); String t = ult ? "gate_ultimate" : "gate_unique"; int col = argb(0xFFFFFF, k);
        if (turn == 0) rect(t, 1024, 1024, false, x - w / 2, y - h / 2, w, h, r[0], r[1], r[2], r[3], col, col, col, col);
        else { float dx = x - cx, dy = y - cy; turned(t, 1024, 1024, false, cx + dx * cos(turn) - dy * sin(turn), cy + dx * sin(turn) + dy * cos(turn), w / 2, h / 2, turn, r[0], r[1], r[2], r[3], col); }
    }
    void crescents(float x, float y, float s, float o, float a, float b) { part(GachaMenuAtlas.GATE_LEFT, x - o, y, s, a, 0); part(GachaMenuAtlas.GATE_RIGHT, x + o, y, s, b, 0); }
    void gate(float x, float y, float s, float open, float spin, float core) {
        double t = clock; orb(s * .78f, lit(), x, y, .55f + .12f * sin(t * 1.7)); part(GachaMenuAtlas.GATE_DISC, x, y, s, 1, 0);
        if (open > 0) core(s * .42f * (.5f + open), 0xFFFAEB, x, y, open);
        crescents(x, y, s, open * s * .30f, 1, 1);
        for (int i = 0; i < 12; i++) { double a = i * TAU / 12 + t * .16; core(i % 3 == 0 ? 3.2f : 2.1f, 0xFFD682, x + s * .487f * cos(a), y + s * .487f * sin(a), 1); }
        if (core < 1) part(GachaMenuAtlas.GATE_STAR, x, y, s * (1 + .018f * sin(t * 2.1)) * (1 - .6f * core), 1, spin);
        orb(s * .17f, 0xEBFAFF, x, y, .55f + .25f * sin(t * 2.1) + core); float g = frac((float) (t * .55 % 1)); core(s * .05f, 0xFFFFFF, x, y - s * .40f + g * s * .8f, sin(g * Math.PI) * .55f);
        if (core > 0) { spark(s * .9f * core, 0xFFFFFF, x, y, 1); core(s * .5f * core, 0xFFF5E1, x, y, 1); }
    }

    // ---------------------------------------------------------------- the sky
    private static final float[] SKY = rnd(170 * 3, 11);
    void backdrop(String name) { rect(name, 1, 1, false, left, top, right - left, bottom - top, 0, 0, 1, 1, argb(0xFFFFFF, 1), argb(0xFFFFFF, 1), argb(0xFFFFFF, 1), argb(0xFFFFFF, 1)); }
    void sky() {
        backdrop(ult ? "sky_ultimate" : "sky_unique"); float w = right - left, h = bottom - top; double t = clock;
        for (int i = 0; i < 170; i++) {
            float z = SKY[i + 340], k = .35f + .65f * (.5f + .5f * sin(t * (1 + z * 2.4) + i)), x = (float) (((SKY[i] * w - t * (1 + z * 3)) % w + w) % w);
            spark(1 + 3.2f * z * z * z + (i % 17 == 0 ? 2.6f : 0), i % 17 == 0 ? 0xFFE8B4 : 0xCDDCFF, left + x, top + SKY[i + 170] * h, k);
        }
    }
    /** The night the star falls through: everything rushes past. */
    void rush(float t) {
        backdrop("sky_night"); float w = right - left, h = bottom - top;
        for (int i = 0; i < 300; i++) { int j = i % 170; float z = SKY[340 + (i * 7) % 170], a = i < 170 ? SKY[j] : SKY[j + 170], b = i < 170 ? SKY[j + 170] : SKY[j], sp = 30 + 150 * z; streak(left + (a * w + t * sp) % (w + 20) - 10, top + (((b * h - t * sp * .62f) % (h + 20)) + h + 20) % (h + 20) - 10, 4 + z * 22, .5f + z * .5f, -Math.PI * .19, 0xCDDCFF, .35f + .65f * z); }
        for (int i = 0; i < 2; i++) { float x = left - t * (50 + 40 * i) % w, y = bottom - 56 + 18 * i - t * 3; int k = argb(0x5766C7, .8f); for (int j = 0; j < 2; j++) rect("clouds", 1, 1, true, x + j * w, y, w, 68, 0, 0, 1, 1, k, k, k, k); }
    }
    void corners(float k, float s) {
        int[] r = ult ? GachaMenuAtlas.CORNER_X : GachaMenuAtlas.CORNER_U; int col = argb(0xFFFFFF, k); float o = (1 - k) * 30;
        for (int i = 0; i < 4; i++) { boolean fx = i % 2 == 1, fy = i > 1; rect("atlas", GachaMenuAtlas.W, GachaMenuAtlas.H, false, fx ? right - s + o : left - o, fy ? bottom - s : top, s, s, fx ? r[0] + r[2] : r[0], fy ? r[1] + r[3] : r[1], fx ? -r[2] : r[2], fy ? -r[3] : r[3], col, col, col, col); }
    }
    /** The falling star: its head at (x, y), its tail along {@code a}. */
    void comet(float x, float y, float len, int rgb, double a, float wide, float k) {
        float dx = cos(a), dy = sin(a); int n = (int) (len / 3);
        for (int i = 0; i < n; i++) { float q = 1 - i / (float) n; core(Math.max(1.2f, (9 * q * (float) Math.sqrt(q) + 1) * wide), mix(rgb, 0xFFFFFF, (float) Math.pow(q, 6) * .8f), x + dx * i * 3, y + dy * i * 3, (float) Math.pow(q, 1.4) * .5f * k); }
        orb(24 * wide, rgb, x, y, .9f * k); spark(20 * wide, 0xFFFFFF, x, y, k); core(7 * wide, 0xFFFFFF, x, y, k);
    }

    // ---------------------------------------------------------------- letters
    /** Our letters can write it (after {@link #tidy}). */
    static boolean known(String s) { for (int i = 0; i < s.length(); i++) if (s.charAt(i) != ' ' && (s.charAt(i) < 33 || s.charAt(i) > 126)) return false; return true; }
    static String tidy(String s) { return s.replace('’', '\'').replace('‘', '\'').replace('“', '"').replace('”', '"').replace('–', '-').replace('—', '-').replace('\u00A0', ' '); }
    static float width(String s, float size) {
        int f = 2; int[] g = GachaMenuAtlas.FONT[f]; long w = 0;
        for (int i = 0; i < s.length(); i++) w += s.charAt(i) == ' ' ? GachaMenuAtlas.FONT_SPACE[f] : g[(s.charAt(i) - 33) * 9 + 8];
        return w / 64f * size / GachaMenuAtlas.FONT_SIZE[f];
    }
    /** One line. {@code y} is the top of the capitals; {@code at}: -1 from x, 0 around x, 1 up to x; {@code room}: made smaller until it fits. */
    void text(String s, float x, float y, float size, int[] ink, int at, float a, float room) {
        if (a <= .01f || s.isEmpty()) return;
        s = tidy(s);
        if (!known(s)) {      // a name in another alphabet: the game's own letters
            float z = size * 1.15f, w = c.plainWidth(s, z); if (w > room) { z *= room / w; w = room; }
            c.plain(s, at < 0 ? x : at == 0 ? x - w / 2 : x - w, y - z * .05f, z, argb(ink[ink.length / 3], a)); return;
        }
        float w = width(s, size); if (w > room) { y += size * .36f * (1 - room / w); size *= room / w; w = room; }
        float X = at < 0 ? x : at == 0 ? x - w / 2 : x - w; int f = face(size);
        glyphs(s, X, y, size, f, null, a);
        glyphs(s, X, y, size, f, ink, a);
    }
    void text(String s, float x, float y, float size, int[] ink, int at) { text(s, x, y, size, ink, at, 1, 1e9f); }
    private final java.util.Map<Integer, int[]> inks = new java.util.HashMap<>();
    /** The ink of a colour: light on top, a little darker below. */
    int[] ink(int rgb) { return inks.computeIfAbsent(rgb, k -> new int[]{mix(k, 0xFFFFFF, .72f), mix(k, 0xFFFFFF, .18f), mix(k, 0, .12f)}); }
    private int face(float size) { float px = size * c.pixels(); int f = 0; while (f < 3 && GachaMenuAtlas.FONT_SIZE[f] < px * .85f) f++; return f; }

    private void glyphs(String s, float x, float y, float size, int f, int[] ink, float a) {
        int[] g = GachaMenuAtlas.FONT[f]; float k = size / GachaMenuAtlas.FONT_SIZE[f], cap = GachaMenuAtlas.FONT_CAP[f]; int edge = argb(0x060310, a);
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            if (ch == ' ') { x += GachaMenuAtlas.FONT_SPACE[f] / 64f * k; continue; }
            int o = (ch - 33) * 9; float gx = x + g[o + 6] * k, w = g[o + 4] * k, h = g[o + 5], t = g[o + 7] + cap;      // t: from the top of the capitals to the top of the picture, in sheet pixels
            if (ink == null) atlas(false, gx, y + t * k, w, h * k, g[o + 2], g[o + 3], g[o + 4], h, edge);
            else {
                int n = size * c.pixels() < 30 && ink.length > 2 ? 1 : ink.length - 1;
                for (int j = 0; j < n; j++) {
                    float p = j == 0 ? t : cap * j / n, q = j == n - 1 ? t + h : cap * (j + 1) / n;
                    if (q <= p) continue;
                    int A = ink[n == 1 ? 0 : j], B = ink[n == 1 ? ink.length > 3 ? 2 : ink.length - 1 : j + 1], c0 = argb(mix(A, B, (p / cap * n) - j), a), c1 = argb(mix(A, B, (q / cap * n) - j), a);
                    rect("atlas", GachaMenuAtlas.W, GachaMenuAtlas.H, false, gx, y + p * k, w, (q - p) * k, g[o], g[o + 1] + p - t, g[o + 4], q - p, c0, c1, c1, c0);
                }
            }
            x += g[o + 8] / 64f * k;
        }
    }
    /** A light that runs over gold letters (0 to 1). */
    void shine(String s, float cx, float y, float size, float k) {
        if (k <= 0 || k >= 1 || !known(s)) return;
        int f = face(size); int[] g = GachaMenuAtlas.FONT[f]; float q = size / GachaMenuAtlas.FONT_SIZE[f], cap = GachaMenuAtlas.FONT_CAP[f], w = width(s, size), x = cx - w / 2, m = x + (k * 1.6f - .3f) * w;
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            if (ch == ' ') { x += GachaMenuAtlas.FONT_SPACE[f] / 64f * q; continue; }
            int o = (ch - 33) * 9; float gx = x + g[o + 6] * q, gw = g[o + 4] * q / 3, gy = y + (g[o + 7] + cap) * q, gh = g[o + 5] * q; x += g[o + 8] / 64f * q;
            for (int j = 0; j < 3; j++) {
                float a = gx + gw * j, l0 = beam(a + gh * .5f - m, size), l1 = beam(a + gw + gh * .5f - m, size), b0 = beam(a - m, size), b1 = beam(a + gw - m, size);
                if (l0 + l1 + b0 + b1 > .04f) rect("atlas", GachaMenuAtlas.W, GachaMenuAtlas.H, true, a, gy, gw, gh, g[o] + g[o + 4] * j / 3f, g[o + 1], g[o + 4] / 3f, g[o + 5], argb(0xFFFADC, l1), argb(0xFFFADC, b0), argb(0xFFFADC, b1), argb(0xFFFADC, l1));
            }
        }
    }
    private static float beam(float d, float size) { d /= size * .7f; return .8f * (float) Math.exp(-d * d); }
    /** One big letter of a rarity, grown by {@code scale} around its middle. */
    void letter(char ch, float cx, float y, float size, int[] ink, float a, float scale) {
        int f = 4, i = GachaMenuAtlas.FONT_CHARS[f].indexOf(ch); int[] g = GachaMenuAtlas.FONT[f];
        if (i < 0 || a <= 0) return;
        float cap = GachaMenuAtlas.FONT_CAP[f], k = size / GachaMenuAtlas.FONT_SIZE[f] * scale, mid = y + cap * size / GachaMenuAtlas.FONT_SIZE[f] / 2, Y = mid - cap * k / 2; int o = i * 9; float X = cx - g[o + 8] / 64f * k / 2 + g[o + 6] * k, t = g[o + 7] + cap, h = g[o + 5];
        atlas(false, X, Y + t * k, g[o + 4] * k, h * k, g[o + 2], g[o + 3], g[o + 4], h, argb(0x060310, a));
        for (int j = 0; j < ink.length - 1; j++) {
            int n = ink.length - 1; float p = j == 0 ? t : cap * j / n, q = j == n - 1 ? t + h : cap * (j + 1) / n; int c0 = argb(mix(ink[j], ink[j + 1], p / cap * n - j), a), c1 = argb(mix(ink[j], ink[j + 1], q / cap * n - j), a);
            rect("atlas", GachaMenuAtlas.W, GachaMenuAtlas.H, false, X, Y + p * k, g[o + 4] * k, (q - p) * k, g[o], g[o + 1] + p - t, g[o + 4], q - p, c0, c1, c1, c0);
        }
    }
    void plain(String s, float x, float y, float size, int rgb, float a) { if (a > .02f) c.plain(s, x, y, size, argb(rgb, a)); }
}
