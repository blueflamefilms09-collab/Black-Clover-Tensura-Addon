package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.flow.FlowParts;
import com.newuniverse.nusmp.vfx.client.flow.FlowWet;
import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * The magic of the Sunpetal Cleric: sunflowers, seeds, bees, wax and golden water. What grows is firm and painted ({@link SunpetalModels} from Blender, stems and the cloth of the parasol are drawn here along a line);
 * the light is warm and soft, with an amber edge so that it can be read by day. Only Sunflower Field opens with a sigil.
 * Nothing is allocated while drawing. Render thread only.
 */
final class SunpetalMoves {
    private static final int WHITE = 0xFFFFFFFF, CREAM = 0xFFFFF4D2, SUN = 0xFFFFC93E, HONEY = 0xFFF59A1E, AMBER = 0xFFD9700F, UMBER = 0xFF7A3A08, PLUM = 0xFF5A2041, STRAW = 0xFFB98A4A, DUST = 0xFF8A6A48;
    private static final int KIT = KIT_SUNPETAL, SIGN = SIGN_SUNPETAL;
    private static final float TAU = 6.2832f, PI = 3.1416f;

    private SunpetalMoves() {}

    static final java.util.Set<String> MOVES = java.util.Set.of("sunpetal_sunflower_field", "sunpetal_golden_pour", "sunpetal_seed_spitter", "sunpetal_turning_heads", "sunpetal_bee_line", "sunpetal_honeycomb_shelter", "sunpetal_petal_parasol");

    static boolean draw(String move, MagicMesh m, float t) {
        switch (move) {
            case "sunpetal_sunflower_field" -> field(m, t);
            case "sunpetal_golden_pour" -> pour(m, t);
            case "sunpetal_seed_spitter" -> spit(m, t);
            case "sunpetal_turning_heads" -> great(m, t);
            case "sunpetal_bee_line" -> bees(m, t);
            case "sunpetal_honeycomb_shelter" -> comb(m, t);
            case "sunpetal_petal_parasol" -> parasol(m, t);
            default -> { return false; }
        }
        return true;
    }

    // ------------------------------------------------------------------ what all of them are made of
    private static final int MOST = 24;
    private static final float[] VX = new float[MOST], VY = new float[MOST], VZ = new float[MOST], VR = new float[MOST], RING = new float[MOST * 9 * 6], A = new float[3], B = new float[3], N = new float[3], P = new float[4], Q = new float[4], C = new float[3], EYE = new float[10];
    private static int stem;
    // TABLES (written by the pose files: where the staff's flower, or the end of the jug's water, is every second tick)
    private static final float[] POURS = {0.645f, 0.110f, 0.596f, 0.713f, 0.207f, 0.628f, 0.783f, 0.457f, 0.619f, 0.779f, 0.663f, 0.517f, 0.750f, 0.684f, 0.464f, 0.637f, 0.669f, 0.333f, 0.612f, 0.669f, 0.304f, 0.612f, 0.666f, 0.306f, 0.613f, 0.663f, 0.307f, 0.614f, 0.660f, 0.309f, 0.614f, 0.656f, 0.310f, 0.615f, 0.653f, 0.312f, 0.616f, 0.649f, 0.313f, 0.616f, 0.646f, 0.314f, 0.617f, 0.643f, 0.316f, 0.617f, 0.642f, 0.316f, 0.617f, 0.640f, 0.317f, 0.682f, 0.631f, 0.396f, 0.800f, 0.590f, 0.560f, 0.854f, 0.500f, 0.656f, 0.819f, 0.355f, 0.660f, 0.750f, 0.225f, 0.640f, 0.678f, 0.140f, 0.611f, 0.645f, 0.110f, 0.596f, 0.645f, 0.110f, 0.596f, 0.645f, 0.110f, 0.596f};
    private static final float[] SPITS = {-0.733f, 2.300f, 0.370f, -0.692f, 2.247f, 0.218f, -0.693f, 2.298f, 0.285f, -0.714f, 2.505f, 0.283f, -0.714f, 2.509f, 0.342f, -0.713f, 2.510f, 0.466f, -0.714f, 2.511f, 0.387f, -0.713f, 2.510f, 0.476f, -0.713f, 2.510f, 0.476f, -0.713f, 2.510f, 0.476f, -0.713f, 2.510f, 0.476f, -0.713f, 2.510f, 0.476f, -0.718f, 2.493f, 0.469f, -0.727f, 2.452f, 0.452f, -0.735f, 2.399f, 0.426f, -0.737f, 2.349f, 0.399f, -0.735f, 2.313f, 0.378f, -0.733f, 2.300f, 0.370f, -0.733f, 2.300f, 0.370f, -0.733f, 2.300f, 0.370f};
    private static final float[] HUMS = {-0.733f, 2.300f, 0.370f, -0.747f, 2.257f, 0.274f, -0.746f, 2.183f, 0.084f, -0.731f, 2.148f, -0.022f, -0.717f, 2.156f, 0.100f, -0.717f, 2.471f, 0.541f, -0.683f, 2.538f, 0.585f, -0.683f, 2.536f, 0.585f, -0.683f, 2.533f, 0.585f, -0.683f, 2.530f, 0.585f, -0.683f, 2.527f, 0.585f, -0.683f, 2.524f, 0.585f, -0.683f, 2.521f, 0.585f, -0.683f, 2.520f, 0.585f, -0.686f, 2.514f, 0.580f, -0.703f, 2.471f, 0.543f, -0.722f, 2.406f, 0.482f, -0.732f, 2.344f, 0.418f, -0.733f, 2.305f, 0.376f, -0.733f, 2.300f, 0.370f, -0.733f, 2.300f, 0.370f};
    private static final float[] COMBS = {-0.733f, 2.300f, 0.370f, -0.757f, 2.374f, 0.623f, -0.753f, 2.367f, 0.694f, -0.722f, 2.285f, 0.635f, -0.713f, 2.281f, 0.550f, -0.716f, 2.278f, 0.438f, -0.719f, 2.264f, 0.337f, -0.719f, 2.256f, 0.292f, -0.719f, 2.256f, 0.292f, -0.719f, 2.256f, 0.292f, -0.719f, 2.256f, 0.292f, -0.719f, 2.256f, 0.292f, -0.719f, 2.256f, 0.292f, -0.719f, 2.256f, 0.292f, -0.719f, 2.256f, 0.292f, -0.719f, 2.256f, 0.292f, -0.719f, 2.256f, 0.292f, -0.719f, 2.256f, 0.292f, -0.719f, 2.256f, 0.292f, -0.719f, 2.256f, 0.292f, -0.719f, 2.256f, 0.292f, -0.719f, 2.256f, 0.292f, -0.722f, 2.258f, 0.300f, -0.727f, 2.265f, 0.319f, -0.732f, 2.276f, 0.341f, -0.733f, 2.289f, 0.359f, -0.733f, 2.299f, 0.369f, -0.733f, 2.300f, 0.370f, -0.733f, 2.300f, 0.370f};
    private static final float[] LIFTS = {-0.733f, 2.300f, 0.370f, -0.763f, 2.491f, 0.464f, -0.692f, 2.826f, 0.491f, -0.658f, 2.912f, 0.426f, -0.661f, 2.890f, 0.438f, -0.661f, 2.858f, 0.446f, -0.611f, 2.914f, 0.388f, -0.599f, 2.934f, 0.354f, -0.599f, 2.934f, 0.354f, -0.599f, 2.933f, 0.355f, -0.599f, 2.933f, 0.356f, -0.599f, 2.932f, 0.358f, -0.600f, 2.931f, 0.359f, -0.600f, 2.931f, 0.361f, -0.600f, 2.930f, 0.363f, -0.600f, 2.929f, 0.364f, -0.600f, 2.929f, 0.365f, -0.601f, 2.928f, 0.366f, -0.601f, 2.928f, 0.367f, -0.601f, 2.928f, 0.367f, -0.609f, 2.911f, 0.410f, -0.672f, 2.772f, 0.486f, -0.744f, 2.512f, 0.462f, -0.739f, 2.325f, 0.384f, -0.733f, 2.300f, 0.370f, -0.733f, 2.300f, 0.370f};
    // END

    private static void knot(float x, float y, float z, float r) { if (stem < MOST) { VX[stem] = x; VY[stem] = y; VZ[stem] = z; VR[stem++] = r; } }

    /** A firm green stem through the knots given, {@code sides} round; sides turned away are left out. {@code to} 0..1 = how far it has turned to {@code tint}, {@code left} 1..0 = how much is not yet gone. */
    private static void grow(MagicMesh m, int sides, float along, float to, int tint, float left) {
        int n = stem;
        stem = 0;
        if (n < 2 || left <= 0.01f) return;
        float ax = 0.31f, ay = 0.17f, az = 0.93f;
        for (int i = 0; i < n; i++) {
            int a = Math.max(0, i - 1), b = Math.min(n - 1, i + 1);
            float x = VX[b] - VX[a], y = VY[b] - VY[a], z = VZ[b] - VZ[a], l = 1 / Math.max(1e-5f, len(x, y, z));
            x *= l; y *= l; z *= l;
            float d = ax * x + ay * y + az * z;
            ax -= d * x; ay -= d * y; az -= d * z;
            l = len(ax, ay, az);
            if (l < 0.05f) { ax = y; ay = z; az = x; d = ax * x + ay * y + az * z; ax -= d * x; ay -= d * y; az -= d * z; l = Math.max(1e-4f, len(ax, ay, az)); }
            ax /= l; ay /= l; az /= l;
            float bx = y * az - z * ay, by = z * ax - x * az, bz = x * ay - y * ax;
            for (int k = 0; k <= sides; k++) {
                float g = TAU * k / sides, c = cos(g), s = sin(g), nx = ax * c + bx * s, ny = ay * c + by * s, nz = az * c + bz * s;
                int o = (i * (sides + 1) + k) * 6;
                RING[o] = VX[i] + nx * VR[i]; RING[o + 1] = VY[i] + ny * VR[i]; RING[o + 2] = VZ[i] + nz * VR[i]; RING[o + 3] = nx; RING[o + 4] = ny; RING[o + 5] = nz;
            }
        }
        float ex = m.eye(0), ey = m.eye(1), ez = m.eye(2), run = along;
        for (int i = 0; i + 1 < n; i++) {
            float next = run + len(VX[i + 1] - VX[i], VY[i + 1] - VY[i], VZ[i + 1] - VZ[i]) * 0.0625f;
            for (int k = 0; k < sides; k++) {
                int p = (i * (sides + 1) + k) * 6, q = p + (sides + 1) * 6;
                float nx = RING[p + 3] + RING[p + 9], ny = RING[p + 4] + RING[p + 10], nz = RING[p + 5] + RING[p + 11];
                if (nx * (ex - RING[p]) + ny * (ey - RING[p + 1]) + nz * (ez - RING[p + 2]) <= 0 && nx * (ex - RING[q]) + ny * (ey - RING[q + 1]) + nz * (ez - RING[q + 2]) <= 0) continue;
                corner(m, p, run, k / (float) sides, to, tint, left); corner(m, p + 6, run, (k + 1f) / sides, to, tint, left); corner(m, q, next, k / (float) sides, to, tint, left); corner(m, q + 6, next, (k + 1f) / sides, to, tint, left);
                m.net(KIT, false, 2);
            }
            run = next;
        }
    }
    private static void corner(MagicMesh m, int o, float u, float v, float to, int tint, float left) { m.node(RING[o], RING[o + 1], RING[o + 2], u, (0.5f + 15 * v) / 256, shade(blend(WHITE, tint, to), lit(RING[o + 3], RING[o + 4], RING[o + 5]), left)); }
    private static float lit(float nx, float ny, float nz) { return 0.82f + 0.17f * ny + 0.17f * (nx * 0.55f - nz * 0.83f); }
    private static int shade(int c, float k, float left) { return (int) (250 * clamp(left)) << 24 | Math.min(255, (int) ((c >> 16 & 255) * k)) << 16 | Math.min(255, (int) ((c >> 8 & 255) * k)) << 8 | Math.min(255, (int) ((c & 255) * k)); }
    private static float len(float x, float y, float z) { return (float) Math.sqrt(x * x + y * y + z * z); }

    /** Two directions across a third, all of length 1: {@link #N} along it, {@link #A} level if it can be, {@link #B} = N x A. */
    private static void across(float x, float y, float z) {
        float l = len(x, y, z);
        if (l < 1e-5f) { x = z = 0; y = l = 1; }
        N[0] = x / l; N[1] = y / l; N[2] = z / l;
        float ax = N[2], az = -N[0], h = len(ax, 0, az);
        if (h < 0.05f) { float d = N[0]; ax = 1 - d * N[0]; float ay = -d * N[1]; az = -d * N[2]; h = len(ax, ay, az); A[0] = ax / h; A[1] = ay / h; A[2] = az / h; }
        else { A[0] = ax / h; A[1] = 0; A[2] = az / h; }
        B[0] = N[1] * A[2] - N[2] * A[1]; B[1] = N[2] * A[0] - N[0] * A[2]; B[2] = N[0] * A[1] - N[1] * A[0];
    }
    /** A model with its foot at a place, its y axis along a direction, turned by {@code turn} round it. */
    private static void put(MagicMesh m, Props.Model d, float x, float y, float z, float dx, float dy, float dz, float turn, float scale, float hot, int light, float gone) {
        across(dx, dy, dz);
        float c = cos(turn), s = sin(turn);
        Props.thing(m, KIT, d, x, y, z, N[0], N[1], N[2], A[0] * c + B[0] * s, A[1] * c + B[1] * s, A[2] * c + B[2] * s, scale, -9, 99, 1, hot, light, gone);
    }
    /** A model whose y axis lies along one direction and whose z axis (the side that looks up) turns to another as far as it can. */
    private static void face(MagicMesh m, Props.Model d, float x, float y, float z, float dx, float dy, float dz, float zx, float zy, float zz, float scale, float hot, int light, float gone) {
        float l = Math.max(1e-5f, len(dx, dy, dz)); dx /= l; dy /= l; dz /= l;
        float sx = dy * zz - dz * zy, sy = dz * zx - dx * zz, sz = dx * zy - dy * zx; l = len(sx, sy, sz);
        if (l < 1e-4f) { put(m, d, x, y, z, dx, dy, dz, 0, scale, hot, light, gone); return; }
        Props.thing(m, KIT, d, x, y, z, dx, dy, dz, sx / l, sy / l, sz / l, scale, -9, 99, 1, hot, light, gone);
    }

    /** Earth that is pushed up: two or three clods round a place, they roll aside and sink away again. {@code e} 0..1. */
    private static void clods(MagicMesh m, float x, float z, float size, float reach, float e, int n, int salt) {
        if (e <= 0 || e >= 1) return;
        float up = smooth(e * 4) * (1 - smooth((e - 0.6f) / 0.4f));
        for (int k = 0; k < n; k++) { float a = TAU * k / n + salt * 1.7f, r = reach * (0.55f + 0.45f * ease(e * 2)), hop = 1.2f * size * sin(PI * clamp(e * 2.2f)); put(m, SunpetalModels.CLOD, x + cos(a) * r, hop - 0.35f * size, z + sin(a) * r, cos(a) * 0.5f, 1, sin(a) * 0.5f, a * 3, size * up * (0.7f + 0.5f * rnd(k, salt)), 0, 0, 0); }
    }
    private static void puff(MagicMesh m, float x, float y, float z, float half, float age, int k, int argb) {
        if (age <= 0 || age >= 1) return;
        m.sprite(SMOKE, false, x + (rnd(k, 3) - 0.5f) * half * age, y + half * 0.6f * ease(age), z + (rnd(k, 4) - 0.5f) * half * age, half * (0.45f + 0.75f * ease(age)), k * 1.7f + age, alpha(argb, 0.6f * (1 - age) * smooth(age * 8)));
    }

    // ------------------------------------------------------------------ Sunflower Field
    private static final int ROWS = 25;
    /** Where the sun hangs over the field. */
    private static final float SUNY = 5.7f;
    /** Friends when there is no game: those of effects/sunflower_field.py. */
    private static final float[] FIELD = {3.6f, 0, 2.4f, -3.4f, 0, 3.2f, 1.4f, 0, -4.4f};

    /** The seeds of a sunflower sigil come up: sunflowers from the middle outwards, every one a golden angle on from the last, all bowed. A sun leaves the staff and rises; every head turns up to it; light goes from flower to friend and rolls over the field like wind through corn. */
    private static void field(MagicMesh m, float t) {
        if (t <= 0 || t >= 80) return;
        float in = smooth((t - 1) / 6), sign = in * (1 - smooth((t - 31) / 7));
        if (sign > 0) {
            m.sign(SOFT, false, 0, 0.02f, 0, 0, 1, 0, 7.2f * in, 0, alpha(0xFF3A1626, 0.62f * sign));
            m.sigil(SIGN, 0, 0.05f, 0, 0, 1, 0, 5.4f, t * 0.010f, 0.05f, clamp((t - 1) / 17), clamp((t - 30) / 9), alpha(HONEY, 0.98f), alpha(SUN, 0.98f));
        }
        float warm = span(t, 28, 33, 58, 72);
        if (warm > 0) m.sign(SOFT, true, 0, 0.06f, 0, 0, 1, 0, 11, 0, alpha(HONEY, 0.30f * warm));
        int friends = m.places < 0 ? 3 : Math.min(m.places, 8);
        for (int i = 0; i < ROWS; i++) {
            float r = ray(i), a = i * 2.39996f + 0.4f, x = cos(a) * r, z = sin(a) * r;
            float near = 9;
            for (int k = 0; k < friends; k++) near = Math.min(near, len(x - spot(m, FIELD, k, 0), 0, z - spot(m, FIELD, k, 2)));
            if (near < 0.75f) { x += cos(a) * 0.8f; z += sin(a) * 0.8f; }                                     // nobody has a flower through the feet
            flower(m, t, i, r, x, z);
        }
        sun(m, t);
        threads(m, t, friends);
        wind(m, t);
    }
    private static float ray(int i) { return 1.38f * (float) Math.sqrt(i + 2.6f); }
    /** A coordinate of the k-th friend or foe: the game's, or the example's. */
    private static float spot(MagicMesh m, float[] own, int k, int axis) { return m.places < 0 ? own[k * 3 + axis] : m.place[k * 3 + axis]; }

    /** How strongly the wave of light stands over a place: it rolls over the field twice. */
    private static float roll(float t, float x, float z) { float at = x * 0.55f + z * 0.835f, w = 0; for (int k = 0; k < 2; k++) { float d = (at - mix(-10.5f, 11, (t - 33 - 13 * k) / 15)) / 2.1f; w += (float) Math.exp(-d * d); } return Math.min(1, w); }

    private static void flower(MagicMesh m, float t, int i, float r, float x, float z) {
        float start = 8.5f + (r - 2.3f) * 1.75f, e = (t - start) / 9, down = clamp((t - 60 - (7.9f - r) * 1.35f) / 9), up = e <= 0 ? 0 : (e < 1 ? ease(e) + 0.10f * sin(PI * e) : 1);
        up *= 1 - smooth(down);
        clods(m, x, z, 0.15f, 0.22f, (t - start + 1) / 11, 1, i);
        if (up < 0.03f) return;
        float high = (1.18f + 0.075f * r + 0.35f * rnd(i, 5)) * up, w = roll(t, x, z), size = (1.12f + 0.26f * rnd(i, 7)) * (0.35f + 0.65f * up) * smooth(up * 3.5f), ca = x / r, sa = z / r;
        float look = smooth((t - 25.5f - 0.35f * r - 0.8f * rnd(i, 9)) / 5) * (1 - 0.9f * smooth((t - 58 + 0.5f * (r - 7)) / 6)), pop = look * (1 - look) * 0.5f;      // it turns up and nods once
        float breeze = 0.05f * sin(t * 0.16f + x + z * 0.7f), bx = (0.42f * w + breeze) * 0.55f * high, bz = (0.42f * w + breeze) * 0.835f * high;
        float sx = -x, sy = (SUNY - high), sz = -z, l = len(sx, sy, sz); sx = sx / l + 0.7f * w * 0.55f; sy = sy / l + pop; sz = sz / l + 0.7f * w * 0.835f;
        float nx = mix(ca * 0.60f, sx, look), ny = mix(-1.0f, sy, look), nz = mix(sa * 0.60f, sz, look);
        if (look > 0 && look < 1) ny += 0.3f * sin(PI * look);
        l = len(nx, ny, nz); nx /= l; ny /= l; nz /= l;
        float tx = x + bx, tz = z + bz, ty = high - 0.08f * w, neck = 0.20f * size, warm = 0.42f * w + 0.16f * look;
        knot(x, -0.05f, z, 0.060f * (0.6f + 0.4f * up)); knot(x + bx * 0.35f - nx * neck * 0.5f, ty * 0.60f, z + bz * 0.35f - nz * neck * 0.5f, 0.050f); knot(tx - nx * neck * 0.35f, ty - 0.02f, tz - nz * neck * 0.35f, 0.045f); knot(tx + nx * neck, ty + ny * neck, tz + nz * neck, 0.055f);
        grow(m, 3, i * 0.13f, warm * 0.5f, SUN, 1);
        for (int k = 0; k < 2; k++) {
            float a = i * 1.9f + k * 2.7f, s = up * (0.62f - 0.12f * k) * smooth((e - 0.25f - 0.2f * k) * 2.2f), f = 0.30f + 0.24f * k, lx = cos(a), lz = sin(a);
            if (s > 0.05f) face(m, SunpetalModels.LEAF_SMALL, x + bx * f, ty * f, z + bz * f, lx + 0.4f * w, 0.35f - 0.3f * k, lz + 0.6f * w, -lx * 0.3f, 1, -lz * 0.3f, s, warm * 0.6f, SUN, 0);
        }
        put(m, SunpetalModels.HEAD, tx + nx * neck, ty + ny * neck, tz + nz * neck, nx, ny, nz, i * 0.7f, size * 0.92f, warm, 0xFFFFE27A, 0);
    }

    /** The small sun: it leaves the flower of the staff, climbs, opens its rays when all heads look at it, and goes out over them. */
    private static void sun(MagicMesh m, float t) {
        float e = smooth((t - 15) / 14), on = smooth((t - 14) / 3) * (1 - smooth((t - 62) / 9));
        if (on <= 0) return;
        float x = mix(-0.78f, 0, e), y = mix(2.95f, SUNY, e) + 0.12f * sin(t * 0.12f), z = mix(0.35f, 0, e), r = (0.16f + 0.80f * e) * (0.35f + 0.65f * on), burst = span(t, 28, 30.5f, 31, 40), ray = smooth((t - 25) / 5) * on;
        m.sprite(SOFT, false, x, y, z, r * 3.4f, 0, alpha(AMBER, 0.42f * on));
        m.facing(x, y, z, EYE);
        for (int k = 0; k < 12 && ray > 0; k++) petal(m, x, y, z, TAU * k / 12 + t * 0.012f, r * 0.80f, r * (k % 2 == 0 ? 1.75f : 1.15f) * (0.3f + 0.7f * ray) * (1 + 0.08f * sin(t * 0.35f + k * 1.9f) + 0.35f * burst), r * 0.42f, ray * 0.95f);
        m.orb(MOON, false, x, y, z, r, 0, blend(HONEY, SUN, 0.65f), EVEN, 16);
        m.orb(FLAME, true, x + EYE[0] * 0.03f, y + EYE[1] * 0.03f, z + EYE[2] * 0.03f, r * 1.02f, t * 0.05f, alpha(0xFFFFD060, 0.55f * on), CORE, 14);
        m.sprite(SOFT, true, x + EYE[0] * r, y + EYE[1] * r, z + EYE[2] * r, r * (1.5f + burst), 0, alpha(SUN, (0.34f + 0.3f * burst) * on));
    }

    /** A petal of light in the plane that looks at you ({@link #EYE}): from the distance {@code from} outwards, soft at its edges. */
    private static void petal(MagicMesh m, float x, float y, float z, float a, float from, float l, float wide, float on) {
        float c = cos(a), s = sin(a), dx = EYE[3] * c + EYE[6] * s, dy = EYE[4] * c + EYE[7] * s, dz = EYE[5] * c + EYE[8] * s, ex = EYE[6] * c - EYE[3] * s, ey = EYE[7] * c - EYE[4] * s, ez = EYE[8] * c - EYE[5] * s;
        for (int q = 0; q <= 3; q++) for (int k = -1; k <= 1; k++) {
            float f = q / 3f, d = from + l * f, w = wide * k * (q == 0 ? 0.75f : q == 1 ? 1 : q == 2 ? 0.66f : 0);
            m.node(x + dx * d + ex * w, y + dy * d + ey * w, z + dz * d + ez * w, 0.5f, 0.5f, alpha(blend(SUN, HONEY, k == 0 ? f * 0.6f : 1), k == 0 ? on * (1 - 0.75f * f * f) : 0));
        }
        m.net(SOFT, false, 3);
    }

    /** From ten of the flowers a thread of light goes to a friend (or to the one who planted them), one after another; warm light climbs up everyone it reaches. */
    private static void threads(MagicMesh m, float t, int friends) {
        int n = m.some(10, 6);
        for (int k = 0; k < n; k++) {
            int i = 1 + k * 2; float from = 30 + 0.55f * (k % 8), on = span(t, from, from + 2, 50 + k % 5, 57 + k % 5);
            if (on <= 0) continue;
            float r = ray(i), a = i * 2.39996f + 0.4f, x = cos(a) * r, z = sin(a) * r, high = 1.35f + 0.075f * r; int j = k % (friends + 1);
            float fx = j == friends ? 0 : spot(m, FIELD, j, 0), fy = (j == friends ? 0 : spot(m, FIELD, j, 1)) + 1.1f, fz = j == friends ? 0 : spot(m, FIELD, j, 2), grown = smooth((t - from) / 4), lift = 0.9f + 0.10f * len(fx - x, 0, fz - z);
            for (int q = 0; q <= 10; q++) { float f = q / 10f * grown, b = 4 * f * (1 - f), g = 0.5f + 0.5f * (float) Math.pow(0.5f + 0.5f * sin(f * 7 - t * 0.55f + k), 2); m.point(mix(x, fx, f) + 0.10f * sin(f * 6 + t * 0.2f + k) * b, mix(high, fy, f) + lift * b, mix(z, fz, f) + 0.10f * cos(f * 5 + t * 0.17f + k) * b, 0.02f + 0.060f * sin(PI * (0.04f + 0.92f * q / 10f)), alpha(blend(HONEY, SUN, g), on * g)); }
            m.ribbon(RIBBON, true, 1.5f, -t * 0.05f);
        }
        for (int j = 0; j <= friends; j++) climb(m, j == friends ? 0 : spot(m, FIELD, j, 0), j == friends ? 0 : spot(m, FIELD, j, 1), j == friends ? 0 : spot(m, FIELD, j, 2), t, 31 + j, 62, j);
    }
    /** Warm light that climbs a body from the feet to over the head: four soft bands that stand round it, and a few motes. */
    private static void climb(MagicMesh m, float x, float y, float z, float t, float from, float until, int salt) {
        float on = span(t, from, from + 3, until - 9, until), e = smooth((t - from) / 9);
        if (on <= 0) return;
        m.sign(SOFT, true, x, y + 0.05f, z, 0, 1, 0, 1.25f, 0, alpha(HONEY, 0.8f * on));
        for (int k = 0; k < 4; k++) {
            float a = TAU * k / 4 + salt, c = cos(a), s = sin(a), high = (1.5f + 0.5f * rnd(k, salt + 3)) * e, at = 0.10f + 0.35f * frac(t * 0.03f + k * 0.37f);
            for (int q = 0; q <= 4; q++) { float f = q / 4f, r = 0.60f - 0.10f * f + 0.05f * sin(t * 0.17f + k * 2 + f * 3); m.point(x + c * r, y + at + high * f, z + s * r, 0.17f, alpha(blend(HONEY, SUN, f), on * 0.75f * sin(PI * f))); }
            m.ribbon(SOFT, true, 0, 0.5f);
        }
        for (int k = 0; k < 3; k++) { float f = frac(t * 0.045f + k * 0.333f + salt * 0.37f), a = k * 2.4f + salt; m.sprite(SOFT, true, x + cos(a) * 0.52f, y + 0.2f + 2.3f * f, z + sin(a) * 0.52f, 0.09f * sin(PI * f) + 0.02f, 0, alpha(CREAM, on * sin(PI * f))); }
    }

    /** What makes the heads bend: a broad, soft crest of golden light that runs over the ground with the wave, and pollen that is lifted out of the heads behind it. */
    private static void wind(MagicMesh m, float t) {
        for (int k = 0; k < 2; k++) {
            float e = (t - 33 - 13 * k) / 15;
            if (e <= 0 || e >= 1) continue;
            float front = mix(-10.5f, 11, e), on = smooth(e * 5) * (1 - smooth((e - 0.75f) * 4));
            for (int s = 0; s <= 8; s++) for (int q = 0; q <= 3; q++) {
                float c = (s - 4) * 2.1f, d = front - 0.055f * c * c + 0.5f * sin(c * 0.8f + k * 2) + (q == 0 ? 0.9f : q == 1 ? 0 : q == 2 ? -1.8f : -4.2f), wx = 0.55f * d + 0.835f * c, wz = 0.835f * d - 0.55f * c;
                m.node(wx, 0.10f, wz, 0.5f, q == 1 ? 0.5f : q == 2 ? 0.34f : 0.02f + 0.96f * (q == 0 ? 1 : 0), alpha(q == 1 ? SUN : HONEY, on * (q == 0 || q == 3 ? 0 : q == 1 ? 0.85f : 0.5f) * clamp((9.6f - len(wx, 0, wz)) * 0.45f)));
            }
            m.net(SOFT, true, 4);
            for (int s = 0, n = m.some(20, 10); s < n; s++) {
                float c = (rnd(s, 50 + k) - 0.5f) * 15, d = mix(-7.5f, 7.5f, rnd(s, 51 + k)), wx = 0.55f * d + 0.835f * c, wz = 0.835f * d - 0.55f * c, age = (front - d) / 6.5f;
                if (age > 0 && age < 1 && len(wx, 0, wz) < 8) m.sprite(SOFT, true, wx + 1.3f * age, 1.7f + 1.5f * ease(age) + 0.2f * sin(age * 9 + s), wz + 2 * age, 0.11f * (1 - age) + 0.03f, 0, alpha(s % 3 == 0 ? CREAM : SUN, sin(PI * age)));
            }
        }
    }
    // SIX
    /** Where the staff's flower or the jug's water is now, into {@link #P}. */
    private static void at(float[] path, float t) { int n = path.length / 3 - 1; float f = Math.max(0, Math.min(n - 0.001f, t / 2)); int i = (int) f; for (int k = 0; k < 3; k++) P[k] = mix(path[i * 3 + k], path[i * 3 + 3 + k], f - i); }

    // ------------------------------------------------------------------ Golden Pour
    private static final float[] FRIENDS = {2.9f, 0, 3.4f, -2.6f, 0, 3.0f, 3.4f, 0, -2.6f};

    /** The first drop swells at the end of the jug's water and falls; then a long golden stream, a pool under it, and out of the pool a brook to every friend. Where a brook arrives daisies and marigolds come up and warm light climbs the body. */
    private static void pour(MagicMesh m, float t) {
        if (t <= 0 || t >= 48) return;
        FlowWet.dye(0xFFA85A08, 0xFFFFC02A, 0xFFFFF6D0);
        at(POURS, t);
        float x = P[0], y = P[1], z = P[2], sx = 0.80f, sz = 0.72f;
        if (t > 1.5f && t < 11.5f) {                                                                       // the first drop
            float r = 0.05f + 0.095f * smooth((t - 1.5f) / 7), f = Math.max(0, t - 9), fall = 0.10f * f + 0.13f * f * f, yy = Math.max(0.05f, y - r * 0.9f - fall);
            FlowWet.glob(m, x, yy, z, 0, -1, 0, r, f > 0 ? 0.5f : 0.9f + 0.4f * sin(t * 1.3f), t, 3, 8, smooth((t - 1.5f) * 1.5f));
            m.sprite(SOFT, true, x, yy, z, r * 3.2f, 0, alpha(HONEY, 0.5f * smooth((t - 2) / 4)));
        }
        float run = smooth((t - 10.2f) / 2.2f), out = smooth((t - 33) / 3.5f);
        if (run > 0 && out < 1) {
            for (int i = 0; i < 9; i++) {
                float f = mix(out, run, i / 8f), w = 0.5f + 0.5f * sin(f * 9 - t * 1.4f);
                FlowParts.X[i] = mix(x, sx, f * f * 0.6f + f * 0.4f) + 0.022f * sin(f * 7 - t * 0.9f) * f; FlowParts.Y[i] = mix(y + 0.05f, 0.02f, f * (0.55f + 0.45f * f)); FlowParts.Z[i] = mix(z, sz, f) + 0.018f * cos(f * 6 - t * 0.8f) * f;
                FlowParts.W[i] = (0.036f + 0.026f * smooth(f * 4) + 0.024f * w + 0.05f * smooth((f - 0.8f) * 5)) * (i == 0 && out > 0 ? 0.2f : 1) * (run < 1 && i == 8 ? 1.5f : 1);
            }
            FlowWet.rope(m, 9, 8, 1);
        }
        float pool = smooth((t - 11) / 5) * (1 - smooth((t - 36) / 8));
        if (pool > 0.02f) {
            mound(m, sx, sz, 0.60f * pool, 0.10f * pool, t);
            m.sign(SOFT, true, sx, 0.10f, sz, 0, 1, 0, 1.5f * pool, 0, alpha(HONEY, 0.55f * pool));
            for (int k = 0, n = m.some(6, 3); k < n && t < 35; k++) { float f = frac(t * 0.13f + k / (float) n), a = k * 2.4f + 3 * rnd(k, (int) (t * 0.13f + k / (float) n)), r = 0.12f + 0.62f * f; if (t - 11 > f / 0.13f) FlowWet.glob(m, sx + cos(a) * r, 0.08f + 1.5f * f * (1 - f), sz + sin(a) * r, cos(a), 1.6f - 3.2f * f, sin(a), 0.055f * (1 - 0.5f * f), 0.7f, t, k, 5, 1); }
        }
        int n = m.places < 0 ? 3 : Math.min(m.places, 5), each = n > 3 ? 3 : 4;
        for (int j = 0; j < n; j++) brook(m, t, j, sx, sz, spot(m, FRIENDS, j, 0), spot(m, FRIENDS, j, 1), spot(m, FRIENDS, j, 2), each);
        if (n == 0) patch(m, t, 9, sx, 0, sz, 6, 14);
        
        climb(m, 0, 0, 0, t, 15, 45, 7);
    }
    /** A low, wet heap on the ground. */
    private static void mound(MagicMesh m, float x, float z, float r, float high, float t) {
        for (int i = 0; i <= 3; i++) for (int k = 0; k <= 10; k++) {
            float a = TAU * (k % 10) / 10, f = i / 3f, q = r * f * (1 + 0.10f * sin(a * 3 + 1) + 0.05f * sin(a * 5 - t * 0.3f)), c = cos(a), s = sin(a), yy = high * (1 - f * f) + 0.012f * sin(f * 9 - t * 0.9f) * (1 - f) + 0.012f;
            m.node(x + c * q, yy, z + s * q, 0.4f, 0.4f, FlowWet.wet(m, x + c * q, yy, z + s * q, c * (0.15f + 0.9f * f * f), 1.1f - 0.6f * f * f, s * (0.15f + 0.9f * f * f), 1));
        }
        m.net(MOON, false, 11);
    }
    private static void brook(MagicMesh m, float t, int j, float x0, float z0, float x1, float y1, float z1, int each) {
        float dx = x1 - x0, dz = z1 - z0, l = Math.max(0.3f, len(dx, 0, dz)), run = smooth((t - 12 - 0.7f * j) / 7), dry = smooth((t - 34) / 9), ex = x1 - dx / l * 0.35f, ez = z1 - dz / l * 0.35f, px = -dz / l, pz = dx / l;
        if (run > dry) {
            int n = Math.min(12, 5 + (int) l);
            for (int i = 0; i < n; i++) {
                float f = mix(dry, run, i / (n - 1f)), bow = sin(f * PI), way = 0.42f * sin(f * 6.6f + j * 2) * bow, tail = i / (n - 1f);
                FlowParts.X[i] = mix(x0, ex, f) + px * way; FlowParts.Z[i] = mix(z0, ez, f) + pz * way; FlowParts.Y[i] = y1 * smooth(f * 3 - 2) + 0.005f + 0.012f * sin(f * 20 - t);
                FlowParts.W[i] = (0.10f + 0.022f * sin(f * 16 - t * 1.1f)) * (dry > 0 ? 0.15f + 0.85f * smooth(tail * 3) : 1) * (i == n - 1 ? 0.35f : i == n - 2 ? 1.35f : 1) * (1 - 0.5f * dry);
            }
            FlowWet.rope(m, n, 5, 1);
            for (int i = 0; i < n; i += 2) m.point(FlowParts.X[i], FlowParts.Y[i] + 0.09f, FlowParts.Z[i], 0.34f, alpha(HONEY, 0.5f * (1 - dry) * smooth(i / 2f) * smooth((n - 1 - i) / 2f)));
            m.blade(SOFT, true, 0, 0.5f, px, 0, pz);
        }
        patch(m, t, j, x1, y1, z1, each, 15.5f + 0.7f * j);
        climb(m, x1, y1, z1, t, 16 + 0.7f * j, 46, j);
    }
    /** Daisies and marigolds that spring up round somebody's feet. */
    private static void patch(MagicMesh m, float t, int j, float x, float y, float z, int n, float from) {
        for (int k = 0; k < n; k++) {
            float s = from + 1.1f * k, e = (t - s) / 5, up = (e < 1 ? ease(e) + 0.22f * sin(PI * clamp(e)) : 1) * (1 - smooth((t - 41 - 0.5f * (n - 1 - k)) / 4.5f));
            if (e <= 0 || up < 0.04f) continue;
            float a = k * 2.4f + j * 1.3f, r = 0.52f + 0.42f * rnd(k, j + 20), lean = 0.18f + 0.10f * sin(t * 0.22f + k);
            put(m, k % 2 == 0 ? SunpetalModels.DAISY : SunpetalModels.MARIGOLD, x + cos(a) * r, y - 0.02f, z + sin(a) * r, cos(a) * lean, 1, sin(a) * lean, k * 1.3f, up * (1.15f + 0.35f * rnd(k, j + 30)), 0.12f, SUN, 0);
        }
    }

    // ------------------------------------------------------------------ Seed Spitter
    private static final float[] FOES = {-4.2f, 0, 11.5f, -1.3f, 0, 13.5f, 1.8f, 0, 12.5f, 4.6f, 0, 10.5f};
    private static float shot(int k) { return 5.4f + 1.55f * k; }

    /** The staff's flower wakes up big: petals back, cheeks full. It looks at each foe in turn and spits a striped seed that cracks open where it hits; a sprout comes out of the ground there and nods. */
    private static void spit(MagicMesh m, float t) {
        if (t <= 0 || t >= 36) return;
        int n = m.places < 0 ? 4 : m.places == 0 ? 1 : Math.min(4, m.places);
        at(SPITS, t);
        float hx = P[0], hy = P[1], hz = P[2], dx = 0, dy = 0.1f, dz = 1, blow = 0, full = smooth(t / 5);
        for (int k = 0; k < n; k++) {
            float w = smooth((t - shot(k) + 1.45f) / 1.1f) * (k == n - 1 ? 1 - smooth((t - shot(k) - 3) / 6) : 1);
            float fx = m.places == 0 ? 0 : spot(m, FOES, k, 0) - hx, fy = (m.places == 0 ? 0 : spot(m, FOES, k, 1)) + 1.5f - hy, fz = m.places == 0 ? 13 : spot(m, FOES, k, 2) - hz, l = Math.max(0.1f, len(fx, fy, fz));
            dx = mix(dx, fx / l, w); dy = mix(dy, fy / l + 0.08f, w); dz = mix(dz, fz / l, w);
            float a = t - shot(k); blow += a > 0 ? (float) Math.exp(-a * 1.1f) : 0;
        }
        float there = smooth(t / 2.5f) * (1 - smooth((t - 25) / 8)), back = smooth((t - 1) / 4) * (1 - smooth((t - 14) / 7)), puff = there * (0.36f + 0.22f * full * (1 - smooth((t - shot(n - 1)) / 3)) * (1 - 0.55f * Math.min(1, blow)));
        if (there > 0.03f) {
            across(dx, dy, dz);
            float nx = N[0], ny = N[1], nz = N[2], ax = A[0], ay = A[1], az = A[2], bx = B[0], by = B[1], bz = B[2], fwd = 0.07f + 0.14f * there, ox = hx + nx * fwd, oy = hy + ny * fwd, oz = hz + nz * fwd;
            for (int k = 0; k < 12; k++) {
                float a = TAU * k / 12, c = cos(a), s = sin(a), lay = mix(0.22f, -1.15f, back) + 0.06f * sin(t * 1.7f + k) * back + 0.4f * blow * back, ux = ax * c + bx * s, uy = ay * c + by * s, uz = az * c + bz * s, co = cos(lay), si = sin(lay), pr = puff * mix(0.86f, 0.70f, back);
                face(m, k % 2 == 0 ? SunpetalModels.PETAL : SunpetalModels.PETAL_LOW, ox + ux * pr, oy + uy * pr, oz + uz * pr, ux * co + nx * si, uy * co + ny * si, uz * co + nz * si, nx * co - ux * si, ny * co - uy * si, nz * co - uz * si, 0.40f * there, 0, 0, 0);
            }
            put(m, SunpetalModels.BACK, ox, oy, oz, nx, ny, nz, 0, puff * 0.8f, 0, 0, 0);
            put(m, SunpetalModels.FACE, ox, oy, oz, nx, ny, nz, 0, puff, 0.10f * full, SUN, 0);
            float mouth = Math.min(1, blow * 1.4f) + 0.35f * full * (1 - smooth((t - 14) / 3));
            if (mouth > 0.05f) for (int k = 0; k < 2; k++) m.sign(SOFT, false, ox + nx * puff * 0.36f, oy + ny * puff * 0.36f, oz + nz * puff * 0.36f, nx, ny, nz, puff * 0.62f * mouth, 0, 0xFF2A1004);
            if (blow > 0.05f) m.sprite(SOFT, true, ox + nx * puff * 1.1f, oy + ny * puff * 1.1f, oz + nz * puff * 1.1f, 0.45f * blow + 0.1f, 0, alpha(SUN, 0.8f * blow));
        }
        for (int k = 0; k < n; k++) {
            float tx = m.places == 0 ? 0 : spot(m, FOES, k, 0), ty = m.places == 0 ? 0 : spot(m, FOES, k, 1), tz = m.places == 0 ? 13 : spot(m, FOES, k, 2);
            seed(m, t, k, tx, ty, tz);
        }
    }
    private static void seed(MagicMesh m, float t, int k, float tx, float ty, float tz) {
        at(SPITS, shot(k));
        float x0 = P[0], y0 = P[1], z0 = P[2] + 0.35f, hit = shot(k) + 5.6f, e = (t - shot(k)) / 5.6f, hx = tx - 0.06f * (tx - x0), hy = ty + 1.25f, hz = tz - 0.45f;
        if (e > 0 && e < 1) {
            float dy = hy - y0 + 1.1f * 4 * (1 - 2 * e) * 0.5f, x = mix(x0, hx, e), y = mix(y0, hy, e) + 2.2f * e * (1 - e), z = mix(z0, hz, e);
            float vx = hx - x0, vz = hz - z0, l = len(vx, dy, vz); vx /= l; dy /= l; vz /= l;
            put(m, SunpetalModels.SEED, x - vx * 0.45f, y - dy * 0.45f, z - vz * 0.45f, vx, dy, vz, t * 0.9f + k, 1.35f, 0.08f, SUN, 0);
            for (int o = 0; o < 2; o++) {
                for (int q = 0; q <= 5; q++) { float f = Math.max(0, e - 0.30f * (1 - q / 5f)); m.point(mix(x0, hx, f), mix(y0, hy, f) + 2.2f * f * (1 - f), mix(z0, hz, f), (o == 0 ? 0.38f : 0.19f) * q / 5f, alpha(o == 0 ? AMBER : SUN, (o == 0 ? 0.55f : 0.9f) * q / 5f)); }
                m.ribbon(SOFT, o == 1, 0, 0.5f);
            }
        }
        float a = t - hit;
        if (a <= 0) return;
        if (a < 11) {                                                                                       // it cracks: the two halves tumble down on both sides
            float l = Math.max(0.1f, len(tx - x0, 0, tz - z0)), fx = (tx - x0) / l, fz = (tz - z0) / l, sx = fz, sz = -fx;
            for (int s = -1; s <= 1; s += 2) {
                float o = 0.13f * a * s * (1 - 0.03f * a), y = Math.max(ty + 0.08f, hy + 0.26f * a - 0.085f * a * a), roll = Math.min(a, 6.5f) * 0.55f * s, c = cos(roll), si = sin(roll), g = 1 - smooth((a - 7) / 4);
                face(m, SunpetalModels.HUSK, hx + sx * o - fx * 0.05f * a, y, hz + sz * o - fz * 0.05f * a, sx * si + fx * 0.3f, c, sz * si + fz * 0.3f, sx * s * c + 0.1f, -si * s, sz * s * c, 1.35f * g, 0, 0, 0);
            }
            float b = a / 6;
            if (b < 1) {
                m.sprite(SOFT, false, hx, hy, hz, 0.7f + 1.2f * ease(b), 0, alpha(AMBER, 0.60f * (1 - b))); m.sprite(SOFT, true, hx, hy, hz, 0.5f + 0.8f * ease(b), 0, alpha(SUN, (1 - b) * (1 - b)));
                puff(m, hx, hy - 0.3f, hz, 1.1f, b, k, 0xFFE8B860); for (int q = 0; q < 7; q++) { float g = q * 0.9f + k, r = 1.45f * ease(b), c = cos(g), si = sin(g); m.sprite(SOFT, false, hx + sx * c * r, hy + si * r - 0.7f * b * b, hz + sz * c * r, 0.13f * (1 - 0.6f * b), 0, alpha(q % 2 == 0 ? CREAM : HONEY, 1 - b * b)); }
            }
        }
        float up = smooth((a - 1.5f) / 5) * (1 - smooth((t - 31) / 4)), high = 1.35f * up + 0.16f * sin(PI * clamp((a - 1.5f) / 6));
        clods(m, tx + 0.35f, tz - 0.55f, 0.22f, 0.28f, (a - 1) / 12, 3, k);
        if (up > 0.03f) {                                                                                   // the sprout: up, a look round, two nods
            float x = tx + 0.35f, z = tz - 0.55f, nod = 0.42f * sin((a - 5) * 0.75f) * smooth((a - 5) / 2), bx = 0.10f * sin(a * 0.4f + k), bz = -0.10f - 0.28f * Math.max(0, nod);
            knot(x, ty - 0.03f, z, 0.075f); knot(x + bx * 0.2f, ty + high * 0.5f, z + 0.06f, 0.062f); knot(x + bx * 0.7f, ty + high * 0.88f, z + 0.03f + bz * 0.4f, 0.04f); knot(x + bx, ty + high - 0.10f * Math.max(0, nod), z + bz, 0.035f);
            grow(m, 4, k * 0.2f, 0.15f, SUN, 1);
            put(m, SunpetalModels.COTYL, x + bx, ty + high - 0.12f * Math.max(0, nod) - 0.02f, z + bz, bx * 0.4f, 1 - 0.3f * Math.max(0, nod), -0.35f - nod, 0.4f * k, 1.35f * up, 0.05f, SUN, 0);
        }
    }

    // ------------------------------------------------------------------ Turning Heads
    /** A sprout breaks the ground behind the foes and is a sunflower of eight blocks a breath later. It opens, bends its face down to them and lets the daylight fall out of it, nods, wilts and bows to the ground. */
    private static void great(MagicMesh m, float t) {
        if (t <= 0 || t >= 58) return;
        float g = smooth((t - 1.5f) / 3) * 0.10f + smooth((t - 4) / 9) * 0.90f, open = smooth((t - 9.5f) / 6), down = smooth((t - 12) / 5.5f), wilt = smooth((t - 44) / 9), gone = smooth((t - 52.5f) / 5), nod = 0.30f * (float) Math.exp(-Math.abs(t - 25) * 0.35f) + 0.34f * (float) Math.exp(-Math.abs(t - 36) * 0.35f);
        float bx = 1.7f, bz = 11.6f, sway = 0.10f * sin(t * 0.13f);
        float hx = mix(mix(bx, 0.35f, down * g), 0.1f, wilt) + sway * g, hy = Math.max(0.35f, 6.9f * g * (1 - 0.90f * wilt * wilt) + 0.25f * sin(PI * clamp((t - 12) / 5)) - 0.9f * nod), hz = mix(mix(bz, 9.9f, down * g), 8.2f, wilt) - 0.5f * nod;
        float nx = mix(0.05f, -0.10f, down), ny = mix(1, -0.74f, down) - 0.35f * nod - 0.4f * wilt, nz = mix(-0.25f, -0.66f, down) + 0.55f * wilt;
        across(nx, ny, nz);
        nx = N[0]; ny = N[1]; nz = N[2];
        float ax = A[0], ay = A[1], az = A[2], ux = B[0], uy = B[1], uz = B[2], left = 1 - gone;
        clods(m, bx, bz, 0.42f, 0.75f, t / 57, 6, 2);
        for (int k = 0; k < 3; k++) puff(m, bx + (k - 1) * 0.5f, 0.1f, bz - 0.2f, 1.3f, (t - 1 - k * 1.2f) / 11, k, DUST);
        // the stem: four knots of a bow, thick at its foot
        float top = 0.56f * size(open), kx = hx - nx * top, ky = hy - ny * top, kz = hz - nz * top, over = mix(0.30f, 1.15f, down) * g + 0.8f * wilt;
        for (int i = 0; i <= 9; i++) {
            float f = i / 9f, q = 1 - f, c1y = 3.6f * g * (1 - 0.25f * wilt), c2x = kx - nx * over * 0.9f, c2y = ky - ny * over + 0.6f * over + 1.6f * wilt, c2z = kz - nz * over + 0.5f * over;
            knot(q * q * q * bx + 3 * q * q * f * (bx + 0.5f * g) + 3 * q * f * f * c2x + f * f * f * kx, q * q * q * -0.2f + 3 * q * q * f * c1y + 3 * q * f * f * c2y + f * f * f * ky, q * q * q * bz + 3 * q * q * f * (bz + 0.9f * g) + 3 * q * f * f * c2z + f * f * f * kz, (0.30f - 0.13f * f) * (0.35f + 0.65f * g) * (1 - 0.7f * gone));
        }
        for (int k = 0; k < 5; k++) {                                                                       // big leaves, one after another
            int i = 2 + k + (k > 2 ? 1 : 0); float s = smooth((t - 5.5f - 1.6f * k) / 4.5f) * left * (2.3f - 0.22f * k), a = k * 2.5f + 0.6f, c = cos(a), si = sin(a), drop = 0.75f * wilt + 0.08f * sin(t * 0.17f + k);
            if (s > 0.06f) face(m, SunpetalModels.LEAF, VX[i], VY[i], VZ[i], c, 0.55f - 1.6f * drop, si, -c * 0.5f, 1, -si * 0.5f, s, 0.75f * wilt, STRAW, 0);
        }
        grow(m, 8, 0, 0.75f * wilt, STRAW, 1);
        if (t < 9) { float s = 1.5f * smooth((t - 1.5f) / 3) * (1 - smooth((t - 6) / 3)); if (s > 0.05f) put(m, SunpetalModels.COTYL, kx, ky, kz, 0.1f, 1, -0.1f, t * 0.05f, s * 1.6f, 0, 0, 0); }
        float big = size(open) * left * smooth((t - 4.5f) / 3);
        if (big > 0.03f) {
            float lit = span(t, 14, 18, 41, 46);
            put(m, SunpetalModels.BACK, hx, hy, hz, nx, ny, nz, 0.2f, big * 1.02f, 0.8f * wilt, STRAW, 0);
            for (int k = 0; k < 26; k++) {
                boolean low = k >= 13; float a = TAU * (k % 13 + (low ? 0.5f : 0)) / 13, c = cos(a), s = sin(a), lay = mix(1.42f, low ? -0.16f : 0.12f, open) + 0.05f * sin(t * 0.2f + k * 1.7f) - (0.55f + 0.5f * rnd(k, 3)) * wilt, co = cos(lay), si = sin(lay);
                float px = ax * c + ux * s, py = ay * c + uy * s, pz = az * c + uz * s, r = big * 0.90f, back = low ? -0.10f * big : 0;
                face(m, low ? SunpetalModels.PETAL_LOW : SunpetalModels.PETAL, hx + px * r + nx * back, hy + py * r + ny * back, hz + pz * r + nz * back, px * co + nx * si, py * co + ny * si - 0.5f * wilt, pz * co + nz * si, nx * co - px * si, ny * co - py * si, nz * co - pz * si, big * (1.05f - 0.25f * wilt), Math.max(0.16f * lit, 0.8f * wilt), wilt > 0 ? STRAW : SUN, 0);
            }
            put(m, SunpetalModels.FACE, hx, hy, hz, nx, ny, nz, 0, big, wilt > 0 ? 0.6f * wilt : 0.35f * lit, wilt > 0 ? UMBER : 0xFFFFDE70, 0);
            daylight(m, t, hx + nx * 0.35f, hy + ny * 0.35f, hz + nz * 0.35f);
        }
        if (gone > 0) for (int k = 0; k < 5; k++) puff(m, mix(0.2f, 1.5f, k / 4f), 0.3f, mix(8.3f, 11.2f, k / 4f), 1.1f, (t - 51.5f - 0.4f * k) / 6.4f, k, 0xFFC9A25A);
    }
    private static float size(float open) { return 0.42f + 0.58f * open; }

    /** The daylight out of the flower's face: a broad soft cone with an amber skin, brightest at its foot, and dust that glitters in it. */
    private static void daylight(MagicMesh m, float t, float x, float y, float z) {
        float on = span(t, 15.5f, 19, 40, 46), fall = ease((t - 15) / 2.6f);
        if (on <= 0) return;
        float gx = 0, gy = 0.03f, gz = 7.6f, dx = gx - x, dy = gy - y, dz = gz - z, l = len(dx, dy, dz), breath = 1 + 0.03f * sin(t * 0.5f);
        m.sign(SOFT, false, gx, 0.03f, gz, 0, 1, 0, 6.4f * fall, 0, alpha(HONEY, 0.55f * on));
        m.sign(SOFT, true, gx, 0.05f, gz, 0, 1, 0, 5.2f * fall, 0, alpha(SUN, 0.75f * on));
        across(dx, dy, dz);
        for (int k = 0; k < 2; k++) {
            float wide = k == 0 ? 1.10f : 0.70f;
            for (int i = 0; i <= 4; i++) for (int q = 0; q <= 20; q++) {
                float f = i / 4f, a = TAU * (q % 20) / 20, c = cos(a), s = sin(a), r = (0.9f + 3.6f * f * fall) * breath * wide, ox = A[0] * c + B[0] * s, oy = A[1] * c + B[1] * s, oz = A[2] * c + B[2] * s, px = x + dx * f * fall + ox * r, py = Math.max(0.05f, y + dy * f * fall + oy * r), pz = z + dz * f * fall + oz * r;
                float vx = m.eye(0) - px, vy = m.eye(1) - py, vz = m.eye(2) - pz, e = Math.abs(vx * ox + vy * oy + vz * oz) / Math.max(0.1f, len(vx, vy, vz));      // soft where you look along its skin, so it is a body of light and no tent
                m.node(px, py, pz, 0.5f, 0.5f, alpha(k == 0 ? HONEY : SUN, on * (k == 0 ? 0.36f : 0.30f) * e * (i == 4 ? 0 : 1 - 0.17f * i) * (0.86f + 0.14f * sin(a * 3 + t * 0.12f))));
            }
            m.net(SOFT, k == 1, 21);
        }
        m.sprite(SOFT, true, x, y, z, 1.9f, 0, alpha(0xFFFFD968, 0.55f * on));
        for (int k = 0, n = m.some(18, 8); k < n; k++) { float f = frac(rnd(k, 1) + t * 0.012f), a = rnd(k, 2) * TAU + t * 0.02f, r = (0.6f + 3.4f * f) * (float) Math.sqrt(rnd(k, 3)); m.sprite(SOFT, true, x + dx * f + cos(a) * r, y + dy * f + 0.3f * sin(a) * r, z + dz * f + sin(a) * r, 0.07f + 0.05f * sin(t * 0.6f + k * 2), 0, alpha(CREAM, on * sin(PI * f))); }
    }

    // ------------------------------------------------------------------ Bee Line
    private static final float FAR = 13.6f;

    /** Something hums in the staff's flower, a bee looks out, goes in again to fetch the others; then twelve of them, straight as an arrow through everybody; the last has overslept. */
    private static void bees(MagicMesh m, float t) {
        if (t <= 0 || t >= 38) return;
        at(HUMS, t);
        float x = P[0], y = P[1], z = P[2] + 0.12f, hum = span(t, 1, 5, 25, 29);
        if (hum > 0) {
            float b = 1 + 0.12f * sin(t * 2.3f), charge = smooth(t / 8.5f) * (1 - smooth((t - 19) / 3)) + 0.3f;
            m.sprite(SOFT, false, x, y, z, 0.95f * b * charge, 0, alpha(AMBER, 0.5f * hum)); m.sprite(SOFT, true, x, y, z + 0.1f, 0.6f * b * charge, 0, alpha(SUN, 0.8f * hum));
            for (int k = 0; k < 5; k++) { float a = t * 0.9f + k * 1.257f, r = 0.32f + 0.10f * sin(t * 0.7f + k * 2); m.sprite(SOFT, true, x + cos(a) * r, y + sin(a * 1.3f + k) * r, z + 0.22f, 0.075f, 0, alpha(CREAM, 0.9f * hum * charge)); }
        }
        float peep = span(t, 2.5f, 4.6f, 6.6f, 8.2f);
        if (peep > 0.02f) { float look = 0.5f * sin((t - 3) * 1.5f); bee(m, t, 20, x, y, z - 0.35f + 0.55f * peep, look, 0.08f, 1, 0, 0.85f, 0.8f * smooth(peep * 2)); }
        for (int k = 0; k < 12; k++) {
            boolean late = k == 11; float s = late ? 23.5f : 8.4f + 0.80f * k, e = (t - s) / (late ? 8.5f : 6.2f);
            if (e <= 0) continue;
            float ox = late ? 0 : 0.34f * ((k * 2) % 3 - 1), oy = late ? 0.1f : 0.26f * ((k * 5) % 3 - 1);
            if (e < 1) {
                line(s, e, ox, oy, late); float px = P[0], py = P[1], pz = P[2]; line(s, e + 0.02f, ox, oy, late);
                bee(m, t, k, px, py, pz, P[0] - px, P[1] - py, P[2] - pz, late ? 0.5f * sin(t * 0.9f) : 0.12f * sin(t + k), late ? 1.15f : 1.25f - 0.06f * (k % 3), smooth(e * 7));
                for (int q = 0; q <= 16; q++) {                                                             // one loop behind it, then away
                    float f = q / 16f + 0.10f * sin(TAU * q / 16f), g = e - 0.15f * (1 - f); line(s, Math.max(0, g), ox, oy, late); float o = TAU * f * 1.35f - 0.6f, r = 0.50f * (float) Math.pow(Math.max(0, sin(PI * f)), 0.8f);
                    m.point(P[0], P[1] - 0.10f + r * sin(o), P[2] - 0.45f - r * cos(o), 0.035f + 0.045f * f, alpha(blend(AMBER, SUN, f), g <= 0 ? 0 : smooth(f * 2.5f) * smooth((1 - f) * 8) * clamp(q)));
                }
                m.ribbon(SOFT, false, 0, 0.5f);
            }
            float a = (e - 1) * (late ? 8.5f : 6.2f) / 6.5f;
            if (a > 0 && a < 1) {                                                                           // it goes up in pollen
                line(s, 1, ox, oy, late); float g = 1 - a;
                m.sprite(SMOKE, false, P[0], P[1], P[2] + 0.5f * ease(a), 0.35f + 0.75f * ease(a), k + a, alpha(HONEY, 0.55f * g)); m.sprite(SOFT, true, P[0], P[1], P[2], 0.55f * (1 - a), 0, alpha(HONEY, 0.7f * g * g));
                for (int q = 0; q < 4; q++) { float c = q * 1.57f + k, r = 1.1f * ease(a); m.sprite(SOFT, false, P[0] + cos(c) * r, P[1] + sin(c) * r - 0.5f * a * a, P[2] + 0.9f * ease(a), 0.10f * g + 0.02f, 0, alpha(q % 2 == 0 ? HONEY : AMBER, g)); }
            }
        }
    }
    /** The way of a bee: out of the flower on to the line, then dead straight; the late one still sways. */
    private static void line(float start, float e, float ox, float oy, boolean late) {
        at(HUMS, start);
        float f = smooth(e * 3.2f), z = P[2] + 0.2f + (FAR - P[2]) * e;
        P[0] = mix(P[0], ox, f) + (late ? 0.55f * sin(e * 13) * sin(PI * clamp(e)) : 0); P[1] = mix(P[1], 1.35f + oy, f) + (late ? 0.35f * sin(e * 17 + 1) * sin(PI * clamp(e)) : 0); P[2] = z;
    }
    /** One bee, flying along d and rolled a little; its wings really beat, as two blurred blades each. */
    private static void bee(MagicMesh m, float t, int k, float x, float y, float z, float dx, float dy, float dz, float roll, float s, float grown) {
        if (grown < 0.03f) return;
        s *= grown; float l = Math.max(1e-5f, len(dx, dy, dz)); dx /= l; dy /= l; dz /= l;
        float sx = dz, sz = -dx, h = Math.max(1e-4f, len(sx, 0, sz)); sx /= h; sz /= h; float ux = -dy * sz, uy = dz * sx - dx * sz, uz = dy * sx; uy = Math.abs(uy); ux = -Math.abs(dy) * 0 + (dy * -dx) / Math.max(h, 0.2f); uz = (dy * -dz) / Math.max(h, 0.2f);
        float c = cos(roll), si = sin(roll), rx = sx * c + ux * si, ry = uy * si, rz = sz * c + uz * si, vx = ux * c - sx * si, vy = uy * c, vz = uz * c - sz * si;
        y += 0.05f * sin(t * 1.1f + k * 2);
        face(m, SunpetalModels.BEE, x, y, z, dx, dy, dz, vx, vy, vz, s, 0.10f, SUN, 0);
        for (int w = -1; w <= 1; w += 2) for (int p = 0; p < 2; p++) {
            float beat = 0.35f + 0.85f * sin(t * 2.7f + k * 1.7f + p * 1.1f), o = cos(beat) * w, u = sin(beat), long0 = (p == 0 ? 0.84f : 0.60f) * s, wide = (p == 0 ? 0.30f : 0.22f) * s, sweep = p == 0 ? 0.10f : -0.55f, fx = x + dx * s * (0.14f - 0.16f * p) + vx * 0.31f * s, fy = y + dy * s * (0.14f - 0.16f * p) + vy * 0.31f * s, fz = z + dz * s * (0.14f - 0.16f * p) + vz * 0.31f * s;
            float ex = rx * o + vx * u + dx * sweep, ey = ry * o + vy * u + dy * sweep, ez = rz * o + vz * u + dz * sweep;
            for (int q = 0; q <= 2; q++) { float f = q / 2f, b = wide * (q == 0 ? 0.25f : q == 1 ? 1 : 0.55f); m.node(fx + ex * long0 * f + dx * b, fy + ey * long0 * f + dy * b, fz + ez * long0 * f + dz * b, 0.5f, 0.5f, alpha(q == 2 ? HONEY : CREAM, 0.85f)); m.node(fx + ex * long0 * f - dx * b, fy + ey * long0 * f - dy * b, fz + ez * long0 * f - dz * b, 0.5f, 0.5f, alpha(q == 2 ? HONEY : 0xFFFFE9A8, 0.60f)); }
            m.net(SOFT, false, 2);
        }
    }

    // ------------------------------------------------------------------ Honeycomb Shelter
    private static final float WALL = 1.72f, CELL = 0.43f;

    /** The staff's flower draws one cell of wax before the chest; six-cornered cells grow on it to both sides until a half-open wall stands round them, warm honey light rises in it from the bottom and honey runs over the rim; then the wax melts. */
    private static void comb(MagicMesh m, float t) {
        if (t <= 0 || t >= 54) return;
        FlowWet.dye(0xFFA85A08, 0xFFFFB822, 0xFFFFF6D0);
        float pitch = CELL * 1.732f * 1.01f / WALL, level = mix(0, 3.0f, smooth((t - 13) / 12)), melt = clamp((t - 43.5f) / 10);
        if (t > 0.6f && t < 9) {                                                                            // the pen: light that runs along the six sides
            float pen = clamp((t - 0.8f) / 5.2f) * 6, on = 1 - smooth((t - 6.5f) / 2.5f);
            for (int o = 0; o < 2; o++) {
                for (int q = 0; q <= 18; q++) { float g = pen * q / 18, k = (float) Math.floor(g), f = g - k, a = TAU * k / 6, b = TAU * (k + 1) / 6, h = mix(sin(a), sin(b), f) * CELL * 0.95f; m.point(sin(h / WALL) * WALL, 1.27f + mix(cos(a), cos(b), f) * CELL * 0.95f, cos(h / WALL) * WALL, o == 0 ? 0.11f : 0.04f, alpha(o == 0 ? AMBER : 0xFFFFE27A, on * (o == 0 ? 0.6f : 1))); }
                m.ribbon(SOFT, o == 1, 0, 0.5f);
            }
            if (pen < 6) {                                                                                  // from the flower to its point
                float k = (float) Math.floor(pen), f = pen - k, h = mix(sin(TAU * k / 6), sin(TAU * (k + 1) / 6), f) * CELL * 0.95f, py = 1.27f + mix(cos(TAU * k / 6), cos(TAU * (k + 1) / 6), f) * CELL * 0.95f, pz = cos(h / WALL) * WALL;
                at(COMBS, t); m.sprite(SOFT, true, h, py, pz, 0.24f, 0, alpha(CREAM, 0.95f)); m.sprite(SOFT, false, h, py, pz, 0.34f, 0, alpha(HONEY, 0.5f));
                for (int q = 0; q <= 6; q++) { float g = q / 6f; m.point(mix(P[0], h, g), mix(P[1], py, g) + 0.25f * sin(PI * g), mix(P[2] + 0.15f, pz, g) + 0.35f * sin(PI * g), 0.035f + 0.03f * g, alpha(SUN, 0.25f + 0.6f * g)); }
                m.ribbon(SOFT, false, 0, 0.5f);
            }
        }
        for (int row = 0; row < 4; row++) for (int k = -4; k <= 4; k++) {
            if (row % 2 == 1 && k == 4 || row == 3 && (k < -3 || k > 1)) continue;                          // the rim is not even
            float a = (k + (row % 2 == 1 ? 0.5f : 0)) * pitch, y = 0.40f + row * CELL * 1.5f * 1.01f, away = len(a * WALL, (y - 1.05f) * 1.3f, 0), s = 4.6f + away * 2.35f, e = (t - s) / 3.2f;
            if (row == 1 && (k == 0 || k == -1)) { s = 5; e = (t - s) / 2; }
            if (e <= 0) continue;
            float late = clamp(melt * 1.55f - 0.18f * (3 - row) - 0.10f * rnd(k + 9, row)), grown = (e < 1 ? ease(e) + 0.18f * sin(PI * e) : 1) * (1 - smooth(late * 1.05f - 0.05f)), sa = sin(a), ca = cos(a), yy = mix(y, 0.10f, late * late), sag = 1 - 0.5f * late;
            if (grown < 0.04f) continue;
            float nx = sa, nz = ca, fx = sa * WALL, fz = ca * WALL, inside = level > y - CELL ? smooth((level - y + CELL) / CELL) : 0, size = CELL * grown;
            Props.thing(m, KIT, SunpetalModels.CELL, fx, yy, fz, 0, 1, 0, nz, 0, -nx, size, -9, 99, 1, 0.22f * inside + 0.6f * late, HONEY, 0);
            float full = Math.min(1, (level - (y - CELL * 0.8f)) / (CELL * 1.6f));
            if (full > 0.02f && late < 0.6f) pane(m, fx, yy, fz, nz, -nx, size * 0.80f, full, t + k * 1.7f + row, 1 - late * 1.6f);
        }
        float glow = span(t, 12, 20, 42, 50);
        if (glow > 0) { m.sign(SOFT, true, 0, 0.05f, 0.4f, 0, 1, 0, 3.2f, 0, alpha(HONEY, 0.6f * glow)); m.sprite(SOFT, true, 0, 1.1f, 1.2f, 1.7f, 0, alpha(HONEY, 0.20f * glow)); }
        for (int k = 0; k < 4; k++) {                                                                       // honey over the rim
            float from = 21 + 2.6f * k, run = smooth((t - from) / 13) * (k % 2 == 0 ? 1.25f : 0.8f) + 1.0f * melt, a = (k == 0 ? 0 : k == 1 ? -2 : k == 2 ? 2.5f : 1) * pitch, top = k == 2 ? 1.93f : 2.60f, r = WALL + CELL * 0.50f, thin = 1 - smooth((t - 45.5f) / 5);
            if (t <= from || thin <= 0.02f) continue;
            top *= 1 - 0.75f * smooth(melt); run = Math.min(run, top - 0.06f);
            for (int i = 0; i < 7; i++) { float f = i / 6f, w = a + 0.05f * sin(f * 5 + k) * f, rr = mix(WALL - 0.05f, r, smooth(f * 5)); FlowParts.X[i] = sin(w) * rr; FlowParts.Z[i] = cos(w) * rr; FlowParts.Y[i] = top + 0.03f - (run + 0.05f) * f; FlowParts.W[i] = (0.085f - 0.045f * f + 0.012f * sin(f * 9 - t * 0.5f)) * thin * (i == 0 ? 0.35f : 1); }
            FlowWet.rope(m, 7, 5, 1);
            FlowWet.glob(m, FlowParts.X[6], FlowParts.Y[6], FlowParts.Z[6], 0, -1, 0, 0.105f * thin * smooth((t - from) / 4), 0.9f, t, k, 5, 1);
        }
        if (melt > 0) for (int k = 0; k < 4; k++) { float a = (k - 1.5f) * 0.95f, s = smooth(melt * 2.2f - 0.1f * (k % 3)) * (1 - smooth((t - 50) / 3.8f)); if (s > 0.03f) mound(m, sin(a) * WALL, cos(a) * WALL, 0.46f * s, 0.12f * s, t); }
    }
    /** The honey in one cell: a pane that is filled from below, darker at its foot, with a bright level. */
    private static void pane(MagicMesh m, float x, float y, float z, float sx, float sz, float r, float full, float t, float on) {
        float top = -r + 2 * r * full, pulse = 0.88f + 0.12f * sin(t * 0.35f);
        for (int side = 0; side < 4; side++) {
            float h = side == 0 ? -r : side == 1 ? Math.min(-r * 0.5f, top) : side == 2 ? Math.min(r * 0.5f, top) : top, w = h <= -r * 0.5f ? (h + r) * 1.732f : h <= r * 0.5f ? r * 0.866f : (r - h) * 1.732f; w = Math.max(0, w);
            int c = alpha(blend(AMBER, SUN, clamp(0.5f + h / (2 * r)) * 0.8f), on * pulse * (0.62f - 0.10f * side));
            m.node(x - sx * w, y + h, z - sz * w, 0.5f, 0.5f, c); m.node(x + sx * w, y + h, z + sz * w, 0.5f, 0.5f, c);
        }
        m.net(SOFT, false, 2);
    }

    // ------------------------------------------------------------------ Petal Parasol
    private static final int PETALS = 12;
    /** The staff goes up and its flower folds its petals to a tall bud; it snaps open to a parasol of cream and plum petals on ribs, five blocks wide, turns once while spots of sun dance under it, and folds again. */
    private static void parasol(MagicMesh m, float t) {
        if (t <= 0 || t >= 48) return;
        at(LIFTS, t);
        float grown = smooth((t - 1) / 7) * (1 - smooth((t - 41.5f) / 5.5f)), o = (t - 11) / 2.6f, open = o <= 0 ? 0 : o < 1 ? ease(o) * 1.13f : 1 + 0.13f * (float) Math.exp(-(t - 13.6f) * 0.45f) * cos((t - 13.6f) * 1.05f); open *= 1 - smooth((t - 36.5f) / 5.5f);
        if (grown < 0.03f) return;
        float hold = 1 - 0.10f * span(t, 8.5f, 10.5f, 10.8f, 11.8f), turn = TAU * smooth((t - 13.5f) / 25) + 0.2f, x = P[0] - 0.02f, y = P[1] - 0.12f, z = P[2] - 0.04f, ax = 0.06f + 0.03f * sin(t * 0.2f), az = -0.02f + 0.03f * cos(t * 0.17f), breathe = 0.05f * sin(t * 0.31f) * clamp(open);
        across(ax, 1, az);
        float nx = N[0], ny = N[1], nz = N[2], ux = A[0], uy = A[1], uz = A[2], vx = B[0], vy = B[1], vz = B[2], reach = 2.72f * grown * hold * (0.52f + 0.48f * clamp(open * 1.2f));
        // the run of a petal: how far out and how high at every step from the middle to the rim
        float r = 0.07f, h = 0.10f + 0.62f * clamp(open); PR[0] = r; PH[0] = h;
        for (int i = 1; i <= 5; i++) { float f = (i - 0.5f) / 5, bud = 0.52f - 0.72f * f, wide = 1.36f + 0.80f * f * f + breathe, g = mix(bud, wide, open); r += sin(g) * reach / 5; h += cos(g) * reach / 5; PR[i] = Math.max(0.03f, r); PH[i] = h; }
        knot(x, y, z, 0.05f * grown); knot(x + nx * PH[0], y + ny * PH[0], z + nz * PH[0], 0.04f * grown); grow(m, 5, 0, 0.1f, SUN, 1);
        for (int layer = 0; layer < 2; layer++) for (int k = 0; k < PETALS; k++) {
            int cell = layer == 1 ? 96 : k % 2 == 0 ? 0 : 48; float low = layer == 1 ? -0.045f : 0;
            for (int i = 0; i <= 5; i++) for (int c = 0; c <= 2; c++) {
                float f = i / 5f, half = PI / PETALS * (i == 5 ? 0.66f : 1.03f), a = turn + TAU * (k + 0.5f) / PETALS + (c - 1) * half, puff = c == 1 ? 0.10f * sin(PI * Math.min(1, f * 1.1f)) * grown : 0, rr = PR[i] * (i == 5 ? (c == 1 ? 1.09f : 0.99f) : 1) * (layer == 1 ? 0.985f : 1), hh = PH[i] + low + puff * clamp(open) - (i == 5 && c == 1 ? 0.05f * open : 0), ca = cos(a), sa = sin(a), dx = ux * ca + vx * sa, dy = uy * ca + vy * sa, dz = uz * ca + vz * sa;
                float through = layer == 1 ? 0.92f + 0.10f * f : 0.86f + 0.14f * f + 0.08f * dx * open - 0.10f * dz * open;
                m.node(x + nx * hh + dx * rr, y + ny * hh + dy * rr, z + nz * hh + dz * rr, (cell + 0.5f + 47 * c / 2f) / 256, (144.5f + 79 * (1 - f)) / 256, shade(layer == 0 ? WHITE : k % 2 == 0 ? 0xFFFFF0CC : 0xFFC98AA0, through, 1));
            }
            m.net(KIT, false, 3);
        }
        for (int k = 0; k < PETALS; k++) {                                                                  // ribs under every seam
            float a = turn + TAU * k / PETALS, ca = cos(a), sa = sin(a), dx = ux * ca + vx * sa, dy = uy * ca + vy * sa, dz = uz * ca + vz * sa;
            for (int i = 0; i <= 5; i++) { float rr = i < 5 ? PR[i] : mix(PR[4], PR[5], 0.55f), hh = (i < 5 ? PH[i] : mix(PH[4], PH[5], 0.55f)) - 0.065f; knot(x + nx * hh + dx * rr, y + ny * hh + dy * rr, z + nz * hh + dz * rr, (0.034f - 0.014f * i / 5) * grown); }
            grow(m, 3, k * 0.1f, 0.25f, HONEY, 1);
        }
        put(m, SunpetalModels.HEAD, x + nx * (PH[0] + 0.05f), y + ny * (PH[0] + 0.05f), z + nz * (PH[0] + 0.05f), nx, ny, nz, turn, 0.62f * grown * clamp(open), 0.1f, SUN, 0);
        float snap = span(t, 11.2f, 13, 13.5f, 20), sun = span(t, 13, 17, 36, 41);
        if (snap > 0) for (int k = 0; k < PETALS; k++) {                                                    // the clap as it opens: a drop of sun is thrown off the tip of every petal
            float a = turn + TAU * (k + 0.5f) / PETALS, ca = cos(a), sa = sin(a), dx = ux * ca + vx * sa, dz = uz * ca + vz * sa, e = (t - 11.5f) / 8.5f, d = PR[5] + 1.3f * ease(e), yy = y + PH[5] + 0.35f * sin(PI * e) - 1.1f * e * e;
            m.sprite(SOFT, false, x + dx * d, yy, z + dz * d, 0.24f * snap, 0, alpha(HONEY, 0.8f * snap)); m.sprite(SOFT, true, x + dx * d, yy, z + dz * d, 0.15f * snap, 0, alpha(SUN, snap));
        }
        if (sun <= 0) return;
        m.sign(SOFT, false, x, 0.025f, z, 0, 1, 0, 3.7f, 0, alpha(0xFF2A1420, 0.60f * sun));                      // its shade, and the sun that comes through the petals
        for (int k = 0, n = m.some(26, 14); k < n; k++) {
            float d = 2.45f * (float) Math.sqrt((k + 0.7f) / n), a = k * 2.4f + turn, wob = 0.16f, on = sun * (0.55f + 0.45f * sin(t * 0.45f + k * 2.1f)), s = 0.24f + 0.20f * rnd(k, 8) + 0.03f * sin(t * 0.6f + k), px = x + cos(a) * d + wob * sin(t * 0.33f + k), pz = z + sin(a) * d + wob * cos(t * 0.29f + k * 1.6f);
            m.sign(SOFT, false, px, 0.035f, pz, 0, 1, 0, s * 1.7f, 0, alpha(HONEY, 0.75f * on)); m.sign(SOFT, true, px, 0.045f, pz, 0, 1, 0, s * 1.25f, 0, alpha(SUN, on));
        }
        for (int k = 0; k < 7; k++) { float a = k * 2.4f + turn, yy = 0.45f + 1.45f * rnd(k, 12) + 0.10f * sin(t * 0.4f + k * 2); m.sprite(SOFT, true, cos(a) * 0.40f, yy, sin(a) * 0.34f, 0.17f, 0, alpha(SUN, sun * (0.5f + 0.4f * sin(t * 0.5f + k * 1.9f)))); }
    }
    private static final float[] PR = new float[6], PH = new float[6];
}
