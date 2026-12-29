package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowWet.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Cherry Blossom Magic: petals with an edge. So many that they roll like clouds: thick streams of them that curl like arms, lift, hide, cut and fall as snow. Every one on the outside is a real cupped petal with its notch. */
final class CherryFlow implements FlowTrio {
    private static final int DEEP = 0xFFE0508C, PINK = 0xFFFFB6D2, PALE = 0xFFFFF2F6, GOLD = 0xFFFFD868, ROSE = 0xFFF08CB4;

    /** One petal from its foot along d, its face to n: narrow foot, wide shoulders, a notch at the tip. 4 faces. */
    private static void petal(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float nx, float ny, float nz, float s, float tint) {
        float ux = ny * dz - nz * dy, uy = nz * dx - nx * dz, uz = nx * dy - ny * dx, l = Math.max(1e-4f, len(ux, uy, uz)); ux /= l; uy /= l; uz /= l; int light = blend(PINK, PALE, tint);
        for (int v = 0; v <= 2; v++) for (int u = -1; u <= 1; u++) { float al = s * (v == 0 ? 0 : v == 1 ? 0.58f : u == 0 ? 0.86f : 1.04f), w = u * s * (v == 0 ? 0.07f : v == 1 ? 0.44f : 0.26f), up = s * ((u == 0 ? 0 : 0.13f) + (v == 2 ? 0.10f : 0)); m.node(x + dx * al + ux * w + nx * up, y + dy * al + uy * w + ny * up, z + dz * al + uz * w + nz * up, 0.4f, 0.4f, v == 0 ? DEEP : shade(blend(DEEP, light, v == 1 ? 0.45f : 0.7f), light, nx + ux * u * 0.5f, ny + uy * u * 0.5f, nz + uz * u * 0.5f)); }
        m.net(MOON, false, 3);
    }
    /** One that tumbles through the air. */
    private static void loose(MagicMesh m, float x, float y, float z, float s, float spin, int i) { if (s < 0.02f) return; float a = spin + i * 1.9f, b = spin * 0.63f + i, c = cos(a), d = sin(a), e = cos(b), f = sin(b); bit(m, x, y, z, c * e, f, d * e, -c * f, e, -d * f, s, rnd(i, 11)); }
    /** A whole blossom that looks along n: five petals, gold in the middle; {@code open} 0 a bud .. 1 flat. */
    private static void blossom(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float r, float open, float spin, float left) {
        if (r * left < 0.03f) return; r *= left; axes(nx, ny, nz); float ax = F[0], ay = F[1], az = F[2], bx = F[3], by = F[4], bz = F[5], cx = F[6], cy = F[7], cz = F[8], g = 0.25f + 1.15f * open, co = cos(g), si = sin(g);
        for (int i = 0; i < 5; i++) { float a = spin + i * TAU / 5, c = cos(a), d = sin(a), ox = bx * c + cx * d, oy = by * c + cy * d, oz = bz * c + cz * d; petal(m, x, y, z, ox * si + ax * co, oy * si + ay * co, oz * si + az * co, ax * si - ox * co, ay * si - oy * co, az * si - oz * co, r, 0.35f + 0.12f * (i % 2)); }
        if (r > 0.24f) for (int i = 0, n = m.some(6, 3); i < n; i++) { float a = spin + 0.6f + i * TAU / n, c = cos(a) * 0.35f, d = sin(a) * 0.35f; point3(m, x, y, z, (ax + bx * c + cx * d) * r * 0.42f, (ay + by * c + cy * d) * r * 0.42f, (az + bz * c + cz * d) * r * 0.42f, r * 0.035f, r * 0.02f, 0.85f, 1, 3, 0, DEEP, GOLD, 1); }
    }
    /** A stream of petals through the first n points of X, Y, Z with the half widths W: a thick soft cloud that billows, and petals that lie, stand and tumble all over it. {@code run} moves them along it. */
    private static void stream(MagicMesh m, int n, int puffs, int petals, float size, float run, int salt, float left) {
        if (left < 0.05f) return; puffs = m.some(puffs, 5); petals = m.some(petals, 10);
        for (int i = 0; i < puffs; i++) { float f = frac((i + 0.5f) / puffs + run * 0.5f / puffs * 6), g = f * (n - 1), k = smooth(f * 7) * smooth((1 - f) * 7) * left; int o = Math.min(n - 2, (int) g); g -= o; float w = mix(W[o], W[o + 1], g) * (0.85f + 0.35f * rnd(i, salt)) * k, x = mix(X[o], X[o + 1], g) + (rnd(i, salt + 1) - 0.5f) * w * 0.5f, y = mix(Y[o], Y[o + 1], g) + (rnd(i, salt + 2) - 0.5f) * w * 0.5f, z = mix(Z[o], Z[o + 1], g) + (rnd(i, salt + 3) - 0.5f) * w * 0.5f; if (w > 0.03f) puff(m, x, y, z, w); }
        for (int i = 0; i < petals; i++) {
            float f = frac(rnd(i, salt + 5) + run), g = f * (n - 1), k = smooth(f * 7) * smooth((1 - f) * 6) * left; int o = Math.min(n - 2, (int) g); g -= o; float dx = X[o + 1] - X[o], dy = Y[o + 1] - Y[o], dz = Z[o + 1] - Z[o], w = mix(W[o], W[o + 1], g), a = i * 2.39996f + f * 7, c = cos(a), d = sin(a), v = 1.08f * (float) Math.sqrt(rnd(i, salt + 6)) + (i % 8 == 0 ? 0.5f : 0); axes(dx, dy, dz);
            float ox = F[3] * c + F[6] * d, oy = F[4] * c + F[7] * d, oz = F[5] * c + F[8] * d, b = 0.35f + 0.5f * rnd(i, salt + 8); bit(m, mix(X[o], X[o + 1], g) + ox * w * v, mix(Y[o], Y[o + 1], g) + oy * w * v, mix(Z[o], Z[o + 1], g) + oz * w * v, F[0] * (1 - b) + ox * b * 0.6f, F[1] * (1 - b) + oy * b * 0.6f, F[2] * (1 - b) + oz * b * 0.6f, ox, oy, oz, size * (0.75f + 0.5f * rnd(i, salt + 9)) * k, rnd(i, salt + 10));
        }
    }
    /** One billow of the cloud the petals make far inside: soft, bright above and rosy below. */
    private static void puff(MagicMesh m, float x, float y, float z, float r) { float a = x * 1.7f + z * 2.3f; m.sprite(CLOUD, false, x, y - 0.22f * r, z, 1.35f * r, a, alpha(ROSE, 0.50f)); m.sprite(CLOUD, false, x, y + 0.12f * r, z, 1.15f * r, 1.3f - a, alpha(blend(PINK, PALE, 0.45f), 0.50f)); }
    /** A plain petal of the crowd: its two halves folded to each other, with the notch between their tips. 2 faces. */
    private static void bit(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float nx, float ny, float nz, float s, float tint) {
        if (s < 0.015f) return; float ux = ny * dz - nz * dy, uy = nz * dx - nx * dz, uz = nx * dy - ny * dx, l = Math.max(1e-4f, len(ux, uy, uz)); ux /= l; uy /= l; uz /= l; int light = blend(PINK, PALE, tint);
        for (int u = -1; u <= 1; u += 2) { int c = shade(blend(ROSE, light, 0.45f), light, nx + ux * u * 0.6f, ny + uy * u * 0.6f, nz + uz * u * 0.6f); for (int v = 0; v < 4; v++) { float al = s * (v == 0 ? 0 : v == 1 ? 0.60f : v == 2 ? 0.84f : 1.05f), w = u * s * (v == 1 ? 0.46f : v == 3 ? 0.27f : 0), up = s * (v % 2 == 0 ? 0 : 0.15f); m.node(x + dx * al + ux * w + nx * up, y + dy * al + uy * w + ny * up, z + dz * al + uz * w + nz * up, 0.4f, 0.4f, v == 0 ? DEEP : c); } m.net(MOON, false, 2); }
    }
    /** Loose petals that drift down round the middle. */
    private static void snow(MagicMesh m, float r, float foot, float high, float s, int n, float t, float left) { n = m.some(n, n / 4); for (int i = 0; i < n; i++) { float f = frac(rnd(i, 21) + t * 0.012f * (0.7f + 0.6f * rnd(i, 22))), a = i * 2.39996f + 0.5f * sin(t * 0.05f + i), q = r * (float) Math.sqrt(rnd(i, 23)); loose(m, cos(a) * q, foot + high * (1 - f), sin(a) * q, s * left * smooth(f * 8) * (1 - smooth((f - 0.9f) / 0.1f)), t * 0.16f, i); } }

    /** Petals at command: three thick streams roll out of the hand like arms, close round the target from all sides, and grind; then they lose their hold and snow down. */
    @Override public void cast(MagicMesh m, float t, float dur, float L, float p, int kind) {
        float go = clamp(t / (0.42f * dur)), h = clamp((t / dur - 0.42f) / 0.58f), head = go * (0.55f + 0.45f * go), left = 1 - smooth((h - 0.38f) / 0.30f), wrap = ease(h * 3.2f); int n = 18;
        for (int k = 0; k < 3; k++) {
            float b = k * TAU / 3 + 0.5f, from = 0.75f * smooth(h * 1.6f);                                                  // the last quarter of a stream is the part that winds round the target
            for (int i = 0; i < n; i++) { float f = mix(from, h > 0 ? 1 : head * 0.76f, i / (n - 1f)), g = clamp(f / 0.76f), c = clamp((f - 0.76f) / 0.24f) * wrap, a = b + g * 2.6f + c * 5.2f - 0.02f * t, q = p * (0.75f * sin(PI * Math.min(1, g * 0.93f)) * 0.95f + 0.05f) * (1 - smooth((g - 0.8f) * 5)) + p * 0.86f * smooth((g - 0.80f) * 5) * (h > 0 ? 1 : 0.5f), u = L * g; X[i] = u + (c > 0 ? cos(a) * q * smooth(c * 4) : 0) - 0.4f * p * smooth((g - 0.8f) * 5) * (1 - smooth(c * 4)); Y[i] = c > 0 ? mix(cos(a) * q, p * (0.95f - 1.9f * c), smooth(c * 3)) : cos(a) * q; Z[i] = sin(a) * q; W[i] = p * (0.13f + 0.17f * smooth(g * 3)) * (1 - 0.35f * c); }
            stream(m, n, 20, 270, 0.20f * p, t * 0.030f, k * 13, left * smooth(go * 5));
        }
        if (h > 0) { float fall = clamp((h - 0.30f) / 0.70f); for (int i = 0, c = m.some(120, 26); i < c; i++) { float a = i * 2.4f + 0.12f * t, u = 1 - 2 * (i + 0.5f) / c, w = (float) Math.sqrt(1 - u * u), q = p * (1.15f + 1.1f * ease(fall) * rnd(i, 4)), y = Math.max(-0.93f * p, u * 1.1f * p - 1.9f * p * fall * fall * (0.5f + rnd(i, 5))); loose(m, L + cos(a) * w * q, y, sin(a) * w * q, 0.21f * p * smooth(h * 6) * (1 - smooth((h - 0.82f) / 0.18f)), t * 0.3f, i); } }
    }

    /** Magic Cherry Blossom Blizzard: the ground becomes a sea of petals that rolls round, four arms of petals rise out of it, curl inward and sink again, and it snows. */
    @Override public void zone(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 9) / 9), in = ease(t / 9) * left, s = 0.36f + 0.115f * r; if (in < 0.04f) return; int n = 16;
        for (int k = 0, c = m.some(26, 12); k < c; k++) { float a = k * TAU / c + 0.030f * t * (1 + 0.3f * (k % 2)), q = r * in * (k % 2 == 0 ? 0.93f : 0.66f), w = s * (0.40f + 0.16f * rnd(k, 1) + 0.07f * sin(t * 0.13f + k * 1.7f)) * in; puff(m, cos(a) * q, w * 0.30f, sin(a) * q, w); }
        for (int i = 0, c = m.some(330, 60); i < c; i++) { float a = i * 2.39996f + 0.038f * t, q = r * in * (0.52f + 0.52f * rnd(i, 2)), hop = Math.abs(sin(t * 0.09f + i * 1.3f)); bit(m, cos(a) * q, s * (0.12f + 0.62f * hop * rnd(i, 3)), sin(a) * q, -sin(a), 0.5f * cos(t * 0.09f + i), cos(a), 0.4f * cos(a), 1, 0.4f * sin(a), 0.30f * s * in * (0.8f + 0.4f * rnd(i, 4)), rnd(i, 5)); }
        for (int k = 0; k < 4; k++) {
            float beat = t / 46 + k * 0.25f, ph = frac(beat), g = smooth(ph * 3.2f) * (1 - smooth((ph - 0.68f) / 0.30f)), b = k * TAU / 4 + (float) Math.floor(beat) * 0.9f + 0.030f * t; if (g < 0.06f || m.some(100, 0) < 35 && k % 2 == 1) continue;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f) * g, a = b + 0.9f * f, q = r * in * (0.92f + 0.12f * sin(PI * f) - 0.62f * f * f), curl = clamp((f - 0.6f) / 0.4f); X[i] = cos(a) * q; Z[i] = sin(a) * q; Y[i] = s * (4.3f * sin(f * 2.0f) - 1.5f * curl * curl); W[i] = s * (0.50f - 0.32f * f) * in; }
            stream(m, n, 14, 150, 0.31f * s, t * 0.024f, 40 + k * 13, in * smooth(g * 3));
        }
        snow(m, r * 0.95f, 0.1f, 1.6f + 0.6f * r, 0.27f * s, 70, t, in);
    }

    /** The clone comes apart: a dense ball of petals, whole blossoms in it, turns and lets go; five arms of petals unroll from it over the ground, and what is left floats down. */
    @Override public void burst(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), ball = ease(e * 7) * (1 - smooth((e - 0.24f) / 0.24f)), out = ease((e - 0.10f) / 0.42f), left = 1 - smooth((e - 0.50f) / 0.25f), foot = -0.95f * p; int n = 14;
        if (ball > 0.05f) { for (int i = 0, c = m.some(12, 7); i < c; i++) { float a = 0.16f * t, x = way(i, c, 0), z = way(i, c, 2); puff(m, (x * cos(a) - z * sin(a)) * 0.45f * p * ball, way(i, c, 1) * 0.55f * p * ball, (x * sin(a) + z * cos(a)) * 0.45f * p * ball, 0.48f * p * ball); } for (int i = 0, c = m.some(170, 44); i < c; i++) { float a = 0.16f * t, x0 = way(i, c, 0), z0 = way(i, c, 2), x = x0 * cos(a) - z0 * sin(a), z = x0 * sin(a) + z0 * cos(a), y = way(i, c, 1), q = p * ball * (0.72f + 0.16f * rnd(i, 31)); bit(m, x * q, y * q * 1.1f, z * q, -z + 0.45f * x, 0.5f, x + 0.45f * z, x, y, z, 0.30f * p * ball, rnd(i, 32)); } for (int i = 0, c = m.some(9, 4); i < c; i++) { float a = 0.16f * t, x0 = way(i, c, 0), z0 = way(i, c, 2), x = x0 * cos(a) - z0 * sin(a), z = x0 * sin(a) + z0 * cos(a), y = way(i, c, 1); blossom(m, x * 0.88f * p * ball, y * 0.95f * p * ball, z * 0.88f * p * ball, x, y, z, 0.34f * p, 0.8f, i, ball); } }
        if (e > 0.10f) for (int k = 0; k < 5; k++) { float b = k * TAU / 5 + 0.3f, from = 0.65f * smooth((e - 0.30f) / 0.4f); for (int i = 0; i < n; i++) { float f = mix(from, 1, i / (n - 1f)) * out, a = b + 1.9f * f * f, q = p * 2.35f * f, curl = clamp((f - 0.7f) / 0.3f); X[i] = cos(a) * q; Z[i] = sin(a) * q; Y[i] = Math.max(foot + 0.12f * p, p * (0.25f + 0.75f * sin(PI * f * 1.15f) - 1.0f * f + 0.55f * curl * curl)); W[i] = p * (0.30f - 0.16f * f); } stream(m, n, 11, 130, 0.22f * p, t * 0.026f, 7 + k * 13, left); }
        float fall = clamp((e - 0.18f) / 0.82f); if (fall > 0) for (int i = 0, c = m.some(84, 28); i < c; i++) { float a = i * 2.4f + 0.7f * ease(fall), v = 0.5f + 0.7f * rnd(i, 3), q = p * (0.4f + 2.1f * v * ease(fall * 1.4f)), y = p * ((rnd(i, 4) - 0.2f) * 1.6f * ease(fall * 2) - 1.7f * fall * fall); loose(m, cos(a) * q, Math.max(foot + 0.03f * p, y), sin(a) * q, 0.23f * p * smooth(fall * 8) * (1 - smooth((e - 0.86f) / 0.14f)), t * 0.24f, i); }
    }
}
