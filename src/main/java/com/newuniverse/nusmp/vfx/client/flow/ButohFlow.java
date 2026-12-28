package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowWet.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Butoh Magic, the water dance of the Seabed Temple: every movement throws water, and the water keeps the shape of the movement: crescents, curling waves, and the long rose-coloured sleeves of the dancer that turn in it. */
final class ButohFlow implements FlowTrio {
    private static final int DEEP = 0xFF0C5570, SEA = 0xFF7CE8E0, FOAM = 0xFFF4FFFF, SILKD = 0xFFB8305E, SILK = 0xFFFFB4CC;
    private static final float[] A = new float[40], B = new float[40], C = new float[40];

    /** A sleeve of silk through the first n points of X, Y, Z with the half widths W; A, B, C say which way it lies across. */
    private static void silk(MagicMesh m, int n) {
        for (int i = 0; i < n; i++) {
            int a = Math.max(0, i - 1), b = Math.min(n - 1, i + 1); float dx = X[b] - X[a], dy = Y[b] - Y[a], dz = Z[b] - Z[a], nx = dy * C[i] - dz * B[i], ny = dz * A[i] - dx * C[i], nz = dx * B[i] - dy * A[i], l = Math.max(1e-5f, len(nx, ny, nz)), k = Math.max(1e-5f, len(A[i], B[i], C[i])); if (ny < 0) l = -l; float f = i / (n - 1f);
            for (int e = -1; e <= 1; e++) { float w = W[i] * e / k, dip = e == 0 ? -0.25f * W[i] : 0; m.node(X[i] + A[i] * w + nx / l * dip, Y[i] + B[i] * w + ny / l * dip, Z[i] + C[i] * w + nz / l * dip, 0.4f, 0.4f, e == 0 ? shade(SILKD, SILK, nx / l, ny / l, nz / l) : blend(shade(SILKD, SILK, nx / l, ny / l, nz / l), e > 0 ? 0xFFFFF0F4 : SILKD, 0.35f + 0.3f * f) | 0xFF000000); }
        } m.net(MOON, false, 3);
    }

    /** A crescent of water in the plane of u and v: sharp ends, a ridge on both faces, foam along its outer edge. */
    private static void crescent(MagicMesh m, float x, float y, float z, float ux, float uy, float uz, float vx, float vy, float vz, float r, float span, float left) {
        if (r < 0.05f || left < 0.04f) return; float nx = uy * vz - uz * vy, ny = uz * vx - ux * vz, nz = ux * vy - uy * vx; int n = m.some(12, 6);
        for (int side = -1; side <= 1; side += 2) { for (int i = 0; i <= n; i++) { float g = mix(-span, span, i / (float) n), k = cos(g / span * PI / 2), wide = 0.44f * k * left, c = cos(g), d = sin(g);
            for (int e = 0; e < 4; e++) { float q = r * (e == 0 ? 1 - wide : e == 1 ? 1 - 0.45f * wide : e == 2 ? 1 - 0.10f * wide : 1), up = e == 1 ? 0.10f * r * k * side * left : 0, o = c * q - 0.55f * r, w = d * q, px = x + ux * o + vx * w + nx * up, py = y + uy * o + vy * w + ny * up, pz = z + uz * o + vz * w + nz * up, s = e == 0 ? -0.6f : 0.6f; int col = wet(m, px, py, pz, nx * side + (ux * c + vx * d) * s, ny * side + (uy * c + vy * d) * s, nz * side + (uz * c + vz * d) * s, 1); m.node(px, py, pz, 0.4f, 0.4f, e >= 2 ? blend(col, FOAM, e == 2 ? 0.35f : 0.95f) | 0xFF000000 : col); } } m.net(MOON, false, 4); }
    }

    /** A wave that rises along a piece of the circle and curls over to the inside. */
    private static void wave(MagicMesh m, float a0, float a1, float r, float high, float t, float left) {
        if (high < 0.05f) return; int n = m.some(16, 6);
        for (int i = 0; i <= n; i++) { float f = i / (float) n, a = mix(a0, a1, f), env = (float) Math.pow(clamp(sin(PI * (0.02f + 0.96f * f))), 0.8f) * (0.92f + 0.08f * sin(f * 17 + t * 0.4f)), c = cos(a), d = sin(a), curl = smooth(env * 1.3f) * (0.5f + 0.5f * f);
            for (int e = 0; e < 7; e++) { float o = e == 0 ? 0.62f : e == 1 ? 0.30f : e == 2 ? 0.08f : e == 3 ? -0.12f * curl : e == 4 ? -0.40f * curl : e == 5 ? -0.58f * curl : -0.52f * curl, y = e == 0 ? 0 : e == 1 ? 0.36f : e == 2 ? 0.72f : e == 3 ? 0.96f : e == 4 ? 1.02f : e == 5 ? 0.84f : 0.62f, q = r + o * high * env, no = e < 3 ? 1 : e < 5 ? 0 : -1; int col = wet(m, c * q, y * high * env, d * q, c * no, e < 3 ? 0.5f : 1, d * no, 1); m.node(c * q, y * high * env - 0.02f, d * q, 0.4f, 0.4f, blend(blend(DEEP, col, e < 3 ? 0.45f + 0.25f * e : 1), FOAM, e == 4 ? 0.45f : e >= 5 ? 0.95f : e == 0 ? 0.5f : 0) | 0xFF000000); } } m.net(MOON, false, 7);
        for (int i = 0, k = m.some(5, 2); i < k; i++) { float f = 0.25f + 0.6f * i / k, a = mix(a0, a1, f), g = frac(t * 0.09f + rnd(i, 3)), q = r - high * (0.55f + 0.35f * g); glob(m, cos(a) * q, high * (0.9f + 0.5f * g - 1.4f * g * g), sin(a) * q, 0, -1, 0, 0.055f * high * (1 - g * g), 0.6f, 0, i, 5, left); }
    }
    private static void sea() { dye(DEEP, SEA, FOAM); }

    /** Dance Strike: a hand is thrown out and two crescents of water leave it, turning round each other, with the sleeves streaming after them; they cross in the target, and the sleeves close round it once and let go. */
    @Override public void cast(MagicMesh m, float t, float dur, float L, float p, int kind) {
        float arrive = 0.42f * dur, go = clamp(t / arrive), h = clamp((t - arrive) / (dur - arrive)), x = L * go * (0.55f + 0.45f * go), left = 1 - smooth((h - 0.55f) / 0.45f); sea();
        for (int k = 0; k < 2; k++) {                                                           // the sleeves
            int n = Math.max(12, m.some(30, 12)); float head = h > 0 ? L : x, len = Math.min(head, 3.4f * p) * (1 - smooth(h * 2.6f)), wrap = ease(h * 2.6f);
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), back = len * (1 - f), a = t * 0.42f + k * PI - back * 1.5f / p, q = p * (0.16f + 0.22f * (1 - f) * smooth(head / p)), round = wrap * f; if (h > 0) { a = k * PI + f * 5.2f + 0.10f * t; q = p * mix(q / p, 0.80f + 0.10f * sin(f * 9 + t * 0.4f), wrap); X[i] = mix(head - back, L + cos(a) * q, wrap); Y[i] = mix(cos(a) * q, p * (0.95f - 1.55f * f) - 0.5f * p * (1 - left), wrap); Z[i] = sin(a) * q; } else { X[i] = head - back; Y[i] = cos(a) * q + 0.08f * p * sin(f * 6 - t * 0.6f); Z[i] = sin(a) * q; }
                A[i] = 0.35f * sin(f * 5 - t * 0.3f + k); B[i] = h > 0 ? mix(sin(a), 1, wrap) : sin(a); C[i] = h > 0 ? mix(-cos(a), 0, wrap) : -cos(a); W[i] = p * 0.17f * smooth(f * 6) * (0.55f + 0.45f * smooth((1 - f) * 5)) * left * smooth(go * 6); } silk(m, n);
        }
        if (h <= 0) for (int k = 0; k < 2; k++) { float a = t * 0.42f + k * PI, c = cos(a), d = sin(a); crescent(m, x, c * 0.10f * p, d * 0.10f * p, 1, 0, 0, 0, c, d, 0.92f * p * smooth(go * 5), 1.05f, 1); }
        else {
            m.light(L, 0, 0, 1.0f * p, SEA, clamp(1 - h * 5)); float g = ease(h * 3.2f); if (h < 0.42f) for (int k = 0; k < 2; k++) { float a = 0.75f + k * PI / 2; crescent(m, L + (0.2f + 0.9f * g) * p, 0, 0, 1, 0, 0, 0, cos(a), sin(a), (0.95f + 0.7f * g) * p, 1.15f, 1 - smooth((h - 0.10f) / 0.32f)); }
            crown(m, L, 0, 0, -1, 0.25f, 0, 1.0f * p, 0.55f * p, h * 1.5f, 9, 3, 1); crown(m, L, -0.95f * p, 0, 0, 1, 0, 1.0f * p, 0.35f * p, (h - 0.15f) * 1.3f, 8, 5, 1);
        }
    }

    /** Undertow, the dancer's stage: the sea turns on the floor in slow arms, waves chase each other round the rim and curl over inward on every third beat, and two long sleeves turn over it with nobody in them. */
    @Override public void zone(MagicMesh m, float t, float dur, float r) {
        float over = clamp((t - dur + 9) / 9), left = 1 - smooth(over), in = ease(t / 9), s = 0.42f + 0.15f * r, beat = (float) Math.pow(0.5f + 0.5f * cos(t * TAU / 24), 3); if (left * in < 0.03f) return; sea(); int cols = m.some(48, 16), rows = m.some(9, 4);
        for (int k = 0; k <= rows; k++) for (int i = 0; i <= cols; i++) { float f = k / (float) rows, a = TAU * (i % cols) / cols, q = r * 0.96f * f * (0.3f + 0.7f * in) * left, arm = 0.5f + 0.5f * sin(a * 4 + f * 7.5f - t * 0.22f), y = 0.03f + s * (0.06f + 0.10f * arm * f + 0.16f * f * f) * in * left, px = cos(a) * q, pz = sin(a) * q; int col = wet(m, px, y, pz, 0.45f * cos(a * 4 + f * 7.5f - t * 0.22f) * -sin(a), 1, 0.45f * cos(a * 4 + f * 7.5f - t * 0.22f) * cos(a), 1); m.node(px, y, pz, 0.4f, 0.4f, blend(blend(DEEP, col, clamp(0.12f + 1.05f * arm * (0.45f + 0.55f * f))), FOAM, clamp((arm - 0.84f) * 5) * (0.35f + 0.6f * f) + (k == rows ? 0.35f : 0)) | 0xFF000000); } m.net(MOON, false, cols + 1);
        for (int i = 0; i < 4; i++) { float a = i * TAU / 4 + t * 0.055f; wave(m, a, a + 1.42f, r * 0.96f * left, s * (0.75f + 0.45f * beat + 0.2f * sin(t * 0.13f + i * 2)) * smooth((t - 3 - i) / 7) * left, t + i * 9, left); }
        for (int k = 0; k < 2; k++) { int n = Math.max(12, m.some(32, 12)); float g = ease((t - 4) / 12) * left; if (g < 0.05f) break;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f) * g, a = t * 0.085f + k * PI + f * 4.6f, q = r * (0.16f + 0.58f * f); X[i] = cos(a) * q; Z[i] = sin(a) * q; Y[i] = s * (2.5f - 1.7f * f + 0.32f * sin(f * 8 - t * 0.21f + k)); float tw = 0.9f * sin(f * 5 - t * 0.14f + k); A[i] = cos(a) * sin(tw); B[i] = cos(tw); C[i] = sin(a) * sin(tw); W[i] = s * 0.30f * smooth(f * 7 + 0.05f) * (0.5f + 0.5f * smooth((g - f) * 5)); } silk(m, n); }
    }

    /** Worship of the Sea God: the heel comes down, water leaps up in a ring, and out of the turn six crescents fly to all sides while the sleeves wind upward round the dancer. */
    @Override public void burst(MagicMesh m, float t, float dur, float p) {
        float h = clamp(t / dur), foot = -0.95f * p, left = 1 - smooth((h - 0.55f) / 0.42f); sea(); m.light(0, foot + 0.3f * p, 0, 1.2f * p, SEA, clamp(1 - h * 5));
        crown(m, 0, foot, 0, 0, 1, 0, 1.75f * p, 0.80f * p, h * 1.45f, 11, 4, 1); crown(m, 0, foot, 0, 0, 1, 0, 1.0f * p, 0.95f * p, (h - 0.10f) * 1.5f, 8, 9, 1);
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + 1.5f * ease(h * 1.6f), g = clamp((h - 0.06f - 0.015f * i) / 0.70f); if (g <= 0 || g >= 1) continue; float c = cos(a), d = sin(a), q = p * (0.55f + 1.9f * ease(g * 1.3f)), lean = 0.35f + 0.5f * (i % 2); crescent(m, c * q, -0.05f * p + 0.25f * p * (i % 2), d * q, c, 0, d, -d * cos(lean), sin(lean), c * cos(lean), 0.80f * p * smooth(g * 7), 1.05f, 1 - smooth((g - 0.55f) / 0.45f)); }
        for (int k = 0; k < 2; k++) { int n = Math.max(12, m.some(30, 12)); float g = ease(h * 2.6f); for (int i = 0; i < n; i++) { float f = i / (n - 1f) * g, a = k * PI + f * 6.2f + t * 0.16f, q = p * (0.62f + 0.55f * f + 0.10f * sin(f * 9)); X[i] = cos(a) * q; Z[i] = sin(a) * q; Y[i] = foot + p * (0.35f + 2.1f * f + 0.15f * sin(f * 7 + t * 0.3f)) - 0.9f * p * (1 - left) * f; float tw = 0.7f * sin(f * 6 + k - t * 0.2f); A[i] = cos(a) * sin(tw); B[i] = cos(tw); C[i] = sin(a) * sin(tw); W[i] = p * 0.20f * smooth(f * 6 + 0.05f) * (0.45f + 0.55f * smooth((g - f) * 5)) * left; } silk(m, n); }
        ripple(m, 0, foot + 0.05f * p, 0, 0, 1, 0, 2.7f * p, h * 1.7f, FOAM);
        for (int i = 0, n = m.some(14, 5); i < n; i++) { float a = i * 2.4f, v = 0.6f + 0.7f * rnd(i, 1), d = p * (0.4f + 2.1f * v * h), y = foot + p * (3.4f * v * h - 4.4f * h * h); if (y > foot) glob(m, cos(a) * d, y, sin(a) * d, cos(a), 2 * v - 5 * h, sin(a), p * 0.065f * (1 - 0.6f * h), 0.8f, 0, i, 5, 1); }
    }
}
