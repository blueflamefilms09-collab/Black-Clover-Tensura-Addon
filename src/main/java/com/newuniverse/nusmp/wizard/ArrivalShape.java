package com.newuniverse.nusmp.wizard;

/**
 * 7.56.0: the grimoire that comes from the tower's shelf, made of light only (pure maths, unit tested; drawn by vfx.client.layer.GrimoireArrivalLayer). Sparks gather into an open book, it flies to the player
 * with a trail and turning pages, stops in front of the eyes with the sign of its cover above it, and falls apart into sparks that go into the player. At most {@link #MAX} sparks a frame.
 */
public final class ArrivalShape {
    private ArrivalShape() {}

    /** One spark: where, how big (half the side), its colour (ARGB, drawn as light), and whether it is a wide soft glow. */
    public interface Sink { void spark(double x, double y, double z, double size, int argb, boolean glow); }

    /** The signs, in the order of {@code blackclover.Kingdom}'s suits. */
    public static final int CLOVER = 0, SPADE = 1, HEART = 2, DIAMOND = 3;
    public static final int MAX = 560, GATHER = 18, HOVER = 40, DISSOLVE = 16;
    private static final int COLS = 9, ROWS = 12, TRAIL = 96, ORBIT = 28, SIGN = 104, EDGE = 44;
    private static final int GOLD = 0xFFD070, PAPER = 0xFFF2D8;

    /** How many ticks the way takes, for this many blocks. */
    public static int duration(double blocks) { return (int) Math.max(80, Math.min(120, 60 + blocks * 2)); }

    private static double own(int i, int salt) { double v = Math.sin(i * 12.9898 + salt * 78.233) * 43758.5453; return v - Math.floor(v); }

    static double ease(double v) { v = Math.max(0, Math.min(1, v)); return v * v * (3 - 2 * v); }

    /** The middle of the book at {@code t}: from the shelf in a bow, winding a little, to {@code goal}. */
    static double[] path(double t, double dur, double[] shelf, double[] goal) {
        double u = (t - GATHER * .6) / (dur - HOVER - GATHER * .6), k = ease(u), side = Math.sin(Math.PI * k), wind = t * .16;
        return new double[]{shelf[0] + (goal[0] - shelf[0]) * k + Math.cos(wind) * side * 1.1, shelf[1] + (goal[1] - shelf[1]) * k + side * 1.2 + Math.sin(t * .11) * .05, shelf[2] + (goal[2] - shelf[2]) * k + Math.sin(wind) * side * 1.1};
    }

    /** All sparks of this moment. {@code look}: the player's level view direction (x, z). {@code color}: the magic's. {@code step}: 1 = every spark, 2 = every other one (far away). */
    public static void draw(double t, double dur, double[] shelf, double[] eye, double[] look, int color, int suit, int leaves, int step, Sink out) {
        double[] goal = {eye[0] + look[0] * 1.9, eye[1] - .28, eye[2] + look[1] * 1.9}, chest = {eye[0], eye[1] - .45, eye[2]};
        double[] c = path(t, dur, shelf, goal);
        double come = ease(t / GATHER), near = ease((t - (dur - HOVER - 14)) / 18), go = Math.max(0, (t - (dur - DISSOLVE)) / DISSOLVE), scale = 1.25 - .55 * near;
        // the book looks at the player and leans back a little
        double nx = eye[0] - c[0], ny = eye[1] - c[1], nz = eye[2] - c[2], flat = Math.sqrt(nx * nx + nz * nz);
        if (flat < 1e-3) { nx = -look[0]; nz = -look[1]; flat = 1; }
        nx /= flat; nz /= flat;
        double lean = Math.atan2(ny, Math.max(flat, 1.2)) * .6 + .30 * near, bank = Math.sin(t * .13) * .22 * (1 - near);
        double[] f = {nx * Math.cos(lean), Math.sin(lean), nz * Math.cos(lean)}, r0 = {nz, 0, -nx}, u0 = {-nx * Math.sin(lean), Math.cos(lean), -nz * Math.sin(lean)}, r = new double[3], up = new double[3];
        for (int a = 0; a < 3; a++) { r[a] = r0[a] * Math.cos(bank) + u0[a] * Math.sin(bank); up[a] = u0[a] * Math.cos(bank) - r0[a] * Math.sin(bank); }
        int magic = bright(color);
        double glow = come * (1 - ease(go * 1.3));
        out.spark(c[0], c[1], c[2], 1.5 * scale, argb(magic, .34 * glow), true);
        out.spark(c[0], c[1], c[2], .8 * scale, argb(GOLD, .30 * glow), true);

        double open = .34 + (1 - near) * .34 * Math.sin(t * .42) + .10 * near, pw = .62, big = step > 1 ? 1.35 : 1;
        int n = 0;
        for (int side = -1; side <= 1; side += 2) for (int row = 0; row < ROWS; row++) for (int col = 0; col < COLS; col++, n++) {
            if (n % step != 0) continue;
            double x = (col + .6) / COLS * pw, y = (row / (ROWS - 1.0) - .5) * .86;
            if (row > 0 && row < ROWS - 1 && col < COLS - 1) { x += (own(n, 11) - .5) * .040; y += Math.sin(t * .12 + n * 2.3) * .010; }      // written by hand, and alive
            boolean rim = row == 0 || row == ROWS - 1 || col == COLS - 1, ink = !rim && col > 0 && row % 2 == 1 && own(n, 3) > .16;
            double wink = .75 + .25 * Math.sin(t * .35 + n * 1.7);
            put(out, n, t, come, go, c, chest, r, up, f, side * x * Math.cos(open), y, x * Math.sin(open) + .06 * Math.sin(Math.PI * x / pw), scale, (ink ? .042 : .030) * big, ink ? argb(magic, wink) : argb(PAPER, rim ? .85 : .42 * wink));
        }
        double flip = (t * .055) % 1, turn = open + (Math.PI - 2 * open) * ease(flip * 1.25);                                             // one page is always turning
        for (int row = 0; row < 9; row++) for (int col = 0; col < 5; col++, n++) {
            if (n % step != 0) continue;
            double x = (col + 1) / 5.0 * pw, y = (row / 8.0 - .5) * .82, a = turn + .35 * Math.sin(Math.PI * flip) * (x / pw);
            put(out, n, t, come, go, c, chest, r, up, f, x * Math.cos(a), y, x * Math.sin(a) + .03, scale, .032 * big, argb(col == 4 || row == 0 || row == 8 ? PAPER : magic, .8 * Math.sin(Math.PI * Math.min(1, flip * 1.25))));
        }
        for (int i = 0; i < EDGE; i++, n++) {                                                                                                  // the golden cover, seen from behind too
            if (n % step != 0) continue;
            double q = i / (double) EDGE * 4, w = q - Math.floor(q), x = q < 1 ? w : q < 2 ? 1 : q < 3 ? 1 - w : 0, y = q < 1 ? -1 : q < 2 ? w * 2 - 1 : q < 3 ? 1 : 1 - w * 2;
            for (int side = -1; side <= 1; side += 2) if ((i & 1) == (side > 0 ? 0 : 1)) put(out, n, t, come, go, c, chest, r, up, f, side * x * .70 * Math.cos(open), y * .50, x * .70 * Math.sin(open) - .05, scale, .040 * big, argb(GOLD, .95));
        }
        for (int i = 0; i < SIGN && near > 0; i += step) {                                                                                     // the sign of the cover rises out of the pages
            double[] s = sign(suit, leaves, i / (double) SIGN);
            double size = (suit == CLOVER ? .40 : .30) * near;
            put(out, 900 + i, t, 1, go, c, chest, r, up, f, s[0] * size, .52 + .42 * near + s[1] * size, .12, 1, .030 * big, argb(suit == CLOVER && i % 2 == 0 ? GOLD : magic, near));
        }
        for (int i = 0; i < ORBIT; i += step) {                                                                                                // two threads of sparks wind around it
            double a = t * .17 + i * Math.PI * 2 / 14, h = Math.sin(t * .09 + i * .45 + (i >= 14 ? Math.PI : 0)), rad = .95 * scale;
            double x = c[0] + Math.cos(i >= 14 ? -a : a) * rad, y = c[1] + h * .5 * scale, z = c[2] + Math.sin(i >= 14 ? -a : a) * rad, in = ease(go * 1.4);
            out.spark(x + (chest[0] - x) * in, y + (chest[1] - y) * in, z + (chest[2] - z) * in, .034 * big, argb(i >= 14 ? GOLD : magic, .8 * come * (1 - in)), false);
        }
        for (int i = 1; i <= TRAIL; i += step) {                                                                                               // what it leaves on its way sinks slowly
            double back = t - i * .4;
            if (back < 0) break;
            double[] q = path(back, dur, shelf, goal);
            double wide = .12 + i * .008, fade = (1 - i / (double) (TRAIL + 1)) * Math.min(1, Math.hypot(Math.hypot(q[0] - c[0], q[1] - c[1]), q[2] - c[2]) / .9);
            int id = (int) Math.floor(back / .4) * 3 + 7;                                                                                    // the same spark keeps its place while it ages
            out.spark(q[0] + (own(id, 5) - .5) * wide * 2, q[1] + (own(id, 6) - .5) * wide * 2 - i * .006, q[2] + (own(id, 8) - .5) * wide * 2, (.075 * fade + .015) * big, argb(id % 2 == 0 ? GOLD : magic, .8 * fade * (1 - near * .7) * (1 - Math.min(1, go))), false);
        }
    }

    /** One spark of the book: it flies in from around the shelf while the book gathers, and into the player's chest, winding, when it falls apart. */
    private static void put(Sink out, int i, double t, double come, double go, double[] c, double[] chest, double[] r, double[] up, double[] f, double x, double y, double z, double scale, double size, int argb) {
        double px = c[0] + (r[0] * x + up[0] * y + f[0] * z) * scale, py = c[1] + (r[1] * x + up[1] * y + f[1] * z) * scale, pz = c[2] + (r[2] * x + up[2] * y + f[2] * z) * scale, fade = 1;
        if (come < 1) {
            double far = (1 - come) * (1.2 + own(i, 1) * 1.6), a = own(i, 2) * Math.PI * 2 + (1 - come) * 3, h = own(i, 4) * 2 - 1;
            px += Math.cos(a) * far; pz += Math.sin(a) * far; py += h * far * .8;
            fade = come;
        }
        if (go > 0) {
            double s = ease((go - own(i, 9) * .35) / .65), a = own(i, 10) * Math.PI * 2 + go * 5, ring = Math.sin(Math.PI * s) * .40;
            px += (chest[0] - px) * s + Math.cos(a) * ring; py += (chest[1] - py) * s + Math.sin(a * .7) * ring * .6; pz += (chest[2] - pz) * s + Math.sin(a) * ring;
            fade *= 1 - s;
        }
        if (fade > .02) out.spark(px, py, pz, size * scale, scaleAlpha(argb, fade), false);
    }

    /** A point of the sign's outline, {@code q} 0..1 around it, about 1 in every direction. A clover is hearts with their points together. */
    static double[] sign(int suit, int leaves, double q) {
        if (suit == DIAMOND) {
            double a = q * 4 % 1; int k = (int) (q * 4) % 4;
            double[][] p = {{0, 1}, {.68, 0}, {0, -1}, {-.68, 0}, {0, 1}};
            return new double[]{p[k][0] + (p[k + 1][0] - p[k][0]) * a, p[k][1] + (p[k + 1][1] - p[k][1]) * a};
        }
        if (suit == HEART) return heart(q);
        if (suit == SPADE) {
            if (q > .80) { double s = (q - .80) / .20 * 3 % 1; int k = (int) ((q - .80) / .20 * 3); return k == 1 ? new double[]{(s - .5) * .8, -1.15} : new double[]{(k == 0 ? -1 : 1) * (.05 + .35 * s * s), -.45 - .70 * s}; }      // the foot
            double[] h = heart(q / .80);
            return new double[]{h[0] * .95, -h[1] * .8 + .15};
        }
        int n = Math.max(3, Math.min(5, leaves));
        double part = q * (n + .5);
        if (part >= n) { double s = (part - n) * 2; return new double[]{.12 * s * s, -.12 - s * .95}; }                          // the stem
        double[] h = heart(part % 1);
        double a = Math.PI * 2 * (int) part / n + (n == 4 ? Math.PI / 4 : 0), hx = h[0] * (n == 5 ? .27 : n == 4 ? .34 : .40), hy = .10 + (h[1] + 1.05) * .43;
        return new double[]{hx * Math.cos(a) + hy * Math.sin(a), hy * Math.cos(a) - hx * Math.sin(a)};
    }

    private static double[] heart(double q) {
        double a = q * Math.PI * 2, s = Math.sin(a);
        return new double[]{s * s * s, (13 * Math.cos(a) - 5 * Math.cos(2 * a) - 2 * Math.cos(3 * a) - Math.cos(4 * a)) / 16};
    }

    /** Light cannot be black: a dark magic keeps its hue and gets bright enough to be seen. */
    static int bright(int rgb) {
        int r = rgb >> 16 & 255, g = rgb >> 8 & 255, b = rgb & 255, m = Math.max(r, Math.max(g, b));
        if (m >= 190) return rgb & 0xFFFFFF;
        if (m < 12) return 0x9A86C8;
        return r * 190 / m << 16 | g * 190 / m << 8 | b * 190 / m;
    }

    private static int argb(int rgb, double alpha) { return (int) (Math.max(0, Math.min(1, alpha)) * 255) << 24 | rgb & 0xFFFFFF; }

    private static int scaleAlpha(int argb, double k) { return (int) ((argb >>> 24) * k) << 24 | argb & 0xFFFFFF; }
}
