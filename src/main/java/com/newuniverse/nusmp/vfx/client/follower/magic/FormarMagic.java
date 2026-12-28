package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;
import static com.newuniverse.nusmp.vfx.client.follower.magic.PartyMagic.*;

/** Formar's flowing magic: the elf archer. A bow of light, arrows with comet tails, the hawk's eye and the sky. */
final class FormarMagic {
    private FormarMagic() {}

    static final java.util.Set<String> ALL = java.util.Set.of("party_formar_piercing_light", "party_formar_far_sight", "party_formar_lightstep", "party_formar_fire_dragon_shot", "party_formar_hard_shot", "party_formar_falcon_mark", "party_formar_evasive_roll", "party_formar_gale_barrage", "party_formar_clear_mirror", "party_formar_falling_star", "party_formar_skyline");

    static void draw(String move, MagicMesh m, float t) {
        switch (move.substring("party_formar_".length())) {
            case "piercing_light" -> pierce(m, t);
            case "far_sight" -> sight(m, t);
            case "lightstep" -> step(m, t);
            case "fire_dragon_shot" -> dragon(m, t);
            case "hard_shot" -> hard(m, t);
            case "falcon_mark" -> falcon(m, t);
            case "evasive_roll" -> roll(m, t);
            case "gale_barrage" -> barrage(m, t);
            case "clear_mirror" -> mirror(m, t);
            case "falling_star" -> falling(m, t);
            case "skyline" -> skyline(m, t);
            default -> { }
        }
    }

    private static final int SUNA = 0xFFFFF0B0, GILTA = 0xFFFFC040, SKYA = 0xFF78C8FF, SKYD = 0xFF2870E0, WIND = 0xFFB8FFD8, LEAFD = 0xFF30A860, FIREA = 0xFFFF6820, FIREY = 0xFFFFC850, FIRED = 0xFFB82008, STEELA = 0xFFD8E4F0, PALEA = 0xFFFFFCF0;

    /** The bow of light drawn in front of the archer, and the flash when the string is loosed. */
    private static void bow(MagicMesh m, float t, int col, int pale) {
        float draw = 1 - smooth((t - 3) / 4);
        if (draw > 0.02f) {
            for (int q = 0; q <= 16; q++) { float f = q / 16f, a = -1.25f + 2.5f * f; m.point(0, 1.35f + 1.0f * sin(a), 0.9f + 0.45f * cos(a), 0.14f * (float) Math.sin(3.1416f * f) * draw + 0.02f, alpha(blend(pale, col, Math.abs(2 * f - 1)), draw)); }
            m.ribbon(RIBBON, true, 1f, -t * 0.1f);
            float pull = 0.45f * clamp(t / 3);
            for (int s = -1; s <= 1; s += 2) { m.point(0, 1.35f + 0.95f * s, 0.9f + 0.45f * cos(1.25f), 0.025f, alpha(pale, draw)); m.point(0, 1.35f, 1.05f - pull, 0.025f, alpha(pale, draw)); m.ribbon(SOFT, true, 1f, 0); }
            m.sprite(SPARK, true, 0, 1.35f, 1.5f, 1.1f * clamp(t / 3) * draw, t * 0.2f, alpha(pale, draw));
        }
        float a = (t - 2) / 7; if (a >= 0 && a < 1) m.wave(0, 1.35f, 1.5f, 0, 0, 1, 1.8f, a, col);
    }

    /** One arrow of light in flight: a bright head, a long tail, rings left in the air. */
    private static void arrow(MagicMesh m, float t, float x, float start, float size, int col, int pale) {
        float q = (t - start) / 7;
        if (q < 0 || q > 1.6f) return;
        float z = 1.4f + 11 * clamp(q), fade = 1 - clamp((q - 1) / 0.6f), back = Math.min(z - 1.2f, 6f);
        for (int i = 0; i <= 10; i++) { float f = i / 10f; m.point(x, 1.35f, z - back * (1 - f), 0.24f * size * f, alpha(blend(col, pale, f), fade * f)); }
        m.ribbon(STREAK, true, 1f, -t * 0.2f);
        if (q <= 1) { m.streak(STREAK, true, x, 1.35f, z - 0.3f, 0, 0, 1.0f * size, 0.14f * size, alpha(col, 1), alpha(PALEA, 1)); m.halo(x, 1.35f, z, 0.1f * size, 0.8f * size, alpha(col, 0.9f)); m.sprite(SPARK, true, x, 1.35f, z, 0.9f * size, t * 0.3f, pale); }
        for (int k = 1; k <= 3; k++) { float zz = 1.4f + 2.8f * k, age = (t - start - (zz - 1.4f) * 7 / 11) / 7; if (age > 0 && age < 1) m.wave(x, 1.35f, zz, 0, 0, 1, 1.1f * size + 0.3f * k, age, col); }
    }

    private static void pierce(MagicMesh m, float t) {
        circle(m, SIGIL_DAWN, 0, 0, 1.6f, t, 3, 4, 16, GILTA, SUNA);
        bow(m, t, GILTA, SUNA); arrow(m, t, 0, 2, 1.3f, GILTA, SUNA);
        float on = (float) Math.sin(3.1416f * clamp((t - 3) / 11));
        if (on > 0.02f) { for (int i = 0; i <= 10; i++) { float f = i / 10f; m.point(0, 1.35f, 1.3f + 11 * clamp((t - 2) / 6) * f, 0.2f * on, alpha(blend(GILTA, PALEA, f), on)); } m.ribbon(RIBBON, true, 3f, -t * 0.3f); }
        impact(m, 0, 12, (t - 9) / 7, 2.2f, SUNA, GILTA, 0xFFC07810, false);
    }

    private static void hard(MagicMesh m, float t) {
        circle(m, SIGIL_SEAL, 0, 0, 1.8f, t, 3, 4, 17, FIREA, STEELA);
        bow(m, t, FIREY, STEELA); arrow(m, t, 0, 2, 2.0f, FIREY, STEELA);
        float a = (t - 9) / 8;
        impact(m, 0, 12, a, 3.4f, STEELA, FIREA, FIRED, true);
        if (a >= 0 && a < 1) for (int s = -1; s <= 1; s += 2) slash(m, 0, 1.3f, 12.2f, 0.7071f, 0.7071f * s, 0, -0.7071f * s, 0.7071f, 0, 2.0f, 0.4f, clamp(a * 3 - 1), clamp(a * 3), FIREA, SUNA, 1 - a);
    }

    private static void dragon(MagicMesh m, float t) {
        circle(m, SIGIL_DRAGON, 0, 0, 2.2f, t, 3, 5, 21, FIRED, FIREY);
        bow(m, t, FIREA, FIREY);
        float z = 1.4f + 11 * clamp((t - 2) / 9), fade = 1 - clamp((t - 13) / 6);
        if (t >= 2 && fade > 0) {
            for (int k = 0; k < 3; k++) {                                          // the dragon's body: three coils of fire behind the head
                for (int i = 0; i <= 18; i++) { float f = i / 18f, zz = z - Math.min(z - 1.2f, 7f) * (1 - f), a = zz * 1.1f - t * 0.9f + TAU * k / 3, r = 0.55f * (1 - 0.6f * f); m.point(cos(a) * r, 1.35f + sin(a) * r, zz, (k == 0 ? 0.55f : 0.3f) * f * fade + 0.02f, alpha(blend(FIRED, k == 0 ? FIREY : FIREA, f), fade * (0.35f + 0.65f * f))); }
                m.ribbon(FLAME, true, 1.6f, -t * 0.12f + k * 0.3f);
            }
            m.halo(0, 1.35f, z, 0.5f, 1.9f, alpha(FIREA, fade)); m.sprite(SPARK, true, 0, 1.35f, z, 2.0f * fade, -t * 0.15f, FIREY);
            for (int s = -1; s <= 1; s += 2) {                                      // horns, jaws and eyes
                for (int i = 0; i <= 6; i++) { float f = i / 6f; m.point(s * (0.35f + 0.6f * f), 1.75f + 0.75f * f, z - 0.2f - 1.1f * f, 0.2f * (1 - f) * fade + 0.01f, alpha(blend(FIREY, FIRED, f), fade)); } m.ribbon(FLAME, true, 1f, -t * 0.1f);
                for (int i = 0; i <= 6; i++) { float f = i / 6f; m.point(s * 0.25f * (1 - f), 1.35f + s * (0.15f + 0.45f * f), z + 0.8f * f, 0.22f * (1 - f) * fade + 0.01f, alpha(blend(FIREY, FIREA, f), fade)); } m.ribbon(FLAME, true, 1f, -t * 0.1f);
                m.sprite(SPARK, true, s * 0.3f, 1.55f, z + 0.25f, 0.45f * fade, 0, alpha(PALEA, fade));
            }
        }
        impact(m, 0, 12, (t - 11) / 9, 3.2f, FIREY, FIREA, FIRED, true);
        float b = (t - 11) / 9; if (b >= 0 && b < 1) for (int i = 0; i < 7; i++) { float g = TAU * i / 7; aura(m, t + i * 3, cos(g) * 1.6f * ease(b), 0, 12 + sin(g) * 1.6f * ease(b), 0.4f, 2.6f * (1 - b), FIREY, FIREA, FIRED, 3, 1 - b); }
    }

    private static void barrage(MagicMesh m, float t) {
        circle(m, SIGIL_NATURE, 0, 0, 1.9f, t, 3, 4, 20, LEAFD, WIND);
        bow(m, t, LEAFD, WIND);
        for (int i = 0; i < 3; i++) {
            float x = (i - 1) * 0.55f;
            arrow(m, t, x, 2 + i * 2, 0.95f, LEAFD, WIND);
            float q = (t - 3 - i * 2) / 8;
            if (q > 0 && q < 1) for (int k = 0; k < 2; k++) { for (int j = 0; j <= 14; j++) { float f = j / 14f, zz = 1.4f + 11 * q * f, a = f * 12 - t * 0.9f + 3.1416f * k; m.point(x + cos(a) * 0.45f * f, 1.35f + sin(a) * 0.45f * f, zz, 0.09f * f * (1 - q), alpha(WIND, 1 - q)); } m.ribbon(STREAK, true, 2f, -t * 0.2f); }
            impact(m, x * 2, 12, (t - 9 - i * 2) / 6, 1.5f, WIND, LEAFD, 0xFF106030, false);
        }
    }

    private static void eye(MagicMesh m, float t, int col, int deep, int n) {
        float on = life(t, n, 7), open = ease(t / 8) * on;
        circle(m, SIGIL_HEAVEN, 0, 0, 1.9f, t, 6, 7, n, deep, col);
        for (int s = -1; s <= 1; s += 2) { for (int q = 0; q <= 14; q++) { float f = q / 14f, x = -1.3f + 2.6f * f; m.point(x * on, 2.75f + s * 0.55f * (float) Math.sin(3.1416f * f) * open, 0.8f, 0.11f * (float) Math.sin(3.1416f * f) + 0.02f, alpha(blend(col, PALEA, (float) Math.sin(3.1416f * f)), on)); } m.ribbon(RIBBON, true, 2f, -t * 0.07f * s); }
        m.sigil(SIGIL_DAWN, 0, 2.75f, 0.8f, 0, 0, 1, 0.45f * open, t * 0.12f, 0.02f, 1, 0, col, PALEA);
        m.halo(0, 2.75f, 0.8f, 0.12f, 1.1f, alpha(col, 0.8f * on)); m.sprite(SPARK, true, 0, 2.75f, 0.82f, 0.8f * open, 0, alpha(PALEA, on));
        for (int k = 0; k < 2; k++) { float a = (t - 3 - k * 10) / 20; if (a >= 0 && a < 1) m.wave(0, 0.15f, 0, 0, 1, 0, 14f, a, col); }
    }

    private static void sight(MagicMesh m, float t) { eye(m, t, SKYA, SKYD, 36); }

    private static void falcon(MagicMesh m, float t) {
        eye(m, t, GILTA, 0xFFA86008, 36);
        float on = life(t - 6, 30, 7);
        if (on <= 0.02f) return;
        float spin = t * 0.09f, shrink = 1 + 1.6f * (1 - ease((t - 6) / 8));
        m.sigil(SIGIL_SEAL, 0, 1.4f, 6, 0, 0, 1, 1.15f * shrink, spin, 0.06f, 1, 1 - on, FIREA, SUNA);
        for (int i = 0; i < 4; i++) { float a = TAU * i / 4 - spin, r = 1.5f * shrink; m.streak(STREAK, true, cos(a) * r, 1.4f + sin(a) * r, 6, -cos(a) * 0.8f, -sin(a) * 0.8f, 0, 0.16f, alpha(FIREA, on), alpha(PALEA, on)); }
    }

    /** A quick step: the archer arrives at the middle, the light of the path stays in front. */
    private static void trail(MagicMesh m, float t, int col, int deep, boolean roll) {
        float fade = 1 - clamp((t - 9) / 7);
        circle(m, roll ? SIGIL_NATURE : SIGIL_DAWN, 0, 0, 1.5f, t, 2, 5, 16, deep, col);
        if (fade <= 0.02f) return;
        for (int k = 0; k < 3; k++) {
            for (int q = 0; q <= 16; q++) { float f = q / 16f, z = 6f * (1 - f), a = roll ? z * 2.2f + TAU * k / 3 : TAU * k / 3, r = roll ? 0.6f : 0.35f; m.point(cos(a) * r, 1.1f + sin(a) * r, z, 0.2f * f * fade + 0.01f, alpha(blend(deep, k == 0 ? PALEA : col, f), fade * f)); }
            m.ribbon(STREAK, true, 1.5f, -t * 0.15f);
        }
        for (int i = 0, n = m.some(12, 6); i < n; i++) m.streak(STREAK, true, (rnd(i, 2) - 0.5f) * 1.4f, 0.3f + 1.7f * rnd(i, 3), 0.5f + 5.5f * rnd(i, 1), 0, 0, 1.6f * fade, 0.05f, alpha(col, 0), alpha(PALEA, fade));
        float a = t / 9; if (a < 1) { m.wave(0, 1.1f, 0, 0, 0, 1, 2.0f, a, col); m.wave(0, 1.1f, 5f, 0, 0, 1, 1.4f, a, deep); }
        m.sprite(SPARK, true, 0, 1.2f, 0, 1.8f * fade, t * 0.2f, alpha(col, fade));
    }

    private static void step(MagicMesh m, float t) { trail(m, t, SUNA, SKYD, false); }

    private static void roll(MagicMesh m, float t) { trail(m, t, WIND, LEAFD, true); }

    private static void mirror(MagicMesh m, float t) {
        float on = life(t, 36, 7), up = ease(t / 8) * on;
        circle(m, SIGIL_FROST, 0, 0, 2.0f, t, 6, 7, 36, SKYD, PALEA);
        for (int i = 0; i < 6; i++) {
            float a = TAU * i / 6 + t * 0.06f, x = cos(a) * 1.55f, z = sin(a) * 1.55f, y = 1.3f + 0.2f * sin(t * 0.2f + i), sx = -sin(a), sz = cos(a);
            for (int q = 0; q <= 8; q++) { float f = q / 8f; m.point(x, y - 0.75f * up + 1.5f * up * f, z, 0.34f * (float) Math.sin(3.1416f * f) + 0.02f, alpha(blend(SKYA, PALEA, f), 0.7f * on)); }
            m.blade(SOFT, true, 0, 0.6f, sx, 0, sz);
            for (int s = -1; s <= 1; s += 2) { for (int q = 0; q <= 8; q++) { float f = q / 8f, w = s * 0.34f * (float) Math.sin(3.1416f * f) * up; m.point(x + sx * w, y - 0.75f * up + 1.5f * up * f, z + sz * w, 0.04f, alpha(PALEA, on)); } m.ribbon(RIBBON, true, 1f, -t * 0.1f); }
        }
        m.shell(SOFT, true, 0, 1.2f, 0, 1.7f * up, t * 0.01f, alpha(SKYA, 0.25f * on), RIM);
        float a = (t - 2) / 16; if (a >= 0 && a < 1) m.wave(0, 0.2f, 0, 0, 1, 0, 4f, a, PALEA);
    }

    private static void falling(MagicMesh m, float t) {
        circle(m, SIGIL_DAWN, 0, 0, 1.8f, t, 3, 5, 22, GILTA, SUNA);
        if (t < 6) { bow(m, t, GILTA, SUNA); for (int q = 0; q <= 8; q++) { float f = q / 8f; m.point(0, 1.35f + 7 * clamp((t - 2) / 3) * f, 1.4f + 2 * clamp((t - 2) / 3) * f, 0.18f * f, alpha(SUNA, f)); } m.ribbon(STREAK, true, 1f, -t * 0.2f); }
        m.sigil(SIGIL_DAWN, 0, 11.5f, 8, 0, 1, 0.3f, 2.6f * ease((t - 2) / 5), t * 0.1f, 0.15f, clamp((t - 2) / 4), smooth((t - 12) / 6), GILTA, SUNA);
        float q = (float) Math.pow(clamp((t - 4) / 7), 1.6);
        if (t > 4 && t < 12) {
            float y = 12 * (1 - q) + 0.6f, z = 8 + 4 * q;
            for (int i = 0; i <= 12; i++) { float f = i / 12f; m.point(0, y + 5 * (1 - f) * q, z - 1.7f * (1 - f) * q, 0.65f * f, alpha(blend(GILTA, PALEA, f * f), f)); }
            m.ribbon(FLAME, true, 1.5f, -t * 0.2f);
            m.halo(0, y, z, 0.35f, 2.2f, alpha(GILTA, 1)); m.sprite(SPARK, true, 0, y, z, 2.6f, t * 0.25f, SUNA); m.sprite(SOFT, true, 0, y, z, 0.7f, 0, PALEA);
        }
        float a = (t - 11) / 11;
        impact(m, 0, 12, a, 5.0f, SUNA, GILTA, 0xFFD06010, true);
        if (a >= 0 && a < 1) pillar(m, t, 0, 0, 12, 0.9f * (1 - a), 9f, GILTA, PALEA, 1 - a);
    }

    private static void skyline(MagicMesh m, float t) {
        float on = life(t, 40, 8);
        circle(m, SIGIL_HEAVEN, 0, 0, 2.2f, t, 6, 8, 40, SKYD, SUNA);
        aura(m, t, 0, 0, 0, 0.8f, 2.8f, PALEA, SKYA, SKYD, 10, on);
        for (int side = -1; side <= 1; side += 2) for (int i = 0; i < 6; i++) { float span = ease(t / 10) * (2.3f - i * 0.24f); for (int q = 0; q <= 8; q++) { float f = q / 8f, d = f * span; m.point(side * (0.25f + d), 1.7f - i * 0.15f + (0.75f - i * 0.24f + 0.08f * sin(t * 0.25f + i)) * d * 0.75f - 0.3f * f * f, -0.45f, 0.2f * (1 - f) * on + 0.02f, alpha(blend(PALEA, i % 2 == 0 ? SKYA : SUNA, f), on * (1 - 0.3f * f))); } m.ribbon(FLAME, true, 1f, -t * 0.04f + i * 0.2f); }
        for (int k = 0; k < 3; k++) { float a = (t - k * 6) / 16; if (a >= 0 && a < 1) m.wave(0, 0.2f + k * 0.9f, 0, 0, 1, 0, 3.8f, a, SKYA); }
        motes(m, t, 0, 0, 1.4f, 4f, PALEA, SKYA, 18, 0.13f, 0.04f, on);
    }
}
