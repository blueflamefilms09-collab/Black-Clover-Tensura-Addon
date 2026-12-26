package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import com.newuniverse.nusmp.vfx.client.follower.magic.WhiteHuntModels.Shape;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * The bodies of ice in White Hunt: the three wolves and the great jaw round the field, meshes from Blender ({@link WhiteHuntModels}) with the firm picture {@link MagicMesh#ICE}. A light burns in the wolves' chests and climbs in the teeth:
 * every point is as bright as your line of sight passes near it, and the cracks of the ice light up first. No allocation per frame. Render thread only.
 */
final class WhiteHuntPack {
    private static final float TAU = 6.2832f, RUN = 10.1f, R = 12;
    private static final int LIGHT = 0xFFE6FDFF, CYAN = 0xFF6FE0FF;
    /** The ice from its depth to its snow, then the nose. */
    private static final int[] TONES = {0xFF1648BC, 0xFF1E60D8, 0xFF2C80EC, 0xFF3E9CF6, 0xFF58B6FC, 0xFF76CCFF, 0xFF96DEFF, 0xFFB8EEFF, 0xFFCDF1FF, 0xFFE8F8FF, 0xFF0B1E52};
    /** How much of the light inside comes through each kind of ice: little through fur, all of it through the cracks. */
    private static final float[] CLEAR = {0.20f, 0.75f, 1, 0.40f, 0.45f, 0.20f, 0, 0, 1, 1};
    /** The teeth from the middle of a jaw backwards: two small ones, the great one, two broad ones. Height, half width, broad or not. */
    private static final float[] TALL = {2.5f, 3.1f, 5.5f, 2.7f, 3.5f}, WIDE = {0.38f, 0.44f, 0.64f, 0.56f, 0.66f};
    private static final float[] lit = new float[256], n = new float[3], p = new float[3], c = new float[3];
    private static final int[] col = new int[256];

    private WhiteHuntPack() {}

    /** Where wolf k is on its ring. */
    static float path(float t, int k) { return -0.056f * t + TAU * k / 3 + 0.5f; }
    /** How far it is in its stride, 0 to 8. */
    private static float stride(float t, int k) { return frac((t * 0.62f + k * 2) / TAU) * 8; }

    /** Between the 8 moments: a soft curve through them. */
    private static float at(float[] a, int points, int i, float w) {
        int f = (int) w & 7, s = points * 3;
        float u = w - (int) w, x = a[(f + 7 & 7) * s + i], y = a[f * s + i], z = a[(f + 1 & 7) * s + i], q = a[(f + 2 & 7) * s + i];
        return y + 0.5f * u * (z - x + u * (2 * x - 5 * y + 4 * z - q + u * (3 * (y - z) + q - x)));
    }

    /** From the wolf's own space to the field: his back follows the ring and he leans into the turn. */
    private static void put(float[] out, int i, float a, float size, float x, float y, float z) {
        float r = RUN - x * size - 0.10f * y, g = a - z * size / RUN;
        out[i] = cos(g) * r; out[i + 1] = y * size; out[i + 2] = sin(g) * r;
    }

    /** A place on wolf k that moves with it: its nose, an eye, a spot over its back. */
    static void spot(float[] of, float t, int k, float[] out) { float w = stride(t, k); put(out, 0, path(t, k), 1, at(of, 1, 0, w), at(of, 1, 1, w), at(of, 1, 2, w)); }

    static void wolf(MagicMesh m, float t, int k) {
        float from = 12 + 3 * k, g = ease((t - from) / 7), left = smooth((t - from) / 6) * (1 - clamp((t - 66.5f - k) / 1.5f)), w = stride(t, k), a = path(t, k), size = (0.6f + 0.4f * g) * (1 - 0.3f * ease((t - 63 - k) / 4));
        if (t < from || left <= 0.02f) return;
        Shape s = WhiteHuntModels.WOLF;
        for (int i = 0; i < s.now.length; i += 3) put(s.now, i, a, size, at(s.at, s.points, i, w), at(s.at, s.points, i + 1, w), at(s.at, s.points, i + 2, w));
        spot(WhiteHuntModels.CORE, t, k, c);
        float beat = 0.86f + 0.14f * sin(t * 0.62f + k * 2);
        for (int i = 0; i < s.points; i++) {                                   // the light sits inside him: how near to it do you look through this point
            float x = s.now[i * 3] - m.eye(0), y = s.now[i * 3 + 1] - m.eye(1), z = s.now[i * 3 + 2] - m.eye(2), X = c[0] - m.eye(0), Y = c[1] - m.eye(1), Z = c[2] - m.eye(2), d = (sq(y * Z - z * Y) + sq(z * X - x * Z) + sq(x * Y - y * X)) / Math.max(0.01f, sq(x) + sq(y) + sq(z));
            lit[i] = beat * (float) Math.exp(-d / 0.50f) * clamp(2.2f - (float) Math.sqrt(sq(x - X) + sq(y - Y) + sq(z - Z)));
            col[i] = alpha(TONES[s.tone[i]], left);
        }
        faces(m, s, 0.8f);
        for (int f = 0; f < s.faces; f++) if (s.kind[f] == WhiteHuntModels.EYE) {        // burning eyes, their light drawn back by the speed; the far one stays behind his head
            float see = turned(m, s, f);
            if (see <= 0) continue;
            int o = f * 4, i = s.face[o] * 3, j = s.face[o + 2] * 3;
            float b = left * g * smooth(see * 4), dx = -sin(a), dz = cos(a), x = (s.now[i] + s.now[j]) / 2, y = (s.now[i + 1] + s.now[j + 1]) / 2, z = (s.now[i + 2] + s.now[j + 2]) / 2;
            m.sprite(SOFT, true, x + n[0] * 0.05f, y + n[1] * 0.05f, z + n[2] * 0.05f, 0.32f, 0, alpha(CYAN, 0.75f * b));
            m.streak(SOFT, true, x + n[0] * 0.05f - dx * 0.1f, y + n[1] * 0.05f + 0.03f, z + n[2] * 0.05f - dz * 0.1f, dx * 0.95f, 0.12f, dz * 0.95f, 0.10f, alpha(LIGHT, 0.9f * b), alpha(CYAN, 0.1f * b));
        }
        for (int q = 0, many = m.some(12, 6); q < many; q++) {                    // snow blows off his mane, back and tail and stays behind in the air, where the breath trails run
            float e = frac(t * 0.115f + q / (float) many), h = rnd(q, k + 71), z = 1.0f - 2.8f * h, b = path(t - 8.7f * e, k) - z / RUN, r = RUN + (rnd(q, 72) - 0.5f) * (0.3f + 1.2f * e), y = 2.25f - 0.35f * h + 0.55f * e + 0.2f * sin(q * 2.4f + 5 * e), gone = left * g * clamp(e * 8) * (1 - e);
            if (q % 3 == 0) m.sprite(CLOUD, true, cos(b) * r, y, sin(b) * r, 0.30f + 0.8f * e, q + 2 * e, alpha(PALE_BLUE, 0.45f * gone));
            else m.streak(SOFT, true, cos(b) * r, y, sin(b) * r, -sin(b) * 0.55f * (1 - e), 0.14f, cos(b) * 0.55f * (1 - e), 0.10f + 0.08f * h, alpha(CYAN, 0.5f * gone), alpha(LIGHT, gone));
        }
        float ex = m.eye(0) - c[0], ey = m.eye(1) - c[1], ez = m.eye(2) - c[2], l = 0.6f / Math.max(0.6f, (float) Math.sqrt(sq(ex) + sq(ey) + sq(ez)));
        m.sprite(SOFT, true, c[0] + ex * l, c[1] + ey * l, c[2] + ez * l, 0.9f, 0, alpha(CYAN, 0.13f * beat * left));      // what shines out through the ice
    }

    private static float back(float x) { x = clamp(x) - 1; return 1 + 2.70158f * x * x * x + 1.70158f * x * x; }
    /** How far tooth k is out of the ground. */
    private static float out(float t, int k) { return back((t - 3 - 0.45f * k) / 7) * (1 - ease((t - 64 - (k * 5) % 7) / 7)); }

    /** Two rows of teeth that face each other, one before her and one behind: the jaws of winter, shut round the field. */
    static void jaw(MagicMesh m, float t) {
        float bite = smooth((t - 14) / 42);
        for (int k = 0; k < 16; k++) {
            float a = TAU * k / 16, g = out(t, k), u = t - 3 - 0.45f * k, sway = rnd(k, 61) - 0.5f;
            if (g <= 0.01f) continue;
            gum(m, t, k, a);
            int d = Math.abs(k % 8 - 4);
            Shape s = d < 3 ? WhiteHuntModels.CANINE : WhiteHuntModels.MOLAR;
            float h = TALL[d] * (0.92f + 0.16f * rnd(k, 62)), w = WIDE[d], lean = 0.02f + 0.10f * bite + 0.10f * sway, C = cos(a), S = sin(a), climb = frac(t / 24 - k * 0.0625f + 0.4f) * 1.7f - 0.25f, up = clamp((u - 2) / 6);
            for (int i = 0, j = 0; i < s.points; i++, j += 3) {
                float y = s.at[j + 1], Y = h * (y * (0.45f + 0.55f * g) - 1.02f * (1 - Math.min(1, g))), in = (s.at[j + 2] + 0.15f) * w + lean * y * h, along = s.at[j] * w + sway * 0.28f * y * y * h * (d == 2 ? 0.3f : 1), r = R - in;
                s.now[j] = C * r - S * along; s.now[j + 1] = Y; s.now[j + 2] = S * r + C * along;
                float q = (y - climb) / (y < climb ? 0.34f : 0.16f);
                lit[i] = up * Math.max(0.92f * (float) Math.exp(-q * q), 0.26f * (float) Math.exp(-sq((y - 0.05f) / 0.22f)));
                col[i] = TONES[s.tone[i]];
            }
            faces(m, s, 0.75f);
            int tip = s.now.length - 3;
            float f = (u - 5) / 7;
            if (f > 0 && f < 1) m.sprite(SPARK, true, s.now[tip], s.now[tip + 1], s.now[tip + 2], 0.8f * sin(3.1416f * f) * (d == 2 ? 1.2f : 0.7f), 0, CYAN);
            float end = (t - 64.3f - (k * 5) % 7) / 7;
            if (end > 0 && end < 1) for (int i = 0, many = m.some(3, 2); i < many; i++) {                 // it goes down in its own powder
                float o = a + 1.57f + (i - (many - 1) * 0.5f) * 0.5f, e = i - (many - 1) * 0.5f + 0.7f * (rnd(i, k + 66) - 0.5f);
                m.sprite(SMOKE, true, C * R - S * e, 0.55f + 0.5f * end * (1 + rnd(i, k + 67)), S * R + C * e, 0.75f + 0.6f * end, o * 3 + end, alpha(PALE_BLUE, 0.85f * sin(3.1416f * end)));
            }
            if (u > 0 && u < 9) for (int i = 0, many = m.some(5, 3); i < many; i++) {       // the ground breaks: splinters and powder
                float e = clamp((u - i * 0.3f) / 7), o = i * 2.4f + k, far = 0.4f + 1.5f * ease(e), x = C * R + cos(o) * far, z = S * R + sin(o) * far, y = 0.3f + 3.4f * e * (1 - e) * (0.5f + rnd(i, k));
                if (i % 2 == 0) m.sprite(SMOKE, true, x, y * 0.6f, z, 0.5f + 0.9f * e, o + e, alpha(PALE_BLUE, 0.7f * (1 - e)));
                else m.streak(SPARK, true, x, y, z, cos(o) * 0.5f, 0.6f - 1.4f * e, sin(o) * 0.5f, 0.16f, alpha(CYAN, 0.2f * (1 - e)), alpha(LIGHT, 1 - e));
            }
        }
    }
    private static final int PALE_BLUE = 0xFF8FCBFF;

    private static void gum(MagicMesh m, float t, int k, float a) {
        Shape s = WhiteHuntModels.GUM;
        float h = clamp(out(t, k)), deep = 0.36f + 0.84f * WIDE[Math.abs(k % 8 - 4)], wide = (0.8f + 0.35f * rnd(k, 64)) * (0.35f + 0.8f * WIDE[Math.abs(k % 8 - 4)]), tall = (0.85f + 0.5f * rnd(k, 65)) * (0.3f + 0.7f * h);      // as deep as the tooth is
        for (int i = 0, j = 0; i < s.points; i++, j += 3) {
            float g = a + s.at[j] * wide * TAU / 16, r = R - s.at[j + 2] * deep;
            s.now[j] = cos(g) * r; s.now[j + 1] = s.at[j + 1] * tall - 0.6f * (1 - h); s.now[j + 2] = sin(g) * r;
            lit[i] = 0; col[i] = alpha(TONES[s.tone[i]], t < 60 ? 1 : smooth((h - 0.38f) * 3));
        }
        faces(m, s, 0);
    }

    /** How far face f looks towards you (below 0: away); {@link #n} is where it looks. */
    private static float turned(MagicMesh m, Shape s, int f) {
        float[] v = s.now;
        int o = f * 4, a = s.face[o] * 3, b = s.face[o + 1] * 3, d = s.face[o + 2] * 3, e = s.face[o + 3] * 3;
        float ax = v[d] - v[a], ay = v[d + 1] - v[a + 1], az = v[d + 2] - v[a + 2], bx = v[e] - v[b], by = v[e + 1] - v[b + 1], bz = v[e + 2] - v[b + 2];
        n[0] = ay * bz - az * by; n[1] = az * bx - ax * bz; n[2] = ax * by - ay * bx;
        float l = Math.max(1e-6f, (float) Math.sqrt(sq(n[0]) + sq(n[1]) + sq(n[2]))), x = m.eye(0) - v[a], y = m.eye(1) - v[a + 1], z = m.eye(2) - v[a + 2];
        for (int q = 0; q < 3; q++) n[q] /= l;
        return (n[0] * x + n[1] * y + n[2] * z) / Math.max(0.01f, (float) Math.sqrt(sq(x) + sq(y) + sq(z)));
    }

    /** All faces of a shape where its points are now: lit by the sun of the solids, blue in the shade, pale where you see them edge on; and over the parts with light inside, the cracks it shines through. */
    private static void faces(MagicMesh m, Shape s, float shine) {
        float[] v = s.now;
        for (int f = 0; f < s.faces; f++) {
            int o = f * 4, a = s.face[o] * 3;
            float see = turned(m, s, f), vx = m.eye(0) - v[a], vy = m.eye(1) - v[a + 1], vz = m.eye(2) - v[a + 2], far = Math.max(0.01f, (float) Math.sqrt(sq(vx) + sq(vy) + sq(vz)));
            int kind = s.kind[f] & 15;
            if (see < 0) {
                if (kind != WhiteHuntModels.GUM_ICE && s.kind[f] < WhiteHuntModels.SHEET) continue;         // the broken ground is crooked: half of such a face can still be seen when the whole looks away
                see = -see;
                if (kind != WhiteHuntModels.GUM_ICE) for (int q = 0; q < 3; q++) n[q] = -n[q];
            }
            float sun = Math.max(0, n[0] * 0.349f + n[1] * 0.849f + n[2] * 0.399f), rim = 0.40f * (1 - see) * (1 - see), clear = CLEAR[kind];
            boolean eye = kind == WhiteHuntModels.EYE;
            float inner = 0;
            for (int q = 0; q < 4; q++) {
                int i = s.face[o + (q < 2 ? q : 5 - q)], w = o * 2 + (q < 2 ? q : 5 - q) * 2, k = shade(col[i], sun, rim);      // a net wants its second row the other way round
                inner += clear * lit[i];
                m.node(v[i * 3], v[i * 3 + 1], v[i * 3 + 2], s.uv[w], s.uv[w + 1], eye ? col[i] | 0xFFFFFF : blend(k, k & 0xFF000000 | LIGHT & 0xFFFFFF, 0.72f * clear * lit[i]));
            }
            m.net(ICE, false, 2);
            if (eye || shine <= 0 || inner < 0.5f) continue;
            float near = 0.02f / far;
            for (int q = 0; q < 4; q++) {
                int i = s.face[o + (q < 2 ? q : 5 - q)], w = o * 2 + (q < 2 ? q : 5 - q) * 2;
                m.node(v[i * 3] + vx * near, v[i * 3 + 1] + vy * near, v[i * 3 + 2] + vz * near, s.uv[w], s.uv[w + 1], alpha(CYAN, shine * clear * lit[i] * (col[i] >>> 24) / 255f));
            }
            m.net(ICE, true, 2);
        }
    }

    private static int shade(int c, float sun, float rim) {
        int r = (int) ((c >> 16 & 255) * (0.44f + 0.56f * sun)), g = (int) ((c >> 8 & 255) * (0.62f + 0.38f * sun)), b = (int) ((c & 255) * (0.86f + 0.14f * sun));
        return c & 0xFF000000 | (int) (r + (150 - r) * rim) << 16 | (int) (g + (232 - g) * rim) << 8 | (int) (b + (255 - b) * rim);
    }
    private static float sq(float x) { return x * x; }
}
