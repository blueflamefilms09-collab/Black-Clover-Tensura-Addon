package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowWet.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Blood Magic: thick, dark, glossy blood that obeys: it flies as a jet, hardens into thorns, and hangs over its prey as a red cell held up by ropes, the Blood Cage. */
final class BloodFlow implements FlowTrio {
    private static final int DEEP = 0xFF2E0006, RED = 0xFFC30E22, GLOSS = 0xFFFFD6DC, PINK = 0xFFFF7E9A, WHITE = 0xFFFFF2F4, HARD = 0xFF5C0310;

    /** A thorn of hardened blood: dark at its foot, bright along its edges. */
    private static void spike(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float half, float turn, float left) { if (len(dx, dy, dz) > 0.02f) point3(m, x, y, z, dx, dy, dz, half, half * 0.75f, 0.22f, 0.8f, 5, turn, HARD, 0xFFFF4A5E, left); }

    /** The skin of the cell: a see-through red, darker where it turns away, with the sky in it. */
    private static void skin(MagicMesh m, float x, float y, float z, float r, float t, float left) {
        int n = m.some(18, 9), rows = m.some(11, 6); float ex = m.eye(0) - x, ey = m.eye(1) - y, ez = m.eye(2) - z, l = Math.max(1e-4f, len(ex, ey, ez));
        for (int k = 0; k <= rows; k++) for (int i = 0; i <= n; i++) {
            float a = PI * k / rows, b = TAU * (i % n) / n, c = -cos(a), d = sin(a), u = cos(b) * d, w = sin(b) * d, face = (u * ex + c * ey + w * ez) / l, q = r * (1 + 0.02f * sin(b * 3 + t * 0.4f) * d), gloss = clamp(u * 0.42f + c * 0.80f + w * 0.42f); gloss *= gloss; gloss *= gloss;
            m.node(x + u * q, y + c * q, z + w * q, 0.5f, 0.5f, alpha(blend(blend(DEEP, RED, 0.45f + 0.35f * Math.abs(face) + 0.2f * c), GLOSS, 0.75f * gloss * gloss), left * (face < -0.1f ? 0.55f : 0.50f + 0.30f * (1 - Math.abs(face)))));
        }
        m.net(SOFT, false, n + 1);
    }

    /** The red cell: see-through, a bright rim, white capillaries that wander over it, dark clots that turn inside. */
    private static void cell(MagicMesh m, float x, float y, float z, float r, float t, float left) {
        if (r < 0.03f || left < 0.04f) return;
        m.halo(x, y, z, 1.1f * r, 1.7f * r, alpha(RED, 0.55f * left)); skin(m, x, y, z, r, t, left);
        for (int i = 0, n = m.some(5, 3); i < n; i++) { float a = i * 2.4f + t * 0.06f, q = r * (0.35f + 0.25f * rnd(i, 1)); glob(m, x + cos(a) * q, y + r * 0.45f * sin(a * 1.3f + i), z + sin(a) * q, cos(a + 1.5f), 0.2f, sin(a + 1.5f), r * (0.10f + 0.07f * rnd(i, 2)), 0.6f, t, i, 7, left); }
        for (int k = 0, n = m.some(17, 7); k < n; k++) {                                        // capillaries: thin branches over the skin of the ball
            float a = k * 2.39996f + t * 0.012f, u = -0.85f + 1.7f * (k + 0.5f) / n, bend = (rnd(k, 3) - 0.5f) * 2.4f; for (int i = 0; i <= 12; i++) { float f = i / 12f, v = clamp(0.5f + 0.5f * u + 0.42f * (f - 0.5f)) * PI, b = a + bend * f + 0.16f * sin(f * 8 + k), s = sin(v) * r * 1.01f; m.point(x + cos(b) * s, y - cos(v) * r * 1.01f, z + sin(b) * s, r * 0.030f * sin(PI * clamp(f * 0.98f + 0.01f)) + 0.002f, alpha(k % 4 == 0 ? WHITE : PINK, 0.75f * left)); } m.ribbon(RIBBON, true, 0, 0.5f);
        }
        m.orb(SOFT, true, x, y, z, r * 1.02f, 0, alpha(PINK, 0.95f * left), RIM, 22); m.sprite(SOFT, true, x + 0.30f * r, y + 0.55f * r, z + 0.30f * r, 0.30f * r, 0, alpha(WHITE, 0.55f * left));
    }

    /** Jets of Blood: drops run together before the hand, a jet with a hardened point shoots out, two strands winding round it; it splashes on the target and at once stands there as thorns, then they melt. */
    @Override public void cast(MagicMesh m, float t, float dur, float L, float p, int kind) {
        dye(DEEP, RED, GLOSS);
        float arrive = 0.42f * dur, draw = clamp(t / (0.14f * dur)), go = clamp((t - 0.08f * dur) / (0.34f * dur)), h = clamp((t - arrive) / (dur - arrive)), x = L * go * (0.6f + 0.4f * go), size = Math.min(3.4f * p, 0.75f * L);
        if (draw < 1) for (int i = 0, n = m.some(8, 4); i < n; i++) { float a = i * TAU / n + 2.4f * draw, q = p * 0.75f * (1 - draw * draw); glob(m, 0.35f * p * draw, cos(a) * q, sin(a) * q, 0.4f, -cos(a), -sin(a), p * 0.085f, 0.9f, t, i, 7, 1); }
        float tail = h <= 0 ? Math.max(0, x - size * go) : Math.min(L, L - size * (1 - ease(h * 4.5f)));
        if (x - tail > 0.12f * p && h < 0.24f) {
            int n = 13; for (int i = 0; i < n; i++) { float f = i / (n - 1f), at = mix(tail, x, f); X[i] = at; Y[i] = 0.06f * p * sin(at * 2.1f / p - t * 0.9f) * (1 - f); Z[i] = 0.06f * p * cos(at * 1.7f / p - t * 0.8f) * (1 - f); W[i] = 0.17f * p * smooth(f * 1.6f) * (1 + 0.16f * sin(f * 13 - t * 1.3f)) + 0.004f; } rope(m, n, 10, 1);
            for (int k = 0; k < 2; k++) { n = 16; for (int i = 0; i < n; i++) { float f = i / (n - 1f), at = mix(tail, x, f * 0.94f), a = at * 3.2f / p - t * 0.7f + k * PI, q = p * (0.30f - 0.10f * f) * smooth(f * 3); X[i] = at; Y[i] = cos(a) * q; Z[i] = sin(a) * q; W[i] = 0.045f * p * smooth(f * 4) + 0.003f; } rope(m, n, 5, 1); }
            if (h <= 0) { spike(m, x - 0.12f * p, 0, 0, 0.62f * p, 0, 0, 0.19f * p, t * 0.4f, 1); for (int i = 0; i < 3; i++) { float a = i * TAU / 3 + t * 0.4f; spike(m, x - 0.25f * p, cos(a) * 0.12f * p, sin(a) * 0.12f * p, -0.10f * p, cos(a) * 0.30f * p, sin(a) * 0.30f * p, 0.07f * p, a, 1); } m.halo(x, 0, 0, 0.3f * p, 0.7f * p, alpha(RED, 0.5f)); }
        } else if (h <= 0) glob(m, x + 0.35f * p * draw, 0, 0, 1, 0, 0, 0.22f * p * draw, 0.4f, t, 1, 12, 1);
        for (int i = 0, n = m.some(14, 5); i < n; i++) { float f = (i + 0.5f) / n, age = (t - 0.08f * dur - 0.34f * dur * f) / (0.45f * dur); if (age <= 0 || age >= 1) continue; glob(m, L * f + 0.3f * p * age, p * ((rnd(i, 1) - 0.4f) * 0.5f - 1.3f * age * age), p * (rnd(i, 2) - 0.5f) * (0.5f + 0.5f * age), 0.3f, -2 * age, 0, p * (0.03f + 0.035f * rnd(i, 3)) * (1 - age * age), 0.9f, t, i, 5, 1); }
        if (h > 0) {
            float melt = smooth((h - 0.62f) / 0.38f), out = ease((h - 0.02f) * 6), left = 1 - smooth((h - 0.86f) / 0.14f); crown(m, L - 0.1f * p, 0, 0, -1, 0.2f, 0, 0.95f * p, 0.55f * p, h * 1.7f, 9, 3, 1); m.light(L, 0, 0, p, PINK, clamp(1 - h * 5));
            for (int i = 0, n = m.some(15, 8); i < n; i++) { float sx = FlowSolids.way(i, n, 0), sy = FlowSolids.way(i, n, 1), sz = FlowSolids.way(i, n, 2), l = p * (0.70f + 0.75f * rnd(i, 4)) * out * (1 - melt); spike(m, L + sx * 0.18f * p, sy * 0.18f * p - 0.7f * p * melt * melt, sz * 0.18f * p, sx * l, sy * l + 0.1f * l - 0.5f * p * melt * l, sz * l, 0.085f * p * (1 - 0.6f * melt), i, 1); }
            glob(m, L, -0.6f * p * melt * melt, 0, 0, 1, 0, 0.34f * p * out * (1 - 0.75f * melt), 0.1f, t, 2, 14, left);
            for (int i = 0, n = m.some(18, 6); i < n; i++) { float d = p * (0.3f + 1.3f * ease(h * 1.2f) * (0.6f + 0.6f * rnd(i, 5))), y = FlowSolids.way(i, n, 1) * d + 0.5f * p * h - 2.0f * p * h * h; glob(m, L + FlowSolids.way(i, n, 0) * d, y, FlowSolids.way(i, n, 2) * d, FlowSolids.way(i, n, 0), FlowSolids.way(i, n, 1) + 0.5f - 3 * h, FlowSolids.way(i, n, 2), p * (0.05f + 0.05f * rnd(i, 6)) * (1 - h * h), 0.8f, t, i, 6, 1); }
        }
    }

    /** Blood Cage: a pool spreads, ropes of blood rise out of its rim, bend inwards and hold up a great red cell full of capillaries; drops climb from the pool into it. */
    @Override public void zone(MagicMesh m, float t, float dur, float r) {
        dye(0xFF1C0004, 0xFF8E0A1A, GLOSS);
        float over = clamp((t - dur + 9) / 9), left = 1 - smooth(over), s = 0.42f + 0.15f * r, in = ease(t / 9), live = in * left; if (left <= 0.02f) return;
        int n = m.some(32, 14), rows = m.some(8, 5);
        for (int k = 0; k <= rows; k++) for (int i = 0; i <= n; i++) {                          // the pool: a film with thickness, slow rings run through it
            float f = 1 - (1 - k / (float) rows) * (1 - 0.35f * k / rows), a = TAU * (i % n) / n, edge = 1 + 0.06f * sin(a * 3 + 1) + 0.04f * sin(a * 5 + 2), q = r * 1.03f * f * edge * live, w = 1.1f * cos(f * r * 4.5f / s - t * 0.22f) * smooth(f * 3), rim = f > 0.86f ? 1.6f : 0, c = cos(a), d = sin(a), nx = c * (w * 0.5f + rim) - d * 0.32f * sin(a * 4 + f * 5 + t * 0.08f), nz = d * (w * 0.5f + rim) + c * 0.32f * sin(a * 4 + f * 5 + t * 0.08f);
            m.node(c * q, k == rows ? 0.02f : 0.02f + 0.085f * s + 0.03f * s * sin(f * r * 4.5f / s - t * 0.22f), d * q, 0.4f, 0.4f, wet(m, c * q, 0.06f, d * q, nx, 1, nz, 1));
        }
        m.net(MOON, false, n + 1); dye(DEEP, RED, GLOSS);
        float ball = 1.42f * s * ease((t - 5) / 10) * (1 - ease(over * 1.6f)) * (1 + 0.035f * sin(t * 0.34f)), hang = 3.85f * s;
        for (int i = 0, b = m.some(10, 6); i < b; i++) {                                        // the ropes that hold it
            float a = i * TAU / b + 0.2f, g = clamp((t - 2 - 3 * rnd(i, 1)) / 9) * left, tw = 0.55f * (rnd(i, 2) - 0.5f), puls = frac(t * 0.04f + rnd(i, 3)); if (g < 0.08f) continue; int c = 10;
            for (int j = 0; j < c; j++) { float f = j / (c - 1f) * g, e = f * f * (3 - 2 * f), q = mix(r * 0.93f, 0.62f * ball, e) + 0.42f * s * sin(PI * f), b2 = a + tw * f + 0.05f * sin(t * 0.11f + i + f * 4); X[j] = cos(b2) * q; Z[j] = sin(b2) * q; Y[j] = 0.03f + (hang - 0.55f * ball) * (float) Math.pow(f, 1.25f); W[j] = s * (0.085f - 0.045f * f) * (1 + 0.7f * clamp(1 - Math.abs(f - puls) * 9)) * (j == c - 1 ? 0.3f : 1); } rope(m, c, 6, 1);
        }
        cell(m, 0, hang, 0, ball, t, clamp(left * 2));
        for (int i = 0, b = m.some(9, 5); i < b; i++) { float f = frac(t * 0.017f + rnd(i, 4)), a = i * 2.4f + 0.8f * f, q = mix(r * (0.35f + 0.5f * rnd(i, 5)), 0.3f * s, f * f); glob(m, cos(a) * q, 0.05f + (hang - 0.8f * ball) * f, sin(a) * q, 0, 1, 0, s * (0.045f + 0.04f * rnd(i, 6)) * smooth(f * 7) * (1 - smooth((f - 0.85f) / 0.15f)) * live, -0.7f, t, i, 6, 1); }
        if (over > 0) crown(m, 0, 0.1f, 0, 0, 1, 0, 1.3f * s, 1.0f * s, over * 0.98f, 9, 5, 1);
    }

    /** Blood Burst: a red cell swells round the body until it cannot hold; it ruptures, long hooked thorns whip out of it and harden, and everything falls as drops. */
    @Override public void burst(MagicMesh m, float t, float dur, float p) {
        dye(DEEP, RED, GLOSS);
        float e = clamp(t / dur), swell = clamp(e / 0.24f), h = clamp((e - 0.24f) / 0.76f), out = ease(h * 5.5f), melt = smooth((h - 0.55f) / 0.42f), foot = -0.95f * p;
        if (h <= 0) { cell(m, 0, 0, 0, p * (0.25f + 0.95f * ease(swell)) * (1 + 0.05f * sin(t * 2.6f) * swell), t, 1); return; }
        m.light(0, 0, 0, 1.8f * p, PINK, clamp(1 - h * 5)); m.orb(SOFT, true, 0, 0, 0, p * (1.2f + 1.3f * ease(h * 3)), 0, alpha(PINK, 0.8f * clamp(1 - h * 3.5f)), RIM, 20);
        crown(m, 0, foot, 0, 0, 1, 0, 1.55f * p, 0.50f * p, h * 1.5f, 8, 5, 1);
        for (int i = 0, n = m.some(10, 6); i < n; i++) {                                        // hooked whips, up, down and to all sides
            float a = i * TAU / n + 0.4f * rnd(i, 1), l = p * (1.55f + 0.7f * rnd(i, 2)), hi = i % 3 == 2 ? -0.15f : 0.45f + 0.95f * rnd(i, 3), g = out * (1 - 0.35f * melt), drop = 1.5f * p * melt * melt; int c = 10;
            for (int j = 0; j < c; j++) { float f = j / (c - 1f) * g, b = a + 0.35f * f * (i % 2 == 0 ? 1 : -1); X[j] = cos(b) * l * f; Z[j] = sin(b) * l * f; Y[j] = Math.max(foot + 0.03f, p * (hi * 2.6f * f * (1 - f * 0.92f)) - drop * (0.4f + f)); W[j] = p * 0.165f * (1 - 0.85f * j / (c - 1f)) * (j == c - 1 ? 0.1f : 1) * (1 - 0.8f * melt) + 0.002f; } rope(m, c, 7, 1);
            if (melt < 0.2f) for (int k = 0; k < 2; k++) { int q = 3 + 3 * k; spike(m, X[q], Y[q], Z[q], (k * 2 - 1) * -sin(a) * 0.42f * p * out, 0.34f * p * out, (k * 2 - 1) * cos(a) * 0.42f * p * out, 0.075f * p, i, 1); }
        }
        glob(m, 0, -0.75f * p * melt, 0, 0, 1, 0, p * 0.30f * (1 - 0.9f * melt), 0.1f, t, 2, 10, 1);
        for (int i = 0, n = m.some(20, 8); i < n; i++) { float a = i * 2.4f, v = 0.5f + 0.7f * rnd(i, 4), d = 2.3f * p * v * ease(h), y = p * (2.6f * v * h - 4.6f * h * h); if (y < foot) continue; glob(m, cos(a) * d, y, sin(a) * d, cos(a), 1.5f * v - 5 * h, sin(a), p * (0.06f + 0.07f * rnd(i, 5)) * (1 - 0.4f * h), 0.8f, t, i, 6, 1); }
    }
}
