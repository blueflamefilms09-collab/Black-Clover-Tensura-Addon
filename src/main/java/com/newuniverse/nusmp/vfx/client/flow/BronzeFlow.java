package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowWet.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Bronze Magic, the way Sekke casts it: hammered golden-brown bronze with green tarnish in its grooves: the spiked Magnum Cannonball, shields with rivets, the Poison Lizards, and wings of bronze feathers. */
final class BronzeFlow implements FlowTrio {
    private static final int DARK = 0xFF4E2C0E, BRONZE = 0xFFF0B860, GROOVE = 0xFF2C1808, GREEN = 0xFF2F8F78, MINT = 0xFF96E8CC, HOT = 0xFFFF9A3C, WHITE = 0xFFFFF6DC;

    /** What bronze shows where its surface looks along n: warm brown, a hard bright glint. */
    private static int bronze(MagicMesh m, float x, float y, float z, float nx, float ny, float nz) {
        float l = Math.max(1e-5f, len(nx, ny, nz)); nx /= l; ny /= l; nz /= l; float vx = m.eye(0) - x, vy = m.eye(1) - y, vz = m.eye(2) - z; l = Math.max(1e-5f, len(vx, vy, vz)); vx = vx / l + 0.36f; vy = vy / l + 0.86f; vz = vz / l + 0.36f; l = Math.max(1e-5f, len(vx, vy, vz)); float g = Math.max(0, (nx * vx + ny * vy + nz * vz) / l); g *= g; g *= g; g *= g; g *= g; return blend(shade(DARK, BRONZE, nx, ny, nz), WHITE, 0.8f * g) | 0xFF000000;
    }

    /** The cannonball: a sphere with three engraved bands and tarnish in the grooves, rolling about z; uneven spikes stand out of it. {@code out} how far they reach, in radii. */
    private static void ball(MagicMesh m, float x, float y, float z, float r, float roll, float out, int spikes, float left) {
        if (r < 0.03f) return; float cr = cos(roll), sr = sin(roll); int n = m.some(20, 9), rows = m.some(13, 6); boolean fine = n > 14;
        for (int i = 0, k = m.some(spikes, spikes / 2 + 1); i < k && out > 0.03f; i++) { float a = FlowSolids.way(i, k, 0), b = FlowSolids.way(i, k, 1), c = FlowSolids.way(i, k, 2), dx = a * cr - b * sr, dy = a * sr + b * cr, l = r * out * (0.65f + 0.7f * rnd(i, 1)) * left; point3(m, x + dx * r * 0.85f, y + dy * r * 0.85f, z + c * r * 0.85f, dx * (l + 0.15f * r), dy * (l + 0.15f * r), c * (l + 0.15f * r), r * 0.20f * (0.8f + 0.4f * rnd(i, 2)), r * 0.26f, 0.12f, 1, 4, i, DARK, i % 4 == 1 ? 0xFFB8D8A0 : BRONZE, 1); }
        for (int k = 0; k <= rows; k++) for (int i = 0; i <= n; i++) {
            float a = PI * k / rows, b = TAU * (i % n) / n, c = -cos(a), s = sin(a), u = cos(b) * s, w = sin(b) * s, nx = u * cr - c * sr, ny = u * sr + c * cr, band = Math.abs(frac(k * 0.25f + 0.001f) - 0.5f), px = x + nx * r, py = y + ny * r, pz = z + w * r; boolean groove = fine && (k % 4 == 2 || k % 4 == 0 && i % 4 == 0); int col = bronze(m, px, py, pz, nx, ny, w);
            if (groove) col = blend(col, rnd(i / 3 + k * 7, 4) > 0.5f ? GREEN : GROOVE, 0.75f); else if (rnd(i / 2 * 5 + k / 2, 9) > 0.86f) col = blend(col, MINT, 0.35f); m.node(px, py, pz, 0.4f, 0.4f, col | 0xFF000000);
        } m.net(MOON, false, n + 1);
    }

    /** A chip of hammered bronze that tumbles. */
    private static void chip(MagicMesh m, float x, float y, float z, float s, float turn, int salt) { if (s < 0.02f) return; float a = cos(turn), b = sin(turn), c = cos(turn * 0.7f), d = sin(turn * 0.7f); box(m, x, y, z, a * s, b * c * s, b * d * s, -b * s * 0.8f, a * c * s * 0.8f, a * d * s * 0.8f, 0, -d * s * 0.22f, c * s * 0.22f, salt % 3 == 0 ? 0xFF1E5C4C : DARK, salt % 3 == 0 ? MINT : BRONZE, 1); }

    /** Sekke Magnum Cannonball: chips of bronze fly together before the hand into a ball, its spikes spring out, and it goes off rolling, chips and hot air behind it; on the target its peaks shoot out to all sides at once, then it cracks and falls to pieces. */
    @Override public void cast(MagicMesh m, float t, float dur, float L, float p, int kind) {
        float arrive = 0.42f * dur, draw = clamp(t / (0.15f * dur)), go = clamp((t - 0.10f * dur) / (0.32f * dur)), h = clamp((t - arrive) / (dur - arrive)), x = L * go * (0.6f + 0.4f * go), r = 0.40f * p, roll = -x / Math.max(0.2f, r) * 0.55f;
        if (draw < 1) for (int i = 0, n = m.some(12, 6); i < n; i++) { float a = i * TAU / n + 3 * draw, q = p * 1.0f * (1 - draw * draw); chip(m, 0.4f * p * (rnd(i, 1) - 0.5f) * (1 - draw), cos(a) * q, sin(a) * q, 0.12f * p, t * 0.5f + i, i); }
        if (h <= 0) { m.halo(x, 0, 0, 0.5f * p, 1.05f * p * draw, alpha(HOT, 0.45f)); ball(m, x, 0, 0, r * smooth(draw * 1.1f), roll, 0.75f * ease((draw - 0.6f) * 3), 16, 1); }
        for (int k = 0; k < 3 && h < 0.3f && go > 0.05f; k++) { float a = k * TAU / 3 + t * 0.3f, l = Math.min(x, 1.9f * p) * (1 - h * 3.3f); m.streak(SOFT, false, x - 0.2f * p, cos(a) * 0.26f * p, sin(a) * 0.26f * p, -l, 0, 0, 0.09f * p, alpha(0xFFFFE2B0, 0), alpha(0xFFFFE2B0, 0.9f)); }
        for (int i = 0, n = m.some(11, 5); i < n; i++) { float f = (i + 0.5f) / n, age = (t - 0.10f * dur - 0.32f * dur * f) / (0.40f * dur); if (age <= 0 || age >= 1) continue; chip(m, L * f - 0.3f * p * age, p * ((rnd(i, 2) - 0.4f) * 0.7f + 0.3f * age - 1.6f * age * age), p * (rnd(i, 3) - 0.5f) * (0.7f + age), 0.075f * p * (1 - age * age), t * 0.6f + i, i); }
        if (h > 0) {
            float out = ease(h * 7), fall = smooth((h - 0.40f) / 0.50f); m.light(L, 0, 0, 1.3f * p, HOT, clamp(1 - h * 5)); sparks(m, L, 0, 0, 1.8f * p, h * 1.6f, 16, 5, WHITE, HOT);
            if (fall < 0.55f) ball(m, L, 0, 0, r * (1 + 0.10f * sin(clamp(h * 8) * PI)) * (1 - 0.35f * fall), roll - 0.4f * out, (0.75f + 1.9f * out) * (1 - 1.8f * fall), 16, 1);
            if (h > 0.38f) for (int i = 0, n = m.some(20, 8); i < n; i++) { float g = clamp((h - 0.38f) / 0.62f), v = 0.5f + 0.6f * rnd(i, 5), y = p * (FlowSolids.way(i, n, 1) * 0.5f + 1.0f * v * g - 3.4f * g * g); chip(m, L + p * FlowSolids.way(i, n, 0) * (0.35f + 1.2f * v * g), Math.max(-0.90f * p, y), p * FlowSolids.way(i, n, 2) * (0.35f + 1.2f * v * g), 0.13f * p * (1 - smooth((g - 0.65f) / 0.35f)), 5 * g + i, i); }
        }
    }

    /** One shield of the forge field: a bent plate with a raised rim, a boss, rivets, and green tarnish at its foot. {@code g} 0..1 how far it is out of the ground. */
    private static void shield(MagicMesh m, float a, float r, float half, float high, float g, float t, int salt) {
        if (g < 0.05f) return; float c = cos(a), d = sin(a), side = m.eye(0) * c + m.eye(2) * d > r ? 1 : -1; int n = 4, rows = 4; float sink = high * (1 - g);
        for (int face = -1; face <= 1; face += 2) { for (int k = 0; k <= rows; k++) for (int i = 0; i <= n; i++) { float u = i / (n / 2f) - 1, f = k / (float) rows, b = a + u * half / r, y = high * (f + (k == rows ? 0.16f * (1 - u * u) : 0)) - sink, q = r * (1 + 0.03f * f) + face * 0.045f * high + 0.05f * high * (1 - u * u), px = cos(b) * q, pz = sin(b) * q; int col = bronze(m, px, y, pz, face * cos(b) - sin(b) * u * 0.35f, 0.25f, face * sin(b) + cos(b) * u * 0.35f); if (i == 0 || i == n || k == rows) col = blend(col, WHITE, 0.18f); else if (k == 2 && i == 2) col = blend(col, WHITE, 0.3f); else col = blend(col, GROOVE, 0.38f); if (k <= 1) col = blend(col, GREEN, (0.75f - 0.45f * k) * (0.6f + 0.4f * rnd(i + salt * 5, 3))); m.node(px, Math.max(-0.03f, y), pz, 0.4f, 0.4f, col | 0xFF000000); } m.net(MOON, false, n + 1); }
        float q = r * 1.015f + side * (0.06f * high) + 0.05f * high, y = 0.52f * high - sink; if (y > 0) point3(m, c * (q - side * 0.02f * high), y, d * (q - side * 0.02f * high), c * side * 0.22f * high, 0, d * side * 0.22f * high, 0.13f * high, 0.17f * high, 0.25f, 1, 6, 0, DARK, BRONZE, 1);
        if (m.some(10, 0) > 6) for (int i = 0; i < 4; i++) { float b = a + (i % 2 == 0 ? -0.72f : 0.72f) * half / r, v = (i < 2 ? 0.28f : 0.80f) * high - sink, w = r * 1.015f + side * 0.055f * high + 0.025f * high; if (v > 0) stone(m, cos(b) * w, v, sin(b) * w, 0.040f * high, -b, 0, DARK, 0xFFFFE0A0); }
    }

    /** A Poison Lizard of bronze that runs along; its body swings from side to side, its eyes and back are green. Heads along the direction dx, dz. */
    private static void lizard(MagicMesh m, float cx, float cz, float r, float a, float dir, float s, float t, float left) {
        if (left < 0.06f) return; s *= left; int n = 12; float step = 0.21f * s / r;
        for (int i = 0; i < n; i++) { float b = a - dir * i * step, w = 0.10f * s * sin(t * 0.7f - i * 0.75f) * (0.3f + i / 9f), q = r + w, f = i / (n - 1f); X[i] = cx + cos(b) * q; Z[i] = cz + sin(b) * q; Y[i] = s * (0.20f - 0.10f * f); W[i] = s * (i == 0 ? 0.045f : i == 1 ? 0.115f : i == 2 ? 0.145f : i == 3 ? 0.10f : i < 7 ? 0.155f - 0.012f * (i - 4) : 0.115f * (1 - (i - 6) / 5.4f) + 0.006f); }
        float hx = X[2], hz = Z[2], ha = a - dir * 2 * step, ox = cos(ha), oz = sin(ha), fx = -sin(ha) * dir, fz = cos(ha) * dir;
        for (int k = 0; k < 4; k++) { int j = k < 2 ? 4 : 7; float b = a - dir * j * step, e = k % 2 == 0 ? 1 : -1, sw = 0.10f * s * sin(t * 0.7f + (k == 0 || k == 3 ? 0 : PI)), lx = cos(b) * e, lz = sin(b) * e, gx = -sin(b) * dir * sw, gz = cos(b) * dir * sw; point3(m, X[j] + lx * 0.08f * s, 0.17f * s, Z[j] + lz * 0.08f * s, lx * 0.30f * s + gx, -0.15f * s, lz * 0.30f * s + gz, 0.050f * s, 0.06f * s, 0.6f, 1, 4, 0, DARK, BRONZE, 1); }
        int sides = m.some(7, 4); for (int i = 0; i < n; i++) { int p0 = Math.max(0, i - 1), p1 = Math.min(n - 1, i + 1); float dx = X[p1] - X[p0], dz = Z[p1] - Z[p0], l = Math.max(1e-4f, len(dx, 0, dz)); dx /= l; dz /= l; for (int k = 0; k <= sides; k++) { float g = TAU * (k % sides) / sides, c = cos(g), e = sin(g), px = X[i] - dz * c * W[i] * 1.15f, py = Y[i] + e * W[i] * 0.8f, pz = Z[i] + dx * c * W[i] * 1.15f; int col = bronze(m, px, py, pz, -dz * c, e, dx * c); if (e > 0.6f) col = blend(col, GREEN, 0.75f); m.node(px, py, pz, 0.4f, 0.4f, col | 0xFF000000); } } m.net(MOON, false, sides + 1);
        for (int e = -1; e <= 1; e += 2) stone(m, hx + ox * e * 0.12f * s + fx * 0.04f * s, 0.30f * s, hz + oz * e * 0.12f * s + fz * 0.04f * s, 0.035f * s, ha, 0.4f, GREEN, 0xFFB8FFE4);
    }

    /** Bronze Forge Field: shields rise out of molten seams all round the rim, spikes between them; three bronze lizards keep running their rounds inside. */
    @Override public void zone(MagicMesh m, float t, float dur, float r) {
        float over = clamp((t - dur + 9) / 9), left = 1 - smooth(over), s = 0.42f + 0.15f * r; if (left <= 0.03f) return; int c = Math.max(8, Math.min(m.some(18, 8), Math.round(TAU * r / (1.15f * s)))); float half = PI * r / c * 0.74f;
        for (int i = 0; i < c; i++) {
            float a = i * TAU / c, g = ease((t - 1.2f * (i % 4)) / 8) * (1 + 0.08f * sin(clamp((t - 1.2f * (i % 4)) / 10) * PI)) * left, b = a + PI / c; shield(m, a, r, half, 1.15f * s, g, t, i); if (g < 0.05f) continue; float l = s * (0.85f + 0.35f * rnd(i, 1)) * g, q = r * 1.03f; point3(m, cos(b) * q, -0.04f, sin(b) * q, cos(b) * 0.35f * l, l, sin(b) * 0.35f * l, 0.10f * s, 0.13f * s, 0.12f, 1, 4, b, DARK, BRONZE, 1);
        }
        float heat = left * (0.35f + 0.65f * (1 - smooth((t - 6) / 16))) * smooth(t / 3); m.ring(0, r * 0.90f, alpha(HOT, 0)); m.ring(0.02f, r * 0.99f, alpha(HOT, 0.95f * heat)); m.ring(0.42f * s, r * 1.0f, alpha(HOT, 0)); m.turned(SOFT, true, 0, 0.03f, 0, 0, 1, 0, m.some(30, 14), 0, 0, 0.5f, 0.5f, 0, EVEN);
        for (int i = 0; i < 3; i++) lizard(m, 0, 0, r * (0.72f - 0.13f * (i % 2)), i * TAU / 3 + (i % 2 == 0 ? 1 : -1) * t * 0.035f / Math.max(0.6f, r / 4), i % 2 == 0 ? 1 : -1, 1.25f * s, t + i * 3, smooth((t - 6 - 2 * i) / 6) * left);
        for (int i = 0, k = m.some(9, 4); i < k; i++) { float f = frac(t * 0.022f + rnd(i, 2)), a = i * 2.4f; m.sprite(SPARK, true, cos(a) * r * 0.98f, s * (0.1f + 1.7f * f), sin(a) * r * 0.98f, 0.13f * s * (1 - f), 0, alpha(f < 0.4f ? WHITE : HOT, left * smooth(f * 6))); }
    }

    /** One wing: feathers of bronze that fan out from the shoulder. {@code side} -1 or 1, {@code o} 0 folded .. 1 open. */
    private static void wing(MagicMesh m, float p, float side, float o, float drop) {
        for (int row = 0; row < 2; row++) for (int i = 0, n = m.some(row == 0 ? 8 : 6, 4); i < n; i++) { float f = i / (n - 1f), a = mix(1.45f, mix(1.25f, -0.35f, f), o), l = p * (row == 0 ? 2.9f - 1.2f * f : 1.6f - 0.6f * f) * (0.25f + 0.75f * o), sx = side * p * (0.22f + 0.30f * o * f), y = p * (0.55f - 0.32f * f) - drop * (0.4f + rnd(i, 7)), dx = side * cos(a) * l, dy = sin(a) * l; point3(m, sx, y, -0.28f * p + 0.05f * p * row, dx, dy, -0.30f * l * (1 - 0.4f * o), 0.165f * p * (row == 0 ? 1 : 0.85f), 0.07f * p, 0.62f, 0.22f, 6, 0, i % 3 == 2 ? 0xFF2A5E4C : DARK, i % 3 == 2 ? 0xFFB6E0B8 : BRONZE, 1); }
    }

    /** Sekke Shooting Star: chips rush together, the ball swells and its peaks burst out to every side; two wings of bronze open behind it; then everything goes dull, cracks and rains down. */
    @Override public void burst(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), pull = clamp(e / 0.14f), h = clamp((e - 0.14f) / 0.86f), foot = -0.95f * p, out = ease(h * 6), fall = smooth((h - 0.52f) / 0.40f), r = 0.62f * p;
        if (h <= 0) { for (int i = 0, n = m.some(20, 8); i < n; i++) { float d = 2.4f * p * (1 - pull * pull); chip(m, FlowSolids.way(i, n, 0) * d, FlowSolids.way(i, n, 1) * d, FlowSolids.way(i, n, 2) * d, 0.17f * p, i + t * 0.5f, i); } ball(m, 0, 0, 0, r * pull, 0.4f * t, 0, 0, 1); return; }
        m.light(0, 0, 0, 1.9f * p, HOT, clamp(1 - h * 4)); m.halo(0, 0, 0, 0.8f * p, 1.7f * p, alpha(HOT, 0.45f * (1 - fall))); sparks(m, 0, 0, 0, 2.6f * p, h * 1.5f, 20, 5, WHITE, HOT);
        if (fall < 0.7f) { ball(m, 0, 0, 0, r * (1 + 0.10f * sin(clamp(h * 7) * PI)) * (1 - 0.6f * fall), 0.5f + 0.35f * out, (0.35f + 2.05f * out) * (1 - 1.42f * fall), 17, 1); float o = ease((h - 0.08f) * 4.5f); wing(m, p * (1 - 0.7f * fall), -1, o, 1.6f * p * fall * fall); wing(m, p * (1 - 0.7f * fall), 1, o, 1.6f * p * fall * fall); }
        for (int i = 0, n = m.some(26, 10); i < n; i++) { boolean late = i % 2 == 1; float g = late ? clamp((h - 0.50f) / 0.50f) : clamp(h / 0.8f), v = 0.5f + 0.7f * rnd(i, 5); if (g <= 0 || g >= 1) continue; float a = i * 2.4f, d = p * (0.6f + 2.3f * v * ease(g)), y = p * ((late ? 0.9f * (rnd(i, 6) - 0.2f) : 0) + 2.6f * v * g - 5.0f * g * g); chip(m, cos(a) * d, Math.max(foot + 0.04f * p, y), sin(a) * d, 0.15f * p * (0.7f + 0.5f * rnd(i, 8)) * (1 - smooth((g - 0.75f) / 0.25f)), 6 * Math.min(g, 0.7f) + i, i); }
    }
}
