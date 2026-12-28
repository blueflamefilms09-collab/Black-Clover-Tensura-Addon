package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * The seven attacks of the Granite Warden: hewn stone, gold and amethyst built solid ({@link GraniteModels}, from Blender) and set in dust, chiselled light and breath.
 * The poses are in docs/owner/art/follower_rework/granite_warden/effects; the moments here follow them. Render thread only, nothing is allocated while drawing.
 */
final class GraniteMoves {
    private GraniteMoves() {}

    static final java.util.Set<String> MOVES = java.util.Set.of("granite_quarry_blow", "granite_runaway_millstone", "granite_keystone_drop", "granite_purple_vein", "granite_lions_greeting", "granite_the_old_road", "granite_lion_of_the_mountain");
    private static final int WHITE = 0xFFFFFFFF, CREAM = 0xFFFFF2CC, GOLD = 0xFFFFC44A, AMBER = 0xFFF09A24, BRONZE = 0xFF7A4A12, VIOLET = 0xFF9A54F4, LILAC = 0xFFD2A8FF, PLUM = 0xFF4A1C8C, DUST = 0xFFB4A89E, EARTH = 0xFF6E5440, SHADE = 0xFF241C22, HILL = 0xFF7DB050;
    private static final float TAU = 6.2832f, PI = 3.1416f;

    static boolean draw(String move, MagicMesh m, float t) {
        switch (move) {
            case "granite_lion_of_the_mountain" -> lion(m, t);
            case "granite_quarry_blow" -> quarry(m, t);
            case "granite_runaway_millstone" -> millstone(m, t);
            case "granite_keystone_drop" -> keystone(m, t);
            case "granite_purple_vein" -> vein(m, t);
            case "granite_lions_greeting" -> greeting(m, t);
            case "granite_the_old_road" -> road(m, t);
            default -> { return false; }
        }
        return true;
    }

    // ------------------------------------------------------------------ small parts all of them use
    /** The way a thing is turned: side, up and front, set by {@link #turn}. */
    private static float sx, sy, sz, ux, uy, uz, fx, fy, fz;
    /** Yaw to its left (+x), pitch = the nose goes up, roll round the way it looks. */
    private static void turn(float yaw, float pitch, float roll) {
        float c = cos(pitch), a = cos(yaw), b = sin(yaw); fx = b * c; fy = sin(pitch); fz = a * c;
        float x = a, z = -b, vx = fy * z, vy = fz * x - fx * z, vz = -fy * x, p = cos(roll), q = sin(roll);
        sx = x * p + vx * q; sy = vy * q; sz = z * p + vz * q; ux = vx * p - x * q; uy = vy * p; uz = vz * p - z * q;
    }
    /** A solid thing as {@link #turn} left it; what lies under the ground is cut off as far as it stands upright. */
    private static void put(MagicMesh m, Props.Model d, float x, float y, float z, float scale, float hot, int light) {
        if (y + d.high * scale < 0 && uy > 0.8f) return;
        Props.thing(m, KIT_GRANITE, d, x, y, z, ux, uy, uz, sx, sy, sz, scale, uy > 0.8f ? -y / (scale * uy) : -99, 99, 0.8f, hot, light, 0);
    }
    /** The same, moved by a place in its own directions. */
    private static void put(MagicMesh m, Props.Model d, float x, float y, float z, float a, float b, float c, float scale, float hot, int light) {
        put(m, d, x + (sx * a + ux * b + fx * c) * scale, y + (sy * a + uy * b + fy * c) * scale, z + (sz * a + uz * b + fz * c) * scale, scale, hot, light);
    }
    /** The lion's head with its mane, the jaw open by {@code open} (0..1): the middle of the skull is at x y z. */
    private static void beast(MagicMesh m, float x, float y, float z, float yaw, float pitch, float roll, float scale, float open, float hot, int light) {
        turn(yaw, pitch, roll * 0.6f); put(m, GraniteModels.MANE, x, y, z, 0, 0, -0.1f, scale, hot, light);
        turn(yaw, pitch, roll); put(m, GraniteModels.HEAD, x, y, z, scale * 1.08f, hot, light);
        float jx = x + (ux * -0.36f + fx * 0.55f) * scale, jy = y + (uy * -0.36f + fy * 0.55f) * scale, jz = z + (uz * -0.36f + fz * 0.55f) * scale;
        turn(yaw, pitch - 0.62f * open, roll); put(m, GraniteModels.JAW, jx, jy, jz, scale * 1.08f, hot, light);
    }

    /** A puff of dust: soft, see-through, slowly turning; every second one has a haze round it, so that many of them melt into one. */
    private static void puff(MagicMesh m, int k, float t, float x, float y, float z, float half, int argb, float on) {
        if (on <= 0.02f) return;
        y = Math.max(y, half * 0.95f);
        on = Math.min(1, on * 1.45f); half *= 1.25f;
        if (k % 2 == 0) m.sprite(SOFT, false, x, y, z, half * 1.35f, 0, alpha(blend(argb, SHADE, 0.12f), 0.62f * on));
        m.sprite(SMOKE, false, x, y, z, half, k * 1.9f + t * (k % 2 == 0 ? 0.03f : -0.025f), alpha(argb, on));
    }
    /** Dust that rolls out low over the ground from a place; {@code e} 0..1. */
    private static void roll(MagicMesh m, float t, int salt, float x, float z, float from, float far, float high, int many, float e, float on) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, n = m.some(many, many / 2); i < n; i++) { float a = TAU * i / n + rnd(i, salt), q = from + (far - from) * ease(e) * (0.7f + 0.4f * rnd(i, salt + 1)); puff(m, i, t, x + cos(a) * q, 0.12f + high * e * rnd(i, salt + 2), z + sin(a) * q, 0.20f + (0.35f + 0.3f * rnd(i, salt + 3)) * high * (0.4f + e), blend(DUST, EARTH, 0.4f * rnd(i, salt + 4)), on * 0.75f * (1 - e) * clamp(e * 9)); }
    }
    /** Pieces that are thrown up from a place, turn over and fall; chips of stone, and clods with turf on them when {@code earth}. */
    private static void debris(MagicMesh m, float t, int salt, float x, float y, float z, float wide, float far, float up, float size, int many, float e, boolean earth) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0; i < many; i++) {
            float a = i * 2.4f + salt, q = 0.35f + 0.65f * rnd(i, salt), d = wide + far * q * e, h = y * (1 - e * e) + up * (0.5f + 0.5f * rnd(i, salt + 1)) * 4 * e * (1 - e), s = size * (0.6f + 0.6f * rnd(i, salt + 2)) * clamp((1 - e) * 4);
            turn(a + e * 5, e * 7 * (rnd(i, salt + 3) - 0.3f), i); put(m, earth && i % 3 != 2 ? GraniteModels.CLOD : GraniteModels.CHIP, x + cos(a) * d, Math.max(0.06f, h), z + sin(a) * d, s, 0, 0);
        }
    }
    /** Sparks that fly off a point and fall. */
    private static void sparks(MagicMesh m, int n, int salt, float x, float y, float z, float far, float up, float e, int warm) {
        if (e <= 0 || e >= 1) return;
        float left = 1 - e;
        for (int i = 0; i < n; i++) {
            float a = i * 2.4f + salt, q = 0.35f + 0.65f * rnd(i, salt), d = far * q * ease(e), h = up * (0.4f + 0.6f * rnd(i, salt + 1)), c = cos(a), s = sin(a), dv = h * (1 - 2 * e) * 0.35f;
            m.streak(SPARK, true, x + c * d, y + h * 4 * e * (1 - e) + 0.05f, z + s * d, c * 0.35f * left * q, dv, s * 0.35f * left * q, 0.10f * left + 0.03f, alpha(warm, 0.7f * left), alpha(i % 3 == 0 ? CREAM : warm, left));
        }
    }
    /** A value that slides through moments: rows of tick, 0 = softly or 1 = like a blow, value. The same sums as at() in gr.py. */
    private static float key(float t, float[] k) {
        if (t <= k[0]) return k[2];
        for (int i = 3; i < k.length; i += 3) if (t < k[i]) { float f = (t - k[i - 3]) / (k[i] - k[i - 3]); f = k[i + 1] > 0 ? (float) Math.pow(clamp(f), 2.2) : smooth(f); return mix(k[i - 1], k[i + 2], f); }
        return k[k.length - 1];
    }
    /** A grey that keeps the colours of the sheet and only makes them lighter or darker. */
    private static int grey(float k, float on) { int v = Math.max(0, Math.min(255, (int) (255 * k))); return (int) (255 * clamp(on)) << 24 | v << 16 | v << 8 | v; }

    // ------------------------------------------------------------------ Lion of the Mountain
    private static final float LZ = -2.5f, SIG = 5.7f, SIGZ = 0.4f;
    private static final float[] CUT = {4, 0, 0, 6.5f, 0, 0.05f, 9.5f, 0, 0.30f, 10.6f, 0, 0.33f, 13.4f, 0, 0.62f, 14.6f, 0, 0.65f, 18.5f, 0, 1};
    private static final float[] RISE = {14, 0, -7.9f, 17, 0, -7.1f, 20.5f, 0, -3.6f, 22, 0, -3.1f, 26, 0, 0.12f, 27.5f, 0, 0, 66, 0, 0, 69, 0, -0.5f, 80, 0, -8.2f};
    private static final float[] FRIENDS = {2.0f, 1.4f, -2.0f, 1.2f};
    /** Forelegs: how far they are lifted (0 = they lie), then how far the elbow is out. */
    private static final float[] LIFT = {24, 0, 0, 27.2f, 0, 1, 30, 1, 0, 31.5f, 0, 0.05f, 33, 0, 0};
    private static final float[] SWELL = {11, 0, 0, 19, 0, 1.0f, 27, 0, 0.62f, 40, 0, 0.42f, 64, 0, 0.42f, 74, 0, 1.15f, 81.5f, 0, 0};
    private static final float[] TORN = {16, 0, 0, 21, 0, 0.62f, 27, 0, 0.80f, 65, 0, 0.80f, 73.5f, 0, 0};

    /** Three blows with the hammer, and with each a third of the mountain's own square is cut into the ground. Behind them the turf bulges and tears, a lion of living rock comes up out of it, shakes the earth out of its mane, lifts both paws and lays them round everyone; it breathes light over them. At the end the grass closes over it again and the hill goes down. */
    private static void lion(MagicMesh m, float t) {
        if (t >= 82) return;
        float cut = key(t, CUT), broken = clamp((t - 38) / 13), oy = key(t, RISE), lift = key(t, LIFT), out = clamp((t - 14) / 3);
        // the sigil: a dark groove, and the light that stands in it
        if (cut > 0 && broken < 1) {
            float beat = 0.80f + 0.20f * sin(t * 0.35f), born = clamp(1 - (t - 30) / 6) * clamp((t - 29.5f) * 2);
            m.sign(SIGN_GRANITE, false, 0, 0.03f, SIGZ, 0, -1, 0, SIG * 1.004f, 0, alpha(SHADE, 0.85f * smooth(cut * 1.1f - 0.1f) * (1 - broken)));
            m.sigil(SIGN_GRANITE, 0, 0.05f, SIGZ, 0, -1, 0, SIG, 0, -0.012f, cut, broken, alpha(blend(AMBER, CREAM, 0.6f * born), 0.80f * beat), alpha(blend(VIOLET, CREAM, 0.12f + 0.5f * born), 0.85f * beat));
            for (int k = 0; k < 2; k++) { float pen = clamp(cut * 1.5f - 0.25f * k) * 1.2f; if (pen <= 0 || pen >= 1) continue;             // where the invisible chisel stands: chips and a breath of dust
                float a = TAU * pen * (k == 0 ? 1 : -1), r = (k == 0 ? 0.9f : 0.7f) * SIG, x = cos(a) * r, z = SIGZ + sin(a) * r;
                for (int i = 0; i < 4; i++) { float e = frac(t * 0.19f + i * 0.25f); puff(m, i, t, x + (rnd(i, 3) - 0.5f) * 0.5f, 0.1f + 0.5f * e, z + (rnd(i, 4) - 0.5f) * 0.5f, 0.14f + 0.30f * e, DUST, 0.5f * (1 - e)); if (i < 3) { turn(i + t, t, 0); put(m, GraniteModels.CHIP, x + cos(i * 2.1f + 1) * 0.7f * e, 0.08f + 2.2f * e * (1 - e), z + sin(i * 2.1f + 1) * 0.7f * e, 0.34f * (1 - e * 0.6f), 0, 0); } }
            }
        }
        for (int b = 0; b < 3; b++) { float at = b == 0 ? 6.5f : b == 1 ? 10.4f : 14.4f, e = (t - at) / 7; if (e <= 0 || e >= 1) continue; m.light(-0.74f, 0.12f, 1.34f, 1.1f * (1 - e), GOLD, 0.8f * (1 - e)); sparks(m, 8, b * 7, -0.74f, 0.05f, 1.34f, 1.3f, 0.8f, e, GOLD); roll(m, t, b, -0.74f, 1.34f, 0.2f, 1.2f, 0.4f, 7, e, 0.8f); }
        hill(m, t, key(t, SWELL), key(t, TORN));
        if (oy > -7.8f) beastBody(m, t, oy, lift);
        // earth and stones fall off it while it comes up and shakes itself
        float up = span(t, 15, 18, 24, 27);
        if (up > 0) for (int i = 0, n = m.some(16, 8); i < n; i++) { float a = i * 2.4f, q = 2.6f + 1.3f * rnd(i, 21), e = frac(t * 0.10f + rnd(i, 22)); puff(m, i, t, cos(a) * q * (0.9f + 0.4f * e), 0.3f + 1.6f * e, LZ - 1 + sin(a) * q * 1.1f * (0.9f + 0.4f * e), 0.45f + 0.75f * e, blend(DUST, EARTH, 0.5f * rnd(i, 23)), 0.62f * up * (1 - e) * clamp(e * 6)); }
        debris(m, t, 3, 0, 1.6f, LZ - 1, 2.2f, 2.6f, 2.6f, 1.3f, 11, (t - 17) / 9, true);
        debris(m, t, 8, 0, 5.6f, LZ + 0.4f, 1.6f, 3.4f, 1.2f, 1.1f, 12, (t - 24.5f) / 10, true);
        // the paws come down
        for (int s = -1; s <= 1; s += 2) { roll(m, t, 40 + s, s * 2.35f, 2.2f, 0.3f, 2.4f, 0.9f, 7, (t - 29.8f) / 9, 1); debris(m, t, 50 + s, s * 2.35f, 0, 2.0f, 0.5f, 1.8f, 1.1f, 0.9f, 3, (t - 29.8f) / 8, true); }
        breath(m, t);
        // the hill goes down: a last roll of dust
        roll(m, t, 60, 0, LZ - 0.8f, 2.8f, 4.6f, 0.9f, 20, (t - 71) / 10.5f, 0.75f);
    }

    /** The lion without its breath, {@code oy} over the place where it sits. */
    private static void beastBody(MagicMesh m, float t, float oy, float lift) {
        float shake = span(t, 23.5f, 25, 27, 29.5f), wag = shake * sin((t - 23.5f) * 2.3f), in = 0.5f - 0.5f * cos(TAU * (t - 33) / 16), hold = span(t, 31, 35, 62, 68), end = smooth((t - 66) / 9), calm = hold * in, LZ = GraniteMoves.LZ - 1.9f * smooth((t - 65) / 7);
        turn(0, -0.02f * calm, 0.05f * wag); put(m, GraniteModels.TRUNK, 0, oy + 0.05f * calm, LZ, 1, 0.8f * end, HILL);
        float yaw = 0.42f * wag + hold * 0.20f * sin((t - 33) * 0.11f), pitch = -0.16f * hold + 0.30f * span(t, 20, 25, 28, 31) - 0.10f * calm + 0.35f * end, hy = 5.80f + oy + 0.10f * calm - 0.5f * end;
        beast(m, 0.12f * wag, hy, LZ + 0.85f + 0.06f * calm, yaw, pitch, 0.30f * wag, 1.0f, Math.max(0.9f * span(t, 21, 24, 28, 31), hold * (0.10f + 0.45f * (1 - in))), 0.8f * end, HILL);
        for (int s = -1; s <= 1; s += 2) {
            float ex = s * (2.30f - 0.15f * lift), ey = 0.55f + 1.75f * lift + oy, ez = LZ + 1.15f - 0.1f * lift, qx = s * 1.45f, qy = 2.95f + oy, qz = LZ + 0.15f, dx = ex - qx, dy = ey - qy, dz = ez - qz, l = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
            // the upper leg: its -y goes from the shoulder to the elbow
            float vx = -dx / l, vy = -dy / l, vz = -dz / l, k = vx, ax = 1 - k * vx, ay = -k * vy, az = -k * vz, al = (float) Math.sqrt(ax * ax + ay * ay + az * az);
            sx = ax / al; sy = ay / al; sz = az / al; ux = vx; uy = vy; uz = vz; fx = sy * uz - sz * uy; fy = sz * ux - sx * uz; fz = sx * uy - sy * ux;
            Props.thing(m, KIT_GRANITE, GraniteModels.UPPER, qx, qy, qz, ux, uy, uz, sx, sy, sz, 1.12f, -(qy) / (1.12f * Math.max(0.3f, uy)), 99, 1, 0.8f * end, HILL, 0);
            turn(s * (-0.10f + 0.36f * lift), 0.85f * lift, 0); put(m, GraniteModels.FORE, ex, ey, ez, 1, 0.8f * end, HILL);
        }
        // its eyes
        float lit = span(t, 23, 25, 62, 68) * (0.75f + 0.25f * in); turn(yaw, pitch, 0.30f * wag);
        if (lit > 0) for (int s = -1; s <= 1; s += 2) { float x = 0.12f * wag + sx * s * 0.55f + ux * 0.24f + fx * 1.2f, y = hy + sy * s * 0.55f + uy * 0.24f + fy * 1.2f, z = LZ + 0.85f + sz * s * 0.55f + uz * 0.24f + fz * 1.2f; m.sprite(SOFT, true, x, y, z, 0.62f, 0, alpha(VIOLET, 0.75f * lit)); m.sprite(SPARK, true, x, y, z, 0.42f, 0.4f, alpha(LILAC, 0.8f * lit)); }
    }

    private static final float HZ = -3.9f;
    /** How high the ground stands {@code k} of the way to the hill's foot (0 middle, 1 foot), rounded like a loaf, with lumps that belong to the place. */
    private static float swell(float k, float a, float high, float torn) {
        float d = 0.5f + 0.5f * cos(PI * clamp(k)); d = (float) Math.pow(d, 0.72);
        return high * d * 2.9f * (1 - 0.45f * torn) * (1 + 0.16f * sin(a * 3 + 1 + k * 5) + 0.10f * sin(a * 7 + k * 9 + 2));
    }
    /** The ground that bulges behind them: turf, torn open in the middle down to the earth. {@code high} 0..1, {@code torn} 0..1 = how wide the hole is. */
    private static void hill(MagicMesh m, float t, float high, float torn) {
        if (high <= 0.01f) return;
        int n = m.some(20, 12); float R1 = 4.3f * smooth(high * 3), hole = 0.86f * torn, lip = torn > 0.02f ? Math.min(0.97f, hole + 0.05f + 0.20f * clamp(torn * 2)) : 0;
        for (int o = 0; o < 2; o++) {                                              // turf outside, and the earth it is torn from
            if (o == 1 && lip <= 0) continue;
            int rows = o == 0 ? 6 : 4;
            for (int j = 0; j < rows; j++) for (int i = 0; i <= n; i++) {
                float f = j / (rows - 1f), a = TAU * i / n, rag = lip * (1 + 0.16f * (rnd(i % n, 72) - 0.5f)), k = o == 0 ? mix(rag, 1, f) : mix(hole, rag, f), r = k * R1 * (1 + 0.10f * sin(a * 5 + 1) * k), h = swell(k, a, high, torn), h1 = swell(k + 0.08f, a, high, torn), steep = clamp((h - h1) / (0.08f * Math.max(1, R1)));
                if (o == 1 && j == 0) h += 0.5f * high * (rnd(i % n, 74) - 0.2f); if (o == 1 && j == rows - 1) h -= 0.05f;
                float x = cos(a) * r, z = sin(a) * r * 0.86f, light = 0.80f + 0.26f * steep * (cos(a) * 0.5f - sin(a) * 0.75f) + 0.14f * (1 - steep) + 0.12f * (rnd(i % n + j * 17 + o * 5, 73) - 0.5f);
                m.node(x, o == 0 && j == rows - 1 ? -0.03f : 0.02f + h, HZ + z, (o == 0 ? 0.25f : 0.75f) + 0.048f * x, 0.875f + 0.028f * z, grey(light, 1));
            }
            m.net(KIT_GRANITE, false, n + 1);
        }
        float crack = span(t, 12, 17, 18, 21);                                      // light in the cracks before it opens
        if (crack > 0) for (int i = 0; i < 7; i++) for (int o = 0; o < 2; o++) {
            for (int q = 0; q <= 9; q++) { float f = q / 9f, a = i * 0.9f + 0.34f * sin(f * 6 + i * 2.2f) * f, k = 0.05f + 0.72f * f * smooth((t - 12) / 5); m.point(cos(a) * k * R1, 0.10f + swell(k, a, high, torn) * 1.02f, HZ + sin(a) * k * R1 * 0.86f, (o == 0 ? 0.34f : 0.09f) * (1 - 0.8f * f), alpha(o == 0 ? VIOLET : LILAC, crack * (o == 0 ? 0.55f : 1))); }
            m.ribbon(SOFT, true, 0, 0.5f);
        }
    }

    /** What the lion breathes out: warm violet light that comes down out of its mouth, runs along the inside of both paws round everybody and rises again; every friend stands in a little of it. */
    private static void breath(MagicMesh m, float t) {
        float on = span(t, 31.5f, 36, 60, 69); if (on <= 0) return;
        float mx = 0, my = 5.15f, mz = LZ + 2.2f;
        for (int i = 0, n = m.some(5, 4); i < n; i++) for (int o = 0; o < 2; o++) {      // long soft veils: down from the mouth, out to both sides, along the paws, and up again in front
            float s = i % 2 == 0 ? 1 : -1, wide = 0.9f + 1.0f * rnd(i, 81), head = clamp((t - 32 - 3 * rnd(i, 82)) / 12);
            for (int q = 0; q <= 10; q++) {
                float f = q / 10f, x = s * wide * smooth((f - 0.12f) * 1.8f) * (1 - 0.45f * smooth((f - 0.75f) * 4)) + 0.16f * sin(t * 0.16f + i * 2 + f * 5), y = mix(my, 0.55f + 0.5f * rnd(i, 83), smooth(f * 1.9f)) + 1.3f * smooth((f - 0.72f) * 3.4f), z = mz + (0.6f + 3.4f * smooth((f - 0.15f) * 1.2f));
                float run = 0.45f + 0.55f * (0.5f + 0.5f * sin(f * 8 - t * 0.5f + i * 1.7f));
                m.point(x, y, z, (o == 0 ? 0.40f + 0.62f * smooth(f * 1.6f) : 0.16f + 0.34f * f) * (1 - 0.5f * smooth((f - 0.75f) * 4)), alpha(o == 0 ? blend(VIOLET, 0xFFFF9050, 0.15f + 0.45f * rnd(i, 84)) : blend(LILAC, 0xFFFFD0A0, rnd(i, 84)), on * run * clamp((head - f) * 6) * clamp(f * 7) * smooth((1 - f) * 3) * (o == 0 ? 0.46f : 0.24f)));
            }
            m.ribbon(SOFT, o == 1, 0, 0.5f);
        }
        for (int i = 0, n = m.some(22, 12); i < n; i++) {
            float e = frac(t * 0.045f + i / (float) n), a = i * 2.4f, r = 0.12f + 2.0f * smooth(e * 1.5f - 0.15f), y = mix(my, 0.65f, smooth(e * 2)) + 0.7f * smooth(e * 3 - 2), life = clamp((t - 32) / 22 / Math.max(0.05f, e) * 1.4f);
            m.sprite(SMOKE, false, mx + sin(a) * r, y, mix(mz + 0.3f, 1.2f, smooth(e * 1.6f)) + cos(a) * r * 0.7f, 0.30f + 0.80f * smooth(e * 1.5f), a + t * 0.02f, alpha(blend(0xFFB88CF8, 0xFFFFC09A, rnd(i, 86)), 0.62f * on * life * sin(PI * e)));
        }
        m.light(mx, my, mz, 0.9f, VIOLET, 0.55f * on);
        for (int p = 0, n = m.places < 0 ? 1 + FRIENDS.length / 2 : 1 + Math.min(4, m.places); p < n; p++) {
            float x = p == 0 ? 0 : m.places < 0 ? FRIENDS[p * 2 - 2] : m.place[p * 3 - 3], y = p == 0 || m.places < 0 ? 0 : m.place[p * 3 - 2], z = p == 0 ? 0 : m.places < 0 ? FRIENDS[p * 2 - 1] : m.place[p * 3 - 1];
            m.sprite(SOFT, false, x, y + 1.0f, z, 1.5f, 0, alpha(VIOLET, 0.34f * on)); m.sprite(SOFT, true, x, y + 0.9f, z, 1.0f, 0, alpha(0xFFFFB070, 0.16f * on));
            for (int i = 0; i < 5; i++) { float e = frac(t * 0.05f + i * 0.2f + p * 0.13f), a = i * 1.26f + t * 0.06f; m.sprite(SPARK, true, x + cos(a) * 0.75f, y + 0.2f + 1.9f * e, z + sin(a) * 0.75f, 0.15f, a, alpha(i % 2 == 0 ? GOLD : LILAC, on * sin(PI * e))); }
        }
    }

    // ------------------------------------------------------------------ Quarry Blow
    private static final float[] SPLIT = {-1.32f, 0, 0.10f, -0.02f, 1.36f, 0, 1.44f, 1.15f, 1.12f, 2.12f, 0.30f, 2.62f, -0.72f, 2.44f, -1.42f, 1.62f};
    private static final Props.Model[] WEDGE = {GraniteModels.WEDGE0, GraniteModels.WEDGE1, GraniteModels.WEDGE2, GraniteModels.WEDGE3, GraniteModels.WEDGE4, GraniteModels.WEDGE5, GraniteModels.WEDGE6, GraniteModels.WEDGE7};
    /** Which place in the fan each wedge flies to (-1 far right .. 1 far left): the left ones go left, the lower ones between them. */
    private static final float[] FAN = {-0.45f, 0.18f, 0.72f, 1.0f, 0.45f, -0.12f, -0.72f, -1.0f}, FAR = {4.6f, 5.4f, 4.7f, 5.9f, 6.9f, 7.2f, 6.7f, 5.7f};
    private static final float QX = -0.55f, QZ = 2.35f, CY = 1.35f;

    /** A stamp, and a slab stands up out of the ground; two taps, and gold runs along the lines where the stone wants to break. The blow: it opens like a flower, and eight long wedges fly out point first and bury themselves in a fan. */
    private static void quarry(MagicMesh m, float t) {
        if (t >= 36) return;
        float up = t < 2 ? 0 : 1 - (float) Math.pow(1 - clamp((t - 2) / 3), 2.6), oy = -2.75f * (1 - up), gone = smooth((t - 29) / 6);
        if (t > 1.8f && t < 12) {
            float jolt = 0.02f * (span(t, 5.7f, 5.8f, 5.9f, 6.6f) + span(t, 7.7f, 7.8f, 7.9f, 8.6f)) * sin(t * 9);
            for (int i = 0; i < 8; i++) { turn(0, 0, 0); put(m, WEDGE[i], QX, oy, QZ + jolt, 1, 0, 0); }
            // the lines: the first tap finds the way, the second one opens it
            float a = smooth((t - 6) / 1.7f) * 0.55f, b = smooth((t - 8) / 1.9f), draw = Math.max(a, b), blaze = smooth((t - 9.5f) / 2.4f);
            if (draw > 0) for (int s = -1; s <= 1; s += 2) for (int i = 0; i < 8; i++) for (int o = 0; o < 2; o++) {
                for (int q = 0; q <= 4; q++) { float f = q / 4f * draw * 0.96f, w = 0.05f * sin(q * 2.1f + i) * (q % 4 == 0 ? 0 : 1); m.point(QX + SPLIT[i * 2] * f + w, oy + CY + (SPLIT[i * 2 + 1] - CY) * f + w, QZ + s * 0.45f, o == 0 ? 0.11f + 0.12f * blaze : 0.030f + 0.020f * blaze, alpha(o == 0 ? AMBER : GOLD, (o == 0 ? 0.55f : 1) * clamp((draw * 4 - q) + 1))); }
                m.blade(o == 0 ? SOFT : RIBBON, true, o == 0 ? 0 : 1, 0.5f, sin(i * 0.8f), cos(i * 0.8f), 0);
            }
            if (t > 6) m.light(QX, CY + oy, QZ - 0.4f, 0.45f + 0.8f * blaze, GOLD, 0.7f * draw);
        }
        // it comes up: turf is pushed aside
        debris(m, t, 5, QX, 0.2f, QZ, 1.0f, 1.3f, 1.1f, 0.8f, 7, (t - 2) / 8, true);
        roll(m, t, 6, QX, QZ, 0.9f, 1.9f, 0.6f, 12, (t - 2) / 8, 0.9f);
        for (int k = 0; k < 2; k++) sparks(m, 6, k * 5, -0.74f, CY, 2.0f, 0.8f, 0.4f, (t - (k == 0 ? 6 : 8)) / 4, GOLD);
        if (t < 12) return;
        for (int i = 0; i < 8; i++) {
            float mx = (SPLIT[i * 2] + SPLIT[(i * 2 + 2) % 16]) / 2, my = (SPLIT[i * 2 + 1] + SPLIT[(i * 2 + 3) % 16]) / 2, dx = -mx, dy = CY - my, l = (float) Math.sqrt(dx * dx + dy * dy), gx = mx * 0.6f, gy = CY + (my - CY) * 0.6f;
            dx /= l; dy /= l;
            float land = 3.0f + 0.32f * FAR[i], e = clamp((t - 12) / land), run = 1 - (1 - e) * (1 - e) * 0.7f - 0.3f * (1 - e), side = FAN[i] * 0.66f, k = smooth(e * 2.4f), dip = mix(-0.25f, 0.75f + 0.25f * rnd(i, 91), e * e);
            // the point goes first; its flat side stands on edge a little, every one its own way
            float tx = sin(side) * cos(dip), ty = -sin(dip), tz = cos(side) * cos(dip), roll = (rnd(i, 92) - 0.5f) * 2.4f, hx = cos(side), hz = -sin(side), vx = ty * hz, vy = tz * hx - tx * hz, vz = -ty * hx, ex = hx * cos(roll) + vx * sin(roll), ey = vy * sin(roll), ez = hz * cos(roll) + vz * sin(roll);
            float Fx = mix(dx, tx, k), Fy = mix(dy, ty, k), Fz = mix(0.05f, tz, k), n = 1 / (float) Math.sqrt(Fx * Fx + Fy * Fy + Fz * Fz); Fx *= n; Fy *= n; Fz *= n;
            float Ex = mix(-dy, ex, k), Ey = mix(dx, ey, k), Ez = mix(0.02f, ez, k), p = Ex * Fx + Ey * Fy + Ez * Fz; Ex -= p * Fx; Ey -= p * Fy; Ez -= p * Fz; n = 1 / Math.max(0.05f, (float) Math.sqrt(Ex * Ex + Ey * Ey + Ez * Ez)); Ex *= n; Ey *= n; Ez *= n;
            float L = mix(1, 1.42f, k), W = mix(1, 0.88f, k); Fx *= L; Fy *= L; Fz *= L; Ex *= W; Ey *= W; Ez *= W;                    // longer and narrower than in the slab, and thicker with it: side x up is its depth
            sx = Fx * dx - Ex * dy; sy = Fy * dx - Ey * dy; sz = Fz * dx - Ez * dy; ux = Fx * dy + Ex * dx; uy = Fy * dy + Ey * dx; uz = Fz * dy + Ez * dx; fx = sy * uz - sz * uy; fy = sz * ux - sx * uz; fz = sx * uy - sy * ux;
            float size = 1, X = mix(QX + gx, sin(side) * FAR[i], run), Z = mix(QZ, cos(side) * FAR[i], run), Y = mix(gy, 0.42f, e) + (1.0f + 0.5f * rnd(i, 93)) * 4 * e * (1 - e) * 0.55f - 1.5f * gone, shiver = e >= 1 ? 0.10f * sin((t - 12 - land) * 3.5f) * clamp(1 - (t - 12 - land) / 3) : 0;
            ux += shiver * sx; uy += shiver * sy; uz += shiver * sz;
            Props.thing(m, KIT_GRANITE, WEDGE[i], X - (sx * gx + ux * gy) * size, Y - (sy * gx + uy * gy) * size, Z - (sz * gx + uz * gy) * size, ux, uy, uz, sx, sy, sz, size, -99, 99, 0.8f, 0.22f * (1 - clamp((t - 12) / 3)), GOLD, 0);
            // a comb of dust and gold behind it while it flies
            float air = clamp((t - 12) * 2) * (1 - clamp((t - 12 - land) / 5));
            if (air > 0) for (int o = 0; o < 2; o++) {
                for (int q = 0; q <= 6; q++) { float f = q / 6f, r = Math.max(0, run * (1 - f * 0.85f)), g = clamp(e * (1 - f * 0.85f)); m.point(mix(QX + gx, sin(side) * FAR[i], r), mix(gy, 0.42f, g) + (1.0f + 0.5f * rnd(i, 93)) * 2.2f * g * (1 - g), mix(QZ, cos(side) * FAR[i], r), o == 0 ? 0.30f * (1 - 0.6f * f) * (1 + (t - 12) * 0.06f) : 0.09f * (1 - f), alpha(o == 0 ? DUST : GOLD, air * (1 - f) * (o == 0 ? 0.6f : 0.9f * (1 - e * 0.6f)))); }
                m.ribbon(o == 0 ? SMOKE : RIBBON, o == 1, 1.2f, i * 0.3f);
            }
            float b = (t - 12 - land) / 9; roll(m, t, 20 + i, X, Z, 0.1f, 0.9f, 0.6f, 5, b, 0.95f); if (i % 2 == 0) debris(m, t, 30 + i, X, 0, Z, 0.1f, 0.8f, 0.9f, 0.7f, 2, b, true);
            if (gone > 0) puff(m, i, t, X, 0.25f, Z, 0.35f + 0.4f * gone, DUST, 0.7f * gone * (1 - gone) * 4 * 0.8f);
        }
        // the blow itself: gold, chips and a bank of dust that rolls out under the wedges
        float e = (t - 12) / 6;
        m.light(QX, CY, QZ - 0.3f, 1.7f * (1 - e), GOLD, clamp(1 - e)); sparks(m, 12, 3, QX, CY, QZ, 2.2f, 0.9f, e, GOLD); debris(m, t, 11, QX, CY, QZ, 0.3f, 2.4f, 0.8f, 0.8f, 7, (t - 12) / 9, false);
        for (int i = 0, n = m.some(34, 14); i < n; i++) { float a = (rnd(i, 95) - 0.5f) * 1.5f, q = rnd(i, 96), g = clamp((t - 12 - 1.5f * q) / 15), r = 2.0f + (1.4f + 3.8f * q) * ease(g); puff(m, i, t, QX * (1 - g) + sin(a) * r, 0.25f + 0.75f * g * rnd(i, 97), cos(a) * r, 0.35f + 0.85f * g, blend(DUST, EARTH, 0.35f * rnd(i, 98)), 0.75f * clamp(g * 8) * (1 - g)); }
    }

    // ------------------------------------------------------------------ Runaway Millstone
    private static final float MZ = 2.3f;
    private static float rolled(float t) { float e = clamp((t - 9) / 17); return MZ + 11.8f * (1 - (float) Math.pow(1 - e, 1.9)); }

    /** A millstone comes up out of the ground on its edge, turf slides off it. A kick, and it runs: it presses one long track into the grass, jumps once over a stone, begins to wobble, and falls over. */
    private static void millstone(MagicMesh m, float t) {
        if (t >= 44) return;
        float x = -0.12f, up = clamp((t - 1.5f) / 5), rise = 1 - (float) Math.pow(1 - up, 2.2), z = rolled(t), spin = (z - MZ) / 1.5f - 0.12f * span(t, 6.5f, 7.5f, 8.4f, 9), hop = clamp((t - 15.2f) / 4.4f), high = 1.0f * 4 * hop * (1 - hop) + 0.16f * 4 * clamp((t - 19.6f) / 2) * (1 - clamp((t - 19.6f) / 2)), sink = smooth((t - 37) / 7);
        // the track: the turf is pressed in, its edges stand up
        float laid = Math.max(0, z - MZ), fade = 1 - smooth((t - 36) / 7.5f);
        if (laid > 0.1f && fade > 0) {
            int n = m.some(24, 12);
            for (int i = 0; i <= n; i++) { float f = i / (float) n, d = f * laid, zz = MZ + d, fly = span(d, 6.4f, 7.1f, 9.0f, 9.7f), w = (0.37f + 0.05f * sin(d * 3)) * fade * clamp(f * 8) * clamp((1 - f) * 12 + 0.3f) * (1 - fly);
                for (int k = 0; k < 4; k++) { boolean rim = k == 0 || k == 3; m.node(x + (k == 0 ? -w - 0.16f * (1 - fly) * fade : k == 1 ? -w : k == 2 ? w : w + 0.16f * (1 - fly) * fade), rim ? 0.015f : 0.05f + (k == 1 ? 0.03f : 0) * sin(d * 5), zz, 0.52f + 0.022f * d + 0.02f, 0.78f + 0.05f * k, grey(rim ? 0.95f : 0.62f, fly > 0.93f ? 0 : 1)); } }
            m.net(KIT_GRANITE, false, 4);
        }
        // the stone: it leans further and further, runs round on its edge once, and lies down
        float lean = 0.06f * sin(t * 0.9f) * clamp((t - 10) / 3) + 0.30f * smooth((t - 21) / 6) * sin((t - 21) * 1.05f) + (PI / 2) * (float) Math.pow(clamp((t - 28) / 5.2f), 2.4) - 0.10f * span(t, 33, 33.7f, 33.8f, 35) , yaw = 0.35f * smooth((t - 23) / 9), cl = cos(lean), sl = sin(lean);
        float ax = cl * cos(yaw), ay = sl, az = -cl * sin(yaw), bx = -sl * cos(yaw), by = cl, bz = sl * sin(yaw), gx = sin(yaw), gz = cos(yaw), cs = cos(spin), ss = sin(spin), centre = 1.5f * Math.abs(cl) + 0.375f * Math.abs(sl) + high - 3.2f * (1 - rise) - 0.95f * sink, lx = x - 1.5f * sl * cos(yaw) * clamp((t - 21) / 5);
        sx = ax; sy = ay; sz = az; ux = bx * cs + gx * ss; uy = by * cs; uz = bz * cs + gz * ss; fx = gx * cs - bx * ss; fy = -by * ss; fz = gz * cs - bz * ss;
        if (up > 0) Props.thing(m, KIT_GRANITE, GraniteModels.MILLSTONE, lx, centre, z, ux, uy, uz, sx, sy, sz, 1.25f, -99, 99, 0.8f, 0.10f + 0.12f * span(t, 5, 7, 24, 31), 0xFFFFD890, 0);
        // it wakes: gold light in the grooves runs outward while it stands
        float wake = span(t, 5, 7, 24, 31);
        if (wake > 0) for (int s = -1; s <= 1; s += 2) m.sprite(SOFT, true, lx + ax * s * 0.45f, centre, z + az * s * 0.45f, 0.78f, 0, alpha(AMBER, 0.55f * wake));
        // out of the ground
        debris(m, t, 12, x, 0.3f, MZ, 0.6f, 1.4f, 1.3f, 0.9f, 7, (t - 1.8f) / 9, true); roll(m, t, 13, x, MZ, 0.5f, 1.7f, 0.6f, 12, (t - 1.5f) / 9, 0.95f);
        for (int i = 0; i < 5; i++) { float e = clamp((t - 4 - i * 0.7f) / 4.5f); if (e <= 0 || e >= 1 || t < 4) continue; float a = (i - 2) * 0.45f; turn(i + e * 2, e * 3, i); put(m, GraniteModels.CLOD, x + (i % 2 == 0 ? 0.42f : -0.42f) * (0.5f + e), Math.max(0.05f, (centre + 1.5f * cos(a)) * (1 - e * e)), MZ + 1.5f * sin(a) * (1 + 0.3f * e), 0.9f * (1 - 0.6f * e), 0, 0); }
        // the kick
        sparks(m, 9, 4, x, 0.9f, MZ - 1.5f, 1.1f, 0.5f, (t - 9) / 5, GOLD); roll(m, t, 14, x, MZ - 0.6f, 0.2f, 1.6f, 0.8f, 9, (t - 9) / 8, 0.9f); { float e = clamp((t - 9) / 4); if (t > 9 && e < 1) m.light(x, 0.9f, MZ - 1.55f, 0.9f * (1 - e), GOLD, 1 - e); }
        // while it runs: dust and torn turf fly up behind it, and two long tails of dust hang in the air
        float fast = span(t, 9.5f, 11, 21, 28);
        if (fast > 0) {
            for (int s = -1; s <= 1; s += 2) for (int o = 0; o < 2; o++) {
                for (int q = 0; q <= 9; q++) { float f = q / 9f, zz = Math.max(MZ - 0.5f, z - 0.7f - f * 4.6f), w = 0.25f + 0.75f * f; m.point(x + s * w * (0.7f + 0.3f * o) + 0.12f * sin(zz * 2 + o), 0.25f + (0.9f - 0.5f * o) * f * (1.5f - f) + 0.6f * high * (1 - f), zz, 0.16f + 0.36f * f, alpha(o == 0 ? DUST : blend(DUST, EARTH, 0.6f), 0.60f * fast * smooth((1 - f) * 1.8f) * clamp(f * 6))); }
                m.ribbon(SMOKE, false, 1.5f, -t * 0.09f + s * 0.2f + o * 0.5f);
            }
            for (int i = 0, n = m.some(26, 12); i < n; i++) { float e = frac(t * 0.10f + i / (float) n), zz = rolled(t - e * 7) - 0.6f; if (zz < MZ) continue; puff(m, i, t, x + (rnd(i, 101) - 0.5f) * (0.6f + 1.6f * e), 0.2f + 0.9f * e * rnd(i, 102), zz, 0.20f + 0.55f * e, blend(DUST, EARTH, 0.5f * rnd(i, 103)), 0.75f * fast * (1 - e) * clamp(e * 7)); }
            for (int i = 0; i < 7; i++) { float e = frac(t * 0.14f + i / 7f), zz = rolled(t - e * 5) - 0.9f - e; if (zz < MZ) continue; turn(i + e * 6, e * 6, 0); put(m, i % 3 == 0 ? GraniteModels.CHIP : GraniteModels.CLOD, x + (rnd(i, 104) - 0.5f) * (0.5f + 2 * e), 0.1f + 3.6f * e * (1 - e) * (0.5f + rnd(i, 105)), zz, 0.55f * fast * (1 - 0.5f * e), 0, 0); }
        }
        // where it comes down after the jump, and where it falls
        float hit = rolled(19.6f); roll(m, t, 15, x, hit, 0.3f, 2.0f, 0.8f, 11, (t - 19.4f) / 8, 1); sparks(m, 9, 9, x, 0.1f, hit, 1.6f, 0.8f, (t - 19.4f) / 6, GOLD); debris(m, t, 16, x, 0, hit, 0.4f, 1.4f, 1.2f, 0.8f, 5, (t - 19.4f) / 8, true);
        roll(m, t, 17, lx, z, 0.9f, 2.7f, 1.0f, 16, (t - 32.9f) / 10, 1); debris(m, t, 18, lx, 0, z, 1.0f, 1.1f, 0.9f, 0.7f, 5, (t - 32.9f) / 8, true);
    }

    // ------------------------------------------------------------------ Keystone Drop
    private static final float KZ = 8, PIER = 2.4f, STEP = 0.34907f;
    private static final float[] SHUT = {8.6f, 0, 0, 13.2f, 1, 1}, DROP = {15.2f, 0, 0, 17.4f, 0, 0.16f, 20, 1, 1};

    /** Left and right of the spot hewn stones hop out of the ground and pile up into two leaning arms; they swing together into an arch, and the last stone, a lion's, sets itself on top. It wakes, slides out, and falls; and because it held everything, everything comes down after it, stone by stone. */
    private static void keystone(MagicMesh m, float t) {
        if (t >= 54) return;
        float shut = key(t, SHUT), open = 1.25f * (1 - shut) + 0.05f * span(t, 13, 13.6f, 13.7f, 15.4f), sink = smooth((t - 43.5f) / 10), end = 1.5f * sink, jar = 0.035f * span(t, 20, 20.2f, 21, 24) * sin(t * 7);
        for (int s = -1; s <= 1; s += 2) {
            for (int k = 0; k < 3; k++) {                                          // the piers
                float born = clamp((t - 0.6f - k * 1.1f) / 2.6f), y = 0.8f * k, fall = 30.2f - k * 1.5f + (s > 0 ? 0.5f : 0), e = k == 0 ? 0 : clamp((t - fall) / (1.6f + 0.6f * k)), out = 1 - smooth(born);
                if (born <= 0) continue;
                float cx = s * (2.1f + 1.5f * out + (0.9f + 0.5f * k) * smooth(e)), cy = mix(y - 1.4f * out + 2.4f * born * (1 - born), 0, e * e) + 0.4f, cz = KZ + (rnd(k, 111) - 0.5f) * 1.8f * smooth(e);
                turn(rnd(k * 2 + s, 112) * 0.5f * e + s * 1.2f * out, 0, -s * ((0.8f + 0.77f * k) * e * 0.98f + 0.5f * out)); put(m, GraniteModels.BLOCK, cx + jar, Math.max(0.40f, cy) - end - (born < 1 ? 0 : 0), cz, 0, -0.4f, 0, 1, 0, 0);
            }
            for (int k = 0; k < 4; k++) {                                          // the arm: k = 0 stands on the pier, 3 is next to the keystone
                float th = STEP * (4 - k), born = clamp((t - 3.4f - k * 1.15f - (s > 0 ? 0.3f : 0)) / 2.6f), out = 1 - smooth(born), a = -s * (th + open), px = s * 2.1f, qx = -s * 2.1f * cos(open), qy = 2.1f * sin(open);      // the middle of the circle, swung about the top of the pier
                if (born <= 0) continue;
                float cx = px + qx - sin(a) * 2.1f, cy = PIER + qy + cos(a) * 2.1f, start = 21.2f + (3 - k) * 1.9f + (s > 0 ? 0.8f : 0), h = cy - 0.5f, T = 1.25f * (float) Math.sqrt(Math.max(0.1f, h)), e = clamp((t - start) / T), hop = clamp((t - start - T) / 2.2f);
                float gx = s * (0.55f + 0.42f * (3 - k) + 0.4f * rnd(k, 113)), gz = KZ + (k % 2 == 0 ? 1 : -1) * (0.55f + 0.75f * rnd(k * 3 + s, 114)) * (s > 0 ? 1 : -1), pile = k == 1 ? 0.85f : 0.40f;
                float X = mix(cx, gx, smooth(e)) + s * 1.7f * out, Y = mix(cy, pile, e * e) + 0.35f * 4 * hop * (1 - hop) - (cy + 0.9f) * out * out + 1.6f * born * (1 - born), Z = mix(KZ, gz, smooth(e));
                turn(e * (rnd(k, 115) - 0.5f) * 1.6f, e * (rnd(k * 5 + s, 116) - 0.5f) * 2.4f, a + e * s * 1.1f * (0.6f + rnd(k, 117)) + s * 1.1f * out); put(m, GraniteModels.BOW, X + jar, Y - end, Z, 0, -2.1f, 0, 1, 0, 0);
                if (e >= 1) { float q = (t - start - T) / 7; roll(m, t, 120 + k * 2 + s, gx, gz, 0.2f, 1.1f, 0.6f, 5, q, 0.95f); }
            }
            float seam = span(t, 12.8f, 13.4f, 15, 20.5f);                       // gold runs through the joints when it closes
            if (seam > 0) for (int k = 0; k < 5; k++) for (int f = -1; f <= 1; f += 2) for (int o = 0; o < 2; o++) { float a = -s * (0.17453f + STEP * k), lit = seam * clamp((t - 12.8f) * 1.6f - (4 - k) * 0.6f); m.point(-sin(a) * 1.60f, PIER + cos(a) * 1.60f, KZ + f * 0.56f, o == 0 ? 0.16f : 0.045f, alpha(o == 0 ? AMBER : GOLD, lit * (o == 0 ? 0.6f : 1))); m.point(-sin(a) * 2.60f, PIER + cos(a) * 2.60f, KZ + f * 0.56f, o == 0 ? 0.16f : 0.045f, alpha(o == 0 ? AMBER : GOLD, lit * (o == 0 ? 0.6f : 1))); m.blade(o == 0 ? SOFT : RIBBON, true, o == 0 ? 0 : 1, 0.5f, cos(a), sin(a), 0); }
            for (int k = 0; k < 5; k++) { float b = (t - 0.8f - k * 1.6f) / 6; roll(m, t, 130 + k * 2 + s, s * (3.0f - 0.2f * k), KZ, 0.2f, 1.0f, 0.5f, 5, b, 0.85f); }
            debris(m, t, 140 + s, s * 3.2f, 0, KZ, 0.3f, 0.9f, 0.9f, 0.7f, 4, (t - 1) / 9, true);
        }
        // the keystone with the lion
        float drop = key(t, DROP), born = clamp((t - 9.6f) / 3.6f), y = PIER + 1.8f * (float) Math.pow(1 - born, 2) - 3.74f * drop, eyes = span(t, 13.5f, 15.5f, 22, 30), tilt = drop >= 1 ? 0.10f * smooth((t - 20) / 0.6f) : 0;
        if (born > 0) {
            float solid = clamp(born * 3); turn(0, -tilt, tilt * 0.8f); put(m, GraniteModels.KEYSTONE, jar, y - end - (drop >= 1 ? 0.18f : 0), KZ, solid, 0.8f * (1 - smooth((t - 12.5f) / 2)), GOLD);
            float hy = y + 2.32f - end - (drop >= 1 ? 0.18f : 0); beast(m, jar, hy, KZ - 0.62f, PI, tilt, 0, 0.44f * solid, 0.9f * span(t, 16, 18.6f, 24, 30), 0.8f * (1 - smooth((t - 12.5f) / 2)), GOLD);
            for (int s = -1; s <= 1; s += 2) m.sprite(SOFT, true, s * 0.25f, hy + 0.12f, KZ - 1.22f, 0.34f, 0, alpha(VIOLET, 0.9f * eyes));
            if (drop > 0.05f && t < 25) { float a = clamp((t - 17) / 1.5f) * (1 - clamp((t - 20) / 4.5f)); for (int i = 0; i < 6; i++) { float g = i * PI / 3 + 0.4f, r = 0.55f; for (int q = 0; q <= 4; q++) { float f = q / 4f; m.point(cos(g) * r * (1 + 0.5f * f) + 0.1f * sin(f * 6 + i), mix(y + 1.7f, PIER + 2.6f, f), KZ + sin(g) * r * (1 + 0.3f * f), 0.24f + 0.20f * f, alpha(i % 3 == 0 ? AMBER : DUST, a * (i % 3 == 0 ? 0.7f : 0.65f) * (1 - f) * clamp(f * 4 + 0.3f))); } m.ribbon(i % 3 == 0 ? FLAME : SMOKE, i % 3 == 0, 1, i * 0.3f - t * 0.04f); } }
        }
        // the hammer down here, the stone down there
        roll(m, t, 150, -0.74f, 1.32f, 0.2f, 1.0f, 0.4f, 6, (t - 20) / 7, 0.8f);
        float e = (t - 20) / 5; if (t > 20 && e < 1) m.light(0, 0.4f, KZ, 2.4f * (1 - e), GOLD, 1 - e);
        sparks(m, 14, 6, 0, 0.1f, KZ, 3.4f, 1.3f, (t - 20) / 7, GOLD); roll(m, t, 151, 0, KZ, 0.5f, 4.3f, 1.3f, 30, (t - 20) / 14, 1); debris(m, t, 152, 0, 0, KZ, 0.4f, 3.0f, 1.7f, 0.9f, 8, (t - 20) / 10, true);
        float cr = span(t, 19.9f, 20.6f, 27, 38);
        if (cr > 0) for (int i = 0, n = m.some(9, 6); i < n; i++) for (int o = 0; o < 2; o++) { float g = TAU * i / n + 0.4f * rnd(i, 153), len = (2.0f + 1.9f * rnd(i, 154)) * ease((t - 19.9f) / 2.5f); for (int q = 0; q <= 5; q++) { float f = q / 5f, w = 0.22f * sin(f * 6 + i * 2) * f; m.point(cos(g + w) * len * f, 0.05f + 0.01f * o, KZ + sin(g + w) * len * f, (o == 0 ? 0.20f : 0.09f) * (1 - f * 0.85f), alpha(o == 0 ? SHADE : AMBER, cr * (o == 0 ? 0.85f : 1 - clamp((t - 24) / 8)))); } m.blade(o == 0 ? SOFT : RIBBON, o == 1, o == 0 ? 0 : 1, 0.5f, -sin(g), 0, cos(g)); }
        roll(m, t, 155, 0, KZ, 0.8f, 3.2f, 0.7f, 14, (t - 43.5f) / 10.4f, 0.8f);
    }

    // ------------------------------------------------------------------ Purple Vein
    private static final int BRANCH = 7;
    private static final float[] SPOT = new float[2];
    /** A place on a vein: {@code r} blocks from the hammer along branch i; {@code fork} -1/1 = its side arm. Branch 0 is the one that lights up first. */
    private static void vein(int i, float r, float fork) {
        float a = i == 0 ? 1.42f : 1.42f + TAU * i / BRANCH + 0.62f * (rnd(i, 161) - 0.5f), bend = 0.30f * sin(r * 1.1f + i * 2.3f) * clamp(r / 1.5f), side = fork == 0 ? 0 : fork * 0.62f * Math.max(0, r - 2.1f) / Math.max(1, r); a += bend * 0.55f + side;
        SPOT[0] = -0.45f * clamp(1 - r / 3) + cos(a) * r; SPOT[1] = 1.25f * clamp(1 - r / 3) + sin(a) * r;
    }

    /** The ear to the ground, one light tap: a single vein lights up and is listened to. Then it runs, branching, out in every direction, and wherever it passes amethyst breaks out of the ground, highest at the ends. It rings, goes dark, and crumbles. */
    private static void vein(MagicMesh m, float t) {
        if (t >= 44) return;
        float dark = smooth((t - 26) / 7), pulse = 0.75f + 0.25f * sin(t * 1.9f) * clamp((t - 17) / 2) * (1 - dark);
        for (int k = 0; k < 2; k++) { float e = (t - (k == 0 ? 6 : 13)) / 6; if (e > 0 && e < 1) { m.light(-0.77f, 0.1f, 1.44f, (0.7f + 0.6f * k) * (1 - e), VIOLET, 1 - e); sparks(m, 5 + 4 * k, k, -0.77f, 0.08f, 1.44f, 0.9f, 0.5f, e, LILAC); } }
        float hear = span(t, 6, 7.5f, 9.8f, 12.5f);                                      // it glows under the turf while they listen; grit dances on it
        if (hear > 0) {
            vein(0, 1.2f, 0); m.sign(SOFT, true, SPOT[0], 0.05f, SPOT[1], 0, -1, 0, 1.5f + 0.25f * sin(t * 2), 0, alpha(VIOLET, 0.55f * hear));
            for (int i = 0; i < 6; i++) { float e = frac(t * 0.24f + i * 0.31f); vein(0, 0.4f + 0.42f * i, 0); turn(i, e * 5, i); put(m, GraniteModels.CHIP, SPOT[0] + 0.22f * (rnd(i, 167) - 0.5f), 0.05f + 1.5f * e * (1 - e), SPOT[1], 0.34f * hear, 0.35f, LILAC); }
            float e = frac((t - 6) / 2.2f); vein(0, 2.5f * e, 0); m.light(SPOT[0], 0.10f, SPOT[1], 0.55f, VIOLET, hear * (1 - e * 0.5f));
        }
        for (int i = 0; i < BRANCH; i++) {
            float listen = i == 0 ? 2.6f * ease((t - 6) / 4.2f) : 0, len = Math.max(listen, 5.0f * smooth((t - 9.2f - 0.35f * (i % 3)) / 4.6f)), on = 1 - smooth((t - 33) / 7);
            if (len > 0.05f && on > 0) for (int part = 0; part < 2; part++) {
                float from = part == 0 ? 0 : 2.1f, to = part == 0 ? len : Math.min(len, 4.1f), fork = part == 0 ? 0 : i % 2 == 0 ? 1 : -1; if (to <= from + 0.05f) continue;
                for (int o = part; o < 3; o++) {
                    int n = m.some(part == 0 ? 5 : 4, 3); float dirX = 0, dirZ = 0; vein(i, from, fork); float x0 = SPOT[0], z0 = SPOT[1]; vein(i, to, fork); dirX = SPOT[0] - x0; dirZ = SPOT[1] - z0;
                    for (int q = 0; q <= n; q++) { float f = q / (float) n, r = mix(from, to, f), beat = 0.55f + 0.45f * sin(r * 2.4f - t * 1.1f); vein(i, r, fork); float w = 1.35f * (i == 0 ? 1.9f - 0.9f * smooth((t - 11) / 4) : 1) * (1 - 0.55f * f) * (part == 0 ? 1 : 0.7f) * clamp(to - r + 0.15f) + 0.03f; m.point(SPOT[0], 0.03f + 0.012f * o, SPOT[1], (o == 0 ? 0.25f : o == 1 ? 0.34f : 0.075f) * w, alpha(o == 0 ? SHADE : o == 1 ? VIOLET : blend(LILAC, CREAM, 0.4f * beat), on * (o == 0 ? 0.9f : (1 - dark) * (o == 1 ? 0.7f : 0.65f + 0.35f * beat)))); }
                    m.blade(SOFT, o > 0, 0, 0.5f, -dirZ, 0, dirX);
                }
                if (len < 4.95f && part == 0 && t < 16) { vein(i, len, 0); m.light(SPOT[0], 0.12f, SPOT[1], 0.42f, LILAC, 0.9f); }
            }
            for (int k = 0; k < 4; k++) {                                          // two fans on the way, a tall group at the end, a small one on the side arm
                if (k == 0 && i % 2 == 1 || k == 3 && i % 3 != 1) continue;
                float r = k == 0 ? 1.75f : k == 1 ? 2.9f + 0.7f * rnd(i, 165) : k == 2 ? 4.3f + 0.7f * rnd(i, 166) : 3.9f, fork = k == 3 ? i % 2 == 0 ? 1 : -1 : 0, born = clamp((t - 9.6f - 0.35f * (i % 3) - r * 0.50f) / 2.2f), size = k == 0 ? 0.62f : k == 1 ? 0.95f : k == 2 ? 1.05f + 0.50f * rnd(i, 162) : 0.72f;
                if (born <= 0) continue;
                float grow = born < 1 ? 1.14f * smooth(born * 1.1f) : 1 + 0.14f * clamp(1 - (t - 9.6f - 0.35f * (i % 3) - r * 0.50f - 2.2f) / 1.2f), die = 33.5f + 5 * rnd(i * 4 + k, 163), e = clamp((t - die) / 3.6f), ring = 0.035f * sin(t * 5 + i) * span(t, 16, 17, 21, 27);
                if (e >= 1) continue;
                vein(i, r, fork); float x = SPOT[0], z = SPOT[1], yaw = (float) Math.atan2(x, z) + (rnd(i * 4 + k, 164) - 0.5f) * 0.9f, flash = clamp(1 - (born * 2.2f) / 3.2f);
                turn(yaw, -0.10f - ring - 0.5f * e, ring);
                Props.thing(m, KIT_GRANITE, k == 2 ? GraniteModels.SPIRE : GraniteModels.FAN, x, -0.10f - (1 - smooth(born * 1.4f)) * 0.8f * size - 0.5f * e * size, z, ux, uy, uz, sx, sy, sz, size * grow, -99, 99, 0.55f * (1 - dark) + 0.05f, Math.max(0.45f * flash, 0.62f * dark), dark > 0.02f ? 0xFF2A1B40 : LILAC, 0.98f * e);
                float glow = (1 - dark) * clamp(born * 3) * pulse; m.sprite(SOFT, true, x, 0.35f * size, z, 0.95f * size, 0, alpha(VIOLET, 0.48f * glow));
                if (k == 2) { float ping = span(t, 16.5f + 0.7f * (i * 3 % 7), 17.5f + 0.7f * (i * 3 % 7), 18 + 0.7f * (i * 3 % 7), 21 + 0.7f * (i * 3 % 7)); m.sprite(SPARK, true, x + fx * 0.6f * size, 1.65f * size, z + fz * 0.6f * size, 0.55f * ping, t * 0.05f, alpha(CREAM, ping)); }
                float b = (t - 9.6f - 0.35f * (i % 3) - r * 0.50f) / 7; if (b > 0 && b < 1) for (int q = 0; q < 1; q++) puff(m, k * 2 + 1, t, x + (q - 0.5f) * 0.6f * (0.5f + b), 0.15f + 0.5f * b, z, (0.25f + 0.5f * b) * size, blend(DUST, LILAC, 0.45f), 0.65f * (1 - b));
                if (k == 2 && i % 2 == 0) debris(m, t, 170 + i * 4 + k, x, 0.2f, z, 0.1f, 0.6f, 0.6f, 0.5f, 1, b * 0.9f, true);
                if (e > 0) for (int q = 0; q < 2; q++) puff(m, i * 5 + k * 3 + q, t, x + (q - 0.5f) * (0.35f + 0.5f * rnd(i + k * 7, 168)), 0.2f + (0.5f + 0.6f * rnd(i * 3 + q, 169)) * e * size, z + (rnd(i + q * 5 + k, 171) - 0.5f) * 0.6f, (0.25f + 0.45f * e) * size, blend(DUST, VIOLET, 0.40f), 2.4f * e * (1 - e));
            }
        }
    }

    // ------------------------------------------------------------------ The Lion's Greeting
    private static final float[] FACE = new float[12];
    /** A model out of light, as {@link #turn} left it: only its outline, a glow that lies round the solid thing. */
    private static void ghost(MagicMesh m, Props.Model d, float x, float y, float z, float scale, float t, float on) {
        if (on <= 0.02f || scale <= 0.01f) return;
        float ex = m.eye(0), ey = m.eye(1), ez = m.eye(2);
        for (int i = 0; i < d.faces; i++) {
            int at = i * 12; float mx = 0, my = 0, mz = 0, low = 0;
            for (int k = 0; k < 4; k++) { float a = d.at[at + k * 3] * scale, b = d.at[at + k * 3 + 1] * scale, c = d.at[at + k * 3 + 2] * scale; int o = k * 3; FACE[o] = x + sx * a + ux * b + fx * c; FACE[o + 1] = y + sy * a + uy * b + fy * c; FACE[o + 2] = z + sz * a + uz * b + fz * c; mx += FACE[o] * 0.25f; my += FACE[o + 1] * 0.25f; mz += FACE[o + 2] * 0.25f; low += c * 0.25f; }
            float ax = FACE[6] - FACE[0], ay = FACE[7] - FACE[1], az = FACE[8] - FACE[2], bx = FACE[9] - FACE[3], by = FACE[10] - FACE[4], bz = FACE[11] - FACE[5], nx = ay * bz - az * by, ny = az * bx - ax * bz, nz = ax * by - ay * bx, vx = ex - mx, vy = ey - my, vz = ez - mz, l = (float) Math.sqrt((nx * nx + ny * ny + nz * nz) * (vx * vx + vy * vy + vz * vz));
            if (l < 1e-6f) continue;
            float face = (nx * vx + ny * vy + nz * vz) / l; if (face <= 0) continue;
            float rim = (float) Math.pow(1 - face, 1.4), run = 0.72f + 0.28f * sin(my * 3.2f - t * 0.8f);
            int c = alpha(AMBER, on * run * 0.75f * rim);
            m.node(FACE[0], FACE[1], FACE[2], 0.5f, 0.5f, c); m.node(FACE[3], FACE[4], FACE[5], 0.5f, 0.5f, c); m.node(FACE[9], FACE[10], FACE[11], 0.5f, 0.5f, c); m.node(FACE[6], FACE[7], FACE[8], 0.5f, 0.5f, c); m.net(SOFT, true, 2);
        }
    }
    /** How far wave k of the roar has run (0 = not yet). */
    private static float front(int k, float t) { float e = clamp((t - 15.2f - k * 3.4f) / 13); return e <= 0 ? 0 : 3.0f + 7.6f * (1 - (1 - e) * (1 - e)); }

    /** The shield's lion wakes: its eyes, then a small head of light comes out of it, grows and draws breath. Then it roars: thick soft waves of pressed air run over the ground, the grass bows to them one after another, and its mane streams back over whoever holds the shield. */
    private static void greeting(MagicMesh m, float t) {
        if (t >= 50) return;
        float wake = Math.max(span(t, 2.5f, 5.5f, 12, 16), span(t, 40, 43, 44, 49.5f)), shx = 0.52f, shy = 1.48f, shz = 0.95f, grow = smooth((t - 6.5f) / 7) * (1 - smooth((t - 34) / 10)), roar = span(t, 14.2f, 15.2f, 29, 34), on = clamp(grow * 1.6f), go = clamp((t - 14) / 1.4f), draw = span(t, 8, 12, 13, 15);
        for (int s = -1; s <= 1; s += 2) { m.sprite(SOFT, true, shx + s * 0.10f, shy + 0.08f, shz, 0.24f, 0, alpha(AMBER, wake)); m.sprite(SPARK, true, shx + s * 0.10f, shy + 0.08f, shz, 0.26f, 0.3f, alpha(CREAM, wake)); }
        m.sprite(SOFT, true, shx, shy, shz - 0.1f, 1.0f, 0, alpha(AMBER, 0.55f * wake));
        // the breath: threads of light and air run in to the shield
        if (draw > 0) for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = TAU * i / n + 0.3f, e = frac(t * 0.13f + i * 0.37f); for (int q = 0; q <= 6; q++) { float f = clamp(1 - e * 1.3f + q / 6f * 0.35f), r = 2.6f * f, b = a + 0.5f * f; m.point(shx * (1 - f) + cos(b) * r, Math.max(0.15f, 1.6f + sin(b) * r * 0.75f), shz + 0.4f + 2.2f * f, 0.10f * sin(PI * q / 6f) + 0.01f, alpha(q % 2 == 0 ? GOLD : AMBER, 0.75f * draw * sin(PI * clamp(e)))); } m.ribbon(FLAME, true, 1, i * 0.2f); }
        // the head
        if (on > 0.02f) {
            float size = (0.16f + 0.72f * grow + 0.16f * smooth(go) * grow) * clamp(grow * 8), shake = roar * sin(t * 2.6f), x = mix(shx, 0.10f, grow), y = mix(shy, 2.15f, grow) + 0.03f * shake, z = mix(shz - 0.2f, 2.35f, grow) + 0.65f * smooth(go) * grow - 0.35f * draw, open = -0.05f + 1.75f * go * (1 - smooth((t - 30) / 5)), pitch = 0.22f * draw - 0.02f + 0.14f * go * roar + 0.02f * shake, veil = clamp(on * 1.4f);
            float hot = 0.80f + 0.06f * sin(t * 0.7f);          // it is all light: its own colours only show through
            turn(0, pitch, 0.03f * shake); float mane = size * (1 + 0.05f * roar + 0.02f * shake);
            boolean inside = m.eye(2) < z && Math.abs(m.eye(0) - x) < 1.6f && z - m.eye(2) < 3.4f;          // whoever stands right behind it looks through it: only its outline is left
            if (inside) ghost(m, GraniteModels.MANE, x - fx * 0.1f * size, y - fy * 0.1f * size, z - fz * 0.1f * size, mane, t, 0.7f * veil);
            else { Props.thing(m, KIT_GRANITE, GraniteModels.MANE, x - fx * 0.1f * size, y - fy * 0.1f * size, z - fz * 0.1f * size, ux, uy, uz, sx, sy, sz, mane, -99, 99, 0.8f, 0.55f, 0xFFFFA92E, 0);
            Props.thing(m, KIT_GRANITE, GraniteModels.HEAD, x, y, z, ux, uy, uz, sx, sy, sz, size * 1.08f, -99, 99, 1, hot, 0xFFFFD36A, 0); }
            ghost(m, GraniteModels.HEAD, x, y, z, size * 1.13f, t, veil);
            if (!inside) m.halo(x, y, z, 1.6f, 2.5f * size, alpha(AMBER, 0.55f * on));
            float jx = x + (ux * -0.36f + fx * 0.55f) * size, jy = y + (uy * -0.36f + fy * 0.55f) * size, jz = z + (uz * -0.36f + fz * 0.55f) * size, ex = fx, ey = fy, ez = fz, vx = ux, vy = uy, vz = uz;
            for (int s = -1; s <= 1; s += 2) { float qx = x + s * 0.55f * size + ux * 0.24f * size + ex * 1.18f * size, qy = y + uy * 0.24f * size + ey * 1.18f * size, qz = z + uz * 0.24f * size + ez * 1.18f * size; m.sprite(SOFT, true, qx, qy, qz, 0.50f * size, 0, alpha(VIOLET, on)); m.sprite(SPARK, true, qx, qy, qz, 0.34f * size, 0.4f, alpha(CREAM, on)); }
            m.sprite(SOFT, true, x + ex * 1.15f * size, y + (ey * 1.15f - 0.65f) * size, z + ez * 1.15f * size, 0.85f * size, 0, alpha(AMBER, 0.85f * go * on));
            turn(0, pitch - 0.62f * open, 0.03f * shake); if (!inside) Props.thing(m, KIT_GRANITE, GraniteModels.JAW, jx, jy, jz, ux, uy, uz, sx, sy, sz, size * 1.08f, -99, 99, 1, hot, 0xFFFFD36A, 0);
            // the mane streams back
            float blow = Math.max(0.25f * grow, roar);
            for (int i = 0, n = m.some(10, 6); i < n; i++) for (int o = 0; o < 2; o++) {
                float a = PI * (i + 0.5f) / n * 1.35f - 0.55f, r0 = 1.35f * size, len = (2.0f + 1.6f * rnd(i, 181)) * blow * size;
                for (int q = 0; q <= 6; q++) { float f = q / 6f, flap = 0.22f * f * sin(t * 1.1f + i * 1.7f - f * 5), r = r0 * (1 + 0.45f * f) + flap; m.point(x + cos(a) * r, Math.max(0.1f, y + sin(a) * r + 0.35f * f * f * blow), z - 0.25f * size - len * f, (o == 0 ? 0.42f : 0.20f) * size * (1 - f * 0.85f), alpha(o == 0 ? blend(AMBER, BRONZE, 0.20f + 0.3f * f) : blend(GOLD, CREAM, 0.3f * (1 - f)), on * (1 - f) * clamp(f * 5 + 0.3f) * (o == 0 ? 0.75f : 0.9f))); }
                m.ribbon(o == 0 ? SMOKE : FLAME, o == 1, 1.1f, -t * 0.09f + i * 0.31f);
            }
        }
        // the grass that bows
        float field = span(t, 10, 15, 37, 46);
        if (field > 0) for (int i = 0, n = m.some(32, 14); i < n; i++) {
            float a = (rnd(i, 183) - 0.5f) * 1.3f, r = 3.6f + 6.0f * (float) Math.sqrt(rnd(i, 184)), bow = 0;
            for (int k = 0; k < 4; k++) { float f = front(k, t); if (f > 0) { float d = r - f + 0.3f; bow += d > 0 ? clamp(1 - d) : clamp(1 + d / 3.0f); } }
            float x = sin(a) * r, z = cos(a) * r, h = (0.50f + 0.40f * rnd(i, 185)) * field, g = a + (rnd(i, 186) - 0.5f) * 0.6f, B = 0.25f + 1.45f * Math.min(1.1f, bow) + 0.10f * sin(t * 1.8f + i) * bow, px = cos(g), pz = -sin(g);
            for (int q = 0; q < 4; q++) { float f = q / 3f, out = h * (1 - cos(B * f)) / B, w = 0.085f * (1 - f * f) + 0.004f, u = 0.05f + 0.04f * (i % 10); for (int s = -1; s <= 1; s += 2) m.node(x + sin(g) * out + s * px * w, h * sin(B * f) / B, z + cos(g) * out + s * pz * w, u + 0.006f * s, 0.80f + 0.03f * (i % 5) + 0.01f * q, grey(0.55f + 0.45f * f, 1)); }
            m.net(KIT_GRANITE, false, 2);
        }
        // the waves: a soft bank of pressed air, high in front, with a bright crest and dust that rides on it
        for (int k = 0; k < 4; k++) {
            float r = front(k, t), e = clamp((t - 15.2f - k * 3.4f) / 13); if (r <= 0 || e >= 1) continue;
            float a1 = (1 - e) * clamp(e * 7), h = (1.75f - 0.25f * k) * (0.55f + 0.45f * clamp(e * 4)) * (1 - 0.35f * e), wide = 0.60f + 0.06f * k; int n = m.some(9, 6);
            for (int o = 0; o < 2; o++) { int c1 = o == 0 ? 4 : 3;
                for (int i = 0; i <= n; i++) { float f = i / (float) n * 2 - 1, a = f * wide, edge = smooth((1 - Math.abs(f)) * 2.2f), lump = 1 + 0.16f * sin(f * 7 + k * 2 + t * 0.3f), rr = r + 0.22f * sin(f * 5 - t * 0.35f + k);
                    for (int c = 0; c < c1; c++) { float back = o == 0 ? c == 0 ? 0.35f : c == 1 ? 0 : c == 2 ? -0.7f : -2.0f : 0.22f - 0.26f * c, hh = o == 0 ? c == 0 ? 0.02f : c == 1 ? h * 0.8f : c == 2 ? h * 0.85f : 0.05f : h * (0.55f + 0.20f * c), al = o == 0 ? c == 0 ? 0.15f : c == 1 ? 0.75f : c == 2 ? 0.45f : 0 : c == 1 ? 1 : 0;
                        m.node(sin(a) * (rr + back), hh * lump * (0.35f + 0.65f * edge), cos(a) * (rr + back), 0.5f, 0.5f, alpha(o == 0 ? 0xFFD6BE94 : GOLD, a1 * al * edge * (o == 0 ? 0.85f : 0.55f))); } }
                m.net(SOFT, o == 1, c1); }
            for (int i = 0, q = m.some(8, 4); i < q; i++) { float a = ((i + 0.5f) / q * 2 - 1) * wide * 0.9f, rr = r - 0.4f - 0.9f * rnd(i + k * 9, 188); puff(m, i, t, sin(a) * rr, h * (0.25f + 0.5f * rnd(i + k * 9, 189)), cos(a) * rr, 0.50f + 0.45f * e, blend(DUST, 0xFFE8CC98, 0.6f), 0.62f * a1); }
        }
        if (go > 0 && t < 24) { float e = (t - 14.6f) / 8; roll(m, t, 187, 0, 1.6f, 0.5f, 1.8f, 0.6f, 8, e, 0.7f); }
    }

    // ------------------------------------------------------------------ The Old Road
    private static final Props.Model[] SLAB = {GraniteModels.SLAB0, GraniteModels.SLAB1, GraniteModels.SLAB2};
    private static final int LONG = 9;
    /** How far they have run by tick t; what stands in the world is drawn that much nearer. */
    private static float ran(float t) { float u = 1 - clamp((t - 7) / 9); return 8.6f * (1 - u * u); }
    private static float laid(int k) { return k == 0 ? 3.2f : 4.4f + 0.92f * (k - 1); }

    /** The first stone lies down before the boot. Then the road remembers itself: worn slabs with moss and cart ruts turn over one after another, always just ahead of whoever runs on them behind the shield; at the end a milestone is run over. Afterwards the ground takes it back, stone by stone. */
    private static void road(MagicMesh m, float t) {
        if (t >= 32) return;
        float back = ran(t);
        for (int k = 0; k < LONG; k++) {
            float at = laid(k), e = clamp((t - at + (k == 0 ? 2.4f : 1.7f)) / (k == 0 ? 2.4f : 1.7f)), z = 0.60f + 1.27f * k - back, sink = smooth((t - 20.5f - 0.75f * k) / 4.5f); if (t < at - (k == 0 ? 2.4f : 1.7f) || sink >= 1) continue;
            float over = k == 0 ? 0.75f * (1 - (float) Math.pow(clamp(e * 1.6f - 0.6f), 2)) : 2.0f * (1 - (float) Math.pow(clamp(e * 1.25f - 0.25f), 1.8)), up = k == 0 ? -1.4f * (1 - smooth(e * 2.2f)) : -1.5f * (1 - smooth(e * 2.6f)), knock = (t - at) > 0 ? 0.05f * clamp(1 - (t - at) / 2) * sin((t - at) * 4) : 0;
            float tread = 0.05f * clamp(1 - Math.abs(z + 0.6f) / 0.7f) * clamp((t - 7) / 1);
            turn((rnd(k, 191) - 0.5f) * 0.07f, over + knock, (rnd(k, 192) - 0.5f) * 0.03f); Props.thing(m, KIT_GRANITE, SLAB[k % 3], (rnd(k, 193) - 0.5f) * 0.12f, up + 0.05f - tread - 0.40f * sink, z, ux, uy, uz, sx, sy, sz, 1, -99, 99, 0.8f, 0.32f * clamp(1 - e), GOLD, 0);
            // it falls into its bed: dust out of the joint, a line of gold that dies away
            float b = (t - at) / 6, zz = z + 0.65f;
            if (b > 0 && b < 1) { for (int i = 0; i < 6; i++) { float s = i % 2 == 0 ? 1 : -1; puff(m, i, t, s * (1.15f + 0.8f * ease(b) * (0.6f + 0.5f * rnd(i, 194))), 0.12f + 0.45f * b, zz + (i / 2 - 1) * 0.45f, 0.20f + 0.45f * b, blend(DUST, EARTH, 0.4f * rnd(i, 195)), 0.75f * (1 - b)); } if (k < 1 || k % 2 == 0) debris(m, t, 196 + k, 0, 0, zz, 1.1f, 0.6f, 0.7f, 0.6f, 2, b, true); }
            float line = clamp((t - at + 1.5f) / 1.5f) * (1 - smooth((t - at) / 9)); if (line > 0 && t >= at - 0.2f) for (int s = -1; s <= 1; s += 2) for (int o = 0; o < 2; o++) { m.point(s * 0.72f, 0.16f, z + 0.02f, o == 0 ? 0.22f : 0.05f, alpha(o == 0 ? AMBER : CREAM, line * (o == 0 ? 0.6f : 0.9f))); m.point(s * 0.72f, 0.16f, z + 1.25f, o == 0 ? 0.22f : 0.05f, alpha(o == 0 ? AMBER : CREAM, line * (o == 0 ? 0.6f : 0.9f))); m.blade(o == 0 ? SOFT : RIBBON, true, o == 0 ? 0 : 1, 0.5f, 1, 0, 0); }
        }
        // the run: air parts before the shield and closes behind them
        float run = span(t, 6.5f, 8.5f, 15, 19);
        if (run > 0) {
            for (int s = -1; s <= 1; s += 2) for (int j = 0; j < 3; j++) for (int o = 0; o < 2; o++) {
                for (int q = 0; q <= 8; q++) { float f = q / 8f, out = 0.15f + (0.95f + 0.25f * j) * (float) Math.pow(f, 0.85); m.point((s > 0 ? 0.50f : 0.10f) + s * out, 0.45f + 0.62f * j + 0.12f * sin(t * 0.7f + f * 6 + j), 1.05f - 3.6f * f * f - 0.5f * f, (o == 0 ? 0.30f : 0.10f) * (0.35f + 0.65f * sin(PI * clamp(f * 1.1f))), alpha(o == 0 ? blend(DUST, AMBER, 0.45f) : GOLD, run * smooth((1 - f) * 1.6f) * clamp(f * 5) * (o == 0 ? 0.55f : 0.75f))); }
                m.ribbon(o == 0 ? SMOKE : SOFT, o == 1, o == 0 ? 1.2f : 0, o == 0 ? -t * 0.16f + j * 0.33f : 0.5f);
            }
            for (int i = 0, n = m.some(14, 7); i < n; i++) { float e = frac(t * 0.12f + i / (float) n), then = t - e * 8, z = ran(then) - back - 0.4f; if (then < 7) continue; puff(m, i, t, (rnd(i, 197) - 0.5f) * (0.8f + 1.4f * e), 0.2f + 0.9f * e * rnd(i, 198), z, 0.18f + 0.55f * e, blend(DUST, EARTH, 0.3f * rnd(i, 199)), 0.7f * run * (1 - e) * clamp(e * 6)); }
        }
        // the milestone
        float up = clamp((t - 9.5f) / 3), rise = 1 - (1 - up) * (1 - up), fall = (float) Math.pow(clamp((t - 17.2f) / 3.2f), 2.1), mz = 10.4f - back, sink = smooth((t - 26) / 5.5f), mx = 0.42f, rock = fall >= 1 ? 0.06f * clamp(1 - (t - 20.4f) / 2) * sin((t - 20.4f) * 4) : 0;
        if (up > 0 && sink < 1) { turn(0.12f, -1.50f * fall + rock, 0.05f); Props.thing(m, KIT_GRANITE, GraniteModels.MILESTONE, mx, 0.10f - 1.5f * (1 - rise) + 0.22f * fall - 0.65f * sink, mz + 0.15f * fall, ux, uy, uz, sx, sy, sz, 1.25f, -99, 99, 0.8f, 0.6f * (1 - up), GOLD, 0); }
        roll(m, t, 201, mx, mz, 0.2f, 0.9f, 0.5f, 6, (t - 9.8f) / 7, 0.8f);
        float e = (t - 17.2f) / 5; if (e > 0 && e < 1) { m.light(mx, 1.1f, mz - 0.5f, 0.9f * (1 - e), GOLD, 1 - e); sparks(m, 9, 8, mx, 1.1f, mz - 0.4f, 1.3f, 0.6f, e, GOLD); }
        roll(m, t, 202, mx, mz + 1.0f, 0.4f, 1.9f, 0.8f, 11, (t - 20.2f) / 9, 1); debris(m, t, 203, mx, 0, mz + 1.0f, 0.4f, 1.1f, 0.9f, 0.7f, 5, (t - 20.2f) / 8, true);
    }
}
