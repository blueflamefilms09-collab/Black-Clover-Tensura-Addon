package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Food Magic: giant blocky dishes and cutlery, steam and sauce, a laid feast, and the wolf that eats spells. */
final class FoodSpells extends MagicArt {
    private static final String[] PAGES = {"food_strike", "fork_skewer", "carving_cleave", "pie_barrage", "rotten_feast", "starving_rush", "hearty_meal", "full_stomach", "silver_platter",
        "banquet_table", "glutton_s_banquet", "midnight_feast", "mana_munch", "restoring_plate", "spice_burst", "syrup_flood"};
    private static final int KIT = NAMES.length - 1;
    private static PaintFigure fig(String n) { return new PaintFigure("food_" + n, KIT); }
    private static final PaintFigure DRUM = fig("drum"), FORK = fig("fork"), KNIFE = fig("knife"), PIE = fig("pie"), PLATE = fig("plate"), ROTTEN = fig("rotten"), FLY = fig("fly"), BONES = fig("fishbone"),
        PLATTER = fig("platter"), CLOCHE = fig("cloche"), ROAST = fig("roast"), BOWL = fig("bowl"), BREAD = fig("bread"), APPLE = fig("apple"), CHEESE = fig("cheese"), CAKE = fig("cake"), CUPCAKE = fig("cupcake"),
        CANDLE = fig("candle"), TABLE = fig("table"), OMURICE = fig("omurice"), CHILI = fig("chili"), JUG = fig("jug"), PANCAKE = fig("pancake"), HEART = fig("heart"), PLUS = fig("plus"), MOON_FIG = fig("moon"),
        JAWS = fig("jaws"), WOLF = fig("wolf"), PUP = fig("pup"), GHEART = fig("goldheart");

    private static final int GOLD = 0xFFFFC04A, CREAM = 0xFFFFF4DC, WHITE = 0xFFFFFFFF, BROWN = 0xFF7A3808, GRAVY = 0xFFD08420, SILVER = 0xFFD8E6FA, STEEL = 0xFF7A8CB0, MANA = 0xFF40B8FF,
        DEEP = 0xFF1450C0, ROT = 0xFF86A81C, MUCK = 0xFF3A4410, AMBER = 0xFFFFA81C, SYRUP = 0xFF8A3E02, CHILI_RED = 0xFFE4281A, FIRE = 0xFFFF8A18, LEAFG = 0xFF6CE058, NAVY = 0xFF1C2460;

    @Override String[] pages() { return PAGES; }

    // ------------------------------------------------------------------ shared pieces
    private static void put(MagicMesh m, PaintFigure f, float x, float y, float z, float s, float yaw, float tip) {
        if (s > 0.002f) f.draw(m, x, y, z, s, yaw, tip, -99, 99, 0.1f, 0xFFFFFFFF);
    }
    /** A still figure, turned in its own frame first (rx, ry, rz) round its middle, then yaw and tip. */
    private static void toy(MagicMesh m, PaintFigure f, float x, float y, float z, float s, float yaw, float tip, float rx, float ry, float rz) {
        PaintFigure.rest(); PaintFigure.bend(0, rx, ry, rz); put(m, f, x, y, z, s, yaw, tip);
    }
    private static void still(MagicMesh m, PaintFigure f, float x, float y, float z, float s, float yaw) { toy(m, f, x, y, z, s, yaw, 0, 0, 0, 0); }
    /** 0 for what would sit on the viewer's nose, 1 from a few blocks off. */
    private static float near(MagicMesh m, float x, float y, float z) { return smooth((len(m.eye(0) - x, m.eye(1) - y, m.eye(2) - z) - 2.0f) / 3.0f); }
    /** Grows fast past its size and settles. */
    private static float pop(float t) { if (t <= 0) return 0; if (t >= 1) return 1; float u = t - 1; return 1 + 2.7f * u * u * u + 1.7f * u * u; }
    private static void glint(MagicMesh m, float x, float y, float z, float r, int c) {
        if (r < 0.02f) return;
        m.sprite(SPARK, true, x, y, z, r, 0, c); m.sprite(SOFT, true, x, y, z, r * 0.4f, 0, alpha(c, 0.7f));
    }
    /** A flat band ring lying on the ground, dark under and bright over. */
    private static void ring(MagicMesh m, float x, float y, float z, float r, float wide, int c, float turn, float on) {
        if (on <= 0.02f || r < 0.05f) return;
        int n = Math.max(12, m.some(36, 12));
        for (int i = 0; i <= n; i++) { float a = i * TAU / n + turn; m.point(x + cos(a) * r, y, z + sin(a) * r, wide, alpha(c, on)); }
        m.blade(RIBBON, false, 6, turn, 0, 0.001f, 0);
    }
    /** A column of warm steam that curls up. */
    private static void steam(MagicMesh m, float x, float y, float z, float high, float wide, float t, int seed, float on) {
        if (on <= 0.03f || high < 0.05f) return;
        int n = 8;
        for (int i = 0; i <= n; i++) {
            float f = i / (float) n, sw = wide * (0.4f + 1.4f * f) * sin(f * 5.2f - t * 0.22f + seed * 1.9f);
            m.point(x + sw, y + high * f, z + sw * 0.6f * cos(seed * 2.0f), wide * (0.5f + 1.5f * f) * (1 - f * f * 0.8f), alpha(0xFFFFF8EC, on * sin(PI * clamp(0.08f + 0.92f * f)) * 0.95f));
        }
        m.ribbon(SMOKE, false, 1.0f, -t * 0.03f + seed * 0.31f);
    }
    /** Crumbs and morsels thrown from a place: small firm cubes. */
    private static void crumbs(MagicMesh m, float x, float y, float z, float reach, float e, int many, int salt, float size, float ground, int dark, int light) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, n = m.some(many, many / 3); i < n; i++) {
            float a = i * 2.39996f + salt, d = reach * (0.3f + 0.7f * rnd(i, salt)) * ease(e), up = reach * (0.5f + 0.8f * rnd(i, salt + 3));
            float px = x + cos(a) * d, pz = z + sin(a) * d, py = Math.max(ground, y + up * 4 * e * (1 - e) - e * e * (y - ground)), s = size * (0.6f + 0.7f * rnd(i, salt + 5)) * (1 - smooth((e - 0.7f) * 3.4f)), w = a + e * 9;
            box(m, px, py, pz, cos(w) * s, sin(w) * s, 0, -sin(w) * s, cos(w) * s, 0, 0, 0, s, dark, light, 1);
        }
    }
    /** A thick sauce ribbon from the point behind a thing to it. */
    private static void sauce(MagicMesh m, float x, float y, float z, float back, float wide, float wave, float t, int k, int dark, int light, float on) {
        if (on <= 0.03f || back < 0.2f) return;
        int n = 10;
        for (int i = 0; i <= n; i++) {
            float f = i / (float) n, u = 1 - f, a = t * 0.7f + k * TAU / 3 + u * 5.0f, r = wave * (0.3f + u);
            m.point(x - back * u, y + sin(a) * r * 0.7f, z + cos(a) * r, wide * (0.15f + 0.85f * f), alpha(blend(dark, light, f), on * (0.25f + 0.75f * f)));
        }
        m.ribbon(RIBBON, false, 2, -t * 0.09f);
    }
    /** A digit of the jaws: how wide they gape, 0 shut .. 1 wide. */
    private static void jaws(MagicMesh m, float x, float y, float z, float s, float yaw, float tip, float open) {
        PaintFigure.rest(); float a = -0.03f + 0.85f * open; PaintFigure.bend(1, -a, 0, 0); PaintFigure.bend(2, a, 0, 0); put(m, JAWS, x, y, z, s, yaw, tip);
    }

    // ------------------------------------------------------------------ casts
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        FlowSoft.floor = FlowSoft.AIR;
        switch (spell) {
            case 0 -> strike(m, t, dur, len);
            case 1 -> skewer(m, t, dur, len);
            case 3 -> pieFly(m, t, dur, len);
            case 4 -> rottenFly(m, t, dur, len);
            case 5 -> rush(m, t, dur, len);
            case 12 -> munch(m, t, dur, len);
            default -> { return false; }
        }
        return true;
    }

    /** Feast Strike: a cloche flips up beside the shoulder and a great roast drumstick flies out of it end over end, gravy streaming. */
    private void strike(MagicMesh m, float t, float dur, float len) {
        float f = clamp(t / dur), x = mix(1.3f, len, f), off = 1 - ease(x / 10f), y = 0.25f * off, z = 1.5f * off, gone = 1 - smooth((t - dur + 3) / 3f);
        // the serving: plate and lid at the shoulder
        float open = ease(t / 5f), lid = 1 - smooth((t - 8) / 6f);
        if (lid > 0.02f) {
            still(m, PLATE, 1.6f, -0.62f, 1.7f, 0.075f * pop(t / 3f) * lid, 0);
            toy(m, CLOCHE, 1.3f - 0.3f * open, -0.45f + 1.7f * open, 1.9f + 0.5f * open, 0.07f * lid, 0, 0, -0.4f * open, 0, 0.75f * open);
            for (int i = 0; i < 3; i++) steam(m, 1.5f + 0.3f * i, -0.45f, 1.2f + 0.45f * i, 2.2f * ease(t / 8f), 0.2f, t, i, lid);
        }
        float o = t / 8f; if (o < 1) sparks(m, 1.4f, 0.2f, 0.8f, 2.6f, o, 18, 5, CREAM, GOLD);
        float spray = t / 12f;
        if (spray < 1) {                                                                          // the garnish flies with it: carrots, peas, tomatoes and drops of gravy, wide
            FlowWet.dye(0xFF5A2804, GRAVY, CREAM);
            float keep = 1 - smooth((spray - 0.65f) * 2.9f);
            for (int i = 0, n = m.some(22, 12); i < n; i++) {
                float a = i * 2.39996f, q = (0.9f + 1.7f * rnd(i, 3)) * ease(spray), px = 1.2f + (0.6f + 1.6f * rnd(i, 7)) * spray, py = sin(a) * q * 0.85f + 0.35f - 1.5f * spray * spray, pz = cos(a) * q, c = (0.09f + 0.07f * rnd(i, 5)) * keep, w = a + t * 0.6f;
                if (i % 4 == 0) FlowWet.glob(m, px, py, pz, 0.3f, sin(a), cos(a), c * 1.4f, 1.3f * (1 - spray), t, i, 6, 1);
                else box(m, px, py, pz, cos(w) * c, sin(w) * c, 0, -sin(w) * c, cos(w) * c, 0, 0, 0, c, i % 4 == 1 ? 0xFFB84004 : i % 4 == 2 ? 0xFF246A10 : 0xFF8A0808, i % 4 == 1 ? 0xFFFFA428 : i % 4 == 2 ? 0xFF90E848 : 0xFFF04830, 1);
            }
        }
        if (gone <= 0.02f) return;
        float s = 0.135f * pop(t / 3f) * gone;
        for (int k = 0; k < 3; k++) sauce(m, x - 0.6f, y, z, Math.min(x - 1.0f, 7.5f), 0.34f, 0.85f, t, k, 0xFF5A2804, k == 1 ? CREAM : GRAVY, gone);
        toy(m, DRUM, x, y, z, s, PI / 2, 0, -t * 0.85f, 0, 0.25f);
        for (int i = 0, n = m.some(10, 5); i < n; i++) {                                          // bites of bread and meat that trail it
            float u = frac(i / 10f + t * 0.13f), px = x - 0.8f - 5.5f * u, a = i * 2.4f + t * 0.3f, r = 0.5f + 1.0f * u;
            if (px < 1.2f) continue;
            float c = 0.11f * (1 - u) + 0.03f;
            box(m, px, y + sin(a) * r * 0.7f - 0.8f * u * u, z + cos(a) * r, cos(a) * c, sin(a) * c, 0, -sin(a) * c, cos(a) * c, 0, 0, 0, c, i % 2 == 0 ? 0xFF7A3008 : 0xFFB87820, i % 2 == 0 ? 0xFFE88830 : 0xFFFFE08A, gone);
        }
        steam(m, x - 0.5f, y + 0.4f, z, 1.5f, 0.2f, t, 7, 0.7f * gone);
        m.halo(x + 0.6f, y, z, 0.8f, 1.5f * gone, alpha(GOLD, 0.45f));
    }

    /** Giant Fork: a silver fork as tall as a doorway, thrown point first from the other shoulder, drawing the mana out as it goes. */
    private void skewer(MagicMesh m, float t, float dur, float len) {
        float f = clamp(t / dur), x = mix(3.6f, len, f), off = 1 - ease(x / 18f), y = 0.3f, z = -1.7f * sin(PI * clamp(0.2f + 0.8f * f)) - 0.3f * off, gone = 1 - smooth((t - dur + 2.5f) / 2.5f);
        for (int i = 0; i < 3; i++) {                                                             // four slashes, one a tine, torn in the air where it passes
            float px = 2.0f + 3.2f * i, age = t - i * 1.6f;
            if (age < 0) continue;
            float fade = 1 - smooth((age - 7) / 7f), big = (1.25f - 0.15f * i) * (0.6f + 0.4f * ease(age / 4f)), cz = -0.5f * (2 - i);
            if (fade <= 0.03f) continue;
            for (int k = 0; k < 4; k++) {
                float zz = cz + (k - 1.5f) * 0.85f * big;
                for (int j = 0; j <= 6; j++) { float g = j / 6f; m.point(px, mix(1.5f, -1.0f, g) * big, zz + 0.55f * big * (g - 0.5f) + 0.2f * sin(PI * g), 0.3f * sin(PI * clamp(0.08f + 0.84f * g)) * fade + 0.01f, alpha(j < 2 ? 0xFF2A3A66 : j < 5 ? SILVER : DEEP, fade)); }
                m.blade(RIBBON, false, 1, 0, 0, 0.3f, 1);
                for (int j = 0; j <= 6; j++) { float g = j / 6f; m.point(px, mix(1.5f, -1.0f, g) * big, zz + 0.55f * big * (g - 0.5f) + 0.2f * sin(PI * g), 0.11f * sin(PI * clamp(0.08f + 0.84f * g)) * fade + 0.01f, alpha(WHITE, fade)); }
                m.ribbon(RIBBON, true, 1, 0);
            }
        }
        float o = t / 7f; if (o < 1) glint(m, 2.0f, 0.4f, -1.4f, 1.2f * (1 - o), WHITE);
        if (gone <= 0.02f) return;
        for (int k = 0; k < 8; k++) {                                                             // the wind of the throw: straight hard lines round it
            float a = k * TAU / 8 + 0.3f, r = 1.15f + 0.35f * (k % 2), back = Math.min(x - 0.8f, 6.5f + k % 3), head = x - 1.0f - 0.6f * (k % 3);
            if (back < 0.5f) continue;
            m.point(head - back, y + sin(a) * r * 1.4f, z + cos(a) * r * 1.4f, 0.04f, alpha(WHITE, 0)); m.point(head, y + sin(a) * r * 1.2f, z + cos(a) * r * 1.2f, 0.24f, alpha(k % 2 == 0 ? WHITE : GOLD, gone)); m.ribbon(STREAK, false, 1, 0);
        }
        for (int k = 0; k < 2; k++) sauce(m, x - 3.0f, y, z, Math.min(x - 3.2f, 9f), 0.45f, 0.9f, t, k * 2, DEEP, MANA, gone);
        float scratch = 1 - smooth((t - 11) / 5f), far = Math.min(x, 13);
        if (scratch > 0.03f && far > 2) for (int k = 0; k < 4; k++) {                               // it leaves four scratches in the air, one for each tine
            float side = (k < 2 ? -1 : 1) * (k == 0 || k == 3 ? 2.3f : 1.25f), hy = -0.2f + 0.5f * (k % 2);
            for (int i = 0; i <= 10; i++) { float g = i / 10f, at = mix(0.8f, far, g); m.point(at, hy, side * (1 - 0.6f * g * g), (0.02f + 0.24f * g * (1 - g * g) * 2) , alpha(i > 7 ? WHITE : k % 3 == 0 ? STEEL : SILVER, scratch * (0.3f + 0.7f * g))); }
            m.ribbon(STREAK, false, 1, 0);
        }
        toy(m, FORK, x, y, z, 0.155f * pop(t / 4f) * gone, PI / 2, 0, 0, 0, 0.75f + 0.1f * sin(t));
        for (int i = 0, n = m.some(10, 5); i < n; i++) {                                          // drops of mana it drags off
            float u = frac(i / 10f + t * 0.11f), px = x + 1.6f - 6f * u, a = i * 2.4f;
            if (px < 1.4f) continue;
            FlowWet.dye(DEEP, MANA, WHITE); FlowWet.glob(m, px, y + sin(a) * (0.8f + 0.5f * u) - u * u, z + cos(a) * (0.8f + 0.5f * u), -1, 0, 0, 0.13f * (1 - u) + 0.03f, 1.6f, t, i, 5, gone);
        }
        glint(m, x + 3.0f, y + 0.4f, z, 0.8f * gone, WHITE);
    }

    /** Pie Barrage: a cream pie tin spinning flat through the air, cream peeling off it. */
    private void pieFly(MagicMesh m, float t, float dur, float len) {
        float f = clamp(t / dur), x = mix(1.6f, len, f), y = 1.3f * sin(PI * f), z = 1.6f * sin(PI * clamp(0.2f + 0.8f * f)), gone = 1 - smooth((t - dur + 2) / 2f);
        float o = t / 11f;
        if (o < 1) for (int i = 0, n = m.some(12, 7); i < n; i++) {                              // cream thrown off the launch, falling in a wide fan
            float a = i * TAU / 12 + 0.25f, q = (1.0f + 1.4f * rnd(i, 4)) * ease(o), px = 1.2f + 1.4f * o + 0.5f * rnd(i, 7), up = sin(a) * q * 0.8f - 1.2f * o * o;
            FlowWet.dye(0xFFE0C498, WHITE, WHITE); FlowWet.glob(m, px, up, cos(a) * q, 0.3f, sin(a), cos(a), (0.26f - 0.1f * o) * (0.6f + 0.6f * rnd(i, 2)), 1.1f * (1 - o), t, i, 6, 1 - smooth((o - 0.6f) * 2.5f));
        }
        crumbs(m, 1.3f, 0, 0, 1.6f, t / 8f, 8, 2, 0.11f, -1.5f, 0xFFA86818, 0xFFFFD870);
        if (t < 9) m.wave(1.8f, 0.1f, 0.6f, 1, 0, 0, 2.3f, t / 9f, CREAM);
        if (gone <= 0.02f) return;
        for (int k = 0; k < 2; k++) sauce(m, x - 0.8f, y, z, Math.min(x - 1.3f, 6f), 0.42f, 0.8f, t, k * 2, 0xFFE8CC9C, WHITE, gone);
        toy(m, PIE, x, y, z, 0.135f * pop(t / 3f) * gone, PI / 2, 0, -1.05f + 0.18f * sin(t * 0.8f), t * 0.9f, 0);
        for (int i = 0, n = m.some(8, 4); i < n; i++) {
            float u = frac(i / 8f + t * 0.12f), px = x - 0.9f - 4.2f * u, a = i * 2.4f;
            if (px < 1.2f) continue;
            FlowWet.dye(0xFFE0C498, WHITE, WHITE); FlowWet.glob(m, px, y + sin(a) * 1.0f - 1.1f * u * u, z + cos(a) * 1.1f, -1, 0, 0, 0.3f * (1 - u) + 0.05f, 1.0f, t, i, 5, gone);
        }
    }

    /** Rotten Feast: a month old dish wobbles through the air in its own stink, flies round it. */
    private void rottenFly(MagicMesh m, float t, float dur, float len) {
        float f = clamp(t / dur), x = mix(1.6f, len, f), off = 1 - ease(x / 12f), y = 1.5f * sin(PI * f) + 0.1f, z = 1.7f * sin(PI * clamp(0.2f + 0.8f * f)), gone = 1 - smooth((t - dur + 2.5f) / 2.5f);
        float o = t / 12f;
        if (o < 1) for (int i = 0, n = m.some(9, 6); i < n; i++) {                                // a belch of stink from the lifted lid
            float a = i * TAU / 9 + 0.6f, q = 0.5f + 1.5f * ease(o) * (0.7f + 0.3f * (i % 2));
            FlowSoft.puff(m, 1.5f + 0.4f * (i % 3), sin(a) * q * 0.7f, cos(a) * q, (0.25f + 0.4f * ease(o)) * (1 - smooth((o - 0.5f) * 2)), MUCK, i % 3 == 0 ? 0xFFD0E848 : 0xFF8AA41E, 1, i, t);
        }
        crumbs(m, 1.4f, 0, 0.4f, 1.8f, t / 10f, 10, 9, 0.11f, -1.5f, 0xFF2A3A06, 0xFFB8C834);
        if (t < 9) { m.wave(1.8f, 0.3f, 0.7f, 1, 0, 0, 2.6f, t / 9f, ROT); m.wave(2.6f, 0.4f, 0.8f, 1, 0, 0, 1.7f, t / 9f, 0xFFE8FF70); }
        if (gone <= 0.02f) return;
        for (int i = 0, n = m.some(11, 6); i < n; i++) {                                          // the stink it leaves
            float u = i / 11f, px = x - 0.7f - 7.0f * u;
            if (px < 1.1f) continue;
            FlowSoft.puff(m, px, y + 0.4f * sin(i * 1.7f + t * 0.3f) - 0.5f * u, z + (i % 2 == 0 ? 1 : -1) * (0.3f + 1.4f * u), 0.6f + 0.7f * u, MUCK, i % 3 == 0 ? 0xFFC4D840 : 0xFF86A020, gone * (1 - 0.6f * u), i, t);
        }
        for (int k = 0; k < 2; k++) sauce(m, x - 1.0f, y, z, Math.min(x - 1.5f, 7f), 0.45f, 1.3f, t, k * 2, MUCK, 0xFFB0D028, gone);
        for (int i = 0, n = m.some(6, 3); i < n; i++) {                                          // the swarm it left by the hand
            float a = t * (0.4f + 0.06f * i) + i * 1.3f, fade = 1 - smooth((t - 12) / 8f);
            still(m, FLY, 2.0f + 0.5f * i, 0.4f * sin(a * 1.7f + i), cos(a) * (1.3f + 0.2f * i), 0.05f * fade * pop(t / 3f), -a);
        }
        toy(m, ROTTEN, x, y, z, 0.165f * pop(t / 3f) * gone, PI / 2, 0, -0.75f + 0.25f * sin(t * 0.55f), t * 0.45f, 0.2f * sin(t * 0.4f));
        for (int i = 0, n = m.some(5, 3); i < n; i++) {
            float a = t * (0.55f + 0.08f * i) + i * TAU / 5, r = 1.9f + 0.3f * sin(t * 0.7f + i);
            still(m, FLY, x + cos(a) * r, y + 0.5f * sin(t * 0.9f + i * 2) + 0.4f, z + sin(a) * r, 0.07f * gone, -a);
        }
    }

    /** Starving Rush: a lunge marked by great jaws snapping shut one after another down the lane, to the plate at its end. */
    private void rush(MagicMesh m, float t, float dur, float len) {
        float gone = 1 - smooth((t - dur + 5) / 5f);
        float o = t / 7f; if (o < 1) { m.wave(0.8f, -0.2f, 0, 1, 0, 0, 2.4f, o, GOLD); }
        float run = ease(t / 7f) * len;
        for (int k = -1; k <= 1; k += 2) for (int h = 0; h < 2; h++) {                           // the rush itself
            float zz = k * (1.0f + 0.35f * h), yy = -0.35f + 0.75f * h, tail = Math.max(0, run - 6.0f);
            m.point(tail, yy, zz, 0.02f, alpha(FIRE, 0)); m.point((tail + run) / 2, yy, zz * 1.1f, 0.17f, alpha(FIRE, gone)); m.point(run, yy, zz * 0.7f, 0.05f, alpha(CREAM, gone)); m.ribbon(RIBBON, false, 2, -t * 0.1f);
        }
        int many = 3;
        for (int i = 0; i < many; i++) {
            float x = mix(1.9f, len - 1.9f, i / (float) (many - 1)), born = 1.5f + i * 3.6f, a = t - born, in = pop(a / 3f) * (1 - smooth((a - 8) / 4f));
            if (in <= 0.02f) continue;
            float open = a < 4 ? ease(a / 4f) : 1 - smooth((a - 4) / 1.6f), side = i % 2 == 0 ? 1 : -1;
            jaws(m, x, 0.0f, side * 0.35f, 0.1f * in, -PI / 2 + side * 0.65f, 0, open);
            if (a > 5) { float e = (a - 5) / 7f; crumbs(m, x, 0, side * 0.35f, 2.0f, e, 9, i * 7, 0.11f, -1.0f, 0xFF7A3808, 0xFFFFC860); m.wave(x, 0, side * 0.35f, 1, 0, 0, 1.9f, clamp(e * 1.3f), CREAM); }
        }
        // the plate it was all for, gone in two bites
        float px = len + 1.7f, eat = smooth((t - 11) / 5f);
        still(m, PLATE, px, -0.9f, 0, 0.085f * pop((t - 1) / 4f) * gone, 0);
        if (eat < 1) toy(m, DRUM, px, -0.25f, 0, 0.065f * (1 - 0.8f * eat) * pop((t - 1) / 4f), PI / 2 + 0.7f, 0, -0.5f, 0, 0);
        steam(m, px, -0.6f, 0.3f, 2.4f, 0.2f, t, 3, gone * (1 - eat));
        crumbs(m, px, -0.4f, 0, 1.6f, (t - 11) / 9f, 8, 31, 0.1f, -1.0f, 0xFF8A3A0A, 0xFFF0A040);
    }

    /** Mana Munch: a hungry wolf pup's head flies out chomping, leaving bites of blue mana behind it. */
    private void munch(MagicMesh m, float t, float dur, float len) {
        float f = clamp(t / dur), x = mix(1.5f, len, f), off = 1 - ease(x / 11f), y = 0.15f * off + 0.15f * sin(t * 0.9f), z = 1.6f * off, gone = 1 - smooth((t - dur + 3) / 3f);
        float o = t / 8f; if (o < 1) sparks(m, 1.4f, 0.2f, 1.0f, 2.2f, o, 14, 4, WHITE, MANA);
        if (gone <= 0.02f) return;
        for (int k = 0; k < 3; k++) sauce(m, x - 0.6f, y, z, Math.min(x - 1.0f, 8f), 0.24f, 0.7f, t, k, DEEP, k == 0 ? WHITE : MANA, gone);
        float chomp = 0.5f + 0.5f * sin(t * 1.5f);
        PaintFigure.rest(); PaintFigure.bend(1, 0.85f * chomp, 0, 0); PaintFigure.bend(0, -0.3f * chomp, 0, 0);
        put(m, PUP, x, y, z, 0.1f * pop(t / 3f) * gone, PI / 2 + 0.25f * sin(t * 0.4f), 0);
        for (int i = -1; i < 3; i++) {                                                            // the bites it has taken out of the air: two rows of tooth marks
            float px = i < 0 ? 1.5f : 2.4f + 3.3f * i, born = i < 0 ? 0 : (px - 1.5f) / Math.max(1, len - 1.5f) * dur, age = t - born;
            if (age < 0) continue;
            float fade = (1 - smooth((age - 11) / 8f)) * gone, R = i < 0 ? 2.1f : 1.6f - 0.2f * i, shut = 0.3f * smooth(age / 3f);
            if (fade <= 0.03f) continue;
            for (int row = -1; row <= 1; row += 2) {
                for (int j = 0; j < 7; j++) {
                    float a = 0.55f + (PI - 1.1f) * j / 6f, py = row * (0.5f + sin(a) * R * 0.55f - shut), pz = cos(a) * R, h = R * (j == 1 || j == 5 ? 0.46f : 0.27f) * fade, w = R * 0.12f * fade;
                    for (int st = 0; st < 3; st++) box(m, px, py - row * h * (0.17f + 0.33f * st), pz, 0, 0, w * (1 - 0.32f * st), 0, h * 0.17f, 0, w * 0.5f * (1 - 0.3f * st), 0, 0, 0xFFA8D0F0, WHITE, 1);
                    m.point(px, py + row * 0.1f, pz, 0.2f * fade, alpha(j % 2 == 0 ? MANA : DEEP, fade));
                }
                m.blade(RIBBON, false, 1, 0, 0.6f, 0.6f, 0);
            }
        }
        m.halo(x, y, z, 0.8f, 1.5f * gone, alpha(MANA, 0.6f));
    }

    // ------------------------------------------------------------------ zones
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        FlowSoft.floor = 0;
        switch (spell) {
            case 2 -> cleave(m, t, dur);
            case 4 -> stench(m, t, dur, r);
            case 6 -> meal(m, t, dur, r);
            case 7 -> stuffed(m, t, dur);
            case 8 -> platter(m, t, dur, r);
            case 9 -> table(m, t, dur, r);
            case 10 -> wolf(m, t, dur, r);
            case 11 -> midnight(m, t, dur, r);
            case 13 -> restoring(m, t, dur, r);
            case 14 -> spice(m, t, dur, r);
            case 15 -> syrup(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }

    /** Carving Knife: a knife the length of a plank swept flat across the whole front, a wide silver cut after it and everything on the table sliced. */
    private void cleave(MagicMesh m, float t, float dur) {
        float go = smooth((t - 1.5f) / 6.5f), a = mix(-1.45f, 1.35f, go), on = pop(t / 2.5f) * (1 - smooth((t - dur + 4) / 4f)), y = 1.0f + 0.25f * (1 - go);
        if (on > 0.02f) toy(m, KNIFE, cos(a) * 2.5f, y, sin(a) * 2.5f, 0.062f * on, PI / 2 - a, 0, 0, 0, -1.2f);
        float tail = 1 - smooth((t - 9) / 4.5f);
        if (tail > 0.02f && go > 0.02f) for (int k = 0; k < 3; k++) {                             // the cut: three crescents, the widest outermost
            float rr = 4.9f - 1.05f * k, hy = 1.0f - 0.12f * k;
            int n = 22;
            for (int i = 0; i <= n; i++) {
                float f = i / (float) n, b = mix(-1.45f, a, f), w = (k == 0 ? 0.55f : 0.3f) * (float) Math.pow(sin(PI * clamp(f * 0.93f + 0.03f)), 0.7f) * (0.4f + 0.6f * f);
                m.point(cos(b) * rr, hy, sin(b) * rr, w, alpha(k == 0 ? WHITE : k == 1 ? SILVER : GOLD, tail * clamp(f * 1.6f)));
            }
            m.blade(RIBBON, false, 2, -t * 0.05f, 0, 0.35f, 0.0f);
            for (int i = 0; i <= n; i++) {
                float f = i / (float) n, b = mix(-1.45f, a, f), w = (k == 0 ? 0.5f : 0.26f) * sin(PI * clamp(f * 0.93f + 0.03f)) * (0.3f + 0.7f * f);
                m.point(cos(b) * rr, hy - 0.02f, sin(b) * rr, w, alpha(k == 0 ? SILVER : k == 1 ? STEEL : BROWN, tail * clamp(f * 1.6f)));
            }
            m.blade(STREAK, false, 3, -t * 0.08f, 0, 0.0001f, 0);
        }
        // what was on the table, cut in two
        for (int i = 0; i < 6; i++) {
            float b = -1.0f + 2.0f * (i + 0.3f) / 6, born = 1.5f + 6.5f * clamp((b + 1.45f) / 2.8f), e = (t - born) / Math.max(1, dur - born);
            float rr = 3.2f + 1.3f * (i % 2), in = pop((t - 0.5f) / 3f);
            PaintFigure food = i % 3 == 0 ? BREAD : i % 3 == 1 ? CHEESE : ROAST;
            float s = i % 3 == 2 ? 0.045f : 0.055f;
            if (e <= 0) { toy(m, food, cos(b) * rr, 0, sin(b) * rr, s * in, i * 1.3f, 0, 0, 0, 0); continue; }
            if (e >= 1) continue;
            float hop = 1.6f * 4 * e * (1 - e), away = 1.2f * ease(e), keep = 1 - smooth((e - 0.6f) * 2.5f);
            for (int h = -1; h <= 1; h += 2) toy(m, food, cos(b) * (rr + away) + h * 0.3f * ease(e), hop + h * 0.15f * e, sin(b) * (rr + away) + h * 0.45f * ease(e), s * 0.72f * keep, i * 1.3f, 0, 0, 0, h * e * 3.5f);
            sparks(m, cos(b) * rr, 0.7f, sin(b) * rr, 1.1f, clamp(e * 2), 8, i, WHITE, GOLD);
        }
        if (t > 2) { float e = clamp((t - 2) / 10f); crumbs(m, 3.2f, 0.9f, 0, 2.6f, e, 18, 3, 0.1f, 0.05f, 0xFFB87020, CREAM); }
    }

    /** Rotten Feast: the cloud of stink round the spilt dish, green sludge, fish bones, bubbles and flies. */
    private void stench(MagicMesh m, float t, float dur, float r) {
        float in = ease(t / 8f), gone = 1 - smooth((t - dur + 12) / 12f), on = in * gone;
        FlowWet.dye(0xFF222A06, ROT, 0xFFE8FFA0);
        for (int i = 0, n = m.some(9, 5); i < n; i++) {                                           // puddles of it
            float a = i * 2.39996f, q = r * 0.85f * (float) Math.sqrt((i + 0.5f) / 9f), s = (0.45f + 0.3f * rnd(i, 3)) * on;
            FlowWet.glob(m, cos(a) * q, 0.02f - s * 0.55f, sin(a) * q, 0, 1, 0, s, -0.35f, t * 0.6f, i, 8, 1);
        }
        still(m, ROTTEN, 0, 0.15f, 0, 0.09f * in * gone, 0.6f);
        for (int i = 0; i < 4; i++) {
            float a = i * TAU / 4 + 0.8f, q = r * 0.66f;
            if (i % 2 == 0) toy(m, BONES, cos(a) * q, 0.35f, sin(a) * q, 0.07f * on, a, 0, -0.6f, 0, 0.3f);
            else toy(m, ROTTEN, cos(a) * q, 0.1f, sin(a) * q, 0.045f * on, a * 3, 0, 0.25f, 0, 0.2f);
        }
        for (int i = 0, n = m.some(26, 12); i < n; i++) {                                         // the cloud itself, lowest at the rim
            float a = i * 2.39996f + t * (i % 2 == 0 ? 0.028f : -0.02f), q = r * 0.93f * (float) Math.sqrt((i + 0.5f) / 26f), h = 0.35f + 1.35f * rnd(i, 8) * (1 - 0.5f * q / r) + 0.12f * sin(t * 0.13f + i);
            FlowSoft.puff(m, cos(a) * q, h, sin(a) * q, (0.55f + 0.35f * rnd(i, 4)) * on, MUCK, i % 3 == 0 ? 0xFFCADC48 : i % 3 == 1 ? 0xFF8AA41E : 0xFF7A6A28, 0.8f * gone, i, t);
        }
        for (int i = 0, n = m.some(10, 5); i < n; i++) {                                          // stink lines climbing
            float a = i * TAU / 10, q = r * (0.45f + 0.45f * rnd(i, 2)), u = frac(t / 26f + i * 0.37f), y = 0.2f + 2.6f * u, fade = sin(PI * u) * on;
            for (int j = 0; j <= 8; j++) { float g = j / 8f; m.point(cos(a) * q + 0.22f * sin(g * 8 - t * 0.3f + i), y + g * 1.0f, sin(a) * q + 0.22f * cos(g * 8 - t * 0.3f + i), 0.07f * sin(PI * clamp(0.1f + g * 0.85f)), alpha(0xFFD0F03C, fade)); }
            m.ribbon(RIBBON, false, 1, 0);
        }
        for (int i = 0, n = m.some(8, 4); i < n; i++) {
            float a = t * (0.14f + 0.02f * i) * (i % 2 == 0 ? 1 : -1) + i * 2.1f, q = r * (0.35f + 0.55f * rnd(i, 6));
            still(m, FLY, cos(a) * q, 1.2f + 0.8f * sin(t * 0.21f + i * 2.6f) + 0.25f * (i % 3), sin(a) * q, 0.055f * on, i % 2 == 0 ? -a : PI - a);
        }
        float open = t / 10f; if (open < 1) m.wave(0, 0.1f, 0, 0, 1, 0, r, open, ROT);
    }

    /** Hearty Meal: places are laid all round, bowls of stew, loaves and plates rise steaming, and a warm wave runs out to every friend. */
    private void meal(MagicMesh m, float t, float dur, float r) {
        float gone = 1 - smooth((t - dur + 7) / 7f), q = Math.min(r * 0.55f, 4.2f);
        for (int k = 0; k < 2; k++) { float e = (t - k * 7) / 18f; if (e > 0 && e < 1) { ring(m, 0, 0.06f + 0.01f * k, 0, r * ease(e), 0.42f * (1 - e) + 0.08f, k == 0 ? GOLD : 0xFFFF8A3C, t * 0.02f, 1 - e * e); ring(m, 0, 0.09f, 0, r * ease(e) * 0.93f, 0.14f, CREAM, 0, 1 - e); } }
        for (int i = 0; i < 8; i++) {
            float a = i * TAU / 8 + PI / 8, x = cos(a) * q, z = sin(a) * q, in = pop((t - i * 0.7f) / 6f) * gone, up = 0.35f * sin(PI * clamp((t - i * 0.7f) / 9f));
            if (in <= 0.02f) continue;
            still(m, PLATE, x, up, z, 0.095f * in, 0);
            if (i % 4 == 0) still(m, ROAST, x, up + 0.16f, z, 0.08f * in, -a - PI / 2);
            else if (i % 4 == 1) still(m, BOWL, x, up + 0.1f, z, 0.098f * in, -a);
            else if (i % 4 == 2) still(m, BREAD, x, up + 0.16f, z, 0.085f * in, a);
            else still(m, BOWL, x, up + 0.1f, z, 0.098f * in, a * 2);
            steam(m, x, up + 0.8f, z, 2.0f, 0.2f, t, i, in * gone * 0.9f);
            glint(m, x, up + 1.0f, z, 0.55f * (1 - clamp((t - i * 0.7f - 4) / 8f)) * clamp((t - i * 0.7f) / 2f), GOLD);
        }
    }

    /** Full Stomach: the food of a whole table spirals down into the caster, a great gulp, then a golden belly-guard: ribs, absorption hearts and golden apples. */
    private void stuffed(MagicMesh m, float t, float dur) {
        float gone = 1 - smooth((t - dur + 8) / 8f);
        for (int i = 0; i < 8; i++) {
            float u = clamp((t - i * 0.7f) / 10f);
            if (u <= 0 || u >= 1) continue;
            float a = i * TAU / 8 + u * 3.6f, q = 2.6f * (1 - u * u) + 0.3f, y = 0.5f + 1.3f * (1 - u) * sin(u * PI + 0.4f), s = 0.062f * pop(u * 4) * (1 - 0.7f * u * u) * near(m, cos(a) * q, y, sin(a) * q);
            PaintFigure food = i % 6 == 0 ? DRUM : i % 6 == 1 ? BREAD : i % 6 == 2 ? APPLE : i % 6 == 3 ? CHEESE : i % 6 == 4 ? CUPCAKE : BOWL;
            toy(m, food, cos(a) * q, y, sin(a) * q, s, -a, 0, 0, 0, sin(t * 0.3f + i) * 0.4f);
            for (int j = 0; j <= 6; j++) { float v = Math.max(0, u - 0.05f * j), aa = i * TAU / 8 + v * 3.6f, qq = 2.6f * (1 - v * v) + 0.3f, hh = 0.5f + 1.3f * (1 - v) * sin(v * PI + 0.4f); m.point(cos(aa) * qq, hh, sin(aa) * qq, 0.2f * (1 - j / 7f), alpha(GOLD, (1 - j / 7f) * near(m, cos(aa) * qq, hh, sin(aa) * qq))); }
            m.ribbon(RIBBON, false, 1, 0);
        }
        float g = (t - 13) / 10f;
        if (g > 0 && g < 1) { m.wave(0, 0.8f, 0, 0, 1, 0, 4.2f, g, GOLD); ring(m, 0, 0.12f, 0, 4.0f * ease(g), 0.5f * (1 - g) + 0.05f, GOLD, 0, 1 - g * g); sparks(m, 0, 1.4f, 0, 3.6f, g, 24, 12, CREAM, GOLD); }
        float full = pop((t - 13) / 6f) * gone;
        if (full <= 0.02f) return;
        for (int i = 0; i < 6; i++) {                                                             // six ribs of gold arch up over him: the full belly is a wall
            float a = i * TAU / 6 + t * 0.045f, up = ease((t - 13 - i * 0.4f) / 7f);
            for (int layer = 0; layer < 2; layer++) {
                for (int j = 0; j <= 9; j++) { float f = j / 9f * up, q = 2.5f * cos(f * 1.25f), h = 0.05f + 3.0f * sin(f * 1.45f); m.point(cos(a) * q, h, sin(a) * q, (layer == 0 ? 0.2f : 0.07f) * (1 - 0.6f * f) * full * near(m, cos(a) * q, h, sin(a) * q), alpha(layer == 0 ? 0xFFB06800 : 0xFFFFF0A0, gone)); }
                m.ribbon(RIBBON, false, 2, -t * 0.06f);
            }
        }
        ring(m, 0, 0.08f, 0, 2.6f * full, 0.34f, 0xFFB06800, -t * 0.04f, gone); ring(m, 0, 0.11f, 0, 2.6f * full, 0.12f, 0xFFFFF0A0, t * 0.04f, gone);
        for (int i = 0; i < 6; i++) {                                                             // absorption hearts, golden, standing in the gaps
            float a = i * TAU / 6 + t * 0.045f + PI / 6, rise = ease((t - 14 - i * 0.6f) / 6f);
            still(m, GHEART, cos(a) * 2.2f, 0.4f + 0.9f * rise + 0.12f * sin(t * 0.3f + i), sin(a) * 2.2f, 0.085f * full * rise, PI / 2 - a);
        }
        for (int i = 0; i < 3; i++) { float a = i * TAU / 3 - t * 0.1f, x = cos(a) * 1.5f, z = sin(a) * 1.5f, y = 3.1f + 0.12f * sin(t * 0.2f + i * 2); still(m, APPLE, x, y, z, 0.085f * full, -a); m.sprite(SOFT, true, x, y, z, 0.8f * full, 0, alpha(0xFFFFC820, 0.4f * gone)); }
    }

    /** Silver Platter: a great silver dish swung up in front under its flying lid, four more standing guard round the ward, joined by a band of polished silver. */
    private void platter(MagicMesh m, float t, float dur, float r) {
        float up = ease(t / 7f), gone = 1 - smooth((t - dur + 10) / 10f), on = pop(t / 5f) * gone;
        if (on <= 0.02f) return;
        float bob = 0.06f * sin(t * 0.14f);
        toy(m, PLATTER, 2.8f, 0.2f * up + bob, 0, 0.082f * on, PI / 2, 0, -1.4f * (1 - up), 0, 0);
        float lid = 1 - smooth((t - 9) / 7f);
        if (lid > 0.02f) toy(m, CLOCHE, 2.6f - 0.4f * up, 0.7f + 2.6f * ease(t / 12f), 0.9f * ease(t / 12f), 0.11f * pop(t / 3f) * lid, 0, 0, -0.5f * up, 0, 0.9f * up);
        for (int k = 0; k < 4; k++) {                                                             // the lesser dishes going round at the rim
            float a = PI / 4 + t * 0.06f + k * PI / 2, in = pop((t - 2 - k) / 5f) * gone;
            toy(m, PLATTER, cos(a) * r * 0.92f, 0.85f + 0.12f * sin(t * 0.11f + k * 3), sin(a) * r * 0.92f, 0.048f * in * near(m, cos(a) * r * 0.92f, 0.85f, sin(a) * r * 0.92f), PI / 2 - a, 0, -0.1f, 0, 0);
        }
        for (int layer = 0; layer < 2; layer++) {                                                 // the band that runs between them, dark steel under a bright edge
            float wide = (layer == 0 ? 0.3f : 0.09f) * on;
            ring(m, 0, 0.85f + layer * 0.02f, 0, r * 0.9f * ease(t / 8f), wide, layer == 0 ? STEEL : WHITE, t * 0.05f, gone * (layer == 0 ? 0.85f : 1));
        }
        ring(m, 0, 0.05f, 0, r * ease(t / 8f), 0.32f, STEEL, t * 0.012f, gone); ring(m, 0, 0.08f, 0, r * ease(t / 8f) * 0.985f, 0.1f, WHITE, 0, gone);
        for (int i = 0, n = m.some(12, 6); i < n; i++) { float a = i * TAU / n - t * 0.02f, e = frac(t / 22f + i * 0.29f); glint(m, cos(a) * r, 0.15f + 2.2f * e, sin(a) * r, 0.34f * sin(PI * e) * gone, SILVER); }
        float sweep = frac(t / 28f);                                                              // the gleam that runs over the dish
        if (sweep < 0.4f) { float k = sweep / 0.4f; glint(m, 2.84f, 1.1f - 1.5f * k, mix(-1.0f, 1.0f, k), 0.8f * sin(PI * k) * gone, WHITE); }
        if (t < 10) { m.wave(2.75f, 0.5f, 0, 1, 0, 0, 2.8f, t / 10f, SILVER); sparks(m, 2.8f, 0.6f, 0, 2.6f, t / 10f, 16, 6, WHITE, SILVER); }
    }

    /** One of the laid things on a table. */
    private static void dish(MagicMesh m, int k, float x, float y, float z, float in) {
        if (in <= 0.02f) return;
        if (k == 0) { still(m, PLATE, x, y, z, 0.045f * in, 0); still(m, ROAST, x, y + 0.08f, z, 0.048f * in, PI / 2); }
        else if (k == 1) still(m, BOWL, x, y, z, 0.048f * in, x * 2);
        else if (k == 2) still(m, CANDLE, x, y, z, 0.04f * in, PI / 2);
        else if (k == 3) still(m, CHEESE, x, y, z, 0.045f * in, 0.7f);
        else if (k == 4) still(m, BREAD, x, y, z, 0.045f * in, PI / 2 + 0.3f);
        else if (k == 5) still(m, CUPCAKE, x, y, z, 0.05f * in, x);
        else still(m, CAKE, x, y, z, 0.036f * in, 0);
    }

    /** Banquet Table: two long laid tables unroll along either side, loaded to the edges and steaming; the middle stays free. */
    private void table(MagicMesh m, float t, float dur, float r) {
        float gone = 1 - smooth((t - dur + 10) / 10f), z = r * 0.52f, seg = r * 0.48f;
        for (int k = -1; k <= 1; k += 2) for (int i = 0; i < 3; i++) {
            float x = (i - 1) * seg, in = pop((t - i * 3f) / 6f) * gone;
            if (in <= 0.02f) continue;
            still(m, TABLE, x, 0, k * z, seg / 32f * (0.3f + 0.7f * in), 0);
            float top = seg / 32f * 13.5f * (0.3f + 0.7f * in);
            int first = (i * 2 + (k > 0 ? 3 : 0)) % 6;
            dish(m, i == 2 && k < 0 ? 6 : first, x - seg * 0.22f, top, k * z + 0.08f * k, pop((t - 3 - i * 2.6f) / 5f) * gone);
            dish(m, (first + 3) % 6, x + seg * 0.24f, top, k * z - 0.1f * k, pop((t - 5 - i * 2.6f) / 5f) * gone);
            if (i != (k > 0 ? 0 : 1)) steam(m, x - seg * 0.2f, top + 0.3f, k * z, 1.7f, 0.17f, t, i + k * 3, in * gone * smooth((t - 10) / 8f) * 0.85f);
        }
        ring(m, 0, 0.04f, 0, r * ease(t / 12f), 0.24f, BROWN, t * 0.006f, gone); ring(m, 0, 0.07f, 0, r * ease(t / 12f) * 0.99f, 0.11f, GOLD, -t * 0.006f, gone);
        float open = t / 12f; if (open < 1) { m.wave(0, 0.2f, 0, 0, 1, 0, r, open, CREAM); crumbs(m, 0, 0.8f, 0, r * 0.8f, open, 20, 5, 0.1f, 0.05f, 0xFFC88028, CREAM); }
        for (int i = 0; i < 8; i++) {                                                             // a warm pulse each second: hearts off the food
            float u = frac((t - 14 - i * 2.5f) / 40f); if (t < 14 + i * 2.5f) continue;
            still(m, i % 3 == 0 ? HEART : PLUS, (i % 4 - 1.5f) * seg * 0.75f, 1.2f + 1.3f * u, (i < 4 ? -z : z), 0.035f * sin(PI * u) * gone, -PI / 2);
        }
    }

    /** Glutton's Banquet: the great wolf rises with fork and knife, stabs the spells out of the air, drags them into its mouth and bites. */
    private void wolf(MagicMesh m, float t, float dur, float r) {
        float up = ease(t / 9f), sink = smooth((t - dur + 7) / 7f), low = 6.2f * (1 - up) + 6.2f * sink * sink, wx = 1.3f, s = 0.082f;
        float yaw = -0.75f, bite = smooth((t - 45) / 3f), back = smooth((t - 52) / 5f), wind = smooth((t - 39) / 6f) * (1 - bite);
        float turn = 0.9f * sin((t - 8) * 0.2f) * smooth((t - 8) / 6f) * (1 - smooth((t - 38) / 6f));
        int stab = (int) Math.max(0, (t - 9) / 8f); float e = frac((t - 9) / 8f), jab = t < 9 || t > 41 ? 0 : sin(PI * clamp(e * 1.5f)); boolean right = stab % 2 == 0;
        // the ground it comes out of
        float pool = ease(t / 6f) * (1 - sink);
        ring(m, wx, 0.05f, 0, 2.9f * pool, 0.65f, 0xFF2A1438, t * 0.05f, pool); ring(m, wx, 0.08f, 0, 3.15f * pool, 0.18f, GOLD, -t * 0.08f, pool);
        ring(m, 0, 0.04f, 0, r * ease(t / 14f), 0.2f, BROWN, t * 0.01f, 1 - sink); ring(m, 0, 0.06f, 0, r * ease(t / 14f) * 0.985f, 0.08f, GOLD, 0, 1 - sink);
        if (t < 18) swirl(m, 0.05f, 3.4f * ease(t / 8f), 2.4f, 1.6f, 3, t * 0.2f, 0.2f, 0xFF7A3AA8, GOLD, 1 - smooth((t - 12) / 6f));
        // the wolf
        PaintFigure.rest();
        float lunge = bite * (1 - back);
        PaintFigure.bend(0, 0.22f * lunge - 0.08f * wind, 0, 0);
        PaintFigure.bend(1, 0.34f * lunge - 0.3f * wind, turn, 0);
        float gape = t < 40 ? 0.34f + 0.2f * sin(t * 0.55f) : 0.34f + 0.75f * wind;
        PaintFigure.bend(2, t > 47 ? 0.14f * back : gape * (1 - bite), 0, 0);
        float fr = right ? jab : 0, fl = right ? 0 : jab, both = smooth((t - 40) / 6f) * (1 - bite);       // fork and knife held high, one jabbing at a time
        PaintFigure.bend(3, -0.25f - 1.35f * fr - 0.35f * both - 0.9f * lunge, 0, -2.25f + 1.15f * fr - 0.35f * both + 1.0f * lunge);
        PaintFigure.bend(4, -0.45f + 0.35f * fr, 0, 0);
        PaintFigure.bend(5, -0.25f - 1.35f * fl - 0.35f * both - 0.9f * lunge, 0, 2.25f - 1.15f * fl + 0.35f * both - 1.0f * lunge);
        PaintFigure.bend(6, -0.45f + 0.35f * fl, 0, 0);
        PaintFigure.bend(7, 0, 0.5f * sin(t * 0.3f), 0.2f * sin(t * 0.23f));
        float size = s * (0.75f + 0.25f * up);
        if (low < 6.1f) WOLF.draw(m, wx, -low, 0, size, yaw, 0, low, 99, 0.25f, 0xFFFFFFFF);
        // where its mouth is
        float head = yaw + turn, mx = wx + sin(head) * 23 * size + 0.3f * lunge, mz = cos(head) * 23 * size, my = 39 * size - low - 0.55f * lunge;
        // stolen magic, dragged in from the whole circle
        for (int i = 0, n = m.some(12, 7); i < n; i++) {
            float born = 7 + i * 3.1f, u = (t - born) / 12f;
            if (u <= 0 || u >= 1) continue;
            float a = i * 2.39996f, q = r * 0.93f * (1 - u * u), h = mix(0.6f + 2.6f * rnd(i, 3), my, u * u), swirlA = a + 1.9f * u;
            float x = mx + cos(swirlA) * q, zz = mz + sin(swirlA) * q;
            int col = i % 4 == 0 ? FIRE : i % 4 == 1 ? MANA : i % 4 == 2 ? 0xFF6CE868 : 0xFFC86CFF;
            for (int j = 6; j >= 0; j--) { float v = Math.max(0, u - 0.028f * j), qq = r * 0.93f * (1 - v * v), aa = a + 1.9f * v; m.point(mx + cos(aa) * qq, mix(0.6f + 2.6f * rnd(i, 3), my, v * v), mz + sin(aa) * qq, 0.15f * (1 - j / 6.2f) * (1 - j / 6.2f) + 0.008f, alpha(j < 2 ? blend(col, WHITE, 0.5f) : col, 1 - j / 7f)); }
            m.ribbon(STREAK, false, 1, 0);
            sparks(m, x, h, zz, 0.55f, frac(u * 3), 5, i, WHITE, col);
            float d = 0.7f / Math.max(0.1f, len(mx - x, my - h, mz - zz));
            crystal(m, x, h, zz, (mx - x) * d, (my - h) * d, (mz - zz) * d, 0.24f * (1 - 0.4f * u), t * 0.3f + i, blend(col, 0xFF000000, 0.35f), blend(col, WHITE, 0.6f), 1);
        }
        if (t > 9 && t < 46) m.halo(mx, my, mz, 1.6f, 1.5f, alpha(GOLD, 0.45f));
        // the bite
        float hit = (t - 48) / 9f;
        if (hit > 0 && hit < 1) {
            m.wave(mx, 0.3f, mz, 0, 1, 0, 4.5f, hit, GOLD); m.wave(mx, my, mz, sin(head), 0, cos(head), 2.6f, hit, CREAM);
            crumbs(m, mx, my, mz, 3.0f, hit, 18, 13, 0.14f, 0.05f, 0xFF4A2870, 0xFFFFD878);
            for (int k = 0; k < 3; k++) { for (int j = 0; j <= 10; j++) { float v = clamp(hit * 1.7f - 0.7f * (1 - j / 10f)); m.point(mix(mx, -r * 0.7f, v), mix(my, 1.0f, v) + sin(PI * v) * (0.7f + 0.4f * k), mix(mz, 0, v) + (k - 1) * 1.6f * sin(PI * v), 0.16f * j / 10f, alpha(k == 1 ? GOLD : MANA, (1 - hit * hit) * j / 10f)); } m.ribbon(RIBBON, false, 2, -t * 0.1f); }
        }
        for (int k = 0; k < 2; k++) { float born = 45 + k * 2.2f, v = (t - born) / 5f; if (v > 0 && v < 1) glint(m, mx, my, mz, 2.0f * sin(PI * v), k == 0 ? WHITE : GOLD); }
    }

    /** Midnight Feast: night falls in the circle, a sleeping moon hangs ahead, candlelit places are set all round and a golden ring goes out. */
    private void midnight(MagicMesh m, float t, float dur, float r) {
        float gone = 1 - smooth((t - dur + 14) / 14f), in = ease(t / 12f), q = Math.min(r * 0.55f, 6.0f), edge = Math.min(r * 0.75f, 8.5f);
        ring(m, 0, 0.04f, 0, edge * in, 0.85f, NAVY, t * 0.006f, gone); ring(m, 0, 0.07f, 0, edge * in * 0.94f, 0.13f, GOLD, -t * 0.008f, gone); ring(m, 0, 0.07f, 0, edge * in * 1.06f, 0.09f, CREAM, 0, gone);
        for (int i = 0; i < 6; i++) {
            float a = i * TAU / 6 + 0.45f, x = cos(a) * q, z = sin(a) * q, on = pop((t - 3 - i * 2) / 8f) * gone, y = 0.45f + 0.18f * sin(t * 0.09f + i * 2);
            if (on <= 0.02f) continue;
            still(m, PLATE, x, y, z, 0.1f * on, 0);
            if (i % 6 == 0) still(m, CAKE, x, y + 0.2f, z, 0.055f * on, a);
            else if (i % 6 == 1) still(m, ROAST, x, y + 0.2f, z, 0.08f * on, -a - PI / 2);
            else if (i % 6 == 2) still(m, OMURICE, x, y + 0.1f, z, 0.055f * on, a);
            else if (i % 6 == 3) still(m, PIE, x, y + 0.4f, z, 0.075f * on, a);
            else if (i % 6 == 4) still(m, CAKE, x, y + 0.2f, z, 0.042f * on, -a);
            else still(m, ROAST, x, y + 0.2f, z, 0.07f * on, -a);
            float b = a + TAU / 12, cx = cos(b) * q * 1.05f, cz = sin(b) * q * 1.05f;
            if (i % 3 != 1) { still(m, CANDLE, cx, 0, cz, 0.085f * on, -b); m.sprite(SOFT, true, cx, 1.75f * on, cz, 0.95f * on * (1 + 0.08f * sin(t * 0.9f + i)), 0, alpha(0xFFFFB030, 0.55f * gone)); }
            steam(m, x, y + 1.0f, z, 1.8f, 0.2f, t, i, on * 0.7f);
        }
        float moon = ease((t - 4) / 16f) * gone;                                                  // the moon that looks on, ahead of the caster
        if (moon > 0.02f) {
            float my = 3.2f + 2.2f * ease(t / 24f) + 0.15f * sin(t * 0.07f);
            m.halo(7.5f, my, 0, 1.4f, 3.0f * moon, alpha(0xFFFFE890, 0.4f));
            toy(m, MOON_FIG, 7.5f, my, 0, 0.1f * moon, -PI / 2, 0, 0, 0, 0.1f * sin(t * 0.06f));
        }
        for (int i = 0, n = m.some(26, 12); i < n; i++) {
            float a = i * 2.39996f, d = edge * (0.5f + 0.55f * rnd(i, 2)), y = 0.5f + 5.0f * rnd(i, 5), tw = 0.5f + 0.5f * sin(t * 0.25f + i * 2.1f);
            glint(m, cos(a) * d, y * in, sin(a) * d, (0.16f + 0.22f * tw) * gone * clamp((t - i * 0.4f) / 5f), i % 3 == 0 ? CREAM : 0xFFFFD040);
        }
        for (int i = 0, n = m.some(9, 5); i < n; i++) {                                           // paper lanterns that drift up into the night
            float a = i * 2.39996f + 1, d = edge * (0.55f + 0.35f * rnd(i, 11)), y = 0.6f + 3.6f * frac(t / 90f + i * 0.13f), on = gone * smooth((t - i) / 8f), x = cos(a) * d, z = sin(a) * d, h = 0.22f * on;
            box(m, x, y, z, h * 0.75f, 0, 0, 0, h, 0, 0, 0, h * 0.75f, 0xFFF07810, 0xFFFFE880, 1);
            box(m, x, y + h * 1.15f, z, h * 0.5f, 0, 0, 0, h * 0.15f, 0, 0, 0, h * 0.5f, 0xFF5A0A06, 0xFFB03018, 1);
            m.sprite(SOFT, true, x, y, z, 0.75f * on, 0, alpha(0xFFFF9820, 0.45f * gone));
        }
        float open = (t - 2) / 22f; if (open > 0 && open < 1) { m.wave(0, 0.2f, 0, 0, 1, 0, edge, open, GOLD); }
    }

    /** Restoring Plate: one great plate of omelette rice comes down warm in front, its steam running out to every friend. */
    private void restoring(MagicMesh m, float t, float dur, float r) {
        float gone = 1 - smooth((t - dur + 8) / 8f), down = ease(t / 9f), on = pop(t / 6f) * gone, x = 3.8f;
        float bounce = t > 7 && t < 15 ? 0.3f * sin(PI * (t - 7) / 8f) : 0, y = 3.4f * (1 - down) + 0.05f + bounce;
        ring(m, 0, 0.04f, 0, r * ease(t / 14f), 0.3f, 0xFFE06820, t * 0.01f, gone); ring(m, 0, 0.07f, 0, r * ease(t / 14f) * 0.97f, 0.09f, CREAM, 0, gone);
        if (on <= 0.02f) return;
        toy(m, OMURICE, x, y, 0, 0.11f * on, PI / 2 + 0.28f, -0.22f, 0, 0, 0);
        toy(m, BOWL, x - 0.9f, y * 1.15f, 2.55f, 0.075f * on, 0, 0, 0, 0, 0); toy(m, APPLE, x - 0.6f, y * 1.2f + 0.35f, -2.5f, 0.065f * on, 0.6f, 0, 0, 0, 0);
        if (t > 7) { float e = (t - 7) / 10f; if (e < 1) { m.wave(x, 0.15f, 0, 0, 1, 0, 3.0f, e, GOLD); crumbs(m, x, 0.4f, 0, 2.2f, e, 14, 9, 0.09f, 0.05f, 0xFFE89820, 0xFFFFF29A); } }
        for (int i = 0; i < 3; i++) steam(m, x + 0.2f * (i - 1), y + 1.3f, (i - 1) * 0.9f, 2.0f, 0.26f, t, i, on * smooth((t - 6) / 6f));
        float run = ease((t - 9) / 14f);
        for (int i = 0; i < 6; i++) {                                                             // ribbons of warmth from the plate out to the rim, a green cross at each end
            float a = i * TAU / 6 + 0.25f, ex = cos(a) * r * 0.86f, ez = sin(a) * r * 0.86f;
            if (run <= 0.02f) continue;
            float hx = 0, hy = 0, hz = 0;
            for (int j = 0; j <= 12; j++) {
                float v = j / 12f * run, sw = 0.55f * sin(v * 7 - t * 0.3f + i);
                hx = mix(x, ex, v) - sin(a) * sw * sin(PI * v); hz = mix(0, ez, v) + cos(a) * sw * sin(PI * v); hy = 0.45f + 1.0f * sin(PI * v) + 0.3f * v;
                m.point(hx, hy, hz, 0.19f * sin(PI * clamp(0.1f + j / 14f)), alpha(j % 3 == 0 ? CREAM : 0xFFFFA830, gone * (0.3f + 0.7f * j / 12f)));
            }
            m.ribbon(RIBBON, false, 2, -t * 0.08f);
            still(m, i % 2 == 0 ? PLUS : HEART, hx, hy + 0.35f + 0.5f * clamp((t - 18) / 12f), hz, 0.05f * smooth((run - 0.6f) * 3) * gone, -PI / 2);
        }
    }

    /** Spice Burst: red chillies punch out of the ground all round and burst into burning pepper dust. */
    private void spice(MagicMesh m, float t, float dur, float r) {
        float gone = 1 - smooth((t - dur + 7) / 7f);
        FlowSoft.floor = 0;
        ring(m, 0, 0.05f, 0, r * ease(t / 6f), 0.5f, 0xFF8A1004, t * 0.02f, gone); ring(m, 0, 0.09f, 0, r * ease(t / 6f) * 0.95f, 0.16f, FIRE, -t * 0.03f, gone);
        for (int i = 0; i < 10; i++) {
            float a = i * TAU / 10 + 0.2f, q = r * (i % 2 == 0 ? 0.8f : 0.55f), born = (i % 3) * 1.0f, up = pop((t - born) / 5f), burst = smooth((t - 10 - born) / 3f);
            float lean = 0.3f + 0.25f * burst;
            if (up > 0.02f && burst < 1) toy(m, CHILI, cos(a) * q, -0.25f, sin(a) * q, 0.052f * up * (1 - burst) * (i % 2 == 0 ? 1.15f : 0.85f), PI / 2 - a, 0, 0, 0, -lean);
        }
        for (int i = 0, n = m.some(14, 8); i < n; i++) {                                          // the dust cloud, thrown outward
            float a = i * TAU / 14, e = clamp((t - 8 - (i % 3)) / 9f), q = r * (0.45f + 0.55f * ease(e));
            if (e <= 0) continue;
            FlowSoft.puff(m, cos(a) * q, 0.4f + 0.5f * e + 0.25f * (i % 2), sin(a) * q, (0.35f + 0.55f * ease(e)) * gone, 0xFF8A1402, i % 3 == 0 ? 0xFFFFA024 : i % 3 == 1 ? 0xFFE83C14 : 0xFFB81C08, gone, i, t);
        }
        for (int i = 0, n = m.some(16, 8); i < n; i++) {
            float a = i * TAU / 16 + 0.1f, q = r * (0.7f + 0.3f * (i % 2)) * ease(t / 8f);
            tongue(m, cos(a) * q, sin(a) * q, (0.7f + 0.5f * rnd(i, 3)) * span(t, 4, 10, dur - 9, dur), 0.3f, t, i, 0xFFC81C04, 0xFFFFC030);
        }
        float e = (t - 10) / 12f;
        if (e > 0 && e < 1) { m.wave(0, 0.5f, 0, 0, 1, 0, r, e, FIRE); crumbs(m, 0, 0.6f, 0, r, e, 26, 4, 0.085f, 0.05f, 0xFFA01408, 0xFFFFC838); }
        sparks(m, 0, 0.8f, 0, r, clamp((t - 9) / 13f), 28, 7, 0xFFFFE860, CHILI_RED);
    }

    /** Syrup Flood: a great jug tips and pours, amber syrup spreads over the whole patch with stacks of pancakes, strands and slow bubbles. */
    private void syrup(MagicMesh m, float t, float dur, float r) {
        float gone = 1 - smooth((t - dur + 9) / 9f), flood = ease((t - 4) / 22f) * (1 - 0.3f * smooth((t - dur + 9) / 9f));
        FlowWet.dye(SYRUP, AMBER, 0xFFFFF8C0);
        float R = r * flood;
        if (R > 0.15f) {
            int n = m.some(24, 16);
            for (int ring = 0; ring <= 3; ring++) for (int i = 0; i <= n; i++) {
                float a = i % n * TAU / n, wob = 1 + 0.09f * sin(a * 5 + 1) + 0.06f * sin(a * 9 - t * 0.12f), q = R * (ring == 0 ? 0 : ring == 1 ? 0.55f : ring == 2 ? 0.9f : 1) * wob;
                float h = ring == 3 ? 0.02f : 0.11f + 0.05f * sin(q * 4 - t * 0.25f);
                m.node(cos(a) * q, h, sin(a) * q, 0.4f, 0.4f, FlowWet.wet(m, cos(a) * q, h, sin(a) * q, cos(a) * (ring == 3 ? 1.2f : 0.22f * sin(q * 5 - t * 0.3f)), 1, sin(a) * (ring == 3 ? 1.2f : 0.22f * sin(q * 5 - t * 0.3f)), gone));
            }
            m.net(MOON, false, n + 1);
            for (int i = 0; i <= 36; i++) { float a = i % 36 * TAU / 36, q = R * (1 + 0.09f * sin(a * 5 + 1) + 0.05f * sin(a * 9 - t * 0.12f)); m.point(cos(a) * q, 0.09f, sin(a) * q, 0.17f, alpha(0xFF7A3000, gone)); }
            m.blade(RIBBON, false, 4, t * 0.02f, 0, 0.001f, 0);
            for (int k = 0; k < 3; k++) {                                                        // the slow swirl of the pour
                for (int i = 0; i <= 16; i++) { float f = i / 16f, a = k * TAU / 3 + f * 3.6f - t * 0.04f, q = R * (0.08f + 0.78f * f); m.point(cos(a) * q, 0.2f, sin(a) * q, 0.2f * sin(PI * clamp(0.06f + 0.9f * f)), alpha(k == 0 ? 0xFFFFE070 : 0xFFA85000, gone)); }
                m.blade(RIBBON, false, 2, -t * 0.02f, 0, 0.001f, 0);
            }
            for (int k = 0; k < 2; k++) ring(m, 0, 0.18f, 0, R * frac(t / 26f + k * 0.5f), 0.09f, 0xFFFFC848, 0, gone * (1 - frac(t / 26f + k * 0.5f)));
        }
        // the jug and its pour
        float come = pop(t / 6f) * (1 - smooth((t - 44) / 10f)), tilt = smooth((t - 3) / 7f), jy = 4.4f;
        if (come > 0.02f) toy(m, JUG, -1.4f, jy + 0.15f * sin(t * 0.1f), 0, 0.16f * come, 0, 0, 0, 0, -1.25f * tilt);
        float pour = smooth((t - 7) / 5f) * (1 - smooth((t - 42) / 9f));
        if (pour > 0.02f) {
            for (int i = 0; i <= 14; i++) { float f = i / 14f; X[i] = 0.05f * (1 - f) * (1 - f) + 0.09f * sin(f * 9 - t * 0.6f) * f; Y[i] = 0.1f + (jy - 0.5f) * (1 - f * f); Z[i] = 0.06f * sin(f * 7 - t * 0.5f); W[i] = (0.55f + 0.25f * (1 - f) * (1 - f) + 0.08f * sin(f * 14 - t * 0.9f)) * pour; }
            FlowWet.rope(m, 15, 8, gone);
            FlowWet.crown(m, 0, 0.12f, 0, 0, 1, 0, 2.2f, 1.3f, frac(t / 11f), 9, 3, pour);
        }
        float wall = smooth((t - 16) / 9f) * gone;
        if (wall > 0.02f && R > 1) for (int i = 0, n = m.some(8, 5); i < n; i++) {                  // tongues of syrup slop up all round the edge and fall back
            float a = i * TAU / n + 0.3f, h = (1.0f + 0.8f * rnd(i, 5)) * (0.65f + 0.35f * sin(t * 0.17f + i * 2.1f)) * wall;
            for (int j = 0; j <= 6; j++) { float f = j / 6f, q = R * (0.97f - 0.2f * f * f); X[j] = cos(a) * q; Y[j] = 0.05f + h * sin(f * 2.1f); Z[j] = sin(a) * q; W[j] = (0.36f * (1 - f) + 0.08f + (j == 6 ? 0.14f : 0)) * wall; }
            FlowWet.rope(m, 7, 5, gone);
        }
        for (int i = 0; i < 4; i++) {                                                             // islands of pancakes, sinking in
            float a = i * TAU / 4 + 0.5f, q = r * 0.66f, in = pop((t - 12 - i * 2) / 7f) * gone;
            if (in <= 0.02f) continue;
            toy(m, PANCAKE, cos(a) * q, 0.0f, sin(a) * q, 0.068f * in, a * 2, 0, 0.12f * sin(i * 3f), 0, 0.14f * sin(t * 0.08f + i * 2));
        }
        FlowWet.dye(SYRUP, AMBER, 0xFFFFF8C0);
        for (int i = 0, n = m.some(9, 5); i < n; i++) {                                           // sticky strands that pull up and snap
            float a = i * 2.39996f, q = r * (0.3f + 0.55f * rnd(i, 4)), u = frac((t - 10) / 30f + i * 0.23f), h = 1.25f * sin(PI * u) * gone * smooth((t - 14) / 8f);
            if (h <= 0.05f) continue;
            for (int j = 0; j <= 6; j++) { float f = j / 6f; X[j] = cos(a) * q + 0.12f * sin(f * 3) * u; Y[j] = 0.08f + h * f; Z[j] = sin(a) * q; W[j] = 0.11f * (1 - f) * (1 - f) + 0.035f + (j == 6 ? 0.07f : 0); }
            FlowWet.rope(m, 7, 5, 1);
        }
        for (int i = 0, n = m.some(10, 5); i < n; i++) {
            float a = i * 2.39996f + 2, q = r * 0.85f * rnd(i, 9) * flood, u = frac(t / 18f + i * 0.31f), s = 0.24f * sin(PI * u * 0.5f);
            if (u < 0.85f) FlowWet.glob(m, cos(a) * q, 0.08f, sin(a) * q, 0, 1, 0, s * gone * flood, -0.2f, t, i, 7, 1);
            else ripple(m, cos(a) * q, 0.2f, sin(a) * q, 0, 1, 0, 0.6f, (u - 0.85f) / 0.15f, 0xFFFFF0A0);
        }
    }

    // ------------------------------------------------------------------ bursts
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        FlowSoft.floor = -1;
        switch (spell) {
            case 0 -> gravy(m, t, dur, p);
            case 1 -> stuck(m, t, dur, p);
            case 3 -> splat(m, t, dur, p);
            case 4 -> spill(m, t, dur, p);
            case 6 -> served(m, t, dur, p);
            case 8 -> cover(m, t, dur, p);
            case 10 -> { if (p < 0.9f) gulp(m, t, dur, p); else chompBurst(m, t, dur, p); }
            case 11 -> { if (p > 1.4f) reveal(m, t, dur); else second(m, t, dur); }
            case 12 -> bite(m, t, dur, p);
            default -> { return false; }
        }
        return true;
    }

    /** Feast Strike lands: a splash of gravy, the bone cracks into pieces and bites fly. */
    private void gravy(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), k = p / 2f;
        FlowWet.dye(0xFF4A1E02, GRAVY, 0xFFFFE8B0);
        FlowWet.crown(m, 0, -0.95f, 0, 0, 1, 0, 2.6f * k, 0.95f * k, e, 9, 2, 1);
        m.wave(0, 0, 0, 1, 0, 0, 2.6f * k, clamp(e * 1.6f), GOLD); m.wave(0, -0.9f, 0, 0, 1, 0, 2.6f * k, clamp(e * 1.3f), CREAM);
        crumbs(m, 0, 0.1f, 0, 2.6f * k, e, 22, 8, 0.17f, -0.95f, 0xFF7A3008, 0xFFF09838);
        float fly = ease(e * 1.4f), keep = 1 - smooth((e - 0.6f) * 2.5f);
        for (int i = 0; i < 3; i++) { float a = i * TAU / 3 + 0.5f; toy(m, DRUM, cos(a) * 1.7f * fly * k, 0.3f + 2.4f * e * (1 - e) * 2, sin(a) * 1.7f * fly * k, 0.055f * keep * k, a, 0, e * 9 + i, 0, e * 4); }
        for (int i = 0; i < 2; i++) steam(m, (i - 0.5f) * 0.7f, 0.1f, 0, 2.3f * ease(e * 2), 0.25f, t, i, keep);
        glint(m, 0, 0.2f, 0, 2.2f * k * (1 - clamp(e * 3)), WHITE);
    }

    /** Giant Fork ends: it drives down out of the air and stands quivering in the ground, mana bleeding up round its tines. */
    private void stuck(MagicMesh m, float t, float dur, float p) {
        float drop = clamp(t / 4f), gone = 1 - smooth((t - dur + 5) / 5f), q = 0.16f * sin(t * 2.4f) * (1 - smooth((t - 4) / 12f)) * (drop >= 1 ? 1 : 0), s = 0.1f * gone;
        float lift = 3.0f * (1 - drop * drop);
        toy(m, FORK, 0.25f * q, 1.75f + lift, 0, s, PI / 2 - 0.9f, PI / 2 - 0.2f + q * 0.4f, 0, 0, 0.0f);
        if (t > 3.5f) {
            float e = clamp((t - 3.5f) / (dur - 3.5f));
            m.wave(0, -0.92f, 0, 0, 1, 0, 2.8f, clamp(e * 1.5f), SILVER);
            FlowWet.dye(DEEP, MANA, WHITE); FlowWet.crown(m, 0, -0.95f, 0, 0, 1, 0, 1.4f, 2.0f, clamp(e * 1.2f), 6, 5, 1);
            crumbs(m, 0, -0.8f, 0, 2.0f, e, 12, 17, 0.14f, -0.95f, 0xFF4A3020, 0xFF9A7048);
            for (int i = 0, n = m.some(10, 6); i < n; i++) {                                      // the mana it takes
                float a = i * 2.4f, u = clamp(e * 1.4f - 0.04f * i), rr = 0.35f + 0.9f * u;
                if (u > 0 && u < 1) crystal(m, cos(a + u * 3) * rr, -0.6f + 3.3f * ease(u), sin(a + u * 3) * rr, 0, 0.42f, 0, 0.13f * sin(PI * u), a, DEEP, 0xFFB0ECFF, 1);
            }
            sparks(m, 0, -0.7f, 0, 2.2f, clamp(e * 2.2f), 20, 3, WHITE, MANA);
        }
    }

    /** A pie in the face: cream everywhere, crust in pieces, the cherry up in the air and the tin spinning off. */
    private void splat(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), keep = 1 - smooth((e - 0.6f) * 2.5f), k = p / 1.8f;
        FlowWet.dye(0xFFF2E2C0, 0xFFFFFFFF, WHITE);
        FlowWet.crown(m, 0, -0.9f, 0, 0, 1, 0, 1.9f * k, 0.8f * k, clamp(e * 1.15f), 7, 4, 1);
        float out = ease(e * 1.6f);
        for (int i = 0, n = m.some(9, 5); i < n; i++) {
            float a = i * 2.39996f, d = (0.45f + 1.2f * rnd(i, 2)) * out * k;
            FlowWet.glob(m, 0.1f, 0.35f + sin(a) * d - 1.3f * e * e, cos(a) * d, 0.1f, sin(a), cos(a), (0.42f - 0.022f * i) * keep * k, 0.5f * (1 - e), t, i, 7, 1);
        }
        toy(m, PIE, 0.15f * e, 0.3f - 1.6f * e * e, 1.4f * e * k, 0.052f * keep, PI / 2, 0, -1.4f + e * 7, e * 9, 0);
        crumbs(m, 0, 0.3f, 0, 1.9f * k, e, 14, 21, 0.12f, -0.95f, 0xFFA85C14, 0xFFFFD870);
        box(m, 0, 0.6f + 5.2f * e * (1 - e), -0.5f * e, 0.16f * keep, 0, 0, 0, 0.16f * keep, 0, 0, 0, 0.16f * keep, 0xFF8A0408, 0xFFFF4A2A, 1);
        m.wave(0, 0.2f, 0, 1, 0, 0, 2.1f * k, clamp(e * 2), CREAM);
    }

    /** The rotten dish bursts: green sludge leaps, bones and scraps fly, the stink goes up. */
    private void spill(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), keep = 1 - smooth((e - 0.6f) * 2.5f);
        FlowWet.dye(0xFF1E2604, ROT, 0xFFE8FFA0);
        FlowWet.crown(m, 0, -0.95f, 0, 0, 1, 0, 2.5f, 0.85f, e, 11, 7, 1);
        for (int i = 0, n = m.some(8, 5); i < n; i++) { float a = i * TAU / 8 + 0.4f, d = 1.9f * ease(e * 1.4f) * (0.6f + 0.4f * rnd(i, 3)); FlowWet.glob(m, cos(a) * d, -0.6f + (2.2f + rnd(i, 9)) * 4 * e * (1 - e) * (0.4f + 0.6f * rnd(i, 5)), sin(a) * d, cos(a), 1 - 2 * e, sin(a), (0.3f - 0.015f * i) * keep, 0.7f, t, i, 7, 1); }
        float out = ease(e * 1.5f);
        for (int i = 0; i < 3; i++) { float a = i * TAU / 3 + 1; toy(m, BONES, cos(a) * 1.9f * out, -0.4f + 5.0f * e * (1 - e), sin(a) * 1.9f * out, 0.06f * keep, a, 0, e * 8, e * 5, i); }
        crumbs(m, 0, -0.2f, 0, 2.4f, e, 16, 5, 0.16f, -0.95f, 0xFF2A3A06, 0xFFA8B830);
        for (int i = 0, n = m.some(9, 5); i < n; i++) { float a = i * 2.39996f, d = 1.4f * out * (0.3f + 0.7f * rnd(i, 1)); FlowSoft.puff(m, cos(a) * d, -0.3f + (1.0f + 1.6f * rnd(i, 6)) * ease(e), sin(a) * d, (0.4f + 0.45f * out) * keep, MUCK, i % 2 == 0 ? 0xFFC0D840 : 0xFF7E8C22, 0.9f, i, t); }
        m.wave(0, -0.85f, 0, 0, 1, 0, 3.2f, clamp(e * 1.4f), ROT);
    }

    /** A hot plate served to one friend: the lid lifts over their head and there is the roast, steaming. */
    private void served(MagicMesh m, float t, float dur, float p) {
        float in = pop(t / 5f), gone = 1 - smooth((t - dur + 5) / 5f), on = in * gone, lift = ease((t - 4) / 7f);
        float y = 1.75f - 0.2f * (1 - in);
        still(m, PLATE, 0, y, 0, 0.068f * on, 0);
        still(m, ROAST, 0, y + 0.12f, 0, 0.055f * on, 0.6f);
        toy(m, CLOCHE, 0, y + 0.12f + 1.5f * lift, 0.75f * lift, 0.068f * on * (1 - 0.5f * lift), 0, 0, 0.75f * lift, 0, 0);
        if (t > 5) { float e = (t - 5) / 10f; if (e < 1) sparks(m, 0, y + 0.4f, 0, 1.7f, e, 16, 2, WHITE, GOLD); }
        for (int i = 0; i < 3; i++) steam(m, (i - 1) * 0.35f, y + 0.5f, 0, 1.6f * lift, 0.16f, t, i, on);
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + t * 0.09f, u = clamp((t - 5 - i) / 12f); if (u > 0 && u < 1) still(m, i % 2 == 0 ? HEART : PLUS, cos(a) * 1.1f, -0.5f + 1.9f * u, sin(a) * 1.1f, 0.042f * sin(PI * u), -PI / 2); }
        ring(m, 0, -0.45f, 0, 1.25f * ease(t / 6f), 0.2f, GOLD, t * 0.1f, gone);
    }

    /** Silver Platter eats a shot: a lid claps shut over it on a small dish. */
    private void cover(MagicMesh m, float t, float dur, float p) {
        float shut = smooth((t - 1) / 3f), gone = 1 - smooth((t - dur + 5) / 5f), on = pop(t / 2.5f) * gone, k = 0.09f * on;
        still(m, PLATE, 0, -0.3f, 0, k, 0);
        toy(m, CLOCHE, 0, -0.2f + 1.1f * (1 - shut), 0, k, 0, 0, -0.5f * (1 - shut), 0, 0);
        float e = (t - 4) / (dur - 4);
        if (e > 0 && e < 1) { m.wave(0, -0.2f, 0, 0, 1, 0, 2.3f, e, SILVER); m.wave(0, 0.3f, 0, 1, 0, 0, 1.8f, e, WHITE); sparks(m, 0, 0, 0, 1.5f, e, 14, 4, WHITE, SILVER); glint(m, 0, 0.5f, 0, 0.9f * (1 - e), WHITE); }
    }

    /** A spell stabbed out of the air by the wolf's fork: it cracks and streams off as crumbs. */
    private void gulp(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), in = pop(t / 2.5f) * (1 - smooth((e - 0.6f) * 2.5f));
        toy(m, FORK, 0, 0.9f + 1.6f * (1 - ease(t / 4f)), 0, 0.072f * in, 0, PI / 2, 0, 0, 0.5f);
        crystal(m, 0, -0.1f, 0, 0.5f, 0.3f, 0.2f, 0.34f * in * (1 - e), t * 0.4f, 0xFF4A1890, 0xFFE8C0FF, 1); crystal(m, 0, -0.1f, 0, -0.5f, -0.3f, -0.2f, 0.34f * in * (1 - e), t * 0.4f, 0xFF4A1890, 0xFFE8C0FF, 1);
        m.wave(0, 0, 0, 1, 0, 0, 2.0f, e, 0xFFC86CFF);
        crumbs(m, 0, 0, 0, 1.9f, e, 12, 3, 0.15f, -1.4f, 0xFF5A2890, 0xFFE8B0FF);
        sparks(m, 0, 0, 0, 1.5f, e, 14, 8, WHITE, GOLD);
    }

    /** The great bite closes: two rows of the wolf's fangs meet at the spot and gold bursts out. */
    private void chompBurst(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), gone = 1 - smooth((e - 0.55f) * 2.2f);
        jaws(m, 0.3f, 0, 0, 0.12f * pop(t / 3f) * gone, -PI / 2 + 0.55f, 0, t < 5 ? 1 - smooth((t - 2) / 3f) : 0.15f * smooth((t - 9) / 8f));
        if (t > 4) { float u = clamp((t - 4) / (dur - 4)); m.wave(0, 0, 0, 1, 0, 0, 3.2f, u, GOLD); m.wave(0, -0.9f, 0, 0, 1, 0, 3.4f, u, CREAM); sparks(m, 0, 0, 0, 3.0f, u, 26, 2, WHITE, GOLD); crumbs(m, 0, 0, 0, 2.6f, u, 16, 41, 0.13f, -0.95f, 0xFF4A2870, 0xFFFFD878); }
    }

    /** Midnight Feast's first serving: dishes spiral up round everyone, the bad leaves them as dark bubbles, a golden tide goes out. */
    private void reveal(MagicMesh m, float t, float dur) {
        float gone = 1 - smooth((t - dur + 10) / 10f);
        for (int k = 0; k < 2; k++) { float e = (t - k * 8) / 20f; if (e > 0 && e < 1) { m.wave(0, -0.45f, 0, 0, 1, 0, 5.5f - k, e, k == 0 ? GOLD : CREAM); } }
        swirl(m, -0.45f, 3.0f * ease(t / 14f), 2.2f, 1.2f, 3, t * 0.16f, 0.24f, 0xFFE07800, 0xFFFFD040, gone);
        for (int i = 0; i < 8; i++) {
            float u = clamp((t - i * 1.2f) / 22f);
            if (u <= 0) continue;
            float a = i * TAU / 8 + t * 0.07f, q = 1.4f + 0.9f * u, y = -0.3f + 2.7f * ease(u), s = pop(u * 3) * gone;
            if (i % 4 == 0) still(m, CUPCAKE, cos(a) * q, y, sin(a) * q, 0.06f * s, -a);
            else if (i % 4 == 1) still(m, APPLE, cos(a) * q, y, sin(a) * q, 0.045f * s, -a);
            else if (i % 4 == 2) still(m, BREAD, cos(a) * q, y, sin(a) * q, 0.045f * s, -a);
            else still(m, BOWL, cos(a) * q, y, sin(a) * q, 0.048f * s, -a);
            glint(m, cos(a) * q, y + 0.5f, sin(a) * q, 0.3f * s, GOLD);
        }
        for (int i = 0, n = m.some(10, 5); i < n; i++) {                                          // hunger, poison and nausea washed away
            float a = i * 2.39996f, u = clamp((t - 3 - (i % 4)) / 14f), d = 0.6f + 2.6f * ease(u);
            if (u > 0 && u < 1) FlowSoft.puff(m, cos(a) * d, 0.1f + 1.2f * u + 0.3f * (i % 3), sin(a) * d, 0.28f * (1 - u), 0xFF241030, 0xFF5A7A20, 0.9f, i, t);
        }
        for (int i = 0; i < 5; i++) { float u = clamp((t - 8 - i * 3) / 16f), a = i * 1.9f; if (u > 0 && u < 1) still(m, HEART, cos(a) * 0.9f, 1.0f + 1.8f * u, sin(a) * 0.9f, 0.07f * sin(PI * u), -PI / 2); }
    }

    /** The second helping: cupcakes and healing rain down softly. */
    private void second(MagicMesh m, float t, float dur) {
        float gone = 1 - smooth((t - dur + 7) / 7f);
        for (int i = 0; i < 6; i++) {
            float u = clamp((t - i * 1.4f) / 12f), a = i * TAU / 6 + 0.3f;
            if (u <= 0) continue;
            float y = 3.6f - 4.0f * u * u;
            still(m, CUPCAKE, cos(a) * 1.8f, Math.max(-0.4f, y), sin(a) * 1.8f, 0.06f * gone, -a);
            if (u >= 1) glint(m, cos(a) * 1.8f, 0.3f, sin(a) * 1.8f, 0.35f * gone, GOLD);
        }
        for (int i = 0; i < 10; i++) { float a = i * 2.4f, u = clamp((t - i) / 16f); if (u > 0 && u < 1) still(m, PLUS, cos(a) * (0.7f + 0.15f * i), 2.9f - 3.0f * u, sin(a) * (0.7f + 0.15f * i), 0.05f * sin(PI * u), -PI / 2); }
        float e = t / 14f; if (e < 1) m.wave(0, -0.45f, 0, 0, 1, 0, 3.5f, e, LEAFG);
        ring(m, 0, -0.45f, 0, 2.2f * ease(t / 8f), 0.2f, LEAFG, t * 0.08f, gone);
    }

    /** Mana Munch bites: great rows of teeth close on the foe from above and below and tear a piece of its mana out. */
    private void bite(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), gone = 1 - smooth((e - 0.6f) * 2.5f), k = p / 1.8f;
        float open = t < 6 ? 1 - smooth((t - 3) / 3f) : 0.25f * smooth((t - 9) / 6f);
        jaws(m, 0, 0.1f, 0, 0.125f * pop(t / 2.5f) * gone * k, -PI / 2 + 0.75f, 0, open);
        if (t > 5) {
            float u = clamp((t - 5) / (dur - 5));
            m.wave(0, 0, 0, 1, 0, 0.4f, 2.8f * k, clamp(u * 1.5f), MANA); m.wave(0, -0.9f, 0, 0, 1, 0, 2.8f * k, u, WHITE);
            float cy = 0.4f + 2.6f * ease(u), cz = 1.6f * ease(u);
            crystal(m, -0.2f, cy, cz, 0.1f, 0.6f, 0.05f, 0.3f * gone, t * 0.25f, DEEP, 0xFFD0F4FF, 1); crystal(m, -0.2f, cy, cz, -0.1f, -0.5f, 0, 0.3f * gone, t * 0.25f, DEEP, 0xFFD0F4FF, 1);
            m.halo(-0.2f, cy, cz, 0.6f, 1.2f * gone, alpha(MANA, 0.6f));
            crumbs(m, 0, 0.1f, 0, 2.4f * k, u, 18, 6, 0.14f, -0.95f, DEEP, 0xFFB8F0FF);
            sparks(m, 0, 0.1f, 0, 2.6f * k, u, 22, 15, WHITE, MANA);
        }
    }
}
