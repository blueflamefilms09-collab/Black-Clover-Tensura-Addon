package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.ThunderAwakening.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * The sword bond: the light of the sword is blue, the lightning of the cat is violet, and in every picture the two find each other. {@link #meet}: she takes the sword in her hand. {@link #twin}: a cast of the sword leaves its double at her
 * shoulder; {@link #cross}: her next blow is answered by it, two cuts that make one cross. {@link #armour}: the sword comes apart and closes round her as plates. {@link #blade}: awakened, the black thunder coils up the blade.
 * Stage: her feet at 0, she looks at +z, her left is +x. The sword: its grip and which way it points, set before. No allocation per frame, no Minecraft class.
 */
final class SwordBond {
    static final int BLUE = 0xFF45D8F5, PALE = 0xFFD9FBFF, DEEP = 0xFF0C3C6E, STEEL = 0xFFC6D2DE;
    static final float MEET = 26, BORN = 8, CROSS = 17, FLY = 7, LOOSE = 9, LONG = 1.42f;
    /** Set before: the grip, the way the blade points and how long it is from the grip to the tip (the double is always {@link #LONG}). */
    static float gx, gy, gz, dx, dy = 1, dz, len = LONG;
    /** Where the foe's middle is, how far its skin lies before that, how large it is. */
    static float foeY = 1.1f, foeZ = 2.1f, front = 0.3f, foe = 1;
    /** Out of {@link #twin} and {@link #cross}: the double's grip, its way, how solid it is. */
    static final float[] DOUBLE = new float[7];
    /** Set before {@link #cross}, if known: where the double was the moment before (grip and way). */
    static final float[] REST = new float[6];
    static boolean rested;
    private static final float[] P = new float[3], V = new float[10];
    private SwordBond() {}

    private static void along(float f, float out, float a) {                                        // a place on the blade, {@code out} beside it at the angle a
        float l = (float) Math.sqrt(dx * dx + dz * dz), ax = l < 1e-3f ? 1 : dz / l, az = l < 1e-3f ? 0 : -dx / l, bx = dy * az, by = dz * ax - dx * az, bz = -dy * ax, c = cos(a) * out, s = sin(a) * out;
        P[0] = gx + dx * f + ax * c + bx * s; P[1] = gy + dy * f + by * s; P[2] = gz + dz * f + az * c + bz * s;
    }

    // ------------------------------------------------------------------ she takes the sword
    static void meet(MagicMesh m, float t, boolean own) {
        if (t < 0 || t >= MEET) return;
        float in = clamp(t / 7), gone = smooth((t - 18) / 8), up = clamp((t - 8) / 8), k = own ? 0.55f : 1;
        for (int i = 0; i < 16; i++) { float f = i / 15f; along(len * (1 - f), 0.10f * k * sin(PI * f), f * 9); X[i] = P[0]; Y[i] = P[1]; Z[i] = P[2]; }
        thread(m, 16, 0.045f * k, clamp((t - 6) / 4), in, 1, t, BLUE);                               // its light comes down to her hand
        if (!own) {
            for (int i = 0; i < 16; i++) { float f = i / 15f; X[i] = mix(0, gx, f) - 0.20f * sin(PI * f); Y[i] = mix(1.15f, gy, f) + 0.22f * sin(PI * f); Z[i] = mix(0.16f, gz, f) + 0.10f * sin(PI * f); }
            crook(16, 0.05f, 800, t, true); bolt(m, 16, 0.06f, clamp((t - 6) / 4), in, 1, t, LILAC); // hers runs down from the heart
            m.light(0, 1.15f, 0.16f, 0.30f, VIOLET, 1 - smooth((t - 4) / 5));
        }
        if (t > 6.5f) {
            float o = clamp((t - 6.5f) / 6);
            m.light(gx, gy, gz, 0.45f * k, PALE, 1 - o);
            m.wave(gx, gy, gz, dx, dy, dz, 0.75f * k, o, BLUE); m.wave(gx, gy, gz, dx, dy, dz, 0.50f * k, clamp((t - 8) / 6), LILAC);
        }
        if (up > 0) for (int s = 0; s < 2; s++) {                                                    // and both climb the blade together, round each other
            for (int i = 0; i < 22; i++) { float f = i / 21f; along(0.12f + (len - 0.10f) * f, 0.13f * k * (1 - 0.7f * f), f * 11 + s * PI + t * 0.25f); X[i] = P[0]; Y[i] = P[1]; Z[i] = P[2]; }
            if (s == 0) thread(m, 22, 0.050f * k, 0, up, 1 - gone, t, BLUE); else { crook(22, 0.02f * k, 804, t, true); bolt(m, 22, 0.055f * k, 0, up, 1 - gone, t, LILAC); }
        }
        if (t > 15) { along(len + 0.03f, 0, 0); float o = clamp((t - 15) / 8); m.light(P[0], P[1], P[2], 0.36f * k, PALE, 1 - o); glint(m, P[0], P[1], P[2], 0.42f * k * (1 - 0.5f * o), 1 - o); }
    }
    /** A silk thread of light through X, Y, Z. */
    private static void thread(MagicMesh m, int n, float half, float from, float to, float on, float t, int col) {
        if (on <= 0.02f || to <= from) return;
        for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), in = clamp((f - from) * 7 + (from <= 0 ? 1 : 0)) * clamp((to - f) * 7 + (to >= 1 ? 1 : 0)); m.point(X[i], Y[i], Z[i], half * (pass == 0 ? 1.7f : 0.34f) * (0.4f + 0.6f * in), alpha(pass == 0 ? col : PALE, (pass == 0 ? 0.85f : 1) * in * on)); }
            m.ribbon(pass == 0 ? SOFT : RIBBON, true, 1, 0);
        }
    }
    private static void glint(MagicMesh m, float x, float y, float z, float r, float on) {
        if (on <= 0.02f) return;
        m.facing(x, y, z, V);
        for (int k = 0; k < 2; k++) {
            float a = 0.5f + k * PI / 2, l = r * (k == 0 ? 1 : 0.6f), ax = (V[3] * cos(a) + V[6] * sin(a)) * l, ay = (V[4] * cos(a) + V[7] * sin(a)) * l, az = (V[5] * cos(a) + V[8] * sin(a)) * l;
            m.point(x - ax, y - ay, z - az, 0.001f, alpha(BLUE, 0)); m.point(x, y, z, r * 0.10f, alpha(0xFFFFFFFF, on)); m.point(x + ax, y + ay, z + az, 0.001f, alpha(BLUE, 0));
            m.ribbon(RIBBON, true, 1, 0);
        }
    }

    // ------------------------------------------------------------------ Twin Cast
    /** Where the double waits: at her left shoulder, its point at whatever she looks at; for her own eyes in the hand she has free. */
    private static void wait(float clock, boolean own) {
        float bob = 0.035f * sin(clock * 0.16f);
        if (own) { set(0.62f, 1.10f + 0.5f * bob, 0.72f, -0.24f, 0.66f, 0.72f); return; }
        set(0.92f, 1.52f + bob, -0.05f, -0.20f, 0.16f + 0.5f * bob, 0.96f);
    }
    private static void set(float x, float y, float z, float a, float b, float c) { DOUBLE[0] = x; DOUBLE[1] = y; DOUBLE[2] = z; DOUBLE[3] = a; DOUBLE[4] = b; DOUBLE[5] = c; }
    private static void toward(float k, float x, float y, float z, float a, float b, float c) {      // DOUBLE = from here (k 0) to where it is
        for (int i = 0; i < 6; i++) DOUBLE[i] = mix(i == 0 ? x : i == 1 ? y : i == 2 ? z : i == 3 ? a : i == 4 ? b : c, DOUBLE[i], k);
        float l = (float) Math.sqrt(DOUBLE[3] * DOUBLE[3] + DOUBLE[4] * DOUBLE[4] + DOUBLE[5] * DOUBLE[5]); if (l < 0.05f) { DOUBLE[4] = l = 1; } for (int i = 3; i < 6; i++) DOUBLE[i] /= l;
    }
    /** {@code t} ticks since the sword cast its spell, {@code left} until the double is called back. */
    static void twin(MagicMesh m, float t, float left, float clock, boolean own) {
        if (t < 0 || left <= 0) { DOUBLE[6] = 0; return; }
        float born = smooth(t / BORN), go = smooth(1 - left / 5), k = born * (1 - go), on = smooth(t / 3) * clamp(left / 3), warn = left < 20 ? 0.75f + 0.25f * sin(clock * 1.6f) : 1;
        wait(clock, own); toward(k, gx, gy, gz, dx, dy, dz);
        float arc = sin(PI * k); DOUBLE[1] += (own ? 0.10f : 0.55f) * arc; DOUBLE[2] -= (own ? 0 : 0.35f) * arc;
        DOUBLE[6] = on * warn;
        if (t < 9) {                                                                                 // the cast runs up the real blade, and what it leaves steps out of it
            float f = clamp(t / 4), z = own ? 0.55f : 1;
            for (int i = 0; i < 12; i++) { float g = i / 11f; along(len * g, 0, 0); X[i] = P[0]; Y[i] = P[1]; Z[i] = P[2]; }
            thread(m, 12, 0.13f * z, 0, f, 1 - smooth((t - 3) / 5), t, BLUE);
            along(len * f, 0, 0); m.light(P[0], P[1], P[2], 0.42f * z, PALE, 1 - smooth((t - 3) / 4)); if (t > 3) glint(m, P[0], P[1], P[2], 0.55f * z, 1 - smooth((t - 3) / 5));
        }
        dress(m, clock, on * warn, 1, own);
        if (!own && k > 0.6f) {                                                                      // the thread that ties it to her: lightning at her end, light at its own
            for (int i = 0; i < 14; i++) { float f = i / 13f; X[i] = mix(0.05f, DOUBLE[0], f); Y[i] = mix(1.12f, DOUBLE[1], f) - 0.16f * sin(PI * f); Z[i] = mix(-0.14f, DOUBLE[2], f) - 0.16f * sin(PI * f); }
            crook(14, 0.045f, 812, clock, true); bolt(m, 14, 0.045f, 0, 1.1f, 0.85f * on * smooth((k - 0.6f) * 4), clock, LILAC);
        }
    }
    /** What glows round the double: an outline, two threads that wind up it, motes that fall off. */
    private static void dress(MagicMesh m, float clock, float on, float full, boolean own) {
        float x = DOUBLE[0], y = DOUBLE[1], z = DOUBLE[2], a = DOUBLE[3], b = DOUBLE[4], c = DOUBLE[5], k = own ? 0.6f : 1;
        for (int i = 0; i < 9; i++) { float f = i / 8f, w = (0.24f - 0.10f * f) * k * (i == 0 || i == 8 ? 0.3f : 1); m.point(x + a * LONG * f, y + b * LONG * f, z + c * LONG * f, w, alpha(BLUE, 0.42f * on)); }
        m.ribbon(SOFT, true, 1, 0);
        float ox = gx, oy = gy, oz = gz, ux = dx, uy = dy, uz = dz; gx = x; gy = y; gz = z; dx = a; dy = b; dz = c;
        for (int i = 0; i < 18; i++) { float f = i / 17f; along(0.08f + (LONG - 0.06f) * f, 0.15f * k * (1 - 0.75f * f), f * 9 - clock * 0.3f); X[i] = P[0]; Y[i] = P[1]; Z[i] = P[2]; }
        float run = frac(clock / 16) * 1.7f; crook(18, 0.02f * k, 816, clock, true); bolt(m, 18, 0.045f * k, clamp(run - 0.6f), clamp(run), on * full, clock, LILAC);
        for (int i = 0, n = m.some(own ? 4 : 7, 3); i < n; i++) { float f = frac(clock * 0.045f + i * 0.31f), g = rnd(i, 820); along(LONG * g, 0.06f, i * 2.4f); m.sprite(SPARK, true, P[0], P[1] - 0.42f * k * f, P[2], 0.055f * k * (1 - f), i, alpha(i % 3 == 0 ? LILAC : PALE, on * (1 - f))); }
        gx = ox; gy = oy; gz = oz; dx = ux; dy = uy; dz = uz;
    }

    /** The blow: hers from the right shoulder down, the double's from the left; where they cross, both lights go off. */
    static void cross(MagicMesh m, float t, float clock, boolean own) {
        DOUBLE[6] = 0;
        if (t < 0 || t >= CROSS) return;
        cut(m, t, -1, 1, own, NIGHT, VIOLET, HOT);
        cut(m, t - 1.8f, 1, 1, own, DEEP, BLUE, PALE);
        float s = clamp((t - 0.6f) / 3.4f);
        if (t < 4.6f) {                                                                              // the double rides at the head of its cut
            if (rested) System.arraycopy(REST, 0, DOUBLE, 0, 6); else wait(clock, own);
            float px = DOUBLE[0], py = DOUBLE[1], pz = DOUBLE[2], pa = DOUBLE[3], pb = DOUBLE[4], pc = DOUBLE[5], a = mix(1.15f, -1.15f, ease(s));
            set(0.28f * sin(a), foeY + 0.18f, foeZ - 1.25f, -0.15f - 0.55f * s, 0.75f - 1.35f * s, 0.75f - 0.25f * s); toward(smooth(t / 1.6f), px, py, pz, pa, pb, pc);
            DOUBLE[6] = 1 - smooth((t - 3) / 1.6f); dress(m, clock, DOUBLE[6], 0, own);
        }
        float h = t - 4; if (h < 0) return;
        float x = 0, y = foeY, z = foeZ - front - 0.10f;
        m.light(x, y, z, 0.75f * foe * (0.6f + 0.4f * ease(h / 3)), PALE, 1 - smooth(h / 4));
        glint(m, x, y, z - 0.05f, 0.95f * foe, 1 - smooth(h / 5));
        m.wave(x, y, z, 0, 0, -1, 1.55f * foe, clamp(h / 8), BLUE);
        for (int i = 0, n = m.some(8, 4); i < n; i++) {                                              // the cross bursts along its four arms, two of each kind
            float a = PI / 4 + PI / 2 * (i % 4) + 0.55f * (rnd(i, 830) - 0.5f), far = (0.75f + 0.65f * rnd(i, 831)) * foe;
            for (int q = 0; q < 9; q++) { float f = q / 8f; X[q] = x + cos(a) * far * f; Y[q] = y + sin(a) * far * f; Z[q] = z + (0.30f - 0.7f * rnd(i, 832)) * foe * f * f; }
            crook(9, 0.10f * foe, 834 + i * 3, t, false); bolt(m, 9, 0.055f * foe, smooth((h - 2) / 5), clamp(h / 1.6f), 1 - smooth((h - 3) / 5), t, i % 2 == 0 ? BLUE : LILAC);
        }
        for (int i = 0, n = m.some(14, 6); i < n; i++) {                                             // the double has gone to pieces of light; they come home into the sword
            float f = smooth((h - 1 - 3 * rnd(i, 840)) / 7), e = ease(h / 3), sx = x + (rnd(i, 841) - 0.5f) * 1.9f * e, sy = y + (rnd(i, 842) - 0.5f) * 1.7f * e, sz = z - 0.5f * rnd(i, 843) * e, l = len * rnd(i, 844);
            along(l, 0, 0); float bx = mix(sx, P[0], f), by = mix(sy, P[1], f) + 0.35f * sin(PI * f), bz = mix(sz, P[2], f), r = (own ? 0.035f : 0.06f) * (1.2f - 0.6f * f) * clamp(h);
            m.sprite(SOFT, true, bx, by, bz, r * 2, 0, alpha(BLUE, 0.8f * (1 - smooth((h - 11) / 2)))); m.sprite(SPARK, true, bx, by, bz, r * 1.6f, i + t * 0.3f, alpha(PALE, 1 - smooth((h - 11) / 2)));
        }
    }
    /** One cut through the foe, seen as a moon on its side: {@code side} -1 falls from her right shoulder, 1 from her left. */
    static void cut(MagicMesh m, float t, int side, float big, boolean own, int dark, int edge, int hot) {
        if (t < 0 || t > 11) return;
        float head = ease(t / 2.4f), tail = smooth((t - 1.6f) / 6), on = 1 - smooth((t - 4) / 6.5f), r = 1.45f * foe * big * (own ? 0.85f : 1), z0 = foeZ - front - 0.12f; int n = m.some(20, 10);
        for (int pass = 0; pass < 3; pass++) {
            for (int i = 0; i <= n; i++) {
                float f = i / (float) n, body = (float) Math.pow(Math.max(0, sin(PI * f)), 0.7f), in = clamp((head * 1.12f - f) * 9) * clamp((f - tail * 1.05f) * 6 + (tail <= 0 ? 1 : 0)), w = (pass == 0 ? -0.34f : pass == 1 ? 0.46f : 0.11f) * big * foe * body * (own ? 0.8f : 1);
                float px = side * (1 - 2 * f) * r * 0.80f, py = (1 - 2 * f) * r * 0.80f, nx = -side * 0.707f, ny = 0.707f, bow = 0.40f * r * (sin(PI * f) - 1), jag = pass == 1 ? 0.05f * (rnd(i + (int) (t * 0.7f) * 31, 850 + side) - 0.5f) : 0;
                float ox = px + nx * -(bow + jag), oy = py + ny * -(bow + jag), oz = z0 - 0.55f * sin(PI * f) * big;
                int outer = pass == 0 ? alpha(edge, 0.55f * in * on) : pass == 1 ? alpha(dark, 0.92f * in * on) : alpha(hot, in * on), inner = pass == 0 ? alpha(edge, 0) : pass == 1 ? alpha(blend(dark, edge, 0.45f), 0.70f * in * on) : alpha(edge, 0.25f * in * on);
                float lift = 0, wx = nx * w, wy = ny * w;
                m.node(ox - nx * lift, foeY + oy - ny * lift, oz - 0.01f * pass, 0.5f, 0.5f, outer); m.node(ox + wx * 0.45f, foeY + oy + wy * 0.45f, oz - 0.01f * pass + 0.10f * Math.abs(w), 0.5f, 0.5f, blend(outer, inner, 0.5f)); m.node(ox + wx, foeY + oy + wy, oz - 0.01f * pass + 0.25f * Math.abs(w), 0.5f, 0.5f, alpha(inner, 0));
            }
            m.net(SOFT, pass != 1, 3);
        }
    }

    // ------------------------------------------------------------------ Sword Armour
    /** The flight of plate {@code i} of {@code n}: out = how far from its place (0 = it sits), in the order the sword gives them off. */
    static float away(int i, int n, float t, float until) {
        float go = clamp((t - 7f * i / n) / FLY), back = clamp((t - until - 4f * i / n) / (LOOSE - 4)); return Math.max(1 - go, back);
    }
    /** Where a plate is while it flies: from the blade, once round her, to its place {@code x, y, z}. Out: P. */
    static void path(int i, int n, float out, float x, float y, float z) {
        float f = 1 - out, g = smooth(f), a0 = (float) Math.atan2(x, z), a = a0 + (1 - g) * (i % 2 == 0 ? 5.2f : -5.2f), r = mix(0.95f, (float) Math.sqrt(x * x + z * z), g * g), l = len * (0.15f + 0.85f * i / n);
        along(l, 0, 0); float k = smooth(f * 2.4f);
        P[0] = mix(P[0], sin(a) * r, k); P[1] = mix(P[1], mix(0.5f + 1.1f * (i % 5) / 4f, y, g), k); P[2] = mix(P[2], cos(a) * r, k);
    }
    static float at(int axis) { return P[axis]; }
    /** The light of the plates' flight and landing; {@code place}: x, y, z of each; {@code hurt} 1..0: a blow has just been taken on them. */
    static void armour(MagicMesh m, float t, float until, float hurt, float[] place, int n, float clock, boolean own) {
        if (t < 0 || t > until + LOOSE + 2) return;
        if (t < 12) { float o = clamp(t / 4); for (int i = 0; i < 12; i++) { along(len * i / 11f, 0, 0); X[i] = P[0]; Y[i] = P[1]; Z[i] = P[2]; } thread(m, 12, own ? 0.07f : 0.15f, 0, 1.2f, o * (1 - smooth((t - 5) / 6)), t, BLUE); }
        if (own) { through(m, t, until, hurt, clock); return; }
        for (int i = 0; i < n; i++) {
            float out = away(i, n, t, until), x = place[i * 3], y = place[i * 3 + 1], z = place[i * 3 + 2], land = t - 7f * i / n - FLY;
            if (out > 0.001f && out < 0.999f) {                                                      // a tail of light behind each plate
                boolean home = t > until;
                for (int k = 0; k < 8; k++) { float o = home ? Math.max(0, out - k * 0.05f) : Math.min(1, out + k * 0.05f); path(i, n, o, x, y, z); m.point(P[0], P[1], P[2], 0.075f * (1 - k / 8f), alpha(k < 2 ? PALE : BLUE, 0.9f * (1 - k / 7f))); }
                m.ribbon(FLAME, true, 1, 0);
            }
            if (land > 0 && land < 6) { float l = (float) Math.sqrt(x * x + z * z) + 1e-3f, nx = x / l, nz = z / l; m.light(x + nx * 0.1f, y, z + nz * 0.1f, 0.24f, PALE, 1 - land / 6); m.wave(x + nx * 0.08f, y, z + nz * 0.08f, nx, 0.1f, nz, 0.38f, land / 6, i % 2 == 0 ? BLUE : LILAC); }
        }
        float shut = t - 7 - FLY;
        if (shut > 0 && shut < 10) { m.wave(0, 1.0f, 0, 0, 1, 0, 1.9f, clamp(shut / 9), BLUE); m.sign(SOFT, true, 0, 0.04f, 0, 0, 1, 0, 1.3f, 0, alpha(BLUE, 0.55f * (1 - shut / 10))); m.halo(0, 1.05f, 0, 0.6f, 1.25f, alpha(BLUE, 0.6f * (1 - smooth(shut / 9)))); }
        float worn = smooth(shut / 4) * (1 - smooth((t - until) / 4));
        if (worn > 0) {
            m.halo(0, 1.0f, 0, 0.5f, 1.0f, alpha(VIOLET, 0.13f * worn));
            for (int i = 0; i < 3; i++) {                                                            // her lightning runs from plate to plate and holds them
                float p = clock / 7f + i / 3f; int beat = (int) p, a = Math.min(n - 1, (int) (rnd(beat * 5 + i, 860) * n)), b = near(place, n, a, beat); float f = p - beat;
                for (int k = 0; k < 10; k++) { float g = k / 9f, bx = mix(place[a * 3], place[b * 3], g), bz = mix(place[a * 3 + 2], place[b * 3 + 2], g), l = (float) Math.sqrt(bx * bx + bz * bz) + 1e-3f, off = 0.10f + 0.10f * sin(PI * g); X[k] = bx + bx / l * off; Y[k] = mix(place[a * 3 + 1], place[b * 3 + 1], g); Z[k] = bz + bz / l * off; }
                crook(10, 0.06f, 864 + i, clock, true); bolt(m, 10, 0.055f, smooth((f - 0.55f) * 2.4f), clamp(f * 3), worn, clock, i == 0 ? BLUE : LILAC);
            }
        }
        if (hurt > 0) guard(m, 1 - hurt);
    }
    private static int near(float[] p, int n, int a, int beat) {
        int best = a; float d = 9;
        for (int i = 0; i < n; i++) { float x = p[i * 3] - p[a * 3], y = p[i * 3 + 1] - p[a * 3 + 1], z = p[i * 3 + 2] - p[a * 3 + 2], e = Math.abs((float) Math.sqrt(x * x + y * y + z * z) - 0.5f) + 0.3f * rnd(i + beat, 861); if (i != a && e < d) { d = e; best = i; } }
        return best;
    }
    /** The blow slides off: a shield of light the shape of the sword's blade stands before her for a moment. */
    private static void guard(MagicMesh m, float o) {
        float on = 1 - smooth(o * 1.1f), z = 0.62f + 0.10f * o;
        for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i <= 10; i++) { float f = i / 10f, w = 0.46f * (f < 0.72f ? 0.62f + 0.38f * f / 0.72f : (1 - f) / 0.28f) * (1 + 0.15f * o), y = 1.95f - 1.75f * f; float mid = z + 0.12f; m.node(-w, y, z, 0.5f, 0.5f, alpha(pass == 0 ? PALE : BLUE, on)); m.node(-w * 0.86f, y, z + 0.03f, 0.5f, 0.5f, alpha(BLUE, 0.35f * on)); m.node(0, y, mid, 0.5f, 0.5f, alpha(pass == 0 ? BLUE : LILAC, 0.30f * on)); m.node(w * 0.86f, y, z + 0.03f, 0.5f, 0.5f, alpha(BLUE, 0.35f * on)); m.node(w, y, z, 0.5f, 0.5f, alpha(pass == 0 ? PALE : BLUE, on)); }
            m.net(SOFT, pass == 0, 5); if (pass == 0) continue;
        }
        m.wave(0, 1.25f, z + 0.15f, 0, 0, 1, 1.0f, clamp(o), PALE);
    }
    /** Through her own eyes: the plates sweep past the edges of her view and shut outside it; a blow lights the edges up. Eye at 0, 1.62, 0. */
    private static void through(MagicMesh m, float t, float until, float hurt, float clock) {
        int n = m.some(16, 9);
        for (int i = 0; i < n; i++) {
            float s = t < until ? (t - 0.55f * i) / 7 : 1 - (t - until - 0.3f * i) / 6; if (s <= 0 || s >= 1) continue;
            float a = TAU * i / n + 1.3f * (1 - s), k = smooth(s * 1.5f), r = mix(0.35f, 1.25f, s), z = mix(1.5f, 0.75f, s); along(len * 0.6f * rnd(i, 870), 0, 0);
            float x = mix(P[0], cos(a) * r * 1.35f, k), y = mix(P[1], 1.62f + sin(a) * r * 0.80f, k); z = mix(P[2], z, k);
            float b = a + PI / 2 + 0.35f, w = 0.055f + 0.03f * rnd(i, 871), l = w * (2.6f + rnd(i, 872)), ux = cos(b) * l, uy = sin(b) * l, vx = -sin(b) * w, vy = cos(b) * w, turn = 0.5f + 0.5f * sin(t * 0.8f + i * 2);
            int lit = blend(0xFF8E9BA8, 0xFFFFFFFF, turn), dim = blend(0xFF5B6673, 0xFFB9C6D2, 1 - turn), rim = i % 3 == 0 ? 0xFFE0B34A : STEEL;    // a splinter of steel: two faces that catch the light by turns, a ridge between them
            for (int side = -1; side <= 1; side += 2) {
                int c = side < 0 ? lit : dim;
                m.node(x - ux, y - uy, z, 0.5f, 0.5f, c); m.node(x - ux, y - uy, z, 0.5f, 0.5f, rim);
                m.node(x - ux * 0.3f, y - uy * 0.3f, z - 0.02f, 0.5f, 0.5f, c); m.node(x - ux * 0.3f + vx * side, y - uy * 0.3f + vy * side, z, 0.5f, 0.5f, blend(c, rim, 0.6f));
                m.node(x + ux * 0.6f, y + uy * 0.6f, z - 0.02f, 0.5f, 0.5f, c); m.node(x + ux * 0.6f + vx * side * 0.8f, y + uy * 0.6f + vy * side * 0.8f, z, 0.5f, 0.5f, blend(c, rim, 0.6f));
                m.node(x + ux, y + uy, z, 0.5f, 0.5f, c); m.node(x + ux, y + uy, z, 0.5f, 0.5f, rim);
                m.net(SOFT, false, 2);
            }
            m.point(x - ux * 2.8f, y - uy * 2.8f, z + 0.01f, 0.004f, alpha(BLUE, 0)); m.point(x, y, z + 0.01f, w * 1.5f, alpha(BLUE, 0.7f)); m.point(x + ux * 1.1f, y + uy * 1.1f, z + 0.01f, 0.01f, alpha(PALE, 0.8f)); m.ribbon(SOFT, true, 1, 0);
        }
        float shut = t - 14, on = Math.max(shut > 0 ? 1 - smooth(shut / 10) : 0, hurt) * 0.8f + (shut > 0 && t < until ? 0.10f + 0.04f * sin(clock * 0.2f) : 0);
        if (on > 0.02f) for (int i = 0; i <= 24; i++) { float a = TAU * i / 24, c = cos(a), s = sin(a); m.node(c * 1.10f, 1.62f + s * 0.64f, 0.8f, 0.5f, 0.5f, alpha(BLUE, 0)); m.node(c * 1.50f, 1.62f + s * 0.90f, 0.8f, 0.5f, 0.5f, alpha(BLUE, 0.75f * on)); }
        if (on > 0.02f) m.net(SOFT, true, 2);
    }

    // ------------------------------------------------------------------ Black Thunder Blade
    /** {@code on} 0..1: the thunder has climbed that far. */
    static void blade(MagicMesh m, float on, float clock, boolean own) {
        if (on <= 0.01f) return;
        float k = own ? 0.62f : 1, reach = len * 1.30f; int n = m.some(20, 10), beat = (int) (clock / 2);
        for (int pass = 0; pass < 3; pass++) {                                                       // a second blade of night round the first, open in the middle so that the steel stays in sight
            for (int s = -1; s <= 1; s += 2) {
                for (int i = 0; i < n; i++) {
                    float f = i / (n - 1f), q = f * on, tip = (float) Math.sqrt(Math.max(0, 1 - Math.pow(f, 5))), spike = rnd(i * 3 + s * 7 + beat * 5, 880), wide = (0.155f - 0.095f * q) * k * tip * (1 + 0.25f * spike), w = (0.050f + 0.05f * spike) * k * tip;
                    edge(0.23f * len + (reach - 0.23f * len) * q, s * wide * clamp(0.45f + f * 6)); m.point(P[0], P[1], P[2], (pass == 0 ? w * 1.7f : pass == 1 ? w : w * 3.2f) + 0.001f, pass == 0 ? alpha(blend(VIOLET, LILAC, f), 1) : pass == 1 ? alpha(NIGHT, 1) : alpha(VIOLET, 0.30f));
                }
                m.ribbon(pass == 2 ? SOFT : RIBBON, pass == 2, 1, 0);
            }
        }
        for (int s = 0; s < 2; s++) {                                                                // two bolts coil up it
            for (int i = 0; i < 24; i++) { float f = i / 23f; along(0.28f + (reach - 0.24f) * f, (0.17f - 0.12f * f) * k, f * 10 + s * PI - clock * 0.35f); X[i] = P[0]; Y[i] = P[1]; Z[i] = P[2]; }
            crook(24, 0.030f * k, 884 + s, clock, false); bolt(m, 24, 0.034f * k, 0, on * 1.1f, 1, clock, s == 0 ? HOT : BLUE);
        }
        for (int i = 0; i < 3; i++) {                                                                // the tip tears
            float f = frac(clock / 6 + i / 3f); int b = (int) (clock / 6 + i / 3f); if (on < 0.95f) break;
            along(reach - 0.02f, 0, 0); float x = P[0], y = P[1], z = P[2], a = TAU * rnd(b * 3 + i, 890); along(reach + 0.40f * k, 0.28f * k, a);
            for (int j = 0; j < 7; j++) { float g = j / 6f; X[j] = mix(x, P[0], g); Y[j] = mix(y, P[1], g); Z[j] = mix(z, P[2], g); }
            crook(7, 0.07f * k, 891 + i + b, clock, false); bolt(m, 7, 0.035f * k, smooth((f - 0.5f) * 2), clamp(f * 4), 1 - smooth((f - 0.6f) * 2.5f), clock, LILAC);
        }
        along(reach * on, 0, 0); m.light(P[0], P[1], P[2], 0.22f * k, LILAC, 0.9f);
        if (!own) for (int i = 0, c = m.some(5, 2); i < c; i++) { float f = frac(clock * 0.07f + i * 0.37f); along(len * rnd(i + (int) (clock * 0.07f + i * 0.37f) * 9, 894), 0.12f, i * 2); m.sprite(SPARK, true, P[0], P[1] - 0.8f * f * f, P[2], 0.07f * (1 - f), i, alpha(i % 2 == 0 ? HOT : BLUE, 1 - f)); }
    }
    /** Set before {@link #blade}: which way its two edges look. */
    static float sx = 0, sy = 0, sz = 1;
    private static void edge(float f, float out) { P[0] = gx + dx * f + sx * out; P[1] = gy + dy * f + sy * out; P[2] = gz + dz * f + sz * out; }
}
