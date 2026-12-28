package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * The ten attacks of the Obsidian Juggernaut: black volcanic glass, gold and baked crust built solid ({@link JuggernautModels}, from Blender) in lava that flows, sets and breaks.
 * The poses are in docs/owner/art/follower_rework/obsidian_juggernaut/effects; the moments here follow them. Render thread only, nothing is allocated while drawing.
 */
final class JuggernautMoves {
    private JuggernautMoves() {}

    static final java.util.Set<String> MOVES = java.util.Set.of("juggernaut_glass_mountain_fist", "juggernaut_curtain_of_fire_fountains", "juggernaut_seven_black_pillars",
            "juggernaut_kilnfist", "juggernaut_aim_at_me", "juggernaut_broken_shackles", "juggernaut_blown_glass", "juggernaut_red_river_road", "juggernaut_thin_crust", "juggernaut_lava_bomb");
    private static final int WHITE = 0xFFFFFFFF, PALE = 0xFFFFF0B8, YELLOW = 0xFFFFC04A, ORANGE = 0xFFFF7C1C, RED = 0xFFD8400E, BLOOD = 0xFF7A1408, ASH = 0xFFA99AA6, SOOT = 0xFF75667A, LILAC = 0xFFD8BEE6;
    private static final float TAU = 6.2832f, PI = 3.1416f;

    static boolean draw(String move, MagicMesh m, float t) {
        switch (move) {
            case "juggernaut_glass_mountain_fist" -> mountain(m, t);
            case "juggernaut_curtain_of_fire_fountains" -> curtain(m, t);
            case "juggernaut_seven_black_pillars" -> pillars(m, t);
            case "juggernaut_kilnfist" -> kiln(m, t);
            case "juggernaut_aim_at_me" -> oven(m, t);
            case "juggernaut_broken_shackles" -> shackles(m, t);
            case "juggernaut_blown_glass" -> blown(m, t);
            case "juggernaut_red_river_road" -> river(m, t);
            case "juggernaut_thin_crust" -> crust(m, t);
            case "juggernaut_lava_bomb" -> bomb(m, t);
            default -> { return false; }
        }
        return true;
    }

    // ------------------------------------------------------------------ small parts all of them use
    /** The way a thing is turned: side, up and front, set by {@link #turn} or {@link #aim}. */
    private static float sx, sy, sz, ux, uy, uz, fx, fy, fz;
    /** Yaw to its left (+x), pitch = the nose goes up, roll round the way it looks. */
    private static void turn(float yaw, float pitch, float roll) {
        float c = cos(pitch), a = cos(yaw), b = sin(yaw); fx = b * c; fy = sin(pitch); fz = a * c;
        float x = a, z = -b, vx = fy * z, vy = fz * x - fx * z, vz = -fy * x, p = cos(roll), q = sin(roll);
        sx = x * p + vx * q; sy = vy * q; sz = z * p + vz * q; ux = vx * p - x * q; uy = vy * p; uz = vz * p - z * q;
    }
    /** What stands there leans over by {@code a} towards the direction dx, dz (length 1), after it was turned by yaw. */
    private static void lean(float yaw, float dx, float dz, float a) {
        float c = cos(a), s = sin(a), x = cos(yaw), z = -sin(yaw), d = x * dx + z * dz;
        ux = dx * s; uy = c; uz = dz * s; sx = x + dx * d * (c - 1); sy = -d * s; sz = z + dz * d * (c - 1);
        fx = sy * uz - sz * uy; fy = sz * ux - sx * uz; fz = sx * uy - sy * ux;
    }
    private static void put(MagicMesh m, Props.Model d, float x, float y, float z, float scale) { put(m, d, x, y, z, scale, 0, 0, 0); }
    /** A solid thing as {@link #turn} left it; what lies under the ground is cut off as far as it stands upright. {@code gone} 0..1 = burnt away from the top down. */
    private static void put(MagicMesh m, Props.Model d, float x, float y, float z, float scale, float hot, int light, float gone) {
        if (y + d.high * scale < 0 && uy > 0.8f || scale <= 0.01f) return;
        Props.thing(m, KIT_JUGGERNAUT, d, x, y, z, ux, uy, uz, sx, sy, sz, scale, uy > 0.8f ? -y / (scale * uy) : -99, 99, 1, hot, light, gone);
    }
    /** Black glass that was molten a moment ago: {@code cool} 0..1 goes over it from the top down. */
    private static void cooling(MagicMesh m, Props.Model black, Props.Model hot, float x, float y, float z, float scale, float cool) {
        if (cool > 0.02f) put(m, black, x, y, z, scale);
        if (cool < 1) put(m, hot, x, y, z, scale * (cool > 0.02f ? 1.012f : 1), 0, 0, cool <= 0.02f ? 0 : 0.12f + 0.88f * cool);
    }

    private static float cell(float v) { v = Math.abs(v) % 2; return v > 1 ? 2 - v : v; }
    /** One knot of a surface of lava: a, b run over its cell of the sheet and fold back at the edges; {@code heat} 1 = running, 0 = black. */
    private static void lava(MagicMesh m, float x, float y, float z, float a, float b, float heat, float shade, float on) {
        int c = heat > 0.5f ? blend(0xFFD87058, WHITE, heat * 2 - 1) : blend(0xFF30181C, 0xFFD87058, heat * 2);
        c = 0xFF000000 | (int) ((c >> 16 & 255) * Math.min(1, 0.25f + 0.75f * shade)) << 16 | (int) ((c >> 8 & 255) * shade) << 8 | (int) ((c & 255) * shade * 0.8f);
        m.node(x, y, z, (97 + 62 * cell(a)) / 256f, (97 + 46 * cell(b)) / 256f, alpha(c, on));
    }
    private static final int LONG = 24;
    private static final float[] way = new float[LONG * 5];
    private static int steps;
    private static void at(float x, float y, float z, float r, float heat) { if (steps >= LONG) return; int i = steps++ * 5; way[i] = x; way[i + 1] = y; way[i + 2] = z; way[i + 3] = r; way[i + 4] = heat; }
    /** A thick round rope of lava through the points of {@link #at}. */
    private static void rope(MagicMesh m, int sides, float run, float on) {
        int n = steps; steps = 0; if (n < 2 || on <= 0.3f) return;
        float ax = 1, ay = 0, az = 0;
        for (int i = 0; i < n; i++) {
            int p = Math.max(0, i - 1) * 5, q = Math.min(n - 1, i + 1) * 5, o = i * 5; float dx = way[q] - way[p], dy = way[q + 1] - way[p + 1], dz = way[q + 2] - way[p + 2], l = Math.max(1e-4f, (float) Math.sqrt(dx * dx + dy * dy + dz * dz)); dx /= l; dy /= l; dz /= l;
            float d = ax * dx + ay * dy + az * dz; ax -= dx * d; ay -= dy * d; az -= dz * d; l = (float) Math.sqrt(ax * ax + ay * ay + az * az); if (l < 0.05f) { ax = dy; ay = -dx; az = 0; l = Math.max(1e-3f, (float) Math.sqrt(ax * ax + ay * ay)); } ax /= l; ay /= l; az /= l;
            float bx = dy * az - dz * ay, by = dz * ax - dx * az, bz = dx * ay - dy * ax;
            for (int k = 0; k <= sides; k++) { float g = TAU * k / sides, c = cos(g), s = sin(g), nx = ax * c + bx * s, ny = ay * c + by * s, nz = az * c + bz * s; lava(m, way[o] + nx * way[o + 3], way[o + 1] + ny * way[o + 3], way[o + 2] + nz * way[o + 3], 0.1f + Math.min(1, 0.25f + way[o + 3] * 0.9f) * cell(2f * k / sides), i * 0.38f - run, way[o + 4], 0.80f + 0.20f * clamp(0.3f + ny * 0.7f - nx * 0.5f), on); }
        }
        m.net(KIT_JUGGERNAUT, false, sides + 1);
    }
    /** A drop of molten glass (heat 1) or a splinter of black (0). */
    private static void bit(MagicMesh m, int k, float x, float y, float z, float size, boolean hot) { put(m, hot ? k % 2 == 0 ? JuggernautModels.CHIP0_HOT : JuggernautModels.CHIP1_HOT : k % 3 == 0 ? JuggernautModels.CHIP0 : k % 3 == 1 ? JuggernautModels.CHIP1 : JuggernautModels.CHIP2, x, y, z, size); }
    /** Pieces that are thrown up from a place, turn over and fall; the first {@code hot} of them glow, -1 = clear glass. */
    private static void fling(MagicMesh m, int salt, float x, float y, float z, float wide, float far, float up, float size, int many, int hot, float e) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0; i < many; i++) {
            float a = i * 2.4f + salt, q = 0.25f + 0.75f * rnd(i, salt), d = wide * (0.4f + 0.6f * rnd(i, salt + 5)) + far * q * e, h = y * (0.3f + 0.7f * rnd(i, salt + 4)) * (1 - e * e) + up * (0.25f + 0.75f * rnd(i, salt + 1)) * 4 * e * (1 - e), s = size * (0.5f + 0.8f * rnd(i, salt + 2)) * clamp((1 - e) * 4) * clamp(e * 9);
            turn(a + e * 5, e * 8 * (rnd(i, salt + 3) - 0.3f), i); if (hot < 0) put(m, JuggernautModels.CHIP0_CLEAR, x + cos(a) * d, Math.max(0.05f, h), z + sin(a) * d, s); else bit(m, i, x + cos(a) * d, Math.max(0.05f, h), z + sin(a) * d, s, i < hot);
        }
    }
    /** A puff of ash or steam: a full, slowly turning ball that thins by growing smaller, never a grey speck; {@code on} 0..1. */
    private static void puff(MagicMesh m, int k, float t, float x, float y, float z, float half, int argb, float on) {
        if (on <= 0.04f) return;
        half *= 1.5f * (0.45f + 0.55f * smooth(on * 1.6f)); y = Math.max(y, half * 0.8f);
        m.sprite(SOFT, false, x, y, z, half * 1.15f, 0, alpha(argb, 0.65f * clamp(on * 1.5f)));
        m.sprite(SMOKE, false, x, y, z, half, k * 1.9f + t * (k % 2 == 0 ? 0.03f : -0.025f), alpha(argb, clamp(on * 2.2f)));
    }
    /** Ash that rolls out low over the ground from a place; {@code e} 0..1. */
    private static void roll(MagicMesh m, float t, int salt, float x, float z, float from, float far, float high, int many, float e, float on) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, n = m.some(many, many / 2); i < n; i++) { float a = TAU * i / n + rnd(i, salt), q = from + (far - from) * ease(e) * (0.7f + 0.4f * rnd(i, salt + 1)); puff(m, i, t, x + cos(a) * q, 0.1f + high * e * rnd(i, salt + 2), z + sin(a) * q, 0.25f + (0.35f + 0.3f * rnd(i, salt + 3)) * high * (0.4f + e), blend(ASH, SOOT, 0.5f * rnd(i, salt + 4)), on * 0.7f * (1 - e) * clamp(e * 9)); }
    }
    /** Sparks that climb over a hot place. */
    private static void embers(MagicMesh m, float t, int salt, float x, float y, float z, float wide, float up, int many, float on) {
        if (on <= 0.02f) return;
        for (int i = 0, n = m.some(many, many / 2); i < n; i++) { float e = frac(t * (0.030f + 0.02f * rnd(i, salt)) + rnd(i, salt + 1)), a = TAU * rnd(i, salt + 2) + e * 2, r = wide * (0.3f + 0.7f * rnd(i, salt + 3)) * (1 + 0.4f * e), s = 0.13f * on * clamp(e * 6) * clamp((1 - e) * 3); m.sprite(SPARK, false, x + cos(a) * r, y + up * e, z + sin(a) * r, s, a, alpha(i % 3 == 0 ? YELLOW : ORANGE, on)); m.sprite(SPARK, true, x + cos(a) * r, y + up * e, z + sin(a) * r, s * 0.7f, a, alpha(PALE, on)); }
    }

    // ------------------------------------------------------------------ Glass Mountain Fist
    private static final float MZ = 8, MR = 6.6f;
    private static final Props.Model[] CRAG = {JuggernautModels.MOUNT1, JuggernautModels.MOUNT2, JuggernautModels.MOUNT3, JuggernautModels.MOUNT4, JuggernautModels.MOUNT5}, CRAG_HOT = {JuggernautModels.MOUNT1_HOT, JuggernautModels.MOUNT2_HOT, JuggernautModels.MOUNT3_HOT, JuggernautModels.MOUNT4_HOT, JuggernautModels.MOUNT5_HOT}, CRAG_CLEAR = {JuggernautModels.MOUNT1_CLEAR, JuggernautModels.MOUNT2_CLEAR, JuggernautModels.MOUNT3_CLEAR, JuggernautModels.MOUNT4_CLEAR, JuggernautModels.MOUNT5_CLEAR};
    /** Where the crags lean, as in make_kit.py. */
    private static final float[] LEAN = {0.35f, 1.55f, 2.85f, 4.15f, 5.35f};

    /** A mould melts into the ground and liquid light runs into its lines; ropes of lava climb out of it and flow together, from the wrist down, to a fist as large as a house. It sets to black glass, hangs, falls. The glass splashes up and freezes: a mountain with a burning summit; it rings, turns clear for a moment and slides down its own slopes in pieces. */
    private static void mountain(MagicMesh m, float t) {
        if (t >= 94) return;
        m.hold(MZ);
        final float S = 1.28f;
        // the mould
        float melt = ease((t - 1) / 13), wane = smooth((t - 42) / 10);
        if (melt > 0 && wane < 1) {
            int n = 30; float r = MR * melt;
            for (int j = 0; j < 3; j++) for (int i = 0; i <= n; i++) { float a = TAU * i / n, q = r * (j == 0 ? 0.001f : j == 1 ? 0.8f : 1 + 0.03f * sin(i * 2.1f) * sin(i * 0.9f)); m.node(cos(a) * q, 0.05f, MZ + sin(a) * q, (161 + 46 * cell(a * 1.27f)) / 256f, (193 + 46 * cell(q * 0.31f)) / 256f, 0xFFB8A8C0); }
            m.net(KIT_JUGGERNAUT, false, n + 1);
            for (int j = 0; j < 2; j++) for (int i = 0; i <= n; i++) { float a = TAU * i / n, q = r * (1 + 0.03f * sin(i * 2.1f) * sin(i * 0.9f)); lava(m, cos(a) * (q + (j == 0 ? -0.10f : 0.14f)), j == 0 ? 0.14f : 0.02f, MZ + sin(a) * (q + (j == 0 ? -0.10f : 0.14f)), a * 3, j * 0.3f + t * 0.02f, 1 - 0.5f * wane, 1, 1); }
            m.net(KIT_JUGGERNAUT, false, n + 1);
            for (int j = 0; j < 4; j++) for (int i = 0; i <= n; i++) {
                float a = TAU * i / n, q = j == 0 ? 0 : j == 1 ? 0.60f : j == 2 ? 0.82f : 1f, pen = clamp((t - (j == 3 ? 3 : j == 2 ? 6 : 10)) / 16) * 1.25f, on = clamp((pen - (j % 2 == 0 ? i : n - i) / (float) n) * 4) * (1 - wane);
                m.node(cos(a) * q * MR, 0.12f, MZ + sin(a) * q * MR, 0.5f - 0.5f * cos(a) * q, 0.5f - 0.5f * sin(a) * q, alpha(blend(ORANGE, YELLOW, 0.35f + 0.35f * sin(t * 0.35f - q * 5)), on));
            }
            m.net(SIGN_JUGGERNAUT, false, n + 1);
        }
        // the fist: shown from the wrist down, cooled from the wrist down
        final float F = 0.92f; float form = smooth((t - 13) / 15), cool = clamp((t - 25) / 10), fall = clamp((t - 36) / 4), fy = 6.6f + 0.35f * sin(t * 0.12f) * (1 - fall) + 0.9f * smooth((t - 32) / 4) - 8.6f * fall * fall - Math.max(0, t - 40) * 3.2f, open = 11 * (1 - form);
        if (form > 0 && t < 44) {
            turn(0.62f, 0, 0); float rest = 1 - cool;
            if (cool > 0.02f) Props.thing(m, KIT_JUGGERNAUT, JuggernautModels.FIST, 0, fy, MZ, ux, uy, uz, sx, sy, sz, F, Math.max(open, -fy / F), 99, 1, 0, 0, 0);
            if (cool < 1) Props.thing(m, KIT_JUGGERNAUT, JuggernautModels.FIST_HOT, 0, fy, MZ, ux, uy, uz, sx, sy, sz, F * (cool > 0.02f ? 1.012f : 1), Math.max(open, -fy / F), 99, 1, 0, 0, cool > 0.02f ? 0.12f + 0.88f * cool : 0);
            embers(m, t, 3, 0, fy + 0.5f, MZ, 2.6f, 5, 12, rest * form);
        }
        // what it is poured from: one thick stem drawn up out of the mould like glass on a rod, three threads beside it
        float pull = smooth((t - 8) / 9), dry = smooth((t - 24) / 6);
        if (pull > 0 && dry < 1) for (int i = 0; i < 4; i++) {
            float a = 2.1f * i + 0.4f, end = Math.max(0.6f, fy + (open + 0.5f) * F), top = mix(0.4f, end, i == 0 ? pull : pull * pull); int n = i == 0 ? 11 : 8;
            for (int k = 0; k <= n; k++) {
                float f = Math.max(dry, k / (float) n), y = 0.05f + top * f, u = y / end, neck = (1 - f) * (1 - f), r = i == 0 ? 0 : mix(MR * 0.62f, 1.3f, (float) Math.pow(u, 0.55)), w = i == 0 ? (0.34f + 2.5f * neck * neck * neck + 1.0f * u * u * u + 0.13f * sin(f * 11 - t * 0.7f)) * (1 - 0.6f * dry) : 0.11f + 0.55f * neck * neck * neck + 0.05f * sin(f * 15 - t * 0.9f + i);
                at(cos(a + 0.5f * u) * r + 0.12f * sin(t * 0.15f + u * 4) * u, y, MZ + sin(a + 0.5f * u) * r, k == 0 && dry > 0 || k == n && (i > 0 || pull < 0.99f) ? 0.03f : k == n - 1 && pull < 0.99f ? 0.6f * w : w * clamp(pull * 4), 1);
            }
            rope(m, i == 0 ? 9 : 4, t * 0.10f, 1);
        }
        // it falls: the air tears along it
        float rush = span(t, 36.5f, 38, 40, 42);
        if (rush > 0) for (int i = 0; i < 9; i++) { float a = i * 2.4f, r = 2.0f + 0.9f * rnd(i, 5), y = Math.max(0, fy) + 2 + 5 * rnd(i, 6); m.streak(STREAK, false, cos(a) * r, y, MZ + sin(a) * r, 0, 5.5f, 0, 0.26f, alpha(i % 2 == 0 ? ORANGE : LILAC, rush), alpha(i % 2 == 0 ? RED : ASH, 0)); }
        // the mountain
        float hit = t - 40;
        if (hit > 0) {
            float clear = span(t, 69, 71, 90, 94), ring = t > 65 && t < 71 ? 0.045f * sin((t - 65) * 3.6f) * (1 - (t - 65) / 6) : 0, k0 = 1 - (float) Math.pow(1 - clamp((hit - 0.4f) / 5), 3), cold = clamp((t - 43.5f) / 9.5f);
            boolean glass = clear > 0.5f;
            for (int i = 0; i < 5; i++) {
                float a = LEAN[i], ca = cos(a), sa = sin(a), up = 1 - (float) Math.pow(1 - clamp((hit - 0.3f * i) / 3.4f), 3), over = 0.12f * sin(clamp(hit / 8) * PI), b = clamp((t - 76 - 1.1f * ((i * 2) % 5)) / 10), g = b * b, y = -8.6f * (1 - up);
                if (up <= 0 || b >= 1) continue;
                lean(ring * (i % 2 * 2 - 1), ca, sa, 0.62f * g - 0.10f * (1 - up)); float s = S * (1 + over) * (1 - 0.25f * g), x = ca * 2.8f * g, z = MZ + sa * 2.8f * g; y -= 7.5f * g;
                if (glass) put(m, CRAG_CLEAR[i], x, y, z, s); else cooling(m, CRAG[i], CRAG_HOT[i], x, y, z, s, clamp(cold * 1.25f - 0.05f * i));
            }
            float b = clamp((t - 75) / 12), y = -12.8f * (1 - k0);
            if (b <= 0) { turn(ring, 0, 0); if (glass) put(m, JuggernautModels.MOUNT0_CLEAR, 0, y, MZ, S); else cooling(m, JuggernautModels.MOUNT0, JuggernautModels.MOUNT0_HOT, 0, y, MZ, S, cold); put(m, JuggernautModels.SUMMIT, 0, y, MZ, S * 1.01f); }
            else if (b < 1) for (int i = 0; i < 3; i++) {                               // three slabs, one slides off the other
                float c = clamp((t - 75 - 2.2f * (2 - i)) / 9), g = c * c, a = 0.9f + 2.2f * i, ca = cos(a), sa = sin(a), lo = i == 0 ? 0 : i == 1 ? 3.1f : 6.2f, hi = i == 2 ? 99 : lo + 3.1f, s = S * (1 - 0.15f * g); if (c >= 1) continue;
                lean(0, ca, sa, (0.5f + 0.35f * i) * g); float x = ca * (1.2f + 1.7f * i) * g, z = MZ + sa * (1.2f + 1.7f * i) * g, yy = -(lo + 3.6f) * S * g;
                Props.thing(m, KIT_JUGGERNAUT, JuggernautModels.MOUNT0_CLEAR, x, yy, z, ux, uy, uz, sx, sy, sz, s, Math.max(lo, c > 0 ? -yy / s : lo), hi, 1, 0, 0, 0); if (i == 2) put(m, JuggernautModels.SUMMIT, x, yy, z, s * 1.01f, 0, 0, clamp(c * 1.3f));
            }
            // the splash, the wave of ash, the plume over the summit
            fling(m, 11, 0, 0.5f, MZ, 1.5f, 7.5f, 4.6f, 1.25f, 20, 14, hit / 17); roll(m, t, 12, 0, MZ, 3, 10.5f, 1.6f, 22, hit / 15, 0.9f);
            crown(m, 17, 0, MZ, 3.4f, 7.6f, 5.2f, 9, hit / 10);
            float smoke = span(t, 45, 52, 66, 76); for (int i = 0; i < 9 && smoke > 0; i++) { float e = frac(t * 0.022f + i / 9f); puff(m, i, t, 0.7f + 2.6f * e * e, 12.9f + 5.5f * e, MZ + 0.2f + sin(i * 3f) * 0.5f * e, 0.35f + 1.2f * e, blend(blend(ORANGE, ASH, clamp(e * 5)), SOOT, 0.4f), 0.8f * smoke * (1 - e) * clamp(e * 8)); }
            embers(m, t, 14, 0.4f, 8, MZ, 1.8f, 7, 14, span(t, 44, 48, 70, 77));
            float bell = (t - 66) / 8; if (bell > 0 && bell < 1) for (int i = 0; i < 2; i++) { float e = clamp(bell * 1.2f - 0.2f * i), r = 1.5f + 7 * ease(e); if (e <= 0 || e >= 1) continue; ring(m, 0.3f, 8.2f - 1.2f * i, MZ, r, 0.55f * (1 - e), alpha(i == 0 ? LILAC : WHITE, 1 - e)); }
            fling(m, 15, 0, 8, MZ, 1.8f, 6.5f, 0.7f, 1.7f, 16, -1, (t - 75.5f) / 11); roll(m, t, 16, 0, MZ, 2, 8.5f, 1.3f, 18, (t - 79) / 15, 0.8f);
        }
        m.hold(-1);
    }
    /** The crown a heavy thing throws up out of something thick: a wall of lava round a place, open outwards, its rim drawn out to {@code peaks} fingers; it rises, thins and falls back. */
    private static void crown(MagicMesh m, int salt, float x, float z, float from, float to, float high, int peaks, float e) {
        if (e <= 0 || e >= 1) return;
        int n = peaks * 4; float up = sin(PI * (float) Math.pow(e, 0.62)), out = ease(e);
        for (int j = 0; j < 5; j++) for (int i = 0; i <= n; i++) {
            int p = (i + 2) / 4 % peaks; float f = j / 4f, a = TAU * i / n, near = 1 - Math.abs((i + 2) % 4 - 2) / 2f, tall = high * up * (0.55f + near * near * (0.22f + 0.38f * rnd(p, salt))), r = from + (to - from) * out * (0.25f + 0.75f * f * f) * (0.8f + 0.25f * near);
            lava(m, x + cos(a) * r, tall * sin(f * 1.5f), z + sin(a) * r, a * 1.6f, f * 0.9f + e, 1 - 0.55f * e * (0.5f + 0.5f * f), 0.74f + 0.26f * f, clamp((1 - e) * 5));
        }
        m.net(KIT_JUGGERNAUT, false, n + 1);
    }
    /** A level band of ringing air. */
    private static void ring(MagicMesh m, float x, float y, float z, float r, float high, int argb) {
        for (int i = 0; i <= 24; i++) m.point(x + cos(TAU * i / 24) * r, y, z + sin(TAU * i / 24) * r, high * 0.6f, argb); m.ribbon(SOFT, false, 0, 0.5f);
    }

    // ------------------------------------------------------------------ Curtain of Fire Fountains
    private static final int FONTS = 9;
    private static final Props.Model[] SPAT = {JuggernautModels.SPATTER0, JuggernautModels.SPATTER1}, SPAT_HOT = {JuggernautModels.SPATTER0_HOT, JuggernautModels.SPATTER1_HOT};
    private static float font(int i) { return 3.0f + 2.38f * i; }
    /** How high the curtain stands at a place along the line, from 0 to about 8.5: up fast with a leap, then boiling, then down from the near end on. */
    private static float jet(float z, float t) {
        float born = 10.5f + (z - 2) * 1.12f, up = 1 - (float) Math.pow(1 - clamp((t - born) / 6), 2.6), over = 1 + 0.22f * sin(PI * clamp((t - born) / 11)), gone = smooth((t - 56 - (z - 2) * 0.62f) / 8);
        return t < born ? 0 : (5.4f + 0.085f * z + 0.9f * sin(z * 1.7f)) * up * over * (1 - gone) * (1 + 0.05f * sin(t * 0.55f + z));
    }

    /** The fingers of the great fist go into the ground and pull it apart like bread. A crack runs away along the line with raised lips of earth, and out of it stand fountains of lava, side by side to one curtain that boils upwards and tears at its rim; what falls beside it sets to a low black wall on both sides. */
    private static void curtain(MagicMesh m, float t) {
        if (t >= 78) return;
        // the crack: earth, burning edge, lava
        float ran = 1.4f + 21.6f * smooth((t - 6) / 23), shut = smooth((t - 66) / 10); int n = 17;
        if (t > 6) {
            for (int i = 0; i <= n; i++) {
                float z = 1.3f + (ran - 1.3f) * i / n, tip = clamp((ran - z) / 2.2f) * clamp((z - 1.0f) / 0.8f), w = (0.52f + 0.10f * sin(z * 2.3f)) * tip * (1 - shut) + 0.03f, x = 0.16f * sin(z * 1.9f) + 0.09f * sin(z * 4.7f), lip = (0.30f + 0.16f * rnd(i, 21)) * tip * (1 - 0.8f * shut), sh = 0.78f + 0.22f * rnd(i, 22);
                for (int k = 0; k < 8; k++) {
                    float s = k < 4 ? -1 : 1; int e = k < 4 ? k : 7 - k; float xx = x + s * (e == 0 ? w + 0.55f * tip + 0.03f : e == 1 ? w + 0.20f * tip : w), y = e == 0 ? 0.02f : e == 1 ? lip : e == 2 ? lip * 0.55f : 0.05f; int g = (int) (255 * sh * (e == 0 ? 0.75f : e == 1 ? 1 : 0.7f));
                    if (e < 3) m.node(xx, y, z, (49 + 62 * cell(z * 0.55f)) / 256f, (145 + 14 * cell(e * 0.5f)) / 256f, 0xFF000000 | g << 16 | g << 8 | g); else m.node(x + s * w * 0.98f, y, z, (49 + 62 * cell(z * 0.55f)) / 256f, 146 / 256f, 0xFF000000);
                }
            }
            m.net(KIT_JUGGERNAUT, false, 8);
            for (int i = 0; i <= n; i++) { float z = 1.3f + (ran - 1.3f) * i / n, tip = clamp((ran - z) / 2.2f) * clamp((z - 1.0f) / 0.8f), w = (0.52f + 0.10f * sin(z * 2.3f)) * tip * (1 - shut) + 0.05f, x = 0.16f * sin(z * 1.9f) + 0.09f * sin(z * 4.7f); for (int k = 0; k < 3; k++) lava(m, x + (k - 1) * w, 0.10f + 0.10f * (k == 1 ? 1 : 0), z, k * 0.4f, z * 0.45f - t * 0.05f, 1 - 0.6f * shut * (k == 1 ? 0.4f : 1), 1, clamp((78 - t) / 4)); }
            m.net(KIT_JUGGERNAUT, false, 3);
        }
        // the curtain: two sheets a little apart that boil upwards, thicker where a fountain stands
        if (t > 10 && t < 77) {
            int c = m.some(42, 22);
            for (int s = 0; s < 2; s++) {
                for (int j = 0; j < 4; j++) for (int i = 0; i <= c; i++) {
                    float z = 2 + 20.8f * i / c, h = jet(z, t), off = (cell((z - 3) / 2.38f + 0.5f) - 0.5f) * 2, dome = (float) Math.sqrt(Math.max(0, 1 - off * off * 0.96f)), f = j / 3f, lap = 0.5f + 0.5f * sin(z * 2.6f + s * 2.1f - t * 0.35f);
                    float y = 0.05f + h * f * (0.40f + 0.36f * dome + 0.07f * lap) * (0.35f + 0.65f * smooth((z - 1.9f) / 1.1f)), x = (s == 0 ? -1 : 1) * (0.26f + 0.34f * dome * (1 - 0.35f * f) + 0.10f * lap * f) + 0.22f * sin(z * 0.9f + t * 0.16f + f * 2) * f;
                    lava(m, x, y, z, z * 0.42f + s * 0.5f, f * h * 0.24f - t * 0.13f + s * 0.37f, 1 - 0.16f * f, 1.0f - 0.26f * f * (1 - dome), h < 0.15f ? 0 : clamp(1.45f - 0.45f * f * f + (h > 1 ? 0 : h - 1)));
                }
                m.net(KIT_JUGGERNAUT, false, c + 1);
            }
            for (int i = 0; i < FONTS; i++) {
                float z = font(i), h = jet(z, t); if (h < 0.3f) continue;
                float beat = 0.5f + 0.5f * sin(t * 0.42f + i * 1.9f), top = h * (0.86f + 0.16f * beat), lean = 0.22f * sin(z * 0.9f + t * 0.16f + 2);
                for (int k = 0; k <= 6; k++) { float f = k < 4 ? k * 0.27f : k == 4 ? 0.90f : k == 5 ? 0.97f : 1; at(lean * f, top * f, z + 0.18f * sin(t * 0.2f + i) * f, k == 6 ? 0.05f : k == 5 ? 0.30f : k == 4 ? 0.46f + 0.06f * beat : 0.66f - 0.06f * k + 0.06f * sin(k * 2 - t * 0.9f + i), 1); }      // a round head, not a point
                rope(m, 4, t * 0.16f, 1); m.halo(lean, top * 0.9f, z, 0.3f, 1.9f, alpha(0xFFFF7A1E, 0.45f * clamp(h / 3)));
                for (int k = 0; k < m.some(2, 1) && h > 3; k++) {                       // gouts thrown out of its head, thick in front
                    float e = frac(t * 0.05f + rnd(i * 3 + k, 23)), a = i * 2.4f + k * 2.6f, far = 1.1f + 0.9f * rnd(i * 3 + k, 24), on = clamp(e * 6) * clamp((1 - e) * 5);
                    for (int q = 0; q <= 4; q++) { float g = Math.max(0, e - 0.20f + 0.20f * q / 4f), y = top * 0.92f + 1.7f * 4 * g * (1 - g) - top * 0.80f * g * g; at(lean + cos(a) * far * g, Math.max(0.1f, y), z + sin(a) * far * g * 1.4f, (q == 0 ? 0.03f : q == 1 ? 0.10f : q == 2 ? 0.19f : q == 3 ? 0.27f : 0.08f) * on, 1 - 0.3f * e); }
                    rope(m, 3, 0, 1);
                }
            }
        }
        // the black walls of spatter beside it
        for (int i = 0; i < 10; i++) {
            float z = 3.2f + 4.1f * (i / 2) + 1.3f * (i % 2), born = 15.5f + z * 1.12f, up = ease((t - born) / 7), down = smooth((t - 65 - 0.28f * z) / 6); if (up <= 0 || down >= 1) continue;
            turn(i % 2 == 0 ? 0 : PI, 0, 0); cooling(m, SPAT[(i / 2 + i) % 2], SPAT_HOT[(i / 2 + i) % 2], (i % 2 == 0 ? 1 : -1) * 0.78f, -2.3f * (1 - up) - 2.6f * down, z, 1.5f, clamp((t - born - 4) / 9));
        }
        // the head of the crack throws up clods
        if (t > 7 && t < 34) for (int i = 0; i < 8; i++) { float e = frac(t * 0.13f + i / 8f), then = t - e * 7.7f, z = 1.4f + 21.6f * smooth((then - 6) / 23), a = i * 2.4f, y = 1.7f * 4 * e * (1 - e) * (0.5f + 0.5f * rnd(i, 27)); if (then < 7 || then > 28) continue; turn(a, e * 6, 0); bit(m, i, cos(a) * (0.4f + 1.2f * e), y, z + sin(a) * 0.7f * e, 0.55f * (1 - 0.5f * e), i % 2 == 0); puff(m, i, t, cos(a) * (0.5f + e), 0.3f + 0.8f * e, z + sin(a) * e, 0.25f + 0.5f * e, ASH, 0.6f * (1 - e) * clamp(e * 8)); }
    }

    // ------------------------------------------------------------------ Seven Black Pillars
    private static final float PR = 6.1f;
    private static final float[] TALL = {1.00f, 0.78f, 1.12f, 0.86f, 1.05f, 0.74f, 0.94f};
    private static float stood(int k, float t) { return clamp((t - 13 - 1.75f * ((k * 3) % 7)) / 5); }
    private static float gone(int k, float t) { return clamp((t - 60 - 1.9f * ((k * 3) % 7)) / 9); }
    private static float high(int k, float t) { float u = stood(k, t), g = gone(k, t); return 8.9f * TALL[k] * ((1 - (float) Math.pow(1 - u, 2.4)) * (1 + 0.05f * sin(u * PI)) - g * g); }

    /** The two fists knock together, seven spots sink in and glow; out of them seven six-sided pillars of black glass push up as tall as trees, fire in their joints. Panes of smoky glass draw themselves shut between them, warm light stands inside. In the end the pillars go down again one after the other. */
    private static void pillars(MagicMesh m, float t) {
        if (t >= 82) return;
        for (int k = 0; k < 7; k++) {
            float a = TAU * (k + 0.5f) / 7, x = sin(a) * PR, z = cos(a) * PR, soft = smooth((t - 3 - 0.7f * ((k * 3) % 7)) / 7), g = gone(k, t), close = smooth((t - 70 - 1.4f * ((k * 3) % 7)) / 5), u = stood(k, t), h = high(k, t);
            if (soft > 0 && close < 1) {                                            // the soft spot: a dented pool with a raised rim
                int n = 10; for (int j = 0; j < 3; j++) for (int i = 0; i <= n; i++) { float b = TAU * i / n, q = (j == 0 ? 0.01f : j == 1 ? 1.35f : 1.75f) * soft * (1 - close) * (1 + 0.08f * sin(i * 2.6f + k)); lava(m, x + cos(b) * q, j == 1 ? 0.30f * soft * (1 - close) : j == 0 ? 0.10f : 0.02f, z + sin(b) * q, i * 0.3f, j * 0.5f + t * 0.03f, j == 2 ? 0.12f : j == 1 ? 0.5f : 1, 1, 1); } m.net(KIT_JUGGERNAUT, false, n + 1);
            }
            if (h > 0.05f) {
                float shake = u < 1 || g > 0 ? 0.03f * sin(t * 2.6f + k) : 0, s = 0.92f + 0.06f * TALL[k]; lean(k * 1.3f, sin(a), cos(a), 0.05f + shake + 0.16f * g * g);
                put(m, JuggernautModels.PILLAR, x + 0.4f * sin(a) * g, h - 9.0f * s, z + 0.4f * cos(a) * g, s);
            }
            if (u > 0 && u < 1 || g > 0 && g < 0.9f) for (int i = 0; i < 4; i++) { float e = frac(t * 0.11f + i / 4f), b = i * 1.7f + k; puff(m, i, t, x + cos(b) * (1.0f + 0.9f * e), 0.3f + 1.2f * e, z + sin(b) * (1.0f + 0.9f * e), 0.3f + 0.6f * e, i % 2 == 0 ? ASH : 0xFFC9BCC6, 0.75f * (1 - e) * clamp(e * 6)); }
            if (u > 0) fling(m, 30 + k, x, 0, z, 0.9f, 1.6f, 1.5f, 0.6f, 4, 2, (t - 13 - 1.75f * ((k * 3) % 7)) / 9);
        }
        // the panes
        for (int k = 0; k < 7; k++) {
            int o = (k + 1) % 7; float a = TAU * (k + 0.5f) / 7, b = TAU * (k + 1.5f) / 7, drawn = smooth((t - 23 - 0.6f * k) / 8), left = drawn * (1 - Math.max(clamp(gone(k, t) * 3), clamp(gone(o, t) * 3))); if (left <= 0.02f) continue;
            float hk = high(k, t) * 0.80f * drawn, ho = high(o, t) * 0.80f * drawn, beat = span(frac((t * 0.05f + k * 0.29f)), 0.0f, 0.35f, 0.45f, 0.9f);
            for (int j = 0; j < 4; j++) for (int i = 0; i < 4; i++) { float f = i / 3f, r = PR * (1 + 0.05f * sin(f * PI)), x = mix(sin(a), sin(b), f) * r, z = mix(cos(a), cos(b), f) * r, y = mix(hk, ho, f) * (1 - 0.10f * sin(f * PI) * j / 3f) * j / 3f; m.node(x, y, z, 0.5f, 0.5f, alpha(j == 0 ? 0xFFE0701C : j == 1 ? 0xFF7A3A3C : 0xFF3E2C50, left * (j == 0 ? 0.62f : 0.50f))); }
            m.net(SOFT, false, 4);
            for (int q = 0; q < 2; q++) { float f0 = 0.22f + 0.30f * q, w = q == 0 ? 0.10f : 0.045f; for (int j = 0; j < 3; j++) for (int i = 0; i < 2; i++) { float v = 0.12f + 0.38f * j, f = f0 + 0.26f * v + (i == 0 ? -w : w), x = mix(sin(a), sin(b), f) * PR * 1.03f, z = mix(cos(a), cos(b), f) * PR * 1.03f; m.node(x, mix(hk, ho, f) * v, z, 0.5f, 0.5f, alpha(LILAC, left * (j == 1 ? 0.55f : 0.12f) * (0.6f + 0.6f * beat))); } m.net(SOFT, false, 2); }      // window shine
            for (int i = 0; i <= 3; i++) { float f = i / 3f, r = PR * (1 + 0.05f * sin(f * PI)); m.point(mix(sin(a), sin(b), f) * r, mix(hk, ho, f) * (1 - 0.10f * sin(f * PI)), mix(cos(a), cos(b), f) * r, 0.10f, alpha(blend(LILAC, YELLOW, 1 - drawn), left)); } m.ribbon(SOFT, false, 0, 0.5f);
        }
        embers(m, t, 38, 0, 0.3f, 0, 4.2f, 5.5f, 22, span(t, 24, 32, 60, 72));
    }

    // ------------------------------------------------------------------ his great hand
    /** Middle of the great fist and the way the arm points, set by {@link #hand}. */
    private static float hx, hy, hz, ax, ay, az;
    /** Follows the right arm of a pose: rows of tick, how (0 smooth, 1 a blow, 2 runs out), forward, outward, lift of the body, turn of the body - the same rows as in the pose file. */
    private static void hand(float[] k, float t) {
        int i = 0; while (i < k.length - 12 && t >= k[i + 6]) i += 6;
        float w = clamp((t - k[i]) / (k[i + 6] - k[i])), how = k[i + 7]; w = how == 1 ? (float) Math.pow(w, 2.4) : how == 2 ? ease(w) : smooth(w);
        float f = (float) Math.toRadians(mix(k[i + 2], k[i + 8], w)), o = (float) Math.toRadians(mix(k[i + 3], k[i + 9], w)), lift = mix(k[i + 4], k[i + 10], w), y = (float) Math.toRadians(mix(k[i + 5], k[i + 11], w)), c = cos(y), s = sin(y);
        float x = -sin(o), z = cos(o) * sin(f); ax = x * c + z * s; ay = -cos(o) * cos(f); az = z * c - x * s; hx = -0.3125f * c + 0.72f * ax; hz = 0.3125f * s + 0.72f * az; hy = 1.375f + lift + 0.72f * ay;
    }
    /** Up and front given (length 1, square to each other): the side follows. */
    private static void stand(float upx, float upy, float upz, float x, float y, float z) { ux = upx; uy = upy; uz = upz; fx = x; fy = y; fz = z; sx = uy * fz - uz * fy; sy = uz * fx - ux * fz; sz = ux * fy - uy * fx; }
    /** Up = the way dx, dy, dz; the front as near to straight up as that allows, rolled round it. */
    private static void along(float dx, float dy, float dz, float roll) {
        float l = 1 / Math.max(1e-4f, (float) Math.sqrt(dx * dx + dy * dy + dz * dz)); dx *= l; dy *= l; dz *= l; float x = 0, y = 1, z = 0; if (Math.abs(dy) > 0.97f) { y = 0; z = 1; }
        float d = x * dx + y * dy + z * dz; x -= dx * d; y -= dy * d; z -= dz * d; l = 1 / Math.max(1e-4f, (float) Math.sqrt(x * x + y * y + z * z)); x *= l; y *= l; z *= l;
        float bx = dy * z - dz * y, by = dz * x - dx * z, bz = dx * y - dy * x, c = cos(roll), q = sin(roll); stand(dx, dy, dz, x * c + bx * q, y * c + by * q, z * c + bz * q);
    }
    /** A ball of lava that is never quite round. */
    private static void lump(MagicMesh m, float t, float x, float y, float z, float r, float wob, float heat, float on) {
        if (r < 0.02f || on < 0.3f) return;
        for (int j = 0; j <= 5; j++) for (int i = 0; i <= 8; i++) { float p = PI * j / 5, a = TAU * i / 8, q = r * (1 + wob * sin(a * 2 + t * 0.55f + j) + wob * 0.6f * sin(p * 3 - t * 0.7f)), yy = cos(p); lava(m, x + cos(a) * sin(p) * q, y + yy * q, z + sin(a) * sin(p) * q, i * 0.25f + t * 0.02f, j * 0.4f, heat, 0.80f + 0.20f * clamp(0.4f + 0.6f * yy), on); }
        m.net(KIT_JUGGERNAUT, false, 9);
    }

    // ------------------------------------------------------------------ Kilnfist
    private static final float[] KILN = {0, 0, 11, 20, 0, 0, 4, 0, 66, -24, 0, 0, 8.5f, 0, 70, -26, 0, 0, 11.2f, 0, 22, 34, -0.08f, -34, 13, 1, 90, 26, -0.10f, 30, 24, 0, 88, 24, -0.10f, 26, 30, 0, 88, 24, -0.10f, 26, 32, 1, 62, 28, 0, 8, 42, 0, 11, 20, 0, 0};

    /** The fist hangs in its own furnace until a skin of melting glass runs over it; the blow throws that skin forward as one great splash, torn into fingers, which sets to black glass from the tips back while it still flies. It rings, and falls apart. */
    private static void kiln(MagicMesh m, float t) {
        if (t >= 42) return;
        hand(KILN, t); float heat = smooth((t - 1) / 7), off = smooth((t - 13.4f) / 5);
        if (heat > 0 && off < 1) { along(-ax, -ay, -az, 0); put(m, JuggernautModels.GLOVE, hx + ax * 0.26f, hy + ay * 0.26f, hz + az * 0.26f, 1.24f + 0.05f * sin(t * 0.9f) * heat, 0, 0, Math.max(1 - heat, off)); embers(m, t, 41, hx + ax * 0.3f, hy + 0.3f, hz + az * 0.3f, 0.45f, 1.5f, 8, heat * (1 - off)); }
        if (t < 13) for (int i = 0; i < 4; i++) { float e = clamp((t - 3 - 1.7f * i) / 4.5f); if (e <= 0 || e >= 1) continue; float x = hx + 0.35f * sin(i * 2.3f), z = hz + 0.3f * cos(i * 1.7f), y = (hy - 0.5f) * (1 - e * e); at(x, y + 0.42f * (1 - e), z, 0.02f, 1); at(x, y + 0.14f, z, 0.07f, 1); at(x, y, z, 0.12f, 1); at(x, y - 0.12f, z, 0.03f, 1); rope(m, 5, 0, 1); }
        float grow = ease((t - 12.6f) / 3.4f), set = clamp((t - 15.5f) / 7.5f), fall = t - 31; if (t < 12.6f) return;
        hand(KILN, Math.min(t, 13)); float px = hx + ax * 0.35f, py = hy + 0.05f, pz = hz + az * 0.35f, S = 1.0f * (0.25f + 0.75f * grow) * (1 + 0.04f * sin(PI * clamp((t - 14) / 5))), ring = t > 24 && t < 31 ? 0.02f * sin((t - 24) * 4) * (31 - t) / 7 : 0;
        if (fall < 0) { along(0.02f, -0.22f, 1, 0.80f + ring); cooling(m, JuggernautModels.SPLASH, JuggernautModels.SPLASH_HOT, px, py, pz, S, set); }
        else for (int i = 0; i < 4; i++) {
            float c = clamp((fall - 0.9f * (3 - i)) / 6.5f), g = c * c; if (c >= 1) continue; along(0.02f, -0.22f - 0.4f * g, 1, 0.80f + (i % 2 == 0 ? 0.5f : -0.6f) * g);
            Props.thing(m, KIT_JUGGERNAUT, JuggernautModels.SPLASH, px + (i % 2 == 0 ? 0.3f : -0.4f) * g, py - (py + 0.9f + 0.4f * i) * g, pz + 0.5f * g, ux, uy, uz, sx, sy, sz, S * (1 - 0.25f * g), i * 1.6f, i == 3 ? 99 : i * 1.6f + 1.6f, 1, 0, 0, smooth((c - 0.6f) * 2.5f));
        }
        fling(m, 42, 0, 1.6f, 4.2f, 1.6f, 1.8f, 0.8f, 1.1f, 14, 0, fall / 10); roll(m, t, 43, 0, 3.6f, 0.5f, 3.4f, 0.8f, 9, (t - 32) / 9.5f, 0.8f);
        for (int i = 0; i < 7; i++) { float e = clamp((t - 13.2f - 0.25f * i) / 7); if (e <= 0 || e >= 1) continue; float a = i * 2.4f, r = 0.5f + 2.3f * rnd(i, 44) * e, z = pz + 1.2f + 5.4f * ease(e), y = py + 0.5f + sin(a) * r * 0.7f - 1.9f * e * e + 0.7f * e; if (y < 0.1f) continue; float s = 0.17f * (1 - 0.5f * e); at(cos(a) * r * 0.7f, y - 0.05f, z - 1.1f * (1 - e), 0.02f, 1); at(cos(a) * r, y, z - 0.2f, s * 0.6f, 1); at(cos(a) * r, y, z, s, 1 - e); at(cos(a) * r, y - 0.05f, z + 0.16f, 0.02f, 1 - e); rope(m, 4, 0, 1); }
    }

    // ------------------------------------------------------------------ Aim at Me
    /** Behind them their own shape comes up out of the ground, three times as tall, black against the sky. A line of light down the middle of its breast; the two slabs swing open like the doors of a furnace, and the glow falls out over the ground in front in one broad flood full of sparks. The doors slam, the light is cut off. */
    private static void oven(MagicMesh m, float t) {
        if (t >= 54) return;
        float rise = smooth((t - 1) / 10), sink = smooth((t - 44.5f) / 9), open = t < 38 ? 1 - (float) Math.pow(1 - clamp((t - 12.5f) / 5), 3) : 1 - (float) Math.pow(clamp((t - 38) / 4), 2.4), crack = smooth((t - 8) / 4) * (t < 42 ? 1 : 0), shake = t > 42 && t < 46 ? 0.05f * sin((t - 42) * 4) * (46 - t) / 4 : 0, z0 = -2.9f, y0 = -8.4f * (1 - rise + sink) + 0.05f * sin(t * 0.25f);
        if (rise <= 0) return;
        float over = 0.05f * (open - 1 + rise) + shake; turn(0, over, 0); put(m, JuggernautModels.GIANT, 0, y0, z0, 1.06f);
        for (int i = 0; i < 2; i++) { float s = i == 0 ? 1 : -1; turn(s * (0.03f * crack + 2.05f * open), 0, 0); if (y0 + 6 > 0) put(m, i == 0 ? JuggernautModels.BREAST_L : JuggernautModels.BREAST_R, s * 1.56f, y0 + 1.59f, z0 + 1.08f, 1.06f); }
        if (rise < 1 || sink > 0) for (int i = 0; i < 8; i++) { float e = frac(t * 0.09f + i / 8f), a = PI * i / 7 - 0.1f; puff(m, i, t, cos(a) * (2.6f + 1.2f * e), 0.2f + 0.9f * e, z0 + 0.6f + sin(a) * (0.6f + 1.2f * e), 0.35f + 0.5f * e, i % 2 == 0 ? ASH : SOOT, 0.8f * (1 - e) * clamp(e * 7) * clamp(rise * 6) * (1 - sink * sink)); }
        // the line between the slabs, then the flood
        float zc = z0 + 1.70f; if (crack > 0 && open < 0.3f) for (int k = 0; k <= 4; k++) { m.point(0, y0 + 1.6f + 2.9f * k / 4f, zc, 0.10f * crack * (1 - Math.abs(k - 2) * 0.3f), PALE); if (k == 4) m.ribbon(SOFT, false, 0.5f, 0); }
        float w = open * (1 - sink); if (w > 0.03f && t > 12) {
            float far = 9.2f * ease((t - 13.5f) / 5) * (t > 38 ? open : 1);
            for (int layer = 0; layer < 2; layer++) {
                float in = layer == 0 ? 1 : 0.62f;
                for (int j = 0; j <= 6; j++) for (int i = 0; i <= 12; i++) {
                    float f = j / 6f, a = TAU * i / 12, c = cos(a), s = sin(a), q = 1 / (float) Math.pow(Math.pow(Math.abs(c), 3) + Math.pow(Math.abs(s), 3), 0.3333), half = mix(1.40f * w, 5.6f, f) * in, top = mix(4.5f, 5.4f, f), low = mix(1.75f, -0.4f, clamp(f * 2.6f)), heave = 0.10f * sin(t * 0.5f + f * 7 + i) * f, y = (top + low) / 2 + s * q * (top - low) / 2 * (0.4f + 0.6f * in) + heave, x = c * q * half + heave, z = z0 + 1.0f + (far + 1.9f) * f;
                    float near = clamp((z - 0.7f) / 1.6f), on = clamp(w * 1.5f) * (layer == 0 ? mix(0.30f, 0.74f, near) : mix(0.10f, 0.72f, near)) * (1 - f * f * f) * (1 - 0.25f * f) * (s > 0 ? 1 - 0.9f * s * s * s : 1);
                    m.node(x, Math.max(0.06f, y), z, 0.5f, 0.5f, alpha(layer == 0 ? blend(ORANGE, RED, clamp(f * 1.1f + 0.3f * Math.abs(s) - 0.1f)) : blend(YELLOW, ORANGE, clamp(f * 1.3f + 0.4f * Math.abs(s))), on));
                }
                m.net(SOFT, false, 13);
            }
            for (int j = 0; j <= 6; j++) for (int i = 0; i <= 6; i++) { float f = j / 6f, x = (i / 3f - 1) * mix(1.6f, 5.4f, f), z = -0.6f + (far - 0.4f) * f, e = 1 - Math.abs(i / 3f - 1); m.node(x, 0.08f, z, 0.5f, 0.5f, alpha(blend(PALE, ORANGE, clamp(0.2f + f + (1 - e) * 0.5f)), clamp(w * 1.5f) * (1 - f * f) * Math.min(1, e * 2.2f) * 0.85f)); } m.net(SOFT, false, 7);
            for (int i = 0; i < 5; i++) { float a = (i - 2) * 0.30f + 0.05f * sin(t * 0.13f + i * 2), y = 3.1f + 0.7f * sin(i * 2.6f); for (int k = 0; k <= 3; k++) { float f = k / 3f; m.point(sin(a) * (far + 1) * f + (i - 2) * 0.42f * w, mix(y, 1.2f + 0.9f * sin(i * 1.9f + 1), f), z0 + 1.5f + cos(a) * (far + 0.6f) * f, 0.12f + 0.55f * f, alpha(blend(WHITE, YELLOW, f), 0.95f * w * (1 - f) * (0.7f + 0.3f * sin(t * 0.3f + i * 2)))); } m.ribbon(SOFT, false, 0.5f, 0); }
            for (int i = 0, n = m.some(26, 12); i < n; i++) { float e = frac(t * (0.030f + 0.018f * rnd(i, 51)) + rnd(i, 52)), a = (rnd(i, 53) - 0.5f) * 1.2f, d = (far + 1) * e, y = 1.6f + 2.6f * rnd(i, 54) + 0.5f * sin(e * 9 + i) - e * 0.6f, s = 0.22f * w * clamp(e * 8) * clamp((1 - e) * 4); m.sprite(SPARK, false, sin(a) * d + (rnd(i, 55) - 0.5f) * 2, y, z0 + 1.6f + cos(a) * d, s, i + t * 0.1f, i % 3 == 0 ? PALE : i % 3 == 1 ? YELLOW : ORANGE); }
        }
        fling(m, 56, 0, 3.4f, z0 + 2.0f, 0.4f, 2.2f, 0.9f, 0.55f, 10, 8, (t - 41.6f) / 8);
    }

    // ------------------------------------------------------------------ Broken Shackles
    private static final float[] HAUL = {0, 0, 11, 20, 0, 0, 4, 0, 48, 16, -0.12f, 0, 14, 0, 48, 16, -0.12f, 0, 18, 1, 30, 14, -0.18f, 0, 20, 0, 52, 14, -0.12f, 0, 25, 1, 104, 26, -0.14f, -26, 28, 0, 84, 16, -0.10f, -8, 33, 1, 128, 30, -0.14f, -38, 38, 0, 112, 28, -0.14f, -30, 41, 1, 60, 30, 0, 0, 52, 0, 11, 20, 0, 0};

    /** The chain at his wrist grows, link by link and red hot, down into the ground. Where the foes are three golden shackles as tall as a man come up like traps, gape, and snap shut; then the chain is hauled in, and they plough towards the middle through burning furrows, until they break. */
    private static void shackles(MagicMesh m, float t) {
        if (t >= 52) return;
        hand(HAUL, t); float gone = smooth((t - 41) / 5), wx = hx - ax * 0.30f, wy = hy - ay * 0.30f, wz = hz - az * 0.30f, tx = -0.55f, tz = 1.55f; int links = 5;
        if (gone < 1) for (int i = 0; i < links; i++) {
            float on = clamp((t - 1.5f - 1.35f * i) / 1.6f); if (on <= 0) break; float f = (i + 0.5f) / (links - 0.5f), g = (i + 0.9f) / (links - 0.5f), slack = t > 18 ? 0.25f : 0.8f;
            float x = mix(wx, tx, f), z = mix(wz, tz, f) + slack * 0.35f * sin(f * PI), y = mix(wy, -0.1f, f) - slack * 0.45f * sin(f * PI), X = mix(wx, tx, g), Z = mix(wz, tz, g) + slack * 0.35f * sin(g * PI), Y = mix(wy, -0.1f, g) - slack * 0.45f * sin(g * PI); if (y < -0.25f) continue;
            along(X - x, Y - y, Z - z, 0); float qx = ux, qy = uy, qz = uz, c = i % 2 == 0 ? 1 : 0; stand(c == 1 ? sx : fx, c == 1 ? sy : fy, c == 1 ? sz : fz, qx, qy, qz);
            float s = 1.0f * (0.3f + 0.7f * on) * (1 - gone); put(m, JuggernautModels.LINK, x, y, z, s); float cool = clamp((t - 6 - 1.35f * i) / 26); if (cool < 0.95f) put(m, JuggernautModels.LINK_HOT, x, y, z, s * 1.03f, 0, 0, cool);
        }
        if (t > 9 && gone < 1) { lump(m, t, tx, 0.0f, tz, 0.34f * clamp((t - 9) / 2) * (1 - gone), 0.10f, 1, 1); for (int i = 0; i < 3; i++) { float e = frac(t * 0.08f + i / 3f); puff(m, i, t, tx + 0.3f * sin(i * 2f), 0.2f + 0.9f * e, tz, 0.2f + 0.3f * e, ASH, 0.6f * (1 - e) * clamp(e * 6)); } }
        // the traps
        m.hold(8); float drag = 0.45f * smooth((t - 20.5f) / 4.5f) + 0.55f * smooth((t - 29) / 4), burst = clamp((t - 38) / 9);
        if (t > 8) lump(m, t, 0, 0.0f, 8, 0.95f * smooth((t - 9) / 5) * (1 - smooth((t - 43) / 7)), 0.06f, 1, 1);
        for (int k = 0; k < 3; k++) {
            float a = 0.52f + TAU * k / 3, ca = cos(a), sa = sin(a), r = mix(4.0f, 1.55f, drag), x = ca * r, z = 8 + sa * r, up = 1 - (float) Math.pow(1 - clamp((t - 8.5f - 0.8f * k) / 5), 2.5), S = 1.95f, h = k == 0 ? 0.0f : k == 1 ? 1.0f : -0.95f, hxx = cos(h), hzz = sin(h);
            float gape = 0.12f + 0.72f * smooth((t - 11 - 0.6f * k) / 4), th = t < 16 ? gape : gape * (1 - (float) Math.pow(clamp((t - 16) / 2), 2.4)), jolt = t > 18 ? 0.05f * sin((t - 18) * 3) * Math.max(0, 1 - (t - 18) / 4) : 0; if (up <= 0) continue;
            // its furrow
            if (drag > 0.02f && t < 50) { float cool = clamp((t - 32) / 14), far = 4.4f; for (int j = 0; j <= 5; j++) { float q = mix(far, Math.min(far, r + 0.2f), j / 5f), w = 0.42f * (0.6f + 0.4f * rnd(j + k * 7, 61)) * (j == 0 ? 0.15f : 1) * (1 - smooth((t - 44) / 6)); for (int i = 0; i < 4; i++) { float o = (i < 2 ? -1 : 1) * w * (i == 0 || i == 3 ? 1.7f : 0.8f); lava(m, ca * q - sa * o, i == 0 || i == 3 ? 0.03f : 0.12f, 8 + sa * q + ca * o, i * 0.3f, q * 0.5f, i == 0 || i == 3 ? 0.08f : 1 - 0.75f * cool, 1, 1); } } m.net(KIT_JUGGERNAUT, false, 4); }
            for (int half = 0; half < 2 && burst < 1; half++) {
                float s = half == 0 ? 1 : -1, open = th + jolt + 1.35f * ease(burst), c = cos(open), n = sin(open), nx = -hzz * s, nz = hxx * s, b = burst; stand(hxx * s, 0, hzz * s, nx * n, c, nz * n);
                float ox = nx * 1.6f * ease(b), oz = nz * 1.6f * ease(b), y = -4.2f * (1 - up) - 0.10f + S * 0.75f * (0.98f - 0.95f * cos(Math.min(th, 0.9f)) - 0.03f) + 2.4f * 4 * b * (1 - b) * 0.45f - 3.4f * b * b; if (up < 1) { if (y + 3.9f < 0.1f) continue; }
                float glow = clamp((t - 31.6f - 1.8f * k) / 1.8f); if (glow < 1) Props.thing(m, KIT_JUGGERNAUT, JuggernautModels.JAW, x + ox, y, z + oz, ux, uy, uz, sx, sy, sz, S * (1 - 0.3f * b), -99, 99, 1, 0, 0, 0);
                if (glow > 0.1f) Props.thing(m, KIT_JUGGERNAUT, JuggernautModels.JAW_HOT, x + ox, y, z + oz, ux, uy, uz, sx, sy, sz, S * (1 - 0.3f * b) * 1.02f, -99, 99, 1, 0, 0, 1 - glow);
            }
            // the chain that drags it
            float pull = clamp((t - 17.2f) / 1.5f) * (1 - clamp((t - 37) / 2)); if (pull > 0) { float len = r - 0.6f; int n = 3; for (int i = 0; i < n; i++) { float f = (i + 0.5f) / n, q = 0.6f + len * f, y = 0.25f + 0.75f * f * pull + 0.15f * sin(f * PI); along(ca * len, 0.75f * pull, sa * len, 0); float qx = ux, qy = uy, qz = uz; boolean flat = i % 2 == 0; stand(flat ? sx : fx, flat ? sy : fy, flat ? sz : fz, qx, qy, qz); put(m, JuggernautModels.LINK_HOT, ca * q, y, 8 + sa * q, Math.min(1.75f, len * 0.62f + 0.35f) * pull); } }
            fling(m, 62 + k, x, 0, z, 0.5f, 1.4f, 0.9f, 0.6f, 4, 2, (t - 17.6f) / 8); if (t > 20) for (int i = 0; i < 3; i++) { float e = frac(t * 0.1f + i / 3f); puff(m, i, t, x + ca * (0.5f + 1.1f * e), 0.3f + 0.6f * e, z + sa * (0.5f + 1.1f * e), 0.3f + 0.35f * e, i % 2 == 0 ? ASH : SOOT, 0.8f * (1 - e) * clamp(e * 6) * clamp(1 - Math.abs(t - 28) / 9)); }
        }
        fling(m, 66, 0, 0.8f, 8, 1.2f, 4.0f, 1.8f, 0.8f, 14, 10, (t - 38) / 12); m.hold(-1);
    }

    // ------------------------------------------------------------------ Blown Glass
    private static final float BR = 4.5f;
    /** Half the width of the bubble at a place along its height (0 foot, 1 top): a bulb that stands on a narrower foot. */
    private static float bulb(float v) { float p = v * 0.94f + 0.13f; return (float) Math.pow(sin(PI * Math.min(1, p) * 0.96f), 0.62); }

    /** A drop of honey-coloured glass comes out of the furnace in his breast on a long breath and is blown up round them all, wobbling, streaks turning in its skin, a thick foot below, a twisted neck above. It cools from the top: smoky, then clear, with the sky in it. At the end one crack runs round it, and it bursts outwards. */
    private static void blown(MagicMesh m, float t) {
        if (t >= 58) return;
        float drop = smooth((t - 2.5f) / 4), blow = 1 - (float) Math.pow(1 - clamp((t - 6) / 10), 2.2), wob = Math.max(0, 1 - Math.abs(t - 13) / 13), cool = clamp((t - 17) / 13), clear = clamp((t - 27) / 12), burst = clamp((t - 50) / 8);
        if (t < 8 && drop > 0) { float x = 0, y = 1.15f + 0.1f * drop, z = 0.45f + 0.75f * drop, r = 0.16f + 0.30f * drop; at(0, 1.12f, 0.25f, 0.10f, 1); at(0, 1.14f, mix(0.3f, z, 0.6f), 0.08f, 1); at(x, y, z, 0.12f, 1); rope(m, 5, t * 0.1f, 1); lump(m, t, x, y, z + r * 0.5f, r, 0.08f, 1, 1); }
        if (t > 6 && burst <= 0) {
            float R = 0.45f + (BR - 0.45f) * blow, H = R * 1.28f, cy = mix(0.9f, 0, clamp(blow * 1.7f)), cz = mix(1.3f, 0, smooth(blow)); int n = 18, rows = 9;
            float eye = (float) Math.atan2(m.eye(2) - cz, m.eye(0));
            for (int side = 0; side < 2; side++) { for (int j = 0; j <= rows; j++) for (int i = 0; i <= n / 2; i++) {
                float v = j / (float) rows, a = eye + PI / 2 + PI * side + TAU * i / n, r = R * bulb(v) * (1 + 0.085f * wob * sin(a * 2 + t * 0.55f + v * 3) + 0.035f * wob * sin(a * 3 - t * 0.8f)), y = cy + H * v * (1 + 0.05f * wob * sin(t * 0.7f)), c = clamp(cool * 1.7f - (1 - v)), k = clamp(clear * 1.6f - (1 - v) * 0.6f), streak = 0.5f + 0.5f * sin(a * 3 + v * 3.4f + t * 0.10f + 1.2f * sin(v * 5));
                int hot = blend(ORANGE, YELLOW, streak), dark = blend(0xFF3C2A34, 0xFF8A5E3C, streak), day = blend(0xFFB9A2C4, 0xFFFFFFFF, streak * 0.6f); float on = mix(mix(0.50f + 0.28f * streak, 0.42f + 0.30f * streak, c), 0.10f + 0.26f * streak * streak, k);
                m.node(cos(a) * r, y, cz + sin(a) * r, 0.5f, 0.5f, alpha(blend(blend(hot, dark, c), day, k), on));
            }
            m.net(SOFT, false, n / 2 + 1); }                                 // the far half first, so that both show
            // the rim you see it by, the window in its shoulder
            float show = clamp(cool * 2 - 0.3f); if (show > 0) for (int w = 0; w < 2; w++) {                       // two long soft gleams that bend with the glass, always on the side you see
                float mid = eye + (w == 0 ? 0.80f : -0.95f), low = w == 0 ? 0.30f : 0.62f, high = w == 0 ? 0.90f : 0.86f, fat = w == 0 ? 0.13f : 0.07f;
                for (int q = 0; q <= 7; q++) for (int k = -2; k <= 2; k++) { float f = q / 7f, v = mix(low, high, f), a = mid + k * 0.5f * fat * (1.2f - 0.4f * f), r = R * bulb(v) * 1.012f; m.node(cos(a) * r, cy + H * v, cz + sin(a) * r, 0.5f, 0.5f, alpha(WHITE, show * (k == 0 ? 0.92f : Math.abs(k) == 1 ? 0.75f : 0) * (float) Math.sqrt(4 * f * (1 - f)))); }
                m.net(SOFT, false, 5);
            }
            turn(t * 0.004f, 0, 0); float set = clamp((t - 24) / 12);
            put(m, JuggernautModels.FOOT, 0, cy + 0.04f, cz, R * bulb(0) * 1.0f, 0, 0, 0); if (set < 1) put(m, JuggernautModels.FOOT_HOT, 0, cy + 0.05f, cz, R * bulb(0) * 1.012f, 0, 0, set);
            float ns = R * 0.42f; put(m, JuggernautModels.NECK, 0, cy + H * 0.985f, cz, ns); float nc = clamp((t - 13) / 9); if (nc < 1) put(m, JuggernautModels.NECK_HOT, 0, cy + H * 0.985f, cz, ns * 1.012f, 0, 0, nc);
            // blows that only ring on it
            for (int h = 0; h < 2; h++) { float e = (t - 30 - 8 * h) / 7; if (e <= 0 || e >= 1) continue; float a0 = h == 0 ? 0.2f : 2.7f, v0 = 0.42f; for (int k = 0; k < 2; k++) { float q = clamp(e * 1.15f - 0.2f * k); if (q <= 0) continue; for (int i = 0; i <= 14; i++) { float b = TAU * i / 14, v = clamp(v0 + 0.33f * q * sin(b)), a = a0 + 0.95f * q * cos(b), r = R * bulb(v) * 1.02f; m.point(cos(a) * r, cy + H * v, cz + sin(a) * r, 0.16f * (1 - q) + 0.03f, alpha(k == 0 ? YELLOW : WHITE, 1 - q)); } m.ribbon(SOFT, false, 0.5f, 0.5f); } }
            float run = clamp((t - 46.8f) / 3); if (run > 0) for (int d = 0; d < 2; d++) { int nn = 14; for (int i = 0; i <= nn; i++) { float f = i / (float) nn * run, a = 1.9f + (d == 0 ? 1 : -1) * PI * f, v = 0.50f + 0.055f * sin(i * 2.4f) + 0.05f * sin(i * 1.1f), r = R * bulb(v) * 1.02f; m.point(cos(a) * r, cy + H * v, cz + sin(a) * r, 0.085f * (1 - 0.6f * f), i % 2 == 0 ? WHITE : 0xFF5B4668); } m.ribbon(SOFT, false, 0.5f, 0); }
        }
        if (burst > 0 && burst < 1) for (int i = 0, n = m.some(34, 18); i < n; i++) {
            float v = 0.08f + 0.88f * ((i + 0.5f) / n), a = i * 2.4f, r = BR * bulb(v), e = burst, d = r + (1.6f + 1.4f * rnd(i, 71)) * ease(e), y = BR * 1.28f * v + 0.8f * 4 * e * (1 - e) * rnd(i, 72) - (BR * 1.28f * v + 0.2f) * e * e, q = (rnd(i, 73) - 0.5f) * 5 * e; if (y < 0.05f) continue;
            float cv = clamp(0.2f + v), ny = sin((v - 0.42f) * 2.2f), nr = cos((v - 0.42f) * 2.2f); along(cos(a) * nr * cos(q) - sin(a) * sin(q), ny + 0.2f * sin(q * 2), sin(a) * nr * cos(q) + cos(a) * sin(q), i + q); put(m, JuggernautModels.SHELL_CLEAR, cos(a) * d, y, sin(a) * d, 2.1f * (1 - 0.45f * e) * clamp((1 - e) * 5), 0, 0, 0);
        }
    }

    // ------------------------------------------------------------------ Red River Road
    private static final Props.Model[] RAFT = {JuggernautModels.RAFT0, JuggernautModels.RAFT1, JuggernautModels.RAFT2}, FLOE = {JuggernautModels.FLOE0, JuggernautModels.FLOE1, JuggernautModels.FLOE2, JuggernautModels.FLOE3};
    /** How far he has run by tick t: the effect goes with him, so what stands in the world is drawn that much further back. */
    private static float ran(float t) { float u = 1 - clamp((t - 7) / 9); return 9.4f * (1 - u * u); }

    /** The ground under him gives way like wax; then he goes, shoulder first, and ploughs it up into two heavy bow waves of lava, higher than he is. Behind him a river lies open, bright in the middle, crusts turning on it, its banks shoved up; it goes dark from the far end and falls to ash. */
    private static void river(MagicMesh m, float t) {
        if (t <= 1 || t >= 38) return;
        float back = ran(t), soft = smooth((t - 1) / 6), cold = clamp((t - 17) / 15), end = smooth((t - 32) / 6), speed = span(t, 6.5f, 9, 14, 20); int n = 18;
        // the river: the skin of the ground at its edges, lava in the middle
        for (int j = 0; j <= n; j++) {
            float f = j / (float) n, z = mix(-back - 1.3f * soft, 1.0f * soft, f), wz = z + back, w = (1.15f + 0.18f * sin(wz * 1.9f) + 0.10f * sin(wz * 4.3f)) * soft * clamp(f * 6) * clamp((1 - f) * 6 + 0.1f) * (1 - 0.6f * end), x0 = 0.22f * sin(wz * 0.8f), c = clamp(cold * 1.9f - f * 0.9f);
            for (int i = 0; i < 7; i++) { float q = i / 3f - 1, b = Math.abs(q), heat = (b > 0.9f ? 0.10f : b > 0.5f ? 0.80f : 1) * (1 - c * (0.85f + 0.15f * sin(i * 5 + j * 3))); lava(m, x0 + q * w, b > 0.9f ? 0.03f : 0.12f + 0.05f * sin(wz * 2 + i * 2 - t * 0.4f) * (1 - c), z, q * 0.75f + 0.3f * sin(wz), wz * 0.42f + t * 0.03f * (1 - b), heat, 1, clamp((1 - end) * 3)); }
        }
        m.net(KIT_JUGGERNAUT, false, 7);
        for (int i = 0; i < 9; i++) { float wz = 0.3f + 1.05f * i, z = wz - back, on = clamp((back - wz) / 0.8f) * (1 - end); if (on <= 0) continue; float x = 0.50f * sin(i * 2.4f), bob = 0.05f * sin(t * 0.4f + i * 2) * (1 - cold); turn(i * 1.3f + t * 0.05f * (i % 2 == 0 ? 1 : -1) * (1 - cold), 0.10f * sin(t * 0.3f + i) * (1 - cold), 0); put(m, RAFT[i % 3], x, 0.24f + bob, z, 0.72f * on); }
        for (int i = 0; i < 8; i++) { float wz = 0.6f + 2.35f * (i / 2) + 0.9f * (i % 2), z = wz - back, on = clamp((back - wz - 0.4f) / 1.2f), s = i % 2 == 0 ? 1 : -1; if (on <= 0 || end >= 1) continue; turn(s > 0 ? 0 : PI, 0, 0); put(m, JuggernautModels.BANK, s * 1.05f, -0.9f * (1 - ease(on)) - 1.1f * end, z, 1.4f); }
        // the bow waves
        if (speed > 0.02f) for (int s = -1; s <= 1; s += 2) {
            for (int j = 0; j <= 9; j++) for (int i = 0; i < 6; i++) {
                float f = j / 9f, v = i / 5f, tall = 3.1f * speed * sin(PI * (float) Math.pow(0.02f + f * 0.98f, 0.9)) * (0.93f + 0.10f * sin(j * 1.5f + t * 0.8f + s)), arc = v * 1.9f, out = 0.55f + 1.35f * f, z = 0.75f - 6.2f * f - 0.6f * v * f;
                lava(m, s * (out + (1 - cos(arc)) * 0.75f * (0.4f + f) * speed + (i == 5 ? 0.12f : 0)), Math.max(0.02f, tall * sin(Math.min(arc, 1.75f)) * (i == 5 ? 0.90f : 1)), z, j * 0.33f + t * 0.22f, v * 1.1f - t * 0.10f, 1 - 0.25f * f, 0.78f + 0.22f * v, clamp(1.4f - (v > 0.85f ? 0.55f : 0) - f * f * 0.5f));
            }
            m.net(KIT_JUGGERNAUT, false, 6);
        }
        if (t > 7 && t < 24) for (int i = 0; i < 12; i++) { float e = frac(t * 0.12f + i / 12f), then = t - e * 8.3f; if (then < 7 || then > 15) continue; int s = i % 2 == 0 ? 1 : -1; float z = ran(then) - back - 0.6f, y = 1.9f + 1.5f * 4 * e * (1 - e) * rnd(i, 81) - 2.0f * e * e; if (y < 0.1f) continue; turn(i, e * 7, 0); bit(m, i, s * (1.1f + 1.7f * e), y, z, 0.62f * (1 - 0.4f * e), i % 3 != 0); }
        for (int i = 0, k = m.some(12, 7); i < k; i++) { float e = frac(t * 0.05f + rnd(i, 82)), wz = 9.4f * rnd(i, 83), z = wz - back, on = clamp((cold * 1.9f - 1 + 1 - wz / 9.4f * 0.9f) * 1.4f) * clamp((back - wz) * 2) * clamp((38 - t) / 4); if (t > 16) puff(m, i, t, 0.9f * sin(i * 3f), 0.35f + 1.5f * e, z, 0.3f + 0.5f * e, i % 2 == 0 ? ASH : SOOT, 0.8f * on * (1 - e) * clamp(e * 6)); }
        for (int s = -1; s <= 1; s += 2) if (t < 8) embers(m, t, 84 + s, s * 0.2f, 0.4f, 0.3f, 0.4f, 1.3f, 5, soft);
    }

    // ------------------------------------------------------------------ Thin Crust
    private static final float CR = 6.5f;
    /** The knee is up, and under it the ground already shines through. The stamp: all round the ground is only a dark, thin crust; it cracks like the ice of a pond, light shoots up out of every crack, great floes of black glass stand up on their edges with burning rims, sway, and slide back. */
    private static void crust(MagicMesh m, float t) {
        if (t <= 2 || t >= 50) return;
        float glow = smooth((t - 2) / 10), hit = t - 14, wide = ease(hit / 6), end = smooth((t - 42) / 8);
        if (hit < 0) { for (int j = 0; j < 4; j++) for (int i = 0; i <= 14; i++) { float a = TAU * i / 14, q = (j == 0 ? 0.01f : j == 1 ? 0.55f : j == 2 ? 1.1f : 1.7f) * glow * (1 + 0.16f * sin(i * 2.7f) * (j == 3 ? 1 : 0.4f)); lava(m, -0.15f + cos(a) * q, j == 0 ? 0.16f : j == 1 ? 0.13f : j == 2 ? 0.08f : 0.02f, 0.25f + sin(a) * q, i * 0.28f, j * 0.4f + t * 0.04f, (j == 3 ? 0.05f : j == 2 ? 0.55f : 1) * (0.7f + 0.3f * sin(t * 0.8f)), 1, 1); } m.net(KIT_JUGGERNAUT, false, 15); embers(m, t, 91, -0.15f, 0.1f, 0.25f, 0.9f, 2.0f, 10, glow); return; }
        float R = CR * wide * (1 - 0.15f * end); int n = 22;
        for (int j = 0; j < 4; j++) for (int i = 0; i <= n; i++) { float a = TAU * i / n, q = R * (j == 0 ? 0.001f : j == 1 ? 0.45f : j == 2 ? 0.85f : 1.0f + 0.07f * sin(i * 2.6f) + 0.05f * sin(i * 4.1f)); m.node(cos(a) * q, 0.05f, sin(a) * q, (161 + 46 * cell(cos(a) * q * 0.4f + 0.3f)) / 256f, (193 + 46 * cell(sin(a) * q * 0.4f + 0.6f)) / 256f, alpha(0xFFB49CC4, clamp((1 - end) * 2.5f))); } m.net(KIT_JUGGERNAUT, false, n + 1);
        // the cracks, and the light that stands in them
        for (int k = 0; k < 9; k++) {
            float a = TAU * (k + 0.5f) / 9 + 0.2f * sin(k * 2.2f), run = ease((hit - 0.15f * (k % 3)) / 5), dark = smooth((t - 31 - 1.5f * ((k * 4) % 9)) / 6), beam = span(hit, 0.5f, 3.5f, 9 + 0.8f * ((k * 4) % 9), 17 + 0.9f * ((k * 4) % 9)); if (run <= 0) continue; int c = 7;
            for (int i = 0; i <= c; i++) { float f = i / (float) c * run, q = 0.5f + (CR * (0.88f + 0.2f * rnd(k, 92)) - 0.5f) * f, b = a + (0.16f * sin(i * 2.3f + k * 1.7f) + 0.06f * sin(i * 5f)) * Math.min(1, f * 3), w = (0.30f * (1 - 0.75f * f) + 0.04f) * (1 - 0.7f * dark) * (i == c ? 0.2f : 1), x = cos(b) * q, z = sin(b) * q; for (int s = -1; s <= 1; s++) lava(m, x - sin(b) * w * s, 0.10f, z + cos(b) * w * s, s * 0.4f + k, q * 0.4f, 1 - 0.95f * dark, 1, clamp((1 - end) * 3)); } m.net(KIT_JUGGERNAUT, false, 3);
            if (beam > 0.02f) { for (int j = 0; j < 3; j++) for (int i = 0; i <= c; i++) { float f = i / (float) c * run, q = 0.5f + (CR * (0.88f + 0.2f * rnd(k, 92)) - 0.5f) * f, b = a + (0.16f * sin(i * 2.3f + k * 1.7f) + 0.06f * sin(i * 5f)) * Math.min(1, f * 3), h = (2.7f * (1 - 0.55f * f) * (0.75f + 0.25f * sin(i * 1.9f + t * 0.25f))) * beam, lean = 1 + 0.10f * j; m.node(cos(b) * q * lean, 0.1f + h * j / 2f, sin(b) * q * lean, 0.5f, 0.5f, alpha(j == 0 ? PALE : j == 1 ? YELLOW : ORANGE, beam * (i == 0 || i == c ? 0.2f : 1) * (j == 0 ? 0.85f : j == 1 ? 0.55f : 0))); } m.net(SOFT, false, c + 1); }
        }
        // the floes
        for (int k = 0; k < 9; k++) {
            float a = TAU * k / 9 + 0.2f * sin(k * 2.2f + 0.8f), late = 0.35f * ((k * 4) % 9), up = 1 - (float) Math.pow(1 - clamp((hit - 1.3f - late * 0.4f) / 4.5f), 2.6), down = smooth((t - 29 - late * 1.6f) / 7), tilt = (0.95f + 0.22f * rnd(k, 93)) * up * (1 - down) + 0.05f * sin(t * 0.35f + k * 2) * up * (1 - down), q = (k % 2 == 0 ? 4.8f : 3.5f) + 0.4f * up, S = (k % 2 == 0 ? 1.62f : 1.15f); if (up <= 0) continue;
            lean(k * 1.9f, -cos(a), -sin(a), tilt); float y = 0.08f + S * 0.86f * sin(tilt) - 0.95f * smooth((t - 42) / 6); Props.thing(m, KIT_JUGGERNAUT, FLOE[k % 4], cos(a) * q, y, sin(a) * q, ux, uy, uz, sx, sy, sz, S, -99, 99, 1, 0, 0, 0);
        }
        fling(m, 94, 0, 0.2f, 0, 1.4f, 5.2f, 2.0f, 0.9f, 14, 8, hit / 13); roll(m, t, 95, 0, 0, 1.5f, 7.2f, 0.7f, 12, (hit - 1) / 12, 0.6f); embers(m, t, 96, 0, 0.2f, 0, 5.0f, 3.2f, 14, span(hit, 2, 6, 16, 26));
    }

    // ------------------------------------------------------------------ Lava Bomb
    private static final float[] LOB = {0, 0, 11, 20, 0, 0, 3.5f, 0, 172, 18, 0, 0, 5, 1, 160, 24, 0, 0, 7, 0, 72, -14, 0, 0, 8.5f, 0, 82, -20, 0, 0, 10, 0, 66, -16, 0, 0, 12.4f, 0, -34, 14, -0.08f, -22, 14.5f, 1, 128, 12, 0.02f, 20, 18, 0, 140, 14, -0.08f, 16, 56, 0, 11, 20, 0, 0};
    private static final float BZ = 8;

    /** A crystal is broken from his back and kneaded between the hands till it is a lump of glowing dough; it goes up in a high slow arc and gets a crust like bread on the way. It lands, rocks, swells, splits; then the loaf bursts open in four and lava comes out in fat, slow bows. */
    private static void bomb(MagicMesh m, float t) {
        if (t >= 56) return;
        hand(LOB, t); float fly = clamp((t - 14) / 6), knead = smooth((t - 6) / 4.5f);
        if (t > 3 && t < 8.5f) { along(ax * 0.3f, 1, az * 0.3f - 0.4f, 0); float s = 1.15f * (1 - smooth((t - 6) / 2.5f)); put(m, JuggernautModels.CRYSTAL, hx + ax * 0.35f, hy + ay * 0.3f - 0.3f * s, hz + az * 0.3f, s); if (t > 5) put(m, JuggernautModels.CRYSTAL_HOT, hx + ax * 0.35f, hy + ay * 0.3f - 0.3f * s, hz + az * 0.3f, s * 1.03f, 0, 0, 1 - clamp((t - 5) / 2)); }
        float gx = hx + 0.42f * (t < 10 ? 1 : 1 - clamp((t - 10) / 2)) + ax * 0.45f, gy = hy + ay * 0.45f + 0.1f, gz = hz + az * 0.45f;
        if (t > 6 && t < 14) { lump(m, t, gx, gy, gz, 0.52f * knead, t < 11 ? 0.16f : 0.07f, 1, 1); embers(m, t, 101, gx, gy, gz, 0.4f, 1.2f, 7, knead); }
        m.hold(BZ);
        if (t >= 14 && t <= 24) {
            hand(LOB, 14); float x0 = hx + ax * 0.45f, y0 = hy + ay * 0.45f + 0.1f, z0 = hz + az * 0.45f, bake = clamp((t - 15) / 4), swell = smooth((t - 20.5f) / 3.5f), S = mix(0.55f, 1.75f, smooth(fly)) * (1 + 0.32f * swell), x = x0 * (1 - fly), z = mix(z0, BZ, fly), y = mix(y0, 0.78f * S, fly) + 5.6f * 4 * fly * (1 - fly), rock = t > 20 ? 0.30f * sin((t - 20) * 1.9f) * (1 - (t - 20) / 5) : (t - 14) * 0.75f, shut = 1 - clamp((t - 24) / 1.5f);
            if (t < 20) for (int k = 0; k <= 8; k++) { float f = Math.max(0, fly - 0.055f * k), q = 0.30f * S * (1 - k / 8f); at(x0 * (1 - f), mix(y0, 0.78f * S, f) + 5.6f * 4 * f * (1 - f), mix(z0, BZ, f), q + 0.01f, 1 - k / 14f); if (k == 8) rope(m, 5, t * 0.2f, 1); }
            if (t < 21) for (int i = 0; i < 9; i++) { float e = frac(t * 0.10f + i / 9f), then = t - e * 9, f = clamp((then - 14) / 6); if (then < 14 || then > 20) continue; puff(m, i, t, x0 * (1 - f) + 0.2f * sin(i * 2f), mix(y0, 1.3f, f) + 5.6f * 4 * f * (1 - f) + 0.5f * e, mix(z0, BZ, f), 0.35f + 0.5f * e, i % 2 == 0 ? ASH : SOOT, 0.85f * (1 - e) * clamp(e * 5)); }
            if (bake < 1) lump(m, t, x, y, z, S * 0.90f, 0.05f, 1, 1);
            if (bake > 0) for (int i = 0; i < 4; i++) { turn(rock * (t > 20 ? 0.4f : 0.3f) + i * PI / 2, 0, 0); float gap = (0.035f + 0.10f * swell) * S, dx = (sx + fx) * gap, dz = (sz + fz) * gap; float c = cos(rock), n = sin(rock), yy = t > 20 ? 0.6f * Math.abs(rock) * S * 0.3f : 0; ux = 0; uy = c; uz = n; float sY = -sz * n, sZ = sz * c; sy = sY; sz = sZ; Props.thing(m, KIT_JUGGERNAUT, JuggernautModels.LOAF, x + dx, y + yy, z + dz, ux, uy, uz, sx, sy, sz, S * clamp(bake * 2), t >= 20 ? -9 : -99, 99, 1, 0, 0, 0); }
            if (bake >= 1) lump(m, t, x, y, z, S * (0.72f + 0.24f * swell), 0.03f, 1, 1);
            if (t > 20) { fling(m, 102, 0, 0, BZ, 1.0f, 2.4f, 0.9f, 0.7f, 8, 2, (t - 20) / 8); roll(m, t, 103, 0, BZ, 1.0f, 3.6f, 0.7f, 9, (t - 20) / 8, 0.8f); }
        }
        float pop = t - 24; if (pop > 0) {
            float S = 2.3f, lie = 1 - (float) Math.pow(1 - clamp(pop / 6), 2.5), end = smooth((t - 47) / 8), cool = clamp((t - 34) / 14);
            for (int i = 0; i < 4; i++) {                                     // the four quarters fall open like a flower, their glowing insides up
                float a = 0.55f + i * PI / 2, dx = cos(a), dz = sin(a), til = 1.25f * lie, q = 0.15f + 1.75f * lie; turn(-(a - PI / 4), 0, 0); float yaw = -(a - PI / 4); lean(yaw, dx, dz, til); Props.thing(m, KIT_JUGGERNAUT, JuggernautModels.LOAF, dx * q, 0.70f * S * (1 - 0.25f * lie) + 0.9f * 4 * lie * (1 - lie) - 2.6f * end, BZ + dz * q, ux, uy, uz, sx, sy, sz, S, -99, 99, 1, 0, 0, 0);
            }
            lump(m, t, 0, 0.1f, BZ, 1.75f * (1 - 0.3f * cool) * (1 - end) * clamp(pop + 0.5f), 0.05f, 1 - 0.9f * cool, 1);
            crown(m, 110, 0, BZ, 0.9f, 4.4f, 5.4f, 9, pop / 15);
            for (int i = 0; i < 7; i++) {                                     // slow bows, each a drop on its thread
                float a = i * 2.4f + 0.3f, e = clamp((pop - 0.35f * (i % 4)) / (8.5f + 2.5f * rnd(i, 104))), far = 2.4f + 2.3f * rnd(i, 105), high = 4.6f + 3.2f * rnd(i, 106), tail = clamp((e - 0.62f) * 2.4f); if (e <= 0) continue; float x = cos(a), z = sin(a);
                if (e < 1) { for (int k = 0; k <= 8; k++) { float f = mix(tail * 0.9f, e, k / 8f), d = 0.5f + far * f; at(x * d, 0.9f * (1 - f) + high * 4 * f * (1 - f) * 0.62f, BZ + z * d, k == 0 && tail > 0 ? 0.03f : k == 8 ? 0.10f : k == 7 ? 0.34f : k == 6 ? 0.27f : (0.07f + 0.26f * (1 - k / 6f) * (1 - k / 6f)) * (1 - 0.4f * e), 1); } rope(m, 6, t * 0.06f, 1); }
                float land = t - 24 - 0.35f * (i % 4) - (8.5f + 2.5f * rnd(i, 104)); if (land > 0 && end < 1) { float r = 0.75f * ease(land / 4) * (1 - end), d = 0.5f + far, h = clamp(land / 9); for (int j = 0; j < 3; j++) for (int k = 0; k <= 7; k++) { float b = TAU * k / 7, q = r * (j == 0 ? 0.01f : j == 1 ? 0.6f : 1.05f) * (1 + 0.15f * sin(k * 2.4f + i)); lava(m, x * d + cos(b) * q, j == 0 ? 0.42f * r : j == 1 ? 0.34f * r : 0.02f, BZ + z * d + sin(b) * q, k * 0.3f, j * 0.4f, (j == 2 ? 0.3f : 1) * (1 - 0.9f * h), 1, 1); } m.net(KIT_JUGGERNAUT, false, 8); }
            }
            fling(m, 107, 0, 1.2f, BZ, 0.8f, 4.6f, 2.2f, 0.75f, 10, 7, pop / 14); roll(m, t, 108, 0, BZ, 1.5f, 5.2f, 0.8f, 9, pop / 11, 0.7f); embers(m, t, 109, 0, 0.8f, BZ, 1.6f, 4.5f, 12, span(pop, 1, 4, 14, 24));
        }
        m.hold(-1);
    }
}
