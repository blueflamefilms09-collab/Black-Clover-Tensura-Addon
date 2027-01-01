package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * The ten attacks of the Verdant Oracle (docs/owner/art/follower_rework/kits_ur6.md): one thing of the forest each, really built ({@link OracleModels}, {@link OracleModels2}, from Blender: verdant_oracle/kit/make_kit.py), that sprouts, unrolls, thickens and opens,
 * and sap: thick golden-green drops and threads that run along living things. The poses are in verdant_oracle/effects/*.py. Render thread only, nothing is allocated while drawing.
 */
final class OracleMoves {
    private OracleMoves() {}

    static final java.util.Set<String> MOVES = java.util.Set.of("oracle_two_leaves_open", "oracle_an_apple_each", "oracle_maple_keys", "oracle_fairy_ring_after_rain", "oracle_beanstalk_in_a_hurry", "oracle_one_leaf_carries", "oracle_under_the_willow", "oracle_garden_without_winter", "oracle_something_hungry_grows_here", "oracle_the_owl_already_knows");
    private static final int KIT = KIT_ORACLE, SIGN = SIGN_ORACLE;
    private static final int WHITE = 0xFFFFFDF0, PALE = 0xFFFFF2B0, GOLD = 0xFFFFC92E, AMBER = 0xFFD98A10, SAP = 0xFFD8DC2C, LEAFY = 0xFF7FCB2E, GREEN = 0xFF3C8A22, DARK = 0xFF17401C, EARTH = 0xFF4A3420, FROST = 0xFF9CC4EE;
    private static final float TAU = 6.2832f, PI = 3.1416f;

    static boolean draw(String move, MagicMesh m, float t) {
        switch (move) {
            case "oracle_garden_without_winter" -> garden(m, t);
            case "oracle_something_hungry_grows_here" -> hungry(m, t);
            case "oracle_the_owl_already_knows" -> owl(m, t);
            case "oracle_two_leaves_open" -> twoLeaves(m, t);
            case "oracle_an_apple_each" -> apples(m, t);
            case "oracle_maple_keys" -> mapleKeys(m, t);
            case "oracle_fairy_ring_after_rain" -> fairyRing(m, t);
            case "oracle_beanstalk_in_a_hurry" -> beanstalk(m, t);
            case "oracle_one_leaf_carries" -> oneLeaf(m, t);
            case "oracle_under_the_willow" -> willow(m, t);
            default -> { return false; }
        }
        return true;
    }

    // ------------------------------------------------------------------ frames: side (0-2), up (3-5), front (6-8), all of length 1, a place (9-11) and a size (12)
    private static final float[] A = new float[13], B = new float[13], C = new float[13], R = new float[9], N = new float[9];
    /** Yaw towards +x, pitch = the front goes up, roll = the +x side goes up. */
    private static void turn(float yaw, float pitch, float roll) {
        float cy = cos(yaw), sy = sin(yaw), cp = cos(pitch), sp = sin(pitch), cr = cos(roll), sr = sin(roll), ux = -sy * sp, uy = cp, uz = -cy * sp;
        R[0] = cy * cr + ux * sr; R[1] = uy * sr; R[2] = -sy * cr + uz * sr; R[3] = ux * cr - cy * sr; R[4] = uy * cr; R[5] = uz * cr + sy * sr; R[6] = sy * cp; R[7] = sp; R[8] = cy * cp;
    }
    private static float[] at(float[] o, float x, float y, float z, float yaw, float pitch, float roll, float size) { turn(yaw, pitch, roll); System.arraycopy(R, 0, o, 0, 9); o[9] = x; o[10] = y; o[11] = z; o[12] = size; return o; }
    /** Hangs on another frame at a place of it, with a turn and a size of its own. */
    private static float[] on(float[] o, float[] p, float x, float y, float z, float yaw, float pitch, float roll, float size) {
        turn(yaw, pitch, roll); float s = p[12], X = spot(p, 0, x, y, z), Y = spot(p, 1, x, y, z), Z = spot(p, 2, x, y, z);
        for (int k = 0; k < 9; k += 3) for (int j = 0; j < 3; j++) N[k + j] = p[j] * R[k] + p[3 + j] * R[k + 1] + p[6 + j] * R[k + 2];
        System.arraycopy(N, 0, o, 0, 9); o[9] = X; o[10] = Y; o[11] = Z; o[12] = s * size; return o;
    }
    /** Where a place of a frame lies in the world. */
    private static float spot(float[] p, int axis, float x, float y, float z) { return p[9 + axis] + (p[axis] * x + p[3 + axis] * y + p[6 + axis] * z) * p[12]; }
    /** A frame whose up is the direction given, rolled round it. */
    private static float[] aim(float[] o, float x, float y, float z, float dx, float dy, float dz, float roll, float size) {
        float l = Math.max(1e-5f, len(dx, dy, dz)); dx /= l; dy /= l; dz /= l;
        float ax = dy, ay = -dx, az = 0; if (Math.abs(dz) > 0.97f) { ax = 1; ay = 0; az = -dx / dz; } l = Math.max(1e-5f, len(ax, ay, az)); ax /= l; ay /= l; az /= l;
        float bx = ay * dz - az * dy, by = az * dx - ax * dz, bz = ax * dy - ay * dx, c = cos(roll), s = sin(roll); o[0] = ax * c + bx * s; o[1] = ay * c + by * s; o[2] = az * c + bz * s; o[3] = dx; o[4] = dy; o[5] = dz;
        o[6] = o[1] * dz - o[2] * dy; o[7] = o[2] * dx - o[0] * dz; o[8] = o[0] * dy - o[1] * dx; o[9] = x; o[10] = y; o[11] = z; o[12] = size; return o;
    }
    private static float len(float x, float y, float z) { return (float) Math.sqrt(x * x + y * y + z * z); }
    /** How far the next thing has turned to {@link #tone}, and how far it is gone from the top down; put back to 0 after every thing. */
    private static float hot, gone; private static int tone = PALE;
    private static void put(MagicMesh m, Props.Model d, float[] f) { put(m, d, f, -99, 99); }
    private static void put(MagicMesh m, Props.Model d, float[] f, float from, float to) { if (f[12] > 0.01f) Props.thing(m, KIT, d, f[9], f[10], f[11], f[3], f[4], f[5], f[0], f[1], f[2], f[12], from, to, 1, hot, tone, gone); hot = gone = 0; }

    // ------------------------------------------------------------------ things that bend: a model that stands along +y laid along a line, always whole, so a short line is a small sprout with the same tip
    private static final int MAX = 41;
    private static final float[] LX = new float[MAX], LY = new float[MAX], LZ = new float[MAX], LW = new float[MAX], SX = new float[MAX], SY = new float[MAX], SZ = new float[MAX], UX = new float[MAX], UY = new float[MAX], UZ = new float[MAX];
    private static int line;
    /** The next point of the line and how thick the model is there. */
    private static void way(float x, float y, float z, float wide) { if (line >= MAX) return; LX[line] = x; LY[line] = y; LZ[line] = z; LW[line++] = wide; }
    private static final float[] c = new float[12], share = new float[4]; private static final int[] q = new int[4];
    /** How far the bent thing has turned to {@link #tone} at its foot and at its tip, how it is lit at the back (0 = as in front), and how much of it is there. */
    private static float warmA, warmB, back, seen = 1;
    /** The model is {@code high} high; (sx, sy, sz) = where its x axis looks at the foot; {@code twist} turns it round the line, all along. */
    private static void bend(MagicMesh m, Props.Model d, float high, float sx, float sy, float sz, float twist) {
        int n = line - 1; line = 0; if (n < 1 || seen <= 0.01f) { warmA = warmB = back = 0; seen = 1; return; }
        for (int i = 0; i <= n; i++) {
            int a = Math.max(0, i - 1), b = Math.min(n, i + 1); float tx = LX[b] - LX[a], ty = LY[b] - LY[a], tz = LZ[b] - LZ[a], l = Math.max(1e-5f, len(tx, ty, tz)); tx /= l; ty /= l; tz /= l;
            float k = sx * tx + sy * ty + sz * tz; sx -= tx * k; sy -= ty * k; sz -= tz * k; l = len(sx, sy, sz); if (l < 1e-3f) { sx = ty; sy = -tx; sz = 0; l = Math.max(1e-3f, len(sx, sy, sz)); } sx /= l; sy /= l; sz /= l;
            float fx = sy * tz - sz * ty, fy = sz * tx - sx * tz, fz = sx * ty - sy * tx, g = twist * i / n, cg = cos(g), sg = sin(g);
            SX[i] = sx * cg + fx * sg; SY[i] = sy * cg + fy * sg; SZ[i] = sz * cg + fz * sg; UX[i] = fx * cg - sx * sg; UY[i] = fy * cg - sy * sg; UZ[i] = fz * cg - sz * sg;
        }
        float ex = m.eye(0), ey = m.eye(1), ez = m.eye(2);
        for (int i = 0; i < d.faces; i++) {
            for (int k = 0; k < 4; k++) {
                int p = i * 12 + k * 3; float s = clamp(d.at[p + 1] / high), f = s * n; int j = Math.min(n - 1, (int) f); f -= j; share[k] = s; float w = mix(LW[j], LW[j + 1], f), x = d.at[p] * w, z = d.at[p + 2] * w;
                c[k * 3] = mix(LX[j], LX[j + 1], f) + mix(SX[j], SX[j + 1], f) * x + mix(UX[j], UX[j + 1], f) * z; c[k * 3 + 1] = mix(LY[j], LY[j + 1], f) + mix(SY[j], SY[j + 1], f) * x + mix(UY[j], UY[j + 1], f) * z; c[k * 3 + 2] = mix(LZ[j], LZ[j + 1], f) + mix(SZ[j], SZ[j + 1], f) * x + mix(UZ[j], UZ[j + 1], f) * z;
            }
            float ax = c[6] - c[0], ay = c[7] - c[1], az = c[8] - c[2], bx = c[9] - c[3], by = c[10] - c[4], bz = c[11] - c[5], nx = ay * bz - az * by, ny = az * bx - ax * bz, nz = ax * by - ay * bx, l = len(nx, ny, nz); if (l < 1e-8f) continue; nx /= l; ny /= l; nz /= l;
            float pale = 0; if (nx * (ex - c[0]) + ny * (ey - c[1]) + nz * (ez - c[2]) <= 0) { if ((d.kind[i] & 7) != 4) continue; nx = -nx; ny = -ny; nz = -nz; pale = back; }
            float lit = 0.84f + 0.13f * ny + 0.15f * (nx * 0.55f - nz * 0.83f);
            for (int k = 0; k < 4; k++) { int col = d.col[i * 4 + k]; float w = clamp(mix(warmA, warmB, share[k])); if (pale > 0) col = blend(col, 0xFFDDEBD2, pale); col = blend(col, tone, w); q[k] = shade(col, mix(lit, 1, w), 250 * seen); }
            int o = i * 8; m.node(c[0], c[1], c[2], d.uv[o], d.uv[o + 1], q[0]); m.node(c[3], c[4], c[5], d.uv[o + 2], d.uv[o + 3], q[1]); m.node(c[9], c[10], c[11], d.uv[o + 6], d.uv[o + 7], q[3]); m.node(c[6], c[7], c[8], d.uv[o + 4], d.uv[o + 5], q[2]); m.net(KIT, false, 2);
        }
        warmA = warmB = back = 0; seen = 1;
    }
    private static int shade(int col, float k, float a) { return (int) a << 24 | Math.min(255, (int) ((col >> 16 & 255) * k)) << 16 | Math.min(255, (int) ((col >> 8 & 255) * k)) << 8 | Math.min(255, (int) ((col & 255) * k)); }
    /** A place and a direction on the line of {@link #way}, before it is bent. */
    private static float along(float[] of, float f) { float g = clamp(f) * (line - 1); int j = Math.min(line - 2, (int) g); return mix(of[j], of[j + 1], g - j); }

    // ------------------------------------------------------------------ sap: a thick thread with a dark edge and a line of light, turned to you; the drops on it are the model
    /** The sap cell of the sheet; it must follow kit/paint_kit.py. */
    private static final float SU0 = 0.09766f, SU1 = 0.15234f, SV0 = 0.80078f, SV1 = 0.91797f;
    private static void sap(MagicMesh m, float on) {
        int n = line; line = 0; if (n < 2 || on <= 0.01f) return;
        for (int i = 0; i < n; i++) {
            int a = Math.max(0, i - 1), b = Math.min(n - 1, i + 1); float dx = LX[b] - LX[a], dy = LY[b] - LY[a], dz = LZ[b] - LZ[a], ex = m.eye(0) - LX[i], ey = m.eye(1) - LY[i], ez = m.eye(2) - LZ[i], x = dy * ez - dz * ey, y = dz * ex - dx * ez, z = dx * ey - dy * ex, w = LW[i] / Math.max(1e-4f, len(x, y, z)); x *= w; y *= w; z *= w;
            int col = alpha(0xFAFFFFFF, on); float v = i % 2 == 0 ? SV0 : SV1; m.node(LX[i] - x, LY[i] - y, LZ[i] - z, SU0, v, col); m.node(LX[i] + x, LY[i] + y, LZ[i] + z, SU1, v, col);
        }
        m.net(KIT, false, 2);
    }
    private static void drop(MagicMesh m, float x, float y, float z, float size, float dx, float dy, float dz) { if (size <= 0.02f) return; hot = 0.30f; tone = 0xFFFFE24E; put(m, OracleModels.DROP, aim(C, x, y, z, dx, dy, dz, 0, size)); }

    // ------------------------------------------------------------------ their own brushes, in the corners of the sigil's picture
    private static final int PUFF = 0, STAR = 1, SHADE = 2, GLINT = 3; private static final float[] F = new float[10];
    private static void brush(MagicMesh m, int kind, boolean light, float x, float y, float z, float half, float turn, int argb) {
        if (half < 0.01f || argb >>> 24 < 3) return; m.facing(x, y, z, F); float c = cos(turn) * half, s = sin(turn) * half; corners(m, kind, light, x, y, z, F[3] * c + F[6] * s, F[4] * c + F[7] * s, F[5] * c + F[8] * s, F[6] * c - F[3] * s, F[7] * c - F[4] * s, F[8] * c - F[5] * s, argb);
    }
    /** The same picture lying on the ground. */
    private static void print(MagicMesh m, int kind, float x, float y, float z, float half, float turn, int argb) { float c = cos(turn) * half, s = sin(turn) * half; if (argb >>> 24 >= 3) corners(m, kind, false, x, y, z, c, 0, s, -s, 0, c, argb); }
    private static void corners(MagicMesh m, int kind, boolean light, float x, float y, float z, float ax, float ay, float az, float bx, float by, float bz, int argb) {
        final float E = 36.5f / 256; float u0 = kind == STAR || kind == GLINT ? 1 - E : 0.002f, v0 = kind >= SHADE ? 1 - E : 0.002f, u1 = u0 + E - 0.004f, v1 = v0 + E - 0.004f;
        m.node(x - ax - bx, y - ay - by, z - az - bz, u0, v1, argb); m.node(x + ax - bx, y + ay - by, z + az - bz, u1, v1, argb); m.node(x - ax + bx, y - ay + by, z - az + bz, u0, v0, argb); m.node(x + ax + bx, y + ay + by, z + az + bz, u1, v0, argb); m.net(SIGN, light, 2);
    }
    /** A soft even spot that lies on the ground. */
    private static void pool(MagicMesh m, boolean light, float x, float y, float z, float r, int argb) { m.sign(SOFT, light, x, y + 0.035f, z, 0, 1, 0, r, 0, argb); }

    // ------------------------------------------------------------------ time and places
    /** Grows past its size and settles: 0 .. 1.12 .. 1. */
    private static float spring(float x) { x = clamp(x); float y = x - 1; return 1 + 2.4f * y * y * y + 1.4f * y * y; }
    /** A value that slides softly through moments: tick, value, tick, value ... (the pose files use the same curve). */
    private static float key(float t, float[] k) {
        if (t <= k[0]) return k[1];
        for (int i = 2; i < k.length; i += 2) if (t < k[i]) return mix(k[i - 1], k[i + 1], smooth((t - k[i - 2]) / (k[i] - k[i - 2])));
        return k[k.length - 1];
    }
    /** How many friends or foes the move goes to, and where the i-th stands; without a game the examples given. */
    private static int count(MagicMesh m, float[] own, int most) { return m.places < 0 ? Math.min(most, own.length / 3) : Math.min(most, m.places); }
    private static float place(MagicMesh m, float[] own, int i, int axis) { return m.places < 0 ? own[i * 3 + axis] : m.place[i * 3 + axis]; }
    private static final float[] FRIENDS = {4.2f, 0, 3.4f, -3.8f, 0, 3.0f, 3.4f, 0, -3.6f};
    /** The seed on the palms when both arms are lifted {@code arm} degrees. */
    private static float seedY, seedZ;
    private static void seedAt(float arm) { float a = (arm + 25.4f) * 0.017453f; seedY = 1.375f - 0.51f * cos(a); seedZ = 0.51f * sin(a); }

    // ------------------------------------------------------------------ Garden Without Winter
    private static final float[] GARDEN_ARM = {0, 32, 9, 44, 16, 30};
    /** The seed goes into the ground and a sigil draws itself round it; outside it turns winter, inside a whole garden grows; warm light, sap climbs up every friend; then it all folds itself back into the seed. */
    private static void garden(MagicMesh m, float t) {
        if (t <= 0 || t >= 116) return;
        // the seed: out of the hands, into the ground, and back
        if (t >= 9 && t <= 107) {
            float sink = smooth((t - 9) / 6), lift = smooth((t - 98) / 9); seedAt(44); float y = mix(mix(seedY - 0.42f, 0.02f, sink), seedY - 0.20f, lift), z = mix(mix(seedZ + 0.16f, 0.95f, sink), seedZ + 0.12f, lift), beat = 1 + 0.10f * sin(t * 0.45f);
            hot = 0.25f + 0.2f * sin(t * 0.45f); put(m, OracleModels.SEED, at(A, 0, y, z, 0, 0, 0, 1.15f * beat)); m.light(0, y + 0.25f, z, 1.1f * beat, GOLD, 0.8f);
        }
        float drawn = smooth((t - 11) / 28), broken = clamp((t - 45) / 11), cold = span(t, 12, 34, 92, 108), warm = span(t, 48, 58, 88, 102), fold = smooth((t - 90) / 17);
        // the ground: dark under the sigil, snow outside, fresh green inside
        if (t > 11 && t < 57) { pool(m, false, 0, 0, 0, 7.4f, alpha(DARK, 0.80f * smooth((t - 11) / 12) * (1 - broken))); m.sigil(SIGN, 0, 0.10f, 0, 0, 1, 0, 5.6f, t * 0.005f, 0.09f, drawn, broken, 0xF0FFF0B0, 0xF0FFE27A); }
        if (cold > 0.02f) { int a = alpha(0xFFEAF4FF, 0), b = alpha(0xFFF2F8FF, 0.95f * cold); m.ring(0.03f, 8.7f, a); m.ring(0.05f, 10.2f, b); m.ring(0.05f, 13.2f, b); m.ring(0.03f, 15.6f, a); m.turned(SMOKE, false, 0, 0, 0, 0, 1, 0, 16, 8, 2, 0, 0, 0, EVEN); }
        for (int i = 0; i < 10; i++) { float up = smooth((t - 15 - 1.1f * (i * 7 % 10)) / 13), down = smooth((t - 96 - 0.7f * (i * 3 % 10)) / 10); if (up <= 0.01f || down >= 1) continue; at(A, 0, -1.45f * (1 - up) - 1.5f * down, 0, i * TAU / 10 + 0.31f, 0, 0, 1); gone = 0.5f * down; put(m, OracleModels2.WINTERHEDGE, A); }
        for (int i = 0, n = m.some(22, 12); i < n; i++) {
            float a = i * 2.39996f + 0.10f * sin(t * 0.05f + i), r = 8.9f + 4.6f * rnd(i, 1), f = frac(t * (0.013f + 0.006f * rnd(i, 2)) + rnd(i, 3)), y = 8.5f * (1 - f), x = sin(a) * r + 0.5f * sin(t * 0.09f + i * 2), z = cos(a) * r, on = cold * clamp(f * 6) * clamp(y * 1.5f); brush(m, STAR, false, x, y, z, 0.20f + 0.16f * rnd(i, 4), t * 0.05f + i, alpha(i % 3 == 0 ? 0xFFB6D2F6 : 0xFFF2F8FF, on));
        }
        if (t < 26) return;
        // May: a wave of green runs out from the seed, and what it passes grows
        float wave = 11 * smooth((t - 28) / 24);
        for (int i = 0; i < 9; i++) { float up = grown(t, wave, 7.0f + (i * 4 % 9) * 0.22f, 8), k = fold(t, 8); if (up <= 0.01f || k <= 0.01f) continue; float a = (i + 1) * TAU / 10; at(A, 0, -1.2f * (1 - up) , 0, a, 0, 0, k); put(m, OracleModels2.HEDGE, A); }
        thing(m, t, wave, OracleModels2.ARBOUR, 0, 0, 0.35f, 1.0f, 5.6f, 12, 0.30f);
        thing(m, t, wave, OracleModels2.BLOOMTREE, -3.4f, -5.0f, 0.6f, 1.06f, 7, 11, 1.2f); thing(m, t, wave, OracleModels2.BLOOMTREE, 4.0f, 5.6f, 2.4f, 0.92f, 7, 11, 4.4f);
        thing(m, t, wave, OracleModels2.GATE, 0, 8.0f, 0, 1.12f, 4, 9, 0); thing(m, t, wave, OracleModels2.BIRDBATH, -4.9f, 3.7f, 2.2f, 1.0f, 2.2f, 8, 0);
        for (int i = 0, n = m.some(9, 4); i < n; i++) { float a = i * 2.39996f + 0.7f, r = 2.9f + 4.4f * (float) Math.sqrt(rnd(i, 7)), up = grown(t, wave, r, 5) * fold(t, r); put(m, OracleModels2.TUFT, at(A, sin(a) * r * fold(t, r), 0, cos(a) * r * fold(t, r), i, 0.10f * sin(t * 0.1f + i), 0, up * (0.8f + 0.5f * rnd(i, 8)))); }
        if (t < 54) { float r = wave, on = span(t, 28, 32, 46, 54); m.ring(0, r * 0.72f, alpha(LEAFY, 0)); m.ring(0.35f, r * 0.94f, alpha(LEAFY, 0.75f * on)); m.ring(0.10f, r + 0.25f, alpha(PALE, 0.9f * on)); m.turned(FLAME, false, 0, 0.05f, 0, 0, 1, 0, 18, 7, 0.8f, -t * 0.03f, 0, 0, EVEN); }
        if (warm > 0.02f) {                                                          // the light of a clear morning falls in from high up
            for (int i = 0; i < 5; i++) { float a = i * 1.26f + 0.3f, r = i == 0 ? 0.4f : 4.4f, x = sin(a) * r, z = cos(a) * r, w = 1.35f + 0.45f * rnd(i, 9), on = warm * (0.75f + 0.25f * sin(t * 0.08f + i * 2)); for (int k = 0; k <= 4; k++) { float f = k / 4f; m.point(x + 4.2f * (1 - f), 10.5f * (1 - f) + 0.1f, z - 2.4f * (1 - f), w * (0.55f + 0.45f * f), alpha(k == 0 ? PALE : 0xFFFFE07A, on * 0.62f * clamp(k * 0.8f) * (k == 4 ? 0.4f : 1))); } m.ribbon(SOFT, false, 0, 0.5f); }
            pool(m, false, 0, 0.02f, 0, 8.8f, alpha(0xFFC8E84A, 0.62f * warm));
            for (int i = 0, n = m.some(12, 5); i < n; i++) { float s = i % 2 == 0 ? 1 : -1, f = frac((t - 48) * 0.022f + rnd(i, 5)), x = (s > 0 ? 4.0f : -3.4f) + 2.2f * (rnd(i, 6) - 0.5f) + 0.6f * sin(t * 0.12f + i), z = (s > 0 ? 5.6f : -5.0f) + 2.2f * (rnd(i, 7) - 0.5f) - s * 1.4f * f; flake(m, PETAL, x, 4.6f * (1 - f) + 0.05f, z, 0.18f, t * 0.14f + i, clamp(f * 8) * clamp((1 - f) * 5) * warm, 0xFFFFE4EA); }
        }
        int n = count(m, FRIENDS, 5);
        for (int i = -1; i < n; i++) {
            float x = i < 0 ? 0 : place(m, FRIENDS, i, 0), y = i < 0 ? -0.1f : place(m, FRIENDS, i, 1), z = i < 0 ? 0.1f : place(m, FRIENDS, i, 2), late = i < 0 ? 0 : 1 + i;
            if (i >= 0) { float g = smooth((t - 40 - late) / 13), on = 1 - smooth((t - 84) / 8); if (g > 0 && on > 0) { for (int k = 0; k <= 8; k++) { float f = k / 8f * g, w = sin(f * PI) * 0.5f * sin(f * 7 + i * 2); way(x * f + w * z / 6, mix(0.10f, y + 0.10f, f) + 0.06f * sin(f * 9), 0.95f + (z - 0.95f) * f - w * x / 6, 0.105f * on * (1 - 0.35f * k / 8)); } sap(m, on); } }
            climb(m, t, x, y, z, 52 + late, 88, i + 1, n > 2 ? 2 : 3); puffs(m, t - 55 - late, 16, 3, x, y + 0.5f, z, 1.6f, 1.2f, 0.48f, 0xD8F2DC5A, i);
        }
    }
    /** How far a thing at this distance has grown when the wave has passed it, with a small bounce. */
    private static float grown(float t, float wave, float r, float slow) { return t < 50 ? spring((wave - r) / slow * 1.35f) : spring(Math.max((wave - r) / slow * 1.35f, (t - 44) / 12)); }
    /** The garden folds itself: what stands far out comes in first. 1 = as it was, 0 = in the seed. */
    private static float fold(float t, float r) { return 1 - smooth((t - 88 - 0.45f * (9 - Math.min(9, r))) / 14); }
    /** One thing of the garden: it grows up from the ground and gets thicker, and at the end it slides into the seed. */
    private static void thing(MagicMesh m, float t, float wave, Props.Model d, float x, float z, float yaw, float size, float high, float slow, float sway) {
        float r = len(x, 0, z), up = clamp((t - 30 - r * 1.5f) / slow), k = fold(t, r); if (up <= 0 || k <= 0.01f) return;
        float g = spring(up); at(A, x * k, 0, 0.95f * (1 - k) + z * k, yaw + 2.2f * (1 - k), 0, 0.012f * sway * sin(t * 0.09f + x), size * mix(0.55f, 1, g) * k); hot = 0.5f * clamp((1 - k) * 1.6f); tone = PALE; if (d == OracleModels2.BLOOMTREE) { A[12] = size * mix(0.12f, 1, g) * k; put(m, d, A); } else put(m, d, A, -1, high * smooth(up * 1.15f) + 0.05f);
    }
    /** Small flat things that sail through the air: a petal, a red maple leaf, a green leaf; an oak leaf is the model. */
    private static final int PETAL = 0, MAPLE = 4, GREENLEAF = 8, OAK = -1;
    private static final float[] CUT = {0.58203f, 0.25391f, 0.66797f, 0.37109f, 0.67578f, 0.23828f, 0.80859f, 0.37109f, 0.91016f, 0.19141f, 0.98047f, 0.35547f};
    private static void flake(MagicMesh m, int kind, float x, float y, float z, float size, float turn, float on, int col) {
        if (on < 0.05f) return; if (kind == OAK) { put(m, OracleModels.OAKLEAF, at(C, x, y, z, turn * 0.7f, 0.9f * sin(turn), 0.8f * cos(turn * 1.3f), size * on * 2.1f)); return; } turn(turn * 0.7f, 0.9f * sin(turn), 0.8f * cos(turn * 1.3f)); float s = size * on, w = s * (kind == MAPLE ? 1 : kind == PETAL ? 0.8f : 0.5f);
        float v = kind == PETAL ? 0.22f * w : w;      // a petal is narrow where it grew
        m.node(x - R[0] * v - R[6] * s, y - R[1] * v - R[7] * s, z - R[2] * v - R[8] * s, CUT[kind], CUT[kind + 3], col); m.node(x + R[0] * v - R[6] * s, y + R[1] * v - R[7] * s, z + R[2] * v - R[8] * s, CUT[kind + 2], CUT[kind + 3], col);
        m.node(x - R[0] * w + R[6] * s, y - R[1] * w + R[7] * s, z - R[2] * w + R[8] * s, CUT[kind], CUT[kind + 1], col); m.node(x + R[0] * w + R[6] * s, y + R[1] * w + R[7] * s, z + R[2] * w + R[8] * s, CUT[kind + 2], CUT[kind + 1], col); m.net(KIT, false, 2);
    }
    /** A burst of them: thrown out and up, then they sail down turning. */
    private static void flurry(MagicMesh m, int kind, float s, float life, int n, float x, float y, float z, float wide, float high, float size, int col, int salt) {
        if (s <= 0 || s >= life) return; float u = s / life, out = ease(u * 1.3f);
        for (int i = 0; i < n; i++) { float a = i * 2.39996f + salt, r = wide * out * (0.5f + 0.6f * rnd(i, salt + 41)), h = high * (0.45f + 0.75f * rnd(i, salt + 42)), Y = y + h * (ease(u * 2.2f) - 1.05f * u * u) - y * u * u; flake(m, kind, x + sin(a + u) * r, Math.max(0.06f, Y), z + cos(a + u) * r, size * (0.7f + 0.6f * rnd(i, salt + 43)), s * 0.35f + i * 1.7f, clamp(u * 10) * clamp((1 - u) * 5), col); }
    }
    /** Thick golden-green sap climbs up somebody from the feet to the crown, three threads that lean and meet, with a drop at each head; warm light behind them. */
    private static void climb(MagicMesh m, float t, float x, float y, float z, float from, float until, int salt, int threads) {
        float lit = span(t, from + 2, from + 8, until - 6, until + 4); if (t < from || t > until + 4) return;
        m.halo(x, y + 1.1f, z, 0.6f, 2.3f, alpha(GOLD, 0.60f * lit)); pool(m, false, x, y + 0.01f, z, 1.3f, alpha(0xFFE6E04A, 0.55f * lit));
        for (int i = 0; i < threads; i++) {
            float head = smooth((t - from - i * 1.3f) / 15), foot = smooth((t - until + 14 - i) / 15), on = clamp((head - foot) * 9); if (on <= 0) continue; float a0 = i * TAU / threads + salt * 0.8f + 0.4f, X = 0, Y = 0, Z = 0;
            for (int k = 0; k <= 4; k++) { float f = mix(foot, head, k / 4f), a = a0 + 0.55f * sin(f * 3.2f + i) , r = 0.62f - 0.10f * f + 0.10f * sin(f * 8 + t * 0.14f + i * 2) - 0.34f * smooth((f - 0.75f) * 4); X = x + cos(a) * r; Y = y + 0.06f + 2.25f * f; Z = z + sin(a) * r; way(X, Y, Z, (0.035f + 0.062f * smooth(k / 4f)) * on); }
            sap(m, 1); if (i == 0) drop(m, X, Y + 0.06f, Z, 0.17f * on, 0, 1, 0);
        }
    }

    /** Soft puffs of pollen that burst out of a place, slow down and hang: {@code s} = ticks since the burst. */
    private static void puffs(MagicMesh m, float s, float life, int n, float x, float y, float z, float wide, float high, float size, int argb, int salt) {
        if (s <= 0 || s >= life) return; float u = s / life, out = ease(u * 1.5f);
        for (int i = 0; i < n; i++) { float a = i * TAU / n + salt * 1.3f, r = wide * out * (0.75f + 0.4f * rnd(i, salt + 3)), h = high * out * (0.2f + rnd(i, salt + 5)); brush(m, PUFF, false, x + sin(a) * r, y + h, z + cos(a) * r, size * (0.5f + 0.8f * out) * (0.8f + 0.4f * rnd(i, salt)), a + u, alpha(argb, clamp(u * 9) * (1 - u * u))); }
    }


    // ------------------------------------------------------------------ Something Hungry Grows Here
    /** How far the jaws stand open (radians each), how large they are, how high the hinge hangs. */
    private static final float[] JAW = {0, 0.05f, 17, 0.05f, 28, 0.86f, 37, 0.78f, 41.6f, 1.04f, 44, -0.03f, 46, 0.09f, 48.5f, 0, 51, 0.16f, 54, 0, 57, 0.15f, 60, 0, 65, 0, 68, 0.95f, 71, 0.80f, 76, 0.03f, 84, 0.03f}, JAW_BIG = {0, 0.02f, 7, 0.10f, 20, 0.62f, 28, 1.12f, 41, 1.18f, 44, 1.10f, 47, 1.24f, 51, 1.14f, 54, 1.24f, 57, 1.15f, 60, 1.23f, 66, 1.18f, 70, 0.95f, 76, 0.55f, 83, 0.02f},
            JAW_HIGH = {0, 0.1f, 8, 0.4f, 18, 2.3f, 28, 0.55f, 41, 0.50f, 44, 0.45f, 49, 1.15f, 54, 0.85f, 58, 1.2f, 64, 1.0f, 69, 0.7f, 77, 1.3f, 84, 0.1f};
    /** A sweet smell and a red shine under the leaves; a flytrap as large as a house unfolds on a thick bent stalk; vines draw everybody in; it waits one breath and claps shut; it chews, thinks, opens, spits them out and is a bud again. */
    private static void hungry(MagicMesh m, float t) {
        if (t <= 0 || t >= 84) return;
        final float Z = 8; m.hold(Z);
        float lure = span(t, 2, 10, 38, 44), leaves = spring((t - 4) / 12) * (1 - smooth((t - 74) / 9)), open = key(t, JAW), big = key(t, JAW_BIG), high = key(t, JAW_HIGH), shake = t > 30 && t < 42 ? 0.018f * sin(t * 2.3f) * clamp((t - 30) / 6) : 0;
        float yaw = 0.42f + 0.06f * sin(t * 0.11f), think = 0.16f * span(t, 58, 61, 64, 66), chew = t > 45 && t < 64 ? 0.05f * sin((t - 45) * 1.05f) : 0;
        pool(m, false, 0, 0, Z, 6.4f, alpha(0xFF20301A, 0.72f * leaves)); if (lure > 0) { pool(m, false, 0, 0.02f, Z, 3.6f, alpha(0xFFD02A4A, 0.75f * lure)); m.halo(0, 0.9f, Z, 1.5f, 3.4f, alpha(0xFFFF4A60, 0.60f * lure)); }
        for (int i = 0, n = m.some(9, 4); i < n; i++) { float f = frac(t * 0.028f + i * 0.381f), a = i * 2.4f + f * 1.4f, r = 1.2f + 3.4f * f; brush(m, PUFF, false, sin(a) * r, 0.5f + 1.3f * f, Z + cos(a) * r, 0.45f + 0.5f * f, a, alpha(i % 3 == 0 ? 0xFFFFD25A : 0xFFFF8FA8, 0.75f * lure * sin(f * PI))); }
        // the leaves on the ground
        for (int i = 0; i < 7; i++) { float a = i * TAU / 7 + 0.2f, late = clamp(leaves * 1.3f - 0.05f * i); if (late <= 0.02f) continue; at(A, sin(a) * 0.7f, 0.02f, Z + cos(a) * 0.7f, a, 0.10f + 0.65f * (1 - late) + 0.04f * sin(t * 0.12f + i), 0, late * (1.15f + 0.25f * (i % 2))); hot = 0.7f * smooth((t - 76) / 8); tone = 0xFF9A8A30; put(m, OracleModels2.TRAPLEAF, A); }
        // the bent stalk: out of the ground beside it, over in a bow, into the end of the hinge
        float cy = cos(yaw), sy = sin(yaw), end = 3.3f * big, tip = high + 0.15f, X = cy * end, W = Z - sy * end, g = smooth(t / 14) * (1 - smooth((t - 78) / 6)), bow = (2.2f + 0.4f * sin(t * 0.13f)) * g;
        if (g > 0.03f) { for (int k = 0; k <= 9; k++) { float f = k / 9f, u = 1 - f; way(X + cy * 1.9f * u * g + cy * 1.6f * sin(f * PI) * g, u * u * -0.3f + tip * f * f + bow * 1.5f * f * u * 2, W - sy * 1.9f * u * g - sy * 1.6f * sin(f * PI) * g, (0.62f - 0.18f * f) * g); } bend(m, OracleModels.STALK, 4 * 0.80f, 1, 0, 0, 0.6f); }
        // vines: they run out flat over the ground, take hold and draw in
        float out = smooth((t - 17) / 9), in = smooth((t - 27) / 14), there = out * (1 - smooth((t - 44) / 4));
        if (there > 0.02f) for (int i = 0; i < 6; i++) {
            float a = i * TAU / 6 + 0.5f, r = mix(mix(1.0f, 7.0f, out), 2.0f, in) * (1 + 0.05f * sin(t * 1.3f + i)), curl = 0.9f * smooth((t - 22) / 5); for (int k = 0; k <= 11; k++) { float f = k / 11f, w = 0.55f * sin(f * 6 - t * 0.35f + i * 2) * f * (1 - f) * 2.2f, hook = clamp((f - 0.72f) / 0.28f), q = curl * hook * 4.4f; way(sin(a) * r * f + cos(a) * (w + 0.55f * hook * sin(q)), 0.18f + 0.35f * sin(f * PI) + 1.15f * hook * hook * curl + 0.12f * sin(t + i) * hook, Z + cos(a) * r * f - sin(a) * (w + 0.55f * hook * sin(q)), 0.26f * (1 - 0.45f * f) * clamp(there * 2)); }
            warmB = 0.45f; tone = 0xFFE05A6A; bend(m, OracleModels.STALK, 4, 0, 1, 0, 0);
        }
        // the two jaws, their honey, a shine on the wet inside
        for (int s = 0; s < 2; s++) {
            at(A, 0, high, Z, yaw + s * PI + chew * (s == 0 ? 1 : -1), open + shake + (s == 0 ? think : -think), chew, big); put(m, OracleModels2.LOBE, A);
            if (open > 0.4f && t < 43) for (int i = 0; i < 5; i++) { float x = (i - 2) * 1.15f, y = 2.0f + 1.0f * rnd(i, s + 2), hang = 0.5f + 0.5f * frac(t * 0.04f + rnd(i, s)); float px = spot(A, 0, x, y, -0.55f), py = spot(A, 1, x, y, -0.55f), pz = spot(A, 2, x, y, -0.55f); drop(m, px, py, pz, 0.24f * big + 0.10f * hang, A[6] * 0.4f, 1, A[8] * 0.4f); if (i % 2 == 0) brush(m, GLINT, false, px, py + 0.2f, pz, 0.40f * span(frac(t * 0.05f + i * 0.3f), 0, 0.1f, 0.2f, 0.4f), 0, PALE); }
        }
        // shut: sap and dust fly; later it spits
        splash(m, t - 43.6f, 13, 0, 1.6f, Z, 5.2f, 5.0f, 0.42f); puffs(m, t - 43.6f, 15, 9, 0, 0.3f, Z, 5.4f, 1.6f, 1.25f, 0xFFA8C83C, 2); if (t > 43.6f && t < 52) { float f = (t - 43.6f) / 8.4f; m.wave(0, 0.25f, Z, 0, 1, 0, 7.5f, f, 0xFFFF9AA8); }
        splash(m, t - 66.5f, 12, 0, 1.8f, Z, 3.6f, 6.2f, 0.36f); puffs(m, t - 66.5f, 14, 6, 0, 1.2f, Z, 2.8f, 3.0f, 0.95f, 0xFFD6E04A, 4);
        m.hold(-1);
    }
    /** Thick drops of sap thrown up and out, and they fall again: {@code s} = ticks since then, {@code n} of them. */
    private static void splash(MagicMesh m, float s, int n, float x, float y, float z, float wide, float high, float size) {
        if (s <= 0 || s >= 16) return; float u = s / 16;
        for (int i = 0; i < n; i++) { float a = i * 2.39996f, r = wide * (0.55f + 0.6f * rnd(i, 14)), h = high * (0.6f + 0.6f * rnd(i, 15)), Y = y + 4 * h * u * (1 - u) - y * u * u, vy = 4 * h * (1 - 2 * u) - 2 * y * u; drop(m, x + sin(a) * r * u, Y, z + cos(a) * r * u, size * (0.6f + 0.6f * rnd(i, 16)) * clamp(u * 12) * clamp((1 - u) * 5), -sin(a) * r, -vy, -cos(a) * r); }
    }


    // ------------------------------------------------------------------ The Owl Already Knows
    private static final float[] WATCHED = {5.2f, 0, 5.0f, -4.6f, 0, 6.4f, 0.8f, 0, 9.4f}, LOOK = {0, 0, 17, 0, 22, 1.05f, 25, 1.05f, 32.5f, -3.5f, 36, 0.42f, 45, 0.70f, 57, -0.48f, 64, 0, 86, 0}, LID_L = {0, 0, 34.8f, 0, 36.2f, 1, 64, 1, 67, 0}, LID_R = {0, 0, 35.2f, 0, 36.6f, 1, 70, 1, 73, 0};
    /** A mossy stump grows behind them; the leaves on it are an owl eight blocks high. It turns its head left, then much too far right, and opens two eyes like lamps: whoever stands in their light stays where they are. It spreads the wings once without a sound, shuts one eye, then the other, and is a stump with leaves. */
    private static void owl(MagicMesh m, float t) {
        if (t <= 0 || t >= 86) return;
        final float Z = -4.4f, S = 1.02f; float stump = spring((t - 1) / 9) * (1 - smooth((t - 79) / 6)), grow = smooth((t - 7) / 11), fall = smooth((t - 72) / 9), breath = 1 + 0.012f * sin(t * 0.20f), left = key(t, LID_L), right = key(t, LID_R), look = key(t, LOOK), wings = spring((t - 41) / 8) * (1 - smooth((t - 57) / 8));
        pool(m, false, 0, 0, Z, 4.6f, alpha(0xFF14281A, 0.75f * clamp(stump)));
        at(A, 0, -1.9f * (1 - stump), Z, 0, 0, 0, S); put(m, OracleModels2.STUMP, A);
        // leaves come flying and are the owl; at the end they fall off again
        for (int i = 0, n = m.some(26, 10); i < n; i++) {
            float a = i * 2.39996f, h = 1.8f + 5.6f * rnd(i, 21), r = 1.7f; at(B, 0, 0, 0, 0, 0, 0, 1);
            if (t < 22) { float f = clamp((t - 3 - 9 * rnd(i, 22)) / 9); if (f <= 0 || f >= 1) continue; float R1 = mix(6.5f, r, ease(f)), b = a + 2.2f * (1 - f); put(m, OracleModels.LEAF, at(B, sin(b) * R1, mix(0.3f, h, smooth(f)), Z + cos(b) * R1, b + t * 0.4f, sin(t * 0.5f + i), 0.5f, 0.85f * clamp(f * 5))); }
            else { float f = clamp((t - 70 - 5 * rnd(i, 22)) / 11); if (f <= 0 || f >= 1) continue; float R1 = r + 2.6f * f; put(m, OracleModels.LEAF, at(B, sin(a + f) * R1, h * (1 - f * f) + 0.05f, Z + cos(a + f) * R1, a + t * 0.2f, sin(t * 0.4f + i) * (1 - f), 0.5f * cos(t * 0.35f + i) * (1 - f), 0.85f * clamp((1 - f) * 4))); }
        }
        if (grow <= 0.02f || fall >= 0.99f) return;
        float foot = 1.68f * S * stump, size = S * breath * mix(0.75f, 1, spring((t - 7) / 13)) * (1 - 0.30f * fall); at(A, 0, foot - 0.5f * fall, Z, 0, -0.03f * wings, 0, size); gone = clamp(fall * 1.15f); put(m, OracleModels2.OWLBODY, A, -2, 5.4f * smooth((t - 7) / 9));
        if (t > 12 && fall < 0.5f) put(m, OracleModels2.OWLFEET, on(B, A, 0, 0.02f, 0.55f, 0, 0, 0, 1 - fall * 1.6f));
        // the wings: folded they are gone into the body; they open wide, a little forward, and beat once
        if (wings > 0.03f) { float beat = 0.30f * sin((t - 41) * 0.42f); for (int s = 0; s < 2; s++) { float k = s == 0 ? 1 : -1; on(B, A, k * 1.25f, 4.15f, -0.15f, s == 0 ? -0.32f : PI + 0.32f, 0, mix(-1.35f, 0.30f, wings) + beat * wings, 1.30f * mix(0.45f, 1, wings)); put(m, OracleModels2.OWLWING, B); } }
        // the head turns for itself
        float up = spring((t - 13) / 8), tilt = 0.20f * span(t, 21, 24, 26, 29) - 0.16f * span(t, 46, 52, 56, 62); if (up <= 0.02f) return;
        on(B, A, 0, 4.95f - 3.2f * fall, 0.05f, look, -0.10f * span(t, 34, 38, 58, 66) - 0.10f * fall, tilt, 1.12f * up * (1 - 0.95f * smooth(fall * 1.7f))); float[] head = B; put(m, OracleModels2.OWLHEAD, head);
        for (int s = 0; s < 2; s++) {
            float k = s == 0 ? 1 : -1, open = s == 0 ? left : right, ex = spot(head, 0, k * 0.70f, 0.72f, 1.46f), ey = spot(head, 1, k * 0.70f, 0.72f, 1.46f), ez = spot(head, 2, k * 0.70f, 0.72f, 1.46f);
            if (open > 0.02f) { on(C, head, k * 0.70f, 0.72f, 1.34f, k * 0.24f, 0, 0, 1.30f); hot = 0.12f * open; tone = GOLD; put(m, OracleModels2.OWLEYE, C); }
            if (fall < 0.6f) { on(C, head, k * 0.70f, 0.74f + 0.26f * open, 1.36f, k * 0.24f, 1.25f * open, 0, 1.34f * (1 - 0.25f * open)); put(m, OracleModels2.OWLLID, C); }
            if (open < 0.03f) continue;
            // a lamp and its beam: a body of gold light, so that it stands against the sky too, and a clear core
            float w = look + k * 0.17f, reach = 14.5f, gx = sin(w) * reach, gz = Z + cos(w) * reach, on = open * (0.94f + 0.06f * sin(t * 0.7f + s));
            for (int i = 0; i <= 6; i++) { float f = i / 6f; m.point(mix(ex, gx, f), mix(ey, 0.25f, f), mix(ez, gz, f), 0.42f + 1.75f * f * open, alpha(blend(0xFFFFE070, 0xFFFFBE28, f), on * (i == 6 ? 0 : i == 0 ? 0.25f : 0.90f - 0.40f * f))); } m.ribbon(SOFT, false, 0, 0.5f);
            for (int i = 0; i <= 4; i++) { float f = i / 4f; m.point(mix(ex, gx, f), mix(ey, 0.25f, f), mix(ez, gz, f), 0.22f + 0.8f * f * open, alpha(PALE, on * (i == 4 || i == 0 ? 0 : 0.65f - 0.35f * f))); } m.ribbon(SOFT, true, 0, 0.5f);
            pool(m, false, gx, 0, gz, 3.3f * open, alpha(0xFFFFD24A, 0.72f * on)); pool(m, false, gx, 0.02f, gz, 1.8f * open, alpha(0xFFFFF4B8, 0.75f * on));
            brush(m, GLINT, false, ex, ey, ez, 0.42f * open, 0.2f * sin(t * 0.2f), alpha(0xFFFFF0A0, 0.8f)); m.halo(ex, ey, ez, 0.5f, (1.25f + 0.9f * span(t, 35.5f, 37, 38, 43)) * open, alpha(0xFFFFC02A, 0.8f * on));
            puffs(m, t - 36 - s, 14, 5, gx, 0.2f, gz, 2.9f, 2.0f, 1.0f, 0xFFFFDC6A, s + 6);
        }
        // whoever is seen: stands in light with a long shadow behind, and cannot move
        int n = count(m, WATCHED, 5); float held = span(t, 36, 38, 66, 74);
        if (held > 0.02f) for (int i = 0; i < n; i++) {
            float x = place(m, WATCHED, i, 0), y = place(m, WATCHED, i, 1), z = place(m, WATCHED, i, 2), dx = x, dz = z - Z, l = Math.max(0.5f, len(dx, 0, dz)); dx /= l; dz /= l;
            m.halo(x, y + 1.0f, z, 0.6f, 2.2f * held, alpha(0xFFFFD23A, 0.85f * held)); pool(m, false, x, y + 0.02f, z, 1.7f, alpha(0xFFFFE070, 0.8f * held));
            for (int k = 0; k <= 3; k++) m.point(x + dx * (0.3f + 1.6f * k), y + 0.09f, z + dz * (0.3f + 1.6f * k), 0.34f + 0.16f * k, alpha(0xFF101810, held * (0.75f - 0.22f * k))); m.blade(SOFT, false, 0, 0.5f, 0, 1, 0);
            for (int k = 0; k < 3; k++) { float a = k * TAU / 3 + t * 0.05f + i, u = frac(t * 0.03f + k * 0.33f); brush(m, GLINT, false, x + sin(a) * 0.75f, y + 0.3f + 1.9f * u, z + cos(a) * 0.75f, 0.42f * held * sin(u * PI), 0, 0xFFFFF3B0); }
        }
    }


    // ------------------------------------------------------------------ Two Leaves Open
    private static final float[] BREATHE = {0, 32, 5, 54, 8, 54, 13, 39, 20, 45, 24, 42, 42, 43, 51, 30, 58, 32}, STEM_UP = {0, 0, 9, 0, 12, 0.30f, 14.5f, 0.55f, 19, 1.06f, 23, 1, 43, 1, 53, 0}, OPEN = {0, 0, 14.5f, 0, 20, 1.14f, 23.5f, 0.94f, 27, 1, 42, 1, 48, 0};
    /** They breathe on the seed, it cracks; a seedling as thick as an arm climbs out of the hands, nods, straightens and unfolds two huge round leaves over everybody; sap falls from the tips, one heavy drop on each friend; the leaves fold like hands and sink back into the seed. */
    private static void twoLeaves(MagicMesh m, float t) {
        if (t <= 0 || t >= 58) return;
        seedAt(key(t, BREATHE)); float sy0 = seedY + 0.12f, sz0 = seedZ, up = key(t, STEM_UP), open = key(t, OPEN), sway = sin(t * 0.13f), nod = span(t, 9, 13, 14, 19), lit = span(t, 18, 24, 40, 50);
        // the breath: two soft wisps of warm air that end on the seed, and the seed answers
        for (int i = 0; i < 4; i++) { float f = clamp((t - 2.5f - i * 1.3f) / 5); if (f > 0 && f < 1) brush(m, PUFF, false, 0.16f * sin(i * 2.1f) * f, mix(1.62f, sy0 + 0.05f, f), mix(0.42f, sz0 + 0.18f, f), 0.10f + 0.20f * f, i + t * 0.1f, alpha(0xFFFFF8D8, 0.7f * sin(f * PI))); }
        float crack = span(t, 7, 10, 16, 24); if (crack > 0) { brush(m, GLINT, false, 0, sy0 + 0.06f, sz0, 0.75f * crack, t * 0.05f, 0xFFFFF6C0); m.halo(0, sy0, sz0, 0.1f, 0.9f * crack, alpha(GOLD, 0.7f * crack)); }
        if (up <= 0.01f) return;
        // the stem: it comes out bent like a hook, and straightens
        float high = 4.75f * up, topX = 0.35f * sway * up, topY = sy0 + high, topZ = sz0 + 0.45f * up + 1.0f * nod * up;
        for (int k = 0; k <= 10; k++) { float f = k / 10f, hook = clamp((f - 0.55f) / 0.45f); way(topX * f * f, sy0 + high * f - 0.95f * nod * hook * hook * up, sz0 + (topZ - sz0) * f * f + 0.35f * nod * sin(hook * PI) + 0.10f * sin(f * 5 + t * 0.1f) * f, mix(0.13f, 0.27f, smooth(f * 1.6f)) * (0.45f + 0.55f * up) * (1 - 0.30f * f)); }
        warmA = 0.55f * (1 - lit * 0.4f); tone = 0xFFF2F6D0; topY -= 0.95f * nod * up; bend(m, OracleModels.STALK, 4, 1, 0, 0, 0.8f);
        // the two leaves: closed like hands over the tip, then wide open, a green roof, a little askew so that every side sees both
        float axis = 0.72f, big = 2.35f * mix(0.30f, 1, smooth((up - 0.3f) / 0.7f)) * (0.35f + 0.65f * smooth(open * 1.5f));
        for (int s = 0; s < 2; s++) {
            float k = s == 0 ? 1 : -1, pitch = mix(1.50f, 0.36f + 0.05f * sin(t * 0.17f + s * 2), open) - 0.35f * nod; at(A, topX, topY - 0.05f, topZ, axis + s * PI, pitch, 0.06f * k * sway, big); hot = 0.20f + 0.16f * lit; tone = 0xFFB4E24A; put(m, OracleModels.SEEDLEAF, A);
            // the veins fill with sap: one along the middle, two to the sides
            if (lit > 0.02f) for (int v = 0; v < 3; v++) { float run = smooth((t - 18 - v) / 7), a = v == 0 ? 0 : v == 1 ? 0.62f : -0.62f, from = v == 0 ? 0.05f : 0.55f; for (int j = 0; j <= 4; j++) { float f = j / 4f * run, l = v == 0 ? 0.05f + 1.90f * f : 0.85f * f, x = sin(a) * l, z = v == 0 ? l : from + cos(a) * l; way(spot(A, 0, x, 0.06f, z), spot(A, 1, x, 0.06f, z) - 0.02f, spot(A, 2, x, 0.06f, z), (v == 0 ? 0.13f : 0.085f) * lit * (1 - 0.55f * f)); } sap(m, 1); }
            // slow heavy drops from the tip
            for (int d = 0; d < 3; d++) { float f = (t - 21 - d * 6 - s * 3) / 11, w = (d - 1) * 0.55f; if (f <= 0 || f >= 1) continue; float hang = clamp(f / 0.45f), go = clamp((f - 0.45f) / 0.55f), x = spot(A, 0, w, -0.05f, 1.95f - 0.35f * Math.abs(w)), y = spot(A, 1, w, -0.05f, 1.95f - 0.35f * Math.abs(w)), z = spot(A, 2, w, -0.05f, 1.95f - 0.35f * Math.abs(w)); drop(m, x, mix(y, 0.1f, go * go), z, 0.30f * hang * clamp((1 - go) * 8), 0, 1, 0); if (go > 0.9f) puffs(m, (go - 0.9f) * 60, 9, 3, x, 0.1f, z, 0.8f, 0.5f, 0.3f, 0xFFF2DC5A, d); }
        }
        // green shade and warm light under the roof
        float roof = lit * clamp(open); pool(m, false, topX, 0, topZ, 5.2f, alpha(0xFF1E4A22, 0.42f * roof)); for (int i = 0; i < 4; i++) { float a = axis + i * PI / 2; print(m, SHADE, topX + 2.3f * sin(a), 0.05f, topZ + 2.3f * cos(a), 2.4f, i * 1.3f, alpha(0xFFC6DC62, 0.60f * roof)); }
        puffs(m, t - 19.5f, 15, 7, topX, topY + 0.2f, topZ, 4.4f, 1.5f, 0.55f, 0xD0E4E85A, 3);
        for (int i = 0, n = m.some(12, 5); i < n; i++) { float f = frac(t * 0.02f + rnd(i, 31)), a = i * 2.4f, r = 0.8f + 3.0f * rnd(i, 32); brush(m, GLINT, false, topX + sin(a + t * 0.02f) * r, 0.4f + (topY - 0.6f) * f, topZ + cos(a + t * 0.02f) * r, 0.26f * sin(f * PI) * roof, 0, 0xFFFFF2B0); }
        // one drop for everybody: it runs off the leaf, falls slowly, bursts over them and climbs down as light
        int n = count(m, FRIENDS, 5);
        for (int i = 0; i < n; i++) {
            float x = place(m, FRIENDS, i, 0), y = place(m, FRIENDS, i, 1), z = place(m, FRIENDS, i, 2), s = t - 20 - 2.2f * i, dx = x - topX, dz = z - topZ, l = Math.max(0.3f, len(dx, 0, dz)), r = Math.min(l, 4.4f), ex = topX + dx / l * r, ez = topZ + dz / l * r, ey = topY + 0.45f; if (s <= 0) continue;
            float swell = clamp(s / 5), go = clamp((s - 5) / 7);
            if (go < 1) { drop(m, mix(ex, x, go), mix(ey, y + 2.1f, go * go), mix(ez, z, go), 0.62f * swell * (1 + 0.10f * sin(t)), 0, 1, 0); m.halo(mix(ex, x, go), mix(ey, y + 2.1f, go * go) + 0.1f, mix(ez, z, go), 0.2f, 0.8f * swell, alpha(GOLD, 0.7f)); }
            else { splash(m, (s - 12) * 1.5f, 6, x, y + 1.9f, z, 1.6f, 0.9f, 0.20f); puffs(m, s - 12, 14, 4, x, y + 1.2f, z, 1.4f, 1.2f, 0.40f, 0xD0F2DC5A, i); climb(m, t, x, y, z, 31 + 2.2f * i, 48, i + 3, 2); }
        }
        // the end: a last green light runs into the seed
        float in = span(t, 47, 52, 53, 57); if (in > 0) { m.halo(0, sy0, sz0, 0.1f, 1.0f * in, alpha(LEAFY, 0.8f * in)); brush(m, GLINT, false, 0, sy0, sz0, 0.6f * in, t * 0.1f, 0xFFFFF6C0); }
    }


    // ------------------------------------------------------------------ An Apple Each
    private static final float[] BRANCH = {0, 1.15f, 3, 1.15f, 11, -0.10f, 14, 0.03f, 20, 0, 22, 0.05f, 25, 0.16f, 28, 0.05f, 33, 0.08f, 36, -0.02f, 43, 1.25f, 52, 1.3f}, RIPE = {0, 0, 14, 0, 19.5f, 1, 52, 1};
    /** The shadow of leaves falls where no tree stands; a long old apple branch full of blossom bends down out of nowhere; over every friend one blossom drops its white, swells and is a golden apple with a red cheek; it falls into their hands and bursts into warm light; the branch springs up again and one leaf sails after it. */
    private static void apples(MagicMesh m, float t) {
        if (t <= 0 || t >= 52) return;
        float shade = span(t, 1, 8, 34, 44), bend = key(t, BRANCH), there = smooth((t - 2) / 5) * (1 - smooth((t - 39) / 6)), S = 1.42f, warm = span(t, 22, 25, 34, 42);
        for (int i = 0; i < 7; i++) { float a = i * 1.05f, r = i == 6 ? 0 : 3.5f; print(m, SHADE, 0.6f + sin(a) * r, 0.05f, 0.4f + cos(a) * r, 2.5f, i * 1.3f + 0.05f * sin(t * 0.15f + i), alpha(0xFF0C2A14, 0.30f * shade)); } pool(m, false, 0.6f, 0, 0.8f, 6.0f, alpha(0xFF1E4A22, 0.42f * shade));
        final float X = 1.2f, Y = 8.0f, Z = -7.0f, YAW = -0.16f;
        if (there > 0.02f) {
            at(B, X, Y + 1.2f * (1 - there), Z, YAW, bend, 0.06f * sin(t * 0.12f), 1); on(A, B, 0, -1.9f * S, 5.4f * S, 0, 0, 0, S * mix(0.6f, 1, there)); put(m, OracleModels.BOUGH, A);
            for (int i = 0; i < 6; i++) { float a = i * 1.05f; brush(m, PUFF, false, X + 0.9f * cos(a) * there, Y + 0.3f + 0.8f * sin(a) * there, Z - 0.5f + 0.5f * sin(a * 2), 1.15f * there, a + t * 0.03f, alpha(i % 2 == 0 ? 0xFFE8F6D0 : 0xFF9CCB6A, 0.85f * there)); }        // where it reaches through from its own garden
            for (int i = 0; i < 4; i++) { float lz = -3.4f + 1.5f * i, lx = (i % 2 == 0 ? 0.55f : -0.60f), grow = spring((t - 9 - i) / 8); if (grow <= 0.02f) continue; float x = spot(A, 0, lx, 1.35f - 0.12f * i, lz), y = spot(A, 1, lx, 1.35f - 0.12f * i, lz), z = spot(A, 2, lx, 1.35f - 0.12f * i, lz); put(m, OracleModels.APPLE, at(C, x, y - 1.0f * grow, z, i * 1.9f, 0, 0.14f * sin(t * 0.22f + i), 0.80f * grow)); }
            for (int i = 0, n = m.some(12, 5); i < n; i++) { float f = frac((t - 8) * 0.03f + rnd(i, 51)); if (t < 9) break; float x = 3.6f * (rnd(i, 52) - 0.5f), z = -4 + 8 * rnd(i, 53); flake(m, PETAL, x + 0.7f * sin(t * 0.1f + i), 6.0f * (1 - f) + 0.1f, z + 0.8f * f, 0.17f, t * 0.16f + i * 2, clamp(f * 8) * clamp((1 - f) * 5) * there, 0xFFFFEAEE); }
        }
        int n = count(m, FRIENDS, 5);
        for (int i = -1; i < n; i++) {
            if (i < 0 && n > 3) continue;
            float x = i < 0 ? 0 : place(m, FRIENDS, i, 0), y = i < 0 ? 0 : place(m, FRIENDS, i, 1), z = i < 0 ? 0.75f : place(m, FRIENDS, i, 2), s = t - 1.0f * Math.max(0, i), land = 22; if (s < 5) continue;
            float reach = smooth((s - 6) / 7) * (1 - smooth((s - 30) / 8)), hang = y + 3.45f + 0.10f * sin(s * 0.25f), drop = clamp((s - 19.6f) / 2.4f), kick = 0.35f * span(s, 20, 21.5f, 22, 28);
            // a twig bends over to them out of the branch
            if (there > 0.05f && reach > 0.03f) {
                float lz = i < 0 ? -0.6f : clamp((z + 3.4f) / 8) * 2.6f - 2.4f, sx = spot(A, 0, 0, 1.55f, lz), sy = spot(A, 1, 0, 1.55f, lz), sz = spot(A, 2, 0, 1.55f, lz), ex = mix(sx, x, reach), ey = mix(sy, hang + 0.55f + kick, reach), ez = mix(sz, z, reach), top = Math.max(sy, ey) + 0.9f * reach;
                for (int k = 0; k <= 6; k++) { float f = k / 6f, u = 1 - f; way(u * u * sx + 2 * u * f * mix(sx, ex, 0.62f) + f * f * ex, u * u * sy + 2 * u * f * top + f * f * ey, u * u * sz + 2 * u * f * mix(sz, ez, 0.62f) + f * f * ez, 0.85f * (0.35f + 0.65f * reach)); } bend(m, OracleModels.TWIG, 4, 1, 0, 0, 0.5f);
                float open = spring((s - 9) / 4), ripe = key(s, RIPE);
                if (ripe < 0.35f) put(m, OracleModels.BLOSSOM, at(C, ex, ey - 0.02f, ez, i, PI, 0, 2.3f * open * (1 - ripe)));
                if (ripe > 0.02f && drop <= 0) { hot = 0.85f * (1 - smooth((ripe - 0.4f) / 0.6f)); tone = 0xFF9CD048; put(m, OracleModels.APPLE, at(C, ex, ey - 0.02f - 1.02f * mix(0.2f, 1.15f, ripe), ez, 0.8f + i, 0, 0.10f * sin(s * 0.3f), mix(0.2f, 1.15f, ripe))); m.halo(ex, ey - 0.55f, ez, 0.3f, 1.25f * ripe, alpha(GOLD, 0.65f * ripe)); }
            }
            flurry(m, PETAL, s - 14, 16, 5, x, hang + 0.3f, z, 0.9f, 0.4f, 0.20f, 0xFFFFF4F0, i + 2);
            if (s > 17.5f && s < 20.5f) brush(m, GLINT, false, x - 0.25f, hang - 0.05f, z + 0.1f, 0.45f * sin((s - 17.5f) / 3 * PI), 0.3f, 0xFFFFFFE8);
            float hands = i < 0 ? 1.35f : y + 1.15f;
            if (drop > 0 && drop < 1) { hot = 0.25f; put(m, OracleModels.APPLE, at(C, x, mix(hang - 0.65f, hands - 0.4f, drop * drop), z, 0.8f + i, 0, 0, 1.15f)); }
            if (s >= land) {
                float b = (s - land) / 5; if (b < 1) { m.halo(x, hands, z, 0.7f, (i < 0 ? 1.6f : 3.0f) * ease(b * 3), alpha(0xFFFFC22E, 1 - b * b)); hot = 0.15f + 0.6f * b; tone = 0xFFFFE27A; put(m, OracleModels.APPLE, at(C, x, hands - 0.4f - 0.2f * b, z, 0.8f + i + 0.5f * b, 0, 0, (i < 0 ? 0.9f : 1.15f + 0.65f * ease(b * 2)) * (1 - b * b * b))); }      // for a breath it swells and shines in their hands, then it is light
                puffs(m, s - land, 16, i < 0 ? 2 : 4, x, hands - 0.6f, z, 1.6f, 1.3f, i < 0 ? 0.34f : 0.50f, 0xC8FFD65A, i + 4); flurry(m, PETAL, s - land, 20, 6, x, hands, z, 1.7f, 1.6f, 0.17f, 0xFFFFE2E6, i + 9);
                float glow = span(s, land, land + 2, 38, 47); m.halo(x, y + 1.1f, z, i < 0 ? 1.6f : 0.6f, 2.1f, alpha(0xFFFFC83A, (i < 0 ? 0.45f : 0.75f) * glow)); pool(m, false, x, y + 0.01f, z, 1.5f, alpha(0xFFFFD85A, 0.6f * glow));
                for (int k = 0; k < 2; k++) { float f = frac((s - land) * 0.045f + k * 0.5f), a = k * PI + s * 0.09f; brush(m, GLINT, false, x + 0.6f * sin(a), y + 0.2f + 2.2f * f, z + 0.6f * cos(a), 0.34f * sin(f * PI) * glow, 0, 0xFFFFF6C8); }
            }
        }
        float f = clamp((t - 38) / 12.5f); if (f > 0 && f < 1) put(m, OracleModels.LEAF, at(C, 1.4f * sin(f * 9) * (1 - 0.4f * f), 5.4f * (1 - f) + 0.08f, 1.8f + 0.7f * f, 1.2f + f * 3, 1.3f + 0.6f * cos(f * 9), 0.8f * cos(f * 9), 1.1f * clamp(f * 8) * clamp((1 - f) * 7)));
    }


    // ------------------------------------------------------------------ Maple Keys
    private static final float[] TARGETS = {-1.6f, 0, 7.0f, 1.5f, 0, 8.2f, -2.6f, 0, 10.4f, 2.9f, 0, 11.2f};
    /** One small winged seed turns down past their face; then giant maple keys, each as long as an oar, hang over the foes, tilt, begin to spin, and come down one on each, nut first, and drill themselves in; a tiny maple comes up out of every hole, unfolds two red leaves and wilts. */
    private static void mapleKeys(MagicMesh m, float t) {
        if (t <= 0 || t >= 50) return;
        float s0 = t / 10.5f; if (s0 < 1) put(m, OracleModels.KEY, at(A, 0.42f + 0.10f * sin(t), mix(2.75f, 0.75f, s0), 0.75f, -t * 1.25f, 0, -1.05f, 0.20f * clamp(t * 0.7f) * clamp((1 - s0) * 6)));
        int real = count(m, TARGETS, 5), n = real <= 0 ? 0 : Math.max(3, real); if (real <= 0) n = 3;
        for (int i = 0; i < n; i++) {
            int j = real <= 0 ? 0 : i % real, same = i / Math.max(1, real); float x, y, z; if (real <= 0) { x = 0; y = 0; z = 7; same = i; } else { x = place(m, TARGETS, j, 0); y = place(m, TARGETS, j, 1); z = place(m, TARGETS, j, 2); for (int k = 0; k < j; k++) if (Math.abs(place(m, TARGETS, k, 0) - x) + Math.abs(place(m, TARGETS, k, 2) - z) < 0.5f) same++; }
            float dir = same * 2.2f + 0.6f, off = same > 0 ? 1.55f : 0.15f, land = 20 + 8f * i / Math.max(1, n - 1), s = t - land + 20; x += sin(dir) * off; z += cos(dir) * off * 0.8f; if (s <= 4) continue;
            float big = 1.42f * spring((s - 5) / 6), tilt = smooth((s - 9) / 6), fall = clamp((s - 14) / 6), in = clamp(s - 20), up = mix(7.6f + 0.5f * same + 0.12f * sin(t * 0.4f + i), 0.35f, fall * fall * (0.35f + 0.65f * fall)), stand = smooth((s - 23) / 5), leave = smooth((s - 31) / 6);
            float spin = s < 9 ? 0.10f * s : 0.9f + 0.075f * (s - 9) * (s - 9); if (s > 20) spin = 0.9f + 0.075f * 121 + 1.65f * 5 * ease((s - 20) / 7); spin += i * 1.7f; float sway = s < 14 ? 0.5f * sin(s * 0.55f + i) : 0;
            if (leave < 1) {
                float roll = -mix(0.25f, 1.18f, tilt) * (1 - 0.72f * stand) + 0.10f * sin(s * 2.2f) * in * (1 - stand), sink = 0.30f * in + 1.5f * leave; hot = 0.6f * leave; tone = 0xFF6A4A22; at(A, x + sway * (1 - fall), y + up - sink * 0.8f, z, spin, 0, roll, big * (1 - 0.4f * leave)); put(m, OracleModels.KEY, A);
                // the air it cuts: a wide soft band that follows the tip of the wing
                float whirl = clamp((s - 11) / 4) * (1 - clamp((s - 22) / 4)); if (whirl > 0.02f) for (int side = 0; side < 2; side++) { float rr = big * (side == 0 ? 2.55f : 1.55f), h = y + up - sink * 0.8f + big * (side == 0 ? 1.05f : 0.75f); for (int k = 0; k <= 8; k++) { float a = spin + PI / 2 - k * 0.27f, f = k / 8f; m.point(x + sin(a) * rr, h + 0.05f * k * (1 - fall), z + cos(a) * rr, (side == 0 ? 0.42f : 0.26f) * (1 - 0.7f * f), alpha(side == 0 ? 0xFFF2D070 : 0xFFFFF3C0, whirl * 0.70f * (1 - f))); } m.ribbon(SOFT, false, 0, 0.5f); }
            }
            float b = s - 20; if (b > 0) {
                if (b < 6) m.wave(x, y + 0.10f, z, 0, 1, 0, 3.0f, b / 6, 0xFFFFD070);
                puffs(m, b, 15, 5, x, y + 0.15f, z, 1.9f, 1.3f, 0.85f, 0xF08A6A3C, i); puffs(m, b, 10, 3, x, y + 0.5f, z, 1.2f, 1.6f, 0.62f, 0xE0F0C850, i + 5); flurry(m, MAPLE, b, 24, 7, x, y + 0.4f, z, 2.4f, 2.7f, 0.34f, WHITE, i);
                if (b < 14) pool(m, false, x, y, z, 1.5f, alpha(0xFF2A1C10, 0.85f * (1 - b / 14)));
                float sprout = spring((b - 7) / 6), wilt = smooth((t - 41) / 7); if (b > 7 && wilt < 1) { hot = 0.85f * wilt; tone = 0xFF5A3A20; put(m, OracleModels.MAPLET, at(A, x + 0.35f, y - 0.6f * wilt, z + 0.25f, i * 1.3f, 0.5f * wilt, 0.4f * wilt, 1.35f * sprout * (1 - 0.35f * wilt))); }
            }
        }
    }


    // ------------------------------------------------------------------ Fairy Ring After Rain
    /** Of the nine toadstools: how high, how wide the cap, how it leans, how much later it comes. Not in order round the circle, one is only a button. */
    private static final float[] SHROOM = {4.6f, 1.75f, 0.10f, 0, 2.5f, 1.15f, -0.12f, 2.0f, 3.6f, 1.45f, 0.14f, 1.0f, 1.15f, 0.62f, 0, 3.0f, 5.0f, 1.95f, -0.08f, 0.5f, 2.9f, 1.25f, 0.16f, 1.8f, 4.1f, 1.55f, -0.12f, 0.8f, 2.1f, 1.0f, 0.10f, 2.4f, 3.3f, 1.35f, -0.14f, 1.3f};
    /** One drop falls; in a wide ring the moss swells in small lumps, and nine giant toadstools stand up out of them, up to five blocks high; they sway together and all puff at once: thick golden and violet clouds fill the middle and small lights dance in them; then the caps droop, turn to ink and are gone. */
    private static void fairyRing(MagicMesh m, float t) {
        if (t <= 0 || t >= 64) return;
        if (t < 8) { float f = clamp((t - 3) / 5); drop(m, 0, mix(1.5f, 0.1f, f * f), 0.75f, 0.20f * clamp(t / 2.5f) * (1 - clamp((t - 7.4f) * 2)), 0, 1, 0); }
        final float Z = 8, RING = 4.7f; m.hold(Z);
        float wet = span(t, 4, 10, 54, 63), puff = span(t, 15.5f, 17.8f, 18.2f, 22), cloud = span(t, 18, 23, 42, 56), sway = 0.10f * sin((t - 18) * 0.225f) * span(t, 20, 26, 44, 52);
        pool(m, false, 0, 0, Z, 6.6f, alpha(0xFF16301C, 0.70f * wet)); pool(m, false, 0, 0.02f, Z, 3.6f, alpha(0xFF7A48B8, 0.55f * cloud));
        for (int i = 0; i < 9; i++) {
            int o = i * 4; float h = SHROOM[o], w = SHROOM[o + 1], lean = SHROOM[o + 2], late = SHROOM[o + 3], a = i * TAU / 9 + 0.35f + 0.16f * sin(i * 5f), r = RING + 0.55f * sin(i * 7.3f), x = sin(a) * r, z = Z + cos(a) * r;
            float lump = spring((t - 3 - late) / 5) * (1 - 0.35f * smooth((t - 10) / 6)) * (1 - smooth((t - 55) / 7)), up = spring((t - 7.5f - late) / 7), droop = smooth((t - 44 - late * 1.6f) / 9), gone_ = smooth((t - 52 - late) / 8);
            if (lump > 0.03f) { put(m, OracleModels.MOSSLUMP, at(A, x, 0, z, i, 0, 0, (0.45f + 0.50f * w) * lump)); }
            if (up <= 0.02f || gone_ >= 0.99f) continue;
            float squash = puff * 0.14f, high = h * up * (1 - squash) * (1 - 0.55f * gone_), bow = lean * h * 0.5f + sway * h, dx = cos(a) * bow + sin(a) * 0.9f * droop, dz = -sin(a) * bow + cos(a) * 0.9f * droop, thick = (0.55f + 0.20f * h) * mix(0.6f, 1, clamp(up)) * (1 - 0.5f * gone_), tx = x + dx, ty = high, tz = z + dz;
            for (int k = 0; k <= 5; k++) { float f = k / 5f; way(x + dx * f * f, high * f - 0.05f, z + dz * f * f, thick); } warmA = warmB = 0.85f * smooth((droop - 0.3f) * 1.4f); tone = 0xFF241A2C; bend(m, OracleModels.STEM, 1, 1, 0, 0, 0);
            float open = smooth((t - 12 - late * 0.7f) / 5), size = w * mix(0.55f, 1, clamp(up)) * mix(0.72f, 1.05f, open) * (1 + 0.10f * puff) * (1 - 0.75f * gone_); Props.Model cap = i == 3 ? OracleModels.BUTTON : open < 0.35f ? OracleModels.BUTTON : h > 3 && droop < 0.4f ? OracleModels.CAP_FLAT : OracleModels.CAP_HIGH;
            aim(A, tx, ty - (cap == OracleModels.CAP_FLAT ? 0.10f : 0.42f) * size, tz, dx * 0.35f + 0.8f * sin(a) * droop, 1, dz * 0.35f + 0.8f * cos(a) * droop, i * 1.4f, size); hot = 0.90f * smooth((droop - 0.25f) * 1.5f); tone = 0xFF1C1426; put(m, cap, A);
            // each cap breathes out: gold above, violet falling to the middle; and it drips ink at the end
            puffs(m, t - 16.6f - late * 0.4f, 17, 2, tx - sin(a) * 0.9f, ty - 0.1f, tz - cos(a) * 0.9f, 1.3f * w, 0.9f, 1.25f, i % 2 == 0 ? 0xFFFFC62E : 0xFFA763E0, i);
            if (i % 3 == 0 && droop > 0.45f && droop < 1) { float f = frac(t * 0.10f + i * 0.37f); hot = 1; { float ix = tx + sin(a) * size * 0.8f, iz = tz + cos(a) * size * 0.8f; hot = 1; tone = 0xFF1C1426; put(m, OracleModels.DROP, at(C, ix, (ty - 0.3f) * (1 - f * f), iz, 0, 0, 0, 0.24f * sin(f * PI))); } }
            pool(m, false, x + sin(a) * 0.5f, 0.02f, z + cos(a) * 0.5f, 1.5f * droop, alpha(0xFF1C1426, 0.85f * droop * (1 - smooth((t - 56) / 7))));
        }
        // the clouds low in the middle, turning slowly, thick; and the lights in them
        if (cloud > 0.02f) {
            for (int i = 0, n = m.some(15, 8); i < n; i++) { float a = i * 2.39996f + t * 0.030f * (i % 2 == 0 ? 1 : -1), r = 3.7f * (float) Math.sqrt((i + 0.5f) / n), in = mix(1.35f, 1, smooth((t - 18) / 10)); brush(m, PUFF, false, sin(a) * r * in, 0.75f + 0.75f * rnd(i, 61) + 0.18f * sin(t * 0.12f + i), Z + cos(a) * r * in, (1.10f + 0.55f * rnd(i, 62)) * (0.6f + 0.4f * cloud), a * 0.6f + i, alpha(i % 3 == 0 ? 0xFFC98CF2 : i % 3 == 1 ? 0xFFFFC93A : 0xFF9A55D8, 0.80f * cloud)); }
            for (int i = 0, n = m.some(10, 5); i < n; i++) { float a = i * 2.4f + t * 0.11f, r = 0.8f + 3.0f * rnd(i, 63), hop = Math.abs(sin(t * 0.16f + i * 1.3f)); brush(m, GLINT, false, sin(a) * r, 1.0f + 2.2f * hop * (0.5f + 0.5f * rnd(i, 64)), Z + cos(a) * r, (0.30f + 0.18f * rnd(i, 65)) * cloud, t * 0.1f + i, i % 2 == 0 ? 0xFFFFF7C0 : 0xFFF6DCFF); }
        }
        m.hold(-1);
    }


    // ------------------------------------------------------------------ Beanstalk in a Hurry
    /** Its leaps over the ground: from, to, how high, how far to the side. */
    private static final float[] LEAP = {2.4f, 8.6f, 4.1f, 0.9f, 8.3f, 14.4f, 4.7f, -0.9f, 14.1f, 20.2f, 4.0f, 0.7f};
    /** A speckled bean falls from the fingers, jumps twice, digs itself in; a beanstalk as thick as a barrel shoots away over the ground in high leaping bends, leaves as large as tables slap open left and right, pods pop; it stops as suddenly as it came, goes yellow from the far end back to the root and rustles down. */
    private static void beanstalk(MagicMesh m, float t) {
        if (t <= 0 || t >= 50) return;
        if (t < 8.5f) { float a = clamp(t / 3), b = clamp((t - 3) / 2.4f), d = clamp((t - 5.4f) / 1.8f), in = clamp((t - 7.2f) / 1.2f), z = 0.72f + 0.12f * a + 0.75f * b + 0.75f * d, y = t < 3 ? mix(1.25f, 0.18f, a * a) : t < 5.4f ? 0.18f + 3.6f * b * (1 - b) : 0.18f + 2.2f * d * (1 - d) - 0.6f * in; put(m, OracleModels.BEAN, at(A, 0.05f, y, z, 0.6f, -t * 0.9f, t * 0.4f, 1.15f)); }
        puffs(m, t - 7, 12, 5, 0, 0.05f, 2.5f, 1.3f, 1.3f, 0.6f, 0xF07A5A34, 1);
        if (t < 7) return;
        float dry = clamp((t - 28) / 12), down = t < 34 ? 0 : (t - 34) / 15;
        for (int i = 0; i < 3; i++) {
            int o = i * 4; float from = LEAP[o], to = LEAP[o + 1], high = LEAP[o + 2], side = LEAP[o + 3], start = 7.6f + 4.1f * i, g = clamp((t - start) / 4.6f), over = spring((t - start) / 7.5f); if (g <= 0) continue; g = 1 - (1 - g) * (1 - g);
            float late = (2 - i) * 0.16f, yellow = clamp(dry * 1.7f - late * 1.9f), fall = clamp(down * 1.5f - late), drop = fall * fall, here = 1 - smooth((fall - 0.70f) / 0.30f), shiver = 0.06f * sin(t * 1.9f + i) * span(t, 28, 32, 34, 40);
            // the leap itself: thick, with a tip that curls while it runs
            for (int k = 0; k <= 14; k++) { float f = k / 14f * g, y = arc(f) * high * (0.92f + 0.08f * over) * (1 - 0.94f * drop) - 0.55f * (1 - 4 * f * (1 - f)) * (1 - drop) - 0.1f, x = side * sin(f * PI * 2) + 0.14f * sin(f * 9 + t * 0.25f) + shiver; if (g < 1) { float c2 = clamp((k / 14f - 0.75f) / 0.25f); y += 0.9f * c2 * c2; } way(x, y, from + (to - from) * f, 0.60f * mix(0.55f, 1, clamp(g * 1.6f)) * (1 - 0.55f * smooth(g < 1 ? (k / 14f - 0.55f) / 0.45f : 0)) * (1 - 0.35f * drop)); }
            seen = here; tone = 0xFFD8A83A; warmA = warmB = 0.80f * yellow; bend(m, OracleModels.BEANSTALK, 10, 1, 0, 0, 1.5f);
            // leaves left and right, and pods
            for (int k = 0; k < 4; k++) {
                float f = 0.16f + 0.225f * k, s = t - start - 4.4f * f; if (s <= 0) continue; float slap = spring(s / 4.5f), y0 = arc(f) * high * (1 - 0.94f * drop) - 0.55f * (1 - 4 * f * (1 - f)) * (1 - drop) - 0.1f, x0 = side * sin(f * PI * 2) + 0.14f * sin(f * 9 + t * 0.25f) + shiver, z0 = from + (to - from) * f, k2 = k % 2 == 0 ? 1 : -1; if (f > g + 0.02f) continue;
                at(A, x0 + k2 * 0.45f, y0 + 0.35f, z0, k2 * (0.95f + 0.35f * (k - 1.5f)), mix(1.5f, 0.50f, slap) + 0.10f * sin(t * 0.3f + k + i) - 0.9f * drop, -0.55f * k2, 2.05f * clamp(slap + 0.15f) * here); hot = 0.80f * yellow; tone = 0xFFD8A83A; put(m, OracleModels.BEANLEAF, A);
                if (k == 1 || k == 2) { float pop = t - start - 11f - 2 * k; if (pop < 0) put(m, OracleModels.POD, at(B, x0 - k2 * 0.4f, y0 - 0.35f, z0, i + k, 0, 0.18f * sin(t * 0.5f + k), 1.35f * spring((s - 1.5f) / 5) * (1 + 0.12f * clamp(pop / 2 + 1)))); else { puffs(m, pop, 8, 2, x0 - k2 * 0.4f, y0 - 1.1f, z0, 1.0f, 0.4f, 0.36f, 0xD8D6E870, k); if (pop < 12) for (int b = 0; b < 1; b++) { float u = pop / 12, a = b * 2.4f + k * 2 + i; put(m, OracleModels.BEAN, at(B, x0 - k2 * 0.4f + sin(a) * 2.2f * u, Math.max(0.12f, y0 - 1.1f + 5 * u * (0.55f - u) * 2), z0 + cos(a) * 2.2f * u, a, t * 0.7f, 0, 0.95f * clamp((1 - u) * 5))); } } }
            }
            // it breaks out of the ground: earth and grass fly, everybody above goes up with it
            float b = t - start - 0.3f; puffs(m, b, 13, 4, 0, 0.1f, from + 0.4f, 1.9f, 1.8f, 0.95f, 0xF0745430, i); puffs(m, b - 2.2f, 12, 4, side * 0.5f, 1.4f, from + 3.0f, 1.9f, 2.6f, 0.80f, 0xD0C4E070, i + 4); flurry(m, GREENLEAF, b, 20, 5, 0, 0.6f, from + 1.4f, 2.4f, 3.4f, 0.34f, WHITE, i); flurry(m, GREENLEAF, t - 38 + 1.5f * i, 12, 4, side * 0.5f, 1.2f, from + 3, 2.6f, 0.9f, 0.30f, 0xFFF0C858, i + 6);
            pool(m, false, 0, 0, from + 0.2f, 1.7f, alpha(0xFF2A1C10, 0.85f * span(b, 0, 2, 26, 36)));
        }
    }
    /** The height of one leap, 0 at both ends and 1 in the middle, round on top. */
    private static float arc(float f) { return sin(clamp(f) * PI) * (0.86f + 0.14f * sin(clamp(f) * PI)); }


    // ------------------------------------------------------------------ One Leaf Carries
    /** Wind in the hair; behind them one great oak leaf rocks down; they step on it and it glides away with them, long and swaying, close over the ground, the stem up at the back like a rudder, small leaves in its wake; it tips them off gently, rocks on a little and lies down. The effect moves along with them. */
    private static void oneLeaf(MagicMesh m, float t) {
        if (t <= 0 || t >= 38) return;
        float come = smooth(t / 7.6f), ride = span(t, 7, 10, 23, 27), off = smooth((t - 25) / 9), rest = smooth((t - 32) / 5), rock = sin(t * 0.52f), x, y, z, yaw, pitch, roll;
        // it comes rocking from behind and above, slips under the feet, glides, goes on ahead and settles
        x = 2.6f * (1 - come) * sin(t * 0.85f) + 0.22f * ride * sin(t * 0.33f) + 2.6f * smooth(off * 1.7f); y = mix(5.6f, 0.16f, come) + 0.10f * ride * sin(t * 0.7f) + 0.45f * sin(smooth((off - 0.35f) / 0.65f) * PI) - 0.08f * off; z = mix(-5.6f, 0.10f, come) + 3.8f * off;
        yaw = 1.5f * (1 - come) + 0.10f * ride * sin(t * 0.33f + 1) - 1.0f * off; pitch = 0.45f * (1 - come) * sin(t * 0.85f + 1) + 0.15f * span(t, 7, 9, 10, 16) - 0.10f * span(t, 23, 26, 27, 31) + 0.16f * sin(off * 9) * (1 - off); roll = 0.75f * (1 - come) * cos(t * 0.85f) + 0.17f * ride * sin(t * 0.33f + 0.4f) + 0.40f * sin(off * 8) * (1 - off);
        at(A, x, y, z, yaw, pitch, roll, 1.32f * clamp(t * 0.6f) * (1 - 0.35f * rest)); gone = rest; pool(m, false, x, 0, z, 2.1f, alpha(0xFF14281A, 0.60f * clamp(1.3f - y * 0.3f) * clamp(t * 0.5f) * (1 - rest))); put(m, OracleModels.OAKBOAT, A);
        // the wind before it: a few soft bows that carry small leaves
        for (int i = 0; i < 5; i++) { float f = clamp((t - 0.5f - i * 0.8f) / 7), s = i % 2 == 0 ? 1 : -1; if (f <= 0 || f >= 1) continue; flake(m, OAK, s * (1.3f + 0.3f * sin(f * 6 + i)), 0.5f + 0.45f * i + 0.4f * sin(f * 7 + i), -4.5f + 8 * f, 0.36f, t * 0.4f + i, sin(f * PI), i % 2 == 0 ? WHITE : 0xFFFFD890); }
        // it takes them along: a gust under the leaf, leaves fly up on both sides
        for (int s = -1; s <= 1; s += 2) puffs(m, t - 7.4f, 14, 4, s * 1.5f, 0.05f, -1.2f, 1.7f, 0.9f, 0.55f, 0xD0E8D49A, 2 + s); flurry(m, OAK, t - 7.4f, 18, 12, 0, 0.3f, -0.6f, 3.0f, 2.2f, 0.42f, WHITE, 1);
        if (ride > 0.02f) {
            // the wake: two bands of moved air that swing from the edges of the leaf far back, and small leaves tumbling in them
            for (int s = -1; s <= 1; s += 2) {
                for (int k = 0; k <= 9; k++) { float f = k / 9f; m.point(x + s * (0.85f + 1.0f * f) + 0.35f * f * sin(t * 0.5f - f * 6), 0.30f + 0.75f * f * f + 0.10f * sin(t * 0.6f - f * 7), -1.2f - 7.0f * f * ride, 0.46f * (1 - 0.5f * f), alpha(blend(0xFFFFF2C8, 0xFFE8B050, f), ride * 0.95f * clamp(f * 6) * (1 - f))); } m.ribbon(SOFT, false, 0, 0.5f);
            }
            for (int i = 0, n = m.some(16, 8); i < n; i++) { float f = frac(t * 0.065f + i * 0.381f), a = i * 2.4f + f * 5; flake(m, i % 4 == 3 ? GREENLEAF : OAK, x * (1 - f) + (0.6f + 1.5f * f) * sin(a), 0.35f + 1.3f * f + 0.6f * f * cos(a), -1.6f - 7.0f * f, 0.36f + 0.24f * rnd(i, 71), t * 0.45f + i, clamp(f * 8) * clamp((1 - f) * 3) * ride, i % 3 == 0 ? 0xFFFFD890 : WHITE); }
            for (int i = 0; i < 5; i++) { float f = frac(t * 0.09f + i * 0.2f); brush(m, PUFF, false, 0.9f * sin(i * 2.4f), 0.20f + 0.35f * f, -1.4f - 5 * f, 0.45f + 0.7f * f, i + t * 0.1f, alpha(0xFFD8CFA0, 0.55f * ride * sin(f * PI))); }
        }
        puffs(m, t - 26, 10, 4, 0, 0.05f, 0.3f, 1.2f, 0.5f, 0.42f, 0xC0E8D49A, 5); flurry(m, OAK, t - 33, 5, 4, x, 0.1f, z, 1.2f, 0.5f, 0.28f, WHITE, 3);
    }


    // ------------------------------------------------------------------ Under the Willow
    /** The tips of the hair creep into the earth; behind them a weeping willow grows, a leaning gold-grey trunk, and all round long curtains of hanging twigs come down, light green with silver backs, moving like water; what comes near is brushed back; at the end the twigs roll themselves up from below, and the trunk is hair again. */
    private static void willow(MagicMesh m, float t) {
        if (t <= 0 || t >= 64) return;
        float grow = smooth((t - 4) / 10), leave = smooth((t - 53) / 10), there = grow * (1 - leave), Z = -2.3f, S = 1.0f, breeze = 0.03f * sin(t * 0.10f);
        // hair creeps down and back into the ground
        float creep = smooth(t / 5) * (1 - smooth((t - 58) / 5)); if (creep > 0.02f && (t < 16 || t > 50)) for (int i = 0; i < 4; i++) { float a = (i - 1.5f) * 0.5f, g = creep; for (int k = 0; k <= 6; k++) { float f = k / 6f; way(0.16f * (i - 1.5f) + sin(a) * 1.4f * f * g, mix(1.0f, 0.06f, smooth(f * 1.5f)) - 0.20f * clamp(f * 5 - 4), -0.30f - (0.25f + 1.75f * f) * g + 0.10f * sin(f * 7 + i + t * 0.3f), 0.15f * (1 - 0.5f * f) * creep); } bend(m, OracleModels.STALK, 4, 1, 0, 0, 0.5f); }
        pool(m, false, 0, 0, -0.4f, 5.6f, alpha(0xFF16301C, 0.55f * there)); for (int i = 0; i < 4; i++) print(m, SHADE, i < 2 ? 2.1f : -2.1f, 0.05f, i % 2 == 0 ? 1.8f : -2.2f, 2.3f, i * 1.3f + 0.04f * sin(t * 0.1f), alpha(0xFFB8D66A, 0.48f * span(t, 14, 20, 48, 56)));
        if (there <= 0.02f) return;
        at(A, 0, -0.1f, Z, 0.3f, 0.10f + breeze, 0.05f, S * (0.35f + 0.65f * spring(grow)) * (1 - 0.6f * leave)); put(m, OracleModels.WILLOW, A, -1, 7 * smooth((t - 4) / 9));
        float cx = spot(A, 0, 0, 6.2f, 0), cy = spot(A, 1, 0, 6.2f, 0), cz = spot(A, 2, 0, 6.2f, 0), hit = span(t, 17, 19, 20, 27), seer = (float) Math.atan2(m.eye(0), m.eye(2));
        // the curtains: an inner crown of short ones, an outer ring that reaches the ground; two gaps wander round it, so that whoever stands inside is always seen
        for (int i = 0, n = m.some(28, 17); i < n; i++) {
            boolean in = i % 3 == 2; float a = i * TAU / n + 0.10f * sin(i * 3.1f), late = 1.6f * rnd(i, 81), down = smooth((t - 10 - late) / 7), up = smooth((t - 50 - 2.5f * rnd(i, 82)) / 8), long_ = down * (1 - up); if (long_ <= 0.03f) continue;
            float gap = in ? 0 : part(a - t * 0.045f) + part(a - t * 0.045f - PI), r = in ? 2.3f : 4.3f + 0.35f * rnd(i, 83) + 0.9f * hit, low = in ? 3.4f + 0.6f * rnd(i, 84) : 0.45f + 0.8f * rnd(i, 84), roof = cy + 0.75f + 0.25f * rnd(i, 85); a += gap * 0.25f * (in ? 0 : Math.signum(wrap(a - t * 0.045f)));
            if (!in) low = mix(low, 3.1f, smooth(1.3f * part((wrap(a - seer)) * 0.75f)));            // before your own eyes the curtain hangs higher, so that they are never hidden
            for (int k = 0; k <= 9; k++) {
                float f = k / 9f * long_, o = clamp(f / 0.30f), h = clamp((f - 0.24f) / 0.76f), wave = (0.10f + 0.34f * h) * sin(t * 0.21f - h * 4.2f + a * 3), q = r * sin(o * PI / 2) + wave + 0.55f * hit * h * h, b = a + 0.10f * h * sin(t * 0.16f - h * 3 + i), curl = up * clamp((k - 5) / 4f) * 0.7f;
                way(cx * (1 - o) + sin(b) * (q - curl), mix(cy + (roof - cy) * sin(o * PI * 0.75f) * 1.3f, low, h * h * 0.35f + h * 0.65f) + curl * 0.8f, mix(cz, -0.4f, o) + cos(b) * (q - curl), (in ? 0.85f : 0.98f) * (0.55f + 0.45f * clamp(h * 4)) * clamp(long_ * 2));
            }
            back = 0.70f; hot = 0; warmB = 0.10f; tone = 0xFFE6F2A0; bend(m, OracleModels.STRAND, 6, cos(a), 0, -sin(a), 0);
        }
        // the moment they are down: leaves and air are swept outward, close over the ground, all round
        if (t > 17 && t < 34) { float s = t - 17; for (int i = 0; i < 12; i++) { float a = i * TAU / 12 + 0.2f, u = s / 17, r = 4.0f + 3.0f * ease(u * 1.4f); brush(m, PUFF, false, sin(a) * r, 0.5f + 0.7f * u, cos(a) * r, 0.95f + 0.6f * u, a + u, alpha(i % 2 == 0 ? 0xFFDDF0B0 : 0xFFA8CC5E, 0.80f * clamp(s) * (1 - u) * (1 - u * 0.3f))); } }
        flurry(m, GREENLEAF, t - 17, 24, 14, 0, 1.4f, 0, 6.2f, 2.2f, 0.40f, 0xFFE8F8C0, 4);
        for (int i = 0, n = m.some(12, 5); i < n; i++) { float f = frac(t * 0.022f + rnd(i, 86)), a = i * 2.4f + f; flake(m, GREENLEAF, sin(a) * (2 + 2.2f * rnd(i, 87)) + 0.5f * sin(t * 0.12f + i), 5.6f * (1 - f) + 0.08f, cos(a) * (2 + 2.2f * rnd(i, 87)), 0.24f, t * 0.12f + i, clamp(f * 7) * clamp((1 - f) * 5) * span(t, 18, 24, 48, 56), 0xFFF0FFC8); }
    }
    /** 1 in the middle of a gap, 0 beside it; and an angle between -PI and PI. */
    private static float part(float a) { float w = wrap(a) / 0.55f; return w * w >= 1 ? 0 : 1 - w * w; }
    private static float wrap(float a) { a = frac(a / TAU + 0.5f) - 0.5f; return a * TAU; }

}
