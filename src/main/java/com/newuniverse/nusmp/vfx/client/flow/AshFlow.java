package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Ash Magic, Zora's: traps. A disc of ash whose lines wind into a hole hangs in the air or lies on the ground; it swallows the spell that hits it and throws it back twice as strong, and then it closes. */
final class AshFlow implements FlowTrio {
    private static final int SOOT = 0xFF1D1A22, DARK = 0xFF4A4551, ASH = 0xFF9C96A2, PALE = 0xFFF1EDF2, GLOW = 0xFFD9CCFF, SPELL = 0xFF63C8FF, WHITE = 0xFFFFFFFF;

    /** A trap: a shallow bowl of ash that looks along n. Pale ridges wind into the black hole in its middle, its rim is ragged. {@code open} 0..1, {@code hot} 0..1 how much the lines glow. */
    private static void trap(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float r, float turn, float hot, float open, float deep, int arms) {
        if (open < 0.04f) return; axes(nx, ny, nz); float vx = F[3], vy = F[4], vz = F[5], wx = F[6], wy = F[7], wz = F[8]; nx = F[0]; ny = F[1]; nz = F[2]; r *= open; int n = m.some(arms * 7, arms * 3), rows = m.some(arms > 6 ? 11 : arms == 5 ? 9 : 5, 4);
        int half = rows / 2; for (int part = 0; part < 2; part++) { for (int k = part == 0 ? 0 : half; k <= (part == 0 ? half : rows); k++) for (int i = 0; i <= n; i++) {
            float a = TAU * (i % n) / n, f = k / (float) rows, line = 0.5f + 0.5f * sin(arms * a + (arms > 6 ? 15 : 9.5f) * (float) Math.sqrt(f) - turn * 5), fine = 0.5f + 0.5f * sin(2 * arms * a + 13 * f - turn * 10 + 1), rag = f > 0.85f ? 1 + 0.07f * sin(a * (arms + 2) + turn * 3) + 0.05f * sin(a * (2 * arms + 3) - turn * 5) : 1, q = r * f * rag, up = r * (deep * (f * f - 1) + (k == 0 || k == rows ? 0 : 0.055f * line)), c = cos(a) * q, d = sin(a) * q;
            int col = blend(blend(SOOT, DARK, clamp(f * 1.4f)), blend(ASH, PALE, line), smooth((line - 0.35f) / 0.5f) * clamp(f * 3) * 0.95f); col = blend(col, PALE, 0.25f * fine * f); col = blend(col, GLOW, hot * clamp(1.1f - f) * line); if (k == 0) col = SOOT; if (k == rows) col = blend(SOOT, ASH, 0.3f + 0.4f * line);
            m.node(x + vx * c + wx * d + nx * up, y + vy * c + wy * d + ny * up, z + vz * c + wz * d + nz * up, 0.4f, 0.4f, col | 0xFF000000);
        }
        m.net(MOON, false, n + 1); }
        if (arms == 5) for (int i = 0, b = m.some(11, 5); i < b; i++) { float a = i * TAU / b - turn * 1.2f, c = cos(a), d = sin(a), l = r * (0.24f + 0.16f * rnd(i, 1)), q = r * 0.97f; lick(m, x + (vx * c + wx * d) * q, y + (vy * c + wy * d) * q, z + (vz * c + wz * d) * q, (vx * (c * 0.5f + d) + wx * (d * 0.5f - c)) * l + nx * l * 0.3f, (vy * (c * 0.5f + d) + wy * (d * 0.5f - c)) * l + ny * l * 0.3f, (vz * (c * 0.5f + d) + wz * (d * 0.5f - c)) * l + nz * l * 0.3f, r * 0.075f, i % 3 == 0 ? PALE : ASH); }
    }

    /** A wisp of ash: a flat firm curl that runs out to a point. */
    private static void lick(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float half, int col) { thorn(m, x, y, z, dx, dy, dz, half, blend(DARK, col, 0.35f), col); }

    /** A billow of ash: soft clouds round a firm lumpy heart. */
    private static void puff(MagicMesh m, float x, float y, float z, float r, float roll, int seed, float left) {
        if (r < 0.02f || left < 0.04f) return; rock(m, x, y, z, r * 0.50f * left, roll + seed, DARK, ASH);
        for (int i = 0; i < 4; i++) { float a = roll * 0.6f + seed + i * 1.6f; m.sprite(CLOUD, false, x + 0.42f * r * cos(a), y + 0.24f * r * (i - 1.2f), z + 0.42f * r * sin(a), r * 1.15f, a, alpha(blend(DARK, PALE, 0.30f + 0.20f * i), 0.75f * left)); }
    }

    /** A stream of ash through the first n points of X, Y, Z with the half widths W: billows close together, dark within and pale on top, with grit in it. */
    private static void stream(MagicMesh m, int n, float turn, float left) {
        for (int k = 0; k < 2; k++) { for (int i = 0; i < n; i++) m.point(X[i], Y[i] + (k == 0 ? -0.15f : 0.25f) * W[i], Z[i], W[i] * (k == 0 ? 1.9f : 1.15f), alpha(k == 0 ? blend(SOOT, DARK, 0.7f) : blend(ASH, PALE, 0.55f), (k == 0 ? 0.95f : 0.9f) * left * clamp(Math.min(i, n - 1 - i) * 0.8f + 0.15f))); m.ribbon(SMOKE, false, 2.5f, turn * (k == 0 ? 0.35f : 0.6f)); }
        for (int i = 1; i < n - 1; i += 2) { float w = W[i], a = i * 1.7f + turn; m.sprite(CLOUD, false, X[i] + w * 0.8f * cos(a), Y[i] + w * 0.7f * sin(a), Z[i] + w * 0.8f * sin(a * 1.3f), w * 1.5f, a, alpha(blend(DARK, PALE, 0.35f + 0.4f * rnd(i, 5)), 0.6f * left)); }
        for (int i = 1; i < n; i += 4) rock(m, X[i] + 1.5f * W[i] * cos(i * 2f + turn), Y[i], Z[i] + 1.5f * W[i] * sin(i * 2f + turn), W[i] * 0.18f, i + turn, DARK, PALE);
    }

    private static void flakes(MagicMesh m, float x, float y, float z, float reach, float e, int many, int salt) {
        if (e <= 0 || e >= 1) return; for (int i = 0, n = m.some(many, many / 3); i < n; i++) { float d = reach * ease(e * 1.3f) * (0.4f + 0.7f * rnd(i, salt)), s = reach * 0.055f * (0.6f + rnd(i, salt + 1)) * (1 - e * e), a = i * 1.7f + e * 11, c = cos(a) * s, b = sin(a) * s; float px = x + way(i, n, 0) * d, py = y + way(i, n, 1) * d + 0.35f * reach * e, pz = z + way(i, n, 2) * d; int col = blend(DARK, PALE, 0.5f + 0.5f * sin(a * 1.4f)) | 0xFF000000; m.node(px - c, py - b, pz, 0.4f, 0.4f, col); m.node(px - b * 0.6f, py, pz + s, 0.4f, 0.4f, col); m.node(px + b * 0.6f, py, pz - s, 0.4f, 0.4f, col); m.node(px + c, py + b, pz, 0.4f, 0.4f, col); m.net(MOON, false, 2); }
    }

    /** A spell that is not his: a ball of light with a tail, {@code own} 0..1 how much ash he has wound round it. */
    private static void spell(MagicMesh m, float x, float y, float r, float dir, float t, float own, float tail) {
        m.orb(MOON, false, x, y, 0, r * 0.62f, t * 0.2f, WHITE, CORE, 12); m.orb(SOFT, true, x, y, 0, r, t * 0.2f, SPELL, RIM, 14); m.halo(x, y, 0, r, 2.6f * r, alpha(SPELL, 0.75f));
        if (tail > 0.1f) { m.point(x - dir * tail, y, 0, 0.02f, alpha(SPELL, 0)); m.point(x - dir * tail * 0.5f, y, 0, r * 0.5f, alpha(SPELL, 0.5f)); m.point(x, y, 0, r * 0.9f, alpha(WHITE, 0.9f)); m.ribbon(SOFT, true, 1, 0); }
        if (own > 0) for (int k = 0; k < 3; k++) { int n = 12; for (int i = 0; i < n; i++) { float f = i / (n - 1f), a = k * TAU / 3 + t * 0.9f + f * 4.4f, q = r * (1.25f - 0.35f * f) * own; X[i] = x + r * 0.8f - dir * f * (r * 2.0f + 0.75f * tail); Y[i] = y + cos(a) * q; Z[i] = sin(a) * q; W[i] = r * 0.30f * own * (1.05f - f); } stream(m, n, t * 0.2f + k, 1); }
    }

    /** The counter: a spell comes flying, the trap opens before him and swallows it; a breath later it comes out again twice the size, wound in ash, and hits the one who sent it. */
    @Override public void cast(MagicMesh m, float t, float dur, float L, float p, int kind) {
        float in = clamp(t / (0.15f * dur)), go = clamp((t - 0.17f * dur) / (0.25f * dur)), h = clamp((t - 0.42f * dur) / (0.58f * dur)), x0 = Math.min(0.75f * p, 0.25f * L), open = ease(t / (0.08f * dur)) * (1 - smooth((h - 0.05f) / 0.40f)), gulp = clamp(1 - Math.abs(t / dur - 0.16f) * 12);
        trap(m, x0, 0, 0, 1, 0.12f, 0.18f, p * (0.92f + 0.14f * gulp), t * 0.35f + 2 * smooth(h * 2), 0.35f + 0.65f * gulp, open, 0.22f, 5);
        if (go <= 0) { float x = mix(Math.min(L, x0 + 4.2f * p), x0, in * in); spell(m, x, 0, 0.20f * p * (1 - 0.6f * smooth((in - 0.8f) * 5)), -1, t, 0, Math.min(1.2f * p, L - x + 0.1f)); }
        else if (h <= 0) { float x = mix(x0, L, go * (0.5f + 0.5f * go)), g = ease(go * 4); spell(m, x, 0, 0.38f * p * g, 1, t, g, Math.min(x - x0, 2.4f * p)); for (int i = 0, n = m.some(9, 4); i < n; i++) { float f = (i + 0.5f) / n; if (x0 + (x - x0) * f > x0 + 0.1f) puff(m, x0 + (x - x0) * f, 0.10f * p * sin(i * 2.3f), 0.10f * p * cos(i * 2.9f), p * 0.17f * f, t * 0.1f, i, 0.8f * f); } }
        if (gulp > 0) m.light(x0, 0, 0, 0.8f * p, SPELL, gulp);
        if (h > 0) {
            float left = 1 - smooth((h - 0.35f) / 0.6f), g = ease(h * 4); m.light(L, 0, 0, 1.5f * p, SPELL, clamp(1 - h * 4)); m.light(L, 0, 0, 0.8f * p, WHITE, clamp(1 - h * 5)); if (h < 0.4f) ripple(m, L, 0, 0, 1, 0, 0, 2.2f * p, h / 0.4f, SPELL);
            for (int i = 0, n = m.some(9, 5); i < n; i++) { float d = p * (0.25f + 0.85f * g * (0.7f + 0.5f * rnd(i, 1))); puff(m, L + way(i, n, 0) * d * 0.7f, way(i, n, 1) * d + 0.3f * p * h, way(i, n, 2) * d, p * (0.40f + 0.22f * h), t * 0.08f, i * 3, left); }
            flakes(m, L, 0, 0, 2.0f * p, h, 26, 4);
        }
    }

    /** The trap is laid: a wide disc of ash winds into its hole on the ground, small traps hang over its rim and wait; spells that come near are pulled down into it as ash. */
    @Override public void zone(MagicMesh m, float t, float dur, float r) {
        float over = clamp((t - dur + 10) / 10), open = ease(t / 7) * (1 - smooth(over)), s = 0.42f + 0.15f * r; if (open < 0.04f) return;
        trap(m, 0, 0.10f * r + 0.02f, 0, 0, 1, 0, r * 0.96f, t * 0.055f, 0.45f + 0.35f * sin(t * 0.16f), open, 0.09f, 9); m.light(0, 0.15f * s, 0, 0.30f * r, GLOW, 0.55f * open);
        for (int k = 0, n = 5; k < n; k++) {
            float a = k * TAU / n + 0.35f + t * 0.012f, c = cos(a), d = sin(a), y = s * (1.35f + 0.10f * sin(t * 0.12f + k)), q = r * 0.84f, wake = clamp(1 - Math.abs(frac(t * 0.022f + k * 0.2f) - 0.5f) * 9), g = ease((t - 4 - k) / 6) * (1 - smooth(over)); trap(m, c * q, y, d * q, c, 0.25f, d, 0.46f * s * (1 + 0.2f * wake), t * 0.10f + k, 0.25f + wake, g, 0.22f, 4);
            if (wake > 0.05f) m.light(c * q, y, d * q, 0.55f * s, GLOW, 0.8f * wake * g);
        }
        for (int k = 0, n = m.some(5, 3); k < n; k++) {                                         // what it draws in: long tongues of ash that wind down into the hole
            float f0 = frac(t * 0.018f + k / (float) n), g = smooth(f0 * 4) * (1 - smooth((f0 - 0.75f) * 4)) * open; if (g < 0.05f) continue; int c = 14;
            for (int i = 0; i < c; i++) { float f = i / (c - 1f), u = clamp(f0 * 0.75f + 0.42f * f), a = k * 2.4f + 5.2f * u, q = r * 0.92f * (1 - u) * (1 - u * 0.3f); X[i] = cos(a) * q; Z[i] = sin(a) * q; Y[i] = 0.06f * r + s * 1.9f * sin(PI * clamp(u * 1.05f)) * (1 - u) + 0.03f; W[i] = 0.17f * s * g * sin(PI * clamp(0.10f + 0.85f * f)); } stream(m, c, t * 0.06f + k, 1);
        }
        for (int i = 0, n = m.some(11, 5); i < n; i++) { float a = i * TAU / n - t * 0.03f, q = r * (0.90f + 0.08f * rnd(i, 3)); puff(m, cos(a) * q, 0.16f * s, sin(a) * q, s * (0.30f + 0.12f * rnd(i, 4)), t * 0.05f, i, 0.65f * open); }
    }

    /** The trap springs: the disc opens under the feet, wisps of ash shoot up out of it, wind round the one who stands there and pull tight; then it shuts and only flakes are left. */
    @Override public void burst(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), open = ease(e * 7) * (1 - smooth((e - 0.62f) / 0.30f)), foot = -0.92f * p, up = ease((e - 0.05f) * 3.2f), tight = smooth((e - 0.30f) / 0.25f), left = 1 - smooth((e - 0.58f) / 0.27f);
        trap(m, 0, foot + 0.17f * p, 0, 0, 1, 0, 1.75f * p, t * 0.30f, 0.5f + 0.5f * clamp(1 - e * 3), open, 0.10f, 7); m.light(0, foot + 0.25f * p, 0, 1.0f * p, GLOW, 0.9f * clamp(1 - e * 3)); if (e < 0.35f) ripple(m, 0, foot + 0.15f * p, 0, 0, 1, 0, 2.5f * p, e / 0.35f, GLOW);
        for (int k = 0, n = m.some(9, 5); k < n; k++) {
            int c = 14; float grow = up * (0.75f + 0.35f * rnd(k, 1)); if (left < 0.06f) break; for (int i = 0; i < c; i++) { float f = i / (c - 1f) * grow, a = k * TAU / n + 2.9f * f + t * 0.10f, q = p * mix(1.15f - 0.35f * f, 0.52f, tight * smooth(f * 2.5f)) * (1 + 0.45f * smooth((f - 0.75f) * 4) * (1 - tight)); X[i] = cos(a) * q; Z[i] = sin(a) * q; Y[i] = foot + 0.05f * p + 2.35f * p * f; W[i] = p * 0.19f * left * (1.08f - i / (c - 1f)); } stream(m, c, t * 0.12f + k, 1);
        }
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float a = i * 2.4f + t * 0.05f, q = p * (0.55f + 0.75f * ease(e * 2) * rnd(i, 2)); puff(m, cos(a) * q, foot + p * (0.2f + 1.5f * up * rnd(i, 3)), sin(a) * q, p * 0.34f * smooth(e * 6), t * 0.07f, i * 2, 0.8f * left); }
        flakes(m, 0, 0.1f * p, 0, 2.1f * p, (e - 0.25f) / 0.75f, 30, 8);
    }
}
