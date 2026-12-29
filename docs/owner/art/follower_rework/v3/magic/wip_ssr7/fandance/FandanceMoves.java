package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.X;
import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.Y;
import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.Z;
import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.W;
import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.F;
import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.axes;
import static com.newuniverse.nusmp.vfx.client.flow.FlowWet.dye;
import static com.newuniverse.nusmp.vfx.client.flow.FlowWet.rope;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** The magic of the Tempest Dancer: wind that has folds like silk, silk that moves like wind. Turquoise and violet with gold hems. The iron fan in pieces and the screen come from {@link FandanceModels}, scarves of wind are Air Magic's. Render thread only. */
final class FandanceMoves {
    private static final int WHITE = 0xFFF4FFFC, PALE = 0xFFB6F6EA, TEAL = 0xFF35C4B8, SEA = 0xFF128089, DEEP = 0xFF0B4A5C, LILAC = 0xFFC79AF6, VIOLET = 0xFF8A50D8, PLUM = 0xFF43207E, GOLD = 0xFFF6C858, AMBER = 0xFFC98426, LIT = 0xFFFFFFFF;
    private static final float TAU = 6.2832f, PI = 3.1416f, K = 1.42f / 63.9f;      // K: blocks per unit of the fan's own mesh
    static final java.util.Set<String> MOVES = java.util.Set.of("fandance_opening_bow", "fandance_borrowed_fan", "fandance_peacocks_eyes", "fandance_sash_draw", "fandance_behind_the_fan", "fandance_turn_on_one_foot", "fandance_nine_fan_waltz");

    private FandanceMoves() {}

    static boolean draw(String move, MagicMesh m, float t) {
        switch (move) {
            case "fandance_nine_fan_waltz" -> waltz(m, t);
            case "fandance_opening_bow" -> bow(m, t);
            case "fandance_borrowed_fan" -> borrowed(m, t);
            case "fandance_peacocks_eyes" -> peacock(m, t);
            case "fandance_sash_draw" -> sashes(m, t);
            case "fandance_behind_the_fan" -> screen(m, t);
            case "fandance_turn_on_one_foot" -> glide(m, t);
            default -> { return false; }
        }
        return true;
    }

    // ------------------------------------------------------------------ where the next fan is: its rivet, where its leaf points (u), its side (s), its flat side (n)
    private static float ox, oy, oz, ux, uy, uz, sx, sy, sz, nx, ny, nz;

    private static float len(float x, float y, float z) { return (float) Math.sqrt(x * x + y * y + z * z); }

    /** u is kept, s is made square to it. */
    private static void hang(float x, float y, float z, float ax, float ay, float az, float bx, float by, float bz) {
        float l = Math.max(1e-5f, len(ax, ay, az)); ux = ax / l; uy = ay / l; uz = az / l;
        float d = bx * ux + by * uy + bz * uz; bx -= d * ux; by -= d * uy; bz -= d * uz; l = Math.max(1e-5f, len(bx, by, bz)); sx = bx / l; sy = by / l; sz = bz / l;
        nx = sy * uz - sz * uy; ny = sz * ux - sx * uz; nz = sx * uy - sy * ux; ox = x; oy = y; oz = z;
    }
    /** Brings the fan that is hung now home into a hand: k 1 = just as the hand holds it (its rivet, its leaf, its side). */
    private static void home(float k, float x, float y, float z, float ax, float ay, float az, float bx, float by, float bz) {
        if (k > 0) hang(mix(ox, x, k), mix(oy, y, k), mix(oz, z, k), mix(ux, ax, k), mix(uy, ay, k), mix(uz, az, k), mix(sx, bx, k), mix(sy, by, k), mix(sz, bz, k));
    }
    private static float px(float a, float r, float d) { return ox + (ux * cos(a) + sx * sin(a)) * r + nx * d; }
    private static float py(float a, float r, float d) { return oy + (uy * cos(a) + sy * sin(a)) * r + ny * d; }
    private static float pz(float a, float r, float d) { return oz + (uz * cos(a) + sz * sin(a)) * r + nz * d; }

    /** The angle of rib i of n + 1 when the fan is open that far: the ribs leave the stack one after another. */
    private static float rib(int i, int n, float open, float spread) { return 2 * spread * (Math.min(i / (float) n, open) - open * 0.5f); }

    /** The iron fan of the hands, in pieces, so that it can fold: about 130 faces. {@code turned} to light, {@code gone} burnt away. */
    private static void iron(MagicMesh m, float open, float size, float turned, float gone) {
        if (gone >= 1) return;
        final float spread = 1.152f; float k = K * size;
        Props.thing(m, KIT_FANDANCE, FandanceModels.HANDLE, ox, oy, oz, ux, uy, uz, sx, sy, sz, size, -9, 9, 0.88f, turned, PALE, gone);
        for (int i = 0; i < 8; i++) {
            float a = rib(i, 7, open, spread), c = cos(a), d = sin(a), fold = (i % 2 == 0 ? -0.05f : 0.05f) * Math.min(1, open * 1.6f), off = (i - 3.5f) * 1.25f * k * (1 - Math.min(1, open * 2.2f));
            float x = ux * c + sx * d + nx * fold, y = uy * c + sy * d + ny * fold, z = uz * c + sz * d + nz * fold, l = len(x, y, z); x /= l; y /= l; z /= l;
            float bx = sx * c - ux * d, by = sy * c - uy * d, bz = sz * c - uz * d;
            Props.thing(m, KIT_FANDANCE, i == 0 || i == 7 ? FandanceModels.GUARD : FandanceModels.RIB, ox + nx * off, oy + ny * off, oz + nz * off, x, y, z, bx, by, bz, size, -9, 9, 0.88f, turned, PALE, gone);
        }
        for (int i = 0; i < 7; i++) {
            float a = rib(i, 7, open, spread), b = rib(i + 1, 7, open, spread); if (b - a < 0.02f) continue;
            float f = (i % 2 == 0 ? -0.05f : 0.05f) * Math.min(1, open * 1.6f), wide = clamp((b - a) / (2 * spread / 7)), g = i % 2 == 0 ? 0.76f : 0.90f; int c = alpha(blend(blend(0xFF000000, LIT, g), PALE, turned), 1 - gone);
            m.node(px(a, 9 * k, f * 9 * k), py(a, 9 * k, f * 9 * k), pz(a, 9 * k, f * 9 * k), 0.4f / 256, 223.6f / 256, c); m.node(px(b, 9 * k, -f * 9 * k), py(b, 9 * k, -f * 9 * k), pz(b, 9 * k, -f * 9 * k), (0.4f + 31.2f * wide) / 256, 223.6f / 256, c);
            m.node(px(a, 24 * k, f * 24 * k), py(a, 24 * k, f * 24 * k), pz(a, 24 * k, f * 24 * k), 0.4f / 256, 192.4f / 256, c); m.node(px(b, 24 * k, -f * 24 * k), py(b, 24 * k, -f * 24 * k), pz(b, 24 * k, -f * 24 * k), (0.4f + 31.2f * wide) / 256, 192.4f / 256, c);
            m.net(KIT_FANDANCE, false, 2);
        }
    }

    /** A fan of wind: eight folds of see-through silk, its drawing in light on them, ribs of light, and a hem that blows off. About 60 faces. {@code on} 0..1 how much of it is there. */
    private static void wind(MagicMesh m, float t, int seed, float open, float r0, float r1, float on, boolean violet) {
        if (on <= 0.02f) return;
        final int n = 8; final float spread = 1.22f; int low = violet ? PLUM : DEEP, mid = violet ? VIOLET : SEA, high = violet ? LILAC : TEAL; float wide = Math.min(1, open * 1.5f), deep = 0.085f * wide;
        for (int row = 0; row <= 2; row++) for (int i = 0; i <= n; i++) {        // the body: every fold has a light and a dark side
            float f = row / 2f, r = mix(r0, r1, f), a = rib(i, n, open, spread), d = (i % 2 == 0 ? -deep : deep) * r * (1 + 0.25f * sin(t * 0.5f + i * 0.9f + seed)); int c = blend(row == 0 ? low : row == 1 ? mid : high, i % 2 == 0 ? low : WHITE, i % 2 == 0 ? 0.45f : 0.10f);
            m.node(px(a, r, d), py(a, r, d), pz(a, r, d), 0.5f, 0.5f, alpha(c, on * (0.62f + 0.24f * f)));
        }
        m.net(SOFT, false, n + 1);
        for (int i = 0; i < n; i++) {                                            // the drawing: threads, eyes, scallops
            float a = rib(i, n, open, spread), b = rib(i + 1, n, open, spread); if (b - a < 0.02f) continue;
            float u = (32.3f + 16 * (i % 4)) / 256, v = u + 15.4f / 256, da = (i % 2 == 0 ? -deep : deep), run = on * (0.55f + 0.06f * sin(t * 0.6f - i * 0.8f + seed)); int c0 = alpha(violet ? LILAC : PALE, run), c1 = alpha(GOLD, run);
            for (int row = 0; row <= 1; row++) { float r = mix(r0, r1 * 1.01f, row), w = row == 0 ? 223.5f / 256 : 192.5f / 256; m.node(px(a, r, da * r), py(a, r, da * r), pz(a, r, da * r), u, w, row == 0 ? c0 : c1); m.node(px(b, r, -da * r), py(b, r, -da * r), pz(b, r, -da * r), v, w, row == 0 ? c0 : c1); }
            m.net(KIT_FANDANCE, true, 2);
        }
        for (int i = 0; i <= n; i++) {
            float a = rib(i, n, open, spread), d = i % 2 == 0 ? -deep : deep, w = i == 0 || i == n ? 0.030f : 0.018f; boolean edge = i == 0 || i == n;
            m.point(px(a, 0.02f, 0), py(a, 0.02f, 0), pz(a, 0.02f, 0), w * 0.6f * r1, alpha(edge ? GOLD : PALE, 0.9f * on)); m.point(px(a, r1 * 1.05f, d * r1), py(a, r1 * 1.05f, d * r1), pz(a, r1 * 1.05f, d * r1), w * r1, alpha(GOLD, 0.95f * on)); m.ribbon(SOFT, false, 0, 0.5f);
        }
        for (int row = 0; row <= 1; row++) for (int i = 0; i <= n; i++) {        // the hem frays into wind
            float a = rib(i, n, open, spread) - 0.10f * row * open, r = r1 * (1 + row * (0.16f + 0.10f * sin(t * 0.7f + i * 1.7f + seed))), d = (i % 2 == 0 ? -deep : deep) * r1 + 0.05f * row * sin(t * 0.5f + i);
            m.node(px(a, r, d), py(a, r, d), pz(a, r, d), i * 0.45f, 0.5f * row - t * 0.06f, alpha(high, on * wide * (row == 0 ? 0.66f : 0.10f)));
        }
        m.net(FLAME, true, n + 1);
    }

    // ------------------------------------------------------------------ Air Magic's scarves (client.flow.AirFlow, which keeps them for itself) in these colours
    /** How thick a scarf of wind is along its length: thin behind, full before its head, round in front. */
    private static float thick(float f) { return (float) Math.sqrt(clamp(f * 1.02f)) * (float) Math.pow(clamp((1 - f) * 3.2f), 0.6f) * (0.35f + 0.65f * f) + 0.004f; }
    /** A scarf that flies from a point along d and rolls up at its end like a wave, towards s: a dark body with light running in it, about 28 faces. */
    private static void curl(MagicMesh m, float t, float x, float y, float z, float dx, float dy, float dz, float bx, float by, float bz, float l, float roll, float half, float on, boolean violet) {
        if (l < 0.05f || half < 0.01f || on < 0.04f) return;
        int n = Math.max(8, m.some(15, 8));
        for (int layer = 0; layer < 2; layer++) {
            float ang = 0, step = l / (n - 1) * 1.5f, u = 0, v = 0;
            for (int i = 0; i < n; i++) {
                float f = i / (n - 1f), w = half * (float) Math.pow(sin(PI * clamp(0.03f + f * 0.95f)), 0.8f) * (1 - 0.35f * f), s = step * (1.35f - 0.95f * f);
                m.point(x + dx * u + bx * v, y + dy * u + by * v, z + dz * u + bz * v, w, layer == 0 ? alpha(blend(violet ? PLUM : DEEP, violet ? VIOLET : TEAL, f), 0.80f * on * smooth(f * 4)) : alpha(violet ? LILAC : blend(PALE, TEAL, 0.35f), 0.60f * on * smooth(f * 3)));
                u += cos(ang) * s; v += sin(ang) * s; ang = roll * (float) Math.pow(f, 1.7f);
            }
            m.ribbon(layer == 0 ? SOFT : RIBBON, layer == 1, layer == 0 ? 0 : 1.2f, layer == 0 ? 0.5f : -t * 0.07f);
        }
    }

    /** Slides softly through values at moments: t0, v0, t1, v1 ... */
    private static float keys(float t, float t0, float a, float t1, float b) { return mix(a, b, smooth((t - t0) / (t1 - t0))); }

    /** A dab of dust or mist: soft, see-through. */
    private static void mist(MagicMesh m, float x, float y, float z, float half, float turn, int argb) { m.sprite(SMOKE, false, x, y + half * 0.5f, z, half * 1.5f, turn, alpha(blend(argb | 0xFF000000, TEAL, 0.35f), (argb >>> 24) / 255f * 0.95f)); m.sprite(SMOKE, true, x, y + half * 0.6f, z, half * 1.7f, -turn, alpha(0xFF79C9C2, (argb >>> 24) / 230f)); }

    // ------------------------------------------------------------------ a band of real silk: laid point by point, hollow across, painted
    private static final int MAX = 40;
    private static final float[] PX = new float[MAX], PY = new float[MAX], PZ = new float[MAX], QX = new float[MAX], QY = new float[MAX], QZ = new float[MAX], PA = new float[MAX];
    /** The next point of the band: its place, half its width as a direction, how much of it is there. */
    private static void lay(int i, float x, float y, float z, float wx, float wy, float wz, float on) { PX[i] = x; PY[i] = y; PZ[i] = z; QX[i] = wx; QY[i] = wy; QZ[i] = wz; PA[i] = on; }
    /** Draws n points of it with the rows v0..v1 of the colour sheet: 2 (n - 1) faces. Folds that look up are bright, folds that look down lie in shade. */
    private static void silk(MagicMesh m, int n, float v0, float v1, float repeat, float scroll, float hollow, int shade) {
        for (int i = 0; i < n; i++) {
            int a = Math.max(0, i - 1), b = Math.min(n - 1, i + 1); float tx = PX[b] - PX[a], ty = PY[b] - PY[a], tz = PZ[b] - PZ[a], x = ty * QZ[i] - tz * QY[i], y = tz * QX[i] - tx * QZ[i], z = tx * QY[i] - ty * QX[i], l = Math.max(1e-5f, len(x, y, z)), w = len(QX[i], QY[i], QZ[i]) * hollow / l; x *= w; y *= w; z *= w;
            float u = (scroll + repeat * i / (n - 1f)), lit = clamp(0.62f + 0.38f * Math.abs(y) / Math.max(1e-5f, Math.abs(w) * l) + 0.18f * sin(i * 0.9f));
            for (int k = -1; k <= 1; k++) m.node(PX[i] + QX[i] * k + x * (1 - k * k), PY[i] + QY[i] * k + y * (1 - k * k), PZ[i] + QZ[i] * k + z * (1 - k * k), u, (v0 + (v1 - v0) * (k + 1) / 2) / 256, alpha(blend(shade, LIT, k == 0 ? lit : lit * 0.86f), PA[i]));
        }
        m.net(KIT_FANDANCE, false, 3);
    }

    // ------------------------------------------------------------------ Opening Bow
    /** Where their right hand holds the fan, tick by tick (effects/dancer.py prints it): the fist, the way the leaf points, its side. */
    private static final float[] BOW = hands("/WcDywBS/I4BdwEfAWQDn/+M/WADwwCh/MABIgHZAAUDWf38/bEDwQE3/cgBsgK7/VQA4P1J/gwDxQFz/lkCbgKT/IP/YP5b/gwDxQFz/lkCbgKT/IP/YP5b/gwDxQFz/lkCbgKT/IP/YP5b/gwDxQFz/lkCbgKT/IP/YP5b/gwDxQFz/lkCbgKT/IP/YP5b/PcEuwA+/PQCTgDP/lr/BfyZ/X8FHAFk/nkBxAMi/HH/wv5o/5gFEQIwAtgAlAKd/VsAAQLg/+QFDgIdA0gAZgIV/en/8wNNAAkFGwIMA2sAiQHP/jD/5gN1AFMFNwHdA6EA1wEt/tb/0gO5AJIFTwGhA7MBJgCE/4f/yAPfAKoFWQGDA68BSQA3/9n/xwPmAKoFWQGDA68BSQA3/9n/xwPmAKoFWQGDA68BSQA3/9n/xwPmAKoFWQGDA68BSQA3/9n/xwPmAKoFWQGDA68BSQA3/9n/xwPmAKoFWQGDA68BSQA3/9n/xwPmAJcFTwGeA7kBFwB4/4z/4QPhAFoFNAHgA60AlQEv/sYANgO0/+kFBwIoAzf/7QI4/dkA1wMm/0kEzQJNAhr/YAM7/TkBuAIk/pcEjAIyAHP/LwPL/UkCqgDl/f0ESwHT/rn/dAOn/hcDZ//Y/ZgEFAFP/W0AEALw/0kDx/9M/W0D6wDO/MMAwAINAGgD0P9A/WUD0wBz/JIBRQFfASQDsv9w/WcDywBS/I4BdwEfAWQDn/+M/WcDywBS/I4BdwEfAWQDn/+M/WcDywBS/I4BdwEfAWQDn/+M");
    private static float[] hands(String s) { java.nio.ShortBuffer b = java.nio.ByteBuffer.wrap(java.util.Base64.getDecoder().decode(s)).asShortBuffer(); float[] a = new float[b.remaining()]; for (int i = 0; i < a.length; i++) a[i] = b.get(i) / 1000f; return a; }
    private static float held(float[] a, float t, int k) { int n = a.length / 9; float u = Math.max(0, Math.min(n - 1.001f, t)); int i = (int) u; return mix(a[i * 9 + k], a[i * 9 + 9 + k], u - i); }
    /** The fan sits in the fist of the table. */
    private static void grip(float[] a, float t) {
        float x = held(a, t, 3), y = held(a, t, 4), z = held(a, t, 5), l = Math.max(1e-4f, len(x, y, z)), r = 8.6f * K / l;
        hang(held(a, t, 0) + x * r, held(a, t, 1) + y * r, held(a, t, 2) + z * r, x, y, z, held(a, t, 6), held(a, t, 7), held(a, t, 8));
    }

    /** A place on the great leaf of the bow: f 0 its foot .. 1 its front, g -1 .. 1 across. Into ax ay az. */
    private static void leaf(float f, float g, boolean ridge, float amp, float back, float front, float wide, float go, float u, float t) {
        float r = mix(back, front, f) * (1 - 0.05f * g * g), a = wide * g + 0.04f * sin(t * 0.5f + f * 3); ax = sin(a) * r; az = cos(a) * r;
        ay = 0.35f + 0.85f * (1 - go) * (1 - f) + (0.25f + 1.45f * smooth(u / 5)) * (float) Math.pow(f, 1.8f) * (1 - 0.18f * g * g) + (ridge ? amp : -amp) * (0.35f + 0.65f * f) + 0.08f * sin(f * 7 - t * 0.9f + g * 2);
    }

    private static void bow(MagicMesh m, float t) {
        if (t >= 32) return;
        if (t >= 1 && t <= 28) {
            float open = 0.03f; for (int i = 0; i < 7; i++) open += 0.97f / 7 * smooth((t - 3.2f - 0.85f * i) / 0.8f);
            open = Math.max(open, 1 - smooth((t - 1) / 1.8f)); grip(BOW, t); iron(m, open, 1, 0, 0);
            for (int i = 0; i < 7; i++) {                                        // every rib that falls open lets one small gust go
                float u = (t - 3.4f - 0.85f * i) / 7; if (u <= 0 || u >= 1) continue;
                float at = 3.6f + 0.85f * i; grip(BOW, at); float a = rib(i + 1, 7, (i + 1) / 7f, 1.152f), x = px(a, 0.72f, 0), y = py(a, 0.72f, 0), z = pz(a, 0.72f, 0), dx = x - ox, dy = y - oy, dz = z - oz, l = len(dx, dy, dz); dx /= l; dy /= l; dz /= l;
                curl(m, t, x + dx * 0.5f * u, y + dy * 0.5f * u + 0.1f * u, z + dz * 0.5f * u, dx, dy + 0.15f, dz, sx, sy + 0.3f, sz, 0.45f + 1.15f * ease(u * 1.4f), 5f, 0.17f * sin(PI * clamp(u * 0.9f + 0.1f)), 1 - smooth((u - 0.45f) / 0.55f), i % 2 == 1);
            }
        }
        float u = t - 9.6f; if (u <= 0) return;
        float go = ease(u / 7.5f), front = 0.9f + 6.7f * go, back = 0.7f + 5.6f * smooth((u - 3.5f) / 9), wide = mix(0.26f, 0.92f, smooth(u / 6)), left = 1 - smooth((u - 8) / 9);
        if (left > 0.02f) {                                                      // the sheet: a great pleated leaf of wind that folds open as it goes, its front rising like a wave
            final int n = 20, rows = 5; float amp = 0.30f * (1 - 0.45f * smooth(u / 9));
            for (int j = 0; j <= rows; j++) for (int i = 0; i <= n; i++) {       // every fold has a light and a dark side
                float f = j / (float) rows, g = i / (n / 2f) - 1; boolean ridge = i % 2 == 0; leaf(f, g, ridge, amp, back, front, wide, go, u, t);
                m.node(ax, ay, az, 0.5f, 0.5f, alpha(blend(blend(DEEP, i < n / 2 ? VIOLET : TEAL, 0.20f + 0.65f * f), ridge ? WHITE : DEEP, ridge ? 0.18f : 0.45f), left * smooth(f * 3.2f + 0.05f) * smooth(u / 1.2f) * 0.84f));
            }
            m.net(SOFT, false, n + 1);
            for (int i = 0; i <= n; i += 2) {                                    // the ribs: light along every ridge
                for (int j = 0; j <= rows; j++) { float f = j / (float) rows; leaf(f, i / (n / 2f) - 1, true, amp, back, front, wide, go, u, t); m.point(ax, ay + 0.01f, az, (0.030f + 0.055f * f) * (0.45f + 0.55f * smooth(u / 5)) * (i == 0 || i == n ? 1.6f : 1), alpha(i == 0 || i == n || f > 0.75f ? GOLD : i < n / 2 ? LILAC : PALE, left * smooth(f * 3) * (0.42f + 0.30f * smooth(u / 5)))); }
                m.ribbon(RIBBON, true, 1.2f, -t * 0.10f + i * 0.17f);
            }
            for (int pass = 0; pass < 2; pass++) {                               // its hem: a gold cord, and wind that tears off it
                for (int i = 0; i <= n; i++) { leaf(1, i / (n / 2f) - 1, i % 2 == 0, amp, back, front, wide, go, u, t); if (pass == 0) m.point(ax, ay, az, 0.055f, alpha(GOLD, left)); else { float l = len(ax, 0, az), h = 0.35f + 0.5f * smooth(u / 7); m.node(ax, ay, az, i * 0.30f, 0, alpha(i < n / 2 ? VIOLET : TEAL, 0.75f * left)); PX[i] = ax + ax / l * h; PY[i] = ay + h * (0.75f + 0.25f * sin(i * 2.1f + t * 0.5f)); PZ[i] = az + az / l * h; } }
                if (pass == 0) m.ribbon(SOFT, false, 0, 0.5f); else { for (int i = 0; i <= n; i++) m.node(PX[i], PY[i], PZ[i], i * 0.30f, 0.7f, alpha(i < n / 2 ? LILAC : PALE, 0.10f * left)); m.net(FLAME, true, n + 1); }
            }
        }
        for (int i = 0, n = m.some(7, 4); i < n; i++) {                          // its front blows out into ragged ends of silk
            float v = (u - 3.5f - 0.5f * (i * 3 % 7)) / 14, g = i / (n - 1f) * 1.8f - 0.9f; if (v <= 0 || v >= 1) continue;
            float a = wide * g, r = 0.9f + 6.7f * ease((3.5f + v * 14) / 7.5f), l = (1.5f + 0.9f * rnd(i, 21)) * ease(v * 2.2f), on = 1 - smooth((v - 0.35f) / 0.6f); boolean vio = g < 0; int k = 12;
            for (int pass = 0; pass < 2; pass++) {
                for (int j = 0; j < k; j++) { float f = j / (k - 1f), q = r - 0.5f + l * f, b = a + 0.05f * sin(f * 5 - t * 0.6f + i) * f; m.point(sin(b) * q, 1.85f - 0.30f * g * g + 0.95f * l * f - 0.30f * l * f * f + 0.13f * sin(f * 6 - t * 0.7f + i * 1.9f) * smooth(f * 2), cos(b) * q, 0.34f * (1 - 0.88f * f) * (0.3f + 0.7f * smooth(f * 4)), alpha(pass == 0 ? blend(vio ? PLUM : DEEP, vio ? VIOLET : TEAL, 0.35f + 0.65f * f) : vio ? LILAC : PALE, on * smooth(f * 3) * (pass == 0 ? 0.9f : 0.6f))); }
                m.blade(pass == 0 ? SOFT : RIBBON, pass == 1, pass == 0 ? 0 : 0.8f, pass == 0 ? 0.5f : -t * 0.05f + i * 0.3f, cos(a), 0.45f * sin(i * 2.7f + t * 0.25f), -sin(a));
            }
        }
        for (int i = 0, n = m.some(9, 4); i < n; i++) { float g = i / (n - 1f) * 2 - 1, a = wide * g, r = front * (0.70f + 0.24f * rnd(i, 5)); mist(m, sin(a) * r, 0.30f + 0.03f * u, cos(a) * r, 0.45f + 0.045f * u, i * 1.7f + 0.04f * u, alpha(0xFFD9EEE9, 0.5f * span(u, 1.5f, 4, 8, 20))); }
    }

    // ------------------------------------------------------------------ Borrowed Fan
    /** The way of the flying fan, 0 the hand .. 1 the hand again: out on their right, one wide bend, home on their left. */
    private static float way(float q, int axis) {
        float a = q * TAU; if (axis == 1) return 1.32f + 0.16f * sin(a) + 0.12f * sin(PI * q); float z = 0.42f + 13.4f * (float) Math.pow(Math.max(0, sin(PI * q)), 0.86f), x = -0.52f - 1.25f * sin(a) * (0.55f + 0.45f * sin(PI * q)) - 0.35f * sin(PI * q) * cos(a); return axis == 0 ? x : z;
    }
    private static float flown(float t) { float k = clamp((t - 10) / 17.6f); return k < 0.5f ? 0.5f * (1 - (1 - 2 * k) * (1 - 2 * k) * 0.55f - 0.45f * (1 - 2 * k)) : 0.5f + 0.5f * (0.45f * (2 * k - 1) + 0.55f * (2 * k - 1) * (2 * k - 1)); }

    private static void borrowed(MagicMesh m, float t) {
        if (t >= 40) return;
        float q = flown(t), up = smooth((t - 1) / 1.8f);
        if (t >= 1 && t <= 28) {
            float spin = t < 10 ? 0.055f * t * t * (0.6f + 0.05f * t) : 0.055f * 110 + 1.55f * (t - 10), flat = t < 10 ? smooth((t - 8.2f) / 1.8f) : 1 - 0.85f * smooth((t - 26.6f) / 1.4f), big = 1 + 0.55f * smooth((t - 10) / 2.5f) * (1 - smooth((t - 24.5f) / 3));
            float hx = mix(-0.66f, -0.52f, up), hy = mix(1.35f, 2.22f, up), hz = mix(0.22f, 0.15f, up); if (t > 7) { float k = smooth((t - 7) / 1.6f); hx = mix(hx, -0.72f, k); hy = mix(hy, 1.80f, k); hz = mix(hz, -0.55f, k); } if (t > 8.6f) { float k = (t - 8.6f) / 1.4f; hx = mix(-0.72f, way(0, 0), k); hy = mix(1.80f, way(0, 1), k); hz = mix(-0.55f, way(0, 2), k); }
            boolean fly = t >= 10; float x = fly ? way(q, 0) : hx, y = fly ? way(q, 1) : hy, z = fly ? way(q, 2) : hz;
            // standing: the leaf up, turning about the finger. flying: the leaf goes round in its own plane, which leans into the bend
            float bank = fly ? 0.42f * sin(PI * q) : 0, cs = cos(spin), sn = sin(spin), fx = cs, fy = -bank * cs, fz = sn, gx = -sn, gy = bank * sn, gz = cs; float s0 = up * (1 - flat);
            hang(x, y, z, fx * flat + 0.10f * s0 * sin(t * 1.3f), fy * flat + s0 + (1 - up), fz * flat + 0.08f * s0 * cos(t * 1.1f), gx * flat + cs * (1 - flat), gy * flat, gz * flat + sn * (1 - flat)); home(1 - up, -0.89f, 1.32f, 0.24f, -0.70f, 0.70f, 0.14f, 0.56f, 0.66f, -0.49f); home(smooth((t - 25.6f) / 2.4f), -0.89f, 1.57f, -0.05f, -0.45f, 0.89f, 0.05f, 0.90f, 0.45f, 0); iron(m, 1, big, 0.10f * flat, 0);
            float edge = fly ? smooth((t - 10) / 1.5f) * (1 - smooth((t - 26) / 1.6f)) : 0;
            if (edge > 0) for (int k = 0; k < 2; k++) {                          // the thin round edge of wind: two scythes that chase each other
                int n = 12; float r = 0.80f * big + 0.12f;
                for (int pass = 0; pass < 2; pass++) {
                    for (int j = 0; j < n; j++) { float f = j / (n - 1f), a = -0.2f - PI * k - 2.3f * (1 - f), w = 0.30f * (float) Math.pow(sin(PI * clamp(f * 0.96f + 0.02f)), 0.8f) * (0.25f + 0.75f * f), rr = r + 0.16f * (1 - f) + (pass == 0 ? 0 : 0.10f * w), c = cos(a) * rr, d = sin(a) * rr; m.point(x + gx * c + fx * d, y + gy * c + fy * d, z + gz * c + fz * d, pass == 0 ? w : w * 0.75f, alpha(pass == 0 ? blend(DEEP, k == 0 ? TEAL : VIOLET, 0.5f + 0.5f * f) : k == 0 ? PALE : LILAC, edge * (pass == 0 ? 0.9f : 0.55f) * smooth(f * 3))); }
                    m.blade(pass == 0 ? SOFT : RIBBON, pass == 1, pass == 0 ? 0 : 1, pass == 0 ? 0.5f : 0, 0.25f * gx, 1, 0.25f * gz);
                }
            } else if (t < 10 && t > 3) for (int k = 0; k < 3; k++) {            // on the finger: two or three breaths of air go round with it
                float on = smooth((t - 3 - k) / 2.5f) * (1 - smooth((t - 8) / 1.6f)); if (on <= 0) continue; int n = 12; float r = 0.66f + 0.14f * k, h = y - 0.10f + 0.36f * k;
                for (int pass = 0; pass < 2; pass++) { for (int j = 0; j < n; j++) { float f = j / (n - 1f), a = -spin * 0.9f + k * 2.3f + 2.4f * (1 - f); m.point(x + cos(a) * r, h + 0.10f * f, z + sin(a) * r, 0.34f * thick(f), alpha(pass == 0 ? k == 1 ? VIOLET : SEA : k == 1 ? LILAC : PALE, on * (pass == 0 ? 0.9f : 0.8f) * smooth(f * 2))); } m.ribbon(pass == 0 ? SOFT : RIBBON, pass == 1, pass, pass == 0 ? 0.5f : -t * 0.05f); }
            }
        }
        float die = 1 - smooth((t - 28) / 10); if (t <= 10.2f || die <= 0) return;
        float tail = Math.max(0, t < 28 ? flown(t - 6.5f) : mix(flown(21.5f), 0.97f, smooth((t - 28) / 9)));
        int n = Math.max(14, m.some(26, 14));                                    // one wide veil of wind behind it, that turns over as it goes, thins out and frays
        for (int pass = 0; pass < 2; pass++) {
            for (int j = 0; j < n; j++) for (int k = 0; k <= 4; k++) {
                float f = j / (n - 1f), g = mix(tail, q, f), old = 1 - f, e = k / 2f - 1, turn = 0.9f * sin(g * 19 + 0.6f) + 0.25f * sin(t * 0.3f + g * 11), w = (0.30f + 0.62f * (float) Math.sqrt(old)) * smooth(f * 4 + 0.12f) * smooth((1 - f) * 5 + 0.22f) * (1 + 0.18f * sin(j * 1.9f + k * 2.3f) * old), fold = 0.15f * sin(k * 2.2f + g * 34 - t * 0.35f) * (0.4f + old);
                float x = way(g, 0) + e * w * cos(turn), y = way(g, 1) + e * w * sin(turn) + fold + 0.10f * sin(g * 23 + t * 0.2f) * old, z = way(g, 2) + 0.25f * e * w * sin(g * 9);
                int c = pass == 0 ? blend(blend(e < 0 ? PLUM : DEEP, e < 0 ? VIOLET : TEAL, 0.30f + 0.60f * f), fold > 0 ? WHITE : DEEP, fold > 0 ? 0.16f : 0.30f) : k == 0 || k == 4 ? GOLD : e < 0 ? LILAC : PALE;
                m.node(x, y, z, pass == 0 ? 0.5f : g * 7 - t * 0.05f, pass == 0 ? 0.5f : 0.12f + 0.19f * k, alpha(c, die * smooth(f * 2.4f) * (pass == 0 ? 0.80f : 0.55f)));
            }
            m.net(pass == 0 ? SOFT : SILK, pass == 1, 5);
        }
        float c = (t - 27.6f) / 10; if (c > 0 && c < 1) for (int i = 0; i < 4; i++) { float a = i * 1.57f + 0.5f; curl(m, t, -0.92f + 0.25f * cos(a), 1.75f + 0.25f * sin(a), 0.05f, cos(a), sin(a), 0.25f, -sin(a), cos(a), 0.2f, 1.2f * ease(c * 1.5f), 4.6f, 0.12f * smooth(c * 6), 1 - smooth((c - 0.3f) / 0.6f), i % 2 == 1); }
    }

    // ------------------------------------------------------------------ Peacock's Eyes
    private static final float[] FOES = {-4, 10.5f, 0, 12, 4, 10, 1.6f, 7.5f};
    private static final int[] SEAT = {4, 2, 6, 3};                              // the feathers whose eyes come loose, nearest to the middle first
    private static int count(MagicMesh m) { return m.places < 0 ? 4 : Math.min(4, m.places); }
    private static float foe(MagicMesh m, int i, int axis) { return m.places < 0 ? axis == 1 ? 0 : FOES[i * 2 + axis / 2] : m.place[i * 3 + axis]; }
    private static float ax, ay, az, bx, by, bz, kx, ky, kz;
    /** The place on feather i at the height f of its length: a, its side: b, out of its picture towards the foes: k. */
    private static void plume(int i, float t, float grow, float fall, float f) {
        float g = (i - 4) / 4f, shake = 0.030f * sin(t * 2.7f + i * 1.9f) * smooth((t - 6.5f) / 1.5f) * (1 - smooth((t - 10) / 3)), a = g * 1.34f * smooth(grow * 1.15f) + shake * (1 - Math.abs(g) * 0.3f), l = (4.55f - 0.85f * g * g) * grow, tip = -0.42f - 1.55f * fall - 0.22f * grow * f * 1.6f + 0.05f * sin(t * 0.35f + i), c = cos(tip * (0.4f + 0.6f * f)), d = sin(tip * (0.4f + 0.6f * f)), r = 0.25f + l * f;
        ax = sin(a) * r; ay = 0.95f + cos(a) * r * c; az = -0.42f + r * d * (0.35f + 0.65f * cos(a)) - 0.012f * Math.abs(i - 4); bx = cos(a); by = -sin(a) * c; bz = -sin(a) * d * 0.65f; kx = -sin(a) * d * 0.4f; ky = -d; kz = c;
        float s = len(bx, by, bz); bx /= s; by /= s; bz /= s;
    }
    private static final float[] SEE = new float[10];
    /** An eye of the tail, painted firm on the sheet: gold rim, turquoise, a violet heart, one spark. b its side, a its up. */
    private static void eye(MagicMesh m, float x, float y, float z, float half, float bx, float by, float bz, float ax, float ay, float az, float on) {
        if (on <= 0.03f || half < 0.02f) return;
        m.sprite(SOFT, false, x, y, z, half * 1.5f, 0, alpha(DEEP, 0.6f * on));
        for (int k = 0; k < 8; k++) { int c = k % 4; float u = c == 0 ? -1 : c == 1 ? -0.42f : c == 2 ? 0.42f : 1, v = (c == 1 || c == 2 ? 1 : 0.42f) * (k < 4 ? 1 : -1); m.node(x + (bx * u + ax * v) * half, y + (by * u + ay * v) * half, z + (bz * u + az * v) * half, (232 + 23.6f * u) / 256, (232 - 23.6f * v) / 256, alpha(LIT, on)); }
        m.net(KIT_FANDANCE, false, 4); m.sprite(SOFT, true, x, y, z, half * 1.3f, 0, alpha(GOLD, 0.28f * on));
    }

    private static void peacock(MagicMesh m, float t) {
        if (t >= 44) return;
        int foes = count(m); float fall = smooth((t - 27) / 12), left = 1 - smooth((t - 30) / 12);
        for (int k = 0; k < 9; k++) {
            int i = 4 + (k % 2 == 0 ? k / 2 : -(k + 1) / 2); float grow = ease((t - 0.8f - 0.62f * k) / 4.2f); if (grow <= 0.02f || left <= 0.02f) continue;
            boolean vio = i % 2 == 1; int own = -1; for (int j = 0; j < foes; j++) if (SEAT[j] == i) own = j;
            for (int row = 0; row <= 6; row++) {                                 // the blade of the feather: dark, see-through, hollow like a leaf
                float f = row / 6f, w = 0.10f + 0.52f * (float) Math.pow(sin(PI * clamp(0.04f + 0.80f * (float) Math.pow(f, 1.5f))), 1.3f) * (0.4f + 0.6f * grow); if (row == 6) w *= 0.45f; plume(i, t, grow, fall, f * 1.04f); int c = blend(blend(DEEP, vio ? VIOLET : SEA, f), vio ? PLUM : DEEP, 0.25f);
                for (int s = -1; s <= 1; s++) m.node(ax + bx * w * s + kx * 0.16f * w * s * s, ay + by * w * s + ky * 0.16f * w * s * s, az + bz * w * s + kz * 0.16f * w * s * s, 0.5f, 0.5f, alpha(s == 0 ? c : blend(c, vio ? LILAC : TEAL, 0.35f), left * (0.35f + 0.50f * f) * (row == 0 ? 0.6f : 1)));
            }
            m.net(SOFT, false, 3);
            for (int row = 0; row <= 4; row++) { float f = row / 4f; plume(i, t, grow, fall, f * 1.06f); float w = 0.66f * (0.55f + 0.45f * grow) * (0.62f + 0.38f * f), run = left * (0.62f + 0.16f * sin(t * 0.5f - f * 4 + i)); for (int s = -1; s <= 1; s++) m.node(ax + bx * w * s + kx * (0.03f + 0.10f * s * s), ay + by * w * s + ky * (0.03f + 0.10f * s * s), az + bz * w * s + kz * (0.03f + 0.10f * s * s), (224 + 23.5f * s) / 256, (191.5f - 79 * f) / 256, alpha(f > 0.6f ? blend(vio ? LILAC : PALE, GOLD, 0.45f) : vio ? LILAC : PALE, run)); }
            m.net(KIT_FANDANCE, true, 3);
            float born = smooth((t - 3.6f - 0.62f * k) / 2.2f), away = own >= 0 ? smooth((t - 9.4f - 0.3f * own) / 0.8f) : 0; plume(i, t, grow, fall, 0.80f);
            float wide = 0.30f * (1 + 0.10f * sin(t * 1.4f + i)) * (1 + 0.25f * span(t, 7.5f, 9, 9.6f, 11));
            float x = ax + kx * 0.10f, y = ay + ky * 0.10f, z = az + kz * 0.10f, ex = bx, ey = by, ez = bz; if (away < 1) eye(m, x, y, z, wide * born, ex, ey, ez, ky * ez - kz * ey, kz * ex - kx * ez, kx * ey - ky * ex, left * (1 - away));
        }
        for (int j = 0; j < foes; j++) {                                         // the eyes that come loose
            float from = 9.4f + 0.3f * j, q = (t - from) / (14 - from), x1 = foe(m, j, 0), y1 = foe(m, j, 1) + 1.05f, z1 = foe(m, j, 2); boolean vio = j % 2 == 1;
            plume(SEAT[j], from, 1, 0, 0.80f); float x0 = ax + kx * 0.1f, y0 = ay + ky * 0.1f, z0 = az + kz * 0.1f, bend = (j % 2 == 0 ? 1 : -1) * 0.9f;
            if (q > 0 && t < 18) {
                int n = 12; float head = Math.min(1, q * q * 0.6f + 0.4f * q), lag = 0.42f * clamp(q * 3), dim = 1 - smooth((t - 14) / 4);
                for (int pass = 0; pass < 2; pass++) {
                    for (int i = 0; i < n; i++) { float f = i / (n - 1f), g = Math.max(0, mix(head - lag, Math.min(1, head), f)), h = 4 * g * (1 - g); if (t > 14) g = mix(g, 1, smooth((t - 14) / 4)); m.point(mix(x0, x1, g) + bend * h, mix(y0, y1, g) + 0.8f * h + 0.05f * sin(f * 9 - t), mix(z0, z1, g), (pass == 0 ? 0.26f : 0.20f) * thick(f), alpha(pass == 0 ? blend(vio ? PLUM : DEEP, vio ? VIOLET : TEAL, f) : f > 0.7f ? GOLD : vio ? LILAC : PALE, dim * smooth(f * 2.5f) * (pass == 0 ? 0.9f : 0.85f))); }
                    m.ribbon(pass == 0 ? SOFT : RIBBON, pass == 1, pass, pass == 0 ? 0.5f : -t * 0.1f);
                }
                if (q < 1) { float h = 4 * head * (1 - head); float x = mix(x0, x1, head) + bend * h, y = mix(y0, y1, head) + 0.8f * h, z = mix(z0, z1, head); m.facing(x, y, z, SEE); eye(m, x, y, z, 0.34f, SEE[3], SEE[4], SEE[5], SEE[6], SEE[7], SEE[8], 1); }
            }
            float u = (t - 14) / 13; if (u <= 0 || u >= 1) continue; float wink = span(t, 13.9f, 15.2f, 17, 21); if (wink > 0.03f) { m.facing(x1, y1 + 0.2f, z1, SEE); eye(m, x1, y1, z1, 0.40f + 0.32f * ease(u * 3), SEE[3], SEE[4], SEE[5], SEE[6], SEE[7], SEE[8], wink * 0.9f); }             // each bursts in one small gust
            for (int i = 0, n = m.some(4, 3); i < n; i++) { float a = i * TAU / n + j, c = cos(a), d = sin(a); curl(m, t, x1 + c * 0.35f, y1 - 0.5f + 0.25f * (i % 2), z1 + d * 0.35f, c * 0.8f - d * 0.5f, 0.55f, d * 0.8f + c * 0.5f, -d * 0.7f - c * 0.4f, 0.5f, c * 0.7f - d * 0.4f, 1.15f * ease(u * 1.8f), 2.6f, 0.17f * smooth(u * 9), 1 - smooth((u - 0.18f) / 0.45f), (i + j) % 2 == 1); }
            float flash = span(t, 13.9f, 14.4f, 14.8f, 18); if (flash > 0.02f) { m.light(x1, y1, z1, 0.9f * flash, vio ? VIOLET : TEAL, 0.7f * flash); m.sprite(SPARK, true, x1, y1, z1, 0.95f * flash, 0.4f + j, alpha(GOLD, flash)); }
            for (int i = 0; i < 3; i++) mist(m, x1 + (0.5f + u) * cos(i * 2.1f + j), 0.35f + 0.5f * u, z1 + (0.5f + u) * sin(i * 2.1f + j), 0.45f + 0.5f * u, i + u, alpha(0xFFD9EEE9, 0.5f * span(u, 0, 0.15f, 0.4f, 1)));
        }
    }

    // ------------------------------------------------------------------ Sash Draw
    private static final float[] CX = new float[9], CY = new float[9], CZ = new float[9];
    private static float spline(float[] c, int n, float f) { float p = clamp(f) * (n - 1); int i = Math.min(n - 2, (int) p); float u = p - i, a = c[Math.max(0, i - 1)], b = c[i], d = c[i + 1], e = c[Math.min(n - 1, i + 2)]; return 0.5f * (2 * b + (d - a) * u + (2 * a - 5 * b + 4 * d - e) * u * u + (3 * b - a - 3 * d + e) * u * u * u); }
    private static void bend(int i, float x, float y, float z) { CX[i] = x; CY[i] = y; CZ[i] = z; }

    private static void sashes(MagicMesh m, float t) {
        if (t < 1 || t >= 41) return;
        float ez = m.eye(2), ey = m.eye(1); m.hold(8); float dz = ez - m.eye(2), dy = ey - m.eye(1);       // the far end hangs at the foes; the near end is taken back by the same way, so the bands stretch evenly
        float wake = smooth((t - 1) / 6), out = ease((t - 8) / 3.6f), tie = smooth((t - 11) / 2.2f), pull = smooth((t - 14) / 12), slip = smooth((t - 27.5f) / 6), home = smooth((t - 32) / 8.5f), z1 = mix(8 + dz, 2.7f, pull), y1 = mix(dy, 0, pull) + 1.05f;
        for (int k = 0; k < 2; k++) {
            float s = k == 0 ? -1 : 1, r = mix(0.95f, 0.62f, smooth((t - 12.2f) / 3)) * (1 - slip) + 1.35f * slip, hand = smooth((t - 5) / 4) * (1 - home), beat = 0.5f * (1 - out); int n = 30;
            // asleep and waking: they lie back from the hips, then rise beside them like two snakes and sway
            float w0 = s * (0.30f + 0.55f * wake), sway = 0.32f * sin(t * 0.75f + k * 1.9f) * wake;
            bend(0, s * 0.20f, 0.86f, -0.16f);
            bend(1, mix(s * 0.52f, s * 0.80f, hand), mix(0.80f - 0.02f * wake, 1.30f, hand * out), mix(-0.45f, 0.32f, hand * out));
            float sx0 = mix(s * 0.50f, w0 + sway * 0.4f, wake), sx1 = mix(s * 0.65f, w0 - sway, wake), sx2 = mix(s * 0.72f, w0 + sway * 1.1f, wake), sx3 = mix(s * 0.80f, w0 + sway * 0.6f + s * 0.05f, wake);
            float g = slip * 0.9f, sag = 0.45f * sin(PI * clamp((t - 9) / 5)) - 0.30f * pull * (1 - slip) + 0.25f * sin(t * 0.6f + k) * slip;
            bend(2, mix(sx0, mix(s * 0.95f, -s * 0.2f, tie * 0.4f) + s * 0.6f * g, out), mix(mix(0.72f, 1.35f, wake), 1.28f + sag, out), mix(mix(-0.75f, -0.35f, wake), mix(0.4f, z1, 0.40f), out));
            bend(3, mix(sx1, s * r * 1.10f, out), mix(mix(0.62f, 1.95f, wake), y1 + 0.10f, out), mix(mix(-1.05f, -0.15f, wake), z1 - 0.35f, out));
            bend(4, mix(sx2, mix(s * r, s * r * 0.55f, tie), out), mix(mix(0.50f, 2.45f, wake), y1 + 0.10f * s, out), mix(mix(-1.30f, 0.15f, wake), z1 + 0.80f * r, out));
            bend(5, mix(sx3, mix(s * 0.2f, -s * r * 0.95f, tie), out), mix(mix(0.36f, 2.70f, wake), y1 + 0.16f * s, out), mix(mix(-1.52f, 0.55f, wake), z1 + 0.62f * r, out));
            bend(6, mix(CX[5], -s * r * 0.75f, tie), mix(CY[5], y1 + 0.03f, tie), mix(CZ[5] + 0.12f, z1 - 0.62f * r, tie));
            bend(7, mix(CX[6], mix(-s * 0.02f, -s * 0.9f, slip), tie), mix(CY[6], y1 - 0.02f + 0.3f * slip, tie), mix(CZ[6] + 0.05f, z1 - 0.95f * r, tie));
            bend(8, mix(CX[7], mix(s * 0.55f, -s * 1.5f, slip), tie), mix(CY[7] - 0.02f, y1 - 0.62f + 0.5f * slip + 0.10f * sin(t * 0.8f + k), tie), mix(CZ[7] + 0.05f, z1 - 1.20f * r, tie));
            float shrink = 1 - 0.80f * home, on = 1;
            for (int i = 0; i < n; i++) {
                float f = i / (n - 1f) * shrink, x = spline(CX, 9, f), y = spline(CY, 9, f), z = spline(CZ, 9, f) - dz, live = (0.10f + 0.10f * slip) * sin(f * 15 - t * 0.9f + k * 2) * clamp(f * 4) * (1 - 0.6f * pull * (1 - slip)), wide = (0.085f + 0.145f * smooth(f * 5)) * (f > 0.985f ? 0.72f : 1) * (1 - 0.45f * home), roll = 0.55f * sin(f * 7 - t * 0.45f + k) * (1 - 0.5f * out) + 0.35f;
                x += live * 0.5f; y += live; y -= dy * 0; lay(i, x, y - mix(0, dy, 0), z, wide * sin(roll) * 0.8f, wide * cos(roll), wide * sin(roll) * 0.45f, on);
            }
            for (int i = 0; i < n; i++) PY[i] -= dy;
            silk(m, n, k == 0 ? 0.6f : 32.6f, k == 0 ? 31.4f : 63.4f, 1.15f + 1.1f * out, 0, 0.45f, k == 0 ? 0xFF2A1450 : 0xFF083844);
            float glow = span(t, 2, 6, 24, 36);                                  // the wind that carries them
            for (int pass = 0; pass < 2; pass++) { for (int i = 0; i < n; i++) { float f = i / (n - 1f), a = f * 9 - t * 0.7f + pass * 3.1f + k; m.point(PX[i] + 0.20f * cos(a) * smooth(f * 4), PY[i] + 0.24f * sin(a) * smooth(f * 4), PZ[i], 0.10f * smooth(f * 6) * (1 - 0.5f * f) + 0.012f, alpha(k == 0 ? LILAC : PALE, glow * (0.35f + 0.35f * sin(f * 11 - t * 0.8f + pass)))); } m.ribbon(STREAK, true, 2, -t * 0.13f + pass * 0.4f); }
        }
        float knot = smooth((t - 12.4f) / 1.2f) * (1 - smooth((t - 27) / 3));
        if (knot > 0.02f) for (int k = 0; k < 2; k++) {                          // the knot: two loops, drawn tight
            float s = k == 0 ? -1 : 1, z0 = z1 - 0.62f - dz, y0 = y1 - dy; int n = 9; for (int i = 0; i < n; i++) { float a = -PI + TAU * i / (n - 1f), l = 0.36f * knot; lay(i, s * l * (1 + cos(a)) * 0.95f, y0 + 0.20f * knot * sin(a) + 0.10f * knot * (1 + cos(a)), z0 - 0.12f - 0.05f * sin(a), 0, 0.02f, 0.115f * knot, 1); } silk(m, n, k == 0 ? 0.6f : 32.6f, k == 0 ? 31.4f : 63.4f, 0.5f, 0.1f, 0.2f, k == 0 ? 0xFF2A1450 : 0xFF083844);
        }
        float flash = span(t, 12.7f, 13.2f, 13.8f, 17); if (flash > 0.02f) { m.light(0, y1 - dy, z1 - 0.7f - dz, 0.9f * flash, TEAL, 0.6f * flash); m.sprite(SPARK, true, 0, y1 - dy, z1 - 0.8f - dz, 0.9f * flash, 0.4f, alpha(GOLD, flash)); }
        for (int i = 0, n = m.some(8, 4); i < n; i++) { float u = (t - 15 - 1.4f * i) / 9; if (u <= 0 || u >= 1) continue; float zz = mix(8 + dz, 2.7f, smooth((1 + 1.4f * i) / 12)); mist(m, 0.7f * sin(i * 2.2f), 0.22f + 0.35f * u + mix(dy, 0, clamp((zz - 2.7f) / 5)) * 0 , zz + 0.4f - dz, 0.35f + 0.45f * u, i + u, alpha(0xFFD9EEE9, 0.6f * span(u, 0, 0.2f, 0.4f, 1))); }
        m.hold(-1);
    }

    // ------------------------------------------------------------------ Behind the Fan
    private static void screen(MagicMesh m, float t) {
        if (t < 3 || t >= 46) return;
        float open = smooth((t - 5) / 5.5f) * (1 - (float) Math.pow(clamp((t - 36) / 2.6f), 2)), gone = Math.max(1 - smooth((t - 3) / 2.6f), smooth((t - 39) / 2.5f)), there = 1 - gone, step = 0.5672f * open + 0.02f, r = 1.78f, c0 = cos(step), d = (float) Math.sqrt(Math.max(0, (1 - 2 * r * r * (1 - c0)) / (2 * (1 + c0)))), start = -2.5f * 0.5672f - 0.05f + 2.5f * 0.5672f * 0;
        if (gone < 1) for (int i = 0; i < 5; i++) {
            float a = start + (step) * i, b = a + step, ra = r + (i % 2 == 0 ? d : -d), rb = r + (i % 2 == 0 ? -d : d), x0 = -sin(a) * ra, z0 = cos(a) * ra, x1 = -sin(b) * rb, z1 = cos(b) * rb, dx = x1 - x0, dz = z1 - z0, l = Math.max(1e-4f, len(dx, 0, dz)); dx /= l; dz /= l; float bob = 0.04f + 0.03f * sin(t * 0.22f + i * 1.3f) * open;
            Props.thing(m, KIT_FANDANCE, FandanceModels.FRAME, x0, bob, z0, 0, 1, 0, dx, 0, dz, 1, -9, 9, 1, 0.25f * gone, PALE, gone); if (i == 4) Props.thing(m, KIT_FANDANCE, FandanceModels.POST, x1 - dx * 0.05f, bob, z1 - dz * 0.05f, 0, 1, 0, dx, 0, dz, 1, -9, 9, 1, 0.25f * gone, PALE, gone);
            float show = there * smooth((open - 0.12f - 0.12f * i) / 0.3f), px = -dz, pz = dx; if (show <= 0.02f) continue;      // the leaf between the posts: a cloth of wind with clouds and cranes drawn on it
            for (int row = 0; row <= 4; row++) for (int k = 0; k <= 3; k++) { float u = 0.09f + 0.87f * k / 3f, v = 0.20f + 1.88f * row / 4f, belly = 0.13f * sin(PI * k / 3f) * sin(PI * row / 4f) * (0.8f + 0.5f * sin(t * 0.33f + i + row * 0.8f)); m.node(x0 + dx * u + px * belly, bob + v, z0 + dz * u + pz * belly, 0.5f, 0.5f, alpha(blend(blend(i % 2 == 0 ? DEEP : PLUM, i % 2 == 0 ? SEA : VIOLET, row / 4f), WHITE, k == 1 ? 0.10f : 0), show * (0.74f - 0.10f * row / 4f))); }
            m.net(SOFT, false, 4);
            for (int row = 0; row <= 4; row++) for (int k = 0; k <= 3; k++) { float u = 0.09f + 0.87f * k / 3f, v = 0.20f + 1.88f * row / 4f, belly = 0.13f * sin(PI * k / 3f) * sin(PI * row / 4f) * (0.8f + 0.5f * sin(t * 0.33f + i + row * 0.8f)), lit = 0.50f + 0.24f * (float) Math.pow(clamp(sin(t * 0.42f - i * 0.8f - row * 0.35f)), 3); m.node(x0 + dx * u + px * belly, bob + v, z0 + dz * u + pz * belly, (40 * i + 0.5f + 39 * k / 3f) / 256, (191.5f - 79 * row / 4f) / 256, alpha(row >= 3 ? GOLD : i % 2 == 0 ? PALE : LILAC, show * lit)); }
            m.net(KIT_FANDANCE, true, 4);
        }
        float wind = there * span(t, 6, 11, 34, 38);                             // wind that goes along the foot of the screen, and over its top
        if (wind > 0.02f) for (int k = 0; k < 4; k++) {
            int n = 14; float h = k < 2 ? 0.16f + 0.16f * k : 2.35f + 0.18f * (k - 2), q = 2.05f + 0.16f * k, head = -1.5f + 3.0f * frac(t * 0.035f + k * 0.29f);
            for (int pass = 0; pass < 2; pass++) { for (int j = 0; j < n; j++) { float f = j / (n - 1f), a = head - 1.35f * (1 - f), fade = smooth((1.7f - Math.abs(a)) / 0.5f); m.point(sin(a) * q, h + 0.08f * sin(a * 5 + t * 0.3f + k), cos(a) * q, 0.20f * sin(PI * (0.04f + 0.92f * f)) * (pass == 0 ? 1.15f : 0.6f), alpha(pass == 0 ? k % 2 == 0 ? SEA : VIOLET : k % 2 == 0 ? PALE : LILAC, wind * fade * (pass == 0 ? 0.65f : 0.7f) * smooth(f * 3))); } m.ribbon(SOFT, pass == 1, 0, 0.5f); }
        }
        float u = (t - 38.4f) / 7; if (u <= 0 || u >= 1) return;                 // snapped shut: one clap of air
        float a = start + 0.05f, x = -sin(a) * r, z = cos(a) * r, flash = span(t, 38.3f, 38.8f, 39.2f, 42); m.sprite(SPARK, true, x, 1.3f, z, 0.9f * flash, 0.3f, alpha(GOLD, flash));
        for (int i = 0; i < 5; i++) { float g = i * TAU / 5 + 0.4f; curl(m, t, x + 0.15f * cos(g), 1.25f + 0.55f * sin(g), z + 0.15f * cos(g), 0.8f * cos(g), 0.8f * sin(g), 0.5f * cos(g + 1), -0.8f * sin(g), 0.8f * cos(g), 0.3f, 1.25f * ease(u * 1.6f), 2.2f, 0.15f * smooth(u * 7), 1 - smooth((u - 0.2f) / 0.6f), i % 2 == 1); }
    }

    // ------------------------------------------------------------------ Turn on One Foot
    /** How far they have glided after t ticks: the picture goes with them, so what they leave behind goes back. */
    private static float gone(float t) { float k = clamp((t - 4.4f) / 12.6f); return 9.5f * (0.35f * k + 0.65f * (1 - (1 - k) * (1 - k))); }

    private static void glide(MagicMesh m, float t) {
        if (t >= 30) return;
        float ran = gone(t), end = Math.min(t, 17.5f);
        float line = smooth((t - 0.6f) / 3), dry = 1 - smooth((t - 9) / 8);      // the short line the toe draws
        if (line > 0.02f && dry > 0.02f) for (int pass = 0; pass < 2; pass++) { int n = 12; for (int j = 0; j < n; j++) { float f = j / (n - 1f) * line, a = -1.15f + 2.3f * f; m.point(-0.15f + 0.85f * sin(a), pass == 0 ? 0.02f : 0.035f, 0.95f * cos(a) - ran, (pass == 0 ? 0.13f : 0.075f) * (0.35f + 0.65f * sin(PI * clamp(0.06f + 0.9f * j / (n - 1f)))), alpha(pass == 0 ? DEEP : f > 0.75f * line ? GOLD : PALE, dry * (pass == 0 ? 0.8f : 0.95f))); } m.blade(pass == 0 ? SOFT : STREAK, pass == 1, pass, pass == 0 ? 0.5f : 0, 0.3f, 0, 1); }
        if (t > 0.6f && t < 5) { float a = -1.15f + 2.3f * line, on = span(t, 0.6f, 1.2f, 3.4f, 5); m.light(-0.15f + 0.85f * sin(a), 0.07f, 0.95f * cos(a) - ran, 0.28f * on, GOLD, on); }
        float u = t - 4; if (u <= 0) return;
        float rest = smooth((t - 17) / 7), burn = smooth((t - 20) / 9); int n = Math.max(20, m.some(34, 20));
        for (int i = 0; i < n; i++) {                                            // one brush stroke of silk along the whole way: round them once, over them, and down
            float f = i / (n - 1f), at = mix(4, end, f), k = (at - 4) / 13.5f, a = -0.5f + 5.2f * k, r = 0.80f + 0.30f * sin(PI * k), x = r * sin(a) * -1, z = r * cos(a) * 0.62f + gone(at) - ran - 0.35f, y = 0.35f + 1.55f * sin(PI * clamp(k * 0.92f + 0.04f)) + 0.16f * sin(k * 17 - t * 0.35f), lie = rest * (1 - 0.25f * k), w = 0.52f * smooth(f * 6 + 0.12f) * smooth((1 - f) * 7 + 0.25f) * smooth(u / 2) * (1 - 0.35f * burn);
            y = mix(y, 0.10f + 0.07f * (1 + sin(k * 21)), lie); float tilt = mix(0.45f + 0.22f * sin(k * 5.2f + 0.6f) + 0.10f * sin(t * 0.3f + k * 6), 1.50f, lie), ty = cos(tilt), tr = sin(tilt);
            lay(i, x, y, z, -sin(a) * tr * w, ty * w, cos(a) * tr * w, clamp((1 - burn) * 1.9f - 0.9f * (1 - f)));
        }
        silk(m, n, 64.6f, 111.4f, 1.0f, 0, 0.30f * (1 - rest * 0.7f), 0xFF0C2C3C);
        float glow = span(t, 5, 8, 18, 27);
        for (int k = 0; k < 2; k++) { float e = k % 2 == 0 ? 1.04f : -1.04f, off = 1; for (int i = 0; i < n; i++) { float f = i / (n - 1f), wob = k < 2 ? 0 : 0.12f * sin(f * 14 - t * 0.6f + k); m.point(PX[i] + QX[i] * e * off, PY[i] + QY[i] * e * off + wob, PZ[i] + QZ[i] * e * off, (k < 2 ? 0.085f : 0.13f) * smooth(f * 6) * smooth((1 - f) * 8 + 0.1f) + 0.008f, alpha(k == 0 ? GOLD : k == 1 ? AMBER : k == 2 ? PALE : LILAC, glow * (k < 2 ? 0.7f : 0.55f) * smooth(f * 3))); } m.ribbon(RIBBON, true, 2.4f, -t * 0.09f + k * 0.3f); }
        for (int i = 0, q = m.some(8, 4); i < q; i++) { float at = 5 + 1.5f * i, v = (t - at) / 11; if (v > 0 && v < 1) mist(m, 0.35f * sin(i * 2.3f), 0.16f + 0.3f * v, gone(at) - ran - 0.2f, 0.26f + 0.4f * v, i + v, alpha(0xFFD9EEE9, 0.6f * span(v, 0, 0.15f, 0.4f, 1))); }
    }

    // ------------------------------------------------------------------ Nine-Fan Waltz
    private static final float CLAP = 26;
    /** The rivets of the two iron fans as they leave the hands and come back: right, left. */
    private static final float HX = 0.63f, HY = 2.00f, HZ = 0.07f, BX = 0.71f, BY = 1.79f, BZ = 0.25f;

    private static void waltz(MagicMesh m, float t) {
        if (t >= 78) return;
        m.sigil(SIGN_FANDANCE, 0, 0.06f, 0, 0, 1, 0, 3.4f, 0.10f * smooth((t - 12) / 14), 0.05f, clamp(t / 13), clamp((t - 27) / 10), TEAL, GOLD);
        float beat = t < CLAP ? smooth((t - 9) / 16.5f) : 1, wheel = 5.9f * (0.35f * clamp((t - 9) / 16.5f) + 0.65f * beat);
        for (int k = 0; k < 9; k++) {
            boolean iron = k == 0 || k == 5; int w = k < 5 ? k - 1 : k - 2; float born = iron ? 8 : 2.5f + 1.45f * w, g = TAU * k / 9 + 0.35f + wheel, pair = k % 2 == 0 ? 1 : -1;
            if (t < born || iron && t > 28) continue;
            float r = t < 13 ? 2.6f : t < 17 ? keys(t, 13, 2.6f, 17, 1.8f) : t < 21.5f ? keys(t, 17, 1.8f, 21.5f, 3.5f) : keys(t, 21.5f, 3.5f, 25.8f, 0.95f), sway = clamp((t - 11) / 4) * (1 - smooth((t - 22.5f) / 3));
            r += 0.55f * pair * sin(wheel * 1.5f) * sway; g += 0.16f * pair * sin(wheel * 2 + 0.6f) * sway;
            float y = 0.80f + 0.42f * sin(wheel * 2 + k * 2.1f) * sway + 0.5f * smooth((t - 23) / 3), c = cos(g), d = sin(g), face = pair * 2.2f * wheel * sway * 0.9f + 0.5f * pair * sway, lean = 0.55f * (1 - 0.6f * smooth((t - 23) / 3));
            float out = 0;
            if (t >= CLAP && !iron) {                                            // the clap blows them out; far off they open once more, bow with the dancer and go
                float fly = ease((t - CLAP) / 11); r = mix(0.95f, 5.7f, fly); y = mix(1.12f, 0.12f, smooth((t - CLAP) / 13)); face = 0; g += 0.5f * fly; c = cos(g); d = sin(g); lean = mix(0.22f, 0.18f, fly) - 0.62f * smooth((t - 45) / 6) * (1 - smooth((t - 56) / 7)); out = clamp((t - 58 - 1.1f * w) / 9);
            }
            float tx = -d, tz = c, qx = tx * cos(face) + c * sin(face), qz = tz * cos(face) + d * sin(face), x = c * r, z = d * r;
            if (iron) {
                boolean right = k == 0; float s = right ? -1 : 1, go = smooth((t - 8) / 4), back = smooth((t - 25.8f) / 2.2f); if (back > 0) go = 1 - back;
                float hx = s * (back > 0 ? BX : HX), hy = back > 0 ? BY : HY, hz = back > 0 ? BZ : HZ;
                hang(mix(hx, x, go), mix(hy, y + 0.35f, go) + 0.9f * sin(PI * go) * (back > 0 ? 0.2f : 1), mix(hz, z, go), mix(s * (back > 0 ? 0.33f : 0.35f), c * lean, go), mix(0.90f, 1, go), mix(back > 0 ? -0.04f : -0.36f, d * lean, go), mix(0.90f, qx, go), mix(-0.32f * s, 0, go), mix(back > 0 ? -0.40f : 0.14f * s, qz, go));
                iron(m, t < 23.8f ? 1 : t < CLAP ? 1 - 0.97f * smooth((t - 23.8f) / 2) : Math.max(0.03f, smooth((t - 26.4f) / 1.6f)), 1.0f + 0.32f * go, 0, 0);
                continue;
            }
            float open = t < 23.6f ? ease((t - born) / 5.5f) : t < 34 ? 1 - 0.96f * smooth((t - 23.6f) / 2.2f) : Math.max(0.04f, ease((t - 34 - 0.9f * w) / 6)), on = smooth((t - born) / 3) * (1 - out);
            hang(x, y, z, c * lean + 0.28f * tx * pair * sway, 1, d * lean + 0.28f * tz * pair * sway, qx, 0, qz);
            wind(m, t, k, open, 0.38f, t < CLAP ? 1.62f : mix(1.62f, 2.15f, smooth((t - 34) / 8)), on, w % 2 == 1);
            if (out > 0) { curl(m, t, x, y + 0.5f + 1.6f * ease(out), z, tx * 0.7f, 0.7f, tz * 0.7f, -c, 0.1f, -d, 1.7f * ease(out * 1.4f), 4.6f, 0.20f * sin(PI * clamp(out)), 1, w % 2 == 1); }
        }
        float swirl = span(t, 10, 14, 22, 26);                                   // what they stir up over the floor
        if (swirl > 0) for (int i = 0; i < 6; i++) {
            float a0 = i * TAU / 6 + wheel * 1.25f, q = 2.5f + 0.7f * sin(i * 2.4f + t * 0.2f); int n = 11;
            for (int j = 0; j < n; j++) { float f = j / (n - 1f), a = a0 - 1.0f * (1 - f); m.point(cos(a) * q, 0.12f + 0.10f * i % 0.3f + 0.12f * f, sin(a) * q, 0.20f * thick(f), alpha(i % 2 == 0 ? TEAL : VIOLET, 0.85f * swirl * f)); }
            m.ribbon(RIBBON, true, 1, -t * 0.08f);
        }
        float u = t - CLAP; if (u <= 0) return;
        float flash = span(u, -0.1f, 0.5f, 1, 6); m.light(0, 2.35f, 0.35f, 1.15f * flash, PALE, 0.55f * flash); if (flash > 0.02f) m.sprite(SPARK, true, 0, 2.35f, 0.35f, 1.45f * flash, 0.3f, alpha(GOLD, 0.9f * flash));
        float e = clamp(u / 15), far = 0.8f + 6.4f * ease(e), left = 1 - smooth((e - 0.45f) / 0.55f);
        if (left > 0.02f) {                                                      // the gust: a wall of folded wind that runs to all sides, its folds open as it grows
            int n = 44; float high = (0.8f + 1.9f * sin(PI * clamp(e * 0.8f + 0.12f))) * (0.4f + 0.6f * left), fold = 0.26f * (1 - 0.55f * e);
            for (int layer = 0; layer < 2; layer++) {
                for (int row = 0; row <= 3; row++) for (int i = 0; i <= n; i++) {
                    float f = row / 3f, a = TAU * i / n + 0.35f * e + 0.22f * f, q = far * (1 - 0.16f * f * f) + fold * sin(i * TAU / 4) * (0.6f + 0.6f * f), y = 0.04f + high * f * (0.92f + 0.16f * sin(i * TAU * 5 / n + t * 0.4f)), side = 0.5f + 0.5f * cos(i * TAU / 4); int c = layer == 0 ? blend(blend(DEEP, i % 22 < 11 ? TEAL : VIOLET, 0.35f + 0.5f * f), side > 0.5f ? WHITE : DEEP, side > 0.5f ? 0.12f : 0.40f) : f > 0.5f ? GOLD : PALE;
                    m.node(cos(a) * q, y, sin(a) * q, layer == 0 ? 0.5f : f * 0.85f + 0.02f * i, layer == 0 ? 0.5f : i * 5f / n - t * 0.09f, alpha(c, left * (layer == 0 ? 0.80f * (1 - f * f) : 0.46f * (float) Math.sqrt(1 - f))));
                }
                m.net(layer == 0 ? SOFT : STREAK, layer == 1, n + 1);
            }
        }
        float roll = clamp(u / 19), thin = 1 - smooth((roll - 0.35f) / 0.6f);
        if (roll < 1) for (int i = 0, n = m.some(9, 5); i < n; i++) {            // scarves that roll away
            float a = TAU * i / n + 0.3f, c = cos(a), d = sin(a), hi = 0.15f + 0.32f * (i % 3), q = 0.9f + 3.6f * ease(roll * 1.3f);
            curl(m, t, c * q, 0.45f + hi * q * 0.4f, d * q, c * 0.86f - d * 0.5f, hi, d * 0.86f + c * 0.5f, -c * 0.3f - d * 0.5f, 0.8f, -d * 0.3f + c * 0.5f, 3.7f * ease(roll * 1.7f), 5.2f, 0.25f * smooth(u / 1.5f), thin, i % 2 == 1);
        }
        for (int i = 0, n = m.some(16, 7); i < n; i++) { float a = i * 2.4f, q = (0.9f + 6.1f * ease(u / 17)) * (0.82f + 0.25f * rnd(i, 3)), on = span(u, 0, 2, 7, 24); mist(m, cos(a) * q, 0.28f + 0.2f * rnd(i, 4), sin(a) * q, 0.5f + 0.05f * u, i + u * 0.03f, alpha(i % 3 == 0 ? 0xFFBFD9E6 : 0xFFD9EEE9, 0.55f * on)); }
    }
}
