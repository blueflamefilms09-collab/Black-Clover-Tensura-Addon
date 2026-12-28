package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Soul Magic: souls as pale fire with hollow eyes. They fly, circle and are set free. */
final class SoulFlow implements FlowTrio {
    private static final int DEEP = 0xFF1C6E72, TEAL = 0xFF72D9CC, MINT = 0xFFA6F2E2, PALE = 0xFFDFFFF6, WHITE = 0xFFFFFFFF, HOLLOW = 0xFF06282E;

    /** A dark oval hole in the head: 4 faces. The axes are the caller's: up u, side v, both across the way it looks. */
    private static void hole(MagicMesh m, float x, float y, float z, float ux, float uy, float uz, float vx, float vy, float vz, float hi, float wide, float left) {
        for (int i = 0; i <= 4; i++) { float g = PI * i / 4, c = -cos(g) * hi, s = Math.max(0.05f, sin(g)) * wide * (1.15f - 0.3f * i / 4f); for (int k = -1; k < 2; k += 2) m.node(x + ux * c + vx * s * k, y + uy * c + vy * s * k, z + uz * c + vz * s * k, 0.4f, 0.4f, alpha(HOLLOW, left)); }
        m.net(MOON, false, 2);
    }

    /** A quiet flame of soul fire on its foot: a soft coat, a body, a white heart. 15 faces. */
    private static void flame(MagicMesh m, float x, float y, float z, float high, float half, float t, int seed, float left) {
        if (high < 0.03f || left < 0.03f) return;
        for (int o = 0; o < 3; o++) { float h = high * (o == 0 ? 1.12f : o == 1 ? 0.9f : 0.55f); for (int i = 0; i <= 5; i++) { float f = i / 5f, w = half * 0.9f * f * sin(t * 0.33f - f * 4 + seed * 1.9f), v = half * 0.6f * f * sin(t * 0.27f - f * 3 + seed); m.point(x + w, y + h * f, z + v, half * (o == 0 ? 1.7f : o == 1 ? 1.05f : 0.5f) * sin(PI * (0.20f + 0.79f * (float) Math.pow(f, 0.75f))), alpha(o == 0 ? DEEP : o == 1 ? TEAL : PALE, left * (o == 0 ? 0.55f : 0.95f) * (1 - 0.75f * f))); } m.ribbon(SOFT, false, 0, 0.5f); }
    }

    /** One soul: a round head with hollow eyes and an open mouth that looks along dx, dy, dz, and a tail of fire that streams the other way and up. About 80 faces. */
    private static void soul(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float r, float rise, float t, int seed, float left) {
        if (r < 0.02f || left < 0.04f) return;
        float l = Math.max(1e-4f, len(dx, dy, dz)); dx /= l; dy /= l; dz /= l;
        float vx = dz, vz = -dx, h = Math.max(1e-3f, len(vx, 0, vz)); vx /= h; vz /= h; float ux = dy * vz, uy = dz * vx - dx * vz, uz = -dy * vx; if (uy < 0) { ux = -ux; uy = -uy; uz = -uz; }
        float bx = -dx * (1 - rise), by = -dy * (1 - rise) + rise, bz = -dz * (1 - rise); l = len(bx, by, bz); bx /= l; by /= l; bz /= l;
        m.halo(x, y, z, r, 3.0f * r, alpha(TEAL, 0.55f * left));
        for (int o = 0; o < 5; o++) {                                                     // fire that streams off it, always a little outside the body
            float a = o * TAU / 5 + seed + 0.3f * sin(t * 0.11f + o), ca = cos(a), sa = sin(a);
            for (int i = 0; i <= 8; i++) { float f = i / 8f, d = r * (4.6f * f - 0.35f), q = r * (1.12f - 0.8f * f) * (0.75f + 0.25f * smooth(f * 5)), w = r * (0.25f + 0.55f * f) * f * sin(t * 0.36f - f * 6 + seed + o * 1.7f); m.point(x + bx * d + (vx * ca + ux * sa) * q + vx * w, y + by * d + uy * sa * q + 0.3f * w, z + bz * d + (vz * ca + uz * sa) * q + vz * w, r * 0.62f * sin(PI * (0.14f + 0.84f * (float) Math.sqrt(f))), alpha(o % 2 == 0 ? TEAL : MINT, left * 0.85f * smooth(f * 6) * (1 - f))); }
            m.ribbon(SOFT, false, 0, 0.5f);
        }
        int n = 10, sides = m.some(12, 6);
        for (int i = 0; i < n; i++) {
            float f = i / (n - 1f), g = Math.min(1, f / 0.45f), b = clamp((f - 0.45f) / 0.55f), d = f < 0.45f ? -cos(PI * 0.62f * g) : -cos(PI * 0.62f) + b * 3.0f, w = f < 0.45f ? sin(PI * 0.62f * g) : 0.925f * (1 - b) * (1 - b) + 0.10f * sin(PI * b), q = 0.75f * b * sin(t * 0.36f - f * 6 + seed);
            X[i] = x + r * (bx * d + vx * q); Y[i] = y + r * by * d; Z[i] = z + r * (bz * d + vz * q); W[i] = Math.max(0.004f, r * w);
        }
        for (int i = 0; i < n; i++) for (int s = 0; s <= sides; s++) {
            float a = TAU * s / sides, c = cos(a), e = sin(a); axes(bx, by, bz); float nx = F[3] * c + F[6] * e, ny = F[4] * c + F[7] * e, nz = F[5] * c + F[8] * e;
            m.node(X[i] + nx * W[i], Y[i] + ny * W[i], Z[i] + nz * W[i], 0.4f, 0.4f, alpha(blend(shade(MINT, WHITE, nx, ny, nz), TEAL, 0.9f * i / (n - 1f)), left * (i < 5 ? 1 : 1 - (i - 4) / 5.2f)));
        }
        m.net(MOON, false, sides + 1);
        for (int k = -1; k < 2; k += 2) { float a = 0.50f, fx = dx * 0.80f + vx * a * k + ux * 0.24f, fy = dy * 0.80f + uy * 0.24f, fz = dz * 0.80f + vz * a * k + uz * 0.24f; l = r * 1.05f / len(fx, fy, fz); hole(m, x + fx * l, y + fy * l, z + fz * l, ux, uy, uz, vx * 0.85f - dx * 0.5f * k, 0, vz * 0.85f - dz * 0.5f * k, 0.36f * r, 0.24f * r, left); }
        float fx = dx * 0.93f - ux * 0.42f, fy = dy * 0.93f - uy * 0.42f, fz = dz * 0.93f - uz * 0.42f; l = r * 1.05f / len(fx, fy, fz); hole(m, x + fx * l, y + fy * l, z + fz * l, ux + dx * 0.4f, uy + dy * 0.4f, uz + dz * 0.4f, vx, 0, vz, r * (0.26f + 0.09f * sin(t * 0.3f + seed)), 0.16f * r, left);
    }

    /** One soul flies at the target, two small ones wind round it, and a thread of life flows back to the caster. */
    @Override public void cast(MagicMesh m, float t, float dur, float L, float p, int kind) {
        float arrive = 0.62f * dur, go = clamp(t / arrive), h = t - arrive, x = L * go * (0.55f + 0.45f * go), in = smooth(t / 3);
        for (int o = 0; o < 3; o++) { for (int i = 0; i <= 16; i++) { float f = i / 16f, a = f * 9 - t * 0.35f + o * TAU / 3, q = 0.24f * p * sin(PI * f), w = clamp(1 - Math.max(0, h) / (0.36f * dur)); m.point(x * f, cos(a) * q, sin(a) * q, 0.10f * p * (0.3f + f), alpha(o == 0 ? PALE : o == 1 ? TEAL : DEEP, w * (0.15f + 0.75f * f))); } m.ribbon(o == 0 ? RIBBON : LICK, false, 2, -t * 0.08f); }
        if (h < 0) {
            for (int k = 0; k < 2; k++) { float a = t * 0.5f + k * PI; soul(m, x - 0.65f * p, cos(a) * 0.55f * p, sin(a) * 0.55f * p, 1, -sin(a) * 0.4f, cos(a) * 0.4f, 0.14f * p * in, 0.05f, t, 3 + k, 0.95f); }
            soul(m, x, 0, 0, 1, 0, 0, 0.34f * p * in, 0.08f, t, 1, 1);
        } else {
            float e = clamp(h / (dur - arrive)); m.light(L, 0, 0, 1.2f * p * (1 - e), TEAL, 1 - e); ripple(m, L, 0, 0, 1, 0, 0, 1.6f * p, e, TEAL);
            for (int k = 0; k < 4; k++) { float a = k * TAU / 4 + 0.6f, d = p * 1.2f * ease(e); soul(m, L - 0.3f * d, cos(a) * d * 0.75f + 0.5f * d, sin(a) * d, -0.4f, cos(a) * 0.5f + 0.5f, sin(a), 0.21f * p, 0.0f, t, k, 1 - e * e); }
            sparks(m, L, 0, 0, 1.4f * p, e, 14, 5, WHITE, TEAL);
        }
    }

    /** Soul Vortex: fire burns along the edge, bands of soul are drawn inward and up, and souls circle in them. */
    @Override public void zone(MagicMesh m, float t, float dur, float r) {
        float in = smooth(t / 9), left = 1 - smooth((t - dur + 11) / 10), s = 0.55f + 0.13f * r; if (left <= 0) return;
        m.sign(SOFT, false, 0, 0.03f, 0, 0, 1, 0, r * 1.35f, 0, alpha(HOLLOW, 0.6f * in * left));
        for (int o = 0; o < 6; o++) for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i <= 20; i++) { float f = i / 20f, a = o * TAU / 6 + f * 4.4f + t * 0.075f, q = r * (1 - 0.93f * f), y = 0.12f + 2.6f * s * f * f * f; m.point(cos(a) * q, y, sin(a) * q, s * (pass == 0 ? 0.36f : 0.15f) * (0.35f + 0.65f * sin(PI * f)), alpha(pass == 0 ? (o % 2 == 0 ? TEAL : DEEP) : PALE, in * left * smooth(f * 6) * (1 - 0.9f * f) * (pass == 0 ? 0.75f : 0.8f))); }
            m.ribbon(pass == 0 ? LICK : RIBBON, false, 2, -t * 0.045f + o * 0.17f);
        }
        for (int i = 0, n = m.some(26, 12); i < n; i++) { float a = TAU * (i + 0.4f * rnd(i, 1)) / n; flame(m, cos(a) * r, 0.02f, sin(a) * r, s * (0.6f + 0.6f * rnd(i, 2) + 0.12f * sin(t * 0.4f + i * 2)) * in, 0.19f * s, t, i, left); }
        for (int i = 0, n = m.some(8, 4); i < n; i++) { float a = i * TAU / n + t * (0.045f + 0.02f * (i % 2)), q = r * (i % 2 == 0 ? 0.80f : 0.46f), y = s * (i % 2 == 0 ? 0.75f : 1.55f) + 0.2f * s * sin(t * 0.09f + i); soul(m, cos(a) * q, y, sin(a) * q, -sin(a), 0.12f, cos(a), s * (i % 2 == 0 ? 0.27f : 0.21f) * smooth((t - i) / 7), 0.12f, t, i, left); }
        for (int i = 0, n = m.some(16, 6); i < n; i++) { float f = frac(t * 0.018f + rnd(i, 8)), a = i * 2.4f + f * 3, q = r * (0.9f - 0.7f * f); m.sprite(SPARK, true, cos(a) * q, 0.2f + 2.6f * s * f, sin(a) * q, 0.12f * s * sin(PI * f), a, alpha(PALE, left)); }
    }

    /** Soul Release: a pillar of pale fire, and souls that spring out of the body, wheel round it and rise away. */
    @Override public void burst(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), left = 1 - smooth((e - 0.68f) / 0.32f), up = ease(e * 2.6f); int n = m.some(9, 5);
        m.light(0, 0, 0, 1.8f * p, TEAL, 1 - clamp(e * 3));
        for (int o = 0; o < 9; o++) { float a = o * TAU / 9 + t * 0.06f, q = p * (0.35f + 0.75f * ease(e * 2)); flame(m, cos(a) * q, -0.9f * p, sin(a) * q, p * (1.5f + 0.7f * rnd(o, 3)) * up, 0.30f * p, t, o, left); }
        flame(m, 0, -0.9f * p, 0, 3.4f * p * up, 0.55f * p, t, 20, left * 0.9f);
        for (int i = 0; i < n; i++) { float b = clamp((t - 0.6f * i) / (dur - 6)), k = ease(b), a = i * TAU / n + 2.2f * k, q = p * (0.35f + 1.75f * k) * (1 - 0.2f * b), y = p * (0.1f + 0.5f * (i % 3) * k + 1.35f * b * b); soul(m, cos(a) * q, y, sin(a) * q, cos(a) * (1 - b) - sin(a) * 0.9f, 0.35f + 0.5f * b, sin(a) * (1 - b) + cos(a) * 0.9f, p * (0.20f + 0.05f * (i % 2)) * smooth(b * 7), 0.05f, t, i, b >= 1 ? 0 : 1 - smooth((b - 0.65f) / 0.35f)); }
        ripple(m, 0, 0, 0, 0, 1, 0, 2.6f * p, e * 1.8f, TEAL); sparks(m, 0, 0.3f * p, 0, 2.0f * p, e * 1.3f, 20, 6, WHITE, TEAL);
    }
}
