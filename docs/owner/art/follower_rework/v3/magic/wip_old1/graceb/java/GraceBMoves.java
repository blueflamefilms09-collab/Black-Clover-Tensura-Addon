package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;
import static com.newuniverse.nusmp.vfx.client.follower.magic.GraceBModels.*;

/**
 * The magic of the Grace of the First Dawn, second half: Hands That Carry the Morning, Every Wound Before Sunrise, No Night Without Morning. Every attack has its own solid thing ({@link GraceBModels} from Blender) and light, mist or water that
 * flows round it. None opens with a sigil. Nothing is allocated while drawing. Render thread only.
 */
final class GraceBMoves {
    private static final int WHITE = 0xFFFFFFFF, CREAM = 0xFFFFF1D4, GOLD = 0xFFFFC04A, AMBER = 0xFFF08A2C, ROSE = 0xFFFF9FB8, DEEP = 0xFFC8406E, ICE = 0xFFA8E4F6, LILAC = 0xFFC9A6F0, NIGHT_BLUE = 0xFF141A48, POND = 0xFF2C5C9C, MIST = 0xFFFFD9A8;
    private static final int KIT = KIT_GRACEB;
    private static final float TAU = 6.2832f, PI = 3.1416f;

    private GraceBMoves() {}

    static final java.util.Set<String> MOVES = java.util.Set.of("firstdawn_one_petal_each", "firstdawn_crown_of_cut_glass", "firstdawn_wings_drawn_close", "firstdawn_slow_sunrise", "firstdawn_lantern_for_the_lost",
            "firstdawn_season_of_falling_petals", "firstdawn_stillness_of_the_pond", "firstdawn_the_dawn_waits_for_you", "firstdawn_nightfall_undone", "firstdawn_arms_of_the_morning");

    static boolean draw(String move, MagicMesh m, float t) {
        switch (move) {
            case "firstdawn_one_petal_each" -> petals(m, t);
            case "firstdawn_crown_of_cut_glass" -> crown(m, t);
            case "firstdawn_wings_drawn_close" -> wings(m, t);
            case "firstdawn_slow_sunrise" -> sunrise(m, t);
            case "firstdawn_lantern_for_the_lost" -> lanterns(m, t);
            case "firstdawn_season_of_falling_petals" -> season(m, t);
            case "firstdawn_stillness_of_the_pond" -> pond(m, t);
            case "firstdawn_the_dawn_waits_for_you" -> gate(m, t);
            case "firstdawn_nightfall_undone" -> nightfall(m, t);
            case "firstdawn_arms_of_the_morning" -> arms(m, t);
            default -> { return false; }
        }
        return true;
    }

    // ------------------------------------------------------------------ what all of them are made of
    private static final float[] A = new float[3], B = new float[3], N = new float[3], P = new float[4], Q = new float[4], F = new float[3], G = new float[3];
    private static float len(float x, float y, float z) { return (float) Math.sqrt(x * x + y * y + z * z); }

    /** Two directions across a third, all of length 1: {@link #N} along it, {@link #A} level if it can be, {@link #B} = N x A. */
    private static void across(float x, float y, float z) {
        float l = len(x, y, z);
        if (l < 1e-5f) { x = z = 0; y = l = 1; }
        N[0] = x / l; N[1] = y / l; N[2] = z / l;
        float ax = N[2], ay = 0, az = -N[0], h = len(ax, 0, az);
        if (h < 0.05f) { float d = N[0]; ax = 1 - d * N[0]; ay = -d * N[1]; az = -d * N[2]; h = len(ax, ay, az); }
        A[0] = ax / h; A[1] = ay / h; A[2] = az / h;
        B[0] = N[1] * A[2] - N[2] * A[1]; B[1] = N[2] * A[0] - N[0] * A[2]; B[2] = N[0] * A[1] - N[1] * A[0];
    }
    /** A model with its foot at a place and its y axis along a direction, turned by {@code turn} round it. */
    private static void put(MagicMesh m, Props.Model d, float x, float y, float z, float dx, float dy, float dz, float turn, float scale, float hot, int light, float gone) {
        across(dx, dy, dz);
        float c = cos(turn), s = sin(turn);
        Props.thing(m, KIT, d, x, y, z, N[0], N[1], N[2], A[0] * c + B[0] * s, A[1] * c + B[1] * s, A[2] * c + B[2] * s, scale, -99, 99, 1, hot, light, gone);
    }
    /** A model that stands upright; its x axis points {@code turn} round (0 = along +x, a quarter = along -z). */
    private static void stand(MagicMesh m, Props.Model d, float x, float y, float z, float turn, float scale, float hot, int light, float gone) {
        Props.thing(m, KIT, d, x, y, z, 0, 1, 0, cos(turn), 0, -sin(turn), scale, -99, 99, 1, hot, light, gone);
    }
    /** A model whose y axis lies along one direction and whose z axis (the side it shows) turns to another as far as it can. */
    private static void face(MagicMesh m, Props.Model d, float x, float y, float z, float dx, float dy, float dz, float zx, float zy, float zz, float scale, float hot, int light, float gone) {
        if (!side(dx, dy, dz, zx, zy, zz)) { put(m, d, x, y, z, dx, dy, dz, 0, scale, hot, light, gone); return; }
        Props.thing(m, KIT, d, x, y, z, N[0], N[1], N[2], A[0], A[1], A[2], scale, -99, 99, 1, hot, light, gone);
    }
    /** {@link #N} = the first direction, {@link #A} = the model's x axis when its z axis looks to the second one. */
    private static boolean side(float dx, float dy, float dz, float zx, float zy, float zz) {
        float l = Math.max(1e-5f, len(dx, dy, dz));
        N[0] = dx / l; N[1] = dy / l; N[2] = dz / l;
        A[0] = N[1] * zz - N[2] * zy; A[1] = N[2] * zx - N[0] * zz; A[2] = N[0] * zy - N[1] * zx;
        l = len(A[0], A[1], A[2]);
        if (l < 1e-4f) return false;
        A[0] /= l; A[1] /= l; A[2] /= l;
        return true;
    }

    /**
     * The same models as clear water or light: every face is see-through in {@code body}, thicker where it turns away from you, with {@code rim} light along the outline. Upright, turned by {@code turn}, {@code wide} and {@code high} times its size;
     * {@code left} 1..0 = how much of it is still there.
     */
    private static void clear(MagicMesh m, Props.Model d, float x, float y, float z, float turn, float wide, float high, int body, int rim, float left) {
        if (left <= 0.01f || wide <= 0.01f) return;
        float c = cos(turn) * wide, s = sin(turn) * wide, ex = m.eye(0), ey = m.eye(1), ez = m.eye(2);
        for (int i = 0; i < d.faces; i++) {
            for (int k = 0; k < 4; k++) { float px = d.at[i * 12 + k * 3], py = d.at[i * 12 + k * 3 + 1], pz = d.at[i * 12 + k * 3 + 2]; W[k * 3] = x + c * px + s * pz; W[k * 3 + 1] = y + high * py; W[k * 3 + 2] = z - s * px + c * pz; }
            float ax = W[6] - W[0], ay = W[7] - W[1], az = W[8] - W[2], bx = W[9] - W[3], by = W[10] - W[4], bz = W[11] - W[5], nx = ay * bz - az * by, ny = az * bx - ax * bz, nz = ax * by - ay * bx, l = len(nx, ny, nz);
            if (l < 1e-7f) continue;
            float vx = ex - W[0], vy = ey - W[1], vz = ez - W[2], f = (nx * vx + ny * vy + nz * vz) / (l * Math.max(1e-3f, len(vx, vy, vz)));
            if (f <= 0) continue;
            float edge = (1 - f) * (1 - f), glint = Math.max(0, (nx * 0.36f + ny * 0.78f - nz * 0.51f) / l); glint *= glint; glint *= glint;
            int col = alpha(blend(body, rim, clamp(0.85f * edge + 0.7f * glint)), left * clamp(0.42f + 0.55f * edge + 0.4f * glint));
            for (int j = 0; j < 4; j++) { int k = j < 2 ? j : 5 - j; float up = d.at[i * 12 + k * 3 + 1]; m.node(W[k * 3], W[k * 3 + 1], W[k * 3 + 2], 0.5f, 0.5f, blend(col, alpha(rim, left * 0.95f), clamp(up * 0.45f))); }
            m.net(SOFT, false, 2);
        }
    }
    private static final float[] W = new float[12];

    /** A coordinate of the k-th friend or foe: the game's, or the example's. */
    private static float spot(MagicMesh m, float[] own, int k, int axis) { return m.places < 0 ? own[k * 3 + axis] : m.place[k * 3 + axis]; }
    /** Too far, then back: how a heavy thing comes to rest. */
    private static float settle(float x) { x = clamp(x) - 1; return 1 + 2.4f * x * x * x + 1.4f * x * x; }
    /** A soft heap of mist. */
    private static void puff(MagicMesh m, int k, float x, float y, float z, float half, float turn, int argb, float on) { if (on > 0.01f) m.sprite(k % 2 == 0 ? SMOKE : CLOUD, false, x, y, z, half, turn, alpha(argb, on)); }
    /** Haze without an outline: what a great thing reaches out of. */
    private static void haze(MagicMesh m, float x, float y, float z, float half, int argb, float on) { if (on > 0.01f) m.sprite(SOFT, false, x, y, z, half, 0, alpha(argb, on)); }
    /** Little lights that lift from a place. {@code e} 0..1. */
    private static void motes(MagicMesh m, float x, float y, float z, float reach, float rise, float e, int n, int salt, int argb) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, k = m.some(n, 2); i < k; i++) { float a = i * 2.4f + salt, r = reach * (0.3f + 0.7f * rnd(i, salt)) * ease(e * 1.4f), h = e * rise * (0.4f + 0.6f * rnd(i, salt + 5)); m.sprite(SPARK, true, x + cos(a) * r, y + h, z + sin(a) * r, 0.16f + 0.10f * rnd(i, salt + 9), a, alpha(i % 3 == 0 ? WHITE : argb, sin(PI * e))); }
    }

    // ------------------------------------------------------------------ One Petal Each
    /** Friends when there is no game: the ALLIES of the pose files. */
    private static final float[] FRIENDS = {3.2f, 0, 1.8f, -3.3f, 0, 2.3f, 1.3f, 0, -3.6f};
    private static final int RING_A = 8, RING_B = 7, RING_C = 5;

    /** A lotus stands on her open hands; its petals let go one at a time, sail over like little boats on the air and fold themselves over a wound. */
    private static void petals(MagicMesh m, float t) {
        if (t <= 0 || t >= 56) return;
        int friends = m.places < 0 ? 3 : m.places == 0 ? 1 : Math.min(4, m.places), go = m.places == 0 ? 3 : friends * 2;
        float in = smooth(t / 5), out = smooth((t - 45) / 10), open = settle((t - 2) / 10) * (1 - 0.9f * out), size = 1.02f * (0.45f + 0.55f * in) * (1 - 0.6f * out), cy = 1.06f + 0.05f * sin(t * 0.15f), cz = 0.74f, gone = smooth((t - 48) / 7);
        m.halo(0, cy + 0.25f, cz, 0.5f, 1.7f * in * (1 - out), alpha(AMBER, 0.45f));
        stand(m, POD, 0, cy, cz, t * 0.012f, size, 0.35f + 0.3f * gone, GOLD, gone);
        m.light(0, cy + 0.22f, cz, 0.45f * in * (1 - gone), GOLD, 0.7f);
        for (int i = 0; i < RING_A + RING_B + RING_C; i++) {
            int row = i < RING_A ? 0 : i < RING_A + RING_B ? 1 : 2, k = row == 0 ? i : row == 1 ? i - RING_A : i - RING_A - RING_B, n = row == 0 ? RING_A : row == 1 ? RING_B : RING_C;
            float a = TAU * (k + row * 0.5f) / n + t * 0.012f, lean = mix(0.12f, row == 0 ? 1.42f : row == 1 ? 1.02f : 0.55f, open) + 0.03f * sin(t * 0.2f + i), s = size * (row == 0 ? 0.98f : row == 1 ? 0.86f : 0.70f);
            int turn = row == 0 ? k * 3 % RING_A : 99;                                                 // the order in which the lowest petals let go
            float off = t - release(turn, go);
            if (turn < go && off > 0) { boat(m, t, turn, go, friends, off, a, cy, cz, s); continue; }
            if (turn < go) lean += 0.22f * smooth((off + 3) / 3);                                       // it bows before it goes
            petal(m, cos(a), sin(a), 0.10f * size, cy + 0.03f, cz, lean, s, 0.34f + 0.5f * gone, gone);
        }
    }
    private static float release(int k, int go) { return 8.5f + 20f * k / Math.max(1, go - 1); }
    private static void petal(MagicMesh m, float ca, float sa, float r, float y, float cz, float lean, float s, float hot, float gone) {
        float sl = sin(lean), cl = cos(lean);
        face(m, PETAL, ca * r, y, cz + sa * r, ca * sl, cl, sa * sl, -ca * cl, sl, -sa * cl, s, hot, 0xFFFFE6D8, gone);
    }
    /** One petal on its way ({@code u} ticks since it let go), then on the wound. */
    private static void boat(MagicMesh m, float t, int k, int go, int friends, float u, float a, float cy, float cz, float s0) {
        int f = k % friends;
        float fx = m.places == 0 ? 0 : spot(m, FRIENDS, f, 0), fy = m.places == 0 ? 0 : spot(m, FRIENDS, f, 1), fz = m.places == 0 ? 0 : spot(m, FRIENDS, f, 2), d = len(fx, 0, fz), wx = d < 0.3f ? 0 : -fx / d, wz = d < 0.3f ? 1 : -fz / d, turn = (k / friends) * 1.25f - 0.6f, c = cos(turn), s = sin(turn), ox = wx * c - wz * s, oz = wx * s + wz * c;
        float ex = fx + ox * 0.62f, ey = fy + 1.05f, ez = fz + oz * 0.62f;
        if (u < 9.5f) {
            float g = u / 9.5f;
            sail(g, a, k, cy, cz, ex, ey, ez, F); sail(Math.min(1, g + 0.03f), a, k, cy, cz, ex, ey, ez, G);
            if (g > 0.97f) { G[0] = F[0] - ox; G[1] = F[1]; G[2] = F[2] - oz; }
            float hx = G[0] - F[0], hy = (G[1] - F[1]) * 0.6f, hz = G[2] - F[2], l = Math.max(1e-4f, len(hx, hy, hz)), big = mix(s0, 1.45f, smooth(g * 1.5f)), rock = 0.35f * sin(u * 0.9f + k) * (1 - g);
            hx /= l; hy /= l; hz /= l;
            face(m, PETAL, F[0] - hx * 0.45f * big, F[1] - hy * 0.45f * big, F[2] - hz * 0.45f * big, hx, hy, hz, -hz * rock, 1, hx * rock, big, 0.36f, 0xFFFFE6D8, 0);
            m.light(F[0], F[1] + 0.12f, F[2], 0.42f, GOLD, 0.9f);
            for (int o = 0; o < 3; o++) {                                    // the wake it leaves on the air: two rose lines that drift apart and a warm one between
                float side = (o - 1) * 0.30f;
                for (int q = 0; q <= 7; q++) {
                    float b = Math.max(0, g - 0.055f * (7 - q)), w = (7 - q) / 7f; sail(b, a, k, cy, cz, ex, ey, ez, P);
                    m.point(P[0] - hz * side * (0.5f + w), P[1] - 0.04f + 0.05f * sin(q * 1.3f - t * 0.5f), P[2] + hx * side * (0.5f + w), (o == 1 ? 0.15f : 0.07f) * (0.3f + 0.7f * q / 7f), alpha(o == 1 ? AMBER : DEEP, 0.85f * q / 7f));
                }
                m.ribbon(o == 1 ? RIBBON : STREAK, o == 1, 0.8f, -t * 0.03f);
            }
            return;
        }
        float e = (u - 9.5f) / 15;
        if (e >= 1) return;
        float fold = 1.05f * smooth(e * 2.6f), gone = smooth((e - 0.55f) / 0.45f), foot = 0.80f;       // it stands before the breast and lays both halves round it
        for (int h = -1; h <= 1; h += 2) {
            float cf = cos(fold), sf = sin(fold), sx = oz, sz = -ox;                                        // its x axis; z looks to the wound
            sx = -sx; sz = -sz;
            float xx = sx * cf - h * ox * sf, xz = sz * cf - h * oz * sf;
            Props.thing(m, KIT, h < 0 ? HALF_L : HALF_R, ex - ox * 0.02f, ey - foot, ez - oz * 0.02f, 0, 1, 0, xx, 0, xz, 1.55f, -9, 9, 1, 0.30f + 0.7f * smooth(e * 1.6f), 0xFFFFD9C0, gone);
        }
        float flash = span(e, 0, 0.18f, 0.4f, 1);
        m.halo(ex, ey, ez, -0.15f, 0.95f * flash, alpha(ROSE, 0.6f)); m.light(ex + ox * 0.12f, ey, ez + oz * 0.12f, 0.45f * flash, GOLD, 0.8f);
        motes(m, fx, fy + 0.5f, fz, 0.7f, 1.6f, e, 6, k, GOLD);
    }
    /** Where a petal sails: up out of the flower, over in a soft bend, down to the breast. */
    private static void sail(float g, float a, int k, float cy, float cz, float ex, float ey, float ez, float[] o) {
        float e = g * g * (3 - 2 * g), bow = sin(PI * g), way = k % 2 == 0 ? 0.55f : -0.55f, sx = cos(a) * 0.4f, sz = cz + sin(a) * 0.4f, dx = ex - sx, dz = ez - sz;
        o[0] = mix(sx, ex, e) - dz * way * bow * 0.35f; o[1] = mix(cy + 0.1f, ey, e) + 0.75f * bow + 0.10f * sin(g * 9 + k); o[2] = mix(sz, ez, e) + dx * way * bow * 0.35f;
    }

    // ------------------------------------------------------------------ Crown of Cut Glass
    /** Foes when there is no game: the FOES of the pose files. */
    private static final float[] FOES = {-3.2f, 0, 10.5f, 0.4f, 0, 13, 3.6f, 0, 10, 0.9f, 0, 8};
    private static final float CROWN_Y = 3.45f;

    /** Her crown lifts off, grows and turns once above her with the dawn broken in its eight facets; they tip over, take aim and drive into the foes like daggers of glass. */
    private static void crown(MagicMesh m, float t) {
        if (t <= 0 || t >= 48) return;
        int foes = m.places < 0 ? 4 : m.places == 0 ? 1 : Math.min(4, m.places);
        float up = smooth((t - 1) / 7), back = smooth((t - 34) / 11), high = up * (1 - back), cy = mix(2.10f, CROWN_Y, high), cz = mix(-0.32f, 0, high), r = mix(0.56f, 1.70f, high), spin = TAU * smooth((t - 2) / 12) + 0.39f, ax = 0, ay = sin(1.5708f * high), az = cos(1.5708f * high);
        float left = 1 - smooth((t - 44) / 4);
        across(ax, Math.max(0.0001f, ay), az);
        float bx = A[0], by = A[1], bz = A[2], dx = B[0], dy = B[1], dz = B[2];                             // the plane of the ring
        float c0 = cos(spin), s0 = sin(spin);
        Props.thing(m, KIT, CIRCLET, 0, cy, cz, N[0], N[1], N[2], bx * c0 + dx * s0, by * c0 + dy * s0, bz * c0 + dz * s0, r, -9, 9, 1, 0.15f, GOLD, 1 - left);
        float nx = N[0], ny = N[1], nz = N[2], glow = span(t, 2, 7, 13, 17);
        m.halo(0, cy + 0.3f, cz, 0.6f, 3.2f * glow, alpha(AMBER, 0.38f));
        for (int i = 0; i < 8; i++) {
            float a = TAU * i / 8 + spin, ca = cos(a), sa = sin(a), ox = bx * ca + dx * sa, oy = by * ca + dy * sa, oz = bz * ca + dz * sa, px = ox * r, py = cy + oy * r, pz = cz + oz * r;
            float lay = 0.10f + 0.80f * high, ux = mix(ox, nx, lay), uy = mix(oy, ny, lay), uz = mix(oz, nz, lay), size = mix(0.42f, 2.15f, up);
            int f = i % foes;
            float fx = m.places == 0 ? 0 : spot(m, FOES, f, 0), fy = m.places == 0 ? 0 : spot(m, FOES, f, 1), fz = m.places == 0 ? 11 : spot(m, FOES, f, 2), j = i / foes, tx = fx + 0.22f * sin(i * 2.6f), ty = fy + 1.25f - 0.34f * (j % 3), tz = fz - 0.1f, hit = 18 + 0.8f * (i / foes), gone = hit - 4.2f - 0.12f * i;
            float wx = tx - px, wy = ty - py, wz = tz - pz, wl = Math.max(0.1f, len(wx, wy, wz));
            wx /= wl; wy /= wl; wz /= wl;
            if (t < gone) {                                                    // on the ring: it stands, then tips over to its foe
                float aim = smooth((t - 9.5f) / 3.5f);
                ux = mix(ux, wx, aim); uy = mix(uy, wy, aim) + 0.6f * sin(PI * aim); uz = mix(uz, wz, aim);
                put(m, FACET, px, py + 0.12f * high, pz, ux, uy, uz, a, size, 0.05f, ICE, 0);
                prism(m, t, i, px + ux * 0.6f, py + 0.1f + uy * 0.6f, pz + uz * 0.6f, ox, oz, glow);
                continue;
            }
            if (t < hit) {
                float g = (t - gone) / (hit - gone), q = g * g, x = mix(px, tx, q), y = mix(py, ty, q), z = mix(pz, tz, q);
                put(m, FACET, x - wx * 2.1f, y - wy * 2.1f, z - wz * 2.1f, wx, wy, wz, a + t * 0.8f, 2.3f, 0.10f, ICE, 0);
                trail(m, t, i, px, py, pz, tx, ty, tz, g, 1);
            } else {                                                           // it sticks, rings, and breaks into splinters
                float e = (t - hit) / 5;
                if (e < 1) trail(m, t, i, px, py, pz, tx, ty, tz, 1, 1 - e);
                float shut = hit + 9 + i % 3;
                if (t < shut) put(m, FACET, tx - wx * 1.65f, ty - wy * 1.65f, tz - wz * 1.65f, wx, wy, wz, a, 2.3f, 0.5f * (1 - clamp(e)) + 0.7f * smooth((t - shut + 3) / 3), WHITE, 0);
                if (i < foes) burst(m, tx, ty, tz, wx, wy, wz, t - hit, i, 1);
                splinters(m, tx, ty, tz, wx, wz, t - shut, i);
            }
            if (t > 32) put(m, FACET, px, py + 0.12f * high, pz, ux, uy, uz, a, 0.42f * smooth((t - 32 - i * 0.5f) / 6), 0.5f * (1 - smooth((t - 36) / 6)), WHITE, 1 - left);       // new ones have grown when it comes home
        }
    }
    /** The dawn broken by a facet: three bands of colour that fan out from it. */
    private static void prism(MagicMesh m, float t, int i, float x, float y, float z, float ox, float oz, float on) {
        if (on <= 0.02f) return;
        for (int k = 0; k < 3; k++) {
            float w = (k - 1) * 0.20f + 0.05f * sin(t * 0.3f + i), dx = ox * cos(w) - oz * sin(w), dz = ox * sin(w) + oz * cos(w), l = 2.6f + 0.5f * sin(i * 2.2f);
            m.point(x, y, z, 0.07f, alpha(k == 0 ? DEEP : k == 1 ? AMBER : 0xFF4E9CE8, 0.95f * on)); m.point(x + dx * l * 0.5f, y - 0.55f, z + dz * l * 0.5f, 0.22f, alpha(k == 0 ? DEEP : k == 1 ? AMBER : 0xFF4E9CE8, 0.55f * on)); m.point(x + dx * l, y - 1.25f, z + dz * l, 0.36f, alpha(k == 0 ? DEEP : k == 1 ? AMBER : 0xFF4E9CE8, 0));
            m.ribbon(SOFT, true, 0, 0.5f);
        }
        float s = Math.max(0, sin(t * 0.6f + i * 2.4f));
        m.sprite(SPARK, true, x, y + 0.3f, z, 0.42f * s * on, 0.3f * i, WHITE);
    }
    private static void trail(MagicMesh m, float t, int i, float px, float py, float pz, float tx, float ty, float tz, float g, float on) {
        for (int k = 0; k < 3; k++) {
            for (int q = 0; q <= 5; q++) { float b = Math.max(0, g - 0.05f - 0.40f * (5 - q) / 5f), e = b * b; m.point(mix(px, tx, e) + (k - 1) * 0.13f, mix(py, ty, e) + 0.06f * (k == 1 ? 1 : -0.5f), mix(pz, tz, e), (q == 5 ? 0.015f : 0.085f * (0.15f + q / 5f)), alpha(k == 0 ? DEEP : k == 1 ? AMBER : 0xFF4E9CE8, 0.8f * on * q / 5f)); }
            m.ribbon(SOFT, k != 1, 0, 0.5f);
        }
    }
    private static void burst(MagicMesh m, float x, float y, float z, float wx, float wy, float wz, float u, int k, float size) {
        float e = u / 9;
        if (e <= 0 || e >= 1) return;
        m.light(x, y, z, 1.1f * size * (1 - e), GOLD, 1 - e); m.sprite(SPARK, true, x, y, z, 1.5f * size * (1 - e) * (1 - e), 0.4f * k, alpha(CREAM, 1 - e));
        for (int i = 0; i < 6; i++) { float a = i * 1.047f + k, l = (0.5f + 0.5f * rnd(i, k)) * size, r = 0.3f + 1.5f * ease(e) * l; m.streak(SOFT, true, x + cos(a) * r, y + sin(a) * r, z - 0.2f * wz * r, cos(a) * 0.5f * l, sin(a) * 0.5f * l, 0, 0.075f, alpha(i % 2 == 0 ? DEEP : 0xFF4E9CE8, 0), alpha(i % 2 == 0 ? ROSE : ICE, 1 - e)); }
    }
    private static void splinters(MagicMesh m, float x, float y, float z, float wx, float wz, float u, int k) {
        float e = u / 13;
        if (e <= 0 || e >= 1) return;
        for (int i = 0; i < 4; i++) {
            float a = i * 1.571f + k * 1.3f, v = 0.7f + 0.8f * rnd(i, k), px = x + cos(a) * v * e * 1.5f - wx * e * 0.6f, py = Math.max(0.08f, y + (1.6f * e - 3.6f * e * e) * v + 0.2f), pz = z + sin(a) * v * e * 1.5f - wz * e * 0.6f;
            put(m, i % 2 == 0 ? SPLINT : CHIP, px, py, pz, cos(a + e * 9), sin(e * 7 + i), sin(a), i, 0.85f * (1 - e * e), 0.2f, WHITE, 0);
        }
    }

    // ------------------------------------------------------------------ Wings Drawn Close
    private static final int LONG = 17, SHORT = 11;
    /** The joints of the right-hand wing (x to one side), spread and drawn close. */
    private static final float[] SPREAD = {0.20f, 1.42f, -0.30f, 1.10f, 2.35f, -0.55f, 2.15f, 2.75f, -0.45f, 3.05f, 2.45f, -0.25f}, CLOSE = {0.24f, 1.46f, -0.42f, 1.22f, 1.78f, -0.30f, 1.24f, 1.84f, 0.86f, 0.44f, 1.42f, 1.42f};
    private static final float[] J = new float[12];

    /** Two great wings come out from behind and close like a mantle; warm light stays inside. At the end they shake themselves and let go. */
    private static void wings(MagicMesh m, float t) {
        if (t <= 0 || t >= 56) return;
        float grow = settle(t / 9) * (1 - 0.65f * smooth((t - 50) / 6)), shut = smooth((t - 5) / 9) * (1 - smooth((t - 47) / 6)), gone = smooth((t - 51) / 5), shake = span(t, 41, 43, 46, 49), warm = smooth((t - 9) / 6) * (1 - smooth((t - 46) / 8));
        m.sign(SOFT, true, 0, 0.04f, 0, 0, 1, 0, 2.7f, 0, alpha(AMBER, 0.6f * warm));
        m.light(0, 1.0f, 0.55f, 1.35f * warm, GOLD, 0.55f);
        for (int s = -1; s <= 1; s += 2) wing(m, t, s, grow, shut, shake, gone);
        for (int i = 0, n = m.some(10, 5); i < n; i++) {                      // the light rises inside and comes out at the neck
            float e = frac(t / 22 + i * 0.37f), a = i * 2.4f + t * 0.03f, r = 0.55f + 0.25f * sin(i * 3f);
            m.sprite(SPARK, true, cos(a) * r, 0.2f + 2.2f * e, sin(a) * r + 0.2f, 0.17f, a, alpha(GOLD, warm * sin(PI * e)));
        }
        float push = (t - 13) / 11;                                             // the beat of air as they close: dust rolls away
        if (push > 0 && push < 1) for (int i = 0, n = m.some(22, 10); i < n; i++) { float a = TAU * i / n + 0.2f, r = 1.5f + 2.2f * ease(push); puff(m, i, cos(a) * r, 0.28f + 0.2f * push, sin(a) * r, 0.7f + 0.8f * push, i * 1.3f, CREAM, 0.38f * (1 - push)); }
        float fall = (t - 43) / 13;                                             // a few small feathers come loose when they shake
        if (fall > 0) for (int i = 0; i < 7; i++) {
            float a = i * 0.9f + 0.3f, sw = sin(t * 0.45f + i), r = 1.5f + 1.1f * ease(fall) + 0.2f * sw, y = 1.7f - 1.5f * fall + 0.3f * rnd(i, 7);
            face(m, COVERT, cos(a) * r, y, sin(a) * r, cos(a + 1.5f), 0.35f * sw, sin(a + 1.5f), cos(a) * sw * 0.5f, 1, sin(a) * sw * 0.5f, 0.42f, 0.3f, CREAM, smooth((fall - 0.6f) / 0.4f));
        }
    }
    /** A point along the arm of the wing, 0 at the shoulder, 1 at the tip. */
    private static void bone(float p, float[] o) {
        float q = p * 3; int i = Math.min(2, (int) q); q -= i;
        int a = Math.max(0, i - 1) * 3, b = i * 3, c = b + 3, d = Math.min(3, i + 2) * 3;
        for (int k = 0; k < 3; k++) { float u = J[a + k], v = J[b + k], w = J[c + k], x = J[d + k]; o[k] = 0.5f * (2 * v + (w - u) * q + (2 * u - 5 * v + 4 * w - x) * q * q + (3 * v - u - 3 * w + x) * q * q * q); }
    }
    private static void wing(MagicMesh m, float t, int s, float grow, float shut, float shake, float gone) {
        float beat = 0.18f * sin(t * 0.5f) * (1 - shut);
        for (int i = 0; i < 4; i++) {
            float o = mix(SPREAD[i * 3], CLOSE[i * 3], shut), h = mix(SPREAD[i * 3 + 1] + beat * i, CLOSE[i * 3 + 1], shut), z = mix(SPREAD[i * 3 + 2], CLOSE[i * 3 + 2], shut) + (i == 2 ? 0.55f : 0.2f) * sin(PI * shut) * (i > 0 ? 1 : 0), wide = i > 0 ? 0.65f * sin(PI * shut) : 0;
            J[i * 3] = s * (0.2f + (o - 0.2f + wide) * grow); J[i * 3 + 1] = 1.42f + (h - 1.42f) * grow; J[i * 3 + 2] = -0.3f + (z + 0.3f) * grow;
        }
        for (int i = 0; i < 3; i++) { float x = J[i * 3 + 3] - J[i * 3], y = J[i * 3 + 4] - J[i * 3 + 1], z = J[i * 3 + 5] - J[i * 3 + 2]; put(m, WINGARM, J[i * 3], J[i * 3 + 1], J[i * 3 + 2], x, y, z, 0, len(x, y, z), 0.10f, CREAM, gone); }
        for (int row = 0; row < 3; row++) for (int i = 0, n = row == 0 ? LONG : SHORT + row; i < n; i++) {
            float p = row == 0 ? 0.06f + 0.94f * i / (n - 1f) : 0.04f + 0.95f * i / (n - 1f);
            bone(p, F);
            float r = Math.max(0.3f, len(F[0], 0, F[2])), nx = F[0] / r, nz = F[2] / r, fan = (float) Math.pow(p, 1.5), jig = shake * 0.16f * sin(t * 3.1f + i * 1.9f + row);
            float ox = s * mix(0.10f, 1.05f, fan), oy = mix(-1, 0.10f, fan), oz = -0.22f, cx = nx * 0.10f + jig * nz, cy = -1, cz = nz * 0.10f - jig * nx;       // spread: a fan from the hip to far out; drawn close: they hang like a cloth
            float dx = mix(ox, cx, shut), dy = mix(oy, cy, shut) + jig * 0.3f, dz = mix(oz, cz, shut), zx = mix(0, nx, shut), zy = 0.05f, zz = mix(-1, nz, shut), lift = 0.05f + (0.06f + 0.07f * shut) * row, size = (row == 0 ? 1.52f + 0.42f * sin(PI * Math.min(1, p * 0.85f)) * (1 - 0.55f * shut) : row == 1 ? 1.02f : 0.66f) * grow;
            if (row == 0 && i % 2 == 1) lift -= 0.03f;
            face(m, row == 0 ? QUILL : COVERT, F[0] + zx * lift, F[1] + (row == 0 ? 0 : 0.06f), F[2] + zz * lift, dx, dy, dz, zx, zy, zz, size, 0.12f + 0.12f * shut * sin(t * 0.16f + p * 5), row == 2 ? 0xFFFFE2B8 : CREAM, gone);
        }
    }

    // ------------------------------------------------------------------ Slow Sunrise
    private static final float SUN_Z = -2.9f, SUN_R = 2.7f;
    /** Foes near her when there is no game. */
    private static final float[] NEAR = {-3.4f, 0, 3.4f, 1.2f, 0, 5, 4.4f, 0, 1.6f, -4.6f, 0, -0.8f};

    /** Half a sun of carved gold, its face still asleep, climbs slowly out of the ground behind her; the shadows are long and swing round; then its light rolls out over the ground as a low bank of mist. */
    private static void sunrise(MagicMesh m, float t) {
        if (t <= 0 || t >= 66) return;
        float rise = smooth(t / 29), gone = smooth((t - 52) / 13), sink = 0.5f * smooth((t - 54) / 12), y = mix(-4.6f, 0.30f, rise) - sink, on = smooth((t - 3) / 14) * (1 - gone), hot = 0.10f + 0.12f * sin(t * 0.2f) * rise + 0.7f * smooth((t - 48) / 12);
        // the light behind it
        m.halo(0, Math.max(0.4f, y + 1.0f), SUN_Z, 1.4f, (2.6f + 3.4f * rise) * smooth(t / 10) * (1 - gone), alpha(0xFFF2803A, 0.62f)); m.halo(0, Math.max(0.3f, y + 0.8f), SUN_Z, 0.7f, (1.4f + 1.9f * rise) * smooth(t / 10) * (1 - gone), alpha(GOLD, 0.62f));
        float low = mix(-0.95f, 0, smooth(t / 12)) - 0.6f * smooth((t - 58) / 8);
        stand(m, HORIZON, 0, low, SUN_Z + 0.05f, 0, 3.6f, 0.1f + 0.6f * gone, GOLD, gone);
        stand(m, SUNFACE, 0, y, SUN_Z - 0.10f, 0, SUN_R, hot, 0xFFFFE08A, gone);
        for (int i = 0; i < 13; i++) {
            float a = PI * (i + 0.5f) / 13, out = settle((t - 12 - Math.abs(i - 6) * 0.9f) / 11), l = (i % 2 == 0 ? 2.15f : 1.65f) * out;
            if (l < 0.05f) continue;
            float ca = cos(a), sa = sin(a);
            face(m, i % 2 == 0 ? RAY : WAVY, ca * SUN_R * 0.97f, y + sa * SUN_R * 0.97f, SUN_Z - 0.12f, ca, sa, 0, 0, 0, 1, l * (1 + 0.03f * sin(t * 0.35f + i)), hot, 0xFFFFE08A, gone);
        }
        for (int i = 0; i < 7; i++) {                                          // broad beams that stand in the air between the rays and turn slowly
            float a = PI * (i + 0.5f) / 7 + 0.16f * sin(t * 0.05f + i), l = (4.2f + 1.5f * (i % 2)) * smooth((t - 16) / 12), ca = cos(a), sa = sin(a);
for (int q = 0; q <= 6; q++) { float f = q / 6f, d = SUN_R + 0.2f + l * f; m.point(ca * d, y + sa * d, SUN_Z - 0.3f, 0.32f + 0.55f * f, alpha(blend(0xFFFFC070, 0xFFF09A8C, f), 0.50f * on * (1 - f))); }
            m.ribbon(SOFT, false, 0, 0.5f);
        }
        // light on the ground, and the shadows in it
        float lit = smooth((t - 6) / 16) * (1 - smooth((t - 48) / 12));
        m.sign(SOFT, true, 0, 0.03f, 0.5f, 0, 1, 0, 8.5f * smooth((t - 4) / 20), 0, alpha(0xFFE07A30, 0.55f * lit));
        int n = m.places < 0 ? 4 : m.places;
        for (int i = -1; i < n; i++) {
            float x = i < 0 ? 0 : spot(m, NEAR, i, 0), z = i < 0 ? 0.1f : spot(m, NEAR, i, 2), gy = i < 0 ? 0 : spot(m, NEAR, i, 1), sx = mix(7, 0, smooth((t - 4) / 24)), dx = x - sx, dz = z - SUN_Z + 1.5f, l = Math.max(0.4f, len(dx, 0, dz)), far = mix(6.5f, 1.9f, smooth((t - 6) / 24));
            dx /= l; dz /= l;
            for (int q = 0; q <= 5; q++) { float f = q / 5f; m.point(x + dx * far * f, gy + 0.05f, z + dz * far * f, 0.30f + 0.25f * f * far / 6 + (q == 4 ? 0.10f : 0), alpha(0xFF2A1838, 0.70f * lit * (1 - 0.75f * f))); }
            m.blade(SOFT, false, 0, 0.5f, -dz, 0, dx);
        }
        // the bank of light that pushes them back
        float e = (t - 26) / 22;
        if (e > 0 && e < 1) {
            float r = 0.9f + 7.4f * ease(e), h = 0.95f * sin(PI * Math.min(1, e * 1.5f + 0.18f)) + 0.2f, left = 1 - smooth((e - 0.45f) / 0.55f);
            for (int k = 0; k < 2; k++) {                                       // two soft banks, one behind the other
                float a = r - 0.9f * k, g = h * (1 - 0.25f * k); int c = k == 0 ? 0xFFFFC98A : 0xFFFFE3B4;
                m.ring(0.03f, Math.max(0.05f, a - 3.4f), alpha(c, 0)); m.ring(g * 0.5f, Math.max(0.1f, a - 1.5f), alpha(c, 0.36f * left)); m.ring(g * 0.95f, a - 0.15f, alpha(CREAM, 0.58f * left)); m.ring(g * 0.5f, a + 0.28f, alpha(c, 0.42f * left)); m.ring(0.03f, a + 0.45f, alpha(0xFFE89050, 0.12f * left));
                if (k == 0) m.turned(SOFT, false, 0, 0.03f, 0, 0, 1, 0, 34, 0, 0, 0.5f, 0.5f, 0, EVEN); else m.turned(CLOUD, false, 0, 0.03f, 0, 0, 1, 0, 28, 13, 1.0f, -e * 0.6f, t * 0.004f, 0.1f, EVEN);
            }
            for (int i = 0, c = m.some(40, 18); i < c; i++) { float a = TAU * i / c + 0.13f * sin(i * 5f), q = r - 0.75f + 0.95f * rnd(i, 3); haze(m, cos(a) * q, 0.30f + 0.6f * h * rnd(i, 4), sin(a) * q, 1.05f + 0.5f * rnd(i, 5) + 0.6f * e, i % 3 == 0 ? 0xFFFFB888 : i % 3 == 1 ? 0xFFFFD29C : CREAM, 0.42f * left); }
        }
        for (int i = 0; i < n; i++) burst(m, spot(m, NEAR, i, 0), spot(m, NEAR, i, 1) + 1, spot(m, NEAR, i, 2), 0, 0, 0, t - 30 - i * 0.4f, i, 1.1f);
        motes(m, 0, 0.2f, SUN_Z + 0.6f, 3.6f, 3.4f, (t - 8) / 50, 16, 3, GOLD);
    }

    // ------------------------------------------------------------------ Lantern for the Lost
    /** A standing lantern is set down beside every friend; its little door opens, a small round sun floats out and settles at the shoulder. */
    private static void lanterns(MagicMesh m, float t) {
        if (t <= 0 || t >= 60) return;
        int n = m.places < 0 ? 3 : Math.min(4, m.places);
        for (int i = -1; i < n; i++) {
            float x = i < 0 ? 0 : spot(m, FRIENDS, i, 0), gy = i < 0 ? 0 : spot(m, FRIENDS, i, 1), z = i < 0 ? 0 : spot(m, FRIENDS, i, 2), u = t - (i < 0 ? 0 : 0.8f + 0.7f * i), d = len(x, 0, z), fx = d < 0.3f ? 0 : x / d, fz = d < 0.3f ? 1 : z / d;
            if (u <= 0) continue;
            float ox = i < 0 ? 0.92f : fz * 0.88f - fx * 0.25f, oz = i < 0 ? 0.35f : -fx * 0.88f - fz * 0.25f, lx = x + ox, lz = z + oz;               // on the friend's side, a step towards her
            float down = u < 9 ? 1 - smooth(u / 9) : 0, hop = u > 9 ? 0.10f * Math.abs(sin((u - 9) * 0.8f)) * (float) Math.exp(-(u - 9) * 0.5f) : 0, y = gy + 2.0f * down + hop, swing = 0.16f * sin(u * 0.55f) * down, size = 1.05f * smooth(u / 5), gone = smooth((t - 48) / 10), turn = (float) Math.atan2(-ox, -oz) + 0.75f, lit = smooth((u - 1) / 6) * (1 - gone);
            across(swing, 1, swing * 0.5f);
            float c = cos(turn), s = -sin(turn), k = c * N[0] + s * N[2], sx = c - N[0] * k, sy = -N[1] * k, sz = s - N[2] * k, l = len(sx, sy, sz), ux = N[0], uy = N[1], uz = N[2];
            sx /= l; sy /= l; sz /= l;
            float zx = sy * uz - sz * uy, zy = sz * ux - sx * uz, zz = sx * uy - sy * ux;
            float midY = y + 0.80f * size;
            m.halo(lx, midY, lz, 0.5f, 1.35f * lit, alpha(AMBER, 0.62f));
            Props.thing(m, KIT, LANTERN, lx, y, lz, ux, uy, uz, sx, sy, sz, size, -9, 9, 1, 0.12f * lit + 0.7f * gone, GOLD, gone);
            for (int side = 0; side < 3; side++) { float nx = side == 0 ? -zx : side == 1 ? sx : -sx, ny = side == 0 ? -zy : side == 1 ? sy : -sy, nz = side == 0 ? -zz : side == 1 ? sz : -sz; m.sign(SOFT, true, lx + nx * 0.25f * size, midY + ny * 0.25f * size, lz + nz * 0.25f * size, nx, ny, nz, 0.42f * size, 0, alpha(0xFFFFC860, 0.95f * lit)); }        // the panes are lit from inside
            float open = 1.95f * settle((u - 11) / 6), co = cos(open), so = sin(open), hx = -0.19f, hy = 0.52f, hz = 0.235f;              // the door on its hinge
            Props.thing(m, KIT, LAMPDOOR, lx + (sx * hx + ux * hy + zx * hz) * size, y + (sy * hx + uy * hy + zy * hz) * size, lz + (sz * hx + uz * hy + zz * hz) * size, ux, uy, uz, sx * co + zx * so, sy * co + zy * so, sz * co + zz * so, size, -9, 9, 1, 0.12f * lit + 0.7f * gone, GOLD, gone);
            if (down > 0.02f) { m.point(lx, y + 1.72f * size, lz, 0.03f, alpha(GOLD, 0.9f * lit)); m.point(lx + swing, y + 2.9f, lz, 0.05f, alpha(GOLD, 0.6f * lit * down)); m.point(lx + swing * 1.5f, y + 4.2f, lz, 0.03f, alpha(ROSE, 0)); m.ribbon(RIBBON, true, 1, t * 0.05f); }       // the thread of light it comes down on
            // the sun: in the lantern, out of the door, up to the shoulder, into the heart at the end
            float out = smooth((u - 14) / 7), into = smooth((t - 47) / 8), ax = lx + zx * 0.75f * size, ay = midY, az = lz + zz * 0.75f * size, bx = x + ox * 0.50f, by = gy + 2.06f + 0.05f * sin(t * 0.25f + i), bz = z + oz * 0.50f, mx = mix(mix(lx, ax, Math.min(1, out * 2)), bx, smooth(out * 2 - 0.8f)), my = mix(ay, by, smooth(out * 1.6f - 0.5f)), mz = mix(mix(lz, az, Math.min(1, out * 2)), bz, smooth(out * 2 - 0.8f));
            mx = mix(mx, x, into); my = mix(my, gy + 1.1f, into); mz = mix(mz, z, into);
            float r = (0.15f + 0.09f * out) * smooth((u - 2) / 5) * (1 - 0.8f * into) * (1 + 0.05f * sin(t * 0.5f));
            if (into < 1) {
                m.halo(mx, my, mz, 0.3f, r * 4.2f, alpha(AMBER, 0.85f));
                put(m, SUNBALL, mx, my, mz, 0.2f, 1, 0.1f, t * 0.08f, r, 0.15f, 0xFFFFE28A, 0);
                if (out > 0.1f) for (int q = 0; q < 8; q++) { float a = q * 0.785f + t * 0.04f, w = 1.28f * r, e = r * (q % 2 == 0 ? 1.15f : 0.75f) * smooth(out * 2 - 1); across(m.eye(0) - mx, m.eye(1) - my, m.eye(2) - mz); float vx = A[0] * cos(a) + B[0] * sin(a), vy = A[1] * cos(a) + B[1] * sin(a), vz = A[2] * cos(a) + B[2] * sin(a); m.point(mx + vx * w, my + vy * w, mz + vz * w, 0.075f, alpha(AMBER, 1)); m.point(mx + vx * (w + e), my + vy * (w + e), mz + vz * (w + e), 0.012f, alpha(GOLD, 0.9f)); m.ribbon(SOFT, false, 0, 0.5f); }
                if (out > 0.02f && out < 0.99f) for (int q = 0; q < 4; q++) m.sprite(SPARK, true, mix(lx, mx, q / 4f), mix(midY, my, q / 4f), mix(lz, mz, q / 4f), 0.2f, q, alpha(GOLD, 0.7f * sin(PI * out)));
            }
            float cone = smooth((u - 11) / 5) * (1 - out * 0.6f) * (1 - gone);                       // the light that falls out of the open door
            if (cone > 0) { m.point(lx + zx * 0.2f, midY, lz + zz * 0.2f, 0.12f, alpha(GOLD, 0.75f * cone)); m.point(lx + zx * 1.5f, gy + 0.35f, lz + zz * 1.5f, 0.55f, alpha(AMBER, 0)); m.ribbon(SOFT, true, 0, 0.5f); m.sign(SOFT, true, lx + zx * 0.9f, gy + 0.04f, lz + zz * 0.9f, 0, 1, 0, 1.1f, 0, alpha(AMBER, 0.7f * cone)); }
            float strong = (t - 47) / 12;                                                             // it goes into them: strength
            if (strong > 0) { m.halo(x, gy + 1.05f, z, -0.3f, 1.3f * sin(PI * Math.min(1, strong)), alpha(AMBER, 0.6f)); motes(m, x, gy + 0.4f, z, 0.6f, 2, strong, 7, i + 4, GOLD); }
        }
    }

    // ------------------------------------------------------------------ Season of Falling Petals
    /** Where on the branch the four great petals hang (its own length, as in graceb_kit.py). */
    private static final float[] HANG = {4.8f, 7.2f, 9.6f, 11.9f};
    private static final float[] SLAM = {28, 34, 40, 46};

    /** A branch of a huge old blossom tree reaches in overhead; four heavy petals on it swell, swing down like shields, slam onto the foes and lie there glowing. */
    private static void season(MagicMesh m, float t) {
        if (t <= 0 || t >= 70) return;
        int n = m.places < 0 ? 4 : m.places == 0 ? 1 : Math.min(4, m.places);
        float mx = 0, mz = 0, my = 0;
        for (int i = 0; i < n; i++) { mx += m.places == 0 ? 0 : spot(m, FOES, i, 0) / n; my += m.places == 0 ? 0 : spot(m, FOES, i, 1) / n; mz += m.places == 0 ? 11 : spot(m, FOES, i, 2) / n; }
        float reach = 13.6f * ease((t - 1) / 17), gone = smooth((t - 55) / 14), nod = 0.05f * sin(t * 0.11f), dx = 0.965f, dy = 0.05f + nod * 0.4f, dz = 0.20f, l = len(dx, dy, dz), bx = mx - 8.6f, by = my + 5.5f, bz = mz - 2.0f;
        dx /= l; dy /= l; dz /= l;
        side(dx, dy, dz, 0, 1, 0.25f);
        float ux = N[0], uy = N[1], uz = N[2], sx = A[0], sy = A[1], sz = A[2];
        Props.thing(m, KIT, BRANCH, bx, by, bz, ux, uy, uz, sx, sy, sz, 1, -1, reach, 1, 0.05f + 0.75f * gone, 0xFFFFD0C8, gone);
        wisps(m, t, bx + dx * 0.9f, by + dy * 0.9f - 0.35f, bz + dz * 0.9f, -dx, -dy, -dz, 0.42f, 5.0f, 6, 0xFF8A4A5C, 0xFFF2B4C0, span(t, 0, 6, 54, 69));      // it grows out of long wisps of dusk and blossom
        for (int i = 0; i < 6; i++) { float u = frac(t * 0.022f + rnd(i, 1)), a = i * 2.4f, r = 0.3f + 0.5f * u; face(m, PETAL, bx - dx * 4.6f * u, by - dy * 4.6f * u + cos(a) * r - 0.5f * u, bz - dz * 4.6f * u + sin(a) * r, cos(a + t * 0.07f), 0.5f, sin(a + t * 0.07f), 0, 1, 0, 0.34f * span(t, 2, 7, 54, 67), 0.1f, CREAM, smooth((u - 0.75f) / 0.25f)); }
        for (int k = 0; k < 4; k++) great(m, t, k, n, bx, by, bz, dx, dy, dz, gone);
        for (int i = 0, c = m.some(16, 6); i < c; i++) {                      // what is shaken off when one of them lets go
            float u = (t - SLAM[i % 4] + 10 - rnd(i, 8) * 2) / 22;
            if (u <= 0 || u >= 1) continue;
            float h = HANG[i % 4] + 1.4f * (rnd(i, 9) - 0.5f), sw = sin(u * 9 + i);
            face(m, PETAL, bx + dx * h + 0.5f * sw + 1.2f * u, by + dy * h - 0.4f - 5.2f * u, bz + dz * h + 0.5f * (rnd(i, 4) - 0.5f) + 0.3f * sw, cos(i + u * 3), 0.4f * sw, sin(i + u * 3), 0.6f * sw, 1, 0, 0.30f, 0.1f, CREAM, smooth((u - 0.8f) / 0.2f));
        }
    }
    /** Long soft wisps that stream away from the end of a great thing along a direction and thin out: so it comes out of the air and not out of a ball of mist. */
    private static void wisps(MagicMesh m, float t, float x, float y, float z, float dx, float dy, float dz, float wide, float far, int many, int deep, int pale, float on) {
        if (on <= 0.01f) return;
        across(dx, dy, dz);
        float ax = A[0], ay = A[1], az = A[2], bx = B[0], by = B[1], bz = B[2];
        for (int i = 0; i < many; i++) {
            float a = TAU * i / many, r = i == 0 ? 0 : wide * 0.72f, l = far * (0.65f + 0.35f * rnd(i, 71));
            for (int q = 0; q <= 5; q++) {
                float f = q / 5f, w = r * (1 - 0.5f * f) + wide * 0.55f * f * sin(t * 0.09f + i * 1.7f - f * 4), v = wide * 0.5f * f * cos(t * 0.07f + i * 2.3f - f * 3), c = cos(a) * w - sin(a) * v, s = sin(a) * w + cos(a) * v;
                m.point(x + dx * l * f + ax * c + bx * s, y + dy * l * f + ay * c + by * s, z + dz * l * f + az * c + bz * s, wide * (0.95f - 0.75f * f), alpha(blend(i % 2 == 0 ? pale : deep, pale, f), on * 0.85f * (q == 0 ? 0 : 1) * (1 - f) * (1 - f * 0.4f)));
            }
            m.ribbon(SOFT, false, 0, 0.5f);
        }
    }
    private static void great(MagicMesh m, float t, int k, int n, float bx, float by, float bz, float dx, float dy, float dz, float end) {
        int f = k % n;
        float hx = bx + dx * HANG[k], hy = by + dy * HANG[k] - 0.15f, hz = bz + dz * HANG[k] + 0.2f, fx = m.places == 0 ? 0 : spot(m, FOES, f, 0), fy = m.places == 0 ? 0 : spot(m, FOES, f, 1), fz = m.places == 0 ? 11 : spot(m, FOES, f, 2), again = k / n;
        if (again > 0) { fx += 1.5f * cos(k * 2.2f); fz += 1.5f * sin(k * 2.2f); }
        float grow = settle((t - 7 - HANG[k] * 0.55f) / 9), hit = SLAM[k], go = hit - 9.5f, scale = 1.28f * grow;
        if (scale < 0.03f) return;
        float a = k * 1.7f + 0.5f, ca = cos(a), sa = sin(a);
        if (t < go) {                                                            // it hangs by its foot, heavy, the point down, and swings a little wider before it goes
            float sw = (0.10f + 0.22f * smooth((t - go + 7) / 7)) * sin((t - go) * 0.45f);
            face(m, GREAT, hx, hy, hz, ca * sw + 0.10f, -1, sa * sw, ca, 0.2f, sa, scale, 0.06f, CREAM, 0);
            m.halo(hx, hy - 1.3f * scale, hz, 0.6f, 1.5f * scale, alpha(ROSE, 0.35f * smooth((t - go + 8) / 8)));
            return;
        }
        float u = Math.min(1, (t - go) / 9.5f), fall = u * u * (1.35f - 0.35f * u), way = sin(u * TAU * 0.95f) * (1 - u) * 1.9f, flat = smooth(u * 2.2f), L = 2.3f * scale, e = t - hit;
        float ex = mix(ca * 0.05f, ca, flat), ey = mix(-1, -0.42f * cos(u * TAU * 0.95f) * (1 - u) * 1.4f + 0.04f, flat), ez = mix(0, sa, flat), ll = len(ex, ey, ez);
        ex /= ll; ey /= ll; ez /= ll;
        float bounce = e > 0 ? 0.16f * Math.abs(sin(e * 0.7f)) * (float) Math.exp(-e * 0.35f) : 0, cx = mix(hx, fx, smooth(u)) + ca * way, cy = mix(hy - L * 0.5f, fy + 0.16f, fall) + bounce, cz = mix(hz, fz, smooth(u)) + sa * way, lit = e > 0 ? 0.55f * (float) Math.exp(-e * 0.2f) + 0.16f + 0.08f * sin(t * 0.3f + k) : 0.06f;
        face(m, GREAT, cx - ex * L * 0.5f, cy - ey * L * 0.5f, cz - ez * L * 0.5f, ex, ey, ez, mix(ca, 0, flat) - 0.3f * ca * way * 0.4f, mix(0.2f, 1, flat), mix(sa, 0, flat) - 0.3f * sa * way * 0.4f, scale, lit + 0.4f * end, 0xFFFFD6CC, end);
        if (e < 0) {                                                             // the air it tears down with it
            for (int o = -1; o <= 1; o += 2) { for (int q = 0; q <= 5; q++) { float w = Math.max(0, u - 0.07f * (5 - q)), g = w * w * (1.35f - 0.35f * w), v = sin(w * TAU * 0.95f) * (1 - w) * 1.9f; m.point(mix(hx, fx, smooth(w)) + ca * v - sa * o * 0.9f, mix(hy - L * 0.5f, fy + 0.16f, g) + 0.2f, mix(hz, fz, smooth(w)) + sa * v + ca * o * 0.9f, 0.13f * q / 5f + 0.01f, alpha(o < 0 ? DEEP : AMBER, 0.8f * q / 5f * smooth(u * 4))); } m.ribbon(RIBBON, true, 0.7f, -t * 0.05f); }
            float shade = smooth(u * 1.5f); m.sign(SOFT, false, fx, fy + 0.04f, fz, 0, 1, 0, 1.7f, 0, alpha(0xFF2A1828, 0.6f * shade));
            return;
        }
        float w = e / 13, still = (1 - end) * smooth(e / 3);
        m.sign(SOFT, true, fx, fy + 0.05f, fz, 0, 1, 0, 2.7f, 0, alpha(0xFFE0608C, 0.75f * still));
        m.halo(fx, fy + 0.7f, fz, -0.2f, 1.5f * still, alpha(ROSE, 0.30f));
        if (w < 1) {
            for (int i = 0, c = m.some(9, 5); i < c; i++) { float b = TAU * i / c + k, r = 1.2f + 1.7f * ease(w); puff(m, i, fx + cos(b) * r, fy + 0.3f + 0.4f * w, fz + sin(b) * r, 0.6f + 0.6f * w, b + w, i % 2 == 0 ? 0xFFFFC9CC : CREAM, 0.7f * (1 - w)); }
            if (w < 0.45f) m.light(fx, fy + 0.7f, fz, 2.0f * (1 - w * 2.2f), 0xFFFF8AA8, 0.9f);
            for (int i = 0; i < 6; i++) { float b = i * 1.047f + k * 0.5f, r = 0.9f + 2.2f * ease(w), h = 2.4f * w * (1 - w) * (0.6f + 0.8f * rnd(i, k)); m.streak(SPARK, true, fx + cos(b) * r, fy + 0.25f + h, fz + sin(b) * r, cos(b) * 0.35f, 0.5f * (1 - 2 * w), sin(b) * 0.35f, 0.14f, alpha(DEEP, 0.3f * (1 - w)), alpha(i % 2 == 0 ? GOLD : ROSE, 1 - w)); }
        }
    }

    // ------------------------------------------------------------------ Stillness of the Pond
    private static final float LEVEL = 0.46f, WIDE = 11, DROP_Z = 2.4f;
    private static final float[] POND_FOES = {-3.6f, 0, 4.4f, 4.4f, 0, 5, 5.2f, 0, -2.4f, -5, 0, -1.8f};

    /** A drop falls from a lotus leaf; where it lands a sheet of clear water runs out at knee height, and a crown of water leaps up round every foe. Then the moment stops: crowns, drops and rings stand in the air as they are. At the end it all falls. */
    private static void pond(MagicMesh m, float t) {
        if (t <= 0 || t >= 72) return;
        float s = t < 20 ? t : t < 54 ? 20 : 20 + (t - 54) * 1.4f, drain = smooth((t - 57) / 14), on = 1 - drain, held = span(t, 20, 21, 53, 55), level = LEVEL * smooth((s - 10) / 4) * (1 - 0.8f * drain), run = WIDE * ease((s - 10) / 10.5f);
        // the leaf and its drops
        float leaf = settle((t - 0.5f) / 6) * (1 - smooth((t - 60) / 9)), ly = 3.75f - 0.10f * span(s, 5, 6, 6.5f, 10);
        put(m, LEAFPAD, 0, ly, DROP_Z - 0.35f, 0, 1, 0.20f, 0, 1.5f * leaf, 0.06f, CREAM, smooth((t - 61) / 8));
        float dy = s < 5.5f ? ly - 0.18f : ly - 0.18f - 0.105f * (s - 5.5f) * (s - 5.5f) * 1.1f, grow = smooth((s - 1.5f) / 4);
        if (dy > 0.2f) clear(m, DROP, 0, dy, DROP_Z + 1.0f, 0, 0.55f * grow, 0.62f * grow, 0xD02C6CB8, WHITE, 1);
        float second = smooth((s - 13) / 6);                                     // the next one has just let go when everything stops
        float sy = ly - 0.55f - (s > 20 ? 0.12f * (s - 20) * (s - 20) : 0);
        if (second > 0 && sy > level) clear(m, DROP, 0, sy, DROP_Z + 1.0f, 0, 0.62f * second, 0.75f * second, 0xD02C6CB8, WHITE, 1);
        if (run <= 0.05f) return;
        // the sheet of water: a dark clear body, rings that stand in it, a rounded edge
        float pinch = 0.10f * (1 - smooth((s - 20) / 12));
        for (int k = 0; k < 11; k++) {
            float f = k / 10f, r = Math.max(0.02f, run * (float) Math.pow(f, 0.85)), wave = sin(r * 2.3f - s * 0.9f), h = level + pinch * wave * (0.35f + f) + (k == 10 ? -level * 0.55f : k == 9 ? 0.16f * (1 - smooth((s - 17) / 8)) : 0);
            m.ring(h, r, alpha(wave > 0 ? blend(POND, 0xFF7FC4E8, 0.75f * wave) : blend(POND, 0xFF1E3C7C, -wave), (k == 10 ? 0.30f : 0.66f) * on));
        }
        m.ring(0.02f, run + 0.30f, alpha(0xFF7FC4E8, 0.10f * on));
        m.turned(SOFT, false, 0, 0, 0, 0, 1, 0, 34, 0, 0, 0.5f, 0.5f, 0, EVEN);
        m.ring(level + 0.05f, 0.3f, alpha(0xFF5FB8E8, 0.08f * on)); m.ring(level + 0.05f, run * 0.55f, alpha(0xFF5FB8E8, 0.15f * on)); m.ring(level + 0.03f, run * 0.98f, alpha(0xFF9FDCF4, 0.09f * on));
        m.turned(FLAME, true, 0, 0, 0, 0, 1, 0, 22, 9, 2.4f, s * 0.004f, 0, 0.1f, EVEN);                         // light caught in it
        m.sign(SOFT, true, 1.5f, level + 0.07f, 5.5f, 0, 1, 0, 3.2f, 0, alpha(0xFFE88A6A, 0.55f * on * smooth((s - 12) / 6)));       // the dawn mirrored in it
        // the crowns
        crownOfWater(m, 0, level, DROP_Z + 1.0f, s - 11.2f, t, 1.05f, 0.4f);
        int n = m.places < 0 ? 4 : m.places;
        for (int i = 0; i < n; i++) { float x = spot(m, POND_FOES, i, 0), z = spot(m, POND_FOES, i, 2); crownOfWater(m, x, spot(m, POND_FOES, i, 1) + level, z, s - 11 - 5.5f * Math.min(1, len(x, 0, z) / WIDE), t, 1.0f, i * 1.3f); }
        // drops that stand in the air
        float air = s - 12;
        if (air > 0) for (int i = 0, c = m.some(30, 14); i < c; i++) {
            float a = i * 2.39996f, r = 1.6f + 7.2f * (float) Math.sqrt(rnd(i, 1)), u = Math.max(0, air - r * 0.35f), v = 0.42f + 0.22f * rnd(i, 2), y = level + v * u - 0.021f * u * u;
            if (u <= 0 || y < level - 0.05f) continue;
            float x = cos(a) * r, z = sin(a) * r, q = 0.10f + 0.10f * rnd(i, 3);
            if (i % 4 == 0) { clear(m, DROP, x, y, z, a, q * 1.5f, q * 1.7f, 0xE02C6CB8, WHITE, on); continue; }
            m.sprite(SOFT, false, x, y, z, q * 1.25f, 0, alpha(0xFF2C6CB8, 0.95f * on)); m.sprite(SOFT, true, x, y, z, q * 0.95f, 0, alpha(0xFF8FD8F8, 0.8f * on)); m.sprite(SPARK, true, x - q * 0.2f, y + q * 0.3f, z, q * (0.7f + 0.5f * Math.max(0, sin(t * 0.35f + i))), 0, alpha(WHITE, on));
        }
        if (held > 0) for (int i = 0; i < 9; i++) { float a = i * 0.7f + 0.2f, r = 3 + 6 * rnd(i, 11), g = Math.max(0, sin(t * 0.22f + i * 2.1f)); m.sprite(SPARK, true, cos(a * 1.9f) * r, level + 0.12f, sin(a * 1.9f) * r, 0.45f * g * held, 0, WHITE); }       // only light still moves
    }
    /** {@code u} ticks since it leapt up: it rises, leans out and stands; when time runs on it falls back. */
    private static void crownOfWater(MagicMesh m, float x, float y, float z, float u, float t, float size, float turn) {
        if (u <= 0) return;
        float up = u < 8 ? settle(u / 6) : u < 9.5f ? 1 : 1, fall = t > 54 ? smooth((t - 54 - 0.5f) / 7) : 0, high = 1.5f * up * (1 - fall), wide = size * (0.72f + 0.28f * smooth(u / 7) + 0.6f * fall);
        if (high < 0.03f) return;
        clear(m, SPLASH, x, y - 0.05f, z, turn, wide, high, 0xF03A86CC, 0xFFF4FDFF, 1 - fall * fall);
        m.sign(SOFT, true, x, y + 0.06f, z, 0, 1, 0, 1.7f * wide, 0, alpha(0xFF9FE0F8, 0.55f * (1 - fall)));
    }

    // ------------------------------------------------------------------ The Dawn Waits for You
    /** Friends stand before the gates: these are put behind the last of them, never far. */
    private static float gateZ(MagicMesh m) { float z = -1.6f; for (int i = 0, n = m.places < 0 ? 3 : Math.min(4, m.places); i < n; i++) z = Math.min(z, spot(m, FRIENDS, i, 2)); return Math.max(-9, z - 2.1f); }

    /** A pair of tall golden gates with the sunrise on them stands up behind the friends and opens a crack; the morning that waits behind lays itself round every shoulder as a cloak with a gold hem. */
    private static void gate(MagicMesh m, float t) {
        if (t <= 0 || t >= 72) return;
        final float back = gateZ(m);
        float up = settle((t - 0.5f) / 16), gone = smooth((t - 60) / 11), y = -6.6f * (1 - up), open = 0.62f * smooth((t - 13) / 9) * (1 - smooth((t - 52) / 7)), light = smooth((t - 14) / 7) * (1 - smooth((t - 53) / 7)), hot = 0.06f + 0.7f * gone;
        m.halo(0, 2.6f + y * 0.6f, back, 1.2f, 5.2f * smooth(t / 12) * (1 - gone), alpha(0xFFF08A4A, 0.42f + 0.18f * light));
        stand(m, GATEFRAME, 0, y, back, 0, 1, hot, GOLD, gone);
        float c = cos(open), s = sin(open);
        Props.thing(m, KIT, GATEWING, -1.70f, y, back, 0, 1, 0, c, 0, s, 0.985f, -9, 9, 1, hot, GOLD, gone);
        Props.thing(m, KIT, GATEWING, 1.70f, y, back, 0, 1, 0, -c, 0, s, 0.985f, -9, 9, 1, hot, GOLD, gone);
        for (int i = 0; i < 12; i++) { float q = (t - 1 - 0.5f * (i % 4)) / 15; if (q > 0 && q < 1) puff(m, i, (i - 5.5f) * 0.46f, 0.3f + 0.4f * q, back + (i % 2 == 0 ? 0.6f : -0.6f) * (1 + q), 0.6f + 0.6f * q, i, MIST, 0.7f * (1 - q)); }      // dust where it breaks the ground
        if (light > 0) {
            float gap = 1.7f * (1 - c) + 0.05f;                                 // half of the crack
            for (int k = 0; k < 3; k++) {                                         // the morning behind the wings
                float w = gap * (k == 0 ? 2.3f : k == 1 ? 1.4f : 0.6f);
                m.point(0, 0.05f, back + 0.1f, w * 0.8f, alpha(k == 0 ? AMBER : GOLD, 0.40f * light)); m.point(0, 2.5f, back + 0.1f, w, alpha(k == 0 ? AMBER : GOLD, 0.52f * light)); m.point(0, 4.9f, back + 0.1f, w * 0.6f, alpha(k == 0 ? AMBER : GOLD, 0.35f * light));
                m.ribbon(SOFT, k > 0, 0, 0.5f);
            }
            for (int i = 0; i < 9; i++) {                                         // it pours out in long leaning bands
                float f = i / 4f - 1, a = f * 0.72f + 0.05f * sin(t * 0.09f + i * 1.7f), l = (6.5f + 1.5f * (i % 3)) * light, hgt = 1.2f + 3.2f * rnd(i, 3), dx = sin(a), dz = cos(a);
                m.point(0, hgt, back + 0.3f, 0.16f, alpha(GOLD, 0.60f * light)); m.point(dx * l * 0.45f, hgt * 0.72f, back + dz * l * 0.45f, 0.42f, alpha(0xFFFFC890, 0.42f * light)); m.point(dx * l, hgt * 0.30f, back + dz * l, 0.75f, alpha(0xFFF0A08C, 0));
                m.ribbon(SOFT, false, 0, 0.5f);
            }
            for (int k = 0; k < 2; k++) {                                         // and lies on the ground as a widening path
                m.point(0, 0.05f + 0.01f * k, back + 0.4f, 0.4f, alpha(k == 0 ? AMBER : GOLD, 0.75f * light)); m.point(0, 0.05f + 0.01f * k, back + 4, 2.0f - k * 0.8f, alpha(k == 0 ? AMBER : GOLD, 0.5f * light)); m.point(0, 0.05f + 0.01f * k, back + 9.5f * light, 4.2f - 1.8f * k, alpha(ROSE, 0));
                m.blade(SOFT, k > 0, 0, 0.5f, 1, 0, 0);
            }
        }
        int n = m.places < 0 ? 3 : Math.min(4, m.places);
        for (int i = -1; i < n; i++) cloak(m, t, back, i, i < 0 ? 0 : spot(m, FRIENDS, i, 0), i < 0 ? 0 : spot(m, FRIENDS, i, 1), i < 0 ? 0 : spot(m, FRIENDS, i, 2));
    }
    private static void cloak(MagicMesh m, float t, float back, int i, float x, float y, float z) {
        float u = t - 17 - Math.max(0, i) * 0.9f, lay = smooth(u / 8), gone = smooth((t - 58 - 0.6f * i) / 11), sway = 0.05f * sin(t * 0.18f + i);
        if (u <= -4) return;
        if (u < 8) {                                                               // a band of light comes over from the gate and settles on the shoulders
            for (int k = 0; k < 2; k++) {
                for (int q = 0; q <= 7; q++) { float g = clamp(u / 7 + 0.55f - 0.09f * (7 - q)), e = smooth(g), h = sin(PI * g); m.point(mix(0, x, e) + (k == 0 ? 0.25f : -0.25f) * sin(q * 0.8f + t * 0.3f) * h, mix(2.6f, y + 1.45f, e) + 1.1f * h, mix(back + 0.4f, z - 0.2f, e), (k == 0 ? 0.15f : 0.06f) * (q == 7 ? 0.02f : 0.2f + 0.8f * q / 7f), alpha(k == 0 ? AMBER : CREAM, 0.95f * q / 7f * (1 - smooth((u - 4) / 4)) * smooth((u + 4) / 3))); }
                m.ribbon(SOFT, true, 0, 0.5f);
            }
        }
        if (lay <= 0) return;
        m.halo(x, y + 0.9f, z, 0.45f, 1.55f * lay * (1 - gone), alpha(AMBER, 0.55f)); m.sign(SOFT, true, x, y + 0.04f, z, 0, 1, 0, 1.3f * lay, 0, alpha(AMBER, 0.6f * (1 - gone)));
        Props.thing(m, KIT, CLOAK, x, y + 0.02f, z, sway * 0.3f, 1, 0, 1, -sway * 0.3f, 0, 1.04f, 1.5f * (1 - lay), 9, 1, 0.75f * (1 - smooth((u - 2) / 10)) + 0.10f + 0.6f * gone, 0xFFFFE6A0, gone);
        for (int q = 0; q < 2; q++) m.sprite(SPARK, true, x + (q == 0 ? 0.36f : -0.36f), y + 1.42f, z + 0.12f, 0.24f * lay * (1 - gone) * (0.8f + 0.3f * sin(t * 0.4f + q * 2 + i)), 0, GOLD);
        motes(m, x, y + 0.1f, z, 0.75f, 1.9f, (u - 4) / 34, 6, i + 11, GOLD);
    }

    // ------------------------------------------------------------------ Nightfall Undone
    private static final float VAULT = 3.7f;
    private static final float[] NIGHT_FOES = {-5.4f, 0, 4.6f, 1.2f, 0, 7.6f, 6.2f, 0, 3.2f, -6.0f, 0, -3.0f};

    /** Pieces of a painted night draw together over her and close to a vault; a crack of gold runs through it from the top; it breaks, and the pieces fly out and turn to light on the foes. */
    private static void nightfall(MagicMesh m, float t) {
        if (t <= 0 || t >= 72) return;
        float shut = smooth((t - 4) / 18), crack = clamp((t - 20) / 11.5f), e = (t - 32) / 26, in = smooth(t / 7);
        int n = m.places < 0 ? 4 : Math.min(4, m.places);
        if (e < 0.3f) m.sign(SOFT, false, 0, 0.03f, 0, 0, 1, 0, VAULT * 1.55f * in, 0, alpha(NIGHT_BLUE, 0.8f * in * (1 - smooth(e / 0.3f))));
        float inner = smooth((t - 20) / 11) * (1 - smooth((t - 33) / 9));
        if (inner > 0) { m.light(0, 1.6f, 0, 3.1f * inner, AMBER, 0.75f * inner); m.sign(SOFT, true, 0, 0.05f, 0, 0, 1, 0, 6.2f * inner, 0, alpha(0xFFE88A30, 0.85f * inner)); }
        for (int i = 0; i < NIGHT.length; i++) {
            float cx = NIGHT_AT[i * 3], cy = NIGHT_AT[i * 3 + 1], cz = NIGHT_AT[i * 3 + 2];
            if (e <= 0) {
                float late = clamp((t - 0.5f - 0.45f * (i * 7 % 11)) / 9), out = mix(2.0f, 0.10f, shut) + 5 * (1 - late) * (1 - late), split = crack > 0 ? 0.26f * smooth(crack * 1.7f - 0.7f * (1 - cy)) : 0, tip = 0.5f * (1 - shut) + 0.05f * split * sin(i * 3f), r = VAULT * 1.0f + out + split - 0.10f, hum = crack > 0.6f ? 0.02f * sin(t * 4 + i) : 0;
                piece(m, i, cx * r, cy * r + 0.35f * (1 - shut) + hum, cz * r, tip, i * 1.3f, VAULT * smooth(late * 1.4f), 0.05f, 0xFFFFD890, 0);
                continue;
            }
            float f = clamp(e * 1.15f - 0.02f * (i % 4)), g = ease(f), wx, wy, wz, r = VAULT + 0.3f;                       // out and over, turning, each to a foe
            int k = n == 0 ? 0 : i % n;
            boolean aim = n > 0 && i < 8;
            float far = VAULT + 7.0f + 1.5f * rnd(i, 2), tx = aim ? spot(m, NIGHT_FOES, k, 0) : cx * far, ty = aim ? spot(m, NIGHT_FOES, k, 1) + 1 : cy * far * 0.75f, tz = aim ? spot(m, NIGHT_FOES, k, 2) : cz * far;
            wx = mix(cx * r, tx, g) + cx * 2.2f * sin(PI * g); wy = mix(cy * r, ty, g) + 2.0f * sin(PI * g); wz = mix(cz * r, tz, g) + cz * 2.2f * sin(PI * g);
            piece(m, i, wx, wy, wz, 4.2f * g * (i % 2 == 0 ? 1 : -1), i * 1.3f, VAULT * (1 - 0.72f * smooth(f * 1.1f)), 0.12f + 0.88f * smooth((f - 0.10f) / 0.5f), 0xFFFFD06A, smooth((f - 0.62f) / 0.38f));
            float glow = sin(PI * clamp(f * 1.05f));
            m.halo(wx, wy, wz, 0.4f, 1.5f * glow, alpha(AMBER, 0.6f));
            for (int o = 0; o < 2; o++) { for (int q = 0; q <= 5; q++) { float b = ease(Math.max(0, f - 0.05f * (5 - q))); m.point(mix(cx * r, tx, b) + cx * 2.2f * sin(PI * b), mix(cy * r, ty, b) + 2.0f * sin(PI * b), mix(cz * r, tz, b) + cz * 2.2f * sin(PI * b), (o == 0 ? 0.34f : 0.10f) * (0.1f + 0.9f * q / 5f), alpha(o == 0 ? AMBER : CREAM, glow * q / 5f)); } m.ribbon(RIBBON, true, 0.8f, -t * 0.06f); }
        }
        if (crack > 0 && e < 0.05f) seam(m, t, crack, 1 + 0.5f * smooth((t - 29) / 3));
        if (e > 0) {
            float w = e * 2.2f;                                                        // the light of the break: beams in every direction, no white ball
            if (w < 1) { m.halo(0, 1.6f, 0, 0.6f, 7.5f * (0.4f + 0.6f * ease(w)), alpha(0xFFF0903A, 0.75f * (1 - w))); for (int i = 0; i < 14; i++) { float a = i * 2.39996f, h = 0.05f + 0.9f * rnd(i, 6), c = (float) Math.sqrt(Math.max(0, 1 - h * h)), r0 = 1.2f + 5 * ease(w), l = 3.2f * (1 - w); m.streak(SOFT, true, cos(a) * c * r0, 0.9f + h * r0, sin(a) * c * r0, cos(a) * c * l, h * l, sin(a) * c * l, 0.16f, alpha(AMBER, 0), alpha(GOLD, 1 - w)); } }
            for (int k = 0; k < n; k++) {                                              // the foes stay lit
                float x = spot(m, NIGHT_FOES, k, 0), y = spot(m, NIGHT_FOES, k, 1), z = spot(m, NIGHT_FOES, k, 2), on = span(t, 38, 45, 60, 71);
                burst(m, x, y + 1.1f, z, 0, 0, 0, t - 45 - k * 0.5f, k, 1.5f);
                m.halo(x, y + 1.0f, z, 0.35f, 1.6f * on, alpha(AMBER, 0.75f)); m.sign(SOFT, true, x, y + 0.04f, z, 0, 1, 0, 1.6f * on, 0, alpha(AMBER, 0.7f)); motes(m, x, y + 0.1f, z, 0.7f, 2.3f, (t - 44) / 27, 7, k, GOLD);
            }
        }
    }
    /** A piece of the vault with its middle at a place. It keeps the turn it has in the dome, plus {@code tip} round a line of its own. */
    private static void piece(MagicMesh m, int i, float x, float y, float z, float tip, float way, float scale, float hot, int light, float gone) {
        if (scale < 0.05f) return;
        float kx = cos(way) * 0.8f, ky = 0.6f, kz = sin(way) * 0.8f, c = cos(tip), s = sin(tip), d = 1 - c;                 // turned round (kx, ky, kz)
        Props.thing(m, KIT, NIGHT[i], x, y, z, kx * ky * d - kz * s, c + ky * ky * d, kz * ky * d + kx * s, c + kx * kx * d, ky * kx * d + kz * s, kz * kx * d - ky * s, scale, -9, 9, 1, hot, light, gone);
    }
    /** The crack: one bent line of gold that runs from the front of the vault up over the top and down behind, and three that branch off from it. */
    private static void seam(MagicMesh m, float t, float crack, float wide) {
        final float r = VAULT + 0.52f;
        for (int k = 0; k < 4; k++) for (int o = 0; o < 3; o++) {
            float a0 = k == 0 ? 1.92f : k == 1 ? 0.6f : k == 2 ? 3.3f : 5.6f, start = k == 0 ? 0 : 0.30f + 0.12f * k;
            for (int q = 0; q <= 14; q++) {
                float f = q / 14f, bend = (q % 2 == 0 ? 0.05f : -0.05f) + 0.05f * sin(q * 1.9f + k * 2), up, ca, sa, on;
                if (k == 0) { float h = 1.50f - 3.0f * f; up = cos(h); float s = sin(h); ca = cos(a0) * s - sin(a0) * bend; sa = sin(a0) * s + cos(a0) * bend; on = clamp((crack * 1.3f - f) * 6) * (0.55f + 0.45f * sin(PI * f)); }
                else { float h = 0.12f + 1.25f * f; up = cos(h); float s = sin(h); ca = cos(a0) * s - sin(a0) * bend; sa = sin(a0) * s + cos(a0) * bend; on = 0.8f * clamp(((crack - start) * 1.9f - f) * 6) * (1 - 0.85f * f); }
                m.point(ca * r, up * r + 0.05f, sa * r, (o == 0 ? 0.62f : o == 1 ? 0.19f : 0.08f) * wide * on, o == 0 ? alpha(0xFFE06A14, 0.55f * on) : o == 1 ? alpha(0xFFE89420, clamp(on * 3)) : alpha(0xFFFFE9A8, clamp(on * 3)));
            }
            m.ribbon(SOFT, o == 0, 0, 0.5f);
        }
    }

    // ------------------------------------------------------------------ Arms of the Morning
    private static final float HZ = 8;

    /** Two giant gentle arms in wide silk sleeves reach past her on both sides along the ground, open hands first; they gather the foes together and close their hands over them. */
    private static void arms(MagicMesh m, float t) {
        if (t <= 0 || t >= 78) return;
        float in = smooth((t - 1) / 12), scoop = smooth((t - 11) / 18), shut = smooth((t - 25) / 9), gone = smooth((t - 60) / 17), lift = 0.25f * smooth((t - 34) / 14);
        m.hold(HZ);
        for (int s = -1; s <= 1; s += 2) arm(m, t, s, in, scoop, shut, gone, lift);
        float held = smooth((t - 24) / 8) * (1 - smooth((t - 60) / 14)), pull = span(t, 12, 17, 26, 32);
        m.sign(SOFT, true, 0, 0.04f, HZ, 0, 1, 0, 4.6f * held, 0, alpha(AMBER, 0.75f * held)); m.halo(0, 1.4f, HZ, 1.2f, 3.6f * held, alpha(0xFFF08A4A, 0.5f)); m.light(0, 1.3f, HZ, 1.5f * held, GOLD, 0.65f);
        for (int i = 0; i < 12; i++) {                                              // the grass and the light on it are drawn along with them
            float a = i * 0.5236f + 0.2f, e = frac(t / 13 + rnd(i, 1)), r = 6.5f * (1 - e) + 0.7f;
            for (int q = 0; q <= 4; q++) { float g = r + 0.35f * q * (1 - e), b = a + 0.10f * q; m.point(cos(b) * g, 0.10f + 0.03f * q, HZ + sin(b) * g, 0.10f * sin(PI * q / 4f) + 0.01f, alpha(i % 2 == 0 ? AMBER : 0xFFE86A90, 0.75f * pull * sin(PI * e))); }
            m.ribbon(SOFT, true, 0, 0.5f);
        }
        motes(m, 0, 0.6f, HZ, 1.9f, 3.4f, (t - 30) / 46, 14, 6, GOLD);
        m.hold(-1);
    }
    private static void arm(MagicMesh m, float t, int s, float in, float scoop, float shut, float gone, float lift) {
        final float size = 1.85f;
        float hot = 0.10f + 0.05f * sin(t * 0.17f) + 0.65f * gone, wx = s * mix(mix(7.6f, 5.6f, in), 1.42f, scoop), wy = 0.98f + lift + 0.35f * (1 - in), wz = HZ + mix(-10.5f, mix(-3.6f, -2.35f, scoop), in);
        float yaw = mix(0.42f, -0.30f, scoop), dx = s * sin(yaw), dy = -0.02f - 0.10f * (1 - in), dz = cos(yaw), roll = 0.62f * (1 - in) + 0.95f * shut;              // the palm looks inward, at the end it bends over them
        float px = -s * cos(yaw) * cos(roll), py = -sin(roll) * (shut > 0 ? 1 : -1) * 0.75f, pz = s * s * sin(yaw) * cos(roll);
        float hid = 7.0f * (1 - smooth((t - 0.5f) / 11)), cut = hid - 5.0f;                       // how far it still sits in the mist, in its own lengths
        wx -= dx * hid * size; wy -= dy * hid * size; wz -= dz * hid * size;
        side(dx, dy, dz, px, py, pz);
        float yx = N[0], yy = N[1], yz = N[2], xx = A[0], xy = A[1], xz = A[2], zx = xy * yz - xz * yy, zy = xz * yx - xx * yz, zz = xx * yy - xy * yx;
        Props.thing(m, KIT, s < 0 ? PALM : PALM_L, wx, wy, wz, yx, yy, yz, xx, xy, xz, size, cut, 9, 1, hot, 0xFFFFE2B8, smooth(gone * 1.3f - 0.1f));
        side(dx, dy, dz, -s * cos(yaw), 0, sin(yaw));                                  // the sleeve hangs straight down whatever the hand does
        Props.thing(m, KIT, s < 0 ? SLEEVE_ARM : SLEEVE_ARM_L, wx, wy, wz, N[0], N[1], N[2], A[0], A[1], A[2], size, cut, 9, 1, hot, 0xFFFFE2B8, smooth(gone * 1.3f - 0.3f));
        float way = s < 0 ? 1 : -1;                                                    // the thumb is at +x of the right hand, at -x of the left
        if (cut < 0.9f) for (int f = 0; f < 4; f++) {
            float long_ = (f == 0 ? 0.86f : f == 1 ? 1.0f : f == 2 ? 0.95f : 0.78f) * 0.40f * size, kx = way * (0.34f - 0.225f * f), curl = 0.10f + 0.05f * sin(t * 0.13f + f) + 0.22f * scoop + 0.62f * shut, spread = way * (0.16f - 0.10f * f) * (1 - 0.8f * shut), bend = 0.5f * curl;
            float x = wx + (xx * kx + yx * 0.94f - zx * 0.02f) * size, y = wy + (xy * kx + yy * 0.94f - zy * 0.02f) * size, z = wz + (xz * kx + yz * 0.94f - zz * 0.02f) * size;
            for (int j = 0; j < 3; j++) {
                float cb = cos(bend), sb = sin(bend), ax = yx * cb + zx * sb + xx * spread, ay = yy * cb + zy * sb + xy * spread, az = yz * cb + zz * sb + xz * spread, l = len(ax, ay, az), g = long_ * (1 - 0.13f * j);
                ax /= l; ay /= l; az /= l;
                face(m, JOINT, x, y, z, ax, ay, az, zx * cb - yx * sb, zy * cb - yy * sb, zz * cb - yz * sb, g, hot, 0xFFFFE2B8, smooth(gone * 1.3f - 0.05f));
                x += ax * g * 0.96f; y += ay * g * 0.96f; z += az * g * 0.96f; bend += curl;
            }
        }
        float x = wx + (xx * way * 0.56f + yx * 0.36f + zx * 0.10f) * size, y = wy + (xy * way * 0.56f + yy * 0.36f + zy * 0.10f) * size, z = wz + (xz * way * 0.56f + yz * 0.36f + zz * 0.10f) * size, bend = 0.15f + 0.45f * shut;
        if (cut < 0.4f) for (int j = 0; j < 2; j++) {
            float cb = cos(bend), sb = sin(bend), sp = way * (0.75f - 0.35f * shut - 0.2f * j), ax = yx * cb + zx * sb + xx * sp, ay = yy * cb + zy * sb + xy * sp, az = yz * cb + zz * sb + xz * sp, l = len(ax, ay, az), g = (0.40f - 0.05f * j) * size;
            ax /= l; ay /= l; az /= l;
            face(m, JOINT, x, y, z, ax, ay, az, zx, zy, zz, g * 1.0f, hot, 0xFFFFE2B8, smooth(gone * 1.3f - 0.05f));
            x += ax * g * 0.95f; y += ay * g * 0.95f; z += az * g * 0.95f; bend += 0.35f;
        }
        float fx = wx + dx * cut * size, fy = wy + dy * cut * size, fz = wz + dz * cut * size;                                 // the end of the sleeve, which dissolves into wisps of morning
        float mist = smooth(t / 5) * (1 - gone);
        wisps(m, t + s, fx + dx * 0.7f, fy + dy * 0.7f, fz + dz * 0.7f, -dx, -dy, -dz, 0.95f, 5.2f, 7, 0xFFC87A66, 0xFFFFE4C8, mist);
        for (int i = 0; i < 4; i++) { float a = i * 1.571f + 0.4f; haze(m, fx - dx * 0.25f + cos(a) * 0.35f, fy + sin(a) * 0.35f, fz - dz * 0.25f, 0.95f, i % 2 == 0 ? 0xFFF4C09C : CREAM, 0.75f * mist); }
    }
}
