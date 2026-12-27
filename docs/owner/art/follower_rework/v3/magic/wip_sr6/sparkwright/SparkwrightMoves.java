package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * The seven attacks of the Sparkwright Apprentice: a workshop that throws lightning. The lightning is one soft living line everywhere ({@link #arc}: slow noise, never a zigzag); the things in it (coils, magnet, screws, fuses, gauges, spring) are
 * the Blender models of {@link SparkwrightModels}. The baked files hold only the poses.
 */
final class SparkwrightMoves {
    private static final int WHITE = 0xFFFFF8EC, PALE = 0xFFFFE0A8, SPARK_ = 0xFFFF9A3C, COPPER = 0xFFD8662C, EMBER = 0xFFA83A18, ROYAL = 0xFF2F55E8, CYAN = 0xFF6FE4FF, NIGHT = 0xFF080A1E, SMOG = 0xFF5A6286, STEAM = 0xFFC9D2E6, RED = 0xFFFF3A2A;
    private static final int SIGN = SIGN_SPARKWRIGHT, KIT = KIT_SPARKWRIGHT, N = 33;
    private static final float TAU = 6.2832f, PI = 3.1416f;
    /** Scratch, filled anew by whoever uses it: the points of the last line, and a side at right angles to a direction. */
    private static final float[] X = new float[N], Y = new float[N], Z = new float[N];
    private static float sx, sy, sz, qx, qy, qz;

    private SparkwrightMoves() {}

    static final java.util.Set<String> MOVES = java.util.Set.of("sparkwright_test_discharge", "sparkwright_twin_coils", "sparkwright_magnet_trick", "sparkwright_loose_screws", "sparkwright_short_circuit", "sparkwright_spring_boots", "sparkwright_overcharged_orb");

    static boolean draw(String move, MagicMesh m, float t) {
        switch (move) {
            case "sparkwright_test_discharge" -> discharge(m, t);
            case "sparkwright_twin_coils" -> coils(m, t);
            case "sparkwright_magnet_trick" -> magnet(m, t);
            case "sparkwright_loose_screws" -> screws(m, t);
            case "sparkwright_short_circuit" -> circuit(m, t);
            case "sparkwright_spring_boots" -> boots(m, t);
            case "sparkwright_overcharged_orb" -> overcharged(m, t);
            default -> { return false; }
        }
        return true;
    }

    // ------------------------------------------------------------------ the lightning
    /** A soft wandering, -1..1: two slow waves, so that no line ever gets a corner. */
    private static float drift(float x, int salt) { return 0.60f * sin(x * 1.7f + salt * 1.7f) + 0.40f * sin(x * 2.9f + salt * 2.6f + 1); }

    /** Two directions at right angles to one: {@link #sx} and {@link #qx}, the first turned by {@code a} round it. */
    private static void across(float x, float y, float z, float a) {
        float l = Math.max(1e-5f, (float) Math.sqrt(x * x + y * y + z * z)); x /= l; y /= l; z /= l;
        float ax = z, ay = 0, az = -x; if (Math.abs(y) > 0.95f) { ax = 1; ay = -x / y; az = 0; }
        l = (float) Math.sqrt(ax * ax + ay * ay + az * az); ax /= l; ay /= l; az /= l;
        float bx = y * az - z * ay, by = z * ax - x * az, bz = x * ay - y * ax, c = cos(a), s = sin(a);
        sx = ax * c + bx * s; sy = ay * c + by * s; sz = az * c + bz * s; qx = bx * c - ax * s; qy = by * c - ay * s; qz = bz * c - az * s;
    }

    /** Lays the line of a discharge into the scratch: from a to b, bent by {@code bow} upwards, wandering by {@code wild}. It crawls instead of jumping. */
    private static void line(float t, int seed, float ax, float ay, float az, float bx, float by, float bz, float bow, float wild, int n) {
        across(bx - ax, by - ay, bz - az, 0);
        for (int i = 0; i <= n; i++) {
            float f = i / (float) n, e = (float) Math.sqrt(clamp(sin(PI * f))) * wild, p = seed * 5.3f, u = e * (0.66f * drift(f * 3.3f + p - t * 0.16f, 41) + 0.15f * drift(f * 6.5f + p + t * 0.30f, 42) + 0.05f * drift(f * 13 - t * 0.5f, 43)), v = e * (0.66f * drift(f * 3.1f - p + t * 0.14f, 44) + 0.15f * drift(f * 6.1f - p - t * 0.28f, 45) + 0.05f * drift(f * 12 + t * 0.5f, 46));
            X[i] = mix(ax, bx, f) + sx * u + qx * v; Y[i] = Math.max(0.04f, mix(ay, by, f) + sy * u + qy * v + bow * 4 * f * (1 - f)); Z[i] = mix(az, bz, f) + sz * u + qz * v;
        }
    }

    /** Draws the line in the scratch, the part from {@code from} to {@code to}: a wide soft glow, a coloured body and a thin white heart. {@code layers} 2 leaves the glow out. */
    private static void glow(MagicMesh m, float t, int n, float from, float to, float wide, int hue, float on, int layers) {
        if (on <= 0.02f || to - from < 0.01f) return;
        int p = m.some(n, 6);                                                       // fewer points from far away
        for (int k = 3 - layers; k < 3; k++) {
            for (int i = 0; i <= p; i++) {
                float f = mix(from, to, i / (float) p) * n; int a = Math.min(n - 1, (int) f); float g = f - a, thin = Math.min(1, Math.min(i, p - i) * 5f / p + 0.12f);
                m.point(mix(X[a], X[a + 1], g), mix(Y[a], Y[a + 1], g), mix(Z[a], Z[a + 1], g), wide * (k == 0 ? 4.2f : k == 1 ? 1.5f : 0.55f) * thin * (1 + 0.25f * drift(i * 0.7f - t * 0.5f, 47)), alpha(k == 2 ? WHITE : hue, on * (k == 0 ? 0.42f : k == 1 ? 0.85f : 0.95f)));
            }
            m.ribbon(k == 0 ? SOFT : RIBBON, true, k == 0 ? 0 : 2.5f, k == 0 ? 0.5f : -t * 0.07f);
        }
    }

    private static void arc(MagicMesh m, float t, int seed, float ax, float ay, float az, float bx, float by, float bz, float bow, float wild, float wide, int hue, float on, int n, int layers) {
        if (on <= 0.02f) return;
        line(t, seed, ax, ay, az, bx, by, bz, bow, wild, n); glow(m, t, n, 0, 1, wide, hue, on, layers);
    }

    /** A side branch: it leaves along a direction, curls and thins out to nothing. */
    private static void twig(MagicMesh m, float t, int seed, float x, float y, float z, float dx, float dy, float dz, float wide, int hue, float on) {
        if (on <= 0.02f) return;
        across(dx, dy, dz, seed); float l = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        for (int k = 0; k < 2; k++) {
            for (int i = 0; i <= 9; i++) { float f = i / 9f, u = l * f * (0.46f * drift(f * 2.2f + seed * 3.7f - t * 0.13f, 51) + 0.08f * drift(f * 4.5f + seed + t * 0.3f, 52)), v = l * f * 0.42f * drift(f * 2 - seed * 2.9f + t * 0.12f, 53); m.point(x + dx * f + sx * u + qx * v, Math.max(0.04f, y + dy * f + sy * u + qy * v), z + dz * f + sz * u + qz * v, wide * (k == 0 ? 1.7f : 0.6f) * (1 - 0.9f * f), alpha(k == 0 ? hue : WHITE, on * (1 - 0.5f * f))); }
            m.ribbon(RIBBON, true, 1.2f, -t * 0.08f);
        }
    }

    /** A circle of light lying across a direction; {@code pen} 0..1 = how much of it is written. */
    private static void hoop(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float r, float half, float a0, float pen, int argb, int n, int tex) {
        if (r < 0.02f || pen <= 0 || argb >>> 24 < 3) return;
        across(nx, ny, nz, a0); n = m.some(n, 8);
        for (int i = 0; i <= n; i++) { float f = i / (float) n, a = TAU * f * pen, c = cos(a) * r, s = sin(a) * r, end = pen < 1 ? clamp(Math.min(f, 1 - f) * 6) : 1; m.point(x + sx * c + qx * s, y + sy * c + qy * s, z + sz * c + qz * s, half * (0.3f + 0.7f * end), alpha(argb, end)); }
        m.ribbon(tex, true, tex == SOFT ? 0 : 4, tex == SOFT ? 0.5f : a0 * 0.3f);
    }

    /** A living ring of current that runs outward over the ground. */
    private static void shock(MagicMesh m, float t, int seed, float x, float y, float z, float r, float u, int hue) {
        if (u <= 0 || u >= 1) return;
        float d = r * ease(u), on = (1 - u) * (1 - u * 0.4f);
        for (int k = 0; k < 3; k++) {
            for (int i = 0; i <= 28; i++) { float a = TAU * i / 28, w = d * (1 + 0.045f * sin(3 * a + seed * 2 - t * 0.2f) + 0.03f * sin(5 * a + seed + t * 0.13f)); m.point(x + cos(a) * w, y + 0.12f * (1 + sin(4 * a + t * 0.3f)) * u, z + sin(a) * w, k == 0 ? 0.5f : k == 1 ? 0.13f : 0.045f, alpha(k == 2 ? WHITE : hue, on * (k == 0 ? 0.45f : 0.95f))); }
            m.ribbon(k == 0 ? SOFT : RIBBON, true, k == 0 ? 0 : 7, k == 0 ? 0.5f : t * 0.05f);
        }
    }

    private static void spray(MagicMesh m, int seed, int n, float x, float y, float z, float r, float up, float u, int hue) {
        if (u <= 0 || u >= 1) return;
        for (int i = 0; i < n; i++) {
            float a = i * 2.4f + seed, q = 0.45f + 0.55f * rnd(i, seed + 60), d = r * ease(u) * q, h = up * (0.4f + 0.6f * rnd(i, seed + 61)), v = h * (1 - 2.6f * u), left = 1 - u * u;
            m.streak(SPARK, true, x + cos(a) * d, Math.max(0.06f, y + h * u * 2 - 2.6f * h * u * u), z + sin(a) * d, cos(a) * 0.30f * q * left, 0.28f * v * left, sin(a) * 0.30f * q * left, 0.10f * left + 0.02f, alpha(hue, left), alpha(i % 3 == 0 ? CYAN : WHITE, left));
        }
    }

    /** A puff that rolls as it grows. */
    private static void puff(MagicMesh m, int seed, float x, float y, float z, float r, float u, float dens, int c) {
        if (u <= 0 || u >= 1) return;
        m.sprite(SMOKE, false, x, y, z, r, (seed % 2 == 0 ? 1 : -1) * (seed + u * 1.6f), alpha(c, dens * smooth(u * 5) * (1 - u) * (1.35f - 0.35f * u)));
    }

    /** One of the solid things: its y axis along {@code u}, turned by {@code spin} round it. */
    private static void thing(MagicMesh m, Props.Model d, float x, float y, float z, float ux, float uy, float uz, float spin, float scale, float from, float to, float shine, float turned, int light, float gone) {
        float l = Math.max(1e-5f, (float) Math.sqrt(ux * ux + uy * uy + uz * uz));
        across(ux, uy, uz, spin); Props.thing(m, KIT, d, x, y, z, ux / l, uy / l, uz / l, sx, sy, sz, scale, from, to, shine, turned, light, gone);
    }

    // ------------------------------------------------------------------ Overcharged Orb
    private static final float OY = 3.3f, HELD = 1.24f /* below their eyes: they see over it */, HEART = 1.55f, OZ = 8, BOOM = 26;

    /** The ball is wound up between the gauntlets inside three gauges, is thrown, swells over the spot, swallows its own light and goes off as a flower of lightning in a ring of smoke. One nut is left over. */
    private static void overcharged(MagicMesh m, float t) {
        if (t >= 74) return;
        float wind = smooth(t / 12), fly = clamp((t - 14) / 5), go = fly * (0.65f + 0.35f * fly), swell = smooth((t - 18.5f) / 5), sink = smooth((t - 23.2f) / 2.6f), x = mix(-0.05f, 0, wind) * (1 - go), y = mix(mix(1.07f, HELD, wind), OY, go) + 1.1f * sin(PI * go) - (OY - HEART) * sink * sink, z = mix(mix(0.62f, 1.2f, wind), OZ, go), r = (0.20f + 0.15f * wind + 1.00f * swell) * (1 - 0.95f * sink);
        ground(m, t);
        m.hold(1 + 0.6f * go);
        if (t < BOOM) {
            if (t < 17) winding(m, t, x, y, z, r, wind);
            if (t >= 0.9f) ball(m, t, x, y, z, r, swell, sink);                    // until then it is the ball of the glove itself
            if (go > 0 && go < 1) for (int k = 0; k < 3; k++) {                       // the tail of the throw
                for (int i = 0; i <= 8; i++) { float f = i / 8f, g = clamp(go - 0.34f * f), a = f * 5 + k * 2.1f - t * 0.6f, w = 0.35f * f * (1 - f); m.point(cos(a) * w, mix(HELD, OY, g) + 1.1f * sin(PI * g) + sin(a) * w, mix(1.2f, OZ, g), (k == 0 ? 0.42f : 0.14f) * (1 - f), alpha(k == 0 ? SPARK_ : k == 1 ? PALE : ROYAL, (1 - f) * 0.9f * clamp(go * 6))); }
                m.ribbon(k == 0 ? FLAME : RIBBON, true, 1.2f, t * 0.08f);
            }
        }
        gauges(m, t, x, y, z, wind, swell, sink);
        m.hold(OZ);
        if (t > 19 && t < BOOM) reachOut(m, t, swell, sink);
        if (t >= BOOM) { flower(m, t); smokeRing(m, t); }
        nut(m, t);
        m.hold(-1);
        if (t > 58) { float u = clamp((t - 60) / 8); m.light(-0.05f, 1.07f, 0.62f, 0.5f * sin(PI * u), SPARK_, sin(PI * u)); }      // a new spark is struck between the gloves
    }

    /** What feeds it: both towers on their back, both palms, and threads that are wound onto the ball. */
    private static void winding(MagicMesh m, float t, float x, float y, float z, float r, float wind) {
        float on = span(t, 0.5f, 5, 13, 16.5f);
        for (int s = -1; s <= 1; s += 2) arc(m, t, 3 + s, s * 0.66f, 2.02f, -0.34f, x + s * r * 0.5f, y + r * 0.8f, z - r * 0.3f, 0.42f, 0.22f, 0.045f, s < 0 ? CYAN : SPARK_, on * clamp((t - 3) / 3), 14, 3);
        for (int k = 0; k < 5; k++) {
            float u = frac(t * 0.075f + k * 0.2f);
            for (int i = 0; i <= 9; i++) { float f = clamp(u * 1.35f - 0.35f * (1 - i / 9f)), a = k * 1.257f + 5.2f * f, d = mix(1.9f, r, smooth(f)), h = (k - 2) * 0.42f * (1 - f); m.point(x + cos(a) * d, y + h + 0.25f * sin(a + k), z + sin(a) * d * 0.8f, 0.055f * sin(PI * i / 9f), alpha(k % 2 == 0 ? SPARK_ : ROYAL, on * sin(PI * i / 9f) * clamp(f * 6))); }
            m.ribbon(RIBBON, true, 1, -t * 0.05f);
        }
        m.sigil(SIGN, 0, 0.05f, 0.35f, 0, 1, 0, 1.75f, t * 0.03f, 0.10f, clamp(t / 10), clamp((t - 14) / 7), alpha(SPARK_, 0.95f), alpha(CYAN, 0.9f));
    }

    private static void ball(MagicMesh m, float t, float x, float y, float z, float r, float swell, float sink) {
        float beat = 1 + 0.05f * sin(t * 1.3f) * (1 - sink), q = r * beat;
        if (sink > 0) m.sprite(SOFT, false, x, y, z, 3.4f, 0, alpha(NIGHT, 0.75f * sink));                       // the light goes out round it
        m.halo(x, y, z, q, q * 3.2f + 0.3f, alpha(blend(SPARK_, ROYAL, 0.35f * swell), 0.55f * (1 - sink)));
        m.orb(MOON, false, x, y, z, q * 0.93f, 0, blend(EMBER, 0xFF3A1030, 0.6f * swell), EVEN, 18);
        m.shell(FLAME, true, x, y, z, q, t * 0.05f, alpha(blend(SPARK_, PALE, 0.3f), 0.85f), EVEN);
        m.shell(FLAME, true, x, y, z, q * 1.07f, -t * 0.08f, alpha(blend(SPARK_, CYAN, swell * 0.6f), 0.9f), RIM);
        if (sink > 0) {
            m.sprite(SPARK, true, x, y, z, 0.5f + 1.3f * sink, t * 0.05f, alpha(CYAN, sink));
            for (int i = 0, n = m.some(26, 12); i < n; i++) { float v = clamp(sink * 1.5f - 0.5f * rnd(i, 71)), h = 1 - 2 * (i + 0.5f) / n, a = i * 2.4f, w = (float) Math.sqrt(1 - h * h), d = 3.6f * (1 - v) + 0.1f, l = 0.9f * sin(PI * v); m.streak(SPARK, true, x + cos(a) * w * (d + l), y + h * (d + l), z + sin(a) * w * (d + l), -cos(a) * w * l, -h * l, -sin(a) * w * l, 0.09f, alpha(ROYAL, sin(PI * v)), alpha(PALE, sin(PI * v))); }
        }
    }

    /** Three brass hoops round the ball, one inside the other, each with a dial. The needles climb into the red; when it goes off they are blown away. */
    private static void gauges(MagicMesh m, float t, float x, float y, float z, float wind, float swell, float sink) {
        float open = smooth((t - 1.5f) / 6), off = t - BOOM, gone = clamp((off - 5) / 12);
        if (open <= 0 || gone >= 1) return;
        for (int k = 0; k < 3; k++) {
            float scale = (k == 0 ? 0.62f : k == 1 ? 0.80f : 1.0f) * open * (0.78f + 1.47f * swell - 1.0f * sink), px = x, py = y, pz = z, turn = t * (k == 1 ? -0.085f : 0.07f + 0.02f * k) + k * 2.1f - 0.6f, lean = 0.30f + 0.34f * k, way = 1.2f + 2.1f * k + t * (k == 1 ? 0.03f : -0.022f);
            if (off > 0) { float e = ease(off / 13), a = 0.7f + k * 2.09f; px += cos(a) * 5.2f * e; pz += sin(a) * 5.2f * e; py = Math.max(0.5f, HEART + 3.4f * e - 0.03f * off * off); lean += off * 0.16f; scale *= 1 - 0.35f * e; }
            float nx = sin(lean) * cos(way), ny = cos(lean), nz = sin(lean) * sin(way);
            thing(m, SparkwrightModels.GAUGE, px, py, pz, nx, ny, nz, turn, scale, -9, 9, 1, 0.75f * gone, PALE, gone);
            float ax = sx, ay = sy, az = sz, bx = ay * nz - az * ny, by = az * nx - ax * nz, bz = ax * ny - ay * nx, d = 1.178f * scale, q = off > 0 ? 2.1f + off * 0.9f : -1.95f + 2.75f * wind + 1.1f * swell + (0.05f + 0.10f * wind) * sin(t * 2.1f + k * 2), c = cos(q), s = sin(q);
            Props.thing(m, KIT, SparkwrightModels.NEEDLE, px + bx * d, py + by * d, pz + bz * d, nx * c + ax * s, ny * c + ay * s, nz * c + az * s, ax * c - nx * s, ay * c - ny * s, az * c - nz * s, scale, -9, 9, 1, 0, 0, gone);
            float blink = off > 0 ? 0 : clamp((q - 0.7f) * 4) * smooth(1.4f * sin(t * 0.8f + k * 0.5f) + 0.5f);               // the warning lamp, twice a second and a half
            m.sprite(SOFT, true, px + (bx * 1.13f + nx * 0.42f) * scale, py + (by * 1.13f + ny * 0.42f) * scale, pz + (bz * 1.13f + nz * 0.42f) * scale, 0.42f * scale, 0, alpha(RED, blink));
        }
    }

    /** The place on the ground: their sigil writes itself while the ball is still being wound, and is blown apart. */
    private static void ground(MagicMesh m, float t) {
        float broken = clamp((t - BOOM) / 9);
        m.sigil(SIGN, 0, 0.06f, OZ, 0, 1, 0, 5, -t * 0.012f, 0.12f, clamp((t - 5) / 17), broken, alpha(SPARK_, 0.85f), alpha(ROYAL, 1));
        if (t > BOOM) {
            float u = (t - BOOM) / 20;
            if (u < 1) { m.sign(SOFT, true, 0, 0.05f, OZ, 0, 1, 0, 6.2f, 0, alpha(blend(SPARK_, ROYAL, u), 0.7f * (1 - u) * (1 - u))); for (int k = 0; k < 2; k++) shock(m, t, k, 0, 0.10f, OZ, 5.6f, (t - BOOM - 2.5f * k) / 13, k == 0 ? CYAN : SPARK_); }
        }
    }

    /** Swollen, it feels for the ground round it. */
    private static void reachOut(MagicMesh m, float t, float swell, float sink) {
        for (int k = 0; k < 5; k++) {
            float a = k * 1.257f + 0.4f + 0.35f * drift(t * 0.09f, k + 80), d = 2.4f + 1.5f * rnd(k, 81);
            arc(m, t, 20 + k, cos(a) * 1.0f * swell, OY - 0.7f * swell, OZ + sin(a) * swell, cos(a) * d, 0.08f, OZ + sin(a) * d, 0.55f, 0.55f, 0.055f, k % 2 == 0 ? SPARK_ : CYAN, clamp((t - 19.5f - 0.5f * k) / 1.5f) * (1 - sink), 13, 3);
        }
    }

    private static final int LEAF_ = 8;
    /** Ten narrow petals like those of a spider lily, spun out of lightning: a long one that arches far out and curls under, then a shorter one that stands up. Each unrolls from the heart; at the end its light runs out through the tip. */
    private static void flower(MagicMesh m, float t) {
        float u = t - BOOM, flash = clamp(1 - u / 4.5f), core = 1 - smooth((u - 12) / 16);
        m.sprite(SPARK, true, 0, HEART + 0.3f, OZ, 6 * flash * flash + 0.01f, 0, alpha(PALE, 0.8f * flash)); m.halo(0, HEART + 0.4f, OZ, 0, 1.6f + 2.5f * flash, alpha(SPARK_, 0.22f * core));
        for (int k = 0; k < 10; k++) {
            boolean far = k % 2 == 0; float born = u - 0.35f * (k % 4), open = back(born / 9), dry = smooth((u - 13 - 0.9f * (k * 3 % 10)) / 11);
            if (born <= 0 || dry >= 1) continue;
            float a = TAU * k / 10 + 0.2f + 0.10f * open, ca = cos(a), sa = sin(a), L = (far ? 6.4f : 4.3f) * ease(born / 5) / LEAF_, W = (far ? 0.88f : 0.74f) * open, d = 0.35f, h = HEART, sway = 0.06f * sin(t * 0.17f + k * 1.7f);
            for (int i = 0; i <= LEAF_; i++) {                                       // the middle line: it leaves steeply and bends over more and more
                float f = i / (float) LEAF_, up = mix(1.5f, (far ? 0.72f : 1.25f) - (far ? 0.35f * f + 2.9f * f * f * f : 2.9f * f * f), clamp(open)) + sway * f * 4;
                X[i] = d; Y[i] = Math.max(0.15f, h); d += cos(up) * L; h += sin(up) * L;
                float w = W * wide(f) * (1 + 0.16f * sin(f * 15 - t * 0.35f + k)), left = clamp((f - dry * 1.25f) * 5 + 1);
                int c = blend(blend(SPARK_, 0xFFC0407A, f * 2.6f), far ? ROYAL : 0xFF6A4CF0, f * 2.4f - 0.55f);
                for (int e = -1; e <= 1; e++) m.node(ca * X[i] - sa * w * e, Y[i] + (e == 0 ? 0 : 0.35f * w), OZ + sa * X[i] + ca * w * e, 0.5f + 0.30f * e, 0.5f, alpha(c, left * (e == 0 ? 0.80f : 0.95f) * smooth(f * 2.6f)));
                HALF[i] = w;
            }
            m.net(SOFT, true, 3);
            float on = clamp(born) * (1 - 0.5f * dry); int hue = far ? CYAN : SPARK_;
            for (int c = 0; c < 3; c++) {                                              // its threads: a bolt along the middle, and one that swings from edge to edge
                for (int i = 0, q = m.some(12, 6); i <= q; i++) {
                    float f = i / (float) q, at = Math.min(LEAF_ - 0.001f, f * LEAF_), g = at - (int) at; int n = (int) at;
                    float dd = curl(X, n, g), hh = curl(Y, n, g), w = mix(HALF[n], HALF[n + 1], g), side = c < 2 ? 0.25f * w * drift(f * 3.4f - t * 0.13f, k + 83) : 0.95f * w * sin(f * 8.5f - t * 0.22f + k), left = clamp((f - dry * 1.25f) * 5 + 1);
                    m.point(ca * dd - sa * side, hh + 0.35f * Math.abs(side) + 0.02f, OZ + sa * dd + ca * side, (c == 0 ? 0.085f : c == 1 ? 0.030f : 0.040f) * (1.15f - 0.8f * f), alpha(c == 1 ? WHITE : c == 0 ? hue : blend(hue, WHITE, 0.25f), on * left * (0.10f + 0.90f * smooth(f * 2.4f)) * (c == 2 ? 0.75f : 0.9f)));
                }
                m.ribbon(RIBBON, true, 3, -t * 0.07f);
            }
            if (far) { int n = LEAF_ - 2; float ox = ca * (X[n + 1] - X[n]), oy = Y[n + 1] - Y[n], oz = sa * (X[n + 1] - X[n]); twig(m, t, k + 3, ca * X[n], Y[n], OZ + sa * X[n], ox * 1.3f - sa * 0.6f, oy + 0.35f, oz * 1.3f + ca * 0.6f, 0.045f, hue, on * (1 - dry) * open); }      // the tip forks
        }
        for (int i = 0; i < 6; i++) {                                                  // its stamens: long threads that bow outwards, a spark at the end of each
            float a = i * 1.047f + 0.3f + 0.05f * u, g = ease(u / 9), high = (2.5f + 0.5f * rnd(i, 85)) * g, wide = (1.5f + 0.4f * rnd(i, 87)) * g, sway = 0.12f * sin(t * 0.2f + i);
            for (int q = 0; q <= 6; q++) { float f = q / 6f; m.point(cos(a) * wide * f * f, HEART + high * sin(1.65f * f) + sway * f, OZ + sin(a) * wide * f * f, 0.035f, alpha(blend(COPPER, PALE, f), core * (0.3f + 0.6f * f))); }
            m.ribbon(RIBBON, true, 1, -t * 0.06f);
            m.sprite(SPARK, true, cos(a) * wide, HEART + high * 0.997f + sway, OZ + sin(a) * wide, 0.28f, 0, alpha(i % 3 == 0 ? CYAN : PALE, core));
        }
        for (int k = 0; k < 4; k++) { float a = k * 1.571f + 0.5f, v = clamp((u - 2 - k * 0.6f) / 3) * clamp((20 - u) / 6), d = 3.2f + 1.5f * rnd(k, 86); arc(m, t, 60 + k, cos(a) * 0.5f, HEART, OZ + sin(a) * 0.5f, cos(a) * d, 0.06f, OZ + sin(a) * d, 0.5f, 0.45f, 0.045f, k % 2 == 0 ? CYAN : SPARK_, v, 10, 2); }
        spray(m, 5, m.some(12, 8), 0, HEART + 0.5f, OZ, 5.4f, 2.8f, u / 22, SPARK_);
    }
    /** The outline of a petal. */
    private static float wide(float f) { return (float) Math.pow(clamp(sin(PI * (float) Math.pow(clamp(f), 0.78))), 0.85) * (1 - 0.18f * f); }
    /** A point of the petal's middle line between two that were laid down, without a corner. */
    private static float curl(float[] p, int n, float g) {
        float a = p[Math.max(0, n - 1)], b = p[n], c = p[n + 1], d = p[Math.min(LEAF_, n + 2)];
        return b + 0.5f * g * (c - a + g * (2 * a - 5 * b + 4 * c - d + g * (3 * (b - c) + d - a)));
    }
    private static float back(float x) { x = clamp(x) - 1; return 1 + 2.4f * x * x * x + 1.4f * x * x; }

    /** A ring of smoke rolls out along the ground, lit from inside as long as the flower burns. */
    private static void smokeRing(MagicMesh m, float t) {
        float u = (t - BOOM - 1.5f) / 38;
        if (u <= 0 || u >= 1) return;
        float R = 0.8f + 4.1f * ease(u * 1.25f), tube = 0.28f + 0.52f * ease(u * 1.6f), roll = 6.5f * ease(u * 1.2f), lit = 1 - smooth((u - 0.15f) / 0.4f);
        for (int layer = 0; layer < 2; layer++) for (int i = 0, n = m.some(18, 11); i < n; i++) {
            float a = TAU * (i + 0.5f * layer) / n + 0.06f * drift(i, 91), b = roll + (i % 3) * 2.09f + layer * 1.05f, half = tube * (1.45f + 0.55f * rnd(i, 92 + layer)), y = 0.68f * half + tube * 0.62f * (1 + sin(b)) + 0.4f * u, d = R + tube * 0.62f * cos(b);
            float side = 0.5f + 0.5f * sin(b);
            m.sprite(CLOUD, false, cos(a) * d, y, OZ + sin(a) * d, half, i * 1.7f - roll * 0.4f, alpha(blend(blend(0xFF707BA6, 0xFF9DA9D0, side), SPARK_, 0.22f * lit * side), 0.56f * smooth(u * 9) * (1 - smooth((u - 0.45f - 0.2f * rnd(i, 93)) / 0.35f))));
        }
    }

    private static void nut(MagicMesh m, float t) {
        float u = t - 43, gone = clamp((t - 67) / 6);
        if (u <= 0 || gone >= 1) return;
        float y, a = 0;
        if (u < 9) y = OY * (1 - u * u / 81); else if (u < 17) { float q = (u - 9) / 8; y = 3.6f * q * (1 - q); } else if (u < 21) { float q = (u - 17) / 4; y = 0.7f * q * (1 - q); } else y = 0;
        float tip = u < 21 ? u * 0.55f : 0.0f, x = u < 9 ? 0 : 0.35f * clamp((u - 9) / 12);
        if (u >= 9 && u < 21) tip = (u - 9) / 12 * TAU;
        thing(m, SparkwrightModels.NUT, x, y + 0.25f * Math.abs(sin(tip)), OZ, sin(tip), cos(tip), 0, 0.4f + u * 0.1f * (1 - clamp((u - 21) / 3)), 1.35f, -9, 9, 1, gone, PALE, gone);
        for (int k = 0; k < 2; k++) { float w = (u - (k == 0 ? 9 : 17)) / 6; if (w > 0 && w < 1) { hoop(m, x, 0.06f, OZ, 0, 1, 0, 0.3f + 0.9f * ease(w), 0.05f, 0, 1, alpha(PALE, (1 - w) * (k == 0 ? 0.9f : 0.5f)), 14, RIBBON); spray(m, 7 + k, 5, x, 0.1f, OZ, 0.7f, 0.5f, w, SPARK_); } }
    }

    // ------------------------------------------------------------------ Test Discharge
    /** Light spins up round the vents of both gloves, a sigil stands in front of them, the switch is thrown: one thick living bolt down the lane, with side branches that feel along the ground. Then steam. */
    private static void discharge(MagicMesh m, float t) {
        if (t >= 28) return;
        final float BX = -0.03f, BY = 1.13f, BZ = 0.75f, END = 12.4f;
        float to = ease((t - 5.2f) / 2.2f), from = smooth((t - 12) / 7), on = clamp((t - 5.2f) * 2) * (1 - smooth((t - 14) / 7)), load = span(t, 0, 5, 6, 8.5f);
        m.sigil(SIGN, BX, BY + 0.1f, 1.35f, 0, 0, 1, 0.95f, t * 0.09f, 0.16f, clamp(t / 5), clamp((t - 8) / 8), alpha(SPARK_, 1), alpha(CYAN, 1));
        for (int s = -1; s <= 1; s += 2) for (int k = 0; k < 3; k++) {              // the rings at the vents: they slide forward along the glove as they charge, and leap into the bolt
            float u = clamp((t - k * 0.7f) / 5), z = mix(0.35f, 0.62f + 0.17f * k, smooth(u)) + 0.9f * smooth((t - 5.5f) / 2), x = s * 0.33f * (1 - 0.8f * smooth((t - 5.8f) / 1.6f));
            hoop(m, x, 1.36f, z, 0, 0, 1, 0.40f + 0.05f * sin(t * 0.9f + k * 2), 0.055f, s * t * (0.5f + 0.12f * k), 0.82f, alpha(k == 1 ? CYAN : SPARK_, load * u), 14, RIBBON);
        }
        m.light(BX, BY, BZ, 0.35f + 0.55f * load, SPARK_, load);
        if (on > 0.01f) {
            float z0 = mix(BZ, END, from), z1 = mix(BZ, END, to);
            for (int i = 0; i <= 8; i++) { float f = i / 8f; m.ring((z1 - z0) * f, (0.17f + 0.13f * f + 0.05f * sin(f * 11 - t * 1.1f)) * sin(PI * (0.12f + 0.80f * f)) * 1.35f, alpha(blend(SPARK_, ROYAL, f * 0.7f), on * 0.40f * clamp(f * 6) * clamp((1 - f) * 5))); }
            m.turned(STREAK, true, 0, BY + 0.05f, z0, 0, 0, 1, 9, 1, 3, -t * 0.22f, t * 0.05f, 1.2f, CORE);                      // the thick body, streaming away
            line(t, 1, BX, BY, BZ, 0, 1.15f, END, 0.12f, 0.27f, 26); glow(m, t, 26, from, to, 0.15f, SPARK_, on * 0.85f, 3);
            for (int k = 0; k < 9; k++) {                                          // the branches crawl along with it
                float f = frac(k / 9f + t * 0.016f); if (f < from || f > to || f < 0.08f) continue; int at = Math.min(25, (int) (f * 26)); float g = f * 26 - at;
                float a = k * 2.4f + 0.7f * drift(t * 0.12f, k + 105), l = 0.9f + 0.7f * rnd(k, 106); twig(m, t, k + 3, mix(X[at], X[at + 1], g), mix(Y[at], Y[at + 1], g), mix(Z[at], Z[at + 1], g), cos(a) * l, k % 3 == 0 ? -1.2f : sin(a) * l * 0.8f, 0.9f, 0.075f, k % 2 == 0 ? CYAN : SPARK_, on * sin(PI * clamp(f)) * 1.1f);
            }
            for (int k = 0; k < 2; k++) {                                          // two thinner ones that wind round it
                for (int i = 0; i <= 26; i++) { float f = i / 26f, a = f * 13 * (k == 0 ? 1 : -1) - t * 0.5f + k * 2.4f, r = 0.42f * sin(PI * clamp(f * 1.02f)) * (1 + 0.35f * drift(f * 6 + t * 0.2f, 101 + k)); X[i] = cos(a) * r; Y[i] = BY + 0.05f + sin(a) * r; Z[i] = mix(BZ, END, f); }
                glow(m, t, 26, from, to, 0.055f, k == 0 ? CYAN : COPPER, on * 0.9f, 2);
            }
            for (int i = 0; i <= 6; i++) { float f = i / 6f; m.point(0, 0.05f, mix(z0, z1, f), 0.95f * sin(PI * (0.1f + 0.8f * f)), alpha(SPARK_, 0.45f * on)); }
            m.blade(SOFT, true, 0, 0.5f, 1, 0, 0);
            if (to > 0.95f) { m.light(0, 1.15f, END, 0.9f, SPARK_, on); for (int k = 0; k < 4; k++) { float a = k * 1.57f + 0.5f + t * 0.06f; twig(m, t, 30 + k, 0, 1.15f, END - 0.2f, cos(a) * 1.2f, sin(a) * 1.0f, 0.5f, 0.07f, k % 2 == 0 ? PALE : ROYAL, on); } }
        }
        for (int s = -1; s <= 1; s += 2) for (int i = 0; i < 6; i++) {              // the vents blow off
            float u = (t - 11 - i * 1.3f) / 12, e = ease(u); puff(m, i + (s > 0 ? 7 : 0), s * (0.52f + 0.75f * e * (0.7f + 0.3f * rnd(i, 107))), 1.52f + 0.95f * e * e + 0.12f * i * u, 0.45f + 0.25f * rnd(i, 108) - 0.35f * u, 0.12f + 0.42f * e, u, 0.75f, STEAM);
        }
    }

    // ------------------------------------------------------------------ Twin Coils
    /** Two towers of coil screw themselves out of the ground; three times an arc climbs up between them, spreading as it rises, then both balls let go at once. */
    private static void coils(MagicMesh m, float t) {
        if (t >= 54) return;
        final float CZ = 8, W = 2.55f, S = 1.12f, TALL = 3.28f * S;
        float clap = t - 40, out = 1 - smooth((t - 46) / 7);
        m.hold(CZ);
        for (int s = -1; s <= 1; s += 2) {
            float up = ease((t - 1.5f - (s > 0 ? 1.2f : 0)) / 10), h = 3.6f * up * out;
            m.sigil(SIGN, s * W, 0.05f, CZ, 0, 1, 0, 1.25f, s * t * 0.06f, 0.05f, clamp(t / 6), clamp((t - 45) / 8), alpha(SPARK_, 0.95f), alpha(ROYAL, 1));
            float turn = -s * (9 * (1 - up) + 9 * (1 - out)) + s * 0.4f;
            if (h > 0.02f) thing(m, SparkwrightModels.COIL, s * W, (h - 3.6f) * S, CZ, 0, 1, 0, turn, S, 3.6f - h, 9, 1, 0, 0, 0);
            if (t < 14 || t > 44) for (int i = 0; i < 5; i++) { float u = (t < 14 ? t - 1 - i * 1.5f : t - 44 - i) / 9, a = i * 1.257f + s, e = ease(u); puff(m, i, s * W + cos(a) * (0.6f + 0.7f * e), 0.15f + 0.35f * e, CZ + sin(a) * (0.6f + 0.7f * e), 0.22f + 0.3f * e, u, 0.7f, 0xFF8E8276); }      // earth and dust at its foot
            float charge = up * out * (0.45f + 0.55f * span(t, 11, 14, 38, 44)); m.halo(s * W, TALL, CZ, 0.3f, 0.95f + 0.15f * sin(t * 0.8f + s) + 1.1f * span(t, 37, 40, 40.5f, 46), alpha(s < 0 ? SPARK_ : CYAN, 0.65f * charge));
            for (int k = 0; k < 2; k++) if (t > 9 && t < 45) { float a = k * 3.14f + t * 0.17f * s, on = clamp((t - 9) / 3) * clamp((45 - t) / 3); twig(m, t, 11 + k + s, s * W, TALL + 0.2f, CZ, cos(a) * 0.75f, 0.35f + 0.3f * sin(t * 0.2f + k), sin(a) * 0.75f, 0.045f, s < 0 ? SPARK_ : CYAN, on * 0.8f); }      // it leaks
        }
        for (int n = 0; n < 3; n++) {                                              // the ladder
            float u = (t - 13.4f - 8.6f * n) / 8.6f;
            if (u <= 0 || u >= 1) continue;
            float on = clamp(u * 9) * (1 - smooth((u - 0.82f) / 0.18f));
            for (int k = 0; k < 3; k++) {                                          // the arc and two older ones that still hang in the air under it
                float v = clamp(u - 0.10f * k), hgt = mix(0.75f, TALL, (float) Math.pow(v, 0.85)), in = W - 0.30f;
                arc(m, t, n * 5 + k, -in, hgt, CZ, in, hgt, CZ, 0.15f + 1.15f * v, 0.30f, k == 0 ? 0.085f : 0.045f, k == 0 ? n == 1 ? CYAN : SPARK_ : ROYAL, on * (k == 0 ? 1 : 0.75f - 0.2f * k) * (u > 0.1f * k ? 1 : 0), k == 0 ? 28 : 16, k == 0 ? 3 : 2);
                if (k == 0) for (int q = 0; q < 4; q++) { int at = 5 + q * 6; float a = q * 2.1f + n + t * 0.05f; twig(m, t, q + 20, X[at], Y[at], Z[at], cos(a) * 0.5f, q % 2 == 0 ? -hgt * 0.75f : 0.7f, sin(a) * 1.3f, 0.055f, q % 2 == 0 ? PALE : CYAN, on); }
            }
            if (u < 0.5f) { m.light(-W + 0.45f, mix(0.75f, TALL, u), CZ, 0.7f, SPARK_, on); m.light(W - 0.45f, mix(0.75f, TALL, u), CZ, 0.7f, CYAN, on); }
            shock(m, t, n, 0, 0.08f, CZ, 4, (t - 14 - 8.6f * n) / 10, n == 1 ? CYAN : SPARK_);
        }
        if (clap > -3 && clap < 12) {                                              // both at once: two fists of light meet in the middle and a flat round wave stands where they met
            float run = smooth((clap + 3) / 3.2f), hit = clap / 9, y = TALL + 0.35f;
            if (clap < 1.5f) for (int s = -1; s <= 1; s += 2) { float x = s * W * (1 - run); m.light(x, y, CZ, 0.8f, s < 0 ? SPARK_ : CYAN, clamp(clap + 3) * clamp(1 - clap) * (1 - 0.6f * run)); arc(m, t, 50 + s, s * W, TALL, CZ, x, y, CZ, 0.1f, 0.15f, 0.16f, s < 0 ? SPARK_ : CYAN, clamp(clap + 3), 10, 3); }
            if (hit > 0) {
                float left = 1 - hit; m.sprite(SPARK, true, 0, y, CZ, 1.9f * left * left, 0, alpha(PALE, 0.8f * left)); m.halo(0, y, CZ, 0, 1.9f * left + 0.2f, alpha(SPARK_, 0.35f * left));
                float down = clamp(clap * 1.5f) * (1 - smooth((clap - 3) / 4)); if (down > 0) { arc(m, t, 57, 0, y, CZ, 0, 0.08f, CZ, 0, 0.45f, 0.10f, SPARK_, down, 14, 3); for (int k = 0; k < 2; k++) twig(m, t, 31 + k, X[5 + 4 * k], Y[5 + 4 * k], Z[5 + 4 * k], k == 0 ? 1.2f : -1.2f, -0.8f, 0.3f, 0.06f, k == 0 ? CYAN : SPARK_, down); }      // and it goes down into the spot
                for (int k = 0; k < 2; k++) { float w = clamp(hit * 1.2f - 0.2f * k); if (w > 0 && w < 1) { hoop(m, 0, y, CZ, 1, 0.25f, k == 0 ? 0.9f : -0.9f, 3.0f * ease(w) * (1 - 0.3f * k), 0.34f * (1 - w) * clamp(w * 5), t * 0.1f, 1, alpha(k == 0 ? SPARK_ : ROYAL, 0.6f * (1 - w)), 26, SOFT); hoop(m, 0, y, CZ, 1, 0.25f, k == 0 ? 0.9f : -0.9f, 3.1f * ease(w) * (1 - 0.3f * k), 0.05f, -t * 0.1f, 1, alpha(WHITE, 1 - w), 26, RIBBON); } }
                shock(m, t, 7, 0, 0.08f, CZ, 4.4f, hit, PALE); spray(m, 3, m.some(18, 8), 0, y, CZ, 2.8f, 3.4f, hit, SPARK_);
            }
        }
        m.hold(-1);
    }

    // ------------------------------------------------------------------ Magnet Trick
    /** A horseshoe magnet as big as a door slides out of a sigil in the air. Its field becomes visible, nuts and nails fly up and stick to it. It is switched off: everything drops, the magnet too. */
    private static void magnet(MagicMesh m, float t) {
        if (t >= 50) return;
        final float CZ = 8, S = 1.4f, HANG = 2.75f, TOP = HANG + 2.55f * S, P = 0.88f * S, OFF = 35;
        float slide = ease((t - 3.5f) / 8), off = t - OFF, on = span(t, 11, 15, OFF - 0.5f, OFF + 1.5f), fall = off > 0 ? Math.min(HANG, 0.115f * off * off) : 0, gone = clamp((t - 43) / 6.5f), hum = on * 0.02f * sin(t * 2.6f);
        m.hold(CZ);
        m.sigil(SIGN, 0, TOP + 0.15f, CZ, 0, 1, 0, 2.1f, t * 0.05f, 0.18f, clamp(t / 7), clamp((t - 15) / 9), alpha(SPARK_, 1), alpha(ROYAL, 1));
        float base = mix(TOP, HANG, slide) - fall, lean = (1 - slide) * 0.22f + 0.05f * sin(t * 0.16f) * (off > 0 ? clamp(1 - off / 5) : 1), land = off > 4.9f ? 0.05f * sin((off - 4.9f) * 2) * clamp(1 - (off - 4.9f) / 4) : 0;
        if (t > 3.5f) thing(m, SparkwrightModels.MAGNET, hum, base, CZ, sin(lean + land), cos(lean + land), 0, 0, S, -9, off > 0 ? 9 : (TOP - base) / S, 1, 0.8f * gone, PALE, gone);
        if (on > 0.01f) {
            for (int s = -1; s <= 1; s += 2) m.halo(s * P, HANG - 0.1f, CZ, 0.4f, 1.0f + 0.1f * sin(t + s), alpha(s < 0 ? SPARK_ : ROYAL, 0.75f * on));
            for (int k = 0; k < 11; k++) {                                          // its field: threads of light from pole to pole, wide ones that comb the ground and tight ones between the poles
                float a = (k - 5) * 0.30f, deep = k % 2 == 0 ? 2.55f : 1.25f, wide = k % 2 == 0 ? 2.35f : 0.65f, grow = smooth((t - 11 - 0.35f * Math.abs(k - 5)) / 5), pull = 1 - 0.10f * frac(t * 0.09f + k * 0.37f);
                for (int c = 0; c < 2; c++) {
                    for (int i = 0; i <= 18; i++) { float f = i / 18f * grow, b = sin(PI * f), x = -cos(PI * f) * (P + wide * b * pull), y = HANG - deep * b * cos(a) * pull, z = sin(a) * (deep + 0.9f) * b * pull; m.point(x, Math.max(0.07f, y + 0.05f * drift(f * 6 - t * 0.2f, k + 120)), CZ + z, (c == 0 ? 0.085f : 0.028f) * (0.4f + 0.6f * b), alpha(c == 1 ? WHITE : blend(SPARK_, blend(ROYAL, CYAN, 0.35f), f * 1.6f - 0.3f), on * (c == 0 ? 0.8f : 0.65f))); }
                    m.ribbon(RIBBON, true, 3, -t * 0.09f);
                }
                float f = frac(t * 0.045f + k * 0.618f) * grow, b = sin(PI * f); m.sprite(SPARK, true, -cos(PI * f) * (P + wide * b * pull), Math.max(0.1f, HANG - deep * b * cos(a) * pull), CZ + sin(a) * (deep + 0.9f) * b * pull, 0.24f * b + 0.05f, 0, alpha(PALE, on));
            }
            for (int i = 0, n = m.some(26, 10); i < n; i++) {                        // and it pulls: dust and light run in over the ground and up
                float v = frac(t * 0.045f + rnd(i, 121)), a = i * 2.4f + 0.7f * v, r = 4.1f * (1 - v) + 0.7f, h = 0.08f + 2.2f * v * v * v, w = sin(PI * v) * on; m.streak(SPARK, true, cos(a) * r, h, CZ + sin(a) * r, -cos(a) * (0.4f + 0.5f * v), 0.7f * v * v, -sin(a) * (0.4f + 0.5f * v), 0.075f, alpha(SPARK_, 0.3f * w), alpha(i % 3 == 0 ? CYAN : PALE, w));
            }
            hoop(m, 0, 0.07f, CZ, 0, 1, 0, 4.05f - 0.35f * frac(t * 0.07f), 0.07f, 0, 1, alpha(SPARK_, on * 0.75f * (1 - frac(t * 0.07f))), 34, RIBBON);
        }
        for (int k = 0; k < 11; k++) {                                              // what lay about: six nuts, five nails
            boolean nail = k % 2 == 1; float a = k * 2.4f + 0.5f, r0 = 2.4f + 1.5f * rnd(k, 122), rise = clamp((t - 12.5f - 0.75f * k) / 8), e = rise * rise * (3 - 2 * rise), s = k % 4 < 2 ? -1 : 1, px = s * P + (rnd(k, 123) - 0.5f) * 0.55f, py = HANG - (nail ? 0.02f : 0.10f), pz = CZ + (rnd(k, 124) - 0.5f) * 0.6f, up, spin = k * 1.3f, x, y, z, lay;
            if (t < 6 || t < 12.5f + 0.75f * k && t < 9) continue;
            x = mix(cos(a) * r0, px, e); z = mix(CZ + sin(a) * r0, pz, e); y = mix(0.03f, py - (nail ? 0.75f : 0.2f) * 1.25f, rise * rise); lay = nail ? (1 - e) * 1.45f : 1.2f * sin(PI * rise); if (rise > 0 && rise < 1) spin += rise * 9; x += 0.7f * sin(PI * e) * cos(a + 1.5f);
            if (rise >= 1) { x += hum; }
            if (off > 0) { float d = off - 0.35f * rnd(k, 125), h = y; if (d > 0) { float hit = (float) Math.sqrt(h / 0.10f); y = d < hit ? h - 0.10f * d * d : 0.03f + 1.6f * Math.max(0, (d - hit) / 5 * (1 - (d - hit) / 5)); lay = nail ? 1.5f * clamp(d / hit) : 1.2f * sin(PI * clamp(d / hit)); x += s * 0.16f * d * clamp(6 / Math.max(6, d)); z += (rnd(k, 126) - 0.5f) * 0.16f * d; spin += d * 0.5f * clamp(1 - (d - hit) / 5); } }
            up = clamp((t - 6) / 3);
            thing(m, nail ? SparkwrightModels.NAIL : SparkwrightModels.NUT, x, y, z, sin(lay) * cos(a), cos(lay), sin(lay) * sin(a), spin, (nail ? 1.25f : 1.0f) * up, -9, 9, 1, 0.8f * gone, PALE, gone);
            if (rise > 0.04f && rise < 1) m.streak(RIBBON, true, x, y + 0.15f, z, (cos(a) * r0 - x) * 0.35f, -0.35f * y - 0.1f, (CZ + sin(a) * r0 - z) * 0.35f, 0.05f, alpha(CYAN, 0.8f), alpha(ROYAL, 0));
            float k1 = (t - 20.5f - 0.75f * k) / 4; if (k1 > 0 && k1 < 1) m.sprite(SPARK, true, px, py, pz, 0.7f * (1 - k1), 0, alpha(PALE, 1 - k1));      // clink
        }
        if (off > 4.6f) { float u = (off - 4.6f) / 10; shock(m, t, 3, 0, 0.08f, CZ, 3.2f, u * 1.2f, SPARK_); for (int i = 0; i < 12; i++) { float a = i * 0.524f, e = ease(u); puff(m, i, cos(a) * (1.0f + 1.7f * e), 0.2f + 0.3f * e, CZ + sin(a) * (0.6f + 1.7f * e), 0.3f + 0.45f * e, u, 0.75f, 0xFF9A9088); } }      // and down it comes
        m.hold(-1);
    }

    // ------------------------------------------------------------------ Loose Screws
    private static final float[] SHOWN = {-2.2f, 0, 7.5f, 0.4f, 0, 9, 2.6f, 0, 7, -0.6f, 0, 5.5f};

    /** Big brass screws leap out of the ball. Each turns along its own thread of light, bores into its foe and pops. */
    private static void screws(MagicMesh m, float t) {
        if (t >= 36) return;
        final float BX = -0.05f, BY = 1.07f, BZ = 0.62f; boolean own = m.places <= 0; int n = own ? 4 : Math.min(4, m.places);
        float load = span(t, 0, 3, 5, 9); m.light(BX, BY, BZ, 0.4f + 0.6f * load, SPARK_, load);
        m.sigil(SIGN, BX, BY, BZ + 0.55f, 0, 0, 1, 0.9f, -t * 0.12f, 0.10f, clamp(t / 4), clamp((t - 7) / 7), alpha(SPARK_, 1), alpha(CYAN, 1));
        for (int k = 0; k < n; k++) {
            float gx = own ? SHOWN[k * 3] : m.place[k * 3], gy = (own ? 0 : m.place[k * 3 + 1]) + 1.15f, gz = own ? SHOWN[k * 3 + 2] : m.place[k * 3 + 2], go = 3 + 0.7f * k, u = (t - go) / (11 - go + 0.2f * k), a = (k - (n - 1) / 2f) * 0.9f + 0.35f, cx = BX + sin(a) * 2.6f, cy = BY + 0.9f + 0.7f * rnd(k, 131), cz = BZ + 1.2f + cos(a) * 1.8f;
            if (u <= 0) continue;
            float f = clamp(u), x = bez(BX, cx, gx, f), y = bez(BY, cy, gy, f), z = bez(BZ, cz, gz, f), dx = bez1(BX, cx, gx, f), dy = bez1(BY, cy, gy, f), dz = bez1(BZ, cz, gz, f), l = Math.max(0.01f, (float) Math.sqrt(dx * dx + dy * dy + dz * dz)), bore = t - 11 - 0.2f * k, pop = t - 21 - 0.8f * k, size = 0.95f * smooth(u * 4);
            dx /= l; dy /= l; dz /= l;
            float on = 1 - smooth((t - 14 - k) / 8);
            for (int c = 0; c < 2 && on > 0.02f; c++) {                              // the thread it runs on: one plain line, and one that winds round it like the turns of the screw
                for (int i = 0, q = c == 0 ? 14 : 46; i <= q; i++) {
                    float g = f * i / q, w = c == 0 ? 0 : 0.17f * clamp(g * 8) * clamp((f - g) * 14 + (bore > 0 ? 1 : 0)), b = g * 22, ex = bez1(BX, cx, gx, g), ey = bez1(BY, cy, gy, g), ez = bez1(BZ, cz, gz, g); across(ex, ey, ez, b);
                    m.point(bez(BX, cx, gx, g) + sx * w, bez(BY, cy, gy, g) + sy * w, bez(BZ, cz, gz, g) + sz * w, c == 0 ? 0.03f : 0.06f, alpha(c == 0 ? COPPER : k % 2 == 0 ? SPARK_ : CYAN, on * clamp((float) i / q * 1.6f - smooth((t - 12) / 9) * 1.6f + 0.25f)));
                }
                m.ribbon(RIBBON, true, 5, -t * 0.1f);
            }
            if (pop < 0) {
                float in = clamp(bore / 9) * 0.55f - 0.25f; thing(m, SparkwrightModels.SCREW, x + dx * in, y + dy * in, z + dz * in, -dx, -dy, -dz, -t * (bore > 0 ? 1.5f : 0.9f), size * (1 + 0.05f * clamp(bore) * sin(t * 3)), -9, 9, 1, 0.55f * smooth((pop + 5) / 5), SPARK_, 0);
                m.halo(x - dx * 0.4f, y - dy * 0.4f, z - dz * 0.4f, 0.2f, 0.75f * size, alpha(SPARK_, 0.45f));
            }
            if (bore > 0 && pop < 0) {                                              // boring: sparks fly back in a whirl, a little ring of light turns round the hole
                for (int i = 0, q = m.some(12, 6); i < q; i++) { float v = frac(t * 0.16f + i * 0.618f), b = i * 2.4f + t * 0.5f, r = 0.10f + 0.75f * v; across(dx, dy, dz, b); m.streak(SPARK, true, x + sx * r - dx * 0.9f * v, y + sy * r - dy * 0.9f * v - 0.5f * v * v, z + sz * r - dz * 0.9f * v, sx * 0.22f, sy * 0.22f - 0.15f * v, sz * 0.22f, 0.07f, alpha(SPARK_, 1 - v), alpha(WHITE, 1 - v)); }
                hoop(m, x - dx * 0.1f, y - dy * 0.1f, z - dz * 0.1f, dx, dy, dz, 0.42f + 0.06f * sin(t * 1.7f), 0.07f, -t * 0.7f, 0.8f, alpha(CYAN, clamp(bore)), 12, RIBBON);
            }
            if (pop > 0 && pop < 10) {                                              // pop
                float v = pop / 10, left = 1 - v; m.sprite(SPARK, true, x, y, z, 1.6f * left * left * left, 0, alpha(PALE, left)); m.halo(x, y, z, 0, 1.1f * left + 0.1f, alpha(SPARK_, 0.7f * left)); hoop(m, x, y, z, dx, dy + 0.3f, dz, 1.35f * ease(v), 0.10f * left + 0.02f, t * 0.1f, 1, alpha(k % 2 == 0 ? CYAN : PALE, left), 16, RIBBON);
                for (int i = 0; i < 4; i++) { float b = i * 1.57f + k, d = 0.9f * ease(v); twig(m, t, i + k * 4, x + cos(b) * d * 0.4f, y + sin(b) * d * 0.4f, z, cos(b) * d, sin(b) * d, 0.3f * sin(b * 2), 0.05f, i % 2 == 0 ? SPARK_ : CYAN, left); }
                spray(m, k + 9, 6, x, y, z, 1.3f, 0.8f, v, SPARK_); puff(m, k, x, y + 0.5f * v, z, 0.25f + 0.45f * ease(v), v, 0.55f, SMOG);
            }
        }
    }
    private static float bez(float a, float b, float c, float f) { float g = 1 - f; return a * g * g + 2 * b * f * g + c * f * f; }
    private static float bez1(float a, float b, float c, float f) { return 2 * (1 - f) * (b - a) + 2 * f * (c - b); }

    // ------------------------------------------------------------------ Short Circuit
    /** Palms down. A wiring plan of glowing copper draws itself outward over the ground with a glass fuse at the end of every line; the current runs out, meets, and all the fuses blow. */
    private static void circuit(MagicMesh m, float t) {
        if (t >= 40) return;
        float out = smooth((t - 17) / 13), hot = span(t, 10, 12, 13, 22);
        m.sigil(SIGN, 0, 0.05f, 0, 0, 1, 0, 1.25f, 0, 0.03f, clamp(t / 6), clamp((t - 14) / 12), alpha(SPARK_, 1), alpha(CYAN, 1));
        for (int k = 0; k < 8; k++) {
            float a = TAU * k / 8 + 0.39f, way = k % 2 == 0 ? 0.26f : -0.26f, pen = clamp((t - 1.5f - 0.3f * (k % 3)) / 6.5f), end = 3.75f, b = a + way * 0.55f;
            for (int c = 0; c < 2 && pen > 0; c++) {                               // the line: straight out, a rounded bend to the side, straight on
                for (int i = 0; i <= 11; i++) { float r = trace(i, pen, end), g = a + way * bend(r); lay(i, cos(g) * r, sin(g) * r, c == 0 ? 0.26f : c == 1 ? 0.085f : 0.03f, alpha(c == 0 ? SPARK_ : c == 1 ? blend(COPPER, SPARK_, hot) : blend(PALE, WHITE, hot), clamp(1 - out * 1.7f + 0.7f * (r - 1.05f) / 2.7f) * (c == 0 ? 0.25f + 0.35f * hot : 1))); }
                flat(m, 11, 0.06f + 0.012f * c, c == 0 ? SOFT : RIBBON, c == 0 ? 0 : 3, c == 0 ? 0.5f : -t * 0.03f);
            }
            for (int c = 0; c < 2; c++) {                                          // the lines that tie them together: a bow at two radii, open here and there like a real plan
                float r = c == 0 ? 1.85f : 2.85f, p = clamp((t - (c == 0 ? 4 : 6.5f)) / 4), g0 = a + way * bend(r); if ((k + c * 3) % 4 == 3 || p <= 0) continue;
                float g1 = TAU * (k + 1) / 8 + 0.39f - way * bend(r);
                for (int i = 0; i <= 6; i++) { float g = mix(g0, g1, i / 6f * p); lay(i, cos(g) * r, sin(g) * r, 0.065f, alpha(blend(COPPER, SPARK_, hot), 1 - out)); }
                flat(m, 6, 0.065f, RIBBON, 1.5f, t * 0.03f);
                m.sprite(SOFT, true, cos(g0) * r, 0.09f, sin(g0) * r, 0.26f, 0, alpha(CYAN, 0.8f * clamp(p * 3) * (1 - out)));
            }
            for (int q = 0; q < 2; q++) { float f = clamp((t - 4.5f - 3.2f * q - 0.3f * (k % 3)) / 4.2f), r = mix(1.05f, end, f), g = a + way * bend(r); if (f > 0 && f < 1) { m.sprite(SPARK, true, cos(g) * r, 0.14f, sin(g) * r, 0.55f, 0, alpha(WHITE, 1)); m.sprite(SOFT, true, cos(g) * r, 0.12f, sin(g) * r, 0.5f, 0, alpha(CYAN, 0.8f)); } }      // the lights that run along it
            // the node: a ring, and the fuse in it
            float gk = a + way * bend(end), x = cos(gk) * (end + 0.24f), z = sin(gk) * (end + 0.24f), up = ease((t - 7.7f - 0.3f * (k % 3)) / 3), bang = t - 12 - 0.55f * (k * 3 % 8), v = bang / 24;
            hoop(m, x, 0.07f, z, 0, 1, 0, 0.34f, 0.05f, 0, clamp((t - 7) / 2), alpha(blend(COPPER, SPARK_, hot), 1 - out), 13, RIBBON);
            if (up > 0) thing(m, SparkwrightModels.FUSE, x, -0.95f * (1 - up), z, 0, 1, 0, k, 1.45f, bang > 0 ? 0 : 0.64f * (1 - up), bang > 0 ? 0.15f : 9, 1, 0.6f * smooth((t - 9.5f) / 3), PALE, clamp((t - 30) / 8));
            if (bang > 0) { m.sign(SOFT, false, x, 0.17f, z, 0, 1, 0, 0.42f, 0, alpha(NIGHT, clamp((38 - t) / 6))); m.sign(SOFT, true, x, 0.18f, z, 0, 1, 0, 0.30f, 0, alpha(SPARK_, clamp(1 - bang / 16))); }      // burnt out, still glowing inside
            if (bang <= 0) m.halo(x, 0.5f, z, 0.1f, 0.5f + 0.35f * smooth((t - 9) / 3), alpha(SPARK_, up * (0.3f + 0.5f * smooth((t - 9) / 3))));
            if (bang > 0 && bang < 7) { float w = 1 - bang / 7; m.sprite(SPARK, true, x, 0.55f, z, 2.0f * w * w, 0, alpha(WHITE, w)); m.halo(x, 0.55f, z, 0, 1.0f * w + 0.1f, alpha(SPARK_, 0.8f * w)); }
            spray(m, k, 5, x, 0.5f, z, 1.0f, 1.2f, bang / 13, SPARK_);
            for (int i = 0; i < 4; i++) { float w = clamp(v * 1.15f - 0.035f * i), e = ease(w), c = i * 1.257f + k + v * 1.5f, d = (i == 0 ? 0 : 0.10f + 0.30f * e); puff(m, i + k, x + cos(c) * d + 0.2f * e * cos(gk), 0.45f + 1.35f * e - (i == 0 ? 0 : 0.16f), z + sin(c) * d + 0.2f * e * sin(gk), 0.16f + (i == 0 ? 0.42f : 0.30f) * e, w, 0.95f, i == 0 ? 0xFFBFD2FF : i % 2 == 0 ? 0xFF86A4EC : 0xFF6482D0); }      // a puff of blue smoke
            float jump = span(t, 11.5f, 12.5f, 15, 20); if (jump > 0.02f) { float g2 = TAU * (k + 1) / 8 + 0.39f - way * bend(end), r2 = end + 0.24f; arc(m, t, 70 + k, x, 0.5f, z, cos(g2) * r2, 0.5f, sin(g2) * r2, 0.35f, 0.22f, 0.035f, k % 2 == 0 ? CYAN : SPARK_, jump, 6, 2); }      // from fuse to fuse
        }
        if (t > 11.5f) { float u = (t - 11.5f) / 10; if (u < 1) m.sign(SOFT, true, 0, 0.05f, 0, 0, 1, 0, 4.8f, 0, alpha(SPARK_, 0.6f * (1 - u) * (1 - u))); shock(m, t, 5, 0, 0.12f, 0, 4.4f, u, CYAN); }
    }
    /** How far to the side a line of the plan has gone at a radius: 0, then a rounded bend, then 1. */
    private static float bend(float r) { return smooth((r - 1.92f) / 0.86f); }
    /** Where the i-th of the twelve points of such a line lies: most of them in the bend, so that it is round. */
    private static float trace(int i, float pen, float end) { return Math.min(1.05f + (end - 1.05f) * pen, i == 0 ? 1.05f : i == 11 ? end : 1.92f + 0.86f * (i - 1) / 9f); }
    private static final float[] HALF = new float[N];
    private static final int[] HUE = new int[N];
    private static void lay(int i, float x, float z, float half, int argb) { X[i] = x; Z[i] = z; HALF[i] = half; HUE[i] = argb; }
    /** A band lying flat on the ground through the n + 1 points laid down, however it turns. */
    private static void flat(MagicMesh m, int n, float y, int tex, float repeat, float scroll) {
        for (int i = 0; i <= n; i++) {
            int a = Math.max(0, i - 1), b = Math.min(n, i + 1); float dx = X[b] - X[a], dz = Z[b] - Z[a], k = HALF[i] / Math.max(1e-5f, (float) Math.sqrt(dx * dx + dz * dz)), v = scroll + repeat * i / n;
            m.node(X[i] - dz * k, y, Z[i] + dx * k, 0, v, HUE[i]); m.node(X[i] + dz * k, y, Z[i] - dx * k, 1, v, HUE[i]);
        }
        m.net(tex, true, 2);
    }

    // ------------------------------------------------------------------ Spring Boots
    /** A steel spring is pressed flat under the boots and lets go. It stays behind and rocks; where they flew, its turns hang in the air as loops of light. */
    private static void boots(MagicMesh m, float t) {
        if (t >= 28) return;
        float press = smooth(t / 5.2f), free = clamp((t - 6) / 2.2f), way = 7 * ease((t - 6) / 9), on = ease(t / 2.5f), wob = t > 8 ? 0.30f * sin((t - 8) * 1.25f) * (float) Math.exp(-(t - 8) * 0.22f) : 0, tall = clamp(mix(mix(0.55f, 0, press), 1, back(free)) + wob), gone = clamp((t - 17) / 7);
        spring(m, 0, 0.02f, -way, tall, 0.42f * smooth((t - 6) / 4), on, gone);
        if (t < 9) { float f = 1 - smooth((t - 6) / 3); m.sigil(SIGN, 0, 0.05f, -way, 0, 1, 0, 1.2f, t * 0.15f, 0.04f, clamp(t / 4), clamp((t - 6) / 4), alpha(SPARK_, 1), alpha(CYAN, 1)); for (int k = 0; k < 6; k++) { float a = k * 1.047f + t * 0.3f; twig(m, t, k, cos(a) * 0.5f, 0.12f, sin(a) * 0.5f - way, cos(a) * 0.5f, 0.35f, sin(a) * 0.5f, 0.04f, k % 2 == 0 ? CYAN : SPARK_, press * f); } }
        if (t <= 6) return;
        shock(m, t, 2, 0, 0.08f, -way, 2.4f, (t - 6) / 9, SPARK_);
        for (int i = 0; i < 8; i++) { float a = i * 0.785f, u = (t - 6 - 0.2f * i) / 11, e = ease(u); puff(m, i, cos(a) * (0.4f + 1.1f * e), 0.15f + 0.25f * e, -way + sin(a) * (0.4f + 1.1f * e) - 0.4f * e, 0.2f + 0.4f * e, u, 0.65f, 0xFF9A9088); }
        float fade = smooth((t - 12) / 14), len = way - 0.25f;                          // the loops: the same five turns, pulled out along the way
        if (len > 0.2f) for (int c = 0; c < 3; c++) {
            for (int part = 0; part < 2; part++) {
                for (int i = 0; i <= 40; i++) {
                    float f = (i / 40f + part) / 2, a = f * TAU * 5 - 1.57f + 0.02f * t, r = (0.42f + 0.35f * sin(PI * clamp(f * 1.05f)) + 0.35f * fade * f) * clamp((1 - f) * 9 + 0.35f), y = 0.35f + 0.75f * smooth(f * 1.7f) + 0.35f * sin(PI * f);
                    m.point(cos(a) * r, Math.max(0.08f, y + sin(a) * r), -way + 0.15f + len * f, c == 0 ? 0.20f : c == 1 ? 0.085f : 0.03f, alpha(c == 2 ? WHITE : blend(ROYAL, SPARK_, f * 1.5f), clamp((f + 0.35f) * 1.5f - fade * 1.9f) * clamp((t - 6) * 1.2f) * (c == 0 ? 0.35f : 0.95f)));
                }
                m.ribbon(c == 0 ? SOFT : RIBBON, true, c == 0 ? 0 : 5, c == 0 ? 0.5f : -t * 0.08f);
            }
        }
        float dash = span(t, 6, 7.5f, 13, 19);
        for (int k = 0; k < 8; k++) { float a = k * 0.785f + 0.3f, r = 0.55f + 0.35f * rnd(k, 141), z = 0.9f - 2.2f * frac(t * 0.13f + k * 0.4f); m.streak(STREAK, true, cos(a) * r, 1 + sin(a) * r * 0.9f, z, 0, 0, -1.3f, 0.05f, alpha(PALE, 0.9f * dash), alpha(SPARK_, 0)); }
        for (int s = -1; s <= 1; s += 2) { m.light(s * 0.13f, 0.45f, -0.25f, 0.45f, CYAN, dash); for (int k = 0; k < 2; k++) twig(m, t, k * 3 + s, s * 0.13f, 0.45f, -0.25f, s * 0.35f, 0.1f + 0.3f * k, -0.7f, 0.04f, k == 0 ? CYAN : SPARK_, dash); }
    }

    /** The spring between pressed flat (0) and let go (1): the two states of the one mesh, mixed corner by corner into a third. */
    private static void spring(MagicMesh m, float x, float y, float z, float tall, float lean, float scale, float gone) {
        if (gone >= 1 || scale <= 0.01f) return;
        for (int i = 0; i < SparkwrightModels.SPRING.at.length; i++) SparkwrightModels.SPRING.at[i] = mix(SparkwrightModels.SPRING_FLAT.at[i], SparkwrightModels.SPRING_LONG.at[i], tall);
        thing(m, SparkwrightModels.SPRING, x, y, z, 0, cos(lean), -sin(lean), 0.4f, scale, -9, 9, 1, 0.8f * gone, PALE, gone);
    }
}
