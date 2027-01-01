package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.BeastSpells.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** The other pages of Beast Magic, in the same fur and ivory: the ram, the worn pelt, the claws, the pack, the tiger's paws, the hawk's eye, the great beasts and the hunt of their king. */
final class BeastMore extends MagicArt {
    private static final String[] PAGES = {};
    private static final int CHARGE = 0, FORM = 1, FERAL = 2, PACK = 3, TIGER = 4, HAWK = 5, SPIRIT = 6, PRIMAL = 7, KING = 8;
    private static final PaintFigure RAM = new PaintFigure("beast_ram", KIT), WOLF = new PaintFigure("beast_wolf", KIT), BROW = new PaintFigure("beast_hawk", KIT);
    private static final float[] D = new float[3];
    /** The pages lie in {@link BeastSpells}. */
    @Override String[] pages() { return PAGES; }
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) { switch (spell) { case CHARGE -> { G = -1; charge(m, t, dur, len); } case FERAL -> { G = -1.5f; feral(m, t, dur, len); } default -> { return false; } } return true; }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) { G = 0.03f; switch (spell) { case TIGER -> { if (dur < 25) spring(m, t, dur); else pounce(m, t, dur, r); } case HAWK -> hawk(m, t, dur, r); case SPIRIT -> rise(m, t, dur, r); case KING -> king(m, dur > 99 ? t + KINGS - dur : t + KINGS, dur > 99 ? KINGS : KINGS + dur, r); default -> { return false; } } return true; }
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) { G = -0.97f; switch (spell) { case FORM -> form(m, t, dur); case PACK -> pack(m, t, dur, p); case PRIMAL -> primal(m, t, dur); case HAWK -> brow(m, t, dur); default -> { return false; } } return true; }
    @Override boolean turns(int spell) { return spell == FORM || spell == HAWK || spell == PRIMAL; }
    @Override boolean caster(int spell) { return spell == FORM; }
    @Override float seek(int spell, int part, float size) { return switch (spell) { case CHARGE -> 8; case FERAL -> 5; case PACK -> 4; case TIGER -> size; case HAWK -> size; default -> 0; }; }
    @Override float blow(int spell, float dur) { return switch (spell) { case CHARGE, FERAL -> 1.5f; case TIGER -> dur < 25 ? -1 : 1; case PRIMAL -> 5; case KING -> dur > 99 ? -1 : 0.5f; default -> -1; }; }

    // ------------------------------------------------------------------ Beast Charge
    /** Shoulder first and low: a bull's horned head and withers lie round the caster, plough up the whole way and toss whatever stood in it. */
    private static void charge(MagicMesh m, float t, float dur, float len) {
        boolean mine = own(m, len, 0); float left = 1 - smooth((t - dur + 6) / 6), toss = key(t, 0.6f, 0, 2.6f, 1, 8, 0.25f), end = clamp((t - dur + 9) / 8), in = ease((t + 1.2f) / 2.2f); int from = m.quads();
        // the whole way: two deep ruts, earth thrown to both sides, torn air at the shoulders
        for (int s = -1; s <= 1; s += 2) { furrows(m, 0.2f, s * 0.42f, len + 0.5f, s * 0.36f, 2, 0.17f, 0.075f, ease((t + 1) / 2), left);
            for (int l = 0; l < 3; l++) { for (int k = 0; k <= 9; k++) { float f = k / 9f; to(mix(0.3f + 0.5f * l, len + 0.6f, f * ease((t + 1) / 2)), G + 0.55f + 0.42f * l + 0.10f * sin(f * 9 + l * 2), s * (0.95f - 0.12f * l + 0.55f * (1 - f) * (1 - f)), (0.25f - 0.05f * l) * (0.25f + 0.9f * f)); } stroke(m, l == 1 ? ROARS : GASH, clamp((t - 2 - l) / 7), WHITE); } }
        for (int i = 0; i < 4; i++) { float x = 0.8f + (len - 1.2f) * i / 3; clods(m, x, 0, -0.4f, i % 2 == 0 ? 1 : -1, 1.8f, 0.9f, 0.20f, t + 1 - 0.4f * i, 12, 5, 221 + i); ringDust(m, x, 0, 0.8f, t + 1 - 0.4f * i, 10, 5, 225 + i); }
        from = m.quads(); PaintFigure.rest(); PaintFigure.bend(1, mix(0.52f, -0.55f, toss), 0, 0.10f * sin(t * 0.6f));
        float x = len - 0.05f + (mine ? 0.95f : 0) + 0.35f * in, y = G + (mine ? 0.02f : 0.92f) + 0.12f * toss; fig(m, RAM, x, y, 0, 1, mix(-0.20f, 0.12f, toss), 0, 0.2f, 1, 0, 0.060f * (mine ? 0.95f : 1.1f), 1);
        if (!mine) for (int k = 0; k < 24; k++) { int row = k / 8; float a = PI * (k % 8 + 0.5f) / 8, c = cos(a), s = sin(a); lock(m, x - 0.35f - 0.32f * row, y + 0.25f + (0.62f - 0.10f * row) * s, (0.78f - 0.12f * row) * c, -0.9f, 0.35f * s, 0.5f * c, 0.62f, 0.44f, 0.2f, k % 3 == 1 ? UNDER : GOLD, WHITE); }
        tear(m, from, end, -0.7f, 0.2f, 0);
        // the end of the way
        ringDust(m, len + 0.9f, 0, 1.2f, t - 1, 11, 9, 231); clods(m, len + 0.9f, 0, 1, 0, 2.6f, 1.3f, 0.26f, t - 1, 14, 9, 233); tufts(m, len, 0.2f, 0, t - 1.5f, 13, 8, 1.8f, 0.34f, GOLD, 235);
        for (int i = 0, k = Math.min(SITE.foes, 4); i < k; i++) if (!SITE.friend[i] && Math.abs(SITE.z[i]) < 2.2f && SITE.x[i] > -1) struck(m, SITE.x[i], SITE.y[i] + 0.55f * SITE.high[i], SITE.z[i], SITE.high[i] / 2, t - 1.5f, GASH, GOLD, i);
    }

    // ------------------------------------------------------------------ Beast Form
    /** A limb of the caster, from the joint to the end, swung as they walk; pixels to the right and up. */
    private static void limb(MagicMesh m, int part, float right, float up, float long1, float r, int rows, int per, float k, float t) {
        float a = CasterDouble.swing(part), P = 0.0586f, y = G + up * P, z = right * P; pelt(m, 0.10f * long1 * P * sin(a), y - 0.10f * long1 * P * cos(a), z, long1 * P * sin(a), y - long1 * P * cos(a), z, r, r * 0.92f, rows, per, 0.30f * k, GOLD, 0.20f, t);
    }
    /** Worn as long as it lasts: a thin pelt on arms and legs, a ridge down the back, upright ears and a tail; the caster stays in sight inside. */
    private static void form(MagicMesh m, float t, float dur) {
        boolean mine = own(m, 0, 0); float k = ease((t + 0.5f) / 5), end = clamp((t - dur + 9) / 9), breathe = 1 + 0.06f * sin(t * 0.22f); int from = m.quads();
        if (mine) { for (int s = -1; s <= 1; s += 2) for (int j = 0; j < 6; j++) lock(m, 0.95f, -0.16f - 0.10f * j + 0.02f * sin(t * 0.2f + j), s * (1.12f - 0.05f * j), 0.25f, 0.55f, -s * (0.35f + 0.08f * (j % 3)), 0.30f * k * breathe, 0.17f, 0.1f, j % 3 == 1 ? UNDER : GOLD, WHITE); }
        else {
            for (int s = -1; s <= 1; s += 2) { limb(m, s > 0 ? 2 : 3, 6 * s, 22, 11, 0.155f, 4, 6, k * breathe, t); limb(m, s > 0 ? 4 : 5, 2.1f * s, 12, 11, 0.150f, 3, 5, k * breathe, t);
                for (int j = 0; j < 3; j++) lock(m, 0.05f - 0.10f * j, G + 1.84f, s * (0.17f + 0.025f * j), -0.25f, 1, s * 0.35f, 0.34f * k - 0.05f * j, 0.20f, 0.05f, j == 1 ? UNDER : GOLD, WHITE);                             // ears
                for (int j = 0; j < 5; j++) lock(m, -0.05f + 0.05f * (j % 2), G + 1.44f - 0.04f * j, s * (0.13f + 0.075f * j), -0.55f, 0.65f, s * (0.3f + 0.15f * j), 0.30f * k * breathe, 0.24f, 0.25f, j % 2 == 0 ? GOLD : UNDER, WHITE); }     // the collar
            for (int j = 0; j < 10; j++) lock(m, -0.13f, G + 1.40f - 0.075f * j, 0.05f * (j % 2 == 0 ? 1 : -1), -1, 0.40f, 0.25f * sin(j * 2.1f), (0.40f - 0.018f * j) * k * breathe, 0.26f, 0.3f, j % 3 == 0 ? UNDER : GOLD, WHITE);
            float X0 = -0.13f, Y0 = G + 0.74f, Z0 = 0; for (int j = 1; j <= 6; j++) { float f = j / 6f, X = -0.13f - 0.85f * f * k, Y = G + 0.74f + 0.34f * sin(f * 3.2f) - 0.20f * f, Z = 0.34f * f * sin(t * 0.24f - f * 2.2f); pelt(m, X0, Y0, Z0, X, Y, Z, 0.05f, 0.05f, 2, 4, 0.24f * k, j > 4 ? UNDER : GOLD, 0.18f, 0); X0 = X; Y0 = Y; Z0 = Z; } }
        if (t < 5) tear(m, from, 1 - k, 0, -0.5f, 0); tear(m, from, end, 0, 0.3f, 0);
        ringDust(m, 0, 0, 0.9f, t, 10, 8, 241); clods(m, 0, 0, 0, 0, 1.3f, 0.7f, 0.17f, t, 12, 7, 243); tufts(m, 0, 0.3f, 0, t, 14, 12, 1.7f, 0.34f, GOLD, 245); tufts(m, 0, 0.3f, 0, t - dur + 12, 12, 10, 1.4f, 0.32f, GOLD, 247);
        for (int s = -1; s <= 1; s += 2) furrows(m, 0.35f, s * 0.22f, 0.95f, s * 0.42f, 3, 0.10f, 0.03f, ease((t + 0.5f) / 2), 1 - smooth((t - 24) / 8));
    }

    // ------------------------------------------------------------------ Feral Claws
    /** Right, left, and both together: three claws each time, one rake across the other, until the air in front is all torn. */
    private static void feral(MagicMesh m, float t, float dur, float len) {
        boolean mine = own(m, 0, 0); float end = clamp((t - 11) / 6), left = 1 - smooth((t - dur + 5) / 5); int from = m.quads();
        for (int s = 1; s >= -1; s -= 2) {
            float at = s > 0 ? 0.4f : 3.0f, a = ease((t - at + 0.6f) / 1.5f), b = ease((t - 6.0f) / 1.4f), up = span(t, 4.2f, 5.6f, 6.0f, 7.2f); D[0] = mix(0.20f, 0.95f, a) - 0.5f * up; D[1] = mix(0.85f, -0.45f, a) + 1.1f * up; D[2] = s * (mix(0.55f, -0.55f, a) + 0.95f * up + 0.45f * b);
            float x = D[0] * 0.30f, y = -0.10f + D[1] * 0.30f, z = s * 0.40f + D[2] * 0.30f, size = 0.040f; if (mine) { x = 0.95f; y = mix(0.30f, -0.70f, Math.max(a - up, 0)); z = s * mix(1.45f, 0.80f, Math.max(a - up, 0)); size = 0.026f; }
            PaintFigure.rest(); PaintFigure.bend(1, mix(-0.4f, 0.3f, a) - 0.5f * up, 0, 0); PaintFigure.bend(2, mix(-0.3f, 0.45f, a) - 0.5f * up, 0, 0); fig(m, PAW, x, y, z, D[0], D[1], D[2], -D[1] * D[0], 1, s * 0.4f, size, s);
            float l = 17 * size; pelt(m, x, y, z, x + D[0] * l, y + D[1] * l, z + D[2] * l, 5.2f * size, 6.6f * size, mine ? 2 : 3, 6, 8.5f * size, GOLD, 0.45f, t);
        }
        if (t < 1) tear(m, from, 0.5f * (1 - t), -0.4f, 0, 0); tear(m, from, end, -0.3f, 0.2f, 0);
        for (int w = 0; w < 4; w++) { int s = w % 2 == 0 ? 1 : -1; float at = w == 0 ? 0.6f : w == 1 ? 3.4f : 6.6f, e = t - at, go = ease((e + 0.7f) / 1.4f), eat = clamp((e - 3.5f) / 5.5f), X = Math.min(len - 0.6f, 2.0f + 0.35f * w); if (e < -0.6f) continue;
            for (int i = 0; i < 3; i++) { float o = (i - 1) * 0.55f; for (int k = 0; k <= 8; k++) { float f = k / 8f * go, q = -1.1f + 2.2f * f, flat = w > 1 ? 0.62f : 1; to(X - 0.9f + 1.35f * cos(q * 0.9f) - 0.10f * Math.abs(o), 0.05f - 1.35f * sin(q) * flat + o * 0.72f, -s * (1.55f * sin(q) + o * 0.55f), (i == 1 ? 0.21f : 0.16f) * (float) Math.pow(sin(PI * clamp(0.06f + 0.9f * k / 8f)), 0.7)); } stroke(m, w == 1 ? ROARS : GASH, eat, WHITE); }
            furrows(m, 1.7f, s * 1.2f, len + 0.2f, -s * 1.0f, 3, 0.26f, 0.05f, ease(e / 2), left); clods(m, len * 0.6f, 0, 0.7f, -s * 0.8f, 1.9f, 0.8f, 0.19f, e, 11, 4, 251 + w); }
        ringDust(m, len * 0.6f, 0, 1.2f, t - 1, 12, 9, 256); tufts(m, len * 0.55f, 0, 0, t - 1, 13, 12, 1.8f, 0.32f, GOLD, 257); foes(m, t, 1.5f, 0, 1.1f, GASH, GOLD);
    }

    // ------------------------------------------------------------------ Pack Hunt
    /** One running wolf: where it is, along which way (radians from +x), how far in its bound. */
    private static void wolf(MagicMesh m, float x, float y, float z, float way, float ph, float reach, float size, float dip) {
        PaintFigure.rest(); float a = sin(ph), b = sin(ph + 0.5f), c = sin(ph + 2.7f), d = sin(ph + 3.2f); PaintFigure.bend(0, 0.10f * sin(ph + 1) - 0.25f * reach, 0, 0); PaintFigure.bend(1, dip - 0.10f * sin(ph + 1), 0.10f * sin(ph * 0.3f), 0); PaintFigure.bend(2, 0.15f + 0.65f * reach, 0, 0);
        PaintFigure.bend(3, mix(-0.75f * a, -1.15f, reach), 0, 0); PaintFigure.bend(4, mix(-0.75f * b, -1.0f, reach), 0, 0); PaintFigure.bend(5, mix(-0.75f * c, 0.95f, reach), 0, 0); PaintFigure.bend(6, mix(-0.75f * d, 0.85f, reach), 0, 0); PaintFigure.bend(7, 0.35f + 0.2f * a, 0.25f * sin(ph * 0.5f), 0);
        fig(m, WOLF, x, y, z, cos(way), 0, sin(way), 0, 1, 0, size, 1);
    }
    /** Four wolves run round the caster; every ten ticks another one breaks out of the ring, leaps at a foe and is back in it. */
    private static void pack(MagicMesh m, float t, float dur, float p) {
        float in = ease((t + 1) / 4), end = clamp((t - dur + 10) / 10), r = Math.min(3.2f, 1.9f * p), turn = 0.115f * t; int beat = (int) (t / 10), n = Math.min(SITE.foes, 4); if (n > 0 && SITE.friend[beat % n]) n = 0; float bite = frac(t / 10) * 1.25f, out = bite < 1 ? sin(PI * bite) : 0;
        for (int i = 0; i < 4; i++) {
            float a = turn + TAU * i / 4, x = cos(a) * r, z = sin(a) * r, way = a + PI / 2, ph = t * 0.95f + i * 1.7f, y = G + 0.10f * Math.abs(sin(ph * 0.5f)), leap = 0; int from = m.quads();
            if (beat % 4 == i && end == 0 && t > 0) { float fx, fz, fy; if (n > 0) { int f = beat % n; fx = SITE.x[f]; fz = SITE.z[f]; fy = SITE.y[f] - G; } else { fx = cos(a + 0.5f) * r * 1.55f; fz = sin(a + 0.5f) * r * 1.55f; fy = 0; }
                float dx = fx - x, dz = fz - z, l = Math.max(0.1f, (float) Math.sqrt(dx * dx + dz * dz)), g = out * Math.max(0, l - 0.75f) / l, to = (float) Math.atan2(dz, dx), q = (float) Math.atan2(sin(to - way), cos(to - way)); x += dx * g; z += dz * g; leap = out; way += q * smooth(bite < 0.6f ? bite * 5 : (1 - bite) * 2.5f); y += (0.75f + fy) * leap;
                if (n > 0) struck(m, fx, SITE.y[beat % n] + 0.55f * SITE.high[beat % n], fz, SITE.high[beat % n] / 2, frac(t / 10) * 10 - 4, GASH, GOLD, beat & 7); }
            wolf(m, x, y, z, way, ph, leap, 0.052f * mix(0.6f, 1, in), 0.15f);
            for (int j = 0; j < 5; j++) lock(m, x - cos(way) * (0.10f + 0.12f * j), y + 0.98f - 0.04f * j, z - sin(way) * (0.10f + 0.12f * j), -cos(way), 0.55f - 0.05f * j, -sin(way), 0.36f, 0.24f, 0.25f, j % 2 == 0 ? GOLD : UNDER, WHITE);
            if (t < 4) tear(m, from, 1 - in, 0, -0.4f, 0); tear(m, from, clamp(end * 1.4f - 0.1f * i), cos(way) * 0.8f, 0.1f, sin(way) * 0.8f);
            for (int j = 0; j < 2; j++) { float q = frac(t * 0.11f + j * 0.5f), b = a - 0.115f * 9 * q; if (end < 0.5f) dust(m, cos(b) * r, G + 0.10f + 0.25f * q, sin(b) * r, 0.14f + 0.26f * q, i * 2 + j, 0.5f * (1 - q)); }
            for (int j = 0; j < 5; j++) { float s = 0.115f * 7, k0 = (float) Math.floor((turn + 0.4f) / s) - j, b = k0 * s - 0.4f + TAU * i / 4, age = (turn - (k0 * s - 0.4f)) / 0.115f; if (k0 < 0 || age < 0 || age > 34) continue; furrows(m, cos(b) * r, sin(b) * r, cos(b + 0.16f) * r, sin(b + 0.16f) * r, 2, 0.16f, 0.035f, 1, (1 - age / 34) * (1 - end)); }
        }
        clods(m, 0, 0, 0, 0, r, 0.8f, 0.17f, t, 12, 9, 261);
    }

    // ------------------------------------------------------------------ Tiger Pounce
    /** Where the tiger sprang from: two hind paws kicked off, earth thrown backwards, striped strokes that follow the leap. */
    private static void spring(MagicMesh m, float t, float dur) {
        float e = t + 1, left = 1 - smooth((t - dur + 6) / 6); for (int s = -1; s <= 1; s += 2) { furrows(m, 0.45f, s * 0.42f, -0.75f, s * 0.62f, 4, 0.13f, 0.045f, ease(e / 1.5f), left); clods(m, -0.2f, s * 0.4f, -1, s * 0.3f, 2.2f, 1.2f, 0.22f, e, 13, 7, 271 + s); }
        ringDust(m, -0.1f, 0, 1.0f, e, 11, 9, 273); tufts(m, 0.3f, 1.1f, 0, e, 13, 8, 1.4f, 0.32f, GOLD, 275);
        float go = ease(e / 4.5f), eat = clamp((t - 3) / 7); for (int s = 0; s < 5; s++) { float o = (s - 2) * 0.36f; for (int k = 0; k <= 8; k++) { float f = k / 8f * go; to(0.4f + 4.6f * f, G + 0.45f + 0.30f * (s % 2) + 2.0f * f * (1.45f - f), o * (1 - 0.35f * f), 0.17f * sin(PI * (0.08f + 0.84f * k / 8f))); } stroke(m, s % 2 == 0 ? GASH : ROARS, eat, WHITE); }
        for (int s = -1; s <= 1; s += 2) { int from = m.quads(); PaintFigure.rest(); PaintFigure.bend(0, 0.55f, 0, 0); PaintFigure.bend(1, 0.25f, 0, 0); PaintFigure.bend(2, -0.3f, 0, 0); if (!own(m, 0, 0)) fig(m, LEG, 0.5f + 0.7f * go, G + 1.15f + 0.5f * go, s * 0.34f, 1, 0.5f, 0, -0.5f, 1, 0, 0.052f, s); tear(m, from, clamp((t - 0.6f) / 6), 1.1f, 0.5f, 0); }
    }
    /** Where it lands: two striped paws, each as big as the caster, slam down in front and rake the ground open. */
    private static void pounce(MagicMesh m, float t, float dur, float r) {
        boolean mine = own(m, 0, 0); float end = clamp((t - 9) / 8), hit = t - 0.8f, left = 1 - smooth((t - dur + 7) / 7); int from = m.quads();
        for (int s = -1; s <= 1; s += 2) { float a = ease((t + 1.4f) / 2.2f), drag = ease((t - 2) / 5), x = 0.55f - 0.25f * drag, y = G + mix(2.1f, 1.35f, a), z = s * (mine ? 1.10f : 0.85f), dx = 0.85f, dy = mix(0.35f, -0.62f, a), dz = s * 0.10f, size = 0.062f;
            PaintFigure.rest(); PaintFigure.bend(1, mix(-0.5f, 0.30f, a), 0, 0); PaintFigure.bend(2, mix(-0.5f, 0.35f, a), 0, 0); fig(m, PAW, x, y, z, dx, dy, dz, 0.6f, 1, 0, size, s);
            for (int j = 0; j < 4; j++) { float b = j * 4.6f * size, c = b + 4.6f * size; pelt(m, x + dx * b, y + dy * b, z + dz * b, x + dx * c, y + dy * c, z + dz * c, (5.6f + 0.35f * j) * size, (5.9f + 0.35f * j) * size, 1, 8, (j % 2 == 1 ? 6.6f : 8.5f) * size, j % 2 == 1 ? NIGHT : GOLD, 0.42f, t); }
            float px = x + dx * 30 * size, pz = z + dz * 30 * size; furrows(m, px + 0.6f, pz + s * 0.2f, px - 1.0f, pz + s * 0.05f, 4, 0.24f, 0.07f, ease((t - 1) / 5), left); ringDust(m, px, pz, 1.1f, hit, 11, 8, 281 + s); clods(m, px, pz, 0.8f, s * 0.4f, 2.2f, 1.2f, 0.25f, hit, 14, 8, 284 + s); }
        tear(m, from, end, -0.3f, 0.2f, 0);
        for (int i = 0; i < 7; i++) { float a = TAU * (i + 0.5f) / 7, c = cos(a), s = sin(a), g = ease((hit + 0.5f) / 3); furrows(m, c * 0.8f, s * 0.8f, c * r * 0.95f, s * r * 0.95f, 1, 0, 0.09f, g, left); }
        ringDust(m, 0, 0, r * 0.75f, hit, 12, 14, 287); tufts(m, 0.8f, 0.9f, 0, hit, 13, 12, 2.2f, 0.36f, GOLD, 289); foes(m, t, 1, 0, 9, GASH, GOLD);
    }

    // ------------------------------------------------------------------ Hawk Eye
    /** A hawk's brow and beak lie over the caster's face; above every foe in reach an eye of the same gold opens, looks down, narrows and is gone. */
    private static void brow(MagicMesh m, float t, float dur) {
        boolean mine = own(m, 0, 0); float k = ease((t + 0.6f) / 2), end = clamp((t - dur + 9) / 8); int from = m.quads();
        if (mine) { float o = smooth((t - 12) / 8); for (int s = -1; s <= 1; s += 2) for (int j = 0; j < 7; j++) lock(m, 1.4f, G + 1.62f + 0.98f + 0.02f * j + 0.5f * (1 - k) + 0.7f * o - 0.16f * Math.max(0, j - 3), s * (0.25f + 0.26f * j), 0.1f, -0.75f, s * 0.55f, 0.40f + 0.05f * j, 0.32f, 0, j % 3 == 1 ? UNDER : GOLD, WHITE); }
        else { fig(m, BROW, 0.03f, G + 1.42f, 0, 1, -0.05f, 0, 0, 1, 0, 0.064f, 1); for (int s = -1; s <= 1; s += 2) for (int j = 0; j < 5; j++) lock(m, -0.18f, G + 1.80f - 0.10f * j, s * (0.14f + 0.05f * j), -1, 0.55f - 0.16f * j + 0.06f * sin(t * 0.5f + j), s * 0.55f, 0.55f, 0.26f, 0.15f, j % 2 == 0 ? GOLD : UNDER, WHITE); }
        if (t < 1.4f) tear(m, from, 1 - k, -0.4f, 0.2f, 0); tear(m, from, end, -0.5f, 0.3f, 0); tufts(m, 0, G + 1.6f, 0, t, 13, 7, 0.9f, 0.26f, GOLD, 291);
    }
    private static void hawk(MagicMesh m, float t, float dur, float r) {
        // the look: rings of torn air that run out low over the ground
        for (int w = 0; w < 2; w++) { float f = (t + 0.5f - 3 * w) / 9; if (f <= 0 || f >= 1) continue; float R = 0.9f + (r - 0.9f) * ease(f); for (int s = 0; s < 7; s++) { for (int j = 0; j <= 4; j++) { float a = TAU * (s + 0.62f * j / 4) / 7 + w; to(cos(a) * R, G + 0.35f + 0.08f * sin(a * 9 + w), sin(a) * R, 0.16f * sin(PI * (0.12f + 0.8f * j / 4f))); } stroke(m, HOLY, clamp((f - 0.5f) * 2), WHITE); } }
        int n = SITE.foes; if (n < 0) { eye(m, 3.6f, 2.55f, 1.2f, t - 1.5f, dur, 1, 0); eye(m, 5.4f, 2.55f, -2, t - 2.2f, dur, 1, 1); }
        for (int i = 0; i < n; i++) { if (SITE.friend[i]) continue; float d = (float) Math.sqrt(SITE.x[i] * SITE.x[i] + SITE.z[i] * SITE.z[i]); eye(m, SITE.x[i], SITE.y[i] + SITE.high[i] + 0.62f, SITE.z[i], t - 0.8f - 0.28f * d, dur - 0.8f - 0.28f * d, 1, i); }
    }
    /** An eye that looks at whoever watches: two heavy lids, a gold iris in steps, a slit. */
    private static void eye(MagicMesh m, float x, float y, float z, float t, float dur, float s, int id) {
        float open = ease(t / 2.2f) * (1 - smooth((t - dur + 6) / 5)); if (t < 0 || open < 0.02f) return; float a = m.eye(0) - x, b = m.eye(2) - z, l = 1 / Math.max(0.1f, (float) Math.sqrt(a * a + b * b)), rx = -b * l, rz = a * l; a *= l; b *= l; float blink = 1 - 0.85f * span(t, 9, 10, 10.4f, 11.6f), h = 0.30f * s * open * blink, w = 0.60f * s * (0.6f + 0.4f * open), slit = mix(0.14f, 0.045f, smooth(t / 7)) * s, look = 0.10f * sin(t * 0.35f + id);
        for (int q = 0; q < 4; q++) { float R = (q == 0 ? 0.31f : q == 1 ? 0.27f : q == 2 ? 0.17f : 0) * s; int c = q == 0 ? INK : q == 1 ? 0xFFC08E36 : q == 2 ? 0xFFF6DC8C : INK; for (int j = -4; j <= 4; j++) { float v = j / 4f, u = q == 3 ? slit * (1 - v * v) : (float) Math.sqrt(Math.max(0, 1 - v * v)) * R, H = q == 3 ? 0.25f * s : R, o = 0.012f * q; float Y = clamp((v * H / h + 1) / 2) * 2 * h - h; m.node(x + rx * (look - u) + a * o, y + Y, z + rz * (look - u) + b * o, WU, WV, c); m.node(x + rx * (look + u) + a * o, y + Y, z + rz * (look + u) + b * o, WU, WV, c); } m.net(KIT, false, 2); }
        for (int g = -1; g <= 1; g += 2) { for (int j = 0; j <= 7; j++) { float f = j / 7f * 2 - 1; to(x + rx * f * w * 1.1f + a * 0.06f, y + g * h * (1 - f * f) * 1.12f + (g > 0 ? 0.10f * f * f * s : -0.05f * f * f) + (g > 0 ? 0.04f : 0), z + rz * f * w * 1.1f + b * 0.06f, (g > 0 ? 0.115f : 0.065f) * s * (0.35f + 0.75f * (1 - f * f))); } stroke(m, g > 0 ? GASH : ROARS, 0, WHITE); }
        for (int j = 0; j < 5; j++) lock(m, x + rx * (j - 2) * 0.22f * s + a * 0.05f, y + h + 0.10f - 0.035f * (j - 2) * (j - 2), z + rz * (j - 2) * 0.22f * s + b * 0.05f, rx * (j - 2) * 0.4f, 0.8f, rz * (j - 2) * 0.4f, 0.28f * s * open, 0.19f * s, 0.1f, j % 2 == 0 ? GOLD : UNDER, WHITE);
    }

    // ------------------------------------------------------------------ Spirit Beast, the summons
    /** It claws its way up: two great paws break out of the ground on both sides of the place, drag the earth open, and what they are made of gathers into the beast that stands there. */
    private static void rise(MagicMesh m, float t, float dur, float r) {
        float up = ease((t + 1) / 3), drag = ease((t - 2.5f) / 5), end = clamp((t - 9) / 9), left = 1 - smooth((t - dur + 7) / 7); int from = m.quads();
        for (int s = -1; s <= 1; s += 2) { float x = 0.55f - 0.7f * drag, z = s * 1.25f, dy = mix(1.1f, -0.30f, drag), size = 0.055f; PaintFigure.rest(); PaintFigure.bend(1, mix(-0.2f, 0.75f, drag), 0, 0); PaintFigure.bend(2, 0.45f * drag, 0, 0); float y = G - 1.0f * (1 - up) + 0.35f * drag; fig(m, PAW, x, y, z, 0.55f, dy, -s * 0.10f, -dy, 0.8f, 0, size, s); float l = 15 * size, q = 1 / (float) Math.sqrt(0.31f + dy * dy); pelt(m, x, Math.max(G, y), z, x + 0.55f * l * q, y + dy * l * q, z, 6 * size, 7 * size, 3, 7, 9 * size, GOLD, 0.42f, t); }
        tear(m, from, end, 0, 0.5f, 0);
        for (int i = 0; i < 9; i++) { float a = TAU * i / 9 + 0.2f, c = cos(a), s = sin(a); furrows(m, c * 0.5f, s * 0.5f, c * r * (0.8f + 0.3f * (i % 2)), s * r * (0.8f + 0.3f * (i % 2)), 1, 0, 0.09f, ease((t + 1) / 3), left); }
        clods(m, 0, 0, 0, 0, r * 1.1f, 1.7f, 0.27f, t + 0.5f, 15, 16, 301); ringDust(m, 0, 0, r * 0.7f, t + 0.5f, 13, 14, 303);
        for (int i = 0, k = m.some(26, 13); i < k; i++) { float q = clamp((t - 1 - 5 * rnd(i, 305)) / 9); if (q <= 0 || q >= 1) continue; float a = TAU * rnd(i, 306) + 2.2f * q, d = r * 1.15f * (1 - q * q) + 0.35f; lock(m, cos(a) * d, G + 0.15f + 1.5f * q * rnd(i, 307), sin(a) * d, -cos(a + 0.7f), 0.5f, -sin(a + 0.7f), 0.55f * sin(PI * clamp(0.2f + 0.75f * q)), 0.32f, 0.1f, i % 3 == 0 ? UNDER : GOLD, WHITE); }
    }

    // ------------------------------------------------------------------ Primal Beast Form
    /** The great beast takes its bearer: its maw rises behind the caster, falls shut over them, and the fur it breaks into stays on them. */
    private static void primal(MagicMesh m, float t, float dur) {
        boolean mine = own(m, 0, 0); float up = ease((t + 0.6f) / 2.6f), shut = ease((t - 3.4f) / 1.6f), hit = t - 4.8f, end = clamp((t - 7) / 8), left = 1 - smooth((t - dur + 7) / 7); int from = m.quads(); float wide = mix(0.4f, 1.25f, up) * (1 - shut) + 0.02f;
        PaintFigure.rest(); PaintFigure.bend(1, -0.62f * wide, 0, 0); PaintFigure.bend(2, 0.42f * wide, 0, 0); if (!mine || t < 12) fig(m, MAW, -0.70f - 0.45f * (1 - shut) + (mine ? 0.45f : 0), G + mix(0.4f, 1.28f, up), 0, 1, 0.10f * (1 - shut), 0, -0.1f, 1, 0, 0.074f * mix(0.6f, 1, up), 1);
        if (!mine) for (int k = 0; k < 34; k++) { int ring = k / 17; float a = PI * (k % 17 + 0.5f - 0.4f * ring) / 17, c = cos(a), s = sin(a); lock(m, -0.95f - 0.45f * ring - 0.35f * (1 - shut), G + 1.42f * up + (0.90f - 0.12f * ring) * s, (1.08f - 0.15f * ring) * c, -0.75f, 0.8f * s + 0.10f * sin(t * 0.8f + k), c, 0.95f + 0.45f * (k % 2), 0.52f, 0.2f, k % 3 == 1 ? UNDER : GOLD, WHITE); }
        if (t < 2) tear(m, from, 1 - up, 0, -0.9f, 0); tear(m, from, end, 0.3f, -0.1f, 0);
        for (int i = 0; i < 4; i++) { float a = PI / 4 + PI / 2 * i, c = cos(a), s = sin(a); furrows(m, c * 0.5f, s * 0.5f, c * 2.3f, s * 2.3f, 3, 0.22f, 0.07f, ease(hit / 2), left); }
        ringDust(m, 0, 0, 1.6f, hit, 13, 14, 311); clods(m, 0, 0, 0, 0, 2.6f, 1.5f, 0.25f, hit, 14, 13, 313);
        for (int i = 0, k = m.some(24, 12); i < k; i++) { float q = clamp((t - 7 - 5 * rnd(i, 315)) / 8); if (q <= 0 || q >= 1) continue; float a = TAU * rnd(i, 316) + 1.6f * q, d = 2.1f * (1 - q) * (1 - q) + 0.34f; lock(m, cos(a) * d, G + 0.2f + 1.5f * rnd(i, 317), sin(a) * d, -cos(a + 0.9f), 0.2f, -sin(a + 0.9f), 0.50f * sin(PI * clamp(0.25f + 0.7f * q)), 0.30f, 0.1f, i % 3 == 0 ? UNDER : GOLD, WHITE); }
    }

    // ------------------------------------------------------------------ King of the Hunt
    /** The tick of its blow. It is sent twice: for the wind-up, as long as that lasts, and with the release. */
    private static final float KINGS = 150;
    /** One after the other the wolves of the king step out of the dust on both sides of the caster and wait with lowered heads. Then the bulls come through between them, and the whole herd goes over the field in one direction and is gone. */
    private static void king(MagicMesh m, float t, float dur, float r) {
        boolean far = m.some(2, 1) < 2; float left = dur > KINGS ? 1 - smooth((t - dur + 14) / 14) : 1; int wolves = far ? 3 : 6, rams = far ? 2 : 3; float go = Math.max(0, t - 120), run = go * go * 0.0055f * r / 16 + go * 0.12f * r / 16;
        for (int i = 0; i < wolves; i++) { float come = t - 6 - 15 * i, in = ease(come / 5); if (come <= 0) continue; float side = (i % 2 == 0 ? 1 : -1) * (0.20f + 0.12f * (i / 2)) * r, x = r * (0.24f - 0.24f * (i / 2)) + run * (1 + 0.05f * (i % 3)), z = side + 0.4f * sin(t * 0.05f + i), end = clamp((x - r * 0.80f) / (r * 0.25f)), rush = smooth(go / 8); if (end >= 1) continue; int from = m.quads(); float ph = mix(0.25f * sin(t * 0.12f + i), t * 0.85f + i * 1.3f, rush), y = G + 0.35f * Math.abs(sin(ph * 0.5f)) * rush;
            wolf(m, x, y, z, 0.05f * sin(t * 0.07f + i) * (1 - rush), ph, 0.30f * rush * Math.abs(sin(ph * 0.5f)), 0.115f, mix(0.42f, 0.1f, rush)); if (come < 6) tear(m, from, 1 - in, -0.6f, -0.6f, 0); tear(m, from, end, 1.4f, 0.2f, 0);
            clods(m, r * (0.24f - 0.24f * (i / 2)), side, 0, 0, 1.6f, 0.9f, 0.22f, come, 13, 6, 321 + i); ringDust(m, r * (0.24f - 0.24f * (i / 2)), side, 1.2f, come, 12, 6, 331 + i); if (rush > 0) for (int j = 0; j < 3; j++) { float q = frac(t * 0.14f + j / 3f); dust(m, x - 1.2f - 2.4f * q, G + 0.3f + 0.6f * q, z + 0.4f * (j - 1), 0.4f + 0.7f * q, i + j, 0.6f * (1 - q) * (1 - end)); } }
        for (int i = 0; i < rams; i++) { float e = t - 121 - 2 * i, x = -r * 0.85f + run * 1.6f - 1.1f * i, z = (i == 0 ? 0.14f : i == 1 ? -0.17f : 0.40f) * r, end = clamp((x - r * 0.85f) / (r * 0.25f)), hop = Math.abs(sin(t * 0.55f + i * 1.1f)); if (e <= 0 || end >= 1) continue; int from = m.quads(); PaintFigure.rest(); PaintFigure.bend(1, 0.30f - 0.35f * hop, 0, 0); fig(m, RAM, x, G + 1.55f + 0.30f * hop, z, 1, 0.12f - 0.25f * hop, 0, 0, 1, 0, 0.125f, 1);
            pelt(m, x - 0.3f, G + 1.9f + 0.25f * hop, z, x - 3.0f, G + 1.5f + 0.1f * hop, z, 1.05f, 0.65f, 3, 8, 1.35f, GOLD, 0.35f, t); if (e < 4) tear(m, from, 1 - e / 4, -1, -0.5f, 0); tear(m, from, end, 1.8f, 0.2f, 0);
            for (int j = 0; j < 4; j++) { float q = frac(t * 0.12f + j / 4f); dust(m, x - 1 - 3 * q, G + 0.4f + 0.9f * q, z + 0.8f * sin(j * 2.4f + i), 0.6f + 1.0f * q, i + j, 0.65f * (1 - q) * (1 - end)); } }
        // the ground they went over
        float way = clamp(run / (1.1f * r)); if (go > 2) { for (int i = 0; i < 5; i++) { float z = (i - 2) * 0.17f * r; furrows(m, -r * 0.8f, z, r * 0.95f, z * 1.05f, 3, 0.32f, 0.11f, way, left); }
            for (int i = 0; i < (far ? 4 : 8); i++) { float x = -r * 0.7f + 1.5f * r * i / (far ? 4 : 8), at = 128 + 26 * (float) Math.sqrt((i + 1) / (far ? 4f : 8f)); clods(m, x, (rnd(i, 341) - 0.5f) * 0.8f * r, 1, 0, 3.4f, 1.9f, 0.36f, t - at, 15, 6, 342 + i); } }
        tufts(m, 0, 1.2f, 0, t - KINGS, 16, 14, 0.5f * r, 0.6f, GOLD, 351);
    }
}
