package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowWet.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Dice Magic: blocky dice that tumble, land and show what they rolled; casino chips, a cup, pins, a table. */
final class DiceSpells extends MagicArt {
    private static final String[] PAGES = {"elemental_dice", "fate_die", "gamblers_fallacy", "loaded_dice", "snake_eyes", "pip_toss", "lucky_seven",
        "dice_cup_shake", "critical_roll", "double_or_nothing", "bowling_roll", "snare_roll", "reroll", "craps_table", "rain_of_dice"};
    private static final int KIT = picture("magic_kit_dice");
    private static final PaintFigure IVORY = new PaintFigure("dice_d6", KIT), RED = new PaintFigure("dice_d6r", KIT), GOLDEN = new PaintFigure("dice_d6g", KIT), SNAKE = new PaintFigure("dice_d6s", KIT),
        FATE = new PaintFigure("dice_d20", KIT), CRIT = new PaintFigure("dice_d20g", KIT), FUMBLE = new PaintFigure("dice_d20r", KIT), RUNE = new PaintFigure("dice_rune", KIT), RUNEC = new PaintFigure("dice_runec", KIT),
        CHIPR = new PaintFigure("dice_chipr", KIT), CHIPG = new PaintFigure("dice_chipg", KIT), CHIPK = new PaintFigure("dice_chipk", KIT), CUP = new PaintFigure("dice_cup", KIT), PIN = new PaintFigure("dice_pin", KIT),
        SEVEN = new PaintFigure("dice_seven", KIT), CLOVER = new PaintFigure("dice_clover", KIT), TABLE = new PaintFigure("dice_table", KIT), ARROW = new PaintFigure("dice_arrow", KIT);
    private static final int WHITE = 0xFFFFFFFF, INK = 0xFF1C1220, VIOLET = 0xFFA050FF, LILAC = 0xFFE0C0FF, NIGHT = 0xFF3A1470, GOLD = 0xFFFFD868, AMBER = 0xFFD89018, DEEP = 0xFFEAA820, SUN = 0xFFFFFCE6,
        SCARLET = 0xFFE0323C, WINE = 0xFF6A0A18, LEAF = 0xFF3CC45C, MOSS = 0xFF0E5A26, VENOM = 0xFFB8FF5A, ASH = 0xFF8A849A, COAL = 0xFF241A30;
    /** The turn (round x, then round z) that lays face 1..20 of the d20 on top, as models.py prints it. */
    private static final float[] D20 = {-0.7854f, -0.6155f, -0.3649f, 0.0000f, 0.3649f, 0.0000f, 0.7854f, -0.6155f, -0.0000f, -1.2059f, -0.7854f, 0.6155f, -1.5708f, -0.3649f, -3.1416f, -1.2059f, 1.5708f, -0.3649f, 0.7854f, 0.6155f, -2.3562f, -0.6155f, -1.5708f, 0.3649f, -0.0000f, 1.2059f, 1.5708f, 0.3649f, 2.3562f, -0.6155f, -3.1416f, 1.2059f, -2.3562f, 0.6155f, -2.7767f, 0.0000f, 2.7767f, 0.0000f, 2.3562f, 0.6155f};
    /** The twelve corners of the cage and its thirty edges. */
    private static final float[] ICO = new float[36];
    private static final int[] EDGE = new int[60];
    static {
        float a = 0.5257f, b = 0.8507f; float[] v = {-a, b, 0, a, b, 0, -a, -b, 0, a, -b, 0, 0, -a, b, 0, a, b, 0, -a, -b, 0, a, -b, b, 0, -a, b, 0, a, -b, 0, -a, -b, 0, a};
        System.arraycopy(v, 0, ICO, 0, 36);
        int n = 0; for (int i = 0; i < 12; i++) for (int k = i + 1; k < 12; k++) { float x = v[i * 3] - v[k * 3], y = v[i * 3 + 1] - v[k * 3 + 1], z = v[i * 3 + 2] - v[k * 3 + 2]; if (x * x + y * y + z * z < 1.3f && n < 60) { EDGE[n++] = i; EDGE[n++] = k; } }
    }

    @Override String[] pages() { return PAGES; }

    // ---------------------------------------------------------------- pieces
    /** A six sided die of side {@code s}, face {@code n} up, still tumbling by ax and az, then tipped and turned. */
    private static void d6(MagicMesh m, PaintFigure f, float x, float y, float z, float s, int n, float ax, float az, float yaw, float tip, int tone) {
        if (s < 0.03f) return;
        PaintFigure.rest(); PaintFigure.bend(0, (n == 1 ? PI : n == 5 ? -PI / 2 : n == 2 ? PI / 2 : 0) + ax, 0, (n == 3 ? PI / 2 : n == 4 ? -PI / 2 : 0) + az);
        f.draw(m, x, y, z, s / 16, yaw, tip, -99, 99, 0.1f, tone);
    }
    /** What the server rolled on its twenty sided die (it says so in the low five bits); {@code none} where nobody rolled (tests, films). */
    private static int rolled(int none) { int n = SITE.said & 31; return n >= 1 && n <= 20 ? n : none; }
    /** The same for the pair of dice of Double or Nothing: three bits each. */
    private static int pair(int k, int none) { int n = SITE.said >> 3 * k & 7; return n >= 1 && n <= 6 ? n : none; }
    /** A twenty sided die {@code s} across, face {@code n} up. */
    private static void d20(MagicMesh m, PaintFigure f, float x, float y, float z, float s, int n, float ax, float az, float yaw, float tip, int tone) {
        if (s < 0.03f) return;
        PaintFigure.rest(); PaintFigure.bend(0, D20[n * 2 - 2] + ax, 0, D20[n * 2 - 1] + az);
        f.draw(m, x, y, z, s / 20, yaw, tip, -99, 99, 0.1f, tone);
    }
    private static void put(MagicMesh m, PaintFigure f, float x, float y, float z, float size, float yaw, float tip) {
        PaintFigure.rest(); f.draw(m, x, y, z, size, yaw, tip, -99, 99, 0.1f, WHITE);
    }
    /** A casino chip {@code s} across, turned by ax and az. */
    private static void chip(MagicMesh m, int kind, float x, float y, float z, float s, float ax, float az) {
        if (s < 0.03f) return;
        PaintFigure.rest(); PaintFigure.bend(0, ax, 0, az);
        (kind % 3 == 0 ? CHIPR : kind % 3 == 1 ? CHIPG : CHIPK).draw(m, x, y, z, s / 11, kind * 0.7f, 0, -99, 99, 0.1f, WHITE);
    }
    /** A pip flying loose: a cut bead of its colour in its own glow. */
    private static void pip(MagicMesh m, float x, float y, float z, float r, int core) {
        if (r < 0.02f) return; m.halo(x, y, z, r * 1.6f, r * 2.6f, alpha(core == INK || core == NIGHT ? VIOLET : core, 0.55f));
        rock(m, x, y, z, r, x * 2 + z, blend(core, 0xFF100818, 0.55f) | 0xFF000000, blend(core, WHITE, core == INK || core == NIGHT ? 0.35f : 0.6f) | 0xFF000000);
    }
    /** A soft dark patch under a thing: it stands on the ground. */
    private static void shade(MagicMesh m, float x, float y, float z, float r) { if (r > 0.05f) m.sign(SOFT, false, x, y + 0.03f, z, 0, 1, 0, r, 0, 0x70140C24); }
    /** A square wave on the ground, the outline of a die face, turned by {@code yaw}. */
    private static void square(MagicMesh m, float x, float y, float z, float half, float yaw, float bar, int dark, int light, float left) {
        if (half < 0.05f || left <= 0.02f) return;
        for (int i = 0; i < 4; i++) { float a = yaw + i * PI / 2, c = cos(a), s = sin(a); box(m, x + c * half, y, z + s * half, -s * (half + bar), 0, c * (half + bar), 0, bar * 0.8f, 0, c * bar, 0, s * bar, dark, light, left); }
    }
    /** A round wheel of fate across the x axis: a double rim, eight spokes, a bead at each. */
    private static void wheel(MagicMesh m, float x, float y, float z, float nx, float nz, float r, float turn, int dark, int light, float left) {
        if (r < 0.1f || left <= 0.02f) return;
        float l = Math.max(1e-3f, (float) Math.sqrt(nx * nx + nz * nz)), ux = -nz / l, uz = nx / l; nx /= l; nz /= l;
        hoop(m, x, y, z, nx, 0, nz, r, r * 0.055f, r * 0.04f, turn, 32, dark, light, left); hoop(m, x, y, z, nx, 0, nz, r * 0.74f, r * 0.028f, r * 0.02f, -turn, 28, NIGHT, VIOLET, left);
        for (int i = 0; i < 8; i++) { float a = turn + i * TAU / 8, c = cos(a), s = sin(a), w = r * 0.022f; box(m, x + ux * s * r * 0.87f, y + c * r * 0.87f, z + uz * s * r * 0.87f, nx * 0.03f, 0, nz * 0.03f, ux * s * r * 0.13f, c * r * 0.13f, uz * s * r * 0.13f, ux * c * w, -s * w, uz * c * w, dark, light, left);
            pip(m, x + ux * s * r * 1.13f, y + c * r * 1.13f, z + uz * s * r * 1.13f, r * 0.085f * left, i % 2 == 0 ? SCARLET : INK); }
    }
    private static int element(int tint) {
        int best = 6, far = Integer.MAX_VALUE;
        for (int n = 1; n <= 6; n++) { int c = n == 1 ? 0xFF5A2A : n == 2 ? 0x6AD06A : n == 3 ? 0x3A8CFF : n == 4 ? 0xE8F4FF : n == 5 ? 0xFFE65A : 0xFFF6C8; int r = (c >> 16 & 255) - (tint >> 16 & 255), g = (c >> 8 & 255) - (tint >> 8 & 255), b = (c & 255) - (tint & 255), d = r * r + g * g + b * b; if (d < far) { far = d; best = n; } }
        return best;
    }

    // ---------------------------------------------------------------- cast
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        switch (spell) {
            case 0 -> elemental(m, t, dur, len);
            case 1 -> fate(m, t, dur, len);
            case 2 -> fallacy(m, t, dur, len);
            case 4 -> snake(m, t, dur, len);
            case 5 -> toss(m, t, dur, len);
            case 7 -> cup(m, t, dur, len);
            case 8 -> critical(m, t, dur, len);
            case 10 -> bowling(m, t, dur, len);
            case 11 -> snare(m, t, dur, len);
            case 14 -> rain(m, t, dur, len);
            default -> { return false; }
        }
        return true;
    }

    /** Elemental Dice: two dice thrown round each other; the higher one eats the other, lands over the foe and lets its element loose. The colour sent names the face. */
    private void elemental(MagicMesh m, float t, float dur, float len) {
        int n = element(tint), tone = blend(0xFF000000 | tint, WHITE, n >= 4 ? 0.15f : 0.3f), deep = blend(0xFF000000 | tint, 0xFF1C0C30, 0.55f), bright = 0xFF000000 | tint;
        float land = 16, out = 1 - smooth((t - dur + 6) / 6), fly = clamp(t / land), x = mix(0.9f, len, fly), merge = smooth((t - 8) / 6), rise = 1.9f * sin(PI * fly) + 1.5f * fly * fly, spin = 14 * (1 - fly) * (1 - fly);
        if (t < 9) { m.wave(1.6f, 0, 0, 1, 0, 0, 1.9f, t / 9, bright); hoop(m, 1.7f, 0, 0, 1, 0, 0, 1.5f * ease(t / 5), 0.07f, 0.05f, t * 0.3f, 26, deep, bright, 1 - smooth((t - 5) / 4)); }
        for (int k = 0; k < 2; k++) {
            float a = k * PI + 0.45f * sin(fly * 7), wide = (1 - 0.95f * (k == 0 ? smooth((t - 12) / 4) : merge)) * (0.8f + 2.4f * sin(PI * clamp(fly * 1.05f))), y = rise + 0.45f * wide * sin(a), z = wide * cos(a) * 1.3f;
            float s = k == 0 ? 1.5f + 0.4f * smooth((t - 9) / 7) : 1.5f * (1 - merge);
            if (t < land + 1) for (int i = 0, q = m.some(8, 4); i <= q; i++) { float back = fly - i * 0.028f; if (back < 0) break; float b = k * PI + 0.45f * sin(back * 7), w = (1 - 0.95f * (k == 0 ? smooth((back * land - 12) / 4) : smooth((back * land - 8) / 6))) * (0.8f + 2.4f * sin(PI * clamp(back * 1.05f))); m.point(mix(0.9f, len, back), 1.9f * sin(PI * back) + 1.5f * back * back + 0.45f * w * sin(b), w * cos(b) * 1.3f, 0.55f * (1 - i / (float) (q + 1)), alpha(bright, 1 - i / (float) (q + 1))); }
            if (t < land + 1) m.ribbon(STREAK, false, 1, -t * 0.1f);
            if (s < 0.08f) continue;
            float settle = k == 0 ? smooth((t - 11) / 5) : 0;
            d6(m, IVORY, x, y, z, s * out, k == 0 ? n : n == 1 ? 1 : 1 + (int) (t * 0.9f) % n, spin + (k == 1 ? t * 0.5f : 0), spin * 0.6f, PI / 2 + (1 - settle) * t * 0.35f, -1.15f * settle, tone);
        }
        // the loser's pips stream into the winner
        if (t > 8 && t < 17) for (int i = 0, q = m.some(8, 4); i < q; i++) { float g = clamp((t - 8 - i * 0.4f) / 4.5f); if (g <= 0 || g >= 1) continue; float a = i * 2.4f; pip(m, x - 0.3f * (1 - g), rise + 0.9f * sin(a) * sin(PI * g), 0.9f * cos(a) * sin(PI * g) - (1 - g) * 0.3f, 0.09f, deep); }
        if (t < land - 1) return;
        float g = (t - land + 1) / (dur - land + 1), up = smooth(g * 3.5f) * out * 1.3f, gy = -0.6f;
        m.halo(len, 1.5f, 0, 0.9f, 1.9f * out, alpha(bright, 0.75f * out)); m.wave(len, gy + 0.05f, 0, 0, 1, 0, 3.0f, clamp(g * 1.4f), bright);
        hoop(m, len, gy + 0.06f, 0, 0, 1, 0, 2.6f * ease(g * 3), 0.1f, 0.06f, t * 0.06f, 30, deep, bright, out);
        switch (n) {
            case 1 -> { for (int i = 0, q = m.some(12, 7); i < q; i++) { float a = i * TAU / q + 0.2f, r = i % 2 == 0 ? 2.4f : 1.3f; flame(m, len + cos(a) * r, gy, sin(a) * r, (i % 2 == 0 ? 2.1f : 3.1f) * up, 0.5f, t, i); } }
            case 2 -> { for (int i = 0, q = m.some(9, 6); i < q; i++) { float a = i * TAU / q, r = i % 2 == 0 ? 2.3f : 1.5f, h = (i % 2 == 0 ? 1.0f : 1.9f) * up, qx = len + cos(a) * r, qz = sin(a) * r; rock(m, qx, gy + 0.25f * h, qz, 0.55f * Math.min(1, up), a, 0xFF34281C, 0xFF8A765C); rock(m, qx + cos(a) * 0.2f, gy + 0.75f * h, qz + sin(a) * 0.2f, 0.4f * Math.min(1, up), a * 2 + 1, 0xFF4A3A28, 0xFFAC9474); crystal(m, qx + cos(a) * 0.3f, gy + h, qz + sin(a) * 0.3f, cos(a) * 0.4f * up, 0.9f * up, sin(a) * 0.4f * up, 0.22f * Math.min(1, up), a, 0xFF1E8A3A, 0xFF9AF0A8, 1); }
                for (int i = 0; i < 8; i++) { float a = i * 2.4f, e = clamp(g * 1.5f - 0.02f * i), r = 0.8f + 2.2f * e; if (e < 1) rock(m, len + cos(a) * r, gy + 0.2f + (4 + 2 * rnd(i, 3)) * e * (1 - e), sin(a) * r, 0.25f, a + t * 0.3f, 0xFF4A3A28, 0xFFAC9474); } }
            case 3 -> { dye(0xFF0A3A9A, 0xFF6ACCFF, WHITE); crown(m, len, gy, 0, 0, 1, 0, 2.2f, 2.8f, clamp(g * 1.2f), 11, 3, out); for (int i = 0, q = m.some(10, 6); i < q; i++) { float a = i * 2.4f, e = clamp(g * 1.5f - 0.03f * i), r = 0.6f + 2.0f * e; glob(m, len + cos(a) * r, gy + 4.6f * e * (1 - e) + 0.4f, sin(a) * r, cos(a), 2 - 4 * e, sin(a), 0.2f * out * (1 - e * 0.5f), 1, t, i, 6, 1); } }
            case 4 -> { for (int i = 0; i < 4; i++) gust(m, len, gy, 0, 3.6f * up, 1.0f + 0.2f * i, 2.4f, t * 0.55f + i * PI / 2, 0.24f, 0xFF9ADCF0, out); for (int i = 0; i < 3; i++) hoop(m, len, gy + 0.4f + i * 1.2f, 0, 0.15f * sin(t * 0.3f + i), 1, 0.15f * cos(t * 0.3f + i), (1.1f + i * 0.5f) * up, 0.08f, 0.04f, t * 0.5f, 28, 0xFF5A8AB0, WHITE, out); }
            case 5 -> { for (int i = 0, q = m.some(6, 4); i < q; i++) { float a = i * TAU / q + 0.4f, r = 1.6f; if ((int) (t * 0.5f + i) % 4 == 0) continue; arc(m, len + cos(a) * 0.3f, 4.6f, sin(a) * 0.3f, len + cos(a) * r, gy, sin(a) * r, 9, 0.55f, 0.11f * out, i * 7 + (int) (t * 0.7f), up, out, 0xFF4A2A90, 0xFFFFE65A, WHITE); } m.light(len, gy + 0.6f, 0, 2.2f * up, 0xFFFFE65A, out); }
            default -> { for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + t * 0.04f, r = 1.8f; beam(m, len + cos(a) * r, gy, sin(a) * r, 3.8f * up, 0.34f, 0xFFFFC840, out); } beam(m, len, gy, 0, 6 * up, 0.9f, 0xFFFFD860, out); for (int i = 0; i < 4; i++) star(m, len + cos(i * PI / 2 + t * 0.1f) * 1.1f, 2.1f + 0.3f * sin(t * 0.2f + i), sin(i * PI / 2 + t * 0.1f) * 1.1f, -1, 0.2f, 0, 0.32f * up, t * 0.1f, 0xFFC88A14, 0xFFFFF2B0, WHITE); }
        }
    }
    /** A shaft of light: a see-through sheath round a thin firm white core, pointed at the top. */
    private static void beam(MagicMesh m, float x, float y, float z, float h, float w, int colour, float left) {
        if (h < 0.1f || left <= 0.02f) return;
        for (int layer = 0; layer < 2; layer++) {
            for (int i = 0; i <= 6; i++) { float u = i / 6f; m.point(x, y + h * u, z, w * (layer == 0 ? 1.25f : 0.5f) * (1 - u * u * u) * (layer == 0 ? 1 : left), layer == 0 ? alpha(colour, left * (1 - 0.6f * u)) : blend(0xFFFFF4C0, colour, u)); }
            if (layer == 0) m.ribbon(SOFT, false, 1, 0); else m.ribbon(MOON, false, 1, 0);
        }
    }
    /** One band of wind winding up round a place. */
    private static void gust(MagicMesh m, float x, float y, float z, float h, float r0, float r1, float turn, float wide, int colour, float left) {
        if (h < 0.1f || left <= 0.02f) return;
        for (int i = 0; i <= 22; i++) { float u = i / 22f, a = turn + u * 7.5f, r = mix(r0, r1, u); m.point(x + cos(a) * r, y + h * u, z + sin(a) * r, wide * sin(PI * clamp(u * 0.92f + 0.04f)) * left, i % 4 < 2 ? colour : 0xFFFFFFFF); }
        m.ribbon(MOON, false, 1, 0);
    }
    /** One flame of the fire face: a red tongue round an orange one. */
    private static void flame(MagicMesh m, float x, float y, float z, float h, float w, float t, int i) {
        if (h < 0.1f) return;
        for (int k = 0; k < 2; k++) {
            float hh = h * (k == 0 ? 1 : 0.6f) * (0.85f + 0.15f * sin(t * 0.9f + i + k)), ww = w * (k == 0 ? 1 : 0.55f);
            for (int j = 0; j < 6; j++) { float u = j / 5f; m.point(x + 0.18f * u * sin(t * 0.7f + i + u * 4), y + hh * u, z + 0.18f * u * cos(t * 0.6f + i * 2 + u * 3), ww * (1 - u * u) * (0.6f + 0.4f * sin(PI * clamp(u * 1.4f))), k == 0 ? blend(0xFFD83808, 0xFF9A1008, u) : blend(0xFFFFF0A0, 0xFFFF9010, u)); }
            m.ribbon(FLAME, false, 1, -t * 0.12f - i * 0.3f);
        }
    }
    /** Fate Die: a wheel of fate opens round the caster, one great die spins out of it, hangs over the foe and shows its answer. */
    private void fate(MagicMesh m, float t, float dur, float len) {
        int rgb = tint & 0xFFFFFF; boolean crit = rgb == 0xFFC040, bust = rgb == 0xFF3030; int glow = crit ? GOLD : bust ? SCARLET : VIOLET;
        float out = 1 - smooth((t - (bust ? dur - 7 : 19)) / 7), fly = clamp(t / 17), e = fly * fly * (3 - 2 * fly);        // the strike falls at 18 and takes over, unless it fumbled
        wheel(m, 2.4f, 0.1f, 0, 1, 0, 2.0f * ease(t / 6) * (1 - 0.2f * smooth((t - 16) / 10)), t * 0.55f * (1 - fly * 0.5f), DEEP, GOLD, 1 - smooth((t - 16) / 9));
        if (t < 8) m.wave(2.4f, 0.1f, 0, 1, 0, 0, 3.0f, t / 8, VIOLET);
        float x = mix(2.4f, len, e), y = 0.1f + 1.9f * e + 1.4f * sin(PI * fly), z = 1.7f * sin(PI * fly), spin = 13 * (1 - fly) * (1 - fly), s = (1.3f + 0.9f * fly) * out;
        if (fly < 1) { for (int i = 0; i <= 7; i++) { float b = Math.max(0, fly - i * 0.04f), q = b * b * (3 - 2 * b); m.point(mix(2.4f, len, q), 0.1f + 1.9f * q + 1.4f * sin(PI * b), 1.7f * sin(PI * b), 0.55f * s * (1 - i / 8f), alpha(glow, 1 - i / 8f)); } m.ribbon(STREAK, false, 1, -t * 0.1f); }
        float g = clamp((t - 17) / 6), fall = bust ? smooth((t - 24) / 10) * 1.6f : 0;
        m.halo(x, y - fall, z, s, s * (1.2f + 0.8f * sin(PI * g)), alpha(glow, 0.6f * out));
        PaintFigure f = crit ? CRIT : bust ? FUMBLE : RUNE; int face = rolled(crit ? 20 : bust ? 1 : 7);
        d20(m, f, x, y - fall, z, s, face, spin, spin * 0.7f, PI / 2 + spin * 0.3f, -1.35f * smooth(fly * 1.4f - 0.4f), WHITE);
        if (g <= 0) return;
        m.wave(x, y - fall, z, 1, 0, 0, 2.6f, g, glow);
        if (crit) for (int i = 0; i < 10; i++) { float a = i * TAU / 10 + t * 0.05f, c = cos(a), d = sin(a), r = 1.0f + 0.3f * ease(g); point3(m, x + 0.2f, y + c * r, z + d * r, 0, c, d, 0.14f * out, 0.3f, (i % 2 == 0 ? 1.5f : 0.9f) * ease(g) * out, 0.3f, 4, 0, DEEP, SUN, out); }
        else if (bust) { for (int i = 0; i < 9; i++) { float a = i * 2.4f, q = ease(g); point3(m, x + cos(a) * q * 1.6f, y - fall + sin(a * 1.7f) * q * 1.2f, z + sin(a) * q * 1.6f, cos(a), 0.3f, sin(a), 0.14f * out, 0.1f, 0.5f, 1, 3, a + t * 0.3f, COAL, SCARLET, out); FlowSoft.puff(m, x + cos(a) * 0.6f * q, y - fall + 0.5f * q * rnd(i, 2), z + sin(a) * 0.6f * q, 0.45f * out, COAL, ASH, 0.8f, i, t); } }
        else for (int i = 0, q = m.some(8, 4); i < q; i++) { float a = i * TAU / q + t * 0.12f; pip(m, x, y - 0.1f + cos(a) * 1.35f * ease(g), z + sin(a) * 1.35f * ease(g), 0.11f * out, i % 2 == 0 ? NIGHT : SCARLET); }
    }

    /** Gambler's Fallacy: a red die lobbed with a coil of casino chips spinning round it, the bet going with the throw. */
    private void fallacy(MagicMesh m, float t, float dur, float len) {
        int rgb = tint & 0xFFFFFF; boolean crit = rgb == 0xFFC040, bust = rgb == 0xFF3030;
        float out = 1 - smooth((t - (bust ? dur - 7 : 19)) / 7), fly = clamp(t / 17), x = mix(1.6f, len, fly), y = 2.2f * sin(PI * fly * 0.5f) + 1.6f * sin(PI * fly), spin = 12 * (1 - fly) * (1 - fly), s = (1.2f + 0.9f * fly) * out;
        // the bet: two stacks of chips pushed out beside the caster
        float stack = ease(t / 8) * (1 - smooth((t - 14) / 6));
        for (int side = -1; side <= 1; side += 2) for (int i = 0; i < 5; i++) { float up = smooth((t - i * 1.3f) / 3); chip(m, i + (side + 1) / 2, 1.9f, -1.0f + i * 0.17f + (1 - up) * 0.8f, side * (1.35f + 0.1f * i * smooth((t - 12) / 6)), 0.6f * up * stack, 0.1f * side * i * smooth((t - 12) / 5), 0); }
        float wide = 1.7f + 1.1f * fly;
        for (int i = 0, n = m.some(12, 7); i < n; i++) {
            float a = i * TAU / n + t * 0.45f, lag = i / (float) n * 0.9f, bx = x - lag * Math.min(2.6f, x) * (1 - smooth((t - 17) / 7)), by = mix(y, y - 0.55f, smooth((t - 17) / 7));
            chip(m, i, bx + 0.2f * cos(a), by + wide * sin(a) * (1 - smooth((t - 18) / 8) * 0.75f), wide * cos(a) * (1 + 0.35f * smooth((t - 18) / 8)), (0.62f + 0.035f * x) * out * smooth(t / 3), 1.2f + a * (1 - smooth((t - 18) / 6)), 0.4f);
        }
        if (t < 17) m.streak(SOFT, true, x, y, 0, -Math.min(x, 3.0f), -0.3f, 0, 0.5f, alpha(SCARLET, 0.8f), alpha(SCARLET, 0));
        m.halo(x, y, 0, s, s * 1.3f, alpha(crit ? GOLD : bust ? SCARLET : 0xFFFF6A50, 0.6f * out));
        d20(m, crit ? CRIT : bust ? FUMBLE : RUNEC, x, y, 0, s * 1.15f, rolled(crit ? 20 : bust ? 1 : 7), spin, spin * 0.8f, PI / 2 - spin * 0.3f, -1.35f * smooth(fly * 1.4f - 0.4f), WHITE);
        if (t > 17) m.wave(x, y, 0, 1, 0, 0, 2.2f, clamp((t - 17) / 8), crit ? GOLD : SCARLET);
    }

    /** Snake Eyes: two green dice that stare, each dragging a serpent of venom light. */
    private void snake(MagicMesh m, float t, float dur, float len) {
        float out = 1 - smooth((t - dur + 4) / 4), x = Math.min(len, 2.4f + 1.5f * t), y = 0.05f, open = smooth(t / 5);
        if (t < 10) { for (int side = -1; side <= 1; side += 2) { m.wave(2.3f, 0.1f, side * 0.9f, 1, 0, 0, 1.2f, t / 10, VENOM); } hoop(m, 2.3f, 0.1f, 0, 1, 0, 0, 1.75f * ease(t / 5), 0.09f, 0.05f, -t * 0.25f, 30, MOSS, VENOM, 1 - smooth((t - 6) / 4)); }
        for (int side = -1; side <= 1; side += 2) {
            float z = side * (0.7f + (0.9f + 0.11f * len) * open * sin(PI * clamp(x / (len + 2)))), settle = smooth((t - 2) / 4), spin = 9 * (1 - settle);
            int n = m.some(20, 10);
            for (int i = n - 1; i >= 0; i--) {
                float back = i * 0.46f, bx = x - 0.35f - back; if (bx < 1.9f) continue; float wave = sin(back * 2.1f - t * 1.3f + side), k = 1 - i / (float) n;
                m.point(bx, y - 0.05f + 0.12f * cos(back * 2.1f - t * 1.3f), z - side * 0.04f * (x - bx) + side * 0.34f * wave * (1 - k * 0.6f), 0.16f + 0.55f * k, alpha(i % 2 == 0 ? LEAF : MOSS, out));
            }
            m.ribbon(MOON, false, 1, 0);
            for (int i = 1, q = m.some(9, 4); i < q; i++) { float back = i * 0.75f, bx = x - 0.35f - back; if (bx < 1.9f) continue; pip(m, bx, y + 0.12f * cos(back * 2.1f - t * 1.3f) + 0.02f, z - side * 0.04f * (x - bx) + side * 0.34f * sin(back * 2.1f - t * 1.3f + side) * (1 - (1 - i / (float) q) * 0.6f), 0.07f * out, VENOM); }
            m.halo(x, y, z, 0.9f, 1.6f * out, alpha(VENOM, 0.6f));
            d6(m, SNAKE, x, y, z, (1.3f + 0.06f * x) * out * (0.5f + 0.5f * smooth(t / 3)), 1, spin, spin * 0.6f, PI / 2 + side * 0.18f, -1.3f * settle, WHITE);
            // a forked tongue in front
            if ((int) (t * 0.7f) % 2 == 0) for (int f = -1; f <= 1; f += 2) { m.point(x + 0.4f, y - 0.15f, z, 0.05f, SCARLET); m.point(x + 0.9f, y - 0.2f, z, 0.045f, SCARLET); m.point(x + 1.25f, y - 0.14f, z + f * 0.2f, 0.01f, SCARLET); m.ribbon(MOON, false, 1, 0); }
        }
    }

    /** Pip Toss: one of the fan of three: a small white die with its own pips loose and wheeling wide about it. */
    private void toss(MagicMesh m, float t, float dur, float len) {
        float out = 1 - smooth((t - dur + 3) / 3), x = Math.min(len, 1.1f + 1.8f * t), spin = t * 0.9f;
        int seed = (int) (len * 7) % 5;
        if (t < 8) { hoop(m, 1.6f, 0, 0, 1, 0, 0, 1.45f * ease(t / 4), 0.08f, 0.05f, t * 0.4f, 24, NIGHT, LILAC, 1 - smooth((t - 4) / 4)); m.wave(1.6f, 0, 0, 1, 0, 0, 1.8f, t / 8, VIOLET); }
        float arc = 2.2f * sin(PI * clamp((x - 0.9f) / Math.max(3, len - 0.9f)));
        for (int k = 0; k < 2; k++) {                                    // two tails wound round each other
            for (int i = 0; i <= 18; i++) { float u = i / 18f, bx = x - u * Math.min(x - 0.9f, 6.0f), a = k * PI + bx * 1.5f - t * 0.5f, r = (0.5f + 0.07f * x) * sin(PI * clamp(u * 0.9f + 0.05f)); m.point(bx, r * sin(a), r * cos(a) + 2.2f * sin(PI * clamp((bx - 0.9f) / Math.max(3, len - 0.9f))), 0.32f * (1 - u) * out, alpha(k == 0 ? WHITE : VIOLET, 1 - u * 0.7f)); }
            m.ribbon(MOON, false, 1, 0);
        }
        for (int i = 0; i < 6; i++) {
            float a = i * TAU / 6 + t * 0.7f, r = (0.5f + 0.95f * smooth(t / 4) + 0.07f * x) * out, back = (i % 3) * 0.45f, px = Math.max(0.9f, x - back), y = r * sin(a), z = r * cos(a) + 2.2f * sin(PI * clamp((px - 0.9f) / Math.max(3, len - 0.9f)));
            m.streak(SOFT, true, px, y, z, -Math.min(px - 0.9f, 2.6f), -y * 0.25f, -z * 0.25f, 0.2f, alpha(i % 2 == 0 ? LILAC : VIOLET, 0.9f * out), alpha(VIOLET, 0));
            pip(m, px, y, z, (0.2f + 0.008f * x) * out, i == seed ? SCARLET : i % 2 == 0 ? LILAC : WHITE);
        }
        m.streak(SOFT, true, x, 0, 0, -Math.min(x - 0.9f, 5.0f), 0, -arc * 0.4f, 0.55f, alpha(LILAC, 0.8f * out), alpha(VIOLET, 0));
        m.halo(x, 0, 0, 0.6f, 0.9f * out, alpha(VIOLET, 0.6f));
        d6(m, IVORY, x, 0, arc, (1.25f + 0.07f * x) * out, 1 + (seed + 2) % 6, spin, spin * 0.7f, spin * 0.4f, 0.3f, WHITE);
    }

    /** Dice Cup Shake: a leather cup is rattled beside the caster, tipped, and pours a fan of dice five blocks out. */
    private void cup(MagicMesh m, float t, float dur, float len) {
        float out = 1 - smooth((t - dur + 6) / 6), pour = smooth((t - 4) / 3), shake = (1 - pour) * sin(t * 2.6f), cx = 2.2f, cy = 0.05f + 0.2f * sin(t * 2.6f) * (1 - pour), cz = 1.5f * (1 - 0.1f * pour);
        float away = 1 - smooth((t - 14) / 6);
        if (away > 0.02f) {
            PaintFigure.rest(); PaintFigure.bend(0, 0, 0, shake * 0.5f);
            CUP.draw(m, cx, cy, cz, 0.052f * away, PI / 2 - 0.45f * pour, 1.75f * pour + 0.25f * shake, -99, 99, 0.1f, WHITE);
            if (t < 6) for (int i = 0; i < 3; i++) { float a = i * TAU / 3 + t * 2.2f; d6(m, i == 1 ? RED : IVORY, cx + 0.3f * cos(a), cy + 0.75f + 0.18f * sin(t * 3 + i), cz + 0.3f * sin(a), 0.26f, 1 + i * 2, a, a * 0.7f, 0, 0, WHITE); }
            for (int i = 0; i < 3 && pour < 0.5f; i++) { float a = shake > 0 ? 0.2f : -0.2f; hoop(m, cx, cy, cz, 0.2f, 0.2f, 1, 0.75f + 0.16f * i, 0.025f, 0.02f, a * 8 + i, 20, DEEP, GOLD, (1 - pour) * (0.9f - 0.25f * i)); }
        }
        if (t < 5) return;
        // the pour: a fan that opens to the cone's width
        float mx = cx + 0.55f, gy = -1.45f;
        m.wave(mx, -0.2f, cz * 0.6f, 1, -0.1f, 0, 2.2f, clamp((t - 5) / 6), 0xFFE8B468);
        for (int i = 0, n = m.some(13, 8); i < n; i++) {
            float go = clamp((t - 5 - (i % 4) * 0.45f) / 8), e = go * (2 - go); if (go <= 0) continue;
            float a = (i / (float) (n - 1) - 0.5f) * 1.95f + 0.12f * (rnd(i, 1) - 0.5f), reach = Math.max(2.5f, len) * (0.55f + 0.45f * ((i * 5) % 7) / 6f);
            float x = mix(mx, reach * cos(a), e), z = mix(cz * 0.7f, reach * sin(a), e), side = 0.44f - 0.06f * (i % 3);
            float hop = go < 0.55f ? mix(-0.1f, gy + side / 2, go / 0.55f) + 1.0f * sin(PI * go / 0.55f) : gy + side / 2 + 0.6f * sin(PI * clamp((go - 0.55f) / 0.45f)), spin = 9 * (1 - e);
            if (go < 0.9f) m.streak(SOFT, true, x, hop, z, -(x - mx) * 0.3f * (1 - go), 0.25f, -(z - cz) * 0.3f * (1 - go), side * 0.45f, alpha(0xFFFFD890, 0.8f), alpha(0xFFFFD890, 0));
            d6(m, i % 3 == 0 ? RED : i % 3 == 1 ? IVORY : GOLDEN, x, hop, z, side * out, 1 + (i * 3) % 6, spin, spin * 0.8f, a + i, 0, WHITE);
        }
        float g = clamp((t - 10) / 10);
        for (int i = 0; i < 9; i++) { float a = (i / 8f - 0.5f) * 1.9f, r = Math.max(2.5f, len) * (0.75f + 0.25f * ease(g)); FlowSoft.puff(m, r * cos(a), gy + 0.2f, r * sin(a), 0.5f * sin(PI * g) * out, 0xFF9A7A50, 0xFFE8D4A8, 0.8f, i, t); }
    }

    /** Critical Roll: a crimson die thrown like a blade, two cuts of light scissoring round it. */
    private void critical(MagicMesh m, float t, float dur, float len) {
        float out = 1 - smooth((t - dur + 4) / 4), fly = clamp(t / (0.55f * dur)), x = mix(2.6f, len, fly), y = 2.1f * sin(PI * fly), side = 2.3f * sin(PI * fly), spin = 13 * (1 - fly) * (1 - fly);
        if (t < 7) for (int k = -1; k <= 1; k += 2) { float o = ease(t / 4), gone = 1 - smooth((t - 3) / 4); for (int i = 0; i <= 8; i++) { float u = (i / 8f - 0.5f) * 2 * o; m.point(2.5f + 0.3f * u * u, u * 1.35f, k * u * 1.6f, 0.16f * (1 - u * u * 0.9f) * gone, i < 3 || i > 5 ? SCARLET : SUN); } m.blade(MOON, false, 1, 0, 0, 1, -k); }
        for (int k = -1; k <= 1; k += 2) {
            for (int i = 0; i <= 14; i++) { float u = i / 14f, bx = x + 0.6f - u * Math.min(3.8f, x - 1.3f), a = k * (u * 4.4f - t * 0.9f) + (k > 0 ? 0 : PI); float q = clamp((bx - 1.2f) / Math.max(1, len - 1.2f)); m.point(bx, 2.1f * sin(PI * q) + sin(a) * (1.4f + 0.18f * x) * sin(PI * clamp(u * 0.9f + 0.1f)), 2.3f * sin(PI * q) + cos(a) * (1.4f + 0.18f * x) * sin(PI * clamp(u * 0.9f + 0.1f)), 0.56f * sin(PI * clamp(u + 0.06f)) * out, blend(SUN, SCARLET, clamp(u * 2.2f))); }
            m.ribbon(STREAK, false, 1, -t * 0.2f);
        }
        m.streak(SOFT, true, x, y, side, -Math.min(x - 1.9f, 5.5f), -y * 0.4f, -side * 0.4f, 0.7f, alpha(SCARLET, 0.9f * out), alpha(SCARLET, 0));
        m.halo(x, y, side, 0.8f, 1.2f * out, alpha(SCARLET, 0.6f));
        d20(m, RUNEC, x, y, side, (1.7f + 0.08f * x) * out * (0.6f + 0.4f * smooth(t / 3)), rolled(17), spin, spin * 0.6f, PI / 2 + spin * 0.5f, -1.35f * smooth(fly * 1.4f - 0.4f), WHITE);      // it comes to rest on the number that was rolled
    }

    /** Bowling Roll: a heavy die tumbles corner over corner down the lane and sends the pins flying. */
    private void bowling(MagicMesh m, float t, float dur, float len) {
        float out = 1 - smooth((t - dur + 6) / 6), gy = -1.5f, s = 1.9f, end = Math.max(4, len), go = clamp(t / 13), x0 = 1.6f, dist = (end - x0) * go;
        // the lane: two gold rails that shoot ahead of it, hooking in from the caster's side as a bowler's throw does
        float front = Math.min(end, x0 + (end - x0) * ease(t / 8)), step = (end - x0) / 10;
        for (int side = -1; side <= 1; side += 2) for (int i = 0; i < 10; i++) { float ax = x0 + i * step, bx = Math.min(front, ax + step); if (bx <= ax) break; strut(m, ax, gy + 0.08f, side * 1.3f + hook(ax - x0, end), bx, gy + 0.08f, side * 1.3f + hook(bx - x0, end), 0.09f * out, DEEP, GOLD, out); if (i % 2 == 1) pip(m, ax, gy + 0.34f, side * 1.3f + hook(ax - x0, end), 0.11f * out, side > 0 ? SCARLET : INK); }
        float u = dist / s; int k = (int) u; float f = u - k, a = f * PI / 2;
        float cx = x0 + (k + 1) * s - s / 2 * cos(a) + s / 2 * sin(a) - s / 2, cy = gy + s / 2 * (cos(a) + sin(a)), cz = hook(cx - x0, end);
        float side0 = s * (0.65f + 0.35f * smooth(t / 3)) * out;
        shade(m, cx, gy, cz, 1.2f * side0);
        if (t < 14) { for (int i = 0; i <= 8; i++) { float bx = Math.max(x0, cx - i * 0.7f); m.point(bx, cy, hook(bx - x0, end), 0.8f * (1 - i / 9f), alpha(0xFFFFD890, 0.8f * (1 - i / 9f))); } m.ribbon(STREAK, false, 1, -t * 0.1f); }
        d6(m, IVORY, cx, cy, cz, side0, 5, 0, 0, PI / 2, (k % 4) * PI / 2 + a, WHITE);
        // where each corner struck the ground
        for (int i = 1; i <= Math.min(k, 12); i++) {
            float at = x0 + i * s - s / 2, age = t - 13 * (i * s) / (end - x0); if (age < 0 || age > 9) continue; float g = age / 9;
            square(m, at, gy + 0.06f, hook(at - x0, end), s * 0.45f + 0.9f * ease(g), 0, 0.06f * (1 - g), DEEP, GOLD, 1 - g);
            for (int d = -1; d <= 1; d += 2) FlowSoft.puff(m, at, gy + 0.25f + 0.3f * g, hook(at - x0, end) + d * (0.9f + 1.0f * ease(g)), 0.55f * (1 - g) + 0.05f, 0xFF8A6A44, 0xFFDCC498, 0.85f, i + d, t);
        }
        // six pins at the end of the lane
        float hit = clamp((t - 11.5f) / 8);
        for (int i = 0; i < 6; i++) {
            int row = i == 0 ? 0 : i < 3 ? 1 : 2; float px = end - 1.6f + row * 0.7f, pz = i == 0 ? 0 : i < 3 ? (i - 1.5f) * 0.9f : (i - 4) * 0.9f, side = pz == 0 ? (i == 0 ? 0.3f : -0.4f) : Math.signum(pz);
            float e = ease(hit), fx = px + e * (1.2f + rnd(i, 1) * 1.6f), fz = pz + e * side * (1.6f + rnd(i, 2)), fy = gy + 4 * hit * (1 - hit) * (2.6f + 1.5f * rnd(i, 3));
            PaintFigure.rest(); PIN.draw(m, fx, fy, fz, 0.06f * ease(t / 5) * out, side * 0.9f + hit * 5 * side, hit * (4.5f + i * 0.4f), -99, 99, 0.1f, WHITE);
        }
        if (t > 11.5f) { for (int i = 0; i < 5; i++) { float b = (i - 2) * 0.55f; star(m, end - 1.0f, gy + 1.2f + 3.2f * cos(b) * ease(hit), 3.2f * sin(b) * ease(hit), -1, 0, 0, 0.55f * sin(PI * hit) * out, t * 0.15f, DEEP, GOLD, SUN); } m.wave(end - 1.4f, gy + 0.5f, 0, 0, 1, 0, 3.0f, hit, GOLD); sparks(m, end - 1.2f, gy + 0.8f, 0, 2.6f, hit, m.some(14, 8), 5, SUN, AMBER); }
    }

    private static float hook(float along, float lane) { float u = clamp(along / lane); return 3.4f * (1 - u * u * u); }

    /** Snare Roll: a die is thrown, opens into its own frame round the foe and pins it there, chained to the ground. */
    private void snare(MagicMesh m, float t, float dur, float len) {
        float out = 1 - smooth((t - dur + 6) / 6), fly = clamp(t / 7), x = mix(1.2f, len, fly), y = 1.2f * sin(PI * fly) + 0.2f * fly, spin = 11 * (1 - fly);
        if (t < 9) { hoop(m, 1.7f, 0, 0, 1, 0, 0, 1.5f * ease(t / 4), 0.07f, 0.05f, t * 0.3f, 20, NIGHT, VIOLET, 1 - smooth((t - 5) / 4)); m.wave(1.7f, 0, 0, 1, 0, 0, 2.0f, t / 9, VIOLET); }
        float open = ease((t - 6) / 5);
        if (t < 7) { m.streak(SOFT, true, x, y, 0, -Math.min(x - 0.8f, 3.5f), 0.1f, 0, 0.45f, alpha(VIOLET, 0.9f), alpha(VIOLET, 0)); d20(m, RUNE, x, y, 0, 1.3f, 7, spin, spin * 0.7f, spin, 0, WHITE); return; }
        // the cage: the edges of the die, grown large and drawn tight
        float r = (2.7f - 0.3f * smooth((t - 11) / 6)) * open + 0.06f * sin(t * 0.8f) * (t < 20 ? 1 : 0.3f), turn = 0.35f + t * 0.025f, c = cos(turn), s = sin(turn), cy = 0.15f;
        for (int i = 0; i < 60; i += 2) {
            int a = EDGE[i] * 3, b = EDGE[i + 1] * 3;
            float ax = len + r * (ICO[a] * c + ICO[a + 2] * s), ay = cy + r * ICO[a + 1], az = r * (ICO[a + 2] * c - ICO[a] * s), bx = len + r * (ICO[b] * c + ICO[b + 2] * s), by = cy + r * ICO[b + 1], bz = r * (ICO[b + 2] * c - ICO[b] * s);
            strut(m, ax, ay, az, bx, by, bz, 0.09f * out, i % 6 == 0 ? AMBER : NIGHT, i % 6 == 0 ? GOLD : 0xFFB880FF, out);
        }
        for (int i = 0; i < 12; i++) { float ax = len + r * (ICO[i * 3] * c + ICO[i * 3 + 2] * s), ay = cy + r * ICO[i * 3 + 1], az = r * (ICO[i * 3 + 2] * c - ICO[i * 3] * s); rock(m, ax, ay, az, 0.13f * out, turn, DEEP, GOLD); }
        for (int i = 0; i < 4; i++) {
            float a = i * PI / 2 + 0.8f, gx = len + cos(a) * 3.6f, gz = sin(a) * 3.6f;
            for (int k = 0; k < 7; k++) { float u = (k + 0.5f) / 7 * open; box(m, mix(gx, len + cos(a) * r * 0.6f, u), mix(-1.0f, cy + r * 0.55f, u) - 0.25f * sin(PI * u), mix(gz, sin(a) * r * 0.6f, u), 0.1f * out, 0, 0, 0, 0.05f * out, 0.03f, 0, k % 2 == 0 ? 0.04f : 0.09f, 0.09f * out, ASH, 0xFFDCD6EE, out); }
            point3(m, gx, -1.0f, gz, 0, -1, 0, 0.18f * out, 0.1f, 0.3f, 1, 4, a, COAL, ASH, out);
        }
        square(m, len, -0.95f, 0, 2.9f * open, turn, 0.09f * out, NIGHT, VIOLET, out);
        float g = clamp((t - 7) / 8); m.wave(len, cy, 0, 1, 0, 0, 2.8f, g, LILAC);
        m.halo(len, cy, 0, 1.4f, 2.0f, alpha(VIOLET, 0.35f * out));
        m.streak(SOFT, true, len, cy + r, 0, 0, 3.2f * out, 0, 0.5f * out, alpha(VIOLET, 0.8f), alpha(VIOLET, 0));
        d20(m, RUNE, len, cy + r + 1.3f, 0, 1.9f * out * open, 7, t * 0.1f, 0.3f, t * 0.12f, -0.8f, WHITE);
    }
    /** A square bar from one point to another. */
    private static void strut(MagicMesh m, float ax, float ay, float az, float bx, float by, float bz, float w, int dark, int light, float left) {
        float dx = bx - ax, dy = by - ay, dz = bz - az, l = Math.max(1e-4f, FlowParts.len(dx, dy, dz));
        float ux = -dz, uz = dx, ul = (float) Math.sqrt(ux * ux + uz * uz); if (ul < 1e-4f) { ux = 1; uz = 0; ul = 1; } ux /= ul; uz /= ul;
        float vx = (dy * uz) / l, vy = (dz * ux - dx * uz) / l, vz = (-dy * ux) / l;
        box(m, (ax + bx) / 2, (ay + by) / 2, (az + bz) / 2, dx / 2, dy / 2, dz / 2, ux * w, 0, uz * w, vx * w, vy * w, vz * w, dark, light, left);
    }

    /** Rain of Dice: one of five lobbed high over the field and crashing down, smaller ones pelting round it. */
    private void rain(MagicMesh m, float t, float dur, float len) {
        int seed = (int) (len * 13) % 7;
        float out = 1 - smooth((t - dur + 4) / 4), fly = clamp(t / 13), x = mix(2.0f, len, fly), y = (5.0f + 0.3f * seed) * sin(PI * fly) * (1 - 0.15f * fly), z = (seed - 3) * 0.8f * sin(PI * fly), spin = t * 0.8f;
        if (t < 8) { m.wave(2.4f, 0.1f, 0, 0, 1, 0, 2.2f, t / 8, VIOLET); for (int i = 0; i < 5; i++) { float a = i * TAU / 5 + seed, g = t / 8; m.streak(SOFT, true, 2.4f + 0.4f * cos(a), -0.9f + 2.8f * ease(g), 1.45f * sin(a), 0, -1.1f * (1 - g), 0, 0.14f, alpha(LILAC, 1 - g), alpha(VIOLET, 0)); d6(m, i % 2 == 0 ? IVORY : RED, 2.4f + 0.4f * cos(a), -0.9f + 2.8f * ease(g), 1.45f * sin(a), 0.28f * (1 - g), 1 + i, t + i, t * 0.6f, a, 0, WHITE); } }
        for (int i = 0; i <= 8; i++) { float b = Math.max(0, fly - i * 0.035f); m.point(mix(2.0f, len, b), (5.0f + 0.3f * seed) * sin(PI * b) * (1 - 0.15f * b), (seed - 3) * 0.8f * sin(PI * b), 0.55f * (1 - i / 9f) * out, alpha(i < 3 ? LILAC : VIOLET, 1 - i / 9f)); }
        m.ribbon(STREAK, false, 1, -t * 0.1f);
        m.halo(x, y, z, 0.7f, 1.0f * out, alpha(VIOLET, 0.6f));
        d6(m, seed % 3 == 0 ? RED : IVORY, x, y, z, 1.35f * out, 1 + seed % 6, spin, spin * 0.7f, spin * 0.4f, 0, WHITE);
        // the rest of the handful comes straight down about the foe
        for (int i = 0, n = m.some(6, 3); i < n; i++) {
            float g = clamp((t - 3 - i * 1.1f) / 9); if (g <= 0) continue; float a = i * 2.4f + seed, r = 1.2f + 2.0f * rnd(i, seed), px = len + cos(a) * r, pz = sin(a) * r, py = mix(5.0f, -0.75f, g * g);
            if (g < 1) m.streak(SOFT, true, px, py, pz, 0, 2.6f, 0, 0.24f, alpha(LILAC, 0.9f), alpha(VIOLET, 0));
            d6(m, i % 3 == 0 ? RED : i % 3 == 1 ? GOLDEN : IVORY, px, py, pz, 0.6f * out, 1 + (i * 5 + seed) % 6, 6 * (1 - g), 5 * (1 - g), a, 0, WHITE);
        }
    }

    // ---------------------------------------------------------------- zone
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        switch (spell) {
            case 3 -> { loaded(m, t, dur, r); OwnEye.calm(m, t, dur); }
            case 6 -> lucky(m, t, dur, r);
            case 13 -> craps(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }

    /** Loaded Dice: three golden dice wheel round the caster, a weight is dropped into each, and each rolls twice: the better one stays. */
    private void loaded(MagicMesh m, float t, float dur, float r) {
        float out = 1 - smooth((t - dur + 10) / 10), R = Math.max(1.5f, r);
        hoop(m, 0, 0.07f, 0, 0, 1, 0, R * ease(t / 7), 0.09f, 0.05f, t * 0.03f, 36, DEEP, GOLD, out); hoop(m, 0, 0.07f, 0, 0, 1, 0, R * 0.62f * ease(t / 9), 0.05f, 0.03f, -t * 0.05f, 28, NIGHT, VIOLET, out);
        if (t < 12) m.wave(0, 0.1f, 0, 0, 1, 0, R * 2.0f, t / 12, GOLD);
        for (int i = 0; i < 3; i++) {
            float a = i * TAU / 3 + t * 0.075f, x = cos(a) * R, z = sin(a) * R, in = smooth((t - i * 2) / 6), y = 0.85f + 0.14f * sin(t * 0.15f + i * 2);
            float drop = clamp((t - 8 - i * 3) / 8), set = smooth((t - 8 - i * 3) / 12), spin = 8 * (1 - set);
            // the lead weight falling into it
            if (drop > 0 && drop < 1) { float wy = mix(3.4f, y + 0.35f, drop * drop); box(m, x, wy, z, 0.2f, 0, 0, 0, 0.14f, 0, 0, 0, 0.2f, COAL, 0xFF6A6480, 1); hoop(m, x, wy + 0.22f, z, sin(a), 0, -cos(a), 0.1f, 0.03f, 0.03f, 0, 10, COAL, ASH, 1); m.streak(SOFT, true, x, wy + 0.2f, z, 0, 0.9f, 0, 0.1f, alpha(GOLD, 0.8f), alpha(GOLD, 0)); }
            float flash = clamp((t - 16 - i * 3) / 8);
            if (flash > 0 && flash < 1) { m.wave(x, y, z, x, 0, z, 1.0f, flash, SUN); sparks(m, x, y, z, 0.9f, flash, m.some(8, 4), i, SUN, AMBER); }
            shade(m, x, 0, z, 0.4f * in * out);
            m.halo(x, y, z, 0.5f, 0.85f * out * in, alpha(GOLD, 0.55f));
            d6(m, GOLDEN, x, y, z, 0.62f * in * out, 6, spin, spin * 0.7f, -a + PI / 2, 0.5f * set, WHITE);
            // the worse roll, small and pale: it sinks away
            float lose = smooth((t - 22 - i * 3) / 8);
            if (lose < 1) d6(m, IVORY, cos(a + 0.55f) * R, y - 0.15f - 0.7f * lose, sin(a + 0.55f) * R, 0.36f * in * (1 - lose) * out, 2 + i, spin * 1.3f + t * 0.25f * (1 - set), spin, a, 0.3f, 0xFFB8A8E8);
            for (int k = 0; k < 8; k++) { float b = a - 0.09f * k; m.point(cos(b) * R, y, sin(b) * R, 0.14f * (1 - k / 8f) * out * in, alpha(GOLD, 1 - k / 8f)); }
            m.ribbon(STREAK, false, 1, -t * 0.08f);
        }
    }

    /** Lucky Seven: a golden seven over the caster's head, a four and a three circling, and clover about the feet for as long as the luck holds. */
    private void lucky(MagicMesh m, float t, float dur, float r) {
        float out = 1 - smooth((t - dur + 14) / 14), R = Math.max(2.1f, r), big = smooth((t - 3) / 6), rest = smooth((t - 36) / 16);
        float sy = mix(3.25f, 3.0f, rest) + 0.08f * sin(t * 0.12f), size = 0.052f * (1 - 0.45f * rest) * big * out * (1 + 0.25f * sin(PI * clamp((t - 9) / 7)));
        hoop(m, 0, 0.07f, 0, 0, 1, 0, R * ease(t / 8), 0.08f, 0.05f, t * 0.02f, 36, MOSS, LEAF, out);
        if (t < 14) { m.wave(0, 0.1f, 0, 0, 1, 0, R * 2.2f, t / 14, GOLD); swirl(m, 0, 3.0f, R * 0.95f, R * 0.5f, 4, t * 0.4f, 0.14f, GOLD, AMBER, 1 - t / 14); }
        if (big > 0.02f) {
            m.halo(0, sy, 0, 0.8f, 1.9f * big * out * (1 - 0.5f * rest), alpha(GOLD, 0.7f));
            put(m, SEVEN, 0, sy, 0, size, (float) Math.atan2(m.eye(0), m.eye(2)) + 0.35f * sin(t * 0.09f), 0);
            float g = clamp((t - 9) / 14); if (g > 0 && g < 1) { sparks(m, 0, sy, 0, 2.4f, g, m.some(16, 8), 9, SUN, AMBER); }
        }
        for (int k = 0; k < 2; k++) {
            float a = k * PI + t * 0.09f, x = cos(a) * R, z = sin(a) * R, set = smooth((t - 4 - k * 4) / 10), spin = 9 * (1 - set), y = mix(2.6f, 1.05f, set) + 0.1f * sin(t * 0.2f + k * 3);
            d6(m, k == 0 ? RED : IVORY, x, y, z, 0.55f * smooth(t / 4) * out, k == 0 ? 4 : 3, spin, spin * 0.6f, -a + PI / 2 + PI, 1.1f * set, WHITE);
            m.halo(x, y, z, 0.5f, 0.65f * out, alpha(k == 0 ? SCARLET : LILAC, 0.45f));
        }
        for (int i = 0, n = m.some(6, 4); i < n; i++) {
            float a = i * TAU / n - t * 0.035f, in = ease((t - i) / 8), x = cos(a) * R * 1.02f, z = sin(a) * R * 1.02f;
            put(m, CLOVER, x, 0.42f + 0.1f * sin(t * 0.15f + i), z, 0.033f * in * out, -a + PI / 2, -0.25f);
        }
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float g = frac(t / 26 + rnd(i, 4)), a = rnd(i, 5) * TAU, q = R * (0.6f + 0.5f * rnd(i, 6)); star(m, cos(a) * q, 0.2f + 2.4f * g, sin(a) * q, -cos(a), 0, -sin(a), 0.13f * sin(PI * g) * out, t * 0.1f, DEEP, GOLD, SUN); }
    }

    /** Craps Table: an eight sided felt table with a padded rail rises at the spot; the dice fly from rail to rail and every throw strikes. */
    private void craps(MagicMesh m, float t, float dur, float r) {
        float out = 1 - smooth((t - dur + 9) / 9), in = ease(t / 8), R = r * (0.35f + 0.65f * in) * (0.4f + 0.6f * out);
        if (out <= 0.02f) return;
        put(m, TABLE, 0, -0.04f, 0, R / 40, 0, 0);
        if (t < 10) { m.wave(0, 0.2f, 0, 0, 1, 0, r * 1.35f, t / 10, GOLD); for (int i = 0; i < 8; i++) { float a = i * PI / 4; FlowSoft.puff(m, cos(a) * r, 0.3f, sin(a) * r, 0.8f * sin(PI * t / 10), 0xFF8A6A44, 0xFFDCC498, 0.8f, i, t); } }
        // a throw every half second, from one rail toward the other
        for (int k = 0; k < 2; k++) {
            float beat = (t - 3) / 10 + k * 0.5f; if (beat < 0) continue; int no = (int) beat; float ph = beat - no, a = no * 2.3f + k * PI * 0.7f, e = ph * (2 - ph);
            for (int d = 0; d < 2; d++) {
                float b = a + (d == 0 ? 0.25f : -0.25f), x = mix(cos(a) * r * 0.86f, -cos(b) * r * 0.45f, e), z = mix(sin(a) * r * 0.86f, -sin(b) * r * 0.45f, e), s = 1.75f * in * out;
                float hop = ph < 0.55f ? 4.6f * sin(PI * ph / 0.55f) : ph < 0.8f ? 0.9f * sin(PI * (ph - 0.55f) / 0.25f) : 0, spin = 10 * (1 - e);
                shade(m, x, 0.1f, z, s * 0.8f);
                if (ph < 0.6f) m.streak(SOFT, true, x, 0.5f + hop, z, (cos(a) * r * 0.86f - x) * 0.4f, 0.3f, (sin(a) * r * 0.86f - z) * 0.4f, 0.28f, alpha(LILAC, 0.85f), alpha(VIOLET, 0));
                d6(m, d == 0 ? RED : IVORY, x, 0.12f + s / 2 + hop, z, s, 1 + (no * 5 + d * 3 + k) % 6, spin, spin * 0.8f, a + d, 0, WHITE);
                if (ph > 0.52f) { float g = (ph - 0.52f) / 0.48f; square(m, x, 0.14f, z, 0.6f + 1.4f * ease(g), a + d, 0.08f * (1 - g), NIGHT, LILAC, (1 - g) * out); sparks(m, x, 0.5f, z, 1.6f, g, m.some(6, 3), no + d, SUN, VIOLET); }
            }
        }
        // the pulse that hurts: every ten ticks a gold ring runs out to the rail
        float pulse = frac(t / 10); hoop(m, 0, 0.13f, 0, 0, 1, 0, r * 0.9f * ease(pulse), 0.09f * (1 - pulse), 0.04f, 0, 40, DEEP, GOLD, (1 - pulse) * out);
        for (int i = 0; i < 4; i++) {
            float a = i * PI / 2 + PI / 4, x = cos(a) * R * 0.72f, z = sin(a) * R * 0.72f;
            for (int k = 0, n = m.some(4, 2) + i % 2; k < n; k++) chip(m, i, x + 0.05f * sin(k * 2.0f), 0.18f + k * 0.17f, z + 0.05f * cos(k * 3.0f), 0.8f * smooth((t - 4 - k * 2) / 4) * out, 0, 0);
            for (int k = 0; k < 2; k++) chip(m, i + 1 + k, x + 0.7f * cos(a + 2 + k * 1.7f), 0.18f, z + 0.7f * sin(a + 2 + k * 1.7f), 0.75f * smooth((t - 6) / 4) * out, 0, 0);
        }
    }

    // ---------------------------------------------------------------- burst
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        switch (spell) {
            case 0 -> pipShock(m, t, dur, p);
            case 1 -> fateFall(m, t, dur, p);
            case 2 -> chipFountain(m, t, dur, p);
            case 4 -> snakeBite(m, t, dur, p);
            case 5 -> pipScatter(m, t, dur, p);
            case 8 -> criticalCut(m, t, dur, p);
            case 9 -> doubleOrNothing(m, t, dur, p);
            case 12 -> reroll(m, t, dur, p);
            case 14 -> imprint(m, t, dur, p);
            default -> { return false; }
        }
        return true;
    }

    /** Where the two dice land: a die face stamped on the ground as wide as the blast, pips flung to its corners and up. */
    private void pipShock(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), gy = -0.95f, reach = Math.max(2.2f, 4 * p - 1), o = ease(e * 2.2f), left = 1 - smooth((e - 0.6f) / 0.4f);
        square(m, 0, gy + 0.12f, 0, reach * 0.86f * o, 0.3f, 0.11f * left, DEEP, GOLD, left); for (int i = 0; i < 4; i++) { float a = 0.3f + PI / 4 + i * PI / 2; hoop(m, cos(a) * reach * 0.82f * o, gy + 0.1f, sin(a) * reach * 0.82f * o, 0, 1, 0, 0.3f * o, 0.17f * left, 0.04f, 0, 14, NIGHT, VIOLET, left); } square(m, 0, gy + 0.1f, 0, reach * 0.5f * ease(e * 3), 0.3f + PI / 4, 0.12f * left, NIGHT, VIOLET, left);
        m.wave(0, gy + 0.2f, 0, 0, 1, 0, reach, e, GOLD);
        for (int i = 0, n = m.some(14, 8); i < n; i++) { float a = i * TAU / n, q = reach * (0.45f + 0.5f * rnd(i, 1)) * o, h = gy + 0.3f + (2.6f + 1.4f * rnd(i, 2)) * 4 * e * (1 - e) * (0.4f + 0.6f * rnd(i, 3)); m.streak(SOFT, true, cos(a) * q, h, sin(a) * q, -cos(a) * 0.5f * (1 - e), -(1 - 2 * e) * 0.9f, -sin(a) * 0.5f * (1 - e), 0.13f, alpha(LILAC, 0.8f * left), alpha(VIOLET, 0)); d6(m, i % 3 == 0 ? RED : i % 3 == 1 ? GOLDEN : IVORY, cos(a) * q, h, sin(a) * q, 0.42f * left * smooth(e * 8), 1 + i % 6, t * 0.4f + i, t * 0.3f, a, 0, WHITE); }
        for (int i = 0; i < 4; i++) { float a = 0.3f + PI / 4 + i * PI / 2, q = reach * 0.86f * o * 1.2f; m.streak(SOFT, true, cos(a) * q, gy, sin(a) * q, 0, 3.0f * sin(PI * clamp(e * 1.4f)), 0, 0.4f * left, alpha(GOLD, 0.95f), alpha(GOLD, 0)); }
        m.light(0, gy + 0.8f, 0, 2.2f, GOLD, clamp(1 - e * 2.6f));
    }

    /** Fate Die's blow: the great die drops out of the sky and the wheel is stamped under it; on a natural twenty it is gold, with pillars all round. */
    private void fateFall(MagicMesh m, float t, float dur, float p) {
        boolean crit = p > 2; float e = clamp(t / dur), gy = -0.95f, reach = crit ? 4.0f : 2.7f, fall = clamp(t / 5), left = 1 - smooth((e - 0.65f) / 0.35f), o = ease((t - 4) / 8), s = (crit ? 2.7f : 2.2f) * left;
        float y = mix(6.0f, gy + s * 0.55f + 0.5f, fall * fall) + (t > 5 ? 0.45f * sin(PI * clamp((t - 5) / 6)) : 0);
        if (fall < 1) m.streak(SOFT, true, 0, y, 0, 0, 3.6f, 0, s * 0.45f, alpha(crit ? GOLD : VIOLET, 0.9f), alpha(VIOLET, 0));
        m.halo(0, y, 0, s, s * 1.3f, alpha(crit ? GOLD : VIOLET, 0.55f * left));
        d20(m, crit ? CRIT : RUNE, 0, y, 0, s, rolled(crit ? 20 : 7), 9 * (1 - fall), 7 * (1 - fall), 0.6f, crit ? -0.75f : 0, WHITE);
        if (t < 4) return;
        float g = clamp((t - 4) / (dur - 4));
        wheel(m, 0, gy + 3.1f, 0, m.eye(0), m.eye(2), (crit ? 2.9f : 2.5f) * o, t * 0.12f, crit ? DEEP : AMBER, GOLD, left);
        hoop(m, 0, gy + 0.1f, 0, 0, 1, 0, reach * o, 0.14f * left, 0.07f, t * 0.05f, 36, crit ? DEEP : NIGHT, crit ? GOLD : VIOLET, left);
        hoop(m, 0, gy + 0.1f, 0, 0, 1, 0, reach * 0.62f * o, 0.07f * left, 0.05f, -t * 0.08f, 28, NIGHT, VIOLET, left);
        for (int i = 0; i < 8; i++) { float a = i * TAU / 8 + 0.2f, c = cos(a), d = sin(a); box(m, c * reach * 0.81f * o, gy + 0.1f, d * reach * 0.81f * o, c * reach * 0.19f * o, 0, d * reach * 0.19f * o, 0, 0.04f, 0, -d * 0.08f * left, 0, c * 0.08f * left, DEEP, GOLD, left); pip(m, c * reach * o, gy + 0.3f, d * reach * o, 0.16f * left, i % 2 == 0 ? SCARLET : INK); }
        m.wave(0, gy + 0.15f, 0, 0, 1, 0, reach * 1.15f, g, crit ? GOLD : VIOLET);
        for (int i = 0, n = m.some(crit ? 8 : 10, 5); i < n; i++) { float a = i * TAU / n + 0.5f, q = reach * (0.35f + 0.55f * ease(g)); if (crit) beam(m, cos(a) * reach * 0.85f, gy, sin(a) * reach * 0.85f, 5.0f * ease((t - 4) / 6), 0.45f * left, 0xFFFFC030, left);
            else point3(m, cos(a) * q, gy + 2.8f * g * (1 - g), sin(a) * q, cos(a), 1.2f - 2 * g, sin(a), 0.18f * left, 0.2f, 0.8f, 1, 4, a + t * 0.2f, NIGHT, LILAC, left); }
        if (crit) { sparks(m, 0, 1.0f, 0, 4.2f, g, m.some(24, 12), 4, SUN, AMBER); for (int i = 0; i < 5; i++) { float a = i * TAU / 5 + t * 0.08f; star(m, cos(a) * 2.2f, 1.8f + g, sin(a) * 2.2f, -cos(a), 0, -sin(a), 0.45f * left * o, t * 0.1f, DEEP, GOLD, SUN); } }
        m.light(0, gy + 1.0f, 0, reach * 0.8f, crit ? GOLD : VIOLET, clamp(1 - g * 2.2f));
    }

    /** The bet goes off: chips burst up in a fountain and three tall stacks slam down round the foe. */
    private void chipFountain(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), gy = -0.95f, left = 1 - smooth((e - 0.7f) / 0.3f), reach = 2.7f, o = ease(e * 2.6f);
        for (int i = 0, n = m.some(20, 10); i < n; i++) {
            float a = i * 2.4f, g = clamp(e * 1.25f - 0.012f * i), q = reach * (0.3f + 0.75f * rnd(i, 1)) * ease(g), h = gy + 0.3f + (4.0f + 3.0f * rnd(i, 2)) * 4 * g * (1 - g) * 0.9f;
            chip(m, i, cos(a) * q, h, sin(a) * q, 0.6f * left * smooth(g * 9), t * 0.5f + i, t * 0.3f * (i % 2 == 0 ? 1 : -1));
        }
        for (int i = 0; i < 3; i++) {
            float a = i * TAU / 3 + 0.4f, down = clamp((t - 2 - i * 1.5f) / 4), q = 2.0f, x = cos(a) * q, z = sin(a) * q;
            for (int k = 0, n = m.some(9, 5); k < n; k++) chip(m, i + k % 2, x, gy + 0.15f + k * 0.22f + 4 * (1 - down * down), z, 0.85f * left * smooth(down * 5), 0, 0);
            if (down >= 1) square(m, x, gy + 0.1f, z, 0.45f + 0.9f * ease(clamp((t - 6 - i * 1.5f) / 8)), a, 0.07f * left, DEEP, GOLD, left);
        }
        m.wave(0, gy + 0.2f, 0, 0, 1, 0, reach * 1.1f, e, SCARLET); hoop(m, 0, gy + 0.1f, 0, 0, 1, 0, reach * o, 0.1f * left, 0.05f, t * 0.06f, 32, WINE, SCARLET, left);
        m.light(0, 0.2f, 0, 2.0f, 0xFFFF6A50, clamp(1 - e * 2.5f));
    }

    /** Snake Eyes' blast: the pair slam down side by side and a serpent rears in a coil round them. */
    private void snakeBite(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), gy = -0.95f, left = 1 - smooth((e - 0.7f) / 0.3f), o = ease(e * 3), reach = Math.max(1.9f, 3.0f * p), down = clamp(t / 4);
        for (int side = -1; side <= 1; side += 2) {
            float y = mix(2.8f, 0.9f, down * down) + 0.35f * sin(PI * clamp((t - 4) / 6));
            m.halo(side * 0.62f, y, 0, 0.6f, 0.9f * left, alpha(VENOM, 0.6f));
            d6(m, SNAKE, side * 0.72f, y, 0, 1.15f * left, 1, 7 * (1 - down), 5 * side * (1 - down), (float) Math.atan2(m.eye(0) - side * 0.72f, m.eye(2)), 1.3f * down, WHITE);
        }
        // the coil: two and a half turns up from the ground, its head reared
        int n = m.some(46, 26); float up = ease(e * 2.0f);
        for (int i = 0; i <= n; i++) { float u = i / (float) n, a = u * TAU * 2.4f + t * 0.25f, q = reach * (0.95f - 0.45f * u) * o; m.point(cos(a) * q, gy + 0.2f + 2.6f * u * u * up, sin(a) * q, (0.07f + 0.19f * sin(PI * clamp(u * 0.85f + 0.1f))) * left, i % 2 == 0 ? LEAF : MOSS); }
        m.ribbon(MOON, false, 1, 0);
        float a = TAU * 2.4f + t * 0.25f, q = reach * 0.5f * o, hx = cos(a) * q, hz = sin(a) * q, hy = gy + 0.2f + 2.6f * up;
        point3(m, hx, hy, hz, -sin(a), 0.1f, cos(a), 0.3f * left, 0.25f, 0.75f, 0.6f, 4, PI / 4, MOSS, LEAF, left);
        pip(m, hx + cos(a) * 0.22f, hy + 0.14f, hz + sin(a) * 0.22f, 0.09f * left, 0xFFFFD028); pip(m, hx - cos(a) * 0.22f, hy + 0.14f, hz - sin(a) * 0.22f, 0.09f * left, 0xFFFFD028);
        hoop(m, 0, gy + 0.08f, 0, 0, 1, 0, reach * o, 0.11f * left, 0.05f, -t * 0.07f, 30, MOSS, VENOM, left);
        m.wave(0, gy + 0.15f, 0, 0, 1, 0, reach * 1.15f, e, VENOM);
        for (int i = 0, k = m.some(10, 5); i < k; i++) { float b = i * TAU / k + 0.3f, g = clamp(e * 1.4f), w = reach * (0.5f + 0.6f * ease(g)); dye(MOSS, VENOM, SUN); glob(m, cos(b) * w, gy + 0.2f + 6.0f * g * (1 - g) * (0.4f + rnd(i, 2)), sin(b) * w, cos(b), 2 - 4 * g, sin(b), 0.14f * left, 1, t, i, 5, 1); }
    }

    /** One pip toss strikes: its pips scatter in a six, flat against the throw. */
    private void pipScatter(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), left = 1 - smooth((e - 0.6f) / 0.4f), o = ease(e * 2.4f), R = 2.3f;
        for (int i = 0; i < 6; i++) {
            float a = i * TAU / 6 + 0.5f, q = R * o, x = cos(a) * q, z = sin(a) * q, y = 0.4f + 1.4f * sin(a * 2 + 1) * o + 1.5f * o;
            m.streak(SOFT, true, x, y, z, -x * 0.65f, -y * 0.5f, -z * 0.65f, 0.16f, alpha(LILAC, 0.9f * left), alpha(VIOLET, 0));
            pip(m, x, y, z, 0.28f * left * smooth(e * 9), i == 0 ? SCARLET : i % 2 == 0 ? LILAC : VIOLET);
        }
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6, x = cos(a) * 1.7f * o, z = sin(a) * 1.7f * o; m.streak(SOFT, true, x, -0.85f, z, x * 0.3f, 2.8f * sin(PI * clamp(e * 1.3f)), z * 0.3f, 0.26f * left, alpha(LILAC, 0.95f), alpha(VIOLET, 0)); }
        d6(m, IVORY, 0, 2.6f + 0.7f * o - 0.3f * e, 0, 1.6f * left, 6, 8 * (1 - o), 6 * (1 - o), 0.7f, -0.4f, WHITE);
        float fx = -m.eye(2), fz = m.eye(0), fl = Math.max(0.1f, (float) Math.sqrt(fx * fx + fz * fz)), h = 1.9f * o; fx /= fl; fz /= fl;
        for (int i = 0; i < 4; i++) {                                    // a die face of light stands up round the foe, its three pips corner to corner
            float a = i * PI / 2, c = cos(a), d = sin(a);
            box(m, fx * c * h, 1.1f + d * h, fz * c * h, fx * -d * (h + 0.12f), c * (h + 0.12f), fz * -d * (h + 0.12f), fx * c * 0.24f * left, d * 0.24f * left, fz * c * 0.24f * left, fz * 0.09f, 0, -fx * 0.09f, NIGHT, VIOLET, left);
        }
        for (int i = -1; i <= 1; i++) pip(m, fx * i * h * 0.6f, 1.1f + i * h * 0.6f, fz * i * h * 0.6f, 0.52f * left * o, i == 0 ? SCARLET : LILAC);
        m.wave(0, -0.85f, 0, 0, 1, 0, 2.8f, e, LILAC); square(m, 0, -0.85f, 0, 1.3f * o, 0.8f, 0.09f * left, NIGHT, VIOLET, left);
        m.light(0, 0.2f, 0, 1.4f, VIOLET, clamp(1 - e * 2.5f));
    }

    /** Critical Roll lands: two cuts cross through the foe; a natural twenty (sent stronger) throws the golden die up over a starburst. */
    private void criticalCut(MagicMesh m, float t, float dur, float p) {
        boolean crit = p > 0.7f; float e = clamp(t / dur), left = 1 - smooth((e - 0.6f) / 0.4f), R = crit ? 3.2f : 2.5f;
        for (int k = -1; k <= 1; k += 2) {
            float g = clamp((t - (k < 0 ? 0 : 2.5f)) / 5);
            if (g <= 0) continue;
            float head = -1 + 2.2f * ease(g), nx = m.eye(0), nz = m.eye(2), l = Math.max(0.1f, (float) Math.sqrt(nx * nx + nz * nz)), sx = -nz / l, sz = nx / l; nx /= l; nz /= l;
            for (int layer = 0; layer < 3; layer++) {
                for (int i = 0; i <= 12; i++) { float u = mix(-1.15f, Math.min(1.15f, head * 1.15f), i / 12f), w = Math.max(0, 1 - u * u / 1.33f), o = 0.55f + 0.04f * layer;
                    m.point(sx * u * R * k + nx * o, 0.35f - u * R * 0.72f, sz * u * R * k + nz * o, (layer == 0 ? 0.55f : layer == 1 ? 0.2f : 0.07f) * w * w * left, layer == 0 ? alpha(crit ? GOLD : SCARLET, 0.6f * left) : layer == 1 ? (crit ? DEEP : SCARLET) : WHITE); }
                if (layer == 0) m.ribbon(SOFT, false, 1, 0); else m.ribbon(MOON, false, 1, 0);
            }
        }
        for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = i * 2.4f, q = R * ease(e * 2); point3(m, cos(a) * q, 0.3f + sin(a * 1.7f) * q * 0.6f, sin(a) * q, cos(a), sin(a * 1.7f) * 0.6f, sin(a), 0.09f * left, 0.08f, 0.3f, 1, 4, a + t * 0.4f, crit ? AMBER : WINE, crit ? SUN : SCARLET, left); }
        m.wave(0, -0.85f, 0, 0, 1, 0, R, e, crit ? GOLD : SCARLET);
        if (crit) {
            float up = ease(e * 2.2f), y = 1.1f + 1.3f * up; m.halo(0, y, 0, 1.0f, 1.8f * left, alpha(GOLD, 0.7f));
            d20(m, CRIT, 0, y, 0, 1.35f * left, 20, 9 * (1 - up), 7 * (1 - up), 0.2f, -1.2f, WHITE);
            for (int i = 0; i < 8; i++) { float a = i * PI / 4; star(m, cos(a) * R * up, -0.6f + 0.1f * i, sin(a) * R * up, 0, 1, 0, 0.36f * left, t * 0.1f, DEEP, GOLD, SUN); }
            sparks(m, 0, 0.6f, 0, 3.0f, e, m.some(20, 10), 2, SUN, AMBER);
        }
        m.light(0, 0.3f, 0, 1.6f, crit ? GOLD : SCARLET, clamp(1 - e * 2.6f));
    }

    /** Double or Nothing: two great dice drop either side and spin on their corners; won (sent stronger) they burst gold to six blocks, lost they crumble to ash. */
    private void doubleOrNothing(MagicMesh m, float t, float dur, float p) {
        boolean won = p > 1.5f; float e = clamp(t / dur), gy = -0.95f, down = clamp(t / 7), pop = clamp((t - 0.42f * dur) / (0.58f * dur)), R = 6.0f, s = 1.15f;
        for (int k = -1; k <= 1; k += 2) {
            float x = 3.4f, z = k * 2.9f, y = mix(6.0f, gy + s * 0.75f, down * down) + 0.5f * sin(PI * clamp((t - 7) / 5));
            if (down < 1) m.streak(SOFT, true, x, y, z, 0, 3.0f, 0, 0.55f, alpha(won ? GOLD : VIOLET, 0.9f), alpha(VIOLET, 0));
            shade(m, x, gy, z, 1.1f * (1 - pop));
            if (pop <= 0) { m.halo(x, y, z, 1.2f, 1.3f, alpha(won ? GOLD : VIOLET, 0.3f + 0.4f * down)); d6(m, k < 0 ? RED : IVORY, x, y, z, s, pair((k + 1) / 2, won ? k < 0 ? 5 : 2 : k < 0 ? 1 : 3), (t < 7 ? 8 * (1 - down) : 0) + 0.7854f, 0.6155f + (t < 7 ? 6 * (1 - down) : 0), t * t * 0.04f * k, 0, WHITE); }
            else if (won) {
                float o = ease(pop), left = 1 - smooth((pop - 0.55f) / 0.45f);
                for (int i = 0; i < 9; i++) { float u = frac(i / 9f + pop * 1.6f), a = i * 2.2f + pop * 7; star(m, x + 0.55f * cos(a), gy + 5.0f * u, z + 0.55f * sin(a), -1, 0.2f, 0, 0.34f * left * (1 - u * 0.6f), t * 0.15f, DEEP, GOLD, SUN); }
                m.halo(x, y, z, 1.0f, 2.2f * left, alpha(GOLD, 0.8f));
                for (int i = 0, n = m.some(9, 5); i < n; i++) { float a = i * 2.4f + k, q = 2.4f * o; d6(m, GOLDEN, x + cos(a) * q, y + 2.4f * sin(PI * pop) * rnd(i, 3) - 1.2f * pop, z + sin(a) * q, 0.36f * left, 1 + i % 6, t * 0.4f + i, t * 0.3f, a, 0, WHITE); }
                sparks(m, x, y, z, 2.8f, pop, m.some(14, 7), k + 3, SUN, AMBER);
            } else {
                float left = 1 - smooth((pop - 0.45f) / 0.55f);
                for (int i = 0, n = m.some(8, 5); i < n; i++) { float a = i * 2.4f + k, q = 1.3f * ease(pop); rock(m, x + cos(a) * q * rnd(i, 1), Math.max(gy + 0.15f, y + (rnd(i, 2) - 0.3f) * 0.8f - 3.0f * pop * pop), z + sin(a) * q * rnd(i, 4), 0.34f * left, a + t * 0.1f, 0xFF4A4458, 0xFFB8B2C6); }
                for (int i = 0; i < 5; i++) { float a = i * TAU / 5; FlowSoft.puff(m, x + cos(a) * 0.8f * ease(pop), y - 0.3f + 0.8f * pop, z + sin(a) * 0.8f * ease(pop), 0.7f * sin(PI * pop) + 0.05f, COAL, ASH, 0.9f, i + k, t); }
            }
        }
        if (t < 7) return;
        float g = clamp((t - 7) / (dur - 7)), left = 1 - smooth((g - 0.6f) / 0.4f);
        if (won) {
            float big = clamp((t - 0.42f * dur) / (0.4f * dur));
            hoop(m, 0, gy + 0.12f, 0, 0, 1, 0, R * ease(g * 1.4f), 0.2f * left, 0.08f, t * 0.04f, 44, DEEP, GOLD, left); square(m, 0, gy + 0.1f, 0, R * 0.62f * ease(g * 2), 0.5f, 0.16f * left, NIGHT, LILAC, left);
            m.wave(0, gy + 0.2f, 0, 0, 1, 0, R * 1.05f, g, GOLD); if (big > 0) { m.wave(0, gy + 0.4f, 0, 0, 1, 0, R, big, SUN); for (int i = 0; i < 10; i++) { float a = i * TAU / 10 + 0.3f; chip(m, 1, cos(a) * R * 0.85f, gy + 0.3f + 3.4f * sin(PI * big), sin(a) * R * 0.85f, 0.7f * left, big * 8 + i, big * 5); star(m, cos(a) * R * 0.85f, gy + 0.6f, sin(a) * R * 0.85f, -cos(a), 0.3f, -sin(a), 0.5f * left * sin(PI * clamp(big * 1.3f)), t * 0.1f, DEEP, GOLD, SUN); } }
        } else {
            hoop(m, 0, gy + 0.1f, 0, 0, 1, 0, R * ease(g * 1.6f), 0.07f * left, 0.04f, 0, 44, 0xFF4A4458, ASH, left);
            m.wave(0, gy + 0.2f, 0, 0, 1, 0, R * 0.6f, g, ASH);
        }
    }

    /** Reroll: two arrows wind the throw backwards round you, black luck is flung off and the dice roll again, green. */
    private void reroll(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), gy = -0.95f, left = 1 - smooth((e - 0.75f) / 0.25f), in = ease(t / 6), R = 2.3f, back = -t * 0.34f * (1 - 0.4f * e);
        for (int k = 0; k < 2; k++) {
            float y = gy + 0.35f + (0.2f + 0.7f * k) * ease(e * 1.6f);
            PaintFigure.rest(); ARROW.draw(m, 0, y, 0, R / 20 * in * (0.3f + 0.7f * left), back + k * PI + PI / 2, 0, -99, 99, 0.1f, WHITE);
            for (int i = 0; i <= 10; i++) { float a = -(back + k * PI + PI / 2) - i * 0.17f; m.point(cos(a) * R, y, sin(a) * R, 0.13f * (1 - i / 11f) * in * left, alpha(0xFF6AE0FF, 1 - i / 11f)); }
            m.ribbon(STREAK, false, 1, t * 0.1f);
        }
        for (int i = 0; i < 3; i++) {
            float a = i * TAU / 3 + t * 0.22f, q = R * 0.92f, x = cos(a) * q, z = sin(a) * q, y = gy + 0.4f + 1.0f * ease(e * 1.4f) * (0.6f + 0.2f * i), turn = smooth((e - 0.45f) / 0.3f);
            d6(m, IVORY, x, y, z, 0.46f * left * in, 6, -back * 2.2f * (1 - turn), -back * 1.6f * (1 - turn), -a + PI / 2, 0.9f * turn, blend(0xFFB0A0C8, 0xFFB8FFC8, turn));
            if (turn > 0.5f) m.halo(x, y, z, 0.4f, 0.7f * left, alpha(LEAF, 0.6f));
        }
        // the bad result, thrown away
        for (int i = 0, n = m.some(12, 6); i < n; i++) { float a = i * 2.4f, g = clamp(e * 1.8f - 0.02f * i), q = 2.0f + 1.2f * ease(g); if (g >= 1) continue; float y = gy + 0.6f + rnd(i, 2) * 1.2f + 0.6f * g - 1.2f * g * g; crystal(m, cos(a) * q, y, sin(a) * q, cos(a) * 0.45f * (1 - g), 0.1f, sin(a) * 0.45f * (1 - g), 0.13f * (1 - g * 0.6f), a + t * 0.5f, 0xFF241038, 0xFF8A4AB8, 1 - g * g); }
        // healing crosses
        for (int i = 0, n = m.some(8, 5); i < n; i++) { float g = frac(e * 1.3f + rnd(i, 6)), a = i * TAU / n, q = 2.0f + 0.6f * rnd(i, 7), k = sin(PI * g) * left * smooth(e * 3), x = cos(a) * q, z = sin(a) * q, y = gy + 0.2f + 2.3f * g;
            box(m, x, y, z, -sin(a) * 0.18f * k, 0, cos(a) * 0.18f * k, 0, 0.06f * k, 0, cos(a) * 0.04f, 0, sin(a) * 0.04f, MOSS, 0xFF7AFF9A, 1); box(m, x, y, z, -sin(a) * 0.06f * k, 0, cos(a) * 0.06f * k, 0, 0.18f * k, 0, cos(a) * 0.045f, 0, sin(a) * 0.045f, MOSS, 0xFF7AFF9A, 1); }
        hoop(m, 0, gy + 0.08f, 0, 0, 1, 0, 2.8f * in, 0.08f * left, 0.04f, back, 32, MOSS, LEAF, left);
        m.wave(0, gy + 0.15f, 0, 0, 1, 0, 3.1f, clamp(e * 1.5f), LEAF);
    }

    /** One of the rain strikes: a die face with its five pips is punched into the ground and the die bounces off it. */
    private void imprint(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), gy = -0.95f, left = 1 - smooth((e - 0.6f) / 0.4f), o = ease(e * 3.5f), R = 2.1f;
        square(m, 0, gy + 0.1f, 0, R * o, 0.25f, 0.15f * left, NIGHT, LILAC, left);
        for (int i = 0; i < 5; i++) { float a = 0.25f + PI / 4 + i * PI / 2, q = i == 4 ? 0 : R * 0.68f * o; m.sign(MOON, false, cos(a) * q, gy + 0.08f, sin(a) * q, 0, 1, 0, 0, 0, 0); hoop(m, cos(a) * q, gy + 0.09f, sin(a) * q, 0, 1, 0, 0.2f * o, 0.12f * left, 0.03f, 0, 12, NIGHT, VIOLET, left); }
        for (int i = 0, n = m.some(8, 4); i < n; i++) { float a = i * TAU / n, q = R * (0.8f + 0.7f * ease(e * 2)); rock(m, cos(a) * q, gy + 0.15f + 2.8f * e * (1 - e), sin(a) * q, 0.2f * left, a + t * 0.2f, 0xFF4A4458, 0xFFB8B2C6); }
        d6(m, IVORY, 0, gy + 0.6f + 2.4f * sin(PI * clamp(e * 1.25f)), 0, 1.5f * left, 4, 7 * e, 5 * e, 0.8f, 0, WHITE);
        for (int i = 0, n = m.some(5, 3); i < n; i++) { float g = clamp(t / dur * 1.15f), a = i * TAU / 5 + 0.3f, q = 0.5f + 2.6f * ease(g); d6(m, i % 3 == 0 ? RED : i % 3 == 1 ? GOLDEN : IVORY, cos(a) * q, gy + 0.6f + (3.4f + 0.5f * (i % 2)) * sin(PI * clamp(g * 0.85f)), sin(a) * q, 1.0f * left, 1 + i, 9 * g, 6 * g, a, 0, WHITE); }
        for (int i = 0; i < 4; i++) { float g = clamp((t - i * 2.0f) / 6); if (g <= 0 || g >= 1) continue; float a = i * 2.1f + 0.7f, x = cos(a) * 0.9f, z = sin(a) * 0.9f, y = mix(5.5f, gy + 0.3f, g * g); m.streak(SOFT, true, x, y, z, 0, 2.0f, 0, 0.22f, alpha(LILAC, 0.9f), alpha(VIOLET, 0)); d6(m, i % 2 == 0 ? RED : GOLDEN, x, y, z, 0.8f, 1 + i, 6 * g, 4 * g, a, 0, WHITE); }
        m.streak(SOFT, true, 0, gy, 0, 0, 4.0f * (1 - e), 0, 0.6f * left, alpha(LILAC, 0.9f * (1 - e)), alpha(VIOLET, 0));
        m.wave(0, gy + 0.15f, 0, 0, 1, 0, 2.3f, e, VIOLET);
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + 0.4f; FlowSoft.puff(m, cos(a) * R * o, gy + 0.25f, sin(a) * R * o, 0.45f * sin(PI * e) + 0.02f, 0xFF8A6A44, 0xFFDCC498, 0.8f, i, t); }
    }
}
