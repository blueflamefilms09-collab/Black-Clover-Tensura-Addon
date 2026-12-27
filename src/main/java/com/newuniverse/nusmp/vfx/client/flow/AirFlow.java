package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowWet.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Air Magic: air pressed so hard that you see it: white scarves of wind with a curled end, clear shells of pressure, rings that hang in the air where the shot went through. */
final class AirFlow implements FlowTrio {
    private static final int SHADE = 0xFF6FA9C4, PALE = 0xFFF2FCFF, WHITE = 0xFFFFFFFF, CLEAR = 0xFFBFEFFF, LEAFY = 0xFF6FB04A;

    /** A broken ring of wind across n: {@code arcs} scarves that chase each other. */
    private static void gyre(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float r, float half, int arcs, float turn, float part, float left) {
        if (r < 0.04f || half < 0.012f + 0.006f * r || left < 0.04f) return;
        int n = Math.max(6, m.some(13, 6)); axes(nx, ny, nz); float ax = F[3], ay = F[4], az = F[5], bx = F[6], by = F[7], bz = F[8];
        for (int k = 0; k < arcs; k++) { for (int i = 0; i < n; i++) { float f = i / (n - 1f), a = turn + (k + f * part) * TAU / arcs, q = r * (1 + 0.10f * (f - 0.5f)), c = cos(a) * q, d = sin(a) * q; X[i] = x + ax * c + bx * d; Y[i] = y + ay * c + by * d; Z[i] = z + az * c + bz * d; W[i] = half * thick(f); } rope(m, n, 5, left); }
    }
    /** How thick a scarf of wind is along its length: thin behind, full before its head, round in front. */
    private static float thick(float f) { return (float) Math.sqrt(clamp(f * 1.02f)) * (float) Math.pow(clamp((1 - f) * 3.2f), 0.6f) * (0.35f + 0.65f * f) + 0.004f; }

    /** A scarf that flies from a point along d and rolls up at its end like a wave, towards s. */
    private static void curl(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float sx, float sy, float sz, float l, float roll, float half, float left) {
        if (l < 0.05f || half < 0.012f + 0.008f * l || left < 0.04f) return; int n = Math.max(8, m.some(17, 8)); float ang = 0, step = l / (n - 1) * 1.5f, u = 0, v = 0;
        for (int i = 0; i < n; i++) { float f = i / (n - 1f); X[i] = x + dx * u + sx * v; Y[i] = y + dy * u + sy * v; Z[i] = z + dz * u + sz * v; W[i] = half * (float) Math.pow(sin(PI * clamp(0.05f + f * 0.93f)), 0.7f) * (1 - 0.45f * f); float s = step * (1.35f - 0.95f * f); u += cos(ang) * s; v += sin(ang) * s; ang = roll * (float) Math.pow(f, 1.7f); } rope(m, n, 6, left);
    }

    /** The bow wave before a fast thing at x: a clear bell, open behind, white along its outline. */
    private static void bell(MagicMesh m, float x, float r, float deep, float left) {
        int n = m.some(18, 9), rows = m.some(7, 4);
        for (int k = 0; k <= rows; k++) for (int i = 0; i <= n; i++) {
            float f = k / (float) rows, a = TAU * (i % n) / n, q = r * (float) Math.sqrt(f), px = x - deep * f, c = cos(a), d = sin(a), nx = 0.5f * r / deep, l = len(nx, 1, 0), ex = m.eye(0) - px, ey = m.eye(1) - c * q, ez = m.eye(2) - d * q, e = Math.max(1e-4f, len(ex, ey, ez)), face = Math.abs((nx * ex + c * ey + d * ez) / (l * e));
            m.node(px, c * q, d * q, 0.5f, 0.5f, alpha(blend(CLEAR, WHITE, 1 - face), left * (0.16f + 0.78f * (1 - face) * (1 - face)) * (1 - 0.55f * f)));
        }
        m.net(SOFT, false, n + 1);
    }

    /** Air Bullet: scarves wind up before the hand into a hard ball of air; it goes off with a bow wave before it and rings that stay hanging behind; at the target the pressure opens in one great ring and rolls away in curls. */
    @Override public void cast(MagicMesh m, float t, float dur, float L, float p, int kind) {
        dye(SHADE, PALE, WHITE);
        float arrive = 0.42f * dur, draw = clamp(t / (0.13f * dur)), go = clamp((t - 0.09f * dur) / (0.33f * dur)), h = clamp((t - arrive) / (dur - arrive)), x = L * go * (0.55f + 0.45f * go);
        if (draw < 1) gyre(m, 0.1f * p, 0, 0, 1, 0, 0, p * (0.95f - 0.62f * draw), 0.07f * p, 3, 5 * draw, 0.85f, 1);
        if (h <= 0) {
            m.orb(SOFT, false, x, 0, 0, 0.36f * p * draw, 0, alpha(CLEAR, 0.75f), EVEN, 16); m.orb(SOFT, false, x, 0, 0, 0.37f * p * draw, 0, alpha(WHITE, 0.95f), RIM, 16); m.sprite(SOFT, true, x + 0.1f * p, 0.14f * p, 0.1f * p, 0.22f * p, 0, 0xE0FFFFFF);
            gyre(m, x, 0, 0, 1, 0.3f, 0, 0.40f * p * draw, 0.05f * p, 2, -t * 1.1f, 0.8f, 1);
            if (go > 0) { bell(m, x + 0.62f * p, 0.95f * p, 1.15f * p, smooth(go * 6)); bell(m, x + 0.20f * p, 1.15f * p, 1.35f * p, 0.7f * smooth(go * 6)); }
        }
        float tail = Math.min(x, 2.6f * p) * (1 - smooth(h * 4));
        if (tail > 0.15f && go > 0) for (int k = 0; k < 3; k++) { int n = Math.max(8, m.some(15, 8)); for (int i = 0; i < n; i++) { float f = i / (n - 1f), at = x - tail * (1 - f), a = at * 2.0f / p - t * 0.55f + k * TAU / 3, q = p * (0.62f - 0.28f * f); X[i] = at; Y[i] = cos(a) * q; Z[i] = sin(a) * q; W[i] = 0.092f * p * thick(f); } rope(m, n, 5, 1); }   // the wake: three scarves twisted like a rifle's groove
        for (int i = 0, n = Math.max(2, Math.min(m.some(5, 3), Math.round(L / (0.9f * p)))); i < n; i++) {                // smoke rings of nothing but air
            float f = (i + 0.7f) / n, age = go <= 0 ? 0 : (t - 0.09f * dur - 0.33f * dur * f * (1.25f - 0.25f * f)) / (0.42f * dur); if (age <= 0 || age >= 1) continue; gyre(m, L * f, 0, 0, 1, 0, 0, p * (0.42f + 0.62f * ease(age)), 0.105f * p * (1 - age) * smooth(age * 8), 2, i + t * 0.12f, 0.97f, 1);
        }
        if (h > 0) {
            m.light(L, 0, 0, 1.0f * p, CLEAR, clamp(1 - h * 6)); float e = ease(h * 1.6f), thin = 1 - smooth((h - 0.25f) / 0.7f);
            m.orb(SOFT, false, L, 0, 0, p * (0.4f + 1.5f * e), 0, alpha(WHITE, 0.85f * clamp(1 - h * 2.2f)), RIM, 22);
            gyre(m, L, 0, 0, 1, 0, 0, p * (0.45f + 1.75f * e), 0.21f * p * thin * (1 - 0.35f * e), 3, 2 * e, 0.97f, 1); gyre(m, L + 0.35f * p * e, 0, 0, 1, 0, 0, p * (0.25f + 1.0f * e), 0.11f * p * thin, 2, -3 * e, 0.95f, 1);
            for (int i = 0, n = m.some(6, 4); i < n; i++) { float a = i * TAU / n + 0.4f, c = cos(a), d = sin(a), g = ease((h - 0.04f) * 2.2f), q = p * (0.3f + 0.7f * g); curl(m, L + 0.15f * p, c * q, d * q, 0.55f, c * 0.83f, d * 0.83f, 0.83f, -c * 0.55f, -d * 0.55f, 1.7f * p * g, 5.2f, 0.10f * p * thin, 1); }
        }
    }

    /** Dead Air / Vacuum Seal: the air runs round the place in long scarves, faster and higher, and is drawn up and away; inside stands a clear bell in which nothing moves. */
    @Override public void zone(MagicMesh m, float t, float dur, float r) {
        dye(SHADE, PALE, WHITE);
        float over = clamp((t - dur + 9) / 9), in = ease(t / 10), left = 1 - smooth(over), live = in * left, s = 0.42f + 0.15f * r, high = 2.7f * s; if (live <= 0.02f) return;
        gyre(m, 0, 0.10f * s, 0, 0, 1, 0, r * 0.98f, 0.115f * s * live, r > 4 ? 5 : 4, t * 0.075f, 0.93f, 1); gyre(m, 0, 0.07f * s, 0, 0, 1, 0, r * 0.62f, 0.07f * s * live, 3, -t * 0.09f, 0.9f, 1);
        int n = Math.max(8, m.some(16, 8));
        for (int i = 0, k = m.some(11, 6); i < k; i++) {                                        // scarves that climb the wall of the still air
            float f0 = frac(t * 0.0165f + i / (float) k), fade = smooth(f0 * 5) * (1 - smooth((f0 - 0.70f) / 0.30f)) * live, a0 = i * 2.39996f + t * 0.085f, up = high * (0.10f + 0.95f * f0), sway = rnd(i, 1); if (fade < 0.06f) continue;
            for (int j = 0; j < n; j++) { float f = j / (n - 1f), a = a0 + f * (1.15f + 0.4f * sway), y = up + high * 0.20f * f, q = r * (0.98f - 0.30f * smooth(y / high) * smooth(y / high)) * (1 + 0.03f * sin(a * 3 + t * 0.2f)); X[j] = cos(a) * q; Y[j] = y; Z[j] = sin(a) * q; W[j] = s * (0.115f + 0.05f * sway) * thick(f) * fade; } rope(m, n, 6, 1);
        }
        int c = m.some(26, 12), rows = m.some(8, 5);
        for (int k = 0; k <= rows; k++) for (int i = 0; i <= c; i++) { float f = k / (float) rows, a = TAU * (i % c) / c, y = high * sin(f * PI / 2), q = r * 0.93f * cos(f * PI / 2 * 0.985f), nx = cos(a), nz = sin(a), ny = 0.7f * f, ex = m.eye(0) - nx * q, ey = m.eye(1) - y, ez = m.eye(2) - nz * q, e = Math.max(1e-4f, len(ex, ey, ez) * len(1, ny, 0)), face = Math.abs((nx * ex + ny * ey + nz * ez) / e); m.node(nx * q, y * in + 0.02f, nz * q, 0.5f, 0.5f, alpha(blend(CLEAR, WHITE, 1 - face), live * (0.06f + 0.50f * (float) Math.pow(1 - face, 2.4f)))); } m.net(SOFT, false, c + 1);
        for (int i = 0, k = m.some(10, 4); i < k; i++) { float f = frac(t * 0.010f + rnd(i, 3)), a = i * 2.4f + t * 0.11f, q = r * (1.0f - 0.25f * f), l = 0.17f * s * live * smooth(f * 6) * (1 - smooth((f - 0.85f) / 0.15f)), y = high * (0.05f + 0.9f * f), w = t * 0.25f + i; if (l < 0.01f) continue; leaf(m, cos(a) * q, y, sin(a) * q, l, w, -sin(a), cos(a)); }
    }
    /** A leaf torn off the ground, so that you see the wind. */
    private static void leaf(MagicMesh m, float x, float y, float z, float l, float w, float tx, float tz) { for (int k = 0; k <= 3; k++) { float f = k / 3f - 0.5f; m.point(x + tx * l * 2 * f, y + l * (0.6f * f * sin(w) - 1.2f * f * f), z + tz * l * 2 * f, l * 0.5f * cos(PI * f * 0.94f), blend(0xFF3F7A2C, LEAFY, 0.5f + 0.5f * sin(w))); } m.blade(MOON, false, 0, 0.5f, -tz * cos(w), sin(w), tx * cos(w)); }

    /** Pressure Burst: the air is drawn in and wound up into a ball that trembles; then it lets go: a ring over the ground, a clear shell, and scarves that roll away to all sides. */
    @Override public void burst(MagicMesh m, float t, float dur, float p) {
        dye(SHADE, PALE, WHITE);
        float e = clamp(t / dur), wind = clamp(e / 0.20f), h = clamp((e - 0.20f) / 0.80f), foot = -0.95f * p, go = ease(h * 1.7f), thin = 1 - smooth((h - 0.30f) / 0.68f);
        if (h <= 0) { float q = p * (1.7f - 1.05f * ease(wind)) * (1 + 0.04f * sin(t * 3)); m.orb(SOFT, false, 0, 0, 0, 0.92f * q, 0, alpha(CLEAR, 0.55f * wind), EVEN, 18); m.orb(SOFT, false, 0, 0, 0, 0.94f * q, 0, alpha(WHITE, 0.95f * wind), RIM, 18); for (int k = 0; k < 4; k++) gyre(m, 0, 0, 0, sin(k * 1.9f), 0.8f, cos(k * 1.9f), q, 0.075f * p * (0.5f + 0.5f * wind), 2, t * (0.7f + 0.1f * k) + k, 0.9f, 1); return; }
        m.light(0, 0, 0, 1.6f * p, CLEAR, clamp(1 - h * 6)); m.orb(SOFT, false, 0, 0, 0, p * (0.6f + 2.1f * go), 0, alpha(WHITE, 0.9f * clamp(1 - h * 1.9f)), RIM, 26);
        gyre(m, 0, foot + 0.14f * p, 0, 0, 1, 0, p * (0.6f + 2.2f * go), 0.22f * p * thin, 5, 1.6f * go, 0.97f, 1); gyre(m, 0, foot + 0.30f * p, 0, 0, 1, 0, p * (0.4f + 1.35f * go), 0.13f * p * thin, 3, -2.4f * go, 0.93f, 1);
        for (int i = 0, n = m.some(9, 5); i < n; i++) { float a = i * TAU / n + 0.5f * rnd(i, 1) + 0.5f * go, hi = 0.10f + 0.95f * (i % 3) / 2f, c = cos(a) * cos(hi), d = sin(a) * cos(hi), y = sin(hi), g = ease((h - 0.03f * (i % 3)) * 2.0f), q = p * (0.4f + 0.95f * g); curl(m, c * q, y * q, d * q, c, y, d, -cos(a) * y, cos(hi), -sin(a) * y, p * (1.5f + 0.6f * rnd(i, 2)) * g, 5.6f, p * 0.135f * thin, 1); }
        for (int i = 0, n = m.some(12, 5); i < n; i++) { float a = i * 2.4f, q = p * (0.7f + 2.1f * go * (0.7f + 0.4f * rnd(i, 3))); m.sprite(CLOUD, false, cos(a) * q, foot + 0.16f * p, sin(a) * q, p * (0.18f + 0.35f * go), i, alpha(0xFFE9F2F0, 0.50f * thin)); }
        for (int i = 0, n = m.some(8, 3); i < n; i++) { float a = i * 2.4f + h, v = 0.6f + 0.6f * rnd(i, 4); leaf(m, cos(a) * 2.2f * p * v * go, foot + p * (0.2f + 3.0f * v * h - 2.4f * h * h), sin(a) * 2.2f * p * v * go, 0.15f * p * thin, t * 0.5f + i, -sin(a), cos(a)); }
    }
}
