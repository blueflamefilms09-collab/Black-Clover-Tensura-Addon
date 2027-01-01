package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Galaxy Rain: a real spiral galaxy, painted and hung in four sheets over each other so it has depth, opens over the field, splits along one clean seam of light, and its stars fall out of the seam. Her dead stars that circle it stay solid. */
final class GalaxyRain {
    private static final int WHITE = 0xFFFDF6FF, LILAC = 0xFFC4AEFF, VIOLET = 0xFF8A52F0, INDIGO = 0xFF3A2C9C, NIGHT = 0xFF0E0A2A, GOLD = 0xFFFFC65A, PALE = 0xFFFFEDC4;
    private static final float CX = 0, CY = 11, CZ = 15, R = 12, WIDE = 9.4f, TAU = 6.2832f, C8 = 0.6967f, S8 = 0.7174f;

    private GalaxyRain() {}

    static void draw(MagicMesh m, float t) {
        if (t >= 92) return;
        float grow = smooth(t / 17), crack = ease((t - 20) / 6), end = smooth((t - 62) / 24), keep = 1 - clamp((t - 74) / 16), cut = 0.035f * Math.min(t, 21) + 0.006f * Math.max(0, t - 21) - 0.14f;
        disc(m, t, grow, crack, end, keep, cut);
        stars(m, t, grow, crack, end, keep, spin(t));
        rain(m, t, cut);
        edge(m, t);
    }

    private static float spin(float t) { return 0.032f * t - 0.14f; }
    /** A place over the leaning plane of the galaxy: {@code x, z} in it, {@code h} above it. */
    private static float py(float z, float h) { return CY - S8 * z + C8 * h; }
    private static float pz(float z, float h) { return CZ + C8 * z + S8 * h; }

    private static void disc(MagicMesh m, float t, float grow, float crack, float end, float keep, float cut) {
        float lx = cos(cut), lz = sin(cut);                                  // the seam runs along l and stands still; the galaxy goes on turning under it
        m.sign(SOFT, false, CX, CY, CZ, 0, C8, S8, WIDE * 1.15f * grow, 0, alpha(NIGHT, 0.75f * keep));      // night behind it, so it can be read by day too
        for (int k = 0; k < 4; k++) {
            float r = WIDE * grow * (1 + 0.18f * end) * (k == 0 ? 1.04f : k == 1 ? 1 : k == 2 ? 0.84f : 0.6f), h = (k - 1) * 0.42f * (1 + end);
            int c = alpha(k == 0 ? INDIGO : k == 1 ? VIOLET : k == 2 ? LILAC : WHITE, keep * (k == 0 ? 0.95f : k == 1 ? 0.62f : k == 2 ? 0.34f : 0.3f));
            float gx = cos(spin(t) * (1 + 0.12f * k)), gz = sin(spin(t) * (1 + 0.12f * k));
            for (int s = -1; s <= 1; s += 2) m.point(CX - gz * s * r, py(gx * s * r, h), pz(gx * s * r, h), r, c);
            m.blade(GALAXY, true, 1, 0, gx, -S8 * gz, C8 * gz);
        }
        float heart = grow * keep;
        m.light(CX, CY, CZ, (3.4f - 0.8f * end) * heart, LILAC, 0.85f * heart);
        if (crack > 0) {                                                    // the seam: one smooth line of light, thin at both ends
            float len = WIDE * 0.86f * crack * (1 - 0.4f * end);
            for (int k = 0; k < 2; k++) {
                for (int q = 0; q <= 10; q++) { float f = q / 5f - 1, x = lx * f * len, z = lz * f * len, h = 0.55f + 0.12f * sin(f * 5 + t * 0.2f); m.point(CX + x, py(z, h), pz(z, h), (k == 0 ? 1.3f : 0.16f) * (1 - f * f) + 0.01f, alpha(k == 0 ? GOLD : WHITE, keep * (1 - 0.6f * end) * (k == 0 ? 0.42f : 0.9f))); }
                m.ribbon(k == 0 ? SOFT : RIBBON, true, k == 0 ? 0 : 3, k == 0 ? 0.5f : t * 0.05f);
            }
        }
    }

    /** Single stars in and over it: they give it its thickness when it is seen from the edge. */
    private static void stars(MagicMesh m, float t, float grow, float crack, float end, float keep, float cut) {
        for (int i = 0, n = m.some(70, 26); i < n; i++) {
            float q = (float) Math.pow(rnd(i, 1), 0.8), a = cut + 2.6f * q + (i % 2) * 3.1416f + (rnd(i, 2) - 0.5f) * 1.5f, r = WIDE * 0.95f * q * grow, h = (rnd(i, 3) - 0.35f) * 2.2f * (1 - 0.7f * q) - 3 * end * rnd(i, 4), x = cos(a) * r, z = sin(a) * r, tw = 0.6f + 0.4f * sin(t * (0.2f + 0.3f * rnd(i, 5)) + i);
            m.sprite(SPARK, true, CX + x, py(z, h), pz(z, h), (0.18f + 0.34f * rnd(i, 6) * rnd(i, 7)) * tw * grow, 0, alpha(i % 5 == 0 ? GOLD : i % 3 == 0 ? LILAC : WHITE, keep * tw));
        }
        for (int i = 0; i < 6; i++) {                                         // slow clouds in its arms
            float a = cut + (i % 2) * 3.1416f + 0.9f + 0.5f * (i / 2), r = WIDE * (0.3f + 0.17f * (i / 2)) * grow, x = cos(a) * r, z = sin(a) * r;
            m.sprite(SOFT, true, CX + x, py(z, 0.4f), pz(z, 0.4f), 2.2f * grow, 0, alpha(i % 3 == 0 ? 0xFFFF7AC8 : VIOLET, 0.2f * keep));
        }
    }

    private static void rain(MagicMesh m, float t, float cut) {
        for (int k = 0; k < 9; k++) {
            float u = t - 23 - 4.6f * k;
            if (u <= 0 || u >= 28) continue;
            float d = R * (float) Math.sqrt((k + 0.6f) / 9) * 0.9f, a = k * 2.4f + 0.6f, x1 = CX + cos(a) * d, z1 = CZ + sin(a) * d, off = (k % 5 - 2) * 1.5f, sx = CX + cos(cut) * off, sy = py(sin(cut) * off, 0), sz = pz(sin(cut) * off, 0);
            int c = k % 3 == 0 ? LILAC : GOLD;
            if (u < 21) {                                                      // the star and the tail it draws; the tail runs into the ground after it
                float a1 = 1 - clamp((u - 17) / 4);
                for (int o = 0; o < 2; o++) {
                    for (int q = 0; q <= 8; q++) {
                        float f = (float) Math.pow(clamp((u - 0.75f * (8 - q)) / 17), 1.5);
                        m.point(mix(sx, x1, f), mix(sy, 0.3f, f), mix(sz, z1, f), (o == 0 ? 0.36f : 0.12f) * q / 8f + 0.01f, alpha(o == 0 ? blend(VIOLET, c, q / 8f) : WHITE, a1 * q / 8f * (o == 0 ? 0.85f : 1)));
                    }
                    m.ribbon(o == 0 ? FLAME : RIBBON, true, o == 0 ? 1.2f : 0.8f, -t * 0.09f);
                }
                if (u < 17) {
                    float f = (float) Math.pow(u / 17, 1.5), x = mix(sx, x1, f), y = mix(sy, 0.3f, f), z = mix(sz, z1, f), on = clamp(u / 3);
                    m.sprite(SPARK, true, x, y, z, 1.5f * on, 0, alpha(PALE, 1)); m.sprite(SPARK, true, x, y, z, 0.8f * on, 0.785f, alpha(c, 1)); m.light(x, y, z, 1.2f * on, c, 0.8f);
                }
            }
            float b = (u - 17) / 11;
            if (b <= 0) continue;                                              // where it lands: a flash, one wave, sparks thrown up
            float left = 1 - b;
            m.sprite(SPARK, true, x1, 0.6f, z1, 3f * left * left * left, 0, alpha(PALE, left)); m.sprite(SOFT, true, x1, 0.4f, z1, 2.2f, 0, alpha(c, 0.55f * left)); m.sign(SOFT, true, x1, 0.05f, z1, 0, 1, 0, 2.6f, 0, alpha(VIOLET, 0.6f * left));
            m.wave(x1, 0.08f, z1, 0, 1, 0, 2.7f, b, k % 2 == 0 ? VIOLET : LILAC);
            for (int q = 0; q < 8; q++) { float w = q * 0.785f + k, r = 2.1f * ease(b) * (0.6f + 0.5f * rnd(q, k)), y = 0.15f + (4 + 3 * rnd(q, k + 9)) * b * left; m.streak(SPARK, true, x1 + cos(w) * r, y, z1 + sin(w) * r, cos(w) * 0.2f, 0.5f * (1 - 2 * b), sin(w) * 0.2f, 0.13f, alpha(VIOLET, left), alpha(q % 2 == 0 ? GOLD : WHITE, left)); }
        }
    }

    /** The edge of the field: a thin ring of light with stars set in it, written round once. */
    private static void edge(MagicMesh m, float t) {
        float on = 1 - smooth((t - 80) / 9), pen = clamp(t / 13) * 1.1f;
        for (int o = 0; o < 2; o++) {
            for (int q = 0; q <= 52; q++) { float f = q / 52f, a = TAU * f - 0.6f; m.point(CX + cos(a) * R, 0.08f + 0.04f * o, CZ + sin(a) * R, o == 0 ? 0.3f : 0.05f, alpha(o == 0 ? VIOLET : GOLD, on * clamp((pen - f) * 8) * (o == 0 ? 0.4f : 0.6f))); }
            m.ribbon(o == 0 ? SOFT : RIBBON, true, o == 0 ? 0 : 9, o == 0 ? 0.5f : t * 0.02f);
        }
        for (int i = 0; i < 12; i++) { float f = i / 12f, a = TAU * f - 0.6f; m.sprite(SPARK, true, CX + cos(a) * R, 0.25f, CZ + sin(a) * R, 0.5f + 0.12f * sin(t * 0.3f + i * 2), 0, alpha(i % 3 == 0 ? PALE : LILAC, on * clamp((pen - f) * 5))); }
    }
}
