package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.ThunderAwakening.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * Black Thunder Fang. 0 lightning leaps from the cat's claw to the foe and up and down past it; 2 black storm gathers over and under the foe as a jaw, lightning draws the outline of four long fangs and they fill with tooth from the root;
 * {@link #SNAP} they snap shut through the foe; three beats pump lightning down into it; {@link #RIP} they tear loose and splinter. The bite marks stay and crackle until {@code last}: as long as the foe cannot heal.
 * Stage: the foe's feet at 0, the cat at -z, sizes for a foe two blocks high ({@link #tall}, {@link #deep} fit it to others). At most 2600 faces, about 60 once the fangs are gone, no allocation per frame, no Minecraft class
 * (tools/fran_race/fang_film draws it without the game). Render thread only.
 */
final class ThunderFang {
    static final float SNAP = 7.5f, RIP = 21, GONE = 31;
    private static final int IVORY = 0xFFF6EEDC, AMBER = 0xFFC9A98C, GUM = 0xFF0C0718, WINE = 0xFF2A1248;
    /** How high the foe stands on this stage (2 = a person), how far it reaches forward from its middle, and how far it has turned since; where the claw is and how large next to the foe. Set before {@link #draw}. */
    static float tall = 2, deep = 0.3f, turn, clawX = -0.34f, clawY = 1.25f, clawZ = -2.5f, claw = 1;
    private ThunderFang() {}

    /** {@code last}: when the foe can heal again. {@code own}: seen through the cat's or the foe's own eyes, where the first bolt and the flash would cover everything. */
    static void draw(MagicMesh m, float t, float last, boolean own) {
        cast(m, t, own);
        if (t < GONE) {
            float grown = ease((t - 3.2f) / 3.4f), back = MagicMesh.span(t, 4.5f, 6.4f, 6.6f, SNAP), shut = clamp((t - 6.6f) / (SNAP - 6.6f)), beat = beat(t), rip = smooth((t - RIP) / 5), burst = clamp((t - RIP - 2.5f) / (GONE - RIP - 2.5f));
            shut = shut * shut;
            float jolt = t < SNAP ? 0 : 0.05f * (float) Math.exp(-(t - SNAP) * 0.35f) * sin(t * 5.3f);
            float len = 0.35f + 0.325f * tall, front = -(deep - 0.3f) * 1.5f, over = tall + mix(1.05f, 0.36f, shut) + 0.30f * back - 0.10f * beat + jolt + 0.35f * rip, under = mix(-0.55f, 0.08f, shut) - 0.12f * back + 0.06f * beat - 0.30f * rip, pull = -0.55f * rip;
            jaw(m, t, over, 0.22f + pull, 1, grown, burst);
            jaw(m, t, under + 0.10f, front - 0.30f + pull, -1, grown, burst);
            for (int k = -1; k <= 1; k += 2) {
                fang(m, t, k, 0.47f, over, 0.24f + pull, -1, 1.62f * len, 0.215f, grown, beat, burst, true);
                fang(m, t, k, 0.33f, under, front - 0.34f + pull, 1, 1.22f * len, 0.165f, grown, beat, burst, true);
                if (m.some(10, 1) > 3) for (int i = 0; i < 2; i++) { fang(m, t, k * (i + 1) * 4, 0.10f + 0.155f * i, over, 0.42f - 0.06f * i + pull, -1, 0.40f - 0.03f * i, 0.075f, grown, beat, burst, false); fang(m, t, k * (i + 1) * 5, 0.07f + 0.12f * i, under, front - 0.52f + 0.05f * i + pull, 1, 0.34f, 0.062f, grown, beat, burst, false); }
            }
        }
        bite(m, t, own ? 0.45f : 1);
        wounds(m, t, last);
    }

    /** Three beats after the bite. */
    private static float beat(float t) { float b = 0; for (int i = 0; i < 3; i++) { float q = t - 10.5f - 3.4f * i; if (q > -0.8f) b = Math.max(b, q < 0 ? 1 + q / 0.8f : (float) Math.exp(-q * 0.9f)); } return t > RIP ? 0 : b; }

    // ------------------------------------------------------------------ from the claw to the foe
    private static void cast(MagicMesh m, float t, boolean own) {
        if (t > 9) return;
        float hx = clawX, hy = clawY, hz = clawZ, head = clamp(t / 2.2f), tail = clamp((t - 4) / 4);
        for (int i = 0; i < 4; i++) {
            float up = i % 2 == 0 ? tall + 0.95f : 0.05f, k = i < 2 ? -1 : 1;
            for (int j = 0; j < 16; j++) { float f = j / 15f, g = f * f * (3 - 2 * f); X[j] = mix(hx, 0.45f * k, g) + (own ? 0.15f : 0.35f) * k * sin(PI * f); Y[j] = mix(hy, up, g); Z[j] = mix(hz, i % 2 == 0 ? 0.2f : -0.3f, f); }
            crook(16, 0.20f, 0.14f, 20 + i * 9, t, true); bolt(m, 16, (own ? 0.05f : 0.12f) * claw, tail, head, 1, t, i % 2 == 0 ? HOT : LILAC);
        }
        m.light(hx, hy, hz, (own ? 0.3f : 0.7f) * claw, VIOLET, 1 - clamp((t - 1) / 5));
    }

    // ------------------------------------------------------------------ the jaw: black storm the teeth grow from
    private static void jaw(MagicMesh m, float t, float y, float z, int side, float grown, float burst) {
        float on = smooth((t - 1.6f) / 2.5f) * (1 - smooth((burst - 0.42f) / 0.5f));
        if (on <= 0) return;
        m.halo(0, y, z, 0.9f, 1.25f, alpha(VIOLET, 0.34f * on));
        for (int pass = 0; pass < 2; pass++) {                                                  // the gum, a thick black bow with a burning lip
            for (int i = 0; i <= 14; i++) { float u = i / 7f - 1, w = 0.10f * sin(u * 6 + t * 0.5f) * 0.4f; m.point(0.74f * u, y + side * (0.10f - 0.16f * u * u) + w * 0.4f, z + 0.26f * (1 - u * u) - 0.06f, (pass == 0 ? 0.19f : 0.24f) * (side > 0 ? 1 : 1.25f) * (1 - 0.45f * u * u) * on, pass == 0 ? alpha(GUM, on) : alpha(blend(VIOLET, LILAC, 0.4f), 0.55f * on)); }
            m.ribbon(pass == 0 ? RIBBON : BOLT, pass == 1, 2, t * 0.06f);
        }
        for (int i = 0, n = m.some(13, 6); i < n; i++) {                                        // black fire that streams away from the bite
            float u = 2 * (i + 0.5f) / n - 1, len = (0.42f + 0.40f * rnd(i, 7)) * on * (0.8f + 0.25f * sin(t * 0.6f + i * 1.7f)), wave = t * 0.55f + i * 1.3f, x = 0.72f * u, y0 = y + side * (0.12f - 0.16f * u * u), rise = side > 0 ? len : 0.30f * len, z0 = z + 0.20f * (1 - u * u);
            for (int pass = 0; pass < 2; pass++) {
                for (int q = 0; q <= 4; q++) { float f = q / 4f; m.point(x + 0.35f * u * f + 0.10f * f * sin(wave - 3 * f), y0 + rise * f, z0 - (side > 0 ? 0.42f * len * f * f : 0.75f * len * f) + 0.08f * f * sin(wave * 0.8f), pass == 0 ? 0.17f : 0.20f, pass == 0 ? alpha(blend(GUM, WINE, f), on) : alpha(blend(VIOLET, 0xFFB57CFF, f), on * 0.42f * (0.35f + 0.65f * f))); }
                m.ribbon(TUFT, pass == 1, 1, 0);
            }
        }
        for (int i = 0, n = m.some(9, 4); i < n; i++) { float a = i * 2.4f + t * 0.10f * side, u = 2 * rnd(i, 9) - 1; m.sprite(i % 2 == 0 ? CLOUD : SMOKE, false, 0.85f * u, side > 0 ? y + 0.30f + 0.28f * rnd(i, 10) : Math.max(0.24f, y + 0.16f + 0.12f * rnd(i, 10)), z + 0.25f * sin(a) - (side > 0 ? 0 : 0.30f), (0.42f + 0.22f * rnd(i, 11)) * (side > 0 ? 1 : 0.55f), a, alpha(blend(NIGHT, STORM, rnd(i, 12)), 0.60f * on)); }
    }

    // ------------------------------------------------------------------ a fang
    private static final int RINGS = 11, SIDES = 12;
    private static final float[] SP = new float[(RINGS + 1) * 3], N3 = new float[3];
    /** A point of the fang's middle line, 0 root .. 1 tip: it bows outward and hooks back at the end like a cat's. */
    private static float sx(int k, float x, float f) { return Math.signum(k) * x * (1 + 0.16f * sin(PI * f) - 0.30f * f * f); }
    private static float sz(float z, int down, float f, float len) { return z + len * (down < 0 ? 0.17f * sin(PI * f * 0.9f) - 0.26f * f * f : -0.15f * sin(PI * f * 0.9f) + 0.24f * f * f); }
    private static float thick(float f) { return (float) Math.pow(Math.max(0, 1 - Math.pow(f, 1.55)), 0.80) * (0.92f + 0.14f * sin(PI * Math.min(1, f * 1.7f))); }

    private static void fang(MagicMesh m, float t, int k, float x, float y, float z, int dir, float len, float r, float grown, float beat, float burst, boolean big) {
        float draw = clamp((t - 2) / 3.2f);
        if (big && draw > 0 && grown < 1) for (int s = -1; s <= 1; s += 2) {                     // lightning draws its edge first, both sides to the tip
            for (int i = 0; i < 12; i++) { float f = i / 11f; X[i] = sx(k, x, f) + s * r * thick(f); Y[i] = y + dir * len * f; Z[i] = sz(z, dir, f, len); }
            crook(12, 0.05f, 0.03f, 60 + k * 3 + s + dir * 11, t, false); bolt(m, 12, 0.055f, 0, draw, 1 - 0.8f * grown, t, HOT);
        }
        if (grown <= 0.02f || burst >= 1) return;
        float L = len * grown, R = r * (0.55f + 0.45f * grown);
        int rings = big ? m.some(RINGS, 6) : 4, sides = big ? m.some(SIDES, 7) : 5;
        if (burst < 0.75f) {
            for (int i = 0; i <= rings; i++) {
                float f = i / (float) rings, left = burst <= 0 ? 1 : clamp(1.15f - 2.6f * burst + 0.75f * (1 - f)), h = 0.02f, cx = sx(k, x, f), cy = y + dir * L * f, cz = sz(z, dir, f, len), tx = sx(k, x, f + h) - cx, ty = dir * L * h, tz = sz(z, dir, f + h, len) - cz, tl = (float) Math.sqrt(tx * tx + ty * ty + tz * tz), q = thick(f) * R, slope = (thick(Math.min(1, f + 0.04f)) - thick(Math.max(0, f - 0.04f))) * r / (0.08f * len);
                tx /= tl; ty /= tl; tz /= tl;
                float ux = 1 - tx * tx, uy = -tx * ty, uz = -tx * tz, ul = (float) Math.sqrt(ux * ux + uy * uy + uz * uz); ux /= ul; uy /= ul; uz /= ul;
                float vx = ty * uz - tz * uy, vy = tz * ux - tx * uz, vz = tx * uy - ty * ux;
                for (int j = 0; j <= sides; j++) {
                    float g = TAU * j / sides, c = cos(g), s = sin(g), keel = big ? 1 + 0.20f * (float) Math.pow(Math.abs(s), 7) : 1, X0 = ux * c + vx * s * 1.18f, Y0 = uy * c + vy * s * 1.18f, Z0 = uz * c + vz * s * 1.18f;
                    float nx = ux * c + vx * s - tx * slope, ny = uy * c + vy * s - ty * slope, nz = uz * c + vz * s - tz * slope, nl = (float) Math.sqrt(nx * nx + ny * ny + nz * nz); nx /= nl; ny /= nl; nz /= nl;
                    float PX = cx + X0 * q * keel, PY = cy + Y0 * q * keel, PZ = cz + Z0 * q * keel, ex = m.eye(0) - PX, ey = m.eye(1) - PY, ez = m.eye(2) - PZ, el = (float) Math.sqrt(ex * ex + ey * ey + ez * ez), see = (nx * ex + ny * ey + nz * ez) / el;
                    float lit = clamp(0.40f + 0.62f * (0.35f * nx + 0.72f * ny * 0.6f - 0.60f * nz)), gloss = (float) Math.pow(clamp(0.25f * nx + 0.45f * ny - 0.55f * nz + 0.45f * see), 14), rim = (float) Math.pow(1 - clamp(see), 2.6);
                    float root = smooth((0.40f - f) / 0.32f), warm = smooth((0.62f - f) / 0.40f);
                    int ivory = blend(blend(0xFF5D4A74, IVORY, lit), blend(0xFF3C2A4E, AMBER, lit), 0.55f * warm), black = blend(GUM, 0xFF3B2264, lit), col = blend(blend(ivory, black, root), 0xFFFFFFFF, 0.75f * gloss * (1 - 0.6f * root));
                    col = blend(col, blend(VIOLET, HOT, beat), clamp(rim * (0.75f + 0.25f * root) + 0.30f * beat * root));
                    if (left < 0.8f) col = blend(col, blend(HOT, VIOLET, left * 1.6f), clamp((0.8f - left) * 1.5f));      // only where it burns right now
                    m.node(PX, PY, PZ, j / (float) sides, f, alpha(col, left));
                }
            }
            m.net(MOON, false, sides + 1);
        }
        if (big && burst > 0) for (int i = 0, n = m.some(9, 4); i < n; i++) {                    // from the tip up it burns away, and splinters of it fly
            float f = (i + 0.5f) / n, go = clamp(burst * 1.5f - 0.35f * (1 - f)), a = TAU * rnd(i + k * 13, 42), fly = ease(go) * (0.55f + 0.7f * rnd(i + k * 17, 41)), on = clamp(go * 8) * (1 - smooth((go - 0.35f) / 0.65f));
            if (on > 0) m.shard(sx(k, x, f) + cos(a) * fly, y + dir * L * f + (0.55f * rnd(i + k * 7, 43) + 0.1f) * fly - 0.9f * go * go, sz(z, dir, f, len) + sin(a) * fly - 0.25f * fly, 0.30f * (rnd(i, 44) - 0.5f), 0.14f + 0.26f * rnd(i + k * 5, 45), 0.30f * (rnd(i, 46) - 0.5f), 0.022f + 0.040f * rnd(i + k * 3, 47), t * 0.25f + i, alpha(blend(rnd(i + k, 48) < 0.4f ? 0xFF5B3A8E : IVORY, LILAC, 0.6f * go), on));
        }
        if (!big || burst > 0) return;
        for (int v = 0; v < 3; v++) {                                                           // veins of lightning that run down it, brighter with every beat
            float a = TAU * (v / 3f + 0.12f), glow = clamp(0.30f + 0.70f * beat) * smooth((grown - 0.6f) / 0.4f);
            for (int i = 0; i < 12; i++) { float f = 0.05f + 0.80f * i / 11f, w = a + 0.9f * kinked(i, v + k * 3 + dir) , q = thick(f) * R * 1.05f; X[i] = sx(k, x, f) + cos(w) * q; Y[i] = y + dir * L * f; Z[i] = sz(z, dir, f, len) + sin(w) * q * 1.18f; }
            for (int i = 0; i < 12; i++) { float f = i / 11f, run = frac(f - t * 0.16f + v * 0.3f), c = clamp(1 - Math.abs(run - 0.5f) * 3); m.point(X[i], Y[i], Z[i], 0.030f * (1 - 0.6f * f) * (1 + beat), alpha(blend(VIOLET, HOT, c), glow * (0.55f + 0.45f * c) * (1 - f * 0.5f))); }
            m.ribbon(BOLT, true, 2, -t * 0.12f);
        }
    }
    private static float kinked(int i, int seed) { return rnd(i, seed + 200) - 0.5f; }

    // ------------------------------------------------------------------ the bite
    private static void bite(MagicMesh m, float t, float glare) {
        float q = t - SNAP, mid = 0.575f * tall, z0 = -(deep - 0.3f);
        if (q < 0) return;
        float flash = 1 - clamp(q / 4.5f);
        if (flash > 0) { m.light(0, mid, z0 - 0.45f, 2.1f * (0.4f + 0.6f * glare), VIOLET, flash * glare); m.sprite(SPARK, true, 0, mid, z0 - 0.5f, 1.7f * glare * (0.6f + 0.4f * flash), 0.3f + q * 0.05f, alpha(HOT, flash * flash)); }
        for (int i = 0; i < 2; i++) { float p = (q - i * 1.6f) / 7; if (p > 0 && p < 1) m.wave(0, mid, -0.1f, 0, 0.25f, -1, 1.9f + 0.7f * i, p, alpha(i == 0 ? LILAC : VIOLET, glare)); }
        float dust = clamp(q / 11);
        if (dust < 1) for (int i = 0, n = m.some(10, 5); i < n; i++) { float a = TAU * i / n + rnd(i, 71), r = 0.5f + 1.3f * ease(dust) * (0.7f + 0.4f * rnd(i, 72)); m.sprite(SMOKE, false, cos(a) * r, 0.18f + 0.35f * dust, sin(a) * r, 0.30f + 0.45f * dust, a, alpha(STORM, 0.6f * (1 - dust))); }
        for (int b = 0; b < 4; b++) {                                                           // the bite and each beat throw bolts out of the foe
            float s = b == 0 ? q : t - 10.5f - 3.4f * (b - 1), head = clamp(s / 1.8f), tail = clamp((s - 1.5f) / 3.5f);
            if (s < 0 || tail >= 1) continue;
            for (int i = 0, n = m.some(b == 0 ? 7 : 4, 2); i < n; i++) {
                float a = TAU * (i + 0.7f * rnd(i + b * 9, 74)) / n, up = rnd(i + b * 9, 75) - 0.35f, far = (b == 0 ? 1.9f : 1.2f) * (0.7f + 0.5f * rnd(i + b * 9, 76));
                for (int k = 0; k < 10; k++) { float f = k / 9f; X[k] = cos(a) * (0.2f + far * f); Y[k] = Math.max(0.08f, mid + up * far * f * 1.2f - 0.5f * f * f); Z[k] = sin(a) * (0.2f + far * f) - 0.1f; }
                crook(10, 0.26f, 0.18f, 160 + i * 9 + b * 41, t, false); bolt(m, 10, 0.11f, tail, head, 1 - 0.6f * tail, t, blend(LILAC, HOT, 1 - clamp(s / 3)));
            }
        }
        float torn = t - RIP - 1;                                                               // tearing loose: four rents that flare and go out
        if (torn > 0 && torn < 9) for (int i = 0; i < 4; i++) {
            float x = (i % 2 == 0 ? -1 : 1) * (i < 2 ? 0.30f : 0.20f), y0 = (i < 2 ? 0.725f : 0.375f) * tall, y1 = (i < 2 ? 0.475f : 0.55f) * tall, to = clamp(torn / 2.5f), on = 1 - smooth((torn - 3) / 6);
            for (int pass = 0; pass < 2; pass++) { for (int k = 0; k <= 8; k++) { float f = k / 8f * to; m.point(x + 0.10f * Math.signum(x) * sin(PI * f), mix(y0, y1, f), z0 - 0.22f - 0.35f * f, 0.075f * sin(PI * (0.08f + 0.88f * k / 8f)) * (pass == 0 ? 0.6f : 1.2f), pass == 0 ? alpha(NIGHT, on) : alpha(HOT, on)); } m.ribbon(pass == 0 ? RIBBON : BOLT, pass == 1, 1, 0); }
        }
    }

    /** What the bite leaves: four black punctures with a burning rim, lightning that jumps from one to the next. They are there exactly as long as the foe cannot heal. */
    private static final float[][] HOLES = {{-0.29f, 1.30f}, {0.29f, 1.30f}, {0.19f, 0.86f}, {-0.19f, 0.86f}};
    private static void wounds(MagicMesh m, float t, float last) {
        float on = smooth((t - RIP) / 4) * (1 - smooth((t - last + 10) / 10)), z = 0.17f + 2.3f * (deep - 0.3f), c = cos(turn), d = sin(turn);
        if (on <= 0) return;
        for (int s = -1; s <= 1; s += 2) for (int i = 0; i < 4; i++) {                            // chest and back, they turn with it: it went right through
            float throb = 0.75f + 0.25f * sin(t * 0.42f + i), x = HOLES[i][0], y = HOLES[i][1] * tall / 2, nx = d * s, nz = c * s;
            m.sign(SOFT, true, c * x + nx * z, y, nz * z - d * x, nx, 0, nz, 0.24f, 0, alpha(VIOLET, on * throb)); m.sign(SOFT, false, c * x + nx * z * 1.03f, y, nz * z * 1.03f - d * x, nx, 0, nz, 0.125f, 0, alpha(NIGHT, on));
            m.sign(SOFT, false, c * x + nx * z * 1.05f, y, nz * z * 1.05f - d * x, nx, 0, nz, 0.09f, 0, alpha(NIGHT, on)); m.sign(CRACK, true, c * x + nx * z * 1.07f, y, nz * z * 1.07f - d * x, nx, 0, nz, 0.17f * throb, i * 1.7f, alpha(HOT, on * throb));
        }
        for (int i = 0; i < 2; i++) {
            int b = (int) (t / 4 + i * 0.5f) * 3 + i, a = (int) (rnd(b, 81) * 4), e = (a + 1 + (int) (rnd(b, 82) * 3)) % 4; float p = frac(t / 4 + i * 0.5f), side = rnd(b, 83) < 0.65f ? 1 : -1;
            for (int k = 0; k < 8; k++) { float f = k / 7f, x = mix(HOLES[a][0], HOLES[e][0], f), q = side * (z + 0.01f + 0.13f * sin(PI * f)); X[k] = c * x + d * q; Y[k] = mix(HOLES[a][1], HOLES[e][1], f) * tall / 2; Z[k] = c * q - d * x; }
            crook(8, 0.09f, 0.07f, 300 + b % 60, t, true); bolt(m, 8, 0.058f, clamp(p * 2 - 1), clamp(p * 3), on, t, i == 0 ? HOT : LILAC);
        }
    }
}
