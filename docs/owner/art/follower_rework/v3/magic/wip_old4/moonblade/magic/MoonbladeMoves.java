package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Attacks of moonblade (docs/owner/art/follower_rework/new_effects_4.md, section moonblade). The things are Blender models ({@link MoonbladeModels}), the milk-soft light, the script and the brush strokes are the follower's own drawings (magic_sign_moonblade). Render thread only. */
final class MoonbladeMoves {
    private MoonbladeMoves() {}
    static final java.util.Set<String> MOVES = java.util.Set.of("crescent_rend", "waxing_flourish", "waning_flurry", "full_moon_reverie");
    static boolean draw(String move, MagicMesh m, float t) {
        switch (move) {
            case "crescent_rend" -> rend(m, t);
            case "waxing_flourish" -> flourish(m, t);
            case "waning_flurry" -> flurry(m, t);
            case "full_moon_reverie" -> reverie(m, t);
            default -> { return false; }
        }
        return true;
    }
    private static final float TAU = 6.2832f, PI = 3.1416f;
    /** Night and violet light, silver; amber and the gold of the full moon. */
    private static final int NIGHT = 0xFF1C1040, DEEP = 0xFF43289A, VIOLET = 0xFF8B62EA, LILAC = 0xFFC9B4FF, SILVER = 0xFFF1ECFF, AMBER = 0xFFA85A10, GOLD = 0xFFF2AE2C, HONEY = 0xFFFFD766, CREAM = 0xFFFFF2C0, SILK = 0xFFFFE9A6, PALE = 0xFFFFFCEB;

    // ------------------------------------------------------------------ how a thing stands
    private static float ux, uy, uz, sx, sy, sz;
    /** Turned round the upright axis, then tipped to its own front, then to its own side (radians). */
    private static void turn(float yaw, float pitch, float roll) {
        float cy = cos(yaw), y = sin(yaw), cp = cos(pitch), p = sin(pitch), cr = cos(roll), r = sin(roll), vx = y * p, vz = cy * p;
        ux = vx * cr + cy * r; uy = cp * cr; uz = vz * cr - y * r; sx = cy * cr - vx * r; sy = -cp * r; sz = -y * cr - vz * r;
    }
    private static void put(MagicMesh m, Props.Model d, float x, float y, float z, float scale) { part(m, d, x, y, z, scale, -99, 99, 0, 0, 0); }
    private static void part(MagicMesh m, Props.Model d, float x, float y, float z, float scale, float from, float to, float hot, int light, float gone) { if (scale > 0.01f && gone < 1) Props.thing(m, KIT_MOONBLADE, d, x, y, z, ux, uy, uz, sx, sy, sz, scale, from, to, 1, hot, light, gone); }
    /** Up with a small swing past the place, then still. */
    private static float jump(float x) { x = clamp(x); return 1 - (1 - x) * (1 - x) * (1 - 2.2f * x); }
    private static float at(float[] f, float t, int k) { int last = f.length / 6 - 1, i = Math.max(0, Math.min(last, (int) t)), j = Math.min(last, i + 1); return mix(f[i * 6 + k], f[j * 6 + k], clamp(t - i)); }

    private static float fold(float v) { v = Math.abs(v) % 2; return v > 1 ? 2 - v : v; }
    // ------------------------------------------------------------------ his light
    private static final float[] see = new float[10], P = new float[25 * 6];
    /** A band through the places in {@link #P} (n rows of middle x y z and half its width x y z): a dark body, the soft light on it. {@code u0} and {@code du} place the picture along it, {@code v} 0..0.25 milk, 0.25..0.375 script, 0.375..0.5 one stroke. {@code ends} how much it thins out at both ends. */
    private static void band(MagicMesh m, int n, float u0, float du, float v0, float v1, int rim, int body, int core, float on, float ends) {
        if (on <= 0.02f || n < 2) return;
        for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i < n; i++) {
                float f = i / (n - 1f), a = on * (ends <= 0 ? 1 : clamp(Math.min(f, 1 - f) / ends)), w = pass == 0 ? 1.10f : 0.78f; int o = i * 6;
                for (int j = -1; j < 2; j++) m.node(P[o] + P[o + 3] * j * w, P[o + 1] + P[o + 4] * j * w, P[o + 2] + P[o + 5] * j * w, u0 + du * f, mix(v0, v1, 0.5f + 0.5f * j), pass == 0 ? alpha(j == 0 ? body : rim, a) : alpha(j == 0 ? core : body, a * (j == 0 ? 0.95f : 0.55f)));
            }
            m.net(SIGN_MOONBLADE, false, 3);
        }
    }
    private static void row(int i, float x, float y, float z, float ax, float ay, float az) { int o = i * 6; P[o] = x; P[o + 1] = y; P[o + 2] = z; P[o + 3] = ax; P[o + 4] = ay; P[o + 5] = az; }
    /** The cloth of light a blade draws after it: from its middle to beyond its point, over the last {@code back} ticks. */
    private static void cloth(MagicMesh m, float[] way, float t, float from, float back, float in, float over, int rim, int body, int core, float on) {
        float a = Math.max(from, t - back); if (t - a < 0.3f) return; int n = 14;
        for (int i = 0; i < n; i++) { float q = mix(t, a, i / (n - 1f)), gx = at(way, q, 0), gy = at(way, q, 1), gz = at(way, q, 2), x = at(way, q, 3) - gx, y = at(way, q, 4) - gy, z = at(way, q, 5) - gz, w = (over - in) * 0.5f * (1 - 0.45f * i / n), c = (over + in) * 0.5f, sink = 0.012f * (t - q) * (t - q); row(i, gx + x * c, Math.max(0.1f, gy + y * c - sink), gz + z * c, x * w, y * w, z * w); }
        band(m, n, t * 0.04f, 0.9f, 0.01f, 0.24f, rim, body, core, on, 0.12f);
    }
    /** A picture of the lower half that faces you: 0 the curl of milk; the four blows: 1 the bow of the moon, 2 flying grains, 3 a splash of rice dough, 4 the rings of a tone. */
    private static void mark(MagicMesh m, int cell, float x, float y, float z, float r, float turn, int c) {
        if (r < 0.03f || (c >>> 24) < 6) return;
        m.facing(x, y, z, see); float near = clamp((see[9] / r - 1.1f) / 2); if (near <= 0) return; if (near < 1) c = alpha(c, near);
        float cs = cos(turn) * r, s = sin(turn) * r;
        for (int k = 0; k < 4; k++) { float a = k % 2 == 0 ? -1 : 1, b = k < 2 ? -1 : 1, p = a * cs - b * s, q = a * s + b * cs; m.node(x + see[3] * p + see[6] * q, y + see[7] * q, z + see[5] * p + see[8] * q, cell == 0 ? 0.25f + 0.246f * a : 0.625f + 0.25f * ((cell - 1) % 2) + 0.121f * a, cell == 0 ? 0.75f - 0.246f * b : 0.625f + 0.25f * ((cell - 1) / 2) - 0.121f * b, c); }
        m.net(SIGN_MOONBLADE, false, 2);
    }
    /** A curl of thick light: dark behind, bright on it. */
    private static void curl(MagicMesh m, int k, float t, float x, float y, float z, float r, float on, boolean gold) {
        if (on <= 0.03f) return; float g = (k % 2 == 0 ? 1 : -1) * t * 0.07f + k * 1.7f;
        mark(m, 0, x, y - 0.06f * r, z, r * 1.12f, g, alpha(gold ? AMBER : DEEP, 0.9f * on)); mark(m, 0, x, y + 0.05f * r, z, r * 0.92f, g + 0.25f, alpha(gold ? HONEY : LILAC, 0.92f * on));
    }
    private static final int BOW = 1, GRAIN = 2, DOUGH = 3, TONE = 4;
    /** The blow of an attack, each with its own picture ({@code kind}): dark behind, bright on it, a short flash. {@code e} 0..1. */
    private static void burst(MagicMesh m, int kind, int k, float x, float y, float z, float r, float e, boolean gold) {
        if (e <= 0 || e >= 1) return; float o = ease(e * 1.5f), on = clamp((1 - e) * 1.9f), g = k * 1.3f; int dark = gold ? AMBER : NIGHT, body = gold ? HONEY : LILAC, light = gold ? CREAM : SILVER;
        switch (kind) {
            case BOW -> { float a = 0.5f + g + 1.5f * o, b = 3.4f + g - 1.2f * o, w = r * (0.55f + 0.65f * o); mark(m, BOW, x, y, z, w * 1.12f, a, alpha(dark, 0.95f * on)); mark(m, BOW, x, y, z, w, a + 0.10f, alpha(light, on)); mark(m, BOW, x, y, z, w * 0.72f, b, alpha(dark, 0.9f * on)); mark(m, BOW, x, y, z, w * 0.64f, b - 0.1f, alpha(body, on)); }                          // two bows of the moon that cut across each other
            case GRAIN -> { mark(m, GRAIN, x, y - 0.5f * e * e, z, r * (0.45f + 0.85f * o), g + 0.5f * e, alpha(dark, on)); mark(m, GRAIN, x, y - 0.4f * e * e, z, r * (0.42f + 0.80f * o), g + 0.5f * e + 0.05f, alpha(body, on)); mark(m, GRAIN, x, y, z, r * (0.22f + 0.45f * o), g - 0.6f * e, alpha(light, on)); }
            case DOUGH -> { float w = r * (0.35f + 0.70f * o); mark(m, DOUGH, x, y, z, w * 1.13f, g, alpha(dark, 0.95f * on)); mark(m, DOUGH, x, y, z, w, g, alpha(body, on)); mark(m, DOUGH, x, y + 0.05f * r, z, w * 0.70f, g + 0.35f, alpha(light, on)); }
            default -> { mark(m, TONE, x, y, z, r * (0.20f + 1.05f * o), g, alpha(dark, 0.8f * on)); mark(m, TONE, x, y, z, r * (0.18f + 1.0f * o), g, alpha(body, on)); mark(m, TONE, x, y, z, r * (0.10f + 0.60f * smooth(e * 1.3f)), -g, alpha(light, on)); }
        }
        m.sprite(SOFT, true, x, y, z, r * 0.9f, 0, alpha(gold ? GOLD : VIOLET, 0.6f * (1 - e) * (1 - e)));
    }
    /** Thick petals of moon-metal thrown out of a place; they turn, sink and are gone. */
    private static void chips(MagicMesh m, int salt, float x, float y, float z, float far, float up, float size, int many, float e, boolean gold) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0; i < many; i++) { float a = i * 2.4f + salt, d = far * (0.35f + 0.65f * rnd(i, salt)) * ease(e * 1.3f), h = y + up * (0.2f + 0.8f * rnd(i, salt + 1)) * 4 * e * (1 - e) - (y - 0.15f) * e * e * (0.6f + 0.4f * rnd(i, salt + 2)); turn(a + 2.5f * e, 1.2f + 5 * e * (rnd(i, salt + 3) - 0.3f), i + 4 * e); part(m, MoonbladeModels.CHIP, x + cos(a) * d, Math.max(0.12f, h), z + sin(a) * d, size * (0.7f + 0.6f * rnd(i, salt + 4)) * clamp(e * 12) * clamp((1 - e) * 3), -99, 99, gold ? 0.75f : 0, HONEY, 0); }
    }

    // ------------------------------------------------------------------ Crescent Rend
    /** Half the height of the cut air at a place 0..1 along it, and how high its middle runs there. */
    private static float slit(float f, float len, float open, float t) { return 1.02f * (float) Math.sqrt(Math.max(0, sin(PI * Math.min(1, f * (0.5f + 0.5f * smooth((t - 15) / 6)))))) * (1 + 0.10f * sin(f * 13 + 1)) * (0.12f + 0.88f * open); }
    private static float mid(float z, float t) { return 1.9f + 0.16f * sin(z * 0.75f + t * 0.10f); }
    /** Grip and point of the violet blade at every tick, worked out from the pose (tools: Tips). */
    private static final float[] REND = {/*crescent_rend*/ 0.59f, 0.84f, -0.04f, 0.62f, 0.61f, 0.93f, 0.45f, 0.77f, 0.07f, 0.35f, 0.67f, 1.06f, 0.11f, 0.76f, 0.21f, -0.18f, 0.92f, 1.16f, -0.06f, 0.82f, 0.22f, -0.45f, 1.12f, 1.10f, 0.02f, 0.77f, 0.20f, -0.30f, 0.95f, 1.12f, 0.22f, 0.68f, 0.05f, 0.08f, 0.58f, 1.04f, 0.39f, 0.69f, -0.22f, 0.48f, 0.26f, 0.68f, 0.44f, 0.79f, -0.47f, 0.69f, 0.10f, 0.21f, 0.44f, 0.87f, -0.60f, 0.72f, 0.07f, -0.08f, 0.44f, 0.88f, -0.61f, 0.72f, 0.06f, -0.11f, 0.51f, 0.79f, -0.46f, 0.82f, 0.18f, 0.27f, 0.42f, 1.17f, 0.61f, 0.40f, 2.11f, 0.97f, 0.33f, 1.64f, 0.59f, 0.44f, 2.55f, 0.18f, 0.37f, 1.68f, 0.56f, 0.50f, 2.55f, 0.08f, 0.37f, 1.69f, 0.56f, 0.51f, 2.55f, 0.06f, 0.38f, 1.68f, 0.56f, 0.51f, 2.55f, 0.08f, 0.38f, 1.67f, 0.57f, 0.51f, 2.55f, 0.11f, 0.39f, 1.64f, 0.58f, 0.51f, 2.55f, 0.17f, 0.40f, 1.61f, 0.60f, 0.51f, 2.54f, 0.24f, 0.41f, 1.58f, 0.61f, 0.50f, 2.53f, 0.31f, 0.42f, 1.55f, 0.63f, 0.50f, 2.51f, 0.38f, 0.43f, 1.52f, 0.64f, 0.50f, 2.50f, 0.44f, 0.44f, 1.49f, 0.64f, 0.50f, 2.48f, 0.49f, 0.45f, 1.47f, 0.64f, 0.50f, 2.47f, 0.52f, 0.45f, 1.47f, 0.65f, 0.50f, 2.46f, 0.54f, 0.46f, 1.45f, 0.65f, 0.50f, 2.45f, 0.57f, 0.48f, 1.40f, 0.64f, 0.50f, 2.40f, 0.66f, 0.51f, 1.34f, 0.63f, 0.50f, 2.33f, 0.78f, 0.55f, 1.26f, 0.59f, 0.53f, 2.21f, 0.91f, 0.58f, 1.18f, 0.55f, 0.56f, 2.07f, 1.02f, 0.62f, 1.12f, 0.48f, 0.61f, 1.91f, 1.09f, 0.64f, 1.07f, 0.42f, 0.65f, 1.77f, 1.13f, 0.66f, 1.04f, 0.37f, 0.68f, 1.67f, 1.15f, 0.66f, 1.03f, 0.35f, 0.69f, 1.63f, 1.15f, 0.66f, 1.02f, 0.34f, 0.69f, 1.60f, 1.16f, 0.66f, 0.99f, 0.32f, 0.69f, 1.50f, 1.18f, 0.65f, 0.95f, 0.27f, 0.68f, 1.36f, 1.19f, 0.64f, 0.91f, 0.21f, 0.66f, 1.19f, 1.18f, 0.62f, 0.88f, 0.15f, 0.65f, 1.01f, 1.14f, 0.61f, 0.85f, 0.08f, 0.64f, 0.85f, 1.08f, 0.60f, 0.84f, 0.02f, 0.63f, 0.72f, 1.01f, 0.59f, 0.84f, -0.03f, 0.62f, 0.64f, 0.95f, 0.59f, 0.84f, -0.04f, 0.62f, 0.61f, 0.93f};
    private static final float CUT = 10.6f;
    private static float glide(float t) { float e = Math.max(0, t - CUT); return 1.25f + 1.42f * e; }
    /** The violet blade is drawn slowly from the hip and the light comes after it like a cloth. One rising cut: an upright crescent of violet moon-metal, twice as tall as he, stands at the blade and glides away along the line like the keel of a boat, throwing silver to both sides. Behind it the air stays cut open: a dark furrow with silver lips that slowly closes. */
    private static void rend(MagicMesh m, float t) {
        if (t <= 0 || t >= 42) return;
        cloth(m, REND, t, 0.4f, 6.5f, 0.12f, 1.35f, NIGHT, VIOLET, SILVER, clamp(t / 1.5f) * (1 - smooth((t - 15) / 4)));
        for (int i = 0; i < 5; i++) { float q = t - 1.2f * i; if (q <= 0.5f) break; curl(m, i, t, at(REND, q, 3) + 0.2f * sin(i * 2), Math.max(0.3f, at(REND, q, 4)), at(REND, q, 5) - 0.1f * i, 0.52f - 0.05f * i, span(t, 1, 3, 9.5f, 12.5f) * (0.95f - 0.14f * i), false); }
        // the crescent
        float z = glide(t), born = clamp((t - 8.6f) / 2.4f), end = clamp((t - 19.3f) / 3.2f), keel = 0.16f * sin(t * 0.55f);
        if (born > 0 && end < 1) {
            m.hold(z); float s = (0.25f + 0.80f * jump(born)), y = 2.12f - 0.9f * (1 - smooth(born)) + 0.06f * sin(t * 0.9f); turn(0.10f * sin(t * 0.4f), 0.10f * sin(t * 0.5f + 1), -0.20f + 0.3f * (1 - born) + 0.1f * keel);
            part(m, MoonbladeModels.CRESCENT, 0, y, z, s, -99, 99, 0.7f * (1 - smooth((t - CUT) / 2.5f)) + 0.9f * end, SILVER, end);
            for (int i = 0; i < 9; i++) { float a = -1.45f + 2.9f * i / 8; float px = 0, py = y + 2.02f * s * sin(a), pz = z + s * (2.02f * cos(a) - 1.12f); row(i, px, py, pz, 0, 0.42f * s * sin(a), 0.42f * s * cos(a)); }
            band(m, 9, t * 0.05f, 0.7f, 0.03f, 0.22f, DEEP, VIOLET, SILVER, 0.75f * born * (1 - end), 0.3f);          // light that is pushed ahead of the edge
            for (int g = -1; g < 2; g += 2) for (int i = 0; i < 4; i++) { float e = frac(t * 0.17f + i * 0.25f), on = clamp((t - CUT) / 1.5f) * (1 - end) * clamp(e * 6) * clamp((1 - e) * 2.4f); curl(m, i + g, t, g * (0.35f + 1.5f * e), 0.30f + 1.0f * sin(e * PI) * (0.6f + 0.5f * rnd(i, 3)), z + 0.7f - 2.4f * e, 0.42f + 0.40f * e, on, false); }      // the bow wave
            m.hold(-1);
        }
        // the furrow in the air
        float len = Math.min(z, glide(19.6f)) - 1.7f, shut = smooth((t - 23) / 13);
        if (t > CUT + 0.3f && shut < 1 && len > 0.2f) {
            int n = 18; float open = 1 - shut;
            for (int side = -1; side < 2; side += 2) {
                for (int i = 0; i < n; i++) { float f = i / (n - 1f), zz = 1.3f + (len + 0.3f) * f, tall = slit(f, len, open, t), y = mid(zz, t), w = 0.34f * tall; for (int j = 0; j < 5; j++) { float v = j / 4f * 2 - 1; m.node(side * w * (1 - v * v), y + tall * v, zz, (113 + 30 * fold(zz * 0.45f)) / 256f, (146 + 7 * j) / 256f, j == 0 || j == 4 ? 0xFFFFFFFF : j == 2 ? 0xFF6A5C90 : 0xFFB0A4D0); } }
                m.net(KIT_MOONBLADE, false, 5);
            }
            for (int lip = -1; lip < 2; lip += 2) { for (int i = 0; i < n; i++) { float f = i / (n - 1f), zz = 1.3f + (len + 0.3f) * f, tall = slit(f, len, open, t), y = mid(zz, t); row(i, 0, y + lip * tall, zz, 0.10f * open, lip * 0.19f * (0.3f + 0.7f * open), 0); } band(m, n, 0, 1, 0.38f, 0.495f, DEEP, LILAC, SILVER, 1 - smooth((t - 30) / 6), 0.05f); }
            for (int side = -1; side < 2; side += 2) { for (int i = 0; i < n; i++) { float f = i / (n - 1f), zz = 1.6f + (len - 0.4f) * f; row(i, side * (0.06f + 0.36f * slit(f, len, open, t)), mid(zz, t), zz, 0, 0.36f * open, 0); } band(m, n, 0, Math.max(1, Math.round(len / 5)), 0.36f, 0.265f, NIGHT, VIOLET, SILVER, 0.95f * open, 0.1f); }      // what the moon wrote there
        }
        // where it goes through somebody: a blow on each part of the line
        for (int i = 0; i < 4; i++) { float at = 2.9f + 2.7f * i, hit = CUT + (at - 1.25f) / 1.42f, e = (t - hit) / 9; if (e <= 0 || e >= 1) continue; m.hold(at); burst(m, BOW, i, 0.15f * (i % 2 * 2 - 1), 1.85f, at, 1.6f, e * 1.25f, false); chips(m, i * 7 + 2, 0, 1.7f, at, 2.7f, 1.3f, 0.95f, 5, e, false); m.hold(-1); }
        for (int i = 0; i < 10; i++) { float e = (t - 22 - i) / 10; if (e <= 0 || e >= 1) continue; turn(i + 2 * e, 1 + 3 * e, 2 * e * (i % 3 - 1)); part(m, MoonbladeModels.CHIP, 0.8f * sin(i * 2.3f + 2 * e), 2.5f - 2.2f * e + 0.2f * sin(e * 9), 2 + i * 1.05f, 0.6f * clamp(e * 6) * clamp((1 - e) * 4), -99, 99, 0, 0, 0); }      // petals fall out of it as it closes
    }

    // ------------------------------------------------------------------ Waxing Flourish
    private static final float[] FLOUR = {/*waxing_flourish*/ -0.66f, 0.93f, 0.20f, -0.71f, 1.20f, 1.30f, -0.68f, 0.87f, 0.08f, -0.81f, 1.00f, 1.20f, -0.67f, 0.78f, -0.16f, -0.98f, 0.60f, 0.91f, -0.60f, 0.73f, -0.36f, -1.05f, 0.29f, 0.59f, -0.59f, 0.72f, -0.40f, -1.05f, 0.23f, 0.51f, -0.59f, 0.70f, -0.40f, -1.05f, 0.21f, 0.51f, -0.60f, 0.71f, -0.40f, -1.09f, 0.26f, 0.52f, -0.65f, 0.79f, -0.41f, -1.30f, 0.58f, 0.50f, -0.69f, 0.95f, -0.49f, -1.50f, 1.10f, 0.30f, -0.65f, 1.14f, -0.61f, -1.51f, 1.61f, -0.04f, -0.58f, 1.25f, -0.70f, -1.40f, 1.91f, -0.28f, -0.57f, 1.26f, -0.71f, -1.38f, 1.94f, -0.30f, -0.59f, 1.25f, -0.70f, -1.40f, 1.92f, -0.27f, -0.72f, 1.16f, -0.52f, -1.46f, 1.81f, 0.05f, -0.78f, 0.96f, -0.02f, -1.22f, 1.54f, 0.85f, -0.20f, 0.78f, 0.42f, 0.12f, 1.26f, 1.40f, 0.23f, 0.83f, 0.13f, 1.11f, 1.26f, 0.69f, 0.24f, 0.83f, 0.12f, 1.16f, 1.26f, 0.61f, 0.24f, 0.83f, 0.11f, 1.17f, 1.26f, 0.58f, 0.24f, 0.83f, 0.11f, 1.18f, 1.26f, 0.58f, 0.25f, 0.85f, 0.14f, 1.14f, 1.33f, 0.65f, 0.26f, 0.89f, 0.22f, 1.01f, 1.49f, 0.82f, 0.23f, 0.97f, 0.33f, 0.78f, 1.71f, 0.98f, 0.16f, 1.06f, 0.44f, 0.49f, 1.95f, 1.06f, 0.06f, 1.16f, 0.51f, 0.22f, 2.15f, 1.04f, -0.03f, 1.24f, 0.54f, 0.04f, 2.29f, 0.97f, -0.07f, 1.27f, 0.54f, -0.02f, 2.34f, 0.93f, -0.07f, 1.27f, 0.54f, -0.02f, 2.34f, 0.93f, -0.07f, 1.27f, 0.54f, -0.02f, 2.34f, 0.93f, -0.07f, 1.27f, 0.54f, -0.02f, 2.34f, 0.93f, -0.07f, 1.27f, 0.54f, -0.02f, 2.34f, 0.93f, -0.07f, 1.27f, 0.54f, -0.02f, 2.34f, 0.93f, -0.07f, 1.27f, 0.54f, -0.02f, 2.34f, 0.93f, -0.07f, 1.27f, 0.54f, -0.02f, 2.34f, 0.93f, -0.07f, 1.27f, 0.54f, -0.02f, 2.34f, 0.93f, -0.07f, 1.27f, 0.54f, -0.02f, 2.34f, 0.93f, -0.07f, 1.27f, 0.54f, -0.02f, 2.34f, 0.93f, -0.09f, 1.25f, 0.55f, -0.05f, 2.29f, 0.98f, -0.16f, 1.18f, 0.55f, -0.12f, 2.17f, 1.10f, -0.26f, 1.08f, 0.53f, -0.24f, 1.98f, 1.23f, -0.37f, 0.99f, 0.47f, -0.37f, 1.75f, 1.32f, -0.49f, 0.94f, 0.38f, -0.50f, 1.52f, 1.35f, -0.58f, 0.92f, 0.29f, -0.61f, 1.35f, 1.33f, -0.64f, 0.92f, 0.22f, -0.68f, 1.24f, 1.31f, -0.66f, 0.93f, 0.20f, -0.71f, 1.20f, 1.30f};
    private static final int EARS = 10;
    /** The golden blade is dipped into a bowl of moonlight and comes up dripping. Where the drops fall a rice field stands up before him in a fan, golden, heavy, bending in the wind. One broad sweep mows it from right to left in a single go; the cut sheaves turn to light and run back along the blade into his wounds. */
    private static void flourish(MagicMesh m, float t) {
        if (t <= 0 || t >= 44) return;
        float bx = FLOUR[4 * 6 + 3], bz = FLOUR[4 * 6 + 5], bowl = jump(t / 2.4f) * (1 - smooth((t - 9) / 3)); turn(0.3f, 0.05f * sin(t * 1.4f) * bowl, 0); put(m, MoonbladeModels.BOWL, bx, 0, bz, 1.15f * bowl);
        float dip = span(t, 0.6f, 3, 6, 9.5f); for (int i = 0; i < 3; i++) curl(m, i, t, bx + 0.32f * cos(i * 2.1f + t * 0.3f), 0.72f + 0.18f * i, bz + 0.32f * sin(i * 2.1f + t * 0.3f), 0.42f, dip * 0.95f, true); burst(m, TONE, 1, bx, 0.8f, bz, 1.2f, (t - 3.4f) / 6, true);
        cloth(m, FLOUR, t, 4.2f, t < 12 ? 6 : 4.2f, 0.15f, 1.5f, AMBER, GOLD, CREAM, span(t, 4.4f, 6, 17, 21));
        for (int i = 0; i < 12; i++) { float go = 5.6f + 0.55f * i, e = (t - go) / 4.2f; if (e <= 0 || e >= 1) continue; float f = 0.45f + 0.55f * rnd(i, 1), x = mix(at(FLOUR, go, 0), at(FLOUR, go, 3), f), y = mix(at(FLOUR, go, 1), at(FLOUR, go, 4), f), z = mix(at(FLOUR, go, 2), at(FLOUR, go, 5), f); x += (sin(i * 2.4f) * 2.2f) * e; z += 2.0f * rnd(i, 2) * e; y = y + 1.2f * e - (y + 1.2f) * e * e; m.sprite(SOFT, false, x, y, z, 0.17f, 0, AMBER); m.sprite(SOFT, false, x, y + 0.02f, z, 0.12f, 0, CREAM); }      // it drips
        // the field: tidy rows on both sides of a path, so that he is seen from the front; every stem bows to the blade before it comes and falls in the same direction after it
        float sweep = clamp((t - 12.6f) / 3.0f), edge = -1.12f + 2.35f * sweep;
        for (int i = 0; i < EARS; i++) {
            boolean outer = i >= 6; int line = outer ? i - 6 >> 1 : i >> 1; float x = (i % 2 == 0 ? -1 : 1) * (outer ? 2.55f : 1.25f), z = outer ? 1.95f + 1.25f * line : 1.75f + 1.25f * line, a = (float) Math.atan2(x, z), born = 5.2f + 0.8f * line + (outer ? 0.6f : 0), up = jump((t - born) / 3.6f); if (up <= 0) continue;
            float cut = 12.6f + 3.0f * clamp((a + 1.12f) / 2.35f), e = t - cut, size = 1.22f + 0.10f * line, wind = 0.09f * sin(t * 0.42f - z * 0.9f) + 0.03f * sin(t * 0.9f + i), bow = e < 0 ? 0.42f * smooth(1 + e / 2.2f) * (t > 11 ? 1 : 0) : 0; Props.Model rice = line % 2 == 0 ? MoonbladeModels.RICE0 : MoonbladeModels.RICE1;
            if (e < 0) { turn(0.12f * (i % 2 == 0 ? 1 : -1), 0.06f + wind, wind * 0.5f - bow); part(m, rice, x, -1.9f * (1 - up), z, size * (0.5f + 0.5f * up), -99, 99, 0, 0, 0); continue; }
            turn(0.12f * (i % 2 == 0 ? 1 : -1), 0.06f, 0); float stub = 1 - smooth((t - 31 - line) / 8); if (stub > 0) part(m, rice, x, -0.45f * (1 - stub), z, size, -99, 0.34f, 0, 0, 0);
            // the cut sheaves go over to his left together, hang a moment in one row, then stream to him
            float f = clamp(e / 11), back = smooth((e - 6) / 8), fly = ease(f * 1.4f); if (back >= 1) continue;
            float s = size * (1 - 0.8f * back), px = mix(x + 1.1f * fly, at(FLOUR, t, 0), back * back), py = mix(0.45f + 1.25f * sin(Math.min(1, f * 1.2f) * PI * 0.6f), 1.35f, back), pz = mix(z, at(FLOUR, t, 2) + 0.2f, back * back); turn(0.15f, 0.1f, 1.15f * fly);
            part(m, rice, px - ux * 0.4f * s, py - uy * 0.4f * s, pz - uz * 0.4f * s, s, 0.34f, 99, 0.7f * smooth((e - 4) / 6), HONEY, clamp((back - 0.55f) * 2.2f));
        }
        // the sweep: one stroke of the brush through the whole field
        float show = clamp((t - 12.6f) / 0.6f) * (1 - smooth((t - 17) / 5));
        if (show > 0) {
            float a0 = -1.32f, a1 = Math.max(a0 + 0.05f, edge + 0.18f); int n = 13;
            for (int layer = 0; layer < 2; layer++) { for (int i = 0; i < n; i++) { float a = mix(a1, a0, i / (n - 1f)), r = 3.35f + 0.25f * ease((t - 12.6f) / 6) + 0.5f * layer, w = (layer == 0 ? 1.55f : 0.55f) * (0.3f + 0.7f * show); row(i, sin(a) * r, 0.95f + 0.25f * sin(a * 1.4f) + 0.16f * layer, 0.3f + cos(a) * r, sin(a) * w, layer == 0 ? 0.34f : 0.5f, cos(a) * w); } band(m, n, 0, 1, 0.38f, 0.495f, AMBER, GOLD, CREAM, show, 0); }
        }
        for (int i = 0; i < 4; i++) { float a = -0.85f + 0.57f * i, e = (t - 12.7f - 3.0f * (a + 1.12f) / 2.35f) / 8; burst(m, GRAIN, i, sin(a) * 3.5f, 1.45f, 0.35f + cos(a) * 3.5f, 1.45f, e, true); chips(m, 11 + i * 5, sin(a) * 3.3f, 1.2f, 0.3f + cos(a) * 3.3f, 1.9f, 1.3f, 0.75f, 2, e * 0.8f, true); }
        // the light runs back over the blade into him
        float home = span(t, 18, 21, 30, 35); if (home > 0) for (int s = 0; s < 4; s++) {
            float a = -0.9f + 0.6f * s, x0 = sin(a) * 4.0f + 0.8f, z0 = 0.3f + cos(a) * 4.0f, hx = at(FLOUR, t, 0), hy = at(FLOUR, t, 1), hz = at(FLOUR, t, 2), head = smooth((t - 17.5f - 0.5f * s) / 6), tail = smooth((t - 25 - 0.6f * s) / 8); if (head <= tail) continue; int n = 10;
            for (int i = 0; i < n; i++) { float f = mix(tail, head, i / (n - 1f)), g = 1 - f, x = g * g * x0 + 2 * g * f * (x0 * 0.45f + 1.2f * cos(s * 2)) + f * f * hx * 0.35f, y = g * g * 0.7f + 2 * g * f * (2.7f + 0.4f * (s % 2)) + f * f * 1.15f, z = g * g * z0 + 2 * g * f * z0 * 0.55f + f * f * 0.22f, w = 0.34f * (0.35f + 0.65f * sin(PI * clamp(0.1f + 0.9f * i / (n - 1f)))); row(i, x, y, z, w * 0.35f * cos(a), w * cos(f * 2 + s), w * 0.9f * sin(f * 2 + s)); }
            band(m, n, -t * 0.05f, 0.8f, 0.02f, 0.23f, AMBER, GOLD, CREAM, home, 0.15f);
        }
        float heal = span(t, 22, 26, 34, 41); if (heal > 0) for (int i = 0; i < 6; i++) { float e = frac(t * 0.045f + i / 6f), a = i * 2.1f + e * 1.5f; curl(m, i, t, 0.62f * cos(a), 0.35f + 1.9f * e, 0.62f * sin(a), 0.34f, heal * clamp(e * 5) * clamp((1 - e) * 4) * 0.95f, true); }
        m.sprite(SOFT, true, 0, 1.2f, 0.3f, 1.1f, 0, alpha(GOLD, 0.5f * heal));
    }

    // ------------------------------------------------------------------ Waning Flurry
    private static final float[] SEATS = {-3.4f, 8.2f, -1.2f, 10.2f, 1.4f, 8.6f, 3.6f, 9.8f};
    private static final float[] GO = {8.6f, 11f, 13.6f, 17f}, HIT = {16, 19, 23, 26};
    /** A folded letter flies up and opens into moonlight; he crosses the blades. Four quick cuts, and out of each springs a rabbit of the moon with its wooden mallet, over to a foe in one high stretched leap. The mallet comes down, the rabbit bursts into thick petals of silver and violet. One foe alone gets them from all four sides. */
    private static void flurry(MagicMesh m, float t) {
        if (t <= 0 || t >= 46) return;
        float f = clamp((t - 1.6f) / 5.2f), ly = 2.2f + 2.1f * (1 - (1 - f) * (1 - f)) - 0.4f * f * f, lx = 0.55f - 0.5f * f, lz = 0.35f + 0.55f * f;
        if (t > 1.4f && t < 8) { turn(t * 0.7f, 0.5f * sin(t), t * 0.95f); part(m, MoonbladeModels.LETTER, lx, ly, lz, 1.4f * clamp((t - 1.4f) * 2), -99, 99, smooth((t - 5.5f) / 2), SILVER, clamp((t - 6.6f) / 1.4f)); for (int i = 0; i < 9; i++) { float q = f - 0.05f * i; if (q < 0) q = 0; row(i, 0.55f - 0.5f * q, 2.1f + 2.1f * (1 - (1 - q) * (1 - q)) - 0.4f * q * q, 0.35f + 0.55f * q, 0.20f, 0, 0.12f); } band(m, 9, 0, 0.6f, 0.02f, 0.23f, DEEP, VIOLET, SILVER, clamp((t - 1.8f) / 1) * (1 - smooth((t - 6) / 2)), 0.3f); }
        burst(m, BOW, 2, lx, ly, lz, 1.7f, (t - 6.8f) / 7, false); chips(m, 3, lx, ly, lz, 1.6f, 0.6f, 0.55f, 5, (t - 6.8f) / 10, false);
        for (int i = 0; i < 4; i++) { float on = span(t, 5 + 0.4f * i, 7, 9 + 2 * i, 12 + 2.4f * i), a = i * 1.57f + t * 0.16f; curl(m, i, t, 1.0f * cos(a), 1.5f + 0.35f * sin(a * 1.3f), 0.55f + 0.45f * sin(a), 0.46f, on * 0.9f, false); }
        // the four cuts: one stroke each, in front of him
        for (int i = 0; i < 4; i++) {
            float e = (t - GO[i] + 0.8f) / 5.5f; if (e <= 0 || e >= 1) continue; float run = ease(e * 2.4f), lean = i % 2 == 0 ? 0.62f : -0.62f; if (i == 3) lean = 0.05f; int n = 12;
            for (int q = 0; q < n; q++) { float a = (-1.15f + 2.3f * run * q / (n - 1f)) * (i % 2 == 0 ? 1 : -1), r = 1.65f + 0.25f * e, x = sin(a) * r, w = 0.36f * (1 - 0.6f * e); row(q, x * cos(lean) , 1.45f + x * sin(lean), 0.15f + cos(a) * r, -sin(lean) * w, cos(lean) * w, 0.15f); }
            band(m, n, 1, -1, 0.38f, 0.495f, NIGHT, VIOLET, SILVER, clamp((1 - e) * 2), 0);
        }
        // the rabbits
        int many = m.places < 0 ? 4 : m.places, seats = Math.max(1, many); boolean own = m.places > 0, lone = own && m.foes() == 1;
        for (int i = 0; i < 4; i++) {
            float go = GO[i], hit = HIT[i], k = clamp((t - go) / (hit - go)); if (t < go || t > hit + 13) continue;
            int seat = i % seats; float tx = own ? m.place[seat * 3] : SEATS[i * 2], ty = own ? m.place[seat * 3 + 1] : 0, tz = own ? m.place[seat * 3 + 2] : SEATS[i * 2 + 1], side = lone || own && m.foes() < 4 ? i * 1.57f + 0.78f : i % 2 == 0 ? -0.6f : 0.6f;
            // from where it strikes: a step beside the foe, all four sides when there is only one
            float ex = tx - 1.25f * sin(side), ez = tz - 1.25f * cos(side), ox = i % 2 == 0 ? 0.7f : -0.7f, oy = 1.5f, oz = 1.4f, cx = mix(ox, ex, 0.55f) - 2.4f * sin(side) * (lone ? 1.3f : 0.5f), cy = 5.6f + 0.6f * (i % 2), cz = mix(oz, ez, 0.55f) - 1.6f * cos(side) * (lone ? 1 : 0);
            float g = 1 - k, x = g * g * ox + 2 * g * k * cx + k * k * ex, y = g * g * oy + 2 * g * k * cy + k * k * (ty + 1.15f), z = g * g * oz + 2 * g * k * cz + k * k * ez, vx = 2 * g * (cx - ox) + 2 * k * (ex - cx), vy = 2 * g * (cy - oy) + 2 * k * (ty + 1.15f - cy), vz = 2 * g * (cz - oz) + 2 * k * (ez - cz);
            float after = clamp((t - hit) / 4.5f); if (after > 0) { x -= 0.5f * after * sin(side); z -= 0.5f * after * cos(side); y += 0.7f * after * (1 - 0.6f * after); }
            m.hold(z);
            if (after < 1) {
                float yaw = mix((float) Math.atan2(vx, vz), side, smooth((k - 0.7f) / 0.3f)), pitch = -0.85f * (float) Math.atan2(vy, Math.sqrt(vx * vx + vz * vz)) * (1 - 0.7f * smooth((k - 0.8f) / 0.2f)), s = 1.22f * smooth(k * 5), hot = 0.8f * (1 - smooth(k * 3)) + 0.8f * after, cp = cos(pitch), sp = sin(pitch), sn = sin(yaw), cn = cos(yaw);
                turn(yaw, pitch, 0); part(m, MoonbladeModels.RABBIT, x, y, z, s, -99, 99, hot, SILVER, after);
                float hx = 0, hy = 0.42f * s, hz = 0.50f * s, back = 0.75f * sin(clamp(k * 1.4f) * PI) - 0.5f * smooth((k - 0.82f) / 0.18f) + 0.25f * sin(t * 1.1f + i) * (1 - k) + 0.4f * after; float wx = x + sn * (hy * sp + hz * cp), wy = y + hy * cp - hz * sp, wz = z + cn * (hy * sp + hz * cp);
                turn(yaw, pitch - back, 0); part(m, MoonbladeModels.EARS, wx, wy, wz, s, -99, 99, hot, SILVER, after);      // the ears come late
                float swing = -1.15f + 2.5f * clamp((t - hit + 1.8f) / 1.8f) * clamp((t - hit + 1.8f) / 1.8f) - 0.5f * after; hy = 0.06f * s; hz = 0.28f * s; wx = x + sn * (hy * sp + hz * cp); wy = y + hy * cp - hz * sp; wz = z + cn * (hy * sp + hz * cp);
                turn(yaw, pitch * 0.4f + swing, 0); part(m, MoonbladeModels.MALLET, wx, wy, wz, s, -99, 99, hot * 0.6f, SILVER, after);
            }
            if (k > 0.02f) { int n = 10; float fade = 1 - smooth((t - hit) / 3.5f); for (int q = 0; q < n; q++) { float p = Math.max(0, k - 0.055f * q), h = 1 - p, w = 0.36f * (1 - 0.7f * q / n); row(q, h * h * ox + 2 * h * p * cx + p * p * ex, h * h * oy + 2 * h * p * cy + p * p * (ty + 1.15f) - 0.05f, h * h * oz + 2 * h * p * cz + p * p * ez, 0.35f * w * cos(side), w, -0.35f * w * sin(side)); } band(m, n, -t * 0.06f, 0.7f, 0.02f, 0.23f, DEEP, VIOLET, SILVER, 0.9f * fade * clamp(k * 6), 0.12f); }      // a band of moonlight after it
            float e = (t - hit) / 11, bx = tx - 0.25f * sin(side), bz = tz - 0.25f * cos(side), by = ty + 1.5f; burst(m, DOUGH, i, bx, by, bz, 1.85f, e * 1.2f, false); chips(m, 40 + i * 3, bx, by, bz, 2.3f, 1.1f, 1.0f, m.some(8, 5), e, false);
            for (int q = 0; q < 3 && e > 0 && e < 1; q++) { float a = q * 2.1f + i; curl(m, q, t, bx + 1.3f * ease(e) * cos(a), ty + 0.5f + 0.4f * e, bz + 1.3f * ease(e) * sin(a), 0.55f, clamp((1 - e) * 1.6f) * 0.85f, false); }
            m.hold(-1);
        }
    }

    // ------------------------------------------------------------------ Full Moon Reverie
    private static final float[] FRIENDS = {-2.6f, 1.6f, 2.8f, 1.0f, 0.6f, 3.2f};
    private static final float MX = -0.3f, MZ = -4.3f, MR = 2.65f;
    /** Two night clouds draw together behind the group and a moon-viewing stand comes up under them: a black lacquer table, dumplings, pampas grass in a glazed vase. Then the full moon climbs between the clouds, big and golden, the rabbit on its face. As his blades touch, its light runs down them and pours over everybody beside him. */
    private static void reverie(MagicMesh m, float t) {
        if (t <= 0 || t >= 62) return;
        float sink = smooth((t - 48) / 12), rise = smooth((t - 4.5f) / 14.5f), my = 0.2f + 6.3f * rise + 0.08f * sin(t * 0.15f) - 1.2f * sink, gone = smooth((t - 49) / 10), glow = smooth((t - 16) / 4) * (1 - smooth((t - 46) / 9));
        // the moon, dim at first
        if (t > 4 && gone < 1) { float s = MR * (0.72f + 0.28f * rise) * (1 - gone); turn(0.10f * sin(t * 0.05f), -0.05f, 0.05f); m.sprite(SOFT, false, MX, my, MZ - 0.4f, s * 1.75f, 0, alpha(GOLD, 0.42f * rise * (1 - gone))); part(m, MoonbladeModels.MOON, MX, my, MZ, s, -0.99f + Math.max(0, (0.1f - my) / s), 99, 0.12f * glow + 0.5f * gone, CREAM, 0); m.sprite(SOFT, true, MX, my, MZ + 0.5f, s * 1.5f, 0, alpha(GOLD, 0.35f * glow)); }
        // the clouds: they meet before it, let it through, and close again
        float come = ease((t - 0.3f) / 7), part = smooth((t - 9) / 9), close = smooth((t - 45) / 11), veil = smooth((t - 52) / 9), grow = smooth(t / 4);
        turn(0.08f, 0, 0.03f * sin(t * 0.12f)); part(m, MoonbladeModels.CLOUD0, -7.2f + 5.0f * come - 0.9f * part + 1.5f * close, 3.9f + 0.10f * sin(t * 0.11f), MZ + 2.0f, 1.18f * grow, -99, 99, 0.18f * glow, HONEY, veil);
        turn(-0.10f, 0, -0.03f * sin(t * 0.10f + 1)); part(m, MoonbladeModels.CLOUD1, 7.4f - 5.4f * come + 1.0f * part - 1.4f * close, 5.6f + 1.9f * part - 0.8f * close + 0.10f * sin(t * 0.13f + 2), MZ - 1.2f + 2.0f * (1 - part), 1.30f * grow, -99, 99, 0.18f * glow, HONEY, veil);
        // the stand comes up piece by piece out of low mist
        float tz = -2.55f, down = smooth((t - 47) / 9);
        float a = jump((t - 1.5f) / 5), b = jump((t - 5) / 4), c = jump((t - 6.5f) / 4), d = jump((t - 8.5f) / 5); turn(0, 0, 0);
        part(m, MoonbladeModels.TABLE, 0, -1.4f * (1 - a) - 1.5f * down, tz, 1.05f, -0.24f, 99, 0, 0, 0); float ty = 1.155f - 1.5f * down - 1.4f * (1 - a);
        if (b > 0) { turn(0.2f, 0, 0); part(m, MoonbladeModels.DUMPLINGS, -0.85f, ty + 1.1f * (1 - b), tz, 1.0f * clamp(b * 2), -99, 99, 0, 0, smooth((t - 48) / 6)); }
        if (c > 0) { turn(-0.4f, 0, 0); part(m, MoonbladeModels.VASE, 0.92f, ty + 1.0f * (1 - c), tz, 1.0f * clamp(c * 2), -99, 99, 0, 0, smooth((t - 48) / 6)); }
        if (d > 0) { turn(-0.2f, 0.05f * sin(t * 0.22f), 0.06f * sin(t * 0.17f + 1)); part(m, MoonbladeModels.PAMPAS, 0.92f, ty + 0.90f - 0.9f * (1 - d), tz, 1.0f * clamp(d * 1.5f), -99, 99, 0, 0, smooth((t - 47) / 6)); }
        for (int i = 0; i < 6; i++) { float x = -2.2f + 0.88f * i; curl(m, i, t, x, 0.35f, tz + 0.5f * cos(i * 2), 0.62f, Math.max(span(t, 0.5f + 0.3f * i, 3, 8, 13), span(t, 46, 49, 54, 60)) * 0.85f, false); }
        // the blades touch: a clear tone, and the light comes down to them
        float hx = 0, hy = 2.62f, hz = -0.28f, pour = clamp((t - 17.4f) / 2.8f), ebb = smooth((t - 41) / 9);
        burst(m, TONE, 3, hx, hy, hz, 0.9f, (t - 12.4f) / 6, true); burst(m, TONE, 5, hx, hy, hz, 2.3f, (t - 19.4f) / 9, true); chips(m, 21, hx, hy, hz, 2.6f, 0.9f, 0.6f, 9, (t - 19.6f) / 14, true);
        if (pour > 0 && ebb < 1) {
            m.facing(MX, 4, -2, see); int n = 10; for (int i = 0; i < n; i++) { float f = mix(0.80f * smooth((t - 36) / 7), pour, i / (n - 1f)), g = 1 - f, x = g * MX + f * hx + 0.10f * sin(f * 5 + t * 0.3f), y = g * (my - 1.3f) + f * hy + 0.9f * g * f, z = g * (MZ + MR * 0.72f) + f * hz, w = 1.35f * g + 0.24f * f; row(i, x, y, z, see[3] * w, 0, see[5] * w); }
            band(m, n, -t * 0.02f, 0.16f, 0.02f, 0.23f, GOLD, SILK, PALE, 0.95f * (1 - ebb), 0.07f);
        }
        // and falls over everybody beside him, one after the other: a broad soft veil behind each, that spreads on the ground
        int friends = m.places < 0 ? 3 : m.places;
        for (int k = -1; k < friends; k++) {
            float x = k < 0 ? 0 : m.places < 0 ? FRIENDS[k * 2] : m.place[k * 3], y = k < 0 || m.places < 0 ? 0 : m.place[k * 3 + 1], z = k < 0 ? 0 : m.places < 0 ? FRIENDS[k * 2 + 1] : m.place[k * 3 + 2], go = 20.6f + 1.4f * (k + 1), q = smooth((t - go) / 5), end = smooth((t - 39 - k) / 10); if (q <= 0 || end >= 1) continue;
            m.facing(x, y + 1.2f, z, see); float l = Math.max(0.2f, (float) Math.sqrt(see[0] * see[0] + see[2] * see[2])), bx = x - see[0] / l * 0.6f, bz = z - see[2] / l * 0.6f; int n = 9;
            for (int i = 0; i < n; i++) { float f = mix(end, q, i / (n - 1f)), w = (0.50f + 0.45f * f * f) * smooth(q * 2.2f); row(i, bx + (1 - f) * 0.35f * (MX - x) * 0.3f, y + 3.9f - 3.82f * f, bz + (1 - f) * 0.35f * (MZ - z) * 0.3f, see[3] * w, 0, see[5] * w); }
            band(m, n, k * 0.31f - t * 0.02f, 0.13f, 0.02f, 0.23f, GOLD, SILK, PALE, 0.92f * (1 - end), 0.07f); burst(m, TONE, k + 1, x, y + 0.9f, z, 1.5f, (t - go - 4) / 8, true);
        }
        for (int k = -1; k < friends; k++) {                                     // the strength that rises in them
            float x = k < 0 ? 0 : m.places < 0 ? FRIENDS[k * 2] : m.place[k * 3], y = k < 0 || m.places < 0 ? 0 : m.place[k * 3 + 1], z = k < 0 ? 0 : m.places < 0 ? FRIENDS[k * 2 + 1] : m.place[k * 3 + 2], on = span(t, 25 + k, 29 + k, 43, 53); if (on <= 0) continue;
            for (int i = 0; i < 4; i++) { float e = frac(t * 0.04f + i * 0.25f + k * 0.13f), an = i * 1.7f + k + e * 1.2f; curl(m, i + k + 1, t, x + 0.72f * cos(an), y + 0.25f + 1.7f * e, z + 0.72f * sin(an), 0.36f, on * clamp(e * 5) * clamp((1 - e) * 4) * 0.95f, true); }
            m.sprite(SOFT, true, x, y + 1.1f, z, 1.3f, 0, alpha(GOLD, 0.35f * on));
        }
    }
}
