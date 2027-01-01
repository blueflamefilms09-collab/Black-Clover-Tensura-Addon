package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * The four newer attacks of the Gale Lancer (docs/owner/art/follower_rework/new_effects_4.md, section gale): wind in broad green bands with a white crest that carries real things (GaleModels, modelled in Blender).
 * Blocks, the caster stands at 0 0 0 and looks along +z, its right hand at -x. Nothing is kept between two pictures, nothing is made anew per picture.
 */
final class GaleMoves {
    private GaleMoves() {}
    static final java.util.Set<String> MOVES = java.util.Set.of("gust_thrust", "leaf_blade_rain", "cyclone_ring", "winds_blessing");
    static boolean draw(String move, MagicMesh m, float t) {
        if (t <= 0) return MOVES.contains(move);
        switch (move) {
            case "gust_thrust" -> thrust(m, t);
            case "leaf_blade_rain" -> leaves(m, t);
            case "cyclone_ring" -> cyclone(m, t);
            case "winds_blessing" -> blessing(m, t);
            default -> { return false; }
        }
        return true;
    }

    private static final float PI = (float) Math.PI, TAU = PI * 2;
    private static final int KIT = KIT_GALE, SIGN = SIGN_GALE, WHITE = 0xFFFFFFFF, DEEP = 0xFF04553A, GREEN = 0xFF0C8A52, JADE = 0xFF2FBF78, MINT = 0xFFA6F2C4, CREST = 0xFFF2FFF6, GOLD = 0xFFF2B53A, EARTH = 0xFF6E4A2C, SOIL = 0xFFA88860;

    // ------------------------------------------------------------------ tools: solid things
    /** The way the next thing is turned: its side, up and front, set by {@link #turn}, {@link #along} or {@link #stand}. */
    private static float sx, sy, sz, ux, uy, uz, fx, fy, fz;
    /** For the next things until the next turn: size along their own axes, how far they turn to the light {@link #tone}, how far they have fallen to dust, the dye of the faces that take one, one part only (-1 = all). */
    private static float wide, tall, deep, hot, gone;
    /** A stalk that bends over its whole height {@link #high} towards its front (radians at the top); a silk fish that swims: how far, where in its beat, how much it hangs, how full of wind it is. */
    private static float bend, high, swim, beat, limp, full;
    private static int tone, dye, only;
    private static final float[] w = new float[12], at = new float[8], see = new float[10], p = new float[3];
    private static final int[] q = new int[4];

    /** Yaw to its left (+x), pitch = the nose goes up, roll round the way it looks. */
    private static void turn(float yaw, float pitch, float roll) {
        float c = cos(pitch), a = cos(yaw), b = sin(yaw); fx = b * c; fy = sin(pitch); fz = a * c;
        float vx = -fy * b, vy = c, vz = -fy * a, k = cos(roll), s = sin(roll);
        sx = a * k + vx * s; sy = vy * s; sz = -b * k + vz * s; ux = vx * k - a * s; uy = vy * k; uz = vz * k + b * s; plain();
    }
    private static void plain() { wide = tall = deep = full = 1; hot = gone = bend = swim = limp = 0; tone = MINT; dye = WHITE; only = -1; }
    private static void along(float dx, float dy, float dz, float roll) { turn((float) Math.atan2(dx, dz), (float) Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)), roll); }
    /** The axes are turned on round their own up (a), side (b) and front (c). */
    private static void more(float a, float b, float c) {
        float k = cos(a), s = sin(a), x = sx * k - fx * s, y = sy * k - fy * s, z = sz * k - fz * s; fx = fx * k + sx * s; fy = fy * k + sy * s; fz = fz * k + sz * s; sx = x; sy = y; sz = z;
        k = cos(b); s = sin(b); x = ux * k - fx * s; y = uy * k - fy * s; z = uz * k - fz * s; fx = fx * k + ux * s; fy = fy * k + uy * s; fz = fz * k + uz * s; ux = x; uy = y; uz = z;
        k = cos(c); s = sin(c); x = sx * k + ux * s; y = sy * k + uy * s; z = sz * k + uz * s; ux = ux * k - sx * s; uy = uy * k - sy * s; uz = uz * k - sz * s; sx = x; sy = y; sz = z;
    }
    /** Where a thing's own point is in the world, into {@link #p}. */
    private static void spot(float x, float y, float z, float a, float b, float c) { p[0] = x + sx * a + ux * b + fx * c; p[1] = y + sy * a + uy * b + fy * c; p[2] = z + sz * a + uz * b + fz * c; }

    /** Draws a thing with its own zero at x y z, turned as {@link #turn} left it. */
    private static void show(MagicMesh m, Props.Model d, float x, float y, float z, float size) {
        if (size <= 0.01f || gone >= 1) return;
        float ex = m.eye(0), ey = m.eye(1), ez = m.eye(2), W = wide * size, H = tall * size, D = deep * size; boolean flip = W * H * D < 0; int there = gone <= 0 ? 0x96 : (int) (0x4C * (1 - gone));
        for (int i = 0; i < d.faces; i++) {
            int kind = d.kind[i] & 7; if (only >= 0 && d.part[i] != only) continue;
            for (int k = 0; k < 4; k++) {
                int o = i * 12 + k * 3; float a = d.at[o], b = d.at[o + 1], c = d.at[o + 2];
                if (bend != 0) { float g = bend * Math.max(0, b) / high, r = high / bend, s = sin(g), n = cos(g); b = r * s - c * s; c = r * (1 - n) + c * n; }
                if (swim != 0 || full != 1 || limp != 0) { float s = clamp(-c / 4.2f), f = mix(full, 1, 0.75f * clamp(1 - s * 5)); a = a * mix(f, 1, 0.25f) + swim * (0.15f + s) * sin(beat - s * 5.2f); b = b * f + swim * 0.35f * s * sin(beat * 0.7f - s * 4 + 1) - limp * s * s; }
                a *= W; b *= H; c *= D; w[k * 3] = x + sx * a + ux * b + fx * c; w[k * 3 + 1] = y + sy * a + uy * b + fy * c; w[k * 3 + 2] = z + sz * a + uz * b + fz * c;
            }
            float ax = w[6] - w[0], ay = w[7] - w[1], az = w[8] - w[2], bx = w[9] - w[3], by = w[10] - w[4], bz = w[11] - w[5], nx = ay * bz - az * by, ny = az * bx - ax * bz, nz = ax * by - ay * bx, l = len(nx, ny, nz);
            if (l < 1e-7f || w[1] < -0.3f && w[4] < -0.3f && w[7] < -0.3f && w[10] < -0.3f) continue;
            if (flip) l = -l; nx /= l; ny /= l; nz /= l;
            float vx = ex - (w[0] + w[6]) * 0.5f, vy = ey - (w[1] + w[7]) * 0.5f, vz = ez - (w[2] + w[8]) * 0.5f, v = 1 / Math.max(1e-3f, len(vx, vy, vz)); vx *= v; vy *= v; vz *= v;
            if (nx * vx + ny * vy + nz * vz <= 0) { if (kind != 4) continue; nx = -nx; ny = -ny; nz = -nz; }
            float lit = 0.86f + 0.17f * ny + 0.14f * (nx * 0.6f - nz * 0.8f), shine = 0;
            if (kind == 1 || kind == 2) { float hx = vx + 0.36f, hy = vy + 0.78f, hz = vz - 0.51f; shine = Math.max(0, (nx * hx + ny * hy + nz * hz) / len(hx, hy, hz)); shine *= shine; shine *= shine; shine *= shine; }
            for (int k = 0; k < 4; k++) {
                int c = d.col[i * 4 + k]; if ((d.kind[i] & 32) != 0) c = tint(c, dye);
                q[k] = there << 24 | shade(blend(blend(c, WHITE, 0.5f * shine * shine), tone, hot), mix(lit + 0.14f * shine, 1, 0.8f * hot)) & 0xFFFFFF; at[k * 2] = d.uv[i * 8 + k * 2]; at[k * 2 + 1] = d.uv[i * 8 + k * 2 + 1];
            }
            m.node(w[0], w[1], w[2], at[0], at[1], q[0]); m.node(w[3], w[4], w[5], at[2], at[3], q[1]); m.node(w[9], w[10], w[11], at[6], at[7], q[3]); m.node(w[6], w[7], w[8], at[4], at[5], q[2]); m.net(KIT, false, 2);
        }
    }
    private static float len(float x, float y, float z) { return (float) Math.sqrt(x * x + y * y + z * z); }
    private static int shade(int c, float k) { return c & 0xFF000000 | Math.min(255, Math.max(0, (int) ((c >> 16 & 255) * k))) << 16 | Math.min(255, Math.max(0, (int) ((c >> 8 & 255) * k))) << 8 | Math.min(255, Math.max(0, (int) ((c & 255) * k))); }
    private static int tint(int c, int d) { return c & 0xFF000000 | (c >> 16 & 255) * (d >> 16 & 255) / 255 << 16 | (c >> 8 & 255) * (d >> 8 & 255) / 255 << 8 | (c & 255) * (d & 255) / 255; }
    /** Up with a little too much and back: something that comes to stand. */
    private static float spring(float x) { x = clamp(x); float y = x - 1; return 1 + 2.6f * y * y * y + 1.6f * y * y; }

    // ------------------------------------------------------------------ tools: wind
    /** The line of the next band of wind: place, half its width as a way in the world (0 0 0 = it turns to your eye), how much of it is there. */
    private static final int KNOTS = 24;
    private static final float[] bx = new float[KNOTS], by = new float[KNOTS], bz = new float[KNOTS], bw = new float[KNOTS], wx = new float[KNOTS], wy = new float[KNOTS], wz = new float[KNOTS], ba = new float[KNOTS];
    private static int knots;
    /** How much of the dark side of the next band is there (a cut has hardly any). */
    private static float body = 1;
    private static void knot(float x, float y, float z, float half, float on) { knot(x, y, z, 0, 0, 0, half, on); }
    private static void knot(float x, float y, float z, float dx, float dy, float dz, float half, float on) { if (knots >= KNOTS) return; int i = knots++; bx[i] = x; by[i] = y; bz[i] = z; wx[i] = dx; wy[i] = dy; wz[i] = dz; bw[i] = half; ba[i] = on; }
    /** A band of wind through the knots: dark on one side, its bright crest on the other. {@code strip} 0 broad, 1 torn and thin, 2 dust; {@code side} -1 puts the crest on the other side. */
    private static void wind(MagicMesh m, int strip, float repeat, float scroll, int dark, int mid, int crest, float side) {
        int n = knots; knots = 0; if (n < 2) return; boolean any = false; for (int i = 0; i < n; i++) any |= bw[i] > 0.01f && ba[i] > 0.02f; if (!any) return;
        float dim = body; body = 1; float u0 = (strip * 64 + 1.5f) / 256, u1 = (strip * 64 + 62.5f) / 256;
        for (int i = 0; i < n; i++) {
            float x = wx[i], y = wy[i], z = wz[i];
            if (x == 0 && y == 0 && z == 0) { int a = Math.max(0, i - 1), b = Math.min(n - 1, i + 1); float dx = bx[b] - bx[a], dy = by[b] - by[a], dz = bz[b] - bz[a], vx = m.eye(0) - bx[i], vy = m.eye(1) - by[i], vz = m.eye(2) - bz[i]; x = dy * vz - dz * vy; y = dz * vx - dx * vz; z = dx * vy - dy * vx; }
            float k = side * bw[i] / Math.max(1e-5f, len(x, y, z)), v = scroll + repeat * i / (n - 1), on = clamp(ba[i]); x *= k; y *= k; z *= k;
            m.node(bx[i] - x, by[i] - y, bz[i] - z, u0, v, alpha(dark, on * dim)); m.node(bx[i] + x * 0.35f, by[i] + y * 0.35f, bz[i] + z * 0.35f, mix(u0, u1, 0.675f), v, alpha(mid, on * mix(dim, 1, 0.6f))); m.node(bx[i] + x, by[i] + y, bz[i] + z, u1, v, alpha(crest, on));
        }
        m.net(SIGN, false, 3);
    }
    /** One small picture of the wind's sheet, facing you: 0 puff, 1 curl, 2 leaf, 3 glint. */
    private static void card(MagicMesh m, int n, float x, float y, float z, float half, float turn, int col) {
        if (half < 0.01f || col >>> 24 < 6) return;
        m.facing(x, y, z, see); float c = cos(turn) * half, s = sin(turn) * half, ax = see[3] * c + see[6] * s, ay = see[4] * c + see[7] * s, az = see[5] * c + see[8] * s, dx = see[6] * c - see[3] * s, dy = see[7] * c - see[4] * s, dz = see[8] * c - see[5] * s, u0 = 192.5f / 256, u1 = 255.5f / 256, v0 = (n * 64 + 0.5f) / 256, v1 = (n * 64 + 63.5f) / 256;
        m.node(x - ax - dx, y - ay - dy, z - az - dz, u0, v1, col); m.node(x + ax - dx, y + ay - dy, z + az - dz, u1, v1, col); m.node(x - ax + dx, y - ay + dy, z - az + dz, u0, v0, col); m.node(x + ax + dx, y + ay + dy, z + az + dz, u1, v0, col); m.net(SIGN, false, 2);
    }
    private static void puff(MagicMesh m, float x, float y, float z, float half, int col, float on) { card(m, 0, x, Math.max(y, 0.6f * half), z, half, x * 3 + z, alpha(col, clamp(on))); }
    /** A small real leaf of the sheet is too small to see: a drawn one, dark behind and bright before. */
    private static void leaf(MagicMesh m, float x, float y, float z, float half, float turn, float on) { on = clamp(on); card(m, 2, x, y, z, half * 1.18f, turn, alpha(DEEP, on)); card(m, 2, x, y, z, half, turn, alpha(JADE, on)); }
    /** Clods of turf thrown out of a place: {@code e} 0..1 of their flight. */
    private static void clods(MagicMesh m, int n, int salt, float x, float z, float out, float up, float size, float e) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0; i < n; i++) { float a = TAU * (i + 0.7f * rnd(i, salt)) / n, r = out * (0.45f + 0.65f * rnd(i, salt + 1)) * ease(e), h = up * (0.5f + 0.7f * rnd(i, salt + 2)); turn(a + e * 4, e * 7 * (rnd(i, salt + 3) - 0.4f), e * 5); gone = clamp(e * 5 - 4); show(m, GaleModels.CLOD, x + cos(a) * r, Math.max(0.05f, 4 * h * e * (1 - e)), z + sin(a) * r, size * (0.7f + 0.7f * rnd(i, salt + 4))); }
    }

    // ------------------------------------------------------------------ Gust Thrust: 38 ticks, lands at 10. The swallow of wind
    private static final float FLY = 7.4f;
    /** Where the swallow is, into {@link #p}: out of the point of the spear, low down the lane, up at its end. */
    private static void way(float t) {
        float f = t - FLY, z = f < 6 ? 2.7f + 1.30f * f : 10.5f + 4.4f * (1 - (float) Math.exp(-(f - 6) * 0.17f)), c = Math.max(0, f - 4.8f); p[0] = 0.9f * smooth(c / 16) * sin(c * 0.13f); p[1] = 1.12f + 5.6f * (1 - (float) Math.exp(-c * c * 0.0075f)); p[2] = z;
    }
    private static void thrust(MagicMesh m, float t) {
        float pull = span(t, 0.5f, 5, 6.4f, 8);                                                                                      // the air is sucked to the point, grass and leaves with it
        if (pull > 0) {
            float tz = 1.95f, ty = 0.98f;
            for (int k = 0; k < 6; k++) {
                float a = TAU * k / 6 + 0.4f, far = 2.6f + 0.7f * (k % 2), run = t * 0.22f + k * 0.37f;
                for (int i = 0; i < 8; i++) { float f = i / 7f, r = far * (1 - f) * (1 - f) * (1 - 0.15f * pull), b = a + 0.9f * (1 - f); knot(cos(b) * r - 0.1f * f, Math.max(0.12f, ty + sin(b) * r * 0.8f), tz + 2.6f * (1 - f), (0.10f + 0.26f * f * (1 - f) * 4 * 0.6f) * pull, pull * smooth(f * 3.5f) * (1 - 0.75f * smooth((f - 0.8f) * 5))); }
                wind(m, 0, 0.7f, -run, DEEP, GREEN, CREST, k % 2 == 0 ? 1 : -1);
                float f = frac(run * 1.1f), r = far * (1 - f) * (1 - f), b = a + 0.9f * (1 - f); leaf(m, cos(b) * r, Math.max(0.2f, ty + sin(b) * r * 0.8f), tz + 2.6f * (1 - f), 0.17f, t * 0.9f + k, pull * 2 * (1 - f));
            }
        }
        float fly = t - FLY + 1.6f; if (fly <= 0) return;
        for (int i = 0; i < 9; i++) for (int s = -1; s <= 1; s += 2) {                                                                // the ground opens behind it, a furrow with a lip on both sides
            float z = 2.4f + 0.92f * i, e = (t - FLY - (z - 2.7f) / 1.3f) / 20; if (e <= 0 || e >= 1) continue; float jump = clamp(e * 4), up = 4 * jump * (1 - jump) * (0.7f + 0.8f * rnd(i, 7 + s)), x = s * (0.42f + 0.55f * ease(e * 3) + 0.25f * rnd(i, 9 + s)); turn(i * 2.1f + s + jump * 3, s * jump * 2.2f, s * (0.5f + jump)); gone = clamp(e * 4 - 3 + rnd(i, 13 + s));
            show(m, GaleModels.CLOD, x, 0.06f + up, z + 0.4f * jump, 0.75f + 0.65f * rnd(i, 11 + s)); if (e < 0.45f) puff(m, x * 1.3f, 0.35f + 0.9f * e, z, 0.45f + 1.3f * e, i % 3 == 0 ? MINT : SOIL, 0.75f * (1 - e / 0.45f));
        }
        float end = clamp((t - 28) / 8), live = smooth(fly / 1.6f);
        way(t); float x = p[0], y = p[1], z = p[2]; way(t + 0.5f); float dx = p[0] - x, dy = p[1] - y, dz = p[2] - z;
        for (int k = 0; k < 4; k++) {                                                                                               // the wind it drags: from both wing tips and both sides of its body
            float s = k % 2 == 0 ? 1 : -1, open = smooth((t - 12) / 5), off = k < 2 ? mix(0.75f, 2.1f, open) : 0.42f, wd = (k < 2 ? 0.42f : 0.52f) * (1 - end); int n = 16; float back = k < 2 ? 5.6f : 7.4f;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), u = t - f * back * 1.15f - 0.4f; if (u < FLY - 0.6f) u = FLY - 0.6f; way(u); float curl = 0.30f * f * sin(f * 7 - t * 0.55f + k * 1.6f); knot(p[0] + s * (off * (1 - 0.35f * f) + 0.45f * f), Math.max(0.2f, p[1] + (k < 2 ? 0.15f : -0.18f) + curl), Math.max(1.9f + 0.5f * f, p[2] - (k < 2 ? 0.9f : 2.3f) - f * 1.6f * open), wd * smooth(f * 6 + 0.15f) * (1 - 0.55f * f), live * (1 - f * f) * (1 - end)); }
            wind(m, 0, 1.4f, -t * 0.12f + k * 0.3f, DEEP, k < 2 ? JADE : GREEN, CREST, s);
        }
        float hit = (t - 9.4f) / 11;                                                                                                 // it goes through them: a wave of wind on both sides like the bow of a ship, and turf
        if (hit > 0 && hit < 1) {
            float o = ease(hit * 1.5f), on = 1 - smooth((hit - 0.35f) / 0.65f), hz = 5.4f;
            for (int s = -1; s <= 1; s += 2) for (int k = 0; k < 3; k++) {                                                          // each runs from its shoulder outward, up and back, and curls over at the top
                float far = (1.5f + 0.75f * k) * (0.35f + 0.75f * o), tall = (1.0f + 0.55f * k) * (0.35f + 0.75f * o), z0 = hz + 0.9f - 1.15f * k + 1.6f * o;
                for (int i = 0; i < 12; i++) { float f = i / 11f, c = Math.max(0, f - 0.62f) / 0.38f, a = c * 3.6f, g = 0.42f * (0.5f + 0.5f * o); knot(s * (0.45f + far * smooth(f / 0.62f) + g * sin(a)), 0.16f + tall * f * f * 1.3f * (f < 0.62f ? 1 : 1 - 0.35f * c) + g * (1 - cos(a)) * 0.5f, z0 - 2.6f * f - 0.3f * c, s * 0.35f, 0.9f, 0.25f, (0.50f - 0.05f * k) * smooth(f * 5 + 0.15f) * (1 - 0.5f * c), on * (1 - 0.35f * f)); }
                wind(m, 0, 0.9f, -t * 0.10f + k * 0.4f, DEEP, k == 1 ? JADE : GREEN, CREST, 1);
            }
            for (int k = 0; k < 8; k++) { float a = TAU * k / 8 + 0.3f; leaf(m, cos(a) * 2.5f * o, 1.3f + sin(a) * 1.6f * o, hz + (k % 3 - 1) * 0.9f, 0.24f, a + t * 0.5f, on * 1.4f); }
        }
        clods(m, 6, 21, 0, 5.2f, 2.3f, 1.8f, 1.0f, hit * 0.95f);
        // the swallow itself
        float open = smooth((t - 12.5f) / 5), size = (0.35f + 0.97f * live) * (1 - 0.25f * end), flap = open * (0.55f * sin((t - 12.5f) * 0.85f) * (1 - 0.55f * smooth((t - 22) / 4))) + 0.10f * (1 - open) * sin(t * 2.2f), bank = 0.5f * smooth((t - 15) / 8) * sin((t - 15) * 0.16f);
        along(dx, dy, dz, bank); hot = Math.max(0.75f * (1 - live), 0.5f * end); gone = end; show(m, GaleModels.SWALLOW, x, y, z, size);
        for (int s = -1; s <= 1; s += 2) {
            along(dx, dy, dz, bank); spot(x, y, z, s * 0.33f * size, 0.12f * size, 0.28f * size); float a = p[0], b = p[1], c = p[2]; float swept = mix(0.98f, 0.12f, open);
            more(s * swept, 0, s * (flap + mix(0.62f, 0.10f, open))); wide = s; hot = Math.max(0.75f * (1 - live), 0.5f * end); gone = end; show(m, GaleModels.WING, a, b, c, size * 1.02f);
        }
        if (end > 0) for (int k = 0; k < 9; k++) { float a = k * 2.4f, o = ease(end); leaf(m, x + cos(a) * 2.1f * o, y + sin(a) * 1.2f * o - 1.6f * end * end, z + sin(a * 2) * 1.2f * o, 0.22f, a + t * 0.4f, 1.6f * (1 - end)); }
    }

    // ------------------------------------------------------------------ Leaf Blade Rain: 46 ticks, lands at 16 19 22 26
    private static final float BLADE = 1.28f;
    private static final float[] LAND = {16, 19, 22, 26};
    private static final float TX = 1.45f, TZ = -1.15f;
    private static float bow(float t) {
        float pulled = -1.55f * smooth((t - 5.5f) / 6.5f) * (1 - 0.0f) - (t > 9 && t < 13.2f ? 0.05f * sin(t * 4.5f) : 0);
        if (t < 13.2f) return pulled - 0.02f; float f = t - 13.2f; return f < 1.8f ? mix(-1.55f, 1.25f, (float) Math.pow(f / 1.8f, 1.7)) : 1.25f * (float) Math.exp(-(f - 1.8f) * 0.13f) * cos((f - 1.8f) * 0.62f) + 0.03f;
    }
    /** The place on the bent sapling at height h, into {@link #p}. */
    private static void stem(float t, float h) { float b = bow(t), g = b * h / 4.4f, r = 4.4f / b; p[0] = TX; p[1] = r * sin(g); p[2] = TZ + r * (1 - cos(g)); }
    /** Where the blade k leaves its twig, and where it stands in the ground. */
    private static float footX, footZ, leanX, leanZ;
    private static void mark(MagicMesh m, int k) {
        int n = m.places; float x, z; boolean lone = false;
        if (n <= 0) { x = k == 0 ? -2.4f : k == 1 ? 0.6f : k == 2 ? 2.8f : -0.8f; z = k == 0 ? 6 : k == 1 ? 7.6f : k == 2 ? 5.4f : 9.4f;  }
        else { int i = k % n; x = m.place[i * 3]; z = m.place[i * 3 + 2]; lone = m.foes() < n || m.foes() < 4 && k >= m.foes(); }
        float a = 0.6f + k * 1.72f, r = lone ? 0.95f : 0.55f; leanX = cos(a); leanZ = sin(a); footX = x + leanX * r; footZ = z + leanZ * r;
    }
    private static void leaves(MagicMesh m, float t) {
        float grow = spring((t - 3.2f) / 6), end = smooth((t - 37) / 8), b = bow(t);
        if (t > 2.4f && t < 12) {                                                                                                    // the tap: the wind that lifts it runs together at its foot
            float on = span(t, 2.4f, 4, 7, 12);
            for (int k = 0; k < 4; k++) { float a0 = k * TAU / 4 + t * 0.16f; for (int i = 0; i < 9; i++) { float f = i / 8f, a = a0 + f * 1.9f, r = 1.7f * (1 - f) + 0.16f; knot(TX + cos(a) * r, 0.22f + 1.5f * f * f * grow, TZ + sin(a) * r, 0.26f * smooth(f * 4 + 0.1f) * (1 - 0.6f * f), on * (1 - 0.5f * f)); } wind(m, 0, 0.7f, -t * 0.1f + k * 0.3f, DEEP, GREEN, CREST, 1); }
            clods(m, 5, 33, TX, TZ, 1.1f, 0.8f, 0.7f, (t - 3.2f) / 11);
        }
        if (grow > 0 && end < 1) {
            turn(0, 0, 0); high = 4.4f; bend = b; tall = 1; hot = 0.35f * (1 - clamp((t - 3) / 6)) + 0.6f * end; gone = end; show(m, GaleModels.SAPLING, TX, 0, TZ, grow * (1 - 0.15f * end));
        }
        float whip = span(t, 13.2f, 14.6f, 15.5f, 20);                                                                              // the whip: the way of its crown stays in the air for a moment
        if (whip > 0) for (int k = 0; k < 3; k++) { for (int i = 0; i < 14; i++) { float f = i / 13f, g = mix(-1.45f, 1.20f, f * clamp((t - 13) / 1.8f)), h = 4.3f - 0.75f * k, r = 4.4f / g; if (Math.abs(g) < 0.03f) r = 4.4f / 0.03f * Math.signum(g + 1e-4f); float a = g * h / 4.4f; knot(TX + 0.25f * (k - 1), Math.abs(g) < 0.03f ? h : r * sin(a), TZ + (Math.abs(g) < 0.03f ? 0 : r * (1 - cos(a))), 0, cos(a), -sin(a), 0.36f - 0.06f * k, whip * smooth(f * 1.6f)); } wind(m, 0, 1.0f, -t * 0.14f + k * 0.3f, DEEP, JADE, CREST, 1); }
        for (int k = 0; k < 4; k++) {
            mark(m, k); float go = 13.7f + 0.75f * k + (k == 3 ? 1.6f : 0), land = LAND[k], f = (t - go) / (land - go), h = 4.25f - 0.62f * k, side = k % 2 == 0 ? 1 : -1; stem(Math.min(t, go), h); float x0 = p[0] + side * 0.12f, y0 = p[1], z0 = p[2], g = bow(Math.min(t, go)) * h / 4.4f;
            if (f <= 0) {                                                                                                            // still a leaf of the tree: it unrolls and strains
                float open = spring((t - 6 - 0.5f * k) / 5); if (open <= 0) continue; turn(side * 0.9f, 0, 0); float up = 0.75f; float dx = side * 0.75f, dy = up * cos(g) - 0.15f, dz = -up * sin(g) * -1 + 0.1f; along(dx, dy, dz, side * 0.6f + 0.06f * sin(t * 3 + k)); wide = 0.4f + 0.6f * open; hot = 0.25f * (1 - open); show(m, GaleModels.LAUREL, x0, y0, z0, 0.92f * open); continue;
            }
            float tip = 0.42f;                                                                                                       // how deep it goes in
            float ax = leanX * 0.52f, ay = -1, az = leanZ * 0.52f - 0.30f, l = 1 / len(ax, ay, az); ax *= l; ay *= l; az *= l; ax = -ax; az = -az;      // the way it comes down: slantwise, from above and outside
            float ex = footX - ax * (2.25f * BLADE - tip), ey = tip * ay - ay * 2.25f * BLADE, ez = footZ - az * (2.25f * BLADE - tip);
            if (f < 1) {
                float e = f * f * (1.6f - 0.6f * f), over = 1 - e, x = mix(x0, ex, e), z = mix(z0, ez, e), y = mix(y0, ey, e) + 3.4f * 4 * e * over * (0.55f + 0.1f * k), dive = smooth((f - 0.55f) / 0.4f);
                for (int i = 0; i < 10; i++) { float v = Math.max(0, f - i * 0.055f), c = v * v * (1.6f - 0.6f * v); knot(mix(x0, ex, c), mix(y0, ey, c) + 13.6f * c * (1 - c) * (0.55f + 0.1f * k), mix(z0, ez, c), 0.42f * (1 - i / 10f) + 0.04f, 1 - i / 10f); } wind(m, 0, 0.8f, -t * 0.2f, DEEP, JADE, CREST, side);
                float s = (t - go) * 1.5f * (1 - dive); turn(s * side, 0.15f * sin(s), 0.35f); float kx = fx, ky = fy, kz = fz; along(mix(kx, ax, dive), mix(ky, ay, dive), mix(kz, az, dive), side * 0.5f); show(m, GaleModels.LAUREL, x - fx * 1.1f * over, y - fy * 1.1f * over, z - fz * 1.1f * over, mix(0.95f, BLADE, f)); continue;
            }
            float s = t - land, tear = clamp((t - 30 - 1.2f * k) / 5), shake = 0.16f * (float) Math.exp(-s * 0.28f) * sin(s * 2.6f);
            if (tear < 1) { along(ax + shake * leanZ, ay, az - shake * leanX, side * 0.5f); gone = tear; hot = 0.7f * tear + 0.55f * (1 - clamp(s / 2.5f)); wide = 1 + 0.6f * tear; show(m, GaleModels.LAUREL, ex, ey, ez, BLADE); }
            float cut = s / 8;                                                                                                       // it cuts in: three long gashes of wind that open outward, and turf
            if (cut < 1) {
                float o = ease(cut * 1.4f), on = 1 - smooth((cut - 0.3f) / 0.7f);
                for (int j = 0; j < 2; j++) {                                                                                      // the way it came stays in the air as two broad crescents that open outward
                    float yaw = 0.6f + k * 1.72f + j * 1.9f, c = cos(yaw), d = sin(yaw), r = (1.75f + 0.45f * j) * (0.5f + 0.65f * o), a0 = 2.9f - 1.2f * o - j * 0.4f; if (s < j * 1.2f) continue;
                    for (int i = 0; i < 13; i++) { float v = i / 12f, a = a0 - v * 2.2f, e = r * 1.2f; float X = cos(a) * e, Y = Math.max(0.05f, 1.05f + sin(a) * r); knot(footX - leanX * 0.5f + c * X, Y, footZ - leanZ * 0.5f + d * X, c * cos(a), sin(a) + 0.01f, d * cos(a), (0.62f - 0.12f * j) * sin(PI * mix(0.02f, 0.98f, v)), on); }
                    body = 0.42f; wind(m, 0, 0.9f, -t * 0.12f + j * 0.25f, DEEP, j == 0 ? GREEN : JADE, CREST, 1);
                }
                for (int j = 0; j < 5; j++) { float a = TAU * j / 5 + k; puff(m, footX + cos(a) * 1.5f * o, 0.25f + 0.3f * o, footZ + sin(a) * 1.5f * o, 0.30f + 0.28f * o, j % 2 == 0 ? SOIL : MINT, 0.7f * on); }
                clods(m, 5, 40 + k, footX, footZ, 1.7f, 1.7f, 0.95f, cut);
            }
            float roll = clamp((t - 31 - 1.2f * k) / 10);                                                                             // torn open: the blade unrolls into two bands of wind that go up
            if (roll > 0 && roll < 1) { float on = smooth(roll * 5) * (1 - smooth((roll - 0.35f) / 0.65f)), o = ease(roll); for (int j = 0; j < 2; j++) { float w0 = j == 0 ? 1 : -1; for (int i = 0; i < 9; i++) { float v = i / 8f, a = w0 * (0.6f + 2.6f * v * o) + k; knot(footX + cos(a) * (0.2f + 0.9f * o * v), 0.3f + 1.9f * v + 1.0f * o, footZ + sin(a) * (0.2f + 0.9f * o * v), 0.34f * smooth(v * 4 + 0.1f) * smooth((1 - v) * 4), on); } wind(m, 0, 0.8f, -t * 0.1f, DEEP, JADE, CREST, w0); }
                for (int j = 0; j < 3; j++) { float a = j * 2.1f + k; leaf(m, footX + cos(a) * 1.1f * o, 1.0f + 1.7f * o + 0.4f * j, footZ + sin(a) * 1.1f * o, 0.2f, a + t * 0.4f, 1.5f * on); } }
        }
    }

    // ------------------------------------------------------------------ Cyclone Ring: 50 ticks, lands at 16
    /** The leaning axis of the whirlwind at height y, into {@link #p}; and how wide it is there. */
    private static void axis(float t, float y) { float a = 0.5f + t * 0.05f, k = 0.13f * y * smooth((t - 5) / 9); p[0] = cos(a) * k; p[2] = sin(a) * k; }
    private static float girth(float t, float y) { float hit = smooth((t - 14.5f) / 2.5f), open = smooth((t - 31) / 12); return (1.75f + 0.30f * hit + 0.44f * y) * (0.75f + 0.25f * smooth(t / 14)) + open * (0.5f + 0.75f * y); }
    private static void cyclone(MagicMesh m, float t) {
        float rise = 7.2f * smooth((t - 3.5f) / 11), spun = 0.035f * t * t * (t < 16 ? 1 : 0) + (t < 16 ? 0 : 0.035f * 256 + 0.62f * (t - 16) - 0.004f * (t - 16) * (t - 16)), end = smooth((t - 38) / 11);
        float over = span(t, 1.5f, 5, 12, 18);                                                                                      // the wind the turning spear draws over his head
        if (over > 0) for (int k = 0; k < 2; k++) { float a0 = -t * 0.35f * (1 + t * 0.03f) + k * PI; for (int i = 0; i < 11; i++) { float f = i / 10f, a = a0 + f * 2.5f, r = 1.6f + 0.5f * f; knot(-0.35f + cos(a) * r, 2.35f + 0.5f * f, sin(a) * r, cos(a) * 0.5f, 1, sin(a) * 0.5f, 0.24f * smooth(f * 4) * smooth((1 - f) * 3 + 0.1f), over); } wind(m, 0, 0.9f, -t * 0.1f, DEEP, JADE, CREST, 1); }
        if (rise > 0.1f) for (int k = 0; k < 12; k++) {                                                                              // six layers of two broad bands, each climbs a little and is wider than the one below
            int layer = k / 2; float y0 = 0.25f + 1.12f * layer, on = smooth((rise - y0) / 1.1f) * (1 - end); if (on <= 0) continue; float a0 = -spun * (1.15f - 0.07f * layer) + k * PI + layer * 1.05f, half = (0.50f + 0.06f * layer) * (0.6f + 0.4f * on) * (1 - 0.5f * end), arc = 2.45f - 0.7f * smooth((t - 31) / 12); int n = 11;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), a = a0 + f * arc, y = y0 + 0.95f * f + 0.10f * sin(a * 2 + t * 0.3f) + 1.0f * end * layer * 0.3f, r = girth(t, y) + 0.10f * sin(a * 3 + k); axis(t, y); float x = p[0] + cos(a) * r, z = p[2] + sin(a) * r, veil = layer < 2 ? 0.80f : 1; knot(x, y, z, cos(a) * 0.44f, 1, sin(a) * 0.44f, half * smooth(f * 3.5f + 0.05f) * smooth((1 - f) * 2.6f + 0.02f), on * veil); }
            wind(m, 0, 1.1f, -t * 0.05f + k * 0.21f, DEEP, k % 2 == 0 ? GREEN : JADE, CREST, 1);
        }
        for (int k = 0; k < 4 && rise > 1; k++) { float y0 = 0.7f + 1.6f * k, on = smooth((rise - y0) / 1.2f) * (1 - end), a0 = -spun * 1.45f + k * 2.3f; for (int i = 0; i < 9; i++) { float f = i / 8f, a = a0 + f * 1.7f, y = y0 + 0.5f * f, r = girth(t, y) + 0.45f; axis(t, y); knot(p[0] + cos(a) * r, y, p[2] + sin(a) * r, cos(a) * 0.4f, 1, sin(a) * 0.4f, 0.34f * smooth(f * 3) * smooth((1 - f) * 3), on); } wind(m, 1, 0.8f, -t * 0.09f, MINT, CREST, CREST, 1); }
        float hit = (t - 15) / 15;                                                                                                   // the ring: a wave of wind runs out over the grass to the edge of the ring, curling over
        if (hit > 0 && hit < 1) {
            float o = ease(hit * 1.35f), on = 1 - smooth((hit - 0.4f) / 0.6f), r = 1.7f + 3.5f * o; int n = 4;
            for (int j = 0; j < 2; j++) for (int k = 0; k < n; k++) {                                                               // a low wall in front, a flatter skirt that leans out over it
                float a0 = TAU * k / n - t * 0.10f + j * 0.78f; for (int i = 0; i < 9; i++) { float f = i / 8f, a = a0 + f * 1.15f, c = cos(a), d = sin(a), q0 = r + (j == 0 ? 0 : 0.35f) + 0.7f * f * o, up = ((j == 0 ? 0.45f : 0.75f) + 0.75f * f * f) * (0.5f + 0.7f * sin(PI * clamp(hit * 1.25f))) + 0.12f * sin(a * 5 + k); knot(c * q0, 0.1f + up, d * q0, c * (j == 0 ? 0.35f : 1.5f), 1, d * (j == 0 ? 0.35f : 1.5f), (j == 0 ? 0.62f : 0.45f) * smooth(f * 3 + 0.08f) * smooth((1 - f) * 3 + 0.05f), on); }
                wind(m, 0, 0.8f, -t * 0.09f + k * 0.3f, DEEP, j == 0 ? GREEN : JADE, CREST, 1);
            }
            clods(m, 9, 60, 0, 0, 4.9f, 1.8f, 1.05f, hit);
        }
        for (int k = 0; k < 12 && t > 6; k++) { float a = -spun * 1.1f + k * 2.4f, y = 0.6f + 6.2f * frac(k * 0.618f + t * 0.012f), on = smooth((rise - y) / 0.8f) * (1 - end); if (on <= 0) continue; axis(t, y); float r = girth(t, y) + 0.2f + 0.4f * rnd(k, 3); leaf(m, p[0] + cos(a) * r, y, p[2] + sin(a) * r, 0.24f, a * 2 + t * 0.3f, on); }
        // what it took from a farm: they fly round at their own height, and are flung out when it opens
        for (int k = 0; k < 3; k++) {
            float in = 7.5f + 1.6f * k, off = 33.5f + 1.2f * k, up = smooth((t - in) / 9), hy = k == 0 ? 4.1f : k == 1 ? 2.7f : 6.0f, a0 = 1.2f + k * 2.2f + (k == 1 ? 0.9f : 0); if (t <= in) continue;
            float g = Math.min(t, off), y = 0.4f + (hy - 0.4f) * up + 0.35f * sin(g * 0.35f + k), turnBy = -(g < 16 ? 0.035f * g * g : 0.035f * 256 + 0.40f * (g - 16)) * (0.55f + 0.08f * k), a = a0 + turnBy, r = girth(g, y) + 0.75f + 1.4f * (1 - up); axis(g, y); float x = p[0] + cos(a) * r, z = p[2] + sin(a) * r, f = t - off, size = (k == 0 ? 1.0f : k == 1 ? 1.45f : 1.25f) * smooth((t - in) / 3);
            if (f > 0) {
                float v = k == 2 ? 0.13f : 0.42f, tx = sin(a), tz = -cos(a); x += (cos(a) * 0.6f + tx * 0.8f) * v * f * (k == 2 ? 1 : 1 - 0.018f * f); z += (sin(a) * 0.6f + tz * 0.8f) * v * f * (k == 2 ? 1 : 1 - 0.018f * f); y += k == 2 ? -0.24f * f + 0.25f * sin(f * 0.6f) : 0.22f * f - 0.050f * f * f; if (k == 2) x += 0.5f * sin(f * 0.6f); float low = k == 0 ? 0.6f : k == 1 ? 0.45f : 0.2f; if (y < low) y = low + 0.25f * Math.abs(sin((t - off) * 0.9f)) * clamp((47 - t) / 5); size *= 1 - 0.001f * f;
            }
            float still = f > 0 ? Math.max(0, 1 - f * 0.04f) : 1, roll = turnBy * 1.9f * (k == 2 ? 0.5f : 1) + (f > 0 ? f * 0.35f * still : 0); if (k == 2) turn(-a + roll, 0.35f * sin(t * 0.35f), 0.4f * cos(t * 0.35f) + 0.25f); else turn(-a + roll * 0.4f, roll * 0.55f, 0.5f + roll * 0.7f); gone = clamp((t - 44.5f) / 5); show(m, k == 0 ? GaleModels.GATE : k == 1 ? GaleModels.BUCKET : GaleModels.HAT, x, y, z, size);
        }
    }

    // ------------------------------------------------------------------ Wind's Blessing: 58 ticks, lands at 16
    private static final int[] SILKS = {0xFF1FB56C, 0xFFF6FBF6, 0xFFF4B32E};
    private static void blessing(MagicMesh m, float t) {
        float note = span(t, 3, 5, 10.5f, 13), out = clamp((t - 47) / 10), mz = -2.6f, up = spring((t - 5) / 7), gust = t < 13.4f ? 0 : 1;
        if (note > 0) for (int k = 0; k < 3; k++) { float a = (k - 1) * 0.5f, s = frac(t * 0.05f + k * 0.33f); for (int i = 0; i < 9; i++) { float f = i / 8f, r = 0.45f + 2.4f * f * note; knot(0.05f + sin(a) * r, 1.62f + 0.55f * (k - 1) * f + 0.17f * sin(f * 9 - t * 0.9f) * f, cos(a) * r, 0.05f + 0.22f * f * (1.25f - f), note * smooth((1 - f) * 3)); } wind(m, 0, 0.6f, -s, DEEP, JADE, CREST, k == 0 ? -1 : 1); }      // the whistle
        if (up > 0 && out < 1) {
            turn(0, 0, 0); gone = smooth((out - 0.35f) / 0.65f); hot = 0.4f * (1 - clamp((t - 5) / 7)); show(m, GaleModels.MAST, 0, -7.8f * (1 - Math.min(1, up)) - 0.02f, mz, 1);
            float y = 7.55f - 7.8f * (1 - Math.min(1, up)); if (y > 0) { turn(0, 0, 0); more(0, 0, t * (0.08f + 0.35f * gust * (1 - out))); gone = smooth((out - 0.35f) / 0.65f); show(m, GaleModels.VANE, 0, y, mz + 0.28f, 0.95f); }
        }
        for (int k = 0; k < 3; k++) {
            float side = k == 0 ? 0 : k == 1 ? -1 : 1, size = k == 0 ? 1.32f : k == 1 ? 1.12f : 0.98f, x = side * 2.4f, y = (k == 0 ? 6.75f : k == 1 ? 5.15f : 3.75f) - 7.8f * (1 - Math.min(1, up)), roll = clamp((t - 9 - k * 0.8f) / 4.5f), fill = spring((t - 13.0f - 0.55f * k) / 3.2f), fold = smooth((t - 46 - k) / 6); if (roll <= 0 || fold >= 1) continue;
            float swing = t * 0.33f + k * 1.9f, hang = (1 - clamp(fill)) * 1.36f + 0.05f * sin(swing * 0.8f) - 0.10f + 1.1f * fold, z = mz + 0.35f, gx = x, gz = z;
            if (k > 0) { knots = 0; float cx = x, cy = 6.18f - 7.8f * (1 - Math.min(1, up)); rope(m, cx, cy, mz, x, y + 0.45f * size, z); rope(m, cx, cy, mz, x, y - 0.40f * size, z); } else { rope(m, 0, y + 0.55f, mz, 0, y + 0.45f * size, z); rope(m, 0, y - 0.75f, mz, 0, y - 0.40f * size, z); }
            turn(PI - side * 0.20f + 0.05f * sin(swing * 0.5f), hang, 0); deep = Math.max(0.12f, roll) * (1 - 0.6f * fold); swim = 0.62f * clamp(fill) * (1 - fold) + 0.06f; beat = swing * 1.9f; full = mix(0.26f, 1 + 0.10f * (float) Math.exp(-Math.max(0, t - 16) * 0.3f) * sin(t * 1.7f), clamp(fill)); full *= 1 - 0.7f * fold; limp = 0.35f * (1 - clamp(fill)); dye = SILKS[k]; gone = clamp(fold * 2 - 1); show(m, GaleModels.CARP, gx, y, gz, size);
        }
        float blow = span(t, 12.8f, 14.8f, 40, 49);                                                                                     // the tailwind: long bands from behind, over their heads and on
        if (blow > 0) for (int k = 0; k < 5; k++) { float x0 = (k - 2) * 1.5f, y0 = k % 3 == 0 ? 2.75f : k % 3 == 1 ? 1.6f : 4.6f, run = t * 0.55f - 8 + k * 0.7f, lead = ease((t - 12.8f - 0.25f * k) / 5.5f) * 12.5f; for (int i = 0; i < 16; i++) { float f = i / 15f, z = -5.8f + lead * f; knot(x0 + 0.5f * sin(z * 0.6f - t * 0.3f + k), y0 + 0.42f * sin(z * 0.75f - t * 0.34f + k * 1.7f), z, 0.3f, 1, 0, 0.32f * smooth(f * 4) * smooth((1 - f) * 3), blow * 0.9f); } wind(m, 0, 2.0f, -run * 0.10f, DEEP, k % 2 == 0 ? GREEN : JADE, CREST, k % 2 == 0 ? 1 : -1); }
        if (blow > 0) for (int k = 0; k < 10; k++) { float f = frac(t * 0.035f + k * 0.37f); leaf(m, (rnd(k, 5) - 0.5f) * 6.5f, 1.4f + 3.6f * rnd(k, 6) + 0.4f * sin(f * 9 + k), -5 + 11.5f * f, 0.20f, t * 0.35f + k, blow * smooth(f * 6) * smooth((1 - f) * 6)); }
        heels(m, t, 0, 0, 0); int n = m.places < 0 ? 3 : m.places;
        for (int i = 0; i < n; i++) { float x = m.places < 0 ? i == 0 ? -2.6f : i == 1 ? 2.7f : 0.9f : m.place[i * 3], y = m.places < 0 ? 0 : m.place[i * 3 + 1], z = m.places < 0 ? i == 0 ? 2.0f : i == 1 ? 1.2f : 3.8f : m.place[i * 3 + 2]; if (len(x, y, z) > 0.6f) heels(m, t, x, y, z); }
    }
    private static void rope(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1) { if (y0 < 0) return; m.point(x0, y0, z0, 0.045f, 0xFF7A5A34); m.point(x1, y1, z1, 0.045f, 0xFF7A5A34); m.ribbon(SOFT, false, 0.02f, 0.49f); }
    /** The small tailwind at somebody's heels: two crests that come round the ankles from behind and run on ahead. */
    private static void heels(MagicMesh m, float t, float x, float y, float z) {
        float on = span(t, 13.6f, 15.6f, 44, 53); if (on <= 0) return; float pop = 1 + 0.6f * (float) Math.exp(-Math.max(0, t - 16) * 0.35f);
        for (int s = -1; s <= 1; s += 2) { for (int i = 0; i < 11; i++) { float f = i / 10f, a = -1.4f + 2.5f * f, r = (0.72f + 0.10f * sin(t * 0.4f + s)) * pop, zz = f < 0.75f ? sin(a) * r : sin(-1.4f + 2.5f * 0.75f) * r + (f - 0.75f) * 4.2f; knot(x + s * cos(a) * r * (f < 0.75f ? 1 : 1 + 0.2f * (f - 0.75f)), y + 0.42f + 0.30f * f + 0.08f * sin(f * 8 - t * 0.7f), z + zz - 0.1f, s * 0.35f, 1, 0, 0.30f * smooth(f * 5 + 0.1f) * smooth((1 - f) * 3), on); } wind(m, 0, 0.8f, -t * 0.09f, DEEP, JADE, CREST, 1); }
    }
}
