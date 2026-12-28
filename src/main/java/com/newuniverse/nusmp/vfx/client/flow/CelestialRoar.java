package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.ThunderAwakening.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * Celestial Roar: she calls and the tiger of the sky answers. Stars light up over her, lightning joins them into its head, and in the head is the night. {@link #ROAR}: the jaws open and the voice rolls out over the ground, as far as
 * the skill reaches; to every foe a star flies out of the head and closes a chain of five round it ({@link #chain}). One goes out each second, the last one when the weight is off. No allocation per frame, no Minecraft class.
 */
final class CelestialRoar {
    static final float ROAR = 11, TICKS = 38, FLY = 5, FADE = 8;
    /** Set before {@link #draw}: where the head hangs, how large it is, which way it looks (0 = where she looks) and how far it bows; how far the voice goes. */
    static float hx, hy = 4.7f, hz = 0.3f, size = 1.75f, turn, bow = 0.28f, reach = 8;
    /** How much higher than her feet the ground is in 16 directions (from ahead over +x), at a third, two thirds and the whole of the reach. */
    static final int WAYS = 16;
    static final float[] LEVEL = new float[WAYS * 3];
    /** Right half of the head from the crown over ear, ruff and cheek to the lip: x, y, z. */
    private static final float[][] SIDE = {{0, 0.84f, 0.05f}, {0.24f, 0.88f, 0}, {0.44f, 0.88f, -0.05f}, {0.48f, 1.08f, -0.10f}, {0.64f, 1.20f, -0.14f}, {0.82f, 1.14f, -0.16f}, {0.92f, 0.94f, -0.16f}, {0.92f, 0.68f, -0.14f}, {1.02f, 0.44f, -0.18f}, {1.16f, 0.22f, -0.26f},
            {1.03f, 0.10f, -0.18f}, {1.19f, -0.14f, -0.28f}, {1.00f, -0.20f, -0.16f}, {1.06f, -0.50f, -0.22f}, {0.76f, -0.40f, -0.02f}, {0.56f, -0.22f, 0.18f}, {0.36f, -0.14f, 0.42f}, {0.16f, -0.27f, 0.54f}, {0, -0.19f, 0.58f}};
    /** Lower jaw, right half: outer edge and the edge of the teeth, each with how much it goes down with the jaw. */
    private static final float[][] JAW = {{0.54f, -0.24f, 0.10f, 0.05f}, {0.48f, -0.42f, 0.18f, 0.45f}, {0.30f, -0.58f, 0.36f, 0.90f}, {0, -0.64f, 0.42f, 1}}, TEETH = {{0.50f, -0.20f, 0.16f, 0.02f}, {0.42f, -0.26f, 0.24f, 0.42f}, {0.25f, -0.30f, 0.42f, 0.88f}, {0, -0.32f, 0.48f, 1}};
    /** Inside: brow, bridge of the nose, muzzle, the ear; then the stripes, broad at their first point; then the whiskers. x, y, z each. */
    private static final float[][] LINES = {{0.09f, 0.27f, 0.36f, 0.20f, 0.39f, 0.32f, 0.40f, 0.48f, 0.22f, 0.62f, 0.45f, 0.08f}, {0.15f, 0.24f, 0.40f, 0.12f, 0.10f, 0.50f, 0.14f, -0.03f, 0.58f}, {0.02f, -0.18f, 0.60f, 0.16f, -0.26f, 0.57f, 0.32f, -0.17f, 0.46f, 0.38f, -0.04f, 0.38f, 0.32f, 0.06f, 0.38f}, {0.56f, 0.88f, -0.05f, 0.62f, 1.05f, -0.10f, 0.76f, 1.04f, -0.12f, 0.80f, 0.86f, -0.10f},
            {0, 0.76f, 0.12f, 0.14f, 0.70f, 0.14f, 0.32f, 0.78f, 0.05f}, {0, 0.60f, 0.20f, 0.18f, 0.57f, 0.21f, 0.40f, 0.70f, 0.05f}, {0, 0.44f, 0.29f, 0.10f, 0.43f, 0.30f, 0.17f, 0.50f, 0.27f}, {0.94f, 0.50f, -0.12f, 0.80f, 0.46f, -0.04f, 0.70f, 0.34f, 0.04f}, {1.06f, 0.20f, -0.16f, 0.86f, 0.20f, -0.02f, 0.68f, 0.12f, 0.08f}, {1.04f, -0.10f, -0.14f, 0.84f, -0.06f, 0, 0.66f, -0.04f, 0.12f}, {0.94f, -0.34f, -0.10f, 0.78f, -0.24f, 0.02f, 0.62f, -0.16f, 0.14f},
            {0.30f, -0.10f, 0.48f, 0.80f, -0.02f, 0.44f, 1.42f, -0.10f, 0.30f}, {0.30f, -0.15f, 0.48f, 0.78f, -0.20f, 0.44f, 1.36f, -0.38f, 0.30f}};
    private static final float[] P = new float[3], V = new float[10];
    private CelestialRoar() {}

    /** The ground under a place, softly from sample to sample. */
    private static float under(float x, float z) {
        float a = (float) Math.atan2(x, z) / TAU * WAYS, d = clamp((float) Math.sqrt(x * x + z * z) / reach) * 3;
        int i = (int) Math.floor(a), j = Math.min(2, (int) d); float f = a - i, g = d - j;
        return mix(mix(sample(i, j - 1), sample(i + 1, j - 1), f), mix(sample(i, j), sample(i + 1, j), f), g);
    }
    private static float sample(int i, int j) { return j < 0 ? 0 : LEVEL[Math.floorMod(i, WAYS) * 3 + j]; }

    /** A place of the head in the world. */
    private static void at(float x, float y, float z) {
        if (z > 0) z *= 1.35f;                                                                      // a real muzzle, seen from the side
        float c = cos(bow), s = sin(bow), b = y * c - z * s, d = z * c + y * s, ct = cos(turn), st = sin(turn);
        P[0] = hx + size * (x * ct + d * st); P[1] = hy + size * b; P[2] = hz + size * (d * ct - x * st);
    }

    static void draw(MagicMesh m, float t, boolean own) {
        if (t < 0 || t >= TICKS) return;
        float drawn = smooth((t - 1) / 8), night = smooth((t - 4) / 5) * (1 - smooth((t - 25) / 6)), open = smooth((t - ROAR + 1.2f) / 2.2f) * (1 - smooth((t - 24) / 5)), on = 1 - smooth((t - 27) / 8);
        float looks = turn; m.facing(hx, hy, hz, V);                                                // it looks at everyone who sees it: never more than 50 degrees away from you
        float rel = (float) Math.atan2(V[0], V[2]) - turn; turn += rel - 0.87f * sin(rel);
        call(m, t, own);
        ground(m, t);
        float shake = open * 0.02f; hx += shake * sin(t * 5.3f); hy += shake * sin(t * 6.7f);
        if (drawn > 0) head(m, t, drawn, night, open, on);
        hx -= shake * sin(t * 5.3f); hy -= shake * sin(t * 6.7f);
        voice(m, t);
        turn = looks;
    }

    /** Her own shout, and the bolt that carries it up. */
    private static void call(MagicMesh m, float t, boolean own) {
        if (!own && t < 7) m.wave(0, 1.5f, 0, 0, 1, 0, 1.5f, clamp(t / 7), LILAC);
        if (t > 9) return;
        at(0, -0.1f, 0.2f);
        float x = own ? 0.5f : 0, y = own ? 0.9f : 1.8f, z = own ? 1.2f : 0.1f;
        for (int k = 0; k < 16; k++) { float f = k / 15f; X[k] = mix(x, P[0], f); Y[k] = mix(y, P[1], f); Z[k] = mix(z, P[2], f); }
        crook(16, 0.22f, 700, t, true);
        bolt(m, 16, 0.13f, clamp((t - 4) / 4), clamp(t / 3), 1 - smooth((t - 6) / 3), t, HOT);
    }

    // ------------------------------------------------------------------ the tiger of stars
    private static void head(MagicMesh m, float t, float drawn, float night, float open, float on) {
        int n = SIDE.length;
        at(0, 0.2f, -0.3f);
        m.halo(P[0], P[1], P[2], 1.2f, size * 2.0f, alpha(VIOLET, (0.22f + 0.25f * open) * night));
        for (int s = -1; s <= 1; s += 2) {
            if (night > 0.02f) {                                                                    // the night in it
                for (int i = 0; i < n; i++) {
                    float[] o = SIDE[i]; float cy = mix(0.84f, -0.19f, i / (n - 1f)), cz = i < 11 ? mix(0.05f, 0.46f, i / 10f) : mix(0.46f, 0.58f, (i - 11) / 7f);
                    for (int k = 0; k < 3; k++) { float f = k / 2f; at(s * o[0] * f, mix(cy, o[1], f), mix(cz, o[2], f * f)); m.node(P[0], P[1], P[2], 0.5f, 0.5f, alpha(blend(0xFF060312, 0xFF260F58, f * f * f), 0.96f * night)); }
                }
                m.net(SOFT, false, 3);
                for (int i = 0; i < 4; i++) for (int k = 0; k < 2; k++) { jaw(k == 0 ? TEETH[i] : JAW[i], s, open); m.node(P[0], P[1], P[2], 0.5f, 0.5f, alpha(k == 0 ? 0xFF060312 : 0xFF260F58, 0.96f * night)); }
                m.net(SOFT, false, 2);
                at(0, -0.02f, 0.60f); m.node(P[0], P[1], P[2], 0.5f, 0.5f, alpha(LILAC, night)); at(s * 0.13f, -0.01f, 0.58f); m.node(P[0], P[1], P[2], 0.5f, 0.5f, alpha(LILAC, night));
                at(0, -0.15f, 0.62f); m.node(P[0], P[1], P[2], 0.5f, 0.5f, alpha(VIOLET, night)); at(s * 0.03f, -0.14f, 0.61f); m.node(P[0], P[1], P[2], 0.5f, 0.5f, alpha(VIOLET, night)); m.net(SOFT, false, 2);      // the nose
            }
            if (night > 0.02f) {                                                                     // the throat: a violet glow far inside
                for (int i = 0; i < 4; i++) for (int k = 0; k < 2; k++) {
                    float[] lip = SIDE[15 + i], j = TEETH[i];
                    if (k == 0) at(s * lip[0], lip[1], lip[2] - 0.2f); else jaw(j, s, open);
                    m.node(P[0], P[1], P[2], 0.5f, 0.5f, alpha(blend(0xFF05020C, 0xFF4B18A0, 0.75f * open * (i / 3f)), 0.95f * night));
                }
                m.net(SOFT, false, 2);
            }
            line(m, SIDE, s, 0, drawn, 0.038f, on, t, 0);
            for (int i = 0; i < LINES.length; i++) inner(m, LINES[i], s, clamp(drawn * 2 - 0.3f - 0.06f * i), i, on, t);
            line(m, JAW, s, open, clamp(drawn * 2 - 1), 0.034f, on, t, 1);
            fangs(m, s, open, night * smooth((drawn - 0.8f) * 5));
            eye(m, s, smooth((t - 7.5f) / 2) * (1 - smooth((t - 26) / 4)), open, t);
            stars(m, s, drawn, open, on, t);
        }
    }
    private static void jaw(float[] o, int s, float open) { at(s * o[0], o[1] - 0.60f * open * o[3], o[2] - 0.16f * open * o[3]); }

    /** The edge, as lightning from star to star. */
    private static void line(MagicMesh m, float[][] o, int s, float open, float drawn, float half, float on, float t, int which) {
        if (drawn <= 0 || on <= 0.02f) return;
        int n = o.length, per = which == 0 ? 1 : 3, all = Math.min(24, which == 0 ? n : (n - 1) * per + 1);
        for (int k = 0; k < all; k++) {
            int i = Math.min(n - 2, k / per); float f = k / (float) per - i;
            if (which == 1) { jaw(o[i], s, open); float x = P[0], y = P[1], z = P[2]; jaw(o[i + 1], s, open); X[k] = mix(x, P[0], f); Y[k] = mix(y, P[1], f); Z[k] = mix(z, P[2], f); }
            else { float[] a = o[i], b = o[i + 1]; at(s * mix(a[0], b[0], f), mix(a[1], b[1], f), mix(a[2], b[2], f)); X[k] = P[0]; Y[k] = P[1]; Z[k] = P[2]; }
        }
        for (int k = 1; k < all - 1; k++) { X[k] += size * 0.035f * (rnd(k + (int) (t / 2) * 31, 710) - 0.5f); Y[k] += size * 0.035f * (rnd(k + (int) (t / 2) * 31, 711) - 0.5f); }
        for (int pass = 0; pass < 2; pass++) {
            for (int k = 0; k < all; k++) { float f = k / (all - 1f), in = clamp((drawn * 1.1f - f) * 8), w = size * half * (0.8f + 0.5f * rnd(k * 7, (int) (t / 2))); m.point(X[k], Y[k], Z[k], pass == 0 ? w * 2.2f : w, pass == 0 ? alpha(VIOLET, 0.35f * in * on) : alpha(blend(LILAC, HOT, 0.6f), in * on)); }
            m.ribbon(pass == 0 ? SOFT : BOLT, true, pass == 0 ? 1 : 5, -t * 0.12f);
        }
    }
    private static void inner(MagicMesh m, float[] l, int s, float drawn, int which, float on, float t) {
        if (drawn <= 0) return;
        int legs = l.length / 3 - 1, per = m.some(3, 1), n = legs * per; boolean stripe = which > 3 && which < 11;
        for (int k = 0; k <= n; k++) {
            int i = Math.min(legs - 1, k / per); float g = k / (float) per - i, f = k / (float) n; at(s * bend(l, i, g, 0), bend(l, i, g, 1), bend(l, i, g, 2) + 0.02f);
            m.point(P[0], P[1], P[2], size * (stripe ? 0.062f * (1.03f - f) : which > 10 ? 0.012f * (1.2f - f) : 0.006f + 0.020f * sin(PI * f)), alpha(stripe ? blend(VIOLET, LILAC, 0.35f + 0.4f * f) : which > 10 ? HOT : blend(LILAC, HOT, 0.5f), clamp((drawn * 1.2f - f) * 6) * on * 0.9f));
        }
        m.ribbon(RIBBON, true, 1, 0);
    }
    /** A soft bend through the points of a line. */
    private static float bend(float[] l, int i, float g, int axis) {
        int e = l.length / 3 - 1; float a = l[Math.max(0, i - 1) * 3 + axis], b = l[i * 3 + axis], c = l[(i + 1) * 3 + axis], d = l[Math.min(e, i + 2) * 3 + axis];
        return b + 0.5f * g * (c - a + g * (2 * a - 5 * b + 4 * c - d + g * (3 * (b - c) + d - a)));
    }
    private static void fangs(MagicMesh m, int s, float open, float on) {
        if (on <= 0.02f) return;
        for (int pass = 0; pass < 2; pass++) for (int j = 0; j < 4; j++) {
            boolean low = j % 2 == 1, big = j < 2;
            for (int k = 0; k < 4; k++) {
                float f = k / 3f, len = big ? low ? 0.26f : 0.40f : 0.13f, x = big ? low ? 0.21f : 0.27f : low ? 0.10f : 0.12f, w = size * (big ? 0.062f : 0.036f) * (1 - f * f) * (k == 0 ? 0.55f : 1);
                if (low) { at(s * x, -0.30f - 0.60f * open * 0.9f + len * f * (0.35f + 0.65f * open), 0.46f - 0.14f * open); } else at(s * (x - 0.03f * f), -0.17f - len * f * (0.35f + 0.65f * open), 0.50f - 0.06f * f);
                m.point(P[0], P[1], P[2], pass == 0 ? w * 1.5f + 0.004f : w + 0.002f, pass == 0 ? alpha(VIOLET, on) : alpha(blend(LILAC, 0xFFFFFFFF, 0.5f + 0.5f * f), on));
            }
            m.ribbon(RIBBON, false, 1, 0);
        }
    }
    /** Gold, slanting, with a slit. */
    private static void eye(MagicMesh m, int s, float open, float roar, float t) {
        if (open <= 0.02f) return;
        at(s * 0.34f, 0.24f, 0.32f);
        m.sprite(SOFT, true, P[0], P[1], P[2], size * (0.34f + 0.14f * roar), 0, alpha(GOLD, 0.40f * open));
        for (int pass = 0; pass < 3; pass++) {                                                      // the dark lid, the gold, the slit
            for (int k = 0; k < 7; k++) for (int e = -1; e <= 1; e += 2) {
                float f = k / 6f, w = ((float) Math.pow(Math.max(0, sin(PI * f)), 0.8f) * (0.100f - 0.02f * roar) + (pass == 0 ? 0.030f : 0)) * open, x = mix(0.15f, 0.56f, f), y = mix(0.15f, 0.31f, f);
                if (pass == 2) { x = 0.355f + e * 0.022f * sin(PI * f); y = 0.235f + 0.175f * (f - 0.5f) * open; w = 0; }
                at(s * x, y + e * w, 0.44f - 0.30f * x + 0.02f * pass); m.node(P[0], P[1], P[2], 0.5f, 0.5f, alpha(pass == 0 ? 0xFF0A0214 : pass == 1 ? blend(GOLD, e > 0 ? 0xFFFF8A00 : 0xFFFFF6C8, e > 0 ? 0.35f : 0.6f) : NIGHT, open));
            }
            m.net(SOFT, false, 2);
        }
    }
    private static void stars(MagicMesh m, int s, float drawn, float open, float on, float t) {
        int n = SIDE.length;
        for (int i = 0; i < n + 3; i++) {
            if (s < 0 && (i == 0 || i == n - 1 || i == n + 2)) continue;
            boolean low = i >= n; float lit = clamp((drawn * 1.15f - (low ? 0.75f : i / (n - 1f))) * 7), gone = smooth((t - 26 - 6 * rnd(i, 720 + s)) / 4), big = i % 3 == 0 || low ? 1 : 0.65f;
            if (lit <= 0 || gone >= 1) continue;
            if (low) jaw(JAW[i - n + 1], s, open); else at(s * SIDE[i][0], SIDE[i][1], SIDE[i][2]);
            star(m, P[0], P[1], P[2], size * 0.13f * big * (1 + 1.4f * (1 - smooth((lit - 0.3f) * 1.4f))) * (0.85f + 0.15f * sin(t * 0.8f + i * 2)), lit * (1 - gone), t * 0.03f + i);
        }
        for (int i = 0, k = m.some(30, 6); i < k; i++) {                                            // small ones, deep in the night
            float x = s * (0.10f + 0.75f * rnd(i, 730 + s)), y = -0.10f + 0.85f * rnd(i, 732 + s); at(x, y, 0.40f - 0.55f * Math.abs(x));
            m.sprite(SPARK, true, P[0], P[1], P[2], size * (0.018f + 0.045f * rnd(i, 734) * rnd(i, 735)) * (0.6f + 0.4f * sin(t * 0.5f + i * 3)), 0, alpha(0xFFFFFFFF, smooth((drawn - 0.5f) * 2) * on * (1 - open * 0.3f)));
        }
    }
    /** A star with four long rays. */
    private static void star(MagicMesh m, float x, float y, float z, float r, float on, float turn) {
        m.sprite(SOFT, true, x, y, z, r * 1.5f, 0, alpha(VIOLET, 0.7f * on));
        m.sprite(SOFT, true, x, y, z, r * 0.55f, 0, alpha(0xFFFFFFFF, on));
        m.facing(x, y, z, V);
        for (int k = 0; k < 2; k++) {
            float a = 0.15f * sin(turn) + k * PI / 2, l = r * (k == 0 ? 1.7f : 2.3f), dx = (V[3] * cos(a) + V[6] * sin(a)) * l, dy = (V[4] * cos(a) + V[7] * sin(a)) * l, dz = (V[5] * cos(a) + V[8] * sin(a)) * l;
            m.point(x - dx, y - dy, z - dz, 0.001f, alpha(LILAC, 0)); m.point(x, y, z, r * 0.16f, alpha(HOT, on)); m.point(x + dx, y + dy, z + dz, 0.001f, alpha(LILAC, 0));
            m.ribbon(RIBBON, true, 1, 0);
        }
    }

    // ------------------------------------------------------------------ the voice
    private static float ran(float q) { return 1 - (float) Math.pow(1 - clamp(q / 9), 1.8f); }
    /** When the voice is so far from her. */
    static float when(float far) { return ROAR + 9 * (1 - (float) Math.pow(1 - clamp(far / reach), 1 / 1.8f)); }
    private static void ground(MagicMesh m, float t) {
        float q = t - ROAR, r = reach * ran(q), on = smooth(q / 2) * (1 - smooth((q - 12) / 12));
        if (q <= 0) return;
        for (int i = 0, n = m.some(16, 8); i <= n; i++) for (int k = 0; k < 5; k++) {               // the night comes down on them
            float a = TAU * i / n, f = k / 4f, x = sin(a) * r * f, z = cos(a) * r * f; m.node(x, 0.03f + under(x, z), z, 0.5f, 0.5f, alpha(0xFF070414, 0.55f * on * (1 - f * f)));
        }
        m.net(SOFT, false, 5);
        for (int i = 0, n = m.some(46, 14); i < n; i++) {
            float f = (float) Math.sqrt((i + 0.5f) / n), a = i * 2.39996f, d = f * reach; if (d > r) continue;
            m.sign(SPARK, true, cos(a) * d, 0.05f + under(cos(a) * d, sin(a) * d), sin(a) * d, 0, 1, 0, (0.10f + 0.14f * rnd(i, 741)) * (0.7f + 0.3f * sin(t * 0.7f + i)), a, alpha(i % 4 == 0 ? GOLD : HOT, on));
        }
        for (int i = 0, n = m.some(16, 6); i < n; i++) {                                            // dust it drives before it
            float a = TAU * (i + rnd(i, 742)) / n, d = r * (0.88f + 0.12f * rnd(i, 743)); m.sprite(SMOKE, false, cos(a) * d, 0.25f + 0.25f * rnd(i, 744) + under(cos(a) * d, sin(a) * d), sin(a) * d, 0.45f + 0.05f * d, a + t * 0.05f, alpha(STORM, 0.45f * (1 - smooth((q - 5) / 7))));
        }
    }
    private static void voice(MagicMesh m, float t) {
        float q = t - ROAR;
        if (q <= 0) return;
        at(0, -0.55f, 0.55f); float x = P[0], y = P[1], z = P[2]; at(0, -1.15f, 2.2f); float dx = P[0] - x, dy = P[1] - y, dz = P[2] - z;
        for (int i = 0; i < 4; i++) {                                                               // out of the throat
            float p = (q - i * 2.4f) / 6; if (p <= 0 || p >= 1) continue;
float cxx = x + dx * p * 0.9f, cy = y + dy * p * 0.9f, cz = z + dz * p * 0.9f, l = (float) Math.sqrt(dx * dx + dz * dz), ax = dz / l, az = -dx / l, d = (float) Math.sqrt(dx * dx + dy * dy + dz * dz), bx = -dy * dx / l / d, by = l / d, bz = -dy * dz / l / d, r = size * (0.28f + 0.95f * p);
            for (int k = 0; k <= 26; k++) { float a = TAU * k / 26, v = r * (1 + 0.10f * (rnd(k % 26 + (int) (t / 1.5f) * 17, 745 + i) - 0.5f)), c = cos(a) * v, e = sin(a) * v; m.point(cxx + ax * c + bx * e, cy + by * e, cz + az * c + bz * e, size * 0.10f * (1 - 0.5f * p) * (0.6f + 0.8f * rnd(k % 26, 746)), alpha(i % 2 == 0 ? HOT : LILAC, (1 - p * p) * 0.9f)); }
            m.ribbon(BOLT, true, 6, t * 0.1f);
        }
        m.sprite(SOFT, true, x, y, z - 0.1f, size * 0.95f, 0, alpha(VIOLET, 0.5f * smooth(q) * (1 - smooth((q - 9) / 4))));
        for (int i = 0; i < 3; i++) {                                                               // and over the ground: a ring that stands up and swings like a voice does
            float s = q - 2.6f * i, r = reach * ran(s) * (1 - 0.06f * i), on = smooth(s) * (1 - smooth((s - 6) / 5)); if (s <= 0 || on <= 0) continue;
            int n = m.some(56, 24);
            for (int pass = 0; pass < 2; pass++) {
                for (int k = 0; k <= n; k++) {
                    float a = TAU * k / n, w = (0.14f + 0.62f * (float) Math.pow(rnd(k % n + (int) (t / 1.5f) * 17, 750 + i), 1.6f)) * (i == 0 ? 1 : 0.65f) * (0.35f + 0.65f * smooth(s / 3));
                    m.point(cos(a) * r, 0.10f + 0.55f * w + under(cos(a) * r, sin(a) * r), sin(a) * r, pass == 0 ? w * 0.52f : w, pass == 0 ? alpha(NIGHT, 0.9f * on) : alpha(i == 1 ? HOT : LILAC, on));
                }
                m.blade(pass == 0 ? RIBBON : BOLT, pass == 1, pass == 0 ? 1 : 9, 0, 0, 1, 0);
            }
        }
    }

    // ------------------------------------------------------------------ what it does to them
    /** {@code t} ticks since the call, {@code born} when the voice reaches this one, {@code until} when the weight is off. Stage: the foe's feet at 0; {@code sx, sy, sz}: where its star comes from. {@code wide, high}: half its width, its height. */
    static void chain(MagicMesh m, float t, float born, float until, float wide, float high, float sx, float sy, float sz, int seed) {
        float s = t - born, r = Math.max(wide + 0.28f, 1.3f * wide + 0.15f), my = high * 0.55f, f = clamp((s + FLY) / FLY);
        if (s < -FLY || t > until + FADE) return;
        if (s < 0) {                                                                                // the star on its way
            float g = Math.max(0, f - 0.35f), x = sx * (1 - f), y = mix(sy, my, f) + 0.8f * sin(PI * f), z = sz * (1 - f);
            m.point(sx * (1 - g), mix(sy, my, g) + 0.8f * sin(PI * g), sz * (1 - g), 0.01f, alpha(VIOLET, 0)); m.point(mix(sx * (1 - g), x, 0.5f), mix(sy, my, (f + g) / 2) + 0.8f * sin(PI * (f + g) / 2), mix(sz * (1 - g), z, 0.5f), 0.07f, alpha(LILAC, 0.8f)); m.point(x, y, z, 0.13f, HOT);
            m.ribbon(FLAME, true, 1, 0); star(m, x, y, z, 0.26f, 1, t);
            return;
        }
        float close = ease(s / 4), spin = t * 0.035f + seed, down = 0.05f * high * (0.5f + 0.5f * sin(t * 0.45f)) * close;
        if (s < 7 && m.some(10, 0) > 5) m.wave(0, my, 0, 0, 1, 0, r * 2.2f, clamp(s / 7), LILAC);
        m.sign(SOFT, false, 0, 0.04f, 0, 0, 1, 0, r * 1.9f, 0, alpha(NIGHT, 0.75f * close * (1 - smooth((t - until) / 6))));
        for (int i = 0; i < 5; i++) {
            float out = until - (until / 5) * (4 - i), dead = t - out, on = close * (1 - smooth(dead / 5)), a = spin + TAU * i / 5, d = r * (1 + 1.6f * (1 - close)), x = cos(a) * d, z = sin(a) * d, y = my + 0.20f * high * sin(a * 1f + seed) - down;
            if (dead > FADE) continue;
            if (dead > 0) { m.light(x, y, z, 0.35f * (1 - dead / FADE), HOT, 1 - dead / FADE); continue; }
            star(m, x, y, z, 0.15f * (0.9f + 0.1f * sin(t + i)), on, t * 0.1f + i);
            int j = i + 1; if (i == 4) j = 0;                                                       // the link to the next star that still burns
            while (j != i && t > until - (until / 5) * (4 - j)) j = (j + 1) % 5;
            if (j != i) {
                float b = spin + TAU * j / 5; if (b < a) b += TAU;
                int n = m.some(7, 3);
                for (int k = 0; k < n; k++) { float g = k / (n - 1f), c = mix(a, b, g); X[k] = cos(c) * d; Y[k] = my + 0.20f * high * sin(c + seed) - down; Z[k] = sin(c) * d; }
                crook(n, 0.07f, 760 + i * 5 + seed, t, true); bolt(m, n, 0.075f, 0, 1.01f, on, t, i % 2 == 0 ? HOT : LILAC);
            }
            float gx = cos(a) * r * 1.55f, gz = sin(a) * r * 1.55f;                                 // and the thread that pulls it down
            int legs = m.some(5, 3);
            for (int k = 0; k < legs; k++) { float g = k / (legs - 1f); X[k] = mix(x, gx, g); Y[k] = mix(y, 0.05f, g); Z[k] = mix(z, gz, g); }
            crook(legs, 0.045f, 790 + i * 3 + seed, t, true); bolt(m, legs, 0.042f, 0, clamp((s - 1) / 3), on * 0.85f, t, LILAC);
            float p = frac(t * 0.09f + i * 0.37f); m.sprite(SOFT, true, mix(x, gx, p), mix(y, 0.05f, p), mix(z, gz, p), 0.07f, 0, alpha(GOLD, on * close));
            m.sign(SPARK, true, gx, 0.05f, gz, 0, 1, 0, 0.16f, a, alpha(HOT, on * close));
        }
    }
}
