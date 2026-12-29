package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * The ten attacks of the Abyss Harpooner: the harpoon on its chain, the anglerfish behind the lamp, the drift net, the diving bell, the manta, the reef, the hook from above, the kraken's anchor, the whale, the wreck. Every one has its own things, modelled in Blender
 * ({@link HarpoonerModels}) and painted on one sheet; dark sea water, foam and bubbles are drawn round them here. Only Kraken's Anchor opens with a sigil.
 * The poses are in docs/owner/art/follower_rework/abyss_harpooner/effects; the moments here follow them. Nothing is allocated while drawing. Render thread only.
 */
final class HarpoonerMoves {
    private HarpoonerMoves() {}

    static final java.util.Set<String> MOVES = java.util.Set.of("harpooner_krakens_anchor", "harpooner_whalefall", "harpooner_the_wreck_sails_again", "harpooner_fathomtooth", "harpooner_anglers_lamp", "harpooner_drift_net", "harpooner_diving_bell", "harpooner_manta_ride", "harpooner_reef_in_bloom", "harpooner_hook_and_line");
    private static final int WHITE = 0xFFFFFFFF, CUT = 0x96FFFFFF, FOAM = 0xFFECFFF8, GLOWING = 0xFF8CF4D6, JADE = 0xFF2FB79C, SEA = 0xFF13746C, DEEP = 0xFF0B4348, INK = 0xFF05191E, WARM = 0xFFFFD27A, SAND = 0xFFD9BE8E;
    private static final int KIT = KIT_HARPOONER;
    private static final float TAU = 6.2832f, PI = 3.1416f;
    /** Where the far things hang, before the picture is stretched to the real target. */
    private static final float D = 8;

    static boolean draw(String move, MagicMesh m, float t) {
        switch (move) {
            case "harpooner_krakens_anchor" -> { m.hold(D); kraken(m, t); m.hold(-1); }
            case "harpooner_whalefall" -> { m.hold(D); whale(m, t); m.hold(-1); }
            case "harpooner_the_wreck_sails_again" -> wreck(m, t);
            case "harpooner_fathomtooth" -> fathomtooth(m, t);
            case "harpooner_anglers_lamp" -> angler(m, t);
            case "harpooner_drift_net" -> net(m, t);
            case "harpooner_diving_bell" -> bell(m, t);
            case "harpooner_manta_ride" -> manta(m, t);
            case "harpooner_reef_in_bloom" -> reef(m, t);
            case "harpooner_hook_and_line" -> hook(m, t);
            default -> { return false; }
        }
        return true;
    }

    // ------------------------------------------------------------------ the solid things
    /** The way the next thing is turned: side, up and front, set by {@link #turn}. */
    private static float sx, sy, sz, ux, uy, uz, fx, fy, fz;
    /** What is done to the next thing only: its size along its own axes, how far it has turned to {@link #tone}, how far its lower jaw hangs open, the beat of its wings (height of the tips, moment), the swing of its tail, how far it is bent (radians a block, up at both ends), how far it is on its way to {@link #second}. */
    private static float wide, tall, deep, hot, jaw, flap, beat, wag, bow, morph;
    private static int tone;
    private static Props.Model second;
    /** Drawn as clear water of this colour instead of the painted sheet: how much of it is there seen straight on and along its outline, and of its far wall behind what swims in it. 0 = painted. */
    private static int clear;
    private static float thin, rim, inner;
    /** It is laid on the line {@link #lay} made. */
    private static boolean bent;
    /** How far down from its tips a coral has gone white (1 = all of it), and how high it stands. */
    private static float bleach, high;
    private static float span;
    private static final int N = 24;
    private static final float[] w = new float[12], at = new float[8], line = new float[(N + 1) * 9], p = new float[3], see = new float[10];
    private static final int[] q = new int[4];

    /** Yaw to its left (+x), pitch = the nose goes up, roll round the way it looks. */
    private static void turn(float yaw, float pitch, float roll) {
        float c = cos(pitch), a = cos(yaw), b = sin(yaw); fx = b * c; fy = sin(pitch); fz = a * c;
        float vx = -fy * b, vy = fz * a + fx * b, vz = -fy * a, k = cos(roll), s = sin(roll);
        sx = a * k + vx * s; sy = vy * s; sz = -b * k + vz * s; ux = vx * k - a * s; uy = vy * k; uz = vz * k + b * s;
        wide = tall = deep = 1; hot = jaw = flap = wag = bow = morph = 0; tone = FOAM; second = null; clear = 0; inner = 0; bleach = 0; bent = false;
    }
    private static void along(float dx, float dy, float dz, float roll) { turn((float) Math.atan2(dx, dz), (float) Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)), roll); }
    /** One knot of the line the next thing lies on: its place, the way it runs, and where its front looks. */
    private static void lay(int i, float x, float y, float z, float tx, float ty, float tz, float lx, float ly, float lz) {
        float l = Math.max(1e-5f, len(tx, ty, tz)); tx /= l; ty /= l; tz /= l; float d = lx * tx + ly * ty + lz * tz; lx -= tx * d; ly -= ty * d; lz -= tz * d; l = Math.max(1e-5f, len(lx, ly, lz)); lx /= l; ly /= l; lz /= l;
        int o = i * 9; line[o] = x; line[o + 1] = y; line[o + 2] = z; line[o + 3] = ly * tz - lz * ty; line[o + 4] = lz * tx - lx * tz; line[o + 5] = lx * ty - ly * tx; line[o + 6] = lx; line[o + 7] = ly; line[o + 8] = lz;
    }
    /** Where a thing's own point is in the world, into {@link #p}. */
    private static void spot(float x, float y, float z, float size, float a, float b, float c) { a *= size; b *= size; c *= size; p[0] = x + sx * a + ux * b + fx * c; p[1] = y + sy * a + uy * b + fy * c; p[2] = z + sz * a + uz * b + fz * c; }

    private static void show(MagicMesh m, Props.Model d, float x, float y, float z, float size) { show(m, d, x, y, z, size, -1); }
    /** Draws a thing with its own middle or foot at x y z, turned as {@link #turn} left it. {@code only} = one of its parts, or -1. */
    private static void show(MagicMesh m, Props.Model d, float x, float y, float z, float size, int only) {
        if (size <= 0.01f) return;
        float ex = m.eye(0), ey = m.eye(1), ez = m.eye(2), jc = cos(jaw), js = sin(jaw), far = len(ex - x, ey - y, ez - z);
        boolean fine = far < 26 + m.detail() * 8;
        for (int i = 0; i < d.faces; i++) {
            int part = d.part[i], kind = d.kind[i] & 7; if (only >= 0 && part != only || !fine && (d.kind[i] & 8) != 0) continue;
            for (int k = 0; k < 4; k++) {
                int o = i * 12 + k * 3; float a = d.at[o], b = d.at[o + 1], c = d.at[o + 2];
                if (second != null) { a += (second.at[o] - a) * morph; b += (second.at[o + 1] - b) * morph; c += (second.at[o + 2] - c) * morph; }
                if (jaw != 0 && part == 1) { float Z = c + 1.2f, Y = b * jc - Z * js; c = b * js + Z * jc - 1.2f; b = Y; }
                if (flap != 0) { float f = Math.abs(a) / 4; b += flap * (sin(beat - f * 1.5f) * f * (0.35f + 0.65f * f) * 1.6f); }
                if (wag != 0 && c < -1.2f) { float f = -1.2f - c; a += wag * sin(beat * 0.8f - f * 0.75f) * f * 0.18f; b += wag * 0.10f * f * sin(beat * 0.5f - f * 0.5f); }
                if (bow != 0) { float g = c * bow, r = 1 / bow - b; b = 1 / bow - r * cos(g); c = r * sin(g); }
                if (bent) {
                    float f = clamp(a / span) * N; int n = Math.min(N - 1, (int) f), e = n * 9, r = e + 9; f -= n;
                    float g0 = mix(line[e], line[r], f) + mix(line[e + 3], line[r + 3], f) * b * size + mix(line[e + 6], line[r + 6], f) * c * size, g1 = mix(line[e + 1], line[r + 1], f) + mix(line[e + 4], line[r + 4], f) * b * size + mix(line[e + 7], line[r + 7], f) * c * size, g2 = mix(line[e + 2], line[r + 2], f) + mix(line[e + 5], line[r + 5], f) * b * size + mix(line[e + 8], line[r + 8], f) * c * size;
                    w[k * 3] = x + g0; w[k * 3 + 1] = y + g1; w[k * 3 + 2] = z + g2;
                } else { a *= wide * size; b *= tall * size; c *= deep * size; w[k * 3] = x + sx * a + ux * b + fx * c; w[k * 3 + 1] = y + sy * a + uy * b + fy * c; w[k * 3 + 2] = z + sz * a + uz * b + fz * c; }
                at[k * 2] = d.uv[i * 8 + k * 2]; at[k * 2 + 1] = d.uv[i * 8 + k * 2 + 1];
            }
            float ax = w[6] - w[0], ay = w[7] - w[1], az = w[8] - w[2], bx = w[9] - w[3], by = w[10] - w[4], bz = w[11] - w[5], nx = ay * bz - az * by, ny = az * bx - ax * bz, nz = ax * by - ay * bx, l = len(nx, ny, nz);
            if (l < 1e-7f || w[1] < -0.3f && w[4] < -0.3f && w[7] < -0.3f && w[10] < -0.3f) continue;
            nx /= l; ny /= l; nz /= l;
            float vx = ex - (w[0] + w[6]) * 0.5f, vy = ey - (w[1] + w[7]) * 0.5f, vz = ez - (w[2] + w[8]) * 0.5f, v = 1 / Math.max(1e-3f, len(vx, vy, vz)); vx *= v; vy *= v; vz *= v; float face = nx * vx + ny * vy + nz * vz;
            boolean far_ = face <= 0 && kind != 4; if (far_ && (clear == 0 || inner <= 0)) continue; if (face <= 0) { nx = -nx; ny = -ny; nz = -nz; }
            float lit = kind == 2 ? 0.95f + 0.07f * ny : 0.85f + 0.17f * ny + 0.15f * (nx * 0.55f - nz * 0.83f), shine = 0;
            if (kind == 1 || kind == 2) { float hx = vx + 0.36f, hy = vy + 0.78f, hz = vz - 0.51f; shine = Math.max(0, (nx * hx + ny * hy + nz * hz) / len(hx, hy, hz)); shine *= shine; shine *= shine; shine *= shine; }
            if (clear != 0) {                                                     // water: thin where you look through it, bright and full along its outline
                float edge = 1 - Math.abs(face); edge *= edge; int body = blend(clear, GLOWING, 0.75f * edge);
                for (int k = 0; k < 4; k++) q[k] = alpha(shade(blend(body, WHITE, 0.35f * shine), (0.45f + 0.8f * (d.col[i * 4 + k] & 255) / 255f) * (0.35f + 0.75f * lit)), mix(far_ ? inner : thin, rim, edge));
                m.node(w[0], w[1], w[2], 0.5f, 0.5f, q[0]); m.node(w[3], w[4], w[5], 0.5f, 0.5f, q[1]); m.node(w[9], w[10], w[11], 0.5f, 0.5f, q[3]); m.node(w[6], w[7], w[8], 0.5f, 0.5f, q[2]); m.net(SOFT, false, 2);
                continue;
            }
            if (bleach > 0 && (d.at[i * 12 + 1] + d.at[i * 12 + 7]) * 0.5f > high * (1 - 1.1f * bleach) + 0.25f * (rnd(i, 3) - 0.5f)) { if (kind == 4) for (int k = 0; k < 4; k++) { at[k * 2] += 0.125f; at[k * 2 + 1] += 0.25f; } else for (int k = 0; k < 4; k++) { at[k * 2] = (k == 0 || k == 3 ? 241 : 254) / 256f; at[k * 2 + 1] = (k < 2 ? 193 : 206) / 256f; } }
            for (int k = 0; k < 4; k++) { q[k] = shade(blend(blend(d.col[i * 4 + k], WHITE, 0.5f * shine * shine), tone, hot), mix(lit + 0.14f * shine, 1, 0.8f * hot)); if (kind == 4) q[k] = q[k] & 0xFFFFFF | 0x96000000; }
            m.node(w[0], w[1], w[2], at[0], at[1], q[0]); m.node(w[3], w[4], w[5], at[2], at[3], q[1]); m.node(w[9], w[10], w[11], at[6], at[7], q[3]); m.node(w[6], w[7], w[8], at[4], at[5], q[2]);
            m.net(KIT, false, 2);
        }
    }
    private static float len(float x, float y, float z) { return (float) Math.sqrt(x * x + y * y + z * z); }
    private static int shade(int c, float k) { return c & 0xFF000000 | Math.min(255, (int) ((c >> 16 & 255) * k)) << 16 | Math.min(255, (int) ((c >> 8 & 255) * k)) << 8 | Math.min(255, (int) ((c & 255) * k)); }
    /** Up with a little too much and back: something heavy that comes to stand. */
    private static float spring(float x) { x = clamp(x); float y = x - 1; return 1 + 2.4f * y * y * y + 1.4f * y * y; }
    /** One picture out of the sheet, facing you: its corner and size in pixels, its half width and height, how far it is turned. */
    private static void card(MagicMesh m, int px, int py, int pw, int ph, float x, float y, float z, float hw, float hh, float turn, int col) {
        if (hw < 0.01f || hh < 0.01f || col >>> 24 < 8) return;
        m.facing(x, y, z, see); float c = cos(turn), s = sin(turn), ax = (see[3] * c + see[6] * s) * hw, ay = (see[4] * c + see[7] * s) * hw, az = (see[5] * c + see[8] * s) * hw, bx = (see[6] * c - see[3] * s) * hh, by = (see[7] * c - see[4] * s) * hh, bz = (see[8] * c - see[5] * s) * hh, u0 = (px + 0.2f) / 256, u1 = (px + pw - 0.2f) / 256, v0 = (py + 0.2f) / 256, v1 = (py + ph - 0.2f) / 256;
        m.node(x - ax - bx, y - ay - by, z - az - bz, u0, v1, col); m.node(x + ax - bx, y + ay - by, z + az - bz, u1, v1, col); m.node(x - ax + bx, y - ay + by, z - az + bz, u0, v0, col); m.node(x + ax + bx, y + ay + by, z + az + bz, u1, v0, col); m.net(KIT, false, 2);
    }
    /** A stretch of chain or rope between two places, two bands across each other so that it is round from every side. {@code px} = which band of the sheet, {@code tile} blocks for one picture of it. */
    private static void band(MagicMesh m, int px, int py, int pw, float x0, float y0, float z0, float x1, float y1, float z1, float half, float slide, int col, int bands) {
        float dx = x1 - x0, dy = y1 - y0, dz = z1 - z0, l = len(dx, dy, dz); if (l < 0.02f) return; dx /= l; dy /= l; dz /= l;
        m.facing((x0 + x1) / 2, (y0 + y1) / 2, (z0 + z1) / 2, see); float ax = dy * see[2] - dz * see[1], ay = dz * see[0] - dx * see[2], az = dx * see[1] - dy * see[0], k = half / Math.max(1e-4f, len(ax, ay, az)); ax *= k; ay *= k; az *= k;
        float u0 = (px + 0.1f) / 256f, u1 = (px + pw - 0.1f) / 256f, v0 = (py + 0.2f + slide * 15) / 256f, v1 = v0 + 16.4f / 256f;
        for (int b = 0; b < bands; b++) {
            if (b == 1) { float cx = dy * az - dz * ay, cy = dz * ax - dx * az, cz = dx * ay - dy * ax; ax = cx; ay = cy; az = cz; v0 = (py + 15) / 256f; v1 = v0 + 16.4f / 256f; }
            m.node(x0 - ax, y0 - ay, z0 - az, u0, v0, col); m.node(x0 + ax, y0 + ay, z0 + az, u1, v0, col); m.node(x1 - ax, y1 - ay, z1 - az, u0, v1, col); m.node(x1 + ax, y1 + ay, z1 + az, u1, v1, col); m.net(KIT, false, 2);
        }
    }

    // ------------------------------------------------------------------ the sea
    /** A soft heap of foam: its wet side under a white top. */
    private static void foam(MagicMesh m, float x, float y, float z, float half, float turn, float on) {
        on = clamp(on); if (on < 0.04f) return; float s = half * (0.55f + 0.45f * smooth(on * 2));
        m.sprite(CLOUD, false, x, y - 0.18f * s, z, s * 1.35f, turn, alpha(0xFF4FA99A, 0.80f * on)); m.sprite(CLOUD, false, x, y + 0.10f * s, z, s * 1.12f, turn * 1.7f + 1, alpha(0xFFE2F6F0, 0.94f * on));
    }
    private static void bubble(MagicMesh m, float x, float y, float z, float half) { card(m, 32, 192, 32, 32, x, y, z, half, half, 0, 0xB0FFFFFF); }
    /** Drops thrown off a place: {@code out} wide, {@code up} high, over the time e 0..1. */
    private static void drops(MagicMesh m, int n, int salt, float x, float y, float z, float from, float out, float up, float size, float e) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0; i < n; i++) {
            float a = TAU * (i + rnd(i, salt)) / n, f = 0.45f + 0.6f * rnd(i, salt + 1), r = from + out * f * e, h = up * (0.55f + 0.55f * rnd(i, salt + 2)), Y = y + 4 * h * e * (1 - e) - 0.4f * e * e, s = size * (0.45f + 1.1f * rnd(i, salt + 3) * rnd(i, salt + 3)) * (1 - 0.6f * e * e);
            if (Y > 0.02f) card(m, 2, 195, 28, 28, x + cos(a) * r, Y, z + sin(a) * r, s, s * 1.25f, 0, 0xF0FFFFFF);
        }
    }
    /** An open hole full of black water: its edge wanders, nets of light drift over it, foam lies along the edge. {@code spin} turns it. */
    private static void pool(MagicMesh m, float x, float z, float r, float t, float spin, float on) {
        if (r < 0.15f) return;
        int n = m.some(25, 16);
        for (int j = 0; j < 4; j++) for (int i = 0; i <= n; i++) {
            float a = TAU * i / n, e = 1 + 0.045f * sin(a * 3 + t * 0.09f) + 0.035f * sin(a * 5 - t * 0.13f), f = j / 3f, g = r * f * e; m.node(x + cos(a) * g, 0.05f + 0.012f * j * (3 - j) * sin(a * 4 + t * 0.2f), z + sin(a) * g, 0.5f + 0.4f * cos(a) * f, 0.5f + 0.4f * sin(a) * f, j < 2 ? INK : j == 2 ? blend(INK, DEEP, 0.6f) : blend(DEEP, SEA, 0.5f));
        }
        m.net(MOON, false, n + 1);
        for (int j = 0; j < 3; j++) for (int i = 0; i <= n; i++) { float a = TAU * i / n + spin * (1.4f - 0.4f * j), f = 0.25f + 0.36f * j, g = r * f; m.node(x + cos(a) * g, 0.12f, z + sin(a) * g, 3 * i / (float) n + t * 0.004f, f * r * 0.22f - t * 0.006f, alpha(j == 2 ? JADE : SEA, on * (j == 1 ? 0.85f : j == 2 ? 0.55f : 0.25f))); }
        m.net(FLAME, false, n + 1);
        for (int i = 0; i <= n; i++) { float a = TAU * i / n, e = 1 + 0.045f * sin(a * 3 + t * 0.09f) + 0.035f * sin(a * 5 - t * 0.13f); for (int j = 0; j < 2; j++) m.node(x + cos(a) * (r * e + 0.22f - 0.44f * j), 0.14f - 0.06f * j, z + sin(a) * (r * e + 0.30f - 0.60f * j), j, 8 * i / (float) n + spin * 0.6f, alpha(blend(GLOWING, FOAM, 0.5f + 0.5f * sin(a * 7 + spin * 3)), 0.62f * on)); }
        m.net(RIBBON, false, 2);
    }
    private static float crest(float a, float h, float t, int salt) { return h * (0.74f + 0.20f * sin(a * 3 + salt + t * 0.10f) + 0.13f * sin(a * 5 - salt - t * 0.14f) + 0.05f * sin(a * 9 + t * 0.2f)); }
    /** The cut through a breaking wave, from its foot up the hollow face, over the lip and down its back: how high, how far out. */
    private static final float[] UP = {0, 0.45f, 0.88f, 0.80f, 1, 0}, OUT = {0.75f, 0.10f, 0.55f, 1.45f, 0.75f, 0}, STREAKS = {0.12f, 0.42f, 0.55f, 0.68f, 0.6f, 0.2f};
    /** A wall of dark water standing in a ring round a place and leaning outwards, foam on its crest. */
    private static void wall(MagicMesh m, float x, float z, float r, float h, float lean, float t, int salt, float on) {
        if (h < 0.06f || on <= 0.02f) return;
        int n = m.some(h < 1.5f ? 14 : lean > 0.84f ? 28 : 20, 12);
        for (int k = 0; k < 2; k++) {                                              // the body first, then the streaks that run up its face
            for (int j = 0; j < 6; j++) for (int i = 0; i <= n; i++) {
                float a = TAU * i / n, wave = crest(a, h, t, salt), g = r + (j == 5 ? -0.7f - lean * 1.5f : lean * OUT[j] * wave * 0.6f) + 0.05f * k;
                m.node(x + cos(a) * g, -0.05f + UP[j] * wave + 0.02f * k, z + sin(a) * g, 5 * a / TAU, 0.42f * UP[Math.min(j, 2)] * h + 0.12f * Math.max(0, j - 2) - t * 0.05f, k == 0 ? shade(j == 0 ? DEEP : j == 1 ? SEA : j == 2 ? blend(SEA, JADE, 0.4f) : j < 5 ? JADE : DEEP, 0.9f + 0.14f * cos(a - 0.8f)) : alpha(j > 2 && j < 5 ? FOAM : j == 5 ? JADE : GLOWING, on * STREAKS[j]));
            }
            m.net(k == 0 ? MOON : STREAK, false, n + 1);
        }
        int c = m.some(10, 7); for (int i = 0; i < c; i++) { float a = TAU * (i + 0.6f * rnd(i, salt + 3)) / c; float wave = crest(a, h, t, salt), s = 0.22f + 0.24f * wave * (0.7f + 0.5f * rnd(i, salt + 5)); foam(m, x + cos(a) * (r + lean * wave * 0.72f), wave * 0.92f, z + sin(a) * (r + lean * wave * 0.72f), Math.min(0.95f, s), i * 2.1f, on); }
    }

    // ------------------------------------------------------------------ Kraken's Anchor: 92 ticks, the anchor stands at 23, the arms close at 34
    /** The bend of an arm at five places from the root to the tip (0 = straight up, half a turn = down), in its five moods: coiled as it comes up, towering, thrown out over the foes, dragging, slipping under. */
    private static final float[][] MOOD = {{0.30f, 0.05f, 0.25f, 1.6f, 5.4f}, {0.32f, -0.10f, -0.05f, 0.75f, 4.2f}, {0.25f, 0.62f, 1.40f, 2.05f, 2.45f}, {0.10f, 0.85f, 2.20f, 3.30f, 4.6f}, {0.05f, 0.05f, 0.35f, 1.3f, 4.4f}};
    /** An arm that grows out of the water at {@code r} from the middle, at the angle a. */
    private static void arm(MagicMesh m, float a, float r, float sunk, float size, int from, int to, float k, float sway) {
        float ca = cos(a), sa = sin(a), x = ca * r, y = -sunk, z = sa * r, step = 10 * size / N; bent = true; span = 10;
        for (int i = 0; i <= N; i++) {
            float s = i / (float) N * 4; int g = Math.min(3, (int) s); s -= g; float bend = mix(mix(MOOD[from][g], MOOD[from][g + 1], s), mix(MOOD[to][g], MOOD[to][g + 1], s), k) + 0.12f * sin(sway + i * 0.35f), side = 0.34f * sin(sway * 0.8f - i * 0.24f) * i / N;
            float up = cos(bend), out = sin(bend), cs = cos(side), ss = sin(side), tx = (ca * cs - sa * ss) * out, tz = (sa * cs + ca * ss) * out, lx = (ca * cs - sa * ss) * up, lz = (sa * cs + ca * ss) * up;
            lay(i, x, y, z, tx, up, tz, lx, -out, lz); x += tx * step; y += up * step; z += tz * step;
        }
        p[0] = x; p[1] = y; p[2] = z;
    }
    private static final float[] ROUND = {0.35f, 1.70f, 2.86f, 4.15f, 5.30f};
    private static void kraken(MagicMesh m, float t) {
        float open = ease(t / 17) * (1 - smooth((t - 70) / 15)), r = 6.9f * open, go = smooth((t - 54) / 17);
        if (t <= 0 || t >= 92) return;
        pool(m, 0, D, r, t, 0.012f * t + 0.05f * Math.max(0, t - 34) * (1 - go * 0.5f), clamp(t / 4) * (1 - smooth((t - 80) / 6)));
        m.sigil(SIGN_HARPOONER, 0, 0.22f, D, 0, 1, 0, 6.7f, 0.006f * t + 0.02f * Math.max(0, t - 30), 0.02f, t / 19, smooth((t - 40) / 16), 0xFF9AFFE4, 0xFFC8FFF0);
        // the anchor: it falls, sinks in to its arms, stands askew, and is pulled under
        float fall = clamp((t - 14) / 9), y = t < 23 ? 21 * (1 - fall * fall) - 0.2f : -0.2f + 0.35f * sin((t - 23) * 0.9f) * (float) Math.exp(-(t - 23) * 0.22f) - 9.2f * go * go;
        if (t > 14 && y > -8.6f) {
            turn(0.72f, 0.07f, 0.10f + 0.05f * go + 0.03f * sin(t * 0.3f) * smooth((t - 34) / 5)); show(m, HarpoonerModels.ANCHOR, 0, y, D, 1.12f);
            spot(0, y, D, 1.12f, 0, 7.6f, 0); float cx = p[0], cy = p[1], cz = p[2] , loose = smooth((t - 25) / 8);
            if (loose < 1) for (int i = 0, n = m.some(10, 6); i < n; i++) { float Y = cy + 0.25f + 0.80f * i + 11 * loose * loose, s = 1.55f * clamp((n - i) / 3f) * (1 - loose * 0.5f); along(0.04f * sin(i + t * 0.5f), 1, 0.06f, 0); turn(i % 2 * 1.57f + 0.72f, 0, 0.05f * sin(i * 0.9f + t)); show(m, HarpoonerModels.LINK, cx + 0.05f * sin(i + t * 0.6f), Y, cz, s); }
        }
        // the water it throws up
        if (t > 22 && t < 37) { float e = (t - 22) / 15; wall(m, 0, D, 1.2f + 4.6f * ease(e), 3.6f * sin(PI * Math.min(1, 0.18f + 0.82f * e)) * (1 - 0.45f * e), 0.8f, t, 3, 1 - smooth((e - 0.75f) / 0.25f)); drops(m, m.some(11, 7), 11, 0, 0.6f, D, 0.8f, 5.5f, 4.6f, 0.26f, e); }
        // five arms over the foes, two round the shaft
        for (int i = 0; i < 5; i++) {
            float t0 = 21 + 1.5f * i, up = ease((t - t0) / 8), size = 1.08f - 0.06f * (i % 3), down = smooth((t - 57 - 1.6f * i) / 13);
            if (t < t0 || down >= 1) continue;
            float coil = smooth((t - t0 - 3) / 6), hit = clamp((t - 30.5f) / 3.5f), drag = smooth((t - 36) / 13), sway = t * 0.13f + i * 2.1f; hit *= hit;
            turn(0, 0, 0); arm(m, ROUND[i], 2.5f - 0.9f * drag, 1 + 9.5f * (1 - up) + 10 * down, size, down > 0 ? 3 : drag > 0 ? 2 : hit > 0 ? 1 : 0, down > 0 ? 4 : drag > 0 ? 3 : hit > 0 ? 2 : 1, down > 0 ? down : drag > 0 ? drag : hit > 0 ? hit : coil, sway);
            float tx = p[0], tz = p[2]; show(m, HarpoonerModels.ARM, 0, 0, D, size);
            float ca = cos(ROUND[i]), sa = sin(ROUND[i]), rr = 2.5f - 0.9f * drag; for (int k = 0; k < 2; k++) foam(m, ca * rr + 0.95f * cos(ROUND[i] + k * 2.1f + 0.6f), 0.22f, D + sa * rr + 0.95f * sin(ROUND[i] + k * 2.1f + 0.6f), 0.55f + 0.08f * sin(t * 0.4f + k), k * 2 + i, clamp((t - t0) / 3) * (1 - down));
            if (t > 33) drops(m, m.some(4, 3), 30 + i, tx, 0.3f, D + tz, 0.3f, 1.8f, 1.9f, 0.20f, (t - 33.5f) / 11);
        }
        for (int i = 0; i < 2; i++) {
            float t0 = 24.5f + 2.5f * i, grown = ease((t - t0) / 10); if (t < t0 || go >= 0.98f) continue;
            turn(0, 0, 0); bent = true; span = 10; float base = 3.6f + i * PI, way = i == 0 ? 1 : -1, px = 0, py = 0, pz = 0;
            for (int k = 0; k <= N + 1; k++) {                                    // out of the water in a loop, then round the shaft, the end waving free
                float s = k / (float) N * grown, a = base + way * 9.0f * Math.max(0, s - 0.18f), rad = mix(2.6f, 0.62f, smooth(s / 0.30f)) + 0.45f * smooth((s - 0.86f) / 0.14f) * (0.7f + 0.3f * sin(t * 0.2f)), Y = -1.3f + 1.2f * smooth(s / 0.2f) + 5.4f * Math.max(0, s - 0.14f) + 0.2f * i - 9.2f * go * go, X = cos(a) * rad + Y * 0.10f * (Y > 0 ? -0.7f : 0), Z = sin(a) * rad;
                if (k > 0) lay(k - 1, px, py, pz, X - px + 1e-4f, Y - py, Z - pz, -px, 0, -pz); px = X; py = Y; pz = Z;
            }
            show(m, HarpoonerModels.ARM, 0, 0, D, 0.62f);
        }
        // it closes; one last bubble comes up and bursts
        if (t > 66 && t < 84) { float e = (t - 66) / 18; for (int i = 0, n = m.some(9, 5); i < n; i++) { float a = i * 2.4f, b = frac(e * 2 + rnd(i, 7)); bubble(m, cos(a) * (0.4f + r * 0.3f * rnd(i, 8)), 0.2f + 1.6f * b, D + sin(a) * (0.4f + r * 0.3f * rnd(i, 8)), 0.22f * (1 - b * 0.4f) * (1 - smooth((e - 0.8f) / 0.2f))); } }
        if (t > 76 && t < 88.5f) { float e = (t - 76) / 12.5f; bubble(m, 0.12f * sin(t * 0.5f), 0.2f + 2.6f * e * e, D, 0.85f * smooth(e * 2.2f) * (1 + 0.05f * sin(t))); }
        if (t > 88) drops(m, 8, 77, 0, 2.7f, D, 0.6f, 1.0f, 0.5f, 0.14f, (t - 88) / 4);
    }

    // ------------------------------------------------------------------ Whalefall: 88 ticks, it strikes at 36
    /** Dark water that swells up out of the ground like something breathing under it. */
    private static void swell(MagicMesh m, float x, float z, float r, float h, float t, float on) {
        if (r < 0.2f) return; int n = m.some(22, 14);
        for (int k = 0; k < 2; k++) { for (int j = 0; j < 5; j++) for (int i = 0; i <= n; i++) {
            float a = TAU * i / n, f = j / 4f, g = r * f * (1 + 0.05f * sin(a * 3 + t * 0.12f) + 0.04f * sin(a * 5 - t * 0.17f)), y = 0.05f + h * (1 - f * f) * (1 - 0.25f * f) + 0.10f * f * (1 - f) * sin(a * 4 + t * 0.4f + j) + 0.015f * k;
            m.node(x + cos(a) * g, y, z + sin(a) * g, k == 0 ? 0.5f + 0.4f * cos(a) * f : 3 * i / (float) n, k == 0 ? 0.5f + 0.4f * sin(a) * f : f * r * 0.24f - t * 0.012f, k == 0 ? shade(j < 2 ? blend(INK, DEEP, 0.5f) : j < 4 ? DEEP : blend(SEA, JADE, 0.4f), 0.95f + 0.25f * f * sin(a + 0.6f)) : alpha(j > 3 ? FOAM : JADE, on * (0.25f + 0.55f * f)));
        } m.net(k == 0 ? MOON : FLAME, false, n + 1); }
    }
    /** Foam that is left lying on the ground between two circles, torn open more and more. */
    private static void lace(MagicMesh m, float x, float z, float in, float out, float t, float on) {
        if (on <= 0.02f || out - in < 0.1f) return; int n = m.some(22, 14);
        for (int k = 0; k < 2; k++) { for (int j = 0; j < 3; j++) for (int i = 0; i <= n; i++) { float a = TAU * i / n, r = mix(in, out, j / 2f) * (1 + 0.05f * sin(a * 3 + 1) + 0.03f * sin(a * 7)); m.node(x + cos(a) * r, 0.05f + 0.03f * k, z + sin(a) * r, (k == 0 ? 3 : 5) * i / (float) n, r * 0.21f + k * 0.3f - t * 0.002f, k == 0 ? alpha(DEEP, on * (j == 1 ? 0.75f : 0.05f)) : alpha(FOAM, on * (j == 0 ? 0.25f : j == 1 ? 0.85f : 0.05f))); } m.net(k == 0 ? CLOUD : FLAME, false, n + 1); }
    }
    private static void whale(MagicMesh m, float t) {
        if (t <= 0 || t >= 88) return;
        float breath = (0.35f + 0.65f * Math.abs(sin(t * 0.33f))) * smooth(t / 5), gone = smooth((t - 58) / 17), open = smooth(t / 7) * (1 - smooth((t - 64) / 15)), out = ease((t - 36) / 26);
        swell(m, 0, D, (4.2f + 0.5f * breath) * open, (t < 13 ? 1.5f * breath : 1.5f * (1 - smooth((t - 13) / 6))) + 0.05f, t, open);
        lace(m, 0, D, Math.max(0.6f, 8.8f * out - 5.5f), 8.8f * out, t, smooth((t - 36) / 3) * (1 - smooth((t - 62) / 24)));
        if (t < 15) for (int i = 0, n = m.some(10, 5); i < n; i++) { float e = frac(t * 0.09f + rnd(i, 41)), a = i * 2.4f; bubble(m, cos(a) * 2.6f * rnd(i, 42), 0.5f + 2.6f * e, D + sin(a) * 2.6f * rnd(i, 42), 0.26f * sin(PI * e) * open); }
        // the way it takes: straight up, over, on its side, down
        float up = ease((t - 11) / 14), over = smooth((t - 20) / 12), down = clamp((t - 29) / 7); down *= down;
        if (t > 10.5f && gone < 1) {
            float swim = smooth((t - 38) / 10), yaw = 0.80f + 0.25f * swim, y = -8.5f + 14.6f * up - 5.4f * down + swim * (0.7f + 0.22f * sin(t * 0.35f)) - 6.4f * gone * gone, back = -3.2f + 3.2f * over;
            turn(yaw, mix(1.42f, -0.04f, over) + 0.12f * (1 - down) * smooth((t - 24) / 6) - 1.15f * smooth((t - 52) / 15), mix(mix(0, 1.25f, smooth((t - 17) / 14)), 0.15f, swim)); bow = 0.045f * mix(1, -1.1f, over) + 0.012f * sin(t * 0.3f);
            float x = sin(yaw) * back, z = D + cos(yaw) * back, warm = 0.75f + 0.25f * sin(t * 0.7f);
            show(m, HarpoonerModels.BONES, x, y, z, 1);
            float b = bow; spot(x, y, z, 1, 0, -0.15f, 2.1f); float hx = p[0], hy = p[1], hz = p[2]; bow = 0; hot = 0.35f * warm; tone = WARM; show(m, HarpoonerModels.HEART, hx, hy, hz, 1.25f + 0.12f * warm); hot = 0; bow = b;
            m.sprite(SOFT, false, hx, hy, hz, 1.5f + 0.2f * warm, 0, alpha(0xFFFFB347, 0.75f * (1 - gone))); m.sprite(SOFT, true, hx, hy, hz, 1.9f, 0, alpha(0xFFFFB347, 0.5f * warm * (1 - gone)));
            clear = 0xFF0F4F5A; thin = 0.20f; rim = 0.90f; inner = 0.82f;
            show(m, HarpoonerModels.WHALE, x, y, z, 1, 3); show(m, HarpoonerModels.WHALE, x, y, z, 1, 0); show(m, HarpoonerModels.WHALE, x, y, z, 1, 1); show(m, HarpoonerModels.WHALE, x, y, z, 1, 2); clear = 0;
            // the sea runs off it
            float pour = smooth((t - 14) / 5) * (1 - smooth((t - 33) / 4));
            if (pour > 0) for (int s = -1; s < 2; s += 2) {
                for (int j = 0; j < 3; j++) for (int i = 0; i <= 8; i++) { float c = -5.4f + 1.35f * i, g = 1.3f * (1 - 0.028f * c * c); float hang = j * (1.5f + 0.8f * rnd(i, 51 + s)); spot(x, y, z, 1, s * g * (over > 0.5f ? 0.3f : 1), over > 0.5f ? s * g : -0.2f, c); m.node(p[0] + s * 0.12f * j, Math.max(0.05f, p[1] - 0.4f - hang), p[2] + 0.1f * j, i * 0.7f, 0.4f * j - t * 0.16f, alpha(j == 0 ? GLOWING : FOAM, pour * (j == 0 ? 0.35f : j == 1 ? 0.85f : 0))); }
                m.net(STREAK, false, 9);
            }
        }
        if (t > 11) drops(m, m.some(20, 9), 60, 0, 0.6f, D, 1.6f, 3.6f, 4.8f, 0.24f, (t - 11.5f) / 15);
        // the wall of water, the foam behind it
        if (t > 35.5f && t < 64) {
            float e = (t - 35.5f) / 28.5f, r = 1.8f + 6.9f * ease(e); wall(m, 0, D, r + 0.8f, 2.9f * sin(PI * mix(0.30f, 1, (float) Math.sqrt(e))), 0.85f + 0.4f * e, t, 9, 1 - smooth((e - 0.8f) / 0.2f));
            drops(m, m.some(26, 10), 71, 0, 0.8f, D, 1.5f, 7.5f, 6.5f, 0.24f, (t - 35.5f) / 17);
        }
        if (t > 37 && t < 80) for (int i = 0, n = m.some(16, 8); i < n; i++) { float a = i * 2.4f, r = 8.6f * (float) Math.sqrt((i + 0.6f) / n), s = smooth((t - 38 - 1.6f * r) / 4) * (1 - smooth((t - 58 - 8 * rnd(i, 81)) / 13)); foam(m, cos(a) * r, 0.16f, D + sin(a) * r, 0.5f + 0.35f * rnd(i, 82), i * 1.3f, s); }
        if (t > 42 && t < 74) for (int i = 0; i < 6; i++) { float e = clamp((t - 42 - 3 * i) / 14); bubble(m, 2.4f * sin(i * 2.2f), 0.2f + 4 * e, D + 2.4f * cos(i * 2.2f), 0.34f * sin(PI * e)); }
    }

    // ------------------------------------------------------------------ The Wreck Sails Again: 80 ticks, she strikes at 22
    private static void fog(MagicMesh m, float x, float y, float z, float half, int i, float on) { if (on > 0.02f) m.sprite(CLOUD, false, x, y, z, half, i * 1.7f, alpha(i % 3 == 0 ? 0xFF7FA6A0 : 0xFFB9D3CB, on)); }
    private static void wreck(MagicMesh m, float t) {
        if (t <= 0 || t >= 80) return;
        float rise = ease((t - 6) / 15), run = clamp((t - 17) / 40), dip = smooth((t - 56) / 19); run = run * run * (3 - 2 * run) * 0.45f + run * 0.55f;
        float z = 3.2f + 12.6f * run + 1.5f * dip, pitch = mix(0.95f, 0.05f, smooth((t - 8) / 13)) + 0.05f * sin(t * 0.32f) * smooth((t - 18) / 6) - 1.0f * dip, y = -8.5f + 8.0f * rise - 0.25f + 0.22f * sin(t * 0.32f + 1) - 10.5f * dip * dip * dip + 1.2f * sin(PI * dip), wake = smooth((t - 5) / 9), end = 1 - smooth((t - 66) / 13);
        // the ground is water where she has been
        int n = 12; float from = 2.4f, to = Math.min(25, 4.5f + 21 * clamp((t - 12) / 40)) * wake;
        if (to > from) {
            for (int k = 0; k < 2; k++) { for (int j = 0; j < 5; j++) for (int i = 0; i <= n; i++) { float f = i / (float) n, Z = mix(from, to, f), half = 2.35f * smooth(Math.min(f * 5, (1 - f) * 5) + 0.05f) * (1 + 0.10f * sin(Z * 1.3f + t * 0.1f)) * end, s = j / 2f - 1; m.node(s * half, 0.06f + 0.03f * k + 0.05f * (1 - s * s) * sin(Z * 1.7f - t * 0.4f), Z, k == 0 ? 0.5f + 0.3f * s : 0.8f * s, k == 0 ? 0.5f : Z * 0.16f, k == 0 ? (j == 0 || j == 4 ? SEA : j == 2 ? INK : DEEP) : alpha(j == 0 || j == 4 ? FOAM : JADE, end * (j == 0 || j == 4 ? 0.95f : 0.5f))); } m.net(k == 0 ? MOON : FLAME, false, n + 1); }
            for (int i = 0, c = m.some(12, 6); i < c; i++) { float f = (i + 0.5f) / c, Z = mix(from, to, f), s = i % 2 * 2 - 1; foam(m, s * 2.3f, 0.16f, Z, 0.55f + 0.25f * rnd(i, 91), i * 2, end * smooth((t - 12 - Z) / 4) * (0.75f + 0.25f * sin(t * 0.3f + i))); }
        }
        if (t > 6 && dip < 1) {
            turn(0, pitch, 0.07f * sin(t * 0.21f) * smooth((t - 18) / 6)); float s = 0.92f;
            show(m, HarpoonerModels.SHIP, 0, y, z, s, 0); show(m, HarpoonerModels.SHIP, 0, y, z, s, 1); show(m, HarpoonerModels.SHIP, 0, y, z, s, 3); show(m, HarpoonerModels.SHIP, 0, y, z, s, 4);
            hot = 0.16f + 0.10f * sin(t * 0.5f); tone = GLOWING; show(m, HarpoonerModels.SHIP, 0, y, z, s, 2); hot = 0.45f; show(m, HarpoonerModels.SHIP, 0, y, z, s, 5); hot = 0;
            spot(0, y, z, s, 0, 3.7f, 9.4f); if (p[1] > 0.3f) { float g = 1.5f + 0.15f * sin(t * 0.9f); m.sprite(SOFT, false, p[0], p[1], p[2], g * 0.8f, 0, alpha(0xFF46D8A8, 0.6f)); m.sprite(SOFT, true, p[0], p[1], p[2], g * 1.6f, 0, alpha(0xFF46D8A8, 0.7f)); }
        }
        // the bow wave: earth and black water thrown to both sides
        float cut = smooth((t - 12) / 6) * (1 - smooth((t - 60) / 9)), nose = z + 7.6f - 1.2f * (1 - rise);
        if (cut > 0.02f) for (int s = -1; s < 2; s += 2) {
            for (int k = 0; k < 2; k++) { for (int j = 0; j < 4; j++) for (int i = 0; i <= 9; i++) {
                float f = i / 9f, h = cut * 3.0f * (float) Math.sqrt(Math.min(1, f * 4 + 0.25f)) * (1 - f * 0.92f) * (1 + 0.16f * sin(i * 1.7f + t * 0.8f)), X = 0.25f + 3.3f * (float) Math.pow(f, 0.8), lean = j == 0 ? 0.25f : j == 1 ? 0.15f : j == 2 ? 0.75f : 1.30f, Y = j == 0 ? 0 : j == 1 ? 0.55f : j == 2 ? 1 : 0.70f;
                m.node(s * (X + lean * h * 0.55f + 0.04f * k), Y * h + 0.02f, nose - 7.5f * f + 0.3f * j * h * 0.3f, i * 0.45f + t * 0.14f, j * 0.33f - t * 0.06f, k == 0 ? shade(j == 0 ? DEEP : j == 1 ? SEA : JADE, 0.92f + 0.1f * s) : alpha(j < 2 ? GLOWING : FOAM, cut * (j == 0 ? 0.3f : j == 1 ? 0.5f : 1) * (1 - 0.5f * f)));
            } m.net(k == 0 ? MOON : STREAK, false, 10); }
            for (int i = 0, c = m.some(6, 3); i < c; i++) { float f = (i + 0.3f) / c, h = cut * 3.0f * (float) Math.sqrt(Math.min(1, f * 4 + 0.25f)) * (1 - f * 0.92f); foam(m, s * (0.4f + 3.3f * (float) Math.pow(f, 0.8) + h * 0.5f), h * 0.92f, nose - 7.5f * f + 0.3f, 0.62f + 0.12f * h, i * 2 + s, cut); }
            for (int i = 0, c = m.some(6, 3); i < c; i++) { float e = frac(t * 0.075f + rnd(i, 95 + s)), size = (0.5f + 0.5f * rnd(i, 97)) * cut * sin(PI * Math.min(1, e * 1.5f + 0.1f)); turn(i * 2 + t * 0.2f, t * 0.25f + i, 0); show(m, i % 2 == 0 ? HarpoonerModels.CLOD0 : HarpoonerModels.CLOD1, s * (0.8f + 3.6f * e), 0.4f + 11 * e * (1 - e) * (0.7f + 0.5f * rnd(i, 98)), nose - 0.5f - 3.5f * e, size); }
        }
        // fog rolls in first and tears when she has passed
        for (int i = 0, c = m.some(22, 10); i < c; i++) { float a = i * 2.4f, Z = 3.2f + 5.5f * rnd(i, 21) + 12 * run * rnd(i, 22), X = (i % 2 * 2 - 1) * (1.4f + 3.4f * rnd(i, 23)); fog(m, X + 0.4f * sin(t * 0.05f + a), 0.35f + 0.8f * rnd(i, 24), Z, 1.6f + 1.4f * rnd(i, 25), i, 0.50f * smooth((t - 1.5f * rnd(i, 26)) / 7) * (1 - smooth((t - 50 - 14 * rnd(i, 27)) / 14))); }
        if (t > 60) for (int i = 0; i < 9; i++) { float e = clamp((t - 60 - i) / 10); bubble(m, 1.6f * sin(i * 2.2f), 0.2f + 2.2f * e, 19.5f + 2 * cos(i * 1.7f), 0.36f * sin(PI * e)); }
    }

    /** Where something is at this moment, out of a list of (tick, x, y, z), into {@link #p}. */
    private static void path(float[] k, float t) { int i = 0; while (i < k.length - 8 && t >= k[i + 4]) i += 4; float f = smooth((t - k[i]) / (k[i + 4] - k[i])); for (int a = 0; a < 3; a++) p[a] = mix(k[i + 1 + a], k[i + 5 + a], f); }
    /** A chain that runs from one place to another; it hangs by {@code sag} and swings by {@code wave}. */
    private static void chain(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float half, float sag, float wave, float t, float slide) {
        float l = len(x1 - x0, y1 - y0, z1 - z0); int n = Math.max(1, Math.min(m.some(40, 18), Math.round(l / (half * 2.1f)))); float px = x0, py = y0, pz = z0;
        for (int i = 1; i <= n; i++) { float f = i / (float) n, b = 4 * f * (1 - f), X = mix(x0, x1, f) + wave * 0.5f * b * cos(f * 13 - t * 1.3f), Y = Math.max(0.12f, mix(y0, y1, f) - sag * b + wave * b * sin(f * 15 - t * 1.6f)), Z = mix(z0, z1, f); band(m, 64, 32, 16, px, py, pz, X, Y, Z, half, frac(slide), CUT, 2); px = X; py = Y; pz = Z; }
    }

    // ------------------------------------------------------------------ Fathomtooth: 46 ticks, thrown at 10
    private static final float[] TIP = {0, -1.57f, 2.32f, 2.24f, 4, -0.91f, 2.29f, 2.8f, 7, -0.40f, 1.64f, 2.32f, 10, -0.29f, 1.3f, 3.15f}, FIST = {10, -0.28f, 1.27f, 0.54f, 16, -0.27f, 1.34f, 0.55f, 19, -0.42f, 0.87f, 0.20f, 23, -0.51f, 1.24f, 0.49f, 26, -0.42f, 0.87f, 0.20f, 30, -0.51f, 1.24f, 0.49f, 33, -0.42f, 0.87f, 0.20f, 37, -0.43f, 1.30f, 0.53f, 40, -0.50f, 1.12f, 0.45f};
    private static final float[] SLEEVE = {0.62f, 1.05f, 1.0f, 0.86f, 0.66f, 0.44f, 0.24f, 0.05f};
    /** Water that lies round a flying thing: torn open in front, drawn to a tail behind. The way it goes is the last {@link #turn}. */
    private static void sleeve(MagicMesh m, float x, float y, float z, float length, float fat, float t, float on) {
        if (length < 0.1f || fat < 0.03f) return; int n = m.some(10, 7);
        for (int k = 0; k < 2; k++) { for (int j = 0; j < 8; j++) for (int i = 0; i <= n; i++) {
            float a = TAU * i / n, f = j / 7f, ragged = j == 0 ? 0.5f * sin(a * 3 + t * 1.3f) : 0, r = fat * SLEEVE[j] * (1 + 0.16f * sin(a * 2 + f * 9 - t * 1.2f)) * (1 + 0.03f * k), swing = 0.30f * fat * sin(f * 7 - t * 1.1f) * f, b = -length * f + ragged * fat, c = cos(a) * r, d = sin(a) * r + swing;
            m.node(x + sx * c + ux * d + fx * b, y + sy * c + uy * d + fy * b, z + sz * c + uz * d + fz * b, 1.5f * i / (float) n + 0.05f * sin(f * 6), k == 0 ? 0.5f : f * length * 0.22f + t * 0.10f, k == 0 ? shade(j == 0 ? JADE : j < 3 ? SEA : blend(SEA, DEEP, 0.7f), 0.85f + 0.3f * sin(a)) : alpha(j == 0 ? FOAM : j < 5 ? GLOWING : JADE, on * (j == 0 ? 1 : 0.46f)));
        } m.net(k == 0 ? MOON : STREAK, false, n + 1); }
        for (int i = 0; i < 6; i++) { float a = i * 1.05f + t * 0.35f, r = fat * 0.85f; foam(m, x + sx * cos(a) * r + ux * sin(a) * r, y + sy * cos(a) * r + uy * sin(a) * r, z + sz * cos(a) * r + uz * sin(a) * r, fat * 0.42f, i + t * 0.2f, on); }
    }
    private static void fathomtooth(MagicMesh m, float t) {
        if (t <= 0 || t >= 46) return;
        if (t < 10) {                                                              // the water climbs out of the ground into the barbs
            path(TIP, t); float x = p[0], y = p[1], z = p[2], e = smooth(t / 8);
            for (int i = 0, n = m.some(10, 5); i < n; i++) { float b = clamp(t / 9 * 1.5f - 0.5f * i / n), a = i * 2.4f, r = 1.5f * (1 - b); if (b > 0 && b < 1) card(m, 2, 195, 28, 28, x + cos(a) * r, mix(0.1f, y, b * b), z + sin(a) * r - 0.3f, 0.13f, 0.18f * (1 + b), 0, 0xF0FFFFFF); }
            along(mix(0.4f, 0, e), mix(-0.5f, 0.05f, e), -1, 0); fx = -fx; fy = -fy; fz = -fz; sleeve(m, x, y, z - 0.35f, 2.5f * e, 0.74f * e, t, e); return;
        }
        float fly = clamp((t - 10) / 6), home = 0.34f * smooth((t - 22) / 4) + 0.36f * smooth((t - 29) / 4) + 0.30f * smooth((t - 35) / 4.5f), tip = t < 16 ? mix(3.1f, 21.8f, fly) : mix(21.8f, 3.1f, home), size = mix(1, 2.35f, clamp((t - 10) / 1.8f)) - 1.35f * smooth((home - 0.55f) / 0.45f);
        float arch = 0.9f * sin(PI * fly), y = t < 16 ? mix(1.25f, 0.95f, fly) + arch : 0.95f + 0.35f * home + 0.45f * sin(PI * home), sx0 = t < 16 ? -0.28f * (1 - fly) : -0.43f * home, back = tip - 3.1f * size;
        turn(0, t < 16 ? 0.16f * (1 - 2 * fly) : -0.16f * (1 - smooth((t - 22) / 2)) + 0.05f * sin(t * 2.2f) * clamp(1 - (t - 16) / 6), t < 16 ? t * 0.9f : 5.4f * 2.6f);
        if (t < 40) show(m, HarpoonerModels.HARPOON, sx0, y, back, size);
        spot(sx0, y, back, size, 0, 0, -1.55f); float bx = p[0], by = p[1], bz = p[2]; spot(sx0, y, back, size, 0, 0, 2.0f); float wx = p[0], wy = p[1], wz = p[2];
        float wet = 1 - smooth((t - 16.5f) / 3), long_ = 1.5f + 8.5f * fly; turn(0, t < 16 ? 0.16f * (1 - 2 * fly) : -0.16f, 0);
        if (wet > 0) sleeve(m, wx, wy, wz, long_ * wet, 1.02f * clamp((t - 9.5f) / 2) * (0.4f + 0.6f * wet) + 0.05f, t, wet);
        path(FIST, t); float hx = p[0], hy = p[1], hz = p[2], loose = t < 17 ? 1 : 1 - smooth((t - 17) / 1.2f), slack = Math.max(0, sin((t - 26) * 0.9f)) * (t > 26 ? 0.5f : 0) * (1 - home);
        if (t < 40) {
            chain(m, hx, hy, hz + 0.3f, bx, by, bz, 0.24f + 0.07f * (1 - home), 0.55f * loose * fly + slack, 0.42f * loose * fly + 0.10f * sin(t * 5) * clamp(1 - (t - 18) / 4) * (t > 17 ? 1 : 0), t, t < 16 ? t * 0.7f : -home * 9);
            turn(0, 0.1f, 0); show(m, HarpoonerModels.REEL, hx, hy, hz, 0.62f * clamp((40 - t) / 2));
        }
        if (t > 11) for (int i = 0, n = m.some(16, 7); i < n; i++) { float Z = 4 + 17 * (i + rnd(i, 5)) / n, e = (t - 10.5f - (Z - 3) / 3.2f) / 9; if (e > 0 && e < 1) { float Y = 1.5f * (1 - e * e) * (0.7f + 0.6f * rnd(i, 6)) + 0.5f * e * (1 - e); card(m, 2, 195, 28, 28, (rnd(i, 7) - 0.5f) * (0.8f + 1.4f * e), Y, Z, 0.16f, 0.22f, 0, 0xF0FFFFFF); } }
        if (t > 17.5f && t < 26) for (int i = 0, n = m.some(14, 6); i < n; i++) { float Z = mix(2, 16, (i + rnd(i, 15)) / n), e = (t - 17.5f - 2 * rnd(i, 16)) / 6; if (e > 0 && e < 1) card(m, 2, 195, 28, 28, (rnd(i, 17) - 0.5f) * 1.2f * e, Math.max(0.05f, 1.2f + 1.3f * e - 2.6f * e * e), Z, 0.12f, 0.17f, 0, 0xF0FFFFFF); }
        if (t > 15.6f && t < 32) { float e = (t - 15.6f) / 16; wall(m, 0, 20.6f, 0.5f + 1.7f * ease(e * 1.6f), 2.9f * sin(PI * mix(0.25f, 1, clamp(e * 1.7f))) , 1.1f, t, 17, 1 - smooth((e - 0.45f) / 0.2f)); drops(m, m.some(12, 6), 18, 0, 0.7f, 20.8f, 0.4f, 2.6f, 3.0f, 0.26f, e * 1.4f); for (int i = 0; i < 5; i++) { float a = i * 1.3f; turn(a + t * 0.2f, t * 0.3f + i, 0); show(m, i % 2 == 0 ? HarpoonerModels.CLOD0 : HarpoonerModels.CLOD1, 2.1f * sin(a) * e * 1.3f, 0.2f + 7.5f * e * (1 - e * 1.25f), 20.8f + 2.1f * cos(a) * e, 0.6f * smooth((0.8f - e) * 5)); } }
        if (home > 0 && t < 41) for (int i = 0; i < 6; i++) { float e = frac(t * 0.16f + i / 6f); card(m, 2, 195, 28, 28, sx0 + 0.15f * sin(i * 2), Math.max(0.05f, y - 0.1f - 1.4f * e * e), back + size * (2.4f - 0.7f * i) + e, 0.10f * (1 - 0.3f * e), 0.15f, 0, 0xF0FFFFFF); }
    }

    // ------------------------------------------------------------------ Angler's Lamp: 62 ticks, the mouth shuts at 20
    /** A soft stain of darkness on the ground, or a soft patch of it standing upright facing you. */
    private static void gloom(MagicMesh m, float x, float z, float r, float on) {
        int n = m.some(24, 14); for (int j = 0; j < 4; j++) for (int i = 0; i <= n; i++) { float a = TAU * i / n, q = j == 0 ? 0 : j == 1 ? 0.5f : j == 2 ? 0.8f : 1; q *= r * (1 + 0.05f * sin(a * 3 + 1) + 0.04f * sin(a * 5)); m.node(x + cos(a) * q, 0.07f, z + sin(a) * q, 0.5f, 0.5f, alpha(INK, on * (j < 2 ? 0.97f : j == 2 ? 0.75f : 0))); } m.net(SOFT, false, n + 1);
    }
    private static void angler(MagicMesh m, float t) {
        if (t <= 0 || t >= 62) return;
        float swim = smooth((t - 1) / 8.5f), dark = smooth((t - 6) / 6) * (1 - smooth((t - 42) / 15)), shut = smooth((t - 18.3f) / 1.9f), sink = smooth((t - 33) / 20);
        // the lamp lets go of its stalk and swims away in an arc
        float back = smooth((t - 53) / 5), lx = t < 50 ? mix(0, 0.5f * sin(PI * swim * 1.5f), 1 - swim * swim * swim) : 0, ly = t < 50 ? mix(1.75f, 1.9f, swim) + 0.8f * sin(PI * swim) + 0.10f * sin(t * 0.5f) : 1.75f, lz = t < 50 ? mix(0.75f, D, swim) : 0.75f, glow = t < 50 ? smooth(t / 3) * (1 - shut) : back * (1 - smooth((t - 58) / 3.5f));
        m.hold(D); gloom(m, 0, D, 5.6f * dark, Math.min(1, dark * 1.4f));
        float yaw = PI - 0.55f, gx = sin(yaw), gz = cos(yaw), come = smooth((t - 10) / 8);
        if (dark > 0.02f) for (int i = 0; i < 9; i++) { float a = yaw + PI + (i - 4) * 0.27f, r = 3.6f + 0.6f * (i % 2); m.sprite(SOFT, false, sin(a) * r, 0.7f + 0.45f * (i % 3) + 0.1f * sin(t * 0.2f + i), D + cos(a) * r, 2.5f, 0, alpha(INK, 0.50f * dark * (1 - 0.5f * sink))); }
        // the head behind it: first only the eyes, then it comes out of the dark
        if (t > 8.5f && sink < 1) {
            float lunge = 0.6f * shut * (1 - smooth((t - 21) / 6)), b = 3.4f * (1 - come) + 1.45f - lunge + 1.5f * sink, X = -gx * b, Y = 1.95f - 0.5f * (1 - come) - 7.0f * sink * sink + 0.12f * sin(t * 0.4f), Z = D - gz * b, s = 1.12f, seen = smooth((t - 8.5f) / 4);
            turn(yaw, 0.42f * smooth((t - 12) / 5) * (1 - shut) - 0.12f * shut * (1 - sink) + 0.5f * sink, 0.05f * sin(t * 0.8f) * smooth((t - 21) / 3)); jaw = 0.80f * smooth((t - 11) / 5) * (1 - shut) + 0.06f * Math.max(0, sin((t - 21) * 1.1f)) * shut;
            tone = INK; hot = Math.max(1 - 0.92f * come, 0.9f * sink); show(m, HarpoonerModels.ANGLER, X, Y, Z, s * seen, 0); show(m, HarpoonerModels.ANGLER, X, Y, Z, s * seen, 1); show(m, HarpoonerModels.ANGLER, X, Y, Z, s * seen, 2); tone = FOAM; hot = 0.25f * (1 - come); show(m, HarpoonerModels.ANGLER, X, Y, Z, s * seen, 3); hot = 0;
            if (t > 20 && t < 34) for (int i = 0; i < 8; i++) { float e = frac(t * 0.07f + i / 8f), a = i * 2.4f; bubble(m, X + gx * 2.2f + sin(a) * (0.7f + e), 1.2f + 2.6f * e, Z + gz * 2.2f + cos(a) * (0.7f + e), 0.30f * sin(PI * e) * (1 - sink)); }
        }
        if (glow > 0.01f) {
            m.hold(t < 50 ? lz : -1); float s = 1 + 0.12f * sin(t * 0.9f);
            m.sprite(SOFT, false, lx, ly, lz, (t < 50 ? 1.15f : 0.4f) * s, 0, alpha(WARM, 0.85f * glow)); m.sprite(SOFT, true, lx, ly, lz, (t < 50 ? 1.7f : 0.6f) * s, 0, alpha(0xFFFFB04A, 0.8f * glow));
            turn(t * 0.12f, 0.25f * sin(t * 0.3f), 0.2f * sin(t * 0.4f)); hot = 0.35f; tone = 0xFFFFE9B0; show(m, HarpoonerModels.LURE, lx, ly, lz, mix(0.5f, 1.0f, swim) * (t < 50 ? 1 : 0.5f) * glow); hot = 0;
            if (t < 12) for (int i = 1; i < 6; i++) { float e = smooth((t - 1 - i * 0.7f) / 8.5f); if (swim < 0.98f && swim > 0.05f) bubble(m, 0.5f * sin(PI * e * 1.5f) + 0.1f * sin(i * 2), mix(1.75f, 1.9f, e) + 0.8f * sin(PI * e) + 0.15f * i * 0.3f, lz + (mix(0.75f, D, e) - lz), 0.14f + 0.03f * (i % 3)); }
        }
        m.hold(-1);
    }

    // ------------------------------------------------------------------ Drift Net: 54 ticks, it lies on them at 17
    private static final float[] HAUL = {0, 0.22f, 0.90f, 0.10f, 2, 0.45f, 0.92f, 0.12f, 4, 0.95f, 1.70f, 0.2f, 6, 0.50f, 1.90f, -0.25f, 10, 0.38f, 1.60f, 0.50f, 18, 0.34f, 1.45f, 0.54f, 28, 0.34f, 1.45f, 0.54f, 32, 0.40f, 0.91f, 0.29f, 34, 0.34f, 1.45f, 0.54f, 38, 0.40f, 0.91f, 0.29f, 40, 0.34f, 1.45f, 0.54f, 44, 0.40f, 0.91f, 0.29f, 52, 0.30f, 0.88f, 0.15f};
    private static void net(MagicMesh m, float t) {
        if (t <= 1 || t >= 53) return;
        path(HAUL, t); float hx = p[0], hy = p[1], hz = p[2], close = 0.34f * smooth((t - 28) / 4) + 0.33f * smooth((t - 34) / 4) + 0.33f * smooth((t - 40) / 4), shrink = smooth((t - 46) / 6.5f);
        float x, y, z, size, yaw = 0.5f;
        if (t < 8) { float a = 0.4f - 5.2f * smooth((t - 1) / 7), r = 1.25f * smooth((t - 1.5f) / 3); x = hx * 0.4f + sin(a) * r; y = mix(1.0f, 2.75f, smooth((t - 1) / 4)); z = cos(a) * r; size = 0.24f + 0.10f * smooth(t / 6); }
        else if (t < 17) { float e = (t - 8) / 9; x = mix(-0.6f, 0, smooth(e * 1.5f)); z = mix(1.0f, D, ease(e * 1.35f)); y = t < 12.5f ? mix(2.75f, 5.2f, smooth((t - 8) / 4.5f)) : 5.2f * (1 - (float) Math.pow((t - 12.5f) / 4.5f, 1.7)); size = mix(0.34f, 1, smooth(e * 1.9f)); }
        else { x = hx * shrink; y = 0.02f + 0.75f * shrink + 0.25f * Math.abs(sin((t - 28) * 0.7f)) * (t > 28 && t < 46 ? 1 : 0); z = mix(D, 4.2f, close) - 3.9f * shrink; size = 1 - 0.80f * shrink; }
        if (t < 1.5f) return; m.hold(z);
        if (t >= 16 && t < 30) lace(m, 0, D, 0.8f, 5.3f, t, 0.55f * smooth((t - 16) / 2) * (1 - smooth((t - 22) / 8)));
        float open = smooth((t - 8) / 4.5f), laid = smooth((t - 15) / 3);
        turn(t < 17 ? 0.5f - 5.5f * smooth((t - 6) / 10) + 5.5f : 0.5f, t < 8 ? 0.9f : 0.34f * (1 - laid) * open * sin((t - 6) * 0.35f), t < 8 ? 0.9f * sin(t) : 0.30f * open * (1 - laid) * cos((t - 9) * 0.5f));
        Props.Model from = HarpoonerModels.NETBAG; if (t < 13) { second = HarpoonerModels.NET; morph = open; } else if (t < 28) { from = HarpoonerModels.NET; second = HarpoonerModels.NETLAID; morph = laid; tall = mix(0.9f, 1, laid); } else { from = HarpoonerModels.NETLAID; second = HarpoonerModels.NETBAG; morph = close; tall = 1 + 0.10f * sin(t * 1.7f) * close * (1 - shrink); wide = 1 + 0.05f * sin(t * 2.1f) * close; }
        if (t < 28 && t > 17) tall = 1 + 0.16f * sin(t * 1.4f) * clamp(1 - (t - 17) / 12);
        if (open > 0.2f && t < 40) { clear = 0xFF2C9C8E; thin = 0.17f * open * (1 - smooth((t - 30) / 9)); rim = 3 * thin; show(m, from, x, y, z, size * 0.985f, 0); clear = 0; }
        show(m, from, x, y, z, size, 0); show(m, from, x, y, z, size, 1); show(m, from, x, y, z, size, 2); show(m, from, x, y, z, size, 3);
        if (t >= 8 && t < 17) spot(x, y, z, size, -sz * mix(1.6f, 5.3f, open), 0.05f, -fz * mix(1.6f, 5.3f, open)); float rx = p[0], ry = p[1], rz = p[2];
        // drops off its rim as it opens and as it lands
        if (t > 9 && t < 19) drops(m, m.some(14, 7), 33, x, y, z, 2.0f, 4.0f, 1.0f, 0.22f, (t - 9) / 9);
        if (t > 16.5f) drops(m, m.some(18, 8), 34, 0, 0.2f, D, 3.8f, 2.2f, 1.7f, 0.24f, (t - 16.5f) / 9);
        for (int i = 0; i < 12 && t > 16.5f && t < 27; i++) { float a = TAU * i / 12; foam(m, 5.3f * cos(a), 0.12f, D + 5.3f * sin(a), 0.5f, i, smooth((t - 16.5f) / 1.5f) * (1 - smooth((t - 20) / 6))); }
        // small fish of light slip out through the meshes
        if (t > 27 && t < 50) for (int i = 0, n = m.some(9, 5); i < n; i++) { float e = (t - 28 - 1.5f * i) / 9; if (e <= 0 || e >= 1) continue; float a = i * 2.4f + e * 1.4f, r = 1.4f + 3.6f * e, yy = 0.8f + 1.6f * sin(PI * e) + 0.4f * rnd(i, 3); turn(a + 0.9f, 0.7f * cos(PI * e), 0.4f * sin(t * 2 + i)); hot = 0.4f; tone = GLOWING; show(m, HarpoonerModels.FISH, x + sin(a) * r, yy, z + cos(a) * r, 1.0f * sin(PI * Math.min(1, e * 1.2f + 0.1f))); hot = 0; }
        m.hold(-1);
        // the draw rope
        float nx = x, ny = t < 8 ? y : t < 28 ? 0.3f : mix(0.3f, 2.9f, close), nz = t < 17 ? z - (t < 8 ? 0 : 4.6f * open * size) : mix(D - 5.2f, z - 0.1f, close); if (t < 17 && t >= 8) { nx = rx; ny = ry; nz = rz; }
        if (shrink < 0.95f) { ny *= 1 - 0.7f * shrink; int n = 12; float px = hx, py = hy, pz = hz, taut = t < 28 ? 0 : 1, sag = (1 - taut) * 0.7f * smooth((t - 10) / 5) + 0.15f; for (int i = 1; i <= n; i++) { float f = i / (float) n, X = mix(hx, nx, f), Y = Math.max(0.06f, mix(hy, ny, f) - sag * 4 * f * (1 - f)), Z = mix(hz, nz, f); band(m, 80, 32, 8, px, py, pz, X, Y, Z, 0.085f, frac(close * 7), CUT, 2); px = X; py = Y; pz = Z; } }
    }

    // ------------------------------------------------------------------ Diving Bell: 56 ticks, it stands round him at 14
    private static void bell(MagicMesh m, float t) {
        if (t <= 0 || t >= 56) return;
        float fall = (float) Math.pow(clamp((t - 0.5f) / 13.5f), 1.5), lift = clamp((t - 41) / 14), y = 11.5f * (1 - fall) + 14.5f * lift * lift * lift - 0.05f, near = 1 - clamp(y / 13), on = smooth(t / 4) * smooth(near * 2.2f), stand = smooth((t - 13.5f) / 1.5f) * (1 - smooth((t - 41) / 3)), swing = 0.10f * sin(t * 0.55f) * (1 - stand) + 0.035f * sin((t - 14) * 1.6f) * (float) Math.exp(-Math.abs(t - 14) * 0.18f), s = 1.16f;
        gloom(m, 0, 0, 1.6f + 1.4f * near, 0.92f * on);
        if (t > 13) { float e = (t - 13.5f) / 16, k = (t - 13.5f) * 0.3f; lace(m, 0, 0, 1.6f, 1.9f + 2.2f * ease(e), t, smooth((t - 22) / 5) * (1 - smooth((t - 40) / 9))); if (e < 1) wall(m, 0, 0, 2.0f + 2.0f * ease(e), 1.35f * sin(PI * mix(0.25f, 1, clamp(e))), 0.7f, t, 27, 1 - smooth((e - 0.6f) / 0.4f)); drops(m, m.some(5, 5), 28, 0, 0.2f, 0, 2.0f, 2.4f, 1.7f, 0.20f, e * 1.3f); }
        turn(0.35f, swing, 0.6f * swing);
        if (y < 13.5f) { if (t < 3) tall = wide = deep = smooth(t / 3); show(m, HarpoonerModels.BELL, 0, y, 0, s); }
        spot(0, y, 0, s, 0, 3.95f, 0); float cx = p[0], cy = p[1], cz = p[2];
        if (t > 1) for (int i = 0, n = m.some(9, 7); i < n; i++) { float Y = cy + 0.86f * i; if (Y > 16) break; turn(i % 2 * 1.57f + 0.35f, 0, 0.06f * sin(i * 0.8f + t * 0.5f) * (1 - stand)); show(m, HarpoonerModels.LINK, cx * (1 + 0.1f * i) + 0.03f * sin(i + t * 0.7f), Y, cz * (1 + 0.1f * i), 1.72f * clamp((16 - Y) / 3) * (t < 3 ? smooth((t - 1) / 2) : 1)); }
        if (y > 12) return;
        // green light in the round windows: he stands behind the glass
        turn(0.35f, swing, 0.6f * swing); float lamp = 0.8f + 0.2f * sin(t * 0.6f), gone = 1 - smooth((y - 6) / 5);
        for (int i = 0; i < 3; i++) {
            float a = i * PI / 2 - PI / 2, dx = sin(a), dz = cos(a); spot(0, y, 0, s, 1.60f * dx, 1.27f, 1.60f * dz); float wx = p[0], wy = p[1], wz = p[2]; spot(0, y, 0, s, 2.6f * dx, 1.27f, 2.6f * dz); float nx = p[0] - wx, nz = p[2] - wz, ny = p[1] - wy, l = Math.max(1e-4f, len(nx, ny, nz)); if (nx * (m.eye(0) - wx) + ny * (m.eye(1) - wy) + nz * (m.eye(2) - wz) <= 0) continue;
            m.sign(SOFT, false, wx, wy, wz, nx / l, ny / l, nz / l, 0.75f, 0, alpha(0xFF3FE0B0, 0.16f * gone)); m.sprite(SOFT, true, wx + nx * 0.2f, wy + ny * 0.2f, wz + nz * 0.2f, 0.95f, 0, alpha(0xFF46E8B4, 0.16f * lamp * gone));
        }
        spot(0, y, 0, s, 0, 2.55f, 1.35f); m.sprite(SOFT, true, p[0], p[1], p[2], 1.3f * lamp, 0, alpha(0xFF9CFFE0, 0.8f * gone));
        // bubbles pour out under the rim
        if (t > 9 && t < 53) for (int i = 0, n = m.some(11, 9); i < n; i++) { float e = frac(t * 0.045f * (0.8f + 0.5f * rnd(i, 61)) + rnd(i, 62)), a = i * 2.4f, r = 1.95f + 0.45f * sin(PI * e) + 0.2f * sin(t * 0.3f + i), Y = Math.max(0, y) + 0.1f + 4.6f * e; bubble(m, cos(a) * r, Y, sin(a) * r, (0.15f + 0.22f * rnd(i, 63)) * sin(PI * Math.min(1, e * 1.15f + 0.08f)) * smooth((t - 9) / 5) * gone); }
        if (lift > 0) drops(m, 6, 64, 0, 0.5f, 0, 1.4f, 0.8f, 0.6f, 0.22f, lift * 1.2f);
    }

    // ------------------------------------------------------------------ Manta Ride: 34 ticks, he is off at 8
    private static void manta(MagicMesh m, float t) {
        if (t <= 0 || t >= 34) return;
        float come = ease((t - 1) / 7), dive = smooth((t - 23) / 10), go = smooth((t - 7) / 3) * (1 - smooth((t - 22) / 5)), y = -1.6f + 2.85f * come + 0.10f * sin(t * 0.7f) * go - 4.6f * dive * dive, z = 0.2f + 8.0f * dive, s = 1.2f;
        // glassy ground and the wide shadow under him
        float glass = smooth(t / 3) * (1 - smooth((t - 26) / 7)); int n = m.some(20, 14);
        for (int k = 0; k < 2; k++) { for (int j = 0; j < 4; j++) for (int i = 0; i <= n; i++) { float a = TAU * i / n, q = (j == 0 ? 0 : j == 1 ? 0.5f : j == 2 ? 0.82f : 1) * (1 + 0.04f * sin(a * 4 + t * 0.4f)), X = cos(a) * q * 3.7f * glass, Z = sin(a) * q * (3.1f + 1.6f * go) * glass - 1.4f * go; m.node(X, 0.05f + 0.03f * k, Z, k == 0 ? 0.5f : 2 * i / (float) n, k == 0 ? 0.5f : q * 0.8f + t * 0.05f * go, k == 0 ? alpha(j < 2 ? DEEP : SEA, glass * (j == 3 ? 0 : 0.92f)) : alpha(j == 3 ? FOAM : JADE, glass * (j == 3 ? 0 : j == 2 ? 0.95f : 0.45f))); } m.net(k == 0 ? SOFT : FLAME, false, n + 1); }
        // spray sheets that its wing tips cut out of the ground, and its wake
        if (go > 0.22f) for (int q = -1; q < 2; q += 2) {
            for (int k = 0; k < 2; k++) { for (int j = 0; j < 3; j++) for (int i = 0; i <= 9; i++) { float f = i / 9f, h = go * 1.05f * (float) Math.sqrt(Math.min(1, f * 5 + 0.05f)) * (1 - f * 0.85f) * (1 + 0.22f * sin(i * 1.9f - t * 1.4f)), X = 3.1f + 1.9f * f + (j == 2 ? 0.75f : j == 1 ? 0.25f : 0) * h; m.node(q * (X + 0.03f * k), (j == 0 ? 0 : j == 1 ? 0.6f : 1) * h, -0.3f - 7.4f * f - 0.15f * j, i * 0.4f + t * 0.22f, j * 0.4f - t * 0.05f, k == 0 ? (j == 0 ? DEEP : j == 1 ? SEA : JADE) : alpha(j == 2 ? FOAM : GLOWING, go * (j == 0 ? 0.3f : j == 1 ? 0.55f : 1) * (1 - 0.6f * f))); } m.net(k == 0 ? MOON : STREAK, false, 10); }
            for (int i = 0; i < 5; i++) { float f = (i + frac(t * 0.3f)) / 5, h = go * 1.05f * (float) Math.sqrt(Math.min(1, f * 5 + 0.05f)) * (1 - f * 0.85f); foam(m, q * (3.1f + 1.9f * f + 0.75f * h), h, -0.4f - 7.4f * f, 0.34f + 0.2f * h, i + q, go * (1 - 0.6f * f)); }
        }
        turn(0, 0.38f * (1 - come) + 0.06f * sin(t * 0.5f) * go - 0.62f * dive * (1.6f - dive), 0.09f * sin(t * 0.45f) * go); flap = 0.62f + 0.15f * (1 - go); beat = t * 0.62f; wag = 0.8f * (1 - 0.7f * dive); bow = dive > 0.02f ? -0.15f * dive : 0;
        if (y > -4) {
            show(m, HarpoonerModels.MANTA, 0, y, z, s, 1); show(m, HarpoonerModels.MANTA, 0, y, z, s, 0); show(m, HarpoonerModels.MANTA, 0, y, z, s, 2);
        }
        if (t < 12) drops(m, m.some(18, 8), 71, 0, 0.1f, 0, 2.2f, 2.2f, 2.0f, 0.24f, (t - 2) / 9); if (t > 25) drops(m, m.some(12, 6), 72, 0, 0.1f, 2, 0.4f, 1.8f, 2.1f, 0.22f, (t - 25.5f) / 8);
    }

    // ------------------------------------------------------------------ Reef in Bloom: 52 ticks, it stands at 14
    /** Each growth: which, angle, distance, size, moment it breaks through. */
    private static final float[][] GROWS = {{0, 0.72f, 3.8f, 1.25f, 8}, {1, 0.95f, 5.2f, 1.0f, 9.5f}, {2, 1.75f, 3.6f, 1.05f, 8.5f}, {3, 2.45f, 4.2f, 1.35f, 9.5f}, {0, 3.45f, 3.4f, 1.2f, 8.5f}, {4, 4.15f, 4.2f, 1.15f, 10}, {1, 4.85f, 3.3f, 1.25f, 8.5f}, {3, 5.6f, 4.0f, 1.2f, 9.5f}, {2, 0.05f, 4.9f, 1.15f, 11}};
    private static void reef(MagicMesh m, float t) {
        if (t <= 0 || t >= 52) return;
        float r = 6.1f * ease((t - 3) / 9), end = smooth((t - 37) / 13), sea = smooth((t - 3) / 5) * (1 - smooth((t - 30) / 10)); int n = m.some(14, 12);
        // sand, nets of light over it
        if (r > 0.2f) for (int k = 0; k < 2; k++) { for (int j = 0; j < 4; j++) for (int i = 0; i <= n; i++) { float a = TAU * i / n, f = j / 3f, g = r * f * (1 + 0.05f * sin(a * 5 + 1) + 0.04f * sin(a * 3)); m.node(cos(a) * g, 0.05f + 0.03f * k + 0.10f * f * (1 - f) * sin(a * 6 + j), sin(a) * g, k == 0 ? 0.5f : 4 * i / (float) n + 0.02f * t, k == 0 ? 0.5f : g * 0.22f - t * 0.008f, k == 0 ? alpha(shade(SAND, j % 2 == 0 ? 0.92f : 1.05f), (j == 3 ? 0 : 0.96f) * (1 - smooth((t - 44) / 7))) : alpha(j == 3 ? JADE : 0xFF2B9C8E, sea * (j == 3 ? 0.2f : 0.75f))); } m.net(k == 0 ? SOFT : FLAME, false, n + 1); }
        if (t > 3) { drops(m, m.some(9, 7), 81, 0, 0.1f, 0, 0.8f, 4.5f, 1.2f, 0.001f, (t - 3) / 9); for (int i = 0, c = m.some(9, 8); i < c; i++) { float e = (t - 3 - 4 * rnd(i, 82)) / 8, a = i * 2.4f, q = 5.4f * (float) Math.sqrt((i + 0.5f) / c); if (e > 0 && e < 1) card(m, 100, 164, 12, 12, cos(a) * q, 0.05f + 5.2f * e * (1 - e) * (0.5f + rnd(i, 83)), sin(a) * q, 0.17f, 0.17f, i, 0xFFFFFFFF); } }
        for (int i = 0; i < GROWS.length; i++) {
            float[] g = GROWS[i]; float x = sin(g[1]) * g[2], z = cos(g[1]) * g[2], up = spring((t - g[4]) / 6.5f), white = smooth((t - 27 - 0.35f * i) / 8), fall = smooth((t - 38 - 0.5f * i) / 8); if (t <= g[4] || fall >= 1) continue; int kind = (int) g[0]; Props.Model d = kind == 0 ? HarpoonerModels.ANTLER : kind == 1 ? HarpoonerModels.FAN : kind == 2 ? HarpoonerModels.BRAIN : kind == 3 ? HarpoonerModels.TUBES : HarpoonerModels.TABLE;
            turn(kind == 1 ? g[1] + 0.4f : g[1] * 3, 0.10f * sin(i), 0.05f * sin(t * 0.3f + i) + 0.30f * fall * (i % 2 * 2 - 1)); wide = deep = mix(0.55f, 1, clamp(up)); tall = up; bleach = white; high = kind == 0 ? 2.2f : kind == 1 ? 2.75f : kind == 2 ? 1.2f : kind == 3 ? 2.0f : 1.8f; show(m, d, x, -0.05f - 1.15f * high * g[3] * fall * fall, z, g[3]);
            if (kind == 0 && white < 0.9f && up > 0.7f) for (int k = 0; k < 3; k++) { float a = k * 2.1f + i; m.sprite(SOFT, true, x + 0.9f * g[3] * cos(a), 2.05f * g[3] * tall - 0.3f * k, z + 0.9f * g[3] * sin(a), 0.6f, 0, alpha(0xFF63F0C8, 0.6f * (1 - white))); }
            if (fall > 0.02f) for (int k = 0; k < 3; k++) { float e = clamp(fall * 1.2f - 0.12f * k); if (e > 0 && e < 1) { float a = k * 2.1f + i * 1.3f; m.sprite(CLOUD, false, x + cos(a) * (0.4f + 1.0f * e), 0.25f + 0.6f * e, z + sin(a) * (0.4f + 1.0f * e), 0.6f + 0.6f * e, a, alpha(0xFFE3CFA2, 0.95f * (1 - e))); } }
        }
        // anemones: a tuft of soft fingers that sway together
        for (int i = 0; i < 6; i++) {
            float a = 1.0f + i * 1.05f, q = 2.2f + 0.35f * (i % 2) + (i > 3 ? 2.6f : 0), x = sin(a) * q, z = cos(a) * q, up = spring((t - 9 - 0.6f * i) / 6) * (1 - smooth((t - 39 - i * 0.5f) / 6)), white = smooth((t - 31) / 8); if (up < 0.05f) continue; int c = blend(i % 3 == 0 ? 0xFFF26E9B : i % 3 == 1 ? 0xFFF7A03C : 0xFFA56BE0, 0xFFFFF9EC, white);
            for (int k = 0, f = 4; k < f; k++) { float b = TAU * k / f, sway = 0.35f * sin(t * 0.28f + i + k * 0.4f), lean = 0.5f; for (int j = 0; j < 3; j++) { float h = j / 2f; m.point(x + cos(b) * (0.18f + lean * h * h) + sway * h * h, 0.05f + 1.15f * up * h, z + sin(b) * (0.18f + lean * h * h) + 0.6f * sway * h * h, 0.16f * (1 - 0.35f * h), j == 2 ? blend(c, GLOWING, 0.65f * (1 - white)) : shade(c, 0.6f + 0.45f * h)); } m.ribbon(MOON, false, 1, 0); }
        }
        // small fish shoot out of it and turn like one
        if (t > 14 && t < 37) for (int i = 0, c = m.some(6, 5); i < c; i++) { float e = clamp((t - 14 - 0.35f * i) / 16), on = smooth((t - 14 - 0.35f * i) / 2) * (1 - smooth((t - 31) / 5)); if (on < 0.02f) continue; float a = i * 0.42f + 3.7f * e * (i % 2 == 0 ? 1 : 1.05f) + (i % 3) * 0.25f, q = 2.4f + 2.5f * smooth(e * 2) + 0.4f * (i % 3 - 1), y = 0.8f + 2.3f * sin(PI * Math.min(1, e * 1.1f + 0.05f)) + 0.35f * (i % 4 - 1.5f); turn(a + PI / 2, 0.3f * cos(e * 5), -0.3f); hot = i % 2 == 0 ? 0.15f : 0.55f; tone = i % 2 == 0 ? FOAM : 0xFFFFB23C; wag = 1.2f; beat = t * 2.5f + i; show(m, HarpoonerModels.FISH, sin(a) * q, y, cos(a) * q, 0.85f * on); hot = 0; }
        for (int i = 0, c = m.some(5, 4); i < c && t > 12 && t < 40; i++) { float e = frac(t * 0.05f + rnd(i, 86)), a = i * 2.4f, q = 2 + 3.4f * rnd(i, 87); bubble(m, cos(a) * q, 0.3f + 3.4f * e, sin(a) * q, 0.22f * sin(PI * e) * smooth((t - 12) / 4) * (1 - smooth((t - 34) / 5))); }
    }

    // ------------------------------------------------------------------ Hook and Line: 48 ticks, the hooks bite at 15
    /** Where the foes stand in a picture without a game. */
    private static final float[] LOOK = {-2.6f, 7, 0, 8.4f, 2.8f, 6.8f, 1, 11};
    private static void hook(MagicMesh m, float t) {
        if (t <= 0 || t >= 48) return;
        int n = m.places < 0 ? 4 : Math.max(1, m.places);
        for (int i = 0; i < n; i++) {
            float X = 0, Z = D; if (m.places < 0) { X = LOOK[i * 2]; Z = LOOK[i * 2 + 1]; } else if (m.places > 0) { X = m.place[i * 3]; Z = m.place[i * 3 + 2]; }
            m.hold(Z); one(m, X, Z, Math.max(0, t - 0.7f * (i % 4)) , i);
        }
        m.hold(-1);
    }
    private static final float[] WAIST = {1.35f, 0.62f, 0.45f, 0.50f, 0.18f};
    private static void one(MagicMesh m, float x, float z, float t, int id) {
        if (t <= 0 || t >= 46) return;
        float top = 7.2f, open = smooth(t / 6) * (1 - smooth((t - 36) / 8)), r = 2.5f * open; boolean many = m.places > 2 || m.places < 0; int n = many ? 9 : m.some(14, 11), rows = many ? 3 : 4;
        // the surface of the water, seen from below: it lies in the air over them
        for (int k = 0; k < 2; k++) { for (int j = 0; j < rows; j++) for (int i = 0; i <= n; i++) { float a = TAU * i / n, f = j / (rows - 1f), q = r * f * (1 + 0.07f * sin(a * 3 + id) + 0.05f * sin(a * 5 + t * 0.1f)), Y = top + 0.16f * sin(f * 9 - t * 0.75f) * (1 - 0.5f * f) * open - 0.05f * k; m.node(x + cos(a) * q, Y, z + sin(a) * q, k == 0 ? 0.5f : 3 * i / (float) n + 0.01f * t, k == 0 ? 0.5f : f * 0.75f - t * 0.015f, k == 0 ? (j == rows - 1 ? SEA : blend(DEEP, SEA, 0.5f + 0.5f * sin(f * 9 - t * 0.75f))) : alpha(j == rows - 1 ? FOAM : GLOWING, open * (j == rows - 1 ? 0.95f : 0.75f))); } m.net(k == 0 ? MOON : FLAME, false, n + 1); }
        float sink = smooth((t - 4) / 9), bite = smooth((t - 13.5f) / 1.5f), jerk = ease((t - 17) / 5), snap = clamp((t - 32) / 1.2f), after = Math.max(0, t - 32), size = 1.05f;
        float y = top + 0.4f - 3.6f * sink - 0.75f * bite + 2.0f * jerk + 0.10f * sin(t * 2.6f) * clamp(1 - (t - 17) / 9) * jerk - 0.055f * after * after, swing = 0.55f * sin((t - 4) * 0.55f) * smooth((t - 4) / 3) * (1 - bite) * sink, hx = x + 1.7f * sin(swing), hz = z + 0.5f * sin(t * 0.4f) * (1 - bite) * sink;
        float gone = 1 - smooth((t - 40) / 5);
        if (t > 4 && y > 0.1f && gone > 0) {
            turn(id * 0.9f + 0.6f + t * 0.05f * (1 - bite) + after * 0.15f, 0, -swing * 0.8f + 0.25f * bite * (1 - jerk) + after * 0.06f); show(m, HarpoonerModels.HOOK, hx, y, hz, size * smooth((t - 3.5f) / 3) * gone);
            spot(hx, y, hz, size, 0, 1.9f, 0); float ly = p[1], lx = p[0], lz = p[2], hum = t > 17 && t < 32 ? 0.10f * sin(t * 6) * clamp(1.3f - (t - 17) / 13) : 0;
            // the line: slack, then tight as a string, then it springs back up
            float px = x, py = top - 0.02f, pz = z; int c = many ? 5 : 8; band(m, 80, 32, 8, hx, y + 0.08f, hz, mix(hx, lx, 0.58f), mix(y, ly, 0.58f), mix(hz, lz, 0.58f), 0.075f, 0, 0x96FFF4DC, 2); float curl = 0.35f * (1 - bite) * sink + 0.9f * snap; float low = snap > 0 ? mix(ly, top - 0.8f, ease(after / 6)) : ly;
            if (low < top - 0.1f && (snap == 0 || after < 8)) for (int i = 1; i <= c; i++) { float f = i / (float) c, b = 4 * f * (1 - f), X = mix(x, snap > 0 ? x : lx, f) + curl * b * sin(f * 8 + t * (0.5f + snap)) + hum * b, Y = mix(top - 0.02f, low, f), Z = mix(z, snap > 0 ? z : lz, f) + 0.5f * curl * b * cos(f * 9 + t * 0.6f); band(m, 80, 32, 8, px, py, pz, X, Y, Z, 0.075f, 0, 0x96FFF4DC, 2); px = X; py = Y; pz = Z; }
        }
        // where the line goes through it the water jumps
        for (int k = 0; k < 2; k++) { float e = k == 0 ? (t - 4) / 8 : (t - 17) / 9; if (e > 0 && e < 1) { for (int i = 0; i < 7; i++) { float a = i * 0.9f, q = 0.25f + 1.3f * e; card(m, 2, 195, 28, 28, x + cos(a) * q, top - 0.2f - (k == 0 ? 2.6f : 4.4f) * e * e * (0.6f + 0.5f * rnd(i, 91)), z + sin(a) * q, 0.15f, 0.21f, 0, 0xF0FFFFFF); } foam(m, x, top - 0.12f, z, 0.7f * sin(PI * e) + 0.1f, id, sin(PI * e)); } }
        // the bite, and what is dragged up with it: a pillar of water torn out of the ground
        if (t > 15.5f && t < 31) {
            float up = ease((t - 15.5f) / 6), thin_ = 1 - smooth((t - 21) / 9), h = 3.9f * up * mix(0.55f, 1, thin_);
            for (int k = 0; k < 2; k++) { for (int j = 0; j < 5; j++) for (int i = 0; i <= 6; i++) { float a = TAU * i / 6, f = j / 4f, q = WAIST[j] * thin_ * (1 + 0.16f * sin(a * 2 + f * 5 - t * 0.9f)); m.node(hx + cos(a) * q + 0.12f * sin(f * 5 + t * 0.5f), 0.03f + h * f, hz + sin(a) * q, 2 * i / 7f, f * h * 0.24f - t * 0.09f, k == 0 ? shade(j == 0 ? DEEP : j < 3 ? SEA : JADE, 0.85f + 0.3f * cos(a - 0.7f)) : alpha(j == 0 || j == 4 ? FOAM : GLOWING, j == 0 || j == 4 ? 0.9f : 0.5f)); } m.net(k == 0 ? MOON : STREAK, false, 7); }
            for (int i = 0; i < 4; i++) { float a = i * 1.57f + id; foam(m, hx + cos(a) * 1.15f * thin_, 0.2f, hz + sin(a) * 1.15f * thin_, 0.55f, i, thin_); } foam(m, hx, h, hz, 0.7f, id, thin_);
        }
        if (t > 14 && t < 30) { float e = (t - 14) / 16; drops(m, 7, 92 + id, hx, 1.4f, hz, 0.3f, 1.8f, 1.5f, 0.22f, e * 1.6f); if (jerk > 0) for (int i = 0; i < 7; i++) { float a = i * 0.9f, f = clamp((t - 17 - 0.4f * i) / 11); if (f > 0 && f < 1) card(m, 2, 195, 28, 28, hx + cos(a) * 0.6f * (1 - 0.4f * f), 0.3f + 4.6f * f, hz + sin(a) * 0.6f * (1 - 0.4f * f), 0.13f, 0.30f * (1 - 0.5f * f), PI, 0xF0FFFFFF); } }
    }
}
