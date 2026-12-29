package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowWet.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Copper Magic: orange metal, polished, that carries a current: wire that runs, coils that wind themselves, plates with green rust in their seams, and gold sparks that jump wherever two pieces of it come close. */
final class CopperFlow implements FlowTrio {
    private static final int DARK = 0xFF84300E, COPPER = 0xFFFFA66A, SUN = 0xFFFFF4DE, RUSTD = 0xFF1F6E5C, RUST = 0xFF86DCBE, DEEP = 0xFFB04A08, GOLD = 0xFFFFC23A, CORE = 0xFFFFFCE0;
    private static void copper() { dye(DARK, COPPER, SUN); }

    /** A wire wound round the way from one point along d: {@code turns} times, {@code g} 0..1 of it done. */
    private static void coil(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float r0, float r1, float half, float turns, float turn, float g, int points, int sides, float left) {
        if (g < 0.03f || left < 0.04f || half < 0.005f) return; axes(dx, dy, dz); int n = Math.min(40, Math.max(10, m.some(points, 12)));
        for (int i = 0; i < n; i++) { float f = i / (n - 1f) * g, a = turn + f * turns * TAU, q = mix(r0, r1, f), c = cos(a) * q, d = sin(a) * q; X[i] = x + dx * f + F[3] * c + F[6] * d; Y[i] = y + dy * f + F[4] * c + F[7] * d; Z[i] = z + dz * f + F[5] * c + F[8] * d; W[i] = half * (i == 0 || i == n - 1 ? 0.3f : 1); } rope(m, n, sides, left);
    }
    private static void spark(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float wild, float half, int seed, float on) { arc(m, x0, y0, z0, x1, y1, z1, 8, wild, half, seed, 1, on, DEEP, GOLD, CORE); }
    /** A piece of copper plate that turns over in the air; every third is green with rust. */
    private static void plate(MagicMesh m, float x, float y, float z, float s, float turn, int salt) { if (s < 0.02f) return; float a = cos(turn), b = sin(turn), c = cos(turn * 0.7f + salt), d = sin(turn * 0.7f + salt); box(m, x, y, z, a * s, b * c * s, b * d * s, -b * s * 0.7f, a * c * s * 0.7f, a * d * s * 0.7f, 0, -d * s * 0.13f, c * s * 0.13f, salt % 3 == 0 ? RUSTD : DARK, salt % 3 == 0 ? RUST : COPPER, 1); }

    /** Copper Strike: a slug of copper with a coil round it flies out and unrolls a wire behind itself; when it hits, the wire whips round the target, and then the current comes. */
    @Override public void cast(MagicMesh m, float t, float dur, float L, float p, int kind) {
        float arrive = 0.42f * dur, go = clamp(t / arrive), h = clamp((t - arrive) / (dur - arrive)), x = L * go * (0.55f + 0.45f * go), wind = ease(h * 4), shock = clamp((h - 0.20f) / 0.40f), dull = smooth((h - 0.62f) / 0.38f), in = smooth(go * 6), foot = -0.95f * p; int k = (int) (t * 0.9f); copper();
        float tail = L * smooth((h - 0.05f) * 3.5f); if (x - tail > 0.3f * p) { int n = Math.max(8, m.some(26, 9)); for (int i = 0; i < n; i++) { float f = i / (n - 1f), at = mix(tail, x - (h > 0 ? 0 : 0.45f * p), f), w = 0.10f * p * (1 - 0.6f * f) * smooth(at / p) * smooth((1 - f) * 5); X[i] = at; Y[i] = sin(at * 2.6f / p - t * 0.7f) * w - 0.12f * p * sin(PI * f); Z[i] = cos(at * 2.6f / p - t * 0.7f) * w; W[i] = 0.045f * p; } rope(m, n, 5, 1); for (int q = 0; q < 2; q++) { int a = (k * 5 + q * 11) % (n - 5), b = a + 5; float ax = X[a], ay = Y[a], az = Z[a], bx = X[b], by = Y[b], bz = Z[b]; spark(m, ax, ay, az, bx, by, bz, 0.32f * p, 0.022f * p, k * 3 + q, 0.95f); } }
        if (h <= 0) {
            float spin = t * 0.8f; m.halo(x, 0, 0, 0.4f * p, 0.9f * p * in, alpha(GOLD, 0.35f)); for (int i = 0; i < 7; i++) { X[i] = x + p * (i == 0 ? -0.46f : i == 1 ? -0.44f : i == 2 ? 0.02f : i == 3 ? 0.10f : i == 4 ? 0.12f : i == 5 ? 0.34f : 0.46f); Y[i] = Z[i] = 0; W[i] = p * in * (i == 0 ? 0.02f : i < 3 ? 0.17f : i == 3 ? 0.18f : i == 4 ? 0.27f : i == 5 ? 0.20f : 0.02f); } rope(m, 7, 10, 1);
            coil(m, x - 0.42f * p, 0, 0, 0.48f * p, 0, 0, 0.21f * p * in, 0.21f * p * in, 0.045f * p, 4.5f, spin, 1, 30, 5, 1); for (int q = 0; q < 2; q++) { float a = spin + q * PI + k; spark(m, x + 0.3f * p, cos(a) * 0.2f * p, sin(a) * 0.2f * p, x - 0.7f * p, cos(a + 1) * 0.35f * p, sin(a + 1) * 0.35f * p, 0.3f * p, 0.022f * p, k + q * 7, 0.9f); }
        } else {
            float drop = 0.9f * p * dull * dull; float rust = smooth((dull - 0.10f) * 4); dye(blend(DARK, RUSTD, rust), blend(COPPER, RUST, rust), SUN); coil(m, L, foot + 0.25f * p - 0.2f * drop, 0, 0, 1.55f * p - drop, 0, 0.78f * p, 0.70f * p * (1 + 0.3f * dull), 0.060f * p * (1 - 0.95f * smooth((dull - 0.6f) / 0.4f)), 4.2f, 2 * h, wind, 40, 5, 1); copper();
            if (shock > 0 && shock < 1) { float on = sin(PI * clamp(shock * 1.1f)); m.light(L, 0, 0, 1.2f * p, GOLD, 0.7f * clamp(1 - shock * 2.5f)); for (int q = 0; q < 5; q++) { float a = q * 2.4f + k * 1.7f, b = a + 1.5f + rnd(q, k), y0 = foot + p * (0.3f + 1.4f * rnd(q, k + 1)), y1 = foot + p * (0.3f + 1.4f * rnd(q, k + 2)); spark(m, L + cos(a) * 0.8f * p, y0, sin(a) * 0.8f * p, L + cos(b) * 0.9f * p, y1, sin(b) * 0.9f * p, 0.5f * p, 0.030f * p, k * 7 + q, on); } }
            sparks(m, L, 0, 0, 1.7f * p, h * 1.9f, 14, 4, CORE, GOLD); for (int i = 0, n = m.some(10, 4); i < n; i++) { float a = i * 2.4f, v = 0.5f + 0.6f * rnd(i, 1), y = p * (1.6f * v * h - 3.4f * h * h); plate(m, L + cos(a) * p * (0.3f + 1.5f * v * h), Math.max(foot, y), sin(a) * p * (0.3f + 1.5f * v * h), 0.12f * p * (1 - smooth((h - 0.7f) / 0.3f)), 7 * h + i, i); }
        }
    }

    /** Conduction Field: plates of copper lay themselves into a ring, wire winds inward over the ground, rods stand up with coils on them, and the current jumps from ball to ball. */
    @Override public void zone(MagicMesh m, float t, float dur, float r) {
        float over = clamp((t - dur + 9) / 9), left = 1 - smooth(over), s = 0.42f + 0.15f * r; if (left < 0.03f) return; int c = Math.max(10, Math.min(m.some(18, 10), Math.round(r * 5))), k = (int) (t / 2.5f); copper();
        for (int i = 0; i < c; i++) {                                                           // the plates
            float g = ease((t - 0.35f * i) / 6) * left; if (g < 0.05f) continue; float a0 = i * TAU / c + 0.022f, a1 = (i + 1) * TAU / c - 0.022f, lift = 0.10f * s + 0.9f * s * (1 - g) * (t < dur * 0.5f ? 1 : -0.3f), hum = 0.025f * s * sin(t * 0.9f + i * 1.7f);
            for (int e = 0; e < 5; e++) { for (int j = 0; j <= 2; j++) { float a = mix(a0, a1, j / 2f), q = r * (e < 2 ? 0.80f : e == 2 ? 0.84f : e == 3 ? 0.98f : 1.0f), y = e == 0 ? -0.02f : e == 1 ? lift + hum : e < 4 ? lift + hum + 0.05f * s : e == 4 ? lift + hum : 0, px = cos(a) * q, pz = sin(a) * q; int col = wet(m, px, y, pz, e < 2 ? -cos(a) : e > 3 ? cos(a) : 0.25f * sin(i * 2.1f), 1, e < 2 ? -sin(a) : e > 3 ? sin(a) : 0.25f * cos(i * 2.1f), 1); if (j != 1 || e == 1 || e == 4) col = blend(col, i % 3 == 0 ? RUST : DARK, i % 3 == 0 ? 0.65f : 0.4f); m.node(px, Math.max(-0.03f, y), pz, 0.4f, 0.4f, col | 0xFF000000); } }
            m.net(MOON, false, 3); for (int j = 0; j <= 1; j++) for (int e = 0; e < 2; e++) { float a = mix(a0, a1, j), q = r; m.node(cos(a) * q, e == 0 ? -0.03f : lift + hum, sin(a) * q, 0.4f, 0.4f, wet(m, cos(a) * q, 0.1f, sin(a) * q, cos(a), 0, sin(a), 1)); } m.net(MOON, false, 2);
        }
        float lay = ease((t - 3) / 14) * left; if (lay > 0.05f) { int n = Math.max(14, m.some(40, 14)); for (int i = 0; i < n; i++) { float f = i / (n - 1f) * lay, a = f * 2.6f * TAU, q = r * (0.80f - 0.62f * f); X[i] = cos(a) * q; Z[i] = sin(a) * q; Y[i] = 0.07f * s; W[i] = 0.055f * s * (i == n - 1 ? 0.3f : 1); } rope(m, n, 5, 1); }
        int rods = r < 2.2f ? 4 : 6; float high = 1.75f * s;
        for (int i = 0; i < rods; i++) { float a = i * TAU / rods + 0.3f, x = cos(a) * r * 0.90f, z = sin(a) * r * 0.90f, g = ease((t - 4 - i) / 7) * left; if (g < 0.05f) continue; for (int j = 0; j < 4; j++) { X[j] = x; Z[j] = z; Y[j] = high * g * j / 3f; W[j] = s * (j == 0 ? 0.13f : 0.060f); } rope(m, 4, 6, 1); coil(m, x, 0.35f * s * g, z, 0, 0.95f * s * g, 0, 0.13f * s, 0.13f * s, 0.040f * s, 5, 0, g, 28, 4, 1); glob(m, x, high * g + 0.08f * s, z, 0, 1, 0, 0.17f * s * g, 0, 0, i, 8, 1); }
        float live = smooth((t - 13) / 5) * left; if (live > 0.05f) {
            for (int q = 0; q < 3; q++) { int i = (k * 2 + q * 2) % rods, j = (i + 1) % rods; float a = i * TAU / rods + 0.3f, b = j * TAU / rods + 0.3f, on = live * (0.55f + 0.45f * rnd(q, k)); spark(m, cos(a) * r * 0.9f, high + 0.1f * s, sin(a) * r * 0.9f, cos(b) * r * 0.9f, high + 0.1f * s, sin(b) * r * 0.9f, 0.11f * r, 0.045f * s, k * 5 + q, on); m.halo(cos(a) * r * 0.9f, high + 0.08f * s, sin(a) * r * 0.9f, 0.2f * s, 0.55f * s, alpha(GOLD, 0.55f * on)); }
            for (int q = 0; q < 3; q++) { float a = 2.4f * q + k * 1.9f, b = a + 1.0f, e = r * (0.25f + 0.35f * rnd(q, k)); spark(m, cos(a) * r * 0.82f, 0.12f * s, sin(a) * r * 0.82f, cos(b) * e, 0.10f * s, sin(b) * e, 0.4f * s, 0.032f * s, k * 3 + q + 40, live * 0.85f); }
        }
    }

    /** Voltaic Pulse: a coil springs open round the body, plates break out of the ground, and the whole charge goes out at once in arcs to all sides. */
    @Override public void burst(MagicMesh m, float t, float dur, float p) {
        float h = clamp(t / dur), out = ease(h * 3.2f), foot = -0.95f * p, gone = smooth((h - 0.60f) / 0.38f); int k = (int) (t * 0.8f); copper(); m.light(0, 0, 0, 1.6f * p, GOLD, 0.8f * clamp(1 - h * 4));
        float r = p * (0.45f + 0.95f * out) * (1 + 0.08f * sin(h * 26) * (1 - h)), fall = 1.2f * p * gone * gone; for (int q = 0; q < 2; q++) coil(m, 0, foot + 0.12f * p, 0, 0, (0.4f + 1.75f * out) * p - fall, 0, r * 1.12f, r * 0.72f, 0.070f * p * (1 - 0.95f * gone), 2.6f, q * PI + 1.6f * out, smooth(h * 7), 38, 6, 1);
        for (int i = 0, n = m.some(9, 5); i < n; i++) { float a = i * TAU / n + 0.2f, c = cos(a), d = sin(a), g = ease((h - 0.02f * (i % 3)) * 6) * (1 - smooth((h - 0.50f) / 0.35f)), lean = 0.55f, l = p * (0.55f + 0.25f * rnd(i, 1)) * g, q = p * 1.70f; if (g < 0.05f) continue; float ux = c * sin(lean), uy = cos(lean), uz = d * sin(lean); boolean green = i % 3 == 0; box(m, c * q + ux * l * 0.5f, foot + uy * l * 0.5f, d * q + uz * l * 0.5f, ux * l * 0.55f, uy * l * 0.55f, uz * l * 0.55f, -d * 0.36f * p, 0, c * 0.36f * p, c * uy * 0.05f * p, -sin(lean) * 0.05f * p, d * uy * 0.05f * p, green ? RUSTD : DARK, green ? RUST : COPPER, 1); }
        float on = clamp(h * 12) * (1 - smooth((h - 0.42f) / 0.28f)); if (on > 0.04f) { for (int i = 0; i < 8; i++) { float a = i * TAU / 8 + 0.35f * rnd(i, k), q = p * (1.2f + 1.5f * out) * (0.8f + 0.35f * rnd(i, k + 3)), y = i % 2 == 0 ? foot + 0.10f * p : p * (0.7f * rnd(i, k + 5) - 0.1f); spark(m, cos(a) * r * 0.9f, p * (0.6f * rnd(i, 2) - 0.3f), sin(a) * r * 0.9f, cos(a + 0.2f) * q, y, sin(a + 0.2f) * q, 0.38f * p, 0.042f * p, k * 9 + i, on * (0.6f + 0.4f * rnd(i, k + 7))); } }
        sparks(m, 0, 0, 0, 2.6f * p, h * 1.4f, 26, 5, CORE, GOLD); ripple(m, 0, foot + 0.05f * p, 0, 0, 1, 0, 2.8f * p, h * 1.8f, GOLD);
        for (int i = 0, n = m.some(18, 7); i < n; i++) { float a = i * 2.4f, v = 0.6f + 0.7f * rnd(i, 4), d = p * (0.5f + 2.0f * v * ease(h * 1.2f)), y = p * (0.2f + 2.8f * v * h - 5.2f * h * h); plate(m, cos(a) * d, Math.max(foot + 0.03f * p, y), sin(a) * d, 0.15f * p * (0.7f + 0.5f * rnd(i, 6)) * (1 - smooth((h - 0.72f) / 0.28f)), 6 * Math.min(h, 0.7f) + i, i); }
    }
}
