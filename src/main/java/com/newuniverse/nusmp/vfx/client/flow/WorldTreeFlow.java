package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowWet.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** World Tree Magic, Vangeance's: ancient wood with green light that runs in it, roots that hold and drink, and branches that close over the place like the roof of a hall. */
final class WorldTreeFlow implements FlowTrio {
    private static final int BARKD = 0xFF3A2413, BARK = 0xFFB08858, SAP = 0xFF3CE08A, PALE = 0xFFE4FFE8, LEAFD = 0xFF0E7A44, LEAF = 0xFF8CF5A0, GOLD = 0xFFF2FF9C;

    /** A leaf with a fold in its middle, from its stalk along d; {@code w} the way it lies across. */
    private static void leaf(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float wx, float wy, float wz, float l, float lit) {
        if (l < 0.015f) return; float a = l / Math.max(1e-4f, len(dx, dy, dz)), b = 0.34f * l / Math.max(1e-4f, len(wx, wy, wz)), nx = dy * wz - dz * wy, ny = dz * wx - dx * wz, nz = dx * wy - dy * wx, k = Math.max(1e-4f, len(nx, ny, nz)); if (ny < 0) k = -k; nx /= k; ny /= k; nz /= k; dx *= a; dy *= a; dz *= a; wx *= b; wy *= b; wz *= b; float ux = wx / b, uy = wy / b, uz = wz / b, f = 0.12f * l;
        for (int s = -1; s <= 1; s += 2) { int c = blend(shade(LEAFD, LEAF, nx + 0.6f * s * ux, ny + 0.6f * s * uy, nz + 0.6f * s * uz), GOLD, lit * (s > 0 ? 0.55f : 0.25f)) | 0xFF000000; m.node(x, y, z, 0.4f, 0.4f, c); m.node(x + dx * 0.45f + wx * s, y + dy * 0.45f + wy * s, z + dz * 0.45f + wz * s, 0.4f, 0.4f, c); m.node(x + dx * 0.5f + nx * f, y + dy * 0.5f + ny * f, z + dz * 0.5f + nz * f, 0.4f, 0.4f, blend(c, PALE, 0.35f)); m.node(x + dx, y + dy, z + dz, 0.4f, 0.4f, blend(c, PALE, 0.2f)); m.net(MOON, false, 2); }
    }
    /** A tuft of leaves that stands round a point, its middle along d. */
    private static void tuft(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float l, int n, int salt, float lit) {
        if (l < 0.03f) return; axes(dx, dy, dz); float a0 = F[0], a1 = F[1], a2 = F[2], b0 = F[3], b1 = F[4], b2 = F[5], c0 = F[6], c1 = F[7], c2 = F[8];
        for (int i = 0; i < n; i++) { float a = i * 2.4f + salt, up = 0.95f - 1.25f * (i + 0.5f) / n, o = (float) Math.sqrt(1 - up * up), c = cos(a) * o, d = sin(a) * o, ex = a0 * up + b0 * c + c0 * d, ey = a1 * up + b1 * c + c1 * d, ez = a2 * up + b2 * c + c2 * d; leaf(m, x + ex * 0.12f * l, y + ey * 0.12f * l, z + ez * 0.12f * l, ex, ey, ez, -b0 * sin(a) + c0 * cos(a), -b1 * sin(a) + c1 * cos(a), -b2 * sin(a) + c2 * cos(a), l * (0.8f + 0.4f * rnd(i, salt)), lit * rnd(i, salt + 2)); }
    }
    private static void wood(MagicMesh m, int n, int sides, float glow, float t) { stem(m, n, sides, BARKD, BARK, SAP, glow, t); }
    private static void motes(MagicMesh m, float x, float y, float z, float r, float high, int n, float t, float left) { for (int i = 0, k = m.some(n, n / 3); i < k; i++) { float f = frac(rnd(i, 8) + t * 0.017f * (0.7f + 0.6f * rnd(i, 9))), a = i * 2.4f + 1.2f * f, q = r * (float) Math.sqrt(rnd(i, 10)); m.sprite(SPARK, false, x + cos(a) * q, y + high * f, z + sin(a) * q, 0.05f * high * (0.6f + 0.7f * rnd(i, 11)), 0, alpha(i % 3 == 0 ? GOLD : i % 3 == 1 ? PALE : SAP, left * sin(PI * f))); } }

    /** Mistilteinn: three roots braid themselves into a lance and grow to the target; they wind round it, a crown of leaves opens over it, and its mana runs back along the wood to the caster. */
    @Override public void cast(MagicMesh m, float t, float dur, float L, float p, int kind) {
        float arrive = 0.42f * dur, go = clamp(t / arrive), h = clamp((t - arrive) / (dur - arrive)), x = L * go * (0.6f + 0.4f * go), gone = smooth((h - 0.70f) / 0.28f), glow = 0.35f + 0.65f * smooth(h * 4), foot = -0.95f * p; int n = m.some(20, 8);
        for (int k = 0; k < 3; k++) { for (int i = 0; i < n; i++) { float f = i / (n - 1f), at = x * f, a = at * 1.5f / p + k * TAU / 3 + 0.05f * t, q = 0.17f * p * smooth(at / p * 0.8f + 0.1f) * (1 - 0.75f * smooth((f - 0.8f) / 0.2f) * (h > 0 ? 0 : 1)); X[i] = at; Y[i] = cos(a) * q - 0.20f * p * sin(PI * f); Z[i] = sin(a) * q; W[i] = p * (0.105f - 0.045f * f) * smooth(at / p * 1.4f + 0.15f) * (1 - gone); } wood(m, n, 6, glow * (1 - gone), -t); }
        for (int i = 0, c = m.some(16, 5); i < c; i++) { float at = (i + 0.7f) / c * L; if (at > x - 0.3f * p) break; float a = i * 2.4f, g = ease((x - at) / (0.9f * p)) * (1 - gone), y = cos(a), z = sin(a); leaf(m, at, y * 0.22f * p - 0.20f * p * sin(PI * at / Math.max(0.1f, x)), z * 0.22f * p, 0.55f, y, z, 0, -z, y, 0.36f * p * g, rnd(i, 1)); }
        if (h < 0.12f) { point3(m, x - 0.15f * p, 0, 0, 0.85f * p * smooth(go * 5), 0, 0, 0.17f * p, 0.10f * p, 0.28f, 1, 6, t * 0.5f, BARKD, BARK, 1); m.halo(x + 0.35f * p, 0, 0, 0.2f * p, 0.7f * p, alpha(SAP, 0.55f)); m.streak(SOFT, false, x + 0.6f * p, 0, 0, -1.5f * p, 0, 0, 0.12f * p, alpha(SAP, 0), alpha(PALE, 0.7f)); }
        if (h <= 0) return; float w = ease(h * 3); m.light(L, 0, 0, 1.0f * p, SAP, clamp(1 - h * 5)); sparks(m, L, 0, 0, 1.5f * p, h * 1.8f, 12, 4, PALE, SAP);
        for (int k = 0; k < 3; k++) { int c = m.some(17, 8); for (int i = 0; i < c; i++) { float f = i / (c - 1f) * w, a = k * TAU / 3 + f * 5.0f, q = p * (0.80f - 0.12f * f); X[i] = L + cos(a) * q; Y[i] = foot + p * (0.05f + 1.75f * f) * (1 - 0.5f * gone); Z[i] = sin(a) * q; W[i] = p * (0.105f - 0.07f * i / (c - 1f)) * (1 - gone) * smooth(w * 4); } wood(m, c, 6, 0.8f * (1 - gone), t); }
        float b = ease((h - 0.20f) * 3) * (1 - gone); for (int k = 0; k < 6; k++) { float a = k * TAU / 6 + 0.3f, c = cos(a), d = sin(a); tuft(m, L + c * 0.52f * p, foot + 1.98f * p, d * 0.52f * p, c * 0.6f, 1, d * 0.6f, 0.46f * p * b, m.some(9, 4), k, 0.9f); }
        if (h > 0.15f) for (int i = 0; i < 9; i++) { float f = clamp((h - 0.15f - 0.05f * i) * 2.0f); if (f <= 0 || f >= 1) continue; float at = L * (1 - f); m.halo(at, 0.32f * p * sin(f * 9 + i) - 0.2f * p * sin(PI * f), 0.32f * p * cos(f * 9 + i), 0, 0.34f * p, alpha(SAP, 0.8f)); m.sprite(SPARK, false, at, 0.32f * p * sin(f * 9 + i) - 0.2f * p * sin(PI * f), 0.32f * p * cos(f * 9 + i), 0.24f * p, t * 0.2f, PALE); }
    }

    /** World Tree Awakening: trunks rise round the place, lean in and grow together overhead to one roof of leaves; their roots run over the ground, light climbs in the wood and falls again from the crown. */
    @Override public void zone(MagicMesh m, float t, float dur, float r) {
        float over = clamp((t - dur + 10) / 10), left = 1 - smooth(over), s = 0.42f + 0.15f * r, high = 1.55f * s + 0.38f * r; if (left < 0.03f) return; int k = r < 1.6f ? 4 : r < 5 ? 6 : 7; float spin = 0.35f;
        for (int j = 0; j < k; j++) {
            float a0 = j * TAU / k + spin, g = ease((t - 0.8f * j) / 14) * left; if (g < 0.04f) continue; int n = m.some(13, 6); float sway = 0.03f * sin(t * 0.07f + j);
            for (int i = 0; i < n; i++) { float f = i / (n - 1f) * g, a = a0 + 0.85f * f * f + sway * f + 0.05f * sin(f * 11 + j), q = r * (0.97f - 0.78f * f * f * f - 0.05f * sin(f * 8 + j)); X[i] = cos(a) * q; Z[i] = sin(a) * q; Y[i] = high * (float) Math.pow(sin(f * PI / 2), 0.9) - 0.05f; W[i] = s * (0.185f * (1 - 0.72f * f) + 0.13f * (float) Math.exp(-f * 14)) * smooth(g * 3) * (i == n - 1 ? 0.3f : 1); } wood(m, n, 6, 0.75f * left, t);
            for (int b = 0, z = m.some(3, 2); b < z; b++) { float f = 0.42f + 0.17f * b; if (g < f) continue; float grow = smooth((g - f) * 5) * left, a = a0 + 0.85f * f * f + sway * f, q = r * (0.97f - 0.78f * f * f * f), side = b % 2 == 0 ? 1 : -1, bx = cos(a) * q, bz = sin(a) * q, by = high * (float) Math.pow(sin(f * PI / 2), 0.9), len = s * (0.95f - 0.12f * b) * grow; int c = 4; for (int i = 0; i < c; i++) { float e = i / (c - 1f), w = a + side * e * len / Math.max(0.4f, q) * 0.9f; X[i] = cos(w) * q; Z[i] = sin(w) * q; Y[i] = by + 0.45f * len * smooth(e); W[i] = s * 0.075f * (1 - 0.7f * e); } wood(m, c, 4, 0, t); tuft(m, X[3], Y[3], Z[3], X[3] * 0.12f, 1, Z[3] * 0.12f, 0.48f * s * grow, m.some(9, 3), j * 3 + b, 0.7f); tuft(m, bx, by + 0.12f * s, bz, bx * 0.1f, 1, bz * 0.1f, 0.40f * s * grow, m.some(5, 0), j * 3 + b + 20, 0.5f); }
            for (int b = m.some(100, 0) < 30 ? 0 : -1; b <= 1; b++) { int c = m.some(7, 4); for (int i = 0; i < c; i++) { float e = i / (c - 1f) * g, w = a0 + b * 0.55f * e + 0.16f * sin(e * 7 + j + b), q = r * (b == 0 ? 0.97f - 0.62f * e : 0.97f - 0.22f * e); X[i] = cos(w) * q; Z[i] = sin(w) * q; Y[i] = s * (0.06f + 0.10f * Math.abs(sin(e * 8 + b)) * (1 - e)); W[i] = s * 0.10f * (1 - 0.85f * i / (c - 1f)) * smooth(g * 4); } wood(m, c, 4, b == 0 ? 0.7f * left : 0, t); }
        }
        float crown = ease((t - 11) / 9) * left; for (int j = 0, c = m.some(7, 3); j < c; j++) { float a = j * 2.4f, q = j == 0 ? 0 : r * 0.24f; tuft(m, cos(a) * q, high * 0.985f, sin(a) * q, cos(a) * 0.4f, 1, sin(a) * 0.4f, 0.60f * s * crown, m.some(12, 5), j + 50, 1); }
        if (crown > 0.05f) { m.halo(0, high, 0, 0.4f * s, 1.5f * s * crown, alpha(SAP, 0.5f * crown)); motes(m, 0, 0.05f, 0, 0.85f * r, 0.9f * high, 26, -t, left); float e = frac((t - 12) / 20); ripple(m, 0, 0.08f * s, 0, 0, 1, 0, 0.92f * r, e * 1.25f, alpha(SAP, left)); }
        for (int i = 0, c = m.some(14, 4); i < c; i++) { float f = frac(t / 44 + rnd(i, 1)), a = i * 2.4f + 2 * f, q = r * (0.2f + 0.65f * rnd(i, 2)) + 0.2f * s * sin(f * 12 + i), g = crown * smooth(sin(PI * f) * 4), b = t * 0.16f + i; leaf(m, cos(a) * q, high * (1 - f), sin(a) * q, cos(b), -0.35f, sin(b), -sin(b), 0.5f * sin(t * 0.2f + i), cos(b), 0.20f * s * g, 0.8f); }
    }

    /** Dracaena Formation: roots as thick as a man break out of the ground in a ring, rear up and strike outward, their tips burst into leaf, and green light goes over the ground. */
    @Override public void burst(MagicMesh m, float t, float dur, float p) {
        float h = clamp(t / dur), foot = -0.95f * p, gone = smooth((h - 0.68f) / 0.30f); m.light(0, 0, 0, 1.4f * p, SAP, clamp(1 - h * 4.5f)); ripple(m, 0, foot + 0.06f * p, 0, 0, 1, 0, 3.0f * p, h * 1.7f, SAP); int k = m.some(9, 6);
        for (int j = 0; j < k; j++) {
            float a = j * TAU / k + 0.2f, v = 0.85f + 0.3f * rnd(j, 1), g = ease((h - 0.02f * (j % 3)) * 3.4f) * (1 - 0.9f * gone), twist = j % 2 == 0 ? 0.8f : -0.8f; if (g < 0.05f) continue; int n = m.some(14, 7);
            for (int i = 0; i < n; i++) { float f = i / (n - 1f) * g, w = a + twist * f * f, q = p * (0.62f + 0.20f * sin(f * PI) * -1 + 1.45f * v * f * f), y = 2.25f * v * sin(f * 2.2f) * (1 - 0.18f * f); X[i] = cos(w) * q; Z[i] = sin(w) * q; Y[i] = foot + p * y - 0.05f * p; W[i] = p * (0.17f * (1 - 0.93f * i / (n - 1f)) + 0.012f) * smooth(g * 3) * (1 - 0.7f * gone); } wood(m, n, 7, 0.9f * (1 - gone), t);
            float open = ease((h - 0.20f) * 4) * (1 - gone); for (int b = 0; b < 2; b++) { int e = b == 0 ? n - 1 : n * 5 / 8, o = Math.max(0, e - 1); float px = X[e], py = Y[e], pz = Z[e], dx = px - X[o], dy = py - Y[o], dz = pz - Z[o]; tuft(m, px, py, pz, b == 0 ? dx : 0.3f * dx, b == 0 ? dy : 1, b == 0 ? dz : 0.3f * dz, p * (b == 0 ? 0.42f : 0.30f) * open, m.some(b == 0 ? 11 : 6, 4), j + b * 9, 0.8f); }
            float c = cos(a), d = sin(a), y = 0.9f * h - 1.9f * h * h; if (h < 0.75f) rock(m, c * p * (0.85f + 1.3f * h * v), foot + p * Math.max(0.05f, y * 1.8f * v), d * p * (0.85f + 1.3f * h * v), 0.13f * p * (1 - smooth((h - 0.5f) / 0.25f)), h * 8 + j, 0xFF4A3420, 0xFF9A7850);
        }
        motes(m, 0, foot, 0, 1.7f * p, 2.5f * p, 22, t, smooth(h * 4) * (1 - gone));
        for (int i = 0, n = m.some(44, 12); i < n; i++) { float a = i * 2.4f + 1.3f * h, v = 0.5f + 0.7f * rnd(i, 3), q = p * (0.4f + 2.1f * v * ease(h * 1.3f)), y = foot + p * (0.2f + 3.4f * rnd(i, 4) * ease(h * 1.6f) - 1.1f * h * h), b = h * 9 + i; leaf(m, cos(a) * q, Math.max(foot + 0.03f * p, y), sin(a) * q, cos(b), 0.6f * sin(b * 0.7f), sin(b), -sin(b), 0.5f, cos(b), 0.24f * p * smooth(h * 9) * (1 - smooth((h - 0.78f) / 0.22f)), rnd(i, 5)); }
    }
}
