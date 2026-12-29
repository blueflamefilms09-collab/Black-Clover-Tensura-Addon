package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Butoh Magic, the high priest's dance: nothing is thrown, every step moves the air. Wide bands that shine in all colours like a soap film follow the hands and feet, and the last step brings the Sea God down as a shaft of white light. */
final class ButohFlow implements FlowTrio {
    private static final int WHITE = 0xFFFFFFFF, CYAN = 0xFF66F2FF, VIOLET = 0xFFB08CFF, ROSE = 0xFFFFA6DC, LIME = 0xFFC8FFB0, GOLD = 0xFFFFE9A0;
    private static final int[] FILM = {CYAN, VIOLET, ROSE, GOLD, LIME, CYAN};
    private static final float[] A = new float[40], B = new float[40], C = new float[40];

    /** The colour of a soap film at f, round and round. */
    private static int film(float f) { f = frac(f) * 5; int i = Math.min(4, (int) f); return blend(FILM[i], FILM[i + 1], smooth(f - i)); }

    /** A band of film through the first n points of X, Y, Z with the half widths W; A, B, C say which way it lies across. See-through in the middle, firm and bright along its two edges. */
    private static void band(MagicMesh m, int n, float hue, float left) {
        for (int i = 0; i < n; i++) { float fade = left * clamp(Math.min(i, n - 1 - i) * 0.45f + 0.05f), f = i / (n - 1f), ex = m.eye(0) - X[i], ey = m.eye(1) - Y[i], ez = m.eye(2) - Z[i], l = Math.max(1e-4f, len(ex, ey, ez)), slant = (ex * A[i] + ey * B[i] + ez * C[i]) / l; for (int k = 0; k < 7; k++) { float e = k / 3f - 1, edge = Math.abs(e); int col = blend(film(hue + f * 0.9f + e * 0.22f + slant * 0.5f), WHITE, k == 0 || k == 6 ? 0.55f : 0.12f); m.node(X[i] + A[i] * W[i] * e, Y[i] + B[i] * W[i] * e, Z[i] + C[i] * W[i] * e, 0.5f, 0.5f, alpha(col, fade * (0.42f + 0.52f * edge * edge))); } } m.net(SOFT, false, 7);
        if (m.some(100, 20) > 40) for (int k = -1; k < 2; k += 2) { for (int i = 0; i < n; i++) m.point(X[i] + A[i] * W[i] * k, Y[i] + B[i] * W[i] * k, Z[i] + C[i] * W[i] * k, 0.05f * W[i] + 0.012f, alpha(WHITE, 0.9f * left * clamp(Math.min(i, n - 1 - i) * 0.45f + 0.05f))); m.ribbon(SOFT, true, 1, 0); }
    }

    private static void bubble(MagicMesh m, float x, float y, float z, float r, float hue, float left) {
        if (r < 0.015f || left < 0.04f) return; axes(m.eye(0) - x, m.eye(1) - y, m.eye(2) - z); int n = m.some(14, 8); for (int k = 0; k < 4; k++) for (int i = 0; i <= n; i++) { float a = TAU * (i % n) / n, q = r * (k == 0 ? 0 : k == 1 ? 0.78f : k == 2 ? 0.96f : 1.06f), c = cos(a) * q, d = sin(a) * q; m.node(x + F[3] * c + F[6] * d, y + F[4] * c + F[7] * d, z + F[5] * c + F[8] * d, 0.5f, 0.5f, alpha(blend(film(hue + (float) (i % n) / n), WHITE, k == 2 ? 0.55f : 0.2f), left * (k == 0 ? 0.10f : k == 1 ? 0.30f : k == 2 ? 0.95f : 0))); } m.net(SOFT, false, n + 1); m.light(x + 0.3f * r, y + 0.45f * r, z + 0.3f * r, 0.45f * r, WHITE, left);
    }

    /** A ring of light round the axis n at x, y, z: thin, in the colours of the film. */
    private static void halo(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float r, float wide, float hue, float left) {
        if (r < 0.03f || left < 0.03f) return; axes(nx, ny, nz); int n = m.some(30, 14); float a0 = F[3], a1 = F[4], a2 = F[5], b0 = F[6], b1 = F[7], b2 = F[8];
        for (int k = 0; k < 3; k++) for (int i = 0; i <= n; i++) { float a = TAU * (i % n) / n, q = r + (k - 1) * wide, c = cos(a) * q, d = sin(a) * q; m.node(x + a0 * c + b0 * d, y + a1 * c + b1 * d, z + a2 * c + b2 * d, 0.5f, 0.5f, alpha(blend(film(hue + (float) (i % n) / n), WHITE, 0.2f), k == 1 ? left : 0)); } m.net(SOFT, true, n + 1);
    }

    /** Dance Strike: a hand sweeps out; three bands of film follow it in one long turn, and the push of the dance runs through them; where it arrives the bands draw a knot round the target and snap open. */
    @Override public void cast(MagicMesh m, float t, float dur, float L, float p, int kind) {
        float arrive = 0.42f * dur, go = clamp(t / arrive), h = clamp((t - arrive) / (dur - arrive)), front = (L + 0.35f * p) * go * (0.55f + 0.45f * go), tail = L * smooth((h - 0.02f) * 1.9f), left = 1 - smooth((h - 0.50f) / 0.35f), knot = ease(h * 3.5f); int n = 26;
        for (int k = 0; k < 3; k++) { if (left < 0.04f) break; float turn = k * TAU / 3;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), x = mix(tail, front, f), near = clamp((x - L + 0.9f * p) / (0.9f * p)) * knot, a = turn + x / p * 0.95f - t * 0.30f + near * 2.2f, q = p * (0.30f + 0.34f * sin(PI * clamp(x / L))) * smooth(x * 3 / p) + near * p * (0.38f + 0.5f * smooth((h - 0.35f) * 3)); X[i] = x; Y[i] = cos(a) * q; Z[i] = sin(a) * q; W[i] = p * 0.24f * sin(PI * clamp(0.10f + 0.85f * f)); float l = 0.75f + 0.25f * sin(a * 0.7f + k); A[i] = (float) Math.sqrt(1 - l * l); B[i] = -sin(a) * l; C[i] = cos(a) * l; } band(m, n, k * 0.33f + t * 0.03f, left); }
        if (h <= 0) { m.halo(front, 0, 0, 0.3f * p, 0.8f * p, alpha(CYAN, 0.6f)); halo(m, front, 0, 0, 1, 0, 0, 0.45f * p, 0.09f * p, t * 0.05f, 0.9f); }
        for (int i = 0, c = m.some(3, 1); i < c; i++) { float at = L * (0.25f + 0.25f * i), e = clamp((front - at) / (2.2f * p)); if (front > at && e < 1) halo(m, at, 0, 0, 1, 0, 0, p * (0.35f + 0.75f * ease(e)), 0.08f * p, i * 0.3f, 0.8f * (1 - e)); }
        if (h > 0) { m.light(L, 0, 0, 1.2f * p, WHITE, clamp(1 - h * 5)); for (int i = 0; i < 2; i++) { float e = clamp(h * 2.2f - 0.35f * i); if (e > 0 && e < 1) halo(m, L, 0, 0, 1, 0.25f - 0.5f * i, 0.15f, p * (0.3f + 1.6f * ease(e)), 0.13f * p, i * 0.4f, 1 - e); } }
        for (int i = 0, c = m.some(10, 4); i < c; i++) { float f = (i + 0.5f) / c, e = (t - arrive * f) / (0.55f * dur); if (e <= 0 || e >= 1) continue; bubble(m, L * f + p * (rnd(i, 1) - 0.5f), p * ((rnd(i, 2) - 0.5f) * 1.1f + 0.7f * e), p * (rnd(i, 3) - 0.5f) * 1.1f, p * (0.08f + 0.10f * rnd(i, 4)) * smooth(e * 5) * (1 - smooth((e - 0.8f) * 5)), i * 0.37f, 1); }
    }

    /** The stage: four wide bands turn round the dancer, dipping and rising like sleeves with nobody in them; every step sends rings of colour out over the ground, and bubbles go up. */
    @Override public void zone(MagicMesh m, float t, float dur, float r) {
        float over = clamp((t - dur + 10) / 10), left = 1 - smooth(over), s = 0.42f + 0.15f * r, g = ease(t / 9); int n = 30;
        for (int k = 0, b = m.some(4, 3); k < b; k++) { float far = r * (k % 2 == 0 ? 0.88f : 0.55f), high = s * (k % 2 == 0 ? 0.85f : 1.55f), dir = k % 2 == 0 ? 1 : -1.3f, span = (k % 2 == 0 ? 2.5f : 3.0f) * g;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), a = dir * (t * 0.055f - span * f) + k * PI * 0.5f, dip = sin(f * 7 - t * 0.12f + k * 1.7f), q = far * (1 + 0.10f * sin(f * 5 + t * 0.07f + k)), l = 0.35f * cos(f * 6 - t * 0.10f + k); X[i] = cos(a) * q; Z[i] = sin(a) * q; Y[i] = high * (0.95f + 0.42f * dip) + 0.15f * s; W[i] = s * 0.38f * sin(PI * clamp(0.06f + 0.88f * f)) * g; float u = (float) Math.sqrt(1 - l * l); A[i] = cos(a) * l; B[i] = u; C[i] = sin(a) * l; } band(m, n, k * 0.25f + t * 0.012f, left); }
        for (int i = 0; i < 4; i++) { float e = frac(t * 0.030f + i * 0.25f); halo(m, 0, 0.05f + 0.01f * i, 0, 0, 1, 0, r * (0.10f + 0.90f * e), 0.10f * s, e * 0.8f + i * 0.2f, smooth(e * 6) * (1 - smooth((e - 0.6f) / 0.4f)) * left * g); }
        halo(m, 0, 0.04f, 0, 0, 1, 0, r, 0.07f * s, t * 0.01f, 0.9f * left * g);
        for (int i = 0, c = m.some(11, 5); i < c; i++) { float f = frac(t * 0.013f * (0.7f + 0.6f * rnd(i, 1)) + rnd(i, 2)), a = i * 2.4f + 0.5f * sin(t * 0.05f + i), q = r * (0.2f + 0.75f * rnd(i, 3)); bubble(m, cos(a) * q, 0.1f + 2.6f * s * f, sin(a) * q, s * (0.10f + 0.16f * rnd(i, 4)) * smooth(f * 7) * (1 - smooth((f - 0.88f) * 8)), i * 0.3f + t * 0.01f, left * g); }
    }

    /** Descent of the Sea God: the dancer stands still, a shaft of white light falls on that spot, rings of cyan and violet run down along it, and where it meets the ground the shock runs out and white bubbles rise. */
    @Override public void burst(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), fall = clamp(e / 0.16f), h = clamp((e - 0.16f) / 0.84f), thin = 1 - smooth((h - 0.40f) / 0.38f), foot = -0.95f * p, top = foot + 5.2f * p, low = mix(top, foot, fall * fall), r = 0.62f * p * thin * (1 + 0.12f * sin(t * 1.7f) * (1 - h)); int n = m.some(20, 10);
        if (thin > 0.03f) { for (int s = 0; s < 3; s++) { float q0 = s == 0 ? 0.22f : s == 1 ? 0.62f : 1.15f; for (int k = 0; k < 5; k++) for (int i = 0; i <= n; i++) { float f = k / 4f, a = TAU * (i % n) / n, q = r * q0 * (1 + (k == 0 ? 0.35f : 0)), c = cos(a), d = sin(a); m.node(c * q, mix(low, top, f), d * q, 0.5f, 0.5f, alpha(s == 0 ? WHITE : blend(film((i % n) / (float) n + f * 0.6f - t * 0.05f), WHITE, s == 1 ? 0.30f : 0.05f), (s == 0 ? 0.95f : (s == 1 ? 0.62f : 0.50f) * (0.55f + 0.45f * sin((i % n) * TAU * 3 / n + t * 0.35f * (s == 1 ? 1 : -1)))) * (1 - smooth((f - 0.55f) / 0.45f)))); } m.net(SOFT, s == 0, n + 1); }
            for (int i = 0, c = m.some(6, 3); i < c; i++) { float f = frac(i / (float) c - t * 0.09f), y = mix(foot, top, f); if (y < low) continue; halo(m, 0, y, 0, 0.10f * sin(i * 2f), 1, 0.10f * cos(i * 2f), r * (1.75f + 0.5f * sin(i * 1.7f)), 0.11f * p, i * 0.23f, (1 - f) * thin); } m.light(0, low + 0.2f * p, 0, 1.3f * p, WHITE, 0.9f * thin); }
        if (h > 0) {
            for (int i = 0; i < 3; i++) { float o = clamp(h * 1.8f - 0.16f * i); if (o > 0 && o < 1) halo(m, 0, foot + 0.06f * p, 0, 0, 1, 0, p * (0.5f + 2.4f * ease(o)), 0.17f * p, i * 0.3f, 1 - o); }
            int c = 18; for (int k = 0; k < 3; k++) { float go = ease(h * 2.4f), left = 1 - smooth((h - 0.55f) / 0.35f); if (left < 0.04f) break; for (int i = 0; i < c; i++) { float f = i / (c - 1f), a = k * TAU / 3 + 3.6f * f + 1.6f * go, q = p * (0.75f + 1.05f * go * (0.6f + 0.4f * f)), l = 0.5f; X[i] = cos(a) * q; Z[i] = sin(a) * q; Y[i] = foot + p * (0.35f + 1.7f * f * go + 0.18f * sin(f * 8 + t * 0.3f)); W[i] = 0.26f * p * sin(PI * clamp(0.08f + 0.85f * f)) * smooth(h * 8); A[i] = cos(a) * l; B[i] = 0.866f; C[i] = sin(a) * l; } band(m, c, k * 0.33f + t * 0.03f, left); }
            for (int i = 0, b = m.some(12, 5); i < b; i++) { float a = i * 2.4f, q = p * (0.35f + 1.9f * ease(h * 1.6f) * (0.3f + 0.7f * rnd(i, 1))), v = clamp(h * 1.2f - 0.2f * rnd(i, 5)); bubble(m, cos(a) * q, foot + p * (0.10f + 2.3f * v * (0.4f + 0.8f * rnd(i, 2))), sin(a) * q, p * (0.10f + 0.17f * rnd(i, 3)) * smooth(v * 6) * (1 - smooth((v - 0.80f) * 5)), i * 0.31f, 1); }
        }
    }
}
