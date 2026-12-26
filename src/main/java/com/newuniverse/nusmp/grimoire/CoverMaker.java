package com.newuniverse.nusmp.grimoire;

/**
 * The covers of a mixed magic's book: one designed book, not two halves. The more solid magic ({@link SymbolMaker#plan}) gives the leather, the other one the inlay of the border; the pair's own sign stands in
 * metal and enamel in a medallion, the leaves of the clover in a boss of their own, and the ornaments speak of the two surfaces (sparks, waves, frost, thorns, ...). Rules of taste: one deep leather, one inlay that is clearly
 * lighter or darker, one metal for every line, bright colours only as enamel. The same pair always has the same book. Works on sheets of levels (see {@link CloverPainter}). Pure: no game classes.
 */
final class CoverMaker {
    private CoverMaker() {}

    /** What a level means on these covers: the metal, the inlay, sunk leather, the enamels of the two magics and the light on them. */
    private static final byte METAL = 1, INLAY = 2, SUNK = 3, ENAMEL = 4, ENAMEL_B = 5, LIGHT = 6;
    /** Where the big medallion and the boss with the leaves stand, and how big they are (dots of the 128 x 160 cover). */
    private static final float MEDALLION = 35, BOSS = 14, BIG_Y = 68, BOSS_Y = 129, BAND = 12, OUT = 4.5f;

    private static boolean below(int seed) { return (seed >>> 4 & 3) != 0; }                      // the leaves stand under the sign, on every fourth book over it

    /** The design a mixed book is drawn in: the leader's leather with the pair's own colours, always on a book with straight corners, for the border needs them. */
    static CloverDesign design(CloverDesign lead, String[] parents) {
        SymbolMaker.Plan p = SymbolMaker.plan(parents[0], parents[1]);
        int leather = leather(p), inlay = inlay(p, leather);
        return new CloverDesign(lead.name(), java.util.Set.of("tall", "cord").contains(lead.body()) ? lead.body() : "bound", lead.leather().equals("ruin") ? "soot" : lead.leather(), true, false, leather, -1, inlay, enamel(BookPalette.bookGlow(p.leader())), enamel(BookPalette.bookGlow(p.follower())),
                BookPalette.mix(BookPalette.bookGlow(p.leader()), 0xFFF4E0, .82f), -1, 0, (80 - (below(p.seed()) ? BOSS_Y : 160 - BOSS_Y)) / 160 * 13.6f, .60f);
    }

    private static float lum(int c) { return ((c >> 16 & 255) * .30f + (c >> 8 & 255) * .59f + (c & 255) * .11f) / 255; }

    /** A colour with its light moved to {@code to}. */
    private static int light(int c, float to) {
        float l = lum(c);
        if (l > to && (c >> 16 & 255) > (c & 255) + 50 && (c >> 8 & 255) > (c & 255) + 40) { c = BookPalette.mix(c, 0x6A2E08, Math.min(.6f, (l - to) * 1.6f)); l = lum(c); }      // dark yellow is a warm brown, not olive
        return l > to ? BookPalette.mix(c, 0x0A0608, 1 - to / l) : BookPalette.mix(c, 0xFFF8EC, (to - l) / Math.max(.05f, .97f - l));
    }

    /** Leather is deep, so that metal and enamel stand out; a magic that is pale by nature (snow, light, cotton) keeps a lighter book. */
    private static int leather(SymbolMaker.Plan p) {
        int c = BookPalette.bookCover(p.leader());
        return lum(c) > .74f ? c : lum(c) > .5f ? light(c, .34f) : light(c, Math.min(lum(c), .20f));
    }

    /** The follower's leather, far enough from the leader's in light to be told apart. */
    private static int inlay(SymbolMaker.Plan p, int leather) {
        int c = BookPalette.bookCover(p.follower());
        float l = lum(leather), at = lum(c);
        return l > .74f ? light(c, Math.min(at, .20f)) : light(c, Math.max(l + .14f, Math.min(at, .42f)));
    }

    private static int enamel(int glow) { return light(glow, Math.max(lum(glow), .44f)); }

    /** The leader's sheet with new covers and a new spine; the pages stay. {@code pale} = the leaves are black and need pale ground. On a cream book the drawings stand on the dark inlay. */
    static byte[] sheet(byte[] lead, byte[] follow, String[] pair, boolean pale) {
        int s = CloverPainter.scale(lead);
        SymbolMaker.Plan p = SymbolMaker.plan(pair[0], pair[1]);
        byte[] sign = SymbolMaker.sign(lead, follow, pair[0], pair[1]), out = lead.clone();
        byte ground = lum(leather(p)) > .74f ? INLAY : SUNK;
        new Cover(out, s, CloverPainter.FRONT, p, lead, follow, sign, ground).front(pale);
        new Cover(out, s, CloverPainter.BACK, p, lead, follow, sign, ground).back();
        new Cover(out, s, CloverPainter.SPINE, p, lead, follow, sign, ground).spine();
        return out;
    }

    /** One board. Places are in dots of the unscaled sheet. */
    private static final class Cover {
        private final byte[] out, lead, follow, sign;
        private final int s, seed, medal;
        private final int[] r;
        private final byte ground;
        private final SymbolMaker.Plan p;

        Cover(byte[] out, int s, int[] r, SymbolMaker.Plan p, byte[] lead, byte[] follow, byte[] sign, byte ground) {
            this.out = out; this.s = s; this.r = r; this.p = p; this.lead = lead; this.follow = follow; this.sign = sign; this.ground = ground;
            seed = p.seed(); medal = (seed >>> 16 & 0x7FFF) % 6;
            for (int y = 0; y < r[3] * s; y++) for (int x = 0; x < r[2] * s; x++) set(x, y, 0);
        }

        private void set(int x, int y, int v) { if (x >= 0 && y >= 0 && x < r[2] * s && y < r[3] * s) out[(r[1] * s + y) * CloverPainter.W * s + r[0] * s + x] = (byte) v; }

        void front(boolean pale) {
            float big = below(seed) ? BIG_Y : 160 - BIG_Y, boss = below(seed) ? BOSS_Y : 160 - BOSS_Y;
            frame(follow);
            field(64, big, boss);
            medallion(64, big, MEDALLION, true);
            picture(sign, new int[]{0, 0, 96, 128}, 64 - 48, big - 55, 1, false, MEDALLION - 3.4f, 64, big);
            stem(big, boss);
            boss(64, boss, BOSS, pale ? LIGHT : ground);
            for (int side = -1; side <= 1; side += 2) small(lead, 64 + side * 30, boss, ENAMEL, side > 0);
        }

        void back() {
            frame(follow);
            field(64, 80, -99);
            medallion(64, 80, 30, false);
            picture(follow, SymbolMaker.BIG, 64 - 23, 80 - 23, 46 / 54f, true, 27, 64, 80);
            small(lead, 64, 80 - 47, ENAMEL, false); small(lead, 64, 80 + 47, ENAMEL, true);
        }

        void spine() {
            for (int y = 0; y < 160 * s; y++) for (int x = 0; x < 40 * s; x++) {
                float v = (y + .5f) / s, m = Math.abs(v - 80), at = Math.min(Math.min(Math.abs(m - 20), Math.abs(m - 52)), Math.abs(m - 75));
                if (at < .8f || at > 3.2f && at < 4) set(x, y, METAL); else if (at <= 3.2f) set(x, y, INLAY);
            }
            small(lead, 20, 80, ENAMEL, false); small(follow, 20, 44, ENAMEL_B, false); small(follow, 20, 116, ENAMEL_B, false);
        }

        // ------------------------------------------------ the border: an inlaid band between two lines, a ribbon of the follower's kind on it, its small sign in the corners
        private void frame(byte[] corner) {
            int style = (seed >>> 20 & 0x7FF) % 3;
            float w = r[2], h = r[3];
            for (int py = 0; py < r[3] * s; py++) for (int px = 0; px < r[2] * s; px++) {
                float x = (px + .5f) / s, y = (py + .5f) / s, ex = Math.min(x, w - x), ey = Math.min(y, h - y), e = Math.min(ex, ey) - OUT, cx = OUT + BAND / 2 + 2.6f, d;
                float dx = Math.abs(ex - cx), dy = Math.abs(ey - cx);
                d = style == 0 ? (float) Math.hypot(dx, dy) - 10.6f : style == 1 ? (dx + dy) * .84f - 10.4f : Math.max(Math.max(dx, dy) - 9.8f, (dx + dy) * .7071f - 11.4f);      // corner: round, on its point, cut square
                if (d < 0) { set(px, py, d > -1.5f ? METAL : ground); continue; }
                if (e < 0 || e > BAND) continue;
                if (e < 1.5f || e > BAND - 1.2f) { set(px, py, METAL); continue; }
                if (d < 1.3f) { set(px, py, INLAY); continue; }
                boolean across = ey < ex;                                                      // along the top or bottom, or along a side
                float along = across ? x - w / 2 : y - h / 2, len = across ? w - 2 * (cx + 11.6f) : h - 2 * (cx + 11.6f), n = Math.max(1, Math.round(len / 11f)), period = len / n;
                float t = along / period + (n % 2 == 0 ? 0 : .5f), v = (e - .15f - BAND / 2) / (BAND / 2 - 2.4f);
                set(px, py, Math.abs(along) < len / 2 && ribbon(p.surface(), t - (float) Math.floor(t), v, (int) Math.floor(t)) ? METAL : INLAY);
            }
            float c = OUT + BAND / 2 + 2.6f;
            for (int k = 0; k < 4; k++) small(corner, k % 2 == 0 ? c : w - c, k < 2 ? c : h - c, ENAMEL_B, k % 2 == 1);
        }

        /** One link of the ribbon: t 0 .. 1 along it, v -1 .. 1 across it (outwards to inwards). */
        private static boolean ribbon(String surface, float t, float v, int i) {
            float u = 2 * t - 1, au = Math.abs(u), av = Math.abs(v), wave = (float) Math.sin(2 * Math.PI * t);
            return switch (surface) {
                case "sparks", "cracks" -> Math.abs(v - (1.5f * Math.abs(((t + .25f) % 1) * 2 - 1) - .75f)) < .30f || au < .10f && v > .35f && v < .9f;                             // lightning
                case "plain" -> Math.abs(v - .55f * wave) < .24f || Math.hypot((t - .25f) * 5.5f, v + .62f) < .30f || Math.hypot((t - .75f) * 5.5f, v - .62f) < .30f;              // waves with their drops
                case "smoke", "ink" -> { float q = (float) Math.hypot(u * 1.25f, v); yield Math.abs(q - .72f) < .17f && !(u > 0 && v > 0) || q < .26f || u > .3f && Math.abs(v - .7f) < .16f; }      // curls
                case "frost", "glint" -> Math.abs(au * 1.25f + av - .86f) < .20f || au * 1.5f + av < .26f || au > .86f && av < .22f;                                               // cut stones
                case "moss", "veins" -> { float q = (float) Math.sin(Math.PI * Math.min(1, t * 1.15f)); yield av < .10f || Math.abs(av - .42f * q - .12f) < .30f * q && t < .87f; }          // leaves on a stalk
                case "bristle", "thorns" -> Math.abs(v) < .14f || (i % 2 == 0 ? v : -v) > 0 && au < .55f && (i % 2 == 0 ? v : -v) < .95f - 1.7f * au;                              // a thorned branch
                case "petals", "scales" -> { float q = (float) Math.hypot(u, (v + .75f) * .78f); yield Math.abs(q - .92f) < .17f || q < .34f; }                                    // scales
                case "runes" -> { float k = t * 6; yield av > .62f && av < .95f && (v < 0 || k < 1 || k > 3) || k < 1 && av < .95f || k > 3 && k < 4 && v > -.25f && v < .95f || k > 1.8f && k < 4 && Math.abs(v + .1f) < .16f; }      // a key pattern
                case "stitch" -> Math.abs(au * .95f - av) < .17f && au < .8f || au > .92f && av < .3f;                                                                             // cross stitch
                case "drips" -> { float q = (float) Math.hypot(u * 1.3f, v - .25f); yield q < .50f || v < .25f && v > -.85f && au * 1.3f < .45f * (v + .85f) || au > .88f && av < .25f; }      // drops
                case "rust" -> Math.abs(((t * 2 + v * .32f) % 1 + 1) % 1 - .5f) < .26f && av < .75f;                                                                              // a rope
                default -> Math.hypot(u * 1.3f, v) < .5f;                                                                                                                         // studs
            };
        }

        // ------------------------------------------------ the field between border and medallion
        private void field(float cx, float cy, float boss) {
            int kind = (seed >>> 12 & 0xFF) % 3;
            float x0 = OUT + BAND + 3.4f, w = r[2], h = r[3];
            for (int py = 0; py < r[3] * s; py++) for (int px = 0; px < r[2] * s; px++) {
                float x = (px + .5f) / s, y = (py + .5f) / s, ex = Math.min(x, w - x) - x0, ey = Math.min(y, h - y) - x0;
                if (ex < 0 || ey < 0) continue;
                float dx = x - cx, dy = y - cy, d = shape(dx, dy, boss < 0 ? 30 : MEDALLION);
                if (d > 0 && d < 7.5f) {                                                       // the leader's light round the medallion
                    double a = Math.atan2(dx, -dy) / (Math.PI * 2);
                    int n = kind == 0 ? 32 : kind == 1 ? 20 : 24;
                    float t = (float) (a * n - Math.floor(a * n)) * 2 - 1, len = ((int) Math.floor(a * n) & 1) == 0 ? 6.6f : 3.6f, q = (d - 1.2f) / len;
                    boolean on = switch (kind) {
                        case 0 -> q > 0 && q < 1 && Math.abs(t) < .46f * (1 - q);                                        // rays
                        case 1 -> Math.hypot(t * 5.4f, d - 3.4f) < 1.75f;                              // beads
                        default -> q > 0 && q < 1 && Math.abs(t) < .50f * (float) Math.sin(Math.PI * Math.min(1, q * .9f + .08f));      // a wreath of leaves
                    };
                    if (on) { set(px, py, METAL); continue; }
                }
                if (d > 9 && Math.hypot(x - 64, y - boss) > BOSS + 4) {                         // a corner ornament in each corner, then a quiet pattern pressed into the leather
                    float q = ex + ey;
                    if (Math.abs(ex * ey - 7) < 1.9f + .10f * q && q < 19 && ex > .4f && ey > .4f) { set(px, py, METAL); continue; }
                    float gx = ((x - 64) + (y - cy)) / 9, gy = ((x - 64) - (y - cy)) / 9, fx = gx - Math.round(gx), fy = gy - Math.round(gy);
                    if (q > 23 && Math.max(Math.abs(fx), Math.abs(fy)) > .47f) set(px, py, SUNK);
                }
            }
        }

        // ------------------------------------------------ the medallion
        /** How far (dx, dy) lies outside the medallion's outline of size m; below 0 = inside. */
        private float shape(float dx, float dy, float m) {
            float ax = Math.abs(dx), ay = Math.abs(dy), k = .7071f * (ax + ay);
            return switch (medal) {
                case 0 -> (float) Math.hypot(dx, dy) - m;
                case 1 -> Math.max(Math.max(ax, ay), k) - m * .96f;                              // eight sides
                case 2 -> Math.min(Math.max(ax, ay) - m * .82f, k - m * .82f);                   // two squares, an eight-pointed star
                case 3 -> { float o = m * .46f; yield Math.min(Math.min((float) Math.hypot(ax - o, dy), (float) Math.hypot(dx, ay - o)) - m * .62f, (float) Math.hypot(dx, dy) - m * .80f); }      // four lobes
                case 4 -> Math.max(ax * .866f + ay * .5f, ay) - m * .92f;                        // six sides
                default -> { double a = Math.atan2(dy, dx) * 6; yield (float) (Math.hypot(dx, dy) - m * (.95f + .05f * Math.cos(a * 2))); }      // a scalloped seal
            };
        }

        private void medallion(float cx, float cy, float m, boolean rich) {
            for (int py = 0; py < r[3] * s; py++) for (int px = 0; px < r[2] * s; px++) {
                float d = shape((px + .5f) / s - cx, (py + .5f) / s - cy, m);
                if (d < 0) set(px, py, d > -1.9f ? METAL : rich && d > -4.3f ? INLAY : rich && d > -5.1f ? METAL : ground);
                else if (d < 1.1f) set(px, py, SUNK);
            }
        }

        private void stem(float big, float boss) {
            int from = Math.round((Math.min(big, boss) + 10) * s), to = Math.round((Math.max(big, boss) - 10) * s);
            for (int y = from; y < to; y++) for (int x = 0; x < r[2] * s; x++) {
                float dx = Math.abs((x + .5f) / s - 64), v = (y + .5f) / s, dy = Math.abs(v - (big + boss) / 2 - (boss > big ? 2.5f : -2.5f));
                if (shape((x + .5f) / s - 64, v - big, MEDALLION) < 0 || Math.hypot(dx, v - boss) < BOSS) continue;
                if (dx < 1.1f || dx + dy < 4.2f) set(x, y, METAL);
            }
        }

        private void boss(float cx, float cy, float m, byte ground) {
            for (int py = 0; py < r[3] * s; py++) for (int px = 0; px < r[2] * s; px++) {
                float d = (float) Math.hypot((px + .5f) / s - cx, (py + .5f) / s - cy) - m;
                if (d < 0) set(px, py, d > -1.8f ? METAL : ground); else if (d < 1.2f) set(px, py, SUNK);
            }
        }

        // ------------------------------------------------ the drawings
        /** A small sign, its middle at (cx, cy). */
        private void small(byte[] from, float cx, float cy, byte fill, boolean mirrored) {
            int[] q = SymbolMaker.SMALL;
            for (int y = 0; y < q[3] * s; y++) for (int x = 0; x < q[2] * s; x++) {
                int v = level(from, q, mirrored ? q[2] * s - 1 - x : x, y);
                if (v != 0) set(Math.round((cx - q[2] / 2f) * s) + x, Math.round((cy - q[3] / 2f) * s) + y, v == SymbolMaker.INK ? METAL : v == SymbolMaker.BARE || v == SymbolMaker.LIT ? LIGHT : fill);
            }
        }

        /** A drawing with its ink in metal and its washes in enamel, cut to a circle; {@code second} = all of it is the follower's. */
        private void picture(byte[] from, int[] q, float x0, float y0, float size, boolean second, float cut, float cx, float cy) {
            int w = Math.round(q[2] * size * s), h = Math.round(q[3] * size * s);
            for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) {
                int v = level(from, q, (int) (x / size), (int) (y / size));
                if (v == 0) continue;
                float X = x0 + (x + .5f) / s, Y = y0 + (y + .5f) / s;
                if (shape(X - cx, Y - cy, cut) > -1.4f) continue;
                boolean b = second || v == SymbolMaker.WASH_B || v > SymbolMaker.LIT;
                set(Math.round(x0 * s) + x, Math.round(y0 * s) + y, v == SymbolMaker.INK ? METAL : v == SymbolMaker.BARE || v == SymbolMaker.LIT || v == SymbolMaker.LIT + 2 ? LIGHT : b ? ENAMEL_B : ENAMEL);
            }
        }

        private int level(byte[] m, int[] q, int x, int y) { return x < 0 || y < 0 || x >= q[2] * s || y >= q[3] * s ? 0 : m[(q[1] * s + y) * CloverPainter.W * s + q[0] * s + x]; }
    }
}
