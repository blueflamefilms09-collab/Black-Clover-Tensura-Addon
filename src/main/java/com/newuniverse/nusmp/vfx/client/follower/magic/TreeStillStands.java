package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * The Tree Still Stands: the shield strikes the ground, a tree sign opens and roots of light run to the place where a real tree of real blocks comes up behind the caster (the server grows it: {@code gacha.FollowerTree}). Light winds up
 * round the trunk layer by layer with the blocks, the crown flickers while its leaves appear, then a dome of leaf-light settles over the friends and falling leaves become small shields. The tree outlives this effect;
 * {@link #drawFall} goes with its end.
 */
final class TreeStillStands {
    private static final int GREEN = 0xFF2E8A4C, LEAFY = 0xFF86C356, LIME = 0xFFCBE27A, GOLD = 0xFFF4C452, PALE = 0xFFFFF3BE, WATER = 0xFF62DDE0;
    /** Where the tree stands and about how high it is; where the shield bites; the moment it bites; from here on it all lets go. */
    private static final float TX = 0, TZ = -4.2f, TOP = 12, BX = 0.75f, BZ = 0.75f, HIT = 7.5f, END = 64;
    /** When the trunk breaks through, as {@code FollowerTree.BREAK}; its wood takes 16 ticks, its leaves come 14 to 28 ticks after it, both from below. */
    private static final float BREAK = 12;
    /** The crown of a large oak: its lowest leaves, its middle, half its width, half its height. */
    private static final float LOW = 3.5f, MID = 8.3f, WIDE = 5.2f, HIGH = 5.2f;

    private TreeStillStands() {}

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
        float on = span(t, HIT, HIT + 3, 66, 78), open = ease((t - HIT) / 12), br = 1 + 0.012f * sin(t * 0.16f);
        if (on <= 0) return;
        m.sign(SOFT, true, 0, 0.03f, 0, 0, 1, 0, 9f * open, 0, alpha(GREEN, 0.34f * on));
        m.sign(SIGN_TREE, true, 0, 0.07f, 0, 0, 1, 0, 5.6f * open * br, t * 0.006f, alpha(GOLD, 0.6f * on * (1 - 0.22f * smooth((t - 42) / 8))));
        m.sign(SIGN_TREE, true, 0, 0.09f, 0, 0, 1, 0, 2.1f * open, -t * 0.014f, alpha(LIME, 0.55f * on));
        for (int k = 0; k < 3; k++) {
            float w = (t - HIT - k * 4.5f) / 15;
            if (w > 0 && w < 1) year(m, k == 0 ? BX : 0, k == 0 ? BZ : 0, (5f + 2f * k) * ease(w), 0.5f, alpha(k == 1 ? LEAFY : GOLD, 0.75f * (1 - w)));
        }
        float run = ease((t - HIT - 0.5f) / 13), gone = smooth((t - 65) / 11);
        for (int i = 0; i < 10; i++) {
            float a = i * 0.628f + 0.3f * rnd(i, 7), len = 6.2f + 2.6f * rnd(i, 8);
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

    /** The moment the wood (or the leaves) of a height appear. */
    private static float woodAt(float h) { return BREAK + 16 * h / TOP; }
    private static float leafAt(float h) { return BREAK + 14 + 14 * (h - LOW) / (TOP - LOW); }

    /** Light winds up round the trunk just ahead of the wood; every new layer sends out a ring. */
    private static void trunk(MagicMesh m, float t) {
        float vein = span(t, HIT + 0.5f, HIT + 3, END, END + 9), run = smooth((t - HIT) / (BREAK - HIT));
        if (vein > 0) for (int k = 0; k < 4; k++) {                      // four thick roots of light, braided, from the shield to the place where it breaks through
            for (int q = 0; q <= 12; q++) {
                float f = run * q / 12f, w = sin(f * 3.14f) * (k - 1.5f) * 0.5f + 0.16f * sin(f * 11 + k * 1.6f) * Math.min(1, f * 5);
                m.point(mix(BX, TX, f) + w, 0.09f + 0.06f * sin(f * 11 + k * 1.6f + 1.57f), mix(BZ, TZ, f) + 0.2f * w, (0.2f - 0.06f * f) * (q == 12 ? 0.3f : 1), alpha(blend(k % 2 == 0 ? GOLD : LIME, GREEN, 0.25f), vein * (0.62f + 0.3f * sin(f * 9 - t * 0.5f + k))));
            }
            m.blade(RIBBON, true, 1.6f, -t * 0.09f, 1, 0, 0.15f);
        }
        float e = (t - BREAK + 1) / 10;                                  // the ground opens
        if (e > 0 && e < 1) {
            m.light(TX, 0.3f, TZ, 2.4f * (1 - 0.5f * e), GOLD, 1 - e);
            for (int i = 0; i < 14; i++) {
                float a = i * 0.449f + 0.3f * rnd(i, 71), d = 0.7f + (0.8f + 1.4f * rnd(i, 72)) * ease(e), y = 0.1f + (2.2f + 2.4f * rnd(i, 73)) * e * (1 - e);
                m.streak(LICK, true, TX + sin(a) * d, y, TZ + cos(a) * d, sin(a) * 0.45f, 0.6f - 1.1f * e, cos(a) * 0.45f, 0.14f * (1 - e), alpha(GREEN, 1 - e), alpha(PALE, 1 - e));
            }
        }
        float open = span(t, BREAK - 1, BREAK + 2, END - 4, END + 8);
        if (open > 0) m.sign(CRACK, true, TX, 0.1f, TZ, 0, 1, 0, 2.3f * ease((t - BREAK + 1) / 5), 0.5f, alpha(LIME, 0.6f * open));
        for (int h = 0; h < 9; h++) {
            float k = (t - woodAt(h)) / 7;
            if (k <= 0 || k >= 1) continue;
            m.sign(SIGN_TREE, true, TX, h + 0.5f, TZ, 0, 1, 0, 1.2f + 0.9f * ease(k), h * 0.4f + t * 0.03f, alpha(h % 2 == 0 ? GOLD : LIME, 0.85f * (1 - k)));
            m.ring(0, 0.9f + 0.8f * ease(k), alpha(PALE, 0.55f * (1 - k))); m.ring(0, 1.25f + 1.1f * ease(k), alpha(LEAFY, 0));
            plain(m, TX, h + 0.5f, TZ, 12, EVEN);
        }
        float head = (t - BREAK) / 16 * TOP + 1, on = smooth((t - BREAK) / 2) * (1 - smooth((t - 23) / 8));
        if (on > 0) {
            for (int k = 0; k < 4; k++) {                                // the strands; when the trunk is done they run out into the crown
                float reach = Math.min(head, 9.2f), tail = Math.max(0, Math.min(reach - 1, head - 7));
                for (int q = 0; q <= 15; q++) {
                    float f = q / 15f, h = mix(tail, reach, f), out = Math.max(0, h - 7.5f), foot = Math.max(0, 1 - h / 1.8f), r = 1.02f + 0.9f * foot * foot + 0.11f * out * out, a = k * 1.571f + h * 0.95f + t * 0.03f;
                    m.point(TX + sin(a) * r, 0.1f + h, TZ + cos(a) * r, 0.2f * (float) Math.sqrt(4 * f * (1.02f - f)) * (0.45f + 0.55f * f), alpha(blend(k == 3 ? WATER : k % 2 == 0 ? GOLD : LEAFY, PALE, f * f * 0.6f), on * Math.min(1, f * 3) * 0.95f));
                }
                m.ribbon(RIBBON, true, 2, -t * 0.08f);
                float a = k * 1.571f + reach * 0.95f + t * 0.03f, r = 1.02f + 0.11f * Math.max(0, reach - 7.5f) * Math.max(0, reach - 7.5f);
                m.sprite(SPARK, true, TX + sin(a) * r, 0.1f + reach, TZ + cos(a) * r, 0.42f, t * 0.2f, alpha(PALE, on));
            }
        }
        float calm = span(t, 34, 40, END - 4, END + 8);                  // while it stands a little sap goes on glowing in the bark
        if (calm > 0) for (int k = 0; k < 2; k++) {
            for (int q = 0; q <= 11; q++) { float h = q * 0.62f, a = k * 3.1416f + h * 0.75f + 0.6f, foot = Math.max(0, 1 - h / 1.8f); m.point(TX + sin(a) * (0.98f + 0.9f * foot * foot), 0.1f + h, TZ + cos(a) * (0.98f + 0.9f * foot * foot), 0.11f, alpha(k == 0 ? GOLD : LEAFY, calm * Math.min(1, (11 - q) * 0.4f) * (0.45f + 0.35f * sin(h * 1.6f - t * 0.3f)))); }
            m.ribbon(RIBBON, true, 1.6f, -t * 0.05f);
        }
    }

    /** Half the width of the crown at a height. */
    private static float crownAt(float h) { float v = (h - MID) / HIGH; return WIDE * (float) Math.sqrt(Math.max(0.04f, 1 - v * v)); }

    /** Leaf light jumps out of the crown where its leaves appear, a ring of light goes up with them; afterwards it glints now and then. */
    private static void crown(MagicMesh m, float t) {
        if (t < 24) return;
        float up = LOW + (t - BREAK - 14) / 14 * (TOP - LOW), on = span(t, 25, 28, 38, 44);
        if (on > 0) {
            float h = Math.min(up, TOP + 0.6f), r = crownAt(h) + 0.5f;
            m.ring(-0.12f, r * 0.8f, alpha(LEAFY, 0)); m.ring(0, r, alpha(LIME, 0.65f * on)); m.ring(0.12f, r + 0.7f, alpha(GOLD, 0));
            plain(m, TX, h, TZ, 24, EVEN);
            m.halo(TX, h - 0.5f, TZ, 1, 3.8f, alpha(LEAFY, 0.3f * on));
        }
        for (int n = 0, all = m.some(150, 50); n < all; n++) {
            float v = rnd(n, 41) * 1.9f - 0.95f, h = MID + v * HIGH, k = (t - leafAt(h) - 2.5f * rnd(n, 42)) / (7 + 5 * rnd(n, 43));
            if (k <= 0 || k >= 1) continue;
            float a = rnd(n, 44) * 6.283f + 0.5f * k, r = crownAt(h) * 0.98f + 0.4f + 1.1f * ease(k), x = TX + sin(a) * r, y = h + 0.5f * k - 0.9f * k * k, z = TZ + cos(a) * r;
            if (n % 3 == 0) m.sprite(SPARK, true, x, y, z, 0.5f * (1 - k), n, alpha(n % 2 == 0 ? PALE : GOLD, 1 - k * k));
            else m.sprite(LEAF, false, x, y, z, (0.2f + 0.12f * rnd(n, 45)) * Math.min(1, 6 * k * (1 - k) + 0.2f), n + 3 * k, alpha(n % 4 == 1 ? GOLD : n % 2 == 0 ? LIME : LEAFY, 1));
        }
        float calm = span(t, 40, 45, END, END + 8);
        if (calm > 0) for (int n = 0; n < 16; n++) {
            float k = frac(t / 17 + rnd(n, 46)), life = (float) Math.floor(t / 17 + rnd(n, 46)), a = 6.283f * rnd(n, 47) + life * 2.4f, h = MID + (rnd(n, 48) * 1.7f - 0.8f) * HIGH, r = crownAt(h) + 0.35f;
            m.sprite(SPARK, true, TX + sin(a) * r, h, TZ + cos(a) * r, 0.38f * calm * Math.max(0, sin(k * 3.1416f * 2.2f)) * (k < 0.4546f ? 1 : 0), n, alpha(n % 2 == 0 ? PALE : LIME, 0.9f));
        }
    }

    /** A calm bubble of leaf pattern over everyone, with signs that go round it. */
    private static void dome(MagicMesh m, float t) {
        float up = smooth((t - 38) / 11), gone = smooth((t - 65) / 11), on = clamp(up * 1.5f) * (1 - gone);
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
        float ring = on * smooth((t - 46) / 5);
        for (int i = 0; i < 9; i++) {
            float a = i * 0.698f + t * 0.014f, e = 0.62f, x = sin(a) * cos(e), z = cos(a) * cos(e), y = sin(e);
            m.sign(SIGN_TREE, true, x * r * 1.01f, 0.05f + y * r * h, cz + z * r * 1.01f, x, y * 1.15f, z, 0.68f * smooth(ring), -t * 0.03f, alpha(i % 3 == 0 ? LIME : GOLD, 0.7f * ring));
        }
        float w = (t - 48) / 13;
        if (w > 0 && w < 1) year(m, 0, cz, r * (1 + 0.6f * ease(w)), 0.7f, alpha(LIME, 0.7f * (1 - w)));
    }

    /** Leaves come down out of the crown and turn into a ring of small shields round the friends. */
    private static void shields(MagicMesh m, float t) {
        for (int i = 0; i < 10; i++) {
            float k = smooth((t - 38 - i * 0.6f) / 11), off = smooth((t - 65 - i * 0.4f) / 8), born = clamp((t - 38 - i * 0.6f) / 3);
            if (born <= 0 || off >= 1) continue;
            float a = i * 0.6283f + t * 0.02f + (1 - k) * 1.6f, r = 3.7f - 1.2f * sin(3.14f * k) * (1 - k), y = mix(6.2f, 1.25f, k) + 0.1f * sin(t * 0.17f + i * 2) + 3f * off * off, x = sin(a) * r, z = cos(a) * r - 1.5f * (1 - k), on = born * (1 - off);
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
                float f = (t - 46.5f - i * 0.6f) / 6; if (f > 0 && f < 1) m.sprite(SPARK, true, x, y, z, 0.9f * (1 - f), 0, alpha(PALE, 1 - f));
            }
        }
    }

    /** Leaves and motes drift down out of the crown. */
    private static void fall(MagicMesh m, float t) {
        float on = span(t, 32, 38, 70, 80);
        if (on <= 0) return;
        for (int i = 0, n = m.some(40, 14); i < n; i++) {
            float k = frac(rnd(i, 51) + t * (0.008f + 0.006f * rnd(i, 52))), a = rnd(i, 53) * 6.283f + t * 0.01f, r = 1.4f + 4.6f * rnd(i, 54), y = 7.4f * (1 - k) + 0.15f, s = on * smooth(k * 7) * smooth((1 - k) * 7);
            float x = sin(a) * r + 0.35f * sin(t * 0.09f + i), z = cos(a) * r - 2.2f + 0.35f * cos(t * 0.08f + i);
            if (i % 2 == 0) m.sprite(LEAF, false, x, y, z, 0.17f * s, i + 0.8f * sin(t * 0.13f + i), alpha(i % 4 == 0 ? GOLD : LIME, 0.95f));
            else m.sprite(SPARK, true, x, y, z, 0.17f * s, i, alpha(i % 3 == 0 ? PALE : GOLD, 0.6f + 0.4f * sin(t * 0.4f + i * 2)));
        }
    }

    /**
     * The end of the tree, 36 ticks, drawn round its foot at 0,0,0: every layer of blocks that is taken back (from the top, as {@code FollowerTree.fallTick}) goes up as a small burst of leaf light; the last of it sinks into the roots.
     */
    static void drawFall(MagicMesh m, float t) {
        float on = span(t, 0, 4, 28, 36), in = 1 - smooth((t - 22) / 13);
        m.sign(SIGN_TREE, true, 0, 0.08f, 0, 0, 1, 0, 0.6f + 2.4f * in, -t * 0.03f, alpha(GOLD, 0.75f * on));
        for (int i = 0; i < 7; i++) {                                    // the roots draw back in
            float a = i * 0.898f + 0.3f * rnd(i, 81), len = (2.6f + 1.4f * rnd(i, 82)) * in, s = sin(a), c = cos(a);
            for (int q = 0; q <= 6; q++) { float f = q / 6f, w = 0.25f * sin(f * 7 + i * 2.3f) * f; m.point(s * (0.6f + len * f) + c * w, 0.07f, c * (0.6f + len * f) - s * w, 0.2f * (1.05f - f), alpha(blend(GOLD, GREEN, f), 0.8f * on * (0.7f + 0.3f * sin(f * 9 + t * 0.5f)))); }
            m.blade(RIBBON, true, 1, t * 0.08f, c, 0, -s);
        }
        for (int h = 0; h <= (int) TOP; h++) {
            float k = (t - 1 - 27 * (TOP - h) / TOP) / 9;
            if (k <= 0 || k >= 1) continue;
            boolean leafy = h >= LOW;
            float r = leafy ? crownAt(h) : 0.8f, fade = 1 - k * k;
            if (h % 2 == 0 || !leafy) {
                m.ring(0, r * (0.75f + 0.3f * ease(k)), alpha(LIME, 0)); m.ring(0, r * (0.9f + 0.35f * ease(k)), alpha(leafy ? LIME : GOLD, 0.5f * fade)); m.ring(0, r * (1 + 0.45f * ease(k)), alpha(GOLD, 0));
                plain(m, 0, h + 0.5f, 0, 18, EVEN);
            }
            for (int i = 0, n = m.some(leafy ? 15 : 7, 5); i < n; i++) {
                int id = h * 16 + i;
                float a = i * 6.283f / n + rnd(id, 83) + 0.9f * k, d = r * (leafy ? 0.35f + 0.65f * (float) Math.sqrt(rnd(id, 84)) : 0.9f) * (1 + 0.25f * ease(k)), y = h + 0.5f + (0.7f + 1.3f * rnd(id, 85)) * ease(k);
                if (i % 4 == 3) m.sprite(SPARK, true, sin(a) * d, y, cos(a) * d, 0.5f * (1 - k), id, alpha(PALE, fade));
                else m.sprite(LEAF, false, sin(a) * d, y, cos(a) * d, (0.2f + 0.14f * rnd(id, 86)) * (1 - k * k * k), id + 4 * k, alpha(i % 3 == 0 ? GOLD : i % 3 == 1 ? LIME : LEAFY, 1));
            }
        }
        float e = (t - 27) / 8;                                          // the last light goes into the ground
        if (e > 0 && e < 1) { m.light(0, 0.8f * (1 - e) + 0.1f, 0, 1.6f * (1 - e * e), GOLD, 1 - e); year(m, 0, 0, 0.4f + 2.6f * ease(e), 0.4f, alpha(LEAFY, 0.7f * (1 - e))); }
    }
}
