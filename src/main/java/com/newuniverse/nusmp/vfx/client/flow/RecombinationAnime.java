package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Recombination Magic: a house soaked in mana that takes itself apart along seams of warm light, turns its rooms by quarter turns and locks them together again as something else. Heavy walls, dust, and mana the colour of a hearth. */
final class RecombinationAnime extends MagicArt {
    private static final int SCREW = 0, ROCKET = 8, MINI = 9;                                      // their places in RecombinationSpells
    static final int WHITE = 0xFFFFFFFF, DUST = 0xFFB9A184, MUD = 0xFF7A6248, GOLD = 0xFFFFB347, FIRE = 0xFFFF7A1E, HOT = 0xFFFFF0C0, WIND = 0xFFE8E4DC;
    static final float TAU = 6.2832f, PI = 3.1416f, HALF = 1.5708f;
    static final int KIT = picture("magic_kit_recombination_anime");
    static float G = -1.5f;
    private static final HouseFigure FIST = new HouseFigure("recomb_fist", KIT), DRILL = new HouseFigure("recomb_drill", KIT), SMALL = new HouseFigure("recomb_mini", KIT), BITS = new HouseFigure("recomb_bits", KIT);
    @Override String[] pages() { return new String[0]; }
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) { G = spell == MINI ? -0.6f : -1.5f; switch (spell) { case SCREW -> screw(m, t, dur, len); case ROCKET -> rocket(m, t, dur, len); case MINI -> mini(m, t < 9 ? 2 * t : t + 9, dur + 9, len); default -> { return false; } } return true; }

    // ------------------------------------------------------------------ dust, earth, warm light
    private static final float[] SEE = new float[10], P = new float[3];
    private static void puff(MagicMesh m, float x, float y, float z, float half, int i, float left) { m.sprite(SMOKE, false, x, y, z, half, i * 1.7f, alpha(blend(DUST, MUD, rnd(i, 9) * 0.7f), left)); }
    /** A ring of dust that rolls out over the ground. */
    private static void roll(MagicMesh m, float x, float z, float r, float e, float life, int many, float size, int salt) {
        if (e < 0 || e > life) return; for (int i = 0, k = m.some(many, many / 2); i < k; i++) { float q = clamp(e / (life * (0.7f + 0.3f * rnd(i, salt)))), a = TAU * (i + 0.6f * rnd(i, salt + 1)) / k, R = r * (0.35f + 0.75f * ease(q)) * (0.8f + 0.4f * rnd(i, salt + 2)); if (q < 1) puff(m, x + cos(a) * R, G + size * (0.4f + 0.7f * q * rnd(i, salt + 3)), z + sin(a) * R, size * (0.5f + 0.8f * ease(q)), i + salt, 0.85f * (1 - q * q)); }
    }
    /** A line of warm light: a seam where walls come apart or close. */
    private static void seam(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float w, float k) { if (k < 0.02f) return; for (int p = 0; p < 2; p++) { int c = alpha(p == 0 ? FIRE : HOT, k * (p == 0 ? 0.75f : 1)); float h = p == 0 ? w * 3.2f : w; m.point(x0, y0, z0, h * 0.4f, c); m.point(mix(x0, x1, .5f), mix(y0, y1, .5f), mix(z0, z1, .5f), h, c); m.point(x1, y1, z1, h * 0.4f, c); m.ribbon(SOFT, true, 0, 0.5f); } }
    /** Pieces of the house thrown about: they fly, fall and lie, then sink. */
    private static void bits(MagicMesh m, float x, float y, float z, float dx, float dz, float e, float stay, int many, float far, float up, float size, int salt) {
        if (e < 0 || e > stay) return;
        for (int i = 0, k = m.some(many, many / 2); i < k; i++) {
            float a = TAU * (i + rnd(i, salt)) / k, v = far * (0.4f + 0.6f * rnd(i, salt + 1)), T = 7 + 6 * rnd(i, salt + 2), q = e / T, h = up * (0.4f + 0.7f * rnd(i, salt + 3)), g = Math.min(1, q), down = y - G - 0.08f, H = q < 1 ? y - down * g * g + h * 4 * g * (1 - g) * 0.9f : G + 0.08f, s = g * (3 + 5 * rnd(i, salt + 4)), sink = clamp((e - stay * 0.8f) / (stay * 0.2f));
            BITS.piece(m, (i * 3 + salt) % 8, x + (cos(a) * 0.8f + dx) * v * g, H - sink * 0.5f, z + (sin(a) * 0.8f + dz) * v * g, size * (0.5f + 0.7f * rnd(i, salt + 5)), s, s * 0.7f + i, q < 1 ? s * 0.5f : HALF * (i % 2), G - 0.02f);
        }
    }
    /** Torn ground: a bowl with a broken rim. {@code k} 0..1 how far open. */
    private static void crater(MagicMesh m, float x, float z, float r, float k, int salt) {
        if (k < 0.03f) return; int s = m.some(22, 12); for (int i = 0; i < 5; i++) { float f = i == 0 ? 0.05f : i == 1 ? 0.45f : i == 2 ? 0.78f : i == 3 ? 0.98f : 1.26f, h = i == 2 ? 0.05f : i == 3 ? 0.17f : i == 4 ? -0.03f : 0; for (int j = 0; j <= s; j++) { int q = j % s; float a = TAU * q / s, R = r * f * (1 + (i > 1 ? (i == 4 ? 0.55f : 0.28f) * (rnd(q, salt + i) - 0.5f) : 0)) * k, H = G + 0.02f + h * r * 0.55f * k * (i == 3 ? 0.4f + 1.1f * rnd(q, salt + 1) : 1); int c = i == 0 ? 0xFF4A3A30 : i == 1 ? 0xFF6A5644 : i == 2 ? 0xFFB09880 : WHITE; m.node(x + cos(a) * R, H, z + sin(a) * R, (4 + 56 * j / (float) s) / 512, (386 + 14 * i) / 512f, c); } } m.net(KIT, false, s + 1);
    }
    /** The sun behind a fist: long flame points round a white-gold heart, always turned to you. */
    private static void sun(MagicMesh m, float x, float y, float z, float r, float t, float k) {
        if (k < 0.02f) return; m.facing(x, y, z, SEE); int n = m.some(18, 11);
        for (int p = 0; p < 2; p++) for (int i = 0; i < n; i++) { float a = TAU * (i + 0.5f * p) / n + 0.05f * sin(t + i), l = r * (p == 0 ? 1.25f + 0.55f * rnd(i + (int) (t * 1.3f), 41) : 0.85f + 0.3f * rnd(i + (int) (t * 1.3f), 43)), c = cos(a), s = sin(a), ux = SEE[3] * c + SEE[6] * s, uy = SEE[7] * s, uz = SEE[5] * c + SEE[8] * s; int col = alpha(p == 0 ? FIRE : 0xFFFFC44A, k * 0.95f); m.point(x + ux * r * 0.2f, y + uy * r * 0.2f, z + uz * r * 0.2f, r * 0.30f, col); m.point(x + ux * l * 0.7f, y + uy * l * 0.7f, z + uz * l * 0.7f, r * 0.15f, col); m.point(x + ux * l, y + uy * l, z + uz * l, 0, alpha(col, 0.2f)); m.ribbon(SOFT, true, 0, 0.5f); }
        m.sprite(SOFT, true, x, y, z, r * 1.9f, 0, alpha(FIRE, 0.75f * k)); m.sprite(SOFT, true, x, y, z, r * 1.1f, 0, alpha(HOT, k)); m.light(x, y, z, r * 3, FIRE, 0.8f * k);
    }

    // ------------------------------------------------------------------ The Raging Black Bull
    private static float pulse(float t, float at, float up, float down) { float e = t - at; return e < -up || e > down ? 0 : e < 0 ? smooth(1 + e / up) : 1 - smooth(e / down); }
    private static void puff2(MagicMesh m, float x, float y, float z, float half, int i, float left) { m.sprite(SMOKE, false, x, y, z, half, i * 1.7f, alpha(blend(0xFF6E6A68, 0xFFB8B2AC, rnd(i, 9)), left)); }

    // ------------------------------------------------------------------ Mana Corkscrew
    private static float lane(float x, float len) { return 0.12f + 2.5f * (1 - smooth((x - 1.2f) / (len - 1.2f))); }
    private static void screw(MagicMesh m, float t, float dur, float len) {
        float L = Math.max(3, len), there = L / 1.7f, out = clamp(t / there), back = smooth((t - there - 2) / 4), spin = (t < 4 ? 0.12f * t * t : 1.9f + 1.55f * (t - 4)), size = 0.082f, k = smooth(t / 2.5f) * (1 - smooth((t - there - 4.5f) / 3.5f));
        float tipX = mix(1.6f, L + 0.8f, out) - 1.5f * back, x = tipX - 57 * size * 0.90f, side = lane(tipX, L), y = mix(0.75f, -0.45f, clamp(tipX / (L * 0.7f)));
        if (k <= 0) return; HouseFigure.rest(); float apart = 1 - smooth((t - 1) / 3); HouseFigure.OZ[0] = -30 * apart; HouseFigure.OY[1] = 24 * apart; HouseFigure.OX[2] = 26 * apart; HouseFigure.SZ[0] = HALF * apart; HouseFigure.SZ[2] = -HALF * apart;
        float burst = smooth((t - there - 3) / 4); for (int j = 0; j < 3; j++) { HouseFigure.bend(j, 0, 0, spin * (j == 0 ? 0.45f : j == 1 ? -0.75f : 1)); if (burst > 0) { HouseFigure.K[j] = 1 - burst; } }
        final float slant = 0.48f; DRILL.draw(m, x, y, side + 57 * size * 0.43f, size, HALF + 0.45f, 0, 0, G, WHITE); // it comes in from the right, so the foe stays in sight
        // the wind it bores: slim bands wound round it, tight at the point, wide behind; light in the grooves
        int n = m.some(11, 6); for (int i = 0; i < n; i++) for (int p = 0; p < (i % 3 == 0 ? 2 : 1); p++) { float a0 = TAU * i / n + spin * 1.15f; boolean lit = i % 3 == 0; int c = lit ? p == 0 ? FIRE : HOT : WIND; for (int q = 0; q <= 12; q++) { float f = q / 12f, a = a0 - 5.2f * f, B = 0.6f - 5.2f * f * (0.35f + 0.65f * out), R = (0.15f + 1.35f * (float) Math.pow(f, 0.7)) * (1 + 0.10f * sin(i * 2.1f)), w = sin(PI * f) * (lit ? p == 0 ? 0.13f : 0.045f : 0.055f); m.point(tipX + B, y + sin(a) * R, side - B * slant + cos(a) * R, w, alpha(c, k * (lit ? 1 : 0.9f) * (1 - 0.6f * f))); } m.ribbon(SOFT, lit, 0, 0.5f); }
        for (int i = 0; i < 3; i++) { float R = 0.55f + 0.42f * i, a0 = spin * (1.3f - 0.2f * i) + i * 2; for (int q = 0; q <= 9; q++) { float a = a0 + 4.4f * q / 9; m.point(tipX + 0.35f - 0.35f * i, y + sin(a) * R, side + cos(a) * R, 0.05f * sin(PI * q / 9f), alpha(WHITE, 0.85f * k * smooth((t - 3) / 2))); } m.ribbon(SOFT, false, 0, 0.5f); }
        m.sprite(SOFT, true, tipX + 0.3f, y, side, 0.9f, 0, alpha(FIRE, 0.7f * k * smooth((t - 3) / 2))); m.light(tipX, y, side, 3, GOLD, 0.6f * k);
        // the furrow it drags
        float far = Math.min(tipX, L + 1); if (t > 1) { int s = m.some(11, 7); float a = 1 - smooth((t - dur + 5) / 5); for (int i = 0; i <= s; i++) { float f = i / (float) s, X = mix(1.8f, far, f), Z = lane(X, L), w = (0.35f + 0.45f * rnd(i, 61) * f + 0.5f * f) * a * (i == 0 || i == s ? 0.2f : 1), v = (386 + 56 * f) / 512; m.node(X, G + 0.02f, Z - w * 1.5f, 4 / 512f, v, WHITE); m.node(X, G + 0.02f + 0.30f * w * (0.6f + rnd(i, 62)), Z - w, 14 / 512f, v, WHITE); m.node(X, G + 0.03f, Z - w * 0.3f, 26 / 512f, v, 0xFF5A4838); m.node(X, G + 0.03f, Z + w * 0.3f, 38 / 512f, v, 0xFF5A4838); m.node(X, G + 0.02f + 0.30f * w * (0.6f + rnd(i, 63)), Z + w, 50 / 512f, v, WHITE); m.node(X, G + 0.02f, Z + w * 1.5f, 60 / 512f, v, WHITE); } m.net(KIT, false, 6);
            for (int i = 0; i < 16; i++) { float X = 2 + (L - 1) * i / 16f, e = t - X / 1.7f; if (e > 0 && e < 14) puff(m, X - 0.05f * e, G + 0.3f + 0.05f * e, lane(X, L) + (i % 2 == 0 ? 0.5f : -0.4f) * (1 + 0.1f * e), 0.4f + 0.05f * e, i, 0.8f * (1 - e / 14)); } }
        float e = t - there; if (e > 0) { crater(m, L, 0.35f, 1.5f, ease(e / 3) * (1 - smooth((t - dur + 5) / 5)), 7); roll(m, L, 0.3f, 3.6f, e, 14, 16, 0.9f, 33); bits(m, L, G + 0.6f, 0.2f, 0.7f, 0, e, 14, 8, 3.4f, 1.8f, 0.035f, 17); if (e < 5) { m.wave(L + 0.5f, y, side, 1, 0, 0, 0.6f + 2.6f * ease(e / 5), e / 5, alpha(HOT, 1 - e / 5)); sun(m, L + 0.4f, y, side, 0.9f, t, 1 - e / 5); } }
        bits(m, x + 2, y, side, 0, 0, t - there - 3.5f, dur - there - 3.5f, 9, 2.6f, 0.8f, 0.05f, 23);
        // at the edge of the view: beams of the house slide in from the right
        for (int i = 0; i < 4; i++) { float q = clamp((t - i * 0.6f) / 5); if (q > 0 && q < 1) BITS.piece(m, i % 2 == 0 ? 2 : 0, mix(-0.4f, 2.2f, q), 0.6f - 0.4f * i * 0.5f, 1.9f - 0.6f * q, 0.045f, 0.4f * i, HALF * q, HALF * q, G); }
    }

    // ------------------------------------------------------------------ Mana Rocket Punch
    private static void rocket(MagicMesh m, float t, float dur, float len) {
        float L = Math.max(3, len), hitAt = L / 2.2f, go = clamp(t / hitAt), f = go, e = t - hitAt, ret = smooth((e - 3) / 9), size = 0.105f, S = size * (0.35f + 0.65f * smooth(t / 4));
        float x = mix(1.1f, L - 0.4f, f), y = mix(1.25f, G + 1.35f, f * f), z = 1.75f * (1 - f) + 0.05f, tip = mix(-0.02f, 0.30f, f), roll = 0;
        if (ret > 0) { x = mix(L - 0.4f, 0.4f, ret); y = G + 1.35f + 3.0f * sin(PI * 0.8f * ret); z = 1.9f * ret; tip = 0.30f - 0.7f * ret; roll = TAU * ret; S = size * (1 - 0.75f * smooth((ret - 0.55f) / 0.45f)); }
        float vis = 1 - smooth((e - 10.5f) / 1.5f); if (vis > 0) { HouseFigure.rest(); FIST.draw(m, x, y, z, S * vis, HALF, tip, roll, G - 0.02f, WHITE); }
        // the house comes together into a fist beside the caster
        if (t < 6) for (int i = 0; i < 9; i++) { float q = clamp((t - i * 0.35f) / 3); if (q >= 1) continue; float a = i * 2.4f; BITS.piece(m, (i * 3) % 8, x + cos(a) * 1.6f * (1 - q), y + sin(a) * 1.5f * (1 - q), z + (0.5f + rnd(i, 4)) * (1 - q), 0.06f * (0.3f + 0.7f * q), HALF * (1 - q), HALF * (1 - q) * 2, 0, G); }
        for (int i = -1; i <= 1; i++) { float k = pulse(t, 4, 2, 3); seam(m, x - 1.3f, y + 0.75f * i, z - 1.35f, x + 1.2f, y + 0.75f * i, z - 1.35f, 0.05f, k); }
        float fire = smooth((t - 1) / 1.5f) * (1 - smooth(e / 3)); if (ret > 0) fire = 0; float bx = x - 2.1f * S / size, by = y + 0.35f * f;
        if (fire > 0) { sun(m, bx, by, z, 1.55f, t, fire); for (int p = 0; p < 2; p++) { float w = p == 0 ? 0.95f : 0.42f, l = 1.5f + 5.5f * go; int c = p == 0 ? FIRE : HOT; m.point(bx + 0.3f, by, z, w, alpha(c, fire)); m.point(bx - l * 0.4f, by + 0.3f * go, z + 0.05f, w * 0.7f, alpha(c, 0.8f * fire)); m.point(bx - l, by + 0.9f * go, z + 0.15f, 0, alpha(c, 0)); m.ribbon(SOFT, true, 0, 0.5f); } }
        // its trail: grey billows with embers, thrown out by the start on both sides of the caster
        for (int i = 0; i < 20; i++) { float g = (i + 0.5f) / 20, X = mix(0.0f, L - 3, g), fx = clamp((X + 2) / L), at = 1 + hitAt * fx, a = t - at; if (a < 0 || a > 17) continue; float q = a / 17, Y = mix(1.25f, G + 1.35f, fx * fx) + 0.4f * fx; puff2(m, X - 0.05f * a, Y + 0.7f * q + 0.35f * (rnd(i, 5) - 0.5f), 1.75f * (1 - fx) + 0.6f * (rnd(i, 6) - 0.5f) * (1 + q), 0.45f + 0.75f * ease(q), i, 0.8f * (1 - q)); if (i % 2 == 0) m.sprite(SPARK, true, X, Y - 0.05f * a + 0.4f * rnd(i, 8), 1.75f * (1 - fx) + 0.9f * (rnd(i, 7) - 0.5f), 0.10f * (1 - q), i, alpha(GOLD, 1 - q)); }
        for (int s = -1; s <= 1; s += 2) for (int i = 0; i < 4; i++) { float a = t - 1, q = a / 12; if (a > 0 && q < 1) puff(m, 0.6f + 0.6f * i - 0.8f * q, G + 0.25f + 0.4f * q, s * (1.1f + 0.35f * i + 1.2f * ease(q)), 0.4f + 0.4f * q, i, 0.75f * (1 - q)); }
    }

    // ------------------------------------------------------------------ The Mini Bull
    private static void mini(MagicMesh m, float t, float dur, float len) {
        float L = Math.max(8, len), size = 0.082f, go = clamp((t - 7) / 11f), f = smooth(go) * 0.35f + go * go * 0.65f, up = smooth((t - 17) / 9), away = Math.max(0, t - 18);
        float x = mix(2.2f, L, f) + 1.05f * away, y = mix(0.75f + 0.12f * sin(t * 0.6f), G + 1.05f, smooth(go * 1.6f)) + 0.022f * away * away, z = 2.7f * (1 - smooth(go * 1.5f)), tip = 0.10f * sin(PI * go) - 0.75f * up, bank = -0.35f * sin(PI * clamp(go * 1.3f)) + 0.5f * sin(away * 0.25f) * up, S = size * smooth((t - 0.5f) / 5) * (1 - smooth((t - dur + 5) / 4.5f));
        if (S <= 0.001f) return; HouseFigure.rest(); float apart = 1 - smooth((t - 2) / 4), flap = 0.10f * sin(t * 1.1f); HouseFigure.OX[1] = 26 * apart; HouseFigure.OX[2] = -26 * apart; HouseFigure.SZ[1] = HALF * apart; HouseFigure.SZ[2] = -HALF * apart; HouseFigure.bend(1, 0, 0, 0.10f + flap - 0.35f * sin(PI * go)); HouseFigure.bend(2, 0, 0, -0.10f - flap + 0.35f * sin(PI * go));
        SMALL.draw(m, x, y, z, S, HALF, tip, bank, G, WHITE);
        if (t < 6) for (int i = 0; i < 8; i++) { float q = clamp((t - i * 0.4f) / 3); if (q >= 1) continue; float a = i * 2.4f; BITS.piece(m, (i * 3) % 8, x + cos(a) * 1.5f * (1 - q), y + sin(a) * 1.3f * (1 - q), z + 0.8f * (1 - q), 0.05f, HALF * (1 - q), HALF * (1 - q), 0, G); }
        float fire = smooth((t - 5.5f) / 2) * clamp(S / size), c = cos(tip), s = -sin(tip);
        for (int q = -1; q <= 1; q += 2) { float bx = x - 1.85f * c, by = y - 1.85f * s - 0.12f, bz = z - q * 0.5f; m.sprite(SOFT, true, bx, by, bz, 0.75f, 0, alpha(FIRE, fire)); float l = 0.7f + 3.4f * go; for (int p = 0; p < 2; p++) { float w = p == 0 ? 0.34f : 0.15f; int k = p == 0 ? FIRE : HOT; m.point(bx, by, bz, w, alpha(k, fire)); m.point(bx - c * l * 0.4f, by - s * l * 0.4f, bz, w * 0.75f, alpha(k, 0.9f * fire)); m.point(bx - c * l, by - s * l, bz, 0, alpha(k, 0)); m.ribbon(SOFT, true, 0, 0.5f); } }
        for (int q = -1; q <= 1; q += 2) m.sprite(SOFT, true, x + 1.62f * c, y + 1.62f * s + 0.04f, z + q * 0.32f, 0.30f, 0, alpha(0xFFE8FF3A, 0.75f * fire));
        // wind off the horns and wings, dust under the belly
        for (int i = 0; i < 6; i++) { float q = i - 2.5f, k = 0.8f * smooth(go * 4) * (1 - smooth((t - dur + 8) / 6)), Y = y + (i % 2 == 0 ? 0.9f : -0.15f); m.point(x + 1.2f, Y, z + q * 0.85f, 0, alpha(WIND, 0)); m.point(x - 0.8f, Y - 0.8f * s, z + q * 0.95f, 0.045f, alpha(WIND, k)); m.point(x - 3.6f, Y - 3.6f * s, z + q * 1.05f, 0, alpha(WIND, 0)); m.ribbon(SOFT, false, 0, 0.5f); }
        for (int i = 0; i < 22; i++) { float g = (i + 0.5f) / 22, X = 1.5f + (L - 0.5f) * g, a = t - 7 - 11 * (float) Math.pow(g, 0.6); if (a < 0 || a > 14) continue; float q = a / 14, w = (i % 2 == 0 ? 1 : -1) * (0.7f + 1.5f * ease(q)); puff(m, X, G + 0.3f + 0.5f * q, w + 1.9f * (1 - smooth(g * 2)), 0.40f + 0.55f * q, i, 0.85f * (1 - q)); }
        // where it runs the foes over
        for (int i = 0; i < 2; i++) { float X = L * (i == 0 ? 0.55f : 0.86f), at = i == 0 ? 14.6f : 17.2f, a = t - at; if (a > 0) { float left = 1 - smooth((t - dur + 6) / 5); crater(m, X, 0, 1.1f, ease(a / 2.5f) * left, 13 + i); roll(m, X, 0, 3, a, 15, 12, 0.9f, 15 + 9 * i); bits(m, X, G + 0.4f, 0, 0.8f, 0, a, dur - at - 1, 5, 3, 1.9f, 0.03f, 51 + i); if (a < 5) { sun(m, X + 0.3f, G + 0.9f, 0, 0.8f, t, 1 - a / 5); m.wave(X, G + 0.2f, 0, 0, 1, 0, 0.6f + 3 * ease(a / 5), a / 5, alpha(HOT, 1 - a / 5)); } } }
    }
}
