package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Soft round things without a picture on them: heaps of mist or dust and arms of it, lit from above, their rims gone to nothing. No allocation per frame. Render thread only. */
final class FlowSoft {
    private FlowSoft() {}
    private static final float[] G = new float[10];
    /** How thick a {@link #tube} is at each of its points, 0..1. */
    static final float[] A = new float[40];

    /** What is left of a soft body so close to the eye: nearer than 1.17 of its size its bulge folds over its rim and shows a hard edge, so by then it is gone. Within some three blocks it thins out as well, or a small one fills the picture. */
    private static float clear(MagicMesh m, float x, float y, float z, float r) { float d = len(m.eye(0) - x, m.eye(1) - y, m.eye(2) - z); return smooth((d - 1.2f * r) / (0.6f * r + 0.3f)) * smooth((d - 1) / 2.6f); }

    /** A heap of mist: half a ball that bulges towards you. 16 faces. */
    static void puff(MagicMesh m, float x, float y, float z, float r, int dark, int light, float thick, int seed, float t) {
        if (r < 0.01f || (thick *= clear(m, x, y, z, r)) < 0.02f) return;
        if (y > floor - r) y = Math.max(y, floor + 0.3f * r);
        m.facing(x, y, z, G); float low = clamp((y - floor) / (1.26f * r));                         // the ground must not cut it with a hard line: its lower half ends on the ground
        for (int row = 0; row < 3; row++) for (int k = 0; k <= 8; k++) {
            float a = k % 8 * TAU / 8, q = row == 0 ? 0 : row == 1 ? 0.58f : 1, wob = 1 + 0.16f * sin(a * 3 + seed * 1.7f + t * 0.09f) + 0.10f * sin(a * 2 - seed - t * 0.06f), c = cos(a) * q, s = sin(a) * q, o = (float) Math.sqrt(1 - q * q);
            float ny = G[4] * c + G[7] * s + G[1] * o, up = (G[4] * c + G[7] * s) * r * wob + G[1] * o * r * 0.6f;
            float out = row == 2 && up < 0 ? -up * (1 - low) * 0.5f : 0;                               // the rim on the ground lies before the bulge, not hidden behind it
            m.node(x + (G[3] * c + G[6] * s) * r * wob + G[0] * (o * r * 0.6f + out), y + (up < 0 ? up * low : up), z + (G[5] * c + G[8] * s) * r * wob + G[2] * (o * r * 0.6f + out), 0.5f, 0.5f, alpha(blend(dark, light, clamp(0.45f + 0.62f * ny)), row == 0 ? thick : row == 1 ? thick * (up < 0 ? 0.10f + 0.72f * low : 0.82f) : 0));
        }
        m.net(SOFT, false, 9);
    }

    /** The height of the ground in the drawing that runs; {@link #AIR} = there is none. */
    static final float AIR = -1000;
    static float floor = AIR;

    /** An arm of it through the first {@code n} points of X, Y, Z with the half widths W and the thickness {@link #A}. 4 faces a step. */
    static void tube(MagicMesh m, int n, int dark, int light, float thick) {
        if (thick < 0.02f) return;
        for (int i = 0; i < n; i++) {
            int a = Math.max(0, i - 1), b = Math.min(n - 1, i + 1); float dx = X[b] - X[a], dy = Y[b] - Y[a], dz = Z[b] - Z[a]; m.facing(X[i], Y[i], Z[i], G);
            float sx = dy * G[2] - dz * G[1], sy = dz * G[0] - dx * G[2], sz = dx * G[1] - dy * G[0], l = Math.max(1e-5f, len(sx, sy, sz)), seen = thick * A[i] * clear(m, X[i], Y[i], Z[i], W[i]) * smooth(1.8f * l / Math.max(1e-5f, len(dx, dy, dz)) - 0.3f) * clamp((Y[i] - floor) / (0.8f * W[i] + 0.01f)); sx /= l; sy /= l; sz /= l;      // gone where it points at the eye (it would fold) and where the ground cuts it
            for (int k = -2; k <= 2; k++) { float u = k * 0.5f, o = (float) Math.sqrt(1 - u * u); m.node(X[i] + (sx * u + G[0] * o * 0.6f) * W[i], Math.max(floor, Y[i] + (sy * u + G[1] * o * 0.6f) * W[i]), Z[i] + (sz * u + G[2] * o * 0.6f) * W[i], 0.5f, 0.5f, alpha(blend(dark, light, clamp(0.45f + 0.62f * (sy * u + G[1] * o))), seen * (k == 0 ? 1 : k == 2 || k == -2 ? 0 : 0.85f))); }
        }
        m.net(SOFT, false, 5);
    }

    /** A box of it, see-through, that thins out downwards: only the sides that face you. {@code foot} and {@code top}: the heights between which it fades in. {@code hidden}: a bit for each side that touches another box. */
    static void ghost(MagicMesh m, float x, float y, float z, float hx, float hy, float hz, float c, float s, int dark, int light, float thick, float foot, float top, int hidden) {
        for (int f = 0; f < 5; f++) {
            if ((hidden >> f & 1) != 0) continue;
            float nx = f == 0 ? 1 : f == 1 ? -1 : 0, nz = f == 2 ? 1 : f == 3 ? -1 : 0, ny = f == 4 ? 1 : 0, wx = nx * c - nz * s, wz = nx * s + nz * c;
            if (wx * (m.eye(0) - x) + ny * (m.eye(1) - y - hy) + wz * (m.eye(2) - z) - (f < 2 ? hx : f < 4 ? hz : 0) <= 0) continue;
            int col = blend(dark, light, 0.42f + 0.50f * ny + 0.34f * wx + 0.18f * wz);
            for (int k = 0; k < 4; k++) {
                float p = (k & 1) * 2 - 1, q = (k & 2) - 1, lx = f < 2 ? nx * hx : p * hx, lz = f < 2 ? p * hz : f < 4 ? nz * hz : q * hz, ly = f < 4 ? q * hy : hy;
                m.node(x + lx * c - lz * s, y + ly, z + lx * s + lz * c, 0.5f, 0.5f, alpha(col, thick * smooth((y + ly - foot) / (top - foot))));
            }
            m.net(SOFT, false, 2);
        }
    }

    /** From cold smoke (0) over dark red, orange and yellow to white heat (1). */
    static int heat(float k) { k = clamp(k); return k < 0.25f ? blend(0xFF2B2422, 0xFF7A1D0A, k * 4) : k < 0.5f ? blend(0xFF7A1D0A, 0xFFE64A12, (k - 0.25f) * 4) : k < 0.78f ? blend(0xFFE64A12, 0xFFFFB12C, (k - 0.5f) / 0.28f) : blend(0xFFFFB12C, 0xFFFFF7D2, (k - 0.78f) / 0.22f); }

    /** A firm boiling lump of fire that cools to smoke: half a ball turned to you, uneven, the heat in slow patches. 30 faces. */
    static void lump(MagicMesh m, float x, float y, float z, float r, float hot, int smoke, int seed, float t) {
        if (r < 0.01f) return;
        m.facing(x, y, z, G);
        for (int row = 0; row < 4; row++) for (int k = 0; k <= 10; k++) {
            float a = k % 10 * TAU / 10 + seed, e = row / 3f * PI / 2, q = sin(e), o = cos(e), c = cos(a) * q, s = sin(a) * q, dx = G[3] * c + G[6] * s + G[0] * o, dy = G[4] * c + G[7] * s + G[1] * o, dz = G[5] * c + G[8] * s + G[2] * o;
            float n = sin(2.6f * dx + seed * 1.7f + t * 0.10f) + sin(3.1f * dy - seed * 2.3f - t * 0.16f) + sin(2.9f * dz + seed * 0.9f + t * 0.07f), wob = r * (1 + 0.075f * n), h = hot + 0.13f * n - 0.12f * dy - 0.20f * q * q;
            int cold = blend(0xFF241E1D, smoke, clamp(0.40f + 0.60f * dy)); m.node(x + dx * wob, y + dy * wob, z + dz * wob, 0.4f, 0.4f, h < 0.22f ? blend(cold, heat(0.25f), clamp(h / 0.22f) * 0.8f) : heat(h));
        }
        m.net(MOON, false, 11);
    }

    /** A firm uneven heap, half a ball turned to you, with a lit top and a dark foot. 24 faces, 12 when small. */
    static void heap(MagicMesh m, float x, float y, float z, float r, float flat, int dark, int light, int seed) {
        if (r < 0.01f) return;
        m.facing(x, y, z, G); int n = r < 0.14f ? 6 : 8, rows = r < 0.14f ? 2 : 3;
        for (int row = 0; row <= rows; row++) for (int k = 0; k <= n; k++) {
            float a = k % n * TAU / n + seed, e = row / (float) rows * PI / 2, q = sin(e), o = cos(e), c = cos(a) * q, s = sin(a) * q, dx = G[3] * c + G[6] * s + G[0] * o, dy = G[4] * c + G[7] * s + G[1] * o, dz = G[5] * c + G[8] * s + G[2] * o;
            float w = r * (1 + 0.07f * (sin(3.1f * dx + seed * 1.7f) + sin(2.7f * dy - seed * 2.3f) + sin(3.3f * dz + seed)));
            m.node(x + dx * w, y + dy * w * flat, z + dz * w, 0.4f, 0.4f, blend(dark, light, clamp(0.42f + 0.66f * dy + 0.18f * dx)));
        }
        m.net(MOON, false, n + 1);
    }
}
