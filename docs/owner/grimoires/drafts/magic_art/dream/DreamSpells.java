package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Dream Magic: a sleeping witch's toy box. Sheep, pillows, moons, sweets and stars, with something watching underneath. */
final class DreamSpells extends MagicArt {
    private static final String[] PAGES = {"dream_haze", "sweet_dream", "dream_world", "glamour_world", "imagination_manifestation", "drowsy_mist", "counting_sheep", "pillow_burst",
        "lucid_step", "dreamcatcher_ward", "mind_read", "dream_nightmare_seed", "slumber_field", "pastel_garden", "sleepwalker", "eternal_slumber"};
    private static final int KIT = NAMES.length - 1;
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
            case 0 -> haze(m, t, dur, len);
            case 5 -> drowsy(m, t, dur, len);
            case 6 -> counting(m, t, dur, len);
            case 8 -> lucid(m, t, dur, len);
            case 11 -> seed(m, t, dur, len);
            default -> { return false; }
        }
        return true;
    }

    /** Dream Haze: ribbons of rainbow haze coil out to the foe, clouds swaddle it and a cradle mobile of moon, stars and sheep turns over its head. */
    private void haze(MagicMesh m, float t, float dur, float len) {
        float go = ease(t / 9f), gone = 1 - smooth((t - dur + 9) / 9f), x = len;
        for (int k = 0; k < 3; k++) {
            int n = 22;
            for (int i = 0; i <= n; i++) {
                float f = i / (float) n, u = f * go, a = k * TAU / 3 + u * len * 0.75f - t * 0.35f, r = 1.45f * sin(PI * clamp(u * 0.86f + 0.07f));
                m.point(0.8f + (len - 0.8f) * u, -0.35f + sin(a) * r * 0.7f, cos(a) * r, 0.36f * sin(PI * clamp(f * 0.9f + 0.05f)), alpha(PASTEL[k], (0.35f + 0.65f * f) * (1 - smooth((t - 16) / 10f))));
            }
            m.ribbon(RIBBON, false, 3, -t * 0.07f);
        }
        for (int i = 0, n = m.some(9, 4); i < n; i++) {
            float f = (i + 0.5f) / n; if (f > go) break;
            float a = i * 2.4f + t * 0.12f, g = 1 - smooth((t - 14 - f * 6) / 9f);
            mist(m, 1.4f + (len - 1.4f) * f, -0.7f + 0.4f * sin(a), (i % 2 == 0 ? 0.8f : -0.8f) + 0.3f * cos(a), 0.55f + 0.35f * f, PASTEL[i % 4], g, i, t);
        }
        float open = t / 9f; if (open < 1) { m.wave(1.2f, -0.2f, 0, 1, 0, 0, 2.7f, open, PINK); sparks(m, 1.2f, 0, 0, 2.4f, open, 16, 12, WHITE, LILAC); }
        for (int k = -1; k <= 1; k += 2) mist(m, 1.2f + 1.2f * go, -0.5f, k * 2.0f * go, 0.8f, k < 0 ? SKYB : PINK, 1 - smooth((t - 9) / 9f), 33 + k, t);
        float in = pop((t - 7) / 7f) * gone;
        if (in <= 0.02f) return;
        for (int i = 0, n = m.some(10, 6); i < n; i++) {                                    // the swaddle of cloud round its legs and waist
            float a = i * TAU / n + t * 0.11f, h = -1.25f + 0.55f * (i % 3) + 0.12f * sin(t * 0.2f + i);
            mist(m, x + cos(a) * 1.05f, h, sin(a) * 1.05f, 0.55f * in, PASTEL[i % 3], 0.95f * gone, i + 20, t);
        }
        float top = 2.7f + 0.1f * sin(t * 0.15f), turn = t * 0.085f;
        m.point(x, top + 2.2f, 0, 0.05f, alpha(BUTTER, gone)); m.point(x, top, 0, 0.05f, alpha(BUTTER, gone)); m.ribbon(RIBBON, false, 1, 0);
        for (int i = 0; i < 4; i++) {
            float a = turn + i * TAU / 4, r = 2.45f * in, hx = x + cos(a) * r, hz = sin(a) * r, hang = top - 0.85f - 0.35f * (i % 2);
            m.point(x, top + 0.15f, 0, 0.09f, alpha(PINK, gone)); m.point((x + hx) / 2, top + 0.32f, hz / 2, 0.09f, alpha(PINK, gone)); m.point(hx, top, hz, 0.09f, alpha(PINK, gone)); m.ribbon(RIBBON, false, 2, 0);
            m.point(hx, top, hz, 0.025f, alpha(WHITE, gone)); m.point(hx, hang, hz, 0.025f, alpha(WHITE, gone)); m.ribbon(RIBBON, false, 1, 0);
            if (i == 0) toy(m, MOON_FIG, hx, hang - 1.25f, hz, 0.048f * in, FACE, 0, 0.2f * sin(t * 0.15f));
            else if (i == 2) toy(m, SHEEP[0], hx, hang - 1.1f, hz, 0.052f * in, a + PI, 0, 0.18f * sin(t * 0.19f));
            else star(m, hx, hang - 0.55f, hz, 0.078f * in, t, i);
        }
        glint(m, x, top, 0, 0.55f * in, BUTTER);
        for (int i = 0; i < 3; i++) { float f = frac((t - 10) / 22f + i / 3f); if (t > 10) zed(m, x + 0.3f, 0.5f + 1.3f * f, 1.0f - 0.9f * i, (0.025f + 0.04f * f) * gone * (1 - smooth((f - 0.75f) * 4)), t, i); }
        float hit = (t - 8) / 9f; if (hit > 0 && hit < 1) { m.wave(x, -0.4f, 0, 1, 0, 0, 2.6f, hit, LILAC); sparks(m, x, -0.3f, 0, 2.2f, hit, 14, 3, WHITE, PINK); }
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
            case 2 -> { if (dur > 44) nursery(m, t, dur, r); else doorway(m, t, dur, r); }
            case 3 -> { if (dur > 44) wonderland(m, t, dur, r); else glamourOpen(m, t, dur, r); }
            case 4 -> imagine(m, t, dur, r);
            case 7 -> pillows(m, t, dur, r);
            case 9 -> catcher(m, t, dur, r);
            case 10 -> mindRead(m, t, dur, r);
            case 12 -> slumber(m, t, dur, r);
            case 13 -> garden(m, t, dur, r);
            case 14 -> sleepwalk(m, t, dur, r);
            case 15 -> eternal(m, t, dur, r);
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

    /** Dream World opening: a little arched door swings open ahead and blue night clouds and stars pour out of it round everyone. */
    private void doorway(MagicMesh m, float t, float dur, float r) {
        float gone = 1 - smooth((t - dur + 7) / 7f), open = ease((t - 4) / 10f), x = 5.2f;
        PaintFigure.rest(); PaintFigure.bend(1, 0, -2.0f * open, 0); PaintFigure.bend(2, 0, 2.0f * open, 0);
        put(m, DOOR, x, 0, 0, 0.125f * pop(t / 5f) * gone, -PI / 2, 0);
        float in = span(t, 4, 9, dur - 8, dur);
        if (in > 0.02f) { m.halo(x + 0.4f, 1.8f, 0, 0.6f, 2.6f, alpha(NIGHT, in)); for (int i = 0; i < 6; i++) glint(m, x + 0.5f, 0.6f + 2.6f * rnd(i, 2), 1.2f * (rnd(i, 5) - 0.5f), 0.4f * in, i % 2 == 0 ? WHITE : BUTTER); }
        for (int i = 0, n = m.some(22, 10); i < n; i++) {                                   // the night spills out and runs round
            float f = frac(i * 0.381966f), u = ease((t - 4 - f * 6) / 14f), a = PI + (i - n / 2f) / n * TAU * 0.95f, rr = r * u * (0.55f + 0.45f * rnd(i, 4));
            if (u <= 0.02f) continue;
            mist(m, x + cos(a) * rr, 0.3f + 0.7f * rnd(i, 6) * u, sin(a) * rr * 0.9f, 0.55f + 0.55f * u, i % 2 == 0 ? SKYB : LILAC, gone * (1 - 0.3f * u), i, t);
            if (i % 2 == 0) star(m, x + cos(a) * rr * 0.9f, 0.9f + 2.2f * rnd(i, 9) * u, sin(a) * rr * 0.8f, 0.055f * gone, t, i);
        }
        for (int k = 0; k < 2; k++) {
            for (int i = 0; i <= 30; i++) { float f = i / 30f, a = k * PI + f * 8 + t * 0.2f, rr = 0.6f + r * 0.85f * f * ease(t / 18f); m.point(x * (1 - f) + cos(a) * rr, 0.15f + 0.3f * sin(PI * f), sin(a) * rr, 0.11f * sin(PI * f), alpha(k == 0 ? SKYB : LILAC, gone * 0.9f)); }
            m.ribbon(RIBBON, false, 5, 0);
        }
        ring(m, 0, 0.06f, 0, r * ease((t - 6) / 16f), 0.3f, SKYB, t * 0.03f, gone * smooth((t - 6) / 4f));
    }

    /** Inside Dream World: a nursery at night, cloud banks on the rim, moons and stars hung on threads from nowhere. */
    private void nursery(MagicMesh m, float t, float dur, float r) {
        float in = ease(t / 20f), gone = 1 - smooth((t - dur + 14) / 14f), on = in * gone, turn = t * 0.006f;
        for (int i = 0, n = m.some(24, 12); i < n; i++) { float a = i * TAU / n + turn; mist(m, cos(a) * r * 0.97f, 0.8f + 0.5f * rnd(i, 2) + 0.2f * sin(t * 0.04f + i), sin(a) * r * 0.97f, (1.6f + 0.7f * rnd(i, 3)) * in, i % 3 == 0 ? LILAC : SKYB, 0.9f * gone, i, t * 0.4f); }
        for (int i = 0; i < 9; i++) {
            float a = i * TAU / 9 - turn * 1.6f + 0.2f, rr = r * (i % 2 == 0 ? 0.82f : 0.6f), sway = 0.35f * sin(t * 0.045f + i * 2), y = 4.2f + 2.4f * rnd(i, 6) + (1 - in) * 6;
            float x = cos(a) * rr + sway, z = sin(a) * rr;
            m.point(cos(a) * rr, 11, sin(a) * rr, 0.04f, alpha(BUTTER, 0.1f * gone)); m.point(x, y + 1.0f, z, 0.04f, alpha(BUTTER, gone)); m.ribbon(RIBBON, false, 1, 0);
            if (i % 3 == 0) toy(m, MOON_FIG, x, y - 1.3f, z, 0.075f * on, atan(-x, -z), 0, sway * 0.6f);
            else { star(m, x, y + 0.2f, z, 0.11f * on, t * 0.4f, i); glint(m, x, y + 0.2f, z, 1.3f * on * (0.6f + 0.4f * sin(t * 0.11f + i)), BUTTER); }
        }
        for (int i = 0, n = m.some(30, 12); i < n; i++) { float a = i * 2.39996f, rr = r * (0.3f + 0.65f * rnd(i, 7)); glint(m, cos(a) * rr, 2.6f + 6 * rnd(i, 8), sin(a) * rr, 0.3f * on * (0.5f + 0.5f * sin(t * 0.13f + i * 3)), WHITE); }
        ring(m, 0, 0.07f, 0, r * 0.96f * in, 0.35f, SKYB, turn * 3, gone);
    }

    /** Glamour World opening: a great witch hat tumbles down and spins rainbow ribbons out over the whole field. */
    private void glamourOpen(MagicMesh m, float t, float dur, float r) {
        float gone = 1 - smooth((t - dur + 7) / 7f), x = 4.5f, drop = ease(t / 10f);
        toy(m, HAT, x, 3.0f + 4 * (1 - drop) + 0.2f * sin(t * 0.3f), 0, 0.12f * pop(t / 7f) * gone, t * 0.12f, -0.2f, 0.18f * sin(t * 0.25f));
        for (int k = 0; k < 6; k++) {
            for (int i = 0; i <= 24; i++) {
                float f = i / 24f, u = f * ease(t / 17f), a = k * TAU / 6 + u * 4.2f + t * 0.14f, rr = r * u;
                m.point(x * (1 - u) + cos(a) * rr, mix(3.0f, 0.2f, clamp(u * 2.4f)) + 3.6f * smooth((u - 0.55f) / 0.45f), sin(a) * rr, (0.09f + 0.16f * f) * sin(PI * clamp(f * 0.95f + 0.02f)), alpha(k % 3 == 0 ? PINK : k % 3 == 1 ? BUTTER : SKYB, gone));
            }
            m.ribbon(RIBBON, false, 5, -t * 0.05f);
        }
        for (int i = 0, n = m.some(14, 8); i < n; i++) {
            float u = ease((t - 5 - i * 0.3f) / 14f), a = i * TAU / n + t * 0.05f, rr = r * 0.7f * u;
            if (u <= 0.02f) continue;
            PaintFigure.rest(); PaintFigure.bend(0, t * 0.1f + i, t * 0.14f, 0);
            put(m, SWEET[i % 4], x * (1 - u) + cos(a) * rr, 0.6f + 3.2f * sin(PI * u * 0.8f), sin(a) * rr, 0.075f * gone, FACE, 0);
            mist(m, cos(a) * r * u, 0.5f, sin(a) * r * u, 0.6f + u, PASTEL[i % 4], gone * 0.9f, i, t);
        }
        ring(m, 0, 0.07f, 0, r * ease(t / 18f), 0.45f, PINK, t * 0.04f, gone);
        float flash = (t - 9) / 10f; if (flash > 0 && flash < 1) { m.wave(x, 3.0f, 0, 1, 0, 0, 4.0f, flash, PINK); sparks(m, x, 3, 0, 4, flash, 24, 4, WHITE, HOT); }
    }

    /** Inside Glamour World: rainbow arches over a candy land, giant lollipop trees, drifting sheep, a sleeping moon and one great eye that never shuts. */
    private void wonderland(MagicMesh m, float t, float dur, float r) {
        float in = ease(t / 24f), gone = 1 - smooth((t - dur + 16) / 16f), on = in * gone, turn = t * 0.004f, high = r * 0.62f;
        for (int k = 0; k < 4; k++) {                                                        // rainbow arches from rim to rim
            float a = k * PI / 4 + turn + 0.4f;
            for (int b = 0; b < 2; b++) {
                int n = 20;
                for (int i = 0; i <= n; i++) { float f = i / (float) n, g = PI * f, rr = cos(g) * r * (1 - b * 0.045f); m.point(cos(a) * rr, sin(g) * high * (1 - b * 0.07f) * in, sin(a) * rr, 0.28f, alpha(PASTEL[(k + b) % 4], gone * 0.95f)); }
                m.ribbon(RIBBON, false, 8, -t * 0.015f);
            }
        }
        for (int i = 0; i < 8; i++) {
            float a = i * TAU / 8 + turn + 0.35f, x = cos(a) * r * 0.9f, z = sin(a) * r * 0.9f;
            toy(m, LOLLY[i % 3], x, 0, z, (i % 3 == 2 ? 0.2f : 0.17f) * on, atan(-x, -z), 0, 0.09f * sin(t * 0.05f + i));
            mist(m, x, 0.5f, z, 2.2f * in, PASTEL[(i + 1) % 4], 0.85f * gone, i, t * 0.3f);
        }
        float ex = r * 0.72f, ey = high * 0.55f + 0.3f * sin(t * 0.05f), blink = 1 - span(frac(t / 70f) * 70, 0, 3, 4, 8);
        PaintFigure.rest(); lids(blink); PaintFigure.bend(1, 0, 0.3f * sin(t * 0.03f), 0);
        put(m, EYE, ex, ey, -r * 0.22f, 0.17f * on, atan(-ex, r * 0.22f), 0.25f);
        float mx = r * 0.62f, mz = r * 0.5f;
        toy(m, MOON_FIG, mx, high * 0.42f + 0.4f * sin(t * 0.035f), mz, 0.17f * on, atan(-mx, -mz), 0, 0.1f * sin(t * 0.04f));
        for (int i = 0, n = m.some(5, 3); i < n; i++) {
            float a = i * TAU / n + t * 0.011f + 1, rr = r * (0.45f + 0.12f * (i % 2)), y = 3.6f + 2.2f * rnd(i, 3) + 0.6f * sin(t * 0.07f + i);
            PaintFigure.rest(); PaintFigure.bend(2, 0.5f * sin(t * 0.12f + i), 0, 0); PaintFigure.bend(3, -0.5f * sin(t * 0.12f + i), 0, 0);
            put(m, SHEEP[i % 3], cos(a) * rr, y, sin(a) * rr, 0.085f * on, -a, 0.15f * sin(t * 0.07f + i));
        }
        toy(m, HAT, -r * 0.35f, high * 0.8f, r * 0.35f, 0.14f * on, t * 0.02f, 0, 0.25f * sin(t * 0.04f));
        for (int i = 0, n = m.some(28, 12); i < n; i++) { float a = i * 2.39996f, rr = r * (0.2f + 0.72f * rnd(i, 7)), y = 1.5f + frac(rnd(i, 8) + t * 0.004f) * high; glint(m, cos(a) * rr, y, sin(a) * rr, 0.4f * on * (0.5f + 0.5f * sin(t * 0.15f + i * 3)), i % 2 == 0 ? WHITE : PINK); }
        ring(m, 0, 0.08f, 0, r * 0.95f * in, 0.45f, PINK, turn * 4, gone); ring(m, 0, 0.1f, 0, r * 0.9f * in, 0.3f, MINT, -turn * 6, gone);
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
                else hatSwallow(m, t, dur);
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

    /** Pulled into Glamour World: a witch hat drops over the dreamer's head in a twist of candy ribbon. */
    private void hatSwallow(MagicMesh m, float t, float dur) {
        float fall = ease(t / (dur * 0.5f)), away = smooth((t - dur + 5) / 5f), y = mix(4.5f, 0.55f, fall);
        toy(m, HAT, 0, y, 0, 0.085f * pop(t / 4f) * (1 - away), t * 0.3f, 0, 0.14f * sin(t * 0.4f));
        for (int k = 0; k < 4; k++) { for (int i = 0; i <= 18; i++) { float f = i / 18f, a = k * TAU / 4 + f * 6 - t * 0.4f, rr = 1.55f * sin(PI * (0.2f + 0.6f * f)); m.point(cos(a) * rr, -1 + (y + 1) * f, sin(a) * rr, 0.2f * sin(PI * f), alpha(k % 2 == 0 ? PINK : BUTTER, 1 - away)); } m.ribbon(RIBBON, false, 3, 0); }
        float e = (t - dur * 0.45f) / (dur * 0.5f); if (e > 0 && e < 1) { m.wave(0, -0.9f, 0, 0, 1, 0, 2.8f, e, PINK); sparks(m, 0, 0.4f, 0, 2.6f, e, 20, 8, WHITE, HOT); }
        for (int i = 0; i < 5; i++) { float a = i * TAU / 5 - t * 0.15f; PaintFigure.rest(); PaintFigure.bend(0, t * 0.1f, t * 0.2f + i, 0); put(m, SWEET[i % 3], cos(a) * 1.9f, 0.2f + 0.5f * sin(t * 0.3f + i), sin(a) * 1.9f, 0.04f * pop(t / 6f) * (1 - away), FACE, 0); }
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
}
