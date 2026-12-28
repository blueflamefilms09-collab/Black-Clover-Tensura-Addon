package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;
import static com.newuniverse.nusmp.vfx.client.follower.magic.DuskAcolyteModels.*;

/** The magic of the Dusk Acolyte: the last light of the evening. Lamp gold, dusk violet, pale blue-white; what is built (lantern, candles, bells, notes, moths) comes from {@link DuskAcolyteModels}, what is light flows. */
final class DuskAcolyteMoves {
    private static final int WHITE = 0xFFFFF8E8, PALE = 0xFFFFE6B4, GOLD = 0xFFFFBE62, AMBER = 0xFFF08A3C, ROSE = 0xFFE0708C, VIOLET = 0xFF8A66E0, DUSK = 0xFF4A3696, NIGHT = 0xFF1A1238, BLUE = 0xFFB4C8FF;
    private static final float TAU = 6.2832f;
    static final java.util.Set<String> MOVES = java.util.Set.of("dusk_moth_light", "dusk_shepherds_hook", "dusk_nine_candles", "dusk_long_shadow", "dusk_lullaby", "dusk_stole_of_mercy", "dusk_lantern_of_dusk");

    private DuskAcolyteMoves() {}

    static boolean draw(String move, MagicMesh m, float t) {
        switch (move) {
            case "dusk_moth_light" -> moths(m, t);
            case "dusk_shepherds_hook" -> hook(m, t);
            case "dusk_nine_candles" -> candles(m, t);
            case "dusk_long_shadow" -> shadow(m, t);
            case "dusk_lullaby" -> lullaby(m, t);
            case "dusk_stole_of_mercy" -> stole(m, t);
            case "dusk_lantern_of_dusk" -> lantern(m, t);
            default -> { return false; }
        }
        return true;
    }

    // ------------------------------------------------------------------ shared
    /** A place of the kit's sheet in a net: pixels in, parts out. */
    private static float px(float v) { return v / 256; }

    /** Friends or foes of the cast: how many (at most four), and where the i-th stands. Without a game the examples given. */
    private static int count(MagicMesh m, float[] own) { return m.places < 0 ? own.length / 2 : Math.min(4, m.places); }
    private static float at(MagicMesh m, float[] own, int i, int axis) { return m.places < 0 ? axis == 1 ? 0 : own[i * 2 + axis / 2] : m.place[i * 3 + axis]; }

    /** A candle flame that sways: a soft coat, a body and a white heart, 5 faces. It stands on x y z and points along dx dy dz. */
    private static void flame(MagicMesh m, float t, int k, float x, float y, float z, float dx, float dy, float dz, float half, float on) {
        if (on <= 0.02f) return;
        float a = 0.06f * sin(t * 0.55f + k * 1.9f) + 0.03f * sin(t * 1.3f + k), b = 0.05f * sin(t * 0.47f + k * 2.7f), h = 0.95f + 0.05f * sin(t * 0.9f + k * 2.3f), l = Math.abs(dx) + Math.abs(dy) + Math.abs(dz);
        dx = dx * h + a * l; dy *= h; dz = dz * h + b * l;
        m.sprite(SOFT, true, x + dx * 0.4f, y + dy * 0.4f, z + dz * 0.4f, half * 3.4f, 0, alpha(AMBER, 0.42f * on));
        m.streak(LICK, true, x + dx, y + dy, z + dz, -dx * 1.12f, -dy * 1.12f, -dz * 1.12f, half, alpha(GOLD, on), alpha(AMBER, on));
        m.streak(LICK, true, x + dx * 0.72f, y + dy * 0.72f, z + dz * 0.72f, -dx * 0.74f, -dy * 0.74f, -dz * 0.74f, half * 0.55f, alpha(WHITE, on), alpha(PALE, on));
    }

    /** A clean ring of evening light that runs out over the ground; {@code open} 0..1 from birth to gone. */
    private static void ripple(MagicMesh m, float x, float y, float z, float r, float open, int argb) {
        if (open <= 0 || open >= 1) return;
        float o = r * (1 - (1 - open) * (1 - open)), on = Math.min(1, open * 6) * (1 - open) * (1 - 0.3f * open), wide = 0.25f + 0.22f * o;
        m.ring(0, Math.max(0.001f, o - wide), alpha(argb, 0)); m.ring(0, o, alpha(argb, 0.55f * on)); m.ring(0, o + 0.10f, alpha(argb, on)); m.ring(0, o + 0.24f, alpha(argb, 0));
        m.turned(SOFT, true, x, y, z, 0, 1, 0, 22, 0, 0, 0.5f, 0.5f, 0, EVEN);
    }

    /** Gold dust that comes down round a friend in a slow turn and sinks into the breast; {@code u} 0..1. */
    private static void blessed(MagicMesh m, float t, int k, float x, float y, float z, float u) {
        if (u <= 0 || u >= 1) return;
        float on = span(u, 0, 0.18f, 0.6f, 1);
        m.sprite(SOFT, true, x, y + 1.1f, z, 1.15f, 0, alpha(GOLD, 0.34f * on));
        m.ring(0, 0.2f, alpha(GOLD, 0.35f * on)); m.ring(0, 0.75f, alpha(AMBER, 0.3f * on)); m.ring(0, 1.15f, alpha(AMBER, 0));
        m.turned(SOFT, true, x, y + 0.05f, z, 0, 1, 0, 12, 0, 0, 0.5f, 0.5f, 0, EVEN);
        for (int s = 0; s < 2; s++) {                                            // two bands of light that wind down round them
            for (int q = 0; q <= 12; q++) { float f = q / 12f, w = clamp(u * 1.9f - 0.75f * (1 - f)), a = k + s * 3.1416f + 7.5f * w, r = 0.72f - 0.5f * smooth((w - 0.55f) / 0.45f); m.point(x + cos(a) * r, y + 2.3f - 1.25f * w, z + sin(a) * r, 0.012f + 0.075f * sin(3.1416f * (float) Math.pow(f, 1.6)), alpha(s == 0 ? GOLD : AMBER, on * sin(3.1416f * (float) Math.pow(f, 1.6)) * clamp((1 - w) * 6))); }
            m.ribbon(RIBBON, true, 1, -t * 0.05f);
        }
        for (int i = 0, n = m.some(8, 5); i < n; i++) { float f = frac(rnd(i, k + 3) + u * 1.6f), a = i * 2.4f + u * 3, r = 0.75f * (1 - f * f); m.sprite(SPARK, true, x + cos(a) * r, y + 2.4f - 1.4f * f, z + sin(a) * r, 0.13f, 0, alpha(i % 3 == 0 ? WHITE : GOLD, on * sin(3.1416f * f))); }
    }

    // ------------------------------------------------------------------ Lantern of Dusk
    private static final float[] FRIENDS = {3.4f, 2.2f, -3.2f, 3.0f, 1.2f, -4.2f};
    private static final float FOOT = 4.35f, SIZE = 0.82f;
    private static float lx, lz;
    /** From the lantern's own measure to the world: it hangs over them and turns slowly on its chain. */
    private static float wx(float x, float z) { return (x * lx - z * lz) * SIZE; }
    private static float wz(float x, float z) { return (x * lz + z * lx) * SIZE; }
    private static float wy(float y) { return FOOT + y * SIZE; }

    private static void piece(MagicMesh m, Props.Model d, float drop, float from, float to, float light, int colour, float gone) {
        Props.thing(m, KIT_DUSK_ACOLYTE, d, 0, FOOT + drop, 0, 0, 1, 0, lx, 0, lz, SIZE, from, to, 1, light, colour, gone);
    }

    private static void lantern(MagicMesh m, float t) {
        if (t >= 76) return;
        float g = -0.72f + 0.022f * t + 0.05f * sin(t * 0.11f), lit = smooth((t - 22) / 5) * (1 - smooth((t - 58) / 12)), end = clamp((t - 62) / 12), breath = 1 + 0.05f * sin(t * 0.42f);
        lx = cos(g); lz = sin(g);
        float hx = wx(0.62f, 0), hy = wy(2.3f), hz = wz(0.62f, 0);              // the heart: where the flame stands
        m.sigil(SIGN_DUSK_ACOLYTE, 0, 0.07f, 0, 0, 1, 0, 2.3f, t * 0.02f, 0.10f, clamp(t / 13), clamp((t - 23) / 9), GOLD, PALE);
        m.sigil(SIGN_DUSK_ACOLYTE, 0, wy(7.35f), 0, 0, -1, 0, 1.7f, -t * 0.03f, 0.16f, clamp((t - 2) / 10), clamp((t - 61) / 11), blend(VIOLET, BLUE, 0.35f), GOLD);
        rise(m, t);
        built(m, t, lit, end);
        float chain = smooth((t - 6) / 7) * (1 - smooth((t - 63) / 9));
        if (chain > 0) {                                                        // the chain comes down out of the upper sigil
            float top = wy(7.3f), low = mix(top, wy(6.05f), chain);
            m.point(0, top, 0, 0.13f, alpha(PALE, chain)); m.point(0, low, 0, 0.13f, alpha(GOLD, chain));
            m.ribbon(CHAIN, true, (top - low) / 0.39f, 0);
        }
        if (lit > 0) {
            float flare = span(t, 23, 26.5f, 27, 36);
            m.halo(wx(-0.4f, 0), wy(3.05f), wz(-0.4f, 0), 1.6f, 3.6f * breath, alpha(AMBER, 0.36f * lit)); m.halo(0, wy(3.05f), 0, 1.4f, 2.0f, alpha(GOLD, 0.34f * lit));
            flame(m, t * 0.6f, 1, hx, wy(1.72f), hz, 0, 1.75f * SIZE * (0.4f + 0.6f * lit) * (1 + 0.2f * flare), 0, 0.36f * lit * breath, lit);
            m.light(hx, hy, hz, 1.4f * lit, AMBER, 0.42f * lit);
            shine(m, t, lit);
            if (flare > 0) m.sprite(SPARK, true, hx, hy, hz, 3.0f * flare, 0, alpha(GOLD, 0.6f * flare));
            glow(m, t, lit);
        }
        for (int k = 0; k < 4; k++) evening(m, t, (t - 26 - 8 * k) / 19);
        float floor = clamp((t - 27) / 15);                                      // its window falls on the ground, as wide as it helps
        if (floor > 0) m.sigil(SIGN_DUSK_ACOLYTE, 0, 0.05f, 0, 0, 1, 0, mix(1.6f, 7.8f, ease(floor)), 0.3f + t * 0.004f, 0.01f, 1, clamp((t - 59) / 15), alpha(AMBER, 0.62f * smooth(floor * 2.5f)), alpha(GOLD, 0.55f * smooth(floor * 2.5f)));
        for (int i = -1, n = count(m, FRIENDS); i < n; i++) {
            float x = i < 0 ? 0 : at(m, FRIENDS, i, 0), y = i < 0 ? 0 : at(m, FRIENDS, i, 1), z = i < 0 ? 0 : at(m, FRIENDS, i, 2), late = i < 0 ? 0 : 1.2f * i;
            if (i >= 0) thread(m, t, i, hx, hy, hz, x, y + 1.2f, z, (t - 27 - late) / 8, 1 - smooth((t - 54 - late) / 9));
            blessed(m, t, i + 2, x, y, z, (t - 33 - late) / 32);
        }
        for (int i = 0, n = m.some(26, 12); i < n; i++) {                       // motes of evening that sink through its light, and rise again when it is over
            float f = frac(rnd(i, 41) + t * (0.010f + 0.008f * rnd(i, 42))), a = i * 2.4f + 0.006f * t, r = 0.9f + 6 * rnd(i, 43) * (0.35f + 0.65f * f), up = 5 * end * end * rnd(i, 44);
            m.sprite(SPARK, true, cos(a) * r, 0.2f + 6.6f * (1 - f) * (1 - end) + up, sin(a) * r, 0.10f + 0.11f * rnd(i, 45), 0, alpha(i % 4 == 0 ? BLUE : PALE, smooth((t - 25) / 8) * (1 - smooth((t - 66) / 9)) * sin(3.1416f * f)));
        }
    }

    /** From the crook in their hand and from the circle at their feet two bands of light climb to the place where the lantern will hang. */
    private static void rise(MagicMesh m, float t) {
        float on = span(t, 2, 8, 17, 24);
        if (on <= 0) return;
        for (int k = 0; k < 4; k++) {
            float run = (t - 2 - 1.6f * k) / 15;
            for (int q = 0; q <= 14; q++) {
                float f = q / 14f, v = clamp(run * 1.5f - 0.5f * (1 - f)), a = k * 1.5708f + 5.2f * v + t * 0.05f, r = 2.1f * (1 - v) * (1 - 0.6f * v) + 1.5f * v * (float) Math.sqrt(1 - Math.min(1, v * v));
                m.point(cos(a) * r, 0.1f + (wy(3) - 0.1f) * v * (0.4f + 0.6f * v), sin(a) * r, 0.02f + 0.13f * sin(3.1416f * f), alpha(k % 2 == 0 ? GOLD : blend(VIOLET, BLUE, 0.4f), on * sin(3.1416f * f) * clamp((1 - v) * 7)));
            }
            m.ribbon(k % 2 == 0 ? FLAME : RIBBON, true, 1.3f, -t * 0.05f);
        }
    }

    /** Glass, frame, lattice, cap and drop: each comes as light, finds its place and becomes solid. */
    private static void built(MagicMesh m, float t, float lit, float end) {
        final float H = 6;
        float a = smooth((t - 4) / 10), b = smooth((t - 6) / 10), c = smooth((t - 9) / 9), d = smooth((t - 12) / 8), cap = ease((t - 7) / 8), drop = ease((t - 12) / 7), fade = 0.40f * smooth((t - 65) / 6), burn = clamp((t - 63) / 11);
        int hot = 0xFFFFE2A6;
        float made = 1 - smooth((t - 12) / 8), warm = Math.max(lit, Math.max(made, fade));                  // until the wick burns, and after it, the glass is dusk itself
        if (d > 0) piece(m, GLASS, 0, 0, 1 + 4.1f * d, 0.80f, blend(0xFF3C2C62, blend(0xFFFFB458, 0xFFFFE09A, lit * (0.8f + 0.2f * sin(t * 0.5f))), warm), burn);
        if (a > 0) piece(m, OUTER, 0, 0, 1 + 4.1f * a, Math.max(1 - smooth((t - 12) / 6), fade), hot, burn);
        if (b > 0) piece(m, INNER, 0, 0, 1 + 4.1f * b, Math.max(1 - smooth((t - 14) / 6), fade), hot, burn);
        if (c > 0) piece(m, LATTICE, 0, 0, 1 + 4.1f * c, Math.max(1 - smooth((t - 16) / 6), fade), hot, burn);
        if (cap > 0) piece(m, CAP, 1.15f * (1 - cap), 0, H, Math.max(1 - smooth((t - 13) / 5), fade), hot, Math.max(burn, 1 - clamp((t - 7) / 3)));
        if (drop > 0) piece(m, DROP, -1.3f * (1 - drop), 0, H, Math.max(1 - smooth((t - 17) / 5), fade), blend(hot, BLUE, 0.4f), Math.max(burn, 1 - clamp((t - 12) / 3)));
        for (int k = 0; k < 2; k++) {                                          // the two points of light that draw its outline
            float w = k == 0 ? a : b, y = 1.03f + 4.05f * w, on = sin(3.1416f * w), r = k == 0 ? 2 : 1.6f, oy = y - (k == 0 ? 3.05f : 3.25f), x = (k == 0 ? 0 : 0.78f) - (float) Math.sqrt(Math.max(0, r * r - oy * oy));
            if (on > 0.02f) { m.sprite(SPARK, true, wx(x, 0), wy(y), wz(x, 0), 0.9f, 0, alpha(WHITE, on)); m.sprite(SOFT, true, wx(x, 0), wy(y), wz(x, 0), 0.8f, 0, alpha(GOLD, 0.5f * on)); }
        }
        for (int i = 0, n = m.some(24, 10); i < n && burn > 0; i++) {            // what it was made of goes up
            float f = rnd(i, 61), e = (t - 62.5f - 4.5f * (1 - f)) / 8.5f, s = 1.2f + 2.6f * f, w = 3.2f + 2.4f * (f - 0.5f);
            if (e > 0 && e < 1) m.sprite(SPARK, true, wx(-1.9f * sin(3.1416f * f), 0) + 0.5f * sin(i + t * 0.1f), wy(1 + 4 * f) + 1.6f * e, wz(-1.9f * sin(3.1416f * f), 0) + 0.3f * cos(i * 2f), 0.2f * (1 - e) + 0.04f, 0, alpha(i % 3 == 0 ? BLUE : GOLD, sin(3.1416f * e)));
        }
    }

    /** The light in the glass: a soft crescent just in front of it, from whichever side you look. */
    private static void shine(MagicMesh m, float t, float lit) {
        float dx = m.eye(0), dy = m.eye(1) - wy(3), dz = m.eye(2), l = 0.66f / Math.max(1, (float) Math.sqrt(dx * dx + dy * dy + dz * dz));
        for (int k = 0; k < 2; k++) {
            for (int q = 0; q <= 12; q++) { float f = q / 12f, a = 1.13f + 4.4f * f, r = 1.86f, x = 0.18f + cos(a) * r * 0.97f, y = 3.1f + sin(a) * r, w = sin(3.1416f * f); m.point(wx(x, 0) + dx * l, wy(y) + dy * l, wz(x, 0) + dz * l, (k == 0 ? 0.62f : 0.26f) * w + 0.01f, alpha(k == 0 ? AMBER : PALE, lit * w * (k == 0 ? 0.6f : 0.34f + 0.05f * sin(t * 0.5f + q)))); }
            m.ribbon(SOFT, true, 0, 0.5f);
        }
    }

    /** The light under it: a soft veil that opens to the ground, and eight slanting shafts as from a window. */
    private static void glow(MagicMesh m, float t, float lit) {
        float open = ease((t - 25) / 10);
        for (int k = 0; k < 2; k++) {
            for (int q = 0; q <= 4; q++) { float f = q / 4f; m.ring(f * (FOOT - 0.1f) * open, mix(k == 0 ? 0.35f : 0.2f, k == 0 ? 7.2f : 4.2f, f * open), alpha(k == 0 ? AMBER : GOLD, lit * (k == 0 ? 0.30f : 0.30f) * (1 - f) * (q == 0 ? 0.3f : 1))); }
            m.turned(k == 0 ? SOFT : STREAK, true, 0, FOOT, 0, 0, -1, 0, 18, k == 0 ? 0 : 5, k == 0 ? 0 : 0.35f, k == 0 ? 0.5f : -t * 0.006f, k == 0 ? 0.5f : t * 0.003f, 0.05f, CORE);
        }
    }

    /** One warm ring of evening light: it leaves the lantern, widens, sinks and lies down on the ground. */
    private static void evening(MagicMesh m, float t, float u) {
        if (u <= 0 || u >= 1) return;
        float e = smooth(u), r = mix(1.7f, 7.7f, (float) Math.pow(u, 0.85)), y = mix(wy(2.4f), 0.12f, e), on = span(u, 0, 0.16f, 0.62f, 1), h = 0.22f * (1 - 0.6f * u);
        m.ring(-h, r * 1.03f, alpha(AMBER, 0)); m.ring(0, r, alpha(AMBER, 0.40f * on)); m.ring(h * 2.2f, r * 0.93f, alpha(ROSE, 0));
        m.turned(SOFT, true, 0, y, 0, 0, 1, 0, 24, 0, 0, 0.5f, 0.5f, 0, CORE);
        m.ring(-0.10f, r * 1.005f, alpha(GOLD, 0)); m.ring(0, r, alpha(GOLD, 0.95f * on)); m.ring(0.22f, r * 0.985f, alpha(AMBER, 0));
        m.turned(STREAK, true, 0, y, 0, 0, 1, 0, 24, 1, 0.3f, t * 0.01f, 0.31f + t * 0.002f, 0.4f, EVEN);
    }

    /** A thread of light from the flame to a friend's breast; {@code run} draws it, beads of light go down along it. */
    private static void thread(MagicMesh m, float t, int k, float x0, float y0, float z0, float x1, float y1, float z1, float run, float on) {
        run = smooth(run);
        if (run <= 0 || on <= 0) return;
        for (int o = 0; o < 3; o++) {
            for (int q = 0; q <= 10; q++) {
                float f = q / 10f * run, s = 0.16f * sin(f * 9 - t * 0.16f + k * 2 + o * 1.5f) * sin(3.1416f * f);
                m.point(tx(x0, x1, f) + s, ty(y0, y1, f), tx(z0, z1, f) - s, (o == 0 ? 0.24f : o == 1 ? 0.085f : 0.022f) * (0.75f + 0.25f * sin(f * 14 - t * 0.35f + k)), alpha(o == 0 ? AMBER : o == 1 ? GOLD : PALE, on * (o == 0 ? 0.26f : o == 1 ? 0.62f : 0.55f) * clamp((1 - q / 10f) * 5 + (run >= 1 ? 1 : 0.1f)) * clamp(q * 0.6f)));
            }
            m.ribbon(o == 1 ? RIBBON : SOFT, true, o == 1 ? 1.5f : 0, o == 1 ? -t * 0.05f : 0.5f);
        }
        if (run < 1) m.sprite(SPARK, true, tx(x0, x1, run), ty(y0, y1, run), tx(z0, z1, run), 0.8f, 0, alpha(PALE, on));
        else for (int b = 0; b < 2; b++) { float f = frac(t * 0.055f + 0.5f * b + 0.3f * k); m.sprite(SPARK, true, tx(x0, x1, f), ty(y0, y1, f), tx(z0, z1, f), 0.42f, 0, alpha(PALE, on * sin(3.1416f * f))); }
    }
    private static float tx(float a, float b, float f) { return mix(a, b, f * (0.55f + 0.45f * f)); }
    private static float ty(float a, float b, float f) { return mix(a, b, f * f) + 0.9f * f * (1 - f); }

    // ------------------------------------------------------------------ Moth Light
    private static final float[] NEAR = {3.0f, 2.6f, -3.4f, 3.2f, 0.8f, -3.6f};
    private static final float HX = 0.42f, HY = 1.62f, HZ = 0.72f;              // over the open hand (moth_light.py)
    private static float mx, my, mz;

    /** Where moth {@code i} is at a moment: up out of the hand in a turn, then over in a swaying arc. i below 0 stays over the hand. */
    private static void way(MagicMesh m, int i, float t) {
        if (i < 0) { mx = HX + 0.05f * sin(t * 0.3f); my = HY + 0.25f * smooth((t - 3) / 8) + 0.05f * sin(t * 0.5f); mz = HZ; return; }
        float x = at(m, NEAR, i, 0), y = at(m, NEAR, i, 1) + 2.16f, z = at(m, NEAR, i, 2), u = clamp((t - 4 - 0.8f * i) / (12 + 0.6f * i)), e = smooth(u), a = i * 2.1f + 5 * u, out = sin(3.1416f * u);
        mx = mix(HX, x, e) + (0.55f * cos(a) + 0.12f * sin(t * 1.1f + i)) * out; my = mix(HY, y, e) + 1.25f * out + 0.16f * sin(t * 0.85f + i * 2) * out; mz = mix(HZ, z, e) + 0.55f * sin(a) * out;
    }

    private static void moths(MagicMesh m, float t) {
        if (t >= 48) return;
        m.sigil(SIGN_DUSK_ACOLYTE, HX, HY - 0.20f, HZ, 0, 1, 0, 0.78f, t * 0.05f, 0.10f, clamp(t / 8), clamp((t - 17) / 9), GOLD, PALE);
        m.light(HX, HY, HZ, 0.9f * span(t, 0, 5, 14, 24), AMBER, 0.6f);
        for (int i = -1, n = count(m, NEAR); i < n; i++) {
            float late = i < 0 ? 0 : 0.8f * i, land = i < 0 ? 15 : 16 + 1.4f * i, grow = ease((t - 1.5f - late) / 5), gone = clamp((t - land - 9) / 11), size = (i < 0 ? 0.62f : 1.10f) * grow, sit = smooth((t - land + 2) / 4);
            if (grow <= 0) continue;
            way(m, i, t - 0.4f); float ax = mx, az = mz; way(m, i, t + 0.4f); float bx = mx, bz = mz; way(m, i, t);
            float x = mx, y = my, z = mz, dx = bx - ax, dz = bz - az, l = (float) Math.sqrt(dx * dx + dz * dz), hx = 0, hz = 1;
            if (i >= 0) { float gx = at(m, NEAR, i, 0) - HX, gz = at(m, NEAR, i, 2) - HZ, w = Math.max(0.1f, (float) Math.sqrt(gx * gx + gz * gz)); hx = gx / w; hz = gz / w; if (l > 1e-4f) { float k = 0.5f * (1 - sit); hx = mix(hx, dx / l, k); hz = mix(hz, dz / l, k); } }
            l = Math.max(1e-3f, (float) Math.sqrt(hx * hx + hz * hz)); hx /= l; hz /= l;
            trail(m, t, i, land, 1 - gone);
            moth(m, t, i, x, y, z, hx, hz, size, sit, gone);
            float fx = i < 0 ? 0 : at(m, NEAR, i, 0), fy = i < 0 ? 0 : at(m, NEAR, i, 1), fz = i < 0 ? 0 : at(m, NEAR, i, 2);
            float warm = span(t, land + 5, land + 13, land + 20, 47);
            if (warm > 0) {                                                       // where the dust has sunk in they glow for a while
                m.sprite(SOFT, true, fx, fy + 1.15f, fz, 0.95f, 0, alpha(AMBER, 0.40f * warm));
                m.ring(0, 0.002f, alpha(GOLD, 0.4f * warm)); m.ring(0, 0.6f, alpha(AMBER, 0.3f * warm)); m.ring(0, 1.1f, alpha(AMBER, 0)); m.turned(SOFT, true, fx, fy + 0.05f, fz, 0, 1, 0, 12, 0, 0, 0.5f, 0.5f, 0, EVEN);
            }
            float hit = (t - land) / 9;
            if (hit > 0 && hit < 1) { ripple(m, x, y - 0.1f, z, 1.3f, hit, GOLD); m.sprite(SPARK, true, x, y, z, 1.3f * (1 - hit) * (1 - hit), 0, alpha(PALE, 1 - hit)); }
            for (int q = 0, k = m.some(22, 8); q < k && gone > 0; q++) {          // it turns to gold dust from the tips of its wings, and the dust falls into them
                float f = rnd(q, 71 + i), e = clamp((t - land - 9 - 6 * f) / 10), a = q * 2.4f + 2.2f * e, r = size * (0.95f - 0.5f * f) * (1 - 0.75f * e) + 0.25f * sin(3.1416f * e);
                m.sprite(SPARK, true, x + cos(a) * r, y + 0.3f - 1.25f * e * e, z + sin(a) * r, 0.17f, a, alpha(q % 3 == 0 ? WHITE : GOLD, sin(3.1416f * e)));
            }
        }
    }

    /** One moth of warm light: two painted wings that beat on their hinges, a furry body, light round it. {@code sit} 0 = it flies steeply, 1 = it lies flat and opens and closes its wings slowly. */
    private static void moth(MagicMesh m, float t, int i, float x, float y, float z, float hx, float hz, float size, float sit, float gone) {
        if (gone >= 1) return;
        float ex = m.eye(0) - x, ez = m.eye(2) - z, el2 = Math.max(0.1f, (float) Math.sqrt(ex * ex + ez * ez)); hx = 0.54f * hx - 0.46f * ex / el2; hz = 0.54f * hz - 0.46f * ez / el2;       // it turns its back a little to who looks on: edge-on it was a bird
        float hl = (float) Math.sqrt(hx * hx + hz * hz); hx /= hl; hz /= hl;
        float el = mix(1.12f, 0.80f, sit), c = cos(el), s = sin(el), ux = hx * c, uy = s, uz = hz * c, nx = -hx * s, ny = c, nz = -hz * s, rx = uy * nz - uz * ny, ry = uz * nx - ux * nz, rz = ux * ny - uy * nx;
        float beat = mix(0.22f + 0.62f * sin(t * 1.25f + i * 1.3f), 0.20f + 0.26f * sin(t * 0.32f + i), sit);
        m.halo(x, y, z, 0.35f, 1.7f * size, alpha(AMBER, 0.42f * (1 - gone))); m.sprite(SOFT, true, x, y, z, 0.6f * size, 0, alpha(GOLD, 0.35f * (1 - gone)));
        for (int k = -1; k <= 1; k += 2) {
            float a = cos(beat) * k, b = sin(beat);
            Props.thing(m, KIT_DUSK_ACOLYTE, WING, x, y, z, ux, uy, uz, rx * a + nx * b, ry * a + ny * b, rz * a + nz * b, size, -9, 9, 1, 0.36f + 0.5f * gone, 0xFFFFE2A8, gone);
        }
        Props.thing(m, KIT_DUSK_ACOLYTE, MOTH, x, y, z, ux, uy, uz, rx, ry, rz, size, -9, 9, 1, 0.45f + 0.4f * gone, 0xFFFFE8B8, gone);
    }

    /** The gold dust that hangs in the air behind it. */
    private static void trail(MagicMesh m, float t, int i, float land, float on) {
        if (i < 0 || on <= 0) return;
        for (int o = 0; o < 2; o++) {
            for (int q = 0; q <= 9; q++) { float s = Math.min(t, land + 1) - 0.62f * (9 - q); way(m, i, s); m.point(mx, my - 0.06f * (9 - q) * 0.4f, mz, (o == 0 ? 0.22f : 0.05f) * (0.15f + q / 9f), alpha(o == 0 ? AMBER : PALE, on * q / 9f * (1 - smooth((t - land) / 7)) * (o == 0 ? 0.5f : 0.9f))); }
            m.ribbon(o == 0 ? FLAME : RIBBON, true, 1, -t * 0.04f);
        }
        for (int q = 0, n = m.some(9, 4); q < n; q++) { float s = t - 1.1f * q - 1; if (s < 4 || s > land) continue; way(m, i, s); float age = (t - s) / 11; m.sprite(SPARK, true, mx + 0.25f * (rnd(q, i + 5) - 0.5f), my - 0.7f * age * age, mz, 0.16f * (1 - age), 0, alpha(GOLD, 1 - age)); }
    }

    // ------------------------------------------------------------------ Shepherd's Hook
    private static final float SZ = 8, SHAFT = 9.4f;
    private static float fx, fy, fz, sx, sy, hr;
    /** The crook's own measure: {@code s} along the shaft from its foot, {@code l} to the side (always +z); the third way is the side of the plane it lies in. */
    private static float cx(float s, float o) { return fx + sx * s - sy * o; }
    private static float cy(float s, float o) { return fy + sy * s + sx * o; }
    /** The line of the crook at f 0..1: the shaft, then the curl. */
    private static float along(float f) { return f < 0.45f ? SHAFT * f / 0.45f : SHAFT + sin(5.0f * (f - 0.45f) / 0.55f) * hr * (1 - 0.18f * (f - 0.45f)); }
    private static float side(float f) { if (f < 0.45f) return 0; float a = 5.0f * (f - 0.45f) / 0.55f; return hr - cos(a) * hr * (1 - 0.18f * (f - 0.45f)); }

    private static void hook(MagicMesh m, float t) {
        if (t >= 44) return;
        m.hold(SZ);
        float fall = clamp((t - 8.5f) / 5.5f), el = 1.46f * (1 - fall * fall * (1.6f - 0.6f * fall)) + 0.02f + 0.05f * span(t, 14, 15.5f, 15.5f, 18), draw = smooth(t / 9), pull = smooth((t - 14.5f) / 9), off = smooth((t - 29) / 14);
        hr = 3.0f - 1.15f * pull; sx = cos(el); sy = sin(el); fx = -SHAFT; fy = 0.1f + 1.35f * fall; fz = SZ - hr;
        m.sigil(SIGN_DUSK_ACOLYTE, -SHAFT, 0.07f, fz, 0, 1, 0, 1.7f, t * 0.03f, 0.10f, clamp(t / 8), clamp((t - 14) / 9), blend(BLUE, VIOLET, 0.4f), GOLD);
        float sweep = span(t, 9, 11, 14, 18);
        if (sweep > 0) {                                                       // the air it cuts through as it comes down
            for (int q = 0; q <= 8; q++) for (int k = 0; k < 4; k++) {
                float b = clamp((t - 0.55f * (8 - q) - 8.5f) / 5.5f), g = 1.46f * (1 - b * b * (1.6f - 0.6f * b)) + 0.02f, v = k / 3f, r = SHAFT - 3.6f + 6.4f * v, on = k == 0 || k == 3 ? 0 : k == 1 ? 0.20f : 0.32f;
                m.node(fx + cos(g) * r, 0.1f + 1.35f * b + sin(g) * r, SZ - hr * (1 - v), 0.5f, 0.5f, alpha(k == 1 ? BLUE : VIOLET, sweep * (q / 8f) * (q / 8f) * on));
            }
            m.net(SOFT, true, 4);
        }
        crook(m, t, draw, off);
        float caught = clamp((t - 14) / 12);
        if (caught > 0 && caught < 1) { ripple(m, 0, 0.1f, SZ, 4.4f, caught, GOLD); }
        float in = span(t, 14, 17, 25, 32);
        for (int k = 0; k < 5 && in > 0; k++) {                                // everything near is drawn to the middle
            float run = frac(t * 0.05f + 0.4f * k), a0 = k * 1.2566f;
            for (int q = 0; q <= 8; q++) { float v = clamp(run * 1.8f - 0.8f * (1 - q / 8f)), a = a0 + 2.4f * v, r = 4.2f * (1 - v) + 0.5f; m.point(cos(a) * r, 0.15f + 0.9f * v * v, SZ + sin(a) * r, 0.02f + 0.09f * sin(3.1416f * q / 8f), alpha(k % 2 == 0 ? GOLD : BLUE, in * sin(3.1416f * q / 8f) * clamp((1 - v) * 5) * clamp(v * 8))); }
            m.ribbon(RIBBON, true, 1, -t * 0.05f);
        }
        m.hold(-1);
    }

    private static void crook(MagicMesh m, float t, float draw, float off) {
        if (draw <= 0 || off >= 1) return;
        final int N = 22, A = 5;
        float left = 1 - off;
        for (int q = 0; q <= N; q++) {                                         // the body: a round bar of light, brighter along its middle
            float f = q <= 7 ? 0.45f * q / 7f : 0.45f + 0.55f * (q - 7) / (N - 7f), d = Math.min(1 - 0.02f, f) + 0.01f, ds = along(d + 0.01f) - along(d - 0.01f), dl = side(d + 0.01f) - side(d - 0.01f), l = Math.max(1e-4f, (float) Math.sqrt(ds * ds + dl * dl));
            float s = along(f), v = side(f), r = (0.25f + 0.02f * sin(f * 38)) * (f > 0.9f ? 1 - 6 * (f - 0.9f) : 1), on = clamp((draw * 1.08f - f) * 14) * clamp((left * 1.5f - 0.5f * (1 - f)) * 1.6f);
            for (int k = 0; k <= A; k++) {
                float a = TAU * k / A, n = cos(a) * r, o = sin(a) * r, S = s - dl / l * n, L = v + ds / l * n;
                m.node(cx(S, o), cy(S, o), fz + L, 0.5f, 0.5f, alpha(blend(VIOLET, BLUE, 0.5f + 0.5f * sin(a + f * 9)), on * 0.88f));
            }
        }
        m.net(SOFT, false, A + 1);
        for (int o = 0; o < 2; o++) {                                          // its light, and one gold band wound round it like the cloth on their own crook
            int n = o < 1 ? 22 : 54;
            for (int q = 0; q <= n; q++) {
                float f = q / (float) n, a = f * 28 + t * 0.12f, r = o < 1 ? 0 : 0.31f, on = clamp((draw * 1.08f - f) * 14) * clamp((left * 1.5f - 0.5f * (1 - f)) * 1.6f) * (o >= 1 ? clamp((1 - f) * 9) : 1);
                m.point(cx(along(f), sin(a) * r), cy(along(f), sin(a) * r), fz + side(f) + cos(a) * r, o == 0 ? 0.80f : 0.095f, alpha(o == 0 ? VIOLET : GOLD, on * (o == 0 ? 0.34f : 0.9f)));
            }
            m.ribbon(o < 1 ? SOFT : RIBBON, true, o < 1 ? 0 : 9, o < 1 ? 0.5f : -t * 0.05f);
        }
        if (draw < 1) { m.sprite(SPARK, true, cx(along(draw), 0), cy(along(draw), 0), fz + side(draw), 1.5f, 0, alpha(PALE, clamp(t))); m.sprite(SOFT, true, cx(along(draw), 0), cy(along(draw), 0), fz + side(draw), 0.9f, 0, alpha(GOLD, 0.5f)); }
        float ring = span(t, 13.5f, 14.5f, 20, 32), sway = 0.5f * sin((t - 14) * 0.75f) * ring + 0.35f * span(t, 9, 12, 13, 15), there = smooth((t - 7) / 3), gone = clamp((t - 30) / 10);
        for (int k = 0; k < 5; k++) {                                          // the bells hang under the curl and ring when it closes
            float f = 0.50f + 0.097f * k, x = cx(along(f), 0), y = cy(along(f), 0) - 0.16f, z = fz + side(f), a = sway * (0.8f + 0.4f * rnd(k, 91)) + 0.12f * sin(t * 0.9f + k), c = cos(a), s = sin(a), size = 1.45f * ease((t - 7 - 0.3f * k) / 3);
            Props.thing(m, KIT_DUSK_ACOLYTE, BELL, x - s * 0.62f * size, y - c * 0.62f * size, z, s, c, 0, c, -s, 0, size, -9, 9, 1, Math.max(1 - there, 0.7f * gone), 0xFFFFE8B8, gone);
            float w = frac((t - 14 - 1.3f * (k % 3)) / 8f);
            if (t > 14 + 1.3f * (k % 3) && t < 30 && k % 2 == 0 && w > 0 && w < 1) { m.ring(0, 0.30f + 0.7f * w, alpha(GOLD, 0)); m.ring(0, 0.34f + 0.7f * w, alpha(GOLD, 0.6f * (1 - w) * (1 - w))); m.ring(0, 0.38f + 0.7f * w, alpha(GOLD, 0)); m.turned(SOFT, true, x, y - 0.4f, z, m.eye(0) - x, m.eye(1) - y, m.eye(2) - z, 12, 0, 0, 0.5f, 0.5f, 0, EVEN); }
        }
        // their crescent swings in the curl on a thread from its tip
        float tip = 0.985f, X = cx(along(tip), 0), Y = cy(along(tip), 0), Z = fz + side(tip), flat = 1 - sy, px = mix(cx(SHAFT, 0), 0, 0), pz = SZ, a = 0.55f * sin(t * 0.36f + 1) * (0.4f + 0.6f * ring), k = 0.40f * ease((t - 7) / 4), top = mix(Y, cy(SHAFT, 0) + 2.7f, flat), low = top - 0.5f;
        if (k > 0 && gone < 1) {
            float hx = mix(X, px, flat), hz = mix(Z, pz, flat), c = cos(a), s = sin(a), bx = hx - s * 5.9f * k, by = low - c * 5.9f * k;
            for (int q = 0; q <= 6; q++) { float f = q / 6f; m.point(mix(X, hx, f), mix(Y, low, f) + 0.9f * flat * sin(3.1416f * f), mix(Z, hz, f), 0.045f, alpha(GOLD, 0.9f * (1 - gone) * there)); }
            m.ribbon(RIBBON, true, 1, 0);
            float g = -0.7f + 0.25f * sin(t * 0.13f), zc = cos(g), zs = sin(g);
            m.halo(bx + s * 3 * k, by + c * 3 * k, hz, 0.7f, 1.8f * (1 - gone), alpha(AMBER, 0.5f));
            for (int q = 0; q < 6; q++) Props.thing(m, KIT_DUSK_ACOLYTE, q == 0 ? GLASS : q == 1 ? OUTER : q == 2 ? INNER : q == 3 ? LATTICE : q == 4 ? CAP : DROP, bx, by, hz, s, c, 0, c * zc, -s * zc, zs, k, -9, 9, 1, Math.max(q == 0 ? 0.85f : 0, Math.max(1 - there, 0.7f * gone)), 0xFFFFE09A, gone);
        }
    }

    // ------------------------------------------------------------------ Nine Candles
    private static final float CIRCLE = 3.7f;
    private static final int[] TALL = {2, 0, 1, 2, 1, 0, 2, 0, 1};
    private static float wick(int k) { return TALL[k] == 0 ? 1.0f : TALL[k] == 1 ? 1.55f : 2.15f; }
    private static float angle(float k) { return 1.92f - TAU * k / 9; }      // clockwise as they see it, starting ahead of them

    private static void candles(MagicMesh m, float t) {
        if (t >= 44) return;
        final float FIRST = 3.2f, STEP = 1.6f;
        float up = span(t, 16.4f, 18.6f, 21.5f, 25.5f), run = (t - FIRST) / STEP;
        m.sigil(SIGN_DUSK_ACOLYTE, 0, 0.06f, 0, 0, 1, 0, 2.7f, -t * 0.03f, 0.05f, clamp(t / 14), clamp((t - 24) / 12), blend(VIOLET, BLUE, 0.3f), GOLD);
        for (int o = 0; o < 2; o++) {                                          // the circle, written by the running flame
            for (int q = 0; q <= 27 && t < 34; q++) { float f = q / 3f, a = angle(f); m.point(cos(a) * CIRCLE, 0.06f, sin(a) * CIRCLE, o == 0 ? 0.34f : 0.06f, alpha(o == 0 ? AMBER : GOLD, clamp((run - f) * 3) * (1 - smooth((t - 25) / 9)) * (o == 0 ? 0.4f : 0.8f))); }
            m.blade(o == 0 ? SOFT : RIBBON, true, o == 0 ? 0 : 8, o == 0 ? 0.5f : -t * 0.03f, 0, 1, 0);
        }
        for (int k = 0; k < 9; k++) {
            float a = angle(k), c = cos(a), s = sin(a), x = c * CIRCLE, z = s * CIRCLE, h = wick(k), rise = ease((t - 0.45f * k) / 5), sink = smooth((t - 33 - 0.5f * k) / 7), lit = clamp((t - FIRST - STEP * k) / 1.5f), out = smooth((t - 24 - 0.35f * k) / 2.4f);
            if (rise <= 0 || sink >= 1) continue;
            float base = -(h + 0.2f) * (1 - rise) - (h + 0.2f) * sink;
            Props.Model d = TALL[k] == 0 ? CANDLE_A : TALL[k] == 1 ? CANDLE_B : CANDLE_C;
            Props.thing(m, KIT_DUSK_ACOLYTE, d, x, base, z, 0, 1, 0, s, 0, -c, 1, -base, 9, 1, Math.max(0.75f * (1 - rise), 0.10f + 0.24f * lit * (1 - out)), 0xFFFFE2B0, 0);
            float glow = Math.max(1 - rise, sink > 0 ? sin(3.1416f * sink) : 0);
            if (glow > 0.02f) m.sign(SOFT, true, x, 0.05f, z, 0, 1, 0, 0.9f, 0, alpha(GOLD, 0.6f * glow));
            if (base < -0.8f * h) continue;
            float y = base + h, on = lit * (1 - out), jump = 1 + 0.9f * span(t, FIRST + STEP * k, FIRST + STEP * k + 1, FIRST + STEP * k + 1, FIRST + STEP * k + 4);
            flame(m, t, k, x, y, z, -c * 0.5f * up, 0.5f * jump + 0.5f * up, -s * 0.5f * up, 0.125f * (1 + 0.4f * up), on);
            if (on > 0) m.sign(SOFT, true, x, 0.05f, z, 0, 1, 0, 1.5f, 0, alpha(AMBER, 0.35f * on));
            if (up > 0) for (int o = 0; o < 2; o++) {                             // all flames stretch inward and up and meet
                int n = 9;
                for (int q = 0; q <= n; q++) { float f = q / (float) n * Math.min(1, up * 1.15f), b = a - 0.55f * f * f - 0.03f * sin(f * 8 - t * 0.7f + k), r = CIRCLE * (1 - f * f * 0.93f); m.point(cos(b) * r, mix(y + 0.1f, 5.1f, 1 - (1 - f) * (1 - f)), sin(b) * r, (o == 0 ? 0.33f : o == 1 ? 0.15f : 0.035f) * (0.2f + 1.05f * sin(3.1416f * Math.min(1, 0.14f + f * 0.86f))), alpha(o == 0 ? AMBER : o == 1 ? GOLD : PALE, up * (o == 0 ? 0.62f : 0.7f) * (1 - 0.35f * f))); }
                m.ribbon(o == 0 ? FLAME : o == 1 ? RIBBON : SOFT, true, o == 2 ? 0 : 1.6f, o == 2 ? 0.5f : -t * 0.10f);
            }
            float smoke = (t - 26 - 0.35f * k) / 15;                              // nine threads of smoke
            if (smoke > 0 && smoke < 1) for (int o = 0; o < 2; o++) {
                for (int q = 0; q <= 9; q++) { float f = q / 9f, g = f * smooth(smoke * 2.2f), w = 0.42f * g; m.point(x + w * sin(g * 7 - t * 0.17f + k * 1.7f), y + 0.05f + 3.0f * g + 0.8f * smoke * f, z + w * cos(g * 6 - t * 0.14f + k), (o == 0 ? 0.03f + 0.26f * f : 0.02f + 0.05f * f), alpha(o == 0 ? 0xFF9C90C4 : 0xFFD8D0F0, span(smoke, 0, 0.15f, 0.45f, 1) * (1 - f * 0.75f) * clamp(f * 9) * (o == 0 ? 0.6f : 0.8f))); }
                m.ribbon(RIBBON, false, 1.2f, -t * 0.03f);
            }
        }
        if (run > -0.6f && run < 8.3f) {                                       // the flame that runs from wick to wick
            float f = Math.max(0, run);
            for (int o = 0; o < 2; o++) {
                for (int q = 0; q <= 10; q++) { float g = Math.max(0, f - 0.13f * (10 - q)), b = angle(g); m.point(cos(b) * CIRCLE, hop(g), sin(b) * CIRCLE, (o == 0 ? 0.24f : 0.09f) * q / 10f + 0.005f, alpha(o == 0 ? AMBER : PALE, q / 10f * clamp(run + 0.6f) * 0.95f)); }
                m.ribbon(o == 0 ? FLAME : RIBBON, true, 1.2f, -t * 0.08f);
            }
            float b = angle(f); m.light(cos(b) * CIRCLE, hop(f), sin(b) * CIRCLE, 0.75f, GOLD, 0.8f); m.sprite(SPARK, true, cos(b) * CIRCLE, hop(f), sin(b) * CIRCLE, 0.8f, 0, PALE);
        }
        if (up > 0) { m.light(0, 5.0f, 0, 1.5f * up, AMBER, 0.5f * up); m.sprite(SPARK, true, 0, 5.0f, 0, 1.7f * span(t, 17, 18.6f, 19, 25), 0, alpha(GOLD, up)); }
        float w = (t - 18) / 13, v = (t - 19.5f) / 13;
        if (w > 0 && w < 1) { ripple(m, 0, 0.12f, 0, 5.4f, w, GOLD); }
        if (v > 0 && v < 1) ripple(m, 0, 0.2f, 0, 5.0f, v, VIOLET);
        for (int i = 0, n = m.some(26, 10); i < n; i++) { float e = (t - 19 - 6 * rnd(i, 101)) / 14; if (e <= 0 || e >= 1) continue; float a = i * 2.4f, r = 0.5f + 4 * rnd(i, 102) * (0.4f + 0.6f * e); m.sprite(SPARK, true, cos(a) * r, 4.9f - 2.6f * e * e + 1.2f * e, sin(a) * r, 0.18f * (1 - e) + 0.05f, 0, alpha(i % 3 == 0 ? WHITE : GOLD, 1 - e)); }
    }
    /** How high the running flame is between two wicks. */
    private static float hop(float f) { int k = Math.min(8, (int) f); float q = f - k; return 0.15f + mix(wick(k), wick(Math.min(8, k + 1)), smooth(q)) + 0.45f * sin(3.1416f * q); }

    // ------------------------------------------------------------------ Long Shadow
    private static final float ROOTX = -0.64f, ROOTZ = 0.45f, FAR = 8.5f, CURL = 1.4f;
    /** The outline of the crook on the ground: f 0..1 from its foot to the end of the curl. */
    private static float gx(float f) { if (f < 0.6f) return ROOTX * (1 - 0.35f * f / 0.6f) + 0.08f * sin(f * 9); float a = 4.6f * (f - 0.6f) / 0.4f; return gx(0.5999f) + (1 - cos(a)) * CURL * (1 - 0.1f * a / 4.6f); }
    private static float gz(float f) { if (f < 0.6f) return ROOTZ + (FAR - ROOTZ) * f / 0.6f; float a = 4.6f * (f - 0.6f) / 0.4f; return FAR + sin(a) * CURL * 1.25f; }
    private static float gw(float f) { return f < 0.6f ? 0.15f + 0.29f * f / 0.6f : 0.44f * (1 - 0.8f * smooth((f - 0.75f) / 0.25f)) + 0.02f; }

    private static void shadow(MagicMesh m, float t) {
        if (t >= 40) return;
        float sun = ease(t / 9) * (1 - smooth((t - 27) / 11)), run = smooth((t - 6.5f) / 6.5f), off = smooth((t - 28) / 11);
        sunset(m, t, sun);
        m.sigil(SIGN_DUSK_ACOLYTE, ROOTX, 0.08f, 0.27f, 0, 1, 0, 1.25f, t * 0.03f, 0.05f, clamp((t - 1) / 8), clamp((t - 16) / 9), blend(VIOLET, ROSE, 0.35f), GOLD);
        if (run > 0) {
            float reach = run * 1.06f, stay = 1 - off;
            for (int pass = 0; pass < 2; pass++) {                              // a wide soft edge, then the deep middle
                for (int q = 0; q <= 30; q++) {
                    float f = q <= 8 ? 0.6f * q / 8f : 0.6f + 0.4f * (q - 8) / 22f, d = Math.min(0.99f, Math.max(0.01f, f)), dx = gx(d + 0.01f) - gx(d - 0.01f), dz = gz(d + 0.01f) - gz(d - 0.01f), l = Math.max(1e-4f, (float) Math.sqrt(dx * dx + dz * dz)), on = clamp((reach - f) * 12) * stay * (pass == 0 ? 0.55f : 0.93f), w = gw(f) * (pass == 0 ? 1.9f : 1) * (0.94f + 0.06f * sin(f * 30 - t * 0.4f));
                    for (int k = -1; k <= 1; k++) m.node(gx(f) - dz / l * w * k, 0.045f + 0.012f * pass, gz(f) + dx / l * w * k, 0.5f + (pass == 0 ? 0.48f : 0.22f) * k, 0.5f, alpha(pass == 0 ? DUSK : NIGHT, on));
                }
                m.net(SOFT, false, 3);
            }
            for (int s = -1; s <= 1; s += 2) {                                   // its rim of gold
                for (int q = 0; q <= 36; q++) {
                    float f = q <= 11 ? 0.6f * q / 11f : 0.6f + 0.4f * (q - 11) / 25f, d = Math.min(0.99f, Math.max(0.01f, f)), dx = gx(d + 0.01f) - gx(d - 0.01f), dz = gz(d + 0.01f) - gz(d - 0.01f), l = Math.max(1e-4f, (float) Math.sqrt(dx * dx + dz * dz)), w = gw(f) * 1.06f + 0.02f;
                    m.point(gx(f) - dz / l * w * s, 0.07f, gz(f) + dx / l * w * s, 0.06f, alpha(blend(GOLD, AMBER, f), clamp((reach - f) * 12) * clamp(f * 14) * stay * 0.95f));
                }
                m.ribbon(RIBBON, true, 7, -t * 0.05f);
            }
            crescent(m, t, clamp((run - 0.85f) * 7) * stay);
            if (run < 1) { m.sign(SOFT, true, gx(Math.min(1, reach)), 0.08f, gz(Math.min(1, reach)), 0, 1, 0, 1.3f, 0, alpha(AMBER, 0.8f * (1 - run))); }
        }
        for (int k = 0; k < 5; k++) hand(m, t, k);
        float hit = (t - 12) / 12;
        if (hit > 0 && hit < 1) ripple(m, gx(0.55f) + 0.4f, 0.1f, 7, 4.2f, hit, VIOLET);
        for (int i = 0, n = m.some(9, 6); i < n && run > 0; i++) {            // dusk that smokes off it
            float f = rnd(i, 111), e = frac(t * 0.045f + rnd(i, 112));
            if (f > run) continue;
            m.sprite(SMOKE, false, gx(f) + 0.5f * (rnd(i, 113) - 0.5f), 0.12f + 1.0f * e, gz(f), 0.22f + 0.45f * e, i + t * 0.02f, alpha(i % 3 == 0 ? VIOLET : DUSK, 0.62f * sin(3.1416f * e) * (1 - off)));
        }
    }

    /** The shadow of the crescent lantern that hangs in the curl. */
    private static void crescent(MagicMesh m, float t, float on) {
        if (on <= 0) return;
        float x = gx(0.6f) + CURL * 0.98f, z = FAR + 0.05f;
        for (int q = 0; q <= 12; q++) { float a = 0.95f + 4.4f * q / 12f, w = sin(3.1416f * q / 12f); for (int k = 0; k < 2; k++) { float r = 0.60f - 0.30f * w * k; m.node(x + cos(a) * r, 0.065f, z + sin(a) * r * 1.2f, 0.5f, 0.5f, alpha(NIGHT, on * 0.93f)); } }
        m.net(SOFT, false, 2);
        for (int q = 0; q <= 12; q++) { float a = 0.95f + 4.4f * q / 12f; m.point(x + cos(a) * 0.62f, 0.075f, z + sin(a) * 0.744f, 0.045f, alpha(AMBER, on * 0.9f)); }
        m.ribbon(RIBBON, true, 3, -t * 0.05f);
    }

    /** The low sun behind them, half under the edge of the ground, with long clouds of evening before it. */
    private static void sunset(MagicMesh m, float t, float on) {
        if (on <= 0.01f) return;
        float y = -2.3f + 2.9f * on, z = -6.5f, r = 2.35f, before = smooth((m.eye(2) - z - 0.5f) / 4);      // whoever stands behind the sun sees them through its glow, not a wall
        m.halo(0, Math.max(0.3f, y), z, 2.2f, 6.2f, alpha(AMBER, 0.42f * on)); m.halo(0, Math.max(0.3f, y), z, 2, 4.0f, alpha(ROSE, 0.40f * on));
        float ex = m.eye(0), ey = m.eye(1) - y, ez = m.eye(2) - z;
        if (before > 0.02f) {
            m.ring(0, 0.001f, alpha(blend(0xFFFF8A50, 0xFFFFD084, on), before)); m.ring(0, r * 0.62f, alpha(blend(0xFFF87044, 0xFFFFB45E, on), before)); m.ring(0, r, alpha(blend(0xFFE05044, 0xFFF8864A, on), before));
            m.turned(MOON, false, 0, y, z, ex, ey, ez, 26, 0, 0, 0.5f, 0.5f, 0, EVEN);
        }
        on *= before;
        if (on <= 0.01f) return;
        m.ring(0, r * 0.96f, alpha(GOLD, 0.55f * on * before)); m.ring(0, r * 1.05f, alpha(AMBER, 0.55f * on * before)); m.ring(0, r * 1.6f, alpha(ROSE, 0));
        m.turned(SOFT, true, 0, y, z, ex, ey, ez, 26, 0, 0, 0.5f, 0.5f, 0, EVEN);
        m.facing(0, y, z, SEE);
        float rx = SEE[3], rz = SEE[5];
        for (int k = 0; k < 5; k++) {                                          // clouds
            float w = 3.6f + 1.8f * rnd(k, 121), h = 0.45f + 0.52f * k, off = (rnd(k, 122) - 0.5f) * 3.4f + 0.02f * t, front = r + 0.15f;
            for (int q = 0; q <= 8; q++) { float f = q / 4f - 1; m.point(rx * (off + f * w) + SEE[0] * front, h + 0.07f * sin(f * 4 + k) - 0.4f * (1 - on), z + rz * (off + f * w) + SEE[2] * front, (0.16f + 0.13f * rnd(k, 123)) * (1 - f * f) + 0.01f, alpha(blend(0xFF8A4A9A, 0xFFC0607E, k / 4f), on * 0.8f * (1 - f * f))); }
            m.ribbon(SOFT, false, 0, 0.5f);
        }
    }

    private static final float[] SEE = new float[10], REACH = {0.80f, 1.05f, 1.12f, 1.0f, 0.62f};
    /** A hand of dusk: it rises out of the shadow on a long wrist, opens, closes on what is there and sinks back. Dark and soft, with violet light round it. */
    private static void hand(MagicMesh m, float t, int k) {
        float u = (t - 8.6f - 0.55f * k) / 5, down = smooth((t - 23 - 0.6f * k) / 9), up = ease(u) * (1 - down), z = 2.6f + 1.85f * k, s = k % 2 == 0 ? 1 : -1;
        if (up <= 0.02f) return;
        float x = -0.35f + s * (0.95f + 0.25f * rnd(k, 131)), grip = smooth((t - 13 - 0.5f * k) / 6) * (1 - down), size = 1.22f + 0.30f * rnd(k, 132), sway = 0.10f * sin(t * 0.3f + k * 2);
        m.facing(x, 1, z, SEE);
        float rx = SEE[3], rz = SEE[5], lean = -s * 0.45f * (rx >= 0 ? 1 : -1), H = 1.45f * size * up, px = x + rx * (lean * 0.6f + sway), pz = z + rz * (lean * 0.6f + sway);
        for (int o = 0; o < 2; o++) {
            float fat = o == 0 ? 1.75f : 2.7f; int c = o == 0 ? 0xFF1E1246 : VIOLET; float a = (o == 0 ? 1 : 0.34f) * clamp(up * 4);
            for (int q = 0; q <= 6; q++) { float f = q / 6f, w = 0.30f - 0.19f * sin(1.7f * f) + (q == 6 ? 0.17f : q == 5 ? 0.13f : 0); m.point(mix(x, px, f * f), 0.02f + (H + 0.16f * size) * f, mix(z, pz, f * f), w * size * fat, alpha(c, a * clamp(f * 5 + 0.25f) * (o == 1 && q > 4 ? 0.6f : 1))); }
            m.blade(SOFT, o == 1, 0, 0.5f, rx, 0, rz);
            for (int j = 0; j < 5; j++) {                                        // four fingers and a thumb
                float open = (j == 4 ? 1.15f * s : (j - 1.5f) * 0.21f) * (1 - 0.45f * grip) + lean * 0.35f, l = REACH[j] * 0.66f * size * clamp(up * 1.4f - 0.2f), bx = (j == 4 ? 0.17f * s : (j - 1.5f) * 0.125f) * size, by = H + (j == 4 ? -0.02f : 0.12f) * size, bend = grip * 1.9f + 0.25f + 0.12f * sin(t * 0.35f + j + k);
                float cxx = px + rx * bx, cyy = by, czz = pz + rz * bx, dirx = sin(open), diry = cos(open), toward = 0;
                for (int q = 0; q <= 5; q++) {
                    float f = q / 5f; m.point(cxx, cyy, czz, (0.115f - 0.055f * f) * size * fat, alpha(c, a * (o == 0 ? 1 : clamp(0.25f + f * 1.6f))));
                    float g = bend * f, st = l / 5; cxx += (rx * dirx * cos(g * 0.5f) + SEE[0] * sin(g) * 0.8f) * st; cyy += diry * cos(g) * st; czz += (rz * dirx * cos(g * 0.5f) + SEE[2] * sin(g) * 0.8f) * st;
                }
                m.blade(SOFT, o == 1, 0, 0.5f, rx * diry, -dirx, rz * diry);
            }
        }
    }

    // ------------------------------------------------------------------ Lamplighter's Lullaby
    /** The band of music at {@code v} 0..1, line {@code j} of five: from the crook over to the spot, then round it; {@code rest} 0..1 lays it down as a blanket. */
    private static void music(float v, int j, float t, float rest) {
        float near = smooth(v / 0.30f), turn = clamp((v - 0.04f) / 0.96f), a = -2.5f + turn * 11.4f + 0.02f * t, r = 3.35f - 0.75f * turn, h = 0.95f + 2.1f * turn + 0.20f * sin(v * 16 - t * 0.13f), gap = 0.19f + 0.035f * sin(v * 11 + t * 0.1f);
        float x = mix(-0.95f, cos(a) * r, near), y = mix(1.75f, h, near) + (j - 2) * gap * (0.25f + 0.75f * near), z = mix(0.6f, SZ + sin(a) * r, near) , q = 0.75f + 0.88f * j, b = a * (1 - 0.0f * rest), e = smooth(rest);
        float wide = q + 0.16f * sin(b * 5 + t * 0.12f + j), low = 0.16f + 0.10f * sin(b * 3 - t * 0.14f + j * 1.3f) + 0.05f * (4 - j);
        mx = mix(x, cos(b) * wide, e); my = mix(y, low, e); mz = mix(z, SZ + sin(b) * wide, e);
    }

    private static void lullaby(MagicMesh m, float t) {
        if (t >= 56) return;
        float head = smooth((t - 1.5f) / 13), rest = clamp((t - 21) / 15), tail = rest > 0 ? 0.42f * smooth(rest * 1.5f) : 0, on = 1 - smooth((t - 45) / 11);
        m.sigil(SIGN_DUSK_ACOLYTE, 0, 0.06f, SZ, 0, 1, 0, 4.4f, t * 0.012f, 0.03f, clamp((t - 2) / 13), clamp((t - 20) / 14), blend(DUSK, VIOLET, 0.6f), alpha(BLUE, 0.7f));
        for (int j = -1; j < 5 && head > 0; j++) {                              // under the five lines a veil of soft light
            for (int q = 0; q <= 44; q++) { float f = q / 44f, v = mix(tail, head, f); music(v, j < 0 ? 2 : j, t, rest); m.point(mx, my, mz, j < 0 ? 0.62f : 0.045f, alpha(j < 0 ? VIOLET : j == 2 ? PALE : j % 2 == 0 ? GOLD : 0xFF7C78F0, on * clamp(f * 9) * clamp((1 - f) * 12) * (j < 0 ? 0.20f * (1 - rest) : j == 2 ? 0.6f : 0.9f))); }
            m.ribbon(j < 0 ? SOFT : RIBBON, true, j < 0 ? 0 : 6, j < 0 ? 0.5f : -t * 0.03f);
        }
        if (rest > 0) {                                                        // the blanket: thin, soft, with slow folds
            float there = smooth(rest * 1.4f - 0.3f) * on;
            for (int q = 0; q <= 5; q++) for (int k = 0; k <= 20; k++) {
                float f = q / 5f, a = TAU * k / 20, fold = sin(a * 4 + 2.2f * sin(f * 5) + t * 0.05f) * f, r = 4.7f * f * (1 + 0.035f * sin(a * 5 + 1)) * (0.75f + 0.25f * smooth(rest));
                m.node(cos(a) * r, q == 5 ? 0.03f : 0.10f + 0.07f * fold + 0.9f * (1 - smooth(rest * 1.15f)), SZ + sin(a) * r, 0.5f, 0.5f, alpha(blend(blend(DUSK, 0xFF2C2068, f), 0xFF9C84EC, 0.42f + 0.50f * fold), there * (q == 5 ? 0 : q == 4 ? 0.62f : 0.75f)));
            }
            m.net(SOFT, false, 21);
        }
        for (int i = 0; i < 7; i++) {                                          // the notes: small lamps that ride on the lines
            float v0 = 0.33f + 0.094f * i, born = 1.5f + 13 * v0 * 0.9f, v = Math.min(v0, v0 * smooth((t - born + 5) / 7)) + 0.0008f * t, big = 0.82f * ease((t - born + 3) / 5), out = clamp((t - 36 - 1.1f * i) / 9);
            int j = (i * 3 + 1) % 5;
            v = Math.min(v, head); big *= clamp(head * 6);
            if (big <= 0 || out >= 1 || t < 2) continue;
            music(Math.max(tail + 0.03f, v), j, t, rest);
            float x = mx, y = my, z = mz; m.facing(x, y, z, SEE);
            float a = 0.22f * sin(t * 0.28f + i * 1.4f) + 0.5f * rest * (i % 2 == 0 ? 1 : -1), c = cos(a), s = sin(a), bob = 0.05f * sin(t * 0.4f + i);
            m.sprite(SOFT, true, x, y + bob, z, 0.8f * big, 0, alpha(AMBER, 0.60f * (1 - out)));
            Props.thing(m, KIT_DUSK_ACOLYTE, NOTE, x, y + bob + 0.1f * rest, z, s * SEE[3], c, s * SEE[5], c * SEE[3], -s, c * SEE[5], big, -9, 9, 1, Math.max(0.42f * (1 - rest), 0.8f * out), 0xFFFFE2A0, out);
            m.sprite(SPARK, true, x + SEE[0] * 0.3f, y + bob, z + SEE[2] * 0.3f, 0.45f * big, 0, alpha(PALE, 0.8f * (1 - out) * (1 - 0.6f * rest)));
        }
        eyes(m, t);
        for (int i = 0, n = m.some(16, 8); i < n; i++) { float f = frac(t * 0.014f + rnd(i, 141)), a = i * 2.4f, r = 0.8f + 3.8f * rnd(i, 142); m.sprite(SPARK, true, cos(a) * r, 0.3f + 4.2f * (1 - f), SZ + sin(a) * r, 0.13f, 0, alpha(i % 3 == 0 ? GOLD : BLUE, smooth((t - 14) / 6) * on * sin(3.1416f * f))); }
    }

    /** Two great eyes of light over the spot: half open at first, then they fall shut, and lashes lie on them. They look at you from every side. */
    private static void eyes(MagicMesh m, float t) {
        float on = span(t, 8, 15, 42, 53), shut = smooth((t - 13) / 9), y = 5.3f - 0.25f * shut + 0.05f * sin(t * 0.14f);
        if (on <= 0) return;
        m.hold(SZ);
        m.facing(0, y, SZ, SEE);
        float rx = SEE[3], rz = SEE[5];
        for (int s = -1; s <= 1; s += 2) {
            float mid = s * 1.45f, w = 1.0f, up = mix(0.42f, -0.36f, shut);
            m.sprite(SOFT, true, rx * mid, y - 0.1f, SZ + rz * mid, 1.5f, 0, alpha(VIOLET, 0.42f * on));
            if (shut < 0.95f) { m.sprite(SOFT, true, rx * mid, y - 0.02f, SZ + rz * mid, 0.55f * (1 - shut) + 0.05f, 0, alpha(BLUE, 0.9f * on * (1 - shut))); m.sprite(SPARK, true, rx * mid, y, SZ + rz * mid, 0.6f * (1 - shut), 0, alpha(WHITE, on * (1 - shut))); }
            for (int o = 0; o < 4; o++) {                                        // the upper lid (soft and sharp), the lower one, the fold above
                float bow = o == 2 ? -0.36f : o == 3 ? up + 0.30f : up, wide = o == 3 ? 0.86f : 1, pen = clamp((t - 8 - (o == 3 ? 3 : 0)) / 7) * 1.2f;
                for (int q = 0; q <= 12; q++) { float f = q / 6f - 1, x = mid + s * f * w * wide, thin = 1 - f * f; m.point(rx * x, y + bow * thin + (o == 3 ? 0.12f : 0), SZ + rz * x, (o == 0 ? 0.24f : o == 1 ? 0.085f : 0.045f) * (0.25f + 0.75f * thin), alpha(o == 0 ? AMBER : o == 3 ? 0xFF8C88F4 : GOLD, on * clamp((pen - (f + 1) / 2) * 6) * (o == 0 ? 0.45f : o == 2 ? 1 - shut : o == 3 ? 0.6f : 1))); }
                m.ribbon(o == 0 ? SOFT : RIBBON, true, o == 0 ? 0 : 2, o == 0 ? 0.5f : t * 0.01f);
            }
            for (int q = 0; q < 6; q++) {                                        // lashes, longer to the outer side
                float f = -0.62f + 0.29f * q, x = mid + s * f * w, thin = 1 - f * f, l = (0.26f + 0.16f * (f + 0.6f)) * smooth((t - 11 - 0.4f * q) / 5), way = mix(0.9f, -0.85f, shut), y0 = y + up * thin;
                for (int k = 0; k <= 3; k++) { float g = k / 3f, X = x + s * (f * 0.55f + 0.12f) * l * g + s * 0.10f * g * g; m.point(rx * X, y0 + way * l * g + 0.10f * g * g * shut, SZ + rz * X, 0.05f * (1 - g) + 0.008f, alpha(PALE, on * (1 - 0.35f * g))); }
                m.ribbon(SOFT, true, 0, 0.5f);
            }
        }
        m.hold(-1);
    }

    // ------------------------------------------------------------------ Stole of Mercy
    private static float ba, br, by;
    /** Band {@code k} at {@code v} 0..1: it starts on the shoulder, swings out and winds down round them, one band to the left, one to the right; they pass over and under each other. {@code off} lifts it away. */
    private static void band(float v, int k, float t, float off) {
        float out = smooth(v / 0.13f), s = k == 0 ? 1 : -1, w = clamp((v - 0.05f) / 0.95f);
        ba = (k == 0 ? 0.25f : 2.89f) + s * 12.9f * w + 0.012f * t + s * 1.4f * off * v;
        br = mix(0.28f, 1.16f - 0.10f * w + s * 0.075f * cos(2 * (ba - 0.012f * t) + 0.4f), out) + 0.035f * sin(t * 0.22f + v * 10 + k) + off * (0.5f + 2.0f * v + 0.35f * sin(v * 13 - t * 0.5f));
        by = mix(1.40f, 2.22f - 2.02f * w, out) + 0.03f * sin(v * 14 + t * 0.2f) + off * (1.1f + 2.4f * (1 - v) + 0.35f * sin(v * 11 + t * 0.45f + k));
    }

    private static void stole(MagicMesh m, float t) {
        if (t >= 48) return;
        final int N = 58;
        float len = smooth((t - 1.5f) / 11), off = smooth((t - 35) / 13), left = 1 - smooth((t - 38) / 9.5f);
        m.sigil(SIGN_DUSK_ACOLYTE, 0, 0.06f, 0, 0, 1, 0, 1.75f, t * 0.025f, 0.05f, clamp(t / 11), clamp((t - 31) / 12), blend(BLUE, VIOLET, 0.35f), GOLD);
        for (int k = 0; k < 2 && len > 0.01f && left > 0; k++) {
            for (int q = 0; q <= N; q++) {
                float v = len * q / N; band(v, k, t, off);
                float c = cos(ba), s = sin(ba), out = smooth(v / 0.13f), high = mix(0.16f, 0.42f, out) * (0.96f + 0.04f * sin(q)), tilt = 0.10f * sin(v * 17 + t * 0.15f) + 0.6f * off * sin(v * 9 + t * 0.4f), u = v * 3.6f + k * 0.06f;
                float side = c * (m.eye(0) - c * br) + s * (m.eye(2) - s * br), light = side > 0 ? 0.86f + 0.14f * (0.55f * c - 0.83f * s) : 0.76f;
                int col = shade(blend(0xFFFFFFFF, 0xFFFFE2B0, 0.55f * smooth((v - len + 0.12f) / 0.12f) * (1 - smooth((t - 12) / 4)) + 0.7f * off), light);
                for (int e = 0; e < 3; e++) {                                    // cloth in two halves, then the fringe that hangs from its lower edge
                    float y = e == 0 ? high : e == 1 ? 0 : -0.19f, r = br + (e == 0 ? tilt * 0.12f : e == 2 ? 0.05f * sin(v * 60 + t * 0.6f) : 0);
                    m.node(c * r, by + y - high * 0.5f, s * r, u, px(e == 0 ? 0.3f : e == 1 ? 27.8f : 39.7f), alpha(col, left * (e == 2 ? 0.96f : 1)));
                }
            }
            m.net(KIT_DUSK_ACOLYTE, false, 3);
            for (int e = 0; e < 2; e++) {                                        // light runs along both hems
                for (int q = 0; q <= 48; q++) { float v = len * q / 48f; band(v, k, t, off); float beat = 0.35f + 0.65f * (float) Math.pow(0.5f + 0.5f * sin(v * 16 - t * 0.35f + e), 3); m.point(cos(ba) * (br + 0.015f), by + (e == 0 ? 0.5f : -0.5f) * mix(0.16f, 0.42f, smooth(v / 0.13f)), sin(ba) * (br + 0.015f), 0.034f, alpha(e == 0 ? GOLD : AMBER, left * beat * 0.7f)); }
                m.ribbon(RIBBON, true, 8, -t * 0.03f);
            }
            band(len, k, t, off);                                              // the roll it still has to give, then the tassels at its end
            float x = cos(ba) * br, z = sin(ba) * br, roll = 0.24f * (float) Math.sqrt(Math.max(0, 1 - len));
            if (roll > 0.02f) { m.ring(-0.21f, roll, 0xFFD8DAF0); m.ring(0.21f, roll, 0xFFFFFFFF); m.turned(KIT_DUSK_ACOLYTE, false, x, by, z, 0, 1, 0, 10, 0.4f, px(-27), px(27.5f), t * 0.3f, 0, EVEN); }
            m.sprite(SPARK, true, x, by, z, 0.42f * (1 - smooth((t - 12) / 4)), 0, alpha(PALE, clamp(t - 1.5f)));
            for (int q = 0; q < 3 && len > 0.9f; q++) { float a = ba + (k == 0 ? 1 : -1) * 0.03f, y = by + 0.16f - 0.16f * q, w = 0.12f * sin(t * 0.3f + q * 1.3f + k); m.streak(LICK, true, x, y, z, -sin(a) * (k == 0 ? 0.34f : -0.34f), -0.16f + w, cos(a) * (k == 0 ? 0.34f : -0.34f), 0.06f, alpha(PALE, left), alpha(GOLD, left)); }
        }
        float close = (t - 11.5f) / 11, calm = span(t, 11, 14, 33, 41);
        if (close > 0 && close < 1) { ripple(m, 0, 0.12f, 0, 3.4f, 0.3f + 0.7f * close, alpha(GOLD, clamp(close * 6))); }
        if (calm > 0) {                                                        // the warmth inside
            for (int q = 0; q <= 5; q++) { float f = q / 5f; m.ring(2.5f * f, 0.98f * (float) Math.sqrt(Math.max(0.02f, 1 - (f * 1.7f - 0.75f) * (f * 1.7f - 0.75f))), alpha(q == 0 || q == 5 ? AMBER : GOLD, 0.30f * calm * (0.9f + 0.1f * sin(t * 0.3f)))); }
            m.turned(FLAME, true, 0, 0.05f, 0, 0, 1, 0, 14, 2, 1, -t * 0.012f, t * 0.004f, 0.2f, RIM);
            m.sprite(SOFT, true, 0, 1.2f, 0, 1.9f, 0, alpha(AMBER, 0.28f * calm));
        }
        for (int i = 0, n = m.some(20, 8); i < n; i++) { float e = frac(t * 0.03f + rnd(i, 151)), a = i * 2.4f + 0.03f * t, r = 0.6f + 0.9f * rnd(i, 152) + 1.6f * off; m.sprite(SPARK, true, cos(a) * r, 0.1f + 2.6f * e + 1.3f * off, sin(a) * r, 0.13f, 0, alpha(i % 3 == 0 ? BLUE : GOLD, smooth((t - 9) / 5) * (1 - smooth((t - 41) / 7)) * sin(3.1416f * e))); }
    }
    private static int shade(int c, float k) { return c & 0xFF000000 | (int) ((c >> 16 & 255) * k) << 16 | (int) ((c >> 8 & 255) * k) << 8 | (int) ((c & 255) * k); }
}
