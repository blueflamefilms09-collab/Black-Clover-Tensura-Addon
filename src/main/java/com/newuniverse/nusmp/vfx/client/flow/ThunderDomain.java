package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.ThunderAwakening.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * Thunder Domain: the hunting ground. A bolt runs from the cat to the edge of its reach and closes a ring of black lightning in the ground, low black fire stands on it, and two panthers of lightning run along it and burn their prints. {@link #strike}: the sky
 * opens over the foe, a storm with gold eyes looks down, the bolt falls out of it and a great paw is burnt into the ground. Stage: the cat's feet (or the foe's) at 0. No allocation per frame, no Minecraft class.
 */
final class ThunderDomain {
    static final float TICKS = 20;
    /** Set before {@link #draw}: the reach, and how high the ground is at so many places of the ring, seen from the feet. */
    static float reach = 10;
    static final float[] FLOOR = new float[48];
    /** Set before {@link #strike}: how high the cloud can hang here, how large the foe is (1 = a person), and which strike this is. */
    static float sky = 6.5f, foe = 1;
    static int which;
    /** Nothing is burnt into the air under a foe that flies. */
    static boolean landed = true;
    private ThunderDomain() {}

    private static float floor(float a) { int n = FLOOR.length; float f = frac(a / TAU + 1) * n; int i = (int) f; return mix(FLOOR[i % n], FLOOR[(i + 1) % n], smooth((f - i) * 2 - 0.5f)); }      // steep: the ground is made of blocks

    /** {@code t}: the running clock; {@code since}: ticks since it was opened; {@code on}: 1, and down to 0 when it ends. */
    static void draw(MagicMesh m, float t, float since, float on) {
        if (on <= 0) return;
        float shut = clamp((since - 3) / 10);                                                   // how much of the ring is written, from the front to the back on both sides
        spoke(m, t, since, on);
        ring(m, t, shut, on);
        fire(m, t, shut, on);
        float run = smooth((since - 13) / 6) * on;
        if (run > 0) for (int i = 0; i < 2; i++) runner(m, t, i, run);
    }

    private static void spoke(MagicMesh m, float t, float since, float on) {
        float head = ease(since / 4), tail = smooth((since - 4) / 9);
        if (tail >= 1) return;
        for (int line = 0; line < 2; line++) {
            for (int k = 0; k < 20; k++) { float f = k / 19f; X[k] = 0; Y[k] = 0.12f + floor(0) * f; Z[k] = reach * f; }
            crook(20, line == 0 ? 0.35f : 0.7f, 0.05f, 20 + line * 7, t, true); bolt(m, 20, line == 0 ? 0.20f : 0.08f, tail, head, on, t, line == 0 ? HOT : LILAC);
        }
        m.light(0, 0.3f + floor(0) * head, reach * head, 1.6f, VIOLET, (1 - tail) * on);
    }

    private static void ring(MagicMesh m, float t, float shut, float on) {
        int n = m.some(20, 9);
        for (int s = -1; s <= 1; s += 2) for (int j = 0; j < 3; j++) {
            float head = clamp(shut * 3 - j);
            if (head <= 0) continue;
            for (int line = 0; line < 2; line++) {
                for (int k = 0; k < n; k++) { float a = s * PI * (j + k / (n - 1f)) / 3; X[k] = sin(a) * reach; Y[k] = 0; Z[k] = cos(a) * reach; }
                crook(n, line == 0 ? 0.34f : 0.95f, 0.01f, 40 + j * 9 + s * 3 + line * 31, t * 0.5f, true);
                for (int k = 0; k < n; k++) Y[k] = 0.10f + floor(s * PI * (j + k / (n - 1f)) / 3);
                bolt(m, n, line == 0 ? 0.24f + 0.06f * sin(t * 0.13f + j * 2.1f + s) : 0.07f, line == 0 ? -0.2f : 0, head >= 1 ? line == 0 ? 1.2f : 1 : head, on * (line == 0 ? 1 : 0.55f + 0.45f * sin(t * 0.21f + j * 1.7f - s)), t, line == 0 ? VIOLET : LILAC);
            }
            if (head < 1) { float a = s * PI * (j + head) / 3; m.light(sin(a) * reach, 0.3f + floor(a), cos(a) * reach, 1.3f, LILAC, on); }
        }
    }

    /** Black fire, knee high, violet at its rim; it wanders along the ring. */
    private static void fire(MagicMesh m, float t, float shut, float on) {
        for (int i = 0, n = m.some(58, 16); i < n; i++) {
            float life = t * (0.05f + 0.02f * rnd(i, 3)) + rnd(i, 4), f = frac(life), a = TAU * (i + 0.8f * rnd(i + (int) life * 17, 5)) / n - PI;
            if (Math.abs(a) > PI * shut) continue;
            float s = on * smooth(f * 4) * (1 - f * f), tall = (0.8f + 1.2f * rnd(i + (int) life * 13, 6)) * (0.55f + 0.45f * f), w = 0.24f + 0.14f * rnd(i, 7), y = floor(a) + 0.02f;
            for (int pass = 0; pass < 2; pass++) {
                for (int k = 0; k <= 4; k++) { float g = k / 4f, b = a + 0.045f * g * sin(t * 0.35f + i * 1.7f - g * 3), r = reach + 0.25f * g * sin(t * 0.3f + i - g * 2); m.point(sin(b) * r, y + tall * g, cos(b) * r, w * (pass == 0 ? 1 : 1.55f) * (1 - 0.85f * g * g), pass == 0 ? alpha(0xFF120722, 0.92f * s) : alpha(blend(VIOLET, LILAC, g), 0.75f * s * (1 - 0.6f * g))); }
                m.ribbon(pass == 0 ? RIBBON : FLAME, pass == 1, 1, -t * 0.05f + i * 0.37f);
            }
        }
    }

    // ------------------------------------------------------------------ the two that run along it
    static final float BOUND = 8, PACE = 0.52f, SIZE = 1.75f;
    /** Legs in full leap: side, then hip, knee, paw (along, high); and the same legs gathered under the body. */
    private static final float[][] FAR = {{0.09f, 0.16f, -0.05f, 0.40f, -0.17f, 0.70f, -0.10f}, {-0.09f, 0.10f, -0.05f, 0.30f, -0.25f, 0.60f, -0.24f}, {0.09f, -0.42f, -0.02f, -0.62f, -0.20f, -0.92f, -0.16f}, {-0.09f, -0.36f, -0.02f, -0.52f, -0.26f, -0.82f, -0.28f}};
    private static final float[][] NEAR = {{0.09f, 0.16f, -0.05f, 0.20f, -0.27f, 0.02f, -0.43f}, {-0.09f, 0.10f, -0.05f, 0.10f, -0.28f, -0.10f, -0.43f}, {0.09f, -0.42f, -0.02f, -0.22f, -0.22f, -0.04f, -0.43f}, {-0.09f, -0.36f, -0.02f, -0.14f, -0.24f, 0.08f, -0.42f}};
    private static final float[][] BACK = {{-0.56f, 0.03f, 0.05f}, {-0.48f, 0.03f, 0.13f}, {-0.36f, 0.02f, 0.155f}, {-0.20f, 0.02f, 0.125f}, {-0.04f, 0.01f, 0.125f}, {0.12f, 0.01f, 0.165f}, {0.24f, 0.05f, 0.145f}, {0.33f, 0.11f, 0.110f}, {0.41f, 0.15f, 0.120f}, {0.49f, 0.15f, 0.115f}, {0.57f, 0.11f, 0.070f}, {0.62f, 0.09f, 0.045f}};
    private static float px, py, pz, sn, cs, tip;
    /** A point of the panther: to its side, along it and up, in its own measure. It runs the way (sn, cs). */
    private static void at(MagicMesh m, float side, float along, float up, float half, int c) { float l = (along - up * tip) * SIZE, u = (up + along * tip) * SIZE, s = side * SIZE; m.point(px + sn * l + cs * s, py + u, pz + cs * l - sn * s, half * SIZE, c); }
    private static void runner(MagicMesh m, float t, int i, float on) {
        float step = t / BOUND + i * 0.5f, g = frac(step), go = t * PACE / reach + i * PI, air = sin(PI * clamp(g * 1.25f)), k = smooth(air * 1.4f);          // k: 1 stretched in the air, 0 gathered on the ground
        px = sin(go) * (reach - 1); pz = cos(go) * (reach - 1); sn = cos(go); cs = -sin(go); py = floor(go) + SIZE * 0.44f + 0.55f * air; tip = 0.30f * cos(PI * clamp(g * 1.25f)) * k;
        m.light(px, py, pz, 1.5f, VIOLET, 0.35f * on);
        for (int pass = 0; pass < 2; pass++) {
            float w = pass == 0 ? 1 : 1.3f; int edge = alpha(LILAC, 0.85f * on), dark = alpha(NIGHT, on);
            for (float[] b : BACK) at(m, 0, b[0] * (0.88f + 0.12f * k), b[1] - 0.10f * b[0] * b[0] + 0.07f * (1 - k) * (1 - 5 * b[0] * b[0]), b[2] * w, pass == 0 ? dark : edge);
            m.ribbon(pass == 0 ? RIBBON : BOLT, pass == 1, 1, -t * 0.1f);
            for (int s = -1; s <= 1; s += 2) { for (int e = 0; e < 3; e++) { float f = e / 2f; at(m, s * (0.06f + 0.03f * f), 0.42f - 0.05f * f, 0.20f + 0.14f * f, (0.085f * (1 - f) + 0.004f) * w, pass == 0 ? dark : alpha(LILAC, 0.6f * on)); } m.ribbon(pass == 0 ? RIBBON : BOLT, pass == 1, 0.3f, 0); }
            for (int l = 0; l < 4; l++) {
                float[] a = NEAR[l], b = FAR[l];
                at(m, a[0], a[1], a[2], 0.10f * w, pass == 0 ? dark : alpha(VIOLET, 0)); at(m, a[0] * 1.2f, mix(a[3], b[3], k), mix(a[4], b[4], k), 0.060f * w, pass == 0 ? dark : edge); at(m, a[0] * 1.3f, mix(a[5], b[5], k), mix(a[6], b[6], k), 0.050f * w, pass == 0 ? dark : edge);
                at(m, a[0] * 1.3f, mix(a[5], b[5], k) + 0.07f, mix(a[6], b[6], k) - 0.01f, 0.030f * w, pass == 0 ? dark : alpha(HOT, on)); m.ribbon(pass == 0 ? RIBBON : BOLT, pass == 1, 1, 0);
            }
        }
        for (int s = -1; s <= 1; s += 2) { float l = (0.50f - 0.18f * tip) * SIZE, u = (0.18f + 0.50f * tip) * SIZE, d = s * 0.07f * SIZE; m.sprite(SOFT, true, px + sn * l + cs * d, py + u, pz + cs * l - sn * d, 0.085f * SIZE, 0, alpha(GOLD, on)); }
        for (int j = 0; j < 12; j++) { float f = j / 11f, b = go - (0.50f * SIZE + 1.5f * f) / reach; X[j] = sin(b) * (reach - 1); Z[j] = cos(b) * (reach - 1); Y[j] = py + 0.05f + 0.28f * f + 0.14f * sin(f * 5 - t * 0.5f) * f; }      // its tail burns off behind it
        crook(12, 0.10f, 70 + i * 5, t, false); bolt(m, 12, 0.13f, -0.2f, 1.0f, on, t, LILAC);
        for (int j = 0; j < 5; j++) {                                                            // what its paws leave: one print for every bound
            float back = g + j, land = (float) Math.floor(step) - j, cool = 1 - clamp(back / 5);
            float a = (land - i * 0.5f) * BOUND * PACE / reach + i * PI, o = reach - 1 + 0.22f * ((((int) land) & 1) == 0 ? 1 : -1);
            mark(m, sin(a) * o, floor(a) + 0.05f, cos(a) * o, cos(a), -sin(a), 0.55f, on * cool, 1 - clamp(back / 1.5f));
        }
    }
    /** A small print, a paw of glow and shadow: 11 faces. */
    private static void mark(MagicMesh m, float x, float y, float z, float s, float c, float big, float on, float hot) {
        if (on <= 0) return;
        m.sign(SOFT, true, x, y, z, 0, 1, 0, 1.7f * big, 0, alpha(VIOLET, (0.30f + 0.3f * hot) * on));
        for (int k = -1; k < 4; k++) {
            float d = k < 0 ? 0 : (k - 1.5f) / 1.5f, l = (k < 0 ? -0.12f : 0.46f - 0.18f * d * d) * big, w = 0.46f * d * big, r = (k < 0 ? 0.42f : 0.18f) * big, qx = x + s * l + c * w, qz = z + c * l - s * w;
            m.sign(SOFT, true, qx, y + 0.01f, qz, 0, 1, 0, r * 1.9f, 0, alpha(blend(VIOLET, LILAC, hot), 0.8f * on)); m.sign(SOFT, false, qx, y + 0.02f, qz, 0, 1, 0, r * 1.7f, 0, alpha(NIGHT, on));
        }
    }

    // ------------------------------------------------------------------ the strike
    /** {@code t} 0..{@link #TICKS}. The blow is at once, so the bolt is down after a tick and a half; the storm above needs no longer. */
    static void strike(MagicMesh m, float t) {
        if (t < 0 || t >= TICKS) return;
        float storm = smooth((t + 0.6f) / 2.5f) * (1 - smooth((t - 11) / 8)), down = clamp(t / 1.5f), on = 1 - smooth((t - 6) / 5), q = t - 1.5f, flash = q < 0 ? 0 : 1 - clamp(q / 4);
        for (int i = 0, n = m.some(18, 8); i < n; i++) {                                         // a storm no wider than a house, that turns
            float a = i * 2.4f + t * 0.10f, r = (0.3f + 1.75f * (float) Math.sqrt(rnd(i, 3))) * (0.45f + 0.55f * storm), s = (0.95f + 0.6f * rnd(i, 5)) * (0.5f + 0.5f * storm);
            m.sprite(i % 2 == 0 ? CLOUD : SMOKE, false, cos(a) * r, sky + 0.5f * rnd(i, 4) - 0.10f * r * r, sin(a) * r, s, a * 0.4f, alpha(blend(NIGHT, STORM, 0.2f + 0.8f * rnd(i, 6)), 0.75f * storm));
        }
        m.sprite(SOFT, true, 0, sky - 0.2f, 0, 1.8f + flash, 0, alpha(VIOLET, (0.35f + 0.6f * flash) * storm));
        for (int s = -1; s <= 1; s += 2) {                                                       // it looks down at the foe and at you: two slanted eyes
            float x = s * 0.62f, y = sky - 0.55f, z = -1.45f, glow = storm * storm;
            m.sprite(SOFT, true, x, y, z, 0.42f, 0, alpha(GOLD, 0.35f * glow));
            for (int k = 0; k < 5; k++) { float f = k / 2f - 1; m.point(x + 0.34f * f, y + s * 0.15f * f - 0.05f * (1 - f * f), z, 0.105f * (1 - f * f) + 0.004f, alpha(blend(GOLD, HOT, 0.25f), glow)); }
            m.ribbon(BOLT, true, 0.5f, 0);
            m.streak(SOFT, false, x, y - 0.03f, z - 0.03f, 0, 0.10f, 0, 0.035f, alpha(NIGHT, glow), alpha(NIGHT, glow));
        }
        float lean = 0.9f * (rnd(which, 11) - 0.5f), side = 0.9f * (rnd(which, 12) - 0.5f);
        for (int line = 0, all = m.some(3, 1); line < all; line++) {
            int n = m.some(20, 10);
            for (int k = 0; k < n; k++) { float f = k / (n - 1f), g = 1 - f, twist = line == 0 ? 0 : 0.40f * sin(PI * f); X[k] = lean * g + twist * sin(f * 9 + line * PI + t * 0.3f); Y[k] = 0.05f + (sky - 0.4f) * g; Z[k] = side * g + twist * cos(f * 9 + line * PI + t * 0.3f); }
            crook(n, line == 0 ? 0.38f : 0.30f, 0.10f, 30 + which * 7 + line * 11, t, true);
            bolt(m, n, line == 0 ? 0.26f * (1 + 0.6f * flash) : 0.09f, smooth((t - 5) / 6), down >= 1 ? 1.01f : down, on, t, line == 0 ? blend(LILAC, HOT, flash) : VIOLET);
        }
        if (q < 0) return;
        m.light(0, 0.9f * foe, 0, 1.8f * foe, VIOLET, flash);
        if (landed) print(m, t, q);
        for (int k = 0, n = m.some(8, 3); k < n; k++) { float p = clamp(q / 10), a = TAU * rnd(k + which, 51), r = (0.4f + 1.3f * ease(p)) * foe; if (p < 1) m.shard(cos(a) * r, 0.1f + 3.4f * p * (1 - p) * (0.5f + rnd(k, 52)), sin(a) * r, 0.10f * cos(a), 0.12f, 0.10f * sin(a), 0.035f, q * 0.4f + k, alpha(k % 2 == 0 ? HOT : LILAC, 1 - p)); }
    }
    /** What the bolt does to the ground: the paw, a wave, and short bolts that run off. */
    private static void print(MagicMesh m, float t, float q) {
        float big = 1.05f * foe, stay = 1 - smooth((q - 10) / 8), hot = 1 - clamp(q / 9), spread = ease(q / 2);
        m.sign(SOFT, false, 0, 0.03f, 0, 0, 1, 0, 2.6f * big, 0, alpha(NIGHT, 0.55f * stay)); m.sign(SOFT, true, 0, 0.04f, 0, 0, 1, 0, 2.2f * big, 0, alpha(VIOLET, (0.4f + 0.5f * hot) * stay)); m.sign(CRACK, true, 0, 0.05f, 0, 0, 1, 0, 2.4f * big * spread, which * 1.3f, alpha(LILAC, hot * stay));
        ThunderStep.pad(m, 0, 0.06f, -0.25f * big, 0.62f * big * spread, 0.46f * big * spread, stay, hot);
        for (int k = 0; k < 4; k++) {
            float s = (k - 1.5f) / 1.5f, tx = 0.72f * big * s, tz = (0.58f - 0.30f * s * s) * big;
            ThunderStep.pad(m, tx, 0.06f, tz, 0.19f * big * spread, 0.27f * big * spread, stay, hot);
            for (int j = 0; j < 4; j++) { float f = j / 3f; m.point(tx + 0.16f * s * f * big, 0.08f, tz + (0.34f + 0.60f * f) * big, 0.08f * (1 - f) + 0.004f, alpha(HOT, stay * (0.4f + 0.6f * hot))); }
            m.ribbon(BOLT, true, 1, 0);
        }
        float open = clamp(q / 7);
        if (open < 1) m.wave(0, 0.12f, 0, 0, 1, 0, 2.6f * foe, open, alpha(LILAC, 0.8f));
        for (int k = 0, n = m.some(5, 2); k < n; k++) {                                          // it runs off over the ground
            float a = TAU * (k + 0.7f * rnd(k + which, 41)) / n, far = (1.5f + 1.1f * rnd(k + which, 42)) * foe;
            for (int j = 0; j < 8; j++) { float f = j / 7f; X[j] = cos(a) * far * f; Y[j] = 0.15f + 0.5f * sin(PI * f) * rnd(k, 43); Z[j] = sin(a) * far * f; }
            crook(8, 0.24f, 0.08f, 110 + k * 7 + which, t, false); bolt(m, 8, 0.085f, clamp((q - 2) / 6), clamp(q / 1.6f + 0.1f), 1 - smooth((q - 4) / 4), t, k % 2 == 0 ? HOT : LILAC);
        }
    }
}
