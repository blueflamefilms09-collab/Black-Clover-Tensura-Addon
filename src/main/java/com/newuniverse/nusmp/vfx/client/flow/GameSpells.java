package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * Game Magic: boards, pieces, cards, tokens, rules and scores made of mana; blocky and playful, but it hurts.
 * A zone method that serves two effects of one page tells them apart by its radius (the small one stands on a foe, the large one round the caster; see rows.txt).
 */
final class GameSpells extends MagicArt {
    private static final String[] PAGES = {"game_board", "monster_toy", "temple_shuffle", "initiative", "dm_verdict", "trap_squares", "health_potion", "warp_tile",
        "button_mash", "skip_turn", "fog_of_war", "combo_chain", "loot_drop", "boss_arena", "random_encounter"};
    private static final int KIT = picture("magic_kit_game");
    private static final PaintFigure PIECES = new PaintFigure("game_pieces", KIT), FISH = new PaintFigure("game_fish", KIT), CHEST = new PaintFigure("game_chest", KIT), POTION = new PaintFigure("game_potion", KIT),
        GAVEL = new PaintFigure("game_gavel", KIT), STAMP = new PaintFigure("game_stamp", KIT), BUTTON = new PaintFigure("game_button", KIT), MINIS = new PaintFigure("game_minis", KIT), GLASS = new PaintFigure("game_hourglass", KIT);
    private static final int GOLD = 0xFFF2C43A, GOLDD = 0xFF7A4C08, SUN = 0xFFFFF6C8, IVORY = 0xFFFAF2D8, IVORYD = 0xFF8E8062, CRIM = 0xFFEC3440, CRIMD = 0xFF5E0814,
        NAVY = 0xFF3E349A, NAVYD = 0xFF120C34, GREEN = 0xFF52EC74, GREEND = 0xFF0C5A24, TEAL = 0xFF40CCBA, TEALD = 0xFF08444C, BLUE = 0xFF4288FF, BLUED = 0xFF0C2668,
        ORANGE = 0xFFFF8C20, STONE = 0xFF9A98AC, STONED = 0xFF34324A, PURPLE = 0xFFB45CFF, BLACK = 0xFF0C0814;
    /** Pixel signs: the width, then a row of bits for every line from the top. */
    private static final int[][] DIGIT = {{3, 7, 5, 5, 5, 7}, {3, 2, 6, 2, 2, 7}, {3, 7, 1, 7, 4, 7}, {3, 7, 1, 7, 1, 7}, {3, 5, 5, 7, 1, 1}, {3, 7, 4, 7, 1, 7}, {3, 7, 4, 7, 5, 7}, {3, 7, 1, 1, 1, 1}, {3, 7, 5, 7, 5, 7}, {3, 7, 5, 7, 1, 7}};
    private static final int[] BANG = {2, 3, 3, 3, 3, 3, 0, 3}, ASK = {5, 14, 17, 1, 6, 4, 0, 4}, CROSS = {5, 17, 10, 4, 10, 17}, HEART = {7, 54, 127, 127, 62, 28, 8}, PLUS = {5, 4, 4, 31, 4, 4},
        SKIP = {10, 0b1000100011, 0b1100110011, 0b1110111011, 0b1100110011, 0b1000100011}, BAN = {7, 28, 34, 101, 73, 83, 34, 28},
        CROWN = {7, 73, 73, 93, 127, 127}, SWAP = {7, 8, 12, 126, 0, 63, 24, 8}, D = {3, 6, 5, 5, 5, 6}, C = {3, 7, 4, 4, 4, 7};
    private static final float[] EYE = new float[10];

    @Override String[] pages() { return PAGES; }

    // ------------------------------------------------------------------ the shared pieces
    /** A pixel sign that faces you, with a dark edge; {@code s} one pixel. */
    private static void sign(MagicMesh m, int[] g, float x, float y, float z, float s, int col) {
        if (s < 0.008f) return;
        m.facing(x, y, z, EYE);
        int w = g[0], h = g.length - 1;
        for (int pass = 0; pass < 2; pass++) for (int r = 0; r < h; r++) for (int c = 0; c < w; c++) {
            if ((g[r + 1] >> (w - 1 - c) & 1) == 0) continue;
            float u = (c - (w - 1) * 0.5f) * s, v = ((h - 1) * 0.5f - r) * s, k = pass == 0 ? 0.86f * s : 0.52f * s, d = pass == 0 ? -0.4f * s : 0;
            int col2 = pass == 0 ? BLACK : r < h / 2 ? blend(col, 0xFFFFFFFF, 0.35f) : col;
            for (int i = 0; i < 4; i++) {
                float a = u + (i % 2 == 0 ? -k : k), b = v + (i < 2 ? -k : k);
                m.node(x + EYE[3] * a + EYE[6] * b + EYE[0] * d, y + EYE[4] * a + EYE[7] * b + EYE[1] * d, z + EYE[5] * a + EYE[8] * b + EYE[2] * d, 0.5f, 0.5f, col2);
            }
            m.net(MOON, false, 2);
        }
    }
    /** A number of at most two places. */
    private static void number(MagicMesh m, int n, float x, float y, float z, float s, int col) {
        if (n < 10) { sign(m, DIGIT[n], x, y, z, s, col); return; }
        m.facing(x, y, z, EYE);
        float ax = EYE[3] * s * 2.1f, az = EYE[5] * s * 2.1f;
        sign(m, DIGIT[n / 10 % 10], x - ax, y, z - az, s, col); sign(m, DIGIT[n % 10], x + ax, y, z + az, s, col);
    }
    /** A block: its middle, half sizes, turned by {@code yaw} round the upright. */
    private static void block(MagicMesh m, float x, float y, float z, float hx, float hy, float hz, float yaw, int dark, int light) {
        if (hx < 0.006f || hy < 0.004f) return;
        float c = cos(yaw), s = sin(yaw);
        box(m, x, y, z, c * hx, 0, s * hx, 0, hy, 0, -s * hz, 0, c * hz, dark, light, 1);
    }
    /** A see-through block (fog, light columns): only the faces that look at you. */
    private static void mist(MagicMesh m, float x, float y, float z, float hx, float hy, float hz, int col, float on) {
        if (on < 0.03f || hx < 0.01f || hy < 0.01f) return;
        for (int f = 0; f < 6; f++) {
            int g = f / 2; float d = f % 2 == 0 ? 1 : -1;
            if (((g == 0 ? m.eye(0) - x : g == 1 ? m.eye(1) - y : m.eye(2) - z) * d) <= (g == 0 ? hx : g == 1 ? hy : hz)) continue;
            int c = alpha(blend(col, g == 1 ? 0xFFFFFFFF : 0xFF000000, g == 1 ? 0.3f : g == 0 ? 0.25f : 0), on);
            for (int i = 0; i < 4; i++) {
                float a = i % 2 == 0 ? -1 : 1, b = i < 2 ? -1 : 1;
                m.node(x + (g == 0 ? d * hx : a * hx), y + (g == 1 ? d * hy : g == 0 ? b * hy : b * hy), z + (g == 2 ? d * hz : g == 0 ? a * hz : b * hz), 0.5f, 0.5f, c);
            }
            m.net(SOFT, false, 2);
        }
    }
    /** A flat square on the ground; {@code tip} turns it over round its own axis along z. {@code solid} false: see-through. */
    private static void tile(MagicMesh m, float x, float y, float z, float hx, float hz, float yaw, float tip, int col, boolean solid) {
        if (hx < 0.01f || col >>> 24 < 3) return;
        float c = cos(yaw), s = sin(yaw), ct = cos(tip), st = sin(tip);
        for (int i = 0; i < 4; i++) {
            float a = (i % 2 == 0 ? -hx : hx) * ct, b = i < 2 ? -hz : hz, up = (i % 2 == 0 ? -hx : hx) * st;
            m.node(x + c * a - s * b, y + up, z + s * a + c * b, 0.5f, 0.5f, col);
        }
        m.net(solid ? MOON : SOFT, false, 2);
    }
    /** A frame of four bars lying flat: a square shock wave. */
    private static void square(MagicMesh m, float x, float y, float z, float r, float bar, float high, float yaw, int dark, int light) {
        float c = cos(yaw), s = sin(yaw);
        for (int k = 0; k < 2; k++) for (int d = -1; d < 2; d += 2) {
            float ox = k == 0 ? c * r * d : -s * r * d, oz = k == 0 ? s * r * d : c * r * d;
            block(m, x + ox, y, z + oz, k == 0 ? bar : r + bar, high, k == 0 ? r + bar : bar, yaw, dark, light);
        }
    }
    /** A standing square frame across the x axis: a gate you fly through. */
    private static void gate(MagicMesh m, float x, float y, float z, float r, float bar, float roll, int dark, int light) {
        float c = cos(roll), s = sin(roll);
        for (int k = 0; k < 4; k++) {
            float a = k * PI / 2 + roll, ca = cos(a), sa = sin(a);
            box(m, x, y + ca * r, z + sa * r, bar, 0, 0, 0, ca * bar, sa * bar, 0, -sa * (r + bar), ca * (r + bar), dark, light, 1);
        }
    }
    /** A square frame that faces you, turned by {@code roll}: the press of a button, seen from anywhere. */
    private static void frame(MagicMesh m, float x, float y, float z, float r, float bar, float roll, int col) {
        if (bar < 0.008f) return;
        m.facing(x, y, z, EYE);
        for (int k = 0; k < 4; k++) {
            float a = k * PI / 2 + roll, b = a + PI / 2;
            for (int i = 0; i < 4; i++) {
                float g = i % 2 == 0 ? a : b, q = (i < 2 ? r - bar : r + bar) * 1.41f, u = cos(g) * q, v = sin(g) * q;
                m.node(x + EYE[3] * u + EYE[6] * v, y + EYE[4] * u + EYE[7] * v, z + EYE[5] * u + EYE[8] * v, 0.5f, 0.5f, k % 2 == 0 ? col : blend(col, 0xFF000000, 0.25f));
            }
            m.net(MOON, false, 2);
        }
    }
    /** Little cubes thrown out from a point, falling; {@code f} 0..1. */
    private static void voxels(MagicMesh m, float x, float y, float z, float reach, float f, int n, int salt, float s, int dark, int light) {
        if (f <= 0 || f >= 1) return;
        for (int i = 0; i < n; i++) {
            float a = TAU * (i + rnd(i, salt)) / n, q = reach * (0.4f + 0.6f * rnd(i, salt + 1)) * ease(f), up = (1.4f + 2.2f * rnd(i, salt + 2)) * f - 2.6f * f * f, h = s * (0.6f + 0.6f * rnd(i, salt + 3)) * (1 - smooth((f - 0.6f) / 0.4f));
            block(m, x + cos(a) * q, Math.max(h, y + up), z + sin(a) * q, h, h, h, a + f * 5, i % 3 == 0 ? CRIMD : dark, i % 3 == 0 ? CRIM : light);
        }
    }

    // ------------------------------------------------------------------ on the ground and round the caster
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        switch (spell) {
            case 0 -> board(m, t, dur, r >= 13.9f ? 16 : r);
            case 1 -> monster(m, t, dur, r);
            case 2 -> { if (r > 3.5f) shuffle(m, t, dur, r); else moved(m, t, dur, r / 1.56f); }
            case 3 -> { if (r > 3.5f) first(m, t, dur, r); else lostTurn(m, t, dur, r / 1.5f); }
            case 4 -> { if (r > 3.5f) gavel(m, t, dur, r); else verdict(m, t, dur, r / 1.6f); }
            case 5 -> { if (r > 3.5f) hide(m, t, dur, r); else sprung(m, t, dur, r / 1.9f); }
            case 6 -> potion(m, t, dur, r);
            case 10 -> fog(m, t, dur, r);
            case 12 -> loot(m, t, dur, r);
            case 13 -> arena(m, t, dur, r);
            case 14 -> encounter(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }

    /** Game Board: the squares flip up from the middle, a gold grid and a raised rim, pieces drop into their places; every ten seconds the saving throws run over it. */
    private void board(MagicMesh m, float t, float dur, float R) {
        float open = ease(t / 22) * R + 0.4f, shut = 1 - smooth((t - dur + 24) / 22), reach = open * shut, cell = R / 8, phase = t % 200, roll = t > 40 && phase < 34 ? phase / 26 * R : -9;
        for (int i = -8; i < 8; i++) for (int k = -8; k < 8; k++) {
            float x = (i + 0.5f) * cell, z = (k + 0.5f) * cell, d = (float) Math.sqrt(x * x + z * z);
            if (d > R - 0.5f || d > reach) continue;
            float f = clamp((reach - d) / 3), flash = clamp(1 - Math.abs(d - roll) / 2.2f);
            boolean dark = (i + k & 1) == 0;
            if (flash > 0.1f) tile(m, x, 0.06f + 0.5f * flash, z, cell * 0.46f, cell * 0.46f, 0, 0, dark ? GREEN : CRIM, true);
            else if (dark) tile(m, x, 0.05f + (1 - f) * 0.7f, z, cell * 0.47f, cell * 0.47f, 0, (1 - f) * PI, f < 0.95f ? GOLD : 0xB4241A66, f < 0.95f);
            else if (f < 1) tile(m, x, 0.05f + (1 - f) * 0.7f, z, cell * 0.47f, cell * 0.47f, 0, (1 - f) * PI, IVORY, true);
        }
        for (int i = -7; i < 8; i++) {                                                      // the grid
            float o = i * cell, half = (float) Math.sqrt(Math.max(0, Math.min(reach, R) * Math.min(reach, R) - o * o));
            if (half < 0.3f) continue;
            tile(m, o, 0.07f, 0, 0.055f, half, 0, 0, GOLD, true); tile(m, 0, 0.072f, o, half, 0.055f, 0, 0, GOLD, true);
        }
        float rim = Math.min(reach, R);
        for (int i = 0, n = rim > 1 ? m.some(40, 20) : 0; i < n; i++) {                      // the frame of the board
            float a = i * TAU / n;
            block(m, cos(a) * rim, 0.16f, sin(a) * rim, 0.22f, 0.16f, PI * rim / n * 1.02f, a, i % 2 == 0 ? GOLDD : NAVYD, i % 2 == 0 ? GOLD : NAVY);
        }
        if (roll > 0 && roll < R + 1) m.wave(0, 0.3f, 0, 0, 1, 0, Math.min(R, roll), 0.3f, 0xA0F2C43A);
        for (int i = 0; i < 12; i++) {                                                       // the pieces take their places
            boolean outer = i < 8; float a = outer ? i * TAU / 8 + 0.39f : (i - 8) * TAU / 4 + 0.05f, q = outer ? R - 1.7f : R * 0.46f, g = clamp((t - 8 - i * 1.6f) / 9), gone = 1 - smooth((t - dur + 26 + i) / 9);
            if (g <= 0 || gone <= 0.02f) continue;
            float fall = (1 - g * g) * 6, hop = clamp(1 - Math.abs(q - roll) / 3) * 0.9f, y = fall + hop + 0.05f, s = (outer ? 0.135f : 0.085f) * gone, x = cos(a) * q, z = sin(a) * q;
            int joint = (outer ? i % 4 == 0 ? 3 : i % 4 == 1 ? 2 : i % 4 == 2 ? 1 : 3 : 0) * 2 + i % 2;
            tile(m, x, 0.09f, z, outer ? 1.05f : 0.7f, outer ? 1.05f : 0.7f, a, 0, i % 2 == 0 ? GOLD : CRIM, true);
            PaintFigure.rest(); PaintFigure.bend(joint, 0, -a - PI / 2, 0);
            PIECES.part(m, joint, x, y, z, s);
            float land = (t - 17 - i * 1.6f) / 10;
            if (land > 0 && land < 1) square(m, x, 0.12f, z, 0.7f + 1.1f * ease(land), 0.07f * (1 - land), 0.04f, a, GOLDD, SUN);
        }
    }

    /** Monster Toy: the lid of a toy box bursts open, a wind-up monster fish leaps out jaws first, building blocks fly, and it dives back as the piece stands up. */
    private void monster(MagicMesh m, float t, float dur, float r) {
        float e = clamp(t / dur), k = r / 3, on = smooth(t / 3) * (1 - smooth((e - 0.82f) / 0.18f));
        tile(m, 0, 0.04f, 0, 1.5f * k * on, 1.5f * k * on, 0, 0, NAVYD, true);
        float lift = ease(t / 8);
        for (int i = 0; i < 4; i++) {                                                        // the four flaps of the box
            float a = i * PI / 2, hi = lift * 2.2f, x = cos(a), z = sin(a), px = x * (1.5f * k + 0.75f * k * cos(hi)), pz = z * (1.5f * k + 0.75f * k * cos(hi));
            box(m, x * 1.55f * k + x * 0.75f * k * -cos(hi) * on, 0.75f * k * sin(hi) * on + 0.06f, z * 1.55f * k + z * 0.75f * k * -cos(hi) * on,
                x * 0.75f * k * -cos(hi) * on, 0.75f * k * sin(hi) * on, z * 0.75f * k * -cos(hi) * on, -z * 1.45f * k * on, 0, x * 1.45f * k * on,
                x * 0.08f * sin(hi), 0.08f * cos(hi), z * 0.08f * sin(hi), i % 2 == 0 ? CRIMD : BLUED, i % 2 == 0 ? CRIM : BLUE, 1);
        }
        square(m, 0, 0.12f, 0, 1.55f * k * on, 0.14f * on, 0.1f, 0, GOLDD, GOLD);
        float f = clamp((t - 3) / (dur * 0.74f));
        if (f > 0 && f < 1) {
            float z = mix(-3.0f, 3.0f, f) * k, y = -1.4f * k + 6.0f * k * sin(PI * f), tip = -cos(PI * f) * 0.6f;
            PaintFigure.rest();
            PaintFigure.bend(1, 0.15f + 0.75f * (float) Math.abs(sin(t * 0.55f)), 0, 0);
            PaintFigure.bend(2, 0, 0.45f * sin(t * 0.8f), 0); PaintFigure.bend(3, 0, 0.6f * sin(t * 0.8f - 1), 0);
            PaintFigure.bend(4, 0, t * 0.7f, 0); PaintFigure.bend(5, 0, 0, 0.5f * sin(t * 0.9f)); PaintFigure.bend(6, 0, 0, -0.5f * sin(t * 0.9f)); PaintFigure.bend(7, 0.3f * sin(t * 0.6f), 0, 0);
            FISH.draw(m, 0, Math.max(-0.4f, y), z, 0.165f * k * smooth(f * 7) * (1 - smooth((f - 0.82f) / 0.18f)), 0, tip, -0.05f - Math.max(-0.4f, y), 99, 0.3f, 0xFFFFFFFF);
        }
        for (int i = 0, n = m.some(9, 6); i < n; i++) {                                      // toy bricks thrown up, studs and all
            float g = clamp((t - 2 - i % 4) / (dur * 0.7f)); if (g <= 0 || g >= 1) continue;
            float a = TAU * i / n + 0.4f, q = (1.8f + 2.4f * rnd(i, 3)) * k * ease(g), y = Math.max(0.18f, (3 + 3 * rnd(i, 5)) * k * g * (1 - g)), s = 0.24f * k * (1 - smooth((g - 0.75f) / 0.25f));
            int d = i % 4 == 0 ? CRIMD : i % 4 == 1 ? BLUED : i % 4 == 2 ? GOLDD : GREEND, l = i % 4 == 0 ? CRIM : i % 4 == 1 ? BLUE : i % 4 == 2 ? GOLD : GREEN;
            block(m, cos(a) * q, y, sin(a) * q, s * 1.4f, s, s, a + g * 6, d, l);
            block(m, cos(a) * q, y + s * 1.35f, sin(a) * q, s * 0.5f, s * 0.35f, s * 0.5f, a + g * 6, d, l);
        }
        m.light(0, 0.4f, 0, 2.2f * k, GOLD, on * (1 - e));
        square(m, 0, 0.1f, 0, 3.4f * k * ease((t - 16) / 10), 0.1f * (1 - smooth((t - 18) / 12)), 0.05f, 0, GOLDD, SUN);
    }

    /** Temple Shuffle, round the caster: the temple's columns change places and its floor slabs slide from square to square. */
    private void shuffle(MagicMesh m, float t, float dur, float R) {
        float on = smooth(t / 6) * (1 - smooth((t - dur + 8) / 8)), q = R * 0.86f;
        for (int i = 0; i < 4; i++) {                                                        // four columns, two jumps of a quarter turn
            float go = smooth((t - 6) / 9) + smooth((t - 19) / 9), a = i * PI / 2 + PI / 4 + go * PI / 2 * (i % 2 == 0 ? 1 : -1), hop = sin(PI * frac(go)) * 1.2f, x = cos(a) * q, z = sin(a) * q, s = on, y = hop;
            block(m, x, y + 0.2f * s, z, 0.62f * s, 0.2f * s, 0.62f * s, a, STONED, STONE);
            block(m, x, y + 1.5f * s, z, 0.34f * s, 1.15f * s, 0.34f * s, a, TEALD, TEAL);
            for (int k = 0; k < 3; k++) block(m, x, y + (0.75f + 0.75f * k) * s, z, 0.39f * s, 0.07f * s, 0.39f * s, a, GOLDD, GOLD);
            block(m, x, y + 2.8f * s, z, 0.55f * s, 0.18f * s, 0.55f * s, a, STONED, STONE);
            block(m, x, y + 3.12f * s, z, 0.24f * s, 0.16f * s, 0.24f * s, a + t * 0.2f, GOLDD, SUN);
            if (hop > 0.15f) m.streak(SOFT, true, x, y, z, 0, -y, 0, 0.4f, alpha(TEAL, 0.8f), alpha(TEAL, 0));
        }
        for (int ring = 0; ring < 2; ring++) {
            int n = ring == 0 ? 7 : 11; float d = ring == 0 ? R * 0.42f : R * 0.68f, step = t / 7, slid = (float) Math.floor(step) + smooth(frac(step) * 1.8f);
            for (int i = 0; i < n - 1; i++) {                                                // one square is always free
                float a = TAU / n * (i + slid * (ring == 0 ? 1 : -1)), x = cos(a) * d, z = sin(a) * d, s = 0.58f * on;
                block(m, x, 0.14f, z, s, 0.1f, s, a, i % 2 == 0 ? TEALD : STONED, i % 2 == 0 ? TEAL : STONE);
                tile(m, x, 0.25f, z, s * 0.45f, s * 0.45f, a + PI / 4, 0, GOLD, true);
            }
        }
        sign(m, SWAP, q * 0.9f * cos(0.5f), 3.7f, q * 0.9f * sin(0.5f), 0.17f * on, TEAL); sign(m, SWAP, q * 0.9f * cos(-0.5f), 3.7f, q * 0.9f * sin(-0.5f), 0.17f * on, GOLD);
        m.wave(0, 0.3f, 0, 0, 1, 0, R, clamp(t / 14), 0xC040CCBA);
    }
    /** A piece that is moved: temple slabs close round its square, spin once and burst into blocks. */
    private void moved(MagicMesh m, float t, float dur, float k) {
        float e = clamp(t / dur), in = ease(t / 5), shut = 1 - smooth((e - 0.55f) / 0.25f);
        tile(m, 0, 0.05f, 0, 1.5f * k * shut, 1.5f * k * shut, e * 3, 0, TEAL, true);
        tile(m, 0, 0.07f, 0, 0.9f * k * shut, 0.9f * k * shut, -e * 3, 0, NAVYD, true);
        for (int i = 0; i < 4; i++) {
            float a = i * PI / 2 + e * 5, d = mix(3.0f, 1.55f, in) * k, h = (1.75f + 0.25f * (i % 2)) * k * shut, x = cos(a) * d, z = sin(a) * d;
            block(m, x, h + 0.1f, z, 0.17f * k, h, 0.75f * k * shut, a, i % 2 == 0 ? TEALD : STONED, i % 2 == 0 ? TEAL : STONE);
            block(m, x * 1.12f, h + 0.1f, z * 1.12f, 0.03f, h * 0.45f, 0.25f * k * shut, a, GOLDD, GOLD);
        }
        voxels(m, 0, 0.8f, 0, 2.4f * k, (e - 0.55f) / 0.45f, m.some(12, 6), 5, 0.17f * k, TEALD, TEAL);
        sign(m, SWAP, 0, 4.4f * k, 0, 0.28f * k * smooth(t / 3) * (1 - smooth((e - 0.8f) / 0.2f)), GOLD);
    }

    /** Initiative: the turn order is dealt round you, your card flips to the front, a crown over your head: you move first. */
    private void first(MagicMesh m, float t, float dur, float R) {
        float on = 1 - smooth((t - dur + 7) / 7);
        for (int i = 0; i < 5; i++) {
            float a = (i == 0 ? 0 : i == 1 ? -0.55f : i == 2 ? 0.55f : i == 3 ? -1.1f : 1.1f), g = ease((t - i * 2.2f) / 7), d = R * (i == 0 ? 0.98f : 0.86f), x = cos(a) * d, z = sin(a) * d;
            float h = (i == 0 ? 1.05f : 1.1f) * g * on, w = h * 0.66f, y = h + 0.15f + (i == 0 ? 2.1f * smooth((t - 4) / 6) : 0), turn = a + (1 - g) * 5;
            block(m, x, y, z, 0.07f, h, w, turn, i == 0 ? GOLDD : NAVYD, i == 0 ? GOLD : NAVY);
            block(m, x - 0.09f * cos(turn), y, z - 0.09f * sin(turn), 0.02f, h * 0.84f, w * 0.8f, turn, i == 0 ? CRIMD : IVORYD, i == 0 ? CRIM : IVORY);
            if (h > 0.2f) sign(m, DIGIT[i + 1], x - 0.2f * cos(a), y, z - 0.2f * sin(a), h * 0.2f, i == 0 ? SUN : NAVY);
        }
        float g = ease((t - 6) / 8) * on;
        sign(m, CROWN, 4.6f, 5.0f, 0, 0.2f * g, GOLD);
        m.light(4.6f, 5.0f, 0, 1.4f, GOLD, g);
        for (int i = 0; i < 8; i++) {                                                        // the arrows of haste run forward on both sides
            float f = frac(t / 12 + i / 8f), x = mix(-2.5f, 3.5f, f), z = (i % 2 == 0 ? -1.8f : 1.8f), s = 0.6f * sin(PI * f) * on;
            for (int d = -1; d < 2; d += 2) block(m, x, 0.12f, z + d * s * 0.45f, s * 0.75f, 0.05f, s * 0.14f, -d * 0.75f, GOLDD, SUN);
        }
        square(m, 0, 0.1f, 0, R * ease(t / 14), 0.12f * (1 - smooth((t - 8) / 14)), 0.05f, 0, GOLDD, GOLD);
    }
    /** A beaten foe loses the turn: an hourglass turns over its head, red cards with a ban on them ring it in. */
    private void lostTurn(MagicMesh m, float t, float dur, float k) {
        float on = smooth(t / 3) * (1 - smooth((t - dur + 7) / 7));
        PaintFigure.rest();
        GLASS.draw(m, 0, 3.8f * k, 0, 0.085f * k * on, t * 0.05f, PI * smooth((t - 6) / 10), -99, 99, 0.1f, 0xFFFFFFFF);
        for (int i = 0; i < 4; i++) {
            float a = i * PI / 2 + t * 0.06f, d = mix(3.2f, 1.75f, ease(t / 6)) * k, x = cos(a) * d, z = sin(a) * d, h = 1.05f * k * on;
            block(m, x, h + 0.2f, z, 0.05f, h, h * 0.7f, a, CRIMD, CRIM);
            sign(m, BAN, x * 1.09f, h + 0.2f, z * 1.09f, h * 0.15f, IVORY);
        }
        square(m, 0, 0.07f, 0, 2.0f * k * on, 0.16f * k, 0.05f, PI / 4, CRIMD, CRIM);
        sign(m, CROSS, 0, 1.5f, 0, 0.52f * k * span(t, 7, 10, 16, 22), CRIM);
    }

    /** Dungeon Master's Verdict, at the caster: a great gavel swings across from the side onto its block, the ruling runs out over the board. */
    private void gavel(MagicMesh m, float t, float dur, float R) {
        float on = smooth(t / 2.5f) * (1 - smooth((t - dur + 8) / 8)), s = 0.12f * on, x = 4.2f, pz = 5.7f, bz = pz - 29 * 0.12f;
        float swing = t < 4 ? mix(0.3f, -0.45f, t / 4) : t < 8 ? mix(-0.45f, 1.57f, (t - 4) / 4 * (t - 4) / 4) : 1.57f - 0.3f * sin(PI * clamp((t - 8) / 7));
        PaintFigure.rest();
        GAVEL.part(m, 1, x, 0, bz, s);
        PaintFigure.bend(1, 0, 0, 0);
        gavelAlone(m, x, 1.25f, pz, s, swing);
        float hit = t - 8;
        if (hit > 0) {
            float f = hit / 16;
            if (f < 1) {
                square(m, x, 0.14f, bz, 1.0f + R * 0.75f * ease(f), 0.24f * (1 - f), 0.1f, PI / 4, GOLDD, SUN);
                square(m, x, 0.1f, bz, 0.5f + R * 0.5f * ease(f), 0.17f * (1 - f), 0.06f, 0, CRIMD, CRIM);
                m.light(x, 0.9f, bz, 3.0f, GOLD, 1 - f);
                voxels(m, x, 0.3f, bz, 3.6f, f, m.some(14, 7), 11, 0.25f, GOLDD, GOLD);
            }
            float g = ease(hit / 6) * on, y = 4.3f;
            m.facing(x, y, 0, EYE);
            float ax = EYE[3] * 0.62f, az = EYE[5] * 0.62f;
            sign(m, D, x - 2.3f * ax, y, -2.3f * az, 0.22f * g, IVORY); sign(m, C, x - 0.9f * ax, y, -0.9f * az, 0.22f * g, IVORY);
            sign(m, DIGIT[1], x + 0.9f * ax, y, 0.9f * az, 0.3f * g, CRIM); sign(m, DIGIT[2], x + 2.5f * ax, y, 2.5f * az, 0.3f * g, CRIM);
        }
    }
    /** The gavel without its block, tipped over towards -z by {@code swing}. */
    private static void gavelAlone(MagicMesh m, float x, float y, float z, float s, float swing) {
        PaintFigure.rest(); PaintFigure.bend(0, -swing, 0, 0);
        GAVEL.part(m, 0, x, y, z, s);
    }
    /** A foe that fails its saving throw: the great seal drops out of the sky and stamps a red cross into the ground. */
    private void verdict(MagicMesh m, float t, float dur, float k) {
        float fall = clamp(t / 6), y = (1 - fall * fall) * 8 * k + 1.3f * k * smooth((t - 11) / 8), on = 1 - smooth((t - dur + 8) / 8), squash = t > 6 && t < 11 ? 1 + 0.12f * sin(PI * (t - 6) / 5) : 1;
        PaintFigure.rest();
        STAMP.draw(m, 0, y, 0, 0.098f * k * squash * on, t < 6 ? (6 - t) * 0.15f : 0, 0, -99, 99, 0.1f, 0xFFFFFFFF);
        if (t < 7) m.streak(SOFT, true, 0, y + 6 * k, 0, 0, -4 * k, 0, 1.1f * k, alpha(GOLD, 0), alpha(GOLD, 0.85f));
        if (t < 5.5f) return;
        float f = clamp((t - 5.5f) / 12), s = 0.55f * k * on;
        for (int i = 0; i < 5; i++) for (int j = -1; j < 2; j += 2) {
            if (i == 2 && j > 0) continue;
            float u = (i - 2) * s * 1.05f, v = i == 2 ? 0 : (i - 2) * j * s * 1.05f;
            block(m, u, 0.1f, v, s * 0.55f, 0.09f, s * 0.55f, 0, CRIMD, CRIM);
        }
        square(m, 0, 0.09f, 0, 1.9f * k * on * ease(f * 2), 0.1f * k, 0.07f, 0, GOLDD, GOLD);
        if (f < 1) {
            square(m, 0, 0.2f, 0, (1.3f + 1.6f * ease(f)) * k, 0.14f * (1 - f) * k, 0.07f, f, CRIMD, ORANGE);
            voxels(m, 0, 0.3f, 0, 2.6f * k, f, m.some(10, 5), 17, 0.17f * k, CRIMD, CRIM);
            for (int i = 0; i < 4; i++) { float a = i * PI / 2 + PI / 4; m.streak(SOFT, true, cos(a) * 1.5f * k, 0, sin(a) * 1.5f * k, 0, 4.5f * k * ease(f * 2), 0, 0.28f * k, alpha(CRIM, 1 - f), alpha(CRIM, 0)); }
        }
        sign(m, BANG, 0, y + 4.1f * k, 0, 0.22f * k * span(t, 6, 9, 14, 20), CRIM);
    }

    /** Trap Squares, at the cast: six spiked tiles are dealt out round you, turn face down and sink out of sight. */
    private void hide(MagicMesh m, float t, float dur, float R) {
        for (int i = 0; i < 6; i++) {
            float a = i * TAU / 6 + 0.52f, g = ease((t - i) / 9), d = R * 0.9f * g, flip = smooth((t - 17 - i) / 8), sink = smooth((t - 24 - i * 0.8f) / 8), x = cos(a) * d, z = sin(a) * d;
            if (g <= 0.02f || sink >= 1) continue;
            float s = 0.62f * (1 - sink * 0.7f), y = 0.18f + 1.7f * sin(PI * clamp((t - i) / 11)) + sin(PI * flip) * 0.8f - sink * 0.16f;
            if (flip < 0.5f) {
                block(m, x, y, z, s, 0.1f, s * cos(flip * PI) + 0.02f, a, CRIMD, CRIM);
                for (int k = 0; k < 4; k++) { float u = (k % 2 == 0 ? -0.5f : 0.5f) * s, v = (k < 2 ? -0.5f : 0.5f) * s * cos(flip * PI); point3(m, x + u * cos(a) - v * sin(a), y + 0.08f, z + u * sin(a) + v * cos(a), 0, 0.62f * s / 0.62f, 0, 0.14f, 0.14f, 0.05f, 1, 4, 0, STONED, IVORY, 1); }
            } else {
                block(m, x, y, z, s * (-cos(flip * PI)) + 0.02f, 0.1f, s, a, NAVYD, NAVY);
                sign(m, ASK, x, y + 0.75f, z, 0.11f * (1 - sink) * smooth((flip - 0.5f) * 4), GOLD);
            }
            if (sink > 0 && sink < 1) square(m, x, 0.08f, z, 0.7f + 0.6f * sink, 0.07f * (1 - sink), 0.04f, a, GOLDD, GOLD);
        }
        square(m, 0, 0.08f, 0, R * ease(t / 14), 0.08f * (1 - smooth((t - 10) / 12)), 0.04f, t * 0.04f, CRIMD, CRIM);
    }
    /** A sprung square: the tile jumps up, two rows of iron teeth snap shut round the foe and chains of mana cross over it. */
    private void sprung(MagicMesh m, float t, float dur, float k) {
        float on = 1 - smooth((t - dur + 7) / 7), up = ease(t / 3), snap = smooth((t - 2) / 4), bite = t > 6 ? 0.08f * sin((t - 6) * 2.2f) * clamp(1 - (t - 6) / 10) : 0;
        block(m, 0, 0.1f, 0, 1.75f * k * up * on, 0.1f, 1.75f * k * up * on, 0, CRIMD, CRIM);
        tile(m, 0, 0.22f, 0, 1.3f * k * up * on, 1.3f * k * up * on, 0, 0, NAVYD, true);
        for (int side = -1; side < 2; side += 2) {                                           // two jaws, hinged on the left and the right
            float lean = mix(1.5f, -0.4f + bite, snap), hx = side * 1.7f * k;
            float jx = hx + side * sin(lean) * 1.8f * k, jy = 0.2f + cos(lean) * 1.8f * k * on;
            box(m, (hx + jx) / 2, (0.2f + jy) / 2, 0, (jx - hx) / 2, (jy - 0.2f) / 2, 0, -(jy - 0.2f) * 0.08f, (jx - hx) * 0.08f, 0, 0, 0, 0.09f * k, STONED, STONE, on);
            for (int i = 0; i < 2; i++) box(m, (hx + jx) / 2, (0.2f + jy) / 2, (i * 2 - 1) * 1.35f * k, (jx - hx) / 2, (jy - 0.2f) / 2, 0, -(jy - 0.2f) * 0.1f, (jx - hx) * 0.1f, 0, 0, 0, 0.11f * k, STONED, STONE, on);
            block(m, jx, jy, 0, 0.14f * k, 0.14f * k, 1.45f * k * on, 0, STONED, STONE);
            for (int i = 0; i < 5; i++) { float z = (i - 2) * 0.62f * k; point3(m, jx, jy, z, -side * (i % 2 == 0 ? 0.95f : 0.55f) * k * on, (i % 2 == 0 ? 0.45f : -0.75f) * k * on, 0, 0.27f * k, 0.27f * k, 0.05f, 1, 4, 0.78f, IVORYD, 0xFFFFFFFF, 1); }
        }
        float c = smooth((t - 6) / 4) * on;
        for (int i = 0; i < 4; i++) {                                                        // chains of square links
            float a = i * PI / 2 + PI / 4;
            for (int q = 0; q < 5; q++) { float f = (q + 0.5f) / 5; if (f > c) break; block(m, cos(a) * mix(2.1f, 0.35f, f) * k, mix(0.2f, 1.5f, f) * k, sin(a) * mix(2.1f, 0.35f, f) * k, 0.12f * k, q % 2 == 0 ? 0.06f * k : 0.13f * k, 0.12f * k, a, GOLDD, GOLD); }
        }
        sign(m, BANG, 0, 3.9f * k, 0, 0.3f * k * smooth(t / 3) * on, CRIM);
        voxels(m, 0, 0.3f, 0, 2.2f * k, t / 14, m.some(10, 5), 23, 0.15f * k, STONED, STONE);
        if (t < 9) square(m, 0, 0.25f, 0, (1 + 1.6f * ease(t / 9)) * k, 0.12f * (1 - t / 9), 0.05f, 0, CRIMD, ORANGE);
    }

    /** Health Potion: a great bottle over you tips and pours, its splash runs out to your friends and hearts rise round you. */
    private void potion(MagicMesh m, float t, float dur, float R) {
        float on = smooth(t / 4) * (1 - smooth((t - dur + 7) / 7)), s = 0.135f * on, tip = 2.45f * smooth((t - 5) / 8) - 0.5f * sin(PI * clamp((t - 2) / 5)), cy = 3.6f + 0.25f * (1 - ease(t / 6)), h = 13 * s;
        PaintFigure.rest();
        if (tip > 1.2f) PaintFigure.bend(1, 0, 0, 0);
        POTION.draw(m, 2.9f, cy - h * cos(tip), -h * sin(tip), s, 0, tip, -99, 99, 0.1f, 0xFFFFFFFF);
        float flow = span(t, 9, 12, 22, 27) * on;
        if (flow > 0) for (int o = 0; o < 2; o++) {                                          // the stream
            for (int i = 0; i <= 12; i++) { float f = i / 12f, mx = 2.9f, my = cy + h * cos(tip), mz = h * sin(tip); m.point(mix(mx, 1.9f, f), mix(my, 0.15f, f * f), mix(mz, 1.3f, f) + 0.07f * sin(f * 9 - t * 0.9f), (o == 0 ? 0.36f : 0.17f) * flow * (1 + 0.5f * f), o == 0 ? 0xFFA00C3C : 0xFFFF6A90); }
            m.ribbon(SOFT, false, 0, 0.5f);
        }
        for (int i = 0, n = m.some(16, 8); i < n; i++) {                                     // the pour: it breaks into drops that fly out round you
            float f = clamp((t - 10 - i * 0.55f) / 11); if (f <= 0 || f >= 1) continue;
            float a = i * 2.4f, q = 1.3f + (1.0f + 1.5f * rnd(i, 3)) * f, y = Math.max(0.1f, cy - 0.3f - 3.2f * f * f), x = 2.9f * (1 - f) + cos(a) * q * f * 1.3f, z = sin(a) * q * f * 1.3f - 1.1f * s * 14 * (1 - f) * (tip / 2.45f), w = 0.17f * (1 - 0.4f * f);
            block(m, x, y, z, w, w * 1.3f, w, a, 0xFFA00C3C, 0xFFFF6A90);
        }
        float f = clamp((t - 14) / 14);
        if (f > 0 && f < 1) {
            square(m, 0, 0.12f, 0, R * ease(f), 0.2f * (1 - f), 0.08f, PI / 4, 0xFFA00C3C, 0xFFFF86A0);
            square(m, 0, 0.1f, 0, R * 0.62f * ease(f), 0.14f * (1 - f), 0.06f, 0, GREEND, GREEN);
            m.wave(0, 0.2f, 0, 0, 1, 0, R, f, 0xC0FF5A80);
        }
        for (int i = 0; i < 10; i++) {                                                       // hearts and crosses of healing rise
            float g = clamp((t - 12 - (i % 5) * 1.6f) / 20); if (g <= 0 || g >= 1) continue;
            float a = (i - 4.5f) * 0.42f, q = i % 2 == 0 ? 2.4f : 3.9f, y = 0.5f + 2.3f * ease(g), px = 0.08f * smooth(g * 5) * (1 - smooth((g - 0.75f) / 0.25f));
            sign(m, i % 2 == 0 ? HEART : PLUS, cos(a) * q, y, sin(a) * q, i % 2 == 0 ? px : px * 1.1f, i % 2 == 0 ? CRIM : GREEN);
        }
    }

    /** Fog of War: the map round you goes dark square by square and banks of blocky fog stand up on it, question marks over what cannot be seen. */
    private void fog(MagicMesh m, float t, float dur, float R) {
        float reach = R * ease(t / 14) + 0.3f, on = 1 - smooth((t - dur + 12) / 12), cell = R / 4;
        for (int i = -4; i < 4; i++) for (int k = -4; k < 4; k++) {
            float x = (i + 0.5f) * cell, z = (k + 0.5f) * cell, d = (float) Math.sqrt(x * x + z * z);
            if (d > R + 0.2f || d > reach) continue;
            float g = ease((reach - d) / 2.5f) * on;
            tile(m, x, 0.04f + 0.002f * (i + k & 1), z, cell * 0.5f * g, cell * 0.5f * g, 0, 0, (i + k & 1) == 0 ? 0xE81E2038 : 0xE82C3050, false);
            if (d < 1.8f) continue;                                                           // your own square stays clear
            int n = i * 9 + k + 50; float h = (d < 3.2f ? 0.14f : 0.2f + 0.16f * rnd(n, 2)) * g, drift = 0.18f * sin(t * 0.13f + n);
            mist(m, x + drift, h * 0.9f, z - drift, cell * 0.46f * g, h * 0.9f, cell * 0.46f * g, 0xFF5C6484, 0.5f * on);
            if (d > 3.2f && rnd(n, 4) > 0.3f) FlowSoft.puff(m, x - drift, 0.45f + 0.5f * rnd(n, 5) * g, z + drift, cell * (0.55f + 0.35f * rnd(n, 6)) * g, 0xFF3E4466, 0xFFC4CAE6, 0.85f * on, n, t);
        }
        for (int i = 0; i < 5; i++) {
            float a = i * TAU / 5 + 0.35f, g = span(t, 6 + i * 2, 11 + i * 2, dur - 12, dur - 4), q = R * 0.68f;
            sign(m, ASK, cos(a) * q, 2.9f + 0.2f * sin(t * 0.2f + i), sin(a) * q, 0.14f * g, IVORY);
        }
        square(m, 0, 0.1f, 0, reach, 0.11f * on, 0.06f, 0, NAVYD, STONE);
        if (t < 16) m.wave(0, 0.5f, 0, 0, 1, 0, R * 1.05f, t / 16, 0xD0A0A8D8);
    }

    /** Loot Drop: treasure chests slam down round you and burst open, coins and gems fountain out under beams of their rarity and stream back to you. */
    private void loot(MagicMesh m, float t, float dur, float R) {
        float on = 1 - smooth((t - dur + 7) / 7);
        for (int i = 0; i < 5; i++) {
            float a = i * TAU / 5, q = R * 0.9f, x = cos(a) * q, z = sin(a) * q, fall = clamp((t - i * 0.7f) / 5), y = (1 - fall * fall) * 3.5f, open = ease((t - 6 - i * 0.7f) / 4);
            PaintFigure.rest(); PaintFigure.bend(1, -2.0f * open, 0, 0);
            CHEST.draw(m, x, y, z, 0.068f * on * smooth(t / 2), (float) Math.atan2(-x, -z), 0, -99, 99, 0.1f, 0xFFFFFFFF);
            int beam = i % 3 == 0 ? GOLD : i % 3 == 1 ? PURPLE : BLUE;
            float b = open * (1 - smooth((t - 22) / 8));
            if (b > 0.05f) { m.streak(SOFT, true, x, 0.6f, z, 0, 3.4f * b, 0, 0.24f * b, alpha(beam, 0.9f), alpha(beam, 0)); mist(m, x, 0.7f + 1.0f * b, z, 0.06f * b, 1.0f * b, 0.06f * b, beam, 0.75f); }
            float land = (t - 5 - i * 0.7f) / 9;
            if (land > 0 && land < 1) square(m, x, 0.08f, z, 0.6f + 1.1f * ease(land), 0.09f * (1 - land), 0.04f, -a, GOLDD, GOLD);
            for (int c = 0, n = m.some(6, 3); c < n; c++) {                                  // the drops
                float f = clamp((t - 7 - i * 0.7f - c * 0.6f) / 20); if (f <= 0 || f >= 1) continue;
                float u = clamp(f / 0.55f), home = smooth((f - 0.55f) / 0.45f), an = a + c * TAU / 6, px = x + cos(an) * 0.9f * u, pz = z + sin(an) * 0.9f * u, py = 0.8f + 1.7f * sin(PI * 0.62f * u) - 0.3f * u;
                px = mix(px, 0, home); pz = mix(pz, 0, home); py = mix(py, 0.9f, home);
                float s = 0.14f * smooth(f * 8) * (1 - smooth((home - 0.8f) / 0.2f));
                if (c % 3 == 0) { point3(m, px, py, pz, 0, s * 1.9f, 0, s, 0.001f, 0.02f, 1, 4, t * 0.3f + c, GREEND, GREEN, 1); point3(m, px, py, pz, 0, -s * 1.9f, 0, s, 0.001f, 0.02f, 1, 4, t * 0.3f + c, GREEND, GREEN, 1); }
                else { float yaw = t * 0.45f + c * 2; block(m, px, py, pz, s * 1.05f, s * 0.6f, s * 0.28f, yaw, GOLDD, GOLD); block(m, px, py, pz, s * 0.6f, s * 1.05f, s * 0.26f, yaw, GOLDD, GOLD); block(m, px, py, pz, s * 0.3f, s * 0.55f, s * 0.34f, yaw, GOLD, SUN); }
            }
        }
        float g = span(t, 20, 25, dur - 6, dur);
        sign(m, HEART, 0, 3.0f, 0, 0.13f * g, CRIM); m.light(0, 3.0f, 0, 1.2f, 0xFFFF6A80, g);
        if (t < 14) square(m, 0, 0.14f, 0, R * ease(t / 14), 0.14f * (1 - t / 14), 0.07f, PI / 4, GOLDD, SUN);
    }

    /** Boss Arena: pillars and iron bars rise and lock the ring, the boss's health bar hangs over it and drains, the floor strikes every half second. */
    private void arena(MagicMesh m, float t, float dur, float R) {
        float up = ease(t / 9), down = 1 - smooth((t - dur + 9) / 9), k = up * down, beat = frac(t / 10);
        for (int i = -5; i < 5; i++) for (int j = -5; j < 5; j++) {                          // the floor
            float c = R / 5, x = (i + 0.5f) * c, z = (j + 0.5f) * c, d = (float) Math.sqrt(x * x + z * z);
            if (d > R - 0.4f || (i + j & 1) != 0) continue;
            float hit = clamp(1 - Math.abs(d - R * beat * 1.5f) / 1.3f) * (t > 8 ? 1 : 0);
            tile(m, x, 0.05f + 0.12f * hit, z, c * 0.49f * k, c * 0.49f * k, 0, 0, hit > 0.45f ? CRIM : 0xC8401428, hit > 0.45f);
        }
        for (int i = 0; i < 8; i++) {
            float a = i * TAU / 8 + PI / 8, x = cos(a) * R, z = sin(a) * R, h = k;
            block(m, x, 0.3f * h, z, 0.55f, 0.3f * h, 0.55f, a, STONED, STONE);
            block(m, x, 1.6f * h, z, 0.36f, 1.1f * h, 0.36f, a, BLACK, STONE);
            block(m, x, 2.85f * h, z, 0.55f, 0.17f * h, 0.55f, a, STONED, STONE);
            block(m, x, 3.12f * h, z, 0.28f * h, 0.14f * h, 0.28f * h, a, CRIMD, CRIM);
            if (h > 0.6f) { m.streak(FLAME, true, x, 3.25f * h, z, 0.1f * sin(t * 0.6f + i), 0.85f * h, 0, 0.3f * h, alpha(ORANGE, 0.95f), alpha(CRIM, 0.2f)); m.light(x, 3.4f * h, z, 0.55f, ORANGE, h); }
            float b = a + TAU / 16, half = R * sin(PI / 8), mid = R * cos(PI / 8), mx = cos(b) * mid, mz = sin(b) * mid, ax = -sin(b), az = cos(b);
            for (int q = -2; q <= 2; q++) {                                                  // the bars come up one after another
                float rise = ease((t - 2 - (q + 2) * 0.8f) / 7) * down, o = q * half / 3.2f;
                if (rise < 0.05f) continue;
                block(m, mx + ax * o, 1.05f * rise, mz + az * o, 0.07f, 1.05f * rise, 0.07f, b, BLACK, STONE);
                point3(m, mx + ax * o, 2.05f * rise, mz + az * o, 0, 0.4f * rise, 0, 0.12f, 0.12f, 0.05f, 1, 4, b, GOLDD, GOLD, 1);
            }
            for (int q = 0; q < 2; q++) block(m, mx, (0.55f + q * 1.05f) * k, mz, 0.06f, 0.07f, half * 0.95f * k, b, STONED, STONE);
        }
        for (int i = 0; i < 2; i++) {                                                        // the health bar of the boss, facing you
            float y = 5.0f, w = R * 0.52f * ease((t - 4) / 8) * down, left = clamp(1 - (t - 10) / (dur - 22));
            if (w < 0.1f) break;
            m.facing(0, y, 0, EYE);
            float d = i == 0 ? -0.05f : 0.05f, ww = i == 0 ? w + 0.14f : (w - 0.02f) * left, hh = i == 0 ? 0.34f : 0.22f, mid = i == 0 ? 0 : -w * (1 - left);
            for (int q = 0; q < 4; q++) {
                float u = mid + (q % 2 == 0 ? -ww : ww), v = q < 2 ? -hh : hh;
                m.node(EYE[3] * u + EYE[6] * v + EYE[0] * d, y + EYE[4] * u + EYE[7] * v + EYE[1] * d, EYE[5] * u + EYE[8] * v + EYE[2] * d, 0.5f, 0.5f, i == 0 ? BLACK : q < 2 ? CRIMD : CRIM);
            }
            m.net(MOON, false, 2);
        }
        sign(m, CROWN, 0, 5.9f, 0, 0.14f * ease((t - 6) / 6) * down, IVORY);
        if (t > 6 && t < dur - 8) square(m, 0, 0.14f, 0, R * 0.92f * ease(beat * 1.5f), 0.12f * (1 - beat), 0.06f, 0, CRIMD, ORANGE);
    }

    /** Random Encounter: a game board opens underfoot, the table's monsters pop up on their stands, and the numbers roll over their heads. */
    private void encounter(MagicMesh m, float t, float dur, float R) {
        float reach = R * ease(t / 9) + 0.3f, on = 1 - smooth((t - dur + 7) / 7);
        for (int i = -4; i < 4; i++) for (int k = -4; k < 4; k++) {
            float c = R / 4, x = (i + 0.5f) * c, z = (k + 0.5f) * c, d = (float) Math.sqrt(x * x + z * z);
            if (d > R + 0.2f || d > reach) continue;
            float f = clamp((reach - d) / 2);
            tile(m, x, 0.05f + (1 - f) * 0.8f, z, c * 0.47f * on, c * 0.47f * on, 0, (1 - f) * PI, (i + k & 1) == 0 ? 0xFF2E7A34 : 0xFFD8BC78, true);
        }
        square(m, 0, 0.14f, 0, Math.min(reach, R) * on, 0.16f, 0.12f, 0, GOLDD, GOLD);
        for (int i = 0; i < 6; i++) {
            float a = i * TAU / 6 + 0.26f, q = R * 0.66f, x = cos(a) * q, z = sin(a) * q, g = clamp((t - 4 - i * 1.2f) / 7), pop = g < 1 ? sin(PI * g) * 0.9f : 0, s = 0.125f * smooth(g * 2.5f) * on;
            if (g <= 0) continue;
            PaintFigure.rest(); PaintFigure.bend(i % 3, 0, (float) Math.atan2(-x, -z), 0);
            MINIS.part(m, i % 3, x, 0.1f + pop, z, s);
            int roll = 1 + (int) (rnd((int) (t / 2.5f) + i * 7, 9) * 19.99f);
            number(m, roll, x, 4.4f + pop, z, 0.17f * smooth(g * 2) * on, i % 2 == 0 ? GOLD : IVORY);
            voxels(m, x, 0.2f, z, 1.1f, (t - 4 - i * 1.2f) / 12, 5, 30 + i, 0.12f, GREEND, GREEN);
        }
        float g = ease(t / 5) * on;
        sign(m, BANG, 0, 5.6f + 0.3f * sin(t * 0.4f), 0, 0.36f * g, CRIM);
        if (t > 3 && t < 18) m.wave(0, 0.4f, 0, 0, 1, 0, R, (t - 3) / 15, 0xC0F2C43A);
    }

    // ------------------------------------------------------------------ from the hand
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        switch (spell) {
            case 7 -> warp(m, t, dur, len, p);
            case 8 -> button(m, t, dur, len, p);
            case 9 -> skip(m, t, dur, len, p);
            case 11 -> combo(m, t, dur, len, p, OwnEye.arrived(m, len) ? len + 1.6f : 0);      // who dashed sees the hits run on ahead
            default -> { return false; }
        }
        return true;
    }

    /** Warp Tile: an arrow tile flashes where you stood, square gates of light open along the way and the tile you land on puts you together again. */
    private void warp(MagicMesh m, float t, float dur, float len, float p) {
        float e = clamp(t / dur), on = 1 - smooth((e - 0.75f) / 0.25f), g = ease(t / 4);
        for (int end = 0; end < 2; end++) {
            float x = end * len, s = 1.5f * p * (end == 0 ? ease(t / 3) : ease((t - 2) / 3)) * on;
            if (s <= 0.02f) continue;
            block(m, x, -0.94f, 0, s, 0.06f, s, 0, NAVYD, NAVY);
            square(m, x, -0.86f, 0, s, 0.1f, 0.06f, 0, GOLDD, GOLD);
            for (int i = 0; i < 2; i++) for (int d = -1; d < 2; d += 2) {                    // the arrows on the tile point the way
                float o = (i - 0.5f) * s * 0.7f + 0.3f * s * frac(t / 7);
                block(m, x + o, -0.82f, d * s * 0.28f, s * 0.38f, 0.03f, s * 0.09f, -d * 0.72f, CRIMD, ORANGE);
            }
            for (int i = 0, n = m.some(10, 5); i < n; i++) {                                  // the one who leaves flies apart into squares; the one who lands is built from them
                float f = clamp((t - (end == 0 ? 0 : 3) - rnd(i, end) * 3) / 12); if (f <= 0 || f >= 1) continue;
                float a = i * TAU / n, q = end == 0 ? 0.3f + 1.1f * f : 2.4f - 1.0f * f, y = end == 0 ? -0.6f + 3.0f * rnd(i, 4) * f : mix(1.8f * rnd(i, 4), -0.7f, f), h = 0.16f * p * sin(PI * f);
                block(m, x + cos(a) * q, y, sin(a) * q, h, h, h, a + f * 4, end == 0 ? BLUED : GOLDD, end == 0 ? BLUE : SUN);
            }
            if (t < 12) m.streak(SOFT, true, x, -0.9f, 0, 0, 3.5f * (1 - t / 12), 0, 0.8f * p, alpha(end == 0 ? BLUE : GOLD, 0.8f * (1 - t / 12)), alpha(GOLD, 0));
        }
        for (int i = 0; i < 3; i++) {
            float f = (i + 0.7f) / 3.5f, x = f * len, open = ease((t - i * 1.3f) / 3) * (1 - smooth((t - 8 - i * 1.3f) / 7)), s = (1.15f + 0.15f * i) * p * open;
            if (s < 0.05f) continue;
            gate(m, x, 0.15f, 0, s, 0.075f * p, PI / 4 * smooth((t - i * 1.3f) / 8), i % 2 == 0 ? GOLDD : BLUED, i % 2 == 0 ? SUN : BLUE);
        }
        for (int i = 0, n = m.some(6, 3); i < n; i++) {                                       // the streak of the leap
            float z = (i - (n - 1) / 2f) * 0.42f * p, y = -0.5f + 1.3f * rnd(i, 8);
            m.streak(SOFT, true, len * clamp(t / 6 - 0.6f) * 0.9f, y, z, len * (clamp(t / 6) - clamp(t / 6 - 0.6f)) * 0.9f, 0, 0, 0.09f * p, alpha(GOLD, 0), alpha(i % 2 == 0 ? SUN : BLUE, on));
        }
    }

    /** Button Mash: a great arcade button, hammered so fast it changes colour, flies with the arrows of its combo streaming behind. */
    private void button(MagicMesh m, float t, float dur, float len, float p) {
        float go = clamp(t / (dur * 0.8f)), x = mix(1.6f, len, go), on = smooth(t / 1.5f) * (1 - smooth((t - dur * 0.86f) / (dur * 0.14f))), press = 1 - 0.18f * (float) Math.abs(sin(t * 1.9f)), hop = (float) Math.abs(sin(go * PI * 3)) * 0.8f * (1 - go * 0.4f) + 1.35f * sin(PI * go);
        int colour = 1 + (int) (t / 2) % 4;
        PaintFigure.rest(); PaintFigure.bend(0, 0, -PI / 2, 0); PaintFigure.bend(colour, 0, -PI / 2, 0);
        float s = 0.175f * p * on * (0.35f + 0.65f * smooth((x - 1.2f) / 4));
        BUTTON.part(m, 0, x, hop, 0, s);
        BUTTON.part(m, colour, x - 2.4f * s * press + 2.4f * s, hop, 0, s);
        int light = colour == 1 ? CRIM : colour == 2 ? BLUE : colour == 3 ? GREEN : GOLD;
        for (int i = 1; i < 3; i++) {                                                         // the other fingers: two more buttons ride round it
            int other = 1 + (colour + i) % 4; float a = t * 0.45f + i * PI, q = (0.8f + 1.9f * smooth((x - 1.2f) / 4)) * p;
            int hue = other == 1 ? CRIM : other == 2 ? BLUE : other == 3 ? GREEN : GOLD;
            m.streak(SOFT, true, x - Math.min(x - 1.0f, 3.0f), sin(a) * q * 0.5f + hop, cos(a) * q, Math.min(x - 1.0f, 3.0f) - 0.3f, 0, 0, 0.3f * p * on, alpha(hue, 0), alpha(hue, 0.85f * on));
            PaintFigure.bend(0, 0, -PI / 2, 0); PaintFigure.bend(other, 0, -PI / 2, 0);
            BUTTON.part(m, 0, x - 0.3f, sin(a) * q * 0.5f + hop, cos(a) * q, s * 0.65f); BUTTON.part(m, other, x - 0.3f, sin(a) * q * 0.5f + hop, cos(a) * q, s * 0.65f);
        }
        m.halo(x, hop, 0, 0.5f, 1.8f * p, alpha(light, 0.7f * on));
        gate(m, x + 0.1f, hop, 0, (1.35f + 0.3f * frac(t / 4)) * p * on, 0.07f * p, t * 0.25f, GOLDD, light);
        for (int i = 0, n = m.some(7, 4); i < n; i++) {                                       // arrows of the combo
            float back = 0.6f + i * 0.62f * p, px = x - back; if (px < 1.0f) continue;
            float a = i * 2.3f + t * 0.3f, q = (1.25f + 0.08f * i) * p, y = sin(a) * q * 0.65f, z = cos(a) * q, h = 0.46f * p * (1 - i / 9f) * on, way = i % 4 * PI / 2;
            float c = cos(way), d = sin(way);
            box(m, px, y - d * h * 0.3f, z - c * h * 0.3f, 0.04f, 0, 0, 0, d * h * 0.8f, c * h * 0.8f, 0, c * h * 0.22f, -d * h * 0.22f, BLUED, i % 2 == 0 ? BLUE : IVORY, 1);
            for (int w = -1; w < 2; w += 2) box(m, px, y + d * h * 0.45f + w * c * h * 0.3f, z + c * h * 0.45f - w * d * h * 0.3f, 0.04f, 0, 0, 0, (d - w * c) * h * 0.34f, (c + w * d) * h * 0.34f, 0, (c + w * d) * h * 0.16f, -(d - w * c) * h * 0.16f, BLUED, i % 2 == 0 ? BLUE : IVORY, 1);
        }
        if (t < 6) gate(m, 1.8f, 0, 0, (0.6f + 1.5f * ease(t / 6)) * p, 0.11f * (1 - t / 6), PI / 4, GOLDD, SUN);
        m.streak(SOFT, true, x - Math.min(x - 1.0f, 3.5f), hop, 0, Math.min(x - 1.0f, 3.5f), 0, 0, 0.45f * p * on, alpha(light, 0), alpha(light, 0.7f * on));
    }

    /** Skip Turn: the skip cards fly from your hand and stand round the foe as a cage, the skip sign over its head, its square frozen. */
    private void skip(MagicMesh m, float t, float dur, float len, float p) {
        float go = ease(t / 8), on = 1 - smooth((t - dur + 8) / 8);
        for (int i = 0; i < 4; i++) {
            float a = i * PI / 2 + PI / 4 + 0.35f * smooth((t - 8) / 12), lag = clamp((t - i * 0.6f) / 8), x = len * ease(lag), spread = sin(PI * lag) * 2.6f, land = smooth((t - 7) / 4);
            float cx = x + cos(a) * 1.85f * land, cz = sin(a) * 1.85f * land + (i - 1.5f) * 0.7f * spread, cy = 0.45f * land + 0.15f + (i % 2) * 0.35f * spread, h = mix(0.75f, 1.55f, land) * on * smooth(t / 2 + 0.3f), yaw = mix((1 - lag) * 9, a, land);
            block(m, cx, cy, cz, 0.055f, h, h * 0.64f, yaw, NAVYD, NAVY);
            block(m, cx + 0.075f * cos(yaw), cy, cz + 0.075f * sin(yaw), 0.018f, h * 0.86f, h * 0.52f, yaw, IVORYD, IVORY);
            block(m, cx - 0.075f * cos(yaw), cy, cz - 0.075f * sin(yaw), 0.018f, h * 0.86f, h * 0.52f, yaw, IVORYD, IVORY);
            sign(m, BAN, cx + (cos(yaw) * (m.eye(0) - cx) + sin(yaw) * (m.eye(2) - cz) > 0 ? 0.13f : -0.13f) * cos(yaw), cy, cz + (cos(yaw) * (m.eye(0) - cx) + sin(yaw) * (m.eye(2) - cz) > 0 ? 0.13f : -0.13f) * sin(yaw), h * 0.12f, CRIM);
        }
        float g = ease((t - 7) / 5) * on;
        if (g <= 0) return;
        float y = 3.3f + 0.12f * sin(t * 0.2f);
        sign(m, SKIP, len, y + 0.2f, 0, 0.36f * g * (1 + 0.5f * (1 - clamp((t - 7) / 8))), GOLD);
        m.halo(len, y, 0, 0.3f, 2.2f, alpha(GOLD, 0.55f * g));
        block(m, len, -0.96f, 0, 2.2f * g, 0.06f, 2.2f * g, 0, BLUED, BLUE);
        square(m, len, -0.88f, 0, 2.2f * g, 0.11f, 0.05f, 0, NAVYD, IVORY);
        for (int i = 0; i < 4; i++) { float a = i * PI / 2; mist(m, len + cos(a) * 1.85f, -0.65f, sin(a) * 1.85f, 0.22f * g, 0.3f * g, 0.22f * g, 0xFF9CD4FF, 0.7f); }
        float f = clamp((t - 7) / 10);
        if (f > 0 && f < 1) square(m, len, -0.8f, 0, 1.2f + 1.8f * ease(f), 0.12f * (1 - f), 0.05f, PI / 4, GOLDD, SUN);
    }

    /** Combo Chain: the hits land one after another down the lane of your rush, each with a bigger score over it. */
    private void combo(MagicMesh m, float t, float dur, float len, float p, float x0) {
        float end = Math.max(2, len - 1.9f), px = x0 + 0.6f, py = -0.2f, pz = 0, done = 1 - smooth((t - dur + 7) / 7);
        for (int i = 0; i < 5; i++) {
            float x = x0 + 1.4f + (end - 1.4f) * i / 4f, z = (i % 2 == 0 ? -1 : 1) * (0.55f + 0.14f * i) * p, y = 0.05f + 0.16f * (i % 3), at = i * 2.1f, g = t - at;
            if (g <= 0) break;
            float k = clamp(g / 2.5f);
            m.point(px, py, pz, 0.14f * done * p, SUN); m.point(mix(px, x, k), mix(py, y, k), mix(pz, z, k), 0.24f * done * p, ORANGE); m.ribbon(SOFT, true, 0, 0.5f);
            px = x; py = y; pz = z;
            int col = i == 0 ? IVORY : i == 1 ? SUN : i == 2 ? GOLD : i == 3 ? ORANGE : CRIM;
            float f = clamp(g / 9), big = (1.25f + 0.2f * i) * p;
            if (f < 1) {
                for (int q = 0; q < 8; q++) {                                                // the star of the hit
                    float a = q * TAU / 8 + i * 0.4f, r = big * (q % 2 == 0 ? 1.55f : 0.95f) * ease(f * 2), h = 0.22f * big * (1 - f);
                    point3(m, x, y + cos(a) * r * 0.2f, z + sin(a) * r * 0.2f, 0, cos(a) * r, sin(a) * r, h, 0.01f, 0.3f, 0.5f, 4, 0, col == IVORY ? GOLDD : CRIMD, col, 1);
                }
                m.light(x, y, z, 0.9f * big, col, 1 - f);
                voxels(m, x, y, z, 1.6f, g / 11, m.some(5, 3), 40 + i, 0.11f, CRIMD, col);
                for (int q = -1; q < 2; q += 2) m.streak(SOFT, true, x, y - q * 1.0f * big * (1 - f), z - 1.0f * big * (1 - f), 0, q * 2.0f * big * (1 - f), 2.0f * big * (1 - f), 0.09f, alpha(col, 0), alpha(SUN, 1 - f));
            }
            float pop = 1 + 0.7f * (1 - clamp(g / 4));
            number(m, i + 1, x, 1.3f + 0.22f * i + 0.25f * ease(g / 10), (i - 2) * 0.17f * (x - x0 + 4), (0.14f + 0.032f * i) * pop * done * p, col);
        }
        float g = span(t, 10.5f, 13, dur - 7, dur);
        if (g <= 0) return;
        float side = 0.34f * (end + 4) + 0.9f; end += x0;
        m.facing(end, 2.4f, 0, EYE);
        sign(m, BANG, end + EYE[3] * 0.4f, 2.3f, side * p, 0.24f * g * p, CRIM);
        gate(m, end, 0.1f, 0, (1.2f + 1.6f * ease((t - 10.5f) / 8)) * p, 0.11f * (1 - smooth((t - 12) / 8)), PI / 4, CRIMD, ORANGE);
    }

    // ------------------------------------------------------------------ the hit of a shot
    /** Game Board: a piece's saving throw. The number that was rolled stands over it, its square lights up gold and blocks climb (a blessing), or red and they sink (a curse). */
    private static void thrown(MagicMesh m, float t, float dur, float p) {
        boolean good = p > 0.8f; int roll = SITE.said & 31, dark = good ? GOLDD : CRIMD, light = good ? GOLD : CRIM; if (roll < 1 || roll > 20) roll = good ? 17 : 4;
        float g = ease(t / 6), on = 1 - smooth((t - dur + 8) / 8), f = clamp(t / dur);
        tile(m, 0, -0.93f, 0, 1.0f * g * on, 1.0f * g * on, 0, 0, light, true); square(m, 0, -0.88f, 0, 1.05f * g * on, 0.07f, 0.06f, 0, dark, light);
        if (t < 14) square(m, 0, -0.86f, 0, 1.05f + 1.0f * ease(t / 14), 0.07f * (1 - t / 14), 0.05f, 0, dark, light);
        frame(m, 0, 1.75f, 0, 0.62f * g * on, 0.05f * on, 0, light);
        number(m, roll, 0, 1.75f + 0.5f * (1 - g), 0, 0.105f * g * on, good ? SUN : IVORY);
        for (int i = 0, n = m.some(10, 6); i < n; i++) {
            float a = i * TAU / n + 0.3f, q = frac(f * 1.6f + i * 0.37f), y = good ? -0.85f + 2.1f * q : 1.25f - 2.1f * q, h = 0.1f * sin(PI * q) * on;
            block(m, cos(a) * 0.95f, y, sin(a) * 0.95f, h, h * (good ? 1.6f : 1), h, a, dark, light);
        }
    }

    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        if (spell == 0) { thrown(m, t, dur, p); return true; }
        if (spell != 8) return false;
        // Button Mash: the press lands: square waves ring out, the four colours fly and a white star stands for an instant
        float f = clamp(t / dur), on = 1 - smooth((f - 0.6f) / 0.4f);
        frame(m, 0, 0, 0, (0.5f + 1.7f * ease(f)) * p, 0.13f * p * on, f * 1.5f, GOLD);
        frame(m, 0, 0, 0, (0.3f + 1.15f * ease(f * 1.4f)) * p, 0.11f * p * on, -f * 2 + PI / 4, CRIM);
        for (int i = 0, n = m.some(12, 8); i < n; i++) {
            float a = i * TAU / n, q = (0.4f + 1.9f * ease(f)) * p, h = 0.19f * p * on;
            int d = i % 4 == 0 ? CRIMD : i % 4 == 1 ? BLUED : i % 4 == 2 ? GREEND : GOLDD, l = i % 4 == 0 ? CRIM : i % 4 == 1 ? BLUE : i % 4 == 2 ? GREEN : GOLD;
            m.facing(0, 0, 0, EYE);
            block(m, EYE[3] * cos(a) * q, sin(a) * q, EYE[5] * cos(a) * q, h, h, h, a + t * 0.4f, d, l);
        }
        float s = p * ease(f * 4) * (1 - smooth((f - 0.25f) / 0.45f));
        for (int i = 0; i < 4; i++) { float a = i * PI / 2 + PI / 4; m.facing(0, 0, 0, EYE); point3(m, 0, 0, 0, EYE[3] * cos(a) * 2.2f * s, sin(a) * 2.2f * s, EYE[5] * cos(a) * 2.2f * s, 0.4f * s, 0.01f, 0.25f, 0.5f, 4, 0, GOLDD, SUN, 1); }
        m.light(0, 0, 0, 1.7f * p, SUN, 1 - f);
        return true;
    }
}
