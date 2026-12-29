package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** What all of Yami's pages are painted with: ink that burns. A hard black body, a violet edge behind it, a thread of pale light on one lip, dry torn ends. (The same brush as the Dimension Slash.) */
final class YamiInk {
    private static final float[][] AXES = new float[3][3];
    private YamiInk() {}
    static final int BLACK = 0xFF020103, INK = 0xFF0B0710, GREY = 0xFF3A3340, VIOLET = 0xFF6A3AA8, PALE = 0xFFE9DCFF, GLOW = 0xFF7A2BE8, DEEP = 0xFF2E0F5C, EARTH = 0xFF4A3322, TURF = 0xFF3E5A26, STONE = 0xFF6E6A70;
    static final float TAU = 6.2832f;
    static float YAW, CX, ly, lz, ny, nz, px, py, pz, ps, FLOOR = -1.44f;
    /** The way of the blade through the picture: 0 = left to right, a quarter turn = upwards. */
    static void way(float roll) { YAW = 0; CX = 0; ly = sin(roll); lz = cos(roll); ny = cos(roll); nz = -sin(roll); }
    static float len(float x, float y, float z) { return (float) Math.sqrt(x * x + y * y + z * z); }
    private static final float[] D = new float[24 * 4]; private static final int[] DC = new int[24]; private static int dots;
    /** One point of a stroke, and then the stroke (what fades gets thinner, never see-through): it always turns its flat side to the viewer, and its edge is hard, as if cut out of paper. */
    static void pt(float x, float y, float z, float half, int argb) { D[dots * 4] = x; D[dots * 4 + 1] = y; D[dots * 4 + 2] = z; float a = (argb >>> 24) / 255f; D[dots * 4 + 3] = half * a; DC[dots++] = argb | 0xFF000000; }
    static void hard(MagicMesh m) {
        for (int i = 0; i < dots; i++) { int a = Math.max(0, i - 1) * 4, b = Math.min(dots - 1, i + 1) * 4, c = i * 4; float tx = D[b] - D[a], ty = D[b + 1] - D[a + 1], tz = D[b + 2] - D[a + 2], ex = m.eye(0) - D[c], ey = m.eye(1) - D[c + 1], ez = m.eye(2) - D[c + 2], x = ty * ez - tz * ey, y = tz * ex - tx * ez, z = tx * ey - ty * ex, l = Math.min(D[c + 3], 0.075f * len(ex, ey, ez)) / Math.max(1e-4f, len(x, y, z)); m.node(D[c] - x * l, D[c + 1] - y * l, D[c + 2] - z * l, 0.5f, 0.5f, DC[i]); m.node(D[c] + x * l, D[c + 1] + y * l, D[c + 2] + z * l, 0.5f, 0.5f, DC[i]); }
        m.net(SOFT, false, 2); dots = 0;
    }
    static int edge(int o) { return o == 0 ? GLOW : o == 1 ? PALE : BLACK; }
    /** What would lie under the ground is laid onto it, along the line from the eyes of the one who looks: the cut runs on through the ground, one straight line for every viewer. */
    static void put(float x, float w, float d) { px = x; py = ly * w + ny * d; pz = lz * w + nz * d; ps = 1; if (YAW != 0) { float a = px; px = a * cos(YAW) - pz * sin(YAW); pz = a * sin(YAW) + pz * cos(YAW); } float[] c = YamiHand.cam; if (py < FLOOR && c[1] > FLOOR + 0.2f) { ps = (FLOOR - c[1]) / (py - c[1]); px = c[0] + (px - c[0]) * ps; pz = c[2] + (pz - c[2]) * ps; py = FLOOR; } }
    static void node(MagicMesh m, float x, float w, float d, float u, float v, int c) { put(x, w, d); m.node(px, py, pz, u, v, c); }
    static void point(MagicMesh m, float x, float w, float d, float half, int c) { put(x, w, d); pt(px, py, pz, half * ps, c); }
    /** One hair of the brush: a dry black line from a to b along the cut, {@code d} off its middle; thin at both ends. */
    static void hair(MagicMesh m, float x, float a, float b, float d, float half, float bend, int argb, float seed, float left) {
        for (int i = 0; i <= 7; i++) { float f = i / 7f, w = mix(a, b, f), o = d + bend * (f - 0.5f) * (f - 0.5f); point(m, x, w, o, half * (float) Math.pow(sin(3.1416f * (0.04f + 0.93f * f)), 0.6f), alpha(argb, left)); }
        hard(m);
    }

    /** A tongue of black flame: from a point, along a way that bends with the wind; wide in its lower third, torn to nothing at the tip. */
    static void tongue(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float bend, float wide, float t, int i, int argb, float left) {
        for (int q = 0; q <= 7; q++) { float f = q / 7f, w = bend * f * f + 0.10f * f * sin(f * 5 - t * 0.7f + i * 1.9f); pt(x + dx * f + w * dy * 0.35f, y + dy * f - Math.abs(w) * 0.12f, z + dz * f + w, wide * (0.35f + 2.4f * f * (1 - f)) * (1 - 0.92f * f * f), alpha(argb, left)); }
        hard(m);
    }

    /** A flung drop of ink: long in the direction it flies. */
    static void drop(MagicMesh m, float x, float y, float z, float s, float vy, float vz, float left) {
        for (int q = 0; q <= 3; q++) { float f = q / 3f; pt(x, y - vy * s * 3.5f * f, z - vz * s * 3.5f * f, s * (q == 0 ? 0.35f : q == 1 ? 1 : q == 2 ? 0.55f : 0.1f), alpha(BLACK, left)); }
        hard(m);
    }

    /** One flame: a solid body, fat at the foot, bent over like a wave, its tip whipping. {@code grow} makes it a little larger for the violet edge behind it. */
    static void flame(MagicMesh m, float x, float w0, float d0, float side, float l, float fat, float lean, float t, float seed, float rise, float grow, int argb) {
        for (int q = 0; q <= 6; q++) {
            float f = q / 6f, whip = f * f * l * (0.30f * sin(f * 3.4f - t * 0.85f + seed) + 0.12f * sin(f * 7 - t * 1.5f + seed * 2)), w = w0 + lean * l * f * f + whip, d = d0 + side * l * (f * (1 + grow * 0.10f) - 0.22f * f * f) , half = fat * (1 - f) * (1.0f + 0.75f * f + 0.18f * sin(f * 8 - t + seed)) + grow * 0.055f * (1 - 0.7f * f), up = rise * l * f * f;
            for (int j = -1; j <= 1; j += 2) { put(x, w + j * half, d - side * 0.15f * half * j * f); m.node(px, Math.max(FLOOR, py + up * ps), pz, 0.5f, 0.5f, argb); }
        }
        m.net(SOFT, false, 2);
    }

    /** A little block of the ground, turning. */
    static void clod(MagicMesh m, float x, float y, float z, float s, float a, int c, float left) {
        float ca = cos(a) * s, sa = sin(a) * s, cb = cos(a * 0.7f), sb = sin(a * 0.7f);
        float[][] e = AXES; e[0][0] = ca; e[0][1] = sa * sb; e[0][2] = sa * cb; e[1][1] = cb * s; e[1][2] = -sb * s; e[2][0] = -sa; e[2][1] = ca * sb; e[2][2] = ca * cb;
        for (int f = 0; f < 3; f++) for (int g = -1; g <= 1; g += 2) {
            float[] n = e[f], u = e[(f + 1) % 3], v = e[(f + 2) % 3]; float shade = n[1] * g / s; int k = alpha(blend(0xFF000000, c, 0.55f + 0.4f * shade), left);
            m.node(x + n[0] * g - u[0] - v[0], y + n[1] * g - u[1] - v[1], z + n[2] * g - u[2] - v[2], .5f, .5f, k); m.node(x + n[0] * g + u[0] - v[0], y + n[1] * g + u[1] - v[1], z + n[2] * g + u[2] - v[2], .5f, .5f, k);
            m.node(x + n[0] * g - u[0] + v[0], y + n[1] * g - u[1] + v[1], z + n[2] * g - u[2] + v[2], .5f, .5f, k); m.node(x + n[0] * g + u[0] + v[0], y + n[1] * g + u[1] + v[1], z + n[2] * g + u[2] + v[2], .5f, .5f, k); m.net(SOFT, false, 2);
        }
    }

    /** A slab of turf as big as a block, thrown up by its inner edge: hinge at {@code z0}, small squares of green on top, earth below. */
    static void slab(MagicMesh m, float x, float z0, float side, float l, float w, float tilt, int i, float left) {
        float c = cos(tilt), s = sin(tilt), th = 0.30f * w + 0.10f, y0 = FLOOR - 0.03f;
        for (int a = 0; a < 2; a++) for (int b = 0; b < 2; b++) { quad(m, x, z0, side, l, c, s, y0, a - 1, a, w * b / 2, w * (b + 1) / 2, 0, 0, alpha(blend(0xFF2C4419, 0xFF5C8236, rnd(i * 4 + a * 2 + b, 85)), left)); }
        quad(m, x, z0, side, l, c, s, y0, -1, 1, w, w, 0, -0.3f * th, alpha(0xFF46682A, left)); quad(m, x, z0, side, l, c, s, y0, -1, 1, w, w, -0.3f * th, -th, alpha(blend(0xFF3A2718, 0xFF5C412B, rnd(i, 86)), left));
        for (int a = -1; a <= 1; a += 2) quad(m, x, z0, side, l, c, s, y0, a, a, 0, w, 0, -th, alpha(0xFF3A2718, left));
    }
    static float turn;
    static void quad(MagicMesh m, float x, float z0, float side, float l, float c, float s, float y0, float a0, float a1, float w0, float w1, float h0, float h1, int k) {
        boolean end = a0 == a1, face = w0 == w1;
        for (int q = 0; q < 4; q++) { float a = end ? a0 : (q & 1) == 0 ? a0 : a1, w = face ? w0 : end ? ((q & 1) == 0 ? w0 : w1) : ((q & 2) == 0 ? w0 : w1), h = h0 == h1 ? h0 : (q & 2) == 0 ? h0 : h1; float u = a * l, v = -side * (w * c - h * s), C = cos(turn), S = sin(turn); m.node(x + u * C - v * S, y0 + w * s + h * c, z0 + u * S + v * C, 0.5f, 0.5f, k); }
        m.net(SOFT, false, 2);
    }

    /** Straight above or below the viewer a disc would lose its sideways direction; a small push keeps it. */
    static float off(float ex, float ey, float ez) { return Math.abs(ex) + Math.abs(ez) < 0.05f * Math.abs(ey) + 0.02f ? ex + 0.08f * Math.abs(ey) + 0.04f : ex; }
    /** A round body, always seen as a full disc: black, its rim torn; {@code grow} = how much larger the edge behind it is. */
    static void disc(MagicMesh m, float x, float y, float z, float r, float torn, float t, int salt, int argb) {
        float ey = m.eye(1) - y, ez = m.eye(2) - z, ex = off(m.eye(0) - x, ey, ez), l = Math.max(0.01f, len(ex, ey, ez)); ex /= l; ey /= l; ez /= l; float h = Math.max(0.01f, len(ex, 0, ez)), ax = -ez / h, az = ex / h, bx = -ey * az, by = ex * az - ez * ax, bz = ey * ax; int n = m.some(28, 16);
        for (int i = 0; i <= n; i++) { int j = i % n; float a = TAU * i / n, R = r * (1 + torn * (rnd(j, salt) - 0.4f + 0.35f * sin(t * 0.5f + j * 1.7f))); m.node(x, y, z, 0.5f, 0.5f, argb); m.node(x + (ax * cos(a) + bx * sin(a)) * R, y + by * sin(a) * R, z + (az * cos(a) + bz * sin(a)) * R, 0.5f, 0.5f, argb); }
        m.net(SOFT, false, 2);
    }
    /** The hard black ball: violet rim, a pale nail of light on its lower left, then nothing at all. */
    static void ball(MagicMesh m, float x, float y, float z, float r, float t, float left) {
        if (r < 0.01f) return; float ey = m.eye(1) - y, ez = m.eye(2) - z, ex = off(m.eye(0) - x, ey, ez), l = Math.max(0.01f, len(ex, ey, ez)), h = Math.max(0.01f, len(ex, 0, ez));
        ex /= l; ey /= l; ez /= l; h = Math.max(0.01f, len(ex, 0, ez)); float ax = -ez / h, az = ex / h, bx = -ey * az, by = ex * az - ez * ax, bz = ey * ax, s = 0.05f * r, cx = (ax - bx) * s, cy = -by * s, cz = (az - bz) * s;
        disc(m, x - ex * 0.02f, y - ey * 0.02f, z - ez * 0.02f, r * 1.045f + 0.02f, 0.05f, t, 201, alpha(GLOW, left)); disc(m, x + cx, y + cy, z + cz, r * 1.002f, 0, t, 202, alpha(PALE, left)); disc(m, x + ex * 0.02f, y + ey * 0.02f, z + ez * 0.02f, r, 0.015f, t, 203, alpha(BLACK, left));
    }
    /** Something long that is drawn into a point: from (a, b, far) round the point, bent, thick where it goes in. q = how far its head has come, 0..1. */
    static void drawn(MagicMesh m, float x, float y, float z, float a, float b, float far, float bend, float q, float tail, float wide, int argb, float floor) {
        for (int i = 0; i <= 7; i++) { float f = i / 7f, g = clamp(q + tail * (f - 1)), R = far * (1 - g) * (1 - 0.35f * g), A = a + bend * g * g, B = b * (1 - 0.6f * g); pt(x + cos(A) * cos(B) * R, Math.max(floor, y + sin(B) * R), z + sin(A) * cos(B) * R, wide * (0.02f + 0.98f * f) * (i == 7 ? 0.12f : 1) * smooth(q * 4), argb); }
        hard(m);
    }
    /** Short hard lines of air that run to a point. */
    static void pull(MagicMesh m, float x, float y, float z, float R, float t, int many, float left, int salt, float floor) {
        for (int i = 0, n = m.some(many, many / 2); i < n; i++) { float q = frac(t * 0.13f + rnd(i, salt)); drawn(m, x, y, z, TAU * rnd(i, salt + 1), 1.4f * (rnd(i, salt + 2) - 0.35f), R * (0.6f + 0.6f * rnd(i, salt + 3)), 0.7f, q, 0.25f, 0.030f, alpha(i % 4 == 0 ? GLOW : BLACK, left * smooth((1 - q) * 5)), floor); }
    }
    /** The way of the blade through the air stays standing as one black crescent, violet behind it. From angle k0 to k1 of the swing (0 = straight ahead), R = reach. */
    static void sweep(MagicMesh m, float t, float k0, float k1, float R, float fatness, float y0) {
        float go = ease(t / 1.7f), gone = smooth((t - 1.2f) / 2.2f); if (t < 0 || gone >= 1) return; float b = k0 + (k1 - k0) * go, a = mix(k0, b, gone * 0.9f);
        for (int o = 0; o < 3; o++) { for (int i = 0; i <= 18; i++) for (int j = 0; j <= 1; j++) { float f = i / 18f, k = mix(a, b, f), fat = sin(3.1416f * (float) Math.pow(f, 1.5f)) * (0.85f + 0.3f * rnd(i, 91)) * fatness, out = R + (o == 0 ? 0.14f : o == 1 ? 0.045f : 0) * fat, r = j == 0 ? out : out - (1.5f + 0.25f * rnd(i, 92)) * fat * (1 - 0.8f * gone), w = sin(k) * r; m.node(CX + 0.15f + cos(k) * r - 0.01f * o, y0 + ly * w, lz * w, 0.5f, 0.5f, edge(o)); } m.net(SOFT, false, 2); }
        for (int i = 0, n = m.some(8, 4); i < n; i++) { float r = R * (0.62f + 0.42f * rnd(i, 93)), e = b - 0.3f * rnd(i, 94), s = mix(a, e, 0.25f * rnd(i, 95)); for (int q = 0; q <= 8; q++) { float k = mix(s, e, q / 8f), w = sin(k) * r; pt(CX + 0.15f + cos(k) * r, y0 + ly * w, lz * w, 0.045f * sin(3.1416f * q / 8f), alpha(i % 4 == 0 ? GLOW : BLACK, 1 - gone)); } hard(m); }
    }
    /** The ground gives way: one long crooked crack that runs past the middle, two or three short ones that leave it at uneven places, and broken pieces of turf along it. a = its direction, grow and old 0..1. */
    static void crack(MagicMesh m, float X, float Z, float r, float a, float grow, float old, int salt) {
        if (grow <= 0 || old <= 0) return; float ca = cos(a), sa = sin(a);
        for (int o = 0; o < 2; o++) for (int l = 0; l < 4; l++) { float from = l == 0 ? 0 : 0.22f + 0.24f * l - 0.10f * rnd(l, salt), L = l == 0 ? 1 : (l == 2 ? 0.52f : 0.17f + 0.10f * rnd(l, salt + 1)), side = l == 2 ? -1 : 1, turn = l == 0 ? 0 : side * (0.6f + 0.4f * rnd(l, salt + 2)), g = l == 0 ? grow : clamp(grow * 2 - 1); if (g <= 0) continue; int n = l == 0 ? 14 : 6; float u0 = r * (from * 1.55f - 0.62f), v0 = bent(from, r, salt);
            for (int i = 0; i <= n; i++) { float f = i / (float) n * g, u = l == 0 ? r * (f * 1.55f - 0.62f) : u0 + r * L * f * cos(turn), v = l == 0 ? bent(f, r, salt) : v0 + r * L * f * sin(turn) + 0.10f * r * L * (rnd(i, salt + 3 + l) - 0.5f) * Math.min(1, i), w = old * ((l == 0 ? 0.15f : 0.09f) * (0.35f + 1.1f * rnd(i, salt + 8 + l)) * smooth(f * (l == 0 ? 6 : 99) + 0.1f) * (1 - (float) Math.pow(i / (float) n, 3)) + (o == 0 ? 0.035f : 0)); m.node(X + ca * u - sa * (v - w), FLOOR - 0.012f + 0.005f * o, Z + sa * u + ca * (v - w), 0.5f, 0.5f, o == 0 ? DEEP : BLACK); m.node(X + ca * u - sa * (v + w), FLOOR - 0.012f + 0.005f * o, Z + sa * u + ca * (v + w), 0.5f, 0.5f, o == 0 ? DEEP : BLACK); } m.net(SOFT, false, 2); }
        for (int i = 0, n = m.some(11, 6); i < n; i++) { float f = 0.06f + 0.86f * rnd(i, salt + 14), q = clamp((grow - f) * 5); if (q <= 0) continue; float s = i % 2 * 2 - 1, u = r * (f * 1.55f - 0.62f), w = 0.10f + 0.24f * rnd(i, salt + 15) * rnd(i, salt + 16), v = bent(f, r, salt) + s * (0.16f + w); turn = a + 0.8f * (rnd(i, salt + 17) - 0.5f); slab(m, X + ca * u - sa * v, Z + sa * u + ca * v, s, 0.10f + 0.20f * rnd(i, salt + 18), w, (0.12f + 0.55f * rnd(i, salt + 19)) * ease(q) * old, i, old); }
    }
    private static float bent(float f, float r, int salt) { float x = f * 9; int i = (int) x; return r * (0.16f * (mix(rnd(i, salt + 20), rnd(i + 1, salt + 20), x - i) - 0.5f) + 0.10f * sin(f * 3.1f)); }
    /** Turf and earth thrown up at a place: v = how hard, along (dx, dz) and to all sides. They fall back and stay lying. */
    static void thrown(MagicMesh m, float t, float x, float z, float v, float dx, int many, int salt, float left) {
        if (t <= 0 || left <= 0) return; for (int i = 0, n = m.some(many, many / 2); i < n; i++) { float a = TAU * rnd(i, salt), u = v * (0.4f + 0.7f * rnd(i, salt + 1)), s = 0.05f + 0.13f * rnd(i, salt + 2) * rnd(i, salt + 3), fly = Math.min(t, u * 62), y = Math.max(FLOOR + s * 0.7f, FLOOR + u * t * 1.3f - 0.024f * t * t); clod(m, x + (cos(a) * 0.5f * u + dx * u) * fly, y, z + sin(a) * 0.5f * u * fly, s, y > FLOOR + s ? t * 0.35f + i : i, i % 3 == 0 ? TURF : i % 3 == 1 ? EARTH : STONE, left); }
    }
    static void dust(MagicMesh m, float t, float span, float x, float y, float z, float R, float size, int many, int salt) {
        float k = t / span; if (k <= 0 || k >= 1) return; for (int i = 0; i < many; i++) { float a = TAU * (i + 0.6f * rnd(i, salt)) / many, r = R * (0.25f + 0.75f * ease(k)) * (0.8f + 0.4f * rnd(i, salt + 1)); m.sprite(CLOUD, false, x + cos(a) * r, y + size * (0.25f + 0.5f * k * rnd(i, salt + 2)), z + sin(a) * r, size * (0.6f + 0.8f * k), i * 1.3f, alpha(blend(0xFF4A3E54, 0xFF1B1622, k), 0.55f * (1 - k))); }
    }
    /** The ground split along +x from x0 to x1: a black gap, heaved slabs of turf to both sides, black fire in it. t counts from the moment it starts to run; shut 0..1 lays it down again. */
    static void split(MagicMesh m, float t, float speed, float x0, float x1, float z, float wide, int slabs, int fires, float burn, float shut, float left, int salt) {
        float far = Math.min(x1, x0 + speed * t); if (t <= 0 || left <= 0) return;
        for (int o = 0; o < 2; o++) { for (int i = 0; i <= 26; i++) for (int j = -1; j <= 1; j += 2) { float f = i / 26f, x = mix(x0, far, f), w = ((0.5f + 0.6f * rnd(i, salt + j)) * wide * (1 - 0.7f * shut) + (o == 0 ? 0.05f : 0)) * smooth(f * 6) * smooth((1 - f) * 8); m.node(x, FLOOR - 0.026f + 0.004f * o, z + j * w, 0.5f, 0.5f, alpha(o == 0 ? DEEP : BLACK, left)); } m.net(SOFT, false, 2); }
        for (int i = 0, n = m.some(slabs, slabs / 2); i < n; i++) { float f = (i + 0.9f * rnd(i, salt + 3)) / n, x = mix(x0 + 0.3f, x1, f), q = (t - (x - x0) / speed) / 2.6f; if (q <= 0) continue; float side = i % 2 == 0 ? 1 : -1, w = (0.7f + 1.9f * rnd(i, salt + 4) * rnd(i, salt + 5)) * wide * 1.6f, tilt = (0.20f + 0.75f * rnd(i, salt + 6)) * (ease(q) + 0.35f * sin(3.1416f * clamp(q))) * (1 - 0.8f * shut); turn = 1.3f * (rnd(i, salt + 7) - 0.5f); slab(m, x, z + side * (0.6f * wide + 0.3f * rnd(i, salt + 8) + w), side, 0.24f + 0.42f * rnd(i, salt + 9), w, tilt, i, left); }
        if (burn > 0) for (int o = 0; o < 2; o++) for (int i = 0, n = m.some(fires, fires / 2); i < n; i++) { float f = (i + rnd(i, salt + 10)) / n, x = mix(x0, x1, f), q = clamp((t - (x - x0) / speed) / 2); if (q <= 0) continue; tongue(m, x, FLOOR, z + wide * (rnd(i, salt + 11) - 0.5f), 0.25f, (0.4f + 0.9f * rnd(i, salt + 12)) * burn * q * (0.8f + 0.2f * sin(t * 0.8f + i * 2)), 0.2f * (rnd(i, salt + 13) - 0.5f), 0.3f * (rnd(i, salt + 14) - 0.5f), (0.09f + 0.11f * rnd(i, salt + 15)) * (o == 0 ? 1.3f : 1), t, i, o == 0 ? GLOW : BLACK, burn); }
    }
}
