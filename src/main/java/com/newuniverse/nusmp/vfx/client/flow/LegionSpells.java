package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Legion Magic: ranks of blocky soldiers of mana, shaped like chess pieces, ivory armour with crimson cloth, on a board of black and white. */
final class LegionSpells extends MagicArt {
    private static final String[] PAGES = {"legion_strike", "pawn_march", "muster_soldiers", "knight_gambit", "soldier_snare", "commanders_banner", "rook_barricade",
        "blink_castling", "gehenna_game", "endless_domination", "end_empress", "bishops_reach", "queens_charge", "checkmate_field"};
    private static final int STRIKE = 0, MARCH = 1, MUSTER = 2, GAMBIT = 3, SNARE = 4, BANNER = 5, WALL = 6, CASTLING = 7, GEHENNA = 8, DOMINION = 9, EMPRESS = 10, BISHOP = 11, QUEEN = 12, CHECKMATE = 13;
    private static final int KIT = picture("magic_kit_legion");
    private static final PaintFigure PAWN = new PaintFigure("legion_pawn", KIT), ROOK = new PaintFigure("legion_rook", KIT), MITRE = new PaintFigure("legion_bishop", KIT),
        QUEENF = new PaintFigure("legion_queen", KIT), RIDER = new PaintFigure("legion_rider", KIT), LANCE = new PaintFigure("legion_lance", KIT), FLAG = new PaintFigure("legion_banner", KIT),
        SHIELD = new PaintFigure("legion_shield", KIT), BRICK = new PaintFigure("legion_brick", KIT), MERLON = new PaintFigure("legion_merlon", KIT), GIANT = new PaintFigure("legion_colossus", KIT), STEED = new PaintFigure("legion_steed", KIT);
    /** The small ranks: pawn, rook, knight, bishop, queen, king. */
    private static final PaintFigure[] SMALL = {new PaintFigure("legion_sp", KIT), new PaintFigure("legion_sr", KIT), new PaintFigure("legion_sn", KIT), new PaintFigure("legion_sb", KIT), new PaintFigure("legion_sq", KIT), new PaintFigure("legion_sk", KIT)};
    /** A square of the board as a solid block: ivory, crimson, ebony. */
    private static final PaintFigure[] SQUARE = {new PaintFigure("legion_sqw", KIT), new PaintFigure("legion_sqr", KIT), new PaintFigure("legion_sqb", KIT)};
    private static final int W = 0, R = 1, B = 2;
    private static final int[] HOST = {0, 1, 2, 3, 4, 5, 3, 1}, GAME = {1, 2, 3, 4, 5, 3, 2, 1};

    private static final int WHITE = 0xFFFFFF, BLACKSIDE = 0x8A74A0, CRIMSON = 0xFFE0203F, DEEP = 0xFF6E0620, ROSE = 0xFFFF8090, GOLD = 0xFFE8B848, GOLDDARK = 0xFF7A4C10,
        IVORY = 0xFFF2E6E2, IVORYDARK = 0xFF9A8494, EBONY = 0xFF2C1C30, EBONYLIT = 0xFF5A3C5E;

    @Override String[] pages() { return PAGES; }

    // ------------------------------------------------------------------ shared pieces
    /** A firm figure is solid down to almost nothing: below 1 it falls apart pixel by pixel. */
    private static int tone(int rgb, float k) { return (k >= 0.999f ? 255 : (int) (clamp(k) * 19)) << 24 | rgb; }

    /** A soldier on its feet: {@code step} swings the legs, {@code right} and {@code left} raise the arms (radians forward), {@code form} 0..1 builds it from the ground up. */
    private void soldier(MagicMesh m, PaintFigure f, float x, float y, float z, float size, float yaw, float step, float right, float left, float tip, float form, float keep, int rgb) {
        keep *= clear(m, x, z);
        if (keep <= 0.02f || form <= 0.02f || size <= 0.002f) return;
        PaintFigure.rest();
        if (step != 0) { PaintFigure.bend(1, step, 0, 0); PaintFigure.bend(2, -step, 0, 0); }
        PaintFigure.bend(3, right, 0, 0); PaintFigure.bend(4, left, 0, 0);
        f.draw(m, x, y, z, size, yaw, tip, -99, form >= 1 ? 99 : 62 * size * form, 0.1f, tone(rgb, keep));
    }

    /** 0 where a figure would stand on your own camera, 1 from three blocks off. */
    private static float clear(MagicMesh m, float x, float z) { float dx = x - m.eye(0), dz = z - m.eye(2); return smooth(((float) Math.sqrt(dx * dx + dz * dz) - 1.5f) / 1.3f); }

    /** The red cold flame that stands off a soldier of mana. */
    private void aura(MagicMesh m, float x, float y, float z, float r, float high, float t, int seed, float on) {
        on *= clear(m, x, z);
        if (on <= 0.03f) return;
        for (int k = 0, n = m.some(5, 3); k < n; k++) {
            float a = k * TAU / n + seed, h = high * (0.65f + 0.35f * sin(t * 0.5f + k * 2.1f));
            for (int i = 0; i <= 4; i++) { float f = i / 4f, w = r * (1 - 0.35f * f) + 0.12f * sin(t * 0.6f + k - 4 * f); m.point(x + cos(a) * w, y + h * f, z + sin(a) * w, 0.24f * (1 - f) + 0.02f, alpha(f < 0.4f ? DEEP : CRIMSON, on * (1 - 0.75f * f))); }
            m.ribbon(FLAME, false, 0.8f, -t * 0.07f + k * 0.31f);
        }
    }

    /** One flat square of the board, turned about the upright by {@code turn}. */
    private static void tile(MagicMesh m, float x, float y, float z, float half, float turn, int colour) {
        if (half <= 0.02f) return;
        float c = cos(turn) * half, s = sin(turn) * half;
        m.node(x - c + s, y, z - s - c, 0.4f, 0.4f, colour); m.node(x + c + s, y, z + s - c, 0.4f, 0.4f, colour);
        m.node(x - c - s, y, z - s + c, 0.4f, 0.4f, colour); m.node(x + c - s, y, z + s + c, 0.4f, 0.4f, colour);
        m.net(MOON, false, 2);
    }

    /** A patch of chessboard, {@code n} by {@code n} squares of the size {@code cell}. */
    private static void patch(MagicMesh m, float x, float y, float z, int n, float cell, float open) {
        for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) {
            float ox = (i - (n - 1) * 0.5f) * cell, oz = (j - (n - 1) * 0.5f) * cell, k = smooth(open * 2.2f - 0.6f * (Math.abs(ox) + Math.abs(oz)) / (n * cell));
            tile(m, x + ox, y, z + oz, cell * 0.49f * k, 0, (i + j & 1) == 0 ? IVORY : EBONY);
        }
    }

    /** A square torn off the board, {@code half} its half width, turning as it flies. */
    private static void chip(MagicMesh m, float x, float y, float z, float half, float spin, float tip, int kind) {
        if (half <= 0.02f) return;
        PaintFigure.rest(); SQUARE[kind].draw(m, x, y, z, half / 8, spin, tip, -99, 99, 0.1f, 0xFFFFFFFF);
    }

    /** A ring on the ground that runs outward: a broad dark-red body with a pale lip. */
    private static void shock(MagicMesh m, float x, float y, float z, float r, float open, float wide, int body, int lip) {
        if (open <= 0 || open >= 1) return;
        float o = ease(open) * r, w = wide * (1 - 0.7f * open);
        for (int k = 0; k < 2; k++) {
            int n = 24;
            for (int i = 0; i <= n; i++) { float a = i * TAU / n, q = o + (k == 0 ? 0 : w * 0.3f); m.point(x + cos(a) * q, y + 0.06f * k, z + sin(a) * q, k == 0 ? w : w * 0.3f, alpha(k == 0 ? body : lip, 1 - open * open)); }
            m.blade(RIBBON, false, 0, 0.5f, 0, 0.6f, 0);
        }
        m.ring(0, Math.max(0.01f, o - w * 1.6f), alpha(body, 0)); m.ring(0, o, alpha(body, 0.85f * (1 - open))); m.ring(0, o + 0.4f * w, alpha(lip, 0));
        m.turned(SOFT, false, x, y + 0.03f, z, 0, 1, 0, 24, 0, 0, 0.5f, 0.5f, 0, EVEN);
    }

    /** Pointed rays of mana that spring up and out. */
    private static void rays(MagicMesh m, float x, float y, float z, float reach, float open, int many, float up, int salt) {
        if (open <= 0 || open >= 1) return;
        for (int i = 0, n = m.some(many, many / 2); i < n; i++) {
            float a = i * TAU / n + rnd(i, salt), e = up * (0.4f + 0.6f * rnd(i, salt + 3)), d = reach * ease(open), l = reach * 0.5f * (1 - open), dx = cos(a), dz = sin(a);
            m.streak(SPARK, false, x + dx * d * 0.6f, y + d * e, z + dz * d * 0.6f, dx * l, l * e * 1.4f, dz * l, 0.13f * reach * (1 - open) + 0.03f, alpha(DEEP, 0.9f), alpha(CRIMSON, 1 - open));
            m.streak(SPARK, true, x + dx * d * 0.6f, y + d * e, z + dz * d * 0.6f, dx * l * 0.8f, l * e * 1.1f, dz * l * 0.8f, 0.05f * reach * (1 - open) + 0.01f, alpha(ROSE, 0), alpha(IVORY, 1 - open));
        }
    }

    /** A crimson streamer through two ends that waves behind what flies. */
    private static void streamer(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float wave, float wide, float t, int phase, float on) {
        if (on <= 0.03f) return;
        for (int i = 0; i <= 10; i++) { float f = i / 10f, w = wave * f * sin(f * 9 - t * 1.4f + phase); m.point(mix(x1, x0, f), mix(y1, y0, f) + w * 0.6f, mix(z1, z0, f) + w, wide * (1 - 0.6f * f), alpha(f < 0.5f ? CRIMSON : DEEP, on * (1 - f * f))); }
        m.ribbon(RIBBON, false, 1.2f, -t * 0.1f);
    }

    // ------------------------------------------------------------------ the frames
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        switch (spell) {
            case STRIKE -> strike(m, t, dur, len);
            case MARCH -> march(m, t, dur, len);
            case GAMBIT -> gambit(m, t, dur, len);
            case CASTLING -> { castling(m, t, dur, len); OwnEye.ahead(m, 0, len, 1.6f); }
            case DOMINION -> lunge(m, t, dur, len);
            case EMPRESS -> merge(m, t, dur, len);
            case BISHOP -> bishop(m, t, dur, len);
            case QUEEN -> queen(m, t, dur, len);
            default -> { return false; }
        }
        return true;
    }

    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        switch (spell) {
            case MUSTER -> muster(m, t, dur, r);
            case SNARE -> snare(m, t, dur, r);
            case BANNER -> banner(m, t, dur, r);
            case WALL -> wall(m, t, dur, r);
            case CASTLING -> square(m, t, dur, r);
            case GEHENNA -> gehenna(m, t, dur, r);
            case DOMINION -> { domination(m, t, dur, r); OwnEye.calm(m, t, dur); }
            case EMPRESS -> empress(m, t, dur, r);
            case CHECKMATE -> checkmate(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }

    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        switch (spell) {
            case STRIKE -> planted(m, t, dur, p);
            case MARCH -> bash(m, t, dur, p);
            case GAMBIT -> horseshoe(m, t, dur, p);
            default -> { return false; }
        }
        return true;
    }

    // ------------------------------------------------------------------ the spells
    /** Legion Strike: a soldier at your shoulder throws his great lance; two pennants stream behind it. */
    private void strike(MagicMesh m, float t, float dur, float len) {
        float out = 1 - smooth((t - dur + 4) / 4), x = Math.min(len, 1.6f * t + 2.2f), f = x / Math.max(1, len), z = 1.7f * (1 - f * f * f), y = -0.15f + 0.5f * sin(PI * f);
        float thrown = smooth((t - 1) / 3);
        soldier(m, PAWN, -0.2f + 0.5f * thrown, -1.6f, 2.3f, 0.05f, PI / 2, 0.5f * thrown, mix(-0.6f, 1.5f, thrown), -0.5f, 0.2f * thrown, smooth(t / 2), 1 - smooth((t - 7) / 6), WHITE);
        PaintFigure.rest();
        LANCE.draw(m, x, y, z, 0.11f * (0.5f + 0.5f * smooth(t / 2)), PI / 2, 0, -99, 99, 0.1f, tone(WHITE, out));
        for (int k = 0; k < 3; k++) {
            float a = k * TAU / 3 + t * 0.5f, back = Math.max(1.9f, x - 15);
            streamer(m, back, y + 1.9f * sin(a), z + 2.6f * cos(a), x, y + 0.45f * sin(a), z + 0.45f * cos(a), 0.55f, 0.8f, t, k * 2, out);
        }
        for (int k = 0; k < 14; k++) {                                                                                    // the squares it tears up along its road
            float at = 1.8f + k * 1.55f; if (at > x) break;
            float age = (x - at) / 1.6f, up = sin(PI * clamp(age / 13)), side = (k & 1) == 0 ? 1 : -1;
            chip(m, at, -1.55f + 2.6f * up, side * (0.8f + 2.0f * smooth(age / 9)), 0.55f * up * out, age * 0.3f * side + k, 0.3f * age, (k & 1) == 0 ? W : R);
        }
        m.streak(SPARK, true, Math.max(1.9f, x - 5), y, z, Math.min(x - 1.9f, 5), 0, 0, 0.34f, alpha(ROSE, 0), alpha(IVORY, 0.8f * out));
        // the muster flash: eight squares of the board thrown open in a wheel round the shoulder
        float o = ease(t / 6), gone = smooth((t - 5) / 6);
        if (gone < 1) for (int k = 0; k < 8; k++) {
            float a = k * TAU / 8 + t * 0.12f, q = 1.5f + 0.9f * o, h = 0.27f * (1 - gone) * smooth(t + 0.5f);
            box(m, 2.1f + 0.5f * o, sin(a) * q, cos(a) * q, 0.05f, 0, 0, 0, cos(a) * h, -sin(a) * h, 0, sin(a) * h, cos(a) * h, (k & 1) == 0 ? IVORYDARK : EBONY, (k & 1) == 0 ? IVORY : CRIMSON, 1);
        }
        m.wave(2.2f, 0, 0, 1, 0, 0, 2.6f, t / 8, CRIMSON);
    }

    /** Where the lance ends: it stands planted in the ground and the board breaks round it. */
    private void planted(MagicMesh m, float t, float dur, float p) {
        float s = 1.3f * Math.max(1, p), e = t / dur, out = 1 - smooth((t - dur + 6) / 6), in = ease(t / 2.5f), lean = 1.05f, size = 0.082f * s, reach = 43 * size;
        float gx = -cos(lean) * reach - (1 - in) * 1.5f, gy = -1 + sin(lean) * reach + (1 - in) * 2;
        PaintFigure.rest();
        LANCE.draw(m, gx, gy, 0, size, PI / 2, lean, -99, 99, 0.1f, tone(WHITE, out));
        // its war flag snaps open on the shaft
        float open = ease((t - 2) / 5) * out;
        for (int j = 0; j <= 3; j++) for (int i = 0; i <= 7; i++) {
            float f = i / 7f, v = j / 3f, w = sin(f * 5 - t * 0.9f) * 0.3f * f, high = 1.7f * s * open * (1 - 0.45f * f);
            m.node(gx - f * 0.6f * s * open + w, gy + 1.0f - 0.25f * f - v * high, -f * 2.9f * s * open, 0.5f, 0.5f, alpha(j == 0 || j == 3 ? GOLD : j == 1 && i < 6 ? CRIMSON : (i & 1) == 0 ? CRIMSON : DEEP, out));
        }
        m.net(SOFT, false, 8);
        for (int i = 0; i < 6; i++) {                                                                                      // splinters driven up round it
            float a = i * TAU / 6 + 0.5f, d = 1.9f * s * ease(t / 4), h = (2.3f + 1.5f * (i % 2)) * s * ease((t - i * 0.3f) / 4) * out;
            if (h > 0.05f) point3(m, cos(a) * d, -1, sin(a) * d, cos(a) * h * 0.45f, h, sin(a) * h * 0.45f, 0.2f * s * out, 0.12f * s, 0.2f, 0.6f, 4, a, (i & 1) == 0 ? IVORYDARK : DEEP, (i & 1) == 0 ? IVORY : CRIMSON, 1);
        }
        float flash = 1 - smooth((t - 3) / 9);                                                                             // the pillar of the blow
        point3(m, 0, -0.95f, 0, 0, 5 * s * ease(t / 3), 0, 0.3f * s * flash, 0.2f * s * flash, 0.3f, 1, 5, t * 0.2f, CRIMSON, ROSE, 1);
        shock(m, 0, -0.95f, 0, 3 * s, t / 11, 0.55f, CRIMSON, IVORY);
        rays(m, 0, -0.9f, 0, 2.6f * s, (t - 0.5f) / 10, 11, 1, 5);
        for (int i = 0, n = m.some(12, 6); i < n; i++) {
            float a = i * 2.4f, d = 2 * s * ease(t / 8) * (0.5f + rnd(i, 3)), h = -0.9f + 5 * e * (1 - e) * (0.6f + rnd(i, 8));
            chip(m, cos(a) * d, h, sin(a) * d, 0.2f * s * out, a + t * 0.2f, t * 0.4f + i, (i & 1) == 0 ? W : B);
        }
        m.light(0, -0.2f, 0, 1.6f * s, CRIMSON, (1 - smooth(t / 6)));
    }

    /** Pawn March: one rank of the five, spear levelled and shield up, stamping a square of the board at every step. */
    private void march(MagicMesh m, float t, float dur, float len) {
        float x = Math.min(len, 1.9f + 0.45f * t * (len - 1.9f) / len), ground = -0.6f, out = 1 - smooth((t - dur + 4) / 4), walk = t < len / 0.45f ? sin(t * 1.15f) * 0.55f : 0;
        soldier(m, PAWN, x, ground + 0.08f * Math.abs(walk), 0, 0.074f * (1 + x / 40), PI / 2, walk, 1.25f, 0.5f, 0.1f, smooth(t / 3 + 0.15f), out, WHITE);
        for (int k = 0; k < 7; k++) {                                                                                    // the squares it leaves
            float at = x - 0.7f - k * 0.95f; if (at < 1.0f) break;
            tile(m, at, ground + 0.03f, 0, 0.45f * (1 - k * 0.11f) * out, 0, (k + (int) (x / 0.95f) & 1) == 0 ? IVORY : CRIMSON);
        }
        for (int i = 0; i <= 6; i++) { float a = -1.2f + 0.4f * i; m.point(x + 0.95f * cos(a), ground + 0.9f, 0.62f * sin(a), 0.6f * cos(a * 0.9f) + 0.05f, alpha(CRIMSON, 0.85f * out * smooth(t / 3))); }
        m.blade(FLAME, false, 1.5f, -t * 0.12f, 0, 1, 0);                                                              // the push of the shield wall
        for (int k = 0; k < 2; k++) streamer(m, Math.max(1.6f, x - 2.6f), ground + 0.9f + 0.9f * k, 0, x - 0.3f, ground + 0.9f + 0.7f * k, 0, 0.14f, 0.18f, t, k * 3, out * 0.9f);
    }

    /** Whom a pawn meets: a great shield slams into them and breaks into squares. */
    private void bash(MagicMesh m, float t, float dur, float p) {
        float e = t / dur, pop = ease(t / 2.5f), gone = smooth((t - 7) / (dur - 7)), x = mix(-0.9f, 0.1f, pop), s = 2.9f * pop * (1 - gone);
        if (s > 0.03f) { PaintFigure.rest(); SHIELD.draw(m, x, 1.05f, 0, s / 15, -PI / 2, -0.25f * (1 - pop) + 0.5f * gone, -99, 99, 0.1f, 0xFFFFFFFF); }
        if (t > 4) for (int i = 0, n = m.some(10, 5); i < n; i++) { float a = i * TAU / n, d = 2.4f * ease((t - 4) / 7); chip(m, x + (i % 3 - 1) * 0.5f * d, 1.0f + sin(a) * d * 1.1f - gone * gone, cos(a) * d * 1.5f, 0.38f * (1 - gone), a, t * 0.5f + i, (i & 1) == 0 ? W : R); }
        shock(m, 0, -0.95f, 0, 2.8f, t / 9, 0.45f, CRIMSON, GOLD);
        rays(m, 0, 0.8f, 0, 3.4f, t / 8, 10, 0.7f, 11);
        m.light(x - 0.2f, 0.4f, 0, 1.3f, ROSE, 1 - smooth(t / 5));
    }

    /** Muster Soldiers: a square of the board slams open and a tower guard rises on it, plants his shield and holds the ground. */
    private void muster(MagicMesh m, float t, float dur, float r) {
        float k = r / 3, out = 1 - smooth((t - dur + 7) / 7), rise = ease((t - 2) / 11);
        patch(m, 0, 0.04f, 0, 3, 0.8f * k * out + 0.01f, ease(t / 5));
        soldier(m, ROOK, 0, mix(-0.3f, 0, rise), 0, 0.064f * k, PI / 2, 0, mix(2.6f, 0, smooth((t - 10) / 4)), 0.25f, 0, rise * 1.02f, out, WHITE);
        aura(m, 0, 0.05f, 0, 1.15f * k, 3.4f * k, t, 1, smooth(t / 4) * out);
        float column = (1 - smooth((t - 10) / 8)) * smooth(t / 3);
        m.ring(0, 1.3f * k, alpha(CRIMSON, 0.7f * column)); m.ring(1.6f * k, 1.05f * k, alpha(CRIMSON, 0.45f * column)); m.ring(4.4f * k, 0.7f * k, alpha(ROSE, 0));
        m.turned(FLAME, false, 0, 0.05f, 0, 0, 1, 0, 16, 4, 1, -t * 0.09f, 0, 0.3f, RIM);
        shock(m, 0, 0.09f, 0, r * 0.95f, (t - 12) / 12, 0.3f, CRIMSON, GOLD);
        rays(m, 0, 0.1f, 0, 2.1f * k, (t - 12) / 10, 9, 0.6f, 2);
        if (t > 11 && t < 24) for (int i = 0, n = m.some(8, 4); i < n; i++) { float a = i * TAU / n + 0.4f, e = (t - 11) / 13; chip(m, cos(a) * (0.9f + 1.2f * e) * k, 0.1f + 3.2f * e * (1 - e), sin(a) * (0.9f + 1.2f * e) * k, 0.15f * (1 - e), a, e * 6 + i, (i & 1) == 0 ? W : B); }
    }

    /** Knight Gambit: the mounted knight rides the long side of the L, turns on a square and leaps in from the flank. */
    private void gambit(MagicMesh m, float t, float dur, float len) {
        float ground = -0.6f, out = 1 - smooth((t - dur + 6) / 6), first = clamp(t / 5), second = smooth((t - 5) / 3);
        float x = len * first, z = -3 * second, yaw = mix(PI / 2, PI, smooth((t - 4) / 2)), leap = 1.7f * sin(PI * second), gallop = t < 8 ? sin(t * 2.1f) : 0;
        if (t >= 8) z = -3 + 0.9f * ease((t - 8) / 6);                                                                    // it stands off after the blow
        PaintFigure.rest();
        PaintFigure.bend(1, 0.7f * gallop - 0.9f * second * (1 - smooth((t - 8) / 2)), 0, 0); PaintFigure.bend(2, 0.45f * gallop - 0.6f * second * (1 - smooth((t - 8) / 2)), 0, 0);
        PaintFigure.bend(3, -0.7f * gallop, 0, 0); PaintFigure.bend(4, -0.45f * gallop, 0, 0); PaintFigure.bend(5, 0.14f * gallop, 0, 0);
        RIDER.draw(m, x, ground + leap + 0.1f * Math.abs(gallop), z, 0.082f * (0.6f + 0.4f * smooth(t / 2)), yaw, t > 7 ? 0.22f * (1 - smooth((t - 8) / 4)) : 0, -99, 99, 0.1f, tone(WHITE, out));
        aura(m, x, ground + leap, z, 0.9f, 2.6f, t, 4, 0.8f * out);
        // the L of its move, square by square
        for (float d = 0; d <= x; d += 1.1f) tile(m, d, ground + 0.03f, 0, 0.53f * out * smooth((x - d) / 1.2f + 0.2f), 0, ((int) (d / 1.1f) & 1) == 0 ? IVORY : CRIMSON);
        for (float d = 1.1f; d <= 3 * second; d += 1.1f) tile(m, len, ground + 0.03f, -d, 0.53f * out, 0, ((int) (d / 1.1f) & 1) == 0 ? CRIMSON : IVORY);
        // two red wakes that bend with it
        for (int k = 0; k < 2; k++) {
            float h = ground + 0.8f + 1.1f * k;
            for (int i = 0; i <= 5; i++) { float f = i / 5f; m.point(mix(Math.max(0, x - 7), x, f), h, 0, 0.06f + 0.32f * f, alpha(CRIMSON, out * f)); }
            m.ribbon(RIBBON, false, 1, -t * 0.1f);
            if (second > 0) { for (int i = 0; i <= 5; i++) { float f = i / 5f; m.point(len, h + leap * f, z * f, 0.34f, alpha(CRIMSON, out)); } m.ribbon(RIBBON, false, 1, -t * 0.1f); }
        }
        m.wave(0, ground + 1, 0, 1, 0, 0, 2.2f, t / 7, GOLD);
    }

    /** Where the knight strikes: his iron shoe is stamped into the ground and an L of the board is torn up into the air. */
    private void horseshoe(MagicMesh m, float t, float dur, float p) {
        float e = t / dur, out = 1 - smooth((t - dur + 7) / 7), up = ease(t / 8);
        for (int k = 0; k < 2; k++) {
            for (int i = 0; i <= 16; i++) { float a = -2.45f + 4.9f * i / 16, q = (k == 0 ? 1.7f : 1.7f) * ease(t / 3) * p; m.point(cos(a) * q, -0.93f + 0.05f * k, sin(a) * q, (k == 0 ? 0.42f : 0.16f) * out, alpha(k == 0 ? GOLDDARK : GOLD, 1)); }
            m.blade(SOFT, false, 0, 0.5f, 0, 0.3f, 0);
        }
        for (int i = 0; i < 6; i++) {                                                                                    // three squares long, two across
            float oz = i < 4 ? (i - 1.5f) * 1.15f : 1.5f * 1.15f, ox = i < 4 ? 0 : (i - 3) * 1.15f, late = i * 0.6f, h = -0.9f + 2.9f * ease((t - late) / 9) * (0.75f + 0.25f * rnd(i, 4)) - 1.6f * smooth((t - 14) / 9);
            h = h * 1.35f + 1.3f * up * (1 - smooth((t - 14) / 9));
            chip(m, ox * p * 1.6f, h * 0.8f - 0.2f, oz * p * 1.6f, 0.54f * p * out, 0.6f * smooth((t - late) / 12) * (i % 2 * 2 - 1), 0.8f * smooth((t - late - 2) / 14) * (rnd(i, 9) - 0.5f), (i & 1) == 0 ? W : R);
            m.streak(SPARK, false, ox * p * 1.6f, -0.9f, oz * p * 1.6f, 0, Math.max(0.01f, h * 0.8f + 0.7f), 0, 0.3f * p, alpha(CRIMSON, 0.8f * out * (1 - e)), alpha(ROSE, 0));
        }
        float drop = clamp(t / 4), keep = out * clear(m, 0, 0);                                                        // the great knight of the board falls on him
        if (keep > 0.02f) { PaintFigure.rest(); STEED.draw(m, 0, -1 + 6 * (1 - drop * drop) + 0.25f * sin(PI * clamp((t - 4) / 4)), 0, 0.078f * p, 0.35f, 0.12f * (1 - drop), -99, 99, 0.1f, tone(WHITE, keep)); }
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6, lit = span(t, 3, 4, 7, 14); m.streak(SPARK, false, cos(a) * 1.5f * p, -0.9f, sin(a) * 1.5f * p, 0, 5.5f * p * ease((t - 3) / 5) + 0.01f, 0, 0.22f * p, alpha(CRIMSON, lit), alpha(ROSE, 0)); }
        shock(m, 0, -0.95f, 0, 3 * p, t / 12, 0.5f, CRIMSON, IVORY);
        rays(m, 0, -0.7f, 0, 2.9f * p, t / 11, 11, 1.4f, 17);
        m.light(0, 0, 0, 1.8f * p, ROSE, 1 - smooth(t / 6));
    }

    /** Soldier Snare: three pawns rush in and cross their spears over the one they hold; red bands close round him. */
    private void snare(MagicMesh m, float t, float dur, float r) {
        float out = 1 - smooth((t - dur + 7) / 7), rush = ease(t / 5), ring = r / 1.6f, d = mix(3.3f, 1.45f, rush) * ring, hit = smooth((t - 3) / 3), strain = 0.03f * sin(t * 1.6f);
        for (int n = 0; n < 3; n++) {
            float a = n * TAU / 3, x = cos(a) * d, z = sin(a) * d;
            soldier(m, PAWN, x, 0, z, 0.06f * ring, (float) Math.atan2(-x, -z), t < 5 ? sin(t * 1.6f) * 0.6f : 0, mix(0.1f, 0.78f, hit) + strain, mix(0.2f, 0.9f, hit), 0.14f * hit, smooth(t / 2 + 0.3f), out, WHITE);
            aura(m, x, 0.02f, z, 0.6f * ring, 2.4f * ring, t, n, 0.6f * out);
            tile(m, x, 0.04f, z, 0.6f * rush * out, a, (n & 1) == 0 ? IVORY : EBONY);
            // the bind that runs from his shield to the next man's
            float b = a + TAU / 3;
            for (int k = 0; k < 2; k++) {
                for (int i = 0; i <= 4; i++) { float f = i / 4f; m.point(mix(x, cos(b) * d, f) * 0.78f, 0.55f + 0.8f * k - 0.12f * sin(PI * f), mix(z, sin(b) * d, f) * 0.78f, 0.17f * hit * out + 0.001f, k == 0 ? CRIMSON : DEEP); }
                m.ribbon(CHAIN, false, 4, 0);
            }
        }
        shock(m, 0, 0.08f, 0, 2.8f * ring, (t - 4) / 10, 0.4f, CRIMSON, IVORY);
        rays(m, 0, 2.1f * ring, 0, 1.5f, (t - 5) / 9, 8, 0.4f, 23);
        // checked: a red square hangs over him, turning
        float mark = 1.45f * hit * out, y = 4.2f * ring + 0.12f * sin(t * 0.25f), c = cos(t * 0.12f), s = sin(t * 0.12f);
        chip(m, 0, y, 0, 0.36f * mark, t * 0.12f, 0, R);
        for (int i = 0; i < 4; i++) { float q = i * PI / 2; chip(m, (c * cos(q) - s * sin(q)) * 0.72f * mark, y, (s * cos(q) + c * sin(q)) * 0.72f * mark, 0.18f * mark, -t * 0.12f, 0, W); }
    }

    /** Commander's Banner: a great war banner is slammed into the ground beside you and the call runs out to every ally. */
    private void banner(MagicMesh m, float t, float dur, float r) {
        float out = 1 - smooth((t - dur + 10) / 10), fall = 1 - ease(t / 4), bx = 1.6f, bz = 2.6f;
        PaintFigure.rest();
        for (int k = 1; k <= 3; k++) PaintFigure.bend(k, (0.1f + 0.12f * sin(t * 0.33f - k * 1.1f)) * smooth(t / 6), 0.1f * sin(t * 0.21f - k), 0);
        FLAG.draw(m, bx, 6 * fall, bz, 0.058f, -PI / 2 + 0.25f, 0, -99, 99, 0.1f, tone(WHITE, out));
        patch(m, bx, 0.04f, bz, 3, 0.66f * out + 0.01f, ease((t - 3) / 5));
        shock(m, bx, 0.09f, bz, 3, (t - 4) / 10, 0.45f, CRIMSON, IVORY);
        shock(m, 0, 0.09f, 0, r, (t - 5) / 18, 0.8f, GOLDDARK, GOLD);
        shock(m, 0, 0.12f, 0, r, (t - 13) / 18, 0.55f, CRIMSON, ROSE);
        rays(m, bx, 0.1f, bz, 2.3f, (t - 4) / 10, 8, 0.8f, 29);
        // the pennants of the whole line rise where the call reaches
        for (int i = 0; i < 10; i++) {
            float a = i * TAU / 10 + 0.3f, up = ease((t - 14 - i * 0.4f) / 8) * out, x = cos(a) * r * 0.92f, z = sin(a) * r * 0.92f;
            if (up <= 0.02f) continue;
            point3(m, x, 0, z, 0, 2.6f * up, 0, 0.09f, 0.09f, 0.8f, 1, 4, 0, GOLDDARK, GOLD, 1);
            for (int q = 0; q <= 4; q++) { float f = q / 4f, w = 0.16f * f * sin(t * 0.5f - f * 4 + i); m.point(x - sin(a) * (f * 1.3f * up) + cos(a) * w, 2.2f * up - 0.15f * f, z + cos(a) * (f * 1.3f * up) + sin(a) * w, 0.34f * up * (1 - 0.8f * f), (i & 1) == 0 ? CRIMSON : GOLD); }
            m.blade(SOFT, false, 0, 0.5f, 0, 1, 0);
        }
        // their step quickens: gold chevrons climb round the caster
        for (int i = 0, n = m.some(9, 5); i < n; i++) {
            float a = i * 2.4f, q = 1.5f + 1.4f * rnd(i, 7), h = 0.2f + frac(t * 0.035f + i * 0.21f) * 2.6f, x = cos(a) * q, z = sin(a) * q, on = smooth((t - 8) / 6) * out * sin(PI * clamp(h / 2.8f)), sx = -sin(a) * 0.3f, sz = cos(a) * 0.3f;
            m.point(x - sx * 0.7f, h - 0.18f, z - sz * 0.7f, 0.06f * on, GOLD); m.point(x, h, z, 0.09f * on, IVORY); m.point(x + sx * 0.7f, h - 0.18f, z + sz * 0.7f, 0.06f * on, GOLD);
            m.ribbon(SOFT, false, 0, 0.5f);
        }
        m.halo(bx, 4.2f, bz, 1.2f, 2.6f, alpha(CRIMSON, 0.35f * out * smooth(t / 5)));
    }

    /** Rook Barricade: rooks drop out of the air and pile into a wall, battlements and two flying towers. */
    private void wall(MagicMesh m, float t, float dur, float r) {
        float out = 1 - smooth((t - dur + 8) / 8), size = 1.02f / 16 * r / 3;
        PaintFigure.rest();
        for (int w = -2; w <= 2; w++) for (int h = 0; h < 3; h++) {
            float late = h * 3.4f + Math.abs(w) * 0.7f, f = clamp((t - late) / 5), y = h * 1.0f + (1 - f * f) * 6;
            if (t < late) continue;
            BRICK.draw(m, 0, y, w, size, PI / 2, 0, -99, 99, 0.1f, tone((w + h & 1) == 0 ? WHITE : 0xD8C8D4, out));
        }
        for (int w = -2; w <= 2; w++) {                                                                                   // the crown of the wall
            float late = 13 + Math.abs(w), f = clamp((t - late) / 4);
            if (t >= late) MERLON.draw(m, 0, 3 + (1 - f * f) * 4, w, size * 0.93f, PI / 2, 0, -99, 99, 0.1f, tone(WHITE, out));
        }
        for (int e = -1; e <= 1; e += 2) {                                                                                // the two towers at its ends
            float z = 3.15f * e;
            for (int h = 0; h < 3; h++) { float late = 4 + h * 2.6f, f = clamp((t - late) / 5); if (t >= late) BRICK.draw(m, 0, h * 1.06f + (1 - f * f) * 6, z, size * 1.12f, PI / 2, 0, -99, 99, 0.1f, tone(WHITE, out)); }
            float f = clamp((t - 17) / 4);
            if (t >= 17) MERLON.draw(m, 0, 3.18f + (1 - f * f) * 4, z, size * 1.18f, PI / 2, 0, -99, 99, 0.1f, tone(WHITE, out));
            float up = ease((t - 21) / 6) * out;
            if (up > 0.02f) {
                point3(m, 0, 3.8f, z, 0, 1.7f * up, 0, 0.08f, 0.08f, 0.8f, 1, 4, 0, GOLDDARK, GOLD, 1);
                for (int q = 0; q <= 5; q++) { float g = q / 5f; m.point(0.14f * g * sin(t * 0.6f - g * 5), 5.1f - 0.1f * g, z + e * g * 1.25f * up, 0.36f * up * (1 - 0.65f * g), alpha(CRIMSON, 1)); }
                m.blade(SOFT, false, 0, 0.5f, 0, 1, 0);
            }
            aura(m, 0, 0.02f, z, 0.95f, 3.4f, t, e + 2, 0.55f * out * smooth((t - 8) / 6));
        }
        shock(m, 0, 0.07f, 0, 4.6f, (t - 6) / 12, 0.55f, CRIMSON, IVORY);
        shock(m, 0, 0.07f, 0, 3.8f, (t - 15) / 10, 0.3f, GOLDDARK, GOLD);
        for (int i = 0, n = m.some(14, 7); i < n; i++) {                                                                  // the dust of the fall
            float z = (rnd(i, 1) - 0.5f) * 6, age = t - 5 - rnd(i, 2) * 8, e = age / 14; if (age <= 0 || e >= 1) continue;
            float side = (i & 1) == 0 ? 1 : -1;
            m.sprite(CLOUD, false, side * (0.65f + 1.1f * ease(e)), 0.3f + 0.6f * e, z, 0.35f + 0.55f * e, i, alpha(0xFFB7A4A8, 0.75f * (1 - e)));
        }
    }

    /** Blink Castling: two pieces cross the board at once, the rook one way and the king the other, on two arcs. */
    private void castling(MagicMesh m, float t, float dur, float len) {
        float out = 1 - smooth((t - dur + 6) / 6), go = smooth(t / (0.75f * dur));
        for (int k = 0; k < 2; k++) {
            float side = k == 0 ? 1 : -1, at = k == 0 ? go : 1 - go;
            for (int o = 0; o < 2; o++) {
                for (int i = 0; i <= 14; i++) {
                    float tail = i / 14f, f = k == 0 ? mix(Math.max(0, at - 0.6f), at, tail) : mix(Math.min(1, at + 0.6f), at, tail), bow = sin(PI * f);
                    m.point(len * f, 1.35f * bow - 0.2f + 0.1f * o, side * 2.5f * bow, (o == 0 ? 0.42f : 0.13f) * (0.15f + 0.85f * tail), alpha(o == 0 ? (k == 0 ? CRIMSON : DEEP) : (k == 0 ? IVORY : ROSE), out * smooth(tail * 2.5f)));
                }
                m.ribbon(o == 0 ? RIBBON : SOFT, false, o == 0 ? 2 : 0, o == 0 ? -t * 0.12f : 0.5f);
            }
            float bow = sin(PI * at), near = smooth(Math.min(at, 1 - at) * len / 1.6f + 0.25f), x = len * at, y = 1.35f * bow - 0.95f, z = side * 2.5f * bow;
            soldier(m, SMALL[k == 0 ? 1 : 5], x, y, z, 0.056f * (0.45f + 0.55f * bow), t * 0.55f * side + PI / 2, 0, 0, 0, 0, 1, out * near, k == 0 ? WHITE : 0xFF8090);
            tile(m, x, y - 0.05f, z, 0.62f * bow * out, t * 0.3f * side, k == 0 ? IVORY : EBONY);
        }
        float pass = (t - 0.37f * dur) / 7;                                                                               // as they pass, the board flashes between them
        if (pass > 0 && pass < 1) { float x = len * 0.5f; m.wave(x, 1, 0, 1, 0, 0, 2.8f, pass, CRIMSON); m.light(x, 1, 0, 1.2f, ROSE, 1 - pass); for (int i = 0; i < 4; i++) { float a = i * PI / 2 + PI / 4; m.streak(SPARK, true, x, 1, 0, 0, sin(a) * 2.4f * ease(pass), cos(a) * 2.4f * ease(pass), 0.2f * (1 - pass), alpha(ROSE, 0.4f), alpha(IVORY, 1 - pass)); } }
    }

    /** Both ends of the castling: a two-coloured square turns underfoot, four squares flip up round it and light twists upward. */
    private void square(MagicMesh m, float t, float dur, float r) {
        float out = 1 - smooth((t - dur + 7) / 7), open = ease(t / 4), k = r / 1.8f;
        float turn = (1 - open) * PI / 2;
        for (int i = 0; i < 4; i++) {
            float a = turn + PI / 4 + i * PI / 2;
            tile(m, cos(a) * 1.0f * k * open, 0.05f, sin(a) * 1.0f * k * open, 0.52f * k * open * out, turn, (i & 1) == 0 ? IVORY : EBONY);
            float b = i * PI / 2 + t * 0.07f, h = 0.5f + 1.9f * ease((t - 1) / 9), d = 2.1f * k;
            chip(m, cos(b) * d, h, sin(b) * d, 0.32f * k * out * open, PI / 2 - b, 1.35f, (i & 1) == 0 ? R : W);
        }
        swirl(m, 0.05f, 4.4f * ease(t / 8), 2.1f * k, 1.9f * k, 3, t * 0.3f, 0.34f, CRIMSON, ROSE, out);
        // the sign of the move over the square: a tower's battlement
        float crown = ease((t - 2) / 5) * out, y = 3.9f + 0.6f * smooth(t / dur);
        chip(m, 0, y, 0, 0.62f * crown, t * 0.14f, 0, W);
        for (int i = 0; i < 4; i++) { float a = t * 0.14f + i * PI / 2 + PI / 4; chip(m, cos(a) * 0.62f * crown, y + 0.4f * crown, sin(a) * 0.62f * crown, 0.22f * crown, t * 0.14f, 0, R); }
        shock(m, 0, 0.08f, 0, 2.6f * k, t / 11, 0.36f, CRIMSON, IVORY);
        m.halo(0, 1.4f, 0, 1, 1.6f, alpha(CRIMSON, 0.35f * out * (1 - smooth(t / 12))));
    }

    /** Gehenna Game: a round board of black and white unfolds, hell-red between its squares, and eight pieces circle it striking. */
    private void gehenna(MagicMesh m, float t, float dur, float r) {
        float out = 1 - smooth((t - dur + 10) / 10), cell = r / 4;
        for (int i = 0; i < 8; i++) for (int j = 0; j < 8; j++) {                                                         // the squares flip open from the middle outward
            float x = (i - 3.5f) * cell, z = (j - 3.5f) * cell, d = (float) Math.sqrt(x * x + z * z);
            if (d > r * 1.02f) continue;
            float open = ease((t - d / r * 9) / 6) * out;
            tile(m, x, 0.07f + (1 - open) * 1.4f, z, cell * 0.47f * open, (1 - open) * 2, (i + j & 1) == 0 ? IVORY : EBONY);
        }
        float open = ease(t / 14);
        for (int o = 0; o < 2; o++) {                                                                                     // the rim
            for (int i = 0; i <= 40; i++) { float a = i * TAU / 40 - t * 0.02f; m.point(cos(a) * r * open * (1.03f + 0.05f * o), 0.1f + 0.04f * o, sin(a) * r * open * (1.03f + 0.05f * o), (o == 0 ? 0.42f : 0.13f) * out + 0.001f, o == 0 ? CRIMSON : GOLD); }
            m.blade(RIBBON, false, 0, 0.5f, 0, o == 0 ? 0.8f : 0.3f, 0);
        }
        for (int i = 0, n = m.some(28, 12); i < n; i++) { float a = i * TAU / n + t * 0.01f; tongue(m, cos(a) * r * 1.02f, sin(a) * r * 1.02f, 1.5f * open * out * (0.6f + 0.4f * sin(t * 0.3f + i * 1.7f)), 0.42f, t, i, DEEP, CRIMSON); }
        for (int n = 0; n < 8; n++) {                                                                                     // the players
            float a = n * PI / 4 + t * 0.06f, q = r * 0.75f, x = cos(a) * q, z = sin(a) * q, up = ease((t - 6 - n) / 8), beat = frac((t + n * 2.5f) / 10), strike = sin(PI * clamp(beat / 0.4f));
            float hop = GAME[n] == 2 ? 0.9f * strike : 0.18f * strike;
            soldier(m, SMALL[GAME[n]], x, 0.1f + hop, z, 0.074f * r / 7, (float) Math.atan2(-sin(a), cos(a)), 0.3f * sin(t * 0.5f + n), 0.3f + 1.0f * strike, 0.2f, 0.18f * strike, up, out, (n & 1) == 0 ? WHITE : BLACKSIDE);
            aura(m, x, 0.1f, z, 0.8f * r / 7, 2.5f * up, t, n, 0.55f * out * up);
            if (beat < 0.5f && up > 0.9f && out > 0.5f) {                                                                 // its stroke
                float s = beat / 0.5f;
                for (int i = 0; i <= 6; i++) { float f = i / 6f, b = a + 0.05f - 0.34f + 0.68f * f * ease(s * 2), d = q + 1.35f * sin(PI * f) * (0.4f + s); m.point(cos(b) * d, 1.3f - 0.5f * f, sin(b) * d, 0.34f * sin(PI * f) * (1 - s) + 0.001f, alpha(f > 0.5f ? IVORY : CRIMSON, 1 - s * s)); }
                m.blade(RIBBON, false, 0, 0.5f, 0, 1, 0);
            }
        }
        shock(m, 0, 0.12f, 0, r, t / 14, 0.7f, CRIMSON, IVORY);
        float pulse = frac(t / 40);
        if (t > 30) shock(m, 0, 0.11f, 0, r * 0.95f, pulse * 1.7f, 0.3f, DEEP, CRIMSON);
        // the game's master: a crowned square turns over the middle
        float c = open * out, y = 4.2f + 0.25f * sin(t * 0.11f);
        chip(m, 0, y, 0, 0.7f * c, t * 0.07f, 0.6f * sin(t * 0.05f), R);
        for (int i = 0; i < 8; i++) { float a = i * PI / 4 - t * 0.09f; chip(m, cos(a) * 1.4f, y + 0.18f * sin(a * 2 + t * 0.2f), sin(a) * 1.4f, 0.22f * c, -a, 0, (i & 1) == 0 ? W : B); }
    }

    /** Endless Domination: eight soldiers rise and wheel round you, weapons levelled outward, a red wake behind every one. */
    private void domination(MagicMesh m, float t, float dur, float r) {
        float out = 1 - smooth((t - dur + 14) / 14);
        for (int n = 0; n < 8; n++) {
            float a = n * PI / 4 + t * 0.1f, x = cos(a) * r, z = sin(a) * r, up = ease((t - n * 1.2f) / 12), y = 0.3f + 0.18f * sin(t * 0.2f + n * 1.9f);
            soldier(m, SMALL[HOST[n]], x, y * up, z, 0.053f, (float) Math.atan2(cos(a) - 0.8f * sin(a), sin(a) + 0.8f * cos(a)), 0, 1.25f + 0.2f * sin(t * 0.6f + n), 0.55f, 0.14f, up, out, WHITE);
            for (int o = 0; o < 2; o++) {                                                                                 // its wake, along the circle
                for (int i = 0; i <= 6; i++) { float f = i / 6f, b = a - 0.72f * (1 - f), q = r + 0.1f * o; m.point(cos(b) * q, y * up + 1.05f + 0.75f * o - 0.3f * (1 - f) * o, sin(b) * q, (o == 0 ? 0.5f : 0.14f) * f * out * up + 0.001f, alpha(o == 0 ? CRIMSON : ROSE, f)); }
                m.ribbon(FLAME, false, 1, -t * 0.09f + n * 0.3f);
            }
            tile(m, x, 0.05f, z, 0.55f * up * out, a, (n & 1) == 0 ? IVORY : EBONY);
        }
        // the ring of the board that turns with them
        for (int i = 0; i < 24; i++) { float a = i * TAU / 24 + t * 0.1f; tile(m, cos(a) * (r - 1.15f), 0.03f, sin(a) * (r - 1.15f), 0.3f * out * smooth(t / 8 - i * 0.05f), a, (i & 1) == 0 ? CRIMSON : EBONY); }
        for (int k = 0; k < 2; k++) shock(m, 0, 0.1f, 0, r + 3, (t - 6 * k) / 20, 0.6f, CRIMSON, IVORY);
        float beat = frac(t / 60) * 60;
        if (t > 40) shock(m, 0, 0.08f, 0, r + 1.6f, beat / 14, 0.28f, DEEP, CRIMSON);
    }

    /** The lunge of the wheel: a soldier of light drives his point into a foe. */
    private void lunge(MagicMesh m, float t, float dur, float len) {
        float go = ease(t / (0.45f * dur)), out = 1 - smooth((t - dur + 5) / 5), x = Math.max(0.2f, len * go - 1.2f);
        soldier(m, SMALL[0], x, -1.05f, 0, 0.082f, PI / 2, 0.6f, 1.5f, 0.6f, 0.35f, 1, out * smooth(t), WHITE);
        for (int k = 0; k < 3; k++) streamer(m, 0, 1.3f * k - 0.7f, 2.3f * (k - 1), x, 0.9f * k - 0.2f, 0.5f * (k - 1), 0.3f, 0.75f, t, k * 2, out);
        m.streak(SPARK, true, x - 1.5f, 0.5f, 0, 4.4f, 0, 0, 0.55f, alpha(ROSE, 0), alpha(IVORY, out));
        float hit = (t - 0.4f * dur) / (0.55f * dur);
        if (hit > 0 && hit < 1) { m.wave(len, 0, 0, 1, 0, 0, 2.6f, hit, CRIMSON); point3(m, len, -1, 0, 0, 4.2f * ease(hit * 2), 0, 0.3f * (1 - hit), 0.2f * (1 - hit), 0.3f, 1, 5, 0, DEEP, ROSE, 1); for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + 0.5f, d = 2.3f * ease(hit); m.streak(SPARK, false, len, sin(a) * d * 0.4f, cos(a) * d * 0.4f, 0, sin(a) * d, cos(a) * d, 0.2f * (1 - hit), DEEP, alpha(CRIMSON, 1 - hit)); } }
    }

    /** End Empress, the gathering: every soldier leaves its square and flies into the middle, falling apart into light. */
    private void merge(MagicMesh m, float t, float dur, float len) {
        float go = smooth(t / dur), end = 1 - smooth((t - 0.8f * dur) / (0.2f * dur)), x = 1.9f + (len - 1.9f) * go, y = 3.2f * sin(PI * go) - 1 + go, z = 0.9f * sin(PI * go) * sin(go * 5);
        soldier(m, SMALL[0], x, y, z, 0.048f * (1 - 0.5f * smooth((go - 0.6f) / 0.4f)), PI / 2 + t * 0.4f, 0.5f * sin(t * 0.6f), 0.5f, 0.5f, 0.3f, smooth(t / 4 + 0.2f), end, WHITE);
        for (int o = 0; o < 2; o++) {
            for (int i = 0; i <= 10; i++) { float f = i / 10f, g = Math.max(0, go - 0.35f * (1 - f)); m.point(1.9f + (len - 1.9f) * g, 3.2f * sin(PI * g) - 1 + g + 0.9f, 0.9f * sin(PI * g) * sin(g * 5), (o == 0 ? 0.55f : 0.16f) * f * end + 0.001f, alpha(o == 0 ? CRIMSON : IVORY, f)); }
            m.ribbon(FLAME, false, 1.5f, -t * 0.1f);
        }
        m.light(x, y + 1, z, 0.9f, ROSE, end * go);
        m.wave(1.9f, 0, 0, 1, 0, 0, 1.6f, t / 8, CRIMSON);
    }

    /** End Empress: the merged colossus gathers in the air, slams down at tick 30, then stands and stamps every second. */
    private void empress(MagicMesh m, float t, float dur, float r) {
        float k = r / 8, out = 1 - smooth((t - dur + 14) / 14), build = smooth((t - 3) / 22), fall = smooth((t - 25) / 5), size = 0.112f * k;
        float after = t - 30, beat = after > 0 ? frac(after / 20) * 20 : 0, lift = after > 0 && after < 141 ? sin(PI * clamp((beat - 9) / 11)) : 0;
        float y = (1 - fall * fall) * 3.5f * k;
        size *= 0.45f + 0.55f * smooth(((float) Math.sqrt(m.eye(0) * m.eye(0) + m.eye(2) * m.eye(2)) - 3) / 7);
        PaintFigure.rest();
        PaintFigure.bend(1, t < 30 ? -0.25f * build : 0.2f * (1 - smooth(after / 8)), 0, 0);
        PaintFigure.bend(2, t < 30 ? 1.1f * build * (1 - fall) : 0.3f * lift, 0, 0.1f); PaintFigure.bend(3, t < 30 ? 0.7f * build * (1 - fall) : 0.1f, 0, -0.2f * build);
        PaintFigure.bend(4, -0.75f * lift, 0, 0); PaintFigure.bend(6, 0.12f + 0.08f * sin(t * 0.2f) + (t < 30 ? 0.3f * fall : 0.3f * (1 - smooth(after / 10))), 0, 0);
        if (build > 0.02f) GIANT.draw(m, 0, y - 0.5f * k * (after >= 0 ? 1 - smooth(after / 6) : 0), 0, size, -PI / 2 + 0.5f, 0, -99, build >= 1 ? 99 : 115 * size * build, 0.1f, tone(WHITE, out));
        // the gathering: red light winds in from all round and climbs into her
        float gather = smooth(t / 4) * (1 - smooth((t - 27) / 4));
        if (gather > 0.02f) {
            for (int n = 0; n < 8; n++) {
                for (int i = 0; i <= 10; i++) { float f = i / 10f, g = clamp(f * 1.3f - 0.3f + t / 26), a = n * TAU / 8 + g * 3.4f + t * 0.05f, q = (1 - g) * 6.5f * k + 0.6f; m.point(cos(a) * q, 0.15f + g * g * 7 * k, sin(a) * q, 0.34f * gather * sin(PI * f) + 0.001f, alpha((n & 1) == 0 ? CRIMSON : ROSE, gather)); }
                m.ribbon(FLAME, false, 1.5f, -t * 0.12f + n * 0.2f);
            }
            for (int i = 0, c = m.some(20, 10); i < c; i++) { float g = clamp(t / 27 * 1.2f - rnd(i, 3) * 0.25f), a = i * 2.4f + g * 3, q = (1 - g) * 5.5f * k + 0.5f; chip(m, cos(a) * q, 0.3f + 6 * g * rnd(i, 5) * k, sin(a) * q, 0.28f * (1 - g * g) * gather, a, t * 0.3f + i, (i & 1) == 0 ? W : B); }
        }
        // the board she lands on
        for (int i = 0; i < 8; i++) for (int j = 0; j < 8; j++) {
            float x = (i - 3.5f) * 1.3f * k, z = (j - 3.5f) * 1.3f * k; if (x * x + z * z > 30 * k * k) continue;
            tile(m, x, 0.05f, z, 0.62f * k * smooth(t / 8 - (Math.abs(x) + Math.abs(z)) * 0.07f) * out, 0, (i + j & 1) == 0 ? IVORY : EBONY);
        }
        // the slam
        if (after >= 0) {
            shock(m, 0, 0.14f, 0, r, after / 14, 1.3f, CRIMSON, IVORY);
            shock(m, 0, 0.18f, 0, r * 0.75f, (after - 3) / 14, 0.8f, GOLDDARK, GOLD);
            rays(m, 0, 0.2f, 0, 6.5f * k, after / 14, 16, 0.9f, 31);
            if (after < 20) for (int i = 0, c = m.some(26, 12); i < c; i++) {
                float a = i * 2.4f, e = after / 20, d = (2 + 5.5f * rnd(i, 6)) * ease(e * 1.5f) * k, h = 0.2f + 14 * e * (1 - e) * (0.3f + rnd(i, 2));
                chip(m, cos(a) * d, h, sin(a) * d, 0.45f * (1 - e * e), a, after * 0.3f + i, i % 3 == 0 ? R : (i & 1) == 0 ? W : B);
            }
            m.light(0, 1, 0, 5 * k, ROSE, 1 - smooth(after / 8));
        }
        // and every second the stamp, six blocks round
        if (after >= 18 && after < 160 && out > 0.3f) {
            float q = frac(after / 20) * 20;
            shock(m, 0, 0.16f, 0, r * 0.75f, q / 13, 0.75f, CRIMSON, IVORY);
            rays(m, 0, 0.1f, 0, 3.2f * k, q / 9, 9, 0.6f, 37);
            if (q < 12) for (int i = 0, c = m.some(12, 6); i < c; i++) { float a = i * TAU / c + after * 0.01f, e = q / 12, d = (2.4f + 2.6f * e) * k; chip(m, cos(a) * d, 0.2f + 6 * e * (1 - e) * (0.4f + rnd(i, 9)), sin(a) * d, 0.3f * (1 - e), a, q * 0.4f, (i & 1) == 0 ? W : B); }
        }
        for (int i = 0, c = m.some(18, 9); i < c; i++) { float a = i * TAU / c - t * 0.015f; tongue(m, cos(a) * 3.6f * k, sin(a) * 3.6f * k, 2.2f * smooth((t - 20) / 14) * out * (0.6f + 0.4f * sin(t * 0.25f + i * 2)), 0.6f, t, i, DEEP, CRIMSON); }
    }

    /** Bishop's Reach: the bishop at your shoulder levels his crosier and the diagonals of the board shoot down the line. */
    private void bishop(MagicMesh m, float t, float dur, float len) {
        float out = 1 - smooth((t - dur + 9) / 9), reach = len * ease(t / 3.5f);
        soldier(m, MITRE, 0.4f, -1.62f, 2.1f, 0.05f, PI / 2 + 0.12f, 0, mix(0.2f, 1.25f, ease(t / 3)), -0.3f, 0, smooth(t / 2 + 0.2f), 1 - smooth((t - 13) / 7), WHITE);
        aura(m, 0.4f, -1.6f, 2.1f, 0.6f, 2.6f, t, 6, 0.6f * out);
        // two diagonals that cross and cross again, a bishop's two colours
        for (int k = 0; k < 2; k++) for (int o = 0; o < 2; o++) {
            int n = 24;
            for (int i = 0; i <= n; i++) {
                float x = 2.0f + Math.max(0, reach - 2) * i / n, zig = Math.abs(frac(x / 4.6f + 0.25f) * 2 - 1) * 2 - 1, side = k == 0 ? 1 : -1, near = 1 - ease((x - 2) / 3);
                m.point(x, -0.1f + 0.05f * o, mix(zig * side * 1.8f, 2.0f, near), (o == 0 ? 0.36f : 0.1f) * out + 0.001f, o == 0 ? (k == 0 ? CRIMSON : DEEP) : (k == 0 ? IVORY : ROSE));
            }
            m.blade(SOFT, false, 0, 0.5f, 0, o == 0 ? 0.9f : 0.25f, o == 0 ? 0.35f : 1);
        }
        // the squares of one colour, set on their points
        for (int i = 0; i < 6; i++) {
            float x = 4.0f + i * 2.0f; if (x > reach + 0.3f) break;
            float grow = ease((t - x / len * 3) / 3) * out, spin = (i & 1) == 0 ? t * 0.1f : -t * 0.1f, h = 0.95f * grow;
            float c = cos(spin) * h, s = sin(spin) * h;
            float z = ((i & 1) == 0 ? 1.35f : -1.35f);
            box(m, x, -0.1f, z, 0.09f, 0, 0, 0, c, s, 0, -s, c, (i & 1) == 0 ? IVORYDARK : DEEP, (i & 1) == 0 ? IVORY : CRIMSON, 1);
            box(m, x - 0.11f, -0.1f, z, 0.04f, 0, 0, 0, c * 0.5f, s * 0.5f, 0, -s * 0.5f, c * 0.5f, (i & 1) == 0 ? DEEP : IVORYDARK, (i & 1) == 0 ? CRIMSON : IVORY, 1);
        }
        m.streak(SPARK, true, 2.2f, -0.1f, 0, Math.max(0, reach - 2.2f), 0, 0, 0.45f * out, alpha(ROSE, 0.6f), alpha(IVORY, out));
        // the tall mitre of light where the line ends
        float e = (t - 2) / 12;
        if (e > 0 && e < 1) {
            point3(m, len, -1.3f, 0, 0, 3.6f * ease(e * 2), 0, 0.85f * (1 - e), 0.55f * (1 - e), 0.55f, 0.5f, 6, 0, CRIMSON, IVORY, 1);
            shock(m, len, -1.55f, 0, 2.6f, e, 0.4f, CRIMSON, IVORY);
            m.wave(len, 0, 0, 1, 0, 0, 2.2f, e, CRIMSON);
        }
    }

    /** Queen's Charge: the queen herself sweeps down the road, her train flying, two red bow waves and a checkered path behind her. */
    private void queen(MagicMesh m, float t, float dur, float len) {
        float go = smooth(t / (0.62f * dur)) * 0.85f + 0.15f * ease(t / (0.3f * dur)), out = 1 - smooth((t - dur + 7) / 7), x = 1.2f + (len + 2.8f) * go, over = (float) Math.exp(-(x - len) * (x - len) / 5), y = -1 + 2.1f * over;
        PaintFigure.rest();
        PaintFigure.bend(1, 1.0f * (1 - smooth((t - 12) / 8)) + 0.12f * sin(t * 0.8f), 0, 0); PaintFigure.bend(3, 1.35f, 0, 0); PaintFigure.bend(4, -0.6f, 0, -0.5f);
        QUEENF.draw(m, x, y + 0.15f * sin(t * 0.3f), 0, 0.082f, PI / 2, 0.32f * (1 - smooth((t - 12) / 8)), -99, 99, 0.1f, tone(WHITE, out * smooth(t + 0.4f) * clear(m, x, 0)));
        aura(m, x, y, 0, 1.6f, 4.8f, t, 8, 0.7f * out);
        for (int e = -1; e <= 1; e += 2) {
            for (int i = 0; i <= 12; i++) { float f = i / 12f, w = 0.2f * sin(f * 11 - t * 1.3f + e); float px = mix(0.2f, x + 0.6f, f); m.point(px, -0.55f + 0.25f * f, e * (2.1f - 1.75f * f * f * f) + w, (0.15f + 0.6f * f) * out + 0.001f, alpha(f > 0.55f ? CRIMSON : DEEP, out * smooth(f * 3))); }
            m.blade(FLAME, false, 2, -t * 0.14f, 0, 1, e * 0.45f);
            for (int i = 0; i <= 12; i++) { float f = i / 12f, px = mix(0.2f, x + 0.6f, f); m.point(px, 0.05f + 0.55f * f, e * (2.1f - 1.75f * f * f * f) * 1.04f, 0.07f * out * f + 0.001f, alpha(IVORY, f)); }
            m.ribbon(SOFT, false, 0, 0.5f);
        }
        for (int i = 0; i < 12; i++) {                                                                                    // her road, two squares wide
            float at = 0.9f * i + 0.3f; if (at > x) break;
            for (int e = -1; e <= 1; e += 2) tile(m, at, -0.97f, e * 0.45f, 0.44f * out * smooth((x - at) / 1.5f), 0, (i + (e > 0 ? 1 : 0) & 1) == 0 ? IVORY : CRIMSON);
        }
        // the crown of her bow wave
        for (int i = -2; i <= 2; i++) point3(m, x + 1.8f - 0.2f * i * i, y + 0.6f + 0.16f * i * i, 0.85f * i, 1.3f - 0.14f * Math.abs(i), 0.55f, 0.22f * i, 0.24f * out * smooth(t / 2), 0.05f, 0.25f, 0.6f, 4, 0, GOLDDARK, GOLD, 1);
        float land = (t - 0.55f * dur) / 9;
        if (land > 0 && land < 1) { float at = len + 3.8f; shock(m, at, -0.93f, 0, 3.2f, land, 0.55f, CRIMSON, IVORY); rays(m, at, -0.7f, 0, 2.4f, land, 9, 0.9f, 41); }
        m.wave(1.2f, 0, 0, 1, 0, 0, 2.4f, t / 9, CRIMSON);
    }

    /** Checkmate Field: a square board ringed by spears; pieces drop onto it beat after beat, and at the end the king is thrown down. */
    private void checkmate(MagicMesh m, float t, float dur, float r) {
        float out = 1 - smooth((t - dur + 7) / 7), half = r * 0.74f, cell = half / 3;
        for (int i = 0; i < 6; i++) for (int j = 0; j < 6; j++) {
            float x = (i - 2.5f) * cell, z = (j - 2.5f) * cell, open = ease((t - (i + j) * 0.7f) / 5) * out;
            tile(m, x, 0.06f, z, cell * 0.48f * open, 0, (i + j & 1) == 0 ? IVORY : CRIMSON);
        }
        // the fence: nobody runs
        for (int s = 0; s < 4; s++) {
            float ax = s == 0 ? 1 : s == 2 ? -1 : 0, az = s == 1 ? 1 : s == 3 ? -1 : 0, up = ease((t - 2 - s) / 7) * out;
            for (int i = 0; i < 6; i++) {
                float q = -half + i * half / 3, x = ax * half - az * q, z = az * half + ax * q, h = 2.1f * up * (i == 0 ? 1.3f : 1) * (0.15f + 0.85f * clear(m, x, z));
                if (h > 0.05f) point3(m, x, 0, z, ax * 0.18f * h, h, az * 0.18f * h, i == 0 ? 0.17f : 0.11f, 0.08f, 0.82f, 0.7f, 4, PI / 4, i == 0 ? GOLDDARK : IVORYDARK, i == 0 ? GOLD : IVORY, 1);
            }
            for (int o = 0; o < 2; o++) {
                for (int i = 0; i <= 6; i++) { float q = -half + i * half / 3; float px = ax * half - az * q + ax * 0.2f * o, pz = az * half + ax * q + az * 0.2f * o; m.point(px, 0.75f + 0.75f * o + 0.05f * sin(t * 0.4f + i), pz, 0.13f * up * clear(m, px, pz) + 0.001f, o == 0 ? DEEP : CRIMSON); }
                m.ribbon(CHAIN, false, 8, 0);
            }
        }
        // a check every half second: a piece comes down on a square
        int beat = (int) (t / 10); float q = t - beat * 10;
        if (t < dur - 14) {
            int i = (beat * 7 + 2) % 6, j = (beat * 5 + 1) % 6; if (beat % 2 == 1) i = 5 - i;
            float x = (i - 2.5f) * cell, z = (j - 2.5f) * cell, f = clamp(q / 3), y = (1 - f * f) * 5 + 0.08f;
            soldier(m, SMALL[1 + beat % 4], x, y, z, 0.07f, beat * 1.7f, 0, 0.4f, 0.2f, 0, 1, 1 - smooth((q - 7) / 3), (beat & 1) == 0 ? WHITE : BLACKSIDE);
            if (q > 3) {
                float e = (q - 3) / 7;
                shock(m, x, 0.12f, z, 2.6f, e, 0.45f, CRIMSON, IVORY); rays(m, x, 0.15f, z, 1.9f, e, 8, 0.8f, beat);
                for (int c = -1; c <= 1; c += 2) { m.point(x - 1.2f, 0.16f, z - 1.2f * c, 0.02f, CRIMSON); m.point(x, 0.18f, z, 0.3f * (1 - e), ROSE); m.point(x + 1.2f, 0.16f, z + 1.2f * c, 0.02f, CRIMSON); m.blade(SOFT, false, 0, 0.5f, -0.7f * c, 0, 0.7f); }
            }
        }
        // checkmate: the king stands, then falls
        if (t > dur - 24) {
            float come = ease((t - dur + 24) / 5), tip = 1.5f * smooth((t - dur + 16) / 7);
            tip = tip * tip / 1.5f;
            PaintFigure.rest();
            SMALL[5].draw(m, 0, 0.08f + (1 - come) * 4, 0, 0.082f, PI / 2 + 0.6f, tip, -99, 99, 0.1f, tone(BLACKSIDE, out * clear(m, 0, 0)));
            if (t > dur - 9) shock(m, 0, 0.14f, 0, r, (t - dur + 9) / 9, 0.6f, CRIMSON, IVORY);
        }
        shock(m, 0, 0.1f, 0, r, t / 12, 0.5f, CRIMSON, IVORY);
    }
}
