package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;
import static com.newuniverse.nusmp.vfx.client.flow.BoneSpells.*;

/** Zenon's mixed magic: bone that carries cut space on its edge. A cut shows the same four steps of the world as in Spatial Magic: turf or sky, loam, stone, night. */
final class BoneCuts {
    private static final int NIGHT = 0xFF17122E, VIOLET = 0xFF8F7FD8, PAPER = 0xFFD9D2EC, LOAM = 0xFF80553A, CLAY = 0xFF9A7650, ROCK = 0xFF6C6A74, VOID = 0xFF010204;
    private static int sky = 0xFFABC9FF, ground = 0xFF5C8A38;
    private static int bright(int c, float k) { return shade(c, k); }
    private static int deep(int c) { return c & 0xFF000000 | (int) ((c >> 16 & 255) * 0.78f) << 16 | (int) ((c >> 8 & 255) * 0.86f) << 8 | (int) ((c & 255) * 0.97f); }
    private static int soil(int c, float k) { return bright(c, k * ((ground >> 8 & 255) / 138f)); }
    private static int wall(MagicMesh m, float y, int layer, float k) { boolean up = y > m.eye(1); return layer == 0 ? up ? bright(sky, k) : bright(ground, k * 1.15f) : layer == 1 ? up ? bright(deep(sky), k) : soil(LOAM, k * 1.2f) : up ? bright(blend(deep(sky), NIGHT, 0.35f), k) : soil(ROCK, k * 1.2f); }
    private static void grain(MagicMesh m, float x, float y, float z, float u, float v, int c) { m.node(x, y, z, (128.2f + u % 126) / 512, (384.2f + v % 62) / 512, c); }
    private static void night(MagicMesh m, float x, float y, float z, float u, float v, int c) { m.node(x, y, z, (256.2f + u % 118) / 512, (384.2f + v % 73) / 512, c); }
    private static void plain(MagicMesh m, float x, float y, float z, int c) { m.node(x, y, z, 460 / 512f, 388 / 512f, c); }
    private static void flat(MagicMesh m, float x, float y, float z, int c) { m.node(x, y, z, 0.5f, 0.5f, c); }

    /** The place of a cut: middle, the way it runs (c, s in the plane across his look), how far its ends come back to him, and the side the whole is turned to. */
    private static float X0, Y0, Z0, way_c, way_s, bow, L, tc = 1, ts, ox, oy, oz, floor;
    private static void put(float s, float d) { float a = s * L, y = a * way_s + d * way_c, z = a * way_c - d * way_s, x = -bow * s * s; ox = X0 + tc * x - ts * z; oy = Math.max(floor, Y0 + y); oz = Z0 + ts * x + tc * z; }
    /**
     * A cut through the world along the swing. {@code open} half its width; {@code from}..1 the part that still gapes (it shuts the way the blade went); {@code slip}: how far its two sides are off.
     */
    private static void rend(MagicMesh m, float open, float from, float slip, float air, int seed) {
        if (open < 0.015f || from > 0.97f) return; int n = m.some(13, 9);
        for (int d = -1; d <= 1; d += 2) for (int b = 0; b < 5; b++) {
            for (int i = 0; i <= n; i++) { float f = mix(from, 1, i / (float) n), g = i / (float) n * 2 - 1, w = (float) Math.pow(Math.max(0, 1 - g * g), 0.75f); for (int o = 0; o < 2; o++) { int e = b + o; float wide = e == 0 ? 0.62f + 0.35f * rnd(i + 20 * d + 30, seed) : (0.30f - 0.058f * (e - 1)) * (0.78f + 0.44f * rnd(i + 20 * e + (d > 0 ? 100 : 0), seed + 1)); put(f + d * slip * w, d * open * 3.2f * w * wide); if (b == 0) { int c = oy > m.eye(1) + 0.8f ? bright(deep(sky), 0.90f) : oy > m.eye(1) - 0.05f ? bright(ground, 1.05f) : bright(sky, 1.02f); flat(m, ox, oy, oz, alpha(c, o == 0 ? 0 : air)); } else grain(m, ox, oy, oz, 11 * i, 9 * e, wall(m, oy, Math.min(2, b - 1), (b == 4 ? 0.45f : 1.15f) * (o == 0 ? 1.1f : 0.55f))); } }
            m.net(b == 0 ? SOFT : KIT, false, 2); }
        for (int i = 0; i <= n; i++) { float f = mix(from, 1, i / (float) n), g = i / (float) n * 2 - 1, w = (float) Math.pow(Math.max(0, 1 - g * g), 0.75f); for (int d = -1; d <= 1; d += 2) { put(f + d * slip * w, d * open * 3.2f * w * 0.075f * (0.78f + 0.44f * rnd(i + 100 + (d > 0 ? 100 : 0), seed + 1))); night(m, ox, oy, oz, 8 * i, 30 + 20 * d, 0xFF6A5F98); } } m.net(KIT, false, 2);
        for (int k = 0; k < 6; k++) { float a = mix(from, 1, (k + 0.7f * rnd(k, seed + 3)) / 6.4f), b = Math.min(1, a + 0.16f * (1 - from)), d = k % 2 == 0 ? 1 : -1, ga = 2 * (a - from) / (1 - from) - 1, gb = 2 * (b - from) / (1 - from) - 1; put(a + d * slip, d * open * 0.98f * (float) Math.pow(Math.max(0, 1 - ga * ga), 0.75f)); if (oy <= floor + 0.02f) continue; float x = ox, y = oy, z = oz; put(b + d * slip, d * open * 0.98f * (float) Math.pow(Math.max(0, 1 - gb * gb), 0.75f)); pull(m, x, y, z, ox, oy, oz, 0.03f, k % 3 == 0 ? VIOLET : PAPER, WHITE); }
    }
    private static void where(float x, float y, float z, float way, float b, float l, float turn) { X0 = x; Y0 = y; Z0 = z; way_c = cos(way); way_s = sin(way); bow = b; L = l; tc = cos(turn); ts = sin(turn); floor = G + 0.03f; }
    /** The hard line right after the blade: ink, violet, white, longer than the cut itself. */
    private static void line(MagicMesh m, float from, float to, float w) { if (to - from < 0.03f || w < 0.004f) return; for (int o = 0; o < 3; o++) { for (int i = 0; i <= 8; i++) { float f = i / 8f; put(mix(from, to, f), 0); m.point(ox, oy, oz, w * (o == 0 ? 1 : o == 1 ? 0.62f : 0.24f) * (0.08f + 0.92f * f) * (i == 8 ? 0.05f : 1), o == 0 ? INK : o == 1 ? VIOLET : WHITE); } m.ribbon(SOFT, false, 0, 0.5f); } }
    private static final float[] FALL = {0, 0.16f, 0.38f, 0.66f, 1.1f}, NARROW = {1, 0.90f, 0.72f, 0.60f, 0.42f};
    /** The ground cut open from x0, z0 to x1, z1: one looks down past turf, loam, clay and stone into the dark, in true depth. */
    private static void furrow(MagicMesh m, float x0, float z0, float x1, float z1, float half, float open, int seed) {
        float dx = x1 - x0, dz = z1 - z0, l = (float) Math.sqrt(dx * dx + dz * dz); if (open < 0.03f || l < 0.2f) return; dx /= l; dz /= l; float nx = -dz, nz = dx, eh = Math.max(0.3f, m.eye(1) - G); int n = m.some(8, 6);
        for (int k = 0; k < 5; k++) for (int d = -1; d <= 1; d += 2) { if (k == 4 && d > 0) continue; for (int i = 0; i <= n; i++) { float f = i / (float) n, j = i == 0 || i == n ? 0 : 0.30f * (rnd(i, seed) - 0.5f), px = x0 + dx * l * f + nx * j, pz = z0 + dz * l * f + nz * j, w = half * open * (float) Math.pow(sin(PI * (0.04f + 0.92f * f)), 0.6f) * (0.7f + 0.6f * rnd(i, seed + 1)); for (int o = 0; o < 2; o++) { int s = k == 4 ? 4 : k + o, side = k == 4 ? o == 0 ? -1 : 1 : d; float W = side * w * NARROW[s] * (s == 0 ? 1 : 0.85f + 0.25f * rnd(i + 20 * s, seed + 2 + side)), q = eh / (eh + 0.7f * FALL[s] * open), A = m.eye(0) * (1 - q) + (px + nx * W) * q - px, B = m.eye(2) * (1 - q) + (pz + nz * W) * q - pz, u = Math.max(-w, Math.min(w, A * nx + B * nz)); int c = k == 0 ? soil(LOAM, d > 0 ? 1.25f : 0.8f) : k == 1 ? soil(CLAY, d > 0 ? 1.1f : 0.7f) : k == 2 ? soil(ROCK, d > 0 ? 0.95f : 0.6f) : k == 3 ? soil(ROCK, 0.35f) : VOID; if (k == 4) plain(m, px + nx * u, G + 0.012f + 0.003f * k, pz + nz * u, c); else grain(m, px + nx * u, G + 0.012f + 0.003f * k, pz + nz * u, 11 * i, 8 * s, bright(c, o == 0 ? 1.1f : 0.6f)); } } m.net(KIT, false, 2); }
    }

    // ------------------------------------------------------------------ the sword

    // ------------------------------------------------------------------ Demon Sword Dainsleif
    static final float[] AT = {3, 9, 15}, WAY = {-0.60f, 2.80f, -1.42f};
    /** The sword in the caster's hand (the server's own model) cuts three times: from the upper left, back and up, and straight down into the ground. */
    static void dainsleif(MagicMesh m, float t, float dur, float p) {
        ground = MagicArt.SITE.ground(2.5f, -1.5f, 0, 0xFF5C8A38);
        for (int k = 0; k < 3; k++) { float e = t - AT[k] + 0.35f; if (e <= 0 || e > 9) continue; boolean last = k == 2; float l = (last ? 2.35f : k == 1 ? 2.05f : 1.9f) * (0.8f + 0.25f * p), run = ease(e / 0.8f), out = smooth((e - (last ? 2.8f : 2.2f)) / (last ? 3.2f : 3)); where(2.7f + 0.25f * k, 0.07f, 0, WAY[k], 0.95f, l, 0);
            rend(m, (last ? 0.40f : 0.29f) * l * ease((e - 0.2f) / 1.1f) * (1 - 0.45f * out), -1 + 2 * out, 0.10f * smooth((e - 0.8f) / 1.4f) * (1 - out), 0.80f * (1 - out), 150 + 5 * k); if (e < 2.4f) line(m, -1.15f + 1.6f * smooth((e - 0.9f) / 1.5f), -1.15f + 2.4f * run, 0.075f * (1 - 0.4f * run));
            for (int i = 0, n = m.some(9, 5); i < n; i++) { float s = -0.9f + 1.8f * (i + rnd(i, 160 + k)) / n; put(s, 0); float v = 0.10f + 0.10f * rnd(i, 161 + k); fling(m, ox, oy, oz, 0.05f + 0.06f * rnd(i, 162), way_s * v + 0.05f, way_c * v, e - 0.3f * (s + 1), 7, 0.07f + 0.06f * rnd(i, 163), i + k); }
            for (int i = 0; i < 3; i++) { put(0.55f + 0.25f * i, 0); dust(m, ox + 0.05f * e, oy + 0.06f * way_s * e, oz + 0.08f * way_c * e, 0.10f + 0.05f * e, i + k, 0.6f * (1 - e / 6)); } }
        float e = t - AT[2]; if (e > 0) { float shut = 1 - smooth((e - 9) / 6), a = ease(e / 2.2f); furrow(m, 1.9f, 0.05f, 1.9f + 3.6f * a, -0.15f, 0.26f, shut, 170); clods(m, 3.2f, 0, 0.9f, 1.2f, 0.10f, e, shut, 10, 171); ring(m, 3.2f, 0, 0.9f, 0.32f, e, 8, 8, 172); }
    }

    // ------------------------------------------------------------------ Spatial Rupture
    /** One piece of cut space leaves the blade and flies on, dragging a furrow; the way it came stays creased for a moment. The server sends one for each it throws; the swing is drawn with the first. */
    static void rupture(MagicMesh m, float t, float dur, float len, float p) {
        float e = t; ground = MagicArt.SITE.ground(3, -1.5f, 0, 0xFF5C8A38);
        if (MagicArt.SITE.shot == 0 && e < 3) { where(2.0f, 0.07f, 0, WAY[0], 0.8f, 1.7f, 0); line(m, -1.1f + 1.8f * smooth((e - 0.4f) / 1.6f), -1.1f + 2.3f * ease((e + 0.6f) / 0.9f), 0.07f); }
        if (e < 0) return; float shut = smooth((e - 10.5f) / 3.5f);
        { int k = MagicArt.SITE.shot % 3; float a = 0, c = 1, s = 0, d = Math.min(len, 1.6f + 1.9f * e), l = (k == 0 ? 2.25f : 1.7f) * p, open = ease((e + 0.6f) / 1.5f) * (1 - shut), way = k == 0 ? -0.95f : k == 1 ? -1.25f : -0.65f;
            where(c * d, 0.02f, s * d, way, 0.5f, l, a); rend(m, 0.34f * l * open, -0.98f, 0.10f + 0.05f * sin(t * 1.3f + k), 0.7f * (1 - shut), 180 + 7 * k);
            for (int j = 1; j < 5; j++) { float b = d - 1.7f * j; if (b < 3 || shut > 0.6f) continue; where(c * b, 0.02f, s * b, way + 0.12f * j, 0.4f, l * (1 - 0.13f * j), a); line(m, -0.95f, 0.95f, 0.10f / (1 + 0.5f * j)); }
            float g0 = 1.6f + Math.max(0, 1.9f * (e - 6)), side = 0.35f; if (d - g0 > 0.5f) furrow(m, c * g0 - s * side, s * g0 + c * side, c * d - s * side, s * d + c * side, 0.17f, 1 - shut, 190 + k);
            for (int i = 0, n = m.some(6, 3); i < n; i++) { float at = 2.5f + (len - 3) * (i + rnd(i, 195 + k)) / n, q = e - (at - 1.6f) / 1.9f; if (q <= 0) continue; clods(m, c * at - s * side, s * at + c * side, 0.35f, 0.8f, 0.09f, q, 1 - shut, 2, 196 + i); if (q < 7) dust(m, c * at - s * side, G + 0.2f + 0.04f * q, s * at + c * side, 0.16f + 0.05f * q, i, 0.6f * (1 - q / 7)); }
        }
    }
    /** Where one of them runs out: the cut stands a moment, its sides slip, it is pushed shut. */
    static void passed(MagicMesh m, float t, float dur, float p) {
        float open = ease((t + 0.5f) / 1.4f) * (1 - smooth((t - 6) / 5)); where(0, 0, 0, -0.95f, 0.2f, 1.3f * p, 0); rend(m, 0.36f * p * open, -0.98f, 0.18f * ease(t / 3) * (1 - smooth((t - 7) / 4)), 0.8f * open, 200); if (t > 8) line(m, -1, 1, 0.05f * (1 - smooth((t - 11) / 3)));
        for (int i = 0; i < 8; i++) { float a = TAU * i / 8; fling(m, 0, 0, 0, 0.05f, sin(a) * 0.12f + 0.05f, cos(a) * 0.14f, t + 0.4f, 7, 0.10f * p, i); } ring(m, 0, 0, 0.7f * p, 0.24f, t, 8, 6, 201);
    }
}
