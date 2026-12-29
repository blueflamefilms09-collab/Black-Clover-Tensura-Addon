package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * The four newer attacks of the Cinder Sage (docs/owner/art/follower_rework/new_effects_4.md, section cinder): slow, small, wise fire and the things of an old hearth (CinderModels, modelled in Blender).
 * Blocks, the caster stands at 0 0 0 and looks along +z, its right hand at -x. Nothing is kept between two pictures, nothing is made anew per picture.
 */
final class CinderMoves {
    private CinderMoves() {}
    static final java.util.Set<String> MOVES = java.util.Set.of("ember_bolt", "falling_sparks", "ash_storm", "rekindle");
    static boolean draw(String move, MagicMesh m, float t) {
        if (t <= 0) return MOVES.contains(move);
        switch (move) {
            case "ember_bolt" -> bolt(m, t);
            case "falling_sparks" -> sparks(m, t);
            case "ash_storm" -> storm(m, t);
            case "rekindle" -> hearth(m, t);
            default -> { return false; }
        }
        return true;
    }

    private static final float PI = (float) Math.PI, TAU = PI * 2;
    private static final int KIT = KIT_CINDER, SIGN = SIGN_CINDER, WHITE = 0xFFFFFFFF, BLOOD = 0xFF7A1408, CRIMSON = 0xFFC02408, EMBER = 0xFFF2580E, FLAMING = 0xFFFF8A1E, AMBER = 0xFFFFC23C, HOT = 0xFFFFF0A8, SOOT = 0xFF2A2220, ASH = 0xFF8E827C, PALE = 0xFFD8CEC6, DUSK = 0xFF4A3E3A;

    // ------------------------------------------------------------------ tools: solid things
    /** The way the next thing is turned: its side, up and front, set by {@link #turn}, {@link #along} or {@link #stand}. */
    private static float sx, sy, sz, ux, uy, uz, fx, fy, fz;
    /** For the next things until the next turn: size along their own axes, how far they turn to the glow {@link #tone}, how much of their own colour is left (a dead coal is dark), how far they have fallen to ash, one part only (-1 = all). */
    private static float wide, tall, deep, hot, gone, lum;
    /** Leather between two boards: how far it is open at the hinge and how much more behind it; a beard that swings: how far, below which height. */
    private static float open, wedge, swing;
    private static int tone, only;
    private static final float[] w = new float[12], at = new float[8], see = new float[10], p = new float[3];
    private static final int[] q = new int[4];

    /** Yaw to its left (+x), pitch = the nose goes up, roll round the way it looks. */
    private static void turn(float yaw, float pitch, float roll) {
        float c = cos(pitch), a = cos(yaw), b = sin(yaw); fx = b * c; fy = sin(pitch); fz = a * c;
        float vx = -fy * b, vy = c, vz = -fy * a, k = cos(roll), s = sin(roll);
        sx = a * k + vx * s; sy = vy * s; sz = -b * k + vz * s; ux = vx * k - a * s; uy = vy * k; uz = vz * k + b * s; plain();
    }
    private static void plain() { wide = tall = deep = lum = 1; hot = gone = open = wedge = swing = 0; tone = FLAMING; only = -1; }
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
                if (open > 0) b = 0.96f + b * (open + wedge * (0.78f - c));
                if (swing != 0) { float s = Math.max(0, -0.9f - b) / 3; a += swing * s * s; c += 0.4f * swing * s; }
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
                int c = d.col[i * 4 + k];
                q[k] = there << 24 | shade(blend(blend(c, WHITE, 0.5f * shine * shine), tone, hot), mix(lit + 0.14f * shine, 1, 0.8f * hot) * lum) & 0xFFFFFF; at[k * 2] = d.uv[i * 8 + k * 2]; at[k * 2 + 1] = d.uv[i * 8 + k * 2 + 1];
            }
            m.node(w[0], w[1], w[2], at[0], at[1], q[0]); m.node(w[3], w[4], w[5], at[2], at[3], q[1]); m.node(w[9], w[10], w[11], at[6], at[7], q[3]); m.node(w[6], w[7], w[8], at[4], at[5], q[2]); m.net(KIT, false, 2);
        }
    }
    private static float len(float x, float y, float z) { return (float) Math.sqrt(x * x + y * y + z * z); }
    private static int shade(int c, float k) { return c & 0xFF000000 | Math.min(255, Math.max(0, (int) ((c >> 16 & 255) * k))) << 16 | Math.min(255, Math.max(0, (int) ((c >> 8 & 255) * k))) << 8 | Math.min(255, Math.max(0, (int) ((c & 255) * k))); }
    /** Up with a little too much and back: something that comes to stand. */
    private static float spring(float x) { x = clamp(x); float y = x - 1; return 1 + 2.6f * y * y * y + 1.6f * y * y; }

    // ------------------------------------------------------------------ tools: fire and ash
    /** The line of the next band: place, half its width as a way in the world (0 0 0 = it turns to your eye), how much of it is there. */
    private static final int KNOTS = 24;
    private static final float[] bx = new float[KNOTS], by = new float[KNOTS], bz = new float[KNOTS], bw = new float[KNOTS], wx = new float[KNOTS], wy = new float[KNOTS], wz = new float[KNOTS], ba = new float[KNOTS];
    private static int knots;
    private static void knot(float x, float y, float z, float half, float on) { knot(x, y, z, 0, 0, 0, half, on); }
    private static void knot(float x, float y, float z, float dx, float dy, float dz, float half, float on) { if (knots >= KNOTS) return; int i = knots++; bx[i] = x; by[i] = y; bz[i] = z; wx[i] = dx; wy[i] = dy; wz[i] = dz; bw[i] = half; ba[i] = on; }
    /** A band through the knots, the same on both sides: {@code strip} 0 fire that flows, 1 folds of ash, 2 embers that creep. {@code size} of its width; the knots stay for another band inside it when {@code more}. */
    private static void band(MagicMesh m, int strip, float repeat, float scroll, float size, int edge, int core, boolean more) {
        int n = knots; if (!more) knots = 0; if (n < 2) return; boolean any = false; for (int i = 0; i < n; i++) any |= bw[i] > 0.01f && ba[i] > 0.02f; if (!any) return;
        float u0 = (strip * 64 + 1.5f) / 256, u1 = (strip == 2 ? 158.5f : strip * 64 + 62.5f) / 256, rag = strip == 0 ? 0.30f : 1;
        for (int i = 0; i < n; i++) {
            float x = wx[i], y = wy[i], z = wz[i];
            if (x == 0 && y == 0 && z == 0) { int a = Math.max(0, i - 1), b = Math.min(n - 1, i + 1); float dx = bx[b] - bx[a], dy = by[b] - by[a], dz = bz[b] - bz[a], vx = m.eye(0) - bx[i], vy = m.eye(1) - by[i], vz = m.eye(2) - bz[i]; x = dy * vz - dz * vy; y = dz * vx - dx * vz; z = dx * vy - dy * vx; }
            float k = size * bw[i] / Math.max(1e-5f, len(x, y, z)), v = scroll + repeat * i / (n - 1), on = clamp(ba[i]); x *= k; y *= k; z *= k;
            m.node(bx[i] - x, by[i] - y, bz[i] - z, u0, v, alpha(edge, on * rag)); m.node(bx[i], by[i], bz[i], (u0 + u1) / 2, v, alpha(core, on)); m.node(bx[i] + x, by[i] + y, bz[i] + z, u1, v, alpha(edge, on * rag));
        }
        m.net(SIGN, false, 3);
    }
    /** Where the small pictures lie on the sheet, u0 v0 u1 v1: 0-3 a licking flame, 4 cloudlet of ash, 5 spark, 6 flake, 7 one long lick. */
    private static final int[] PICTURES = {160, 0, 208, 64,  160, 64, 208, 128,  160, 128, 208, 192,  160, 192, 208, 256,  208, 0, 256, 64,  208, 64, 256, 112,  208, 112, 256, 144,  208, 144, 256, 256};
    private static final int CLOUDLET = 4, GLINT = 5, FLAKE = 6, TONGUE = 7;
    /** One of them from its middle, {@code ax..} half its width and {@code dx..} half its height. */
    private static void picture(MagicMesh m, int n, float x, float y, float z, float ax, float ay, float az, float dx, float dy, float dz, int col) {
        if (col >>> 24 < 6) return; float u0 = (PICTURES[n * 4] + 0.5f) / 256, u1 = (PICTURES[n * 4 + 2] - 0.5f) / 256, v0 = (PICTURES[n * 4 + 1] + 0.5f) / 256, v1 = (PICTURES[n * 4 + 3] - 0.5f) / 256;
        m.node(x - ax - dx, y - ay - dy, z - az - dz, u0, v1, col); m.node(x + ax - dx, y + ay - dy, z + az - dz, u1, v1, col); m.node(x - ax + dx, y - ay + dy, z - az + dz, u0, v0, col); m.node(x + ax + dx, y + ay + dy, z + az + dz, u1, v0, col); m.net(SIGN, false, 2);
    }
    /** ... facing you. */
    private static void card(MagicMesh m, int n, float x, float y, float z, float half, float turn, int col) {
        if (half < 0.01f) return; m.facing(x, y, z, see); float c = cos(turn) * half, s = sin(turn) * half;
        picture(m, n, x, y, z, see[3] * c + see[6] * s, see[4] * c + see[7] * s, see[5] * c + see[8] * s, see[6] * c - see[3] * s, see[7] * c - see[4] * s, see[8] * c - see[5] * s, col);
    }
    private static void puff(MagicMesh m, float x, float y, float z, float half, int col, float on) { if (on > 0.02f) card(m, CLOUDLET, x, Math.max(y, 0.6f * half), z, half * 1.25f, x * 3 + z, alpha(col, 0.56f + 0.44f * clamp(on))); }      // the picture is thin: a little of it eaten away is already much
    /** ... long along a way, its broad side to you. */
    private static void dash(MagicMesh m, int n, float x, float y, float z, float dx, float dy, float dz, float half, int col) {
        float vx = m.eye(0) - x, vy = m.eye(1) - y, vz = m.eye(2) - z, a = dy * vz - dz * vy, b = dz * vx - dx * vz, c = dx * vy - dy * vx, k = half / Math.max(1e-5f, len(a, b, c)); picture(m, n, x, y, z, a * k, b * k, c * k, dx, dy, dz, col);
    }
    /** A spark that flies: a red-golden streak with a hot middle. */
    private static void spark(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float half, float on) { on = clamp(on); if (y < 0.03f || on < 0.03f) return; dash(m, GLINT, x, y, z, dx * 1.4f, dy * 1.4f, dz * 1.4f, half * 1.35f, alpha(EMBER, 0.85f * on)); dash(m, GLINT, x, y, z, dx * 0.9f, dy * 0.9f, dz * 0.9f, half * 0.6f, alpha(AMBER, 0.8f * on)); }
    /** A flame with its foot at x y z: dark red behind, two orange ones that lick up one after the other, a yellow heart. Each layer is born low, climbs, thins out and starts again as another picture. */
    private static void flame(MagicMesh m, float x, float y, float z, float high, float t, float seed, float leanX, float leanZ, float on) {
        on = clamp(on); if (high < 0.04f || on < 0.03f) return;
        float vx = m.eye(0) - x, vz = m.eye(2) - z, l = 1 / Math.max(1e-4f, len(vx, 0, vz));
        for (int k = 0; k < 4; k++) {
            float c = t * (k == 0 ? 0.13f : 0.17f) + seed * 1.37f + (k == 0 ? 0.25f : k * 0.5f), life = frac(c), h = high * (k == 0 ? 1.20f : k == 3 ? 0.62f : 1) * (0.80f + 0.34f * life), w = high * (k == 0 ? 0.58f : k == 3 ? 0.30f : 0.50f) * (1.04f - 0.14f * life) * ((int) (c * 7) % 2 == 0 ? 1 : -1);
            float a = (leanX + 0.10f * sin(c * 5)) * h, b = (leanZ + 0.10f * cos(c * 4)) * h, there = on * (k == 0 ? 0.86f : 1) * (0.42f + 0.58f * smooth(Math.min(life * 4, (1 - life) * 3)));
            picture(m, (int) (c + seed * 3 + k) & 3, x + a * 0.5f, y + h * 0.5f - 0.05f * h, z + b * 0.5f, vz * l * w, 0, -vx * l * w, a * 0.5f, h * 0.5f, b * 0.5f, alpha(k == 0 ? CRIMSON : k == 3 ? AMBER : EMBER, there));
        }
    }
    /** A long lick of fire from x y z along a way, two layers, that tears off as {@code on} falls. */
    private static void lick(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float half, float on) {
        if (on < 0.03f) return; dash(m, TONGUE, x + dx * 0.5f, y + dy * 0.5f, z + dz * 0.5f, dx * 0.5f, dy * 0.5f, dz * 0.5f, half, alpha(CRIMSON, on)); dash(m, TONGUE, x + dx * 0.40f, y + dy * 0.40f, z + dz * 0.40f, dx * 0.40f, dy * 0.40f, dz * 0.40f, half * 0.72f, alpha(FLAMING, on));
    }
    /** Fire round an axis that lies along z: rings (z, radius, how much of it) were given with {@link MagicMesh#ring}; the picture closes round it and streams towards -z. */
    private static void sheath(MagicMesh m, float x, float y, float z, int sides, float repeat, float scroll) { m.turned(SIGN, false, x, y, z, 0, 0, 1, sides, 0.25f, repeat, scroll, 0, 0, CORE); }
    /** A value between the rows of a table (tick, then numbers): smooth from row to row. */
    private static float key(float[] rows, int wide, int n, float t) {
        int last = rows.length / wide - 1; if (t <= rows[0]) return rows[n]; for (int i = 0; i < last; i++) if (t < rows[(i + 1) * wide]) return mix(rows[i * wide + n], rows[(i + 1) * wide + n], smooth((t - rows[i * wide]) / (rows[(i + 1) * wide] - rows[i * wide]))); return rows[last * wide + n];
    }

    // ------------------------------------------------------------------ Ember Bolt: 42 ticks, lands at 12. One coal, one breath, an arrow of fire
    /** tick, his left fist, then where the jaws of the tongs are. */
    private static final float[] TONGS = {0, .30f, .75f, .20f, .10f, .55f, .80f,  3, -.03f, 1.52f, .43f, -.40f, 1.93f, .82f,  4, -.05f, 1.54f, .41f, -.40f, 1.93f, .82f,  6.5f, .18f, 1.0f, .46f, .02f, 1.42f, .98f,  8.5f, .19f, 1.0f, .47f, .02f, 1.40f, 1.0f,  10, .48f, 1.67f, .37f, .52f, 2.25f, .50f,  11, .45f, 1.60f, .44f, .40f, 1.95f, .98f,  12, .29f, 1.21f, .55f, .22f, 1.26f, 1.20f,  26, .33f, 1.10f, .54f, .30f, 1.02f, 1.18f};
    private static final float OFF = 10.6f;
    private static float ahead(float t) { return Math.min(16, 1.0f + 3.1f * (t - OFF)); }
    private static void bolt(MagicMesh m, float t) {
        float hx = key(TONGS, 7, 1, t), hy = key(TONGS, 7, 2, t), hz = key(TONGS, 7, 3, t), jx = key(TONGS, 7, 4, t), jy = key(TONGS, 7, 5, t), jz = key(TONGS, 7, 6, t), have = smooth((t - 0.5f) / 1.5f) * (1 - smooth((t - 33) / 5)), heat = smooth((t - 7.4f) / 1.6f);
        if (have > 0) { along(jx - hx, jy - hy, jz - hz, 0.4f); gone = 1 - have; float s = 0.80f * len(jx - hx, jy - hy, jz - hz) / 0.55f * 0.86f; s = Math.min(s, 0.95f); show(m, CinderModels.TONGS, jx, jy, jz, s); }
        if (t < OFF) {                                                                                                               // the coal: in the staff, in the tongs, bright after one breath
            float s = (0.18f + 0.10f * smooth((t - 3) / 2) + 0.27f * heat) * smooth(t / 1.5f), cx = t < 3.6f ? -0.40f : jx, cy = t < 3.6f ? 1.93f : jy, cz = t < 3.6f ? 0.82f : jz + 0.05f;
            m.halo(cx, cy, cz, 0.3f, s * 2.4f, alpha(FLAMING, 0.55f * heat));
            turn(t * 0.12f, 0.4f, 0.3f); hot = 0.30f * heat; lum = 0.50f + 0.60f * heat; tone = AMBER; show(m, CinderModels.COAL, cx, cy, cz, s);
            if (heat > 0) for (int k = 0; k < 3; k++) flame(m, cx + (k - 1) * 0.12f, cy - 0.05f, cz, 0.72f * heat * (k == 1 ? 1.3f : 0.85f), t, k * 0.7f, 0, 0.35f, 1);
            float breath = span(t, 6.8f, 7.6f, 8.8f, 10);
            if (breath > 0) { for (int i = 0; i < 6; i++) { float f = i / 5f; knot(0.01f, 1.45f + 0.06f * f + 0.05f * sin(f * 7 - t * 1.4f), 0.34f + 1.5f * f, 0.05f + 0.20f * f, breath * (1 - 0.8f * f)); } band(m, 0, 0.5f, -t * 0.16f, 1, PALE, WHITE, false); for (int k = 0; k < 9; k++) { float f = frac(t * 0.17f + k * 0.377f), a = k * 2.4f; spark(m, cx + cos(a) * 0.55f * f, cy + 0.15f + (0.2f + 0.45f * sin(a)) * f, cz + 1.7f * f, cos(a) * 0.05f, 0.03f, 0.14f, 0.025f, breath * (1 - f)); } }
            m.light(cx, cy, cz, 0.9f, AMBER, 0.35f * heat);
            return;
        }
        float z = ahead(t), age = t - OFF, y = 1.30f + 0.75f * (float) Math.exp(-age * 1.1f), x = 0.34f * (float) Math.exp(-age * 0.9f), end = clamp((t - 15.4f) / 5), fly = 1 - end;
        int marks = 14;                                                                                                              // where it passed: burnt footmarks with a fire on each; one after the other flares up and goes out
        for (int i = 0; i < marks; i++) {
            float pz = 2.2f + i, px = (i & 1) == 0 ? 0.30f : -0.30f, born = OFF + (pz - 1.0f) / 3.1f + 0.4f, dies = 24.5f + i * 0.85f, on = smooth((t - born) / 1.6f), off = smooth((t - dies) / 2.4f); if (on <= 0 || t > dies + 6) continue;
            print(m, px, pz, 0.40f, on * (1 - smooth((t - dies - 1.5f) / 4)), off);
            float up = 1.05f + 0.45f * rnd(i, 3) + 0.7f * (float) Math.exp(-(t - born) * 0.35f) + 0.75f * smooth((t - dies + 2.5f) / 2.5f);
            flame(m, px, 0.02f, pz, up * on * (1 - 0.45f * off), t, i * 0.61f, 0, -0.10f - 0.45f * (float) Math.exp(-(t - born) * 0.5f), 1 - off);
            if (off > 0) { float f = clamp((t - dies) / 6); puff(m, px + 0.1f * sin(t * 0.3f + i), 0.4f + 1.7f * f, pz, 0.22f + 0.42f * f, 0xFF7A6E6A, 0.9f * (1 - f)); spark(m, px, 0.5f + 1.9f * f, pz + 0.2f * sin(i * 3f), 0, 0.12f, 0, 0.04f, 1 - f); }
        }
        if (fly > 0) {                                                                                                               // the coal, bare in front, and the fire that streams off it
            float g = smooth(age / 1.4f + 0.3f), len = Math.min(6.2f, 0.8f + z * 0.62f) * (0.35f + 0.65f * fly), beat = 1 + 0.06f * sin(t * 2.3f);
            for (int k = 0; k < 3; k++) {
                float L = len * (k == 0 ? 1 : k == 1 ? 0.86f : 0.58f), R = g * beat * (k == 0 ? 0.98f : k == 1 ? 0.76f : 0.46f); int c = k == 0 ? CRIMSON : k == 1 ? EMBER : AMBER, n = k == 2 ? 6 : 8;
                for (int i = 0; i <= n; i++) { float f = i / (float) n, r = R * (0.70f + 0.30f * smooth(f * 5)) * (1 - 0.80f * smooth((f - 0.12f) / 0.88f)) * (1 + 0.10f * sin(f * 11 - t * 1.7f + k)); m.ring(0.12f * g - L * f, Math.max(0.02f, r), alpha(c, fly * (0.98f - 0.62f * f) * (i == 0 ? 0.35f : 1))); }
                sheath(m, x, y, z, k == 2 ? 8 : 10, 0.9f, t * (0.15f + 0.04f * k) + k * 0.37f);
            }
            for (int k = 0; k < 9; k++) {                                                                                            // tongues that tear off its rim
                float q = frac(t * 0.21f + k * 0.377f), a = TAU * k / 9 + 0.4f * (int) (t * 0.21f + k * 0.377f), c = cos(a), d = sin(a), r = g * (0.52f + 0.42f * q), l = (1.1f + 1.1f * q) * g; lick(m, x + c * r, y + d * r, z - 0.2f - 2.4f * q * g, c * 0.42f * l, d * 0.42f * l + 0.1f, -l, 0.34f * g, fly * (1 - 0.75f * q));
            }
            turn(t * 0.35f, t * 0.6f, 0.4f); hot = 0.14f; tone = AMBER; gone = end; show(m, CinderModels.COAL, x, y, z, 1.22f * g);
            m.halo(x, y, z, 0.7f, 1.5f * g, alpha(FLAMING, 0.5f * fly)); for (int k = 0; k < 6; k++) { float q = frac(t * 0.3f + k * 0.29f), a = k * 2.2f; spark(m, x + cos(a) * (0.6f + 0.5f * q), y + sin(a) * (0.6f + 0.5f * q), z - 0.4f - 3 * q, 0, 0.02f, -0.22f, 0.045f, fly * (1 - q)); }
        }
        for (int k = 0; k < 9; k++) { float pz = 1.6f + 1.55f * k, s = (t - OFF - (pz - 1) / 3.1f - 1.6f) / 15; if (s > 0 && s < 1) puff(m, 0.25f * sin(k * 2.1f + t * 0.1f), 1.75f + 1.5f * s, pz - 0.4f * s, 0.45f + 0.95f * s, k % 2 == 0 ? 0xFF6E625E : ASH, 0.80f * smooth(s * 6) * (1 - smooth((s - 0.15f) / 0.85f))); }      // soot
        float hit = (t - 11.1f) / 9f;                                                                                                   // where it strikes the first: the fire bursts round it
        if (hit > 0 && hit < 1) {
            float o = ease(hit * 1.7f), on = 1 - smooth((hit - 0.35f) / 0.65f), cz = 5;
            for (int k = 0; k < 11; k++) { float a = TAU * (k + 0.7f * rnd(k, 6)) / 11, c = cos(a), d = sin(a), r = 0.25f + 0.35f * o, l = 2.9f * o * (0.55f + 0.6f * rnd(k, 8)); float w = k % 3 - 1, q = w == 0 ? 1 : 0.62f; lick(m, c * r * q, Math.max(0.15f, 1.35f + d * r * q), cz + 0.35f * w, c * l * q, Math.max(-0.7f, d * l * q) + 0.5f * hit, 0.80f * l * w, 0.62f * o, on); }
            for (int k = 0; k < 2; k++) { float r = (k == 0 ? 1.5f : 1.0f) * (0.35f + 0.65f * o); for (int i = 0; i <= 5; i++) { float g = PI * i / 5; m.ring(-cos(g) * r, Math.max(0.02f, sin(g) * r), alpha(k == 0 ? EMBER : AMBER, on * 0.95f)); } sheath(m, 0, 1.4f + 0.3f * hit, cz, 10, 0.7f, t * 0.09f + k * 0.4f); }      // a ball of fire that tears open
            for (int k = 0; k < 14; k++) { float a = TAU * rnd(k, 9), r = (1.0f + 2.2f * rnd(k, 10)) * o, h = 1.35f + sin(a) * r - 1.6f * hit * hit; spark(m, cos(a) * r, h, cz + (rnd(k, 11) - 0.3f) * 2.4f * o, cos(a) * 0.20f, sin(a) * 0.20f - 0.12f * hit, 0.05f, 0.055f, on); }
            m.light(0, 1.4f, cz, 2.4f, FLAMING, 0.4f * on);
        }
        if (end > 0) {                                                                                                               // at the end the coal bursts: chips roll away, a last fire where it lay
            float e = clamp((t - 15.4f) / 9); for (int k = 0; k < 7 && e < 1; k++) { float a = TAU * k / 7, r = 1.6f * ease(e * 1.4f) * (0.5f + 0.6f * rnd(k, 12)); turn(a + e * 6, e * 9, 0); lum = 1 - 0.6f * e; gone = clamp(e * 3 - 2); show(m, CinderModels.BIT, cos(a) * r, Math.max(0.12f, 1.3f + 2.2f * e * (1 - 2.1f * e)), 16 + sin(a) * r * 0.7f + 0.8f * e, 1.6f); }
            float b = clamp((t - 15.6f) / 7), q = 1 - smooth((b - 0.4f) / 0.6f); for (int k = 0; k < 8 && b < 1; k++) { float a = TAU * k / 8, l = 2.0f * ease(b * 1.8f); lick(m, 0.3f * cos(a), 1.2f + 0.3f * sin(a), 16, cos(a) * l, sin(a) * l + 0.3f, 0.3f, 0.5f, q); }
        }
    }
    private static void print(MagicMesh m, float x, float z, float half, float on, float cold) {
        if (on < 0.03f) return; int c = 0x96 << 24 | shade(blend(WHITE, 0xFF5A4A46, cold), 1 - 0.7f * cold) & 0xFFFFFF; if (on < 1) c = c & 0xFFFFFF | (int) (0x4C * on) << 24; float a = half * 0.67f, u0 = 128.5f / 256, u1 = 159.5f / 256, v0 = 128.5f / 256, v1 = 175.5f / 256;
        m.node(x + a, 0.03f, z - half, u0, v1, c); m.node(x - a, 0.03f, z - half, u1, v1, c); m.node(x + a, 0.03f, z + half, u0, v0, c); m.node(x - a, 0.03f, z + half, u1, v0, c); m.net(KIT, false, 2);
    }

    // ------------------------------------------------------------------ Falling Sparks: 52 ticks, lands at 20. The smithy crane and its grate of coals
    private static final float SPOT = 8, HOOK = 8.95f, POST = 12.3f;
    private static void sparks(MagicMesh m, float t) {
        float up = spring(t / 6.5f), sink = smooth((t - 45.5f) / 6), base = -7.6f * (1 - Math.min(1.02f, up)) - 0.1f - 7.6f * sink, late = t - 4.5f, yaw = -1.75f * (1 - spring(late / 7)) + 0.05f * sin(t * 0.35f) * (float) Math.exp(-t * 0.03f);
        float tip = 0.98f * smooth((t - 12.6f) / 3.0f) * (1 - smooth((t - 33) / 3.5f)) + (t > 13 ? 0.10f * sin((t - 13) * 0.75f) * (float) Math.exp(-(t - 13) * 0.08f) : 0) + (t > 36 ? 0.20f * sin((t - 36) * 0.62f) * (float) Math.exp(-(t - 36) * 0.07f) : 0), full = 1 - smooth((t - 15) / 14);
        for (int k = 0; k < 7; k++) { float s = t < 40 ? t / 9 - 0.05f * k : (t - 45.5f) / 6.5f; if (s > 0 && s < 1) puff(m, cos(k * 0.9f) * (0.8f + 0.9f * s), 0.2f + 0.4f * s, POST + sin(k * 0.9f) * (0.8f + 0.9f * s), 0.35f + 0.4f * s, k % 2 == 0 ? DUSK : ASH, 0.95f * sin(PI * s)); }
        turn(0, 0, 0); only = 0; show(m, CinderModels.CRANE, 0, base, POST, 1); turn(yaw, 0, 0); only = 1; show(m, CinderModels.CRANE, 0, base, POST, 1);
        spot(0, base, POST, 0, 5.70f, HOOK - POST); float gx = p[0], hy = p[1], gz = p[2], lag = 0.20f * (spring(late / 7) - spring((late - 1.5f) / 7)) * 3, gy = hy - 1.75f;
        turn(yaw + PI / 2, 0, -tip + lag * 0.3f);                                                                                       // its long side lies along the arm; the end towards him goes down
        gx += lag; show(m, CinderModels.GRATE, gx, gy, gz, 1, 0);
        if (full > 0.02f) { tall = 0.15f + 0.85f * full; lum = 0.95f + 0.12f * sin(t * 0.6f); hot = 0.10f; float k = 0.36f * (1 - tall); show(m, CinderModels.GRATE, gx - ux * k, gy - uy * k, gz - uz * k, 1, 1); }
        for (int s = -1; s <= 1; s += 2) { spot(gx, gy, gz, s * 1.47f, 0.56f, 0); chain(m, p[0], p[1], p[2], gx - lag, hy, gz + 0.02f * s); }
        if (full > 0.05f) for (int k = 0; k < 4; k++) { spot(gx, gy, gz, -0.9f + 0.6f * k, 0.45f, 0); flame(m, p[0], p[1], p[2], (0.75f + 0.2f * sin(k * 2f)) * full * smooth(t / 4), t, k * 0.9f, -lag, 0.1f, 1); }
        spot(gx, gy, gz, tip > 0 ? low() * 1.36f : 0, 0.42f, 0); float lx = p[0], ly = p[1], lz = p[2], pour = span(t, 13.8f, 15.5f, 27, 31), run = clamp((t - 13.8f) / 4.8f);
        if (pour > 0) {                                                                                                              // the stream, thick as sand from a shovel
            for (int j = 0; j < 2; j++) {
                for (int i = 0; i < 11; i++) { float f = i / 10f, s = f * run, tail = clamp((t - 27) / 4), q = mix(tail, 1, s); knot(lx + (j - 0.5f) * 0.55f * (1 - 0.3f * q) + 0.06f * sin(q * 9 - t), ly + 0.12f * sin(PI * clamp(q * 3)) - (ly - 0.1f) * q * q, lz - 1.15f * q, (0.34f + 0.42f * q) * smooth(f * 6 + 0.3f), pour * smooth((1 - f) * 6 + (run >= 1 ? 1 : 0))); }
                band(m, 0, 1.6f, -t * 0.22f + j * 0.4f, 1.2f, BLOOD, EMBER, true); band(m, 0, 1.2f, -t * 0.27f + j * 0.4f, 0.7f, FLAMING, AMBER, false);
            }
            for (int k = 0; k < 14; k++) { float q = frac(t * 0.17f + k * 0.381f); if (q > run) continue; spark(m, lx + (rnd(k, 1) - 0.5f) * (0.9f + 1.2f * q), ly - (ly - 0.1f) * q * q, lz - 1.15f * q + (rnd(k, 2) - 0.5f) * 1.1f * q, 0, -0.16f - 0.40f * q, -0.07f, 0.045f, pour); }
        }
        float mz = SPOT - 0.35f; int n = m.some(30, 16);
        for (int i = 0; i < n; i++) {                                                                                                // coals: fall, bounce twice, roll and glow on
            float s = t - 13.6f - i * 13f / n, cold = smooth((t - 36 - 6 * rnd(i, 3)) / 9); if (s <= 0) continue;
            float a = TAU * (i * 0.382f + 0.1f * rnd(i, 4)), far = 0.7f + 2.9f * (float) Math.sqrt(rnd(i, 5)), size = i % 4 == 0 ? 0.40f : 1.3f + 0.7f * rnd(i, 6), rest = i % 4 == 0 ? 0.16f : 0.13f * size, x, y, z, r, roll;
            if (s < 5.4f) { float q = s / 5.4f; x = lx + (rnd(i, 7) - 0.5f) * 0.9f; y = ly - (ly - rest) * q * q; z = lz - 1.15f * q; roll = s; }
            else { float b = s - 5.4f, h1 = clamp(b / 5.5f), h2 = clamp((b - 5.5f) / 4); r = far * (0.55f * h1 + 0.28f * h2 + 0.17f * ease((b - 9.5f) / 7)); y = rest + 4 * (1.05f + 0.8f * rnd(i, 8)) * h1 * (1 - h1) + 4 * 0.38f * h2 * (1 - h2); x = (rnd(i, 7) - 0.5f) * 0.9f + cos(a) * r; z = mz + sin(a) * r; roll = 5.4f + 6 * (1 - (float) Math.exp(-b * 0.13f)); }
            turn(a, roll * 0.9f, roll * 0.5f); hot = 0.10f * (1 - cold); lum = 0.92f - 0.62f * cold; gone = clamp((t - 46 - 3 * rnd(i, 9)) / 3); show(m, i % 4 == 0 ? CinderModels.COAL : CinderModels.BIT, x, y, z, size);
            if (s > 9 && i % 2 == 0) flame(m, x, y - 0.05f, z, (0.8f + 0.5f * rnd(i, 13)) * smooth((s - 9) / 3) * (1 - cold), t, i, 0, 0, 1);
            if (s > 5.4f && s < 9 && i % 2 == 0) flame(m, x, y - 0.1f, z, 0.6f * (1 - (s - 5.4f) / 3.6f), t, i, -0.8f * cos(a), -0.8f * sin(a), 1);
        }
        float hit = (t - 18.3f) / 10.5f;                                                                                                 // the first heap strikes: a crown of fire and golden sparks
        if (hit > 0 && hit < 1) {
            float o = ease(hit * 1.6f), on = 1 - smooth((hit - 0.4f) / 0.6f);
            for (int k = 0; k < 9; k++) { float a = TAU * k / 9 + 0.2f, r = (0.5f + 1.5f * o); flame(m, cos(a) * r, 0, mz + sin(a) * r, (2.3f - 0.9f * hit + 0.5f * rnd(k, 14)) * o * on, t, k * 0.7f, 0.55f * cos(a), 0.55f * sin(a), 1); }
            for (int k = 0; k < 18; k++) { float a = TAU * (k + 0.6f * rnd(k, 15)) / 18, v = 0.7f + 0.6f * rnd(k, 16), r = 0.4f + 4.1f * o * v, h = 0.2f + 12.5f * v * hit * (0.72f - hit); spark(m, cos(a) * r, h, mz + sin(a) * r, cos(a) * 0.30f, 0.42f * (0.42f - hit), sin(a) * 0.30f, 0.055f, on); }
            m.light(0, 0.8f, mz, 3, FLAMING, 0.4f * on);
        }
        for (int k = 0; k < 6; k++) { float s = frac((t - 24) / 17 + k * 0.29f); if (t > 24 + k && t < 50) puff(m, 2.1f * sin(k * 2.3f), 0.4f + 2.6f * s, mz + 2.1f * cos(k * 2.3f), 0.3f + 0.55f * s, k % 2 == 0 ? DUSK : SOOT, 0.75f * smooth(s * 6) * (1 - s) * (1 - smooth((t - 43) / 7))); }
    }
    /** Which end of the grate hangs lower just now. */
    private static float low() { return sy < 0 ? 1 : -1; }
    private static void show(MagicMesh m, Props.Model d, float x, float y, float z, float size, int part) { only = part; show(m, d, x, y, z, size); }
    /** A chain from its end to where it is hung: two crossed pictures of links. */
    private static void chain(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1) {
        float l = len(x1 - x0, y1 - y0, z1 - z0); if (y1 < 0 || l < 0.05f) return; float c = (x1 - x0) / l, d = (y1 - y0) / l, e = (z1 - z0) / l, u0 = 224.4f / 256, u1 = 239.6f / 256;
        for (int k = 0; k < 2; k++) {
            float ax = k == 0 ? 0 : d, ay = k == 0 ? -e : -c, az = k == 0 ? d : 0, q = 0.16f / Math.max(1e-4f, len(ax, ay, az)); ax *= q; ay *= q; az *= q; int n = Math.max(1, Math.round(l / 1.0f)), col = 0x96FFFFFF;
            for (int i = 0; i < n; i++) { float a = l * i / n, b = l * (i + 1) / n; m.node(x0 + c * a - ax, y0 + d * a - ay, z0 + e * a - az, u0, 63.5f / 256, col); m.node(x0 + c * a + ax, y0 + d * a + ay, z0 + e * a + az, u1, 63.5f / 256, col); m.node(x0 + c * b - ax, y0 + d * b - ay, z0 + e * b - az, u0, 32.5f / 256, col); m.node(x0 + c * b + ax, y0 + d * b + ay, z0 + e * b + az, u1, 32.5f / 256, col); m.net(KIT, false, 2); }
        }
    }

    // ------------------------------------------------------------------ Ash Storm: 60 ticks, lands at 18. The urn, the wall of ash and the two old men in it
    private static final float[] URN = {0, .40f, .80f, .35f, 0,  5, .48f, 1.25f, .52f, .1f,  10, .47f, 1.42f, .52f, 2.55f,  22, .47f, 1.38f, .52f, 2.75f,  30, .30f, 1.48f, .52f, 2.6f};
    private static final int AROUND = 17, UPWARD = 5;
    private static float wallR(float a, float h, float t) { return 4.05f + 0.10f * h + 0.42f * sin(a * 5 + h * 0.55f - t * 0.085f) + 0.20f * sin(a * 9 - h * 0.9f + t * 0.05f); }
    private static void storm(MagicMesh m, float t) {
        float hx = key(URN, 5, 1, t), hy = key(URN, 5, 2, t), hz = key(URN, 5, 3, t), lean = key(URN, 5, 4, t), have = smooth((t - 0.5f) / 3) * (1 - smooth((t - 30) / 6)), s = 0.80f;
        if (have > 0) {
            turn(0, -lean, 0.05f * sin(t * 0.8f)); gone = 1 - have; float ox = hx + 0.74f * s, oy = hy - uy * 0.36f * s, oz = hz - uz * 0.36f * s; show(m, CinderModels.URN, ox, oy, oz, s); spot(ox, oy, oz, 0, 0.72f * s, 0.10f);
            float run = clamp((t - 7) / 6), dry = clamp((t - 24) / 7); float x0 = p[0], y0 = p[1], z0 = p[2];
            if (run > 0 && dry < 1) {
                for (int i = 0; i < 15; i++) { float f = mix(dry, 1, i / 14f * run), q = clamp(f / 0.28f), g = clamp((f - 0.28f) / 0.72f); knot(x0 + 0.9f * g + 0.25f * sin(g * 7 - t * 0.2f) * g, f < 0.28f ? mix(y0, 0.22f, q * q) : 0.22f + 0.35f * g + 0.12f * sin(g * 11 - t * 0.4f), z0 + 0.25f * q + 3.6f * g, (0.17f + 0.13f * q + 0.75f * g) * smooth((1 - i / 14f) * 8 + (run >= 1 ? 1 : 0.1f)), 1 - smooth((f - 0.93f) / 0.07f) * 0.6f); }
                band(m, 1, 1.4f, -t * 0.09f, 1.15f, DUSK, ASH, true); band(m, 1, 1.0f, -t * 0.12f, 0.8f, ASH, 0xFFB4A8A0, false);
                for (int k = 0; k < 5; k++) { float f = frac(t * 0.07f + k * 0.21f); puff(m, x0 + 0.9f * f + 0.4f * sin(k * 2f), 0.3f + 0.5f * f, 1.0f + 3.4f * f, 0.25f + 0.4f * f, k % 2 == 0 ? ASH : PALE, 0.9f * run * (1 - dry) * sin(PI * f)); }
            }
        }
        float rise = clamp((t - 10.5f) / 8.5f), fall = clamp((t - 43) / 14), here = 1 - smooth((fall - 0.55f) / 0.45f); if (rise <= 0) return;
        float dim = smooth((t - 13) / 5) * (1 - smooth((t - 42) / 9));                                                                // the middle grows dim
        for (int k = 0; k < 9; k++) { float a = TAU * k / 9 + t * 0.03f, r = k % 3 == 0 ? 0.6f : 2.3f; puff(m, cos(a) * r, 0.9f + 0.6f * (k % 3) + 0.2f * sin(t * 0.1f + k), SPOT + sin(a) * r, 1.6f, DUSK, 0.85f * dim); }
        for (int layer = 0; layer < 2; layer++) {
            for (int j = 0; j < UPWARD; j++) for (int i = 0; i <= AROUND; i++) {
                float a0 = TAU * i / AROUND, a = a0, back = 0.5f - 0.5f * sin(a), near = clamp(-sin(a)), up = spring((rise * 1.5f - 0.5f * back) / 1.0f) * (1 - 0.86f * smooth(fall * 1.1f)), v = j / (UPWARD - 1f), h = v * up * ((6.0f + 0.5f * sin(a * 3 + t * 0.04f)) * (1 - 0.55f * near * near)), r = wallR(a, h, t) * (0.72f + 0.28f * Math.min(1, up + fall)) + 1.1f * fall * (1 - v) + 0.05f * layer - 0.35f * near;
                float ridge = 0.5f + 0.5f * sin(a * 5 + h * 0.55f - t * 0.085f), on = here * smooth(rise * 6) * (v > 0.9f ? 0.36f : v > 0.7f ? 0.76f : v > 0.1f ? 1 : 0.7f); a += 0.13f * h; { float vx = m.eye(0) - cos(a) * r, vz = m.eye(2) - SPOT - sin(a) * r; on *= 0.40f + 0.60f * smooth(2.2f * Math.abs(vx * cos(a) + vz * sin(a)) / Math.max(0.1f, len(vx, 0, vz))); } int c = layer == 0 ? blend(0xFF5C504B, 0xFFBDB0A7, clamp(ridge * 0.85f + 0.22f * v)) : blend(FLAMING, EMBER, ridge);
                m.node(cos(a) * r, 0.02f + h, SPOT + sin(a) * r, (layer == 0 ? 65.5f + 61 * v : 129.5f + 29 * v) / 256, a0 / TAU * 2 - t * 0.006f + h * 0.03f, alpha(c, layer == 0 ? on : on * 0.85f * smooth(1.25f - 1.5f * ridge) * (0.75f + 0.25f * sin(t * 0.25f + a * 4))));
            }
            m.net(SIGN, false, AROUND + 1);
        }
        for (int k = 0; k < 11; k++) { float a = TAU * k / 11 + 0.045f * t + 0.3f * rnd(k, 2), near = clamp(-sin(a)), r = 4.5f - 0.7f * near + 0.3f * sin(t * 0.08f + k * 2); puff(m, cos(a) * r, 0.45f + 0.35f * rnd(k, 3) + 0.12f * sin(t * 0.13f + k), SPOT + sin(a) * r, 1.05f - 0.3f * near, k % 3 == 0 ? 0xFF6E625D : 0xFFA3968F, 0.95f * here * smooth(rise * 2)); }      // its foot is loose ash that rolls round
        for (int k = 0; k < 2; k++) {                                                                                                // the two old men
            float come = spring((t - 12.5f - 1.2f * k) / 5.5f), a = k * PI - 0.62f + 0.028f * (t - 12), r = 4.65f, sad = 0.10f + 0.05f * sin(t * 0.11f + k), blink = span(frac(t / 23 + 0.4f * k) * 23, 9, 10.5f, 11.5f, 13), mouth = 0.5f + 0.5f * sin(t * 0.16f + k * 2), out = smooth((t - 42 - 2 * k) / 11); if (come <= 0 || out >= 1) continue;
            float x = cos(a) * r, y = 3.35f * come - 1.2f * (1 - come) - 1.6f * out + 0.10f * sin(t * 0.13f + k * 2), z = SPOT + sin(a) * r;
            for (int part = 0; part < 4; part++) { along(cos(a), -sad, sin(a), 0.05f * sin(t * 0.09f + k)); gone = Math.max(1 - clamp(come), out); swing = part == 1 ? 0.55f * sin(t * 0.13f - 0.9f + k) : 0; tone = PALE; hot = part == 1 ? 0.62f : 0.42f; lum = 0.92f; float down = part == 2 ? -0.16f * mouth : part == 3 ? 0.30f - 0.40f * blink : part == 1 ? -0.05f * mouth : 0; only = part; show(m, CinderModels.FACE, x + ux * down, y + uy * down, z + uz * down, 1.06f); }
            for (int j = 0; j < 7; j++) { float b = TAU * j / 7 + 0.3f, c = cos(b), d = sin(b), f = frac(t * 0.03f + j * 0.37f); puff(m, x - sin(a) * c * 1.35f + cos(a) * 0.15f, y - 0.5f + d * 1.75f + 0.5f * f, z + cos(a) * c * 1.35f + sin(a) * 0.15f, 0.55f + 0.25f * f, j % 2 == 0 ? 0xFFB3A69E : ASH, 0.8f * clamp(come) * (1 - out) * sin(PI * f)); }      // he is made of it: loose ash keeps rising off his rim
        }
        float hit = (t - 17.2f) / 9;                                                                                                 // it closes: ash bursts out along the ground and embers fly up
        if (hit > 0 && hit < 1) {
            float o = ease(hit * 1.4f), on = 1 - smooth((hit - 0.35f) / 0.65f); for (int k = 0; k < 13; k++) { float a = TAU * k / 13 + 0.1f, near = clamp(-sin(a)), r = 4.2f + (1.9f - 1.2f * near) * o; puff(m, cos(a) * r, 0.45f + 1.1f * o * (0.6f + 0.6f * rnd(k, 5)), SPOT + sin(a) * r, (0.95f + 0.75f * o) * (1 - 0.35f * near), k % 3 == 0 ? 0xFF6E625D : 0xFFB3A69E, on); }
            for (int k = 0; k < 12; k++) { float a = TAU * k / 12, r = 4.3f + 1.2f * o * rnd(k, 6), h = 0.6f + 5.4f * o * (0.5f + 0.6f * rnd(k, 7)); spark(m, cos(a) * r, h, SPOT + sin(a) * r, -sin(a) * 0.08f, 0.24f * (1 - hit), cos(a) * 0.08f, 0.05f, on); }
        }
        int n = m.some(22, 12); float snow = span(t, 19, 26, 52, 59);                                                                // and it comes down like snow
        for (int i = 0; i < n; i++) { float f = frac(rnd(i, 20) + t * (0.018f + 0.010f * rnd(i, 21))), a = TAU * rnd(i, 22) + 0.02f * t, r = 5.2f * (float) Math.sqrt(rnd(i, 23)); card(m, FLAKE, cos(a) * r + 0.25f * sin(t * 0.16f + i), 5.4f * (1 - f) + 0.05f, SPOT + sin(a) * r * (sin(a) < 0 ? 0.8f : 1), 0.13f + 0.09f * rnd(i, 24), t * 0.07f * (rnd(i, 25) - 0.5f) + i, alpha(i % 5 == 0 ? EMBER : i % 2 == 0 ? PALE : DUSK, snow * smooth(f * 6) * smooth((1 - f) * 8))); }
    }

    // ------------------------------------------------------------------ Rekindle: 60 ticks, lands at 20. Bellows, three breaths, a homely fire for everybody
    private static final float[] SQUEEZE = {0, 0.02f,  5.5f, 1,  9, 0,  11.5f, 1,  14.5f, 0,  17, 1.08f,  20, 0,  32, 0.05f};
    private static final float BZ = 1.26f, BX = 0.38f, BS = 0.75f;
    private static float grown(float t) { return 0.22f * smooth((t - 7.5f) / 2.5f) + 0.26f * smooth((t - 13) / 2.5f) + 0.52f * spring((t - 18.3f) / 3); }
    /** The three breaths: 1 at the end of each squeeze, gone soon after. */
    private static float breath(float t) { float b = 0; for (int k = 0; k < 3; k++) { float s = t - (k == 0 ? 7 : k == 1 ? 12.6f : 18.2f); if (s > 0) b = Math.max(b, smooth(s / 2) * (1 - smooth((s - 2) / 4))); } return b; }
    private static void hearth(MagicMesh m, float t) {
        float there = spring((t - 0.5f) / 4.5f), out = smooth((t - 48) / 9), blow = breath(t);
        if (there > 0 && out < 1) {
            float a = 0.42f * key(SQUEEZE, 2, 1, t) + 0.01f; 
            turn(0, 0, 0); deep = Math.min(1.04f, there); tall = 0.3f + 0.7f * Math.min(1.04f, there); gone = out; show(m, CinderModels.STAND, BX, 0, BZ, BS);
            turn(0, 0, 0); deep = Math.min(1.04f, there); tall = 0.3f + 0.7f * Math.min(1.04f, there); gone = out; open = 0.16f; wedge = (float) Math.tan(a); show(m, CinderModels.PLEATS, BX, 0, BZ, BS);
            float hy = 1.12f * BS * (0.3f + 0.7f * Math.min(1.04f, there)), hz = BZ + 0.78f * BS * Math.min(1.04f, there); turn(0, -a, 0); deep = Math.min(1.04f, there); gone = out; spot(BX, hy, hz, 0, 0, -0.78f * BS * deep); show(m, CinderModels.LID, p[0], p[1], p[2], BS);
            if (blow > 0.02f) { for (int j = 0; j < 2; j++) { for (int i = 0; i < 6; i++) { float f = i / 5f; knot(BX + (j - 0.5f) * 0.24f * f, 0.77f - 0.30f * f + 0.07f * sin(f * 8 - t * 1.3f + j * 2), 2.66f + 1.45f * f, 0.07f + 0.30f * f, blow * smooth((1 - f) * 3)); } band(m, 0, 0.7f, -t * 0.17f + j * 0.4f, 1.15f, ASH, PALE, true); band(m, 0, 0.6f, -t * 0.2f + j * 0.4f, 0.6f, AMBER, WHITE, false); } }
        }
        fire(m, t, BX, 0, 4.35f, 1.30f, 0.4f, true, true); int n = m.places < 0 ? 3 : m.places;
        for (int i = 0; i < n; i++) {
            float x = m.places < 0 ? i == 0 ? -2.6f : i == 1 ? 2.9f : -1.0f : m.place[i * 3], y = m.places < 0 ? 0 : m.place[i * 3 + 1], z = m.places < 0 ? i == 0 ? 1.8f : i == 1 ? 1.0f : 4.4f : m.place[i * 3 + 2], l = len(x, 0, z); if (len(x, y, z) < 0.6f) continue;
            float fx0 = x + 0.98f * x / l, fz0 = z + 0.98f * z / l; fire(m, t, fx0, y, fz0, 0.86f, 1.1f + i * 1.7f, false, i < 2); warmth(m, t, x, y, z, i, i < 2 ? 3 : 2);
            if (blow > 0.02f && t > 8) for (int k = 0; k < (i < 2 ? 3 : 1); k++) { float f = frac(t * 0.16f + k * 0.33f), g = 1 - f; spark(m, BX * g + fx0 * f, 0.5f * g + (y + 0.3f) * f + 5.2f * f * g, 4.35f * g + fz0 * f, (fx0 - BX) * 0.05f, 0.45f * (0.5f - f), (fz0 - 4.35f) * 0.05f, 0.05f, blow * smooth(f * 8) * smooth(g * 8)); }
        }
    }
    /** A hearth of its own: a heap of embers in a ring of stones, logs, tripod, kettle (from the third ally on without the last two, so that four of them stay cheap). */
    private static void fire(MagicMesh m, float t, float x, float y, float z, float s, float yaw, boolean big, boolean kettle) {
        float out = smooth((t - 49) / 9), come = spring((t - 3.5f) / 4), grow = grown(t), blow = breath(t), heat = clamp(0.15f + grow * 0.7f + 0.4f * blow) * (1 - smooth((t - 45) / 8)); if (come <= 0 || out >= 1) return;
        turn(yaw, 0, 0); gone = out; show(m, CinderModels.RING, x, y - 0.35f * s * (1 - Math.min(1, come)), z, s, 0);
        lum = 0.38f + 0.75f * heat; hot = 0.35f * heat; show(m, CinderModels.RING, x, y - 0.25f * s * (1 - Math.min(1, come)), z, s, 2);
        float log = clamp((t - 10.5f) / 3.5f), pot = clamp((t - 15) / 3.6f), boil = span(t, 25, 29, 46, 51), shake = boil * 0.05f * sin(t * 2.9f);
        if (log > 0) { turn(yaw, 0, 0); gone = out; hot = 0.12f * heat; show(m, CinderModels.LOGS, x, y + 1.6f * (1 - log) * (1 - log) + 0.06f, z, s * (0.6f + 0.4f * log)); }
        if (pot > 0 && kettle) { float h = 1.9f * (1 - pot) * (1 - pot) + 0.10f * sin(PI * clamp((t - 18.6f) / 3)); turn(yaw, 0, 0); gone = out; show(m, CinderModels.TRIPOD, x, y + h, z, s); turn(yaw + (big ? 0.9f : 0.3f), shake, shake); gone = out; tone = FLAMING; hot = 0.10f * heat; show(m, CinderModels.KETTLE, x, y + h + 0.86f * s + Math.abs(shake) * 0.4f, z, s); }
        float die = 1 - smooth((t - 45) / 8), h = (0.25f * smooth((t - 6) / 3) + 0.70f * grow + 0.35f * blow + 0.50f * (float) Math.exp(-Math.max(0, t - 20) * 0.33f) * smooth((t - 18.4f) / 1.6f)) * die * s; int n = big ? 5 : kettle ? 4 : 2;
        for (int k = 0; k < n; k++) { float a = TAU * k / n + yaw, r = k == 0 ? 0.05f : 0.36f; flame(m, x + cos(a) * r * s, y + 0.12f * s, z + sin(a) * r * s, h * (k == 0 ? 1.25f : 0.95f), t, k * 0.8f + yaw, -0.25f * cos(a), -0.25f * sin(a), 1); }
        float hit = (t - 19.2f) / 8; if (hit > 0 && hit < 1) for (int k = 0; k < (big ? 9 : kettle ? 5 : 3); k++) { float a = TAU * k / (big ? 9 : kettle ? 5 : 3) + yaw, o = ease(hit * 1.5f), r = 1.35f * s * o * (0.5f + 0.6f * rnd(k, 31)); spark(m, x + cos(a) * r, y + 0.4f + 3.0f * s * o * (0.55f + 0.5f * rnd(k, 32)) - 1.2f * hit * hit, z + sin(a) * r, cos(a) * 0.10f, 0.22f - 0.3f * hit, sin(a) * 0.10f, 0.036f, 1 - smooth((hit - 0.5f) / 0.5f)); }
        m.light(x, y + 0.5f, z, 1.3f * s, FLAMING, 0.35f * heat * (1 - out));
        if (boil > 0 && kettle) {                                                                                                              // the kettle whistles: a jet from its spout that opens into steam
            float a = yaw + (big ? 0.9f : 0.3f), c = sin(a), d = cos(a), x0 = x + c * 0.66f * s, y0 = y + 1.10f * s, z0 = z + d * 0.66f * s;
            for (int k = 0; k < (big ? 6 : 4); k++) { float f = frac(t * 0.06f + k / (big ? 6f : 4f)), r = 1.0f * s * ease(f * 1.3f); puff(m, x0 + c * r, y0 + (0.75f * r + 0.9f * f * f) * 1.1f, z0 + d * r, (0.07f + 0.36f * f) * s, k % 2 == 0 ? 0xFFF4F0EC : 0xFFC9C4C4, boil * smooth(f * 10) * (1 - smooth((f - 0.45f) / 0.55f)) * 1.3f); }
        }
    }
    /** Warm light that runs up somebody from the feet. */
    private static void warmth(MagicMesh m, float t, float x, float y, float z, int i, int bands) {
        float run = clamp((t - 19) / 7), on = 1 - smooth((t - 30) / 9); if (run <= 0 || on <= 0) return; float top = 2.5f * smooth(run), foot = 1.5f * smooth((t - 25) / 12);
        for (int k = 0; k < bands; k++) { float a = TAU * k / bands + i * 0.7f + 0.5f; for (int j = 0; j < 5; j++) { float f = j / 4f, h = mix(foot, top, f), r = 0.56f - 0.10f * f + 0.05f * sin(h * 4 - t * 0.5f + k); knot(x + cos(a) * r + 0.10f * sin(h * 2.6f - t * 0.35f + k), y + 0.05f + h, z + sin(a) * r, 0.24f * sin(PI * mix(0.12f, 1, f)) + 0.01f, on * 0.95f); } band(m, 0, 0.8f, -t * 0.09f + k * 0.3f, 1.2f, EMBER, AMBER, false); }
    }
}
