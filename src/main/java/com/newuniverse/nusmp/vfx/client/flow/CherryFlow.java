package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowWet.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Cherry Blossom Magic: petals with an edge. Thousands of them, each a real cupped petal with its notch, that stream, whirl and fall; whole blossoms among them, and the trees they come from. */
final class CherryFlow implements FlowTrio {
    private static final int DEEP = 0xFFE0508C, PINK = 0xFFFFB6D2, PALE = 0xFFFFF2F6, BARKD = 0xFF35201E, BARK = 0xFF9A6A58, GOLD = 0xFFFFD868;

    /** One petal from its foot along d, its face to n: narrow foot, wide shoulders, a notch at the tip. 4 faces. */
    private static void petal(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float nx, float ny, float nz, float s, float tint) {
        float ux = ny * dz - nz * dy, uy = nz * dx - nx * dz, uz = nx * dy - ny * dx, l = Math.max(1e-4f, len(ux, uy, uz)); ux /= l; uy /= l; uz /= l; int light = blend(PINK, PALE, tint);
        for (int v = 0; v <= 2; v++) for (int u = -1; u <= 1; u++) { float al = s * (v == 0 ? 0 : v == 1 ? 0.58f : u == 0 ? 0.86f : 1.04f), w = u * s * (v == 0 ? 0.07f : v == 1 ? 0.44f : 0.26f), up = s * ((u == 0 ? 0 : 0.13f) + (v == 2 ? 0.10f : 0)); m.node(x + dx * al + ux * w + nx * up, y + dy * al + uy * w + ny * up, z + dz * al + uz * w + nz * up, 0.4f, 0.4f, v == 0 ? DEEP : shade(blend(DEEP, light, v == 1 ? 0.45f : 0.7f), light, nx + ux * u * 0.5f, ny + uy * u * 0.5f, nz + uz * u * 0.5f)); }
        m.net(MOON, false, 3);
    }
    /** One that tumbles through the air. */
    private static void loose(MagicMesh m, float x, float y, float z, float s, float spin, int i) { if (s < 0.02f) return; float a = spin + i * 1.9f, b = spin * 0.63f + i, c = cos(a), d = sin(a), e = cos(b), f = sin(b); petal(m, x, y, z, c * e, f, d * e, -c * f, e, -d * f, s, rnd(i, 11)); }
    /** A whole blossom that looks along n: five petals, gold in the middle; {@code open} 0 a bud .. 1 flat. */
    private static void blossom(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float r, float open, float spin, float left) {
        if (r * left < 0.03f) return; r *= left; axes(nx, ny, nz); float ax = F[0], ay = F[1], az = F[2], bx = F[3], by = F[4], bz = F[5], cx = F[6], cy = F[7], cz = F[8], g = 0.25f + 1.15f * open, co = cos(g), si = sin(g);
        for (int i = 0; i < 5; i++) { float a = spin + i * TAU / 5, c = cos(a), d = sin(a), ox = bx * c + cx * d, oy = by * c + cy * d, oz = bz * c + cz * d; petal(m, x, y, z, ox * si + ax * co, oy * si + ay * co, oz * si + az * co, ax * si - ox * co, ay * si - oy * co, az * si - oz * co, r, 0.35f + 0.12f * (i % 2)); }
        if (r > 0.24f) for (int i = 0, n = m.some(6, 3); i < n; i++) { float a = spin + 0.6f + i * TAU / n, c = cos(a) * 0.35f, d = sin(a) * 0.35f; point3(m, x, y, z, (ax + bx * c + cx * d) * r * 0.42f, (ay + by * c + cy * d) * r * 0.42f, (az + bz * c + cz * d) * r * 0.42f, r * 0.035f, r * 0.02f, 0.85f, 1, 3, 0, DEEP, GOLD, 1); }
    }
    /** The pink wind the petals ride on, through X, Y, Z, W. */
    private static void wind(MagicMesh m, int n, float left) { for (int i = 0; i < n; i++) m.point(X[i], Y[i], Z[i], W[i], alpha(blend(PINK, PALE, 0.5f), left * 0.55f * sin(PI * (0.04f + 0.92f * i / (n - 1f))))); m.ribbon(SOFT, false, 0, 0.5f); }

    /** Razor Petal Stream: petals pour out of the page, braid into a lance and fly; they close round the target in a cutting ball, then the wind goes out of them and they drift down. */
    @Override public void cast(MagicMesh m, float t, float dur, float L, float p, int kind) {
        float arrive = 0.42f * dur, go = clamp(t / arrive), h = clamp((t - arrive) / (dur - arrive)), x = L * go * (0.6f + 0.4f * go), whirl = clamp(h / 0.42f), fall = clamp((h - 0.40f) / 0.60f), foot = -0.95f * p; int n = m.some(140, 40);
        if (h < 0.35f) for (int k = 0; k < 3; k++) { int c = Math.max(10, m.some(22, 10)); float tail = h > 0 ? L * smooth(h * 3) : Math.max(0, x - 4.2f * p), run = x - tail; for (int i = 0; i < c; i++) { float f = i / (c - 1f), at = tail + run * f, a = at * 1.3f / p - t * 0.5f + k * TAU / 3, q = p * 0.30f * (1 - 0.8f * f * f) * smooth(at / p); X[i] = at; Y[i] = cos(a) * q; Z[i] = sin(a) * q; W[i] = 0.11f * p * (0.4f + 0.6f * f); } wind(m, c, 1 - h * 2.8f); }
        for (int i = 0; i < n; i++) {
            float lag = i / (float) n, s = p * (0.19f + 0.09f * rnd(i, 1)), a = i * 2.4f; boolean strike = i % 3 != 0;
            if (h <= 0) { float at = x - lag * lag * 4.2f * p; if (at < 0) continue; float b = at * 1.3f / p - t * 0.5f + (i % 3) * TAU / 3, q = p * (0.06f + 0.34f * smooth(lag * 2.2f) * (0.7f + 0.5f * rnd(i, 2))) * smooth(at / p); if (lag < 0.35f) petal(m, at, cos(b) * q, sin(b) * q, 0.95f, -0.30f * cos(b), -0.30f * sin(b), 0.30f, cos(b), sin(b), s * smooth(go * 6), rnd(i, 3)); else loose(m, at, cos(b) * q, sin(b) * q, s * (1 - 0.4f * lag), t * 0.5f, i); }
            else if (strike) { float in = smooth(h * 7 - lag * 1.2f), b = a + t * 0.55f * (1 - 0.6f * fall), u = 1 - 2 * (i + 0.5f) / n, w = (float) Math.sqrt(1 - u * u), q = p * (0.95f + 0.12f * sin(i + t * 0.3f) + 1.1f * ease(fall) * rnd(i, 4)), y = Math.max(foot + 0.03f * p, u * p * 1.05f - 2.0f * p * fall * fall * (0.5f + rnd(i, 5))); float gone = 1 - smooth((h - 0.80f) / 0.20f); if (in > 0.1f) { if (fall <= 0) petal(m, L + cos(b) * w * q, y, sin(b) * w * q, -sin(b), 0.15f, cos(b), cos(b) * w, u, sin(b) * w, s * 1.15f * in, rnd(i, 3)); else loose(m, L + cos(b) * w * q, y, sin(b) * w * q, s * 1.15f * gone, t * 0.3f, i); } }
            else { float at = L * rnd(i, 6), age = h; loose(m, at, Math.max(foot, p * (0.3f * sin(a) - 1.4f * age * age)), p * (0.35f + 0.6f * age) * cos(a), s * (1 - smooth(age * 1.3f)), t * 0.3f, i); }
        }
        if (h <= 0) blossom(m, x + 0.05f * p, 0, 0, 1, 0, 0, 0.42f * p * smooth(go * 4), 0.35f + 0.3f * go, t * 0.6f, 1);
        else { m.light(L, 0, 0, 0.9f * p, PINK, clamp(1 - h * 5)); for (int i = 0, k = m.some(6, 3); i < k; i++) { float a = i * TAU / k + 0.10f * t, g = smooth((h - 0.06f * i) * 6), y = p * (0.8f - 0.3f * i) - 0.9f * p * fall * fall; blossom(m, L + cos(a) * 0.95f * p, y, sin(a) * 0.95f * p, cos(a), 0.4f, sin(a), 0.30f * p, g, t * 0.1f + i, g * (1 - smooth((h - 0.75f) / 0.25f))); } }
    }

    /** A tree in full bloom, {@code g} 0..1 grown: a bent trunk that forks, and clouds of blossom. */
    private static void tree(MagicMesh m, float x, float z, float s, float g, float t, int seed) {
        if (g < 0.05f) return; float lean = seed * 2.4f, lx = cos(lean) * 0.35f * s, lz = sin(lean) * 0.35f * s; int n = 6;
        for (int b = 0; b < 3; b++) { float a = lean + b * TAU / 3 + 0.4f, bx = cos(a) * 0.75f * s, bz = sin(a) * 0.75f * s, top = s * (2.2f + 0.35f * rnd(seed, b)) * g; for (int i = 0; i < n; i++) { float f = i / (n - 1f), k = b == 0 ? f : 0.42f + 0.58f * f, o = smooth((k - 0.40f) / 0.6f); X[i] = x + lx * sin(k * 3) + bx * o * g; Z[i] = z + lz * sin(k * 3) + bz * o * g; Y[i] = -0.03f + top * k; W[i] = s * g * (0.17f - 0.13f * k) * (b == 0 && i == 0 ? 1.4f : 1); } stem(m, n, 5, BARKD, BARK, 0, 0, t); }
        dye(0xFFD24880, 0xFFFFC8DC, PALE); float o = smooth((g - 0.55f) / 0.45f); if (o > 0.05f) for (int b = 0; b < 4; b++) { float a = lean + b * TAU / 3 + 0.4f, q = b == 3 ? 0 : 0.72f, y = b == 3 ? 2.75f : 2.25f + 0.35f * rnd(seed, b); glob(m, x + (lx * 0.14f / s + cos(a) * q) * s, s * y * g + 0.03f * s * sin(t * 0.09f + b), z + (lz * 0.14f / s + sin(a) * q) * s, 0.2f, 1, 0.1f, s * (0.62f + 0.12f * rnd(seed, b + 4)) * o, -0.25f, t * 0.12f, seed * 3 + b, 7, 1); }
        for (int i = 0, k = m.some(22, 2); i < k && o > 0.3f; i++) { int b = i % 4; float a = lean + b * TAU / 3 + 0.4f, q = b == 3 ? 0 : 0.72f, y = b == 3 ? 2.75f : 2.25f + 0.35f * rnd(seed, b), rad = s * (0.64f + 0.12f * rnd(seed, b + 4)) * o, u = 0.95f - 1.35f * rnd(i, seed + 2), w = (float) Math.sqrt(1 - u * u), c = i * 2.4f, dx = cos(c) * w, dz = sin(c) * w, px = x + (lx * 0.14f / s + cos(a) * q) * s + dx * rad, py = s * y * g + u * rad, pz = z + (lz * 0.14f / s + sin(a) * q) * s + dz * rad; if (i % 6 == 0) blossom(m, px, py, pz, dx, u, dz, 0.23f * s, 0.75f, i, o); else petal(m, px, py, pz, dx * 0.6f - 0.75f * sin(c), u * 0.6f + 0.25f, dz * 0.6f + 0.75f * cos(c), dx, u, dz, 0.27f * s * o, rnd(i, 3)); }      // blossoms and petals stand off its crown
    }

    /** Everlasting Sakura Grove: petals start to run round the rim like a low wall of wind; in a wide circle trees shoot up and bloom at once, and it snows petals until they let go. */
    @Override public void zone(MagicMesh m, float t, float dur, float r) {
        float over = clamp((t - dur + 9) / 9), left = 1 - smooth(over), in = smooth(t / 7), s = 0.42f + 0.15f * r; if (left < 0.03f) return; int n = m.some(r > 2.4f ? 84 : 80, 22);
        for (int k = 0; k < 4; k++) { int c = Math.max(10, m.some(20, 10)); for (int i = 0; i < c; i++) { float f = i / (c - 1f), a = k * TAU / 4 + t * 0.10f + f * 1.9f, q = r * (0.96f + 0.05f * sin(f * 5 + k)); X[i] = cos(a) * q; Z[i] = sin(a) * q; Y[i] = s * (0.20f + 0.75f * f + 0.08f * sin(f * 9 + t * 0.2f)); W[i] = s * 0.20f; } wind(m, c, in * left); }
        for (int i = 0; i < n; i++) { float lift = rnd(i, 1), a = i * 2.4f + t * (0.10f + 0.05f * rnd(i, 2)), q = r * (0.97f + 0.09f * sin(i * 1.7f + t * 0.1f)) * (1 - 0.10f * lift), y = s * (0.10f + 1.05f * lift * lift + 0.10f * sin(t * 0.25f + i)); loose(m, cos(a) * q, y, sin(a) * q, s * (0.20f + 0.09f * rnd(i, 3)) * in * left, t * 0.22f, i); }
        if (r > 2.4f) for (int i = 0, k = Math.min(m.some(4, 2), 2 + (int) (r / 2.2f)); i < k; i++) { float a = i * TAU / k + 0.6f; tree(m, cos(a) * r * 0.80f, sin(a) * r * 0.80f, s * 0.88f, ease((t - 3 - 1.5f * i) / 11) * left, t, i + 1); }
        for (int i = 0, k = m.some(30, 9); i < k; i++) { float f = frac(t * 0.013f + rnd(i, 5)), a = i * 2.4f + 1.6f * f, q = r * (float) Math.sqrt((i + 0.5f) / k) * 0.95f, lie = smooth((f - 0.75f) / 0.05f); if (lie > 0) petal(m, cos(a) * q, 0.04f, sin(a) * q, cos(i), 0, sin(i), 0, 1, 0, 0.21f * s * (1 - smooth((f - 0.92f) / 0.08f)) * in * left, rnd(i, 6)); else loose(m, cos(a) * q, s * 2.6f * (1 - f / 0.75f) + 0.05f, sin(a) * q, 0.21f * s * smooth(f * 7) * smooth((t - 8) / 8) * left, t * 0.17f, i); }
    }

    /** Full bloom: one great blossom opens round the body from below, shakes, and its petals come loose; all the small ones it held fly out as blades and rain down. */
    @Override public void burst(MagicMesh m, float t, float dur, float p) {
        float h = clamp(t / dur), open = ease(h * 3.2f), off = clamp((h - 0.34f) / 0.66f), foot = -0.95f * p; m.light(0, 0, 0, 1.4f * p, PINK, clamp(1 - h * 4));
        for (int w = 0; w < 2; w++) for (int i = 0; i < 5; i++) {                                // ten great petals, two rounds
            float a = i * TAU / 5 + w * TAU / 10 + 0.5f * h, c = cos(a), d = sin(a), g = 0.15f + (w == 0 ? 1.05f : 0.65f) * open + 0.35f * off, co = cos(g), si = sin(g), size = p * (w == 0 ? 2.0f : 1.55f) * smooth(h * 8) * (1 - smooth((off - 0.45f) / 0.55f)), out = p * (0.15f + 1.6f * ease(off) * (0.7f + 0.4f * rnd(i, w))), y = foot + 0.05f * p + p * (1.0f * off - 1.3f * off * off) * (0.7f + 0.6f * rnd(i, w + 3)), roll = off * (rnd(i, w + 6) - 0.5f) * 3;
            float nx = -c * co, ny = si, nz = -d * co, sx = d, sz = -c, cr = cos(roll), sr = sin(roll); if (size > 0.05f) great(m, c * out, y, d * out, c * si, co, d * si, nx * cr + sx * sr, ny * cr, nz * cr + sz * sr, size, w);
        }
        for (int i = 0, n = m.some(150, 40); i < n; i++) { float g = clamp((h - 0.10f - 0.10f * rnd(i, 2)) / 0.85f); if (g <= 0) continue; float u = way(i, n, 1), b = i * 2.39996f + 1.4f * ease(g), w = (float) Math.sqrt(1 - u * u), v = p * (0.4f + 2.2f * ease(g * 1.7f) * (0.55f + 0.55f * rnd(i, 1))), y = Math.max(foot + 0.03f * p, u * v * 0.75f + 0.5f * p * g - 2.1f * p * g * g), s = p * (0.20f + 0.08f * rnd(i, 3)) * smooth(g * 9) * (1 - smooth((g - 0.80f) / 0.20f)); if (g < 0.25f) petal(m, cos(b) * w * v, y, sin(b) * w * v, cos(b) * w, u, sin(b) * w, -sin(b), 0.3f, cos(b), s, rnd(i, 4)); else loose(m, cos(b) * w * v, y, sin(b) * w * v, s, t * 0.35f, i); }
        for (int k = 0; k < 3; k++) { int c = Math.max(10, m.some(20, 10)); for (int i = 0; i < c; i++) { float f = i / (c - 1f), a = k * TAU / 3 + t * 0.22f + f * 3.4f, q = p * (0.75f + 1.1f * ease(h * 1.5f)) * (0.8f + 0.3f * f); X[i] = cos(a) * q; Z[i] = sin(a) * q; Y[i] = foot + p * (0.2f + 1.9f * f); W[i] = 0.16f * p; } wind(m, c, smooth(h * 6) * (1 - smooth((h - 0.35f) / 0.4f))); }
    }
    /** A great petal with veins: 24 faces. */
    private static void great(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float nx, float ny, float nz, float s, int w) {
        float ux = ny * dz - nz * dy, uy = nz * dx - nx * dz, uz = nx * dy - ny * dx; int rows = m.some(6, 3);
        for (int v = 0; v <= rows; v++) for (int u = -2; u <= 2; u++) { float f = v / (float) rows, e = u / 2f, wide = s * 0.46f * (float) Math.pow(sin(PI * (0.06f + 0.74f * f)), 0.9f), al = s * (f - (v == rows && u == 0 ? 0.15f : 0) + 0.02f * (1 - e * e)), up = s * (0.16f * e * e * f + 0.16f * f * f + (u % 2 == 0 ? 0 : 0.012f)); int light = blend(PINK, PALE, 0.25f + 0.6f * f); m.node(x + dx * al + ux * wide * e + nx * up, y + dy * al + uy * wide * e + ny * up, z + dz * al + uz * wide * e + nz * up, 0.4f, 0.4f, shade(blend(DEEP, light, 0.15f + 0.65f * f), light, nx - ux * e * 0.7f, ny - uy * e * 0.7f, nz - uz * e * 0.7f)); } m.net(MOON, false, 5);
    }
}
