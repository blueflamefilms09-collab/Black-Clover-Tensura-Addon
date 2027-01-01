package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import static com.newuniverse.nusmp.vfx.client.flow.StarSpells.StarRain.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Star Magic, made of light only: a ball of very many needles round a white heart, glow in layers, dust that circles it, a trail of threads. No ink, no paper. */
final class StarSpells extends MagicArt {
    private static final String[] PAGES = {"star_yuno", "star_basic", "ultimate_star", "star_shot", "comet", "starfall", "meteor_swarm", "supernova", "constellation", "star_shield", "twinkle_dart", "star_beam", "star_chain", "orbit_barrage", "stardust_field",
            "star_seed", "star_conjunction", "quartile_scutum", "quintile_atrum_scutum", "quartile_hasta", "quintile_atrum_hasta", "quartile_flagellum", "quintile_atrum_flagellum", "never_never_land", "black_neverland"};
    static final int OWN = picture("magic_own_star"), WHITE = 0xFFFFFFFF;
    /** heart, needle, needle deeper, rim, wide halo, the dusk behind it */
    static final int[] YUNO = {WHITE, 0xFFEAFAFF, 0xFFA4DEFF, 0xFF5C98FF, 0xFF6A4CFF, 0xFF0B1038}, GOLD = {WHITE, 0xFFFFFBEA, 0xFFFFEBA8, 0xFFFFC95C, 0xFF4058E0, 0xFF0A1036};
    static final float TAU = 6.2832f;
    static final float[] hand = {0.6f, -0.2f, 0.35f};
    static final float[] Q = new float[20]; private static final float[] P = new float[3], B = new float[3], S = new float[3];
    private static final int[] C = new int[4];
    @Override String[] pages() { return PAGES; }

    // ------------------------------------------------------------------ pieces
    /** One cell of the sheet (the sheet is 2048 x 1024) on the four corners in Q. */
    static void cell(MagicMesh m, float u, float v, float w, float h, int a, int b, int c, int d) {
        u = (u + 1) / 2048; v = (v + 1) / 1024; w = (w - 2) / 2048; h = (h - 2) / 1024;
        Q[3] = u; Q[4] = v; Q[8] = u + w; Q[9] = v; Q[13] = u + w; Q[14] = v + h; Q[18] = u; Q[19] = v + h; C[0] = a; C[1] = b; C[2] = c; C[3] = d; m.face(OWN, true, Q, C);
    }
    /** A cell that faces the eye. */
    static void card(MagicMesh m, float x, float y, float z, float r, float turn, float u, float v, float w, int argb) {
        if (r < 0.004f || argb >>> 24 < 3) return;
        float ex = m.eye(0) - x, ey = m.eye(1) - y, ez = m.eye(2) - z, d = (float) Math.sqrt(ex * ex + ey * ey + ez * ez) + 1e-4f, h = (float) Math.sqrt(ex * ex + ez * ez) + 1e-4f, ax = ez / h, az = -ex / h, bx = -ey / d * ex / h, by = h / d, bz = -ey / d * ez / h;
        for (int k = 0; k < 4; k++) { float g = turn + TAU * (k + 0.5f) / 4, c = cos(g) * r * 1.4142f, s = sin(g) * r * 1.4142f; Q[k * 5] = x + ax * c + bx * s; Q[k * 5 + 1] = y + by * s; Q[k * 5 + 2] = z + az * c + bz * s; }
        cell(m, u, v, w, w, argb, argb, argb, argb);
    }
    /** A cell that lies on the ground. */
    static void floor(MagicMesh m, float x, float y, float z, float r, float turn, float u, float v, float w, int argb) {
        if (r < 0.01f || argb >>> 24 < 3) return;
        for (int k = 0; k < 4; k++) { float g = turn + TAU * (k + 0.5f) / 4; Q[k * 5] = x + cos(g) * r * 1.4142f; Q[k * 5 + 1] = y; Q[k * 5 + 2] = z + sin(g) * r * 1.4142f; }
        cell(m, u, v, w, w, argb, argb, argb, argb);
    }
    /** One needle of light from a root along d (length 1), always turned to the eye. */
    static void needle(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float l, float w, int root, int tip) {
        float vx = m.eye(0) - x, vy = m.eye(1) - y, vz = m.eye(2) - z, sx = dy * vz - dz * vy, sy = dz * vx - dx * vz, sz = dx * vy - dy * vx, n = (float) Math.sqrt(sx * sx + sy * sy + sz * sz); if (n < 1e-4f) return;
        n = w / n; sx *= n; sy *= n; sz *= n; float ex = x + dx * l, ey = y + dy * l, ez = z + dz * l;
        Q[0] = x - sx; Q[1] = y - sy; Q[2] = z - sz; Q[5] = x + sx; Q[6] = y + sy; Q[7] = z + sz; Q[10] = ex + sx; Q[11] = ey + sy; Q[12] = ez + sz; Q[15] = ex - sx; Q[16] = ey - sy; Q[17] = ez - sz;
        cell(m, 0, 512, 64, 512, root, root, tip, tip);
    }
    static void mote(MagicMesh m, float x, float y, float z, float r, int argb) { card(m, x, y, z, r, 0, 832, 512, 192, argb); }

    /** The star. r = the ball of needles, power 0..1 how much it burns, n needles (120 near, 24 in a crowd). Faces: n + 11 + grains. */
    static void star(MagicMesh m, float x, float y, float z, float r, float t, int seed, int[] c, float power, float ground, int n, int grains) {
        if (r < 0.01f || power <= 0) return;
        float ex = m.eye(0) - x, ey = m.eye(1) - y, ez = m.eye(2) - z, d = (float) Math.sqrt(ex * ex + ey * ey + ez * ez) + 1e-3f; ex /= d; ey /= d; ez /= d;
        float room = Math.max(r, (y - ground) * 1.25f), breath = 1 + 0.05f * sin(t * 0.21f + seed) + 0.03f * sin(t * 0.53f + seed * 2), far = 1 + Math.min(1.2f, d * 0.03f), a = t * 0.028f + seed, b = t * 0.017f + seed * 1.7f, ca = cos(a), sa = sin(a), cb = cos(b), sb = sin(b);
        m.sprite(SOFT, false, x - ex * r, y - ey * r, z - ez * r, Math.min(room, r * 4.6f * far), 0, alpha(c[5], 0.62f * power));                      // a breath of night behind it, so that light is light by day too
        m.sprite(SOFT, false, x - ex * r, y - ey * r, z - ez * r, Math.min(room, r * 2.7f), 0, alpha(blend(c[5], c == GOLD ? 0xFFB04A00 : c[3], 0.42f), 0.85f * power));   // the deep colour close round the needles: carries the star by plain day
        m.sprite(SOFT, true, x, y, z, Math.min(room * 1.15f, r * 6.0f * far * breath), 0, alpha(c[4], 0.36f * power)); m.sprite(SOFT, true, x, y + r * 0.35f, z, Math.min(room, r * 4.4f * far), 0, alpha(0xFFB048FF, 0.22f * power)); m.sprite(SOFT, true, x, y - r * 0.25f, z, Math.min(room * 0.8f, r * 3.6f * far), 0, alpha(c[2], 0.20f * power));   // the halo bends apart: violet above, the pale colour below
        m.sprite(SOFT, true, x, y, z, Math.min(room, r * 3.3f * far), 0, alpha(blend(c[4], c[3], 0.6f), 0.50f * power));
        m.sprite(SOFT, true, x, y, z, r * 1.75f * breath, 0, alpha(c[2], 0.55f * power));
        card(m, x, y, z, r * 2.5f * breath, -t * 0.011f + seed, 512, 0, 512, alpha(c[3], power));                                         // long hairs, then a whole wreath of fine ones, against each other
        card(m, x, y, z, r * 1.45f / breath, t * 0.016f + seed, 0, 0, 512, alpha(c[2], power));
        for (int i = 0; i < n; i++) {
            float h = 1 - 2 * (i + 0.5f) / n, q = (float) Math.sqrt(1 - h * h), g = i * 2.39996f + 0.25f * rnd(i, seed + 9), X = cos(g) * q, Z = sin(g) * q, Y = h * cb - Z * sb; Z = h * sb + Z * cb; float s = X * ca - Z * sa; Z = X * sa + Z * ca; X = s;
            boolean even = c == YUNO; float to = X * ex + Y * ey + Z * ez, k = rnd(i, seed + 3), l = r * (even ? 0.95f + 0.10f * k + (i % 41 == 7 ? 0.40f : 0) : 0.84f + 0.22f * k + (i % 11 == 0 ? 0.42f : 0)) * (1 + 0.10f * sin(t * (0.25f + 0.35f * rnd(i, seed + 5)) + i * 2.1f)), lit = (to > 0 ? 1 : 0.80f + 0.2f * to) * power;   // those behind are deeper: that gives the ball its depth
            int root = to < -0.25f ? c[3] : i % 3 == 0 ? c[1] : c[2], tip = to < -0.25f ? c[even ? 2 : 4] : even ? c[0] : i % 3 == 0 ? c[2] : c[3]; if (even && to >= -0.25f && i % 3 != 0) root = c[3];
            needle(m, x + X * r * 0.10f, y + Y * r * 0.10f, z + Z * r * 0.10f, X, Y, Z, l, r * (0.040f + 0.034f * rnd(i, seed + 7)), alpha(root, lit), alpha(tip, lit));
        }
        m.sprite(SOFT, true, x + ex * r * 0.2f, y + ey * r * 0.2f, z + ez * r * 0.2f, r * 0.62f * breath, 0, alpha(c[1], 0.85f * power));
        mote(m, x + ex * r * 0.25f, y + ey * r * 0.25f, z + ez * r * 0.25f, r * 0.62f * breath, alpha(c[0], power));
        m.sprite(SOFT, true, x + ex * r * 0.3f, y + ey * r * 0.3f, z + ez * r * 0.3f, r * 0.26f, 0, alpha(WHITE, power));
        for (int i = 0; i < grains; i++) {                                                                                               // dust on three leaning rings, each grain with its own pace
            float lean = 0.5f + 1.05f * (i % 3), R = r * (1.5f + 1.3f * rnd(i, seed + 11)), g = t * (0.10f - 0.018f * R / r) * (i % 2 == 0 ? 1 : 0.8f) + i * 2.39996f, X = cos(g) * R, s = sin(g) * R, Y = s * sin(lean) + r * 0.25f * sin(t * 0.13f + i), Z = s * cos(lean);
            mote(m, x + X, y + Y, z + Z, r * (0.05f + 0.10f * rnd(i, seed + 13)) * (0.75f + 0.25f * sin(t * 0.6f + i * 1.9f)) * far, alpha(i % 4 == 0 ? c[0] : i % 4 == 1 ? c[3] : c[2], power * (0.6f + 0.4f * rnd(i, seed + 15))));
        }
    }
    /** What a star throws on the ground below it. */
    static void shine(MagicMesh m, float x, float y, float z, float r, float ground, int[] c, float power, float t) {
        float h = Math.max(0.1f, y - ground), k = power / (1 + 0.22f * h * h), R = r * 3 + h * 1.25f;
        m.sign(SOFT, true, x, ground + 0.03f, z, 0, 1, 0, R * 1.5f, 0, alpha(c[4], 0.50f * k)); m.sign(SOFT, true, x, ground + 0.035f, z, 0, 1, 0, R * 0.8f, 0, alpha(c[2], 0.60f * k)); floor(m, x, ground + 0.04f, z, R * 1.3f, t * 0.01f, 320, 512, 512, alpha(c[2], Math.min(1, 1.3f * k)));
    }

    // ------------------------------------------------------------------ the showing: one star is called, hangs, flies once round the foe and goes out
    static final float FLY = 46, HOME = 88, END = 110;
    static void path(float t, float[] o) {
        float u = smooth((t - FLY) / (HOME - FLY)), g = -2.56f + TAU * u, in = sin(3.1416f * u); in *= in;
        o[0] = 8 + 3.83f * cos(g); o[1] = 0.74f - 1.40f * in + 0.06f * sin(t * 0.17f); o[2] = 3.83f * sin(g) + 0.04f * sin(t * 0.11f);
    }
    /** How far the day gives way (0..1), for whoever paints the sky. */
    static float dusk(float t) { return smooth((t - 1) / 7) * (1 - smooth((t - END + 2) / 10)); }
    static float burn(float t) { return t < 4 ? 0 : t < 9 ? smooth((t - 4) / 2) : t > END ? 1 - smooth((t - END) / 3) : 1; }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) { if (spell == 5) StarPlain.starfall(m, t, dur, r); else if (spell == 6) StarPlain.swarm(m, t, dur, r); else if (spell == 7) StarPlain.nova(m, t, dur, r); else if (spell == 9) { StarSky.shield(m, t, dur, r); OwnEye.calm(m, t, dur); } else if (spell == 14) StarSky.field(m, t, dur, r); else if (spell == 23 || spell == 24) StarNode.neverland(m, t, dur, r, spell == 24); else if (spell != 2) return false; else if (dur > 90) StarRain.windUp(m, t, dur, r); else StarRain.ruin(m, t, dur, r); return true; }
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) { if (spell == 3) StarPlain.shotHit(m, t); else if (spell == 4) StarPlain.cometHit(m, t, dur); else if (spell == 8) StarSky.birdsHit(m, t); else if (spell == 10) StarSky.dartHit(m, t); else if (spell == 11) StarSky.beamHit(m, t); else if (spell == 13) StarSky.orbitHit(m, t); else if (spell == 17 || spell == 18) StarNode.wall(m, t, dur, p, (tint & 255) == 0 ? 4.2f : clamp((tint & 255) / 192f) * 6, spell == 18); else return false; return true; }
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        if (spell > 14) return StarNode.cast(m, spell, t, dur, len, p); if (spell == 3) { StarPlain.shot(m, t, len); return true; } if (spell == 4) { StarPlain.comet(m, t, dur, len); return true; } switch (spell) { case 0, 1 -> { } case 8 -> { StarSky.birds(m, t, dur, len); return true; } case 10 -> { StarSky.dart(m, t, len); return true; } case 11 -> { StarSky.beam(m, t, dur, len); return true; } case 12 -> { StarSky.chain(m, t, dur, len); return true; } case 13 -> { StarSky.orbit(m, t, dur, len); return true; } default -> { return false; } }
        int[] c = spell == 0 ? YUNO : GOLD; float ground = -1.5f, r = 0.78f * p, on = burn(t); path(t, P); float x = P[0], y = P[1], z = P[2];
        if (t < 9) for (int i = 0; i < 30; i++) {                                                                                         // gather: dust of light is drawn in along bent lines
            float late = rnd(i, 1) * 3, q = clamp((t - late + 1.2f) / 4.2f); if (q <= 0 || q >= 1) continue; float g = i * 2.4f + q * 2.6f, R = (1 - q * q) * (1.3f + 1.3f * rnd(i, 2)), up = (1 - q) * (rnd(i, 3) * 2.2f - 1.1f), k = 1.45f * R, tx = -sin(g), tz = cos(g);
            needle(m, x + cos(g) * R, y + up, z + sin(g) * R, tx * 0.7f - cos(g) * 0.7f, -up * 0.3f, tz * 0.7f - sin(g) * 0.7f, -(0.15f + 0.5f * q), 0.03f, alpha(c[1], q), alpha(c[4], q * 0.6f)); mote(m, x + cos(g) * R, y + up, z + sin(g) * R, 0.09f, alpha(c[2], q));
        }
        float pop = t > 4 && t < 12 ? 1 - ease((t - 4) / 8) : 0, size = r * (0.25f + 0.75f * ease((t - 4) / 5)) * (1 + 0.55f * pop);
        if (pop > 0) { float o = ease((t - 4) / 8); card(m, x, y, z, 0.4f + 2.3f * o, 0, 832, 704, 192, alpha(c[2], pop)); m.sprite(SOFT, true, x, y, z, 2.6f * pop + 0.5f, 0, alpha(c[1], pop)); }
        if (on > 0) {
            if (t > END) size *= 1 - 0.85f * smooth((t - END) / 3);
            float flown = clamp((t - FLY) / 6) * (1 - smooth((t - HOME + 10) / 9)); if (flown > 0) trail(m, t, r, c, flown);
            shine(m, x, y, z, r, ground, c, on, t); star(m, x, y, z, size, t, 3, c, on, ground, m.some(210, 60), m.some(40, 12));
        }
        if (t > END) { float q = ease((t - END) / 12), left = 1 - smooth((t - END - 3) / 11); for (int i = 0; i < 80; i++) {                // it goes out: one last flash, the needles let go and sink as dust
            float h = 2 * rnd(i, 24) - 1, s = (float) Math.sqrt(1 - h * h), g = TAU * rnd(i, 25), R = r * (0.4f + 3.2f * q * (0.25f + rnd(i, 21))), X = x + cos(g) * s * R, Y = y + h * R - 0.010f * (t - END) * (t - END) * (0.4f + rnd(i, 22)), Z = z + sin(g) * s * R;
            if (q < 0.45f) needle(m, X, Y, Z, cos(g) * s, h, sin(g) * s, 0.55f * (1 - q), 0.022f, alpha(c[1], left), alpha(c[3], left)); mote(m, X, Y, Z, (0.03f + 0.07f * rnd(i, 26)) * smooth(q * 3), alpha(i % 3 == 0 ? c[1] : c[2], left)); }
            float f = clamp(1 - Math.abs(t - END - 2) / 2.5f); m.sprite(SOFT, true, x, y, z, 2.4f * f, 0, alpha(c[1], f)); card(m, x, y, z, 0.3f + 2 * q, 0, 832, 704, 192, alpha(c[3], left * (1 - q))); }
        return true;
    }
    /** The way it has come: a wide glow, threads of light that run apart, a white line near the star, dust that is left hanging and sinks. */
    private static void trail(MagicMesh m, float t, float r, int[] c, float k) {
        final int n = 30; final float step = 0.38f;
        for (int o = 0; o < 2; o++) { for (int i = 0; i <= n; i++) { path(Math.max(FLY, t - i * step), B); float f = i / (float) n; m.point(B[0], B[1], B[2], r * (o == 0 ? 1.7f - 0.9f * f : 0.42f * (1 - f)), alpha(c == GOLD ? (o == 0 ? 0xFFFF7A00 : blend(0xFFFFC020, 0xFFFF9000, f)) : o == 0 ? blend(c[3], c[4], f * f) : blend(c[2], c[3], Math.min(1, f * 4)), k * (1 - f) * (o == 0 ? 0.5f : 0.9f))); } m.ribbon(SOFT, true, 0, 0.5f); }
        for (int o = 0; o < 11; o++) {                                                                                                     // the threads: each winds round the way and runs apart from the others, no two alike
            float run = 0.45f + 0.55f * rnd(o, 41), open = 0.5f + 1.1f * rnd(o, 42), w = 0.018f + 0.030f * rnd(o, 43), twist = (o % 2 == 0 ? 1 : -1) * (0.10f + 0.10f * rnd(o, 44));
            for (int i = 0; i <= 16; i++) {
                float f = i / 16f, at = Math.max(FLY, t - f * run * n * step), g = o * 2.4f + (HOME - at) * twist, R = r * (0.16f + open * f); path(at, B); path(at + 0.5f, S); float dx = S[0] - B[0], dz = S[2] - B[2], l = (float) Math.sqrt(dx * dx + dz * dz) + 1e-4f;
                m.point(B[0] - dz / l * cos(g) * R, B[1] + sin(g) * R, B[2] + dx / l * cos(g) * R, w * (1 - 0.7f * f), alpha(c == GOLD ? 0xFFFFA818 : blend(c[2], o % 4 == 0 ? c[4] : c[3], f), k * (1 - f) * (0.6f + 0.4f * sin(o * 3 + t * 0.7f - f * 9))));
            }
            m.ribbon(SOFT, true, 0, 0.5f);
        }
        for (int i = 0; i < 34; i++) {
            float born = FLY + (i + 0.5f + 34 * (float) Math.floor((t - FLY) / 34 / 0.8f - i / 34f)) * 0.8f, age = t - born; if (born < FLY || born > HOME || age < 0 || age > 26) continue; path(born, B);
            float left = 1 - age / 26; mote(m, B[0] + (rnd(i, 31) - 0.5f) * r * (1.2f + age * 0.09f), B[1] + (rnd(i, 32) - 0.5f) * r * (1.2f + age * 0.09f) - 0.0012f * age * age, B[2] + (rnd(i, 33) - 0.5f) * r * (1.2f + age * 0.09f), 0.05f + 0.10f * rnd(i, 34) * left, alpha(i % 3 == 0 ? c[1] : c[2], left * k));
        }
    }

    /** Stellar Rain of Ruin: one star is thrown into the sky and opens the night there; galaxy and constellations; then the whole sky falls, last of all the giant star. Zone, ground y 0. */
    static final class StarRain {
        static final float SKY = 84, GIANT = 20, FALL = 7;                                    // sky: radius of the night; the giant strikes with the third pulse; a star falls for so many ticks
        static int[] C = YUNO;                                                                // its colours; low: how high the ground lies (the plain pages borrow crater and front)
        static float low = 0;
        private static final int NIGHT = 0xFF070B26, NIGHT_LOW = 0xFF1B2560, VIOLET = 0xFF8A4CFF, ROSE = 0xFFFF6FC8, EARTH = 0xFFFFFFFF;
        /** where the thrown star strikes the sky (length 1), and so where the giant hangs */
        static final float PX = 0.735f, PY = 0.655f, PZ = -0.18f;
        /** the galaxy's great circle: two directions, right angles, length 1; the first lies on the horizon */
        private static final float UX = 0.42f, UZ = -0.9075f, VX = 0.636f, VY = 0.713f, VZ = 0.2944f, NX = -0.647f, NY = 0.7010f, NZ = -0.2994f;
        private static final float[] S = new float[3];
    
        /** Where the great star is, and how bright (for the film's light on the bodies). */
        static void lamp(float t, float[] o) {
            float T = t - 170;
            if (t < 16) { float q = ease((t - 3) / 13); o[0] = mix(0.6f, PX * 60, q); o[1] = mix(2.4f, PY * 60, q); o[2] = mix(0.3f, PZ * 60, q); }
            else if (T < 0) { o[0] = PX * 52; o[1] = PY * 52; o[2] = PZ * 52; }
            else { float q = clamp(T / GIANT); q = q * q * (0.35f + 0.65f * q); o[0] = mix(PX * 52, 13f, q); o[1] = mix(PY * 52, 0.6f, q); o[2] = mix(PZ * 52, -2.5f, q); }
        }
        static float night(float t) { return smooth((t - 15) / 26) * (1 - smooth((t - 214) / 14)); }
        static float white(float t) { float T = t - 170 - GIANT; return T < -1.2f ? 0 : T < 0.6f ? smooth((T + 1.2f) / 1.8f) : 1 - smooth((T - 1.6f) / 6); }
        static float shake(float t) { float T = t - 170, a = T > 0 ? 0.35f * (float) Math.exp(-T * 0.12f) : 0, b = T > GIANT ? (float) Math.exp(-(T - GIANT) * 0.16f) : 0; return Math.max(a, b); }
    
        static void windUp(MagicMesh m, float t, float dur, float r) {
            night(m, t, smooth((t - 14) / 30), false);
            if (t < 18) {                                                                      // the star leaves the hand and draws a line of light up to the sky
                lamp(t, S); float on = smooth(t / 2.5f) * (1 - smooth((t - 14) / 4));
                for (int i = 0; i < 16; i++) { lamp(Math.max(3, t - i * 0.55f), Q3); m.point(Q3[0], Q3[1], Q3[2], (0.55f + 0.05f * len(Q3)) * (1 - i / 16f), alpha(blend(C[1], C[4], i / 15f), on * (1 - i / 16f))); } m.ribbon(SOFT, true, 0, 0.5f);
                star(m, S[0], S[1], S[2], (0.45f + 0.03f * len(S)) * smooth(t / 3), t, 5, C, on, 0, m.some(70, 24), 10);
            }
            float hit = (t - 14.5f) / 12; if (hit > 0 && hit < 1) { float s = SKY * 0.9f; m.sprite(SOFT, true, PX * s, PY * s, PZ * s, 34 * (1 - hit), 0, alpha(C[1], 1 - hit)); mote(m, PX * s, PY * s, PZ * s, 26 * (1 - hit), alpha(WHITE, 1 - hit)); }
            float near = smooth((t - dur + 60) / 52), still = smooth((t - dur + 10) / 4);       // the great star gathers its light, the last breath is still
            if (t > 40) {
                lamp(t, S); float grow = 0.9f + 3.6f * near; star(m, S[0], S[1], S[2], grow * (1 - 0.18f * still), t, 9, C, smooth((t - 40) / 12), -99, m.some(110, 40), 0);
                if (near > 0) for (int i = 0; i < 44; i++) {                                    // light of the whole sky runs into it
                    float q = frac(t / 26 + rnd(i, 61)), a = i * 2.39996f + q * 0.9f, R = 34 * (1 - q) * (1 - q * 0.3f) + grow, ax = -PZ, az = PX, l = (float) Math.sqrt(ax * ax + az * az); ax /= l; az /= l; float bx = -PY * az, by = PX * az - PZ * ax, bz = PY * ax, cx = cos(a) * R, sx = sin(a) * R * 0.75f, x = S[0] + ax * cx + bx * sx, y = S[1] + Math.abs(by) * sx, z = S[2] + az * cx + bz * sx;
                    if (y < 3) continue; tail(m, x, y, z, S[0] - x, S[1] - y, S[2] - z, 5 + 5 * q, 0.5f, alpha(i % 4 == 0 ? ROSE : i % 2 == 0 ? VIOLET : C[2], near * (1 - still) * smooth(q * 4) * (1 - q * q)));
                }
            }
            float ring = smooth((t - 60) / 30); if (ring > 0) {                                 // the place that will be hit: starlight pools on the ground, dust rises out of it
                floor(m, 0, 0.05f, 0, r * 1.25f, t * 0.002f, 832, 704, 192, alpha(C[3], 0.55f + 0.35f * ring * near)); m.sign(SOFT, true, 0, 0.04f, 0, 0, 1, 0, r * 1.3f, 0, alpha(C[4], 0.22f * ring));
                for (int i = 0; i < 60; i++) { float q = frac(t / 44 + rnd(i, 71)), a = i * 2.39996f + 0.5f * q, d = r * (float) Math.sqrt((i + 0.5f) / 60); mote(m, cos(a) * d, q * (5 + 5 * near), sin(a) * d, 0.05f + 0.10f * rnd(i, 72), alpha(i % 3 == 0 ? C[1] : C[3], ring * (1 - still) * smooth(q * 5) * (1 - q))); }
            }
            if (t > dur - FALL) rain(m, t - dur, r, 0);
        }
    
        static void ruin(MagicMesh m, float t, float dur, float r) {
            float end = smooth((t - 46) / 13), left = 1 - end; night(m, 170 + t, 1 - smooth((t - 42) / 15), true);
            if (t < GIANT) {
                lamp(170 + t, S); float s = 4.5f * (1 + 0.18f * smooth(t / GIANT)), q = t / GIANT;
                float bx = PX * 52 - 13f, by = PY * 52, bz = PZ * 52 + 2.5f, l = (float) Math.sqrt(bx * bx + by * by + bz * bz); tail(m, S[0], S[1], S[2], -bx, -by, -bz, 14 + 22 * q, 5.5f, alpha(C[2], q)); tail(m, S[0], S[1], S[2], -bx, -by, -bz, 8 + 18 * q, 9f, alpha(VIOLET, 0.75f * q));
                for (int i = 0; i < 14; i++) { float a = i * 2.39996f + t * 0.12f, R = s * (0.7f + 0.8f * rnd(i, 81)), ox = cos(a) * R, oz = sin(a) * R; tail(m, S[0] + ox, S[1] + s * 0.3f * rnd(i, 82), S[2] + oz, -bx - ox * l * 0.02f, -by, -bz - oz * l * 0.02f, (9 + 16 * rnd(i, 83)) * q, 0.8f, alpha(i % 3 == 0 ? ROSE : C[2], q)); }
                star(m, S[0], S[1], S[2], s, t, 9, C, 1, -99, m.some(150, 60), 16);
                float n = smooth((t - 9) / 11); m.sign(SOFT, true, 13f, 0.06f, -2.5f, 0, 1, 0, 15, 0, alpha(C[2], 0.8f * n)); floor(m, 13f, 0.07f, -2.5f, 13, 0, 320, 512, 512, alpha(C[1], n));
            }
            rain(m, t, r, end);
            for (int w = 0; w < 2; w++) { float q = (t - 10 * w) / 12; if (q > 0 && q < 1) front(m, 0, 0, r * (0.25f + 0.85f * ease(q)), 2.4f, 1 - q, 24, w); }
            if (t >= GIANT) giantHit(m, t - GIANT, r, left);
        }
    
        /** The night: a deep ceiling, small stars, the galaxy, bright stars, constellations. It opens from the place the star struck and folds back to it. */
        private static void night(MagicMesh m, float t, float open, boolean falling) {
            if (open <= 0) return; float reach = open * 4.2f - 0.05f; final int sides = 20, rings = 7;
            for (int o = 0; o < 2; o++) for (int j = 0; j < rings; j++) for (int i = 0; i < sides; i++) {
                boolean seen = false;
                for (int k = 0; k < 4; k++) {
                    int a = i + (k == 1 || k == 2 ? 1 : 0), b = j + (k > 1 ? 1 : 0); float e = 1.5708f - b * 1.62f / rings, g = TAU * a / sides, x = cos(e) * cos(g), y = sin(e), z = cos(e) * sin(g), far = (float) Math.acos(Math.max(-1, Math.min(1, x * PX + y * PY + z * PZ))), in = smooth((reach - far) / 1.0f), rim = in * (1 - in) * 4;
                    Q[k * 5] = x * SKY; Q[k * 5 + 1] = y * SKY; Q[k * 5 + 2] = z * SKY; float low = smooth(1 - y * 2.2f);
                    K[k] = o == 0 ? alpha(blend(blend(NIGHT, NIGHT_LOW, low), C[3], rim * 0.45f), in) : alpha(blend(C[1], VIOLET, low * 0.6f), in * (1 - 0.65f * low)); seen |= in > 0.01f;
                }
                if (!seen) continue;
                if (o == 0) { for (int k = 0; k < 4; k++) Q[k * 5 + 3] = Q[k * 5 + 4] = 0.5f; m.face(SOFT, false, Q, K); }
                else { int u = (i * 3 + j) % 2 * 256, v = (i + j) % 2 * 256; cell(m, 1024 + u, 384 + v, 256, 256, K[0], K[1], K[2], K[3]); }
            }
            float ground = smooth(open * 1.6f); for (int j = 0; j < 4; j++) for (int i = 0; i < sides; i++) {      // the land goes dark with it, most at the far edge
                for (int k = 0; k < 4; k++) { int b = j + (k > 1 ? 1 : 0); float g = TAU * (i + (k == 1 || k == 2 ? 1 : 0)) / sides, R = b == 0 ? 0 : b == 1 ? 14 : b == 2 ? 34 : b == 3 ? 58 : SKY; Q[k * 5] = cos(g) * R; Q[k * 5 + 1] = 0.012f; Q[k * 5 + 2] = sin(g) * R; Q[k * 5 + 3] = Q[k * 5 + 4] = 0.5f; K[k] = alpha(b < 3 ? 0xFF0A1238 : NIGHT_LOW, ground * (b == 0 ? 0.30f : b == 1 ? 0.35f : b == 2 ? 0.55f : b == 3 ? 0.85f : 1)); }
                m.face(SOFT, false, Q, K);
            }
            float in = smooth((open - 0.35f) / 0.5f); if (in <= 0) return;
            for (int o = 0; o < 2; o++) for (int i = 0; i < 20; i++) {                              // the galaxy, over the whole sky; under it a wide glow of violet and rose
                if (o == 1) { arc(i, 0.59f, 0.965f); float k0 = middle(i), k1 = middle(i + 1); int a = alpha(blend(blend(C[3], VIOLET, 0.3f), 0xFFFFC8A8, k0 * k0), in * edge(i) * 0.86f), b = alpha(blend(blend(C[3], VIOLET, 0.3f), 0xFFFFC8A8, k1 * k1), in * edge(i + 1) * 0.86f); cell(m, 1024 + i * 51.2f, 0, 51.2f, 384, a, b, blend(b, alpha(VIOLET, 1), 0.3f), blend(a, alpha(VIOLET, 1), 0.3f)); }
                else { arc(i, 0.62f, 0.975f); Q[3] = Q[8] = 0; Q[13] = Q[18] = 1; Q[4] = Q[9] = Q[14] = Q[19] = 0.5f; for (int k = 0; k < 4; k++) { int e = i + (k == 1 || k == 2 ? 1 : 0); K[k] = alpha(blend(C[3], blend(VIOLET, ROSE, 0.35f), middle(e)), in * edge(e) * 0.24f); } m.face(SOFT, true, Q, K); }
            }
            for (int i = 0; i < 70; i++) {                                                         // bright stars that twinkle
                float e = 0.06f + 1.35f * rnd(i, 91), g = TAU * rnd(i, 92), s = SKY * 0.95f, tw = 0.65f + 0.35f * sin(t * (0.15f + 0.2f * rnd(i, 93)) + i); mote(m, cos(e) * cos(g) * s, sin(e) * s, cos(e) * sin(g) * s, (0.5f + 1.3f * rnd(i, 94) * rnd(i, 95)) * tw, alpha(i % 7 == 0 ? 0xFFFFD9A0 : i % 3 == 0 ? VIOLET : C[2], in));
            }
            float loose = falling ? smooth((t - 170) / 9) : 0;
            for (int c = 0; c < 7 && loose < 1; c++) {                                             // constellations: star after star lights up, a line of light runs on to the next. At the release they let go
                float at = 52 + 13 * c, g = 0.10f + (c % 2 == 0 ? 1 : -1) * 0.47f * ((c + 1) / 2) + 0.1f * rnd(c, 101), e = 0.32f + 0.55f * rnd(c, 102); float px = 0, py = 0, pz = 0;
                for (int i = 0; i < 6; i++) {
                    float on = smooth((t - at - i * 5) / 4); if (on <= 0) break; float G = g + 0.105f * i + 0.05f * (rnd(i + c * 6, 103) - 0.5f), E = e + 0.17f * (rnd(i + c * 6, 104) - 0.5f) + 0.10f * sin(i * 1.7f + c), s = SKY * 0.92f, x = cos(E) * cos(G) * s, y = sin(E) * s - 30 * loose * loose * (1 + rnd(i, 105)), z = cos(E) * sin(G) * s, pop = clamp(1 - (t - at - i * 5) / 9), size = 2.3f + 1.2f * rnd(i + c, 106) + 3 * pop, a = on * (1 - loose);
                    card(m, x, y, z, size, i + t * 0.01f, 512, 0, 512, alpha(C[2], a)); mote(m, x, y, z, size * 0.55f, alpha(WHITE, a)); m.sprite(SOFT, true, x, y, z, size * 1.5f, 0, alpha(C[3], 0.6f * a));
                    if (i > 0) { float q = smooth((t - at - i * 5 + 4) / 6); m.point(px, py, pz, 0.34f, alpha(C[1], a)); m.point(mix(px, x, q), mix(py, y, q), mix(pz, z, q), 0.34f, alpha(C[2], a)); m.ribbon(SOFT, true, 0, 0.5f); }
                    px = x; py = y; pz = z;
                }
            }
        }
        private static final int[] K = new int[4];
        private static final float[] Q3 = new float[3];
        private static float len(float[] p) { return (float) Math.sqrt(p[0] * p[0] + p[1] * p[1] + p[2] * p[2]); }
        private static float edge(int i) { return smooth(i / 2.5f) * smooth((20 - i) / 2.5f); }
        private static float middle(int i) { float f = (i - 9.5f) / 6; return (float) Math.exp(-f * f); }
        /** One piece of the galaxy's arc in Q; half = half its width in radians. */
        private static void arc(int i, float half, float far) {
            for (int k = 0; k < 4; k++) { float a = (i + (k == 1 || k == 2 ? 1 : 0)) / 20f * 3.1416f, w = (k > 1 ? -1 : 1) * half, c = cos(w), s = sin(w), x = cos(a) * c, y = sin(a) * c, R = SKY * far; Q[k * 5] = (UX * x + VX * y + NX * s) * R; Q[k * 5 + 1] = (VY * y + NY * s) * R; Q[k * 5 + 2] = (UZ * x + VZ * y + NZ * s) * R; }
        }
    
        /** A falling star's tail: head at x,y,z, moving along d. One face, turned to the eye. */
        static void tail(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float l, float w, int argb) {
            if (argb >>> 24 < 3) return; float n = -1 / ((float) Math.sqrt(dx * dx + dy * dy + dz * dz) + 1e-5f); dx *= n; dy *= n; dz *= n; float vx = m.eye(0) - x, vy = m.eye(1) - y, vz = m.eye(2) - z, sx = dy * vz - dz * vy, sy = dz * vx - dx * vz, sz = dx * vy - dy * vx, s = w / ((float) Math.sqrt(sx * sx + sy * sy + sz * sz) + 1e-5f); sx *= s; sy *= s; sz *= s;
            Q[0] = x - sx; Q[1] = y - sy; Q[2] = z - sz; Q[5] = x + dx * l - sx; Q[6] = y + dy * l - sy; Q[7] = z + dz * l - sz; Q[10] = x + dx * l + sx; Q[11] = y + dy * l + sy; Q[12] = z + dz * l + sz; Q[15] = x + sx; Q[16] = y + sy; Q[17] = z + sz; cell(m, 1024, 896, 1024, 128, argb, argb, argb, argb);
        }
    
        /** t from the release (below 0: the first are already on their way). */
        private static void rain(MagicMesh m, float t, float r, float end) {
            int n = m.some(330, 90);
            for (int i = 0; i < n; i++) {
                float strike = i % 5 == 0 ? 1.6f * rnd(i, 111) : i % 5 == 1 ? 9.2f + 1.8f * rnd(i, 111) : 1 + 25 * rnd(i, 111), T = t - strike; if (T < -FALL || T > 11) continue;
                boolean big = i % 9 == 0; float a = i * 2.39996f, d = 3.2f + (r * 1.02f - 3.2f) * (float) Math.sqrt(rnd(i, 112)), x = cos(a) * d, z = sin(a) * d, s = big ? 0.75f + 0.45f * rnd(i, 113) : 0.24f + 0.26f * rnd(i, 113); int c = i % 8 == 0 ? ROSE : i % 4 == 0 ? VIOLET : C[2];
                if (T < 0) { float h = -T * 7.2f, X = x + h * 0.40f, Z = z - h * 0.12f, near = smooth((T + FALL) / 2); tail(m, X, h, Z, -0.40f, -1, 0.12f, big ? 24 : 13, s * 1.15f, alpha(c, near)); mote(m, X, h, Z, s * 1.6f, alpha(C[1], near)); if (big) { card(m, X, h, Z, s * 2.6f, t * 0.2f, 0, 0, 512, alpha(C[2], near)); m.sprite(SOFT, true, X, h, Z, s * 5, 0, alpha(C[3], 0.7f * near)); } continue; }
                float q = T / 11, o = 1 - q;                                                       // flash, a ring of light, the ground glows after
                floor(m, x, 0.06f + 0.0004f * i, z, s * (big ? 5.5f : 4.5f) * (0.5f + 0.5f * ease(T / 3)), i, 320, 512, 512, alpha(c, o));
                if (T < 7) floor(m, x, 0.08f, z, s * (1.5f + 7 * ease(T / 7)), i, 832, 704, 192, alpha(C[1], 1 - T / 7));
                if (T < 4) { mote(m, x, 0.3f, z, s * 4.5f * (1 - T / 4), alpha(WHITE, 1)); m.sprite(SOFT, true, x, 0.4f, z, s * 7 * (1 - T / 4), 0, alpha(c, 0.9f)); }
                if (T < 8) for (int j = 0; j < (big ? 6 : 2); j++) { float g = TAU * rnd(i * 7 + j, 114), up = 1.1f + rnd(i + j, 115), l = s * (4 + 4 * rnd(i + j, 116)) * ease(T / 2.5f), f = T * s * 0.55f; l *= 1 - T / 8; tail(m, x + cos(g) * (f + 0.62f * l), 0.1f + up * (f + 0.5f * l) - 0.02f * T * T, z + sin(g) * (f + 0.62f * l), cos(g) * 0.62f, up * 0.5f, sin(g) * 0.62f, l, s * 0.34f, alpha(c, 1 - T / 8)); }
            }
            for (int i = 0; i < 8; i++) {                                                          // eight that break the ground: a hollow, clods thrown out, light in the cracks
                float strike = i < 4 ? 0 : 10, a = 0.55f + TAU * (i * 3 % 8) / 8 + 0.3f * rnd(i, 121), d = r * (0.50f + 0.36f * rnd(i, 122)), x = cos(a) * d, z = sin(a) * d, s = 1.5f + 0.9f * rnd(i, 123), T = t - strike;
                if (T < 0) { if (T > -FALL) { float h = -T * 7.2f; star(m, x + h * 0.4f, h, z - h * 0.12f, s * 0.62f, t, i, C, smooth((T + FALL) / 2), -99, m.some(36, 16), 0); tail(m, x + h * 0.4f, h, z - h * 0.12f, -0.40f, -1, 0.12f, 30, s * 0.9f, C[2]); } continue; }
                crater(m, x, z, s, T, end, i * 40, 9, 5);
            }
        }
    
        /** Broken ground: dark hollow, glowing cracks, a wall of tilted clods, clods in the air. */
        static void crater(MagicMesh m, float x, float z, float s, float T, float end, int seed, int wall, int flying) {
            float open = ease(T / 2), hot = Math.max((float) Math.exp(-T * 0.05f), 0.25f) * (1 - end), left = 1 - end;
            m.sign(SOFT, false, x, low + 0.021f, z, 0, 1, 0, s * 1.9f * open, 0, alpha(0xFF0B0A14, 0.92f * left)); m.sign(SOFT, true, x, low + 0.03f, z, 0, 1, 0, s * 3.2f, 0, alpha(C[3], 0.55f * hot)); floor(m, x, low + 0.045f, z, s * 2.6f * open, seed, 1536, 384, 512, alpha(blend(C[3], C[1], hot), hot)); m.sign(SOFT, true, x, low + 0.05f, z, 0, 1, 0, s * 0.9f, 0, alpha(C[1], hot));
            for (int j = 0; j < wall; j++) { float g = TAU * (j + 0.6f * rnd(j + seed, 131)) / wall, R = s * (1.0f + 0.26f * rnd(j + seed, 132)) * open, b = Math.min(s, 2.1f) * (0.16f + 0.20f * rnd(j + seed, 133)) * (1 - 0.95f * end); clod(m, x + cos(g) * R, low + b * 0.35f * open - 0.5f * end, z + sin(g) * R, b, g, 0.55f + 0.5f * rnd(j + seed, 134), j + seed, hot * 0.8f, x, low + 0.2f, z); }
            for (int j = 0; j < flying; j++) { float g = TAU * rnd(j + seed, 135), v = Math.min(s, 3.2f) * (0.10f + 0.10f * rnd(j + seed, 136)), up = 0.42f + 0.34f * rnd(j + seed, 137) + 0.03f * Math.min(s, 6), y = 0.3f + up * clamp(0.62f + 0.07f * s) * T - 0.038f * T * T; if (y < 0) continue; clod(m, x + cos(g) * v * T, low + y, z + sin(g) * v * T, (1 - end) * Math.min(s, 3) * (0.09f + 0.13f * rnd(j + seed, 138)), g + T * 0.21f, T * (0.2f + 0.2f * rnd(j + seed, 139)), j + seed + 3, (float) Math.exp(-T * 0.13f), x, low + 0.2f, z); }
        }
        private static void giantHit(MagicMesh m, float T, float r, float left) {
            float x = 13f, z = -2.5f, end = 1 - left, q = clamp(T / 26);
            crater(m, x, z, 5.6f, T, end, 900, 44, 34);
            for (int w = 0; w < 3; w++) { float o = (T - w * 2.2f) / (13 + 3 * w); if (o <= 0 || o >= 1) continue; floor(m, x, 0.10f + 0.02f * w, z, 6 + (30 - 6 * w) * ease(o), w, 832, 704, 192, alpha(w == 1 ? VIOLET : C[1], 1 - o)); }
            if (T < 20) front(m, x, z, 5 + 24 * ease(T / 20), 5.5f, 1 - T / 20, 30, 7);
            if (T < 24) {                                                                          // a pillar of light up to the sky, thin at the end
                float k = 1 - smooth((T - 3) / 21), W = 5.2f * k * ease(T / 1.2f);
                for (int o = 0; o < 3; o++) { float w = W * (o == 0 ? 1.9f : o == 1 ? 0.95f : 0.4f); m.point(x, 0, z, w * 1.5f, alpha(o == 0 ? C[4] : o == 1 ? C[2] : WHITE, k * (o == 0 ? 0.6f : 0.9f))); m.point(x, 9, z, w, alpha(o == 0 ? C[4] : o == 1 ? C[2] : WHITE, k * (o == 0 ? 0.55f : 0.85f))); m.point(x, 60, z, w * 0.6f, alpha(o == 0 ? VIOLET : C[3], 0)); m.ribbon(SOFT, true, 0, 0.5f); }
                for (int i = 0; i < 40; i++) { float g = i * 2.39996f, R = 2 + 5 * rnd(i, 141) + T * 0.35f, h = frac(rnd(i, 142) + T * 0.05f) * 22; needle(m, x + cos(g) * R, h, z + sin(g) * R, 0, 1, 0, 2 + 4 * rnd(i, 143), 0.10f, alpha(C[1], k), alpha(C[3], k)); }
                m.sprite(SOFT, true, x, 2, z, 15 * k, 0, alpha(C[1], k)); mote(m, x, 1.5f, z, 7 * k, alpha(WHITE, k));
            }
            for (int i = 0; i < 90; i++) { float g = i * 2.39996f, R = 3 + 17 * (float) Math.sqrt(rnd(i, 151)) * ease(T / 9), y = (2 + 11 * rnd(i, 152)) * ease(T / 8) - 0.006f * T * T; if (y < 0.05f) y = 0.05f; mote(m, x + cos(g + T * 0.01f) * R, y, z + sin(g + T * 0.01f) * R, 0.07f + 0.13f * rnd(i, 153), alpha(i % 5 == 0 ? ROSE : i % 2 == 0 ? C[1] : C[3], left * (0.6f + 0.4f * sin(T * 0.5f + i)))); }
        }
        /** The wave of dust and light that runs outward over the ground. */
        static void front(MagicMesh m, float x, float z, float R, float h, float k, int n, int seed) {
            for (int i = 0; i < n; i++) { float a = TAU * (i + 0.5f * rnd(i, 161 + seed)) / n, s = h * (0.6f + 0.6f * rnd(i, 162 + seed)); m.sprite(SMOKE, false, x + cos(a) * R, low + s * 0.45f, z + sin(a) * R, s, i + k * 2, alpha(blend(0xFF3A3F66, C[3], 0.25f + 0.4f * k), 0.75f * k)); m.sprite(SOFT, true, x + cos(a) * (R - s * 0.5f), low + 0.35f, z + sin(a) * (R - s * 0.5f), s * 0.9f, 0, alpha(C[2], 0.5f * k * k)); }
        }
        private static final float[] A = new float[9];
        /** One clod of grass and earth, turned by yaw and roll, lit from lx,ly,lz. Three faces at most. */
        static void clod(MagicMesh m, float x, float y, float z, float half, float yaw, float roll, int seed, float hot, float lx, float ly, float lz) {
            if (half < 0.02f) return; float cy = cos(yaw), sy = sin(yaw), cr = cos(roll), sr = sin(roll);
            A[0] = cy * cr; A[1] = sr; A[2] = sy * cr; A[3] = -cy * sr; A[4] = cr; A[5] = -sy * sr; A[6] = -sy; A[7] = 0; A[8] = cy; float ex = m.eye(0) - x, ey = m.eye(1) - y, ez = m.eye(2) - z, dx = lx - x, dy = ly - y, dz = lz - z, dl = (float) Math.sqrt(dx * dx + dy * dy + dz * dz) + 0.01f;
            for (int f = 0; f < 3; f++) {
                float nx = A[f * 3], ny = A[f * 3 + 1], nz = A[f * 3 + 2]; int u = (f + 1) % 3 * 3, v = (f + 2) % 3 * 3; if (f == 1) { u = 0; v = 6; } float s = nx * ex + ny * ey + nz * ez > 0 ? half : -half; if (f == 2) { int w = u; u = 0; v = 3; } if (f == 0) { u = 6; v = 3; }
                for (int k = 0; k < 4; k++) { float a = k == 1 || k == 2 ? half : -half, b = k > 1 ? -half : half; Q[k * 5] = x + nx * s + A[u] * a + A[v] * b; Q[k * 5 + 1] = y + ny * s + A[u + 1] * a + A[v + 1] * b; Q[k * 5 + 2] = z + nz * s + A[u + 2] * a + A[v + 2] * b; }
                int tile = f == 1 ? (s > 0 ? 0 : 2) : seed % 4 == 3 ? 3 : 1; float U = (tile + 0.02f) / 4, W = 0.96f / 4; Q[3] = Q[18] = U; Q[8] = Q[13] = U + W; Q[4] = Q[9] = 0.005f; Q[14] = Q[19] = 0.245f;
                float side = s > 0 ? 1 : -1, lit = Math.max(0, (nx * dx + ny * dy + nz * dz) * side / dl), base = 0.34f + 0.22f * Math.max(0, ny * side) + 0.05f * f, L = hot * (0.25f + 1.3f * lit); int c = 0xFF000000 | (int) Math.min(255, 255 * (base * 0.85f + L * 0.62f)) << 16 | (int) Math.min(255, 255 * (base * 0.92f + L * 0.90f)) << 8 | (int) Math.min(255, 255 * (base * 1.25f + L * 1.15f)); K[0] = K[1] = K[2] = K[3] = c; m.face(picture("magic_kit_star"), false, Q, K);
            }
        }
    }

    /** The plain pages of Star Magic, white and gold on night blue. Timing as before: shot 1.8 and comet 1.4 blocks a tick, starfall waves at 1, 15, 30, 45, meteors at 16 + 6 k. */
    static final class StarPlain {
        private static final int[] G = GOLD;
        private static final int AMBER = 0xFFFFA020, EMBER = 0xFFFF6A18, BLUE = 0xFF4058E0, VIOLET = 0xFF8A4CFF, ROSE = 0xFFFF6FC8, NIGHT = 0xFF070B26;
    
        /** Threads of light that wind round a straight way behind x. */
        private static void threads(MagicMesh m, float x, float back, float r, float t, int n, float k) {
            for (int o = 0; o < n; o++) { float open = 0.5f + rnd(o, 201), tw = (o % 2 == 0 ? 0.55f : -0.45f), l = back * (0.5f + 0.5f * rnd(o, 202)); for (int i = 0; i <= 8; i++) { float f = i / 8f, X = Math.max(0.5f, x - l * f), a = o * 2.4f + X * tw, R = r * (0.25f + open * f); m.point(X, sin(a) * R, cos(a) * R, r * 0.055f * (1 - 0.7f * f), alpha(o % 3 == 0 ? 0xFFFFE27A : AMBER, k * (1 - f))); } m.ribbon(SOFT, true, 0, 0.5f); }
        }
        /** The way of a star along +x: two tails, threads, dust that stays and sinks. */
        private static void way(MagicMesh m, float x, float r, float back, float t, float speed, float end, int dust, float k) {
            tail(m, x, 0, 0, 1, 0, 0, Math.min(back, x), r * 1.9f, alpha(BLUE, 0.9f * k)); tail(m, x, 0, 0, 1, 0, 0, Math.min(back * 0.8f, x), r * 1.05f, alpha(AMBER, k));
            for (int i = 0; i < dust; i++) { float at = 1 + (end - 1) * (i + rnd(i, 211)) / dust, T = t - at / speed; if (T < 0 || T > 13) continue; float o = 1 - T / 13, a = i * 2.4f, R = r * (0.4f + 0.10f * T); mote(m, at, sin(a) * R - 0.004f * T * T, cos(a) * R, (0.05f + 0.10f * rnd(i, 212)) * (0.6f + r), alpha(i % 3 == 0 ? G[1] : AMBER, o)); }
        }
        /** The flash with which something leaves or strikes: rays round an axis x (side true) or straight up. */
        private static void flare(MagicMesh m, float x, float y, float z, float s, float T, float dur, int n, int seed) {
            float o = 1 - clamp(T / dur); if (o <= 0) return; m.sprite(SOFT, true, x, y, z, s * 2.6f * o, 0, alpha(AMBER, 0.9f)); mote(m, x, y, z, s * 1.5f * o, WHITE); card(m, x, y, z, s * 2.1f * (0.6f + 0.4f * ease(T / 2)), seed, 512, 0, 512, alpha(G[2], o));
            for (int i = 0; i < n; i++) { float h = 2 * rnd(i, seed) - 1, q = (float) Math.sqrt(1 - h * h), a = i * 2.39996f, l = s * (0.9f + 1.5f * rnd(i, seed + 1)), R = s * 1.7f * ease(T / dur); l *= o; tail(m, x + cos(a) * q * (R + l), y + h * (R + l), z + sin(a) * q * (R + l), cos(a) * q, h, sin(a) * q, l, s * 0.13f, alpha(i % 4 == 0 ? VIOLET : i % 2 == 0 ? AMBER : G[2], o)); }
        }
        /** A star strikes the ground at height low: flash, rings, pillar, broken earth, dust. s = size of the hollow. */
        static void bang(MagicMesh m, float x, float low, float z, float s, float T, float end, int seed, int wall, int flying, int front) {
            if (T < 0) return; StarRain.low = low; StarRain.C = G; crater(m, x, z, s, T, end, seed, wall, flying);
            if (T < 9) { floor(m, x, low + 0.09f, z, s * (1 + 3.6f * ease(T / 9)), seed, 832, 704, 192, alpha(G[1], 1 - T / 9)); floor(m, x, low + 0.10f, z, s * (0.6f + 2.4f * ease(T / 9)), seed + 1, 832, 704, 192, alpha(VIOLET, 1 - T / 9)); }
            if (T < 10 && front > 0) front(m, x, z, s * (0.8f + 1.9f * ease(T / 10)), s * 0.55f, 1 - T / 10, front, seed);
            if (T < 9) { float k = 1 - smooth((T - 1) / 8), w = s * 0.55f * k; for (int o = 0; o < 3; o++) { int c = o == 0 ? BLUE : o == 1 ? AMBER : WHITE; float W = w * (o == 0 ? 1.8f : o == 1 ? 0.9f : 0.36f); m.point(x, low, z, W * 1.4f, alpha(c, 0.85f * k)); m.point(x, low + s * 2.2f, z, W, alpha(c, 0.7f * k)); m.point(x, low + s * 7, z, W * 0.4f, alpha(c, 0)); m.ribbon(SOFT, true, 0, 0.5f); } }
            flare(m, x, low + 0.4f, z, s * 0.9f, T, 6, 22, seed + 9);
            for (int i = 0; i < 16; i++) { float a = TAU * rnd(i, seed + 3), v = s * (0.08f + 0.14f * rnd(i, seed + 4)), y = low + 0.1f + (0.28f + 0.35f * rnd(i, seed + 5)) * T - 0.022f * T * T; if (y > low) mote(m, x + cos(a) * v * T, y, z + sin(a) * v * T, 0.06f + 0.09f * rnd(i, seed + 6), alpha(i % 3 == 0 ? G[1] : AMBER, 1 - clamp(T / 20))); }
            StarRain.low = 0; StarRain.C = YUNO;
        }
        /** A piece of the night sky that opens over the place: dark depth, stars in three layers, a slow whirl of light at its rim. */
        private static void window(MagicMesh m, float x, float y, float z, float r, float t, float open) {
            if (open <= 0) return; r *= open; m.sign(SOFT, false, x, y + 0.9f, z, 0, 1, 0, r * 1.75f, 0, alpha(NIGHT, open)); m.sign(SOFT, false, x, y + 0.8f, z, 0, 1, 0, r * 1.45f, 0, alpha(NIGHT, open)); m.sign(SOFT, true, x, y + 0.7f, z, 0, 1, 0, r * 1.5f, 0, alpha(BLUE, 0.35f * open));
            m.sign(GALAXY, true, x, y + 0.6f, z, 0, 1, 0, r * 1.25f, t * 0.012f, alpha(blend(VIOLET, AMBER, 0.35f), 0.75f * open)); m.sign(GALAXY, true, x, y + 0.1f, z, 0, 1, 0, r * 0.8f, 2 + t * 0.02f, alpha(G[2], 0.6f * open));
            for (int i = 0; i < 60; i++) { float a = i * 2.39996f + t * (0.012f + 0.01f * rnd(i, 221)), d = r * 1.05f * (float) Math.sqrt((i + 0.5f) / 60); mote(m, x + cos(a) * d, y + 0.8f * rnd(i, 222) - 0.2f, z + sin(a) * d, 0.06f + 0.16f * rnd(i, 223) * rnd(i, 224) * 3 * (0.7f + 0.3f * sin(t * 0.4f + i)), alpha(i % 4 == 0 ? G[1] : i % 4 == 1 ? VIOLET : G[2], open)); }
        }
    
        /** 1 for everybody else; for the caster's own eye it grows from nearly nothing while the thing is still close: nothing may blind him at the start. */
        static float own(MagicMesh m, float x) { return m.eye(0) * m.eye(0) + m.eye(1) * m.eye(1) + m.eye(2) * m.eye(2) < 2 ? clamp((x - 2.2f) / 5) : 1; }
    
        // ------------------------------------------------------------------ Star Shot: three small stars; hits where they arrive
        static void shot(MagicMesh m, float t, float len) {
            float x = Math.min(len, 1.3f + 1.8f * t), end = (len - 0.7f) / 1.8f, k = 1 - clamp((t - end) / 3), r = 0.34f * smooth((t + 0.6f) / 2), own = own(m, x);
            if (own == 1) flare(m, 1.6f, 0, 0, 0.22f, t, 4, 8, 231); r *= 0.35f + 0.65f * own; way(m, x, 0.40f, 5.5f * own, t, 1.8f, len, 16, k * own); threads(m, x, 4.2f * own, 0.5f, t, 5, k * own);
            if (t < end) { star(m, x, 0, 0, r * 1.15f, t, 3, G, 0.35f + 0.65f * own, -1.5f, m.some(54, 20), 5); shine(m, x, 0, 0, r, -1.5f, G, 0.9f * own, t); }
        }
        private static float hitAt = -1; private static int hitNo;
        static void shotHit(MagicMesh m, float t) {
            hitNo = t != hitAt ? 0 : (hitNo + 1) % 3; hitAt = t; int no = hitNo * 11;                                      // the three of one volley break apart each in its own way
            flare(m, -0.3f, 0, 0, no == 11 ? 1.15f : 0.85f, t, 8, 26, 241 + no);
            m.sign(SOFT, true, 0, -0.96f, 0, 0, 1, 0, 2.6f, 0, alpha(AMBER, 0.6f * (1 - clamp(t / 12)))); StarRain.C = G; StarRain.low = -1; crater(m, 0.2f, 0, no == 11 ? 1.0f : 0.7f, t, smooth((t - 13) / 6), 300 + no, 7, 4); StarRain.low = 0; StarRain.C = YUNO;
            for (int i = 0; i < 24; i++) { float a = i * 2.39996f, v = 0.05f + 0.13f * rnd(i, 242), y = 0.3f * rnd(i, 243) + (0.05f + 0.16f * rnd(i, 244)) * t - 0.013f * t * t; if (y > -1) mote(m, -0.3f + cos(a) * v * t, y, sin(a) * v * t, 0.05f + 0.07f * rnd(i, 245), alpha(i % 3 == 0 ? G[1] : AMBER, 1 - clamp(t / 18))); }
        }
    
        // ------------------------------------------------------------------ Comet: one heavy star that ploughs the ground below its way
        static void comet(MagicMesh m, float t, float dur, float len) {
            float x = Math.min(len, 1.4f + 1.4f * t), end = (len - 0.5f) / 1.4f, k = 1 - clamp((t - end) / 5), r = 0.95f * (0.25f + 0.75f * smooth(t / 4));
            boolean mine = m.eye(0) * m.eye(0) + m.eye(1) * m.eye(1) + m.eye(2) * m.eye(2) < 2; float own = own(m, x); r *= 0.35f + 0.65f * own; if (!mine) flare(m, 1.6f, 0, 0, 0.9f, t, 6, 18, 251); if (t < 7 && !mine) card(m, 1.6f, 0, 0, 0.6f + 2.4f * ease(t / 7), 0, 832, 704, 192, alpha(G[2], 1 - t / 7));
            way(m, x, 1.35f, 13 * own + 0.1f, t, 1.4f, len, 46, k * own); tail(m, x, 0.15f, 0.1f, 1, 0, 0, Math.min(10, x) * own + 0.1f, 0.75f, alpha(ROSE, 0.7f * k * own)); threads(m, x, 10 * own, 1.15f, t, 12, k * own);
            for (int i = 0; i < 11; i++) {                                                          // the furrow: earth folds up left and right as it passes
                float at = 2 + i * (len - 3.2f) / 10.5f, T = t - at / 1.4f; if (T < 0) continue; float up = ease(T / 2.5f), gone = smooth((t - dur + 9) / 8), hot = (float) Math.exp(-T * 0.13f) * (1 - gone);
                m.sign(SOFT, false, at, -1.485f, 0, 0, 1, 0, 0.95f * up, 0, alpha(0xFF0B0A14, 0.8f * (1 - gone))); m.sign(SOFT, true, at, -1.47f, 0, 0, 1, 0, 1.5f, 0, alpha(AMBER, hot));
                for (int s = -1; s < 2; s += 2) { float b = (0.20f + 0.16f * rnd(i * 2 + s, 252)) * (1 - 0.95f * gone); clod(m, at + 0.3f * rnd(i + s, 253), -1.5f + b * 0.4f * up - 0.4f * gone, s * (0.62f + 0.25f * rnd(i * 2 + s, 254)) * up, b, 1.57f * s + 0.5f * rnd(i, 255), 0.7f + 0.4f * rnd(i + s, 256), i * 2 + s + 1, hot, at, 0, 0); }
            }
            if (t < end) { star(m, x, 0, 0, r, t, 7, G, 0.35f + 0.65f * own, -1.5f, m.some(150, 50), own < 1 ? 0 : 18); shine(m, x, 0, 0, r, -1.5f, G, own, t); }
        }
        static void cometHit(MagicMesh m, float t, float dur) { bang(m, 0, -1, 0, 2.5f, t, smooth((t - dur + 7) / 7), 400, 20, 18, 16); }
    
        // ------------------------------------------------------------------ Starfall: a window of night over the field, four waves of falling stars
        static void starfall(MagicMesh m, float t, float dur, float r) {
            float end = smooth((t - dur + 12) / 11), on = smooth((t + 1.5f) / 6) * (1 - end); window(m, -2.8f, 8.6f, -1.2f, r * 1.3f, t, on);
            floor(m, 0, 0.05f, 0, r * 1.25f, t * 0.01f, 832, 704, 192, alpha(G[3], 0.75f * on)); m.sign(SOFT, true, 0, 0.04f, 0, 0, 1, 0, r * 1.3f, 0, alpha(BLUE, 0.35f * on));
            for (int w = 0; w < 4; w++) for (int i = 0; i < 15; i++) {
                int s = w * 15 + i; boolean big = i == 0; float strike = (w == 0 ? 1 : w * 15) + (big ? 0 : 5.5f * rnd(s, 261)), T = t - strike, way = Math.min(5.5f, strike + 1.5f), a = i * 2.39996f + w * 0.9f, d = big ? r * 0.25f * w / 3 : r * 0.95f * (float) Math.sqrt((i + rnd(s, 262)) / 15.5f), x = cos(a) * d, z = sin(a) * d, S = big ? 0.55f : 0.24f + 0.13f * rnd(s, 263); if (T < -way || T > 14) continue; int c = i % 6 == 5 ? VIOLET : i % 4 == 3 ? ROSE : AMBER;
                if (T < 0) { float h = -T / 5.5f * 9, X = x - h * 0.31f, Z = z - h * 0.13f; tail(m, X, h, Z, 0.31f, -1, 0.13f, big ? 9 : 6, S * 1.6f, alpha(BLUE, 0.9f)); tail(m, X, h, Z, 0.31f, -1, 0.13f, big ? 8 : 5, S * 0.95f, c); star(m, X, h, Z, S, t, s, G, 1, -99, big ? m.some(60, 24) : m.some(16, 8), 0); continue; }
                if (big) { bang(m, x, 0, z, 1.05f, T, smooth((T - 9) / 5), 500 + w * 30, 9, 7, 0); continue; }
                float o = 1 - T / 14; floor(m, x, 0.06f + 0.0005f * s, z, S * 5 * (0.5f + 0.5f * ease(T / 3)), i, 320, 512, 512, alpha(c, o)); if (T < 7) floor(m, x, 0.08f, z, S * (1 + 6 * ease(T / 7)), i, 832, 704, 192, alpha(G[1], 1 - T / 7));
                flare(m, x, 0.3f, z, S * 1.1f, T, 5, 7, 600 + s); if (T < 13) for (int j = 0; j < 2; j++) { float g = TAU * rnd(s * 2 + j, 264), y = (0.32f + 0.2f * rnd(s + j, 265)) * T - 0.034f * T * T; if (y > 0) clod(m, x + cos(g) * 0.11f * T, y, z + sin(g) * 0.11f * T, 0.11f, g + T * 0.3f, T * 0.3f, s + j, (float) Math.exp(-T * 0.2f), x, 0.2f, z); }
            }
        }
    
        // ------------------------------------------------------------------ Meteor Swarm: six burning rocks, each with a star in its heart
        static void meteorAt(int k, float r, float[] o) { float ring = 2.8f * (0.35f + 0.65f * k / 6) * r / 2.6f, a = k * 2.4f; o[0] = cos(a) * ring; o[1] = sin(a) * ring; }
        private static final float[] at = new float[2];
        static void swarm(MagicMesh m, float t, float dur, float r) {
            float end = smooth((t - dur + 9) / 8), on = smooth((t + 1) / 9) * (1 - smooth((t - 48) / 12)); window(m, -5.4f, 13.4f, 0.7f, 6.5f, t, on);
            for (int k = 0; k < 6; k++) {
                meteorAt(k, r, at); float x = at[0], z = at[1], T = t - 16 - 6 * k, S = r * (k == 5 ? 0.42f : 0.29f + 0.05f * rnd(k, 271)); if (T < -16) continue;
                if (T >= 0) { bang(m, x, 0, z, r * (k == 5 ? 0.85f : 0.62f), T, end, 700 + k * 20, 11, 7, T < 10 ? 9 : 0); continue; }
                float f = -T / 16, H = 14 * f * (0.45f + 0.55f * f), X = x - H * 0.40f, Z = z + H * 0.05f, big = smooth((1 - f) * 5), Y = H + S * 0.4f, vx = 0.40f, vz = -0.05f;
                m.sign(SOFT, true, x, 0.05f, z, 0, 1, 0, r * 0.95f, 0, alpha(EMBER, 0.75f * (1 - f))); floor(m, x, 0.06f, z, r * 1.1f * (1.4f - 0.4f * (1 - f)), t * 0.05f, 832, 704, 192, alpha(AMBER, 0.9f * (1 - f)));
                float bx = X - 0.40f * S, by = Y + S, bz = Z; m.sprite(SOFT, true, X, Y, Z, S * 4.2f * big, 0, alpha(EMBER, 0.8f)); tail(m, X, Y, Z, vx, -1, vz, 14 * big, S * 2.5f, alpha(VIOLET, 0.8f)); tail(m, X, Y - S * 0.3f, Z, vx, -1, vz, 12 * big, S * 1.9f, EMBER); tail(m, X, Y - S * 0.4f, Z, vx, -1, vz, 9 * big, S * 1.25f, G[3]);
                for (int j = 0; j < 7; j++) { float a = j * 2.4f + t * 0.3f, R = S * 1.0f; tail(m, X + cos(a) * R, Y + 0.2f * S * sin(a * 2), Z + sin(a) * R, vx, -1, vz, (4 + 6 * rnd(j + k, 272)) * big, S * 0.45f, alpha(j % 3 == 0 ? ROSE : AMBER, 0.9f)); }
                for (int j = 0; j < 5; j++) { float a = j * 2.4f + k, R = j == 0 ? 0 : S * 0.55f, sp = t * 0.16f; clod(m, X + cos(a + sp) * R, Y + S * 0.35f * (j % 3 - 1) * (j == 0 ? 0 : 1), Z + sin(a + sp) * R, S * (j == 0 ? 0.85f : 0.5f) * big, sp + j, sp * 0.7f + j, 3, 0.55f, X + vx * 4, Y - 5, Z); }
                mote(m, X + vx * S, Y - S * 0.95f, Z, S * 1.5f * big, alpha(G[1], 0.9f)); card(m, X + vx * S, Y - S * 0.9f, Z, S * 2.6f * big, t * 0.1f, 512, 0, 512, alpha(G[2], 0.9f));
                for (int j = 0; j < 9; j++) { float q = frac(t * 0.09f + rnd(j + k * 9, 273)), g = TAU * rnd(j + k * 9, 274); mote(m, X - vx * 9 * q + cos(g) * S * (0.6f + q), Y + 9 * q, Z + sin(g) * S * (0.6f + q), 0.09f + 0.10f * rnd(j, 275), alpha(j % 2 == 0 ? AMBER : EMBER, (1 - q) * big)); }
            }
        }
    
        // ------------------------------------------------------------------ Supernova: hits at once. The star dies: flash, shell of light, the glowing cloud that stays
        static void nova(MagicMesh m, float t, float dur, float r) {
            float end = smooth((t - dur + 8) / 8), y = 1.2f, go = ease(t / 8), R = r * (0.12f + 0.95f * go), k = 1 - smooth((t - 3) / 9);
            StarRain.C = G; crater(m, 0, 0, r * 0.55f, t, end, 1000, 0, 0);
            for (int j = 0; j < 40; j++) { float g = TAU * (j + 0.7f * rnd(j, 297)) / 40, d = r * (0.50f + 0.12f * rnd(j, 298)) * ease(t / 2), b = (0.17f + 0.17f * rnd(j, 299)) * (1 - 0.95f * end); clod(m, cos(g) * d, b * 0.4f - 0.4f * end, sin(g) * d, b, g, 0.6f + 0.5f * rnd(j, 300), j, (float) Math.exp(-t * 0.08f), 0, 1, 0); }
            for (int j = 0; j < 26; j++) { float g = TAU * (j + rnd(j, 281)) / 26, v = 0.30f + 0.30f * rnd(j, 282), Y = 0.4f + (0.30f + 0.34f * rnd(j, 283)) * t - 0.034f * t * t; if (Y > 0) clod(m, cos(g) * (3.2f + v * t), Y, sin(g) * (3.2f + v * t), 0.14f + 0.22f * rnd(j, 284), g + t * 0.2f, t * (0.2f + 0.2f * rnd(j, 285)), j, (float) Math.exp(-t * 0.09f), 0, 1.2f, 0); }
            if (t < 12) front(m, 0, 0, r * (0.25f + 0.9f * ease(t / 12)), 2.3f, 1 - t / 12, 26, 9); StarRain.C = YUNO;
            for (int w = 0; w < 3; w++) { float o = (t - 1.6f * w) / (10 + 2 * w); if (o > 0 && o < 1) floor(m, 0, 0.09f + 0.01f * w, 0, r * (0.3f + (1.15f - 0.2f * w) * ease(o)), w, 832, 704, 192, alpha(w == 1 ? VIOLET : w == 2 ? EMBER : G[1], 1 - o)); }
            if (k > 0) {
                m.sprite(SOFT, true, 0, y, 0, r * 1.5f * k, 0, alpha(AMBER, k)); m.sprite(SOFT, true, 0, y, 0, r * 0.8f * k, 0, alpha(WHITE, k)); card(m, 0, y, 0, R * 1.5f, 0.3f, 0, 0, 512, alpha(G[2], k)); card(m, 0, y, 0, R * 2.0f, t * 0.02f, 512, 0, 512, alpha(G[1], k));
                for (int i = 0, n = m.some(260, 80); i < n; i++) { float h = 1 - 1.75f * (i + 0.5f) / n, q = (float) Math.sqrt(Math.max(0, 1 - h * h)), a = i * 2.39996f, s = R * (0.55f + 0.5f * rnd(i, 286)), l = r * (0.25f + 0.40f * rnd(i, 287)) * k; if (y + h * s < 0) continue; s += l; tail(m, cos(a) * q * s, y + h * s, sin(a) * q * s, cos(a) * q, h, sin(a) * q, l, 0.13f + 0.12f * rnd(i, 288), alpha(i % 5 == 0 ? VIOLET : i % 3 == 0 ? ROSE : i % 2 == 0 ? G[2] : AMBER, k)); }
            }
            float cloud = smooth((t - 2) / 6) * (1 - end); for (int i = 0; i < 34; i++) {              // what is left: a coloured cloud with sparks in it, thin in the middle
                float a = i * 2.39996f + t * 0.012f, d = r * (0.45f + 0.5f * rnd(i, 291)) * (0.5f + 0.5f * go), Y = 0.6f + 3.4f * rnd(i, 292) * go, s = r * (0.17f + 0.13f * rnd(i, 293)); int c = i % 4 == 0 ? BLUE : i % 4 == 1 ? ROSE : i % 4 == 2 ? VIOLET : EMBER; m.sprite(SMOKE, true, cos(a) * d, Y, sin(a) * d, s, i + t * 0.02f, alpha(c, 0.34f * cloud)); m.sprite(SOFT, true, cos(a) * d, Y, sin(a) * d, s * 1.2f, 0, alpha(c, 0.20f * cloud)); }
            for (int i = 0; i < 70; i++) { float a = i * 2.39996f, d = r * (0.3f + 0.75f * rnd(i, 294)) * go; mote(m, cos(a) * d, 0.1f + 4 * rnd(i, 295) * go - 0.003f * t * t, sin(a) * d, 0.06f + 0.11f * rnd(i, 296), alpha(i % 3 == 0 ? G[1] : i % 3 == 1 ? AMBER : ROSE, (1 - end) * (0.6f + 0.4f * sin(t * 0.7f + i)))); }
            if (t < 2.2f) star(m, 0, y, 0, 1.4f * (1 + t), t, 3, G, 1, 0, 90, 0);
        }
    
        // ------------------------------------------------------------------ for the film: where the light is, how bright, how dark the day
        static void lamp(String page, float t, float[] o) {
            o[0] = 0; o[1] = 1.2f; o[2] = 0; switch (page) {
                case "star_shot" -> { o[0] = Math.min(11, 1.3f + 1.8f * t); o[1] = 1.5f; } case "comet" -> { o[0] = Math.min(13.4f, 1.4f + 1.4f * t); o[1] = 1.5f; } case "starfall" -> { o[0] = 7; o[1] = 5; }
                case "meteor_swarm" -> { int k = Math.max(0, Math.min(5, (int) ((t - 10) / 6))); meteorAt(k, 2.6f, at); float f = clamp((16 + 6 * k - t) / 16); o[0] = 9 + at[0] - 8 * f; o[1] = 0.8f + 21 * f; o[2] = at[1]; } default -> StarSky.lamp(page, t, o); }
        }
        static float burn(String page, float t) { return switch (page) { case "star_shot" -> t < 12 ? 0.8f : 0.8f * (1 - clamp((t - 12) / 8)); case "comet" -> t < 10 ? 1.6f : 2.6f * (float) Math.exp((10 - t) * 0.14f); case "starfall" -> 1.6f * dusk(page, t); case "meteor_swarm" -> 2.2f * dusk(page, t); case "supernova" -> 5 * (float) Math.exp(-t * 0.14f); default -> StarSky.burn(page, t); }; }
        static float dusk(String page, float t) { if (NEXT.contains(page)) return StarSky.dusk(page, t); float d = switch (page) { case "star_shot" -> 24; case "comet" -> 30; case "supernova" -> 23; default -> 68; }; return smooth((t + 0.5f) / (page.equals("supernova") ? 0.5f : 4)) * (1 - smooth((t - d + 8) / 8)); }
        static float shake(String page, float t) { return switch (page) { case "comet" -> t < 9 ? 0 : 0.8f * (float) Math.exp((9 - t) * 0.2f); case "supernova" -> (float) Math.exp(-t * 0.17f); case "starfall" -> 0.12f * dusk(page, t) * (1 - frac((t - 1) / 15)); case "meteor_swarm" -> t < 16 || t > 58 ? 0 : 0.45f * (1 - frac((t - 16) / 6)); default -> StarSky.shake(page, t); }; }
        private static final String NEXT = "constellation twinkle_dart star_beam star_chain orbit_barrage star_shield stardust_field";
    }

    /** The other plain pages of Star Magic: stars joined by lines of light. Ways, ticks and sizes as before. */
    static final class StarSky {
        private static final int[] G = GOLD;
        private static final int AMBER = 0xFFFFA020, EMBER = 0xFFFF6A18, BLUE = 0xFF4058E0, PALE = 0xFF9CC4FF, VIOLET = 0xFF8A4CFF, ROSE = 0xFFFF6FC8, NIGHT = 0xFF070B26;
        private static final float[] volleyAt = {-1, -1}; private static final int[] volleySpell = new int[2], volleyNext = new int[2];
        /** Bolts of one volley are drawn one after the other with the same t: this tells them apart. */
        private static int number(int spell, float t, int of) { int k = spell > 99 ? 1 : 0; if (t != volleyAt[k] || spell != volleySpell[k]) { volleyAt[k] = t; volleySpell[k] = spell; volleyNext[k] = 0; } return volleyNext[k]++ % of; }
    
        // ------------------------------------------------------------------ pieces
        /** A small star: glow, wreath of needles, white heart. Three faces. */
        private static void spark(MagicMesh m, float x, float y, float z, float r, int c, float turn, float k) { if (k <= 0.02f) return; m.sprite(SOFT, true, x, y, z, r * 2.6f, 0, alpha(c, 0.6f * k)); card(m, x, y, z, r * 1.7f, turn, 0, 0, 512, alpha(blend(c, WHITE, 0.45f), k)); mote(m, x, y, z, r * 0.75f, alpha(WHITE, k)); }
        /** A line of light between two stars: wide soft glow, thin white core. */
        private static void line(MagicMesh m, float ax, float ay, float az, float bx, float by, float bz, float w, int c, float k) { if (k <= 0.02f) return; for (int o = 0; o < 2; o++) { int q = alpha(o == 0 ? c : blend(c, WHITE, 0.8f), o == 0 ? 0.6f * k : k); float W = o == 0 ? w * 3.4f : w; m.point(ax, ay, az, W, q); m.point(bx, by, bz, W, q); m.ribbon(SOFT, true, 0, 0.5f); } }
        /** How far the eye is from a place, 0 (at it) to 1: keeps things out of the first person's face. */
        private static float clear(MagicMesh m, float x, float y, float z, float d2) { float a = m.eye(0) - x, b = m.eye(1) - y, c = m.eye(2) - z; return clamp((a * a + b * b + c * c) / d2); }
        private static void ring(MagicMesh m, float x, float y, float z, float r, int c) { card(m, x, y, z, r, 0, 832, 704, 192, c); }
        /** Rays that burst from a point; flat 0..1 = only up and out. */
        private static void burst(MagicMesh m, float x, float y, float z, float s, float T, float dur, int n, int seed) {
            float o = 1 - clamp(T / dur); if (T < 0 || o <= 0) return; m.sprite(SOFT, true, x, y, z, s * 2.4f * o, 0, alpha(AMBER, 0.8f)); mote(m, x, y, z, s * 1.4f * o, WHITE); card(m, x, y, z, s * 2 * (0.6f + 0.4f * ease(T / 2)), seed, 512, 0, 512, alpha(G[2], o));
            for (int i = 0; i < n; i++) { float h = 1 - 2 * (i + 0.5f) / n, q = (float) Math.sqrt(1 - h * h), a = i * 2.39996f + seed, l = s * (0.8f + 1.4f * rnd(i, seed + 1)) * o, R = s * 1.6f * ease(T / dur) + l; tail(m, x + cos(a) * q * R, y + h * R, z + sin(a) * q * R, cos(a) * q, h, sin(a) * q, l, s * 0.12f, alpha(i % 4 == 0 ? VIOLET : i % 4 == 1 ? PALE : i % 2 == 0 ? AMBER : G[2], o)); }
        }
        /** Dust thrown out that sinks and lies on the ground at low. */
        private static void dust(MagicMesh m, float x, float y, float z, float low, float v, float T, float life, int n, int seed) {
            if (T < 0 || T > life) return; for (int i = 0; i < n; i++) { float a = i * 2.39996f, w = v * (0.3f + 0.7f * rnd(i, seed)), Y = Math.max(low + 0.05f, y + v * (0.2f + 1.3f * rnd(i, seed + 1)) * T - 0.012f * T * T), T2 = Math.min(T, 14); mote(m, x + cos(a) * w * T2, Y, z + sin(a) * w * T2, 0.05f + 0.08f * rnd(i, seed + 2), alpha(i % 4 == 0 ? PALE : i % 2 == 0 ? G[1] : AMBER, 1 - T / life)); }
        }
    
        // ------------------------------------------------------------------ Constellation: five swallows, each a picture of stars and lines, fly up and stoop on the foe
        private static final float[] bx = new float[8], by = new float[8], bz = new float[8];
        private static void joint(int i, float x, float y, float z, float fx, float fy, float along, float up, float side, float k) { bx[i] = x + (fx * along - fy * up) * k; by[i] = y + (fy * along + fx * up) * k; bz[i] = z + side * k; }
        private static void bone(MagicMesh m, int a, int b, float w, int c, float k) { line(m, bx[a], by[a], bz[a], bx[b], by[b], bz[b], w, c, k); }
        static void birds(MagicMesh m, float t, float dur, float len) {
            int no = number(8, t, 5); float side = no - 2, round = TAU * no / 5 + 1.5708f, end = Math.min(len / 1.2f, dur - 2), f = clamp(t / end), go = smooth(f * 2.2f), home = 1 - smooth((f - 0.55f) / 0.45f), oy = mix(1.05f * sin(round), 0.45f * Math.abs(side), go) * home, z = mix(1.35f * cos(round), 0.35f * side, go) * home, g = 0.25f * f + 0.75f * f * f, x = mix(1.2f, len - 0.6f, 0.65f * f + 0.35f * g) - 0.75f * Math.abs(side) * go * home, arc = 3.1416f * (float) Math.pow(f, 0.8f), y = 1.6f * sin(arc) + oy, slope = 3.1416f * 1.9f * cos(arc) / Math.max(4, len), q = (float) Math.sqrt(1 + slope * slope), fx = 1 / q, fy = slope / q, k = 1 - clamp((t - end) / 2.5f), open = smooth((t + 0.6f) / 4);
            int c = no % 2 == 0 ? AMBER : PALE; float s = (no == 2 ? 1.15f : 0.85f) * (0.3f + 0.7f * open), beat = 0.35f + 0.75f * cos(t * 1.05f + 0.9f * side) * (0.35f + 0.65f * home), fold = smooth((f - 0.55f) / 0.35f);
            if (k <= 0) return; if (t < 5) { float o = 1 - t / 5; spark(m, 1.2f + 0.3f * t, oy, z, 0.5f * o, c, t, o); if (no == 2 && clear(m, 0, 0, 0, 3) == 1) { ring(m, 1.4f, 0, 0, 0.6f + 1.6f * ease(t / 5), alpha(G[2], o)); burst(m, 1.5f, 0, 0, 0.3f, t, 4, 8, 311); } }
            joint(0, x, y, z, fx, fy, 1.05f, 0, 0, s); joint(1, x, y, z, fx, fy, 0.15f, 0.05f, 0, s); joint(2, x, y, z, fx, fy, -1.35f, 0.05f, -0.42f, s); joint(3, x, y, z, fx, fy, -1.35f, 0.05f, 0.42f, s);
            for (int h = 0; h < 2; h++) { float e = h == 0 ? -1 : 1; joint(4 + h, x, y, z, fx, fy, 0.45f - 0.2f * fold, 0.45f * beat + 0.1f, e * (0.85f - 0.25f * fold), s); joint(6 + h, x, y, z, fx, fy, -0.45f - 0.9f * fold, 0.9f * beat, e * (2.0f - 1.05f * fold), s); }
            if (open > 0.3f) for (int i = 4; i < 6; i++) for (int j = 0; j < 7; j++) {                                   // feathers of light, streaming back from the wing
                float h = j / 6f, a = h < 0.5f ? h * 2 : h * 2 - 1; int p = h < 0.5f ? 1 : i, r = h < 0.5f ? i : i + 2; float X = mix(bx[p], bx[r], a), Y = mix(by[p], by[r], a), Z = mix(bz[p], bz[r], a); tail(m, X, Y, Z, fx, fy, (i == 4 ? 1 : -1) * 0.30f * h, s * (1.25f + 0.55f * h) * open, s * 0.20f, alpha(j % 2 == 0 ? c : c == PALE ? BLUE : EMBER, 0.85f * k)); }
            tail(m, bx[0], by[0], bz[0], fx, fy, 0, s * 2.7f, s * 0.42f, alpha(c, k)); m.sprite(SOFT, true, x, y, z, s * 2.6f, 0, alpha(BLUE, 0.40f * k));
            bone(m, 0, 1, 0.035f, c, k); bone(m, 1, 2, 0.03f, c, k); bone(m, 1, 3, 0.03f, c, k); bone(m, 1, 4, 0.03f, c, k); bone(m, 1, 5, 0.03f, c, k); bone(m, 4, 6, 0.028f, c, k); bone(m, 5, 7, 0.028f, c, k); bone(m, 0, 4, 0.018f, c, 0.7f * k); bone(m, 0, 5, 0.018f, c, 0.7f * k);
            for (int i = 0; i < 8; i++) spark(m, bx[i], by[i], bz[i], s * (i == 1 ? 0.26f : i == 0 ? 0.15f : 0.12f) * (0.85f + 0.2f * sin(t * 0.8f + i * 2)), c, i + t * 0.05f, k);
            for (int i = 0; i < 9; i++) { float T = 1.1f * (i + frac(t)), F = clamp((t - T) / end); if (t < T) break; mote(m, x - fx * T * 1.05f, y - fy * T * 1.05f + 0.25f * (rnd(i, 312) - 0.5f) * T * 0.3f - 0.006f * T * T, z + (rnd(i, 313) - 0.5f) * 0.12f * T, 0.10f * (1 - i / 10f), alpha(i % 2 == 0 ? G[1] : c, k * (1 - i / 10f))); }
        }
        /** All five strike from their own side; the picture of the stars stands once more round the foe, then it tears. */
        static void birdsHit(MagicMesh m, float t) {
            for (int i = 0; i < 5; i++) { float T = t - 0.7f * i, a = TAU * i / 5 + 0.9f, dy = sin(a), dz = cos(a), in = clamp(T / 1.4f), out = clamp((T - 1.4f) / 4); if (T <= 0 || out >= 1) continue; float R = in < 1 ? 2.8f * (1 - in * in) : -3.0f * ease(out); tail(m, -0.2f, dy * R, dz * R, 0, -dy, -dz, 2.6f * (1 - 0.5f * out), 0.42f * (1 - out), i % 2 == 0 ? AMBER : PALE); spark(m, -0.25f, dy * R, dz * R, 0.30f * (1 - out), i % 2 == 0 ? AMBER : PALE, t, 1); }
            burst(m, -0.2f, 0, 0, 0.8f, t - 1.4f, 7, 26, 321); burst(m, -0.2f, 0, 0, 0.5f, t - 3.8f, 5, 12, 322);
            float o = clamp((t - 3) / 2) * (1 - smooth((t - 10) / 6)), R = 1.5f + 0.02f * t * t; for (int i = 0; i < 5; i++) { float a = TAU * i / 5 + 0.9f, b = TAU * ((i + 1) % 5) / 5 + 0.9f, A = R * (0.75f + 0.6f * rnd(i, 325)), B = R * (0.75f + 0.6f * rnd((i + 1) % 5, 325)); if (i != 3) line(m, 0, sin(a) * A * 0.75f, cos(a) * A, 0.1f, sin(b) * B * 0.75f, cos(b) * B, 0.022f, i % 2 == 0 ? AMBER : PALE, o); if (i == 1) line(m, 0, sin(a) * A * 0.75f, cos(a) * A, 0, sin(a) * A * 1.25f, cos(a) * A * 1.5f, 0.022f, PALE, o); spark(m, 0, sin(a) * A * 0.75f, cos(a) * A, 0.17f, i % 2 == 0 ? AMBER : PALE, a, o); }
            StarRain.C = G; StarRain.low = -1; crater(m, 0.1f, 0, 1.1f, t - 1.4f < 0 ? 0 : t - 1.4f, smooth((t - 13) / 6), 330, 10, t < 1.4f ? 0 : 7); StarRain.low = 0; StarRain.C = YUNO; dust(m, 0, 0.2f, 0, -1, 0.14f, t - 1.4f, 18, 30, 323);
        }
    
        // ------------------------------------------------------------------ Twinkle Dart: one thin line of light; the glints along it blink and go out one after the other
        static void dart(MagicMesh m, float t, float len) {
            float x = Math.min(len, 0.6f + 1.6f * t), end = len / 1.6f, k = 1 - clamp((t - end) / 4), from = Math.max(0.9f, x - 9 * k);
            float own = StarPlain.own(m, x); if (own == 1) burst(m, 1.5f, 0, 0, 0.26f, t, 4, 10, 341); if (t < 5 && own == 1) ring(m, 1.6f, 0, 0, 0.3f + 1.1f * ease(t / 5), alpha(PALE, 1 - t / 5));
            if (x > from) { line(m, from, 0, 0, x, 0, 0, 0.035f, PALE, k); tail(m, x, 0, 0, 1, 0, 0, x - from, 0.42f, alpha(BLUE, k)); tail(m, x, 0, 0, 1, 0, 0, (x - from) * 0.7f, 0.22f, alpha(G[3], k)); }
            for (int o = 0; o < 3; o++) { for (int i = 0; i <= 14; i++) { float f = i / 14f, X = mix(x, from, f), a = X * 1.5f + o * 2.0944f - t * 0.3f, R = 0.06f + 0.30f * f; m.point(X, sin(a) * R, cos(a) * R, 0.022f, alpha(o == 0 ? G[3] : o == 1 ? PALE : VIOLET, k * (1 - f))); } m.ribbon(SOFT, true, 0, 0.5f); }
            for (int i = 0; i < 26; i++) { float at = 2.2f + 0.95f * i + 0.4f * rnd(i, 342), T = t - at / 1.6f, life = 7 + 4 * rnd(i, 343); if (at > len || T <= 0 || T > life) continue; float F = T / life, blink = ease(T / 0.8f) * (0.35f + 0.65f * Math.abs(cos(T * (0.7f + 0.5f * rnd(i, 344))))) * (1 - F * F), a = TAU * rnd(i, 345), off = 0.2f + 0.55f * rnd(i, 346) + 0.03f * T; spark(m, at, sin(a) * off - 0.004f * T * T, cos(a) * off, (i % 3 == 0 ? 0.34f : 0.18f) * blink * Math.min(1, at * 0.2f), i % 3 == 0 ? AMBER : i % 3 == 1 ? PALE : ROSE, i, blink); }
            if (t < end) { m.sign(SOFT, true, x, -1.47f, 0, 0, 1, 0, 1.6f, 0, alpha(PALE, 0.5f)); star(m, x - 0.2f, 0, 0, 0.24f * smooth((t + 1) / 2) * (0.35f + 0.65f * own), t, 5, G, 0.35f + 0.65f * own, -1.5f, m.some(60, 20), 0); for (int i = 0; i < 6; i++) { float a = TAU * i / 6 + t * 0.9f; tail(m, x - 0.1f, 0, 0, 0.9f, 0.42f * sin(a), 0.42f * cos(a), 1.5f * own, 0.13f, alpha(i % 2 == 0 ? PALE : G[2], own)); } tail(m, x + 1.0f, 0, 0, 1, 0, 0, 3.2f, 0.20f, WHITE); }
        }
        static void dartHit(MagicMesh m, float t) {
            burst(m, -0.3f, 0, 0, 1.0f, t, 7, 26, 351); burst(m, -0.3f, 0, 0, 0.7f, t - 4.5f, 6, 16, 352); if (t < 5) tail(m, 1 + 1.6f * ease(t / 5), 0, 0, 1, 0, 0, 3 * (1 - t / 5) + 0.4f, 0.35f * (1 - t / 5), G[2]); if (t < 8) ring(m, -0.3f, 0, 0, 0.4f + 1.7f * ease(t / 8), alpha(PALE, 0.8f * (1 - t / 8)));
            for (int i = 0; i < 3; i++) { float k = smooth((t - 2 - i) / 2) * (1 - smooth((t - 15 - i) / 4)), a = t * 0.16f + TAU * i / 3, b = a + TAU / 3; spark(m, cos(a) * 0.6f, 1.15f, sin(a) * 0.6f, 0.16f * (0.8f + 0.25f * sin(t * 0.9f + 2 * i)), i == 0 ? AMBER : i == 1 ? PALE : ROSE, t * 0.1f, k); line(m, cos(a) * 0.6f, 1.15f, sin(a) * 0.6f, cos(b) * 0.6f, 1.15f, sin(b) * 0.6f, 0.012f, PALE, 0.8f * k); }
            dust(m, 0, 0.1f, 0, -1, 0.12f, t, 18, 26, 353);
        }
    
        // ------------------------------------------------------------------ Star Beam: a river of starlight, wide as a man, that tears the ground below it open
        static void beam(MagicMesh m, float t, float dur, float len) {
            float mine = clear(m, 0, 0, 0, 3), open = ease((t + 0.4f) / 1.6f), head = mix(1.5f, len, ease((t + 0.3f) / 1.8f)), out = clamp((t - 9) / (dur - 9.5f)), from = mix(1.4f, len, out * out), k = open * (1 + 0.08f * sin(t * 2.7f)) * (1 - out * out * 0.8f), left = 1 - smooth((t - dur + 5) / 5);
            for (int o = 0; o < 6 && out < 1; o++) { float w = o == 0 ? 1.7f : o == 1 ? 1.15f : o == 2 ? 0.80f : o == 3 ? 0.52f : o == 4 ? 0.34f : 0.20f; int c = o == 0 ? alpha(NIGHT, 0.75f) : o == 1 ? alpha(BLUE, 0.8f) : o == 2 ? alpha(VIOLET, 0.55f) : o == 3 ? alpha(AMBER, 0.95f) : o == 4 ? G[2] : WHITE;
                for (int i = 0; i <= 14; i++) { float f = i / 14f, X = mix(from, head, f); float side = mine < 1 ? 1 - smooth((X - 1) / 9) : 0; m.point(X, -0.42f * side, 0.55f * side, k * w * (0.90f + 0.12f * sin(X * 1.7f - t * 2.6f + o)) * (mine < 1 ? 0.25f + 0.75f * smooth((X - 1) / 6) : 0.55f + 0.45f * smooth(f * 6)) * (1 - 0.3f * f * f), alpha(c, (c >>> 24) / 255f * left * (f < 0.001f ? 0.2f : 1))); } m.ribbon(SOFT, o != 0, 0, 0.5f); }
            for (int o = 0; o < 9 && out < 1; o++) { float R0 = 0.35f + 0.65f * rnd(o, 361); int c = o % 3 == 0 ? G[2] : o % 3 == 1 ? PALE : ROSE; for (int i = 0; i <= 18; i++) { float f = i / 18f, X = mix(from, head, f), a = o * 2.4f + X * (0.42f + 0.2f * rnd(o, 362)) * (o % 2 == 0 ? 1 : -1) - t * 0.8f, R = R0 * k * (0.75f + 0.25f * sin(X + o)) * (mine < 1 ? smooth((X - 1) / 5) : 1); float side = mine < 1 ? 1 - smooth((X - 1) / 9) : 0; m.point(X, sin(a) * R - 0.42f * side, cos(a) * R + 0.55f * side, 0.035f, alpha(c, 0.9f * left)); } m.ribbon(SOFT, true, 0, 0.5f); }
            for (int i = 0; i < 26 && out < 1; i++) { float q = frac(rnd(i, 363) + t * 0.13f), X = mix(from, head, q), a = i * 2.4f, R = 0.3f + 0.7f * rnd(i, 364); if (X < 3 && mine < 1) continue; tail(m, X, sin(a) * R, cos(a) * R, 1, 0, 0, 2.2f, 0.10f + 0.08f * rnd(i, 365), alpha(i % 3 == 0 ? WHITE : i % 3 == 1 ? G[2] : PALE, left)); }
            for (int i = 0; i < 4; i++) { float q = (t - 0.6f - 2.2f * i) / 4.2f; if (q <= 0 || q >= 1) continue; float X = mix(2, len, q), R = 0.9f + 0.9f * smooth(q * 1.4f); for (int o = 0; o < 2; o++) { for (int j = 0; j <= 30; j++) { float a = TAU * j / 30; m.point(X, sin(a) * R, cos(a) * R, o == 0 ? 0.20f : 0.04f, alpha(o == 0 ? BLUE : G[1], 1 - q)); } m.ribbon(SOFT, true, 0, 0.5f); } }
            if (out < 1 && mine >= 1) { star(m, 1.5f, 0, 0, 0.55f * k, t, 9, G, 1 - out, -1.5f, m.some(80, 24), 0); }
            StarRain.C = G; for (int i = 0; i < 12; i++) {                                             // the ground splits under it
                float at = 2.2f + i * (len - 3) / 11.5f, T = t - 0.5f - at / len * 1.8f; if (T < 0) continue; float up = ease(T / 2), hot = (float) Math.exp(-T * 0.10f) * left; m.sign(SOFT, false, at, -1.485f, 0, 0, 1, 0, 1.0f * up, 0, alpha(0xFF0B0A14, 0.8f * left)); m.sign(SOFT, true, at, -1.47f, 0, 0, 1, 0, 2.0f, 0, alpha(AMBER, 0.8f * hot)); if (i % 3 == 1) floor(m, at, -1.46f, 0, 2.1f * up, i, 1536, 384, 512, alpha(G[2], hot));
                for (int s = -1; s < 2; s += 2) { float b = (0.20f + 0.18f * rnd(i * 2 + s, 366)) * (0.05f + 0.95f * left), hop = Math.max(0, 0.45f * T - 0.06f * T * T); clod(m, at + 0.4f * rnd(i + s, 367), -1.5f + b * 0.4f + hop * rnd(i * 2 + s, 368), s * (0.75f + 0.05f * Math.min(T, 8)), b, 1.57f * s + 0.4f * rnd(i, 369), 0.7f + 0.3f * Math.min(T, 7) * rnd(i + s, 370), i * 2 + s + 1, hot, at, 0, 0); } }
            StarRain.C = YUNO; float T = t - 1.5f; if (T > 0) { float L = 1 - smooth((t - 9) / 6); burst(m, len - 0.2f, 0, 0, 0.9f, T, 7, 24, 371); m.sprite(SOFT, true, len, 0, 0, 2.6f * L, 0, alpha(AMBER, L)); mote(m, len, 0, 0, 1.5f * L, WHITE); for (int i = 0; i < 16 && L > 0; i++) { float a = i * 2.4f + t * 0.04f, q = frac(t * 0.17f + rnd(i, 372)), l = 1.4f + 1.4f * rnd(i, 373); tail(m, len + (0.4f + q) * 2.2f, sin(a) * (0.4f + 2.0f * q), cos(a) * (0.4f + 2.0f * q), 0.9f, sin(a) * 0.9f, cos(a) * 0.9f, l, 0.20f, alpha(i % 3 == 0 ? PALE : AMBER, L * (1 - q))); } }
        }
        static void beamHit(MagicMesh m, float t) { burst(m, 0, 0, 0, 1.0f, t, 8, 26, 381); if (t < 9) { ring(m, 0.4f, 0, 0, 0.6f + 2.6f * ease(t / 9), alpha(G[2], 1 - t / 9)); float L = 1 - t / 9; for (int i = 0; i < 9; i++) { float a = i * 2.4f; tail(m, 1 + 3 * ease(t / 6), sin(a) * (0.5f + 0.1f * t), cos(a) * (0.5f + 0.1f * t), 1, 0.3f * sin(a), 0.3f * cos(a), 3 * L, 0.3f, alpha(i % 3 == 0 ? PALE : AMBER, L)); } } dust(m, 0.4f, 0, 0, -1, 0.18f, t, 19, 34, 383); }
    
        // ------------------------------------------------------------------ Star Chain: links of light with a star in every fourth, three turns round the foe, nailed to the ground
        private static void link(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float s, int i, float lit, float fall, float low) {
            float k = 1; if (fall > 0) { y = Math.max(low + 0.05f, y + 0.12f * fall * rnd(i, 401) - 0.02f * fall * fall); x += 0.06f * fall * (rnd(i, 402) - 0.5f); z += 0.06f * fall * (rnd(i, 403) - 0.5f); k = 1 - smooth((fall - 3) / 8); } if (s < 0.02f || k <= 0) return;
            if (i % 4 == 3) { spark(m, x, y, z, s * (0.42f + 0.30f * lit), i % 8 == 3 ? AMBER : PALE, i, k); return; }
            float side = i % 2 == 0 ? 1 : 0, ux = -dz * (1 - side), uy = side, uz = dx * (1 - side), q = ux * dx + uy * dy + uz * dz; ux -= q * dx; uy -= q * dy; uz -= q * dz; q = (float) Math.sqrt(ux * ux + uy * uy + uz * uz) + 1e-3f; ux /= q; uy /= q; uz /= q;
            m.sprite(SOFT, true, x, y, z, s * 1.5f, 0, alpha(AMBER, (0.10f + 0.40f * lit) * k)); for (int j = 0; j <= 12; j++) { float a = TAU * j / 12, u = cos(a) * s * 0.95f, v = sin(a) * s * 0.48f; m.point(x + dx * u + ux * v, y + dy * u + uy * v, z + dz * u + uz * v, s * 0.16f, alpha(blend(j < 7 ? G[2] : AMBER, WHITE, lit), k)); } m.ribbon(SOFT, true, 0, 0.5f);
        }
        static void chain(MagicMesh m, float t, float dur, float len) {
            float low = -1.5f, end = t - (dur - 11), run = ease((t + 0.3f) / 4.5f), tight = smooth((t - 7) / 2.5f), s = 0.30f, click = (float) Math.exp(-Math.max(0, t - 9.5f) * 0.30f) * smooth((t - 9) * 3), hold = smooth((t - 6) / 4) * (1 - smooth(end / 5)); int n = Math.min(30, Math.max(4, (int) (len / 0.44f)));
            burst(m, 1.4f, 0, 0, 0.28f, t, 4, 10, 411); m.sprite(SOFT, false, len, 0, 0, 2.6f, 0, alpha(NIGHT, 0.18f * hold)); m.sprite(SOFT, true, len, 0, 0, 1.45f, 0, alpha(BLUE, 0.35f * hold)); m.sign(SOFT, true, len, low + 0.03f, 0, 0, 1, 0, 3.4f, 0, alpha(AMBER, (0.35f + 0.5f * click) * hold));
            for (int i = 0; i < n; i++) { float f = (i + 0.7f) / n, x = f * (len - 0.4f), free = t - 13 - 5 * f; if (f > run || x < 1.5f || free > 11) continue; float wave = (1 - tight) * 0.55f * sin(f * 9 - t * 1.3f) * (1 - f * 0.4f), sag = -0.5f * sin(3.1416f * f) * tight * (1 - tight * 0.5f), d = (1 - tight) * 0.5f * cos(f * 9 - t * 1.3f), q = (float) Math.sqrt(1 + d * d); link(m, x, wave + sag, wave * 0.6f, 1 / q, d / q, 0, s * clamp(x * 0.28f), i, clamp(click + (float) Math.exp(-Math.abs(f - run) * 8)), free, low); }
            if (t < 6) { float X = Math.max(1.6f, run * (len - 0.4f)); star(m, X, 0.4f * (1 - run), 0, 0.34f * (1 - smooth((t - 4) / 2)), t, 3, G, 1, low, m.some(50, 20), 0); tail(m, X, 0.4f * (1 - run), 0, 1, 0, 0, X * 0.6f, 0.4f, alpha(BLUE, 1 - t / 6)); }
            for (int i = 0; i < 27; i++) { float f = i / 26f, on = clamp((t - 3.6f - 4.2f * f) / 0.8f), a = 3.1416f + f * TAU * 3, R = mix(1.05f, 0.62f, tight) * mix(1.5f, 1, on); if (on <= 0) continue; link(m, len + cos(a) * R, mix(-1.05f, 0.35f, f) + 0.05f * sin(a), sin(a) * R, -sin(a), 0.07f, cos(a), s * on, i, clamp(click + 0.7f * pass(t, f)), end - 1.5f * f, low); }
            for (int c = 0; c < 4; c++) { float a = 0.7854f + 1.5708f * c + 0.25f * (rnd(c, 412) - 0.5f), ca = cos(a), sa = sin(a), T = t - 9 - 0.7f * c, go = ease(T / 2.2f), far = 2.5f + 0.5f * rnd(c, 413), pull = 0.10f * (float) Math.exp(-(t % 12) * 0.4f); if (go <= 0) continue; float L = 1 - smooth((end - 1) / 5);
                for (int i = 0; i < 7; i++) { float f = (i + 0.5f) / 7; if (f <= go) { float x = mix(0.55f, far, f), q = 1.118f; link(m, len + ca * x, mix(-0.35f, -1.42f, f) - (0.22f - pull) * sin(3.1416f * f), sa * x, ca / q, -0.5f / q, sa / q, s, i + c, clamp(click + 0.7f * pass(t, 1 - f)), end - 1 - c, low); } }
                if (T > 2) { StarRain.C = G; StarRain.low = low; crater(m, len + ca * far, sa * far, 0.5f, T - 2, 1 - L, 420 + c * 9, 6, 3); StarRain.low = 0; StarRain.C = YUNO; spark(m, len + ca * far, low + 0.25f, sa * far, 0.30f * L, AMBER, c, L); burst(m, len + ca * far, low + 0.2f, sa * far, 0.35f, T - 2, 4, 8, 430 + c); } }
            float lock = ease((t - 8.4f) / 1.2f) * (1 - smooth((end - 1) / 2)); if (lock > 0) star(m, len - 0.95f, -0.35f, 0, (0.24f + 0.22f * click + 0.03f * sin(t * 0.52f)) * lock, t * 0.5f, 8, G, 1, low, m.some(64, 20), 6);
            if (t > 9.4f && t < 18) { float T = t - 9.4f; burst(m, len - 0.8f, -0.35f, 0, 0.7f, T, 6, 18, 441); ring(m, len - 0.8f, -0.35f, 0, 0.6f + 2.0f * ease(T / 8), alpha(G[2], 1 - T / 8.6f)); floor(m, len, low + 0.08f, 0, 0.8f + 3.6f * ease(T / 8), 1, 832, 704, 192, alpha(AMBER, 1 - T / 8.6f)); }
            burst(m, len - 0.4f, -0.3f, 0, 0.7f, end - 1, 6, 18, 445); dust(m, len, 0, 0, low, 0.12f, end - 1, 10, 34, 446);
        }
        /** A gleam that runs along the chain every twelve ticks. */
        private static float pass(float t, float f) { float q = frac(t / 12) * 1.5f - f; return q > 0 && t > 12 ? (float) Math.exp(-q * 9) : 0; }
    
        // ------------------------------------------------------------------ Orbit Barrage: five stars circle the caster like planets, then they are flung out of their orbit
        private static float ox, oy, oz;
        private static void orbitAt(int no, float t, float end, float len) {
            float a = TAU * no / 5 - 0.6f + t * 0.95f, go = smooth((t - 0.8f) / 3.2f), R = 1.75f, x = Math.max(0, t - 0.8f) * (len - 0.4f) / (end - 0.8f), swing = (1 - clamp(x / len)) * go;
            ox = mix(-0.35f + cos(a) * R, x, go); oy = mix(-0.85f + 0.45f * sin(a + 0.6f), 0, go) + (0.55f - 0.25f * (no % 2)) * swing; oz = mix(sin(a) * R, 0, go) + 1.25f * (no - 2 + (no == 2 ? 0.45f : 0)) * swing;
        }
        private static int hue(int no) { return no == 0 ? AMBER : no == 1 ? ROSE : no == 2 ? G[3] : no == 3 ? PALE : VIOLET; }
        static void orbit(MagicMesh m, float t, float dur, float len) {
            int no = number(13, t, 5), c = hue(no); float end = Math.min(dur - 3, (len - 0.6f) / 1.8f + 0.8f), out = clamp((t - end) / 3), T = Math.min(t, end);
            if (no == 2) for (int b = 0; b < 3; b++) { float left = 1 - smooth((t - 3) / 7); if (left <= 0) break; for (int i = 0; i <= 32; i++) { float a = TAU * i / 32, R = 1.75f + 0.2f * (b == 2 ? 1 : 0) + 1.6f * (1 - left); m.point(-0.35f + cos(a) * R, -0.85f + 0.45f * sin(a + 0.6f), sin(a) * R, b == 0 ? 0.20f : 0.03f, alpha(b == 0 ? BLUE : b == 1 ? G[2] : PALE, left * (0.5f + 0.5f * sin(a * 2 - t)))); } m.ribbon(SOFT, true, 0, 0.5f); }
            for (int o = 0; o < 3; o++) { for (int i = 0; i <= 12; i++) { float f = i / 12f; orbitAt(no, Math.max(0, T - (1 - f) * mix(3.4f, 0.1f, out)), end, len); m.point(ox, oy, oz, (o == 0 ? 0.46f : o == 1 ? 0.24f : 0.07f) * f * clear(m, ox, oy, oz, 14), alpha(o == 0 ? BLUE : o == 1 ? c : WHITE, (o == 0 ? 0.55f : 0.8f) * f * (1 - out))); } m.ribbon(SOFT, true, 0, 0.5f); }
            orbitAt(no, T, end, len); float x = ox, y = oy, z = oz, near = clear(m, x, y, z, 16), R = (no == 2 ? 0.46f : 0.38f) * ease((t + 0.6f) / 1.8f) * near; if (out > 0 || R < 0.03f) return;
            star(m, x, y, z, R, t, 11 + no, G, 1, -1.5f, m.some(70, 24), 0); m.sprite(SOFT, true, x, y, z, R * 3.0f, 0, alpha(c, 0.55f)); shine(m, x, y, z, R, -1.5f, G, 0.8f, t);
            float tilt = 0.5f + 0.35f * rnd(no, 451), ct = cos(tilt), st = sin(tilt); for (int o = 0; o < 2; o++) { for (int i = 0; i <= 18; i++) { float a = TAU * i / 18, X = cos(a) * R * 2.3f, Z = sin(a) * R * 2.3f; m.point(x + X, y + Z * st, z + Z * ct, R * (o == 0 ? 0.34f : 0.07f), alpha(o == 0 ? c : WHITE, 0.6f)); } m.ribbon(SOFT, true, 0, 0.5f); }   // its ring and its moon
            float w = t * 0.9f + no, X = cos(w) * R * 3, Z = sin(w) * R * 3; spark(m, x + X, y + Z * st, z + Z * ct, R * 0.34f, PALE, t, 1);
        }
        static void orbitHit(MagicMesh m, float t) {
            int no = number(113, t, 5), c = hue(no); float go = ease(t / 7), left = 1 - smooth((t - 4) / 7), tilt = 0.45f * (no - 2) + 0.35f, ct = cos(tilt), st = sin(tilt); burst(m, 0, 0, 0, 0.7f, t, 7, 18, 460 + no);
            for (int o = 0; o < 3 && left > 0; o++) { for (int i = 0; i <= 22; i++) { float a = TAU * i / 22, R = 0.4f + 2.4f * go, Z = sin(a) * R; m.point(cos(a) * R, Z * st, Z * ct, o == 0 ? 0.40f : o == 1 ? 0.16f : 0.04f, alpha(o == 0 ? BLUE : o == 1 ? c : WHITE, left)); } m.ribbon(SOFT, true, 0, 0.5f); }
            float w = 2.6f + t * 0.62f, k = 1 - smooth((t - 11) / 6), Z = sin(w) * 1.25f; spark(m, cos(w) * 1.25f, Z * st - 0.9f * (1 - k), Z * ct, 0.18f * k, PALE, t, k);
            StarRain.C = G; StarRain.low = -1; crater(m, 0, 0, 0.9f, t, smooth((t - 13) / 6), 470 + no * 7, 7, 4); StarRain.low = 0; StarRain.C = YUNO; dust(m, 0, 0, 0, -1, 0.14f, t, 18, 16, 480 + no);
        }
    
        // ------------------------------------------------------------------ Star Shield: no bell of glass. Three leaning orbits of stars, joined by lines, turn round the caster
        static void shield(MagicMesh m, float t, float dur, float r) {
            float R = 1.75f * r, cy = 0.95f * r, end = t - (dur - 12), left = 1 - smooth(end / 11), beat = Math.max((float) Math.exp(-(t % 40) * 0.2f), 1 - smooth((t - 8) / 8)); boolean in = clear(m, 0, cy, 0, R * R) < 1; float fly = ease((t + 0.6f) / 8), wide = R * (mix(2.0f, 1.0f, fly) + 0.9f * smooth(end / 11)), w = in ? 0.30f : 1;
            m.sign(SOFT, true, 0, 0.03f, 0, 0, 1, 0, R * 1.7f, 0, alpha(BLUE, 0.45f * left)); floor(m, 0, 0.05f, 0, R * 1.02f, t * 0.01f, 832, 704, 192, alpha(G[3], 0.7f * left)); if (!in) m.sprite(SOFT, true, 0, cy, 0, R * 1.6f, 0, alpha(BLUE, 0.28f * left));
            for (int o = 0; o < 3; o++) {
                float turn = t * (o == 1 ? -0.045f : 0.05f) + o * 1.1f, lean = in ? (o == 0 ? 0.10f : o == 1 ? 0.12f : -0.14f) : o == 0 ? 0.25f : o == 1 ? 1.15f : -1.0f, mid = !in ? cy : o == 0 ? cy - 0.05f : o == 1 ? cy + 1.35f : cy - 0.45f, yaw = o * 1.3f + t * 0.012f, cl = cos(lean), sl = sin(lean), cw = cos(yaw), sw = sin(yaw); int c = o == 0 ? AMBER : o == 1 ? PALE : G[3];
                for (int b = 0; b < 3; b++) { for (int i = 0; i <= 36; i++) { float a = TAU * i / 36, X = cos(a) * wide, s = sin(a) * wide, Y = mid + s * sl, Z = s * cl, x = X * cw - Z * sw, z = X * sw + Z * cw, gleam = 0.45f + 0.55f * (float) Math.pow(0.5f + 0.5f * cos(a - t * 0.35f - o), 3); if (Y < 0.04f) Y = 0.04f; m.point(x, Y, z, (b == 0 ? 0.34f : b == 1 ? 0.09f : 0.028f) * w, alpha(b == 0 ? BLUE : b == 1 ? c : WHITE, left * (b == 0 ? 0.5f + 0.4f * beat : gleam))); } m.ribbon(SOFT, true, 0, 0.5f); }
                for (int i = 0; i < 6; i++) { float a = TAU * i / 6 + turn, X = cos(a) * wide, s = sin(a) * wide, Y = Math.max(0.12f, mid + s * sl), Z = s * cl, k = ease((t + 0.6f - 0.3f * i) / 3), x = X * cw - Z * sw, z = X * sw + Z * cw; bx[i] = x; by[i] = Y; bz[i] = z; spark(m, x, Y, z, (in ? 0.10f : i % 2 == 0 ? 0.24f : 0.16f) * k * (1 + 0.4f * beat) * left, c, i + t * 0.06f, 1); if (fly < 0.7f) tail(m, x, Y, z, -sin(a + yaw), 0, cos(a + yaw), 1.6f * (1 - fly), 0.25f, c); }
                if (!in) for (int i = 0; i < 6; i++) { int j = (i + 2) % 6; line(m, bx[i], by[i], bz[i], bx[j], by[j], bz[j], 0.011f, c, 0.45f * left * smooth((t - 6) / 4)); }
            }
            for (int i = 0; i < 26; i++) { float a = i * 2.4f + t * 0.03f, h = frac(rnd(i, 491) + t * 0.006f), d = wide * (1 + 0.12f * sin(i * 3f)) * (float) Math.sqrt(Math.max(0.05f, 1 - (h * 2 - 1) * (h * 2 - 1))); mote(m, cos(a) * d, 2 * cy * h + 0.1f, sin(a) * d, 0.05f + 0.05f * rnd(i, 492), alpha(i % 3 == 0 ? PALE : G[2], left * w * sin(3.1416f * h))); }
            if (t < 14) { float q = clamp((t - 6) / 8); if (q > 0) { floor(m, 0, 0.07f, 0, R * (1 + 1.5f * ease(q)), 0, 832, 704, 192, alpha(G[1], 1 - q)); if (!in) ring(m, 0, cy, 0, R * (0.9f + 0.7f * ease(q)), alpha(G[2], 1 - q)); } } if (!in) burst(m, 0, cy, 0, 0.8f, end - 1, 7, 26, 495);
        }
    
        // ------------------------------------------------------------------ Stardust Field: a small galaxy turns over the field, its dust comes down and lies there glittering
        static void field(MagicMesh m, float t, float dur, float r) {
            float end = clamp((t - dur + 13) / 11), left = 1 - smooth(end), on = ease((t + 0.5f) / 9), R = r * 1.02f * on * (1 - 0.7f * end * end), beat = frac(t / 20), wave = beat * 1.6f, pulse = (float) Math.exp(-beat * 6), h = 3.7f, spin = t * 0.045f + 5 * end * end, lie = smooth(t / 24) * left;
            m.sign(SOFT, false, 0, h + 0.35f, 0, 0, 1, 0, R * 1.5f, 0, alpha(NIGHT, 0.95f * left)); m.sign(SOFT, true, 0, h + 0.30f, 0, 0, 1, 0, R * 1.5f, 0, alpha(BLUE, 0.55f * left)); m.sign(SOFT, true, 0, h + 0.05f, 0, 0, 1, 0, R * 0.62f, 0, alpha(AMBER, (0.45f + 0.4f * pulse) * left));
            m.sign(SOFT, false, 0, 0.02f, 0, 0, 1, 0, r * 1.45f, 0, alpha(NIGHT, 0.7f * lie)); m.sign(SOFT, true, 0, 0.03f, 0, 0, 1, 0, r * 1.4f, 0, alpha(BLUE, 0.55f * lie)); floor(m, 0, 0.05f, 0, r * 1.05f, t * 0.01f, 832, 704, 192, alpha(G[3], 0.7f * left));
            for (int g = 0; g < 4; g++) for (int o = 0; o < 4; o++) { boolean big = g % 2 == 0; for (int i = 0; i <= 18; i++) { float f = i / 18f, a = spin + TAU * g / 4 - 3.9f * (float) Math.pow(f, 0.62f) - 4 * end * f, q = R * (0.05f + 0.95f * f), hot = clamp(1 - Math.abs(f - wave) * 4); int c = o == 0 ? blend(VIOLET, BLUE, f) : o == 1 ? blend(ROSE, VIOLET, f) : o == 2 ? blend(AMBER, PALE, f) : WHITE; float w = R * (big ? 0.24f : 0.15f) * (o == 0 ? 1.5f : o == 1 ? 0.9f : o == 2 ? 0.45f : 0.13f) * (0.35f + sin(3.1416f * Math.min(1, f * 0.9f + 0.1f))), X0 = cos(a) * (q - w), X1 = cos(a) * (q + w); int C = alpha(c, left * (1 - f * f * f) * (o == 0 ? 0.55f : o == 1 ? 0.42f : 0.45f + 0.5f * hot)); m.node(X0, h + 0.9f * X0 / r + 0.02f * o, sin(a) * (q - w), .5f, 0.02f, C); m.node(X1, h + 0.9f * X1 / r + 0.02f * o, sin(a) * (q + w), .5f, 0.98f, C); } m.net(SOFT, true, 2); }
            for (int i = 0, n = m.some(90, 34); i < n; i++) { float f = (i + 0.5f) / n, a = spin + TAU * (i % 4) / 4 - 3.9f * (float) Math.pow(f, 0.62f) - 4 * end * f + 0.7f * (rnd(i, 501) - 0.5f), q = R * (0.05f + 0.95f * f), X = cos(a) * q, hot = clamp(1 - Math.abs(f - wave) * 4), s = 0.07f + 0.14f * rnd(i, 502) * rnd(i, 503) * 2 + 0.10f * hot, Y = h + 0.9f * X / r + 0.5f * (rnd(i, 504) - 0.5f) * (1 - f); if (i % 8 == 0) spark(m, X, Y, sin(a) * q, s * 1.2f, i % 16 == 0 ? AMBER : PALE, i, left); else mote(m, X, Y, sin(a) * q, s, alpha(i % 4 == 0 ? G[1] : i % 4 == 1 ? PALE : i % 4 == 2 ? AMBER : ROSE, left)); }
            star(m, 0, h, 0, (0.42f + 0.16f * pulse) * ease((t + 0.5f) / 4) * (1 + 0.9f * end) * left, t, 15, G, 1, -99, m.some(70, 24), 0);
            for (int i = 0; i < 12; i++) { float a = spin * 0.6f + i * 2.39996f, q = r * (0.25f + 0.65f * rnd(i, 505)) * on, grow = ease((t - 3 - i) / 8); if (grow <= 0) continue; for (int o = 0; o < 2; o++) { for (int j = 0; j <= 10; j++) { float f = j / 10f; m.point(cos(a) * q + 0.35f * sin(f * 4 + t * 0.08f + i) * f - sin(a) * 0.5f * f, mix(h, 0.05f, f * grow), sin(a) * q + 0.35f * cos(f * 3 + t * 0.07f + i) * f + cos(a) * 0.5f * f, (0.16f + 0.55f * f) * (o == 0 ? 1 : 0.22f), alpha(o == 0 ? blend(PALE, BLUE, f) : G[2], (o == 0 ? 0.26f : 0.22f) * left * smooth((1 - f) * 3 + 0.1f))); } m.ribbon(SOFT, true, 0, 0.5f); } }   // veils of light under the arms
            for (int i = 0, n = m.some(170, 60); i < n; i++) { float life = 26 + 18 * rnd(i, 506), q = frac(t / life + rnd(i, 507)), a = TAU * rnd(i, 508) + spin * 0.5f + q * 0.8f, d = r * (float) Math.sqrt(rnd(i, 509)) * 0.97f; if (t < life * q) continue; boolean lies = i % 3 == 0; float Y = lies ? 0.08f : mix(h, 0.06f, q), k = (0.45f + 0.55f * Math.abs(sin(t * 0.33f + i * 2))) * left * (lies ? smooth(t / 20) : 1); mote(m, cos(lies ? i : a) * d, Y, sin(lies ? i : a) * d, 0.05f + 0.09f * rnd(i, 510), alpha(i % 4 == 0 ? G[1] : i % 4 == 1 ? PALE : i % 4 == 2 ? AMBER : ROSE, k)); }
            for (int b = 0; b < 2 && left > 0; b++) { float q = wave - 0.12f * b; if (q > 0 && q < 1.1f) floor(m, 0, 0.08f + 0.01f * b, 0, r * (0.1f + q), b, 832, 704, 192, alpha(b == 0 ? G[1] : PALE, left * (1 - q / 1.1f))); } if (t > 1) for (int i = 0; i < 14 && beat < 0.35f; i++) { float a = i * 2.4f + (int) (t / 20), l = 1.4f * (1 - beat / 0.35f), d = r * (0.2f + 0.7f * rnd(i, 511)); tail(m, cos(a) * d, 0.3f + 1.6f * (1 - beat / 0.35f), sin(a) * d, 0, -1, 0, l, 0.12f, alpha(i % 2 == 0 ? AMBER : PALE, left)); }
            burst(m, 0, h, 0, 1.0f, t - dur + 6, 6, 26, 515);
        }
    
        // ------------------------------------------------------------------ for the film
        static void lamp(String page, float t, float[] o) { o[1] = 1.4f; o[2] = 0; o[0] = switch (page) { case "constellation" -> Math.min(12, 1.2f + 1.1f * t); case "twinkle_dart" -> Math.min(14, 0.6f + 1.6f * t); case "star_beam" -> Math.min(9, 1.5f + 6 * t); case "star_chain" -> Math.min(8, 1.5f + 1.7f * t); case "orbit_barrage" -> Math.max(0, Math.min(12, 1.8f * (t - 0.8f))); case "stardust_field" -> 9; default -> 0; }; if (page.equals("stardust_field")) o[1] = 3.4f; }
        static float burn(String page, float t) { return dusk(page, t) * switch (page) { case "star_beam" -> t < 14 ? 2.6f : 0.6f; case "constellation" -> 1.1f; case "star_chain" -> 0.9f; case "stardust_field" -> 1.5f; default -> 0.9f; }; }
        static float dusk(String page, float t) { float d = switch (page) { case "stardust_field" -> 40; case "star_chain" -> 26; case "star_shield" -> 24; case "star_beam" -> 23; case "constellation" -> 30; default -> 28; }; return smooth((t + 0.5f) / 3.5f) * (1 - smooth((t - d + 7) / 7)); }
        static float shake(String page, float t) { return switch (page) { case "star_beam" -> t > 14 ? 0 : 0.45f * (1 - t / 14); case "star_chain" -> t < 9.4f ? 0 : 0.4f * (float) Math.exp((9.4f - t) * 0.3f); case "constellation" -> t < 11 ? 0 : 0.5f * (float) Math.exp((11 - t) * 0.25f); case "orbit_barrage" -> t < 6.6f ? 0 : 0.5f * (float) Math.exp((6.6f - t) * 0.25f); case "twinkle_dart" -> t < 8.7f ? 0 : 0.25f * (float) Math.exp((8.7f - t) * 0.3f); default -> 0; }; }
    }

    /** The stars that are hung in the world, and what is made with four or five of them. White and gold; what is called Atrum, and Black Neverland, burns violet round a dark heart. */
    static final class StarNode {
        private static final int[] VIOL = {WHITE, 0xFFF4E8FF, 0xFFCFA0FF, 0xFF9A58FF, 0xFF4A1CC0, 0xFF05020F};
        private static final int NIGHT = 0xFF070B26, PALE = 0xFF9CC4FF, ROSE = 0xFFFF6FC8;
        /** The colours of this cast: the star's own, then warm, deep, second. */
        private static int[] G = GOLD; private static int A, D, S; private static boolean black;
        private static void tone(boolean dark) { black = dark; G = dark ? VIOL : GOLD; A = dark ? 0xFF9C46FF : 0xFFFFA020; D = dark ? 0xFF3A12A8 : 0xFF4058E0; S = dark ? ROSE : PALE; }

        // ------------------------------------------------------------------ pieces
        /** A real star: ball of needles, halo; the dark one has a black heart with a burning rim. */
        private static void sun(MagicMesh m, float x, float y, float z, float r, float t, int seed, float k, float low, int n) {
            star(m, x, y, z, r, t, seed, G, k, low, m.some(n, n / 3), 0); if (black && k > 0) { float a = m.eye(0) - x, b = m.eye(1) - y, c = m.eye(2) - z, d = (float) Math.sqrt(a * a + b * b + c * c) + 0.01f, q = r * 0.5f / d; x += a * q; y += b * q; z += c * q; disc(m, x, y, z, r * 0.42f * k, 0xFF0A0414); card(m, x, y, z, r * 0.62f, t * 0.05f, 832, 704, 192, alpha(G[1], k)); }
        }
        /** A round dark disc that faces the eye. */
        private static void disc(MagicMesh m, float x, float y, float z, float r, int c) {
            if (r < 0.01f) return; float a = m.eye(0) - x, b = m.eye(1) - y, e = m.eye(2) - z, f = 0.35f * r / ((float) Math.sqrt(a * a + b * b + e * e) + 0.01f); x += a * f; y += b * f; z += e * f; a -= a * f; b -= b * f; e -= e * f; float h = (float) Math.sqrt(a * a + e * e) + 0.001f, d = (float) Math.sqrt(h * h + b * b), rx = -e / h, rz = a / h, ux = -a * b / (h * d), uy = h / d, uz = -e * b / (h * d); C4[0] = C4[1] = C4[2] = C4[3] = c;
            for (int i = 0; i < 8; i++) { for (int k = 0; k < 4; k++) { float g = TAU * (i * 2 + k - 1) / 16, R = k == 0 ? 0 : r, p = cos(g) * R, q = sin(g) * R; Q[k * 5] = x + rx * p + ux * q; Q[k * 5 + 1] = y + uy * q; Q[k * 5 + 2] = z + rz * p + uz * q; Q[k * 5 + 3] = Q[k * 5 + 4] = 0.5f; } m.face(MOON, false, Q, C4); }
        }
        private static void line(MagicMesh m, float ax, float ay, float az, float bx, float by, float bz, float w, int c, float k) { if (k <= 0.02f) return; for (int o = 0; o < 2; o++) { int q = alpha(o == 0 ? c : blend(c, WHITE, 0.8f), o == 0 ? 0.6f * k : k); float W = o == 0 ? w * 3.6f : w; m.point(ax, ay, az, W, q); m.point(bx, by, bz, W, q); m.ribbon(SOFT, true, 0, 0.5f); } }
        private static void rays(MagicMesh m, float x, float y, float z, float s, float T, float dur, int n, int seed) {
            float o = 1 - clamp(T / dur); if (T < 0 || o <= 0) return; m.sprite(SOFT, true, x, y, z, s * 2.6f * o, 0, alpha(A, 0.8f)); mote(m, x, y, z, s * 1.4f * o, WHITE); card(m, x, y, z, s * 2 * (0.6f + 0.4f * ease(T / 2)), seed, 512, 0, 512, alpha(G[2], o));
            for (int i = 0; i < n; i++) { float h = 1 - 2 * (i + 0.5f) / n, q = (float) Math.sqrt(1 - h * h), a = i * 2.39996f + seed, l = s * (0.8f + 1.4f * rnd(i, seed + 1)) * o, R = s * 1.6f * ease(T / dur) + l; tail(m, x + cos(a) * q * R, y + h * R, z + sin(a) * q * R, cos(a) * q, h, sin(a) * q, l, s * 0.12f, alpha(i % 4 == 0 ? D : i % 4 == 1 ? S : i % 2 == 0 ? A : G[2], o)); }
        }
        private static void dust(MagicMesh m, float x, float y, float z, float low, float v, float T, float life, int n, int seed) {
            if (T < 0 || T > life) return; for (int i = 0; i < n; i++) { float a = i * 2.39996f, w = v * (0.3f + 0.7f * rnd(i, seed)), T2 = Math.min(T, 14), Y = Math.max(low + 0.05f, y + v * (0.2f + 1.3f * rnd(i, seed + 1)) * T - 0.012f * T * T); mote(m, x + cos(a) * w * T2, Y, z + sin(a) * w * T2, 0.05f + 0.08f * rnd(i, seed + 2), alpha(i % 4 == 0 ? S : i % 2 == 0 ? G[1] : A, (1 - T / life) * mine(m, x + cos(a) * w * T2, Y, z + sin(a) * w * T2, 4))); }
        }
        /** Threads of light wound round the way from a to b along x. */
        private static void threads(MagicMesh m, float a, float b, float r, float t, int n, float k) {
            for (int o = 0; o < n; o++) { for (int i = 0; i <= 12; i++) { float f = i / 12f, X = mix(a, b, f), g = o * 2.4f + X * (o % 2 == 0 ? 0.9f : -0.7f) - t * 0.6f, R = r * (0.5f + 0.5f * rnd(o, 601)) * sin(3.1416f * Math.min(1, f * 0.92f + 0.05f)); m.point(X, sin(g) * R, cos(g) * R, 0.035f, alpha(o % 3 == 0 ? S : G[2], 0.9f * k)); } m.ribbon(SOFT, true, 0, 0.5f); }
        }
        private static float mine(MagicMesh m, float x, float y, float z, float d2) { float a = m.eye(0) - x, b = m.eye(1) - y, c = m.eye(2) - z; return clamp((a * a + b * b + c * c) / d2); }

        static boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
            tone(false); switch (spell) { case 15 -> seed(m, t, dur, len); case 16 -> conjunction(m, t, dur, len); case 17, 18 -> tie(m, t, dur, len, spell == 18); case 19, 20 -> { if (dur < 18) tie(m, t, dur, len, spell == 20); else hasta(m, t, dur, len, p, spell == 20); } case 21, 22 -> lash(m, t, dur, len, spell == 22); default -> { return false; } } return true;      // Hasta: the short ones are the lines while it loads
        }

        // ------------------------------------------------------------------ Star Seed: a grain of light leaves the fingers, stops in the air and opens into a star
        static void seed(MagicMesh m, float t, float dur, float len) {
            float run = ease((t + 0.3f) / 5), x = mix(0.4f, len, run), open = ease((t - 4.6f) / 3), left = 1 - smooth((t - dur + 5) / 5), arc = 0.55f * sin(3.1416f * run);
            rays(m, 0.7f, 0, 0, 0.22f, t, 4, 10, 611);
            if (t < 8) { float k = 1 - smooth((t - 5) / 3); for (int o = 0; o < 3; o++) { for (int i = 0; i <= 14; i++) { float f = run * i / 14, g = f * 9 + o * 2.1f - t * 0.5f, R = 0.20f * sin(3.1416f * f) * (o == 0 ? 0 : 1); m.point(mix(0.4f, len, f), 0.55f * sin(3.1416f * f) + sin(g) * R, cos(g) * R, (o == 0 ? 0.11f : 0.045f) * (0.2f + f), alpha(o == 0 ? A : o == 1 ? G[2] : S, k * f / Math.max(0.1f, run))); } m.ribbon(SOFT, true, 0, 0.5f); }
                sun(m, x, arc, 0, 0.13f + 0.05f * sin(t * 3), t, 3, k * (1 - open), -99, 24); }
            if (open > 0) { float pop = 1 + 0.5f * (1 - ease((t - 4.6f) / 8)); sun(m, len, 0, 0, 0.62f * open * pop * (0.35f + 0.65f * left), t, 5, left, -99, 96); rays(m, len, 0, 0, 1.35f, t - 4.6f, 8, 30, 615); float q = clamp((t - 4.6f) / 8); card(m, len, 0, 0, 0.6f + 3.4f * ease(q), 0, 832, 704, 192, alpha(G[2], 1 - q));
                for (int i = 0; i < 16; i++) { float g = i * 2.4f + t * 0.12f, R = 1.1f + 1.1f * rnd(i, 617), h = rnd(i, 618) * 2 - 1; mote(m, len + cos(g) * R, h * 1.3f, sin(g) * R, 0.10f, alpha(i % 3 == 0 ? S : G[2], open * left)); } }
        }

        // ------------------------------------------------------------------ Conjunction: the caster comes apart into light, a thread runs through the star, a pillar sets them down
        static void conjunction(MagicMesh m, float t, float dur, float len) {
            float gone = clamp(t / 7), low = -1, up = Math.min(5, 1.5f + 0.35f * len), run = ease((t + 0.4f) / 3.2f), k = 1 - smooth((t - 5) / 6);
            for (int i = 0, n = m.some(60, 22); i < n && gone < 1; i++) { float a = i * 2.39996f, h = (i + 0.5f) / n * 1.9f, R = 0.30f * (1 + gone), T = Math.max(0, t - 0.8f * (1 - h / 1.9f)); needle(m, cos(a) * R, low + h + 0.10f * T * T, sin(a) * R, 0, 1, 0, 0.35f + 0.25f * T, 0.05f, alpha(G[1], 1 - gone), alpha(i % 3 == 0 ? S : A, 1 - gone)); }
            m.sign(SOFT, true, 0, low + 0.03f, 0, 0, 1, 0, 2.2f * (1 - 0.5f * gone), 0, alpha(A, 0.7f * (1 - gone))); floor(m, 0, low + 0.05f, 0, 0.5f + 1.5f * ease(t / 7), 1, 832, 704, 192, alpha(G[2], 1 - gone)); rays(m, 0, 0, 0, 0.45f, t, 5, 16, 621);
            if (k > 0 && len > 1) for (int o = 0; o < 4; o++) { float w = o == 0 ? 0.42f : o == 1 ? 0.13f : 0.05f; for (int i = 0; i <= 20; i++) { float f = run * i / 20, g = f * 12 + o * 3 - t * 0.7f, R = o < 2 ? 0 : 0.35f * sin(3.1416f * f); m.point(len * f, up * sin(3.1416f * f) + sin(g) * R, cos(g) * R, w * (0.15f + 0.85f * sin(3.1416f * Math.min(1, f * 0.9f + 0.05f))), alpha(o == 0 ? D : o == 1 ? G[1] : o == 2 ? A : S, k * smooth((f - (t - 4) / 7) * 4 + 1))); } m.ribbon(SOFT, true, 0, 0.5f); }
            if (len > 1) sun(m, len * 0.5f, up, 0, 0.42f * smooth(t / 1.5f) * (1 - smooth((t - 5) / 6)) + 0.001f, t, 7, k, low, 70);
            float T = t - 2.6f; if (T <= 0) return; float p = 1 - smooth((T - 3) / 8), left = 1 - smooth((t - dur + 6) / 6); float own = mine(m, len, 0.6f, 0, 4) < 1 ? 0.25f : 1;
            for (int o = 0; o < 3; o++) { float w = (o == 0 ? 1.3f : o == 1 ? 0.7f : 0.25f) * p * own; m.point(len, low, 0, w, alpha(o == 0 ? D : o == 1 ? A : WHITE, 0.8f * p)); m.point(len, low + 2.5f, 0, w * 0.8f, alpha(o == 0 ? D : o == 1 ? A : WHITE, 0.6f * p)); m.point(len, low + 9, 0, w * 0.3f, alpha(D, 0)); m.ribbon(SOFT, true, 0, 0.5f); }
            floor(m, len, low + 0.06f, 0, 0.6f + 2.6f * ease(T / 9), 2, 832, 704, 192, alpha(G[1], 1 - clamp(T / 10))); floor(m, len, low + 0.05f, 0, 1.5f * ease(T / 3), 1, 1536, 384, 512, alpha(A, left * 0.9f)); m.sign(SOFT, true, len, low + 0.03f, 0, 0, 1, 0, 3, 0, alpha(A, 0.6f * left)); rays(m, len, low + 0.2f, 0, 0.6f, T, 6, 22, 625); dust(m, len, low + 0.3f, 0, low, 0.13f, T, 14, 24, 627);
            if (own < 1 && T < 12) { float g = ease(T / 12), o = 1 - smooth((T - 5) / 7); for (int i = 0; i < 18; i++) { float a = TAU * i / 18 + 0.17f, l = 1.1f + 1.3f * rnd(i, 629), R = 1.8f + 5.5f * g + l; tail(m, len + cos(a) * R, low + 0.15f + 0.9f * rnd(i, 630) * (1 - g), sin(a) * R, cos(a), 0, sin(a), l, 0.16f, alpha(i % 3 == 0 ? S : i % 3 == 1 ? A : G[2], o)); }      // the one who arrives sees it run out over the ground, under the line of aim
                for (int e = 0; e < 2; e++) { for (int i = 0; i <= 40; i++) { float a = TAU * i / 40, R = 1.6f + 6 * g; m.point(len + cos(a) * R, low + 0.12f + 0.10f * sin(a * 9 + t), sin(a) * R, e == 0 ? 0.34f : 0.07f, alpha(e == 0 ? A : G[1], o * (e == 0 ? 0.55f : 1))); } m.ribbon(SOFT, true, 0, 0.5f); } }
            for (int i = 0; i < 14; i++) { float q = clamp((T - i * 0.25f) / 11); if (q <= 0 || q >= 1) continue; float a = i * 2.4f + q * 3, R = 0.55f + 0.5f * q; mote(m, len + cos(a) * R, low + 2.6f * q, sin(a) * R, 0.09f * (1 - q), alpha(i % 3 == 0 ? S : G[2], 1 - q)); }
        }

        // ------------------------------------------------------------------ the line between two hung stars (Scutum, Hasta): one is sent for each star of the ring
        static void tie(MagicMesh m, float t, float dur, float len, boolean dark) {
            tone(dark); float run = ease((t + 0.4f) / 3.5f), end = smooth((t - dur + 4) / 4), k = 1 - end, wake = 1 + 0.9f * (float) Math.exp(-t * 0.35f), load = smooth(t / Math.min(9, dur)); float x = len * run;
            sun(m, 0, 0, 0, (0.34f + 0.10f * load) * wake * k + 0.001f, t, 11, k, -99, 60); if (len < 0.3f) return;
            for (int o = 0; o < 3; o++) { for (int i = 0; i <= 14; i++) { float f = i / 14f, shake = o == 0 ? 0 : 0.07f * sin(f * 21 + t * 1.9f + o * 2) * sin(3.1416f * f) * (1.6f - load); m.point(x * f, shake, shake * (o == 1 ? 1 : -1), o == 0 ? 0.17f + 0.10f * load : o == 1 ? 0.045f : 0.028f, alpha(o == 0 ? D : o == 1 ? WHITE : G[2], k * (o == 0 ? 0.8f : 1))); } m.ribbon(SOFT, true, 0, 0.5f); }
            for (int i = 0; i < 4; i++) { float f = frac(t * 0.12f + i / 4f); if (f > run) continue; tail(m, len * f, 0, 0, 1, 0, 0, Math.min(0.9f, len * f), 0.13f, alpha(i % 2 == 0 ? G[1] : S, k)); mote(m, len * f, 0, 0, 0.11f, alpha(WHITE, k)); }
            if (dark) for (int i = 0; i < 9; i++) { float f = (i + 0.6f) / 9.4f, on = ease((run - f) * 5), a = i * 2.4f; if (on > 0) needle(m, len * f, 0, 0, 0.45f, sin(a) * 0.9f, cos(a) * 0.9f, 0.34f * on * k, 0.05f, alpha(D, k), alpha(G[1], k)); }
            float q = clamp((t - dur + 5) / 5); if (q > 0) for (int i = 0; i < 10; i++) { float f = (i + rnd(i, 631)) / 10, a = i * 2.4f; mote(m, len * f, sin(a) * 0.5f * q - 0.5f * q * q, cos(a) * 0.5f * q, 0.09f * (1 - q), i % 2 == 0 ? G[1] : A); }
        }

        // ------------------------------------------------------------------ Scutum: between the stars hangs a pane of night sky, deep as a window; +x is its normal, half = half its width
        static void wall(MagicMesh m, float t, float dur, float half, float high, boolean dark) {
            tone(dark); float grow = ease((t - 1.5f) / 6), end = clamp((t - dur + 10) / 10), left = 1 - smooth(end * 1.6f), h = high / 2, beat = 0.5f + 0.5f * sin(t * 0.16f), hitch = (float) Math.exp(-Math.max(0, t - 5) * 0.25f) * smooth(t - 4.5f);
            int cols = 6, rows = 4; for (int i = 0; i < cols; i++) for (int j = 0; j < rows; j++) {                              // the sky in the frame, in slabs; at the end they tip and fall
                float cz = mix(-half, half, (i + 0.5f) / cols), cy = mix(-h, h, (j + 0.5f) / rows), d = Math.max(Math.abs(cz) / half, Math.abs(cy) / h), in = clamp((grow * 1.5f - (1 - d)) * 3), go = clamp(end * 1.7f - 0.7f * rnd(i * 5 + j, 641)); if (in <= 0 || go >= 1) continue;
                float w = half / cols * (1 - go * 0.5f), v = h / rows * (1 - go * 0.5f), tip = go * (1 + 2 * rnd(i + j * 7, 642)) * (i % 2 == 0 ? 1 : -1), y = cy - 3.0f * go * go, ct = cos(tip), st = sin(tip), X = 1.2f * go * (rnd(i * 3 + j, 643) - 0.5f);
                for (int o = 0; o < 3; o++) { float dx = X + (o == 1 ? -0.22f : o == 2 ? 0.05f : 0); for (int k = 0; k < 4; k++) { float a = k == 1 || k == 2 ? w : -w, b = k > 1 ? -v : v; Q[k * 5] = dx + st * b; float py = clamp(Math.abs((cy + b) / h)), pz = clamp(Math.abs((cz + a) / half)); Q[k * 5 + 1] = y + (ct * b + cy) * (1 - 0.17f * py * (1 - pz * pz)) - cy; Q[k * 5 + 2] = (cz + a) * (1 - 0.15f * pz * (1 - py * py)); Q[k * 5 + 3] = Q[k * 5 + 4] = 0.5f; }
                    if (o == 0) { int e = alpha(blend(dark ? 0xFF05020F : NIGHT, D, 0.35f * d), 0.80f * in * (1 - go)); C4[0] = C4[1] = C4[2] = C4[3] = e; m.face(SOFT, false, Q, C4); }
                    else if (o == 1) { int e = alpha(G[1], in * (1 - go)); cell(m, 1024 + i * 85, 384 + j * 128, 85, 128, e, e, e, e); } else { int e = alpha(blend(D, A, 0.45f + 0.3f * beat), 0.85f * in * (1 - go)); cell(m, 1184 + i * 114, 30 + (rows - 1 - j) * 80, 114, 80, e, e, e, e); } }
            }
            for (int i = 0; i < 4; i++) { float z0 = i == 0 || i == 3 ? -half : half, z1 = i == 0 || i == 1 ? half : -half, y0 = i < 2 ? h : -h, y1 = i == 1 || i == 2 ? -h : h; float q = ease((t + 0.3f) / 4) * (1 - smooth(end * 2)); for (int o = 0; o < 3; o++) { for (int j = 0; j <= 12; j++) { float f = q * j / 12, bow = 4 * f * (1 - f), Y = mix(y0, y1, f), Z = mix(z0, z1, f); if (y0 == y1) Y *= 1 - 0.17f * bow; else Z *= 1 - 0.15f * bow; m.point(o == 2 ? 0.1f + 0.08f * sin(f * 9 + t * 0.3f) : 0, Y + (o == 2 ? 0.07f * sin(f * 13 - t * 0.4f) : 0), Z + (o == 2 ? 0.07f * cos(f * 13 - t * 0.4f) : 0), o == 0 ? 0.20f : o == 1 ? 0.055f : 0.03f, alpha(o == 0 ? A : o == 1 ? WHITE : S, left * (o == 0 ? 0.7f : 1))); } m.ribbon(SOFT, true, 0, 0.5f); }
                if (dark) for (int j = 0; j < 7; j++) { float f = (j + 0.5f) / 7, on = ease((t - 7 - j * 0.5f) / 4) * left, oy = i == 0 ? 1 : i == 2 ? -1 : 0, oz = i == 1 ? 1 : i == 3 ? -1 : 0, s = 0.5f * (j % 2 == 0 ? 1 : -1); needle(m, 0, mix(y0, y1, f) * (oy != 0 ? 1 - 0.68f * f * (1 - f) : 1), mix(z0, z1, f) * (oz != 0 ? 1 - 0.60f * f * (1 - f) : 1), 0.35f, oy + (oy == 0 ? s : 0), oz + (oz == 0 ? s : 0), (0.30f + 0.35f * rnd(j + i * 7, 645)) * on, 0.09f, alpha(D, on), alpha(G[1], on)); } }
            for (int i = 0; i < 9; i++) { wy[i] = h * 0.80f * NET[i * 2 + 1]; wz[i] = half * 0.82f * NET[i * 2]; }                 // the picture of stars before it: a crown or a thorned crown
            for (int i = 0; i < 9; i++) { int j = (i + 1) % 9; float on = smooth((t - 5 - 0.7f * i) / 2) * left; line(m, 0.32f, wy[i], wz[i], 0.32f, wy[j], wz[j], 0.028f, i % 2 == 0 ? A : S, on); line(m, 0.32f, wy[i], wz[i], 0.32f, wy[i] * 0.4f, wz[i] * 0.4f, 0.014f, D, on * 0.6f); float s = (i % 2 == 0 ? 0.30f : 0.20f) * (0.85f + 0.3f * sin(t * 0.3f + i * 2)); m.sprite(SOFT, true, 0.32f, wy[i], wz[i], s * 1.3f * on, 0, alpha(A, 0.35f)); card(m, 0.33f, wy[i], wz[i], s * 1.1f * on, i + t * 0.03f, 0, 0, 512, G[1]); }
            for (int i = 0; i < 4; i++) sun(m, 0.05f, i < 2 ? h : -h, i % 2 == 0 ? half : -half, (0.19f + 0.10f * hitch) * left + 0.001f, t, 20 + i, left, -99, 36); if (dark) sun(m, 0.1f, h + 0.55f, 0, (0.36f + 0.2f * hitch) * left + 0.001f, t, 29, left, -99, 48);
            rays(m, 0.4f, 0, 0, 0.5f, t - 5, 5, 26, 647);
            for (int i = 0; i < 26; i++) { float f = frac(rnd(i, 648) + t * 0.012f); mote(m, 0.2f + 0.7f * rnd(i, 649), mix(h, -h, f), half * (2 * rnd(i, 650) - 1), 0.05f + 0.04f * rnd(i, 651), alpha(i % 3 == 0 ? S : G[2], left * grow * sin(3.1416f * f))); }
            if (end > 0.12f) { rays(m, 0, 0, 0, 1.1f, (end - 0.12f) * 10, 7, 24, 653); dust(m, 0, 0, 0, -h - 0.5f, 0.12f, (end - 0.12f) * 10, 9, 20, 655); }
        }
        private static final int[] C4 = new int[4]; private static final float[] wy = new float[9], wz = new float[9], NET = {0, 1, 0.42f, 0.42f, 1, 0.55f, 0.72f, -0.15f, 0.70f, -0.90f, 0, -0.55f, -0.70f, -0.90f, -0.95f, 0.10f, -0.45f, 0.45f};

        // ------------------------------------------------------------------ Hasta: the overloaded stars go off as one spear. It is through at once (the blow is at 0); what it tore stays open for a moment
        static void hasta(MagicMesh m, float t, float dur, float len, float p, boolean dark) {
            tone(dark); float s = 0.62f * p, go = ease((t + 0.35f) / 2.2f), x = mix(2, len, go), out = clamp((t - 6) / (dur - 6.5f)), k = 1 - smooth(out), from = mix(0, len, out * out * 0.9f);
            for (int o = 0; o < 6; o++) { float w = s * (o == 0 ? 2.0f : o == 1 ? 1.3f : o == 2 ? 0.8f : o == 3 ? 0.60f : o == 4 ? 0.22f : 0.10f) * (1 - 0.6f * out); int c = o == 0 ? alpha(NIGHT, 0.75f) : o == 1 ? alpha(D, 0.6f) : o == 2 ? alpha(A, 0.6f) : o == 3 ? A : o == 4 ? G[2] : WHITE; if (dark && o == 5) c = 0xFF05020F;
                for (int i = 0; i <= 14; i++) { float f = i / 14f, X = mix(from, x, f); m.point(X, 0, 0, w * smooth(f * 7) * (0.85f + 0.15f * sin(X * 1.3f - t * 2 + o)), alpha(c, (c >>> 24) / 255f * k)); } m.ribbon(SOFT, o != 0 && !(dark && o == 5), 0, 0.5f); }
            threads(m, from, x, 0.8f * s, t, 3, k); for (int o = 0; o < 6; o++) { float a = o * 1.047f + 0.4f, f = 0.12f + 0.75f * rnd(o, 669); tail(m, mix(from, x, f + 0.12f * go), sin(a) * 0.34f * s, cos(a) * 0.34f * s, 1, 0, 0, len * 0.30f, 0.16f * s, alpha(o % 2 == 0 ? A : G[1], k)); }
            for (int i = 0; i < 5; i++) { float q = (t - 0.3f - 0.5f * i) / 7; if (q <= 0 || q >= 1) continue; float X = len * (0.10f + 0.2f * i), R = s * (0.7f + 2.6f * ease(q)); for (int o = 0; o < 2; o++) { for (int j = 0; j <= 28; j++) { float a = TAU * j / 28; m.point(X + 0.8f * q, sin(a) * R, cos(a) * R, o == 0 ? 0.20f : 0.045f, alpha(o == 0 ? A : G[1], (1 - q) * 0.8f)); } m.ribbon(SOFT, true, 0, 0.5f); } }
            if (t < 7) { float K = 1 - smooth((t - 2.5f) / 4.5f), L = 5.5f * s; for (int b = 0; b < 4; b++) for (int e = 0; e < 2; e++) { float a = b * 1.5708f + 0.6f + t * 0.3f, y = sin(a), z = cos(a), W = 0.62f * s; X3(m, x + 1.2f * s, 0, 0, x - L * 0.25f, y * W, z * W, x - L, 0, 0, alpha(e == 0 ? A : WHITE, K * (e == 0 ? 0.8f : 0.6f)), e == 0 ? 1.25f : 0.7f); }      // the blade of the spear, four edges
                m.sprite(SOFT, true, x, 0, 0, 2.6f * s * K, 0, alpha(A, K)); sun(m, x - 0.4f, 0, 0, 0.55f * s * K + 0.001f, t, 31, K, -99, 70); }
            for (int i = 0; i < 30; i++) { float f = rnd(i, 661), X = len * f, T = t - 0.4f - 1.6f * f, a = i * 2.4f, R = s * (0.3f + 0.16f * T); if (T < 0 || T > 14) continue; if (i % 3 == 0) tail(m, X + 0.4f * T, sin(a) * R, cos(a) * R, 1, 0.3f * sin(a), 0.3f * cos(a), 1.5f * (1 - T / 14), 0.10f, alpha(S, 1 - T / 14)); else mote(m, X, sin(a) * R - 0.004f * T * T, cos(a) * R, 0.11f * (1 - T / 18), alpha(i % 2 == 0 ? G[1] : A, 1 - T / 14)); }
            float T = t - 1.4f; rays(m, len, 0, 0, 1.0f * p, T, 8, 34, 663); rays(m, 0, 0, 0, 0.8f * p, t, 5, 22, 665); if (T > 0) { card(m, len, 0, 0, p * (0.6f + 3.2f * ease(T / 9)), 0, 832, 704, 192, alpha(G[2], 1 - clamp(T / 9))); dust(m, len, 0, 0, -1.5f, 0.17f, T, dur - 2, 30, 667); if (dark) { m.sprite(SOFT, false, len, 0, 0, 2.6f * p * (1 - clamp(T / 14)), 0, 0xFF05020F); card(m, len, 0, 0, 2.2f * p * (1 - 0.5f * clamp(T / 14)), t * 0.06f, 832, 704, 192, alpha(G[1], 1 - clamp(T / 14))); } }
        }
        /** One edge of a blade: tip, side, butt; wide = how far it spreads. */
        private static void X3(MagicMesh m, float ax, float ay, float az, float bx, float by, float bz, float cx, float cy, float cz, int c, float wide) { Q[0] = ax; Q[1] = ay; Q[2] = az; Q[5] = bx; Q[6] = by * wide; Q[7] = bz * wide; Q[10] = cx; Q[11] = cy; Q[12] = cz; Q[15] = mix(ax, cx, 0.4f); Q[16] = 0; Q[17] = 0; for (int k = 0; k < 4; k++) Q[k * 5 + 3] = 0.5f; Q[4] = 0.5f; Q[9] = 0.92f; Q[14] = 0.5f; Q[19] = 0.5f; C4[0] = C4[1] = C4[2] = C4[3] = c; m.face(SOFT, true, Q, C4); }

        // ------------------------------------------------------------------ Flagellum: a whip of light runs from star to star. Each leg is sent by itself; it cracks at 4, 8 and 12, when it hurts
        static void lash(MagicMesh m, float t, float dur, float len, boolean dark) {
            tone(dark); float run = ease((t + 0.4f) / 3.2f), left = 1 - smooth((t - 13) / (dur - 14)), beat = t % 4, crack = t >= 4 && t < 16 ? (float) Math.exp(-beat * 0.9f) : 0, own = mine(m, 0, 0, 0, 3), wild = (t < 12.2f ? 0.40f + 0.75f * smooth(beat / 2.2f) * (1 - smooth((beat - 2.6f) / 1.3f)) : 0.15f) * Math.min(1.2f, 0.25f * len), side = ((int) (t / 4)) % 2 == 0 ? 1 : -1, end = clamp((t - 13) / (dur - 13));
            for (int o = 0; o < 4; o++) { for (int i = 0; i <= 26; i++) { float f = i / 26f, g = Math.min(f, run), hump = (float) Math.exp(-(f - beat / 3.4f) * (f - beat / 3.4f) * 22), w = (sin(f * 7 - t * 1.4f) * 0.35f + hump) * wild * sin(3.1416f * f), Y = w - 1.2f * end * end * sin(3.1416f * f), Z = side * w * 0.9f + 0.25f * wild * sin(f * 11 + t) * sin(3.1416f * f); wx[i] = len * g; ly[i] = Y; lz[i] = Z;
                    float W = (o == 0 ? 0.42f : o == 1 ? 0.20f : o == 2 ? 0.065f : 0.04f) * (1 + 0.4f * crack) * (own < 1 ? smooth((len * g - 0.6f) / 2.5f) : 1), a = f * 30 - t; if (o == 3) { Y += 0.16f * sin(a); Z += 0.16f * cos(a); } m.point(len * g, Y, Z, W, alpha(o == 0 ? NIGHT : o == 1 ? D : o == 2 ? blend(G[1], WHITE, crack) : S, left * (o == 0 ? 0.6f : o == 1 ? 0.85f : 1))); } m.ribbon(SOFT, o != 0, 0, 0.5f); }
            for (int i = 2; i < 26; i += 2) { if (i / 26f > run || own < 1 && wx[i] < 2) continue; float s = (0.13f + 0.05f * (i % 4)) * (1 + 0.9f * crack) * left; m.sprite(SOFT, true, wx[i], ly[i], lz[i], s * 1.6f, 0, alpha(A, 0.4f * left)); card(m, wx[i], ly[i], lz[i], s * 1.5f, i + t * 0.1f, 0, 0, 512, alpha(G[2], left)); if (dark) { float a = i * 2.4f + t * 0.1f; needle(m, wx[i], ly[i], lz[i], 0.5f, sin(a) * 0.87f, cos(a) * 0.87f, 0.55f * left, 0.07f, alpha(D, left), alpha(G[1], left)); } }
            sun(m, len, 0, 0, (0.22f + 0.13f * crack) * left * run + 0.001f, t, 41, left, -99, 56);
            if (t >= 4 && t < 16) { int c = (int) (t / 4); rays(m, len, 0, 0, 0.52f, beat, 3.9f, 18, 670 + c); for (int i = 0; i < 12; i++) { float f = (i + rnd(i, 671 + c)) / 12, a = i * 2.4f + c, l = 1.1f * (1 - beat / 4), R = 0.2f + 0.45f * beat; if (own < 1 && f * len < 2) continue; tail(m, len * f + 0.3f * R, sin(a) * R, cos(a) * R, 0.5f, sin(a), cos(a), l, 0.10f, alpha(i % 3 == 0 ? S : A, 1 - beat / 4)); } }
            dust(m, len * 0.5f, 0, 0, -1.5f, 0.10f, t - 13, 10, 22, 677); for (int i = 0; i < 14 && end > 0; i++) { float f = (i + rnd(i, 678)) / 14; mote(m, len * f, -1.2f * end * end * (0.3f + rnd(i, 679)), 0.5f * end * sin(i * 2.4f), 0.10f * (1 - end), i % 2 == 0 ? G[1] : A); }
        }
        private static final float[] wx = new float[27], ly = new float[27], lz = new float[27];

        // ------------------------------------------------------------------ Never Never Land and Black Neverland: no shell round it. The sky comes down over the place, stars walk its edge, light stands on the ground
        static void neverland(MagicMesh m, float t, float dur, float r, boolean dark) {
            tone(dark); int n = dark ? 5 : 8, hop = dark ? 2 : 3; float end = clamp((t - dur + 14) / 13), left = 1 - smooth(end), on = ease((t + 0.4f) / 10), R = r * on, high = 6.2f + 3 * (1 - on) + 4 * end * end, beat = dark ? t % 20 : 20 + t, pulse = dark && t > 1 ? (float) Math.exp(-beat * 0.22f) : (float) Math.exp(-Math.max(0, t - 9) * 0.2f) * smooth((t - 7) / 2), spin = t * (dark ? -0.012f : 0.016f);
            m.sign(SOFT, false, 0, 0.02f, 0, 0, 1, 0, R * 1.5f, 0, alpha(dark ? 0xFF05020F : NIGHT, (dark ? 0.92f : 0.75f) * left)); m.sign(SOFT, true, 0, 0.03f, 0, 0, 1, 0, R * 1.35f, 0, alpha(D, (0.45f + 0.3f * pulse) * left)); floor(m, 0, 0.05f, 0, R * 1.08f, spin, 832, 704, 192, alpha(G[2], 0.8f * left)); floor(m, 0, 0.045f, 0, R * 0.9f, spin * 3, 1024, 384, 512, alpha(G[1], left)); floor(m, 0, 0.047f, 0, R * 0.55f, 2 - spin * 3, 1024, 384, 512, alpha(S, left));
            m.sign(SOFT, false, 0, high + 1.0f, 0, 0, 1, 0, R * 1.35f, 0, alpha(dark ? 0xFF05020F : NIGHT, 0.9f * left)); m.sign(SOFT, false, 0, high + 0.9f, 0, 0, 1, 0, R * 1.0f, 0, alpha(dark ? 0xFF05020F : NIGHT, 0.85f * left)); m.sign(SOFT, true, 0, high + 0.8f, 0, 0, 1, 0, R * 1.3f, 0, alpha(D, 0.5f * left));
            m.sign(GALAXY, true, 0, high + 0.6f, 0, 0, 1, 0, R * 0.98f, spin * 1.6f, alpha(blend(D, S, 0.5f), 0.85f * left)); m.sign(GALAXY, true, 0, high + 0.2f, 0, 0, 1, 0, R * 0.62f, 2 + spin * 2.5f, alpha(G[2], 0.7f * left));
            for (int i = 0, c = m.some(70, 26); i < c; i++) { float a = i * 2.39996f + spin * (1 + rnd(i, 691)), d = R * 0.95f * (float) Math.sqrt((i + 0.5f) / c), tw = 0.7f + 0.3f * sin(t * 0.3f + i * 1.7f); mote(m, cos(a) * d, high + 1.3f * (rnd(i, 692) - 0.3f), sin(a) * d, (0.07f + 0.20f * rnd(i, 693) * rnd(i, 694) * 2) * tw, alpha(i % 4 == 0 ? WHITE : i % 4 == 1 ? S : i % 4 == 2 ? A : G[1], left)); }
            for (int i = 0; i < n; i++) { float a = TAU * i / n + spin * 2, a2 = TAU * ((i + hop) % n) / n + spin * 2, rise = ease((t - 0.6f * i) / 9), y = mix(high, 1.15f + 0.35f * sin(t * 0.09f + i * 2), rise) + 5 * end * end, x = cos(a) * R, z = sin(a) * R, x2 = cos(a2) * R, z2 = sin(a2) * R, q = ease((t - 9 - 0.5f * i) / 5), k = left * (0.6f + 0.6f * pulse);
                sun(m, x, y, z, (0.46f + 0.15f * pulse) * left + 0.001f, t, 50 + i, left, 0, 48); line(m, x, 0.09f, z, mix(x, x2, q), 0.09f, mix(z, z2, q), 0.05f, i % 2 == 0 ? A : S, q > 0 ? clamp(k) : 0);
                for (int o = 0; o < 3; o++) { float w = o == 0 ? 0.75f : o == 1 ? 0.30f : 0.05f; m.point(x, 0.05f, z, w * 1.4f, alpha(o == 0 ? D : o == 1 ? A : WHITE, 0.55f * left * rise)); m.point(x, y, z, w * 0.7f, alpha(o == 0 ? D : o == 1 ? A : WHITE, 0.5f * left * rise)); m.point(x, high, z, w, alpha(o == 0 ? D : S, 0.05f)); m.ribbon(SOFT, true, 0, 0.5f); }
                m.sign(SOFT, true, x, 0.06f, z, 0, 1, 0, 1.5f, 0, alpha(A, 0.8f * left * rise)); }
            for (int i = 0, c = m.some(80, 30); i < c; i++) { float life = 30 + 20 * rnd(i, 695), q = frac(t / life + rnd(i, 696)), a = i * 2.39996f + spin * 4 + q, d = R * (float) Math.sqrt(rnd(i, 697)); if (t < life * (dark ? q : 1 - q) * 0.5f) continue; float y = high * (dark ? q : 1 - q); mote(m, cos(a) * d, y + 0.05f, sin(a) * d, 0.05f + 0.08f * rnd(i, 698), alpha(i % 3 == 0 ? S : i % 3 == 1 ? G[1] : A, left * sin(3.1416f * q) * (mine(m, cos(a) * d, y, sin(a) * d, 3)))); }
            for (int i = 0; i < 7; i++) { float T = frac(t / 34 + i / 7f) * 34, a = i * 2.4f + (int) (t / 34 + i / 7f), d = R * (0.35f + 0.5f * rnd(i, 699)), f = T / 8; if (t < 8 || f > 1 || end > 0) continue; float y = high * (1 - f); tail(m, cos(a) * d - 2 * (1 - f), y, sin(a) * d, 2, -high, 0, 2.6f, 0.20f, alpha(i % 2 == 0 ? G[2] : S, sin(3.1416f * Math.min(1, f + 0.1f)))); if (f > 0.85f) rays(m, cos(a) * d, 0.15f, sin(a) * d, 0.3f, (f - 0.85f) * 8, 2, 8, 701 + i); }     // now and then one of the small ones comes down
            float w = dark ? beat / 11 : (t - 8) / 14; if (w > 0 && w < 1 && t > 1) for (int o = 0; o < 2; o++) floor(m, 0, 0.10f + 0.01f * o, 0, R * (0.15f + (1.05f - 0.15f * o) * ease(w)), o, 832, 704, 192, alpha(o == 0 ? G[1] : S, left * (1 - w)));
            if (dark) {                                                                                                            // the black sun: a hole in the sky with a burning rim, its light goes inward
                float b = 1.55f * r / 8 * on * (1 + 0.12f * pulse) * left; float y = high - 0.7f; card(m, 0, y, 0, b * 3.4f, t * 0.01f, 512, 0, 512, alpha(G[3], left)); card(m, 0, y, 0, b * 2.5f, -t * 0.014f, 0, 0, 512, alpha(G[2], left)); m.sprite(SOFT, true, 0, y, 0, b * 3, 0, alpha(D, 0.8f * left)); disc(m, 0, y, 0, b, 0xFF08030F); card(m, 0, y, 0, b * 1.28f, t * 0.03f, 832, 704, 192, alpha(WHITE, left)); card(m, 0, y, 0, b * 1.42f, -t * 0.02f, 832, 704, 192, alpha(G[2], left));
                for (int i = 0; i < 18; i++) { float q = frac(t * 0.05f + rnd(i, 705)), a = i * 2.4f + q * 1.6f, d = R * 0.9f * (1 - q); tail(m, cos(a) * d, mix(0.6f, y, q * q), sin(a) * d, -cos(a + 0.9f), 0.5f + q, -sin(a + 0.9f), 1.4f * (1 - q * 0.6f), 0.11f, alpha(i % 3 == 0 ? S : A, left * on * sin(3.1416f * q) * mine(m, cos(a) * d, 1.6f, sin(a) * d, 6))); }
            } else sun(m, 0, high - 0.5f, 0, (0.85f + 0.3f * pulse) * on * left + 0.001f, t, 71, left, -99, 90);
            rays(m, 0, high - 0.4f, 0, 1.6f, t - dur + 9, 8, 30, 709);
        }
    }
}
