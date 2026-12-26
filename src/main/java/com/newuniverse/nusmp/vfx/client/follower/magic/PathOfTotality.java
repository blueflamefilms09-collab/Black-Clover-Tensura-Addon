package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * Path of Totality, 90 ticks: magic gathers in the sceptre while a sign writes itself line by line, the sky parts behind her like a curtain, a black sun rises out of the depth and catches fire, five moons (crescent, half, gibbous,
 * full, eclipsed) follow it and stand round it, then fall into line; at tick 64 the light leaves the sceptre, at tick 66 ({@link #HIT}) it has gone through all five and strikes.
 * The sun, the rift and the moons turn to whoever looks, so a round body is round and a crescent is a crescent from every side.
 */
final class PathOfTotality {
    private static final int GOLD = 0xFFFFB03A, FIRE = 0xFFFF6A1E, ROSE = 0xFFFF7FA8, NIGHT = 0xFF1A0A2C, VIOLET = 0xFF7A3CFF, PALE = 0xFFFFE9C0, STONE = 0xFFF4EEE2, VOID = 0xFF07030F;
    private static final float SX = 0, SY = 5.35f, SZ = -3.0f, R = 2.0f, LX = -0.36f, LY = 1.95f, FROM = 0.45f, END = 11.5f, SHOT = 64, HIT = 66;
    /** Where the terminator of each moon lies across its face: 1 = new, 0 = half, -1 = full. The last one is full too, but dark: the eclipse. */
    private static final float[] PHASE = {0.60f, 0, -0.56f, -1, -1};
    /** Height and half width of the rift at its widest, and its layers: how deep each curtain hangs and how far it is drawn. */
    private static final float TALL = 3.25f, WIDE = 2.45f, BACK = 2.1f;
    private static final float[] DEEP = {0, 0.5f, 1.15f}, DRAWN = {1, 0.84f, 0.68f};
    /** Worked out anew every frame (render thread only): how the place in hand is seen, see MagicMesh.facing. */
    private static final float[] V = new float[10];

    private PathOfTotality() {}

    static void draw(MagicMesh m, float t) {
        charge(m, t);
        rift(m, t);
        sun(m, t);
        moons(m, t);
        path(m, t);
        gather(m, t);
        beam(m, t);
        end(m, t);
        dust(m, t);
    }

    /** Where moon i waits in the line. */
    private static float lane(int i) { return 2.35f + 1.82f * i; }

    // ------------------------------------------------------------------ the charge
    /** The head of the sceptre while she gathers and lifts it. */
    private static float tipY(float t) { return mix(mix(1.7f, 2.45f, smooth((t - 4) / 5)), mix(2.0f, 3.25f, smooth((t - 21) / 10)), smooth((t - 17) / 4)); }
    private static float tipZ(float t) { return mix(0.62f, 0.15f, smooth((t - 21) / 10)); }

    private static void charge(MagicMesh m, float t) {
        float on = span(t, 3, 9, 26, 34), y = tipY(t), z = tipZ(t), x = -0.42f;
        if (on > 0) {
            for (int i = 0, n = m.some(14, 8); i < n; i++) {             // threads of light wind in from all round
                float e = (t - 2.5f - i * 1.25f) / 9;
                if (e <= 0 || e >= 1) continue;
                float a = i * 2.4f, h = 1.8f * rnd(i, 31) - 0.7f;
                for (int q = 0; q <= 9; q++) {
                    float g = clamp(e * 1.3f - q * 0.05f), r = 2.9f * (1 - g) * (1 - g), b = a + 3.6f * g;
                    m.point(x + cos(b) * r, y + h * (1 - g), z + sin(b) * r, 0.09f * (1 - q / 9f), alpha(i % 3 == 0 ? VIOLET : i % 3 == 1 ? GOLD : ROSE, sin(3.1416f * Math.min(1, e * 1.05f)) * (1 - q / 10f)));
                }
                m.ribbon(RIBBON, true, 0.8f, -t * 0.05f);
            }
            float full = smooth((t - 6) / 12), hum = 1 + 0.08f * sin(t * 1.9f);
            m.light(x, y, z, (0.45f + 0.75f * full) * hum, GOLD, 0.75f * on);
            m.sprite(SPARK, true, x, y, z, (0.3f + 0.7f * full) * hum * on, 0, alpha(PALE, on));
        }
        // the sign: one lies under her, one stands behind her; each ring of it is written by a running light, and turns on its own
        float away = smooth((t - 38) / 9), rise = smooth((t - 14) / 7), low = 1 - smooth((t - 52) / 9);
        if (t > 1 && low > 0) sign(m, 0, 0.05f, 0, 0, 1, 0, 2.5f, t, 1.5f, 0.035f, low, 1);
        if (t > 4 && away < 1) {
            m.facing(SX, SY, SZ, V);                                     // while it climbs it turns to you, so it lies round the rift wherever you stand
            float h = Math.max(1e-3f, (float) Math.sqrt(V[0] * V[0] + V[2] * V[2])), nx = V[0] / h, nz = V[2] / h, s = nz < 0 ? -1 : 1;
            sign(m, SX, mix(2.05f, SY, rise), mix(-1.0f, SZ, rise), nx * rise, 0, mix(s, nz, rise), mix(1.95f, 4.45f, rise) * (1 + 0.12f * away), t, 4.5f, 0.16f, 0.95f * (1 - away), 1 - smooth((t - 23) / 5));
        }
    }

    /** The sun sign in four rings (the inner two shown by {@code wide}), each a little behind the other, written one after another from tick {@code from}. */
    private static void sign(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float half, float t, float from, float gap, float on, float wide) {
        float l = (float) Math.sqrt(nx * nx + ny * ny + nz * nz), ax, az;
        nx /= l; ny /= l; nz /= l;
        if (Math.abs(ny) > 0.9f) { ax = 1; az = 0; } else { ax = nz; az = -nx; }
        float bx = ny * az, by = nz * ax - nx * az, bz = -ny * ax;
        for (int b = 0; b < 4; b++) {
            float r0 = b == 0 ? 0.885f : b == 1 ? 0.705f : b == 2 ? 0.41f : 0, r1 = b == 0 ? 1 : b == 1 ? 0.885f : b == 2 ? 0.705f : 0.41f, k = smooth((t - from - b * 2.6f) / (b == 2 ? 9 : 7));
            if (k <= 0) continue;
            int n = m.some(b == 3 ? 18 : 28, 14), dir = b % 2 == 0 ? 1 : -1, c = b == 0 ? GOLD : b == 1 ? PALE : b == 2 ? ROSE : GOLD;
            float turn = dir * (t * (0.012f + 0.006f * b)), d = -gap * b;
            for (int i = 0; i <= n; i++) {
                float f = i / (float) n, a = f * 6.2832f * dir, sa = sin(a), ca = cos(a), sp = sin(a + turn), cp = cos(a + turn), seen = clamp((k * 1.12f - f) * 10), lit = clamp(1 - Math.abs(k * 1.12f - 0.08f - f) * 7) * (1 - smooth((k - 0.96f) * 25));
                int e = alpha(blend(c, 0xFFFFFFFF, lit), seen * on * (b < 2 ? 1 : wide));
                for (int q = 0; q < 2; q++) {
                    float r = q == 0 ? r0 : r1;
                    m.node(x + (ax * sp + bx * cp) * r * half + nx * d, y + by * cp * r * half + ny * d, z + (az * sp + bz * cp) * r * half + nz * d, 0.5f + sa * r * 0.5f, 0.5f - ca * r * 0.5f, e);
                }
            }
            m.net(SIGN_SUN, true, 2);
            if (k < 0.97f) {                                              // the pen
                float a = k * 6.2832f * dir + turn, r = (r0 + r1) * 0.5f * half;
                m.sprite(SPARK, true, x + (ax * sin(a) + bx * cos(a)) * r + nx * d, y + by * cos(a) * r + ny * d + 0.02f, z + (az * sin(a) + bz * cos(a)) * r + nz * d, 0.34f, t * 0.2f, alpha(PALE, on));
            }
        }
    }

    // ------------------------------------------------------------------ the rift
    private static float gape(float t) { return smooth((t - 23) / 12) * (1 - smooth((t - 43) / 8)); }
    /** Half the width of curtain {@code j} at height s (-1..1) on one side: a calm eye that breathes. */
    private static float lip(int j, float s, int side, float open, float t) {
        return WIDE * (float) Math.pow(Math.max(0, 1 - s * s), 0.62) * open * (1 + 0.03f * sin(s * 3.4f + t * 0.13f + side * 1.3f + j * 2.1f) + 0.014f * sin(s * 7f - t * 0.17f + j + side));
    }
    /** Heights closer together near the points, so the outline stays round there. */
    private static float step(int i, int n) { float f = i / (float) n; return 0.45f * (f * 2 - 1) + 0.55f * sin(3.1416f * (f - 0.5f)); }
    private static float spine(float s, float t) { return 0.12f * sin(s * 2.4f + 0.5f + t * 0.03f); }

    /** A tear in the sky: a line of light that parts like a curtain. Three curtains hang behind one another round a starry void; every one of them is as deep as it looks. */
    private static void rift(MagicMesh m, float t) {
        float line = smooth((t - 19) / 6), shut = smooth((t - 43) / 8), on = 1 - smooth((t - 48) / 4), open = gape(t), tall = TALL * line * (1 - 0.45f * shut);
        if (line <= 0 || on <= 0) return;
        m.facing(SX, SY, SZ, V);
        float nx = V[0], ny = V[1], nz = V[2], rx = V[3], rz = V[5], far = Math.max(4, V[9]);
        int n = m.some(28, 14);
        if (open > 0.01f) {
            float w = 1 + BACK / far;                                      // further back it must be larger to fill the same opening
            for (int i = 0; i <= n; i++) {
                float s = step(i, n), y = SY + s * tall * w * 0.99f - ny * BACK, mid = spine(s, t);
                for (int k = 0; k <= 4; k++) {
                    float a = mix(-lip(0, s, -1, open, t), lip(0, s, 1, open, t), k / 4f) + mid, q = 1 - Math.abs(k - 2) * 0.5f;
                    m.node(SX + rx * a * w - nx * BACK, y, SZ + rz * a * w - nz * BACK, k * 0.4f, s * 1.2f, blend(VOID, 0xFF1C0B3A, q * q * (1 - s * s) * (0.7f + 0.3f * sin(t * 0.1f + s * 3))));
                }
            }
            m.net(MOON, false, 5);
            for (int i = 0, e = m.some(34, 14); i < e; i++) {              // faint stars at different depths
                float s = (rnd(i, 51) * 2 - 1) * 0.86f, d = 1.2f + 0.8f * rnd(i, 53), a = mix(-lip(2, s, -1, open, t), lip(2, s, 1, open, t), 0.06f + 0.88f * rnd(i, 52)) * 0.72f + spine(s, t), p = 1 + d / far, wink = 0.55f + 0.45f * sin(t * 0.35f + i * 2.3f);
                m.sprite(i % 4 == 0 ? SPARK : SOFT, true, SX + rx * a * p - nx * d, SY + s * tall * p - ny * d, SZ + rz * a * p - nz * d, (i % 4 == 0 ? 0.2f : 0.055f) * open, 0, alpha(i % 3 == 0 ? 0xFFC9B4FF : 0xFFFFF4DE, wink * on));
            }
            for (int j = 0; j < 3; j++) for (int side = -1; side <= 1; side += 2) {      // the curtains: each falls from the lip before it back to its own
                float d0 = j == 0 ? 0 : DEEP[j - 1], d1 = j == 0 ? 0 : DEEP[j], late = clamp(open * (1.15f - 0.05f * j));
                if (j > 0) {
                    for (int i = 0; i <= n; i++) {
                        float s = step(i, n), mid = spine(s, t), a0 = (lip(j - 1, s, side, open, t) * DRAWN[j - 1] * side + mid) * (1 + d0 / far), a1 = (lip(j, s, side, late, t) * DRAWN[j] * side + mid) * (1 + d1 / far), fold = 0.5f + 0.5f * sin(s * 13 + j * 2 + t * 0.05f);
                        m.node(SX + rx * a0 - nx * d0, SY + s * tall * (1 + d0 / far) - ny * d0, SZ + rz * a0 - nz * d0, 0, s * 1.4f + t * 0.01f, alpha(j == 1 ? 0xFF6A32C8 : 0xFF46209A, 0.98f));
                        m.node(SX + rx * mix(a0, a1, 0.55f) - nx * mix(d0, d1, 0.55f), SY + s * tall * (1 + d0 / far) - ny * mix(d0, d1, 0.55f), SZ + rz * mix(a0, a1, 0.55f) - nz * mix(d0, d1, 0.55f), 0.45f, s * 1.4f + t * 0.01f, alpha(blend(0xFF190A34, 0xFF4A2290, fold), 0.97f));
                        m.node(SX + rx * a1 - nx * d1, SY + s * tall * (1 + d1 / far) - ny * d1, SZ + rz * a1 - nz * d1, 0.9f, s * 1.4f + t * 0.01f, alpha(0xFF10061F, 0.95f));
                    }
                    m.net(FLAME, false, 3);
                }
                for (int i = 0; i <= n; i++) {                              // its hem glows
                    float s = step(i, n), a = (lip(j, s, side, j == 0 ? open : late, t) * DRAWN[j] * side + spine(s, t)) * (1 + d1 / far), c = 1 - s * s * s * s;
                    m.point(SX + rx * a - nx * d1, SY + s * tall * (1 + d1 / far) - ny * d1, SZ + rz * a - nz * d1, (j == 0 ? 0.055f : 0.04f) * c + 0.01f, alpha(j == 0 ? PALE : j == 1 ? ROSE : VIOLET, (j == 0 ? 1 : 0.8f) * on));
                }
                m.ribbon(RIBBON, true, 1.2f, -t * 0.03f * side);
            }
            for (int k = 0; k < 2; k++) for (int side = -1; side <= 1; side += 2) {      // the burning edge: gold at the lip, violet where it thins out
                for (int i = 0; i <= n; i++) {
                    float s = step(i, n), a = lip(0, s, side, open, t), c = (float) Math.pow(Math.max(0, 1 - s * s), 0.4), wide = (k == 0 ? 0.42f : 0.95f) * (0.35f + 0.65f * open) * c * (1 + 0.25f * sin(s * 6 + t * 0.2f + side)), y = SY + s * tall, mid = spine(s, t);
                    m.node(SX + rx * ((a - 0.05f) * side + mid), y, SZ + rz * ((a - 0.05f) * side + mid), k * 0.5f, s * 1.5f - t * 0.035f, alpha(k == 0 ? GOLD : FIRE, 0.8f * on));
                    m.node(SX + rx * ((a + wide * 0.4f) * side + mid), y * 1f + s * 0.06f, SZ + rz * ((a + wide * 0.4f) * side + mid), k * 0.5f + 0.2f, s * 1.5f - t * 0.035f, alpha(k == 0 ? FIRE : VIOLET, 0.5f * on));
                    m.node(SX + rx * ((a + wide) * side + mid), y + s * 0.16f, SZ + rz * ((a + wide) * side + mid), k * 0.5f + 0.5f, s * 1.5f - t * 0.035f, alpha(k == 0 ? ROSE : VIOLET, 0.02f * on));
                }
                m.net(FLAME, true, 3);
            }
        }
        float thin = 1 - smooth((open - 0.05f) / 0.25f);                    // before it parts: one bright upright line
        if (thin > 0) for (int k = 0; k < 2; k++) {
            for (int i = 0; i <= 12; i++) { float s = i / 6f - 1, c = 1 - s * s; m.point(SX + rx * spine(s, t), SY + s * tall * 1.03f, SZ + rz * spine(s, t), (k == 0 ? 0.62f : 0.075f) * c + 0.01f, alpha(k == 0 ? VIOLET : 0xFFFFF6E0, (k == 0 ? 0.55f : 1) * thin * on)); }
            m.ribbon(k == 0 ? SOFT : RIBBON, true, k == 0 ? 1 : 0.3f, 0);
        }
        m.halo(SX, SY, SZ, BACK + 0.5f, 5.2f * line, alpha(VIOLET, 0.34f * on * line));
        for (int i = 0, e = m.some(18, 8); i < e; i++) {                    // embers drift off the edge
            float f = frac(t * 0.045f + rnd(i, 61)), s = rnd(i, 62) * 1.8f - 0.9f, side = i % 2 == 0 ? 1 : -1, a = side * (lip(0, s, (int) side, open, t) + 1.3f * f) + spine(s, t);
            m.sprite(SPARK, true, SX + rx * a, SY + s * tall + 0.7f * f, SZ + rz * a, 0.13f * (1 - f), i, alpha(i % 3 == 0 ? VIOLET : GOLD, on * line * sin(3.1416f * f)));
        }
    }

    // ------------------------------------------------------------------ round bodies
    /** The half of a ball that you see, a firm and truly round body; its colour runs to {@code rim} at the outline. */
    private static void ball(MagicMesh m, float x, float y, float z, float r, int core, int rim, float on) { lune(m, MOON, x, y, z, r, -1, 0, core, rim, on, 18, 6); }

    /** The part of a ball between its outline and the terminator {@code c}: a crescent, a half, a gibbous or a full moon. */
    private static void lune(MagicMesh m, int tex, float x, float y, float z, float r, float c, float roll, int core, int rim, float on, int rows, int cols) {
        if (r <= 0.01f || on <= 0) return;
        m.facing(x, y, z, V);
        float cr = cos(roll), sr = sin(roll);
        for (int i = 0; i <= rows; i++) {
            float a = 3.1416f * (i / (float) rows - 0.5f), v = sin(a), wide = cos(a);
            for (int k = 0; k <= cols; k++) {
                float g = k / (float) cols, u = wide * mix(c, 1, c < -0.9f ? 0.5f - 0.5f * cos(g * 3.1416f) : sin(g * 1.5708f)), w = (float) Math.sqrt(Math.max(0, 1 - u * u - v * v)), p = (u * cr - v * sr) * r, q = (u * sr + v * cr) * r, out = u * u + v * v;
                int e = c < -0.9f ? blend(core, rim, out * out * out) : blend(rim, core, smooth(g * 3.6f + 0.3f));       // night creeps in at the terminator
                m.node(x + V[3] * p + V[6] * q + V[0] * w * r, y + V[7] * q + V[1] * w * r, z + V[5] * p + V[8] * q + V[2] * w * r, 0.5f + (u * cr - v * sr) * 0.47f, 0.5f - (u * sr + v * cr) * 0.47f, alpha(e, on));
            }
        }
        m.net(tex, false, cols + 1);
    }

    /** A flat ring round a body, always turned to you: three circles with their colours. {@code lit} 0..1 lets it catch from one point and run round both ways. */
    private static void crown(MagicMesh m, int tex, float x, float y, float z, float back, float r0, int c0, float r1, int c1, float r2, int c2, float around, float scroll, float spin, float lean, float lit, int sides) {
        m.facing(x, y, z, V);
        int n = m.some(sides, 14);
        for (int i = 0; i <= n; i++) {
            float f = i / (float) n, a = 2.2f + (f * 2 - 1) * 3.1416f, on = clamp((lit * 1.25f - Math.abs(f * 2 - 1)) * 5);
            for (int k = 0; k < 3; k++) {
                float r = k == 0 ? r0 : k == 1 ? r1 : r2, c = cos(a) * r, s = sin(a) * r;
                m.node(x + V[3] * c + V[6] * s - V[0] * back, y + V[7] * s - V[1] * back, z + V[5] * c + V[8] * s - V[2] * back, tex == SOFT ? 0.5f : f * around + spin + lean * k, tex == SOFT ? 0.5f : k * 0.42f + scroll, alpha(k == 0 ? c0 : k == 1 ? c1 : c2, on));
            }
        }
        m.net(tex, true, 3);
    }

    // ------------------------------------------------------------------ the sun
    private static void sun(MagicMesh m, float t) {
        float come = smooth((t - 27) / 15), on = clamp((t - 27) / 3), out = clamp((t - 78) / 9), r = R * (0.3f + 0.7f * come) * (1 + 0.1f * sin(3.1416f * out)) * (1 - out * out * out);      // at the end it closes like an eye
        if (on <= 0 || out >= 1) return;
        m.facing(SX, SY, SZ, V);
        float d = 1.35f * (1 - come), x = SX - V[0] * d, y = SY - 1.75f * (1 - come) - V[1] * d, z = SZ - V[2] * d, lit = smooth((t - 38) / 9), left = 1 - smooth((out - 0.55f) / 0.45f), beat = 1 + 0.03f * sin(t * 0.5f);
        ball(m, x, y, z, r, 0xFF030106, blend(0xFF3A1A6A, 0xFF4A1430, lit), 1);
        crown(m, FLAME, x, y, z, 0.03f, r * 0.985f, alpha(VIOLET, 0.8f * on * left), r * 1.05f, alpha(VIOLET, 0.55f * on * left), r * 1.22f, alpha(VIOLET, 0), 4, -t * 0.02f, t * 0.004f, 0.1f, 1, 30);      // dark yet: only a breath of violet round it
        if (lit <= 0) return;
        m.halo(x, y, z, 1.6f, 6.4f * beat * lit * left, alpha(FIRE, 0.42f * lit * left));
        crown(m, SOFT, x, y, z, 0.01f, r * 0.97f, alpha(PALE, left), r * 1.025f, alpha(PALE, 0.95f * left), r * 1.13f, alpha(GOLD, 0), 1, 0, 0, 0, lit, 40);
        crown(m, FLAME, x, y, z, 0.06f, r * 0.97f, alpha(PALE, 0.9f * left), r * 1.2f * beat, alpha(GOLD, 0.66f * left), r * 1.62f * beat, alpha(FIRE, 0), 6, -t * 0.03f, t * 0.004f, 0.1f, lit, 32);
        crown(m, FLAME, x, y, z, 0.2f, r * 0.98f, alpha(GOLD, 0.8f * left), r * 1.38f * beat, alpha(FIRE, 0.52f * left), r * 2.15f * beat, alpha(ROSE, 0), 4, -t * 0.018f, -t * 0.005f, -0.16f, lit, 26);
        m.facing(x, y, z, V);
        for (int i = 0; i < 12; i++) {                                     // the long soft rays of a corona
            float a = i * 0.5236f + 0.2f * rnd(i, 3) + t * 0.004f, l = r * (1.65f + 0.75f * rnd(i, 1) + 0.12f * sin(t * 0.21f + i * 2)), s = lit * left;
            for (int q = 0; q <= 2; q++) {
                float g = q / 2f, e = mix(r * 0.7f, l * 1.15f, g * lit), c = cos(a) * e, h = sin(a) * e;
                m.point(x + V[3] * c + V[6] * h - V[0] * 0.12f, y + V[7] * h - V[1] * 0.12f, z + V[5] * c + V[8] * h - V[2] * 0.12f, 0.5f - 0.44f * g, alpha(blend(PALE, FIRE, g * 1.2f), 0.6f * s));
            }
            m.ribbon(SOFT, true, 1, 0);
        }
        for (int i = 0; i < 4; i++) {                                      // loops of fire stand on its edge
            float a = 0.5f + i * 1.65f + t * 0.004f, high = r * (0.24f + 0.12f * rnd(i, 7)) * (1 + 0.15f * sin(t * 0.2f + i)) * smooth((t - 44 - i) / 6);
            for (int q = 0; q <= 8; q++) {
                float g = q / 8f, w = a + (g - 0.5f) * 0.42f, e = r * 0.99f + high * sin(3.1416f * g), c = cos(w) * e, h = sin(w) * e;
                m.point(x + V[3] * c + V[6] * h, y + V[7] * h, z + V[5] * c + V[8] * h, 0.07f, alpha(ROSE, left));
            }
            m.ribbon(RIBBON, true, 1, -t * 0.05f);
        }
        float bead = span(t, 37, 41, 46, 52), c = cos(2.2f) * r, h = sin(2.2f) * r, k = 0.1f;      // the first bead of sunlight, where the fire starts
        if (bead > 0) {
            float bx = x + V[3] * c + V[6] * h + V[0] * k, by = y + V[7] * h + V[1] * k, bz = z + V[5] * c + V[8] * h + V[2] * k;
            m.light(bx, by, bz, 1.7f, GOLD, bead);
            m.sprite(SPARK, true, bx, by, bz, 1.9f * bead, 0.3f, alpha(PALE, bead));
        }
    }

    // ------------------------------------------------------------------ the moons
    private static float born(int i, float t) { return ease((t - 34 - 2.4f * i) / 9); }
    private static float go(int i, float t) { return smooth((t - 51 - i * 0.8f) / 9); }

    private static void moons(MagicMesh m, float t) {
        for (int i = 0; i < 5; i++) {
            float born = born(i, t), go = go(i, t), wane = smooth((t - 76 - i * 0.7f) / 9), left = 1 - smooth((wane - 0.9f) * 10);
            if (born <= 0 || left <= 0) continue;
            place(m, i, born, go);
            float x = P[0], y = P[1], z = P[2], r = mix(0.80f, 0.74f, go) * (0.15f + 0.85f * born), pass = span(t, SHOT + 0.2f + lane(i) * 0.16f, SHOT + 0.9f + lane(i) * 0.16f, 70, 77);
            if (go > 0.18f && go < 0.99f) {                                 // it draws a thread of silver light behind it
                for (int k = 0; k <= 8; k++) { place(m, i, born, clamp(go - 0.09f - k * 0.05f)); m.point(P[0], P[1], P[2], 0.3f * sin(3.1416f * (float) Math.sqrt(k / 8f)), alpha(blend(STONE, VIOLET, k / 8f), 0.5f * (1 - k / 8f) * Math.min(1, (1 - go) * 4))); }
                m.ribbon(RIBBON, true, 1, -t * 0.08f);
            }
            boolean dark = i == 4;
            float roll = 0.32f;
            if (i > 2) m.halo(x, y, z, r * 0.8f, r * 1.75f, alpha(dark ? GOLD : 0xFFBFC4E8, (dark ? 0.32f : 0.14f) * born * left));      // only a very soft light, and none that would show the night side as a ball
            if (dark) {
                r *= 1 - wane;                                                // the eclipse shuts, the others wane away
                lune(m, MOON_FACE, x, y, z, r, -1, roll, 0xFF15101C, 0xFF241728, left, 14, 6);
                crown(m, SOFT, x, y, z, 0.01f, r * 0.965f, alpha(PALE, born * left), r * 1.05f, alpha(PALE, 0.95f * born * left), r * 1.32f, alpha(GOLD, 0), 1, 0, 0, 0, 1, 30);
            } else {
                lune(m, MOON_FACE, x, y, z, r, mix(PHASE[i], 1, wane), roll, blend(STONE, 0xFFFFD890, 0.6f * pass), i == 3 ? 0xFFC9C0B8 : 0xFF3A3348, left, 14, i == 3 ? 7 : 5);
                if (i < 3) night(m, x, y, z, r, mix(PHASE[i], 1, wane), roll, born * (1 - wane));
            }
        }
    }

    /** The night side: almost nothing, a breath of dark and a hair of light along its outline. */
    private static void night(MagicMesh m, float x, float y, float z, float r, float c, float roll, float on) {
        m.facing(x, y, z, V);
        float cr = cos(roll), sr = sin(roll);
        for (int part = 0; part < 2; part++) {
            for (int i = 0; i <= 14; i++) {
                float a = 3.1416f * (i / 14f - 0.5f), v = sin(a), wide = cos(a);
                for (int k = 0; k < 2; k++) {
                    float u = part == 0 ? wide * (k == 0 ? -1 : c) : -wide * (k == 0 ? 1.0f : 0.972f), w = part == 0 ? v : v * (k == 0 ? 1.0f : 0.972f), p = (u * cr - w * sr) * r, q = (u * sr + w * cr) * r;
                    m.node(x + V[3] * p + V[6] * q, y + V[7] * q, z + V[5] * p + V[8] * q, 0.5f, 0.5f, part == 0 ? alpha(0xFF0B0714, 0.12f * on) : alpha(0xFFA9A4C4, 0.20f * wide * on));
                }
            }
            m.net(SOFT, part == 1, 2);
        }
    }

    private static final float[] P = new float[3];
    /** Where moon i is: out of the rift, round the sun, into the line. */
    private static void place(MagicMesh m, int i, float born, float go) {
        m.facing(SX, SY, SZ, V);
        float a = 3.1416f * (0.5f + (2 - i) * 0.215f), r = (R + 1.55f) * born, up = 1.2f * sin(3.1416f * go), out = mix(-0.9f, 0.3f, born);
        P[0] = mix(SX + V[3] * cos(a) * r + V[0] * out, LX, go);
        P[1] = mix(SY + sin(a) * r, LY, go) + up;
        P[2] = mix(SZ + V[5] * cos(a) * r + V[2] * out, lane(i), go);
    }

    // ------------------------------------------------------------------ the shadow on the ground
    /** The path of totality: under every moon lies its own shadow with a thin lit crescent on its edge; when the light goes by they run together into one smooth dark road with a lit rim. */
    private static void path(MagicMesh m, float t) {
        float left = 1 - smooth((t - 79) / 9), run = ease((t - SHOT) / 3), y = 0.045f;
        if (left <= 0) return;
        for (int i = 0; i < 5; i++) {
            float in = smooth((go(i, t) - 0.45f) / 0.55f) * left, z = lane(i), r = 0.86f;
            in *= 1 - smooth((t - SHOT - 0.5f - z * 0.18f) / 1.6f);          // the road takes it over
            if (in <= 0) continue;
            for (int k = 0; k <= 16; k++) {
                float a = 6.2832f * k / 16, c = cos(a), s = sin(a);
                m.node(LX, y, z, 0.5f, 0.5f, alpha(0xFF05020B, 0.62f * in)); m.node(LX + c * r * 0.78f, y, z + s * r * 0.78f, 0.5f, 0.5f, alpha(0xFF05020B, 0.55f * in)); m.node(LX + c * r * 1.15f, y, z + s * r * 1.15f, 0.5f, 0.5f, alpha(0xFF12082A, 0));
            }
            m.net(SOFT, false, 3);
            for (int k = 0; k <= 14; k++) {                                // the crescent of light
                float g = k / 14f, a = (g - 0.5f) * 3.1416f, thick = 0.17f * cos(a) + 0.004f, c = cos(a), s = sin(a);
                m.node(LX - c * r * 0.93f, y + 0.012f, z + s * r * 0.93f, 0.5f, 0.5f, alpha(GOLD, 0.8f * in)); m.node(LX - c * (r * 0.93f - thick), y + 0.012f, z + s * (r * 0.93f), 0.5f, 0.5f, alpha(PALE, 0.5f * in));
            }
            m.net(SOFT, true, 2);
        }
        if (run <= 0) return;
        float z0 = 0.7f, z1 = mix(z0 + 0.1f, END, run), wide = 1.0f;
        int n = m.some(24, 12);
        for (int i = 0; i <= n; i++) {
            float f = 0.5f + 0.5f * step(i, n), z = mix(z0, z1, f), w = wide * road(f), in = left * run;
            m.node(LX - w * 1.18f, y + 0.006f, z, 0.5f, 0.5f, alpha(0xFF12082A, 0)); m.node(LX - w * 0.85f, y + 0.006f, z, 0.5f, 0.5f, alpha(0xFF05020B, 0.62f * in)); m.node(LX + w * 0.85f, y + 0.006f, z, 0.5f, 0.5f, alpha(0xFF05020B, 0.62f * in)); m.node(LX + w * 1.18f, y + 0.006f, z, 0.5f, 0.5f, alpha(0xFF12082A, 0));
        }
        m.net(SOFT, false, 4);
        for (int s = -1; s <= 1; s += 2) {
            for (int i = 0; i <= n; i++) {
                float f = 0.5f + 0.5f * step(i, n), z = mix(z0, z1, f), w = wide * road(f), glow = 0.75f + 0.25f * sin(z * 1.1f - t * 0.6f);
                m.node(LX + s * w * 0.90f, y + 0.02f, z, 0.5f, 0.5f, alpha(GOLD, 0)); m.node(LX + s * w * 0.95f, y + 0.02f, z, 0.5f, 0.5f, alpha(PALE, 0.9f * glow * left * run)); m.node(LX + s * w * 1.02f, y + 0.02f, z, 0.5f, 0.5f, alpha(GOLD, 0.55f * glow * left * run)); m.node(LX + s * w * 1.28f, y + 0.02f, z, 0.5f, 0.5f, alpha(FIRE, 0));
            }
            m.net(SOFT, true, 4);
        }
    }
    /** The road is round at both ends. */
    private static float road(float f) { return (float) Math.sqrt(clamp(1 - (float) Math.pow(Math.abs(f * 2 - 1), 7))); }

    // ------------------------------------------------------------------ the shot
    private static void gather(MagicMesh m, float t) {
        float on = span(t, 54, 62, 78, 85);
        if (on <= 0) return;
        float open = ease((t - 54) / 8);
        m.sign(SIGN_SUN, true, LX, LY, FROM + 0.35f, 0, 0, 1, 1.25f * open, t * 0.05f, alpha(GOLD, on));
        m.sign(SIGN_SUN, true, LX, LY, FROM + 0.65f, 0, 0, 1, 0.7f * open, -t * 0.09f, alpha(ROSE, 0.8f * on));
        float charge = smooth((t - 54) / 9) * (1 - smooth((t - SHOT) / 1.6f));
        if (charge <= 0.02f) return;
        m.facing(SX, SY, SZ, V);
        float rx = V[3], rz = V[5];
        for (int i = 0; i < 9; i++) {                                       // the light of the sun is drawn down to the sceptre in threads
            float a = i * 0.698f + 0.3f, bx = SX + rx * cos(a) * R, by = SY + sin(a) * R, bz = SZ + rz * cos(a) * R, k = frac(t * 0.06f + rnd(i, 2));
            for (int q = 0; q <= 8; q++) {
                float f = q / 8f, g = f * f * (3 - 2 * f), w = sin(f * 3.1416f), h = clamp(1 - Math.abs(f - k * 1.3f) * 2.6f);
                m.point(mix(bx, LX, g) + sin(f * 5 + i * 2 + t * 0.1f) * 0.4f * w, mix(by, LY, g) + cos(f * 4 + i + t * 0.08f) * 0.35f * w, mix(bz, FROM, f), 0.05f + 0.11f * w, alpha(blend(GOLD, PALE, f), charge * (0.3f + 0.7f * h)));
            }
            m.ribbon(RIBBON, true, 1.2f, -t * 0.09f);
        }
        float ball = (0.12f + 0.34f * charge) * (1 + 0.08f * sin(t * 2.1f));
        m.light(LX, LY, FROM, ball * 4.5f, GOLD, charge);
        m.shell(FLAME, true, LX, LY, FROM, ball * 1.5f, t * 0.06f, alpha(GOLD, charge), RIM);
        m.shell(FLAME, false, LX, LY, FROM, ball, -t * 0.05f, alpha(NIGHT, charge), CORE);
    }

    private static void beam(MagicMesh m, float t) {
        float run = ease((t - SHOT) / (HIT - SHOT)), left = 1 - smooth((t - 77) / 9);
        if (run <= 0 || left <= 0) return;
        float z1 = mix(FROM + 0.2f, END, run), thick = (0.46f + 0.1f * sin(t * 1.7f)) * (0.35f + 0.65f * left), kick = 1 + 0.15f * (1 - clamp((t - SHOT) / 5));
        // the dark round it, seen as torn smoke; then the fire; then a thin white heart
        body(m, FLAME, false, z1, 0.9f * thick * kick, alpha(NIGHT, 0.5f * left), alpha(0xFF3A1470, 0.42f * left), 2, 2.4f, -t * 0.11f, t * 0.02f, 1.1f, EVEN);
        body(m, FLAME, true, z1, 0.95f * thick * kick, alpha(FIRE, 0.5f * left), alpha(ROSE, 0.42f * left), 2, 3f, -t * 0.17f, -t * 0.03f, 1.6f, EVEN);
        body(m, STREAK, true, z1, 0.55f * thick * kick, alpha(FIRE, 0.62f * left), alpha(GOLD, 0.55f * left), 1, 2f, -t * 0.22f, t * 0.02f, 0.9f, CORE);
        body(m, STREAK, true, z1, 0.22f * thick, alpha(PALE, left), alpha(PALE, left), 1, 2f, -t * 0.3f, 0, 0.3f, EVEN);
        for (int q = 0; q <= 4; q++) m.point(LX, LY, mix(FROM - 0.6f, z1 + 0.6f, q / 4f), 1.6f * thick, alpha(FIRE, 0.2f * left));
        m.ribbon(SOFT, true, 1, 0);
        for (int k = 0; k < 3; k++) {                                       // three ribbons of light wind round it
            int n = m.some(26, 12);
            for (int q = 0; q <= n; q++) {
                float f = q / (float) n, a = k * 2.094f + f * 11 - t * 0.34f, r = (0.62f + 0.35f * f + 0.1f * sin(f * 9 + t * 0.3f)) * thick * kick;
                m.point(LX + cos(a) * r, LY + sin(a) * r, mix(FROM + 0.3f, z1, f), 0.07f + 0.06f * sin(f * 3.14f), alpha(k == 0 ? ROSE : k == 1 ? VIOLET : GOLD, 0.8f * left * clamp((1.05f - f) * 6)));
            }
            m.ribbon(RIBBON, true, 3f, -t * 0.2f);
        }
        for (int i = 0; i < 5; i++) {                                       // each moon it goes through throws a wave
            float z = lane(i), e = (t - SHOT - 0.2f - z * 0.16f) / 11;
            if (e <= 0 || e >= 1) continue;
            m.wave(LX, LY, z, 0, 0, 1, 1.5f + 0.12f * i, e, i % 2 == 0 ? GOLD : ROSE);
        }
        for (int i = 0, n = m.some(26, 10); i < n; i++) {                   // sparks torn off and carried along
            float k = frac(rnd(i, 3) + t * (0.05f + 0.05f * rnd(i, 4))), a = rnd(i, 5) * 6.283f + t * 0.1f, r = 0.45f + k * 0.9f * rnd(i, 6), z = mix(FROM, END, k);
            if (z > z1) continue;
            float s = (0.05f + 0.07f * rnd(i, 7)) * (1 - k * 0.5f);
            m.streak(SPARK, true, LX + cos(a) * r, LY + sin(a) * r, z, cos(a) * 0.1f, sin(a) * 0.1f, 0.65f, s, alpha(FIRE, left * 0.5f), alpha(PALE, left * (1 - k * k)));
        }
    }

    private static void body(MagicMesh m, int tex, boolean light, float z1, float r, int near, int far, float around, float repeat, float scroll, float spin, float lean, int look) {
        float l = z1 - FROM;
        for (int i = 0; i <= 8; i++) {
            float f = i / 8f, open = 0.35f + 0.65f * smooth(f * 5), tip = f > 0.93f ? 0.55f : 1;
            m.ring(f * l, r * open * (1 + 0.25f * f) * tip, alpha(blend(near, far, f), f < 0.01f || f > 0.99f ? 0.35f : 1));
        }
        m.turned(tex, light, LX, LY, FROM, 0, 0, 1, 10, around, repeat, scroll, spin, lean, look);
    }

    /** Where it strikes a small eclipse opens: a black ball with a burning rim, that swells, tears open and falls to embers. */
    private static void end(MagicMesh m, float t) {
        float e = (t - HIT) / 24;
        if (e <= 0 || e >= 1) return;
        float grow = ease(e * 2.6f), shut = clamp((e - 0.55f) / 0.4f), r = (0.4f + 1.35f * grow) * (1 - shut * shut * shut), on = 1 - smooth((e - 0.85f) / 0.12f);
        m.halo(LX, LY, END, r * 1.3f, r * 3.2f, alpha(FIRE, 0.42f * on));
        if (e < 0.22f) { float f = 1 - e / 0.22f; m.sprite(SPARK, true, LX, LY, END, 3.4f * f + 0.8f, 0.4f, alpha(PALE, f)); m.halo(LX, LY, END, 1.5f, 3f, alpha(GOLD, 0.7f * f)); }
        if (shut > 0) { float f = sin(3.1416f * smooth(shut)); m.sprite(SPARK, true, LX, LY, END, 2.6f * f, 0.2f, alpha(PALE, f)); m.halo(LX, LY, END, 0, 1.4f * f, alpha(VIOLET, 0.8f * f)); }
        ball(m, LX, LY, END, r, 0xFF090310, 0xFF2C1048, on);
        m.shell(FLAME, true, LX, LY, END, r * 1.02f, t * 0.02f, alpha(VIOLET, 0.38f * on), EVEN);
        crown(m, SOFT, LX, LY, END, 0.01f, r * 0.97f, alpha(PALE, on), r * 1.03f, alpha(PALE, 0.9f * on), r * 1.16f, alpha(GOLD, 0), 1, 0, 0, 0, 1, 30);
        crown(m, FLAME, LX, LY, END, 0.05f, r * 0.97f, alpha(PALE, 0.9f * on), r * 1.22f, alpha(GOLD, 0.65f * on), r * 1.7f, alpha(FIRE, 0), 5, -t * 0.045f, t * 0.006f, 0.12f, 1, 28);
        crown(m, FLAME, LX, LY, END, 0.2f, r * 0.98f, alpha(GOLD, 0.8f * on), r * 1.4f, alpha(FIRE, 0.52f * on), r * 2.2f, alpha(ROSE, 0), 4, -t * 0.03f, -t * 0.007f, -0.18f, 1, 24);
        for (int k = 0; k < 3; k++) {
            float w = clamp((t - HIT - 0.5f - k * 3.2f) / 13);
            if (w > 0 && w < 1) m.wave(LX, k == 0 ? 0.12f : LY, END, k == 1 ? 0.5f : 0, 1, k == 2 ? 0.6f : 0, 5.2f - k * 0.7f, w, k == 1 ? ROSE : GOLD);
        }
        for (int i = 0, n = m.some(32, 14); i < n; i++) {                   // embers and black ash
            float a = rnd(i, 21) * 6.283f, up = rnd(i, 22), v = 1.2f + 3.6f * rnd(i, 23), k = ease(e * 1.15f), x = LX + cos(a) * v * k, z = END + sin(a) * v * k, y = LY + (up * 3.4f - 0.7f) * k - 2.6f * e * e * rnd(i, 24);
            if (y < 0.05f) y = 0.05f;
            if (i % 4 == 0) m.sprite(SMOKE, false, x, y, z, 0.35f + 0.6f * e, i + t * 0.03f, alpha(NIGHT, 0.8f * (1 - e)));
            else m.sprite(SPARK, true, x, y, z, (0.1f + 0.14f * rnd(i, 25)) * (1 - e * 0.6f), i, alpha(i % 3 == 0 ? PALE : GOLD, (1 - e) * (0.6f + 0.4f * sin(t * 0.9f + i))));
        }
        m.sign(CRACK, true, LX, 0.06f, END, 0, 1, 0, 3.4f * grow, 0.4f, alpha(FIRE, 1 - smooth((e - 0.3f) / 0.7f)));
    }

    /** Dust pressed aside and the light of the beam on the ground. */
    private static void dust(MagicMesh m, float t) {
        float run = ease((t - SHOT) / 2), left = 1 - smooth((t - 76) / 10);
        if (run <= 0 || left <= 0) return;
        for (int s = -1; s <= 1; s += 2) for (int i = 0; i < 7; i++) {
            float z = 1.6f + i * 1.5f, e = clamp((t - SHOT - z * 0.16f) / 16);
            if (e > 0 && e < 1) m.sprite(SMOKE, false, LX + s * (0.9f + 1.5f * ease(e)), 0.25f + 0.5f * e, z, 0.4f + 0.7f * e, i + s * t * 0.02f, alpha(0xFF5A3A5E, 0.45f * (1 - e)));
        }
        m.point(LX, 0.05f, FROM + 0.6f, 0.9f, alpha(FIRE, 0));
        m.point(LX, 0.05f, mix(FROM + 0.7f, END, run) * 0.6f, 2.1f, alpha(GOLD, 0.24f * left));
        m.point(LX, 0.05f, mix(FROM + 0.8f, END, run), 2.1f, alpha(FIRE, 0.22f * left));
        m.blade(SOFT, true, 0, 0.5f, 1, 0, 0);
    }
}
