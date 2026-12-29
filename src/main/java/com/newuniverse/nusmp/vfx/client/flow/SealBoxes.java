package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.flow.SealFlow.AMBER;
import static com.newuniverse.nusmp.vfx.client.flow.SealFlow.BRASS;
import static com.newuniverse.nusmp.vfx.client.flow.SealFlow.BRONZE;
import static com.newuniverse.nusmp.vfx.client.flow.SealFlow.CREAM;
import static com.newuniverse.nusmp.vfx.client.flow.SealFlow.GOLD;
import static com.newuniverse.nusmp.vfx.client.flow.SealFlow.RIM_GLOW;
import static com.newuniverse.nusmp.vfx.client.flow.SealFlow.ink;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * Sealing Magic that closes something in (owner: "either orb or boxes, not just chains by itself"): clear boxes with solid gold edges and seal script on their walls, and an orb with three bands of script.
 * After Secre's clear cube round the demon and the crossed rings of the Trinity Seal in the anime. The target stands at 0,0,0; {@code p} 1 = as tall as a player. Ticks.
 */
final class SealBoxes {
    private SealBoxes() {}
    private static final int WHITE = 0xFFFFFFFF;
    /** The axes of the box being drawn: three unit vectors. */
    private static final float[] M = new float[9];
    private static final float[] N = new float[3];

    private static void start() { for (int i = 0; i < 9; i++) M[i] = i % 4 == 0 ? 1 : 0; }
    /** Turns the box about one of its own axes. */
    private static void turn(int axis, float a) {
        int j = (axis + 1) % 3 * 3, k = (axis + 2) % 3 * 3; float c = cos(a), s = sin(a);
        for (int i = 0; i < 3; i++) { float u = M[j + i], v = M[k + i]; M[j + i] = c * u + s * v; M[k + i] = c * v - s * u; }
    }
    private static void node(MagicMesh m, float x, float y, float z, float a, float b, float c, float u, float v, int col) {
        m.node(x + M[0] * a + M[3] * b + M[6] * c, y + M[1] * a + M[4] * b + M[7] * c, z + M[2] * a + M[5] * b + M[8] * c, u, v, col);
    }
    private static void node(MagicMesh m, float x, float y, float z, int ax, float up, float u, float v, float tu, float tv, int col) {
        node(m, x, y, z, ax == 0 ? up : ax == 1 ? v : u, ax == 1 ? up : ax == 2 ? v : u, ax == 2 ? up : ax == 0 ? v : u, tu, tv, col);
    }

    /**
     * One clear box: walls of glass, script that runs round inside every wall, solid edges, a joint at every corner.
     * {@code grow} 0..1: the edges run out of the corners, then the walls fill; {@code heat} 0..1: how brightly it burns while it presses. At most 180 faces.
     */
    private static void box(MagicMesh m, float x, float y, float z, float half, float grow, float glass, float heat, float t, int ink, float left) {
        if (half < 0.03f || grow <= 0.02f || left <= 0.02f) return;
        boolean near = m.some(100, 30) >= 60;
        float edge = clamp(grow * 1.6f), fill = smooth((grow - 0.45f) / 0.55f) * left, bar = 0.012f + 0.014f * half, reach = half * edge;
        for (int f = 0; f < 6; f++) {
            int ax = f / 2; float d = f % 2 == 0 ? 1 : -1, nx = M[ax * 3] * d, ny = M[ax * 3 + 1] * d, nz = M[ax * 3 + 2] * d;
            float ex = m.eye(0) - x - nx * half, ey = m.eye(1) - y - ny * half, ez = m.eye(2) - z - nz * half, face = (nx * ex + ny * ey + nz * ez) / Math.max(0.01f, len(ex, ey, ez)), see = Math.abs(face), up = d * half;
            // the wall: thin in the middle, thicker to the rim and where you look along it; the side in the light is paler
            for (int a = 0; a < 4; a++) for (int b = 0; b < 4; b++) {
                float u = GLASS[a], v = GLASS[b], rim = Math.max(Math.abs(u), Math.abs(v));
                node(m, x, y, z, ax, up, u * half, v * half, 0.5f, 0.5f, alpha(blend(ink, CREAM, clamp(0.25f + 0.45f * ny + 0.5f * heat)), fill * glass * (0.13f + 0.22f * (1 - see) + (rim > 0.9f ? 0.20f : 0) + 0.25f * heat)));
            }
            m.net(SOFT, false, 4);
            // the script, one band along each side of the wall
            float in = 0.80f * half, h = 0.105f * half, run = t * 0.012f * d;
            for (int k = 0; k < 4 && fill > 0.03f && (face > 0 || glass > 0.9f); k++) {
                float w = k < 2 ? in : -in; boolean flat = k % 2 == 0;
                for (int c = 0; c < 4; c++) {
                    float s = c < 2 ? -1 : 1, o = w + (c % 2 == 0 ? -h : h), l = s * (in - h);
                    node(m, x, y, z, ax, up * 0.985f, flat ? l : o, flat ? o : l, (s * 0.5f + run) * (w > 0 ? 1 : -1), (c % 2 == 0) == (w > 0) ? 1 : 0, alpha(blend(GOLD, CREAM, 0.4f + 0.6f * heat), fill * (face > 0 ? 0.35f + 0.6f * clamp(face * 2) : 0.30f)));
                }
                m.net(RUNES_SEAL, true, 2);
            }
        }
        // twelve edges, each half of one growing out of its corner; solid, with light on them
        for (int ax = 0; ax < 3; ax++) for (int c = 0; c < 4; c++) {
            int j = (ax + 1) % 3, k = (ax + 2) % 3; float u = (c & 1) == 0 ? half : -half, v = (c & 2) == 0 ? half : -half;
            float cx = x + M[j * 3] * u + M[k * 3] * v, cy = y + M[j * 3 + 1] * u + M[k * 3 + 1] * v, cz = z + M[j * 3 + 2] * u + M[k * 3 + 2] * v;
            for (int end = -1; end <= 1; end += 2) {
                if (edge >= 1 && end > 0) break;
                float from = edge >= 1 ? -half : end * half, to = edge >= 1 ? half : end * (half - reach);
                if (near) for (int g = 0; g < 2; g++) {
                    int n = g == 0 ? j : k, o = g == 0 ? k : j; float ex = m.eye(0) - cx, ey = m.eye(1) - cy, ez = m.eye(2) - cz, s = M[n * 3] * ex + M[n * 3 + 1] * ey + M[n * 3 + 2] * ez >= 0 ? 1 : -1;
                    int col = alpha(blend(shade(BRONZE, BRASS, M[n * 3] * s, M[n * 3 + 1] * s, M[n * 3 + 2] * s), CREAM, clamp(0.10f + 0.8f * heat)), left);
                    for (int q = 0; q < 4; q++) { float l = q < 2 ? from : to, w = q % 2 == 0 ? -bar : bar; m.node(cx + M[ax * 3] * l + M[n * 3] * s * bar + M[o * 3] * w, cy + M[ax * 3 + 1] * l + M[n * 3 + 1] * s * bar + M[o * 3 + 1] * w, cz + M[ax * 3 + 2] * l + M[n * 3 + 2] * s * bar + M[o * 3 + 2] * w, 0.4f, 0.4f, col); }
                    m.net(MOON, false, 2);
                }
                for (int pass = near ? 0 : 1; pass < 2; pass++) {
                    for (int q = 0; q < 2; q++) { float l = q == 0 ? from : to, qx = cx + M[ax * 3] * l, qy = cy + M[ax * 3 + 1] * l, qz = cz + M[ax * 3 + 2] * l, ex = m.eye(0) - qx, ey = m.eye(1) - qy, ez = m.eye(2) - qz, e = pass == 0 ? 0 : 1.6f * bar / Math.max(0.1f, len(ex, ey, ez)); m.point(qx + ex * e, qy + ey * e, qz + ez * e, bar * (pass == 0 ? 4.5f + 3 * heat : 0.42f), alpha(pass == 0 ? RIM_GLOW : blend(BRASS, WHITE, 0.6f), left * (pass == 0 ? 0.26f + 0.35f * heat : 0.75f + 0.25f * heat))); }
                    m.ribbon(pass == 0 ? SOFT : RIBBON, true, 0, 0.5f);
                }
            }
        }
        if (near) for (int c = 0; c < 8; c++) {
            float a = (c & 1) == 0 ? half : -half, b = (c & 2) == 0 ? half : -half, d = (c & 4) == 0 ? half : -half, s = bar * 1.75f;
            float px = x + M[0] * a + M[3] * b + M[6] * d, py = y + M[1] * a + M[4] * b + M[7] * d, pz = z + M[2] * a + M[5] * b + M[8] * d, ex = m.eye(0) - px, ey = m.eye(1) - py, ez = m.eye(2) - pz;
            for (int ax = 0; ax < 3; ax++) {
                float g = M[ax * 3] * ex + M[ax * 3 + 1] * ey + M[ax * 3 + 2] * ez >= 0 ? 1 : -1; int col = alpha(blend(shade(BRONZE, BRASS, M[ax * 3] * g, M[ax * 3 + 1] * g, M[ax * 3 + 2] * g), CREAM, clamp(0.3f + heat)), left);
                for (int q = 0; q < 4; q++) node(m, px, py, pz, ax, g * s, (q & 1) == 0 ? -s : s, (q & 2) == 0 ? -s : s, 0.4f, 0.4f, col);
                m.net(MOON, false, 2);
            }
        }
    }
    private static final float[] GLASS = {-1, -0.84f, 0.84f, 1};
    private static int tone(int k) { return k == 0 ? GOLD : k == 1 ? blend(GOLD, CREAM, 0.45f) : AMBER; }

    /** Box {@code k} of three: turned an eighth about its own axis, so that the three together make one star of many points. {@code loose} 1..0: still tumbling on its own .. locked into the others. */
    private static void three(int k, float yaw, float loose) {
        start(); turn(1, yaw); turn(2, 0.20f); turn((k + 1) % 3, loose * (1.5f + 0.5f * k)); turn(k, PI / 4 + loose * 2.2f * (k == 1 ? -1 : 1));
    }

    // ------------------------------------------------------------------ Trinity Seal
    /** Three boxes come down over the target one after the other, tumble into each other and lock into one star; it is pressed together in three jerks, the third one crushes it to a point (tick 24, the moment of the blow) and what it held is gone. */
    static void trinity(MagicMesh m, float t, float dur, float p, int look) {
        if (t < 0 || t >= dur) return;
        ink(look);
        float hit = 24, h = t - hit;
        if (h < 0) {
            float one = ease((t - 13) / 2), two = ease((t - 17) / 2), last = clamp((t - 20.5f) / 3.5f); last = last * last;
            float half = p * mix(mix(mix(1.24f, 1.02f, one), 0.80f, two), 0.05f, last), press = Math.max(Math.max(jerk(t, 13), jerk(t, 17)), last), shake = 0.025f * p * press;
            float x = shake * sin(t * 7.1f), z = shake * cos(t * 5.3f);
            m.sign(SOFT, true, 0, 0.03f, 0, 0, 1, 0, 2.0f * p, 0, alpha(AMBER, 0.30f * smooth(t / 6)));
            m.sigil(SIGIL_SEAL, 0, 0.06f, 0, 0, 1, 0, 1.75f * p, t * 0.03f, 0.02f, clamp(t / 9), 0, GOLD, alpha(CREAM, 0.9f));
            for (int k = 0; k < 3; k++) {
                float in = clamp((t - 2.0f * k) / (12 - 2.0f * k)), loose = 1 - smooth(in), y = p * (mix(1.18f, 0.92f, last) + 1.5f * loose * loose);
                three(k, 0.4f + 0.035f * t + 2.4f * last * last, loose);
                box(m, x, y, z, half * (1 + 0.30f * loose), clamp((t - 2.0f * k) / 7), 0.8f, press * 0.8f, t, tone(k), 1);
            }
            float lock = jerk(t, 12); m.light(0, 1.1f * p, 0, p * (1.2f + 0.6f * lock), GOLD, 0.25f * smooth((t - 6) / 6) + 0.6f * lock + 0.5f * last);
            for (int j = 0; j < 2; j++) { float w = (t - (j == 0 ? 13 : 17)) / 5; if (w > 0 && w < 1) sparks(m, 0, 1.1f * p, 0, 1.5f * p, w, 12, 40 + j, CREAM, AMBER); }
            // the power it holds is dragged into the middle
            for (int i = 0, n = m.some(30, 12); i < n; i++) { float k = frac(t * (0.05f + 0.07f * last) + rnd(i, 1)), o = 1 - k, r = 1.9f * p * o, on = smooth((t - 9) / 5) * smooth(k * 5); if (on > 0.02f) m.streak(SPARK, true, way(i, n, 0) * r, 1.05f * p + way(i, n, 1) * r * 0.7f, way(i, n, 2) * r, -way(i, n, 0) * 0.35f * p * o, -way(i, n, 1) * 0.25f * p * o, -way(i, n, 2) * 0.35f * p * o, 0.04f * p, alpha(AMBER, 0), alpha(CREAM, on)); }
            return;
        }
        // crushed: a star no larger than a fist that burns white, spins and is gone; one thin ring, and what is left of it is drawn into the point and vanishes
        float left = 1 - smooth((t - dur + 6) / 6), y = 0.92f * p, f = clamp(1 - h / 5), tiny = 0.17f * p * (1 - smooth((h - 1.5f) / 5.5f)), e = clamp(h / 12);
        for (int k = 0; k < 3 && tiny > 0.02f; k++) { three(k, 2.8f + 0.9f * h, 0); box(m, 0, y, 0, tiny, 1, 0, 1, t, tone(k), 1); }
        m.light(0, y, 0, 2.4f * p * f, GOLD, 0.8f * f); m.light(0, y, 0, 0.7f * p * (1 - smooth((h - 3) / 5)), GOLD, 0.9f);
        ripple(m, 0, y, 0, 0, 1, 0, 2.2f * p, h / 8, CREAM);
        sparks(m, 0, y, 0, 1.7f * p, e, 34, 91, CREAM, AMBER);
        float gone = clamp((h - 7) / 3);                                                    // the point itself: a last glint
        if (h > 5 && h < 11) for (int k = 0; k < 2; k++) { float g = 1 - Math.abs(h - 8) / 3, l = p * (k == 0 ? 0.75f : 0.45f) * g; m.streak(SPARK, true, k == 0 ? 0 : 0, y - (k == 0 ? l : 0.02f), 0, 0, k == 0 ? 2 * l : 0.04f, 0, 0.05f * p, alpha(CREAM, g), alpha(CREAM, g)); m.light(0, y, 0, 0.35f * p * g, WHITE, g * (1 - 0.5f * gone)); }
        for (int i = 0, n = m.some(16, 6); i < n; i++) { float k = clamp(h / 15 - 0.3f * rnd(i, 5)), a = i * 2.4f, o = (0.1f + 0.5f * rnd(i, 2)) * p; if (k > 0) m.streak(SPARK, true, cos(a) * o, y + (2.0f * k - 0.3f) * p, sin(a) * o, 0, 0.22f * p, 0, 0.035f * p, alpha(AMBER, 0), alpha(CREAM, left * smooth(k * 6) * (1 - k))); }
    }
    private static float jerk(float t, float at) { return t < at - 0.5f ? 0 : clamp(1 - (t - at) / 3) * clamp((t - at + 0.5f) * 2); }

    // ------------------------------------------------------------------ Sealing Barrier
    /** A barrier like the bubble of Time Stasis, in the colours of the seal: a clear ball closes from the ground over the one it guards, and three solid chains are thrown round it, cross each other and pull tight. */
    static void ward(MagicMesh m, float t, float dur, float p, int look) {
        if (t < 0 || t >= dur) return;
        ink(look);
        float end = smooth((t - dur + 11) / 11), left = 1 - end, close = ease(t / 11), lock = jerk(t, 20), r = 0.86f * p * (1 + 0.006f * sin(t * 0.13f)) * (1 + 0.10f * end), y = 1.0f;
        m.sign(SOFT, true, 0, 0.03f, 0, 0, 1, 0, 1.3f * p, 0, alpha(AMBER, 0.22f * smooth(t / 6) * left));
        m.sigil(SIGIL_SEAL, 0, 0.06f, 0, 0, 1, 0, 1.0f * p, t * 0.012f, 0.02f, clamp(t / 10), end, GOLD, alpha(CREAM, 0.9f));
        boolean in = len(m.eye(0), m.eye(1) - y, m.eye(2)) < r;                                 // from inside: only the thin tint of the ball
        glass(m, y, r, close, lock, left, in);
        for (int k = 0; k < 3; k++) {
            float go = ease((t - 7 - 2.5f * k) / 9), a0 = 0.6f + TAU * k / 3, lean = LEAN, nx = sin(lean) * cos(a0), ny = cos(lean), nz = sin(lean) * sin(a0), R = r * (1.05f + 0.25f * (1 - go) + 0.25f * end) + 0.02f * k; if (go < 0.05f || left < 0.03f) continue;
            axes(nx, ny, nz); int n = 40; float g0 = F[3], g1 = F[4], g2 = F[5], h0 = F[6], h1 = F[7], h2 = F[8];
            for (int i = 0; i < n; i++) { float a = a0 + TAU * go * i / (n - 1), c = cos(a) * R, s = sin(a) * R; X[i] = g0 * c + h0 * s; Y[i] = Math.max(0.09f, y + g1 * c + h1 * s); Z[i] = g2 * c + h2 * s; }
            if (lock > 0) { for (int i = 0; i < n; i += 2) m.point(X[i], Y[i], Z[i], 0.16f, alpha(RIM_GLOW, left * 0.55f * lock)); m.ribbon(SOFT, true, 0, 0.5f); }
            chain(m, n, 0.105f, 31, BRONZE, BRASS, CREAM, frac(t * 0.02f + k * 0.33f), 0.5f * lock, left);
        }
        // a lock hangs where two chains cross
        float fall = 1 - ease((t - 15) / 5), o = 1.17f * r;
        for (int k = 0; k < 3 && t > 15 && end < 0.5f; k++) {
            float a = 0.6f + TAU * (k + 0.5f) / 3, x = -cos(a) * CROSS_OUT * o, z = -sin(a) * CROSS_OUT * o; if (m.some(100, 30) < 60 || !in && x * m.eye(0) + z * m.eye(2) < 0 || len(m.eye(0) - x, m.eye(1) - y - o * CROSS_UP, m.eye(2) - z) < 1.2f) continue;
            SealFlow.lock(m, x, y + o * CROSS_UP - 0.34f + 0.8f * fall, z, 0.21f, 0.14f * sin(t * 0.5f + k) * (lock + 0.1f), t < 20 ? 1 : 1 - ease((t - 20) / 1.5f), smooth((t - 15) / 3), 0.35f + 0.65f * lock, BRONZE, BRASS, blend(BRASS, WHITE, 0.45f), blend(BRASS, 0xFFC8D0DC, 0.6f), GOLD);
        }
        if (lock > 0) m.halo(0, y, 0, r * 0.98f, r * 1.25f, alpha(GOLD, 0.55f * lock));
        float w = (t - 20) / 9; if (w > 0 && w < 1) { ripple(m, 0, 0.08f, 0, 0, 1, 0, 1.5f * p, w, GOLD); sparks(m, 0, y, 0, r, w, 18, 51, CREAM, AMBER); }
        for (int i = 0, n = m.some(14, 5); i < n; i++) { float k = frac(t * 0.018f + rnd(i, 1)), a = i * 2.4f, d = p * (0.90f + 0.2f * rnd(i, 2)); m.streak(SPARK, true, cos(a) * d, 0.1f + 2.4f * k, sin(a) * d, 0, 0.16f, 0, 0.05f, alpha(AMBER, 0.4f * left * (1 - k)), alpha(CREAM, left * smooth(k * 6) * smooth((1 - k) * 4))); }
    }

    /** How far the three chains lean, and where two of them cross on a ball of radius 1. */
    private static final float LEAN = 0.80f, CROSS_UP = 0.458f, CROSS_OUT = 0.889f;

    /** A clear ball that closes upwards out of the ground: clear in the middle, coloured along its outline, a bright lip while it closes, one soft light on its upper left. */
    private static void glass(MagicMesh m, float cy, float r, float close, float lock, float left, boolean in) {
        float top = PI * close, foot = (float) Math.acos(clamp(cy / r)); if (top <= foot + 0.02f) return;
        for (int pass = in ? 1 : 0; pass < 2; pass++) {
            int n = pass == 0 ? m.some(10, 6) : 5; for (int i = 0; i <= n; i++) { float g = mix(foot, top, i / (float) n); m.ring(-cos(g) * r, Math.max(0.001f, sin(g) * r), pass == 0 ? alpha(GOLD, (0.80f + 0.2f * lock) * left) : alpha(blend(GOLD, CREAM, 0.5f), (0.15f + 0.12f * lock) * left)); }
            m.turned(SOFT, false, 0, cy, 0, 0, 1, 0, 26, 0, 0, 0.5f, 0.5f, 0, pass == 0 ? RIM : EVEN);
        }
        if (close < 0.98f) { float q = Math.max(0.02f, sin(top) * r), y = -cos(top) * r; m.ring(y - 0.10f, q * 1.004f, alpha(CREAM, 0)); m.ring(y, q, alpha(CREAM, left)); m.ring(y + 0.05f, q * 0.98f, alpha(CREAM, 0)); m.turned(SOFT, true, 0, cy, 0, 0, 1, 0, 30, 0, 0, 0.5f, 0.5f, 0, EVEN); }
        axes(m.eye(0), m.eye(1) - cy, m.eye(2)); float up = F[7] < 0 ? -1 : 1, lit = left * clamp((close - 0.75f) * 5), a = -0.40f, b = 0.44f * up, c = 0.80f;
        for (int k = 0; k < 2; k++) m.sprite(SOFT, true, (F[0] * c + F[3] * a + F[6] * b) * r, cy + (F[1] * c + F[4] * a + F[7] * b) * r, (F[2] * c + F[5] * a + F[8] * b) * r, r * (k == 0 ? 0.34f : 0.14f), 0, alpha(k == 0 ? CREAM : WHITE, lit * (k == 0 ? 0.35f : 0.8f)));
    }

    // ------------------------------------------------------------------ Grand Seal, Forbidden Seal Art
    /** One clear box shuts round the target, holds it, and goes out. */
    static void one(MagicMesh m, float t, float dur, float p, int look) {
        if (t < 0 || t >= dur) return;
        ink(look);
        float end = smooth((t - dur + 9) / 9), left = 1 - end, shut = ease((t - 7) / 4), snap = jerk(t, 11), half = p * mix(1.30f, 1.02f, shut) * (1 - 0.15f * end);
        m.sigil(SIGIL_SEAL, 0, 0.06f, 0, 0, 1, 0, 1.6f * p, t * 0.02f, 0.02f, clamp(t / 8), end, GOLD, alpha(CREAM, 0.95f));
        start(); turn(1, 0.35f + 0.9f * (1 - shut) + t * 0.004f);
        box(m, 0, half + 0.05f, 0, half, clamp(t / 8), 1, 0.9f * snap + 0.15f * clamp(sin(t * 0.13f) * 3 - 2), t, GOLD, left);
        if (snap > 0) m.light(0, p, 0, 1.8f * p, GOLD, 0.6f * snap);
        float w = (t - 11) / 9; if (w > 0 && w < 1) { ripple(m, 0, 0.08f, 0, 0, 1, 0, 2.4f * p, w, GOLD); sparks(m, 0, p, 0, 1.6f * p, w, 18, 51, CREAM, AMBER); }
        if (end > 0) sparks(m, 0, p, 0, 1.3f * p, end, 24, 77, CREAM, AMBER);
    }

    // ------------------------------------------------------------------ Seal
    /** An orb shuts round the target: a clear ball, and three bands of script that cross each other round it, as the rings of the Trinity Seal do in the anime. */
    static void orb(MagicMesh m, float t, float dur, float p, int look) {
        if (t < 0 || t >= dur) return;
        ink(look);
        float end = smooth((t - dur + 9) / 9), left = 1 - end, shut = ease((t - 6) / 5), snap = jerk(t, 11), r = p * mix(1.75f, 1.22f, shut) * (1 - 0.12f * end), y = 1.0f * p, on = smooth((t - 3) / 6) * left;
        m.sigil(SIGIL_SEAL, 0, 0.06f, 0, 0, 1, 0, 1.6f * p, t * 0.02f, 0.02f, clamp(t / 8), end, GOLD, alpha(CREAM, 0.95f));
        glass(m, y, r * 0.97f, clamp((t - 2) / 9), snap, left, false);
        for (int k = 0; k < 3; k++) {
            float g = ease((t - 1.5f * k) / 9), a = TAU * k / 3 + t * 0.012f, lean = 0.95f + 0.7f * (1 - shut), nx = sin(lean) * cos(a), ny = cos(lean), nz = sin(lean) * sin(a), way = k == 1 ? -1 : 1; if (g < 0.04f) continue;
            TimeFlow.strip(m, 0, RUNES_SEAL, true, 16, GOLD, CREAM, 0, y, 0, nx, ny, nz, r * 1.03f, r * 1.03f, 0, way * t * 0.03f, g, 0.13f * p, 32, 0, left, 0.45f * snap);
            if (g > 0.99f && m.some(100, 30) >= 60) for (int d = -1; d <= 1; d += 2) hoop(m, nx * d * 0.17f * p, y + ny * d * 0.17f * p, nz * d * 0.17f * p, nx, ny, nz, r * 1.02f, 0.022f * p, 0.022f * p, 0, 24, BRONZE, blend(BRASS, CREAM, snap), left);
        }
        m.light(0, y, 0, 1.7f * p, GOLD, 0.12f * on + 0.6f * snap);
        float w = (t - 11) / 9; if (w > 0 && w < 1) { ripple(m, 0, 0.08f, 0, 0, 1, 0, 2.4f * p, w, GOLD); sparks(m, 0, y, 0, 1.6f * p, w, 18, 51, CREAM, AMBER); }
        if (end > 0) sparks(m, 0, y, 0, 1.3f * p, end, 24, 77, CREAM, AMBER);
    }
}
