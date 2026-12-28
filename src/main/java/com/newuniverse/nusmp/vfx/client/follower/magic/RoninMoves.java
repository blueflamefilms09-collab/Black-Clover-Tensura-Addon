package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * The magic of the Shadow Ronin: ink, one red moon, bone white. Ten attacks, each round a thing of its own ({@link RoninModels}, made in Blender): a folding screen, their shadow as tall as a tower, red gates, a moon cut in two, pampas,
 * a shadow that walks off, a mended mask, five brush strokes, bamboo, spider lilies. Nothing is allocated while drawing. Render thread only.
 */
final class RoninMoves {
    private RoninMoves() {}

    static final java.util.Set<String> MOVES = java.util.Set.of("ronin_one_breath_one_cut", "ronin_the_shadow_draws_too", "ronin_thousand_gates", "ronin_half_a_moon", "ronin_tall_grass",
            "ronin_the_shadow_leaves_first", "ronin_the_mask_mends", "ronin_five_cuts_one_sound", "ronin_bamboo_waits", "ronin_lilies_at_the_roadside");

    static boolean draw(String move, MagicMesh m, float t) {
        if (t <= 0) return MOVES.contains(move);
        switch (move) {
            case "ronin_one_breath_one_cut" -> oneBreath(m, t);
            case "ronin_the_shadow_draws_too" -> shadowDraws(m, t);
            case "ronin_thousand_gates" -> thousandGates(m, t);
            case "ronin_half_a_moon" -> halfMoon(m, t);
            case "ronin_tall_grass" -> tallGrass(m, t);
            case "ronin_the_shadow_leaves_first" -> shadowLeaves(m, t);
            case "ronin_the_mask_mends" -> maskMends(m, t);
            case "ronin_five_cuts_one_sound" -> fiveCuts(m, t);
            case "ronin_bamboo_waits" -> bambooWaits(m, t);
            case "ronin_lilies_at_the_roadside" -> lilies(m, t);
            default -> { return false; }
        }
        return true;
    }

    private static final int KIT = KIT_RONIN, INK = 0xFF120C16, BLOOD = 0xFFB01420, RED = 0xFFE8252C, EMBER = 0xFFFF5A3C, BONE = 0xFFF4EAD8, NIGHT = 0xFF1C1026;
    private static final float TAU = 6.2832f;

    // ------------------------------------------------------------------ where the next model stands
    private static float ux, uy, uz, sx, sy, sz;

    /** Which way the next model stands: turned to the side it falls to (roll, to its own left), then forward (pitch), then round (yaw, from ahead to the caster's left). */
    private static void turn(float yaw, float pitch, float roll) {
        float cr = cos(roll), sr = sin(roll), cp = cos(pitch), sp = sin(pitch), cy = cos(yaw), s = sin(yaw), y = sr * cp, z = sr * sp;
        sx = cr * cy + z * s; sy = y; sz = -cr * s + z * cy;
        y = cr * cp; z = cr * sp;
        ux = -sr * cy + z * s; uy = y; uz = sr * s + z * cy;
    }

    /** The next model stands along (x y z), its own z axis as near as can be to the second direction. */
    private static void along(float x, float y, float z, float ex, float ey, float ez) {
        float l = 1 / Math.max(1e-4f, (float) Math.sqrt(x * x + y * y + z * z));
        ux = x * l; uy = y * l; uz = z * l;
        sx = uy * ez - uz * ey; sy = uz * ex - ux * ez; sz = ux * ey - uy * ex;
        l = 1 / Math.max(1e-4f, (float) Math.sqrt(sx * sx + sy * sy + sz * sz)); sx *= l; sy *= l; sz *= l;
    }

    private static void put(MagicMesh m, Props.Model d, float x, float y, float z, float scale) { put(m, d, x, y, z, scale, -99, 99, 0, 0, 0); }
    private static void put(MagicMesh m, Props.Model d, float x, float y, float z, float scale, float from, float to, float hot, int light, float gone) {
        Props.thing(m, KIT, d, x, y, z, ux, uy, uz, sx, sy, sz, scale, from, to, 1, hot, light, gone);
    }

    private static final float[] row = new float[9];
    /** The row of a table (one a tick, the first at {@code first}) at this moment. */
    private static float[] at(float[] table, float first, float t) {
        float f = Math.max(0, Math.min(table.length / 9 - 1.001f, t - first)); int i = (int) f; f -= i;
        for (int k = 0; k < 9; k++) row[k] = mix(table[i * 9 + k], table[i * 9 + 9 + k], f);
        return row;
    }
    /** The grip that stands out of the sheath. */
    private static void hilt(MagicMesh m, float[] table, float first, float t, float out) {
        float[] r = at(table, first, t); along(r[3], r[4], r[5], r[6], r[7], r[8]);
        put(m, RoninModels.HILT, r[0] + ux * out, r[1] + uy * out, r[2] + uz * out, 0.92f);
    }
    /** The bare sword in the fist. */
    private static void sword(MagicMesh m, float[] table, float first, float t) {
        float[] r = at(table, first, t); along(r[3], r[4], r[5], r[6], r[7], r[8]);
        put(m, RoninModels.SHADE_SWORD, r[0], r[1], r[2], 1);
    }

    // ------------------------------------------------------------------ an edge of light round a black figure
    /** Per corner of a model the way out of it, the same for all faces that meet there. */
    private static float[] outward(Props.Model d) {
        int n = d.faces * 4; float[] sum = new float[n * 3], face = new float[d.faces * 3];
        for (int i = 0; i < d.faces; i++) {
            int o = i * 12; float[] a = d.at; float ax = a[o + 6] - a[o], ay = a[o + 7] - a[o + 1], az = a[o + 8] - a[o + 2], bx = a[o + 9] - a[o + 3], by = a[o + 10] - a[o + 4], bz = a[o + 11] - a[o + 5];
            float nx = ay * bz - az * by, ny = az * bx - ax * bz, nz = ax * by - ay * bx, l = 1 / Math.max(1e-7f, (float) Math.sqrt(nx * nx + ny * ny + nz * nz));
            face[i * 3] = nx * l; face[i * 3 + 1] = ny * l; face[i * 3 + 2] = nz * l;
        }
        for (int i = 0; i < n; i++) {
            for (int k = 0; k < n; k++) if (Math.abs(d.at[i * 3] - d.at[k * 3]) + Math.abs(d.at[i * 3 + 1] - d.at[k * 3 + 1]) + Math.abs(d.at[i * 3 + 2] - d.at[k * 3 + 2]) < 0.004f) for (int j = 0; j < 3; j++) sum[i * 3 + j] += face[k / 4 * 3 + j];
            float l = 1 / Math.max(1e-5f, (float) Math.sqrt(sum[i * 3] * sum[i * 3] + sum[i * 3 + 1] * sum[i * 3 + 1] + sum[i * 3 + 2] * sum[i * 3 + 2])); for (int j = 0; j < 3; j++) sum[i * 3 + j] *= l;
        }
        return sum;
    }
    private static final float[] corner = new float[12];
    /** The outline of a model that stands like the last {@link #turn}/{@link #along}: its far side, a little bigger, in one colour. {@code from} as in put. */
    private static void rim(MagicMesh m, Props.Model d, float[] out, float x, float y, float z, float scale, float from, float wide, int argb) {
        float zx = sy * uz - sz * uy, zy = sz * ux - sx * uz, zz = sx * uy - sy * ux, ex = m.eye(0), ey = m.eye(1), ez = m.eye(2); float[] c = corner;
        float bx0 = x - ex, by0 = y - ey, bz0 = z - ez, back = 4.5f * wide / Math.max(0.5f, (float) Math.sqrt(bx0 * bx0 + by0 * by0 + bz0 * bz0)); x += bx0 * back; y += by0 * back; z += bz0 * back;      // a little behind the figure, so that it only shows round it, not on it
        for (int i = 0; i < d.faces; i++) {
            if ((d.kind[i] & 7) == 4 || d == RoninModels.GIANT_HEAD && d.part[i] == 2) continue;
            for (int k = 0; k < 4; k++) {
                int o = (i * 4 + k) * 3; float a = d.at[o] * scale + out[o] * wide, b = Math.max(d.at[o + 1], from) * scale + out[o + 1] * wide, e = d.at[o + 2] * scale + out[o + 2] * wide;
                c[k * 3] = x + sx * a + ux * b + zx * e; c[k * 3 + 1] = y + sy * a + uy * b + zy * e; c[k * 3 + 2] = z + sz * a + uz * b + zz * e;
            }
            float ax = c[6] - c[0], ay = c[7] - c[1], az = c[8] - c[2], bx = c[9] - c[3], by = c[10] - c[4], bz = c[11] - c[5];
            if ((ay * bz - az * by) * (ex - c[0]) + (az * bx - ax * bz) * (ey - c[1]) + (ax * by - ay * bx) * (ez - c[2]) >= 0) continue;
            m.node(c[0], c[1], c[2], WHITE_U, WHITE_V, argb); m.node(c[3], c[4], c[5], WHITE_U, WHITE_V, argb); m.node(c[9], c[10], c[11], WHITE_U, WHITE_V, argb); m.node(c[6], c[7], c[8], WHITE_U, WHITE_V, argb);
            m.net(KIT, false, 2);
        }
    }
    /** The plain white spot of the sheet. */
    private static final float WHITE_U = 136 / 256f, WHITE_V = 44 / 256f;

    // ================================================================== One Breath, One Cut
    private static final Props.Model[] LOW = {RoninModels.SCREEN_LO0, RoninModels.SCREEN_LO1, RoninModels.SCREEN_LO2, RoninModels.SCREEN_LO3, RoninModels.SCREEN_LO4, RoninModels.SCREEN_LO5, RoninModels.SCREEN_LO6, RoninModels.SCREEN_LO7},
            HIGH = {RoninModels.SCREEN_HI0, RoninModels.SCREEN_HI1, RoninModels.SCREEN_HI2, RoninModels.SCREEN_HI3, RoninModels.SCREEN_HI4, RoninModels.SCREEN_HI5, RoninModels.SCREEN_HI6, RoninModels.SCREEN_HI7};
    private static final float PANEL = 2.95f, CLIMB = 2.2f / 8;
    /** The joints of the screen: x, z of each. */
    private static final float[] joint = new float[18];

    /** A folding screen of one long night opens along the way; one line of light goes through it and through all who stand before it; it slips along the cut, the red moonlight pours out, it closes. */
    private static void oneBreath(MagicMesh m, float t) {
        if (t < 80) hilt(m, ONE_BREATH_ONE_CUT_HILT, 6, t, t > 41.6f && t < 50 ? -9 : 0.05f * smooth((t - 38) / 4) * (t < 45 ? 1 : 0));
        if (t > 41.6f && t < 50) sword(m, ONE_BREATH_ONE_CUT_SWORD, 41, t);
        float gone = clamp((t - 74) / 13), slid = ease((t - 49) / 5) * (1 - smooth((t - 64) / 8));
        // the sigil, painted in ink under them, slowly; its red moon glows on top
        float drawn = clamp((t - 2) / 26), fade = 1 - smooth((t - 60) / 14);
        if (fade > 0) {
            for (int i = 0; i <= 28; i++) {
                float a = TAU * i / 28, on = fade * clamp((drawn * 1.12f - i / 28f) * 7), r = 3.4f;
                for (int k = 0; k < 4; k++) { float q = k == 0 ? 0 : k == 1 ? 0.54f : k == 2 ? 0.60f : 1; m.node(sin(a) * r * q, 0.05f, 0.3f + cos(a) * r * q, 0.5f + 0.5f * q * sin(a), 0.5f - 0.5f * q * cos(a), alpha(k < 2 ? 0xFFA8121C : 0xFF1C0A10, on * (k < 2 ? 0.45f : 0.7f))); }
            }
            m.net(SIGN_RONIN, false, 4);
            m.sigil(SIGN_RONIN, 0, 0.09f, 0.3f, 0, 1, 0, 3.4f, 0, 0, drawn, 1 - fade, alpha(RED, 0.12f), alpha(BLOOD, 0.06f));
        }
        // it gets dark along the line
        float dark = smooth((t - 18) / 16) * (1 - smooth((t - 70) / 14)) * 0.72f;
        if (dark > 0) {
            for (int i = 0; i <= 10; i++) for (int k = 0; k < 4; k++) {
                float z = 1 + 23.5f * i / 10, end = Math.min(1, Math.min(i, 10 - i) * 0.7f); m.node(k * 1.7f - 2.55f, 0.03f, z, k / 3f, i * 0.31f, alpha(NIGHT, dark * end * (k == 0 || k == 3 ? 0 : 1)));
            }
            m.net(SOFT, false, 4);
        }
        // the screen: eight panels swing open, one after the other
        float x = -2.75f, z = 1.7f;
        joint[0] = x; joint[1] = z;
        for (int i = 0; i < 8; i++) {
            float open = ease((t - 9 - i * 1.7f) / 13), fold = 1.53f - 1.07f * open; if (t < 9) fold = 1.53f;
            x += sin(fold) * PANEL * (i % 2 == 0 ? 1 : -1); z += cos(fold) * PANEL; joint[i * 2 + 2] = x; joint[i * 2 + 3] = z;
        }
        float hot = span(t, 43.6f, 44.2f, 46, 52), up = 0.42f * slid, push = 0.95f * slid;
        for (int i = 0; i < 8; i++) {
            float grown = ease((t - 8 - i * 1.7f) / 9), g = clamp(gone * 1.5f - 0.07f * i); if (grown <= 0 || g >= 1) continue;
            float dx = (joint[i * 2 + 2] - joint[i * 2]) / PANEL, dz = (joint[i * 2 + 3] - joint[i * 2 + 1]) / PANEL, X = joint[i * 2], Z = joint[i * 2 + 1], sink = -4.8f * (1 - grown);
            ux = 0; uy = 1; uz = 0; sx = dx; sy = 0; sz = dz;
            put(m, LOW[i], X, sink, Z, 1, -99, 99, 0, 0, g);
            put(m, HIGH[i], X + dx * push * 0.2f, sink + up + push * CLIMB - (slid > 0 ? 0 : 0.012f), Z + push, 1, -99, 99, 0, 0, g);
        }
        // the hair-thin line: from the sheath through everybody to the far end, dark at its edges; and the same line over the whole screen
        float line = span(t, 43.4f, 44, 47, 53), far = 24.5f * clamp((t - 43.2f) / 0.8f);
        if (line > 0) {
            for (int j = 0; j < 3; j++) {
                float w = j == 0 ? 0.20f : j == 1 ? 0.085f : 0.36f; int c = j == 0 ? BLOOD : j == 1 ? 0xFFFFF6E6 : alpha(RED, 0.6f);
                for (int i = 0; i <= 10; i++) { float u = i / 10f; m.point(0.02f, 1.12f, 0.9f + (far - 0.9f) * u, w * line * (0.4f + 0.6f * Math.min(1, 5 * (1 - u) + 0.1f)), alpha(c, Math.min(1, u * 9))); }
                m.ribbon(SOFT, j == 2, 0, 0.5f);
            }
            for (int j = 0; j < 2; j++) {
                for (int i = 0; i <= 8; i++) m.point(joint[i * 2] + 0.12f, 0.95f + CLIMB * i, joint[i * 2 + 1], (j == 0 ? 0.17f : 0.07f) * line, j == 0 ? RED : 0xFFFFF6E6);
                m.ribbon(SOFT, false, 0, 0.5f);
            }
        }
        // red moonlight stands in the gap and pours out over the whole way: a sheet that falls forward over the lane, in slow long rays
        if (slid > 0.01f) {
            for (int i = 0; i <= 8; i++) {
                float y = 0.95f + CLIMB * i, a = joint[i * 2] - 0.03f, b = joint[i * 2 + 1], half = (up + 0.10f) * 0.5f;
                m.node(a, y - 0.06f, b, 0.5f, 0.5f, RED); m.node(a, y - 0.06f + half, b, 0.5f, 0.5f, 0xFFFFB070); m.node(a, y - 0.06f + 2 * half, b, 0.5f, 0.5f, RED);
            }
            m.net(SOFT, false, 3);
        }
        if (slid > 0.01f) for (int j = 0; j < 2; j++) {
            int n = m.some(24, 12);
            for (int i = 0; i <= n; i++) {
                float u = 8f * i / n, f = u - (int) Math.min(7, u); int k = (int) Math.min(7, u);
                float a = mix(joint[k * 2], joint[k * 2 + 2], f), b = mix(joint[k * 2 + 1], joint[k * 2 + 3], f), y = 0.95f + CLIMB * u, ray = 0.62f + 0.38f * sin(u * 5.1f + t * 0.16f) * sin(u * 2.3f - t * 0.09f), wide = slid * (3.0f + 1.4f * ray);
                m.node(a + 0.05f, y + up * 0.55f, b, u * 0.35f, 0.5f, alpha(j == 0 ? RED : EMBER, slid * (j == 0 ? 1f : 0.7f)));
                m.node(a + wide * 0.45f, y * 0.72f + 0.10f, b + 0.25f, u * 0.35f, 0.62f, alpha(j == 0 ? RED : EMBER, slid * ray * (j == 0 ? 0.85f : 0.45f)));
                m.node(a + wide, 0.06f, b + 0.5f, u * 0.35f, 0.98f, 0x00B01420);
            }
            m.net(SOFT, j == 1, 3);
        }
        // the breath: it leaves the mouth, stands, and blows away at the end
        for (int i = 0; i < 6; i++) {
            float born = 27 + i * 1.6f, on = span(t, born, born + 5, 66, 84); if (on <= 0) continue;
            float go = ease((t - born) / 9), off = smooth((t - 64) / 20);
            m.sprite(SMOKE, false, 0.05f + 0.10f * sin(i * 2.4f) + off * 1.1f, 1.18f + 0.07f * i * go + 0.05f * sin(t * 0.07f + i) + off * 0.5f, 0.62f + go * (0.24f + 0.25f * i) + off * (1.2f + 0.3f * i), 0.20f + 0.095f * i * go + 0.25f * off, i * 1.3f + t * 0.012f, alpha(BONE, on * (0.74f - 0.06f * i)));
        }
    }

    // ================================================================== The Shadow Draws Too
    private static final float[] TRUNK_OUT = outward(RoninModels.GIANT_TRUNK), HEAD_OUT = outward(RoninModels.GIANT_HEAD), ARM_OUT = outward(RoninModels.GIANT_ARM), FORE_OUT = outward(RoninModels.GIANT_FORE);
    /** What the giant's sword hand does: tick, how it gets there (0 slowly, 1 in a snap), the hand x y z, the way the blade points x y z; in the giant's own frame (it looks along +z, its right hand is at -x). */
    private static final float[] HAND = {0, 0, -3.1f, 2.2f, 0.6f, 0.30f, -0.28f, -0.91f,   18, 0, -3.0f, 2.4f, 1.0f, 0.30f, -0.28f, -0.91f,   28, 0, 1.2f, 2.0f, 2.3f, 0.30f, -0.28f, -0.91f,   30, 0, 1.2f, 2.0f, 2.3f, 0.30f, -0.28f, -0.91f,
            32, 0, -1.2f, 4.6f, 3.4f, 0.75f, 0.45f, -0.48f,   34.2f, 0, -1.3f, 8.8f, 1.2f, 0.10f, 0.72f, -0.69f,   36, 1, -0.3f, 3.5f, 3.6f, 0.02f, -0.37f, 0.93f,   52, 0, -0.3f, 3.4f, 3.6f, 0.02f, -0.36f, 0.93f,   62, 0, -2.6f, 2.6f, 2.2f, -0.35f, -0.45f, 0.82f,   84, 0, -2.6f, 2.4f, 2.2f, -0.35f, -0.45f, 0.82f};
    private static final float[] hand = new float[6], facing = new float[10];
    /** The wall of water from its foot over the crest to the lip that hangs over. */
    private static final int[] WATER = {0xFFB0A0A8, 0xFFE0D0D0, 0xFFFFFFFF, 0xFFFFFFFF, 0xFFFFFFFF, 0xFFE8D8D0};
    private static float gx, gy, gz, gc, gs, lc, ls;
    /** From the giant's frame (it leans forward from the waist) into the world. */
    private static float wx(float x, float y, float z) { return gx + x * gc + (z * lc + y * ls) * gs; }
    private static float wy(float x, float y, float z) { return gy + y * lc - z * ls; }
    private static float wz(float x, float y, float z) { return gz - x * gs + (z * lc + y * ls) * gc; }

    /** One arm: from the shoulder to the hand, the elbow out to the side and down. */
    private static void giantArm(MagicMesh m, float shoulder, float x, float y, float z, float wide) {
        float a = 2.25f, b = 2.15f, dx = x - shoulder, dy = y - 5.25f, dz = z, l = (float) Math.sqrt(dx * dx + dy * dy + dz * dz), far = Math.min(l, a + b - 0.05f); l = Math.max(l, 0.1f); dx /= l; dy /= l; dz /= l;
        float up = (a * a - b * b + far * far) / (2 * far), off = (float) Math.sqrt(Math.max(0, a * a - up * up)), px = Math.signum(shoulder) * 0.8f, py = -0.6f, pz = -0.35f, dot = px * dx + py * dy + pz * dz;
        px -= dx * dot; py -= dy * dot; pz -= dz * dot; l = 1 / Math.max(1e-3f, (float) Math.sqrt(px * px + py * py + pz * pz)) * off;
        float ex = shoulder + dx * up + px * l, ey = 5.25f + dy * up + py * l, ez = dz * up + pz * l, hx = shoulder + dx * far, hy = 5.25f + dy * far, hz = dz * far;
        float X = wx(shoulder, 5.25f, 0), Y = wy(shoulder, 5.25f, 0), Z = wz(shoulder, 5.25f, 0), EX = wx(ex, ey, ez), EY = wy(ex, ey, ez), EZ = wz(ex, ey, ez);
        along(X - EX, Y - EY, Z - EZ, gs, 0, gc); rim(m, RoninModels.GIANT_ARM, ARM_OUT, X, Y, Z, 1, -99, wide, RED); put(m, RoninModels.GIANT_ARM, X, Y, Z, 1);
        along(EX - wx(hx, hy, hz), EY - wy(hx, hy, hz), EZ - wz(hx, hy, hz), gs, 0.4f, gc); rim(m, RoninModels.GIANT_FORE, FORE_OUT, EX, EY, EZ, 1, -99, wide, RED); put(m, RoninModels.GIANT_FORE, EX, EY, EZ, 1);
    }

    /** Black still water with a red moon in it; out of it their own shadow, as tall as a tower; it lays the hand on the hilt when they do, it cuts when they do, down through the moon; the water breaks in red waves; it bows and sinks. */
    private static void shadowDraws(MagicMesh m, float t) {
        if (t < 30.5f) hilt(m, THE_SHADOW_DRAWS_TOO_HILT, 8, t, t < 8 ? -9 : 0);
        m.hold(8);
        // the drop
        if (t < 6) m.streak(RIBBON, false, 0, 7.5f - 0.21f * t * t, 8, 0, 0.9f, 0, 0.14f, 0xFF7A0C16, 0x20B01420);
        // the water, and the moon in it that is cut in two
        float open = ease((t - 5) / 13) * (1 - smooth((t - 74) / 9)), hit = clamp((t - 36) / 26), apart = 1.3f * ease((t - 36) / 7) * (1 - smooth((t - 52) / 14)), bx = 0.707f, bz = -0.707f;
        if (open > 0.02f) {
            int n = m.some(36, 16);
            for (int j = 0; j < 5; j++) for (int i = 0; i <= n; i++) {
                float a = TAU * i / n, q = j / 4f, r = 7.2f * open * q * (1 + q * (0.045f * sin(a * 3 + 1) + 0.035f * sin(a * 5))), front = 9f * hit, y = 0.05f + (hit > 0 && hit < 1 ? 0.55f * (1 - hit) * (float) Math.exp(-(r - front) * (r - front) * 0.8f) : 0);
                m.node(cos(a) * r, y, 8 + sin(a) * r, (66 + 124 * (0.5f + 0.49f * q * cos(a)) * 0.5f + 62) / 256f, (128 + 47 * (0.5f + 0.49f * q * sin(a))) / 256f, j == 4 ? 0xFFD8323C : 0xFFFFFFFF);
            }
            m.net(KIT, false, n + 1);
            float r = 2.7f * open * (1 - 0.25f * hit) * (1 - smooth((t - 62) / 12));
            if (r > 0.05f) for (int s = -1; s < 2; s += 2) {
                int k = m.some(10, 6);
                for (int i = 0; i <= k; i++) {
                    float a = (float) Math.PI * i / k, u = cos(a), v = sin(a) * s, x = bx * u * r - bz * (v * r + s * apart), z = bz * u * r + bx * (v * r + s * apart), y = 0.09f + 0.10f * apart;
                    m.node(bx * u * r - bz * s * apart, y, 8 + bz * u * r + bx * s * apart, (224 + 30 * u) / 256f, 32 / 256f, 0xFFFFFFFF); m.node(x, y, 8 + z, (224 + 30 * u) / 256f, (32 + 30 * v) / 256f, 0xFFFFFFFF);
                }
                m.net(KIT, false, 2);
            }
        }
        // the shadow
        float rise = ease((t - 10) / 16), sink = smooth((t - 68) / 14), lean = 0.05f * sin(t * 0.09f) + 0.30f * snap((t - 34) / 2) * (1 - smooth((t - 52) / 9)) + 0.55f * span(t, 60, 67, 72, 84) - 0.16f * span(t, 31, 34, 34, 36);
        if (rise > 0 && sink < 1) {
            gx = -4.4f; gz = 12.4f; gy = -11.5f * (1 - rise) - 11.8f * sink + 0.08f * sin(t * 0.13f); gc = -0.707f; gs = 0.707f; lc = cos(lean); ls = sin(lean);
            float wide = 0.085f + 0.004f * m.some(10, 0);
            int i = 0; while (i + 16 < HAND.length && HAND[i + 8] <= t) i += 8;
            float f = clamp((t - HAND[i]) / (HAND[i + 8] - HAND[i])); f = HAND[i + 9] > 0 ? snap(f) : smooth(f);
            for (int k = 0; k < 6; k++) hand[k] = mix(HAND[i + 2 + k], HAND[i + 10 + k], f);
            turn(2.356f, lean, 0); float X = wx(0, 0, 0), Y = wy(0, 0, 0), Z = wz(0, 0, 0);
            rim(m, RoninModels.GIANT_TRUNK, TRUNK_OUT, X, Y, Z, 1, -99, wide, RED); put(m, RoninModels.GIANT_TRUNK, X, Y, Z, 1);
            giantArm(m, -2.15f, hand[0], hand[1], hand[2], wide);
            float ready = span(t, 20, 28, 34, 40); giantArm(m, 2.15f, mix(3.0f, 2.0f, ready), mix(2.2f, 2.0f, ready), mix(0.7f, 1.7f, ready), wide);
            X = wx(0, 6.25f, 0.1f); Y = wy(0, 6.25f, 0.1f); Z = wz(0, 6.25f, 0.1f); turn(2.356f + 0.06f * sin(t * 0.07f), lean * 0.6f + 0.06f, 0);
            rim(m, RoninModels.GIANT_HEAD, HEAD_OUT, X, Y, Z, 1, -99, wide, RED); put(m, RoninModels.GIANT_HEAD, X, Y, Z, 1);
            // its sword: dark in the sheath, bright as soon as it is drawn
            float hx = hand[0], hy = hand[1], hz = hand[2]; if (t < 28) { hx = 1.2f; hy = 2.0f; hz = 2.3f; }
            float x0 = wx(0, 0, 0), y0 = wy(0, 0, 0), z0 = wz(0, 0, 0), dx = wx(hand[3], hand[4], hand[5]) - x0, dy = wy(hand[3], hand[4], hand[5]) - y0, dz = wz(hand[3], hand[4], hand[5]) - z0, drawn = smooth((t - 30) / 2);
            along(dx, dy, dz, wx(0, -hand[5], hand[4]) - x0, wy(0, -hand[5], hand[4]) - y0, wz(0, -hand[5], hand[4]) - z0);
            put(m, RoninModels.GIANT_BLADE, wx(hx, hy, hz), wy(hx, hy, hz), wz(hx, hy, hz), 1.12f, -99, 99, 0.86f * (1 - drawn), 0xFF3A0A14, 0);
            // the scarf blows
            for (int j = 0; j < 2; j++) {
                for (int k = 0; k <= 9; k++) {
                    float u = k / 9f, w = sin(t * 0.19f - u * 5 + j * 1.7f) * u, a = -0.2f - u * (4.2f - 1.0f * j), b = 6.25f - 0.9f * j * u + 0.75f * w - 0.7f * u, c = -0.8f - u * (2.0f + 1.4f * j) + 0.5f * w;
                    m.point(wx(a, b, c), wy(a, b, c), wz(a, b, c), 0.62f * (1 - 0.45f * u), k == 9 ? 0xFF6A0A14 : 0xFFC01824);
                }
                m.ribbon(SOFT, false, 0, 0.5f);
            }
            float[] e = facing; m.facing(wx(0.4f, 7.7f, 1.6f), wy(0.4f, 7.7f, 1.6f), wz(0.4f, 7.7f, 1.6f), e);
            m.sprite(SOFT, true, wx(0.42f, 7.68f, 1.75f) + e[0] * 0.2f, wy(0.42f, 7.68f, 1.75f) + e[1] * 0.2f, wz(0.42f, 7.68f, 1.75f) + e[2] * 0.2f, 0.75f, 0, alpha(RED, 0.85f * clamp((e[0] * gs + e[2] * gc) * 3)));
        }
        // the trail of the giant blade
        float cut = span(t, 34.6f, 36, 37, 43);
        if (cut > 0) {
            int n = 18; float swept = clamp((t - 34.2f) / 1.8f), fade = 1 - span(t, 37, 43, 99, 100);             // one brush stroke of a blade: a crescent that runs out to a point at both ends, white only on its edge
            for (int i = 0; i <= n; i++) {
                float f = i / (float) n, a = mix(2.05f, -0.40f, swept * f), fat = (float) Math.pow(sin((float) Math.PI * (0.01f + 0.98f * (float) Math.pow(f, 1.3))), 0.9) * (0.35f + 0.65f * fade), c = cos(a), d = sin(a);
                for (int k = 0; k < 5; k++) {
                    float r = 12.4f + fat * (k == 0 ? -4.6f : k == 1 ? -1.9f : k == 2 ? -0.55f : k == 3 ? 0 : 0.35f), y = 3.6f + d * r, z = 1.2f + c * r;
                    m.node(wx(-0.3f, y, z), Math.max(0.1f, wy(-0.3f, y, z)), wz(-0.3f, y, z), 0.5f, 0.5f, alpha(k < 2 ? 0xFF7A0C16 : k == 2 ? RED : k == 3 ? 0xFFFFE2D4 : RED, cut * fade * (k == 0 || k == 4 ? 0 : k == 1 ? 0.55f : 0.95f)));
                }
            }
            m.net(SOFT, false, 5);
        }
        // the water breaks: two walls of red water along the cut that run apart, curl and fall back
        float wave = clamp((t - 35.6f) / 20);
        if (wave > 0 && wave < 1) for (int s = -1; s < 2; s += 2) {
            int n = m.some(22, 9); float high = 4.1f * ease(wave * 4.5f) * (1 - smooth((wave - 0.35f) / 0.65f)), out = 0.35f + 4.6f * ease(wave * 1.1f), curl = 0.35f + 1.3f * wave;
            for (int i = 0; i <= n; i++) {
                float u = i / (float) n, l = -5.8f + 11.6f * u, h = high * (float) Math.sqrt(clamp(4 * u * (1 - u))) * (0.78f + 0.13f * sin(u * 15 + s * 2 + t * 0.13f) + 0.09f * sin(u * 34 - s + t * 0.2f)) + 0.02f;
                for (int k = 0; k < 6; k++) {
                    float a = k < 3 ? 0 : (k - 2) * 0.75f, v = k < 3 ? k * 0.36f : 0.72f + 0.26f * sin(a), o = out + (k < 3 ? -0.30f + 0.10f * k * k * 0.5f : 0.10f + (1 - cos(a)) * 0.38f) * h * curl * 0.75f;
                    m.node(bx * l - bz * s * o, 0.05f + h * v, 8 + bz * l + bx * s * o, (1 + 126 * u) / 256f, (203.5f - 27 * k / 5f) / 256f, WATER[k]);
                }
            }
            m.net(KIT, false, 6);
            for (int i = 0; i < m.some(14, 7); i++) {                                          // drops that fly off the crest
                float u = 0.08f + 0.84f * rnd(i, 5 + s), l = -5.8f + 11.6f * u, f = wave * (1.5f + rnd(i, 9)), y = 1.2f + 7.5f * f * (1 - f * 0.62f), o = out + 0.6f + 2.4f * f * rnd(i, 3); if (y < 0.1f) continue;
                m.sprite(SPARK, false, bx * l - bz * s * o, y, 8 + bz * l + bx * s * o, 0.20f + 0.14f * rnd(i, 1), i, alpha(i % 3 == 0 ? BONE : RED, 1 - wave));
            }
        }
        m.hold(-1);
    }

    private static float snap(float x) { return (float) Math.pow(clamp(x), 2.4); }

    // ================================================================== Thousand Gates
    private static final int GATES = 13;
    /** How far they have run; what stands in the world falls behind by as much. */
    private static float ranGates(float t) { return 19.7f * smooth(clamp((t - 15) / 19) * 0.92f + 0.04f * clamp((t - 15) / 19)); }

    /** Two sticks of wood, twice; the first gate stands there; gate behind gate drops into place down the way; they run through, at each one white cut; the gates close up like a fan, one into the next. */
    private static void thousandGates(MagicMesh m, float t) {
        if (t >= 3 && t < 12.5f) hilt(m, THOUSAND_GATES_HILT, 3, t, 0);
        if (t > 2.6f && t < 9.4f) {                                                 // the sticks in both hands
            float open = t < 3.6f ? smooth((t - 2.6f)) : t < 4.6f ? 1 - snap(t - 3.6f) : t < 6.8f ? smooth((t - 4.6f) / 2.2f) : 1 - snap(t - 6.8f), size = 1.25f * smooth((t - 2.6f) / 0.6f) * (1 - smooth((t - 8.6f) / 0.8f));
            for (int s = -1; s < 2; s += 2) { turn(0, 0.15f, -s * 0.35f * open); put(m, RoninModels.CLAPPER, s * (0.11f + 0.27f * open), 1.36f + 0.05f * open, 0.62f - 0.05f * open, size); }
            for (int k = 0; k < 2; k++) {                                            // the clack: short strokes of ink that jump off
                float u = (t - (k == 0 ? 4.6f : 7.8f)) / 3; if (u <= 0 || u >= 1) continue;
                for (int i = 0; i < 7; i++) { float a = 0.45f + i * 0.375f, r = 0.45f + 0.75f * ease(u), l = 0.42f * (1 - u); m.streak(RIBBON, false, cos(a) * r, 1.55f + sin(a) * r, 0.75f, cos(a) * l, sin(a) * l, 0.1f, 0.075f, BLOOD, INK); }
            }
        }
        float ran = ranGates(t), last = 2.6f + 1.3f * (GATES - 1);
        // dim red light on the way between them
        float glow = smooth((t - 9) / 8) * (1 - smooth((t - 40) / 12));
        if (glow > 0) {
            float z0 = mix(2.2f, last, smooth((t - 41) / 14)), z1 = 2.2f + (last - 1.6f) * clamp((t - 8) / 9);
            if (z1 > z0) {
                for (int i = 0; i <= 8; i++) for (int k = 0; k < 4; k++) m.node(k * 1.25f - 1.875f, 0.05f, mix(z0, z1, i / 8f) - ran, 0.5f, 0.5f, alpha(k == 0 || k == 3 ? BLOOD : RED, k == 0 || k == 3 || i == 0 || i == 8 ? 0 : 0.62f * glow));
                m.net(SOFT, false, 4);
            }
        }
        for (int i = GATES - 1; i >= 0; i--) {
            float born = i == 0 ? 4.6f : 7.4f + i * 0.62f, f = clamp((t - born) / 3.2f); if (f <= 0) continue;
            float shut = smooth((t - 40 - 0.55f * i) / 7.5f), gone = i == GATES - 1 ? clamp((t - 54) / 8) : 0; if (shut >= 1 && i < GATES - 1 || gone >= 1) continue;
            float fall = 1 - f * f, z = 2.6f + 1.3f * i, y = i == 0 ? -4.9f * (1 - ease((t - born) / 4)) : 8.5f * fall + (f >= 1 ? 0.22f * Math.max(0, sin((t - born - 3.2f) * 1.3f)) * (float) Math.exp(-(t - born - 3.2f) * 0.8f) : 0);
            float yaw = 0.40f * sin(i * 0.95f + 0.5f), x = 0.42f * sin(i * 0.62f), big = 1.02f + 0.05f * sin(i * 1.7f);
            if (i < GATES - 1) { yaw = mix(yaw, 0.40f * sin((GATES - 1) * 0.95f + 0.5f) + 0.9f * sin(shut * 3.1416f), shut); z = mix(z, last - 0.05f, shut); x = mix(x, 0.42f * sin((GATES - 1) * 0.62f), shut); }
            turn(yaw, 0, i == 0 ? 0 : 0.12f * fall * sin(i * 2.1f));
            put(m, i == 0 ? RoninModels.GATE_FIRST : RoninModels.GATE, x, y, z - ran, big, -99, 99, 0, 0, gone);
            float dust = (t - born - (i == 0 ? 1.5f : 3.2f)) / 7;                   // the feet hit the ground
            if (dust > 0 && dust < 1 && (i % 2 == 0 || m.detail() > 0.6f)) for (int s = -1; s < 2; s += 2) m.sprite(SMOKE, false, x + s * cos(yaw) * (1.7f + 0.5f * dust), 0.22f + 0.2f * dust, z - s * sin(yaw) * 1.7f - ran, 0.35f + 0.4f * dust, i * 1.7f + s, alpha(0xFFD9C3AE, 0.55f * (1 - dust)));
            // the cut at this gate, when they are just through it
            float pass = 0; for (float q = 15.5f; q < 34; q += 0.5f) if (ranGates(q) >= 2.6f + 1.3f * i) { pass = q; break; }
            float u = (t - pass) / 5.5f;
            if (pass > 0 && u > 0 && u < 1) for (int j = 0; j < 3; j++) {
                float s = i % 2 == 0 ? 1 : -1, w = (1 - u) * (j == 0 ? 0.52f : j == 1 ? 0.24f : 0.7f), sweep = ease(u * 3.5f);
                for (int k = 0; k <= 7; k++) { float v = k / 7f * sweep, a = -1.35f + 2.7f * v; m.point(x + s * sin(a) * 1.75f, 1.75f - s * 0.55f * sin(a) + 0.35f * cos(a), z + 1.05f * cos(a) - 0.35f - ran, w * (float) Math.sqrt(clamp(4 * v * (1.02f - v))), j == 0 ? RED : j == 1 ? 0xFFFFF6E6 : alpha(RED, 0.5f)); }
                m.ribbon(SOFT, j == 2, 0, 0.5f);
            }
        }
    }

    // ================================================================== Half a Moon
    /** A dull red moon comes up behind them; one cut, its bone-white edge hangs in the air; the sword is home again, and only now the upper half of the moon slides off along the same slant; both halves run down like wet ink. */
    private static void halfMoon(MagicMesh m, float t) {
        boolean out = t > 11.6f && t < 21.6f;
        if (t < 34) hilt(m, HALF_A_MOON_HILT, 4, t, t < 4 || out ? -9 : 0.06f * span(t, 9, 11, 11.6f, 12));
        if (out) sword(m, HALF_A_MOON_SWORD, 11, t);
        float r = 3.3f, up = ease((t - 1) / 11), melt = clamp((t - 30.5f) / 8.5f), cy = 3.6f - 7.2f * (1 - up) - 0.9f * melt, cz = -3.9f, slide = 2.3f * smooth((t - 20) / 6.5f), yaw = 2.5f, tilt = 0.44f;
        if (up > 0 && melt < 1) {
            m.facing(0, cy, cz, facing);
            m.sprite(SOFT, false, -facing[0] * 3.2f, cy - facing[1] * 3.2f, cz - facing[2] * 3.2f, 6.6f, 0, alpha(BLOOD, 0.55f * up * (1 - melt)));
            turn(yaw, tilt, 0); float hot = 0.10f * (1 - up) + 0.75f * smooth(melt * 1.6f), dx = sin(yaw) * cos(tilt), dy = -sin(tilt), dz = cos(yaw) * cos(tilt);
            put(m, RoninModels.MOON_LO, 0, cy, cz, r, -99, 99, hot, 0xFF1A0A12, melt);
            put(m, RoninModels.MOON_HI, dx * slide, cy + dy * slide + 0.01f, cz + dz * slide, r, -99, 99, hot, 0xFF1A0A12, melt);
            // the ink runs down from both
            float run = clamp((t - 25) / 9);
            if (run > 0) for (int i = 0; i < 14; i++) {
                float a = i * 0.4488f + 0.2f, late = clamp(run * 1.6f - 0.6f * rnd(i, 4)), R = r * (0.78f + 0.2f * rnd(i, 8)), x = cos(a) * R + (i % 2 == 0 ? dx * slide * 0.6f : 0), z = cz + sin(a) * R + (i % 2 == 0 ? dz * slide * 0.6f : 0), y = cy - r * 0.45f + 0.5f * sin(i * 2.3f), l = Math.min(y - 0.05f, 4.2f * late);
                if (l <= 0.1f) continue;
                float w = (0.10f + 0.13f * rnd(i, 2)) * (1 - smooth((t - 34) / 5));
                m.point(x, y, z, w * 1.5f, 0xFF8A1420); m.point(x, y - l * 0.5f, z, w, 0xFF4A0C16); m.point(x, y - l * 0.92f, z, w * 1.25f, INK); m.point(x, y - l, z, w * 0.3f, INK); m.ribbon(SOFT, false, 0, 0.5f);
            }
        }
        // the edge of the cut, hanging in the air in front of the foes: a crescent of red with a bone-white rim
        float edge = span(t, 12.6f, 13.6f, 17, 25), swept = ease((t - 12.6f) / 1.4f);
        if (edge > 0) {
            int n = m.some(20, 12);
            for (int j = 0; j < 2; j++) {
                for (int i = 0; i <= n; i++) {
                    float u = i / (float) n * swept, a = 1.12f - 2.24f * u, body = (float) Math.sqrt(clamp(4 * u * (1.0001f - u))), w = body * (1.7f * (0.35f + 0.65f * edge)), x0 = sin(a), z0 = cos(a), y = 1.55f - 1.05f * sin(a), R = 5.2f + 0.05f * (t - 14);
                    m.node(x0 * (R - w), y + 0.15f, z0 * (R - w), 0.5f, 0.97f, alpha(BLOOD, 0)); m.node(x0 * (R - w * 0.35f), y, z0 * (R - w * 0.35f), 0.5f, 0.6f, alpha(j == 0 ? RED : EMBER, edge * (j == 0 ? 0.9f : 0.3f))); m.node(x0 * R, y, z0 * R, 0.5f, 0.5f, alpha(j == 0 ? BLOOD : RED, edge * (j == 0 ? 1 : 0.4f)));
                }
                m.net(SOFT, j == 1, 3);
            }
            for (int j = 0; j < 2; j++) {
                for (int i = 0; i <= n; i++) { float u = i / (float) n * swept, a = 1.12f - 2.24f * u, R = 5.2f + 0.05f * (t - 14); m.point(sin(a) * R, 1.55f - 1.05f * sin(a), cos(a) * R, (j == 0 ? 0.24f : 0.13f) * edge * (0.25f + 0.75f * (float) Math.sqrt(clamp(4 * u * (1.0001f - u)))), j == 0 ? 0xFF7A0E18 : 0xFFFFF4E0); }
                m.ribbon(SOFT, false, 0, 0.5f);
            }
        }
    }

    // ================================================================== Tall Grass
    private static final Props.Model[] TUFT = {RoninModels.TUFT0, RoninModels.TUFT1, RoninModels.TUFT2}, PLUMES = {RoninModels.PLUMES0, RoninModels.PLUMES1, RoninModels.PLUMES2};
    private static float walkX, walkZ;
    /** Where that is which walks in the grass: from the caster to the foes, twice round them, closer the second time. */
    private static void walker(float t) {
        float u = (t - 11) / 5; if (u < 1) { walkX = 3.2f * smooth(u); walkZ = -6.5f + 6.5f * clamp(u); return; }
        float a = (t - 16) * 0.48f, r = 3.2f - 0.055f * (t - 16); walkX = cos(a) * r; walkZ = sin(a) * r;
    }

    /** One bent stalk; then a field of black pampas, higher than a man; something runs a lane through it, round the foes, twice; one stroke of wind takes all the plumes. */
    private static void tallGrass(MagicMesh m, float t) {
        float first = span(t, 0.5f, 4, 46, 54);
        if (first > 0) { float b = 0.30f + 0.55f * smooth((t - 3) / 5) * (1 - 0.6f * smooth((t - 12) / 6)); along(-sin(b) * 0.5f, cos(b), sin(b), 0, -sin(b), cos(b)); put(m, RoninModels.TUFT1, 0.55f, 0, 1.5f, 0.62f * first); put(m, RoninModels.PLUMES1, 0.55f, 0, 1.5f, 0.62f * first, -99, 99, 0, 0, clamp((t - 46) / 6)); }
        m.hold(8);
        int n = m.some(21, 14); float wind = smooth((t - 44) / 5), away = clamp((t - 46) / 12);
        for (int i = 0; i < n; i++) {
            float r = 6.3f * (float) Math.sqrt((i + 0.5f) / n), a = i * 2.39996f + 0.7f, x = cos(a) * r, z = sin(a) * r, born = 6 + 0.55f * (z + 6.3f) + 1.2f * rnd(i, 3), grown = ease((t - born) / 7), gone = clamp((t - 52 - 2 * rnd(i, 6)) / 6);
            if (grown <= 0 || gone >= 1) continue;
            float bx = 0.10f * sin(t * 0.16f - z * 0.55f + x * 0.2f) + 0.10f, bz = 0.07f * sin(t * 0.13f - x * 0.5f) + 0.05f;                     // long waves
            for (int k = 0; k < 5; k++) {                                              // it bends away from the lane, and rises again behind the walker
                float past = t - k * 1.5f; if (past < 11 || t > 47) continue;
                walker(past); float dx = x - walkX, dz = z - walkZ, d = (float) Math.sqrt(dx * dx + dz * dz) + 0.05f, push = 0.95f * clamp(1.75f - d * 0.70f) * (1 - k * 0.15f) * (1 - smooth((t - 41) / 5)); bx += dx / d * push; bz += dz / d * push;
            }
            bx += 1.0f * wind * (1 - 0.4f * away); float l = (float) Math.sqrt(1 + bx * bx + bz * bz), size = (1.02f + 0.28f * rnd(i, 7)) * (0.15f + 0.85f * grown);
            along(bx / l, 1 / l, bz / l, sin(i * 1.9f), 0, cos(i * 1.9f));
            put(m, TUFT[i % 3], x, -0.05f, 8 + z, size, -99, 99, 0, 0, gone);
            float fly = clamp((t - 45.5f - 2.2f * rnd(i, 5) - 0.22f * (x + 6)) / 9); if (fly >= 1) continue;
            float s = size * (1 - 0.55f * fly); put(m, PLUMES[i % 3], x + ux * (size - s) * 2.5f + 7.5f * fly * fly, uy * (size - s) * 2.5f + 2.6f * fly + 0.4f * sin(fly * 9 + i), 8 + z + 1.2f * fly * sin(i * 1.7f), s, -99, 99, 0, 0, clamp(fly * 1.5f - 0.5f));
        }
        // what walks there: nothing to be seen of it but two red eyes, low between the stalks
        float seen = span(t, 11, 13, 40, 43);
        if (seen > 0) {
            walker(t); float x = walkX, z = walkZ; walker(t + 0.5f); float dx = walkX - x, dz = walkZ - z, l = 1 / Math.max(1e-3f, (float) Math.sqrt(dx * dx + dz * dz)); dx *= l; dz *= l;
            for (int s = -1; s < 2; s += 2) for (int j = 0; j < 2; j++) { float ex = x + dx * 0.4f + dz * 0.26f * s, ez = 8 + z + dz * 0.4f - dx * 0.26f * s, y = 1.55f + 0.12f * sin(t * 0.9f); m.streak(SOFT, false, ex - dx * 0.8f, y + 0.05f, ez - dz * 0.8f, dx * 0.95f, 0, dz * 0.95f, j == 0 ? 0.21f : 0.09f, alpha(j == 0 ? RED : EMBER, 0), alpha(j == 0 ? RED : 0xFFFFE0B0, seen)); m.sprite(SOFT, false, ex, y, ez, j == 0 ? 0.24f : 0.10f, 0, alpha(j == 0 ? RED : 0xFFFFE8C0, seen)); }
        }
        // the stroke of wind: three long pale strokes over the heads of the grass
        for (int j = 0; j < 3; j++) {
            float u = (t - 43.5f - j * 1.1f) / 9; if (u <= 0 || u >= 1) continue;
            for (int k = 0; k < 2; k++) {
                for (int i = 0; i <= 10; i++) { float v = i / 10f, x = -8 + 17 * u + 6.5f * (v - 1); m.point(x, 3.4f + 0.5f * j + 0.5f * sin(x * 0.55f + j * 2), 5.2f + 2.9f * j, (k == 0 ? 0.24f : 0.11f) * (float) Math.sqrt(clamp(4 * v * (1.0001f - v))) * (1 - u * u), k == 0 ? 0xFF9A3038 : BONE); }
                m.ribbon(SOFT, false, 0, 0.5f);
            }
        }
        m.hold(-1);
    }

    // ================================================================== The Shadow Leaves First
    private static final float[] BODY_OUT = outward(RoninModels.SHADE_BODY), SHEAD_OUT = outward(RoninModels.SHADE_HEAD), SARM_OUT = outward(RoninModels.SHADE_ARM), SLEG_OUT = outward(RoninModels.SHADE_LEG);
    private static float ranShadow(float t) { float u = 1 - clamp((t - 6.5f) / 9); return 13 * (1 - u * u); }
    /** The black figure: where its feet are, how it leans (1.57 = it lies on the ground), how thick it still is. */
    private static float fz, fl, fs;
    private static float py, pz;
    private static void place(float y, float z) { py = 0.03f + (y * cos(fl) - z * sin(fl)) * fs; pz = fz + (y * sin(fl) + z * cos(fl)) * fs; }
    private static void limb(MagicMesh m, Props.Model d, float[] out, float x, float y, float z, float swing, float roll) {
        place(y, z); turn(0, fl + swing, roll); float px = x * fs; if (out != null) rim(m, d, out, px, py, pz, fs, -99, 0.06f, RED); put(m, d, px, py, pz, fs);
    }

    /** They stand still, but their shadow on the ground turns its head, gets up, draws and runs as a long black figure through the foes; they sink into ink where they stood and rise where it ended; one red line marks the way. */
    private static void shadowLeaves(MagicMesh m, float t) {
        float ran = ranShadow(t), lead = 13.6f * ease((t - 4.4f) / 6.2f), stop = smooth((t - 10) / 3), down = smooth((t - 12) / 4);
        // the ink they sink into, the ink they rise from
        for (int k = 0; k < 2; k++) {
            float on = k == 0 ? span(t, 2, 6.5f, 11, 20) : span(t, 9.5f, 13, 20, 29), z = (k == 0 ? 0 : 13) - ran, r = 1.75f * on; if (on <= 0.02f) continue;
            int n = 20;
            for (int j = 0; j < 3; j++) for (int i = 0; i <= n; i++) { float a = TAU * i / n, q = j / 2f, R = r * q * (1 + 0.16f * sin(a * 3 + k) * q + 0.09f * sin(a * 5 + 2) * q); m.node(cos(a) * R, 0.045f, z + sin(a) * R, 157 / 256f, 150 / 256f, j == 2 ? 0xFFD02030 : INK); }
            m.net(KIT, false, n + 1);
            float splash = (t - (k == 0 ? 6.5f : 14)) / 8;
            if (splash > 0 && splash < 1) for (int i = 0; i < 9; i++) { float a = i * 0.698f + k, R = 0.7f + 1.1f * splash, h = 2.6f * splash * (1 - splash) * (0.7f + 0.6f * rnd(i, 3)); m.streak(SOFT, false, cos(a) * R, h * 1.6f, z + sin(a) * R, cos(a) * 0.25f, 0.35f * (1 - 2 * splash), sin(a) * 0.25f, 0.11f * (1 - splash), INK, i % 3 == 0 ? RED : INK); }
        }
        // the way: a broad wet stroke of ink with a red edge, and the one red line
        float drawn = clamp(lead / 14), dry = clamp((t - 17) / 13);
        if (drawn > 0.02f && dry < 1) {
            int n = 14;
            for (int i = 0; i <= n; i++) {
                float u = i / (float) n * drawn, z = 0.6f + 13.2f * u - ran, x = 0.35f * sin(u * 6), h = 1.15f * (0.45f + 0.75f * u) * (float) Math.sqrt(clamp(u * 9 + 0.15f)) * (1 - 0.7f * dry) * clamp((drawn - u) * 9 + 0.35f), y = 0.72f + 0.10f * sin(u * 8);
                float on = 0.77f * clamp(1.25f - dry * 1.6f + 0.25f * u); m.node(x - 0.10f, y - h * 0.5f, z, (160.5f + 95 * u) / 256f, 103.5f / 256f, alpha(0xFFFFFFFF, on)); m.node(x + 0.16f, y, z, (160.5f + 95 * u) / 256f, 92 / 256f, alpha(0xFFFFFFFF, on)); m.node(x - 0.10f, y + h * 0.5f, z, (160.5f + 95 * u) / 256f, 80.5f / 256f, alpha(0xFFFFFFFF, on));
            }
            m.net(KIT, false, 3);
            for (int j = 0; j < 2; j++) {
                for (int i = 0; i <= 10; i++) { float u = i / 10f * drawn; m.point(0.35f * sin(u * 6) + 0.12f, 1.05f, 0.4f + 13.4f * u - ran, (j == 0 ? 0.13f : 0.055f) * (1 - dry), j == 0 ? RED : 0xFFFFC8A8); }
                m.ribbon(SOFT, false, 0, 0.5f);
            }
        }
        // the figure
        fs = 1.62f * smooth(t / 2.2f) * (1 - down); if (fs <= 0.02f) return;
        float up = smooth((t - 2.6f) / 2.6f), gait = (t - 4) * 1.25f, go = span(t, 4.2f, 5.4f, 9.5f, 11.5f), draws = smooth((t - 2.8f) / 1.6f), cut = snap((t - 6) / 2.2f);
        fl = mix(1.50f, 0.42f - 0.30f * stop, up); fz = 0.25f + lead - ran;
        limb(m, RoninModels.SHADE_BODY, BODY_OUT, 0, 0, 0, 0, 0);
        place(1.86f, 0.03f); turn(0.9f * smooth((t - 1) / 1.6f) * (1 - smooth((t - 3) / 1.5f)), fl * (1 - 0.7f * up), 0); rim(m, RoninModels.SHADE_HEAD, SHEAD_OUT, 0, py, pz, fs, -99, 0.06f, RED); put(m, RoninModels.SHADE_HEAD, 0, py, pz, fs);
        float swing = 0.95f * sin(gait) * go;
        limb(m, RoninModels.SHADE_LEG, SLEG_OUT, 0.15f, 0.90f, 0, -swing, 0.05f); limb(m, RoninModels.SHADE_LEG, SLEG_OUT, -0.15f, 0.90f, 0, swing, -0.05f);
        limb(m, RoninModels.SHADE_ARM, SARM_OUT, 0.43f, 1.62f, 0, swing * 0.8f + 0.4f * go, 0.35f);
        float lift = -1.35f * draws - 0.35f * cut + 0.6f * stop, side = -0.55f + 0.2f * cut; limb(m, RoninModels.SHADE_ARM, SARM_OUT, -0.43f, 1.62f, 0, lift, side);
        float hx = -0.43f * fs - ux * 0.72f * fs, hy = py - uy * 0.72f * fs, hz = pz - uz * 0.72f * fs;                                       // the fist is at the end of the arm
        turn(-1.15f + 2.0f * cut, mix(1.30f, 1.45f, stop), 0); if (draws > 0.1f) put(m, RoninModels.SHADE_SWORD, hx, hy, hz, 1.35f * fs * draws);
    }

    // ================================================================== The Mask Mends
    private static final Props.Model[] SHARD = {RoninModels.MASK0, RoninModels.MASK1, RoninModels.MASK2, RoninModels.MASK3, RoninModels.MASK4, RoninModels.MASK5, RoninModels.MASK6, RoninModels.MASK7, RoninModels.MASK8};
    /** The middle of each shard on the mask, x and y. */
    private static final float[] SEAT = {-0.62f, 2.35f, 0.10f, 2.45f, 0.72f, 2.20f, -0.75f, 1.62f, -0.10f, 1.75f, 0.62f, 1.55f, -0.55f, 0.95f, 0.08f, 0.98f, 0.72f, 0.92f};
    /** Where the mask stands, how it is turned; put() of a thing that is fixed to it at x y z, with a turn of its own. */
    private static float maskX, maskY, maskZ, maskYaw, maskNod, maskBig;
    private static void onMask(MagicMesh m, Props.Model d, float x, float y, float z, float pitch, float roll, float size, float hot, int light, float gone) {
        turn(maskYaw, maskNod, 0); float zx = sy * uz - sz * uy, zy = sz * ux - sx * uz, zz = sx * uy - sy * ux, X = maskX + (sx * x + ux * y + zx * z) * maskBig, Y = maskY + (sy * x + uy * y + zy * z) * maskBig, Z = maskZ + (sz * x + uz * y + zz * z) * maskBig;
        turn(maskYaw, maskNod + pitch, roll); put(m, d, X, Y, Z, maskBig * size, -99, 99, hot, light, gone);
    }

    /** Two fingers wake the broken mask; its pieces come together before them as high as a door, the cracks are filled with gold; it looks about, frowns, drops its jaw; it comes apart along the gold seams. */
    private static void maskMends(MagicMesh m, float t) {
        float wake = span(t, 2, 5, 11, 15); if (wake > 0) { m.sprite(SOFT, false, 0.72f, 1.95f, 0.30f, 0.20f * wake, 0, alpha(RED, wake)); m.sprite(SOFT, true, 0.76f, 1.95f, 0.34f, 0.55f * wake, 0, alpha(RED, 0.8f * wake)); }
        float beat = t < 14 ? 0 : (float) Math.exp(-(t - 14) * 0.25f) * sin((t - 14) * 0.7f + 0.6f), apart = smooth((t - 40) / 11), look = 1.5f * span(t, 4, 11, 22, 28) - 1.1f * span(t, 25, 31, 37, 42);
        maskX = 0; maskY = 0.62f + 0.05f * sin(t * 0.18f); maskZ = 2.15f + 0.30f * beat; maskYaw = 0.55f * look; maskNod = 0.10f * smooth((t - 16) / 5) * (1 - apart) - 0.10f * beat; maskBig = 1.10f + 0.12f * beat;
        float frown = smooth((t - 14) / 3.5f), jaw = 0.58f * span(t, 16.5f, 20, 33, 38) * (1 + 0.08f * sin(t * 1.7f)), gone = clamp((t - 43) / 8);
        for (int i = 0; i < 9; i++) {
            float come = clamp((t - 2.5f - 0.75f * ((i * 5) % 9)) / 6), far = 1 - ease(come), a = i * 2.4f + 0.6f, x = SEAT[i * 2], y = SEAT[i * 2 + 1], out = 0.95f * apart; if (come <= 0) continue;
            float px = cos(a) * 2.3f * far + x * out, py = (0.8f * sin(a) + 0.35f) * 1.8f * far + (y - 1.5f) * out * 0.6f - 1.2f * apart * apart, pz = -0.4f * far + 0.35f * out * sin(i * 2f), roll = 2.4f * far * (i % 2 == 0 ? 1 : -1) + 0.6f * apart * sin(i * 1.9f), pitch = 1.6f * far + 0.8f * apart * cos(i * 2.7f);
            // it turns about its own middle: where its origin has to be for that
            float cr = cos(roll), sr = sin(roll), cp = cos(pitch), sp = sin(pitch), X = x * cr - y * sr, Y0 = x * sr + y * cr, Y = Y0 * cp - 0.45f * sp, Z = Y0 * sp + 0.45f * cp, seam = 0.55f * span(t, 11.5f, 14, 14.5f, 19) + 0.5f * span(t, 38, 41, 42, 46), size = 0.35f + 0.65f * ease(come * 1.4f);
            onMask(m, SHARD[i], x - X * size + px, y - Y * size + py, 0.45f - Z * size + pz, pitch, roll, size, 0.35f * seam, 0xFFFFD890, gone);
            float glint = span(t, 10.5f + 0.75f * ((i * 5) % 9) * 0.4f, 14, 14.5f, 21);
            if (glint > 0) { turn(maskYaw, maskNod, 0); m.sprite(SPARK, false, maskX + (sx * x * 0.6f + ux * y) * maskBig, maskY + uy * (y + 0.4f) * maskBig, maskZ + 0.95f, 0.34f * glint, i + t * 0.05f, alpha(0xFFF0B030, glint)); }
        }
        float whole = smooth((t - 10.5f) / 3), falls = 1.6f * apart * apart; if (whole <= 0 || gone >= 1) return;
        onMask(m, RoninModels.MASK_BROW_L, 0.02f, 1.86f - 0.10f * frown - falls, 0.86f, 0, 0.12f - 0.10f * frown + 0.5f * apart, whole, 0, 0, gone); onMask(m, RoninModels.MASK_BROW_R, -0.02f, 1.86f - 0.10f * frown - falls, 0.86f, 0, -0.12f + 0.10f * frown - 0.5f * apart, whole, 0, 0, gone);
        onMask(m, RoninModels.MASK_TEETH, 0, 0.64f - falls, 0.02f, 0, 0, whole, 0, 0, gone);
        onMask(m, RoninModels.MASK_JAW, 0, 0.58f - 0.30f * jaw - 1.3f * falls, 0.02f - 0.25f * jaw, jaw, 0, whole, 0, 0, gone);
        // the red eye
        float eye = whole * (1 - apart); turn(maskYaw, maskNod, 0); float zx = sy * uz - sz * uy, zy = sz * ux - sx * uz, zz = sx * uy - sy * ux, ex = maskX + (sx * 0.47f + ux * 1.5f + zx * 0.62f) * maskBig, ey = maskY + (sy * 0.47f + uy * 1.5f + zy * 0.62f) * maskBig, ez = maskZ + (sz * 0.47f + uz * 1.5f + zz * 0.62f) * maskBig;
        m.sprite(SOFT, false, ex, ey, ez, 0.17f * eye, 0, alpha(0xFFFF7A50, eye)); m.sprite(SOFT, true, ex + zx * 0.1f, ey, ez + zz * 0.1f, (0.7f + 0.3f * frown) * eye, 0, alpha(RED, 0.9f * eye));
        // what it says is seen, not heard: a hot red breath out of the open mouth
        float roar = span(t, 17, 20, 31, 37);
        if (roar > 0) for (int i = 0; i < 7; i++) {
            float side = (i - 3) / 3f, high = (i % 3 - 1) * 0.22f, reach = 3.2f * smooth((t - 17) / 5) * (0.75f + 0.25f * rnd(i, 3));
            for (int j = 0; j <= 7; j++) {
                float v = j / 7f, d = 0.45f + reach * v, w = sin(v * 5 - t * 0.55f + i * 1.7f) * 0.20f * v, x = side * (0.32f + 0.95f * v) + w, y = 0.38f + high * (0.6f + 1.4f * v) + 0.45f * v * v + 0.6f * w;
                m.point(maskX + (sx * x + ux * y + zx * d) * maskBig, maskY + (sy * x + uy * y + zy * d) * maskBig, maskZ + (sz * x + uz * y + zz * d) * maskBig, 0.23f * (0.45f + 0.8f * v) * (1.02f - v * v) * roar, alpha(v < 0.3f ? EMBER : v < 0.65f ? RED : BLOOD, roar * (0.95f - 0.75f * v)));
            }
            m.ribbon(SOFT, false, 0, 0.5f);
        }
    }

    // ================================================================== Five Cuts, One Sound
    private static final Props.Model[] STROKE = {RoninModels.STROKE0, RoninModels.STROKE1, RoninModels.STROKE2, RoninModels.STROKE3, RoninModels.STROKE4};
    /** The way of the brush in each stroke, ten places of x and y (as in kit/models.py). */
    private static final float[][] WAY = {way(-1.3f, 0.62f, -0.7f, 0.52f, 0, 0.10f, 0.7f, -0.42f, 1.3f, -0.98f), way(0.25f, 1.35f, -0.05f, 0.75f, -0.10f, 0, 0.05f, -0.65f, 0.55f, -1.0f, 0.95f, -0.72f),
            way(1.15f, 0.95f, 0.60f, 0.72f, 0.02f, 0.18f, -0.42f, -0.50f, -1.05f, -1.05f), way(-1.2f, 0.05f, -0.62f, 0.62f, 0.15f, 0.72f, 0.70f, 0.15f, 0.28f, -0.55f, -0.55f, -0.85f), way(-1.35f, -0.55f, -0.8f, -0.15f, -0.1f, 0.10f, 0.6f, 0.32f, 1.25f, 0.92f)};
    private static float[] way(float... p) {
        float[] o = new float[20]; int n = p.length / 2;
        for (int i = 0; i < 10; i++) {
            float u = i / 9f * (n - 1); int k = Math.min((int) u, n - 2); float f = u - k;
            for (int j = 0; j < 2; j++) {
                float b = p[k * 2 + j], c = p[k * 2 + 2 + j], a = k > 0 ? p[k * 2 - 2 + j] : 2 * b - c, d = k + 2 < n ? p[k * 2 + 4 + j] : 2 * c - b;
                o[i * 2 + j] = 0.5f * (2 * b + (c - a) * f + (2 * a - 5 * b + 4 * c - d) * f * f + (3 * b - a - 3 * c + d) * f * f * f);
            }
        }
        return o;
    }
    private static final float[] MARK = {-2.4f, 6.4f, 0.4f, 8.4f, 2.8f, 6.8f, -1.6f, 10.6f};
    /** The first faces of a model, as far as the brush has come; {@code left} how much of the picture is still there. */
    private static void written(MagicMesh m, Props.Model d, float x, float y, float z, float scale, float far, float left) {
        float zx = sy * uz - sz * uy, zy = sz * ux - sx * uz, zz = sx * uy - sy * ux; int n = Math.min(d.faces, (int) (far * d.faces / 4 + 0.99f) * 4), a = (int) (196 * left); if (a < 4) return;
        for (int i = 0; i < n; i++) {
            for (int k = 0; k < 4; k++) { int o = (i * 4 + k) * 3; float p = d.at[o] * scale, q = d.at[o + 1] * scale, r = d.at[o + 2] * scale; corner[k * 3] = x + sx * p + ux * q + zx * r; corner[k * 3 + 1] = y + sy * p + uy * q + zy * r; corner[k * 3 + 2] = z + sz * p + uz * q + zz * r; }
            for (int j = 0; j < 4; j++) { int k = j == 2 ? 3 : j == 3 ? 2 : j; m.node(corner[k * 3], corner[k * 3 + 1], corner[k * 3 + 2], d.uv[(i * 4 + k) * 2], d.uv[(i * 4 + k) * 2 + 1], a << 24 | 0xFFFFFF); }
            m.net(KIT, false, 2);
        }
    }

    /** They run up into ink; before each foe one stroke of a broad brush, each written differently; they stand there again and wipe the blade; a seal is stamped beside every stroke, and all of them open at once. */
    private static void fiveCuts(MagicMesh m, float t) {
        // the ink they turn to: it climbs from the feet in long wet bands, and comes down again as them
        float leave = clamp((t - 2) / 7), back = clamp((t - 11.5f) / 6);
        for (int k = 0; k < 2; k++) {
            float u = k == 0 ? leave : 1 - back; if (u <= 0 || u >= 1) continue;
            for (int i = 0; i < 9; i++) {
                float a = i * 0.698f, r = 0.36f + 0.12f * sin(i * 2.1f), top = 2.35f * ease(u * 1.5f) * (0.7f + 0.3f * rnd(i, 2)), foot = 2.6f * smooth(u * 1.5f - 0.5f) * (0.7f + 0.3f * rnd(i, 2)); if (top - foot < 0.05f) continue;
                for (int j = 0; j <= 5; j++) { float v = j / 5f, y = mix(foot, top, v), b = a + 0.5f * sin(y * 1.3f + i); m.point(cos(b) * r * (1 + 0.35f * u * v), y + 0.03f, sin(b) * r * (1 + 0.35f * u * v), 0.20f * (float) Math.sqrt(clamp(4.2f * v * (1.03f - v))), v > 0.75f ? BLOOD : INK); }
                m.ribbon(SOFT, false, 0, 0.5f);
            }
        }
        int foes = m.places > 0 ? Math.min(4, m.places) : m.places < 0 ? 4 : 1;                      // always five strokes: whoever is left over gets the next one too, a little beside the first
        for (int i = 0; i < 5; i++) {
            int f = i % foes, again = i / foes; float x = m.places > 0 ? m.place[f * 3] : MARK[f * 2], y = m.places > 0 ? m.place[f * 3 + 1] : 0, z = m.places > 0 ? m.place[f * 3 + 2] : MARK[f * 2 + 1], born = 5.5f + i * 2.1f, side = foes == 1 ? 2.35f * sin(i * TAU / 5) : again == 0 ? 0 : again % 2 == 1 ? 1.7f * ((again + 1) / 2) : -1.7f * (again / 2), high = foes == 1 ? 0.95f + 1.75f * cos(i * TAU / 5) : again == 0 ? 0 : 0.75f * (again % 2);      // round a lone foe they stand in a ring
            if (t < born) continue;
            m.hold(z); m.facing(x, y + 1.3f, z, facing);
            float fx = facing[0], fz = facing[2], l = 1 / Math.max(1e-3f, (float) Math.sqrt(fx * fx + fz * fz)); fx *= l; fz *= l;
            float X = x + fx * 0.65f + fz * side, Y = y + 1.55f + high, Z = z + fz * 0.65f - fx * side, far = clamp((t - born) / 2.6f), dry = clamp((t - 24) / 12), big = foes == 1 ? 0.86f : 1.02f;
            turn((float) Math.atan2(fx, fz), 0, 0);
            written(m, STROKE[i], X, Y, Z, big, far, 1 - dry);
            float[] w = WAY[i];
            // the wet head of the brush
            if (far < 1) { int k = Math.min(9, (int) (far * 9.99f)); for (int j = 0; j < 5; j++) { float a = j * 1.26f + t; m.sprite(SOFT, false, X + sx * w[k * 2] * big + sx * cos(a) * 0.3f, Y + w[k * 2 + 1] * big + sin(a) * 0.3f, Z + sz * w[k * 2] * big + sz * cos(a) * 0.3f, 0.10f + 0.05f * j / 5f, 0, j % 2 == 0 ? INK : BLOOD); } }
            // it opens: a thin bone-white cut along the whole stroke, red behind it
            float open = span(t, 19.6f, 20.2f, 23, 31), wide = 0.35f + 0.65f * (float) Math.exp(-Math.max(0, t - 20.2f) * 0.35f);
            if (open > 0) for (int j = 0; j < 3; j++) {
                for (int k = 0; k < 10; k++) { float v = k / 9f, a = w[k * 2] * big * 1.08f, b = w[k * 2 + 1] * big * 1.08f; m.point(X + sx * a + fx * (0.38f + 0.02f * j), Y + b, Z + sz * a + fz * (0.38f + 0.02f * j), (j == 0 ? 0.27f : j == 1 ? 0.17f : 0.42f) * wide * open * (float) Math.sqrt(clamp(4.1f * v * (1.02f - v))), j == 0 ? RED : j == 1 ? 0xFFFFF6E6 : alpha(RED, 0.28f)); }
                m.ribbon(SOFT, j == 2, 0, 0.5f);
            }
            if (foes == 1 && open > 0) for (int j = 0; j < 2; j++) {                  // and through the lone foe itself, all five at once
                float b = (i + 0.5f) * TAU / 10, reach = 2.1f * ease((t - 19.6f) / 1.2f), cx = x + fx * 0.75f, cy = y + 1.15f, cz = z + fz * 0.75f;
                for (int k = 0; k <= 6; k++) { float v = k / 3f - 1, q = v * reach; m.point(cx + sx * cos(b) * q, cy + sin(b) * q, cz + sz * cos(b) * q, (j == 0 ? 0.20f : 0.09f) * open * wide * (1.02f - v * v), j == 0 ? RED : 0xFFFFF6E6); }
                m.ribbon(SOFT, false, 0, 0.5f);
            }
            // ink runs down from it
            float run = clamp((t - 21) / 12);
            if (run > 0) for (int k = 1; k < 9; k += 2) {
                float a = w[k * 2] * big, b = Y + w[k * 2 + 1] * big - 0.25f, len = Math.min(b - y - 0.04f, 2.3f * ease(run) * (0.55f + 0.45f * rnd(k, i))), thin = (0.085f + 0.05f * rnd(i, k)) * (1 - smooth((t - 35) / 6)); if (len <= 0.05f || thin < 0.004f) continue;
                m.point(X + sx * a, b, Z + sz * a, thin, BLOOD); m.point(X + sx * a, b - len * 0.6f, Z + sz * a, thin * 0.7f, INK); m.point(X + sx * a, b - len * 0.93f, Z + sz * a, thin * 1.35f, INK); m.point(X + sx * a, b - len, Z + sz * a, thin * 0.4f, INK); m.ribbon(SOFT, false, 0, 0.5f);
            }
            // the seal stone comes, stamps, goes; its red print stays beside the stroke
            float sideX = i % 2 == 0 ? 1.15f : -1.25f, low = i == 1 || i == 3 ? 0.85f : -0.75f; if (i == 2) low = -0.95f; if (i == 4) low = -0.85f;
            float cx = X + sx * sideX * big + fx * 0.20f, cy = Y + low * big, cz = Z + sz * sideX * big + fz * 0.20f, come = clamp((t - 16.2f) / 3.8f), off = t < 20 ? 1.5f * (1 - come * come) : 1.7f * ease((t - 21) / 5), size = 0.95f * smooth((t - 16) / 1.5f) * (1 - smooth((t - 23.5f) / 3));
            if (size > 0.02f) { float tilt = Math.min(1, off * 1.3f); along(fx * (1 - 0.45f * tilt), 0.95f * tilt, fz * (1 - 0.45f * tilt), 0, -1, 0); put(m, RoninModels.HANKO, cx + ux * (off + 0.03f), cy + uy * off, cz + uz * (off + 0.03f), size); }
            float print = t < 20 ? 0 : 1 - smooth((t - 27) / 10);
            if (print > 0) {
                turn((float) Math.atan2(fx, fz), 0, 0); int c = (int) (250 * print) << 24 | 0xFFFFFF; float h = 0.37f;
                m.node(cx - sx * h, cy - h, cz - sz * h, 33 / 256f, 119 / 256f, c); m.node(cx + sx * h, cy - h, cz + sz * h, 55 / 256f, 119 / 256f, c); m.node(cx - sx * h, cy + h, cz - sz * h, 33 / 256f, 97 / 256f, c); m.node(cx + sx * h, cy + h, cz + sz * h, 55 / 256f, 97 / 256f, c); m.net(KIT, false, 2);
            }
        }
        m.hold(-1);
    }

    // ================================================================== Bamboo Waits
    private static final Props.Model[] STUMP = {RoninModels.CANE_LO0, RoninModels.CANE_LO1}, TOP = {RoninModels.CANE_HI0, RoninModels.CANE_HI1};

    /** Shoots break the ground one behind the other; a lane of tall bamboo stands there; one flat cut from below; nothing; then the tops slide off at one slant, one after the other, and turn to ink. */
    private static void bambooWaits(MagicMesh m, float t) {
        int n = m.some(15, 10); float slant = 0.6f, yaw = 0.85f, lx = -cos(yaw), lz = sin(yaw);
        for (int i = 0; i < n; i++) {
            float u = (i + 0.5f) / n, z = 1.9f + 16.2f * u, x = (i % 3 - 1) * 0.95f + 0.45f * sin(i * 2.3f), born = 1.2f + 8 * u, shoot = ease((t - born) / 2.5f), grown = ease((t - born - 3.2f) / 5); if (shoot <= 0) continue;
            float size = 0.96f + 0.22f * rnd(i, 4), low = (0.95f + 0.1f * (i % 2)) * size, stay = clamp((t - 39 - 2.5f * u) / 4.5f);
            if (grown <= 0.2f) { turn(i * 1.3f, 0.08f * sin(i), 0); put(m, RoninModels.SHOOT, x, -1.3f * (1 - shoot), z, 1.15f + 0.3f * rnd(i, 5)); }
            if (grown > 0) {
                float y = -5.7f * size * (1 - grown), rustle = 0.035f * sin(t * 0.75f + i * 1.7f) * span(t, 10, 13, 16, 19) + 0.012f * sin(t * 0.2f + i);
                turn(yaw, 0, 0); put(m, STUMP[i % 2], x, y, z, size, -99, 99, 0, 0, stay);
                float s = Math.max(0, t - 25 - 0.42f * i), d = 0.045f * s * s, tip = Math.max(0, d - 0.22f), ink = clamp((s - 6.5f) / 6); if (ink >= 1) continue;
                float fall = Math.min(1.5f, tip * 0.95f), drop = Math.min(low - 0.12f, slant * Math.min(d, 0.3f) + 1.0f * tip); d = Math.min(d, 1.7f);
                turn(yaw, 0, 0); float roll = fall + (s <= 0 ? rustle : 0); turn(yaw, 0, roll);
                put(m, TOP[i % 2], x + lx * d, y + low - drop, z + lz * d, size, -99, 99, 0.55f * smooth(ink * 1.6f), 0xFF3A1030, clamp(ink * 1.15f - 0.05f));
            }
        }
        // the cut: one low flat stroke through the whole grove
        float cut = span(t, 18.4f, 19.2f, 20.5f, 25), far = clamp((t - 18.4f) / 1.1f);
        if (cut > 0) for (int j = 0; j < 2; j++) {
            for (int i = 0; i <= 9; i++) { float v = i / 9f * far; m.point(0.2f + 0.5f * sin(v * 3.1f), 0.98f + 0.18f * v, 0.9f + 17.6f * v, (j == 0 ? 0.20f : 0.10f) * cut * (0.25f + 1.6f * v * (float) Math.sqrt(clamp(1.02f - v))), j == 0 ? BLOOD : 0xFFFFF6E6); }
            m.ribbon(SOFT, false, 0, 0.5f);
        }
    }

    // ================================================================== Lilies at the Roadside
    /** The tip of the sword draws a furrow round them; out of its dark grow bare stalks, outward in uneven rows; all at once their tops burst open; the threads curl in and turn black. */
    private static void lilies(MagicMesh m, float t) {
        // the furrow, as far as the tip has come, with the clods it throws up
        float drawn = 0.93f * smooth((t - 4) / 9.5f), fade = 1 - smooth((t - 38) / 10);
        if (drawn > 0.01f && fade > 0) {
            int n = 26;
            for (int i = 0; i <= n; i++) {
                float u = i / (float) n * drawn, a = 0.95f - TAU * u, r = 1.95f + 0.10f * sin(u * 17), w = 0.24f * Math.min(1, 8 * Math.min(u, drawn - u) + 0.15f) * fade, h = 0.13f * w / 0.24f * (0.7f + 0.3f * sin(i * 2.9f));
                for (int k = 0; k < 5; k++) { float o = (k - 2) * w * 0.9f; m.node(-sin(a) * (r + o), k == 2 ? 0.035f : k == 1 || k == 3 ? 0.03f + h : 0.02f, cos(a) * (r + o), (178 + 12 * frac(i * 0.37f)) / 256f, (18 + 28 * k / 4f) / 256f, k == 2 ? 0xFF7A1420 : k == 1 || k == 3 ? 0xFFFFFFFF : 0xFFB0A0A0); }
            }
            m.net(KIT, false, 5);
        }
        int n = m.some(15, 10);
        for (int i = 0; i < n; i++) {
            float ring = i < n * 0.32f ? 0 : i < n * 0.66f ? 1 : 2, a = i * 2.39996f + 0.4f, r = 2.2f + 1.65f * ring + 0.55f * (rnd(i, 3) - 0.5f), x = cos(a) * r, z = sin(a) * r, born = 6.5f + 1.6f * ring + 1.5f * rnd(i, 7), g = ease((t - born) / 6); if (g <= 0) continue;
            float tall = (1.55f + 0.85f * rnd(i, 5)) * g, open = clamp((t - 14 - 0.5f * rnd(i, 9)) / 1.6f), curl = smooth((t - 33 - 3 * rnd(i, 2)) / 8), gone = clamp((t - 42 - 2 * rnd(i, 4)) / 5.5f); if (gone >= 1) continue;
            float sway = 0.10f * sin(t * 0.17f + i) + 0.16f * (open > 0 ? (float) Math.exp(-(t - 14.5f) * 0.25f) : 0), black = 0.85f * curl;
            turn(a, sway, 0.05f * sin(t * 0.13f + i * 2)); 
            float hx = x + ux * tall, hy = uy * tall, hz = z + uz * tall, size = 1.55f + 0.35f * rnd(i, 8);
            // the stalk is stretched to its height: four thin faces
            for (int k = 0; k < 3; k++) { float v = k / 2f, w = 0.055f - 0.015f * v; for (int j = 0; j <= 3; j++) { float b = TAU * j / 3; m.node(x + (hx - x) * v + cos(b) * w, hy * v, z + (hz - z) * v + sin(b) * w, (89 + 6 * j / 3f) / 256f, (78 - 28 * v) / 256f, blend(0xFFFFFFFF, 0xFF302028, black) & 0xFFFFFF | (int) (250 * (1 - gone)) << 24); } }
            m.net(KIT, false, 4);
            if (open <= 0) { put(m, RoninModels.LILY_BUD, hx, hy - 0.05f, hz, size * 0.8f * g); continue; }
            float burst = ease(open) * (1 + 0.28f * sin(Math.min(3.1416f, open * 3.1416f)));
            put(m, RoninModels.LILY, hx, hy, hz, size * burst * (1 - 0.42f * curl), -99, 99, curl > 0 ? black : 0.22f * open, curl > 0 ? 0xFF1C0A12 : 0xFFFF4038, gone);
            float dust = clamp((t - 15 - rnd(i, 6) * 3) / 17);                    // red dust drifts up from the open flowers
            if (dust > 0 && dust < 1 && i % 2 == 0) for (int j = 0; j < 2; j++) m.sprite(SPARK, false, hx + 0.6f * sin(i + j * 2.6f + dust * 2), hy + 0.6f + 2.0f * dust + 0.4f * j, hz + 0.6f * cos(i * 1.7f + j * 2 + dust * 2), 0.13f * (1 - dust), i + t * 0.05f, alpha(j == 0 ? RED : 0xFFFFC060, 1 - dust * 0.6f));
        }
    }

    // <tables>: kit/tables.py writes these
    private static final float[] HALF_A_MOON_SWORD = {.03f, .98f, .35f, .79f, -.42f, -.45f, -.35f, -.91f, .23f, -.07f, 1.03f, .46f, .97f, -.22f, -.07f, -.06f, -.54f, .84f, -.22f, 1.12f, .53f, .91f, .06f, .40f, -.40f, -.03f, .92f, -.74f, 1.32f, .32f, -.85f, .34f, .40f, -.47f, -.16f, -.87f, -.74f, 1.32f, .32f, -.86f, .33f, .39f, -.45f, -.17f, -.87f, -.74f, 1.32f, .32f, -.88f, .31f, .36f, -.43f, -.18f, -.89f, -.74f, 1.32f, .32f, -.90f, .29f, .33f, -.40f, -.19f, -.90f, -.74f, 1.32f, .32f, -.90f, .28f, .32f, -.38f, -.19f, -.90f, -.62f, 1.29f, .45f, -.99f, -.13f, -.07f, .12f, -.40f, -.91f, -.29f, 1.14f, .54f, -.23f, -.71f, -.67f, -.53f, -.49f, .70f, -.02f, 1.06f, .40f, .68f, -.51f, -.53f, -.45f, -.86f, .24f, .03f, 1.06f, .36f, .79f, -.42f, -.45f, -.35f, -.91f, .23f};
    private static final float[] HALF_A_MOON_HILT = {.50f, .88f, .44f, -.34f, .27f, .90f, -.17f, .96f, -.35f, .50f, .88f, .44f, -.34f, .27f, .90f, -.17f, .96f, -.35f, .51f, .88f, .44f, -.34f, .27f, .90f, -.18f, .96f, -.35f, .52f, .88f, .45f, -.35f, .28f, .90f, -.20f, .95f, -.37f, .54f, .87f, .46f, -.35f, .29f, .89f, -.23f, .93f, -.39f, .55f, .87f, .47f, -.36f, .30f, .89f, -.26f, .92f, -.41f, .56f, .87f, .47f, -.36f, .31f, .88f, -.29f, .90f, -.43f, .57f, .87f, .48f, -.36f, .31f, .88f, -.31f, .89f, -.44f, .51f, .78f, .48f, -.34f, .34f, .88f, -.19f, .93f, -.43f, .44f, .70f, .48f, -.31f, .36f, .88f, -.06f, .95f, -.41f, .16f, .52f, .47f, -.19f, .44f, .88f, .34f, .91f, -.38f, .16f, .52f, .47f, -.19f, .44f, .88f, .34f, .91f, -.38f, .16f, .52f, .47f, -.19f, .44f, .88f, .34f, .91f, -.38f, .16f, .52f, .47f, -.19f, .44f, .88f, .34f, .91f, -.38f, .16f, .52f, .47f, -.19f, .44f, .88f, .34f, .91f, -.38f, .24f, .56f, .47f, -.23f, .41f, .88f, .24f, .94f, -.37f, .38f, .67f, .45f, -.29f, .34f, .89f, .03f, .97f, -.36f, .49f, .78f, .44f, -.33f, .28f, .90f, -.15f, .97f, -.35f, .50f, .81f, .44f, -.34f, .27f, .90f, -.17f, .96f, -.35f, .50f, .83f, .44f, -.34f, .27f, .90f, -.17f, .96f, -.35f, .50f, .84f, .44f, -.34f, .27f, .90f, -.17f, .96f, -.35f, .50f, .84f, .44f, -.34f, .27f, .90f, -.17f, .96f, -.35f, .50f, .85f, .44f, -.34f, .27f, .90f, -.17f, .96f, -.35f, .50f, .86f, .44f, -.34f, .27f, .90f, -.17f, .96f, -.35f, .50f, .87f, .44f, -.34f, .27f, .90f, -.17f, .96f, -.35f, .50f, .88f, .44f, -.34f, .27f, .90f, -.17f, .96f, -.35f, .50f, .88f, .44f, -.34f, .27f, .90f, -.17f, .96f, -.35f, .50f, .88f, .44f, -.34f, .27f, .90f, -.17f, .96f, -.35f, .50f, .88f, .44f, -.34f, .27f, .90f, -.17f, .96f, -.35f, .50f, .88f, .44f, -.34f, .27f, .90f, -.17f, .96f, -.35f};
    private static final float[] ONE_BREATH_ONE_CUT_SWORD = {.03f, .70f, .35f, .79f, -.42f, -.45f, -.35f, -.91f, .23f, -.04f, .79f, .44f, .97f, -.25f, -.04f, -.24f, -.95f, .20f, -.14f, .89f, .51f, .92f, -.09f, .38f, -.21f, -.94f, .28f, -.51f, 1.10f, .52f, -.10f, .04f, .99f, -.98f, -.15f, -.09f, -.52f, 1.10f, .51f, -.10f, .04f, .99f, -.98f, -.15f, -.09f, -.55f, 1.09f, .50f, -.10f, .04f, .99f, -.98f, -.15f, -.09f, -.56f, 1.09f, .49f, -.10f, .04f, .99f, -.98f, -.15f, -.09f, -.35f, .97f, .53f, .53f, -.29f, .80f, -.76f, -.57f, .30f, -.03f, .85f, .41f, .86f, -.45f, -.24f, -.42f, -.89f, .20f, .03f, .82f, .36f, .79f, -.42f, -.45f, -.35f, -.91f, .23f};
    private static final float[] ONE_BREATH_ONE_CUT_HILT = {.50f, .88f, .44f, -.34f, .27f, .90f, -.17f, .96f, -.35f, .50f, .86f, .44f, -.34f, .27f, .90f, -.17f, .96f, -.35f, .50f, .81f, .44f, -.34f, .28f, .90f, -.17f, .96f, -.36f, .49f, .73f, .45f, -.34f, .30f, .89f, -.16f, .96f, -.37f, .49f, .65f, .46f, -.34f, .31f, .89f, -.15f, .95f, -.39f, .49f, .57f, .47f, -.33f, .33f, .88f, -.15f, .95f, -.40f, .48f, .52f, .47f, -.33f, .34f, .88f, -.14f, .94f, -.41f, .48f, .50f, .47f, -.33f, .34f, .88f, -.14f, .94f, -.42f, .48f, .50f, .47f, -.33f, .34f, .88f, -.14f, .94f, -.41f, .48f, .50f, .47f, -.33f, .34f, .88f, -.14f, .94f, -.41f, .48f, .50f, .47f, -.33f, .33f, .88f, -.14f, .94f, -.41f, .48f, .50f, .47f, -.33f, .33f, .88f, -.14f, .95f, -.40f, .48f, .50f, .47f, -.33f, .32f, .89f, -.14f, .95f, -.40f, .48f, .49f, .46f, -.33f, .32f, .89f, -.14f, .95f, -.39f, .48f, .49f, .46f, -.33f, .31f, .89f, -.14f, .95f, -.38f, .48f, .49f, .45f, -.33f, .31f, .89f, -.14f, .96f, -.38f, .48f, .49f, .45f, -.33f, .30f, .89f, -.14f, .96f, -.37f, .48f, .49f, .45f, -.33f, .29f, .90f, -.14f, .96f, -.36f, .48f, .49f, .44f, -.33f, .29f, .90f, -.14f, .97f, -.36f, .48f, .49f, .44f, -.33f, .28f, .90f, -.14f, .97f, -.35f, .48f, .49f, .44f, -.33f, .27f, .90f, -.14f, .97f, -.34f, .48f, .49f, .43f, -.33f, .27f, .90f, -.14f, .97f, -.34f, .48f, .49f, .43f, -.33f, .27f, .90f, -.14f, .97f, -.33f, .48f, .49f, .43f, -.33f, .26f, .91f, -.14f, .97f, -.33f, .48f, .49f, .43f, -.33f, .26f, .91f, -.14f, .97f, -.33f, .48f, .49f, .43f, -.33f, .27f, .90f, -.14f, .97f, -.33f, .49f, .49f, .44f, -.33f, .27f, .90f, -.15f, .97f, -.34f, .49f, .50f, .44f, -.34f, .28f, .90f, -.16f, .96f, -.36f, .50f, .51f, .45f, -.34f, .29f, .89f, -.17f, .95f, -.37f, .51f, .52f, .46f, -.34f, .31f, .89f, -.18f, .94f, -.39f, .51f, .53f, .47f, -.34f, .32f, .88f, -.19f, .93f, -.41f, .52f, .54f, .48f, -.35f, .33f, .88f, -.21f, .92f, -.43f, .53f, .55f, .48f, -.35f, .34f, .87f, -.22f, .91f, -.45f, .53f, .55f, .49f, -.35f, .35f, .87f, -.23f, .90f, -.46f, .54f, .56f, .49f, -.35f, .36f, .86f, -.24f, .90f, -.47f, .54f, .56f, .50f, -.35f, .37f, .86f, -.24f, .89f, -.47f, .52f, .54f, .46f, -.35f, .31f, .89f, -.20f, .94f, -.40f, .48f, .52f, .44f, -.33f, .29f, .90f, -.14f, .96f, -.36f, .29f, .53f, .51f, -.25f, .46f, .85f, .17f, .92f, -.45f, .29f, .53f, .51f, -.25f, .46f, .85f, .17f, .92f, -.45f, .29f, .53f, .51f, -.25f, .46f, .85f, .17f, .92f, -.45f, .29f, .53f, .51f, -.25f, .46f, .85f, .17f, .92f, -.45f, .37f, .54f, .48f, -.29f, .40f, .87f, .05f, .95f, -.41f, .48f, .57f, .44f, -.33f, .29f, .90f, -.14f, .96f, -.36f, .50f, .58f, .45f, -.34f, .29f, .90f, -.16f, .96f, -.37f, .48f, .56f, .47f, -.33f, .34f, .88f, -.14f, .94f, -.42f, .48f, .56f, .47f, -.33f, .34f, .88f, -.14f, .94f, -.42f, .48f, .56f, .47f, -.33f, .34f, .88f, -.14f, .94f, -.42f, .48f, .56f, .47f, -.33f, .34f, .88f, -.14f, .94f, -.42f, .48f, .56f, .47f, -.33f, .34f, .88f, -.14f, .94f, -.42f, .48f, .56f, .47f, -.33f, .34f, .88f, -.14f, .94f, -.42f, .48f, .56f, .47f, -.33f, .34f, .88f, -.14f, .94f, -.42f, .48f, .56f, .47f, -.33f, .34f, .88f, -.14f, .94f, -.42f, .48f, .56f, .47f, -.33f, .34f, .88f, -.14f, .94f, -.42f, .48f, .56f, .47f, -.33f, .34f, .88f, -.14f, .94f, -.42f, .48f, .56f, .47f, -.33f, .34f, .88f, -.14f, .94f, -.42f, .48f, .56f, .47f, -.33f, .34f, .88f, -.14f, .94f, -.42f, .48f, .57f, .47f, -.33f, .34f, .88f, -.14f, .94f, -.41f, .49f, .59f, .47f, -.33f, .33f, .88f, -.14f, .94f, -.41f, .49f, .63f, .47f, -.33f, .33f, .88f, -.15f, .95f, -.40f, .49f, .67f, .46f, -.34f, .32f, .89f, -.15f, .95f, -.39f, .49f, .72f, .46f, -.34f, .30f, .89f, -.16f, .95f, -.38f, .50f, .77f, .45f, -.34f, .29f, .89f, -.16f, .96f, -.37f, .50f, .81f, .45f, -.34f, .28f, .90f, -.17f, .96f, -.36f, .50f, .85f, .44f, -.34f, .27f, .90f, -.17f, .96f, -.36f, .50f, .87f, .44f, -.34f, .27f, .90f, -.17f, .96f, -.35f, .50f, .88f, .44f, -.34f, .27f, .90f, -.17f, .96f, -.35f, .50f, .88f, .44f, -.34f, .27f, .90f, -.17f, .96f, -.35f, .50f, .88f, .44f, -.34f, .27f, .90f, -.17f, .96f, -.35f, .50f, .88f, .44f, -.34f, .27f, .90f, -.17f, .96f, -.35f, .50f, .88f, .44f, -.34f, .27f, .90f, -.17f, .96f, -.35f, .50f, .88f, .44f, -.34f, .27f, .90f, -.17f, .96f, -.35f, .50f, .88f, .44f, -.34f, .27f, .90f, -.17f, .96f, -.35f, .50f, .88f, .44f, -.34f, .27f, .90f, -.17f, .96f, -.35f};
    private static final float[] THE_SHADOW_DRAWS_TOO_HILT = {.50f, .88f, .44f, -.34f, .27f, .90f, -.17f, .96f, -.35f, .50f, .88f, .44f, -.34f, .27f, .90f, -.17f, .96f, -.35f, .50f, .88f, .44f, -.34f, .27f, .90f, -.17f, .96f, -.35f, .50f, .88f, .44f, -.34f, .27f, .90f, -.17f, .96f, -.35f, .50f, .88f, .44f, -.34f, .27f, .90f, -.17f, .96f, -.35f, .50f, .88f, .44f, -.34f, .27f, .90f, -.17f, .96f, -.35f, .50f, .88f, .44f, -.34f, .27f, .90f, -.17f, .96f, -.35f, .50f, .88f, .44f, -.34f, .27f, .90f, -.17f, .96f, -.35f, .50f, .88f, .44f, -.34f, .27f, .90f, -.17f, .96f, -.35f, .50f, .88f, .44f, -.34f, .27f, .90f, -.17f, .96f, -.35f, .50f, .88f, .44f, -.34f, .27f, .90f, -.17f, .96f, -.35f, .50f, .88f, .44f, -.34f, .27f, .90f, -.17f, .96f, -.35f, .50f, .88f, .44f, -.34f, .27f, .90f, -.17f, .96f, -.35f, .50f, .87f, .44f, -.34f, .28f, .90f, -.17f, .96f, -.36f, .50f, .86f, .45f, -.34f, .29f, .89f, -.17f, .95f, -.37f, .50f, .85f, .45f, -.34f, .30f, .89f, -.17f, .95f, -.38f, .50f, .84f, .46f, -.34f, .31f, .89f, -.17f, .95f, -.39f, .50f, .83f, .46f, -.34f, .32f, .89f, -.17f, .94f, -.40f, .50f, .82f, .47f, -.34f, .32f, .88f, -.17f, .94f, -.41f, .50f, .82f, .47f, -.34f, .33f, .88f, -.17f, .94f, -.41f, .50f, .81f, .47f, -.34f, .33f, .88f, -.17f, .94f, -.41f, .50f, .81f, .47f, -.34f, .33f, .88f, -.17f, .94f, -.41f, .50f, .81f, .47f, -.34f, .33f, .88f, -.17f, .94f, -.41f, .50f, .87f, .45f, -.34f, .28f, .90f, -.17f, .96f, -.37f};
    private static final float[] THOUSAND_GATES_HILT = {.50f, .88f, .44f, -.34f, .27f, .90f, -.17f, .96f, -.35f, .50f, .88f, .44f, -.34f, .27f, .90f, -.17f, .96f, -.35f, .50f, .88f, .44f, -.34f, .27f, .90f, -.17f, .96f, -.35f, .50f, .88f, .44f, -.34f, .27f, .90f, -.17f, .96f, -.35f, .50f, .88f, .44f, -.34f, .27f, .90f, -.17f, .96f, -.35f, .50f, .88f, .44f, -.34f, .27f, .90f, -.17f, .96f, -.35f, .50f, .88f, .44f, -.34f, .27f, .90f, -.17f, .96f, -.35f, .50f, .88f, .44f, -.34f, .27f, .90f, -.17f, .96f, -.35f, .50f, .88f, .44f, -.34f, .27f, .90f, -.17f, .96f, -.35f, .52f, .86f, .46f, -.35f, .30f, .89f, -.21f, .94f, -.40f};
    // </tables>
}
