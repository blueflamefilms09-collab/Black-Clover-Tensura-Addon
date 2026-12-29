package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSoft.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Sand Magic, after Alecdora Sandler: sand packed as hard as stone, in the shape of armoured guards, and flat tongues of it that curl through the air. All of it crumbles in the end. */
final class SandFlow implements FlowTrio {
    private static final int DARK = 0xFF80562A, SAND = 0xFFC08D4C, PALE = 0xFFF2D096, SHADE = 0xFFA87C46, DUST = 0xFFEBCB96;
    private static final int RINGS = 11;

    /** A flat tongue of sand through the first n points of X, Y, Z: a band with a ridge, W its half width, standing across (sx, sy, sz). 2 faces a step. */
    private static void tongue(MagicMesh m, int n, float sx, float sy, float sz, int seed) {
        for (int i = 0; i < n; i++) {
            int a = Math.max(0, i - 1), b = Math.min(n - 1, i + 1); float dx = X[b] - X[a], dy = Y[b] - Y[a], dz = Z[b] - Z[a], nx = dy * sz - dz * sy, ny = dz * sx - dx * sz, nz = dx * sy - dy * sx, l = Math.max(1e-5f, len(nx, ny, nz)); if (ny < 0) l = -l; nx /= l; ny /= l; nz /= l;
            float torn = 1 + 0.35f * (rnd(i * 3 + seed, 5) - 0.5f);
            for (int k = -1; k <= 1; k++) { float w = W[i] * k * (k == 0 ? 0 : torn), up = k == 0 ? 0.30f * W[i] : 0; m.node(X[i] + sx * w + nx * up, Y[i] + sy * w + ny * up, Z[i] + sz * w + nz * up, 0.4f, 0.4f, blend(shade(DARK, PALE, nx + sx * k * 0.6f, ny * 0.8f + sy * k * 0.6f, nz + sz * k * 0.6f), SAND, 0.35f * rnd(i * 7 + k + seed, 2))); }
        }
        m.net(MOON, false, 3);
    }

    /** Clods and grains: small cubes that tumble. */
    private static void clod(MagicMesh m, float x, float y, float z, float s, float turn, float left) {
        float c = cos(turn) * s, d = sin(turn) * s; box(m, x, y, z, c, 0.3f * d, d, -0.3f * d, s, 0.2f * c, -d, 0, c, DARK, PALE, left);
    }

    /** A plate bent round a limb: from x, y, z along f by {@code lon}, eight-sided, half as wide as (w0, d0) there and (w1, d1) at its end, with a lid on both ends. About 6 faces. */
    private static void lame(MagicMesh m, float x, float y, float z, float fx, float fy, float fz, float sx, float sy, float sz, float nx, float ny, float nz, float lon, float w0, float d0, float w1, float d1, int dark, int light) {
        for (int k = 0; k < 8; k++) {
            float a = (k + 0.5f) * TAU / 8, a0 = k * TAU / 8 + TAU / 16 - TAU / 16, b0 = a0 + TAU / 8, u = cos(a), v = sin(a), gx = sx * u / w0 + nx * v / d0, gy = sy * u / w0 + ny * v / d0, gz = sz * u / w0 + nz * v / d0, l = Math.max(1e-5f, len(gx, gy, gz)); gx /= l; gy /= l; gz /= l;
            if (gx * (m.eye(0) - x - gx * d0) + gy * (m.eye(1) - y - gy * d0) + gz * (m.eye(2) - z - gz * d0) <= 0) continue;
            int c = shade(dark, light, gx, gy, gz), e = blend(c, DARK, 0.28f); float c0 = cos(a0), s0 = sin(a0), c1 = cos(b0), s1 = sin(b0);
            m.node(x + sx * c0 * w0 + nx * s0 * d0, y + sy * c0 * w0 + ny * s0 * d0, z + sz * c0 * w0 + nz * s0 * d0, 0.4f, 0.4f, e); m.node(x + sx * c1 * w0 + nx * s1 * d0, y + sy * c1 * w0 + ny * s1 * d0, z + sz * c1 * w0 + nz * s1 * d0, 0.4f, 0.4f, e);
            m.node(x + fx * lon + sx * c0 * w1 + nx * s0 * d1, y + fy * lon + sy * c0 * w1 + ny * s0 * d1, z + fz * lon + sz * c0 * w1 + nz * s0 * d1, 0.4f, 0.4f, c); m.node(x + fx * lon + sx * c1 * w1 + nx * s1 * d1, y + fy * lon + sy * c1 * w1 + ny * s1 * d1, z + fz * lon + sz * c1 * w1 + nz * s1 * d1, 0.4f, 0.4f, c); m.net(MOON, false, 2);
        }
        for (int e = 0; e < 2; e++) {
            float o = e == 0 ? 0 : lon, w = e == 0 ? w0 : w1, d = e == 0 ? d0 : d1, q = e == 0 ? -1 : 1, cx = x + fx * o, cy = y + fy * o, cz = z + fz * o; if (q * (fx * (m.eye(0) - cx) + fy * (m.eye(1) - cy) + fz * (m.eye(2) - cz)) <= 0) continue;
            int c = shade(dark, light, fx * q, fy * q, fz * q); for (int row = 0; row < 2; row++) for (int k = 0; k < 4; k++) { float a = (row == 0 ? k : 7 - k) * TAU / 8; m.node(cx + sx * cos(a) * w + nx * sin(a) * d, cy + sy * cos(a) * w + ny * sin(a) * d, cz + sz * cos(a) * w + nz * sin(a) * d, 0.4f, 0.4f, c); } m.net(MOON, false, 4);
        }
    }

    /** The gauntlet of a sand guard: f = where its fingers point, n = where its palm looks, both of length 1; {@code curl} 0 open .. 1 a fist. The wrist is at x, y, z. About 110 faces. */
    private static void gauntlet(MagicMesh m, float x, float y, float z, float fx, float fy, float fz, float nx, float ny, float nz, float s, float curl, int thumb) {
        float sx = ny * fz - nz * fy, sy = nz * fx - nx * fz, sz = nx * fy - ny * fx; int warm = 0xFFD9AE70, deep = 0xFF6B4520;
        lame(m, x, y, z, fx, fy, fz, sx, sy, sz, nx, ny, nz, s, 0.40f * s, 0.23f * s, 0.55f * s, 0.21f * s, DARK, warm);          // the hand
        lame(m, x + (fx * 0.30f - nx * 0.10f) * s, y + (fy * 0.30f - ny * 0.10f) * s, z + (fz * 0.30f - nz * 0.10f) * s, fx, fy, fz, sx, sy, sz, nx, ny, nz, 0.62f * s, 0.46f * s, 0.20f * s, 0.57f * s, 0.17f * s, DARK, PALE);      // the plate on its back
        for (int i = 0; i < 4; i++) {                                                                                        // fingers in three plates each
            float o = (-0.40f + 0.267f * i) * s, bx = x + fx * s * 0.97f + sx * o, by = y + fy * s * 0.97f + sy * o, bz = z + fz * s * 0.97f + sz * o, lon = s * (i == 0 || i == 3 ? 0.29f : 0.34f), out = (i - 1.5f) * 0.09f * (1 - curl);
            for (int k = 0; k < 3; k++) {
                float a = curl * (0.75f + 1.05f * k) + 0.10f * k, c = cos(a), d = sin(a), ux = fx * c + nx * d + sx * out, uy = fy * c + ny * d + sy * out, uz = fz * c + nz * d + sz * out, vx = nx * c - fx * d, vy = ny * c - fy * d, vz = nz * c - fz * d, w = s * (0.128f - 0.012f * k);
                lame(m, bx, by, bz, ux, uy, uz, sx, sy, sz, vx, vy, vz, lon * 1.04f, w, w * 1.1f, w * (k == 2 ? 0.55f : 0.90f), w * (k == 2 ? 0.55f : 0.95f), DARK, k % 2 == 0 ? PALE : warm); bx += ux * lon; by += uy * lon; bz += uz * lon;
            }
        }
        float bx = x + (fx * 0.12f + sx * 0.36f * thumb + nx * 0.06f) * s, by = y + (fy * 0.12f + sy * 0.36f * thumb + ny * 0.06f) * s, bz = z + (fz * 0.12f + sz * 0.36f * thumb + nz * 0.06f) * s;
        for (int k = 0; k < 3; k++) {
            float g = thumb * (0.95f - 0.42f * k), ux = sx * g + fx * 0.75f + nx * (0.15f + curl * 0.5f * k), uy = sy * g + fy * 0.75f + ny * (0.15f + curl * 0.5f * k), uz = sz * g + fz * 0.75f + nz * (0.15f + curl * 0.5f * k), l = len(ux, uy, uz), q = 0.30f * s, w = s * (0.165f - 0.022f * k); ux /= l; uy /= l; uz /= l;
            float vx = uy * nz - uz * ny, vy = uz * nx - ux * nz, vz = ux * ny - uy * nx, o = Math.max(1e-4f, len(vx, vy, vz)); vx /= o; vy /= o; vz /= o;
            lame(m, bx, by, bz, ux, uy, uz, vx, vy, vz, vy * uz - vz * uy, vz * ux - vx * uz, vx * uy - vy * ux, q * 1.05f, w, w, w * (k == 2 ? 0.55f : 0.9f), w * (k == 2 ? 0.55f : 0.9f), DARK, k % 2 == 0 ? PALE : warm); bx += ux * q; by += uy * q; bz += uz * q;
        }
        for (int k = 0; k < 5; k++) { float back = (0.02f + 0.27f * k) * s, w = (0.47f + 0.07f * k) * s, d = (0.33f + 0.065f * k) * s; lame(m, x - fx * back, y - fy * back, z - fz * back, -fx, -fy, -fz, sx, sy, sz, nx, ny, nz, 0.25f * s, w, d, w * 1.16f, d * 1.16f, k % 2 == 0 ? DARK : deep, k % 2 == 0 ? PALE : warm); }       // the lames of the arm, each over the next
    }

    /** Sand Spear: a spear of packed sand with two tongues wound round it, on a stream that runs back to the hand; it breaks on the target and pours down. */
    @Override public void cast(MagicMesh m, float t, float dur, float L, float p, int kind) {
        float arrive = 0.45f * dur, go = clamp(t / arrive), h = clamp((t - arrive) / (dur - arrive)), x = L * go, l = Math.min(2.3f * p, 0.8f * L) * ease(t / 2.5f), turn = t * 0.45f;
        if (h < 0.22f) {
            float k = 1 - smooth(h / 0.22f), w = 0.31f * p; point3(m, x - l, 0, 0, l, 0, 0, w * (0.5f + 0.5f * k), 0.10f * p, 0.70f, 1, 6, turn, DARK, PALE, 1);
            point3(m, x - l * 0.52f, 0, 0, -l * 0.42f, 0, 0, w * 1.15f, w * 0.9f, 0.3f, 1, 6, turn + 0.5f, DARK, 0xFFDDB57A, 1);
            for (int c = 0; c < 2; c++) { for (int i = 0; i < 14; i++) { float f = i / 13f, a = turn * 1.6f + f * 7 + c * PI, q = w * (1.7f + 0.5f * (1 - f)) * (0.35f + 0.65f * sin(PI * Math.min(1, f + 0.12f))); X[i] = x - l * (1.25f - 1.1f * f); Y[i] = cos(a) * q; Z[i] = sin(a) * q; W[i] = p * 0.17f * sin(PI * clamp(0.06f + f * 0.9f)); } tongue(m, 14, 1, 0, 0, c * 40); }
        }
        float back = Math.min(x, 3.6f * p), thin = 1 - smooth(h * 2.2f);                                                        // the stream behind it
        if (thin > 0.05f && back > 0.3f) for (int c = 0, n = m.some(3, 2); c < n; c++) {
            for (int i = 0; i < 12; i++) { float f = i / 11f, a = t * 0.3f + f * 4 + c * 2.1f, q = p * 0.24f * (1 - 0.5f * f); X[i] = x - back + (back - 0.5f * l) * f; Y[i] = cos(a) * q - 0.10f * p * (1 - f); Z[i] = sin(a) * q; W[i] = p * (0.03f + 0.19f * f) * thin; } tongue(m, 12, 0, cos(c * 2.1f + t * 0.1f), sin(c * 2.1f + t * 0.1f), c * 17);
        }
        for (int i = 0, n = m.some(18, 7); i < n; i++) { float f = (i + 0.5f) / n, a = (t - arrive * f - 1) / 9; if (a <= 0 || a >= 1) continue; clod(m, L * f, (rnd(i, 1) - 0.5f) * 0.7f * p - 1.3f * a * a, (rnd(i, 2) - 0.5f) * 0.7f * p, p * 0.045f * (1 - a * 0.6f), i + a * 6, 1); }
        for (int i = 0, n = m.some(5, 2); i < n; i++) { float f = (i + 0.5f) / n, a = (t - arrive * f - 1.5f) / 8; if (a > 0 && a < 1) puff(m, L * f, -0.1f * p, (rnd(i, 8) - 0.5f) * 0.4f * p, p * (0.22f + 0.30f * a), SHADE, DUST, 0.5f * (1 - a), i, t); }
        if (h <= 0) return;
        for (int i = 0, n = m.some(9, 6); i < n; i++) {                                                                       // it splashes back in tongues that fall
            float a = i * TAU / n + 0.3f, g = ease(h * 2.4f), end = 1 - smooth((h - 0.45f) / 0.5f), far = p * (0.9f + 0.4f * rnd(i, 3)); if (end < 0.05f) break;
            for (int j = 0; j < 7; j++) { float f = j / 6f, q = far * g * f; X[j] = L - 0.10f * p - 0.42f * p * sin(f * 2.4f) * g; Y[j] = cos(a) * q - 1.5f * p * h * h * f; Z[j] = sin(a) * q; W[j] = p * 0.17f * end * (1 - 0.85f * f * f); } tongue(m, 7, 0, -sin(a), cos(a), i * 11);
        }
        for (int i = 0, n = m.some(20, 8); i < n; i++) { float d = p * (0.5f + 0.9f * rnd(i, 7)) * ease(h * 1.6f); clod(m, L - 0.2f * p + way(i, n, 0) * d * 0.6f, way(i, n, 1) * d - 1.9f * p * h * h, way(i, n, 2) * d, p * 0.08f * (1 - 0.8f * h) * (0.6f + rnd(i, 9)), i + h * 8, 1); }
        for (int i = 0, n = m.some(7, 4); i < n; i++) { float a = i * 2.4f, d = p * (0.25f + 0.65f * ease(h * 1.5f)); puff(m, L - 0.15f * p, cos(a) * d - 0.2f * p * h, sin(a) * d, p * (0.35f + 0.45f * ease(h)), SHADE, DUST, 0.75f * (1 - smooth((h - 0.15f) / 0.85f)), i + 20, t); }
    }

    /** The whirl from the side: a sunken middle, three arms with a steep face each, a high rim. {@code f} 0 the middle .. 1 the radius. */
    private static float dune(float f, float a, float t, float s) {
        float rim = smooth(f / 0.80f) * (1 - smooth((f - 0.80f) / 0.32f)), arm = frac((a * 3 + f * 9 - t * 0.17f) / TAU); arm = arm < 0.78f ? arm / 0.78f : (1 - arm) / 0.22f;
        return s * (0.40f * rim * (0.85f + 0.15f * sin(a * 2 + 1)) + 0.34f * arm * arm * smooth(f * 3.2f) * (1 - smooth((f - 0.72f) / 0.38f)));
    }

    /** Sandstorm: the ground becomes a whirl of sand with three arms and a high rim, and tongues of sand tear loose and race round over it. In the end it sinks away. */
    @Override public void zone(MagicMesh m, float t, float dur, float r) {
        float in = ease(t / 9), left = 1 - smooth((t - dur + 9) / 8), s = 0.42f + 0.15f * r, up = in * left; if (left <= 0) return; int n = m.some(48, 18);
        for (int j = 0; j <= RINGS; j++) for (int i = 0; i <= n; i++) {
            float f = j / (float) RINGS * 1.10f, a = i % n * TAU / n, q = r * f * (f > 1.05f ? 1 + 0.05f * sin(a * 5 + t * 0.05f) + 0.06f * rnd(i % n, 9) : 1) * (0.3f + 0.7f * in), y = dune(f, a, t, s), dq = (dune(f + 0.04f, a, t, s) - y) / (0.04f * r), da = (dune(f, a + 0.08f, t, s) - y) / (0.08f * Math.max(0.15f, f) * r), c = cos(a), d = sin(a), nx = -dq * c + da * d, nz = -dq * d - da * c, l = len(nx, 1, nz);
            m.node(c * q, 0.05f + y * up - 0.35f * (1 - left) - (j == RINGS ? 0.04f : 0), d * q, 0.4f, 0.4f, blend(shade(DARK, PALE, 1.9f * nx / l, 1.7f / l - 0.75f, 1.9f * nz / l), SAND, 0.30f * rnd(i % n * 13 + j * 31, 4)));
        }
        m.net(MOON, false, n + 1);
        for (int i = 0, k = m.some(8, 5); i < k; i++) {                                                                       // tongues that tear loose from the rim, race round and climb
            float g = ease((t - 2 - i) / 7) * left, a0 = i * TAU / k + t * (0.13f + 0.02f * rnd(i, 1)), high = s * (0.9f + 1.7f * rnd(i, 2)); if (g < 0.05f) continue;
            for (int j = 0; j < 18; j++) { float f = j / 17f, a = a0 + f * 1.75f, w = r * (0.98f - 0.16f * f + 0.05f * sin(f * 6 + i)); X[j] = cos(a) * w; Y[j] = 0.20f * s + high * g * f * f * (1.6f - 0.6f * f) + 0.12f * s * sin(f * 7 + i - t * 0.1f); Z[j] = sin(a) * w; W[j] = s * 0.40f * g * (float) Math.pow(sin(PI * clamp(0.03f + 0.95f * f)), 0.7f) * (1.15f - 0.7f * f); } tongue(m, 18, 0, 1, 0, i * 23);
        }
        for (int i = 0, k = m.some(10, 5); i < k; i++) { float a = i * TAU / k + t * 0.05f, g = 0.5f + 0.5f * rnd(i, 6); puff(m, cos(a) * r * 1.02f, s * (0.35f + 0.5f * g), sin(a) * r * 1.02f, s * (0.75f + 0.5f * g) * up, SHADE, DUST, 0.55f * up, i, t); }
        for (int i = 0, k = m.some(26, 9); i < k; i++) { float f = frac(t * 0.018f + rnd(i, 7)), a = i * 2.4f + t * 0.12f, q = r * (0.45f + 0.6f * rnd(i, 8)); clod(m, cos(a) * q, s * (0.2f + 2.7f * f), sin(a) * q, 0.055f * s * sin(PI * f) * left + 0.001f, i + t * 0.2f, 1); }
    }

    /** The guard's grip: two armoured hands of sand rise out of the ground, clap shut, press everything between them into a block, and fall apart. */
    @Override public void burst(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), rise = ease(e / 0.22f), shut = (float) Math.pow(clamp((e - 0.16f) / 0.16f), 2), h = clamp((e - 0.32f) / 0.68f), fall = smooth((h - 0.45f) / 0.55f), foot = -0.95f * p, s = 0.86f * p, y = foot - 2.3f * p + 2.95f * p * rise - 3.2f * p * fall * fall;
        if (fall < 0.98f) for (int side = -1; side <= 1; side += 2) { float open = 0.42f * (1 - shut), z = side * p * (0.46f + 1.15f * (1 - shut) + 0.25f * fall), c = cos(open), d = sin(open) * side; gauntlet(m, 0, y, z, 0, c, d, 0, d, -side * c, s, 0.08f + 0.42f * shut, side); }
        if (h > 0) {                                                                                                          // the packed block between the palms
            float b = p * 0.34f * (1 - 0.15f * fall); if (fall < 0.6f) box(m, 0, y + 0.60f * p, 0, b * 1.25f, 0, 0, 0, b * 1.35f, 0, 0, 0, b, DARK, PALE, 1);
            for (int i = 0, n = m.some(12, 7); i < n; i++) { float a = i * TAU / n + 0.2f, d = p * (0.6f + 1.7f * ease(h * 1.4f)); puff(m, cos(a) * d, foot + 0.35f * p, sin(a) * d, p * (0.40f + 0.40f * ease(h)), SHADE, DUST, 0.75f * (1 - smooth((h - 0.2f) / 0.75f)), i, t); }
            for (int i = 0, n = m.some(26, 10); i < n; i++) { float a = i * 2.4f, v = 0.4f + rnd(i, 8), q = p * (0.4f + 1.3f * v * ease(h)), w = foot + p * (1.3f + 2.4f * v * h - 5.2f * h * h); if (w > foot) clod(m, cos(a) * q, w, sin(a) * q, p * 0.075f * (0.5f + rnd(i, 3)), i + h * 9, 1); }
        }
        float heap = ease(e / 0.25f) * (1 - smooth((e - 0.85f) / 0.15f)); int n = m.some(20, 10);                             // the sand they come out of, and fall back into
        for (int j = 0; j <= 4; j++) for (int i = 0; i <= n; i++) { float f = j / 4f, a = i % n * TAU / n, q = 1.75f * p * f * (0.4f + 0.6f * heap) * (1 + 0.12f * sin(a * 5 + 1)), hi = p * (0.16f + 0.30f * fall) * heap * (1 - f * f) * (0.8f + 0.4f * rnd(i % n + j * 40, 5)); m.node(cos(a) * q, foot + 0.05f * p + hi - 0.12f * p * (1 - heap) - (j == 4 ? 0.05f * p : 0), sin(a) * q, 0.4f, 0.4f, blend(shade(DARK, PALE, cos(a) * f * 0.8f, 0.7f, sin(a) * f * 0.8f), SAND, 0.6f * rnd(i % n * 7 + j, 6))); }
        m.net(MOON, false, n + 1);
        if (e < 0.4f) for (int i = 0, k = m.some(12, 5); i < k; i++) { float f = frac(t * 0.09f + rnd(i, 4)), side = i % 2 * 2 - 1; clod(m, (rnd(i, 5) - 0.5f) * 1.1f * p, mix(y + 0.2f * p, foot, f * f), side * p * (0.6f + 1.0f * (1 - shut)), 0.05f * p, i + t * 0.3f, 1); }
    }
}
