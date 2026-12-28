package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * The first eleven attacks of Grace of the First Dawn: dew, sepals, silk, cut glass, feathers, lily pads, a strip of dawn, lotus roots, a flower bell, a pond and a night garden. Every one has its own things, modelled in Blender
 * ({@link GraceAModels}) and painted on one sheet; round them flows soft rose, gold and dawn-blue light. Only The Hour Before Sunrise opens with a sigil.
 * Nothing is allocated while drawing. Render thread only.
 */
final class GraceAMoves {
    private static final int WHITE = 0xFFFFFFFF, WARM = 0xFFFFF1DC, SUN = 0xFFFFD27A, GOLD = 0xFFF2B344, AMBER = 0xFFC9771E, ROSE = 0xFFF58FA8, DEEP = 0xFFC2476E, LILAC = 0xFFB99AE0, BLUE = 0xFF8FC3F2, DAWN = 0xFF4E78C4, NIGHT = 0xFF101638, LEAF_GREEN = 0xFF4C9460;
    private static final int KIT = KIT_GRACEA;
    private static final float TAU = 6.2832f, PI = 3.1416f;

    private GraceAMoves() {}

    static final java.util.Set<String> MOVES = java.util.Set.of("firstdawn_dewdrop_mending", "firstdawn_sepal_shelter", "firstdawn_ribbon_glide", "firstdawn_glass_petal_fan", "firstdawn_six_slow_feathers", "firstdawn_lily_pad_path",
            "firstdawn_rosy_horizon", "firstdawn_undertow_of_roots", "firstdawn_morning_bell", "firstdawn_quiet_pond", "firstdawn_the_hour_before_sunrise");

    static boolean draw(String move, MagicMesh m, float t) {
        switch (move) {
            case "firstdawn_dewdrop_mending" -> dew(m, t);
            case "firstdawn_sepal_shelter" -> sepals(m, t);
            case "firstdawn_ribbon_glide" -> glide(m, t);
            case "firstdawn_glass_petal_fan" -> fan(m, t);
            case "firstdawn_six_slow_feathers" -> feathers(m, t);
            case "firstdawn_lily_pad_path" -> pads(m, t);
            case "firstdawn_rosy_horizon" -> horizon(m, t);
            case "firstdawn_undertow_of_roots" -> roots(m, t);
            case "firstdawn_morning_bell" -> bell(m, t);
            case "firstdawn_quiet_pond" -> pond(m, t);
            case "firstdawn_the_hour_before_sunrise" -> hour(m, t);
            default -> { return false; }
        }
        return true;
    }

    // ------------------------------------------------------------------ the solid things
    /** The kinds of a face, as gracea_kit.py numbers them. */
    private static final int METAL = 1, GLASS = 2, GLOW = 3, LEAF = 4;
    /** Where the next thing stands: its foot, its three axes with their size. */
    private static float ox, oy, oz, xx, xy, xz, yx, yy, yz, zx, zy, zz;
    /** How far it bends over (radians, towards its z side), how far it has turned to {@link #light}, how much of it is there (below 1 it is a shape of light), the two colours of its glass. */
    private static float bend, hot, seen;
    /** Nothing of it is drawn lower than this: it is cut off level there. */
    private static float floor = -99;
    /** How firm its glass is, 0 to 1. */
    private static float body = 0.46f;
    private static int light, glass, glass2;
    /** It lies along the knots below instead of standing straight. */
    private static boolean along;
    private static final int KNOTS = 24;
    private static final float[] KX = new float[KNOTS], KY = new float[KNOTS], KZ = new float[KNOTS], KR = new float[KNOTS], KF = new float[KNOTS * 9], RING = new float[KNOTS * 9 * 6], w = new float[12], p = new float[3], E = new float[10];
    private static final int[] q = new int[4];
    private static int kn;

    /** The next thing: its foot, its y axis, and where its z side (the inner or upper side) looks as far as it can. */
    private static void stand(float x, float y, float z, float ux, float uy, float uz, float fx, float fy, float fz, float size) {
        float l = Math.max(1e-5f, len(ux, uy, uz)); ux /= l; uy /= l; uz /= l;
        float sx = uy * fz - uz * fy, sy = uz * fx - ux * fz, sz = ux * fy - uy * fx; l = len(sx, sy, sz);
        if (l < 1e-3f) { sx = uy; sy = -ux; sz = 0; l = len(sx, sy, sz); if (l < 1e-3f) { sx = 1; sy = 0; l = 1; } }
        sx /= l; sy /= l; sz /= l;
        ox = x; oy = y; oz = z; xx = sx * size; xy = sy * size; xz = sz * size; yx = ux * size; yy = uy * size; yz = uz * size;
        zx = (sy * uz - sz * uy) * size; zy = (sz * ux - sx * uz) * size; zz = (sx * uy - sy * ux) * size;
        bend = hot = 0; seen = 1; light = WARM; glass = ROSE; glass2 = BLUE; along = false; floor = -99; body = 0.46f;
    }
    /** Another size along each of its axes. */
    private static void stretch(float a, float b, float c) { xx *= a; xy *= a; xz *= a; yx *= b; yy *= b; yz *= b; zx *= c; zy *= c; zz *= c; }

    private static void put(Props.Model d, float x, float y, float z) {
        if (along) {
            float f = clamp(y / d.high) * (kn - 1.001f); int i = (int) f, a = i * 9, b = a + 9; f -= i;
            float s = mix(KR[i], KR[i + 1], f);
            p[0] = mix(KX[i], KX[i + 1], f) + (mix(KF[a + 3], KF[b + 3], f) * x + mix(KF[a + 6], KF[b + 6], f) * z) * s;
            p[1] = mix(KY[i], KY[i + 1], f) + (mix(KF[a + 4], KF[b + 4], f) * x + mix(KF[a + 7], KF[b + 7], f) * z) * s;
            p[2] = mix(KZ[i], KZ[i + 1], f) + (mix(KF[a + 5], KF[b + 5], f) * x + mix(KF[a + 8], KF[b + 8], f) * z) * s;
            return;
        }
        if (Math.abs(bend) > 1e-3f) { float a = bend * y / d.high, r = d.high / bend, c = cos(a), s = sin(a), h = z; y = r * s - h * s; z = r * (1 - c) + h * c; }
        p[0] = ox + xx * x + yx * y + zx * z; p[1] = oy + xy * x + yy * y + zy * z; p[2] = oz + xz * x + yz * y + zz * z;
    }

    /** Draws a thing where {@link #stand} put it. {@code only} = one of its parts, or -1. */
    private static void show(MagicMesh m, Props.Model d, int only) {
        if (seen <= 0.01f) return;
        float ex = m.eye(0), ey = m.eye(1), ez = m.eye(2);
        boolean ghost = seen < 0.995f;
        for (int pass = 0; pass < 2; pass++) for (int i = 0; i < d.faces; i++) {
            if (only >= 0 && d.part[i] != only) continue;
            int kind = d.kind[i];
            if (pass == 0 && kind != GLASS) continue;                             // the far side of glass is drawn first
            for (int k = 0; k < 4; k++) { put(d, d.at[i * 12 + k * 3], d.at[i * 12 + k * 3 + 1], d.at[i * 12 + k * 3 + 2]); w[k * 3] = p[0]; w[k * 3 + 1] = Math.max(floor, p[1]); w[k * 3 + 2] = p[2]; }
            float ax = w[6] - w[0], ay = w[7] - w[1], az = w[8] - w[2], bx = w[9] - w[3], by = w[10] - w[4], bz = w[11] - w[5], nx = ay * bz - az * by, ny = az * bx - ax * bz, nz = ax * by - ay * bx, l = len(nx, ny, nz);
            if (l < 1e-7f) continue;
            nx /= l; ny /= l; nz /= l;
            float vx = ex - w[0], vy = ey - w[1], vz = ez - w[2], v = 1 / Math.max(1e-3f, len(vx, vy, vz)), look = (nx * vx + ny * vy + nz * vz) * v;
            boolean away = look <= 0;
            if (kind == GLASS) { if (away == (pass == 0)) pane(m, d, i, away ? -nx : nx, away ? -ny : ny, away ? -nz : nz, vx * v, vy * v, vz * v, Math.abs(look), away); continue; }
            if (away) { if (kind != LEAF) continue; nx = -nx; ny = -ny; nz = -nz; }
            float lit = kind == GLOW ? 1 : lit(nx, ny, nz), shine = kind == METAL ? glint(nx, ny, nz, vx * v, vy * v, vz * v) : 0;
            for (int k = 0; k < 4; k++) {
                int c = d.col[i * 4 + k];
                if (shine > 0) c = blend(c, WHITE, 0.6f * shine);
                float dim = mix(lit + 0.14f * shine, 1, 0.8f * hot);
                q[k] = ghost ? shade(blend(light, WHITE, 0.4f * shine), mix(lit, 1, 0.5f), 0.9f * seen) : shade(blend(c, light, hot), dim, 1);
            }
            int u = i * 8;
            if (ghost) { m.node(w[0], w[1], w[2], 0.5f, 0.5f, q[0]); m.node(w[3], w[4], w[5], 0.5f, 0.5f, q[1]); m.node(w[9], w[10], w[11], 0.5f, 0.5f, q[3]); m.node(w[6], w[7], w[8], 0.5f, 0.5f, q[2]); m.net(SOFT, false, 2); }
            else { m.node(w[0], w[1], w[2], d.uv[u], d.uv[u + 1], q[0]); m.node(w[3], w[4], w[5], d.uv[u + 2], d.uv[u + 3], q[1]); m.node(w[9], w[10], w[11], d.uv[u + 6], d.uv[u + 7], q[3]); m.node(w[6], w[7], w[8], d.uv[u + 4], d.uv[u + 5], q[2]); m.net(KIT, false, 2); }
        }
    }
    /** One facet of cut glass: see-through, deeper at the rim, every facet breaks the dawn into another of its colours, and a hard white glint wanders with your eye. */
    private static void pane(MagicMesh m, Props.Model d, int i, float nx, float ny, float nz, float vx, float vy, float vz, float look, boolean away) {
        float rim = (1 - look) * (1 - look), g = glint(nx, ny, nz, vx, vy, vz), split = 0.5f + 0.5f * sin(nx * 5.1f + ny * 3.7f + nz * 6.3f + i);
        for (int k = 0; k < 4; k++) {
            float h = clamp(d.at[i * 12 + k * 3 + 1] / d.high);
            int c = blend(blend(glass, glass2, h), split > 0.7f ? WARM : split < 0.25f ? LILAC : WHITE, split > 0.7f || split < 0.25f ? 0.40f : 0.12f);
            c = blend(shade(c, 0.62f + 0.40f * lit(nx, ny, nz) - 0.25f * rim, 1), WHITE, away ? 0 : 0.85f * g);
            q[k] = alpha(blend(c, light, hot), seen * (away ? 0.35f : clamp(body + 0.42f * rim + 0.5f * g)));
        }
        m.node(w[0], w[1], w[2], 0.5f, 0.5f, q[0]); m.node(w[3], w[4], w[5], 0.5f, 0.5f, q[1]); m.node(w[9], w[10], w[11], 0.5f, 0.5f, q[3]); m.node(w[6], w[7], w[8], 0.5f, 0.5f, q[2]);
        m.net(SOFT, false, 2);
    }
    private static float glint(float nx, float ny, float nz, float vx, float vy, float vz) { float hx = vx + 0.36f, hy = vy + 0.78f, hz = vz - 0.51f, s = Math.max(0, (nx * hx + ny * hy + nz * hz) / Math.max(1e-4f, len(hx, hy, hz))); s *= s; s *= s; s *= s; return s * s; }
    private static float lit(float nx, float ny, float nz) { return 0.84f + 0.15f * ny + 0.15f * (nx * 0.55f - nz * 0.83f); }
    private static int shade(int c, float k, float a) { return (int) (250 * clamp(a)) << 24 | Math.min(255, (int) ((c >> 16 & 255) * k)) << 16 | Math.min(255, (int) ((c >> 8 & 255) * k)) << 8 | Math.min(255, (int) ((c & 255) * k)); }
    private static float len(float x, float y, float z) { return (float) Math.sqrt(x * x + y * y + z * z); }

    // ------------------------------------------------------------------ knots: stalks, vines, roots, fish
    private static void knot(float x, float y, float z, float r) { if (kn < KNOTS) { KX[kn] = x; KY[kn] = y; KZ[kn] = z; KR[kn++] = r; } }
    /** The way (0-2), the x side (3-5) and the z side (6-8) at every knot; the z side begins as near to the direction given as it can. */
    private static void frames(float fx, float fy, float fz) {
        float bx = fx, by = fy, bz = fz;
        for (int i = 0; i < kn; i++) {
            int a = Math.max(0, i - 1), b = Math.min(kn - 1, i + 1), o = i * 9;
            float x = KX[b] - KX[a], y = KY[b] - KY[a], z = KZ[b] - KZ[a], l = Math.max(1e-5f, len(x, y, z)); x /= l; y /= l; z /= l;
            float d = bx * x + by * y + bz * z; bx -= d * x; by -= d * y; bz -= d * z; l = len(bx, by, bz);
            if (l < 0.02f) { bx = y; by = z; bz = x; d = bx * x + by * y + bz * z; bx -= d * x; by -= d * y; bz -= d * z; l = Math.max(1e-4f, len(bx, by, bz)); }
            bx /= l; by /= l; bz /= l;
            KF[o] = x; KF[o + 1] = y; KF[o + 2] = z; KF[o + 6] = bx; KF[o + 7] = by; KF[o + 8] = bz;
            KF[o + 3] = y * bz - z * by; KF[o + 4] = z * bx - x * bz; KF[o + 5] = x * by - y * bx;
        }
    }
    /** A firm green stalk through the knots; the knots are used up. */
    private static void stalk(MagicMesh m, int sides, float warm) {
        frames(0.31f, 0.17f, 0.93f);
        int n = kn; kn = 0;
        if (n < 2) return;
        for (int i = 0; i < n; i++) for (int k = 0; k <= sides; k++) {
            float g = TAU * k / sides, c = cos(g), s = sin(g); int o = (i * (sides + 1) + k) * 6, f = i * 9;
            for (int j = 0; j < 3; j++) RING[o + 3 + j] = KF[f + 3 + j] * c + KF[f + 6 + j] * s;
            RING[o] = KX[i] + RING[o + 3] * KR[i]; RING[o + 1] = KY[i] + RING[o + 4] * KR[i]; RING[o + 2] = KZ[i] + RING[o + 5] * KR[i];
        }
        float run = 0, ex = m.eye(0), ey = m.eye(1), ez = m.eye(2);
        for (int i = 0; i + 1 < n; i++) {
            float next = run + len(KX[i + 1] - KX[i], KY[i + 1] - KY[i], KZ[i + 1] - KZ[i]) * 0.14f;
            for (int k = 0; k < sides; k++) {
                int a = (i * (sides + 1) + k) * 6, b = a + (sides + 1) * 6; float nx = RING[a + 3] + RING[a + 9], ny = RING[a + 4] + RING[a + 10], nz = RING[a + 5] + RING[a + 11];
                if (nx * (ex - RING[a]) + ny * (ey - RING[a + 1]) + nz * (ez - RING[a + 2]) <= 0 && nx * (ex - RING[b]) + ny * (ey - RING[b + 1]) + nz * (ez - RING[b + 2]) <= 0) continue;
                bark(m, a, run, k / (float) sides, warm); bark(m, a + 6, run, (k + 1f) / sides, warm); bark(m, b, next, k / (float) sides, warm); bark(m, b + 6, next, (k + 1f) / sides, warm);
                m.net(KIT, false, 2);
            }
            run = next;
        }
    }
    private static void bark(MagicMesh m, int o, float u, float v, float warm) { m.node(RING[o], RING[o + 1], RING[o + 2], u, (0.5f + 9 * v) / 256, shade(blend(WHITE, SUN, warm), lit(RING[o + 3], RING[o + 4], RING[o + 5]), 1)); }

    // ------------------------------------------------------------------ light and water
    /** A plain corner of a coloured surface. */
    private static void dye(MagicMesh m, float x, float y, float z, int argb) { m.node(x, y, z, 0.5f, 0.5f, argb); }
    /** One ring that spreads on water or over the ground. */
    private static void ripple(MagicMesh m, float x, float y, float z, float r, float wide, int argb) {
        if (argb >>> 24 < 6 || r < 0.02f) return;
        for (int k = 0; k <= 12; k++) { float a = TAU * k / 12, c = cos(a), s = sin(a), i = Math.max(0, r - wide), o = r + wide; m.node(x + c * i, y, z + s * i, 0, k * 0.25f, argb); m.node(x + c * o, y, z + s * o, 1, k * 0.25f, argb); }
        m.net(RIBBON, true, 2);
    }
    /** A still sheet of water: {@code mid} in the middle, {@code edge} at the rim, soft along its shore; it mirrors a little more light where you look flat over it. */
    private static void water(MagicMesh m, float x, float y, float z, float r, int mid, int edge, float on, int sides) {
        if (r < 0.05f || on <= 0.01f) return;
        for (int i = 0; i <= 3; i++) for (int k = 0; k <= sides; k++) {
            float a = TAU * (k % sides) / sides, f = i == 0 ? 0 : i == 1 ? 0.55f : i == 2 ? 0.90f : 1f, s = r * f * (1 + 0.05f * sin(a * 3 + 1) + 0.035f * sin(a * 5 + 2));
            dye(m, x + cos(a) * s, y + (i == 3 ? -0.01f : 0), z + sin(a) * s, alpha(blend(mid, edge, f * f), on * (i == 3 ? 0 : 1)));
        }
        m.net(SOFT, false, sides + 1);
    }
    /** Little lights that run over somebody's skin, from the head down or from the feet up, and a warm shine round the body. */
    private static void mend(MagicMesh m, float x, float y, float z, float e, int salt, boolean down, int tint) {
        if (e <= 0 || e >= 1) return;
        float on = smooth(e * 6) * (1 - smooth((e - 0.6f) / 0.4f));
        m.facing(x, y + 1.05f, z, E); m.sprite(SOFT, true, x, y + 1.05f, z, 1.35f, 0, alpha(tint, 0.30f * on));
        for (int k = 0, n = m.some(11, 6); k < n; k++) {
            float f = frac(e * 1.5f + rnd(k, salt)), a = k * 2.4f + salt + f * 1.4f, r = 0.36f + 0.10f * sin(f * PI), h = 2.0f * (down ? 1 - f : f), s = sin(PI * f) * on;
            m.sprite(k % 3 == 0 ? SPARK : SOFT, true, x + cos(a) * r, y + 0.1f + h, z + sin(a) * r, (k % 3 == 0 ? 0.20f : 0.085f) * (0.6f + 0.4f * s), a, alpha(k % 2 == 0 ? WARM : tint, s));
        }
    }
    /** A coordinate of the k-th friend or foe: the game's, or the example's. */
    private static float spot(MagicMesh m, float[] own, int k, int axis) { return m.places < 0 ? own[k * 3 + axis] : m.place[k * 3 + axis]; }
    private static int there(MagicMesh m, float[] own) { return m.places < 0 ? own.length / 3 : Math.min(4, m.places); }

    // ------------------------------------------------------------------ Dewdrop Mending
    private static final float[] DEWY = {2.7f, 0, 3.0f, -3.0f, 0, 2.6f, 3.0f, 0, -2.2f};

    /** A lotus stalk grows up behind her, the bud at its end gets heavy and bends over. Clear drops swell on it, let go, sail to each friend and break into small lights that run down their skin. */
    private static void dew(MagicMesh m, float t) {
        if (t <= 0 || t >= 48) return;
        float back = smooth((t - 36) / 11), up = ease(t / 9) * (1 - back), heavy = smooth((t - 5) / 8) - 0.34f * smooth((t - 14.5f) / 2.5f) * (1 - 0.5f * smooth((t - 20) / 9)) + 0.05f * sin(t * 0.5f) * (1 - back);
        if (up < 0.02f) return;
        // the stalk is a bent line of four corners, only as much of it as has grown
        float x2 = mix(-1.25f, -0.55f, heavy), y2 = mix(3.6f, 5.3f, heavy), z2 = mix(-0.95f, 0.35f, heavy), x3 = mix(-1.15f, 0.62f, heavy), y3 = mix(4.6f, 3.75f, heavy), z3 = mix(-0.75f, 1.45f, heavy);
        for (int i = 0; i <= 10; i++) { float f = i / 10f * up, g = 1 - f, a = g * g * g, b = 3 * g * g * f, c = 3 * g * f * f, d = f * f * f; knot(-1.25f * a - 1.65f * b + x2 * c + x3 * d, -0.1f * a + 1.9f * b + y2 * c + y3 * d, -1.05f * a - 1.25f * b + z2 * c + z3 * d, 0.115f - 0.05f * f); }
        float tx = KX[10], ty = KY[10], tz = KZ[10], dx = tx - KX[9], dy = ty - KY[9], dz = tz - KZ[9], l = Math.max(1e-4f, len(dx, dy, dz)); dx /= l; dy /= l; dz /= l;
        float hx = KX[4], hy = KY[4], hz = KZ[4];
        stalk(m, 5, 0);
        dy -= 0.75f * heavy; l = len(dx, dy, dz); dx /= l; dy /= l; dz /= l;                                                       // the head nods under its weight
        // two round leaves that hold a bead of water, on thin stalks of their own
        for (int k = 0; k < 2; k++) {
            float g = ease((t - 3 - 2.5f * k) / 8) * (1 - back), lx = k == 0 ? -2.55f : 0.15f, lz = k == 0 ? -0.35f : -1.95f, ly = (k == 0 ? 1.55f : 1.15f) * g, tilt = 0.32f + 0.10f * sin(t * 0.3f + k * 2);
            if (g < 0.05f) continue;
            for (int i = 0; i <= 4; i++) { float f = i / 4f; knot(mix(-1.25f, lx, f * f), ly * (1 - (1 - f) * (1 - f)) - 0.05f, mix(-1.05f, lz, f * f), 0.045f); }
            stalk(m, 3, 0);
            stand(lx, ly, lz, k == 0 ? 0.3f : 1, 0.1f, k == 0 ? -1 : 0.2f, k == 0 ? -tilt : tilt * 0.4f, 1, k == 0 ? tilt : -tilt, 0.85f * g);
            show(m, GraceAModels.PAD, -1);
            stand(lx, ly + 0.10f, lz, 0, 1, 0, 0, 0, 1, 0.24f * g); glass = 0xFFCBE8FB; glass2 = 0xFFF6FBFF; show(m, GraceAModels.DROP, -1);
        }
        float s = (0.45f + 0.60f * smooth(t / 11)) * up, fade = smooth((t - 38) / 8);
        m.halo(tx + dx * 0.7f * s, ty + dy * 0.7f * s, tz + dz * 0.7f * s, 0.8f, 1.7f * s, alpha(ROSE, 0.42f * up));
        stand(tx, ty, tz, dx, dy, dz, 0, 0, 1, s); hot = 0.35f * fade; show(m, GraceAModels.BUD, -1);
        // the drops
        float bx = tx + dx * 1.45f * s, by = ty + dy * 1.45f * s, bz = tz + dz * 1.45f * s;
        int n = there(m, DEWY);
        for (int k = 0; k <= n; k++) {
            boolean own = k == n; float land = own ? 20 : 19.2f + 0.35f * k, go = own ? 14.2f : 12.2f + 0.4f * k, grown = smooth((t - 4.5f - 0.7f * k) / 7), e = (t - go) / (land - go), a = TAU * k / (n + 1) + 0.6f;
            float fx = own ? 0 : spot(m, DEWY, k, 0), fy = (own ? 0 : spot(m, DEWY, k, 1)) + 2.15f, fz = own ? 0 : spot(m, DEWY, k, 2), px = bx + cos(a) * 0.50f * s, py = by - 0.12f, pz = bz + sin(a) * 0.50f * s, size = 1.0f * grown;
            if (t < land && grown > 0.02f) {
                float f = clamp(e), wob = 0.10f * sin(t * 1.1f + k * 2) * (1 - f), x = mix(px, fx, f), z = mix(pz, fz, f), y = mix(py, fy, f * f) + 1.0f * f * (1 - f) * (own ? 0.2f : 1);
                float vx = fx - px, vy = (fy - py) * 2 * f + (1 - 2 * f), vz = fz - pz;
                m.halo(x, y, z, 0.3f, size * 1.3f, alpha(BLUE, 0.55f * grown));
                if (e <= 0) stand(x, y, z, 0, 1, 0, 0, 0, 1, size); else stand(x, y, z, -vx * 0.35f * f, 1 - vy * 0.1f, -vz * 0.35f * f, 1, 0, 0.2f, size);
                stretch(1 + wob, 1 - wob, 1 + wob); glass = 0xFF4C9CE0; glass2 = 0xFFCDEBFF; show(m, GraceAModels.DROP, -1);
                m.sprite(SPARK, true, x + 0.10f, y + 0.12f * size, z + 0.08f, 0.34f * size, 0.3f, alpha(WHITE, 0.95f * grown));
            } else if (t >= land) {
                float b = t - land; splash(m, fx, fy - 0.12f, fz, b / 9, k);
                mend(m, fx, fy - 2.15f, fz, (b + 0.5f) / 24, k, true, k % 2 == 0 ? BLUE : ROSE);
            }
        }
    }
    /** A big drop breaks: a small crown of water that flies up and falls, and a flash. */
    private static void splash(MagicMesh m, float x, float y, float z, float e, int salt) {
        if (e <= 0 || e >= 1) return;
        m.light(x, y, z, 1.0f * ease(e * 2), BLUE, 1 - e);
        for (int k = 0; k < 9; k++) { float a = TAU * k / 9 + salt, r = (0.75f + 0.25f * (k % 2)) * ease(e), h = 0.95f * e * 4 * (0.75f - e), s = 0.17f * (1 - 0.6f * e); m.sprite(SOFT, false, x + cos(a) * r, y + h, z + sin(a) * r, s, 0, alpha(0xFF6FB4EE, 1 - e * e)); m.sprite(SOFT, true, x + cos(a) * r, y + h + 0.03f, z + sin(a) * r, s * 0.5f, 0, alpha(WHITE, 1 - e)); }
    }

    // ------------------------------------------------------------------ Sepal Shelter
    /** Five heavy golden sepals push out of the ground, stand open like a cup and close over her to a bud; the light inside shines through the gaps. Later they give way, open and sink back. */
    private static void sepals(MagicMesh m, float t) {
        if (t <= 0 || t >= 56) return;
        float shut = smooth((t - 6.5f) / 7) * (1 - 0.52f * smooth((t - 18) / 8)) * (1 - smooth((t - 41) / 7)), breath = 0.02f * sin(t * 0.30f), in = span(t, 9, 14, 40, 50), hit = t < 14 ? 0 : 1 - smooth((t - 14) / 9);
        for (int k = 0; k < 5; k++) {
            float a = TAU * k / 5 + 0.314f, late = 0.45f * k, up = ease((t - late) / 7.5f) * (1 - smooth((t - 46.5f - late * 0.6f) / 7)), c = cos(a), s = sin(a);
            if (up < 0.03f) continue;
            float lean = mix(0.95f, 0.50f, shut) + 0.35f * (1 - up), r = mix(1.00f, 1.36f, shut), curl = mix(0.55f, 1.80f, shut) + breath;
            stand(c * r, -4.3f * (1 - up), s * r, c * sin(lean), cos(lean), s * sin(lean), -c, 0.2f, -s, 1.24f); stretch(0.79f, 1, 1); bend = curl; hot = 0.10f * in + 0.35f * hit; light = 0xFFFFE9A6;
            show(m, GraceAModels.SEPAL, -1);
            // earth and gold dust where it comes through
            float d = (t - late) / 11;
            if (d > 0 && d < 1) for (int j = 0; j < 3; j++) { float g = a + (j - 1) * 0.45f, o = 1.35f + 0.8f * ease(d); m.sprite(SMOKE, false, cos(g) * o, 0.15f + 0.45f * d, sin(g) * o, 0.35f + 0.5f * d, g + d, alpha(j == 1 ? 0xFFB58A58 : 0xFFE0B878, 0.6f * (1 - d) * smooth(d * 6))); }
            // the light in the gap between two sepals: a tall soft blade that stands out of the bud
            float b = a + PI / 5, C = cos(b), S = sin(b);
            if (in > 0.02f) {
                float beat = 0.80f + 0.20f * sin(t * 0.35f + k);
                for (int i = 0; i <= 6; i++) { float f = i / 6f, bow = sin(PI * (0.18f + 0.72f * f)), o = 1.62f * bow + 0.05f; m.point(C * o, 0.15f + 3.0f * f, S * o, (0.20f + 0.34f * bow) * (1 + 0.6f * hit), alpha(blend(GOLD, WARM, f), in * beat * sin(PI * clamp(0.08f + 0.88f * f)))); }
                m.ribbon(SOFT, true, 0, 0.5f);
                for (int i = 0; i <= 3; i++) { float f = i / 3f; m.point(C * (1.4f + (1.5f + 1.3f * hit) * f), 1.25f + 0.55f * f, S * (1.4f + (1.5f + 1.3f * hit) * f), 0.16f + 0.62f * f, alpha(blend(SUN, ROSE, f), in * beat * 0.5f * (1 - f) * (1 - f * 0.4f))); }
                m.blade(SOFT, true, 0, 0.5f, 0, 1, 0);
            }
        }
        if (in > 0) { m.light(0, 1.45f, 0, 1.7f + 0.6f * hit, GOLD, 0.65f * in); m.sign(SOFT, true, 0, 0.05f, 0, 0, 1, 0, 3.6f + hit, 0, alpha(GOLD, 0.62f * in)); }
        if (t > 14 && t < 26) {                                                                                                   // the bud shuts: dust and small lights are pushed away over the ground
            float e = (t - 14) / 12;
            for (int k = 0, n = m.some(16, 8); k < n; k++) { float a = TAU * (k + 0.4f * rnd(k, 2)) / n, o = 1.7f + 2.6f * ease(e) * (0.8f + 0.3f * rnd(k, 3)); m.sprite(SMOKE, false, cos(a) * o, 0.25f + 0.35f * e, sin(a) * o, 0.40f + 0.75f * e, a + e, alpha(blend(0xFFE9C480, 0xFFC89A60, rnd(k, 4)), 0.60f * (1 - e))); }
        }
        for (int k = 0, n = m.some(14, 7); k < n && in > 0; k++) { float f = frac(t * 0.022f + rnd(k, 5)), a = k * 2.4f + f * 0.8f, o = 1.9f + 0.4f * sin(f * 5 + k); m.sprite(SOFT, true, cos(a) * o, 0.3f + 3.2f * f, sin(a) * o, 0.07f, 0, alpha(SUN, in * sin(PI * f))); }
    }

    // ------------------------------------------------------------------ Ribbon Glide
    /** When she comes by {@code z}, and how far she is: drawn in her own moving frame. */
    private static float comes(float z) { return 7.5f + 9 * (1 - (float) Math.sqrt(Math.max(0, 1 - z / 12))); }
    private static float gone(float t) { float f = 1 - clamp((t - 7.5f) / 9); return 12 * (1 - f * f); }

    /** Two broad ribbons of silk with lotus borders. They roll out ahead of her as a path, she glides between them; behind her they rise from both sides and close over whoever stood there, then slip away after her. */
    private static void glide(MagicMesh m, float t) {
        if (t <= 0 || t >= 36) return;
        float run = gone(t), front = -0.6f + 12.9f * smooth((t - 1.5f) / 9), tail = -0.6f + 13.2f * smooth((t - 23) / 12);
        for (int side = -1; side <= 1; side += 2) {
            if (front - tail > 0.15f) {
                final int n = 26;
                for (int i = 0; i <= n; i++) {
                    float z = mix(tail, front, i / (float) n); silk(t, z, side);
                    float x0 = p[0], y0 = p[1], tilt = w[0], wide = 0.70f * smooth((z - tail) * 1.4f + 0.12f) * (t < 11 ? 1 : mix(1, smooth((front - z) * 1.2f + 0.10f), smooth((t - 11) / 3))), c = cos(tilt), s = sin(tilt), k = 0.93f + 0.14f * sin(z * 1.9f - t * 0.35f + side) - 0.10f * Math.abs(s);
                    int col = shade(WHITE, k, 1); float u = z / 7.1f + 0.4f;
                    m.node(x0 - c * wide, y0 - s * wide, z - run, u, 10.4f / 256, col); m.node(x0, y0 + 0.05f * c, z - run, u, 30f / 256, shade(WHITE, k + 0.06f, 1)); m.node(x0 + c * wide, y0 + s * wide, z - run, u, 49.6f / 256, col);
                }
                m.net(KIT, false, 3);
                for (int e = -1; e <= 1; e += 2) {                                                                                 // the hem is rolled gold: it has a thickness and catches the light
                    for (int i = 0; i <= n; i++) { float z = mix(tail, front, i / (float) n); silk(t, z, side); float wide = 0.70f * smooth((z - tail) * 1.4f + 0.12f) * (t < 11 ? 1 : mix(1, smooth((front - z) * 1.2f + 0.10f), smooth((t - 11) / 3))); m.point(p[0] + e * cos(w[0]) * wide, p[1] + e * sin(w[0]) * wide, z - run, 0.055f, blend(GOLD, WARM, 0.5f + 0.5f * sin(z * 2.2f - t * 0.6f))); }
                    m.ribbon(MOON, false, 6, 0);
                }
            }
            // the roll that runs ahead
            float r = 1.0f - 0.55f * clamp(front / 12.3f), on = smooth(t / 2.5f) * (1 - smooth((t - 11) / 4)); silk(t, front, side);
            if (on > 0.05f) {
                float a = -front / (0.36f * r), c = cos(a), s = sin(a);
                stand(p[0], p[1] + 0.34f * r * on, front - run + 0.12f, 1, 0, 0, 0, c, s, r * on); stretch(1, 1 / Math.max(0.5f, r) * 1.14f, 1); show(m, GraceAModels.ROLL, -1);
            }
        }
        // the wind she glides on: long soft streaks low over the path, and light where the silk closes
        float wind = span(t, 6, 9, 18, 27);
        for (int k = 0, n = m.some(7, 4); k < n && wind > 0; k++) {
            float x = (rnd(k, 1) - 0.5f) * 2.6f, y = 0.35f + 1.5f * rnd(k, 2), head = frac(t * 0.075f + rnd(k, 3)) * 13 - 1;
            for (int i = 0; i <= 5; i++) { float f = i / 5f; m.point(x + 0.25f * sin(f * 3 + k + t * 0.2f), y + 0.12f * sin(f * 4 + k), head - 3.4f * (1 - f) - run, 0.10f + 0.05f * f, alpha(k % 2 == 0 ? WARM : ROSE, 0.55f * wind * sin(PI * f))); }
            m.ribbon(RIBBON, true, 1, -t * 0.05f);
        }
        for (int k = 0, n = m.some(16, 8); k < n; k++) {
            float z = 0.8f + 11.4f * frac(k * 0.618f), e = (t - comes(z) - 3.5f) / 9;
            if (e > 0 && e < 1) m.sprite(k % 3 == 0 ? SPARK : SOFT, true, (rnd(k, 6) - 0.5f) * 1.5f, 1.2f + 0.9f * e + 0.5f * rnd(k, 7), z - run + 0.6f * e, (k % 3 == 0 ? 0.26f : 0.12f), k, alpha(k % 2 == 0 ? SUN : ROSE, sin(PI * e)));
        }
        float glow = span(t, 7, 9, 15, 22);
        if (glow > 0) { m.sign(SOFT, true, 0, 0.06f, 0.2f, 0, 1, 0, 1.7f, 0, alpha(ROSE, 0.6f * glow)); }
    }
    /** The middle of a ribbon at {@code z} of the path into {@link #p} (x, y) and its tilt into w[0]: first a floor that waves, then, when she has passed, a curtain that rises and closes over the path. */
    private static void silk(float t, float z, int side) {
        float close = smooth((t - comes(Math.max(0, Math.min(12, z))) - 1.2f) / 5.5f), fall = smooth((t - comes(Math.max(0, Math.min(12, z))) - 9) / 9), wave = sin(z * 1.05f - t * 0.40f + side * 0.9f);
        float hold = close * (1 - 0.35f * fall);
        p[0] = side * mix(1.0f, 0.62f, hold) + 0.12f * wave * (1 - 0.4f * close); p[1] = 0.22f + 0.13f * wave + (1.25f + 0.12f * wave) * hold; w[0] = side * mix(0.10f + 0.14f * wave, 1.95f, hold);
    }

    // ------------------------------------------------------------------ Glass Petal Fan
    /** Where her left hand is (see effects/firstdawn_glass_petal_fan.py), every third tick. */
    // <hand>
    private static final float[] HAND = {0.207f, 0.961f, 0.477f, 0.453f, 1.120f, 0.562f, 0.582f, 1.233f, 0.548f, 0.697f, 1.292f, 0.485f, 0.834f, 1.306f, 0.335f, 0.104f, 1.301f, 0.583f, 0.088f, 1.277f, 0.575f, 0.125f, 1.225f, 0.580f, 0.149f, 1.195f, 0.580f, 0.219f, 1.114f, 0.570f, 0.265f, 1.070f, 0.556f, 0.254f, 1.052f, 0.545f, 0.233f, 1.014f, 0.520f, 0.214f, 0.977f, 0.491f, 0.207f, 0.961f, 0.477f};
    // </hand>
    private static final int[] DAWNS = {0xFF5B86D6, 0xFF7E93E0, 0xFFA48FE0, 0xFFCB8CD4, 0xFFEE88B8, 0xFFFA8FA0, 0xFFFFA58A, 0xFFFFC277, 0xFFFFDD80};

    /** Nine petals of cut glass on a golden rivet open in her hand from dawn blue to gold, are drawn back and swept; one after the other they slide out in a layered arc and throw their colours on the ground. */
    private static void fan(MagicMesh m, float t) {
        if (t <= 0 || t >= 42) return;
        float f = Math.min(t / 3, HAND.length / 3 - 1.001f); int o = (int) f * 3; f = frac(f); if (o + 5 >= HAND.length) { o = 0; f = 0; }
        float hx = HAND[o], hy = HAND[o + 1], hz = HAND[o + 2]; if (HAND.length > 3) { hx = mix(hx, HAND[o + 3], f); hy = mix(hy, HAND[o + 4], f); hz = mix(hz, HAND[o + 5], f); }
        float born = smooth(t / 3), open = smooth((t - 3) / 5.5f), draw = smooth((t - 8) / 3.5f) * (1 - smooth((t - 11.5f) / 4)), sweep = smooth((t - 11.5f) / 4), out = smooth((t - 20) / 4);
        // the plane of the fan: it stands before her, turns to her left, then swings flat to her right
        float turn = 0.85f * draw - 0.75f * sweep, flat = 0.25f + 0.85f * sweep, nx = sin(turn) * cos(flat), ny = sin(flat), nz = cos(turn) * cos(flat), gx = cos(turn), gz = -sin(turn);      // n = its face, g = its level side
        float vx = -sin(turn) * sin(flat), vy = cos(flat), vz = -cos(turn) * sin(flat);
        if (sweep > 0) { vx = -vx; vz = -vz; float k = sweep; vx = mix(-sin(turn) * sin(flat), sin(turn), k); vy = mix(cos(flat), 0.18f, k); vz = mix(-cos(turn) * sin(flat), cos(turn), k); float l = len(vx, vy, vz); vx /= l; vy /= l; vz /= l; nx = gz * vy; ny = gx * vz - gz * vx; nz = -gx * vy; if (ny < 0 && k > 0.5f) { nx = -nx; ny = -ny; nz = -nz; } }
        hx += vx * 0.62f; hy += vy * 0.62f; hz += vz * 0.62f;                                                                       // her fist is round the handle, the rivet sits above it
        if (out < 1) { stand(hx, hy, hz, vx, vy, vz, nx, ny, nz, 1.0f * born * (1 - out)); show(m, GraceAModels.RIVET, -1); m.light(hx, hy, hz, 0.7f * born, GOLD, 0.7f * (1 - out)); }
        for (int k = 0; k < 9; k++) {
            float a = (k - 4) * mix(0.03f, 0.31f, open) + 0.012f * sin(t * 0.8f + k), go = 12.6f + 0.42f * (8 - k), e = (t - go) / 9.5f, die = smooth((t - 25 - 0.7f * (8 - k)) / 7), c = cos(a), s = sin(a), lift = (k % 3 - 1) * 0.02f;
            if (die >= 1) continue;
            float ux = gx * s + vx * c, uy = vy * c, uz = gz * s + vz * c, x = hx + nx * lift, y = hy + ny * lift, z = hz + nz * lift, size = 1.02f * born, fx = nx, fy = ny, fz = nz;
            int tint = DAWNS[8 - k];
            if (e > 0) {                                                                                                           // it has left the rivet: flat over the ground, point ahead, higher and lower ones over each other
                float g = -(k - 4) * 0.128f, far = 0.7f + 5.4f * ease(e), j = smooth(e * 3), dx = sin(g), dz = cos(g), high = 0.95f + 0.34f * (k % 3) - 0.10f * e;
                x = mix(x, dx * far, j); y = mix(y, high, j); z = mix(z, dz * far, j); ux = mix(ux, dx, j); uy = mix(uy, 0.03f, j); uz = mix(uz, dz, j); size = mix(1.02f, 1.62f, j);
                float roll = 0.42f * sin(e * 4 + k); fx = mix(nx, dz * roll, j); fy = mix(ny, 1, j); fz = mix(nz, -dx * roll, j);
                float on = smooth(e * 4) * (1 - die);
                m.sprite(SOFT, true, x + dx * size, y, z + dz * size, 1.5f, 0, alpha(tint, 0.25f * on));
                for (int i = 0; i <= 3; i++) { float b = i / 3f; m.point(x - dx * (2.6f * b * (1 - 0.6f * clamp(e))), y, z - dz * (2.6f * b * (1 - 0.6f * clamp(e))), 0.30f * (1 - 0.6f * b), alpha(tint, 0.55f * on * (1 - b) * (1 - smooth((e - 0.8f) * 3)))); }
                m.blade(RIBBON, true, 0.6f, -t * 0.05f, dz, 0, -dx);
                cast(m, x, z, dx, dz, size, tint, 0.85f * on, k);
            }
            stand(x, y, z, ux, uy, uz, fx, fy, fz, size * (1 - 0.35f * die)); glass = blend(tint, WHITE, 0.10f); glass2 = DAWNS[Math.max(0, 7 - k)]; seen = 1 - die; hot = 0.5f * die; light = WARM;
            show(m, GraceAModels.FAN_PETAL, 0); if (e <= 0.02f) show(m, GraceAModels.FAN_PETAL, 1);
            if (t > 5 && e < 1.4f) { float g = 0.5f + 0.5f * sin(t * 0.7f + k * 1.7f); m.sprite(SPARK, true, x + ux * 1.86f * size, y + uy * 1.86f * size, z + uz * 1.86f * size, 0.42f * g * g * open, 0.4f, alpha(WHITE, g)); }
            if (die > 0) for (int j = 0; j < 3; j++) { float g = 0.3f + 0.6f * j, r = 0.5f * die; m.sprite(SPARK, true, x + ux * g * size + r * (rnd(k * 3 + j, 1) - 0.5f), y - 0.9f * die * die + 0.3f * rnd(k * 3 + j, 2), z + uz * g * size + r * (rnd(k * 3 + j, 3) - 0.5f), 0.26f * (1 - die), k + j, alpha(j == 1 ? WHITE : tint, sin(PI * die))); }
        }
    }
    /** The coloured light a pane throws on the ground, a long lozenge with a bright edge. */
    private static void cast(MagicMesh m, float x, float z, float dx, float dz, float size, int tint, float on, int k) {
        for (int i = 0; i <= 3; i++) for (int j = -1; j <= 1; j++) { float f = i / 3f, l = 2.2f * size * f - 0.2f, wide = 0.42f * size * sin(PI * (0.05f + 0.85f * f)) * j; dye(m, x + dx * l + dz * wide + 0.35f, 0.045f + 0.003f * k, z + dz * l - dx * wide, alpha(j == 0 ? blend(tint, WHITE, 0.25f) : tint, on * (i == 0 || i == 3 ? 0 : j == 0 ? 0.78f : 0.30f))); }
        m.net(SOFT, true, 3);
    }

    // ------------------------------------------------------------------ Six Slow Feathers
    private static final float[] FEATHERED = {-3.6f, 0, 8.0f, -0.6f, 0, 10.5f, 2.4f, 0, 8.6f, 4.6f, 0, 11.5f};

    /** Six wing feathers as long as an arm leave her, come out of a soft light high over the foes and rock down through the air as feathers do. Each one that touches stands upright on its quill for a moment, then opens like a hand of light. */
    private static void feathers(MagicMesh m, float t) {
        if (t <= 0 || t >= 58) return;
        int n = m.places < 0 ? 4 : Math.min(4, m.places);
        for (int k = 0; k < 6; k++) {
            float land = 26 + 3 * k, from = 1 + 1.6f * k, e = (t - from - 4) / (land - from - 4), rise = (t - from) / 6; int i = n > 0 ? k % n : 0;
            float cx = n > 0 ? spot(m, FEATHERED, i, 0) : -2.5f + k, cy = n > 0 ? spot(m, FEATHERED, i, 1) : 0, cz = n > 0 ? spot(m, FEATHERED, i, 2) : 7 + k % 3;
            if (k >= Math.max(1, n)) { float a = k * 2.1f; cx += 0.55f * cos(a); cz += 0.55f * sin(a); }                            // the fifth and sixth stand beside the first ones
            if (rise > 0 && rise < 1) {                                                                                            // it lifts off her wing
                float s = k % 2 == 0 ? 1 : -1, y = 1.9f + 3.4f * rise * rise, x = s * (0.8f + 0.7f * rise);
                stand(x, y, -0.35f, s * 0.35f, 1, -0.2f, 0, 0, 1, 0.55f + 0.4f * rise); hot = rise; light = WARM; seen = 1 - smooth((rise - 0.55f) / 0.45f); show(m, GraceAModels.FEATHER, -1);
                m.sprite(SOFT, true, x, y + 0.6f, -0.35f, 0.8f, 0, alpha(SUN, 0.5f * sin(PI * rise)));
            }
            if (e <= 0) continue;
            float size = 1.32f;
            if (e < 1) {                                                                                                           // the long rocking fall: it slides along a bow, turns up at its end and slides back
                float in = smooth(e * 7), beats = 2.5f, g = e * beats * PI + k, side = cos(g), drift = 1.15f * (1 - 0.8f * e * e), y = cy + 2.72f + 5.4f * (1 - e) + 0.42f * side * side * (1 - e * e), way = k * 1.3f, dx = cos(way), dz = sin(way), x = cx + dx * side * drift, z = cz + dz * side * drift, bank = 0.75f * side, up = smooth((e - 0.88f) / 0.12f);
                float ux = mix(dx * cos(bank), 0, up), uy = mix(sin(bank) * 0.9f + 0.1f, 1, up), uz = mix(dz * cos(bank), 0, up), fx = mix(-dx * sin(bank), 0.3f, up), fy = mix(cos(bank), 0, up), fz = mix(-dz * sin(bank), -1, up), c = 0.8f * size * (1 - up);
                if (e < 0.16f) { float s = sin(PI * e / 0.16f); m.light(x, y + 0.2f, z, 1.3f, SUN, 0.8f * s); }
                stand(x - ux * c, y - uy * c - up * 0.55f, z - uz * c, ux, uy, uz, fx, fy, fz, size * in); bend = 0.35f * sin(g * 1.0f + 1) * (1 - up) + 0.15f; seen = in; light = WARM; show(m, GraceAModels.FEATHER, -1);
                for (int j = 0; j <= 5; j++) {                                                                                     // the air it slid through, a soft bow behind it
                    float b = e - 0.022f * j; if (b < 0.05f) break; float h = b * beats * PI + k, v = cos(h), dr = 1.15f * (1 - 0.8f * b * b); m.point(cx + dx * v * dr, cy + 2.77f + 5.4f * (1 - b) + 0.42f * v * v * (1 - b * b), cz + dz * v * dr, 0.20f, alpha(j < 2 ? SUN : ROSE, 0.42f * in * (1 - j / 5f)));
                }
                m.ribbon(RIBBON, true, 1, 0);
                m.sign(SOFT, false, cx, cy + 0.03f, cz, 0, 1, 0, 0.45f + 0.35f * e, 0, alpha(0xFF2A2440, 0.45f * smooth(e * 3)));                    // its shadow on the ground
                continue;
            }
            float b = t - land, open = smooth((b - 3) / 5), fade = smooth((b - 8) / 8), top = cy + 2.17f;
            if (fade >= 1) continue;
            m.light(cx, cy + 3.0f, cz, 1.4f + 1.5f * open, GOLD, (1 - fade) * (0.40f + 0.25f * open));
            for (int i2 = -2; i2 <= 2; i2++) {                                                                                     // it stands on its quill and opens: five feathers of light side by side, like a hand
                if (i2 != 0 && open <= 0 || Math.abs(i2) == 2 && k >= n) continue;
                float a = i2 * 0.52f * open, rx = m.eye(2) - cz, rz = cx - m.eye(0), l = Math.max(0.01f, len(rx, 0, rz)); rx /= l; rz /= l;
                stand(cx, top - 0.05f * i2 * i2, cz, rx * sin(a), cos(a), rz * sin(a), -rz, 0, rx, size * (1 - 0.09f * Math.abs(i2)) * (1 + 0.15f * open));
                stretch((1 + 0.25f * open) * (1 - 0.8f * fade), 1 - 0.45f * fade * fade, 1); hot = 0.15f + 0.30f * open + 0.55f * fade; light = i2 == 0 ? WARM : Math.abs(i2) == 1 ? 0xFFFFDCA8 : 0xFFFFB4BC; seen = 1; show(m, GraceAModels.FEATHER, -1);
            }
            if (open > 0) {
                for (int j = 0, c = m.some(9, 5); j < c; j++) { float a = j * 2.4f + k, r = 0.3f + 1.3f * ease((b - 3) / 10) * rnd(j, k + 9); m.sprite(j % 3 == 0 ? SPARK : SOFT, true, cx + cos(a) * r, cy + 2.3f + 1.6f * rnd(j, k + 4) - 0.05f * b, cz + sin(a) * r, j % 3 == 0 ? 0.30f : 0.09f, a, alpha(j % 2 == 0 ? WARM : SUN, open * (1 - fade))); }
                m.sign(SOFT, true, cx, cy + 0.05f, cz, 0, 1, 0, 1.7f * open, 0, alpha(GOLD, 0.7f * (1 - fade)));
            }
        }
    }

    // ------------------------------------------------------------------ Lily Pad Path
    private static final float[] WALKERS = {2.9f, 0, 1.0f, -3.0f, 0, 1.6f, 1.2f, 0, -4.4f};
    /** The pads of one path: side, ahead, half width. */
    private static final float[] STEPS = {0, 0, 0.74f, 0.42f, 1.22f, 0.54f, -0.36f, 2.18f, 0.58f, 0.34f, 3.08f, 0.46f};

    /** A skin of still water comes up round the feet of each friend. On it lily pads unfold step by step, one of them with its flower, and ring after ring runs over the water; then a light runs ahead over the pads. */
    private static void pads(MagicMesh m, float t) {
        if (t <= 0 || t >= 56) return;
        int n = there(m, WALKERS);
        for (int k = 0; k <= n; k++) {
            boolean own = k == n; float x = own ? 0 : spot(m, WALKERS, k, 0), y = (own ? 0 : spot(m, WALKERS, k, 1)) + 0.03f, z = own ? 0 : spot(m, WALKERS, k, 2), at = t - 0.6f * k, wet = smooth(at / 6) * (1 - smooth((at - 45) / 8)); int count = own ? n < 2 ? 4 : n > 3 ? 2 : 3 : n > 2 ? 2 : 3;
            for (int i = 0; i <= 8; i++) for (int j = -1; j <= 1; j++) {                                                           // the water: a long calm pool that lies ahead of them
                float f = 0.5f - 0.5f * cos(PI * i / 8f), l = mix(-1.15f, count == 4 ? 3.9f : count == 3 ? 3.1f : 2.2f, f), wide = 1.32f * (float) Math.sqrt(Math.max(0, 1 - (2 * f - 1) * (2 * f - 1) * 1.0f)) * wet * (1 + 0.05f * sin(i * 2 + k));
                dye(m, x + j * wide, y, z + mix(1.2f, l, wet), alpha(j == 0 ? blend(0xFF5C8FD0, 0xFFF2A8BC, f) : blend(0xFF3F6CB0, 0xFFD98AAE, f), wet * (j == 0 ? 0.88f : 0.12f)));
            }
            m.net(SOFT, false, 3);
            for (int i = 0; i < count; i++) {
                float from = 3.5f + 2.7f * i, e = (at - from) / 6.5f, close = smooth((at - 43 - 1.2f * i) / 6), g = e <= 0 ? 0 : e < 1 ? ease(e) + 0.14f * sin(PI * e) : 1, px = x + STEPS[i * 3], pz = z + STEPS[i * 3 + 1], bob = 0.02f * sin(t * 0.22f + i * 1.7f + k), r = STEPS[i * 3 + 2];
                g *= 1 - close;
                if (e > 0 && e < 3.4f) for (int j = 0; j < (own ? 2 : 1); j++) { float c = clamp((at - from - 1 - 5 * j) / 13); if (c > 0 && c < 1) ripple(m, px, y + 0.025f + 0.004f * i, pz, r * (1.05f + 0.9f * ease(c)), 0.07f, alpha(0xFFE6F2FF, 0.60f * (1 - c) * smooth(c * 6) * wet)); }
                if (g < 0.03f) continue;
                float roll = (1 - clamp(g)) * 1.5f, a = i * 2.2f + k;                                                              // it comes up rolled like a scroll and lays itself down
                float press = own || i > 0 ? 0 : 0.02f, step = span(at, 14 + 2.4f * i, 15.5f + 2.4f * i, 16 + 2.4f * i, 21 + 2.4f * i);
                stand(px, y + 0.05f + bob - press + 0.35f * r * roll * 0.6f - 0.05f * step, pz, sin(a), 0.0f, cos(a), 0, 1, 0, r * (0.45f + 0.55f * clamp(g)) * (g > 1 ? g : 1)); stretch(Math.max(0.12f, cos(roll)), 1, 1 + 3.2f * sin(roll)); hot = 0.55f * step; light = 0xFFFFF0B4;
                show(m, GraceAModels.PAD, -1);
                if (step > 0) m.sprite(SOFT, true, px, y + 0.25f, pz, 1.05f, 0, alpha(SUN, 0.62f * step));
                if (i == 1 && (own || k == 0 || n < 3 && k == 2)) { float bloom = smooth((at - from - 5) / 6) * (1 - close); if (bloom > 0.03f) { stand(px + 0.20f, y + 0.09f + bob, pz + 0.12f, 0.12f, 1, 0.08f, 0, 0, 1, (0.45f + 0.55f * bloom) * 0.98f); stretch(0.4f + 0.6f * bloom, 1.35f - 0.35f * bloom, 0.4f + 0.6f * bloom); show(m, GraceAModels.LILY, -1); m.sprite(SOFT, true, px + 0.2f, y + 0.45f, pz + 0.12f, 0.62f, 0, alpha(ROSE, 0.45f * bloom)); } }
            }
            float go = span(at, 14, 17, 32, 42);
            if (go > 0) {                                                                                                          // the speed: small lights that run ahead of them, low over the pads
                for (int i = 0; i < 6; i++) { float f = frac(t * 0.055f + i / 6f), g = sin(PI * f) * go; m.sprite(SOFT, true, x + 0.55f * sin(i * 2.4f + f * 3), y + 0.18f + 0.35f * f, z - 0.5f + 3.2f * f, 0.16f + 0.10f * g, 0, alpha(i % 2 == 0 ? SUN : ROSE, 0.85f * g)); }
                mend(m, x, y, z, clamp((at - 14) / 26), k, false, SUN);
            }
        }
    }

    // ------------------------------------------------------------------ Rosy Horizon
    /** The strip stands beside the line and runs in towards its far end: so she sees into it herself, and nobody is hidden; its light pours over them. */
    private static final float SLANT = -0.22f, NEAR = 1.6f, LONG = 15f, EYE_Y = 1.25f;

    private static float beside(float z) { return 3.9f + SLANT * (z - NEAR); }

    /** A golden thread runs along the line and opens like an eyelid: behind it lies a real strip of dawn, blue over rose over gold, with small lit clouds, and the edge of the sun climbs over its lower lid. Then the light pours out over the line, and the lid closes. */
    private static void horizon(MagicMesh m, float t) {
        if (t <= 0 || t >= 50) return;
        float draw = smooth(t / 6), open = smooth((t - 7) / 9) * (1 - smooth((t - 37) / 8)), last = 1 - smooth((t - 44) / 6), blink = 0.05f * sin(PI * clamp((t - 16) / 4)), h = 0.045f + 1.05f * (open + blink), reach = draw * last, mid = NEAR + LONG / 2, z0 = mid - LONG / 2 * reach;
        if (reach < 0.02f) return;
        float on = clamp(open * 1.4f) * last, pour = span(t, 15.5f, 21, 34, 43);
        // behind it: a rosy shine, so that it stands out by day and lights the night
        for (int i = 0; i <= 8; i++) { float f = i / 8f; m.point(beside(z0 + LONG * reach * f), EYE_Y, z0 + LONG * reach * f, (0.55f + 1.7f * open) * sin(PI * clamp(0.06f + 0.88f * f)) + 0.05f, alpha(blend(ROSE, SUN, sin(PI * f)), 0.62f * reach)); }
        m.ribbon(SOFT, true, 0, 0.5f);
        // the sky itself
        if (open > 0.01f) { stand(beside(z0), EYE_Y, z0, SLANT, 0, 1, -1, 0, SLANT, 1); stretch(h, reach, 1); hot = 0.06f; show(m, GraceAModels.SKY, -1); }
        // the two lids
        for (int s = -1; s <= 1; s += 2) { stand(beside(z0), EYE_Y, z0, SLANT, 0, 1, s, 0, -s * SLANT, 1); stretch(1, reach, 1); lid(m, h, s); }
        // the sun comes over the lower lid; what is still under it is left out by the lid's own light
        float up = smooth((t - 10) / 8) * open;
        if (up > 0.03f) {
            float r = 1.25f * up, y = EYE_Y - h * 1.35f + 0.42f * up;
            m.halo(beside(mid), y, mid, 0.9f, 3.0f * up, alpha(GOLD, 0.85f * on));
            stand(beside(mid), y, mid, 0, 1, 0, SLANT, 0, 1, r); stretch(0.46f, 1, 1); floor = EYE_Y - h * 0.93f; hot = 0.70f; light = 0xFFFFF3B4; show(m, GraceAModels.SUN, -1);
        }
        // small clouds on both sides, drifting slowly along
        for (int k = 0; k < 6; k++) {
            float f = 0.16f + 0.68f * frac(k * 0.382f + t * 0.0012f), wide = (float) Math.pow(sin(PI * f), 0.75f), g = smooth((open * wide - 0.35f) * 3), s = k % 2 == 0 ? 1 : -1; if (Math.abs(f - 0.5f) < 0.10f) f += f < 0.5f ? -0.08f : 0.08f;
            if (g > 0.03f) { stand(beside(NEAR + LONG * f) + s * (0.40f * wide + 0.06f), EYE_Y + (0.42f * (k % 3) - 0.52f) * h * wide, NEAR + LONG * f, 0, 1, 0, s, 0, -s * SLANT, (0.62f + 0.24f * rnd(k, 2)) * g); show(m, GraceAModels.CLOUD, -1); }
        }
        // its light: broad soft sheets that fall over the lower lid and run out over the ground, far across the line on one side
        if (pour > 0) for (int s = -1; s <= 1; s += 2) {
            float far = s < 0 ? 4.6f : 1.6f, gone = smooth((t - 33) / 10);
            for (int i = 0; i <= 12; i++) for (int j = 0; j <= 4; j++) {
                float f = i / 12f, g = j / 4f, z = NEAR + LONG * f, wide = Math.max(0, sin(PI * f)), run = smooth((t - 15.5f - 2.5f * Math.abs(f - 0.5f)) / 6) * g, x = beside(z) + s * (0.25f + far * run * wide), y = g == 0 ? EYE_Y - h * wide * 0.72f : Math.max(0.07f, (EYE_Y - h * wide * 0.8f) * (1 - g * 2.4f));
                dye(m, x, y, z, alpha(j == 0 ? SUN : j < 3 ? blend(SUN, ROSE, g) : ROSE, pour * wide * (0.80f + 0.20f * sin(f * 40 + t * 0.10f)) * (j == 0 ? 0.55f : j == 4 ? 0 : 0.70f - 0.35f * gone)));
            }
            m.net(SOFT, true, 5);
            for (int i = 0; i <= 12; i++) for (int j = 0; j <= 2; j++) { float f = i / 12f, wide = Math.max(0, sin(PI * f)), run = smooth((t - 15.5f - 2.5f * Math.abs(f - 0.5f)) / 6); dye(m, beside(NEAR + LONG * f) + s * (0.1f + far * 1.05f * run * wide * j / 2f), 0.05f, NEAR + LONG * f, alpha(j == 0 ? SUN : ROSE, pour * wide * (j == 2 ? 0 : 0.62f))); }
            m.net(SOFT, true, 3);
        }
        for (int k = 0, n = m.some(18, 9); k < n && pour > 0; k++) { float f = frac(t * 0.05f + rnd(k, 1)), z = NEAR + 1 + 13 * rnd(k, 2); m.sprite(k % 4 == 0 ? SPARK : SOFT, true, beside(z) - 0.4f - 3.6f * f, 0.25f + 1.1f * rnd(k, 3) * sin(PI * f) + 0.1f, z, k % 4 == 0 ? 0.28f : 0.09f, k, alpha(k % 2 == 0 ? WARM : ROSE, pour * sin(PI * f))); }
        // the thread before it opens, and its two ends
        float th = reach * (1 - 0.75f * smooth(open * 3));
        for (int i = 0; i <= 8; i++) { float f = i / 8f; m.point(beside(z0 + LONG * reach * f), EYE_Y, z0 + LONG * reach * f, 0.06f + 0.16f * sin(PI * f), alpha(WARM, th)); }
        m.ribbon(RIBBON, true, 3, -t * 0.08f);
        for (int s = 0; s < 2; s++) m.sprite(SPARK, true, beside(z0 + s * LONG * reach), EYE_Y, z0 + s * LONG * reach, 0.55f, 0.3f, alpha(WARM, reach * (1 - 0.6f * open)));
    }
    /** A lid of the horizon: its rim is modelled for an opening of one block and moves with the opening. */
    private static void lid(MagicMesh m, float h, int s) {
        // the model's x axis points up for one lid and down for the other; its bow is squeezed to the opening while its thickness stays
        float k = h; stretch(Math.max(0.10f, k), 1, 1); show(m, GraceAModels.LID, -1);
    }

    // ------------------------------------------------------------------ Undertow of Roots
    private static final float ZR = 8, POND = 6.7f;
    /** How high the water stands at {@code r} from the middle: flat at first; when it turns ({@code pull} 1) a wide low swell with a funnel in it that goes down to the ground. */
    private static float level(float r, float pull) { float f = r / POND; return 0.05f + pull * (f > 0.80f ? 0.66f * (1 - smooth((f - 0.80f) / 0.20f)) : 0.66f * (float) Math.pow(f / 0.80f, 1.35)); }
    /** The road into the middle: at 0 it is at the rim, at 1 in the funnel; before 0 it lies under the turf, after 1 it goes straight down. */
    private static void drift(float u, float from, float lift, float pull) {
        float in = clamp(u), r = mix(6.0f, 0.55f, in) + (u < 0 ? -u * 2.4f : 0), a = from + 3.4f * in * (0.55f + 0.45f * in) + (u < 0 ? u * 0.5f : 0);
        p[0] = cos(a) * r; p[2] = ZR + sin(a) * r; p[1] = level(r, pull) + lift + (u < 0 ? u * 5 : u > 1 ? (1 - u) * 6 : 0);
    }

    /** A pond spreads and begins to turn: its middle sinks to a dark funnel. Wet lotus roots, thick and thin, lie low in the water and are drawn in along the whirl from the rim, round leaves and closed buds slide in with them, and deep in the middle the flower shuts. */
    private static void roots(MagicMesh m, float t) {
        if (t <= 0 || t >= 58) return;
        float wet = smooth(t / 8) * (1 - smooth((t - 50) / 8)), pull = smooth((t - 7) / 13) * (1 - smooth((t - 47) / 10)), wide = POND * smooth(t / 9) / POND, turn = 0.020f * t + 0.045f * Math.max(0, t - 9);
        m.hold(ZR);
        // the water: dark in the funnel, green on its slope, light on the crest, gone where it runs out into the grass
        for (int i = 0; i <= 7; i++) for (int k = 0; k <= 20; k++) {
            float a = TAU * (k % 20) / 20, f = i == 0 ? 0 : i == 1 ? 0.12f : i == 2 ? 0.27f : i == 3 ? 0.45f : i == 4 ? 0.63f : i == 5 ? 0.79f : i == 6 ? 0.92f : 1.04f, r = POND * f, arm = 0.5f + 0.5f * sin(3 * a + 7 * f - turn * 3), rim = f * (1 + (i > 5 ? 0.05f * sin(a * 3 + 1) + 0.03f * sin(a * 5 + 2) : 0));
            int c = i == 0 ? 0xFF02080C : i == 1 ? blend(0xFF16323C, 0xFF02080C, pull) : i == 2 ? blend(0xFF1C4048, 0xFF071A20, pull) : i == 3 ? 0xFF14404A : i == 4 ? 0xFF226068 : i == 5 ? blend(0xFF2F6E70, 0xFF66B4A6, pull) : 0xFF2C6A62; if (i > 1 && i < 6) c = blend(c, 0xFF8AD0C0, 0.30f * pull * arm);
            dye(m, cos(a) * POND * rim * wide, i == 7 ? 0.02f : level(r, pull), ZR + sin(a) * POND * rim * wide, alpha(c, wet * (i == 7 ? 0 : 0.96f)));
        }
        m.net(SOFT, false, 21);
        // foam that is drawn in along the whirl
        for (int k = 0, n = m.some(9, 5); k < n && pull > 0; k++) {
            float go = frac(t * 0.032f + rnd(k, 1)), from = TAU * k / n + turn;
            for (int i = 0; i <= 6; i++) { float f = i / 6f; drift(0.11f + 0.84f * Math.max(0, go - 0.26f * f), from, 0.05f, pull); m.point(p[0], p[1], p[2], 0.05f + 0.15f * (1 - go), alpha(k % 3 == 0 ? 0xFFF6E2DA : 0xFFC2F0E2, 0.85f * wet * pull * sin(PI * clamp(f * 0.9f + 0.05f)) * clamp(go * 5) * clamp((1 - go) * 4))); }
            m.blade(RIBBON, true, 1, 0, 0, 1, 0.001f);
        }
        // the roots: seven thick ones, six thin ones between them
        for (int k = 0; k < 13; k++) {
            boolean thick = k < 7; float n = thick ? 7 : 6, start = thick ? 5 + 0.7f * (k * 3 % 7) : 7 + 0.6f * (k * 5 % 6), span = thick ? 0.62f : 0.75f, tip = 0.62f * ease((t - start) / 15) + 1.25f * smooth((t - start - 9) / 44) - 0.04f, from = TAU * ((thick ? k : k - 7) + (thick ? 0 : 0.5f)) / n + turn * 0.8f;
            if (tip < 0.02f || tip - span > 1.15f) continue;
            kn = 0;
            for (int i = 0; i < 12; i++) { float u = tip - span * (1 - i / 11f); drift(u, from, (thick ? -0.03f : 0.03f) + 0.05f * sin(i * 1.3f + t * 0.4f + k) * clamp((1 - u) * 3), pull); knot(p[0], p[1] - 1.5f * smooth((t - 48) / 9), p[2], (thick ? 1.05f : 1.15f) * (1 - 0.35f * clamp(u))); }
            frames(0, 1, 0); stand(0, 0, 0, 0, 1, 0, 0, 0, 1, 1); along = true; show(m, thick ? GraceAModels2.ROOT_LONG : GraceAModels2.ROOT_THIN, -1); kn = 0;
        }
        // leaves and shut buds that float in with them
        for (int k = 0; k < 11; k++) {
            boolean leaf = k < 6; float come = smooth((t - 3 - 0.5f * k) / 6), u = (leaf ? 0.05f + 0.22f * rnd(k, 5) : 0.10f + 0.30f * rnd(k, 6)) + 0.95f * (float) Math.pow(clamp((t - 9) / 41), 1.5), from = TAU * (leaf ? k / 6f : (k - 6) / 5f + 0.09f) + turn, size = come * (1 - smooth((u - 0.82f) / 0.2f)) * (1 - smooth((t - 46) / 7));
            if (size < 0.03f) continue;
            drift(u + 0.03f, from, 0.10f, pull); float ax = p[0], ay = p[1], az = p[2]; drift(u, from, 0.10f, pull); float x = p[0], y = p[1], z = p[2], r = len(x, 0, z - ZR), tilt = 0.55f * pull * (level(r + 0.2f, pull) - level(r - 0.2f, pull)) / 0.4f, ix = -x / r, iz = -(z - ZR) / r, spin = k * 1.7f + t * 0.06f;
            if (leaf) { stand(x, y + 0.04f, z, ix * tilt * 1.6f, 1, iz * tilt * 1.6f, cos(spin), 0, sin(spin), (0.80f + 0.30f * rnd(k, 7)) * size); show(m, GraceAModels2.LEAF_FLOAT, -1); }
            else { float l = Math.max(1e-3f, len(ax - x, ay - y, az - z)), lean = 0.35f + 0.75f * pull; stand(x, y + 0.12f, z, (ax - x) / l * lean, 1, (az - z) / l * lean, ix, 0, iz, 0.95f * size); show(m, GraceAModels2.BUD_SHUT, -1); }
        }
        // spray along the crest while it turns
        for (int k = 0, n = m.some(10, 5); k < n && pull > 0.1f; k++) { float e = frac(t * 0.06f + rnd(k, 8)), a = k * 2.4f + turn * 1.5f, r = 5.35f - 0.5f * e; m.sprite(SMOKE, false, cos(a) * r, level(r, pull) + 0.12f + 0.35f * e, ZR + sin(a) * r, 0.22f + 0.35f * e, a, alpha(0xFFB6E2D6, 0.6f * pull * wet * sin(PI * e))); }
        // the flower, deep in the middle: open while the water is still, it shuts as the undertow takes hold and is drawn down
        float bloom = smooth((t - 6) / 8), shut = smooth((t - 14) / 12), down = smooth((t - 43) / 11);
        if (bloom > 0.02f) {
            m.halo(0, 0.7f, ZR, 0.8f, 1.9f * bloom, alpha(ROSE, 0.6f * bloom * (1 - down)));
            for (int k = 0; k < 9; k++) {
                float a = TAU * k / 9 - 0.5f * turn, c = cos(a), s = sin(a), row = k % 2 == 0 ? 0 : 0.16f, lean = mix(1.10f - row, 0.30f - row * 0.6f, shut), r = mix(0.22f, 0.36f, shut);
                stand(c * r, 0.05f - 1.6f * (1 - bloom) - 2.0f * down, ZR + s * r, c * sin(lean), cos(lean), s * sin(lean), -c, 0.3f, -s, 0.86f * (0.4f + 0.6f * bloom)); bend = mix(0.30f, 0.95f, shut); hot = 0.10f * (1 - shut) + 0.25f * span(t, 19, 21, 22, 30); light = 0xFFFFE6C8; show(m, GraceAModels2.PETAL_LOW, -1);
            }
            if (shut < 0.95f) m.light(0, 0.55f, ZR, 0.8f, SUN, bloom * (1 - shut));
        }
        m.hold(-1);
    }

    // ------------------------------------------------------------------ Morning Bell
    /** Where the mouth of the bell hangs, its size, and how high the hook is over the mouth. */
    private static final float ZB = 8, MOUTH = 2.75f, BIG = 1.22f, HOOK = 3.12f;

    /** How far the bell swings now: slowly back, once through, and it settles. */
    private static float swing(float t) { return t < 16 ? 0 : t < 23 ? -0.44f * smooth((t - 16) / 7) : t < 28 ? mix(-0.44f, 0.36f, smooth((t - 23) / 5)) : 0.36f * cos((t - 28) * 0.42f) * (float) Math.exp(-(t - 28) * 0.075f); }

    /** A great lotus-flower bell of rose glass and gold comes down on a vine over the place, swings back once and rings once: the light falls out of its mouth and a low wave of sound runs outwards and lays the grass flat. */
    private static void bell(MagicMesh m, float t) {
        if (t <= 0 || t >= 62) return;
        m.hold(ZB);
        float down = ease((t - 0.5f) / 14.5f), leave = smooth((t - 49) / 11), a = swing(t), y = MOUTH + 6.5f * (1 - down) + 2.6f * leave, top = y + HOOK * BIG + 1.2f, on = smooth(t / 5), ring = t < 28 ? 0 : (float) Math.exp(-(t - 28) * 0.085f) * (1 - leave);
        float sx = sin(a), cx = cos(a), hx = sx * 1.2f, hy = top - 1.2f * cx, bx = sin(a * 1.15f), by = cos(a * 1.15f);                       // the vine swings from 1.2 above the hook, the bell a little more
        // the vine: from high above down to the hook, with leaves; its upper end thins out into the light
        for (int i = 0; i <= 8; i++) { float f = i / 8f, h = top + 4.6f * f; if (i == 0) knot(hx, hy - 0.10f, ZB, 0.085f); else knot(0.16f * sin(f * 6 + 0.4f) * f + hx * (1 - f) * (1 - f) * 0.5f, h, ZB + 0.16f * cos(f * 5) * f, 0.085f * (1 - 0.92f * f)); }
        stalk(m, 4, 0.1f);
        for (int k = 0; k < 5; k++) { float f = 0.10f + 0.15f * k, g = k * 2.4f + 0.6f, c = cos(g), s = sin(g); stand(0.10f * c, top + 4.6f * f, ZB + 0.10f * s, c, -0.15f, s, 0, 1, 0, 0.92f - 0.10f * k); bend = -0.5f + 0.1f * sin(t * 0.2f + k); seen = 1; show(m, GraceAModels.LEAFLET, -1); }
        m.sprite(SOFT, true, 0, top + 4.4f, ZB, 1.6f * on, 0, alpha(SUN, 0.7f * on * (1 - leave)));
        // the bell
        float ox0 = hx - bx * HOOK * BIG, oy0 = hy - by * HOOK * BIG, gx = ox0, gy = oy0;
        m.halo(hx - bx * 2.2f, hy - by * 2.2f, ZB, 1.6f, 3.6f + ring, alpha(ROSE, on * (0.45f + 0.35f * ring) * (1 - leave)));
        stand(gx, gy, ZB, bx, by, 0, 0, 0, 1, BIG); glass = 0xFFEE6A92; glass2 = 0xFFFFB6A4; body = 0.70f; hot = 0.18f * ring; light = 0xFFFFE0B8; seen = 1 - leave; show(m, GraceAModels.BELL, 0);
        stand(gx, gy, ZB, bx, by, 0, 0, 0, 1, BIG); hot = 0.25f * ring + 0.7f * smooth(leave * 3); light = SUN; seen = leave > 0.33f ? 1 - (leave - 0.33f) * 1.5f : 1; show(m, GraceAModels.BELL, 1);
        float late = swing(t - 1.6f), c2 = a * 1.15f + (t < 28 ? (late - a) * 1.5f : 0.42f * cos((t - 28) * 0.9f) * (float) Math.exp(-(t - 28) * 0.12f)), px = hx - bx * (HOOK - 2.2f) * BIG, py = hy - by * (HOOK - 2.2f) * BIG;     // the clapper hangs from the crown and comes after
        stand(px - sin(c2) * 2.2f * BIG, py - cos(c2) * 2.2f * BIG, ZB, sin(c2), cos(c2), 0, 0, 0, 1, BIG); hot = 0.4f * ring; light = 0xFFFFF0B8; seen = 1 - leave; show(m, GraceAModels.BELL, 2);
        m.light(gx + bx * 0.9f, gy + by * 0.9f, ZB, 1.2f, GOLD, on * (0.30f + 0.28f * ring) * (1 - leave));
        // it rings: the light falls out of its mouth
        float fall = ease((t - 26.6f) / 3.2f), glow = span(t, 26.6f, 28.4f, 38, 49);
        if (glow > 0) {
            for (int j = 0; j < 2; j++) {
                float wide = j == 0 ? 4.4f : 2.9f;
                for (int i = 0; i <= 4; i++) for (int k = 0; k <= 20; k++) {                                                      // soft shafts, brighter and dimmer round the cone, that turn very slowly
                    float f = i / 4f * fall, g = TAU * (k % 20) / 20 + 0.012f * t, shaft = 0.55f + 0.45f * sin(g * 5 + j * 2), r = (j == 0 ? 1.5f : 0.9f) * BIG + (wide - 1.5f) * f;
                    dye(m, gx * (1 - f) + cos(g) * r, Math.max(0.05f, gy * (1 - f)), ZB + sin(g) * r, alpha(j == 0 ? blend(SUN, ROSE, f) : blend(WARM, SUN, f), glow * shaft * (j == 0 ? 0.70f : 0.62f) * (i == 0 ? 0.5f : i == 4 ? 0 : 1 - 0.45f * f)));
                }
                m.net(SOFT, true, 21);
            }
            m.sign(SOFT, true, 0, 0.06f, ZB, 0, 1, 0, 5.6f * fall, 0, alpha(SUN, 0.85f * glow));
            for (int k = 0, n = m.some(16, 8); k < n; k++) { float f = frac(t * 0.045f + rnd(k, 1)), g = k * 2.4f, r = (0.4f + 3.4f * rnd(k, 2)) * (0.35f + 0.65f * f); m.sprite(k % 3 == 0 ? SPARK : SOFT, true, cos(g) * r, gy * (1 - f), ZB + sin(g) * r, k % 3 == 0 ? 0.32f : 0.10f, g, alpha(k % 2 == 0 ? WARM : ROSE, glow * sin(PI * f))); }
        }
        // the sound: one low swell that runs outwards, a softer one after it
        for (int j = 0; j < 2; j++) {
            float e = (t - 28 - 7 * j) / 15, r = 1.2f + 6.3f * ease(e), s = (1 - e) * (j == 0 ? 1 : 0.55f);
            if (e <= 0 || e >= 1) continue;
            for (int i = 0; i <= 3; i++) for (int k = 0; k <= 26; k++) { float g = TAU * (k % 26) / 26, o = r + (i == 0 ? -2.0f : i == 1 ? -0.55f : i == 2 ? -0.05f : 0.16f); o = Math.max(0.05f, o); dye(m, cos(g) * o, 0.06f + (i == 1 ? 0.34f : i == 2 ? 0.62f : 0) * s, ZB + sin(g) * o, alpha(i == 1 ? blend(ROSE, SUN, 0.5f) : i == 2 ? 0xFFFFDFA0 : ROSE, s * (i == 1 ? 0.55f : i == 2 ? 0.95f : 0))); }
            m.net(SOFT, false, 27);
        }
        // the grass that shows it
        for (int k = 0, n = m.some(34, 16); k < n; k++) {
            float g = k * 2.39996f, r = 1.0f + 0.92f * (float) Math.sqrt(k * 1.05f), up = smooth((t - 6 - 0.16f * k) / 7) * (1 - smooth((t - 50 - 0.12f * k) / 6)), e = t - 28 - 15 * (1 - (float) Math.cbrt(Math.max(0, 1 - (r - 1.2f) / 6.3f))), e2 = e - 7, flat = e <= 0 ? 0 : smooth(e / 1.6f) * (1 - smooth((e - 5) / 9)) * 1.25f + (e2 > 0 ? 0.35f * smooth(e2 / 2) * (1 - smooth((e2 - 2) / 8)) : 0), c = cos(g), s = sin(g);
            if (up < 0.05f) continue;
            float lean = 0.10f + flat; stand(c * r, -0.02f, ZB + s * r, c * sin(lean * 0.55f), cos(lean * 0.55f), s * sin(lean * 0.55f), c, 0, s, (0.85f + 0.5f * rnd(k, 6)) * up); bend = lean * 0.8f + 0.08f * sin(t * 0.25f + k); hot = 0.30f * flat * (1 - 0.3f * rnd(k, 7)); light = 0xFFFFE9A0; show(m, GraceAModels.GRASS, -1);
        }
        m.hold(-1);
    }

    // ------------------------------------------------------------------ Quiet Pond
    private static final float[] BATHERS = {2.9f, 0, 2.6f, -3.6f, 0, 1.4f, 0.8f, 0, -3.8f};
    private static final float SHORE = 5.7f;

    /** A still pond lies down round them, with stones along its shore and reeds, and it holds the sky of the morning. Two koi of light swim from one friend to the next; where one rises rings spread and the friend is mended. */
    private static void pond(MagicMesh m, float t) {
        if (t <= 0 || t >= 74) return;
        float lie = smooth((t - 1) / 13), dry = smooth((t - 63) / 10), on = lie * (1 - dry), r = SHORE * lie * (1 - 0.12f * dry), y = 0.06f;
        mirror(m, r, y, on, t);
        // the stones roll to their places one after the other
        for (int k = 0, n = m.some(21, 14); k < n; k++) {
            float a = TAU * k / n + 0.1f * sin(k * 7), g = smooth((t - 2 - 0.35f * (k * 7 % n)) / 6) * (1 - smooth((t - 62 - 0.2f * (k * 5 % n)) / 6)), o = SHORE + 0.12f * sin(k * 3.7f) + 0.8f * (1 - g), s = (0.72f + 0.42f * rnd(k, 3)) * (0.3f + 0.7f * g);
            if (g < 0.04f) continue;
            stand(cos(a) * o, -0.10f - 0.55f * (1 - g), sin(a) * o, 0.1f * sin(k), 1, 0.1f * cos(k * 2), -cos(a + 0.4f * sin(k * 5)), 0, -sin(a + 0.4f * sin(k * 5)), s); show(m, GraceAModels.STONE, -1);
        }
        for (int k = 0; k < 3; k++) {
            float a = k * 2.2f + 2.0f, g = ease((t - 7 - 2 * k) / 9) * (1 - smooth((t - 61 - k) / 8)), sway = 0.06f * sin(t * 0.13f + k * 2);
            if (g > 0.04f) { stand(cos(a) * (SHORE - 0.55f), -0.05f - 1.2f * (1 - g), sin(a) * (SHORE - 0.55f), sway, 1, sway * 0.6f, sin(k * 2.0f), 0, cos(k * 2.0f), (0.88f + 0.2f * rnd(k, 8)) * (0.5f + 0.5f * g)); show(m, GraceAModels.REEDS, -1); }
        }
        int n = there(m, BATHERS);
        for (int j = 0; j < 2; j++) koi(m, t, j, n, y, on);
        // the friends: each is mended again and again while the pond lies there
        for (int k = 0; k <= n; k++) {
            float x = k == n ? 0 : spot(m, BATHERS, k, 0), fy = k == n ? 0 : spot(m, BATHERS, k, 1), z = k == n ? 0 : spot(m, BATHERS, k, 2);
            mend(m, x, fy, z, (t - 19 - 1.5f * k) / 46, k, false, k % 2 == 0 ? ROSE : BLUE);
            for (int j = 0; j < 2; j++) { float e = frac((t - 19 - 1.5f * k) / 13 + j * 0.5f); if (t > 19 + 1.5f * k + 6.5f * j) ripple(m, x, y + 0.03f + fy, z, 0.35f + 1.25f * e, 0.10f, alpha(WHITE, 0.8f * on * (1 - e) * smooth(e * 5))); }
        }
    }
    /** The water: it mirrors the dawn that is not there yet: blue where you stand, rose and gold towards the far shore, with a path of sun and a few clouds, and it turns with you as a mirror does. */
    private static void mirror(MagicMesh m, float r, float y, float on, float t) {
        if (r < 0.05f || on < 0.01f) return;
        float ex = m.eye(0), ez = m.eye(2), l = Math.max(0.01f, len(ex, 0, ez)), dx = -ex / l, dz = -ez / l;                                  // away from you
        for (int i = 0; i <= 4; i++) for (int k = 0; k <= 18; k++) {
            float a = TAU * (k % 18) / 18, f = i / 4f, s = r * f, x = cos(a) * s, z = sin(a) * s, far = 0.5f - 0.5f * (x * dx + z * dz) / SHORE, side = Math.abs(x * dz - z * dx) / SHORE;       // 0 at the far shore
            far = 1 - far;
            int c = far < 0.35f ? blend(0xFF35559E, 0xFF6F7CC0, far / 0.35f) : far < 0.62f ? blend(0xFF6F7CC0, 0xFFE08FB0, (far - 0.35f) / 0.27f) : far < 0.85f ? blend(0xFFE08FB0, 0xFFFFB488, (far - 0.62f) / 0.23f) : blend(0xFFFFB488, 0xFFFFDC8E, (far - 0.85f) / 0.15f);
            dye(m, x, y, z, alpha(blend(c, 0xFFFFE7A8, 0.55f * clamp(1 - side * 4) * far), on * 0.94f));
        }
        m.net(SOFT, false, 19);
        for (int k = 0; k < 5; k++) { float f = -0.55f + 0.30f * k, s = (k % 2 == 0 ? 0.45f : -0.5f) + 0.1f * k - 0.15f, x = (dx * f + dz * s) * r * 0.9f, z = (dz * f - dx * s) * r * 0.9f; for (int i = 0; i <= 3; i++) { float g = i / 3f - 0.5f; m.point(x + dz * g * 2.6f, y + 0.012f + 0.003f * k, z - dx * g * 2.6f, 0.30f * (float) Math.sqrt(Math.max(0.02f, 1 - 4 * g * g)), alpha(k < 2 ? 0xFFF2C4D8 : 0xFFFFE6CC, 0.70f * on)); } m.blade(RIBBON, false, 0.6f, 0.13f * k, dx, 0, dz); }
        for (int i = 0; i <= 5; i++) { float f = i / 5f, g = mix(-0.2f, 0.93f, f); m.point(dx * g * r, y + 0.03f, dz * g * r, (0.18f + 0.42f * f) * lieOf(r), alpha(SUN, 0.85f * on * f * (i == 5 ? 0 : 1))); }
        m.blade(STREAK, true, 1.5f, t * 0.012f, dz, 0, -dx);
        float s = 0.62f; m.sign(SOFT, true, dx * r * s, y + 0.035f, dz * r * s, 0, 1, 0, 1.5f, 0, alpha(WARM, 0.8f * on)); m.sign(MOON, false, dx * r * s, y + 0.02f, dz * r * s, 0, 1, 0, 0.001f, 0, 0);
    }
    private static float lieOf(float r) { return clamp(r / SHORE); }
    /** The k-th place a koi swims to: turn and turn about a place of the open water and a friend. */
    private static void swims(MagicMesh m, int j, int k, int n) {
        float a = j * PI + k * 1.05f + 0.5f;
        if (n > 0 && k % 2 == 1) { int i = (k / 2 + j) % n; float x = spot(m, BATHERS, i, 0), z = spot(m, BATHERS, i, 2), l = Math.max(0.01f, len(x, 0, z)), c = Math.min(1, (SHORE - 1.3f) / l), s = j == 0 ? 0.75f : -0.75f; p[0] = x * c - z / l * s; p[1] = z * c + x / l * s; }
        else { p[0] = cos(a) * 3.1f; p[1] = sin(a) * 3.1f; }
    }
    private static final float[] SW = new float[8];
    /** A koi: along a soft line through its places; its whole body bends as it swims, and it leaps where a friend stands. */
    private static void koi(MagicMesh m, float t, int j, int n, float y, float on) {
        float come = smooth((t - 9 - 2 * j) / 5) * (1 - smooth((t - 62 - 2 * j) / 5));
        if (come < 0.03f) return;
        kn = 0;
        for (int i = 0; i < 7; i++) {                                                                                                // from the tail to the nose: where it was a moment ago
            float u = (t - 8 - 2 * j - (6 - i) * 0.62f) / 9 , f; int k = (int) Math.floor(u); f = u - k; k += 4;
            for (int c = 0; c < 4; c++) { swims(m, j, k - 1 + c, n); SW[c * 2] = p[0]; SW[c * 2 + 1] = p[1]; }
            float x = curve(SW[0], SW[2], SW[4], SW[6], f), z = curve(SW[1], SW[3], SW[5], SW[7], f), hop = k % 2 == 0 ? smooth((f - 0.62f) / 0.38f) : 1 - smooth(f / 0.38f);
            knot(x, y - 0.02f + (n > 0 ? 1.15f * hop * hop : 0) - 0.5f * (1 - come), z, 1);
        }
        for (int i = 1; i < 6; i++) { float s = 0.10f * sin(t * 0.75f - i * 0.9f + j) * (6 - i) / 5, dx = KX[i + 1] - KX[i - 1], dz = KZ[i + 1] - KZ[i - 1], l = Math.max(0.05f, len(dx, 0, dz)); KX[i] += dz / l * s; KZ[i] -= dx / l * s; }
        // the same length whatever its speed: pull the knots together towards the nose
        for (int i = 5; i >= 0; i--) { float dx = KX[i] - KX[i + 1], dy = KY[i] - KY[i + 1], dz = KZ[i] - KZ[i + 1], l = Math.max(1e-3f, len(dx, dy, dz)), k = 0.33f / l; KX[i] = KX[i + 1] + dx * k; KY[i] = KY[i + 1] + dy * k; KZ[i] = KZ[i + 1] + dz * k; }
        for (int i = 0; i < 7; i++) KR[i] = 1.45f * come;
        float mx = KX[3], my = KY[3], mz = KZ[3];
        frames(0, 1, 0); stand(0, 0, 0, 0, 1, 0, 0, 0, 1, 1); along = true; hot = 0.22f; light = 0xFFFFF2C8;
        m.sprite(SOFT, true, mx, my + 0.05f, mz, 1.45f * come, 0, alpha(j == 0 ? GOLD : ROSE, 0.62f * come));
        show(m, GraceAModels.KOI, -1);
        for (int i = 0; i < 7; i++) m.point(KX[i], y + 0.03f, KZ[i], 0.36f, alpha(j == 0 ? SUN : ROSE, 0.5f * come * sin(PI * i / 6f)));
        kn = 0;
        m.blade(SOFT, true, 0, 0.5f, 0.7f, 0, 0.7f);
        for (int i = 0; i < 3; i++) { float e = frac(t * 0.05f + i / 3f); ripple(m, mx, y + 0.02f, mz, 0.4f + 0.9f * e, 0.07f, alpha(WARM, 0.45f * come * (1 - e) * smooth(e * 5))); }
    }
    private static float curve(float a, float b, float c, float d, float f) { return 0.5f * (2 * b + (c - a) * f + (2 * a - 5 * b + 4 * c - d) * f * f + (3 * b - a - 3 * c + d) * f * f * f); }

    // ------------------------------------------------------------------ The Hour Before Sunrise
    private static final float EDGE = 12f;
    /** What stands round the field: 0 willow, 1 pavilion, 2 lantern; its turn, how far out, its size. */
    private static final float[] GARDEN = {0, 0.55f, 11.2f, 1.05f, 1, 1.75f, 11.6f, 1.10f, 0, 2.95f, 11.0f, 0.95f, 0, 5.05f, 11.4f, 1.15f, 2, 1.12f, 9.4f, 1.15f, 2, 2.35f, 9.6f, 1.05f, 2, 3.55f, 9.3f, 1.2f, 2, 4.35f, 9.8f, 1.1f, 2, 5.65f, 9.5f, 1.05f, 2, 6.25f, 9.9f, 1.15f};

    /** The rows of the night's wall: their height, and how much of the night is there. */
    private static final float[] SKY_H = {-0.1f, 0.9f, 2.4f, 4.4f, 6.4f, 8.2f, 9.9f, 11.5f}, SKY_ON = {0.80f, 0.88f, 0.90f, 0.84f, 0.62f, 0.34f, 0.12f, 0};
    /** How much of the night's wall is there in the direction {@code a}: all of it where you look straight at its inner side, nothing where you see it edge-on or from behind. */
    private static float sight(MagicMesh m, float a) { float c = cos(a), s = sin(a), dx = c * 12.4f - m.eye(0), dz = s * 12.4f - m.eye(2); return smooth(((dx * c + dz * s) / Math.max(0.5f, len(dx, 0, dz)) - 0.04f) / 0.92f); }

    /** The domain. Her lotus sigil writes itself; night comes down round the field and with it the black shapes of a garden: willows, a pavilion, stone lanterns that light up. Mist lies on the ground, the stars do not move, nothing does. One after the other the lanterns go out, and the first line of gold runs along the edge of the night. */
    private static void hour(MagicMesh m, float t) {
        if (t <= 0 || t >= 100) return;
        float night = smooth((t - 3) / 22) * (1 - smooth((t - 88) / 11)), sun = smooth((t - 74) / 15), held = span(t, 38, 40, 41, 52);
        // the ground of the night: dark as far as the wall of it stands, and it runs out softly beyond
        for (int i = 0; i <= 4; i++) for (int k = 0; k <= 20; k++) { float a = TAU * (k % 20) / 20, f = i == 0 ? 0 : i == 1 ? 0.5f : i == 2 ? 0.88f : i == 3 ? 1.05f : 1.30f, r = EDGE * f * (0.25f + 0.75f * smooth((t - 3) / 18)); dye(m, cos(a) * r, 0.03f, sin(a) * r, alpha(blend(0xFF141B48, 0xFF070A20, f), night * (i == 4 ? 0 : i == 3 ? 0.80f : 0.88f))); }
        m.net(SOFT, false, 21);
        // the night behind the garden: only the far side of it is drawn, so it never stands between you and the field. It thins out towards its sides, its uneven top and its foot, so that it has no border from any place, also not from outside
        for (int k = 0; k < 30; k++) {
            float a = TAU * k / 30, b = TAU * (k + 1) / 30; if (sight(m, a) <= 0 && sight(m, b) <= 0) continue;
            for (int i = 0; i < 8; i++) for (int e = 0; e < 2; e++) {
                float g = e == 0 ? a : b, h = SKY_H[i] * (i < 3 ? 1 : 1 + 0.05f * sin(g * 4 + 0.8f) + 0.05f * sin(g * 7 + 2.1f)), r = 12.7f - 0.10f * h, v = SKY_H[i] / 11.5f, u = v * 3; int c = u < 0.55f ? blend(blend(0xFF1A2460, 0xFFE58A9A, sun), blend(0xFF141C50, 0xFF7A5CA8, sun * 0.9f), u / 0.55f) : blend(blend(0xFF141C50, 0xFF7A5CA8, sun * 0.9f), blend(0xFF0C1138, 0xFF2A3C88, sun * 0.7f), (u - 0.55f) / 1.1f);
                dye(m, cos(g) * r, h, sin(g) * r, alpha(c, night * SKY_ON[i] * (float) Math.pow(sight(m, g), 1 + 2 * v)));
            }
            m.net(SOFT, false, 2);
        }
        for (int k = 0, n = m.some(44, 20); k < n; k++) { float a = k * 2.39996f, h = 2.8f + 6.2f * rnd(k, 1), r = 12.2f - 0.55f * (h - 2.8f), c = cos(a), s = sin(a), on = smooth((t - 10 - 14 * rnd(k, 2)) / 6) * (1 - smooth((t - 78 - 12 * rnd(k, 3)) / 6)) * (0.10f + 0.90f * sight(m, a)); m.sprite(k % 4 == 0 ? SPARK : SOFT, true, c * r, h, s * r, k == 0 ? 1.0f : k % 4 == 0 ? 0.42f + 0.2f * rnd(k, 5) : 0.11f, 0, alpha(k % 5 == 0 ? 0xFFFFE4C0 : 0xFFDCE8FF, on)); }
        // her sigil
        float sign = smooth(t / 5) * (1 - 0.45f * smooth((t - 30) / 10) + 0.45f * held);
        m.sigil(SIGN_GRACEA, 0, 0.07f, 0, 0, 1, 0, 6.6f, Math.min(t, 40) * 0.006f, 0.035f, clamp(t / 27), clamp((t - 84) / 13), alpha(blend(ROSE, GOLD, 0.35f), 0.98f * sign), alpha(blend(SUN, WARM, 0.3f), 0.98f * sign));
        if (held > 0) { m.sign(SOFT, true, 0, 0.09f, 0, 0, 1, 0, 11, 0, alpha(0xFF7C9CF0, 0.75f * held)); for (int k = 0; k < 8; k++) { float a = TAU * k / 8 + 0.2f; for (int i = 0; i <= 4; i++) { float f = i / 4f, r = 7.4f; m.point(cos(a) * r, 0.05f + 4.2f * f * smooth((t - 38) / 3), sin(a) * r, 0.42f, alpha(blend(0xFFA8BEFF, ROSE, f), 0.70f * held * (1 - f) * smooth(f * 4 + 0.3f))); } m.ribbon(RIBBON, true, 1, 0.2f * k); } }
        // the garden
        int lamp = 0;
        for (int k = 0; k < GARDEN.length / 4; k++) {
            int kind = (int) GARDEN[k * 4]; float a = GARDEN[k * 4 + 1], r = GARDEN[k * 4 + 2], x = cos(a) * r, z = sin(a) * r, size = GARDEN[k * 4 + 3], from = kind == 2 ? 20 + 1.6f * (k - 4) : 9 + 3 * k, up = ease((t - from) / 11) * (1 - smooth((t - 86 - 0.7f * k) / 7)), high = kind == 0 ? 6 : kind == 1 ? 6.2f : 2.4f;
            if (up < 0.02f) continue;
            stand(x, -high * size * (1 - up), z, 0, 1, 0, -cos(a), 0, -sin(a), size); hot = 0.62f - 0.20f * sun; light = blend(0xFF0A0D26, 0xFF4A2F5C, sun);
            show(m, kind == 0 ? GraceAModels.WILLOW : kind == 1 ? GraceAModels.PAVILION : GraceAModels.LANTERN, kind == 2 ? 0 : -1);
            if (kind == 2) {
                float dead = 50 + 4.6f * lamp++, on = smooth((t - from - 8) / 4) * (1 - smooth((t - dead) / 2.5f)), y = 1.34f * size - high * size * (1 - up);
                stand(x, -high * size * (1 - up), z, 0, 1, 0, -cos(a), 0, -sin(a), size); hot = 0; if (on < 0.5f) { hot = 1 - on * 2; light = 0xFF2A3058; } show(m, GraceAModels.LANTERN, 1);
                if (on > 0) { m.sprite(SOFT, true, x, y, z, 1.9f, 0, alpha(GOLD, 0.85f * on)); m.sprite(SOFT, true, x, y, z, 0.6f, 0, alpha(WARM, on)); m.sign(SOFT, true, x, 0.06f, z, 0, 1, 0, 2.3f, 0, alpha(GOLD, 0.6f * on)); }
                float smoke = (t - dead) / 14;
                if (smoke > 0 && smoke < 1) { for (int i = 0; i <= 5; i++) { float f = i / 5f; m.point(x + 0.16f * sin(f * 6 + k) * f, y + 0.5f + 2.2f * f * ease(smoke), z + 0.12f * cos(f * 5 + k) * f, 0.12f + 0.12f * f, alpha(0xFFB9C4EE, 0.8f * (1 - smoke) * sin(PI * clamp(0.1f + 0.85f * f)))); } m.ribbon(RIBBON, false, 1, 0); }
            }
        }
        // mist, lying quite still
        float mist = smooth((t - 16) / 14) * (1 - smooth((t - 86) / 12));
        for (int k = 0, n = m.some(20, 10); k < n && mist > 0; k++) { float a = k * 2.39996f, r = 3.6f + 6.8f * rnd(k, 11); m.sprite(CLOUD, false, cos(a) * r, 1.0f + 0.25f * rnd(k, 12), sin(a) * r, 1.3f + 0.5f * rnd(k, 13), 0.15f * sin(k), alpha(blend(0xFF8C9CD8, 0xFFFFC4C0, 0.8f * sun), 0.42f * mist)); }
        // the first line of the day
        if (t > 72) {
            float e = ease((t - 72) / 13), fade = 1 - smooth((t - 91) / 9);
            for (int j = 0; j < 2; j++) { for (int i = 0; i <= 30; i++) { float a = PI * 0.5f + (i / 15f - 1) * PI * e, r = 12.3f; m.point(cos(a) * r, 0.42f, sin(a) * r, (j == 0 ? 1.15f : 0.20f) * (0.35f + 0.65f * sin(PI * clamp(0.02f + i / 31f))) , alpha(j == 0 ? GOLD : WARM, fade * (j == 0 ? 0.8f : 1))); } m.ribbon(j == 0 ? SOFT : RIBBON, true, j == 0 ? 0 : 8, j == 0 ? 0.5f : -t * 0.03f); }
            if (e < 0.98f) for (int s = -1; s <= 1; s += 2) { float a = PI * 0.5f + s * PI * e; m.sprite(SPARK, true, cos(a) * 12.3f, 0.45f, sin(a) * 12.3f, 1.3f, 0.2f, WARM); }
        }
    }
}
