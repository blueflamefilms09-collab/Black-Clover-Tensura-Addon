package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Key Magic, after Conrad Leto: old golden keys with a looped bow and a diamond in it, keyholes of cyan light in the empty air, and arched doors of light that open. */
final class KeyFlow implements FlowTrio {
    private static final int GOLD0 = 0xFF6A3C0A, GOLD1 = 0xFFE9AE42, GLINT = 0xFFFFF8D0, CYAN = 0xFF38F0E0, AQUA = 0xFFA8FFF6, WHITE = 0xFFFFFFFF, DEEP = 0xFF0C6C88;

    /** A golden key {@code l} long, its bow at x y z, its tip along d; {@code turn} turns it round its own shaft. {@code rich}: about 230 faces, else about 90. */
    private static void key(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float l, float turn, boolean rich, float left) {
        if (l < 0.05f || left < 0.04f) return; float q = Math.max(1e-4f, len(dx, dy, dz)); dx /= q; dy /= q; dz /= q; axes(dx, dy, dz);
        float c = cos(turn), s = sin(turn), bx = F[3] * c + F[6] * s, by = F[4] * c + F[7] * s, bz = F[5] * c + F[8] * s, nx = dy * bz - dz * by, ny = dz * bx - dx * bz, nz = dx * by - dy * bx, w = 0.030f * l;
        profile(GLINT); turn(0.09f * l, w, GOLD0, GOLD1); turn(0.18f * l, w, GOLD0, GOLD1); turn(0.205f * l, w * 1.9f, GOLD0, GOLD1); turn(0.25f * l, w * 1.9f, GOLD0, GOLD1); turn(0.265f * l, w, GOLD0, GOLD1); if (rich) { turn(0.44f * l, w, GOLD0, GOLD1); turn(0.45f * l, w * 1.5f, GOLD0, GOLD1); turn(0.48f * l, w * 1.5f, GOLD0, GOLD1); turn(0.49f * l, w, GOLD0, GOLD1); }
        turn(0.95f * l, w, GOLD0, GOLD1); turn(l, 0, GOLD0, GOLD1); lathe(m, x, y, z, dx, dy, dz, rich ? 9 : 5, 0, left);
        for (int i = 0; i < 3; i++) {                                                                                    // the bow: three round loops about a diamond
            float a = i == 0 ? -0.095f : 0.07f, b = i == 0 ? 0 : i == 1 ? 0.115f : -0.115f, r = l * (i == 0 ? 0.085f : 0.075f), hx = x + dx * a * l + bx * b * l, hy = y + dy * a * l + by * b * l, hz = z + dz * a * l + bz * b * l;
            if (rich) hoop(m, hx, hy, hz, nx, ny, nz, r, 0.017f * l, 0.022f * l, 0, 14, GOLD0, GOLD1, left);
            else { for (int k = 0; k <= 9; k++) { float g = k * TAU / 9, u = cos(g) * r, v = sin(g) * r; m.point(hx + dx * u + bx * v, hy + dy * u + by * v, hz + dz * u + bz * v, 0.022f * l, alpha(blend(GOLD0, GOLD1, 0.65f + 0.35f * sin(g + 0.8f)), left)); } m.ribbon(MOON, false, 0, 0.5f); }
        }
        float f = 0.060f * l, g = 0.024f * l; box(m, x + dx * 0.05f * l, y + dy * 0.05f * l, z + dz * 0.05f * l, (dx + bx) * f, (dy + by) * f, (dz + bz) * f, (dx - bx) * f, (dy - by) * f, (dz - bz) * f, nx * g, ny * g, nz * g, GOLD0, GOLD1, left);
        if (rich) { f *= 0.5f; box(m, x + dx * 0.05f * l, y + dy * 0.05f * l, z + dz * 0.05f * l, (dx + bx) * f, (dy + by) * f, (dz + bz) * f, (dx - bx) * f, (dy - by) * f, (dz - bz) * f, nx * g * 1.5f, ny * g * 1.5f, nz * g * 1.5f, GOLD1, GLINT, left); }
        for (int i = 0; i < (rich ? 4 : 2); i++) { float a = rich ? (i == 0 ? 0.70f : i == 1 ? 0.76f : i == 2 ? 0.86f : 0.92f) : i == 0 ? 0.73f : 0.89f, hi = l * (i % 2 == (rich ? 1 : 2) ? 0.055f : 0.085f), wi = l * (rich ? 0.022f : 0.042f); box(m, x + dx * a * l + bx * (hi + w * 0.6f), y + dy * a * l + by * (hi + w * 0.6f), z + dz * a * l + bz * (hi + w * 0.6f), dx * wi, dy * wi, dz * wi, bx * hi, by * hi, bz * hi, nx * w * 0.55f, ny * w * 0.55f, nz * w * 0.55f, GOLD0, GOLD1, left); }
        if (rich) { float a = 0.81f; box(m, x + dx * a * l + bx * 0.055f * l, y + dy * a * l + by * 0.055f * l, z + dz * a * l + bz * 0.055f * l, dx * 0.13f * l, dy * 0.13f * l, dz * 0.13f * l, bx * 0.018f * l, by * 0.018f * l, bz * 0.018f * l, nx * w * 0.55f, ny * w * 0.55f, nz * w * 0.55f, GOLD0, GOLD1, left); }
    }
    /** A keyhole of light in the air, seen along n: a bright edge, a white heart and its glow. {@code turn} turns it round n. */
    private static void hole(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float h, float turn, float on) {
        if (h < 0.03f || on < 0.04f) return; axes(nx, ny, nz); float ux = 0, uy = 1, uz = 0, k = F[1]; ux -= k * F[0]; uy -= k * F[1]; uz -= k * F[2]; k = len(ux, uy, uz); if (k < 0.05f) { ux = F[3]; uy = F[4]; uz = F[5]; k = 1; } ux /= k; uy /= k; uz /= k; float sx = F[1] * uz - F[2] * uy, sy = F[2] * ux - F[0] * uz, sz = F[0] * uy - F[1] * ux, c = cos(turn), s = sin(turn), ax = ux * c + sx * s, ay = uy * c + sy * s, az = uz * c + sz * s, bx = sx * c - ux * s, by = sy * c - uy * s, bz = sz * c - uz * s;
        m.halo(x, y, z, -0.05f * h, 1.0f * h, alpha(CYAN, 0.45f * on));
        for (int o = 0; o < 2; o++) { float r = o == 0 ? 1 : 0.72f; for (int i = 0; i <= 12; i++) { float a, b; if (i < 10) { float g = -2.62f + i * 5.24f / 9; a = 0.42f + 0.40f * cos(g); b = 0.40f * sin(g); } else { a = i == 12 ? 0.07f : -0.95f; b = i == 10 ? 0.34f : i == 11 ? -0.34f : -0.20f; } float ca = a > 0 ? 0.42f : -0.4f; a = ca + (a - ca) * r; b *= r; m.point(x + (ax * a + bx * b) * h, y + (ay * a + by * b) * h, z + (az * a + bz * b) * h, h * (o == 0 ? 0.16f : 0.09f), alpha(o == 0 ? CYAN : WHITE, on * (o == 0 ? 0.75f : 1))); } m.ribbon(SOFT, true, 0, 0.5f); }
        for (int i = 0; i < 4; i++) { float a = i == 0 ? 0.72f : i == 1 ? 0.42f : i == 2 ? 0.05f : -0.92f; m.point(x + ax * a * h, y + ay * a * h, z + az * a * h, h * (i == 0 ? 0.20f : i == 1 ? 0.34f : i == 2 ? 0.17f : 0.30f), alpha(AQUA, 0.85f * on)); } m.ribbon(SOFT, false, 0, 0.5f);
    }
    /** An arched door on the ground that looks along n: a golden frame, two leaves of cyan glass with their pattern; {@code open} 0..1 swings them and lets the light out. */
    private static void door(MagicMesh m, float x, float y, float z, float nx, float nz, float half, float high, float open, float t, boolean rich, float left) {
        if (high < 0.05f || left < 0.04f) return; float sx = -nz, sz = nx, spring = high - half; int n = m.some(rich ? 10 : 7, 5);
        if (open > 0.02f) { m.light(x, y + 0.55f * high, z, 0.9f * high * open, CYAN, 0.55f * left); for (int o = 0; o < 2; o++) { for (int i = 0; i < 4; i++) { float f = i / 3f; m.point(x + nx * f * high * 0.6f * open, y + 0.55f * high, z + nz * f * high * 0.6f * open, (o == 0 ? 0.8f : 0.4f) * half * open, alpha(o == 0 ? CYAN : WHITE, left * 0.7f * (1 - f))); } m.ribbon(SOFT, o == 1, 0, 0.5f); } }
        for (int e = -1; e < 2; e += 2) {                                                                                // a leaf: hinged on its side of the frame
            float g = 1.25f * open, hx = sx * e * half, hz = sz * e * half, ix = -sx * e * cos(g) + nx * sin(g), iz = -sz * e * cos(g) + nz * sin(g);
            for (int k = 0; k < 4; k++) { float w = half * 0.96f * k / 3f, b = half - w, top = spring + (float) Math.sqrt(Math.max(0, half * half - b * b)) * 0.97f; for (int v = 0; v < 2; v++) m.node(x + hx + ix * w, y + (v == 0 ? 0.02f : top), z + hz + iz * w, 0.5f, 0.5f, alpha(v == 0 ? DEEP : blend(CYAN, AQUA, 0.4f), left * (v == 0 ? 0.62f : 0.50f))); }
            m.net(SOFT, false, 2);
            for (int k = 0; k < (rich ? 3 : 1); k++) { float cy = high * (k == 0 ? 0.42f : k == 1 ? 0.18f : 0.66f), r = half * (k == 0 ? 0.36f : 0.24f), cw = half * 0.48f; for (int i = 0; i <= 8; i++) { float a = i * TAU / 8, u = cw + cos(a) * r * (0.75f + 0.25f * cos(4 * a)), v = cy + sin(a) * r * (k == 0 ? 1.4f : 1) * (0.75f + 0.25f * cos(4 * a)); m.point(x + hx + ix * u + nx * 0.02f, y + v, z + hz + iz * u + nz * 0.02f, 0.045f * half, alpha(AQUA, 0.95f * left)); } m.ribbon(SOFT, true, 0, 0.5f); }
            m.point(x + hx + ix * half * 0.96f, y + 0.03f, z + hz + iz * half * 0.96f, 0.04f * half, alpha(AQUA, left)); m.point(x + hx + ix * half * 0.96f, y + high * 0.97f, z + hz + iz * half * 0.96f, 0.04f * half, alpha(AQUA, left)); m.ribbon(SOFT, true, 0, 0.5f);
        }
        for (int f = 0; f < 4; f++) {                                                                                    // the frame, bent from a golden bar
            for (int i = 0; i <= n + 2; i++) { float u, v, ou, ov; if (i == 0 || i == n + 2) { u = i == 0 ? -1 : 1; v = 0; ou = u; ov = 0; u *= half; } else { float a = PI * (1 - (i - 1f) / n); ou = cos(a); ov = sin(a); u = ou * half; v = spring + ov * half; } float bar = 0.10f * half, sg = f == 0 ? 1 : f == 1 ? -1 : 0, up = f == 2 ? 1 : f == 3 ? -1 : 0; int c = alpha(shade(GOLD0, GOLD1, sx * ou * sg + nx * up, ov * sg, sz * ou * sg + nz * up), left); for (int e = -1; e < 2; e += 2) { float o = (f < 2 ? sg : e) * bar, d = (f < 2 ? e : up) * bar; m.node(x + sx * (u + ou * o) + nx * d, y + v + ov * o, z + sz * (u + ou * o) + nz * d, 0.4f, 0.4f, c); } }
            m.net(MOON, false, 2);
        }
        if (rich) { box(m, x, y + high + 0.04f * half, z, sx * 0.16f * half, 0.16f * half, sz * 0.16f * half, -sx * 0.16f * half, 0.16f * half, -sz * 0.16f * half, nx * 0.13f * half, 0, nz * 0.13f * half, GOLD0, GLINT, left); }
    }

    /** Key Strike: a golden key flies at the target with two small ones round it; a keyhole of light opens in front of him, the key goes in, turns with a snap, and what was locked in there bursts out. */
    @Override public void cast(MagicMesh m, float t, float dur, float L, float p, int kind) {
        float arrive = 0.42f * dur, go = clamp(t / arrive), h = clamp((t - arrive) / (dur - arrive)), l = 2.1f * p * ease(t / (0.4f * arrive)), at = L - 0.75f * p, tip = at * go * (0.55f + 0.45f * go) + 0.36f * l * smooth(h * 7), turn = 0.6f + PI * 0.5f * smooth((h - 0.14f) / 0.12f), out = smooth((h - 0.34f) / 0.12f), left = 1 - smooth((h - 0.55f) / 0.2f);
        for (int i = 0; i < 2; i++) { for (int k = 0; k < 6; k++) { float f = k / 5f; m.point(Math.max(0, tip - l * 0.9f - 2.2f * p * f * (1 - h)), 0, 0, p * (i == 0 ? 0.16f : 0.06f) * (1 - f), alpha(i == 0 ? 0xFFFFC860 : GLINT, 0.6f * (1 - f) * (1 - smooth(h * 4)) * smooth(go * 4))); } m.ribbon(SOFT, i == 1, 0, 0.5f); }
        if (left > 0.04f) { float back = 0.9f * p * out; key(m, tip - l - back, 0.3f * back, 0, 1, 0, 0, l, turn, true, left); for (int i = 0; i < 2; i++) { float a = t * 0.45f + i * PI, q = 0.52f * p; if (h <= 0.3f) key(m, tip - 0.95f * l, cos(a) * q, sin(a) * q, 1, -0.10f * cos(a), -0.10f * sin(a), 0.75f * p * ease(go * 3), a, false, 1 - smooth(h * 4)); } }
        float on = smooth((go - 0.45f) / 0.35f) * (1 - smooth((h - 0.75f) / 0.25f)); hole(m, at, 0, 0, -1, 0, 0, p * (0.62f + 0.75f * out) * (0.5f + 0.5f * on), 0, on);
        if (h > 0.12f) { sparks(m, at, 0, 0, 0.8f * p, (h - 0.12f) / 0.3f, 14, 5, GLINT, 0xFFFFC860); float k = (h - 0.34f) / 0.66f; if (k > 0) { m.light(L, 0, 0, 1.4f * p, CYAN, clamp(1 - k * 1.6f)); for (int i = 0, n = m.some(14, 6); i < n; i++) { float d = p * 2.3f * ease(k * 1.4f) * (0.6f + 0.6f * rnd(i, 2)), dx = way(i, n, 0) * 0.8f + 0.35f, dy = way(i, n, 1), dz = way(i, n, 2); m.streak(SPARK, true, L + dx * d, dy * d, dz * d, dx * p * 1.1f * (1 - k), dy * p * 1.1f * (1 - k), dz * p * 1.1f * (1 - k), 0.11f * p, alpha(CYAN, 0), alpha(AQUA, 1 - k)); } ripple(m, L, 0, 0, 1, 0, 0, 1.9f * p, k * 1.6f, CYAN); sparks(m, L, 0, 0, 1.5f * p, k * 1.3f, 20, 9, WHITE, CYAN); } }
    }

    /** The locked place: arched doors of light rise along the rim, golden keys float between them and each goes to its keyhole and turns; a great key hangs over the middle. */
    @Override public void zone(MagicMesh m, float t, float dur, float r) {
        float s = 0.42f + 0.15f * r, left = 1 - smooth((t - dur + 7) / 7); int n = r > 3.6f ? 6 : r > 2.2f ? 5 : 4; boolean rich = m.some(4, 1) > 2;
        for (int i = 0; i < n; i++) {
            float a = i * TAU / n + PI / 2, up = ease((t - 1.2f * i) / 7), f = frac((t - 14) / 44f + i / (float) n), open = t < 14 ? 0 : smooth((f - 0.42f) / 0.10f) * (1 - smooth((f - 0.80f) / 0.12f)), c = cos(a), d = sin(a), q = r * 0.98f; if (up <= 0) continue;
            door(m, c * q, 0, d * q, -c, -d, s * 0.78f, s * 2.5f * up, open, t, rich, left);
            float b = a + PI / n, kc = cos(b), kd = sin(b), kq = r * 0.96f, y = s * (1.45f + 0.10f * sin(t * 0.09f + i)), in = smooth((f - 0.18f) / 0.12f) * (1 - smooth((f - 0.86f) / 0.10f)), tw = PI * 0.5f * smooth((f - 0.32f) / 0.08f), g = ease((t - 5 - i) / 7), kl = 1.35f * s * g; if (g <= 0) continue;
            hole(m, kc * kq, y, kd * kq, -kc, 0, -kd, 0.42f * s * g, 0, left * (0.55f + 0.45f * in)); float away = 0.45f * s * (1 - in) - 0.30f * kl * in; key(m, kc * (kq + away + kl), y, kd * (kq + away + kl), -kc, 0, -kd, kl, 0.4f + tw, false, left);
        }
        float g = ease((t - 4) / 9), l = 2.0f * s * g, y = s * 5.0f + 0.12f * s * sin(t * 0.08f); key(m, 0, y, 0, 0, -1, 0, l, t * 0.06f, rich, left); m.halo(0, y - 0.5f * l, 0, -0.2f, 1.3f * s * g, alpha(0xFFFFC860, 0.22f * left));
        for (int i = 0, k = m.some(18, 6); i < k; i++) { float f = frac(t * 0.012f * (0.7f + 0.6f * rnd(i, 1)) + rnd(i, 2)), a = i * 2.4f, q = r * (0.3f + 0.7f * rnd(i, 3)); m.light(cos(a) * q, 2.4f * s * f, sin(a) * q, 0.09f * s * sin(PI * f), i % 3 == 0 ? 0xFFFFD070 : CYAN, left * smooth(t / 8)); }
    }

    /** Unlock: golden keys stand round the body, each before its keyhole; they go in and turn all at once, the locks spring and light shoots out of every one; the keys are thrown off and fall. */
    @Override public void burst(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), come = ease(e / 0.13f), in = smooth((e - 0.15f) / 0.08f), tw = PI * 0.5f * smooth((e - 0.24f) / 0.06f), h = clamp((e - 0.32f) / 0.68f), foot = -0.95f * p; int n = m.some(8, 5);
        for (int i = 0; i < n; i++) {
            float a = i * TAU / n + 0.4f * (1 - come), lift = i % 2 == 0 ? 0.40f : -0.15f, c = cos(a), d = sin(a), l = 1.35f * p * come, q = p * 0.95f;
            hole(m, c * q, lift * p, d * q, c, 0, d, p * 0.36f * come * (1 + 0.7f * smooth(h * 6)), 0, 1 - smooth((h - 0.18f) / 0.3f));
            if (h <= 0) { float away = p * (0.35f * (1 - in) + 0.9f * (1 - come)) - 0.3f * l * in; key(m, c * (q + away + l), lift * p, d * (q + away + l), -c, 0, -d, l, 0.4f + tw, i % 2 == 0, 1); }
            else { float v = p * (1.9f + 1.7f * ease(h) * (0.7f + 0.5f * rnd(i, 1))), y = Math.max(foot + 0.1f * p, lift * p + p * (2.4f * h - 5.5f * h * h)), g = h * 7 + i; key(m, c * v, y, d * v, cos(g) * c, y > foot + 0.11f * p ? sin(g) : 0.05f, cos(g) * d + 0.2f, l * (1 - smooth((h - 0.7f) / 0.3f)), g, i % 2 == 0, 1); }
        }
        if (h <= 0) return; m.light(0, 0, 0, 2.0f * p, CYAN, clamp(1 - h * 2.6f)); m.light(0, 0, 0, 1.0f * p, WHITE, clamp(1 - h * 4));
        for (int i = 0, k = m.some(22, 9); i < k; i++) { float d = p * (0.5f + 2.6f * ease(h * 1.5f) * (0.6f + 0.5f * rnd(i, 4))), g = clamp(1 - h * 1.6f), l = 1.4f * p * g; m.streak(SPARK, true, way(i, k, 0) * d, way(i, k, 1) * d, way(i, k, 2) * d, way(i, k, 0) * l, way(i, k, 1) * l, way(i, k, 2) * l, 0.12f * p, alpha(CYAN, 0), alpha(i % 3 == 0 ? GLINT : AQUA, g)); }
        sparks(m, 0, 0, 0, 2.2f * p, h * 1.2f, 26, 7, GLINT, 0xFFFFC860); ripple(m, 0, foot + 0.1f * p, 0, 0, 1, 0, 3.0f * p, h * 1.7f, CYAN);
    }

    /** Golden keys that hang round the body and turn, a keyhole of light behind every second one. */
    @Override public void armour(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 7) / 7), s = 0.24f + 0.08f * r;
        for (int i = 0, n = m.some(6, 3); i < n; i++) {
            float a = i * TAU / n + t * 0.035f, g = ease((t - i) / 7) * left, c = cos(a), d = sin(a), l = 2.4f * s * g, y = 1.0f + 0.12f * sin(t * 0.09f + i * 2);
            key(m, c * r, y + 0.5f * l, d * r, 0, -1, 0, l, t * 0.06f + i, false, 1); if (i % 2 == 0) hole(m, c * r * 1.12f, y, d * r * 1.12f, -c, 0, -d, 0.8f * s * g, 0, 0.8f * g);
        }
    }

    /** How high the door of this size is. */
    static float high(float size) { return 1.7f * size; }
    /** One door alone in the air, its middle at 0,0,0, that looks along +x: Doom's Gate, the doors of Janus Abigail. It opens and lets the light out. */
    @Override public void other(MagicMesh m, float t, float dur, float len, float size, int kind) {
        float g = ease(t / (0.16f * dur)), left = 1 - smooth((t - dur + 6) / 6), high = high(size) * g, open = smooth((t / dur - 0.30f) / 0.35f); boolean rich = m.some(4, 1) > 2;
        door(m, 0, -0.5f * high(size), 0, 1, 0, 0.32f * high(size) * (0.4f + 0.6f * g), high, open, t, rich, left);
        if (size > 2) for (int e = -1; e < 2; e += 2) { float l = 0.45f * high; key(m, 0.05f * high, 0.5f * l + 0.05f * size * sin(t * 0.08f), e * 0.50f * high, 0, -1, 0, l, t * 0.06f, rich, left); }      // the great gate has its keys beside it
    }
}
