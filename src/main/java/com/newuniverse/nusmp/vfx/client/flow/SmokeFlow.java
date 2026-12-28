package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSoft.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Smoke Magic, after Lotus Whomalt: heavy dark smoke that rolls and curls, has weight, holds and takes the breath away. */
final class SmokeFlow implements FlowTrio {
    private static final int DARK = 0xFF29262F, MID = 0xFF56515E, PALE = 0xFFC2BCCA, EMBER = 0xFFFF9A4A;

    /** A billow: a dark thick body that rolls, and a paler one that climbs over its lit side. */
    private static void billow(MagicMesh m, float x, float y, float z, float r, float thick, float tint, int seed, float t) {
        if (thick < 0.03f) return; int hi = blend(MID, PALE, tint);
        puff(m, x, y, z, r * 1.18f, DARK, blend(DARK, hi, 0.55f), 0.97f * thick, seed, t);
        float a = seed * 2.4f + t * 0.05f, o = r * 0.36f; puff(m, x + cos(a) * o, y + o * 0.75f, z + sin(a) * o, r * 0.70f, MID, hi, 0.72f * thick, seed + 5, t);
    }
    /** A tendril that ends in a curl, from a point outward along (cx, cz) and up. */
    private static void curl(MagicMesh m, float x, float y, float z, float ox, float oy, float oz, float l, float w, float phase, float thick) {
        axes(ox, oy, oz); float ux = F[0], uy = F[1], uz = F[2], vx = F[6], vy = F[7], vz = F[8]; int n = 13; float px = x, py = y, pz = z;
        for (int i = 0; i < n; i++) { float f = i / (n - 1f), a = 0.5f * sin(phase + f * 3) + 5.6f * f * f * f, c = cos(a) * l / n * (1.35f - 0.75f * f), s = sin(a) * l / n * (1.35f - 0.75f * f); X[i] = px; Y[i] = py; Z[i] = pz; W[i] = w * (1 - 0.72f * f); A[i] = i == 0 ? 0 : 1 - 0.5f * f * f; px += ux * c + vx * s; py += uy * c + vy * s; pz += uz * c + vz * s; }
        tube(m, n, DARK, PALE, thick);
    }

    /** An arm of smoke rolls out of the hand, its billows turning over each other, curls thrown off its back; at the target it swallows it. */
    @Override public void cast(MagicMesh m, float t, float dur, float L, float p, int kind) {
        float arrive = 0.42f * dur, go = clamp(t / arrive), h = clamp((t - arrive) / (dur - arrive)), head = L * go, left = 1 - smooth((h - 0.45f) / 0.55f), back = Math.min(head, 4.6f * p) * (1 - 0.55f * smooth(h * 1.4f)); int n = m.some(17, 7);
        for (int i = 0; i < n; i++) {
            float f = i / (n - 1f), x = head - back * (1 - f), a = i * 2.39996f - t * 0.24f, size = p * (0.20f + 0.40f * f) * smooth((x - 0.3f) / 0.8f) * (1 + 0.25f * h), q = p * 0.24f * (0.4f + 0.6f * f); if (size < 0.03f) continue;
            billow(m, x, cos(a) * q, sin(a) * q, size, left * (0.62f + 0.38f * f), 0.35f + 0.5f * rnd(i, 1), i, t);
        }
        for (int i = 0, k = m.some(5, 3); i < k; i++) { float f = (i + 0.7f) / k, x = head - back * (1 - f), a = i * 2.4f + 0.7f; if (x > 0.7f) curl(m, x, cos(a) * 0.2f * p, sin(a) * 0.2f * p, -0.75f, cos(a) * 0.8f + 0.35f, sin(a) * 0.8f, 1.35f * p, 0.13f * p, t * 0.12f + i, 0.6f * left); }
        if (h < 0.3f) m.light(head + 0.15f * p, 0, 0, 0.34f * p, EMBER, 0.7f * (1 - h / 0.3f) * smooth(t / 3));
        if (h <= 0) return;
        for (int i = 0, k = m.some(13, 7); i < k; i++) { float g = ease(h * 2.6f - 0.05f * (i % 4)), a = i * 2.39996f + t * 0.03f, u = 1 - 2 * (i + 0.5f) / k, w = (float) Math.sqrt(1 - u * u), q = p * (0.75f + 0.55f * h) * g; billow(m, L + cos(a) * w * q, u * 0.95f * p * g + 0.5f * p * h * h, sin(a) * w * q, p * (0.34f + 0.26f * g), left * smooth(h * 8), rnd(i, 4), i + 30, t); }
        for (int i = 0, k = m.some(6, 3); i < k; i++) { float a = i * TAU / k + 0.4f; curl(m, L + cos(a) * 0.6f * p, 0.2f * p * sin(i * 2f), sin(a) * 0.6f * p, cos(a), 0.55f, sin(a), 1.6f * p * ease(h * 2), 0.15f * p, t * 0.1f + i * 2, 0.55f * left * smooth(h * 5)); }
    }

    /** Degenerate King's Smoke Prison: a wall of dark cloud closes round the place and leans in over it, ribs of smoke run down its inside, only the middle of the roof stays open. */
    @Override public void zone(MagicMesh m, float t, float dur, float r) {
        float in = ease(t / 12), left = 1 - smooth((t - dur + 10) / 9), on = in * left, s = 0.42f + 0.15f * r; if (on < 0.03f) return;
        for (int i = 0, n = m.some(7, 3); i < n; i++) { float a = i * 2.4f + t * 0.02f, q = r * (0.25f + 0.4f * rnd(i, 12)); puff(m, cos(a) * q, 0.12f * s, sin(a) * q, s * 0.75f, DARK, PALE, 0.38f * on, i + 70, t); }
        for (int i = 0, n = m.some(9, 4); i < n; i++) { float a = i * TAU / n + 0.3f - t * 0.010f, q = r * 0.80f, f = frac(t * 0.018f + rnd(i, 8)); curl(m, cos(a) * q, s * 2.5f * (1 - 0.35f * f), sin(a) * q, -cos(a) * 0.35f + sin(a) * 0.5f, -0.8f, -sin(a) * 0.35f - cos(a) * 0.5f, 2.0f * s, 0.14f * s, i * 2 + t * 0.05f, 0.5f * on * sin(PI * f)); }
        for (int row = 0; row < 3; row++) for (int i = 0, n = m.some(row == 0 ? 16 : row == 1 ? 14 : 10, row == 0 ? 7 : row == 1 ? 6 : 4); i < n; i++) {
            float g = ease((t - 4 * row - 3 * rnd(i, row)) / 9), a = (i + 0.5f * row) * TAU / n + t * (row % 2 == 0 ? 0.012f : -0.009f), q = r * (row == 0 ? 1.0f : row == 1 ? 0.95f : 0.74f), y = s * (0.35f + 1.02f * row) * (0.5f + 0.5f * g) + 0.06f * s * sin(t * 0.06f + i), size = Math.max(s * 0.72f, r * TAU / n * (row == 2 ? 0.62f : 0.68f)) * (0.86f + 0.28f * rnd(i, 5 + row)) * (0.4f + 0.6f * g);
            billow(m, cos(a) * q, y, sin(a) * q, Math.min(size, s * 1.25f), g * left * (row == 2 ? 0.80f : 1), 0.20f + 0.25f * row + 0.3f * rnd(i, 9), i + row * 20, t);
        }
    }

    /** Smoke Binding Cross Prison: bands of smoke cross over the target from four sides and hold it, billows close in underneath; then all of it blows apart. */
    @Override public void burst(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), foot = -0.95f * p, in = ease(e / 0.20f), blow = ease((e - 0.62f) / 0.38f), left = 1 - smooth((e - 0.62f) / 0.36f);
        for (int c = 0, k = m.some(6, 4); c < k; c++) {                                                                   // the bands: each comes from outside, crosses the body aslant and goes on round it
            float a0 = c * TAU / k + 0.4f, up = c % 2 == 0 ? 1 : -1; int n = 16; for (int i = 0; i < n; i++) { float f = i / (n - 1f) * in, a = a0 + f * 3.9f, q = p * (mix(2.1f, 0.58f, smooth(f * 2.6f)) + 1.3f * blow); X[i] = cos(a) * q; Y[i] = foot + p * (0.92f + up * mix(-0.55f, 0.50f, f)) + 0.5f * p * blow; Z[i] = sin(a) * q; W[i] = p * (0.27f + 0.05f * sin(f * 9 - t * 0.3f) + 0.12f * blow) * smooth((1 - i / (n - 1f)) * 6 + 0.25f); A[i] = smooth(i / 3f); }
            tube(m, n, DARK, PALE, 0.95f * left);
        }
        for (int i = 0, k = m.some(11, 6); i < k; i++) { float g = ease((e - 0.02f * (i % 4)) / 0.22f), a = i * TAU / k - t * 0.03f, q = p * (mix(1.7f, 0.92f, g) + 1.5f * blow); billow(m, cos(a) * q, foot + p * (0.28f + 0.22f * rnd(i, 3)) + 0.4f * p * blow, sin(a) * q, p * (0.42f + 0.25f * blow), g * left, 0.25f + 0.5f * rnd(i, 4), i, t); }
        for (int i = 0, k = m.some(3, 2); i < k; i++) { float a = i * TAU / k + 1; curl(m, cos(a) * p * (0.9f + blow), foot + 0.45f * p, sin(a) * p * (0.9f + blow), cos(a) * 0.9f, 0.55f, sin(a) * 0.9f, 1.5f * p * in, 0.15f * p, t * 0.09f + i, 0.6f * left); }
        if (blow > 0 && blow < 1) ripple(m, 0, foot + 0.4f * p, 0, 0, 1, 0, 2.4f * p, blow * 1.3f, PALE);
    }
    /** At a cast: smoke rolls low round the feet. */
    @Override public void armour(MagicMesh m, float t, float dur, float r) {
        float on = smooth(t / 4) * (1 - smooth((t - dur + 10) / 10)), s = 0.24f + 0.10f * r;
        for (int i = 0, n = m.some(8, 5); i < n; i++) { float a = i * TAU / n - t * 0.05f, q = r * (0.55f + 0.45f * ease(t / dur)); billow(m, cos(a) * q, s * (0.45f + 0.25f * (i % 2)), sin(a) * q, s * (0.8f + 0.4f * rnd(i, 1)), 0.8f * on, 0.3f + 0.5f * rnd(i, 2), i, t); }
        for (int i = 0, n = m.some(3, 2); i < n; i++) { float a = i * TAU / n + 1 - t * 0.05f; curl(m, cos(a) * r * 0.8f, 0.2f, sin(a) * r * 0.8f, cos(a) * 0.5f, 0.85f, sin(a) * 0.5f, 0.9f * s + 0.5f, 0.07f, i * 2 + t * 0.1f, 0.5f * on); }
    }
}
