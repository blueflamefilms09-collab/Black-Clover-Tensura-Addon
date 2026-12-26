package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * White Hunt: out of the frost sigil at her feet six threads of cold rise, and each lets one arm of a snow crystal grow over her. When it is whole the blizzard starts, and three ice wolves run in it, their breath streaming behind them.
 * Every foe inside wears a small crystal over its head. In the end the storm is drawn into the crystal and it breaks. The wolves and the fangs round the field are solid (white_hunt_solids.py).
 */
final class WhiteHunt {
    private static final int WHITE = 0xFFF6FCFF, PALE = 0xFFD6F2FF, ICE = 0xFF8FE4FF, BLUE = 0xFF3FA6EE, DEEP = 0xFF2468D8, NAVY = 0xFF1C3A86;
    private static final float TAU = 6.2832f, R = 12, CY = 6.6f, BIG = 3.9f, WHOLE = 12, BREAK = 64;
    private static final float[] FOES = {4.4f, 4.2f, -5.2f, 5.4f, 2.2f, -6};
    /** How you see a place (0-9, MagicMesh.facing), and the plane of the crystal that hangs there: its right, up and front. Render thread only. */
    private static final float[] seen = new float[10], rt = new float[3], up = new float[3], out = new float[3];

    /** Near enough for the soft glow under things. */
    private static boolean near;

    private WhiteHunt() {}

    static void draw(MagicMesh m, float t) {
        if (t >= 80) return;
        near = m.some(10, 1) >= 5;
        m.sigil(SIGIL_FROST, 0, 0.06f, 0, 0, 1, 0, 3.4f, t * 0.025f, 0.12f, t / 8, smooth((t - 13) / 9), ICE, WHITE);
        threads(m, t);
        ground(m, t);
        blizzard(m, t);
        for (int k = 0; k < 3; k++) trail(m, t, k);
        heart(m, t);
        marks(m, t);
    }

    // ------------------------------------------------------------------ the crystal
    /** Hangs a plane at a place: turned to you, but swaying, so that its depth shows. */
    private static void plane(MagicMesh m, float x, float y, float z, float sway, float nod) {
        m.facing(x, y, z, seen);
        float c = cos(sway), s = sin(sway), e = cos(nod), n = sin(nod);
        for (int k = 0; k < 3; k++) { rt[k] = seen[3 + k] * c + seen[k] * s; float d = seen[k] * c - seen[3 + k] * s; up[k] = seen[6 + k] * e + d * n; out[k] = d * e - seen[6 + k] * n; }
    }

    /** One sheet of a snow crystal in that plane. Arm i has grown {@code arms - i} (0..1); {@code broken} lets the arms fly off and burn away from the tips. */
    private static void crystal(MagicMesh m, boolean light, float x, float y, float z, float half, float turn, float lift, float arms, float broken, int argb) {
        for (int i = 0; i < 6; i++) {
            float g = clamp(arms - i);
            if (g <= 0) continue;
            float a = turn + TAU * i / 6, off = half * (0.1f * broken + 1.1f * broken * broken) * (0.7f + 0.6f * rnd(i, 3)), c = cos(a), s = sin(a), spin = a + broken * (rnd(i, 4) - 0.5f) * 1.8f, C = cos(spin), S = sin(spin), up_ = lift + broken * (rnd(i, 5) - 0.4f) * half * 0.6f;
            float bx = x + (rt[0] * c + up[0] * s) * off + out[0] * up_, by = y + (rt[1] * c + up[1] * s) * off + out[1] * up_ - 1.4f * broken * broken * half * rnd(i, 6), bz = z + (rt[2] * c + up[2] * s) * off + out[2] * up_;
            int col = alpha(argb, (0.12f + 0.88f * g) * (1 - broken));                 // its height falls towards the tip, so this is what makes it grow
            m.point(bx, by, bz, half * 0.5774f, col);
            m.point(bx + (rt[0] * C + up[0] * S) * half, by + (rt[1] * C + up[1] * S) * half, bz + (rt[2] * C + up[2] * S) * half, half * 0.5774f, col);
            m.blade(RIME, light, 1, 0, rt[0] * -S + up[0] * C, rt[1] * -S + up[1] * C, rt[2] * -S + up[2] * C);
        }
    }

    private static float arms(float t) { return Math.max(0, (t - 2.6f) / 1.5f); }

    private static void heart(MagicMesh m, float t) {
        float br = clamp((t - BREAK) / 12), grow = smooth(t / 5), full = span(t, 9, 12, 14, 24) + smooth((t - 54) / 9) * (1 - clamp((t - BREAK) / 4)), y = CY + 0.15f * sin(t * 0.1f), turn = 0.5236f + t * 0.012f, arms = arms(t);
        if (br >= 1) return;
        plane(m, 0, y, 0, 0.42f * sin(t * 0.055f), 0.2f + 0.12f * sin(t * 0.041f));
        float keep = grow * (1 - br);
        m.sprite(SOFT, false, -out[0], y - out[1], -out[2], BIG * 1.5f * grow, 0, alpha(NAVY, 0.5f * keep));                // a little night behind it, so it reads against a bright sky
        m.sprite(SOFT, true, 0, y, 0, BIG * (1.25f + 0.45f * full), 0, alpha(BLUE, (0.3f + 0.1f * full) * keep));
        m.sigil(SIGIL_FROST, -out[0] * 0.5f, y - out[1] * 0.5f, -out[2] * 0.5f, out[0], out[1], out[2], 1.9f, -t * 0.04f, 0.1f, t / 5, smooth((t - BREAK) / 7), BLUE, NAVY & 0xFFFFFF);
        crystal(m, false, 0, y, 0, BIG * 1.01f, turn, -0.16f, arms, br, alpha(DEEP, 0.95f));                                // deep ice, clear ice, and the light on its ridges
        crystal(m, true, 0, y, 0, BIG, turn, 0, arms, br, alpha(ICE, 0.85f));
        crystal(m, true, 0, y, 0, BIG * 0.97f, turn, 0.15f, arms - 1.5f, br, alpha(PALE, 0.3f + 0.12f * full));
        crystal(m, true, 0, y, 0, BIG * 0.46f, turn + 0.5236f - t * 0.024f, 0.42f, (arms - 5) * 2, br, alpha(WHITE, 0.8f));      // a small second one before it
        for (int i = 0; i < 6; i++) {                                                                                    // the point where an arm grows, and a glint on every finished tip
            float g = clamp(arms - i), a = turn + TAU * i / 6, r = BIG * g * 0.96f, s = g < 1 ? 0.95f * clamp(g * 6) : (0.38f + 0.22f * sin(t * 0.33f + i * 2.2f)) * (1 - br);
            if (g > 0 && br <= 0) m.sprite(SPARK, true, (rt[0] * cos(a) + up[0] * sin(a)) * r + out[0] * 0.2f, y + (rt[1] * cos(a) + up[1] * sin(a)) * r + out[1] * 0.2f, (rt[2] * cos(a) + up[2] * sin(a)) * r + out[2] * 0.2f, s, t * 0.05f, WHITE);
        }
        m.light(out[0] * 0.5f, y + out[1] * 0.5f, out[2] * 0.5f, (0.9f + 0.7f * full) * keep, BLUE, (0.7f - 0.35f * full) * keep);
        float b = (t - BREAK) / 11;
        if (b > 0 && b < 1) {                                                                                          // it breaks: a flash, a ring in its own plane, splinters
            float a = 1 - b, c = clamp((t - BREAK) / 6);
            m.light(0, y, 0, 2.8f * a * a, BLUE, a); m.sprite(SPARK, true, 0, y, 0, 3 * a * a, 0.3f, alpha(ICE, a));
            for (int i = 0, n = m.some(16, 8); i < n && c < 1; i++) { float w = i * TAU / n + 0.3f * rnd(i, 45), r = 1 + 5.2f * ease(c) * (0.8f + 0.35f * rnd(i, 46)), u = cos(w) * r, v = sin(w) * r; m.sprite(SMOKE, true, rt[0] * u + up[0] * v, y + rt[1] * u + up[1] * v, rt[2] * u + up[2] * v, 0.8f + 1.5f * c, w + c, alpha(blend(ICE, DEEP, c), 0.8f * (1 - c))); }      // powder bursts out in its plane, no hoop
        }
        for (int i = 0, n = m.some(34, 16); i < n; i++) {                                                            // ice dust: what the crystal was comes down as snow
            float e = (t - BREAK - 2 * rnd(i, 41)) / (9 + 5 * rnd(i, 42)), a = i * 2.4f, l = 2 * rnd(i, 43) - 1, h = (float) Math.sqrt(1 - l * l), r = 0.8f + 6.8f * ease(e) * (0.4f + 0.6f * rnd(i, 44));
            if (e <= 0 || e >= 1) continue;
            m.streak(SPARK, true, cos(a) * h * r, y + l * r * 0.8f - 4 * e * e, sin(a) * h * r, cos(a) * h * 0.6f * (1 - e), l * 0.5f * (1 - e) - 0.5f * e, sin(a) * h * 0.6f * (1 - e), 0.2f * (1 - e) + 0.03f, alpha(BLUE, 1 - e), alpha(i % 3 == 0 ? ICE : WHITE, 1 - e));
        }
    }

    /** Six threads of cold: from the sigil's corners round and up into the arms as they grow. Before the end the storm runs the same way back into the heart. */
    private static void threads(MagicMesh m, float t) {
        for (int i = 0; i < 6; i++) {
            float e = (t + 1.5f - 1.5f * i) / 4.3f;                                     // it is in the heart the moment its arm starts
            if (e <= 0 || e >= 1.6f) continue;
            for (int o = near ? 0 : 1; o < 2; o++) {
                for (int q = 0; q <= 10; q++) { float g = clamp(e - 0.05f * (10 - q)), a = TAU * i / 6 + 2.6f * g, r = 3.2f * (1 - g) * (1 - 0.3f * g) + 0.7f * sin(3.1416f * g); m.point(cos(a) * r, 0.15f + (CY - 0.15f) * g * g * (1.6f - 0.6f * g), sin(a) * r, (o == 0 ? 0.6f : 0.15f) * sin(0.3f * q) * q / 10f + 0.01f, alpha(o == 0 ? BLUE : WHITE, clamp(t / 2) * sin(0.3f * q) * (1 - smooth((e - 0.95f) / 0.6f)) * (o == 0 ? 0.75f : 0.95f))); }
                m.ribbon(o == 0 ? SOFT : RIBBON, true, o == 0 ? 0 : 1.1f, o == 0 ? 0.5f : -t * 0.08f);
            }
        }
        float in = span(t, 53, 57, 61, 65);
        if (in > 0) for (int i = 0; i < 10; i++) {
            float e = frac((t - 53) * 0.085f + rnd(i, 51)), a0 = i * 2.4f;
            for (int q = 0; q <= 8; q++) { float g = clamp(e - 0.04f * (8 - q)), a = a0 - 2.4f * g, r = 9.5f * (float) Math.pow(1 - g, 1.4); m.point(cos(a) * r, mix(1 + 3 * rnd(i, 52), CY, smooth(g)), sin(a) * r, 0.36f * sin(3.1416f * q / 8) * (1 - 0.6f * g) + 0.01f, alpha(i % 2 == 0 ? ICE : BLUE, in * sin(3.1416f * q / 8) * sin(3.1416f * e) * 0.85f)); }
            m.ribbon(RIBBON, true, 1.2f, -t * 0.1f);
        }
    }

    // ------------------------------------------------------------------ the field
    private static void ground(MagicMesh m, float t) {
        for (int i = 0; i < 2; i++) {                                         // the first cold rolls out to the fangs when the crystal is whole; the last one when it breaks
            float e = (t - (i == 0 ? WHOLE : BREAK)) / (i == 0 ? 14 : 13);
            if (e <= 0 || e >= 1) continue;
            float r = 0.8f + (R - 0.4f) * ease(e), a = 1 - e * e;
            m.ring(0, r * 0.62f, alpha(DEEP, 0)); m.ring(0.05f, r * 0.9f, alpha(DEEP, 0.6f * a)); m.ring(0.05f, r, alpha(ICE, 0.3f * a)); m.ring(0, r * 1.07f, alpha(BLUE, 0));
            m.turned(SOFT, true, 0, 0.05f, 0, 0, 1, 0, 30, 0, 0, 0.5f, 0.5f, 0, EVEN);
        }
        float on = smooth((t - 5) / 9) * (1 - smooth((t - 66) / 11));
        m.ring(0, 6.5f, alpha(BLUE, 0)); m.ring(0, 10.8f, alpha(BLUE, 0.2f * on)); m.ring(0, 12.6f, alpha(DEEP, 0));                  // cold light along the edge
        m.turned(SOFT, true, 0, 0.05f, 0, 0, 1, 0, 24, 0, 0, 0.5f, 0.5f, 0, EVEN);
        for (int k = 0; k < 16; k++) {                                          // rime smokes at the foot of every fang, and its tip flashes when it is out
            float a = TAU * k / 16, u = t - 3 - 0.45f * k, g = clamp(u / 5) * (1 - smooth((t - 65) / 10)), big = k % 2 == 1 ? 1 : 0.62f, f = (u - 5) / 7;
            m.sprite(SMOKE, true, cos(a) * R, 0.35f, sin(a) * R, (1.1f + 0.15f * sin(t * 0.15f + k)) * (0.6f + 0.6f * big), k + t * 0.02f, alpha(BLUE, 0.5f * g));
            if (f > 0 && f < 1) m.sprite(SPARK, true, cos(a) * (R + 1.38f * big - 3.68f * big), 4.5f * big, sin(a) * (R + 1.38f * big - 3.68f * big), 0.75f * sin(3.1416f * f) * big, 0, ICE);
        }
    }

    /** Bands of wind on five heights, snow in them, and loose snow blown along the ground. All of it runs the way the wolves run. */
    private static void blizzard(MagicMesh m, float t) {
        float on = smooth((t - 9) / 12) * (1 - smooth((t - 57) / 8)), draw = smooth((t - 54) / 10);
        if (on <= 0) return;
        for (int i = 0, n = m.some(16, 8); i < n; i++) {                         // veils of snow: wide, soft, low in light, on three depths
            float a = i * 2.4f - t * (0.03f + 0.02f * rnd(i, 21)), r = (2.5f + 9 * frac(i * 0.618f)) * (1 - 0.4f * draw), y = 1.6f + 4 * rnd(i, 22) + 0.4f * sin(t * 0.06f + i), k = 0.6f + 0.4f * sin(t * 0.08f + i * 1.7f);
            veil(m, i % 3 == 0 ? SOFT : SMOKE, cos(a) * r, y, sin(a) * r, 3.4f + 1.6f * rnd(i, 23), 0.95f + 0.6f * rnd(i, 24), alpha(i % 3 == 0 ? DEEP : blend(BLUE, ICE, 0.45f * rnd(i, 25)), on * k * (i % 3 == 0 ? 0.32f : 0.76f)));
        }
        for (int i = 0, n = m.some(7, 4); i < n; i++) {                          // a few broad streams; their width stands upright, so they never fold
            float speed = 0.05f + 0.03f * rnd(i, 1), r0 = 4.2f + 6.6f * frac(i * 0.618f), y0 = 1.1f + 4.6f * frac(i * 0.382f + 0.2f), a0 = i * 2.4f - t * speed, long_ = 1.3f + 0.8f * rnd(i, 4), breath = 0.6f + 0.4f * sin(t * 0.1f + i * 1.9f);
            for (int o = near ? 0 : 1; o < 2; o++) {
                for (int q = 0; q <= 12; q++) { float f = q / 12f, a = a0 + long_ * f, r = (r0 + 0.5f * sin(f * 3 + i + t * 0.05f)) * (1 - 0.45f * draw), y = y0 + 0.45f * sin(f * 3.5f - t * 0.09f + i * 2) + 1.4f * draw * (1 - f), s = sin(3.1416f * f) * across(m, a, r); m.point(cos(a) * r, y, sin(a) * r, (o == 0 ? 1.3f : 0.62f) * s + 0.02f, alpha(o == 0 ? blend(BLUE, DEEP, f) : blend(ICE, BLUE, f), on * breath * s * (o == 0 ? 0.32f : 0.7f))); }
                m.blade(o == 0 ? SOFT : RIBBON, true, o == 0 ? 0 : 1, o == 0 ? 0.5f : t * 0.04f + i * 0.3f, 0, 1, 0);
            }
        }
        for (int i = 0, n = m.some(150, 60); i < n; i++) {                       // the snow itself: many small flakes, and every ninth one large, soft and near
            boolean large = i % 9 == 0;
            float r = (2.6f + 9.4f * (float) Math.sqrt(rnd(i, 11))) * (1 - 0.3f * draw), a = i * 2.4f - t * (0.045f + 0.06f * rnd(i, 12)), f = frac(rnd(i, 13) + t * (0.006f + 0.008f * rnd(i, 14))), y = 0.2f + 6.4f * (1 - f) + 0.4f * sin(t * 0.14f + i), s = large ? 0.26f + 0.12f * rnd(i, 15) : 0.1f + 0.13f * rnd(i, 15), k = on * Math.min(1, 1.5f * sin(3.1416f * f)), run = large ? 1.6f : 5;
            m.streak(SOFT, true, cos(a) * r, y, sin(a) * r, sin(a) * s * run, -s * 1.2f, -cos(a) * s * run, s, alpha(large ? ICE : PALE, k * (large ? 0.6f : 0.9f)), alpha(WHITE, k * (large ? 0.6f : 1)));
        }
    }

    /** How much a stream round the field runs across your view at this place: it thins out where it turns towards you or away, so an upright band never ends in an edge. */
    private static float across(MagicMesh m, float a, float r) {
        float vx = m.eye(0) - cos(a) * r, vz = m.eye(2) - sin(a) * r;
        return smooth(1.9f * Math.abs(cos(a) * vx + sin(a) * vz) / Math.max(0.5f, (float) Math.sqrt(vx * vx + vz * vz)) - 0.12f);
    }

    /** A wide low veil that faces you. */
    private static void veil(MagicMesh m, int tex, float x, float y, float z, float wide, float tall, int argb) {
        m.facing(x, y, z, seen);
        argb = alpha(argb, clamp((seen[9] - 3) / 6));                          // not into your face
        float dx = seen[3] * wide, dz = seen[5] * wide;
        m.point(x - dx, y, z - dz, tall, argb); m.point(x + dx, y, z + dz, tall, argb); m.ribbon(tex, true, 1, 0);
    }

    /** Where wolf k is at a moment, as in white_hunt_solids.py. */
    private static float path(float t, int k) { return -0.056f * t + TAU * k / 3 + 0.5f; }

    /** What a wolf leaves behind: breath from the jaws along both flanks, a band of rime on the ground, snow thrown up by the paws. */
    private static void trail(MagicMesh m, float t, int k) {
        float from = 12 + 3 * k, on = smooth((t - from - 2) / 6) * (1 - smooth((t - 64 - k) / 7)), g = ease((t - from) / 7);
        if (t < from) return;
        for (int o = near ? 0 : 2; o < 4; o++) {                                // on each flank a soft body of breath and the stream in it
            float s = o % 2 == 0 ? 1 : -1;
            for (int q = 0; q <= 15; q++) {
                float f = q / 15f, back = 20 * f, a = path(Math.max(from + 1, t - back), k) - 0.25f * (1 - clamp(f * 3)), r = 10.1f + s * (0.2f + 0.6f * smooth(f * 4) + 0.5f * f) + 0.25f * sin(f * 5 - t * 0.3f + o % 2) * f, y = 1.95f + 0.35f * f + 0.28f * sin(f * 4.5f - t * 0.26f + o % 2 * 2) * f, w = clamp(f * 9 + 0.25f), wide = across(m, a, r) * clamp((t - from - 1 - back) / 4 + 0.05f);      // only as long as the way it has run
                m.point(cos(a) * r, y * g, sin(a) * r, (o < 2 ? 0.25f + 1.05f * smooth(f * 1.6f) : 0.14f + 0.72f * smooth(f * 1.7f)) * (0.1f + 0.9f * wide), alpha(o < 2 ? blend(BLUE, DEEP, f) : blend(ICE, BLUE, f), on * w * wide * (1 - f) * (o < 2 ? 0.42f : 0.8f)));
            }
            m.blade(o < 2 ? SOFT : RIBBON, true, o < 2 ? 0 : 1.1f, o < 2 ? 0.5f : -t * 0.045f + o * 0.23f, 0.35f * cos(path(t, k)), 1, 0.35f * sin(path(t, k)));
        }
        for (int q = 0; q <= 8; q++) {                                         // cold light on the ground where it ran
            float f = q / 8f, a = path(Math.max(from + 1, t - 24 * f), k), w = 1.1f + 0.5f * f;
            int c = alpha(blend(ICE, DEEP, f), on * 0.5f * (1 - f) * clamp(f * 6) * clamp((t - from - 1 - 24 * f) / 5));
            m.node(cos(a) * (10.1f - w), 0.06f, sin(a) * (10.1f - w), 0, 0.5f, c); m.node(cos(a) * (10.1f + w), 0.06f, sin(a) * (10.1f + w), 1, 0.5f, c);
        }
        m.net(SOFT, true, 2);
        for (int q = 0, n = m.some(8, 4); q < n; q++) {                         // the paws
            float e = frac(t * 0.11f + q / (float) n), a = path(t - 9 * e, k) + 0.05f * (q % 3 - 1), r = 10.1f + (q % 2 == 0 ? 0.45f : -0.45f) * (1 + e);
            m.sprite(SMOKE, true, cos(a) * r, 0.25f + 0.9f * e, sin(a) * r, 0.35f + 0.8f * e, q + e, alpha(blend(PALE, BLUE, e), on * 0.6f * (1 - e)));
        }
        for (int q = 0, n = m.some(22, 14); q < n && t > 61; q++) {                 // it runs on into the storm: snow closes over the whole length of it from your side, then it is gone and the powder sinks
            float shut = ease((t - 62 - k - 2.2f * rnd(q, k)) / 3), e = clamp((t - 67 - k - 1.5f * rnd(q, k + 3)) / 6), a = path(t, k), l = -2.6f + 5.1f * ((q * 7) % n + 0.5f) / n, d = (rnd(q, k + 5) - 0.5f) * (0.9f + 2.5f * e);
            if (shut <= 0 || e >= 1) continue;
            float s = 0.5f + 0.4f * rnd(q, k + 7) + 0.8f * e, x = cos(a) * (10.1f + d) + sin(a) * l * (1 + 0.5f * e), z = sin(a) * (10.1f + d) - cos(a) * l * (1 + 0.5f * e), y = Math.max(0.6f, 0.5f + 1.5f * frac(q * 0.618f) + (l > 1 ? 0.3f : 0) + 0.5f * e);
            m.facing(x, y, z, seen);
            m.sprite(e > 0.05f || q % 3 == 2 ? SMOKE : CLOUD, false, x + seen[0] * 1.1f, y + seen[1] * 1.1f, z + seen[2] * 1.1f, 1.3f * s * (0.3f + 0.7f * shut), q + 0.06f * t, alpha(blend(blend(WHITE, ICE, 0.75f * rnd(q, k + 9)), BLUE, 0.12f + 0.4f * e), 0.95f * shut * (1 - e)));
        }
    }

    /** The mark of the pack: a small crystal grows over the head of everyone inside, and rime at its feet. It breaks with the great one. */
    private static void marks(MagicMesh m, float t) {
        int n = m.places < 0 ? 3 : m.places;
        float br = clamp((t - BREAK - 1) / 8), arms = (t - 15) / 1.2f;
        if (arms <= 0 || br >= 1) return;
        for (int i = 0; i < n; i++) {
            float x = m.places < 0 ? FOES[i * 2] : m.place[i * 3], y = m.places < 0 ? 0 : m.place[i * 3 + 1], z = m.places < 0 ? FOES[i * 2 + 1] : m.place[i * 3 + 2], top = y + 3 + 0.08f * sin(t * 0.15f + i);
            plane(m, x, top, z, 0.5f * sin(t * 0.09f + i), 0);
            m.sprite(SOFT, true, x, top, z, 1.1f, 0, alpha(BLUE, 0.5f * clamp(arms / 5) * (1 - br)));
            crystal(m, false, x, top, z, 0.74f, t * 0.03f + i, -0.05f, arms, br, DEEP); crystal(m, true, x, top, z, 0.72f, t * 0.03f + i, 0.02f, arms, br, PALE);
            m.sprite(SPARK, true, x, top, z, 0.35f * (1 - br), 0, alpha(ICE, clamp(arms / 5)));
            m.sign(SIGIL_FROST, true, x, y + 0.06f, z, 0, 1, 0, 1.25f * ease(arms / 8), t * 0.04f, alpha(ICE, 0.8f * (1 - br)));
        }
    }
}
