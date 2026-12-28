package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Soul Corpse Magic, one drawing for each spell: the puppeteer's wood and thread, blocky dead out of the grave, coffins, skulls and souls. The approved threads and graves are SoulCorpseFlow's. */
final class SoulCorpseSpells extends MagicArt {
    private static final String[] PAGES = {"attribute_bolt", "attribute_cut", "attribute_field", "attribute_domain", "attribute_guard", "corpse_reanimate", "corpse_marionette", "corpse_swap", "corpse_legion",
            "corpse_jimmy", "corpse_david", "corpse_alfredo", "corpse_carl", "corpse_michael_caesal", "true_soul_corpse", "grasping_dead", "corpse_bone_rattle", "corpse_puppet_strings", "corpse_death_rattle", "corpse_revenant_rush", "soul_abductor"};
    private static final int BOLT_ = 0, CUT = 1, FIELD = 2, DOMAIN = 3, GUARD = 4, REANIMATE = 5, MARIONETTE = 6, SWAP = 7, LEGION = 8, JIMMY = 9, DAVID = 10, ALFREDO = 11, CARL = 12, MICHAEL = 13,
            PACT = 14, GRASP = 15, RATTLE = 16, STRINGS = 17, SCREAM = 18, RUSH = 19, ABDUCT = 20;
    private static final int EARTH = 0xFF1E1A26, SLATE = 0xFF6C7899, VIOLET = 0xFF9A7BE0, THREAD = 0xFFE4DBFF, SHADE = 0xFF7E7F9C, BONE = 0xFFF6F1E2, WHITE = 0xFFFFFFFF, WOOD = 0xFF4A3140, GRAIN = 0xFFA07C86,
            DIRT = 0xFF2A1E1E, CLOD = 0xFF6E5448, IRON = 0xFF262838, STEEL = 0xFF8A90AC, GOLD = 0xFFF0BC34, DEEP = 0xFF2A1650;
    private static final int KIT = NAMES.length - 1;
    private static final PaintFigure COFFIN = new PaintFigure("soul_corpse_coffin", KIT), ARM = new PaintFigure("soul_corpse_arm", KIT), SKULL = new PaintFigure("soul_corpse_skull", KIT),
            BONE_ = new PaintFigure("soul_corpse_bone", KIT), GRAVE = new PaintFigure("soul_corpse_grave", KIT), ROOD = new PaintFigure("soul_corpse_rood", KIT), CRYPT = new PaintFigure("soul_corpse_crypt", KIT),
            SPIKE = new PaintFigure("soul_corpse_spike", KIT), BOOK = new PaintFigure("soul_corpse_book", KIT), REVENANT = new PaintFigure("soul_corpse_revenant", KIT), SOUL = new PaintFigure("soul_corpse_soul", KIT);
    private static final SoulCorpseFlow FLOW = new SoulCorpseFlow();
    /** The five numbers of Rades's undead as 3 x 5 blocks, top row first. */
    private static final int[] DIGIT = {0b111_101_101_101_111, 0b010_110_010_010_111, 0b111_001_111_100_111, 0b111_001_111_001_111, 0b101_101_111_001_001};

    @Override String[] pages() { return PAGES; }

    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        if (spell == BOLT_) bolt(m, t, dur, len, p);
        else if (spell == CUT) cut(m, t, dur, len, p);
        else if (spell == SWAP) swap(m, t, dur, len, p);
        else if (spell == RATTLE) rattle(m, t, dur, len, p);
        else if (spell == STRINGS) lash(m, t, dur, len, p);
        else if (spell == RUSH) rush(m, t, dur, len, p);
        else return false;
        return true;
    }

    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        if (spell == FIELD) FLOW.zone(m, t, dur, r);
        else if (spell == GUARD) plate(m, t, dur, r);
        else if (spell == REANIMATE) raise(m, t, dur, r);
        else if (spell == MARIONETTE) marionette(m, t, dur, r);
        else if (spell == LEGION) legion(m, t, dur, r);
        else if (spell == JIMMY) jimmy(m, t, dur);
        else if (spell == DAVID) david(m, t, dur);
        else if (spell == ALFREDO) alfredo(m, t, dur);
        else if (spell == CARL) carl(m, t, dur);
        else if (spell == MICHAEL) michael(m, t, dur);
        else if (spell == PACT) pact(m, t, dur, r);
        else if (spell == DOMAIN) necropolis(m, t, dur, r);
        else if (spell == GRASP) grasp(m, t, dur, r);
        else if (spell == SCREAM) scream(m, t, dur, r);
        else if (spell == SWAP) swap(m, t, dur, 0, r);
        else if (spell == ABDUCT) abductor(m, t, dur, r);
        else return false;
        return true;
    }

    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        if (spell == REANIMATE) rite(m, t, dur, p);     // the caster's circle: its origin is at the feet
        else return false;
        return true;
    }

    // ------------------------------------------------------------------ shared pieces
    private static float face(float x, float z) { return (float) Math.atan2(x, z); }
    private static float out(float t, float dur, float ticks) { return 1 - smooth((t - dur + ticks) / ticks); }

    /** One taut string: a violet sleeve so that it shows before the sky, then the pale thread. */
    private static void string(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float half, float hum, float t, float left) {
        if (left < 0.04f) return;
        for (int o = 0; o < 2; o++) { for (int i = 0; i <= 8; i++) { float f = i / 8f, w = hum * sin(PI * f) * sin(t * 1.9f + f * 9); m.point(x0 + (x1 - x0) * f, y0 + (y1 - y0) * f + w, z0 + (z1 - z0) * f + 0.6f * w, half * (o == 0 ? 2.6f : 1), alpha(o == 0 ? VIOLET : THREAD, left * (o == 0 ? 0.6f : 1))); } m.ribbon(o == 0 ? SOFT : RIBBON, false, 0, 0.5f); }
    }

    /** The wooden cross that works a puppet: two bars, one over the other; {@code turn} round y, {@code tip} of the long bar. */
    private static void cross(MagicMesh m, float x, float y, float z, float turn, float tip, float s, float left) {
        if (s < 0.03f || left < 0.04f) return;
        float c = cos(turn), d = sin(turn), e = sin(tip);
        box(m, x, y, z, c * s, e * s, d * s, 0, 0.09f * s, 0, -d * 0.11f * s, 0, c * 0.11f * s, WOOD, GRAIN, left);
        box(m, x + c * 0.25f * s, y + 0.17f * s + e * 0.25f * s, z + d * 0.25f * s, -d * 0.75f * s, 0, c * 0.75f * s, 0, 0.08f * s, 0, c * 0.11f * s, 0, d * 0.11f * s, WOOD, GRAIN, left);
    }

    /** A crack in the ground and clods thrown out of it. */
    private static void dig(MagicMesh m, float x, float y, float z, float r, float t, float from, int salt, float left) {
        float u = t - from; if (u < 0 || left < 0.04f) return;
        m.sign(CRACK, false, x, y + 0.03f, z, 0, 1, 0, r * ease(u / 4), salt * 1.7f, alpha(0xFF100A16, left));
        float e = u / 14; if (e >= 1) return;
        for (int i = 0, n = m.some(6, 3); i < n; i++) { float a = i * 1.05f + salt, v = r * (0.5f + 0.7f * rnd(i, salt)), h = (1.6f + 1.4f * rnd(i, salt + 3)) * r * e - 2.4f * r * e * e; stone(m, x + cos(a) * v * e * 1.3f, y + Math.max(0.05f, h), z + sin(a) * v * e * 1.3f, r * (0.11f + 0.07f * rnd(i, salt + 5)) * (1 - e * e), a + u * 0.4f, u * 0.3f + i, DIRT, CLOD); }
    }

    /** Low grave mist. */
    private static void mist(MagicMesh m, float x, float y, float z, float r, float s, float t, int many, float left) {
        for (int i = 0, n = m.some(many, many / 3); i < n; i++) { float a = i * 2.4f + t * 0.012f, q = r * (0.25f + 0.8f * rnd(i, 1)); m.sprite(CLOUD, false, x + cos(a) * q, y + 0.2f * s, z + sin(a) * q, s * (0.7f + 0.5f * rnd(i, 2)), a, alpha(i % 3 == 0 ? VIOLET : 0xFF3A3458, 0.42f * left)); }
    }

    /** A tongue of soul fire. */
    private static void wisp(MagicMesh m, float x, float y, float z, float s, float t, int i, float left) {
        if (s < 0.03f || left < 0.04f) return;
        m.sprite(LICK, false, x, y + 0.15f * s, z, s * 1.25f, 0.2f * sin(t * 0.3f + i), alpha(DEEP, 0.75f * left)); m.sprite(LICK, false, x, y + 0.08f * s, z, s * 0.9f, 0.25f * sin(t * 0.3f + i), alpha(VIOLET, left)); m.sprite(LICK, true, x, y, z, s * 0.5f, 0, alpha(THREAD, left));
    }

    /** The number of one of Rades's undead, in blocks, turned to whoever looks, with a soul fire ring behind it. */
    private static void number(MagicMesh m, int d, float y, float s, float t, float dur, int dark, int light) {
        float in = ease((t - 4) / 7), left = out(t, dur, 7); if (in <= 0 || left <= 0) return;
        float a = face(m.eye(0), m.eye(2)), rx = cos(a), rz = -sin(a), fx = sin(a), fz = cos(a); y += 0.6f * (in - 1) + 0.05f * sin(t * 0.2f); s *= (1.5f - 0.5f * in) * left;
        for (int i = 0; i < 9; i++) { float b = i * TAU / 9 + t * 0.07f; wisp(m, rx * cos(b) * s * 3.4f - fx * 0.2f, y + sin(b) * s * 3.4f, rz * cos(b) * s * 3.4f - fz * 0.2f, s * 1.1f, t, i, 0.8f * in * left); }
        for (int r = 0; r < 5; r++) for (int c = 0; c < 3; c++) {
            if ((DIGIT[d] >> (14 - r * 3 - c) & 1) == 0) continue;
            float u = (c - 1) * s, v = y + (2 - r) * s;
            box(m, rx * u, v, rz * u, rx * s * 0.5f, 0, rz * s * 0.5f, 0, s * 0.5f, 0, fx * s * 0.32f, 0, fz * s * 0.32f, dark, light, in * left);
        }
    }

    // ------------------------------------------------------------------ Marionette Thread: the approved nail on its threads; two crosses over the shoulders pay them out
    private void bolt(MagicMesh m, float t, float dur, float L, float p) {
        FLOW.cast(m, t, dur, L, 1.6f * p, 0);
        float left = out(t, dur, 4), go = clamp(t / (0.5f * dur)), x = L * go * (0.6f + 0.4f * go); if (left <= 0) return;
        for (int s = -1; s < 2; s += 2) {
            float z = 1.55f * s * p, y = 0.75f * p, g = ease(t / 3);
            cross(m, 0.6f, y, z, PI / 2 + 0.35f * s, 0.3f * s * sin(t * 0.5f), 0.85f * p * g, left);
            for (int k = -1; k < 2; k += 2) string(m, 0.6f, y - 0.05f, z + 0.5f * k * p * g, Math.max(1, x - 0.6f), 0.12f * k, 0.2f * s, 0.055f * p, 0.14f * (1 - go), t + s + k, g * left);
        }
        m.wave(1.3f, 0, 0, 1, 0, 0, 2.0f * p, t / 8, VIOLET);
    }

    // ------------------------------------------------------------------ Puppet Strings (the old page): a row of puppet crosses runs down the line, a curtain of strings, all yanked back
    private void cut(MagicMesh m, float t, float dur, float L, float p) {
        if (L < 3) return;     // the little circle at the caster shares the beam's shape
        float left = out(t, dur, 4), yank = smooth((t - 7) / 5); if (left <= 0) return;
        for (int k = 0; k < 4; k++) {
            float born = k * 1.3f, g = ease((t - born) / 4); if (g <= 0) continue;
            float x = L * (0.2f + 0.265f * k) - yank * L * 0.11f, y = 2.5f * p - 0.1f * k + (1 - g) * 1.2f + 0.45f * yank, tip = 0.45f * yank * (k % 2 == 0 ? 1 : -1);
            cross(m, x, y, 0, PI / 2 + 0.12f * sin(t * 0.8f + k), tip, 1.55f * p * g, left);
            for (int i = 0; i < 4; i++) {
                float z = (i < 2 ? -1.45f + 0.75f * i : 0.7f + 0.75f * (i - 2)) * p * g, lag = yank * (1 - yank) * 3.2f, bx = x + 0.35f * (i % 2) + lag, by = -1.45f + 0.5f * yank;
                string(m, x, y + tip * z * 0.4f, z, bx, by, z * 0.55f, 0.022f * p, 0.09f * (1 - yank), t + i + k, g * left);
                point3(m, bx, by + 0.34f * p, z * 0.55f, -0.34f * p, -0.34f * p, 0, 0.085f * p, 0.085f * p, 0.3f, 1, 4, 0, SHADE, BONE, g * left);
                point3(m, bx - 0.34f * p, by, z * 0.55f, -0.12f * p, 0.3f * p, 0, 0.06f * p, 0.06f * p, 0.3f, 1, 4, 0, SHADE, BONE, g * left);
            }
        }
        if (t < 8) { m.wave(1.1f, 0, 0, 1, 0, 0, 1.8f * p, t / 8, VIOLET); }
        sparks(m, 0.8f, 0.2f, 0, 1.6f, t / 9, 14, 3, THREAD, VIOLET);
    }

    // ------------------------------------------------------------------ the page strings: two dead hands lash hooked strings from both sides, bite, and reel in
    private void lash(MagicMesh m, float t, float dur, float L, float p) {
        if (L < 3) return;     // the little circle at the caster shares the beam's shape
        float left = out(t, dur, 4); if (left <= 0) return;
        float go = ease(t / 6), back = smooth((t - 9) / 8), reach = 1 + (L - 1) * go * (1 - 0.65f * back);
        for (int s = -1; s < 2; s += 2) { PaintFigure.rest(); PaintFigure.bend(1, -0.3f - 0.5f * back, 0, 0); PaintFigure.bend(2, 0.3f + 0.9f * back, 0, 0); ARM.draw(m, 0.9f, -0.95f, 2.2f * s * p, 0.09f * p * ease(t / 3) * left, PI / 2 - 0.35f * s, 0.55f + 0.25f * back, -99, 99, 0.1f, WHITE); }
        for (int i = 0; i < 6; i++) {
            int s = i < 3 ? -1 : 1, j = i % 3;
            float sz = s * (1.6f + 0.45f * j) * p, sy = -0.55f + 0.55f * j, ex = reach - 0.7f * j * go, ey = -0.55f + 0.55f * j, ez = s * (0.18f + 0.3f * j) * p, whip = (1 - go) * 1.4f + 0.05f;
            for (int o = 0; o < 2; o++) {
                for (int k = 0; k <= 14; k++) { float f = k / 14f, w = whip * sin(f * 7 - t * 1.4f + i) * sin(PI * f), bow = sin(PI * f) * s * 0.55f * p * (1 - 0.7f * back); m.point(mix(2.2f * p, ex, f), mix(sy + 0.45f, ey, f) + w * 0.6f, mix(sz, ez, f) + bow + w * 0.4f * s, (o == 0 ? 0.36f : 0.09f) * p, alpha(o == 0 ? DEEP : THREAD, left)); }
                m.ribbon(o == 0 ? SOFT : RIBBON, false, 0, 0.5f);
            }
            float h = 0.95f * p;
            point3(m, ex, ey, ez, h, 0, 0, 0.16f * h, 0.12f * h, 0.3f, 1, 4, 0.7f, SHADE, BONE, left);
            point3(m, ex + h * 0.9f, ey, ez, -h * 0.15f, -h * 0.6f, -s * h * 0.25f, 0.13f * h, 0.13f * h, 0.3f, 1, 4, 0, SHADE, BONE, left);
            point3(m, ex + h * 0.75f, ey - h * 0.58f, ez - s * h * 0.25f, -h * 0.55f, h * 0.2f, 0, 0.11f * h, 0.11f * h, 0.3f, 1, 4, 0, SHADE, BONE, left);
        }
        if (t > 5) { float e = (t - 5) / 10; m.light(L * (1 - 0.3f * back), 0, 0, 1.3f * p, VIOLET, clamp(1 - e * 1.6f)); ripple(m, L, 0, 0, 1, 0, 0, 1.7f * p, e, VIOLET); splinters(m, L, 0, 0, 1.6f * p, e, 12, 5); }
    }

    private static void splinters(MagicMesh m, float x, float y, float z, float reach, float e, int many, int salt) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, n = m.some(many, many / 3); i < n; i++) { float d = reach * (0.4f + 0.8f * rnd(i, salt)) * ease(e), a = i + e * 9, h = 0.14f * reach * (0.6f + rnd(i, salt + 2)); point3(m, x + way(i, n, 0) * d, y + way(i, n, 1) * d - 0.8f * reach * e * e, z + way(i, n, 2) * d, cos(a) * h, sin(a) * h, sin(a * 0.7f) * h, 0.03f * reach, 0.02f * reach, 0.4f, 1, 3, a, SHADE, BONE, 1 - e * e); }
    }

    // ------------------------------------------------------------------ Corpse Swap: a coffin claps shut over the double left behind, pale after-images slide back to where you went
    private void swap(MagicMesh m, float t, float dur, float L, float p) {
        float left = out(t, dur, 5); if (left <= 0) return;
        float up = ease(t / 4), shut = smooth((t - 4) / 4), sink = smooth((t - 12) / 8), size = (L > 2 ? 0.063f : 0.082f) * p, floor = L > 2 ? -1 : 0;     // as a zone it stands on the ground
        PaintFigure.rest(); PaintFigure.bend(1, 1.45f * (1 - shut), 0, 0);
        COFFIN.draw(m, 0, floor - 2.4f * (1 - up) - 2.4f * sink, 0, size, PI / 2, 0, floor, 99, 0.1f, WHITE);
        dig(m, 0, floor, 0, 1.3f * p, t, 0, 4, left);
        for (int k = 0; k < 3 && L > 2; k++) {
            float g = clamp((t - 1 - 2.2f * k) / 8), x = mix(0.8f, L - 1.6f, ease(g)), fade = left * (1 - smooth(g * 1.6f - 0.6f)); if (g <= 0 || fade < 0.04f) continue;
            FlowSoft.ghost(m, x, -1, 0, 0.14f, 0.38f, 0.22f, 1, 0, VIOLET, THREAD, 0.85f * fade, -1.3f, -0.6f, 0);
            FlowSoft.ghost(m, x, -0.24f, 0, 0.16f, 0.36f, 0.34f, 1, 0, VIOLET, THREAD, 0.9f * fade, -1, 0, 0);
            FlowSoft.ghost(m, x, 0.48f, 0, 0.27f, 0.27f, 0.27f, 1, 0, VIOLET, WHITE, 0.95f * fade, -1, 0, 0);
        }
        for (int s = -1; s < 2; s += 2) {                                   // the two halves of the swap: arrows that chase each other round the spot
            float turn = t * 0.42f + (s > 0 ? PI : 0), r = 1.55f * p, y = floor + 0.85f + 0.55f * s, g = ease(t / 6);
            for (int o = 0; o < 2; o++) { for (int i = 0; i <= 14; i++) { float f = i / 14f, a = turn + f * 2.4f * g; m.point(cos(a) * r, y, sin(a) * r, (o == 0 ? 0.22f : 0.09f) * p * (0.25f + 0.75f * f), alpha(o == 0 ? DEEP : THREAD, left * (o == 0 ? 0.8f : 1))); } m.ribbon(o == 0 ? SOFT : RIBBON, false, 0, 0.5f); }
            float a = turn + 2.4f * g; point3(m, cos(a) * r, y, sin(a) * r, -sin(a) * 0.6f * p, 0, cos(a) * 0.6f * p, 0.26f * p, 0.26f * p, 0.05f, 0.4f, 4, 0, VIOLET, THREAD, left);
        }
    }

    // ------------------------------------------------------------------ Bone Rattle: a thigh bone whirls flat through the air, knuckle bones clatter after it (sent three times in a fan)
    private void rattle(MagicMesh m, float t, float dur, float L, float p) {
        if (L < 3) return;     // the little circle at the caster shares the beam's shape
        float left = out(t, dur, 3); if (left <= 0) return;
        float x = Math.min(L, 1.4f + 1.55f * t);
        PaintFigure.rest(); PaintFigure.bend(0, 0.18f * sin(t * 2.3f), 0, 0.3f * sin(t * 1.7f));
        BONE_.draw(m, x, 0.05f * sin(t * 2.9f), 0, 0.2f * p, PI / 2 + t * 1.05f, 0, -99, 99, 0.1f, WHITE);
        m.halo(x, 0, 0, 1.0f * p, 2.6f * p, alpha(VIOLET, 0.6f * left));
        float open = ease(t / 3);
        for (int k = 0; k < 2; k++) {                                      // two smaller bones wheel round the big one, wide enough to show past the thrower
            float an = t * 0.55f + k * PI, q = 1.7f * p * open, bx = Math.max(1.4f, x - 0.8f);
            PaintFigure.rest(); BONE_.draw(m, bx, sin(an) * q * 0.75f, cos(an) * q, 0.1f * p, t * 1.3f + k, 0, -99, 99, 0.1f, WHITE);
            for (int o = 0; o < 2; o++) { for (int i = 0; i <= 12; i++) { float f = i / 12f, b = an - (1 - f) * 2.6f; m.point(Math.max(1.0f, bx - 2.6f * (1 - f)), sin(b) * q * 0.75f, cos(b) * q, (o == 0 ? 0.36f : 0.12f) * p * f, alpha(o == 0 ? DEEP : THREAD, left * f)); } m.ribbon(o == 0 ? SOFT : RIBBON, false, 0, 0.5f); }
        }
        float e = t / 9; if (e < 1) { for (int i = 0; i < 8; i++) { float b = i * TAU / 8 + t * 0.4f, q = (0.7f + 1.2f * ease(e)) * p, c = cos(b), s = sin(b), l = 0.42f * p * (1 - e * e); point3(m, 1.2f + 1.5f * e, c * q, s * q, 0, -s * l, c * l, 0.11f * p * (1 - e), 0.11f * p * (1 - e), 0.5f, 1, 4, b, SHADE, BONE, 1); point3(m, 1.2f + 1.5f * e, c * q, s * q, 0, s * l, -c * l, 0.11f * p * (1 - e), 0.11f * p * (1 - e), 0.5f, 1, 4, b, SHADE, BONE, 1); } m.wave(1.3f, 0, 0, 1, 0, 0, 2.1f * p, e, BONE); }
        for (int o = 0; o < 2; o++) { for (int i = 0; i <= 10; i++) { float f = i / 10f; m.point(x - 4.5f * p * (1 - f), 0.12f * sin(f * 14 - t * 2) * (1 - f), 0, (o == 0 ? 0.75f : 0.28f) * p * f, alpha(o == 0 ? DEEP : VIOLET, left * f * 0.9f)); } m.ribbon(o == 0 ? SOFT : LICK, false, 1, -t * 0.08f); }
        for (int i = 0, n = m.some(7, 4); i < n; i++) { float b = i * 2.4f + t * 0.9f, bx = x - (0.5f + 0.45f * i) * p, q = (0.32f + 0.2f * sin(t * 2.6f + i * 2)) * p; if (bx < 0.8f) continue; point3(m, bx, cos(b) * q, sin(b) * q, 0.26f * p * cos(b * 2), 0.26f * p * sin(b * 2), 0.12f * p, 0.085f * p, 0.085f * p, 0.5f, 1, 4, b, SHADE, BONE, left * (1 - i / 9f)); }
        float ring = frac(t / 4); ripple(m, Math.max(1.2f, x - 1.6f * ring), 0, 0, 1, 0, 0, 1.0f * p, ring, THREAD);
        sparks(m, 0.9f, 0, 0, 1.4f * p, t / 8, 10, 8, BONE, VIOLET);
    }

    // ------------------------------------------------------------------ Revenant Rush: your wrapped double tears down the path, claws raking both sides
    private void rush(MagicMesh m, float t, float dur, float L, float p) {
        if (L < 3) return;     // the little circle at the caster shares the beam's shape
        float left = out(t, dur, 3); if (left <= 0) return;
        float go = ease(t / (0.8f * dur)), x = mix(0.6f, L - 2.0f, go);
        for (int k = 2; k >= 0; k--) {
            float bx = x - 2.1f * k * p; if (bx < 0 || k > 0 && t < 2 * k) continue;
            PaintFigure.rest(); PaintFigure.bend(1, 0.25f, 0.2f * sin(t * 1.3f), 0); PaintFigure.bend(2, -0.35f, 0, 0);
            PaintFigure.bend(3, -1.25f - 0.6f * sin(t * 1.2f - k), 0, -0.35f); PaintFigure.bend(4, -1.25f + 0.6f * sin(t * 1.2f - k), 0, 0.35f);
            PaintFigure.bend(5, 0.7f * sin(t * 1.4f - k), 0, 0); PaintFigure.bend(6, -0.7f * sin(t * 1.4f - k), 0, 0); PaintFigure.bend(7, 1.2f + 0.2f * sin(t), 0, 0);
            REVENANT.draw(m, bx, -1 + 0.12f * Math.abs(sin(t * 1.4f - k)), 0, 0.085f * p * (1 - 0.12f * k) * left, PI / 2, 0, -1, 99, 0.1f, k == 0 ? WHITE : k == 1 ? 0xFF8A74D0 : 0xFF4A3880);
        }
        for (int c = 0; c < 3; c++) {
            float born = 1 + 2.4f * c, e = (t - born) / 5, cx = mix(2, L - 0.5f, c / 2.4f); if (e <= 0 || e >= 1.3f) continue;
            float g = ease(e * 1.6f), fade = 1 - smooth((e - 0.6f) / 0.7f); int s = c % 2 == 0 ? 1 : -1;
            for (int k = -1; k < 2; k++) for (int o = 0; o < 2; o++) {      // three claw marks
                for (int i = 0; i <= 8; i++) { float f = i / 8f * g, w = sin(PI * (i / 8f)); m.point(cx + 0.55f * k + 0.9f * sin(PI * f), mix(1.5f, -0.9f, f) + 0.25f * k, s * mix(-2.6f, 2.6f, f) * p, (o == 0 ? 0.34f : 0.12f) * w * p, alpha(o == 0 ? DEEP : THREAD, fade * (o == 0 ? 0.85f : 1))); }
                m.ribbon(o == 0 ? SOFT : RIBBON, false, 0, 0.5f);
            }
        }
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float f = i / (float) n, u = clamp((t - f * 8) / 7); if (u <= 0 || u >= 1) continue; m.sprite(CLOUD, false, mix(0, L - 2, f), -0.7f + 0.5f * u, (i % 2 == 0 ? 0.45f : -0.45f), (0.55f + 0.5f * u) * p, i, alpha(i % 3 == 0 ? VIOLET : 0xFF2E2448, 0.7f * (1 - u))); }
        m.wave(0.4f, -0.2f, 0, 1, 0, 0, 1.7f * p, t / 7, VIOLET);
    }

    // ------------------------------------------------------------------ Corpse Plate: ribs grow out of the ground round you and four coffin lids lock on as shields
    private void plate(MagicMesh m, float t, float dur, float r) {
        float left = out(t, dur, 5), s = r / 1.6f, close = smooth((t - 5) / 7); if (left <= 0) return;
        for (int i = 0, n = 12; i < n; i++) {
            float a = i * TAU / n + 0.26f, g = ease((t - 0.4f * (i % 3)) / 8); if (g <= 0) continue;
            for (int k = 0; k < 7; k++) { float f = k / 6f * g, q = s * (0.62f + 0.55f * sin(PI * (0.12f + 0.75f * f)) - 0.2f * f * close); X[k] = cos(a + f * 0.35f) * q; Y[k] = 1.35f * f * s; Z[k] = sin(a + f * 0.35f) * q; W[k] = s * 0.07f * (1 - 0.8f * f) * left; }
            stem(m, 7, 4, SHADE, BONE, 0, 0, 0);
        }
        hoop(m, 0, 0.12f, 0, 0, 1, 0, 1.0f * s * ease(t / 6), 0.07f * s, 0.09f * s, t * 0.1f, 24, SHADE, BONE, left);
        for (int i = 0; i < 4; i++) {
            float g = ease((t - 2 - i) / 6), a = i * PI / 2 + 0.6f + (1 - close) * 2.2f, q = s * (1.75f - 0.6f * close) - 4.4f * 0.033f * s; if (g <= 0) continue;
            PaintFigure.rest(); PaintFigure.bend(1, 0, a, 0);
            COFFIN.part(m, 1, sin(a) * q, 0.08f + (g - 1) * 0.9f + 0.1f * sin(t * 0.4f + i), cos(a) * q, 0.033f * s * g * left);
        }
        float e = (t - 12) / 10;
        m.wave(0, 0.75f, 0, 0, 1, 0, 2.0f * s, e, VIOLET);
        for (int i = 0; i < 8; i++) { float a = i * TAU / 8 - t * 0.1f; wisp(m, cos(a) * 1.35f * s, 0.25f + 1.0f * frac(t / 14 + i * 0.37f), sin(a) * 1.35f * s, 0.2f * s, t, i, left * ease(t / 3)); }
    }

    // ------------------------------------------------------------------ Reanimation, the caster: a grave lantern rises over you and pours soul fire into the cracked earth
    private void rite(MagicMesh m, float t, float dur, float r) {
        float e = clamp(t / dur), in = ease(e * 3), left = 1 - smooth((e - 0.75f) / 0.25f); if (left <= 0) return;
        float y = 1.6f + 1.0f * in, a = face(m.eye(0), m.eye(2)) + 0.5f * sin(t * 0.2f), c = cos(a) * 0.5f, s = sin(a) * 0.5f, h = 0.6f * (0.4f + 0.6f * in) * left;
        m.halo(0, y, 0, 0.8f, 2.6f * in, alpha(VIOLET, 0.75f * left));
        for (int k = -1; k < 2; k += 2) {
            box(m, 0, y + k * h, 0, c * 1.25f, 0, -s * 1.25f, 0, 0.11f, 0, s * 1.25f, 0, c * 1.25f, IRON, STEEL, left);
            for (int l = -1; l < 2; l += 2) box(m, c * k + s * l, y, -s * k + c * l, 0.07f, 0, 0, 0, h, 0, 0, 0, 0.07f, IRON, STEEL, left);
        }
        box(m, 0, y + h + 0.2f, 0, c * 0.7f, 0, -s * 0.7f, 0, 0.12f, 0, s * 0.7f, 0, c * 0.7f, IRON, STEEL, left);
        for (int i = 0; i < 3; i++) link(m, 0, y + h + 0.45f + 0.24f * i, 0, 0, 1, 0, i % 2 == 0, 1.3f, IRON, STEEL, WHITE, 0, left);
        wisp(m, 0, y - 0.15f, 0, 0.55f * (0.9f + 0.15f * sin(t * 1.3f)) * in, t, 1, left);
        for (int i = 0; i < 6; i++) {
            float b = i * TAU / 6 + e * 2, x = cos(b), z = sin(b), g = clamp(e * 2.6f - 0.1f * i);
            for (int o = 0; o < 2; o++) { for (int k = 0; k <= 12; k++) { float f = k / 12f * g, q = 0.45f + 1.75f * f + 0.6f * sin(PI * f); m.point(cos(b + f * 1.6f) * q, mix(y - h, -0.95f, f * f), sin(b + f * 1.6f) * q, (o == 0 ? 0.2f : 0.07f) * (1 - 0.5f * f), alpha(o == 0 ? DEEP : VIOLET, left * (o == 0 ? 0.8f : 1))); } m.ribbon(o == 0 ? SOFT : LICK, false, 1, -t * 0.09f); }
            if (g >= 1) { float q = 2.2f, bx = cos(b + 1.6f) * q, bz = sin(b + 1.6f) * q; wisp(m, bx, -0.75f, bz, 0.7f * in, t, i, left); m.sign(CRACK, false, bx, -0.96f, bz, 0, 1, 0, 1.0f, i, alpha(0xFF100A16, left)); }
        }
        m.wave(0, -0.9f, 0, 0, 1, 0, 3.0f, (e - 0.35f) / 0.5f, VIOLET);
    }

    // ------------------------------------------------------------------ Reanimation, at each body: a headstone, a fist of the dead punches up, its soul dives back into it
    private void raise(MagicMesh m, float t, float dur, float p) {
        float left = out(t, dur, 7), s = Math.min(2.0f, p * 1.4f); if (left <= 0) return;
        float a = face(m.eye(0), m.eye(2)), bx = -sin(a), bz = -cos(a), rx = cos(a), rz = -sin(a);
        dig(m, 0, 0, 0, 1.5f * s, t, 2, 9, left);
        mist(m, 0, 0, 0, 1.4f * s, 0.8f * s, t, 9, ease(t / 4) * left);
        PaintFigure.rest();
        GRAVE.draw(m, (bx * 0.8f + rx * 1.1f) * s, -1.8f * (1 - ease(t / 6)) - 1.9f * (1 - left), (bz * 0.8f + rz * 1.1f) * s, 0.13f * s, a, -0.1f, 0, 99, 0.1f, WHITE);
        for (int i = 0; i < 2; i++) {
            float g = ease((t - 3 - 3 * i) / 6); if (g <= 0) continue;
            float side = i == 0 ? -0.95f : 1.0f, sz = (i == 0 ? 0.085f : 0.07f) * s;
            PaintFigure.rest(); PaintFigure.bend(0, 0, 0, side * 0.35f); PaintFigure.bend(2, 0.9f * smooth((t - 14 - 2 * i) / 6), 0, 0);
            ARM.draw(m, rx * side * s, -29 * sz * (1 - g) - 29 * sz * (1 - left), rz * side * s, sz, a, 0, 0, 99, 0.12f, WHITE);
        }
        float e = clamp((t - 6) / 18), q = 1.5f * s * (1 - e), an = e * 7, y = mix(4.6f * s, 0.6f, smooth(e));
        if (e > 0 && e < 1) { PaintFigure.rest(); PaintFigure.bend(1, -0.5f, 0, 0); SOUL.draw(m, cos(an) * q, y, sin(an) * q, 0.085f * s * (1 - 0.6f * e * e), face(-cos(an) * e + sin(an), -sin(an) * e - cos(an)), 0.3f + e, -99, 99, 0.1f, WHITE); m.halo(cos(an) * q, y, sin(an) * q, 0.6f, 1.4f * s, alpha(VIOLET, 0.6f)); }
        float column = span(t, 21, 25, dur - 9, dur - 1); if (column > 0.02f) for (int o = 0; o < 2; o++) { for (int k = 0; k <= 8; k++) { float f = k / 8f; m.point(0, 4.6f * s * f, 0, (o == 0 ? 0.9f : 0.28f) * s * (1 - 0.75f * f) * column, alpha(o == 0 ? DEEP : THREAD, column * (1 - f * f) * (o == 0 ? 0.6f : 0.9f))); } m.ribbon(o == 0 ? SOFT : LICK, false, 1, -t * 0.1f); }
        float hit = (t - 24) / 10; m.wave(0, 0.1f, 0, 0, 1, 0, 2.4f * s, hit, VIOLET); if (t > 23) m.light(0, 0.8f, 0, 1.6f * s, VIOLET, clamp(1 - hit) * left);
        for (int i = 0; i < 6; i++) { float b = i * 1.05f; wisp(m, cos(b) * 1.3f * s, 0.2f + 0.9f * frac(t / 16 + i * 0.3f), sin(b) * 1.3f * s, 0.25f * s, t, i, ease(t / 3) * left); }
    }

    // ------------------------------------------------------------------ Marionette: the great cross drops over an open grave and hauls its puppet up by five strings
    private void marionette(MagicMesh m, float t, float dur, float r) {
        float left = out(t, dur, 5), s = 1.0f; if (left <= 0) return;
        float a = face(m.eye(0), m.eye(2)), rx = cos(a), rz = -sin(a), drop = ease(t / 5), haul = ease((t - 6) / 7);
        float cy = 5.4f - 2.2f * drop + 0.9f * haul, tip = 0.35f * sin(t * 0.7f) * (1 - haul) + 0.12f * sin(t * 0.3f);
        m.sign(SOFT, false, 0, 0.04f, 0, 0, 1, 0, 2.0f * drop, 0, alpha(0xFF07040C, 0.9f * left));
        dig(m, 0, 0, 0, 1.5f, t, 4, 2, left);
        cross(m, 0, cy, 0, a + 0.25f * sin(t * 0.25f), tip, 2.2f * s, left);
        for (int i = 0; i < 5; i++) {      // to the head, the two hands and the two knees
            float ex = i == 0 ? 0 : i < 3 ? (i == 1 ? -1.1f : 1.1f) : (i == 3 ? -0.4f : 0.4f), ey = mix(0.15f, i == 0 ? 2.15f : i < 3 ? 1.25f : 0.55f, haul), top = i == 0 ? 0 : ex * 1.55f;
            string(m, rx * top, cy + tip * top * 0.3f - 0.06f, rz * top, rx * ex, ey, rz * ex, 0.045f, 0.08f * (1 - haul), t + i, drop * left);
            stone(m, rx * ex, ey, rz * ex, 0.19f * drop * left, i + t * 0.05f, 0.4f, SHADE, BONE);
        }
        mist(m, 0, 0, 0, 1.6f, 0.75f, t, 8, drop * left);
        m.wave(0, 0.1f, 0, 0, 1, 0, 2.2f, (t - 11) / 9, VIOLET);
        for (int i = 0; i < 7; i++) { float b = i * 0.9f; wisp(m, cos(b) * 1.1f, 0.15f + 1.2f * frac(t / 15 + i * 0.29f), sin(b) * 1.1f, 0.3f, t, i, haul * left); }
    }

    // ------------------------------------------------------------------ Corpse Legion: four coffins stand up round you and fall open; far hands close the ring of eight
    private void legion(MagicMesh m, float t, float dur, float r) {
        float left = out(t, dur, 10), sink = 1 - left; if (left <= 0) return;
        m.sign(SOFT, false, 0, 0.02f, 0, 0, 1, 0, r * 0.8f * ease(t / 12), 0, alpha(0xFF140A24, 0.55f * left));
        for (int i = 0; i < 8; i++) { float a = i * TAU / 8, q = 4.1f * ease(t / 12); m.sign(CRACK, false, cos(a) * q * 0.6f, 0.04f, sin(a) * q * 0.6f, 0, 1, 0, q * 0.55f, a, alpha(0xFF100A16, left)); }
        for (int i = 0; i < 4; i++) {
            float a = i * PI / 2 + PI / 4, x = cos(a) * 3.9f, z = sin(a) * 3.9f, up = ease((t - 1 - 2 * i) / 9), open = smooth((t - 16 - 2 * i) / 8);
            if (up <= 0) continue;
            dig(m, x, 0, z, 1.5f, t, 1 + 2 * i, i, left);
            PaintFigure.rest(); PaintFigure.bend(1, 1.5f * open * open, 0, 0);
            m.halo(x, 1.2f, z, 0.6f, 1.7f, alpha(VIOLET, 0.6f * open * left));
            COFFIN.draw(m, x, -3.2f * (1 - up) - 3.2f * sink, z, 0.064f, face(-x, -z), -0.06f, 0, 99, 0.15f, WHITE);
            if (open > 0) { wisp(m, x * 0.97f, 1.1f, z * 0.97f, 0.8f * open, t, i, left); for (int k = 0; k < 3; k++) wisp(m, x * (1 + 0.05f * k), 2.0f + 1.6f * frac(t / 14 + k * 0.33f), z * (1 + 0.05f * k), 0.3f * open, t, k, left); }
        }
        for (int i = 0, n = m.some(8, 5); i < n; i++) {
            float a = i * TAU / n + 0.1f, x = cos(a) * r * 0.92f, z = sin(a) * r * 0.92f, g = ease((t - 12 - 1.2f * i) / 8); if (g <= 0) continue;
            PaintFigure.rest(); PaintFigure.bend(2, 1.0f * smooth(0.5f + sin(t * 0.3f + i)), 0, 0);
            ARM.draw(m, x, -2.5f * (1 - g) - 2.5f * sink, z, 0.082f, face(-x, -z), 0.1f, 0, 99, 0.12f, WHITE);
            m.sign(CRACK, false, x, 0.03f, z, 0, 1, 0, 1.3f * g, i, alpha(0xFF100A16, left));
        }
        ripple(m, 0, 0.1f, 0, 0, 1, 0, r, (t - 10) / 16, VIOLET);
        mist(m, 0, 0, 0, r * 0.85f, 1.1f, t, 22, ease(t / 8) * left);
    }

    // ------------------------------------------------------------------ Necropolis: a city of the dead bursts up out to eight blocks: four tomb gates, rows of graves, souls
    private void necropolis(MagicMesh m, float t, float dur, float p) {
        float left = out(t, dur, 8), sink = smooth((t - dur + 9) / 9), R = Math.min(8, 2.3f * p); if (left <= 0) return;
        m.sign(SOFT, false, 0, 0.03f, 0, 0, 1, 0, R * 1.25f * ease(t / 6), 0, alpha(0xFF160E28, 0.85f * left));
        m.wave(0, 0.15f, 0, 0, 1, 0, R * 1.05f, t / 12, VIOLET);
        for (int i = 0; i < 4; i++) {
            float a = i * PI / 2 + PI / 4, x = cos(a) * R * 0.78f, z = sin(a) * R * 0.78f, up = ease((t - 2 - i) / 8);
            if (up <= 0) continue;
            PaintFigure.rest(); CRYPT.draw(m, x, -4.4f * (1 - up) - 4.4f * sink, z, 0.1f, face(-x, -z), 0, 0, 99, 0.2f, WHITE);
            for (int k = 0; k < 3; k++) wisp(m, x * 0.95f, 0.8f + 2.6f * frac(t / 16 + k * 0.33f), z * 0.95f, 0.45f, t, k, up * left);
        }
        for (int i = 0, n = m.some(16, 8); i < n; i++) {
            float a = i * TAU / 16 * 16 / n, ring = i % 2 == 0 ? 0.98f : 0.56f, x = cos(a) * R * ring, z = sin(a) * R * ring, up = ease((t - 1 - (i % 2 == 0 ? 6 : 2) - 0.2f * i) / 6); if (up <= 0) continue;
            PaintFigure.rest(); float lean = 0.3f * (rnd(i, 4) - 0.5f); PaintFigure.bend(0, 0, 0, lean);
            (i % 4 < 2 ? ROOD : GRAVE).draw(m, x, -2.6f * (1 - up) - 2.6f * sink, z, i % 4 < 2 ? 0.085f : 0.1f, face(-x, -z), lean * 0.5f, 0, 99, 0.12f, WHITE);
            if (i % 3 == 0) dig(m, x, 0, z, 1.0f, t, 7, i, left);
        }
        mist(m, 0, 0, 0, R * 0.9f, 1.2f, t, 20, ease(t / 5) * left);
        for (int i = 0, n = m.some(8, 4); i < n; i++) {
            float u = clamp((t - 6 - i) / 18), a = i * TAU / n + 0.5f, q = R * (0.3f + 0.5f * rnd(i, 7)); if (u <= 0 || u >= 1) continue;
            PaintFigure.rest(); PaintFigure.bend(1, 0.3f * sin(t * 0.5f + i), 0, 0); SOUL.draw(m, cos(a + u) * q, 0.7f + 4.5f * u, sin(a + u) * q, 0.06f * (1 - u * u), face(-cos(a), -sin(a)), 0, -99, 99, 0.1f, WHITE);
        }
    }

    // ------------------------------------------------------------------ Grasping Dead: a thicket of green dead arms punches out of the ground and clutches inward
    private void grasp(MagicMesh m, float t, float dur, float p) {
        float left = out(t, dur, 6), R = 2.5f * p; if (left <= 0) return;
        m.sign(SOFT, false, 0, 0.03f, 0, 0, 1, 0, R * 1.15f * ease(t / 4), 0, alpha(0xFF140C10, 0.75f * left));
        for (int i = 0, n = m.some(11, 7); i < n; i++) {
            float a = i * 2.4f, q = R * (i < 3 ? 0.3f : i < 7 ? 0.62f : 0.93f), x = cos(a) * q, z = sin(a) * q, g = ease((t - 0.35f * i) / 4), shut = smooth((t - 6 - 0.35f * i) / 4), sz = (0.11f + 0.032f * rnd(i, 2)) * p / 1.4f;
            if (g <= 0) continue;
            dig(m, x, 0, z, 0.85f, t, 0.35f * i, i, left);
            PaintFigure.rest(); PaintFigure.bend(0, 0.3f * shut, 0, 0.2f * sin(i * 3.1f)); PaintFigure.bend(1, 0.45f * shut, 0, 0); PaintFigure.bend(2, 1.25f * shut - 0.25f, 0, 0);
            ARM.draw(m, x, -30 * sz * (1 - g) - 30 * sz * (1 - left), z, sz, face(-x, -z) + 0.4f * sin(i * 1.7f), 0, 0, 99, 0.12f, WHITE);
        }
        m.wave(0, 0.2f, 0, 0, 1, 0, R * 1.1f, t / 9, THREAD);
        for (int i = 0; i < 9; i++) { float a = i * 2.4f + 1.2f, q = R * (0.35f + 0.6f * rnd(i, 3)); wisp(m, cos(a) * q, 0.4f + 1.8f * frac(t / 18 + rnd(i, 5)), sin(a) * q, 0.3f, t, i, ease(t / 3) * left); }
        sparks(m, 0, 0.4f, 0, R, t / 12, 16, 4, THREAD, VIOLET);
        mist(m, 0, 0, 0, R, 0.7f, t, 9, ease(t / 3) * left);
    }

    // ------------------------------------------------------------------ Death Rattle: a ring of skulls rips out of the earth and screams outward, rings of sound
    private void scream(MagicMesh m, float t, float dur, float p) {
        float left = out(t, dur, 6), R = 2.5f * p; if (left <= 0) return;
        float up = ease(t / 5), fly = ease((t - 4) / 10), jaw = smooth((t - 3) / 3) * (0.8f + 0.2f * sin(t * 2.4f));
        for (int i = 0; i < 8; i++) {
            float a = i * TAU / 8 + 0.2f, c = cos(a), s = sin(a), q = 1.8f + (R - 2.45f) * fly, x = c * q, z = s * q, y = -0.6f + 1.25f * up + 0.06f * sin(t * 2 + i);
            PaintFigure.rest(); PaintFigure.bend(1, 0.85f * jaw, 0, 0.06f * sin(t * 3 + i)); PaintFigure.bend(0, -0.28f * jaw, 0, 0.1f * sin(t * 2.7f + i));
            SKULL.draw(m, x, y, z, 0.07f * left, face(c, s), 0, 0, 99, 0.1f, WHITE);
            m.halo(x, y, z, 0.55f, 0.8f, alpha(VIOLET, 0.55f * left));
            for (int o = 0; o < 2; o++) { for (int k = 0; k <= 6; k++) { float f = k / 6f; m.point(c * mix(0.6f, q - 0.35f, f), 0.1f + (y - 0.1f) * f * f, s * mix(0.6f, q - 0.35f, f), (o == 0 ? 0.26f : 0.1f) * f, alpha(o == 0 ? DEEP : VIOLET, left * f)); } m.ribbon(o == 0 ? SOFT : LICK, false, 1, -t * 0.1f); }
            if (t > 4 && i % 2 == 0) { float e = frac((t - 4) / 7); ripple(m, x + c * (0.4f + 1.1f * e), y - 0.15f, z + s * (0.4f + 1.1f * e), c, 0, s, 0.8f, e, THREAD); }
        }
        for (int k = 0; k < 3; k++) { float e = (t - 4 - 3.5f * k) / 11; if (e > 0 && e < 1) { m.wave(0, 0.25f, 0, 0, 1, 0, R * 1.05f, e, k == 1 ? THREAD : VIOLET); ripple(m, 0, 0.1f, 0, 0, 1, 0, R, e, DEEP); } }
        dig(m, 0, 0, 0, 2.2f, t, 0, 6, left);
        splinters(m, 0, 0.4f, 0, R, t / 14, 20, 12);
    }

    // ------------------------------------------------------------------ No.4 Jimmy: bandages rip away, two gold spiral eyes, cursed bullets that spin out and fly
    private void jimmy(MagicMesh m, float t, float dur) {
        float left = out(t, dur, 8); if (left <= 0) return;
        float a = face(m.eye(0), m.eye(2)), rx = cos(a), rz = -sin(a), fx = sin(a), fz = cos(a), loose = smooth((t - 8) / 20);
        dig(m, 0, 0, 0, 1.5f, t, 0, 4, left);
        for (int k = 0, n = m.some(14, 8); k < n; k++) {
            float g = ease((t - 0.3f * k) / 6); if (g <= 0) continue;
            float a0 = k * 2.4f + t * (0.11f + 0.04f * (k % 3)), y = 0.2f + 2.4f * rnd(k, 3), q = 0.7f + loose * (0.4f + 1.5f * rnd(k, 5)), tilt = (rnd(k, 7) - 0.5f) * 0.9f;
            for (int i = 0; i <= 5; i++) { float f = i / 5f, an = a0 + f * 1.3f * g, w = q + f * loose * 0.5f; m.point(cos(an) * w, y + tilt * (f - 0.5f) + 0.12f * sin(f * 8 - t + k), sin(an) * w, i == 5 ? 0.03f : 0.13f, alpha(k % 2 == 0 ? 0xFFF2ECDC : 0xFFB8AE9A, left)); }
            m.ribbon(RIBBON, false, 1, 0.3f);
        }
        float glare = ease((t - 3) / 6) * left;
        for (int s = -1; s < 2; s += 2) {
            float ex = rx * 0.52f * s + fx * 0.75f, ez = rz * 0.52f * s + fz * 0.75f;
            m.halo(ex, 2.15f, ez, 0.3f, 0.75f * glare, alpha(GOLD, 0.7f));
            for (int o = 0; o < 2; o++) { for (int i = 0; i <= 26; i++) { float f = i / 26f, an = s * (f * 13 - t * 0.5f), q = 0.44f * f * glare; m.point(ex + rx * cos(an) * q + fx * 0.01f * o, 2.15f + sin(an) * q, ez + rz * cos(an) * q + fz * 0.01f * o, o == 0 ? 0.085f * glare : 0.045f * glare, alpha(o == 0 ? 0xFF3A1804 : 0xFFFFD040, left)); } m.ribbon(o == 0 ? SOFT : RIBBON, false, 0, 0.5f); }
        }
        float shot = Math.max(0, t - 24);
        for (int i = 0; i < 5; i++) {
            float g = ease((t - 6 - i) / 5); if (g <= 0) continue;
            float an = i * TAU / 5 + Math.min(t, 24) * 0.17f, q = 1.55f + shot * 0.3f, c = cos(an), s = sin(an), y = 1.1f + 0.45f * sin(an * 2), dx = shot > 0 ? c : -s, dz = shot > 0 ? s : c, l = 0.85f * g * left;
            point3(m, c * q, y, s * q, dx * l, 0, dz * l, 0.28f * g, 0.26f * g, 0.45f, 1, 5, t * 0.6f, DEEP, 0xFF8A5CD8, left);
            point3(m, c * q, y, s * q, -dx * l * 0.4f, 0, -dz * l * 0.4f, 0.26f * g, 0.26f * g, 0.2f, 1, 5, t * 0.6f, 0xFF1A0C30, DEEP, left);
            m.halo(c * q, y, s * q, 0.3f, 0.45f * g, alpha(VIOLET, 0.6f * left));
            for (int k = 0; k <= 8; k++) { float f = k / 8f, bx = shot > 0 ? c * (q - 1.6f * (1 - f)) : cos(an - 0.8f * (1 - f)) * q, bz = shot > 0 ? s * (q - 1.6f * (1 - f)) : sin(an - 0.8f * (1 - f)) * q; m.point(bx, y, bz, 0.16f * f * g, alpha(DEEP, left * f)); }
            m.ribbon(LICK, false, 1, -t * 0.08f);
        }
        number(m, 4, 4.0f, 0.3f, t, dur, 0xFF7A5CC8, THREAD);
        mist(m, 0, 0, 0, 1.6f, 0.7f, t, 8, ease(t / 4) * left);
    }

    // ------------------------------------------------------------------ No.3 David: a pool of muddy water, two thick tentacles of it rear up, the ground slams
    private void david(MagicMesh m, float t, float dur) {
        float left = out(t, dur, 8); if (left <= 0) return;
        float a = face(m.eye(0), m.eye(2)), rx = cos(a), rz = -sin(a), fx = sin(a), fz = cos(a), up = ease(t / 14), slam = (t - 16) / 12;
        m.sign(SOFT, false, 0, 0.04f, 0, 0, 1, 0, 3.6f * ease(t / 8), 0, alpha(0xFF2A1A0C, left));
        m.sign(SOFT, false, 0, 0.06f, 0, 0, 1, 0, 2.6f * ease(t / 8), 0, alpha(0xFF4A3218, left));
        for (int s = -1; s < 2; s += 2) {
            FlowWet.dye(0xFF3A240F, 0xFF9A7442, 0xFFE8D4A8);
            for (int i = 0; i < 16; i++) {
                float f = i / 15f, g = f * up, curl = smooth((g - 0.55f) / 0.45f), side = s * (2.3f + 0.55f * sin(g * 3.4f + t * 0.16f) - 1.5f * curl * curl), fwd = 0.45f * sin(g * 5 - t * 0.2f + s);
                X[i] = rx * side + fx * fwd; Y[i] = 4.4f * g - 1.5f * curl * curl - (1 - left) * 4 * f; Z[i] = rz * side + fz * fwd; W[i] = (0.66f - 0.42f * f) * (1 + 0.14f * sin(f * 17 - t * 0.9f)) * left * ease(t / 4);
            }
            FlowWet.rope(m, 16, 4, left);
            for (int k = 0; k < 2; k++) { for (int i = 0; i < 16; i++) { float b = i * 0.75f - t * 0.45f + k * PI; m.point(X[i] + cos(b) * W[i] * 1.35f, Y[i], Z[i] + sin(b) * W[i] * 1.35f, 0.045f * sin(PI * clamp(0.1f + i / 17f)), alpha(0xFFF0DCB0, 0.7f * left * up)); } m.ribbon(RIBBON, false, 1, -t * 0.1f); }
            for (int i = 2; i < 15; i += 2) { float b = i * 2.2f + t * 0.14f * s; stone(m, X[i] + cos(b) * W[i], Y[i], Z[i] + sin(b) * W[i], 0.55f * W[i], b, i * 0.7f, 0xFF2E1C0C, 0xFF8A6A40); }
            FlowWet.crown(m, rx * s * 2.3f, 0.05f, rz * s * 2.3f, 0, 1, 0, 1.0f, 1.1f, t / 14, 7, s + 3, left);
            if (up > 0.8f) for (int i = 0; i < 4; i++) { float u = frac(t / 10 + i * 0.25f), dx = X[15] - X[12], dy = Y[15] - Y[12], dz = Z[15] - Z[12]; FlowWet.glob(m, X[15] + dx * u * 1.4f, Y[15] + dy * u * 1.4f - 1.6f * u * u, Z[15] + dz * u * 1.4f, dx, dy - 2 * u, dz, 0.2f * (1 - u), 1, t, i + 9, 6, left); }
            for (int i = 0; i < 4; i++) { float u = frac(t / 13 + i * 0.27f); int k = 6 + i * 2; FlowWet.glob(m, X[k], Y[k] - 2.2f * u * u, Z[k], 0, -1, 0, 0.13f * (1 - u), 1, t, i, 6, left * up); }
        }
        if (slam > 0) { m.wave(0, 0.15f, 0, 0, 1, 0, 4.0f, slam, 0xFFB89868); FlowWet.dye(0xFF3A240F, 0xFF9A7442, 0xFFE8D4A8); FlowWet.crown(m, 0, 0.05f, 0, 0, 1, 0, 2.6f, 1.2f, slam, 13, 5, left); }
        dig(m, 0, 0, 0, 2.6f, t, 16, 3, left);
        for (int i = 0, n = 12; i < n; i++) { float b = i * TAU / n, q = (2.0f + 0.9f * rnd(i, 9)) * ease(t / 8); box(m, cos(b) * q, (0.12f + 0.12f * rnd(i, 8)) * left - 0.08f, sin(b) * q, 0.3f, 0, 0, 0, 0.16f * left, 0, 0, 0, 0.3f, 0xFF2E1C0C, 0xFF7A5A34, left); }
        number(m, 3, 6.0f, 0.36f, t, dur, 0xFF9A7442, 0xFFF0DCB0);
    }

    // ------------------------------------------------------------------ No.2 Alfredo: four stakes, chains pulled taut round him, a pale blue fire and lightning
    private void alfredo(MagicMesh m, float t, float dur) {
        float left = out(t, dur, 8); if (left <= 0) return;
        float a = face(m.eye(0), m.eye(2)) + PI / 4, up = ease(t / 6), taut = ease((t - 4) / 7), snap = smooth((t - 26) / 8);
        dig(m, 0, 0, 0, 2.0f, t, 0, 7, left);
        for (int i = 0; i < 4; i++) {
            float b = a + i * PI / 2, x = sin(b) * 2.5f, z = cos(b) * 2.5f;
            float low = -2.0f * (1 - up), c = cos(b) , s = sin(b); box(m, x * 1.14f, low + 0.14f, z * 1.14f, 0.36f * c, 0, -0.36f * s, 0, 0.14f, 0, 0.36f * s, 0, 0.36f * c, IRON, STEEL, left); box(m, x * 1.14f, low + 0.95f, z * 1.14f, 0.22f * c, 0, -0.22f * s, 0, 0.75f, 0, 0.22f * s, 0, 0.22f * c, 0xFF22243A, 0xFF707898, left); box(m, x * 1.14f, low + 1.8f, z * 1.14f, 0.32f * c, 0, -0.32f * s, 0, 0.12f, 0, 0.32f * s, 0, 0.32f * c, IRON, STEEL, left);
            float tx = x * 1.14f, ty = 1.75f * up, tz = z * 1.14f;
            for (int k = 0; k < 8; k++) { float f = k / 7f * taut, sag = sin(PI * k / 7f) * (0.9f * (1 - taut) + snap * 0.9f); X[k] = mix(tx, -x * 0.16f, f); Y[k] = Math.max(0.05f, mix(ty, 1.15f + 0.45f * (i % 2), f) - sag); Z[k] = mix(tz, -z * 0.16f, f); }
            if (taut > 0.02f) chain(m, 8, 1.15f, 13, 0xFF3A4670, 0xFF9AAEDC, WHITE, frac(t / 10), 0.12f, left * (1 - snap));
            wisp(m, tx, ty + 0.5f * up, tz, 0.35f * up, t, i, left); m.halo(tx, ty + 0.4f, tz, 0.3f, 0.7f * up, alpha(0xFF78B0FF, 0.6f * left));
        }
        for (int i = 0, n = m.some(14, 8); i < n; i++) { float b = i * TAU / n + t * 0.04f, f = frac(t / 16 + rnd(i, 3)), q = 1.25f - 0.3f * f, h = 0.3f + 2.8f * f; m.sprite(LICK, false, cos(b) * q, h, sin(b) * q, 0.62f * sin(PI * clamp(f * 1.1f)) * up, 0, alpha(0xFF4A78D8, 0.85f * left)); m.sprite(LICK, true, cos(b) * q, h - 0.08f, sin(b) * q, 0.34f * sin(PI * clamp(f * 1.1f)) * up, 0, alpha(0xFFCFE8FF, left)); }
        for (int i = 0; i < 3; i++) { float b = i * 2.1f + (int) (t / 3) * 1.9f, on = span(t, 5, 7, 24, 30); arc(m, cos(b) * 0.6f, 4.3f, sin(b) * 0.6f, cos(b + 1) * 1.7f, 0.05f, sin(b + 1) * 1.7f, 9, 0.7f, 0.045f, i * 13 + (int) (t / 3), 1, on * left, 0xFF2448A8, 0xFF78C0FF, WHITE); }
        m.wave(0, 0.2f, 0, 0, 1, 0, 3.4f, (t - 24) / 12, 0xFF9AC8FF);
        number(m, 2, 4.6f, 0.31f, t, dur, 0xFF5A88E0, 0xFFE8F4FF);
    }

    // ------------------------------------------------------------------ No.1 Carl: the white barrier of diamonds closes round him, the eye of his ornaments above
    private void carl(MagicMesh m, float t, float dur) {
        float left = out(t, dur, 8); if (left <= 0) return;
        for (int k = 0; k < 3; k++) { float q = (2.5f - 0.6f * k) * ease((t - 2 * k) / 8), w = k * PI / 4; if (q <= 0) continue; for (int o = 0; o < 2; o++) { for (int i = 0; i <= 4; i++) m.point(cos(w + i * PI / 2) * q, 0.06f + 0.01f * k, sin(w + i * PI / 2) * q, o == 0 ? 0.16f : 0.06f, alpha(o == 0 ? 0xFF4A3490 : WHITE, left)); m.ribbon(o == 0 ? SOFT : RIBBON, false, 0, 0.5f); } }
        for (int i = 0; i < 8; i++) {
            float g = ease((t - 1 - 0.6f * i) / 7); if (g <= 0) continue;
            float a = i * TAU / 8 + t * 0.045f, q = 1.9f + 1.6f * (1 - g) + smooth((t - 30) / 10) * 0.9f, y = 1.45f + (i % 2 == 0 ? 0.28f : -0.28f) * (1 - 0.3f * g), h = 1.3f * g, w = 0.64f * g;
            diamond(m, cos(a) * q, y, sin(a) * q, -sin(a) * w, cos(a) * w, h, left);
        }
        float e = ease((t - 8) / 7), a = face(m.eye(0), m.eye(2)), rx = cos(a), rz = -sin(a), fx = sin(a), fz = cos(a), ey = 3.0f;
        if (e > 0) {
            for (int s = -1; s < 2; s += 2) for (int o = 0; o < 2; o++) { for (int i = 0; i <= 12; i++) { float f = i / 12f * 2 - 1, u = f * 0.95f * e; m.point(rx * u + fx * 0.02f * o, ey + s * 0.42f * (1 - f * f) * e, rz * u + fz * 0.02f * o, (o == 0 ? 0.14f : 0.06f) * e, alpha(o == 0 ? DEEP : WHITE, left)); } m.ribbon(o == 0 ? SOFT : RIBBON, false, 0, 0.5f); }
            stone(m, 0, ey, 0, 0.19f * e * left, a, 0, 0xFF5A38A8, 0xFFC8A8FF); m.halo(0, ey, 0, 0.4f, 1.3f * e, alpha(VIOLET, 0.6f * left));
        }
        number(m, 1, 4.7f, 0.3f, t, dur, 0xFFB8B0D8, WHITE);
        for (int i = 0, n = m.some(12, 6); i < n; i++) { float b = i * 2.4f, f = frac(t / 18 + rnd(i, 5)); m.sprite(SPARK, true, cos(b) * 2.1f * rnd(i, 6), 3.2f * f, sin(b) * 2.1f * rnd(i, 6), 0.2f * sin(PI * f), 0, alpha(WHITE, left)); }
    }

    /** One standing diamond of the barrier: a pale pane, its bright frame and a small diamond in the middle; (wx, wz) its half width, h its half height. */
    private static void diamond(MagicMesh m, float x, float y, float z, float wx, float wz, float h, float left) {
        m.node(x, y + h, z, 0.5f, 0.5f, alpha(0xFFFFFFFF, 0.95f * left)); m.node(x + wx, y, z + wz, 0.5f, 0.5f, alpha(0xFF9A80E8, 0.8f * left));
        m.node(x - wx, y, z - wz, 0.5f, 0.5f, alpha(0xFF9A80E8, 0.8f * left)); m.node(x, y - h, z, 0.5f, 0.5f, alpha(0xFF5A38A8, 0.9f * left)); m.net(SOFT, false, 2);
        for (int k = 0; k < 2; k++) {
            float s = k == 0 ? 1 : 0.42f;
            for (int o = 0; o < 2; o++) {
                for (int i = 0; i <= 4; i++) { float u = i == 1 ? 1 : i == 3 ? -1 : 0, v = i == 0 || i == 4 ? 1 : i == 2 ? -1 : 0; m.point(x + wx * u * s, y + h * v * s, z + wz * u * s, (o == 0 ? 0.13f : 0.05f) * (k == 0 ? 1 : 0.75f), alpha(o == 0 ? 0xFF2A1868 : WHITE, left)); }
                m.ribbon(o == 0 ? SOFT : RIBBON, false, 0, 0.5f);
            }
        }
    }

    // ------------------------------------------------------------------ No.0 Michael Caesal: two coffins of two captains crash into one; wind and stone spikes burst out
    private void michael(MagicMesh m, float t, float dur) {
        float left = out(t, dur, 8); if (left <= 0) return;
        float a = face(m.eye(0), m.eye(2)), rx = cos(a), rz = -sin(a), up = ease(t / 5), slam = smooth((t - 6) / 5), gone = smooth((t - 12) / 7);
        if (gone < 1) for (int s = -1; s < 2; s += 2) {
            float side = s * mix(2.6f, 0.55f, slam * slam) + s * 3.0f * gone;
            PaintFigure.rest(); PaintFigure.bend(1, 1.4f * gone, 0, 0);
            COFFIN.draw(m, rx * side, -2.8f * (1 - up) - 2.8f * gone, rz * side, 0.07f, a - s * 0.5f, 0, 0, 99, 0.1f, WHITE);
        }
        dig(m, 0, 0, 0, 2.6f, t, 11, 8, left);
        float e = (t - 11) / 8;
        m.light(0, 1.4f, 0, 3.0f, THREAD, t < 11 ? 0 : clamp(1 - e));
        m.wave(0, 0.2f, 0, 0, 1, 0, 4.2f, (t - 11) / 12, WHITE);
        if (t > 11) for (int i = 0, n = 14; i < n; i++) {
            float b = i * TAU / n + 0.2f, g = ease((t - 11 - 0.3f * (i % 4)) / 3) * (1 - smooth((t - dur + 9) / 9)), q = 1.8f + 0.7f * (i % 2);
            PaintFigure.rest(); SPIKE.draw(m, cos(b) * q, -0.1f, sin(b) * q, (0.038f + 0.024f * rnd(i, 2)) * g, face(cos(b), sin(b)), 0.5f, -0.1f, 99, 0.05f, WHITE);
        }
        float wind = ease((t - 10) / 6) * left;
        for (int k = 0; k < 5; k++) for (int o = 0; o < 2; o++) {
            for (int i = 0; i <= 18; i++) { float f = i / 18f, an = f * 5.2f + k * TAU / 5 - t * 0.55f, q = 0.55f + 1.55f * f * f + 0.3f * sin(k * 2.0f); m.point(cos(an) * q, 0.15f + 3.3f * f + 0.15f * (k % 3), sin(an) * q, (o == 0 ? 0.42f : 0.15f) * sin(PI * clamp(0.08f + 0.9f * f)) * wind, alpha(o == 0 ? 0xFF4E8878 : 0xFFEFFFF6, wind * (o == 0 ? 0.65f : 0.95f))); }
            m.ribbon(o == 0 ? SOFT : STREAK, false, 1.5f, -t * 0.1f);
        }
        number(m, 0, 4.9f, 0.34f, t - 8, dur - 8, 0xFFB03048, 0xFFFFE0E4);
    }

    // ------------------------------------------------------------------ True Soul Corpse Magic: the pact: a seal, six candles, the great book overhead, soul chains to three skulls
    private void pact(MagicMesh m, float t, float dur, float r) {
        float left = out(t, dur, 10), s = r / 1.6f, in = ease(t / 8); if (left <= 0) return;
        m.sign(SOFT, false, 0, 0.03f, 0, 0, 1, 0, 3.4f * s * in, 0, alpha(0xFF140A24, 0.8f * left));
        m.sigil(SIGIL_SEAL, 0, 0.07f, 0, 0, 1, 0, 2.9f * s, t * 0.035f, 0, clamp(t / 16), smooth((t - dur + 10) / 10), VIOLET, THREAD);
        for (int i = 0; i < 6; i++) {
            float a = i * TAU / 6 + 0.52f, x = cos(a) * 2.5f * s, z = sin(a) * 2.5f * s, g = ease((t - 3 - i) / 5), h = (0.28f + 0.07f * (i % 3)) * s * g; if (g <= 0) continue;
            box(m, x, h, z, 0.11f * s, 0, 0, 0, h, 0, 0, 0, 0.11f * s, 0xFF8A8070, 0xFFF6F1E2, left);
            wisp(m, x, 2 * h + 0.22f * s, z, 0.27f * s * (1 + 0.15f * sin(t * 0.9f + i * 2)), t, i, g * left);
        }
        float by = 3.6f * s + 0.12f * sin(t * 0.09f) - 1.4f * (1 - in), a = face(m.eye(0), m.eye(2));
        PaintFigure.rest(); PaintFigure.bend(1, 0.25f * sin(t * 0.14f), 0, 0.12f * sin(t * 0.1f));
        SOUL.draw(m, 0, by, 0, 0.092f * s * left * (0.4f + 0.6f * in), a, 0, -99, 99, 0.1f, WHITE);
        m.halo(0, by, 0, 0.8f, 2.1f * s * in, alpha(VIOLET, 0.55f * left));
        for (int i = 0; i < 3; i++) {
            float b = i * TAU / 3 + t * 0.012f, x = cos(b) * 3.0f * s, z = sin(b) * 3.0f * s, g = ease((t - 8 - 2 * i) / 10), beat = Math.max(0, sin(t * 0.16f - i)); if (g <= 0) continue;
            for (int k = 0; k < 9; k++) { float f = k / 8f * g; X[k] = mix(0, x, f); Y[k] = mix(by - 0.1f, 0.95f * s, f) - sin(PI * k / 8f) * 0.45f * s; Z[k] = mix(0, z, f); }
            chain(m, 9, 1.05f * s, 15, 0xFF2E2058, 0xFF9A7BE0, THREAD, frac(t / 18 + i * 0.33f), 0.15f, left);
            PaintFigure.rest(); PaintFigure.bend(1, 0.25f + 0.35f * beat, 0, 0);
            SKULL.draw(m, X[8], Y[8] - 0.1f, Z[8], 0.046f * s * g * left, face(-x, -z), 0, -99, 99, 0.1f, WHITE);
            for (int k = 0; k < 3; k++) wisp(m, X[8], 0.2f + 0.9f * s * frac(t / 20 + k * 0.33f), Z[8], 0.24f * s, t, k, g * left);
        }
        float e = frac(t / 26); ripple(m, 0, 0.12f, 0, 0, 1, 0, 3.2f * s, e, VIOLET);
        mist(m, 0, 0, 0, 2.8f * s, 0.75f, t, 10, in * left);
    }

    // ------------------------------------------------------------------ Soul Abductor: the open book over your head calls the souls home; they sweep in from nine blocks and dive back
    private void abductor(MagicMesh m, float t, float dur, float r) {
        float left = out(t, dur, 6), in = ease(t / 5); if (left <= 0) return;
        float a = face(m.eye(0), m.eye(2)), by = 3.4f + 0.3f * (in - 1), flap = 0.2f + 0.2f * sin(t * 0.9f);
        PaintFigure.rest(); PaintFigure.bend(1, 0, 0, flap); PaintFigure.bend(2, 0, 0, -flap);
        BOOK.draw(m, 0, by, 0, 0.082f * in * left, a, 0.8f, -99, 99, 0.1f, WHITE);
        m.halo(0, by, 0, 0.8f, 2.4f * in, alpha(0xFF9ACBFF, 0.6f * left));
        for (int k = 0; k < 3; k++) { float e = frac(t / 14 + k / 3f); ripple(m, 0, 0.08f, 0, 0, 1, 0, r * 0.55f * (1 - e) + 0.3f, 0.12f + 0.3f * e, 0xFF9ACBFF); }
        for (int i = 0; i < 6; i++) {
            float u = clamp((t - 1 - 1.4f * i) / 15); if (u <= 0 || u >= 1) continue;
            float an = i * TAU / 6 + 1.9f * u, q = r * 0.95f * (1 - ease(u)) + 0.9f * sin(PI * u), x = cos(an) * q, z = sin(an) * q, y = 0.9f + 2.4f * sin(PI * clamp(u * 1.15f)) - 0.2f * u;
            float an2 = i * TAU / 6 + 1.9f * (u + 0.05f), q2 = r * 0.95f * (1 - ease(u + 0.05f)) + 0.9f * sin(PI * (u + 0.05f));
            PaintFigure.rest(); PaintFigure.bend(1, 0.9f, 0.3f * sin(t + i), 0);
            SOUL.draw(m, x, y, z, 0.062f * (1 - 0.5f * smooth((u - 0.75f) / 0.25f)), face(cos(an2) * q2 - x, sin(an2) * q2 - z), 0, -99, 99, 0.1f, WHITE);
            m.halo(x, y, z, 0.4f, 0.85f, alpha(0xFF78B0FF, 0.65f));
            for (int o = 0; o < 2; o++) { for (int k = 0; k <= 10; k++) { float f = k / 10f, v = Math.max(0, u - 0.3f * (1 - f)), bn = i * TAU / 6 + 1.9f * v, bq = r * 0.95f * (1 - ease(v)) + 0.9f * sin(PI * v); m.point(cos(bn) * bq, 0.9f + 2.4f * sin(PI * clamp(v * 1.15f)) - 0.2f * v, sin(bn) * bq, (o == 0 ? 0.36f : 0.13f) * f, alpha(o == 0 ? 0xFF3A50B8 : 0xFFCFE4FF, f * left)); } m.ribbon(o == 0 ? SOFT : LICK, false, 1, -t * 0.06f); }
        }
        float home = (t - 16) / 12;
        if (home > 0) { m.wave(0, 0.12f, 0, 0, 1, 0, r, home, 0xFF9ACBFF); for (int i = 0, n = m.some(14, 8); i < n; i++) { float b = i * 2.4f, q = 1.0f + 0.6f * rnd(i, 3), f = frac(t / 12 + rnd(i, 4)); m.sprite(SPARK, true, cos(b) * q, 2.6f * f, sin(b) * q, 0.24f * sin(PI * f), 0, alpha(0xFFE8F6FF, left)); } }
        for (int i = 0; i < 6; i++) { float b = i * TAU / 6 + 0.5f, g = span(t, 14 + i, 18 + i, dur - 6, dur); if (g <= 0.02f) continue; for (int o = 0; o < 2; o++) { for (int k = 0; k <= 6; k++) { float f = k / 6f; m.point(cos(b) * 1.5f, 2.8f * f, sin(b) * 1.5f, (o == 0 ? 0.3f : 0.09f) * (1 - 0.6f * f), alpha(o == 0 ? 0xFF4A70D0 : 0xFFEAF6FF, g * (1 - f * f))); } m.ribbon(o == 0 ? SOFT : RIBBON, false, 0, 0.5f); } }
    }
}
