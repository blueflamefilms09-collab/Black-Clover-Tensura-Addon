package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.ThunderAwakening.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * Blackbolt Step. 0 the cat is lightning: a black shadow of it with gold eyes stays behind and falls apart; the bolt runs from paw to paw, every step burns a tiger's print into the ground, and what it passes is clawed; {@link #LAND} it is a cat
 * again, sliding, with three slashes ahead of it; then the bolt burns off and the prints cool until {@link #TICKS}. Stage: the start at 0, the way +z, {@link #far} blocks long and {@link #rise} up. At most 2600 faces, no allocation per frame, no Minecraft class.
 */
final class ThunderStep {
    static final float LAND = 3, TICKS = 26;
    /** Set before {@link #draw}. The way; how many prints fit on it; how high the ground is under each of them (NaN = none: it runs on air) and whether it lands on some. */
    static float far = 8, rise;
    static int steps = 5;
    static final float[] FLOOR = new float[5];
    static boolean landed = true;
    /** What was hit, five numbers each: left, up, ahead (where it is now), how large, and when the bolt came by. */
    static int hits;
    static final float[] HIT = new float[20];
    /** How far ahead of the cat there is room for its slashes, and how far up its own eyes look (radians). */
    static float room = 3.2f, tilt;
    private static final float[] V = new float[10];
    private ThunderStep() {}

    static void draw(MagicMesh m, float t, boolean own) {
        for (int i = 0; i < steps; i++) print(m, t, i);
        run(m, t);
        if (!own) shadow(m, t);
        for (int i = 0; i < hits; i++) clawed(m, t - HIT[i * 5 + 4], i);
        land(m, t - LAND, own);
        if (own) rush(m, t);
    }

    private static float stepX(int i) { return i % 2 == 0 ? 0.42f : -0.42f; }
    static float stepF(int i) { return (i + 0.75f) / (steps + 0.2f); }
    /** How many prints fit on a way this long. */
    static int count(float way) { return Math.clamp(Math.round(way / 1.6f), 1, 5); }

    // ------------------------------------------------------------------ the prints
    /** One pad: black in the middle, a burning rim round it. */
    private static void pad(MagicMesh m, float x, float y, float z, float rx, float rz, float on, float hot) {
        int n = m.some(rx > 0.2f ? 14 : 9, 6);
        for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i <= n; i++) {
                float a = TAU * i / n, c = cos(a), s = sin(a);
                m.node(x + (pass == 0 ? 0 : 0.78f) * rx * c, y + 0.004f * pass, z + (pass == 0 ? 0 : 0.78f) * rz * s, 0.5f, 0.5f, pass == 0 ? alpha(NIGHT, on) : alpha(blend(VIOLET, HOT, hot), on));
                }
            for (int i = 0; i <= n; i++) { float a = TAU * i / n; m.node(x + rx * cos(a) * (pass == 0 ? 0.9f : 1.12f), y + 0.004f * pass, z + rz * sin(a) * (pass == 0 ? 0.9f : 1.12f), 0.5f, 0.5f, pass == 0 ? alpha(NIGHT, on) : alpha(VIOLET, 0.35f * on)); }
            m.net(SOFT, pass == 1, n + 1);
        }
    }
    private static void print(MagicMesh m, float t, int i) {
        float q = t - LAND * stepF(i), on = clamp(q * 2) * (1 - smooth((t - 14 - i) / 8));
        if (on <= 0) return;
        float hot = 1 - clamp(q / 9), x = stepX(i), y = 0.04f + (Float.isNaN(FLOOR[i]) ? rise * stepF(i) : FLOOR[i]), z = far * stepF(i), big = 0.62f;
        m.sign(SOFT, true, x, y - 0.01f, z, 0, 1, 0, 1.1f + 0.5f * hot, 0, alpha(VIOLET, (0.35f + 0.5f * hot) * on));
        if (hot > 0) m.sign(CRACK, true, x, y, z, 0, 1, 0, 1.25f * ease(q / 4), i * 1.3f, alpha(LILAC, hot * on));
        pad(m, x, y + 0.01f, z - 0.16f * big, 0.42f * big, 0.30f * big, on, hot);
        for (int k = 0; k < 4; k++) {
            float s = (k - 1.5f) / 1.5f, tx = x + 0.44f * big * s, tz = z + (0.42f - 0.20f * s * s) * big;
            pad(m, tx, y + 0.01f, tz, 0.13f * big, 0.18f * big, on, hot);
            for (int j = 0; j < 4; j++) { float f = j / 3f; m.point(tx + 0.10f * s * f * big, y + 0.02f, tz + (0.24f + 0.42f * f) * big, 0.055f * (1 - f) + 0.004f, alpha(HOT, on * (0.4f + 0.6f * hot))); }
            m.ribbon(BOLT, true, 1, 0);
        }
        float kick = clamp(q / 5);
        if (kick > 0 && kick < 1) for (int k = 0, n = m.some(4, 2); k < n; k++) { float a = TAU * rnd(k + i * 7, 11), r = 0.2f + 0.7f * ease(kick); m.shard(x + cos(a) * r, y + 1.5f * kick * (1 - kick) * (0.6f + rnd(k + i * 5, 12)), z + sin(a) * r, 0.1f * cos(a), 0.12f, 0.1f * sin(a), 0.030f, t * 0.4f + k, alpha(LILAC, 1 - kick)); }
    }

    // ------------------------------------------------------------------ the bolt
    private static void run(MagicMesh m, float t) {
        float head = clamp(t / LAND), tail = clamp((t - 4) / 8);
        if (t < 0 || tail >= 1) return;
        for (int line = 0, all = m.some(3, 1); line < all; line++) {
            int n = m.some(24, 14);
            for (int i = 0; i < n; i++) {                                                           // from print to print, with a leap between them
                float f = i / (n - 1f), at = f * (steps + 0.2f) - 0.75f; int a = (int) Math.floor(at); float k = at - a, g = k * k * (3 - 2 * k);
                float x0 = a < 0 ? 0 : a >= steps ? 0 : stepX(a), x1 = a + 1 >= steps ? 0 : a + 1 < 0 ? 0 : stepX(a + 1), up = a < 0 ? mix(0.9f, 0.12f, clamp((k - 0.25f) / 0.75f)) : a + 1 >= steps ? mix(0.12f, 0.45f, k * 5) : 0.12f + (line == 0 ? 0.62f : 0.50f + 0.16f * line) * 4 * k * (1 - k);
                X[i] = mix(x0, x1, g) * (line == 0 ? 1 : 0.6f) + (line == 1 ? 0.16f : line == 2 ? -0.16f : 0); Y[i] = up + rise * f; Z[i] = far * f;
            }
            crook(n, line == 0 ? 0.13f : 0.26f, line == 0 ? 0.10f : 0.22f, 30 + line * 11, t, true);
            bolt(m, n, line == 0 ? 0.30f : 0.07f, tail, head, (line == 0 ? 1 : 0.7f) * (1 - 0.7f * tail), t, line == 0 ? HOT : LILAC);
        }
        if (head < 1) { float z = far * head, y = 0.7f + rise * head; m.light(0, y, z, 1.5f, VIOLET, 1); m.sprite(SPARK, true, 0, y, z, 1.1f, t, HOT); }
        for (int i = 0, n = m.some(10, 4); i < n; i++) {                                           // black fire that the wind of it leaves standing
            float f = (i + 0.5f) / n, q = t - LAND * f, on = clamp(q * 1.5f) * (1 - smooth((q - 2) / 8)), s = i % 2 == 0 ? 1 : -1, low = FLOOR[Math.clamp(Math.round(f * (steps + 0.2f) - 0.75f), 0, steps - 1)]; if (on <= 0 || Float.isNaN(low)) continue;
            for (int pass = 0; pass < 2; pass++) { for (int k = 0; k <= 4; k++) { float g = k / 4f; m.point(s * (0.25f + 0.35f * rnd(i, 21)) + 0.12f * g * sin(t * 0.6f + i - 3 * g), low + 0.03f + (0.55f + 0.55f * rnd(i, 22)) * g * on, far * f + 0.30f * g * g, (pass == 0 ? 0.13f : 0.19f) * (1 - g) * (0.75f + 1.2f * g) + 0.004f, pass == 0 ? alpha(blend(NIGHT, STORM, g), on) : alpha(blend(VIOLET, LILAC, g), 0.45f * on)); } m.ribbon(pass == 0 ? RIBBON : FLAME, pass == 1, 1, t * 0.05f); }
        }
    }

    // ------------------------------------------------------------------ the shadow it leaves
    /** Half its outline from the feet up: how high, how wide. Two ears, the head, arms close to the body. */
    private static final float[][] CAT = {{0, 0.21f}, {0.35f, 0.24f}, {0.70f, 0.27f}, {0.75f, 0.46f}, {1.05f, 0.46f}, {1.38f, 0.42f}, {1.42f, 0.24f}, {1.78f, 0.25f}, {1.80f, 0.23f}};
    private static void shadow(MagicMesh m, float t) {
        float on = clamp(t * 3) * (1 - smooth((t - 3) / 5)), fall = smooth((t - 2) / 6);
        if (on <= 0 || t < 0) return;
        m.facing(0, 1, 0, V);
        float rx = V[3], rz = V[5];
        m.sprite(SOFT, true, -V[0] * 0.35f, 1, -V[2] * 0.35f, 1.5f, 0, alpha(VIOLET, 0.20f * on));
        for (int i = 0; i < CAT.length; i++) for (int s = -1; s <= 1; s++) {
            float w = CAT[i][1] * s + 0.10f * fall * sin(i * 2.1f + t * 1.7f), y = CAT[i][0] * (1 - 0.35f * fall);
            m.node(rx * w, y, rz * w, 0.5f, 0.5f, alpha(NIGHT, 0.95f * on));
        }
        m.net(SOFT, false, 3);
        for (int s = -1; s <= 1; s += 2) {
            for (int k = 0; k < 2; k++) for (int j = 0; j < 2; j++) { float w = s * (k == 0 ? (j == 0 ? 0.06f : 0.24f) : 0.17f) + 0.10f * fall * sin(8 * 2.1f + t * 1.7f), y = (1.78f + 0.24f * k) * (1 - 0.35f * fall); m.node(rx * w, y, rz * w, 0.5f, 0.5f, alpha(NIGHT, 0.95f * on)); }
            m.net(SOFT, false, 2);
            int n = CAT.length + 3;                                                                 // the outline is lightning, and it lets go
            for (int i = 0; i < n; i++) {
                float w, y; if (i < CAT.length) { w = CAT[i][1]; y = CAT[i][0]; } else { w = i == CAT.length ? 0.17f : i == CAT.length + 1 ? 0.06f : 0; y = i == CAT.length ? 2.03f : 1.80f; }
                w = s * (w + 0.5f * fall * rnd(i, 31)) + 0.10f * fall * sin(i * 2.1f + t * 1.7f); X[i] = rx * w; Y[i] = y * (1 - 0.35f * fall) + 0.3f * fall * (rnd(i, 32) - 0.3f); Z[i] = rz * w;
            }
            crook(n, 0.03f + 0.12f * fall, 40 + s, t, false); bolt(m, n, 0.055f, 0.5f * fall, 1.01f, on, t, HOT);
            float open = clamp((4.2f - t) / 1.2f), ex = 0.115f * s, ey = 1.60f * (1 - 0.35f * fall);
            for (int k = 0; k <= 4; k++) { float g = k / 2f - 1, w = ex + 0.075f * g; m.point(rx * w + V[0] * 0.03f, ey + 0.02f * g * s, rz * w + V[2] * 0.03f, 0.045f * open * (1 - g * g) + 0.002f, alpha(GOLD, on)); }
            m.ribbon(SOFT, true, 1, 0);
            m.sprite(SOFT, true, rx * ex + V[0] * 0.04f, ey, rz * ex + V[2] * 0.04f, 0.14f * open, 0, alpha(GOLD, 0.7f * on));
        }
        for (int i = 0; i < 9; i++) { float f = i / 8f; X[i] = rx * (0.15f + 0.65f * f); Y[i] = 0.75f - 0.45f * sin(PI * f * 0.8f) + 0.35f * f * f; Z[i] = rz * (0.15f + 0.65f * f); }     // the tail
        crook(9, 0.04f, 47, t, false); bolt(m, 9, 0.075f, fall, 1.01f, on, t, LILAC);
        for (int i = 0, n = m.some(7, 3); i < n; i++) m.sprite(SMOKE, false, (rnd(i, 35) - 0.5f) * 0.9f, 0.2f + 1.5f * rnd(i, 36) + 0.4f * fall, (rnd(i, 37) - 0.5f) * 0.9f, 0.25f + 0.35f * fall, i + t * 0.1f, alpha(STORM, 0.55f * on * fall));
    }

    // ------------------------------------------------------------------ claws
    /** Three rents side by side, drawn from {@code 0} to {@code to}: a curve from upper left to lower right (or the other way), hollow black with a white-hot edge. */
    private static void claws(MagicMesh m, float x, float y, float z, float size, int way, float to, float from, float on, float tip) {
        if (on <= 0 || to <= from) return;
        for (int c = -1; c <= 1; c++) for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i <= 10; i++) {
                float f = mix(from, to, i / 10f), g = 2 * f - 1, o = c * 0.24f * size, up = -0.62f * size * g + 0.7f * o, fore = 0.28f * size * (1 - g * g);
                m.point(x + way * (0.62f * size * g + 0.5f * o), y + up * cos(tip) + fore * sin(tip), z + fore * cos(tip) - up * sin(tip), size * 0.105f * (c == 0 ? 1.15f : 0.9f) * (float) Math.pow(sin(PI * clamp(0.04f + 0.92f * i / 10f)), 0.7) * (pass == 0 ? 0.5f : 1.15f), pass == 0 ? alpha(NIGHT, on) : alpha(blend(LILAC, HOT, f), on));
            }
            m.ribbon(pass == 0 ? RIBBON : BOLT, pass == 1, 1, 0);
        }
    }
    private static void clawed(MagicMesh m, float q, int i) {
        if (q < 0 || q > 14) return;
        float x = HIT[i * 5], y = HIT[i * 5 + 1], z = HIT[i * 5 + 2], size = HIT[i * 5 + 3], flash = 1 - clamp(q / 3.5f);
        m.light(x, y, z, 1.2f * size, VIOLET, flash);
        claws(m, x, y, z - 0.42f * size, 1.15f * size, i % 2 == 0 ? 1 : -1, clamp(q / 1.4f), clamp((q - 5) / 7), 1 - smooth((q - 7) / 6), 0);
        for (int k = 0, n = m.some(5, 2); k < n; k++) {
            float a = TAU * (k + rnd(k + i * 5, 51)) / n, r = (1.0f + 0.5f * rnd(k, 52)) * size, head = clamp(q / 1.6f), tail = clamp((q - 1.6f) / 3.4f);
            for (int j = 0; j < 8; j++) { float f = j / 7f; X[j] = x + cos(a) * r * f; Y[j] = Math.max(0.06f, y + sin(a) * r * f * 0.8f); Z[j] = z + 0.5f * f * (rnd(k, 53) - 0.2f); }
            crook(8, 0.20f, 60 + k * 5 + i * 31, q, false); bolt(m, 8, 0.08f, tail, head, 1, q, HOT);
        }
    }

    // ------------------------------------------------------------------ the landing
    private static void land(MagicMesh m, float q, boolean own) {
        if (q < 0) return;
        float flash = 1 - clamp(q / 4), glare = own ? 0.35f : 1, y = rise;
        m.light(0, y + 0.8f, far, 1.6f * glare, VIOLET, flash * glare);
        float open = clamp(q / 8);
        if (open < 1) m.wave(0, y + 0.08f, far, 0, 1, 0, 2.6f, open, alpha(LILAC, own ? 0.6f : 1));
        float to = clamp(q / 1.8f), from = clamp((q - 4) / 6), stay = 1 - smooth((q - 6) / 6);
        if (own) claws(m, 0.078f * room, y + EYE + room * (sin(tilt) - 0.085f * cos(tilt)), far + room * (cos(tilt) + 0.085f * sin(tilt)), 0.30f * room, 1, to, from, stay, tilt);
        else claws(m, 0, y + 1.15f, far + Math.min(1.25f, room), 1.55f, 1, to, from, stay, 0);
        if (landed) slide(m, q, y);
        if (!own) shed(m, q, y);
    }
    private static final float EYE = 1.62f;
    private static void slide(MagicMesh m, float q, float y) {
        for (int s = -1; s <= 1; s += 2) {                                                          // the two lines of its slide
            float on = 1 - smooth((q - 8) / 12), to = ease(q / 4);
            for (int pass = 0; pass < 2; pass++) { for (int i = 0; i <= 8; i++) { float f = i / 8f * to; m.point(0.17f * s + 0.03f * (rnd(i, 71 + s) - 0.5f), y + 0.035f + 0.004f * pass, far - 1.1f + 1.2f * f, 0.07f * sin(PI * (0.1f + 0.85f * i / 8f)) * (pass == 0 ? 0.7f : 1.5f), pass == 0 ? alpha(NIGHT, on) : alpha(blend(VIOLET, HOT, 1 - clamp(q / 7)), on)); } m.ribbon(pass == 0 ? RIBBON : BOLT, pass == 1, 1, 0); }
        }
        for (int i = 0, n = m.some(6, 3); i < n; i++) { float p = clamp(q / 10), a = TAU * rnd(i, 75), r = 0.5f + 0.9f * ease(p); if (p < 1) m.sprite(SMOKE, false, cos(a) * r, y + 0.22f + 0.3f * p, far + sin(a) * r, 0.25f + 0.35f * p, a, alpha(STORM, 0.55f * (1 - p))); }
    }
    /** What is left of the bolt runs off its body. */
    private static void shed(MagicMesh m, float q, float y) {
        for (int i = 0; i < 3; i++) {
            float on = 1 - smooth((q - 3) / 9); if (on <= 0) break;
            float a = TAU * i / 3 + 0.7f;
            for (int k = 0; k < 9; k++) { float f = k / 8f, w = a + 2.2f * f; X[k] = cos(w) * (0.42f + 0.25f * f * f); Y[k] = y + 1.6f * (1 - f) + 0.06f; Z[k] = far + sin(w) * (0.42f + 0.25f * f * f); }
            crook(9, 0.12f, 80 + i * 7, q, false); bolt(m, 9, 0.065f, clamp((q - 3) / 8), 1, on, q, i == 0 ? HOT : LILAC);
        }
    }

    /** Your own view: the trail lies behind you, so the lightning tears past you on every side while the world jumps. */
    private static void rush(MagicMesh m, float t) {
        for (int i = 0, n = m.some(18, 8); i < n; i++) {
            float q = (t - 0.28f * (i % 5)) / 4.2f; if (q <= 0 || q >= 1) continue;
            float a = TAU * (i + 0.6f * rnd(i, 91)) / n, r = 1.0f + 0.9f * rnd(i, 92), z = far + mix(12, -7, q), on = clamp(q * 5) * clamp((1 - q) * 3);
            for (int k = 0; k < 10; k++) { X[k] = cos(a) * r; float up = sin(a) * r * 0.75f, fore = z - far + 6.5f * k / 9f; Y[k] = rise + EYE + up * cos(tilt) + fore * sin(tilt); Z[k] = far + fore * cos(tilt) - up * sin(tilt); }
            crook(10, 0.07f, 95 + i * 3, t, false); bolt(m, 10, 0.042f, 0, 1.01f, on, t, i % 3 == 0 ? HOT : i % 3 == 1 ? LILAC : VIOLET);
        }
        float dark = MagicMesh.span(t, 0, 1, 2, 5);
        for (int s = -1; s <= 1; s += 2) if (dark > 0) for (int k = 0; k < 3; k++) m.sprite(CLOUD, false, s * (1.5f + 0.2f * k), rise + 1.2f + 0.6f * k, far + 1.4f, 0.8f, k + t * 0.2f, alpha(NIGHT, 0.55f * dark));
    }
}
