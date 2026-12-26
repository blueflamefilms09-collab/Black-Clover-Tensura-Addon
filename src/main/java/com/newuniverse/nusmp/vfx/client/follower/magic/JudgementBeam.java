package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Judgement Beam: his sword as a blade of pure sunlight, as long as the lane. It grows upright out of the solid guard, falls with a sheet of fire behind it, lies burning along the lane and burns away from the point back into sparks that rise. */
final class JudgementBeam {
    private static final int WHITE = 0xFFFFFBEA, PALE = 0xFFFFEDB0, SUN = 0xFFFFC840, ORANGE = 0xFFFF8420, RED = 0xFFE04818;
    private static final float LEN = 24, HALF = 3.5f, TAU = 6.2832f;
    /** Half the width of the blade along its length: nearly parallel, then the point. */
    private static final float[] AT = {0, 0.03f, 0.2f, 0.41f, 0.62f, 0.8f, 0.92f, 1}, WIDE = {0.35f, 1, 1, 0.96f, 0.9f, 0.74f, 0.38f, 0.01f};

    private JudgementBeam() {}

    private static float fall(float t) { return (float) Math.pow(smooth((t - 13) / 7), 1.5); }

    static void draw(MagicMesh m, float t) {
        if (t >= 56) return;
        float up = ease(t / 11), d = fall(t), el = 1.5708f * (1 - d), dy = sin(el), dz = cos(el), by = 1.9f * (1 - d) + 0.45f, bz = 0.9f + 0.7f * d, len = 8.5f * up + (LEN - 10.1f) * d, w = (0.8f + (HALF - 0.8f) * d) * up, th = (0.4f + 0.75f * d) * up;
        if (t < 16) gather(m, t, by, bz, len);
        if (t > 13.5f && t < 26) sweep(m, t);
        if (t > 18) ground(m, t);
        blade(m, t, by, bz, dy, dz, len, w, th);
        if (t > 28) sparks(m, t);
        float hilt = 1 - smooth((t - 40) / 12);
        if (t < 52) guard(m, t, by, bz, dy, dz, up, d, hilt);
        m.light(0, by, bz, (1.6f + 1.2f * d) * hilt * up, SUN, 0.75f * hilt);
    }

    /** How much of the blade is left at f along it: it burns away from the point back to the guard. */
    private static float left(float f, float t) { return 1 - smooth((t - 29 - 9 * (1 - f)) / 8); }

    private static void blade(MagicMesh m, float t, float by, float bz, float dy, float dz, float len, float w, float th) {
        float hot = 1 + 0.35f * span(t, 18.5f, 20, 21, 27);
        for (int k = 0; k < 7; k++) {                                          // lying sheets give its width, standing ones its height; all see-through and streaming to the point
            boolean flat = k < 4;
            float part = k == 0 ? 1.28f : k == 1 ? 1 : k == 2 ? 0.72f : k == 3 ? 0.3f : k == 4 ? 1.5f : k == 5 ? 0.95f : 0.45f;
            for (int i = 0; i < AT.length; i++) {
                float f = AT[i], s = len * f, h = (flat ? w : th) * WIDE[i] * part + (k == 0 ? 0.12f : 0), v = left(f, t) * (i == 0 ? 0.5f : 1);
                m.point(0, by + dy * s, bz + dz * s, h, alpha(k == 0 || k == 4 ? blend(ORANGE, RED, f * 0.6f) : k == 1 || k == 5 ? SUN : k == 2 ? PALE : WHITE, v * Math.min(1, hot * (k == 0 || k == 4 ? 0.58f : k == 1 ? 0.5f : k == 5 ? 0.6f : k == 2 ? 0.3f : 0.55f))));
            }
            int tex = k == 0 || k == 1 || k == 4 ? FLAME : k == 3 || k == 6 ? SOFT : STREAK;
            m.blade(tex, true, tex == SOFT ? 0 : 2.6f, tex == SOFT ? 0.5f : -t * (0.05f + 0.02f * k), flat ? 1 : 0, flat ? 0 : dz, flat ? 0 : -dy);
        }
        for (int i = 0; i < AT.length; i++) m.ring(len * AT[i], th * 0.42f * WIDE[i] + 0.005f, alpha(WHITE, left(AT[i], t)));
        m.turned(STREAK, true, 0, by, bz, 0, dy, dz, 8, 1, 2, -t * 0.2f, t * 0.03f, 0.3f, CORE);      // the white heart
        for (int s = -1; s <= 1; s += 2) for (int o = 0; o < 2; o++) {               // its two edges run together in the point, so it reads as a sword
            for (int i = 0; i < AT.length; i++) m.point(s * w * WIDE[i], by + dy * len * AT[i], bz + dz * len * AT[i], o == 0 ? 0.2f : 0.05f, alpha(o == 0 ? SUN : WHITE, left(AT[i], t) * (o == 0 ? 0.8f : 1)));
            m.ribbon(RIBBON, true, 5, -t * 0.12f);
        }
        float x = (t - 19) / 9;                                                 // the blow runs to the point as a crest of light
        if (x > 0 && x < 1) { float s = len * x; m.light(0, by + dy * s + 0.3f, bz + dz * s, 3.2f * (1 - 0.5f * x), SUN, 1 - x * x); m.sprite(SPARK, true, 0, by + dy * s + 0.4f, bz + dz * s, 3.4f * (1 - 0.6f * x), 0, alpha(WHITE, 1 - x * x)); }
        if (dy > 0.9f) m.sprite(SPARK, true, 0, by + dy * len, bz + dz * len, 1.3f, 0, alpha(PALE, clamp(t / 6)));
    }

    /** The hilt: the sigil of the dawn stands across the blade, and two horns of sunfire sweep from it towards the point. */
    private static void guard(MagicMesh m, float t, float by, float bz, float dy, float dz, float up, float d, float hilt) {
        float g = (1 + 0.75f * d) * up, a = hilt * up, uy = dz, uz = -dy;                              // u: up from the flat of the blade
        m.sigil(SIGIL_DAWN, 0, by, bz, 0, dy, dz, 1.75f * g, t * 0.05f, 0.35f, clamp(t / 9), clamp((t - 40) / 12), alpha(SUN, a), alpha(PALE, a));
        for (int s = -1; s <= 1; s += 2) for (int k = 0; k < 4; k++) {
            float beat = 1 + 0.08f * sin(t * 0.7f + s + k * 1.7f), wide = k == 0 ? 0.62f : k == 1 ? 0.4f : k == 2 ? 0.2f : 0.09f;
            for (int q = 0, n = m.some(10, 6); q <= n; q++) {
                float f = q / (float) n, x = s * g * (0.25f + 2.9f * sin(1.5f * f)), along = g * (-0.75f * sin(3.1416f * f * 0.8f) + 2.1f * f * f), lift = g * 0.12f * sin(f * 9 - t * 0.5f + k) * f;
                m.point(x, by + dy * along + uy * lift, bz + dz * along + uz * lift, g * wide * beat * (1 - f * f * 0.93f) * (0.45f + 0.55f * smooth(f * 5)), alpha(k == 0 ? ORANGE : k == 1 ? SUN : k == 2 ? PALE : WHITE, a * (k == 0 ? 0.6f : 0.8f)));
            }
            m.ribbon(k < 2 ? FLAME : k == 2 ? STREAK : SOFT, true, k == 3 ? 0 : 1.3f, k == 3 ? 0.5f : -t * (0.05f + 0.02f * k));
        }
    }

    private static void gather(MagicMesh m, float t, float by, float bz, float len) {
        float on = span(t, 0, 4, 11, 15);
        for (int i = 0; i < 12; i++) {
            float e = frac(t * 0.075f + rnd(i, 1)), a0 = i * 2.4f;
            for (int q = 0; q <= 6; q++) { float g = clamp(e - 0.035f * q), a = a0 + 2.8f * g, r = 3.4f * (1 - g) * (1 - g); m.point(cos(a) * r, by + len * (0.1f + 0.8f * rnd(i, 2)) * g, bz + sin(a) * r, 0.1f * (1 - q / 7f), alpha(i % 3 == 0 ? ORANGE : SUN, on * sin(3.1416f * e) * (1 - q / 7f))); }
            m.ribbon(RIBBON, true, 0.8f, -t * 0.06f);
        }
    }

    /** The sheet of fire the falling blade leaves in the air. */
    private static void sweep(MagicMesh m, float t) {
        float on = 1 - smooth((t - 20) / 5);
        for (int k = 0; k < 3; k++) {
            float at = k == 0 ? 0.86f : k == 1 ? 0.6f : 0.36f;
            for (int q = 0; q <= 10; q++) {
                float s = Math.max(13, Math.min(t, 20) - 0.42f * (10 - q)), d = fall(s), el = 1.5708f * (1 - d), len = 8.5f + (LEN - 10.1f) * d, f = q / 10f;
                m.point(0, 1.9f * (1 - d) + 0.45f + sin(el) * len * at, 0.9f + 0.7f * d + cos(el) * len * at, len * 0.13f * (0.4f + 0.6f * f), alpha(k == 0 ? ORANGE : k == 1 ? SUN : PALE, on * f * (k == 0 ? 0.95f : 0.8f)));
            }
            m.ribbon(FLAME, true, 1.4f, t * 0.05f);
        }
    }

    private static void ground(MagicMesh m, float t) {
        float on = ease((t - 18) / 3), out = 1 - smooth((t - 40) / 15);
        for (int k = 0; k < 2; k++) {                                          // the lane glows
            for (int q = 0; q <= 6; q++) { float f = q / 6f; m.point(0, 0.05f + 0.02f * k, mix(1.2f, LEN + 0.6f, f), (k == 0 ? HALF * 1.7f : HALF * 0.95f) * (f > 0.7f ? 1.15f - (f - 0.7f) * 2.2f : 1), alpha(k == 0 ? ORANGE : blend(SUN, RED, smooth((t - 32) / 14)), on * out * (k == 0 ? 0.5f : 0.6f) * (q == 0 || q == 6 ? 0 : 1))); }
            m.blade(k == 0 ? SOFT : FLAME, true, k == 0 ? 0 : 4, k == 0 ? 0.5f : t * 0.008f, 1, 0, 0);
        }
        for (int i = 0, n = m.some(26, 12); i < n; i++) for (int s = -1; s <= 1; s += 2) {      // fire jumps up along both edges, one tongue after the other
            float f = (i + rnd(i, 11)) / n, e = (t - 19 - 5 * f) / (15 + 8 * rnd(i, 12));
            if (e <= 0 || e >= 1) continue;
            float h = (0.9f + 1.7f * rnd(i, 13 + s)) * sin(3.1416f * (float) Math.sqrt(e)), x = s * (HALF * (f > 0.75f ? 1 - (f - 0.75f) * 3.4f : 1) + 0.25f * rnd(i, 14)), z = 2 + f * 21;
            m.streak(LICK, true, x, h * 1.02f, z, s * 0.25f * h * sin(t * 0.25f + i), -h * 1.02f, 0, 0.05f + 0.24f * h, alpha(blend(PALE, SUN, f), clamp(e * 6) * (1 - 0.5f * e)), alpha(ORANGE, 0.34f * clamp(e * 6) * (1 - e * e)));
        }
        for (int k = 0; k < 3; k++) { float w = clamp((t - 20 - 1.5f * k) / 13); if (w > 0 && w < 1) m.wave(0, 0.1f, 4 + 8 * k, 0, 1, 0, 5.6f, w, k == 1 ? SUN : ORANGE); }
    }

    /** What the blade was made of goes up again. */
    private static void sparks(MagicMesh m, float t) {
        for (int i = 0, n = m.some(90, 32); i < n; i++) {
            float f = rnd(i, 21), e = (t - 29 - 9 * (1 - f) - 3 * rnd(i, 22)) / (11 + 6 * rnd(i, 23));
            if (e <= 0 || e >= 1) continue;
            float x = (rnd(i, 24) - 0.5f) * 2 * HALF * (f > 0.75f ? 1 - (f - 0.75f) * 3 : 1) + 0.5f * sin(t * 0.13f + i), y = 0.5f + (2.2f + 3.6f * rnd(i, 25)) * ease(e) * 0.8f, z = 1.6f + f * 21.5f, a = 1 - e;
            m.streak(SPARK, true, x, y, z, 0.12f * sin(i), 0.7f * a + 0.1f, 0, 0.12f * a + 0.03f, alpha(ORANGE, a), alpha(i % 3 == 0 ? WHITE : SUN, a));
        }
    }
}
