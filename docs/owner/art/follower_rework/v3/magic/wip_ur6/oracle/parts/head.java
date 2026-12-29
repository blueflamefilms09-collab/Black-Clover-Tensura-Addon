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
    private static final float SU0 = @SAPX0@f, SU1 = @SAPX1@f, SV0 = @SAPY0@f, SV1 = @SAPY1@f;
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

