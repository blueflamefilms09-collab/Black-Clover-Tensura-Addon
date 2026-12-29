package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** The First Fire: chest and throat light up, embers are drawn into the open jaws, a dragon's eye opens before them, and a cone of rolling fire comes out: white-gold at the teeth, violet-black at its skirts. */
final class FirstFire {
    private static final int WHITE = 0xFFFFF2C8, GOLD = 0xFFFFC040, ORANGE = 0xFFFF7A1C, RED = 0xFFE0301E, CRIMSON = 0xFFA01440, VIOLET = 0xFF7A34E8, PLUM = 0xFF4A1478, NIGHT = 0xFF1C0A30;
    /** Released, last breath out, how far it reaches. */
    private static final float GO = 26, STOP = 57, REACH = 11.6f;

    private FirstFire() {}

    static void draw(MagicMesh m, float t) {
        float g = up(t) * 0.01745f, my = 1.53f + 0.74f * sin(g), mz = 0.74f * cos(g);
        // see-through pictures are drawn one texture after the other, in the order they first come up: dark haze, torn flame, billows; light comes last
        ground(m, t);
        skirts(m, t, my, mz);
        collars(m, t, my, mz);
        tongues(m, t, my, mz, false);
        cones(m, t, my, mz);
        billows(m, t, my, mz);
        tongues(m, t, my, mz, true);
        gather(m, t, my, mz);
        eye(m, t, my);
        rings(m, t, my, mz);
        jaws(m, t, my, mz);
        cinders(m, t, my, mz);
    }

    /** How far the head is thrown up, in degrees; the same as "head" in the pose. */
    private static float up(float t) { return 17 * smooth((t - 2) / 17) * (1 - smooth((t - 24.5f) / 2.5f)) - 5 * smooth((t - 25) / 2.5f) * (1 - smooth((t - 57) / 12)); }

    /** Half the width of the breath at a distance from the teeth. */
    private static float wide(float s) { return 0.13f + 0.105f * s + 0.0075f * s * s; }
    /** The breath sways a little; what left earlier keeps its old direction. */
    private static float sway(float born) { return 0.035f * sin((born - GO) * 0.33f); }
    private static float line(float my, float s) { return my - 0.03f * s; }
    private static float gone(float age) { float x = 1 - clamp(age); return 1 - x * x * (float) Math.sqrt(x); }

    private static int three(int a, int b, int c, float k) { return k < 0.5f ? blend(a, b, k * 2) : blend(b, c, k * 2 - 1); }

    private static void gather(MagicMesh m, float t, float my, float mz) {
        float on = span(t, 2, 16, 24, 28), in = clamp((t - 2) / 23);
        if (on <= 0) return;
        float beat = 0.8f + 0.2f * sin(t * (0.5f + in * 0.5f));
        m.sprite(SOFT, true, 0, 1.05f, 0.45f, 0.75f, 0, alpha(ORANGE, 0.6f * on * beat));                                         // the furnace in the chest
        float rise = smooth((t - 10) / 11);
        m.sprite(SOFT, true, 0, mix(1.05f, my, rise), mix(0.45f, mz - 0.1f, rise), 0.42f, 0, alpha(GOLD, 0.9f * on));              // and its light going up the throat
        for (int i = 0; i < 7; i++) {                                                                                              // long threads of fire drawn in, winding
            float a = i * 0.8976f + 0.4f, k = clamp((t - 3 - i * 0.7f) / 17), show = span(t, 3 + i * 0.7f, 9 + i * 0.7f, 21, 26);
            if (show <= 0) continue;
            for (int q = 0; q <= 9; q++) {
                float f = q / 9f, w = a + (1 - f) * 2.6f + t * 0.07f, r = (1 - f) * (1.9f + 0.7f * rnd(i, 1)) * (1.25f - 0.45f * k);
                m.point(cos(w) * r, my + sin(w) * r * 0.8f + 0.15f * (1 - f), mz + 0.05f + (1 - f) * (1.7f + 0.8f * rnd(i, 2)), 0.02f + 0.16f * sin(f * 3.1416f) * (1 - 0.4f * f), alpha(three(VIOLET, ORANGE, GOLD, f), show * clamp(f * 5) * 0.72f));
            }
            m.ribbon(FLAME, true, 1.6f, -t * 0.09f + i * 0.31f);
        }
        for (int i = 0, n = m.some(46, 16); i < n; i++) {                                                                          // embers, faster the nearer they come
            float k = frac(rnd(i, 3) + t * (0.035f + 0.02f * rnd(i, 4))), f = 1 - k * k, a = rnd(i, 5) * 6.283f + k * 2.4f, r = (1.1f + 1.9f * rnd(i, 6)) * f, z = mz + f * (0.3f + 2.6f * rnd(i, 7)), x = cos(a) * r, y = Math.max(0.06f, my + sin(a) * r * 0.9f);
            m.streak(SPARK, true, x, y, z, -x * 0.22f * (0.4f + k), (my - y) * 0.22f * (0.4f + k), (mz - z) * 0.22f * (0.4f + k), 0.07f + 0.05f * rnd(i, 8), alpha(ORANGE, on * smooth(k * 5)), alpha(i % 4 == 0 ? VIOLET : GOLD, on * smooth(k * 5)));
        }
    }

    /** The eye: a sign that opens like a lid, looks, and is burnt through by the breath. */
    private static void eye(MagicMesh m, float t, float my) {
        float open = ease((t - 9) / 9), burst = clamp((t - GO) / 9), on = 1 - smooth(burst);
        if (open <= 0 || on <= 0) return;
        float blink = open * (1 - 0.55f * span(t, 21, 22.5f, 23, 25)), h = 1.05f * (1 + 0.55f * ease(burst)), y = 1.55f, z = 1.75f + 0.5f * burst;
        m.sprite(SOFT, true, 0, y, z, 1.1f * h * open, 0, alpha(VIOLET, 0.35f * on * open));
        m.point(0, y + h * blink, z, h, alpha(GOLD, 0.82f * on)); m.point(0, y - h * blink, z, h, alpha(ORANGE, 0.82f * on));
        m.blade(SIGIL_DRAGON, true, 1, 0, 1, 0, 0);
        m.sprite(SPARK, true, 0, y, z, 0.5f * open * on, 0, alpha(WHITE, 0.6f * on * open));
        m.sigil(SIGIL_DRAGON, 0, y, z + 0.7f, 0, 0, 1, 0.66f * h, -t * 0.06f, 0.12f, clamp((t - 9) / 9), burst, alpha(VIOLET, 0.95f), alpha(ORANGE, 0.8f));
    }

    /** The streaming heart of it: three turned cones, the burning picture racing outward. */
    private static void cones(MagicMesh m, float t, float my, float mz) {
        float far = REACH * gone((t - GO) / 15), near = REACH * smooth((t - STOP) / 13);
        if (t <= GO || near >= far - 0.4f) return;
        float x = sway(t - 3), left = 1 - smooth((t - STOP - 1) / 10), kick = 1 + 0.5f * (1 - clamp((t - GO) / 6));
        for (int k = 0; k < 4; k++) {
            float reach = k == 0 ? 0.9f : k == 1 ? 0.8f : k == 2 ? 0.72f : 0.5f, thick = (k == 0 ? 0.95f : k == 1 ? 0.75f : k == 2 ? 0.5f : 0.24f) * kick, end = mix(near, far, reach);
            for (int i = 0; i <= 10; i++) {
                float f = i / 10f, s = mix(near, end, f), r = wide(s) * thick * (1 + 0.16f * sin(s * 1.9f - t * 1.1f + k)) * (f > 0.95f ? 0.6f : 1), l = left * (f < 0.05f && near > 0.1f ? 0 : 1) * (1 - 0.6f * smooth((f - 0.55f) / 0.45f));
                m.ring(s, r, alpha(k == 0 ? three(ORANGE, CRIMSON, PLUM, f) : k == 1 ? three(GOLD, ORANGE, RED, f) : k == 2 ? three(WHITE, GOLD, ORANGE, f) : three(WHITE, WHITE, GOLD, f), l * (k == 0 ? 0.7f : k == 1 ? 0.74f : k == 2 ? 0.5f : 0.75f)));
            }
            m.turned(k == 3 ? STREAK : FLAME, k > 1, 0, my, mz, x, -0.03f, 1, 14, k == 3 ? 1 : 2, k == 3 ? 1.5f : 2.2f, -t * (0.1f + 0.035f * k), t * (k % 2 == 0 ? 0.012f : -0.015f), 0.6f, k > 1 ? CORE : EVEN);
        }
    }

    /** Violet-black smoke round and behind the fire; it is drawn first, so it only shows as a dark edge. */
    private static void skirts(MagicMesh m, float t, float my, float mz) {
        for (int i = 0, n = m.some(120, 40); i < n; i++) {
            float born = GO + (STOP - GO) * (i + rnd(i, 31)) / n, age = (t - born) / (17 + 5 * rnd(i, 32));
            if (age <= 0 || age >= 1) continue;
            float s = REACH * (0.78f + 0.22f * rnd(i, 33)) * gone(age * 0.85f), a = rnd(i, 34) * 6.283f + age, r = wide(s) * (0.75f + 0.45f * rnd(i, 35)), lift = age * age * 1.7f, half = (0.16f + 0.1f * s) * (0.7f + 0.5f * rnd(i, 36)) * (1 - smooth((age - 0.55f) / 0.45f) * 0.85f);
            m.sprite(SOFT, false, sway(born) * s + cos(a) * r, Math.max(0.2f * half, line(my, s) + sin(a) * r + lift), mz + s, half * 1.9f, 0, alpha(three(CRIMSON, PLUM, NIGHT, age * 1.8f), 0.6f * smooth(age * 6) * (1 - age * age)));
        }
    }

    /** Rolling billows of fire. Each leaves the teeth small, white and fast, swells, slows, cools and curls up; its edge is always darker than its heart, so every cloud can be read. */
    private static void billows(MagicMesh m, float t, float my, float mz) {
        for (int i = 0, n = m.some(220, 70); i < n; i++) {
            float born = GO + (STOP - GO) * (i + rnd(i, 81)) / n, age = (t - born) / (14 + 8 * rnd(i, 82));
            if (age <= 0 || age >= 1) continue;
            float far = rnd(i, 83), s = REACH * (0.72f + 0.3f * far) * gone(age * 0.9f), a = rnd(i, 84) * 6.283f + age * 1.4f, deep = (float) Math.sqrt(rnd(i, 85)), r = wide(s) * 0.92f * deep, curl = Math.max(0, age - 0.42f);
            float half = (0.1f + 0.092f * s) * (0.72f + 0.95f * rnd(i, 86) * rnd(i, 87)) * (1 - 0.3f * smooth((age - 0.7f) / 0.3f)), c = cos(a), d = sin(a);
            float x = sway(born) * s + c * r * (1 + curl), y = line(my, s) + d * r + curl * curl * 3.6f, z = mz + s - curl * curl * 1.5f * (d > 0 ? 1 : -0.3f), low = 0.45f * half, cold = clamp(age * 0.52f + 0.2f * deep * deep - 0.06f + (d > 0.3f ? 0.12f * age : 0)), turn = a * 3 + t * (i % 2 == 0 ? 0.09f : -0.08f), in = half * 0.24f;
            if (y < low) { x += (x < 0 ? -1 : 1) * (low - y) * 1.1f; y = low; }
            float on = smooth(age * 14) * (1 - 0.58f * smooth((age - 0.45f) / 0.55f));
            m.sprite(SMOKE, false, x, y, z, half * 1.12f, turn, alpha(heat(cold + 0.3f), 0.92f * on));
            m.sprite(SMOKE, false, x - c * in, y - d * in + in * 0.3f, z, half * 0.84f, turn + 1.3f, alpha(heat(cold + 0.16f), on * 0.97f));
            if (cold < 0.8f) m.sprite(SMOKE, false, x - c * in * 1.8f, y - d * in * 1.8f + in * 0.5f, z, half * 0.5f, turn + 2.9f, alpha(heat(cold - 0.07f), on * 0.8f));
        }
    }

    /** The colours of a cooling flame: 0 white-gold .. 1 violet-black. */
    private static int heat(float k) {
        k = clamp(k) * 6;
        return k < 1 ? blend(WHITE, GOLD, k) : k < 2 ? blend(GOLD, ORANGE, k - 1) : k < 3 ? blend(ORANGE, RED, k - 2) : k < 4 ? blend(RED, CRIMSON, k - 3) : k < 5 ? blend(CRIMSON, PLUM, k - 4) : blend(PLUM, NIGHT, k - 5);
    }

    /** Collars of torn flame that ride down the stream, open like bells and roll back over themselves. */
    private static void collars(MagicMesh m, float t, float my, float mz) {
        for (int i = 0; i < 12; i++) {
            float born = GO + 0.3f + i * 2.75f, age = (t - born) / 17;
            if (age <= 0 || age >= 1) continue;
            float s = REACH * 0.95f * gone(age * 0.85f), w = wide(s) * (1 + 0.12f * sin(i * 2.3f)), l = 0.35f + 0.13f * s, on = smooth(age * 8) * (1 - smooth((age - 0.5f) / 0.5f)), roll = smooth(age * 1.4f);
            m.ring(-l * 1.6f, w * 0.7f, alpha(heat(age * 0.6f + 0.3f), 0.2f * on));
            m.ring(-l * 0.3f, w * 1.02f, alpha(heat(age * 0.6f + 0.4f), 0.75f * on));
            m.ring(l * (0.5f - 0.8f * roll), w * 1.25f, alpha(heat(age * 0.5f + 0.56f), 0.6f * on));
            m.ring(l * (0.9f - 2.2f * roll), w * (1.5f + 0.15f * roll), alpha(i % 2 == 0 ? VIOLET : CRIMSON, 0.06f * on));
            m.turned(FLAME, false, sway(born) * s, Math.max(line(my, s), w * 0.62f), mz + s, sway(born), -0.03f, 1, 16, 3, 0.9f, -t * 0.05f + i * 0.37f, i * 0.21f + t * (i % 2 == 0 ? 0.012f : -0.012f), 0.15f, EVEN);
        }
    }

    /** Licking tongues of torn flame: they lie along the stream near the teeth, stand off it and curl over at the far end. The deep ones are drawn behind the billows, the bright ones over them. */
    private static void tongues(MagicMesh m, float t, float my, float mz, boolean light) {
        for (int i = light ? 1 : 0, n = m.some(230, 70); i < n; i += 2) {
            float born = GO + (STOP - GO) * (i + rnd(i, 41)) / n, age = (t - born) / (13 + 7 * rnd(i, 42));
            if (age <= 0 || age >= 1) continue;
            float s = REACH * (0.72f + 0.31f * rnd(i, 43)) * gone(age * 0.85f), a = rnd(i, 44) * 6.283f + age * 1.1f, w = wide(s) * (light ? 0.15f + 0.75f * rnd(i, 45) : 0.65f + 0.35f * rnd(i, 45)), c = cos(a), d = sin(a), curl = 0.75f * smooth((age - 0.25f) / 0.65f);
            float l = (0.5f + 0.13f * s) * (0.7f + 0.6f * rnd(i, 46)), wind = (rnd(i, 47) - 0.5f) * 1.4f, x = sway(born) * s, y = line(my, s), z = mz + s, on = smooth(age * 9) * (1 - smooth((age - 0.55f) / 0.45f)), k = age * 0.36f;
            for (int q = 0; q <= 6; q++) {
                float f = q / 6f, g = f * f, o = w + l * (0.16f + 0.42f * curl) * f, e = wind * l * g * (0.3f + 0.6f * curl) + 0.07f * l * sin(t * 0.5f + i + f * 5) * f;
                m.point(x + c * o - d * e, Math.max(0.05f, y + d * o + c * e + g * curl * l * 0.4f), z + l * (f * (1.15f - 0.3f * curl) - 0.75f * g * curl - 0.35f), (0.05f + l * 0.26f) * (0.7f + 0.8f * f - 1.44f * g),
                    alpha(light ? three(heat(k + 0.04f), heat(k + 0.24f), heat(k + 0.46f), f) : three(heat(k + 0.26f), heat(k + 0.42f), i % 6 == 0 ? VIOLET : heat(k + 0.62f), f), on * (q == 0 ? 0.25f : light ? 0.78f - 0.5f * f : 0.98f - 0.53f * f)));
            }
            m.ribbon(FLAME, light, 0.6f, -t * 0.07f + i * 0.37f);
        }
    }

    /** Heat rings: smooth hoops of light that race along the breath. */
    private static void rings(MagicMesh m, float t, float my, float mz) {
        for (int k = 0; k < 5; k++) {
            float at = GO + 0.5f + k * 6.5f, e = (t - at) / 9, s = 0.7f + 5.2f * ease(e * 0.8f), r = wide(s) * (1.15f + 0.3f * e) + 0.12f;
            if (e <= 0 || e >= 1) continue;
            for (int q = 0; q <= 28; q++) { float a = q * 0.2244f; m.point(sway(at) * s + cos(a) * r, Math.max(0.05f, line(my, s) + sin(a) * r), mz + s, 0.07f, alpha(k % 2 == 0 ? GOLD : VIOLET, (0.75f + 0.2f * sin(a * 3 + t)) * (1 - e))); }
            m.ribbon(RIBBON, true, 4, t * 0.05f);
        }
        float e = (t - GO) / 13;
        if (e > 0 && e < 1) m.wave(0, 0.1f, 0.3f, 0, 1, 0, 3.4f, e, ORANGE);                                                       // the kick it stands against
    }

    private static void jaws(MagicMesh m, float t, float my, float mz) {
        float on = span(t, 19, 26, STOP - 1, STOP + 6);
        if (on <= 0) return;
        float f = 1 - clamp((t - GO + 1) / 7), beat = 1 + 0.12f * sin(t * 2.3f);
        m.sprite(SOFT, true, 0, my, mz + 0.05f, 0.62f * beat, 0, alpha(GOLD, 0.75f * on));
        m.sprite(SPARK, true, 0, my, mz + 0.12f, (0.45f + (t > GO - 1 ? 1.1f * f : 0)) * beat, 0.1f, alpha(WHITE, on));
    }

    /** What it does to the ground: a glowing, scorched lane, veins of fire, and low flames that stand on after the breath has gone. */
    private static void ground(MagicMesh m, float t) {
        float run = gone((t - GO - 2) / 15), left = 1 - smooth((t - 62) / 18);
        if (t <= GO + 2 || left <= 0) return;
        for (int i = 0; i < 6; i++) {
            float z = 4.2f + 1.75f * i, e = smooth((run * REACH - z + 2.2f) / 1.5f);
            m.sign(SOFT, false, 0.3f * sin(i * 2.4f), 0.02f + 0.004f * i, z, 0, 1, 0, 1.6f + 0.42f * i, i * 1.3f, alpha(NIGHT, 0.8f * e * left));
        }
        m.point(0, 0.05f, 2, 0.7f, alpha(ORANGE, 0)); m.point(0, 0.05f, 2 + 4 * run, 1.9f, alpha(ORANGE, 0.55f * left)); m.point(0, 0.05f, 3 + REACH * 0.85f * run, 3f, alpha(RED, 0.5f * left)); m.point(0, 0.05f, 3 + REACH * run, 2.2f, alpha(RED, 0));
        m.blade(SOFT, true, 0, 0.5f, 1, 0, 0);
        for (int i = 0; i < 3; i++) m.sign(CRACK, true, 0.4f * sin(i * 2f), 0.06f, 5.4f + 2.7f * i, 0, 1, 0, (1.3f + 0.45f * i) * smooth(run * 4 - 1.5f - i * 0.6f), i * 1.1f, alpha(i == 1 ? GOLD : ORANGE, left));
        for (int i = 0, n = m.some(64, 20); i < n; i++) {                                                                          // low flames that burn on
            float z = 3.8f + 9.4f * rnd(i, 51), x = (rnd(i, 52) + rnd(i, 55) - 1) * (0.6f + z * 0.2f), e = smooth((run * REACH - z + 1) / 2) * (1 - smooth((t - 59 - 13 * rnd(i, 53)) / 9)), h = (0.5f + 0.9f * rnd(i, 54) * rnd(i, 56)) * e * (0.9f + 0.15f * sin(t * 0.6f + i * 2));
            if (h < 0.06f) continue;
            for (int q = 0; q <= 4; q++) { float f = q / 4f, b = 0.22f * f * sin(t * 0.33f + i * 1.7f - f * 2.6f); m.point(x + b * h, h * f * 1.25f - 0.02f, z + b * 0.6f, (0.16f + 0.24f * h) * (0.8f + 0.5f * f - 1.27f * f * f), alpha(three(GOLD, ORANGE, i % 6 == 0 ? VIOLET : CRIMSON, f), (q == 0 ? 0.3f : 0.9f - 0.65f * f) * (0.4f + 0.6f * e))); }
            m.ribbon(FLAME, i % 3 != 0, 0.55f, t * 0.05f + i * 0.37f);
        }
    }

    /** Sparks torn along, the violet stars of the first night at its edge, and the cinders that rise at the end. */
    private static void cinders(MagicMesh m, float t, float my, float mz) {
        for (int i = 0, n = m.some(100, 40); i < n; i++) {
            float born = GO + (STOP - GO) * (i + rnd(i, 61)) / n, age = (t - born) / (18 + 8 * rnd(i, 62));
            if (age <= 0 || age >= 1) continue;
            float s = REACH * (0.7f + 0.45f * rnd(i, 63)) * gone(age), a = rnd(i, 64) * 6.283f, r = wide(s) * (0.8f + 0.75f * rnd(i, 65)), fast = (1 - age) * (1 - age), y = Math.max(0.06f, line(my, s) + sin(a) * r + age * age * 2.6f), x = cos(a) * r + 0.25f * sin(t * 0.2f + i) * age;
            if (i % 3 == 0) m.sprite(SPARK, true, x, y, mz + s, (0.13f + 0.16f * rnd(i, 66)) * (0.6f + 0.4f * sin(t * 1.1f + i * 2)), 0, alpha(i % 2 == 0 ? 0xFFB48CFF : WHITE, 1 - age * age));
            else m.streak(SPARK, true, x, y, mz + s, cos(a) * 0.1f, sin(a) * 0.1f + 0.12f, 0.12f + 0.9f * fast, 0.06f + 0.06f * rnd(i, 67), alpha(RED, 1 - age), alpha(GOLD, 1 - age * age));
        }
        for (int i = 0; i < 16; i++) {                                                                                             // the last thin smoke
            float age = (t - 56 - 7 * rnd(i, 78)) / 17, z = 5 + 7.5f * rnd(i, 77);
            if (age > 0 && age < 1) m.sprite(SOFT, false, (rnd(i, 79) - 0.5f) * z * 0.34f + 0.3f * sin(age * 4 + i), 0.5f + 3.2f * age * (0.7f + 0.5f * rnd(i, 80)), mz + z, 0.7f + 1.1f * age, 0, alpha(0xFF3A2450, 0.5f * sin(3.1416f * age)));
        }
        for (int i = 0, n = m.some(60, 20); i < n; i++) {
            float age = (t - 52 - 13 * rnd(i, 71)) / (14 + 4 * rnd(i, 72));
            if (age <= 0 || age >= 1) continue;
            float z = 4 + 9 * rnd(i, 73), x = (rnd(i, 74) * 2 - 1) * (0.5f + z * 0.16f) + 0.3f * sin(t * 0.17f + i * 2), y = 0.1f + (2.2f + 2.4f * rnd(i, 75)) * age;
            m.sprite(SPARK, true, x, y, z, (0.13f + 0.13f * rnd(i, 76)) * (1 - 0.6f * age), i, alpha(i % 5 == 0 ? VIOLET : i % 2 == 0 ? GOLD : ORANGE, (1 - age * age) * (0.7f + 0.3f * sin(t * 0.9f + i))));
        }
    }
}
