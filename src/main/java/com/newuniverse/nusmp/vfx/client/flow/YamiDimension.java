package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** The Dimension Slash: darkness is ink here, laid on by a brush as long as a house. Hard black, dry torn ends, hardly any light. The cut stands open until the sword is back in its sheath. */
final class YamiDimension {
    private YamiDimension() {}
    private static final float[][] AXES = new float[3][3];
    private static final int BLACK = 0xFF020103, INK = 0xFF0B0710, GREY = 0xFF3A3340, VIOLET = 0xFF6A3AA8, PALE = 0xFFE9DCFF, GLOW = 0xFF7A2BE8, DEEP = 0xFF2E0F5C, EARTH = 0xFF4A3322, TURF = 0xFF3E5A26;
    private static final float TAU = 6.2832f;
    /** The tick the blade leaves the sheath, and the tick it is home again. */
    static final float CUT = 6.6f, CLICK = 32;
    private static float ly, lz, ny, nz;
    /** What would lie under the ground is laid onto it, along the line from the eyes of the one who looks: the cut runs on through the ground, one straight line for every viewer. */
    private static final float FLOOR = -1.44f;
    private static float px, py, pz, ps;
    private static void put(float x, float w, float d) { px = x; py = ly * w + ny * d; pz = lz * w + nz * d; ps = 1; float[] c = YamiHand.cam; if (py < FLOOR && c[1] > FLOOR + 0.2f) { ps = (FLOOR - c[1]) / (py - c[1]); px = c[0] + (px - c[0]) * ps; pz = c[2] + (pz - c[2]) * ps; py = FLOOR; } }
    private static void node(MagicMesh m, float x, float w, float d, float u, float v, int c) { put(x, w, d); m.node(px, py, pz, u, v, c); }
    private static void point(MagicMesh m, float x, float w, float d, float half, int c) { put(x, w, d); m.point(px, py, pz, half * ps, c); }

    static void cast(MagicMesh m, float t, float dur, float len, float p) {
        float r = YamiHand.roll; ly = sin(r); lz = cos(r); ny = cos(r); nz = -sin(r);
        stance(m, t);
        if (t > CUT - 0.4f && t < CUT + 3) sweep(m, t - CUT + 0.4f);
        if (t > CUT && t < CUT + 6) stroke(m, t - CUT, len, p);
        if (t > CUT + 1.6f) rift(m, t, len + 0.9f, p);
        ground(m, t - CUT, len, p);
        if (t > CLICK - 0.4f) shut(m, t - CLICK, dur - CLICK, len + 0.9f, p);
        
    }

    /** One hair of the brush: a dry black line from a to b along the cut, {@code d} off its middle; thin at both ends. */
    private static void hair(MagicMesh m, float x, float a, float b, float d, float half, float bend, int argb, float seed, float left) {
        for (int i = 0; i <= 7; i++) { float f = i / 7f, w = mix(a, b, f), o = d + bend * (f - 0.5f) * (f - 0.5f); point(m, x, w, o, half * (float) Math.pow(sin(3.1416f * (0.04f + 0.93f * f)), 0.6f), alpha(argb, left)); }
        m.ribbon(LICK, false, 1.6f, seed);
    }

    /** A tongue of black flame: from a point, along a way that bends with the wind; wide in its lower third, torn to nothing at the tip. */
    private static void tongue(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float bend, float wide, float t, int i, int argb, float left) {
        for (int q = 0; q <= 7; q++) { float f = q / 7f, w = bend * f * f + 0.10f * f * sin(f * 5 - t * 0.7f + i * 1.9f); m.point(x + dx * f + w * dy * 0.35f, y + dy * f - Math.abs(w) * 0.12f, z + dz * f + w, wide * (0.35f + 2.4f * f * (1 - f)) * (1 - 0.92f * f * f), alpha(argb, left)); }
        m.ribbon(LICK, false, 1.1f, i * 0.37f - t * 0.13f);
    }

    // ------------------------------------------------------------------ hand on the grip: the dark is drawn in from everywhere and stands up out of the sheath like a black fire, higher than a house
    private static void stance(MagicMesh m, float t) {
        float k = ease(t / 5.5f), left = 1 - smooth((t - CUT) / 1.4f), whip = Math.max(0, t - CUT + 0.4f), hx = .30f, hy = .99f - 1.5f, hz = -.20f;
        if (left <= 0) return;
        for (int o = 0; o < 2; o++) for (int i = 0, n = m.some(13, 7); i < n; i++) {      // the black fire over his left shoulder, a thin edge of blood round it
            float l = (2.2f + 3.6f * rnd(i, 1)) * k, a = 1.6f * (rnd(i, 2) - 0.5f), b = 1.3f * (rnd(i, 3) - 0.5f); tongue(m, hx - 0.55f + 0.25f * b, hy - 0.15f, hz - 0.45f + 0.3f * a, (-1.1f + b) * l * 0.42f + whip * 2.2f, l * (1 - 0.35f * whip), (-0.45f + a) * l * 0.36f, 0.5f * (rnd(i, 4) - 0.5f) * l, (0.24f + 0.30f * rnd(i, 5)) * k * (o == 0 ? 1.16f : 1), t, i, o == 0 ? GLOW : BLACK, left); }
        for (int o = 0; o < 2; o++) for (int i = 0, n = m.some(11, 6); i < n; i++) {      // it creeps into his sight from the left and from below
            float z = -0.75f - 1.1f * rnd(i, 7), l = (0.7f + 1.5f * rnd(i, 8)) * k; tongue(m, 1.7f + 0.9f * rnd(i, 9), -1.44f, z, 0.25f, l * (0.5f - 0.5f * z), 0.28f * l * (rnd(i, 10) - 0.3f), 0.35f * (rnd(i, 11) - 0.3f), (0.10f + 0.13f * rnd(i, 12)) * k * (o == 0 ? 1.2f : 1), t * 1.2f, i + 20, o == 0 ? DEEP : BLACK, left); }
        for (int i = 0, n = m.some(18, 8); i < n; i++) {                                  // the ground under him bleeds ink towards his feet
            float a = TAU * (i + 0.6f * rnd(i, 1)) / n, far = (1.0f + 2.4f * rnd(i, 2)) * (1.15f - k), l = 1.2f + 2.0f * rnd(i, 3);
            for (int q = 0; q <= 6; q++) { float f = q / 6f, R = Math.max(0.15f, far + l * f * (1 - 0.5f * k)), g = a + 0.35f * f * f + 0.12f * sin(f * 6 + i); m.point(cos(g) * R, -1.46f + 0.08f * (1 - f) * k, sin(g) * R, 0.17f * (1 - f) * (0.5f + f), alpha(BLACK, left * k)); }
            m.ribbon(LICK, false, 0.9f, -t * 0.1f + i * 0.3f);
        }
        for (int i = 0, n = m.some(18, 8); i < n; i++) {                                  // the air is pulled in: short hard lines that run to the sheath
            float q = frac(t * 0.17f + rnd(i, 13)), a = TAU * rnd(i, 14), b = 1.5f * rnd(i, 15) - 0.3f, R0 = 4.2f * (1 - q) * (1 - q) + 0.25f, R1 = R0 + 0.9f * (1 - q) + 0.1f, x = cos(a) * cos(b), y = sin(b), z = sin(a) * cos(b);
            for (int o = 0; o <= 3; o++) { float R = mix(R0, R1, o / 3f); m.point(hx + x * R, Math.max(-1.4f, hy + y * R), hz + z * R, 0.022f * (o == 0 || o == 3 ? 0.1f : 1), alpha(i % 4 == 0 ? GLOW : BLACK, left * k * smooth(q * 5) * smooth((1 - q) * 5))); } m.ribbon(SOFT, false, 0, 0.5f);
        }
    }

    // ------------------------------------------------------------------ the draw itself: the blade's way through the air stays standing as one black crescent with a white edge
    private static void sweep(MagicMesh m, float t) {
        float k0 = -1.35f, k1 = k0 + 2.6f * ease(t / 1.7f), gone = smooth((t - 1.0f) / 1.9f); if (gone >= 1) return;
        k0 = mix(k0, k1 - 0.2f, gone);
        for (int o = 0; o < 3; o++) {
            for (int i = 0; i <= 18; i++) for (int j = 0; j <= 1; j++) { float f = i / 18f, a = mix(k0, k1, f), fat = sin(3.1416f * (float) Math.pow(f, 1.5f)) * (0.85f + 0.3f * rnd(i, 91)), out = 2.75f + (o == 0 ? 0.14f : o == 1 ? 0.045f : 0) * fat, R = j == 0 ? out : out - (1.5f + 0.25f * rnd(i, 92)) * fat * (1 - 0.8f * gone); float w = sin(a) * R; m.node(0.15f + cos(a) * R - 0.01f * o, -0.12f + ly * w, 0.12f + lz * w, 0.5f, 0.5f, alpha(o == 0 ? GLOW : o == 1 ? PALE : BLACK, 1)); }
            m.net(SOFT, false, 2);
        }
    }

    // ------------------------------------------------------------------ the stroke: the crescent let go, growing until it is wider than the view, dead centre
    private static void stroke(MagicMesh m, float t, float len, float p) {
        float go = ease(t / 2.6f), head = 1.5f + (len - 1.1f) * go, left = 1 - smooth((t - 2.6f) / 2.2f), h = (1.9f + 0.50f * head) * p * 0.72f, body = (0.20f + 0.062f * head) * p * 0.75f, sweep = ease(t / 0.9f), hook = 0.16f * head;
        if (left <= 0) return;
        float a = -h, b = mix(-h, h, sweep);
        for (int o = 0; o < 3; o++) {
            for (int i = 0; i <= 24; i++) for (int j = -1; j <= 1; j += 2) { float f = i / 24f, s = f * 2 - 1, w = mix(a, b, f), d = j * body * (float) Math.pow(Math.max(0, 1 - s * s), 0.9f) * (0.86f + 0.28f * rnd(i, 11 + j)) * (o == 0 ? 1.22f : o == 1 ? 1.06f : 1); node(m, head - hook * s * s - 0.02f * o, w, d, 0.5f, 0.5f, alpha(o == 0 ? GLOW : o == 1 ? PALE : BLACK, left)); }
            m.net(SOFT, false, 2);
        }
        for (int i = 0, n = m.some(22, 12); i < n; i++) {
            float d = (rnd(i, 12) - 0.5f) * 2 * body * (0.8f + 1.4f * rnd(i, 13)), s0 = a + h * 0.5f * rnd(i, 14), s1 = b + h * (0.35f * rnd(i, 15) - 0.15f);
            if (s1 > s0 + 0.3f) hair(m, head + 0.05f - hook * 0.3f, s0, s1, d, (0.03f + 0.08f * rnd(i, 16)) * (0.5f + 0.05f * head), 0.2f * d, i % 7 == 0 ? GLOW : BLACK, i * 0.37f, left);
        }
        for (int o = 0; o < 2; o++) for (int i = 0, n = m.some(20, 12); i < n; i++) {     // what it tears along with it: tongues of ink, back towards him and off the end of the cut
            float s = (1.9f * rnd(i, 17) - 0.95f) * sweep, side = i % 2 == 0 ? 1 : -1, back = (1.5f + 4.5f * rnd(i, 18)) * go, l = (0.6f + 1.9f * rnd(i, 19)) * (0.4f + 0.05f * head), lipd = body * (float) Math.pow(1 - s * s, 0.9f);
            for (int q = 0; q <= 6; q++) { float f = q / 6f, d = side * (lipd * 0.6f + l * (0.75f * f - 0.35f * f * f)) + 0.12f * f * sin(f * 6 + i + t * 2); point(m, head - hook * s * s - back * f - 0.04f * o, s * h + 1.3f * l * f, d, (0.10f + 0.035f * head) * (0.6f + 0.8f * rnd(i, 20)) * (1 - f) * (0.55f + 0.9f * f) * (o == 0 ? 1.2f : 1), alpha(o == 0 ? GLOW : BLACK, left)); }
            m.ribbon(SOFT, false, 0, 0.5f);
        }
        for (int i = 0, n = m.some(24, 12); i < n; i++) {
            float s = 2 * rnd(i, 21) - 1, d = (rnd(i, 22) - 0.5f) * (1.6f + 2.0f * t) * p, w = s * h + 0.8f * t * rnd(i, 23); drop(m, head - 1.5f * rnd(i, 24) * go, ly * w + ny * d - 0.05f * t * t, lz * w + nz * d, 0.06f + 0.14f * rnd(i, 25), ly, lz, left);
        }
    }

    /** A flung drop of ink: long in the direction it flies. */
    private static void drop(MagicMesh m, float x, float y, float z, float s, float vy, float vz, float left) {
        for (int q = 0; q <= 3; q++) { float f = q / 3f; m.point(x, y - vy * s * 3.5f * f, z - vz * s * 3.5f * f, s * (q == 0 ? 0.35f : q == 1 ? 1 : q == 2 ? 0.55f : 0.1f), alpha(BLACK, left)); }
        m.ribbon(SOFT, false, 0, 0.5f);
    }

    // ------------------------------------------------------------------ the wound: wide where he aimed, sharp as a blade at both ends, black fire on its lips
    private static float lip(float s) { return (float) Math.pow(Math.max(0, 1 - s * s), 1.7f); }
    private static float torn(float s, int i, int side) { return 0.84f + 0.22f * rnd(i, 33 + side) + 0.10f * sin(s * 11 + side * 2); }

    /** One flame: a solid body, fat at the foot, bent over like a wave, its tip whipping. {@code grow} makes it a little larger for the violet edge behind it. */
    private static void flame(MagicMesh m, float x, float w0, float d0, float side, float l, float fat, float lean, float t, float seed, float rise, float grow, int argb) {
        for (int q = 0; q <= 6; q++) {
            float f = q / 6f, whip = f * f * l * (0.30f * sin(f * 3.4f - t * 0.85f + seed) + 0.12f * sin(f * 7 - t * 1.5f + seed * 2)), w = w0 + lean * l * f * f + whip, d = d0 + side * l * (f * (1 + grow * 0.10f) - 0.22f * f * f) , half = fat * (1 - f) * (1.0f + 0.75f * f + 0.18f * sin(f * 8 - t + seed)) + grow * 0.055f * (1 - 0.7f * f), up = rise * l * f * f;
            for (int j = -1; j <= 1; j += 2) { put(x, w + j * half, d - side * 0.15f * half * j * f); m.node(px, Math.max(FLOOR, py + up * ps), pz, 0.5f, 0.5f, argb); }
        }
        m.net(SOFT, false, 2);
    }

    /** The wound burns: flames shoulder to shoulder on both lips, the upper ones climb, the lower ones pour down like something heavy. All violet edges first, then all the black: one body of fire. */
    private static void fire(MagicMesh m, float t, float x, float L, float wide, float open, float p) {
        for (int o = 0; o < 2; o++) for (int i = 0, n = m.some(38, 20); i < n; i++) {
            boolean over = i % 3 != 2; float side = over ? 1 : -1, s = 1.86f * frac(i * 0.618f + 0.05f * rnd(i, 34)) - 0.95f, wall = (float) Math.sqrt(lip(s)), gust = 0.5f + 0.5f * sin(s * 8.5f - t * 0.22f + (over ? 0 : 2)) , crowd = 0.30f + 0.95f * gust * gust, beat = 0.86f + 0.12f * sin(t * 0.62f + i * 2.3f) + 0.08f * sin(t * 1.27f + i * 1.1f);
            float l = (1.0f + 1.5f * rnd(i, 35)) * crowd * beat * p * open * (0.20f + 0.80f * wall) * (over ? 1 : 0.85f), fat = (0.42f + 0.34f * rnd(i, 36)) * (0.55f + 0.45f * crowd) * p * open * (0.25f + 0.75f * wall);
            flame(m, x - 0.02f * o, s * L, side * lip(s) * wide * 0.62f, side, l, fat, 0.9f + 0.8f * rnd(i, 37), t, i * 2.1f, side * ny > 0 ? 0.30f : -0.12f, o == 0 ? 1 : 0, o == 0 ? GLOW : BLACK);
        }
        for (int i = 0, n = m.some(16, 8); i < n; i++) {                                  // inside the black a darker violet licks along
            float side = i % 2 == 0 ? 1 : -1, s = 1.5f * rnd(i, 38) - 0.75f, wall = lip(s); flame(m, x - 0.06f, s * L, side * wall * wide * 0.55f, side, (0.5f + 0.9f * rnd(i, 39)) * p * open * wall, 0.17f * p * open * wall, 1.3f, t * 1.2f, i * 3.3f, side * ny > 0 ? 0.5f : -0.2f, 0, DEEP);
        }
        for (int i = 0, n = m.some(18, 10); i < n; i++) {                                 // tips tear off and burn out on their way up
            float q = frac(t * (0.05f + 0.03f * rnd(i, 46)) + rnd(i, 47)), s = 1.7f * rnd(i, 48) - 0.85f, side = i % 3 == 0 ? -1 : 1, l = (0.25f + 0.55f * rnd(i, 49)) * p * open * (1 - q); if (l < 0.03f) continue;
            flame(m, x - 0.04f, s * L + 1.6f * q, side * (lip(s) * wide + (0.8f + 2.4f * q) * p), side, l, l * 0.30f, 1.3f, t * 1.4f, i * 1.7f, 0.4f, 0, i % 4 == 0 ? GLOW : BLACK);
        }
    }

    private static void rift(MagicMesh m, float t, float x, float p) {
        float in = ease((t - CUT - 1.6f) / 1.6f), close = smooth((t - CLICK + 0.3f) / 0.9f), open = in * (1 - close), L = 9.5f * p * in, wide = (1.12f + 0.06f * sin(t * 0.45f)) * p * open;
        if (close >= 1) return;
        for (int i = 0, n = m.some(16, 8); i < n; i++) {                                  // smoke as heavy as tar sinks out of it
            float s = 1.7f * rnd(i, 31) - 0.85f, q = frac(t * 0.030f + rnd(i, 32)), side = i % 2 == 0 ? 1 : -1, d = side * (lip(s) * wide * 0.7f + 0.8f * q * p), w = s * L;
            put(x + 0.25f, w, d); m.sprite(SMOKE, false, px, Math.max(-1.1f, py - 1.6f * q * q), pz, (0.7f + 1.3f * q) * p * 0.7f * (0.35f + 0.65f * lip(s)), i * 1.7f + t * 0.02f * side, alpha(BLACK, open * 0.8f * smooth(q * 7) * (1 - q)));
        }
        for (int o = 0; o < 3; o++) {                                                     // violet, a white hair of light on the upper lip only, then nothing at all
            for (int i = 0; i <= 40; i++) for (int j = -1; j <= 1; j += 2) { float s = i / 20f - 1, w = s * L, d = j * (lip(s) * wide * torn(s, i, j) + (o == 0 ? 0.13f : o == 1 ? (j > 0 ? 0.055f + 0.05f * rnd(i, 37) : -0.02f) : 0) * p * (float) Math.sqrt(lip(s))); node(m, x - 0.03f * o - 0.02f, w, d, 0.5f, 0.5f, alpha(o == 0 ? GLOW : o == 1 ? PALE : BLACK, 1)); }
            m.net(SOFT, false, 2);
        }
        fire(m, t, x - 0.13f, L, wide, open, p);
        for (int i = 0, n = m.some(9, 5); i < n; i++) { float s = 1.1f * rnd(i, 38) - 0.55f, q = frac(t * 0.045f + rnd(i, 39)), l = 1.6f * p * (1 - q), d = (rnd(i, 40) - 0.5f) * 1.1f * wide * lip(s) * (1 - q); hair(m, x - 0.12f, s * L * (1 - q) - l, s * L * (1 - q) + l, d, 0.05f * p * (1 - q), 0, DEEP, i, open * smooth(q * 5)); }      // deep inside something still moves
        for (int i = 0, n = m.some(20, 10); i < n; i++) {                                 // dry hairs of the brush, some run far past the ends
            float s = 1.9f * rnd(i, 41) - 0.95f, side = i % 2 == 0 ? 1 : -1, d = side * (lip(s) * wide * (0.95f + 0.6f * rnd(i, 42)) + 0.12f * p * rnd(i, 43)), l = (0.8f + 2.4f * rnd(i, 44)) * p * in, w = s * L, creep = 0.35f * sin(t * 0.08f + i);
            hair(m, x - 0.09f, w - l + creep, w + l + creep, d, (0.025f + 0.085f * rnd(i, 45)) * p, -0.5f * side * wide * lip(s), BLACK, i * 0.37f, open);
        }
        for (int i = 0, n = m.some(15, 8); i < n; i++) {                                 // whole pieces of the ground lift off and are swallowed
            float q = frac(t * (0.030f + 0.02f * rnd(i, 51)) + rnd(i, 52)), a = TAU * rnd(i, 53), R = (1 - q * q) * (3.0f + 2.5f * rnd(i, 54)) * p * 0.8f, s = 1.2f * rnd(i, 55) - 0.6f, w = s * L * 0.7f;
            clod(m, x - 2.5f * (1 - q), Math.max(-1.35f, ly * w + sin(a) * R), lz * w + cos(a) * R, (0.07f + 0.17f * rnd(i, 56) * rnd(i, 58)) * (1 - 0.7f * q * q), t * (0.1f + 0.2f * rnd(i, 57)) + i, i % 3 == 0 ? TURF : i % 3 == 1 ? EARTH : 0xFF6E6A70, open * smooth(q * 6));
        }
    }

    /** A little block of the ground, turning. */
    private static void clod(MagicMesh m, float x, float y, float z, float s, float a, int c, float left) {
        float ca = cos(a) * s, sa = sin(a) * s, cb = cos(a * 0.7f), sb = sin(a * 0.7f);
        float[][] e = AXES; e[0][0] = ca; e[0][1] = sa * sb; e[0][2] = sa * cb; e[1][1] = cb * s; e[1][2] = -sb * s; e[2][0] = -sa; e[2][1] = ca * sb; e[2][2] = ca * cb;
        for (int f = 0; f < 3; f++) for (int g = -1; g <= 1; g += 2) {
            float[] n = e[f], u = e[(f + 1) % 3], v = e[(f + 2) % 3]; float shade = n[1] * g / s; int k = alpha(blend(0xFF000000, c, 0.55f + 0.4f * shade), left);
            m.node(x + n[0] * g - u[0] - v[0], y + n[1] * g - u[1] - v[1], z + n[2] * g - u[2] - v[2], .5f, .5f, k); m.node(x + n[0] * g + u[0] - v[0], y + n[1] * g + u[1] - v[1], z + n[2] * g + u[2] - v[2], .5f, .5f, k);
            m.node(x + n[0] * g - u[0] + v[0], y + n[1] * g - u[1] + v[1], z + n[2] * g - u[2] + v[2], .5f, .5f, k); m.node(x + n[0] * g + u[0] + v[0], y + n[1] * g + u[1] + v[1], z + n[2] * g + u[2] + v[2], .5f, .5f, k); m.net(SOFT, false, 2);
        }
    }

    // ------------------------------------------------------------------ the guard meets the sheath: the wound claps shut, a thread of light runs out along it, the last ink falls
    private static void shut(MagicMesh m, float t, float span, float x, float p) {
        if (t < 0) return;
        float L = 9.5f * p, thin = 1 - smooth((t - 0.5f) / 2.6f), k = clamp(t / span), run = ease(t / 2.4f);
        if (thin > 0) for (int o = 0; o < 3; o++) { for (int i = 0; i <= 24; i++) { float s = i / 12f - 1, w = s * L * (1 - 0.15f * run); point(m, x - 0.05f * o, w, 0, (o == 0 ? 0.26f : o == 1 ? 0.17f : 0.045f) * lip(s) * thin, alpha(o == 0 ? GLOW : o == 1 ? BLACK : PALE, 1)); } m.ribbon(SOFT, false, 0, 0.5f); }
        for (int i = 0, n = m.some(30, 14); i < n; i++) {
            float s = 1.9f * rnd(i, 61) - 0.95f, side = i % 2 == 0 ? 1 : -1, v = (0.2f + 1.1f * rnd(i, 62)) * p, d = side * v * ease(k * 1.7f), w = s * L, y = ly * w + ny * d - 6.5f * k * k * (0.6f + rnd(i, 63));
            put(x, w, 0); if (ps < 1) continue; drop(m, x - 0.8f * k * rnd(i, 64), Math.max(-1.44f, y), lz * w + nz * d, (0.04f + 0.08f * rnd(i, 65)) * (1 - 0.4f * k), ny * side * (1 - k) - 0.9f * k, nz * side * (1 - k), 1 - smooth((k - 0.55f) / 0.4f));
        }
    }

    /** A slab of turf as big as a block, thrown up by its inner edge: hinge at {@code z0}, small squares of green on top, earth below. */
    private static void slab(MagicMesh m, float x, float z0, float side, float l, float w, float tilt, int i, float left) {
        float c = cos(tilt), s = sin(tilt), th = 0.30f * w + 0.10f, y0 = -1.47f;
        for (int a = 0; a < 2; a++) for (int b = 0; b < 2; b++) { quad(m, x, z0, side, l, c, s, y0, a - 1, a, w * b / 2, w * (b + 1) / 2, 0, 0, alpha(blend(0xFF2C4419, 0xFF5C8236, rnd(i * 4 + a * 2 + b, 85)), left)); }
        quad(m, x, z0, side, l, c, s, y0, -1, 1, w, w, 0, -0.3f * th, alpha(0xFF46682A, left)); quad(m, x, z0, side, l, c, s, y0, -1, 1, w, w, -0.3f * th, -th, alpha(blend(0xFF3A2718, 0xFF5C412B, rnd(i, 86)), left));
        for (int a = -1; a <= 1; a += 2) quad(m, x, z0, side, l, c, s, y0, a, a, 0, w, 0, -th, alpha(0xFF3A2718, left));
    }
    private static float turn;
    private static void quad(MagicMesh m, float x, float z0, float side, float l, float c, float s, float y0, float a0, float a1, float w0, float w1, float h0, float h1, int k) {
        boolean end = a0 == a1, face = w0 == w1;
        for (int q = 0; q < 4; q++) { float a = end ? a0 : (q & 1) == 0 ? a0 : a1, w = face ? w0 : end ? ((q & 1) == 0 ? w0 : w1) : ((q & 2) == 0 ? w0 : w1), h = h0 == h1 ? h0 : (q & 2) == 0 ? h0 : h1; float u = a * l, v = -side * (w * c - h * s), C = cos(turn), S = sin(turn); m.node(x + u * C - v * S, y0 + w * s + h * c, z0 + u * S + v * C, 0.5f, 0.5f, k); }
        m.net(SOFT, false, 2);
    }

    // ------------------------------------------------------------------ the ground: split from his feet to the target, whole blocks of turf heaved up on both sides, black fire in the gap
    private static void ground(MagicMesh m, float t, float len, float p) {
        float run = clamp((t - 0.4f) / 2.4f), left = 1 - smooth((t - 31) / 7), far = 1.6f + (len + 1.2f) * run;
        if (run <= 0 || left <= 0) return;
        for (int i = 0; i <= 26; i++) for (int j = -1; j <= 1; j += 2) { float f = i / 26f, x = mix(1.6f, far, f), w = (0.14f + 0.16f * rnd(i, 80 + j)) * p * 0.8f * smooth(f * 6) * smooth((1 - f) * 8); m.node(x, -1.468f, j * w, 0.5f, 0.5f, alpha(BLACK, left)); }
        m.net(SOFT, false, 2);
        for (int i = 0, n = m.some(20, 10); i < n; i++) {
            float f = (i + 0.9f * rnd(i, 81)) / n, q = (t - 0.4f - 2.4f * f) / 2.6f; if (q <= 0) continue; float side = rnd(i, 93) < 0.5f ? 1 : -1, w = 0.28f + 0.75f * rnd(i, 82) * rnd(i, 94), tilt = (0.20f + 0.75f * rnd(i, 83)) * (ease(q) + 0.35f * sin(3.1416f * clamp(q))) * (1 - 0.75f * smooth((t - (CLICK - CUT)) / 5));
            turn = 1.3f * (rnd(i, 95) - 0.5f); slab(m, mix(2.2f, len, f), side * (0.14f + 0.35f * rnd(i, 96) + w), side, 0.24f + 0.42f * rnd(i, 84), w, tilt, i, left);
        }
        float burn = smooth((t - 3) / 3) * (1 - smooth((t - (CLICK - CUT) + 1) / 1.5f));
        if (burn > 0) for (int o = 0; o < 2; o++) for (int i = 0, n = m.some(16, 8); i < n; i++) { float f = (i + rnd(i, 87)) / n; tongue(m, mix(2.0f, len, f), -1.45f, 0.1f * (rnd(i, 88) - 0.5f), 0.15f, (0.30f + 0.75f * rnd(i, 89)) * burn * (0.8f + 0.2f * sin(t * 0.8f + i * 2)), 0.15f * (rnd(i, 90) - 0.5f), 0.2f * (rnd(i, 91) - 0.5f), (0.08f + 0.10f * rnd(i, 92)) * (o == 0 ? 1.3f : 1), t, i, o == 0 ? GLOW : BLACK, burn); }
        for (int i = 0, n = m.some(18, 10); i < n; i++) {
            float f = (i + rnd(i, 81)) / n, q = t - 0.4f - 2.4f * f; if (q <= 0) continue;
            float side = i % 2 == 0 ? 1 : -1, v = 0.18f + 0.22f * rnd(i, 82), s = 0.05f + 0.10f * rnd(i, 84), y = Math.max(-1.46f + s * 0.8f, -1.42f + v * q * 1.4f - 0.024f * q * q), z = side * (0.3f + 0.09f * Math.min(q, v * 70) * (0.5f + rnd(i, 83)));
            clod(m, mix(1.8f, len, f), y, z, s, y > -1.40f + s ? q * 0.35f + i : i, i % 2 == 0 ? TURF : EARTH, left);
        }
        for (int i = 0, n = m.some(15, 8); i < n; i++) { float f = (i + rnd(i, 86)) / n, q = (t - 0.4f - 2.4f * f) / 11; if (q <= 0 || q >= 1) continue; float side = i % 2 == 0 ? 1 : -1; m.sprite(CLOUD, false, mix(1.9f, len, f), -1.1f + 0.7f * q, side * (0.3f + 2.4f * ease(q)), 0.45f + 1.1f * q, i, alpha(blend(0xFF3A2E44, 0xFF17121E, q), 0.6f * (1 - q))); }
    }
}
