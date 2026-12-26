package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** The Tree Still Stands: the shield strikes the ground, a tree sign opens and roots of light run out; the World-Tree grows up behind as a hologram of flowing sap, a dome of leaf-light settles over the friends, falling leaves become small shields, and all of it goes up again as leaves and light. */
final class TreeStillStands {
    private static final int DEEP = 0xFF0E4A34, GREEN = 0xFF2E8A4C, LEAFY = 0xFF86C356, LIME = 0xFFCBE27A, GOLD = 0xFFF4C452, PALE = 0xFFFFF3BE, WATER = 0xFF62DDE0;
    /** Where the tree stands, how high its trunk forks; where the shield bites; the moment it bites; from here on it all lets go. */
    private static final float TX = 0, TZ = -4.2f, FORK = 5.6f, BX = 0.75f, BZ = 0.75f, HIT = 7.5f, END = 62;
    private static final int BOUGHS = 9, CLUMPS = 22, LEAVES = 780;
    /** The clumps of the crown: x, y, z from the foot of the tree, radius. */
    private static final float[] CLUMP = new float[CLUMPS * 4];
    /** Every leaf of the crown: x, y, z from the foot of the tree, size, turn, its light 0..1, its clump; dark ones first, so the lit ones lie on top. */
    private static final float[] LEAF_AT = new float[LEAVES * 7];

    static {
        for (int i = 0; i < CLUMPS; i++) {
            float a, r, y, s;
            if (i < BOUGHS) { a = way(i); r = reach(i); y = tip(i) + 0.5f; s = 1.65f + 0.35f * rnd(i, 31); }
            else if (i < 17) { a = i * 0.785f + 0.2f; r = 2.9f + 0.6f * rnd(i, 32); y = 10.6f + 0.5f * rnd(i, 33); s = 1.75f; }
            else { a = i * 1.2566f; r = 1.1f; y = 11.7f + 0.4f * rnd(i, 34); s = 1.6f; }
            CLUMP[i * 4] = sin(a) * r; CLUMP[i * 4 + 1] = y; CLUMP[i * 4 + 2] = cos(a) * r; CLUMP[i * 4 + 3] = s;
        }
        float[][] all = new float[LEAVES][];
        for (int n = 0; n < LEAVES; n++) {
            int c = n % CLUMPS;
            float a = rnd(n, 41) * 6.283f, v = rnd(n, 42) * 1.9f - 0.9f, h = (float) Math.sqrt(1 - Math.min(1, v * v)), r = CLUMP[c * 4 + 3] * (0.72f + 0.34f * rnd(n, 43));
            float x = CLUMP[c * 4] + sin(a) * h * r * 1.15f, y = CLUMP[c * 4 + 1] + v * r * 0.72f, z = CLUMP[c * 4 + 2] + cos(a) * h * r * 1.15f;
            all[n] = new float[]{x, y, z, 0.14f + 0.12f * rnd(n, 44), a, clamp(0.3f + 0.36f * v + 0.03f * (y - 9.6f) - 0.022f * x + 0.3f * (rnd(n, 45) - 0.5f)), c};
        }
        java.util.Arrays.sort(all, java.util.Comparator.comparingDouble(q -> q[5]));
        for (int n = 0; n < LEAVES; n++) System.arraycopy(all[n], 0, LEAF_AT, n * 7, 7);
    }

    private TreeStillStands() {}

    private static float way(int i) { return i * 0.698f + 0.25f * (rnd(i, 21) - 0.5f); }
    private static float reach(int i) { return i % 2 == 0 ? 5.5f + 0.5f * rnd(i, 22) : 4.5f + 0.5f * rnd(i, 22); }
    private static float tip(int i) { return i % 2 == 0 ? 8.1f + 0.5f * rnd(i, 23) : 9.2f + 0.5f * rnd(i, 23); }
    private static int shade(float k) { return k < 0.33f ? blend(DEEP, GREEN, k * 3) : k < 0.66f ? blend(GREEN, LEAFY, k * 3 - 1) : blend(LEAFY, PALE, k * 3 - 2); }

    static void draw(MagicMesh m, float t) {
        gather(m, t);
        ground(m, t);
        trunk(m, t);
        crown(m, t);
        dome(m, t);
        shields(m, t);
        fall(m, t);
    }

    /** Threads of light run out of the grass into the raised shield. */
    private static void gather(MagicMesh m, float t) {
        float on = span(t, 0, 2.5f, 7, 9);
        if (on > 0) {
            float cy = 1.25f + 0.7f * smooth(t / 5) - 0.7f * clamp((t - 5.5f) / 2);
            for (int i = 0; i < 10; i++) {
                float a = i * 0.628f + 0.4f * rnd(i, 1), r = 2.6f + 1.2f * rnd(i, 2), k = clamp(t / 7.6f - 0.2f * rnd(i, 3));
                for (int q = 0; q <= 7; q++) {
                    float f = clamp(k * 1.5f - 0.5f * (1 - q / 7f)), b = a + (1 - f) * 1.3f, d = r * (1 - f);
                    m.point(BX * 0.8f + sin(b) * d, mix(0.06f, cy, f * f), BZ * 0.7f + cos(b) * d, 0.04f + 0.13f * sin(3.14f * q / 7f), alpha(blend(LEAFY, GOLD, f), on * 0.85f * q / 7f));
                }
                m.ribbon(RIBBON, true, 1, -t * 0.1f);
            }
            for (int i = 0; i < 26; i++) {                              // and loose leaves with them
                float k = clamp(t / 7.6f * 1.5f - 0.5f * rnd(i, 13)), a = i * 0.3927f + (1 - k) * 2.2f, d = 2.8f * (1 - k) * (0.6f + 0.6f * rnd(i, 14));
                if (k > 0 && k < 1) m.sprite(LEAF, false, BX * 0.8f + sin(a) * d, mix(0.1f, cy, k) + 0.9f * sin(3.14f * k) * rnd(i, 15), BZ * 0.7f + cos(a) * d, 0.2f * sin(3.14f * k), a * 3, alpha(i % 3 == 0 ? GOLD : LEAFY, 0.95f));
            }
            m.light(BX * 0.8f, cy, BZ, 1.1f, GOLD, 0.6f * on * smooth(t / 6));
        }
        float e = (t - HIT) / 9;                                        // the blow itself
        if (e <= 0 || e >= 1) return;
        m.sprite(SPARK, true, BX, 0.35f, BZ, 1.9f * (1 - e), 0.2f, alpha(PALE, 1 - e));
        m.light(BX, 0.25f, BZ, 2f, GOLD, (1 - e) * (1 - e));
        for (int i = 0; i < 14; i++) {
            float a = i * 0.449f, d = (0.6f + 1.8f * rnd(i, 5)) * ease(e), y = 0.1f + (1.2f + 1.4f * rnd(i, 6)) * 4 * e * (1 - e) * 0.6f;
            m.streak(LICK, true, BX + sin(a) * d, y, BZ + cos(a) * d, sin(a) * 0.35f, 0.5f - e, cos(a) * 0.35f, 0.1f * (1 - e), alpha(GREEN, 1 - e), alpha(PALE, 1 - e));
        }
    }

    /** The sign, the year rings that run outward, and the roots. */
    private static void ground(MagicMesh m, float t) {
        float on = span(t, HIT, HIT + 3, 64, 76), open = ease((t - HIT) / 12), br = 1 + 0.012f * sin(t * 0.16f);
        if (on <= 0) return;
        m.sign(SOFT, true, 0, 0.03f, 0, 0, 1, 0, 9f * open, 0, alpha(GREEN, 0.34f * on));
        m.sign(SIGN_TREE, true, 0, 0.07f, 0, 0, 1, 0, 5.6f * open * br, t * 0.006f, alpha(GOLD, 0.6f * on * (1 - 0.22f * smooth((t - 36) / 8))));
        m.sign(SIGN_TREE, true, 0, 0.09f, 0, 0, 1, 0, 2.1f * open, -t * 0.014f, alpha(LIME, 0.55f * on));
        for (int k = 0; k < 3; k++) {
            float w = (t - HIT - k * 4.5f) / 15;
            if (w > 0 && w < 1) year(m, k == 0 ? BX : 0, k == 0 ? BZ : 0, (5f + 2f * k) * ease(w), 0.5f, alpha(k == 1 ? LEAFY : GOLD, 0.75f * (1 - w)));
        }
        float run = ease((t - HIT - 0.5f) / 13), gone = smooth((t - 63) / 11);
        for (int i = 0; i < 13; i++) {
            float a = i * 0.483f + 0.3f * rnd(i, 7), len = 6.2f + 2.6f * rnd(i, 8);
            root(m, t, BX * (1 - run * 0.6f), BZ * (1 - run * 0.6f), a, len, 0.26f, run, gone, i);
            for (int b = 0; b < 2; b++) {                               // and each one forks twice
                float f = 0.36f + 0.27f * b, s = (i + b) % 2 == 0 ? 1 : -1, go = clamp((run - f) / (1 - f)), w = wind(i, f);
                if (go > 0) root(m, t, BX * 0.4f + sin(a) * len * f + cos(a) * w, BZ * 0.4f + cos(a) * len * f - sin(a) * w, a + s * 0.62f, len * (0.42f - 0.1f * b), 0.15f, go, gone, i * 3 + b + 20);
            }
        }
    }

    /** One year ring of plain soft light on the ground. */
    private static void year(MagicMesh m, float x, float z, float r, float wide, int argb) {
        m.ring(0, Math.max(0, r - wide * 1.8f), alpha(argb, 0)); m.ring(0, r, argb); m.ring(0, r + wide * 0.35f, alpha(argb, 0));
        plain(m, x, 0.08f, z, 32, EVEN);
    }

    /** The rings given as smooth light without a picture: the middle of the soft spot is stretched all over it. */
    private static void plain(MagicMesh m, float x, float y, float z, int sides, int look) { m.turned(SOFT, true, x, y, z, 0, 1, 0, sides, 0, 0, 0.5f, 0.5f, 0, look); }

    private static float wind(int i, float f) { return (sin(f * 7 + i * 2.3f) * 0.34f + sin(f * 15 + i) * 0.1f) * Math.min(1, f * 3); }

    private static void root(MagicMesh m, float t, float x, float z, float a, float len, float wide, float run, float gone, int i) {
        float s = sin(a), c = cos(a);
        int n = len > 5 ? 11 : 5;
        for (int q = 0; q <= n; q++) {
            float f = run * q / n, w = wind(i, f), pulse = 0.72f + 0.28f * sin(f * 9 - t * 0.45f + i);
            m.point(x + s * len * f + c * w, 0.06f + 0.05f * sin(f * 3.14f), z + c * len * f - s * w, wide * (1 - 0.8f * f / Math.max(0.05f, run)) * (1 - 0.5f * gone), alpha(blend(GOLD, GREEN, f * 1.3f - 0.1f), 0.72f * clamp(0.35f + f * 5) * pulse * (1 - gone)));
        }
        m.blade(RIBBON, true, len * 0.35f, -t * 0.06f, c, 0, -s);
    }

    /** How far the tree has come up (0..1 of its height) and how far it has let go. */
    private static float grown(float t) { return smooth((t - 11) / 17); }

    /** What is left at a height when the light leaves the tree from below. */
    private static float stay(float f, float lost) { return clamp((f - lost * 1.3f) * 4 + 1); }

    private static float girth(float f) { return 0.62f + 1.5f * (1 - f) * (1 - f) * (1 - f) * (1 - f) + 0.55f * f * f * f; }

    private static void trunk(MagicMesh m, float t) {
        float g = clamp(grown(t) * 1.7f), on = (1 - smooth((t - END - 2) / 13)) * smooth(g * 5), br = 1 + 0.02f * sin(t * 0.16f);
        if (g <= 0 || on <= 0) return;
        float lost = smooth((t - END) / 14);
        m.halo(TX, 4.2f * g, TZ, 1.5f, 5.2f * g, alpha(GREEN, 0.34f * on));
        for (int k = 0; k < 2; k++) {                                   // deep bark, seen through, and sap streaming in it
            for (int i = 0; i <= 9; i++) {
                float f = i / 9f * g;
                m.ring(f * FORK, girth(f) * br * (k == 1 ? 0.92f : 1) * (i == 9 && g < 1 ? 0.2f : 1), alpha(k == 0 ? blend(0xFF103A2A, 0xFF1C5E38, f) : blend(0xFF8A6A2A, 0xFF3A7C38, f), on * stay(f, lost) * (k == 0 ? 0.92f : 0.45f)));
            }
            m.turned(STREAK, k > 0, TX, 0, TZ, 0, 1, 0, 13, 2 + k, 1.4f, k == 0 ? 0 : -t * 0.03f, k * 0.31f, 0.45f, k == 1 ? CORE : EVEN);
        }
        for (int i = 0; i <= 6; i++) { float f = i / 6f * g; m.ring(f * FORK, girth(f) * br * 1.12f, alpha(blend(GOLD, LEAFY, f), 0.6f * on * stay(f, lost) * (i == 6 ? 0 : i == 5 ? 0.6f : 1))); }
        plain(m, TX, 0, TZ, 14, RIM);                                   // its outline glows
        for (int k = 0; k < 11; k++) {                                  // strands of sap wind up from the roots and go over into the boughs
            boolean river = k == 10;
            int c = river ? WATER : k % 3 == 0 ? 0xFFE9B23E : k % 3 == 1 ? LEAFY : 0xFF3FA85A;
            for (int q = 0; q <= 13; q++) {
                float f = g * q / 13f, a = k * 0.6283f + 0.3f * rnd(k, 71) + f * (1.7f + 0.8f * rnd(k, 72)), foot = Math.max(0, 0.15f - f) * 6.7f, r = girth(f) * 1.05f + 1.5f * foot * foot, run = 0.62f + 0.24f * sin(f * 8 - t * 0.35f + k * 1.7f);
                m.point(TX + sin(a) * r * br, 0.07f + f * (FORK + 0.5f), TZ + cos(a) * r * br, (0.13f + 0.11f * rnd(k, 73)) * (1 - 0.8f * foot) * (1.15f - 0.4f * f), alpha(c, 0.92f * on * run * stay(f, lost) * Math.min(1, (13.2f - q) * 0.4f) * (q == 0 ? 0.3f : 1)));
            }
            m.ribbon(RIBBON, k % 5 == 0, 2.2f, -t * 0.05f);
        }
        float up = clamp(grown(t) * 2.1f - 1.1f);
        if (up <= 0) return;
        for (int i = 0; i < BOUGHS; i++) {
            float left = on * (1 - lost);
            for (int k = 0; k < 2; k++) {                               // the bough: a deep one and the light in it
                for (int q = 0; q <= 8; q++) {
                    float f = up * q / 8f;
                    m.point(boughX(i, f, t), boughY(i, f, t), boughZ(i, f, t), (k == 0 ? 0.42f : 0.26f) * (1 - 0.78f * f) * (0.12f + 0.88f * Math.min(1, (8 - q) * 0.4f + up * up * 0.3f)), alpha(k == 0 ? blend(0xFF1B5A38, GREEN, f) : blend(0xFFE9B23E, LEAFY, f), left * clamp(q * 0.45f + 0.05f) * (k == 0 ? 0.92f : 0.62f + 0.2f * sin(f * 7 - t * 0.35f + i))));
                }
                m.ribbon(k == 0 ? STREAK : RIBBON, k == 1, 1.5f, -t * 0.04f);
            }
            for (int b = 0; b < 3; b++) {                               // twigs reach up into the crown
                float at = 0.42f + 0.2f * b, go = clamp((up - at) / (1 - at));
                if (go <= 0) continue;
                float x = boughX(i, at, t), y = boughY(i, at, t), z = boughZ(i, at, t), a = way(i) + (b % 2 == 0 ? 0.75f : -0.75f), l = (1.9f - 0.35f * b) * go;
                for (int q = 0; q <= 4; q++) { float f = q / 4f; m.point(x + sin(a) * l * f * 0.75f, y + l * (0.35f * f + 0.75f * f * f), z + cos(a) * l * f * 0.75f, 0.15f * (1.05f - f), alpha(blend(0xFFE9B23E, LEAFY, f), left * (q == 0 ? 0.2f : 0.68f))); }
                m.ribbon(RIBBON, true, 1, -t * 0.05f);
            }
        }
    }

    private static float boughX(int i, float f, float t) { return TX + sin(way(i) + 0.22f * sin(f * 4 + i)) * mix(0.5f, reach(i), (float) Math.pow(f, 1.2)) + 0.05f * f * sin(t * 0.11f + i); }
    private static float boughZ(int i, float f, float t) { return TZ + cos(way(i) + 0.22f * sin(f * 4 + i)) * mix(0.5f, reach(i), (float) Math.pow(f, 1.2)); }
    private static float boughY(int i, float f, float t) { return mix(FORK - 2f, tip(i), (float) Math.pow(f, 0.6)) + 0.08f * f * sin(t * 0.13f + i * 2); }

    private static float bloom(float t, int c) { float k = clamp((t - 25 - (c < BOUGHS ? c * 0.5f : 3 + (c - BOUGHS) * 0.4f)) / 8) - 1; return 1 + 2.1f * k * k * k + 1.1f * k * k; }     // a little too big, then it settles

    private static void crown(MagicMesh m, float t) {
        if (t < 25) return;
        float gone = smooth((t - END) / 13), br = 1 + 0.014f * sin(t * 0.16f + 0.6f);
        for (int c = 0; c < CLUMPS; c++) {                              // clouds of leaf-light: deep ones carry the shape, soft ones glow in them
            int o = c * 4;
            float b = bloom(t, c), x = TX + CLUMP[o] * br, y = CLUMP[o + 1] * br + 2.2f * gone * gone, z = TZ + CLUMP[o + 2] * br, r = CLUMP[o + 3] * b;
            m.sprite(SMOKE, false, x, y + 0.05f, z, r * 1.28f, c + t * 0.004f, alpha(blend(DEEP, 0xFF1C6B3C, rnd(c, 35)), 0.8f * (1 - gone)));
            m.sprite(SMOKE, true, x + 0.3f * sin(t * 0.03f + c), y + 0.35f * r, z, r * 1.15f, -c - t * 0.006f, alpha(c % 3 == 0 ? 0xFF4E4422 : 0xFF1E4426, (c < BOUGHS ? 0.78f : 0.68f) * clamp(b) * (1 - gone)));
            m.sprite(SOFT, true, x, y + 0.2f, z, r * 1.7f, 0, alpha(c < BOUGHS ? GREEN : LEAFY, (0.075f + 0.02f * sin(t * 0.2f + c)) * (1 - gone) * clamp(b)));
        }
        for (int n = 0, all = m.some(LEAVES, 260), step = LEAVES / all; n < all; n++) {
            int o = n * step * 7, c = (int) LEAF_AT[o + 6];
            float b = bloom(t, c), a = LEAF_AT[o + 4], lt = LEAF_AT[o + 5], off = clamp((t - END - 7 * rnd(n, 46) - 0.35f * (12 - LEAF_AT[o + 1])) / 9);
            if (b <= 0.02f || off >= 1) continue;
            float cx = CLUMP[c * 4], cy = CLUMP[c * 4 + 1], cz = CLUMP[c * 4 + 2], sway = 0.05f * sin(t * 0.14f + a * 3), u = off * off;
            float x = cx + (LEAF_AT[o] - cx) * b, y = cy + (LEAF_AT[o + 1] - cy) * b, z = cz + (LEAF_AT[o + 2] - cz) * b, tw = u * 1.1f, X = (x * cos(tw) - z * sin(tw)) * (1 + 0.25f * u), Z = (z * cos(tw) + x * sin(tw)) * (1 + 0.25f * u);
            float shine = clamp(sin(t * 0.09f - X * 0.35f + LEAF_AT[o + 1] * 0.5f) * 6 - 5);              // now and then light goes through the crown like wind
            m.sprite(LEAF, false, TX + X * br + sway, y * br + 3.4f * u + sway, TZ + Z * br, LEAF_AT[o + 3] * step(all) * clamp(b * 1.2f) * (1 - u), a * 2 + 0.35f * sin(t * 0.12f + a * 5) + 2 * off, alpha(shade(lt + 0.35f * shine + 0.3f * off), 0.9f - 0.35f * off));
        }
    }

    private static float step(int all) { return all >= LEAVES ? 1 : 1.4f; }

    /** A calm bubble of leaf pattern over everyone, with signs that go round it. */
    private static void dome(MagicMesh m, float t) {
        float up = smooth((t - 32) / 11), gone = smooth((t - 60) / 11), on = clamp(up * 1.5f) * (1 - gone);
        if (on <= 0) return;
        float r = 5.3f * (1 + 0.008f * sin(t * 0.16f)), h = 0.86f, cz = 0.4f;
        for (int k = 0; k < 2; k++) {                                   // it comes down from its top to the ground: the pattern of a leaf, then plain light along its outline
            for (int i = 0; i <= 7; i++) {
                float a = 1.5708f * (1 - i / 7f) * up;
                m.ring(cos(a) * r * h, Math.max(0.01f, sin(a) * r), alpha(k == 0 ? blend(0xFF1D4F2C, 0xFF5E5526, i / 7f) : blend(LEAFY, GOLD, i / 7f), on * (k == 0 ? 0.66f : 0.62f)));
            }
            if (k == 0) m.turned(LEAF, true, 0, 0.05f, cz, 0, 1, 0, 24, 16, 6, 0, t * 0.0015f, 0, EVEN);
            else plain(m, 0, 0.05f, cz, 24, RIM);
        }
        year(m, 0, cz, r, 0.4f, alpha(GOLD, 0.6f * on * smooth(up * 4 - 3)));
        float ring = on * smooth((t - 40) / 5);
        for (int i = 0; i < 9; i++) {
            float a = i * 0.698f + t * 0.014f, e = 0.62f, x = sin(a) * cos(e), z = cos(a) * cos(e), y = sin(e);
            m.sign(SIGN_TREE, true, x * r * 1.01f, 0.05f + y * r * h, cz + z * r * 1.01f, x, y * 1.15f, z, 0.68f * smooth(ring), -t * 0.03f, alpha(i % 3 == 0 ? LIME : GOLD, 0.7f * ring));
        }
        float w = (t - 43) / 13;
        if (w > 0 && w < 1) year(m, 0, cz, r * (1 + 0.6f * ease(w)), 0.7f, alpha(LIME, 0.7f * (1 - w)));
    }

    /** Leaves come down out of the crown and turn into a ring of small shields round the friends. */
    private static void shields(MagicMesh m, float t) {
        for (int i = 0; i < 10; i++) {
            float k = smooth((t - 33 - i * 0.6f) / 11), off = smooth((t - 61 - i * 0.5f) / 9), born = clamp((t - 33 - i * 0.6f) / 3);
            if (born <= 0 || off >= 1) continue;
            float a = i * 0.6283f + t * 0.02f + (1 - k) * 1.6f, r = 3.7f - 1.2f * sin(3.14f * k) * (1 - k), y = mix(8.2f, 1.25f, k) + 0.1f * sin(t * 0.17f + i * 2) + 3f * off * off, x = sin(a) * r, z = cos(a) * r - 1.5f * (1 - k), on = born * (1 - off);
            float turn = (1 - k) * 7 + off * 2, sx = cos(a + turn), sz = -sin(a + turn), full = smooth((k - 0.72f) / 0.28f), s = 0.28f + 0.22f * full, nx = sin(a), nz = cos(a);
            for (int q = 0; q < 2; q++) {                               // the shield: a broad leaf standing on its point, a dark rim and a lit face
                float g = q == 0 ? 1.25f : 0.95f, u = q * 0.012f, wide = s * g * mix(0.9f, 1.25f, full);
                m.point(x + nx * u, y + s * g, z + nz * u, wide, alpha(q == 0 ? 0xFF08382A : 0xFF6FA848, 0.95f * on));
                m.point(x + nx * u, y + 0.04f - s * g * 1.1f, z + nz * u, wide, alpha(q == 0 ? 0xFF0E4A32 : 0xFFC08A2C, 0.88f * on));
                m.blade(LEAF, false, -1, 1, sx, 0, sz);
            }
            if (full > 0) {
                m.sign(SIGN_TREE, true, x + nx * 0.06f, y + 0.08f, z + nz * 0.06f, nx, 0, nz, 0.3f * full, t * 0.05f, alpha(PALE, 0.8f * on * full));
                m.sprite(SOFT, true, x, y, z, 1.0f, 0, alpha(GOLD, 0.22f * on * full));
                float f = (t - 41.5f - i * 0.6f) / 6; if (f > 0 && f < 1) m.sprite(SPARK, true, x, y, z, 0.9f * (1 - f), 0, alpha(PALE, 1 - f));
            }
        }
    }

    /** Leaves and motes drift down while it stands, and up when it goes. */
    private static void fall(MagicMesh m, float t) {
        float on = span(t, 27, 33, 72, 80);
        if (on <= 0) return;
        float lift = Math.max(0, t - END), rise = lift * lift * 0.012f;
        for (int i = 0, n = m.some(46, 16); i < n; i++) {
            float k = frac(rnd(i, 51) + t * (0.008f + 0.006f * rnd(i, 52))), a = rnd(i, 53) * 6.283f + t * 0.01f, r = 1.2f + 5.2f * rnd(i, 54), y = 8.2f * (1 - k) + 0.15f + rise * (1 + rnd(i, 55)), s = on * smooth(k * 7) * smooth((1 - k) * 7);
            float x = sin(a) * r + 0.35f * sin(t * 0.09f + i), z = cos(a) * r - 1.4f + 0.35f * cos(t * 0.08f + i);
            if (i % 2 == 0) m.sprite(LEAF, false, x, y, z, 0.17f * s, i + 0.8f * sin(t * 0.13f + i), alpha(i % 4 == 0 ? GOLD : LIME, 0.95f));
            else m.sprite(SPARK, true, x, y, z, 0.17f * s, i, alpha(i % 3 == 0 ? PALE : GOLD, 0.6f + 0.4f * sin(t * 0.4f + i * 2)));
        }
        float go = span(t, END, 67, 71, 80);
        if (go > 0) for (int i = 0; i < 16; i++) {                       // the last of it: threads of light going up
            float a = i * 0.3927f + t * 0.03f, r = 1.2f + 3.8f * rnd(i, 61), y = 0.4f + 6f * rnd(i, 62) + lift * (0.22f + 0.2f * rnd(i, 63));
            for (int q = 0; q <= 4; q++) { float f = q / 4f; m.point(sin(a + f * 0.12f) * r, y + 1.6f * f, cos(a + f * 0.12f) * r - 2, 0.09f * sin(3.14f * f) + 0.01f, alpha(i % 2 == 0 ? GOLD : LIME, go * f)); }
            m.ribbon(RIBBON, true, 1, -t * 0.06f);
        }
    }
}
