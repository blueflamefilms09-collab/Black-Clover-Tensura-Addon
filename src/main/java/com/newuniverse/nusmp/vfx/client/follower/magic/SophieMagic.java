package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;
import static com.newuniverse.nusmp.vfx.client.follower.magic.PartyMagic.*;

/** Sophie's flowing magic: the spirit user. Living spirits with tails, green winds, spirit fire, tides, spring and dance. */
final class SophieMagic {
    private SophieMagic() {}


    static final java.util.Set<String> ALL = java.util.Set.of("party_sophie_spirit_burst", "party_sophie_wisp", "party_sophie_gale_lift", "party_sophie_flame_spirit", "party_sophie_tide_spirit", "party_sophie_wind_spirit", "party_sophie_earth_spirit", "party_sophie_four_spirits", "party_sophie_blessing", "party_sophie_spring_of_life", "party_sophie_prayer_dance");

    static void draw(String move, MagicMesh m, float t) {
        switch (move.substring("party_sophie_".length())) {
            case "spirit_burst" -> burst(m, t);
            case "wisp" -> wisp(m, t);
            case "gale_lift" -> gale(m, t);
            case "flame_spirit" -> flame(m, t);
            case "tide_spirit" -> tide(m, t);
            case "wind_spirit" -> wind(m, t);
            case "earth_spirit" -> earth(m, t);
            case "four_spirits" -> four(m, t);
            case "blessing" -> blessing(m, t);
            case "spring_of_life" -> spring(m, t);
            case "prayer_dance" -> dance(m, t);
            default -> { }
        }
    }

    private static final int SPIRITG = 0xFF8CFFC8, SPIRITD = 0xFF28B488, PALEG = 0xFFE8FFF4, FLAMEO = 0xFFFF8A28, FLAMER = 0xFFD8320C, FLAMEY = 0xFFFFD860, AQUAM = 0xFF48D0FF, AQUAD = 0xFF1C62C8, AIR = 0xFFB0FFDC, SOIL = 0xFFD8A860, SOILD = 0xFF8A5A2C, PINKM = 0xFFFF8CC8, GILTM = 0xFFFFD060;
    private static final int[] C_0 = {SPIRITG, PALEG, AQUAM};
    private static final int[] C_1 = {FLAMEO, AQUAM, AIR, SOIL};
    private static final int[] C_2 = {PINKM, SPIRITG, GILTM};

    /** A living spirit: a glowing core with two little wings and a tail that trails along its path. */
    private static void spirit(MagicMesh m, float x, float y, float z, float k, float tx, float ty, float tz, int col, float t) {
        if (k <= 0.03f) return;
        for (int q = 0; q <= 10; q++) { float f = q / 10f; m.point(x + tx * (1 - f) + 0.12f * sin(t * 0.5f + f * 6) * (1 - f), y + ty * (1 - f), z + tz * (1 - f), 0.24f * k * f, alpha(blend(col, PALEG, f * f), f)); }
        m.ribbon(FLAME, true, 1f, -t * 0.09f);
        m.halo(x, y, z, 0.15f * k, 0.75f * k, alpha(col, 0.8f)); m.sprite(SPARK, true, x, y, z, 0.6f * k, t * 0.07f, col); m.sprite(SOFT, true, x, y, z, 0.24f * k, 0, PALEG);
        for (int s = -1; s <= 1; s += 2) { float flap = 0.25f * sin(t * 0.9f + s); for (int q = 0; q <= 5; q++) { float f = q / 5f; m.point(x + s * (0.12f + 0.55f * f) * k, y + (0.05f + (0.35f + flap) * f - 0.2f * f * f) * k, z, 0.1f * k * (1 - f) + 0.01f, alpha(blend(PALEG, col, f), 1 - 0.5f * f)); } m.ribbon(FLAME, true, 1f, -t * 0.05f); }
    }

    private static void circling(MagicMesh m, float t, float r, float y, float speed, float phase, float k, int col) {
        float a = t * speed + phase, b = a - 1.1f;
        spirit(m, cos(a) * r, y, sin(a) * r, k, (cos(b) - cos(a)) * r, -0.3f, (sin(b) - sin(a)) * r, col, t);
    }

    /** A wind: broad ribbons winding up round a column. */
    private static void gusts(MagicMesh m, float t, float r, float h, int n, float speed, float width, int a, int b, float on) {
        if (on <= 0.02f) return;
        for (int i = 0; i < n; i++) {
            for (int q = 0; q <= 16; q++) { float f = q / 16f, g = TAU * i / n + t * speed - f * 3.6f, y = h * frac(rnd(i, 1) + t * 0.02f) * 0.5f + h * 0.5f * f; m.point(cos(g) * r * (0.8f + 0.25f * f), y + 0.15f, sin(g) * r * (0.8f + 0.25f * f), width * (float) Math.sin(3.1416f * f) + 0.02f, alpha(i % 2 == 0 ? a : b, on * 0.9f)); }
            m.ribbon(STREAK, true, 1.5f, -t * 0.12f + i * 0.3f);
        }
    }

    private static void burst(MagicMesh m, float t) {
        float on = life(t, 24, 7), y = 1.2f + 2.0f * ease(t / 8);
        circle(m, SIGIL_NATURE, 0, 0, 2.0f, t, 4, 6, 24, SPIRITD, PALEG);
        spirit(m, 0, y, 0, 1.9f * on, 0, -2.0f * (1 - smooth(t / 14)) - 0.3f, 0, SPIRITG, t);
        float a = (t - 6) / 14;
        if (a >= 0 && a < 1) { m.wave(0, 0.2f, 0, 0, 1, 0, 9f, a, SPIRITG); m.wave(0, 1.4f, 0, 0, 0, 1, 4f, a, PALEG); sparks(m, 0, 1.2f, 0, a, 5f, PALEG, SPIRITD, 34, 41); }
        gusts(m, t, 1.6f, 3.2f, 4, 0.3f, 0.22f, SPIRITG, SPIRITD, on);
    }

    private static void wisp(MagicMesh m, float t) {
        float on = life(t, 26, 7);
        circle(m, SIGIL_NATURE, 0, 0, 1.5f, t, 5, 7, 26, SPIRITD, PALEG);
        for (int i = 0; i < 3; i++) circling(m, t, 1.1f, 1.1f + 0.55f * sin(t * 0.15f + i * 2), 0.22f, TAU * i / 3, on, C_0[i]);
        motes(m, t, 0, 0, 1.6f, 2.6f, PALEG, SPIRITG, 16, 0.11f, 0.03f, on);
    }

    private static void gale(MagicMesh m, float t) {
        float on = life(t, 20, 6), up = ease(t / 8);
        circle(m, SIGIL_NATURE, 0, 0, 3.0f, t, 4, 5, 20, SPIRITD, AIR);
        gusts(m, t, 1.4f * up, 3.5f, 4, 0.55f, 0.26f, AIR, PALEG, on); gusts(m, t, 3.2f * up, 2.4f, 5, 0.42f, 0.3f, SPIRITG, AIR, on); gusts(m, t, 5.0f * up, 1.6f, 6, 0.32f, 0.3f, AIR, SPIRITD, on * 0.8f);
        for (int i = 0, n = m.some(26, 14); i < n; i++) { float g = TAU * i / n + t * 0.3f, r = 1.5f + 3.2f * rnd(i, 2); m.sprite(LEAF, false, cos(g) * r, 3.4f * frac(t * 0.07f + rnd(i, 1)), sin(g) * r, 0.18f, t * 0.6f + i, alpha(i % 2 == 0 ? SPIRITD : AIR, on)); }
    }

    private static void flame(MagicMesh m, float t) {
        float on = life(t, 20, 6), r = 0.6f + 4.0f * ease((t - 3) / 9), low = on * (1 - smooth((t - 12) / 8));
        circle(m, SIGIL_DRAGON, 0, 0, 2.6f, t, 4, 5, 20, FLAMER, FLAMEY);
        spirit(m, 0, 2.6f, 0, 1.3f * on, 0, -1.6f, 0, FLAMEO, t);
        if (low > 0.03f) for (int i = 0, n = m.some(16, 9); i < n; i++) { float g = TAU * i / n + 0.05f * t; aura(m, t + i * 3, cos(g) * r, 0, sin(g) * r, 0.45f, (1.6f + rnd(i, 4)) * low, FLAMEY, FLAMEO, FLAMER, 3, low); }
        float a = (t - 3) / 13; if (a >= 0 && a < 1) { m.wave(0, 0.2f, 0, 0, 1, 0, 11f, a, FLAMEO); sparks(m, 0, 0.6f, 0, a, 4.5f, FLAMEY, FLAMER, 26, 43); }
    }

    private static void tide(MagicMesh m, float t) {
        float on = life(t, 30, 8);
        circle(m, SIGIL_FROST, 0, 0, 2.4f, t, 6, 7, 30, AQUAD, PALEG);
        spirit(m, 0, 2.8f, 0, 1.2f * on, 0.4f * sin(t * 0.2f), -1.4f, 0.4f * cos(t * 0.2f), AQUAM, t);
        gusts(m, t, 1.3f, 2.6f, 3, -0.3f, 0.34f, AQUAM, AQUAD, on);
        for (int k = 0; k < 2; k++) { float a = (t - k * 8) / 18; if (a >= 0 && a < 1) { m.wave(0, 0.15f, 0, 0, 1, 0, 7.5f, a, AQUAM); m.wave(0, 0.5f, 0, 0, 1, 0, 6.5f, a, PALEG); } }
        for (int i = 0, n = m.some(20, 10); i < n; i++) { float g = TAU * rnd(i, 1), r = 0.6f + 2.4f * rnd(i, 2), y = 3f * frac(t * 0.035f + rnd(i, 3)), k = 0.09f + 0.08f * rnd(i, 4); m.halo(cos(g) * r, y, sin(g) * r, k * 0.6f, k * 1.6f, alpha(AQUAM, on * (1 - y / 3.4f))); m.sprite(SOFT, true, cos(g) * r, y, sin(g) * r, k * 0.6f, 0, alpha(PALEG, on * (1 - y / 3.4f))); }
    }

    private static void wind(MagicMesh m, float t) {
        float on = life(t, 40, 8);
        circle(m, SIGIL_NATURE, 0, 0, 2.2f, t, 6, 8, 40, SPIRITD, AIR);
        gusts(m, t, 1.15f, 3.2f, 4, 0.45f, 0.22f, AIR, PALEG, on); gusts(m, t, 1.8f, 1.8f, 3, -0.3f, 0.14f, PALEG, SPIRITG, on);
        for (int side = -1; side <= 1; side += 2) for (int i = 0; i < 5; i++) { for (int q = 0; q <= 8; q++) { float f = q / 8f, d = f * (1.9f - i * 0.2f) * ease(t / 9); m.point(side * (0.25f + d), 1.6f - i * 0.16f + (0.7f - i * 0.25f + 0.1f * sin(t * 0.3f + i)) * d * 0.7f - 0.2f * f * f, -0.45f, 0.18f * (1 - f) * on + 0.02f, alpha(blend(PALEG, SPIRITG, f), on * (1 - 0.35f * f))); } m.ribbon(FLAME, true, 1f, -t * 0.05f + i * 0.2f); }
        float a = (t - 2) / 20; if (a >= 0 && a < 1) m.wave(0, 0.2f, 0, 0, 1, 0, 8f, a, AIR);
        circling(m, t, 1.5f, 2.2f, 0.24f, 0, 0.8f * on, AIR);
    }

    private static void earth(MagicMesh m, float t) {
        float on = life(t, 48, 8);
        circle(m, SIGIL_SEAL, 0, 0, 2.5f, t, 8, 8, 48, SOILD, SOIL);
        m.ring(0, 2.2f, alpha(SOIL, 0.55f * on)); m.ring(1.1f, 1.95f, alpha(SOILD, 0)); m.turned(AURORA, true, 0, 0, 0, 0, 1, 0, 26, 3, 1f, -t * 0.02f, t * 0.01f, 0.1f, EVEN);
        for (int k = 0; k < 3; k++) { for (int q = 0; q <= 24; q++) { float f = q / 24f, g = TAU * f * 0.8f + TAU * k / 3 + t * 0.12f; m.point(cos(g) * 1.6f, 0.8f + 0.45f * sin(g * 2 + k), sin(g) * 1.6f, 0.16f * (float) Math.sin(3.1416f * f), alpha(blend(SOILD, SOIL, f), on)); } m.ribbon(RIBBON, true, 2f, -t * 0.08f); }
        circling(m, t, 1.3f, 2.5f, 0.14f, 1.5f, 0.8f * on, SOIL); motes(m, t, 0, 0, 2.2f, 1.6f, SOIL, SOILD, 18, 0.13f, 0.02f, on);
    }

    private static void four(MagicMesh m, float t) {
        float on = life(t, 30, 8);
        circle(m, SIGIL_NATURE, 0, 0, 2.5f, t, 5, 7, 30, SPIRITD, PALEG);
        float r = t > 8 ? 0.8f + 5.4f * ease((t - 8) / 12) : 1.4f;
        for (int i = 0; i < 4; i++) {
            float g = TAU * i / 4 + t * 0.18f, b = g - 1.4f;
            spirit(m, cos(g) * r, 1.6f + 0.3f * sin(t * 0.3f + i), sin(g) * r, 1.15f * on, (cos(b) * r * 0.7f - cos(g) * r), -0.4f, (sin(b) * r * 0.7f - sin(g) * r), C_1[i], t);
            float a = (t - 8 - i) / 16; if (a >= 0 && a < 1) { m.wave(0, 0.15f + i * 0.12f, 0, 0, 1, 0, 12f - i, a, C_1[i]); sparks(m, cos(g) * r, 1.6f, sin(g) * r, a, 1.8f, PALEG, C_1[i], 10, 50 + i); }
        }
        pillar(m, t, 0, 0, 0, 0.5f, 6f, SPIRITG, PALEG, 0.6f * on);
    }

    private static void blessing(MagicMesh m, float t) {
        float on = life(t, 48, 8);
        circle(m, SIGIL_NATURE, 0, 0, 2.8f, t, 8, 8, 48, SPIRITD, GILTM);
        m.sigil(SIGIL_HEAVEN, 0, 3.0f, 0, 0, 1, 0, 1.3f, t * 0.06f, 0.08f, clamp(t / 7), smooth((t - 40) / 8), SPIRITG, PALEG);
        for (int i = 0; i < 4; i++) circling(m, t, 2.2f, 1.6f + 0.3f * sin(t * 0.2f + i), 0.09f, TAU * i / 4, 0.8f * on, C_1[i]);
        for (int k = 0; k < 2; k++) { float a = (t - 4 - k * 8) / 24; if (a >= 0 && a < 1) m.wave(0, 0.2f, 0, 0, 1, 0, 10f, a, k == 0 ? SPIRITG : GILTM); }
        for (int i = 0, n = m.some(30, 16); i < n; i++) { float g = i * 2.4f + t * 0.03f, r = 4.5f * (float) Math.sqrt(rnd(i, 2)), y = 4f * (1 - frac(t * 0.022f + rnd(i, 3))); m.sprite(LEAF, false, cos(g) * r, y, sin(g) * r, 0.15f, t * 0.15f + i, alpha(i % 3 == 0 ? PINKM : i % 3 == 1 ? SPIRITG : PALEG, on)); }
    }

    private static void spring(MagicMesh m, float t) {
        float on = life(t, 48, 8), grow = ease(t / 12);
        circle(m, SIGIL_FROST, 0, 0, 3.8f, t, 10, 8, 48, AQUAD, PALEG);
        pillar(m, t, 0, 0, 0, 0.35f, 4.2f * grow, AQUAM, PALEG, on);
        for (int i = 0, n = m.some(14, 8); i < n; i++) {                            // a fountain: arcs of water up and over
            float g = TAU * i / n + t * 0.01f;
            for (int q = 0; q <= 14; q++) { float f = q / 14f * grow; m.point(cos(g) * 3.2f * f, 3.8f * 4 * f * (1 - f) * (0.85f + 0.15f * sin(t * 0.4f + i)) + 0.1f, sin(g) * 3.2f * f, 0.11f + 0.09f * f, alpha(blend(PALEG, i % 2 == 0 ? AQUAM : SPIRITG, f), on * (1 - 0.3f * f))); }
            m.ribbon(FLAME, true, 2f, -t * 0.11f + i * 0.13f);
        }
        float a = (t - 8) / 30; if (a >= 0 && a < 1) m.wave(0, 0.15f, 0, 0, 1, 0, 9f, a, AQUAM);
        motes(m, t, 0, 0, 3.4f, 3f, PALEG, AQUAM, 26, 0.13f, 0.03f, on);
    }

    private static void dance(MagicMesh m, float t) {
        float on = life(t, 48, 8);
        circle(m, SIGIL_HEAVEN, 0, 0, 3.0f, t, 8, 8, 48, PINKM, PALEG);
        for (int k = 0; k < 3; k++) {
            for (int q = 0; q <= 26; q++) { float f = q / 26f, g = t * 0.2f + TAU * k / 3 - (1 - f) * 3.4f, r = 2.2f + 0.5f * sin(g * 3 + k); m.point(cos(g) * r, 1.3f + 0.8f * sin(g * 2 + k * 2 + t * 0.1f), sin(g) * r, 0.3f * f * on + 0.01f, alpha(blend(C_2[k], PALEG, f * f), on * f)); }
            m.ribbon(RIBBON, true, 2f, -t * 0.09f);
            float g = t * 0.2f + TAU * k / 3, r = 2.2f + 0.5f * sin(g * 3 + k); m.sprite(SPARK, true, cos(g) * r, 1.3f + 0.8f * sin(g * 2 + k * 2 + t * 0.1f), sin(g) * r, 0.55f * on, t * 0.1f, alpha(PALEG, on));
        }
        for (int i = 0, n = m.some(18, 10); i < n; i++) { float g = i * 2.4f + t * 0.04f, r = 3f * rnd(i, 2), y = 3.4f * frac(t * 0.02f + rnd(i, 3)); m.sprite(LEAF, false, cos(g) * r, y, sin(g) * r, 0.14f, t * 0.2f + i, alpha(i % 2 == 0 ? PINKM : PALEG, on)); }
    }
}
