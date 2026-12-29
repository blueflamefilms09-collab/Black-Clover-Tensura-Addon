package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Hollow Sun Pull: a black sun that bends the light round it. A firm black ball, a ring of caught light round its outline, one leaning disc of streaming matter, her halo behind it as an arc of light, and long threads of everything near it going in; then it closes and one star breaks out. */
final class HollowSun {
    private static final int WHITE = 0xFFFDF6FF, LILAC = 0xFFC9B2FF, VIOLET = 0xFF8A52F0, INDIGO = 0xFF4030B0, GOLD = 0xFFFFC65A, PALE = 0xFFFFEDC4, VOID = 0xFF040208;
    private static final float CX = 0, CY = 6.2f, CZ = 15, R = 12, TAU = 6.2832f, NX = -0.16f, NY = 0.943f, NZ = 0.293f;

    private HollowSun() {}

    static void draw(MagicMesh m, float t) {
        if (t >= 96) return;
        float grow = smooth(t / 26), shrink = (float) Math.pow(clamp((t - 62) / 10), 2), burst = ease((t - 72) / 18), gone = smooth((t - 74) / 14);
        halo(m, t, shrink, burst, gone);
        pull(m, t, burst);
        if (burst <= 0) hole(m, t, 2.8f * grow * (1 - 0.95f * shrink), smooth((t - 5) / 19) * (1 - 0.88f * shrink), grow);
        else star(m, t, burst, gone);
    }

    private static void hole(MagicMesh m, float t, float r, float open, float on) {
        if (r < 0.03f) return;
        float fx = m.eye(0) - CX, fy = m.eye(1) - CY, fz = m.eye(2) - CZ;
        m.halo(CX, CY, CZ, r, r * 3.4f, alpha(VIOLET, 0.42f * on));
        m.orb(MOON, false, CX, CY, CZ, r, 0, alpha(VOID, 1), EVEN, 30);
        m.ring(0, r * 0.985f, alpha(WHITE, on)); m.ring(0, r * 1.05f, alpha(LILAC, 0.85f * on)); m.ring(0, r * 1.16f, alpha(VIOLET, 0.12f * on));
        m.turned(STREAK, true, CX, CY, CZ, fx, fy, fz, 30, 3, 0.4f, t * 0.02f, t * 0.03f, 0.05f, EVEN);                     // the caught light
        m.ring(0, r * 1.02f, alpha(PALE, 0.75f * on)); m.ring(0, r * 1.22f, alpha(LILAC, 0.6f * on)); m.ring(0, r * 1.62f, alpha(VIOLET, 0.06f * on));
        m.turned(FLAME, true, CX, CY, CZ, fx, fy, fz, 26, 4, 0.7f, t * 0.03f, t * 0.012f, 0.4f, EVEN);                       // the far side of the disc, bent up round the ball
        float w = 6.1f * open;
        for (int k = 0; k < 3; k++) {                                         // the disc: three sheets, faster and whiter inside
            float in = Math.max(r * 1.12f, 0.1f), out = Math.max(in + 0.1f, w * (k == 0 ? 1.08f : k == 1 ? 0.86f : 0.62f)), h = (k - 1) * 0.07f;
            for (int q = 0; q <= 4; q++) { float f = q / 4f; m.ring(h, mix(in, out, f), alpha(blend(k == 2 ? WHITE : k == 1 ? PALE : LILAC, k == 0 ? INDIGO : VIOLET, f * 1.25f), on * (q == 4 ? 0.04f : (k == 0 ? 0.85f : 0.72f) * (1 - 0.35f * f)))); }
            m.turned(k == 2 ? STREAK : FLAME, true, CX, CY, CZ, NX, NY, NZ, 32, k == 2 ? 2 : 3 + k, k == 2 ? 0.6f : 0.9f, t * 0.012f, -t * (0.014f + 0.009f * k), 0.65f, EVEN);
        }
        for (int i = 0, n = m.some(34, 14); i < n; i++) {                       // grains that race round in it
            float q = rnd(i, 1), a = i * 2.4f - t * (0.16f - 0.1f * q), d = mix(r * 1.2f, w, q), b = a + 0.16f;
            m.streak(SPARK, true, X(a) * d + CX, Y(a) * d + CY, Z(a) * d + CZ, (X(b) - X(a)) * d, (Y(b) - Y(a)) * d, (Z(b) - Z(a)) * d, 0.08f + 0.05f * rnd(i, 2), alpha(WHITE, 0.9f * open), alpha(VIOLET, 0.5f * open));
        }
    }

    /** Round the disc's plane, one block out. */
    private static float X(float a) { return 0.8776f * cos(a) - 0.452f * sin(a); }
    private static float Y(float a) { return -0.3335f * sin(a); }
    private static float Z(float a) { return 0.4794f * cos(a) + 0.8274f * sin(a); }

    /** Her halo: a wide open arc behind it that turns the other way, in one unbroken line. */
    private static void halo(MagicMesh m, float t, float shrink, float burst, float gone) {
        float hr = 6.9f * smooth(t / 18) * (1 - 0.22f * shrink) + 1.6f * burst, pen = clamp(t / 16) * 1.15f, ca = cos(-1.35f), sa = sin(-1.35f), c = cos(-0.12f), d = sin(-0.12f);
        if (hr < 0.1f || gone >= 1) return;
        for (int o = 0; o < 3; o++) {
            for (int q = 0; q <= 44; q++) {
                float f = q / 44f, a = TAU * 11 / 14 * f - t * 0.025f, u = cos(a) * hr * (o == 2 ? 1.06f : 1), v = sin(a) * hr * (o == 2 ? 1.06f : 1), thin = clamp(Math.min(f, 1 - f) * 7);
                m.point(CX + ca * u - sa * d * v, CY + c * v, CZ + sa * u + ca * d * v, (o == 0 ? 0.4f : o == 1 ? 0.09f : 0.04f) * (0.3f + 0.7f * thin), alpha(o == 0 ? GOLD : o == 1 ? PALE : GOLD, (1 - gone) * clamp((pen - f) * 6) * (o == 0 ? 0.3f : o == 1 ? 0.7f : 0.5f) * (0.2f + 0.8f * thin) * smooth((CY + c * v) / 1.8f)));
            }
            m.ribbon(o == 0 ? SOFT : RIBBON, true, o == 0 ? 0 : 6, o == 0 ? 0.5f : t * 0.03f);
        }
    }

    /** Twelve threads and many grains from the edge of the field, over the ground, up and in. */
    private static void pull(MagicMesh m, float t, float burst) {
        float draw = smooth((t - 13) / 20), stop = smooth((t - 58) / 13);
        if (draw <= 0 || stop >= 1) return;
        for (int k = 0; k < 2; k++) {                                           // the ground haze slides inward
            m.ring(0, 2.5f, alpha(VIOLET, 0)); m.ring(0, 6, alpha(VIOLET, 0.34f * draw * (1 - stop))); m.ring(0, R, alpha(INDIGO, 0));
            m.turned(FLAME, true, CX, 0.05f + 0.02f * k, CZ, 0, 1, 0, 26, 5 + 2 * k, 1.4f, t * (0.02f + 0.01f * k), t * 0.004f, 0.5f, EVEN);
        }
        m.ring(0, R - 1.1f, alpha(VIOLET, 0)); m.ring(0, R - 0.12f, alpha(LILAC, 0.6f * draw * (1 - stop))); m.ring(0, R + 0.1f, alpha(VIOLET, 0.2f * draw * (1 - stop)));
        m.turned(FLAME, true, CX, 0.06f, CZ, 0, 1, 0, 40, 10, 0.5f, t * 0.03f, t * 0.01f, 0.3f, EVEN);                         // how far it reaches
        for (int j = 0; j < 12; j++) {
            float len = 0.55f + 0.3f * rnd(j, 11), run = frac(t * 0.028f + rnd(j, 12)) * (1 + len), a0 = TAU * j / 12 + 0.02f * t;
            for (int q = 0; q <= 12; q++) {
                float f = q / 12f, v = clamp(run - len * (1 - f)), a = a0 + 2.1f * v, r = R * 0.98f * (1 - v) + 1.6f * v, tall = 0.35f + (CY - 0.4f) * (float) Math.pow(v, 1.7);
                m.point(CX + cos(a) * r, tall + 0.4f * sin(v * 9 + j) * v * (1 - v), CZ + sin(a) * r, 0.03f + 0.2f * sin(3.1416f * f) * (1 - 0.6f * v), alpha(j % 4 == 0 ? GOLD : j % 2 == 0 ? LILAC : VIOLET, draw * (1 - stop) * sin(3.1416f * f) * clamp(v * 8) * clamp((1 - v) * 8) * 0.95f));
            }
            m.ribbon(j % 3 == 0 ? FLAME : RIBBON, true, 1.4f, -t * 0.06f);
        }
        for (int i = 0, n = m.some(44, 16); i < n; i++) {
            float v = frac(t * (0.02f + 0.015f * rnd(i, 21)) + rnd(i, 22)), a = i * 2.4f + 2.1f * v + 0.02f * t, r = R * (1 - v) + 1.2f, y = 0.2f + (CY - 0.2f) * v * v, s = sin(3.1416f * v) * draw * (1 - stop);
            m.streak(SPARK, true, CX + cos(a) * r, y, CZ + sin(a) * r, -cos(a) * (0.3f + v), 0.25f + 0.7f * v, -sin(a) * (0.3f + v), 0.09f, alpha(VIOLET, 0.5f * s), alpha(i % 4 == 0 ? GOLD : WHITE, s));
        }
    }

    /** It has closed, and the one true star in it breaks out: a cross of light, three waves in three planes, streaming rays. */
    private static void star(MagicMesh m, float t, float burst, float gone) {
        float e = (t - 72) / 22, left = clamp(1 - e), f = left * left;
        m.halo(CX, CY, CZ, 0, 3 + 4.5f * burst, alpha(VIOLET, 0.6f * f)); m.light(CX, CY, CZ, 4.6f * f + 0.3f, LILAC, f);
        m.sprite(SPARK, true, CX, CY, CZ, 7.5f * f + 0.6f, 0, alpha(WHITE, left)); m.sprite(SPARK, true, CX, CY, CZ, 4.2f * f, 0.785f, alpha(PALE, left));
        for (int k = 0; k < 3; k++) { float w = clamp((t - 72 - 2.2f * k) / 16); if (w > 0 && w < 1) m.wave(CX, k == 2 ? 0.12f : CY, CZ, k == 1 ? 0.7f : k == 0 ? NX : 0, k == 1 ? 0.5f : 1, k == 0 ? NZ : 0, k == 2 ? R : 9 - 2 * k, w, k == 0 ? LILAC : k == 1 ? GOLD : VIOLET); }
        for (int i = 0, n = m.some(40, 16); i < n; i++) {
            float y = 1 - 2 * (i + 0.5f) / n, a = i * 2.4f, w = (float) Math.sqrt(1 - y * y), d = (2 + 6 * rnd(i, 31)) * burst, x = cos(a) * w, z = sin(a) * w, fall = 2.5f * e * e;
            m.streak(SPARK, true, CX + x * d, Math.max(0.1f, CY + y * d - fall), CZ + z * d, x * 1.5f * left, y * 1.5f * left, z * 1.5f * left, 0.16f * left + 0.03f, alpha(VIOLET, left), alpha(i % 3 == 0 ? GOLD : WHITE, left));
        }
    }
}
