package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * Hollow Firmament, 80 ticks: a ball of glass with a night sky in it ({@link GlassDome}) shuts over the field from its highest point down. Its stars light one after another (2 to 25), thin lines join them to four signs, at 28 it is shut
 * and a band of star runes orbits it. It turns while three dead stars fall (35, 43, 51); then the signs let go of the sky and come down as they are, lie on the ground at 58, and the glass runs down after them and goes up in grains of light.
 * From outside you see the night deep in the ball through a clear near wall, so the foes in it stay in sight; from inside it is the whole sky. The stars hang far behind it.
 */
final class HollowFirmament {
    private static final int WHITE = 0xFFFDF6FF, LILAC = 0xFFC4AEFF, VIOLET = 0xFF8A52F0, INDIGO = 0xFF3A2C9C, NIGHT = 0xFF05030F, DUSK = 0xFF21155C, GOLD = 0xFFFFC65A, PALE = 0xFFFFEDC4, ROSE = 0xFFE070E8;
    private static final float MID = 6.5f, TAU = 6.2832f, PI = 3.1416f, DEG = PI / 180, GAP = 60 * DEG, HIT = 58, RIVER = 2.6f;
    /** The signs hang this far out in the ball, and in its near half they are this bright. */
    private static final float DEEP = 0.86f, LEAST = 0.4f;
    /** The four signs, the crooked W, the hook, the ladle and the swan: degrees sideways and up for each star, the first is the brightest; and which stars are joined. */
    private static final float[][] STARS = {{0, 47, -24, 50, -13, 24, 10, 18, 25, 44}, {-18, 58, -7, 45, -3, 29, 6, 16, 19, 13, 24, 26}, {-20, 13, -24, 32, -11, 38, 0, 46, 7, 33, 24, 39, 22, 57}, {0, 60, 1, 42, 0, 12, -22, 35, 21, 47}};
    private static final int[][] TIES = {{1, 2, 2, 0, 0, 3, 3, 4}, {0, 1, 1, 2, 2, 3, 3, 4, 4, 5}, {0, 1, 1, 2, 2, 3, 3, 4, 4, 5, 5, 6, 6, 3}, {0, 1, 1, 2, 3, 1, 1, 4}};
    /** The glass with the night in it. */
    private static final GlassDome SKY = new GlassDome(MID, 13.65f, 0xD821155C, 0xE00D0730, 0xF605030F, 0xFF8E6CFF, 0xFFE4DCFF, 0xFFE9DEFF);
    private static final float R = SKY.r, FIELD = 12, TOP = MID + R;
    private static final float[] P = SKY.p, A = new float[3], B = new float[3];

    private HollowFirmament() {}

    static void draw(MagicMesh m, float t) {
        if (t >= 80) return;
        m.hold(0);
        SKY.look(m, (float) Math.pow(smooth((t - 1) / 27), 0.6), (float) Math.pow(clamp((t - HIT) / 13), 1.5));      // the night on its way down, and the hole that opens after it
        float turn = 0.006f * t, band = clamp((t - 12) / 16), left = 1 - smooth((t - HIT) / 11);
        floor(m, t);
        if (SKY.there()) {
            SKY.wall(m, 1);
            river(m, t, turn); galaxy(m, t, turn);
            SKY.ribbon(m, false, 1.9f, 1.11f, 0.80f, 0.20f, 2.2f + t * 0.004f, t * 0.0035f, band, left);      // after the milky way and the galaxy: by day they would cover the runes
            far(m, t, turn); deep(m, t, turn); trails(m, t, turn);
            SKY.hem(m, t, false, LILAC, VIOLET, INDIGO, 0.8f * smooth((t - 1) / 3)); SKY.hem(m, t, true, LILAC, VIOLET, INDIGO, 1);
            SKY.glass(m, t, smooth((t - 2) / 8));
        }
        SKY.ribbon(m, true, 1.9f, 1.11f, 0.80f, 0.20f, 2.2f + t * 0.004f, t * 0.0035f, band, left);
        ground(m, t);
        signs(m, t, turn);
        falls(m, t);
        motes(m, t);
    }

    private static float there(float el, float soft) { return SKY.there(el, soft); }
    private static float seen() { return SKY.far(); }
    private static void on(float az, float el) { SKY.on(az, el); }
    /** A star with rays that is only {@code on} bright: smaller and deeper in colour. Its alpha stays, for less of that burns the rays away and leaves a flat diamond. */
    private static void spark(MagicMesh m, float x, float y, float z, float half, float turn, int c, float on) { if (on > 0.02f) m.sprite(SPARK, true, x, y, z, half * dim(on), turn, blend(INDIGO, c, 0.25f + 0.75f * on)); }
    private static float dim(float on) { return smooth(on * 4) * (0.35f + 0.65f * on); }

    // ------------------------------------------------------------------ the sky
    /** The milky way, dimmed by its colour and not by its alpha, which would tear its edges: a wide band that rises from the horizon, passes beside the highest point and goes down on the other side. */
    private static void river(MagicMesh m, float t, float turn) {
        int n = m.some(20, 12);
        float ca = cos(RIVER + turn), sa = sin(RIVER + turn), tip = 0.42f, ct = cos(tip), st = sin(tip);
        for (int i = 0; i <= n; i++) {
            float s = mix(-0.5f, PI + 0.5f, i / (float) n), cs = cos(s), ss = sin(s);
            for (int k = 0; k <= 4; k++) {
                float w = (k - 2) * 0.47f, cw = cos(w), sw = sin(w), x = cw * cs, u = cw * ss, y = u * ct - sw * st, z = u * st + sw * ct;       // over the pole, leaning by tip
                P[0] = x * ca - z * sa; P[1] = y; P[2] = x * sa + z * ca;
                float el = (float) Math.asin(Math.max(-1, Math.min(1, P[1]))), a = there(el, 0.3f) * seen() * smooth((el - SKY.base) / 0.35f), hue = 0.5f + 0.5f * sin(s * 5 + 1);
                m.node(SKY.x(0.96f), SKY.y(0.96f), SKY.z(0.96f), s * 0.45f + 0.3f, k / 4f, alpha(blend(NIGHT, blend(blend(VIOLET, 0xFF5A78FF, hue), k == 2 ? LILAC : ROSE, k == 2 ? 0.3f : 0.25f * (1 - hue)), 0.62f * a), 0.80f * a * (k == 0 || k == 4 ? 0.5f : 1)));
            }
        }
        m.net(MILKY, true, 5);
        for (int i = 0, e = m.some(36, 14); i < e; i++) {                       // its stars, thick in the middle
            float s = 0.15f + 2.85f * rnd(i, 41), w = (rnd(i, 42) + rnd(i, 43) - 1) * 0.72f, cw = cos(w), x = cw * cos(s), u = cw * sin(s), y = u * ct - sin(w) * st, z = u * st + sin(w) * ct;
            P[0] = x * ca - z * sa; P[1] = y; P[2] = x * sa + z * ca;
            m.sprite(SOFT, true, SKY.x(0.95f), SKY.y(0.95f), SKY.z(0.95f), (SKY.outside() ? 1.7f : 1.35f) * (0.06f + 0.09f * rnd(i, 44)), 0, alpha(i % 4 == 0 ? PALE : WHITE, there(SKY.el(), 0.2f) * seen() * (0.6f + 0.4f * sin(t * 0.3f + i))));
        }
        for (int i = 0; i < 12; i++) {                                         // breaths of colour deep in it
            float el = 0.05f + 0.75f * rnd(i, 3), s = 0.35f + 0.35f * i, u = sin(s);
            if (i < 8) { P[0] = cos(s) * ca - u * st * sa; P[1] = u * ct; P[2] = cos(s) * sa + u * st * ca; el = SKY.el(); }      // eight lie under the band and soften it
            else on(RIVER - PI / 2 + turn + (i - 9.5f) * 0.45f, el);         // four make a veil in the empty half
            m.sprite(SOFT, true, SKY.x(0.94f), SKY.y(0.94f), SKY.z(0.94f), (i < 8 ? 3.8f : 6.5f) + 2.8f * rnd(i, 4), 0, alpha(i % 3 == 0 ? 0xFFB43CC8 : i % 3 == 1 ? 0xFF2C48D8 : VIOLET, (SKY.outside() ? 0.24f : 0.30f) * there(el, 0.3f) * seen()));
        }
    }

    /** Another island of stars, far off in the half of the sky that the milky way leaves empty: it lies aslant and turns very slowly. It is flat, so it goes out before it could stand over the outline of the ball. */
    private static void galaxy(MagicMesh m, float t, float turn) {
        on(RIVER - PI / 2 + turn, 0.42f);
        float side = SKY.outside() ? P[0] * SKY.ex + P[1] * SKY.ey + P[2] * SKY.ez : -1, on = there(0.42f, 0.3f) * smooth((0.3f - side) / 0.7f), x = SKY.x(0.88f), y = SKY.y(0.88f), z = SKY.z(0.88f), nx = -P[0] + 0.5f, ny = -P[1] + 1.1f, nz = -P[2];
        m.sign(GALAXY, true, x, y, z, nx, ny, nz, 4.2f * dim(on), t * 0.004f, blend(NIGHT, 0xFFB49CFF, 0.75f * on));
    }

    /** Single stars far behind the dome: each is drawn where your look at it goes through the dome, so they shift against the signs when you walk. */
    private static void far(MagicMesh m, float t, float turn) {
        for (int i = 0, n = m.some(60, 30); i < n; i++) {
            float y = -0.40f + 1.40f * rnd(i, 11), a = i * 2.4f + turn, w = (float) Math.sqrt(1 - y * y), k = 1.1f + 2.2f * rnd(i, 12), dx = cos(a) * w * k - SKY.ex, dy = y * k - SKY.ey, dz = sin(a) * w * k - SKY.ez;
            float dd = dx * dx + dy * dy + dz * dz, de = dx * SKY.ex + dy * SKY.ey + dz * SKY.ez, root = de * de - dd * (SKY.away * SKY.away - 1);
            if (root <= 0) continue;
            float s = (-de + (float) Math.sqrt(root)) / dd;
            if (s <= 0) continue;
            P[0] = SKY.ex + dx * s; P[1] = SKY.ey + dy * s; P[2] = SKY.ez + dz * s;
            if (SKY.el() < SKY.base + 0.02f) continue;
            float b = rnd(i, 13), wink = 0.65f + 0.35f * sin(t * (0.2f + 0.4f * rnd(i, 14)) + i * 2), on = there(SKY.el(), 0.10f) * seen() * wink;
            float size = SKY.outside() ? 1.7f : 1.35f;
            int c = i % 7 == 0 ? GOLD : i % 3 == 0 ? LILAC : WHITE;
            if (b > 0.78f) spark(m, SKY.x(0.98f), SKY.y(0.98f), SKY.z(0.98f), size * (0.38f + 0.44f * rnd(i, 15)), 0, c, on);
            else m.sprite(SOFT, true, SKY.x(0.98f), SKY.y(0.98f), SKY.z(0.98f), size * (0.10f + 0.10f * b), 0, alpha(c, on));
        }
    }

    /** Dust of stars that hangs in the ball itself, near and far, so you see how deep it is. It keeps away from your eyes and from the field where they fight. */
    private static void deep(MagicMesh m, float t, float turn) {
        for (int i = 0, n = m.some(34, 16); i < n; i++) {
            float y = -0.15f + 1.05f * rnd(i, 31), a = i * 2.4f + turn * (2 + 3 * rnd(i, 34)), k = 0.35f + 0.55f * rnd(i, 32), w = (float) Math.sqrt(1 - y * y);
            A[0] = cos(a) * w * k * R; A[1] = MID + y * k * R + 0.25f * sin(t * 0.06f + i); A[2] = sin(a) * w * k * R;
            float on = there((float) Math.asin(y), 0.2f) * near(m) * (0.6f + 0.4f * sin(t * 0.25f + i * 2)), size = 0.8f + 0.5f * rnd(i, 33);
            int c = i % 6 == 0 ? GOLD : i % 3 == 0 ? LILAC : WHITE;
            if (i % 5 == 0) spark(m, A[0], A[1], A[2], 0.36f * size, 0, c, on); else m.sprite(SOFT, true, A[0], A[1], A[2], 0.09f * size, 0, alpha(c, on));
        }
    }

    /** What the glass becomes when it opens: grains of light that let go of its edge and rise. */
    private static void motes(MagicMesh m, float t) {
        for (int i = 0, n = m.some(40, 18); i < n; i++) {
            float f = (i + 0.5f) / n, born = HIT + 13 * (float) Math.pow(f, 1 / 1.5), u = (t - born) / 11;
            if (u <= 0 || u >= 1) continue;
            on(i * 2.4f, mix(PI / 2, SKY.base, f));
            float o = 1 + 0.05f * ease(u);
            float x = SKY.x(o) + 0.4f * sin(i + t * 0.2f), y = SKY.y(o) + 2.6f * ease(u) * (0.5f + rnd(i, 51)), z = SKY.z(o);
            int c = i % 4 == 0 ? GOLD : i % 2 == 0 ? LILAC : WHITE;
            if (i % 3 == 0) spark(m, x, y, z, 0.55f, 0, c, 1 - u); else m.sprite(SOFT, true, x, y, z, 0.16f * (1 - u), 0, alpha(c, 1 - u * u));
        }
    }

    /** While it stands the sky turns round the dead star at its top, and its stars draw their circles. */
    private static void trails(MagicMesh m, float t, float turn) {
        float grow = smooth((t - 27) / 26), on = smooth((t - 27) / 5) * (1 - smooth((t - 56) / 6));
        if (on <= 0) return;
        for (int i = 0, n = m.some(15, 9); i < n; i++) {
            float el = PI / 2 - 0.13f - 0.52f * (i + 0.5f) / n, a = i * 2.4f + turn * 2, len = (0.35f + 0.9f * rnd(i, 21)) * grow + 0.02f;
            for (int q = 0; q <= 6; q++) {
                float f = q / 6f;
                on(a - len * (1 - f), el);
                m.point(SKY.x(0.97f), SKY.y(0.97f), SKY.z(0.97f), 0.055f + 0.05f * rnd(i, 22), alpha(blend(i % 4 == 0 ? GOLD : VIOLET, i % 4 == 0 ? PALE : WHITE, f), on * f * 0.95f * seen()));
            }
            m.ribbon(SOFT, true, 0, 0.5f);
        }
    }

    // ------------------------------------------------------------------ the signs
    /** How high star i of sign s stands, seen from the middle of the ball: a little below it at the lowest, so the signs stand before your eyes on the ground. */
    private static float high(int s, int i) { return (STARS[s][i * 2 + 1] * 1.32f - 22) * DEG; }

    /** When star i of sign s lights: one after another in every sign at once, but never before the hem of the night has gone over it (the curve of {@code shut} in {@link #draw}, turned round). */
    private static float born(int s, int i) {
        float gone = (float) Math.pow((PI / 2 - high(s, i)) / (PI / 2 - SKY.base), 1 / 0.6), hem = 1 + 27 * (0.5f - sin((float) Math.asin(1 - 2 * gone) / 3));
        return Math.max(2 + 4.5f * i + 1.1f * s, hem + 0.5f);
    }

    /** Where star i of sign s is: on the sky, then straight down under its place, each sign a little after the other and all of them there at 58. Gives how bright it is: where you see no night behind it only {@code least} is left, until it comes down. */
    private static float star(int s, int i, float t, float turn, float least, float[] out) {
        float el = high(s, i);
        on(GAP + (53 + 72 * s + STARS[s][i * 2]) * DEG + turn, el);
        float f = (float) Math.pow(clamp((t - 49 - 0.5f * s) / (HIT - 49 - 0.5f * s)), 2.4);
        out[0] = SKY.x(DEEP); out[1] = mix(SKY.y(DEEP), 0.14f, f); out[2] = SKY.z(DEEP);
        return mix(mix(least, 1, seen()) * there(el, 0.12f), 1, f);
    }

    /** A star right before your eyes grows faint, so it never fills the picture. */
    private static float near(MagicMesh m) { float x = m.eye(0) - A[0], y = m.eye(1) - A[1], z = m.eye(2) - A[2]; return clamp(((float) Math.sqrt(x * x + y * y + z * z) - 1.5f) / 5); }

    private static void signs(MagicMesh m, float t, float turn) {
        float hit = clamp((t - HIT) / 5), flash = t < HIT ? 0 : (1 - hit) * (1 - hit), left = 1 - smooth((t - 63) / 11), fall = smooth((t - 50) / 6) * (t < HIT ? 1 : 0);
        if (left <= 0) return;
        int nth = 0;
        for (int s = 0; s < 4; s++) {
            int n = STARS[s].length / 2, ties = TIES[s].length / 2;
            for (int i = 0; i < n; i++, nth++) {
                float at = born(s, i), born = ease((t - at) / 5), pop = born <= 0 ? 0 : 1 - smooth((t - at) / 8);
                if (born <= 0) continue;
                float see = star(s, i, t, turn, LEAST, A) * left * near(m), big = i == 0 ? 1.15f : 0.62f + 0.16f * (i % 3), hum = 1 + 0.12f * sin(t * 0.4f + nth * 1.7f);
                float size = big * born * hum * (1 + 0.9f * pop + 0.25f * flash), up = clamp((A[1] - 0.3f) / 1.2f);
                if (up > 0) spark(m, A[0], Math.max(A[1], size * 0.7f), A[2], size, 0, i == 0 ? PALE : WHITE, see * up);
                if (up < 1) for (int k = 0; k < (i == 0 ? 2 : 1); k++) m.sign(SPARK, true, A[0], 0.12f, A[2], 0, 1, 0, size * (k == 0 ? 1.2f : 0.7f) * dim(see * (1 - up)), k * 0.785f, k == 0 ? PALE : GOLD);
                if (i == 0 && up > 0) spark(m, A[0], A[1], A[2], 0.6f * big * born, 0.785f, GOLD, see * up);
                m.sprite(SOFT, true, A[0], A[1], A[2], (0.55f + 0.5f * pop) * big, 0, alpha(i % 2 == 0 ? GOLD : VIOLET, 0.55f * see));
                if (fall > 0) m.streak(RIBBON, true, A[0], A[1], A[2], 0, 2.6f * fall, 0, 0.10f, alpha(LILAC, 0.75f * fall * see), alpha(VIOLET, 0));
                if (t >= HIT && t < HIT + 14) {                                       // it lies on the ground, and its light goes up
                    float u = (t - HIT) / 14, w = 1 - u;
                    m.sign(SOFT, true, A[0], 0.05f, A[2], 0, 1, 0, (1.6f + 0.9f * flash) * big, 0, alpha(blend(VIOLET, GOLD, i % 2 == 0 ? 0.4f * flash : 0), (0.6f + 0.3f * flash) * w));      // the flash is a soft light under it
                    for (int k = 0; k < 2; k++) m.sprite(SPARK, true, A[0] + (rnd(nth, k) - 0.5f) * 1.2f * ease(u), 0.2f + (1.6f + 2.4f * rnd(nth, k + 5)) * ease(u), A[2] + (rnd(nth, k + 9) - 0.5f) * 1.2f * ease(u), 0.24f * w, 0, alpha(k == 0 ? GOLD : LILAC, w));
                }
            }
            for (int k = 0; k < ties; k++) {                                       // the lines: a hair of light in a soft breath, bent like the sky, never touching the stars
                int a = TIES[s][k * 2], b = TIES[s][k * 2 + 1];
                float pen = smooth((t - Math.max(8 + 1.1f * s + 3 * k, Math.max(born(s, a), born(s, b)) + 1)) / 7);
                if (pen <= 0) continue;
                float sa = star(s, a, t, turn, LEAST, A), sb = star(s, b, t, turn, LEAST, B), l = (float) Math.sqrt((A[0] - B[0]) * (A[0] - B[0]) + (A[1] - B[1]) * (A[1] - B[1]) + (A[2] - B[2]) * (A[2] - B[2])), gap = Math.min(0.3f, 0.42f / Math.max(0.1f, l)), bow = l * l / 90 * (1 - smooth((t - 50) / 8));
                float mx = (A[0] + B[0]) / 2, my = (A[1] + B[1]) / 2, mz = (A[2] + B[2]) / 2, ml = Math.max(0.1f, (float) Math.sqrt(mx * mx + my * my + mz * mz));
                for (int o = 0; o < 2; o++) {
                    for (int q = 0; q <= 4; q++) {
                        float f = mix(gap, gap + (1 - 2 * gap) * pen, q / 4f), y = 4 * f * (1 - f) * bow / ml, thin = 0.45f + 0.55f * sin(PI * clamp((f - gap) / (1 - 2 * gap)));
                        m.point(mix(A[0], B[0], f) + mx * y, mix(A[1], B[1], f) + my * y, mix(A[2], B[2], f) + mz * y, (o == 0 ? 0.22f + 0.1f * flash : 0.075f) * thin, alpha(o == 0 ? VIOLET : PALE, mix(sa, sb, f) * left * (o == 0 ? 0.5f : 0.85f)));
                    }
                    m.ribbon(SOFT, true, 0, 0.5f);
                }
            }
        }
        for (int k = 0; k < 2; k++) hoop(m, 0, 0, FIELD, (t - HIT - 2.2f * k) / 13, k == 1 ? GOLD : LILAC, 28);
    }

    /** A fine ring of light that runs out over the ground. */
    private static void hoop(MagicMesh m, float x, float z, float wide, float e, int c, int sides) {
        if (e <= 0 || e >= 1) return;
        float r = wide * ease(e), w = 0.10f + 0.013f * wide;
        m.ring(0, Math.max(0.01f, r - w * 1.8f), alpha(VIOLET, 0)); m.ring(0, r, alpha(c, 1 - e)); m.ring(0, r + w, alpha(VIOLET, 0));
        m.turned(SOFT, true, x, 0.1f, z, 0, 1, 0, sides, 0, 0, 0.5f, 0.5f, 0, EVEN);
    }

    // ------------------------------------------------------------------ the ground
    /** The night lies on the ground as well, so the ball is closed below. */
    private static void floor(MagicMesh m, float t) {
        float on = smooth((t - 6) / 20) * (1 - smooth((t - 62) / 14));
        if (on <= 0) return;
        m.ring(0, 0.02f, alpha(NIGHT, 0.42f * on)); m.ring(0, FIELD * 0.55f, alpha(0xFF0A0624, 0.56f * on)); m.ring(0, FIELD, alpha(DUSK, 0.80f * on));
        m.turned(SOFT, false, 0, 0.03f, 0, 0, 1, 0, 28, 0, 0, 0.5f, 0.5f, 0, EVEN);
    }

    private static void ground(MagicMesh m, float t) {
        m.sigil(SIGIL_VOID, 0, 0.06f, 0, 0, 1, 0, 3.3f, t * 0.018f, 0.05f, clamp(t / 13), smooth((t - 58) / 12), alpha(GOLD, 0.95f), alpha(LILAC, 0.95f));
        float up = span(t, 1, 6, 14, 24);                                      // what she lifts with the staff: a thread of light that opens the sky at its top
        if (up > 0) {
            for (int o = 0; o < 2; o++) {
                for (int q = 0; q <= 10; q++) { float f = q / 10f, g = f * smooth(t / 6), w = 0.5f * (1 - f); m.point(-0.8f * (1 - g) + 0.35f * w * sin(g * 9 - t * 0.5f) * f, mix(3.0f, TOP * 0.99f, g), 0.3f * (1 - g) + 0.35f * w * cos(g * 9 - t * 0.5f) * f, (o == 0 ? 0.4f : 0.07f) * (0.4f + 0.6f * sin(PI * f)), alpha(o == 0 ? VIOLET : PALE, up * (o == 0 ? 0.5f : 0.9f))); }
                m.ribbon(o == 0 ? SOFT : RIBBON, true, o == 0 ? 0 : 2, o == 0 ? 0.5f : -t * 0.08f);
            }
            m.light(0, TOP * 0.99f, 0, 3.4f * up, LILAC, up);
        }
        float crown = smooth((t - 13) / 9) * (1 - smooth((t - 58) / 8)), last = span(t, 60, 65, 66, 76);
        if (crown > 0) dead(m, 0, TOP * 0.84f, 0, 0.95f * crown, t * 0.02f, crown);
        if (last > 0) { m.sprite(SPARK, true, 0, TOP * 0.84f, 0, 2.8f * last, 0, alpha(PALE, last)); m.light(0, TOP * 0.84f, 0, 2.2f * last, VIOLET, last); }      // the star at the top goes out
        // the edge of the field: a fine double ring with one gap, as in her halo, written round once; the shut sky stands on it
        float pen = clamp(t / 14) * 1.1f, shut = span(t, 26, 28, 28, 36), on = 1 - smooth((t - 70) / 9);
        for (int o = 0; o < 3; o++) {
            int n = m.some(40, 24);
            for (int q = 0; q <= n; q++) {
                float f = q / (float) n, a = GAP + 14 * DEG + (TAU - 28 * DEG) * f, r = o == 2 ? FIELD - 0.45f : FIELD;
                m.point(cos(a) * r, 0.08f + 0.02f * o, sin(a) * r, o == 0 ? 0.4f + 0.7f * shut : o == 1 ? 0.075f : 0.04f, alpha(o == 0 ? VIOLET : o == 1 ? PALE : GOLD, on * clamp((pen - f) * 8) * clamp(Math.min(f, 1 - f) * 12 + 0.1f) * (o == 0 ? 0.4f + 0.4f * shut : 0.8f)));
            }
            m.ribbon(o == 0 ? SOFT : RIBBON, true, o == 0 ? 0 : 9, o == 0 ? 0.5f : t * 0.02f);
        }
    }

    /** A dead star: a round dark body, its light still in the cracks, with a thin rim of violet round it. */
    private static void dead(MagicMesh m, float x, float y, float z, float r, float roll, float on) {
        if (r < 0.03f) return;
        m.lamp(-0.4f, 1, 0.3f, 0.1f, 0xFF0C0818);
        m.orb(MOON, false, x, y, z, r, roll, 0xFF4A3C68, LAMP, 16);
        float dx = m.eye(0) - x, dy = m.eye(1) - y, dz = m.eye(2) - z, l = r * 1.02f / Math.max(0.1f, (float) Math.sqrt(dx * dx + dy * dy + dz * dz));
        m.sprite(CRACK, true, x + dx * l, y + dy * l, z + dz * l, r * 0.98f, roll, alpha(VIOLET, on));
        m.halo(x, y, z, r, r * 3.4f, alpha(VIOLET, 0.6f * on)); m.halo(x, y, z, r, r * 1.5f, alpha(LILAC, 0.8f * on));
    }

    /** A dead star comes down in a sleeve of night; where it goes in, the ground is sky for a moment: a dark pool with stars in it and fine rings running out. */
    private static void falls(MagicMesh m, float t) {
        for (int i = 0; i < 3; i++) {
            float u = t - 24 - 8 * i, a = i == 0 ? 1.75f : i == 1 ? 0.35f : 3.6f, d = 5.4f + 1.2f * i, x = cos(a) * d, z = sin(a) * d;
            if (u <= 0 || u >= 26) continue;
            if (u < 14) {
                float f = (float) Math.pow(clamp(u / 11), 1.6), y = 10 * (1 - f) + 0.8f, l = (0.8f + 4.4f * f) * (1 - 0.7f * clamp((u - 11) / 3)), sink = 0.9f * clamp(u - 10), s = clamp(u / 3) * (1 - clamp((u - 11) / 3));
                for (int o = 0; o < 3; o++) {
                    for (int q = 0; q <= 6; q++) { float g = q / 6f; m.point(x + 0.12f * g * sin(g * 6 - t), y - 0.35f * f - sink + l * g, z + 0.12f * g * cos(g * 6 - t), (o == 0 ? 1.0f : o == 1 ? 0.95f : 0.12f) * (1 - 0.85f * g) * Math.min(1, 0.55f + 3 * g), alpha(o == 0 ? NIGHT : o == 1 ? VIOLET : WHITE, s * (1 - g) * (o == 0 ? 0.8f : o == 1 ? 0.7f : 0.9f))); }
                    m.ribbon(o == 0 ? SMOKE : o == 1 ? FLAME : RIBBON, o > 0, o == 0 ? 0 : 1.1f, o == 0 ? 0.5f : -t * 0.09f);
                }
                if (sink < 1.8f) dead(m, x, y - 0.35f * f - sink, z, 0.55f * clamp(u / 3), t * 0.12f + i, s);
            }
            float b = (u - 11) / 15;
            if (b <= 0) continue;
            float left = 1 - b, open = ease(b * 2.2f), fl = left * left * left;
            A[0] = x; A[1] = 0.6f; A[2] = z;
            float clear = Math.min(1, near(m) * 3);                            // you may stand right in it
            m.sign(SOFT, false, x, 0.06f, z, 0, 1, 0, 3.6f * open, 0, alpha(NIGHT, 0.95f * smooth(left * 2)));
            m.sprite(SPARK, true, x, 0.7f, z, 2.2f * fl * clear, 0, alpha(PALE, left)); m.sprite(SOFT, true, x, 0.5f, z, 2.6f, 0, alpha(VIOLET, 0.8f * fl * clear));
            for (int k = 0; k < 3; k++) {
                hoop(m, x, z, 3.3f, b * 1.5f - 0.2f * k, k == 1 ? GOLD : LILAC, 24);
            }
            for (int k = 0; k < 14; k++) { float w = k * 2.4f, r = 2.5f * (float) Math.sqrt((k + 0.5f) / 14) * open, y = 0.12f + (k % 3 == 0 ? 2.6f * rnd(k, i) * b : 0); m.sprite(k % 4 == 0 ? SPARK : SOFT, true, x + cos(w) * r, y, z + sin(w) * r, k % 4 == 0 ? 0.3f * left * clear : 0.09f * clear, 0, alpha(k % 3 == 0 ? GOLD : WHITE, smooth(left * 1.6f))); }
        }
    }
}
