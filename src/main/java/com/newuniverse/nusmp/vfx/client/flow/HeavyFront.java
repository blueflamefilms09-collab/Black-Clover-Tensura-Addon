package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Storm done with Gravity: clouds are drawn in from all sides into a whirl round a black weight; rain bends towards it, bolts strike, stones leave the ground. Then the weight falls, pulls the storm down after it and presses everything flat. */
final class HeavyFront {
    private static final int WHITE = 0xFFF2F8FF, SKYB = 0xFF8CC8FF, BLUE = 0xFF3C78E8, VIOLET = 0xFF9A5CFF, DEEP = 0xFF3A1C8C, CLOUDY = 0xFF46506E, DARK = 0xFF1A1E34, PALE = 0xFF8E9CC0, BLACK = 0xFF05030C;
    private static final float R = 4.5f, TOP = 6.2f;

    /** How far the weight has come down: 1 = it lies on the ground. */
    private static float drop(float t) { float k = clamp((t - 27.5f) / 4.5f); return k * k * k; }

    static void draw(MagicMesh m, float t) {
        float end = smooth((t - 46) / 12);
        if (t < 0 || end >= 1) return;
        m.sign(SOFT, false, 0, 0.03f, 0, 0, 1, 0, R * 1.45f, 0, alpha(0xFF0A0A1E, 0.8f * smooth(t / 7) * (1 - end)));
        m.sigil(SIGIL_STORM, 0, 0.06f, 0, 0, 1, 0, R * 1.05f, -t * 0.012f, 0.03f, clamp(t / 10), smooth((t - 32) / 9), BLUE, alpha(VIOLET, 0.9f));
        clouds(m, t);
        core(m, t);
        rain(m, t);
        bolts(m, t);
        stones(m, t);
        press(m, t, end);
    }

    /** The whirl: puffs that run in on spiral arms, dark below, their upper edges lit. When the weight falls the middle is torn down after it. */
    private static void clouds(MagicMesh m, float t) {
        float came = smooth(t / 9), gone = smooth((t - 33) / 13), d = drop(t);
        if (gone >= 1) return;
        for (int pass = 0; pass < 2; pass++) for (int i = 0, n = m.some(pass == 0 ? 84 : 48, 24); i < n; i++) {
            int arm = i % 3; float s = frac((i + 0.6f * rnd(i, 1)) / n + t * 0.012f), in = 1 - s, r = (0.9f + 4.9f * in) * (1 + 1.5f * (1 - came)) * (1 + 0.6f * gone), a = TAU * arm / 3 + 2.6f * in + t * 0.075f + (rnd(i, 2) - 0.5f) * 1.5f, near = clamp(1.5f - r / 3f), pull = d * near * (1 - gone);
            float y = TOP + 0.55f * (rnd(i, 3) - 0.5f) + 0.10f * r - pull * (TOP - 1.2f) * (0.4f + 0.6f * rnd(i, 4)) + (pass == 1 ? 0.35f : 0), size = (0.95f + 0.85f * rnd(i, 5)) * (0.65f + 0.35f * in) * (1 - 0.35f * pull), on = came * (1 - gone) * smooth(s * 7) * smooth((1 - s) * 5);
            r *= 1 - 0.45f * pull; float x = cos(a) * r, z = sin(a) * r;
            if (pass == 0) m.sprite(CLOUD, false, x, y, z, size * 1.35f, rnd(i, 6) * 6 + t * 0.012f, alpha(blend(i % 2 == 0 ? CLOUDY : DARK, VIOLET, 0.22f * near), on * 0.97f));
            else m.sprite(CLOUD, false, x, y, z, size * 0.85f, rnd(i, 6) * 6 - t * 0.012f, alpha(blend(PALE, VIOLET, 0.35f * near), on * 0.62f));
        }
        for (int o = 0; o < 3; o++) {                                             // bands of wind that show which way it turns
            for (int q = 0; q <= 30; q++) { float f = q / 30f, a = TAU * o / 3 + 3.4f * (1 - f) + t * 0.11f, r = (5.8f - 4.7f * f) * (1 + (1 - came)) * (1 + 0.6f * gone); m.point(cos(a) * r, TOP - 0.45f + 0.1f * r - d * clamp(1.5f - r / 3f) * 3.5f * (1 - gone), sin(a) * r, 0.30f * sin(PI * (0.05f + 0.9f * f)), alpha(blend(SKYB, VIOLET, f), 0.5f * came * (1 - gone) * sin(PI * (0.05f + 0.9f * f)))); }
            m.ribbon(FLAME, true, 3, -t * 0.05f);
        }
    }

    /** The weight: a ball that swallows light, a thin bright ring round it, a disc of torn light that runs in. */
    private static void core(MagicMesh m, float t) {
        float grow = ease((t - 2) / 9) * (1 - smooth((t - 36) / 5)), y = mix(TOP - 1.5f, 1.05f, drop(t)), r = (0.62f + 0.3f * smooth((t - 8) / 20)) * grow * (1 + 0.05f * sin(t * 0.7f));
        if (r < 0.03f) return;
        m.halo(0, y, 0, 1.0f, 3.6f * r, alpha(VIOLET, 0.7f)); m.halo(0, y, 0, 0.9f, 2.0f * r, alpha(SKYB, 0.6f));
        m.orb(MOON, false, 0, y, 0, r, 0, BLACK, EVEN, 20);
        float ex = m.eye(0), ey = m.eye(1) - y, ez = m.eye(2);
        for (int o = 0; o < 2; o++) { m.ring(r * 0.35f, r * 0.96f, alpha(WHITE, 1)); m.ring(r * 0.3f, r * 1.14f, alpha(o == 0 ? SKYB : VIOLET, 0.9f)); m.ring(0, r * 1.5f, alpha(VIOLET, 0.03f)); m.turned(FLAME, true, 0, y, 0, ex, ey, ez, 18, 3, 0.4f, t * 0.05f, t * 0.03f * (o == 0 ? 1 : -1), 0.3f, EVEN); }
        for (int o = 0; o < 2; o++) { m.ring(0, r * 1.15f, alpha(WHITE, 0.95f)); m.ring(0.02f, r * 1.7f, alpha(o == 0 ? SKYB : VIOLET, 0.85f)); m.ring(0.05f, r * (o == 0 ? 2.9f : 2.3f), alpha(DEEP, 0.05f)); m.turned(FLAME, true, 0, y, 0, 0.22f, 1, 0.12f, 24, 3, 0.7f, t * 0.06f, -t * (0.03f + 0.02f * o), 0.7f, EVEN); }
        for (int i = 0, n = m.some(20, 8); i < n; i++) { float k = frac(t * 0.06f + rnd(i, 11)), a = i * 2.4f + k * 3, q = r + 3.2f * (1 - k), h = (rnd(i, 12) - 0.5f) * 2.4f * (1 - k); m.streak(SPARK, true, cos(a) * q, y + h, sin(a) * q, -cos(a + 0.7f) * 0.6f, -h * 0.25f, -sin(a + 0.7f) * 0.6f, 0.1f, alpha(VIOLET, k * grow), alpha(WHITE, smooth(k * 3) * grow)); }
    }

    /** Rain that is pulled sideways towards the middle as it falls, and rings where it hits. */
    private static void rain(MagicMesh m, float t) {
        float on = span(t, 4, 9, 31, 34);
        for (int i = 0, n = m.some(120, 40); i < n && on > 0; i++) {
            float u = t * 0.16f + rnd(i, 21), k = frac(u); int life = (int) Math.floor(u); float a = i * 2.4f + life * 1.3f, r = R * 1.08f * (float) Math.sqrt(rnd(i + 200 * (life % 7), 22)), bend = 0.24f * r, y = (TOP - 0.7f) * (1 - k * 1.15f), q = r + bend * (1 - k * 1.15f), l = 0.85f;
            if (y > 0.25f) m.streak(RIBBON, true, cos(a) * q, y + l, sin(a) * q, -cos(a) * 0.045f * r, -l, -sin(a) * 0.045f * r, 0.035f, alpha(BLUE, 0.15f * on), alpha(blend(SKYB, WHITE, 0.5f), 0.95f * on));
            else if (i % 2 == 0) { float e = clamp((k - 0.83f) / 0.17f); m.ring(0, 0.05f + 0.2f * e, alpha(WHITE, 0)); m.ring(0.02f, 0.09f + 0.26f * e, alpha(SKYB, on * (1 - e))); m.turned(RIBBON, true, cos(a) * r, 0.06f, sin(a) * r, 0, 1, 0, 6, 0, 0, 0.5f, 0.5f, 0, EVEN); m.streak(LICK, true, cos(a) * r, 0.05f, sin(a) * r, 0, 0.28f * sin(PI * e), 0, 0.05f, alpha(SKYB, on * (1 - e)), alpha(WHITE, 0)); }
        }
    }

    private static final float[] AT = {8, 13, 17, 20, 24, 28}, BX = {2.4f, -2.9f, 0.6f, -1.9f, 3.3f, -0.4f}, BZ = {1.3f, 0.4f, -3.2f, 2.7f, -1.4f, 3.3f};

    /** The strikes, and small ones that jump about inside the cloud. */
    private static void bolts(MagicMesh m, float t) {
        for (int i = 0; i < AT.length; i++) {
            float h = t - AT[i], big = i == 0 || i == 3 ? 1.35f : 1;
            if (h < 0 || h > 9) continue;
            float on = clamp(1 - h / 5) * (((int) (h * 1.6f)) % 3 == 1 ? 0.55f : 1), e = h / 9, left = 1 - e;
            bolt(m, BX[i] * 0.45f, TOP - 0.7f, BZ[i] * 0.45f, BX[i], 0.05f, BZ[i], 1.5f, 0.075f * big, 100 + i * 17 + (int) (h * 0.7f) * 31, on, BLUE, WHITE);
            m.sign(CRACK, true, BX[i], 0.08f, BZ[i], 0, 1, 0, 1.5f * big * ease(h / 2), i, alpha(SKYB, left)); m.wave(BX[i], 0.12f, BZ[i], 0, 1, 0, 2.0f * big, e, SKYB); m.light(BX[i], 0.5f, BZ[i], 2.4f * big * left * left, SKYB, left); m.light(BX[i] * 0.45f, TOP - 0.5f, BZ[i] * 0.45f, 2.8f * on, SKYB, 0.6f * on);
            for (int k = 0, n = m.some(9, 5); k < n; k++) { float a = k * 2.4f + i, r = 1.5f * ease(e) * (0.5f + rnd(k, 31)); m.streak(SPARK, true, BX[i] + cos(a) * r, 0.1f + 3.2f * e * (1 - e) * (0.5f + rnd(k, 32)), BZ[i] + sin(a) * r, cos(a) * 0.3f, 0.35f * (1 - 2 * e), sin(a) * 0.3f, 0.09f, alpha(BLUE, left), alpha(WHITE, left)); }
        }
        float on = span(t, 5, 8, 30, 33);
        for (int i = 0; i < 2 && on > 0; i++) { int beat = (int) (t * 0.45f + i * 0.5f), s = 300 + beat * 13 + i * 71; if (rnd(beat, 40 + i) < 0.35f) continue; float a = rnd(s, 1) * 6.3f, b = a + 0.9f + rnd(s, 2), r = 2 + 2.4f * rnd(s, 3); bolt(m, cos(a) * r, TOP - 0.2f, sin(a) * r, cos(b) * r * 0.6f, TOP - 0.6f, sin(b) * r * 0.6f, 0.9f, 0.04f, s, on * 0.8f, VIOLET, WHITE); }
    }

    /** Stones that lose their weight, circle under the storm, and are thrown down with it. */
    private static void stones(MagicMesh m, float t) {
        for (int i = 0; i < 11; i++) {
            float from = 8 + 0.7f * i, k = smooth((t - from) / 13), fall = clamp((t - 29 - 0.15f * i) / 3), end = smooth((t - 43) / 8); if (t < from || end >= 1) continue;
            float a = i * 2.4f + 0.05f * Math.min(t, 30) * (1.2f - 0.5f * rnd(i, 1)), r = 1.5f + 2.7f * rnd(i, 2), y = mix(-0.2f, 1.1f + 2.3f * rnd(i, 3), k), size = 0.15f + 0.15f * rnd(i, 4); y = mix(y + 0.12f * sin(t * 0.2f + i), size * 0.55f, fall * fall);
            stone(m, cos(a) * r, y - 0.5f * end, sin(a) * r, size, i + 0.05f * Math.min(t, 32), 0.4f * i + 0.04f * Math.min(t, 32), 0xFF4A4A58, 0xFFA8A8B4);
            if (fall < 1) { m.halo(cos(a) * r, y, sin(a) * r, 0.2f, size * 3, alpha(VIOLET, 0.55f * k)); m.streak(FLAME, true, cos(a) * r, y - size, sin(a) * r, 0, -0.8f * k, 0, size * 0.8f, alpha(VIOLET, 0.6f * k), alpha(DEEP, 0)); }
        }
    }

    /** What presses: rings that run inward while the weight hangs; when it lands a wall of force that goes out, a dome, deep cracks and bolts along the ground. */
    private static void press(MagicMesh m, float t, float end) {
        float hang = span(t, 7, 11, 27, 31);
        for (int i = 0; i < 3 && hang > 0; i++) { float k = frac(t * 0.055f + i / 3f), r = R * 1.1f * (1 - k) + 0.3f; m.ring(0, r, alpha(VIOLET, 0)); m.ring(0.04f, r + 0.12f, alpha(VIOLET, hang * smooth(k * 4))); m.ring(0.02f, r + 0.7f, alpha(DEEP, 0)); m.turned(FLAME, true, 0, 0.1f, 0, 0, 1, 0, 24, 4, 0.5f, t * 0.05f, 0, 0, EVEN); }
        for (int q = 0; q <= 6 && hang > 0; q++) { float f = q / 6f; m.ring((TOP - 2) * (1 - f), 0.4f + 1.1f * f * f, alpha(VIOLET, hang * 0.3f * (0.4f + 0.6f * (1 - f)))); }
        if (hang > 0) m.turned(STREAK, true, 0, 0.05f, 0, 0, 1, 0, 14, 2, 0.5f, t * 0.05f, t * 0.01f, 0.1f, CORE);
        float h = t - 32;
        if (h < 0) return;
        float e = h / 14, left = clamp(1 - e), on = 1 - end;
        m.sign(CRACK, true, 0, 0.08f, 0, 0, 1, 0, R * 1.25f * ease(h / 3), 0.6f, alpha(blend(SKYB, VIOLET, clamp(h / 14)), on)); m.sign(CRACK, true, 0, 0.09f, 0, 0, 1, 0, R * 0.9f * ease(h / 3), 2.1f, alpha(WHITE, on * (0.3f + 0.7f * left)));
        m.sign(SOFT, true, 0, 0.07f, 0, 0, 1, 0, R * 1.2f, 0, alpha(VIOLET, 0.55f * on * (0.4f + 0.6f * left)));
        if (e >= 1) return;
        m.wave(0, 0.15f, 0, 0, 1, 0, R * 1.75f, e, SKYB); m.wave(0, 0.5f, 0, 0, 1, 0, R * 1.35f, clamp((h - 1.5f) / 12), VIOLET);
        float o = ease(e);
        for (int q = 0; q <= 5; q++) { float g = PI * 0.5f * q / 5f, r = R * 1.25f * o; m.ring(sin(g) * r * 0.62f, Math.max(0.01f, cos(g) * r), alpha(blend(SKYB, VIOLET, q / 5f), left * left * 0.95f)); }
        m.turned(FLAME, true, 0, 0, 0, 0, 1, 0, 24, 4, 1.2f, -t * 0.04f, t * 0.01f, 0.2f, RIM);
        for (int q = 0; q <= 5; q++) { float f = q / 5f; m.ring(TOP * f, (0.9f + 0.9f * (1 - f) * (1 - f)) * (1 - 0.6f * e), alpha(blend(WHITE, BLUE, f), left * left * (1 - 0.8f * f))); }     // the downburst it leaves behind
        m.turned(FLAME, true, 0, 0.05f, 0, 0, 1, 0, 14, 3, 1.6f, t * 0.12f, t * 0.03f, 0.5f, CORE);
        m.light(0, 1, 0, 6 * left * left, SKYB, left);
        for (int i = 0; i < 5 && h < 7; i++) { float a = TAU * i / 5 + 0.4f, r = R * 1.15f * ease(h / 4); bolt(m, 0, 0.3f, 0, cos(a) * r, 0.15f, sin(a) * r, 1.0f, 0.05f, 500 + i * 19 + (int) (h * 0.6f) * 7, clamp(1 - h / 7), i % 2 == 0 ? BLUE : VIOLET, WHITE); }
        for (int i = 0, n = m.some(26, 12); i < n; i++) { float a = i * 2.4f, r = R * (0.3f + 1.1f * ease(e) * (0.6f + 0.6f * rnd(i, 51))), k = 0.5f + 0.8f * rnd(i, 52); m.sprite(SMOKE, false, cos(a) * r, 0.35f + 0.9f * e * k, sin(a) * r, 0.7f + 0.9f * e, a + e, alpha(blend(CLOUDY, DARK, rnd(i, 53)), 0.7f * smooth(e * 8) * left)); }
    }
}
