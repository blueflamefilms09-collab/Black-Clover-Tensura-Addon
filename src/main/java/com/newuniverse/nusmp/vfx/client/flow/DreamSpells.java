package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Dream Magic: a sleeping witch's toy box. Sheep, pillows, moons, sweets and stars, with something watching underneath. */
final class DreamSpells extends MagicArt {
    private static final String[] PAGES = {"dream_haze", "sweet_dream", "dream_world", "glamour_world", "imagination_manifestation", "drowsy_mist", "counting_sheep", "pillow_burst",
        "lucid_step", "dreamcatcher_ward", "mind_read", "dream_nightmare_seed", "slumber_field", "pastel_garden", "sleepwalker", "eternal_slumber", "ultimate_dream"};
    private static final int KIT = picture("magic_kit_dream");
    private static final PaintFigure[] SHEEP = {fig("sheep1"), fig("sheep2"), fig("sheep3")}, PILLOW = {fig("pillow"), fig("pillowp"), fig("pillowb")},
        SWEET = {fig("candy"), fig("candyb"), fig("macaron"), fig("cupcake")}, LOLLY = {fig("lolly"), fig("lollyb"), fig("cane")}, FLOWER = {fig("flower"), fig("flowerb"), fig("flowerc")};
    private static final PaintFigure FENCE = fig("fence"), MOON_FIG = fig("moon"), STAR = fig("star"), BEAR = fig("bear"), CAKE = fig("cake"), CAGE = fig("cage"), SHROOM = fig("shroom"), HAT = fig("hat"),
        DOOR = fig("door"), EYE = fig("eye"), WALKER = fig("walker"), WITCH = fig("witch"), SEED = fig("seed"), PETAL = fig("petal"), CLOUD_FIG = fig("cloud"), NOTE = fig("note"), ZED = fig("zed");
    private static PaintFigure fig(String n) { return new PaintFigure("dream_" + n, KIT); }

    private static final int PINK = 0xFFFF8FCB, LILAC = 0xFFB08CFF, SKYB = 0xFF7FCBFF, MINT = 0xFF86F0C8, BUTTER = 0xFFFFDC58, WHITE = 0xFFFFFAFF, PLUM = 0xFF5A2478, NIGHT = 0xFF2A2468, HOT = 0xFFFF4FA8;
    private static final int[] PASTEL = {PINK, LILAC, SKYB, MINT};
    /** Where a face or a front points so that the caster and one beside both see it. */
    private static final float FACE = -PI * 0.34f;

    @Override String[] pages() { return PAGES; }

    // ------------------------------------------------------------------ shared pieces
    private static void put(MagicMesh m, PaintFigure f, float x, float y, float z, float s, float yaw, float tip) {
        if (s > 0.002f) f.draw(m, x, y, z, s, yaw, tip, -99, 99, 0.1f, 0xFFFFFFFF);
    }
    /** A still figure, tipped sideways by {@code roll}. */
    private static void toy(MagicMesh m, PaintFigure f, float x, float y, float z, float s, float yaw, float tip, float roll) {
        PaintFigure.rest(); PaintFigure.bend(0, 0, 0, roll); put(m, f, x, y, z, s, yaw, tip);
    }
    /** Grows fast past its size and settles. */
    private static float pop(float t) { if (t <= 0) return 0; if (t >= 1) return 1; float u = t - 1; return 1 + 2.7f * u * u * u + 1.7f * u * u; }
    /** A four point glint. */
    private static void glint(MagicMesh m, float x, float y, float z, float r, int c) {
        if (r < 0.02f) return;
        m.sprite(SPARK, true, x, y, z, r, 0, c); m.sprite(SOFT, true, x, y, z, r * 0.45f, 0, alpha(c, 0.7f));
    }
    /** A firm little star that twinkles. */
    private static void star(MagicMesh m, float x, float y, float z, float s, float t, int i) {
        if (s > 0.004f) toy(m, STAR, x, y, z, s, FACE, 0, 0.25f * sin(t * 0.21f + i * 1.9f));
    }
    /** A soft heap of dream mist in one of the pastels. */
    private static void mist(MagicMesh m, float x, float y, float z, float r, int c, float thick, int seed, float t) {
        FlowSoft.puff(m, x, y, z, r, blend(c, 0xFF6A50A8, 0.35f), blend(c, 0xFFFFFFFF, 0.55f), thick, seed, t);
    }
    /** A flat ribbon ring on the ground. */
    private static void ring(MagicMesh m, float x, float y, float z, float r, float wide, int c, float turn, float on) {
        if (on <= 0.02f || r < 0.05f) return;
        int n = Math.max(12, m.some(36, 12));
        for (int i = 0; i <= n; i++) { float a = i * TAU / n + turn; m.point(x + cos(a) * r, y, z + sin(a) * r, wide, alpha(c, on)); }
        m.blade(RIBBON, false, 6, turn, 0, 0.001f, 0); n = Math.max(12, m.some(36, 12));
        for (int i = 0; i <= n; i++) { float a = i * TAU / n + turn; m.point(x + cos(a) * r, y + 0.01f, z + sin(a) * r, wide * 0.8f, alpha(c, on)); }
        m.ribbon(RIBBON, false, 6, turn);
    }
    /** A Z that drifts up and sways. */
    private static void zed(MagicMesh m, float x, float y, float z, float s, float t, int i) {
        toy(m, ZED, x + 0.2f * sin(t * 0.22f + i * 2), y, z, s, FACE, 0, 0.3f * sin(t * 0.17f + i));
    }
    /** Feathers thrown from a place. */
    private static void feathers(MagicMesh m, float x, float y, float z, float reach, float e, int many, int salt) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, n = m.some(many, 4); i < n; i++) {
            float a = i * 2.39996f + salt, d = reach * (0.45f + 0.55f * rnd(i, salt)) * ease(e), px = x + cos(a) * d, pz = z + sin(a) * d,
                py = y + d * (rnd(i, salt + 2) - 0.2f) * 0.8f - 0.9f * e * e, sw = 0.28f * sin(e * 16 + i), k = 1 - e * e;
            m.point(px - sw, py - 0.14f, pz, 0.02f, alpha(0xFFE8E0FF, k)); m.point(px, py, pz, 0.15f, alpha(WHITE, k)); m.point(px + sw, py + 0.16f, pz, 0.02f, alpha(PINK, k)); m.ribbon(RIBBON, false, 1, 0);
        }
    }
    /** The toy eye's lids: 0 shut over it, 1 wide open. */
    private static void lids(float open) { float a = mix(1.3f, -0.45f, open); PaintFigure.bend(2, a, 0, 0); PaintFigure.bend(3, -a, 0, 0); }
    /** A digit made of blocks, turned to the eye: the count over a sheep's back. */
    private static void digit(MagicMesh m, int d, float x, float y, float z, float s, float on) {
        int bits = d == 1 ? 0b010_110_010_010_111 : d == 2 ? 0b111_001_111_100_111 : 0b111_001_111_001_111;       // five rows of three, top row first
        for (int row = 0; row < 5; row++) for (int c = 0; c < 3; c++) if ((bits >> (row * 3 + c) & 1) != 0) {
            float zz = z + (1 - c) * s * 2, yy = y + row * s * 2;
            box(m, x, yy, zz, s, 0, 0, 0, s, 0, 0, 0, s, 0xFFC98A10, 0xFFFFF29A, on);
        }
    }

    // ------------------------------------------------------------------ casts
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        FlowSoft.floor = FlowSoft.AIR;
        switch (spell) {
            case 0 -> Sky.haze(m, t, dur, len);
            case 5 -> drowsy(m, t, dur, len);
            case 6 -> counting(m, t, dur, len);
            case 8 -> lucid(m, t, dur, len);
            case 11 -> seed(m, t, dur, len);
            default -> { return false; }
        }
        return true;
    }

    /** Drowsy Mist: a bank of pastel sleep rolls out and widens, with Z's, little moons and heavy closing eyes floating in it. */
    private void drowsy(MagicMesh m, float t, float dur, float len) {
        float end = Math.max(3, len), go = ease(t / (dur * 0.45f)), gone = 1 - smooth((t - dur * 0.62f) / (dur * 0.38f));
        for (int i = 0, n = m.some(34, 14); i < n; i++) {
            float f = frac(i * 0.381966f), u = f * go, spread = 0.35f + 3.9f * u, a = i * 2.39996f, q = 0.25f + 0.75f * rnd(i, 5);
            float x = 1.5f + (end - 0.5f) * u, z = cos(a) * spread * q, y = -0.9f + Math.max(-0.35f, sin(a) * spread * q * 0.38f) + 0.12f * sin(t * 0.2f + i);
            mist(m, x, y, z, 0.4f + 1.0f * u, PASTEL[i % 3], gone * smooth((go - f) * 6 + 0.4f), i, t);
        }
        for (int k = 0; k < 3; k++) {                                                        // curling edges of the roll
            for (int i = 0; i <= 18; i++) { float u = i / 18f * go, a = k * TAU / 3 + u * 7 - t * 0.28f, r = 0.3f + 2.7f * u; m.point(1.5f + (end - 0.5f) * u, -0.6f + sin(a) * r * 0.45f, cos(a) * r, 0.16f * sin(PI * clamp(i / 18f)), alpha(k == 0 ? WHITE : k == 1 ? PINK : SKYB, gone)); }
            m.ribbon(RIBBON, false, 3, 0);
        }
        for (int i = 0; i < 3; i++) {                                                        // great eyes that grow heavy and close
            float u = 0.4f + 0.27f * i, on = span(t, i * 1.5f + 2, i * 1.5f + 5, dur - 8, dur - 1);
            if (on <= 0.02f || u > go + 0.05f) continue;
            float x = 1.5f + (end - 0.5f) * u, z = i == 0 ? 2.0f : i == 1 ? -2.8f : 3.8f, y = 1.3f + 0.35f * i - 0.3f * smooth((t - 10) / 12f);
            PaintFigure.rest(); lids(1 - 0.75f * smooth((t - 5 - i * 3) / 10f));
            put(m, EYE, x, y, z, (0.052f + 0.008f * i) * on, FACE, 0.15f);
        }
        for (int i = 0; i < 6; i++) {
            float f = frac(i * 0.618f), u = f * go, x = 1.8f + (end - 0.8f) * u, z = (i % 2 == 0 ? 1 : -1) * (0.5f + 1.9f * u * rnd(i, 2) + 0.3f), y = 0.4f + 1.0f * frac(t * 0.03f + f);
            if (i % 2 == 0) zed(m, x, y + 0.2f, z, (0.055f + 0.03f * f) * gone * pop((t - i) / 4f), t, i);
            else toy(m, MOON_FIG, x, y - 0.1f, z, 0.036f * gone * pop((t - i) / 4f), FACE, 0, 0.3f * sin(t * 0.2f + i));
        }
        for (int k = -1; k <= 1; k += 2) {                                                   // the breath opens wide to both sides of the sleeper
            float g = ease(t / 6f);
            for (int i = 0; i < 4; i++) mist(m, 1.0f + i * 0.8f * g, -0.6f + 0.35f * i * g, k * (1.3f + 0.75f * i) * g, 0.55f + 0.18f * i, PASTEL[(i + k + 1) % 3], gone, i + 40 + k, t);
            for (int i = 0; i <= 14; i++) { float f = i / 14f, a = f * 4.2f; m.point(1.0f + 2.4f * f * g, -0.3f + sin(a) * (1.1f - 0.5f * f), k * (0.9f + 2.6f * f * g - 0.6f * sin(a * 0.8f)), 0.24f * sin(PI * clamp(f * 0.9f + 0.06f)), alpha(k < 0 ? SKYB : PINK, gone)); }
            m.ribbon(RIBBON, false, 3, -t * 0.08f);
        }
        float blow = t / 8f; if (blow < 1) { m.wave(1.5f, -0.3f, 0, 1, 0, 0, 3.0f, blow, PINK); }
    }

    /** Counting Sheep: numbered sheep spring over a toy fence one after another, one, two, three, and pile onto their foe. */
    private void counting(MagicMesh m, float t, float dur, float len) {
        float end = Math.max(2.5f, len), flight = Math.min(dur - 7, 2 + end * 0.5f), gone = 1 - smooth((t - dur + 4) / 4f);
        float fence = pop(t / 2.5f) * gone, fx = Math.min(3.2f, end * 0.45f);
        toy(m, FENCE, fx, -1.5f, 0, 0.11f * fence, FACE - 0.55f, 0, 0);
        for (int i = 0; i < 3; i++) {
            float u = clamp((t - i * 1.2f) / flight), lane = (i - 1) * 2.8f * (1 - u * u * u * 0.75f), x = 1.8f + (end - 1.8f) * u, y = -1.0f + 0.3f * u + sin(u * PI) * (1.6f + (i == 1 ? 1.5f : 0));
            float land = clamp((t - i * 1.2f - flight) / 5f), s = 0.088f * pop((t - i * 1.2f) / 2f) * (1 - smooth(land));
            if (s > 0.004f) {
                PaintFigure.rest(); float tuck = sin(u * PI) * 1.1f;
                PaintFigure.bend(2, -tuck, 0, 0); PaintFigure.bend(3, -tuck, 0, 0); PaintFigure.bend(4, tuck, 0, 0); PaintFigure.bend(5, tuck, 0, 0); PaintFigure.bend(1, 0.15f * sin(t + i), 0, 0);
                put(m, SHEEP[i], x, y, lane, s, PI / 2 + 0.25f * (i - 1) * (1 - u), -0.45f * cos(u * PI));
                digit(m, i + 1, x, y + 2.15f, lane, s * 1.4f, 1);
                glint(m, x - 0.7f, y + 0.4f, lane, 0.5f, PASTEL[i]);
            }
            if (u > 0.05f) {                                                                 // the hop it came by
                for (int k = 0; k <= 12; k++) { float v = Math.max(0, u - 0.55f * (1 - k / 12f)); m.point(1.8f + (end - 1.8f) * v, -1.0f + 0.3f * v + sin(v * PI) * (1.6f + (i == 1 ? 1.5f : 0)) + 0.45f, (i - 1) * 2.8f * (1 - v * v * v * 0.75f), 0.3f * k / 12f, alpha(PASTEL[i], k / 12f * gone * (1 - land))); }
                m.ribbon(RIBBON, false, 2, 0);
            }
            if (t > i * 1.2f && t < i * 1.2f + 9) mist(m, 1.8f, -1.1f, (i - 1) * 1.6f, 0.4f + 0.06f * (t - i * 1.2f), LILAC, 1 - (t - i * 1.2f) / 9f, i, t);
        }
        float go = t / 7f; if (go < 1) { m.wave(1.6f, -0.3f, 0, 1, 0, 0, 2.6f, go, LILAC); sparks(m, 1.6f, -0.2f, 0, 2.0f, go, 14, 7, WHITE, BUTTER); }
    }

    /** Lucid Step: a toy door swings open, cloud stepping stones run through the dream and a ring of stars greets the walker where she steps out. */
    private void lucid(MagicMesh m, float t, float dur, float len) {
        float gone = 1 - smooth((t - dur * 0.65f) / (dur * 0.35f)), open = ease((t - 1) / 6f);
        PaintFigure.rest(); PaintFigure.bend(1, 0, -1.9f * open, 0); PaintFigure.bend(2, 0, 1.9f * open, 0);
        put(m, DOOR, 1.7f, -1.5f, 0, 0.105f * pop(t / 3f) * gone, -PI / 2, 0);
        for (int i = 0; i < 7; i++) {
            float x = mix(2.3f, len, i / 6f), z = (i % 2 == 0 ? 0.55f : -0.55f), on = pop((t - i * 0.8f) / 3f) * gone;
            if (on <= 0.02f) continue;
            toy(m, CLOUD_FIG, x, -1.3f + 0.12f * sin(t * 0.3f + i), z, 0.05f * on, i * 1.3f, 0, 0);
            star(m, x, -0.55f + 0.2f * sin(t * 0.25f + i), -z * 2.6f, 0.032f * on, t, i);
        }
        for (int k = -1; k <= 1; k += 2) {
            for (int i = 0; i <= 20; i++) { float f = i / 20f, x = mix(1.7f, len, f * ease(t / 5f)); m.point(x, -0.5f + sin(f * 9 + t * 0.4f + k) * 0.45f, k * (1.35f + 0.25f * sin(f * 7 - t * 0.3f)), 0.2f * sin(PI * f), alpha(k < 0 ? SKYB : PINK, gone)); }
            m.ribbon(RIBBON, false, 4, -t * 0.1f);
        }
        float out = (t - 3) / 12f;
        if (out > 0 && out < 1) { m.wave(len, -1.4f, 0, 0, 1, 0, 3.0f, out, LILAC); m.wave(len, 0, 0, 1, 0, 0, 2.4f, out, BUTTER); sparks(m, len, 0, 0, 2.4f, out, 22, 9, WHITE, SKYB); }
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + t * 0.2f, on = span(t, 3, 7, dur * 0.65f, dur); star(m, len + cos(a) * 1.7f, -0.6f + 0.3f * sin(a * 2 + t * 0.2f), sin(a) * 1.7f, 0.04f * on, t, i); }
        toy(m, MOON_FIG, len, 1.0f, 0, 0.045f * span(t, 4, 9, dur * 0.7f, dur), FACE, 0, 0.15f * sin(t * 0.2f));
    }

    /** Nightmare Seed: a stitched plum seed with one open eye tumbles out, dragging thorny black and pink vines of bad dream behind it. */
    private void seed(MagicMesh m, float t, float dur, float len) {
        float x = 1.8f + (len - 1.8f) * clamp(t / dur), near = 1 - smooth((x - 2) / 5f), y = -0.2f * near, z = 1.7f * near, s = 0.21f * pop(t / 2.5f) * (1 - 0.4f * near) * (1 + 0.45f * clamp((x - 4) / 20f)), wide = s / 0.2f;
        PaintFigure.rest(); PaintFigure.bend(0, 0.2f * sin(t * 0.8f), 0, 0.35f * sin(t * 0.6f));
        put(m, SEED, x, y, z, s, FACE, 0);
        m.halo(x, y, z, 1.2f, 2.8f * wide, alpha(HOT, 0.75f));                                             // a sick pink glow and two thorn hoops, so the dark pod reads against the sky
        FlowSolids.hoop(m, x, y, z, 1, 0.25f * sin(t * 0.4f), 0, 2.1f * wide, 0.1f * wide, 0.1f * wide, t * 0.3f, 24, 0xFF3A0C50, HOT, 1);
        for (int i = 0; i < 8; i++) { float a = i * TAU / 8 - t * 0.35f, q = 2.1f * wide; crystal(m, x, y + sin(a) * q, z + cos(a) * q, -0.4f, sin(a) * 0.8f * wide, cos(a) * 0.8f * wide, 0.22f * wide, a, 0xFF5A1470, 0xFFFF9AD8, 1); }
        for (int k = 0; k < 4; k++) {
            for (int i = 0; i <= 14; i++) {
                float f = i / 14f, bx = Math.max(1.2f, x - 4.6f * (1 - f)), a = k * TAU / 4 + t * 0.45f - (1 - f) * 3.2f, r = 1.2f + 2.0f * sin(PI * f * 0.8f);
                m.point(bx, y + sin(a) * r * f, z + cos(a) * r * f, 0.02f + 0.52f * f, k % 2 == 0 ? HOT : 0xFF1C0828);
            }
            m.ribbon(RIBBON, false, 3, 0);
            for (int i = 1; i < 4; i++) { float f = i / 4f + 0.08f, bx = Math.max(1.2f, x - 4.6f * (1 - f)), a = k * TAU / 4 + t * 0.45f - (1 - f) * 3.2f, r = 1.2f + 2.0f * sin(PI * f * 0.8f);
                crystal(m, bx, y + sin(a) * r * f, z + cos(a) * r * f, -0.3f, sin(a) * 0.8f, cos(a) * 0.8f, 0.27f, a, 0xFF3A0C50, HOT, 1); }
        }
        for (int i = 1; i <= 7; i++) { float bx = x - i * 1.25f; if (bx < 1.6f) break; FlowSoft.puff(m, bx, y + 0.3f * sin(i * 2.6f + t * 0.3f), z + 0.35f * cos(i * 2.2f + t * 0.2f), 1.3f * (1 - i / 9f), 0xFF160620, 0xFF6A2C90, 0.9f * (1 - i / 9f), i, t); }
        glint(m, x - 0.4f, y + 1.0f, z + 0.6f, 0.5f * pop(t / 3f), HOT);
        float go = t / 6f; if (go < 1) { m.wave(1.6f, -0.2f, 0, 1, 0, 0, 3.0f, go, HOT); sparks(m, 1.8f, -0.2f, 0, 2.8f, go, 18, 7, 0xFFFFC0E8, PLUM); }
    }

    // ------------------------------------------------------------------ zones
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        FlowSoft.floor = 0;
        switch (spell) {
            case 1 -> sweets(m, t, dur, r);
            case 2, 3 -> { if (dur > 31) Sky.world(m, t, dur, r, spell - 2); else Sky.drag(m, t, dur, Math.max(6, r)); }
            case 4 -> { if (r < 1.2f || !Sky.imagine(m, t, dur, r, tint & 0xFFFFFF)) imagine(m, t, dur, r); }      // the single stars that fall, fire, ice and cage stay as they were
            case 7 -> pillows(m, t, dur, r);
            case 9 -> catcher(m, t, dur, r);
            case 10 -> mindRead(m, t, dur, r);
            case 12 -> slumber(m, t, dur, r);
            case 13 -> garden(m, t, dur, r);
            case 14 -> sleepwalk(m, t, dur, r);
            case 15 -> eternal(m, t, dur, r);
            case 16 -> { if (dur > 90) nightmare(m, t, dur, r); else shatter(m, t, dur, r); }
            default -> { return false; }
        }
        return true;
    }

    /** Sweet Dream: wrapped sweets, macarons and cupcakes spiral up out of a candy striped ring and lollipops sprout round the sleepers. */
    private void sweets(MagicMesh m, float t, float dur, float r) {
        float gone = 1 - smooth((t - dur + 8) / 8f), grow = ease(t / 9f);
        ring(m, 0, 0.06f, 0, r * grow, 0.28f, PINK, t * 0.03f, gone);
        ring(m, 0, 0.08f, 0, r * grow * 0.55f, 0.18f, BUTTER, -t * 0.05f, gone);
        for (int k = 0; k < 4; k++) {                                                        // candy stripes winding up
            for (int i = 0; i <= 16; i++) { float f = i / 16f * ease(t / 14f), a = k * TAU / 4 + f * 1.5f + t * 0.06f, rr = r * (0.8f - 0.12f * f); m.point(cos(a) * rr, 0.15f + 3.4f * f * f, sin(a) * rr, 0.13f * sin(PI * clamp(i / 16f)), alpha(k % 2 == 0 ? PINK : WHITE, gone)); }
            m.ribbon(RIBBON, false, 3, -t * 0.08f);
        }
        for (int i = 0, n = m.some(12, 8); i < n; i++) {
            float a = -2.25f + i * 4.5f / (n - 1) + 0.12f * sin(t * 0.06f), rr = r * (i % 2 == 0 ? 0.85f : 0.62f), up = ease((t - i * 0.6f) / 16f), y = 0.7f + up * (1.2f + 1.6f * rnd(i, 3)) + 0.18f * sin(t * 0.2f + i);
            float s = (i % 4 == 3 ? 0.075f : 0.095f) * pop((t - i * 0.6f) / 6f) * gone;
            PaintFigure.rest(); PaintFigure.bend(0, 0.2f * sin(t * 0.12f + i), t * 0.09f + i, 0.35f * sin(t * 0.1f + i * 2));
            put(m, SWEET[i % 4], cos(a) * rr, y, sin(a) * rr, s, FACE, 0);
            if (i % 2 == 0) glint(m, cos(a) * rr, y + 0.75f, sin(a) * rr, 0.45f * span(t, 8, 12, dur - 8, dur), WHITE);
        }
        for (int i = 0; i < 6; i++) { float a = -1.9f + i * 0.76f; toy(m, LOLLY[i % 2], cos(a) * r * 0.95f, 0, sin(a) * r * 0.95f, 0.11f * pop((t - 2 - i) / 8f) * gone, FACE + 0.3f * sin(t * 0.1f + i), 0, 0.14f * sin(t * 0.16f + i * 1.7f)); }
        for (int i = 0, n = m.some(26, 10); i < n; i++) { float f = frac(t * 0.035f + rnd(i, 4)), a = i * 2.39996f, rr = 1.2f + (r - 1.5f) * rnd(i, 8); glint(m, cos(a) * rr, 0.2f + 2.6f * f, sin(a) * rr, 0.2f * sin(PI * f) * gone, i % 3 == 0 ? PINK : i % 3 == 1 ? MINT : BUTTER); }
    }

    private static float atan(float x, float z) { return (float) Math.atan2(x, z); }

    /** Imagination Manifestation: the thing that was imagined, chosen by the colour it was sent in. */
    private void imagine(MagicMesh m, float t, float dur, float r) {
        int c = tint & 0xFFFFFF;
        float gone = 1 - smooth((t - dur + 9) / 9f);
        switch (c) {
            case 0xE8B890 -> teddy(m, t, dur);
            case 0xFFD6A0 -> feast(m, t, dur);
            case 0xFF9A50 -> candles(m, t, dur);
            case 0xB8F0FF -> iceJail(m, t, dur);
            case 0xE0E0F0 -> birdCage(m, t, dur);
            case 0xFFF0A0 -> { if (r < 1.2f) fallingStar(m, t, dur); else starSky(m, t, dur); }
            case 0xFFB8E0 -> candyWall(m, t, dur);
            default -> lullaby(m, t, dur);
        }
        float flash = t / 9f;
        if (flash < 1 && !(c == 0xFFF0A0 && r < 1.2f)) { m.wave(0, 0.1f, 0, 0, 1, 0, Math.max(2.6f, r * 1.5f), flash, (tint | 0xFF000000)); sparks(m, 0, 1.2f, 0, 3.0f, flash, 20, 11, WHITE, tint | 0xFF000000); }
        for (int i = 0; i < 5; i++) { float u = (t - dur + 12) / 12f; if (u > 0) glint(m, cos(i * 2.4f) * 2.2f, 0.6f + i * 0.5f + u, sin(i * 2.4f) * 2.2f, 0.6f * sin(PI * clamp(u)), WHITE); }
    }

    private void teddy(MagicMesh m, float t, float dur) {
        float fall = clamp(t / 4f), y = 9 * (1 - fall * fall), squash = span(t, 3.5f, 5, 5.5f, 10), away = smooth((t - dur + 8) / 8f);
        PaintFigure.rest(); PaintFigure.bend(1, 0.12f * sin(t * 0.3f), 0, 0.1f * sin(t * 0.21f)); PaintFigure.bend(2, 0, 0, 0.9f * squash + 0.2f * sin(t * 0.3f)); PaintFigure.bend(3, 0, 0, -0.9f * squash - 0.2f * sin(t * 0.3f));
        put(m, BEAR, 0, y - 0.2f * squash, 0, (0.215f + 0.02f * squash) * (1 - away), FACE, 0);
        float e = (t - 4) / 12f;
        if (e > 0 && e < 1) { for (int i = 0, n = m.some(14, 8); i < n; i++) { float a = i * TAU / n; mist(m, cos(a) * (1.6f + 3.2f * ease(e)), 0.4f, sin(a) * (1.6f + 3.2f * ease(e)), 0.55f + e, LILAC, 1 - e, i, t); } feathers(m, 0, 1.5f, 0, 4.5f, e, 18, 3); }
        for (int i = 0; i < 4; i++) { float a = i * TAU / 4 + t * 0.15f; star(m, cos(a) * 2.6f, 6.6f + 0.3f * sin(t * 0.3f + i), sin(a) * 2.6f, 0.07f * span(t, 5, 8, dur - 9, dur - 3), t, i); }
    }

    private void feast(MagicMesh m, float t, float dur) {
        float away = smooth((t - dur + 7) / 7f);
        toy(m, CAKE, 0, 0, 0, 0.16f * pop(t / 7f) * (1 - away), t * 0.06f, 0, 0);
        for (int i = 0; i < 8; i++) {
            float a = i * TAU / 8 + t * 0.09f, u = ease((t - 2 - i * 0.5f) / 9f), y = 0.5f + 2.2f * sin(PI * clamp(u * 0.75f)) + 0.15f * sin(t * 0.25f + i);
            PaintFigure.rest(); PaintFigure.bend(0, 0.25f * sin(t * 0.1f + i), t * 0.08f + i, 0); put(m, SWEET[i % 4], cos(a) * 2.6f * u, y, sin(a) * 2.6f * u, 0.052f * u * (1 - away), FACE, 0);
        }
        for (int i = 0; i < 4; i++) { float x = i < 2 ? 0.3f : -0.3f, z = i % 2 == 0 ? 0.3f : -0.3f; FlowSolids.sparks(m, x, 3.6f, z, 0.6f, frac((t - 6) / 10f + i * 0.25f), 4, i, WHITE, BUTTER); }
        ring(m, 0, 0.07f, 0, 2.6f * ease(t / 8f), 0.22f, BUTTER, t * 0.05f, 1 - away);
    }

    private void candles(MagicMesh m, float t, float dur) {
        float away = smooth((t - dur + 8) / 8f);
        for (int i = 0; i < 8; i++) {
            float a = i * TAU / 8, x = cos(a) * 2.0f, z = sin(a) * 2.0f, up = pop((t - i * 0.4f) / 5f) * (1 - away);
            toy(m, LOLLY[2], x, 0, z, 0.03f * up, atan(z, -x), 0, 0);
            FlowParts.tongue(m, x, z, (3.0f + 0.8f * rnd(i, 3)) * up, 0.7f * up, t, i, 0xFFE83A70, 0xFFFFB040);
        }
        ring(m, 0, 0.07f, 0, 2.0f * ease(t / 6f), 0.3f, 0xFFFF7A40, t * 0.1f, 1 - away);
        sparks(m, 0, 1.0f, 0, 2.6f, frac(t / 14f), 14, 6, BUTTER, HOT);
    }

    private void iceJail(MagicMesh m, float t, float dur) {
        float away = smooth((t - dur + 8) / 8f), up = pop(t / 6f) * (1 - away);
        for (int i = 0, n = m.some(14, 9); i < n; i++) {
            float a = i * TAU / n, h = (3.8f + 1.5f * rnd(i, 4)) * up, rr = 1.8f;
            crystal(m, cos(a) * rr, 0, sin(a) * rr, -cos(a) * 0.7f * up, h, -sin(a) * 0.7f * up, 0.48f * up, a, 0xFF4A8AD8, 0xFFE8FBFF, 0.95f);
            if (i % 2 == 0) crystal(m, cos(a) * 2.2f, 0, sin(a) * 2.2f, cos(a) * 0.5f, 1.2f * up, sin(a) * 0.5f, 0.2f * up, a, 0xFF7A6AD8, 0xFFFFD8F4, 0.95f);
        }
        for (int i = 0; i < 10; i++) { float f = frac(t * 0.04f + i * 0.1f), a = i * 2.4f; glint(m, cos(a) * 1.8f, 3.8f - 3.4f * f, sin(a) * 1.8f, 0.3f * up, WHITE); }
    }

    private void birdCage(MagicMesh m, float t, float dur) {
        float fall = clamp(t / 4f), y = 6 * (1 - fall * fall), away = smooth((t - dur + 7) / 7f), rock = 0.16f * sin(t * 0.9f) * Math.max(0, 1 - (t - 4) / 12f) * fall;
        toy(m, CAGE, 0, y, 0, 0.15f * (1 - away), t * 0.03f, 0, rock);
        ring(m, 0, 0.08f, 0, 1.9f, 0.2f, BUTTER, t * 0.08f, smooth((t - 3) / 2f) * (1 - away));
        for (int i = 0; i < 5; i++) { float a = i * TAU / 5 + t * 0.13f; glint(m, cos(a) * 2.1f, 1 + i * 0.7f + y, sin(a) * 2.1f, 0.5f * (1 - away), BUTTER); }
    }

    private void fallingStar(MagicMesh m, float t, float dur) {
        float f = clamp(t / 4f), y = 8 * (1 - f) + 0.6f, gone = 1 - smooth((t - dur * 0.6f) / (dur * 0.4f));
        if (f < 1) {
            star(m, 0, y, 0, 0.13f, t * 3, 0);
            for (int k = -1; k <= 1; k++) { m.point(k * 0.15f, y + 4.5f, k * 0.6f, 0.01f, alpha(PINK, 0)); m.point(k * 0.1f, y + 1.6f, k * 0.45f, 0.3f, alpha(k == 0 ? BUTTER : PINK, 1)); m.point(0, y, 0, 0.45f, alpha(WHITE, 0.9f)); m.ribbon(RIBBON, false, 1, 0); }
            return;
        }
        float e = (t - 4) / 11f;
        if (e < 1) { m.wave(0, 0.1f, 0, 0, 1, 0, 2.6f, e, BUTTER); sparks(m, 0, 0.6f, 0, 2.4f, e, 20, 5, WHITE, HOT); for (int i = 0; i < 5; i++) { float a = i * TAU / 5 + 1; star(m, cos(a) * 2.2f * ease(e), 0.4f + 2.2f * sin(PI * e), sin(a) * 2.2f * ease(e), 0.05f * (1 - e), t, i); } }
        star(m, 0, 0.6f, 0, 0.17f * gone, t * 0.3f, 1);
        if (e < 0.6f) { m.point(0, 6.5f, 0, 0.02f, alpha(BUTTER, 0)); m.point(0, 0.2f, 0, 0.55f * (1 - e / 0.6f), alpha(WHITE, 1 - e / 0.6f)); m.ribbon(RIBBON, false, 1, 0); }
    }

    private void starSky(MagicMesh m, float t, float dur) {
        float away = smooth((t - dur + 9) / 9f);
        for (int i = 0; i < 9; i++) { float a = i * TAU / 9 + t * 0.07f, rr = i % 2 == 0 ? 4.2f : 2.2f, up = pop((t - i * 0.5f) / 6f) * (1 - away); star(m, cos(a) * rr, 4.2f + (i % 3) * 0.6f, sin(a) * rr, (i % 3 == 0 ? 0.14f : 0.09f) * up, t, i); glint(m, cos(a) * rr, 4.2f + (i % 3) * 0.6f, sin(a) * rr, 0.9f * up, BUTTER); }
        for (int i = 0; i < 3; i++) mist(m, (i - 1) * 2.0f, 5.4f, 0.4f * i, 1.4f * ease(t / 8f), NIGHT, 0.95f * (1 - away), i, t);
    }

    private void candyWall(MagicMesh m, float t, float dur) {
        float away = smooth((t - dur + 8) / 8f);
        for (int i = -3; i <= 3; i++) {
            float z = i * 1.4f, up = pop((t - Math.abs(i) * 1.2f) / 6f) * (1 - away);
            toy(m, LOLLY[(i & 1) == 0 ? 2 : i > 0 ? 0 : 1], 0, 0, z, 0.13f * up, -PI / 2, 0, 0.08f * sin(t * 0.3f + i));
            if ((i & 1) != 0) { PaintFigure.rest(); PaintFigure.bend(0, t * 0.08f, t * 0.1f + i, 0); put(m, SWEET[(i + 3) % 3], -0.4f, 0.5f + 0.3f * sin(t * 0.2f + i), z, 0.065f * up, FACE, 0); }
        }
        for (int k = 0; k < 2; k++) { for (int i = 0; i <= 14; i++) { float z = -4.6f + i * 9.2f / 14; m.point(0, 0.7f + k * 1.1f + 0.3f * sin(z * 2 + t * 0.3f + k * 3), z, 0.22f, alpha(k == 0 ? PINK : WHITE, 1 - away)); } m.ribbon(RIBBON, false, 5, -t * 0.08f); }
    }

    private void lullaby(MagicMesh m, float t, float dur) {
        float away = smooth((t - dur + 9) / 9f), down = ease(t / 10f);
        toy(m, MOON_FIG, 0, 2.6f + 3 * (1 - down), 0, 0.13f * pop(t / 7f) * (1 - away), FACE, 0, 0.18f * sin(t * 0.14f));
        for (int i = 0; i < 7; i++) {
            float f = frac(t / 26f + i / 7f), a = i * TAU / 7 + t * 0.05f;
            toy(m, i % 3 == 0 ? ZED : NOTE, cos(a) * (1.4f + 1.6f * f), 0.3f + 2.8f * f, sin(a) * (1.4f + 1.6f * f), 0.09f * sin(PI * f) * (1 - away), FACE, 0, 0.35f * sin(t * 0.2f + i));
        }
        for (int i = 0; i < 3; i++) { float f = frac(t / 18f + i / 3f); ring(m, 0, 0.1f, 0, 3.4f * f, 0.36f, i == 0 ? LILAC : i == 1 ? SKYB : PINK, 0, (1 - f) * (1 - away)); }
    }

    /** Pillow Burst: a great pillow bursts at your feet, smaller ones fly off in a ring with feathers and stars. */
    private void pillows(MagicMesh m, float t, float dur, float r) {
        float gone = 1 - smooth((t - dur + 7) / 7f), e = t / dur;
        for (int i = 0, n = m.some(9, 7); i < n; i++) {
            float a = i * TAU / n + 0.35f, u = ease((t - 0.5f) / 11f), rr = 1.1f + (r - 0.9f) * u, y = 0.3f + 0.75f * sin(PI * clamp((t - 0.5f) / 14f));
            float s = 0.052f * pop(t / 3f) * gone;
            PaintFigure.rest(); PaintFigure.bend(0, 1.2f * sin(i * 2.2f) * u, i * 1.7f + u * 3, 0.9f * cos(i * 1.9f) * u);
            put(m, PILLOW[i % 3], cos(a) * rr, y, sin(a) * rr, s, FACE, 0);
            for (int k = 0; k <= 8; k++) { float f = k / 8f, q = 0.5f + (rr - 0.5f) * f; m.point(cos(a) * q, 0.12f + y * f * f, sin(a) * q, 0.05f + 0.3f * f, alpha(i % 2 == 0 ? WHITE : PINK, f * (1 - smooth((t - 9) / 8f)))); }
            m.ribbon(RIBBON, false, 1, 0);
        }
        float big = 1 - smooth((t - 3) / 4f);
        if (big > 0.02f) toy(m, PILLOW[0], 0, 0.25f, 0, 0.11f * pop(t / 2f) * big, t * 0.2f, 0, 0);
        float boom = (t - 1) / 11f;
        if (boom > 0 && boom < 1) { m.wave(0, 0.1f, 0, 0, 1, 0, r * 1.15f, boom, WHITE); m.wave(0, 0.5f, 0, 0, 1, 0, r, boom * 0.85f, PINK); }
        for (int i = 0, n = m.some(12, 6); i < n && boom > 0; i++) { float a = i * TAU / n, rr = 1.0f + (r - 1) * ease(e * 1.6f); mist(m, cos(a) * rr, 0.3f, sin(a) * rr, 0.4f + 0.5f * e, LILAC, gone * 0.9f * (1 - e), i, t); }
        feathers(m, 0, 0.7f, 0, r * 1.25f, t / dur, 46, 7);
        for (int i = 0; i < 8; i++) { float a = i * TAU / 8, rr = r * ease(t / 13f); star(m, cos(a) * rr, 0.45f + 0.5f * sin(PI * clamp(t / 16f)), sin(a) * rr, 0.03f * pop(t / 4f) * gone, t * 2, i); }
    }

    /** Dreamcatcher Ward: a great woven hoop hangs over you with its feathers, a web spreads under everyone and bad dreams are drawn up into it, to come out as stars. */
    private void catcher(MagicMesh m, float t, float dur, float r) {
        float gone = 1 - smooth((t - dur + 10) / 10f), in = pop(t / 9f), x = 3.6f, y = 4.0f + 0.12f * sin(t * 0.09f), R = 2.1f * in * gone, turn = t * 0.025f;
        if (R > 0.1f) {
            hoop(m, x, y, 0, 1, 0, 0, R, 0.17f, 0.17f, turn, 20, 0xFF8A4A9C, 0xFFFFB8E0, 1);
            for (int k = 0; k < 8; k++) {                                                    // the web: chords from knot to knot, and a smaller turned one inside
                float a = k * TAU / 8 + turn, b = a + 3 * TAU / 8;
                m.point(x, y + sin(a) * R, cos(a) * R, 0.045f, WHITE); m.point(x, y + sin(b) * R, cos(b) * R, 0.045f, WHITE); m.ribbon(RIBBON, false, 3, 0);
                float a2 = -turn * 2 + k * TAU / 8, b2 = a2 + 2 * TAU / 8;
                m.point(x, y + sin(a2) * R * 0.5f, cos(a2) * R * 0.5f, 0.035f, SKYB); m.point(x, y + sin(b2) * R * 0.5f, cos(b2) * R * 0.5f, 0.035f, SKYB); m.ribbon(RIBBON, false, 2, 0);
                star(m, x, y + sin(a) * R, cos(a) * R, 0.022f * in * gone, t, k);
            }
            star(m, x - 0.1f, y, 0, 0.075f * in * gone, t, 2);
            for (int k = -2; k <= 2; k++) {                                                  // strings, beads and feathers
                float z = k * R * 0.42f, top = y - (float) Math.sqrt(Math.max(0, R * R - z * z)), sw = 0.2f * sin(t * 0.11f + k * 1.4f), low = top - (1.0f - 0.18f * Math.abs(k)) * in;
                m.point(x, top, z, 0.035f, BUTTER); m.point(x, low, z + sw, 0.035f, BUTTER); m.ribbon(RIBBON, false, 1, 0);
                m.point(x, low, z + sw, 0.03f, alpha(WHITE, gone)); m.point(x, low - 0.38f, z + sw * 1.5f, 0.22f * in, alpha(PASTEL[(k + 4) % 4], gone)); m.point(x, low - 0.85f, z + sw * 2.0f, 0.13f * in, alpha(PASTEL[(k + 4) % 4], gone)); m.point(x, low - 1.05f, z + sw * 2.2f, 0.01f, alpha(PLUM, gone)); m.ribbon(RIBBON, false, 1, 0);
            }
        }
        float web = r * ease(t / 14f);
        for (int k = 0; k < 10; k++) { float a = k * TAU / 10 + turn * 0.3f; m.point(0, 0.07f, 0, 0.05f, alpha(WHITE, gone)); m.point(cos(a) * web, 0.07f, sin(a) * web, 0.11f, alpha(LILAC, gone)); m.blade(RIBBON, false, 4, 0, -sin(a), 0.001f, cos(a)); }
        for (int c = 1; c <= 3; c++) { float rr = web * c / 3f; for (int k = 0; k <= 30; k++) { float a = k * TAU / 30 + turn * 0.3f, sag = 1 - 0.09f * Math.abs(sin(k * PI / 3)); m.point(cos(a) * rr * sag, 0.08f, sin(a) * rr * sag, c == 3 ? 0.22f : 0.09f, alpha(c == 3 ? PINK : WHITE, gone)); } m.ribbon(RIBBON, false, 8, turn); }
        for (int i = 0; i < 8; i++) {                                                        // the bad dreams, drawn up and turned
            float f = clamp((t - 4 - i * 2.6f) / 18f), a = i * 2.39996f + 0.5f; if (f <= 0 || f >= 1) continue;
            float sx = cos(a) * r * 0.75f, sz = sin(a) * r * 0.75f, u = f * f, px = mix(sx, x, u), py = mix(0.6f, y, u) + 1.2f * sin(PI * f), pz = mix(sz, 0, u);
            for (int k = 0; k <= 8; k++) { float v = Math.max(0, f - 0.3f * (1 - k / 8f)), q = v * v; m.point(mix(sx, x, q) + 0.2f * sin(k + t * 0.6f), mix(0.6f, y, q) + 1.2f * sin(PI * v), mix(sz, 0, q), 0.2f * k / 8f, alpha(f < 0.7f ? 0xFF2A0C3C : BUTTER, k / 8f)); }
            m.ribbon(RIBBON, false, 1, 0);
            if (f < 0.7f) { FlowSoft.puff(m, px, py, pz, 0.6f, 0xFF12041C, 0xFF5C2484, 1, i, t); glint(m, px - 0.3f, py + 0.1f, pz + 0.2f, 0.28f, HOT); }
            else { star(m, px, py, pz, 0.07f, t * 2, i); glint(m, px, py, pz, 0.8f, BUTTER); }
        }
        for (int i = 0, n = m.some(18, 8); i < n; i++) { float f = frac(t * 0.03f + rnd(i, 2)), a = i * 2.39996f, rr = 1.4f + (r - 2) * rnd(i, 3); glint(m, cos(a) * rr, 0.2f + 2.4f * f, sin(a) * rr, 0.24f * sin(PI * f) * gone, i % 2 == 0 ? SKYB : BUTTER); }
    }

    /** Mind Read: a great toy eye opens overhead, a ring of listening runs out over the field and thought clouds with their hidden wishes bob up everywhere. */
    private void mindRead(MagicMesh m, float t, float dur, float r) {
        float gone = 1 - smooth((t - dur + 8) / 8f), open = smooth((t - 4) / 7f) * (1 - smooth((t - dur + 9) / 6f)), x = 4.4f, y = 3.8f + 0.15f * sin(t * 0.12f);
        float s = 0.135f * pop(t / 6f) * gone;
        PaintFigure.rest(); lids(open);
        PaintFigure.bend(1, 0.12f * sin(t * 0.17f), 0.45f * sin(t * 0.23f) * open, 0);
        put(m, EYE, x, y, 0, s, -PI / 2, 0);
        m.halo(x, y, 0, 0.8f, 3.2f * open * gone, alpha(PLUM, 0.8f));
        for (int k = 0; k < 4; k++) { float f = frac(t / 16f + k * 0.25f); ring(m, 0, 0.12f + 0.02f * k, 0, r * f, 0.16f + 0.3f * (1 - f), k % 2 == 0 ? PINK : LILAC, k, (1 - f * f) * open); }
        for (int k = 0; k < 3; k++) { float f = frac(t / 14f + k / 3f); if (open > 0.1f) m.wave(x - 0.5f, y, 0, 1, -0.25f, 0, 1.6f + 3.4f * f, f, k == 1 ? SKYB : PINK); }
        for (int i = 0, n = m.some(8, 6); i < n; i++) {
            float a = -1.9f + i * 3.8f / Math.max(1, n - 1), rr = r * (0.45f + 0.35f * rnd(i, 4)), up = pop((t - 6 - i * 1.3f) / 6f) * gone;
            if (up <= 0.02f) continue;
            float px = cos(a) * rr, pz = sin(a) * rr, py = 2.6f + 0.25f * sin(t * 0.16f + i * 2) + rnd(i, 6);
            toy(m, CLOUD_FIG, px, py, pz, 0.085f * up, atan(-px, -pz), 0, 0.08f * sin(t * 0.1f + i));
            float fx = px - 0.5f * cos(a), fz = pz - 0.5f * sin(a);
            switch (i % 4) {
                case 0 -> star(m, fx, py + 0.1f, fz, 0.035f * up, t, i);
                case 1 -> { PaintFigure.rest(); put(m, SWEET[3], fx, py - 0.4f, fz, 0.035f * up, FACE, 0); }
                case 2 -> toy(m, MOON_FIG, fx, py - 0.6f, fz, 0.032f * up, atan(-px, -pz), 0, 0);
                default -> { PaintFigure.rest(); PaintFigure.bend(0, 0, 0, 0); put(m, SHEEP[0], fx, py - 0.55f, fz, 0.04f * up, atan(-px, -pz), 0); }
            }
            for (int k = 1; k <= 3; k++) m.sprite(SOFT, false, px * (1 - 0.05f * k), py - 0.5f - 0.42f * k, pz * (1 - 0.05f * k), 0.24f - 0.05f * k, 0, alpha(WHITE, up));
            m.point(x, y, 0, 0.02f, alpha(PINK, 0)); m.point((x + px) / 2, (y + py) / 2 + 1.0f * sin(t * 0.3f + i), pz / 2, 0.07f, alpha(PINK, 0.9f * open)); m.point(px, py, pz, 0.02f, alpha(PINK, 0)); m.ribbon(RIBBON, false, 3, -t * 0.1f);
        }
    }

    /** Slumber Field: a sea of sleeping mist with a great crescent moon in a nightcap rocking over it, pillows round its shore and a pulse every second. */
    private void slumber(MagicMesh m, float t, float dur, float r) {
        float in = ease(t / 12f), gone = 1 - smooth((t - dur + 12) / 12f);
        for (int i = 0, n = m.some(38, 18); i < n; i++) {
            float q = (float) Math.sqrt((i + 0.5f) / n), a = i * 2.39996f + t * 0.012f * (1.4f - q);
            mist(m, cos(a) * q * r * in, 0.35f + 0.15f * sin(t * 0.07f + i), sin(a) * q * r * in, 0.75f + 0.35f * rnd(i, 3), i % 3 == 0 ? PINK : i % 3 == 1 ? LILAC : SKYB, 0.92f * gone, i, t);
        }
        float rock = 0.22f * sin(t * 0.08f);
        toy(m, MOON_FIG, rock * 1.6f, 3.2f + 0.2f * sin(t * 0.06f) + 3 * (1 - in), 0, 0.18f * pop(t / 12f) * gone, -PI / 2 + 0.35f, 0, rock);
        for (int i = 0; i < 5; i++) {
            float a = i * TAU / 5 + 0.3f, x = cos(a) * r * 0.92f, z = sin(a) * r * 0.92f;
            toy(m, PILLOW[i % 3], x, 0.55f + 0.1f * sin(t * 0.09f + i), z, 0.095f * pop((t - 3 - i) / 8f) * gone, atan(-x, -z), 0.1f, 0.12f * sin(i * 2.1f));
        }
        for (int i = 0; i < 7; i++) {
            float f = frac(t / 34f + i / 7f), a = i * 2.39996f, rr = r * (0.3f + 0.6f * rnd(i, 5));
            zed(m, cos(a) * rr, 0.8f + 2.6f * f, sin(a) * rr, (0.06f + 0.05f * f) * sin(PI * f) * gone, t, i);
        }
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + t * 0.015f, x = cos(a) * r * 0.65f, z = sin(a) * r * 0.65f, y = 3.6f + 0.5f * sin(t * 0.1f + i * 2);
            m.point(x, y + 1.8f, z, 0.025f, alpha(BUTTER, 0)); m.point(x, y, z, 0.025f, alpha(BUTTER, gone * in)); m.ribbon(RIBBON, false, 1, 0); star(m, x, y, z, 0.04f * in * gone, t * 0.5f, i); }
        float beat = frac(t / 20f);
        if (t < dur - 6) { ring(m, 0, 0.9f, 0, r * ease(beat), 0.34f * (1 - beat) + 0.08f, LILAC, t * 0.05f, 1 - beat); }
        ring(m, 0, 0.09f, 0, r * in, 0.25f, PINK, -t * 0.02f, gone);
    }

    /** Pastel Garden: lollipop trees and candy canes wall it in, flowers with sleeping faces, mushrooms and cupcakes bloom, and sweet motes rise to mend. */
    private void garden(MagicMesh m, float t, float dur, float r) {
        float gone = 1 - smooth((t - dur + 10) / 10f);
        ring(m, 0, 0.06f, 0, r * ease(t / 10f), 0.4f, MINT, t * 0.02f, gone);
        ring(m, 0, 0.08f, 0, r * ease(t / 10f) * 0.9f, 0.18f, PINK, -t * 0.03f, gone);
        for (int i = 0; i < 8; i++) {
            float a = i * TAU / 8 + 0.4f, up = pop((t - i * 0.7f) / 9f) * gone;
            toy(m, LOLLY[i % 3], cos(a) * r * 0.93f, 0, sin(a) * r * 0.93f, (i % 3 == 2 ? 0.12f : 0.1f) * up, i % 3 == 2 ? FACE + (i % 2) * PI : FACE, 0, 0.09f * sin(t * 0.09f + i * 1.3f));
        }
        for (int i = 0, n = m.some(9, 7); i < n; i++) {
            float a = i * 2.39996f + 0.9f, rr = r * (0.34f + 0.5f * frac(i * 0.618f)), up = pop((t - 3 - i * 0.8f) / 8f) * gone, x = cos(a) * rr, z = sin(a) * rr;
            if (up <= 0.02f) continue;
            if (i % 3 == 2) toy(m, SHROOM, x, 0, z, 0.095f * up, FACE, 0, 0.06f * sin(t * 0.14f + i));
            else { PaintFigure.rest(); PaintFigure.bend(1, 0.15f * sin(t * 0.12f + i), 0, 0.22f * sin(t * 0.15f + i * 2)); put(m, FLOWER[i % 3], x, 0, z, 0.105f * up, FACE, 0); }
        }
        for (int i = 0; i < 3; i++) { float a = i * TAU / 3 + 0.1f; toy(m, SWEET[3], cos(a) * r * 0.62f, 0, sin(a) * r * 0.62f, 0.085f * pop((t - 8 - i * 3) / 8f) * gone, t * 0.02f + i, 0, 0); }
        for (int i = 0, n = m.some(24, 10); i < n; i++) {
            float f = frac(t * 0.028f + rnd(i, 4)), a = i * 2.39996f + f, rr = r * (0.2f + 0.7f * rnd(i, 8)), x = cos(a) * rr, z = sin(a) * rr, y = 0.3f + 2.8f * f, s = 0.14f * sin(PI * f) * gone;
            if (i % 2 == 0) { m.point(x - s * 1.4f, y, z, s * 0.45f, MINT); m.point(x + s * 1.4f, y, z, s * 0.45f, MINT); m.ribbon(RIBBON, false, 1, 0); m.point(x, y - s * 1.4f, z, s * 0.45f, WHITE); m.point(x, y + s * 1.4f, z, s * 0.45f, WHITE); m.ribbon(RIBBON, false, 1, 0); }
            else glint(m, x, y, z, s * 2, i % 4 == 1 ? PINK : BUTTER);
        }
        for (int k = 0; k < 3; k++) { float f = frac(t / 20f + k / 3f); ring(m, 0, 0.3f + 1.4f * f, 0, r * 0.75f * (1 - 0.2f * f), 0.1f, k == 0 ? MINT : k == 1 ? WHITE : PINK, f, sin(PI * f) * gone * 0.8f); }
    }

    /** Sleepwalker: sleepy doubles of you in nightgowns wander off every way with their arms out, and you are lost among them. */
    private void sleepwalk(MagicMesh m, float t, float dur, float r) {
        float gone = 1 - smooth((t - dur + 10) / 10f);
        for (int i = 0; i < 4; i++) {                                                        // none straight ahead or behind: the eyes stay free
            float a = (i - 1.5f) * 1.15f, u = ease(t / (dur * 0.9f)), d = 1.6f + u * (1.2f + 1.0f * (i % 2)), x = cos(a) * d, z = sin(a) * d, step = sin(t * 0.55f + i * 1.7f);
            float s = 0.066f * pop((t - i * 0.5f) / 4f) * gone;
            PaintFigure.rest(); PaintFigure.bend(0, 0.05f, 0, 0.09f * step); PaintFigure.bend(1, 0.18f, 0, 0.2f * sin(t * 0.13f + i)); PaintFigure.bend(2, 0.55f * step, 0, 0); PaintFigure.bend(3, -0.55f * step, 0, 0);
            put(m, WALKER, x, 0.05f + 0.08f * Math.abs(step), z, s, PI / 2 - a, 0);
            mist(m, x, 0.2f, z, 0.65f, i % 2 == 0 ? LILAC : SKYB, 0.95f * gone, i, t);
            for (int k = 1; k <= 4; k++) { float back = d - k * 0.75f; if (back < 0.6f) break; float bz = (k % 2 == 0 ? 0.22f : -0.22f); float px = cos(a) * back - sin(a) * bz, pz = sin(a) * back + cos(a) * bz;
                m.point(px - cos(a) * 0.2f, 0.06f, pz - sin(a) * 0.2f, 0.11f, alpha(LILAC, gone * (1 - k / 5f))); m.point(px + cos(a) * 0.2f, 0.06f, pz + sin(a) * 0.2f, 0.15f, alpha(WHITE, gone * (1 - k / 5f))); m.blade(RIBBON, false, 1, 0, -sin(a), 0.001f, cos(a)); }
            float f = frac(t / 18f + i * 0.21f); zed(m, x, 2.4f + 0.9f * f, z, 0.04f * sin(PI * f) * gone, t, i);
        }
        float e = t / 14f;
        if (e < 1) { for (int i = 0, n = m.some(9, 6); i < n; i++) { float a = i * TAU / n; mist(m, cos(a) * (1.5f + 1.4f * e), 0.3f + 0.3f * e, sin(a) * (1.5f + 1.4f * e), 0.75f, PASTEL[i % 3], (1 - e), i, t); } m.wave(0, 0.1f, 0, 0, 1, 0, 3.4f, e, LILAC); }
        ring(m, 0, 0.07f, 0, 1.2f + 2.4f * ease(t / dur), 0.14f, SKYB, -t * 0.03f, gone * 0.9f);
        toy(m, MOON_FIG, 3.4f, 2.8f + 0.2f * sin(t * 0.2f), 0, 0.05f * pop(t / 8f) * gone, -PI / 2 + 0.3f, 0, 0.18f * sin(t * 0.1f));
    }

    /** Eternal Slumber: a sleeping witch as tall as a house rises beyond the field, night closes over everyone and great pillows and stars drop on all of them. */
    private void eternal(MagicMesh m, float t, float dur, float r) {
        float gone = 1 - smooth((t - dur + 12) / 12f), rise = ease(t / 14f), x = r * 0.95f;
        float nod = 0.12f * sin(t * 0.09f) + 0.1f;
        PaintFigure.rest(); PaintFigure.bend(1, nod * 0.6f, 0, 0.09f * sin(t * 0.06f)); PaintFigure.bend(2, -0.05f, 0, -0.06f);
        put(m, WITCH, x, -6 * (1 - rise), 0, 0.15f * gone + 0.02f, -PI / 2, 0);
        for (int i = 0; i < 7; i++) { float z = (i - 3) * 1.65f; mist(m, x + 0.6f - 0.8f * (1 - Math.abs(i - 3) / 3f), 0.7f, z, 1.7f * rise, i % 2 == 0 ? NIGHT : LILAC, 0.96f * gone, i, t * 0.5f); }
        float shut = smooth((t - 4) / 16f);                                                  // the night drawn down over the field like bed curtains
        for (int i = 0; i < 10; i++) {
            float a0 = -2.6f + i * 0.52f, a1 = a0 + 0.52f, high = mix(10.5f, 6.6f, shut) + 0.25f * sin(t * 0.08f + i);
            for (int j = 0; j <= 4; j++) { float f = j / 4f, a = mix(a0, a1, f), sag = sin(PI * f); m.point(cos(a) * r, high - 1.5f * sag, sin(a) * r, 0.1f + 0.32f * sag, alpha(i % 2 == 0 ? 0xFF33247E : 0xFF6A3CA8, gone)); }
            m.ribbon(RIBBON, false, 2, 0);
            mist(m, cos(a0) * r, high + 0.15f, sin(a0) * r, 0.9f, NIGHT, gone, i + 9, t * 0.4f);
            m.point(cos(a0) * r, high, sin(a0) * r, 0.05f, alpha(BUTTER, gone)); m.point(cos(a0) * r, high - 1.3f, sin(a0) * r, 0.05f, alpha(BUTTER, gone)); m.ribbon(RIBBON, false, 1, 0);
            glint(m, cos(a0) * r, high - 1.5f, sin(a0) * r, 0.5f * gone * shut, BUTTER);
        }
        for (int i = 0, n = m.some(8, 6); i < n; i++) {                                     // a pillow on every side
            float a = i * TAU / n + 0.4f, rr = r * (i % 2 == 0 ? 0.82f : 0.55f), at = 3 + (i % 5) * 1.6f, f = clamp((t - at) / 6f), px = cos(a) * rr, pz = sin(a) * rr, y = mix(7.5f, 0.45f, f * f);
            if (t < at) continue;
            toy(m, PILLOW[i % 3], px, y, pz, 0.095f * gone, i * 1.3f, 0.3f * (1 - f), 0.6f * (1 - f) * sin(i * 2f));
            float e = (t - at - 6) / 10f;
            if (e > 0 && e < 1) { m.wave(px, 0.1f, pz, 0, 1, 0, 2.2f, e, LILAC); feathers(m, px, 0.8f, pz, 1.8f, e, 5, i); }
            else if (f < 1) { m.point(px, y + 3.2f, pz, 0.03f, alpha(WHITE, 0)); m.point(px, y, pz, 0.4f, alpha(LILAC, 0.9f)); m.ribbon(RIBBON, false, 1, 0); }
        }
        for (int i = 0; i < 6; i++) { float f = frac(t / 30f + i / 6f), side = i % 2 == 0 ? 1 : -1; zed(m, x - 1.5f - 1.5f * f, 3.6f + 5.0f * f, side * (2.4f + 2.6f * f) + 0.3f * i * side * 0.3f, (0.05f + 0.1f * f) * sin(PI * f) * gone * rise, t, i); }
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + t * 0.012f, rr = r * (i % 2 == 0 ? 0.95f : 0.7f), y = 5.0f + 1.6f * rnd(i, 3) + 0.3f * sin(t * 0.12f + i), up = pop((t - i * 0.6f) / 7f) * gone; star(m, cos(a) * rr, y, sin(a) * rr, 0.07f * up, t * 0.5f, i); glint(m, cos(a) * rr, y, sin(a) * rr, 0.8f * up * (0.6f + 0.4f * sin(t * 0.2f + i)), BUTTER); }
        for (int k = 0; k < 2; k++) { float e = (t - 2 - k * 7) / 20f; if (e > 0 && e < 1) m.wave(0, 0.15f + k * 0.1f, 0, 0, 1, 0, r * 1.1f, e, k == 0 ? LILAC : PINK); }
        ring(m, 0, 0.08f, 0, r * ease(t / 16f), 0.5f, 0xFF4A2C9C, t * 0.02f, gone);
    }

    // ------------------------------------------------------------------ bursts
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        FlowSoft.floor = -1;
        switch (spell) {
            case 2, 3 -> {
                if (p > 5) shatter(m, t, dur, p);
                else if (p < 0.9f) twinkle(m, t, dur);
                else if ((tint & 0xFFFFFF) == 0xFF7AC8) breaking(m, t, dur);
                else if (spell == 2) pillowSwallow(m, t, dur);
                else Sky.taken(m, t, dur);
            }
            case 6 -> woolHit(m, t, dur, p);
            case 11 -> bloom(m, t, dur, p);
            default -> { return false; }
        }
        return true;
    }

    /** Pulled into Dream World: little pillows and stars wind round the dreamer and close over it. */
    private void pillowSwallow(MagicMesh m, float t, float dur) {
        float shut = smooth((t - dur * 0.55f) / (dur * 0.45f)), in = pop(t / 6f);
        for (int i = 0; i < 6; i++) {
            float a = i * TAU / 6 + t * 0.32f, rr = 2.4f * (1 - shut) + 0.3f, y = -0.7f + i * 0.35f + 1.2f * shut;
            toy(m, PILLOW[2], cos(a) * rr, y, sin(a) * rr, 0.072f * in * (1 - shut * 0.8f), -a, 0, 0.3f * sin(t * 0.2f + i));
            star(m, cos(a + 0.5f) * rr * 1.15f, y + 0.6f, sin(a + 0.5f) * rr * 1.15f, 0.065f * in * (1 - shut), t, i);
        }
        for (int k = 0; k < 3; k++) { for (int i = 0; i <= 18; i++) { float f = i / 18f, a = k * TAU / 3 + f * 5 + t * 0.3f, rr = (2.2f - 1.3f * f) * (1 - shut * 0.6f); m.point(cos(a) * rr, -1 + 3.4f * f * ease(t / 9f), sin(a) * rr, 0.24f * sin(PI * f), alpha(k == 0 ? SKYB : k == 1 ? LILAC : WHITE, 1 - shut)); } m.ribbon(RIBBON, false, 2, 0); }
        float e = (t - dur * 0.6f) / (dur * 0.4f); if (e > 0 && e < 1) { m.wave(0, 0.5f, 0, 0, 1, 0, 2.6f, e, SKYB); sparks(m, 0, 0.6f, 0, 2.4f, e, 16, 2, WHITE, LILAC); }
    }

    /** The dream's idle starlight: one star turns in a soft glow. */
    private void twinkle(MagicMesh m, float t, float dur) {
        float on = sin(PI * clamp(t / dur));
        star(m, 0, 1.2f + 0.8f * t / dur, 0, 0.07f * on, t, 0);
        for (int i = 0; i < 5; i++) { float a = i * TAU / 5 + t * 0.2f; glint(m, cos(a) * 1.1f, 1.2f + 0.5f * sin(a * 2), sin(a) * 1.1f, 0.35f * on, i % 2 == 0 ? SKYB : PINK); }
    }

    /** A mind giving way: the pink eye snaps wide, the air cracks round the head and pieces fall. */
    private void breaking(MagicMesh m, float t, float dur) {
        float away = smooth((t - dur + 8) / 8f), open = smooth(t / 4f);
        PaintFigure.rest(); lids(open); PaintFigure.bend(1, 0, 0.5f * sin(t * 1.7f), 0);
        put(m, EYE, 0, 2.7f, 0, 0.1f * pop(t / 4f) * (1 - away), FACE, 0);
        for (int i = 0; i < 9; i++) {
            float a = i * TAU / 9, e = ease(t / 9f);
            for (int k = 0; k <= 4; k++) { float f = k / 4f, rr = 0.7f + 3.0f * f * e, j = (k % 2 == 0 ? 0.22f : -0.22f) * (k > 0 ? 1 : 0); m.point(cos(a + j / rr) * rr, 0.6f + sin(a + j / rr) * rr * 0.8f, sin(j * 3) * 0.3f, 0.22f * (1 - f * 0.8f), alpha(i % 2 == 0 ? HOT : PLUM, 1 - away)); }
            m.ribbon(RIBBON, false, 1, 0);
            float d = 0.6f + 3.0f * ease(t / dur); crystal(m, cos(a) * d, 0.8f + sin(a * 2) - 2.2f * (t / dur) * (t / dur), sin(a) * d, 0.3f * cos(a + t * 0.3f), 0.45f, 0.3f * sin(a), 0.22f, t * 0.4f + i, 0xFF7A2A9C, 0xFFFFC8EC, 1 - away);
        }
        float e = t / 10f; if (e < 1) m.wave(0, -0.9f, 0, 0, 1, 0, 3.6f, e, HOT);
    }

    /** The dream breaks from inside: the painted dome cracks into great panes that fly out and fall, toys tumbling with them. */
    private void shatter(MagicMesh m, float t, float dur, float r) {
        float e = clamp(t / dur), out = 1 + 0.35f * ease(e), fade = 1 - smooth((e - 0.6f) / 0.4f);
        for (int i = 0, n = m.some(90, 44); i < n; i++) {
            float u = 0.04f + 0.92f * frac(i * 0.618034f), a = i * 2.39996f, q = (float) Math.sqrt(1 - u * u), x = cos(a) * q * r * out, z = sin(a) * q * r * out, y = Math.max(0.3f, u * r * 0.62f * out - 12 * e * e * (0.5f + rnd(i, 2)));
            float s = r * (0.09f + 0.1f * rnd(i, 3)) * fade, w = e * 6 * (rnd(i, 4) - 0.5f) + i;
            crystal(m, x, y, z, -sin(a) * s * cos(w), s * (0.6f + 0.6f * sin(w)), cos(a) * s * cos(w), s * 0.42f, w, blend(PASTEL[i % 4], 0xFF200850, 0.6f), blend(PASTEL[(i + 1) % 4], 0xFFFFFFFF, 0.25f), 0.97f * fade);
        }
        for (int k = 0; k < 10; k++) {                                                       // the cracks running up before it lets go
            float a = k * TAU / 10, on = 1 - smooth((t - 6) / 6f);
            for (int i = 0; i <= 10; i++) { float f = i / 10f * ease(t / 5f), g = f * 1.45f, j = (i % 2 == 0 ? 0.09f : -0.09f); m.point(cos(a + j) * cos(g) * r, 0.2f + sin(g) * r * 0.62f, sin(a + j) * cos(g) * r, r * 0.045f, alpha(i % 3 == 0 ? WHITE : 0xFF3A1470, on)); }
            m.ribbon(RIBBON, false, 3, 0);
        }
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + 0.5f, d = r * 0.3f + r * 0.5f * ease(e), y = Math.max(0.4f, 3 + 5 * sin(PI * e * 0.8f) - 6 * e * e); PaintFigure.rest(); PaintFigure.bend(0, e * 5 + i, e * 4, i); put(m, i % 2 == 0 ? PILLOW[i % 3] : SWEET[i % 4], cos(a) * d, y, sin(a) * d, 0.2f * fade, FACE, 0); }
        float boom = t / 16f; if (boom < 1) { m.wave(0, 0.2f, 0, 0, 1, 0, r * 1.2f, boom, WHITE); sparks(m, 0, 2, 0, r, boom, 30, 6, WHITE, HOT); }
    }

    /** Eternal Nightmare: the pastel sky opens over them all, then night runs into it, and eyes open in it, one after the other. When it breaks it is {@link #shatter}. */
    private void nightmare(MagicMesh m, float t, float dur, float r) {
        Sky.night = smooth((t - dur * 0.35f) / (dur * 0.45f)); Sky.world(m, t, dur + 12, r, 2); float night = Sky.night; Sky.night = 0;
        for (int i = 0; i < 5; i++) {
            float w = t - dur * 0.42f - i * dur * 0.07f, open = clamp(w / 7) * (1 - span(frac((t + i * 17) / 53f) * 53, 0, 2, 3, 6)), y = r * (0.36f + 0.14f * (i % 3)), a = i * 2.39996f + 0.4f, q = r * 0.78f, x = cos(a) * q, z = sin(a) * q; if (w <= 0) continue;
            PaintFigure.rest(); lids(open); PaintFigure.bend(1, 0, 0.25f * sin(t * 0.09f + i), 0); put(m, EYE, x, y, z, 0.15f * r / 18 * (1 + 0.5f * (i % 2)) * pop(w / 9), atan(-x, -z), 0.45f); m.sprite(SOFT, true, x * 1.02f, y, z * 1.02f, r * 0.20f, 0, alpha(HOT, 0.45f * night));
        }
        for (int k = 0; k < 7; k++) { float on = ease((t - dur * 0.72f - k * 2) / (dur * 0.2f)); if (on <= 0) continue; float a = k * TAU / 7 + 0.2f; for (int i = 0; i <= 12; i++) { float g = i / 12f * on * 1.4f, j = (i % 2 == 0 ? 0.07f : -0.07f) * (1 + rnd(i + k * 13, 9)); m.point(cos(a + j) * cos(g) * r * 1.15f, 0.3f + sin(g) * r * 1.05f, sin(a + j) * cos(g) * r * 1.15f, r * 0.022f, i % 3 == 0 ? WHITE : HOT); } m.ribbon(SOFT, true, 0, 0.5f); }      // it cracks before it goes
    }

    /** A sheep's hit: a bang of wool, stars circling its dizzy head and a Z. */
    private void woolHit(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), k = Math.max(0.8f, p) * 1.25f, away = smooth((e - 0.65f) / 0.35f), up = clamp(t / 13f);
        PaintFigure.rest(); PaintFigure.bend(2, -0.9f, 0, 0); PaintFigure.bend(3, -0.9f, 0, 0); PaintFigure.bend(4, 0.9f, 0, 0); PaintFigure.bend(5, 0.9f, 0, 0);
        put(m, SHEEP[1], -0.4f * up, 1.6f + 2.4f * sin(PI * up * 0.8f), 0.9f * up, 0.11f * k * (1 - smooth((t - 11) / 6f)), FACE, -up * TAU);
        for (int i = 0, n = m.some(11, 6); i < n; i++) { float a = i * 2.39996f, u = way(i, n, 1), q = (float) Math.sqrt(Math.max(0, 1 - u * u)), d = 1.5f * k * ease(e * 2); FlowSoft.puff(m, cos(a) * q * d, 0.1f + Math.max(-0.5f, u * d * 0.7f), sin(a) * q * d, (0.55f + 0.4f * (1 - e)) * k, 0xFFB8A8E0, 0xFFFFFCFF, 1 - smooth((e - 0.35f) / 0.55f), i, t); }
        for (int i = 0; i < 4; i++) { float a = i * TAU / 4 + t * 0.45f; star(m, cos(a) * 1.9f * k, 2.1f + 0.15f * sin(a * 2), sin(a) * 1.9f * k, 0.044f * k * pop(t / 3f) * (1 - away), t, i); }
        ring(m, 0, 2.1f, 0, 1.9f * k * ease(e * 3), 0.09f, BUTTER, t * 0.3f, 1 - away);
        float boom = t / 9f; if (boom < 1) { m.wave(0, 0, 0, 1, 0, 0, 2.2f * k, boom, LILAC); m.wave(0, -0.9f, 0, 0, 1, 0, 2.0f * k, boom, WHITE); sparks(m, 0, 0.3f, 0, 2.3f * k, boom, 14, 2, WHITE, BUTTER); }
        zed(m, 0, 1.8f + e, 0, 0.055f * k * sin(PI * e), t, 1);
        feathers(m, 0, 0.5f, 0, 2.0f * k, e, 10, 5);
    }

    /** The bad dream blooms: a black flower with toothed petals gapes open round a great staring seed. */
    private void bloom(MagicMesh m, float t, float dur, float p) {
        float k = Math.max(0.9f, p) / 1.35f, open = ease(t / 6f), snap = span(t, dur - 8, dur - 5, dur, dur + 1), away = smooth((t - dur + 5) / 5f), ground = -1;
        for (int i = 0; i < 7; i++) {
            float a = i * TAU / 7, lean = mix(0.12f, 1.05f, open) - 0.8f * snap + 0.06f * sin(t * 0.5f + i);
            PaintFigure.rest(); put(m, PETAL, cos(a) * 0.5f * k, ground, sin(a) * 0.5f * k, 0.165f * k * pop(t / 4f) * (1 - away), PI / 2 - a, lean);
        }
        for (int i = 0; i < 7; i++) { float a = (i + 0.5f) * TAU / 7; PaintFigure.rest(); put(m, PETAL, cos(a) * 0.4f * k, ground, sin(a) * 0.4f * k, 0.085f * k * pop((t - 1) / 4f) * (1 - away), PI / 2 - a, mix(0.05f, 0.5f, open)); }
        PaintFigure.rest(); PaintFigure.bend(0, 0, 0.25f * sin(t * 0.6f), 0.1f * sin(t * 0.9f));
        put(m, SEED, 0, 0.9f * k + 0.6f * ease(t / dur), 0, 0.13f * k * pop((t - 2) / 4f) * (1 - away), FACE, 0);
        for (int i = 0, n = m.some(12, 7); i < n; i++) { float a = i * TAU / n + t * 0.05f, d = (0.6f + 2.4f * ease(t / 12f)) * k; FlowSoft.puff(m, cos(a) * d, ground + 0.3f, sin(a) * d, 0.75f * k, 0xFF100418, 0xFF5C2484, 0.92f * (1 - away), i, t); }
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + 0.4f, e = ease((t - i * 0.5f) / 9f);
            for (int j = 0; j <= 8; j++) { float f = j / 8f * e, d = (0.5f + 2.4f * f) * k; m.point(cos(a + 0.5f * sin(f * 6)) * d, ground + 0.1f + 2.9f * sin(PI * f * 0.9f) * (i % 2 == 0 ? 1 : 0.4f) * k, sin(a + 0.5f * sin(f * 6)) * d, 0.25f * (1 - j / 9f) * k, alpha(i % 2 == 0 ? 0xFF2A0838 : PLUM, 1 - away)); }
            m.ribbon(RIBBON, false, 2, 0); }
        float boom = t / 10f; if (boom < 1) { m.wave(0, ground + 0.1f, 0, 0, 1, 0, 3.0f * k, boom, HOT); sparks(m, 0, 0.3f, 0, 2.8f * k, boom, 22, 3, 0xFFFFC0E8, PLUM); }
    }

    /** The dream itself: a sleeper's own sky, pink and lilac with sparkles, and in it everything a child would dream of, far too big: a white bed, a teapot, sweets, books, doors without a house. */
    static final class Sky {
        static final int WHITE = 0xFFFFFFFF, PINK = 0xFFFFA8DC, ROSE = 0xFFFF6CC0, LILAC = 0xFFC49CFF, SKYB = 0xFFA8DCFF, CREAM = 0xFFFFF2D8, MINT = 0xFFB4FFE4;
        private static final int[] HUES = {PINK, LILAC, SKYB, CREAM, ROSE, MINT};
        static final float TAU = 6.2832f, PI = 3.1416f, HALF = 1.5708f, U = 1 / 512f;
        private static final int KIT = picture("magic_kit_dream_toys"); private static float G = 0.03f, night;
        /** What everything is multiplied with: white, or the violet of the nightmare. */
        private static int tone() { return blend(WHITE, 0xFF4A3478, night); }
        private static final int BED = 0, POT = 1, CUP = 2, HOUSE = 3, CHEST = 4, BOOK = 5, FRAME = 6, CANDY = 7, LOLLY = 8, MACARON = 9, CAKE = 10, RED = 11, LIME = 12, PLUM = 13, BEAR = 14, STAR = 15, GEM = 16, LINK = 17;
        private static final Toy[] TOY = new Toy[18];
        static { String[] n = {"bed", "teapot", "cup", "house", "chest", "book", "frame", "candy", "lolly", "macaron", "cake", "doorred", "doorlime", "doorplum", "bear", "star", "gem", "link"}; for (int i = 0; i < n.length; i++) TOY[i] = new Toy("dr_" + n[i], KIT); }

        // ------------------------------------------------------------------ small parts
        private static final float[] SEE = new float[10];
        private static float pulse(float t, float at, float up, float down) { float e = t - at; return e < -up || e > down ? 0 : e < 0 ? smooth(1 + e / up) : 1 - smooth(e / down); }
        /** Comes with a pop: too big for a moment, then its size. */
        private static float pop(float e) { return e <= 0 ? 0 : e >= 1 ? 1 : ease(e) * (1 + 0.45f * sin(PI * e)); }
        private static void puff(MagicMesh m, float x, float y, float z, float h, int i, int c, float k) { m.sprite(SMOKE, false, x, y, z, h, i * 1.7f, alpha(c, k)); }
        private static int cloud(int i) { return blend(blend(WHITE, HUES[Math.floorMod(i, 5)], 0.42f + 0.25f * rnd(i, 77)), 0xFF3A2468, 0.85f * night); }
        private static void glint(MagicMesh m, float x, float y, float z, float h, int c, float k) { m.sprite(SPARK, true, x, y, z, h, 0, alpha(blend(c, WHITE, 0.5f), k)); m.sprite(SOFT, true, x, y, z, h * 0.8f, 0, alpha(c, 0.5f * k)); }
        private static void toy(MagicMesh m, int i, float x, float y, float z, float size, float yaw, float tip, float roll, float floor) { if (size < 0.004f) return; Toy.rest(); TOY[i].draw(m, x, y, z, size, yaw, tip, roll, floor, tone()); }

        // ------------------------------------------------------------------ a coil of the dream: thick purple strands that curl like hair
        private static final int N = 16; private static final float[] LX = new float[N], LY = new float[N], LZ = new float[N], LR = new float[N];
        private static void strand(MagicMesh m, int A) {
            for (int i = 0; i < N; i++) { int a = Math.max(0, i - 1), b = Math.min(N - 1, i + 1); float dx = LX[b] - LX[a], dy = LY[b] - LY[a], dz = LZ[b] - LZ[a], l = 1 / Math.max(1e-3f, (float) Math.sqrt(dx * dx + dy * dy + dz * dz)); dx *= l; dy *= l; dz *= l; float sx = dz, sz = -dx, q = (float) Math.sqrt(sx * sx + sz * sz); if (q < 0.05f) { sx = 1; sz = 0; q = 1; } sx /= q; sz /= q; float bx = dy * sz, by = dz * sx - dx * sz, bz = -dy * sx;
                for (int j = 0; j <= A; j++) { float w = TAU * (j % A) / A, c = cos(w), s = sin(w), v = 0.70f + 0.30f * s * by; int k = Math.round(255 * v); m.node(LX[i] + (sx * c + bx * s) * LR[i], LY[i] + by * s * LR[i], LZ[i] + (sz * c + bz * s) * LR[i], (193 + 62 * j / (float) A) * U, (385 + 62 * i / (N - 1f)) * U, 0xFF000000 | k << 16 | k << 8 | Math.min(255, k + 10)); } } m.net(KIT, false, A + 1);
        }
        /** A strand that winds up round a place (somebody stands there), its tip curls away. */
        private static void coil(MagicMesh m, float x, float z, float R, float h, float turns, float from, float grow, float thick, float t, int salt) {
            if (grow <= 0.12f) return; for (int i = 0; i < N; i++) { float f = i / (N - 1f) * grow, a = from + TAU * turns * f + 0.05f * sin(t * 0.12f + i), r = R * (1 + 0.9f * (1 - f) * (1 - f)) * (1 + 0.10f * sin(f * 12 + salt)); if (f > 0.85f) r += (f - 0.85f) * 3.2f * R; LX[i] = x + cos(a) * r; LZ[i] = z + sin(a) * r; LY[i] = G - 0.2f + h * f + 0.05f * sin(t * 0.15f + f * 7); LR[i] = thick * (1 - 0.82f * i / (N - 1f)); } strand(m, 6);
        }

        // ------------------------------------------------------------------ opening: the mist of many colours goes out and drags all in
        static void drag(MagicMesh m, float t, float dur, float reach) {
            G = 0.03f;
            float out = ease(t / 9), in = smooth((t - 10) / 14), left = 1 - smooth((t - dur + 7) / 7);
            for (int i = 0, n = m.some(64, 34); i < n; i++) { float a = i * 2.39996f, f = (float) Math.sqrt((i + 0.6f) / n), R = Math.max(1.5f, reach * (0.18f + 0.82f * f) * out * (1 - 0.72f * in)), w = a + 2.4f * in * (1.2f - f) + 0.02f * t, h = 0.3f + 1.6f * rnd(i, 2) * (0.4f + 0.6f * out); if (R < 1.4f + rnd(i, 7)) continue; puff(m, cos(w) * R, G + h, sin(w) * R, (0.55f + 0.85f * rnd(i, 3)) * smooth(t / 5) * (0.7f + 0.5f * f), i, blend(cloud(i), HUES[i % 6], 0.35f), 0.82f * left); }
            for (int i = 0; i < 7; i++) { float a0 = TAU * i / 7, k = smooth(t / 4) * left; for (int q = 0; q <= 12; q++) { float f = q / 12f, R = 0.9f + reach * f * out * (1 - 0.6f * in), w = a0 + 1.9f * f + 0.09f * t + 2.2f * in * (1 - f); m.point(cos(w) * R, G + 0.35f + 1.2f * f + 0.35f * sin(f * 9 - t * 0.35f + i), sin(w) * R, 0.30f * sin(PI * Math.min(1, f + 0.05f)), alpha(HUES[i % 6], k * (1 - 0.5f * f))); } m.ribbon(SOFT, i % 2 == 0, 0, 0.5f); }
            for (int i = 0, n = m.some(30, 16); i < n; i++) { float g = frac(t / 13 + rnd(i, 5)), a = i * 2.4f + t * 0.08f, R = 1.3f + reach * 0.8f * (1 - g); glint(m, cos(a) * R, G + 0.4f + 2.2f * rnd(i, 6), sin(a) * R, 0.20f * sin(PI * g), HUES[i % 6], left); }
            for (int s = -1; s <= 1; s += 2) for (int i = 0; i < 4; i++) { float q = clamp((t - i * 1.5f) / 14); if (q > 0 && q < 1) puff(m, 0.9f + 0.8f * i + 1.2f * q, G + 0.8f + 0.35f * i * q, s * (1.05f + 0.45f * i), 0.35f + 0.3f * q, i, HUES[i + (s > 0 ? 2 : 0)], 0.8f * sin(PI * q)); }
        }

        // ------------------------------------------------------------------ the world: which toy, how far round (turns), how far out, how high, blocks a pixel, how it turns
        private static final float[][] BIG = {{POT, .035f, .74f, 5.2f, .155f, .3f}, {HOUSE, .115f, .86f, 2.7f, .145f, -.2f}, {CHEST, .945f, .62f, 1.7f, .105f, .15f}, {BOOK, .87f, .82f, 5.6f, .12f, .4f}, {FRAME, .185f, .74f, 6.6f, .10f, .3f}, {CANDY, .985f, .84f, 7.6f, .13f, .8f}, {CANDY, .16f, .50f, 3.9f, .06f, -.9f}, {LOLLY, .79f, .80f, 4.4f, .125f, .3f}, {MACARON, .085f, .58f, 7.4f, .085f, .5f}, {RED, .30f, .88f, 2.4f, .13f, .1f}, {LIME, .66f, .86f, 3.2f, .13f, -.12f}, {CUP, .925f, .52f, 4.6f, .085f, .6f}, {CAKE, .56f, .74f, 3.0f, .12f, .2f}, {GEM, .015f, .50f, 3.2f, .055f, 1.2f}, {GEM, .90f, .44f, 2.9f, .05f, -1.4f}, {GEM, .13f, .62f, 5.4f, .06f, 1}, {LOLLY, .48f, .70f, 6.4f, .10f, .4f}};
        private static final float[][] SMALL = {{LIME, .14f, .92f, .2f, .085f, 0}, {PLUM, .86f, .92f, .2f, .085f, 0}, {RED, .32f, .92f, .4f, .085f, 0}, {LIME, .68f, .92f, .4f, .085f, 0}, {PLUM, .5f, .92f, .4f, .085f, 0}, {CUP, .075f, .66f, 3.6f, .06f, .6f}, {CANDY, .92f, .70f, 4.0f, .06f, .8f}, {LOLLY, .215f, .72f, 3.2f, .07f, .3f}, {MACARON, .79f, .66f, 3.0f, .06f, .5f}, {STAR, .035f, .80f, 5.0f, .055f, .7f}, {STAR, .41f, .74f, 4.0f, .05f, -.7f}};
        /** kind 0 Dream World, 1 Glamour World, 2 the sky of the nightmare: no bed. */
        static void world(MagicMesh m, float t, float dur, float r, int kind) {
            G = 0.03f; boolean big = kind > 0;
            float open = ease(t / 13), shut = smooth((t - dur + 11) / 11), R = 2.4f * (1 - shut) + (r * 1.28f - 2.4f) * open * (1 - shut) + 0.4f, k = 1 - shut;
            // the sky: a ball of pink cloud that swells out of the caster until there is nothing else; it falls back into the caster at the end
            int A = m.some(22, 14), H = 7; float cy = G + 0.6f; for (int i = 0; i <= H; i++) { float f = mix(-0.10f, HALF, i / (float) H), y = sin(f) * R * 0.92f, q = cos(f) * R; for (int j = 0; j <= A; j++) { float a = TAU * (j % A) / A + 0.42f + 0.0012f * t, w = 1 + (1 - smooth(t / 16)) * 0.10f * sin(a * 5 + i + t * 0.4f), u = j / (float) A * 4, tri = Math.abs(u - 2 * (float) Math.floor(u / 2 + 0.5f)); m.node(cos(a) * q * w, cy + y, sin(a) * q * w, (1 + 126 * tri) * U, (385 + 126 * (i / (float) H)) * U, tone()); } } m.net(KIT, false, A + 1);
            // the floor: the same sky, soft and slowly heaving
            for (int i = 0; i <= 5; i++) { float q = R * 0.995f * i / 5f; for (int j = 0; j <= A; j++) { float a = TAU * (j % A) / A + 0.42f + 0.0012f * t, x = cos(a) * q, z = sin(a) * q, h = i == 0 || i == 5 ? 0 : 0.10f * sin(x * 0.8f + t * 0.06f) * sin(z * 0.7f - t * 0.05f) + 0.12f; m.node(x, G + 0.02f + h * (big && q < 5 ? 0.15f : 1), z, (64 + 62 * sin(x * 1.5f / r)) * U, (448 + 62 * sin(z * 1.5f / r)) * U, tone()); } } m.net(KIT, false, A + 1);
            if (t < 16) { float e = 1 - smooth((t - 8) / 8); m.turned(SOFT, true, 0, cy, 0, 0, 1, 0, 6, 1, 1, 0, 0, 0, EVEN); for (int i = 0, n = m.some(26, 14); i < n; i++) { float a = i * 2.4f, u = 0.1f + 0.8f * rnd(i, 2); glint(m, cos(a) * R * u * 0.98f, cy + R * 0.9f * (float) Math.sqrt(1 - u * u) * rnd(i, 3), sin(a) * R * u, 0.5f, HUES[i % 6], e); } }
            // clouds lie where the sky meets the floor
            for (int i = 0, n = m.some(26, 14); i < n; i++) { float a = TAU * (i + 0.6f * rnd(i, 8)) / n + 0.0025f * t, q = R * (0.78f + 0.17f * rnd(i, 9)), h = r * (0.09f + 0.09f * rnd(i, 10)) * open * k; puff(m, cos(a) * q, G + h * 0.55f, sin(a) * q, h * 1.25f, i, cloud(i), 0.92f); }
            // the bed that is a floor
            if (kind == 1) { float up = pop((t - 7) / 9f) * k, S = 0.135f; if (up > 0.02f) { toy(m, BED, 0.4f, G + 0.06f, 0, S * up, HALF, 0, 0, G); int B = m.some(44, 24); for (int i = 0; i < 6; i++) for (int j = 0; j <= B; j++) { float a = TAU * (j % B) / B, c = cos(a), s = sin(a), sq = 1 / (float) Math.pow(Math.pow(Math.abs(c), 4) + Math.pow(Math.abs(s), 4), 0.25), f = i == 0 ? 0 : i == 1 ? 0.55f : i == 2 ? 0.93f : i == 3 ? 1.0f : i == 4 ? 1.16f : 1.40f, wave = i < 3 ? 0 : sin(a * 11 + 0.5f * sin(a * 3)) * (i == 3 ? 0.02f : i == 4 ? 0.10f : 0.16f), h = i < 3 ? 0.10f + 0.04f * sin(a * 3 + i) : i == 3 ? 0.08f : i == 4 ? 0.04f + 0.24f * Math.max(0, wave * 8) : 0.03f + 0.5f * Math.max(0, wave * 3); float x = c * sq * 4.3f * (f + wave) * up, z = s * sq * 4.2f * (f + wave) * up; int g = Math.round(255 * (i < 3 ? 0.98f : 0.86f + 0.14f * (wave * 7))); g = Math.max(170, Math.min(255, g)); m.node(x + 0.3f, G + h * up, z, (129 + 62 * frac2(a * 11 / TAU)) * U, (385 + 62 * f / 1.4f) * U, 0xFF000000 | g << 16 | g << 8 | 255); } m.net(KIT, false, B + 1); } }
            // everything that floats
            float[][] all = big ? BIG : SMALL; for (int i = 0, n = kind == 0 ? all.length : m.some(all.length, 10); i < n; i++) { if (kind == 2 && i % 2 == 1) continue; float[] o = all[i]; float e = (t - 9 - 1.1f * i) / 8f, g = pop(e) * k * k; if (g <= 0.02f) continue; int id = (int) o[0]; boolean door = !big && id >= RED && id <= PLUM; float a = TAU * o[1] + (door ? 0 : 0.0016f * t * (i % 2 == 0 ? 1 : 0.6f)), q = r * o[2] * mix(0.25f, 1, ease(e)) * (shut > 0 ? k : 1), bob = door ? 0 : 0.30f * sin(t * 0.05f + i * 1.9f), sp = o[5]; float yaw = door ? -a - HALF + PI + PI : -a - HALF + sp * 0.9f + 0.35f * sin(t * 0.021f + i) + (Math.abs(sp) > 0.55f ? sp * 0.03f * t : 0); float tip = door ? 0 : id == BOOK ? -0.75f : 0.25f * sin(t * 0.03f + i * 2), roll = door ? 0 : 0.30f * sin(t * 0.026f + i * 1.3f) + (id == FRAME ? 0.25f : 0); toy(m, id, cos(a) * q, G + (o[3] * (big ? r / 14 : 1) + bob) * k, sin(a) * q, o[4] * g * (r / (big ? 14 : 8)), yaw, tip, roll, G); }
            // glamour: the strands take the ones who were dragged in
            if (big) { for (int j = 0; j < 4; j++) { float a = TAU * (j * 0.25f + 0.125f), g = ease((t - 22 - 3 * j) / 16) * (1 - smooth((t - dur + 14) / 7)); if (g < 0.04f) continue; for (int i = 0; i < N; i++) { float f = i / (N - 1f) * g, w = a + 0.9f * f * (j % 2 == 0 ? 1 : -1), q = r * (0.80f - 0.10f * f), l = f > 0.55f ? (f - 0.55f) / 0.45f * 6.5f : 0, rr = 1.5f * (1 - 0.6f * clamp((f - 0.55f) / 0.45f)); LX[i] = cos(w) * q - cos(w) * rr * sin(l); LZ[i] = sin(w) * q - sin(w) * rr * sin(l); LY[i] = G - 0.3f + 6.2f * Math.min(f, 0.55f) / 0.55f * (0.8f + 0.2f * rnd(j, 4)) - rr * (1 - cos(l)) * 0.9f + 0.12f * sin(t * 0.06f + f * 5); LR[i] = 0.62f * (1 - 0.86f * i / (N - 1f)); } strand(m, 6); } }
            else { // the way out is barred: a great door with chains across
                float g = pop((t - 14) / 9f) * (1 - smooth((t - dur + 14) / 6)), D = r * 0.98f, S = 0.16f * r / 8; if (g > 0.02f) { toy(m, RED, D, G, 0, S * g, -HALF, 0, 0, G); for (int c = 0; c < 4; c++) { float e = clamp((t - 24 - 2.5f * c) / 7) * (g < 0.95f && t > 30 ? 0 : 1); int n = 10; if (e <= 0) continue; for (int i = 0; i < n; i++) { float f = i / (n - 1f); if (f > e) break; float hw = 23 * S, z0 = -hw, z1 = hw, y0 = S * (c == 0 ? 8 : c == 1 ? 38 : c == 2 ? 18 : 29), y1 = S * (c == 0 ? 39 : c == 1 ? 7 : c == 2 ? 20 : 27); float shake = 0.05f * pulse(t % 26, 6, 1, 6) * sin(t * 3 + i); toy(m, LINK, D - 5.5f * S - 0.25f * sin(PI * f), G + mix(y0, y1, f) - 0.22f * sin(PI * f) + shake, mix(z0, z1, f), 0.050f * r / 8, HALF, i % 2 == 0 ? 0.35f : -1.0f, (float) Math.atan2(y1 - y0, z0 - z1) + PI, G); } } }
            }
            for (int i = 0, n = m.some(24, 12); i < n; i++) { float a = i * 2.39996f, q = r * (0.25f + 0.75f * (float) Math.sqrt(rnd(i, 20))), g = frac(t / 28 + rnd(i, 21)); if (t > 12) glint(m, cos(a) * q, G + 0.4f + r * 0.6f * rnd(i, 22) + 0.4f * g, sin(a) * q, (0.10f + 0.20f * rnd(i, 23)) * sin(PI * g), HUES[i % 6], k); }
        }
        private static float frac2(float v) { float f = v - (float) Math.floor(v); return f < 0.5f ? 2 * f : 2 - 2 * f; }

        // ------------------------------------------------------------------ Imagination Manifestation: smoke of the dream winds in, and there it stands
        static boolean imagine(MagicMesh m, float t, float dur, float r, int c) {
            G = 0.03f; int what = c == 0xE8B890 ? 0 : c == 0xFFD6A0 ? 1 : c == 0xFFB8E0 ? 2 : c == 0xFFF0A0 ? 3 : c == 0xC8B8FF ? 4 : -1; if (what < 0) return false;
            float S = r, gone = smooth((t - dur + 5) / 5), k = 1 - gone, g = pop((t - 3.2f) / 5f) * k, land = what == 0 ? 6.5f : 5;
            for (int i = 0, n = m.some(26, 14); i < n; i++) { float q = clamp((t + 1) / 6), a = i * 2.4f + 3.5f * q, R = S * 1.7f * (1 - q) + 0.3f; if (q < 1) puff(m, cos(a) * R, G + 0.3f + S * rnd(i, 1) * 1.1f, sin(a) * R, S * (0.22f + 0.14f * rnd(i, 2)), i, cloud(i), 0.9f * sin(PI * Math.min(1, q + 0.2f))); }
            float e = t - land; if (e > 0 && e < 14) for (int i = 0, n = m.some(24, 14); i < n; i++) { float q = e / 14, a = TAU * i / n; puff(m, cos(a) * S * (0.6f + 1.0f * ease(q)), G + 0.25f + 0.4f * q * rnd(i, 3), sin(a) * S * (0.6f + 1.0f * ease(q)), S * (0.20f + 0.16f * q), i, cloud(i), 0.9f * (1 - q)); }
            if (e > -2 && e < 6) { m.sprite(SOFT, true, 0, G + S * 0.7f, 0, S * 1.9f, 0, alpha(PINK, 0.8f * pulse(e, 0, 2, 6))); if (e > 0) m.wave(0, G + 0.15f, 0, 0, 1, 0, S * (0.6f + 1.6f * ease(e / 6)), e / 6, alpha(ROSE, 1 - e / 6)); }
            for (int i = 0, n = m.some(22, 12); i < n; i++) { float q = clamp((e + 0.5f) / (9 + 6 * rnd(i, 5))), a = i * 2.4f; if (q > 0 && q < 1) glint(m, cos(a) * S * (0.4f + 1.5f * ease(q)), G + S * (0.4f + 1.5f * rnd(i, 6) * ease(q)) - 0.5f * q * q, sin(a) * S * (0.4f + 1.5f * ease(q)), 0.34f * (1 - q), HUES[i % 6], 1); }
            switch (what) {
                case 0 -> { float fall = clamp((t - 2) / 4.5f), y = G + 7.5f * (1 - fall * fall), sq = pulse(t, 6.8f, 0.6f, 5), z = 0.036f * S * smooth((t - 1) / 2) * k; if (z < 0.004f) break; Toy.rest(); Toy.bend(1, 0.10f * sq + 0.05f * sin(t * 0.2f), 0, 0.10f * sin(t * 0.16f)); Toy.OY[1] = -4 * sq; Toy.bend(2, -2.2f * (1 - fall) - 0.5f * sq, 0, 0); Toy.bend(3, -2.2f * (1 - fall) - 0.5f * sq, 0, 0); Toy.SY[0] = 0; TOY[BEAR].draw(m, 0, y, 0, z, -HALF, 0, 0, G, WHITE); }
                case 1 -> { toy(m, CAKE, 0, G + 12.2f * 0.072f * S * g, 0, 0.072f * S * g, 0.02f * t, 0, 0, G); for (int i = 0; i < 7; i++) { float a = TAU * i / 7 + 0.025f * t, q = pop((t - 5 - 0.7f * i) / 5) * k, R = S * (1.45f - 0.45f * (1 - q)); int id = i == 0 ? POT : i % 3 == 1 ? CUP : i % 3 == 2 ? MACARON : CANDY; toy(m, id, cos(a) * R, G + S * (0.65f + 0.30f * (i % 2)) + 0.08f * sin(t * 0.2f + i), sin(a) * R, 0.036f * S * q * (id == POT ? 1.2f : 1), -a + 0.04f * t, 0.15f * sin(t * 0.15f + i), 0.2f * sin(t * 0.13f + i), G); } }
                case 2 -> { for (int i = -3; i <= 3; i++) { float q = pop((t - 3 - 0.8f * Math.abs(i)) / 5) * k, z = i * S * 0.36f; boolean l = Math.floorMod(i, 2) == 0; if (q > 0.02f) { toy(m, l ? LOLLY : CANDY, 0.12f * i * i * -0.3f, l ? G + 26 * 0.036f * S * q : G + 0.018f * S * 12, z, (l ? 0.036f : 0.030f) * S * q, HALF + PI, 0, l ? 0.04f * sin(t * 0.2f + i) : 0, G); if (!l) toy(m, MACARON, 0, G + S * (0.62f + 0.05f * sin(t * 0.2f + i)), z, 0.022f * S * q, t * 0.03f + i, 0.2f, 0, G); } } }
                case 3 -> { for (int i = 0; i < 6; i++) { float q = clamp((t - 1.3f * i) / 6), a = i * 2.4f, R = S * 0.9f * rnd(i, 30) + 0.3f, x = cos(a) * R, z = sin(a) * R, y = G + 0.5f + 8 * (1 - q); if (q <= 0) continue; toy(m, STAR, x + 2 * (1 - q), y, z, 0.040f * k * (i % 2 == 0 ? 1.3f : 1), HALF + t * 0.1f, 0.3f, t * 0.1f + i, G); if (q < 1) { for (int j = 0; j <= 4; j++) m.point(x + 2 * (1 - q) + 0.5f * j, y + 0.9f * j, z, 0.32f * (1 - j / 4f), alpha(j < 2 ? CREAM : PINK, 1 - j / 4f)); m.ribbon(SOFT, true, 0, 0.5f); } else { float w = (t - 1.3f * i - 6) / 6; if (w < 1) { m.wave(x, G + 0.1f, z, 0, 1, 0, 0.5f + 1.3f * w, w, alpha(CREAM, 1 - w)); glint(m, x, G + 0.8f, z, 1.1f * (1 - w), CREAM, 1); } } } }
                default -> { toy(m, BED, -0.2f, G + 0.25f, 0, 0.045f * S * g, -HALF, 0, 0, G); for (int i = 0; i < 16; i++) { float a = TAU * i / 16; puff(m, cos(a) * S * 0.8f, G + 0.25f, sin(a) * S * 0.8f, S * 0.34f * g, i, cloud(i), 0.95f); } for (int i = 0; i < 5; i++) { float q = frac(t / 24 + i / 5f); m.shell(SOFT, true, 0.4f * sin(q * 7 + i), G + 1.6f + 2 * q, 0.4f * cos(q * 6 + i), 0.12f + 0.2f * q, 0, alpha(HUES[i % 4], sin(PI * q) * k), RIM); } }
            }
            return true;
        }

        // ------------------------------------------------------------------ Dream Haze
        static void haze(MagicMesh m, float t, float dur, float len) {
            G = -1.5f;
            float L = Math.max(5, len), left = 1 - smooth((t - dur + 9) / 9), hit = 5 + 0.9f * L * 1.0f; float head = L * ease(clamp((t - 2) / (hit - 2)));
            // it rolls off the hands over the ground, soft and many-coloured
            for (int i = 0, n = m.some(60, 32); i < n; i++) { float f = (i + rnd(i, 1)) / n, X = 0.6f + (L - 1.0f) * f, at = 2 + (hit - 2) * (1 - (float) Math.sqrt(Math.max(0, 1 - X / L))) * 1.0f, e = t - at; if (e < 0) continue; float q = e / (22 + 10 * rnd(i, 2)), side = (rnd(i, 3) - 0.5f) * (0.9f + 1.9f * f) + (f < 0.25f ? (i % 2 == 0 ? 0.9f : -0.9f) : 0); if (q >= 1) continue; puff(m, X + 0.8f * q, mix(-0.55f, G + 0.45f, smooth(f * 4)) + 0.5f * rnd(i, 4) + 0.25f * sin(t * 0.12f + i), side, (0.62f + 0.65f * rnd(i, 5)) * smooth(e / 4) * (0.55f + 0.75f * f), i, blend(cloud(i), HUES[i % 5], 0.35f), 0.80f * (1 - q * q) * left); }
            for (int i = 0; i < 5; i++) { float k = smooth(t / 4) * (1 - smooth((t - hit - 6) / 10)); if (k < 0.02f) break; for (int q = 0; q <= 14; q++) { float f = q / 14f, X = 0.7f + (head - 0.7f) * f; m.point(X, mix(-0.4f, G + 0.8f, smooth(f * 3)) + 0.34f * sin(f * 9 - t * 0.35f + i * 1.3f), (i - 2) * 0.36f * (1 + 0.5f * sin(f * 5 + i)) + (f < 0.2f ? (i - 2) * 0.3f : 0), 0.42f * sin(PI * Math.min(1, f + 0.06f)), alpha(HUES[i], k * 0.2f)); } m.ribbon(SOFT, true, 0, 0.5f); }
            // round the one it reaches it winds up, thickens to a bed of cloud and lifts them off their feet
            float e = t - hit; if (e > 0) {
                float in = ease(e / 8) * left; for (int i = 0, n = m.some(30, 16); i < n; i++) { float a = i * 2.4f + 0.05f * t * (1 + rnd(i, 11)), h = rnd(i, 12), R = (1.25f + 0.45f * rnd(i, 13)) * (1.8f - 0.8f * in) * (1 - 0.35f * h); puff(m, L + cos(a) * R, G + 0.2f + 1.5f * h * in, sin(a) * R, (0.66f + 0.45f * rnd(i, 14)) * (1 - 0.4f * h) * in, i, blend(cloud(i), HUES[i % 5], 0.25f), 0.85f * left * (0.95f - 0.45f * h)); }
                coil(m, L, 0, 0.60f, 1.8f, 2.3f, 0.6f, ease((e - 2) / 10) * left, 0.16f * left, t, 3); coil(m, L, 0, 0.72f, 1.35f, -1.8f, 3.4f, ease((e - 4) / 10) * left, 0.13f * left, t, 4);
                for (int i = 0; i < 3; i++) { float a = TAU * i / 3 + 0.05f * t, g = pop((e - 5 - 2 * i) / 6) * left; toy(m, i == 0 ? STAR : i == 1 ? CANDY : MACARON, L + cos(a) * 1.35f, G + 2.35f + 0.15f * sin(t * 0.15f + i), sin(a) * 1.35f, 0.030f * g, -a - HALF, 0, 0.3f * sin(t * 0.1f + i), G); }
                for (int i = 0; i < 5; i++) { float q = frac(t / 26 + i / 5f); m.shell(SOFT, true, L + 0.35f * sin(q * 8 + i), G + 1.9f + 1.6f * q, 0.35f * cos(q * 7 + i * 2), (0.09f + 0.20f * q) * in, 0, alpha(HUES[i], sin(PI * q) * left), RIM); }
                if (e < 7) { m.sprite(SOFT, true, L, G + 1, 0, 2.2f, 0, alpha(ROSE, 0.7f * (1 - e / 7))); m.wave(L, G + 0.2f, 0, 0, 1, 0, 0.8f + 2.2f * ease(e / 7), e / 7, alpha(PINK, 1 - e / 7)); }
            }
            for (int i = 0, n = m.some(28, 14); i < n; i++) { float g = frac(t / 15 + rnd(i, 21)), X = head * rnd(i, 22); if (t > 3 && X > 1) glint(m, X, G + 0.4f + 1.5f * rnd(i, 23) + 0.5f * g, (rnd(i, 24) - 0.5f) * (1.4f + 1.8f * X / L), 0.17f * sin(PI * g) * clamp(X / 5), HUES[i % 6], left); }
        }

        // ------------------------------------------------------------------ dragged into Glamour World: the strands of the dream wind up round them and close
        static void taken(MagicMesh m, float t, float dur) {
            G = -1; float grow = ease(t / 9), shut = smooth((t - dur + 9) / 8), left = 1 - smooth((t - dur + 4) / 4);
            for (int i = 0, n = m.some(20, 12); i < n; i++) { float a = i * 2.4f + 0.12f * t, h = rnd(i, 41), R = (1.5f - 0.6f * shut) * (1.5f - 0.5f * grow); puff(m, cos(a) * R, G + 0.2f + 1.9f * h * grow, sin(a) * R, (0.45f + 0.3f * rnd(i, 42)) * grow * left, i, cloud(i), 0.85f * left); }
            for (int j = 0; j < 3; j++) coil(m, 0, 0, (0.78f + 0.12f * j) * (1 - 0.35f * shut), 2.0f - 0.3f * j, j % 2 == 0 ? 2.3f : -2.1f, j * 2.1f, ease((t - 1.5f * j) / 10) * left, 0.17f * left, t, j);
            for (int i = 0, n = m.some(14, 8); i < n; i++) { float g = frac(t / 13 + rnd(i, 43)), a = i * 2.4f; glint(m, cos(a) * 1.4f, G + 0.3f + 2.4f * g, sin(a) * 1.4f, 0.2f * sin(PI * g), HUES[i % 6], left); }
        }
    }

    /** A jointed figure like {@link PaintFigure} whose parts can also stand away from their place and turn there on their own: a house that takes itself apart and puts itself together. Render thread only, nothing is allocated while it is drawn. */
    static final class Toy {
        private static final int JOINTS = 20;
        private static final float[] Q = new float[20], M = new float[JOINTS * 12], L = new float[12], S = new float[12]; private static final int[] C = new int[4];
        /** For every joint: its turn (goes on to what hangs on it); then only its own: how far it stands off (pixels), its own turn round its own middle, its size (0 = not there). */
        static final float[] RX = new float[JOINTS], RY = new float[JOINTS], RZ = new float[JOINTS], OX = new float[JOINTS], OY = new float[JOINTS], OZ = new float[JOINTS], SX = new float[JOINTS], SY = new float[JOINTS], SZ = new float[JOINTS], K = new float[JOINTS];
        final int faces, joints; private final float[] at, pivot, mid; private final int[] joint, parent; private final int sheet;
        Toy(String name, int sheet) {
            this.sheet = sheet; List<float[]> f = new ArrayList<>(), b = new ArrayList<>();
            try (InputStream in = Toy.class.getResourceAsStream("/assets/anime_multiverse/paint_figures/" + name + ".txt")) {
                for (String row : new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8)).lines().toList()) { String[] s = row.split(" "); boolean bone = s[0].equals("b"); int skip = bone ? 2 : 1; float[] v = new float[s.length - skip]; for (int i = 0; i < v.length; i++) v[i] = Float.parseFloat(s[i + skip]); (bone ? b : f).add(v); }
            } catch (Exception e) { org.slf4j.LoggerFactory.getLogger(DreamSpells.class).warn("figure {} could not be read, it is not drawn", name, e); f.clear(); }
            faces = f.size(); joints = Math.min(JOINTS, b.size()); at = new float[faces * 20]; joint = new int[faces]; parent = new int[joints]; pivot = new float[joints * 3]; mid = new float[joints * 3]; int[] n = new int[joints];
            for (int i = 0; i < joints; i++) { parent[i] = (int) b.get(i)[0]; System.arraycopy(b.get(i), 1, pivot, i * 3, 3); }
            for (int i = 0; i < faces; i++) { int j = joint[i] = (int) f.get(i)[0]; System.arraycopy(f.get(i), 1, at, i * 20, 20); for (int k = 0; k < 4; k++) { n[j]++; for (int c = 0; c < 3; c++) mid[j * 3 + c] += at[i * 20 + k * 5 + c]; } }
            for (int j = 0; j < joints; j++) for (int c = 0; c < 3; c++) mid[j * 3 + c] /= Math.max(1, n[j]);
        }
        static void rest() { for (int i = 0; i < JOINTS; i++) { RX[i] = RY[i] = RZ[i] = OX[i] = OY[i] = OZ[i] = SX[i] = SY[i] = SZ[i] = 0; K[i] = 1; } }
        static void bend(int j, float x, float y, float z) { RX[j] = x; RY[j] = y; RZ[j] = z; }
        private static void turn(float[] m, float x, float y, float z) { float a = cos(x), b = sin(x), c = cos(y), d = sin(y), e = cos(z), f = sin(z); m[0] = e * c; m[1] = e * d * b - f * a; m[2] = e * d * a + f * b; m[4] = f * c; m[5] = f * d * b + e * a; m[6] = f * d * a - e * b; m[8] = -d; m[9] = c * b; m[10] = c * a; }
        private void about(float x, float y, float z) { for (int r = 0; r < 3; r++) L[r * 4 + 3] = (r == 0 ? x : r == 1 ? y : z) - L[r * 4] * x - L[r * 4 + 1] * y - L[r * 4 + 2] * z; }
        /** Its zero stands at x, y, z; {@code size} blocks a pixel. First rolled round its own front, then tipped, then turned (its front is +z; yaw 1.57 looks along +x). {@code floor}: what lies lower than this (blocks, world) is not drawn. */
        void draw(MagicMesh m, float x, float y, float z, float size, float yaw, float tip, float roll, float floor, int tone) {
            for (int j = 0; j < joints; j++) {
                int o = j * 12, p = j * 3; turn(L, RX[j], RY[j], RZ[j]); about(pivot[p], pivot[p + 1], pivot[p + 2]);
                if (parent[j] < 0) { System.arraycopy(L, 0, M, o, 12); continue; }
                int q = parent[j] * 12; for (int r = 0; r < 12; r += 4) for (int c = 0; c < 4; c++) M[o + r + c] = M[q + r] * L[c] + M[q + r + 1] * L[4 + c] + M[q + r + 2] * L[8 + c] + (c == 3 ? M[q + r + 3] : 0);
            }
            float cy = cos(yaw), sy = sin(yaw), ct = cos(tip), st = sin(tip), cr = cos(roll), sr = sin(roll); int now = -1;
            for (int i = 0; i < faces; i++) {
                int j = joint[i], o = j * 12, p = j * 3; if (K[j] < 0.02f) continue; if (now != j) { now = j; turn(S, SX[j], SY[j], SZ[j]); } boolean seen = false; boolean own = SX[j] != 0 || SY[j] != 0 || SZ[j] != 0 || K[j] != 1;
                for (int k = 0; k < 4; k++) {
                    int v = i * 20 + k * 5; float a = at[v], b = at[v + 1], d = at[v + 2];
                    if (own) { float e = (a - mid[p]) * K[j], f = (b - mid[p + 1]) * K[j], g = (d - mid[p + 2]) * K[j]; a = mid[p] + S[0] * e + S[1] * f + S[2] * g; b = mid[p + 1] + S[4] * e + S[5] * f + S[6] * g; d = mid[p + 2] + S[8] * e + S[9] * f + S[10] * g; }
                    float X = (M[o] * a + M[o + 1] * b + M[o + 2] * d + M[o + 3] + OX[j]) * size, Y = (M[o + 4] * a + M[o + 5] * b + M[o + 6] * d + M[o + 7] + OY[j]) * size, Z = (M[o + 8] * a + M[o + 9] * b + M[o + 10] * d + M[o + 11] + OZ[j]) * size;
                    float X1 = X * cr - Y * sr, Y1 = X * sr + Y * cr, Y2 = Y1 * ct - Z * st, Z2 = Y1 * st + Z * ct, h = y + Y2; seen |= h > floor;
                    Q[k * 5] = x + X1 * cy + Z2 * sy; Q[k * 5 + 1] = Math.max(floor, h); Q[k * 5 + 2] = z - X1 * sy + Z2 * cy; Q[k * 5 + 3] = at[v + 3]; Q[k * 5 + 4] = at[v + 4]; C[k] = tone;
                }
                if (seen) m.face(sheet, false, Q, C);
            }
        }
        /** One loose piece with its middle at x, y, z. */
        void piece(MagicMesh m, int j, float x, float y, float z, float size, float a, float b, float c, float floor) {
            turn(S, a, b, c); for (int i = 0; i < faces; i++) { if (joint[i] != j) continue; boolean seen = false; for (int k = 0; k < 4; k++) { int v = i * 20 + k * 5, p = j * 3; float e = (at[v] - mid[p]) * size, f = (at[v + 1] - mid[p + 1]) * size, g = (at[v + 2] - mid[p + 2]) * size, h = y + S[4] * e + S[5] * f + S[6] * g; seen |= h > floor; Q[k * 5] = x + S[0] * e + S[1] * f + S[2] * g; Q[k * 5 + 1] = Math.max(h, floor); Q[k * 5 + 2] = z + S[8] * e + S[9] * f + S[10] * g; Q[k * 5 + 3] = at[v + 3]; Q[k * 5 + 4] = at[v + 4]; C[k] = -1; } if (seen) m.face(sheet, false, Q, C); }
        }
        /** Where a joint's own middle was when it was last drawn with the same poses (figure pixels, not turned): for smoke, fists, beams. Call after {@link #draw}. */
        static void spot(Toy f, int j, float a, float b, float c, float[] out) { int o = j * 12; for (int r = 0; r < 3; r++) out[r] = M[o + r * 4] * a + M[o + r * 4 + 1] * b + M[o + r * 4 + 2] * c + M[o + r * 4 + 3]; }
    }
}
