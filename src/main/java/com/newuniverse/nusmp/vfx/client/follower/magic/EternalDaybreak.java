package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Eternal Daybreak: a living sun climbs behind him, red on the horizon and white-gold when it stands, and holds the ground with eight soft shafts of light; every pulse that hurts runs down them. His halo, the half suns and the edge stay solid. */
final class EternalDaybreak {
    private static final int WHITE = 0xFFFFFBEA, PALE = 0xFFFFEDB0, SUN = 0xFFFFC840, ORANGE = 0xFFFF8420, RED = 0xFFE8401C, ROSE = 0xFFFF7A6A;
    private static final float R = 12, TAU = 6.2832f;

    private EternalDaybreak() {}

    static void draw(MagicMesh m, float t) {
        if (t >= 60) return;
        float rise = smooth((t - 3) / 17), end = smooth((t - 44) / 13), el = 0.02f + 0.86f * rise, sy = sin(el) * 10.2f - 0.6f * (1 - rise), sz = -cos(el) * 11.4f, r = (1.75f + 0.5f * rise) * ease(t / 6) * (1 - end) * (1 + 0.025f * sin(t * 0.45f)), warm = smooth(t / 15);
        field(m, t, end);
        sun(m, t, sy, sz, r, warm, end);
        for (int k = 0; k < 8; k++) shaft(m, t, k, sy, sz, r);
    }

    private static void sun(MagicMesh m, float t, float y, float z, float r, float warm, float end) {
        float on = clamp(t / 4) * (1 - smooth((t - 56) / 4)), fx = m.eye(0), fy = m.eye(1) - y, fz = m.eye(2) - z, last = sin(3.1416f * smooth((t - 47) / 12));
        int edge = blend(RED, ORANGE, warm), body = blend(ORANGE, SUN, warm);
        if (r > 0.05f) {
            m.halo(0, y, z, r, r * 4.6f, alpha(edge, 0.5f * on));
            m.orb(MOON, false, 0, y, z, r * 0.98f, t * 0.004f, blend(0xFFFF9A40, 0xFFFFE070, warm), EVEN, 28);
            m.globe(FLAME, true, 0, y, z, r, t * 0.006f, alpha(edge, 0.55f * on), EVEN);                                         // its surface boils
            m.light(0, y, z, r * 1.25f, body, 0.6f * on);
            m.ring(0.05f, r * 0.9f, alpha(WHITE, 0.5f * on)); m.ring(0.05f, r * 1.02f, alpha(WHITE, on)); m.ring(0, r * 1.2f, alpha(body, 0.72f * on)); m.ring(0, r * 1.7f, alpha(edge, 0.4f * on)); m.ring(0, r * 2.3f, alpha(ROSE, 0.03f * on));
            m.turned(FLAME, true, 0, y, z, fx, fy, fz, 28, 6, 1, -t * 0.022f, t * 0.005f, 0.14f, EVEN);
            m.ring(0, r * 0.99f, alpha(PALE, 0.8f * on)); m.ring(0, r * 1.35f, alpha(body, 0.3f * on)); m.ring(0, r * 3, alpha(edge, 0));
            m.turned(STREAK, true, 0, y, z, fx, fy, fz, 28, 2, 0.4f, -t * 0.01f, -t * 0.003f, 0, EVEN);                          // long fine rays
        }
        if (last > 0) { m.sprite(SPARK, true, 0, y, z, 5 * last, 0, alpha(PALE, last)); m.light(0, y, z, 2.2f * last, SUN, last); }      // it goes out in one last star
        for (int i = 0, n = m.some(26, 12); i < n; i++) {
            float e = (t - 45 - 5 * rnd(i, 1)) / 9;
            if (e <= 0 || e >= 1) continue;
            float a = i * 2.4f, u = 1 - 2 * (i + 0.5f) / n, w = (float) Math.sqrt(1 - u * u), d = 1.6f + 3.6f * ease(e), left = 1 - e;
            m.streak(SPARK, true, cos(a) * w * d, y + u * d - 2.5f * e * e, z + sin(a) * w * d, cos(a) * w * 0.8f * left, u * 0.8f * left, sin(a) * w * 0.8f * left, 0.14f * left, alpha(ORANGE, left), alpha(i % 3 == 0 ? WHITE : SUN, left));
        }
    }

    /** A shaft from the sun to one of the stones: a wide veil, a streaming body and a white thread. It opens downward like real light. */
    private static void shaft(MagicMesh m, float t, int k, float sy, float sz, float r) {
        int i = (k + 1) / 2;
        float a = -1.5708f + (k % 2 == 0 ? -1 : 1) * i * TAU / 8, c = cos(a), s = sin(a), b = ease((t - 14 - i * 1.4f) / 5), cut = smooth((t - 42 - i * 0.6f) / 6);
        if (b <= 0 || cut >= 1) return;
        float ex = c * (R - 0.3f), ey = 0.55f, ez = s * (R - 0.3f), dx = ex, dy = ey - sy, dz = ez - sz, l = (float) Math.sqrt(dx * dx + dy * dy + dz * dz), from = Math.min(l * 0.3f, r * 0.8f), to = from + (l - from) * b, on = (1 - cut) * (0.82f + 0.18f * sin(t * 0.3f + k * 2));
        dx /= l; dy /= l; dz /= l;
        for (int o = 0; o < 3; o++) {
            for (int q = 0; q <= 5; q++) { float f = q / 5f, g = mix(from, to, f); m.point(dx * g, sy + dy * g, sz + dz * g, o == 0 ? 0.55f + 0.75f * f : o == 1 ? 0.24f + 0.28f * f : 0.08f, alpha(o == 0 ? blend(SUN, ORANGE, 0.5f * f) : o == 1 ? SUN : WHITE, on * (o == 0 ? 0.36f : o == 1 ? 0.5f : 0.75f) * (q == 0 ? 0.5f : q == 5 && b < 1 ? 0 : 1 - 0.35f * f))); }
            m.ribbon(o == 1 ? STREAK : SOFT, true, o == 1 ? 1.6f : 0, o == 1 ? -t * 0.06f : 0.5f);
        }
        if (b >= 1) { m.sprite(SOFT, true, ex, ey, ez, 1.7f, 0, alpha(SUN, 0.5f * on)); m.sign(SOFT, true, ex, 0.06f, ez, 0, 1, 0, 2.3f, 0, alpha(ORANGE, 0.55f * on)); }
        for (int p = 0; p < 2; p++) {                                             // the pulse that runs down it, and the wave where it arrives
            float w = t - (p == 0 ? 18 : 32) - i * 0.6f, x = w / 5, e = (w - 4.6f) / 9;
            if (x > 0 && x < 1) { float g = mix(from, l, x); m.light(dx * g, sy + dy * g, sz + dz * g, 1.5f, ORANGE, 1); m.streak(LICK, true, dx * (g + 0.9f), sy + dy * (g + 0.9f), sz + dz * (g + 0.9f), -dx * 2.6f, -dy * 2.6f, -dz * 2.6f, 0.62f, WHITE, alpha(SUN, 0.9f)); }
            if (e > 0 && e < 1) { m.wave(ex, 0.12f, ez, 0, 1, 0, 2.6f, e, SUN); m.sprite(SPARK, true, ex, 0.9f, ez, 2.2f * (1 - e) * (1 - e), 0, alpha(PALE, 1 - e)); }
        }
    }

    /** Morning on the ground inside the ring, and warm motes that climb in it. */
    private static void field(MagicMesh m, float t, float end) {
        float on = smooth((t - 8) / 12) * (1 - end);
        if (on <= 0) return;
        m.ring(0, 1, alpha(SUN, 0.14f * on)); m.ring(0, 8, alpha(ORANGE, 0.2f * on)); m.ring(0, R, alpha(ORANGE, 0.3f * on)); m.ring(0, R + 0.8f, alpha(RED, 0));
        m.turned(SOFT, true, 0, 0.04f, 0, 0, 1, 0, 32, 0, 0, 0.5f, 0.5f, 0, EVEN);
        m.ring(0, R - 2.2f, alpha(SUN, 0)); m.ring(0, R - 0.3f, alpha(SUN, 0.5f * on)); m.ring(0, R + 0.1f, alpha(PALE, 0.4f * on));
        m.turned(FLAME, true, 0, 0.06f, 0, 0, 1, 0, 32, 10, 0.7f, -t * 0.012f, t * 0.002f, 0.1f, EVEN);
        for (int i = 0, n = m.some(36, 14); i < n; i++) { float f = frac(t * (0.012f + 0.012f * rnd(i, 11)) + rnd(i, 12)), a = i * 2.4f + t * 0.01f, q = 2 + 9 * rnd(i, 13); m.sprite(SPARK, true, cos(a) * q, 0.2f + 5 * f, sin(a) * q, 0.14f + 0.14f * rnd(i, 14), 0, alpha(i % 3 == 0 ? WHITE : SUN, on * sin(3.1416f * f))); }
    }
}
