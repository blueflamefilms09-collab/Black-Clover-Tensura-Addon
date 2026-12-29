package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.LightSpells.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Light Magic as anyone may learn it: here light behaves like water. It splashes, frays, runs over the ground between the grass and climbs over things. No swords and no hanging shards. */
final class LightPlain extends MagicArt {
    private static final String[] PAGES = {"light_speed", "photon_lance", "radiant_flare", "radiant_ward", "dawn_beam", "ultimate_light"};
    @Override String[] pages() { return PAGES; }

    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) { G = spell == 0 ? -0.97f : -1.47f; switch (spell) { case 0 -> speed(m, t, len); case 1 -> lance(m, t, dur, len); case 4 -> beamOfDawn(m, t, dur, len); default -> { return false; } } return true; }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) { G = 0.03f; switch (spell) { case 2 -> flare(m, t, dur, r); case 5 -> sunrise(m, t, dur, r); default -> { return false; } } return true; }
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) { G = -0.97f; switch (spell) { case 0 -> there(m, t, dur); case 1 -> boom(m, 0, 0.1f, 0, 1.35f * p, t, 1730); case 3 -> { if (dur < 40) struck(m, t, dur, p); else ward(m, t, dur); } case 4 -> through(m, t, dur, p); case 5 -> judged(m, t, dur, p); default -> { return false; } } return true; }

    // ------------------------------------------------------------------ what they are made of
    /** The path in PX.. PW: soft shine, a gold edge, a white body. */
    private static void lit(MagicMesh m, int n, float rim) { hard(m, n, GLOW, GLOW); for (int i = 0; i < n; i++) if (PW[i] > 0.003f) PW[i] += rim; hard(m, n, GOLD, GOLD); for (int i = 0; i < n; i++) if (PW[i] > rim) PW[i] -= rim; hard(m, n, WHITE, WHITE); }
    /** A tongue of light thrown up like water: it stands at (x, z), leans out along a, bends over at its tip; a clear body and a thin bright lip that tears as {@code torn} goes to 1. */
    private static void tongue(MagicMesh m, float x, float z, float a, float w, float h, float lean, float torn, int rows, int i) {
        if (h < 0.05f) return; float C = cos(a), S = sin(a), skew = 2.6f * w * (rnd(i, 1801) - 0.5f), left = 1 - smooth(torn * 1.5f - 0.5f);
        for (int q = 0; q <= rows; q++) { float f = up(q, rows), d = lean * h * (float) Math.pow(f, 1.7f), y = h * sin(f * 1.95f) / 0.99f, W = tip(f, w, i), k = skew * f * f; int c = alpha(blend(GOLD, WHITE, smooth(0.25f + f)), (0.04f + 0.86f * smooth(f * 1.25f)) * left * (1 - 0.6f * torn)); for (int s = -1; s <= 1; s++) m.node(x + C * d - S * (k + s * W), Math.max(G + 0.02f, G + y), z + S * d + C * (k + s * W), .5f, .5f, s == 0 ? alpha(blend(LEMON, HOT, f), (0.02f + 0.60f * smooth(f * 1.3f - 0.1f)) * left * (1 - 0.8f * torn)) : c); }
        m.net(SOFT, false, 3);
        int n = 2 * rows + 1; for (int o = 0; o < 2; o++) { for (int q = 0; q < n; q++) { float f = up(rows - Math.abs(q - rows), rows), s = q < rows ? -1 : 1, d = lean * h * (float) Math.pow(f, 1.7f), y = h * sin(f * 1.95f) / 0.99f, k = skew * f * f + s * tip(f, w, i); PX[q] = x + C * d - S * k; PY[q] = Math.max(G + 0.02f, G + y); PZ[q] = z + S * d + C * k; PW[q] = (0.003f + 0.030f * smooth(f * 1.5f - 0.25f)) * Math.min(1.5f, 0.6f + 0.5f * h) * (o == 0 ? 2.0f : 1) * left * (rnd(q + i * 31, 1802) < torn * 1.2f - 0.1f ? 0.1f : 1) * (0.8f + 0.4f * rnd(q + i * 17, 1803)); } hard(m, n, o == 0 ? GOLD : WHITE, o == 0 ? GOLD : WHITE); }
    }
    private static float up(int q, int rows) { return 1 - (float) Math.pow(1 - q / (float) rows, 1.6f); }
    private static float tip(float f, float w, int i) { return w * (0.80f * (float) Math.pow(1 - f, 1.5f) + 0.22f * (float) Math.sqrt(Math.max(0, 1 - Math.pow(f, 5)))) * (1 + 0.24f * sin(f * 7 + i * 2.3f)); }
    /** A ring of such tongues, no two alike; {@code grow} 0..1 their height, {@code gap} keeps them low where he looks. */
    private static void crest(MagicMesh m, float R, float h, float lean, float torn, int n, int rows, int salt) {
        boolean own = LightPatry.own(m); float E = m.eye(0), Q = m.eye(2), D = (float) Math.sqrt(E * E + Q * Q) + 1e-3f; for (int i = 0; i < n; i++) { float a = TAU * (i + 0.5f + 0.7f * (rnd(i, salt) - 0.5f)) / n, big = 0.30f + 1.05f * rnd(i, salt + 1) * (i % 3 == 0 ? 1 : 0.55f), ahead = own ? 0.36f + 0.64f * smooth((Math.abs(a > PI ? a - TAU : a) - 0.22f) * 3) : 1 - 0.62f * smooth(((cos(a) * E + sin(a) * Q) / D - 0.80f) * 7); tongue(m, cos(a) * R, sin(a) * R, a, PI * R / n * (0.65f + 0.65f * rnd(i, salt + 2)), h * big * ahead, lean * (0.7f + 0.6f * rnd(i, salt + 3)), clamp(torn * 1.4f - 0.4f * rnd(i, salt + 4)), rows, i + salt); }
    }
    /** What tears off the tips: long drops, stretched along their way, that fly out and fall. */
    private static void torn(MagicMesh m, float R, float h, float e, int n, float far, int salt) {
        for (int i = 0; i < n; i++) { float k = (e - 4 * rnd(i, salt)) / (8 + 5 * rnd(i, salt + 1)); if (k <= 0 || k >= 1) continue; float a = TAU * (i + rnd(i, salt + 2)) / n, v = far * (0.6f + 0.6f * rnd(i, salt + 3)), u = h * (0.4f + 0.8f * rnd(i, salt + 4)), d0 = 0.10f + 0.10f * rnd(i, salt + 5), k0 = Math.max(0, k - d0); float[] y = {u * (0.6f + 2.4f * k0 - 3.4f * k0 * k0), u * (0.6f + 2.4f * k - 3.4f * k * k)}; if (y[1] < 0) continue;
            for (int o = 0; o < 2; o++) line(m, false, cos(a) * (R + v * k0), G + 0.03f + Math.max(0, y[0]), sin(a) * (R + v * k0), cos(a) * (R + v * k), G + 0.03f + y[1], sin(a) * (R + v * k), 0, (o == 0 ? 0.050f : 0.028f) * (1 - 0.7f * k) * (0.7f + 0.8f * rnd(i, salt + 6)), o == 0 ? GOLD : HOT, o == 0 ? GOLD : WHITE, 4); }
    }
    /** Light that runs over the ground between the blades of grass, away from (x, z): crooked, forked, brightest at its head; {@code e} ticks. */
    private static void veins(MagicMesh m, float x, float z, float in, float far, float e, float speed, int n, int salt) {
        for (int i = 0; i < n; i++) { float a = TAU * (i + 0.7f * rnd(i, salt)) / n, l = far * (0.55f + 0.5f * rnd(i, salt + 1)), head = clamp((e - 1.5f * rnd(i, salt + 2)) / speed), tail = clamp((e - speed * 0.7f) / (speed * 1.7f)); if (head - tail < 0.03f) continue;
            for (int o = 0; o < 3; o++) for (int c = 0; c < (i % 2 == 0 && o > 0 ? 2 : 1); c++) { for (int q = 0; q <= 9; q++) { float f = mix(tail, head, q / 9f), d = mix(in, l, f), side = 0.16f * far / 5 * (float) Math.sqrt(f) * ((rnd((int) (f * 11) + i * 13, salt + 3) - 0.5f) * 1.6f + (c == 1 ? 1.8f * Math.max(0, f - 0.4f) : 0)) * 2, w = (o == 0 ? 0.17f : o == 1 ? 0.055f : 0.028f) * (0.35f + 0.65f * q / 9f) * (q == 9 ? 0.15f : 1) * (c == 1 && f < 0.42f ? 0 : 1) * (1 - 0.5f * tail);
                for (int s = -1; s <= 1; s += 2) { float b = side + s * w; m.node(x + cos(a) * d - sin(a) * b, G + 0.012f + 0.006f * o, z + sin(a) * d + cos(a) * b, .5f, .5f, o == 0 ? alpha(GLOW, 0.20f * q / 9f) : alpha(o == 1 ? GOLD : WHITE, Math.min(1, 0.3f + q / 9f))); } } m.net(SOFT, o == 0, 2); } }
    }
    /** Blades of grass that catch the light while it goes by at distance {@code front}. */
    private static void blades(MagicMesh m, float x, float z, float far, float front, float band, int n, int salt) {
        for (int i = 0; i < n; i++) { float a = TAU * rnd(i, salt), d = far * (float) Math.sqrt(rnd(i, salt + 1)), on = 1 - Math.abs(d - front) / band; if (on <= 0.05f) continue; float h = 0.20f + 0.26f * rnd(i, salt + 2), b = 0.16f * (rnd(i, salt + 3) - 0.3f), X = x + cos(a) * d, Z = z + sin(a) * d; m.facing(X, G, Z, SEE); int c = alpha(GOLD, 0.3f * on), k = alpha(HOT, smooth(on * 1.6f)); corner(m, X, G, Z, -0.03f, 0, 0, c); corner(m, X, G, Z, 0.03f, 0, 0, c); corner(m, X, G, Z, b - 0.007f, h, 0, k); corner(m, X, G, Z, b + 0.007f, h, 0, k); m.net(SOFT, false, 2); }
    }
    /** The ground itself lit up from one place. */
    static void pool(MagicMesh m, float x, float z, float r, float on) { if (on <= 0.02f) return; for (int i = 0; i <= 24; i++) { float a = TAU * i / 24; for (int k = -1; k < 4; k++) { float q = r * (k < 0 ? 0 : k == 0 ? 0.08f : k == 1 ? 0.35f : k == 2 ? 0.7f * (0.85f + 0.3f * rnd(i % 24, 1811)) : 1); m.node(x + cos(a) * q, G + 0.006f, z + sin(a) * q, .5f, .5f, alpha(k < 2 ? HOT : GLOW, on * (k <= 0 ? 0.75f : k == 1 ? 0.6f : k == 2 ? 0.22f : 0))); } } m.net(SOFT, true, 5); }

    // ------------------------------------------------------------------ Light Speed: he is there before his own light. It still stands behind him in four pictures, and they go out one after the other, each running into the next
    private static void speed(MagicMesh m, float t, float len) {
        if (t > 8 || LightPatry.own(m)) return;
        for (int k = 3; k >= 0; k--) { float x = len - 2.4f - 1.5f * k, z = -0.55f * (k + 1), out = 1.4f + 1.4f * (3 - k), q = clamp((t - out) / 1.5f); if (x < 0) continue;
            if (t < out) { m.halo(x, -0.4f, z, 0.5f, 1.2f, alpha(GLOW, 0.35f)); outline(m, x, G, z, 0.12f, 20 + k, WHITE, GOLD); for (int j = 0; j < 5; j++) { float y = -1.2f + 0.34f * j, l = 0.8f + 0.9f * rnd(j + k * 5, 1821); for (int o = 0; o < 2; o++) line(m, false, x - 0.28f, y, z, x - 0.28f - l, y + 0.04f, z, 0, o == 0 ? 0.040f : 0.022f, o == 0 ? GOLD : WHITE, o == 0 ? GOLD : WHITE, 4); } }
            else if (q < 1) { float X = k == 0 ? len : x + 1.5f, Z = -0.55f * k; for (int j = 0; j < 11; j++) { float y = -1.35f + 1.6f * rnd(j + k * 11, 1822), f1 = ease(q * 1.6f), f0 = smooth(q * 1.2f - 0.2f), s = 0.45f * (rnd(j + k * 11, 1823) - 0.5f); for (int o = 0; o < 2; o++) line(m, false, mix(x, X, f0), y, mix(z, Z, f0) + s * (1 - f0), mix(x, X, f1), y, mix(z, Z, f1) + s * (1 - f1), 0, o == 0 ? 0.050f : 0.028f, o == 0 ? GOLD : WHITE, o == 0 ? GOLD : WHITE, 4); } } }   // it becomes lines and runs into the next one
        float left = 1 - smooth((t - 5) / 3);
        for (int s = -1; s <= 1; s += 2) for (int o = 0; o < 3; o++) { for (int q = 0; q <= 14; q++) { float f = mix(smooth(t / 8), 1, q / 14f), w = (o == 0 ? 0.20f : o == 1 ? 0.07f : 0.035f) * left * (float) Math.pow(sin(PI * (0.02f + 0.96f * q / 14f)), 0.5f), z = s * 0.95f + 0.10f * (rnd(q + s * 20, 1824) - 0.5f); for (int c = -1; c <= 1; c += 2) m.node(len * f, G + 0.012f + 0.006f * o, z + c * w, .5f, .5f, o == 0 ? alpha(GLOW, 0.25f * left) : o == 1 ? GOLD : WHITE); } m.net(SOFT, o == 0, 2); }   // the ground glows in two lines along his way
        for (int i = 0, n = m.some(18, 8); i < n; i++) { float f = (i + rnd(i, 1701)) / n, e = (t - 2 * f) / 6, s = i % 2 == 0 ? 1 : -1; if (e > 0 && e < 1) dust(m, len * f + 1.2f * e, G + 0.15f + 0.5f * e, s * (0.9f + 1.1f * ease(e)), 0.25f + 0.5f * e, i, 0.4f * (1 - e)); }
    }
    private static void there(MagicMesh m, float t, float dur) {
        float k = t / dur; boolean own = LightPatry.own(m);
        if (own) for (int i = 0; i < 60; i++) { float e = (t + 1.8f - 5 * rnd(i, 1711)) / (2.6f + 1.4f * rnd(i, 1716)); if (e <= 0 || e >= 1) continue; float a = TAU * (i + 0.6f * rnd(i, 1712)) / 60, R = 1.25f + 1.5f * rnd(i, 1713), x = mix(0.3f, 16, e * e), l = 2.0f + 6 * e, C = cos(a) * 1.55f, S = sin(a), y = 0.62f + R * S; if (y < G + 0.05f) continue; float w = 0.030f + 0.045f * rnd(i, 1717); for (int o = 0; o < 3; o++) line(m, false, Math.max(0.9f, x), y, R * C, Math.max(1.1f, x + l), y, R * C, 0, w * (o == 1 ? 1 : 0.55f), o == 0 ? GLOW : o == 1 ? GOLD : WHITE, o == 0 ? GLOW : o == 1 ? i % 2 == 0 ? GOLD : HOT : WHITE, 5); }   // his own light overtakes him on all sides, the middle stays free
        pool(m, 0, 0, 2 + 7 * ease(t / 4), (own ? 0.9f : 0.75f) * (1 - smooth((t - 1.5f) / 8)));
        veins(m, 0, 0, 0.4f, 8, t, 4.5f, 18, 1830); blades(m, 0, 0, 9, 9 * ease(t / 7), 2.6f, 150, 1840);
        if (t < 8) { float e = t / 8, R = 0.5f + 6.5f * ease(e), w = 0.30f * (1 - e); for (int o = 0; o < 2; o++) { for (int i = 0; i <= 36; i++) { float a = TAU * i / 36, q = w * (o == 0 ? 1.4f : 0.8f) * (0.6f + 0.7f * rnd(i % 36, 1714)); for (int s = -1; s <= 1; s += 2) m.node(cos(a) * (R + s * q), G + 0.03f + 0.01f * o, sin(a) * (R + s * q), .5f, .5f, o == 0 ? GOLD : WHITE); } m.net(SOFT, false, 2); } }
        if (!own) { crest(m, 0.7f + 0.9f * ease(t / 3), 0.85f * sin(PI * clamp(t / 7 + 0.1f)), 0.9f, clamp((t - 3) / 4), t < 7 ? 11 : 0, 5, 1850); torn(m, 1.4f, 0.8f, t - 1, 16, 2.4f, 1860); if (t < 5) m.halo(0, 0, 0, 0.5f, 2.8f * (1 - t / 5), alpha(GLOW, 0.8f * (1 - t / 5))); }
        for (int i = 0, n = m.some(10, 4); i < n; i++) { float a = TAU * i / n, e = t / dur; dust(m, cos(a) * (1 + 3 * e), G + 0.2f + 0.4f * e, sin(a) * (1 + 3 * e), 0.4f + 0.7f * e, i, 0.35f * (1 - e)); }
    }

    // ------------------------------------------------------------------ Photon Lance: a shaft as long as a horse with a white-hot core; its tail frays into threads, and it goes through whatever it meets
    private static void lance(MagicMesh m, float t, float dur, float len) {
        boolean own = LightPatry.own(m); float tip = 1.6f * t + 2.2f, X0 = own ? 1.3f : 0.7f, back = Math.max(X0, tip - 5.2f), hy = own ? -0.42f : -0.05f, hz = own ? 0.55f : 0.32f, hit = (len - 2.2f) / 1.6f, e = t - hit, end = Math.min(tip, len + 1.2f);
        if (back < end - 0.4f) {
            int n = 13; for (int q = 0; q <= n; q++) { float f = q / (float) n, x = mix(back, tip, f), g = 1 - smooth(x / 13); x = Math.min(x, end); PX[q] = x; PY[q] = hy * g; PZ[q] = hz * g; PW[q] = (own ? 0.17f : 0.30f) * (x >= end ? 0 : f < 0.70f ? 0.30f + 0.38f * f / 0.70f : f < 0.77f ? mix(0.68f, 1.25f, (f - 0.70f) / 0.07f) : 1.25f * (1 - f) / 0.23f + 0.02f); }
            m.streak(SOFT, true, mix(back, end, 0.72f), hy * (1 - smooth(end / 13)), hz * (1 - smooth(end / 13)), 1.6f, 0, 0, 0.7f, alpha(GLOW, 0.5f), alpha(GLOW, 0)); beam(m, n + 1, t, 4, 1);
            for (int i = 0; i < 11; i++) { float l = 1.6f + 2.6f * rnd(i, 1871), a = TAU * i / 11, wide = 0.10f + 0.24f * rnd(i, 1872); for (int q = 0; q <= 7; q++) { float f = q / 7f, x = Math.max(X0, back + 1.3f - l * f), g = 1 - smooth(x / 13), w = wide * f * (0.7f + 0.5f * sin(f * 9 - t * 1.6f + i)); PX[q] = x; PY[q] = hy * g + w * sin(a); PZ[q] = hz * g + w * cos(a); PW[q] = (0.045f - 0.040f * f) * (x <= X0 + 0.01f ? 0.1f : 1); } hard(m, 8, i % 3 == 0 ? HOT : i % 3 == 1 ? GOLD : LEMON, i % 2 == 0 ? GOLD : HOT); }   // the frayed tail
        }
        for (int k = 0; k < 3; k++) { float left = 1 - smooth((t - hit - 1 - 2 * k) / 6), far = Math.min(end, back + 0.8f); if (left <= 0 || far < X0 + 0.5f) break; for (int q = 0; q <= 14; q++) { float x = mix(X0, far, q / 14f), g = 1 - smooth(x / 13), w = 0.05f + 0.05f * k; PX[q] = x; PY[q] = hy * g + w * sin(x * 1.1f + k * 2.1f + t * 0.15f); PZ[q] = hz * g + w * cos(x * 0.9f + k * 2.1f); PW[q] = (k == 0 ? 0.030f : 0.016f) * left * Math.min(1, 0.1f + 0.4f * Math.min(q, 14 - q)); } if (k == 0) lit(m, 15, 0.012f); else hard(m, 15, LEMON, GOLD); }   // what is left hanging in the air of its way
        burnt(m, 1.2f, Math.min(end, len - 1), 0.055f, t, 1.6f, 1 - smooth((t - dur + 6) / 6), 1880);
        if (t < 5) { m.facing(X0 + 0.3f, hy, hz, SEE); float k = t / 5; for (int i = 0; i < 14; i++) { float a = TAU * (i + 0.6f * rnd(i, 1721)) / 14, l = (own ? 0.55f : 0.9f) * ease(k * 1.6f) * (0.6f + 0.7f * rnd(i, 1722)); for (int o = 0; o < 2; o++) line(m, false, X0 + 0.5f, hy + 0.4f * l * sin(a), hz + 0.4f * l * cos(a), X0 + 0.1f, hy + l * sin(a), hz + l * cos(a), smooth(k), (o == 0 ? 0.032f : 0.017f) * (1 - k), o == 0 ? GOLD : WHITE, o == 0 ? GOLD : WHITE, 3); } }
        if (e > 0) { behind(m, len, e, 1.3f, 26, 9, 1890); scar(m, len - 1.6f, 0, len + 5.5f, 0.15f, 0.75f, e, 1 - smooth((t - dur + 5) / 5), 9, 0, 1895); }
    }
    /** Out of the other side: one white spike straight through, and long splinters in a narrow cone. */
    private static void behind(MagicMesh m, float x, float e, float p, int n, float far, int salt) {
        float in = smooth((e - 1.5f) / 8), out = ease(e / 2);
        if (e < 5) { float k = 1 - e / 5; for (int q = 0; q <= 8; q++) { float f = q / 8f; PX[q] = x + mix(-2.4f, far, f) * (0.5f + 0.5f * out); PY[q] = 0; PZ[q] = 0; PW[q] = 0.42f * p * k * (float) Math.pow(sin(PI * (0.01f + 0.98f * f)), 1.4f); } lit(m, 9, 0.05f * k); }
        for (int i = 0; i < n; i++) { float a = TAU * (i + 0.7f * rnd(i, salt)) / n, l = far * (0.35f + 0.75f * rnd(i, salt + 1)), wide = 0.06f + 0.24f * rnd(i, salt + 2), f0 = in * (0.7f + 0.3f * rnd(i, salt + 3)), drop = 0.02f * e * e * rnd(i, salt + 4); if (out - f0 < 0.03f) continue; float Y = l * wide * sin(a), Z = l * wide * cos(a); for (int o = 0; o < 2; o++) line(m, false, x + l * f0, Math.max(G + 0.04f, Y * f0 - drop), Z * f0, x + l * out, Math.max(G + 0.04f, Y * out - drop), Z * out, 0, (o == 0 ? 0.085f : 0.050f) * p * (1 - 0.6f * in) * (0.6f + 0.8f * rnd(i, salt + 5)), o == 0 ? GOLD : WHITE, o == 0 ? GOLD : WHITE, 4); }
    }
    /** A line burnt into the grass from x0 to x1: white where it is new, then gold, then brown. {@code v} blocks a tick. */
    private static void burnt(MagicMesh m, float x0, float x1, float w, float t, float v, float left, int salt) {
        if (x1 <= x0 + 0.3f || left <= 0) return; int n = 24; for (int o = 0; o < 3; o++) { for (int q = 0; q <= n; q++) { float x = mix(x0, x1, q / (float) n), age = clamp((t - (x - 2.2f) / v) / 9), j = w * 0.6f * (rnd(q, salt) - 0.5f), W = w * (o == 0 ? 2.6f : o == 1 ? 1.3f : 0.6f * (1 - age)) * (0.8f + 0.4f * rnd(q, salt + 1)) * (q == 0 || q == n ? 0.1f : 1); int c = o == 0 ? alpha(0xFF3A2A16, 0.75f * left) : o == 1 ? alpha(blend(GOLD, 0xFF5A3B14, age), left * (1 - 0.5f * age)) : alpha(WHITE, left * (1 - age)); for (int s = -1; s <= 1; s += 2) m.node(x, G + 0.010f + 0.006f * o, j + s * W, .5f, .5f, c); } m.net(SOFT, false, 2); }
        for (int i = 0; i < 26; i++) { float x = mix(x0, x1, rnd(i, salt + 2)), age = (t - (x - 2.2f) / v) / (7 + 6 * rnd(i, salt + 3)); if (age <= 0 || age >= 1) continue; float z = (rnd(i, salt + 4) - 0.5f) * 0.9f; chip(m, x, G + 0.1f + 1.1f * age * rnd(i, salt + 5), z * (1 + age), 0.045f * (1 - age), i + t * 0.2f, i, HOT, GOLD); if (i % 3 == 0) dust(m, x, G + 0.15f + 0.5f * age, z, 0.18f + 0.4f * age, i, 0.35f * (1 - age)); }
    }

    // ------------------------------------------------------------------ Radiant Flare: he strikes the ground, and the light goes up round him like water when a stone falls in
    private static void flare(MagicMesh m, float t, float dur, float r) {
        float out = ease(t / 7), R = r * (0.14f + 0.80f * out), up = sin(PI * clamp(t / 14 + 0.10f)), tear = clamp((t - 6) / 8);
        pool(m, 0, 0, r * (0.4f + 1.1f * out), 0.9f * (1 - smooth((t - 1) / 12)));
        if (t < 14) { crest(m, R, 3.0f * up, 0.75f, tear, m.some(21, 13), 7, 1901); crest(m, R * 0.84f, 1.6f * up, 1.0f, clamp(tear * 1.2f), 10, 5, 1911); }
        torn(m, R, 2.0f, t - 2.5f, m.some(32, 18), 3.4f, 1921);
        veins(m, 0, 0, 0.5f, r * 1.35f, t, 8, 13, 1931); blades(m, 0, 0, r * 1.45f, r * 1.4f * ease(t / 12), 1.5f, m.some(104, 50), 1941);
        for (int k = 0; k < 2; k++) { float e = (t - 1 - 5 * k) / 11; if (e <= 0 || e >= 1) continue; float q = r * (0.15f + 1.0f * ease(e)), w = 0.13f * (1 - e); for (int o = 0; o < 2; o++) { for (int i = 0; i <= 40; i++) { float a = TAU * i / 40, d = q + 0.12f * sin(a * 7 + k); for (int s = -1; s <= 1; s += 2) m.node(cos(a) * (d + s * w * (o == 0 ? 1.4f : 0.7f)), G + 0.02f + 0.008f * o, sin(a) * (d + s * w * (o == 0 ? 1.4f : 0.7f)), .5f, .5f, o == 0 ? GOLD : WHITE); } m.net(SOFT, false, 2); } }   // ripples after it
        if (t < 5 && !LightPatry.own(m)) m.halo(0, G + 0.6f, 0, 0.6f, 3.2f * (1 - t / 5), alpha(GLOW, 0.9f * (1 - t / 5)));
        for (int i = 0, c = m.some(18, 8); i < c; i++) { float a = TAU * i / c, e = t / 16; if (e < 1) dust(m, cos(a) * R * 1.1f, G + 0.2f + 0.6f * e, sin(a) * R * 1.1f, 0.35f + 0.6f * e, i, 0.28f * (1 - e)); }
    }

    // ------------------------------------------------------------------ Radiant Ward: the light wells up out of the ground, climbs round him and closes: the mod's own glass, with light moving over it as on the bottom of a clear stream
    private static final float BALL = 1.75f, MID = 0.55f;
    private static void on(int q, float a, float g, float R, float w) { PX[q] = cos(a) * cos(g) * R; PY[q] = Math.max(G + 0.02f, G + MID + 0.35f + sin(g) * R); PZ[q] = sin(a) * cos(g) * R; PW[q] = w; }
    private static void ward(MagicMesh m, float t, float dur) {
        boolean own = LightPatry.own(m); float close = ease(t / 8), end = smooth((t - dur + 8) / 7), left = 1 - smooth((t - dur + 4) / 4), heat = Math.max(1 - smooth((t - 5) / 7), end), high = MID + 0.35f; int q0 = m.quads();
        Dome.glass(m, high, BALL, close * (1 - 0.72f * end), 0.7f * heat, left, blend(GOLD, WHITE, 0.45f), alpha(0xFFFFF6DC, 0.09f), WHITE); for (int i = q0 * 12 + 1; i < m.quads() * 12; i += 3) m.pos[i] += G;   // the dome stands on height 0
        float foot = -(float) Math.asin(high / BALL), top = own ? 0.17f : 1.5f;                                   // his own eyes see the light move only low down
        if (t < 13) for (int i = 0; i < 9; i++) { float a = TAU * (i + 0.4f * rnd(i, 2001)) / 9, reach = mix(foot, 1.55f, clamp(ease(t / 7) * (0.72f + 0.5f * rnd(i, 2002)))), low = mix(foot, 1.5f, smooth((t - 5) / 7)), w = 0.33f * (0.7f + 0.6f * rnd(i, 2003)); if (reach - low < 0.08f) continue;
            if (reach > low) for (int o = 0; o < 3; o++) { for (int q = 0; q <= 14; q++) { float f = 1 - Math.abs(q - 7) / 7f, s = q < 7 ? -1 : 1, g = mix(low, reach, f), W = w * (float) Math.sqrt(1 - Math.pow(f, 3)) * (0.5f + 0.5f * cos(g)); on(q, a + s * W + 0.10f * sin(g * 3 + i), g, BALL * 1.012f, (o == 0 ? 0.075f : o == 1 ? 0.034f : 0.018f) * (0.5f + 0.5f * f)); } hard(m, 15, o == 0 ? GLOW : o == 1 ? GOLD : WHITE, o == 0 ? GLOW : o == 1 ? GOLD : WHITE); } }   // rounded tongues climb up it
        float calm = smooth((t - 6) / 8) * (1 - end);
        if (calm > 0.02f) for (int i = 0; i < 14; i++) { for (int o = 0; o < 2; o++) { for (int q = 0; q <= 12; q++) { float g = mix(foot, own ? top : 1.42f, q / 12f), a = TAU * i / 14 + 0.21f * (i % 2 == 0 ? 1 : -1) * sin(g * 4.2f + t * 0.05f) + 0.07f * sin(g * 9 - t * 0.09f + i), glint = 0.35f + 0.65f * (float) Math.pow(0.5f + 0.5f * sin(g * 2.3f - t * 0.13f + i * 1.7f), 3); on(q, a, g, BALL * 1.008f, (o == 0 ? 0.050f : 0.013f) * glint * calm * (q == 0 || q == 12 ? 0.1f : 1)); } hard(m, 13, o == 0 ? GLOW : HOT, o == 0 ? GLOW : LEMON); } }   // lines that meet and part, as light does under water
        veins(m, 0, 0, 1.45f, 3.6f, t, 7, 11, 2011); veins(m, 0, 0, 1.45f, 3.8f, t - dur + 9, 5, 14, 2021); pool(m, 0, 0, 3.4f, (0.18f + 0.55f * heat) * left);
        blades(m, 0, 0, 3.4f, 1.6f + 0.35f * sin(t * 0.08f) + 1.5f * end, 0.9f, 60, 2031); if (t < 12 && !own) crest(m, BALL * 0.86f + 0.5f * ease(t / 6), 0.55f * sin(PI * clamp(t / 11 + 0.08f)), 1.0f, clamp((t - 5) / 6), 12, 5, 2041);
        for (int i = 0, n = m.some(16, 6); i < n; i++) { float q = frac(t * 0.022f + rnd(i, 2051)), a = TAU * rnd(i, 2052) + 0.5f * q, R = BALL * (1.10f + 0.25f * q); chip(m, cos(a) * R, G + 0.1f + 2.3f * q, sin(a) * R, 0.045f * sin(PI * q) * left, i + t * 0.15f, i, WHITE, GOLD); }
        if (end > 0 && !own) torn(m, BALL, 0.9f, t - dur + 7, 26, 1.8f, 2061);
    }
    /** A blow on the ward: the glass gives like water, rings run out from the place and light spurts back at the one who struck. */
    private static void struck(MagicMesh m, float t, float dur, float p) {
        float k = t / dur, y = -0.05f; for (int c = 0; c < 3; c++) { float e = (t - 1.6f * c) / 8; if (e <= 0 || e >= 1) continue; boolean own = Math.abs(m.eye(0)) < 2.4f && Math.abs(m.eye(2)) < 0.6f; float R = (own ? 0.8f : 1.8f) * p * ease(e), w = (own ? 0.022f : 0.06f) * (1 - e); for (int o = 0; o < 2; o++) { for (int i = 0; i <= 26; i++) { float a = TAU * i / 26, d = R * (1 + 0.06f * sin(a * 5 + c)); PX[i] = -0.30f * d * d; PY[i] = Math.max(G + 0.03f, y + d * sin(a)); PZ[i] = d * cos(a); PW[i] = w * (o == 0 ? 1.4f : 0.9f); } hard(m, 27, o == 0 ? GOLD : WHITE, o == 0 ? GOLD : WHITE); } }
        for (int i = 0; i < 18; i++) { float a = TAU * (i + rnd(i, 2071)) / 18, l = p * (1.0f + 1.6f * rnd(i, 2072)), f1 = ease(k * 3), f0 = smooth(k * 1.5f - 0.1f), s = 0.25f + 0.6f * rnd(i, 2073); if (f1 - f0 < 0.04f) continue; for (int o = 0; o < 2; o++) line(m, false, l * f0, y + l * s * f0 * sin(a), l * s * f0 * cos(a), l * f1, y + l * s * f1 * sin(a), l * s * f1 * cos(a), 0, (o == 0 ? 0.048f : 0.026f) * (1 - k), o == 0 ? GOLD : WHITE, o == 0 ? GOLD : WHITE, 3); }
        if (t < 4) m.sprite(SOFT, true, 0, y, 0, 1.1f * p * (1 - t / 4), 0, alpha(HOT, 0.9f)); LightPatry.splash(m, 0, y, 0, 0.9f * p, t, dur, 12, 2081, GOLD, LEMON);
    }

    // ------------------------------------------------------------------ Dawn Beam: the first light over the fields. It is there at once from end to end, wide and flat over the ground, and it wakes the grass on both sides
    private static void beamOfDawn(MagicMesh m, float t, float dur, float len) {
        boolean own = LightPatry.own(m); float X0 = own ? 1.4f : 0.7f, hy = own ? -0.50f : -0.05f, hz = own ? 0.55f : 0.32f, tail = smooth((t - 5) / 8), left = 1 - smooth((t - 11) / 4), swell = (0.35f + 0.65f * ease(t / 1.4f)) * (1 - 0.55f * smooth((t - 2.5f) / 4)) * left; int n = 13;
        if (left > 0.02f) {
            for (int b = 0; b < 9; b++) { float s = (b - 4) / 4f, off = s * (own ? 2.1f : 1.5f), w = (0.05f + 0.10f * rnd(b, 2101)) * swell, lift = 0.25f * (rnd(b, 2102) - 0.5f); if (b == 4) continue; for (int q = 0; q <= 10; q++) { float f = mix(tail, 0.72f + 0.28f * rnd(b, 2103), q / 10f), x = mix(X0, len, f), g = 1 - smooth(x / 13); PX[q] = x; PY[q] = hy * g + lift * f - 0.35f * Math.abs(s) * f; PZ[q] = hz * g + off * f; PW[q] = w * (0.25f + f) * (q == 0 ? 0.2f : q == 10 ? 0.03f : q == 9 ? 0.6f : 1); } hard(m, 11, GLOW, GLOW); hard(m, 11, b % 2 == 0 ? GOLD : LEMON, HOT); }   // the rays beside it open like a fan
            for (int q = 0; q <= n; q++) { float x = mix(mix(X0, len, tail), len, q / (float) n), g = 1 - smooth(x / 13); PX[q] = x; PY[q] = hy * g; PZ[q] = hz * g; PW[q] = (own ? 0.36f : 0.42f) * swell * (0.30f + 0.70f * smooth((x - X0) / 5)) * (1 + 0.05f * sin(x * 2 - t * 3)) * (q == 0 ? 0.25f : q == n ? 0.5f : 1); } beam(m, n + 1, t, 7, 1);
        }
        float glow = 1 - smooth((t - 3) / 12);
        for (int o = 0; o < 2; o++) { for (int q = 0; q <= 16; q++) { float x = mix(1.0f, len + 1, q / 16f), W = (o == 0 ? 0.6f + 0.13f * x : 0.25f + 0.05f * x) * (0.8f + 0.4f * rnd(q, 2111 + o)); for (int c = -2; c <= 2; c++) m.node(x, G + 0.008f + 0.005f * o, W * c / 2, .5f, .5f, alpha(o == 0 ? GLOW : HOT, (c == 0 ? 0.55f : Math.abs(c) == 1 ? 0.30f : 0) * glow * (q == 0 || q == 16 ? 0 : 1))); } m.net(SOFT, true, 5); }   // the ground under it is day
        burnt(m, 1.6f, len, 0.06f, t + 6, 40, 1 - smooth((t - 12) / 6), 2115);
        for (int i = 0; i < 150; i++) { float x = mix(2, len, rnd(i, 2121)), s = i % 2 == 0 ? 1 : -1, d = 0.25f + (0.7f + 0.09f * x) * rnd(i, 2122), on = (1 - smooth((t - 3 - 5 * rnd(i, 2123)) / 8)) * smooth(t - 0.05f * x), h = 0.22f + 0.26f * rnd(i, 2124), bow = (0.10f + 0.28f * swell) * s; if (on < 0.05f) continue; int c = alpha(GOLD, 0.35f * on), k = alpha(HOT, on); float z = s * d; m.node(x - 0.03f, G, z, .5f, .5f, c); m.node(x + 0.03f, G, z, .5f, .5f, c); m.node(x - 0.008f, G + h, z + bow, .5f, .5f, k); m.node(x + 0.008f, G + h, z + bow, .5f, .5f, k); m.net(SOFT, false, 2); }   // the grass bows away from it
        for (int i = 0; i < 34; i++) { float x = mix(2, len, rnd(i, 2131)), e = (t - 1 - 3 * rnd(i, 2132)) / (9 + 5 * rnd(i, 2133)); if (e <= 0 || e >= 1) continue; float s = i % 2 == 0 ? 1 : -1; if (i % 3 == 0) dust(m, x, G + 0.2f + 0.7f * e, s * (0.5f + 1.5f * e), 0.3f + 0.6f * e, i, 0.35f * (1 - e)); else chip(m, x, G + 0.2f + 1.4f * e, s * (0.4f + 1.2f * e * rnd(i, 2134)), 0.05f * (1 - e), i + t * 0.2f, i, WHITE, GOLD); }
        if (t < 6 && !own) { float k = 1 - t / 6; m.halo(X0, hy, hz, 0.3f, 1.8f * k, alpha(GLOW, 0.9f * k)); m.facing(X0, hy, hz, SEE); for (int i = 0; i < 13; i++) { float a = PI * i / 12, l = (0.5f + 0.7f * rnd(i, 2141)) * ease(t / 1.5f), C = cos(a), S = sin(a); for (int o = 0; o < 2; o++) line(m, false, X0 + SEE[3] * C * 0.25f, hy + 0.25f * S, hz + SEE[5] * C * 0.25f, X0 + SEE[3] * C * l, hy + l * S, hz + SEE[5] * C * l, 0, (o == 0 ? 0.045f : 0.025f) * k, o == 0 ? GOLD : WHITE, o == 0 ? GOLD : WHITE, 3); } }   // a small sunrise in his palm
        float e = t - 0.4f; if (e > 0) behind(m, len - 1.5f, e, 0.7f, 14, 5, 2151);
    }
    /** One of those the beam goes through: the light parts round him and runs on. */
    private static void through(MagicMesh m, float t, float dur, float p) { boom(m, 0, 0.1f, 0, 1.2f * p, t, 2161); torn(m, 0.3f, 0.9f * p, t, 18, 2.2f * p, 2171); veins(m, 0, 0, 0.3f, 2.6f * p, t, 4, 10, 2181); }

    // ------------------------------------------------------------------ Dawn of Judgment: round the whole place the day breaks; its rays lie flat at first and climb as the hands of a clock do. When they stand, the light comes down in three rings
    private static final int RAYS = 22;
    private static void sunrise(MagicMesh m, float t, float dur, float r) {
        float k = t / dur, on = ease(t / 25), climb = smooth(k * 1.08f); boolean own = LightPatry.own(m);
        for (int i = 0; i <= 48; i++) { float a = TAU * i / 48, h = (0.8f + 4.2f * climb) * (0.8f + 0.4f * rnd(i % 48, 2201)); for (int q = 0; q < 4; q++) m.node(cos(a) * r * (1 + 0.04f * q), G + h * q / 3f, sin(a) * r * (1 + 0.04f * q), .5f, .5f, alpha(q == 0 ? HOT : q == 1 ? GLOW : GOLD, on * (0.50f + 0.25f * climb) * (q == 0 ? 0.9f : q == 1 ? 0.5f : q == 2 ? 0.18f : 0))); } m.net(SOFT, true, 4);   // morning along the edge
        for (int i = 0; i < RAYS; i++) { float a = TAU * (i + 0.5f + 0.4f * (rnd(i, 2202) - 0.5f)) / RAYS, late = clamp((k - 0.05f - 0.25f * rnd(i, 2203)) / 0.65f), lift = 1.42f * smooth(late), l = r * (0.35f + 0.45f * rnd(i, 2204)) * on * (0.6f + 0.6f * late), w = (0.42f + 0.60f * rnd(i, 2205)) * (0.4f + 0.6f * late) * (1 + 0.12f * sin(t * 0.3f + i)); if (own && Math.abs(a > PI ? a - TAU : a) < 0.16f) w *= 0.4f;
            for (int o = 0; o < 3; o++) { for (int q = 0; q <= 6; q++) { float f = q / 6f, d = r - cos(lift) * l * f; PX[q] = cos(a) * d; PY[q] = G + 0.08f + sin(lift) * l * f * 1.5f; PZ[q] = sin(a) * d; PW[q] = w * (o == 0 ? 1.3f : o == 1 ? 0.62f : 0.38f) * (1 - f) * (float) Math.pow(clamp(f * 8 + 0.35f), 0.5f) + 0.004f; } hard(m, 7, o == 0 ? GLOW : o == 1 ? GOLD : WHITE, o == 0 ? GLOW : o == 1 ? GOLD : WHITE); } }
        int n = 64, done = 1 + (int) (n * Math.min(k, 0.999f)); for (int o = 0; o < 2; o++) { for (int i = 0; i <= done; i++) { float a = TAU * i / n - PI, w = (o == 0 ? 0.16f : 0.08f) * (0.7f + 0.6f * rnd(i, 2206)); for (int s = -1; s <= 1; s += 2) m.node(cos(a) * (r * 0.985f + s * w), G + 0.02f + 0.01f * o, sin(a) * (r * 0.985f + s * w), .5f, .5f, o == 0 ? GOLD : WHITE); } m.net(SOFT, false, 2); }   // the ring that closes shows how long there is
        for (int i = 0; i < 24; i++) { float a = TAU * (i + 0.6f * rnd(i, 2211)) / 24, q = frac(k * 6 + rnd(i, 2212)), h = r * (1 - 0.92f * q * q), len = 2.6f * sin(PI * q) + 0.2f; for (int o = 0; o < 2; o++) { for (int j = 0; j <= 6; j++) { float f = j / 6f, d = h + len * f, b = 0.18f * (rnd((int) (d * 1.7f) + i * 9, 2213) - 0.5f) * 2, w = (o == 0 ? 0.13f : 0.07f) * (1 - f) * on; for (int s = -1; s <= 1; s += 2) m.node(cos(a) * d - sin(a) * (b + s * w), G + 0.02f + 0.006f * o, sin(a) * d + cos(a) * (b + s * w), .5f, .5f, alpha(o == 0 ? GOLD : WHITE, sin(PI * q))); } m.net(SOFT, false, 2); } }   // light runs in over the ground to him
        pool(m, 0, 0, 3 + 5 * climb, 0.15f + 0.55f * climb); blades(m, 0, 0, r * 0.75f, r * (1 - frac(k * 6)), 3.5f, 130, 2221);
        for (int i = 0; i < 46; i++) { float q = frac(t * 0.013f + rnd(i, 2231)), a = TAU * rnd(i, 2232) + 0.4f * q, d = r * (0.12f + 0.8f * (float) Math.sqrt(rnd(i, 2233))); chip(m, cos(a) * d, G + 5.5f * q, sin(a) * d, (0.08f + 0.10f * climb) * sin(PI * q) * on, i + t * 0.08f, i, WHITE, GOLD); }   // the dew goes up
        if (!own) { float h = smooth((k - 0.55f) / 0.45f); if (h > 0) crest(m, 1.5f, 0.75f * h * (1 + 0.15f * sin(t * 0.5f)), 0.6f, 0.15f, 11, 5, 2241); }
    }
    private static final int[] FALLS = {5, 7, 9}; private static final float[] AT = {0.27f, 0.56f, 0.86f};
    private static void judged(MagicMesh m, float t, float dur, float r) {
        boolean own = LightPatry.own(m); pool(m, 0, 0, r * 0.9f, 0.75f * (1 - smooth((t - 22) / 26))); 
        for (int w = 0; w < 3; w++) { float e = t - 10 * w; if (e < -4) continue; float R = r * AT[w];
            for (int i = 0; i < FALLS[w]; i++) { float a = TAU * (i + 0.5f + 0.35f * (rnd(i + w * 10, 2301) - 0.5f)) / FALLS[w] + 0.4f * w, x = cos(a) * R, z = sin(a) * R, q = e - 0.8f * rnd(i + w * 10, 2302), size = (0.75f + 0.55f * rnd(i + w * 10, 2303)) * (0.75f + 0.25f * w), thin = 1 - smooth((q - 3) / 8), top = 26, E = m.eye(0), Q = m.eye(2), D = E * E + Q * Q, along = (x * E + z * Q) / D; if (!own && along > 0 && along < 1 && Math.abs(x * Q - z * E) / (float) Math.sqrt(D) < 1.9f * size) continue; if (q < -4 || thin <= 0) continue;
                if (q < 0) { for (int o = 0; o < 2; o++) line(m, false, x, G + top, z, x, G + 0.05f, z, 0, o == 0 ? 0.06f : 0.03f, o == 0 ? GOLD : WHITE, o == 0 ? GOLD : WHITE, 4); continue; }   // a hair of light shows where
                float shut = smooth((q - 5) / 7); for (int j = 0; j <= 4; j++) { float f = j / 4f; PX[j] = x; PY[j] = G + mix(0, top, f) + 12 * shut * (1 - f); PZ[j] = z; PW[j] = size * thin * (j == 0 ? mix(1.12f, 0.05f, smooth(shut * 5)) : 0.92f); } beam(m, 5, t + i, 2, 1);
                if (q < 9) { float k = q / 9, c = size * (1.2f + 2.2f * ease(k)); for (int o = 0; o < 2; o++) { for (int j = 0; j <= 12; j++) { float b = TAU * j / 12, g = 0.20f * (1 - k) * (o == 0 ? 1.5f : 0.8f); for (int s = -1; s <= 1; s += 2) m.node(x + cos(b) * (c + s * g), G + 0.04f + 0.01f * o, z + sin(b) * (c + s * g), .5f, .5f, o == 0 ? GOLD : WHITE); } m.net(SOFT, false, 2); } } }
            if (e > 0 && e < 11) { float run = ease(e / 10); crest(m, mix(R * 0.7f, r * (0.52f + 0.24f * w), run), (1.5f + 0.5f * w) * sin(PI * clamp(e / 11 + 0.08f)), 0.8f, clamp((e - 4) / 6), 13 + 2 * w, 5, 2311 + 10 * w); }   // the wave it drives before it
            if (e > 0) torn(m, R, 1.8f, e - 1, 10, 4, 2341 + 10 * w); }
        veins(m, 0, 0, 1.2f, r, t, 22, 11, 2371); blades(m, 0, 0, r * 0.8f, r * ease(t / 40), 4, 60, 2381);
        for (int i = 0; i < 30; i++) { float q = (t - 14 - 14 * rnd(i, 2391)) / (18 + 12 * rnd(i, 2392)); if (q <= 0 || q >= 1) continue; float a = TAU * rnd(i, 2393), d = r * (0.15f + 0.75f * rnd(i, 2394)); chip(m, cos(a) * d, G + 7 * (1 - q) * (1 - 0.3f * q), sin(a) * d, 0.12f * sin(PI * q), i + t * 0.15f, i, WHITE, GOLD); }   // the last of it snows down
        if (t < 6 && !own) m.halo(0, 0.5f, 0, 0.8f, 5 * (1 - t / 6), alpha(GLOW, 0.8f * (1 - t / 6)));
    }
    private static final float[][] MAN = {{-0.20f, 0, 0.72f, 0.12f}, {0.20f, 0, 0.72f, 0.12f}, {-0.40f, 0.78f, 1.46f, 0.11f}, {0.40f, 0.78f, 1.46f, 0.11f}, {0, 0.72f, 1.5f, 0.26f}, {0, 1.5f, 2.0f, 0.25f}};   // legs, arms, body, head
    /** The outline of somebody who stood there. */
    private static void outline(MagicMesh m, float x, float y, float z, float k, int salt, int body, int rim) {
        float fade = 1 - smooth(k * 1.6f - 0.6f), lean = 0.22f; m.facing(x, y + 1, z, SEE);
        final float[][] b = MAN;
        for (int o = 0; o < 2; o++) for (int i = 0; i < 6; i++) { float g = o == 0 ? 0.045f : 0, w = b[i][3] * (1 - 0.5f * smooth(k * 1.3f)) + g, off = 0.8f * k * k * (rnd(i, 1490 + salt) - 0.5f), out = b[i][0] * (i < 2 ? 1.5f : 1); for (int e = 0; e < 2; e++) { float h = e == 0 ? b[i][1] - g : b[i][2] + g, c = off + lean * h + (e == 0 ? out : b[i][0] * 0.7f); corner(m, x, y, z, c - w, h, 0.02f * o, alpha(o == 0 ? rim : body, fade)); corner(m, x, y, z, c + w, h, 0.02f * o, alpha(o == 0 ? rim : body, fade)); } m.net(SOFT, false, 2); }
    }
}
