package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowWet.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Painting Magic: thick wet paint, laid on with a brush as tall as a person: you see the marks of its hair in every stroke, and the colours stay beside each other and never turn to mud. */
final class PaintingFlow implements FlowTrio {
    private static final int[] LOW = {0xFF8E1418, 0xFFB86A00, 0xFF12368E, 0xFF0E6A40, 0xFF5A1C86, 0xFFA8A49A}, HIGH = {0xFFFF5248, 0xFFFFD63C, 0xFF4C92FF, 0xFF4CD67C, 0xFFB868F4, 0xFFFFFFFF};
    private static final int WHITE = 0xFFFFFFFF, WOODD = 0xFF5A2C12, WOOD = 0xFFC98A4C, GOLDD = 0xFF8A5A14, GOLD = 0xFFFFDC7A, COLORS = 5;
    static final float[] A = new float[40], B = new float[40], C = new float[40];
    private static void hue(int i) { i = Math.floorMod(i, COLORS); dye(LOW[i], HIGH[i], WHITE); }

    /** One stroke of the brush through the first n points of X, Y, Z with the half widths W: thick, with the marks of the hair along it and torn ends. A, B, C say which way it lies across. */
    private static void stroke(MagicMesh m, int n, int color, int salt) { stroke(m, n, LOW[Math.floorMod(color, COLORS)], HIGH[Math.floorMod(color, COLORS)], salt); }
    static void stroke(MagicMesh m, int n, int low, int high, int salt) {
        int w = m.some(100, 0) < 45 ? 3 : 7;
        for (int i = 0; i < n; i++) {
            int a = Math.max(0, i - 1), b = Math.min(n - 1, i + 1); float dx = X[b] - X[a], dy = Y[b] - Y[a], dz = Z[b] - Z[a], k = Math.max(1e-5f, len(A[i], B[i], C[i])), ax = A[i] / k, ay = B[i] / k, az = C[i] / k, nx = dy * az - dz * ay, ny = dz * ax - dx * az, nz = dx * ay - dy * ax, l = Math.max(1e-5f, len(nx, ny, nz)), dl = Math.max(1e-5f, len(dx, dy, dz)); if (ny < 0) l = -l; nx /= l; ny /= l; nz /= l;
            for (int j = 0; j < w; j++) { float e = j * 2f / (w - 1) - 1, hill = j % 2 == 1 ? 1 : 0, up = W[i] * (0.20f * (1 - e * e) + 0.085f * hill), torn = (i == 0 || i == n - 1) ? (rnd(j, salt + i) - 0.35f) * W[i] * 1.3f * (i == 0 ? -1 : 1) : 0; int c = blend(shade(low, high, nx + ax * e * 0.7f, ny + ay * e * 0.7f, nz + az * e * 0.7f), hill > 0 ? WHITE : low, hill > 0 ? 0.22f + 0.2f * rnd(j, salt) : 0.28f); m.node(X[i] + ax * e * W[i] + nx * up + dx / dl * torn, Y[i] + ay * e * W[i] + ny * up + dy / dl * torn, Z[i] + az * e * W[i] + nz * up + dz / dl * torn, 0.4f, 0.4f, c | 0xFF000000); }
        }
        m.net(MOON, false, w);
    }
    /** The brush: from the tip of its hair along d, {@code l} long; the hair full of paint. */
    static void brush(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float l, int color) {
        if (l < 0.05f) return; float k = 1 / Math.max(1e-4f, len(dx, dy, dz)); dx *= k * l; dy *= k * l; dz *= k * l; int c = Math.floorMod(color, COLORS);
        point3(m, x + dx * 0.30f, y + dy * 0.30f, z + dz * 0.30f, -dx * 0.32f, -dy * 0.32f, -dz * 0.32f, 0.105f * l, 0.062f * l, 0.38f, 1, m.some(8, 5), 0, LOW[c], HIGH[c], 1);
        for (int i = 0; i < 4; i++) { float f = i == 0 ? 0.27f : i == 1 ? 0.30f : i == 2 ? 0.40f : 0.43f; X[i] = x + dx * f; Y[i] = y + dy * f; Z[i] = z + dz * f; W[i] = l * (i == 0 || i == 3 ? 0.060f : 0.068f); } dye(GOLDD, GOLD, WHITE); rope(m, 4, 7, 1);
        for (int i = 0; i < 5; i++) { float f = i == 0 ? 0.43f : i == 1 ? 0.55f : i == 2 ? 0.75f : i == 3 ? 0.97f : 1.0f; X[i] = x + dx * f; Y[i] = y + dy * f; Z[i] = z + dz * f; W[i] = l * (i == 0 ? 0.045f : i == 1 ? 0.055f : i == 2 ? 0.036f : i == 3 ? 0.028f : 0.004f); } dye(WOODD, WOOD, 0xFFFFE8C8); rope(m, 5, 6, 1);
    }

    /** Étincelle Rouge: a great brush sweeps past the hand and its stroke does not stop: red, yellow and blue twist round each other to the target, burst on it and lie round it in three rings. */
    @Override public void cast(MagicMesh m, float t, float dur, float L, float p, int kind) {
        float arrive = 0.42f * dur, go = clamp(t / arrive), h = clamp((t - arrive) / (dur - arrive)), x = L * go * (0.55f + 0.45f * go), tail = L * smooth((h - 0.02f) * 3.2f), swing = ease(t / (0.24f * dur)), away = smooth((t - 0.34f * dur) / (0.14f * dur)), gone = smooth((h - 0.68f) / 0.30f);
        if (away < 1) { float a = mix(-1.1f, 1.15f, swing); brush(m, 0.55f * p, 0.45f * p * sin(a), 0.55f * p * cos(a * 1.2f), -0.75f, 0.55f - 0.5f * a, 0.45f, 1.35f * p * smooth(t / 1.5f) * (1 - away), 0); }
        int n = m.some(18, 7); if (x - tail > 0.25f * p) for (int k = 0; k < 3; k++) { for (int i = 0; i < n; i++) { float f = i / (n - 1f), at = mix(Math.max(tail, 0.35f * p), x - (k == 0 ? 0 : 0.25f * p * k), f), a = at * 1.9f / p - t * 0.35f + k * TAU / 3, q = p * 0.23f * smooth(at / p); X[i] = at; Y[i] = cos(a) * q; Z[i] = sin(a) * q; W[i] = p * 0.19f * smooth(at / p * 1.6f) * (0.55f + 0.45f * f); A[i] = 0.05f; B[i] = -sin(a); C[i] = cos(a); } stroke(m, n, k, k); }
        if (h <= 0) { for (int k = 0; k < 3; k++) { float a = x * 1.9f / p - t * 0.35f + k * TAU / 3; hue(k); glob(m, x, cos(a) * 0.17f * p, sin(a) * 0.17f * p, 1, 0, 0, 0.20f * p * smooth(go * 6), 0.8f, t, k, 9, 1); } return; }
        for (int k = 0; k < 2; k++) { hue(k * 2); crown(m, L - 0.15f * p, 0, 0, -1, 0.1f * k, 0, (1.0f + 0.35f * k) * p, (0.75f - 0.2f * k) * p, (h - 0.03f * k) * 2.0f, 6, k + 2, 1); }
        float wrap = ease(h * 3.2f); for (int k = 0; k < 3; k++) { int c = m.some(20, 8); for (int i = 0; i < c; i++) { float f = i / (c - 1f) * wrap, a = f * 5.2f + k * TAU / 3 + 0.7f * h, q = p * (0.80f + 0.08f * k), tip = 0.30f * (k - 1); X[i] = L + cos(a) * q; Z[i] = sin(a) * q; Y[i] = p * (-0.55f + 0.55f * k + tip * sin(a)) - 0.7f * p * gone * gone; W[i] = 0.17f * p * smooth(wrap * 4) * (1 - gone) * (0.75f + 0.25f * sin(f * 9 + k)); A[i] = 0; B[i] = 1; C[i] = 0; } stroke(m, c, k, k + 5); }
        for (int i = 0, c = m.some(12, 4); i < c; i++) { float a = i * 2.4f, v = 0.6f + 0.6f * rnd(i, 1), y = p * (0.2f + 2.4f * v * h - 4.4f * h * h), q = p * (0.5f + 1.5f * v * h); if (y < -1.1f * p) continue; hue(i); glob(m, L + cos(a) * q, y, sin(a) * q, cos(a) * v, 2.4f * v - 8.8f * h, sin(a) * v, 0.085f * p * (1 - gone), 0.6f, t, i, 6, 1); }
    }

    /** Pigment Storm: the ground is a palette whose colours run round in bands; great brushes ride along its rim and draw them on, and strokes of colour fly up out of it and circle in the air. */
    @Override public void zone(MagicMesh m, float t, float dur, float r) {
        float over = clamp((t - dur + 9) / 9), left = 1 - smooth(over), in = ease(t / 9) * left, s = 0.42f + 0.15f * r; if (in < 0.04f) return; float q = r * in; int n = m.some(50, 20) / 5 * 5, rows = m.some(9, 4);
        for (int i = 0; i <= rows + 2; i++) for (int k = 0; k <= n; k++) {
            float f = Math.min(1, i / (float) rows), a = TAU * (k % n) / n, edge = 1 + 0.035f * sin(a * 5 + 1) + 0.025f * sin(a * 9 - t * 0.05f), o = q * (i <= rows ? f * 0.97f : i == rows + 1 ? 1.0f : 0.99f) * edge, band = a / TAU * COLORS + f * 1.7f - t * 0.028f, b = frac(band), y = s * (i > rows ? i == rows + 1 ? 0.05f : -0.02f : 0.10f + 0.028f * sin(b * PI * 6) * f + 0.02f * sin(f * 9 - t * 0.2f)); int c = Math.floorMod((int) Math.floor(band), COLORS), d = Math.floorMod(c + 1, COLORS); float hair = 0.5f + 0.5f * sin(b * PI * 8), tone = 0.52f + 0.38f * hair;
            int col = blend(blend(LOW[c], HIGH[c], tone), blend(LOW[d], HIGH[d], tone), smooth((b - 0.80f) / 0.20f)); m.node(cos(a) * o, y, sin(a) * o, 0.4f, 0.4f, (i > rows ? blend(col, 0xFF000000, 0.25f) : blend(col, WHITE, 0.22f * hair * smooth(1 - Math.abs(f - 0.6f) * 2))) | 0xFF000000);
        } m.net(MOON, false, n + 1);
        for (int k = 0; k < 4; k++) { int c = m.some(20, 8); float up = smooth((t - 5 - 2 * k) / 9) * left; if (up < 0.05f) continue; for (int i = 0; i < c; i++) { float f = i / (c - 1f), a = k * TAU / 4 + f * 2.9f + t * 0.085f, o = r * mix(0.92f, 0.52f, f), wave = sin(t * 0.13f + k * 1.7f + f * 3); X[i] = cos(a) * o; Z[i] = sin(a) * o; Y[i] = s * (0.12f + (1.9f + 0.35f * wave) * smooth(f) * up); W[i] = s * 0.23f * up * smooth(f * 5) * smooth((1 - f) * 3.5f) + 0.012f * s; A[i] = cos(a) * 0.55f; B[i] = 0.85f; C[i] = sin(a) * 0.55f; } stroke(m, c, k, k); hue(k); float l = X[c - 1] - X[c - 2], u = Y[c - 1] - Y[c - 2], v = Z[c - 1] - Z[c - 2]; glob(m, X[c - 1], Y[c - 1], Z[c - 1], l, u, v, 0.10f * s * up, 0.9f, t, k, 7, 1); }
        for (int k = 0; k < 3; k++) { float a = k * TAU / 3 + 0.075f * t, c = cos(a), d = sin(a), g = ease((t - 2 - 2 * k) / 7) * left, dab = 0.10f * s * Math.abs(sin(t * 0.21f + k)); brush(m, c * 0.88f * r, 0.10f * s + dab, d * 0.88f * r, 0.55f * d + 0.25f * c, 1.0f, -0.55f * c + 0.25f * d, 1.75f * s * g, k * 2); }
        for (int i = 0, c = m.some(12, 4); i < c; i++) { float f = frac(t / 32 + rnd(i, 1)), a = i * 2.4f + t * 0.05f, o = r * (0.25f + 0.6f * rnd(i, 2)); hue(i); glob(m, cos(a) * o, s * (0.1f + 3.2f * f * (1 - f) * (0.6f + 0.6f * rnd(i, 3))), sin(a) * o, 0.2f, 1 - 2 * f, 0, 0.085f * s * in * (0.7f + 0.6f * rnd(i, 4)) * smooth(sin(PI * f) * 3), 0.6f, t, i, 6, 1); }
    }

    /** Colour Splash: a pot of every colour bursts: a crown of paint, strokes that shoot out to all sides in high arcs with their colour before them, and a rain of drops. */
    @Override public void burst(MagicMesh m, float t, float dur, float p) {
        float h = clamp(t / dur), foot = -0.95f * p, gone = smooth((h - 0.70f) / 0.28f);
        float dry = 1 - 0.92f * smooth((h - 0.50f) / 0.17f); for (int k = 0; k < 3; k++) { hue(k == 0 ? 2 : k == 1 ? 0 : 1); crown(m, 0, foot + 0.03f * k * p, 0, 0, 1, 0, (2.1f - 0.55f * k) * p * dry, (0.65f + 0.42f * k) * p * dry, (h - 0.02f * k) * 1.35f, k == 0 ? 6 : 5, k + 3, 1); }
        for (int k = 0, c = m.some(8, 5); k < c; k++) { float a = k * TAU / c + 0.25f * rnd(k, 1), v = 0.8f + 0.4f * rnd(k, 2), head = clamp((h - 0.012f * k) * 1.9f), tail = clamp((h - 0.20f) * 1.75f), cc = cos(a), d = sin(a); if (head - tail < 0.03f) continue; int n = m.some(12, 6);
            for (int i = 0; i < n; i++) { float f = mix(tail, head, i / (n - 1f)), o = p * (0.25f + 2.35f * v * f); X[i] = cc * o; Z[i] = d * o; Y[i] = foot + p * (0.15f + 5.6f * v * f * (1 - f) * (0.75f + 0.35f * rnd(k, 3))); W[i] = p * 0.20f * smooth(i / (n - 1f) * 5 + 0.1f) * smooth(h * 8) * (1 - 0.5f * gone); float tw = 1.3f * f + k; A[i] = -d * cos(tw) + cc * 0.3f * sin(tw); B[i] = 0.9f * sin(tw); C[i] = cc * cos(tw) + d * 0.3f * sin(tw); }
            stroke(m, n, k, k); hue(k); int e = n - 1; glob(m, X[e], Y[e], Z[e], X[e] - X[e - 1], Y[e] - Y[e - 1], Z[e] - Z[e - 1], 0.20f * p * (1 - gone), 0.8f, t, k, 8, 1); }
        for (int i = 0, n = m.some(12, 4); i < n; i++) { float a = i * 2.4f, v = 0.5f + 0.8f * rnd(i, 5), y = foot + p * (0.3f + 5.0f * v * h - 6.0f * h * h), o = p * (0.3f + 2.3f * rnd(i, 6) * ease(h)); hue(i); if (y > foot) glob(m, cos(a) * o, y, sin(a) * o, cos(a) * 0.5f, 5.0f * v - 12 * h, sin(a) * 0.5f, 0.10f * p * (0.6f + 0.7f * rnd(i, 7)) * (1 - gone), 0.5f, t, i, 6, 1); }
    }
}
