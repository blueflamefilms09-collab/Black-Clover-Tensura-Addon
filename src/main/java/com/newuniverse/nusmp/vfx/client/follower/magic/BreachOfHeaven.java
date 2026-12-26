package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * Breach of Heaven: an arrow of light is nocked and drawn through a barrel of sky signs, shoots off as a thin lance in wind and vapour, the line it flew along is pulled up and tears open into a long rift of starry light,
 * curtains of light and spears fall out of it, and golden thread sews it shut from both ends.
 */
final class BreachOfHeaven {
    private static final int WHITE = 0xFFFFFBEE, PALE = 0xFFFFEFC2, GOLD = 0xFFFFBE46, AMBER = 0xFFE08A22, ICE = 0xFFBFE4FF, AZURE = 0xFF4C9CFF, DEEP = 0xFF2446C8, NIGHT = 0xFF14236A;
    private static final float X = -0.38f, Y = 1.45f, FIST = 0.57f, SHOT = 14, END = 11.6f, NEAR = 2.2f, FAR = 12.4f;
    /** The rift is a jagged line of N steps: how far each corner lies off the line, how far it gapes there to one side and to the other, how wide the calm middle is, and where along it the corner is. */
    private static final int N = 26;
    private static final float[] OFF = new float[N + 1], HIGH = new float[N + 1], DOWN = new float[N + 1], CALM = new float[N + 1], ALONG = new float[N + 1];
    static {
        for (int i = 0; i <= N; i++) {
            float f = i / (float) N, w = (float) Math.pow(Math.max(0, Math.sin(Math.PI * f)), 0.75);
            OFF[i] = (rnd(i, 41) - 0.5f) * 0.55f;
            HIGH[i] = w * (0.6f + 0.6f * rnd(i, 42));
            DOWN[i] = w * (0.6f + 0.6f * rnd(i, 44));
            CALM[i] = w * 0.62f;
            ALONG[i] = i == 0 || i == N ? f : f + (rnd(i, 43) - 0.5f) * 0.9f / N;
        }
    }
    /** Worked out anew every frame (render thread only): the eye, the corners of the rift, the direction across it as you see it, how wide it is open. */
    private static float ex, ey, ez;
    private static final float[] RX = new float[N + 1], RZ = new float[N + 1], SX = new float[N + 1], SY = new float[N + 1], SZ = new float[N + 1], VX = new float[N + 1], VY = new float[N + 1], VZ = new float[N + 1], TOP = new float[N + 1], LOW = new float[N + 1], QY = new float[N + 1], QW = new float[N + 1];

    private BreachOfHeaven() {}

    static void draw(MagicMesh m, float t) {
        if (t >= 46) return;
        eye(m);
        bow(m, t);
        lance(m, t);
        strike(m, t);
        if (t > SHOT + 1) {
            place(t);
            rift(m, t);
            thread(m, t);
            curtains(m, t);
            spears(m, t);
            feathers(m, t);
        }
    }

    /** Where you stand: read off one black (so unseen) light under the ground, that the kit pushes away from the eye. */
    private static void eye(MagicMesh m) {
        float px = 0, py = -6, pz = -6, back = 6;
        int q = m.quads() * 12;
        m.halo(px, py, pz, back, 1, 0x04000000);
        float[] p = m.pos;
        float a = p[q + 3] - p[q], b = p[q + 4] - p[q + 1], c = p[q + 5] - p[q + 2], k = Math.max(1e-4f, (float) Math.sqrt(a * a + b * b + c * c) / 2 - 1);
        ex = px - ((p[q] + p[q + 6]) / 2 - px) / k;
        ey = py - ((p[q + 1] + p[q + 7]) / 2 - py) / k;
        ez = pz - ((p[q + 2] + p[q + 8]) / 2 - pz) / k;
    }

    // ------------------------------------------------------------------ the draw
    /** The arrow of light in the bow, the string to the drawing hand, feathers of light flowing into it and the barrel of signs. All of it hangs on the line the bow arm points along. */
    private static void bow(MagicMesh m, float t) {
        float arm = (float) Math.toRadians(t < 5 ? mix(34, 128, smooth(t / 5)) : t < SHOT ? mix(128, 90, smooth((t - 7) / 4)) : 90), dy = -cos(arm), dz = sin(arm), uy = dz, uz = -dy;      // dy, dz along the arrow, uy, uz up across it
        float hy = 1.375f + 0.575f * dy + 0.09f * uy, hz = 0.575f * dz + 0.09f * uz, pull = smooth((t - 6) / 5), on = smooth((t - 2.5f) / 2.5f), loose = t - SHOT;
        if (loose < 0) {
            float tail = 0.12f + 0.24f * pull, tip = 0.8f, hum = 1 + 0.12f * sin(t * 2.6f) * pull, full = smooth((t - 9) / 4);
            float ny = hy - dy * tail, nz = hz - dz * tail;
            for (int s = -1; s <= 1; s += 2) {                         // the string of light, from the horns of the bow to the hand
                m.point(X, hy - 0.09f * uy - dy * 0.3f + uy * 0.8f * s, hz - 0.09f * uz - dz * 0.3f + uz * 0.8f * s, 0.05f, alpha(GOLD, on));
                m.point(X + 0.06f, ny, nz, 0.05f, alpha(WHITE, on));
                m.ribbon(RIBBON, true, 0.6f, 0);
            }
            for (int k = 0; k < 2; k++) {                              // the shaft: a gold burr round a white thread
                m.point(X, ny, nz, k == 0 ? 0.13f * hum : 0.05f, alpha(k == 0 ? GOLD : WHITE, on));
                m.point(X, hy + dy * tip * 0.5f, hz + dz * tip * 0.5f, k == 0 ? 0.17f * hum : 0.06f, alpha(k == 0 ? GOLD : WHITE, on));
                m.point(X, hy + dy * (tip + 0.35f), hz + dz * (tip + 0.35f), k == 0 ? 0.10f : 0.05f, alpha(k == 0 ? AMBER : WHITE, on));
                m.ribbon(RIBBON, true, 0.8f, -t * 0.12f);
            }
            if (on > 0) m.shard(X, hy + dy * tip, hz + dz * tip, 0, dy * 0.55f, dz * 0.55f, 0.09f * on * hum, t * 0.05f, alpha(PALE, on));
            float run = frac(t * 0.22f), gy = hy + dy * mix(-tail, tip + 0.4f, run), gz = hz + dz * mix(-tail, tip + 0.4f, run);      // light runs along it
            m.sprite(SPARK, true, X, gy, gz, 0.32f * on, t * 0.1f, alpha(WHITE, on * sin(3.14f * run)));
            m.light(X, hy + dy * (tip + 0.3f), hz + dz * (tip + 0.3f), 0.5f + 0.55f * full, GOLD, 0.8f * on);
            if (full > 0) m.sprite(SPARK, true, X, hy + dy * (tip + 0.45f), hz + dz * (tip + 0.45f), (0.7f + 0.15f * sin(t * 3)) * full, 0, alpha(PALE, full));
            for (int i = 0; i < 12; i++) {                               // threads of sky wind into the point
                float e = (t - 0.5f - i * 0.75f) / 6;
                if (e <= 0 || e >= 1) continue;
                for (int q = 0; q <= 7; q++) {
                    float g = clamp(e * 1.25f - q * 0.045f), r = 2.3f * (1 - g) * (1 - g), a = i * 2.4f + 4.2f * g, u = tip + 0.3f + 1.9f * (1 - g) * (rnd(i, 1) - 0.2f), v = sin(a) * r;
                    m.point(X + cos(a) * r, hy + dy * u + uy * v, hz + dz * u + uz * v, 0.10f * (1 - q / 7f), alpha(i % 3 == 0 ? GOLD : i % 3 == 1 ? ICE : AZURE, sin(3.14f * Math.min(1, e * 1.1f)) * (1 - q / 9f)));
                }
                m.ribbon(RIBBON, true, 0.7f, -t * 0.05f);
            }
        }
        for (int i = 0; i < 4; i++) {                                    // the barrel: each sign wider than the last, they turn against each other and lock; the arrow blows them open
            float in = ease((t - 4 - i * 1.7f) / 3), go = clamp((loose - 0.3f - i * 0.35f) / (6 + i));
            if (in <= 0 || go >= 1) continue;
            float d = 1.15f + 0.72f * i, r = (0.62f + 0.24f * i) * in * (1 + 0.7f * ease(go)), lock = 1 - smooth((t - 9) / 4), turn = (i % 2 == 0 ? 1 : -1) * (0.35f * i + lock * 1.6f + 1.2f * go), a = in * (1 - go) * (1 - go) * (loose > 0 ? 0.75f : 0.95f);
            m.sign(SIGN_SKY, true, X, hy + dy * d, hz + dz * d, 0, dy, dz, r, turn, alpha(i % 2 == 0 ? GOLD : AZURE, a));
            m.sign(SIGN_SKY, true, X, hy + dy * (d + 0.06f), hz + dz * (d + 0.06f), 0, dy, dz, r * 0.52f, -turn * 1.6f, alpha(i % 2 == 0 ? ICE : GOLD, 0.8f * a));
        }
    }

    // ------------------------------------------------------------------ the shot
    private static float head(float t) { return mix(0.9f, END + 1.2f, clamp((t - SHOT) / 4)); }
    /** The moment the arrow goes by. */
    private static float pass(float z) { return SHOT + 4 * (z - 0.9f) / (END + 0.3f); }

    private static void lance(MagicMesh m, float t) {
        float e = t - SHOT, left = 1 - smooth((t - 17.5f) / 5);
        if (e <= 0) return;
        float z1 = head(t), z0 = mix(FIST, 1.5f, clamp(e / 6));
        if (left > 0) {
            float w = 0.35f + 0.65f * left;
            for (int k = 0; k < 3; k++) {                                 // blue air, gold fire, white thread; thick at the arrow, a hair at the bow
                for (int q = 0; q <= 8; q++) {
                    float f = q / 8f, r = (k == 0 ? 0.52f : k == 1 ? 0.2f : 0.06f) * w * (0.55f + 0.45f * smooth(e / 2.5f)) * (0.25f + 0.75f * f) * (q == 8 ? 0.2f : 1);
                    m.ring(f * (z1 - z0), r, alpha(k == 0 ? blend(DEEP, AZURE, f) : k == 1 ? blend(AMBER, GOLD, f) : WHITE, left * (k == 0 ? 0.42f : k == 1 ? 0.6f : 1) * (q == 0 ? 0.2f : 1)));
                }
                m.turned(k == 0 ? FLAME : STREAK, true, X, Y, z0, 0, 0, 1, k == 2 ? 6 : 10, k == 0 ? 2 : 1, k == 0 ? 3 : 2, -t * 0.24f, t * 0.03f, k == 0 ? 1.4f : 0.3f, k == 0 ? EVEN : CORE);
            }
        }
        for (int k = 0; k < 3; k++) {                                     // wind winds off it in ribbons that open and thin out behind the arrow
            int n = m.some(30, 14), c = k == 0 ? AZURE : k == 1 ? DEEP : GOLD;
            for (int q = 0; q <= n; q++) {
                float z = mix(1.1f, Math.min(z1, END + 0.6f), q / (float) n), old = clamp((t - pass(z)) / 10), a = k * 2.094f + z * 0.62f - t * 0.3f, r = 0.26f + 0.74f * ease(old);
                m.point(X + cos(a) * r, Y + sin(a) * r, z, 0.11f * (1 - 0.4f * old), alpha(blend(c, ICE, 0.5f * old), (1 - old) * 0.8f));
            }
            m.ribbon(RIBBON, true, 4, -t * 0.12f);
        }
        for (int i = 0; i < 5; i++) {                                     // rings of vapour where it breaks the air
            float z = 2.1f + 2.05f * i, o = (t - pass(z)) / 9;
            if (o <= 0 || o >= 1) continue;
            float r = 0.3f + (0.95f + 0.13f * i) * ease(o), a = 1 - o * o;
            loop(m, FLAME, false, X, Y, z - 0.25f * o, r * 1.04f, 0.3f * (0.15f + 0.85f * o), 5, i * 0.3f - t * 0.01f, alpha(ICE, 0.5f * a));      // mist
            loop(m, RIBBON, true, X, Y, z, r, 0.04f + 0.06f * sin(3.14f * o), 6, t * 0.03f, alpha(i % 2 == 0 ? AZURE : ICE, a));
        }
        if (e < 5) {                                                         // the arrow itself: a point of light with swept feathers
            float a = 1 - smooth((e - 3.6f) / 1.2f);
            m.shard(X, Y, z1 - 0.5f, 0, 0, 1.5f, 0.17f * a, t * 0.2f, alpha(WHITE, a));
            for (int s = 0; s < 4; s++) {
                float g = 0.785f + s * 1.571f + t * 0.35f, c = cos(g), d = sin(g);
                m.point(X + c * 0.08f, Y + d * 0.08f, z1 + 0.1f, 0.16f, alpha(PALE, a)); m.point(X + c * 0.6f, Y + d * 0.6f, z1 - 1.3f, 0.2f, alpha(s % 2 == 0 ? GOLD : AZURE, a));
                m.blade(LEAF, true, 1, 0, -d, c, 0);
            }
            m.sprite(SPARK, true, X, Y, z1 + 0.5f, (0.7f + 0.8f * smooth(e / 3)) * a, 0.2f, alpha(PALE, a));
            m.light(X, Y, z1 + 0.3f, 1.2f, AMBER, 0.6f * a);
        }
        float puff = e / 8;                                                 // the string's snap at the bow
        if (puff < 1) {
            loop(m, RIBBON, true, X, Y, 0.95f, 0.2f + 1.3f * ease(puff), 0.11f * (1 - puff), 4, t * 0.05f, alpha(GOLD, 1 - puff));
            m.sprite(SPARK, true, X, Y, 1, 0.9f * (1 - puff) * (1 - puff), 0.1f, alpha(PALE, 1 - puff));
        }
    }

    /** A thin ring standing across the lane ({@code flat} false) or lying on the ground, always turned to you. */
    private static void loop(MagicMesh m, int tex, boolean light, float x, float y, float z, float r, float half, float repeat, float scroll, int argb) { loop(m, tex, light, x, y, z, r, half, repeat, scroll, argb, false); }
    private static void loop(MagicMesh m, int tex, boolean light, float x, float y, float z, float r, float half, float repeat, float scroll, int argb, boolean flat) {
        int n = m.some(26, 14);
        for (int q = 0; q <= n; q++) { float a = 6.2832f * q / n, c = cos(a) * r, d = sin(a) * r; m.point(x + c, flat ? y : y + d, flat ? z + d : z, half, argb); }
        m.ribbon(tex, light, repeat, scroll);
    }

    /** At the end of the lane it goes in like a nail: a star, two waves and feathers of light thrown back. */
    private static void strike(MagicMesh m, float t) {
        float e = (t - pass(END)) / 13;
        if (e <= 0 || e >= 1) return;
        float f = (1 - e) * (1 - e);
        m.halo(X, Y + 0.3f, END, 0.8f, 1.9f, alpha(AZURE, 0.6f * f));
        m.sprite(SPARK, true, X, Y, END, 2.8f * f, 0, alpha(PALE, 0.6f + 0.4f * f));
        m.sprite(SPARK, true, X, Y, END, 1.6f * f, 0.785f, alpha(AMBER, 0.6f + 0.4f * f));
        for (int k = 0; k < 2; k++) {
            float w = clamp(e * 1.25f - 0.15f * k), a = (1 - w) * (1 - w * w);
            if (w <= 0 || w >= 1) continue;
            loop(m, RIBBON, true, X, Y, END, 0.3f + (2.1f - 0.7f * k) * ease(w), 0.05f + 0.1f * w * (1 - w), 5, t * 0.04f, alpha(k == 0 ? GOLD : ICE, a));
            loop(m, FLAME, true, X, 0.12f, END, 0.4f + (3 - k) * ease(w), 0.3f * (1 - 0.5f * w), 7, -t * 0.03f, alpha(k == 0 ? AZURE : GOLD, a), true);
        }
        for (int i = 0; i < 14; i++) {
            float a = i * 0.4488f + 0.2f * rnd(i, 2), c = cos(a), s = sin(a), l = (1.1f + 1.2f * rnd(i, 3)) * ease(e * 2), back = -0.5f - 0.9f * rnd(i, 4);
            for (int q = 0; q <= 3; q++) { float g = q / 3f, r = mix(0.25f + 1.2f * ease(e), 0.4f + l + 1.2f * e, g); m.point(X + c * r, Y + s * r, END + back * g * g * l, 0.15f * (1 - g * 0.8f), alpha(blend(PALE, i % 2 == 0 ? GOLD : AZURE, g * 1.4f), f)); }
            m.ribbon(FLAME, true, 0.6f, -t * 0.06f + i * 0.37f);
        }
    }

    // ------------------------------------------------------------------ the rift
    /** When the thread shuts it at f along its length: both ends first, the middle last. */
    private static float shut(float f) { return 33 + 7 * (1 - Math.abs(2 * f - 1)); }

    private static void place(float t) {
        for (int i = 0; i <= N; i++) {
            float f = ALONG[i], z = mix(NEAR, FAR, f), up = smooth((t - pass(z) - 0.6f) / 6), grow = ease((t - pass(z) - 1.2f) / 8), close = smooth((t - shut(f)) / 3), jag = 0.3f + 0.7f * grow, wide = 1.12f * grow * (1 - close), off = 0.5f * OFF[i] * jag;
            RX[i] = X; QY[i] = mix(Y, 4.55f + 0.35f * sin(f * 3.14f), up); RZ[i] = z;
            TOP[i] = wide * HIGH[i] + off; LOW[i] = wide * DOWN[i] - off; QW[i] = wide * CALM[i];
        }
        for (int i = 0; i <= N; i++) {
            int a = Math.max(0, i - 2), b = Math.min(N, i + 2);
            float dx = RX[b] - RX[a], dy = QY[b] - QY[a], dz = RZ[b] - RZ[a], vx = ex - RX[i], vy = ey - QY[i], vz = ez - RZ[i], l = (float) Math.sqrt(vx * vx + vy * vy + vz * vz) + 1e-4f;
            VX[i] = vx / l; VY[i] = vy / l; VZ[i] = vz / l;
            float x = dy * VZ[i] - dz * VY[i], y = dz * VX[i] - dx * VZ[i], z = dx * VY[i] - dy * VX[i];
            l = (float) Math.sqrt(x * x + y * y + z * z) + 1e-4f;
            SX[i] = x / l; SY[i] = y / l; SZ[i] = z / l;
        }
    }

    /** A point on an edge of the rift for the next ribbon: {@code side} 1 or -1, {@code more} past the edge, {@code near} towards you. */
    private static void at(MagicMesh m, int i, float side, float more, float near, float half, int argb) {
        float w = (side > 0 ? TOP[i] : LOW[i]) * side + more;
        m.point(RX[i] + SX[i] * w + VX[i] * near, QY[i] + SY[i] * w + VY[i] * near, RZ[i] + SZ[i] * w + VZ[i] * near, half, argb);
    }

    /** A point of its calm middle line. */
    private static void calm(MagicMesh m, int i, float near, float half, int argb) { m.point(RX[i] + VX[i] * near, QY[i] + VY[i] * near, RZ[i] + VZ[i] * near, half, argb); }

    private static void rift(MagicMesh m, float t) {
        float end = 1 - smooth((t - 43) / 2.6f);
        for (int i = 0; i <= N; i += 2) calm(m, i, -1.2f, 0.5f + QW[i] * 2.6f, alpha(AZURE, 0.42f * end * seen(i, t)));      // blue air round it
        m.ribbon(SOFT, true, 1, 0);
        for (int i = 0; i <= N; i++) calm(m, i, -0.75f, QW[i] * 2.1f + 0.3f * Math.min(1, QW[i] * 4), alpha(blend(AMBER, DEEP, 0.5f + 0.5f * sin(i * 0.5f)), 0.6f * end));   // its torn, burning lip
        m.ribbon(FLAME, true, 4, t * 0.02f);
        for (int k = -1; k <= 1; k += 2) {                                   // the sky behind the sky: firm, so it hides what is behind it. Two bands, each with one jagged edge, so that all of it lies in one plane
            for (int i = 0; i <= N; i++) { float c = QW[i] * 0.45f * k; m.point(RX[i] + SX[i] * c - VX[i] * 0.3f, QY[i] + SY[i] * c - VY[i] * 0.3f, RZ[i] + SZ[i] * c - VZ[i] * 0.3f, Math.max(0, (k > 0 ? TOP[i] : LOW[i]) - QW[i] * 0.45f) * Math.min(1, QW[i] * 5), blend(NIGHT, DEEP, 0.3f * CALM[i])); }
            m.ribbon(MOON, false, 5, t * 0.004f);
        }
        for (int k = 0; k < 3; k++) {                                       // slow clouds of stars in it and one river of pale gold
            for (int i = 0; i <= N; i++) calm(m, i, 0.05f + 0.03f * k, QW[i] * (k == 0 ? 1.25f : k == 1 ? 0.95f : 0.55f), alpha(k == 0 ? DEEP : k == 1 ? AZURE : PALE, k == 0 ? 0.75f : k == 1 ? 0.42f : 0.42f));
            m.ribbon(k == 2 ? RIBBON : FLAME, true, k == 2 ? 2 : 3 + k, k == 1 ? t * 0.012f : -t * 0.016f);
        }
        for (int i = 0; i <= N; i++) calm(m, i, 0.12f, QW[i] * 0.95f, alpha(blend(PALE, GOLD, 0.35f), 0.46f));
        m.ribbon(SOFT, true, 0, 0.5f);
        for (int s = -1; s <= 1; s += 2) {                                  // the two edges, white hot
            for (int i = 0; i <= N; i++) at(m, i, s, 0, 0.1f, 0.10f, alpha(blend(GOLD, AMBER, 0.55f), 0.8f * end * seen(i, t)));
            m.ribbon(RIBBON, true, 5, t * 0.03f * s);
            for (int i = 0; i <= N; i++) at(m, i, s, 0, 0.12f, 0.02f, alpha(WHITE, end * seen(i, t)));
            m.ribbon(SOFT, true, 0, 0.5f);
        }
        for (int i = 2; i < N - 1; i += 2) {                                 // cracks run on from its corners
            float g = ease((t - pass(RZ[i]) - 4) / 5) * (1 - smooth((t - shut(i / (float) N) + 2) / 3)), s = i % 4 == 0 ? 1 : -1, l = (0.5f + 0.8f * rnd(i, 51)) * g;
            if (g <= 0) continue;
            for (int q = 0; q <= 3; q++) { float o = l * q / 3f, lean = (q % 2 == 0 ? 0.12f : -0.1f) * q; float w = (s > 0 ? TOP[i] : LOW[i]) * s + o * s; m.point(RX[i] + SX[i] * w + VX[i] * 0.1f, QY[i] + SY[i] * w + VY[i] * 0.1f, RZ[i] + SZ[i] * w + lean + o * 0.5f * (rnd(i, 52) - 0.5f), 0.09f * (1 - q / 3.3f), alpha(q < 2 ? PALE : GOLD, g)); }
            m.ribbon(RIBBON, true, 0.8f, i * 0.3f);
        }
        for (int k = 0, n = m.some(34, 12); k < n; k++) {                     // stars
            int i = 2 + (int) (rnd(k, 61) * (N - 3));
            float side = (rnd(k, 62) - 0.5f) * 2.1f, w = QW[i], tw = 0.55f + 0.45f * sin(t * (0.3f + 0.4f * rnd(k, 63)) + k);
            if (w < 0.12f) continue;
            m.sprite(SPARK, true, RX[i] + SX[i] * w * side + VX[i] * 0.14f, QY[i] + SY[i] * w * side + VY[i] * 0.14f, RZ[i] + SZ[i] * w * side + VZ[i] * 0.14f, (0.12f + 0.26f * rnd(k, 64) * rnd(k, 65)) * (0.7f + 0.5f * tw), 0, alpha(k % 3 == 0 ? PALE : ICE, tw));
        }
    }

    /** The tear runs along behind the arrow. */
    private static float seen(int i, float t) { return clamp((t - pass(RZ[i])) / 1.5f); }

    /** Golden thread crosses the rift from both ends to the middle and pulls it shut; a spark for every stitch. */
    private static void thread(MagicMesh m, float t) {
        float end = 1 - smooth((t - 42.5f) / 2.5f);
        if (t < 29 || end <= 0) return;
        for (int s = 0; s < 2; s++) {
            int last = -1;
            for (int k = 0; k <= N / 2; k++) {
                int i = s == 0 ? k : N - k;
                if (t < shut(i / (float) N) - 3.5f) break;
                at(m, i, k % 2 == 0 ? 1 : -1, (k % 2 == 0 ? 1 : -1) * 0.2f * end, 0.2f, 0.06f, alpha(GOLD, end));
                last = i;
            }
            m.ribbon(RIBBON, true, 3, -t * 0.06f);
            if (last >= 0) { float w = last % 2 == 0 ? TOP[last] + 0.2f : -LOW[last] - 0.2f; m.sprite(SPARK, true, RX[last] + SX[last] * w, QY[last] + SY[last] * w, RZ[last] + SZ[last] * w, 0.8f * end, t * 0.2f, alpha(WHITE, end)); }
        }
        for (int k = 0, n = m.some(30, 12); k < n; k++) {                      // sparks jump off the seam where it closes
            float f = rnd(k, 71), e = (t - shut(f) - 1) / (5 + 2 * rnd(k, 72));
            if (e <= 0 || e >= 1) continue;
            int i = Math.round(f * N);
            float a = rnd(k, 73) * 6.283f, v = 1.3f * ease(e) * (0.4f + rnd(k, 74)), x = RX[i] + cos(a) * v, y = QY[i] + sin(a) * v * 0.7f - 1.8f * e * e, d = 0.16f + 0.2f * (1 - e);
            m.streak(SPARK, true, x, y, RZ[i] + (rnd(k, 75) - 0.5f) * v, cos(a) * d, sin(a) * d - 0.4f * e, 0, 0.12f * (1 - e * 0.6f), alpha(GOLD, 0.6f * (1 - e) * end), alpha(PALE, (1 - e) * end));
        }
    }

    // ------------------------------------------------------------------ what falls out of it
    private static void curtains(MagicMesh m, float t) {
        for (int k = 0; k < 11; k++) {
            int i = 3 + k * 2;
            float on = smooth((t - pass(RZ[i]) - 5) / 6) * (1 - smooth((t - shut(i / (float) N) + 4) / 5)) * (0.65f + 0.35f * sin(t * 0.17f + k * 1.9f));
            if (on <= 0.02f) continue;
            float fall = ease((t - pass(RZ[i]) - 5) / 8), foot = mix(QY[i], 0.05f, fall);
            for (int o = 0; o < 2; o++) {                                      // a soft veil, and brighter folds in it
              for (int q = 0; q <= 5; q++) {
                float f = q / 5f, y = mix(QY[i] - LOW[i] * 0.92f, foot, f);
                m.point(RX[i] + 0.22f * f * sin(t * 0.11f + k + f * 2), y, RZ[i] + 0.3f * f * sin(t * 0.08f + k * 1.3f + f * 2.4f), (o == 0 ? 0.95f : 0.42f) + 0.25f * f, alpha(blend(PALE, AZURE, f * 1.7f), on * (o == 0 ? 0.34f - 0.26f * f : 0.56f - 0.48f * f) * (q == 5 ? 0 : q == 0 ? 0.3f : 1)));
              }
              if (o == 0) m.ribbon(SOFT, true, 0, 0.5f); else m.ribbon(FLAME, true, 0.35f, k * 0.17f - t * 0.006f);
            }
        }
        float on = span(t, 19, 26, 34, 42);
        if (on > 0) {
            for (int q = 0; q <= 4; q++) m.point(X, 0.05f, mix(NEAR, FAR, q / 4f), 1.7f, alpha(blend(AZURE, GOLD, 0.35f), 0.4f * on));
            m.blade(SOFT, true, 1, 0, 1, 0, 0);
        }
    }

    private static void spears(MagicMesh m, float t) {
        for (int i = 0; i < 12; i++) {
            float z = 3.2f + 0.74f * i, x = X + (i % 2 == 0 ? 0.55f : -0.55f) + (rnd(i, 81) - 0.5f) * 0.9f, t0 = 20.5f + 0.85f * i + 0.5f * rnd(i, 82), e = (t - t0) / 2.6f, l = 1.9f + 0.7f * rnd(i, 83);
            if (e <= 0) continue;
            float gone = smooth((t - t0 - 6.5f) / 4), sx = (rnd(i, 84) - 0.5f) * 0.2f, sz = -0.16f, k = Math.min(1, e), y = mix(4.0f, 0, k * k), on = Math.min(1, e * 3) * (1 - gone);      // the point; the shaft stands along sx, 1, sz
            float bx = x + sx * y, bz = z + sz * y, hum = e > 1 ? 0.06f * sin(t * 5) * (1 - clamp(e - 1)) : 0;
            if (gone < 1) {
                float from = l * gone;
                float low = Math.min(4.5f, y + Math.max(0.45f, from)), high = Math.min(4.55f, y + l * (1 + 0.6f * gone)), tail = Math.min(4.6f, high + (e < 1 ? 1.4f : 0.15f));
                for (int q = 0; q < 2 && high > low; q++) {                    // the shaft, and the light it drags down with it
                    m.point(bx + sx * low, low, bz + sz * (low - y), q == 0 ? 0.075f : 0.025f, alpha(q == 0 ? GOLD : WHITE, on));
                    m.point(bx + sx * (high - y) + hum, high, bz + sz * (high - y), q == 0 ? 0.065f : 0.02f, alpha(q == 0 ? AMBER : PALE, on));
                    m.point(bx + sx * (tail - y) + hum, tail, bz + sz * (tail - y), 0.03f, alpha(AZURE, 0.5f * on));
                    m.ribbon(RIBBON, true, 1, t * 0.08f + i * 0.3f);
                }
                if (y + l < 4.4f) for (int v = -1; v <= 1; v += 2) {                              // two feathers at its end
                    m.point(bx + sx * l * 0.72f + hum, y + l * 0.72f, bz + sz * l * 0.72f, 0.06f, alpha(GOLD, on)); m.point(bx + sx * l + hum + 0.16f * v, y + l * 1.02f, bz + sz * l + 0.12f * v, 0.1f, alpha(ICE, on));
                    m.ribbon(LEAF, true, 1, 0);
                }
                m.shard(bx + sx * 0.7f, y + 0.7f, bz + sz * 0.7f, -sx * 0.75f, -0.75f, -sz * 0.75f, 0.14f * (1 - gone), i, alpha(GOLD, on));
            }
            float h = (t - t0 - 2.4f) / 8;
            if (h > 0 && h < 1) {
                m.sprite(SPARK, true, x, 0.35f, z, 1.5f * (1 - h) * (1 - h), 0, alpha(PALE, 1 - h));
                m.sprite(SOFT, true, x, 0.3f, z, 1.1f, 0, alpha(GOLD, 0.45f * (1 - h)));
                m.wave(x, 0.06f, z, 0, 1, 0, 1.25f, h, i % 2 == 0 ? GOLD : ICE);
                for (int q = 0; q < 4; q++) { float a = q * 1.571f + i, r = 0.9f * ease(h); m.streak(SPARK, true, x + cos(a) * r, 0.1f + 2.2f * h * (1 - h) * (0.5f + rnd(i * 4 + q, 85)), z + sin(a) * r, cos(a) * 0.12f, 0.24f * (1 - 2 * h), sin(a) * 0.12f, 0.09f, alpha(AMBER, 1 - h), alpha(PALE, 1 - h)); }
            }
        }
    }

    private static void feathers(MagicMesh m, float t) {
        for (int k = 0, n = m.some(26, 12); k < n; k++) {
            float f = 0.08f + 0.84f * rnd(k, 91), e = t - 23 - 14 * rnd(k, 92);
            if (e <= 0) continue;
            int i = Math.round(f * N);
            float a = t * 0.16f + k * 2.1f, on = Math.min(1, e / 3) * (1 - smooth((t - 40.5f) / 5)), y = QY[i] - 0.3f - e * (0.09f + 0.06f * rnd(k, 93)) - 0.12f * Math.abs(sin(a)), s = 0.75f * sin(a), l = (0.7f + 0.35f * rnd(k, 94)) * (0.3f + 0.7f * on);
            if (y < 0.1f) continue;
            float x = RX[i] + (rnd(k, 95) - 0.5f) * 1.8f + s * 0.5f, z = RZ[i] + s * 0.4f, tilt = 1.1f * cos(a), wide = (0.10f + 0.04f * rnd(k, 96)) * on;
            for (int q = 0; q <= 4; q++) {                                    // a slim plume that bends as it rocks down
                float g = q / 4f - 0.5f, b = tilt * (1 - 0.35f * g);
                m.point(x, y + cos(b) * g * l, z + sin(b) * g * l, wide * (q == 0 ? 0.35f : q == 4 ? 0.5f : 1), alpha(blend(k % 3 == 0 ? AZURE : AMBER, k % 3 == 0 ? ICE : PALE, g + 0.5f), 0.55f + 0.3f * on));
            }
            m.ribbon(LEAF, true, 1, 0);
        }
    }
}
