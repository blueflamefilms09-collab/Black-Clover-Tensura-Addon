package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * The Black Thunder Awakening, {@link #TICKS} ticks. 0 a sigil of claws and bolts writes itself under the cat, ring by ring, while storm clouds gather and the light goes; 9 black lightning strikes its six seats one after another and
 * runs into the middle like something liquid; 24 the pool gives birth to the tiger, it climbs out of a twister of storm; 44 it roars: the sigil bursts, waves and bolts run out over the ground; 57 it burns away and pours into the cat,
 * wherever it has gone by then, and that lightning stays as {@link #aura}. At most 2600 faces, no allocation per frame, no Minecraft class (tools/fran_race/awakening_film draws it without the game). {@link ThunderFlow} puts it into the world.
 */
final class ThunderAwakening {
    static final int NIGHT = 0xFF05030B, STORM = 0xFF16102A, VIOLET = 0xFF8A3DFF, LILAC = 0xFFC79BFF, HOT = 0xFFF0E2FF, GOLD = 0xFFFFC21E;
    static final float TAU = 6.2831853f, PI = 3.14159265f, R = 3.1f, ROAR = 44;
    static final int TICKS = 80;
    /** When the lightning has reached the cat. */
    static final float AURA = 58;
    /** How far the tiger bows its head: more for the cat's own eyes, that look up at it from below. Set before {@link #draw}. */
    static float bow;
    private ThunderAwakening() {}

    /** How dark the sky is, 0..1. */
    static float gloom(float t) { return smooth(t / 14) * (1 - smooth((t - 52) / 24)); }

    /** {@code x, y, z}: where the cat is by now, seen from where it stood. */
    static void draw(MagicMesh m, float t, float x, float y, float z) {
        float storm = smooth((t - 2) / 14) * (1 - smooth((t - 45) / 12));
        ground(m, t);
        clouds(m, t, storm);
        for (int i = 0; i < 6; i++) strike(m, i, t);
        twister(m, t);
        tiger(m, t);
        roar(m, t);
        pour(m, t, x, y, z);
    }

    // ------------------------------------------------------------------ lightning
    private static final float[] X = new float[24], Y = new float[24], Z = new float[24];
    private static float kink(float f, int seed) { int i = (int) Math.floor(f); float k = f - i; return mix(rnd(i, seed), rnd(i + 1, seed), k) - 0.5f; }
    /** Bends the path in X, Y, Z (n points) into a bolt: big slow bends that swim, small kinks that jump every other tick. {@code tied}: the far end stays where it is. */
    private static void crook(int n, float amp, int seed, float t, boolean tied) { crook(n, amp, amp, seed, t, tied); }
    private static void crook(int n, float amp, float high, int seed, float t, boolean tied) {
        int j = (int) (t / 2);
        for (int i = 0; i < n; i++) {
            float f = i / (n - 1f), e = Math.min(1, f * 5) * (tied ? Math.min(1, (1 - f) * 5) : 1) * amp;
            X[i] += e * (1.5f * kink(f * 4 + t * 0.05f, seed) + 1.1f * (rnd(i + j * 31, seed + 3) - 0.5f)); Y[i] += e * high / amp * (1.2f * kink(f * 4 + t * 0.05f, seed + 1) + 0.9f * (rnd(i + j * 31, seed + 4) - 0.5f)); Z[i] += e * (1.5f * kink(f * 4 + t * 0.05f, seed + 2) + 1.1f * (rnd(i + j * 31, seed + 5) - 0.5f));
        }
    }
    /** Black in the middle, burning along both edges. {@code from}..{@code to} of the path is there, the ends are thin. */
    private static void bolt(MagicMesh m, int n, float half, float from, float to, float on, float t, int edge) {
        if (on <= 0.02f || to <= from) return;
        for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i < n; i++) {
                float f = i / (n - 1f), in = clamp((f - from) * 8) * clamp((to - f) * 8 + (to >= 1 ? 1 : 0)), w = half * (0.25f + 0.75f * in) * (0.72f + 0.56f * rnd(i * 7 + n, (int) (t / 2)));
                m.point(X[i], Y[i], Z[i], pass == 0 ? w * 0.46f : w, pass == 0 ? alpha(NIGHT, in * on) : alpha(edge, in * on));
            }
            m.ribbon(pass == 0 ? RIBBON : BOLT, pass == 1, pass == 0 ? 1 : 3, -t * 0.12f);
        }
    }

    // ------------------------------------------------------------------ the ground
    private static void ground(MagicMesh m, float t) {
        float on = smooth(t / 6), broken = smooth((t - ROAR) / 11), full = smooth((t - 12) / 22), hit = t < ROAR ? 0 : 1 - clamp((t - ROAR) / 9);
        m.sign(SOFT, false, 0, 0.03f, 0, 0, 1, 0, R * 1.75f, 0, alpha(NIGHT, 0.80f * on * (1 - smooth((t - 50) / 14))));
        m.sign(SOFT, true, 0, 0.04f, 0, 0, 1, 0, R * (1.15f + 0.9f * hit), 0, alpha(VIOLET, (0.22f + 0.33f * full + 0.6f * hit) * on * (1 - smooth((t - 50) / 14))));
        m.sigil(THUNDER_SIGIL, 0, 0.07f, 0, 0, 1, 0, R, t * 0.011f, 0.05f, clamp(t / 17), broken, blend(LILAC, HOT, 0.5f * full), blend(VIOLET, GOLD, 0.75f * full));
        m.sigil(THUNDER_SIGIL, 0, 0.06f, 0, 0, 1, 0, R, t * 0.011f, 0.05f, clamp(t / 17), broken, alpha(VIOLET, 0.9f), alpha(VIOLET, 0.6f * (1 - full)));
        float pool = smooth((t - 17) / 9) * (1 - smooth((t - 40) / 7));                      // what has run together in the middle: a black pool with a burning shore
        if (pool > 0) {
            for (int pass = 0; pass < 2; pass++) { for (int i = 0; i <= 28; i++) { float a = TAU * i / 28, r = 1.35f * pool * (1 + 0.10f * sin(a * 3 + t * 0.4f) + 0.06f * sin(a * 5 - t * 0.6f)); m.node(cos(a) * r * (pass == 0 ? 0 : 0.80f), 0.10f, sin(a) * r * (pass == 0 ? 0 : 0.80f), i / 7f, t * 0.03f, pass == 0 ? NIGHT : alpha(LILAC, 0)); } for (int i = 0; i <= 28; i++) { float a = TAU * i / 28, r = 1.35f * pool * (1 + 0.10f * sin(a * 3 + t * 0.4f) + 0.06f * sin(a * 5 - t * 0.6f)); m.node(cos(a) * r, 0.10f, sin(a) * r, i / 7f, t * 0.03f + 0.5f, pass == 0 ? alpha(NIGHT, 0.75f) : LILAC); } m.net(pass == 0 ? RIBBON : FLAME, pass == 1, 29); }
        }
        float crack = t < ROAR ? 0 : 1 - smooth((t - ROAR - 3) / 13);
        if (crack > 0) m.sign(CRACK, true, 0, 0.05f, 0, 0, 1, 0, 5.2f * ease((t - ROAR) / 5), 0.4f, alpha(LILAC, crack));
    }

    /** Storm clouds: a dark ring that turns in over the sigil, lit from inside. */
    private static void clouds(MagicMesh m, float t, float on) {
        if (on <= 0) return;
        int n = m.some(26, 12);
        float blown = ease((t - ROAR) / 14), out = 1 + 0.35f * blown;                       // the roar blows them up and away, never down into anybody's view
        for (int i = 0; i < n; i++) {
            float a = TAU * i * 0.618f + t * (0.022f + 0.01f * rnd(i, 2)), r = (1.2f + 4.6f * (float) Math.sqrt(rnd(i, 3))) * (1.5f - 0.5f * on) * out, y = 6.5f + 0.9f * rnd(i, 4) - 0.012f * r * r + 3.5f * blown, s = 1.5f + 0.9f * rnd(i, 5);
            m.sprite(i % 2 == 0 ? CLOUD : SMOKE, false, cos(a) * r, y, sin(a) * r - 0.6f, s, a * 0.3f, alpha(blend(NIGHT, STORM, 0.3f + 0.7f * rnd(i, 6)), 0.62f * on));
        }
        for (int i = 0; i < 5; i++) { float beat = rnd((int) (t / 2.5f) + i * 13, 7), a = TAU * rnd((int) (t / 2.5f), 8 + i); if (beat > 0.45f) m.sprite(SOFT, true, cos(a) * 3, 6.2f, sin(a) * 3 - 0.6f, 1.5f + beat, 0, alpha(VIOLET, 0.55f * on * beat)); }
    }

    // ------------------------------------------------------------------ the strikes that feed the sigil
    private static final int[] ORDER = {0, 3, 1, 4, 2, 5};
    private static void strike(MagicMesh m, int i, float t) {
        float born = 9 + 2.6f * ORDER[i], q = t - born, a = TAU * i / 6 + t * 0.011f, sx = sin(a) * R * 0.89f, sz = cos(a) * R * 0.89f;
        if (q < 0 || t > 40) return;
        float down = clamp(q / 1.6f), on = 1 - smooth((q - 7) / 5), flash = 1 - clamp(q / 4), sway = 1.9f + 0.5f * rnd(i, 21);
        int n = 20;
        for (int k = 0; k < n; k++) { float f = k / (n - 1f), g = 1 - f; X[k] = sx * (1 + 0.75f * g) + sway * sin(a + 1.6f) * g * f; Y[k] = 6.0f * (float) Math.pow(g, 0.85f) + 0.08f; Z[k] = sz * (1 + 0.75f * g) + sway * cos(a + 1.6f) * g * f; }
        crook(n, 0.40f, 0.10f, 40 + i * 7, t, true);
        bolt(m, n, 0.26f * (1 + 0.7f * flash), 0, down, on, t, blend(VIOLET, HOT, 0.35f + 0.65f * flash));
        float bx = X[8], by = Y[8], bz = Z[8];                                                   // a side branch that finds no ground
        for (int k = 0; k < 7; k++) { float f = k / 6f; X[k] = bx + 1.3f * f * sin(a + 1.2f); Y[k] = by - 1.2f * f; Z[k] = bz + 1.3f * f * cos(a + 1.2f); }
        crook(7, 0.26f, 0.08f, 90 + i * 5, t, false); bolt(m, 7, 0.13f, 0, clamp(q / 2.4f), on * 0.9f, t, LILAC);
        m.light(sx, 0.2f, sz, 0.8f + 0.9f * flash, VIOLET, clamp(on * 0.5f + flash));
        float run = clamp((q - 1.4f) / 9), dry = smooth((t - 30) / 9);                             // and from its seat it runs on over the ground, liquid, in a curl to the middle
        if (run > 0 && dry < 1) {
            for (int k = 0; k < 18; k++) { float f = k / 17f, r = R * 0.89f * (1 - f) + 0.10f * sin(f * 11 - t * 0.55f + i), b = a + 1.35f * f + 0.10f * sin(f * 7 - t * 0.4f + i * 2); X[k] = sin(b) * r; Y[k] = 0.13f + 0.05f * sin(f * 9 - t * 0.5f); Z[k] = cos(b) * r; }
            bolt(m, 18, 0.24f + 0.05f * sin(t * 0.6f + i), dry * 0.9f, run, 1 - dry * 0.5f, t, blend(VIOLET, LILAC, 0.5f));
            int h = Math.min(17, (int) (run * 17)); if (run < 1) m.light(X[h], 0.2f, Z[h], 0.55f, LILAC, 0.9f);
        }
    }

    /** The storm it climbs out of: black bands and light that wind up from the pool to the clouds. */
    private static void twister(MagicMesh m, float t) {
        float up = ease((t - 21) / 13), on = up * (1 - smooth((t - 41) / 7));
        if (t < 21 || on <= 0) return;
        for (int i = 0; i < 9; i++) {
            boolean light = i % 3 == 2;
            for (int k = 0; k <= 14; k++) { float f = k / 14f, a = TAU * (i / 9f + 0.75f * f) + t * 0.30f, r = (1.15f + 1.0f * f + 0.22f * sin(f * 6 + t * 0.3f + i)) * (0.7f + 0.3f * up); m.point(cos(a) * r, 0.1f + 5.6f * f * up, sin(a) * r - 0.7f * f, light ? 0.05f + 0.16f * f * (1 - f) * 4 : 0.34f + 0.42f * f, light ? alpha(LILAC, on * (1 - f * 0.6f)) : alpha(blend(NIGHT, STORM, 0.5f + 0.5f * f), 0.60f * on * clamp(f * 6) * (1 - f * f * 0.5f))); }
            m.ribbon(RIBBON, light, light ? 3 : 1.2f, -t * 0.06f + i * 0.31f);
        }
        for (int i = 0, n = m.some(34, 14); i < n; i++) {                                        // its body: heaps of black cloud that wind upward, behind the cat more than before it
            float f = frac(t * 0.028f + i / 34f), a = i * 2.4f + t * 0.24f, r = (1.25f + 0.95f * f) * (0.7f + 0.3f * up), z = sin(a) * r, s = 0.75f + 0.65f * f;
            m.sprite(i % 2 == 0 ? CLOUD : SMOKE, false, cos(a) * r, 0.25f + 5.6f * f * up, z - 0.9f * f - 0.25f, s, a * 0.5f + t * 0.05f, alpha(blend(0xFF0A0516, 0xFF24113F, rnd(i, 32)), 0.60f * on * clamp(f * 6) * clamp((1 - f) * 4)));
        }
        for (int i = 0, n = m.some(16, 6); i < n; i++) { float f = frac(t * 0.045f + rnd(i, 31)), a = i * 2.4f + t * 0.2f, r = 1.0f + 1.4f * f; m.streak(SPARK, true, cos(a) * r, 0.2f + 5 * f, sin(a) * r - 0.7f * f, -sin(a) * 0.3f, 0.45f, cos(a) * 0.3f, 0.10f, alpha(VIOLET, 0), alpha(HOT, on * sin(PI * f))); }
    }

    // ------------------------------------------------------------------ the tiger
    static final float HX = 0, HY = 4.05f, HZ = -0.55f;
    private static float open(float t) { return smooth((t - 42.5f) / 3) * (1 - smooth((t - 58) / 5)); }
    private static void tiger(MagicMesh m, float t) {
        if (t < 23 || t > 72) return;
        float rise = smooth((t - 24) / 14), back = MagicMesh.span(t, 37, 42, 42.5f, 45.5f), thrust = smooth((t - 42.5f) / 3) * (1 - 0.6f * smooth((t - 56) / 8)), shake = open(t) * 0.035f, left = smooth((t - 23) / 8) * (1 - smooth((t - 59) / 11));
        float y = mix(0.4f, HY, rise) + 0.25f * back + 0.06f * sin(t * 0.18f), z = HZ - 0.45f * back + 0.75f * thrust, open = open(t);
        ThunderTiger.pose(HX + shake * sin(t * 5.1f), y + shake * sin(t * 6.3f), z, mix(0.55f, 1.62f, rise) * (1 + 0.05f * thrust), 0.55f * (1 - rise) - bow * rise + 0.42f * back - 0.10f * thrust + shake * sin(t * 4.3f), 0.10f * sin(t * 0.15f) * (1 - thrust), 0.08f + 0.70f * open);
        m.halo(HX, y, z, 1.8f, 4.2f, alpha(VIOLET, (0.30f + 0.40f * open) * left));
        for (int i = 0, n = m.some(7, 4); i < n; i++) { float a = TAU * i / n + t * 0.05f; m.sprite(SMOKE, false, HX + cos(a) * 1.7f, y - 0.2f + sin(a) * 1.5f, z - 1.4f, 1.5f, a, alpha(STORM, 0.55f * left)); }
        ThunderTiger.draw(m, t, left, clamp((t - 31) / 9) * (0.75f + 0.25f * sin(t * 0.5f)) + 0.35f * open, open, smooth((t - 33) / 5));
        for (int i = 0, n = m.some(4, 1); i < n; i++) {                                         // bolts that jump off its mane
            float a = TAU * (i + rnd((int) (t / 3), 51 + i)) / n;
            if (rnd((int) (t / 3), 61 + i) < 0.35f) continue;
            for (int k = 0; k < 8; k++) { float f = k / 7f; X[k] = HX + cos(a) * (1.1f + 1.5f * f); Y[k] = y + sin(a) * (1.1f + 1.3f * f); Z[k] = z - 0.5f - 0.6f * f; }
            crook(8, 0.36f, 130 + i * 9, t, false); bolt(m, 8, 0.15f, 0, 1.0f, left * rise, t, LILAC);
        }
    }

    // ------------------------------------------------------------------ the roar
    private static void roar(MagicMesh m, float t) {
        float q = t - ROAR;
        if (q < 0 || q > 24) return;
        float my = HY - 0.75f, mz = HZ + 2.6f, dy = -0.24f, dz = 0.97f;
        for (int i = 0; i < 5; i++) {                                                           // the voice: rings out of the throat, each wider than the last
            float p = (q - i * 2.3f) / 9; if (p <= 0 || p >= 1) continue;
            float d = 5.5f * ease(p), r = 0.5f + 3.6f * p; int c = blend(LILAC, VIOLET, p);
            m.ring(-0.9f, r * 0.55f, alpha(c, 0)); m.ring(-0.3f, r * 0.86f, alpha(c, (1 - p) * 0.75f)); m.ring(0.05f, r, alpha(blend(c, HOT, 0.6f), 1 - p * p)); m.ring(0.14f, r * 1.06f, alpha(c, 0));
            m.turned(FLAME, true, 0, my + dy * d, mz + dz * d, 0, dy, dz, 18, 4, 0.7f, -t * 0.05f, i * 0.3f, 0.12f, EVEN);
        }
        m.light(0, my, mz - 0.5f, 1.6f, VIOLET, 1 - smooth((q - 10) / 6));
        for (int i = 0; i < 2; i++) { float p = (q - i * 3.5f) / 12; if (p > 0 && p < 1) m.wave(0, 0.14f + 0.1f * i, 0, 0, 1, 0, 8.5f, p, i == 0 ? LILAC : VIOLET); }
        float dust = clamp(q / 15);
        for (int i = 0, n = m.some(20, 10); i < n && dust < 1; i++) { float a = TAU * i / n + rnd(i, 71), r = 1.5f + 5.2f * ease(dust) * (0.8f + 0.3f * rnd(i, 72)); m.sprite(SMOKE, false, cos(a) * r, 0.35f + 0.8f * dust * rnd(i, 73), sin(a) * r, 0.7f + 1.0f * dust, a + dust, alpha(STORM, 0.55f * (1 - dust))); }
        for (int i = 0, n = m.some(9, 5); i < n; i++) {                                         // bolts that race out over the ground
            float a = TAU * (i + 0.6f * rnd(i, 74)) / n, far = 5.5f + 3 * rnd(i, 75), head = clamp((q - 0.5f * rnd(i, 76)) / 4.5f), tail = clamp((q - 3) / 8);
            for (int k = 0; k < 13; k++) { float f = k / 12f; X[k] = cos(a) * (0.6f + far * f); Y[k] = 0.16f + 0.3f * sin(PI * f) * rnd(i, 77); Z[k] = sin(a) * (0.6f + far * f); }
            crook(13, 0.55f, 160 + i * 9, t, false); for (int k = 0; k < 13; k++) Y[k] = Math.max(0.08f, Y[k]);
            bolt(m, 13, 0.24f, tail, head, 1 - smooth((q - 6) / 6), t, blend(LILAC, HOT, 1 - clamp(q / 5)));
        }
    }

    /** It burns away and what it was made of runs down into the cat. */
    private static void pour(MagicMesh m, float t, float tx, float ty, float tz) {
        float q = t - 57;
        if (q < 0 || q > 16) return;
        for (int i = 0, n = m.some(7, 4); i < n; i++) {
            float b = q - i * 0.7f, head = clamp(b / 6), tail = clamp((b - 5) / 6), a = TAU * i / n, turn = (1.1f + 0.4f * rnd(i, 81)) * (i % 2 == 0 ? 1 : -1);
            for (int k = 0; k < 14; k++) { float f = k / 13f, r = mix(1.5f, 0.18f, f) + 0.7f * sin(PI * f), g = a + turn * TAU * 0.4f * f + t * 0.10f; X[k] = cos(g) * r + tx * f; Y[k] = mix(4.3f, 1.0f, f * f * 0.4f + f * 0.6f) + ty * f; Z[k] = sin(g) * r + mix(-0.3f, 0, f) + tz * f; }
            crook(14, 0.16f, 240 + i * 7, t, true); bolt(m, 14, 0.17f, tail, head, 1, t, i % 3 == 0 ? LILAC : VIOLET);
        }
        m.light(tx, 1.1f + ty, tz, 1.9f, VIOLET, 0.9f * sin(PI * clamp(q / 16)));
    }

    /** What stays: lightning that crawls over the cat, black tongues with a violet rim, and now and then a bolt that finds the ground. */
    static void aura(MagicMesh m, float t, float on, boolean own) {
        if (on <= 0) return;
        if (own) {                                                                              // through your own eyes: two thin bolts at the edges of the view, and what is below the chest
            for (int s = -1; s <= 1; s += 2) { for (int k = 0; k < 10; k++) { float f = k / 9f; X[k] = s * (1.20f + 0.15f * f); Y[k] = 0.60f + 0.75f * f; Z[k] = 0.95f + 0.10f * f; } crook(10, 0.13f, 0.06f, 280 + s, t, false); bolt(m, 10, 0.030f, 0, 1, on, t, LILAC); }
        } else m.halo(0, 1.05f, 0, 0.7f, 1.7f, alpha(VIOLET, 0.34f * on));
        m.sign(SOFT, true, 0, 0.05f, 0, 0, 1, 0, 1.5f, 0, alpha(VIOLET, 0.40f * on));
        for (int i = 0, n = m.some(30, 10); i < n; i++) {                                         // black fire that licks up along the body, thin and quick, violet only at its rim
            float life = t * (0.075f + 0.03f * rnd(i, 90)) + rnd(i, 91), f = frac(life), a = i * 2.4f + (int) life * 1.9f, h = rnd(i + (int) life * 31, 92), r = 0.30f + 0.10f * h + 0.05f * f, y = 0.02f + 1.25f * h + 0.45f * f, s = on * smooth(f * 4) * (1 - f * f), w = 0.135f + 0.08f * rnd(i, 93), tall = 0.50f + 0.45f * rnd(i, 89); if (own && y + tall > 1.05f) continue;
            for (int pass = 0; pass < 2; pass++) { for (int k = 0; k <= 5; k++) { float g = k / 5f, b = a + 0.5f * g * sin(t * 0.45f + i * 1.7f - g * 3), q = r * (1 + 0.5f * sin(PI * g) - 0.35f * g); m.point(cos(b) * q * 1.15f, y + tall * g, sin(b) * q * 0.9f, w * (pass == 0 ? 1.0f : 1.5f) * (0.55f + 0.45f * sin(PI * Math.min(1, g * 1.4f + 0.2f))), pass == 0 ? alpha(0xFF120722, 0.92f * s * smooth(g * 5 + 0.3f)) : alpha(blend(VIOLET, LILAC, g * 0.6f), 0.74f * s * smooth(g * 5 + 0.1f))); } m.ribbon(LICK, pass == 1, -1, 0); }
        }
        if (!own) for (int i = 0, n = m.some(5, 3); i < n; i++) {                                                 // it winds round the body
            float way = i % 2 == 0 ? 1 : -1, b = t / 7 + rnd(i, 94), a0 = TAU * rnd((int) b + i * 9, 95), y0 = 0.05f + 0.55f * rnd((int) b + i * 9, 96), p = frac(b);
            for (int k = 0; k < 20; k++) { float f = k / 19f, a = a0 + way * 3.6f * f, w = 0.44f + 0.12f * sin(PI * f); X[k] = cos(a) * w; Y[k] = y0 + 1.35f * f; Z[k] = sin(a) * w * 0.85f; }
            crook(20, 0.15f, 0.07f, 300 + i * 7, t, false); bolt(m, 20, 0.062f, clamp(p * 1.6f - 0.6f), clamp(p * 2.2f), on, t, i % 2 == 0 ? HOT : LILAC);
        }
        for (int i = 0; i < 2; i++) {                                                           // now and then a crackle jumps to the ground, forks, and is gone
            int beat = (int) (t / 5 + i * 0.5f) * 3 + i; float p = frac(t / 5 + i * 0.5f), a = TAU * rnd(beat, 96), d = 0.75f + 0.55f * rnd(beat, 97), y = 0.45f + 0.8f * rnd(beat, 99), on2 = on * (1 - p * p);
            for (int k = 0; k < 16; k++) { float f = k / 15f; X[k] = cos(a) * mix(0.34f, d, f); Y[k] = mix(y, 0.06f, f) + 0.16f * sin(PI * f); Z[k] = sin(a) * mix(0.28f, d, f); }
            crook(16, 0.30f, 0.16f, 340 + beat % 50, t, true); bolt(m, 16, 0.075f, p * 0.5f, clamp(0.4f + p * 3), on2, t, i == 0 ? HOT : LILAC);
            float bx = X[8], by = Y[8], bz = Z[8]; for (int k = 0; k < 8; k++) { float f = k / 7f; X[k] = bx + cos(a + 1.1f) * 0.5f * f; Y[k] = by - 0.30f * f; Z[k] = bz + sin(a + 1.1f) * 0.5f * f; }
            crook(8, 0.18f, 0.10f, 390 + beat % 50, t, false); bolt(m, 8, 0.045f, 0, clamp(p * 4), on2, t, LILAC); m.light(cos(a) * d, 0.08f, sin(a) * d, 0.24f, LILAC, 0.7f * on2 * clamp(p * 9 - 1.8f));
        }
    }
}
