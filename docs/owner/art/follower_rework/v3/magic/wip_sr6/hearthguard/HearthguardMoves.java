package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * The seven attacks of the Hearthguard Squire: everything that belongs to a hearth, built solid ({@link HearthguardModels}, from Blender) and set in flowing fire, smoke and lamp light.
 * The poses are in docs/owner/art/follower_rework/hearthguard/effects; the moments here follow them. Render thread only, nothing is allocated while drawing.
 */
final class HearthguardMoves {
    private HearthguardMoves() {}

    static final java.util.Set<String> MOVES = java.util.Set.of("hearthguard_open_grate", "hearthguard_brick_by_brick", "hearthguard_coal_scuttle", "hearthguard_mind_the_door", "hearthguard_chimney_smoke", "hearthguard_red_poker", "hearthguard_fireside_stand");
    private static final int CREAM = 0xFFFFF0CC, GOLD = 0xFFFFC05A, AMBER = 0xFFFF9430, ORANGE = 0xFFFF6A1C, RED = 0xFFD83A14, BRICK = 0xFFB04A30, SOOT = 0xFF4A3E3E, ASH = 0xFF8A7E7A, DUST = 0xFFB08A74;
    private static final float TAU = 6.2832f, PI = 3.1416f;

    static boolean draw(String move, MagicMesh m, float t) {
        switch (move) {
            case "hearthguard_fireside_stand" -> stand(m, t);
            case "hearthguard_open_grate" -> grate(m, t);
            case "hearthguard_brick_by_brick" -> bricks(m, t);
            case "hearthguard_coal_scuttle" -> scuttle(m, t);
            case "hearthguard_mind_the_door" -> door(m, t);
            case "hearthguard_chimney_smoke" -> chimney(m, t);
            case "hearthguard_red_poker" -> poker(m, t);
            default -> { return false; }
        }
        return true;
    }

    // ------------------------------------------------------------------ small parts all of them use
    /** A solid thing upright, turned by {@code yaw}. */
    private static void put(MagicMesh m, Props.Model d, float x, float y, float z, float yaw, float scale, float from, float shine, float hot, int light, float gone) {
        Props.thing(m, KIT_HEARTHGUARD, d, x, y, z, 0, 1, 0, cos(yaw), 0, -sin(yaw), scale, from, 99, shine, hot, light, gone);
    }

    /** A straight line of light: a white-hot core in a soft one. */
    private static void line(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float half, int argb, float on) {
        if (on <= 0.01f) return;
        m.point(x0, y0, z0, half * 4.5f, alpha(argb, 0.26f * on)); m.point(x1, y1, z1, half * 4.5f, alpha(argb, 0.26f * on)); m.ribbon(SOFT, true, 0, 0.5f);
        m.point(x0, y0, z0, half, alpha(blend(argb, CREAM, 0.6f), 0.95f * on)); m.point(x1, y1, z1, half, alpha(blend(argb, CREAM, 0.6f), 0.95f * on)); m.ribbon(SOFT, true, 0, 0.5f);
    }

    /** A living flame that stands on a point: three tongues, each with its own beat. */
    private static void flame(MagicMesh m, float t, int k, float x, float y, float z, float high, float on) {
        if (on <= 0.02f || high <= 0.02f) return;
        float a = 1 + 0.10f * sin(t * 0.9f + k * 1.7f), b = 0.09f * sin(t * 0.6f + k * 2.3f);
        m.streak(LICK, true, x, y + high * a, z, b * high, -high * a * 1.02f, 0, high * 0.36f, alpha(ORANGE, on), alpha(RED, 0.8f * on));
        m.streak(LICK, true, x + b * high * 0.3f, y + high * 0.72f * a, z, b * high * 0.5f, -high * 0.72f * a, 0, high * 0.24f, alpha(AMBER, on), alpha(ORANGE, on));
        m.sprite(SOFT, true, x, y + high * 0.18f, z, high * 0.20f, 0, alpha(CREAM, 0.8f * on));
    }

    /** A low hedge of fire along a line: torn tips, thin ends, no two places equally high. */
    private static void wall(MagicMesh m, float t, int k, float x0, float y0, float z0, float x1, float y1, float z1, float high, float on) {
        if (on <= 0.02f) return;
        float long_ = (float) Math.sqrt((x1 - x0) * (x1 - x0) + (z1 - z0) * (z1 - z0));
        for (int r = 0; r <= 3; r++) for (int q = 0; q <= 12; q++) {
            float f = q / 12f, g = r / 3f, end = Math.min(1, 5 * Math.min(f, 1 - f)), h = high * (0.62f + 0.38f * sin(q * 2.3f + k * 1.7f + t * 0.22f)) * (0.35f + 0.65f * end), sway = 0.10f * sin(q * 1.3f + t * 0.4f + k) * g;
            m.node(mix(x0, x1, f) + sway, mix(y0, y1, f) + h * g, mix(z0, z1, f) + sway * 0.5f, f * long_ * 0.55f + k * 0.37f, 0.75f * g - t * 0.055f, alpha(blend(blend(ORANGE, GOLD, 0.45f), RED, g), on * (r == 0 ? 0.80f : r == 1 ? 0.86f : r == 2 ? 0.50f : 0) * (0.25f + 0.75f * end)));
        }
        m.net(FLAME, true, 13);
    }

    /** A puff of smoke or dust: soft, see-through, slowly turning. Every second one has a soft haze round it, so that many of them melt into one smoke. */
    private static void puff(MagicMesh m, int k, float t, float x, float y, float z, float half, int argb, float on) {
        m.sprite(SMOKE, false, x, y, z, half, k * 1.9f + t * (k % 2 == 0 ? 0.03f : -0.025f), alpha(argb, on));
        if (k % 2 == 0) m.sprite(SOFT, false, x, y, z, half * 1.45f, 0, alpha(argb, 0.60f * on));
    }

    /** Sparks that fly off a point and fall; {@code e} 0..1. */
    private static void sparks(MagicMesh m, int n, int salt, float x, float y, float z, float far, float up, float e) {
        if (e <= 0 || e >= 1) return;
        float left = 1 - e;
        for (int i = 0; i < n; i++) {
            float a = i * 2.4f + salt, q = 0.35f + 0.65f * rnd(i, salt), d = far * q * ease(e), h = up * (0.4f + 0.6f * rnd(i, salt + 1)), c = cos(a), s = sin(a), v = h * 4 * e * (1 - e) + 0.05f, dv = h * (1 - 2 * e) * 0.35f;
            m.streak(SPARK, true, x + c * d, y + v, z + s * d, c * 0.35f * left * q, dv, s * 0.35f * left * q, 0.10f * left + 0.02f, alpha(ORANGE, 0.7f * left), alpha(i % 3 == 0 ? CREAM : GOLD, left));
        }
    }

    /** A value that slides through moments: rows of tick, 0 = softly or 1 = like a blow, value. The same sums as at() in hg.py. */
    private static float key(float t, float[] k) {
        if (t <= k[0]) return k[2];
        for (int i = 3; i < k.length; i += 3) if (t < k[i]) { float f = (t - k[i - 3]) / (k[i] - k[i - 3]); f = k[i + 1] > 0 ? (float) Math.pow(clamp(f), 2.2) : smooth(f); return mix(k[i - 1], k[i + 2], f); }
        return k[k.length - 1];
    }

    private static final float[] H = new float[3];
    /** Where the right fist is while the arm is lifted forward, out and round (degrees): into {@link #H}. */
    private static void hand(float lift, float out, float round, float root) {
        float f = lift * PI / 180, o = out * PI / 180, w = round * PI / 180, x = -0.0625f * cos(o) - 0.569f * sin(o), y = 0.0625f * sin(o) - 0.569f * cos(o), z = -sin(f) * y;
        H[0] = -0.3125f + cos(w) * x + sin(w) * z; H[1] = 1.375f + root + cos(f) * y; H[2] = -sin(w) * x + cos(w) * z;
    }

    // ------------------------------------------------------------------ Open the Grate
    private static final float[] WAVE_R = {-2.3f, -1.5f, -0.85f, -0.36f, 0f, 0.30f, 0.50f, 0.54f, 0.42f}, WAVE_Y = {0.05f, 0.18f, 0.46f, 0.82f, 1f, 0.98f, 0.78f, 0.55f, 0.40f};
    private static final float GX = 0.12f, GY = 0.36f, GZ = 1.0f, FAN = 0.50f;

    /** The two wings of the little grate swing open and house fire runs out over the ground like a breaker on a beach; what stays are glowing lines of soot. */
    private static void grate(MagicMesh m, float t) {
        if (t >= 36) return;
        float open = smooth((t - 7) / 2.6f) * (1 - smooth((t - 25) / 3)), glow = smooth((t - 3) / 6) * (1 - smooth((t - 21) / 6)), front = 1.3f + 4.6f * ease((t - 9) / 13), high = 1.18f * smooth((t - 9) / 5) * (1 - smooth((t - 17.5f) / 6.5f)), from = 1 + 4.9f * smooth((t - 17) / 7);
        m.sigil(SIGN_HEARTHGUARD, GX, 0.72f, 1.55f, 0, 0, 1, 0.82f, 0.10f * (t - 10), 0.10f, (t - 1) / 7, clamp((t - 10) / 7), alpha(ORANGE, 0.9f), alpha(GOLD, 0.8f));
        for (int i = 0, n = m.some(12, 6); i < n; i++) {                            // the hearth draws breath: sparks go in
            float f = (t - 1 - 5 * rnd(i, 1)) / 4, a = i * 2.4f, r = 1.3f * (1 - f); if (f <= 0 || f >= 1) continue;
            m.streak(SPARK, true, GX + cos(a) * r, GY + 0.3f + sin(a) * r * 0.8f, GZ + 0.5f * (1 - f), -cos(a) * 0.35f, -sin(a) * 0.3f, -0.1f, 0.07f, alpha(ORANGE, 0.3f * f), alpha(GOLD, f));
        }
        float wing = smooth((t - 6) / 1.5f), off = clamp((t - 27) / 3);
        if (wing > 0 && off < 1) for (int s = -1; s <= 1; s += 2) { float a = 2.05f * open; put(m, HearthguardModels.GRATE, GX - s * 0.29f, GY, GZ, s > 0 ? -a : PI + a, 1, -9, 1, Math.max(1 - wing, 0.35f * glow), AMBER, off); }
        if (glow > 0) { m.light(GX, GY + 0.26f, GZ + 0.05f, 0.62f, ORANGE, glow); if (t > 8) for (int i = 0; i < 4; i++) flame(m, t * 1.3f, i, GX + (i - 1.5f) * 0.13f, GY, GZ + 0.03f, 0.42f + 0.12f * (i % 2), glow); }
        soot(m, t, front);
        if (t <= 9 || t >= 25) return;
        // the fire that runs from the grate to the wave: it falls out of the shield and spreads
        float tail = Math.max(from + 0.05f, front + WAVE_R[1]), on = clamp((t - 9) / 1.5f) * (1 - smooth((t - 20) / 4.5f));
        for (int o = 0; o < 2; o++) {
            for (int r = 0; r <= 5; r++) for (int q = 0; q <= 8; q++) {
                float f = r / 5f, R = mix(from, tail, f), a = (q / 4f - 1) * FAN * Math.min(1, 0.40f + 0.14f * R) * 1.05f, y = 0.07f + 0.56f * (float) Math.exp(-3.2 * (R - 1)) + (o == 0 ? 0 : 0.07f + 0.05f * sin(R * 3 - t * 0.8f + q));
                m.node(GX * (1 - f) + sin(a) * R, y, cos(a) * R, q / 4f, R * 0.42f - t * (o == 0 ? 0.10f : 0.17f), alpha(o == 0 ? RED : ORANGE, on * (o == 0 ? 0.72f : 0.66f) * (q == 0 || q == 8 ? 0.15f : 1) * (r == 0 && t > 17 ? 0 : 1)));
            }
            m.net(FLAME, true, 9);
        }
        if (high > 0.02f) {
            for (int o = 0; o < 3; o++) {                                          // the breaker: a dark body, fire on it, a bright skin at the lip
                for (int p = 0; p < 9; p++) for (int q = 0; q <= 12; q++) {
                    float g = q / 6f - 1, a = g * FAN * 1.06f, side = 1 - g * g * 0.72f, beat = 1 + 0.10f * sin(q * 1.7f + t * 0.7f), R = Math.max(from, front + WAVE_R[p] * (0.55f + 0.45f * side) - 0.35f * g * g - (o == 1 ? 0.05f : 0)), y = 0.04f + WAVE_Y[p] * high * side * beat + (o == 1 ? 0.03f : 0);
                    int c = o == 0 ? blend(BRICK, RED, p / 8f) : o == 1 ? blend(RED, ORANGE, p / 5f) : blend(ORANGE, GOLD, clamp((p - 3) / 4f));
                    float k = o == 0 ? 0.26f : o == 1 ? 0.80f : p < 3 ? 0 : 0.38f;
                    m.node(sin(a) * R, y, cos(a) * R, o == 0 ? 0.5f : 1.6f * g + 0.3f * o, o == 0 ? 0.5f : p * 0.13f - t * 0.075f * o, alpha(c, k * on * (q == 0 || q == 12 ? 0.1f : 1) * (p == 0 ? 0.25f : p == 8 ? 0.7f : 1)));
                }
                m.net(o == 0 ? SOFT : FLAME, true, 13);
            }
            for (int o = 0; o < 2; o++) {                                          // the crest burns: a torn fringe that leans forward over the lip
                for (int p = 0; p < 4; p++) for (int q = 0; q <= 16; q++) {
                    float g = q / 8f - 1, f = p / 3f, a = g * FAN * 1.04f, side = 1 - g * g * 0.72f, tall = (0.55f + 0.30f * sin(q * 2.1f + o * 2 + t * 0.5f)) * high * side, R = front - 0.35f * g * g - 0.18f + 0.22f * o + 0.60f * f * f * high * side, y = 0.02f + 0.93f * high * side + tall * f;
                    m.node(sin(a) * R, y, cos(a) * R, 2.2f * g + 0.4f * o, 0.62f * f - t * 0.085f, alpha(blend(blend(ORANGE, GOLD, 0.35f), RED, f), on * (p == 0 ? 0.70f : p == 1 ? 0.82f : p == 2 ? 0.48f : 0) * (q == 0 || q == 16 ? 0 : 1)));
                }
                m.net(FLAME, true, 17);
            }
        }
        for (int i = 0, n = m.some(9, 4); i < n; i++) {                             // ember lines over it
            float g = 2 * rnd(i, 11) - 1, a = g * FAN * 0.9f, run = clamp((t - 9.5f - 6 * rnd(i, 12)) / 11); if (run <= 0 || run >= 1) continue;
            for (int q = 0; q <= 6; q++) { float f = q / 6f, v = run - 0.20f * (1 - f), R = 1.2f + 5.4f * Math.max(0, v), y = 0.7f + (0.6f + 1.0f * rnd(i, 13)) * sin(PI * clamp(v * 0.85f)) + 0.10f * sin(v * 14 + i); m.point(sin(a) * R, y, cos(a) * R, 0.006f + 0.045f * sin(PI * (float) Math.pow(f, 1.6)), alpha(blend(RED, AMBER, f), sin(PI * run) * (0.15f + 0.85f * f))); }
            m.ribbon(SOFT, true, 0, 0.5f);
        }
    }

    /** Lines of soot that the wave leaves, still glowing in their middle. */
    private static void soot(MagicMesh m, float t, float front) {
        float dark = smooth((t - 11) / 5) * (1 - smooth((t - 28) / 8)), hot = smooth((t - 11) / 4) * (1 - smooth((t - 26) / 9.5f)) * 0.95f;
        if (dark <= 0) return;
        for (int i = 0; i < 8; i++) for (int o = 0; o < 2; o++) {
            float a0 = (i / 3.5f - 1) * FAN * 0.92f, end = Math.min(front, 4.4f + 1.3f * rnd(i, 31));
            for (int q = 0; q <= 10; q++) { float f = q / 10f, R = 1.7f + 0.6f * rnd(i, 32) + (end - 1.7f) * f, a = a0 + 0.075f * sin(R * 1.25f + i * 2); m.point(sin(a) * R, o == 0 ? 0.03f : 0.045f, cos(a) * R, (o == 0 ? 0.30f : 0.12f) * (0.45f + 0.55f * sin(PI * (0.06f + 0.90f * f))), o == 0 ? alpha(0xFF2A2022, 0.62f * dark * sin(PI * (0.05f + 0.93f * f))) : alpha(blend(ORANGE, AMBER, f), 1.05f * hot * sin(PI * (0.05f + 0.93f * f)) * (0.75f + 0.25f * sin(t * 0.5f + q + i)))); }
            m.blade(SOFT, o == 1, 0, 0.5f, cos(a0), 0, -sin(a0));
        }
    }

    // ------------------------------------------------------------------ Brick by Brick
    /** The ring: how many, how wide, the angle under the hammer, and the ticks between one brick and the next. */
    private static final int RING = 20; private static final float RR = 3.75f, HIT = -0.42f, NEXT = 0.40f;

    /** The hammer knocks and the ring of the sigil comes true: hot bricks jump out of the ground one after the other all the way round, hang while the mortar between them glows, and fall to dust in the same order. */
    private static void bricks(MagicMesh m, float t) {
        if (t >= 34) return;
        m.sigil(SIGN_HEARTHGUARD, 0, 0.05f, 0, 0, -1, 0, RR / 0.86f, 1.9635f, -0.02f, (t - 0.5f) / 8, clamp((t - 19) / 10), alpha(ORANGE, 0.9f - 0.35f * smooth((t - 9) / 4)), 0);
        if (t > 9) {
            float x = -0.62f, z = 1.85f, f = clamp(1 - (t - 9) / 5);
            m.wave(x, 0.1f, z, 0, 1, 0, 2.2f, (t - 9) / 5, AMBER); if (f > 0) m.light(x, 0.25f, z, 1.5f * f, AMBER, f);
            sparks(m, m.some(14, 7), 7, x, 0.1f, z, 1.7f, 1.5f, (t - 9) / 9);
            for (int i = 0; i < 7; i++) { float e = (t - 9) / 11; if (e < 1) puff(m, i, t, x + cos(i * 0.9f) * 1.5f * ease(e), 0.2f + 0.35f * e, z + sin(i * 0.9f) * 1.5f * ease(e), 0.25f + 0.55f * e, DUST, 0.65f * (1 - e)); }
        }
        if (t > 9 && t < 27) for (int o = 0; o < 2; o++) {                          // fire runs round under them, high where they jump out, low and red behind
            for (int r = 0; r <= 2; r++) for (int q = 0; q <= 40; q++) {
                float b = t - 9 - q * 0.5f * NEXT + 0.4f, a = HIT - TAU * q / 40, g = r / 2f, jump = clamp(b / 2) * (1 - smooth((b - 2) / 7)), low = smooth(b / 3) * (1 - smooth((t - 19 - q * 0.2f * NEXT) / 6)), h = (1.25f * jump + 0.42f * low) * (0.72f + 0.28f * sin(q * 1.9f + t * 0.5f + o * 2)), R = RR + 0.10f * (o - 0.5f) + 0.16f * g * sin(q * 1.1f + t * 0.3f + o);
                m.node(sin(a) * R, 0.03f + h * g, cos(a) * R, q * 0.30f + 0.4f * o, 0.62f * g - t * 0.07f, alpha(blend(blend(ORANGE, GOLD, 0.4f * jump), RED, g), Math.min(1, jump + 0.75f * low) * (r == 0 ? 0.75f : r == 1 ? 0.62f : 0)));
            }
            m.net(FLAME, true, 41);
        }
        for (int i = 0; i < RING; i++) {
            float b = t - 9 - i * NEXT, fall = t - 19.4f - i * NEXT * 0.65f, a = HIT - TAU * i / RING, c = sin(a), s = cos(a), x = c * RR, z = s * RR;
            if (b <= 0) continue;
            float jump = b < 5 ? 1.45f * back(b / 5) : 1.45f + 0.05f * sin(t * 0.35f + i), hang = fall <= 0 ? jump : jump - 0.085f * fall * fall * 1.7f, land = 3.05f, heat = 0.70f * clamp(1 - b / 9) + 0.22f;
            float seat = clamp(b / 1.5f) * (1 - smooth((b - 6) / 7));
            if (seat > 0) m.sign(SOFT, true, x, 0.05f, z, 0, 1, 0, 0.60f, 0, alpha(ORANGE, 0.75f * seat));
            if (b < 7) { float e = b / 7; for (int k = 0; k < 2; k++) puff(m, i + k, t, x + (k - 0.5f) * 0.7f * s * ease(e), 0.15f + 0.4f * e, z - (k - 0.5f) * 0.7f * c * ease(e), 0.22f + 0.40f * e, DUST, 0.95f * (1 - e * e)); }
            if (fall < land) {
                float th = (1 - ease(b / 6)) * 4.5f + (fall > 0 ? fall * 0.35f * (i % 2 == 0 ? 1 : -1) : 0), ct = cos(th), st = sin(th);
                if (b < 6) m.streak(LICK, true, x, Math.max(0.05f, hang - 0.1f), z, 0, -Math.min(hang, 0.9f) * (1 - b / 6), 0, 0.24f * (1 - b / 6), alpha(AMBER, 1 - b / 6), alpha(ORANGE, 0.4f * (1 - b / 6)));
                Props.thing(m, KIT_HEARTHGUARD, HearthguardModels.BRICK, x, Math.max(0.15f, hang), z, c * st, ct, s * st, s, 0, -c, 1.25f, -9, 9, 1, heat * 0.8f, AMBER, 0);
                float next = b - NEXT, on = clamp((next - 3) / 3) * (1 - clamp((fall + 1.5f) / 1.5f));          // the mortar to the brick before it
                if (i > 0 && on > 0) { float a1 = a + TAU / RING, y1 = 1.45f + 0.05f * sin(t * 0.35f + i - 1), u = 0.33f, v = 0.67f, X = sin(a1) * RR, Z = cos(a1) * RR; line(m, mix(x, X, u), mix(hang, y1, u), mix(z, Z, u), mix(x, X, v), mix(hang, y1, v), mix(z, Z, v), 0.055f, AMBER, on * (0.7f + 0.3f * sin(t * 0.8f - i * 0.9f))); }
                if (on > 0) m.sprite(SOFT, true, x, hang, z, 0.62f, 0, alpha(ORANGE, 0.30f * on));
            } else {                                                              // it breaks
                float e = (fall - land) / 6; if (e >= 1) continue;
                for (int k = 0; k < 3; k++) { float g = k * 2.1f + i, d = 0.55f * ease(e), y = 0.08f + 0.9f * e * (1 - e) * 1.6f; if (e < 0.75f) Props.thing(m, KIT_HEARTHGUARD, HearthguardModels.BRICK, x + cos(g) * d, y, z + sin(g) * d, sin(e * 7 + k), cos(e * 7 + k), 0, cos(e * 7 + k), -sin(e * 7 + k), 0, 0.42f * (1 - e), -9, 9, 1, 0.3f * (1 - e), AMBER, 0); }
                for (int k = 0; k < 2; k++) puff(m, i * 2 + k, t, x + (k - 0.5f) * 0.8f * e, 0.2f + 0.5f * e, z + (k - 0.5f) * 0.5f * e, 0.30f + 0.50f * e, blend(DUST, BRICK, 0.4f * (1 - e)), 1.05f * (1 - e * e));
            }
        }
    }
    /** Up, a little too far, and back. */
    private static float back(float x) { x = clamp(x) - 1; return 1 + 2.4f * x * x * x + 1.4f * x * x; }

    // ------------------------------------------------------------------ Coal Scuttle
    private static final float[] S_ARM = {0, 0, 88, 3, 0, 66, 6, 0, 38, 8, 1, 104, 11, 0, 112, 18, 0, 84, 24, 0, 84, 36, 0, 88}, S_HEAD = {0, 0, 150, 3, 0, 24, 6, 0, 4, 8, 1, 58, 11, 0, 64, 18, 0, 36, 24, 0, 40, 36, 0, 150},
            S_ROOT = {0, 0, 0, 3, 0, 0, 6, 0, -0.03f, 8, 1, -0.03f, 18, 0, 0}, S_SWING = {0, 0, 0, 3, 0, 0.05f, 6, 0, -0.75f, 8.3f, 1, 1.25f, 11, 0, 0.35f, 14, 0, -0.32f, 18, 0, 0.16f, 22, 0, -0.06f, 25, 0, 0};
    private static final int COALS = 7; private static final float CZ = 8;
    private static final float[] P = new float[3];

    /** Seven coals: out of the scuttle at tick 8, one bounce, then each goes off at its own place from tick 14 on. */
    private static void coal(int i, float t, float sx, float sy, float sz) {
        float a = i * TAU / 6 + 0.4f, r = i == 0 ? 0 : 1.75f, ex = cos(a) * r, ez = CZ + sin(a) * r, bx = ex * 0.55f + 0.25f * sin(i * 3f), bz = ez - 1.15f, go = 8 + 0.12f * i, hop = 11.3f + 0.15f * i, end = 14 + 0.75f * i;
        if (t < hop) { float f = clamp((t - go) / (hop - go)); P[0] = mix(sx, bx, f); P[1] = mix(sy, 0.16f, f) + (2.5f + 0.7f * rnd(i, 41)) * 4 * f * (1 - f) * 0.62f; P[2] = mix(sz, bz, f); }
        else { float f = clamp((t - hop) / (end - hop)); P[0] = mix(bx, ex, f); P[1] = 0.16f + (0.75f + 0.12f * i) * 4 * f * (1 - f); P[2] = mix(bz, ez, f); }
    }

    private static void scuttle(MagicMesh m, float t) {
        if (t >= 40) return;
        float lift = key(t, S_ARM), e = key(t, S_HEAD) * PI / 180, sw = key(t, S_SWING), in = smooth((t - 1) / 2.5f), gone = clamp((t - 25) / 6), g = 0.92f;
        hand(lift, 6, -2, key(t, S_ROOT));
        float hx = H[0] - 0.03f, hy = H[1] + sin(e) * g, hz = H[2] + cos(e) * g, mx = hx, my = hy - 0.45f * cos(sw), mz = hz + 0.45f * sin(sw) + 0.12f;
        if (in > 0 && gone < 1) {
            Props.thing(m, KIT_HEARTHGUARD, HearthguardModels.SCUTTLE, hx, hy, hz, 0, cos(sw), -sin(sw), 1, 0, 0, 0.88f * (0.6f + 0.4f * in), -9, 9, 1, 1 - in, AMBER, gone);
            if (t < 8) { for (int i = 0; i < 5; i++) { float a = i * 1.3f, r = i == 0 ? 0 : 0.14f, d = 0.44f - 0.05f * (i % 2); Props.thing(m, KIT_HEARTHGUARD, HearthguardModels.COAL, hx + cos(a) * r, hy - d * cos(sw), hz + sin(a) * r + d * sin(sw) + 0.04f, 0, 1, 0, cos(a), 0, sin(a), 0.62f * in, -9, 9, 0.42f, 0.5f, ORANGE, 0); } }
            if (t < 12) { float on = in * (1 - smooth((t - 8) / 4)); m.light(mx, my, mz, 0.55f, ORANGE, 0.8f * on); for (int i = 0; i < 3; i++) flame(m, t, i, mx + (i - 1) * 0.12f, my, mz, 0.34f + 0.1f * (i % 2), on); }
            if (t < 5) for (int i = 0; i < 6; i++) { float f = clamp(t / 4), a = i * 1.05f + t * 0.5f, r = 0.8f * (1 - f); m.sprite(SPARK, true, hx + cos(a) * r, hy - 0.5f + 0.5f * sin(a) * r, hz + sin(a) * r, 0.14f, 0, alpha(GOLD, sin(PI * f))); }
        }
        // where they will land: a ring on the ground that closes
        float aim = span(t, 1, 7, 13, 17);
        if (aim > 0) { float r = 3.0f + 1.2f * (1 - smooth((t - 1) / 11)); m.hold(CZ); m.ring(0, r - 0.5f, alpha(ORANGE, 0)); m.ring(0, r - 0.05f, alpha(ORANGE, 0.5f * aim)); m.ring(0, r + 0.04f, alpha(RED, 0)); m.turned(SOFT, true, 0, 0.05f, CZ, 0, 1, 0, 26, 0, 0, 0.5f, 0.5f, 0, EVEN);
            for (int i = 0; i < COALS; i++) { float on = aim * smooth((t - 1.5f - 0.8f * i) / 1.6f); if (on <= 0) continue; coal(i, 99, 0, 0, 0); m.sign(SOFT, true, P[0], 0.05f, P[2], 0, 1, 0, 0.55f, 0, alpha(ORANGE, 0.85f * on)); flame(m, t, i, P[0], 0.03f, P[2], 0.34f, 0.8f * on); }          // seven little fires show where, lit one after another
            m.hold(-1); }
        for (int i = 0; i < COALS; i++) {
            float go = 8 + 0.12f * i, end = 14 + 0.75f * i;
            if (t > go && t < end + 7) {
                                float hopped = 11.3f + 0.15f * i, last = Math.min(t, hopped), first = Math.max(go, t - 7);      // the tail: one arc of smoke up to where it bounces, it spreads and thins out
                if (last > first + 0.2f) {
                    for (int q = 0; q <= 8; q++) { float f = q / 8f, w = mix(first, last, f), old = t - w; coal(i, w, mx, my, mz); m.point(P[0] + 0.06f * sin(w * 2 + i) * old, P[1] + 0.07f * old, P[2], 0.07f + 0.055f * old, alpha(blend(SOOT, ASH, 0.5f + 0.4f * rnd(i, 45)), 0.62f * Math.min(1, f * 4) * Math.min(1, (1 - f) * 8) * (1 - old / 7))); }
                    m.ribbon(SOFT, false, 0, 0.5f);
                }
                if (t < end) { for (int q = 0; q <= 5; q++) { float f = q / 5f; coal(i, Math.max(go, t - 1.7f * (1 - f)), mx, my, mz); m.point(P[0], P[1], P[2], 0.02f + 0.15f * f, alpha(blend(RED, GOLD, f), 0.9f * f)); } m.ribbon(SOFT, true, 0, 0.5f); }
                if (t < end) { coal(i, t, mx, my, mz); float a = t * 0.9f + i; m.hold(P[2]); Props.thing(m, KIT_HEARTHGUARD, HearthguardModels.COAL, P[0], P[1], P[2], 0, cos(a), sin(a), 1, 0, 0, 1.15f, -9, 9, 0.42f, 0.55f, ORANGE, 0); m.sprite(SOFT, true, P[0], P[1], P[2], 0.55f, 0, alpha(ORANGE, 0.70f)); m.hold(-1); }
                float hop = 11.3f + 0.15f * i, b = (t - hop) / 5; if (b > 0 && b < 1) { m.hold(CZ); coal(i, hop, mx, my, mz); if (i % 2 == 0) m.sign(SOFT, true, P[0], 0.05f, P[2], 0, 1, 0, 0.8f, 0, alpha(ORANGE, 0.8f * (1 - b))); sparks(m, 4, i, P[0], 0.1f, P[2], 0.7f, 0.6f, b); m.hold(-1); }
            }
            if (t >= end) burst(m, t, t - end, i);
        }
        if (t > 15) {                                                             // the one fire they become
            m.hold(CZ); float on = smooth((t - 15) / 5) * (1 - smooth((t - 28) / 11)), h = 2.7f * (0.3f + 0.7f * smooth((t - 15) / 6)) * (1 - 0.6f * smooth((t - 28) / 11));
            m.sprite(SOFT, true, 0, 0.9f, CZ, 3.0f, 0, alpha(ORANGE, 0.28f * on)); m.sign(SOFT, true, 0, 0.05f, CZ, 0, 1, 0, 3.6f, 0, alpha(ORANGE, 0.55f * on));
            for (int o = 0; o < 2; o++) { for (int q = 0; q <= 5; q++) { float f = q / 5f; m.ring(h * f * (o == 0 ? 0.92f : 1.1f), (o == 0 ? 1.55f : 0.9f) * (0.80f + 0.75f * f - 1.35f * f * f), alpha(blend(ORANGE, RED, f), on * (o == 0 ? 0.55f : 0.42f) * (1 - f) * (1 + 0.6f * f) * Math.min(1, 0.15f + 4 * f))); } m.turned(FLAME, true, 0, 0.03f, CZ, 0.05f * sin(t * 0.3f), 1, 0.04f * cos(t * 0.25f), 14, o == 0 ? 3 : 2, 0.9f, t * (o == 0 ? 0.075f : 0.11f), t * 0.010f * (o == 0 ? 1 : -1), 0.25f, EVEN); }
            for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + 0.4f, d = i == 0 ? 0 : 1.05f; flame(m, t, i, cos(a) * d, 0.05f, CZ + sin(a) * d, h * (i == 0 ? 1.15f : 0.66f + 0.18f * sin(t * 0.6f + i * 2)), 0.62f * on); }
            for (int i = 0, n = m.some(12, 7); i < n; i++) { float f = frac(t * 0.035f + i / (float) n); puff(m, i, t, (0.25f + 0.5f * f) * sin(i * 2.4f) + 0.25f * f, h * 0.75f + 2.0f * f, CZ + (0.25f + 0.5f * f) * cos(i * 2.4f), 0.45f + 0.75f * f, blend(SOOT, ASH, 0.4f * f), 0.85f * on * sin(PI * f)); }
            m.hold(-1);
        }
    }

    private static void burst(MagicMesh m, float t, float s, int i) {
        coal(i, 99, 0, 0, 0);
        float x = P[0], z = P[2], e = s / 7; if (e >= 1) return;
        m.hold(CZ);
        float f = (1 - e) * (1 - e); m.light(x, 0.45f, z, 1.1f * f + 0.1f, ORANGE, f); if (i % 3 == 0) m.wave(x, 0.09f, z, 0, 1, 0, 1.9f, s / 6, ORANGE); sparks(m, m.some(4, 3), i * 3, x, 0.2f, z, 1.5f, 1.4f, e);
        for (int o = 0; o < 2; o++) { for (int q = 0; q <= 3; q++) { float g = q / 3f, h = (o == 0 ? 1.45f : 2.1f) * ease(e); m.ring(h * g, (0.22f + (o == 0 ? 0.95f : 0.40f) * ease(e) * g * g) * (1 + 0.3f * e), alpha(blend(blend(AMBER, ORANGE, e), RED, g), (q == 0 ? 0.30f : q == 1 ? 0.90f : q == 2 ? 0.62f : 0) * (1 - e))); }
        m.turned(FLAME, true, x, 0.03f, z, 0, 1, 0, 8, 2, 0.7f, -s * 0.09f, i + o * 0.4f, 0.12f, EVEN); }
        m.hold(-1);
    }

    // ------------------------------------------------------------------ Mind the Door
    private static final float DX = 0.10f, DZ = 1.30f, DS = 0.92f;

    /** A whole house door grows out of a line of fire in front of the shield, flames stream back round its edges while they run, and at the end it slams down flat and goes up in sparks. */
    private static void door(MagicMesh m, float t) {
        if (t >= 30) return;
        float up = ease((t - 0.5f) / 5.5f), tall = 2.78f, run = smooth((t - 3) / 4) * (1 - smooth((t - 17) / 2.5f)), fall = clamp((t - 17.5f) / 3.2f), th = 1.571f * (float) Math.pow(fall, 2.4), after = t - 20.7f, gone = clamp((after - 1.5f) / 6);
        if (after > 0 && after < 3) th -= 0.10f * sin(PI * after / 3);
        float dy = 0.02f + 0.10f * (th / 1.571f), ct = cos(th), st = sin(th);
        if (gone < 1) Props.thing(m, KIT_HEARTHGUARD, HearthguardModels.DOOR, DX, dy, DZ, 0, ct, st, 1, 0, 0, DS, -9, up * tall, 0.40f, Math.max(1 - smooth((t - 3) / 5), gone * 0.8f), AMBER, gone);
        if (up < 1 && t > 0.5f) {                                                 // the burning edge it grows from
            float y = up * tall * DS, w = 0.86f * DS * (y < 1.7f ? 1 : (float) Math.sqrt(clamp(1 - (y - 1.7f) * (y - 1.7f) / 0.85f)));
            line(m, DX - w, y, DZ, DX + w, y, DZ, 0.05f, AMBER, 1 - up * 0.6f); wall(m, t * 1.4f, 2, DX - w, y - 0.04f, DZ, DX + w, y - 0.04f, DZ, 0.7f, Math.min(1, 2.6f - 2.6f * up));
        }
        if (fall <= 0) { float on = smooth((t - 4) / 3); m.light(DX, 2.02f * DS, DZ + 0.16f, 0.5f, AMBER, 0.55f * on); m.light(DX, 2.02f * DS, DZ - 0.16f, 0.4f, AMBER, 0.35f * on); }
        if (run > 0) {
            for (int o = 0; o < 2; o++) {                                          // the wind of fire round the door: open in the middle, so they can be seen behind it
                for (int q = 0; q <= 4; q++) for (int k = 0; k <= 16; k++) {
                    float f = q / 4f, a = -0.35f + (PI + 0.70f) * k / 16f, r = 1 + (o == 0 ? 0.30f : 0.12f) * f + 0.05f * sin(k * 1.9f + t * 0.8f) * f, x = DX + cos(a) * 0.93f * r * DS, y = 1.42f + sin(a) * (sin(a) > 0 ? 1.36f : 1.4f * 2.2f) * r * DS * (sin(a) > 0 ? 1 : 0.9f);
                    m.node(x, Math.max(0.06f, y), DZ + 0.12f - (o == 0 ? 2.5f : 1.5f) * f * run, k / 4f, 0.55f * f - t * (o == 0 ? 0.13f : 0.19f), alpha(blend(o == 0 ? ORANGE : AMBER, RED, Math.min(1, f * 1.6f)), run * (o == 0 ? 0.74f : 0.60f) * (1 - f) * (q == 0 ? 0.70f : 1) * clamp(Math.min(k, 16 - k) * 0.4f)));
                }
                m.net(FLAME, true, 17);
            }
            for (int i = 0; i < 10; i++) {                                         // long tongues that whip in it
                float a = -0.1f + (PI + 0.2f) * i / 9f, l = (1.6f + 1.1f * rnd(i, 51)) * run;
                for (int q = 0; q <= 6; q++) { float f = q / 6f, w = 0.14f * sin(f * 7 - t * 1.1f + i * 2) * f; m.point(DX + cos(a) * (0.90f + 0.25f * f + w) * DS, Math.max(0.1f, 1.45f + sin(a) * (1.28f + 0.22f * f + w) * DS), DZ + 0.05f - l * f, 0.13f * (1 - f) + 0.02f, alpha(blend(AMBER, RED, f), 0.8f * run * (1 - f))); }
                m.ribbon(RIBBON, true, 1, -t * 0.12f);
            }
            for (int s = -1; s <= 1; s += 2) for (int i = 0; i < 4; i++) { float f = frac(t * 0.11f + i / 4f); m.streak(LICK, true, DX + s * 0.70f, 0.55f * (1 - f), DZ - 0.45f - 2.5f * f, 0, -0.5f * (1 - f), 0.35f, 0.17f * (1 - f), alpha(AMBER, run * Math.min(f * 6, 1 - f)), alpha(ORANGE, run * Math.min(f * 6, 1 - f))); }
            for (int i = 0, n = m.some(12, 6); i < n; i++) { float f = frac(t * 0.14f + rnd(i, 53)), x = DX + (rnd(i, 54) * 2 - 1) * 0.8f; m.streak(SPARK, true, x * (1 + 0.6f * f), 0.08f + 0.8f * f * (1 - f) * (1 + rnd(i, 55)), DZ - 2.4f * f, 0, 0.05f, 0.45f, 0.07f, alpha(ORANGE, 0), alpha(GOLD, run * (1 - f))); }
        }
        if (after > 0) {
            float e = after / 9, cz = DZ + 1.35f * DS;
            float f = clamp(1 - after / 4); if (f > 0) m.sign(SOFT, true, DX, 0.05f, cz, 0, 1, 0, 2.4f, 0, alpha(AMBER, 0.8f * f));
            if (e < 1) for (int i = 0; i < 14; i++) { float a = i * TAU / 14, x = cos(a), z = sin(a), o = 0.4f + 0.9f * ease(e); puff(m, i, t, DX + x * (0.8f + o), 0.12f + 0.4f * e, cz + z * (1.25f + o * 0.7f), 0.28f + 0.5f * e, DUST, 0.7f * (1 - e)); }
            for (int i = 0, n = m.some(30, 14); i < n; i++) {                       // it goes up in sparks
                float g = (after - 1.5f - 4 * rnd(i, 57)) / 4.5f; if (g <= 0 || g >= 1) continue;
                float x = DX + (rnd(i, 58) * 2 - 1) * 0.8f, z = DZ + 2.5f * rnd(i, 59); m.streak(SPARK, true, x + 0.2f * sin(g * 5 + i), 0.15f + 2.0f * g, z, 0, 0.32f * (1 - g), 0, 0.10f * (1 - g) + 0.02f, alpha(ORANGE, 0.6f * (1 - g)), alpha(i % 3 == 0 ? CREAM : GOLD, 1 - g));
            }
            float burn = sin(PI * clamp((after - 0.5f) / 8)); for (int i = -1; i <= 1; i++) wall(m, t, i, DX + i * 0.72f, 0.10f, DZ + 0.05f, DX + i * 0.62f, 0.10f, DZ + 2.45f - 0.3f * i * i, i == 0 ? 0.95f : 0.75f, burn);
        }
    }

    // ------------------------------------------------------------------ Chimney Smoke
    private static final int COURSES = 11; private static final float KZ = 8, TOP = COURSES * 0.30f + 1.24f;

    /** How crooked it is, course by course. */
    private static float bendX(float i) { return 0.20f * sin(i * 0.52f) + 0.018f * i; }
    private static float bendZ(float i) { return 0.13f * sin(i * 0.71f + 0.9f) - 0.10f; }

    /** A crooked chimney builds itself course by course out of the ground; heavy smoke wells over its rim, runs down it and rolls out flat with a warm light in it; then the chimney sinks again. */
    private static void chimney(MagicMesh m, float t) {
        if (t >= 60) return;
        m.hold(KZ);
        float sunk = TOP * (float) Math.pow(clamp((t - 45) / 12), 1.7), back = smooth((t - 45) / 11), on = smooth((t - 12.5f) / 6) * (1 - smooth((t - 50) / 7)), dig = Math.max(span(t, 1, 3, 11, 15), span(t, 45, 47, 55, 59));
        float seal = span(t, 0.5f, 3, 14, 20);
        if (seal > 0) m.sigil(SIGN_HEARTHGUARD, 0, 0.05f, KZ, 0, -1, 0, 2.3f, 1.9635f - 0.02f * t, -0.05f, t / 9, clamp((t - 13) / 7), alpha(ORANGE, 0.9f), alpha(GOLD, 0.75f));
        for (int i = 0; i <= COURSES; i++) {
            float b = (t - 2 - i * 0.86f) / 2.6f; if (b <= 0) break;
            float y = i * 0.30f - 0.42f * (1 - back(b)) - sunk, s = 0.86f + 0.14f * smooth(b), yaw = 0.11f * sin(i * 1.3f) + (1 - smooth(b)) * 0.7f, hot = 0.75f * (1 - smooth((b - 0.4f) / 1.8f)); if (y + (i == COURSES ? 1.3f : 0.3f) <= 0) continue;
            put(m, i == COURSES ? HearthguardModels.POT : HearthguardModels.COURSE, bendX(i), y, KZ + bendZ(i), yaw + (i == COURSES ? 0.06f : (i * 3 % 4) * 1.5708f), s, Math.max(-9, -y / s), 1, hot, AMBER, 0);
            if (b < 1.6f) { float g = clamp(b / 1.6f); for (int k = 0; k < 4; k++) puff(m, i + k, t, bendX(i) + cos(k * 1.57f + 0.8f) * (0.75f + 0.45f * g), Math.max(0.1f, y + 0.1f), KZ + bendZ(i) + sin(k * 1.57f + 0.8f) * (0.75f + 0.45f * g), 0.16f + 0.22f * g, DUST, 0.7f * (1 - g)); }
        }
        if (dig > 0) for (int i = 0; i < 10; i++) { float f = frac(t * 0.08f + rnd(i, 61)), a = i * TAU / 10; puff(m, i, t, cos(a) * (0.8f + 0.7f * f), 0.12f + 0.45f * f, KZ + sin(a) * (0.8f + 0.7f * f), 0.28f + 0.4f * f, DUST, 0.6f * dig * sin(PI * f)); }
        if (t > 12) {
            float mouth = TOP - sunk, bx = bendX(COURSES), bz = KZ + bendZ(COURSES), far = (t - 12.5f) / 15;
            if (mouth > 0.4f) { m.sprite(SOFT, true, bx, mouth, bz, 0.85f, 0, alpha(ORANGE, 0.75f * smooth((t - 12) / 2) * (1 - smooth((t - 44) / 5)))); }
            float wide = 5.0f * ease(far) * (1 - 0.82f * back), thick = 1 - 0.5f * back;
            // the light inside the bank: under the smoke, so it shines through its thin places
            for (int i = 0; i < 6; i++) { float a = i * 2.1f + t * 0.012f, r = i == 0 ? 0 : 1.1f + 0.42f * i, g = clamp(wide - r); m.sign(SOFT, true, cos(a) * r, 0.16f, KZ + sin(a) * r, 0, 1, 0, 1.9f, 0, alpha(i % 2 == 0 ? ORANGE : AMBER, 0.65f * on * g * (0.78f + 0.22f * sin(t * 0.21f + i * 1.9f)))); }
            for (int o = 0; o < 2; o++) {                                          // the bank itself: two slow lumpy skins, flat in the middle and rolled over at the rim
                for (int r = 0; r <= 6; r++) for (int q = 0; q <= 20; q++) {
                    float f = r / 6f, a = q * TAU / 20, R = wide * (0.12f + 0.88f * (float) Math.sqrt(f)) * (1 + 0.07f * sin(a * 3 + o * 2 + t * 0.03f) * f), y = (0.42f + 0.30f * o + 0.20f * sin(a * 4 + R * 2.2f - t * 0.10f + o * 2) + 0.12f * sin(a * 7 - R * 1.5f + t * 0.06f)) * (float) Math.sqrt(Math.max(0, 1 - f * f * 0.98f)) * thick * Math.min(1, wide * 0.4f);
                    m.node(cos(a) * R, 0.06f + Math.max(0, y), KZ + sin(a) * R, q / 20f * 5, R * 0.34f - t * 0.018f * (1 + o), alpha(blend(SOOT, ASH, 0.10f + 0.30f * o + 0.15f * sin(a * 2 + r)), on * (o == 0 ? 1 : 0.86f) * (r == 6 || r == 0 ? 0 : r == 1 ? 0.35f : r == 5 ? 0.6f : 1)));
                }
                m.net(SMOKE, false, 21);
            }
            int n = m.some(30, 14);
            for (int i = 0; i < n; i++) {                                          // and what curls up out of it, most of it at the rolling edge
                float r = (0.35f + 0.60f * (float) Math.sqrt((i + 0.5f) / n)) * wide, a = i * 2.4f + t * 0.010f, s = (0.75f + 0.45f * rnd(i, 63)) * (1 - 0.3f * back);
                puff(m, i, t * 1.6f, cos(a) * r, 0.15f + (0.62f * s + 0.12f * sin(t * 0.09f + i)) * thick, KZ + sin(a) * r, s, blend(SOOT, ASH, 0.10f + 0.40f * rnd(i, 65)), 0.92f * on * clamp(wide * 1.5f - 0.6f));
            }
            n = m.some(54, 24);
            for (int i = 0; i < n; i++) {                                          // what wells over the rim and runs down the bricks
                float f = frac(t * 0.030f + i / (float) n), a = i * 2.4f, r, y; if (f > far * 1.25f + 0.05f) continue;
                if (f < 0.18f) { float g = f / 0.18f; r = 0.12f + 0.42f * g; y = mouth - 0.1f + 0.62f * sin(g * 2.2f); } else { float g = (f - 0.18f) / 0.82f; r = 0.54f + 0.50f * g + 1.3f * g * g * g; y = mix(mouth + 0.40f, 0.45f, g * g * 0.55f + g * 0.45f); }
                float cx = mix(0, bx, clamp(y / TOP)); puff(m, i, t * 2, cx + cos(a) * r, Math.max(0.3f, y), KZ + sin(a) * r + (bz - KZ) * clamp(y / TOP), (0.42f + 0.50f * f) * (1 - 0.3f * back), blend(SOOT, ASH, 0.15f + 0.35f * rnd(i, 66)), 0.92f * on * clamp(f * 12) * clamp((1 - f) * 5));
            }
            for (int i = 0, k = m.some(9, 4); i < k; i++) { float f = frac(t * 0.028f + rnd(i, 67)), a = i * 2.4f, r = 0.5f + 3 * rnd(i, 68); m.sprite(SPARK, true, cos(a) * r, 0.4f + 1.9f * f, KZ + sin(a) * r, 0.12f, 0, alpha(GOLD, on * clamp(far * 2 - 0.6f) * sin(PI * f))); }
        }
        m.hold(-1);
    }

    // ------------------------------------------------------------------ Red Poker
    private static final float[] K_ARM = {0, 0, 88, 2, 0, 70, 6, 0, -24, 7.4f, 0, -30, 9, 1, 84, 19, 0, 80, 26, 0, 70, 31, 0, 88}, K_ROOT = {0, 0, 0, 2, 0, 0, 6, 0, -0.06f, 7.4f, 0, -0.06f, 9, 1, -0.09f, 19, 0, -0.09f, 26, 0, 0},
            K_LONG = {0, 0, 0.16f, 2, 0, 0.18f, 6, 0, 0.62f, 7.4f, 0, 0.60f, 9, 1, 1.30f, 11, 0, 1.24f, 19, 0, 1.20f, 26, 0, 0.18f}, K_UP = {0, 0, 110, 2, 0, 110, 6, 0, 6, 7.4f, 0, 3, 9, 1, -1, 19, 0, 0, 26, 0, 100};

    /** The hammer melts into a poker as long as seven men are wide; it heats from its point while the arm is drawn back, stabs through everything on the line and leaves a burning stripe there. */
    private static void poker(MagicMesh m, float t) {
        if (t >= 32) return;
        hand(key(t, K_ARM), 2, 4, key(t, K_ROOT));
        float hx = H[0], hy = H[1], hz = H[2], k = key(t, K_LONG), e = key(t, K_UP) * PI / 180, dy = sin(e), dz = cos(e), grip = 5.95f, there = clamp((t - 1.5f) / 1.2f) * (1 - clamp((t - 25) / 1.4f)), tx = hx, ty = hy + dy * grip * k, tz = hz + dz * grip * k;
        float slim = 0.62f / Math.max(0.62f, k), heat = smooth((t - 3) / 5) * (1 - 0.9f * smooth((t - 15) / 10)), pale = Math.max(1 - smooth((t - 1.5f) / 2.5f), smooth((t - 22) / 3));
        if (there > 0) {
            for (int i = 0; i < 9; i++) {                                          // nine lengths of it, each as hot as it is by now
                float a = i < 8 ? i * 0.5f : 4, b = i < 8 ? a + 0.5f : 9, h = clamp(heat * 1.75f - (i + 0.5f) * 0.14f), c = Math.max(h, pale); int glow = pale > h ? GOLD : blend(RED, AMBER, h);
                Props.thing(m, KIT_HEARTHGUARD, HearthguardModels.POKER, tx, ty, tz, 0, -dy, -dz, 0, -dz * slim, dy * slim, k, i == 0 ? -9 : a, b, 1, 0.94f * clamp(c * 1.5f), glow, 0);
            }
            for (int q = 0; q <= 9; q++) { float y = q * 0.62f, h = clamp(heat * 1.75f - y * 0.27f); m.ring(-y * k, 0.115f * Math.min(1, k) * (q == 0 ? 0.35f : 1), alpha(blend(RED, blend(AMBER, CREAM, clamp(h * 2.5f - 1.6f)), clamp(h * 1.5f)), 0.40f * Math.min(1, h * 1.8f) * there)); }
            m.turned(SOFT, true, tx, ty, tz, 0, dy, dz, 8, 0, 0, 0.5f, 0.5f, 0, EVEN);          // the iron itself glows, white at the point and red toward the hand
            float l = 3.6f * k * clamp(heat * 1.3f);
            if (l > 0.1f) { m.point(tx, ty + 0.12f * dy, tz + 0.12f * dz, 0.30f * k, alpha(AMBER, 0.50f * heat)); m.point(tx, ty - dy * l * 0.5f, tz - dz * l * 0.5f, 0.34f * k, alpha(ORANGE, 0.28f * heat)); m.point(tx, ty - dy * l, tz - dz * l, 0.24f * k, alpha(RED, 0)); m.ribbon(SOFT, true, 0, 0.5f); m.light(tx, ty, tz, 0.55f * heat, AMBER, heat); }
        }
        float swap = Math.max(1 - Math.abs(t - 2.1f) / 2, 1 - Math.abs(t - 26) / 2.4f);
        if (swap > 0) { m.light(hx, hy + 0.35f, hz + 0.1f, 0.95f * swap, AMBER, swap); m.sprite(SPARK, true, hx, hy + 0.4f, hz + 0.1f, 0.9f * swap, t * 0.1f, alpha(GOLD, swap)); }
        if (t > 3 && t < 9) for (int i = 0, n = m.some(16, 8); i < n; i++) {        // heat is drawn to the point in turning threads
            float f = frac(t * 0.17f + rnd(i, 71)), a = i * 2.4f + f * 3.2f, r = 0.95f * (1 - f), on = smooth((t - 3) / 2) * sin(PI * f); m.streak(SPARK, true, tx + cos(a) * r, ty + sin(a) * r, tz - 0.5f * (1 - f), -sin(a) * 0.28f - cos(a) * 0.14f, cos(a) * 0.28f - sin(a) * 0.14f, 0.12f, 0.06f, alpha(ORANGE, 0.2f * on), alpha(GOLD, on));
        }
        float w = smooth((t - 2) / 2); if (t < 13) m.sigil(SIGN_HEARTHGUARD, hx, 1.30f, 1.75f, 0, 0, 1, 0.80f, 0.14f * t, 0.16f, (t - 1.5f) / 5.5f, clamp((t - 9) / 4), alpha(ORANGE, 0.9f * w), alpha(GOLD, 0.75f * w));
        if (t < 8.2f) return;
        // the stab: a skin of fire that slides off the iron and shoots on past its point
        float s = t - 8.2f, y = 1.31f, near = 1 - smooth((t - 8.8f) / 0.5f), x = -0.27f, len = 9.1f * ease(s / 1.6f), off = clamp((s - 0.8f) / 4.5f);
        if (off < 1) for (int o = 0; o < 2; o++) {
            for (int q = 0; q <= 8; q++) { float f = q / 8f; m.ring(1.0f + (len - 1.0f) * f, (o == 0 ? 0.36f : 0.20f) * (0.25f + 1.0f * (float) Math.pow(sin(PI * Math.min(1, 0.12f + 0.86f * f)), 0.8)) * (1 + 0.9f * off), alpha(blend(o == 0 ? RED : ORANGE, AMBER, f), (1 - off) * (q == 0 ? 0 : o == 0 ? 0.70f : 0.60f))); }
            m.turned(FLAME, true, x, mix(y, hy, near), 0, 0, dy * near, 1, 9, 1, 2.2f, -t * 0.16f, t * 0.05f * (o == 0 ? 1 : -1), 1.4f, EVEN);
        }
        for (int i = 0; i < 3; i++) { float g = (s - 0.5f - 0.7f * i) / 7; if (g > 0 && g < 1) m.wave(x, y, 2.9f + 2.6f * i, 0, 0, 1, 1.0f - 0.15f * i, g, i == 1 ? GOLD : ORANGE); }
        float star = clamp(1 - (s - 0.8f) / 5); if (s > 0.8f && star > 0) { m.sprite(SPARK, true, x, y, 9.0f, 0.95f * star, 0.3f, alpha(GOLD, 0.8f * star)); m.light(x, y, 9.0f, 0.95f * star, ORANGE, 0.8f * star); sparks(m, m.some(12, 6), 9, x, y - 0.1f, 8.9f, 1.4f, 0.8f, (s - 0.8f) / 7); }
        // the stripe that stays: in the air, wavering, and on the ground under it
        float stay = smooth((s - 1) / 2) * (1 - smooth((t - 21) / 10)), bare = 0.30f + 0.70f * smooth((t - 17) / 6);      // while the iron is still there the stripe is only its shimmer
        if (stay <= 0) return;
        for (int o = 0; o < 3; o++) {
            for (int q = 0; q <= 16; q++) { float f = q / 16f, z = 1.5f + 7.4f * f, thin = sin(PI * (0.04f + 0.92f * f)); m.point(x + 0.05f * sin(z * 1.8f + t * 0.35f) * o, y + 0.06f * sin(z * 1.3f - t * 0.28f) + 0.25f * smooth((t - 16) / 14), z, (o == 0 ? 0.42f : o == 1 ? 0.17f : 0.035f) * (0.4f + 0.6f * thin), alpha(o == 0 ? ORANGE : o == 1 ? AMBER : CREAM, stay * bare * thin * (o == 0 ? 0.34f : o == 1 ? 0.92f : 0.80f * (1 - smooth((t - 20) / 7))))); }
            m.ribbon(o == 1 ? RIBBON : SOFT, true, o == 1 ? 3 : 0, o == 1 ? -t * 0.045f : 0.5f);
        }
        float up = 0.25f * smooth((t - 16) / 14); wall(m, t, 1, x, y + up, 1.7f, x, y + up, 8.9f, 0.62f * stay, stay);
        for (int o = 0; o < 2; o++) {
            for (int q = 0; q <= 10; q++) { float f = q / 10f, z = 1.4f + 7.5f * f, thin = sin(PI * (0.05f + 0.9f * f)); m.point(x + 0.07f * sin(z * 2.1f), o == 0 ? 0.03f : 0.05f, z, o == 0 ? 0.42f * thin + 0.05f : 0.24f * thin + 0.02f, o == 0 ? alpha(0xFF2A2022, 0.75f * stay) : alpha(ORANGE, 0.90f * stay)); }
            m.blade(o == 0 ? RIBBON : FLAME, o == 1, o == 0 ? 3 : 2.4f, o == 0 ? 0 : -t * 0.02f, 1, 0, 0);
        }
        wall(m, t, 4, x - 0.05f, 0.03f, 1.5f, x + 0.05f, 0.03f, 5.6f, 0.55f * stay, stay); wall(m, t, 7, x + 0.05f, 0.03f, 4.6f, x - 0.02f, 0.03f, 8.9f, 0.60f * stay, stay);
    }

    // ------------------------------------------------------------------ Fireside Stand
    /** The house of light: half its width, its back and its front, the height of the eaves. The fireplace stands at its back wall. */
    private static final float HX = 4.1f, BACK = -3.5f, FRONT = 4.3f, EAVE = 2.3f, HZ = -2.95f, HS = 1.04f;
    private static final float[] FRIENDS = {0, 0, 2.4f, 1.8f, -2.6f, 1.2f, -1.5f, 3.0f};

    private static void stand(MagicMesh m, float t) {
        if (t >= 70) return;
        float end = smooth((t - 56) / 13), lit = smooth((t - 21.5f) / 3) * (1 - smooth((t - 55) / 7));
        // the circle of the hearth writes itself on the ground from where the shield was set down
        m.sigil(SIGN_HEARTHGUARD, 0, 0.06f, 0.2f, 0, -1, 0, 4.7f, 1.9635f + 0.5f * (1 - smooth(t / 24)), -0.03f, smooth((t - 4) / 16), smooth((t - 57) / 12), alpha(ORANGE, 0.86f - 0.24f * lit), alpha(GOLD, 0.66f - 0.20f * lit));
        if (t > 7.6f && t < 17) { m.wave(0, 0.1f, 1.0f, 0, 1, 0, 1.7f, (t - 7.6f) / 6, ORANGE); }
        // the floor in the light of the fire
        if (lit > 0) { m.ring(0, 0.3f, alpha(AMBER, 0.20f * lit)); m.ring(0, 3.6f, alpha(ORANGE, 0.17f * lit)); m.ring(0, 5.6f, alpha(RED, 0)); m.turned(SOFT, true, 0, 0.045f, 0, 0, 1, 0, 22, 0, 0, 0.5f, 0.5f, 0, EVEN); }
        hearth(m, t, lit);
        house(m, t, end);
        if (t > 21.6f) {
            m.wave(-0.55f, 0.12f, 1.75f, 0, 1, 0, 4.6f, (t - 21.6f) / 6.5f, AMBER);
            sparks(m, m.some(18, 8), 3, -0.55f, 0.1f, 1.75f, 2.2f, 1.6f, (t - 21.6f) / 11);
            float f = clamp(1 - (t - 21.6f) / 5); if (f > 0) m.light(-0.55f, 0.3f, 1.75f, 1.3f * f, AMBER, f);
        }
        // a flame for every friend: it leaves the hearth on a thread of light and settles over them
        int n = m.places < 0 ? FRIENDS.length / 2 : m.places + 1;
        for (int i = 0; i < n; i++) {
            float x = 0, y = 0, z = 0;
            if (i > 0) if (m.places < 0) { x = FRIENDS[i * 2]; z = FRIENDS[i * 2 + 1]; } else { x = m.place[i * 3 - 3]; y = m.place[i * 3 - 2]; z = m.place[i * 3 - 1]; }
            friend(m, t - 1.1f * i, i, x, y, z);
        }
    }

    private static void friend(MagicMesh m, float t, int i, float x, float y, float z) {
        float go = (t - 22) / 8, on = smooth((t - 28) / 3) * (1 - smooth((t - 59 + i) / 6)), sx = 0, sy = 1.0f, sz = HZ + 0.4f, top = y + 2.62f + (i == 0 ? 0.25f : 0);
        if (go > 0 && go < 1.35f) {
            for (int q = 0; q <= 8; q++) {
                float f = q / 8f, v = clamp(ease(clamp(go)) - 0.45f * (1 - f) * (1 - clamp((go - 0.8f) / 0.5f))), h = 1 - v;
                m.point(sx + (x - sx) * v + 0.5f * sin(v * PI) * (i % 2 == 0 ? 1 : -1), sy + (top - sy) * v + 1.5f * v * h * 2, sz + (z - sz) * v, 0.01f + 0.06f * f, alpha(blend(ORANGE, GOLD, f), f * clamp(5.4f - 4 * go)));
            }
            m.ribbon(SOFT, true, 0, 0.5f);
            float v = ease(clamp(go)), h = 1 - v, fly = clamp(go * 6) * (1 - smooth((t - 28.5f) / 2.5f)); flame(m, t, i, sx + (x - sx) * v + 0.5f * sin(v * PI) * (i % 2 == 0 ? 1 : -1), sy + (top - sy) * v + 3 * v * h - 0.12f, sz + (z - sz) * v, 0.40f, fly);
        }
        if (on <= 0) return;
        float bob = 0.05f * sin(t * 0.2f + i), drop = 0.35f * (1 - smooth((t - 28) / 5));
        flame(m, t, i, x, top + bob + drop - 0.1f, z, 0.78f * on, on);
        m.sprite(SOFT, true, x, top + bob + drop + 0.16f, z, 0.95f, 0, alpha(AMBER, 0.42f * on));
        // warm light that goes slowly up round them
        for (int k = 0; k < 2; k++) { float f = frac(t * 0.03f + k * 0.5f + i * 0.2f), a = sin(PI * f) * on; m.ring(-0.30f, 0.60f, alpha(ORANGE, 0)); m.ring(0, 0.62f, alpha(GOLD, 0.55f * a)); m.ring(0.08f, 0.62f, alpha(AMBER, 0)); m.turned(SOFT, true, x, y + 0.2f + 1.6f * f, z, 0, 1, 0, 10, 0, 0, 0.5f, 0.5f, 0, EVEN); }
    }

    /** The fireplace that comes out of the ground behind them, its fire, the kettle and the smoke over the roof. */
    private static void hearth(MagicMesh m, float t, float lit) {
        float up = ease((t - 6) / 15), down = smooth((t - 58) / 11), high = 4.66f * HS, sunk = high * (1 - up * (1 - down)), y = -sunk;
        if (t <= 6 || down >= 1) return;
        put(m, HearthguardModels.FIREPLACE, 0, y, HZ, 0, HS, sunk / HS, 1, 0, 0, 0);
        float dig = Math.max(span(t, 6, 8, 18, 22), span(t, 57, 59, 65, 69));
        if (dig > 0) for (int i = 0, n = m.some(14, 8); i < n; i++) { float f = frac(t * 0.07f + rnd(i, 5)), a = TAU * i / n, c = cos(a), s = sin(a), r = 1.1f + 0.7f * f; puff(m, i, t, c * r * 1.7f, 0.15f + 0.5f * f, HZ + 0.1f + s * r * 1.15f, 0.35f + 0.5f * f, DUST, 0.5f * dig * sin(PI * f)); }
        float gone = 1 - down * 4;
        if (gone <= 0) return;
        float swing = 0.10f * sin(t * 0.28f) * clamp((t - 12) / 4) * (1 + 1.4f * clamp(1 - Math.abs(t - 24) / 5)), hook = 1.66f * HS + y;
        if (hook > 0.9f) Props.thing(m, KIT_HEARTHGUARD, HearthguardModels.KETTLE, 0, hook, HZ + 0.02f, sin(swing), cos(swing), 0, cos(swing), -sin(swing), 0, 0.72f, -99, 99, 1, 0, 0, 0);
        float fire = 0.25f * smooth((t - 14) / 6) + 0.75f * lit, fz = HZ - 0.18f, fy = y + 0.52f;
        if (fy < 0.1f) return;
        m.sprite(SOFT, true, 0, fy + 0.35f, HZ + 0.05f, 1.25f, 0, alpha(ORANGE, 0.55f * fire));
        for (int i = 0; i < 6; i++) flame(m, t * 1.2f, i * 3 + 1, (i - 2.5f) * 0.235f, fy + 0.10f * (i % 2), fz + 0.16f * (i % 2), (i % 2 == 0 ? 0.62f : 0.92f) * (0.35f + 0.65f * fire) * (0.92f + 0.12f * sin(t * 0.5f + i * 2)), clamp(fire * 1.3f));
        for (int k = -1; k <= 1; k += 2) flame(m, t, 7 + k, k * 1.45f * HS, y + 2.52f * HS, HZ + 0.2f * HS, 0.26f, lit);
        if (lit > 0) {                                                             // the light that falls out of it over the hearthstone, and sparks that climb
            for (int q = 0; q <= 3; q++) { float f = q / 3f, w = 0.8f + 1.9f * f, l = (1 - f) * lit * (0.9f + 0.1f * sin(t * 0.7f)); m.node(-w, 0.08f + 0.17f * (1 - f), HZ + 0.4f + 3.2f * f, 0.5f, 0.5f, 0); m.node(-w * 0.4f, 0.08f + 0.17f * (1 - f), HZ + 0.4f + 3.2f * f, 0.5f, 0.5f, alpha(AMBER, 0.55f * l)); m.node(w * 0.4f, 0.08f + 0.17f * (1 - f), HZ + 0.4f + 3.2f * f, 0.5f, 0.5f, alpha(AMBER, 0.55f * l)); m.node(w, 0.08f + 0.17f * (1 - f), HZ + 0.4f + 3.2f * f, 0.5f, 0.5f, 0); }
            m.net(SOFT, true, 4);
            for (int i = 0, n = m.some(9, 4); i < n; i++) { float f = frac(t * 0.035f + rnd(i, 8)); m.sprite(SPARK, true, 0.9f * (rnd(i, 9) - 0.5f) + 0.25f * sin(t * 0.15f + i), 0.8f + 1.9f * f, HZ + 0.35f + 1.1f * f * rnd(i, 10), 0.11f * (1 - f) + 0.03f, 0, alpha(i % 2 == 0 ? GOLD : AMBER, lit * sin(PI * f))); }
            for (int k = 0; k < 2; k++) {                                          // steam from the spout
                for (int q = 0; q <= 6; q++) { float f = q / 6f; m.point(0.43f + 0.10f * f + 0.10f * sin(f * 5 - t * 0.22f + k * 2) * f, hook - 0.42f + 0.85f * f, HZ + 0.12f + 0.35f * f, 0.03f + 0.09f * f, alpha(CREAM, 0.55f * lit * sin(PI * (0.1f + 0.85f * f)))); }
                m.ribbon(RIBBON, false, 1, -t * 0.05f - 0.4f * k);
            }
        }
        if (y > -0.2f) for (int i = 0, n = m.some(9, 5); i < n; i++) {              // smoke over the roof
            float f = frac(t * 0.022f + i / (float) n), on = clamp((t - 20 - 16 * f) / 6) * sin(PI * Math.min(1, 0.12f + f)) * (1 - smooth((t - 55) / 9));
            puff(m, i, t, 0.5f * sin(f * 5 + 1) * f + 0.9f * f * f, high + 0.1f + 2.3f * f, HZ - 0.5f - 0.3f * f, 0.32f + 0.62f * f, ASH, 0.95f * on);
        }
    }

    /** The room of light: posts and walls grow from the ground, the two halves of the roof lean in and close softly over everyone; at the end it goes up in motes. */
    private static void house(MagicMesh m, float t, float end) {
        float wall = smooth((t - 12) / 9), roof = smooth((t - 17) / 9), on = clamp((t - 12) / 4) * (1 - end), beat = 1 + 0.55f * clamp(1 - Math.abs(t - 24.5f) / 4);
        if (wall <= 0 || on <= 0) return;
        float h = EAVE * wall, len = 4.64f * smooth((t - 17) / 6), a = mix(1.85f, 0.489f, roof), dx = cos(a) * len, dy = sin(a) * len, lift = 0.7f * end;
        int frame = blend(AMBER, GOLD, 0.5f);
        for (int s = -1; s <= 1; s += 2) {
            float x = s * HX, tx = x - s * dx, ty = h + dy + lift;
            // the wall is a curtain of lamp light: slow soft folds, strongest at the ground
            for (int r = 0; r <= 3; r++) for (int q = 0; q <= 14; q++) { float f = r / 3f, g = q / 14f; m.node(x, f * h + lift, mix(BACK, FRONT, g), 0.5f, 0.5f, alpha(blend(ORANGE, GOLD, f), on * beat * fold(t, q, s) * (r == 0 ? 0.50f : r == 1 ? 0.26f : r == 2 ? 0.17f : 0.26f))); }
            m.net(SOFT, true, 15);
            if (len > 0.05f) {                                                     // its half of the roof
                for (int r = 0; r <= 3; r++) for (int q = 0; q <= 14; q++) { float f = r / 3f, g = q / 14f; m.node(x - s * dx * f, h + dy * f + lift, mix(BACK, FRONT, g), 0.5f, 0.5f, alpha(blend(ORANGE, GOLD, f), on * beat * fold(t + 9, q, -s) * (r == 0 ? 0.26f : r == 1 ? 0.15f : r == 2 ? 0.20f : 0.42f))); }
                m.net(SOFT, true, 15);
                for (int k = 0; k < 2; k++) line(m, x + s * dx * 0.07f, h - dy * 0.07f + lift, k == 0 ? BACK : FRONT, tx, ty, k == 0 ? BACK : FRONT, 0.040f, frame, on);
                for (int k = 1; k < 4; k++) line(m, x - s * dx * k / 4, h + dy * k / 4 + lift, BACK, x - s * dx * k / 4, h + dy * k / 4 + lift, FRONT, 0.012f, AMBER, 0.55f * on);
                line(m, tx, ty, BACK, tx, ty, FRONT, 0.034f, frame, on);
            }
            for (int k = 0; k < 2; k++) line(m, x, lift, k == 0 ? BACK : FRONT, x, h + lift, k == 0 ? BACK : FRONT, 0.045f, frame, on);
            line(m, x, h + lift, BACK, x, h + lift, FRONT, 0.034f, frame, on); line(m, x, 0.06f + lift, BACK, x, 0.06f + lift, FRONT, 0.034f, frame, on);
            float w = smooth((t - 19 - s) / 5);
            if (w > 0) for (int k = 0; k < 2; k++) window(m, x, 1.32f + lift, k == 0 ? -1.15f : 2.15f, w * on * beat);
        }
        for (int k = 0; k < 2; k++) {                                              // the two gable ends
            float z = k == 0 ? BACK : FRONT;
            line(m, -HX, h + lift, z, HX, h + lift, z, 0.028f, frame, 0.9f * on);
            line(m, -HX, 0.06f + lift, z, k == 0 ? HX : -1.05f, 0.06f + lift, z, 0.028f, frame, on); if (k == 1) line(m, 1.05f, 0.06f + lift, z, HX, 0.06f + lift, z, 0.028f, frame, on);
            float g = smooth((t - 23) / 4) * on;
            if (g > 0) { line(m, -HX * 0.36f, EAVE + 1.4f + lift, z, HX * 0.36f, EAVE + 1.4f + lift, z, 0.018f, AMBER, 0.8f * g); for (int s = -1; s <= 1; s += 2) line(m, s * HX * 0.60f, EAVE + lift, z, s * HX * 0.22f, EAVE + 1.4f + lift, z, 0.018f, AMBER, 0.8f * g); }
            if (g > 0) {                                                           // lamp light in the gable, open where the door is
                for (int r = 0; r <= 4; r++) for (int q = 0; q <= 8; q++) {
                    float f = r / 4f, u = q / 4f - 1, y = f < 0.5f ? f * 2 * EAVE : EAVE + (f - 0.5f) * 2 * 2.18f, half = HX * (f < 0.5f ? 1 : 2 - 2 * f); boolean gap = k == 1 && r < 3 && Math.abs(u) < 0.3f;
                    m.node(u * half, 0.06f + y + lift, z, 0.5f, 0.5f, alpha(blend(ORANGE, GOLD, f), gap ? 0 : g * beat * fold(t, q, k * 2 - 1) * (k == 0 ? 0.42f : 0.26f) * (r == 0 ? 1.4f : r == 4 ? 1.2f : 0.7f)));
                }
                m.net(SOFT, true, 9);
            }
            if (k == 1 && g > 0) {                                                 // an open door to the front, a round window over it
                for (int o = 0; o < 2; o++) { for (int q = 0; q <= 12; q++) { float f = q / 12f, b = PI * clamp((f - 0.22f) / 0.56f), py = f < 0.22f ? 1.35f * f / 0.22f : f > 0.78f ? 1.35f * (1 - f) / 0.22f : 1.35f + 0.8f * sin(b); m.point(-1.05f * cos(b), 0.06f + py + lift, z, o == 0 ? 0.15f : 0.034f, alpha(o == 0 ? AMBER : CREAM, (o == 0 ? 0.26f : 0.9f) * g)); } m.ribbon(SOFT, true, 0, 0.5f); }
                m.ring(0, 0.02f, alpha(AMBER, 0.34f * g)); m.ring(0, 0.36f, alpha(AMBER, 0.22f * g)); m.ring(0, 0.385f, alpha(CREAM, 0.8f * g)); m.ring(0, 0.41f, alpha(AMBER, 0.2f * g)); m.ring(0, 0.52f, alpha(AMBER, 0)); m.turned(SOFT, true, 0, EAVE + 0.72f + lift, z, 0, 0, 1, 14, 0, 0, 0.5f, 0.5f, 0, EVEN);
            }
        }
        for (int i = 0, n = m.some(26, 10); i < n; i++) {                          // motes: few while it stands, many when it goes
            float f = frac(t * 0.018f + rnd(i, 21)), q = i % 3 == 0 ? 0.6f * on * roof : 1.0f * sin(PI * end), x = (rnd(i, 22) * 2 - 1) * HX, z = mix(BACK, FRONT, rnd(i, 23)); if (i % 2 == 0) x = Math.signum(x) * HX;
            m.sprite(SPARK, true, x, 0.3f + 3.6f * f + 1.2f * end, z, 0.09f + 0.10f * rnd(i, 24), 0, alpha(i % 4 == 0 ? CREAM : GOLD, q * sin(PI * f)));
        }
    }

    private static float fold(float t, int q, int s) { return 0.78f + 0.30f * sin(q * 1.35f + t * 0.10f * s) + 0.16f * sin(q * 2.9f - t * 0.07f); }

    /** A window in a side wall with lamp light in it. */
    private static void window(MagicMesh m, float x, float y, float z, float on) {
        if (on <= 0.02f) return;
        on = Math.min(1, on);
        for (int r = 0; r <= 2; r++) for (int q = 0; q <= 2; q++) m.node(x, y + (r - 1) * 0.55f, z + (q - 1) * 0.46f, 0.5f, 0.5f, alpha(r == 1 && q == 1 ? CREAM : AMBER, (r == 1 && q == 1 ? 0.55f : 0.32f) * on));
        m.net(SOFT, true, 3);
        for (int s = -1; s <= 1; s++) { line(m, x, y - 0.55f, z + s * 0.46f, x, y + 0.55f, z + s * 0.46f, s == 0 ? 0.014f : 0.024f, GOLD, on); line(m, x, y + s * 0.55f, z - 0.46f, x, y + s * 0.55f, z + 0.46f, s == 0 ? 0.014f : 0.024f, GOLD, on); }
    }
}
