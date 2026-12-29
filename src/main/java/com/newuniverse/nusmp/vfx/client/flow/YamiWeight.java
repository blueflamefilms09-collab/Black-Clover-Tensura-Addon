package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.YamiWound.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Yami's two pages that cut nothing: the blow with the back of the blade, and the dark he wraps himself in. Built of the same black fire as Dimension Slash. */
final class YamiWeight {
    private YamiWeight() {}
    static final float BLOW = 6.2f, SHUT = 12.5f, OPEN = 97; private static final float CRAWL = 0.07f;
    private static final int COAL = 0xFF1C1030, SHEEN = 0xFF3A2160;
    private static float len(float x, float y, float z) { return (float) Math.sqrt(x * x + y * y + z * z); }
    private static boolean own(MagicMesh m) { return Math.abs(m.eye(0)) + Math.abs(m.eye(2)) < 0.7f; }
    private static void plain(MagicMesh m, float lift) { OX = 0; FL = 1; bow = 0; float[] c = YamiHand.cam; c[0] = m.eye(0); c[1] = m.eye(1); c[2] = m.eye(2); }

    private static final float[] LX = new float[24], LY = new float[24], LZ = new float[24], LW = new float[24]; private static final int[] LC = new int[24]; private static int count;
    private static void at(MagicMesh m, float x, float y, float z, float half, int c) { if (count < 24) { LX[count] = x; LY[count] = y; LZ[count] = z; LW[count] = half; LC[count++] = c; } }
    /** The points given so far as one lash turned to you: full in the middle, nothing at both edges, without the steps a plain band shows where it narrows. */
    private static void lash(MagicMesh m, boolean light) {
        int n = count; count = 0; if (n < 2) return; for (int i = 0; i < n; i++) { int a = Math.max(0, i - 1), b = Math.min(n - 1, i + 1); float dx = LX[b] - LX[a], dy = LY[b] - LY[a], dz = LZ[b] - LZ[a], vx = m.eye(0) - LX[i], vy = m.eye(1) - LY[i], vz = m.eye(2) - LZ[i], x = dy * vz - dz * vy, y = dz * vx - dx * vz, z = dx * vy - dy * vx, k = 1.35f * LW[i] / Math.max(1e-5f, len(x, y, z));
            m.node(LX[i] - x * k, LY[i] - y * k, LZ[i] - z * k, .5f, .5f, alpha(LC[i], 0)); m.node(LX[i], LY[i], LZ[i], .5f, .5f, LC[i]); m.node(LX[i] + x * k, LY[i] + y * k, LZ[i] + z * k, .5f, .5f, alpha(LC[i], 0)); } m.net(SOFT, light, 3);
    }
    private static boolean fire;     /* fire: broad at the foot and thin at the tip, instead of a leaf */
    /** A tongue of black fire; its violet is laid down before the black and not added over it, so that the black stays black. */
    private static void tongue(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float bend, float wide, float t, int i, int c, float left) {
        boolean glow = c == GLOW; if (glow && i % 2 == 1) return; float shake = 0.10f * Math.min(1, 0.7f * len(dx, dy, dz));
        for (int q = 0; q <= 7; q++) { float f = q / 7f, w = bend * f * f + shake * (fire ? 2.0f : 1) * f * sin(f * 4 - t * 0.7f + i * 1.9f); at(m, x + dx * f + w * dy * 0.35f, y + dy * f - Math.abs(w) * 0.12f, z + dz * f + w, wide * (glow ? 1.9f : 1) * (fire ? 0.95f * (float) Math.pow(1 - f, 0.75f) * (1 + 0.35f * sin(f * 9 - t * 0.9f + i)) + 0.02f : (0.35f + 2.4f * f * (1 - f)) * (1 - 0.92f * f * f)), alpha(c, left * (glow ? 0.42f * (1 - 0.6f * f) : 1))); } lash(m, false);
    }

    // ------------------------------------------------------------------ Avidya Blunt Strike
    /** Where the struck one is e ticks after the blow, for the film. */
    static float flung(float e) { return 1.95f + (e <= 0 ? 0 : 3.3f * ease(e / 7)); }
    /** The blade turned round in his hands. The dark piles up on it until it is no blade any more but a beam; he stands still for one breath under the weight. Then it comes round and stops dead at the neck. Nothing is cut: the ground under the struck one is pressed into a bowl, the slabs stand up round it, and the dark that was on the blade goes on without it, straight through him. */
    static void blunt(MagicMesh m, float t, float dur, float len, float p) {
        plain(m, 1.5f); boolean own = own(m); float u = t - BLOW, left = 1 - smooth((t - dur + 6) / 5);
        if (t < 3.4f) { CUT = 2.0f; stance(m, t); }
        float load = smooth((t - 1.4f) / 3.2f) * (1 - smooth((u + 0.15f) / 0.5f)); if (load > 0) beam(m, t, load, own);
        if (u > 0) { bowl(m, u, left, p, own); burst(m, u, p, own); if (!own) through(m, u, p, own); }
        if (u > -1.0f && u < 3) swing(m, u, p, own);
        float daze = smooth((u - 5) / 3) * (1 - smooth((t - dur + 7) / 5)); if (daze > 0) { float X = flung(u) - 0.1f; for (int i = 0, n = m.some(6, 4); i < n; i++) { float a = i * 1.05f + t * 0.06f, q = frac(t * 0.03f + rnd(i, 210)); m.sprite(SMOKE, false, X + cos(a) * 0.26f, 0.16f + 0.35f * q, sin(a) * 0.26f, 0.22f + 0.22f * q, i * 1.9f + t * 0.02f, alpha(BLACK, daze * 0.75f * smooth(q * 5) * (1 - q))); } }
    }
    /** The dark on the blade: a rough beam round the steel, thicker towards the point, burning; what it drags in comes over the ground and up to it. */
    private static void beam(MagicMesh m, float t, float k, boolean own) {
        float[] h = YamiHand.hand, d = YamiHand.dir; float hx = h[0], hy = h[1] - 1.5f, hz = h[2], L = 0.88f, big = own ? 0.75f : 1, g = Math.max(0.05f, len(d[0], 0, d[2])), ax = -d[2] / g, az = d[0] / g, bx = -d[1] * az, by = d[0] * az - d[2] * ax, bz = d[1] * ax;
        for (int i = 0, n = m.some(16, 8); i < n; i++) { float q = frac(t * 0.16f + rnd(i, 200)), a = TAU * rnd(i, 201), R = (3.0f * (1 - q) * (1 - q) + 0.1f), x = hx + d[0] * 0.6f, y = hy + d[1] * 0.6f, z = hz + d[2] * 0.6f; if (own && cos(a) > 0.2f) continue;
            for (int c = 0; c <= 5; c++) { float r = R + 0.8f * (1 - q) * c / 5f, w = a + 0.5f * r; at(m, x + cos(w) * r, mix(y, FLOOR, smooth(r / 2.6f)), z + sin(w) * r, 0.10f * sin(3.1416f * (0.05f + 0.9f * c / 5f)), alpha(BLACK, k * smooth(q * 5) * smooth((1 - q) * 6))); } lash(m, false); }
        sp(m, SOFT, false, hx + d[0] * 0.55f, hy + d[1] * 0.55f, hz + d[2] * 0.55f, 0.85f * big * k, 0, alpha(GLOW, 0.55f * k));
        for (int o = 0; o < 2; o++) for (int i = 0, n = m.some(16, 9); i < n; i++) { float f = 0.12f + 0.95f * rnd(i, 202), l = (0.30f + 0.65f * rnd(i, 203)) * k * big * (0.5f + 0.7f * f), a = TAU * rnd(i, 204); tongue(m, hx + d[0] * L * f, hy + d[1] * L * f, hz + d[2] * L * f, (ax * cos(a) + bx * sin(a)) * l * 0.7f - 0.2f * l, l * 0.75f + by * sin(a) * l * 0.4f, (az * cos(a) + bz * sin(a)) * l * 0.7f, 0.25f * l * (rnd(i, 205) - 0.5f), (0.14f + 0.12f * rnd(i, 206)) * k * big, t * 1.3f, i, o == 0 ? GLOW : BLACK, 1); }
        for (int i = 0; i <= 9; i++) for (int j = 0; j <= 8; j++) { float f = i / 9f, a = TAU * j / 8, r = (0.05f + 0.20f * (float) Math.pow(f, 0.7f)) * (0.80f + 0.45f * rnd(i * 8 + j % 8, 207)) * k * big * (float) Math.sqrt(Math.max(0, 1 - Math.pow(Math.abs(f * 2 - 1.05f), 6))), y = sin(a), l = L * (0.10f + 1.05f * f); at2(m, hx + d[0] * l + (ax * cos(a) + bx * y) * r, hy + d[1] * l + by * y * r, hz + d[2] * l + (az * cos(a) + bz * y) * r, blend(BLACK, COAL, clamp(by * y * 1.2f))); } m.net(SOFT, false, 9);
    }
    private static void at2(MagicMesh m, float x, float y, float z, int c) { no(m, x, y, z, 0.5f, 0.5f, c); }
    /** The way it comes round: a body as thick as a tree, round at the front, torn to rags behind. */
    private static void swing(MagicMesh m, float u, float p, boolean own) {
        float v = u + 1.0f, a1 = 2.6f - 2.6f * clamp(v) * clamp(v), k = 1 - smooth((u - 0.3f) / 2.2f), a0 = Math.min(2.7f, a1 + 0.25f + 1.9f * smooth(v * 1.4f) * k); if (k <= 0) return;
        float R = own ? 1.75f : 1.55f, wide = own ? 0.42f : 0.62f, th = own ? 0.20f : 0.34f;
        for (int i = 0; i <= 16; i++) for (int j = 0; j <= 8; j++) { float f = i / 16f, a = mix(a1, a0, f), body = (float) Math.sqrt(Math.max(0, 1 - (float) Math.pow(1 - Math.min(1, f * 5), 2))) * (float) Math.pow(1 - f, 0.55f) * k * (0.82f + 0.32f * rnd(i * 8 + j % 8, 211)), c = TAU * j / 8, r = R + cos(c) * wide * body, y = 0.05f + 0.20f * a + sin(c) * th * body; no(m, cos(a) * r, y, sin(a) * r, 0.5f, 0.5f, alpha(blend(BLACK, COAL, clamp(sin(c))), smooth((1 - f) * 4))); } m.net(SOFT, false, 9);
        for (int i = 0, n = m.some(16, 9); i < n; i++) { float r = R + 1.5f * wide * (rnd(i, 212) - 0.45f), s = a1 + 0.35f * rnd(i, 213), l = (0.7f + 1.1f * rnd(i, 214)) * k * smooth(v * 2), y = 0.9f * th * 2 * (rnd(i, 215) - 0.5f); boolean lit = i % 4 == 0; for (int q = 0; q <= 6; q++) { float f = q / 6f, a = Math.min(2.8f, s + l * f); at(m, cos(a) * r, 0.05f + 0.20f * a + y, sin(a) * r, (lit ? 0.05f : 0.09f) * (1 - f) * (0.3f + f * 2.2f) * k, alpha(lit ? GLOW : BLACK, k)); } lash(m, lit); }
    }
    /** The ground takes the blow: a bowl of dark, cracks out of it, and the slabs of turf stand up round it, tilted away; then a furrow where he is driven back. */
    private static void bowl(MagicMesh m, float u, float left, float p, boolean own) {
        float k = ease(u / 1.6f), X = 2.0f; for (int i = 0; i <= 20; i++) { float a = TAU * i / 20, r = (1.05f + 0.35f * rnd(i % 20, 220)) * k * p; no(m, X, -1.472f, 0, .5f, .5f, alpha(BLACK, 0.92f * left)); no(m, X + cos(a) * r * 0.62f, -1.472f, sin(a) * r * 0.62f, .5f, .5f, alpha(0xFF0A0610, 0.85f * left)); no(m, X + cos(a) * r * 1.5f, -1.472f, sin(a) * r * 1.5f, .5f, .5f, alpha(BLACK, 0)); } m.net(SOFT, false, 3);
        for (int i = 0, n = m.some(11, 6); i < n; i++) { float a = TAU * (i + 0.7f * rnd(i, 221)) / n, l = (1.3f + 1.5f * rnd(i, 222)) * k * p; for (int q = 0; q <= 5; q++) { float f = q / 5f, b = a + 0.30f * (rnd(q + i * 7, 223) - 0.5f) * (q > 0 ? 1 : 0), w = 0.11f * (1 - f) + 0.01f, r = 0.4f + l * f; no(m, X + cos(b) * r - sin(b) * w, -1.468f, sin(b) * r + cos(b) * w, .5f, .5f, alpha(BLACK, left)); no(m, X + cos(b) * r + sin(b) * w, -1.468f, sin(b) * r - cos(b) * w, .5f, .5f, alpha(BLACK, left)); } m.net(SOFT, false, 2); }
        for (int i = 0, n = m.some(17, 10); i < n; i++) { boolean far = i % 3 == 2; float a = TAU * (i * 0.382f + 0.10f * rnd(i, 224)), q = (u - (far ? 0.9f : 0.2f)) / 1.8f; if (q <= 0 || own && cos(a) < -0.55f) continue; float r = (far ? 1.45f : 0.85f) + 0.25f * rnd(i, 225), tilt = (far ? 0.30f : 0.75f) * (0.65f + 0.5f * rnd(i, 226)) * (ease(q) + 0.45f * sin(3.1416f * clamp(q))); turn = (float) Math.atan2(-cos(a), sin(a)); slab(m, X + cos(a) * r * p, sin(a) * r * p, -1, 0.24f + 0.20f * rnd(i, 227), 0.42f + 0.30f * rnd(i, 228), tilt, i, left); }
        for (int i = 0, n = own ? 0 : m.some(10, 6); i < n; i++) { float f = i / (float) n, x = 3.4f + 2.0f * f, s = i % 2 == 0 ? 1 : -1, q = (u - 1.6f - 2.5f * f) / 2; if (q <= 0) continue; turn = s > 0 ? 3.1416f + 0.5f * (rnd(i, 229) - 0.5f) : 0.5f * (rnd(i, 229) - 0.5f); slab(m, x, s * (0.26f + 0.12f * rnd(i, 230)), -1, 0.22f + 0.1f * rnd(i, 231), 0.30f + 0.2f * rnd(i, 232), 0.75f * ease(q) * (0.6f + 0.6f * rnd(i, 233)), i + 30, left); }     // the furrow
        for (int i = 0, n = m.some(23, 13); i < n; i++) { float a = TAU * rnd(i, 234); if (own && cos(a) < 0.15f) continue; float v = 0.14f + 0.22f * rnd(i, 235), s = 0.05f + 0.11f * rnd(i, 236) * rnd(i, 237) + 0.02f, y = Math.max(-1.45f + s, -1.4f + v * 1.5f * u - 0.026f * u * u), fly = Math.min(u, v * 58); clod(m, X + cos(a) * (0.6f + v * 0.6f * fly) + 0.05f * fly, y, sin(a) * (0.6f + v * 0.6f * fly), s, y > -1.42f + s ? u * 0.4f + i : i, i % 3 == 0 ? TURF : i % 3 == 1 ? EARTH : 0xFF6E6A70, left); }
        for (int i = 0, n = m.some(16, 8); i < n; i++) { float a = TAU * (i + rnd(i, 238)) / n, q = (u - 0.2f) / (7 + 4 * rnd(i, 239)); if (q <= 0 || q >= 1) continue; float r = 0.8f + 2.8f * ease(q); sp(m, CLOUD, false, X + cos(a) * r, -1.15f + 0.6f * q, sin(a) * r, 0.5f + 0.9f * q, i, alpha(blend(0xFF241639, 0xFF0D0714, q), 0.6f * (1 - q))); }
    }
    /** The dark squashed flat against him: it goes out to all sides like something heavy dropped into tar, thick at the far ends, open in the middle. */
    private static float t0(float u) { return u * 1.6f; }
    private static void burst(MagicMesh m, float u, float p, boolean own) {
        float k = ease(u / 2.2f), left = 1 - smooth((u - 2.2f) / 4.0f), X = 1.75f + 0.25f * k; if (left <= 0) return;
        for (int r0 = 0; r0 < 2; r0++) { float R = (0.35f + (r0 == 0 ? 3.1f : 2.0f) * ease((u - r0 * 0.7f) / 5)) * p, th = (0.30f + 0.10f * R) * (1 - smooth((u - r0 * 0.7f) / 5)); if (th <= 0 || u < r0 * 0.7f) continue; for (int i = 0; i <= 26; i++) { int j = i % 26; float a = TAU * i / 26, gap = rnd(j / 2, 240 + r0) > 0.45f ? 1 : 0, w = th * (0.5f + 0.9f * rnd(j, 242 + r0)) * gap, x = X + 0.55f * R - 0.10f * R * cos(a * 2); for (int c = 0; c < 3; c++) { float q = R + (c - 1) * w; no(m, x - (c == 1 ? 0.15f : 0), Math.max(FLOOR, sin(a) * q), cos(a) * q, .5f, .5f, alpha(c == 1 ? 0xFFB07CFF : GLOW, c == 1 ? (own ? 0.10f : 0.22f) * gap * (1 - smooth(u / 4)) : 0)); } } m.net(SOFT, true, 3); }     // the pressed air
        for (int o = 0; o < 2; o++) for (int i = 0, n = m.some(28, 16); i < n; i++) {
            if (o == 0 && i % 2 == 1) continue; float a = TAU * (i * 0.618f), big = rnd(i, 244), hole = (own ? 0.55f : 0.30f) + 0.5f * k + 0.05f * u, l = (0.60f + 2.5f * big * big) * k * p * (0.45f + 0.55f * left), fat = (own ? 0.7f : 1) * (0.24f + 0.30f * rnd(i, 245)) * left * (o == 0 ? 1.6f : 1), back = own ? 0.06f : 0.5f + 0.9f * rnd(i, 246);     // seen from behind the blow they must not point away from the eye
            if (own) { float g = l * 0.85f + 0.3f, c = cos(a), y = sin(a), h = hole + 0.25f + 0.35f * rnd(i, 252); YamiInk.tongue(m, X + 0.15f, Math.max(FLOOR, y * h), c * h - 0.1f, 0.1f, y < -0.3f ? 0.25f * g : y * g, c * g, 0.5f * (rnd(i, 247) - 0.5f), (0.10f + 0.10f * big) * left + (o == 0 ? 0.04f : 0), t0(u), i, o == 0 ? GLOW : BLACK, left); continue; }
            for (int q = 0; q <= 6; q++) { float f = q / 6f, r = hole + l * f, w = a + 0.22f * f * f * (rnd(i, 247) - 0.5f) + 0.05f * sin(f * 5 + u); at(m, X + 0.15f + back * l * f * 0.5f, Math.max(FLOOR, sin(w) * r - 0.018f * u * u * f), cos(w) * r - 0.1f, fat * (q == 0 ? 0.3f : 0.55f + 1.1f * f * f) * (q == 6 ? 0.45f : 1), alpha(o == 0 ? GLOW : BLACK, o == 0 ? 0.55f * left : 1)); } lash(m, false); }
        for (int i = 0, n = m.some(30, 14); i < n; i++) { float a = TAU * rnd(i, 248), v = 0.16f + 0.34f * rnd(i, 249), y = sin(a) * v * u - 0.03f * u * u; if (y > FLOOR) drop(m, X + 0.2f * u * rnd(i, 250), y, cos(a) * v * u, 0.06f + 0.10f * rnd(i, 251), sin(a) - 0.15f * u, cos(a), 1 - smooth((u - 4) / 4)); }
    }
    /** What does not stop at the neck: the dark goes on through him, a fist wide, and tears off into the distance. */
    private static void through(MagicMesh m, float u, float p, boolean own) {
        float go = ease(u / 3.5f), left = 1 - smooth((u - 2.0f) / 4); if (left <= 0) return;
        for (int o = 0; o < 2; o++) for (int i = 0, n = m.some(18, 10); i < n; i++) { float a = TAU * rnd(i, 252), r = 0.55f * (float) Math.sqrt(rnd(i, 253)), x1 = 2.2f + (2.2f + 5.0f * rnd(i, 254)) * go, l = (1.2f + 2.2f * rnd(i, 255)) * go; if (o == 0 && i % 2 == 1) continue; for (int q = 0; q <= 6; q++) { float f = q / 6f, s = r * (1 + 0.7f * go * (1 - f)); at(m, Math.max(2.1f, x1 - l * f), Math.max(FLOOR, sin(a) * s + (own ? 0 : 0.05f) * sin(f * 4 + i + u)), cos(a) * s - 0.1f, (0.18f + 0.22f * rnd(i, 256)) * (1 - f) * (0.45f + 2.2f * f) * left * (o == 0 ? 1.7f : 1), alpha(o == 0 ? GLOW : BLACK, o == 0 ? 0.50f * left : 1)); } lash(m, false); }
    }

    // ------------------------------------------------------------------ Black Cocoon
    /** Outline of the cocoon over its height (0..1), and half the angle of the tear in it: he looks out, and one sees him. */
    private static float girth(float h) { return 0.70f + 0.62f * sin(3.1416f * (0.12f + 0.72f * h)) - 0.62f * h * h * h; }
    private static float tear(float h, float t) { if (own1) { float a = (h - 0.59f) * 4.5f; return 0.02f + 0.64f * (float) Math.pow(Math.max(0, 1 - a * a), 0.6f) * (1 + 0.05f * sin(t * 0.11f + h * 9)); } float s = h * 2.1f - 0.92f, e = (float) Math.pow(Math.max(0, 1 - s * s), 0.7f); return 0.03f + 0.74f * e + 0.03f * sin(t * 0.11f + h * 7) * e; }
    private static float slant(float h) { return own1 ? 0.9f * (h - 0.59f) : 0.55f * (h - 0.45f); }
    private static final float TALL = 2.75f;
    private static final float[] V = new float[3];
    /** A place on the shell: angle from the tear (0..1 once round), height, in = 1 the inner side. */
    private static void shell(float s, float h, float t, float size, float in, float fall, float swell) {
        float half = tear(h, t), a = slant(h) + half + (TAU - 2 * half) * s, fold = 0.125f * sin(4 * a + 7.5f * h - t * CRAWL) + 0.045f * sin(9 * a - 5 * h + 1.3f + t * 0.03f), lip = (float) Math.pow(Math.abs(s * 2 - 1), 14), R = size * (girth(h) + fold * (1 - 0.5f * lip) + 0.10f * lip - in * 0.10f) * (1 + swell) * (1 + 0.45f * fall * (1 - h)), y = 0.02f + TALL * h;
        V[0] = cos(a) * R; V[1] = Math.max(0.02f, y); V[2] = sin(a) * R;
    }
    private static boolean own1;
    /** How far the world is violet: only while it closes, and one blink when it opens; in between it stands in the daylight. */
    public static float night(float t) { return smooth((t - 0.8f) / 3) * (1 - smooth((t - 13.5f) / 5)) + smooth((t - 97.2f) / 1.2f) * (1 - smooth((t - 99.6f) / 3.4f)); }
    /** The sword upright before his face, one palm on the steel, and the dark comes over the ground to him from everywhere. It climbs round him in heavy folds and closes over his head like a bud; one torn slit stays, and its lips burn black. Outside the light is eaten: whatever flies in as light is drawn long, bends into the folds and is gone. At the end he opens the sword to the side, the cocoon swells once, and all the light it ate leaves it upwards while the dark falls off him, heavy, and creeps away. (Feet at 0.) */
    static void cocoon(MagicMesh m, float t, float dur, float r) {
        plain(m, 0); own1 = own(m); float size = r / 1.2f * 1.02f, off = t - OPEN, fall = smooth((off - 1.2f) / 4.5f), left = own1 ? 1 - smooth((off - 0.8f) / 2.4f) : 1 - smooth((off - 5.5f) / 5), swell = off > 0 ? 0.10f * sin(3.1416f * clamp(off / 2.4f)) : t > SHUT ? 0.05f * (float) Math.exp(-(t - SHUT) * 0.6f) * cos((t - SHUT) * 1.4f) + 0.012f * sin(t * 0.12f) : 0;
        creep(m, t, dur, size, off);
        if (t < 3.2f || left <= 0) { if (off > 0) leave(m, off, size); return; }
        float k = smooth((t - 4) / 5) * left * night(t); if (!own1 && k > 0) { m.sprite(SOFT, false, 0, 1.45f, 0, 2.7f * size, 0, alpha(GLOW, 0.75f * k * (1 - fall))); m.sprite(SOFT, false, 0, 1.25f, 0, 1.3f * size, 0, alpha(GLOW, 0.30f * k * (1 - fall))); m.sprite(SOFT, false, 0.2f, 1.1f, 0.05f, 0.75f * size, 0, alpha(0xFF9A5CFF, 0.22f * k * (1 - fall))); }
        // the shell, column by column: what lies behind him first, then the light in it, then what lies before him
        int cols = m.some(24, 14); float ex = m.eye(0), ez = m.eye(2);
        for (int pass = 0; pass < 2; pass++) {
            for (int c = 0; c < cols; c++) { float s = (c + 0.5f) / cols; shell(s, 0.45f, t, size, 0, 0, 0); boolean front = V[0] * (ex - V[0]) + V[2] * (ez - V[2]) > 0; if (own1 ? pass == 1 : front != (pass == 1)) continue;
                int rows = own1 ? 8 : 11; for (int i = 0; i <= rows; i++) for (int j = 0; j < 2; j++) { float s1 = (c + j) / (float) cols, up = rise(s1, t) * (own1 ? 0.30f + 0.16f * rnd((c + j) % cols, 286) : 1), h = i / (float) rows * up; shell(s1, h, t, size, front ? 0 : 1, fall, swell); float half = tear(h, t), a = slant(h) + half + (TAU - 2 * half) * s1, lit = clamp(0.32f + 0.80f * cos(4 * a + 7.5f * h - t * CRAWL) + 0.35f * cos(9 * a - 5 * h + 1.3f + t * 0.03f)) * (front ? 1 : 0.55f), gx = ex - V[0], gz = ez - V[2], rim = front ? (float) Math.pow(1 - clamp(Math.abs(cos(a) * gx + sin(a) * gz) / len(gx, 0, gz)), 5) : 0, edge = (i == rows && up < 0.999f ? 0.25f : 1) * smooth(up * 5); m.node(V[0], V[1], V[2], .5f, .5f, alpha(blend(blend(blend(BLACK, COAL, lit), SHEEN, lit * lit * 0.55f * (1 - h) + (front ? 0 : own1 ? 0.25f : 0.55f)), 0xFF7A3CFF, 0.75f * rim), left * edge)); } m.net(SOFT, false, 2); }
            if (pass == 1) ridges(m, t, size, fall, swell, left, ex, ez); burn(m, t, size, fall, swell, left, pass, ex, ez);
        }
        if (off > 0) leave(m, off, size);
    }
    /** A thin violet light along the back of every fold; it wanders with them, slowly round him. */
    private static void ridges(MagicMesh m, float t, float size, float fall, float swell, float left, float ex, float ez) {
        for (int i = 0; i < 4; i++) { for (int q = 0; q <= 12; q++) { float h = 0.03f + 0.93f * q / 12, half = tear(h, t), from = slant(h) + half, a = (TAU * (i + 0.25f) - 7.5f * h + t * CRAWL) / 4, s = frac((a - from) / TAU) * TAU / (TAU - 2 * half); boolean on = s < 0.995f;
                if (on) { shell(s, h, t, size, -0.10f, fall, swell); on = V[0] * (ex - V[0]) + V[2] * (ez - V[2]) > 0 && rise(s, t) > h; } if (on) at(m, V[0], V[1], V[2], 0.030f * size * sin(3.1416f * (0.05f + 0.9f * h)), alpha(0xFF8A4CFF, 0.85f * left)); else lash(m, false); } lash(m, false); }
    }
    /** How high the dark has climbed in this column. */
    private static float rise(float s, float t) { if (t > OPEN + 1) return 1 - smooth((t - OPEN - 1.2f - 1.6f * (0.5f + 0.5f * sin(s * 13)) - 1.4f * rnd(Math.round(s * 24), 285)) / 2.9f); float k = smooth((t - 3.4f - 2.2f * (0.5f + 0.5f * sin(s * 11 + 1)) - 1.2f * rnd(Math.round(s * 24), 260)) / 6.0f); return k; }
    /** The black fire on it: along both lips of the tear, out of the crown, and off the ridges of the folds. */
    private static void burn(MagicMesh m, float t, float size, float fall, float swell, float left, int pass, float ex, float ez) {
        float hot = 1 - 0.6f * fall; fire = !own1;
        for (int o = 0; o < 2; o++) for (int i = 0, n = m.some(own1 ? 36 : 45, 28); i < n; i++) {
            int kind = i % 3; float s, h; if (kind == 0) { s = i % 2 == 0 ? 0.004f : 0.996f; h = own1 ? 0.38f + 0.42f * frac(i * 0.618f) : 0.06f + 0.86f * frac(i * 0.618f); } else if (kind == 1) { s = frac(i * 0.381f); h = 0.90f + 0.10f * rnd(i, 261); } else { s = frac(i * 0.727f); h = 0.15f + 0.65f * rnd(i, 262); }
            if (own1) { h = 0.24f + 0.16f * rnd(i, 262); s = 0.02f + 0.96f * frac(i * 0.618f); kind = 2; }
            float up = rise(s, t); h *= up; shell(s, h, t, size, 0, fall, swell); if (up < 0.12f) continue; float x = V[0], y = V[1], z = V[2]; boolean front = x * (ex - x) + z * (ez - z) > 0; if (own1 ? pass == 1 : front != (pass == 1)) continue; float g = Math.max(0.2f, len(x, 0, z)), rx = x / g, rz = z / g, side = kind == 0 ? (s < 0.5f ? -1 : 1) : (rnd(i, 263) < 0.5f ? -1 : 1);
            float l = 1.2f * (kind == 0 ? 0.40f + 0.75f * rnd(i, 264) : kind == 1 ? 0.7f + 1.7f * rnd(i, 264) * rnd(i, 267) : 0.45f + 1.3f * rnd(i, 264) * rnd(i, 267)) * size * hot * smooth(up * 2) * (own1 ? 0.62f : 1), beat = 0.85f + 0.15f * sin(t * 0.55f + i * 2.1f);
            float dx = kind == 0 ? rz * side * l * 0.55f + rx * l * 0.25f : rx * l * (kind == 1 ? -0.10f : 0.16f) - rz * l * 0.30f, dz = kind == 0 ? -rx * side * l * 0.55f + rz * l * 0.25f : rz * l * (kind == 1 ? -0.10f : 0.16f) + rx * l * 0.30f, dy = l * (kind == 0 ? 0.55f : 0.95f) * beat * (1 - 0.7f * fall);
            if (own1 && kind == 0) { dx = -rz * side * l * 0.75f; dz = rx * side * l * 0.75f; dy = l * (0.25f + 0.75f * rnd(i, 268)); }     // from inside: they lick into the opening
            if (own1) { YamiInk.tongue(m, x, y - 0.05f, z, dx, dy * 1.2f, dz, 0.4f * (rnd(i, 265) - 0.5f), (0.07f + 0.07f * rnd(i, 266)) * size + (o == 0 ? 0.03f : 0), t * 0.8f, i, o == 0 ? GLOW : BLACK, left); continue; }
            tongue(m, x - rx * 0.03f, y - 0.05f, z - rz * 0.03f, dx, dy, dz, 0.22f * l * (rnd(i, 265) - 0.5f), (0.22f + 0.20f * rnd(i, 266)) * size * (own1 ? 0.36f : 1) * hot, t * 0.8f, i, o == 0 ? GLOW : BLACK, left); }
        fire = false;
    }
    /** The dark comes to him over the grass, lies round his feet while he stands there, and goes back into it at the end. */
    private static void creep(MagicMesh m, float t, float dur, float size, float off) {
        float k = smooth((t - 0.8f) / 3) * (1 - smooth((t - dur + 5) / 5)), spread = 1 + 0.9f * smooth((off - 2) / 7); if (k <= 0) return;
        for (int i = 0; i <= 28; i++) { int j = i % 28; float a = TAU * i / 28, r = size * (1.25f + 0.55f * rnd(j, 270) + 0.10f * sin(t * 0.09f + j)) * k * spread; m.node(0, 0.018f, 0, .5f, .5f, alpha(BLACK, 0.9f * k)); m.node(cos(a) * r * 0.7f, 0.018f, sin(a) * r * 0.7f, .5f, .5f, alpha(BLACK, 0.85f * k)); m.node(cos(a) * r * 1.35f, 0.018f, sin(a) * r * 1.35f, .5f, .5f, alpha(BLACK, 0)); } m.net(SOFT, false, 3);
        float pull = smooth((t - 1) / 2) * (1 - 0.75f * smooth((t - 11) / 5)) * (1 - smooth((off + 3) / 4)); if (pull > 0) for (int o = 0; o < 2; o++) for (int i = 0, n = m.some(18, 11); i < n; i++) { if (o == 0 && i % 3 != 0) continue; float q = frac(t * (0.05f + 0.03f * rnd(i, 271)) + rnd(i, 272)), a0 = TAU * (i + 0.7f * rnd(i, 273)) / n, l = 1.3f + 1.6f * rnd(i, 274), R = 1.1f * size + 4.2f * (1 - q); for (int c = 0; c <= 7; c++) { float f = c / 7f, r = R + l * f, a = a0 + 0.35f * (r - 1), w = (0.10f + 0.14f * rnd(i, 275)) * sin(3.1416f * (0.04f + 0.92f * (float) Math.pow(f, 0.6f))) * pull * smooth(q * 4) * smooth((1 - q) * 5) * (o == 0 ? 1.7f : 1), y = 0.024f; int col = o == 0 ? alpha(GLOW, 0.30f * pull) : BLACK; w *= 1.3f; m.node(cos(a) * r - sin(a) * w, y, sin(a) * r + cos(a) * w, .5f, .5f, alpha(col, 0)); m.node(cos(a) * r, y, sin(a) * r, .5f, .5f, col); m.node(cos(a) * r + sin(a) * w, y, sin(a) * r - cos(a) * w, .5f, .5f, alpha(col, 0)); } m.net(SOFT, o == 0, 3); }
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float q = frac(t * 0.022f + rnd(i, 276)), a = i * 2.4f, r = size * (1.1f + 0.9f * q); if (own1 && cos(a) > 0.4f) continue; m.sprite(SMOKE, false, cos(a) * r, 0.22f + 0.15f * q, sin(a) * r, 0.45f + 0.5f * q, i + t * 0.01f, alpha(BLACK, 0.7f * k * smooth(q * 6) * (1 - q))); }
        float s = t - SHUT; if (s > 0 && s < 7) for (int i = 0, n = m.some(16, 8); i < n; i++) { float a = TAU * (i + rnd(i, 277)) / n, q = s / 7, r = size * 1.2f + 2.6f * ease(q); m.sprite(CLOUD, false, cos(a) * r, 0.3f + 0.3f * q, sin(a) * r, 0.4f + 0.8f * q, i, alpha(0xFF1A1029, 0.55f * (1 - q))); }     // the thud when it closes
    }
    /** All the light it ate goes up out of it, while the dark falls: a few flames of light, and one soft breath of violet. */
    private static void leave(MagicMesh m, float off, float size) {
        float k = smooth((off - 1.2f) / 0.8f) * (1 - smooth((off - 3.0f) / 5)); if (k <= 0) return; float up = 5.5f * ease((off - 1.2f) / 3.5f);
        for (int i = 0, n = m.some(18, 9); i < n; i++) { float a = i * 2.4f + off * 0.10f, r = size * (own1 ? 1.0f : 0.30f) + 0.6f * rnd(i, 281), y = 0.2f + up * (0.10f + 1.0f * rnd(i, 282)), l = 0.35f + 0.9f * rnd(i, 283); int c = i % 4 == 0 ? 0xFFFFC98A : 0xFF9A5CFF; for (int q = 0; q <= 5; q++) { float f = q / 5f, w = a + 0.5f * f * l; at(m, cos(w) * r, y + l * f, sin(w) * r, (0.05f + 0.08f * rnd(i, 284)) * (own1 ? 0.5f : 1) * (float) Math.pow(1 - f, 0.7f) * smooth(f * 6 + 0.1f) * k, alpha(c, 0.75f * k * (1 - f))); } lash(m, true); }
        if (!own1) { m.sprite(SOFT, true, 0, 1.1f, 0, 1.7f * size, 0, alpha(GLOW, 0.40f * k)); for (int c = 0; c <= 6; c++) { float f = c / 6f; at(m, 0.1f * sin(f * 4), 0.4f + up * 1.1f * f, 0.1f * cos(f * 3), (0.8f + 0.5f * f) * size, alpha(GLOW, 0.45f * k * (1 - f))); } lash(m, true); }
    }

    // ------------------------------------------------------------------ Dusk
    private static final float[] EVE_X = {5.2f, 3.6f, 6.0f}, EVE_Z = {-1.7f, 3.0f, 1.6f};
    /** The world is violet for about a second, round the tick the blade touches the ground; then the day is back and only the shadows stay. */
    public static float evening(float t) { return smooth((t - 6.5f) / 4) * (1 - smooth((t - 18.5f) / 5)); }
    /** He holds the sword level before his eyes and lets it sink like the sun, and a black line as wide as the sky sinks with it. The moment it touches the grass the night runs out from it over the ground in every direction. It stops round the place as low burning banks. The day comes back, but the shadows of the foes do not go back to where they belong: long as in the evening they lie across to him, and what runs back along them climbs up and burns over their eyes. (Feet at 0.) */
    static void dusk(MagicMesh m, float t, float dur, float r) {
        plain(m, 0); boolean own = own(m); float u = t - 14, end = 1 - smooth((t - dur + 9) / 8), ex = m.eye(0), ez = m.eye(2), line = smooth((t - 2.5f) / 3) * (1 - smooth((u - 0.2f) / 2.0f));
        if (u > -0.3f) { night(m, t, u, r, end); banks(m, t, u, r, end, 0, ex, ez); }
        if (u > -0.3f) banks(m, t, u, r, end, 1, ex, ez);
        if (line > 0) { float y = own ? mix(1.58f, 0.05f, smooth((t - 3.5f) / 10.5f)) : Math.max(0.06f, YamiHand.hand[1]), x = own ? 4.2f : Math.max(0.8f, YamiHand.hand[0] + 0.1f), wide = (own ? 11 : 7.5f) * ease((t - 2.5f) / 7);
            for (int o = 0; o < 3; o++) { for (int i = 0; i <= 20; i++) { float f = i / 10f - 1, e = (float) Math.pow(Math.max(0, 1 - f * f), 0.7f); at(m, x + 0.5f * f * f, y + 0.015f * sin(i * 2.3f + t * 0.5f), f * wide, e * line * (o == 0 ? 0.30f : o == 1 ? 0.085f + 0.03f * sin(i * 1.7f) : 0.014f + 0.03f * (float) Math.exp(-u * u * 2)) * (own ? 1.3f : 1), o == 0 ? alpha(GLOW, 0.5f * line) : o == 1 ? BLACK : alpha(PALE, line)); } lash(m, o == 2); }
            fire = true; for (int o = 0; o < 2; o++) for (int i = 0, n = m.some(18, 10); i < n; i++) { int heap = i % 5; float f = 1.7f * (rnd(heap, 304) - 0.5f) + 0.30f * (rnd(i, 305) - 0.5f), l = (0.15f + 1.1f * rnd(i, 300) * rnd(i, 306)) * line; tongue(m, x + 0.5f * f * f, y - 0.03f, f * wide, -0.15f * l, l, 0.35f * l * f, 0.2f * l, 0.06f + 0.10f * rnd(i, 301), t, i, o == 0 ? GLOW : BLACK, line); } fire = false; }     /* the evening line itself */
        float mine = smooth(u / 4) * end; if (mine > 0 && !own) { fire = true; for (int o = 0; o < 2; o++) for (int i = 0, n = m.some(12, 7); i < n; i++) { float a = i * 2.4f, l = (0.35f + 0.55f * rnd(i, 302)) * mine; tongue(m, 0.30f * cos(a), 0.0f, 0.30f * sin(a), 0.12f * cos(a) - 0.2f * l, l, 0.12f * sin(a), 0.2f * l, 0.10f + 0.06f * rnd(i, 303), t * 0.7f, i, o == 0 ? GLOW : BLACK, mine); } fire = false; }
    }
    private static float front(float u, float r) { return r * ease((u + 0.3f) / 6); }
    /** The night on the ground: a black wave that runs out from him; behind it the grass stays a little darker. */
    private static void night(MagicMesh m, float t, float u, float r, float end) {
        float R = front(u, r), wave = 1 - smooth((u - 4) / 5), rest = 0.42f * end; if (end <= 0) return;
        for (int i = 0; i <= 28; i++) { int j = i % 28; float a = TAU * i / 28, q = R * (1 + 0.16f * (rnd(j, 310) - 0.5f) + 0.04f * sin(t * 0.08f + j * 2)), near = mix(0.12f, 0.80f, wave) * end, rim = Math.max(rest * 1.6f, 0.92f * wave) * end;
            for (int k = 0; k < 4; k++) { float d = q * (k == 0 ? 0.05f : k == 1 ? 0.62f : k == 2 ? 0.98f : 1.30f); m.node(cos(a) * d, 0.016f, sin(a) * d, .5f, .5f, alpha(BLACK, k == 3 ? 0 : k == 2 ? rim : near)); } } m.net(SOFT, false, 4);
        if (u < 9) for (int i = 0, n = m.some(13, 8); i < n; i++) { float a = i * 2.4f, l = 1.0f + 2.2f * rnd(i, 311), h = R * (0.75f + 0.4f * rnd(i, 312)); for (int q = 0; q <= 5; q++) { float f = q / 5f, d = Math.max(0.2f, h - l * f), w = 0.10f * sin(3.1416f * (0.04f + 0.92f * (float) Math.pow(f, 0.6f))) * wave; for (int s = -1; s <= 1; s++) m.node(cos(a) * d - s * sin(a) * w, 0.02f, sin(a) * d + s * cos(a) * w, .5f, .5f, alpha(i % 4 == 0 ? GLOW : BLACK, s == 0 ? wave : 0)); } m.net(SOFT, false, 3); }     /* streaks behind the wave */
    }
    /** The low banks where the night stopped: heaps of black fire of quite unequal height, with gaps. pass 0 = the far ones. */
    private static void banks(MagicMesh m, float t, float u, float r, float end, int pass, float ex, float ez) {
        float R = front(u, r), k = smooth((u + 0.3f) / 2) * end; if (k <= 0) return; fire = true;
        for (int o = 0; o < 2; o++) for (int i = 0, n = m.some(30, 18); i < n; i++) { int heap = i % 7; float a = TAU * (heap / 7f + 0.05f * rnd(heap, 320)) + 0.62f * (rnd(i, 321) - 0.5f), q = R * (1 + 0.20f * (rnd(i, 322) - 0.5f)), x = cos(a) * q, z = sin(a) * q; if ((x * ex + z * ez > 0) != (pass == 1)) continue;
            float mid = 1 - 1.5f * Math.abs(rnd(i, 321) - 0.5f), l = (0.35f + 1.35f * rnd(heap, 323) * rnd(i, 324) + 0.35f * mid) * k * (own(m) ? 0.6f : 1 + 0.7f * (float) Math.exp(-(u - 3) * (u - 3) * 0.12f)); tongue(m, x, -0.02f, z, -sin(a) * 0.45f * l, l, cos(a) * 0.45f * l, 0.25f * l * (rnd(i, 325) - 0.5f), (0.20f + 0.24f * rnd(i, 326)) * (0.6f + 0.4f * mid), t * 0.7f, i, o == 0 ? GLOW : BLACK, k); }
        fire = false;
    }

    // ------------------------------------------------------------------ Crescent Barrage
    static final float SEND = 9.6f, FLIGHT = 4.6f, GAP = 1.15f;
    /** Where the five wait round him, how large, how tilted, for which foe, and how far each swings out and up on its way; no two alike. */
    private static final float[][] FIVE = {{1.75f, 0.30f, -1.30f, 0.62f, 1.25f, 1, -2.6f, 0.5f}, {2.0f, 0.95f, -0.70f, 0.48f, 0.55f, 0, -1.9f, 1.7f}, {1.75f, 1.20f, 0.25f, 0.72f, -0.12f, 2, 0.8f, 2.6f}, {2.1f, 0.75f, 1.10f, 0.54f, -0.80f, 0, 2.2f, 1.2f}, {1.8f, -0.38f, 1.50f, 0.66f, -1.42f, 2, 3.0f, 0.1f}};
    private static final float[] FAR_X = {9, 7, 7.6f}, FAR_Z = {0, -2.9f, 3.1f}, FOE_X = new float[3], FOE_Y = new float[3], FOE_Z = new float[3], P = new float[3], Q = new float[3];
    /** Violet for about a second: from the moment they are all there until the last has struck. */
    public static float volley(float t) { return smooth((t - 6) / 3) * (1 - smooth((t - 18.5f) / 4.5f)); }
    /** The way of one of them; beyond 1 it flies straight on. */
    private static void path(float[] b, float g, float[] o) {
        int f = (int) b[5]; float tx = FOE_X[f], ty = FOE_Y[f], tz = FOE_Z[f], cx = mix(b[0], tx, 0.5f), cy = mix(b[1], ty, 0.5f) + b[7], cz = mix(b[2], tz, 0.5f) + b[6], e = Math.min(1, g), a = (1 - e) * (1 - e), c = 2 * e * (1 - e), d = e * e, on = Math.max(0, g - 1) * 2;
        o[0] = a * b[0] + c * cx + d * tx + on * (tx - cx); o[1] = a * b[1] + c * cy + d * ty + on * (ty - cy) * 0.3f; o[2] = a * b[2] + c * cz + d * tz + on * (tz - cz);
    }
    /** One flying cut: a bent wedge as thick as a hand, white-hot where it cuts, black behind, burning at its back; torn = how much of it is gone, from the tail. */
    private static void crescent(MagicMesh m, float t, float x, float y, float z, float fx, float fy, float fz, float tilt, float H, float torn, int salt, float speed) {
        float l = Math.max(1e-3f, len(fx, fy, fz)); fx /= l; fy /= l; fz /= l; float g = Math.max(0.05f, len(fx, 0, fz)), rx = -fz / g, rz = fx / g, ux = -fy * rz, uy = fx * rz - fz * rx, uz = fy * rx; if (uy < 0) { ux = -ux; uy = -uy; uz = -uz; }
        float ca = cos(tilt), sa = sin(tilt), wx = ux * ca + rx * sa, wy = uy * ca, wz = uz * ca + rz * sa, nx = rx * ca - ux * sa, ny = -uy * sa, nz = rz * ca - uz * sa, bx = fx * 0.62f + nx * 0.78f, by = fy * 0.62f + ny * 0.78f, bz = fz * 0.62f + nz * 0.78f, dx = by * wz - bz * wy, dy = bz * wx - bx * wz, dz = bx * wy - by * wx, lo = -1.35f + 2.6f * torn, left = 1 - smooth((torn - 0.75f) / 0.25f);
        for (int i = 0; i <= 14; i++) { float a = mix(lo, 1.35f, i / 14f), c = cos(a), s = sin(a), px = x + (wx * s * 1.15f + bx * (c - 0.55f)) * H, py = y + (wy * s * 1.15f + by * (c - 0.55f)) * H, pz = z + (wz * s * 1.15f + bz * (c - 0.55f)) * H, w = 0.42f * H * (float) Math.sqrt(Math.max(0, cos(a * 1.16f))), q = -0.10f * H, e = q - w; no(m, px - (wx * s + bx * c) * q, Math.max(FLOOR, py - (wy * s + by * c) * q), pz - (wz * s + bz * c) * q, .5f, .5f, alpha(GLOW, 0)); no(m, px, Math.max(FLOOR, py), pz, .5f, .5f, alpha(GLOW, 0.75f * left)); no(m, px + (wx * s + bx * c) * e * 0.6f, Math.max(FLOOR, py + (wy * s + by * c) * e * 0.6f), pz + (wz * s + bz * c) * e * 0.6f, .5f, .5f, alpha(DEEP, 0.4f * left)); no(m, px + (wx * s + bx * c) * e * 1.3f, Math.max(FLOOR, py + (wy * s + by * c) * e * 1.3f), pz + (wz * s + bz * c) * e * 1.3f, .5f, .5f, alpha(DEEP, 0)); } m.net(SOFT, false, 4);     /* violet round it */
        fire = true; for (int o = 0; o < 2; o++) for (int i = 0, n = m.some(6, 4); i < n; i++) { float a = mix(lo, 1.35f, 0.1f + 0.8f * frac(i * 0.618f + rnd(1, salt))), c = cos(a), s = sin(a), in = 0.30f * H * (float) Math.sqrt(Math.max(0, cos(a * 1.16f))), f = H * (0.45f + 0.75f * rnd(i, salt + 1)) * (0.7f + 0.8f * speed) * left; tongue(m, x + (wx * s * 1.15f + bx * (c - 0.55f)) * H - (wx * s + bx * c) * in, y + (wy * s * 1.15f + by * (c - 0.55f)) * H - (wy * s + by * c) * in, z + (wz * s * 1.15f + bz * (c - 0.55f)) * H - (wz * s + bz * c) * in, -bx * f * 0.55f - fx * f * speed, -by * f * 0.55f - fy * f * speed + 0.25f * f, -bz * f * 0.55f - fz * f * speed, 0.25f * f * (rnd(i, salt + 2) - 0.5f), H * (0.15f + 0.10f * rnd(i, salt + 3)), t, i, o == 0 ? GLOW : BLACK, left); } fire = false;
        for (int o = -1; o <= 1; o += 2) { for (int i = 0; i <= 14; i++) { float a = mix(lo, 1.35f, i / 14f), c = cos(a), s = sin(a), body = (float) Math.sqrt(Math.max(0, cos(a * 1.16f))), px = x + (wx * s * 1.15f + bx * (c - 0.55f)) * H, py = y + (wy * s * 1.15f + by * (c - 0.55f)) * H, pz = z + (wz * s * 1.15f + bz * (c - 0.55f)) * H, fat = 0.62f * H * body * (0.85f + 0.3f * rnd(i, salt + 4)), th = o * 0.10f * H * body;
                for (int j = 0; j < 5; j++) { float in = fat * (j == 0 ? 0 : j == 1 ? 0.07f : j == 2 ? 0.18f : j == 3 ? 0.55f : 1), d = th * (j == 0 ? 0 : j == 1 ? 0.35f : j == 2 ? 0.8f : j == 3 ? 1 : 0.3f); no(m, px - (wx * s + bx * c) * in + dx * d, Math.max(FLOOR, py - (wy * s + by * c) * in + dy * d), pz - (wz * s + bz * c) * in + dz * d, .5f, .5f, alpha(j == 0 ? 0xFFFFFFFF : j == 1 ? 0xFFD9B4FF : j == 2 ? (o > 0 ? GLOW : DEEP) : BLACK, left * (j == 4 ? 0 : 1))); } } m.net(SOFT, false, 5); }
    }
    /** He draws one wide circle over his head without haste, and at five places of it a piece of the cut stays standing in the air, black and white-hot at its edge. They wait and burn. He points, no more than that, and one after the other they leave, swing out wide, grow, go through whoever he meant and are torn apart behind him. */
    static void barrage(MagicMesh m, float t, float dur, float len, float p) {
        CastSite s = MagicArt.SITE; for (int i = 0; i < 3; i++) { int f = s.foes > 0 ? i % s.foes : -1; FOE_X[i] = f < 0 ? FAR_X[i] : s.x[f]; FOE_Y[i] = f < 0 ? -0.2f : s.y[f] + 0.68f * s.high[f]; FOE_Z[i] = f < 0 ? FAR_Z[i] : s.z[f]; }      // up to three of those who stand there
        plain(m, 1.5f); boolean own = own(m); float a0 = -2.0f, turn = clamp((t - 2.4f) / 5.2f), rag = smooth((t - 2.4f) / 1) * (1 - smooth((t - 7.0f) / 2.2f)), left = 1 - smooth((t - dur + 6) / 5);
        if (s.foes != 0) for (int c = 0; c < 5; c++) wound(m, t, t - SEND - GAP * c - FLIGHT, c, p, left);
        if (rag > 0) for (int o = 0; o < 3; o++) { float b = a0 + 6.6f * turn, l = 2.3f * Math.min(1, turn * 2.5f) * (0.35f + 0.65f * rag); for (int q = 0; q <= 16; q++) { float f = q / 16f, k = b - l * f, r = 1.45f + (o == 2 ? 0.17f : 0), w = (float) Math.pow(1 - f, 0.8f) * smooth(f * 9 + 0.2f) * rag; at(m, cos(k) * r, 0.66f + 0.10f * sin(k * 2), sin(k) * r, (o == 0 ? 0.42f : o == 1 ? 0.20f : 0.035f) * w, o == 0 ? alpha(GLOW, 0.5f * rag) : o == 1 ? alpha(BLACK, rag) : alpha(0xFFFFFFFF, rag * (1 - 0.6f * f))); } lash(m, o == 2); }     /* the way of the blade over his head */
        for (int c = 0; c < 5; c++) {
            float[] b = FIVE[c]; float born = t - 3.1f - 0.95f * c, go = t - SEND - GAP * c, g = Math.max(0, go / FLIGHT); if (born <= 0 || g > 1.45f) continue; float in = ease(born / 1.6f), g2 = g < 1 ? g * (0.55f + 0.45f * g) : 1 + (g - 1) * 0.8f;
            path(b, g2, P); path(b, g2 + 0.03f, Q); float fx = Q[0] - P[0], fy = Q[1] - P[1], fz = Q[2] - P[2], back = go < 0 ? 0.22f * smooth((go + 1.4f) / 1.2f) : 0, speed = smooth(g * 4); if (go < 0) { fx = 1; fy = 0.05f; fz = -0.12f * b[2]; }
            float bob = go < 0 ? 0.03f * sin(t * 0.8f + c * 2) : 0, a = a0 + 6.6f * clamp((0.7f + 0.95f * c) / 5.2f), H = p * b[3] * in * (1 + 1.25f * Math.min(1, g)) * (own ? 0.62f + 0.38f * Math.min(1, g) : 1);
            crescent(m, t, mix(cos(a) * 1.3f, P[0], in) - back, mix(0.7f, P[1], in) + bob, mix(sin(a) * 1.3f, P[2], in), fx, fy, fz, b[4] + 1.3f * (1 - in) + 1.1f * Math.min(1, g), H, clamp((g - 1) / 0.45f), 400 + 10 * c, speed);
            if (g > 0) for (int j = 0; j < 4; j++) { float w = 0.55f * H * (rnd(j, 401 + 10 * c) - 0.5f) * 2, l = 0.20f + 0.22f * rnd(j, 402 + 10 * c); for (int q = 0; q <= 8; q++) { float f = q / 8f; path(b, Math.max(0, g2 - 0.04f - l * f), P); at(m, P[0], Math.max(FLOOR, P[1] + w), P[2] + 0.5f * w, (j == 0 ? 0.035f : 0.10f) * sin(3.1416f * (0.06f + 0.9f * (1 - f) * (1 - f))) * smooth((1.45f - g) * 4), j == 0 ? 0xFFD9B4FF : BLACK); } lash(m, j == 0); }     /* streaks where it flew */
        }
    }
    /** What one of them leaves: the cut through the foe, white for a moment and then burning black, and a gash in the grass behind him with torn-up turf. */
    private static void wound(MagicMesh m, float t, float e, int c, float p, float left) {
        if (e <= 0) return; float[] b = FIVE[c]; int foe = (int) b[5]; float X = FOE_X[foe], Y = FOE_Y[foe], Z = FOE_Z[foe], A = b[4] + 1.1f, k = 1 - smooth((e - 0.8f) / 3.0f), L = 1.45f * p * ease(e / 0.8f), on = Math.max(0.1f, len(X, 0, Z)), dx = X / on, dz = Z / on;
        for (int i = 0; i <= 8; i++) { float f = i / 8f, d = 0.2f + 2.4f * f * ease(e / 2), w = 0.22f * sin(3.1416f * (0.05f + 0.9f * (float) Math.pow(f, 0.7f))), j = 0.10f * (rnd(i, 460 + c) - 0.5f) + 0.25f * (c % 2 * 2 - 1) * f; for (int s = -1; s <= 1; s++) m.node(X + dx * d - dz * (j + s * w), -1.47f, Z + dz * d + dx * (j + s * w), .5f, .5f, alpha(BLACK, s == 0 ? left : 0)); } m.net(SOFT, false, 3);
        for (int i = 0; i < 3; i++) { float s = i % 2 * 2 - 1, d = 0.7f + 0.65f * i, q = (e - 0.3f * i) / 1.8f; if (q <= 0) continue; YamiWound.turn = (float) Math.atan2(-dx * s, dz * s) + 1.5708f; slab(m, X + dx * d - dz * s * 0.24f, Z + dz * d + dx * s * 0.24f, -1, 0.20f + 0.1f * rnd(i, 470 + c), 0.30f + 0.15f * rnd(i, 471 + c), 0.7f * ease(q), i + c * 3, left); }
        for (int i = 0, n = m.some(4, 2); i < n; i++) { float a = TAU * rnd(i, 480 + c), v = 0.12f + 0.12f * rnd(i, 481 + c), s = 0.05f + 0.06f * rnd(i, 482 + c), y = Math.max(-1.44f + s, -1.35f + 0.26f * e - 0.026f * e * e), fly = Math.min(e, 10); clod(m, X + (dx * 0.8f + cos(a) * 0.6f) * v * fly + dx, y, Z + (dz * 0.8f + sin(a) * 0.6f) * v * fly + dz, s, i + Math.min(e, 10) * 0.4f, i % 2 == 0 ? TURF : EARTH, left); }
        if (k <= 0) return; fire = true; for (int o = 0; o < 2; o++) for (int i = 0, n = m.some(5, 3); i < n; i++) { float f = 1.5f * frac(i * 0.618f + 0.2f) - 0.75f, l = (0.35f + 0.6f * rnd(i, 490 + c)) * k * p; tongue(m, X - 0.1f * dx, Math.max(FLOOR, Y + cos(A) * f * L), Z + sin(A) * f * L, dx * l * 0.6f, l * 0.8f, dz * l * 0.6f + 0.2f * l, 0.2f * l, 0.16f * k, t, i, o == 0 ? GLOW : BLACK, k); } fire = false;
        for (int o = 0; o < 3; o++) { for (int q = 0; q <= 10; q++) { float f = q / 5f - 1, w = (1 - f * f) * k; at(m, X - 0.32f * dx + 0.25f * f * f * dx, Math.max(FLOOR, Y + cos(A) * L * f), Z - 0.32f * dz + sin(A) * L * f, (o == 0 ? 0.30f : o == 1 ? 0.13f : 0.05f * (1 - smooth(e / 2.5f))) * w, o == 0 ? alpha(GLOW, 0.6f * k) : o == 1 ? BLACK : 0xFFFFFFFF); } lash(m, o == 2); }
    }

    // ------------------------------------------------------------------ Dimension Slash: Equinox
    static final float FALL = 11, STANDS = 10;
    /** Violet for about a second round the cut; the tear itself then stands black in the daylight until the sword is home. */
    public static float solstice(float t) { return smooth((t - 4.5f) / 4) * (1 - smooth((t - 19) / 5)); }
    /** Both hands, the sword straight over his head: the dark runs off its point upwards until a thin torn line stands from the steel into the sky. One breath. Then it comes down, and the whole world is open from the grass to the sky, far wider than Dimension Slash; the ground splits all the way behind it. It burns while he puts the sword away, and at the click it only closes. */
    static void equinox(MagicMesh m, float t, float dur, float len, float p) {
        plain(m, 1.5f); YamiWound.look(-1.5708f); CLICK = YamiHand.click; boolean own = own(m); float u = t - FALL, S = p / 2.4f;
        CUT = 6.5f; if (t < 8) stance(m, t); CUT = FALL;
        float rise = ease((t - 5.0f) / 4.5f), gone = smooth((u + 0.1f) / 1.2f); if (rise > 0 && gone < 1) pillar(m, t, rise, 1 - gone, own);
        jolt = u > 0 ? sin(3.1416f * clamp((u - 0.3f) / 6)) : 0; YamiWound.ground(m, u * 0.95f, STANDS + 8, 1.3f * S);
        far(m, t, u, len, 1 - smooth((t - dur + 7) / 6));
        if (u > -0.2f && u < 3.6f) YamiWound.slash(m, u + 0.2f, 1.15f * S, STANDS * 0.8f);
        bow = 0.006f; float q = 1.55f * S * (1 - 0.58f * smooth((u - 7) / 7)), span = 27 * S;     /* it narrows soon, so that he sees past it */
        if (u > 1.4f) YamiWound.rift(m, t + 0.2f, STANDS, q, span); if (t > CLICK - 0.4f) YamiWound.shut(m, t - CLICK, dur - CLICK, STANDS, q, span);
        float k = smooth((u - 3.6f) / 3) * (1 - smooth((t - CLICK + 1.5f) / 1.5f)); if (k > 0) { fire = true; for (int o = 0; o < 2; o++) for (int i = 0, n = m.some(14, 9); i < n; i++) { float s = i % 2 * 2 - 1, h = 21 * (float) Math.pow(frac(i * 0.618f), 1.5f), l = (1.3f + 3.2f * rnd(i, 520) * rnd(i, 521)) * k * S; tongue(m, STANDS - 0.3f - 0.006f * h * h, FLOOR + h, s * q * 0.95f, -0.3f * l, l, s * l * (0.35f + 0.5f * rnd(i, 522)), 0.18f * l * (rnd(i, 523) - 0.5f), (0.35f + 0.35f * rnd(i, 524)) * S, t * 0.8f, i, o == 0 ? GLOW : BLACK, k); } fire = false; }     /* the large flames on its lips */
        bow = 0;
    }
    /** The thin torn line from the point of the raised sword up into the sky, and what runs up along it. */
    private static void pillar(MagicMesh m, float t, float k, float left, boolean own) {
        float[] h = YamiHand.hand, d = YamiHand.dir; float x = h[0] + d[0] * 0.7f, y = h[1] - 1.5f + d[1] * 0.7f, z = h[2] + d[2] * 0.7f, top = 34 * k;
        for (int o = 0; o < 3; o++) { for (int i = 0; i <= 22; i++) { float f = i / 22f, g = f * f, w = (0.10f + 0.55f * (float) Math.pow(f, 0.7f)) * (0.55f + 0.9f * rnd(i, 500)) * (1 - 0.95f * smooth((f - 0.75f) * 4) * (1 - k)) * left; at(m, x + 0.12f * sin(i * 0.9f), y + top * g, z + (0.10f + 0.6f * g) * sin(i * 0.8f + 0.5f) * k, w * (o == 0 ? 2.8f : o == 1 ? 1 : 0.10f), o == 0 ? alpha(GLOW, 0.55f * left) : o == 1 ? BLACK : alpha(VIOLET, 0.7f * left)); } lash(m, o == 2); }
        fire = true; for (int o = 0; o < 2; o++) for (int i = 0, n = m.some(24, 12); i < n; i++) { float q = frac(t * (0.05f + 0.04f * rnd(i, 502)) + rnd(i, 503)), g = q * q, l = (0.5f + 2.6f * q * (0.4f + 0.6f * rnd(i, 504))) * left, s = i % 2 * 2 - 1; tongue(m, x, y + top * g, z + s * 0.15f * q, -0.25f * l, l, s * l * (0.25f + 0.35f * rnd(i, 505)), 0.2f * l * s, (0.10f + 0.40f * q) * (0.7f + 0.5f * rnd(i, 506)), t, i, o == 0 ? GLOW : BLACK, left * smooth(q * 8 + 0.2f)); } fire = false;
    }
    /** The cut runs on through the ground behind the tear, as far as it reaches: one black line with violet in it, and heaved-up turf along it. */
    private static void far(MagicMesh m, float t, float u, float len, float left) {
        float run = clamp((u - 3.4f) / 3); if (run <= 0 || left <= 0) return; float a = STANDS + 7, b = mix(a, len, run);
        for (int o = 0; o < 2; o++) { for (int i = 0; i <= 18; i++) { float f = i / 18f, w = (o == 0 ? 0.9f : 0.32f) * (0.6f + 0.8f * rnd(i, 510)) * smooth((1 - f) * 6); for (int s = -1; s <= 1; s++) no(m, mix(a, b, f), -1.468f + 0.004f * o, s * w + 0.2f * (rnd(i, 511) - 0.5f), .5f, .5f, alpha(o == 0 ? GLOW : BLACK, s == 0 ? left * (o == 0 ? 0.5f : 1) : o == 0 ? 0 : 0.7f * left)); } m.net(SOFT, false, 3); }
        for (int i = 0, n = m.some(9, 5); i < n; i++) { float f = (i + 0.8f * rnd(i, 512)) / n, q = (u - 3.4f - 3 * f) / 2; if (q <= 0) continue; float s = i % 2 * 2 - 1; YamiWound.turn = 1.2f * (rnd(i, 513) - 0.5f); slab(m, mix(a, len, f), s * (0.5f + 0.5f * rnd(i, 514)), s, 0.6f + 0.5f * rnd(i, 515), 0.6f + 0.7f * rnd(i, 516), 0.8f * ease(q) * (0.6f + 0.5f * rnd(i, 517)), i, left); }
    }
}
