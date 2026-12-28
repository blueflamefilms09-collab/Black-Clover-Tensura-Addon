package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.ThunderAwakening.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * The lightning that jumps from a foe to the next one: a small panther of black lightning. 0 it breaks out of the one that was hit, leaps in an arch with its trail behind it, {@link #LAND} it is on the other one and tears it: three claw marks, sparks;
 * then the trail burns off from its beginning until {@link #TICKS}. Stage: from the middle of one body at 0 to the middle of the other, {@link #far} ahead (+z) and {@link #rise} up. About 430 faces, no allocation per frame, no Minecraft class.
 */
final class ThunderPounce {
    static final float LAND = 4, TICKS = 14;
    /** Set before {@link #draw}: the way, how large the panther is, how large the foe is that it lands on (1 = a person), and which of several this is. */
    static float far = 3, rise, size = 1.35f, foe = 1;
    static int which;
    /** Out of your own body, right before your eyes. */
    static boolean mine;
    /** The panther's back from the root of its tail to its nose: how far along (its length is 1), how high, how thick. */
    private static final float[][] BACK = {{-0.56f, 0.03f, 0.05f}, {-0.48f, 0.03f, 0.13f}, {-0.36f, 0.02f, 0.155f}, {-0.20f, 0.02f, 0.125f}, {-0.04f, 0.01f, 0.125f}, {0.12f, 0.01f, 0.165f}, {0.24f, 0.05f, 0.145f}, {0.33f, 0.11f, 0.110f}, {0.41f, 0.15f, 0.120f}, {0.49f, 0.15f, 0.115f}, {0.57f, 0.11f, 0.070f}, {0.62f, 0.09f, 0.045f}};
    /** Its legs: where they begin (side, along, high), the knee and the paw (along, high), in full leap. */
    private static final float[][] LEGS = {{0.09f, 0.16f, -0.05f, 0.40f, -0.17f, 0.70f, -0.10f}, {-0.09f, 0.10f, -0.05f, 0.26f, -0.27f, 0.54f, -0.28f}, {0.09f, -0.42f, -0.02f, -0.62f, -0.20f, -0.92f, -0.16f}, {-0.09f, -0.36f, -0.02f, -0.44f, -0.28f, -0.74f, -0.34f}};
    private static float px, py, pz, ay, az;
    private ThunderPounce() {}

    private static float arch() { return 0.35f + 0.10f * far; }
    private static float high(float f) { return rise * f + arch() * 4 * f * (1 - f); }

    static void draw(MagicMesh m, float t) {
        if (t < 0 || t >= TICKS) return;
        trail(m, t);
        if (t < LAND + 1.5f) panther(m, t);
        if (!mine) burst(m, t, 0, 0, 1 - clamp(t / 3), 5);
        land(m, t - LAND);
    }

    /** A point of the panther: {@code along} and {@code up} in its own measure. */
    private static void at(MagicMesh m, float side, float along, float up, float half, int c) { m.point(px + side * size, py + (along * ay + up * az) * size, pz + (along * az - up * ay) * size, half * size, c); }
    /** How far it has come, 0..1 of the way: it stops with its paws on the other body. */
    private static float come(float t) { float q = clamp(t / LAND); return q * (0.6f + 0.4f * q) * (1 - Math.min(0.75f * size, 0.5f * far) / Math.max(0.1f, far)); }
    private static void panther(MagicMesh m, float t) {
        float q = clamp(t / LAND), on = clamp(t * 1.5f) * (1 - smooth((t - LAND) / 1.5f)), f = come(t), slope = (rise + arch() * 4 * (1 - 2 * f)) / Math.max(0.5f, far), l = (float) Math.sqrt(1 + slope * slope);
        px = 0; pz = far * f; py = high(f); ay = slope / l; az = 1 / l;
        if (on < 0.2f) return;
        m.light(px, py, pz, 0.9f * size, VIOLET, 0.2f * on);
        for (int pass = 0; pass < 2; pass++) {
            float w = pass == 0 ? 1 : 1.3f; int edge = alpha(LILAC, 0.85f * on), dark = alpha(NIGHT, on);
            for (float[] b : BACK) at(m, 0, b[0], b[1] - 0.10f * b[0] * b[0], b[2] * w, pass == 0 ? dark : edge);
            m.ribbon(pass == 0 ? RIBBON : BOLT, pass == 1, 1, -t * 0.1f);
            for (int s = -1; s <= 1; s += 2) {                                                      // ears
                for (int k = 0; k < 3; k++) { float g = k / 2f; at(m, s * (0.06f + 0.03f * g), 0.42f - 0.05f * g, 0.20f + 0.14f * g, (0.085f * (1 - g) + 0.004f) * w, pass == 0 ? dark : alpha(LILAC, 0.6f * on)); }
                m.ribbon(pass == 0 ? RIBBON : BOLT, pass == 1, 0.3f, 0);
            }
            float reach = smooth((q - 0.55f) / 0.45f);
            for (int i = 0; i < 4; i++) {                                                           // legs: stretched in the leap, the fore paws come up to strike
                float[] g = LEGS[i]; float up = i < 2 ? 0.24f * reach : 0, in = i < 2 ? -0.05f * reach : 0.20f * reach;
                at(m, g[0], g[1], g[2], 0.10f * w, pass == 0 ? dark : alpha(VIOLET, 0));
                at(m, g[0] * 1.2f, g[3] + in * 0.5f, g[4] + up * 0.5f, 0.060f * w, pass == 0 ? dark : edge);
                at(m, g[0] * 1.3f, g[5] + in, g[6] + up, 0.050f * w, pass == 0 ? dark : edge);
                at(m, g[0] * 1.3f, g[5] + in + 0.07f, g[6] + up - 0.01f, 0.030f * w, pass == 0 ? dark : alpha(HOT, on));
                m.ribbon(pass == 0 ? RIBBON : BOLT, pass == 1, 1, 0);
            }
        }
        for (int s = -1; s <= 1; s += 2) { float up = 0.18f, al = 0.50f; m.sprite(SOFT, true, px + s * 0.07f * size, py + (al * ay + up * az) * size, pz + (al * az - up * ay) * size, 0.075f * size, 0, alpha(GOLD, on)); }
    }

    /** From the first foe to the root of the panther's tail; the last of it is the tail. */
    private static void trail(MagicMesh m, float t) {
        float end = Math.max(0.02f, mix(come(t) - 0.40f * size / Math.max(0.7f, far), 1, smooth((t - LAND) / 1.5f))), tail = clamp((t - 3.5f) / 7);
        if (tail >= 1) return;
        for (int line = 0, all = m.some(2, 1); line < all; line++) {
            int n = Math.min(m.some(16, 8), 4 + (int) (far * end * 6));                              // a short one with every corner is only a scribble
            for (int i = 0; i < n; i++) { float g = end * i / (n - 1f); X[i] = 0; Y[i] = high(g); Z[i] = far * g; }
            crook(n, line == 0 ? 0.13f : 0.24f, 20 + line * 9 + which * 5, t, true);
            bolt(m, n, line == 0 ? 0.15f : 0.06f, tail, 1.01f, 1 - 0.6f * tail, t, line == 0 ? HOT : LILAC);
        }
    }

    /** Short bolts out of a body. */
    private static void burst(MagicMesh m, float t, float y, float z, float on, int count) {
        if (on <= 0) return;
        m.light(0, y, z, 0.9f * size, VIOLET, on);
        for (int k = 0, n = m.some(count, 2); k < n; k++) {
            float a = TAU * (k + rnd(k, 51 + which)) / n, r = (0.7f + 0.4f * rnd(k, 52)) * size;
            for (int j = 0; j < 7; j++) { float g = j / 6f; X[j] = cos(a) * r * g; Y[j] = y + sin(a) * r * g; Z[j] = z + 0.3f * g * (rnd(k, 53) - 0.5f); }
            crook(7, 0.15f, 60 + k * 5 + which, t, false);
            bolt(m, 7, 0.06f, 1 - on, 1.01f, on, t, HOT);
        }
    }

    private static void land(MagicMesh m, float q) {
        if (q < 0) return;
        float open = clamp(q / 6);
        burst(m, q, rise, far, 1 - clamp(q / 4), 5);
        if (open < 1) m.wave(0, rise, far - 0.3f, 0, 0, 1, 1.1f * foe, open, alpha(LILAC, 0.8f));
        ThunderStep.claws(m, 0, rise, far - 0.36f * foe, 0.95f * foe, which % 2 == 0 ? 1 : -1, clamp((q + 0.6f) / 1.4f), clamp((q - 3.5f) / 6), 1 - smooth((q - 5) / 5), 0);
        for (int k = 0, n = m.some(5, 2); k < n; k++) { float a = TAU * rnd(k, 71 + which), p = clamp(q / 8), r = 0.3f + 0.9f * ease(p) * foe; if (p < 1) m.shard(cos(a) * r, rise + sin(a) * r * 0.8f - 0.5f * p * p, far - 0.3f * p, 0.09f * cos(a), 0.09f * sin(a), 0.02f, 0.028f, q * 0.4f + k, alpha(k % 2 == 0 ? HOT : LILAC, 1 - p)); }
    }
}
