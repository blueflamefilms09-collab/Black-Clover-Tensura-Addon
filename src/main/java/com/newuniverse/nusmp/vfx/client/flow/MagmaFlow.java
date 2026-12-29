package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSoft.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Magma Magic: thick glowing rock that runs, with a black crust that breaks and closes on it. It cools to stone and crumbles; it does not burn like Fire Magic. */
final class MagmaFlow implements FlowTrio {
    private static final int ROCK = 0xFF1E1513, CRUST = 0xFF5A443E, ASH = 0xFF8C7D78, GLOW = 0xFFFF8A24;

    /** A broken plate of crust lying on a surface that looks along n: five-sided, dark on top, glowing along its edge. */
    private static void plate(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float r, float thick, int seed, float hot) {
        axes(nx, ny, nz); float l = Math.max(1e-4f, len(nx, ny, nz)); nx /= l; ny /= l; nz /= l;
        for (int row = 0; row < 3; row++) for (int k = 0; k <= 6; k++) { float a = k % 6 * TAU / 6 + seed, q = r * (row == 0 ? 0 : row == 1 ? 0.80f : 1) * (0.78f + 0.44f * rnd(k % 6, seed)), u = cos(a) * q, v = sin(a) * q, up = row == 2 ? 0 : thick * (row == 0 ? 1.15f : 1); m.node(x + F[3] * u + F[6] * v + nx * up, y + F[4] * u + F[7] * v + ny * up, z + F[5] * u + F[8] * v + nz * up, 0.4f, 0.4f, row == 2 ? heat(0.30f + 0.35f * hot) : blend(shade(ROCK, CRUST, nx + 0.4f * u / r, ny, nz + 0.4f * v / r), heat(0.35f), hot * 0.25f)); }
        m.net(MOON, false, 7);
    }

    /** A ball of magma: a glowing core with plates of crust round it that part and close. */
    private static void bomb(MagicMesh m, float x, float y, float z, float r, float t, int seed, float hot, int plates) {
        lump(m, x, y, z, r * 0.92f, hot, ASH, seed, t);
        for (int i = 0; i < plates; i++) { float a = t * 0.16f, c = cos(a), s = sin(a), wx = way(i, plates, 0) + 0.35f * (rnd(i, seed) - 0.5f), wy = way(i, plates, 1) + 0.35f * (rnd(i, seed + 1) - 0.5f), wz = way(i, plates, 2), nx = wx * c - wy * s, ny = wx * s + wy * c, d = r * (0.92f + 0.07f * sin(t * 0.3f + i * 2)); if (nx * (m.eye(0) - x) + ny * (m.eye(1) - y) + wz * (m.eye(2) - z) < -0.2f * r) continue; plate(m, x + nx * d, y + ny * d, z + wz * d, nx, ny, wz, r * (0.26f + 0.52f * rnd(i, seed + 2)), r * (0.08f + 0.12f * rnd(i, seed + 3)), i + seed, hot); }
    }

    /** A rope of it through the first n points of X, Y, Z with the half widths W: hot in the middle, crusting where it is thin. */
    private static void rope(MagicMesh m, int n, int sides, float hot0, float hot1, float t) {
        for (int i = 0; i < n; i++) {
            int p = Math.max(0, i - 1), q = Math.min(n - 1, i + 1); axes(X[q] - X[p], Y[q] - Y[p], Z[q] - Z[p]); float f = i / (n - 1f);
            for (int k = 0; k <= sides; k++) { float a = k % sides * TAU / sides, c = cos(a), s = sin(a), ny = F[4] * c + F[7] * s, w = W[i] * (1 + 0.14f * sin(a * 2 + i * 1.7f - t * 0.3f)); m.node(X[i] + (F[3] * c + F[6] * s) * w, Y[i] + ny * w, Z[i] + (F[5] * c + F[8] * s) * w, 0.4f, 0.4f, heat(mix(hot0, hot1, f) + 0.16f * sin(i * 1.9f + k * 2.3f - t * 0.25f) + 0.10f * ny)); }
        }
        m.net(MOON, false, sides + 1);
    }

    /** Magma Bullet: a heavy ball in a cracked black shell with a molten tail that drips; it bursts, splashes back and the shell flies off in pieces. */
    @Override public void cast(MagicMesh m, float t, float dur, float L, float p, int kind) {
        float arrive = 0.45f * dur, go = clamp(t / arrive), h = clamp((t - arrive) / (dur - arrive)), x = L * go, sag = -0.0f, grow = ease(t / 3), r = 0.42f * p * grow;
        if (h <= 0) { bomb(m, x, sag, 0, r, t, 2, 0.74f, 17); m.halo(x, 0, 0, 0.5f * p, 1.0f * p, alpha(GLOW, 0.55f)); }
        float back = Math.min(x, 3.4f * p), thin = 1 - smooth(h * 2);
        if (back > 0.4f && thin > 0.05f) for (int c = 0; c < 2; c++) { for (int i = 0; i < 11; i++) { float f = i / 10f, a = c * PI + f * 5 + t * 0.35f, q = p * 0.13f * (1 - 0.3f * f); X[i] = x - back + back * f; Y[i] = cos(a) * q - 0.22f * p * (1 - f) * (1 - f); Z[i] = sin(a) * q; W[i] = p * (0.02f + 0.20f * f * f) * thin; } rope(m, 11, 5, 0.22f, 0.72f, t); }
        for (int i = 0, n = m.some(16, 6); i < n; i++) { float f = (i + 0.5f) / n, a = (t - arrive * f - 0.5f) / 10; if (a <= 0 || a >= 1) continue; drip(m, L * f, -0.15f * p - 1.9f * a * a, (rnd(i, 2) - 0.5f) * 0.4f * p, p * 0.075f * (1 - 0.5f * a), 0.75f - 0.6f * a); }
        for (int i = 0, n = m.some(6, 3); i < n; i++) { float f = (i + 0.3f) / n, a = (t - arrive * f - 2) / 11; if (a > 0 && a < 1) puff(m, L * f, 0.10f * p + 0.7f * a * p, (rnd(i, 8) - 0.5f) * 0.3f * p, p * (0.16f + 0.30f * a), 0xFF4A4240, ASH, 0.45f * (1 - a), i, t); }
        if (h <= 0) return;
        float cool = 0.80f - 0.75f * h; m.light(L, 0, 0, 1.3f * p, GLOW, clamp(1 - h * 2.4f));
        for (int i = 0, n = m.some(8, 6); i < n; i++) {                                                                       // the splash: thick gouts, each with a heavy drop at its end
            float a = i * TAU / n + 0.3f, g = ease(h * 2.2f), end = 1 - smooth((h - 0.30f) / 0.40f), far = p * (0.45f + 0.75f * rnd(i, 3)); if (end < 0.05f) break;
            for (int j = 0; j < 7; j++) { float f = j / 6f, q = far * g * f; X[j] = L - 0.1f * p - (0.25f + 0.55f * rnd(i, 4)) * p * f * g; Y[j] = cos(a) * q + 0.35f * p * sin(PI * f) * g - 2.2f * p * h * h * f; Z[j] = sin(a) * q; W[j] = p * end * (j == 6 ? 0.03f : 0.26f * (1 - f) + 0.05f + 0.15f * smooth((f - 0.55f) / 0.25f)); } rope(m, 7, 5, cool + 0.1f, cool - 0.1f, t);
        }
        if (h < 0.6f) lump(m, L - 0.05f * p, 0, 0, p * 0.55f * ease(h * 6) * (1 - smooth(h / 0.6f)), cool + 0.05f, ASH, 5, t);
        for (int i = 0, n = m.some(14, 6); i < n; i++) { float d = p * (0.5f + rnd(i, 7)) * ease(h * 1.5f); rock(m, L - 0.2f * p + way(i, n, 0) * d * 0.7f, way(i, n, 1) * d + 0.3f * p * h - 2.4f * p * h * h, way(i, n, 2) * d, p * 0.12f * (0.6f + rnd(i, 9)) * (1 - 0.6f * h), i + h * 7, ROCK, h < 0.35f ? blend(0xFFE05A1E, CRUST, h / 0.35f) : CRUST); }
        for (int i = 0, n = m.some(6, 3); i < n; i++) { float a = i * 2.4f; puff(m, L + cos(a) * 0.4f * p, 0.2f * p + p * h * (0.6f + 0.5f * rnd(i, 4)), sin(a) * 0.5f * p, p * (0.30f + 0.45f * h), 0xFF4A4240, ASH, 0.5f * smooth(h * 4) * (1 - smooth((h - 0.3f) / 0.7f)), i + 9, t); }
    }

    /** A drop, drawn out as it falls. */
    private static void drip(MagicMesh m, float x, float y, float z, float r, float hot) { point3(m, x, y - r, z, 0, r * 3.2f, 0, r, r * 0.4f, 0.25f, 1, 5, 0, heat(hot - 0.15f), heat(hot + 0.15f), 1); }

    /** Magma Pool: the ground breaks into a basin of molten rock; plates of crust drift round on it, bubbles swell and burst, a rim of black stone holds it. */
    @Override public void zone(MagicMesh m, float t, float dur, float r) {
        float in = ease(t / 10), left = 1 - smooth((t - dur + 10) / 9), s = 0.42f + 0.15f * r; if (left <= 0) return; int n = m.some(30, 14); float cool = 0.45f * (1 - left);
        for (int j = 0; j <= 7; j++) for (int i = 0; i <= n; i++) {                                                           // the melt: slow veins of heat that wander
            float f = j / 7f, a = i % n * TAU / n, q = r * f * (0.25f + 0.75f * in), x = cos(a) * q, z = sin(a) * q, w = sin(x * 1.3f / s + t * 0.05f + 1.6f * sin(z * 0.9f / s - t * 0.03f)) * sin(z * 1.5f / s - t * 0.04f + 1.3f * sin(x * 0.8f / s)); m.node(x, 0.09f * s + 0.05f * s * w - 0.3f * (1 - left), z, 0.4f, 0.4f, heat(0.60f + 0.30f * w - cool));
        }
        m.net(MOON, false, n + 1);
        for (int i = 0, k = m.some(15, 8); i < k; i++) { float q = r * (0.22f + 0.64f * (float) Math.sqrt(rnd(i, 1))), a = i * 2.4f + t * 0.012f * (1.4f - q / r), g = ease((t - 3 - i * 0.4f) / 7); plate(m, cos(a) * q * in, 0.12f * s + 0.02f * s * sin(t * 0.09f + i) - 0.3f * (1 - left), sin(a) * q * in, 0.10f * sin(t * 0.07f + i), 1, 0.10f * cos(t * 0.06f + i), s * (0.42f + 0.38f * rnd(i, 2)) * g, 0.07f * s, i, 0.6f * left); }
        for (int i = 0, k = m.some(22, 12); i < k; i++) { float a = (i + 0.5f * rnd(i, 2)) * TAU / k, g = ease((t - 1 - 3 * rnd(i, 3)) / 6) * left, big = r * TAU / k * (0.55f + 0.30f * rnd(i, 4)), q = r * (1.0f + 0.05f * rnd(i, 5)); if (g > 0.05f) rock(m, cos(a) * q, big * (0.10f + 0.35f * rnd(i, 6)) - big * (1 - g), sin(a) * q, big * (0.6f + 0.4f * g), i * 1.9f, ROCK, CRUST); }
        for (int i = 0, k = m.some(7, 4); i < k; i++) {                                                                       // bubbles, and what they throw up
            float c = t / 22f + rnd(i, 5), f = frac(c); int o = (int) c * 7 + i; float a = o * 2.4f, q = r * (0.25f + 0.6f * rnd(o, 6)), b = s * (0.20f + 0.16f * rnd(o, 7)), x = cos(a) * q, z = sin(a) * q; if (in * left < 0.9f) continue;
            if (f < 0.55f) lump(m, x, 0.05f * s, z, b * smooth(f / 0.5f), 0.78f, ASH, i, t); else for (int j = 0; j < 5; j++) { float e = (f - 0.55f) / 0.45f, d = j * TAU / 5 + i, w = 0.1f * s + s * (2.6f * e - 3.0f * e * e) * (0.7f + 0.5f * rnd(j, i)); if (w > 0) drip(m, x + cos(d) * s * 0.6f * e, w, z + sin(d) * s * 0.6f * e, s * 0.085f, 0.85f - 0.4f * e); }
        }
        for (int i = 0, k = m.some(7, 3); i < k; i++) { float f = frac(t * 0.017f + rnd(i, 8)), a = i * 2.4f, q = r * (0.3f + 0.6f * rnd(i, 9)); puff(m, cos(a) * q, s * (0.4f + 2.0f * f), sin(a) * q, s * (0.30f + 0.45f * f), 0xFF4A4240, ASH, 0.34f * sin(PI * f) * in * left, i, t); }
        m.halo(0, 0.4f * s, 0, 0.6f, r * 0.9f, alpha(GLOW, 0.28f * in * left));
    }

    /** Eruption: a cone of black rock breaks out of the ground, throws up a fountain of magma and glowing bombs, and streams run down its sides until all of it is cold. */
    @Override public void burst(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), up = ease(e / 0.20f), h = clamp((e - 0.14f) / 0.86f), sink = smooth((e - 0.80f) / 0.20f), foot = -0.95f * p, top = foot + p * 1.05f * up * (1 - sink), jet = smooth(h * 6) * (1 - smooth((h - 0.42f) / 0.25f)); int n = m.some(16, 9);
        for (int j = 0; j <= 4; j++) for (int i = 0; i <= n; i++) { float f = j / 4f, a = i % n * TAU / n, q = p * mix(1.45f, 0.40f, (float) Math.pow(f, 0.65f)) * (0.35f + 0.65f * up) * (1 + 0.20f * (rnd(i % n * 5 + j, 3) - 0.5f)), y = j == 0 ? foot - 0.03f * p : mix(foot, top, (float) Math.pow(f, 1.5f)); m.node(cos(a) * q, y, sin(a) * q, 0.4f, 0.4f, blend(shade(ROCK, CRUST, cos(a), 0.55f, sin(a)), heat(0.45f), j == 4 ? 0.8f * (1 - h) : 0.12f * rnd(i % n + j * 9, 4))); }
        m.net(MOON, false, n + 1);
        lump(m, 0, top - 0.10f * p, 0, p * 0.36f * up * (1 - sink), 0.88f - 0.75f * h, ASH, 3, t);
        for (int i = 0, k = 6; i < k; i++) { float a = i * TAU / k + 0.4f, run = ease((h - 0.06f - 0.03f * i) / 0.4f); if (run < 0.05f || sink > 0.9f) continue; for (int j = 0; j < 7; j++) { float f = j / 6f * run, q = p * mix(0.40f, 1.60f, (float) Math.pow(f, 1.5f)); X[j] = cos(a + 0.25f * sin(f * 6 + i)) * q; Y[j] = mix(top, foot + 0.05f * p, (float) Math.pow(f, 0.7f)) + 0.03f * p; Z[j] = sin(a + 0.25f * sin(f * 6 + i)) * q; W[j] = p * (0.10f + 0.05f * f) * (1 - sink); } rope(m, 7, 5, 0.86f - 0.7f * h, 0.66f - 0.6f * h, t); }
        if (jet > 0.04f) for (int i = 0, k = m.some(8, 5); i < k; i++) { float a = i * TAU / k + 0.2f, far = p * (0.55f + 0.75f * rnd(i, 5)), hi = p * (1.2f + 0.9f * rnd(i, 6)) * jet; for (int j = 0; j < 9; j++) { float f = j / 8f, q = 0.10f * p + far * f; X[j] = cos(a) * q; Y[j] = top + hi * (3.4f * f - 3.2f * f * f); Z[j] = sin(a) * q; W[j] = p * jet * (j == 8 ? 0.02f : 0.20f - 0.08f * f); } rope(m, 9, 5, 0.95f, 0.62f, t); }
        for (int i = 0, k = m.some(11, 6); i < k; i++) { float c = (h - 0.03f * (i % 5)) / 0.75f; if (c <= 0 || c >= 1) continue; float a = i * 2.4f, v = 0.7f + 0.6f * rnd(i, 7), q = p * 2.3f * v * c, y = top + p * (4.6f * v * c - 6.0f * c * c); if (y > foot) bomb(m, cos(a) * q, y, sin(a) * q, p * 0.15f * (0.7f + 0.6f * rnd(i, 8)), t + i * 5, i, 0.80f - 0.5f * c, 4); }
        for (int i = 0, k = m.some(9, 4); i < k; i++) { float c = (h - 0.05f - 0.05f * i) / 0.6f; if (c > 0 && c < 1) puff(m, 0.35f * p * sin(i * 2.4f) * (1 + c), top + p * (0.5f + 2.2f * c), 0.35f * p * cos(i * 2.4f) * (1 + c), p * (0.40f + 0.55f * c), 0xFF3C3533, ASH, 0.62f * sin(PI * Math.min(1, c + 0.1f)), i, t); }
        m.light(0, top + 0.3f * p, 0, 2.0f * p, GLOW, clamp(1 - h * 2.2f) * up); if (h > 0) ripple(m, 0, foot + 0.08f * p, 0, 0, 1, 0, 2.7f * p, h * 1.7f, GLOW);
    }
}
