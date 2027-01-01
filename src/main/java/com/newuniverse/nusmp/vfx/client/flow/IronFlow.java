package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Iron Magic, after Gareth and Yosuga: heavy, dark, blue-black iron with worked bands. The Iron Bullet, the Immovable Guardian Deity, the fist of the Iron God of War. */
final class IronFlow implements FlowTrio {
    private static final int DARK = 0xFF10151F, IRON = 0xFF56687F, BAND0 = 0xFF1C2532, BAND1 = 0xFF8FA6C0, SHINE = 0xFFE2F0FF, LINE = 0xFF9DB6D2, EARTH0 = 0xFF3A2C1E, EARTH1 = 0xFF9A7E58, HOT = 0xFFFFB04A;

    /** Pieces of iron and sparks that fly from a blow. */
    private static void scrap(MagicMesh m, float x, float y, float z, float reach, float size, float e, int many, int salt, float ground) {
        if (e <= 0 || e >= 1) return; sparks(m, x, y, z, reach * 1.2f, e * 1.3f, many, salt, 0xFFFFF2C8, HOT);
        for (int i = 0, n = m.some(many, many / 3); i < n; i++) { float d = reach * (0.4f + 0.8f * rnd(i, salt)) * ease(e * 1.3f), py = Math.max(ground + 0.04f, y + way(i, n, 1) * d * 0.7f + reach * (0.9f * e - 2.6f * e * e)), a = i * 2 + e * 9; rock(m, x + way(i, n, 0) * d, py, z + way(i, n, 2) * d, size * (0.5f + 0.8f * rnd(i, salt + 1)) * (1 - smooth((e - 0.7f) / 0.3f)), a, DARK, BAND1); }
    }

    /** Iron Bullet: one huge bullet with worked bands, spinning, the air torn open round its nose; it rams the target and bursts on him. */
    @Override public void cast(MagicMesh m, float t, float dur, float L, float p, int kind) {
        float arrive = 0.42f * dur, go = clamp(t / arrive), h = clamp((t - arrive) / (dur - arrive)), grow = ease(t / (0.35f * arrive)), r = 0.52f * p * grow, l = 2.1f * p * grow, nose = (L - 0.25f * p) * go * (0.5f + 0.5f * go) + 0.16f * p * sin(PI * clamp(h * 5)), left = 1 - smooth((h - 0.26f) / 0.05f), spin = t * 0.55f;
        if (left > 0.04f) {
            float x = nose - l; profile(SHINE); turn(0, 0, DARK, IRON); turn(0.01f * l, r * 0.86f, DARK, IRON); turn(0.07f * l, r * 0.98f, DARK, IRON); turn(0.10f * l, r * 0.90f, DARK, IRON); turn(0.13f * l, r * 1.03f, BAND0, BAND1); turn(0.23f * l, r * 1.03f, BAND0, BAND1); turn(0.24f * l, r * 0.97f, DARK, IRON); turn(0.50f * l, r * 0.97f, DARK, IRON); turn(0.51f * l, r * 1.03f, BAND0, BAND1); turn(0.58f * l, r * 1.01f, BAND0, BAND1); turn(0.59f * l, r * 0.94f, DARK, IRON); turn(0.75f * l, r * 0.76f, DARK, IRON); turn(0.88f * l, r * 0.48f, DARK, IRON); turn(0.97f * l, r * 0.18f, DARK, IRON); turn(l, 0, DARK, BAND1); lathe(m, x, 0, 0, 1, 0, 0, 16, spin, left);
            for (int i = 0, n = m.some(8, 4); i < n; i++) { float a = spin + i * TAU / n; if (cos(a) * m.eye(1) + sin(a) * m.eye(2) < -0.2f * p) continue; for (int k = 0; k < 9; k++) { float g = k / 8f * TAU, q = a + 0.30f * sin(g), f = 0.37f + 0.10f * cos(g); m.point(x + f * l, cos(q) * r * 0.99f, sin(q) * r * 0.99f, 0.016f * p, alpha(LINE, left)); } m.ribbon(MOON, false, 0, 0.5f); rivet(m, x + 0.18f * l, cos(a) * r * 1.03f, sin(a) * r * 1.03f, 0, cos(a), sin(a), 0.055f * p, left); }
        }
        for (int i = 0, n = m.some(4, 2); i < n && h <= 0; i++) { float f = frac(t * 0.16f + i / (float) n), k = (1 - f) * smooth(go * 5), q = r * (0.35f + 1.35f * (float) Math.sqrt(f)); m.ring(0, q, alpha(0xFFD8F2FF, 0)); m.ring(0.10f * p, q * 1.05f, alpha(0xFFD8F2FF, 0.55f * k)); m.ring(0.32f * p, q * 1.16f, alpha(0xFFD8F2FF, 0)); m.turned(SOFT, false, nose - 1.5f * p * f, 0, 0, -1, 0, 0, 20, 0, 0, 0.5f, 0.5f, 0, EVEN); }
        for (int i = 0, n = m.some(9, 4); i < n; i++) { float a = i * TAU / n + t * 0.3f, q = r * (0.9f + 0.4f * rnd(i, 2)); m.streak(STREAK, false, Math.max(0, nose - l * (1.2f + 0.4f * rnd(i, 3))), cos(a) * q, sin(a) * q, 0.7f * l, 0, 0, 0.05f * p, 0x00D8F2FF, alpha(0xFFE8F8FF, 0.5f * (1 - smooth(h * 6)) * smooth(go * 4))); }
        if (h <= 0) return;
        m.light(L - 0.2f * p, 0, 0, 1.0f * p, 0xFFFFE6B0, clamp(1 - h * 5)); ripple(m, L - 0.3f * p, 0, 0, 1, 0, 0, 2.0f * p, h * 2.4f, 0xFFD8F2FF);
        for (int i = 0, n = m.some(12, 6); i < n; i++) { float a = i * TAU / n + 0.2f, k = clamp(1 - h * 3.5f), l2 = p * (0.7f + 0.6f * rnd(i, 5)) * ease(h * 5); if (k > 0) point3(m, L - 0.35f * p, cos(a) * 0.35f * p, sin(a) * 0.35f * p, -0.55f * l2, cos(a) * l2, sin(a) * l2, 0.12f * p * k, 0.09f * p * k, 0.3f, 1, 4, 0, 0xFFA8D4F0, 0xFFFFFFFF, k); }
        scrap(m, L - 0.2f * p, 0, 0, 1.6f * p, 0.15f * p, clamp(h * 3), 12, 3, -0.95f * p); scrap(m, L - 0.4f * p, 0, 0, 2.0f * p, 0.26f * p, clamp((h - 0.26f) / 0.74f), 22, 7, -0.95f * p);
    }
    private static void rivet(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float r, float left) { profile(SHINE); turn(-0.2f * r, r, BAND0, BAND1); turn(0.45f * r, 0.75f * r, BAND0, BAND1); turn(0.7f * r, 0, BAND0, BAND1); lathe(m, x, y, z, nx, ny, nz, 6, 0, left); }

    /** The shape of the shrine: half width at height f (0..1) of a slab with a rounded, pointed top. */
    private static float side(float f) { return f < 0.52f ? 1 : (float) Math.pow(Math.max(0, 1 - Math.pow((f - 0.52f) / 0.48f, 1.9f)), 0.72f); }
    /** One slab of the Guardian Deity, standing at x y z, its face along n; a maiden with closed eyes is worked into it. */
    private static void slab(MagicMesh m, float x, float y, float z, float nx, float nz, float half, float high, float thick, boolean rich, float left) {
        if (high < 0.05f || left < 0.04f) return; float sx = -nz, sz = nx; int rows = m.some(rich ? 11 : 8, 5);
        for (int o = 1; o > -2; o -= 2) {                                                                                // both faces, bulging like a shield
            if (((m.eye(0) - x) * nx + (m.eye(2) - z) * nz) * o < -thick) continue;
            for (int k = 0; k <= rows; k++) { float f = k / (float) rows, w = half * side(f); for (int i = -2; i <= 2; i++) { float u = i * 0.5f, b = thick * (0.55f + 0.75f * (1 - u * u) * (0.35f + 0.65f * side(f))), px = x + sx * u * w + nx * b * o, py = y + f * high, pz = z + sz * u * w + nz * b * o; FlowWet.dye(DARK, IRON, SHINE); m.node(px, py, pz, 0.4f, 0.4f, FlowWet.wet(m, px, py, pz, nx * o + sx * u * 0.75f, 0.10f + 0.6f * f * f, nz * o + sz * u * 0.75f, left)); } }
            m.net(MOON, false, 5);
            for (int e = -1; e < 2; e += 2) { for (int k = 0; k <= rows; k++) { float f = k / (float) rows * 0.985f, w = half * side(f) * 0.90f; m.point(x + sx * e * w + nx * thick * 0.80f * o, y + high * (0.02f + f * 0.95f), z + sz * e * w + nz * thick * 0.80f * o, 0.035f * half, alpha(LINE, 0.9f * left)); } m.ribbon(MOON, false, 0, 0.5f); }
            for (int b = 0; b < 2; b++) { float f = b == 0 ? 0.10f : 0.40f; for (int k = 0; k < 2; k++) { for (int i = -2; i <= 2; i++) { float u = i * 0.45f; m.point(x + sx * u * half + nx * o * thick * (0.62f + 0.75f * (1 - u * u)), y + high * (f + 0.05f * k), z + sz * u * half + nz * o * thick * (0.62f + 0.75f * (1 - u * u)), 0.028f * half, alpha(k == 0 ? BAND1 : LINE, left)); } m.ribbon(MOON, false, 0, 0.5f); } if (rich) for (int i = -1; i < 2; i += 2) { float u = i * 0.62f, d = thick * (0.60f + 0.75f * (1 - u * u)); rivet(m, x + sx * u * half + nx * o * d, y + high * (f + 0.025f), z + sz * u * half + nz * o * d, nx * o, 0, nz * o, 0.07f * half, left); } }
            if (o < 0 && !rich || m.some(5, 1) < 2) continue;                                                            // in a crowd: no face
            for (int part = 0; part < 8; part++) {                                                                       // her: the veil, the line of the face, brows, closed eyes, nose and mouth, folded hands
                int n = part < 2 ? 8 : 5; for (int i = 0; i <= n; i++) { float f = i / (float) n, u, v, a; if (part == 0) { a = PI * (1.25f - 1.5f * f); u = 0.42f * cos(a); v = 0.70f + 0.15f * sin(a) + (Math.abs(f - 0.5f) > 0.45f ? -0.05f : 0); } else if (part == 1) { a = PI * (0.95f + 1.10f * f); u = 0.25f * cos(a); v = 0.71f + 0.115f * sin(a); } else if (part < 4) { u = (part == 2 ? -1 : 1) * (0.055f + 0.13f * f); v = 0.705f - 0.012f * sin(PI * f); } else if (part == 4) { u = 0.09f * (f - 0.5f); v = 0.635f - 0.006f * sin(PI * f); } else if (part == 5) { u = 0.012f; v = 0.70f - 0.040f * f; } else { u = (part == 6 ? -1 : 1) * (0.50f - 0.50f * f); v = 0.47f + 0.09f * f * (1.6f - f * 0.6f); }
                    float d = thick * (0.60f + 0.75f * (1 - u * u) * (0.35f + 0.65f * side(v))) + 0.015f * half; m.point(x + sx * u * half + nx * o * d, y + v * high, z + sz * u * half + nz * o * d, half * (part < 2 ? 0.026f : 0.020f), alpha(part < 2 || part > 5 ? LINE : SHINE, left)); }
                m.ribbon(MOON, false, 0, 0.5f);
            }
        }
        for (int k = 0; k <= rows * 2; k++) { boolean l = k <= rows; float f = (l ? k : 2 * rows - k) / (float) rows, w = half * side(f) * (l ? -1 : 1), ox = (l ? -1 : 1) * (1 - f * f), oy = f * f; for (int e = -1; e < 2; e += 2) { float px = x + sx * w + nx * thick * 0.55f * e, py = y + f * high, pz = z + sz * w + nz * thick * 0.55f * e; FlowWet.dye(BAND0, BAND1, SHINE); m.node(px, py, pz, 0.4f, 0.4f, FlowWet.wet(m, px, py, pz, sx * ox, oy, sz * ox, left)); } } m.net(MOON, false, 2);
    }

    /** The Immovable Guardian Deity: slabs of iron with a maiden worked into them burst out of the ground one after another along the rim and stand; earth flies at each blow. */
    @Override public void zone(MagicMesh m, float t, float dur, float r) {
        float s = 0.42f + 0.15f * r, end = smooth((t - dur + 9) / 9); int n = Math.max(4, Math.min(7, Math.round(2.6f + 0.9f * r))); boolean rich = m.some(4, 1) > 2; float half = Math.min(0.80f * PI * r / n, 1.15f * s);
        for (int i = 0; i < n; i++) {
            float at = 1.3f * (i * 3 % n), g = clamp((t - at) / 4), a = i * TAU / n + PI / 2 + PI / n, c = cos(a), d = sin(a), hi = s * 3.0f, sink = hi * (1 - ease(g)) - 0.10f * s * sin(PI * clamp((t - at - 3) / 4)) + hi * 1.05f * end; if (g <= 0) continue;
            if (sink < hi) slab(m, c * r, -sink, d * r, c, d, half, hi, 0.17f * s, rich, 1);
            float k = clamp((t - at) / 13), b = clamp(end * 1.3f); for (int j = 0, q = m.some(6, 3); j < q; j++) { float e = b > 0 ? b : k; if (e <= 0 || e >= 1) continue; float u = (j / (q - 1f) - 0.5f) * 2 * half, o = (0.25f + 0.55f * rnd(j, i)) * s * ease(e) * (j % 2 == 0 ? 1 : -1); rock(m, c * (r + o) - d * u, s * (1.3f * e - 1.4f * e * e) * (0.6f + 0.8f * rnd(j, i + 3)), d * (r + o) + c * u, 0.15f * s * (0.6f + 0.7f * rnd(j, i + 5)) * (1 - e * e), j + e * 6, EARTH0, EARTH1); }
            for (int j = -2; j <= 2 && end <= 0.6f; j += rich && n < 6 ? 1 : 2) rock(m, c * (r + 0.24f * s) - d * j * 0.46f * half, 0.02f, d * (r + 0.24f * s) + c * j * 0.46f * half, 0.14f * s * smooth((t - at) / 4) * (0.7f + 0.5f * rnd(j + 2, i)), j + i, EARTH0, EARTH1);
        }
        for (int i = 0, k = m.some(14, 5); i < k; i++) { float f = frac(t * 0.02f * (0.7f + 0.6f * rnd(i, 1)) + rnd(i, 2)), a = i * 2.4f, q = r * (0.85f + 0.15f * rnd(i, 3)); m.light(cos(a) * q, 1.8f * s * f, sin(a) * q, 0.06f * s * sin(PI * f), HOT, (1 - end) * 0.9f); }
    }

    /** A rounded block of iron from its middle and three half sides: a finger, a knuckle, a plate. */
    private static void block(MagicMesh m, float x, float y, float z, float a, float b, float c, int dark, int light, float left) { for (int k = 0; k < 6; k++) { float f = k < 2 ? -1 : k < 4 ? (k == 2 ? -0.55f : 0.55f) : 1, in = k < 2 || k > 3 ? 0.62f : 1; if (k == 0 || k == 5) in = 0; for (int i = 0; i <= 8; i++) { float g = (i % 8 + 0.5f) * TAU / 8, u = clamp(0.5f + 0.76f * cos(g)) * 2 - 1, v = clamp(0.5f + 0.76f * sin(g)) * 2 - 1, px = x + u * a * in, py = y + f * b, pz = z + v * c * in; FlowWet.dye(dark, light, SHINE); m.node(px, py, pz, 0.4f, 0.4f, FlowWet.wet(m, px, py, pz, cos(g) * (in < 0.1f ? 0 : 1), f * (k == 2 || k == 3 ? 0.25f : 1.2f), sin(g) * (in < 0.1f ? 0 : 1), left)); } } m.net(MOON, false, 9); }

    /** The Iron God of War strikes: a fist of iron as big as a man comes down out of the sky on the target; the ground breaks up in plates round him, and the fist falls to pieces. */
    @Override public void burst(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), hit = 0.20f, down = clamp(e / hit), h = clamp((e - hit) / (1 - hit)), foot = -0.95f * p, y = p * (1.02f + 6.0f * (1 - down * down * down)) + 0.10f * p * sin(PI * clamp(h * 9)), broke = clamp((h - 0.34f) / 0.66f), s = 1.25f * p, left = smooth(e / 0.05f);
        if (broke <= 0) {
            for (int i = 0; i < 4; i++) { float z = (i - 1.5f) * 0.46f * s; block(m, 0.12f * s, y + 0.24f * s, z, 0.48f * s, 0.26f * s, 0.215f * s, DARK, IRON, left); block(m, 0.56f * s, y + 0.60f * s, z, 0.20f * s, 0.34f * s, 0.21f * s, DARK, IRON, left); block(m, 0.20f * s, y + 0.06f * s, z, 0.24f * s, 0.07f * s, 0.15f * s, BAND0, BAND1, left); }
            block(m, 0, y + 0.84f * s, 0, 0.56f * s, 0.46f * s, 0.92f * s, DARK, IRON, left); block(m, 0.70f * s, y + 0.62f * s, -0.42f * s, 0.17f * s, 0.20f * s, 0.55f * s, BAND0, BAND1, left);
            profile(SHINE); turn(1.18f * s, 0.55f * s, DARK, IRON); turn(1.26f * s, 0.80f * s, BAND0, BAND1); turn(1.48f * s, 0.84f * s, BAND0, BAND1); turn(1.52f * s, 0.66f * s, DARK, IRON); turn(2.3f * s, 0.80f * s, DARK, IRON); turn(2.34f * s, 0.88f * s, BAND0, BAND1); turn(2.5f * s, 0.90f * s, BAND0, BAND1); turn(2.54f * s, 0.78f * s, DARK, IRON); lathe(m, 0, y, 0, 0, 1, 0, 16, 0, left);
            profile(SHINE); turn(2.54f * s, 0.78f * s, DARK, IRON); turn(3.5f * s, 0.95f * s, DARK, IRON); lathe(m, 0, y, 0, 0, 1, 0, 16, 0, 0.55f * left);
            for (int i = 0, n = m.some(8, 4); i < n; i++) { float a = i * TAU / n; rivet(m, cos(a) * 0.82f * s, y + 1.37f * s, sin(a) * 0.82f * s, cos(a), 0, sin(a), 0.08f * s, left); }
            for (int i = 0, n = m.some(10, 5); i < n && h <= 0; i++) { float a = i * TAU / n; m.streak(STREAK, false, cos(a) * s, y + 1.5f * s, sin(a) * s, 0, 2.2f * s, 0, 0.06f * p, alpha(0xFFE8F8FF, 0.6f), 0x00D8F2FF); }
        }
        if (h <= 0) return;
        m.light(0, 0.9f * p, 0, 1.3f * p, 0xFFFFE6B0, clamp(1 - h * 7)); ripple(m, 0, foot + 0.12f * p, 0, 0, 1, 0, 3.4f * p, h * 2.0f, 0xFFD8F2FF);
        float flat = 1 - smooth((h - 0.72f) / 0.28f);
        for (int i = 0, n = m.some(15, 7); i < n; i++) { float a = i * TAU / n + 0.15f * rnd(i, 1), q = p * (i % 2 == 0 ? 1.25f : 1.8f), k = ease((h - 0.03f * (i % 2)) * 7) * flat, tilt = (0.75f + 0.35f * rnd(i, 2)) * k, c = cos(a), d = sin(a), hw = p * (0.30f + 0.10f * rnd(i, 3)), lg = p * (0.34f + 0.16f * rnd(i, 4)); if (k < 0.03f) continue; box(m, c * q, foot + (0.18f * p + 0.25f * lg) * k - 0.10f * p, d * q, c * cos(tilt) * lg, sin(tilt) * lg, d * cos(tilt) * lg, -c * sin(tilt) * 0.09f * p, cos(tilt) * 0.09f * p, -d * sin(tilt) * 0.09f * p, -d * hw, 0, c * hw, EARTH0, EARTH1, 1); }
        for (int i = 0, n = m.some(14, 6); i < n; i++) { float a = i * 2.4f, k = clamp(h * 2), q = p * (0.9f + 1.7f * ease(k) * (0.5f + 0.6f * rnd(i, 6))); rock(m, cos(a) * q, foot + p * (2.4f * k - 2.6f * k * k) * (0.5f + 0.7f * rnd(i, 7)), sin(a) * q, 0.16f * p * (1 - k * k), a + k * 6, EARTH0, EARTH1); }
        scrap(m, 0, 0.95f * p, 0, 1.6f * p, 0.13f * p, clamp(h * 3), 14, 4, foot); if (broke > 0) { scrap(m, 0, 1.9f * p, 0, 1.9f * p, 0.34f * p, broke, 26, 9, foot); scrap(m, 0, 3.2f * p, 0, 1.4f * p, 0.30f * p, broke, 14, 19, foot); }
    }

    /** Low slabs of iron that push out of the ground round the feet, sparks at the start. */
    @Override public void armour(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 7) / 7), s = 0.24f + 0.08f * r;
        for (int i = 0, n = m.some(7, 5); i < n; i++) { float a = i * TAU / n + 0.3f, c = cos(a), d = sin(a), hi = 2.1f * s, up = ease((t - 0.8f * (i * 3 % n)) / 5) * left; if (up > 0.03f) slab(m, c * r, -hi * (1 - up), d * r, c, d, 0.75f * s, hi, 0.14f * s, false, 1); }
        scrap(m, 0, 0.3f, 0, 1.1f * r, 0.10f * s, clamp(t / 14), 9, 4, 0);
    }
}
