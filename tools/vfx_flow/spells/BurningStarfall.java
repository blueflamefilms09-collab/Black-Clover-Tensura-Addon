package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Star done with Flame: the night opens over the field, five burning stars fall on the points of a great star and fire runs from one to the next; when the figure is closed the sixth, the biggest, falls into its middle and the whole sign goes up in flames. */
final class BurningStarfall {
    private static final int WHITE = 0xFFFFF8E0, GOLD = 0xFFFFAE2A, FIRE = 0xFFFF620F, RED = 0xFFC4200A, NIGHT = 0xFF140A2C, BLUE = 0xFF6E86FF;
    private static final float R = 4.3f, SKY = 7.5f, FALL = 7;
    private static float px(int i) { return i == 5 ? 0 : R * 0.86f * sin(TAU * i * 2 / 5 + 0.35f); }
    private static float pz(int i) { return i == 5 ? 0 : -R * 0.86f * cos(TAU * i * 2 / 5 + 0.35f); }
    private static float land(int i) { return i == 5 ? 32 : 8 + 5 * i; }

    static void draw(MagicMesh m, float t) {
        float end = smooth((t - 48) / 10);
        if (t < 0 || end >= 1) return;
        m.sign(SOFT, false, 0, 0.03f, 0, 0, 1, 0, R * 1.35f, 0, alpha(NIGHT, 0.6f * smooth(t / 6) * (1 - end)));
        m.sigil(SIGIL_STAR, 0, 0.06f, 0, 0, 1, 0, R * 1.05f, t * 0.006f, 0.03f, clamp(t / 11), smooth((t - 46) / 12), t > 32 ? blend(FIRE, GOLD, clamp((40 - t) / 8)) : FIRE, alpha(GOLD, 0.7f));
        sky(m, t);
        lines(m, t, end);
        for (int i = 0; i < 6; i++) { falling(m, t, i); struck(m, t, i, end); }
        blaze(m, t);
    }

    /** The night sky that opens above: a disc of stars in a burning rim, and the figure of the star written in it. */
    private static void sky(MagicMesh m, float t) {
        float open = ease(t / 9) * (0.72f + 0.28f * smooth((t - 9) / 20)) * (1 - smooth((t - 32) / 7)), r = 3.5f * open;
        if (r < 0.05f) return;
        m.sign(SOFT, false, 0, SKY + 0.05f, 0, 0, -1, 0, r * 1.5f, 0, alpha(NIGHT, 1)); m.sign(SOFT, false, 0, SKY + 0.03f, 0, 0, -1, 0, r * 1.15f, 0, alpha(NIGHT, 1));
        m.sign(GALAXY, true, 0, SKY, 0, 0, -1, 0, r * 1.02f, -t * 0.035f, alpha(BLUE, 0.95f)); m.sign(GALAXY, true, 0, SKY - 0.12f, 0, 0, -1, 0, r * 0.62f, -t * 0.06f, alpha(GOLD, 0.8f));
        for (int o = 0; o < 2; o++) {
            m.ring(-0.05f, r * 0.9f, alpha(GOLD, 0)); m.ring(0, r * 0.99f, alpha(o == 0 ? GOLD : WHITE, 0.95f)); m.ring(0.12f, r * (o == 0 ? 1.12f : 1.05f), alpha(FIRE, 0.8f)); m.ring(0.35f, r * (o == 0 ? 1.36f : 1.16f), alpha(RED, 0.05f));
            m.turned(FLAME, true, 0, SKY, 0, 0, -1, 0, 26, 5, 0.55f, t * 0.045f, t * (o == 0 ? 0.012f : -0.02f), 0.12f, EVEN);
        }
        for (int i = 0, n = m.some(22, 10); i < n; i++) { float a = i * 2.4f + t * 0.02f, q = r * (float) Math.sqrt(rnd(i, 3)) * 0.9f; m.sprite(SPARK, true, cos(a) * q, SKY - 0.2f - 0.5f * rnd(i, 4), sin(a) * q, (0.16f + 0.24f * rnd(i, 5)) * (0.6f + 0.4f * sin(t * 0.5f + i)), 0, i % 3 == 0 ? GOLD : WHITE); }
        for (int i = 0, n = m.some(9, 5); i < n; i++) {                          // fire that drips off the rim
            float k = frac(t * 0.05f + rnd(i, 8)), a = i * 0.7f, q = r * 1.04f; m.streak(FLAME, true, cos(a) * q, SKY - 0.1f - 2.2f * k * k, sin(a) * q, 0, -0.9f * (1 - k), 0, 0.2f * (1 - k), alpha(GOLD, 1 - k), alpha(RED, 0.5f * (1 - k)));
        }
        float cry = span(t, 22, 31, 31, 34);                                      // the sixth gathers in the middle
        if (cry > 0) { m.light(0, SKY - 0.4f, 0, 2.6f * cry, GOLD, cry); m.sprite(SPARK, true, 0, SKY - 0.5f, 0, 3 * cry, t * 0.05f, WHITE); }
    }

    private static float run(float u) { return (float) Math.pow(clamp(u / FALL), 1.35); }
    private static float sx(int i, float f) { return mix(i == 5 ? 0 : px(i) * 0.45f + pz(i) * 0.2f, px(i), f); }
    private static float sz(int i, float f) { return mix(i == 5 ? 0 : pz(i) * 0.45f - px(i) * 0.2f, pz(i), f); }

    /** A star on its way: the golden body, a torn coat of fire round it and a long tail. */
    private static void falling(MagicMesh m, float t, int i) {
        float u = t - land(i) + FALL, big = i == 5 ? 1.9f : 1, r = 0.72f * big;
        if (u <= 0 || u > FALL + 6) return;
        float f = run(u), x = sx(i, f), z = sz(i, f), y = mix(SKY - 0.4f, 0.55f * big, f), dx = sx(i, 1) - sx(i, 0), dy = 0.55f * big - SKY + 0.4f, dz = sz(i, 1) - sz(i, 0), l = len(dx, dy, dz), on = 1 - clamp((u - FALL) / 6);
        dx /= l; dy /= l; dz /= l;
        for (int o = 0; o < 4; o++) {
            for (int q = 0; q <= 11; q++) {
                float k = q / 11f, g = run(u - (o == 1 ? 4.4f : 3.6f) * (1 - k)), a = k * 9 - t * 0.6f + o * 2.1f, off = o == 0 ? 0 : 0.34f * big * (1 - k) * sin(PI * k);
                m.point(sx(i, g) + off * cos(a), mix(SKY - 0.4f, 0.55f * big, g), sz(i, g) + off * sin(a), (o == 0 ? 1.0f : 0.5f) * big * (0.05f + 0.95f * k) * (0.5f + 0.5f * on), alpha(blend(o == 0 ? RED : FIRE, o == 3 ? WHITE : GOLD, k * k), on * k * (o == 0 ? 0.55f : 0.72f) * (k > 0.93f ? 0.4f : 1)));
            }
            m.ribbon(FLAME, true, 1.4f + 0.3f * o, -t * (0.09f + 0.03f * o));
        }
        if (u > FALL) return;
        m.halo(x, y, z, 0.8f, 2.5f * big, alpha(FIRE, 0.6f));
        for (int k = 0; k < 2; k++) {
            float w = k == 0 ? 1.35f : 1.08f;
            m.ring(r * 1.35f, 0.04f, alpha(GOLD, 0.6f)); m.ring(r * 0.95f, r * 0.9f * w, alpha(FIRE, 0.42f)); m.ring(0, r * 1.25f * w, alpha(FIRE, 0.45f)); m.ring(-r * 1.9f, r * 0.95f * w, alpha(FIRE, 0.62f)); m.ring(-r * (k == 0 ? 4.8f : 3.4f), r * 0.3f, alpha(RED, 0.05f));
            m.turned(FLAME, true, x, y, z, dx, dy, dz, 12, 2, 1.3f, t * (0.13f + 0.04f * k), t * 0.03f * (k == 0 ? 1 : -1), 0.4f, CORE);
        }
        star(m, x, y, z, m.eye(0) - x + 3 * sin(t * 0.4f + i), m.eye(1) - y, m.eye(2) - z + 3 * cos(t * 0.4f + i), r, t * 0.35f + i, 0xFFE07A18, 0xFFFFD75A, WHITE);
        m.sprite(SPARK, true, x, y, z, 1.9f * big, 0.2f, alpha(GOLD, 0.6f));
        for (int k = 0, n = m.some(10, 5); k < n; k++) { float e = frac(t * 0.15f + rnd(k, 30 + i)), g = run(u - 4 * e), a = k * 2.4f + i, s = (0.3f + 0.9f * e) * big; m.streak(SPARK, true, sx(i, g) + cos(a) * s, mix(SKY, 0.5f, g), sz(i, g) + sin(a) * s, -dx * 0.7f, -dy * 0.7f, -dz * 0.7f, 0.1f, alpha(k % 3 == 0 ? WHITE : GOLD, 1 - e), alpha(RED, 0.5f * (1 - e))); }
    }

    /** Where one has struck: it stands in the ground and burns; a wave, a cup of fire, sparks, cracks. */
    private static void struck(MagicMesh m, float t, int i, float end) {
        float h = t - land(i), x = px(i), z = pz(i), big = i == 5 ? 1.9f : 1, on = 1 - end;
        if (h < 0) return;
        float e = h / 11, left = clamp(1 - e), up = ease(h / 3), sink = smooth((t - 40) / 9), hot = i == 5 ? 1 : 1 + 0.5f * span(t, 31, 34, 40, 48);
        m.sign(SOFT, true, x, 0.05f, z, 0, 1, 0, 1.9f * big * up, 0, alpha(FIRE, 0.42f * on * (0.5f + 0.5f * left))); m.sign(CRACK, true, x, 0.07f, z, 0, 1, 0, 1.8f * big * up, i * 1.3f, alpha(blend(GOLD, RED, clamp(h / 16)), on * (0.6f + 0.4f * left)));
        if (i == 5) { float up2 = 2.0f * smooth((h - 1) / 7), gone = smooth((t - 45) / 7), y = 1.0f + up2; if (gone < 1) { star(m, 0, y, 0, m.eye(0) + 4 * sin(h * 0.22f), 1.5f, m.eye(2) + 4 * cos(h * 0.22f), 1.35f * (1 - gone), h * 0.05f, 0xFFD8761A, 0xFFFFC84A, WHITE); m.sprite(SPARK, true, 0, y, 0, 3.2f * (1 - gone) * (0.9f + 0.1f * sin(t)), 0, alpha(GOLD, 0.75f)); } }
        else if (sink < 1) star(m, x, (0.5f - 1.3f * sink) * big, z, 0.5f + 0.4f * sin(i * 2f), 0.35f, 1, 0.7f * big, 0.25f + i, 0xFFC85C12, 0xFFFFC84A, WHITE);
        if (i < 5) m.sprite(SPARK, true, x, 0.55f * big, z, (0.9f + 0.15f * sin(t * 0.6f + i)) * big * on * (1 - sink), 0, alpha(GOLD, 0.9f));
        if (e < 1) {
            m.wave(x, 0.12f, z, 0, 1, 0, 2.6f * big, e, i == 5 ? WHITE : GOLD); m.light(x, 0.8f, z, 2.2f * big * left * left, FIRE, 0.6f * left); m.sprite(SPARK, true, x, 0.8f, z, 3.6f * big * left * left * left, 0, alpha(WHITE, left));
            for (int q = 0; q <= 4; q++) { float f = q / 4f; m.ring(f * 2.8f * big * ease(e * 2.2f), (0.4f + 1.0f * f * f + 0.5f * e) * big, alpha(blend(WHITE, RED, f * 1.3f), left * (1 - 0.95f * f))); }
            m.turned(FLAME, true, x, 0.05f, z, 0, 1, 0, 12, 2, 1.1f, -t * 0.09f, t * 0.02f, 0.4f, EVEN);
            for (int k = 0, n = m.some(12, 6); k < n; k++) { float a = k * 2.4f + i, c = 0.5f + 0.5f * rnd(k, 51), r = 2.6f * c * ease(e) * big, y = 0.2f + (4 + 4 * rnd(k, 52)) * e * (1 - e); m.streak(SPARK, true, x + cos(a) * r, y, z + sin(a) * r, cos(a) * 0.35f, 0.7f * (1 - 2 * e), sin(a) * 0.35f, 0.12f, alpha(RED, left), alpha(WHITE, left)); }
        }
        for (int k = 0, n = m.some(i == 5 ? 8 : 5, 3); k < n; k++) { float a = k * 2.4f + i * 1.7f, r = (0.3f + 0.45f * (float) Math.sqrt(k / 5f)) * big; tongue(m, x + cos(a) * r, z + sin(a) * r, (1.35f - 0.16f * k) * big * up * on * hot, 0.34f * big, t, k + i * 5, k % 2 == 0 ? GOLD : FIRE, RED); }
    }

    /** Fire runs along the ground from each star that has landed to the next one that will. */
    private static void lines(MagicMesh m, float t, float end) {
        for (int i = 0; i < 5; i++) {
            float k = smooth((t - land(i) - 0.5f) / (i == 4 ? 3.2f : 4.4f)), on = 1 - end; int j = (i + 1) % 5;
            if (k <= 0 || on <= 0) continue;
            float hot = 1 + 0.45f * span(t, 31.5f, 34, 42, 52);
            for (int o = 0; o < 3; o++) {
                for (int q = 0; q <= 8; q++) { float f = k * q / 8f, w = 0.07f * sin(f * 19 + t * 0.5f + i); m.point(mix(px(i), px(j), f) + w, o == 2 ? 0.1f + 0.5f * hot * (0.5f + 0.5f * sin(f * 23 - t * 0.8f)) * sin(PI * clamp(f / Math.max(0.05f, k))) : 0.09f, mix(pz(i), pz(j), f) - w, (o == 0 ? 0.75f : o == 1 ? 0.13f : 0.42f) * hot, alpha(o == 0 ? RED : o == 1 ? GOLD : FIRE, on * (o == 0 ? 0.38f : o == 1 ? 0.8f : 0.6f))); }
                m.ribbon(o == 0 ? SOFT : o == 1 ? RIBBON : FLAME, true, o == 0 ? 0 : 4, o == 0 ? 0.5f : -t * 0.07f);
            }
            for (int q = 0, n = m.some(5, 3); q < n; q++) { float f = (q + 0.5f) / n; if (f < k) tongue(m, mix(px(i), px(j), f), mix(pz(i), pz(j), f), (0.6f + 0.4f * rnd(q, i)) * on * hot * hot * ease((k - f) * 6), 0.26f, t, q + 40 + i * 7, GOLD, RED); }
        }
    }

    /** The end: the closed figure goes up in one pillar with a star of light in it. */
    private static void blaze(MagicMesh m, float t) {
        float h = t - 32, on = span(t, 32, 34, 40, 52);
        if (on <= 0) return;
        for (int o = 0; o < 3; o++) {
            float w = o == 0 ? 2.1f : o == 1 ? 1.5f : 0.8f, high = (o == 0 ? 5.2f : o == 1 ? 6.6f : 8f) * ease(h / 6);
            for (int q = 0; q <= 6; q++) { float f = q / 6f; m.ring(high * f, w * (1.5f - 1.1f * f + 0.18f * sin(f * 8 - t * 0.6f)) * (0.6f + 0.4f * on), alpha(o == 2 ? blend(WHITE, GOLD, f) : blend(GOLD, RED, f * 1.2f), on * (1 - f * f) * (o == 0 ? 0.6f : 0.5f))); }
            m.turned(FLAME, true, 0, 0.05f, 0, 0, 1, 0, 14, 2 + (o == 0 ? 1 : 0), 1.8f, -t * (0.07f + 0.03f * o), t * 0.02f * (o - 1), 0.5f, CORE);
        }
        m.light(0, 1.8f, 0, 4f * on, FIRE, 0.28f * on);
        m.wave(0, 0.2f, 0, 0, 1, 0, 7.5f, clamp(h / 13), FIRE); m.wave(0, 1.1f, 0, 0, 1, 0, 5.4f, clamp((h - 2) / 11), GOLD);
        for (int i = 0, n = m.some(40, 16); i < n; i++) { float k = frac(rnd(i, 71) + h * (0.03f + 0.03f * rnd(i, 72))), a = i * 2.4f + k * 2.4f, r = 0.5f + 3.6f * rnd(i, 73) * (1 - 0.5f * k); m.sprite(SPARK, true, cos(a) * r, 0.3f + 6.5f * k, sin(a) * r, 0.12f + 0.2f * rnd(i, 74), a, alpha(i % 4 == 0 ? WHITE : i % 2 == 0 ? GOLD : FIRE, on * sin(PI * k))); }
    }
}
