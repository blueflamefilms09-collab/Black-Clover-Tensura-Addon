package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Curse Magic: black violet and rotten green, the hex mark, watching eyes and swarms. One drawing for each page. */
final class CurseSpells extends MagicArt {
    private static final String[] PAGES = {"curse_strike", "aufwachen_dachs", "withering_hex", "sekke_poison_lizard", "ash_absorbing_formation", "joyful_destructive_ash", "curse_workers_neighbor",
        "hex_aegis", "cursed_step", "dwelling_poison_cloud", "ultra_giant_bull", "curse_epidemic", "hex_needle", "wasting_touch", "jinx", "plague_wind", "effigy_curse", "hex_swarm", "rotting_ground"};
    private static final int KIT = NAMES.length - 1, OWN = NAMES.length - 2;
    private static final PaintFigure BADGER = fig("badger"), LIZARD = fig("lizard"), DOLL = fig("doll"), HOUSE = fig("house"), BULL = fig("bull"), HAND = fig("hand"), HEART = fig("heart"), CAT = fig("cat"),
        EFFIGY = fig("effigy"), PIN = fig("pin"), NEEDLE = fig("needle"), IMP = fig("imp"), MASK = fig("mask"), DIE = fig("die"), MEAT = fig("meat"), FLY = fig("fly"), SKULL = fig("skull");
    private static PaintFigure fig(String n) { return new PaintFigure("curse_" + n, KIT); }
    /** The cells of the curse's own picture. */
    private static final int MARK = 0, SCRIPT = 1, EYE = 2, MOUTH = 3;
    private static final int INK = 0xFF140820, DEEP = 0xFF341060, VIOLET = 0xFF9A2AFF, LILAC = 0xFFC880FF, PALE = 0xFFEAD6FF, BOG = 0xFF0C1C0E, MOSS = 0xFF2C4A1E, SICK = 0xFF7ED830, LIME = 0xFFD0FF70,
        BRONZE = 0xFF5A4222, BRASS = 0xFFB08C50, BONE = 0xFFE6DEC4, BLOOD = 0xFFD02860;
    private static final float[] Q = new float[20], G = new float[10];
    private static final int[] C = new int[4];

    @Override String[] pages() { return PAGES; }

    // ================================================================ shared pieces
    /** One sign of the curse's picture as a free face: the middle, half of its width (a) and half of its height (b). */
    private static void card(MagicMesh m, int cell, boolean light, float x, float y, float z, float ax, float ay, float az, float bx, float by, float bz, int col) {
        if (col >>> 24 < 8) return;
        float u = (cell % 2) * 0.5f, v = (cell / 2) * 0.5f;
        for (int k = 0; k < 4; k++) {
            float s = k == 1 || k == 2 ? 1 : -1, r = k >= 2 ? 1 : -1;
            Q[k * 5] = x + ax * s + bx * r; Q[k * 5 + 1] = y + ay * s + by * r; Q[k * 5 + 2] = z + az * s + bz * r; Q[k * 5 + 3] = u + (s > 0 ? 0.5f : 0); Q[k * 5 + 4] = v + (r > 0 ? 0 : 0.5f); C[k] = col;
        }
        m.face(OWN, light, Q, C);
    }
    /** A sign lying on the ground. */
    private static void flat(MagicMesh m, int cell, float x, float y, float z, float r, float turn, int col) { float c = cos(turn) * r, s = sin(turn) * r; card(m, cell, false, x, y, z, s, 0, c, c, 0, -s, col); }
    /** A sign standing across the line of flight. */
    private static void across(MagicMesh m, int cell, float x, float y, float z, float r, float roll, int col) { float c = cos(roll) * r, s = sin(roll) * r; card(m, cell, false, x, y, z, 0, s, c, 0, c, -s, col); }
    /** A sign turned to whoever looks. */
    private static void shown(MagicMesh m, int cell, float x, float y, float z, float r, float roll, int col) {
        m.facing(x, y, z, G); float c = cos(roll) * r, s = sin(roll) * r;
        card(m, cell, false, x, y, z, G[3] * c + G[6] * s, G[4] * c + G[7] * s, G[5] * c + G[8] * s, G[6] * c - G[3] * s, G[7] * c - G[4] * s, G[8] * c - G[5] * s, col);
    }
    /** The hex mark: a black one a little larger behind a violet one, so it reads against the sky. */
    private static void hexMark(MagicMesh m, float x, float y, float z, float r, float roll, float left) {
        if (left < 0.04f || r < 0.03f) return;
        m.facing(x, y, z, G);
        shown(m, MARK, x - G[0] * 0.04f, y - G[1] * 0.04f, z - G[2] * 0.04f, r * 1.14f, roll, alpha(INK, left)); shown(m, MARK, x, y, z, r, roll, alpha(VIOLET, left));
    }
    private static int tone(float a) { return alpha(0xFFFFFFFF, a); }
    /** A heavy billow of curse fume: rotten green-black under, violet over, with a few specks in it. */
    private static void fume(MagicMesh m, float x, float y, float z, float r, float t, int seed, float left) {
        if (r < 0.04f || left < 0.04f) return;
        for (int i = 0; i < 2; i++) { float a = seed * 2.9f + i * PI + t * 0.02f; m.sprite(CLOUD, false, x + 0.3f * r * cos(a), y - 0.1f * r + 0.25f * r * i, z + 0.3f * r * sin(a), r * (1.05f - 0.15f * i), a, alpha(i == 0 ? 0xFF173016 : 0xFF3E1C62, 0.72f * left)); }
        for (int i = 0; i < 3; i++) { float a = seed * 1.3f + i * 2.1f - t * 0.03f; m.sprite(SMOKE, false, x + 0.7f * r * cos(a), y + 0.28f * r * (i - 1), z + 0.7f * r * sin(a), r * 1.05f, -a, alpha(i == 0 ? BOG : i == 1 ? 0xFF2A0E44 : 0xFF4A7A24, 0.8f * left)); }
        for (int i = 0; i < 2; i++) { float a = seed * 1.7f + i * 2.6f + t * 0.06f; speck(m, x + 0.85f * r * cos(a), y + 0.6f * r * sin(a * 1.4f), z + 0.85f * r * sin(a), r * 0.13f * left, a, i == 0 ? SICK : VIOLET); }
    }
    /** A small tumbling block. */
    private static void speck(MagicMesh m, float x, float y, float z, float s, float turn, int col) { if (s > 0.012f) stone(m, x, y, z, s, turn, turn * 0.7f, blend(col, INK, 0.75f), col); }
    /** Blocks flying apart from a place, {@code e} 0..1. */
    private static void shatter(MagicMesh m, float x, float y, float z, float reach, float e, int many, int salt, int a, int b) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, n = m.some(many, many / 3); i < n; i++) {
            float d = reach * ease(e * 1.3f) * (0.4f + 0.7f * rnd(i, salt)), s = reach * 0.045f * (0.6f + rnd(i, salt + 1)) * (1 - e * e);
            speck(m, x + way(i, n, 0) * d, y + Math.abs(way(i, n, 1)) * d - 0.4f * reach * e * e, z + way(i, n, 2) * d, s, i + e * 8, i % 3 == 0 ? b : a);
        }
    }
    /** A wet rotten blot on the ground with a ragged edge: black green inside, violet at the rim. */
    private static void blot(MagicMesh m, float x, float y, float z, float r, float t, int seed, int in, int out, float left) {
        if (r < 0.05f || left < 0.04f) return; int n = m.some(20, 12);
        for (int i = 0; i <= n; i++) { float a = TAU * (i % n) / n, q = r * (0.86f + 0.22f * rnd(i % n, seed) + 0.04f * sin(t * 0.2f + i * 2.3f)); m.node(x, y, z, 0.4f, 0.4f, alpha(in, left)); m.node(x + cos(a) * q * 0.72f, y, z + sin(a) * q * 0.72f, 0.4f, 0.4f, alpha(in, left)); m.node(x + cos(a) * q, y, z + sin(a) * q, 0.4f, 0.4f, alpha(out, left)); }
        m.net(MOON, false, 3);
    }
    /** A crooked vein creeping over the ground from a to b, thick at its root. */
    private static void vein(MagicMesh m, float x0, float z0, float x1, float z1, float y, float half, int seed, float grow, int dark, int lit, float left) {
        if (grow <= 0.02f || left < 0.04f) return; int n = 7; float dx = x1 - x0, dz = z1 - z0, l = Math.max(0.01f, (float) Math.sqrt(dx * dx + dz * dz));
        for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i < n; i++) { float f = i / (n - 1f) * grow, w = (i == 0 || i == n - 1 ? 0 : (rnd(seed, i) - 0.5f) * 0.16f * l); m.point(x0 + dx * f - dz / l * w, y + pass * 0.012f, z0 + dz * f + dx / l * w, half * (1 - 0.8f * i / (n - 1f)) * (pass == 0 ? 1 : 0.42f), alpha(pass == 0 ? dark : lit, left)); }
            m.blade(SOFT, false, 0, 0.5f, -dz / l, 0, dx / l);
        }
    }
    /** A rope of curse through the first n points of X, Y, Z, W: black where it looks at you, coloured at its edge. */
    private static void cord(MagicMesh m, int n, int edge, float left) { rimmed(m, n, 5, INK, edge, left); }
    /** Fangs of bone in a ring round a place, pointing up or down, leaning inwards. */
    private static void fangs(MagicMesh m, float x, float y, float z, float r, float high, float turn, int n, int dark, int light) {
        if (r < 0.05f || Math.abs(high) < 0.03f) return;
        for (int i = 0, k = m.some(n, 7); i < k; i++) { float a = turn + TAU * i / k, c = cos(a), s = sin(a), h = high * (i % 2 == 0 ? 1 : 0.65f); thorn(m, x + c * r, y, z + s * r, -c * r * 0.25f, h, -s * r * 0.25f, Math.abs(high) * 0.2f, dark, light); }
    }
    private static void badger(MagicMesh m, float x, float y, float z, float s, float run, float bite, float tip, float left) {
        PaintFigure.rest();
        PaintFigure.bend(1, 0.15f * sin(run * 2) - 0.25f * bite, 0, 0); PaintFigure.bend(2, 0.15f + 0.65f * bite, 0, 0);
        for (int i = 0; i < 4; i++) PaintFigure.bend(3 + i, 0.75f * sin(run + (i == 1 || i == 2 ? PI : 0) + (i > 1 ? 0.8f : 0)), 0, 0);
        PaintFigure.bend(7, 0.2f, 0.35f * sin(run * 0.7f), 0);
        BADGER.draw(m, x, y, z, s, PI / 2, tip, -99, 99, 0.1f, tone(left));
    }
    private static void lizard(MagicMesh m, float x, float y, float z, float s, float run, float gape, float tip, float left) {
        PaintFigure.rest();
        PaintFigure.bend(1, -0.25f * gape, 0.14f * sin(run), 0); PaintFigure.bend(2, 0.1f + 0.75f * gape, 0, 0);
        for (int k = 0; k < 3; k++) PaintFigure.bend(3 + k, k == 2 ? -0.2f : 0, 0.34f * sin(run - 1.3f * (k + 1)), 0);
        for (int i = 0; i < 4; i++) { float a = run + (i == 1 || i == 2 ? PI : 0); PaintFigure.bend(6 + i, 0, 0.55f * sin(a) * (i % 2 == 0 ? -1 : 1), 0.28f * Math.max(0, cos(a)) * (i % 2 == 0 ? 1 : -1)); }
        LIZARD.draw(m, x, y, z, s, PI / 2, tip, -99, 99, 0.1f, tone(left));
    }
    private static void hand(MagicMesh m, float x, float y, float z, float s, float yaw, float tip, float curl, float left) {
        PaintFigure.rest();
        for (int k = 0; k < 4; k++) { PaintFigure.bend(2 + 2 * k, 0.55f * curl - 0.12f, (k - 1.5f) * 0.12f * (1 - curl), 0); PaintFigure.bend(3 + 2 * k, 0.9f * curl, 0, 0); }
        PaintFigure.bend(10, 0.3f * curl, 0.45f * curl, 0);
        HAND.draw(m, x, y, z, s, yaw, tip, -99, 99, 0.1f, tone(left));
    }
    private static void fly(MagicMesh m, float x, float y, float z, float s, float yaw, float beat, float left) {
        PaintFigure.rest(); float w = 0.55f * sin(beat); PaintFigure.bend(1, 0, 0, w + 0.25f); PaintFigure.bend(2, 0, 0, -w - 0.25f);
        FLY.draw(m, x, y, z, s, yaw, 0, -99, 99, 0.1f, tone(left));
    }
    private static void imp(MagicMesh m, float x, float y, float z, float s, float yaw, float tip, float beat, float left) {
        PaintFigure.rest(); float w = 0.6f * sin(beat); PaintFigure.bend(1, 0, 0, w); PaintFigure.bend(2, 0, 0, -w);
        IMP.draw(m, x, y, z, s, yaw, tip, -99, 99, 0.1f, tone(left));
    }
    private static void mask(MagicMesh m, float x, float y, float z, float s, float yaw, float tip, float gape, float left) {
        PaintFigure.rest(); PaintFigure.bend(1, gape, 0, 0); MASK.draw(m, x, y, z, s, yaw, tip, -99, 99, 0.1f, tone(left));
    }
    private static void doll(MagicMesh m, float x, float y, float z, float s, float yaw, float armL, float armR, float nod, float left) {
        PaintFigure.rest(); PaintFigure.bend(1, nod * 0.5f, 0, nod); PaintFigure.bend(2, 0, armL, 0.25f * nod); PaintFigure.bend(3, 0, -armR, -0.25f * nod);
        DOLL.draw(m, x, y, z, s, yaw, 0, -99, 99, 0.1f, tone(left));
    }

    // ================================================================ casts
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        switch (spell) {
            case 0 -> strike(m, t, dur, len);
            case 1 -> dachs(m, t, dur, len);
            case 2 -> whisper(m, t, dur, len);
            case 3 -> { if (dur > 12) slop(m, t, dur); else crawl(m, t, dur); }
            case 4 -> streams(m, t, dur, len);
            case 5 -> laughing(m, t, dur, len);
            case 6 -> tether(m, t, dur, len);
            case 8 -> step(m, t, dur, len);
            case 10 -> cannon(m, t, dur, len);
            case 11 -> infect(m, t, dur, len);
            case 12 -> needle(m, t, dur, len);
            case 13 -> touch(m, t, dur, len);
            case 15 -> wind(m, t, dur, len);
            case 16 -> effigy(m, t, dur, len);
            case 17 -> swarm(m, t, dur, len);
            default -> { return false; }
        }
        return true;
    }

    /** Curse Strike: a barbed black lance with one open eye, wound in two threads; it stamps the hex mark into the air where it passes. */
    private void strike(MagicMesh m, float t, float dur, float len) {
        float x = Math.min(len, 2.4f + 1.6f * t), left = 1 - smooth((t - dur + 4) / 4);
        if (t < 7) { float k = 1 - t / 7; across(m, SCRIPT, 2.5f, 0, 0, 0.6f + 0.7f * ease(t / 4), t * 0.2f, alpha(VIOLET, k)); for (int i = 0; i < 5; i++) { float a = i * TAU / 5 + 0.3f; thorn(m, 2.5f, sin(a) * 0.8f, cos(a) * 0.8f, 0.7f, sin(a) * 1.1f, cos(a) * 1.1f, 0.22f * k, INK, LILAC); } }
        for (int i = 0; i < 5; i++) {                                                                   // the marks it leaves hanging
            float sx = 5.2f + i * 4.2f; if (sx > x - 1 || sx > len - 0.5f) continue; float age = (x - sx) / 1.6f, open = ease(age / 4), fade = left * (1 - smooth((age - 4) / 8));
            across(m, MARK, sx, 0, 0, 0.4f + 1.25f * open, age * 0.06f + i, alpha(INK, fade)); across(m, MARK, sx - 0.06f, 0, 0, 0.32f + 1.1f * open, age * 0.06f + i, alpha(VIOLET, fade));
        }
        if (left < 0.04f) return;
        crystal(m, x - 0.6f, 0, 0, 3.2f, 0, 0, 0.66f, t * 0.45f, 0xFF12041E, 0xFF8A36D8, left);
        crystal(m, x - 0.4f, 0, 0, -2.0f, 0, 0, 0.66f, t * 0.45f, 0xFF12041E, 0xFF5A1E90, left);
        for (int k = 0; k < 4; k++) { float a = k * PI / 2 + t * 0.45f; crystal(m, x - 0.2f, cos(a) * 0.4f, sin(a) * 0.4f, -2.0f, cos(a) * 1.5f, sin(a) * 1.5f, 0.24f, a, 0xFF0C1A0E, 0xFF5A9A2E, left); }
        shown(m, EYE, x + 0.2f, 0.02f, 0, 1.0f, 0, alpha(PALE, left)); m.sprite(SOFT, true, x + 0.3f, 0, 0, 0.9f, 0, alpha(VIOLET, 0.6f * left));
        for (int k = 0; k < 2; k++) {                                                                   // the two threads wound round its wake
            int n = 22; float tail = Math.max(1.6f, x - 8);
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), px = mix(tail, x - 0.2f, f), a = px * 1.5f - t * 0.7f + k * PI, q = 0.35f + 0.75f * sin(PI * f); X[i] = px; Y[i] = cos(a) * q; Z[i] = sin(a) * q; W[i] = (0.04f + 0.15f * f) * left; }
            cord(m, n, k == 0 ? VIOLET : SICK, left);
        }
        for (int i = 0; i < 16; i++) { float f = i / 15f; m.point(mix(Math.max(1.4f, x - 9), x - 1, f), 0, 0, 0.1f + 0.55f * f, alpha(blend(BOG, DEEP, f), 0.8f * left * smooth(f * 2))); }
        m.ribbon(SMOKE, false, 2.5f, -t * 0.09f);
        for (int i = 0, n = m.some(12, 6); i < n; i++) { float f = frac(t * 0.09f + rnd(i, 3)); speck(m, x - 0.5f - 5 * f, (rnd(i, 4) - 0.5f) * 2 * f, (rnd(i, 5) - 0.5f) * 2 * f, 0.1f * (1 - f) * left, i + t * 0.3f, i % 3 == 0 ? SICK : LILAC); }
    }

    /** Aufwachen Dachs: a splash of venom off the open page and a black badger with the mark on its back bounds out to its prey (one for each). */
    private void dachs(MagicMesh m, float t, float dur, float len) {
        float arrive = Math.min(dur - 4, Math.max(5, len / 0.9f)), go = clamp(t / arrive), x = 1.6f + Math.max(0, len - 2.6f) * go, left = 1 - smooth((t - arrive) / 3);
        if (t < 9) { float k = t / 9; FlowWet.dye(0xFF12280A, 0xFF6ACC28, 0xFFE8FFA0); FlowWet.crown(m, 1.8f, -0.5f, 0, 1, 0.4f, 0, 1.1f, 0.9f, k, 7, 3, 1 - k); across(m, SCRIPT, 1.9f, -0.2f, 0, 0.5f + k, t * 0.2f, alpha(SICK, 1 - k)); }
        float hop = Math.abs(sin(x * 1.15f)), y = mix(-0.4f, -1.25f, smooth(x / 2.6f)) + 1.7f * hop * (1 - smooth((go - 0.8f) * 5)) + 1.0f * smooth((go - 0.75f) * 4);
        if (left > 0.03f) {
            badger(m, x, y, 0, 0.085f * (0.45f + 0.55f * ease(t / 3)), t * 1.7f, smooth((go - 0.65f) * 3), -0.3f * cos(x * 1.15f) * (1 - go), left);
            shown(m, MARK, x - 0.3f, y + 2.15f, 0, 0.5f, 0, alpha(LILAC, left * ease(t / 4)));
        }
        for (int i = 0; i < 6; i++) {                                                                    // its wet paw prints
            float px = x - 1.1f - i * 0.95f; if (px < 1) continue; float fade = (1 - i / 6f) * (1 - smooth((t - dur + 7) / 7));
            blot(m, px, -1.56f, (i % 2 == 0 ? 0.7f : -0.7f), 0.46f, t, i, 0xFF1A360C, SICK, fade);
        }
        for (int k = -1; k < 2; k += 2) {
            for (int i = 0; i < 9; i++) { float f = i / 8f, px = Math.max(0.6f, x - 3.2f * (1 - f)); m.point(px, mix(-1.1f, y + 0.9f, f) + 0.3f * sin(px * 2.3f + k), k * (0.8f + 1.3f * (1 - f)), 0.05f + 0.22f * f, alpha(k < 0 ? SICK : VIOLET, left * smooth(f * 2) * smooth(go * 4))); }
            m.ribbon(STREAK, false, 1.5f, -t * 0.1f);
        }
        for (int i = 0, n = m.some(7, 4); i < n; i++) { float f = frac(t / 7 + i * 0.381f); speck(m, x - 0.4f - 1.8f * f, y + 0.6f - 1.3f * f * f, 0.55f * sin(i * 2.4f), 0.09f * (1 - f) * left, i + t * 0.3f, i % 2 == 0 ? SICK : LILAC); }
    }

    /** Withering Hex: a mouth that is not yours opens beside your shoulder and whispers; rings of script cross to the foe and an eye opens on its face. */
    private void whisper(MagicMesh m, float t, float dur, float len) {
        float e = t / dur, left = 1 - smooth((e - 0.75f) / 0.25f), speak = ease(t / 3) * left;
        float wob = 1 + 0.18f * sin(t * 1.9f);
        card(m, MOUTH, false, 1.3f, 0.25f, 1.25f, 0, 0, 0.68f * speak, 0, 0.55f * speak * wob, 0, alpha(INK, speak)); card(m, MOUTH, false, 1.26f, 0.25f, 1.25f, 0, 0, 0.58f * speak, 0, 0.46f * speak * wob, 0, alpha(LILAC, speak));
        for (int i = 0; i < 6; i++) {
            float f = (t - i * 1.6f) / (dur * 0.62f); if (f <= 0 || f >= 1) continue;
            float x = mix(1.6f, len - 0.4f, f), q = smooth(f * 3), z = 1.25f * (1 - q), y = 0.25f * (1 - q) + 0.12f * sin(f * 9);
            float r = 0.45f + 0.95f * sin(PI * Math.min(1, f * 0.9f + 0.1f));
            across(m, SCRIPT, x, y, z, r * 1.06f, i + t * 0.1f, alpha(INK, left)); across(m, SCRIPT, x - 0.05f, y, z, r, i + t * 0.1f, alpha(i % 2 == 0 ? VIOLET : 0xFF5E9A28, left));
        }
        float head = ease(t / (dur * 0.55f));
        for (int k = 0; k < 3; k++) {                                                                    // the breath of the words
            int n = 24;
            for (int i = 0; i < n; i++) {
                float f = i / (n - 1f) * head, q = smooth(f * 2.2f), a = f * 14 - t * 0.9f + k * TAU / 3, sw = 0.45f * sin(PI * f);
                m.point(mix(1.35f, len, f), 0.25f * (1 - q) + sw * sin(a), 1.25f * (1 - q) + sw * cos(a), 0.05f + 0.09f * sin(PI * f), alpha(k == 0 ? INK : k == 1 ? VIOLET : DEEP, left * smooth(f * 6)));
            }
            m.ribbon(RIBBON, false, 4, -t * 0.12f);
        }
        for (int i = 0, n = m.some(14, 7); i < n; i++) { float f = frac(t * 0.05f + i / (float) n); if (f > head) continue; float q = smooth(f * 2.2f); speck(m, mix(1.35f, len, f), 0.25f * (1 - q) + 0.7f * sin(i * 2.3f + t * 0.2f) * sin(PI * f), 1.25f * (1 - q) + 0.7f * cos(i * 2.9f) * sin(PI * f), 0.085f * left, i + t * 0.3f, i % 2 == 0 ? PALE : VIOLET); }
        float open = ease((t - dur * 0.45f) / 4) * left;
        if (open > 0.04f) { across(m, EYE, len - 0.5f, 0.65f, 0, 1.3f * open, 0, alpha(INK, open)); across(m, EYE, len - 0.56f, 0.65f, 0, 1.1f * open, 0, alpha(LILAC, open)); m.sprite(SOFT, true, len - 0.3f, 0.65f, 0, 0.8f * open, 0, alpha(VIOLET, open)); }
    }

    /** Sekke Poison Lizard: the curse's dark bronze lizard scuttling after its prey, one stretch of its run; venom and claw marks stay behind. */
    private void crawl(MagicMesh m, float t, float dur) {
        float run = t * TAU / 3;
        if (t < 3) {
            float x = 0.8f * t;
            lizard(m, x, -0.4f, 0.12f * sin(run), 0.068f, run, 0.12f + 0.1f * sin(run), 0, 1);
            hexMark(m, x - 0.2f, 1.35f, 0, 0.55f, 0, 1);
            for (int k = -1; k < 2; k += 2) speck(m, x - 1.3f, -0.15f, k * 0.95f, 0.15f, run + k, SICK);
        }
        float fade = 1 - smooth((t - 3) / (dur - 3));
        for (int i = 0; i < 3; i++) {
            float px = 0.3f + i * 0.8f; if (px > 0.8f * t + 0.6f) continue;
            blot(m, px - 0.9f, -0.37f, i % 2 == 0 ? 0.28f : -0.28f, 0.42f, t, i, BOG, 0xFF58A028, fade);
            fume(m, px - 1.2f, -0.1f + 0.15f * t, i % 2 == 0 ? -0.2f : 0.2f, 0.25f + 0.04f * t, t, i, 0.7f * fade * smooth(t / 2));
        }
    }

    /** The lizard slips out of the book: the page hangs open and pours a black tongue of bronze down to the ground, where it pools. */
    private void slop(MagicMesh m, float t, float dur) {
        float e = t / dur, left = 1 - smooth((e - 0.65f) / 0.35f), open = ease(t / 3) * 1.7f, x = 1.9f;
        for (int k = -1; k < 2; k += 2) {                                                                  // the two open pages
            box(m, x, -0.45f, k * 0.58f * open, 0.3f, 0.48f, 0, -0.04f, 0.03f, 0, 0, k * 0.14f, 0.58f * open, 0xFF241008, 0xFF6A3A20, left);
            box(m, x - 0.06f, -0.41f, k * 0.56f * open, 0.26f, 0.42f, 0, -0.03f, 0.022f, 0, 0, k * 0.13f, 0.50f * open, 0xFF8A7A58, 0xFFE8DCB8, left);
        }
        shown(m, MARK, x, 0.55f + 0.35f * open, 0, 0.55f * open, t * 0.1f, alpha(VIOLET, left));
        for (int k = 0; k < 3; k++) {
            int n = 8;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f) * ease((t - k) / 6); X[i] = x + 0.9f * f * (1 + 0.3f * k); Y[i] = -0.45f - 1.1f * f * f; Z[i] = (k - 1) * 0.75f * (1 + f) + 0.08f * sin(f * 9 - t); W[i] = (0.3f - 0.08f * f) * left; }
            cord(m, n, k == 1 ? SICK : BRASS, left);
        }
        blot(m, x + 1.0f, -1.55f, 0, 1.3f * ease((t - 3) / 7), t, 5, BOG, BRONZE, left);
        flat(m, SCRIPT, x + 1.0f, -1.5f, 0, 1.6f * ease(t / 6), t * 0.1f, alpha(VIOLET, left));
        shatter(m, x + 0.8f, -1.3f, 0, 1.6f, clamp((t - 3) / 12), 14, 3, BRASS, SICK);
    }

    /** Ash Absorbing Formation: two thick streams of cursed ash bow from the hands to the foe and bite; violet shards of its magic crawl back along them. */
    private void streams(MagicMesh m, float t, float dur, float len) {
        float e = t / dur, reach = ease(t / 6), left = 1 - smooth((e - 0.8f) / 0.2f), tip = len * reach;
        for (int s = -1; s <= 1; s += 2) {
            int n = 18;
            for (int i = 0; i < n; i++) {
                float f = i / (n - 1f), x = 1.2f + (tip - 1.2f) * f, sw = sin(PI * f), ph = f * 8 - t * 0.55f + s;
                X[i] = x; Y[i] = -0.2f + 0.2f * f + 0.9f * sw + 0.25f * sw * sin(ph); Z[i] = s * (0.6f + 1.8f * sin(PI * (float) Math.sqrt(f))) * (1 - 0.7f * f * f * f) + 0.22f * sw * cos(ph);
                W[i] = (0.1f + 0.2f * sw + 0.12f * smooth((f - 0.85f) * 7)) * left;
            }
            cord(m, n, 0xFF9C96A2, left);
            for (int i = 0; i < n; i++) m.point(X[i], Y[i] + W[i], Z[i], W[i] * 2.2f, alpha(blend(0xFF2C2632, 0xFF8A8294, rnd(i, 3)), 0.65f * left));
            m.ribbon(SMOKE, false, 2.5f, t * 0.06f);
            for (int i = 3; i < n - 2; i += 3) { speck(m, X[i], Y[i] + W[i] * 1.8f, Z[i], 0.13f * left, i + t * 0.2f, 0xFFB4AEBC); thorn(m, X[i], Y[i] + W[i] * 0.7f, Z[i], -0.3f, 0.42f, s * 0.15f, 0.09f * left, INK, VIOLET); }
            for (int k = 0, b = m.some(3, 2); k < b; k++) { float f = 1 - frac(t * 0.05f + k / (float) b + s * 0.13f), j = f * (n - 1); int i = (int) j; if (i >= n - 1 || f > reach || f < 0.08f) continue; float u = j - i, x = mix(X[i], X[i + 1], u), y = mix(Y[i], Y[i + 1], u) + 0.45f, z = mix(Z[i], Z[i + 1], u); crystal(m, x + 0.25f, y, z, -0.55f, 0, 0, 0.16f, t * 0.3f + k, 0xFF5A1AA0, 0xFFE9C8FF, left); m.sprite(SOFT, true, x, y, z, 0.4f, 0, alpha(VIOLET, left)); }
        }
        if (reach > 0.9f) {
            across(m, EYE, len - 0.55f, 0.95f, 0, 0.85f * left, 0, alpha(INK, left)); across(m, EYE, len - 0.6f, 0.95f, 0, 0.72f * left, 0, alpha(LILAC, left));
            for (int k = 0; k < 8; k++) { float a = k * TAU / 8 + t * 0.14f, q = 1.25f * (1.2f - 0.35f * smooth((e - 0.25f) * 5)); thorn(m, len + 0.1f, cos(a) * q, sin(a) * q, -0.1f, -cos(a) * q * 0.55f, -sin(a) * q * 0.55f, 0.17f * left, 0xFF322C38, 0xFFB4AEBC); }
            fume(m, len, -0.5f, 0, 0.6f, t, 4, left);
        }
    }

    /** Joyful Destructive Ash: a laughing face of ash, jaw chattering, that rolls through the air trailing giggling puffs. */
    private void laughing(MagicMesh m, float t, float dur, float len) {
        float x = Math.min(len, 3.2f + 1.2f * t), left = 1 - smooth((t - dur + 3) / 3), chatter = 0.3f + 0.3f * Math.abs(sin(t * 1.6f));
        if (t < 8) { float k = 1 - t / 8; for (int i = 0; i < 6; i++) fume(m, 2.9f, 1.3f * sin(i * 1.05f) * ease(t / 5), 1.6f * cos(i * 1.05f) * ease(t / 5), 0.4f, t, i, k); across(m, SCRIPT, 2.9f, 0, 0, 0.8f + t * 0.1f, t * 0.2f, alpha(LILAC, k)); }
        if (left < 0.04f) return;
        float y = 0.8f + 0.35f * sin(t * 0.7f);
        mask(m, x, y - 0.1f, 0, 0.108f * (0.35f + 0.65f * ease(t / 5)), -PI / 2 + t * 0.33f, 0.16f * sin(t * 0.6f), chatter, left);
        m.sprite(SOFT, true, x + 0.3f, y - 0.4f, 0, 0.55f, 0, alpha(VIOLET, left));
        for (int k = -1; k < 2; k += 2) {                                                                  // two long plumes that wave out from behind its ears
            int n = 14; float tail = Math.max(1.8f, x - 7);
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), px = mix(tail, x - 0.5f, f); m.point(px, y + 0.5f + 0.8f * (1 - f) * sin(px * 1.3f + k), k * (1.1f + 1.2f * sin(PI * f)) + 0.2f * sin(px * 2 - t * 0.5f), 0.12f + 0.62f * f, alpha(blend(0xFF2A2630, 0xFF9C96A2, f), 0.9f * left * smooth(f * 2.5f))); }
            m.ribbon(SMOKE, false, 2.5f, -t * 0.1f);
        }
        for (int i = 0, n = m.some(5, 3); i < n; i++) {                                                    // the laughter it leaves behind: little grins
            float px = x - 1.8f - i * 1.5f; if (px < 1.8f) continue; float a = i * 2.4f + 1;
            across(m, MOUTH, px, y + 1.0f * sin(a), 1.2f * cos(a), 0.5f + 0.06f * i, 0.3f * sin(t + i), alpha(i % 2 == 0 ? INK : DEEP, left * (1 - i / 6f)));
        }
        for (int i = 0, n = m.some(14, 6); i < n; i++) { float f = frac(t * 0.08f + rnd(i, 2)); speck(m, x - 0.4f - 4 * f, y + (rnd(i, 3) - 0.5f) * 1.9f - f, (rnd(i, 4) - 0.5f) * 2.4f, 0.11f * (1 - f) * left, i + t * 0.3f, i % 2 == 0 ? 0xFFC8C2CE : 0xFF6E6874); }
    }

    /** Curse-Worker's Neighbor: the stitched neighbour hangs at the cursed one's shoulder with a hand on it, and a thick cord carries the drink back to you. */
    private void tether(MagicMesh m, float t, float dur, float len) {
        float e = t / dur, on = ease(t / 4), left = 1 - smooth((e - 0.82f) / 0.18f), breathe = sin(t * 0.3f);
        doll(m, -0.2f, -0.15f + 0.08f * breathe, 1.25f, 0.072f, PI / 2 - 0.25f, -0.35f, 0.9f + 0.2f * breathe, 0.14f * sin(t * 0.22f), 1);
        hexMark(m, 0, 1.55f, 0, 0.55f + 0.06f * sin(t * 0.8f), 0, 1);
        int n = 24; float end = Math.max(0.5f, len - 1.3f);
        for (int i = 0; i < n; i++) {
            float f = i / (n - 1f), sw = sin(PI * f);
            X[i] = f * end; Y[i] = 0.35f * (1 - f) - 0.45f * f - 0.55f * sw + 0.14f * sin(f * 11 + t * 0.4f) * sw; Z[i] = 1.25f * (1 - f) + 1.3f * sw + 0.2f * sin(f * 8 - t * 0.5f) * sw;
            W[i] = (0.13f + 0.06f * sin(f * 26 + t * 1.2f) - 0.07f * f) * left * on;
        }
        cord(m, n, BLOOD, left);
        for (int i = 0; i < n; i++) m.point(X[i], Y[i], Z[i], W[i] * 2.6f, alpha(VIOLET, 0.5f * left));
        m.ribbon(SOFT, false, 0, 0.5f);
        for (int k = 0, b = m.some(5, 3); k < b; k++) {                                                     // the gulps running towards the drinker
            float f = frac(t * 0.045f + k / (float) b), j = f * (n - 1); int i = (int) j; if (i >= n - 1 || f > 0.9f) continue; float u = j - i, x = mix(X[i], X[i + 1], u), y = mix(Y[i], Y[i + 1], u), z = mix(Z[i], Z[i + 1], u), s = (1 - 0.6f * f) * left;
            stone(m, x, y, z, 0.2f * s, t * 0.3f + k, k, DEEP, LILAC); m.sprite(SOFT, true, x, y, z, 0.55f * s, 0, alpha(VIOLET, s));
        }
        for (int k = 0; k < 3; k++) { float a = k * TAU / 3 + t * 0.25f; flat(m, EYE, cos(a) * 0.9f, -0.85f, sin(a) * 0.9f, 0.32f, -a, alpha(VIOLET, left)); }
        for (int i = 0, b = m.some(6, 3); i < b; i++) { float f = frac(t * 0.05f + i * 0.381f); speck(m, 0.6f * sin(i * 2.4f), 0.5f - 1.3f * f * f, 0.6f * cos(i * 2.4f), 0.09f * (1 - f), i + t * 0.2f, SICK); }
    }

    /** Cursed Step: your shadow is left standing in a row behind you, crumbling, and the ground where you passed turns to rot with black hands in it. */
    private void step(MagicMesh m, float t, float dur, float len) {
        float out = ease(t / 5), left = 1 - smooth((t - dur + 12) / 12), ground = -1.0f;
        if (t < 30) {
            for (int i = 0; i < 4; i++) {                                                                  // the leftover shadows
                float born = i * 0.9f, k = 1 - smooth((t - born - 13) / 12); if (t < born || k < 0.05f) continue;
                float x = len * (i + 0.35f) / 4.4f, z = (i % 2 == 0 ? 0.75f : -0.75f), lift = (1 - k) * 0.6f;
                box(m, x, ground + 1.62f + lift * 1.5f, z, 0.2f * k, 0, 0, 0, 0.2f * k, 0, 0, 0, 0.2f * k, INK, 0xFF5A1E90, k);
                box(m, x - 0.04f, ground + 1.05f + lift, z, 0.12f * k, 0.02f, 0, 0, 0.34f * k, 0, 0, 0, 0.26f * k, INK, 0xFF44147A, k);
                for (int s = -1; s < 2; s += 2) { box(m, x + s * 0.18f, ground + 0.36f + lift * 0.4f, z + s * 0.14f, 0.11f * k, 0, 0, -s * 0.06f, 0.36f * k, 0, 0, 0, 0.11f * k, INK, 0xFF2E5018, k); }
                shown(m, EYE, x - 0.25f, ground + 1.66f + lift * 1.5f, z, 0.2f, 0, alpha(PALE, k));
                for (int j = 0; j < 4; j++) speck(m, x - 0.3f - (1 - k) * j * 0.4f, ground + 0.3f + j * 0.4f + lift, z + 0.4f * sin(j * 2.2f + i), 0.11f * (1 - k) * k * 3, j + t * 0.2f, j % 2 == 0 ? VIOLET : SICK);
            }
            for (int s = -1; s < 2; s++) {
                float k = 1 - smooth((t - 9) / 18);
                for (int i = 0; i < 12; i++) { float f = i / 11f; m.point(len * out * f, ground + 1.0f + s * 0.55f + 0.2f * sin(f * 9 + s * 2), s * 0.45f + 0.25f * sin(f * 7 - t * 0.4f), (0.05f + 0.2f * sin(PI * f)) * k, alpha(s == 0 ? INK : s < 0 ? VIOLET : 0xFF4E8A22, k * smooth(f * 3))); }
                m.ribbon(STREAK, false, 1, -t * 0.1f);
            }
        }
        int n = m.some(22, 10);
        for (int i = 0; i <= n; i++) { float f = i / (float) n, x = len * out * f, w = (0.9f + 0.45f * rnd(i, 4)) * smooth(f * 8 + 0.2f) * smooth((1 - f) * 8 + 0.2f); m.node(x, ground + 0.03f, -w, 0.4f, 0.4f, alpha(VIOLET, left)); m.node(x, ground + 0.035f, -w * 0.72f, 0.4f, 0.4f, alpha(BOG, left)); m.node(x, ground + 0.035f, w * 0.72f, 0.4f, 0.4f, alpha(BOG, left)); m.node(x, ground + 0.03f, w, 0.4f, 0.4f, alpha(VIOLET, left)); }
        m.net(MOON, false, 4);
        for (int i = 0; i < 4; i++) {                                                                       // the hands that stay in the trail
            float x = len * (i + 0.6f) / 4.6f, up = ease((t - 4 - i * 2) / 7) * left, z = (i % 2 == 0 ? 0.55f : -0.55f), sway = sin(t * 0.17f + i * 2);
            if (up > 0.05f) hand(m, x, ground - 0.55f + 0.95f * up + 0.1f * sway, z, 0.043f, PI * 0.5f * i + 0.3f * sway, -PI / 2 + 0.25f * sway, 0.45f + 0.45f * sin(t * 0.3f + i), 1);
        }
        for (int i = 0; i < 4; i++) { float x = len * (i + 0.2f) / 4.3f; if (x > len * out) continue; flat(m, MARK, x, ground + 0.07f, i % 2 == 0 ? -0.35f : 0.35f, 0.5f, i * 1.3f, alpha(LILAC, left * (0.55f + 0.45f * sin(t * 0.25f + i * 2)))); }
        for (int i = 0, b = m.some(12, 6); i < b; i++) { float f = frac(t / 18 + rnd(i, 1)), x = len * rnd(i, 2); if (x > len * out) continue; speck(m, x, ground + 1.1f * f, (rnd(i, 3) - 0.5f) * 1.8f, 0.1f * sin(PI * f) * left, i + t * 0.2f, i % 2 == 0 ? SICK : VIOLET); }
    }

    /** A cannon of the curse bull: a thick black beam that arcs up and comes down on its foe, ringed with script, the mark where it lands. */
    private void cannon(MagicMesh m, float t, float dur, float len) {
        float out = ease(t / 4), left = 1 - smooth((t - dur + 5) / 5);
        int n = 18;
        for (int i = 0; i < n; i++) { float f = i / (n - 1f) * out; X[i] = len * f; Y[i] = 2.0f * sin(PI * f); Z[i] = 0; W[i] = (0.42f + 0.1f * sin(i * 1.7f - t * 2)) * left; }
        cord(m, n, VIOLET, left);
        for (int i = 0; i < n; i++) m.point(X[i], Y[i], 0, W[i] * 2.4f, alpha(VIOLET, 0.55f * left));
        m.ribbon(SOFT, false, 0, 0.5f);
        for (int i = 0; i < 3; i++) { float f = frac(t * 0.1f + i / 3f); if (f > out) continue; across(m, SCRIPT, len * f, 2.0f * sin(PI * f), 0, 0.75f, t * 0.3f + i, alpha(LILAC, left)); }
        float k = 1 - t / 7; if (k > 0) { m.light(0.6f, 0, 0, 0.9f, VIOLET, k); fume(m, 0.8f, 0.2f, 0, 0.6f, t, 3, k); }
        float hit = clamp((t - 3) / (dur - 3));
        if (t > 3) { shown(m, MARK, len, 0.3f, 0, 0.5f + 1.1f * ease(hit * 2), hit, alpha(LILAC, 1 - smooth(hit * 1.4f - 0.3f))); m.light(len, 0, 0, 2 * (1 - hit), VIOLET, 1 - hit); shatter(m, len, 0, 0, 1.8f, hit, 12, 5, VIOLET, SICK); }
    }

    /** Curse Epidemic reaching one foe: a crooked string of plague flies pours to it and leaves the mark turning on it. */
    private void infect(MagicMesh m, float t, float dur, float len) {
        float e = t / dur, head = ease(t / (0.4f * dur)), left = 1 - smooth((e - 0.75f) / 0.25f);
        int n = 16;
        for (int i = 0; i < n; i++) { float f = i / (n - 1f) * head, sw = sin(PI * f); X[i] = 1.8f + (len - 1.8f) * f; Y[i] = 2.6f * sw + (i % 2 == 0 ? 0.3f : -0.3f) * sw; Z[i] = (i % 4 < 2 ? 0.35f : -0.35f) * sw; W[i] = (0.09f + 0.13f * sw) * left; }
        cord(m, n, SICK, left);
        for (int i = 0, c = m.some(9, 4); i < c; i++) {
            float f = clamp(head * 1.15f - i * 0.085f); if (f <= 0.04f) continue; float sw = sin(PI * f), a = i * 2.4f + t * 0.7f;
            fly(m, 1.8f + (len - 1.8f) * f, 2.6f * sw + 0.6f * sin(a), 1.0f * cos(a), 0.085f * left, PI / 2 + 0.4f * sin(a), t * 3 + i, left);
        }
        if (head > 0.9f) { hexMark(m, len, 0.9f, 0, 0.75f * ease((e - 0.3f) * 4), t * 0.12f, left); fume(m, len, -0.3f, 0, 0.6f, t, 1, left * 0.9f); }
    }

    /** Hex Needle: a long crooked needle with a living eye where the thread goes; the violet thread corkscrews wide behind it. */
    private void needle(MagicMesh m, float t, float dur, float len) {
        float x = Math.min(len, 2.6f + 1.6f * t), left = 1 - smooth((t - dur + 4) / 4);
        if (t < 8) { float k = 1 - t / 8; for (int i = 0; i < 3; i++) hoop(m, 2.4f + i * 0.45f, 0, 0, 1, 0, 0, (1.15f - 0.25f * i) * ease((t - i + 1) / 3), 0.05f, 0.04f, t * 0.2f, 16, DEEP, LILAC, k); }
        if (left < 0.04f) return;
        PaintFigure.rest(); NEEDLE.draw(m, x, 0, 0, 0.11f, PI / 2, 0, -99, 99, 0.1f, tone(left));
        int n = 40; float tail = Math.max(1.5f, x - 10);
        for (int i = 0; i < n; i++) { float f = i / (n - 1f), px = mix(tail, x - 1.0f, f), a = px * 1.9f - t * 0.6f, q = 0.2f + 1.45f * sin(PI * Math.min(1, (1 - f) * 0.75f + 0.05f)); X[i] = px; Y[i] = cos(a) * q; Z[i] = sin(a) * q; W[i] = (0.14f + 0.04f * f) * left * smooth(f * 4); }
        cord(m, n, 0xFFC45CFF, left);
        for (int i = 0; i < n; i++) m.point(X[i], Y[i], Z[i], W[i] * 2.8f, alpha(VIOLET, 0.45f * left));
        m.ribbon(SOFT, false, 0, 0.5f);
        for (int i = 0; i < 6; i++) {                                                                        // the stitches it sews into the air, left and right
            float sx = 3.2f + i * 2.6f; if (sx > x - 2 || sx > len - 0.5f) continue; float age = (x - sx) / 1.6f, up = ease(age / 3), z = (i % 2 == 0 ? 1.5f : -1.5f), fade = left * up;
            for (int k = -1; k < 2; k += 2) crystal(m, sx - 0.3f, -k * 0.55f * up, z - 0.3f, 0.6f, k * 1.1f * up, 0.6f, 0.11f, i, DEEP, LILAC, fade);
        }
        m.sprite(SPARK, true, x + 2.6f, 0, 0, 0.9f, t, alpha(LILAC, left));
        for (int i = 0, c = m.some(8, 4); i < c; i++) { float f = frac(t * 0.07f + rnd(i, 3)); speck(m, x - 1.5f - 5 * f, -1.4f * f * f + 0.5f * sin(i * 2.4f), 0.7f * cos(i * 2.4f), 0.09f * (1 - f) * left, i + t * 0.3f, VIOLET); }
    }

    /** Wasting Touch: two withered black hands, mouths in their palms, reach round from your sides and close; food turns green and drops away. */
    private void touch(MagicMesh m, float t, float dur, float len) {
        float e = t / dur, reach = ease(t / 8), grip = smooth((t - 6) / 6), left = 1 - smooth((e - 0.72f) / 0.28f);
        for (int s = -1; s <= 1; s += 2) {
            float x = mix(1.5f, len - 0.9f, reach), z = s * (1.65f - 0.55f * grip), y = -0.4f;
            hand(m, x, y, z, 0.062f, PI / 2 + s * (0.1f + 0.42f * grip), -0.05f, grip, left);
            for (int k = -1; k < 2; k++) {
                for (int i = 0; i < 9; i++) { float f = i / 8f, px = x - 1.0f - (1 - f) * 1.6f * reach; m.point(Math.max(0.2f, px), y + 0.22f * k * (1 - f) - 0.3f * (1 - f) * (1 - f), z + s * 0.3f * (1 - f) + 0.2f * sin(f * 7 - t * 0.5f + k), (0.05f + 0.22f * f) * left, alpha(k == 0 ? INK : k < 0 ? DEEP : MOSS, left * smooth(f * 2.5f))); }
                m.ribbon(SMOKE, false, 2, -t * 0.1f);
            }
        }
        float bite = smooth((t - 7) / 4);
        if (t > 6) { fume(m, len, -0.2f, 0, 0.75f * bite, t, 2, left); hexMark(m, len, 1.45f, 0, 0.55f * bite, 0, left); }
        for (int i = 0; i < 3; i++) {                                                                      // the appetite goes bad and falls
            float f = clamp((t - 7 - i * 2) / (dur - 11)); if (f <= 0 || f >= 1) continue; float a = i * 2.2f + 0.6f;
            PaintFigure.rest(); MEAT.draw(m, len + 0.3f * cos(a), 1.2f - 2.0f * f * f + 0.8f * f, 1.7f * sin(a) * (0.6f + f), 0.056f, a + f * 4, f * 3 - 0.5f, -99, 99, 0.1f, tone(1 - smooth((f - 0.7f) / 0.3f)));
        }
        shatter(m, len, 0, 0, 1.6f, clamp((t - 9) / 12), 14, 2, MOSS, VIOLET);
    }

    /** Plague Wind: a rolling front of rotten fume that widens as it goes, full of flies, with a gaping skull riding in its face. */
    private void wind(MagicMesh m, float t, float dur, float len) {
        float e = t / dur, go = ease(e / 0.62f), left = 1 - smooth((e - 0.72f) / 0.28f), front = 1.6f + (len - 1.6f) * go;
        for (int i = 0, n = m.some(16, 8); i < n; i++) {
            float x = front - (i % 3) * 1.0f - 0.5f * rnd(i, 1); if (x < 1.6f) continue;
            float wide = 0.4f + 0.5f * x, a = i * 2.39996f + t * 0.09f, q = wide * (float) Math.sqrt(frac(i * 0.618f + 0.25f));
            fume(m, x, q * sin(a) * 0.45f - 0.2f, q * cos(a), 0.22f + 0.12f * x, t, i, 0.9f * left);
        }
        for (int k = 0; k < 8; k++) {                                                                       // the gusts
            int n = 10; float a = k * TAU / 8 + 0.3f;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), x = 1.0f + (front + 0.8f - 1.0f) * f, q = (0.5f + 0.52f * x) * sin(PI * 0.5f * f), ph = a + f * 2.2f - t * 0.16f; m.point(x, sin(ph) * q * 0.5f, cos(ph) * q, (0.03f + 0.17f * f * (1 - f * 0.55f)), alpha(k % 2 == 0 ? 0xFF8FDB3C : VIOLET, left * smooth(f * 3) * (1 - 0.3f * f))); }
            m.ribbon(STREAK, false, 1.5f, -t * 0.13f + k * 0.3f);
        }
        float big = ease(t / 6) * left;
        PaintFigure.rest(); SKULL.draw(m, front + 0.2f, 0.35f + 0.15f * sin(t * 0.6f), 0, 0.14f * big, PI / 2 + 0.25f * sin(t * 0.3f), -0.12f, -99, 99, 0.1f, alpha(0xFFB8E890, big));
        for (int i = 0, n = m.some(16, 6); i < n; i++) {
            float f = frac(rnd(i, 5) + t * 0.035f), x = 1.4f + (front - 0.8f) * f, wide = (0.5f + 0.5f * x), a = i * 2.4f + t * 0.45f;
            fly(m, x, sin(a) * wide * 0.5f + 0.2f, cos(a * 0.8f + i) * wide, 0.05f * left, PI / 2 + 0.6f * sin(a), t * 3 + i, left);
        }
        if (t < 7) across(m, SCRIPT, 2.5f, 0, 0, 0.7f + t * 0.1f, t * 0.2f, alpha(SICK, 1 - t / 7));
    }

    /** Effigy Curse: a straw doll with the foe's name rises over it, a thread ties the two, and long pins go in one by one; every prick is felt below. */
    private void effigy(MagicMesh m, float t, float dur, float len) {
        float e = t / dur, on = ease(t / 6), left = 1 - smooth((e - 0.87f) / 0.13f), head = ease(t / 7);
        float dx = len - 0.3f, dy = 1.45f + 0.1f * sin(t * 0.14f), dz = 1.55f;
        if (t < 9) { float k = 1 - t / 9; for (int i = 0; i < 7; i++) { float a = i * TAU / 7 + 0.2f, q = 0.9f + 0.7f * ease(t / 6); PaintFigure.rest(); PIN.draw(m, 2.0f + t * 0.3f, sin(a) * q * 0.8f, cos(a) * q, 0.05f, PI / 2, 0, -99, 99, 0.1f, tone(k)); } }
        int n = 22;
        for (int i = 0; i < n; i++) { float f = i / (n - 1f) * head, sw = sin(PI * f); X[i] = 0.9f + (dx - 0.9f) * f; Y[i] = -0.3f * (1 - f) + (dy + 0.6f) * f * f - 0.35f * sw + 0.08f * sin(f * 14 - t * 0.6f) * sw; Z[i] = 0.5f * (1 - f) + dz * f * f + 0.35f * sw; W[i] = 0.1f * left; }
        cord(m, n, BLOOD, left);
        for (int i = 0; i < n; i++) m.point(X[i], Y[i], Z[i], W[i] * 3, alpha(BLOOD, 0.5f * left));
        m.ribbon(SOFT, false, 0, 0.5f);
        if (t < 4) return;
        float jerk = 0; for (int i = 0; i < 4; i++) { float since = t - 13 - i * 9; if (since > 0 && since < 5) jerk = 1 - since / 5; }
        float grow = ease((t - 4) / 7);
        PaintFigure.rest(); PaintFigure.bend(1, -0.35f * jerk, 0, 0.12f * sin(t * 0.2f) + 0.3f * jerk); PaintFigure.bend(2, 0, 0, -0.35f * jerk - 0.1f); PaintFigure.bend(3, 0, 0, 0.35f * jerk + 0.1f);
        EFFIGY.draw(m, dx, dy - 0.2f, dz, 0.1f * grow, -PI / 2 - 0.35f, 0.1f * jerk, -99, 99, 0.1f, tone(left));
        flat(m, SCRIPT, dx, dy - 0.3f, dz, 1.0f * grow, t * 0.08f, alpha(VIOLET, left));
        for (int i = 0; i < 4; i++) {                                                                       // the pins
            float since = t - 9 - i * 9; if (since < 0) continue; float in = ease(since / 4);
            float yaw = -PI / 2 + (i % 2 == 0 ? 1 : -1) * (0.9f + 0.15f * i), py = dy + (i == 0 ? 0.9f : i == 1 ? 0.7f : i == 2 ? 1.7f : 0.3f), back = mix(2.8f, 0.7f, in);
            PaintFigure.rest(); PIN.draw(m, dx - sin(yaw) * back, py, dz - cos(yaw) * back, 0.082f, yaw, 0, -99, 99, 0.1f, tone(left * clamp(since / 2)));
            float felt = (since - 4) / 8;
            if (felt > 0 && felt < 1) {                                                                       // and the foe feels it
                float a = i * 1.9f + 0.4f;
                for (int k = -1; k < 2; k += 2) thorn(m, len, sin(a) * k * 1.7f * (1 - felt * 0.3f), cos(a) * k * 1.7f * (1 - felt * 0.3f), 0, -sin(a) * k * 1.2f, -cos(a) * k * 1.2f, 0.19f * (1 - felt), INK, BLOOD);
                m.light(len, 0, 0, 1.4f, BLOOD, 1 - felt); ripple(m, len, 0, 0, 1, 0, 0, 1.9f, felt, BLOOD);
            }
        }
        for (int k = 0; k < 3; k++) {                                                                        // the stitches that hold it fast
            float y = -0.7f + 0.55f * k, r = (0.75f - 0.05f * k) * (2 - ease((t - 7 - k * 2) / 6));
            if (t > 7 + k * 2) hoop(m, len, y, 0, 0.15f * sin(k * 2), 1, 0.15f * cos(k * 3), r, 0.055f, 0.045f, t * 0.05f + k, 18, DEEP, BLOOD, left);
        }
        hexMark(m, len, 1.6f, -0.9f, 0.55f * grow, 0, left);
    }

    /** Hex Swarm: a one-eyed hex on bat wings with two smaller ones buzzing round it, sting first (one swarm for each bolt). */
    private void swarm(MagicMesh m, float t, float dur, float len) {
        float arrive = dur * 0.85f, f = clamp(t / arrive), left = 1 - smooth((t - arrive) / (dur - arrive));
        float x = 1.2f + Math.max(0, len - 1.2f) * f, y = 0.2f + 1.2f * sin(PI * f) + 0.18f * sin(t * 2.1f), z = 1.0f * sin(TAU * f) + 0.2f * sin(t * 1.4f);
        if (t < 6) { float k = 1 - t / 6; across(m, SCRIPT, 2.4f, 0.2f, 0, 0.5f + 0.15f * t, t * 0.3f, alpha(VIOLET, k)); }
        float grown = 0.5f + 0.5f * ease(t / 3), yaw = PI / 2 - 0.5f * cos(TAU * f);
        imp(m, x, y, z, 0.17f * grown, yaw, 0.35f * cos(PI * f), t * 2.6f, left);
        for (int k = -1; k < 2; k += 2) { float a = t * 0.8f + k * PI / 2; imp(m, Math.max(1.2f, x - 1.3f - 0.4f * k), y + 0.9f * sin(a) * grown, z + k * 1.5f * grown + 0.3f * cos(a), 0.085f * grown, yaw, 0.2f * sin(a), t * 3.1f + k, left); }
        m.sprite(SOFT, true, x, y, z, 1.6f, 0, alpha(VIOLET, 0.65f * left));
        for (int k = -1; k < 2; k += 2) {                                                                    // its buzzing wake
            int n = 16;
            for (int i = 0; i < n; i++) { float g = Math.max(0, f - 0.4f * (1 - i / (n - 1f))), px = 1.2f + Math.max(0, len - 1.2f) * g; m.point(px, 0.2f + 1.2f * sin(PI * g) + 0.3f * sin(px * 3.3f + k * 2), 1.0f * sin(TAU * g) + k * 0.35f * cos(px * 3.3f), 0.06f + 0.34f * i / (n - 1f), alpha(k < 0 ? VIOLET : SICK, left * smooth(i / 8f))); }
            m.ribbon(SOFT, false, 0, 0.5f);
        }
        for (int i = 0, n = m.some(5, 3); i < n; i++) { float g = frac(t / 8 + i * 0.381f), q = Math.max(0, f - 0.3f * g); speck(m, 1.2f + Math.max(0, len - 1.2f) * q, 0.2f + 1.2f * sin(PI * q) - 0.8f * g * g, sin(TAU * q) + 0.5f * sin(i * 2.4f), 0.1f * (1 - g) * left, i + t * 0.3f, i % 2 == 0 ? INK : VIOLET); }
    }

    // ================================================================ zones
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        switch (spell) {
            case 4 -> formation(m, t, dur, r);
            case 5 -> giggling(m, t, dur, r);
            case 7 -> aegis(m, t, dur, r);
            case 8 -> rotPatch(m, t, dur, r);
            case 9 -> dwelling(m, t, dur, r);
            case 11 -> epidemic(m, t, dur, r);
            case 18 -> rotting(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }

    /** The formation under the caster: a turning circle of script, fangs of packed ash rising round it and ash drawn inwards. */
    private void formation(MagicMesh m, float t, float dur, float r) {
        float R = 2.3f * r, on = ease(t / 8), left = 1 - smooth((t - dur + 10) / 10);
        flat(m, SCRIPT, 0, 0.06f, 0, R * on, t * 0.035f, alpha(INK, left)); flat(m, SCRIPT, 0, 0.08f, 0, R * 0.93f * on, t * 0.035f, alpha(VIOLET, left));
        flat(m, SCRIPT, 0, 0.07f, 0, R * 0.6f * on, -t * 0.05f, alpha(0xFF9C96A2, left));
        for (int i = 0, n = m.some(8, 6); i < n; i++) {
            float a = i * TAU / n + t * 0.012f, c = cos(a), s = sin(a), up = ease((t - i) / 8) * left, h = (i % 2 == 0 ? 1.15f : 0.75f) * up * (1 + 0.08f * sin(t * 0.2f + i));
            thorn(m, c * R * 0.82f, 0, s * R * 0.82f, -c * 0.35f, h, -s * 0.35f, 0.3f * up, 0xFF241E2A, 0xFF9C96A2);
            stone(m, c * R * 0.82f, 0.14f, s * R * 0.82f, 0.22f * up, a, 0.3f, 0xFF2C2632, 0xFF8A8294);
            if (i % 2 == 0) shown(m, EYE, c * R * 0.86f, h + 0.3f, s * R * 0.86f, 0.27f * up, 0, alpha(LILAC, left));
        }
        for (int k = 0; k < 6; k++) {
            int n = 9;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), q = R * (1.25f - 1.0f * f), a = k * TAU / 6 + f * 1.8f + t * 0.05f; m.point(cos(a) * q, 0.18f + 0.25f * sin(PI * f), sin(a) * q, (0.04f + 0.18f * sin(PI * f)) * on, alpha(k % 2 == 0 ? 0xFF4A4551 : DEEP, left * smooth(f * 3) * smooth((1 - f) * 3))); }
            m.ribbon(SMOKE, false, 2, -t * 0.07f);
        }
        for (int i = 0, n = m.some(12, 6); i < n; i++) { float f = frac(t / 22 + i / (float) n), a = i * 2.4f - t * 0.02f, q = R * (1.1f - 0.9f * f); speck(m, cos(a) * q, 0.1f + 0.5f * sin(PI * f), sin(a) * q, 0.09f * sin(PI * f) * left, a, i % 3 == 0 ? LILAC : 0xFFB4AEBC); }
    }

    /** What is left after the first laugh: an ash fog the size of the blast, little faces bobbing and giggling in it, and a ring that closes on the second. */
    private void giggling(MagicMesh m, float t, float dur, float r) {
        float on = ease(t / 5), left = 1 - smooth((t - dur + 6) / 6), wait = clamp(t / 24);
        blot(m, 0, 0.03f, 0, r * on, t, 7, 0xFF2C2832, 0xFF6E6874, left * 0.95f);
        for (int i = 0, n = m.some(12, 8); i < n; i++) { float a = i * TAU / n + t * 0.02f, q = r * (i % 2 == 0 ? 0.88f : 0.6f) * on; fume(m, cos(a) * q, 0.3f, sin(a) * q, 0.62f, t, i, left); }
        for (int i = 0; i < 4; i++) {
            float a = i * PI / 2 + 0.4f + t * 0.03f, q = r * 0.66f * (1 - 0.45f * wait), y = 1.35f + 0.3f * Math.abs(sin(t * (0.35f + 0.5f * wait) + i * 1.3f));
            mask(m, cos(a) * q, y, sin(a) * q, 0.062f * ease((t - i) / 5) * left, -a - PI / 2 + 0.2f * sin(t * 0.8f + i), 0.1f * sin(t * 1.1f + i), 0.25f + 0.3f * Math.abs(sin(t * 1.7f + i)), left);
        }
        float closing = r * mix(1.1f, 0.15f, wait * wait);
        if (t < 25) { flat(m, SCRIPT, 0, 0.1f, 0, closing, -t * 0.15f, alpha(INK, left)); hoop(m, 0, 0.14f, 0, 0, 1, 0, closing, 0.07f, 0.05f, t * 0.1f, 24, DEEP, LILAC, left); }
        flat(m, MARK, 0, 0.12f, 0, 1.2f * on, t * 0.04f, alpha(LILAC, left * (0.6f + 0.4f * sin(t * (0.5f + wait)))));
    }

    /** Hex Aegis: six black tablets of script, each with a lidless eye and a row of teeth, walk a ring round the warded. */
    private void aegis(MagicMesh m, float t, float dur, float r) {
        float on = ease(t / 10), left = 1 - smooth((t - dur + 12) / 12), turn = t * 0.028f;
        flat(m, SCRIPT, 0, 0.05f, 0, r * 1.02f * on, -t * 0.02f, alpha(INK, left * 0.9f)); flat(m, SCRIPT, 0, 0.07f, 0, r * 0.96f * on, -t * 0.02f, alpha(VIOLET, left));
        int n = 6;
        for (int i = 0; i < n; i++) {
            float a = turn + i * TAU / n, c = cos(a), s = sin(a), up = ease((t - i) / 8), y = -0.6f + 1.2f * up + 0.06f * sin(t * 0.13f + i * 2) - 1.4f * (1 - left), q = r * 0.95f;
            float x = c * q, z = s * q, tx = -s, tz = c, w = 0.34f, h = 0.45f;
            box(m, x, y, z, tx * w, 0, tz * w, 0, h, 0, c * 0.06f, 0, s * 0.06f, 0xFF0E0616, 0xFF35164E, left);
            box(m, x, y + h + 0.05f, z, tx * (w + 0.07f), 0, tz * (w + 0.07f), 0, 0.06f, 0, c * 0.09f, 0, s * 0.09f, DEEP, LILAC, left);
            box(m, x, y - h - 0.05f, z, tx * (w + 0.07f), 0, tz * (w + 0.07f), 0, 0.06f, 0, c * 0.09f, 0, s * 0.09f, DEEP, LILAC, left);
            for (int k = -1; k < 2; k++) { thorn(m, x + tx * k * 0.28f, y + h + 0.1f, z + tz * k * 0.28f, c * 0.1f, k == 0 ? 0.26f : 0.18f, s * 0.1f, 0.08f * left, INK, LILAC); thorn(m, x + tx * k * 0.28f, y - h - 0.1f, z + tz * k * 0.28f, 0, -0.24f, 0, 0.08f * left, BOG, SICK); }
            for (int out = -1; out < 2; out += 2) {
                float px = x + c * 0.09f * out, pz = z + s * 0.09f * out;
                card(m, EYE, false, px, y + 0.1f, pz, tx * 0.34f * out, 0, tz * 0.34f * out, 0, 0.34f, 0, alpha(LILAC, left));
                card(m, MARK, false, px, y - 0.27f, pz, tx * 0.17f * out, 0, tz * 0.17f * out, 0, 0.17f, 0, alpha(SICK, left));
            }
            float b = a + TAU / n;                                                                             // the thread from ward to ward
            for (int k = 0; k <= 6; k++) { float f = k / 6f; m.point(mix(x, cos(b) * q, f), y * 0.9f - 0.3f * sin(PI * f), mix(z, sin(b) * q, f), 0.055f * on, alpha(VIOLET, left)); }
            m.ribbon(RIBBON, false, 1, -t * 0.08f);
        }
        for (int i = 0, k = m.some(9, 5); i < k; i++) { float f = frac(t / 30 + i / (float) k), a = i * 2.4f + turn; speck(m, cos(a) * r, 0.1f + 1.7f * f, sin(a) * r, 0.07f * sin(PI * f) * left, a, i % 2 == 0 ? SICK : LILAC); }
        float born = 1 - t / 14; if (born > 0) ripple(m, 0, 0.1f, 0, 0, 1, 0, r * 1.5f, 1 - born, VIOLET);
    }

    /** The rot left where the step began and ended: a festering blot with bubbles, one hand and the mark. */
    private void rotPatch(MagicMesh m, float t, float dur, float r) {
        float on = ease(t / 6), left = 1 - smooth((t - dur + 12) / 12);
        blot(m, 0, 0.045f, 0, r * on, t, 11, BOG, VIOLET, left);
        blot(m, 0.1f, 0.06f, -0.1f, r * 0.6f * on, t, 3, 0xFF050805, 0xFF3C6A1C, left);
        flat(m, MARK, 0, 0.1f, 0, r * 0.62f * on, t * 0.03f, alpha(LILAC, left * (0.65f + 0.35f * sin(t * 0.3f))));
        for (int k = -1; k < 2; k += 2) hand(m, k * r * 0.45f, -0.75f + 1.3f * ease((t - 4 - k * 2) / 10) * left, -k * r * 0.35f, 0.042f, k * 1.3f, -PI / 2 + 0.3f * sin(t * 0.16f + k), 0.45f + 0.4f * sin(t * 0.25f + k * 2), left);
        shown(m, MARK, 0, 2.6f + 0.1f * sin(t * 0.2f), 0, 0.5f * on, 0, alpha(VIOLET, left));
        for (int i = 0, n = m.some(9, 5); i < n; i++) { float f = frac(t / (14 + 5 * rnd(i, 1)) + rnd(i, 2)), a = i * TAU / n + 0.5f, q = r * (0.35f + 0.55f * rnd(i, 3)); FlowWet.dye(BOG, 0xFF62B428, LIME); FlowWet.glob(m, cos(a) * q, 0.06f + 0.18f * f, sin(a) * q, 0, 1, 0, 0.26f * sin(PI * f) * left, 0.2f, t, i, 6, 1); }
        for (int i = 0; i < 6; i++) { float a = i * 1.05f + 0.3f; thorn(m, cos(a) * r * 0.82f, 0, sin(a) * r * 0.82f, cos(a + 1) * 0.3f, (0.7f + 0.4f * rnd(i, 5)) * on * left, sin(a + 1) * 0.3f, 0.11f * left, INK, VIOLET); }
        fume(m, -r * 0.45f, 0.35f, r * 0.3f, 0.4f, t, 2, left * on); fume(m, r * 0.5f, 0.3f, -r * 0.35f, 0.36f, t, 5, left * on);
    }

    /** Dwelling of the Poison Cloud: a crooked black hut with an eye over its door shoulders out of the ground and breathes a fume that settles round it. */
    private void dwelling(MagicMesh m, float t, float dur, float r) {
        float up = ease(t / 14), live = 1 - smooth((t - dur + 10) / 10), sink = 5.5f * (1 - up) + 5.5f * smooth((t - dur + 18) / 18), spread = ease((t - 3) / 18);
        blot(m, 0, 0.02f, 0, 2.6f * ease(t / 8) * live, t, 2, BOG, 0xFF4A7A20, 1);
        flat(m, SCRIPT, 0, 0.09f, 0, r * ease(t / 12), t * 0.015f, alpha(INK, live)); flat(m, SCRIPT, 0, 0.11f, 0, r * 0.965f * ease(t / 12), t * 0.015f, alpha(0xFF24400F, live * 0.7f));
        float yaw = -PI / 2 + 0.3f, s = 0.17f, lean = 0.035f * sin(t * 0.11f);
        PaintFigure.rest();
        HOUSE.draw(m, 0, -sink, 0, s * (1 + 0.012f * sin(t * 0.3f)), yaw, lean, sink > 0.05f ? 0 : -9, 99, 0.3f, tone(live));
        for (int k = -1; k < 2; k += 2) m.light(-1.95f, 1.8f - sink, k * 1.1f, 0.9f, SICK, 0.55f * up * live);
        float top = 34 * s - sink;                                                                              // the chimney breathes skulls and cloud
        for (int i = 0, c = m.some(6, 4); i < c; i++) { float f = frac(t / 36 + i / (float) c), a = i * 2.4f; fume(m, 0.55f + cos(a) * 2.6f * f * f, top + 1.9f * sin(f * PI * 0.6f), 0.7f + sin(a) * 2.6f * f * f, 0.35f + 1.0f * f, t, i, up * live * smooth(f * 8) * (1 - smooth((f - 0.65f) / 0.35f))); }
        for (int i = 0; i < 2; i++) { float f = frac(t / 48 + i * 0.5f), a = i * 3 + 1; PaintFigure.rest(); SKULL.draw(m, 0.5f + cos(a) * 2.8f * f, top + 0.4f + 1.4f * sin(PI * f * 0.7f), 0.6f + sin(a) * 2.8f * f, 0.055f * sin(PI * f) * live * up, -PI / 2 + sin(t * 0.1f + i), 0, -99, 99, 0.1f, tone(0.95f)); }
        for (int ring = 0; ring < 2; ring++) {
            float rr = r * (ring == 0 ? 0.86f : 0.54f);
            for (int i = 0, c = m.some(ring == 0 ? 15 : 9, ring == 0 ? 9 : 5); i < c; i++) {
                float a = i * TAU / c + t * (ring == 1 ? -0.014f : 0.01f) + ring, f = frac(t / 44 + i * 0.381f + ring * 0.3f);
                fume(m, cos(a) * rr * spread, 0.3f + 0.4f * f, sin(a) * rr * spread, (0.7f + 0.45f * f) * (0.4f + 0.6f * spread), t, i + ring * 20, (0.6f + 0.3f * sin(PI * f)) * live * spread);
            }
        }
        for (int i = 0, c = m.some(5, 3); i < c; i++) {                                                          // things that look out of the fume
            float f = frac(t / 38 + i * 0.217f), a = i * 2.5f + (float) Math.floor(t / 38 + i * 0.217f) * 1.9f, q = r * (0.5f + 0.4f * rnd(i, 8)) * spread;
            shown(m, EYE, cos(a) * q, 1.2f + 0.3f * sin(a), sin(a) * q, 0.55f * sin(PI * f) * live, 0, alpha(LIME, smooth(sin(PI * f) * 2) * live));
        }
        for (int i = 0, c = m.some(10, 5); i < c; i++) { float f = frac(t / (15 + 6 * rnd(i, 5)) + rnd(i, 1)), a = i * TAU / c + 0.7f * rnd(i, 3), q = r * (0.45f + 0.5f * rnd(i, 4)); FlowWet.dye(BOG, i % 3 == 0 ? VIOLET : 0xFF62B428, LIME); FlowWet.glob(m, cos(a) * q, 0.1f + 0.5f * f, sin(a) * q, 0, 1, 0, 0.3f * sin(PI * f) * live * spread, 0.2f, t, i, 6, 1); }
    }

    /** Curse Epidemic lying in wait: a great eye hangs over the place, sickness creeps out in veins, flies circle and fume pools where it festers. */
    private void epidemic(MagicMesh m, float t, float dur, float r) {
        float on = ease(t / 20), left = 1 - smooth((t - dur + 20) / 20), pulse = 0.85f + 0.15f * sin(t * 0.25f);
        flat(m, SCRIPT, 0, 0.06f, 0, r * on, t * 0.006f, alpha(INK, left * 0.95f)); flat(m, SCRIPT, 0, 0.08f, 0, r * 0.975f * on, t * 0.006f, alpha(0xFF4A1A86, left * pulse));
        for (int i = 0, n = m.some(14, 9); i < n; i++) {
            float a = i * TAU / n + 0.22f * sin(i * 3.1f), q = r * (0.7f + 0.3f * rnd(i, 2)), grow = ease((t - 2 - rnd(i, 3) * 6) / 24);
            vein(m, cos(a) * 1.8f, sin(a) * 1.8f, cos(a) * q, sin(a) * q, 0.04f, 0.42f, i, grow, BOG, i % 2 == 0 ? VIOLET : 0xFF66B428, left * pulse);
            if (i % 2 == 0) vein(m, cos(a) * q * 0.55f, sin(a) * q * 0.55f, cos(a + 0.4f) * q * 0.85f, sin(a + 0.4f) * q * 0.85f, 0.05f, 0.24f, i + 40, ease((t - 18) / 20), BOG, VIOLET, left);
        }
        for (int i = 0, n = m.some(12, 7); i < n; i++) {
            float a = i * 2.39996f, q = r * (float) Math.sqrt((i + 1.5f) / (n + 2f)), up = ease((t - 8 - i) / 14);
            blot(m, cos(a) * q, 0.03f, sin(a) * q, 1.1f * up, t, i, BOG, 0xFF4A2070, left);
            fume(m, cos(a) * q, 0.45f + 0.2f * sin(t * 0.07f + i), sin(a) * q, 0.62f * up, t * 0.5f, i, left * 0.9f);
        }
        float ey = 7.5f + 0.3f * sin(t * 0.06f), eye = on * left, blink = 1 - 0.9f * (float) Math.exp(-Math.pow((frac(t / 90) - 0.5) * 30, 2));
        m.facing(0, ey, 0, G);
        for (int k = 0; k < 2; k++) { float s = (k == 0 ? 3.4f : 3.0f) * eye, push = k == 0 ? 0 : 0.1f; card(m, EYE, false, G[0] * push, ey + G[1] * push, G[2] * push, G[3] * s, 0, G[5] * s, G[6] * s * blink, G[7] * s * blink, G[8] * s * blink, alpha(k == 0 ? INK : LILAC, eye)); }
        m.halo(0, ey, 0, 1, 2.6f * eye, alpha(VIOLET, 0.6f * eye * blink));
        for (int k = 0; k < 2; k++) hoop(m, 0, ey, 0, 0.3f * sin(t * 0.03f + k * 2), 1, 0.3f * cos(t * 0.025f + k * 4), (3.6f + 0.7f * k) * eye, 0.07f, 0.05f, t * 0.04f * (k == 0 ? 1 : -1), 28, INK, k == 0 ? VIOLET : 0xFF66B428, left);
        for (int k = 0; k < 8; k++) { float a = k * TAU / 8 + t * 0.012f; thorn(m, cos(a) * 2.6f * eye, ey - 0.3f, sin(a) * 2.6f * eye, cos(a) * 1.5f * eye, -0.9f, sin(a) * 1.5f * eye, 0.22f * eye, INK, VIOLET); }
        for (int i = 0, n = m.some(24, 10); i < n; i++) {                                                         // three wheels of flies
            int w = i % 3; float a = i * 0.37f + (i / 3) * 0.9f + t * (w == 1 ? -0.05f : 0.042f), q = r * (w == 0 ? 0.92f : w == 1 ? 0.6f : 0.3f) * on + 0.5f * sin(t * 0.2f + i), y = 1.4f + 0.7f * w + 0.6f * sin(t * 0.15f + i * 2);
            fly(m, cos(a) * q, y, sin(a) * q, 0.075f * left * on, -a + (w == 1 ? PI : 0), t * 3 + i, left);
        }
    }

    /** Rotting Ground: the soil goes black and grows mouths; rings of teeth open and snap, rotten hands claw up and pus boils. */
    private void rotting(MagicMesh m, float t, float dur, float r) {
        float on = ease(t / 10), left = 1 - smooth((t - dur + 10) / 10), R = r * on;
        blot(m, 0, 0.03f, 0, R, t, 17, BOG, 0xFF35541C, left);
        blot(m, -0.4f, 0.045f, 0.3f, R * 0.62f, t, 23, 0xFF060A05, 0xFF241040, left);
        for (int i = 0, n = m.some(9, 6); i < n; i++) { float a = i * TAU / n + 0.2f; vein(m, cos(a) * 0.6f, sin(a) * 0.6f, cos(a + 0.25f) * r * 1.04f, sin(a + 0.25f) * r * 1.04f, 0.075f, 0.2f, i, ease((t - i) / 16), INK, i % 2 == 0 ? VIOLET : 0xFF6AB02C, left); }
        for (int i = 0; i < 4; i++) {                                                                             // the mouths in the ground
            float a = i * PI / 2 + 0.55f, q = i == 0 ? 0 : r * 0.58f, x = cos(a) * q, z = sin(a) * q, size = (i == 0 ? 1.55f : 1.05f) * ease((t - 4 - i * 3) / 8);
            if (size < 0.1f) continue;
            float chew = frac(t / 16 + i * 0.27f), shut = smooth((chew - 0.62f) / 0.1f) * (1 - smooth((chew - 0.85f) / 0.15f));
            blot(m, x, 0.09f, z, size, t, i, 0xFF2A0620, 0xFF8C1854, left);
            blot(m, x, 0.11f, z, size * (0.62f - 0.4f * shut), t, i + 9, 0xFF050005, 0xFF34041E, left);
            fangs(m, x, 0.08f, z, size * (1.02f - 0.55f * shut), (0.85f + 0.45f * shut) * (i == 0 ? 1.25f : 0.95f) * left, a, 11, 0xFF5C5648, BONE);
        }
        for (int i = 0; i < 3; i++) {
            float a = i * TAU / 3 + 1.7f, q = r * 0.78f, up = ease((t - 8 - i * 4) / 9) * left, sway = sin(t * 0.15f + i * 2.1f);
            if (up > 0.05f) hand(m, cos(a) * q, -1.1f + 2.0f * up, sin(a) * q, 0.066f, -a - PI / 2 + 0.3f * sway, -PI / 2 + 0.3f * sway, 0.4f + 0.45f * sin(t * 0.22f + i), 1);
        }
        for (int i = 0, n = m.some(12, 6); i < n; i++) { float f = frac(t / (13 + 6 * rnd(i, 5)) + rnd(i, 1)), a = i * 2.39996f, q = r * (float) Math.sqrt((i + 0.6f) / (n + 1f)); FlowWet.dye(BOG, i % 3 == 0 ? VIOLET : 0xFF6AC028, LIME); FlowWet.glob(m, cos(a) * q * on, 0.12f + 0.45f * f, sin(a) * q * on, 0, 1, 0, 0.28f * sin(PI * f) * left, 0.2f, t, i, 6, 1); }
        for (int i = 0, n = m.some(10, 7); i < n; i++) { float a = i * TAU / n + 0.1f, h = (0.9f + 0.6f * rnd(i, 4)) * ease((t - i) / 10) * left, x = cos(a) * r, z = sin(a) * r; thorn(m, x, 0, z, cos(a + 1.9f) * 0.5f, h, sin(a + 1.9f) * 0.5f, 0.14f * left, INK, 0xFF4A3A5A); thorn(m, x + cos(a + 1.9f) * 0.25f, h * 0.5f, z + sin(a + 1.9f) * 0.25f, cos(a) * 0.45f, h * 0.3f, sin(a) * 0.45f, 0.08f * left, INK, VIOLET); }
        for (int i = 0; i < 5; i++) { float a = i * 1.26f + 0.9f; float f = frac(t / 34 + i * 0.2f); fume(m, cos(a) * r * 0.55f, 0.3f + 2.2f * f, sin(a) * r * 0.55f, (0.35f + 0.55f * f) * on, t * 0.6f, i + 30, left * 0.85f * smooth(f * 6) * (1 - smooth((f - 0.6f) / 0.4f))); }
    }

    // ================================================================ bursts
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        float e = clamp(t / dur);
        switch (spell) {
            case 0 -> strikeEnd(m, t, e, p);
            case 1 -> gnaw(m, t, e, p);
            case 2 -> wither(m, t, e, p);
            case 3 -> bite(m, t, dur, e, p);
            case 5 -> { if (p < 1.3f) ashPop(m, t, e, p); else ashMaw(m, t, dur, e, p); }
            case 7 -> cleansed(m, t, e, p);
            case 9 -> belch(m, t, e, p);
            case 10 -> { if (dur > 40) bull(m, t, dur); else if (p < 1.3f) hoof(m, t, e, p); else if (p < 2) summon(m, t, e, p); else volley(m, t, e, p); }
            case 11 -> { if (p < 1) sickTick(m, t, e, p); else outbreak(m, t, e, p); }
            case 12 -> pricked(m, t, e, p);
            case 14 -> jinx(m, t, dur, e, p);
            case 17 -> nip(m, t, e, p);
            default -> { return false; }
        }
        return true;
    }

    /** The end of the lance: it breaks into black splinters round a split of violet light. */
    private void strikeEnd(MagicMesh m, float t, float e, float p) {
        float out = ease(e * 2), k = 1 - smooth((e - 0.45f) / 0.55f);
        for (int i = 0, n = m.some(14, 8); i < n; i++) { float d = p * (0.3f + 2.2f * out) * (0.7f + 0.6f * rnd(i, 1)); crystal(m, way(i, n, 0) * d, way(i, n, 1) * d * 0.8f + 0.3f, way(i, n, 2) * d, way(i, n, 0) * p * 1.1f * k, way(i, n, 1) * p * 0.9f * k, way(i, n, 2) * p * 1.1f * k, 0.19f * p * k, t * 0.2f + i, 0xFF12041E, i % 3 == 0 ? 0xFF4A8A24 : 0xFF7A28C8, k); }
        m.light(0, 0.2f, 0, 2.2f * p, VIOLET, 1 - smooth(e * 2.5f));
        for (int i = 0; i < 6; i++) { float a = i * PI / 3 + 0.3f; bolt(m, 0, 0.2f, 0, cos(a) * 2.6f * p * out, 0.2f + sin(a) * 2.6f * p * out, sin(a * 2) * p, 0.35f * p, 0.09f * p, i + (int) (t / 2), 1 - smooth(e * 1.8f), VIOLET, PALE); }
        fume(m, 0, 0.2f, 0, 1.2f * p * out, t, 1, k * 0.8f);
        float big = 0.4f + 1.05f * p * ease(e * 4);
        hexMark(m, 0, 0.5f, 0, big, 0.25f * ease(e * 3), 1 - smooth((e - 0.35f) / 0.4f));
        flat(m, MARK, 0, -0.9f, 0, 2.0f * p * out, 0.6f, alpha(VIOLET, k));
    }

    /** The badgers latch on: two come in from both sides, jaws shut on the prey, and worry it until the venom bursts. */
    private void gnaw(MagicMesh m, float t, float e, float p) {
        float in = ease(e * 4), k = 1 - smooth((e - 0.7f) / 0.3f), shake = sin(t * 3.1f) * (e > 0.2f ? 1 : 0);
        for (int s = -1; s <= 1; s += 2) {
            float z = s * mix(2.6f, 0.85f, in) * p;
            PaintFigure.rest(); PaintFigure.bend(2, e < 0.2f ? 0.9f : 0.25f + 0.2f * shake, 0, 0); PaintFigure.bend(1, -0.2f, 0.25f * shake, 0);
            for (int i = 0; i < 4; i++) PaintFigure.bend(3 + i, 0.5f * sin(t * 2 + i * 2), 0, 0);
            PaintFigure.bend(7, 0.3f, 0.5f * shake, 0);
            BADGER.draw(m, 0.12f * shake * s, -0.35f + 0.25f * s, z, 0.075f * p, s > 0 ? PI : 0, 0.2f * shake, -99, 99, 0.1f, tone(k));
        }
        float bite = clamp((e - 0.2f) * 1.6f);
        for (int s = -1; s <= 1; s += 2) for (int i = 0; i < 3; i++) {                                                 // the tooth marks
            float g = ease((e - 0.2f - 0.06f * i) * 6); if (g <= 0 || k <= 0) continue;
            thorn(m, -0.9f + 0.55f * i, 0.95f * p + s * 0.55f * p * (1 - g) + s * 0.34f, 0, -0.1f, -s * 0.6f * g, 0, 0.13f * k, 0xFF6A6250, BONE);
        }
        m.light(0, 0, 0, 1.4f * p, SICK, smooth((e - 0.2f) * 8) * (1 - smooth((e - 0.35f) * 3)));
        FlowWet.dye(0xFF12280A, 0xFF6ACC28, LIME); FlowWet.crown(m, 0, -0.85f, 0, 0, 1, 0, 1.8f * p, 1.7f * p, bite, 5, 5, k);
        shatter(m, 0, 0, 0, 2.3f * p, bite, 9, 4, SICK, VIOLET);
        blot(m, 0, -0.93f, 0, 1.5f * p * ease(e * 2), t, 8, BOG, SICK, k);
        shown(m, MARK, 0, 1.55f * p + 0.5f, 0, 0.6f * p * ease((e - 0.3f) * 4), 0, alpha(LILAC, k));
    }

    /** The hex finds the soul: a pale shape of the foe is dragged out behind it, and its black hearts crack and fall away one by one. */
    private void wither(MagicMesh m, float t, float e, float p) {
        float pull = ease((e - 0.04f) * 2.4f), k = 1 - smooth((e - 0.72f) / 0.28f);
        float x = 0.7f * pull * p, y = 1.55f * pull * p, wob = 0.14f * sin(t * 0.7f) * pull;
        for (int pass = 0; pass < 2; pass++) {                                                                       // the soul torn loose upward, arms flung wide, and its smear
            float f = pass == 0 ? 1 : 0.55f, a = (pass == 0 ? 0.92f : 0.45f) * k * smooth(e * 8), hx = x * f, hy = y * f, hz = wob * f;
            box(m, hx, hy + 1.1f, hz, 0.45f, 0.06f, 0, -0.06f, 0.45f, 0, 0, 0, 0.45f, 0xFF8A5CC8, 0xFFF0E4FF, a);
            box(m, hx - 0.03f, hy + 0.12f, hz, 0.22f, 0.07f, 0, -0.18f, 0.55f, 0, 0, 0, 0.45f, 0xFF6A3CA8, 0xFFD8C0FF, a);
            for (int s = -1; s < 2; s += 2) box(m, hx, hy + 0.7f, hz + s * 1.15f, 0.17f, 0, 0, 0, 0.17f, 0.04f * s, 0, -s * 0.3f * pull, 0.7f, 0xFF6A3CA8, 0xFFD8C0FF, a);
        }
        for (int s = -1; s < 2; s += 2) { shown(m, EYE, x - 0.52f, y + 1.15f, wob + s * 0.24f, 0.23f, 0, alpha(INK, k)); }
        shown(m, MOUTH, x - 0.52f, y + 0.82f, wob, 0.22f, 0, alpha(INK, k));
        for (int i = 0; i < 4; i++) { for (int j = 0; j < 7; j++) { float f = j / 6f; m.point(x * f + 0.3f * sin(f * 7 + i) * sin(PI * f), mix(-0.6f + 0.3f * i, y - 0.3f + 0.2f * i, f), (0.55f * sin(i * 2.4f) + 0.3f * sin(f * 8 - t * 0.6f + i)) * sin(PI * f), 0.1f * (1 - 0.5f * f), alpha(i % 2 == 0 ? VIOLET : PALE, k * smooth(e * 7))); } m.ribbon(RIBBON, false, 1, -t * 0.1f); }
        for (int i = 0; i < 5; i++) {                                                                                // the hearts, wheeling round it
            float a = i * TAU / 5 + PI + t * 0.045f, born = ease((t - i * 0.6f) / 4), die = clamp((t - 9 - i * 4) / 9), hy0 = 1.0f + 0.35f * sin(a * 2 + t * 0.2f), hx = cos(a) * 1.9f * p, hz = sin(a) * 2.0f * p, hy = hy0 - 1.5f * die * die;
            if (die < 0.95f) { PaintFigure.rest(); HEART.draw(m, hx, hy, hz, 0.075f * p * born * (1 - 0.45f * die) * (1 + 0.3f * (die > 0 ? 1 - die : 0)), PI / 2 - a, die * 2.2f * (i % 2 == 0 ? 1 : -1), -99, 99, 0.1f, tone((1 - die) * k)); }
            if (die > 0 && die < 1) shatter(m, hx, hy0, hz, 1.1f, die, 7, i, BLOOD, SICK);
        }
        for (int i = 0, n = m.some(8, 6); i < n; i++) { float a = i * TAU / n, h = (0.6f + 0.6f * rnd(i, 2)) * ease(e * 3) * k; thorn(m, cos(a) * 1.4f * p, -0.95f, sin(a) * 1.4f * p, cos(a + 1.5f) * 0.35f, h, sin(a + 1.5f) * 0.35f, 0.1f * k, INK, 0xFF5A4A68); }
        flat(m, SCRIPT, 0, -0.9f, 0, 1.7f * p * ease(e * 3), -t * 0.1f, alpha(VIOLET, k));
        fume(m, 0, -0.45f, 0, 0.7f * p, t, 3, k * ease(e * 4) * 0.8f);
    }

    /** The lizard catches its prey: it rears up with jaws wide and clamps, venom sprays and two marks are burnt over the head. */
    private void bite(MagicMesh m, float t, float dur, float e, float p) {
        float lunge = ease(t / 5), shut = smooth((t - 6) / 3), k = 1 - smooth((e - 0.72f) / 0.28f), shake = t > 9 && t < 20 ? 0.12f * sin(t * 2.6f) : 0;
        lizard(m, mix(-3.4f, -1.55f, lunge), mix(-1.0f, -0.55f, lunge) + Math.abs(shake) - 0.4f * smooth((e - 0.6f) * 3), shake, 0.062f * p, t * 0.9f, (1 - shut) * lunge + 0.12f, -0.55f * lunge * (1 - 0.4f * smooth((e - 0.6f) * 3)), k);
        for (int s = -1; s <= 1; s += 2) {                                                                          // the clamp itself, larger than life: two curved jaws
            float y = 0.45f + s * mix(2.0f, 0.55f, shut) * p, gone = 1 - smooth((t - 12) / 6);
            if (gone < 0.03f) continue;
            for (int i = 0; i <= 10; i++) { float a = -1.7f + 0.34f * i; X[i] = -0.25f + cos(a) * 1.45f * p; Y[i] = y + s * 0.18f * cos(a); Z[i] = sin(a) * 2.05f * p; W[i] = (0.09f + 0.24f * cos(a * 0.85f)) * gone * p; }
            cord(m, 11, BRASS, gone);
            for (int i = 1; i < 10; i++) thorn(m, X[i], Y[i], Z[i], -0.05f, -s * (i % 2 == 1 ? 1.45f : 0.8f) * p * gone, 0, 0.21f * p * gone, 0xFF8A7A58, BONE);
        }
        if (t > 8) {
            float h = (t - 8) / (dur - 8);
            m.light(0, 0.2f, 0, 1.8f * p, SICK, 1 - smooth(h * 4));
            FlowWet.dye(0xFF12280A, 0xFF6ACC28, LIME); FlowWet.crown(m, 0, -0.9f, 0, 0, 1, 0, 1.9f * p, 2.0f * p, clamp(h * 1.8f), 8, 2, k);
            shatter(m, 0, 0.2f, 0, 2.6f * p, clamp(h * 1.6f), 18, 6, SICK, BRASS);
            for (int s = -1; s < 2; s += 2) hexMark(m, 0, 2.4f, s * 0.75f, 0.65f * ease(h * 4) * p, s * 0.2f, k);
            for (int i = 0, n = m.some(7, 4); i < n; i++) { float f = frac(h * 3 + i * 0.381f); speck(m, 0.5f * sin(i * 2.4f), 0.7f - 1.6f * f * f, 0.5f * cos(i * 2.4f), 0.1f * (1 - f) * k, i + t * 0.2f, SICK); }
            blot(m, 0, -0.96f, 0, 1.6f * p * ease(h * 3), t, 4, BOG, SICK, k);
        }
    }

    /** The first laugh: the face bursts into a ring of ash and a black band is slapped across the eyes. */
    private void ashPop(MagicMesh m, float t, float e, float p) {
        float out = ease(e * 2), k = 1 - smooth((e - 0.5f) / 0.5f);
        for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = i * TAU / n; fume(m, cos(a) * 2.2f * p * out, -0.2f + 0.3f * sin(i * 2.1f), sin(a) * 2.2f * p * out, 0.6f * p, t, i, k); }
        shatter(m, 0, 0.2f, 0, 2.8f * p, e, 24, 1, 0xFFC8C2CE, VIOLET);
        float wrap = ease(t / 6);
        for (int j = 0; j < 2; j++) hoop(m, 0, 0.72f + 0.12f * j, 0, 0.12f * sin(t * 0.3f + j * 2), 1, 0.12f * cos(t * 0.3f), mix(2.2f, 0.5f + 0.06f * j, wrap) * p, 0.1f, 0.08f, t * 0.2f * (j == 0 ? 1 : -1), 20, INK, DEEP, k);
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + t * 0.06f; across(m, MOUTH, cos(a) * 1.9f * p * out, 1.1f + 0.7f * e, sin(a) * 1.9f * p * out, 0.4f * p, 0.4f * sin(t + i), alpha(INK, k)); }
        m.light(0, 0.2f, 0, 2.0f * p, LILAC, 1 - smooth(e * 3)); ripple(m, 0, -0.85f, 0, 0, 1, 0, 2.6f * p, e * 1.6f, 0xFFC8C2CE);
    }

    /** The second laugh: a huge face of ash heaves out of the ground, jaws gaping, snaps shut and blows into a tower of ash. */
    private void ashMaw(MagicMesh m, float t, float dur, float e, float p) {
        float up = ease(t / 7), snap = smooth((t - 9) / 3), k = 1 - smooth((e - 0.68f) / 0.32f), R = 2.7f * p;
        for (int s = 0; s < 4; s++) {                                                                                // four faces so it grins at everyone
            float a = s * PI / 2 + 0.4f;
            mask(m, cos(a) * R * 0.55f, -2.6f + 3.4f * up + 0.7f * snap, sin(a) * R * 0.55f, 0.088f * p * up, PI / 2 - a, -0.25f + 0.2f * snap, mix(0.85f, 0.02f, snap), k * (1 - 0.35f * smooth((t - 13) / 8)));
        }
        if (t > 9) {
            float h = (t - 9) / (dur - 9), rise = ease(h * 2.2f);
            for (int i = 0, n = m.some(14, 9); i < n; i++) { float f = i / (float) n, a = i * 2.4f + t * 0.07f, q = (0.4f + 1.3f * f * f) * p * rise; fume(m, cos(a) * q, -0.6f + 5.5f * f * rise, sin(a) * q, (0.75f + 0.55f * f) * p * rise, t, i, k); }
            for (int i = 0; i < 9; i++) { float a = i * TAU / 9, d = R * 1.5f * ease(h * 2); point3(m, 0, -0.8f, 0, cos(a) * d * 0.55f, 4.5f * (i % 2 == 0 ? 1 : 0.6f) * ease(h * 3), sin(a) * d * 0.55f, 0.3f * p * (1 - h), 0.02f, 0.4f, 1, 4, i, INK, i % 3 == 0 ? VIOLET : 0xFFB4AEBC, 1 - h); }
            m.light(0, 0.6f, 0, 3.2f * p, VIOLET, 1 - smooth(h * 2.5f)); ripple(m, 0, -0.8f, 0, 0, 1, 0, R * 1.6f, h * 1.3f, LILAC);
            shatter(m, 0, 0.4f, 0, 3.6f * p, h, 30, 8, 0xFFC8C2CE, VIOLET);
        }
        blot(m, 0, -0.95f, 0, R * ease(t / 6), t, 6, 0xFF211E26, VIOLET, k);
    }

    /** The warded are washed clean: old curses peel off in rags of script, climb and burn pale, and the broken mark falls apart above. */
    private void cleansed(MagicMesh m, float t, float e, float p) {
        float k = 1 - smooth((e - 0.6f) / 0.4f);
        for (int s = 0; s < 5; s++) {
            int n = 10;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), a = s * TAU / 5 + f * 2.6f + t * 0.18f, q = (1.45f + 0.5f * e) * p; X[i] = cos(a) * q; Y[i] = -0.9f + 2.4f * ease(e * 1.4f) * f + 1.0f * e; Z[i] = sin(a) * q; W[i] = (0.06f + 0.26f * sin(PI * f)) * p * k; }
            cord(m, n, s % 2 == 0 ? VIOLET : SICK, k);
        }
        for (int i = 0; i < 7; i++) { float a = i * TAU / 7 + 0.3f, q = 1.55f * p; thorn(m, cos(a) * q, -0.9f, sin(a) * q, cos(a) * 0.6f * p, 1.7f * p * ease(e * 3) * k, sin(a) * 0.6f * p, 0.22f * p * k, INK, i % 2 == 0 ? VIOLET : 0xFF5AA828); }
        for (int i = 0, n = m.some(12, 8); i < n; i++) {                                                             // the rags of the old curses
            float a = i * 2.39996f, f = clamp(e * 1.5f - 0.4f * rnd(i, 3)), q = (0.35f + 1.5f * ease(f)) * p, y = -0.7f + 1.6f * rnd(i, 2) + 1.9f * f, w = 0.2f * (1 - f) * p;
            box(m, cos(a) * q, y, sin(a) * q, cos(a + f * 6) * w, 0, sin(a + f * 6) * w, 0, w * 1.5f, 0, -sin(a) * 0.03f, 0, cos(a) * 0.03f, blend(INK, VIOLET, f), blend(0xFF5A2A90, 0xFFFFFFFF, f), 1 - smooth((f - 0.7f) / 0.3f));
        }
        for (int i = 0; i < 6; i++) { float a = i * PI / 3 + 0.2f, q = (1.4f + 0.9f * ease(e * 1.5f)) * p; shown(m, i % 2 == 0 ? MARK : EYE, cos(a) * q, -0.1f + 1.9f * e + 0.3f * sin(i * 2.0f), sin(a) * q, 0.3f * p * (1 - 0.6f * e), e * 3 + i, alpha(blend(VIOLET, PALE, e * 1.5f), k)); }
        ripple(m, 0, -0.9f, 0, 0, 1, 0, 2.4f * p, e * 1.4f, PALE);
        for (int i = 0, n = m.some(14, 7); i < n; i++) { float f = frac(rnd(i, 1) + e), a = i * 2.4f; m.sprite(SPARK, true, cos(a) * 1.4f * p, -0.8f + 2.8f * f, sin(a) * 1.4f * p, 0.16f * sin(PI * f), t, alpha(PALE, k)); }
    }

    /** The fume bursts up where the house is about to stand. */
    private void belch(MagicMesh m, float t, float e, float p) {
        float out = ease(e * 2.2f), k = 1 - smooth((e - 0.5f) / 0.5f);
        for (int i = 0, n = m.some(11, 7); i < n; i++) { float a = i * 2.39996f, q = (0.5f + 2.6f * rnd(i, 1)) * p * out; fume(m, cos(a) * q, -0.6f + 2.2f * rnd(i, 2) * out, sin(a) * q, 0.75f * p * (0.5f + out), t, i, k); }
        FlowWet.dye(0xFF060A05, 0xFF2C4A1E, 0xFF62B428); FlowWet.crown(m, 0, -0.95f, 0, 0, 1, 0, 1.9f * p, 1.4f * p, clamp(e * 1.3f), 9, 3, k);
        shatter(m, 0, -0.5f, 0, 3.2f * p, e, 22, 2, MOSS, VIOLET); ripple(m, 0, -0.88f, 0, 0, 1, 0, 3.6f * p, e * 1.5f, SICK);
    }

    /** Ultra Giant Bull: the house of the curse as a bull, black with violet windows, horns of bone and cannons on its flanks, charging twenty blocks. */
    private void bull(MagicMesh m, float t, float dur) {
        float ground = -1.62f, s = 0.15f;
        float run = Math.min(28, t), x = 5.6f + 0.7f * run, rise = ease(t / 5), melt = smooth((t - 39) / (dur - 39));
        float charge = t < 28 ? 1 : 0, gait = run * 0.95f, fire = smooth((t - 28) / 2) * (1 - smooth((t - 35) / 4));
        float y = ground - 5.2f * (1 - rise) + Math.abs(sin(gait)) * 0.4f * charge - 7.4f * melt;
        PaintFigure.rest();
        PaintFigure.bend(1, 0.16f * charge + 0.07f * sin(gait * 2) - 0.3f * fire, 0, 0);
        for (int i = 0; i < 4; i++) PaintFigure.bend(2 + i, 0.6f * charge * sin(gait + (i < 2 ? 0 : PI) + (i % 2) * 0.6f), 0, 0);
        PaintFigure.bend(6, 0.3f * sin(gait), 0, 0.25f * sin(gait * 0.7f));
        BULL.draw(m, x - 0.6f * fire * (0.5f + 0.5f * sin(t * 2)), y, 0, s, PI / 2, 0.035f * sin(gait) * charge, ground, 99, 0.5f, 0xFFFFFFFF);
        blot(m, x, ground + 0.03f, 0, 4.2f * ease(t / 4) * (1 + 0.5f * melt), t, 5, BOG, VIOLET, 1 - smooth((t - dur + 5) / 5));
        shown(m, MARK, x + 35 * s, y + (28 - 3 * charge) * s, 0, 0.8f, 0, alpha(PALE, rise * (1 - melt) * (0.7f + 0.3f * sin(t * 0.6f))));
        if (t < 41) {
            for (int k = -1; k < 2; k += 2) {                                                                      // cannon mouths and horn smoke
                for (int j = 0; j < 2; j++) { float cx = x + (j == 0 ? 4 : -12) * s; m.sprite(SOFT, true, cx, y + 29 * s, k * 21.8f * s, 0.65f + 1.1f * fire, 0, alpha(VIOLET, rise * (0.55f + 0.45f * fire))); if (fire > 0) { across(m, SCRIPT, cx, y + 29 * s, k * (22 * s + fire * 0.6f), 1.3f * fire, t * 0.4f, alpha(LILAC, fire)); fume(m, cx, y + 33 * s, k * (24 * s + 0.8f * (t - 28) / 8), 0.85f, t, j + k + 3, fire); } }
                int n = 12;
                for (int i = 0; i < n; i++) { float f = i / (n - 1f); m.point(x + 34 * s - 10 * f * Math.min(1, run / 8), y + 49 * s - 2 * f + 0.5f * sin(f * 8 - t * 0.6f), k * (27 * s + 0.7f * sin(f * 5)), (0.14f + 0.6f * f), alpha(blend(VIOLET, BOG, f), 0.9f * rise * (1 - f * f) * (1 - melt))); }
                m.ribbon(SMOKE, false, 2.5f, -t * 0.08f);
            }
        }
        if (t < 30) for (int i = 0, n = m.some(10, 5); i < n; i++) { float f = frac(t / 9 + i * 0.381f), a = i * 2.4f; fume(m, x - 2.2f - 5.5f * f, ground + 0.5f + 1.2f * f, (i % 2 == 0 ? 1 : -1) * (1.6f + 2.0f * f), (0.45f + 0.9f * f), t, i, (1 - f) * smooth(t / 5)); speck(m, x - 1.4f - 5 * f, ground + 2.6f * sin(PI * f), 2.6f * sin(a), 0.23f * (1 - f), a + t * 0.3f, i % 2 == 0 ? VIOLET : SICK); }
        if (melt > 0) for (int i = 0, n = m.some(24, 10); i < n; i++) { float f = clamp(melt * 1.3f - 0.3f * rnd(i, 1)); speck(m, x + (rnd(i, 2) - 0.5f) * 8, ground + (0.6f + 5.2f * rnd(i, 3)) * (1 - f * f), (rnd(i, 4) - 0.5f) * 5.2f, 0.48f * (1 - f * 0.8f), i + f * 4, i % 4 == 0 ? VIOLET : i % 4 == 1 ? MOSS : DEEP); }
    }

    /** A hoof of the bull coming down: a crack with the mark in it, black blocks jumping. */
    private void hoof(MagicMesh m, float t, float e, float p) {
        float k = 1 - smooth((e - 0.5f) / 0.5f);
        flat(m, MARK, 0, -0.9f, 0, 1.7f * p * ease(e * 3), t * 0.05f, alpha(LILAC, k));
        for (int i = 0, n = m.some(7, 4); i < n; i++) { float a = i * TAU / n + 0.4f; vein(m, 0, 0, cos(a) * 2.4f * p, sin(a) * 2.4f * p, -0.93f, 0.2f, i, ease(e * 3), INK, VIOLET, k); }
        for (int s = -1; s < 2; s += 2) for (int i = 0; i < 4; i++) { float f = clamp(e * 1.4f); speck(m, -0.4f * i, -0.9f + 2.4f * sin(PI * f) * (0.5f + 0.5f * rnd(i, s + 2)), s * (0.8f + 2.0f * f + 0.25f * i), 0.22f * (1 - f) * p, i + t * 0.4f, i % 2 == 0 ? DEEP : MOSS); }
        ripple(m, 0, -0.86f, 0, 0, 1, 0, 2.8f * p, e * 1.3f, VIOLET);
        for (int i = 0, n = m.some(5, 3); i < n; i++) { float a = i * TAU / n + 1.1f; fume(m, cos(a) * 1.8f * p * ease(e * 2), -0.6f, sin(a) * 1.8f * p * ease(e * 2), 0.55f * p, t, i, k); }
    }

    /** Where the bull is called: a black pool boils and throws up a collar of matter and script. */
    private void summon(MagicMesh m, float t, float e, float p) {
        float out = ease(e * 2.5f), k = 1 - smooth((e - 0.55f) / 0.45f);
        flat(m, SCRIPT, 0, -0.88f, 0, 2.4f * p * out, t * 0.15f, alpha(LILAC, k)); flat(m, SCRIPT, 0, -0.9f, 0, 2.6f * p * out, t * 0.15f, alpha(INK, k));
        for (int i = 0, n = m.some(18, 10); i < n; i++) { float a = i * TAU / n + e * 2, q = (1.7f + 0.5f * rnd(i, 1)) * p, f = clamp(e * 1.5f - 0.3f * rnd(i, 2)); speck(m, cos(a) * q, -0.9f + 3.2f * p * sin(PI * f) * (0.4f + rnd(i, 3)), sin(a) * q, 0.24f * p * (1 - f), i + t * 0.3f, i % 3 == 0 ? VIOLET : DEEP); }
        m.light(0, 0.5f, 0, 2.2f * p, VIOLET, 1 - smooth(e * 2));
        for (int i = 0, n = m.some(8, 6); i < n; i++) {                                                             // the matter of the house drawn up into one mass
            float a = i * TAU / n + 0.3f, up = ease(e * 2.2f - i * 0.04f), q = (2.3f - 1.2f * e) * p;
            thorn(m, cos(a) * q, -0.95f, sin(a) * q, -cos(a) * q * 0.5f, 2.6f * p * up * k, -sin(a) * q * 0.5f, 0.3f * p * k, INK, 0xFF5A2A90);
            fume(m, cos(a + e * 3) * q * 0.6f, -0.5f + 3.0f * e * p * (0.4f + 0.6f * rnd(i, 5)), sin(a + e * 3) * q * 0.6f, 0.6f * p, t, i, k * up);
        }
        hexMark(m, 0, -0.9f + 3.8f * ease(e * 2), 0, 1.0f * p * ease(e * 2), 0, k);
    }

    /** The bull's last volley: a crown of violet muzzle fire high up and a shock along the ground. */
    private void volley(MagicMesh m, float t, float e, float p) {
        float out = ease(e * 2), k = 1 - smooth((e - 0.55f) / 0.45f);
        for (int i = 0, n = m.some(10, 6); i < n; i++) {
            float a = i * TAU / n, c = cos(a), s = sin(a), d = 1.6f * p + 1.8f * p * out;
            crystal(m, c * 1.2f * p, 3.0f, s * 1.2f * p, c * d * (1 - e * 0.5f), 0.9f, s * d * (1 - e * 0.5f), 0.3f * k, t * 0.3f + i, 0xFF2A0850, 0xFFC880FF, k);
            fume(m, c * d, 3.2f + e, s * d, 0.6f * p * out, t, i, k * 0.85f);
        }
        hexMark(m, 0, 5.2f + e, 0, 1.3f * p * ease(e * 3) * 0.7f, e, k);
        m.light(0, 3, 0, 2.2f * p, VIOLET, 1 - smooth(e * 2.5f));
        ripple(m, 0, -0.86f, 0, 0, 1, 0, 3.6f * p, e * 1.2f, LILAC); ripple(m, 0, -0.7f, 0, 0, 1, 0, 2.4f * p, e * 1.6f, SICK);
        shatter(m, 0, 2.8f, 0, 3.4f * p, e, 24, 9, VIOLET, SICK);
    }

    /** The outbreak: a great skull swells up over the curser's head, and a wall of rot and flies rolls out as far as the curse reaches. */
    private void outbreak(MagicMesh m, float t, float e, float p) {
        float up = ease(e * 3), k = 1 - smooth((e - 0.6f) / 0.4f), R = 8 * p;
        float wave = R * ease(e * 1.5f);
        PaintFigure.rest(); SKULL.draw(m, 0, 2.4f + 2.2f * up, 0, 0.3f * up * (1 + 0.15f * e), t * 0.12f, -0.15f, -99, 99, 0.1f, tone(k));
        for (int i = 0, n = m.some(26, 16); i < n; i++) { float a = i * TAU / n + 0.1f; fume(m, cos(a) * wave, 0.2f, sin(a) * wave, 0.8f + 0.9f * e, t, i, k); if (i % 2 == 0) fly(m, cos(a) * wave * 0.9f, 1.4f + 0.8f * sin(i), sin(a) * wave * 0.9f, 0.09f * k, PI / 2 - a, t * 3 + i, k); }
        ripple(m, 0, -0.85f, 0, 0, 1, 0, R * 1.05f, e * 1.4f, VIOLET); ripple(m, 0, -0.7f, 0, 0, 1, 0, R * 0.85f, e * 1.2f, SICK);
        for (int i = 0; i < 8; i++) { float a = i * TAU / 8; vein(m, cos(a), sin(a), cos(a + 0.2f) * wave, sin(a + 0.2f) * wave, -0.92f, 0.35f, i, 1, INK, VIOLET, k); }
        m.light(0, 3.5f, 0, 3, VIOLET, 1 - smooth(e * 3));
        for (int i = 0; i < 12; i++) { float a = i * TAU / 12, d = 1.6f + 1.6f * ease(e * 2); point3(m, cos(a) * 0.8f, 4.0f, sin(a) * 0.8f, cos(a) * d, -0.8f + 1.6f * sin(i * 2.0f), sin(a) * d, 0.18f * k, 0.02f, 0.4f, 1, 4, i, INK, i % 2 == 0 ? VIOLET : SICK, k); }
    }

    /** The sickness biting again: a small skull swells out of a blister over the foe and bursts. */
    private void sickTick(MagicMesh m, float t, float e, float p) {
        float grow = ease(e * 2.5f), k = 1 - smooth((e - 0.6f) / 0.4f);
        PaintFigure.rest(); SKULL.draw(m, 0, 1.7f + 0.9f * grow, 0, 0.15f * grow, -PI / 2 + t * 0.38f, 0, -99, 99, 0.1f, tone(k));
        for (int i = 0, n = m.some(5, 3); i < n; i++) { float a = i * 2.4f, f = clamp(e * 1.5f - i * 0.08f); FlowWet.dye(BOG, i % 2 == 0 ? VIOLET : 0xFF6AC028, LIME); FlowWet.glob(m, cos(a) * 0.65f, -0.2f + 1.0f * f, sin(a) * 0.65f, 0, 1, 0, 0.22f * sin(PI * f), 0.3f, t, i, 6, k); }
        ripple(m, 0, -0.85f, 0, 0, 1, 0, 1.8f, e, SICK); hoop(m, 0, 0.5f * e, 0, 0, 1, 0, 1.1f, 0.12f, 0.09f, t * 0.2f, 14, INK, VIOLET, k);
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + e; thorn(m, cos(a) * 1.3f, -0.9f, sin(a) * 1.3f, -cos(a) * 0.45f, 1.8f * grow * k, -sin(a) * 0.45f, 0.17f * k, INK, i % 2 == 0 ? VIOLET : 0xFF5AA828); }
    }

    /** The needle's prick: more needles drive in from every side, and the strength drips out of it in sinking arrows. */
    private void pricked(MagicMesh m, float t, float e, float p) {
        float in = ease(e * 3.4f), k = 1 - smooth((e - 0.65f) / 0.35f);
        for (int i = 0; i < 6; i++) {
            float a = i * TAU / 6 + 0.3f, up = i % 2 == 0 ? 0.55f : -0.1f, d = mix(3.8f, 1.5f, in) * p;
            PaintFigure.rest(); NEEDLE.draw(m, cos(a) * d, 0.2f + up * d * 0.6f, sin(a) * d, 0.055f * p, -a - PI / 2, up * 0.5f, -99, 99, 0.1f, tone(k));
        }
        m.light(0, 0.2f, 0, 1.6f * p, VIOLET, smooth(e * 6) * (1 - smooth((e - 0.2f) * 3)));
        for (int j = 0; j < 3; j++) {                                                                                // chevrons sliding down
            float f = frac(e * 1.8f + j / 3f), y = 1.5f - 2.4f * f, a = sin(PI * f) * k * smooth(e * 5);
            for (int i = 0; i < 4; i++) { float b = i * PI / 2 + 0.7f, c = cos(b) * 1.35f * p, s = sin(b) * 1.35f * p; for (int side = -1; side < 2; side += 2) thorn(m, c - sin(b) * side * 0.38f, y + 0.34f, s + cos(b) * side * 0.38f, sin(b) * side * 0.4f, -0.42f, -cos(b) * side * 0.4f, 0.09f * a, DEEP, LILAC); }
        }
        ripple(m, 0, 0.1f, 0, 0, 1, 0, 2.2f * p, e * 1.6f, VIOLET); shatter(m, 0, 0.2f, 0, 2.0f * p, e, 14, 3, VIOLET, PALE);
        blot(m, 0, -0.95f, 0, 1.3f * p * ease(e * 2), t, 3, INK, VIOLET, k);
    }

    /** Jinx: a black cat springs across the path, a looking glass breaks over the head and two dice tumble down showing one. */
    private void jinx(MagicMesh m, float t, float dur, float e, float p) {
        float k = 1 - smooth((e - 0.75f) / 0.25f), R = 2.5f * p;
        float f = clamp(t / (dur * 0.6f)), cz = mix(-R * 1.25f, R * 1.25f, f), cy = 0.15f + 1.9f * sin(PI * f), gone = smooth(f * 6) * (1 - smooth((f - 0.82f) / 0.18f));
        if (gone > 0.02f) {                                                                                           // the cat
            PaintFigure.rest(); float leap = sin(PI * f), pitch = -cos(PI * f) * 0.45f;
            PaintFigure.bend(1, 0.2f, 0, 0); PaintFigure.bend(2, -0.9f * leap, 0, 0); PaintFigure.bend(3, -0.9f * leap, 0, 0); PaintFigure.bend(4, 0.9f * leap, 0, 0); PaintFigure.bend(5, 0.9f * leap, 0, 0); PaintFigure.bend(6, 0.25f * sin(t * 0.6f), 0.3f * sin(t * 0.4f), 0); PaintFigure.bend(7, 0.2f, 0, 0);
            CAT.draw(m, 0, cy, cz, 0.082f * p, -0.55f, pitch, -99, 99, 0.1f, tone(gone));
            for (int i = -1; i < 2; i++) { for (int j = 0; j < 8; j++) { float g = Math.max(0, f - 0.28f * (1 - j / 7f)); m.point(0.2f * i, 0.8f + 0.3f * i + 1.9f * sin(PI * g), mix(-R * 1.25f, R * 1.25f, g) - 0.5f, 0.03f + 0.1f * j / 7f, alpha(i == 0 ? INK : VIOLET, gone * j / 7f)); } m.ribbon(STREAK, false, 1, -t * 0.08f); }
        }
        float brk = clamp((t - 9) / (dur - 9)), born = ease(t / 6), my = 2.55f;
        if (t < 10) {                                                                                                  // the glass, whole
            for (int s = -1; s < 2; s += 2) { box(m, 0, my + s * 0.85f * born, 0, 0.09f, 0, 0, 0, 0.09f, 0, 0, 0, 0.7f * born, BRONZE, BRASS, 1); box(m, 0, my, s * 0.66f * born, 0.09f, 0, 0, 0, 0.85f * born, 0, 0, 0, 0.09f, BRONZE, BRASS, 1); }
            box(m, 0, my, 0, 0.03f, 0, 0, 0, 0.78f * born, 0, 0, 0, 0.6f * born, 0xFF8AA8C8, 0xFFEAF6FF, 0.95f);
        } else {
            for (int i = 0, n = m.some(14, 8); i < n; i++) { float a = i * 2.4f, sp = (0.4f + 1.7f * rnd(i, 1)) * p * ease(brk * 2), y = my + sin(a) * 0.7f - 3.0f * brk * brk * (0.6f + 0.6f * rnd(i, 2)); if (y < -0.9f) y = -0.9f; m.shard(cos(a) * 0.25f + 0.4f * sin(i * 3.0f) * sp, y, sin(a) * 0.45f + cos(a) * sp, 0.3f * sin(brk * 9 + i), 0.55f * cos(brk * 7 + i), 0.3f * sin(i + brk * 5), 0.14f, i + brk * 8, alpha(i % 3 == 0 ? 0xFFC880FF : 0xFFE4F2FF, k)); }
        }
        if (t > 7 && t < 16) { float c = 1 - (t - 7) / 9; for (int i = 0; i < 5; i++) { float a = i * 1.26f + 0.3f; bolt(m, -0.1f, my, 0, -0.1f, my + sin(a) * 1.2f, cos(a) * 1.0f, 0.25f, 0.05f, i, c, VIOLET, PALE); } }
        for (int s = -1; s < 2; s += 2) {                                                                              // the dice
            float d = clamp((t - 3 - s) / (dur * 0.55f)), y = 3.3f - 3.9f * d * d, x = -0.3f, z = s * 1.55f * p;
            if (d >= 1) y = -0.6f + 0.25f * Math.abs(sin((t - dur * 0.6f) * 0.6f)) * (1 - e);
            if (d > 0) { PaintFigure.rest(); DIE.draw(m, x, y, z, 0.068f * p, -PI / 2 + (1 - d) * 7 * s, (1 - d) * 9, -99, 99, 0.1f, tone(k)); }
        }
        flat(m, SCRIPT, 0, -0.93f, 0, R * ease(t / 7), -t * 0.08f, alpha(INK, k)); flat(m, MARK, 0, -0.9f, 0, R * 0.62f * ease(t / 7), t * 0.05f, alpha(VIOLET, k));
        for (int i = 0, n = m.some(7, 5); i < n; i++) { float a = i * TAU / n + t * 0.08f, q = R * 0.82f; shown(m, EYE, cos(a) * q, -0.5f + 0.2f * sin(t * 0.3f + i), sin(a) * q, 0.24f * born * (1 - smooth((frac(t * 0.04f + i * 0.3f) - 0.9f) * 10)), 0, alpha(LIME, k)); }
    }

    /** A hex of the swarm strikes home: fangs snap shut, hooked flames of curse rise over the foe and the little hexes wheel up round it under the mark. */
    private void nip(MagicMesh m, float t, float e, float p) {
        float shut = ease(e * 4), k = 1 - smooth((e - 0.6f) / 0.4f), R = mix(3.0f, 1.0f, shut) * p, up = ease(e * 2.5f);
        for (int i = 0, n = m.some(6, 5); i < n; i++) { float a = i * TAU / n + 0.3f; thorn(m, 0, 0.2f + sin(a) * R, cos(a) * R, 0, -sin(a) * 1.5f * p * k, -cos(a) * 1.5f * p * k, 0.32f * p * k, INK, i % 2 == 0 ? BONE : VIOLET); }
        for (int i = 0, n = m.some(7, 5); i < n; i++) { float a = i * TAU / n + 0.2f, q = 1.55f * p, h = (2.0f + 0.9f * rnd(i, 1)) * p * up * k; thorn(m, cos(a) * q, -0.9f, sin(a) * q, -cos(a) * 0.5f * p, h, -sin(a) * 0.5f * p, 0.24f * p * k, INK, i % 2 == 0 ? VIOLET : 0xFF5AA828); }
        for (int i = 0, n = m.some(4, 2); i < n; i++) { float a = i * TAU / n + e * 7, q = (1.9f - 0.6f * e) * p; imp(m, cos(a) * q, (-0.2f + 2.2f * e) * p + 0.25f * sin(a * 2), sin(a) * q, 0.075f * p, -a, 0.2f, t * 3 + i, k); }
        hexMark(m, 0, 2.3f * p, 0, 1.0f * p * ease((e - 0.1f) * 4), 0, k);
        m.light(0, 0.2f, 0, 1.8f * p, SICK, smooth((e - 0.1f) * 8) * (1 - smooth(e * 2)));
        fume(m, 0, 0.2f, 0, 1.0f * p * ease(e * 2), t, 2, k * smooth(e * 6) * 0.8f);
        shatter(m, 0, 0.2f, 0, 2.4f * p, clamp((e - 0.15f) * 1.2f), 14, 7, SICK, VIOLET); ripple(m, 0, -0.85f, 0, 0, 1, 0, 2.2f * p, e * 1.5f, LILAC);
    }
}
