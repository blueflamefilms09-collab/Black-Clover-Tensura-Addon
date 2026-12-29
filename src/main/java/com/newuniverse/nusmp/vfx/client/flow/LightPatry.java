package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.LightSpells.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Patry's own pages of Light Magic. He judges: he stands still and light comes down, out or round, hard and geometric. */
final class LightPatry extends MagicArt {
    private static final String[] PAGES = {"judgment", "divine_punishment", "arrows_of_judgment", "bright_judgment_whip", "healing_ray", "heaven_splitting_flash", "quintet_sword_of_judgment"};
    private static final PaintFigure SHARD = new PaintFigure("light_shard", KIT), NEEDLE = new PaintFigure("light_needle", KIT);
    private static final float[] LENS = {0, 0.86f, 0.93f, 1, 1.06f}, RIFT = {-1.55f, -1, -0.90f, 0.90f, 1, 1.55f};
    private static final int[] LENS_C = {WHITE, WHITE, LEMON, GOLD, GLOW & 0xFFFFFF}, RIFT_C = {GLOW & 0xFFFFFF, GOLD, WHITE, WHITE, GOLD, GLOW & 0xFFFFFF};
    @Override String[] pages() { return PAGES; }

    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        G = -1.47f;
        switch (spell) { case 0 -> judgment(m, t, dur, len, p / 1.5f); case 3 -> whips(m, t, dur, len, p / 1.5f); case 5 -> heaven(m, t, dur, len, p / 1.5f); case 6 -> quintet(m, t, dur, len, p / 1.5f); default -> { return false; } }
        return true;
    }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        G = 0.03f; if (spell == 1) punishment(m, t, dur, r); else if (spell == 2) arrows(m, t, dur, r); else return false; return true;
    }
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) { if (spell != 4) return false; G = -0.97f; heal(m, t, dur); return true; }

    /** Flakes, dust and light where something struck; the pieces fall and lie. */
    static void splash(MagicMesh m, float x, float y, float z, float r, float e, float dur, int n, int salt, int a, int b) {
        float k = clamp(e / dur), out = ease(k * 1.9f), left = 1 - smooth((k - 0.45f) / 0.55f); if (e <= 0 || k >= 1) return;
        for (int i = 0, c = m.some(n, n / 3); i < c; i++) { float g = TAU * rnd(i, salt), far = r * (0.2f + 0.9f * rnd(i, salt + 1)) * out; chip(m, x + 0.8f * cos(g) * far, Math.max(G + 0.05f, y + r * (0.2f + 0.8f * rnd(i, salt + 2)) * out - 1.6f * r * k * k), z + sin(g) * far, r * (0.02f + 0.045f * rnd(i, salt + 3)) * (1 - 0.5f * k), i + e * (rnd(i, salt + 4) - 0.4f), i, alpha(blend(HOT, i % 3 == 0 ? b : a, k * 1.6f), left), alpha(EMBER, left)); }
        for (int i = 0, c = m.some(n / 2, n / 5); i < c; i++) { float g = TAU * rnd(i, salt + 5), far = r * (0.2f + 0.8f * rnd(i, salt + 6)) * out; dust(m, x + cos(g) * far, G + 0.2f + 0.35f * r * out * rnd(i, salt + 7), z + sin(g) * far, r * (0.12f + 0.24f * out) * (0.6f + 0.6f * rnd(i, salt + 8)), i, 0.35f * left); }
        m.light(x, y, z, 1.4f * r * (1 - clamp(e / 4)), GOLD, 1 - clamp(e / 4));
    }

    // ------------------------------------------------------------------ Light Sword of Judgment: flat shards of geometry are drawn up out of the ground beside him and thrown one after another; every one ends in a cross
    private static final int SHARDS = 6;
    /** When the first shard strikes. The dark book lets one go every second tick at 1.7 blocks a tick, and its bolts live 16 ticks. */
    static float first(float len) { return dark ? clamp(len / 24) * 14 : 7.1f; }
    static void judgment(MagicMesh m, float t, float dur, float len, float p) {
        float size = 0.060f, tip = 35 * size;
        for (int k = 0; k < SHARDS; k++) {
            int i = dark ? 2 - k / 2 : k / 2; float s = k % 2 == 0 ? 1 : -1, born = 0.4f + (dark ? 1.7f : 0.7f) * k, go = first(len) - 1.6f + (dark ? 2 : 1.7f) * k, up = ease((t - born) / 3.2f), turn = smooth((t - go + 2.2f) / 2), k0 = clamp((t - go) / 1.6f), land = t - go - 1.6f;
            if (t < born) continue;
            hx = 0.4f + 2.7f * i; hz = s * (1.4f + 1.05f * i); hy = -0.35f + 0.25f * i; float gy = hy; hy = mix(G - 1.6f, hy, up); ex = len; ey = 0.35f * (rnd(k, 1) - 0.5f); ez = 0.5f * (rnd(k, 2) - 0.5f); aim();
            float lean = 0.18f * s, X = dx, Y = dy, Z = dz, w; X = mix(0.12f, X, turn); Y = mix(1, Y, turn); Z = mix(lean, Z, turn); w = (float) Math.sqrt(X * X + Y * Y + Z * Z); X /= w; Y /= w; Z /= w;
            float run = (way - tip) * k0 - 0.7f * smooth((t - go + 1.5f) / 1.4f) * (1 - k0), x = hx + dx * run, y = hy + dy * run, z = hz + dz * run;
            float low = turn > 0 ? -99 : G - y;                                       // it comes out of the ground as out of water
            float kx = 0, ky = 0, kz = 0; if (dark && k0 > 0 && k0 < 1) { float at = 0.55f, up1 = 0.8f + 0.5f * i, out = k0 < at ? k0 / at : (1 - k0) / (1 - at), sl = (k0 < at ? 1 / at : -1 / (1 - at)) / way; ky = up1 * out; kz = 2.4f * s * out; y += ky; z += kz; Y += up1 * sl; Z += 2.4f * s * sl; w = (float) Math.sqrt(X * X + Y * Y + Z * Z); X /= w; Y /= w; Z /= w; }
            if (land < 0) { sword(m, dark ? BLACK : SHARD, x, y, z, X, Y, Z, size, turn * (1.2f + 6 * k0) * s, low, 99, 0.15f); burn(m, x, Math.max(y, G), z, X, Y, Z, tip, 0.62f, t, k, LEMON, GOLD, up); m.halo(x + X * 0.8f, y + Y * 0.8f, z + Z * 0.8f, 0.4f, 1.3f * up, alpha(AMBER, 0.55f)); }
            float slit = 1 - smooth((t - born - 5) / 4);                              // the slit it left
            for (int o = 1; o < 3; o++) { for (int q = 0; q <= 8; q++) { float f = q / 4f - 1, b = (o == 1 ? 0.16f : 0.12f) * slit * (1 - f * f) * (0.6f + 0.8f * rnd(q + k * 9, 3)); for (int c = -1; c <= 1; c += 2) m.node(hx + f * 0.8f, G + 0.01f * (o + 1), hz + c * b * 0.7f + 0.12f * (rnd(q + k * 9, 8) - 0.5f), .5f, .5f, o == 0 ? GLOW : o == 1 ? GOLD : HOT); } m.net(SOFT, false, 2); }
            if (up < 1) for (int q = 0; q < 4; q++) { float f = rnd(k * 4 + q, 4); chip(m, hx + 1.4f * (f - 0.5f), G + 1.6f * up * rnd(k * 4 + q, 5), hz + 0.5f * (rnd(k * 4 + q, 6) - 0.5f), 0.08f, t * 0.5f + q, q, WHITE, GOLD); }
            if (k0 > 0 && dark) { float g = Math.min(1, k0 / 0.55f), bx = hx + dx * way * 0.55f * g, by = hy + dy * way * 0.55f * g + (0.8f + 0.5f * i) * g, bz = hz + dz * way * 0.55f * g + 2.4f * s * g, l = 1 - smooth((land - 1) / 4); if (l > 0) { stroke(m, hx, hy, hz, bx, by, bz, smooth(land / 4) * 0.9f, l, k); if (g >= 1) stroke(m, bx, by, bz, land > 0 ? ex : x, land > 0 ? ey : y, land > 0 ? ez : z, 0, l, k); } }
            else if (k0 > 0) trail(m, k, land, x + X * tip * 0.3f, y + Y * tip * 0.3f, z + Z * tip * 0.3f, 1.5f, GLOW, GOLD);
            if (land > 0) { boolean end = k == SHARDS - 1; float a = end ? 0.72f : 0.35f + 0.55f * k + 0.4f * rnd(k, 7), e = land / (end ? 6.5f : 4.5f), far = (end ? 4.2f : 2.1f + 0.25f * k) * p; rough(m, ex - 0.3f, ey, ez, a, far, 0.34f * p * (end ? 1.5f : 1), e, end ? 5 : 3, GLOW, GOLD, WHITE, 20 + k * 9); rough(m, ex - 0.4f, ey, ez, a + 1.25f, far * 0.6f, 0.26f * p * (end ? 1.5f : 1), (land - 0.4f) / (end ? 6 : 4), end ? 4 : 2, GLOW, GOLD, WHITE, 24 + k * 9); }
        }
        float e = t - first(len); if (e > 0) { boom(m, len - 0.2f, 0, 0, 2.6f * p, e - (dark ? 10 : 8.5f), 780); float left = 1 - smooth((t - dur + 4) / 4); splash(m, len, 0, 0, 2.6f * p, e, dur - first(len), 34, 80, GOLD, LEMON); for (int i = 0; i < 3; i++) { float a = 0.5f + 1.1f * i, c = cos(a) * (2.4f - 0.4f * i) * p, s = sin(a) * (2.4f - 0.4f * i) * p; scar(m, len - c, -s, len + c, s, 0.20f, e - 3.2f * i, left, 5, GOLD, 90 + i * 20); } }
        wind(m, t + 11, len, MUD);
    }

    // ------------------------------------------------------------------ Light Shaft of Divine Punishment: the day goes out in a circle, the clouds are pushed open, and a tower of light stands on him three times
    /** The dark book charges for 24 ticks, strikes once and lets it tremble again after 12. */
    private static float come() { return dark ? 24 : 14; }
    private static float gap() { return dark ? 12 : 6; }
    static void punishment(MagicMesh m, float t, float dur, float r) {
        float COME = come(), gap = gap(), gather = clamp(t / COME), end = dark ? 46 : 34, pulse = 0; int blows = dark ? 2 : 3;
        for (int i = 0; i < blows; i++) { float e = t - COME - gap * i; if (e >= 0 && e < 6.5f) pulse = Math.max(pulse, (0.62f + 0.38f * (float) Math.exp(-e * 0.55f)) * (0.86f + 0.14f * i)); }
        float open = t < COME ? 0 : ease((t - COME) / 0.9f) * Math.max(pulse, 0.42f), rise = smooth((t - end + 1) / 6), wide = open * (1 - 0.55f * smooth((t - end + 4) / 7));
        // the shadow that marks him, drawn together
        float dark = smooth(t / 4) * (1 - smooth((t - COME + 0.5f) / 2)), R = r * (1.9f - 0.9f * smooth(gather));
        if (dark > 0) for (int o = 0; o < 2; o++) { for (int i = 0; i <= 36; i++) { float a = TAU * i / 36, q = R * (0.92f + 0.10f * rnd(i % 36, 101)), w = o == 0 ? 0.13f : 0.09f; int c = alpha(o == 0 ? GOLD : WHITE, dark * (i % 7 < 5 ? 1 : 0)); m.node(cos(a) * (q - w), G + 0.02f + 0.01f * o, sin(a) * (q - w), .5f, .5f, c); m.node(cos(a) * (q + w), G + 0.02f + 0.01f * o, sin(a) * (q + w), .5f, .5f, c); } m.net(SOFT, false, 2); }
        // first single threads come down and feel for him
        if (t < COME + 1) for (int i = 0; i < 9; i++) { float on = span(t, 2 + 1.1f * i, 3 + 1.1f * i, COME - 1, COME), a = TAU * rnd(i, 104), q = R * 0.8f * rnd(i, 105); if (on > 0) { line(m, true, cos(a) * q * 1.5f, 24, sin(a) * q * 1.5f, cos(a) * q, G, sin(a) * q, 0, 0.05f + 0.05f * on, alpha(GOLD, 0.3f), alpha(HOT, on), 3); m.sprite(SOFT, true, cos(a) * q, G + 0.15f, sin(a) * q, 0.45f * on, 0, alpha(GOLD, 0.8f)); } }
        if (t < COME) for (int i = 0, n = m.some(26, 12); i < n; i++) { float q = frac(t * 0.07f + rnd(i, 106)), a = TAU * rnd(i, 107), d = r * (2.2f - 1.7f * q * q); dust(m, cos(a) * d, G + 0.2f + 1.1f * q * q, sin(a) * d, 0.25f + 0.3f * q, i, 0.6f * smooth(q * 4) * (1 - q)); }
        // the clouds, pushed open where it comes through
        float cloud = smooth((t - 1) / 7) * (1 - smooth((t - end - 1) / 5)); if (cloud > 0) for (int i = 0, n = m.some(34, 16); i < n; i++) { float a = TAU * (i + rnd(i, 108)) / n, d = r * (0.5f + 1.9f * rnd(i, 109)) * (1 + 1.1f * open) + 0.8f * open; m.sprite(SMOKE, false, cos(a) * d, 9.5f + 1.6f * rnd(i, 110), sin(a) * d, 1.3f + 1.5f * rnd(i, 111), i + t * 0.02f, alpha(blend(0xFFB9B6BE, 0xFFFFFAF0, rnd(i, 112)), 0.8f * cloud)); }
        if (wide > 0.01f && rise < 1) tower(m, t, r * 0.62f * wide, mix(G, 21, rise * rise), 22);
        if (t < COME) return;
        for (int i = 0; i < blows; i++) {                                              // every stroke of it drives a crown of splinters out of the ground
            float e = t - COME - gap * i; if (e <= 0) continue; if (e < 6 || i == blows - 1) boom(m, 0, G + 0.6f, 0, r * (0.75f + 0.12f * i), e, 770 + i * 7); float k = clamp(e / 5.5f), up = ease(k * 1.8f), shut = 1 - smooth((k - 0.25f) / 0.75f);
            if (k < 1) for (int o = 1; o < 3; o++) for (int q = 0, n = 15; q < n; q++) { float a = TAU * (q + 0.9f * rnd(q, 120 + i)) / n, h = r * (0.35f + 1.0f * rnd(q, 121 + i) * rnd(q, 122 + i)) * up * (0.8f + 0.15f * i), in = r * 0.45f, d = in + h * 0.8f, w = (0.10f + 0.20f * rnd(q, 123 + i)) * shut * (o == 0 ? 1.5f : o == 1 ? 0.75f : 0.52f) * r * 0.45f, C = cos(a), S = sin(a), b = h * smooth(k * 1.4f) * 0.8f; m.node(C * (in + b * 0.6f) - S * w, G + b * 0.7f, S * (in + b * 0.6f) + C * w, .5f, .5f, o == 0 ? GLOW : o == 1 ? GOLD : WHITE); m.node(C * (in + b * 0.6f) + S * w, G + b * 0.7f, S * (in + b * 0.6f) - C * w, .5f, .5f, o == 0 ? GLOW : o == 1 ? GOLD : WHITE); m.node(C * d, G + h, S * d, .5f, .5f, o == 0 ? GLOW : o == 1 ? LEMON : WHITE); m.node(C * d, G + h, S * d, .5f, .5f, o == 0 ? GLOW : o == 1 ? LEMON : WHITE); m.net(SOFT, false, 2); }
            splash(m, 0, G + 0.2f, 0, r * 1.15f, e, 13, 22, 130 + 12 * i, GOLD, LEMON);
        }
        float e = t - COME, left = 1 - smooth((t - dur + 4) / 4); cracks(m, 0, 0, r * 1.5f, ease(e / 12), clamp((t - end) / 9), 11, LEMON, EMBER, 171);
        for (int i = 0; i < 5; i++) { float a = 1.25f * i + 0.5f * rnd(i, 172), c = cos(a), s = sin(a); scar(m, c * r * 0.35f, s * r * 0.35f, c * r * (1.2f + 0.6f * rnd(i, 173)), s * r * (1.2f + 0.6f * rnd(i, 173)), 0.26f, e - 3 * i, left, 4, GOLD, 180 + i * 17); }
        for (int i = 0, n = m.some(16, 7); i < n; i++) { float q = clamp((e - 7 * rnd(i, 270)) / (20 + 4 * rnd(i, 271))), a = TAU * rnd(i, 272), d = r * (0.3f + 0.8f * rnd(i, 273)), y = q < 0.75f ? 4 * ease(q / 0.75f) * (0.3f + rnd(i, 274)) : 4 * (0.3f + rnd(i, 274)) * (1 - (float) Math.pow((q - 0.75f) * 4, 2)); if (q <= 0) continue; PaintFigure.rest(); PaintFigure.bend(i % 3, e * 0.1f * rnd(i, 275), i, e * 0.12f); LightSpells.clod(m, i % 3, cos(a) * d, Math.max(G + 0.1f, y), sin(a) * d, 0.055f * left); }   // what it pulls up hangs in it and drops when it goes out
    }
    /** A standing pillar of light: one clean white shaft with a gold rim, fine rays that run down inside it, a soft shine round it, wider where it stands. */
    private static void tower(MagicMesh m, float t, float w, float from, float to) {
        for (int q = 0; q <= 9; q++) { float f = q / 9f, y = mix(from, to, f * f); PX[q] = 0; PY[q] = y; PZ[q] = 0; PW[q] = w * (1 + 0.30f * (float) Math.exp(-(y - G) * 1.8f)) * (1 + 0.015f * sin(t * 2.3f + q)) * (from > G + 0.1f ? smooth((y - from) / 6 + 0.05f) : 1); }
        beam(m, 10, t, 7, 1);
        m.facing(0, 2, 0, SEE); for (int i = 0; i < 12; i++) { float q = frac(t * 0.16f + rnd(i, 160)), s = i % 2 == 0 ? 1 : -1, off = s * w * (1.08f + 0.5f * rnd(i, 161)), y = mix(15, from, q); m.streak(SOFT, true, SEE[3] * off, y, SEE[5] * off, 0, -2.6f, 0, 0.035f + 0.04f * rnd(i, 164), alpha(LEMON, 0), alpha(HOT, sin(PI * q))); }
        float glow = clamp(w * 1.5f - 0.3f) * (1 - clamp(from / 5)); m.halo(0, G + 0.6f, 0, 1, 2.2f * w + 0.5f, alpha(AMBER, 0.22f * glow));
    }

    // ------------------------------------------------------------------ Arrows of Judgment: the sky tears, points look out of the tear, and then they come
    static final int RAIN = 20;
    /** When arrow k lets go. The dark book's bolts fly 1.8 blocks a tick: the arrows meant for a foe 16 blocks off are there at tick 9. */
    static float fall(int k) { return !dark ? 10 + 12f * (k + rnd(k, 212)) / RAIN : k % 5 == 0 ? 6.4f + 0.12f * k : 7 + 12f * (k + rnd(k, 212)) / RAIN; }
    static void arrows(MagicMesh m, float t, float dur, float r) {
        float size = 0.074f, tip = 47 * size, on = ease(t / 6) * (1 - smooth((t - 25) / 5)), high = 6.6f;
        // the opening: the sky stands wide open in one long clean lens of light, gold at its rim, and thin rays fall out of it
        if (on > 0.01f) {
            final float[] ring = LENS; final int[] c = LENS_C;
            for (int i = 0; i <= 30; i++) for (int k = 0; k < 5; k++) { float a = TAU * i / 30, w = 1 + 0.05f * sin(a * 3 + 1) + 0.03f * sin(a * 7 + t * 0.2f), b = 1.35f * on * on * sin(a) * ring[k] * w, z = cos(a) * r * 1.35f * on * (k == 4 ? 1.02f : ring[k]) * w; m.node(-2 + 0.62f * b, high - 0.68f * b + 0.55f * z / r, z, .5f, .5f, k == 3 ? c[k] : c[k]); }
            m.net(SOFT, false, 5);
            for (int i = 0, n = m.some(16, 8); i < n; i++) { float f = 2 * rnd(i, 205) - 1, z = f * r * 1.1f, y = high + 0.55f * f, l = (2.5f + 4 * rnd(i, 206)) * on; m.streak(SOFT, true, -2, y, z, 0.35f * l, -l, 0, 0.10f + 0.16f * rnd(i, 207), alpha(HOT, 0.55f * on), alpha(LEMON, 0)); }
        }
        for (int i = 0, n = m.some(22, 10); i < n && on > 0; i++) { float s = i % 2 == 0 ? 1 : -1, f = 2 * rnd(i, 205) - 1; m.sprite(SMOKE, false, -1 + s * (1.9f + 1.4f * rnd(i, 206)) * on, high - s * (1.8f + 1.3f * rnd(i, 206)) * on * 0.9f + 1.0f * f + 0.6f, f * r * 1.45f, 1.1f + 1.1f * rnd(i, 208), i + t * 0.02f, alpha(blend(0xFFB9B6BE, 0xFFFFFAF0, rnd(i, 209)), 0.38f * on)); }
        m.halo(-2, high, 0, 2, 5 * on, alpha(AMBER, 0.35f * on));
        for (int k = 0; k < RAIN; k++) {
            float f = 2 * (k * 7 % RAIN + rnd(k, 211)) / RAIN - 1, go = fall(k), a = TAU * rnd(k, 213), d = k % 5 == 0 ? 0.25f * r * rnd(k, 214) : r * (0.25f + 0.75f * (float) Math.sqrt(rnd(k, 214))), k0 = clamp((t - go) / 2.3f), land = t - go - 2.3f, peep = dark ? smooth((t - 1 - 3 * rnd(k, 215)) / 3) : smooth((t - 3 - 5 * rnd(k, 215)) / 4);
            if (peep <= 0) continue;
            hx = 1.1f * (rnd(k, 216) - 0.5f) + 0.8f * f - 2; hy = high + 0.9f * f + tip * (1 - 0.8f * peep); hz = f * r * 1.15f; ex = cos(a) * d; ey = G; ez = sin(a) * d; hx = mix(hx, ex - 1.5f, 0.35f); aim();
            float run = (way - tip + 1.15f) * k0 * (0.5f + 0.5f * k0), x = hx + dx * run, y = hy + dy * run, z = hz + dz * run, burnt = land > 0 ? clamp((land - 1.2f - 1.5f * rnd(k, 217)) / 3) : 0;
            if (burnt < 1) { sword(m, dark ? BLACK : NEEDLE, x, y, z, dx, dy, dz, size, k, -99, k0 <= 0.25f ? high + 0.9f * f - y : land > 0 ? mix(1, -tip, burnt) : 99, 0.2f); if (k0 > 0) burn(m, x, y, z, dx, dy, dz, tip, 0.36f, t, k, LEMON, GOLD, land > 0 ? 0.5f * (1 - burnt) : 1); }
            if (burnt > 0 && burnt < 1) for (int i = 0; i < 4; i++) { float q = clamp(burnt * 1.5f - 0.12f * i), g = 1 - 0.25f * i - 0.2f * burnt, b = TAU * rnd(k * 4 + i, 221); if (q > 0 && q < 1) chip(m, x + dx * tip * (1 - g) + 0.7f * q * cos(b), y + dy * tip * (1 - g) + 0.9f * q, z + dz * tip * (1 - g) + 0.7f * q * sin(b), 0.13f * (1 - q), i + t * 0.5f, i, WHITE, GOLD); }
            if (k0 > 0 && dark) stroke(m, hx, hy, hz, x, y, z, smooth((land + 0.5f) / 3) * 0.98f, 1 - smooth(land / 4), k); else if (k0 > 0) { trail(m, k, land * 1.5f, x, y, z, 1.6f, GLOW, GOLD); }
            if (land > 0) { hole(m, k, land, t, dur); splash(m, ex, G, ez, 1.5f, land, 9, 5, 220 + k * 3, GOLD, LEMON); if (land < 5) rough(m, ex, G + 0.3f, ez, 1.2f + 0.7f * rnd(k, 218), 1.5f + 0.7f * rnd(k, 219), 0.20f, land / 4, 2, GLOW, GOLD, WHITE, 300 + k * 5); }
        }
        float left = 1 - smooth((t - dur + 4) / 4); for (int i = 0; i < 5; i++) { float a = TAU * rnd(i, 280), d = r * 0.7f * rnd(i, 281), b = a + 1 + 2 * rnd(i, 282), l = r * (0.18f + 0.25f * rnd(i, 283)), X = cos(a) * d, Z = sin(a) * d; scar(m, X - cos(b) * l, Z - sin(b) * l, X + cos(b) * l, Z + sin(b) * l, 0.26f, t - 12 - 2.6f * i, left, 5, GOLD, 290 + i * 15); }
    }

    // ------------------------------------------------------------------ Bright Judgment Whip: three lashes out of one hand, a loop runs down each and cracks at the end
    static void whips(MagicMesh m, float t, float dur, float len, float p) {
        for (int k = 0; k < 3; k++) {
            if (dark && k == 1) continue;                                              // the dark book lashes twice, at once and after 7 ticks
            float ang = dark ? (k == 0 ? 0.05f : 0) : k == 0 ? 0.30f : k == 1 ? -0.30f : 0, go = dark ? (k == 0 ? -2.4f : 2.8f) : 1 + 2.6f * k, q = (t - go) / 4.2f, land = t - go - 4.2f, C = cos(ang), S = sin(ang), high = k == 2 ? 2.6f : 1.9f; if (q <= 0) continue;
            float out = ease(q * 1.15f), loop = clamp(q) * 1.05f, slack = smooth((land - 1) / 6), left = 1 - smooth((land - (k < 2 ? 0.4f : 3.5f)) / (k < 2 ? 2.6f : 5)); int n = 31, last = 0; boolean own = own(m);
            for (int i = 0; i <= n; i++) {
                float f = (float) Math.pow(i / (float) n, own ? 1.7f : 1.15f), bump = (float) Math.exp(-Math.pow((f - loop) / 0.15f, 2)) * (1 - clamp(land / 1.5f)), curl = f * f * (1 - clamp(q)) * 5.2f, l = len * f * out, side = (0.55f * sin(f * 9 - t * 0.9f + k * 2) * f * (1 - f) * 2.6f + sin(curl) * 1.8f * f) * (1 - slack), y = high * bump + (1 - clamp(q)) * 1.7f * f * (1 - cos(curl)) - (own ? 0.55f : 0.10f) * (1 - f) - slack * (1.17f + 0) * smooth(f * 5) + 0.35f * sin(f * 7 + t * 0.6f + k) * f * (1 - f) * 2;
                PX[i] = l * C - side * S + (own ? 0.9f : 0.25f) * (1 - f); PY[i] = Math.max(G + 0.05f, y); PZ[i] = l * S + side * C + (own ? 0.55f : 0.30f) * (1 - f); last = i;
            }
            float w0 = 0.17f * p, tx = PX[last], ty = PY[last], tz = PZ[last];
            if (dark) for (int i = 0; i <= n; i++) { int a = i / 5 * 5, b = Math.min(n, a + 5); float g = (i - a) / (float) Math.max(1, b - a); if (i == a) { PY[i] = Math.max(G + 0.05f, PY[i] + (i == 0 || b == n ? 0 : 0.5f * (i / 5 % 2 * 2 - 1))); if (b < n) { PY[b] = Math.max(G + 0.05f, PY[b]); } } else if (i < b) { float up = b == n ? 0 : 0.5f * (b / 5 % 2 * 2 - 1); PX[i] = mix(PX[a], PX[b], g); PY[i] = mix(PY[a], PY[b] + up, g); PZ[i] = mix(PZ[a], PZ[b], g); } }   // black light knows no curve
            for (int i = 0; i <= n; i++) {                                              // a thread at the hand, a ribbon on its way, a hair at the tip; it goes out from the hand on
                float f = (float) Math.pow(i / (float) n, own ? 1.7f : 1.15f); PW[i] = w0 * (own ? 0.06f + 0.60f * smooth(f * 1.6f) : 0.28f + 0.42f * smooth(f * 2)) * (1 - 0.88f * smooth((f - 0.6f) / 0.4f)) * smooth((left * 1.6f - 0.6f * (1 - f)) * 2) * near(m, i, 9);
            }
            beam(m, n + 1, t, 0, 1);
            for (int i = 0, c = m.some(9, 5); i < c; i++) { int j = 1 + (int) (rnd(i, 403) * (n - 2)); float g = frac(t * 0.21f + rnd(i, 404)), u = 0.9f * g; chip(m, PX[j] - u * 0.4f, Math.max(G, PY[j] + u * (rnd(i, 405) - 0.3f)), PZ[j] + u * (rnd(i, 406) - 0.5f) * 2, 0.10f * (1 - g), i + t * 0.4f, i, alpha(LEMON, left), alpha(EMBER, left)); }
            for (int i = 4; i < n; i += 5) m.halo(PX[i], PY[i], PZ[i], 0.3f, 0.7f * p, alpha(GLOW, 0.16f * left * near(m, i, 6)));
            if (land > 0 && land < 4) {                                               // the crack: the air snaps at the tip, needles as sharp as the hair itself
                float cy = k == 2 ? 0 : ty, r = (k == 2 ? 3.6f : 2.3f) * p * ease(land / 0.8f), thin = 1 - smooth(land / 4); m.facing(tx, cy, tz, SEE);
                for (int i = 0; i < 9; i++) { float a = 0.4f + k + TAU * i / 9 + 0.35f * rnd(i + k * 9, 407), l = r * (i % 3 == 0 ? 1 : 0.35f + 0.35f * rnd(i + k * 9, 408)), u = SEE[3] * cos(a), v = Math.max(sin(a), (G + 0.05f - cy) / l), w = SEE[5] * cos(a), g = 0.75f * smooth(land / 4) * l; for (int o = 0; o < 2; o++) line(m, false, tx + u * g, cy + v * g, tz + w * g, tx + u * l, cy + v * l, tz + w * l, 0, (o == 0 ? 0.060f : 0.040f) * thin, o == 0 ? GOLD : WHITE, o == 0 ? GOLD : WHITE, 2); }
            }
            if (land > 0) {
                boom(m, tx, k == 2 ? 0 : ty, tz, (k == 2 ? 2.4f : 1.3f) * p, land, 800 + k * 7); rough(m, tx, k == 2 ? 0 : ty, tz, k == 2 ? 1.2f : 0.5f + 1.8f * k, (k == 2 ? 3.1f : 2.0f) * p, 0.30f * p, land / 5, 3, GLOW, GOLD, WHITE, 410 + k * 11); rough(m, tx, k == 2 ? 0 : ty, tz, k == 2 ? -0.5f : 2.0f + 1.8f * k, (k == 2 ? 2.2f : 1.3f) * p, 0.22f * p, (land - 0.3f) / 4.5f, 2, GLOW, GOLD, WHITE, 415 + k * 11);
                splash(m, tx, k == 2 ? 0 : G + 0.4f, tz, (k == 2 ? 2.4f : 1.7f) * p, land, 9, 13, 440 + k * 12, GOLD, LEMON);
                scar(m, len * 0.45f * C, len * 0.45f * S, len * 1.06f * C, len * 1.06f * S, 0.20f, land, 1 - smooth((t - dur + 4) / 4), 6, GOLD, 480 + k * 20);
            }
        }
    }

    // ------------------------------------------------------------------ Healing Ray of Light: strips of light are laid round the hurt body like bandages and pulled tight, three times; grains sink in
    private static void heal(MagicMesh m, float t, float dur) {
        float end = smooth((t - 32) / 9.5f);
        for (int k = 0; k < 6; k++) {
            float born = 1 + 2.2f * k, run = ease((t - born) / 7); if (run <= 0 || end > 0.93f) continue; float tight = 0; for (int i = 0; i < 3; i++) tight += ease((t - 9 - 10 * i) / 3) / 3;
            float a0 = 2.4f * k, dir = k % 2 == 0 ? 1 : -1, y0 = -0.72f + 0.28f * k, tilt = (0.16f + 0.22f * rnd(k, 501)) * dir, fat = 0.7f + 0.75f * rnd(k, 508), wild = 0.09f * sin(k * 2.1f); int n = 27;
            for (int o = 0; o < 2; o++) {
                for (int i = 0; i <= n; i++) {
                    float f = i / (float) n * run, a = a0 + dir * f * 7.6f, tail = f > 0.86f * run ? (f / run - 0.86f) * 3 : 0, R = mix(1.15f, 0.50f, tight) + 0.05f * k % 0.12f + tail * (1 - 0.5f * tight) + 1.1f * end * rnd(i / 4 + k * 25, 502), y = y0 + tilt * sin(a + k) + wild * sin(a * 0.5f + k) + 0.05f * k * f + 1.1f * end * (0.3f + rnd(i / 4 + k * 25, 503)), w = 0.10f * fat * (0.75f + 0.5f * rnd(i + k * 25, 504)) * (1 - smooth(end * 1.9f - 0.9f * rnd(i / 4 + k * 25, 505))) * Math.min(1, Math.min(i, n - i) * 0.4f + 0.15f), out = 0.012f * o;
                    float X = cos(a) * (R + out), Z = sin(a) * (R + out);
                    if (o == 0) for (int q = 0; q < 4; q++) { float v = q == 0 ? -1.7f : q == 1 ? -0.7f : q == 2 ? 0.7f : 1.7f; m.node(X, y + w * v, Z, .5f, .5f, q == 0 || q == 3 ? alpha(LEMON, 0) : alpha(WHITE, 0.92f)); } else for (int q = -1; q <= 1; q += 2) m.node(X * 1.01f, y + 0.92f * w * (k % 2 == 0 ? 1 : -1) + q * 0.012f, Z * 1.01f, .5f, .5f, alpha(GOLD, w > 0.01f ? 1 : 0)); if (end > 0.02f && i % 4 == 3) m.net(SOFT, false, o == 0 ? 4 : 2);   // torn into rags
                }
                if (end <= 0.02f) m.net(SOFT, false, o == 0 ? 4 : 2);
            }
        }
        for (int i = 0; i < 3; i++) { float e = t - 9 - 10 * i, k = clamp(e / 7); if (e > 0 && k < 1) { m.halo(0, 0.05f, 0, 0.5f, 1.9f * ease(k * 3), alpha(LEMON, 0.75f * (1 - k))); for (int q = 0; q < 15; q++) { float a = TAU * (q + 0.8f * rnd(q, 506 + i)) / 15, R = 0.7f + 2.2f * ease(k) * (0.6f + 0.6f * rnd(q, 507 + i)), w = 0.10f * (1 - k) * (0.4f + rnd(q, 508 + i)), l = 0.7f * (1 - k) * (0.4f + rnd(q, 509 + i)); line(m, false, cos(a) * R, G + 0.03f, sin(a) * R, cos(a) * (R + l), G + 0.05f, sin(a) * (R + l), 0, w, GOLD, WHITE, 3); if (q % 3 == 0) dust(m, cos(a) * R, G + 0.1f, sin(a) * R, 0.3f, q, 0.3f * (1 - k)); } } }
        for (int i = 0, n = m.some(70, 26); i < n; i++) {                              // the grains: they come from everywhere and sink in
            float born = 24 * rnd(i, 511), q = (t - born) / (9 + 5 * rnd(i, 512)); if (q <= 0 || q >= 1) continue; float a = TAU * rnd(i, 513) + 1.7f * q, R = 0.38f + 2.3f * (1 - q) * (1 - q * 0.4f), y = mix(1.8f * rnd(i, 514) + 0.3f, 1.5f * rnd(i, 515) - 0.8f, smooth(q)), s = 0.055f * (0.6f + 0.9f * rnd(i, 516)) * smooth(q * 6) * (1 - 0.6f * q); chip(m, cos(a) * R, y, sin(a) * R, s, i + t * 0.2f, i, i % 4 == 0 ? WHITE : WHITE, GOLD); if (i % 3 == 0) m.halo(cos(a) * R, y, sin(a) * R, 0.05f, 0.16f, alpha(GOLD, 0.7f)); }
        for (int i = 0, n = m.some(26, 10); i < n; i++) { float q = (t - 9 - 4 * rnd(i, 521)) / 12; if (q <= 0 || q >= 1) continue; float a = TAU * rnd(i, 522), R = 0.45f + 1.1f * ease(q); m.streak(LICK, true, cos(a) * R, 1.2f * rnd(i, 523) - 0.6f + 1.4f * q, sin(a) * R, 0.1f * cos(a), 0.26f, 0.1f * sin(a), 0.10f * (1 - q), alpha(LEMON, 0.5f * (1 - q)), alpha(HOT, 0.5f * (1 - q))); }   // what hurt goes off as pale light
    }

    // ------------------------------------------------------------------ Heaven-Splitting Flash: points of light condense on one line, then the line is a beam, and the clouds over it part
    static float shot() { return dark ? 2.5f : 8; }                                   // the dark book hurts at once
    static void heaven(MagicMesh m, float t, float dur, float len, float p) {
        boolean own = own(m); float SHOT = shot(), hold = t - SHOT, e = hold - 0.8f, hx = own ? 1.0f : 0.6f, hy = own ? -0.42f : -0.05f, hz = own ? 0.42f : 0.25f, end = 1 - smooth((t - dur + 6) / 6);
        // he draws it: first a hair of light that feels its way to the foe, and everything bright runs along it into his hand
        if (hold < 0) {
            float on = ease(t / SHOT * 1.33f); for (int q = 0; q <= 9; q++) { float f = on * q / 9f; PX[q] = mix(hx, len, f); PY[q] = mix(hy, 0, f); PZ[q] = mix(hz, 0, f); PW[q] = 0.012f + 0.010f * f; } hard(m, 10, WHITE, WHITE); for (int q = 0; q <= 9; q++) PW[q] = 0.07f; hard(m, 10, GLOW, GLOW);
            for (int i = 0, n = m.some(26, 12); i < n; i++) { float q = frac(t * 0.13f + rnd(i, 601)), f = 1 - q * q, l = 0.06f, r = 0.5f * f * rnd(i, 602), a = TAU * rnd(i, 603); m.streak(SOFT, true, mix(hx, len, f * on), mix(hy, 0, f * on) + r * sin(a), mix(hz, 0, f * on) + r * cos(a), (len - hx) * l, -hy * l, -hz * l, 0.03f, alpha(LEMON, 0), alpha(HOT, smooth(t / 2) * sin(PI * q))); }
            float s = (0.10f + 0.16f * ease(t / SHOT)) * (own ? 0.5f : 1); m.halo(hx, hy, hz, 0.05f, 4.5f * s, alpha(GLOW, 0.6f)); m.sprite(SOFT, true, hx, hy, hz, 1.7f * s, 0, WHITE);
        }
        // the line: thin, straight, from the hand into him
        if (hold > 0) { float die = smooth((hold - 5) / 6), reach = ease(hold / 0.9f); if (die < 1) { for (int q = 0; q <= 9; q++) { float f = reach * q / 9f; PX[q] = mix(hx, len, f); PY[q] = mix(hy, 0, f); PZ[q] = mix(hz, 0, f); PW[q] = 0.16f * p * (own ? 0.10f + 0.90f * smooth(f * 2) : 0.35f + 0.65f * smooth(f * 2)) * (1 - die) * (1 + 0.8f * (float) Math.exp(-hold * 1.1f) * f); } beam(m, 10, t, 2, 1); } }
        // the sky: a deck of cloud; the line runs up out of the foe, cuts it from end to end, and the two halves are torn apart
        float cloud = smooth(t / 5) * end, high = 9, tear = ease((e - 1.6f) / 6.5f), x0 = 5, x1 = 75;
        if (cloud > 0) for (int i = 0, n = m.some(84, 40); i < n; i++) { float s = i % 2 == 0 ? 1 : -1, f = (i / 2 + rnd(i, 631)) / (n / 2f), row = rnd(i, 632), z = s * (1.0f + 17 * row * row + tear * (3.6f + 2.4f * (1 - row))); m.sprite(SMOKE, false, mix(x0, x1, f * f), high + 0.9f * rnd(i, 634) + (row < 0.4f ? 0.9f * tear : 0), z, 2.4f + 2.2f * rnd(i, 635) + 1.5f * f, i + s * t * 0.02f, alpha(blend(blend(0xFFB9B6BE, 0xFFFFFAF0, rnd(i, 636)), WHITE, row < 0.35f ? 0.75f * tear : 0), 0.85f * cloud)); }
        if (e > 1) {
            float cutting = ease((e - 1) / 1.6f), shut = smooth((e - 10) / 6), from = mix(len, x0, cutting), to = mix(len, x1, cutting); int n = 22;
            final float[] at = RIFT; final int[] c = RIFT_C;
            for (int i = 0; i <= n; i++) { float f = i / (float) n, x = mix(from, to, f * f), w = (0.12f + 3.6f * tear * (1 - shut)) * (float) Math.pow(sin(PI * (0.01f + 0.98f * f)), 0.45f) * (0.86f + 0.28f * rnd(i, 638)) * (1 - shut), j = 0.35f * (rnd(i, 639) - 0.5f); for (int k = 0; k < 6; k++) m.node(x, high - 0.9f, j + w * at[k], .5f, .5f, c[k]); }
            m.net(SOFT, false, 6);                                                    // the rift, white behind it
            for (int i = 0, k = m.some(22, 12); i < k; i++) { float f = (i + rnd(i, 641)) / k, x = mix(from, to, 0.06f + 0.88f * f * f), s = rnd(i, 642) - 0.5f, on = tear * (1 - shut) * (0.5f + 0.5f * rnd(i, 643)), l = 4 + 5 * rnd(i, 644); m.streak(SOFT, true, x, high - 1, s * 6 * tear, 0.12f * l, -l, s * 0.5f * l, (0.10f + 0.32f * rnd(i, 645)) * (1 + x / 25), alpha(HOT, 0.55f * on), alpha(LEMON, 0)); }   // light falls out of it in long soft rays
            float stand = 1 - smooth((e - 5) / 5); if (stand > 0) { for (int q = 0; q <= 7; q++) { float f = q / 7f; PX[q] = len; PY[q] = mix(G, high - 0.9f, f * ease(e / 1.4f)); PZ[q] = 0; PW[q] = 0.20f * p * stand * (1 + 0.8f * f * f); } beam(m, 8, t, 2, 1); }
        }
        if (e > 0) { boom(m, len - 0.3f, 0, 0, 4.2f * p, e, 790); rough(m, len - 0.4f, 0, 0, PI / 2 - 0.06f, 5.6f * p, 0.42f * p, e / 7, 3, GLOW, GOLD, WHITE, 670); rough(m, len - 0.4f, 0, 0, 0.10f, 3.6f * p, 0.26f * p, (e - 0.3f) / 5, 2, GLOW, GOLD, WHITE, 676);
            splash(m, len, 0, 0, 3 * p, e, 13, 26, 680, GOLD, LEMON); for (int i = 0; i < 4; i++) { float a = 0.4f + 1.57f * i + 0.5f * rnd(i, 651); scar(m, len + 0.4f * cos(a), 0.4f * sin(a), len + 3.4f * p * cos(a), 3.4f * p * sin(a), 0.24f, e, 1 - smooth((t - dur + 4) / 4), 4, GOLD, 652 + i * 13); } }
        wind(m, t + 17 - SHOT, len, MUD);
    }
    /** Seen with his own eyes. */
    static boolean own(MagicMesh m) { return Math.abs(m.eye(0)) < 1 && Math.abs(m.eye(2)) < 1; }

    // ------------------------------------------------------------------ Elemental Quintet: one shard as long as a ship, and four other magics that wind round it in thin quiet bands
    private static final float SEND = 13;
    private static final int[] FOUR = {0xFFF07A58, 0xFF6EA4F0, 0xFF7CD0A0, 0xFFB890E8}, DEEP = {0xFFD85A3C, 0xFF4C84DC, 0xFF58B482, 0xFF9A6CD6};
    /** A band that comes close to the eye would stand there as a beam: it grows thin instead. */
    private static float near(MagicMesh m, int i, float full) { float a = PX[i] - m.eye(0), b = PY[i] - m.eye(1), c = PZ[i] - m.eye(2); return Math.min(1, 0.06f + (float) Math.sqrt(a * a + b * b + c * c) / full); }
    private static float sideX(int k) { return TAU * k / 4 + 0.6f; }
    private static void quintet(MagicMesh m, float t, float dur, float len, float p) {
        float size = 0.050f + 0.090f * ease((t - 1) / 9), tip = 35 * size, in = ease((t - 0.5f) / 7), k0 = clamp((t - SEND) / 3.2f), land = t - SEND - 3.2f;
        boolean own = own(m); if (own) { size *= 1.35f; tip = 35 * size; } hx = own ? 9 : 2.6f; hy = own ? 2.3f : 2.7f; hz = 0; ex = len; ey = 0; ez = 0; aim(); float lit = 0; for (int k = 0; k < 4; k++) lit += 0.25f * smooth((t - 4.5f - 2 * k) / 2.5f);
        float swing = smooth((t - SEND + 2.6f) / 2.4f), fwd = dx, low = dy, L; dx = mix(own ? 0.10f : 0.55f, dx, swing); dy = mix(own ? 0.22f : 0.83f, dy, swing); float dz = own ? -0.97f * (1 - swing) : 0; L = (float) Math.sqrt(dx * dx + dy * dy + dz * dz); dx /= L; dy /= L; dz /= L;   // it lies across the picture over the foe (own eyes) or stands over him, then tips forward
        float U = (float) Math.sqrt(dx * dx + dy * dy), ux = -dy / U, uy = dx / U, vx = -uy * dz, vy = ux * dz, vz = U, back = own ? tip * 0.5f * (1 - swing) : 0; float run = (way - tip * 0.6f) * k0 * (0.4f + 0.6f * k0) - 1.2f * smooth((t - SEND + 2.5f) / 2.3f) * (1 - k0), x = hx + fwd * run, y = hy + low * run, z = 0.04f * sin(t * 9) * (1 - k0) + back, gone = smooth((land - 0.5f) / 4);
        if (gone < 1) { sword(m, SHARD, x, y, z, dx, dy, dz, size, (own ? 0.15f : 0.5f) + 1.9f * k0, -99, land > 0 ? mix(3, -tip, gone) : in < 1 ? mix(-1, tip + 0.5f, in) : 99, 0.3f); burn(m, x, y, z, dx, dy, dz, tip, 10 * size, t, 3, LEMON, GOLD, in * (0.2f + 0.8f * lit) * (1 - gone)); m.halo(x + dx * tip * 0.45f, y + dy * tip * 0.45f, z + dz * tip * 0.45f, 1, 1.2f + 2.6f * lit, alpha(GLOW, (0.15f + 0.5f * lit) * in * (1 - gone))); }
        for (int k = 0; k < 4; k++) {                                                 // one after the other a thin bright thread comes in from its own edge of the picture, finds the grip and winds itself up the blade, and the blade grows brighter
            float born = 1.5f + 2 * k, head = ease((t - born) / 5.5f), tail = 0.42f * smooth((t - born - 4) / 3), left = 1 - smooth((land + 0.3f) / 1.2f), s = k % 2 == 0 ? 1 : -1; if (head <= tail || left <= 0) continue; int n = 31;
            float ax = own ? 5.0f : -4.5f - k, ay = (k < 2 ? own ? 2.6f : 4.2f : own ? -1.2f : 0.3f), az = s * (own ? 5.2f : 6.5f), bx = x - dx * 0.5f * size * 10, by = y - dy * 0.5f * size * 10, bz = z - dz * 5 * size, turnUp = sideX(k);
            for (int o = 0; o < 3; o++) {
                for (int i = 0; i <= n; i++) {
                    float f = mix(tail, head, i / (float) n), in1 = smooth(f / 0.42f), al = clamp((f - 0.42f) / 0.58f), a = turnUp + 8.2f * al + 2.2f * (1 - in1) - 0.30f * t, R = size * (5.8f + 0.7f * k) * (1 - 0.45f * al) * in1 + 0.8f * sin(PI * in1), along = tip * 0.98f * al;
                    PX[i] = mix(ax, bx, in1) + dx * along + (ux * sin(a) + vx * cos(a)) * R; PY[i] = Math.max(G + 0.1f, mix(ay, by, in1) + dy * along + (uy * sin(a) + vy * cos(a)) * R); PZ[i] = mix(az, bz, in1) + dz * along + vz * cos(a) * R; PW[i] = (o == 0 ? 0.060f : o == 1 ? 0.040f : 0.021f) * left * (i == 0 || i == n ? 0.1f : 1) * near(m, i, 9);
                }
                if (o == 0) { for (int i = 0; i <= n; i++) m.point(PX[i], PY[i], PZ[i], PW[i] * 2.6f, alpha(FOUR[k], 0.35f)); m.ribbon(SOFT, true, 0, 0.5f); } else hard(m, n + 1, o == 1 ? FOUR[k] : WHITE, o == 1 ? FOUR[k] : WHITE);
            }
            for (int i = 0, c = m.some(8, 4); i < c; i++) { float q = frac(t * 0.12f + rnd(i + k * 9, 703)), a = TAU * rnd(i + k * 9, 704), al = rnd(i + k * 9, 705); if (head > 0.7f && land < 0) chip(m, x + dx * tip * al, y + dy * tip * al + sin(a) * (0.5f + 0.9f * q), z + dz * tip * al + cos(a) * (0.5f + 0.9f * q), 0.08f * (1 - q), i + t * 0.3f, i, WHITE, FOUR[k]); }
        }
        if (land > 0) {
            boom(m, len - 0.2f, 0.2f, 0, 4.0f * p, land, 830); rough(m, len - 0.3f, 0.3f, 0, 0.25f, 7.6f * p, 1.0f * p, (land + 0.4f) / 9, 6, GLOW, GOLD, WHITE, 720);
            for (int k = 0; k < 4; k++) rough(m, len - 0.4f, 0.4f, 0, 0.75f + 0.55f * k, (6.2f - 0.6f * k + 1.2f * rnd(k, 721)) * p, 0.24f * p, (land - 0.35f * k) / 7, 2, GLOW, FOUR[k], blend(FOUR[k], WHITE, 0.7f), 730 + k * 13);
            float left = 1 - smooth((t - dur + 4) / 4); splash(m, len, 0.2f, 0, 4.4f * p, land, dur - SEND - 3.2f, 40, 790, GOLD, LEMON);
            for (int k = 0; k < 4; k++) { splash(m, len, 0.2f, 0, 3.8f * p, land, dur - SEND - 3.2f, 10, 800 + k * 11, blend(FOUR[k], WHITE, 0.5f), FOUR[k]); float a = 0.4f + 0.8f * k, c = cos(a) * (4.4f - 0.5f * k) * p, s = sin(a) * (4.4f - 0.5f * k) * p; scar(m, len - c, -s, len + c, s, 0.30f, land - 0.5f * k, left, 7, k % 2 == 0 ? GOLD : FOUR[k], 850 + k * 20); }
            cracks(m, len, 0, 5 * p, ease(land / 3), clamp((land - 2) / 10), 9, LEMON, EMBER, 940);
        }
        wind(m, t + 17 - SEND, len, MUD); if (Math.abs(m.eye(0)) > 1) shade(m, in * (1 - smooth((t - SEND) / 3)), 6.5f, GOLD);
    }
}
