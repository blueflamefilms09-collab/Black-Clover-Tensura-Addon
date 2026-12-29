package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;
import static com.newuniverse.nusmp.vfx.client.follower.magic.FenrirBMoves.*;

/**
 * Hunt Leap: a pale moon rises before Fenrir and fills, and its sickle closes round the marked foe; he leaps through it, it breaks ({@link FenrirBModels4}, from Blender), and its pieces come down with him on the prey.
 * At most about 780 quads. Render thread only, nothing is allocated while drawing.
 */
final class HuntLeap {
    private HuntLeap() {}

    private static final int WHITE = 0xFFFFFFFF, SNOW = 0xFFE6F6FF, ICE = 0xFF8FDCFF, BLUE = 0xFF3A86E0, DEEP = 0xFF1C3C8C;
    private static final float TAU = 6.2832f, PI = 3.1416f, R = 1.95f, CZ = 6.6f, CRACK = 10.8f, BREAK = 12.6f, LAND = 18, FOE = 14;
    private static final int N = FenrirBModels4.MOON.length;

    /** Where the leaping wolf is, like his body in the game: up and over in ten ticks from tick 8. */
    private static float leapY(float f) { return 0.9f + 4.2f * 4 * f * (1 - f) * (0.75f + 0.25f * f); }

    static void draw(MagicMesh m, float t) {
        if (t <= 0 || t >= 40) return;
        float rise = ease((t - 0.3f) / 9.5f), cy = mix(-R - 0.3f, 4.35f, rise), lit = smooth((t - 1) / 6), whole = t < BREAK ? 1 : 0;
        mark(m, t);
        if (whole > 0) {
            float open = clamp((t - CRACK) / (BREAK - CRACK)), full = smooth((t - 1) / 8);
            m.halo(0, cy, CZ, 0.6f, R * 2.3f, alpha(ICE, 0.42f * lit * (0.4f + 0.6f * full))); m.halo(0, cy, CZ, 0.4f, R * 1.45f, alpha(SNOW, 0.35f * lit * full));
            if (open <= 0) {                                                          // whole: a sickle that fills while it rises
                m.lamp(-0.9f, 0.45f, 1.1f - 1.5f * (1 - full), 0.45f - 1.05f * full, 0xFF2A3A66); m.orb(MOON, false, 0, cy, CZ, R * 1.02f, 0.2f + t * 0.012f, 0xFFF2F6FF, LAMP, 20);
            } else {                                                                  // it cracks, and the light in it shows
                m.sprite(SOFT, true, 0, cy, CZ, R * 1.25f, 0, alpha(WHITE, open)); float gap = 1 + 0.10f * open;
                for (int i = 0; i < N; i++) { float[] a = FenrirBModels4.AT; turn(0.03f * open * sin(i * 3), 0.03f * open * sin(i * 5), 0); put(m, FenrirBModels4.MOON[i], a[i * 3] * R * gap + 0.02f * sin(t * 6 + i), cy + a[i * 3 + 1] * R * gap, CZ + a[i * 3 + 2] * R * gap, R, 0.05f + 0.2f * open, SNOW, 0); }
                for (int i = 0, n = 9; i < n; i++) { float a = i * 2.4f, c = cos(i * 1.7f) * 0.7f, q = (float) Math.sqrt(1 - c * c); m.streak(SOFT, true, cos(a) * q * R, cy + c * R, CZ + sin(a) * q * R, cos(a) * q * 1.6f * open, c * 1.6f * open, sin(a) * q * 1.6f * open, 0.13f, alpha(WHITE, 0.8f * open), alpha(ICE, 0)); }
            }
            m.sign(SOFT, true, 0, 0.05f, CZ, 0, 1, 0, 1.2f + 2.6f * rise, 0, alpha(BLUE, 0.55f * lit));
            float e = t / 13; roll(m, t, 501, 0, CZ, 0.8f, 3.4f, 0.8f, 9, e, SNOW);
            for (int i = 0, n = m.some(12, 6); i < n; i++) { float u = frac(t * 0.07f + rnd(i, 502)), a = i * 2.4f + t * 0.05f, r = R * (1.15f + 0.5f * rnd(i, 503)); m.streak(SPARK, true, cos(a) * r, 0.2f + (cy + R) * u, CZ + sin(a) * r, 0, 0.35f, 0, 0.09f, alpha(ICE, 0), alpha(WHITE, lit * sin(PI * u))); }
        }
        trail(m, t);
        float b = t - BREAK;
        if (b > 0) {
            float cyB = 4.35f, f = b / 7;
            if (f < 1) { m.light(0, cyB, CZ, 3.4f, SNOW, (1 - f) * (1 - f)); m.wave(0, cyB, CZ, 0, 0.25f, 1, R * (0.9f + 1.7f * ease(f)), 0.35f, alpha(ICE, 0.8f * (1 - f))); sparks(m, m.some(22, 10), 510, 0, cyB, CZ, 3.6f, 1.2f, f, SNOW); }
            for (int i = 0; i < N; i++) piece(m, t, i);
        }
        if (t > LAND) landing(m, t);
    }

    // ------------------------------------------------------------------ the pieces of the moon
    private static float comes(int i) { return 17.2f + 0.42f * (i * 7 % N); }
    private static float x, y, z;
    private static void way(int i, float u) {
        float a = TAU * (i * 7 % N) / N + 0.4f, r = 1.25f + 1.15f * rnd(i, 521); float[] p = FenrirBModels4.AT; u = clamp(u); float fall = u * u;
        x = mix(p[i * 3] * R, cos(a) * r, u) + p[i * 3] * 1.6f * sin(PI * u); z = mix(CZ + p[i * 3 + 2] * R, FOE + sin(a) * r, u); y = mix(4.35f + p[i * 3 + 1] * R, 0.34f, fall) + (1.3f + p[i * 3 + 1]) * sin(PI * u);
    }
    private static void piece(MagicMesh m, float t, int i) {
        float to = comes(i), u = (t - BREAK) / (to - BREAK), down = clamp((t - to) / 1.5f), away = clamp((t - 27.5f - 0.5f * (i % 5)) / 7), spin = Math.min(t, to) - BREAK;
        if (away >= 1) return;
        way(i, u); turn(spin * (0.10f + 0.12f * rnd(i, 522)) * (i % 2 == 0 ? 1 : -1), spin * 0.23f * (0.6f + rnd(i, 523)), 0); float hot = u < 1 ? 0.04f + 0.16f * u : 0.22f * (1 - smooth((t - to) / 7)) + 0.6f * away;
        put(m, FenrirBModels4.MOON[i], x, y - 0.12f * down + 1.2f * away * away, z, R * (1 - 0.28f * clamp(u)) * (1 - 0.15f * away), hot, ICE, away);
        if (u < 1.35f) for (int o = 0; o < 2; o++) {                                  // it falls like a star, with a tail of cold light
            for (int q = 0; q <= 5; q++) { float k = q / 5f; way(i, Math.min(1, u) - 0.34f * k * (1.35f - Math.max(1, u)) / 0.35f); m.point(x, y, z, (o == 0 ? 0.62f : 0.20f) * (1 - 0.85f * k) * clamp(u * 5), alpha(o == 0 ? blend(ICE, DEEP, k) : WHITE, (o == 0 ? 0.6f : 0.8f) * (1 - k) * clamp(u * 4) * clamp((1.35f - u) / 0.35f))); }
            m.ribbon(o == 0 ? FLAME : SOFT, true, o == 0 ? 0.8f : 0, o == 0 ? -t * 0.1f + i * 0.3f : 0.5f);
        }
        if (t > to) { way(i, 1); float e = (t - to) / 8; if (e < 1) { sparks(m, 4, 530 + i, x, 0.3f, z, 1.4f, 1.1f, e, SNOW); m.light(x, 0.35f, z, 0.9f, ICE, (1 - e) * (1 - e)); } }
        if (away > 0) for (int k = 0; k < 2; k++) { float e = clamp(away * 1.4f - 0.3f * k); if (e > 0 && e < 1) { way(i, 1); m.sprite(SPARK, true, x + 0.4f * sin(i * 3 + k * 2 + e * 2), 0.5f + 2.4f * e, z + 0.4f * cos(i * 5 + k), 0.17f * (1 - e), 0, alpha(SNOW, sin(PI * e))); } }
    }

    /** The sickle on the ground round the prey: thin at first, it closes to a full moon while the real one rises. */
    private static void mark(MagicMesh m, float t) {
        float on = smooth((t - 0.5f) / 3) * (1 - smooth((t - 16.5f) / 2)), full = smooth((t - 2) / 12), r = 2.5f - 0.5f * full; if (on <= 0) return;
        for (int o = 0; o < 2; o++) {
            for (int q = 0; q <= 28; q++) { float a = TAU * q / 28, thick = (float) Math.pow(0.5f + 0.5f * cos(a), 1.8f - 0.9f * full), w = 0.01f + (0.16f + 0.50f * full) * thick, d = a + 0.6f - t * 0.05f, in = r - w; m.point(cos(d) * in, 0.05f + 0.02f * o, FOE + sin(d) * in, w * (o == 0 ? 1.6f : 1), alpha(o == 0 ? BLUE : SNOW, on * (o == 0 ? 0.55f : 0.15f + 0.45f * thick))); }
            m.blade(o == 0 ? SOFT : RIBBON, true, o == 0 ? 0 : 5, o == 0 ? 0.5f : t * 0.02f, 0, 1, 0);
        }
    }

    /** What he draws behind him: a bow of cold fire from where he stood, over and down. */
    private static void trail(MagicMesh m, float t) {
        float f = clamp((t - 8) / 10), on = 1 - smooth((t - 17) / 6); if (f <= 0 || on <= 0) return;
        for (int o = 0; o < 3; o++) {
            for (int q = 0; q <= 14; q++) { float k = q / 14f, g = f * (1 - k * 0.72f), wave = 0.10f * k * sin(t * 0.7f - k * 9 + o); m.point(wave + (o == 2 ? 0.35f * sin(k * 7 + t * 0.4f) * k : 0), leapY(g) + wave, 11.8f * g - 0.6f, (o == 0 ? 0.95f : o == 1 ? 0.55f : 0.12f) * (1 - 0.8f * k) * clamp(f * 4), alpha(o == 0 ? blend(BLUE, DEEP, k) : o == 1 ? blend(ICE, BLUE, k) : WHITE, on * (o == 0 ? 0.6f : 0.85f) * (1 - k))); }
            m.ribbon(o == 2 ? SOFT : FLAME, o > 0, o == 2 ? 0 : 1.6f, o == 2 ? 0.5f : t * 0.12f + o * 0.4f);
        }
        float e = (t - 8) / 10; roll(m, t, 505, 0, -0.2f, 0.3f, 2.2f, 0.7f, 7, e, SNOW);
    }

    /** He comes down between them: the ground turns white, and what grows there is frost. */
    private static void landing(MagicMesh m, float t) {
        float e = (t - LAND) / 14; if (e >= 1) return; float left = 1 - smooth(e * 1.5f - 0.5f), o1 = ease(e * 2.2f);
        m.light(0, 1.0f, FOE - 1.4f, 2.8f, SNOW, (1 - e) * (1 - e) * (1 - e)); m.wave(0, 0.25f, FOE - 0.8f, 0, 1, 0, 1 + 5.0f * ease(e * 1.3f), 0.22f, alpha(SNOW, 0.8f * clamp(1 - 1.3f * e)));
        for (int o = 0; o < 2; o++) { for (int j = 0; j < 3; j++) for (int i = 0; i <= 16; i++) { float a = TAU * i / 16, r = (j == 0 ? 0.01f : j == 1 ? 2.0f : 3.7f * (0.93f + 0.07f * sin(a * 5 + 2))) * o1; m.node(cos(a) * r, 0.03f + 0.015f * o, FOE + sin(a) * r, o == 0 ? 0.5f : cos(a) * r * 0.25f, o == 0 ? 0.5f : sin(a) * r * 0.25f, alpha(o == 0 ? BLUE : SNOW, left * (j == 2 ? 0 : o == 0 ? 0.6f : 0.9f))); } m.net(o == 0 ? SOFT : RIME, false, 17); }
        roll(m, t, 540, 0, FOE - 1, 0.6f, 4.0f, 1.2f, 9, e, SNOW); splinters(m, 5, 545, 0, 0.6f, FOE - 0.8f, 3.2f, 1.9f, 1.1f, e);
    }
}
