package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Attacks of winterfang (docs/owner/art/follower_rework/new_effects_4.md, section winter). The things are Blender models ({@link WinterModels}); the powder in the air and her sigil are her own drawings (magic_sign_winter). Render thread only. */
final class WinterMoves {
    private WinterMoves() {}
    static final java.util.Set<String> MOVES = java.util.Set.of("winter_eternal_frost", "winter_winters_judgement", "winter_fang_rend", "winter_howl_of_the_white", "winter_glacier_fang_slash", "winter_frost_barrage", "winter_blizzard_circle", "winter_pounce_rend", "winter_ice_prison", "winter_pack_call");
    static boolean draw(String move, MagicMesh m, float t) {
        switch (move) {
            case "winter_eternal_frost" -> eternal(m, t);
            case "winter_winters_judgement" -> judgement(m, t);
            case "winter_fang_rend" -> rend(m, t);
            case "winter_howl_of_the_white" -> howl(m, t);
            case "winter_glacier_fang_slash" -> slash(m, t);
            case "winter_frost_barrage" -> barrage(m, t);
            case "winter_blizzard_circle" -> blizzard(m, t);
            case "winter_pounce_rend" -> pounce(m, t);
            case "winter_ice_prison" -> prison(m, t);
            case "winter_pack_call" -> call(m, t);
            default -> { return false; }
        }
        return true;
    }
    private static final float TAU = 6.2832f, PI = 3.1416f;
    /** Snow in the light, its body, its blue foot; the light in the ice and the dark of its depth. */
    private static final int WHITE = 0xFFFFFFFF, SNOW = 0xFFD9ECFA, FOOT = 0xFF5C8FC6, LIGHT = 0xFF8FE6FF, DEPTH = 0xFF145A9C, SKY = 0xFFA8E6FF, DRIFT = 0xFFF0F8FF;
    private static final Props.Model[] LUMPS = {WinterModels.LUMP0, WinterModels.LUMP1, WinterModels.LUMP2}, BLADES = {WinterModels.BLADE0, WinterModels.BLADE1}, SLABS = {WinterModels.SLAB0, WinterModels.SLAB1, WinterModels.SLAB2};

    // ------------------------------------------------------------------ how a thing stands
    private static float ux, uy, uz, sx, sy, sz;
    /** Turned round the upright axis, then tipped to its own front, then to its own side (radians). */
    private static void turn(float yaw, float pitch, float roll) {
        float cy = cos(yaw), y = sin(yaw), cp = cos(pitch), p = sin(pitch), cr = cos(roll), r = sin(roll), vx = y * p, vz = cy * p;
        ux = vx * cr + cy * r; uy = cp * cr; uz = vz * cr - y * r; sx = cy * cr - vx * r; sy = -cp * r; sz = -y * cr - vz * r;
    }
    /** How bright the ice is by itself: 0 as it is lit, 1 only its own colour. */
    private static float shine;
    private static int lit = SKY;
    private static void put(MagicMesh m, Props.Model d, float x, float y, float z, float scale) { put(m, d, x, y, z, scale, -99, 99, 0); }
    private static void put(MagicMesh m, Props.Model d, float x, float y, float z, float scale, float from, float to, float gone) { if (scale > 0.01f) Props.thing(m, KIT_WINTER, d, x, y, z, ux, uy, uz, sx, sy, sz, scale, from, to, 1, shine, lit, gone); }
    /** For things of snow: less grey in the shade. */
    private static void snowy(MagicMesh m, Props.Model d, float x, float y, float z, float scale, float from, float gone) { shine = 0.42f; lit = DRIFT; put(m, d, x, y, z, scale, from, 99, gone); shine = 0; lit = SKY; }
    /** Up with a small swing past the place, then still. */
    private static float jump(float x) { x = clamp(x); return 1 - (1 - x) * (1 - x) * (1 - 2.4f * x); }
    /** A fall: slow, then fast. */
    private static float fall(float x) { x = clamp(x); return x * x; }

    // ------------------------------------------------------------------ her snow
    private static final float[] see = new float[10];
    /** One of the four corner pictures of the sign sheet, facing you: 0 powder, 1 a heavy lump, 2 a torn gust, 3 flakes. {@code top} its colour above, {@code low} below. */
    private static void bit(MagicMesh m, int cell, float x, float y, float z, float r, float turn, int top, int low) {
        if (r < 0.03f || (top >>> 24) + (low >>> 24) < 8) return;
        m.facing(x, y, z, see); float near = clamp((see[9] / r - 1.2f) / 2); if (near <= 0) return; if (near < 1) { top = alpha(top, near); low = alpha(low, near); }
        float c = cos(turn) * r, s = sin(turn) * r, u = cell % 2 == 0 ? 19 : 237, v = cell < 2 ? 19 : 237;
        for (int k = 0; k < 4; k++) { float a = k % 2 == 0 ? -1 : 1, b = k < 2 ? -1 : 1, p = a * c - b * s, q = a * s + b * c; m.node(x + see[3] * p + see[6] * q, y + see[7] * q, z + see[5] * p + see[8] * q, (u + 17 * a) / 256, (v - 17 * b) / 256, blend(low, top, 0.5f + 0.5f * q / r)); }
        m.net(SIGN_WINTER, false, 2);
    }
    /** Driving snow: a long torn streak of powder, its blue underside below it; {@code lean} how it slants. */
    private static void gust(MagicMesh m, float x, float y, float z, float r, float lean, float on) {
        if (on <= 0.03f) return; m.facing(x, y, z, see);
        for (int pass = 0; pass < 2; pass++) {
            float a1 = cos(lean), a2 = sin(lean), w = r * (pass == 0 ? 2.7f : 2.4f), h = r * (pass == 0 ? 0.72f : 0.50f), dy = pass == 0 ? -0.12f * r : 0.05f * r;
            for (int k = 0; k < 4; k++) { float a = k % 2 == 0 ? -1 : 1, b = k < 2 ? -1 : 1, p = a * a1 * w - b * a2 * h, q = a * a2 * w + b * a1 * h + dy; m.node(x + see[3] * p + see[6] * q, y + see[7] * q, z + see[5] * p + see[8] * q, 0.5f + 0.5f * a, 0.5f - 0.5f * b, alpha(pass == 0 ? 0xFF5C9AD4 : b < 0 ? 0xFFD3E8F8 : WHITE, (pass == 0 ? 0.75f : 0.95f) * on)); }
            m.net(SMOKE, false, 2);
        }
    }
    /** A soft heavy ball of snow dust: its blue shadow, the white body over it. */
    private static void puff(MagicMesh m, int k, float t, float x, float y, float z, float r, float on) {
        if (on <= 0.03f) return;
        float g = (k % 2 == 0 ? 1 : -1) * t * 0.02f + rnd(k, 73) * 6; y = Math.max(y, 0.8f * r);
        bit(m, k & 1, x, y - 0.10f * r, z, r * 1.12f, g, alpha(0xFF7DB0E0, 0.9f * on * on), alpha(0xFF3F78B8, 0.95f * on * on)); bit(m, k + 1 & 1, x, y + 0.12f * r, z, r * 0.92f, -g, alpha(0xFFF4FAFF, 0.92f * on), alpha(0xFFA9CDEC, 0.6f * on));
    }
    /** Pieces thrown up from a place that fall and lie: broken ice and lumps of snow. */
    private static void fling(MagicMesh m, int salt, float x, float y, float z, float wide, float far, float up, float size, int many, float e) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0; i < many; i++) {
            float a = i * 2.4f + salt, q = 0.35f + 0.65f * rnd(i, salt), d = wide * (0.4f + 0.6f * rnd(i, salt + 5)) + far * q * ease(e * 1.25f), g = Math.min(1, e * 1.4f), h = y * (1 - g * g) + up * (0.4f + 0.6f * rnd(i, salt + 1)) * 4 * g * (1 - g), s = size * (0.55f + 0.7f * rnd(i, salt + 2)) * clamp((1 - e) * 4) * clamp(e * 12);
            turn(a + 3 * g, 7 * g * (rnd(i, salt + 3) - 0.3f), i); put(m, LUMPS[i % 3], x + cos(a) * d, Math.max(0.15f * s, h), z + sin(a) * d, s);
        }
    }
    /** Cold light with a body of its own colour. */
    private static void glow(MagicMesh m, float x, float y, float z, float r, float on) { if (on <= 0.02f) return; m.sprite(SOFT, false, x, y, z, r, 0, alpha(0xFF35B6F2, 0.65f * on)); m.sprite(SOFT, true, x, y, z, r * 0.6f, 0, alpha(LIGHT, 0.6f * on)); }

    // ------------------------------------------------------------------ Eternal Frost
    /** Her sigil once more without light, in one deep colour, flat on the ground: only the round part of the picture. */
    private static void under(MagicMesh m, float r, float spin, int c) {
        for (int j = 0; j < 2; j++) for (int i = 0; i <= 20; i++) { float a = TAU * i / 20, q = j == 0 ? 0.001f : 1.005f; m.node(cos(a + spin) * q * r, 0.05f, sin(a + spin) * q * r, 0.5f + 0.5f * cos(a) * q, 0.5f + 0.5f * sin(a) * q, c); }
        m.net(SIGN_WINTER, false, 21);
    }
    /** Her sigil draws itself in frost flowers, flakes stop in the air. A snow crystal as big as a house grows at her feet, lying slanted, rises and stands behind her like a wheel of glass. It clicks on by one arm: the cold runs out over the field, grass turns to ice, a wall of rime stands where it stopped. With one deep tone the wheel falls into its six arms. */
    private static void eternal(MagicMesh m, float t) {
        if (t <= 0 || t >= 92) return;
        float e = t - 34, out = 1 - smooth((t - 78) / 13);
        // the sigil: a dark blue one below, so that it stands out on the grass, the light over it
        float drawn = clamp(t / 19), broken = clamp((t - 36) / 14);
        if (broken < 1) { under(m, 5.0f * (1 + 0.2f * broken), 0.012f * t, alpha(0xFF0F5CA8, 0.95f * smooth(t / 14) * (1 - broken))); m.sigil(SIGN_WINTER, 0, 0.09f, 0, 0, 1, 0, 5.0f, 0.012f * t, 0.10f, drawn, broken, 0xFFD8F6FF, 0xFF9CE8FF); }
        // time stands still: the flakes that were falling hang where they are, until the cold takes them along
        for (int i = 0; i < 16; i++) {
            float a = i * 2.4f, r = 2.2f + 4.6f * rnd(i, 1), y = 0.8f + 5.2f * rnd(i, 2) + 2.4f * (1 - ease(t / 13)), go = ease(e / 12); r += 7 * go; if (e > 13) break;
            bit(m, 3, sin(a) * r, y * (1 - 0.6f * go), cos(a) * r, 0.75f + 0.4f * rnd(i, 3), a, alpha(WHITE, clamp(t / 5) * (1 - go * go)), alpha(0xFF6FB2E6, clamp(t / 5) * (1 - go * go)));
        }
        // the crystal
        float born = smooth((t - 9) / 14), rise = smooth((t - 21) / 10.5f), end = clamp((t - 71) / 17), big = 0.55f * born + 0.62f * rise, x = 0.5f * rise, y = 0.55f * born + (5.75f - 0.55f) * rise + 0.10f * sin(t * 0.13f) * rise, z = -2.9f * rise;
        if (born > 0 && end < 1) {
            float yaw = 0.35f + 0.52f * rise, pitch = 1.28f * (1 - rise) - 0.10f * rise, click = TAU / 6 * jump((t - 32.4f) / 3.2f), spin = 0.9f * (1 - rise) + click + 0.004f * t, ring = 1 + 0.05f * sin(t * 2.4f) * span(t, 70, 71, 72, 75); shine = 0.38f + 0.4f * span(t, 32.5f, 34, 35, 41) + 0.4f * span(t, 69.5f, 71, 71.5f, 76);
            float zx = 0, zy = 0, zz = 0;
            for (int i = 0; i < 6; i++) {
                float grown = jump((t - 9.5f - 1.5f * i) / 10), q = clamp(end * 1.35f - 0.06f * i), f = fall(q), a = spin + TAU * i / 6;
                turn(yaw, pitch, a); if (i == 0) { zx = sy * uz - sz * uy; zy = sz * ux - sx * uz; zz = sx * uy - sy * ux; }
                float ax = ux, ay = uy, az = uz, off = 1.1f * q; if (q > 0) turn(yaw + 0.5f * f * (i % 2 == 0 ? 1 : -1), pitch + 1.15f * f * (i % 3 - 1), a + 0.7f * f * (sin(a) > 0 ? 1 : -1));
                put(m, WinterModels.ARM, x + ax * off + zx * f * (i % 2 - 0.5f) * 2, Math.max(0.3f, y + ay * off - (y + 0.4f * ay * 5) * f), z + az * off + zz * f * (i % 2 - 0.5f) * 2, big * grown * ring, -99, 99, clamp((q - 0.55f) / 0.45f));
            }
            turn(yaw, pitch, spin * 0.5f); put(m, WinterModels.HUB, x, Math.max(0.4f, y - (y - 0.4f) * fall(end)), z, big * 1.05f * ring, -99, 99, clamp((end - 0.6f) / 0.4f)); shine = 0;
            glow(m, x, y, z, 5.2f * big, 0.5f * born + 0.5f * span(t, 32.5f, 34, 36, 44) - end);
        }
        for (int i = 0; i < 9; i++) { float a = TAU * i / 9, on = span(t, 9 + i * 0.4f, 13, 24, 33); puff(m, i, t, sin(a) * 2.1f, 0.35f, cos(a) * 2.1f, 0.65f, on * 0.8f); }
        if (e > -1.8f) {
            // the field turns white, the grass on it to ice
            float reach = 12.2f * ease((e + 1.8f) / 10), melt = smooth((t - 74) / 15);
            if (melt < 1) for (int k = 0; k < 2; k++) m.sign(SMOKE, false, 0, 0.03f + 0.02f * k, 0, 0, 1, 0, reach * (1.25f - 0.35f * k), k * 1.1f + 0.3f, alpha(k == 0 ? 0xFF7FB8E6 : 0xFFDDF0FC, 0.92f * (1 - melt)));
            int n = m.some(30, 16);
            for (int i = 0; i < n; i++) { float a = i * 2.39996f, r = 1.9f + 9.4f * (float) Math.sqrt((i + 0.5f) / 30), up = jump((reach - r) / 1.6f) * (1 - smooth((t - 76 - 8 * rnd(i, 9)) / 6)); if (up <= 0) continue; turn(a * 3, 0, 0.05f * sin(t * 2 + i) * clamp(1 - e / 12)); shine = 0.2f; put(m, BLADES[i % 2], sin(a) * r, 0, cos(a) * r, (0.9f + 0.7f * rnd(i, 4)) * up); }
            // the wall of cold: two rolling rings of powder, a crest of rime left standing where they stopped
            int w = m.some(26, 14); float gone = 1 - smooth((e - 9) / 9);
            for (int i = 0; i < w && gone > 0; i++) { float a = TAU * (i + 0.5f * (i % 2)) / w, r = reach * (0.97f + 0.05f * sin(i * 2.7f)), q = clamp((e + 1.8f) / 1.5f); puff(m, i, t, sin(a) * r, 0.45f + 0.10f * e * (i % 2), cos(a) * r, (0.55f + 0.35f * smooth(reach / 11) + 0.35f * rnd(i, 6)) * q, gone); }
            for (int i = 0; i < 13; i++) { float a = TAU * i / 13 + 0.2f, up = jump((e - 5.5f - 1.5f * rnd(i, 12)) / 5), down = smooth((t - 74 - 6 * rnd(i, 13)) / 8); turn(a, 0.10f, 0); shine = 0.15f; put(m, WinterModels.RIME, sin(a) * 11.4f, -1.4f * down, cos(a) * 11.4f, (1.0f + 0.5f * rnd(i, 14)) * up, -99, 99, down); }
            shine = 0; fling(m, 11, 0, 0.6f, 0, 1.5f, 6, 1.6f, 0.5f, 12, (e + 0.2f) / 17);
        }
        // the end: the glass falls, powder where it hits the ground
        for (int i = 0; i < 12; i++) { float a = i * 2.4f, s = t - 78 - 0.35f * i; puff(m, i, t, x + sin(a) * (1.2f + 0.36f * i), 0.4f + 0.05f * s, z + 0.6f + cos(a) * (1 + 0.25f * i), 0.8f + 0.09f * Math.max(0, s), clamp(s / 2) * (1 - smooth((s - 4) / 6)) * out * 1.3f); }
        fling(m, 23, x, 3.4f, z, 1.8f, 3.4f, 0.8f, 0.55f, 12, (t - 74) / 17);
    }

    // ------------------------------------------------------------------ Winter's Judgement
    private static final Props.Model[] ICE_FRONT = {WinterModels.GLACIER0, WinterModels.GLACIER1, WinterModels.GLACIER2, WinterModels.GLACIER3, WinterModels.GLACIER4};
    /** Both blades go into the ground: it tears open down the lane, plates of frozen soil tip up on both sides, and out of the tear a glacier rises piece after piece, higher and higher, an old longboat and spears still in its flank. It stands as high as a tower, throws its slabs to the left and right, groans, and falls into itself in blue powder. */
    private static void judgement(MagicMesh m, float t) {
        if (t <= 0 || t >= 90) return;
        float e = t - 8.2f;
        for (int i = 0; i < 7; i++) { float a = i * 0.9f, on = span(t, 1 + 0.4f * i, 3.5f, 7, 9); bit(m, 3, (i % 2 == 0 ? 0.55f : -0.55f) + 0.15f * sin(a * 3), 2.3f - 0.05f * i + 0.12f * t, 0.35f * cos(a), 0.55f, a + t * 0.05f, alpha(WHITE, on), alpha(0xFF6FB2E6, on)); }
        if (e <= 0) return;
        float torn = 23.4f * smooth(e / 20), shut = smooth((t - 78) / 10);
        // the tear: dark below, blue light in it
        for (int pass = 0; pass < 2; pass++) { for (int i = 0; i <= 12; i++) { float f = i / 12f, w = (pass == 0 ? 1.0f : 0.55f) * (0.25f + 1.9f * smooth((torn - f * 24) / 7)) * (1 - 0.6f * shut) * (i == 0 || i == 12 ? 0.08f : i == 1 ? 0.6f : 1), z = 0.6f + Math.min(torn, f * 24), q = 0.25f * sin(i * 2.1f); m.node(-w + q, 0.05f + 0.02f * pass, z, 0, f * 4, alpha(pass == 0 ? 0xFF0B2E56 : LIGHT, 1 - shut)); m.node(w + q, 0.05f + 0.02f * pass, z, 1, f * 4, alpha(pass == 0 ? 0xFF0B2E56 : LIGHT, 1 - shut)); } m.net(pass == 0 ? SMOKE : RIBBON, false, 2); }
        for (int i = 0; i < 18; i++) {                                           // the plates it tips up
            float z = 1.7f + 1.28f * i, s = i % 2 == 0 ? 1 : -1, up = jump((torn - z + 1) / 4.5f), down = smooth((t - 72 - 0.4f * i) / 9); if (up <= 0 || down >= 1) continue;
            turn((s > 0 ? 0 : PI) + 0.35f * sin(i * 1.7f), 0.2f * sin(i * 2.3f), 0.6f - (0.75f + 0.3f * rnd(i, 8)) * up); put(m, WinterModels.CLOD, s * (2.5f + 0.35f * rnd(i, 3)), -0.75f + 0.72f * up - 1.2f * down, z, (0.75f + 0.65f * rnd(i, 4)) * (i < 2 ? 0.6f : 1), -99, 99, down);
        }
        for (int i = 0; i < 9; i++) { float a = i * 2.4f, z = 2.4f + 2.45f * i, q = t - 8.4f - 1.75f * i; puff(m, i, t, 0.8f * sin(a), 0.4f + 0.22f * q, z, 0.75f + 0.09f * q, span(q, 0, 1.2f, 3.5f, 8)); fling(m, 71 + i, 0, 0.3f, z, 0.9f, 1.2f, 0.9f, 0.4f, 4, q / 11); }      // where it tears just now
        // the front, piece after piece
        for (int k = 0; k < 5; k++) {
            float born = t - 14.0f - 3.2f * k, up = jump(born / 5.2f), sink = fall((t - 60 - 3.4f * k) / 9); if (up <= 0 || sink >= 1) continue;
            float h = 3.6f + 1.35f * k, groan = 0.05f * sin(t * 2.7f + k) * span(t, 53, 56, 80, 88), z = 2.7f + 4.35f * k; shine = 0.22f; turn(groan * 0.4f, 0.02f * sin(k * 2.0f) - 0.04f * (1 - up), groan);
            put(m, ICE_FRONT[k], groan, -h * 1.12f * (1 - up) - h * 1.05f * sink, z, 1.0f, -99, 99, 0);
            if (k == 1) {                                                       // the longboat: its bow stands out of the flank, turned up to the sky
                turn(1.10f, -0.52f, 0.16f); put(m, WinterModels.BOAT, 1.55f, 2.75f - 5.6f * (1 - up) - 5.6f * sink, z + 1.4f, 1.02f);
            }
            if (k < 3) for (int i = 0; i < 2; i++) { float s = (i + k) % 2 == 0 ? 1 : -1; turn(0.4f * i, 0.35f - 0.5f * i, -0.45f * s); put(m, WinterModels.SPEAR, s * (1.2f + 0.3f * i), h * 0.62f - h * 1.2f * (1 - up) - h * 1.2f * sink, z + 1 + 1.6f * i, 1.15f); }
            shine = 0;
            for (int i = 0; i < 6; i++) { float s = i % 2 == 0 ? 1 : -1; puff(m, i + k, t, s * (2.7f + 0.15f * born), 0.4f + 0.09f * Math.max(0, born) * (i % 3), z + 0.7f + 1.5f * (i / 2), 0.9f + 0.08f * Math.max(0, Math.min(born, 8)), span(born, 0, 1.5f, 5, 12)); }      // snow it shakes off
            fling(m, 31 + k, 0, h, z + 2, 2.2f, 2.6f, 0.9f, 0.55f, 7, (born - 1.5f) / 16);
            for (int i = 0; i < 9; i++) { float a = i * 2.4f, q = t - 61 - 3.4f * k - 0.5f * i; puff(m, i + 2 * k, t, sin(a) * (1.0f + 0.10f * Math.max(0, q) + 0.2f * i), h * 0.5f * (1 - sink) + 0.35f * (i % 3) + 0.4f, z + 2 + cos(a) * 1.9f, 0.9f + 0.10f * Math.max(0, Math.min(q, 9)), clamp(q / 2) * (1 - smooth((q - 6) / 6)) * (1 - smooth((t - 83) / 6))); }
        }
        // it hits the end of the lane: a burst before its foot
        for (int i = 0; i < 12; i++) { float a = (i / 11f - 0.5f) * 3.6f, q = t - 30 - 0.1f * i; puff(m, i, t, sin(a) * (1.5f + 0.35f * Math.min(q, 9)), 0.6f + 0.45f * (i % 3), 22.5f + cos(a) * (1 + 0.2f * Math.min(q, 9)), 1.2f + 0.07f * Math.min(q, 10), span(q, 0, 1.5f, 7, 15)); }
        // calving: slabs lean out, fall and break
        for (int i = 0; i < 9; i++) {
            float s = i % 2 == 0 ? 1 : -1, z = 3.6f + 2.35f * i, go = t - 34 - 1.9f * i, f = fall(go / 9), end = clamp((go - 10) / 6), here = jump((t - 17 - 1.35f * i) / 5), size = 0.85f + 0.07f * i; if (here <= 0 || end >= 1) continue;
            turn(s > 0 ? 0 : PI, 0, -1.45f * f); shine = 0.22f; put(m, SLABS[i % 3], s * (2.35f + 0.9f * f), 0.1f - 4.5f * (1 - here), z, size, -99, 99, end); shine = 0;
            for (int j = 0; j < 3; j++) puff(m, i + j, t, s * (3.6f + 1.2f * j), 0.4f, z + 0.7f * (j - 1), 1.0f + 0.07f * Math.max(0, go - 8), span(go, 7.5f, 9, 12, 19)); fling(m, 50 + i, s * 4.6f, 0.4f, z, 1.2f, 1.6f, 0.7f, 0.5f, 5, (go - 8.4f) / 11);
        }
    }
    // ================================================================== the eight others
    /** Its own y axis along a direction (made to length 1), its x axis in the upright plane through it, away from where it points down. */
    private static void aim(float dx, float dy, float dz) {
        float l = Math.max(1e-4f, (float) Math.sqrt(dx * dx + dy * dy + dz * dz)); ux = dx / l; uy = dy / l; uz = dz / l;
        float h = (float) Math.sqrt(ux * ux + uz * uz), hx = h < 1e-3f ? 1 : ux / h, hz = h < 1e-3f ? 0 : uz / h, d = hx * ux + hz * uz; sx = hx - ux * d; sy = -uy * d; sz = hz - uz * d;
        l = Math.max(1e-4f, (float) Math.sqrt(sx * sx + sy * sy + sz * sz)); sx /= l; sy /= l; sz /= l;
    }
    /** A body its limbs hang on: the frame that stands now, kept with its place and size. */
    private static final float[] body = new float[13];
    private static float at, up, on;
    private static void stand(float x, float y, float z, float scale) {
        body[0] = sx; body[1] = sy; body[2] = sz; body[3] = ux; body[4] = uy; body[5] = uz; body[6] = sy * uz - sz * uy; body[7] = sz * ux - sx * uz; body[8] = sx * uy - sy * ux; body[9] = x; body[10] = y; body[11] = z; body[12] = scale;
    }
    /** A place of the kept body in the world: into at, up, on. */
    private static void spot(float a, float b, float c) { float k = body[12]; at = body[9] + k * (body[0] * a + body[3] * b + body[6] * c); up = body[10] + k * (body[1] * a + body[4] * b + body[7] * c); on = body[11] + k * (body[2] * a + body[5] * b + body[8] * c); }
    /** Turns inside the kept body, like {@link #turn}. */
    private static void inner(float yaw, float pitch, float roll) {
        turn(yaw, pitch, roll); float a = ux, b = uy, c = uz, d = sx, e = sy, f = sz;
        ux = body[0] * a + body[3] * b + body[6] * c; uy = body[1] * a + body[4] * b + body[7] * c; uz = body[2] * a + body[5] * b + body[8] * c; sx = body[0] * d + body[3] * e + body[6] * f; sy = body[1] * d + body[4] * e + body[7] * f; sz = body[2] * d + body[5] * e + body[8] * f;
    }
    /** A limb at a joint (a, b, c) of the kept body. */
    private static void part(MagicMesh m, Props.Model d, float a, float b, float c, float yaw, float pitch, float roll, float gone) { inner(yaw, pitch, roll); spot(a, b, c); put(m, d, at, up, on, body[12], -99, 99, gone); }
    /** What stands at the end of the limb just drawn: moves at, up, on along its own y axis (b) and its own z axis (c). */
    private static void further(float b, float c) { float k = body[12], fx = sy * uz - sz * uy, fy = sz * ux - sx * uz, fz = sx * uy - sy * ux; at += k * (ux * b + fx * c); up += k * (uy * b + fy * c); on += k * (uz * b + fz * c); }
    /** Snow that is thrown up all round a place where something lands: a heap that opens outward and sinks. */
    private static void burst(MagicMesh m, int salt, float t, float x, float y, float z, float wide, float high, int many, float e, float life) {
        if (e <= 0 || e >= life) return;
        float g = ease(e / life * 1.3f), fade = clamp(e * 1.5f) * (1 - smooth((e / life - 0.45f) / 0.55f));
        for (int i = 0; i < many; i++) { float a = i * 2.4f + salt, q = 0.45f + 0.55f * rnd(i, salt), h = high * (0.25f + 0.75f * rnd(i, salt + 1)) * (g * 1.6f - 0.75f * g * g); puff(m, i, t, x + cos(a) * wide * q * (0.3f + 0.7f * g), y + h, z + sin(a) * wide * q * (0.3f + 0.7f * g), wide * (0.20f + 0.16f * g + 0.10f * rnd(i, salt + 2)), fade); }
    }

    // ------------------------------------------------------------------ Fang Rend
    /** Two sabre teeth as long as two men hang apart in the air over the foes, one from the left and near, one from the right and far; they drive through each other to an X, crack, and their splinters fly on down the cone. */
    private static void rend(MagicMesh m, float t) {
        if (t <= 0 || t >= 40) return;
        for (int i = 0; i < 8; i++) { float on = span(t, 0.6f + 0.6f * i, 2.5f + 0.6f * i, 8, 10); bit(m, 3, 0.32f * sin(i * 2.4f), 1.35f + 0.13f * i, 0.75f + 0.1f * cos(i * 2.4f), 0.26f, i + t * 0.03f, alpha(WHITE, on), alpha(0xFF4FA0E0, on)); }      // frost on the crossed blades
        float grow = jump((t - 2.2f) / 5.5f), shut = clamp((t - 9.2f) / 2.8f); shut = shut * shut; float e = t - 12, off = clamp((t - 27) / 11), shake = 0.07f * sin(t * 4.1f) * span(t, 12, 12.4f, 14, 20);
        for (int k = 0; k < 2 && grow > 0; k++) {
            float s = k == 0 ? -1 : 1, x = s * 0.62f, z = s * 0.52f, apart = 2.3f * (1 - shut) + 0.25f * (1 - grow) - 0.55f * shut - 0.30f * ease(e / 6) + 0.9f * off, d = 4.7f + z * apart, down = 1.1f * fall(off);
            aim(-x + shake, -0.86f - 0.10f * shut, -z); shine = 0.30f + 0.35f * span(t, 10.5f, 12, 12.6f, 17);
            put(m, WinterModels.TUSK, x * apart + shake, 3.05f + 0.75f * (1 - shut) - down, d, 1.18f * grow, -99, 99, clamp(off * 1.15f - 0.05f));
        }
        shine = 0;
        if (e > -0.3f) {
            glow(m, 0, 2.6f, 4.7f, 2.6f, 1.1f * span(e, -0.3f, 0.3f, 1, 5));
            for (int i = 0; i < 13; i++) { float g = ease((e - 0.4f) / 8), a = i * 0.483f + 0.5f * rnd(i, 5), size = 0.35f + 0.75f * rnd(i, 6), r = 2.5f + 0.9f * size * rnd(i, 3) + 1.5f * g; puff(m, i, t, sin(a) * r, 0.05f + 0.15f * size, 4.7f + cos(a) * r, size * (0.75f + 0.35f * g), clamp((e - 0.4f) * 1.2f) * (1 - smooth((e - 5) / 6.5f))); }      // a low ring that runs outward: the tips in the middle stay in sight
            e += 0.2f; for (int i = 0; i < 11; i++) {                            // the splinters fly down the cone and stick in the ground
                float go = clamp((e - 0.06f * i) / 6.5f), a = (i - 5) * 0.115f + 0.05f * sin(i * 3f), far = 1.2f + (2.0f + 2.6f * rnd(i, 21)) * ease(go), y = 2.6f + 0.9f * sin(i * 1.9f), h = mix(y, 0.35f, go * go), out = smooth((t - 28 - 0.6f * i) / 6); if (e <= 0.06f * i || out >= 1) continue;
                aim(sin(a), -0.15f - 1.0f * go, cos(a)); shine = 0.35f; put(m, WinterModels.SPLINT, sin(a) * far * 1.9f, h - 0.6f * out, 4.4f + cos(a) * far, 0.75f + 0.5f * rnd(i, 22), -99, 99, out); shine = 0;
            }
            fling(m, 7, 0, 2.6f, 5.0f, 0.8f, 3.2f, 0.9f, 0.55f, 12, (e + 0.1f) / 16);
        }
        fling(m, 17, 0, 1.6f, 4.7f, 1.4f, 1.6f, 0.4f, 0.5f, 10, (t - 28) / 11); burst(m, 9, t, 0, 0.3f, 4.7f, 1.8f, 0.7f, 6, t - 29, 10);
    }

    // ------------------------------------------------------------------ Howl of the White
    private static final float[] FIRS = {-3.3f, 0.9f, 0.3f, 0.80f, -1.5f, 3.3f, -1.5f, 0.92f, 1.7f, 2.9f, -1.3f, 0.84f, 3.6f, 0.7f, 0.0f, 0.70f};
    /** Behind her a shoulder of the mountain with dark firs stands up out of the ground. She howls: its snow lets go and comes past her on both sides as an avalanche, a trunk rolls in it; it meets in front of her, runs out down the cone and lies there as a drift. */
    private static void howl(MagicMesh m, float t) {
        if (t <= 0 || t >= 52) return;
        float hill = jump((t - 1.5f) / 8), sink = smooth((t - 31) / 11), drop = -5.2f * (1 - hill) - 5.6f * sink, e = t - 11.6f, tremble = 0.05f * sin(t * 3.7f) * span(t, 11, 13, 20, 28);
        for (int i = 0; i < 5; i++) { float q = t - 2.5f - 1.6f * i; puff(m, i, t, 0.05f * i, 2.1f + 0.10f * q, 0.75f + 0.12f * q, 0.13f + 0.035f * Math.max(0, q), span(q, 0, 1.5f, 3, 6) * 0.8f); }      // her breath
        if (hill > 0 && sink < 1) {
            turn(0, 0, tremble * 0.3f); snowy(m, WinterModels.SLOPE, 0, drop, -4.4f, 1.18f, -99, 0);
            for (int i = 0; i < 4; i++) { float late = jump((t - 3 - 0.8f * i) / 7), sway = 0.10f * sin(t * 0.9f + i) * span(t, 11, 14, 22, 32); turn(i * 1.3f, sway + 0.25f * span(t, 12.5f, 14.5f, 15, 22) * (i == 1 ? 1.3f : 0.7f), 0.05f * (1 - i)); put(m, WinterModels.FIR, FIRS[i * 4] * 1.18f, FIRS[i * 4 + 1] * 1.18f + drop - 2.4f * (1 - late), FIRS[i * 4 + 2] * 1.18f - 4.4f, FIRS[i * 4 + 3] * 1.1f); }
        }
        if (e <= 0) return;
        float still = clamp((t - 24) / 8), melt = smooth((t - 41) / 10);
        for (int i = 0; i < 7; i++) {                                            // the rolls of snow: three on either side, one that comes over the middle in front
            float s = i % 2 == 0 ? 1 : -1, late = 0.35f * (i / 2) + 0.12f * (i % 2), q = clamp((e - late) / 13.5f), run = 1 - (1 - q) * (1 - q), z = -3.2f + run * (12.2f - 1.75f * (i / 2) - 0.7f * (i % 2)), wide = (2.6f - 0.35f * (i / 2)) * (1 - 0.55f * smooth((z - 0.5f) / 3.2f)) + 0.32f * Math.max(0, z - 4) * (0.5f + 0.5f * rnd(i, 3)), big = (0.95f + 0.5f * smooth((z + 2) / 6) + 0.25f * rnd(i, 4)) * clamp((e - late) / 1.5f), roll = (7.84f + 0.6f * sin(i * 2.1f)) * (run - 1); if (e <= late || melt >= 1) continue;
            float x = s * (i == 6 ? 0.2f : wide), y = Math.max(0, -z) * 0.85f + 0.62f * big + 0.35f * Math.abs(sin(roll * 1.3f)) * (1 - still) - 0.30f * big * still - 1.5f * big * melt;
            turn(s * 0.25f, roll, 0.4f * sin(i * 2f)); snowy(m, i % 2 == 0 ? WinterModels.BILLOW0 : WinterModels.BILLOW1, x, y, z, big, -99, melt);
            float dust = clamp(e / 2) * (1 - still);
            for (int j = 0; j < 3; j++) puff(m, i + j, t, x + s * (0.5f - 0.5f * j) + 0.5f * sin(i + j * 2f), 0.9f * big + 0.75f * j * big * 0.6f + Math.max(0, -z) * 0.8f, z - 0.5f - 0.55f * j, (0.75f + 0.22f * j) * (0.6f + 0.5f * big), dust * (1 - 0.2f * j));
        }
        float q = clamp((e - 0.5f) / 13), run = 1 - (1 - q) * (1 - q), z = -2.4f + 9.4f * run;                              // the trunk
        if (melt < 1) { turn(1.15f + 0.5f * run, 0.35f, 1.35f - 0.25f * still + 0.5f * sin(run * 9) * (1 - still)); put(m, WinterModels.TRUNK, 1.0f - 0.5f * run, 1.1f + 0.4f * still + 1.1f * sin(Math.min(1, run * 1.25f) * PI) - 1.8f * melt + Math.max(0, -z) * 0.7f, z, 0.95f * clamp((e - 0.5f) / 1.5f), -99, 99, melt); }
        burst(m, 5, t, 0, 0.5f, 5.2f, 3.1f, 3.0f, 14, t - 15.4f, 12); fling(m, 27, 0, 1.0f, 5.5f, 1.4f, 3.4f, 1.2f, 0.7f, 12, (t - 15.4f) / 15); burst(m, 15, t, 0, 0.3f, 6.5f, 3.0f, 0.6f, 7, t - 40, 11);
    }

    // ------------------------------------------------------------------ Glacier Fang Slash
    /** She lets herself down on all fours and the ground before her freezes to a run with high walls. She shoots along it, beside her the great fin of a glacier knife cuts the ice so that the shavings stand off in a bow; behind her the run breaks into pieces. */
    private static void slash(MagicMesh m, float t) {
        if (t <= 0 || t >= 38) return;
        float u = 1 - clamp((t - 7.5f) / 9.5f), ran = 7 * (1 - u * u);
        for (int i = 0; i < 6; i++) {                                            // the run: it freezes from her feet on, bent like a river
            float wz = 0.3f + 2.05f * i, z = wz - ran, grow = jump((t - 1.2f - 0.85f * i) / 4.5f), broke = clamp((ran - wz - 0.9f) / 0.4f) > 0 ? clamp((t - 7.5f - 9.5f * (1 - (float) Math.sqrt(Math.max(0, 1 - Math.min(1, (wz + 0.9f) / 7))))) / 9) : clamp((t - 24 - 1.2f * i) / 9); if (grow <= 0 || broke >= 1) continue;
            float f = fall(broke * 1.2f), bend = 0.42f * sin(wz * 0.55f), lean = 0.10f * cos(wz * 0.55f); shine = 0.30f;
            turn(lean + 0.7f * f * (i % 2 == 0 ? 1 : -1), 0.5f * f, 0.10f * sin(i * 1.7f) + 0.8f * f * (i % 2 == 0 ? 1 : -1)); put(m, WinterModels.PIPE, bend + 0.8f * f * (i % 2 == 0 ? 1 : -1), 0.04f - 1.3f * (1 - grow) + 1.7f * broke * (1 - broke) * 2 - 1.0f * f, z, 0.92f, -99, 99, clamp((broke - 0.5f) * 2)); shine = 0;
            if (grow < 1) puff(m, i, t, bend + 1.1f, 0.4f, z, 0.6f, 1 - grow); if (broke > 0) { fling(m, 40 + i, bend, 0.9f, z, 0.9f, 1.6f, 0.9f, 0.55f, 4, broke * 1.05f); burst(m, i, t, bend, 0.3f, z, 1.0f, 0.9f, 3, broke * 9, 9); }
        }
        // the knife: it runs beside her on the far side, leaning into the bend, ahead of her at the end
        float rise = jump((t - 3.5f) / 4.5f), end = clamp((t - 25) / 10), side = 1.35f + 0.2f * sin(t * 0.7f), ahead = 2.3f + 1.2f * smooth((t - 14) / 5), hop = 0.10f * sin(t * 2.9f) * span(t, 7, 8, 15, 18); if (rise <= 0) return;
        turn(0.10f * sin(t * 0.5f), 0.10f * span(t, 7, 8.5f, 14, 19) + 0.12f * fall(end), 0.10f + 0.06f * sin(t * 0.8f)); shine = 0.32f + 0.3f * span(t, 7, 8, 9, 13); put(m, WinterModels.KNIFE, side, -4.6f * (1 - rise) + hop - 3.8f * fall(end), ahead, 0.86f, -99, 99, clamp(end * 1.2f - 0.2f)); shine = 0;
        float cut = span(t, 6.5f, 8, 16, 19);
        for (int i = 0; i < 14 && cut > 0; i++) {                                // the shavings: long curls thrown up and back in a bow, high over the walls
            float q = frac(t * 0.17f + i / 14f), s = i % 3 == 0 ? -0.6f : 1; turn(i * 2.4f, 6 * q + i, i); shine = 0.4f; put(m, i % 4 == 0 ? WinterModels.SPLINT : LUMPS[i % 3], side - 0.2f + s * (0.3f + 1.5f * q), 0.5f + 12.5f * q * (1 - q) * (0.7f + 0.4f * rnd(i, 5)), ahead + 1.2f - 6.5f * q, 0.75f * cut * clamp((1 - q) * 4) * clamp(q * 8)); shine = 0;
        }
        for (int i = 0; i < 18 && cut > 0; i++) { float q = frac(t * 0.12f + i / 18f); puff(m, i, t, side + 0.3f + (0.5f + 1.3f * (i % 3)) * q, 0.4f + (2.2f + 1.5f * (i % 2)) * q * (1.5f - q), ahead + 1.4f - 6.0f * q, 0.45f + 0.95f * q, cut * (1 - q) * clamp(q * 6)); }
        burst(m, 21, t, side * 0.6f, 0.6f, ahead + 1.4f, 2.0f, 2.3f, 9, t - 17, 11); fling(m, 61, side * 0.5f, 1.2f, ahead + 1.2f, 0.8f, 2.6f, 1.2f, 0.6f, 9, (t - 17) / 13); burst(m, 31, t, side, 0.3f, ahead, 1.3f, 0.8f, 5, t - 27, 10);
    }

    // ------------------------------------------------------------------ Frost Barrage
    /** Where they fall, and who stands with her, when nobody is told: only in the preview. */
    private static final float[] SPOTS = {-3.0f, 8.0f, -0.9f, 9.6f, 1.4f, 8.6f, 3.4f, 7.0f}, FRIENDS = {2.6f, 1.8f, -2.7f, 1.4f, 1.2f, -2.6f};
    private static final Props.Model[] ICICLES = {WinterModels.ICICLE0, WinterModels.ICICLE1, WinterModels.ICICLE2, WinterModels.ICICLE3, WinterModels.ICICLE4, WinterModels.ICICLE5};
    /** She shakes the frost out of her mane; it hangs and freezes to the eave of an old snowed-in roof on two posts, six icicles grow from its edge, each its own way. They crack off one by one and dive on the foes; with one foe alone they come down all round it. */
    private static void barrage(MagicMesh m, float t) {
        if (t <= 0 || t >= 50) return;
        for (int i = 0; i < 14; i++) { float q = (t - 0.8f - 0.35f * i) / 8, a = i * 2.4f; if (q <= 0 || q >= 1) continue; bit(m, i % 3 == 0 ? 0 : 3, sin(a) * (0.4f + 1.5f * ease(q)), 1.9f + 2.6f * ease(q), cos(a) * (0.4f + 1.1f * ease(q)), 0.45f + 0.35f * q, a + t * 0.1f, alpha(WHITE, clamp(q * 8) * (1 - q)), alpha(0xFF5FA6E0, clamp(q * 8) * (1 - q))); }
        float built = jump((t - 3.5f) / 6.5f), end = clamp((t - 36) / 12), yaw = -0.62f, c = cos(yaw), s = sin(yaw), top = 4.35f - 4.6f * (1 - built) - 5.0f * fall(end), ey = 0.95f;
        if (built > 0 && end < 1) { turn(yaw, 0, 0.02f * sin(t * 3) * span(t, 13, 15, 28, 31)); shine = 0.12f; put(m, WinterModels.EAVE, 0, top, 0.55f, ey, -99, 99, clamp(end * 1.3f - 0.3f)); shine = 0; for (int i = 0; i < 5; i++) puff(m, i, t, c * (i - 2) * 0.95f, 0.4f, 0.4f - s * (i - 2) * 0.95f - 1.2f, 0.6f, span(t, 3, 5, 8, 12) + 0.9f * span(t, 40, 42, 44, 49)); }
        int n = m.places > 0 ? m.places : 4; boolean lone = m.places > 0 && m.foes() < 2;
        for (int i = 0; i < 6; i++) {
            float hit = 16 + 2.4f * i, go = t - hit + 4.4f, grow = jump((t - 7.5f - 0.5f * i) / 4.5f), l = (i - 2.5f) * 0.82f, hx = c * l + s * 0.12f, hy = top + 0.05f, hz = 0.55f - s * l + c * 0.12f; if (grow <= 0) continue;
            int k = i % n; float fx = m.places > 0 ? m.place[k * 3] : SPOTS[k * 2], fy = m.places > 0 ? m.place[k * 3 + 1] : 0, fz = m.places > 0 ? m.place[k * 3 + 2] : SPOTS[k * 2 + 1], a = i * TAU / 6 + 0.4f, r = lone ? 1.25f : i >= n ? 0.8f : 0.35f; fx += cos(a) * r; fz += sin(a) * r;
            float size = 1.12f;
            if (go <= 0) { turn(yaw, 0, 0.05f * sin(t * 5 + i) * clamp((go + 2) / 2)); shine = 0.3f; put(m, ICICLES[i], hx, hy, hz, size * grow * built); shine = 0; continue; }
            float q = clamp((go - 0.8f) / 3.6f), f = q * q * (0.4f + 0.6f * q), drop = 0.5f * Math.min(1, go / 0.8f) * (1 - f), e = go - 4.4f, out = smooth((t - 41 - 0.4f * i) / 5); if (out >= 1) continue;
            float dx = fx - hx, dz = fz - hz, len = Math.max(0.5f, (float) Math.sqrt(dx * dx + dz * dz)), arc = 1.1f * 4 * f * (1 - f), y = mix(hy - drop, fy + 1.55f, f) + arc, tip = mix(0, 1.15f, smooth(q * 2.2f)) * (1 - 0.35f * f) * (e > 0 ? 1 : 1);
            float ax = e > 0 ? dx / len * 0.62f : dx / len * tip, az = e > 0 ? dz / len * 0.62f : dz / len * tip;                 // points where it flies
            aim(-ax, 1, -az); shine = 0.3f + 0.3f * span(e, -2, 0, 1, 5); put(m, ICICLES[i], mix(hx, fx - dx / len * 0.75f, f), y - 1.6f * out, mix(hz, fz - dz / len * 0.75f, f), size, -99, 99, out); shine = 0;
            if (q > 0 && e < 1) for (int j = 1; j < 5; j++) { float b = Math.max(0, f - 0.09f * j); bit(m, 0, mix(hx, fx, b), mix(hy, fy + 1.55f, b) + 1.1f * 4 * b * (1 - b), mix(hz, fz, b), 0.50f - 0.05f * j, j + t, alpha(WHITE, 0.9f * (1 - 0.18f * j)), alpha(0xFF4F98D8, 0.9f * (1 - 0.18f * j))); }
            burst(m, 13 * i, t, fx, fy + 0.4f, fz, i == 5 ? 2.1f : 1.5f, 1.7f, i == 5 ? 9 : 6, e + 0.3f, 8); fling(m, 80 + i, fx, fy + 0.8f, fz, 0.4f, 1.7f, 1.0f, 0.5f, 5, (e + 0.2f) / 12);
        }
    }

    // ------------------------------------------------------------------ Blizzard Circle
    /** A bell on the point of her blade rings twice, one flake comes down. Behind the circle an old man of driving snow rises out of the ground, bends over it, lays both arms round it and blows: snow drives round in it up to the hips. He nods off and falls into a drift. */
    private static void blizzard(MagicMesh m, float t) {
        if (t <= 0 || t >= 64) return;
        float ring = span(t, 0.5f, 2, 10, 13);
        if (ring > 0.02f) { int k = Math.min(BELL.length / 3 - 1, (int) t), j = Math.min(BELL.length / 3 - 1, k + 1); float f = t - (int) t; turn(0.6f, 0.55f * sin(t * 1.5f) * span(t, 3, 4.5f, 8, 12), 0); put(m, WinterModels.BELL, mix(BELL[k * 3], BELL[j * 3], f) - ux * 0.72f, mix(BELL[k * 3 + 1], BELL[j * 3 + 1], f) - uy * 0.72f, mix(BELL[k * 3 + 2], BELL[j * 3 + 2], f) - uz * 0.72f, 0.75f * ring); }
        float down = clamp((t - 2) / 11); if (down < 1) { float on = clamp(t - 2); for (int i = 0; i < 6; i++) { turn(-1.1f + 0.5f * sin(t * 0.3f), 0.25f * sin(t * 0.45f), TAU * i / 6 + 0.12f * t); shine = 0.5f; put(m, WinterModels.SPLINT, 0.7f * sin(t * 0.55f) + ux * 0.62f, 6.0f - 5.2f * down + uy * 0.62f, 8 + uz * 0.62f, 0.72f * on * clamp((1 - down) * 8)); shine = 0; } }
        float rise = jump((t - 8) / 9.5f), end = clamp((t - 48) / 13), nod = 0.10f * sin(t * 0.8f) * span(t, 38, 41, 46, 50) + 0.55f * smooth((t - 44) / 6), e = t - 20, blow = span(t, 17.5f, 20, 40, 45), fold = smooth((t - 13) / 7) * (1 - 0.6f * smooth((t - 45) / 5));
        float px = 4.5f, pz = 11.6f, big = 1.42f, breath = 0.04f * sin(t * 0.35f), neck = 5.7f - 9.8f * (1 - rise) - 6.2f * fall(end) + breath; float yaw = (float) Math.atan2(-px, 8 - pz);
        if (rise > 0 && end < 1) {
            float gone = clamp((end - 0.35f) / 0.65f), lean = 0.16f + 0.10f * blow; turn(yaw, lean, 0.03f * sin(t * 0.3f)); stand(px, neck, pz, big); shine = 0.42f; lit = DRIFT;
            part(m, WinterModels.SPIRIT_BODY, 0, 0, 0, 0, 0, 0, gone); part(m, WinterModels.SPIRIT_HEAD, 0, 0.75f, 0.45f, 0.10f * sin(t * 0.21f) * (1 - blow), 0.06f + 0.08f * blow + nod - 0.35f * span(t, 14, 16.5f, 17, 19.5f), 0, gone);
            for (int s = -1; s < 2; s += 2) {
                float a = s * mix(0.9f, 1.05f, fold), b = mix(-0.9f, -0.55f, fold), c = mix(0.1f, 0.85f, fold), l = (float) Math.sqrt(a * a + b * b + c * c), sway = 0.12f * sin(t * 0.24f + s); a /= l; b /= l; c /= l;
                spot(s * 1.75f, -0.75f, 0.1f); float jx = at, jy = up, jz = on; dir(a, b + sway * 0.4f, c); float ex = jx + ux * 2.45f * big, ey = jy + uy * 2.45f * big, ez = jz + uz * 2.45f * big; put(m, WinterModels.SPIRIT_ARM, jx, jy, jz, big, -99, 99, gone);
                dir(mix(s * 0.35f, -s * 0.42f, fold), -0.42f - sway, mix(0.5f, 0.80f, fold)); float zx = sy * uz - sz * uy, zz = sx * uy - sy * ux; if (zx * -ex + zz * (8 - ez) < 0) { sx = -sx; sy = -sy; sz = -sz; } put(m, WinterModels.SPIRIT_HAND, ex, ey, ez, big, -99, 99, gone);
            }
            shine = 0; lit = SKY; turn(yaw, lean, 0); inner(0, 0.06f + 0.08f * blow, 0); spot(0, 0.4f, 1.9f);
            for (int i = 0; i < 9 && blow > 0.05f; i++) { float q = frac(t * 0.11f + i / 9f); puff(m, i, t, mix(at, 0.6f * sin(i), q), mix(up, 0.8f, ease(q)), mix(on, 8 + 0.8f * cos(i * 2f), q), 0.25f + 1.0f * q, blow * clamp(q * 9) * (1 - q * 0.75f)); }
        }
        for (int i = 0; i < 8; i++) { float a = TAU * i / 8; puff(m, i, t, px + sin(a) * 2.0f, 0.5f + 0.3f * (i % 3), pz + cos(a) * 1.5f, 1.1f, span(t, 7, 9, 15, 20) + span(t, 53, 55, 57, 63)); }
        float in = clamp((e + 1) / 3) * (1 - smooth((t - 48) / 10));
        if (in > 0) {                                                            // the ring full of driving snow: a white floor, a heavy low drift, gusts that lean and run round
            for (int k = 0; k < 2; k++) m.sign(SMOKE, false, 0, 0.03f + 0.02f * k, 8, 0, 1, 0, 7.4f * ease((e + 1) / 6) * (1.2f - 0.25f * k), k + t * 0.01f, alpha(k == 0 ? 0xFF6FA8DA : 0xFFE4F2FC, 0.9f * in));
            int n = m.some(30, 16);
            for (int i = 0; i < n; i++) { float r = 1.8f + 5.0f * (float) Math.sqrt((i + 0.5f) / 30), a = i * 2.4f + (e + 3) * (0.85f / r + 0.03f), y = 0.55f + 0.75f * rnd(i, 7) + 0.15f * sin(t * 0.5f + i); if (i % 3 == 0) puff(m, i, t, sin(a) * r, 0.35f, 8 + cos(a) * r, 0.95f, in * 0.9f); gust(m, sin(a) * r, y, 8 + cos(a) * r, 0.75f + 0.45f * rnd(i, 8), 0.34f + 0.12f * sin(i * 1.3f), in); if (i % 2 == 0) { float g = frac(t * 0.13f + rnd(i, 9)); bit(m, 3, sin(a) * r, 3.2f * (1 - g) + 0.2f, 8 + cos(a) * r, 0.6f, a, alpha(WHITE, in * clamp(g * 5)), alpha(0xFF4F98D8, in * clamp(g * 5))); } }
            burst(m, 95, t, 0, 0.5f, 8, 5.2f, 3.0f, 16, e + 0.8f, 11);
            fling(m, 91, 0, 1.0f, 8, 1.5f, 5, 1.1f, 0.6f, 12, (e + 0.3f) / 17);
        }
        float heap = jump((t - 53) / 5) * (1 - smooth((t - 59) / 4.5f));                                                     // what is left of him
        for (int i = 0; i < 3 && heap > 0; i++) { turn(i * 2f, 0, 0); snowy(m, i % 2 == 0 ? WinterModels.BILLOW0 : WinterModels.BILLOW1, px + (i - 1) * 1.5f, 0.5f - 1.1f * (1 - heap), pz + 0.4f * (i % 2), 1.3f, -99, 1 - Math.min(1, heap)); }
    }
    /** A direction inside the kept body. */
    private static void dir(float a, float b, float c) { aim(body[0] * a + body[3] * b + body[6] * c, body[1] * a + body[4] * b + body[7] * c, body[2] * a + body[5] * b + body[8] * c); }
    /** Where the point of her left blade is, tick by tick. */
    private static final float[] BELL = {/*bell*/ 0.66f, 0.68f, 1.12f, 0.68f, 1.23f, 1.31f, 0.71f, 2.24f, 0.98f, 0.72f, 2.58f, 0.51f, 0.63f, 2.53f, 0.67f, 0.63f, 2.53f, 0.67f, 0.72f, 2.58f, 0.51f, 0.63f, 2.53f, 0.67f, 0.63f, 2.53f, 0.67f, 0.72f, 2.58f, 0.51f, 0.74f, 2.59f, 0.46f, 0.80f, 2.61f, 0.33f, 0.86f, 2.62f, 0.15f, 0.93f, 2.60f, -0.03f, 0.97f, 2.56f, -0.17f};

    // ------------------------------------------------------------------ Pounce Rend
    private static final float[] WAYS = {0.22f, -0.7f, 1.5f, 3.75f, 0.9f, -1.2f, 2.0f, 0.2f, 0.2f};
    /** Three snow leopards of blue ice shadow leap through the same place, one after another, each from another side; where the paws strike, three cuts stand in the air and the ground as thick ridges of ice. */
    private static void pounce(MagicMesh m, float t) {
        if (t <= 0 || t >= 44) return;
        for (int i = 0; i < 5; i++) puff(m, i, t, (i - 2) * 0.5f, 0.2f, -0.6f, 0.45f, span(t, 1, 3, 9, 13) * 0.8f);
        for (int k = 0; k < 3; k++) {
            float hit = 13 + 4 * k, yaw = WAYS[k * 3], cx = WAYS[k * 3 + 1], cz = 5.4f + WAYS[k * 3 + 2], dx = sin(yaw), dz = cos(yaw), q = (t - hit + 5.8f) / 11, e = t - hit;
            if (q > 0 && q < 1) {
                float s = -5.0f + 9.4f * q, h = 0.95f + 4.6f * q * (1 - q) * 1.2f, gone = clamp((q - 0.80f) / 0.20f), born = clamp(q / 0.14f), stretch = smooth(q / 0.45f) * (1 - 0.8f * smooth((q - 0.62f) / 0.3f)), size = 1.16f * born; float side = 0.55f * (k == 1 ? -1 : 1);
                turn(yaw, 0.62f * (q - 0.5f) * 1.6f, 0.10f * sin(k * 2f)); stand(cx + dx * s + dz * side, h, cz + dz * s - dx * side, size); shine = 0.22f; lit = 0xFF7FC4F4;
                part(m, WinterModels.LEO, 0, 0, 0, 0, 0, 0, gone);
                float strike = 0.7f * span(e, -1.6f, 0, 0.5f, 2.5f);
                for (int j = -1; j < 2; j += 2) { part(m, WinterModels.LEO_FORE, 0.30f * j, -0.10f, 0.62f, 0.14f * j, -0.25f - 1.35f * stretch - (j > 0 ? strike : 0) + (q > 0.8f ? 0.5f : 0) * smooth((q - 0.8f) * 6), 0, gone); part(m, WinterModels.LEO_HIND, 0.30f * j, -0.08f, -0.95f, -0.08f * j, -0.6f + 1.75f * stretch + 0.15f * j, 0, gone); }
                float w = 0.45f * sin(t * 0.8f + k); part(m, WinterModels.LEO_TAIL, 0, 0.16f, -1.24f, w * 0.5f, 0.35f - 0.5f * stretch, 0, gone); further(0, -0.80f); float tx = at, ty = up, tz = on; inner(w * 1.3f, 0.05f - 0.75f * stretch, 0); put(m, WinterModels.LEO_TIP, tx, ty, tz, size, -99, 99, gone); shine = 0; lit = SKY;
                for (int i = 0; i < 4; i++) puff(m, i, t, cx - dx * 5.0f + (i - 1.5f) * 0.5f, 0.5f, cz - dz * 5.0f + 0.3f * i, 0.8f, 1 - smooth(q * 3)); for (int i = 0; i < 5; i++) { float g = clamp((q - 0.80f) / 0.2f); puff(m, i, t, cx + dx * (s - 0.6f + 0.35f * i), h + 0.3f * sin(i * 2f), cz + dz * (s - 0.6f + 0.35f * i), 0.4f + 0.7f * g, g * 1.6f * (1 - g * 0.7f)); }
            }
            if (e > -0.6f) {                                                     // its three cuts
                float out = smooth((t - 33 - 1.5f * k) / 7), a = yaw + (k == 2 ? -0.9f : 0.12f); if (out < 1) for (int j = 0; j < 3; j++) { float up = jump((e + 0.6f - 0.35f * j) / 2.2f), off = (j - 1) * 0.72f, ahead = (j - 1) * 0.85f + (k < 2 ? 0.35f : -0.4f); if (up <= 0) continue; turn(a - PI / 2, 0, 0.05f * sin(t * 5) * span(e, 0, 0.5f, 1, 5)); shine = 0.22f + 0.45f * span(e, 0, 0.6f, 1.5f, 6); put(m, WinterModels.CUT, cx + cos(a) * off + sin(a) * ahead, -0.9f * (1 - up) - 1.6f * out, cz - sin(a) * off + cos(a) * ahead, 1.04f * up, -99, 99, out); shine = 0; }
                glow(m, cx, 1.7f, cz, 1.9f, span(e, -0.4f, 0.2f, 0.8f, 4)); burst(m, 5 + k, t, cx, 0.35f, cz, k == 2 ? 1.9f : 1.6f, 0.7f, k == 2 ? 9 : 7, e + 0.8f, 7); fling(m, 100 + k, cx, 1.2f, cz, 0.6f, 2.1f, 1.1f, 0.5f, 7, (e + 0.2f) / 13);
            }
        }
        burst(m, 41, t, 0, 0.3f, 5.5f, 1.9f, 0.7f, 6, t - 34, 9);
    }

    // ------------------------------------------------------------------ Ice Prison
    /** The ground under the foe turns to clear ice, then a frozen waterfall shoots up round it, pipe beside pipe, its waves curl shut above; one sees the caught one as a dark shape in the panes. She knocks: a crack runs up, and it falls apart in three great pieces. */
    private static void prison(MagicMesh m, float t) {
        if (t <= 0 || t >= 62) return;
        float e = t - 17, ice = smooth((t - 1) / 7), melt = smooth((t - 51) / 9.5f);
        if (ice > 0 && melt < 1) { for (int k = 0; k < 2; k++) m.sign(SMOKE, false, 0, 0.03f + 0.02f * k, 8, 0, 1, 0, 4.4f * ice * (1.1f - 0.2f * k), 0.4f + k, alpha(k == 0 ? 0xFF145A9C : 0xFF86D2F4, 0.95f * (1 - melt))); for (int i = 0; i < 5; i++) { float a = i * 1.26f + 0.3f, l = 2.6f * smooth((t - 3 - 0.5f * i) / 5); for (int j = 0; j < 4; j++) m.point(sin(a + 0.16f * sin(j * 2.3f + i)) * l * j / 3, 0.08f, 8 + cos(a + 0.16f * sin(j * 2.3f + i)) * l * j / 3, 0.10f * (1 - j / 3.6f) + 0.01f, alpha(0xFFFFFFFF, 1 - melt)); m.ribbon(RIBBON, false, 1, 0); } }
        for (int i = 0; i < 3; i++) {
            float yaw = -PI / 2 + TAU * i / 3, up = jump((t - 8.6f - 0.9f * i) / 7.2f), go = clamp((t - 44.5f - 1.6f * i) / 12); if (up <= 0 || go >= 1) continue;
            float f = fall(go * 1.55f), over = 1.42f * f, slip = 0.10f * smooth((t - 40.5f) / 1.5f) + 0.5f * go, x = sin(yaw), z = cos(yaw), beat = span(t, 26.6f, 27, 27.4f, 30) + span(t, 32.6f, 33, 33.4f, 36), hum = 0.02f * sin(t * 3.3f + i) * (span(t, 17, 17.5f, 19, 24) + beat);      // twice the caught one throws itself against it
            turn(yaw, over + hum, 0); shine = 0.30f + 0.4f * span(t, 15.5f, 17, 18, 24) + 0.4f * span(t, 40, 40.8f, 41.5f, 45) + 0.3f * beat; float r = 1.35f * (1 - cos(over)) * 0.4f;                     // tips over its own foot, outward
            put(m, WinterModels.PRISON, x * (slip + r + 0.6f * f), -6.6f * (1 - up) + 0.55f * sin(over) - 0.9f * smooth((go - 0.75f) * 4), 8 + z * (slip + r + 0.6f * f), 1.06f, -99, 99, clamp((go - 0.72f) / 0.28f)); shine = 0;
            float land = t - 44.5f - 1.6f * i - 7.6f; for (int j = 0; j < 4; j++) puff(m, i + j, t, x * (1.6f + 1.2f * j), 0.4f + 0.12f * Math.max(0, land), 8 + z * (1.6f + 1.2f * j), 1.0f + 0.1f * Math.max(0, land), span(land, -0.4f, 0.8f, 2.5f, 7)); fling(m, 110 + i, x * 3.0f, 0.5f, 8 + z * 3.0f, 1.3f, 1.8f, 0.9f, 0.6f, 7, land / 9);
        }
        for (int i = 0; i < 12; i++) { float q = t - 9 - 0.35f * i, a = i * 2.4f; puff(m, i, t, sin(a) * (1.7f + 0.10f * q), 0.4f + 0.30f * Math.max(0, q) * (i % 3), 8 + cos(a) * (1.7f + 0.10f * q), 0.75f + 0.05f * Math.max(0, q), span(q, 0, 1.5f, 4, 9)); }      // the water that flies up with it
        burst(m, 51, t, 0, 0.5f, 8, 4.0f, 2.8f, 16, e + 1.6f, 13); fling(m, 55, 0, 3.6f, 8, 1.4f, 2.9f, 1.1f, 0.55f, 12, (e + 0.3f) / 16); glow(m, 0, 3.2f, 8, 3.8f, span(e, -1, 0.3f, 1, 6));
        float crack = smooth((t - 40.4f) / 3.2f), off = smooth((t - 45) / 2);
        if (crack > 0 && off < 1) for (int i = 0; i < 3; i++) { float a = -PI / 2 + TAU * (i + 0.5f) / 3; for (int pass = 0; pass < 2; pass++) { for (int j = 0; j < 8; j++) { float y = 0.1f + 5.0f * crack * j / 7, w = 0.10f * sin(j * 2.7f + i), r = 1.74f - 0.03f * j; m.point(sin(a + w) * r, y, 8 + cos(a + w) * r, (pass == 0 ? 0.24f : 0.10f) * (1 - 0.09f * j), alpha(pass == 0 ? 0xFF072A52 : 0xFFFFFFFF, 1 - off)); } m.ribbon(RIBBON, false, 1, 0); } }
        for (int j = 0; j < 2; j++) { fling(m, 58 + j, 0, 3.9f, 8, 1.6f, 1.3f, 0.5f, 0.5f, 8, (t - 27 - 6 * j) / 13); burst(m, 53 + j, t, 0, 3.6f, 8, 2.1f, 0.5f, 6, t - 26.6f - 6 * j, 6); }
        burst(m, 57, t, -1.2f, 1.0f, 6.6f, 1.2f, 0.8f, 5, t - 40.2f, 7);
    }

    // ------------------------------------------------------------------ Pack Call
    private static final float ROUND = 5.6f;
    private static float way(float t) { float q = Math.max(0, t - 8.5f); return 0.30f + 0.182f * (q < 4 ? q * q / 8 + q / 2 : q); }
    /** A bone whistle, two calls. Two white elks break out of a cloud of snow with a carved sled behind them, bells and lanterns swinging, and race once round the group in a spray of powder; where they pass, bands of white fur with a drop of blue ice close round the feet of every ally. */
    private static void call(MagicMesh m, float t) {
        if (t <= 0 || t >= 60) return;
        float lips = span(t, 1.5f, 4, 12, 15); int k0 = Math.min(LIPS.length / 3 - 1, (int) t), k1 = Math.min(LIPS.length / 3 - 1, k0 + 1); float fr = t - (int) t;
        if (lips > 0.02f) { turn(-0.55f, -0.12f, 0); put(m, WinterModels.WHISTLE, mix(LIPS[k0 * 3], LIPS[k1 * 3], fr), mix(LIPS[k0 * 3 + 1], LIPS[k1 * 3 + 1], fr), mix(LIPS[k0 * 3 + 2], LIPS[k1 * 3 + 2], fr), 1.25f * lips); }
        for (int i = 0; i < 6; i++) { float q = t - (i < 3 ? 5.6f : 9.6f) - 0.45f * (i % 3); puff(m, i, t, -0.25f - 0.12f * q, 1.95f + 0.03f * q, 0.8f + 0.28f * q, 0.14f + 0.06f * Math.max(0, q), span(q, 0, 0.8f, 2, 5) * 0.8f); }
        float run = t - 8.5f, on = clamp(run / 2.5f), off = clamp((t - 45) / 7);
        if (run > 0 && off < 1) {
            float lean = 0.10f, a = way(t), beat = t * 0.95f;
            for (int i = 0; i < 2; i++) {                                        // the elks, side by side, one half a leap behind the other
                float p = a + 0.80f + 0.05f * i, r = ROUND + (i == 0 ? -0.62f : 0.62f), ph = beat + i * 1.5f, hop = 0.16f + 0.16f * sin(ph * 2 - 0.6f), size = 0.94f * on; if (p > -9) { turn(PI / 2 - p, 0.07f * sin(ph * 2 + 0.6f), lean); stand(r * sin(p), hop * on - 1.5f * (1 - on), -r * cos(p), size); }
                shine = 0.35f; lit = DRIFT; part(m, WinterModels.ELK, 0, 0, 0, 0, 0, 0, off);
                for (int j = 0; j < 4; j++) { float s = j % 2 == 0 ? 1 : -1, w = ph * 2 + (j < 2 ? 0 : 2.5f) + 0.55f * (s > 0 ? 0 : 1), sw = sin(w), swing = 0.72f * sw, bend = (j < 2 ? 1.25f : 0.95f) * Math.max(0, cos(w)) + 0.10f; part(m, WinterModels.ELK_THIGH, 0.22f * s, 1.78f, j < 2 ? 0.62f : -0.76f, 0, -swing, 0, off); further(-0.78f, 0); float x = at, y = up, z = WinterMoves.on; inner(0, -swing + bend, 0); put(m, WinterModels.ELK_SHIN, x, y, z, size, -99, 99, off); }
                shine = 0; lit = SKY;
            }
            float sway = 0.05f * sin(t * 0.9f); turn(PI / 2 - a, 0.03f * sin(t * 1.7f), lean * 0.8f + sway); stand(ROUND * sin(a), 0.03f + 0.05f * Math.abs(sin(t * 1.3f)) - 1.5f * (1 - on), -ROUND * cos(a), 1.12f * on); shine = 0.2f; part(m, WinterModels.SLED, 0, 0, 0, 0, 0, 0, off); shine = 0;
            if (off <= 0 && on >= 1) for (int s = -1; s < 2; s += 2) {           // the reins and the glow of the lanterns
                spot(0.55f * s, 1.25f, 1.9f); float x = at, y = up, z = WinterMoves.on, p = a + 0.80f, r = ROUND + 0.62f * s, x2 = r * sin(p) - 0.1f, z2 = -r * cos(p); for (int j = 0; j < 5; j++) { float f = j / 4f; m.point(mix(x, x2, f), mix(y, 1.85f, f) - 0.35f * 4 * f * (1 - f) * (0.8f + 0.2f * sin(t * 1.9f)), mix(z, z2, f), 0.045f, 0xFF3A2416); } m.ribbon(RIBBON, false, 1, 0);
                spot(0.82f * s, 1.64f, 1.72f); m.sprite(SOFT, false, at, up, WinterMoves.on, 0.55f, 0, 0x90FFB24A); m.sprite(SOFT, true, at, up, WinterMoves.on, 0.8f, 0, 0x70FFC46A);
            }
            for (int i = 0; i < 18; i++) { float back = 0.10f + 0.062f * i, p = a - 0.24f - back, s = i % 2 == 0 ? 1 : -1, r = ROUND + s * (0.75f + 0.03f * i), age = back * 6; if (p < 0.2f) continue; puff(m, i, t, r * sin(p), 0.28f + 0.16f * age * (1.5f - 0.55f * age / 4) * (1 + i % 3 * 0.4f), -r * cos(p), 0.52f + 0.09f * age, on * (1 - off) * (1 - i / 19f) * 0.95f); }      // what the runners throw up
            for (int i = 0; i < 6; i++) { float q = frac(t * 0.2f + i / 6f), p = a + 0.2f - 0.7f * q, s = i % 2 == 0 ? 1 : -1; turn(i, 7 * q, i); put(m, LUMPS[i % 3], (ROUND + s * (0.8f + 0.9f * q)) * sin(p), 0.3f + 4.6f * q * (1 - q), -(ROUND + s * (0.8f + 0.9f * q)) * cos(p), 0.42f * (1 - off) * on * clamp((1 - q) * 4)); }
        }
        burst(m, 61, t, ROUND * sin(0.5f), 0.4f, -ROUND * cos(0.5f), 2.3f, 2.0f, 9, run + 1.2f, 9); if (t > 44) { float a = way(48) + 0.3f; burst(m, 63, t, ROUND * sin(a), 0.5f, -ROUND * cos(a), 2.4f, 2.2f, 9, t - 45, 11); }
        int n = m.places < 0 ? 3 : m.places;
        for (int i = -1; i < n; i++) {                                           // the bands on the feet, hers first
            float x = i < 0 ? 0 : m.places < 0 ? FRIENDS[i * 2] : m.place[i * 3], y = i < 0 || m.places < 0 ? 0 : m.place[i * 3 + 1], z = i < 0 ? 0 : m.places < 0 ? FRIENDS[i * 2 + 1] : m.place[i * 3 + 2], b = t - 18 - 1.6f * (i + 1), end = smooth((t - 52) / 7), sit = jump(b / 5); if (b <= 0 || end >= 1) continue;
            turn(i < 0 ? 0 : i * 1.1f, 0, 0); shine = 0.35f; lit = DRIFT; put(m, WinterModels.BAND, x, y + 0.9f * (1 - ease(b / 5)), z, 1.18f * sit, -99, 99, end); shine = 0; lit = SKY;
            burst(m, 70 + i, t, x, y + 0.2f, z, 0.9f, 0.9f, 4, b, 8); for (int j = 0; j < 3; j++) { float q = frac(t * 0.05f + j / 3f), a = j * 2.1f + i; bit(m, 3, x + 0.6f * sin(a), y + 0.3f + 1.6f * q, z + 0.6f * cos(a), 0.34f, a + t * 0.06f, alpha(WHITE, clamp(b / 4) * (1 - end) * 4 * q * (1 - q)), alpha(0xFF4FA0E0, clamp(b / 4) * (1 - end) * 4 * q * (1 - q))); }
        }
    }
    /** Where her left fist is, tick by tick: the whistle lies in it. */
    private static final float[] LIPS = {/*lips*/ 0.44f, 1.11f, 0.22f, 0.38f, 1.15f, 0.38f, 0.24f, 1.39f, 0.63f, 0.10f, 1.73f, 0.65f, 0.05f, 1.86f, 0.58f, 0.05f, 1.86f, 0.58f, 0.05f, 1.86f, 0.58f, 0.05f, 1.86f, 0.58f, 0.05f, 1.86f, 0.58f, 0.05f, 1.86f, 0.58f, 0.05f, 1.86f, 0.58f, 0.05f, 1.86f, 0.58f, 0.05f, 1.86f, 0.58f, 0.05f, 1.86f, 0.58f, 0.05f, 1.85f, 0.59f, 0.09f, 1.78f, 0.63f, 0.16f, 1.62f, 0.67f};
}
