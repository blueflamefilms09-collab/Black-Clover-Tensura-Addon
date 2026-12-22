package com.newuniverse.nusmp.client.ui.kit;

/**
 * Why: the boot-up of the new F7 menu, a grimoire waking up (owner: "super magical, like it was from Black Clover"): a magic circle draws itself, the grimoire rises out of it, opens, its pages turn, a clover
 * comes out and its light becomes the menu window. Pure: it only fills rectangles through {@link Fill}, so the preview given to the owner ({@code tools/ui_newlook/BootPreview.java}) is this same code.
 * Cost while it plays (about 2.4 s, skippable): under 2,500 fills a frame, no allocation.
 */
public final class GrimoireBoot {
    private GrimoireBoot() {}

    public interface Fill { void fill(int x0, int y0, int x1, int y1, int argb); }

    /** Length in ticks. */
    public static final float LENGTH = 48f;

    private static final int GOLD = 0xD9B36A, HI = 0xFFF1C9, LEATHER = 0x3A2418, LEATHER2 = 0x4E3220, PAPER = 0xE9DCB8, PAPER2 = 0xC9B98C, INK = 0x5C4830, MAGIC = 0x6FF0C0;
    private static final int BW = 80, BH = 104;                              // one face of the grimoire

    /** The window is (wx0, wy0)-(wx1, wy1); the grimoire is centred in it. */
    public static void draw(Fill f, int wx0, int wy0, int wx1, int wy1, float age) {
        int cx = (wx0 + wx1) / 2, cy = (wy0 + wy1) / 2;
        float out = smooth((age - 42f) / 6f), dark = 0.85f * smooth(age / 6f) * (1f - out);
        rect(f, wx0, wy0, wx1, wy1, 0x070A12, dark);

        // the magic circle on the floor
        float draw = smooth(age / 14f), live = 1f - smooth((age - 38f) / 6f);
        ring(f, cx, cy + 62, 130, 30, 144, draw, age * 0.02f, MAGIC, live);
        ring(f, cx, cy + 62, 104, 24, 96, draw, -age * 0.03f, GOLD, live * 0.8f);
        for (int i = 0; i < 8; i++) {                                        // eight runes riding between the two rings
            double a = i * Math.PI / 4 + age * 0.04;
            diamond(f, cx + (int) Math.round(Math.cos(a) * 117), cy + 62 + (int) Math.round(Math.sin(a) * 27), 3, HI, draw * live);
        }

        // motes spiralling up into the book
        for (int i = 0; i < 44; i++) {
            float t = frac(age * 0.028f + i * 0.6180339f);
            double a = i * 2.39996 + age * 0.09 + t * 4;
            float r = 135f * (1f - t * 0.85f);
            int x = cx + (int) Math.round(Math.cos(a) * r), y = cy + 62 - Math.round(t * 90f) + (int) Math.round(Math.sin(a) * r * 0.22);
            int s = i % 7 == 0 ? 2 : 1;
            rect(f, x, y, x + s, y + s, i % 3 == 0 ? HI : MAGIC, t * live * smooth(age / 10f));
        }

        // the grimoire
        float rise = smooth((age - 6f) / 12f), open = smooth((age - 19f) / 9f), book = rise * (1f - smooth((age - 39f) / 6f));
        int by = cy + 40 - Math.round(rise * 46f) + (int) Math.round(Math.sin(age * 0.22) * 2);
        if (book > 0.02f) {
            for (int k = 5; k >= 1; k--) disc(f, cx, by, 40 + k * 11, 44 + k * 10, k % 2 == 0 ? MAGIC : GOLD, 0.035f * book);
            for (int i = 0; i < 26; i++) {                                                            // the aura: wisps licking up round the cover
                float t = frac(age * 0.05f + i * 0.381966f);
                int x = cx + Math.round((frac(i * 0.754877f) - 0.5f) * 150 + (float) Math.sin(age * 0.2 + i) * 5), y = by + 54 - Math.round(t * 128);
                rect(f, x, y, x + 2, y + 5 + i % 5 * 2, i % 2 == 0 ? MAGIC : GOLD, 0.5f * (float) Math.sin(Math.PI * t) * book);
            }
            grimoire(f, cx, by, open, age, book);
            for (int i = 0; i < 18; i++) {                                                            // letters lifting off the open pages
                float t = frac(age * 0.035f + i * 0.6180339f), a = open * (float) Math.sin(Math.PI * t) * book;
                if (a <= 0f) break;
                int x = cx + Math.round((frac(i * 0.414214f) - 0.5f) * 150), y = by + 20 - Math.round(t * 105);
                rect(f, x, y, x + 5, y + 1, HI, a);
                rect(f, x + i % 4, y - 2, x + i % 4 + 1, y + 4, HI, a);
                rect(f, x + 1, y + 3, x + 2 + i % 3, y + 4, MAGIC, a);
            }
        }

        // the clover comes out of the pages
        float c = smooth((age - 29f) / 8f);
        if (c > 0f && out < 1f) {
            int y = by - Math.round(c * 26f);
            for (int i = 0; i < 16; i++) {
                double a = i * Math.PI / 8 + age * 0.03;
                int len = Math.round((i % 2 == 0 ? 120 : 70) * c);
                for (int d = 14; d < len; d += 3) {
                    int x = cx + (int) Math.round(Math.cos(a) * d), yy = y + (int) Math.round(Math.sin(a) * d * 0.7);
                    rect(f, x, yy, x + 2, yy + 2, HI, 0.55f * c * (1f - d / (float) len) * (1f - out));
                }
            }
            disc(f, cx, y, 26, 26, HI, 0.18f * c * (1f - out));
            clover(f, cx, y, 6 + Math.round(9 * c), MAGIC, c * (1f - out));
        }

        // the burst, then a golden frame flying out to become the window
        float b = smooth((age - 37f) / 5f) * (1f - smooth((age - 42f) / 5f));
        if (b > 0f) disc(f, cx, cy - 20, Math.round(40 + 200 * b), Math.round(30 + 110 * b), HI, 0.55f * b);
        float fr = smooth((age - 39f) / 9f);
        if (fr > 0f) {
            int hw = Math.round((wx1 - wx0) / 2f * fr), hh = Math.round((wy1 - wy0) / 2f * fr);
            float a = 1f - 0.35f * fr;
            rect(f, cx - hw, cy - hh, cx + hw, cy - hh + 2, GOLD, a);
            rect(f, cx - hw, cy + hh - 2, cx + hw, cy + hh, GOLD, a);
            rect(f, cx - hw, cy - hh, cx - hw + 2, cy + hh, GOLD, a);
            rect(f, cx + hw - 2, cy - hh, cx + hw, cy + hh, GOLD, a);
            for (int sx = -1; sx <= 1; sx += 2) for (int sy = -1; sy <= 1; sy += 2) diamond(f, cx + sx * hw, cy + sy * hh, 6, HI, a);
        }
    }

    /** Closed it is one cover centred on (cx, cy); opening, the spine moves to the middle and the front cover swings over to the left. */
    private static void grimoire(Fill f, int cx, int cy, float open, float age, float a) {
        int spine = cx - Math.round(BW / 2f * (1f - open)), top = cy - BH / 2, bot = cy + BH / 2;
        rect(f, spine - 2, top - 3, spine + BW + 5, bot + 4, LEATHER, a);                            // back cover
        if (open > 0f) {                                                                              // right hand page
            rect(f, spine, top + 2, spine + BW, bot - 2, PAPER, a);
            script(f, spine + 8, top + 12, BW - 16, a);
            ring(f, spine + BW / 2, cy + 18, 20, 20, 48, open, age * 0.08f, INK, a * open);
        }
        float swing = (float) Math.cos(Math.PI * open);
        int w = Math.round(BW * Math.abs(swing)), lift = Math.round((float) Math.sin(Math.PI * open) * 9);
        if (swing >= 0f) {
            rect(f, spine, top - lift, spine + w + 3, bot - lift, LEATHER2, a);
            trim(f, spine + 3, top + 4 - lift, spine + w, bot - 4 - lift, a);
            if (w > 40) {
                clover(f, spine + w / 2, cy - lift, Math.round(17 * w / (float) BW), GOLD, a);
                ring(f, spine + w / 2, cy - lift, Math.round(30 * w / (float) BW), 30, 64, 1f, age * 0.05f, MAGIC, a * 0.8f);
            }
        } else {                                                                                      // the inside of the front cover: the left hand page
            rect(f, spine - w - 4, top - 3 - lift, spine, bot + 4 - lift, LEATHER, a);
            rect(f, spine - w, top + 2 - lift, spine, bot - 2 - lift, PAPER2, a);
            if (w > 40) script(f, spine - w + 8, top + 12 - lift, w - 16, a);
        }
        rect(f, spine - 2, top - 3, spine + 2, bot + 4, GOLD, a);                                      // spine
        for (int p = 0; p < 4; p++) {                                                                 // pages turning
            float q = (age - 25f - p * 2.6f) / 6f;
            if (q <= 0f || q >= 1f) continue;
            float s = (float) Math.cos(Math.PI * q);
            int pw = Math.round(BW * s), rise = Math.round((float) Math.sin(Math.PI * q) * 16);
            for (int k = 0; k < 10; k++) {                                                            // ten strips give the page its curl
                int x0 = spine + pw * k / 10, x1 = spine + pw * (k + 1) / 10, h = rise * (k + 1) / 10;
                rect(f, Math.min(x0, x1), top + 2 - h, Math.max(x0, x1), bot - 2 - h, mix(PAPER2, PAPER, k / 9f), a);
                rect(f, Math.min(x0, x1), top - h + 1, Math.max(x0, x1), top - h + 2, HI, a);
                if (k > 0 && k < 9) for (int l = 0; l < 6; l++) rect(f, Math.min(x0, x1), top + 14 - h + l * 7, Math.max(x0, x1), top + 16 - h + l * 7, INK, 0.3f * a);
            }
        }
    }

    private static void trim(Fill f, int x0, int y0, int x1, int y1, float a) {
        if (x1 - x0 < 6) return;
        rect(f, x0, y0, x1, y0 + 1, GOLD, a);
        rect(f, x0, y1 - 1, x1, y1, GOLD, a);
        rect(f, x0, y0, x0 + 1, y1, GOLD, a);
        rect(f, x1 - 1, y0, x1, y1, GOLD, a);
        for (int i = 0; i < 4; i++) diamond(f, (i & 1) == 0 ? x0 + 4 : x1 - 5, i < 2 ? y0 + 4 : y1 - 5, 3, GOLD, a);
    }

    private static void script(Fill f, int x, int y, int w, float a) {
        for (int i = 0; i < 6; i++) rect(f, x, y + i * 7, x + w - (i * 13 % 23), y + i * 7 + 2, INK, 0.55f * a);
    }

    /** Four heart shaped leaves on the diagonals with a gap between them, and a stem; drawn as one run per row and leaf. */
    private static void clover(Fill f, int cx, int cy, int r, int rgb, float a) {
        if (r < 3) return;
        for (int y = -r; y <= r; y++) {
            int from = 0;
            boolean in = false;
            for (int x = -r; x <= r + 1; x++) {
                boolean hit = x <= r && leaf(x, y, r);
                if (hit && !in) from = x;
                else if (!hit && in) rect(f, cx + from, cy + y, cx + x, cy + y + 1, rgb, a);
                in = hit;
            }
        }
        for (int i = 0; i < r / 2; i++) rect(f, cx + i * i / r, cy + r * 3 / 5 + i, cx + i * i / r + 2, cy + r * 3 / 5 + i + 1, rgb, a);
        diamond(f, cx, cy, Math.max(2, r / 6), HI, a);
    }

    private static boolean leaf(int x, int y, int r) {
        int ax = Math.abs(x), ay = Math.abs(y);
        if ((ax < 1 || ay < 1) && ax + ay > r / 5) return false;                                      // the gaps
        double lo = Math.min(ax, ay), hi = Math.max(ax, ay), t = hi == 0 ? 1 : lo / hi;               // 0 on an axis, 1 on the diagonal
        double reach = r * (0.45 + 0.75 * Math.sqrt(t)) - (t > 0.8 ? (t - 0.8) * r * 1.3 : 0);        // round lobes, a notch in the tip
        return x * x + y * y <= reach * reach;
    }

    private static void ring(Fill f, int cx, int cy, int rx, int ry, int n, float part, float turn, int rgb, float a) {
        for (int i = 0; i < Math.round(n * part); i++) {
            double t = i * Math.PI * 2 / n + turn;
            int x = cx + (int) Math.round(Math.cos(t) * rx), y = cy + (int) Math.round(Math.sin(t) * ry), s = i % 12 == 0 ? 3 : rx > 90 ? 2 : 1;
            rect(f, x, y, x + s, y + s, rgb, a);
        }
    }

    private static void disc(Fill f, int cx, int cy, int rx, int ry, int rgb, float a) {
        int step = Math.max(1, ry / 24);                                                              // big glows use taller rows: fewer fills
        for (int y = -ry; y < ry; y += step) {
            double v = (y + step / 2.0) / ry;
            int half = (int) Math.round(rx * Math.sqrt(Math.max(0, 1 - v * v)));
            rect(f, cx - half, cy + y, cx + half, cy + y + step, rgb, a);
        }
    }

    private static void diamond(Fill f, int cx, int cy, int r, int rgb, float a) {
        for (int i = -r; i <= r; i++) rect(f, cx - (r - Math.abs(i)), cy + i, cx + (r - Math.abs(i)) + 1, cy + i + 1, rgb, a);
    }

    private static void rect(Fill f, int x0, int y0, int x1, int y1, int rgb, float a) {
        int alpha = Math.round(255 * Math.min(1f, a));
        if (alpha >= 4 && x1 > x0 && y1 > y0) f.fill(x0, y0, x1, y1, alpha << 24 | rgb);
    }

    private static int mix(int a, int b, float t) {
        int r = Math.round((a >> 16 & 255) * (1 - t) + (b >> 16 & 255) * t), g = Math.round((a >> 8 & 255) * (1 - t) + (b >> 8 & 255) * t), bl = Math.round((a & 255) * (1 - t) + (b & 255) * t);
        return r << 16 | g << 8 | bl;
    }

    private static float frac(float v) { return v - (float) Math.floor(v); }

    private static float smooth(float t) {
        t = t < 0f ? 0f : t > 1f ? 1f : t;
        return t * t * (3f - 2f * t);
    }
}
