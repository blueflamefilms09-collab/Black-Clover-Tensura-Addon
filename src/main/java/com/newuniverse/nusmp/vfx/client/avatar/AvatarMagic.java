package com.newuniverse.nusmp.vfx.client.avatar;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** The avatar skill's own magic: threads of soul light. Everything is made of the same few parts: a thread, a stream of threads, a loom ring, a door of threads, a burst. No allocation per frame. */
final class AvatarMagic {
    static final int LOOM = SIGIL_LOOM, TWINS = SIGIL_TWINS, SELVES = SIGIL_SELVES;
    static final int SOUL = 0xFF39E6D2, PALE = 0xFFD8FFF8, GOLD = 0xFFFFC04A, WHITE = 0xFFFFF8EC, DEEP = 0xFF14607E, VOID = 0xFF060B14;
    /** one colour for each avatar */
    static final int[] SELF = {0xFF39E6D2, 0xFFFF8A3C, 0xFFA066FF, 0xFF7BE64A, 0xFFFF5C9A};
    static final float TAU = 6.2832f, PI = 3.1416f;
    private AvatarMagic() {}
    /** How high the ground is where the next door, burst or pillar stands (render thread; set by the scene). */
    static float ground;

    /** A thread from one place to another, drawn as far as {@code run} (0..1) and let go from its beginning by {@code gone}; it hangs by {@code sag} and trembles. */
    static void thread(MagicMesh m, float t, int seed, float ax, float ay, float az, float bx, float by, float bz, float sag, float half, float run, float gone, int argb) {
        if (run <= gone) return;
        float q = rnd(seed, 5) * TAU, l = 0.05f + 0.05f * rnd(seed, 6);
        half *= 0.62f;
        int n = m.some(24, 8);
        for (int q0 = 0; q0 <= n; q0++) {
            float i = q0 * 24f / n, f = mix(gone, run, i / 24f), b = sin(f * PI), w = l * b * sin(f * 6 + t * 0.35f + q);
            m.point(mix(ax, bx, f) + w, mix(ay, by, f) - sag * b + w * 0.6f, mix(az, bz, f) - w, half * (0.5f + 0.5f * b + (run < 1 && i > 20 ? 0.25f : 0)), alpha(argb, clamp(i * 0.5f) * (run < 1 ? 1 : clamp((24.8f - i) * 0.5f))));
        }
        m.ribbon(RIBBON, true, 2.2f, -t * 0.09f);
        if (run < 1 && run > 0.02f) m.sprite(SPARK, true, mix(ax, bx, run), mix(ay, by, run) - sag * sin(run * PI), mix(az, bz, run), half * 5, t * 0.2f, WHITE);
    }

    /** A river of souls along an arc: threads wound round a core of flowing light. {@code head} and {@code tail} 0..1 say which part of the way is lit. */
    static void stream(MagicMesh m, float t, float ax, float ay, float az, float bx, float by, float bz, float rise, float thick, float head, float tail, int argb, int turns) {
        if (head <= tail + 0.01f) return;
        float dx = bx - ax, dz = bz - az, l = Math.max(0.1f, (float) Math.sqrt(dx * dx + dz * dz)), sx = -dz / l, sz = dx / l;
        for (int k = 0; k < m.some(5, 1); k++) {
            for (int i = 0, n = m.some(20, 7); i <= n; i++) {
                float s = i / (float) n, f = mix(tail, head, s), b = sin(f * PI), w = k * TAU / 4 + f * turns * TAU - t * 0.22f, r = k == 0 ? 0 : thick * (0.35f + 0.9f * b) * (1 + 0.25f * sin(f * 11 + k));
                m.point(mix(ax, bx, f) + sx * cos(w) * r, mix(ay, by, f) + rise * b + sin(w) * r, mix(az, bz, f) + sz * cos(w) * r, (k == 0 ? thick * 1.15f : thick * 0.17f) * (0.25f + 0.75f * sin(PI * clamp(s * 0.94f + 0.05f))), alpha(k == 0 ? argb : k % 2 == 0 ? blend(argb, WHITE, 0.75f) : blend(argb, WHITE, 0.3f), clamp(s * 4) * clamp((1 - s) * 7 + 0.25f)));
            }
            m.ribbon(k == 0 ? FLAME : RIBBON, true, k == 0 ? 2.6f : 3.2f, -t * (0.12f + 0.03f * k));
        }
        for (int i = 0; i < m.some(14, 3); i++) { float f = mix(tail, head, frac(rnd(i, 11) + t * 0.035f)), w = i * 2.4f + t * 0.1f, r = thick * (1 + 1.6f * rnd(i, 12)); m.sprite(SPARK, true, mix(ax, bx, f) + sx * cos(w) * r, mix(ay, by, f) + rise * sin(f * PI) + sin(w) * r, mix(az, bz, f) + sz * cos(w) * r, 0.06f + 0.10f * rnd(i, 13), i, blend(argb, WHITE, rnd(i, 14))); }
    }

    /** Light drawn in from all round to one place, along curls. */
    static void gather(MagicMesh m, float t, float x, float y, float z, float far, float on, int n, int argb) {
        if (on <= 0.01f) return;
        for (int i = 0; i < m.some(n, 2); i++) {
            float v = frac(t * 0.055f + rnd(i, 21)), g0 = i * 2.4f, up = (rnd(i, 22) - 0.4f) * 1.7f;
            for (int q = 0; q <= 6; q++) { float f = clamp(v - 0.045f * q), d = far * (1 - f) * (1 - f), g = g0 + 2.4f * f; m.point(x + cos(g) * d, y + up * d, z + sin(g) * d, 0.045f * sin(PI * clamp(q / 6f * 0.8f + 0.12f)) * (0.6f + far * 0.15f), alpha(i % 3 == 0 ? WHITE : argb, on * sin(PI * v) * (1 - q / 7f))); }
            m.ribbon(RIBBON, true, 0.8f, i * 0.2f);
        }
    }

    /** Two rings of light round a body where it is being woven, with threads running off them. */
    static void loomRing(MagicMesh m, float t, float x, float y, float z, float r, float on, int argb) {
        if (on <= 0.01f) return;
        for (int k = 0; k < 3; k++) {
            for (int q = 0, n = m.some(32, 14); q <= n; q++) { float a = q / (float) n * TAU * 1.25f + t * (0.30f - 0.07f * k) * (k == 1 ? -1 : 1), f = q / (float) n; m.point(x + cos(a) * r * (1 + 0.16f * k), y + (k - 1) * 0.10f + 0.07f * sin(a * 2 + t * 0.2f), z + sin(a) * r * (1 + 0.16f * k), (0.055f - 0.01f * k) * sin(PI * clamp(f * 0.96f + 0.02f)), alpha(k == 0 ? blend(argb, WHITE, 0.6f) : argb, 0.9f * on)); }
            m.ribbon(RIBBON, true, 5, -t * 0.12f);
        }
        m.ring(-0.05f, r * 0.7f, alpha(argb, 0)); m.ring(0, r * 1.05f, alpha(argb, 0.8f * on)); m.ring(0.03f, r * 1.8f, alpha(argb, 0));
        m.turned(FLAME, true, x, y, z, 0, 1, 0, 20, 4, 0.7f, t * 0.05f, t * 0.03f, 0.3f, EVEN);
    }

    /** A ring of light running over the ground: a thin bright line that draws a net of soul threads after it. {@code open} 0..1 from birth to gone. */
    static void ripple(MagicMesh m, float x, float y, float z, float r, float open, int argb) {
        int n = m.some(30, 16);                                                                 // flat rings only: every wave of the avatars runs over the ground
        float out = r * (1 - (1 - open) * (1 - open)), left = 1 - open * open;
        m.ring(0, out * 0.55f, alpha(argb, 0)); m.ring(0, out * 0.93f, alpha(argb, left)); m.ring(0, out, alpha(argb, 0.5f * left));
        m.turned(MagicMesh.WEAVE, true, x, y, z, 0, 1, 0, n, 9, 0.8f, open * 0.3f, 0, 0.2f, EVEN);
        for (int q = 0; q <= n; q++) { float a = q / (float) n * TAU; m.point(x + cos(a) * out, y + 0.02f, z + sin(a) * out, (0.035f + 0.012f * out) * (1 - 0.6f * open), alpha(blend(argb, WHITE, 0.3f), left)); }
        m.ribbon(RIBBON, true, 6, open);
    }

    /** What is set free all at once: waves on the ground and round it, long tongues of light, sparks. {@code open} 0..1. */
    static void burst(MagicMesh m, float t, float x, float y, float z, float r, float open, int a, int b) {
        if (open <= 0 || open >= 1) return;
        ripple(m, x, ground + 0.06f, z, r, open, a); ripple(m, x, ground + 0.12f, z, r * 0.62f, clamp(open * 1.25f), b);
        float o = ease(open), left = (1 - open) * (1 - open);
        for (int i = 0; i < m.some(16, 4); i++) { float g = i * 2.4f, e = (rnd(i, 31) - 0.25f) * 1.3f, c = cos(e), d = r * (0.35f + 0.5f * rnd(i, 32)), s = d * o, l = d * 0.55f * (1 - open * 0.6f); for (int q = 0; q <= 8; q++) { float k = q / 8f, w = g + 0.55f * k * (i % 2 == 0 ? 1 : -1) + open, d2 = s + l * k - 0.4f * l; m.point(x + cos(w) * c * d2, y + sin(e) * d2 + 0.12f * r * k * k * open, z + sin(w) * c * d2, 0.030f * r * sin(PI * clamp(k * 0.94f + 0.05f)) * (1 - 0.6f * open), alpha(i % 3 == 0 ? WHITE : i % 2 == 0 ? a : b, left * clamp(k * 4))); } m.ribbon(i % 2 == 0 ? FLAME : RIBBON, true, 1.2f, i * 0.3f - t * 0.05f); }
        m.shell(FLAME, true, x, y, z, r * 0.42f * o + 0.2f, t * 0.05f, alpha(a, 0.9f * left), RIM);
        m.light(x, y, z, r * 0.75f * (1 - 0.4f * open), a, left * 1.4f);
        for (int i = 0; i < m.some(18, 3); i++) { float g = i * 2.4f + 1, d = r * o * (0.3f + 0.7f * rnd(i, 33)); m.sprite(SPARK, true, x + cos(g) * d, Math.max(ground + 0.05f, y + (rnd(i, 34) - 0.3f) * d - open * open * 1.2f), z + sin(g) * d, 0.10f + 0.12f * rnd(i, 35), i, alpha(i % 3 == 0 ? WHITE : b, 1 - open)); }
    }

    /** Eyes that open: two stars with a soft light, and a flash across the face. */
    static void eyes(MagicMesh m, float[] l, float[] r, float on, float flash, int argb) {
        for (int k = 0; k < 2; k++) { float[] e = k == 0 ? l : r; if (on > 0.01f) { m.sprite(SPARK, true, e[0], e[1], e[2], 0.10f + 0.30f * flash, 0, alpha(WHITE, on)); m.sprite(SOFT, true, e[0], e[1], e[2], 0.14f + 0.35f * flash, 0, alpha(argb, 0.8f * on)); } }
        if (flash > 0.02f) for (int k = -1; k < 2; k += 2) m.streak(STREAK, true, (l[0] + r[0]) / 2, (l[1] + r[1]) / 2, (l[2] + r[2]) / 2, k * 1.5f * flash, 0, 0, 0.07f * flash, alpha(WHITE, flash), alpha(argb, 0));
    }

    /** Quiet flames of soul light that stand round a body, and motes going up. */
    static void aura(MagicMesh m, float t, float x, float y, float z, float r, float tall, float on, int argb) {
        if (on <= 0.02f) return;
        for (int k = 0; k < 2; k++) { for (int i = 0; i <= 5; i++) { float f = i / 5f; m.ring(f * tall * (1 - 0.25f * k), r * (0.85f + 0.35f * sin(f * PI) - 0.45f * f * f + 0.12f * k), alpha(k == 0 ? argb : blend(argb, WHITE, 0.45f), on * (0.62f - 0.10f * k) * (1 - f) * clamp(f * 6 + 0.35f))); } m.turned(FLAME, true, x, y, z, 0, 1, 0, 18, 3 + k, 1.1f, -t * (0.05f + 0.02f * k), t * 0.012f, 0.25f, RIM); }
        for (int i = 0; i < m.some(9, 2); i++) { float v = frac(t * 0.028f + rnd(i, 41)), g = i * 2.4f + v; m.sprite(SPARK, true, x + cos(g) * r * 1.2f, y + v * tall * 1.2f, z + sin(g) * r * 1.2f, 0.07f + 0.06f * rnd(i, 42), g, alpha(i % 3 == 0 ? WHITE : argb, on * sin(v * PI))); }
    }

    /** A door of threads: an almond of night with a woven rim; the threads across it part like a curtain. It stands at x, z and looks along +z ({@code s0} 1) or -z (-1). */
    static void door(MagicMesh m, float t, float x, float z, int s0, float open, float part, float close, int argb) {
        float on = clamp(open * 1.5f) * (1 - close), tall = 1.42f, wide = 0.95f * ease(open) * (1 - close), cy = ground + 1.45f;
        if (on <= 0.02f) return;
        for (int i = 0; i <= 12; i++) { float a = i / 12f * PI, y = cy - cos(a) * tall, w = wide * sin(a) * 0.97f; for (int k = 0; k <= 4; k++) m.node(x + (k / 2f - 1) * w, y, z - 0.03f * s0, k * 0.3f, i * 0.15f, VOID); }
        m.net(MOON, false, 5);
        for (int s = 0; s < m.some(2, 1); s++) { for (int i = 0; i <= 12; i++) { float a = i / 12f * PI, y = cy - cos(a) * tall, w = wide * sin(a) * 0.95f; for (int k = 0; k <= 4; k++) { float e = Math.abs(k / 2f - 1); m.node(x + (k / 2f - 1) * w, y, z + 0.01f * (s + 1) * s0, k * 0.35f + t * 0.01f * (s == 0 ? 1 : -1), i * 0.16f - t * (0.018f + 0.012f * s), alpha(s == 0 ? blend(argb, DEEP, 0.5f) : argb, on * (0.25f + 0.6f * e * e))); } } m.net(FLAME, true, 5); }
        for (int k = 0, step = m.detail() < 0.5f ? 2 : 1; k < 9; k += step) {                                              // the curtain of threads
            float u = (k - 4) / 4.4f, away = Math.signum(u == 0 ? 1 : u) * part * (1 - Math.abs(u)) * 0.86f;
            for (int i = 0, n = m.some(10, 5); i <= n; i++) { float a = PI * (0.04f + 0.92f * i / n), y = cy - cos(a) * tall, w = wide * sin(a), b = sin(a); m.point(x + (u + away * b) * w + 0.02f * sin(t * 0.3f + k + i), y, z + (0.06f + 0.10f * part * b) * s0, 0.020f, alpha(k % 3 == 0 ? blend(argb, WHITE, 0.6f) : argb, on)); }
            m.ribbon(RIBBON, true, 3, -t * 0.05f + k * 0.3f);
        }
        for (int k = 0; k < 3; k++) {                                              // the plaited rim
            for (int q = 0, n = m.some(44, 16); q <= n; q++) { float a = TAU * q / n, p = 0.07f * sin(a * 9 + k * TAU / 3 + t * 0.12f), w = (wide + p) * sin(a), y = cy - cos(a) * (tall + p); m.point(x + w, y, z + 0.05f * cos(a * 9 + k * TAU / 3), 0.034f, alpha(k == 0 ? blend(argb, WHITE, 0.7f) : argb, on)); }
            m.ribbon(RIBBON, true, 6, t * 0.04f);
        }
        m.halo(x, cy, z, 0.7f, 2.3f, alpha(argb, 0.5f * on)); m.light(x, cy - tall, z + 0.1f * s0, 0.5f, argb, on); m.light(x, cy + tall, z + 0.1f * s0, 0.6f, argb, on);
    }

    /** A pillar of light from the ground to the sky. */
    static void pillar(MagicMesh m, float t, float x, float z, float r, float tall, float on, int argb) {
        if (on <= 0.02f) return;
        for (int k = 0; k < 2; k++) { for (int i = 0; i <= 6; i++) { float f = i / 6f; m.ring(f * tall, r * (k == 0 ? 1 : 0.42f) * (1.35f - 0.5f * sin(f * PI * 0.5f)), alpha(k == 0 ? argb : WHITE, on * (1 - f * f) * (k == 0 ? 0.75f : 0.5f))); } m.turned(k == 0 ? FLAME : AURORA, true, x, ground, z, 0, 1, 0, 16, 2, 2.2f, -t * 0.11f, t * 0.03f, 0.5f, CORE); }
    }
}
