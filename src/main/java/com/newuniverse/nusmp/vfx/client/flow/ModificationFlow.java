package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Modification Magic (Morris): the structure of a thing is opened, cut and put back differently. Surgeon's needles on a thread, clawed tendrils, blocks that slide out of their place. */
final class ModificationFlow implements FlowTrio {
    private static final int ORANGE = 0xFFFF9B58, EMBER = 0xFFFF6A1E, PALE = 0xFFFFE3C2, WHITE = 0xFFFFFFFF, FLESH = 0xFF4A1A12, SKIN = 0xFFE07A44, STEEL = 0xFF4A4C5C, SHINE = 0xFFF2F4FF, SOIL = 0xFF2B1D18, CLAY = 0xFFA87A5C;

    /** A surgeon's needle from its eye to its point along +x or any way, with the eye open. */
    private static void needle(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float s, float left) {
        point3(m, x, y, z, dx, dy, dz, 0.040f * s, 0.030f * s, 0.12f, 1, 5, 0, STEEL, SHINE, left);
        float l = len(dx, dy, dz); hoop(m, x - dx / l * 0.13f * s, y - dy / l * 0.13f * s, z - dz / l * 0.13f * s, -dy / l, dx / l, 0.3f, 0.12f * s, 0.028f * s, 0.028f * s, 0, 10, STEEL, SHINE, left);
    }

    private static void thread(MagicMesh m, int n, float half, float left) {
        for (int o = 0; o < 2; o++) { for (int i = 0; i < n; i++) m.point(X[i], Y[i], Z[i], half * (o == 0 ? 2.4f : 1), alpha(o == 0 ? 0xFF7A2A0A : PALE, left * (o == 0 ? 0.6f : 1))); m.ribbon(o == 0 ? SOFT : RIBBON, false, 0, 0.5f); }
    }

    /** A tendril out of the ground: a thick root that bends over, with ribs of light and a claw of three hooks. About 70 faces. */
    private static void tendril(MagicMesh m, float x, float z, float a, float high, float thick, float t, int seed, float grab) {
        if (high < 0.08f) return;
        float c = -cos(a), d = -sin(a); int n = 9;
        for (int i = 0; i < n; i++) { float f = i / (n - 1f), bend = high * (0.10f * sin(t * 0.13f + seed * 1.9f + f * 3) + (0.18f + 0.40f * grab) * f * f), side = high * 0.12f * sin(t * 0.1f + seed + f * 4) * f; X[i] = x + c * bend - d * side; Y[i] = high * (f - 0.24f * grab * f * f * f); Z[i] = z + d * bend + c * side; W[i] = thick * (1 - 0.62f * f) * (1 + 0.13f * (i % 2)); }
        float tx = X[n - 1] - X[n - 2], ty = Y[n - 1] - Y[n - 2], tz = Z[n - 1] - Z[n - 2], l = Math.max(1e-4f, len(tx, ty, tz)), hx = X[n - 1], hy = Y[n - 1], hz = Z[n - 1]; tx /= l; ty /= l; tz /= l;
        stem(m, n, 6, FLESH, SKIN, 0, 0, 0);
        axes(tx, ty, tz); float ax = F[3], ay = F[4], az = F[5], bx = F[6], by = F[7], bz = F[8], s = thick * 3.6f;
        for (int k = 0; k < 3; k++) {
            float g = k * TAU / 3 + t * 0.03f, u = cos(g), v = sin(g), ox = ax * u + bx * v, oy = ay * u + by * v, oz = az * u + bz * v, wide = 0.55f - 0.3f * grab;
            for (int i = 0; i < 5; i++) { float f = i / 4f, o = s * wide * sin(PI * (0.12f + 0.80f * f)), q = s * f; X[i] = hx + tx * q + ox * o; Y[i] = hy + ty * q + oy * o; Z[i] = hz + tz * q + oz * o; W[i] = thick * 0.34f * (1 - f) + 0.003f; }
            stem(m, 5, 4, STEEL, SHINE, 0, 0, 0);
        }
    }

    /** A clean cut that runs through the air: a long thin leaf of light. */
    private static void cut(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float half, float left) {
        if (left < 0.04f) return;
        for (int o = 0; o < 3; o++) { for (int i = 0; i <= 8; i++) { float f = i / 8f - 0.5f; m.point(x + dx * 2 * f, y + dy * 2 * f, z + dz * 2 * f, half * (o == 0 ? 3 : o == 1 ? 1.5f : 0.6f) * (1 - 4 * f * f), alpha(o == 0 ? 0xFFB03A08 : o == 1 ? ORANGE : WHITE, left)); } m.ribbon(o == 0 ? SOFT : RIBBON, o == 1, 0, 0.5f); }
    }

    /** One block of what has been taken apart, with the light of the edit in its cut sides. */
    private static void piece(MagicMesh m, float x, float y, float z, float h, float turn, float hot, boolean dark, float left) {
        float c = cos(turn) * h, d = sin(turn) * h; box(m, x, y, z, c, 0, d, 0, h, 0, -d, 0, c, blend(dark ? SOIL : FLESH, EMBER, 0.75f * hot), blend(dark ? CLAY : SKIN, PALE, 0.85f * hot), left);
    }

    /** Dissection Needles: three needles on one thread go in one after another and sew the foe up. */
    @Override public void cast(MagicMesh m, float t, float dur, float L, float p, int kind) {
        float left = 1 - smooth((t - 0.82f * dur) / (0.18f * dur)), arrive = 0.42f * dur; if (left <= 0) return;
        for (int k = 0; k < 3; k++) {
            float t0 = t - k * 0.09f * dur, go = clamp(t0 / arrive), h = clamp((t0 - arrive) / (dur * 0.45f)), a = k * TAU / 3 + 0.5f, q = 0.30f * p * sin(PI * go), x = L * go * (0.55f + 0.45f * go), y = cos(a) * q, z = sin(a) * q, s = p * smooth(t0 / 2); if (t0 <= 0) continue;
            if (go < 1) {
                needle(m, x - 0.95f * s, y, z, 0.95f * s, 0, 0, 1.25f * s, 1); m.halo(x, y, z, 0.3f, 0.35f * p, alpha(ORANGE, 0.55f));
                for (int i = 0; i < 16; i++) { float f = i / 15f; X[i] = (x - 1.1f * s) * f; float w = 0.16f * p * (1 - f) * sin(PI * Math.min(1, f * 1.4f)); Y[i] = y * f + w * sin(f * 11 - t * 1.2f + k); Z[i] = z * f + w * cos(f * 11 - t * 1.2f + k); } thread(m, 16, 0.016f * p, 1);
            } else {
                // sewn: the needle has gone through and round, stitches stand across the seam
                float g = ease(h * 1.6f), b = a + 2.4f * g, o = 0.72f * p, nx = L + cos(b) * o, nz = sin(b) * o, ny = (k - 1) * 0.38f * p; needle(m, nx, ny, nz, -sin(b) * 0.8f * p, 0.15f * p, cos(b) * 0.8f * p, 1.1f * p, left);
                for (int i = 0; i < 22; i++) { float f = i / 21f, c = a + 2.4f * g * f, zig = (i % 2 == 0 ? 0.13f : -0.13f) * p; X[i] = L + cos(c) * 0.62f * p; Y[i] = ny + zig; Z[i] = sin(c) * 0.62f * p; } thread(m, 22, 0.020f * p, left);
                cut(m, L, ny, 0, 0.2f * p, cos(a) * 1.1f * p, sin(a) * 1.1f * p, 0.05f * p, 1 - h * 3);
            }
        }
        float h = clamp((t - arrive) / (dur - arrive)); if (t > arrive) { m.light(L, 0, 0, 0.8f * p, ORANGE, clamp(1 - h * 2.6f)); sparks(m, L, 0, 0, 1.1f * p, h * 1.4f, 14, 3, WHITE, EMBER); }
    }

    /** Structural Unravel: the ground is cut into blocks that lift out and slide apart, tendrils climb out of the gaps and reach inward, a frame of lines shows what is being edited. */
    @Override public void zone(MagicMesh m, float t, float dur, float r) {
        float in = ease(t / 9), left = 1 - smooth((t - dur + 11) / 10), s = 0.5f + 0.13f * r; if (left <= 0) return;
        m.sign(SOFT, false, 0, 0.03f, 0, 0, 1, 0, r * 1.3f, 0, alpha(0xFF1C0D0A, 0.75f * in * left));
        for (int k = 0; k < 3; k++) {       // the frame: three six-sided outlines and their posts
            float q = r * (k == 2 ? 0.55f : 1), y = k == 0 ? 0.06f : k == 1 ? 1.05f * s : 1.7f * s, a0 = (k == 2 ? -1 : 1) * t * 0.012f, on = left * smooth((t - 3 * k) / 6) * (0.75f + 0.25f * sin(t * 0.3f + k));
            for (int o = 0; o < 2; o++) { for (int i = 0; i <= 6; i++) { float a = a0 + i * TAU / 6; m.point(cos(a) * q, y, sin(a) * q, s * (o == 0 ? 0.075f : 0.022f), alpha(o == 0 ? EMBER : PALE, on * (o == 0 ? 0.5f : 1))); } m.ribbon(o == 0 ? SOFT : RIBBON, false, 0, 0.5f); }
            if (k < 2) for (int i = 0; i < 6; i++) { float a = t * 0.012f + i * TAU / 6, b = -t * 0.012f + i * TAU / 6; m.point(cos(a) * r, k == 0 ? 0.06f : y, sin(a) * r, 0.018f * s, alpha(ORANGE, on)); if (k == 0) m.point(cos(a) * r, 1.05f * s, sin(a) * r, 0.018f * s, alpha(ORANGE, on)); else m.point(cos(b) * r * 0.55f, 1.7f * s, sin(b) * r * 0.55f, 0.018f * s, alpha(ORANGE, 0.7f * on)); m.ribbon(RIBBON, false, 0, 0.5f); }
        }
        for (int i = 0, n = m.some(22, 9); i < n; i++) {
            float a = i * 2.39996f, q = r * (float) Math.sqrt((i + 0.8f) / n) * 0.92f, beat = 0.5f + 0.5f * sin(t * 0.11f + i * 1.3f), g = ease((t - 2 - 0.4f * i) / 9) * left, h = s * (0.17f + 0.09f * rnd(i, 1)), y = g * s * (0.15f + 1.0f * rnd(i, 2) * beat), slide = 0.45f * h * smooth(beat * 1.6f - 0.4f), c = cos(a), d = sin(a), x = c * q, z = d * q; if (g < 0.05f) continue;
            // each block is cut in two, and the halves slide against each other
            box(m, x + slide * d, y + 0.52f * h, z - slide * c, h * c, 0, h * d, 0, 0.48f * h, 0, -h * d, 0, h * c, blend(SOIL, EMBER, 0.35f * beat), blend(CLAY, PALE, 0.35f * beat), 1); box(m, x - slide * d, y - 0.52f * h, z + slide * c, h * c, 0, h * d, 0, 0.48f * h, 0, -h * d, 0, h * c, SOIL, CLAY, 1);
            if (beat > 0.5f) m.sign(SOFT, true, x, y, z, 0, 1, 0, h * 1.9f, a, alpha(ORANGE, 0.8f * (beat - 0.5f) * 2 * left));
        }
        for (int i = 0, n = m.some(7, 4); i < n; i++) { float a = i * TAU / n + 0.3f, g = ease((t - 4 - 1.5f * i) / 10) * left, grab = (float) Math.pow(0.5f + 0.5f * sin(t * 0.16f + i * 2.1f), 2); tendril(m, cos(a) * r * 0.95f, sin(a) * r * 0.95f, a, s * (2.0f + 0.5f * rnd(i, 5)) * g, 0.125f * s, t, i, grab); }
        ripple(m, 0, 0.08f, 0, 0, 1, 0, r * 1.05f, frac(t / 28f), ORANGE);
    }

    /** Structure Shock: a block of matter stands where the body is, its layers turn against each other, it is cut in six and flies open. */
    @Override public void burst(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), in = ease(e * 7), twist = smooth((e - 0.08f) / 0.2f), out = ease((e - 0.30f) / 0.5f), left = 1 - smooth((e - 0.7f) / 0.3f), h = 0.235f * p; int side = m.some(100, 20) < 45 ? 2 : 3;
        m.light(0, 0, 0, 1.3f * p, ORANGE, clamp(1 - Math.abs(e - 0.32f) * 7));
        for (int i = 0; i < side * side * side; i++) {
            int a = i % side, b = i / side % side, c = i / side / side; float half = (side - 1) / 2f, k = side == 2 ? 1.5f : 1, x = (a - half) * 2.05f * h * k, y = (b - half) * 2.05f * h * k, z = (c - half) * 2.05f * h * k, g = (b == 0 ? 1 : b == 1 ? -1 : 0.6f) * twist * 1.5708f * 0.62f + out * (b - half) * 0.8f, u = x * cos(g) - z * sin(g), w = x * sin(g) + z * cos(g), far = 1 + out * (1.9f + 1.1f * rnd(i, 1));
            float lie = y * far * (1 - 0.25f * out) + 0.1f * p * out - 1.1f * p * out * out * rnd(i, 2), pull = clamp(out * 5) * (1 - smooth((e - 0.62f) / 0.3f)); if (pull > 0.05f) m.streak(STREAK, true, u * far * 0.15f, lie * 0.15f, w * far * 0.15f, u * far * 0.85f, lie * 0.85f, w * far * 0.85f, 0.035f * p, alpha(ORANGE, 0.25f * pull), alpha(WHITE, 0.9f * pull));       // still held by a thread of light
            piece(m, u * far, lie, w * far, h * k * 0.97f * in * (1 - 0.35f * out) * (0.3f + 0.7f * left), g + out * 3 * (rnd(i, 3) - 0.5f), clamp(0.06f + (e < 0.34f ? 0.75f * twist * twist : 0.30f + 0.6f * (1 - out))), i % 2 == 0, 1);
        }
        float hold = smooth((e - 0.26f) * 9) * (1 - smooth((e - 0.62f) / 0.3f)); m.halo(0, 0, 0, 0.2f, 2.1f * p, alpha(ORANGE, 0.75f * hold)); swirl(m, -0.9f * p, 2.6f * p * ease(e * 2.5f), 1.7f * p, 0.7f * p, 3, t * 0.28f, 0.16f * p, ORANGE, WHITE, hold);
        for (int i = 0; i < 6; i++) { float x = way(i, 6, 0), y = way(i, 6, 1), z = way(i, 6, 2), s = 2.0f * p * ease((e - 0.20f - 0.02f * i) * 6), g = (e - 0.20f) * 3.2f; cut(m, z * 0.2f * p, x * 0.2f * p, y * 0.2f * p, x * s, y * s, z * s, 0.075f * p, e < 0.2f ? 0 : clamp(1.3f - g)); }
        ripple(m, 0, -0.85f * p, 0, 0, 1, 0, 2.6f * p, (e - 0.26f) * 1.8f, ORANGE); sparks(m, 0, 0, 0, 2f * p, (e - 0.28f) * 1.7f, 24, 5, WHITE, EMBER);
    }
}
