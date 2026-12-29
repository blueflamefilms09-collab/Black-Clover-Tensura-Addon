package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSoft.puff;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Earth Magic, after Sol: Mother Earth, a giant woman of clods with glowing yellow eyes. Witch Hunter Claws, the ground that rises in pillars, Rampaging Mother Earth. */
final class EarthFlow implements FlowTrio {
    private static final int DARK = 0xFF3F2C1B, CLAY = 0xFFCBA474, DEEP0 = 0xFF2E2014, DEEP1 = 0xFF94714A, GRASS0 = 0xFF35591F, GRASS1 = 0xFF8CC24E, STONE0 = 0xFF5A5148, STONE1 = 0xFFDDD0BC, DUST0 = 0xFF8E7453, DUST1 = 0xFFD8C2A0, GLOW = 0xFFFFE14A;

    /** A clod: a lump with flat faces, half sizes a along d, b and c across it. */
    private static void clod(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float a, float b, int seed, int sides, int dark, int light, float left) {
        if (a < 0.02f || left < 0.04f) return; axes(dx, dy, dz); int n = m.some(sides, 5), rows = n > 6 ? 5 : 4;
        for (int k = 0; k < rows; k++) for (int i = 0; i < n; i++) {                                                    // every face has one colour, so the edges stay hard
            float g = (k + 0.5f) / rows * PI, h = (i + 0.5f) * TAU / n, u = -cos(g), s = sin(g), nx = F[0] * u + (F[3] * cos(h) + F[6] * sin(h)) * s, ny = F[1] * u + (F[4] * cos(h) + F[7] * sin(h)) * s, nz = F[2] * u + (F[5] * cos(h) + F[8] * sin(h)) * s;
            if (nx * (m.eye(0) - x) + ny * (m.eye(1) - y) + nz * (m.eye(2) - z) < -0.35f * Math.max(a, b)) continue;
            int col = alpha(blend(shade(dark, light, nx, ny, nz), dark, 0.22f * rnd(i + k * 7, seed)), left);
            for (int e = 0; e < 4; e++) { int kk = k + e / 2, ii = (i + e % 2) % n; float gg = kk / (float) rows * PI, hh = ii * TAU / n + 0.35f * (kk % 2), r = kk == 0 || kk == rows ? 1 : 0.86f + 0.26f * rnd(ii + kk * 11, seed + 1), v = -cos(gg) * a * r, q = sin(gg) * b * r, c = cos(hh) * q, d = sin(hh) * q; m.node(x + F[0] * v + F[3] * c + F[6] * d, y + F[1] * v + F[4] * c + F[7] * d, z + F[2] * v + F[5] * c + F[8] * d, 0.4f, 0.4f, col); }
            m.net(MOON, false, 2);
        }
    }
    /** Clods that fly up and fall, and the dust under them. */
    private static void clods(MagicMesh m, float x, float y, float z, float reach, float size, float e, int many, int salt, float ground) { if (e <= 0 || e >= 1) return; for (int i = 0, n = m.some(many, many / 3); i < n; i++) { float a = i * 2.4f, d = reach * (0.3f + 0.9f * rnd(i, salt)) * ease(e * 1.2f), py = Math.max(ground + 0.05f, y + reach * (2.0f * e - 2.5f * e * e) * (0.35f + 0.8f * rnd(i, salt + 1))); rock(m, x + cos(a) * d, py, z + sin(a) * d, size * (0.5f + 0.9f * rnd(i, salt + 2)) * (1 - smooth((e - 0.75f) / 0.25f)), a + e * 7, DARK, CLAY); } }

    /** A finger or thumb of three clods from x y z: along d, bent towards b by {@code bend}, with a claw of stone at its end. */
    private static void finger(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float bx, float by, float bz, float l, float thick, float bend, int seed, float left) {
        for (int k = 0; k < 3; k++) { float a = bend * (k + 0.6f), c = cos(a), s = sin(a), ux = dx * c + bx * s, uy = dy * c + by * s, uz = dz * c + bz * s, q = l * (k == 0 ? 0.40f : k == 1 ? 0.32f : 0.42f); if (k < 2) clod(m, x + ux * q * 0.5f, y + uy * q * 0.5f, z + uz * q * 0.5f, ux, uy, uz, q * 0.68f, thick * (1 - 0.18f * k), seed + k, 6, DARK, CLAY, left); else point3(m, x - ux * 0.1f * q, y - uy * 0.1f * q, z - uz * 0.1f * q, ux * q, uy * q, uz * q, thick * 0.72f, thick * 0.6f, 0.25f, 0.8f, 5, 0, STONE0, STONE1, left); x += ux * q; y += uy * q; z += uz * q; }
    }
    /** Witch Hunter Claws: a hand of earth as big as a cart, with claws of stone, shoots forward on an arm of clods, closes round the target and falls to pieces. */
    @Override public void cast(MagicMesh m, float t, float dur, float L, float p, int kind) {
        float arrive = 0.42f * dur, go = clamp(t / arrive), h = clamp((t - arrive) / (dur - arrive)), s = p * ease(t / (0.4f * arrive)), shut = smooth(h * 5.5f), palm = (L - 0.85f * p) * go * (0.6f + 0.4f * go), broke = clamp((h - 0.42f) / 0.58f);
        if (broke <= 0) {
            clod(m, palm, 0.05f * s, 0, 1, 0, 0, 0.42f * s, 0.52f * s, 3, 8, DARK, CLAY, 1); clod(m, palm - 0.28f * s, 0.18f * s, 0, 1, 0, 0, 0.36f * s, 0.44f * s, 9, 7, DEEP0, DEEP1, 1);
            float bend = -0.25f + 0.75f * shut; for (int i = 0; i < 4; i++) { float a = (i - 1.5f) * 0.30f * (1 - 0.35f * shut), u = (i - 1.5f) * 0.27f * s; finger(m, palm + 0.26f * s, 0.20f * s, u, cos(a), 0.42f - 0.12f * shut, sin(a), 0.1f, -1, -0.35f * a, 1.12f * s * (i == 0 || i == 3 ? 0.88f : 1), 0.17f * s, bend, i * 5, 1); }
            finger(m, palm + 0.10f * s, -0.28f * s, 0.30f * s, 0.72f, -0.55f, 0.35f, 0.25f, 1, -0.3f, 0.95f * s, 0.18f * s, bend, 31, 1);
        }
        for (int i = 0, n = m.some(9, 4); i < n; i++) { float f = (i + 0.5f) / n, x = palm - 0.6f * s - f * Math.min(3.4f * p, palm), fall = clamp((h - 0.10f - 0.3f * (1 - f)) / 0.6f), q = s * (0.38f - 0.13f * f) * (1 - smooth((fall - 0.6f) / 0.4f)); if (x < 0.1f * p && h > 0 || x < -0.2f) break; clod(m, x, 0.12f * s * sin(i * 2.1f) - 1.6f * p * fall * fall, 0.12f * s * cos(i * 1.7f), 1, 0.3f * sin(i), 0.3f * cos(i * 2), q * 1.05f, q, i + 40, 6, i % 2 == 0 ? DARK : DEEP0, i % 2 == 0 ? CLAY : DEEP1, 1); }
        for (int i = 0, n = m.some(8, 3); i < n; i++) { float f = frac(t * 0.09f + i / (float) n), x = palm - f * 3 * p; if (x > 0.2f && h < 0.3f) rock(m, x, -0.35f * p - 1.1f * p * f * f, p * 0.5f * (rnd(i, 1) - 0.5f), 0.11f * p * (1 - f), i + t * 0.4f, DARK, CLAY); }
        if (h <= 0) return;
        ripple(m, L, 0, 0, 1, 0, 0, 1.9f * p, h * 2.4f, DUST1); clods(m, L, -0.1f * p, 0, 1.3f * p, 0.13f * p, clamp(h * 2.4f), 12, 3, -0.95f * p); clods(m, L - 0.2f * p, 0.1f * p, 0, 1.4f * p, 0.30f * p, broke, 24, 7, -0.95f * p);
        for (int i = 0, n = m.some(7, 3); i < n; i++) { float a = i * TAU / n; puff(m, L - 0.2f * p, cos(a) * 0.6f * p * (1 + h), sin(a) * 0.6f * p * (1 + h), p * (0.4f + 0.5f * h), DUST0, DUST1, 0.5f * smooth(h * 6) * (1 - smooth((h - 0.35f) / 0.65f)), i, t); }
    }

    /** One pillar: a block with broken sides, layers of dark and light earth and grass on its head. {@code up} how much of it is out of the ground. */
    private static void pillar(MagicMesh m, float x, float z, float w, float high, float up, float lx, float lz, int seed, int sides) {
        if (up < 0.03f) return; float y = high * up; int n = m.some(sides, 5);
        for (int k = 0; k < 4; k++) for (int i = 0; i < n; i++) {
            float f0 = k == 0 ? 0 : k == 1 ? 0.34f : k == 2 ? 0.62f : 0.88f, f1 = k == 0 ? 0.34f : k == 1 ? 0.62f : k == 2 ? 0.88f : 1, h = (i + 0.5f) * TAU / n + seed, nx = cos(h), nz = sin(h); if (nx * (m.eye(0) - x) + nz * (m.eye(2) - z) < 0) continue;
            int dark = k == 3 ? GRASS0 : k % 2 == 0 ? DARK : DEEP0, light = k == 3 ? GRASS1 : k % 2 == 0 ? CLAY : DEEP1, col = blend(shade(dark, light, nx, 0.15f, nz), dark, 0.2f * rnd(i + k * 5, seed));
            for (int e = 0; e < 4; e++) { float f = e < 2 ? f0 : f1, g = (i + e % 2) * TAU / n + seed, q = w * (1.10f - 0.14f * f + (k == 3 ? 0.05f : 0)) * (0.86f + 0.28f * rnd((i + e % 2) % n, seed)); m.node(x + cos(g) * q + lx * f, y - high * (1 - f), z + sin(g) * q + lz * f, 0.4f, 0.4f, col | 0xFF000000); } m.net(MOON, false, 2);
        }
        int col = shade(GRASS0, GRASS1, 0, 1, 0); if (m.eye(1) > y) { for (int k = 0; k < 2; k++) for (int i = 0; i <= n; i++) { float g = i * TAU / n + seed, q = k == 0 ? 0 : w * 1.01f * (0.86f + 0.28f * rnd(i % n, seed)); m.node(x + cos(g) * q + lx, y + (k == 0 ? 0.05f * w : 0), z + sin(g) * q + lz, 0.4f, 0.4f, col); } m.net(MOON, false, n + 1); }
    }
    /** Mother Earth rises: pillars of layered earth with grass on their heads break out of the ground along the rim, one after another, and stones hang in the air over them. */
    @Override public void zone(MagicMesh m, float t, float dur, float r) {
        float s = 0.42f + 0.15f * r, end = smooth((t - dur + 9) / 9); int n = Math.max(8, Math.min(14, Math.round(6 + 1.7f * r)));
        for (int i = 0; i < n; i++) {
            float at = 0.55f * i, g = clamp((t - at) / 5), a = i * TAU / n + PI / 2 + PI / n, c = cos(a), d = sin(a), w = Math.min(PI * r / n * 0.98f, 0.62f * s), hi = s * (i % 3 == 0 ? 2.3f : i % 3 == 1 ? 1.35f : 1.8f) * (0.88f + 0.24f * rnd(i, 4)), up = ease(g) * (1 + 0.12f * sin(PI * g)) * (1 - end), q = r * (i % 2 == 0 ? 1.02f : 0.95f); if (g <= 0) continue;
            pillar(m, c * q, d * q, w, hi, up, c * 0.16f * s, d * 0.16f * s, i, 7); clods(m, c * q, 0, d * q, 0.9f * s, 0.14f * s, clamp((t - at) / 12), 5, i, 0); clods(m, c * q, 0, d * q, 0.8f * s, 0.12f * s, end, 4, i + 5, 0);
            if (t - at < 12 || end > 0.02f) { float e = end > 0.02f ? end : (t - at) / 12; puff(m, c * q * 1.05f, 0.15f * s, d * q * 1.05f, s * (0.35f + 0.6f * e), DUST0, DUST1, 0.55f * sin(PI * clamp(e)), i, t); }
        }
        for (int i = 0, k = m.some(9, 4); i < k; i++) { float g = smooth((t - 6 - i) / 9) * (1 - end), a = i * TAU / k + t * 0.018f + 0.3f; clod(m, cos(a) * r * 0.97f, s * (0.2f + (2.35f + 0.5f * rnd(i, 2)) * g + 0.08f * sin(t * 0.09f + i * 2)), sin(a) * r * 0.97f, cos(t * 0.03f + i), 0.5f, sin(t * 0.03f + i), 0.17f * s * g * (0.7f + 0.7f * rnd(i, 3)), 0.14f * s * g * (0.7f + 0.7f * rnd(i, 3)), i, 6, DARK, CLAY, 1); }
    }

    /** Rampaging Mother Earth: she rises out of the ground behind the target up to her waist, lifts both fists and brings them down on him together; then she sinks back and falls to clods. */
    @Override public void burst(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), hit = 0.34f, up = ease(e / 0.20f), h = clamp((e - hit) / (1 - hit)), sink = smooth((h - 0.45f) / 0.55f), foot = -0.95f * p, s = 0.80f * p, bx = -1.70f * p, by = foot - 3.4f * s * (1 - up) - 3.6f * s * sink, lift = smooth(e / 0.26f), slam = smooth((e - 0.26f) / 0.08f), jolt = 0.10f * p * sin(PI * clamp(h * 6)), lean = 0.35f * slam * s;
        if (sink < 0.97f) {
            clod(m, bx, by + 0.35f * s, 0, 0, 1, 0, 0.85f * s, 0.85f * s, 1, 9, DEEP0, DEEP1, 1); clod(m, bx + 0.12f * s + 0.5f * lean, by + 1.35f * s, 0, 0.2f, 1, 0, 0.85f * s, 1.02f * s, 2, 10, DARK, CLAY, 1);
            float hx = bx + 0.42f * s + lean, hy = by + 2.55f * s - 0.25f * lean; clod(m, hx, hy, 0, 0.1f, 1, 0, 0.62f * s, 0.50f * s, 5, 10, DARK, CLAY, 1); clod(m, hx - 0.32f * s, hy + 0.10f * s, 0, -0.4f, 1, 0, 0.72f * s, 0.55f * s, 6, 8, DEEP0, DEEP1, 1);       // head, and the hair of clods behind it
            for (int k = -1; k < 2; k += 2) {
                float open = clamp((e - 0.12f) * 10) * (1 - sink); m.orb(MOON, false, hx + 0.40f * s, hy + 0.12f * s, 0.22f * s * k, 0.115f * s * open, 0, 0xFFFFF2A0, EVEN, 8); m.light(hx + 0.42f * s, hy + 0.12f * s, 0.22f * s * k, 0.26f * s, GLOW, 0.7f * open);
                clod(m, hx - 0.30f * s, hy - 0.55f * s, 0.42f * s * k, 0, 1, 0, 0.62f * s, 0.22f * s, 8 + k, 6, DEEP0, DEEP1, 1);                                                                                        // the ends of her hair
                float sx = bx + 0.22f * s + 0.7f * lean, sy = by + 1.95f * s, sz = 0.98f * s * k, fx = mix(bx + 0.5f * s, -0.10f * p, slam), fy = mix(mix(by + 0.4f * s, by + 3.7f * s, lift), foot + 0.75f * p, slam) + jolt, fz = mix(1.25f * s, 0.42f * p, slam) * k; if (sink > 0) { fx = mix(fx, bx, sink); fy = Math.min(fy, by + 2 * s); }
                float ex = (sx + fx) / 2 - 0.25f * s, ey = (sy + fy) / 2 + 0.25f * s * slam, ez = (sz + fz) / 2 + 0.45f * s * k;
                clod(m, sx, sy, sz, 0, 0.4f, k, 0.46f * s, 0.46f * s, 12 + k, 8, DARK, CLAY, 1); limb(m, sx, sy, sz, ex, ey, ez, 0.30f * s, 20 + k); limb(m, ex, ey, ez, fx, fy, fz, 0.32f * s, 26 + k); clod(m, fx, fy, fz, fx - ex, fy - ey, fz - ez, 0.56f * s, 0.54f * s, 33 + k, 9, DARK, CLAY, 1); for (int j = 0; j < 4 && m.some(4, 1) > 2; j++) { float u = (j - 1.5f) * 0.24f * s; rock(m, fx + 0.40f * s, fy - 0.12f * s, fz + u, 0.17f * s, j + k, STONE0, STONE1); }
            }
        }
        for (int i = 0, n = m.some(9, 4); i < n; i++) { float a = i * TAU / n, q = 1.0f * s; rock(m, bx + cos(a) * q, foot + 0.04f * p, sin(a) * q, 0.26f * s * smooth(e * 7) * (1 - smooth((h - 0.75f) / 0.25f)), i * 1.3f, DARK, CLAY); }
        clods(m, bx, foot, 0, 1.7f * p, 0.2f * p, clamp(e / 0.35f), 12, 1, foot);
        if (h <= 0) return; float flat = 1 - smooth((h - 0.72f) / 0.28f);
        ripple(m, 0, foot + 0.12f * p, 0, 0, 1, 0, 3.4f * p, h * 2.0f, DUST1);
        for (int i = 0, n = m.some(13, 6); i < n; i++) { float a = i * TAU / n + 0.2f * rnd(i, 1), q = p * (i % 2 == 0 ? 1.15f : 1.75f), k = ease((h - 0.03f * (i % 2)) * 7) * flat, tilt = (0.7f + 0.4f * rnd(i, 2)) * k, c = cos(a), d = sin(a), hw = p * (0.30f + 0.12f * rnd(i, 3)), lg = p * (0.34f + 0.16f * rnd(i, 4)), th = 0.10f * p; if (k < 0.03f || c < -0.6f) continue; box(m, c * q, foot + (0.16f * p + 0.25f * lg) * k - 0.10f * p, d * q, c * cos(tilt) * lg, sin(tilt) * lg, d * cos(tilt) * lg, -c * sin(tilt) * th, cos(tilt) * th, -d * sin(tilt) * th, -d * hw, 0, c * hw, DARK, CLAY, 1); box(m, c * (q - sin(tilt) * th * 1.15f), foot + (0.16f * p + 0.25f * lg) * k - 0.10f * p + cos(tilt) * th * 1.15f, d * (q - sin(tilt) * th * 1.15f), c * cos(tilt) * lg, sin(tilt) * lg, d * cos(tilt) * lg, -c * sin(tilt) * 0.03f * p, cos(tilt) * 0.03f * p, -d * sin(tilt) * 0.03f * p, -d * hw, 0, c * hw, GRASS0, GRASS1, 1); }
        clods(m, 0, foot, 0, 2.3f * p, 0.22f * p, clamp(h * 1.7f), 20, 4, foot); clods(m, bx, foot, 0, 1.5f * p, 0.26f * p, clamp((h - 0.45f) / 0.55f), 14, 8, foot);
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float a = i * TAU / n, q = p * (0.8f + 2.0f * ease(h * 1.6f)); puff(m, cos(a) * q, foot + p * (0.25f + 0.3f * h), sin(a) * q, p * (0.45f + 0.5f * h), DUST0, DUST1, 0.6f * smooth(h * 9) * (1 - smooth((h - 0.2f) / 0.6f)), i, t); }
    }
    /** An arm between two joints: two clods. */
    private static void limb(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float r, int seed) { float dx = x1 - x0, dy = y1 - y0, dz = z1 - z0, l = len(dx, dy, dz); for (int k = 0; k < 2; k++) { float f = 0.28f + 0.44f * k; clod(m, x0 + dx * f, y0 + dy * f, z0 + dz * f, dx, dy, dz, 0.33f * l, r * (1.05f - 0.12f * k), seed + k * 3, 7, DARK, CLAY, 1); } }

    /** The ground breaks open: clods heave up in a ring, stones fly and dust rolls out. Every blow of this magic, and the ring round the feet. */
    @Override public void armour(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 7) / 7), s = 0.24f + 0.12f * r, k = clamp(t / Math.min(dur, 26));
        for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = (i + 0.4f * rnd(i, 1)) * TAU / n, c = cos(a), d = sin(a), b = s * (0.75f + 0.6f * rnd(i, 3)) * ease((t - 2 * rnd(i, 2)) / 4) * left, q = r * (0.72f + 0.30f * (i % 2)); clod(m, c * q, 0.30f * b, d * q, c, 0.9f, d, b, 0.75f * b, i, 7, i % 3 == 0 ? DEEP0 : DARK, i % 3 == 0 ? DEEP1 : CLAY, 1); }
        clods(m, 0, 0, 0, 1.3f * r, 0.5f * s, k, 14, 3, 0);
        for (int i = 0, n = m.some(6, 3); i < n; i++) { float a = i * TAU / n, q = r * (0.5f + 0.7f * ease(k)); puff(m, cos(a) * q, 0.4f * s, sin(a) * q, s * (0.9f + 1.0f * k), DUST0, DUST1, 0.5f * smooth(k * 8) * (1 - smooth((k - 0.35f) / 0.65f)), i, t); }
    }

    static final int SPIKES = 0, SPLIT = 1, WAVE = 2;
    /** Ground that breaks up along +x: pillars rise one after another, when the blow gets there. Rising ground (two ticks a block), a split, and the wave that rolls before Mother Earth and sinks again behind her. */
    @Override public void other(MagicMesh m, float t, float dur, float len, float size, int kind) {
        size = Math.min(size, 1.6f); float step = kind == WAVE ? 1.45f : kind == SPLIT ? 1.0f : 1; int n = Math.min(12, Math.max(2, Math.round(len / step))), rows = kind == SPIKES || m.some(10, 1) < 4 ? 1 : 2;
        for (int i = 0; i < n; i++) {
            float f = (i + 1f) / n, at = kind == SPIKES ? 2 * f * len : kind == SPLIT ? 6 * f : 24 * (1 - (float) Math.cbrt(1 - f)), g = clamp((t - at) / 4), end = kind == WAVE ? smooth((t - at - 7) / 8) : smooth((t - dur + 9) / 9); if (g <= 0) continue;
            float up = ease(g) * (1 + 0.14f * sin(PI * g)) * (1 - end), x = (i + 0.7f) * len / n;
            for (int k = 0; k < rows; k++) {
                float side = rows == 1 ? 0.35f * (rnd(i, 1) - 0.5f) : (k == 0 ? -1 : 1) * size * (kind == WAVE ? 0.45f + 0.75f * rnd(i, 2 + k) : 0.42f + 0.12f * rnd(i, 2 + k)), hi = size * (kind == SPIKES ? 1.55f + 0.8f * rnd(i, 4) : kind == SPLIT ? 0.55f + 0.5f * rnd(i, 4 + k) : 1.1f + 1.1f * rnd(i, 4 + k)), w = size * (kind == SPLIT ? 0.40f : 0.48f);
                pillar(m, x, side, w, hi, up, 0.25f * hi, side * 0.35f, i * 2 + k, 6); if (k == i % rows) { clods(m, x, 0, side, 1.2f * size, 0.16f * size, clamp((t - at) / 12), 6, i, 0); float e = clamp((t - at) / 12); puff(m, x, 0.2f * size, side * 1.3f, size * (0.4f + 0.7f * e), DUST0, DUST1, 0.5f * sin(PI * e), i, t); }
            }
        }
    }
}
