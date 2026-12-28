package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Solid things the flowing spells share: a stem, a star, an eye, a stone, a bolt. Firm faces with their own light and shade. No allocation per frame. Render thread only. */
public final class FlowParts {
    private FlowParts() {}
    public static final float TAU = 6.2831853f, PI = 3.1415927f;
    private static final float LX = 0.36f, LY = 0.86f, LZ = 0.36f;
    public static final float[] X = new float[40], Y = new float[40], Z = new float[40], W = new float[40];
    public static final float[] F = new float[9];

    public static int shade(int dark, int light, float nx, float ny, float nz) { return blend(dark, light, clamp(0.45f + 0.55f * (nx * LX + ny * LY + nz * LZ))) | 0xFF000000; }

    /** A round stem through the first {@code n} points of X, Y, Z with the half widths W; {@code glow} > 0 lets light run up in it. */
    public static void stem(MagicMesh m, int n, int sides, int dark, int light, int vein, float glow, float t) {
        float px = 0, py = 0, pz = 0;
        sides = m.some(sides, 3);
        for (int layer = 0; layer < 1; layer++) {
            px = 0.31f; py = 0.2f; pz = 0.93f;
            for (int i = 0; i < n; i++) {
                int a = Math.max(0, i - 1), b = Math.min(n - 1, i + 1);
                float dx = X[b] - X[a], dy = Y[b] - Y[a], dz = Z[b] - Z[a], l = Math.max(1e-5f, len(dx, dy, dz)); dx /= l; dy /= l; dz /= l;
                float k = px * dx + py * dy + pz * dz; px -= k * dx; py -= k * dy; pz -= k * dz; l = Math.max(1e-5f, len(px, py, pz)); px /= l; py /= l; pz /= l;
                float qx = dy * pz - dz * py, qy = dz * px - dx * pz, qz = dx * py - dy * px;
                for (int s = 0; s <= sides; s++) {
                    float g = TAU * s / sides, c = cos(g), e = sin(g), nx = px * c + qx * e, ny = py * c + qy * e, nz = pz * c + qz * e, r = W[i] * (layer == 0 ? 1 : 1.12f);
                    m.node(X[i] + nx * r, Y[i] + ny * r, Z[i] + nz * r, layer == 0 ? s / (float) sides : 1f * s / sides, layer == 0 ? i * 0.35f : i * 0.22f - t * 0.05f, layer == 0 ? shade(dark, light, nx, ny, nz) : alpha(vein, glow * (0.4f + 0.6f * i / (n - 1f))));
                }
            }
            m.net(MOON, false, sides + 1);
        }
        if (glow <= 0.02f) return;
        for (int i = 0; i < n; i++) { float ex = m.eye(0) - X[i], ey = m.eye(1) - Y[i], ez = m.eye(2) - Z[i], k = W[i] * 1.05f / Math.max(0.1f, len(ex, ey, ez)); m.point(X[i] + ex * k, Y[i] + ey * k, Z[i] + ez * k, W[i] * 0.8f, alpha(vein, glow * (0.4f + 0.6f * i / (n - 1f)))); }     // light that runs up inside it, on the side you see
        m.ribbon(FLAME, true, n * 0.18f, -t * 0.05f);
    }

    /** A thorn: a small three-sided spike from a point outward. */
    public static void thorn(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float half, int dark, int light) {
        axes(dx, dy, dz);
        for (int s = 0; s <= 3; s++) {
            float g = TAU * s / 3, c = cos(g), e = sin(g), nx = F[3] * c + F[6] * e, ny = F[4] * c + F[7] * e, nz = F[5] * c + F[8] * e;
            m.node(x + nx * half, y + ny * half, z + nz * half, 0, 0, shade(dark, light, nx, ny, nz));
            m.node(x + dx, y + dy, z + dz, 1, 1, light | 0xFF000000);
        }
        m.net(MOON, false, 2);
    }

    /** A five-pointed star with a raised middle on both sides: ten kites, each with a light and a dark half. */
    static void star(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float r, float spin, int dark, int light, int edge) {
        axes(nx, ny, nz);
        for (int side = -1; side <= 1; side += 2) for (int i = 0; i < 5; i++) {
            float a = spin + TAU * i / 5;
            m.node(x + F[0] * 0.34f * r * side, y + F[1] * 0.34f * r * side, z + F[2] * 0.34f * r * side, 0.5f, 0.5f, blend(light, 0xFFFFFFFF, 0.35f));
            at(m, x, y, z, a - TAU / 10, 0.46f * r, light);
            at(m, x, y, z, a + TAU / 10, 0.46f * r, dark);
            at(m, x, y, z, a, r, edge);
            m.net(MOON, false, 2);
        }
    }
    private static void at(MagicMesh m, float x, float y, float z, float a, float r, int c) { float u = sin(a) * r, v = cos(a) * r; m.node(x + F[3] * u + F[6] * v, y + F[4] * u + F[7] * v, z + F[5] * u + F[8] * v, 0.5f + 0.5f * sin(a), 0.5f + 0.5f * cos(a), c); }

    /** An eyeball that looks along a direction; {@code slit} 0 a thin line .. 1 wide open. */
    static void eye(MagicMesh m, float x, float y, float z, float r, float dx, float dy, float dz, float slit, int iris, int rim, float glow, float t, boolean small) {
        m.orb(MOON, false, x, y, z, r, 0, 0xFFF3E9DC, EVEN, small ? 8 : 18);
        axes(dx, dy, dz);
        int n = small ? 8 : 20;
        for (int pass = 0; pass < (small ? 1 : 2); pass++) {
            for (int q = 0; q < 6; q++) for (int s = 0; s <= n && !(small && (q == 0 || q == 3)); s++) {
                float a = TAU * s / n, c = cos(a), e = sin(a), w = 0.07f + 0.36f * slit, h = 0.8f, p = 1 / (float) Math.sqrt(c * c / (w * w) + e * e / (h * h));
                float k = q == 0 || small && q == 1 ? 0 : q == 1 ? p : q == 2 ? p * 1.04f + 0.02f : q == 3 ? mix(p, 1, 0.5f) : q == 4 ? 0.9f : 1f, g = k * 0.66f, up = cos(g) * r * (pass == 0 ? 1.045f : 1.06f), out = sin(g) * r * 1.045f;
                int col = pass == 0 ? q < 2 ? 0xFF0B0510 : q == 2 ? blend(iris, 0xFFFFF2B0, 0.7f) : q == 3 ? blend(iris, rim, 0.12f + 0.25f * (s % 2)) : q == 4 ? blend(iris, rim, 0.75f) : 0xFF1A0A16 : alpha(iris, q < 2 || q == 5 ? 0 : glow * (q == 4 ? 0.4f : 0.9f));
                m.node(x + F[0] * up + (F[3] * c + F[6] * e) * out, y + F[1] * up + (F[4] * c + F[7] * e) * out, z + F[2] * up + (F[5] * c + F[8] * e) * out, 3f * s / n, k * 0.4f - t * 0.01f, col);
            }
            m.net(pass == 0 ? MOON : STREAK, pass == 1, n + 1);
        }
        m.sprite(SPARK, true, x + F[0] * r * 1.09f + (F[3] * 0.25f + F[6] * 0.3f) * r, y + F[1] * r * 1.09f + (F[4] * 0.25f + F[7] * 0.3f) * r, z + F[2] * r * 1.09f + (F[5] * 0.25f + F[8] * 0.3f) * r, 0.32f * r, 0, 0xF0FFFFFF);
    }

    /** A block of stone that turns. */
    public static void stone(MagicMesh m, float x, float y, float z, float half, float turn, float tip, int dark, int light) {
        float a = cos(turn), b = sin(turn), c = cos(tip), d = sin(tip);
        for (int f = 0; f < 6; f++) {
            int ax = f / 2; float s = f % 2 == 0 ? 1 : -1, nx = ax == 0 ? s : 0, ny = ax == 1 ? s : 0, nz = ax == 2 ? s : 0, wy = ny * c - nz * d, wz = ny * d + nz * c, rx = nx * a + wz * b, rz = -nx * b + wz * a;
            int col = shade(dark, light, rx, wy, rz);
            for (int k = 0; k < 4; k++) {
                float u = (k & 1) * 2 - 1, v = (k >> 1) * 2 - 1, px = (ax == 0 ? s : u) * half, py = (ax == 1 ? s : ax == 0 ? u : v) * half, pz = (ax == 2 ? s : v) * half, qy = py * c - pz * d, qz = py * d + pz * c;
                m.node(x + px * a + qz * b, y + qy, z - px * b + qz * a, (k & 1) * 0.5f, (k >> 1) * 0.5f, col);
            }
            m.net(MOON, false, 2);
        }
    }

    /** Lightning from one point to another with two side branches; {@code seed} picks its bends. */
    static void bolt(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float wild, float half, int seed, float on, int glow, int core) {
        if (on <= 0.02f) return;
        int n = 11;
        for (int i = 0; i <= n; i++) { float f = i / (float) n, k = wild * (float) Math.sqrt(4 * f * (1 - f)); X[i] = mix(x0, x1, f) + (rnd(i, seed) - 0.5f) * k; Y[i] = mix(y0, y1, f) + (rnd(i, seed + 7) - 0.5f) * k * 0.4f; Z[i] = mix(z0, z1, f) + (rnd(i, seed + 13) - 0.5f) * k; }
        for (int o = 0; o < 3; o++) {
            for (int i = 0; i <= n; i++) m.point(X[i], Y[i], Z[i], half * (o == 0 ? 7 : o == 1 ? 1.7f : 0.6f), alpha(o == 2 ? core : glow, on * (o == 0 ? 0.35f : 1)));
            m.ribbon(o == 0 ? SOFT : RIBBON, true, o == 0 ? 0 : 1.5f, o == 0 ? 0.5f : 0.2f);
        }
        for (int b = 0; b < 2; b++) {
            int i = 3 + b * 3; float bx = (rnd(b, seed + 21) - 0.5f) * wild * 2.4f, bz = (rnd(b, seed + 23) - 0.5f) * wild * 2.4f, by = (y1 - y0) * 0.2f;
            for (int q = 0; q <= 4; q++) { float f = q / 4f; m.point(X[i] + bx * f + (rnd(q, seed + b) - 0.5f) * wild * 0.35f * f, Y[i] + by * f, Z[i] + bz * f + (rnd(q, seed + 5 + b) - 0.5f) * wild * 0.35f * f, half * 1.1f * (1 - 0.8f * f), alpha(blend(glow, core, 0.6f), on * (1 - 0.6f * f))); }
            m.ribbon(RIBBON, true, 1, 0.3f);
        }
    }

    /** A tongue of fire on the ground that leans and licks. */
    static void tongue(MagicMesh m, float x, float z, float high, float half, float t, int seed, int low, int top) {
        if (high < 0.06f) return;
        for (int q = 0; q <= 5; q++) {
            float f = q / 5f, b = 0.22f * high * f * sin(t * 0.38f + seed * 1.7f - f * 3.2f);
            m.point(x + b, 0.02f + high * f * (0.88f + 0.14f * sin(t * 0.7f + seed * 2)), z + 0.7f * b, half * (0.75f + 1.05f * f - 1.75f * f * f), alpha(blend(low, top, f * 1.1f), 0.8f - 0.55f * f * f));
        }
        m.ribbon(FLAME, true, 0.8f, t * 0.065f + seed * 0.37f);
    }

    public static void axes(float x, float y, float z) {
        float l = len(x, y, z); if (l < 1e-6f) { x = z = 0; y = l = 1; } x /= l; y /= l; z /= l;       // something that has not grown yet points up
        float ax = z, ay = 0, az = -x; if (Math.abs(y) > 0.97f) { ax = 1; ay = -x / y; az = 0; }
        l = len(ax, ay, az); ax /= l; ay /= l; az /= l;
        F[0] = x; F[1] = y; F[2] = z; F[3] = ax; F[4] = ay; F[5] = az; F[6] = y * az - z * ay; F[7] = z * ax - x * az; F[8] = x * ay - y * ax;
    }
    public static float len(float x, float y, float z) { return (float) Math.sqrt(x * x + y * y + z * z); }
}
