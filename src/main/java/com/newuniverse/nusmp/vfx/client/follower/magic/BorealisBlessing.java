package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Aurora Borealis Blessing: real northern light round her lantern. Three long curtains in slow folds, each of three lights (green hem, violet above it, rose at the top) with rays that wander through them; the lantern and the lilies stay solid. */
final class BorealisBlessing {
    private static final int HEM = 0xFFC8FFE8, GREEN = 0xFF38F09A, TEAL = 0xFF24B8C0, VIOLET = 0xFF8A5CFF, ROSE = 0xFFFF6ABC, PALE = 0xFFFFF0C8;
    /** The four lights of a curtain, dark enough that they add up to colour and not to white. */
    private static final int[] LIGHT = {0xFF24B46C, 0xFF125C78, 0xFF4E2CA8, 0xFF8C2C66};
    private static final float TAU = 6.2832f;
    /** Where the allies of the preview stand (x, z), when the game names none. */
    private static final float[] ALLY = {-5.2f, 3.4f, 5.6f, 1.2f, 1.2f, -5.5f};

    private BorealisBlessing() {}

    static void draw(MagicMesh m, float t) {
        float rise = ease(t / 12), on = smooth((t - 8) / 12) * (1 - smooth((t - 40) / 11)), y0 = 1.9f + 3.3f * rise;
        if (t >= 52) return;
        for (int b = 0; b < 3 && on > 0; b++) for (int k = 0; k < 4; k++) curtain(m, t, b, k, on);
        float lamp = rise * (1 - smooth((t - 38) / 12));
        m.light(0, y0, 0, 2.2f * lamp, PALE, 0.75f * lamp);
        if (on <= 0) return;
        threads(m, t, y0);
        for (int i = 0; i < 9; i++) {                                         // light runs from the lamp into the curtains
            float a = TAU * i / 9 + 0.012f * t, r = 6.4f + (i % 3) * 0.9f, c = cos(a), s = sin(a), f = 0.5f + 0.5f * sin(t * 0.13f + i * 2.1f);
            for (int q = 0; q <= 4; q++) { float g = q / 4f; m.point(c * r * g, y0 + 1.5f * g * g, s * r * g, 0.08f + 0.55f * g, alpha(blend(PALE, GREEN, g), on * f * 0.26f * (1 - 0.8f * g))); }
            m.ribbon(SOFT, true, 0, 0.5f);
        }
        m.ring(0, 0.1f, alpha(GREEN, 0.32f * on)); m.ring(0, 6, alpha(TEAL, 0.2f * on)); m.ring(0, 10, alpha(VIOLET, 0));      // its glow on the ground
        m.turned(SOFT, true, 0, 0.05f, 0, 0, 1, 0, 24, 0, 0, 0.5f, 0.5f, 0, EVEN);
        for (int i = 0, n = m.some(46, 18); i < n; i++) {                       // motes of it sink on everyone below
            float f = frac(t * (0.012f + 0.01f * rnd(i, 1)) + rnd(i, 2)), a = rnd(i, 3) * TAU + 0.5f * f, r = 1.5f + 8 * rnd(i, 4), s = sin(3.1416f * f) * on;
            m.sprite(SPARK, true, cos(a) * r, 5.6f * (1 - f) + 0.2f, sin(a) * r, 0.14f + 0.16f * rnd(i, 5), 0, alpha(i % 4 == 0 ? ROSE : i % 3 == 0 ? VIOLET : HEM, s));
        }
    }

    /** From the lamp a soft thread of the northern light winds down to every ally, light running along it, and ends in the lily at its feet. */
    private static void threads(MagicMesh m, float t, float y0) {
        float z = ease((t - 13) / 8) * (1 - smooth((t - 40) / 10));
        if (z <= 0.02f) return;
        for (int i = 0, n = m.places < 0 ? ALLY.length / 2 : m.places; i < n; i++) {
            float x = m.places < 0 ? ALLY[i * 2] : m.place[i * 3], y = m.places < 0 ? 0 : m.place[i * 3 + 1], w = m.places < 0 ? ALLY[i * 2 + 1] : m.place[i * 3 + 2], l = Math.max(0.5f, (float) Math.sqrt(x * x + w * w)), sx = -w / l, sz = x / l;
            for (int k = 0; k < 4; k++) {
                float turn = k == 0 ? 0 : TAU * k / 3;                              // a wide veil and three fine threads that wind round it
                for (int q = 0, c = m.some(16, 9); q <= c; q++) {
                    float u = q / (float) c * z, s = 0.5f * sin(u * 5 + t * 0.15f + i) * 2 * u * (1 - u), h = 1.7f * u * (1 - u), r = k == 0 ? 0 : 0.2f * sin(3.1416f * u), a = turn + u * 11 - t * 0.22f;
                    s += r * cos(a); h += r * sin(a);
                    m.point(x * u + sx * s, mix(y0 - 1.1f, y + 0.15f, u) + h, w * u + sz * s, k == 0 ? 0.3f : 0.055f, alpha(k == 0 ? blend(GREEN, VIOLET, u) : k == 1 ? HEM : k == 2 ? blend(TEAL, VIOLET, u) : ROSE, (k == 0 ? 0.55f : 1) * smooth(Math.min(u * 8, 1)) * (1 - smooth((t - 40) / 10))));
                }
                m.ribbon(k == 0 ? STREAK : RIBBON, true, k == 0 ? 1.2f : 1, -t * 0.09f);
            }
        }
    }

    /** One light of one curtain. It stands upright and follows a smooth line of folds; its rays slide along it at their own pace. */
    private static void curtain(MagicMesh m, float t, int b, int k, float on) {
        int n = m.some(34, 16);
        float grow = smooth((t - 8) / 13), base = 5.0f + 0.7f * b, high = k == 0 ? 2.8f : k == 1 ? 4 : k == 2 ? 5.6f : 5;
        for (int q = 0; q <= n; q++) {
            float f = q / (float) n, u = (f - 0.5f) * grow + 0.5f, a = TAU * b / 3 + 1.08f + 1.95f * u + t * (b == 1 ? -0.006f : 0.007f), fold = sin(u * 11 + b * 2 + t * 0.09f) * 0.75f + sin(u * 23 - t * 0.13f + b) * 0.3f, r = 6.6f + 0.9f * b + fold * (0.5f + 0.5f * grow) + (k == 3 ? 0.4f : 0);
            float hang = base + 0.45f * sin(u * 7 + b - t * 0.12f) + (k == 1 ? 0.3f : k == 2 ? 1.1f : k == 3 ? 1.6f : 0), h = high * (0.8f + 0.2f * sin(u * 9 + 2 * b + t * 0.1f)) * (0.35f + 0.65f * grow), ends = smooth(Math.min(f, 1 - f) * 5);
            m.point(cos(a) * r, hang + h * 0.5f, sin(a) * r, h * 0.5f, alpha(LIGHT[k], on * ends * (k == 0 ? 0.8f : k == 1 ? 0.62f : 0.76f)));
        }
        m.blade(AURORA, true, 1.6f + 0.35f * k, b * 0.37f + k * 0.29f + t * (0.0035f + 0.0025f * k) * (k % 2 == 0 ? 1 : -1), 0, 1, 0);
    }
}
