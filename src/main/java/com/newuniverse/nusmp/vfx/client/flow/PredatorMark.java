package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.ThunderAwakening.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * Predator Mark: a cat's paw is burnt into the foe, one piece for every hit in a row: the pad, then toe after toe, so it can be counted. The empty places are thin outlines. The fifth piece makes it whole: gold claws come out
 * and the pad opens like the eye of a cat. The edges are lightning, and it jumps between the pieces. It cools between the hits and falls to ash when the time is over. Stage: the foe's feet at 0, she who strikes at -z. No allocation per frame, no Minecraft class.
 */
final class PredatorMark {
    static final float ASH = 14, MIDDLE = 1.02f;
    /** Set before {@link #draw}: how tall the foe is (1 = a person), how far in front of its middle the paw stands, how large it is ({@link #size}), and where her hand was. */
    static float foe = 1, deep = 0.46f, s = 0.8f, handX = -0.35f, handY = 1.25f, handZ = -1.6f;
    private static final float[] V = new float[10];
    /** Where the pieces are, the pad first, then the toes in the order they are won: right, up, half as wide, half as high, leaning. */
    private static final float[][] PIECE = {{0, -0.13f, 0.27f, 0.225f, 0}, {-0.125f, 0.30f, 0.095f, 0.145f, 0.16f}, {0.125f, 0.30f, 0.095f, 0.145f, -0.16f}, {-0.345f, 0.125f, 0.085f, 0.13f, 0.52f}, {0.345f, 0.125f, 0.085f, 0.13f, -0.52f}};
    private static float x0, y0, z0;
    private static int beat;
    private PredatorMark() {}
    /** How large the paw is for a foe this tall and this wide (half its width). */
    static float size(float foe, float wide) { return 0.80f * Math.max(foe, Math.min(1.6f * foe, 1.9f * wide)); }

    /** {@code n} pieces, the last one won {@code t} ticks ago ({@code fresh}; else it was whole before and only flares); {@code gone} >= 0: that many ticks since it was lost. */
    static void draw(MagicMesh m, int n, boolean fresh, float t, float gone, float clock) {
        if (n < 1 || t < 0 || gone >= ASH) return;
        beat = (int) (clock / 2); x0 = 0; y0 = MIDDLE * foe; z0 = 0;
        m.facing(x0, y0, z0, V);
        x0 += V[0] * deep; y0 += V[1] * deep; z0 += V[2] * deep;
        boolean whole = n == 5;
        float on = gone < 0 ? 1 : 1 - smooth(gone / 7), slam = whole && fresh ? 1 + 0.45f * (1 - ease((t - 1) / 3)) : 1 + 0.10f * (1 - ease(t / 4));
        float grip = whole ? fresh ? smooth((t - 3) / 2) : 1 : 0;
        m.sprite(SOFT, true, x0 - V[0] * 0.02f, y0 - V[1] * 0.02f, z0 - V[2] * 0.02f, 0.80f * s, 0, alpha(VIOLET, (0.10f + 0.25f * (1 - smooth(t / 6))) * on));
        for (int i = 0; i < 5; i++) {
            boolean won = i < n, now = won && (whole || i == n - 1);
            float age = fresh && i == n - 1 ? t - 1.4f : t, hot = now ? 1 - smooth(age / (whole ? 10 : 7)) : 0, pop = i == n - 1 && fresh ? 1 + 0.6f * (1 - ease(age / 3)) : 1;
            if (won && age >= 0) piece(m, i, pop * slam, hot, on, whole, gone); else line(m, i, slam, 0.42f * on);
        }
        for (int i = 1; i < 5; i++) if (i < n && rnd(beat + 5 * i, 71) < (now(t) ? 0.95f : 0.45f)) arc(m, i, on * (now(t) ? 1 : 0.8f), clock, whole);
        if (whole && fresh && t > 1 && t < 10) for (int i = 0, k = m.some(7, 3); i < k; i++) crack(m, i, t);
        if (whole) for (int i = 1; i < 5; i++) claw(m, i, grip, slam, on, t);
        if (fresh && t < 5) spark(m, n - 1, t);
        if (whole) {
            if (fresh && t > 1 && t < 9) m.wave(x0, y0, z0, V[0], V[1], V[2], 0.95f * s, clamp((t - 1) / 7), alpha(GOLD, 0.8f));
            eye(m, (fresh ? smooth((t - 4) / 3) : 1) * (1 - 0.95f * MagicMesh.span(clock % 46, 20, 21, 21.2f, 22.5f)) * on, slam);
        }
        if (gone >= 0) for (int i = 0, k = m.some(16, 6); i < k; i++) {                             // ash, and what still glows in it
            float q = (gone - 5 * rnd(i, 1)) / 8; if (q <= 0 || q >= 1) continue;
            float a = TAU * rnd(i, 2), d = 0.42f * s * rnd(i, 3), x = cos(a) * d + 0.12f * sin(i + gone * 0.5f), y = sin(a) * d - 0.75f * foe * q * q;
            m.sprite(SOFT, i % 3 == 0, x0 + V[3] * x + V[6] * y, y0 + V[7] * y, z0 + V[5] * x + V[8] * y, (i % 3 == 0 ? 0.05f : 0.06f) * s * (1 - q), 0, i % 3 == 0 ? alpha(LILAC, 1 - q) : alpha(NIGHT, 0.9f * (1 - q)));
        }
    }
    private static boolean now(float t) { return t < 6; }
    /** Lightning that jumps from the pad to a toe. */
    private static void arc(MagicMesh m, int i, float on, float t, boolean whole) {
        for (int j = 0; j < 6; j++) { float f = 0.25f + 0.62f * j / 5; put(j, mix(0, PIECE[i][0], f), mix(PIECE[0][1], PIECE[i][1], f), 0.045f); }
        crook(6, 0.05f * s, 80 + i, t, true);
        bolt(m, 6, 0.045f * s, -0.2f, 1.2f, on, t, LILAC);
    }
    /** The fifth piece: the body of the foe cracks round the paw. */
    private static void crack(MagicMesh m, int i, float t) {
        float a = TAU * (i + 0.6f * rnd(i, 81)) / 7, far = 0.34f + 0.26f * rnd(i, 82);
        for (int j = 0; j < 7; j++) { float d = 0.44f + far * j / 6; put(j, cos(a) * d, sin(a) * d, 0.02f); }
        crook(7, 0.07f * s, 90 + i, t, false);
        bolt(m, 7, 0.06f * s, -0.2f, clamp((t - 1) / 2), 1 - smooth((t - 4) / 5), t, i % 2 == 0 ? HOT : LILAC);
    }
    private static void put(int j, float px, float py, float lift) { px *= s; py *= s; X[j] = x0 + V[3] * px + V[6] * py + V[0] * lift; Y[j] = y0 + V[4] * px + V[7] * py + V[1] * lift; Z[j] = z0 + V[5] * px + V[8] * py + V[2] * lift; }
    /** The pad opens: a gold eye with a slit, that blinks now and then. */
    private static void eye(MagicMesh m, float open, float size) {
        if (open <= 0.02f) return;
        float cy = (PIECE[0][1] + 0.005f) * size, o = open * size;
        for (int pass = 0; pass < 4; pass++) {
            boolean slit = pass == 3;
            float w = (pass == 0 ? 0.235f : pass == 1 ? 0.205f : 0.085f) * size, h = (pass == 0 ? 0.135f : pass == 1 ? 0.108f : 0.10f) * o;
            int out = pass == 0 ? NIGHT : pass == 1 ? 0xFFE08A00 : pass == 2 ? alpha(HOT, 0.5f) : NIGHT, in = pass == 0 ? NIGHT : pass == 1 ? blend(GOLD, HOT, 0.25f) : pass == 2 ? alpha(HOT, 0.9f) : NIGHT;
            if (slit) { w = 0.026f * size; h = 0.100f * o; }
            for (int row = 0; row < 3; row++) for (int j = 0; j <= 10; j++) {
                float f = j / 5f - 1, y = (row - 1) * h * (1 - f * f), x = w * f, tilt = slit ? 0 : 0.10f * x;
                if (slit) { y = h * f; x = (row - 1) * w * (1 - f * f); }
                put(0, x, cy + y + tilt, 0.030f + 0.005f * pass); m.node(X[0], Y[0], Z[0], 0.5f, 0.5f, alpha(row == 1 ? in : out, pass == 2 ? open * (1 - Math.abs(f)) * (row == 1 ? 0.8f : 0) : open));
            }
            m.net(SOFT, false, 11);
        }
        put(0, 0, cy, 0.05f); m.sprite(SOFT, true, X[0], Y[0], Z[0], 0.34f * s * size, 0, alpha(GOLD, 0.22f * open));
    }
    /** A place on the outline of a piece: {@code k} = 1 on the edge. */
    private static void spot(MagicMesh m, int i, int j, float a, float k, float size, float lift, int c) {
        float[] p = PIECE[i];
        float r = i == 0 ? 1 + 0.13f * cos(3 * (a - PI / 2)) - 0.05f * cos(6 * (a - PI / 2)) : 1 - 0.10f * sin(a); r *= 1 + (i == 0 ? 0.13f : 0.22f) * (rnd(j + 40 * i, 73) - 0.5f) + (i == 0 ? 0.09f : 0.16f) * (rnd(j + 40 * i + 7 * beat, 74) - 0.5f);
        float x = cos(a) * r * p[2], y = sin(a) * r * p[3], o = 0.03f * (k - 1), sin = sin(p[4]), cos = cos(p[4]);
        x = x * Math.min(k, 1) + (k > 1 ? cos(a) * o * 3 : 0); y = y * Math.min(k, 1) + (k > 1 ? sin(a) * o * 3 : 0);
        float px = (p[0] + x * cos - y * sin) * s * size, py = (p[1] + x * sin + y * cos) * s * size;
        m.node(x0 + V[3] * px + V[6] * py + V[0] * lift, y0 + V[4] * px + V[7] * py + V[1] * lift, z0 + V[5] * px + V[8] * py + V[2] * lift, 0.5f, 0.5f, c);
    }
    private static void band(MagicMesh m, int i, float from, float to, float size, float lift, boolean light, int c0, int c1) {
        int n = m.some(i == 0 ? 24 : 14, 8);
        for (int side = 0; side < 2; side++) for (int j = 0; j <= n; j++) spot(m, i, j % n, TAU * j / n, side == 0 ? from : to, size, lift, side == 0 ? c0 : c1);
        m.net(SOFT, light, n + 1);
    }
    private static void line(MagicMesh m, int i, float size, float on) { band(m, i, 0.84f, 1, size, 0, false, alpha(LILAC, 0), alpha(LILAC, on)); }
    private static void piece(MagicMesh m, int i, float size, float hot, float on, boolean whole, float gone) {
        int rim = blend(whole ? GOLD : VIOLET, HOT, hot);
        band(m, i, 0, 1, size, 0.010f, false, alpha(blend(NIGHT, whole ? 0xFF3A2408 : 0xFF2A0F55, 0.6f), 0.95f * on), alpha(NIGHT, 0.95f * on));
        if (hot > 0.02f) band(m, i, 0, 1, size, 0.016f, true, alpha(whole ? GOLD : LILAC, 0.75f * hot * on), alpha(rim, 0.35f * hot * on));
        band(m, i, 0.80f, 1, size, 0.018f, true, alpha(rim, 0), alpha(rim, (0.70f + 0.30f * rnd(beat + i, 75)) * on));
        band(m, i, 1, i == 0 ? 1.55f : 1.4f, size, 0.018f, true, alpha(whole ? GOLD : VIOLET, (0.55f + 0.25f * hot) * on), alpha(VIOLET, 0));
    }
    /** A curved claw out of the tip of a toe. */
    private static void claw(MagicMesh m, int i, float out, float size, float on, float t) {
        if (out <= 0.02f) return;
        float[] p = PIECE[i];
        float sin = sin(p[4]), cos = cos(p[4]), far = 0.36f * out;
        for (int pass = 0; pass < 2; pass++) {
            for (int side = -1; side <= 1; side++) for (int j = 0; j <= 7; j++) {
                float f = j / 7f, thick = (pass == 0 ? 0.062f : 0.044f) * (1 - f * f) + (pass == 0 ? 0.008f : 0), bow = Math.signum(p[4]) * 0.10f * f * f, x = bow + side * thick, y = p[3] * 0.62f + far * f, px = (p[0] + x * cos - y * sin) * size, py = (p[1] + x * sin + y * cos) * size;
                put(0, px, py, 0.036f + 0.006f * pass + 0.10f * sin(PI * f * 0.7f));
                m.node(X[0], Y[0], Z[0], 0.5f, 0.5f, alpha(pass == 0 ? NIGHT : side == 0 ? blend(GOLD, HOT, 0.6f) : 0xFFE08A00, on));
            }
            m.net(SOFT, false, 8);
        }
    }
    /** The piece comes out of her claw: a short bolt from her side into its place. */
    private static void spark(MagicMesh m, int i, float t) {
        float px = PIECE[i][0] * s, py = PIECE[i][1] * s, tx = x0 + V[3] * px + V[6] * py, ty = y0 + V[4] * px + V[7] * py, tz = z0 + V[5] * px + V[8] * py;
        for (int j = 0; j < 9; j++) { float f = j / 8f; X[j] = mix(handX, tx, f); Y[j] = mix(handY, ty, f) + 0.25f * sin(PI * f); Z[j] = mix(handZ, tz, f); }
        crook(9, 0.07f, 60 + i, t, true);
        bolt(m, 9, 0.085f, clamp((t - 1.4f) / 2), clamp(t / 1.4f), 1 - smooth((t - 2.5f) / 2), t, HOT);
        for (int k = 0, n = m.some(7, 3); k < n; k++) {
            float q = (t - 1.4f) / (2 + 1.5f * rnd(k, 5)); if (q <= 0 || q >= 1) continue;
            float a = TAU * rnd(k, 6), d = (0.15f + 0.45f * q) * s, c = cos(a), v = sin(a);
            m.streak(SOFT, true, tx + (V[3] * c + V[6] * v) * d, ty + V[7] * v * d, tz + (V[5] * c + V[8] * v) * d, (V[3] * c + V[6] * v) * 0.16f, V[7] * v * 0.16f, (V[5] * c + V[8] * v) * 0.16f, 0.022f, alpha(VIOLET, 0), alpha(HOT, 1 - q));
        }
    }
}
