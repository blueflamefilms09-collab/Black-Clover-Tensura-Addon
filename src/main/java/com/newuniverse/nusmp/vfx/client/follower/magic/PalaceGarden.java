package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * Palace Garden of Veils: her petal arrow goes up and a soft crescent moon opens where it flew. Its light lays a court of lace on the ground, sheer silk with a lace hem flies from column to column and hangs down beside them,
 * moving with every gust, blossoms drift through it; at the end the silk lets go and streams home into the moon. The columns with their crowns are those
 * of {@link Props}; the baked file holds only the pose.
 */
final class PalaceGarden {
    private static final int WHITE = 0xFFFFFAFC, PEARL = 0xFFEDE6F8, SILVER = 0xFFBFC8EE, BLUE = 0xFF6F7CC8, BLUSH = 0xFFFFC4D6, PINK = 0xFFFF92B6, ROSE = 0xFFE85C88, GOLD = 0xFFFFDC96, NIGHT = 0xFF5D5A84;
    private static final float TAU = 6.2832f, R = 11.6f, H = 6.4f, MX = 0, MY = 11, MZ = 8.6f, MR = 2.7f, LINE = 0.598f, HEM = 0.802f;
    /** When the wind goes through the veils (the sounds have the same moments). */
    private static final float[] GUST = {26, 36, 46, 57, 67};
    private static final float[] V = new float[10], A = new float[3];

    private PalaceGarden() {}

    static void draw(MagicMesh m, float t) {
        if (t >= 100) return;
        float end = clamp((t - 78) / 22), wind = 0;
        for (float g : GUST) wind += smooth((t - g + 4) / 5) * (1 - smooth((t - g - 1) / 9));
        for (int k = 0; k < 6; k++) Props.column(m, t, k, R);
        moon(m, t);
        for (int k = 0; k < 3; k++) shade(m, t, k, end);                         // before the lace: the see-through pictures are drawn in the order of their first use
        floor(m, t);
        // see-through cloth hides nothing by itself, so it is drawn from the far side of the court to the near one, the roses where they stand
        float eye = (float) Math.atan2(m.eye(2), m.eye(0)) / TAU, off = (float) Math.sqrt(m.eye(0) * m.eye(0) + m.eye(2) * m.eye(2));
        int near = Math.round(eye * 6 + 11.5f), bloom = Math.round(eye * 3 + 5.5f);
        for (int i = 3; i >= -1; i--) {
            if (i == (off > R - 3.4f ? 1 : -1)) for (int j = 1; j >= 0; j--) for (int e = -j; e <= j; e += 2) rose(m, t, (bloom + e) % 3, end);
            if (i >= 0) for (int e = i % 3 == 0 ? 1 : -1; e <= 1; e += 2) { int k = (near + e * i) % 6; veil(m, t, k, wind, off > R); fall(m, t, k, -1, wind); fall(m, t, k, 1, wind); }
        }
        arrow(m, t);
        blossoms(m, t, end, wind);
    }

    /** One small picture of the silk's lower row, hanging free in the air: 0 a blossom, 1 and 2 petals, 3 a pearl. */
    private static void petal(MagicMesh m, int pic, float x, float y, float z, float half, float spin, float tilt, float turn, int argb) {
        if (half < 0.01f || argb >>> 24 < 4) return;
        float c = cos(turn) * half, s = sin(turn) * half, cs = cos(spin), ss = sin(spin), ct = cos(tilt), st = sin(tilt), u = pic * 0.25f + 0.004f;
        // right (cs, 0, ss), up leans over by tilt
        float ux = -ss * st, uy = ct, uz = cs * st, rx = cs, rz = ss;
        for (int i = 0; i < 4; i++) {
            float p = i % 2 == 0 ? -1 : 1, q = i < 2 ? 1 : -1, a = p * c - q * s, b = p * s + q * c;
            m.node(x + rx * a + ux * b, y + uy * b, z + rz * a + uz * b, u + (i % 2) * 0.242f, i < 2 ? 0.815f : 0.998f, argb);
        }
        m.net(SILK, false, 2);
    }

    /** Lace laid as a ring: on the ground, or (with {@link #V} set) round the moon. */
    private static void lace(MagicMesh m, boolean flat, float x, float y, float z, int sides, int tiles, float turn, float r0, float r1, int c0, int c1, float pen) {
        int n = m.some(sides, 16);
        for (int i = 0; i <= n; i++) {
            float f = i / (float) n, a = TAU * f + turn, c = cos(a), s = sin(a), on = clamp((pen * 1.15f - f) * 6);
            for (int k = 0; k < 2; k++) {
                float r = k == 0 ? r0 : r1, p = c * r, q = s * r;
                m.node(flat ? x + p : x + V[3] * p + V[6] * q, flat ? y : y + V[7] * q, flat ? z + q : z + V[5] * p + V[8] * q, f * tiles, k == 0 ? LINE - 0.012f : HEM, alpha(k == 0 ? c0 : c1, on));
            }
        }
        m.net(SILK, !flat, 2);                                                   // on the ground it is cloth, or it would shine through the flowers and the silk
    }

    // ------------------------------------------------------------------ the arrow and the moon
    /** Petals of light gather in her bow; the arrow draws a ribbon of silk up into the sky. */
    private static void arrow(MagicMesh m, float t) {
        float x0 = 0.3f, y0 = 2.05f, z0 = 0.95f, dy = MY - y0, dz = MZ - z0, l = (float) Math.sqrt(dy * dy + dz * dz), ny = dy / l, nz = dz / l;
        if (t < 13) {
            float on = smooth((t - 1) / 5) * (1 - smooth((t - 10) / 2.5f));
            for (int k = 0; k < 2; k++) {                                        // two rings of lace before the arrow
                float pen = clamp((t - 1.5f - 2 * k) / 5), r = (1.15f - 0.35f * k) * (1 + 0.6f * smooth((t - 10) / 3)), d = 0.7f + 0.75f * k, g = t * (k == 0 ? 0.06f : -0.08f);
                for (int i = 0; i <= 32; i++) {
                    float a = TAU * i / 32 + g, c = cos(a), s = sin(a), w = on * clamp((pen * 1.2f - i / 32f) * 6);
                    for (int q = 0; q < 2; q++) { float e = r * (q == 0 ? 0.68f : 1); m.node(x0 + c * e, y0 + ny * d + nz * s * e, z0 + nz * d - ny * s * e, i * (k == 0 ? 7 : 6) / 32f, q == 0 ? LINE - 0.012f : HEM, alpha(q == 0 ? 0xFFF0B860 : k == 0 ? ROSE : 0xFF8C9AE0, 0.85f * w)); }
                }
                m.net(SILK, true, 2);
            }
            m.light(x0, y0, z0, 0.9f * on, PINK, 0.8f * on);
            for (int i = 0; i < 10; i++) { float f = frac(t * 0.11f + i * 0.1f), a = i * 2.4f + 4 * f, r = 1.7f * (1 - f); petal(m, 1 + i % 2, x0 + cos(a) * r, y0 + sin(a) * r * 0.8f, z0 + 0.4f + sin(a) * r * 0.5f, 0.14f, a, 0.6f + a, a, alpha(i % 2 == 0 ? BLUSH : PINK, on * sin(3.1416f * f))); }
        }
        float f = clamp((t - 10) / 7), gone = smooth((t - 19) / 10);
        if (t <= 10 || gone >= 1) return;
        float head = f * (1.5f - 0.5f * f), tail = head * smooth((t - 17) / 11);
        for (int o = 0; o < 3; o++) {
            for (int q = 0; q <= 16; q++) {
                float g = q / 16f, s = mix(tail, head, g), a = o * 2.094f + s * 9 - t * 0.2f, w = o == 0 ? 0 : 0.42f * sin(3.1416f * s) * (0.4f + 0.6f * smooth((t - 12) / 8));
                m.point(x0 + (MX - x0) * s + cos(a) * w, y0 + dy * s + nz * sin(a) * w, z0 + dz * s - ny * sin(a) * w, (o == 0 ? 0.16f : 0.12f) * (0.25f + 0.75f * sin(3.1416f * Math.min(1, g * 1.02f))), alpha(o == 0 ? WHITE : o == 1 ? PINK : SILVER, (1 - gone) * smooth(g * 4)));
            }
            m.ribbon(RIBBON, true, 2, -t * 0.08f);
        }
        if (f < 1) { float y = y0 + dy * head, z = z0 + dz * head; m.sprite(SPARK, true, x0 * (1 - head), y, z, 1.1f, 0, alpha(WHITE, 1)); m.light(x0 * (1 - head), y, z, 1.2f, PINK, 0.9f); }
        for (int i = 0; i < 16; i++) {                                          // petals fall out of its way
            float s = (i + 0.5f) / 16, e = (t - 10 - 7 * s) / 13;
            if (e <= 0 || e >= 1) continue;
            float a = i * 2.4f, r = 1.3f * ease(e); petal(m, 1 + i % 2, x0 * (1 - s) + cos(a) * r, y0 + dy * s + sin(a) * r * 0.5f - 1.6f * e * e, z0 + dz * s + sin(a) * r, 0.2f, a + t * 0.1f, t * 0.13f + i, a, alpha(i % 3 == 0 ? WHITE : i % 3 == 1 ? BLUSH : PINK, 1 - e * e));
        }
    }

    private static void moon(MagicMesh m, float t) {
        float up = ease((t - 16.5f) / 13), wane = smooth((t - 86) / 11), r = MR * up * (1 + 0.012f * sin(t * 0.2f)), on = up * (1 - smooth((t - 94) / 5)), left = 1 - wane;
        if (t < 16 || on <= 0) return;
        m.facing(MX, MY, MZ, V);
        float flash = 1 - clamp((t - 17) / 9), fill = smooth((t - 84) / 7) * (1 - smooth((t - 93) / 6)), roll = -0.42f + 0.05f * sin(t * 0.05f), cr = cos(roll), sr = sin(roll), c = mix(mix(0.93f, 0.40f, smooth((t - 17) / 16)), 1, wane);      // it opens as a hair of light and fills to a crescent
        float hx = MX + (V[3] * cr + V[6] * sr) * r * 0.62f, hy = MY + V[7] * sr * r * 0.62f, hz = MZ + (V[5] * cr + V[8] * sr) * r * 0.62f;      // its light comes from the lit side
        m.halo(hx, hy, hz, r, r * 3.2f, alpha(BLUE, 0.34f * on)); m.halo(hx, hy, hz, r * 0.8f, r * 1.5f, alpha(PEARL, 0.26f * on * left));
        int rows = 14, cols = 7;
        for (int i = 0; i <= rows && left > 0.01f; i++) {                      // the lit part, a real round surface with its seas; the shadow creeps in softly
            float a = 3.1416f * (i / (float) rows - 0.5f), v = sin(a), wide = cos(a);
            for (int k = 0; k <= cols; k++) {
                float g = k / (float) cols, u = wide * mix(c, 1, sin(g * 1.5708f)), w = (float) Math.sqrt(Math.max(0, 1 - u * u - v * v)), p = (u * cr - v * sr) * r, q = (u * sr + v * cr) * r;
                m.node(MX + V[3] * p + V[6] * q + V[0] * w * r, MY + V[7] * q + V[1] * w * r, MZ + V[5] * p + V[8] * q + V[2] * w * r, 0.5f + p / r * 0.47f, 0.5f - q / r * 0.47f, blend(NIGHT, blend(0xFFFFF6F2, BLUSH, 0.35f * (1 - g)), smooth(g * 2.1f)));
            }
        }
        if (left > 0.01f) m.net(MOON_FACE, false, cols + 1);
        float near = clamp((V[9] - r) / Math.max(1e-3f, V[9]));                  // it hangs one radius nearer to you than the limb, so it is as much smaller
        for (int i = 0; i <= rows; i++) {                                         // over the edge of the shadow light runs out softly into the dark side, which is only a breath of ash light
            float a = 3.1416f * (i / (float) rows - 0.5f), v = sin(a) * 0.995f, wide = cos(a);
            for (int k = 0; k <= 4; k++) {
                float u = wide * (k == 0 ? -1 : k == 1 ? mix(-1, c, 0.45f) : k == 2 ? c - 0.13f : k == 3 ? c + 0.12f * (1 - c) : c + 0.5f * (1 - c)), p = (u * cr - v * sr) * r * near, q = (u * sr + v * cr) * r * near;
                m.node(MX + V[3] * p + V[6] * q + V[0] * r, MY + V[7] * q + V[1] * r, MZ + V[5] * p + V[8] * q + V[2] * r, 0.5f, 0.5f, alpha(k < 2 ? BLUE : k == 2 ? SILVER : WHITE, (k == 1 ? 0.07f : k == 2 ? 0.15f * left : k == 3 ? 0.34f * left : 0) * on));
            }
        }
        m.net(SOFT, true, 5);
        for (int k = 0; k < 2; k++) {                                            // a thin line of light on the bright limb
            for (int i = 0; i <= 18; i++) { float a = 2.75f * (i / 18f - 0.5f), e = r * 1.01f, u = cos(a) * e, v = sin(a) * e, p = u * cr - v * sr, q = u * sr + v * cr; m.point(MX + V[3] * p + V[6] * q, MY + V[7] * q, MZ + V[5] * p + V[8] * q, (k == 0 ? 0.42f : 0.06f) * cos(a * 0.9f), alpha(k == 0 ? SILVER : WHITE, on * left * (k == 0 ? 0.5f : 0.9f))); }
            m.ribbon(SOFT, true, 0, 0.5f);
        }
        float open = ease((t - 19) / 14) * (1 + 0.5f * fill);
        lace(m, false, MX, MY, MZ, 40, 10, t * 0.005f, r * 1.22f * open, r * 1.66f * open, alpha(SILVER, 0.7f * on), alpha(PINK, 0.62f * on * (1 - fill)), smooth((t - 18) / 12));      // her halo of lace round it
        if (flash > 0) { m.sprite(SPARK, true, MX, MY, MZ, 4.6f * flash * flash, 0, alpha(WHITE, flash)); m.halo(MX, MY, MZ, 0, 4 * flash, alpha(PINK, 0.6f * flash)); }
        if (fill > 0) { m.light(MX, MY, MZ, 3.4f * fill, PINK, 0.75f * fill); m.sprite(SPARK, true, MX, MY, MZ, 4.2f * fill, 0, alpha(WHITE, fill)); }
        float beam = smooth((t - 20) / 10) * (1 - smooth((t - 76) / 12));
        for (int i = 0; i < 5 && beam > 0; i++) {                                // moonlight falls into the court
            float a = i * TAU / 5 + 0.4f, d = i == 0 ? 0 : 4.6f, gx = cos(a) * d, gz = sin(a) * d - 1, s = beam * (0.65f + 0.35f * sin(t * 0.07f + i * 2));
            for (int k = 0; k <= 4; k++) { float g = k / 4f; m.point(mix(MX, gx, g), mix(MY - 1, 0.05f, g), mix(MZ, gz, g), 0.7f + 1.5f * g, alpha(blend(PEARL, BLUE, g), s * 0.17f * (k == 0 ? 0 : k == 4 ? 0 : 1.1f - 0.6f * g))); }
            m.ribbon(SOFT, true, 0, 0.5f);
        }
    }

    /** The court: three rings of lace on the ground, written from the middle outward, in a pool of moonlight. */
    private static void floor(MagicMesh m, float t) {
        float on = 1 - smooth((t - 84) / 13);
        if (t < 13 || on <= 0) return;
        for (int k = 0; k < 3; k++) {
            float pen = smooth((t - 14 - 2.5f * k) / 13);
            lace(m, true, 0, 0.05f, 0, k == 0 ? 32 : k == 1 ? 32 : 48, k == 0 ? 8 : k == 1 ? 13 : 30, (k == 1 ? -1 : 1) * t * (0.006f - 0.002f * k), k == 0 ? 1.45f : k == 1 ? 4.1f : R - 0.65f, k == 0 ? 2.5f : k == 1 ? 5.7f : R + 0.55f, alpha(k == 1 ? PINK : SILVER, 0.76f * on), alpha(k == 1 ? BLUSH : k == 0 ? PINK : SILVER, 0.76f * on), pen);
        }
        float in = smooth((t - 16) / 14) * on;
        m.ring(0, 0.1f, alpha(PEARL, 0.2f * in)); m.ring(0, 5, alpha(BLUE, 0.2f * in)); m.ring(0, R, alpha(BLUE, 0.1f * in)); m.ring(0, R + 1.5f, alpha(BLUE, 0));
        m.turned(SOFT, true, 0, 0.035f, 0, 0, 1, 0, 28, 0, 0, 0.5f, 0.5f, 0, EVEN);
    }

    private static void shade(MagicMesh m, float t, int k, float end) {
        float at = TAU * (2 * k + 1) / 6; m.sign(SOFT, false, cos(at) * (R - 3.4f), 0.03f, sin(at) * (R - 3.4f), 0, 1, 0, 2.4f * ease((t - 12 - 2 * k) / 11), 0, alpha(0xFF1C0A1C, 0.5f * (1 - smooth((end - 0.35f) / 0.6f))));
    }

    /** A great rose in the court: three rings of petals that bend outward as it opens. The petals behind are drawn first, so it is right from every side. */
    private static void rose(MagicMesh m, float t, int k, float end) {
        float grow = ease((t - 12 - 2 * k) / 11), left = 1 - smooth((end - 0.35f) / 0.6f), at = TAU * (2 * k + 1) / 6, x = cos(at) * (R - 3.4f), z = sin(at) * (R - 3.4f), l = 2.2f * grow, open = 0.55f + 0.45f * smooth((t - 16 - 2 * k) / 16) + 0.05f * sin(t * 0.09f + k), look = (float) Math.atan2(m.eye(2) - z, m.eye(0) - x);
        if (l < 0.05f || left <= 0) return;
        for (int near = 0; near < 2; near++) for (int j = 0; j < 3; j++) {
            int row = near == 0 ? j : 2 - j, n = row == 2 ? 4 : 6;
            for (int i = 0; i < n; i++) {
                float a = TAU * (i + 0.5f * row) / n + 0.4f * k;
                if (cos(a - look) >= 0 != (near == 1)) continue;
                float c = cos(a), s = sin(a), big = l * (row == 0 ? 1 : row == 1 ? 0.82f : 0.6f), th = (row == 0 ? 1.0f : row == 1 ? 0.66f : 0.3f) * open, wide = big * (row == 2 ? 0.62f : 0.80f);
                int foot = row == 0 ? 0xFFA02C5C : row == 1 ? 0xFFC8446E : ROSE, tip = row == 0 ? ROSE : row == 1 ? 0xFFF67CA2 : PINK;
                for (int q = 0; q <= 3; q++) {
                    float g = q / 3f, b = th * (0.55f + 0.65f * g * g), d = big * (0.10f + g * sin(b)), y = 0.05f + big * g * cos(b);
                    for (int e = -1; e <= 1; e += 2) m.node(x + c * d - s * wide * e, y, z + s * d + c * wide * e, e < 0 ? 0.254f : 0.496f, mix(0.998f, 0.815f, g), alpha(blend(foot, tip, g), left));
                }
                m.net(SILK, false, 2);
            }
        }
        m.light(x, 0.55f * l, z, 0.34f * l, GOLD, 0.5f * clamp(left * 1.6f - 0.6f));
    }

    // ------------------------------------------------------------------ the silk
    private static float top(int k, float t) { return H * ease((t - 4 - k * 1.3f) / 13); }

    /** A knot of the silk on its way home: it lets go, sweeps round the court and up, and goes into the moon. */
    private static void home(float x, float y, float z, float go) {
        if (go > 0) {
            float a = 1.5f * go, c = cos(a), s = sin(a), X = x * c - z * s, Z = x * s + z * c, k = go * go * (3 - 2 * go);
            x = mix(X, MX, k); z = mix(Z, MZ, k); y = mix(y, MY, (float) Math.pow(go, 1.3)) + 1.6f * sin(3.1416f * go);
        }
        A[0] = x; A[1] = y; A[2] = z;
    }
    private static float go(float t, int k, float f) { return clamp((t - 79 - 0.7f * k - 4 * f) / 12); }

    /** Silk right before your eyes (the knot in {@link #A}) gives way, so it never fills the screen. */
    private static float clear(MagicMesh m) { float x = m.eye(0) - A[0], y = m.eye(1) - A[1], z = m.eye(2) - A[2]; return smooth(((float) Math.sqrt(x * x + y * y + z * z) - 1) / 3); }

    /** The veil from one column to the next: two sheets of cloth in soft swags, the front one of silver, the one behind of rose (and the other way round next door). */
    private static void veil(MagicMesh m, float t, int k, float wind, boolean outside) {
        float o = ease((t - 15 - k) / 12);
        if (o <= 0.02f) return;
        float a0 = TAU * (k + 0.5f) / 6 + 0.035f, span = (TAU / 6 - 0.07f) * o, high = Math.min(top(k, t), top((k + 1) % 6, t));
        int n = m.some(12, 8);
        for (int j = 0; j < 2; j++) {
            int s = outside ? 1 - j : j;                                            // the farther sheet first
            boolean rose = (k + s) % 2 == 1;
            float drop = s == 0 ? 0.75f : 1.75f, tall = s == 0 ? 1.75f : 1.55f, amp = (0.22f + 0.4f * wind) * (s == 0 ? 1 : 0.8f);
            for (int i = 0; i <= n; i++) {
                float f = i / (float) n, bow = sin(3.1416f * f), go = go(t, k, f), a = a0 + span * f, lead = smooth((1 - f) * 5 + (o - 0.86f) * 9), left = 1 - smooth((go - 0.55f) / 0.45f), loose = 1 - 0.85f * smooth(go * 1.2f);
                for (int q = 0, rows = 3 - s; q <= rows; q++) {
                    float g = q / (float) rows, wave = sin(f * 9 - t * 0.17f + k * 1.7f + s * 2 + g * 0.9f), flap = amp * g * (0.35f + bow) * wave + 0.10f * sin(f * 19 + t * 0.06f + k) * (0.3f + g), r = R - 0.32f * s + flap + 0.75f * wind * g * bow;
                    float y = high - 0.42f - drop * bow - (tall * (0.62f + 0.38f * bow)) * g * loose + 0.22f * wind * g * g * bow + 0.10f * g * sin(f * 13 - t * 0.21f + k);
                    home(cos(a) * r, y, sin(a) * r, go);
                    m.node(A[0], A[1], A[2], f * 4 * o + s * 0.4f, HEM * g, alpha(rose ? blend(BLUSH, PINK, g * 0.35f) : blend(PEARL, SILVER, g * 0.7f), 0.77f * left * lead * clear(m)));
                }
            }
            m.net(SILK, false, 4 - s);
        }
        for (int i = 0; i <= n; i++) {                                           // light runs along the hem
            float f = i / (float) n, bow = sin(3.1416f * f), a = a0 + span * f, go = go(t, k, f), wave = sin(f * 9 - t * 0.17f + k * 1.7f + 0.9f), r = R + (0.22f + 0.4f * wind) * (0.35f + bow) * wave + 0.10f * sin(f * 19 + t * 0.06f + k) * 1.3f + 0.75f * wind * bow, run = clamp(1 - Math.abs(frac(t * 0.022f + k * 0.17f) * 1.6f - 0.3f - f) * 3);
            home(cos(a) * r, high - 0.42f - 0.75f * bow - 1.75f * (0.62f + 0.38f * bow) * (1 - 0.85f * smooth(go * 1.2f)) + 0.22f * wind * bow + 0.10f * sin(f * 13 - t * 0.21f + k), sin(a) * r, go);
            m.point(A[0], A[1] + 0.06f, A[2], 0.14f + 0.08f * run, alpha(k % 2 == 0 ? PINK : GOLD, (0.16f + 0.28f * run) * o * (1 - go) * smooth((1 - f) * 5 + (o - 0.86f) * 9) * clear(m)));
        }
        m.ribbon(SOFT, true, 0, 0.5f);
    }

    /** A long fall of silk beside a column. Waves run down it and the wind carries its end along the court. */
    private static void fall(MagicMesh m, float t, int k, int s, float wind) {
        float o = ease((t - 19 - k) / 13);
        if (o <= 0.02f) return;
        float a0 = TAU * (k + 0.5f) / 6, high = top(k, t);
        for (int i = 0; i <= 7; i++) {
            float g = i / 7f, go = go(t, k, 0.4f + 0.6f * g), left = 1 - smooth((go - 0.5f) / 0.45f), loose = 1 - 0.8f * smooth(go * 1.2f), wave = sin(g * 5.2f - t * 0.16f + k * 2.1f + s), y = high - 0.4f - (H - 1.15f) * g * o * (1 - 0.10f * wind * g);
            for (int q = 0; q <= 2; q++) {
                float e = q / 2f, wide = (0.55f + 0.75f * (float) Math.sqrt(g)) * loose, side = s * Math.max(0.44f + 0.45f * e, 0.40f + wide * e + s * (0.55f * wave * g + 1.35f * wind * g * g)), out = (q == 1 ? 0.24f : 0) + 0.45f * g * sin(g * 4 - t * 0.13f + k + e * 1.5f) + 0.5f * wind * g, a = a0 + side / R;
                home(cos(a) * (R + out), y + 0.35f * wind * g * g * e, sin(a) * (R + out), go);
                m.node(A[0], A[1], A[2], e * 0.5f + k * 0.37f, i == 7 ? HEM : LINE * g * 7 / 6f, alpha((k + (s > 0 ? 1 : 0)) % 2 == 0 ? blend(PEARL, SILVER, g) : blend(BLUSH, PINK, g * 0.45f), 0.8f * left * clear(m)));
            }
        }
        m.net(SILK, false, 3);
    }

    // ------------------------------------------------------------------ the blossoms
    private static void blossoms(MagicMesh m, float t, float end, float wind) {
        float on = smooth((t - 14) / 10) * (1 - smooth((t - 92) / 7));
        for (int i = 0, n = m.some(52, 22); i < n; i++) {                       // they drift round the court on the wind and sink; at the end they rise
            float f = frac(t * (0.006f + 0.005f * rnd(i, 1)) + rnd(i, 2)), a = rnd(i, 3) * TAU + t * 0.012f + 1.6f * f, r = 1.6f + 10.6f * (float) Math.sqrt(rnd(i, 4)), sway = sin(t * 0.09f + i * 1.9f), lift = smooth((t - 79 - 6 * rnd(i, 6)) / 14);
            float x = cos(a) * r + 0.45f * sway + 0.5f * wind * cos(a + 1.57f), z = sin(a) * r + 0.45f * cos(t * 0.08f + i) + 0.5f * wind * sin(a + 1.57f), y = 7.6f * (1 - f) + 0.12f + 0.25f * sway * f, s = Math.min(1, Math.min(f, 1 - f) * 9) * on;
            if (lift > 0) { float k = lift * lift; x = mix(x, MX, k); z = mix(z, MZ, k); y = mix(y, MY, lift); s *= 1 - smooth((lift - 0.75f) * 4); }
            int pic = i % 4 == 0 ? 0 : 1 + i % 2;
            petal(m, pic, x, y, z, (pic == 0 ? 0.30f : 0.21f) * (0.8f + 0.5f * rnd(i, 5)), a + t * 0.05f, 0.9f * sin(t * 0.07f + i * 2) + 0.5f, t * 0.05f * (i % 2 == 0 ? 1 : -1) + i, alpha(i % 3 == 0 ? WHITE : i % 3 == 1 ? BLUSH : PINK, s));
        }
        for (int i = 0, n = m.some(26, 10); i < n; i++) {                       // motes of moonlight
            float f = frac(t * 0.008f + rnd(i, 11)), a = rnd(i, 12) * TAU - t * 0.006f, r = 11 * (float) Math.sqrt(rnd(i, 13)), tw = 0.5f + 0.5f * sin(t * 0.25f + i * 2.3f);
            m.sprite(SPARK, true, cos(a) * r, 0.4f + 5.5f * f, sin(a) * r, 0.12f + 0.14f * tw, 0, alpha(i % 3 == 0 ? GOLD : i % 3 == 1 ? SILVER : PINK, on * sin(3.1416f * f) * tw * (1 - end)));
        }
        for (int k = 0; k < 6; k++) {                                            // every breaking column turns to light and goes up as a gust of petals, from the end that burns away (th = how far it leans)
            float a0 = TAU * (k + 0.5f) / 6, q = clamp((t - 79 - 0.8f * (k % 3)) / 13), th = 1.55f * q * q, up = 3.8f * clamp((q - 0.1f) / 0.75f), out = R + 0.9f * q * q + up * sin(th), cx = cos(a0) * out, cz = sin(a0) * out, cy = 2.6f * (1 - q * q) + 0.36f * q * q + up * cos(th);
            m.light(cx, cy, cz, 1.5f, PINK, 0.8f * smooth(q * 5) * (1 - smooth(q * 2.5f - 1.5f)));
            for (int i = 0; i < 6; i++) {
                float e = (t - 80 - 0.8f * (k % 3) - i * 1.1f) / 13;
                if (e <= 0 || e >= 1) continue;
                float a = i * 2.4f + 3 * e, r = 0.3f + 1.5f * e; petal(m, i % 3 == 0 ? 0 : 1 + i % 2, cx * (1 - 0.35f * e) + cos(a) * r, cy + 4.5f * e, cz * (1 - 0.35f * e) + sin(a) * r, 0.24f, a + t * 0.1f, t * 0.12f + i, a, alpha(i % 2 == 0 ? BLUSH : PINK, sin(3.1416f * e)));
            }
        }
    }
}
