package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Pyre of the Last Library: the sigil of the burning book writes itself over the field, letters climb out of the shelves, the cases fall in and burn as one fire, and out of the fire a last book of flame opens, is read and burns away. The five bookcases (they char and crumble) are those of {@link Props}; the baked file holds only the pose. */
final class PyreOfTheLastLibrary {
    private static final int WHITE = 0xFFFFF6DC, GOLD = 0xFFFFC050, ORANGE = 0xFFFF7A24, RED = 0xFFE0481A, WINE = 0xFF8A2A10, SOOT = 0xFF2A1620;
    private static final float CZ = 11, R = 7, TAU = 6.2832f;
    private static final float[] V = new float[10];

    private PyreOfTheLastLibrary() {}

    static void draw(MagicMesh m, float t) {
        if (t >= 64) return;
        float grow = smooth((t - 22.6f) / 3), sink = smooth((t - 48) / 13);
        ground(m, t, sink);
        smoke(m, t);
        for (int i = 0; i < 5; i++) { Props.shelf(m, t, i, CZ); shelf(m, t, i); }
        fire(m, t, grow, sink);
        blast(m, t);
        book(m, t);
        letters(m, t);
        pages(m, t);
        embers(m, t);
    }

    /** The colours of a cooling flame: 0 white-gold .. 1 soot. */
    private static int heat(float k) {
        k = clamp(k) * 5;
        return k < 1 ? blend(WHITE, GOLD, k) : k < 2 ? blend(GOLD, ORANGE, k - 1) : k < 3 ? blend(ORANGE, RED, k - 2) : k < 4 ? blend(RED, WINE, k - 3) : blend(WINE, SOOT, k - 4);
    }

    /** One living tongue: broad over its foot, it leans and curls and thins out to a point. */
    private static void tongue(MagicMesh m, float t, float x, float y, float z, float h, float wide, float lx, float lz, float cold, float on, int i) {
        if (h < 0.08f || on < 0.03f) return;
        for (int q = 0, n = h < 1.4f ? 3 : 5; q <= n; q++) {
            float f = q / (float) n, b = 0.2f * h * f * sin(t * 0.36f + i * 1.7f - f * 3f), c = 0.16f * h * f * cos(t * 0.31f + i * 2.3f - f * 2.6f);
            m.point(x + b + lx * f * h, y + h * f, z + c + lz * f * h, wide * (0.7f + 1.1f * f - 1.76f * f * f), alpha(heat(cold + 0.55f * f), on * (q == 0 ? 0.45f : 1 - 0.62f * f)));
        }
        m.ribbon(FLAME, i % 3 != 0, 0.75f, t * 0.06f + i * 0.37f);
    }

    /** The sigil over the whole field, its outer ring on the true edge, and the glow of the fire on the ground. */
    private static void ground(MagicMesh m, float t, float sink) {
        float on = 1 - smooth((t - 52) / 10), beat = span(t, 23, 26, 30, 40);
        m.sigil(SIGIL_BOOK, 0, 0.07f, CZ, 0, 1, 0, R / 0.98f, 0.5f + t * 0.008f, 0.03f, clamp(t / 15), smooth((t - 52) / 11), blend(ORANGE, GOLD, beat), alpha(GOLD, 0.8f * (1 - 0.6f * clamp((t - 26) / 6))));
        m.hold(0);                                                               // it stays at his hand however far off the target is
        m.sigil(SIGIL_BOOK, -0.15f, 1.75f, 1.35f, 0, 0.12f, 1, 0.95f, -t * 0.05f, 0.12f, clamp(t / 8), smooth((t - 20) / 6), ORANGE, GOLD);                    // the page he opens before him
        m.hold(-1);
        float glow = (0.35f * smooth((t - 6) / 10) + 0.65f * smooth((t - 21) / 6)) * on * (0.9f + 0.1f * sin(t * 0.9f));
        m.sign(SOFT, false, 0, 0.03f, CZ, 0, 1, 0, 5.5f * smooth((t - 22) / 8), 0, alpha(SOOT, 0.7f * on));                                                    // scorched
        m.sign(SOFT, true, 0, 0.05f, CZ, 0, 1, 0, 7.5f, 0, alpha(RED, 0.6f * glow));
        m.sign(CRACK, true, 0, 0.09f, CZ, 0, 1, 0, 4.6f * smooth((t - 24) / 5), 0.4f, alpha(blend(GOLD, RED, sink), 0.9f * (1 - smooth((t - 54) / 9))));
        float a = (t - 24) / 11, b = (t - 38) / 12;
        if (a > 0 && a < 1) m.wave(0, 0.14f, CZ, 0, 1, 0, 7.4f, a, ORANGE);
        if (b > 0 && b < 1) m.wave(0, 0.16f, CZ, 0, 1, 0, 7.8f, b, GOLD);
        for (int i = 0, n = m.some(20, 10); i < n; i++) {                       // small fires that stand on the edge as the ring is written
            float g = TAU * (i + 0.5f * rnd(i, 1)) / n, h = (0.45f + 0.6f * rnd(i, 2)) * smooth((t - 1 - 12f * i / n) / 5) * (1 - smooth((t - 50 - 7 * rnd(i, 3)) / 6));
            tongue(m, t, cos(g) * R, 0.02f, CZ + sin(g) * R, h, 0.16f + 0.1f * h, 0, 0, 0.16f, 0.95f, i);
        }
    }

    /** Fire on a bookcase: it starts between the books, climbs to the top board and lies over the whole case when that has fallen. The place of the case is that of {@link Props#shelf}. */
    private static void shelf(MagicMesh m, float t, int i) {
        float a = i * TAU / 5 - 1.5708f + TAU / 10, up = ease((t - 1.2f * i) / 9), lean = 1.12f * (float) Math.pow(clamp((t - 19 - 0.8f * i) / 7), 2.2), dx = cos(a), dz = sin(a), sl = sin(lean), cl = cos(lean), ash = smooth((t - 35) / 7), on = smooth((t - 7 - i) / 6) * (1 - smooth((t - 38) / 5)), strong = smooth((t - 19 - 0.8f * i) / 6);
        if (on <= 0) return;
        for (int k = 0, n = m.some(12, 6); k < n; k++) {
            float s = (rnd(k, 40 + i) - 0.5f) * 3f, v = k % 3 == 0 ? 4.25f : k % 3 == 1 ? 2.25f : 0.4f, e = smooth((t - 8 - i - (k % 3 == 0 ? 3 : k % 3 == 1 ? 1.5f : 0) - 3 * rnd(k, 50 + i)) / 6);
            v *= (1 - 0.55f * strong * rnd(k, 45)) * (1 - 0.3f * ash);
            float d = 0.34f, h = (0.75f + 0.75f * rnd(k, 60 + i)) * e * (1 + 0.75f * strong) * (1 - 0.65f * ash) * (0.9f + 0.14f * sin(t * 0.7f + k * 2));
            tongue(m, t, dx * (5.4f - sl * v + cl * d) - dz * s, -4.3f * (1 - up) + cl * v + sl * d, CZ + dz * (5.4f - sl * v + cl * d) + dx * s, h, 0.15f + 0.16f * h, -dx * 0.25f * strong, -dz * 0.25f * strong, 0.08f + 0.1f * rnd(k, 70), on, k + 5 * i);
        }
        m.sprite(SOFT, true, dx * (5.4f - sl * 2.4f), cl * 2.4f + 0.4f, CZ + dz * (5.4f - sl * 2.4f), 2.6f, 0, alpha(ORANGE, 0.34f * on));
        float g = (t - 35.5f - 0.5f * i) / 7;                                      // it breaks up in one last flare
        if (g > 0 && g < 1) for (int k = 0, n = m.some(9, 5); k < n; k++) {
            float s = (rnd(k, 41 + i) - 0.5f) * 3, v = 0.6f + 3.2f * rnd(k, 42 + i), up2 = 0.3f + (2.5f + 2 * rnd(k, 43)) * g - 2 * g * g;
            m.streak(SPARK, true, dx * (5.4f - sl * v) - dz * s, cl * v + up2, CZ + dz * (5.4f - sl * v) + dx * s, dx * 0.15f, 0.5f * (1 - 1.3f * g), dz * 0.15f, 0.12f * (1 - 0.5f * g), alpha(RED, 1 - g), alpha(k % 3 == 0 ? WHITE : GOLD, 1 - g * g));
        }
    }

    private static float tall(float t) { return 7 * smooth((t - 22.4f) / 3) * (1 + 0.12f * sin(t * 0.55f)) * (1 - 0.38f * smooth((t - 34) / 7)) * (1 - 0.7f * smooth((t - 48) / 13)); }

    /** The one great fire: glowing sheets inside, billows that rise and cool, and tongues that tear off round it. */
    private static void fire(MagicMesh m, float t, float grow, float sink) {
        float h = tall(t), on = grow * (1 - smooth((t - 58) / 5)), wide = 2.3f * grow * (1 - 0.6f * sink);
        if (on <= 0 || h < 0.1f) return;
        m.halo(0, h * 0.4f, CZ, 2, 5.4f * (1 - 0.6f * sink), alpha(ORANGE, 0.4f * on));
        float smoulder = on * (1 - smooth((t - 45) / 8));
        for (int i = 0, n = m.some(46, 20); smoulder > 0 && i < n; i++) {        // billows: they glow at the foot and go dark where they leave, always inside the tongues
            float k = frac(t * (0.034f + 0.016f * rnd(i, 12)) + rnd(i, 11)), a = i * 2.4f + k * 1.6f, d = 0.72f * (float) Math.sqrt(rnd(i, 13)), r = wide * d * (1 - 0.62f * k) * (0.75f + 0.5f * sin(k * 3f)), y = 0.25f + h * 0.82f * k, half = (0.5f + 0.34f * sin(3.1416f * k)) * (0.7f + 0.5f * rnd(i, 15)) * (0.45f + 0.55f * wide / 2.3f), s = smoulder * smooth(k * 7) * (1 - 0.8f * smooth((k - 0.5f) / 0.5f)), cold = 0.3f + 0.5f * k + 0.3f * d * d, turn = i + t * (i % 2 == 0 ? 0.08f : -0.07f);
            m.sprite(SMOKE, false, cos(a) * r, y, CZ + sin(a) * r, half * 1.05f, turn, alpha(heat(cold + 0.3f), 0.7f * s));
            m.sprite(SMOKE, false, cos(a) * r * 0.92f, y + half * 0.12f, CZ + sin(a) * r * 0.92f, half * 0.76f, turn + 1.4f, alpha(heat(cold), 0.85f * s));
        }
        for (int k = 0; k < 2; k++) {
            for (int q = 0; q <= 7; q++) { float f = q / 7f; m.ring(h * (k == 0 ? 0.92f : 0.7f) * f, wide * (k == 0 ? 0.82f : 0.45f) * (0.8f + 0.9f * f - 1.6f * f * f) * (1 + 0.1f * sin(f * 7 - t * 0.6f)) + 0.03f, alpha(heat((k == 0 ? 0.34f : 0.16f) + 0.45f * f), on * (q == 0 ? 0.35f : (k == 0 ? 0.42f : 0.46f) * (1 - 0.7f * f)))); }
            m.turned(FLAME, true, 0, 0.05f, CZ, 0.05f * sin(t * 0.2f), 1, 0.05f * cos(t * 0.17f), 12, 2, 1.3f, -t * (0.05f + 0.02f * k), t * (k == 0 ? 0.01f : -0.014f), 0.35f, CORE);
        }
        for (int i = 0, n = m.some(38, 16); i < n; i++) {                        // tongues climbing round it
            float k = frac(t * (0.04f + 0.02f * rnd(i, 22)) + rnd(i, 21)), a = i * 2.4f + 0.05f * t + k, r = wide * (0.95f - 0.6f * k) * (0.7f + 0.4f * rnd(i, 23)), l = h * (0.26f + 0.24f * rnd(i, 24)) * sin(3.1416f * (0.15f + 0.8f * k));
            tongue(m, t, cos(a) * r, h * 0.78f * k, CZ + sin(a) * r, l, 0.16f + 0.17f * l, -cos(a) * 0.2f, -sin(a) * 0.2f, 0.13f + 0.38f * k, on * smooth(k * 6) * (1 - smooth((k - 0.7f) / 0.3f)), i);
        }
    }

    /** The cases meet and the library goes up: a column out of the middle, a ring of fire that runs to the edge, sparks thrown high. */
    private static void blast(MagicMesh m, float t) {
        float e = (t - 23) / 7.5f, left = 1 - e;
        if (e <= 0 || e >= 1) return;
        float up = ease(e * 3.4f);
        for (int k = 0; k < 2; k++) {
            for (int q = 0; q <= 6; q++) { float f = q / 6f; m.ring((k == 0 ? 11 : 8.4f) * up * f, (k == 0 ? 2.1f : 1.15f) * (0.55f + 0.5f * sin(3.1416f * Math.min(1, f * 1.15f)) + 0.9f * e) * (1 - 0.55f * f), alpha(heat((k == 0 ? 0.24f : 0.04f) + 0.3f * f + 0.3f * e), left * (q == 0 ? 0.25f : 0.78f - 0.45f * f))); }
            m.turned(FLAME, true, 0, 0.1f, CZ, 0, 1, 0, 10, 2, 1.2f, -t * 0.14f, t * (k == 0 ? 0.02f : -0.03f), 0.3f, CORE);
        }
        float r = 0.8f + 6.2f * ease(e * 1.3f);
        for (int i = 0, n = m.some(22, 11); i < n; i++) {
            float a = TAU * (i + 0.6f * rnd(i, 71)) / n, h = (1.7f + 1.2f * rnd(i, 72)) * smooth(e * 6) * left;
            tongue(m, t, cos(a) * r, 0.05f, CZ + sin(a) * r, h, 0.24f + 0.2f * h, cos(a) * 0.35f, sin(a) * 0.35f, 0.1f + 0.3f * e, clamp(left * 1.6f), i);
        }
        for (int i = 0, n = m.some(26, 12); i < n; i++) {
            float a = i * 2.4f, k = 1 - left * left, x = (0.6f + 3.6f * rnd(i, 73)) * k, y = 3 + (3 + 5 * rnd(i, 74)) * k - 1.6f * e * e;
            m.streak(SPARK, true, cos(a) * x, y, CZ + sin(a) * x, cos(a) * 0.3f, 0.9f * left, sin(a) * 0.3f, 0.13f, alpha(ORANGE, left), alpha(i % 3 == 0 ? WHITE : GOLD, left));
        }
    }

    /** A page of the great book of flame: {@code s} its side, {@code u} 0 at the fold .. 1 at the edge, {@code v} 0 low .. 1 high. */
    private static float bx(float s, float u, float open) { return s * 3.7f * u * open * turnC + deep(u, open) * turnS; }
    private static float by(float u, float v, float lift) { return lift + 3.9f * v + 0.55f * sin(3.1416f * Math.min(1, u * 0.95f + 0.02f)) - 0.25f * u; }
    private static float bz(float s, float u, float open) { return CZ - s * 3.7f * u * open * turnS + deep(u, open) * turnC; }
    private static float deep(float u, float open) { return -1.5f * u * (1.75f - open) - 0.9f * u * u; }
    private static float turnC = 1, turnS;

    /** The last book: it opens out of the fire at its height, its lines are written in fire, then it burns away from its edges. */
    private static void book(MagicMesh m, float t) {
        float open = ease((t - 36) / 6), lift = 2.2f + 2.7f * ease((t - 35) / 9) + 0.04f * Math.max(0, t - 45), gone = smooth((t - 51) / 9), in = 1 - 0.55f * gone;
        if (open <= 0 || gone >= 1) return;
        float ex = m.eye(0), ez = m.eye(2) - CZ, away = (float) Math.atan2(-ex, -ez) + 0.22f * sin(t * 0.12f);
        turnC = cos(away); turnS = sin(away);                                      // it is open towards whoever looks at it
        for (int k = 0; k < 2; k++) {                                             // the fire feeds it: two tongues wind up from the pyre to its fold
            for (int q = 0; q <= 7; q++) { float f = q / 7f, a = f * 5 + t * 0.35f + k * 3.1416f, w = 0.6f * (1 - f) + 0.05f; m.point(cos(a) * w, mix(1.6f, lift + 0.4f, f), CZ + sin(a) * w, 0.9f * (1 - 0.88f * f), alpha(heat(0.2f + 0.25f * f), open * (1 - smooth((t - 46) / 6)) * (q == 0 ? 0.3f : 0.85f))); }
            m.ribbon(FLAME, true, 1.2f, -t * 0.09f + k * 0.5f);
        }
        m.halo(0, lift + 2, CZ, 0.5f, 5.2f * open, alpha(ORANGE, 0.42f * open * (1 - gone)));
        for (int s = -1; s <= 1; s += 2) {
            for (int o = 0; o < 2; o++) {                                        // the leaf itself, thin as light, and the fire that runs in it
                for (int j = 0; j <= 5; j++) for (int i = 0; i <= 6; i++) {
                    float u = i / 6f, v = j / 5f, rim = Math.max(Math.abs(2 * v - 1), u), left = clamp(1 - gone * 1.5f - gone * rim * 0.8f);
                    m.node(bx(s, u * in, open), by(u * in, 0.5f + (v - 0.5f) * in, lift), bz(s, u, open), o == 0 ? 0.5f : u * 1.2f + (s + 1) * 0.31f, o == 0 ? 0.5f : v * 1.2f + t * 0.03f, alpha(o == 0 ? blend(0xFFA8481A, WINE, rim) : heat(0.14f + 0.3f * rim), clamp(open * 1.5f) * left * smooth(v * 2.6f) * (o == 0 ? 0.62f : rim > 0.99f ? 0.85f : 0.36f)));
                }
                m.net(o == 0 ? SOFT : FLAME, o > 0, 7);
            }
            for (int r = 0; r < 5; r++) for (int c = 0; c < 4; c++) {               // what stood in it
                float u = 0.2f + 0.2f * c, v = 0.86f - 0.17f * r, w = clamp((t - 38 - 0.25f * (r * 4 + c) - (s > 0 ? 1.5f : 0)) / 1.5f) * clamp(1.2f - gone * 2.2f);
                if (w <= 0) continue;
                V[0] = bx(s, u - 0.054f, open); V[1] = bx(s, u + 0.054f, open); V[2] = bz(s, u - 0.054f, open) - 0.06f; V[3] = bz(s, u + 0.054f, open) - 0.06f; float y = by(u, v, lift), h = 0.21f;
                glyph(m, (int) (20 * rnd(r * 4 + c, 90 + s)), s < 0 ? V[1] : V[0], y - h, s < 0 ? V[3] : V[2], s < 0 ? V[0] : V[1], y - h, s < 0 ? V[2] : V[3], 2 * h, alpha(blend(GOLD, ORANGE, 0.45f * v), w));
            }
        }
        for (int k = 0; k < 2; k++) { for (int q = 0; q <= 6; q++) { float f = q / 6f; m.point(0, by(0, f * 1.06f - 0.03f, lift), CZ - 0.25f, k == 0 ? 0.5f * open : 0.08f, alpha(k == 0 ? GOLD : WHITE, clamp(1 - 1.8f * gone) * 0.6f * open * sin(3.1416f * (0.06f + 0.88f * f)))); } m.ribbon(k == 0 ? SOFT : RIBBON, true, k == 0 ? 0 : 2, k == 0 ? 0.5f : -t * 0.05f); }
        for (int s = -1; s <= 1; s += 2) for (int i = 0, n = m.some(16, 8); i < n; i++) {                                                                     // flames all round its edge
            float f = (i + 0.5f) / n, u = f < 0.7f ? f / 0.7f : 1, v = f < 0.7f ? 1 : 1 - (f - 0.7f) / 0.3f, h = (0.7f + 0.8f * rnd(i, 81 + s)) * open * (1 - gone) * (0.85f + 0.2f * sin(t * 0.8f + i * 2.1f));
            tongue(m, t, bx(s, u * in, open), by(u * in, 0.5f + (v - 0.5f) * in, lift) - 0.1f, bz(s, u, open), h, 0.2f + 0.16f * h, s * 0.25f * u, 0, 0.08f + 0.3f * gone, 0.95f * clamp(1.5f - 1.6f * gone), i + 20);
        }
    }

    /** Places in the script ring whose sign stands free of the seals: five signs, each also turned over and mirrored. */
    private static final int[] SIGN = {0, 1, 3, 4, 7};

    /** One sign out of the script ring of the book sigil, standing on a line from its lower left to its lower right, {@code h} high. */
    private static void glyph(MagicMesh m, int i, float x0, float y0, float z0, float x1, float y1, float z1, float h, int argb) {
        float a = TAU * SIGN[i % 5] / 14, ox = sin(a), oy = -cos(a), cx = 0.5f + 0.35f * ox, cy = 0.5f + 0.35f * oy, q = 0.047f, way = i / 5 % 2 == 0 ? 1 : -1, tx = -oy * way, ty = ox * way;
        if (i / 10 % 2 == 1) { ox = -ox; oy = -oy; }
        m.node(x0, y0, z0, cx - (tx + ox) * q, cy - (ty + oy) * q, argb); m.node(x1, y1, z1, cx + (tx - ox) * q, cy + (ty - oy) * q, argb);
        m.node(x0, y0 + h, z0, cx - (tx - ox) * q, cy - (ty - oy) * q, argb); m.node(x1, y1 + h, z1, cx + (tx + ox) * q, cy + (ty + oy) * q, argb);
        m.net(SIGIL_BOOK, true, 2);
    }

    /** Burning letters: they come off the shelves one after the other and wind up round the middle; later the great fire carries them. */
    private static void letters(MagicMesh m, float t) {
        for (int i = 0, n = m.some(46, 18); i < n; i++) {
            float born = i < n * 0.55f ? 8 + 22f * i / (n * 0.55f) : 27 + 24f * (i - n * 0.55f) / (n * 0.45f), life = 15 + 5 * rnd(i, 31), k = (t - born) / life;
            if (k <= 0 || k >= 1) continue;
            float a = (i % 5) * TAU / 5 - 0.9425f + (rnd(i, 32) - 0.5f) * 0.5f + 1.9f * k * k, r = born < 24 ? mix(4.9f, 1.8f, smooth(k)) : 1.2f + 2.6f * k, y = (born < 24 ? 0.8f + 3.2f * rnd(i, 33) : 2.4f) + (4.6f + 1.5f * rnd(i, 34)) * k, x = cos(a) * r, z = CZ + sin(a) * r, h = (i % 3 == 0 ? 0.36f : 0.2f + 0.08f * rnd(i, 35)) * smooth(k * 6), on = smooth(k * 6) * (1 - smooth((k - 0.7f) / 0.3f)) * (1 - smooth((t - 56) / 7)) * (0.85f + 0.15f * sin(t + i));
            m.facing(x, y, z, V);
            m.sprite(SOFT, true, x, y, z, h * 2.4f, 0, alpha(ORANGE, 0.4f * on));
            if (i % 3 == 0) tongue(m, t, x, y - 0.5f * h, z, 3.4f * h, 0.85f * h, 0, 0, 0.22f, 0.8f * on, i);
            glyph(m, i, x - V[3] * h - V[6] * h, y - V[7] * h, z - V[5] * h - V[8] * h, x + V[3] * h - V[6] * h, y - V[7] * h, z + V[5] * h - V[8] * h, 2 * h, alpha(heat(0.1f + 0.36f * k), on));
        }
    }

    /** The flying pages burn: a flame at the edge of each and sparks behind it. Their path is that of the solid ones. */
    private static void pages(MagicMesh m, float t) {
        float q = t - 20;
        if (q <= 0) return;
        for (int j = 0; j < (t < 38 ? 5 : 14); j++) {
            float r = (3.4f + 1.2f * sin(j * 2.3f)) * (0.7f + 0.5f * ease(q / 25)), way = 0.05f + 0.012f * (j % 3), a = j * 2.4f + t * way, y = 1.6f + (j % 5) * 0.8f + q * 0.085f, z = (1 - clamp((t - 50 - j % 5) / 10)) * (j < 5 ? clamp(q / 3) : clamp((t - 38) / 3));
            tongue(m, t, cos(a) * r, y - 0.05f, CZ + sin(a) * r, 0.75f * z * (0.9f + 0.2f * sin(t + j)), 0.26f * z, sin(a) * 0.5f, -cos(a) * 0.5f, 0.05f, z, j);
            for (int k = 1; k <= 3; k++) {
                float b = a - way * 2.6f * (k + frac(t * 0.3f + j * 0.3f)), f = k / 4f;
                m.sprite(SPARK, true, cos(b) * r, y - 0.1f * k + 0.25f * sin(j * 5 + k * 3), CZ + sin(b) * r, 0.17f * (1 - 0.5f * f) * z, k, alpha(k == 1 ? GOLD : ORANGE, z * (1 - f)));
            }
        }
    }

    private static void embers(MagicMesh m, float t) {
        for (int i = 0, n = m.some(70, 26); i < n; i++) {
            float born = 10 + 46 * (i + rnd(i, 61)) / n, k = (t - born) / (11 + 7 * rnd(i, 62));
            if (k <= 0 || k >= 1) continue;
            boolean early = born < 22;
            float a = rnd(i, 63) * TAU + 0.8f * k, r = early ? 5.1f - 1.5f * k : (0.8f + 1.6f * rnd(i, 64)) + 2.6f * k * rnd(i, 65), y = (early ? 2 + 2.6f * rnd(i, 66) : 0.8f) + (early ? 3 : 5 + 4.5f * rnd(i, 67)) * (1 - (1 - k) * (1 - k)), x = cos(a) * r + 0.25f * sin(t * 0.25f + i), z = CZ + sin(a) * r;
            m.streak(SPARK, true, x, y, z, -sin(a) * 0.12f, 0.1f + 0.5f * (1 - k), cos(a) * 0.12f, 0.07f + 0.06f * rnd(i, 68), alpha(RED, 1 - k), alpha(i % 3 == 0 ? WHITE : GOLD, 1 - k * k));
        }
        float f = (t - 23) / 8, g = (t - 37) / 9;
        if (f > 0 && f < 1) m.light(0, 4.6f, CZ, 9 * smooth(f * 9) * (1 - f) * (1 - f), GOLD, 1 - f);
        if (g > 0 && g < 1) m.halo(0, 5, CZ, 2, 6 * smooth(g * 4), alpha(ORANGE, 0.55f * (1 - g)));
    }

    /** Smoke behind and over it all: it is drawn before the light, so it only darkens. */
    private static void smoke(MagicMesh m, float t) {
        for (int i = 0, n = m.some(30, 12); i < n; i++) {
            float born = 24 + 27f * i / n, k = (t - born) / 15;
            if (k <= 0 || k >= 1) continue;
            float a = i * 2.4f + k, r = 0.5f + 1.5f * k, y = tall(born + 2) * 0.72f + 0.5f + 3.6f * k;
            m.sprite(SMOKE, false, cos(a) * r + 0.7f * k, y, CZ + sin(a) * r, 0.9f + 1.3f * k, i + k, alpha(blend(WINE, SOOT, k * 2.5f), 0.62f * smooth(k * 5) * (1 - k)));
        }
    }
}
