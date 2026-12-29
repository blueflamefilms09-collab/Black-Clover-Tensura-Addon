package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Red Ochre Magic: cave paintings drawn flat in the air and on the ground, next to solid blocks of painted clay: boars, totems, plates, a spear, a great wet hand. */
final class RedOchreSpells extends MagicArt {
    private static final String[] PAGES = {"attribute_bolt", "attribute_cut", "attribute_field", "attribute_domain", "attribute_guard", "ochre_totem", "war_paint", "ochre_dust", "pigment_darts", "red_handprint",
        "ancestral_dance", "ochre_spear", "ochre_wall", "ochre_mire", "red_earth_rite", "ultimate_redochre"};
    private static final int KIT = picture("magic_kit_red_ochre"), ART = picture("magic_own_red_ochre");
    private static final PaintFigure BOAR = new PaintFigure("red_ochre_boar", KIT), TOTEM = new PaintFigure("red_ochre_totem", KIT), HAND = new PaintFigure("red_ochre_hand", KIT), BREAST = new PaintFigure("red_ochre_breast", KIT),
        PAULDRON = new PaintFigure("red_ochre_pauldron", KIT), GREAVE = new PaintFigure("red_ochre_greave", KIT), SPEAR = new PaintFigure("red_ochre_spear", KIT), DART = new PaintFigure("red_ochre_dart", KIT),
        BRUSH = new PaintFigure("red_ochre_brush", KIT), CLOD = new PaintFigure("red_ochre_clod", KIT), STONE = new PaintFigure("red_ochre_stone", KIT), SLAB = new PaintFigure("red_ochre_slab", KIT), HEARTH = new PaintFigure("red_ochre_hearth", KIT);
    private static final int RED = 0xFFB8300E, ORANGE = 0xFFDE661C, YEL = 0xFFF2B436, CHALK = 0xFFF8ECD4, DARK = 0xFF34100A, CLAY = 0xFFA83C18, DEEP = 0xFF5A1808, DUSTD = 0xFF7A2410, DUSTL = 0xFFD9672C;
    private static final int PRINT = 0, PIG = 1, BISON = 2, DEER = 3, HUNTER = 4, DANCE_A = 5, SUN = 7, SPIRAL = 8, ZIG = 9, DOTS = 10, SPLAT = 11, MASK = 12, CHEV = 13, EYE = 14, STROKE = 15;
    private static final float[] G = new float[10], SX = new float[24], SY = new float[24], SZ = new float[24], DX = new float[24], DY = new float[24], DZ = new float[24];

    @Override String[] pages() { return PAGES; }
    @Override boolean turns(int spell) { return spell == 4; }
    @Override float blow(int spell, float dur) { return spell == 15 && dur > 180 + 20 ? 180 : -1; }
    static float dark(float t, float hit, float most) { float e = t - hit; return e < 0 || e > 8 ? 0 : most * smooth(e / 1.2f) * (1 - smooth((e - 2.5f) / 5.5f)); }

    // ------------------------------------------------------------------ flat paint
    private static void knot(MagicMesh m, int cell, float u, float v, float x, float y, float z, int c) {
        m.node(x, y, z, (cell % 8 + 0.01f + 0.98f * u) / 8, (cell / 8 + 0.01f + 0.98f * v) / 4, c);
    }

    /** One painted sign: its middle, half its width along r, half its height along u. */
    private static void sign(MagicMesh m, int cell, float x, float y, float z, float rx, float ry, float rz, float ux, float uy, float uz, int c) {
        if (c >>> 24 < 8) return;
        knot(m, cell, 0, 0, x - rx + ux, y - ry + uy, z - rz + uz, c); knot(m, cell, 1, 0, x + rx + ux, y + ry + uy, z + rz + uz, c);
        knot(m, cell, 0, 1, x - rx - ux, y - ry - uy, z - rz - uz, c); knot(m, cell, 1, 1, x + rx - ux, y + ry - uy, z + rz - uz, c);
        m.net(ART, false, 2);
    }

    /** Paint keeps its colour while it wears off and flakes away only at the very end. */
    private static int worn(int c, float left) { return alpha(c, left > 0.25f ? 0.72f + 0.28f * left : left * 3.16f); }

    /** 0 right in front of the eye: no sign may cover the view. */
    private static float clear(MagicMesh m, float x, float y, float z, float half) {
        float dx = m.eye(0) - x, dy = m.eye(1) - y, dz = m.eye(2) - z;
        return smooth(((float) Math.sqrt(dx * dx + dy * dy + dz * dz) - 1.5f - half * 0.4f) / 1.5f);
    }

    /** Standing, its face turned to {@code yaw}: the fill over its dark rim. */
    private static void stand(MagicMesh m, int cell, float x, float y, float z, float hw, float hh, float yaw, int fill, float left) {
        float near = clear(m, x, y, z, Math.abs(hw));
        if (near < 0.05f) return;
        hw *= near; hh *= near;
        float c = cos(yaw), s = sin(yaw), ox = s * 0.012f, oz = c * 0.012f;
        sign(m, cell + 16, x, y, z, c * hw, 0, -s * hw, 0, hh, 0, worn(DARK, left));
        float side = (m.eye(0) - x) * s + (m.eye(2) - z) * c >= 0 ? 1 : -1;
        sign(m, cell, x + ox * side, y, z + oz * side, c * hw, 0, -s * hw, 0, hh, 0, worn(fill, left));
    }

    /** Lying on the ground, its head towards {@code yaw}. */
    private static void lie(MagicMesh m, int cell, float x, float y, float z, float half, float yaw, int fill, float left) {
        float c = cos(yaw), s = sin(yaw);
        sign(m, cell + 16, x, y, z, -c * half, 0, s * half, s * half, 0, c * half, worn(DARK, left));
        sign(m, cell, x, y + 0.012f, z, -c * half, 0, s * half, s * half, 0, c * half, worn(fill, left));
    }

    /** Turned to your eye wherever you stand, rolled by {@code roll}. */
    private static void view(MagicMesh m, int cell, float x, float y, float z, float half, float roll, int fill, float left) {
        half *= clear(m, x, y, z, half);
        if (half < 0.02f || left < 0.03f) return;
        m.facing(x, y, z, G);
        float c = cos(roll) * half, s = sin(roll) * half, rx = G[3] * c + G[6] * s, ry = G[4] * c + G[7] * s, rz = G[5] * c + G[8] * s, ux = G[6] * c - G[3] * s, uy = G[7] * c - G[4] * s, uz = G[8] * c - G[5] * s;
        sign(m, cell + 16, x, y, z, rx, ry, rz, ux, uy, uz, worn(DARK, left));
        sign(m, cell, x + G[0] * 0.012f, y + G[1] * 0.012f, z + G[2] * 0.012f, rx, ry, rz, ux, uy, uz, worn(fill, left));
    }

    /** A stroke of the brush through the first n points of SX.. with half widths DX..; it shows as far as {@code upTo}. */
    private static void strip(MagicMesh m, int cell, int n, float wide, int c, float upTo) {
        if (c >>> 24 < 8 || upTo < 0.02f) return;
        for (int i = 0; i < n; i++) {
            float f = i / (n - 1f), g = Math.min(f, upTo), at = g * (n - 1); int a = (int) at, b = Math.min(n - 1, a + 1); float k = at - a;
            float x = mix(SX[a], SX[b], k), y = mix(SY[a], SY[b], k), z = mix(SZ[a], SZ[b], k), wx = mix(DX[a], DX[b], k) * wide, wy = mix(DY[a], DY[b], k) * wide, wz = mix(DZ[a], DZ[b], k) * wide;
            knot(m, cell, g, 0, x + wx, y + wy, z + wz, c); knot(m, cell, g, 1, x - wx, y - wy, z - wz, c);
        }
        m.net(ART, false, 2);
    }

    /** A circle drawn on the ground in one dry brush stroke, from {@code turn} round as far as {@code upTo}. */
    private static void circle(MagicMesh m, float r, float y, float wide, float turn, int c, float upTo, float left) {
        int n = 24;
        for (int i = 0; i < n; i++) {
            float a = turn + i * TAU * 1.04f / (n - 1), w = wide * (0.75f + 0.25f * sin(i * 2.3f)), x = sin(a), z = cos(a), q = r + 0.05f * sin(i * 4.1f);
            SX[i] = x * q; SY[i] = y; SZ[i] = z * q; DX[i] = x * w; DY[i] = 0; DZ[i] = z * w;
        }
        strip(m, STROKE + 16, n, 1.35f, worn(DARK, left), upTo);
        for (int i = 0; i < n; i++) SY[i] += 0.012f;
        strip(m, STROKE, n, 1, worn(c, left), upTo);
    }

    // ------------------------------------------------------------------ clay, dust, wet paint
    private static void put(MagicMesh m, PaintFigure f, float x, float y, float z, float s, float yaw, float tip) {
        if (s < 0.004f) return;
        PaintFigure.rest(); f.draw(m, x, y, z, s, yaw, tip, -99, 99, 0.1f, 0xFFFFFFFF);
    }

    /** A clod of clay, {@code w} blocks wide, tumbling. */
    private static void clod(MagicMesh m, float x, float y, float z, float w, float turn) {
        if (w < 0.03f) return;
        PaintFigure.rest(); PaintFigure.bend(0, turn, turn * 0.6f, turn * 1.3f); CLOD.draw(m, x, y, z, w / 14, 0, 0, -99, 99, 0.1f, 0xFFFFFFFF);
    }

    private static void dust(MagicMesh m, float x, float y, float z, float r, float thick, int seed, float t, float ground) {
        if (thick < 0.03f) return;
        float was = FlowSoft.floor; FlowSoft.floor = ground; FlowSoft.puff(m, x, y, z, r, DUSTD, DUSTL, thick, seed, t); FlowSoft.floor = was;
    }

    private static void drop(MagicMesh m, float x, float y, float z, float vx, float vy, float vz, float r, float t, int seed) {
        FlowWet.dye(0xFF54100A, 0xFFC8441A, 0xFFFFC9A0);
        FlowWet.glob(m, x, y, z, vx, vy, vz, r, 0.7f, t, seed, 6, 1);
    }

    /** A flat pool of thick paint with a ragged edge; its skin rolls in slow rings. */
    private static void pool(MagicMesh m, float r, float t, float high, int deep, int lit, float left) {
        if (r < 0.1f || left < 0.04f) return;
        FlowWet.dye(deep, lit, 0xFFF0A878);
        int n = m.some(28, 16);
        for (int row = 0; row <= 5; row++) for (int k = 0; k <= n; k++) {
            float a = k % n * TAU / n, f = row / 5f, edge = 1 + 0.09f * sin(a * 5 + 1) + 0.06f * sin(a * 11), q = r * f * edge, w = sin(f * 14 - t * 0.35f + a * 2), x = sin(a) * q, z = cos(a) * q;
            float y = 0.03f + high * (1 - f * f) * (0.6f + 0.4f * w);
            m.node(x, y, z, 0.4f, 0.4f, FlowWet.wet(m, x, y, z, sin(a) * 0.45f * w, 1, cos(a) * 0.45f * w, left));
        }
        m.net(MOON, false, n + 1);
    }

    /** The mark a chant leaves at the feet (the circle the book itself sends). */
    private static void chant(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur * 0.55f) / (dur * 0.45f)), g = ease(t / 6);
        lie(m, DOTS, 0, -0.95f, 0, 0.6f + 0.8f * g, t * 0.08f, ORANGE, left);
        for (int i = 0; i < 4; i++) { float a = i * PI / 2 + 0.6f; view(m, PRINT, sin(a) * 1.25f * g, -0.8f + 0.5f * t / dur, cos(a) * 1.25f * g, 0.2f, a, i % 2 == 0 ? RED : YEL, left * span(t, i, i + 3, dur, dur + 1)); }
    }

    // ------------------------------------------------------------------ casts
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        switch (spell) {
            case 0 -> bolt(m, t, dur, len);
            case 1 -> stroke(m, t, dur, len);
            case 5, 8 -> dart(m, t, dur, len);                                                               // 5: what the totem spits
            case 9 -> hand(m, t, dur, len);
            case 11 -> spear(m, t, dur, len);
            default -> { return false; }
        }
        return true;
    }

    /** Red Ochre Bolt: a lump of wet pigment with two brush strokes winding round its path. */
    private void bolt(MagicMesh m, float t, float dur, float len) {
        float fly = Math.min(1, t / (dur * 0.88f)), x = 1.8f + Math.max(0, len - 1.8f) * fly, left = 1 - smooth((t - dur * 0.88f) / (dur * 0.12f));
        float open = ease(t / 4), gone = 1 - smooth((t - 5) / 6);
        stand(m, SPIRAL, 2.3f, -0.15f, 0, 1.5f * open, 1.5f * open, -PI / 2, ORANGE, gone);
        for (int i = 0; i < 8; i++) {                                                                          // splats flung off both sides as it goes
            float at = 3.2f + i * Math.max(1.6f, (len - 3) / 8), show = smooth((x - at) / 1.5f) * left, q = 1.25f + 0.5f * smooth((x - at) / 8);
            if (at > len - 1) break;
            stand(m, i % 3 == 2 ? SPIRAL : SPLAT, at, -0.3f + 0.7f * sin(i * 2.6f), (i % 2 == 0 ? q : -q), 0.78f * show, 0.78f * show, -PI / 2, i % 2 == 0 ? RED : ORANGE, show);
        }
        for (int arm = 0; arm < 3; arm++) {                                                                   // the strokes that wind behind it
            int n = 16; float back = Math.min(x - 1.6f, 7.5f);
            for (int i = 0; i < n; i++) {
                float f = i / (n - 1f), at = x - back * (1 - f), a = arm * TAU / 3 + at * 0.9f - t * 0.25f, r = 0.55f + 0.8f * sin(PI * Math.min(1, f * 0.85f + 0.08f)), w = 0.1f + 0.45f * f;
                SX[i] = at; SY[i] = -0.3f + sin(a) * r; SZ[i] = cos(a) * r; DX[i] = 0; DY[i] = cos(a) * w; DZ[i] = -sin(a) * w;
            }
            strip(m, STROKE + 16, n, 1.35f, worn(DARK, left), 1);
            strip(m, STROKE, n, 1, worn(arm == 0 ? RED : arm == 1 ? YEL : ORANGE, left), 1);
        }
        if (left <= 0.3f) return;
        drop(m, x, -0.3f, 0, 1, 0, 0, 0.62f * open, t, 1);
        for (int i = 0; i < 7; i++) {                                                                         // drops shed round it
            float k = frac(t * 0.13f + i / 7f), a = i * 2.4f, r = 0.55f + 0.8f * k, at = x - 3.2f * k;
            if (at > 2) drop(m, at, -0.3f + sin(a) * r - 1.2f * k * k, cos(a) * r, 1, 0.3f - k, 0, 0.17f * (1 - k), t, i + 3);
        }
    }

    /** Ochre Manifestation: one great stroke swept from over the shoulder across the line of sight by a painter's brush; eyes open along it. */
    private void stroke(MagicMesh m, float t, float dur, float len) {
        int n = 22; float go = smooth(t / (dur * 0.6f)), left = 1 - smooth((t - dur * 0.68f) / (dur * 0.32f));
        for (int i = 0; i < n; i++) {
            float f = i / (n - 1f), x = 1.1f + (len - 1.1f) * f, z = mix(2.6f, -1.3f, smooth(f)), y = mix(0.75f, -0.75f, f) + 0.7f * sin(PI * f), w = 0.2f + 0.85f * sin(PI * Math.min(1, f * 0.72f + 0.1f));
            SX[i] = x; SY[i] = y; SZ[i] = z; DX[i] = 0; DY[i] = w * 0.9f; DZ[i] = -w * 0.55f;
        }
        strip(m, STROKE, n, 0.74f, worn(DEEP, left), go);
        for (int i = 0; i < n; i++) SZ[i] -= 0.015f;
        strip(m, STROKE, n, 0.58f, worn(RED, left), go);
        for (int k = 0; k < 6; k++) {                                                                          // single hairs of the brush, each ending where it ran dry
            float off = k < 3 ? 0.66f + 0.26f * k : -0.66f - 0.26f * (k - 3), thin = 0.2f - 0.04f * (k % 3);
            for (int i = 0; i < n; i++) { SY[i] += DY[i] * off; SZ[i] += DZ[i] * off; }
            strip(m, STROKE, n, thin, worn(k % 3 == 1 ? ORANGE : k % 3 == 2 ? YEL : RED, left), go * (0.97f - 0.11f * ((k * 5) % 4)));
            for (int i = 0; i < n; i++) { SY[i] -= DY[i] * off; SZ[i] -= DZ[i] * off; }
        }
        for (int i = 0; i < n; i++) { SY[i] += DY[i] * 0.2f; SZ[i] += DZ[i] * 0.2f - 0.03f; }
        strip(m, STROKE, n, 0.2f, worn(ORANGE, left), go * 0.97f);
        float at = go * (n - 1); int a = Math.min(n - 2, (int) at); float k = at - a;
        float hx = mix(SX[a], SX[a + 1], k), hy = mix(SY[a], SY[a + 1], k) + 0.25f, hz = mix(SZ[a], SZ[a + 1], k);
        float shrink = 1 - smooth((t - dur * 0.66f) / (dur * 0.2f));
        if (shrink > 0.05f) {
            float yaw = (float) Math.atan2(SX[a + 1] - SX[a], SZ[a + 1] - SZ[a]);
            PaintFigure.rest(); PaintFigure.bend(0, 0, 0, 0.5f - go);
            BRUSH.draw(m, hx - 0.6f, hy + 0.15f, hz, 0.055f * shrink, yaw, -0.1f, -99, 99, 0.1f, 0xFFFFFFFF);
        }
        for (int i = 0; i < 3; i++) {                                                                          // what it crossed is left to be seen
            float f = 0.42f + 0.26f * i; if (go < f) continue;
            int b = Math.round(f * (n - 1)); float pop = ease((go - f) * 6);
            view(m, EYE, SX[b], SY[b] + 1.25f, SZ[b], 0.55f * pop, 0, i == 1 ? CHALK : YEL, left);
        }
        for (int i = 0; i < m.some(10, 5); i++) {
            float f = 0.15f + 0.8f * rnd(i, 3), born = f * dur * 0.4f, k2 = (t - born) / 14; if (k2 <= 0 || k2 >= 1) continue;
            int b = Math.round(f * (n - 1));
            drop(m, SX[b], SY[b] - 0.2f - 2.2f * k2 * k2, SZ[b] + (rnd(i, 5) - 0.5f) * 0.5f, 0, -1, 0, 0.12f * (1 - 0.5f * k2), t, i);
        }
    }

    /** Pigment Darts: a flighted dart dipped red, with a zigzag of paint behind it (three are thrown, each sends its own). */
    private void dart(MagicMesh m, float t, float dur, float len) {
        float x = 2.4f + Math.max(0, len - 2.4f) * Math.min(1, t / (dur * 0.92f)), left = 1 - smooth((t - dur * 0.85f) / (dur * 0.15f));
        float open = ease(t / 3);
        for (int i = 0; i < 5; i++) {
            float at = 2.6f + i * Math.max(2.4f, (len - 3) / 5), show = smooth((x - at) / 1.2f) * left;
            if (at > len - 1) break;
            float h = (i == 0 ? 1.45f : 1.0f) * (0.6f + 0.4f * show);
            stand(m, DOTS, at, -0.3f, 0, h, h, -PI / 2, i % 2 == 0 ? YEL : CHALK, show);
        }
        int n = 12; float back = Math.min(x - 2.0f, 6.5f);
        for (int i = 0; i < n; i++) { float f = i / (n - 1f), w = 0.16f + 0.5f * f; SX[i] = x - 0.9f - back * (1 - f); SY[i] = -0.3f; SZ[i] = 0; DX[i] = 0; DY[i] = w * 0.7f; DZ[i] = w * 0.7f; }
        strip(m, ZIG, n, 1, worn(ORANGE, left), 1);
        for (int i = 0; i < n; i++) DY[i] = -DY[i];
        strip(m, ZIG, n, 1, worn(RED, left), 1);
        if (left < 0.4f) return;
        PaintFigure.rest(); PaintFigure.bend(0, 0, 0, t * 0.6f);
        DART.draw(m, x - 0.6f, -0.3f, 0, 0.11f * open, PI / 2, 0, -99, 99, 0.1f, 0xFFFFFFFF);
        for (int i = 0; i < 4; i++) { float k = frac(t * 0.17f + i / 4f), at = x - 0.5f - 2.6f * k; if (at > 2) drop(m, at, -0.3f - 1.0f * k * k + 0.3f * sin(i * 2.4f), 0.35f * cos(i * 2.4f), 1, -k, 0, 0.13f * (1 - k), t, i); }
    }

    /** Red Handprint: a great wet hand flies palm first and leaves its print in the air behind it, left and right. */
    private void hand(MagicMesh m, float t, float dur, float len) {
        float x = 2.6f + Math.max(0, len - 2.6f) * Math.min(1, t / (dur * 0.9f)), left = 1 - smooth((t - dur * 0.9f) / (dur * 0.1f)), open = ease(t / 4);
        for (int i = 0; i < 6; i++) {
            float at = 2.8f + i * Math.max(1.9f, (len - 3) / 6), side = i % 2 == 0 ? 1 : -1, show = smooth((x - at) / 1.2f) * (1 - smooth((x - at - 6) / 5)) * left;
            stand(m, PRINT, at, -0.2f + 0.45f * (i % 3 - 1), side * 1.85f, side * 0.95f, 0.95f, -PI / 2, i % 3 == 0 ? RED : i % 3 == 1 ? ORANGE : YEL, show);
        }
        for (int s = -1; s <= 1; s += 2) {
            int n = 10; float back = Math.min(x - 2.2f, 5.5f);
            for (int i = 0; i < n; i++) { float f = i / (n - 1f); SX[i] = x - 0.2f - back * (1 - f); SY[i] = -0.35f + 0.25f * sin(f * 5 + t * 0.4f) * (1 - f); SZ[i] = s * (0.62f - 0.3f * (1 - f)); DX[i] = 0; DY[i] = 0.06f + 0.34f * f; DZ[i] = 0; }
            strip(m, STROKE + 16, n, 1.3f, worn(DARK, left * 0.9f), 1);
            strip(m, STROKE, n, 1, worn(RED, left), 1);
        }
        if (left < 0.4f) return;
        float s = 0.082f * (0.4f + 0.6f * open);
        put(m, HAND, x, -0.35f - 15 * s, 0, s, PI / 2 + 0.55f, 0.12f);
        stand(m, PRINT, x - 1.5f, -0.35f, 0, 0.85f * open, 0.85f * open, 0, ORANGE, left);                    // its print, seen from the side
        for (int i = 0; i < 6; i++) { float k = frac(t * 0.14f + i / 6f); drop(m, x - 2.2f * k, -1.3f - 0.3f * k - 0.9f * k * k + (i % 2) * 0.3f, (rnd(i, 2) - 0.5f) * 1.5f, 0.4f, -1, 0, 0.16f * (1 - k), t, i); }
    }

    /** Where the spear is at {@code at} blocks ahead: it leaves over the throwing shoulder and arcs above your head into the line. */
    private static float spearY(float at, float len) { float k = clamp((at - 4.6f) / Math.max(1, len - 4.6f)); return -0.35f + 1.5f * (1 - k) + 2.1f * sin(PI * k); }
    private static float spearZ(float at, float len) { float k = clamp((at - 4.6f) / Math.max(1, len - 4.6f)); return 2.7f * (1 - k) * (float) Math.sqrt(1 - k); }

    /** Ochre Spear: a great spear of hardened clay thrown in an arc, painted chevron wings and bands flaring off both sides of it. */
    private void spear(MagicMesh m, float t, float dur, float len) {
        float x = 4.6f + Math.max(0, len - 4.6f) * Math.min(1, t / (dur * 0.92f)), left = 1 - smooth((t - dur * 0.9f) / (dur * 0.1f)), open = ease(t / 3);
        float gone = 1 - smooth((t - 6) / 6);
        for (int s = -1; s <= 1; s += 2) for (int j = 0; j < 2; j++)                                            // the throw: a fan of chevrons wider than you
            stand(m, CHEV, 3.4f + 0.5f * j, -0.1f + 0.55f * j, s * (1.5f + 0.9f * j) * open, (1.05f - 0.25f * j) * open, (1.45f - 0.35f * j) * open, -PI / 2, j == 0 ? YEL : CHALK, gone);
        for (int i = 1; i < 6; i++) {
            float at = 3.4f + i * Math.max(2.2f, (len - 3) / 6), show = smooth((x - at) / 1.5f) * left;
            if (at > len - 1) break;
            for (int s = -1; s <= 1; s += 2) stand(m, CHEV, at, spearY(at, len), spearZ(at, len) + s * (2.1f + 0.7f * smooth((x - at) / 7)), 0.8f * show, 1.2f * show, -PI / 2, i % 2 == 0 ? CHALK : ORANGE, show);
        }
        for (int s = -1; s <= 1; s += 2) {                                                                     // two painted bands that peel away behind the head
            int n = 14; float back = Math.min(x - 2.6f, 9);
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), o = 1 - f, at = x + 0.4f - back * o; SX[i] = at; SY[i] = spearY(at, len) + 0.6f * o; SZ[i] = spearZ(at, len) + s * (0.5f + 1.7f * (float) Math.sqrt(o)); DX[i] = 0; DY[i] = 0.75f * (0.3f + 0.7f * f); DZ[i] = s * 0.3f; }
            strip(m, ZIG + 16, n, 1.08f, worn(DARK, left * 0.85f), 1);
            strip(m, ZIG, n, 1, worn(s < 0 ? CHALK : ORANGE, left), 1);
        }
        if (left < 0.4f) return;
        float y = spearY(x, len), z = spearZ(x, len), tip = -(float) Math.atan((spearY(x + 0.6f, len) - spearY(x - 0.6f, len)) / 1.2f);
        float nose = (float) Math.atan((spearZ(x + 0.6f, len) - spearZ(x - 0.6f, len)) / 1.2f);
        PaintFigure.rest(); PaintFigure.bend(0, 0, 0, t * 0.45f);
        SPEAR.draw(m, x - 0.6f, y, z, 0.12f * (0.5f + 0.5f * open), PI / 2 - nose, tip, -99, 99, 0.1f, 0xFFFFFFFF);
        for (int i = 0; i < 7; i++) {
            float k = frac(t * 0.12f + i / 7f), at = x - 2.4f - 4.5f * k, a = i * 2.1f;
            if (at < 3.2f) continue;
            clod(m, at, spearY(at, len) + sin(a) * (0.6f + 0.8f * k) - k * k, spearZ(at, len) + cos(a) * (0.6f + 0.9f * k), 0.45f * (1 - k), t * 0.3f + i);
            dust(m, at, spearY(at, len), spearZ(at, len), 0.45f + 0.8f * k, 0.6f * (1 - k) * left, i, t, FlowSoft.AIR);
        }
    }

    // ------------------------------------------------------------------ areas
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        switch (spell) {
            case 2 -> field(m, t, dur, r);
            case 3 -> rampage(m, t, dur, r);
            case 4 -> guard(m, t, dur);
            case 5 -> totem(m, t, dur);
            case 6 -> { if (r > 4) warCry(m, t, dur, r); else warPaint(m, t, dur); }
            case 10 -> dance(m, t, dur, r);
            case 12 -> wall(m, t, dur);
            case 13 -> mire(m, t, dur, r);
            case 14 -> rite(m, t, dur, r);
            case 15 -> ultimate(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }

    /** Red Ochre Field: a pool of paint with a bison drawn on it and painted hunters standing round it, who jab at every pulse. */
    private void field(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 10) / 10), grow = ease(t / 10);
        pool(m, r * grow * left, t, 0.08f, 0xFF6A1808, 0xFFC04618, 1);
        float beat = frac(t / 16), jab = sin(PI * clamp(beat * 3));
        lie(m, BISON, 0, 0.2f, 0, r * 0.56f * grow, -PI / 2, CHALK, left * span(t, 4, 14, dur, dur + 1));
        circle(m, r * 0.97f, 0.16f, 0.34f, 0.5f, YEL, ease(t / 12), left);
        if (t > 14) lie(m, DOTS, 0, 0.19f, 0, r * (0.25f + 0.8f * beat), -t * 0.03f, ORANGE, (1 - beat) * left);
        for (int i = 0; i < 6; i++) {
            float a = i * TAU / 6 + 0.5f, q = r * 0.86f - 0.55f * jab, rise = ease((t - 4 - i * 1.5f) / 8) * left, h = 1.4f * rise;
            stand(m, HUNTER, sin(a) * q, h + 0.12f, cos(a) * q, h * (i % 2 == 0 ? 0.95f : -0.95f), h, a + PI, i % 2 == 0 ? YEL : CHALK, rise);
        }
        for (int i = 0; i < 4; i++) {
            float a = i * TAU / 4 + 1.3f, rise = ease((t - i * 2) / 7) * left;
            put(m, STONE, sin(a) * r * 1.02f, -1.6f * (1 - rise), cos(a) * r * 1.02f, 0.05f * (0.5f + 0.5f * rise), a + PI, 0);
        }
        for (int i = 0; i < m.some(8, 4); i++) {                                                               // bubbles of paint that leap and fall back
            float k = frac(t / 16 + rnd(i, 4)), a = i * 2.4f, q = r * (0.2f + 0.55f * rnd(i, 7));
            if (t < 8) break;
            drop(m, sin(a) * q, 0.1f + 1.5f * k * (1 - k) * 2, cos(a) * q, 0, 0.5f - k, 0, 0.24f * sin(PI * k) * left, t, i);
        }
    }

    /** Red Ochre Domain (Big Boar Rampage): six boars of painted clay burst out of a painted sun and charge to the rim. */
    private void rampage(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 9) / 9), open = ease(t / 7);
        lie(m, SUN, 0, 0.04f, 0, r * 0.48f * open, t * 0.05f, ORANGE, left);
        circle(m, r * 0.94f, 0.03f, 0.45f, 2.6f, RED, ease(t / 10), left);
        circle(m, r * 0.7f * open, 0.05f, 0.18f, 0.4f, YEL, 1, left);
        float run = smooth((t - 4) / (dur * 0.66f)), crumble = smooth((t - dur * 0.76f) / (dur * 0.2f));
        for (int i = 0; i < 3; i++) { float a = PI * 1.5f + (i - 1) * 0.8f; lie(m, PIG, sin(a) * r * 0.62f, 0.07f, cos(a) * r * 0.62f, 1.3f * smooth((t - 6) / 8), a, CHALK, left); }
        for (int i = 0; i < 5; i++) {
            float a = PI / 2 + (i - 2) * 0.92f, q = 2.4f + (r - 3.0f) * run, x = sin(a) * q, z = cos(a) * q;
            for (int k = 0; k < 3; k++) {                                                                       // hoof dust left behind it
                float back = q - 1.3f - 1.1f * k; if (back < 1.7f) continue;
                dust(m, sin(a) * back, 0.35f, cos(a) * back, 0.42f + 0.2f * k, (0.85f - 0.22f * k) * left, i * 3 + k, t, 0);
            }
            lie(m, PIG, sin(a) * (r - 0.3f), 0.06f, cos(a) * (r - 0.3f), 0.75f * smooth((t - 10) / 8), a, YEL, left);
            if (crumble < 0.55f) {
                float gait = t * 0.95f + i, leg = 0.75f * sin(gait), bob = 0.16f * Math.abs(cos(gait)), up = ease((t - 2) / 5);
                PaintFigure.rest();
                PaintFigure.bend(2, leg, 0, 0); PaintFigure.bend(3, leg * 0.6f, 0, 0); PaintFigure.bend(4, -leg * 0.6f, 0, 0); PaintFigure.bend(5, -leg, 0, 0); PaintFigure.bend(1, 0.12f * sin(gait * 2), 0, 0);
                BOAR.draw(m, x, bob - 1.6f * (1 - up) - crumble * 1.3f, z, 0.047f * (0.5f + 0.5f * up), a, 0.09f * sin(gait), -99, 99, 0.1f, 0xFFFFFFFF);
            }
            if (crumble > 0.25f && left > 0.05f) for (int k = 0; k < 4; k++) {                                  // it falls back to clods
                float e = (crumble - 0.25f) / 0.75f, b = k * 1.7f + i;
                clod(m, x + sin(b) * 1.3f * e, Math.max(0.15f, 1.1f + 0.3f * k + 2.2f * e - 4.2f * e * e), z + cos(b) * 1.3f * e, 0.45f * (1 - e * e), e * 6 + b);
            }
        }
        shoulders(m, t, left);
        sparks(m, 0, 0.3f, 0, r * 0.8f, clamp(t / 18), m.some(20, 8), 7, CHALK, ORANGE);
    }

    /** Red Ochre Guard: plates of painted clay fly up from the ground and close round you, a sun turns behind; at the end they burst off. */
    private void guard(MagicMesh m, float t, float dur) {
        float out = smooth((t - dur + 14) / 14), spin = 0.35f * sin(t * 0.04f);
        lie(m, ZIG, 0, 0.03f, 0, 1.25f * ease(t / 8), t * 0.015f, ORANGE, (1 - smooth((t - 40) / 30)) + out * (1 - out) * 2);
        for (int i = 0; i < 6; i++) {
            float come = ease((t - i * 2.6f) / 11), a = spin + (i == 0 ? PI / 2 : i == 1 ? -PI / 2 : i == 2 ? 0.05f : i == 3 ? PI - 0.05f : i == 4 ? 0.45f : PI - 0.45f);
            float hy = i < 2 ? 0.98f : i < 4 ? 1.3f : 0.42f, q = (i < 2 ? 0.62f : i < 4 ? 0.74f : 0.55f) + 1.5f * (1 - come) + 2.6f * out, y = hy * come + 1.4f * out - 3.2f * out * out + 0.02f * sin(t * 0.2f + i);
            if (come < 0.02f || out > 0.9f) continue;
            PaintFigure.rest(); PaintFigure.bend(0, (1 - come) * 5 + out * 7, out * 4, (1 - come) * 3);
            PaintFigure f = i < 2 ? BREAST : i < 4 ? PAULDRON : GREAVE;
            f.draw(m, sin(a) * q, y, cos(a) * q, (i < 2 ? 0.052f : i < 4 ? 0.046f : 0.05f) * (1 - 0.5f * out), i >= 2 && i < 4 ? a - PI / 2 : a, 0, -99, 99, 0.1f, 0xFFFFFFFF);
            if (t > 9 + i * 2.6f && t < 18 + i * 2.6f) sparks(m, sin(a) * q, y, cos(a) * q, 0.8f, (t - 9 - i * 2.6f) / 9, m.some(7, 3), i, CHALK, ORANGE);
        }
        float sun = span(t, 8, 20, dur - 14, dur - 4), c = cos(t * 0.04f) * sun * 0.8f, w = sin(t * 0.04f) * sun * 0.8f;
        sign(m, SUN, -0.75f, 2.55f, 0, 0, w, c, 0, c, -w, alpha(YEL, sun));
        if (out > 0 && out < 1) for (int i = 0; i < m.some(14, 6); i++) { float a = i * 2.4f, q = 0.8f + 2.8f * out * (0.6f + rnd(i, 2)); clod(m, sin(a) * q, Math.max(0.1f, 0.4f + rnd(i, 3) + 2 * out - 3.4f * out * out), cos(a) * q, 0.3f * (1 - out), out * 7 + i); }
    }

    /** Ochre Totem: the rite that raises it: dotted circle, hand prints, standing stones heaving up and a painted mask that rises over the pole (the pole itself is the mod's totem). */
    private void totem(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 12) / 12), open = ease(t / 8);
        lie(m, DOTS, 0, 0.04f, 0, 2.3f * open, t * 0.03f, ORANGE, left);
        for (int i = 0; i < 8; i++) {
            float a = i * TAU / 8 + 0.4f, up = ease((t - 2 - i) / 6);
            lie(m, PRINT, sin(a) * 1.45f, 0.06f, cos(a) * 1.45f, 0.32f * up, a, i % 2 == 0 ? RED : YEL, left);
            float b = a + TAU / 16, k = (t - i) / 14;
            put(m, STONE, sin(b) * 2.25f, -1.7f * (1 - up) - 1.4f * (1 - left), cos(b) * 2.25f, 0.04f + 0.012f * (i % 3), b + PI, 0);
            if (k > 0 && k < 1) dust(m, sin(b) * 2.3f, 0.3f, cos(b) * 2.3f, 0.4f + 0.6f * k, 0.8f * (1 - k), i, t, 0);
        }
        float e = t / 18;
        if (e < 1) for (int i = 0; i < 9; i++) { float a = i * TAU / 9, q = 0.7f + 2.6f * e; clod(m, sin(a) * q, Math.max(0.1f, 6 * e * (1 - e) * (1.2f + 0.3f * (i % 3))), cos(a) * q, 0.55f * (1 - e), e * 7 + i); }
        float rise = ease((t - 6) / 22), mask = span(t, 6, 16, dur - 14, dur - 2);
        view(m, SUN, 0, 3.2f + 1.5f * rise, 0, 1.65f * mask, t * 0.06f, ORANGE, mask * 0.9f);
        view(m, MASK, 0, 3.2f + 1.5f * rise + 0.001f, 0, 1.0f * mask, 0.08f * sin(t * 0.3f), CHALK, mask);
        for (int i = 0; i < m.some(14, 7); i++) {                                                              // pigment winding up into it
            float k = frac(t / 26 + i / 14f), a = i * 1.9f + t * 0.12f, q = 1.7f * (1 - 0.6f * k);
            view(m, PRINT, sin(a) * q, 0.1f + 3.6f * k, cos(a) * q, 0.3f * sin(PI * k), a, i % 3 == 0 ? YEL : RED, left);
        }
    }

    /** The clay armour both war pages forge: two painted shoulder plates that come up and ride round you. */
    private static void shoulders(MagicMesh m, float t, float left) {
        if (Math.abs(m.eye(0)) < 0.7f && Math.abs(m.eye(2)) < 0.6f) return;                                    // they would sweep through the wearer's own view
        float come = ease((t - 3) / 10);
        for (int s = -1; s <= 1; s += 2) {
            float a = t * 0.045f + s * PI / 2;
            put(m, PAULDRON, sin(a) * 0.62f, 1.3f * come, cos(a) * 0.62f, 0.042f * come * left, a - PI / 2, 0);
        }
    }

    /** War Paint, the cry: chevrons rush out and a painted eye opens on everyone's side of the ring (they are marked). */
    private void warCry(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur * 0.65f) / (dur * 0.35f)), g = ease(t / (dur * 0.6f));
        for (int i = 0; i < 10; i++) {
            float a = i * TAU / 10, q = 1.4f + (r - 2) * g;
            lie(m, CHEV, sin(a) * q, 0.06f, cos(a) * q, 0.75f, a, i % 2 == 0 ? RED : YEL, left);
            float pop = ease((t - 9 - i % 3 * 2) / 6);
            stand(m, EYE, sin(a + 0.31f) * (r - 0.3f), 1.4f, cos(a + 0.31f) * (r - 0.3f), 0.7f * pop, 0.7f * pop, a + 0.31f + PI, i % 2 == 0 ? YEL : CHALK, left * pop);
        }
        circle(m, 1.4f + (r - 1.8f) * g, 0.05f, 0.35f, t * 0.03f, ORANGE, 1, left);
        float mask = ease((t - 1) / 7) * left;
        view(m, SUN, 0, 3.4f, 0, 1.7f * mask, t * 0.07f, ORANGE, mask);
        view(m, MASK, 0, 3.41f, 0, 1.1f * mask, 0.1f * sin(t * 0.8f) * (1 - g), CHALK, mask);
    }

    /** War Paint, worn: three finger strokes wind up round you, hand prints slap on, a war mask looks down. */
    private void warPaint(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 16) / 16), draw = ease(t / 18), calm = smooth((t - 30) / 20);
        for (int arm = 0; arm < 3; arm++) {
            int n = 18;
            for (int i = 0; i < n; i++) {
                float f = i / (n - 1f), a = arm * TAU / 3 + f * 3.4f + t * 0.09f, q = mix(1.05f, 0.78f, f);
                SX[i] = sin(a) * q; SZ[i] = cos(a) * q; SY[i] = 0.14f + mix(1.25f, 0.55f, calm) * f; DX[i] = 0; DY[i] = mix(0.16f, 0.085f, calm); DZ[i] = 0;
            }
            strip(m, STROKE + 16, n, 1.4f, worn(DARK, left), draw);
            strip(m, STROKE, n, 1, worn(arm == 0 ? RED : arm == 1 ? CHALK : YEL, left), draw);
        }
        for (int i = 0; i < 4; i++) {
            float a = i * PI / 2 + t * 0.045f, slap = clamp((t - 6 - i * 4) / 4), q = mix(1.9f, 1.05f, ease(slap));
            stand(m, PRINT, sin(a) * q, 0.6f + 0.25f * (i % 2), cos(a) * q, 0.3f * (1.7f - 0.7f * ease(slap)) * (i % 2 == 0 ? 1 : -1), 0.3f * (1.7f - 0.7f * ease(slap)), a, i % 2 == 0 ? RED : ORANGE, slap * left);
        }
        shoulders(m, t, left);
        lie(m, CHEV, 0.95f, 0.04f, 0, 0.4f, PI / 2, RED, left); lie(m, CHEV, -0.95f, 0.04f, 0, 0.4f, -PI / 2, RED, left);
        lie(m, CHEV, 0, 0.04f, 0.95f, 0.4f, 0, YEL, left); lie(m, CHEV, 0, 0.04f, -0.95f, 0.4f, PI, YEL, left);
    }

    /** Ancestral Dance: tall painted ancestors dance round you between rite fires; gold rises where the healing reaches. */
    private void dance(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 12) / 12), open = ease(t / 10);
        lie(m, ZIG, 0, 0.03f, 0, 1.7f * open, t * 0.02f, ORANGE, left);
        for (int i = 0; i < 8; i++) {
            float a = i * TAU / 8 + t * 0.028f, q = r * 0.6f, up = ease((t - i * 1.2f) / 9) * left, step = frac(t / 12 + i * 0.5f), hop = 0.35f * Math.abs(sin(PI * step * 2));
            int frame = DANCE_A + ((int) (t / 6 + i) & 1);
            float h = 1.35f * up;
            stand(m, frame, sin(a) * q, h + 0.15f + hop, cos(a) * q, h * (step < 0.5f ? 0.92f : -0.92f), h, a + PI, i % 2 == 0 ? CHALK : YEL, up);
        }
        for (int i = 0; i < 4; i++) {
            float a = i * PI / 2 + PI / 4, q = 3.0f, up = ease((t - 2) / 8) * left;
            put(m, HEARTH, sin(a) * q, -0.6f * (1 - up), cos(a) * q, 0.045f, a, 0);
            for (int k = 0; k < 3; k++) tongue(m, sin(a) * q + 0.18f * sin(k * 2.1f), cos(a) * q + 0.18f * cos(k * 2.1f), (1.25f - 0.2f * k) * up, 0.28f * up, t, i * 3 + k, 0xFFB82A08, 0xFFFFC040);
        }
        float reach = 1 + (r - 1) * ease((t - 8) / 26);
        circle(m, reach * 0.96f, 0.05f, 0.45f, -t * 0.02f, YEL, 1, left * span(t, 8, 12, dur, dur + 1));
        for (int i = 0; i < m.some(22, 10); i++) {                                                            // life rising out of the ground
            float k = frac(t / 24 + rnd(i, 1)), a = i * 2.4f, q = 1.2f + (reach - 1.2f) * rnd(i, 2);
            view(m, i % 3 == 0 ? PRINT : DOTS, sin(a) * q, 0.2f + 3.0f * k, cos(a) * q, (i % 3 == 0 ? 0.24f : 0.2f) * sin(PI * k), 0, i % 2 == 0 ? YEL : CHALK, left);
        }
        float sun = span(t, 4, 18, dur - 14, dur - 2);
        lie(m, SUN, 0, 4.6f, 0, 2.0f * sun, t * 0.04f, YEL, sun);
    }

    /** Ochre Wall (the blocks themselves are real): slabs of red earth heave up along it, horns crown it and a hunt is painted before it. Turned: the wall runs along z from 0 to 4. */
    private void wall(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 16) / 16);
        for (int i = 0; i < 5; i++) {
            float z = 0.2f + 0.9f * i, up = ease((t - i * 1.3f) / 8) * left;
            put(m, SLAB, 0.45f, -2.6f * (1 - up), z, 0.085f + 0.014f * ((i * 2) % 3), PI / 2, 0);
            put(m, SLAB, -0.9f, -1.2f * (1 - up), z + 0.35f, 0.02f, -PI / 2, -0.2f);
            float k = (t - i * 1.3f) / 18;
            if (k > 0 && k < 1) { dust(m, -1.1f, 0.35f, z, 0.45f + 0.7f * k, 0.85f * (1 - k), i, t, 0); clod(m, -0.8f - 2 * k, Math.max(0.1f, 0.4f + 4 * k - 6 * k * k), z + 0.3f, 0.35f * (1 - k), k * 8 + i); }
            float fall = (t - dur + 16) / 16;
            if (fall > 0 && fall < 1) { dust(m, 0, 0.8f, z, 0.6f + 0.8f * fall, 0.9f * (1 - fall), i + 9, t, 0); clod(m, (i % 2 == 0 ? -1 : 1) * 1.6f * fall, Math.max(0.15f, 2.4f - 3.4f * fall * fall), z, 0.5f * (1 - fall), fall * 6 + i); }
        }
        float x = -0.72f, a = span(t, 10, 18, dur - 24, dur - 12), b = span(t, 16, 24, dur - 22, dur - 10), c = span(t, 22, 30, dur - 20, dur - 8);
        stand(m, BISON, x, 1.45f, 2.75f, -0.95f, 0.95f, -PI / 2, CHALK, a);
        stand(m, HUNTER, x, 1.3f, 0.85f, 0.85f, 0.9f, -PI / 2, YEL, b);
        stand(m, PRINT, x, 2.55f, 1.6f, 0.38f, 0.38f, -PI / 2, ORANGE, c);
        stand(m, PRINT, x, 2.6f, 3.65f, -0.34f, 0.34f, -PI / 2, CHALK, c);
        stand(m, ZIG, x, 0.35f, 2, 2.1f, 0.35f, -PI / 2, YEL, a);
    }

    /** Ochre Mire: thick red mud turning slowly; painted beasts and stones sink into it, and it heaves at every hurt. */
    private void mire(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 12) / 12), grow = ease(t / 9);
        pool(m, r * grow * left, t * 0.6f, 0.2f, 0xFF4A0E04, 0xFF9A3410, 1);
        lie(m, SPIRAL, 0, 0.28f, 0, r * 0.72f * grow, -t * 0.07f, ORANGE, left);
        float beat = frac(t / 10);
        lie(m, DOTS, 0, 0.3f, 0, r * (1 - 0.7f * beat), t * 0.02f, YEL, sin(PI * beat) * left);
        for (int i = 0; i < 6; i++) {                                                                          // drawn animals going under
            float k = frac(t / 44 + i / 6f), a = i * TAU / 6 + t * 0.022f, q = r * (0.78f - 0.3f * k), h = 0.9f, show = smooth(k * 6) * (1 - smooth((k - 0.82f) / 0.18f)) * left;
            h = 1.25f;
            float sink = h * (0.85f - 1.7f * k * k);
            stand(m, i % 3 == 0 ? DEER : i % 3 == 1 ? PIG : BISON, sin(a) * q, 0.2f + sink, cos(a) * q, h * (1 - 0.15f * k), h, a + PI, i % 2 == 0 ? CHALK : YEL, show);
            float b = a + TAU / 12;
            put(m, STONE, sin(b) * r * 0.62f, -0.3f - 0.8f * frac(t / 60 + i / 6f) - (1 - grow), cos(b) * r * 0.62f, 0.045f, b, 0.35f * sin(t * 0.09f + i * 2));
        }
        for (int i = 0; i < m.some(10, 5); i++) {
            float k = frac(t / 14 + rnd(i, 9)), a = i * 2.4f, q = r * (0.2f + 0.7f * rnd(i, 3));
            if (t < 6) break;
            drop(m, sin(a) * q, 0.18f + 0.5f * k, cos(a) * q, 0, 1, 0, 0.3f * sin(PI * k) * left, t, i);
        }
        float open = (t - 1) / 14;
        if (open > 0 && open < 1) for (int i = 0; i < 9; i++) { float a = i * TAU / 9; drop(m, sin(a) * r * (0.7f + 0.3f * open), 0.3f + 4.5f * open * (1 - open), cos(a) * r * (0.7f + 0.3f * open), sin(a), 1 - 2 * open, cos(a), 0.36f * (1 - open), t, i); }
    }

    /** Red Earth Rite: a great painted sun, a wave of red earth heaving outward, six totem poles that shoot up at the rim with rite fires between them. */
    private void rite(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 12) / 12), open = ease(t / 8);
        lie(m, SUN, 0, 0.04f, 0, r * 0.55f * open, -t * 0.03f, YEL, left);
        circle(m, r * 0.96f * open, 0.03f, 0.55f, t * 0.015f, RED, 1, left);
        circle(m, r * 0.72f * open, 0.05f, 0.2f, -t * 0.015f, CHALK, ease(t / 16), left);
        for (int ring = 0; ring < 3; ring++) {
            float q = 3.0f + ring * (r - 4.1f) / 2, born = 2 + ring * 6, k = (t - born) / 20;
            if (k <= 0 || k >= 1) continue;
            int n = m.some(6 + ring * 3, 4 + ring); float up = k < 0.25f ? ease(k / 0.25f) : 1 - smooth((k - 0.6f) / 0.4f);
            for (int i = 0; i < n; i++) {
                float a = i * TAU / n + ring * 0.5f;
                put(m, SLAB, sin(a) * q, -2.2f * (1 - up), cos(a) * q, 0.036f + 0.01f * ((i + ring) % 3), a, 0.28f);
                if (i % 2 == 0) { dust(m, sin(a) * (q + 0.5f), 0.4f, cos(a) * (q + 0.5f), 0.5f + 0.8f * k, 0.9f * (1 - k), i + ring * 9, t, 0); clod(m, sin(a) * (q + 2 * k), Math.max(0.1f, 0.6f + 9 * k * (1 - k)), cos(a) * (q + 2 * k), 0.4f * (1 - k), k * 9 + i); }
            }
        }
        for (int i = 0; i < 6; i++) {
            float a = i * TAU / 6, up = ease((t - 12 - i) / 8) * left, x = sin(a) * (r - 0.5f), z = cos(a) * (r - 0.5f);
            if (up > 0.02f) put(m, TOTEM, x, -4.2f * (1 - up), z, 0.056f, a + PI, 0);
            float k = (t - 12 - i) / 14;
            if (k > 0 && k < 1) dust(m, x, 0.5f, z, 0.6f + 1.1f * k, 0.9f * (1 - k), i + 40, t, 0);
            float b = a + PI / 6, fire = span(t, 20 + i, 27 + i, dur - 14, dur - 3), fx = sin(b) * (r - 0.5f), fz = cos(b) * (r - 0.5f);
            if (fire > 0.05f) { put(m, HEARTH, fx, 0, fz, 0.045f, b, 0); for (int f = 0; f < 3; f++) tongue(m, fx + 0.2f * sin(f * 2.1f), fz + 0.2f * cos(f * 2.1f), (1.8f - 0.3f * f) * fire, 0.36f * fire, t, i * 3 + f, 0xFFB02406, 0xFFFFB830); }
            lie(m, PRINT, sin(b) * 2.7f, 0.08f, cos(b) * 2.7f, 0.6f * ease((t - 4 - i) / 6), b, i % 2 == 0 ? CHALK : ORANGE, left);
        }
        float big = span(t, 10, 22, dur - 18, dur - 4);
        view(m, SUN, 0, 4.7f, 0, 1.9f * big, t * 0.05f, ORANGE, big);
        view(m, MASK, 0, 4.71f, 0, 1.2f * big, 0, CHALK, big);
    }

    // ------------------------------------------------------------------ hits
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        if (spell == 5 && Math.abs(p - 0.7f) > 0.005f && dur < 27) {                                             // the totem itself: 16 ticks its dart hits, 26 it falls, 22 it stands up (the zone's job)
            if (dur < 21) marked(m, t, dur); else if (dur > 23) crumble(m, t, dur, p);
            return true;
        }
        if (Math.abs(dur - 16) < 0.5f && p < 0.95f) { chant(m, t, dur); return true; }                        // the book's own chant circle is the same shape
        switch (spell) {
            case 0 -> splash(m, t, dur);
            case 2 -> heave(m, t, dur);
            case 7 -> cloud(m, t, dur, p);
            case 8 -> marked(m, t, dur);
            case 9 -> slap(m, t, dur);
            case 11 -> shatter(m, t, dur);
            default -> { return false; }
        }
        return true;
    }

    /** The totem falls apart: painted clods and dust round its foot. */
    private void crumble(MagicMesh m, float t, float dur, float p) {
        float h = t / dur;
        lie(m, SPLAT, 0, -0.95f, 0, 1.6f * p * ease(t / 5), 0.4f, RED, 1 - smooth((h - 0.6f) / 0.4f));
        for (int i = 0, n = m.some(16, 8); i < n; i++) {
            float a = i * 2.4f, q = (0.3f + 1.5f * rnd(i, 1)) * p * ease(h * 1.5f), y = Math.max(-0.85f, -0.8f + 2.6f * p * (i + 0.5f) / n + 1.2f * h - 6 * h * h);
            clod(m, sin(a) * q, y, cos(a) * q, (0.35f + 0.25f * rnd(i, 3)) * (1 - smooth((h - 0.6f) / 0.4f)), h * 7 + i);
        }
        for (int i = 0, n = m.some(6, 3); i < n; i++) { float a = i * TAU / n; dust(m, sin(a) * (0.6f + h) * p, -0.5f, cos(a) * (0.6f + h) * p, 0.5f + 0.6f * h, 0.85f * (1 - h), i, t, -1); }
    }

    /** The bolt bursts: a great splat of pigment flung up, down and round. */
    private void splash(MagicMesh m, float t, float dur) {
        float h = t / dur, left = 1 - smooth((h - 0.55f) / 0.45f), g = ease(t / 4);
        view(m, SPLAT, 0, 0.35f, 0, 2.3f * g, 0.3f, RED, left);
        view(m, SPLAT, 0, 0.35f, 0, 1.3f * g, -1.1f, ORANGE, left);
        view(m, SPIRAL, 0, 0.35f, 0, 0.75f * g, -t * 0.3f, YEL, left);
        lie(m, SPLAT, 0, -0.95f, 0, 2.1f * g, 1.7f, RED, left);
        FlowWet.dye(0xFF54100A, 0xFFC8441A, 0xFFFFC9A0);
        FlowWet.crown(m, 0, -0.9f, 0, 0, 1, 0, 1.55f, 1.5f, h, 9, 3, 1);
        for (int i = 0, n = m.some(12, 6); i < n; i++) {
            float a = i * 2.4f, v = 0.6f + rnd(i, 2), q = 2.4f * v * ease(h * 1.3f), y = 0.1f + 3.4f * (rnd(i, 3) - 0.2f) * h - 3.2f * h * h;
            if (y > -0.95f) drop(m, sin(a) * q, y, cos(a) * q, sin(a), 0.8f - 2.5f * h, cos(a), (0.14f + 0.12f * rnd(i, 4)) * (1 - 0.6f * h), t, i);
        }
    }

    /** The field's pulse: the paint in the middle leaps. */
    private void heave(MagicMesh m, float t, float dur) {
        float h = t / dur;
        circle(m, 0.6f + 2.4f * ease(h), -0.7f, 0.28f * (1 - h), h, ORANGE, 1, 1 - smooth((h - 0.6f) / 0.4f));
        FlowWet.dye(0xFF54100A, 0xFFC8441A, 0xFFFFC9A0);
        FlowWet.crown(m, 0, -0.9f, 0, 0, 1, 0, 1.3f, 1.4f, h, 8, 7, 1);
        for (int i = 0; i < 5; i++) clod(m, sin(i * 1.26f) * (0.5f + 1.6f * h), Math.max(-0.8f, -0.8f + 7 * h * (1 - h)), cos(i * 1.26f) * (0.5f + 1.6f * h), 0.36f * (1 - h), h * 8 + i);
    }

    /** Ochre Dust: rolling clouds of red pigment out to four blocks, hand prints tumbling in them. */
    private void cloud(MagicMesh m, float t, float dur, float p) {
        float h = t / dur, g = ease(h * 1.7f), left = 1 - smooth((h - 0.6f) / 0.4f), r = 3.1f * p;
        lie(m, DOTS, 0, -0.95f, 0, r * g, t * 0.04f, ORANGE, left);
        lie(m, SPLAT, 0, -0.93f, 0, r * 0.8f * g, t * 0.03f, RED, left);
        for (int i = 0, n = m.some(14, 8); i < n; i++) {
            float a = i * TAU / n, q = 1.5f + (r - 1.8f) * g * (0.9f + 0.2f * rnd(i, 1));
            dust(m, sin(a) * q, -0.65f + 0.3f * rnd(i, 2), cos(a) * q, 0.45f + 0.6f * g, left, i, t, -1);
            float b = a + 0.22f;
            if (i % 2 == 0) dust(m, sin(b) * q * 0.75f, -0.5f + 0.45f * g * rnd(i, 3), cos(b) * q * 0.75f, 0.4f + 0.4f * g, 0.75f * left, i + 20, t, -1);
            view(m, i % 3 == 0 ? SPLAT : PRINT, sin(b) * q * 1.08f, -0.4f + 2.4f * rnd(i, 4) * g - 0.7f * h * h, cos(b) * q * 1.08f, 0.34f * g, a + t * 0.2f, i % 3 == 0 ? YEL : RED, left);
        }
        for (int i = 0; i < 10; i++) { float a = i * 2.4f, q = 1.3f + (r - 1) * g * (0.6f + 0.4f * rnd(i, 6)); clod(m, sin(a) * q, Math.max(-0.85f, -0.8f + 4.5f * h * (0.4f + rnd(i, 7)) - 5 * h * h), cos(a) * q, 0.32f * (1 - h), h * 8 + i); }
        sparks(m, 0, -0.3f, 0, r * 1.15f, h, m.some(30, 12), 5, 0xFFFFC27A, 0xFFB8300E);
    }

    /** A dart strikes: the hunter's mark, a target of dots with an open eye in it. */
    private void marked(MagicMesh m, float t, float dur) {
        float h = t / dur, left = 1 - smooth((h - 0.6f) / 0.4f), snap = ease(t / 4), big = 1.6f - 0.6f * snap;
        view(m, DOTS, 0, 0.35f, 0, 1.75f * big * snap, t * 0.09f, YEL, left);
        view(m, EYE, 0, 0.35f, 0, 0.8f * big * snap, 0, CHALK, left);
        view(m, SPLAT, 0, -0.3f, 0, 1.0f * ease(t / 3), 1.2f, RED, left * (1 - h));
        lie(m, SPLAT, 0, -0.95f, 0, 1.2f * snap, 0.4f, RED, left);
        for (int i = 0, n = m.some(7, 4); i < n; i++) { float a = i * TAU / n + 0.3f, q = 1.7f * ease(h * 1.5f), y = 2.2f * h - 3 * h * h; drop(m, sin(a) * q, y, cos(a) * q, sin(a), 1 - 3 * h, cos(a), 0.15f * (1 - h), t, i); }
    }

    /** The hand lands: one great red print slapped over the target, little ones round its feet. */
    private void slap(MagicMesh m, float t, float dur) {
        float h = t / dur, left = 1 - smooth((h - 0.65f) / 0.35f), hit = ease(t / 3.5f), big = 2.2f - 1.2f * hit;
        view(m, SPLAT, 0, 0.45f, 0, 2.3f * hit, 0.9f, ORANGE, (1 - smooth((h - 0.2f) / 0.35f)) * hit);
        view(m, PRINT, 0, 0.75f - 0.25f * smooth(h), 0, 2.0f * big, 0, RED, left * smooth(t / 1.5f));
        view(m, EYE, 0, 0.45f - 0.25f * smooth(h), 0.0f, 0.55f * smooth((t - 4) / 3), 0, YEL, left);
        for (int i = 0; i < 5; i++) { float a = i * TAU / 5 + 0.5f, pop = ease((t - 2 - i) / 4); lie(m, PRINT, sin(a) * 2.0f, -0.95f, cos(a) * 2.0f, 0.55f * pop, a, i % 2 == 0 ? RED : ORANGE, left); }
        FlowWet.dye(0xFF54100A, 0xFFC8441A, 0xFFFFC9A0);
        FlowWet.crown(m, 0, -0.9f, 0, 0, 1, 0, 1.4f, 1.1f, h * 1.3f, 8, 5, 1);
        for (int i = 0; i < 5; i++) { float k = clamp((t - 4 - i) / 12); if (k > 0 && k < 1) drop(m, (i - 2) * 0.42f, -0.2f - 0.7f * k * k, 0, 0, -1, 0, 0.17f * (1 - 0.4f * k), t, i); }
    }

    /** The spear lands: it stands driven into the earth high over the target, red clay slabs and a plume of dust thrown up round it. */
    private void shatter(MagicMesh m, float t, float dur) {
        float h = t / dur, up = ease(t / 4), down = smooth((h - 0.68f) / 0.32f), left = 1 - down;
        lie(m, SPLAT, 0, -0.95f, 0, 2.7f * up, 0.7f, DEEP, left);
        lie(m, SUN, 0, -0.92f, 0, 1.9f * up, t * 0.05f, YEL, left);
        for (int i = 0; i < 9; i++) {
            float a = i * TAU / 9, q = 1.2f + 1.2f * up;
            put(m, SLAB, sin(a) * q, -0.6f - 3.4f * (1 - up) - 3.0f * down, cos(a) * q, 0.08f + 0.022f * (i % 3), a, 0.6f);
        }
        float stuck = 1 - smooth((h - 0.7f) / 0.2f), quake = 0.07f * sin(t * 2.6f) * (1 - smooth(h * 2));
        if (stuck > 0.05f) put(m, SPEAR, 0.25f, 2.5f + 1.5f * (1 - up) - 1.5f * (1 - stuck), 0, 0.14f * (0.6f + 0.4f * stuck), 0.3f, 1.43f + quake);
        float gape = ease(t / 5) * (1 - smooth((h - 0.3f) / 0.3f));                                           // two great strokes of the blow, high and wide
        for (int s = -1; s <= 1; s += 2) view(m, CHEV, 0, 2.6f + 1.0f * up, s * 2.6f * up, 1.35f * gape, -s * 0.9f, s < 0 ? CHALK : ORANGE, gape);
        for (int i = 0, n = m.some(14, 7); i < n; i++) {
            float a = i * 2.4f, q = 3.0f * ease(h * 1.4f) * (0.6f + 0.6f * rnd(i, 1)), y = -0.5f + 11f * h * (0.4f + rnd(i, 2)) - 11f * h * h;
            if (y > -0.9f) clod(m, sin(a) * q, y, cos(a) * q, (0.4f + 0.35f * rnd(i, 3)) * (1 - 0.4f * h), h * 9 + i);
        }
        for (int i = 0; i < m.some(9, 5); i++) { float a = i * TAU / 9 + 0.3f, q = 1.0f + 1.8f * ease(h * 1.6f); dust(m, sin(a) * q, -0.4f, cos(a) * q, 0.65f + 0.9f * h, 0.95f * (1 - h), i, t, -1); }
        for (int i = 0; i < 3; i++) dust(m, 0, -0.3f + 1.2f * i * up, (i - 1) * 0.35f, (0.9f - 0.15f * i) * up, 0.9f * (1 - smooth(h * 1.5f)), i + 30, t, -1);
        m.wave(0, -0.75f, 0, 0, 1, 0, 3.0f, clamp(h * 1.6f), 0xFFFFA050);
    }
    // ------------------------------------------------------------------ Ultimate: Crimson Earth Rite
    /** Huge brush strokes and handprints are painted over the field, totems and dancing clay slabs rise (0..180); then the painted earth erupts. */
    private void ultimate(MagicMesh m, float t, float dur, float r) {
        float age = t - 180, left = 1 - smooth((t - dur + 16) / 16), h = clamp(age / 26);
        for (int i = 0; i < 4; i++)                                        // four great strokes, one after the other, each a ring further out
            circle(m, r * (0.28f + 0.22f * i), 0.03f + 0.012f * i, 0.55f + 0.2f * i, i * 1.7f + t * (i % 2 == 0 ? 0.004f : -0.004f), i % 2 == 0 ? RED : i == 1 ? ORANGE : CHALK, ease((t - 8 - i * 30) / 26), left * (1 - smooth((age - 10) / 20)));
        lie(m, SUN, 0, 0.09f, 0, r * 0.22f * ease((t - 100) / 30), -t * 0.02f, YEL, left);
        for (int i = 0; i < m.some(14, 8); i++) {                               // handprints slapped down across the field
            float born = 20 + i * 10.5f, a = i * 2.39996f, q = r * (0.25f + 0.65f * rnd(i, 3)), k = ease((t - born) / 4);
            if (k <= 0) continue;
            lie(m, PRINT, sin(a) * q, 0.1f, cos(a) * q, (1.6f - 0.5f * k) * (0.8f + 0.4f * rnd(i, 4)), a, i % 3 == 0 ? CHALK : i % 3 == 1 ? ORANGE : RED, left);
            if (t - born < 12) dust(m, sin(a) * q, 0.4f, cos(a) * q, 0.6f + (t - born) * 0.12f, 0.9f * (1 - (t - born) / 12), i, t, 0);
        }
        for (int i = 0; i < 6; i++) {
            float a = i * TAU / 6, up = ease((t - 70 - i * 9) / 16) * (1 - smooth((age - 30) / 20)), x = sin(a) * r * 0.82f, z = cos(a) * r * 0.82f;
            if (up > 0.02f) put(m, TOTEM, x, -5.5f * (1 - up), z, 0.075f, a + PI, age > 0 ? 0.35f * h : 0);
            if (up > 0.02f && up < 1) dust(m, x, 0.5f, z, 1.6f, 0.8f * (1 - up), i + 40, t, 0);
            float fire = span(t, 100 + i * 5, 112 + i * 5, 180 + 20, 180 + 40), b = a + PI / 6, fx = sin(b) * r * 0.62f, fz = cos(b) * r * 0.62f;
            if (fire > 0.05f) for (int f = 0; f < 2; f++) tongue(m, fx + 0.3f * sin(f * 3.1f), fz + 0.3f * cos(f * 3.1f), (3.2f - f) * fire, 0.6f * fire, t, i * 3 + f, 0xFFB02406, 0xFFFFB830);
        }
        float big = span(t, 40, 90, 180 + 24, 180 + 48);
        view(m, SUN, 0, 9 + 0.4f * sin(t * 0.07f), 0, 4.2f * big, t * 0.03f, ORANGE, big);
        view(m, MASK, 0, 9.02f + 0.4f * sin(t * 0.07f), 0, 2.6f * big, 0, CHALK, big);
        if (age < 0) return;
        float open = ease(age / 8);
        pool(m, r * 0.5f * open, t, 0.7f * (1 - h), 0xFF5A1204, 0xFFD0481C, left);
        for (int ring = 0; ring < 3; ring++) {                             // the earth erupts outward, ring after ring
            float k = (age - ring * 4) / 26; if (k <= 0 || k >= 1) continue;
            int n = m.some(5 + ring * 2, 3 + ring); float q = r * (0.28f + 0.3f * ring), up = k < 0.2f ? ease(k / 0.2f) : 1 - smooth((k - 0.6f) / 0.4f);
            for (int i = 0; i < n; i++) {
                float a = i * TAU / n + ring * 0.5f;
                put(m, SLAB, sin(a) * q, -4.0f * (1 - up), cos(a) * q, 0.07f + 0.02f * ((i + ring) % 3), a, 0.35f);
                if (i % 2 == 1) clod(m, sin(a) * (q + 3 * k), Math.max(0.2f, 1 + 22 * k * (1 - k)), cos(a) * (q + 3 * k), 1.0f * (1 - k), k * 9 + i);
                if (i % 2 == 0) dust(m, sin(a) * (q + 1), 0.8f, cos(a) * (q + 1), 1.0f + 2.2f * k, 0.95f * (1 - k), i + ring * 9, t, 0);
            }
        }
        for (int i = 0; i < m.some(16, 8); i++) {                               // gouts of wet paint
            float a = i * 2.39996f, v = 0.25f + 0.35f * rnd(i, 8), up = 0.8f + 0.7f * rnd(i, 9), y = 1 + up * age - 0.045f * age * age;
            if (y > 0.1f && age < 34) drop(m, sin(a) * v * age, y, cos(a) * v * age, sin(a) * v, up - 0.09f * age, cos(a) * v, 0.45f, t, i);
        }
        circle(m, r * ease(age / 10), 0.14f, 1.4f * (1 - h) + 0.2f, age * 0.02f, ORANGE, 1, 1 - h);
    }
}
