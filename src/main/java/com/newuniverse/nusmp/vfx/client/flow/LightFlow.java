package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Light Magic, Licht's and Patolli's: hard white light with yellow edges, straight and faster than the eye. Swords of light with crossing blades, a lamp that throws out needles of light, a sky full of arrows. */
final class LightFlow implements FlowTrio {
    private static final int EDGE = 0xFFFFD21E, LEMON = 0xFFFFEE5A, WARM = 0xFFFFF6AC, CORE = 0xFFFFFFFF, GLOW = 0xFFFFD850;
    private static final float[] D = new float[9];

    /** A ray: from its thick end to a point along d. It is light, so it takes no shade: white in its middle, yellow along two of its edges and at its tip. 4 faces. */
    private static void ray(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float half, float turn, float left) {
        if (half < 0.004f || left < 0.04f) return; axes(dx, dy, dz);
        for (int i = 0; i <= 4; i++) { float a = turn + i * TAU / 4, c = cos(a) * half, d = sin(a) * half; m.node(x + F[3] * c + F[6] * d, y + F[4] * c + F[7] * d, z + F[5] * c + F[8] * d, 0.4f, 0.4f, alpha(i % 2 == 0 ? CORE : WARM, left)); }
        for (int i = 0; i <= 4; i++) { float a = turn + i * TAU / 4, c = cos(a) * half * 0.62f, d = sin(a) * half * 0.62f; m.node(x + dx * 0.5f + F[3] * c + F[6] * d, y + dy * 0.5f + F[4] * c + F[7] * d, z + dz * 0.5f + F[5] * c + F[8] * d, 0.4f, 0.4f, alpha(i % 2 == 0 ? CORE : LEMON, left)); }
        for (int i = 0; i <= 4; i++) m.node(x + dx, y + dy, z + dz, 0.4f, 0.4f, alpha(EDGE, left)); m.net(MOON, false, 5);
    }

    /** A needle of light from its middle: two rays back to back along d. 16 faces. */
    private static void needle(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float back, float half, float left) { ray(m, x, y, z, dx, dy, dz, half, 0.5f, left); if (back > 0.01f) ray(m, x, y, z, -dx * back, -dy * back, -dz * back, half, 0.5f, left); }

    /** The Sword of Judgment: a long shard of light with four thin blades that cross it. x, y, z is its tip, d the way it flies, {@code l} its length. About 40 faces. */
    private static void sword(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float l, float turn, float open, float left) {
        float k = 1 / Math.max(1e-5f, len(dx, dy, dz)); dx *= k; dy *= k; dz *= k; axes(dx, dy, dz); System.arraycopy(F, 0, D, 0, 9); float bx = x - dx * l * 0.40f, by = y - dy * l * 0.40f, bz = z - dz * l * 0.40f, c = cos(turn), s = sin(turn), h = 0.068f * l;
        float ux = D[3] * c + D[6] * s, uy = D[4] * c + D[7] * s, uz = D[5] * c + D[8] * s;
        m.halo(bx, by, bz, 0.3f * l, 0.62f * l, alpha(GLOW, 0.75f * left)); needle(m, bx, by, bz, dx * l * 0.40f, dy * l * 0.40f, dz * l * 0.40f, 1.5f, h * (0.35f + 0.65f * left), left);
        for (int i = 0; i < 4; i++) { float f = -0.22f + 0.15f * i, q = l * (i == 1 || i == 2 ? 0.34f : 0.22f) * open, px = bx - dx * l * f, py = by - dy * l * f, pz = bz - dz * l * f; if (q > 0.02f) needle(m, px, py, pz, ux * q, uy * q, uz * q, 1, h * 0.52f, left); }
    }

    /** A star of light: a white ball that needles shoot out of to all sides, four of them far longer. */
    private static void starburst(MagicMesh m, float x, float y, float z, float r, float g, int n, int salt, float left) {
        if (left < 0.04f || g < 0.02f) return; m.halo(x, y, z, 0.4f * r, 1.25f * r * g, alpha(GLOW, 0.85f * left)); float b = 0.27f * r * smooth(g * 3) * left; n = m.some(n, 10);
        for (int i = 0; i < n; i++) { float l = r * g * (0.42f + 0.60f * rnd(i, salt)), wx = way(i, n, 0), wy = way(i, n, 1), wz = way(i, n, 2); ray(m, x + wx * b * 0.7f, y + wy * b * 0.7f, z + wz * b * 0.7f, wx * l, wy * l, wz * l, 0.050f * r * (0.5f + 0.7f * rnd(i, salt + 1)) * left, i, 1); }
        m.orb(MOON, false, x, y, z, b * 1.12f, 0, alpha(WARM, left), EVEN, 14); m.sprite(SOFT, false, x, y, z, 1.5f * b, 0, alpha(CORE, left));
    }

    /** Light Sword of Judgment: it stands before the hand for a breath with its blades opening, is gone, and is in the target: a straight line of light hangs where it went, and needles of light burst out behind. */
    @Override public void cast(MagicMesh m, float t, float dur, float L, float p, int kind) {
        float e = clamp(t / dur), draw = clamp(e / 0.20f), fly = smooth((e - 0.20f) / 0.20f), h = clamp((e - 0.40f) / 0.60f), left = 1 - smooth((h - 0.45f) / 0.45f), l = 2.9f * p * (0.35f + 0.65f * ease(draw * 1.3f)), tip = mix(0.75f * l, L + 0.55f * l * 0.8f, fly);
        if (left > 0.04f) sword(m, tip, 0, 0, 1, 0, 0, l, 0.55f + 0.5f * (1 - fly), ease(draw * 1.4f), left);
        float w = 1 - smooth((h - 0.05f) / 0.5f); if (fly > 0.02f && w > 0.04f) { float from = mix(0.1f, L * 0.6f, smooth(h * 2.2f)), to = tip - 0.7f * l; if (to > from) { box(m, (from + to) / 2, 0, 0, (to - from) / 2, 0, 0, 0, 0.045f * p * w, 0, 0, 0, 0.045f * p * w, WARM, CORE, w); m.streak(SOFT, true, from, 0, 0, to - from, 0, 0, 0.42f * p * w, alpha(GLOW, 0.2f), alpha(GLOW, w)); } }
        if (draw < 1 || fly < 0.6f) { m.light(0.2f, 0, 0, 0.8f * p * ease(draw * 2), GLOW, 1 - fly); for (int i = 0, n = m.some(8, 4); i < n; i++) { float a = i * 2.4f, q = 1 - ease(draw * 1.4f); if (q > 0.05f) m.streak(SOFT, true, 0.4f * l + sin(a * 3) * 0.5f * p * q, cos(a) * p * q, sin(a) * p * q, 0, -cos(a) * 0.3f * p * q, -sin(a) * 0.3f * p * q, 0.05f * p, alpha(GLOW, 0), alpha(CORE, 1)); } }
        if (h > 0) { starburst(m, L, 0, 0, 1.15f * p, ease(h * 4), 26, 3, 1 - smooth((h - 0.25f) / 0.45f)); sparks(m, L, 0, 0, 1.7f * p, h, 16, 5, CORE, GLOW); }
    }

    /** Arrows of Judgment: a ball of light opens to a wide disc over the place, and blades of light come down out of it without end; each stands in the ground for a moment and goes out. */
    @Override public void zone(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 9) / 9), s = 0.40f + 0.12f * r, up = 1.9f + 0.75f * r, open = ease((t - 3) / 7) * left; if (left <= 0) return;
        float ball = smooth(t / 3) * (1 - smooth((t - 5) / 5)); if (ball > 0.03f) starburst(m, 0, up, 0, 1.3f * s * 1.6f, ball, 18, 8, ball);
        if (open > 0.02f) {
            float R = r * open; m.halo(0, up, 0, 0.5f, 1.15f * R, alpha(GLOW, 0.55f * left)); hoop(m, 0, up, 0, 0, 1, 0, R, 0.05f * s, 0.035f * s, 0, 44, EDGE, CORE, left); hoop(m, 0, up + 0.12f * s, 0, 0, 1, 0, 0.62f * R, 0.035f * s, 0.03f * s, 0, 34, EDGE, CORE, left);
            for (int i = 0, n = m.some(24, 12); i < n; i++) { float a = i * TAU / n + t * 0.02f, c = cos(a), d = sin(a), k = i % 4 == 0 ? 0.62f : i % 2 == 0 ? 0.30f : 0.17f; point3(m, c * R, up, d * R, c * k * s, 0, d * k * s, 0.055f * s, 0.05f * s, 0.05f, 0.5f, 4, 0, EDGE, CORE, left); if (i % 4 == 0) point3(m, c * R * 0.62f, up + 0.12f * s, d * R * 0.62f, -c * 0.62f * R, 0, -d * 0.62f * R, 0.028f * s, 0.026f * s, 0.05f, 1, 3, 0, EDGE, CORE, left); }
        }
        float rain = 5.2f, stick = 6.5f; int n = m.some(34, 13);                                   // each blade falls again and again, somewhere else every time
        for (int i = 0; i < n; i++) {
            float cycle = rain + stick, u = t - 7 - cycle * rnd(i, 1); if (u < 0) continue; int go = (int) (u / cycle); float f = u - go * cycle; if (t - f + rain > dur - 4) continue; float a = TAU * rnd(i, 20 + go), q = r * 0.95f * (float) Math.sqrt(rnd(i, 60 + go)), l = s * (1.05f + 0.75f * rnd(i, 3)), x = cos(a) * q, z = sin(a) * q;
            if (f < rain) { float y = mix(up, 0, f / rain); needle(m, x, y + 0.55f * l, z, 0, -0.62f * l, 0, 1.3f, 0.075f * s, 1); m.streak(SOFT, true, x, y + 0.2f * l, z, 0, Math.min(up - y, 2.6f * l), 0, 0.15f * s, alpha(GLOW, 0.9f), 0); }
            else { float g = (f - rain) / stick, k = 1 - smooth((g - 0.35f) / 0.6f); needle(m, x, 0.45f * l * k, z, 0, -0.5f * l, 0, 1.3f * k + 0.05f, 0.075f * s * k, 1); ripple(m, x, 0.04f, z, 0, 1, 0, 0.75f * s, g * 1.6f, GLOW); if (g < 0.5f && i % 2 == 0) m.light(x, 0.1f, z, 0.5f * s, GLOW, 1 - 2 * g); }
        }
        m.sprite(SOFT, true, 0, 0.3f, 0, r, 0, alpha(GLOW, 0.22f * open));
    }

    /** Lamp of Avior: light is drawn together to one white point, and it goes off in needles, brighter than the day. */
    @Override public void burst(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), pull = clamp(e / 0.20f), h = clamp((e - 0.20f) / 0.80f), left = 1 - smooth((h - 0.40f) / 0.50f);
        if (h <= 0) { for (int i = 0, n = m.some(20, 8); i < n; i++) { float q = p * (1.7f + 0.6f * rnd(i, 1)) * (1 - pull * pull), x = way(i, n, 0), y = way(i, n, 1), z = way(i, n, 2); m.streak(SOFT, true, x * q, y * q, z * q, x * 0.55f * p * (1 - pull), y * 0.55f * p * (1 - pull), z * 0.55f * p * (1 - pull), 0.07f * p, alpha(CORE, 1), alpha(GLOW, 0)); } m.orb(MOON, false, 0, 0, 0, p * 0.24f * ease(pull * 1.5f), 0, WARM, EVEN, 14); m.light(0, 0, 0, 1.0f * p * pull, GLOW, 1); return; }
        starburst(m, 0, 0, 0, 2.15f * p, ease(h * 5.5f), 54, 11, left);
        for (int i = 0; i < 4; i++) { float a = PI / 4 * (2 * i + 1) * 1f, k = ease(h * 6) * (1 - smooth((h - 0.30f) / 0.35f)), c = cos(a), d = sin(a), l = 2.9f * p * k; if (k < 0.03f) continue; ray(m, 0, 0, 0, c * l * 0.72f, d * l * 0.72f, (i % 2 == 0 ? 1 : -1) * l * 0.55f, 0.10f * p, 0, 1); }
        for (int i = 0; i < 2; i++) { float o = clamp(h * 1.9f - 0.18f * i); ripple(m, 0, 0, 0, i == 0 ? 0.25f : -0.35f, 1, 0.2f, p * (2.7f - 0.6f * i), o, WARM); }
        for (int i = 0, n = m.some(26, 9); i < n; i++) { float v = 0.7f + 0.6f * rnd(i, 14), q = 2.4f * p * v * ease(h * 1.2f), k = (1 - h) * smooth(h * 8); m.sprite(SPARK, true, way(i, n, 0) * q, way(i, n, 1) * q + 0.4f * p * h, way(i, n, 2) * q, 0.16f * p * k, i, alpha(i % 2 == 0 ? CORE : GLOW, 1)); }
    }
}
