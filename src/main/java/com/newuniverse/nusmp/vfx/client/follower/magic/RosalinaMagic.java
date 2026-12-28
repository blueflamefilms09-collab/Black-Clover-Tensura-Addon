package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;
import static com.newuniverse.nusmp.vfx.client.follower.magic.PartyMagic.*;

/** Rosalina's flowing magic: the mermaid singer. Songs as waves of sound, staves of light, sea water, pearls. */
final class RosalinaMagic {
    private RosalinaMagic() {}

    static final java.util.Set<String> ALL = java.util.Set.of("party_rosalina_hush", "party_rosalina_lullaby", "party_rosalina_tide_chant", "party_rosalina_aria_courage", "party_rosalina_hymn_tides", "party_rosalina_marching_song", "party_rosalina_dirge", "party_rosalina_high_song", "party_rosalina_sky_dance", "party_rosalina_requiem", "party_rosalina_siren_chorus");

    static void draw(String move, MagicMesh m, float t) {
        switch (move.substring("party_rosalina_".length())) {
            case "hush" -> hush(m, t);
            case "lullaby" -> lullaby(m, t);
            case "tide_chant" -> tide(m, t);
            case "aria_courage" -> aria(m, t);
            case "hymn_tides" -> hymn(m, t);
            case "marching_song" -> march(m, t);
            case "dirge" -> dirge(m, t);
            case "high_song" -> high(m, t);
            case "sky_dance" -> sky(m, t);
            case "requiem" -> requiem(m, t);
            case "siren_chorus" -> siren(m, t);
            default -> { }
        }
    }

    private static final int SEA = 0xFF40E0F0, SEAP = 0xFFDCFDFF, SEAD = 0xFF1470B0, FROST = 0xFFC8F0FF, ROSEP = 0xFFFF90D0, LAV = 0xFFC8A8FF, LAVD = 0xFF5830A8, BRAVE = 0xFFFF9838, SONGG = 0xFFFFD860, WARRED = 0xFFFF4858;

    /** Staves of song: thin rippling lines that wind round the singer. */
    private static void staves(MagicMesh m, float t, float r, float y, float speed, float phase, int col, int pale, float on) {
        if (on <= 0.02f) return;
        for (int k = 0; k < 3; k++) {
            for (int q = 0; q <= 30; q++) { float f = q / 30f, a = t * speed + phase - (1 - f) * 4.6f; m.point(cos(a) * r, y + k * 0.16f + 0.3f * sin(a * 2.5f - t * 0.2f), sin(a) * r, 0.05f * (float) Math.sin(3.1416f * f) + 0.012f, alpha(blend(col, pale, f), on * f)); }
            m.ribbon(STREAK, true, 2f, -t * 0.1f + k * 0.3f);
        }
        float a = t * speed + phase; m.sprite(SPARK, true, cos(a) * r, y + 0.16f + 0.3f * sin(a * 2.5f - t * 0.2f), sin(a) * r, 0.5f * on, t * 0.1f, pale);
    }

    private static void rings(MagicMesh m, float t, int n, float every, float len, float max, int col, int pale) {
        for (int k = 0; k < n; k++) { float a = (t - k * every) / len; if (a >= 0 && a < 1) m.wave(0, 0.2f + 0.35f * k, 0, 0, 1, 0, max, a, k % 2 == 0 ? col : pale); }
    }

    private static void pearls(MagicMesh m, float t, float r, float h, int n, float on) {
        for (int i = 0, c = m.some(n, n / 2); i < c; i++) { float g = TAU * rnd(i, 1) + t * 0.02f, d = r * (0.3f + 0.7f * rnd(i, 2)), y = h * frac(t * 0.03f + rnd(i, 3)), k = 0.07f + 0.08f * rnd(i, 4), a = on * (1 - y / h); m.halo(cos(g) * d, y, sin(g) * d, k * 0.7f, k * 1.5f, alpha(SEA, a)); m.sprite(SOFT, true, cos(g) * d, y, sin(g) * d, k * 0.5f, 0, alpha(SEAP, a)); }
    }

    private static void hush(MagicMesh m, float t) {
        float on = life(t, 30, 8);
        circle(m, SIGIL_FROST, 0, 0, 3.2f, t, 5, 7, 30, SEAD, FROST);
        rings(m, t, 3, 4, 16, 10f, FROST, SEA);
        for (int i = 0, n = m.some(14, 8); i < n; i++) { float g = TAU * i / n + 0.3f, r = 4 + 4.5f * rnd(i, 1), h = ease((t - 6 - rnd(i, 2) * 5) / 5) * on; if (h > 0.05f) { aura(m, 4f + i, cos(g) * r, 0, sin(g) * r, 0.25f, 2.2f * h, SEAP, FROST, SEAD, 3, h); m.sprite(SPARK, true, cos(g) * r, 1.9f * h, sin(g) * r, 0.6f * h, i, FROST); } }
        motes(m, 8f, 0, 0, 6f, 3f, FROST, SEA, 30, 0.12f, 0.03f, on);
    }

    private static void lullaby(MagicMesh m, float t) {
        float on = life(t, 48, 10);
        circle(m, SIGIL_MOON, 0, 0, 2.6f, t, 8, 10, 48, LAVD, LAV);
        m.sigil(SIGIL_MOON, 0, 3.5f, -0.3f, 0, 0, 1, 1.3f * ease(t / 12), t * 0.02f, 0.1f, clamp(t / 10), smooth((t - 40) / 8), LAV, SONGG); m.halo(0, 3.5f, -0.3f, 0.6f, 1.9f, alpha(LAV, 0.55f * on));
        staves(m, t, 2.0f, 1.0f, 0.1f, 0, LAV, SEAP, on); staves(m, t, 2.6f, 1.9f, -0.08f, 2, ROSEP, SEAP, on);
        rings(m, t, 3, 11, 24, 10f, LAV, ROSEP);
        motes(m, t, 0, 0, 4f, 4f, SEAP, LAV, 24, 0.13f, 0.012f, on);
    }

    private static void tide(MagicMesh m, float t) {
        float on = life(t, 36, 8);
        circle(m, SIGIL_FROST, 0, 0, 2.6f, t, 6, 8, 36, SEAD, SEA);
        for (int k = 0; k < 3; k++) for (int i = 0; i < 2; i++) {                    // water rising round the singer
            for (int q = 0; q <= 20; q++) { float f = q / 20f, a = t * 0.12f + 3.1416f * i + k * 1.1f - (1 - f) * 3.2f, r = 1.3f + k * 0.7f; m.point(cos(a) * r, 0.3f + k * 0.35f + 0.35f * sin(a * 4 - t * 0.5f), sin(a) * r, (0.34f - k * 0.04f) * (float) Math.sin(3.1416f * f * 0.9f) + 0.02f, alpha(blend(SEAD, k == 2 ? SEAP : SEA, f), on * (0.4f + 0.6f * f))); }
            m.ribbon(FLAME, true, 1.6f, -t * 0.1f + k * 0.2f + i * 0.5f);
        }
        rings(m, t - 3, 1, 1, 22, 9f, SEA, SEAP); pearls(m, t, 2.6f, 2.6f, 18, on);
    }

    private static void aria(MagicMesh m, float t) {
        float on = life(t, 44, 8);
        circle(m, SIGIL_DAWN, 0, 0, 2.4f, t, 6, 8, 44, BRAVE, SONGG);
        aura(m, t, 0, 0, 0, 0.8f, 2.8f, SONGG, BRAVE, ROSEP, 10, on);
        staves(m, t, 1.7f, 0.9f, 0.18f, 0, BRAVE, SONGG, on); staves(m, t, 2.2f, 1.7f, -0.14f, 1.5f, ROSEP, SEAP, on);
        for (int i = 0; i < 12; i++) { float a = TAU * i / 12 + t * 0.02f, r = 1.9f + 0.2f * sin(t * 0.5f + i); for (int q = 0; q <= 5; q++) { float f = q / 5f; m.point(cos(a) * r * (1 + 0.5f * f), 1.4f, sin(a) * r * (1 + 0.5f * f), 0.09f * (1 - f) * on + 0.01f, alpha(blend(SONGG, BRAVE, f), on * (1 - f * 0.6f))); } m.ribbon(STREAK, true, 1f, -t * 0.1f); }
        rings(m, t - 3, 2, 10, 20, 9f, SONGG, ROSEP);
    }

    private static void hymn(MagicMesh m, float t) {
        float on = life(t, 48, 8);
        circle(m, SIGIL_HEAVEN, 0, 0, 3.4f, t, 8, 8, 48, SEAD, SEAP);
        m.sigil(SIGIL_FROST, 0, 3.4f, 0, 0, 1, 0, 2.0f * ease(t / 10), t * 0.04f, 0.1f, clamp(t / 8), smooth((t - 40) / 8), SEA, SEAP); m.halo(0, 3.4f, 0, 0.9f, 2.4f, alpha(SEA, 0.5f * on));
        pillar(m, t, 0, 0, 0, 0.6f, 5f, SEA, SEAP, 0.55f * on);
        for (int i = 0, n = m.some(34, 18); i < n; i++) { float g = TAU * rnd(i, 1), r = 6 * (float) Math.sqrt(rnd(i, 2)), y = 4.0f * (1 - frac(t * 0.04f + rnd(i, 3))); m.streak(STREAK, true, cos(g) * r, y + 0.7f, sin(g) * r, 0, -0.7f, 0, 0.055f, alpha(SEA, 0), alpha(i % 2 == 0 ? SEAP : 0xFFB0FFD8, on)); }
        rings(m, t - 6, 2, 12, 30, 11f, SEA, 0xFFB0FFD8); staves(m, t, 2.4f, 1.1f, 0.07f, 0, SEA, SEAP, on);
    }

    private static void march(MagicMesh m, float t) {
        float on = life(t, 40, 8);
        circle(m, SIGIL_STAR, 0, 0, 2.4f, t, 4, 8, 40, WARRED, SONGG);
        for (int k = 0; k < 4; k++) { float a = (t - k * 6) / 10; if (a >= 0 && a < 1) { m.wave(0, 0.15f, 0, 0, 1, 0, 6f, a, k % 2 == 0 ? WARRED : SONGG); sparks(m, 0, 0.3f, 0, a, 2.4f, SONGG, WARRED, 16, 80 + k); } }
        for (int s = -1; s <= 1; s += 2) {                                          // two war banners, flying
            float x = s * 1.6f, h = 2.8f * ease(t / 8) * on;
            for (int q = 0; q <= 6; q++) { float f = q / 6f; m.point(x, h * f, 0, 0.055f, alpha(SONGG, on)); } m.ribbon(SOFT, true, 1f, 0);
            for (int q = 0; q <= 12; q++) { float f = q / 12f; m.point(x + s * 1.2f * f, h - 0.4f - 0.12f * f, 0.22f * sin(t * 0.5f + f * 5 + s), 0.38f * (1 - 0.35f * f) * on, alpha(blend(WARRED, SONGG, f * f * 0.6f), on * 0.9f)); }
            m.blade(FLAME, true, 0, 0, 0, 1, 0);
            m.sprite(SPARK, true, x, h + 0.15f, 0, 0.8f * on, t * 0.1f, SONGG);
        }
        aura(m, t, 0, 0, 0, 0.7f, 2.0f, SONGG, BRAVE, WARRED, 8, on * (0.6f + 0.4f * Math.abs(sin(t * 0.52f))));
    }

    private static void dirge(MagicMesh m, float t) {
        float on = life(t, 36, 8);
        circle(m, SIGIL_VOID, 0, 0, 3.2f, t, 6, 8, 36, 0xFF10204C, LAVD);
        rings(m, t, 3, 6, 18, 10f, SEAD, LAVD);
        staves(m, t, 2.6f, 1.4f, -0.09f, 0, LAVD, LAV, on); staves(m, t, 3.4f, 0.7f, 0.06f, 2, SEAD, LAV, on);
        for (int i = 0, n = m.some(16, 9); i < n; i++) { float g = TAU * i / n, y = 3.6f - 3.2f * frac(t * 0.03f + rnd(i, 1)); m.streak(STREAK, true, cos(g) * 3.4f, y + 0.9f, sin(g) * 3.4f, 0, -0.9f, 0, 0.09f, alpha(LAVD, 0), alpha(LAV, on)); m.sprite(SOFT, true, cos(g) * 3.4f, y, sin(g) * 3.4f, 0.13f, 0, alpha(LAV, on)); }
        for (int i = 0, n = m.some(14, 8); i < n; i++) m.sprite(SMOKE, false, cos(i * 2.4f) * (1 + 3 * rnd(i, 2)), 0.3f + 0.4f * rnd(i, 3), sin(i * 2.4f) * (1 + 3 * rnd(i, 2)), 0.8f, i + t * 0.02f, alpha(0xFF0C1030, 0.6f * on));
    }

    private static void high(MagicMesh m, float t) {
        float on = life(t, 40, 8);
        circle(m, SIGIL_STAR, 0, 0, 2.2f, t, 5, 8, 40, ROSEP, SEAP);
        for (int k = 0; k < 5; k++) { float a = (t - k * 3.5f) / 14; if (a >= 0 && a < 1) m.wave(0, 0.3f + 0.55f * k, 0, 0, 1, 0, 4.8f, a, k % 2 == 0 ? ROSEP : SEAP); }
        pillar(m, t, 0, 0, 0, 0.45f, 7f * ease(t / 7), ROSEP, SEAP, 0.8f * on);
        m.sprite(SPARK, true, 0, 3.4f, 0, 2.6f * on, t * 0.1f, SEAP); m.halo(0, 3.4f, 0, 0.3f, 2.2f, alpha(ROSEP, 0.8f * on));
        rings(m, t - 2, 1, 1, 20, 9f, ROSEP, SEAP); motes(m, t, 0, 0, 1.6f, 4f, SEAP, ROSEP, 18, 0.13f, 0.08f, on);
    }

    private static void sky(MagicMesh m, float t) {
        float on = life(t, 40, 8);
        circle(m, SIGIL_HEAVEN, 0, 0, 2.2f, t, 5, 8, 40, SEA, ROSEP);
        for (int side = -1; side <= 1; side += 2) for (int i = 0; i < 6; i++) { float span = ease(t / 10) * (2.4f - i * 0.25f); for (int q = 0; q <= 8; q++) { float f = q / 8f, d = f * span; m.point(side * (0.25f + d), 1.6f - i * 0.15f + (0.75f - i * 0.24f + 0.1f * sin(t * 0.25f + i)) * d * 0.75f - 0.3f * f * f, -0.45f, 0.2f * (1 - f) * on + 0.02f, alpha(blend(SEAP, i % 2 == 0 ? SEA : ROSEP, f), on * (1 - 0.3f * f))); } m.ribbon(FLAME, true, 1f, -t * 0.04f + i * 0.2f); }
        for (int k = 0; k < 2; k++) { for (int q = 0; q <= 22; q++) { float f = q / 22f, a = t * 0.25f + 3.1416f * k - (1 - f) * 4f; m.point(cos(a) * 1.6f, 0.2f + 3.2f * f, sin(a) * 1.6f, 0.2f * (float) Math.sin(3.1416f * f) + 0.01f, alpha(blend(k == 0 ? ROSEP : SEA, SEAP, f), on)); } m.ribbon(RIBBON, true, 2f, -t * 0.12f); }
        rings(m, t - 3, 1, 1, 20, 9f, SEA, ROSEP); pearls(m, t, 2.2f, 3.6f, 18, on);
    }

    private static void requiem(MagicMesh m, float t) {
        float on = life(t, 36, 8);
        circle(m, SIGIL_HEAVEN, 0, 0, 3.6f, t, 6, 8, 36, SEA, SEAP);
        for (int k = 0; k < 3; k++) { float a = (t - 3 - k * 6) / 13; if (a >= 0 && a < 1) { pillar(m, t + k * 5, 0, 0, 0, 0.55f * (1 - a), 10f, k == 2 ? SONGG : SEA, SEAP, 1 - a); m.wave(0, 0.2f, 0, 0, 1, 0, 10f, a, k == 0 ? SEAP : k == 1 ? SEA : SONGG); } }
        for (int i = 0; i < 10; i++) { float g = TAU * i / 10 + 0.3f, h = ease((t - 4 - i * 0.8f) / 6) * on, x = cos(g) * 6, z = sin(g) * 6; if (h <= 0.05f) continue; pillar(m, t + i, x, 0, z, 0.14f, 3.2f * h, SEA, SEAP, 0.8f * h); m.sprite(SPARK, true, x, 1.6f * h, z, 1.2f * h, 0, SEAP); }
    }

    private static void siren(MagicMesh m, float t) {
        float on = life(t, 36, 8), reach = 13 * ease(t / 14);
        circle(m, SIGIL_MOON, 0, 0, 2.8f, t, 6, 8, 36, LAVD, ROSEP);
        for (int i = 0, n = 7; i < n; i++) {                                        // voices curl out like arms of water
            float an = TAU * i / n + t * 0.03f; int col = i % 2 == 0 ? ROSEP : SEA;
            for (int q = 0; q <= 22; q++) { float f = q / 22f; m.point(cos(an + f * 1.3f) * reach * f, 1.2f + 0.7f * sin(f * 9 - t * 0.5f), sin(an + f * 1.3f) * reach * f, 0.24f * (float) Math.sin(3.1416f * f * 0.93f) * on + 0.02f, alpha(col, on * (0.2f + 0.55f * f))); }
            m.ribbon(STREAK, true, 2f, -t * 0.12f + i * 0.3f);
            float x = cos(an + 1.3f) * reach, y = 1.2f + 0.7f * sin(9 - t * 0.5f), z = sin(an + 1.3f) * reach; m.halo(x, y, z, 0.2f, 0.9f, alpha(col, on)); m.sprite(SPARK, true, x, y, z, 0.9f * on, t * 0.2f, SEAP);
        }
        float a = (t - 6) / 22; if (a >= 0 && a < 1) m.wave(0, 0.2f, 0, 0, 1, 0, 14f, a, FROST);
    }
}
