package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * The seven attacks of the Sparkwright Apprentice: a workshop that throws lightning. The lightning is that of the Lightning grimoire (client.flow.FlowSolids.arc, LightningFlow.ball) in amber and cyan ({@link #arc}, {@link #ball}); the things
 * in it (coils, magnet, screws, fuses, gauges, spring, hatch) are the Blender models of {@link SparkwrightModels}. {@link SparkwrightHands} says where both gauntlets are. Only the Overcharged Orb opens with a sigil. The baked files hold only the poses.
 */
final class SparkwrightMoves {
    private static final int WHITE = 0xFFFFF8EC, PALE = 0xFFFFE0A8, SPARK_ = 0xFFFF9A3C, COPPER = 0xFFD8662C, EMBER = 0xFFA83A18, ROYAL = 0xFF2F55E8, CYAN = 0xFF6FE4FF, NIGHT = 0xFF080A1E, SMOG = 0xFF5A6286, RUST = 0xFFB23C08, AMBER = 0xFFFFA436, COLD = 0xFF0E48C8, STEAM = 0xFFC9D2E6, RED = 0xFFFF3A2A;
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
    /** A soft wandering, -1..1: two slow waves. */
    private static float drift(float x, int salt) { return 0.60f * sin(x * 1.7f + salt * 1.7f) + 0.40f * sin(x * 2.9f + salt * 2.6f + 1); }
    /** Two directions at right angles to one: {@link #sx} and {@link #qx}, the first turned by {@code a} round it. */
    private static void across(float x, float y, float z, float a) {
        float l = Math.max(1e-5f, (float) Math.sqrt(x * x + y * y + z * z)); x /= l; y /= l; z /= l;
        float ax = z, ay = 0, az = -x; if (Math.abs(y) > 0.95f) { ax = 1; ay = -x / y; az = 0; }
        l = (float) Math.sqrt(ax * ax + ay * ay + az * az); ax /= l; ay /= l; az /= l;
        float bx = y * az - z * ay, by = z * ax - x * az, bz = x * ay - y * ax, c = cos(a), s = sin(a);
        sx = ax * c + bx * s; sy = ay * c + by * s; sz = az * c + bz * s; qx = bx * c - ax * s; qy = by * c - ay * s; qz = bz * c - az * s;
    }

    /** Lays a bolt into the scratch: from a to b, bent by {@code bow} upwards, with new corners from {@code seed}. */
    private static void bends(int seed, float ax, float ay, float az, float bx, float by, float bz, float bow, float wild, int n) {
        across(bx - ax, by - ay, bz - az, 0);
        for (int i = 0; i <= n; i++) {
            float f = i / (float) n, k = wild * (float) Math.sqrt(Math.max(0, 4 * f * (1 - f))) * 2, u = (rnd(i, seed) - 0.5f) * k, v = (rnd(i, seed + 7) - 0.5f) * k;
            X[i] = mix(ax, bx, f) + sx * u + qx * v; Y[i] = Math.max(0.05f, mix(ay, by, f) + sy * u + qy * v + bow * 4 * f * (1 - f)); Z[i] = mix(az, bz, f) + sz * u + qz * v;
        }
    }

    /**
     * Draws the bolt in the scratch, the part from {@code from} to {@code to}, as the Lightning grimoire does: a dark sleeve that keeps its colour by day, a wide glow, a body and a white heart. {@code layers} 4 all, 3 without the wide glow, 2 only body
     * and heart. {@code thin} 0..1 = how much it runs out towards its end.
     */
    private static void strike(MagicMesh m, int n, float from, float to, float half, float thin, int seed, int layers, int hue, float on) {
        if (on <= 0.03f || to - from < 0.02f) return;
        boolean cold = hue == CYAN || hue == ROYAL; int deep = cold ? COLD : RUST, glow = cold ? CYAN : AMBER, p = m.some(n, 3);
        float ex = X[n / 2] - m.eye(0), ey = Y[n / 2] - m.eye(1), ez = Z[n / 2] - m.eye(2), dx = X[n] - X[0], dy = Y[n] - Y[0], dz = Z[n] - Z[0], side = 1 - 0.75f * smooth((Math.abs(ex * dx + ey * dy + ez * dz) / Math.max(1e-4f, len(ex, ey, ez) * len(dx, dy, dz)) - 0.7f) / 0.28f);   // seen along its length every glow would lie on the next
        for (int o = 0; o < 4; o++) {
            if (o == 1 && layers < 4 || o == 0 && layers < 3) continue;
            if (o == 1) { haze(m, n, from, to, half * 8 * side, thin, alpha(glow, on * 0.30f * side)); continue; }
            for (int i = 0; i <= p; i++) {
                float e = i / (float) p, f = mix(from, to, e) * n; int a = Math.min(n - 1, (int) f); float g = f - a, x = mix(X[a], X[a + 1], g), y = mix(Y[a], Y[a + 1], g), z = mix(Z[a], Z[a + 1], g), near = smooth(len(x - m.eye(0), y - m.eye(1), z - m.eye(2)) / 2.4f);
                m.point(x, y, z, near * half * (o == 0 ? 2.5f : o == 2 ? 1.5f : 0.75f) * (i == 0 ? 0.35f : 0.75f + 0.5f * rnd(i, seed + 3)) * (1 - thin * e), alpha(o == 0 ? deep : o == 3 ? WHITE : glow, on * smooth(near * 6) * (o == 0 ? 0.75f : 0.85f + 0.15f * side) * (1 - 0.5f * thin * e)));
            }
            m.ribbon(o == 0 ? SOFT : RIBBON, o != 0, o == 0 ? 0 : 1.5f, 0.5f);
        }
    }
    /** The wide glow round a bolt. It follows the mean of the corners: a band this wide bent at every one of them would fold over itself and show as shards. */
    private static void haze(MagicMesh m, int n, float from, float to, float half, float thin, int c) {
        for (int i = 0, p = Math.max(3, m.some(n / 3, 3)); i <= p; i++) {
            float e = i / (float) p, x = 0, y = 0, z = 0;
            for (int k = -2; k <= 2; k++) { float f = Math.max(from, Math.min(to, mix(from, to, e) + k * 0.6f / p * (to - from))) * n, g; int a = Math.min(n - 1, (int) f); g = f - a; x += 0.2f * mix(X[a], X[a + 1], g); y += 0.2f * mix(Y[a], Y[a + 1], g); z += 0.2f * mix(Z[a], Z[a + 1], g); }
            float near = smooth(len(x - m.eye(0), y - m.eye(1), z - m.eye(2)) / 2.4f), end = smooth(Math.min(e, 1 - e) * p * 0.8f + 0.25f);
            m.point(x, y, z, near * half * (1 - thin * e) * (0.5f + 0.5f * end), alpha(c, (c >>> 24) / 255f * near * end * (1 - 0.5f * thin * e)));
        }
        m.ribbon(SOFT, true, 0, 0.5f);
    }
    private static float len(float x, float y, float z) { return (float) Math.sqrt(x * x + y * y + z * z); }
    /** 0..1: what hangs right before the eyes of the one who casts fades out, so it does not blind him. */
    private static float near(MagicMesh m, float x, float y, float z) { return smooth((len(x - m.eye(0), y - m.eye(1), z - m.eye(2)) - 0.6f) / 1.5f); }
    /** Its corners change every two ticks. */
    private static int roll(float t) { return (int) (t / 2); }

    private static void arc(MagicMesh m, float t, int seed, float ax, float ay, float az, float bx, float by, float bz, float bow, float wild, float half, int hue, float on, int n, int layers) { arc(m, t, seed, ax, ay, az, bx, by, bz, bow, wild, half, hue, on, n, layers, 1); }
    private static void arc(MagicMesh m, float t, int seed, float ax, float ay, float az, float bx, float by, float bz, float bow, float wild, float half, int hue, float on, int n, int layers, float upTo) {
        if (on <= 0.03f || upTo <= 0.02f) return;
        seed = seed * 13 + roll(t) * 31; bends(seed, ax, ay, az, bx, by, bz, bow, wild, n); strike(m, n, 0, Math.min(1, upTo), half, 0, seed, layers, hue, on);
    }

    /** A side branch: it leaves along a direction and runs out to nothing. It does not touch the bends of the bolt it leaves. */
    private static void twig(MagicMesh m, float t, int seed, float x, float y, float z, float dx, float dy, float dz, float half, int hue, float on) {
        if (on <= 0.03f) return;
        System.arraycopy(X, 0, KX, 0, N); System.arraycopy(Y, 0, KY, 0, N); System.arraycopy(Z, 0, KZ, 0, N);
        seed = seed * 17 + roll(t) * 29; float l = len(dx, dy, dz); bends(seed, x, y, z, x + dx, y + dy, z + dz, 0, 0.24f * l, 4); strike(m, 4, 0, 1, half, 0.8f, seed, 3, hue, on);
        System.arraycopy(KX, 0, X, 0, N); System.arraycopy(KY, 0, Y, 0, N); System.arraycopy(KZ, 0, Z, 0, N);
    }
    private static final float[] KX = new float[N], KY = new float[N], KZ = new float[N];

    /** The current runs off over the ground, in {@code n} bolts that stay on the ground; {@code u} 0..1. */
    private static void ground(MagicMesh m, float t, int seed, int n, float x, float z, float r, float u, int hue) {
        if (u <= 0 || u >= 1) return;
        n = m.some(n, 4); float go = ease(u * 1.6f), from = smooth((u - 0.35f) / 0.65f);
        for (int i = 0; i < n; i++) {
            float a = TAU * (i + 0.7f * rnd(i, seed)) / n, d = r * (0.65f + 0.45f * rnd(i, seed + 1)); int s = seed * 7 + i * 5 + roll(t) * 23;
            bends(s, x + cos(a) * 0.25f, 0.08f, z + sin(a) * 0.25f, x + cos(a) * d, 0.08f, z + sin(a) * d, 0, 0.13f * d, 6); strike(m, 6, 0.95f * from, go, 0.040f, 0.6f, s, 3, i % 3 == 1 ? hue == CYAN ? SPARK_ : CYAN : hue, 1 - u * u);
        }
        m.sign(SOFT, true, x, 0.05f, z, 0, 1, 0, r * (0.5f + 0.5f * go), 0, alpha(hue, 0.35f * (1 - u) * (1 - u)));
    }

    /** The ball of the Lightning grimoire in the colours of the gloves: a white heart in an amber shell, arcs jumping over it. */
    private static void ball(MagicMesh m, float t, float x, float y, float z, float r, int seed, int arcs, float on) {
        if (r < 0.02f || on < 0.03f) return;
        m.halo(x, y, z, 0.2f, 2.6f * r, alpha(SPARK_, 0.55f * on)); m.orb(SOFT, false, x, y, z, r, 0, alpha(RUST, 0.85f * on), EVEN, 8); m.orb(FLAME, true, x, y, z, r * 1.02f, t * 0.1f, alpha(AMBER, on), RIM, 8); m.sprite(SOFT, true, x, y, z, r * 0.85f, 0, alpha(PALE, 0.9f * on));
        for (int i = 0; i < arcs; i++) { int q = roll(t); float a = rnd(i + q * 7, seed) * TAU, b = a + 1.2f + rnd(i + q * 5, seed + 1), u = rnd(i + q * 3, seed + 2) * 1.6f - 0.8f, w = (float) Math.sqrt(1 - u * u) * r * 1.05f; arc(m, t, seed + i, x + cos(a) * w, y + u * r, z + sin(a) * w, x + cos(b) * r * 1.5f, y + u * 0.5f * r, z + sin(b) * r * 1.5f, 0, 0.30f * r, 0.045f * r + 0.004f, i % 2 == 0 ? CYAN : SPARK_, on, 4, 3); }
    }

    // ------------------------------------------------------------------ the gauntlets
    private static final float[] H = new float[24];
    private static float gx, gy, gz;
    /** Where both gauntlets are now. */
    private static void hands(float[] at, float t) { int n = at.length / 24 - 1, i = Math.max(0, Math.min(n - 1, (int) t)); float f = clamp(t - i); for (int k = 0; k < 24; k++) H[k] = mix(at[i * 24 + k], at[i * 24 + 24 + k], f); }
    /** A place on a gauntlet (0 right, 1 left) in blocks / 32: x across the fingers, y to their tips (12), z out of the palm; the back of the hand is at -6. */
    private static void glove(int s, float x, float y, float z) { int o = s * 12; x /= 32; y /= 32; z /= 32; gx = H[o] + H[o + 3] * x + H[o + 6] * y + H[o + 9] * z; gy = H[o + 1] + H[o + 4] * x + H[o + 7] * y + H[o + 10] * z; gz = H[o + 2] + H[o + 5] * x + H[o + 8] * y + H[o + 11] * z; }
    /** The middle between the palms, where the ball hangs. */
    private static void between() { glove(0, 0, 0.33f, 13.57f); float x = gx, y = gy, z = gz; glove(1, 0, 1.6f, 13.81f); gx = (gx + x) / 2; gy = (gy + y) / 2; gz = (gz + z) / 2; }
    private static final float[] TIP = {5.8f, 13.3f, 5.7f, 1.95f, 13.9f, 6.9f, -1.9f, 13.1f, 7.0f, -5.5f, 11.4f, 6.3f};
    /** The ball between the hands while the ball of the look is away (HIDE), with sparks to the fingertips wherever the hands are. Leaves its place in gx gy gz. */
    private static void held(MagicMesh m, float t, float end, float r, float on) {
        on *= clamp(t) * clamp(end - t); between(); float x = gx, y = gy, z = gz; on *= near(m, x, y, z); if (on < 0.03f) return;
        ball(m, t, x, y, z, r, 5, 2, on);
        for (int s = 0; s < 2; s++) for (int k = 0; k < 2; k++) { int q = (roll(t) + k * 2 + s) % 4 * 3; glove(s, TIP[q], TIP[q + 1], TIP[q + 2]); float dx = gx - x, dy = gy - y, dz = gz - z, l = Math.max(0.05f, len(dx, dy, dz)); if (l < 0.95f) arc(m, t, 40 + s * 2 + k, gx, gy, gz, x + dx / l * r * 0.9f, y + dy / l * r * 0.9f, z + dz / l * r * 0.9f, 0, 0.05f + 0.10f * (l - r), 0.011f, k == 0 ? CYAN : SPARK_, on, 5, 3); }
        gx = x; gy = y; gz = z;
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
        spot(m, t);
        m.hold(1 + 0.6f * go);
        if (t < BOOM) {
            if (t < 17) winding(m, t, x, y, z, r, wind);
            if (t >= 0.9f) sun(m, t, x, y, z, r, swell, sink);                    // until then it is the ball of the glove itself
            if (go > 0 && go < 1) for (int k = 0; k < 3; k++) {                       // the tail of the throw: a flame and two bolts, back to the gloves
                for (int i = 0; i <= 8; i++) { float f = i / 8f, g = clamp(go - 0.40f * f), w = k == 0 ? 0 : 0.30f * sin(PI * f); X[i] = (rnd(i + roll(t) * 9, k) - 0.5f) * w; Y[i] = mix(HELD, OY, g) + 1.1f * sin(PI * g) + (rnd(i + roll(t) * 9, k + 4) - 0.5f) * w; Z[i] = mix(1.2f, OZ, g); if (k == 0) m.point(X[i], Y[i], Z[i], 0.42f * (1 - f), alpha(SPARK_, (1 - f) * 0.9f * clamp(go * 6))); }
                if (k == 0) m.ribbon(FLAME, true, 1.2f, t * 0.08f); else strike(m, 8, 0, 1, 0.05f, 0.7f, k + roll(t) * 9, 3, k == 1 ? SPARK_ : CYAN, clamp(go * 6));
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

    /** What feeds it: the two towers on their back, every fingertip, and the ground they stand on. */
    private static void winding(MagicMesh m, float t, float x, float y, float z, float r, float wind) {
        float on = span(t, 0.5f, 4, 13, 16.5f);
        for (int s = -1; s <= 1; s += 2) { arc(m, t, 3 + s, s * 0.66f, 2.02f, -0.34f, x + s * r * 0.7f, y + r * 0.7f, z - r * 0.3f, 0.48f, 0.12f, 0.026f, s < 0 ? CYAN : SPARK_, on, 12, 4, (t - 1) / 2.5f); m.light(s * 0.66f, 2.05f, -0.34f, 0.35f, s < 0 ? CYAN : SPARK_, on); }
        for (int k = 0; k < 4; k++) {                                              // out of the ground, one after the other
            float a = k * 1.571f + 0.785f, u = frac(t * 0.10f + k * 0.25f), f = sin(PI * u); arc(m, t, 9 + k, cos(a) * 1.5f, 0.06f, 0.7f + sin(a) * 1.3f, x + cos(a) * r, y - r * 0.6f, z + sin(a) * r, 0, 0.17f, 0.022f, k % 2 == 0 ? SPARK_ : CYAN, on * f, 9, 3, u * 3.5f);
        }
        hands(SparkwrightHands.OVERCHARGED_ORB, t);
        for (int s = 0; s < 2; s++) for (int k = 0; k < 2; k++) { int q = (roll(t) + k * 2) % 4 * 3; glove(s, TIP[q], TIP[q + 1], TIP[q + 2]); arc(m, t, 20 + s * 2 + k, gx, gy, gz, x + (gx - x) * 0.4f, y + (gy - y) * 0.4f, z + (gz - z) * 0.4f, 0, 0.07f, 0.013f, k == 0 ? CYAN : SPARK_, on, 5, 3); }
    }
    private static void sun(MagicMesh m, float t, float x, float y, float z, float r, float swell, float sink) {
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
    private static void spot(MagicMesh m, float t) {
        float broken = clamp((t - BOOM) / 9);
        m.sigil(SIGN, 0, 0.06f, OZ, 0, 1, 0, 5, -t * 0.012f, 0.12f, clamp((t - 5) / 17), broken, alpha(SPARK_, 0.85f), alpha(ROYAL, 1));
        if (t > BOOM) {
            float u = (t - BOOM) / 20;
            if (u < 1) { m.sign(SOFT, true, 0, 0.05f, OZ, 0, 1, 0, 6.2f, 0, alpha(blend(SPARK_, ROYAL, u), 0.7f * (1 - u) * (1 - u))); ground(m, t, 3, 9, 0, OZ, 5.6f, (t - BOOM) / 14, CYAN); }
        }
    }

    /** Swollen, it feels for the ground round it. */
    private static void reachOut(MagicMesh m, float t, float swell, float sink) {
        for (int k = 0; k < 5; k++) {
            float a = k * 1.257f + 0.4f + 0.35f * drift(t * 0.09f, k + 80), d = 2.4f + 1.5f * rnd(k, 81);
            arc(m, t, 20 + k, cos(a) * 1.0f * swell, OY - 0.7f * swell, OZ + sin(a) * swell, cos(a) * d, 0.08f, OZ + sin(a) * d, 0.45f, 0.28f, 0.042f, k % 2 == 0 ? SPARK_ : CYAN, clamp((t - 19.5f - 0.5f * k) / 1.5f) * (1 - sink), 12, 4);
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
        for (int k = 0; k < 4; k++) { float a = k * 1.571f + 0.5f, v = clamp((u - 2 - k * 0.6f) / 3) * clamp((20 - u) / 6), d = 3.2f + 1.5f * rnd(k, 86); arc(m, t, 60 + k, cos(a) * 0.5f, HEART, OZ + sin(a) * 0.5f, cos(a) * d, 0.06f, OZ + sin(a) * d, 0.5f, 0.28f, 0.036f, k % 2 == 0 ? CYAN : SPARK_, v, 9, 3); }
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
        for (int k = 0; k < 2; k++) { float w = (u - (k == 0 ? 9 : 17)) / 6; if (w > 0 && w < 1) { ground(m, t, 5 + k, 4, x, OZ, k == 0 ? 0.9f : 0.5f, w, SPARK_); spray(m, 7 + k, 5, x, 0.1f, OZ, 0.7f, 0.5f, w, SPARK_); } }
    }

    // ------------------------------------------------------------------ Test Discharge
    /** The hatches on the backs of both gloves fold open, arcs climb out, crawl over the fingers into the palms and make the ball white-hot; the switch is thrown: one bolt of the grimoire's lightning down the lane. Then steam, and the hatches fall shut. */
    private static void discharge(MagicMesh m, float t) {
        if (t >= 28) return;
        final float END = 12.4f;
        float to = clamp((t - 5.2f) / 2.0f), from = smooth((t - 12.5f) / 6), on = clamp((t - 5.2f) * 2) * (1 - smooth((t - 14) / 6)), load = span(t, 1.5f, 5.5f, 11, 17), open = back(span(t, 0.3f, 3.2f, 30, 31)) * (1 - smooth((t - 19) / 4.5f));
        hands(SparkwrightHands.TEST_DISCHARGE, t);
        for (int s = 0; s < 2; s++) {
            int o = s * 12; float a = 1.75f * open + 0.04f * open * sin(t * 2.7f + s), c = cos(a), d = sin(a), there = smooth(t / 0.7f) * smooth((25.5f - t) / 1.5f);
            for (int e = -1; e <= 1; e += 2) { glove(s, e * 5.5f, 0.2f, -5.9f - 0.3f * open); Props.thing(m, KIT, SparkwrightModels.HATCH, gx, gy, gz, e * H[o + 6], e * H[o + 7], e * H[o + 8], e * H[o + 3] * c + H[o + 9] * d, e * H[o + 4] * c + H[o + 10] * d, e * H[o + 5] * c + H[o + 11] * d, 1.12f * there, -9, 9, 1, 0, 0, 0); }
            float hot = open * (0.35f + 0.65f * load); if (hot < 0.02f) hot = 0;
            for (int k = 0; k < 3 && hot > 0; k++) { glove(s, -4.6f, -2.4f + 2.6f * k, -6.6f); float x = gx, y = gy, z = gz; glove(s, 4.6f, -2.4f + 2.6f * k, -6.6f); m.streak(SOFT, true, x, y, z, gx - x, gy - y, gz - z, 0.045f, alpha(k == 1 ? CYAN : SPARK_, hot), alpha(k == 1 ? CYAN : SPARK_, hot)); }      // what was under the lid
            glove(s, 0, 0, -9); m.light(gx, gy, gz, 0.42f, s == 0 ? SPARK_ : CYAN, 0.8f * hot);
            for (int k = 0; k < 4; k++) {                                          // out of the hatch, over the knuckle, along the finger, into the ball
                float u = (t - 1.1f - 0.45f * k) / 2.6f, live = clamp(u * 4) * (1 - smooth((t - 12) / 4)); if (u <= 0 || live < 0.03f || t > 5.5f && (k + roll(t) + s) % 2 == 0) continue;
                crawl(s, k, t); strike(m, 9, 0, Math.min(1, u), 0.017f, 0, k + s * 4 + roll(t) * 11, 3, (k + s) % 2 == 0 ? SPARK_ : CYAN, live);
                if (u < 1) { int q = (int) (u * 9); m.sprite(SPARK, true, X[q], Y[q], Z[q], 0.17f, t, alpha(WHITE, 1)); }
            }
            for (int i = 0; i < 6; i++) {                                          // the vents blow off
                float u = (t - 11 - i * 1.3f) / 12, e = ease(u); glove(s, 0, -7.8f, -9); puff(m, i + 7 * s, gx + (s == 0 ? -1 : 1) * 0.70f * e * (0.7f + 0.3f * rnd(i, 107)), gy + 0.85f * e * e + 0.12f * i * clamp(u), gz + 0.2f * (rnd(i, 108) - 0.5f) - 0.35f * u, 0.12f + 0.42f * e, u, 0.75f, STEAM);
            }
        }
        held(m, t, 28, 0.20f + 0.07f * load + 0.02f * load * sin(t * 2.4f), 1);
        float x = gx, y = gy, z = gz; m.light(x, y, z, 0.35f + 0.65f * load, SPARK_, load * 0.8f * near(m, x, y, z));
        if (on > 0.01f) bolt(m, t, x, y, z, END, from, to, on);
    }
    /** The way of one arc over a finger, in the scratch: ten points. */
    private static void crawl(int s, int k, float t) {
        int q = k * 3; float e = s == 0 ? 1 : -1, x = TIP[q] * e;
        for (int i = 0; i <= 9; i++) {
            float f = i / 9f, a, b, c, w = 1.5f * (i == 0 || i == 9 ? 0 : 1);
            if (f < 0.4f) { float g = f / 0.4f; a = mix(x * 0.35f, x * 0.8f, g); b = mix(-1, 5.5f, g); c = mix(-7.2f, -4.6f, g); } else if (f < 0.75f) { float g = (f - 0.4f) / 0.35f; a = mix(x * 0.8f, x, g); b = mix(5.5f, TIP[q + 1] + 0.5f, g); c = mix(-4.6f, TIP[q + 2] - 2.0f, g) - 1.6f * sin(PI * g); } else { float g = (f - 0.75f) / 0.25f; a = mix(x, x * 0.35f, g); b = mix(TIP[q + 1] + 0.5f, 3.5f, g); c = mix(TIP[q + 2] - 2.0f, 9.5f, g); }
            int n = i + k * 17 + roll(t) * 41; glove(s, a + w * (rnd(n, 1) - 0.5f) * 2, b + w * (rnd(n, 2) - 0.5f), c - 0.5f * w * rnd(n, 3)); X[i] = gx; Y[i] = gy; Z[i] = gz;
        }
    }
    /** The bolt down the lane (LightningFlow.cast): a thick one in a streaming body of light, two thinner ones that stray from it, forks, and what it does where it bites. */
    private static void bolt(MagicMesh m, float t, float x, float y, float z, float end, float from, float to, float on) {
        int q = roll(t); float flick = on * (q % 3 == 2 && t > 8 ? 0.7f : 1), z0 = mix(z, end, from), z1 = mix(z, end, to), stray = 0.35f + 0.65f * smooth((len(m.eye(0), m.eye(1) - 1.4f, 0) - 0.6f) / 1.6f);      // looked at along the lane it would be a tangle: it keeps close to its line then
        for (int i = 0; i <= 7; i++) { float f = i / 7f; m.ring((z1 - z0) * f, 0.34f * sin(PI * (0.10f + 0.82f * f)), alpha(blend(SPARK_, ROYAL, f * 0.6f), on * 0.38f * clamp(f * 6) * clamp((1 - f) * 5))); }
        m.turned(STREAK, true, mix(x, 0, 0.5f), 1.15f, z0, 0, 0, 1, 9, 1, 3, -t * 0.22f, 0, 0, CORE);
        for (int k = 1; k < 3; k++) { bends(q * 17 + k * 50, x, y, z, 0, 1.15f, end, 0, 0.50f * stray, 20); strike(m, 20, from, to, 0.028f, 0, q * 17 + k, 3, k == 1 ? CYAN : SPARK_, 0.85f * flick); }
        bends(q * 31 + 3, x, y, z, 0, 1.15f, end, 0, 0.27f * stray, 24); strike(m, 24, from, to, 0.075f, 0, q * 31, 4, SPARK_, flick);
        for (int k = 0; k < 6; k++) { float f = 0.10f + 0.80f * rnd(k + q * 3, 71); if (f > to || f < from) continue; int at = (int) (f * 24); float a = rnd(k + q * 3, 72) * TAU, r = (0.7f + 0.7f * rnd(k + q * 3, 73)) * stray; twig(m, t, k + 3, X[at], Y[at], Z[at], cos(a) * r, k % 3 == 0 ? -1.1f * stray : sin(a) * r, 0.8f, 0.040f, k % 2 == 0 ? CYAN : SPARK_, flick); }
        for (int i = 0; i <= 6; i++) { float f = i / 6f; m.point(0, 0.05f, mix(z0, z1, f), 0.95f * sin(PI * (0.1f + 0.8f * f)), alpha(SPARK_, 0.40f * on * smooth(Math.min(f, 1 - f) * 6))); }
        m.blade(SOFT, true, 0, 0.5f, 1, 0, 0);
        if (to >= 1) { m.light(0, 1.15f, end, 1.1f, SPARK_, on); for (int k = 0; k < 6; k++) { float a = k * 1.047f + rnd(k + q, 74), r = 0.8f + 0.5f * rnd(k + q, 75); twig(m, t, 30 + k, 0, 1.15f, end - 0.1f, cos(a) * r, sin(a) * r, -0.4f + 0.7f * rnd(k + q, 76), 0.036f, k % 2 == 0 ? SPARK_ : CYAN, on); } spray(m, 4, 10, 0, 1.15f, end, 1.8f, 0.9f, (t - 7) / 11, SPARK_); }
    }

    // ------------------------------------------------------------------ Twin Coils
    private static final int EARTH = 0xFF3A2C22, CLAY = 0xFF8A6E54;
    /** Current runs from both gloves through the ground to two places; the ground heaves, cracks and lets two towers of coil through. Three times a bolt climbs up between them, wider as it rises, then both balls let go at once. */
    private static void coils(MagicMesh m, float t) {
        if (t >= 54) return;
        final float CZ = 8, W = 2.55f, S = 1.12f, TALL = 3.28f * S;
        float clap = t - 40, out = 1 - smooth((t - 46) / 7);
        hands(SparkwrightHands.TWIN_COILS, t); held(m, t, 54, 0.20f, 1);
        for (int s = 0; s < 2; s++) {                                              // through the ground
            float side = s == 0 ? -1 : 1, on = span(t, 0.6f, 1.4f, 6, 10); if (on < 0.03f) break;
            glove(s, 0, 13, 5); arc(m, t, 60 + s, gx, gy, gz, side * 0.55f, 0.06f, 1.3f, 0, 0.08f, 0.036f, s == 0 ? SPARK_ : CYAN, on, 7, 4, (t - 0.6f) / 1.0f);
            arc(m, t, 62 + s, side * 0.55f, 0.06f, 1.3f, side * W, 0.06f, CZ, 0, 0.42f, 0.036f, s == 0 ? SPARK_ : CYAN, on, 18, 4, (t - 1.2f) / 2.2f);
            m.light(side * 0.55f, 0.08f, 1.3f, 0.28f, s == 0 ? SPARK_ : CYAN, on * clamp((t - 1.5f) * 3));      // where it bites into the ground
            if (t > 1.2f && t < 3.6f) m.light(mix(0.55f, W, (t - 1.2f) / 2.2f) * side, 0.12f, mix(1.3f, CZ, clamp((t - 1.2f) / 2.2f)), 0.6f, s == 0 ? SPARK_ : CYAN, 1);
        }
        m.hold(CZ);
        for (int s = -1; s <= 1; s += 2) {
            float late = s > 0 ? 0.8f : 0, up = ease((t - 3.6f - late) / 8.4f), h = 3.6f * up * out, burst = smooth((t - 2.2f - late) / 2.5f), rest = burst * smooth((52 - t) / 5);
            m.sign(CRACK, false, s * W, 0.04f, CZ, 0, 1, 0, 1.75f * burst, s * 0.6f, alpha(0xFF120C0A, 0.95f * rest)); m.sign(CRACK, true, s * W, 0.05f, CZ, 0, 1, 0, 1.70f * burst, s * 0.6f, alpha(s < 0 ? SPARK_ : CYAN, rest * (0.25f + 0.75f * span(t, 2, 4, 9, 16))));
            float turn = -s * (9 * (1 - up) + 9 * (1 - out)) + s * 0.4f;
            if (h > 0.02f) thing(m, SparkwrightModels.COIL, s * W, (h - 3.6f) * S, CZ, 0, 1, 0, turn, S, 3.6f - h, 9, 1, 0, 0, 0);
            for (int i = 0; i < 5; i++) {                                          // clods: heaved up, thrown aside, they stay as a collar round its foot
                float a = i * 1.257f + s, u = clamp((t - 2.4f - late - 0.25f * (i % 3)) / 7), r = 0.18f + (0.62f + 0.22f * rnd(i, 151)) * smooth(u * 1.5f), y = 0.02f + (1.0f + 0.6f * rnd(i, 152)) * 4 * clamp(u) * (1 - clamp(u)) * smooth(u * 3) * 0.45f - 0.4f * smooth((t - 47) / 5), size = (0.17f + 0.09f * rnd(i, 153)) * smooth(u * 6) * smooth((53 - t) / 3);
                if (size > 0.02f) com.newuniverse.nusmp.vfx.client.flow.FlowSolids.rock(m, s * W + cos(a) * r, y, CZ + sin(a) * r, size, i * 1.9f + (u < 1 ? u * 5 : 5), EARTH, CLAY);
            }
            if (t < 16 || t > 45) for (int i = 0; i < 6; i++) { float u = (t < 16 ? t - 2.4f - late - i * 1.4f : t - 45 - i) / 9, a = i * 1.047f + s, e = ease(u); puff(m, i, s * W + cos(a) * (0.5f + 0.8f * e), 0.20f + 0.45f * e, CZ + sin(a) * (0.5f + 0.8f * e), 0.26f + 0.38f * e, u, 0.75f, 0xFF8E8276); }      // dust at its foot
            float charge = up * out * (0.45f + 0.55f * span(t, 11, 14, 38, 44)); m.halo(s * W, TALL * up * out, CZ, 0.3f, 0.95f + 0.15f * sin(t * 0.8f + s) + 1.1f * span(t, 37, 40, 40.5f, 46), alpha(s < 0 ? SPARK_ : CYAN, 0.65f * charge));
            for (int k = 0; k < 2; k++) if (t > 8 && t < 36.2f) { float a = rnd(roll(t) + k * 5, 154 + s) * TAU, on = clamp((t - 8) / 3) * clamp((36.2f - t) / 3); twig(m, t, 11 + k + s, s * W, TALL * up + 0.15f, CZ, cos(a) * 0.7f, 0.45f * rnd(roll(t) + k, 155), sin(a) * 0.7f, 0.026f, s < 0 ? SPARK_ : CYAN, on * 0.9f); }      // it leaks
        }
        for (int n = 0; n < 3; n++) {                                              // the ladder
            float u = (t - 13.4f - 8.6f * n) / 8.6f;
            if (u <= 0 || u >= 1) continue;
            float on = clamp(u * 9) * (1 - smooth((u - 0.82f) / 0.18f));
            for (int k = 0; k < 2; k++) {                                          // the bolt and an older one that still hangs in the air under it
                float v = clamp(u - 0.12f * k), hgt = mix(0.75f, TALL, (float) Math.pow(v, 0.85)), in = W - 0.30f;
                arc(m, t, n * 5 + k, -in, hgt, CZ, in, hgt, CZ, 0.10f + 1.05f * v, k == 0 ? 0.26f : 0.18f, k == 0 ? 0.070f : 0.026f, k == 0 ? n == 1 ? CYAN : SPARK_ : ROYAL, on * (k == 0 ? 1 : 0.6f) * (u > 0.12f * k ? 1 : 0), k == 0 ? 18 : 11, k == 0 ? 4 : 3);
                if (k == 0) for (int q = 0; q < 3; q++) { int at = 4 + q * 5; float a = rnd(q + roll(t) * 5, 156) * TAU; twig(m, t, q + 20, X[at], Y[at], Z[at], cos(a) * 0.5f, q % 2 == 0 ? -hgt * 0.65f : 0.6f, sin(a) * 1.1f, 0.036f, q % 2 == 0 ? SPARK_ : CYAN, on); }
            }
            float hgt = mix(0.75f, TALL, (float) Math.pow(u, 0.85)); m.light(-W + 0.35f, hgt, CZ, 0.7f, SPARK_, on); m.light(W - 0.35f, hgt, CZ, 0.7f, CYAN, on);
            ground(m, t, n + 1, 5, 0, CZ, 3.2f, (t - 14 - 8.6f * n) / 8, n == 1 ? CYAN : SPARK_);
        }
        if (clap > -3 && clap < 12) {                                              // both at once: two bolts run together in the middle, burst, and go down into the spot
            float run = smooth((clap + 3) / 3.2f), hit = clap / 9, y = TALL + 0.35f;
            if (clap < 1.5f) for (int s = -1; s <= 1; s += 2) { float x = s * W * (1 - run); m.light(x, y, CZ, 0.8f, s < 0 ? SPARK_ : CYAN, clamp(clap + 3) * clamp(1 - clap) * (1 - 0.6f * run)); arc(m, t, 50 + s, s * W, TALL, CZ, x, y, CZ, 0.1f, 0.16f, 0.09f, s < 0 ? SPARK_ : CYAN, clamp(clap + 3), 6, 4); }
            if (hit > 0) {
                float left = 1 - hit; m.sprite(SPARK, true, 0, y, CZ, 1.9f * left * left, 0, alpha(PALE, 0.8f * left)); m.halo(0, y, CZ, 0, 1.9f * left + 0.2f, alpha(SPARK_, 0.35f * left));
                for (int k = 0; k < 4 && left > 0.1f; k++) { float a = k * 1.571f + rnd(k + roll(t), 157), r = (1.3f + 0.9f * rnd(k + roll(t), 158)) * ease(hit * 4); twig(m, t, 80 + k, 0, y, CZ, cos(a) * r, sin(a) * r * 0.8f, (rnd(k, 159) - 0.5f) * r, 0.045f, k % 2 == 0 ? SPARK_ : CYAN, left); }
                float down = clamp(clap * 1.5f) * (1 - smooth((clap - 3) / 4)); if (down > 0) { arc(m, t, 57, 0, y, CZ, 0, 0.08f, CZ, 0, 0.32f, 0.085f, SPARK_, down, 14, 4); for (int k = 0; k < 2; k++) twig(m, t, 31 + k, X[5 + 4 * k], Y[5 + 4 * k], Z[5 + 4 * k], k == 0 ? 1.2f : -1.2f, -0.8f, 0.3f, 0.040f, k == 0 ? CYAN : SPARK_, down); }
                ground(m, t, 7, 5, 0, CZ, 4.0f, hit, SPARK_); spray(m, 3, m.some(9, 5), 0, y, CZ, 2.8f, 3.4f, hit, SPARK_);
            }
        }
        m.hold(-1);
    }

    // ------------------------------------------------------------------ Magnet Trick
    /** The iron on the ground feels it first: nuts and nails tremble, stand up and lift off. Two bolts trace a horseshoe in the air and the steel grows after them from both poles until it closes. Its field shows, everything flies to it. It is switched off: all of it drops, the magnet too. */
    private static void magnet(MagicMesh m, float t) {
        if (t >= 50) return;
        final float CZ = 8, S = 1.4f, HANG = 2.75f, P = 0.88f * S, OFF = 35;
        float off = t - OFF, on = span(t, 11, 15, OFF - 0.5f, OFF + 1.5f), fall = off > 0 ? Math.min(HANG, 0.115f * off * off) : 0, gone = clamp((t - 43) / 6.5f), hum = on * 0.02f * sin(t * 2.6f), grow = 2.74f * smooth((t - 4) / 6), bow = grow < 1.32f ? 0 : Math.min(PI / 2, (grow - 1.32f) / 0.90f);      // up the arm, then round the bow
        hands(SparkwrightHands.MAGNET_TRICK, t); held(m, t, 50, 0.20f, 1);
        m.hold(CZ);
        for (int s = -1; s <= 1; s += 2) {                                          // the tracing: from the pole up its arm and over the bow
            float pen = clamp((t - 2) / 5), live = span(t, 0.8f, 1.6f, 8.8f, 10.8f); if (live < 0.03f) break;
            int q = roll(t); for (int i = 0; i <= 14; i++) { float f = i / 14f, a = (f - 0.4f) / 0.6f * PI * 0.5f, k = 0.10f * (i == 0 ? 0 : 1); X[i] = s * S * (f < 0.4f ? 0.88f : 0.88f * cos(a)) + (rnd(i + q * 15, s + 3) - 0.5f) * k * 2; Y[i] = HANG + S * (f < 0.4f ? 1.32f * f / 0.4f : 1.32f + 0.92f * sin(a)) + (rnd(i + q * 15, s + 5) - 0.5f) * k * 2; Z[i] = CZ + (rnd(i + q * 15, s + 7) - 0.5f) * 0.5f; }
            if (pen > 0) strike(m, 14, 0, pen, 0.050f, 0, q * 7 + s, 4, s < 0 ? SPARK_ : CYAN, live);
            float f = pen * 14; int k = Math.min(13, (int) f); if (pen > 0 && pen < 1) m.light(X[k], Y[k], Z[k], 0.6f, s < 0 ? SPARK_ : CYAN, live);
            if (t < 7.5f) { glove(s < 0 ? 0 : 1, 0, 13, 6); arc(m, t, 95 + s, gx, gy, gz, s * 0.88f * S, HANG, CZ, 0.35f, 0.30f, 0.036f, s < 0 ? SPARK_ : CYAN, live * clamp((7.5f - t) / 2), 18, 4, (t - 0.8f) / 1.4f); }
            float y = HANG + S * (grow < 1.32f ? grow : 1.32f + 0.92f * sin(bow)), x = 0.88f * cos(bow), weld = span(t, 4, 4.6f, 9.4f, 10.6f);      // the edge where the steel is still white-hot
            m.sign(SOFT, true, s * x * S, y, CZ, -s * sin(bow), cos(bow), 0, 0.62f, 0, alpha(PALE, weld)); m.light(s * x * S, y, CZ, 0.75f, SPARK_, weld);
            for (int i = 0; i < 5; i++) { float u = frac(t * 0.13f + i * 0.2f + s * 0.1f), a = i * 2.4f + s; m.streak(SPARK, true, s * x * S + cos(a) * (0.3f + 0.7f * u), y + 0.35f * u - 1.9f * u * u, CZ + sin(a) * (0.3f + 0.7f * u), cos(a) * 0.12f, 0.10f - 0.35f * u, sin(a) * 0.12f, 0.06f, alpha(SPARK_, weld * (1 - u)), alpha(WHITE, weld * (1 - u))); }
        }
        { float shut = (t - 9.3f) / 3.5f; if (shut > 0 && shut < 1) { m.light(0, HANG + 2.2f * S, CZ, 1.6f * (1 - shut), SPARK_, 1); m.sprite(SPARK, true, 0, HANG + 2.2f * S, CZ, 1.7f * (1 - shut) * (1 - shut), 0, alpha(PALE, 1)); spray(m, 6, 6, 0, HANG + 2.2f * S, CZ, 1.6f, 0.7f, shut, SPARK_); } }      // both halves meet: welded
        float base = HANG - fall, lean = 0.05f * sin(t * 0.16f) * on, land = off > 4.9f ? 0.05f * sin((off - 4.9f) * 2) * clamp(1 - (off - 4.9f) / 4) : 0;
        if (grow > 0.01f) for (int s = -1; s <= (bow > 0 && bow < 1.56f ? 1 : -1); s += 2) {
            bend(bow > 0 && bow < 1.56f ? s : 0, bow); thing(m, SparkwrightModels.MAGNET, hum, base, CZ, sin(lean + land), cos(lean + land), 0, 0, S, -9, bow > 0 ? 9 : grow, 1, Math.max(0.8f * gone, 0.35f * (1 - smooth((t - 9) / 5))), PALE, gone);
        }
        if (on > 0.01f) {
            for (int s = -1; s <= 1; s += 2) m.halo(s * P, HANG - 0.1f, CZ, 0.4f, 1.0f + 0.1f * sin(t + s), alpha(s < 0 ? SPARK_ : ROYAL, 0.75f * on));
            for (int k = 0; k < 11; k++) {                                          // its field: threads of light from pole to pole, wide ones that comb the ground and tight ones between the poles
                float a = (k - 5) * 0.30f, deep = k % 2 == 0 ? 2.55f : 1.25f, wide = k % 2 == 0 ? 2.35f : 0.65f, run = smooth((t - 11 - 0.35f * Math.abs(k - 5)) / 5), pull = (1 - 0.10f * frac(t * 0.09f + k * 0.37f)) * (1 - 0.92f * smooth((t - 30) / 5.5f));      // at the end the lines are drawn back into the poles
                for (int c = 0; c < 2; c++) {
                    for (int i = 0; i <= 14; i++) { float f = i / 14f * run, b = sin(PI * f), x = -cos(PI * f) * (P + wide * b * pull), y = HANG - deep * b * cos(a) * pull, z = sin(a) * (deep + 0.9f) * b * pull; m.point(x, Math.max(0.07f, y + 0.05f * drift(f * 6 - t * 0.2f, k + 120)), CZ + z, (c == 0 ? 0.085f : 0.028f) * (0.4f + 0.6f * b), alpha(c == 1 ? WHITE : blend(SPARK_, blend(ROYAL, CYAN, 0.35f), f * 1.6f - 0.3f), on * (c == 0 ? 0.8f : 0.65f))); }
                    m.ribbon(RIBBON, true, 3, -t * 0.09f);
                }
                float f = frac(t * 0.045f + k * 0.618f) * run, b = sin(PI * f); m.sprite(SPARK, true, -cos(PI * f) * (P + wide * b * pull), Math.max(0.1f, HANG - deep * b * cos(a) * pull), CZ + sin(a) * (deep + 0.9f) * b * pull, 0.24f * b + 0.05f, 0, alpha(PALE, on));
            }
            arc(m, t, 90, -P + 0.25f, HANG + 0.1f, CZ, P - 0.25f, HANG + 0.1f, CZ, -0.1f, 0.16f, 0.036f, roll(t) % 2 == 0 ? CYAN : SPARK_, on * (roll(t) % 3 == 0 ? 0.3f : 1), 10, 4);      // it spits from pole to pole
            for (int i = 0, n = m.some(26, 10); i < n; i++) {                        // and it pulls: dust and light run in over the ground and up
                float v = frac(t * 0.045f + rnd(i, 121)), a = i * 2.4f + 0.3f * v, r = 4.1f * (1 - v) + 0.7f, h = 0.08f + 2.2f * v * v * v, w = sin(PI * v) * on; m.streak(SPARK, true, cos(a) * r, h, CZ + sin(a) * r, -cos(a) * (0.4f + 0.5f * v), 0.7f * v * v, -sin(a) * (0.4f + 0.5f * v), 0.075f, alpha(SPARK_, 0.3f * w), alpha(i % 3 == 0 ? CYAN : PALE, w));
            }
        }
        for (int k = 0; k < 11; k++) {                                              // what lies about: six nuts, five nails
            boolean nail = k % 2 == 1; float born = 0.25f * (k * 4 % 11), up = smooth((t - born) / 1.2f); if (up <= 0) continue;
            float a = k * 2.4f + 0.5f, r0 = 1.7f + 1.9f * rnd(k, 122), rise = clamp((t - 12.2f - 0.6f * k) / 7), e = rise * rise * (3 - 2 * rise), s = k % 4 < 2 ? -1 : 1, px = s * P + (rnd(k, 123) - 0.5f) * 0.55f, py = HANG - (nail ? 0.02f : 0.10f), pz = CZ + (rnd(k, 124) - 0.5f) * 0.6f, spin = k * 1.3f, x, y, z, lay;
            float lift = smooth((t - 3.6f - 0.35f * (k * 7 % 11)) / 4.5f), shake = up * smooth((t - 1 - born) / 1.5f) * (1 - 0.6f * lift) * (rise > 0 ? 0 : 1), buzz = sin(t * 4.7f + k * 2), h0 = 0.03f + 0.04f * shake * Math.abs(buzz) + lift * (0.45f + 0.85f * rnd(k, 127) + 0.05f * sin(t * 0.7f + k));      // first it trembles, then it hangs
            x = mix(cos(a) * r0 + 0.03f * shake * buzz, px, e); z = mix(CZ + sin(a) * r0 + 0.03f * shake * sin(t * 5.3f + k), pz, e); y = mix(h0, py - (nail ? 0.75f : 0.2f) * 1.25f, rise * rise); lay = nail ? (1 - e) * mix(1.45f, 0.5f, lift) + 0.12f * shake * buzz : (0.10f * shake * buzz + 0.5f * lift * (1 - rise)) + 0.9f * sin(PI * rise); spin += lift * 0.12f * (t - 4) * (1 - rise); x += 0.7f * sin(PI * e) * cos(a + 1.5f);
            if (rise >= 1) { x += hum; }
            if (off > 0) { float d = off - 0.35f * rnd(k, 125), h = y; if (d > 0) { float hit = (float) Math.sqrt(h / 0.10f); y = d < hit ? h - 0.10f * d * d : 0.03f + 1.6f * Math.max(0, (d - hit) / 5 * (1 - (d - hit) / 5)); lay = nail ? 1.5f * clamp(d / hit) : 1.2f * sin(PI * clamp(d / hit)); x += s * 0.16f * d * clamp(6 / Math.max(6, d)); z += (rnd(k, 126) - 0.5f) * 0.16f * d; spin += d * 0.5f * clamp(1 - (d - hit) / 5); } }
            thing(m, nail ? SparkwrightModels.NAIL : SparkwrightModels.NUT, x, y, z, sin(lay) * cos(a), cos(lay), sin(lay) * sin(a), spin, (nail ? 1.45f : 1.2f) * up, -9, 9, 1, 0.8f * gone, PALE, gone);
            if (t < 11) { float crackle = clamp(shake + 0.6f * lift) * ((roll(t) + k) % 3 == 0 ? 1 : 0); if (crackle > 0.03f) arc(m, t, 100 + k, x, y + 0.12f, z, x + (rnd(k + roll(t), 128) - 0.5f) * 0.5f, 0.05f, z + (rnd(k + roll(t), 129) - 0.5f) * 0.5f, 0, 0.09f, 0.020f, k % 2 == 0 ? SPARK_ : CYAN, crackle, 4, 3); m.sprite(SOFT, true, x, y + 0.12f, z, 0.32f, 0, alpha(k % 2 == 0 ? SPARK_ : CYAN, 0.55f * lift)); }
            if (rise > 0.04f && rise < 1) m.streak(RIBBON, true, x, y + 0.15f, z, (cos(a) * r0 - x) * 0.35f, -0.35f * y - 0.1f, (CZ + sin(a) * r0 - z) * 0.35f, 0.05f, alpha(CYAN, 0.8f), alpha(ROYAL, 0));
            float k1 = (t - 19.2f - 0.6f * k) / 4; if (k1 > 0 && k1 < 1) m.sprite(SPARK, true, px, py, pz, 0.7f * (1 - k1), 0, alpha(PALE, 1 - k1));      // clink
        }
        if (off > 4.6f) { float u = (off - 4.6f) / 10; ground(m, t, 3, 6, 0, CZ, 3.0f, u * 1.3f, SPARK_); for (int i = 0; i < 12; i++) { float a = i * 0.524f, e = ease(u); puff(m, i, cos(a) * (1.0f + 1.7f * e), 0.2f + 0.3f * e, CZ + sin(a) * (0.6f + 1.7f * e), 0.3f + 0.45f * e, u, 0.75f, 0xFF9A9088); } }      // and down it comes
        m.hold(-1);
    }

    private static final float[] MAGNET_AT = SparkwrightModels.MAGNET.at.clone();
    /** The half of the magnet on side {@code s}, as far round the bow as {@code to}: what lies beyond is folded back onto the cut, square to the steel. {@code s} 0 = the whole of it. */
    private static void bend(int s, float to) {
        float[] at = SparkwrightModels.MAGNET.at; System.arraycopy(MAGNET_AT, 0, at, 0, at.length); if (s == 0) return;
        for (int i = 0; i < at.length; i += 3) {
            float x = at[i] * s, y = at[i + 1] - 1.32f; if (y <= 0 && x > 0 || y > 0 && Math.atan2(y, x) <= to) continue;
            float r = y <= 0 ? -x : len(x, y, 0); at[i] = s * r * cos(to); at[i + 1] = 1.32f + r * sin(to);
        }
    }

    // ------------------------------------------------------------------ Loose Screws
    private static final float[] SHOWN = {-2.2f, 0, 7.5f, 0.4f, 0, 9, 2.6f, 0, 7, -0.6f, 0, 5.5f};

    /** Big brass screws are tossed up out of the pouch at the belt, catch themselves over the gloves and hang there humming, each points at its foe; then they go, bore in and pop. */
    private static void screws(MagicMesh m, float t) {
        if (t >= 36) return;
        boolean own = m.places <= 0; int n = own ? 4 : Math.min(4, m.places);
        hands(SparkwrightHands.LOOSE_SCREWS, t); held(m, t, 36, 0.20f + 0.05f * span(t, 3, 6, 9, 13), 1); float bx = gx, by = gy, bz = gz;
        for (int k = 0; k < n; k++) {
            float tx = own ? SHOWN[k * 3] : m.place[k * 3], ty = (own ? 0 : m.place[k * 3 + 1]) + 1.15f, tz = own ? SHOWN[k * 3 + 2] : m.place[k * 3 + 2], slot = k - (n - 1) / 2f, go = 6.2f + 0.45f * k, u = (t - go) / (11.2f - go), toss = (t - 0.2f - 0.55f * k) / 3.0f;
            if (toss <= 0) continue;
            float hx = slot * 0.62f, hy = 2.0f + (k % 2 == 0 ? 0.30f : 0) + 0.03f * sin(t * 0.9f + k), hz = 1.05f - 0.12f * Math.abs(slot), up = ease(toss), f = u <= 0 ? 0 : clamp(u) * (0.55f + 0.45f * clamp(u)), cx = (hx + tx) / 2 + slot * 0.35f, cy = Math.max(hy, ty) + 0.5f, cz = mix(hz, tz, 0.45f), x, y, z, dx, dy, dz;
            if (u <= 0) { x = mix(-0.22f, hx, up); y = mix(0.78f, hy, up) + 0.5f * sin(PI * clamp(toss)); z = mix(0.34f, hz, up); dx = tx - hx; dy = ty - hy; dz = tz - hz; float shake = 0.018f * smooth(toss * 2 - 1); x += shake * sin(t * 5.1f + k); y += shake * sin(t * 6.3f + k * 2); } else { x = bez(hx, cx, tx, f); y = bez(hy, cy, ty, f); z = bez(hz, cz, tz, f); dx = bez1(hx, cx, tx, f); dy = bez1(hy, cy, ty, f); dz = bez1(hz, cz, tz, f); }
            float l = Math.max(0.01f, len(dx, dy, dz)), tumble = 1 - smooth((toss - 0.35f) / 0.6f), bore = t - 11.2f, pop = t - 21 - 0.8f * k, size = mix(0.72f, 0.95f, clamp(u * 3)) * smooth(toss * 3); dx /= l; dy /= l; dz /= l;
            if (tumble > 0) { float a = tumble * (5 + k); float ny = dy * cos(a) + dz * sin(a); dz = dz * cos(a) - dy * sin(a); dy = ny; }      // it turns over in the air until it has found its foe
            if (toss < 1.3f) m.streak(RIBBON, true, x, y - 0.1f, z, (-0.22f - x) * 0.4f, (0.78f - y) * 0.5f, (0.34f - z) * 0.4f, 0.06f, alpha(SPARK_, 0.9f * clamp(1.3f - toss)), alpha(COPPER, 0));
            if (u < 0.15f) { float hold = smooth(toss * 2 - 1.2f) * clamp(1 - u * 6); arc(m, t, 110 + k, bx, by + 0.12f, bz, x, y, z, 0, 0.09f, 0.017f, k % 2 == 0 ? CYAN : SPARK_, hold * ((roll(t) + k) % 3 == 0 ? 0.35f : 1), 8, 3); m.halo(x, y, z, 0.15f, 0.55f, alpha(k % 2 == 0 ? CYAN : SPARK_, 0.55f * hold)); if (k < n - 1 && (roll(t) + k) % 2 == 0) { float ox = hx + 0.62f, oy = 2.0f + (k % 2 == 0 ? 0 : 0.30f); arc(m, t, 114 + k, x, y, z, ox, oy, hz, 0, 0.08f, 0.012f, SPARK_, hold * smooth((toss - 1.2f) * 3), 6, 3); } }      // what holds it up, and the humming from one to the next
            float on = u > 0 ? 1 - smooth((t - 14 - k) / 7) : 0;
            if (on > 0.02f) {                                                        // the thread it runs on: a copper line, and the bolt that drives it
                float dry = smooth((t - 12) / 8); for (int c = 0; c < 2; c++) { int q = roll(t) * 13 + k; for (int i = 0; i <= 14; i++) { float g = mix(dry, f, i / 14f), w = c == 0 ? 0 : 0.15f * sin(PI * i / 14f); X[i] = bez(hx, cx, tx, g) + (rnd(i + q, 1) - 0.5f) * 2 * w; Y[i] = bez(hy, cy, ty, g) + (rnd(i + q, 2) - 0.5f) * 2 * w; Z[i] = bez(hz, cz, tz, g) + (rnd(i + q, 3) - 0.5f) * w; if (c == 0) m.point(X[i], Y[i], Z[i], 0.045f * smooth(i / 3f + 0.1f), alpha(blend(COPPER, PALE, i / 14f), on * smooth(i / 3f))); }
                    if (c == 0) m.ribbon(RIBBON, true, 5, -t * 0.1f); else strike(m, 14, 0, 1, 0.026f, 0, q, 4, k % 2 == 0 ? SPARK_ : CYAN, on); }
            }
            if (pop < 0) {
                float in = clamp(bore / 9) * 0.55f - (u > 0 ? 0.25f : 0), spin = u <= 0 ? -t * 0.25f : -t * (bore > 0 ? 1.5f : 0.9f), mid = u <= 0 ? 0.5f * size : 0; thing(m, SparkwrightModels.SCREW, x + dx * (in + mid), y + dy * (in + mid), z + dz * (in + mid), -dx, -dy, -dz, spin, size * (1 + 0.05f * clamp(bore) * sin(t * 3)), -9, 9, 1, 0.55f * smooth((pop + 5) / 5), SPARK_, 0);
                if (u > 0) m.halo(x - dx * 0.4f, y - dy * 0.4f, z - dz * 0.4f, 0.2f, 0.75f * size, alpha(SPARK_, 0.45f));
            }
            if (bore > 0 && pop < 0) {                                              // boring: sparks fly back, small bolts bite round the hole
                for (int i = 0, q = m.some(10, 6); i < q; i++) { float v = frac(t * 0.16f + i * 0.618f), b = i * 2.4f, r = 0.10f + 0.75f * v; across(dx, dy, dz, b); m.streak(SPARK, true, x + sx * r - dx * 0.9f * v, y + sy * r - dy * 0.9f * v - 0.5f * v * v, z + sz * r - dz * 0.9f * v, sx * 0.22f, sy * 0.22f - 0.15f * v, sz * 0.22f, 0.07f, alpha(SPARK_, 1 - v), alpha(WHITE, 1 - v)); }
                for (int i = 0; i < 3; i++) { across(dx, dy, dz, rnd(i + roll(t) * 3, 131 + k) * TAU); float ax = sx * 0.55f - dx * 0.25f, ay = sy * 0.55f - dy * 0.25f, az = sz * 0.55f - dz * 0.25f; twig(m, t, 120 + i + k * 3, x - dx * 0.1f, y - dy * 0.1f, z - dz * 0.1f, ax, ay, az, 0.020f, i == 0 ? CYAN : SPARK_, clamp(bore)); }
            }
            if (pop > 0 && pop < 10) {                                              // pop
                float v = pop / 10, left = 1 - v; m.sprite(SPARK, true, x, y, z, 1.6f * left * left * left, 0, alpha(PALE, left)); m.halo(x, y, z, 0, 1.1f * left + 0.1f, alpha(SPARK_, 0.7f * left));
                for (int i = 0; i < 6; i++) { float b = i * 1.047f + rnd(i + roll(t), 132), d = (0.8f + 0.5f * rnd(i + roll(t), 133)) * ease(v * 3); twig(m, t, i + k * 6, x, y, z, cos(b) * d, sin(b) * d, 0.5f * sin(b * 2) * d, 0.030f, i % 2 == 0 ? SPARK_ : CYAN, left); }
                spray(m, k + 9, 6, x, y, z, 1.3f, 0.8f, v, SPARK_); puff(m, k, x, y + 0.5f * v, z, 0.25f + 0.45f * ease(v), v, 0.55f, SMOG);
            }
        }
    }
    private static float bez(float a, float b, float c, float f) { float g = 1 - f; return a * g * g + 2 * b * f * g + c * f * f; }
    private static float bez1(float a, float b, float c, float f) { return 2 * (1 - f) * (b - a) + 2 * f * (c - b); }

    // ------------------------------------------------------------------ Short Circuit
    private static final float NODE = 4.0f;
    /** Both gloves press the ball into the floor. Where they touch it a copper line catches and burns itself away from each of them, forks, forks again, and runs into eight glass fuses; the current meets, and all the fuses blow. */
    private static void circuit(MagicMesh m, float t) {
        if (t >= 40) return;
        float out = smooth((t - 17) / 13), hot = span(t, 10, 12, 13, 22), press = span(t, 2, 3.6f, 13, 20);
        hands(SparkwrightHands.SHORT_CIRCUIT, t); held(m, t, 40, 0.20f + 0.02f * press * sin(t * 2.6f), 1);
        if (t > 2.6f && t < 24) { m.sign(SOFT, true, gx, 0.06f, gz, 0, 1, 0, 1.0f * press, 0, alpha(SPARK_, 0.8f * press)); for (int s = 0; s < 2; s++) for (int k = 0; k < (t < 12 ? 2 : 1); k++) { glove(s, 0, 11, 6); arc(m, t, 130 + s * 2 + k, gx, Math.max(0.12f, gy), gz, (s == 0 ? -0.75f : 0.75f), 0.05f, FIST + (k == 0 ? 0.35f : -0.35f), 0.1f, 0.10f, 0.022f, k == 0 ? SPARK_ : CYAN, press * (1 - out), 6, 3); } }
        for (int k = 0; k < 8; k++) {
            float gk = TAU * k / 8 + 0.39f, side = cos(gk) < 0 ? -1 : 1, nx = cos(gk) * NODE, nz = sin(gk) * NODE + 0.25f, pen = clamp((t - 2.8f) / 6.2f), dx = nx, dz = nz; int late = k * 3 % 8;
            if (pen > 0) {
                float fade = clamp(1 - out * 1.25f);
                for (int c = 0; c < 4; c++) {                                       // scorched ground, light, copper, heart
                    for (int i = 0; i <= 8; i++) { float f = i / 8f * pen; way(k, f); float head = clamp(1 - (pen - f) * 5) * (pen < 1 ? 1 : 0); lay(i, wx, wz, (i == 0 ? 0.25f : 1) * (c == 0 ? 0.20f : c == 1 ? 0.30f : c == 2 ? 0.080f : 0.030f) * (1 + 0.25f * head), alpha(c == 0 ? 0xFF100806 : c == 1 ? SPARK_ : c == 2 ? blend(blend(COPPER, SPARK_, hot), WHITE, 0.6f * head) : blend(PALE, WHITE, hot), (c == 0 ? 0.75f * clamp(1.6f - 1.6f * smooth((t - 30) / 9)) : fade) * (c == 1 ? 0.22f + 0.35f * hot + 0.4f * head : 1))); }
                    flat(m, 8, 0.045f + 0.010f * c, c < 2 ? SOFT : RIBBON, c < 2 ? 0 : 4, c < 2 ? 0.5f : -t * 0.03f, c > 0);
                }
                if (pen < 1) { float apart = 0.25f + 0.75f * smooth((pen - 0.1f) / 0.35f); way(k, pen); m.sprite(SPARK, true, wx, 0.15f, wz, 0.50f * (0.6f + 0.4f * apart), t * 0.7f + k, alpha(PALE, apart)); m.light(wx, 0.12f, wz, 0.45f, SPARK_, apart);      // four of them start in one place: together they must not burn out white
                     for (int i = 0; i < 4; i++) { float u = frac(t * 0.31f + i * 0.25f + k * 0.13f), a = i * 1.7f + k; m.streak(SPARK, true, wx + cos(a) * 0.5f * u, 0.1f + 1.5f * u * (1 - u), wz + sin(a) * 0.5f * u, cos(a) * 0.12f, 0.20f * (1 - 2 * u), sin(a) * 0.12f, 0.055f, alpha(SPARK_, 1 - u), alpha(WHITE, 1 - u)); } puff(m, k, wx, 0.25f, wz, 0.22f, 0.4f, 0.35f, SMOG); }      // the burning end
                float stub = clamp((t - 6.3f - 0.2f * (k % 3)) / 2); if (stub > 0) {      // a short branch with a soldered dot, as on a real board
                    way(k, 0.80f); float ax = wx, az = wz; way(k, 0.84f); float ux = wx - ax, uz = wz - az, l = Math.max(1e-3f, len(ux, 0, uz)), q = (k % 2 == 0 ? 0.55f : -0.55f) * stub; ux /= l; uz /= l; m.point(ax, 0.075f, az, 0.05f, alpha(blend(COPPER, SPARK_, hot), fade)); m.point(ax + (ux * 0.7f - uz * Math.signum(q)) * Math.abs(q), 0.075f, az + (uz * 0.7f + ux * Math.signum(q)) * Math.abs(q), 0.05f, alpha(blend(COPPER, SPARK_, hot), fade)); m.blade(RIBBON, true, 1, 0, uz, 0, -ux);
                    m.sign(SOFT, true, ax + (ux * 0.7f - uz * Math.signum(q)) * Math.abs(q), 0.08f, az + (uz * 0.7f + ux * Math.signum(q)) * Math.abs(q), 0, 1, 0, 0.20f, 0, alpha(CYAN, stub * fade)); }
            }
            { float f = (t - 9.3f) / 2.6f; if (f > 0 && f < 1) { way(k, f); m.sprite(SPARK, true, wx, 0.14f, wz, 0.60f, 0, alpha(WHITE, 1)); m.sprite(SOFT, true, wx, 0.12f, wz, 0.55f, 0, alpha(CYAN, 0.9f)); } }      // the current itself
            // the fuse at its end
            float up = ease((t - 7.7f - 0.3f * (k % 3)) / 3), bang = t - 12 - 0.55f * late, v = bang / 24, x = nx, z = nz;
            if (up > 0) thing(m, SparkwrightModels.FUSE, x, -0.95f * (1 - up), z, 0, 1, 0, k, 1.45f, bang > 0 ? 0 : 0.64f * (1 - up), bang > 0 ? 0.15f : 9, 1, 0.6f * smooth((t - 9.5f) / 3), PALE, clamp((t - 30) / 8));
            if (bang > 0) { m.sign(SOFT, false, x, 0.17f, z, 0, 1, 0, 0.42f, 0, alpha(NIGHT, clamp((38 - t) / 6))); m.sign(SOFT, true, x, 0.18f, z, 0, 1, 0, 0.30f, 0, alpha(SPARK_, clamp(1 - bang / 16))); }      // burnt out, still glowing inside
            if (bang <= 0) m.halo(x, 0.5f, z, 0.1f, 0.5f + 0.35f * smooth((t - 9) / 3), alpha(SPARK_, up * (0.3f + 0.5f * smooth((t - 9) / 3))));
            if (bang > 0 && bang < 6) { float w = 1 - bang / 6; m.sprite(SPARK, true, x, 0.55f, z, 1.8f * w * w, 0, alpha(WHITE, w)); m.halo(x, 0.55f, z, 0, 1.0f * w + 0.1f, alpha(SPARK_, 0.8f * w)); for (int i = 0; i < 2 && bang < 3.5f; i++) { float b = i * 3.1f + rnd(roll(t) + i, k); twig(m, t, 140 + k * 3 + i, x, 0.5f, z, cos(b) * 0.7f, 0.5f * rnd(roll(t) + i, k + 2), sin(b) * 0.7f, 0.024f, i == 0 ? CYAN : SPARK_, w); } }
            spray(m, k, 3, x, 0.5f, z, 1.0f, 1.2f, bang / 13, SPARK_);
            for (int i = 0; i < 4; i++) { float w = clamp(v * 1.15f - 0.035f * i), e = ease(w), c = i * 1.257f + k + v * 1.5f, d = (i == 0 ? 0 : 0.10f + 0.30f * e); puff(m, i + k, x + cos(c) * d + 0.2f * e * cos(gk), 0.45f + 1.35f * e - (i == 0 ? 0 : 0.16f), z + sin(c) * d + 0.2f * e * sin(gk), 0.16f + (i == 0 ? 0.42f : 0.30f) * e, w, 0.95f, i == 0 ? 0xFFBFD2FF : i % 2 == 0 ? 0xFF86A4EC : 0xFF6482D0); }      // a puff of blue smoke
            float jump = span(t, 11, 12, 12.6f, 13.8f); if (jump > 0.02f && (roll(t) + k) % 3 != 0) { float g2 = TAU * (k + 1) / 8 + 0.39f; arc(m, t, 70 + k, x, 0.5f, z, cos(g2) * NODE, 0.5f, sin(g2) * NODE + 0.25f, 0.25f, 0.28f, 0.026f, k % 2 == 0 ? CYAN : SPARK_, jump, 6, 3); }      // from fuse to fuse
        }
        if (t > 11.5f) { float u = (t - 11.5f) / 10; if (u < 1) m.sign(SOFT, true, 0, 0.05f, 0, 0, 1, 0, 4.8f, 0, alpha(SPARK_, 0.6f * (1 - u) * (1 - u))); }
    }
    private static final float FIST = 0.62f;
    private static float wx, wz;
    /** The way of the k-th line over the floor: one trunk out of each fist, straight on to its own side, then forks that leave it one after the other in rounded bends. {@code f} 0 the fist .. 1 the fuse. */
    private static void way(int k, float f) {
        float g = TAU * k / 8 + 0.39f, side = cos(g) < 0 ? -1 : 1, ex = Math.abs(cos(g)) * NODE - 0.24f, ez = sin(g) * NODE + 0.25f - FIST, outer = Math.abs(cos(g)) < 0.6f ? 1 : 0, x0 = 0.42f, x;
        x = mix(x0, ex, outer > 0 ? smooth(f * 1.9f) * 0.72f + 0.28f * smooth((f - 0.55f) / 0.45f) : f);
        wx = side * x; wz = FIST + ez * (outer > 0 ? 0.62f * smooth((f - 0.22f) / 0.50f) + 0.38f * smooth((f - 0.42f) / 0.58f) : smooth((f - 0.38f) / 0.42f)) ;
    }
    private static final float[] HALF = new float[N];
    private static final int[] HUE = new int[N];
    private static void lay(int i, float x, float z, float half, int argb) { X[i] = x; Z[i] = z; HALF[i] = half; HUE[i] = argb; }
    /** A band lying flat on the ground through the n + 1 points laid down, however it turns. */
    private static void flat(MagicMesh m, int n, float y, int tex, float repeat, float scroll, boolean light) {
        for (int i = 0; i <= n; i++) {
            int a = Math.max(0, i - 1), b = Math.min(n, i + 1); float dx = X[b] - X[a], dz = Z[b] - Z[a], k = HALF[i] / Math.max(1e-5f, (float) Math.sqrt(dx * dx + dz * dz)), v = scroll + repeat * i / n;
            m.node(X[i] - dz * k, y, Z[i] + dx * k, 0, v, HUE[i]); m.node(X[i] + dz * k, y, Z[i] - dx * k, 1, v, HUE[i]);
        }
        m.net(tex, light, 2);
    }

    // ------------------------------------------------------------------ Spring Boots
    /** They stand on a steel spring and press it together turn by turn: it glows, and steam whistles out between the turns. It lets go; it stays behind and rocks, a bolt still holds on to the boots until it tears, and two tracks of light lie where they flew. */
    private static void boots(MagicMesh m, float t) {
        if (t >= 28) return;
        float press = smooth((t - 1.6f) / 3.8f), free = clamp((t - 6) / 2.2f), way = 7 * ease((t - 6) / 9), on = smooth(t / 2.6f), wob = t > 8 ? 0.30f * sin((t - 8) * 1.25f) * (float) Math.exp(-(t - 8) * 0.22f) : 0, tall = clamp(mix(mix(0.62f, 0, press), 1, back(free)) + wob), gone = clamp((t - 17) / 7);
        hands(SparkwrightHands.SPRING_BOOTS, t); held(m, t, 28, 0.20f, 1);
        spring(m, 0, 0.02f, -way, tall, 0.42f * smooth((t - 6) / 4), on, 0.55f * press * (1 - smooth((t - 6) / 5)), gone);
        float high = (0.52f + 1.18f * tall) * on, squeeze = span(t, 0.6f, 4, 6, 7.5f);
        m.light(0, 0.3f * high, -way, 0.9f, SPARK_, 0.55f * squeeze);
        if (t < 13) for (int j = 0; j < 6; j++) {                                      // six whistling jets: puff follows puff out of the gap, so each is one plume that opens and curls up
            float a = j * 1.047f + 0.35f + 0.05f * sin(t + j), ca = cos(a), sa = sin(a), y0 = 0.15f + 0.11f * (j % 3), born = 0.9f + 0.3f * (j * 5 % 6); if (t <= born) continue;
            for (int i = 0; i < 8; i++) {
                float cycle = (t - born) / 3.2f + i * 0.125f, u = frac(cycle), d = 0.46f + 1.15f * (0.35f * u + 0.65f * ease(u)); if (cycle < 1 && u > (t - born) / 3.2f || t - 3.2f * u > 6.2f) continue;
                m.sprite(i % 2 == 0 ? CLOUD : SMOKE, false, ca * d, y0 + 0.55f * u * u, sa * d, 0.12f + 0.62f * (float) Math.sqrt(u) * u, (i + j) * 1.7f + u, alpha(i % 2 == 0 ? 0xFFE8EEF8 : STEAM, (i % 2 == 0 ? 0.60f : 0.95f) * smooth(u * 8 + 0.4f) * (1 - u * u * u)));
            }
            m.streak(SOFT, false, ca * 0.40f, y0, sa * 0.40f, ca * 0.95f, 0.06f, sa * 0.95f, 0.11f, alpha(0xFFF2F6FF, 0.9f * squeeze * smooth((t - born) / 1.5f)), alpha(STEAM, 0));
        }
        if (t < 9) for (int k = 0; k < 5; k++) { float a = k * 1.257f + rnd(roll(t) + k, 142) * 2, b = a + 1.1f; arc(m, t, 150 + k, cos(a) * 0.46f, 0.08f + 0.5f * high * rnd(roll(t) + k, 143), sin(a) * 0.46f - way, cos(b) * 0.50f, high * (0.4f + 0.6f * rnd(roll(t) + k, 144)), sin(b) * 0.50f - way, 0, 0.09f, 0.018f, k % 2 == 0 ? CYAN : SPARK_, squeeze, 5, 3); }
        if (t <= 6) return;
        ground(m, t, 2, 7, 0, -way, 2.3f, (t - 6) / 8, SPARK_);
        for (int i = 0; i < 8; i++) { float a = i * 0.785f, u = (t - 6 - 0.2f * i) / 11, e = ease(u); puff(m, i, cos(a) * (0.4f + 1.1f * e), 0.15f + 0.25f * e, -way + sin(a) * (0.4f + 1.1f * e) - 0.4f * e, 0.2f + 0.4f * e, u, 0.65f, 0xFF9A9088); }
        float dry = smooth((t - 11) / 11), leap = 0.42f;                               // two tracks, one from each boot: they follow the flight, an even leap
        if (way > 0.4f) for (int s = -1; s <= 1; s += 2) for (int c = 0; c < 3; c++) {
            for (int i = 0; i <= 14; i++) { float f = i / 14f, left = clamp((f - dry * 1.2f) * 4 + 0.6f) * (1 - dry); m.point(s * (0.14f + 0.05f * sin(f * 5)), 0.10f + leap * sin(PI * clamp(f * 0.94f)) + (c == 0 ? 0 : 0.01f), -way + 0.2f + (way - 0.35f) * f, (c == 0 ? 0.24f : c == 1 ? 0.085f : 0.030f) * (0.35f + 0.65f * f) * (float) Math.sqrt(clamp((1 - f) * 4)), alpha(c == 2 ? WHITE : s < 0 ? SPARK_ : CYAN, left * (c == 0 ? 0.40f : 0.95f))); }
            m.ribbon(c == 0 ? SOFT : c == 1 ? STREAK : RIBBON, true, c == 0 ? 0 : 3, c == 0 ? 0.5f : -t * 0.12f);
        }
        float hold = 1 - smooth((t - 9.5f) / 2.5f); if (hold > 0.03f) for (int s = -1; s <= 1; s += 2) arc(m, t, 160 + s, s * 0.25f, high, -way, s * 0.13f, 0.40f, -0.15f, 0.30f, 0.035f * way, 0.036f, s < 0 ? SPARK_ : CYAN, hold * clamp(way * 0.5f), 14, 4);      // it does not want to let go
        else { float snap = (t - 11) / 5; for (int k = 0; k < 4; k++) twig(m, t, 164 + k, k < 2 ? 0 : 0.1f, k < 2 ? high : 0.4f, k < 2 ? -way : -0.2f, k % 2 == 0 ? 0.4f : -0.4f, 0.35f, k < 2 ? 0.7f : -0.8f, 0.026f, k % 2 == 0 ? CYAN : SPARK_, 1 - clamp(snap)); }
        float dash = span(t, 6, 7.5f, 13, 19);
        for (int k = 0; k < 8; k++) { float a = k * 0.785f + 0.3f, r = 0.55f + 0.35f * rnd(k, 141), z = 0.9f - 2.2f * frac(t * 0.13f + k * 0.4f); m.streak(SOFT, true, cos(a) * r, 1 + sin(a) * r * 0.9f, z, 0, 0, -1.5f, 0.045f, alpha(PALE, 0.9f * dash), alpha(SPARK_, 0)); }
        for (int s = -1; s <= 1; s += 2) { m.light(s * 0.13f, 0.45f, -0.25f, 0.45f, s < 0 ? SPARK_ : CYAN, dash); twig(m, t, 170 + s, s * 0.13f, 0.45f, -0.25f, s * 0.35f, 0.25f, -0.7f, 0.022f, s < 0 ? SPARK_ : CYAN, dash); }
    }

    /** The spring between pressed flat (0) and let go (1): the two states of the one mesh, mixed corner by corner into a third. */
    private static void spring(MagicMesh m, float x, float y, float z, float tall, float lean, float scale, float hot, float gone) {
        if (gone >= 1 || scale <= 0.01f) return;
        for (int i = 0; i < SparkwrightModels.SPRING.at.length; i++) SparkwrightModels.SPRING.at[i] = mix(SparkwrightModels.SPRING_FLAT.at[i], SparkwrightModels.SPRING_LONG.at[i], tall);
        thing(m, SparkwrightModels.SPRING, x, y, z, 0, cos(lean), -sin(lean), 0.4f, scale, -9, 9, 1, Math.max(hot, 0.8f * gone), hot > gone ? SPARK_ : PALE, gone);
    }
}
