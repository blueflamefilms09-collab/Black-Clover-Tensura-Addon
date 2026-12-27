package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowWet.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Briar Magic: pale straw-coloured briar, thick as an arm, with long thorns, that grows while you look at it, coils and blooms in blue roses; a few of them are red, the Queen's own. */
final class BriarFlow implements FlowTrio {
    private static final int BARK = 0xFF7C6A38, STRAW = 0xFFF6E9AE, THORN = 0xFFFFFBE0, VEIN = 0xFF7FE8FF, BLUE = 0xFF1B49C8, SKY = 0xFFA6DBFF, WINE = 0xFF8E0E24, RED = 0xFFFF6C7C, LEAFD = 0xFF3C6A24, LEAFL = 0xFF9CC65A;

    /** The stem through the points X, Y, Z, W with thorns all round it. */
    private static void briar(MagicMesh m, int n, float size, int salt, int step, float glow, float t) {
        for (int q = 1; q < n - 2; q += m.some(10, 0) > 7 ? step : 3) {
            float dx = X[q + 1] - X[q - 1], dy = Y[q + 1] - Y[q - 1], dz = Z[q + 1] - Z[q - 1], l = Math.max(1e-4f, len(dx, dy, dz)), g = q * 2.4f + salt, ux = cos(g), uy = sin(g * 1.3f), uz = sin(g), k = (ux * dx + uy * dy + uz * dz) / (l * l); ux -= dx * k; uy -= dy * k; uz -= dz * k; float e = Math.max(0.05f, len(ux, uy, uz)), s = size * (W[q] / (W[q] + 0.3f * size) + 0.25f); ux /= e; uy /= e; uz /= e; if (W[q] < 0.12f * size) continue;
            thorn(m, X[q] + ux * W[q] * 0.75f, Y[q] + uy * W[q] * 0.75f, Z[q] + uz * W[q] * 0.75f, ux * s + dx / l * 0.45f * s, uy * s + dy / l * 0.45f * s, uz * s + dz / l * 0.45f * s, 0.26f * s, BARK, THORN);
        }
        stem(m, n, 6, BARK, STRAW, VEIN, glow, t);
    }

    /** A rose that looks along n: three rounds of cupped petals round a tight heart. {@code open} 0 a bud .. 1 in full bloom. */
    private static void rose(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float r, float open, boolean red, float left) {
        if (r < 0.03f || left < 0.05f) return; r *= left; axes(nx, ny, nz); float ax = F[0], ay = F[1], az = F[2], bx = F[3], by = F[4], bz = F[5], cx = F[6], cy = F[7], cz = F[8]; int dark = red ? WINE : BLUE, light = red ? RED : SKY, whorls = m.some(10, 2) > 5 ? 3 : 2;
        for (int w = 0; w < whorls; w++) { int k = 3 + w; float o = 0.45f + 0.55f * open, tip = r * (0.30f + 0.33f * w) * o, tall = r * (0.92f - 0.24f * w * o), wide = PI / k;
            for (int i = 0; i < k; i++) { float mid = i * TAU / k + w * 0.9f, tint = (i % 2) * 0.10f;
                for (int v = 0; v <= 2; v++) for (int u = -1; u <= 1; u++) {
                    float a = mid + u * wide * (v == 0 ? 0.8f : v == 1 ? 1.12f : 0.62f), out = v == 0 ? 0.10f * r : v == 1 ? tip * 0.86f + 0.06f * r : tip * (u == 0 ? 1.16f : 0.98f), up = v == 0 ? 0 : v == 1 ? tall * 0.50f : tall * (u == 0 ? 1.0f : 0.90f), c = cos(a) * out, d = sin(a) * out, sx = bx * cos(a) + cx * sin(a), sy = by * cos(a) + cy * sin(a), sz = bz * cos(a) + cz * sin(a);
                    int col = shade(blend(dark, light, 0.05f + tint), blend(dark, light, (v == 0 ? 0.10f : v == 1 ? 0.42f : 0.95f) + tint * 0.6f), sx * 0.7f + ax * 0.5f, sy * 0.7f + ay * 0.5f, sz * 0.7f + az * 0.5f); m.node(x + bx * c + cx * d + ax * up, y + by * c + cy * d + ay * up, z + bz * c + cz * d + az * up, 0.4f, 0.4f, v == 1 && u != 0 ? blend(col, dark, 0.55f) | 0xFF000000 : col);
                }
                m.net(MOON, false, 3); } }
        point3(m, x, y, z, ax * r * 0.85f, ay * r * 0.85f, az * r * 0.85f, r * 0.17f, r * 0.10f, 0.6f, 1, 5, 0.4f, dark, blend(dark, light, 0.55f), 1);
        if (whorls == 3) for (int i = 0; i < 3; i++) { float a = i * TAU / 3 + 0.5f, c = cos(a), d = sin(a), ox = bx * c + cx * d, oy = by * c + cy * d, oz = bz * c + cz * d; for (int k = 0; k <= 3; k++) { float f = k / 3f; m.point(x + ox * r * 1.25f * f - ax * r * 0.10f * f, y + oy * r * 1.25f * f - ay * r * 0.10f * f, z + oz * r * 1.25f * f - az * r * 0.10f * f, r * 0.30f * sin(PI * (0.1f + 0.88f * f)), blend(LEAFD, LEAFL, f)); } m.blade(MOON, false, 0, 0.5f, by * ox - bx * oy + 0.001f, bz * ox - bx * oz + 0.001f, cx); }
    }

    /** A petal that turns as it falls. */
    private static void petal(MagicMesh m, float x, float y, float z, float s, float spin, boolean red) { if (s < 0.015f) return; float a = cos(spin), b = sin(spin); for (int k = 0; k <= 3; k++) { float f = k / 3f - 0.5f; m.point(x + a * 2 * s * f, y + s * (0.9f * f * b - 1.4f * f * f), z + b * 2 * s * f, s * 0.75f * cos(PI * f * 0.92f), blend(red ? WINE : BLUE, red ? RED : SKY, 0.35f + 0.6f * Math.abs(sin(spin * 1.3f)))); } m.blade(MOON, false, 0, 0.5f, -b * a, 0.4f + 0.6f * b, a * a); }

    /** Thorn Lash: two briars shoot out of the hand, braided like a whip, a blue rose at their head; they catch the target, wind themselves round it from the feet up and pull tight; roses open on them, then the petals fall and the briar withers. */
    @Override public void cast(MagicMesh m, float t, float dur, float L, float p, int kind) {
        float arrive = 0.42f * dur, go = clamp(t / arrive), h = clamp((t - arrive) / (dur - arrive)), x = L * go * (0.5f + 0.5f * go), tail = L * smooth((h - 0.02f) * 3.4f), wind = ease((h - 0.01f) * 3.6f), wither = smooth((h - 0.66f) / 0.32f), foot = -0.95f * p;
        if (x - tail > 0.25f * p) for (int k = 0; k < 2; k++) {                                   // the braid
            int n = Math.max(8, Math.min(38, m.some(Math.round(7 + 2.6f * (x - tail) / p), 8))); float pitch = Math.max(1.7f * p, L / 7);
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), at = mix(tail, x, f), a = at * TAU / pitch + k * PI - t * 0.10f, q = p * 0.21f * smooth(at * 3 / p) * (1 - 0.5f * smooth((f - 0.85f) / 0.15f)), whip = 0.20f * p * sin(at * 1.1f / p - t * 0.9f) * (1 - f) * smooth(at / p) * (1 - h); X[i] = at; Y[i] = cos(a) * q + whip; Z[i] = sin(a) * q; W[i] = p * 0.105f * (1 - 0.25f * f) * (i == n - 1 ? 0.3f : 1) * smooth((at - tail) * 3 / p + 0.15f); } briar(m, n, 0.30f * p, k * 3, 1, 0.5f, t);
        }
        if (h <= 0) { rose(m, x, 0, 0, 1, 0.25f, 0, 0.42f * p * smooth(go * 3), 0.25f + 0.5f * go, false, 1); m.halo(x, 0, 0, 0.3f * p, 0.8f * p, alpha(VEIN, 0.5f)); for (int i = 0; i < 4; i++) { float a = i * TAU / 4 + 0.5f; thorn(m, x - 0.05f * p, cos(a) * 0.14f * p, sin(a) * 0.14f * p, 0.30f * p, cos(a) * 0.42f * p, sin(a) * 0.42f * p, 0.07f * p, BARK, THORN); } }
        else {
            m.light(L, 0, 0, 1.0f * p, VEIN, clamp(1 - h * 5)); float high = 1.75f * p;
            if (wind > 0.12f) for (int k = 0; k < 2; k++) { int n = Math.max(12, m.some(26, 12)); for (int i = 0; i < n; i++) { float f = i / (n - 1f) * wind, a = k * PI + f * TAU * 1.75f + 0.5f, q = p * (0.74f - 0.14f * smooth((h - 0.2f) * 6) - 0.10f * f) * (1 + 0.5f * (1 - wind)); X[i] = L + cos(a) * q; Z[i] = sin(a) * q; Y[i] = foot + high * f - 0.5f * p * wither * f; W[i] = p * (0.115f - 0.045f * f) * (1 - 0.97f * wither) * (i == n - 1 ? 0.2f : 1) + 0.002f; } briar(m, n, 0.32f * p * (1 - wither), k * 5, 1, 0.35f * (1 - wither), t); }
            for (int i = 0, n = m.some(5, 3); i < n; i++) { float f = 0.14f + 0.80f * i / (n - 1f), a = (i % 2) * PI + f * TAU * 1.75f + 0.5f, q = p * 0.68f; if (wind < f) continue; rose(m, L + cos(a) * q, foot + high * f - 0.5f * p * wither * f, sin(a) * q, cos(a), 0.35f, sin(a), 0.30f * p * smooth((h - 0.10f - 0.05f * i) * 6), smooth((h - 0.15f - 0.05f * i) * 4), i == 2, 1 - wither); }
            for (int i = 0, n = m.some(14, 6); i < n; i++) { float a = i * 2.4f + h, v = rnd(i, 1), d = p * (0.6f + 1.1f * ease(h * 1.5f) * (0.5f + 0.6f * v)); petal(m, L + cos(a) * d, Math.max(foot + 0.03f, p * (0.9f - 1.5f * rnd(i, 2) + 0.8f * h - 2.0f * h * h)), sin(a) * d, 0.095f * p * smooth(h * 6) * (1 - smooth((h - 0.80f) / 0.2f)), t * 0.3f + i, i % 5 == 2); }
        }
    }

    /** Briar Garden: stems break out of the ground along the rim, throw great loops over each other to a hedge that no one passes, runners creep inward; blue roses open one after another, and petals drift over the place. */
    @Override public void zone(MagicMesh m, float t, float dur, float r) {
        float over = clamp((t - dur + 9) / 9), left = 1 - smooth(over), s = 0.42f + 0.15f * r; if (left <= 0.03f) return; int c = m.some(10, 6), n = Math.max(9, m.some(18, 9));
        for (int i = 0; i < c; i++) {                                                           // the loops of the hedge
            float a0 = i * TAU / c, g = ease((t - 0.4f * i) / 10) * left, wide = TAU / c * (1.55f + 0.4f * rnd(i, 1)), high = s * (1.55f + 0.75f * rnd(i, 2)), side = i % 2 == 0 ? 1 : -1; if (g < 0.05f) continue;
            for (int j = 0; j < n; j++) { float f = j / (n - 1f) * g, a = a0 + side * wide * (f + 0.30f * sin(f * TAU)), q = r * 0.98f + 0.22f * s * cos(f * PI) * side; X[j] = cos(a) * q; Z[j] = sin(a) * q; Y[j] = -0.30f * s + (high + 0.30f * s) * (float) Math.pow(clamp(sin(PI * f)), 0.85f) * (1 + 0.03f * sin(t * 0.12f + i)); W[j] = s * 0.185f * (1 - 0.35f * f) * (j == n - 1 ? 0.25f : 1) * Math.min(1, g * 2); } briar(m, n, 0.42f * s, i, 2, 0, t);
        }
        for (int i = 0, k = m.some(6, 3); i < k; i++) {                                          // the runners
            float a = (i + 0.5f) * TAU / k, g = ease((t - 5 - i) / 10) * left; if (g < 0.06f) continue; int q = 9; for (int j = 0; j < q; j++) { float f = j / (q - 1f) * g, b = a + 0.55f * sin(f * 3.2f + i), d = r * (0.95f - 0.52f * f); X[j] = cos(b) * d; Z[j] = sin(b) * d; Y[j] = s * (0.05f + 0.16f * Math.abs(sin(f * 7 + i))); W[j] = s * 0.085f * (1 - 0.6f * f) * (j == q - 1 ? 0.25f : 1); } briar(m, q, 0.26f * s, i + 30, 2, 0, t);
        }
        for (int i = 0, k = m.some(9, 5); i < k; i++) {                                         // the roses
            float a = (i + 0.35f) * TAU / k, y = s * (0.45f + 1.05f * (i * 0.618f % 1)), q = r * (1.0f + 0.03f * (i % 2 == 0 ? 1 : -1)), o = smooth((t - 9 - 1.4f * i) / 9); rose(m, cos(a) * q, y, sin(a) * q, m.eye(0) * 0.02f + cos(a) * (i % 3 == 0 ? -0.6f : 0.9f), 0.65f, m.eye(2) * 0.02f + sin(a) * (i % 3 == 0 ? -0.6f : 0.9f), 0.42f * s * smooth(o * 2.5f), o, i % 4 == 2, left);
        }
        for (int i = 0, k = m.some(12, 5); i < k; i++) { float f = frac(t * 0.011f + rnd(i, 3)), a = i * 2.4f + 1.4f * f, q = r * (0.95f - 0.6f * f * rnd(i, 4)); petal(m, cos(a) * q, s * (1.7f - 1.62f * f) + 0.1f * s * sin(t * 0.2f + i), sin(a) * q, 0.10f * s * smooth(f * 8) * (1 - smooth((f - 0.9f) / 0.1f)) * smooth((t - 14) / 6) * left, t * 0.16f + i, i % 5 == 2); }
    }

    /** Corpse-Hunting Briar Tree: the ground breaks open, stems shoot up and twist into one trunk, the crown bends down on all sides with claws of thorns; it blooms at once, stands for a breath, and sinks back while the petals fall. */
    @Override public void burst(MagicMesh m, float t, float dur, float p) {
        float h = clamp(t / dur), up = ease(h * 4.2f), sink = smooth((h - 0.66f) / 0.32f), foot = -0.95f * p, grow = up * (1 - 0.85f * sink), left = 1 - sink; m.light(0, foot + 0.4f * p, 0, 1.4f * p, VEIN, clamp(1 - h * 4));
        int c = m.some(7, 5), n = Math.max(9, m.some(17, 9));
        for (int i = 0; i < c; i++) {
            float a0 = i * TAU / c, far = p * (1.25f + 0.65f * rnd(i, 1)), top = p * (2.35f + 0.65f * rnd(i, 2)), swing = 0.10f * sin(t * 0.2f + i) * p;
            for (int j = 0; j < n; j++) { float f = j / (n - 1f) * grow, trunk = smooth(f / 0.52f), arch = clamp((f - 0.50f) / 0.50f), a = a0 + 3.4f * Math.min(f, 0.6f), q = p * (0.62f - 0.34f * trunk) + far * arch * (1.15f - 0.15f * arch); X[j] = cos(a) * q; Z[j] = sin(a) * q; Y[j] = foot - 0.05f + top * (f < 0.5f ? f / 0.5f * 0.88f : 0.88f + 0.12f * sin(arch * PI) * 1.8f - 0.62f * arch * arch) + swing * arch; W[j] = p * (0.165f * (1 - 0.72f * f)) * (j == n - 1 ? 0.15f : 1) * Math.min(1, grow * 3) * (1 - 0.6f * sink); } float ex = X[n - 1], ey = Y[n - 1], ez = Z[n - 1], bx = X[n * 3 / 4], by = Y[n * 3 / 4], bz = Z[n * 3 / 4];
            briar(m, n, 0.40f * p, i * 4, 1, 0.3f * left, t);
            float o = smooth((h - 0.20f - 0.03f * i) * 5); if (up > 0.6f) { rose(m, bx, by + 0.12f * p, bz, bx * 0.4f, p, bz * 0.4f, 0.40f * p * o, o, i % 3 == 1, left); if (i % 2 == 0) rose(m, ex, ey, ez, ex, 0.2f * p, ez, 0.28f * p * o, o * 0.7f, false, left); }
        }
        for (int i = 0, k = m.some(12, 6); i < k; i++) { float a = i * TAU / k + 0.15f, c0 = cos(a), d0 = sin(a), q = p * (0.95f + 0.35f * rnd(i, 3)), g = ease((h - 0.03f) * 7) * left, l = p * (0.30f + 0.30f * rnd(i, 4)) * g; if (g > 0.06f) point3(m, c0 * q, foot - 0.05f * p, d0 * q, c0 * l * 0.6f, l, d0 * l * 0.6f, 0.17f * p, 0.20f * p, 0.45f, 0.45f, 5, a, 0xFF4A3524, 0xFFA8855C, 1); }     // clods of earth it pushes up
        for (int i = 0, k = m.some(20, 8); i < k; i++) { float a = i * 2.4f + 1.5f * h, v = rnd(i, 5), g = clamp((h - 0.18f) / 0.82f), d = p * (0.5f + 2.0f * v * ease(g * 1.6f)), y = foot + p * (2.9f + 0.4f * rnd(i, 6) - 3.2f * g * (0.65f + 0.5f * rnd(i, 7))); petal(m, cos(a) * d, Math.max(foot + 0.03f, y), sin(a) * d, 0.12f * p * smooth(g * 8) * (1 - smooth((g - 0.88f) / 0.12f)), t * 0.3f + i, i % 4 == 1); }
    }
}
