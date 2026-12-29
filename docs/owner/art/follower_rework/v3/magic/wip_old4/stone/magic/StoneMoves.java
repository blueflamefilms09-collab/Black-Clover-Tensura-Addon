package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Attacks of stonehide (docs/owner/art/follower_rework/new_effects_4.md, section stone). The things are Blender models ({@link StoneModels}), the dust and the cracks are the follower's own drawings (magic_sign_stone). Render thread only. */
final class StoneMoves {
    private StoneMoves() {}
    static final java.util.Set<String> MOVES = java.util.Set.of("club_quake", "boulder_toss", "shield_bash", "stonewall_bellow");
    static boolean draw(String move, MagicMesh m, float t) {
        switch (move) {
            case "club_quake" -> quake(m, t);
            case "boulder_toss" -> boulder(m, t);
            case "shield_bash" -> bash(m, t);
            case "stonewall_bellow" -> bellow(m, t);
            default -> { return false; }
        }
        return true;
    }
    private static final float TAU = 6.2832f, PI = 3.1416f;
    /** Canyon dust: its lit side, its body, its foot, the ember light under it; dark wet soil. */
    private static final int SAND = 0xFFEBD0A4, DUST = 0xFFC79C6C, FOOT = 0xFF754C2E, EMBER = 0xFFFF8A1E, GLOW = 0xFFFFC45A;
    private static final Props.Model[] BITS = {StoneModels.STONE0, StoneModels.STONE1, StoneModels.STONE2}, CLODS = {StoneModels.CLOD0, StoneModels.CLOD1};

    // ------------------------------------------------------------------ how a thing stands
    private static float ux, uy, uz, sx, sy, sz;
    /** Turned round the upright axis, then tipped to its own front, then to its own side (radians). */
    private static void turn(float yaw, float pitch, float roll) {
        float cy = cos(yaw), y = sin(yaw), cp = cos(pitch), p = sin(pitch), cr = cos(roll), r = sin(roll);
        float vx = y * p, vz = cy * p;                                           // its y axis after the pitch; its x axis is (cy, 0, -y)
        ux = vx * cr + cy * r; uy = cp * cr; uz = vz * cr - y * r; sx = cy * cr - vx * r; sy = -cp * r; sz = -y * cr - vz * r;
    }
    /** Its y axis along a direction, turned round it by {@code spin}. */
    private static void along(float x, float y, float z, float spin) {
        float l = Math.max(1e-4f, (float) Math.sqrt(x * x + y * y + z * z)); ux = x / l; uy = y / l; uz = z / l;
        float ax = Math.abs(ux) > 0.9f ? 0 : 1, ay = 1 - ax, k = ax * ux + ay * uy; ax -= ux * k; ay -= uy * k; float az = -uz * k; l = (float) Math.sqrt(ax * ax + ay * ay + az * az); ax /= l; ay /= l; az /= l;
        float bx = uy * az - uz * ay, by = uz * ax - ux * az, bz = ux * ay - uy * ax, c = cos(spin), s = sin(spin); sx = ax * c + bx * s; sy = ay * c + by * s; sz = az * c + bz * s;
    }
    private static void put(MagicMesh m, Props.Model d, float x, float y, float z, float scale) { put(m, d, x, y, z, scale, 0, 0, 0); }
    private static void put(MagicMesh m, Props.Model d, float x, float y, float z, float scale, float hot, int light, float gone) { if (scale > 0.01f) Props.thing(m, KIT_STONE, d, x, y, z, ux, uy, uz, sx, sy, sz, scale, -99, 99, 1, hot, light, gone); }
    /** Up with a small swing past the place, then still. */
    private static float jump(float x) { x = clamp(x); return 1 - (1 - x) * (1 - x) * (1 - 2.4f * x); }
    /** A row of numbers, one a tick. */
    private static float at(float[] f, float t, int n, int k) { int last = f.length / n - 1, i = Math.max(0, Math.min(last, (int) t)), j = Math.min(last, i + 1); return mix(f[i * n + k], f[j * n + k], clamp(t - i)); }

    // ------------------------------------------------------------------ his dust
    private static final float[] see = new float[10];
    /** One picture of the sheet's lower half that faces you: roll 0 or 1, {@code top} its colour above, {@code low} below. */
    private static void roll(MagicMesh m, int cell, float x, float y, float z, float r, float turn, int top, int low) {
        if (r < 0.03f || (top >>> 24) + (low >>> 24) < 8) return;
        m.facing(x, y, z, see); float near = clamp((see[9] / r - 1.2f) / 2); if (near <= 0) return; if (near < 1) { top = alpha(top, near); low = alpha(low, near); }
        float c = cos(turn) * r, s = sin(turn) * r;
        for (int k = 0; k < 4; k++) { float a = k % 2 == 0 ? -1 : 1, b = k < 2 ? -1 : 1, p = a * c - b * s, q = a * s + b * c; m.node(x + see[3] * p + see[6] * q, y + see[7] * q, z + see[5] * p + see[8] * q, 0.5f * cell + 0.25f + 0.246f * a, 0.75f - 0.246f * b, blend(low, top, 0.5f + 0.5f * q / r)); }
        m.net(SIGN_STONE, false, 2);
    }
    /** A heavy ball of dust: its dark foot, the lit body over it. {@code on} 0..1, {@code warm} 0..1 = ember light from below. */
    private static void puff(MagicMesh m, int k, float t, float x, float y, float z, float r, float on, float warm) {
        if (on <= 0.03f) return;
        float g = (k % 2 == 0 ? 1 : -1) * t * 0.014f + rnd(k, 73) * 0.7f - 0.35f; y = Math.max(y, 0.55f * r);
        roll(m, k & 1, x, y - 0.10f * r, z, r * 1.10f, g, alpha(blend(FOOT, DUST, 0.3f), 0.85f * on), alpha(blend(FOOT, EMBER, 0.6f * warm), 0.9f * on));
        roll(m, k + 1 & 1, x, y + 0.08f * r, z, r * 0.92f, -g, alpha(SAND, 0.80f * on), alpha(blend(DUST, GLOW, 0.6f * warm), 0.66f * on));
    }
    /** Pieces thrown up from a place that fall and lie: stone, or lumps of soil and grass. */
    private static void fling(MagicMesh m, int salt, float x, float y, float z, float wide, float far, float up, float size, int many, float e, boolean soil) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0; i < many; i++) {
            float a = i * 2.4f + salt, q = 0.35f + 0.65f * rnd(i, salt), d = wide * (0.4f + 0.6f * rnd(i, salt + 5)) + far * q * ease(e * 1.25f), g = Math.min(1, e * 1.4f), h = y * (1 - g * g) + up * (0.4f + 0.6f * rnd(i, salt + 1)) * 4 * g * (1 - g), s = size * (0.55f + 0.7f * rnd(i, salt + 2)) * clamp((1 - e) * 4) * clamp(e * 14);
            turn(a + 3 * g, 7 * g * (rnd(i, salt + 3) - 0.3f), i); put(m, soil && i % 2 == 0 ? CLODS[i / 2 % 2] : BITS[i % 3], x + cos(a) * d, Math.max(0.15f * s, h), z + sin(a) * d, soil && i % 2 == 0 ? 0.5f * s : s);
        }
    }
    /** Ember light with a body of its own colour. */
    private static void glow(MagicMesh m, float x, float y, float z, float r, float on) { if (on <= 0.02f) return; m.sprite(SOFT, false, x, y, z, r, 0, alpha(EMBER, 0.70f * on)); m.sprite(SOFT, true, x, y, z, r * 0.6f, 0, alpha(GLOW, 0.6f * on)); }
    /** A crack in the ground from one place to another, {@code grown} 0..1 of it, hot inside. */
    private static void crack(MagicMesh m, int k, float x0, float z0, float x1, float z1, float wide, float grown, float on) {
        if (grown <= 0 || on <= 0.02f) return;
        float dx = x1 - x0, dz = z1 - z0, l = Math.max(0.01f, (float) Math.sqrt(dx * dx + dz * dz)), nx = -dz / l * wide, nz = dx / l * wide;
        for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i <= 4; i++) { float f = grown * i / 4, w = pass == 0 ? 1 : 0.55f; for (int j = -1; j < 2; j += 2) m.node(x0 + dx * f + nx * j * w, 0.07f + 0.02f * pass, z0 + dz * f + nz * j * w, 0.23f * k + 0.55f * f, 0.375f + 0.12f * j, alpha(pass == 0 ? 0xFF7A2408 : blend(EMBER, GLOW, 1 - f), on * (i == 4 ? 0.3f : 1))); }
            m.net(SIGN_STONE, false, 2);
        }
    }
    /** A round bed of torn soil that opens in the grass. */
    private static void bed(MagicMesh m, float x, float z, float r, float on) {
        r *= on; if (r < 0.05f) return; int n = 14;
        for (int j = 0; j < 3; j++) for (int i = 0; i <= n; i++) { float a = TAU * i / n, q = r * (j == 0 ? 0.001f : j == 1 ? 0.7f : 1 + 0.07f * sin(i * 2.3f + r) * sin(i * 0.9f + 1)); m.node(x + sin(a) * q, j == 2 ? 0.02f : 0.06f, z + cos(a) * q, (2 + 60 * fold(sin(a) * q * 0.2f + 0.3f)) / 256f, (98 + 60 * fold(cos(a) * q * 0.2f)) / 256f, alpha(j == 2 ? 0xFFFFFFFF : j == 1 ? 0xFFC8BCB4 : 0xFF907C70, 1)); }
        m.net(KIT_STONE, false, n + 1);
    }
    private static float fold(float v) { v = Math.abs(v) % 2; return v > 1 ? 2 - v : v; }

    // ------------------------------------------------------------------ Club Quake
    /** Grip and head of the club at every tick, worked out from the pose (tools: Tips). */
    private static final float[] CLUB = {/*club_quake*/ -0.42f, 0.76f, -0.12f, -0.73f, 1.27f, 0.82f, -0.42f, 0.75f, 0.03f, -0.73f, 1.46f, 0.82f, -0.43f, 0.86f, 0.35f, -0.73f, 1.89f, 0.65f, -0.44f, 1.21f, 0.60f, -0.73f, 2.19f, 0.16f, -0.45f, 1.60f, 0.57f, -0.74f, 2.11f, -0.37f, -0.46f, 1.81f, 0.43f, -0.74f, 1.89f, -0.64f, -0.46f, 1.84f, 0.40f, -0.74f, 1.84f, -0.67f, -0.46f, 1.85f, 0.38f, -0.74f, 1.80f, -0.69f, -0.47f, 1.85f, 0.35f, -0.74f, 1.74f, -0.72f, -0.47f, 1.86f, 0.31f, -0.75f, 1.67f, -0.75f, -0.48f, 1.86f, 0.29f, -0.75f, 1.63f, -0.76f, -0.48f, 1.86f, 0.30f, -0.75f, 1.64f, -0.76f, -0.46f, 1.73f, 0.45f, -0.74f, 1.86f, -0.61f, -0.41f, 1.16f, 0.61f, -0.72f, 2.10f, 0.12f, -0.31f, 0.64f, -0.26f, -0.68f, 0.85f, 0.77f, -0.31f, 0.64f, -0.26f, -0.68f, 0.85f, 0.77f, -0.31f, 0.64f, -0.26f, -0.68f, 0.85f, 0.77f, -0.31f, 0.64f, -0.26f, -0.68f, 0.85f, 0.77f, -0.31f, 0.64f, -0.26f, -0.68f, 0.85f, 0.77f, -0.31f, 0.64f, -0.26f, -0.68f, 0.85f, 0.77f, -0.31f, 0.64f, -0.26f, -0.68f, 0.85f, 0.77f, -0.31f, 0.64f, -0.26f, -0.68f, 0.85f, 0.77f, -0.31f, 0.64f, -0.26f, -0.68f, 0.85f, 0.77f, -0.35f, 0.66f, 0.04f, -0.70f, 1.35f, 0.84f, -0.38f, 0.75f, 0.23f, -0.71f, 1.66f, 0.77f, -0.39f, 0.82f, 0.31f, -0.72f, 1.80f, 0.71f, -0.40f, 0.85f, 0.34f, -0.72f, 1.85f, 0.68f, -0.40f, 0.85f, 0.34f, -0.72f, 1.86f, 0.68f, -0.40f, 0.84f, 0.33f, -0.72f, 1.85f, 0.69f, -0.41f, 0.83f, 0.30f, -0.72f, 1.81f, 0.71f, -0.41f, 0.81f, 0.26f, -0.72f, 1.76f, 0.73f, -0.42f, 0.79f, 0.21f, -0.73f, 1.71f, 0.76f, -0.43f, 0.78f, 0.17f, -0.73f, 1.65f, 0.78f, -0.44f, 0.77f, 0.13f, -0.73f, 1.61f, 0.79f, -0.44f, 0.77f, 0.12f, -0.73f, 1.60f, 0.80f, -0.44f, 0.77f, 0.11f, -0.73f, 1.59f, 0.80f, -0.44f, 0.76f, 0.10f, -0.73f, 1.56f, 0.80f, -0.43f, 0.76f, 0.07f, -0.73f, 1.53f, 0.81f, -0.43f, 0.76f, 0.04f, -0.73f, 1.48f, 0.82f, -0.43f, 0.75f, 0.00f, -0.73f, 1.44f, 0.82f, -0.42f, 0.75f, -0.03f, -0.73f, 1.39f, 0.83f, -0.42f, 0.76f, -0.06f, -0.73f, 1.34f, 0.83f, -0.42f, 0.76f, -0.09f, -0.73f, 1.30f, 0.83f, -0.42f, 0.76f, -0.11f, -0.73f, 1.28f, 0.82f, -0.42f, 0.76f, -0.12f, -0.73f, 1.27f, 0.82f};
    /** The four folded fingers of the fist, from his left to his right: aside, down, forward, size. */
    private static final float[] FIST = {2.16f, 0, 0, 0.98f, 0.72f, 0, 0.14f, 1.07f, -0.72f, 0, 0.04f, 1.02f, -2.14f, 0.05f, -0.26f, 0.88f};
    /** Pebbles hop, leave the ground and pack themselves round the club until a knob as big as a barrel hangs over his shoulder. It comes down: under the blow one giant fist of rock breaks out of the ground, knuckles, folded fingers and the thumb across them, in a torn rim. It stands half a second, then sinks back and the knob falls off the club. */
    private static void quake(MagicMesh m, float t) {
        if (t <= 0 || t >= 44) return;
        float gx = at(CLUB, t, 6, 0), gy = at(CLUB, t, 6, 1), gz = at(CLUB, t, 6, 2), dx = at(CLUB, t, 6, 3) - gx, dy = at(CLUB, t, 6, 4) - gy, dz = at(CLUB, t, 6, 5) - gz, kx = gx + 1.36f * dx, ky = gy + 1.36f * dy, kz = gz + 1.36f * dz;
        float grown = smooth((t - 3.5f) / 7) * (1 + 0.05f * sin(t * 2.6f) * clamp(10 - t)), off = clamp((t - 25) / 6);
        if (off < 1) { along(dx, dy, dz, 0.5f); put(m, StoneModels.KNOB, kx, ky, kz, 0.98f * grown * (1 - 0.5f * smooth(off)), 0, 0, off); glow(m, kx, ky, kz, 1.7f * grown, 0.55f * span(t, 6, 10, 12, 14)); }
        fling(m, 5, kx, ky, kz, 0.6f, 1.0f, 0.5f, 0.5f, 5, (t - 25) / 12, false); puff(m, 3, t, kx, ky, kz, 0.9f, span(t, 25, 27, 29, 35) * 0.9f, 0);
        for (int i = 0; i < 16; i++) {                                           // the pebbles
            float a = i * 2.4f, r = 0.9f + 1.5f * rnd(i, 1), go = 2.6f + 0.36f * i, f = clamp((t - go) / 3.6f); if (f >= 1) continue;
            float x = sin(a) * r, z = cos(a) * r, y = 0.09f + Math.abs(sin(t * 1.15f + i)) * 0.12f * Math.min(4, t), g = f * f; turn(a + t * 0.4f, t * 0.7f * f, i);
            put(m, BITS[i % 3], mix(x, kx, g), mix(y, ky, g) + 1.1f * sin(f * PI), mix(z, kz, g), (0.22f + 0.20f * rnd(i, 2)) * clamp(t));
        }
        for (int i = 0; i < 5; i++) { float a = i * 1.35f + 0.4f, on = span(t, 2 + i, 4 + i, 8 + i, 13); puff(m, i, t, sin(a) * 1.7f, 0.2f, cos(a) * 1.7f, 0.42f, on * 0.7f, 0); }
        float e = t - 14; if (e <= -0.9f) return;
        float open = ease((e + 0.9f) / 3.2f), fade = 1 - smooth((t - 37) / 6.5f);
        bed(m, 0, 1.6f, 4.6f * open, fade);
        for (int i = 0; i < 7; i++) { float a = TAU * i / 7 + 0.25f, b = a + 0.3f * (rnd(i, 4) - 0.5f); crack(m, i, sin(a) * 2.4f, 1.6f + 2.4f * cos(a), sin(b) * 5.6f, 1.6f + cos(b) * 5.6f, 0.62f, ease(e / 4), 1 - smooth((t - 26) / 9)); }
        glow(m, kx, 0.7f, kz, 3.4f, span(t, 13.5f, 14.4f, 15, 20));
        for (int i = 0; i < 10; i++) {                                           // the torn rim, thick pieces of lawn thrown up and tipped outward
            float a = TAU * (i + 0.6f * rnd(i, 8)) / 10, up = jump((e - 0.4f - 0.8f * rnd(i, 9)) / 4.5f), h = up * (1 - smooth((t - 29) / 8)); if (h <= 0.02f) continue;
            turn(a, 0.65f + 0.35f * rnd(i, 10), 0.35f * (rnd(i, 11) - 0.5f)); float s = 0.95f + 0.40f * rnd(i, 12); put(m, CLODS[i % 2], sin(a) * 4.3f, -1.15f + 1.15f * h, 1.6f + cos(a) * 4.3f, s);
        }
        // the fist: it comes up as one, over its height and back, the fingers a blink after each other
        float stay = 1 - 0.40f * smooth((t - 22) / 5) - 0.60f * smooth((t - 31) / 9), lean = 0.16f * (1 - ease((e + 0.5f) / 5)) - 0.10f * (1 - stay), size = 0.96f, fz = 2.35f;
        if (stay > 0.02f) {
            float up = jump((e + 0.9f) / 2.8f), y = -3.1f * (1 - up * stay), way = 0.85f, c = cos(way), q = sin(way); turn(way, lean, 0); put(m, StoneModels.HAND, 0, y, fz, size); put(m, StoneModels.THUMB, 0, y - 0.25f * (1 - clamp(e / 3)), fz, size);
            for (int i = 0; i < 4; i++) { float late = -3.1f * (1 - jump((e + 0.9f - 0.3f * i) / 2.8f) * stay), s = FIST[i * 4 + 3] * size, a = FIST[i * 4] * size, b = FIST[i * 4 + 2] * size; put(m, StoneModels.FINGER, a * c + b * q, late - FIST[i * 4 + 1], fz + b * c - a * q, s); }
        }
        float w = clamp(e / 13); if (e > 0 && w < 1) {                            // low dust runs out from under the rim, thin enough to leave the fist clear
            float o = ease(w), on = clamp(e * 1.5f) * clamp((1 - w) * 2f), r = 4.2f + 2.6f * o;
            for (int i = 0, n = m.some(13, 7); i < n; i++) { float a = TAU * (i + 0.5f * rnd(i, 17)) / n, q = r + 0.7f * rnd(i, 15); puff(m, i, t, sin(a) * q, 0.3f, 1.6f + cos(a) * q, (0.55f + 0.45f * o) * (0.7f + 0.6f * rnd(i, 13)), on * (0.8f + 0.2f * rnd(i, 16)), 0.6f - w); }
        }
        fling(m, 31, 0, 0.6f, 1.8f, 1.8f, 4.3f, 3.4f, 0.72f, 11, e / 19, true);
        for (int i = 0; i < 6; i++) { float a = i * 1.05f, on = span(t, 28 + i * 0.4f, 31, 35, 43.5f); puff(m, i + 3, t, sin(a) * 3.3f, 0.4f, 1.6f + cos(a) * 3.3f, 0.7f, on * 0.8f, 0); }
    }

    // ------------------------------------------------------------------ Boulder Toss
    private static final Props.Model[] QUARTERS = {StoneModels.QUARTER0, StoneModels.QUARTER1, StoneModels.QUARTER2, StoneModels.QUARTER3};
    private static final float SPOT = 8, LAND = 17;
    /** Club and shield stand beside him, both arms are in the ground and it bulges. Out comes a boulder as big as a cart with the lawn still on it, and on the lawn a mole hill with its owner. He holds it over his head, throws it in a high heavy arc; it lands and splits into four glowing quarters that roll apart. The mole jumps for it and digs itself in. */
    private static void boulder(MagicMesh m, float t) {
        if (t <= 0 || t >= 46) return;
        if (t > 1.6f && t < 39.4f) { float set = jump((t - 1.6f) / 1.6f), off = 1 - smooth((t - 38.4f)); turn(0.4f, 0, 0.06f); put(m, StoneModels.CLUB, -1.15f, -0.5f * (1 - set), -0.25f, off); turn(-0.5f, -0.16f, 0.05f); put(m, StoneModels.SHIELD, 1.05f, -0.6f * (1 - set), -0.35f, off); puff(m, 4, t, -1.1f, 0.2f, -0.1f, 0.5f, span(t, 1.4f, 2.2f, 3, 7) * 0.8f, 0); puff(m, 5, t, 1.0f, 0.2f, -0.1f, 0.5f, span(t, 1.4f, 2.2f, 3, 7) * 0.8f, 0); }
        // the place where it was in the ground: it bulges, cracks, and stays behind as a hole with a torn edge
        float bulge = smooth(t / 4), out = ease((t - 4.4f) / 4.1f), heal = smooth((t - 31) / 9), hz = 1.55f;
        if (t < 5.4f) { turn(0.3f * sin(t * 3) * 0.06f, 0, 0.03f * sin(t * 4)); put(m, StoneModels.HILL, 0, -0.1f, hz, 2.6f * bulge * (1 - clamp(t - 4.4f))); }
        for (int i = 0; i < 6; i++) { float a = TAU * i / 6 + 0.2f; crack(m, i, sin(a) * 0.3f, hz + cos(a) * 0.3f, sin(a + 0.2f) * 2.1f, hz + cos(a + 0.2f) * 2.1f, 0.42f, smooth((t - 1) / 3.5f), 1 - smooth((t - 6) / 5)); }
        if (t > 4) {
            bed(m, 0, hz, 1.5f, smooth((t - 4) / 1.5f) * (1 - heal));
            for (int i = 0; i < 7; i++) { float a = TAU * (i + 0.4f * rnd(i, 3)) / 7, up = jump((t - 4.4f) / 3) * (1 - smooth((t - 29 - rnd(i, 5) * 2) / 7)); if (up <= 0.02f) continue; turn(a, 0.7f, 0.3f * (rnd(i, 4) - 0.5f)); put(m, CLODS[i % 2], sin(a) * 1.45f, -0.8f + 0.8f * up, hz + cos(a) * 1.45f, 0.62f + 0.2f * rnd(i, 6)); }
            fling(m, 41, 0, 0.3f, hz, 0.9f, 1.9f, 1.5f, 0.34f, 10, (t - 4.4f) / 13, true);
        }
        for (int i = 0; i < 7; i++) { float a = TAU * i / 7; puff(m, i, t, sin(a) * (1.3f + 0.7f * out), 0.35f, hz + cos(a) * (1.2f + 0.7f * out), 0.55f + 0.4f * out, span(t, 2.5f + 0.2f * i, 5, 7, 14) * 0.85f, 0.2f); }
        // the boulder
        float f = clamp((t - 12.4f) / (LAND - 12.4f)), hold = clamp((t - 8.5f) / 3), split = t - LAND;
        float x = 0, y, z, spin = 0;
        if (t < 12.4f) { y = mix(-1.25f, 3.22f, out) - 0.22f * smooth(hold) + 0.03f * sin(t * 2.2f) * hold; z = mix(hz, 0.05f, smooth(out)) - 0.25f * smooth(hold); spin = -0.12f * smooth(hold); }
        else { y = mix(3.0f, 0.95f, f) + 2.9f * 4 * f * (1 - f); z = mix(-0.2f, SPOT, f); spin = -0.12f + 4.2f * f * f * 0.5f + 0.9f * f; }
        if (t > 4.2f && split < 0) {
            m.hold(Math.max(0, z)); turn(0.5f, spin, 0.04f * sin(t * 1.7f)); for (Props.Model q : QUARTERS) put(m, q, x, y, z, 1);
            put(m, StoneModels.LAWN, x, y, z, 1); put(m, StoneModels.HILL, x + ux * 1.18f, y + uy * 1.18f, z + uz * 1.18f, 0.95f);
            float peek = jump((t - 8.4f) / 1.8f) - 0.35f * span(t, 12, 12.6f, 13, 14); float o = 1.25f + 0.42f * peek, bx = ux * o, by = uy * o, bz = uz * o; float look = 0.8f * sin((t - 9) * 1.1f) * clamp(13 - t);
            if (peek > 0) { turn(0.5f + look + (t > 12.4f ? 0.5f : 0), spin * (t > 12.4f ? 1 : 0.6f), 0); put(m, StoneModels.MOLE, x + bx, y + by, z + bz, 0.95f); }
            for (int i = 0, n = 6; i < n; i++) { float e = frac(t * 0.13f + i / (float) n), w = i * 2.1f, on = t < 12.4f ? smooth((t - 4.5f) / 2) : 1; turn(w, e * 5, w); put(m, BITS[i % 3], x + 1.0f * sin(w), y - 1.0f - 2.6f * e * e, z + 1.0f * cos(w) - (t > 12.4f ? 1.4f * e : 0), 0.24f * on * (1 - e)); }      // earth that runs out of it
            if (f > 0) for (int i = 1; i < 5; i++) { float g = f - 0.10f * i; if (g > 0) puff(m, i, t, 0.25f * sin(i * 2), mix(3.0f, 0.95f, g) + 11.6f * g * (1 - g), mix(-0.2f, SPOT, g), 0.95f - 0.12f * i, 0.62f - 0.10f * i, 0); }
            m.hold(-1);
        }
        if (t > 11) { float sh = 0.9f * smooth((t - 11) / 5) * (split < 0 ? 1 : 0); m.sign(SOFT, false, 0, 0.05f, Math.max(z, 1), 0, 1, 0, 1.5f + 0.5f * f, 0, alpha(0xFF20160E, 0.55f * sh)); }
        if (split < 0) return;
        // it lands
        m.hold(SPOT); float e = split, end = smooth((t - 34) / 9);
        bed(m, 0, SPOT, 2.6f * ease(e / 2.5f), 1 - smooth((t - 37) / 7));
        for (int i = 0; i < 8; i++) { float a = TAU * i / 8 + 0.1f; crack(m, i + 2, 0.3f * sin(a), SPOT + 0.3f * cos(a), 3.4f * sin(a + 0.15f), SPOT + 3.4f * cos(a + 0.15f), 0.6f, ease(e / 3), 1 - smooth((t - 25) / 8)); }
        glow(m, 0, 1.1f, SPOT, 3.6f, clamp(e * 3 + 0.4f) * (1 - smooth((e - 1.5f) / 6)));
        for (int i = 0; i < 4; i++) {                                            // the four quarters roll apart and lie with the hot side up
            float qx = i < 2 ? 0.7071f : -0.7071f, qz = i % 2 == 0 ? 0.7071f : -0.7071f, g = ease(e / 9), d = 2.05f * g, h = 1.25f * sin(clamp(e / 4.2f) * PI) + 0.35f * sin(clamp((e - 4.2f) / 3) * PI), tip = 0.95f * ease(e / 7) + 0.08f * sin(e * 1.3f) * clamp((12 - e) / 6) * clamp(e / 5), c = cos(tip), s = sin(tip), out2 = 0.5f * g;
            // tipped away from the middle: the axis lies across the way it rolls
            ux = qx * s; uy = c; uz = qz * s; float ax = qz, az = -qx, bx = qx * c, by = -s, bz = qz * c; sx = ax * qz + bx * qx; sy = by * qx; sz = az * qz + bz * qx;
            float cool = 0.62f * smooth((t - 25 - i) / 9); put(m, QUARTERS[i], qx * d, 0.72f + h - 0.10f * g - 1.5f * end, SPOT + qz * d, 1, cool * 0.6f, 0xFF4A382C, 0);
            glow(m, qx * (d - 0.35f), 0.9f + h, SPOT + qz * (d - 0.35f), 0.95f, (1 - smooth((t - 24 - i) / 9)) * clamp(e) * 0.8f);
        }
        turn(0.4f + e * 0.05f, e * 0.22f * clamp((9 - e) / 3 + 0.6f), 0.2f); float lawn = clamp(e / 9); put(m, StoneModels.LAWN, -0.5f * lawn, 1.15f + 7.5f * lawn * (1 - lawn) - 1.1f * lawn, SPOT - 0.9f * lawn, 0.95f * (1 - 0.35f * lawn), 0, 0, smooth((t - 25) / 5));
        float j = clamp(e / 9), dig = smooth((t - 27) / 3), hop = 1 - smooth((t - 41) / 4); if (dig < 1) { turn(1.2f + 2 * j, 2.6f * smooth((j - 0.35f) * 2), 0); put(m, StoneModels.MOLE, 2.5f * j, 1.9f + 7.6f * j * (1 - j) - 1.75f * j - 0.5f * dig, SPOT - 1.6f * j, 1.25f); }      // the mole
        float hill = jump((t - 26) / 3) * hop; turn(0.8f, 0, 0); put(m, StoneModels.HILL, 2.5f, -0.1f, SPOT - 1.6f, 1.1f * hill); if (t > 25.5f && t < 34) fling(m, 9, 2.5f, 0.2f, SPOT - 1.6f, 0.1f, 0.8f, 0.9f, 0.16f, 6, (t - 25.5f) / 8.5f, false);
        float w = clamp(e / 15); if (e > 0 && w < 1) for (int i = 0, n = m.some(24, 12); i < n; i++) { boolean over = i % 2 == 0; float o = ease(w), a = TAU * (i + 0.5f * rnd(i, 17)) / n, q = (over ? 1.0f : 1.7f) + 1.9f * o * (0.8f + 0.4f * rnd(i, 15)); puff(m, i, t, sin(a) * q, over ? 0.9f + 1.5f * o * rnd(i, 14) : 0.4f, SPOT + cos(a) * q, (0.8f + 0.7f * o) * (0.7f + 0.6f * rnd(i, 13)), clamp(e * 1.4f) * clamp((1 - w) * 1.9f), 1 - 1.5f * w); }
        fling(m, 51, 0, 0.8f, SPOT, 0.8f, 3.6f, 2.6f, 0.62f, 14, e / 18, true);
        m.hold(-1);
    }

    // ------------------------------------------------------------------ Shield Bash
    /** How far the game has carried him: the dash starts as it lands (tick 7.5) and runs out after nine more. What stays on the ground slides back by this. */
    private static float ran(float t) { float u = 1 - clamp((t - 7.5f) / 9.5f); return 7 * (1 - u * u); }
    /** The shield is set down and becomes a whole piece of canyon wall with a tree on top. He puts his shoulder to it and pushes it along like a snow plough: the earth rolls up before it in a thick curl and falls away to both sides, a furrow stays behind. At the end the piece breaks down in its layers. */
    private static void bash(MagicMesh m, float t) {
        if (t <= 0 || t >= 34) return;
        float up = smooth((t - 1.2f) / 5.6f), wz = 1.95f + 0.05f * sin(t * 2.3f) * clamp(t - 7), push = smooth((t - 7) / 1.5f), go = ran(t), run = push * (1 - smooth((t - 15) / 4)), end = smooth((t - 22) / 8), shake = 0.035f * sin(t * 5) * run;
        if (up > 0 && end < 1) {
            float s = 0.42f + 0.58f * up, low = -3.4f * (1 - up) * (1 - up); turn(shake, -0.10f * push * (1 - end), shake); put(m, StoneModels.WALL, 0, low + 0.03f * sin(t * 4) * run - 1.6f * end * end, wz, s, 0, 0, end);
            float late = 0.24f * sin((t - 8) * 0.9f) * clamp((t - 7.5f) / 2) * clamp((30 - t) / 14) - 0.30f * run; turn(shake, late * 0.6f, shake + 0.05f * sin(t * 0.8f)); float ty = low + 3.40f * s; put(m, StoneModels.TREE, 0, ty - 3.40f * s - 1.9f * end, wz + 0.05f, s, 0, 0, smooth((t - 23) / 5));
        }
        for (int i = 0; i < 8; i++) { float a = TAU * i / 8; puff(m, i, t, sin(a) * 1.9f * (0.5f + 0.5f * up), 0.3f, wz + cos(a) * 1.0f - go, 0.7f + 0.2f * rnd(i, 3), span(t, 0.8f + 0.2f * i, 3, 6.5f, 12) * 0.9f, 0); }
        // the curl of earth: up the face of the wall, over, and forward, wider and lower to the sides
        float curl = smooth((t - 6.8f) / 3) * (1 - smooth((t - 19) / 6));
        if (curl > 0.02f) {
            int n = 8, k = 9; float front = wz + 0.95f;
            for (int i = 0; i <= n; i++) for (int j = 0; j <= k; j++) {
                float u = i / (float) n * 2 - 1, v = j / (float) k, side = u * u, r = (1.20f - 0.38f * side) * (0.35f + 0.65f * curl) * (1 + 0.06f * sin(i * 2.1f + t * 1.3f)), g = -1.5f + 4.9f * v, rr = r * (1 - 0.42f * v * v), cx = 2.15f * u * (1 + 0.10f * v), cz = front + r * 0.92f - 0.75f * side, cy = r * 0.96f;
                float py = cy + rr * sin(g), pz = cz - rr * cos(g) * (g < -1.5f + 0.01f ? 1 : 1); if (j == 0) { py = 0.02f; pz = cz + 0.9f * r; }
                float shade = 0.55f + 0.5f * v; int c = 0xFF000000 | (int) (255 * Math.min(1, shade)) << 16 | (int) (245 * Math.min(1, shade)) << 8 | (int) (235 * Math.min(1, shade));
                m.node(cx, Math.max(0.02f, py), pz, (2 + 60 * i / (float) n) / 256f, (98 + 60 * fold(v * 1.6f - go * 0.42f)) / 256f, c);
            }
            m.net(KIT_STONE, false, k + 1);
            for (int i = 0; i < 7; i++) { float u = (i - 3) / 3f; turn(i * 1.3f, 1.2f + go * 1.6f + i, 0.3f * i); put(m, CLODS[i % 2], 1.9f * u, 2.25f * curl * (1 - 0.35f * u * u) + 0.12f * sin(go * 3 + i), front + 0.45f - 0.6f * u * u, 0.52f * curl); }      // lumps of lawn that ride on it
        }
        // thrown to both sides: clods and dust, and the furrow with its two banks that stays
        if (t > 7.5f) {
            float gone = 1 - smooth((t - 26) / 7.5f), back = -0.6f - go * 1f, a0 = wz - go, len = go; int n = 7;
            for (int i = 0; i <= n; i++) for (int j = 0; j < 4; j++) { float z = a0 + len * i / n, w = 1.5f * gone * (i == 0 ? 0.6f : 1) * (1 + 0.06f * sin(i * 2.7f)); m.node((j < 2 ? -1 : 1) * (j == 0 || j == 3 ? w : 0.7f * w), j == 0 || j == 3 ? 0.10f : 0.05f, z, (2 + 60 * j / 3f) / 256f, (98 + 60 * fold(i * 0.55f)) / 256f, j == 0 || j == 3 ? 0xFFE8DCD4 : 0xFF8E7A6E); }
            m.net(KIT_STONE, false, 4);
            for (int i = 0; i < 18; i++) {
                float w = 0.45f + i * 0.40f, when = 7.5f + 9.5f * (1 - (float) Math.sqrt(Math.max(0, 1 - Math.min(w / 7, 1)))); float e = t - when; if (e <= 0) continue; int g = i % 2 * 2 - 1; float fl = clamp(e / 6), d = 1.6f + (0.55f + 0.9f * rnd(i, 21)) * ease(e / 6), h = 1.5f * (0.6f + 0.7f * rnd(i, 22)) * 4 * fl * (1 - fl), s = (0.52f + 0.34f * rnd(i, 23)) * clamp(e * 2) * (1 - smooth((t - 25 - 3 * rnd(i, 24)) / 6));
                turn(i * 1.7f + fl * 2, 0.8f + 4.5f * fl, g * 0.4f); put(m, i % 3 == 2 ? BITS[i % 2] : CLODS[i / 2 % 2], g * d, 0.05f + 0.7f * (1 - fl) * clamp(e) + h, wz + 0.9f + w - go - 0.5f, s);
                if (i % 2 == (i / 2) % 2) puff(m, i, t, g * (d + 0.3f), 0.4f + 0.4f * h, wz + 0.4f + w - go, 0.75f + 0.5f * fl, clamp(e) * clamp((11 - e) / 7) * 0.9f, 0);
            }
        }
        for (int i = 0; i < 9; i++) { float u = (i - 4) / 4f, on = run * (0.75f + 0.25f * sin(t * 2 + i)); puff(m, i, t, 2.4f * u, 0.45f + 0.5f * frac(t * 0.21f + i * 0.37f), wz + 2.55f - 0.9f * u * u, 0.62f + 0.3f * rnd(i, 25), on * 0.92f, 0); }
        // the blow itself, as it gets going
        float hit = clamp((t - 7.4f) / 7); if (hit > 0 && hit < 1) { glow(m, 0, 1.3f, wz + 1.4f, 3.2f, (1 - hit) * (1 - hit) * 0.9f); fling(m, 61, 0, 0.9f, wz + 1.6f, 1.2f, 3.2f, 2.8f, 0.7f, 13, hit, true); }
        // it comes down in its layers
        float fall = clamp((t - 21.5f) / 11); if (fall > 0 && fall < 1) { for (int i = 0; i < 13; i++) { float a = i * 2.4f, h = 3.3f * rnd(i, 31), e = clamp((t - 21.5f - 2.2f * (1 - h / 3.3f)) / 6), d = 0.6f + 1.5f * e * rnd(i, 32); if (e <= 0) continue; turn(a + e, 3 * e * rnd(i, 33), a); put(m, BITS[i % 5 == 4 ? 0 : 1], sin(a) * (0.5f + d), Math.max(0.2f, h * (1 - e * e)), wz + cos(a) * d * 0.8f, (0.9f + 0.4f * rnd(i, 34)) * (1 - smooth((t - 28 - 2 * rnd(i, 35)) / 4))); } for (int i = 0; i < 9; i++) { float a = TAU * i / 9; puff(m, i, t, sin(a) * (1.1f + 1.3f * fall), 0.5f + 1.1f * rnd(i, 36) * (1 - fall), wz + cos(a) * (0.8f + 0.9f * fall), 0.9f + 0.7f * fall, clamp(fall * 6) * clamp((1 - fall) * 2) * 0.95f, 0); } }
    }

    // ------------------------------------------------------------------ Stonewall Bellow
    /** Where his two elbows are at every tick (tools: Tips). */
    private static final float[] ARMS = {/*bellow*/ -0.46f, 0.70f, 0.10f, 0.46f, 0.71f, 0.17f, -0.48f, 0.70f, 0.07f, 0.48f, 0.71f, 0.14f, -0.52f, 0.71f, -0.00f, 0.52f, 0.71f, 0.07f, -0.59f, 0.74f, -0.10f, 0.59f, 0.73f, -0.02f, -0.65f, 0.79f, -0.18f, 0.65f, 0.77f, -0.11f, -0.71f, 0.85f, -0.25f, 0.71f, 0.83f, -0.18f, -0.75f, 0.91f, -0.29f, 0.75f, 0.87f, -0.22f, -0.76f, 0.93f, -0.30f, 0.76f, 0.89f, -0.23f, -0.76f, 0.93f, -0.30f, 0.76f, 0.89f, -0.23f, -0.76f, 0.93f, -0.30f, 0.76f, 0.89f, -0.23f, -0.76f, 0.93f, -0.30f, 0.76f, 0.89f, -0.23f, -0.76f, 0.93f, -0.30f, 0.76f, 0.89f, -0.23f, -0.76f, 0.93f, -0.30f, 0.76f, 0.89f, -0.23f, -0.76f, 0.93f, -0.30f, 0.76f, 0.89f, -0.23f, -0.79f, 0.91f, -0.26f, 0.79f, 0.87f, -0.20f, -0.86f, 0.87f, -0.15f, 0.85f, 0.84f, -0.11f, -0.86f, 0.87f, -0.15f, 0.85f, 0.84f, -0.11f, -0.86f, 0.87f, -0.15f, 0.85f, 0.84f, -0.11f, -0.86f, 0.87f, -0.15f, 0.85f, 0.84f, -0.11f, -0.86f, 0.87f, -0.15f, 0.85f, 0.84f, -0.11f, -0.86f, 0.87f, -0.15f, 0.85f, 0.84f, -0.11f, -0.86f, 0.87f, -0.15f, 0.85f, 0.84f, -0.11f, -0.86f, 0.87f, -0.15f, 0.85f, 0.84f, -0.11f, -0.86f, 0.87f, -0.15f, 0.85f, 0.84f, -0.11f, -0.86f, 0.87f, -0.15f, 0.85f, 0.84f, -0.11f, -0.86f, 0.87f, -0.15f, 0.85f, 0.84f, -0.11f, -0.84f, 0.85f, -0.14f, 0.83f, 0.82f, -0.10f, -0.78f, 0.80f, -0.10f, 0.78f, 0.79f, -0.06f, -0.70f, 0.76f, -0.03f, 0.71f, 0.76f, 0.00f, -0.63f, 0.74f, 0.04f, 0.65f, 0.75f, 0.06f, -0.60f, 0.74f, 0.07f, 0.62f, 0.75f, 0.09f, -0.60f, 0.74f, 0.07f, 0.62f, 0.75f, 0.09f, -0.60f, 0.74f, 0.07f, 0.62f, 0.75f, 0.09f, -0.60f, 0.74f, 0.07f, 0.62f, 0.75f, 0.09f, -0.60f, 0.74f, 0.07f, 0.62f, 0.75f, 0.09f, -0.60f, 0.74f, 0.07f, 0.62f, 0.75f, 0.09f, -0.60f, 0.74f, 0.07f, 0.62f, 0.75f, 0.09f, -0.60f, 0.74f, 0.07f, 0.62f, 0.75f, 0.09f, -0.60f, 0.74f, 0.07f, 0.62f, 0.75f, 0.09f, -0.60f, 0.74f, 0.07f, 0.62f, 0.75f, 0.09f, -0.60f, 0.74f, 0.07f, 0.62f, 0.75f, 0.09f, -0.60f, 0.74f, 0.07f, 0.62f, 0.75f, 0.09f, -0.60f, 0.74f, 0.07f, 0.62f, 0.75f, 0.09f, -0.60f, 0.74f, 0.07f, 0.62f, 0.75f, 0.09f, -0.62f, 0.75f, 0.09f, 0.64f, 0.76f, 0.11f, -0.70f, 0.82f, 0.18f, 0.72f, 0.84f, 0.19f, -0.67f, 0.79f, 0.14f, 0.69f, 0.81f, 0.16f, -0.61f, 0.75f, 0.08f, 0.63f, 0.76f, 0.10f, -0.59f, 0.74f, 0.07f, 0.61f, 0.75f, 0.09f, -0.56f, 0.72f, 0.07f, 0.58f, 0.74f, 0.11f, -0.52f, 0.71f, 0.08f, 0.53f, 0.72f, 0.13f, -0.48f, 0.70f, 0.09f, 0.48f, 0.71f, 0.16f, -0.46f, 0.70f, 0.10f, 0.46f, 0.71f, 0.17f};
    private static final float ARCH = 0.80f, AX = -0.25f, AZ = -2.35f;
    /** One deep breath, the cracks in his breast light up; behind him a natural arch grows out of the ground, the wind hole of a canyon. He roars and the arch roars with him: three thick shells of pressed dust roll out of the hole one after the other, each wider, small stones dancing on them, and dust runs outward on every side. Then a crust of stone closes round breast, shoulders and arms and stays a while. */
    private static void bellow(MagicMesh m, float t) {
        if (t <= 0 || t >= 52) return;
        float up = clamp((t - 1.5f) / 9.5f), rise = 1 - (1 - up) * (1 - up) * (1 + 0.5f * up), sink = smooth((t - 37) / 12), roar = span(t, 14, 15.2f, 24, 28);
        if (up > 0 && sink < 1) { turn(ARCH + 0.012f * sin(t * 4.4f) * (roar + (up < 1 ? 0.6f : 0)), 0, 0.010f * sin(t * 5.1f) * roar); put(m, StoneModels.ARCH, AX, -6.2f * (1 - rise) - 6.6f * sink * sink, AZ, 1); }
        for (int s = -1; s < 2; s += 2) for (int i = 0; i < 4; i++) { float a = i * 1.57f + s, fx = AX + s * 2.75f * cos(ARCH), fz = AZ - s * 2.75f * sin(ARCH); puff(m, i + s + 1, t, fx + sin(a) * 1.15f, 0.45f, fz + cos(a) * 1.15f, 0.95f, Math.max(span(t, 1.5f + 0.4f * i, 5, 11, 17), span(t, 37, 40, 46, 51.5f)) * 0.92f, 0); }
        // the breath: dust is drawn into the hole, the breast glows
        float in = span(t, 4, 8, 12.5f, 14.5f); if (in > 0) for (int i = 0; i < 9; i++) { float e = frac(t * 0.10f + i * 0.31f), a = i * 2.4f, d = 5.2f * (1 - e * e); puff(m, i, t, sin(a) * d * 0.7f, 1.7f + cos(a) * d * 0.4f * 0.7f, 0.6f + d * 0.75f, 0.34f + 0.3f * (1 - e), in * clamp(e * 4) * clamp((1 - e) * 5) * 0.75f, 0); }
        glow(m, 0, 1.15f, 0.32f, 0.62f + 0.5f * roar, Math.max(smooth((t - 3) / 9) * (1 - smooth((t - 15) / 2)) * (0.8f + 0.2f * sin(t * 1.2f)), roar * 0.8f)); glow(m, 0, 1.85f, 0.75f, 1.1f, roar * (0.7f + 0.3f * sin(t * 3)));
        // three shells of sound
        for (int k = 0; k < 3; k++) {
            float e = (t - 14 - 3.6f * k) / 14; if (e <= 0 || e >= 1) continue; float o = 1 - (1 - e) * (1 - e), D = 0.9f + 4.3f * o, zo = -0.1f + 2.6f * o, open = 0.92f - 0.05f * k, on = clamp(e * 9) * clamp((1 - e) * 2.4f), th = 0.85f - 0.12f * k; int body = alpha(blend(DUST, FOOT, 0.35f), on), lit = alpha(blend(SAND, DUST, 0.6f), on), low = alpha(blend(FOOT, EMBER, 0.6f * (1 - e)), on);
            // the front face, the outer rim, the hollow back: a thick bowl, open in the middle, its bulge ahead
            m.ring(cos(0.20f) * D - th * 0.5f, sin(0.20f) * D * 0.9f, alpha(low, 0.55f)); m.ring(cos(0.22f) * D, sin(0.24f) * D, body); m.ring(cos(open * 0.66f) * D, sin(open * 0.70f) * D, lit); m.ring(cos(open) * D * 0.99f, sin(open) * D * 1.06f, lit); m.ring(cos(open * 1.06f) * D - th * 0.55f, sin(open * 1.05f) * D * 1.07f, body); m.ring(cos(open) * D - th, sin(open) * (D - th), low); m.ring(cos(open * 0.6f) * D - th * 1.02f, sin(open * 0.6f) * (D - th), low);
            m.turned(SIGN_STONE, false, 0, 1.75f, zo, 0, 0.10f, 1, 18, 2, 0.235f, 0.008f, t * 0.015f * (k % 2 * 2 - 1), 0.05f, EVEN);
            for (int i = 0; i < 6; i++) { float a = TAU * i / 6 + t * 0.05f + k, r = sin(open) * D * 1.05f, y = 1.75f + 0.1f * D + cos(a) * r; if (y < 0.1f) continue; turn(a + t * 0.6f, t * 0.8f, i); put(m, BITS[(i + k) % 3], sin(a) * r, y + 0.16f * sin(t * 2.4f + i * 2), zo + cos(open) * D + 0.12f * cos(t * 2 + i), (0.34f + 0.30f * rnd(i + 8 * k, 41)) * on); puff(m, i, t, sin(a + 0.3f) * r, 1.75f + 0.1f * D + cos(a + 0.3f) * r, zo + cos(open) * D - 0.3f, 0.35f + 0.5f * o, on * 0.75f, 0); }
        }
        // and all round him along the ground
        float w = clamp((t - 14.4f) / 17); if (w > 0 && w < 1) { float o = ease(w); for (int i = 0, n = m.some(23, 14); i < n; i++) { float a = TAU * (i + 0.6f * rnd(i, 43)) / n, r = 1.6f + 6.0f * o * (0.85f + 0.25f * rnd(i, 44)); puff(m, i, t, sin(a) * r, 0.35f + 0.5f * rnd(i, 45), cos(a) * r, 0.6f + 0.85f * o * (0.6f + 0.6f * rnd(i, 46)), clamp(w * 9) * clamp((1 - w) * 2) * 0.92f, 0.3f - w); } }
        glow(m, 0, 1.9f, 1.6f, 3.2f, span(t, 13.8f, 15, 15.6f, 20) * 0.9f);
        // the crust
        float gone = smooth((t - 44.5f) / 5);
        if (t > 25 && gone < 1) for (int i = 0; i < 6; i++) {
            float e = clamp((t - 25.5f - 0.8f * i) / 4.5f); if (e <= 0) continue; float j = jump(e), far = (1 - e) * (1 - e), spin = 2.4f * far; int s = i % 2 * 2 - 1, o = s < 0 ? 0 : 3; float s0 = 0.5f + 0.5f * e, ex = at(ARMS, t, 6, o), ey = at(ARMS, t, 6, o + 1), ez = at(ARMS, t, 6, o + 2);
            if (i < 2) { turn((i == 0 ? 0 : PI) + spin, 0, 0); put(m, StoneModels.BREAST, 0, 1.34f - 1.3f * far + 0.02f * j, 0, 0.94f * s0, 0, 0, gone); }
            else if (i < 4) { turn((s > 0 ? 0 : PI) + spin, 0, 0); put(m, StoneModels.SHOULDER, s * (0.43f + 0.8f * far), 1.36f - 1.2f * far, 0, 1.12f * s0, 0, 0, gone); }
            else { float bx = s * 0.34f, by = 1.34f, x = bx + (ex - bx) * 0.42f, y = by + (ey - by) * 0.42f, z = ez * 0.42f; along(bx - ex, by - ey, -ez, spin + 0.5f); put(m, StoneModels.CUFF, x + s * 0.8f * far, y - 0.9f * far, z, 0.96f * s0, 0, 0, gone); }
            puff(m, i, t, s * 0.8f, 0.4f, 0.4f * sin(i), 0.5f, span(t, 25.5f + 0.8f * i, 27 + 0.8f * i, 29 + 0.8f * i, 34 + 0.8f * i) * 0.6f, 0);
        }
        fling(m, 71, 0, 1.3f, 0, 0.5f, 1.4f, 0.8f, 0.24f, 10, (t - 44.5f) / 7.2f, false);
    }
}
