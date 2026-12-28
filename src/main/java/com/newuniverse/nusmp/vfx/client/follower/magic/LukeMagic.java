package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;
import static com.newuniverse.nusmp.vfx.client.follower.magic.PartyMagic.*;

/** Luke's flowing magic: the curse keeper. Violet and acid curses, black smoke, red seals, and the yin-yang. */
final class LukeMagic {
    private LukeMagic() {}

    static final java.util.Set<String> ALL = java.util.Set.of("party_luke_hunger_aura", "party_luke_ravenous_bite", "party_luke_fading_light", "party_luke_acid_spit", "party_luke_poison_cloud", "party_luke_hex_mark", "party_luke_spirit_ward", "party_luke_yin_yang", "party_luke_spirit_wall", "party_luke_swamp_wave", "party_luke_killing_seal");

    static void draw(String move, MagicMesh m, float t) {
        switch (move.substring("party_luke_".length())) {
            case "hunger_aura" -> hunger(m, t);
            case "ravenous_bite" -> bite(m, t);
            case "fading_light" -> fade(m, t);
            case "acid_spit" -> spit(m, t);
            case "poison_cloud" -> cloud(m, t);
            case "hex_mark" -> hex(m, t);
            case "spirit_ward" -> ward(m, t);
            case "yin_yang" -> yinyang(m, t);
            case "spirit_wall" -> wall(m, t);
            case "swamp_wave" -> swamp(m, t);
            case "killing_seal" -> seal(m, t);
            default -> { }
        }
    }

    private static final int CURSE = 0xFFA040F0, CURSEP = 0xFFF0D0FF, CURSED = 0xFF4A1488, PITCH = 0xFF120420, VENOM = 0xFF9CF030, VENOMD = 0xFF3C8010, VENOMP = 0xFFE8FFB0, BLOOD = 0xFFE81830, BLOODD = 0xFF700818, BONE = 0xFFFFF4E0, INK = 0xFFFF8070;

    private static void murk(MagicMesh m, float t, float x, float y, float z, float r, int n, int col, float on) {
        for (int i = 0, c = m.some(n, n / 2); i < c; i++) { float g = TAU * rnd(i, 1) + t * 0.03f, d = r * (float) Math.sqrt(rnd(i, 2)); m.sprite(SMOKE, false, x + cos(g) * d, y + 0.8f * rnd(i, 3) + 0.15f * sin(t * 0.2f + i), z + sin(g) * d, 0.4f + 0.5f * rnd(i, 4), g, alpha(col, 0.8f * on)); }
    }

    private static void hunger(MagicMesh m, float t) {
        float on = life(t, 36, 8);
        circle(m, SIGIL_VOID, 0, 0, 3.0f, t, 6, 8, 36, CURSED, CURSE);
        for (int i = 0, n = m.some(14, 8); i < n; i++) {                            // streams of life dragged inward
            float a = TAU * i / n;
            for (int k = 0; k <= 14; k++) { float f = k / 14f, r = 7 - 6 * f, g = a + f * 1.6f + t * 0.05f; m.point(cos(g) * r, 0.4f + 1.9f * f * f, sin(g) * r, 0.03f + 0.17f * (float) Math.sin(3.1416f * f), alpha(blend(CURSED, i % 2 == 0 ? CURSEP : CURSE, f), on * f)); }
            m.ribbon(STREAK, true, 1.5f, -t * 0.14f - i * 0.3f);
        }
        murk(m, t, 0, 2.2f, 0, 0.5f, 6, PITCH, on); m.halo(0, 2.6f, 0, 0.45f, 1.5f, alpha(CURSE, on)); m.sigil(SIGIL_VOID, 0, 2.6f, 0, 0, 0, 1, 0.7f * on, -t * 0.2f, 0.02f, 1, 0, CURSE, CURSEP);
        for (int k = 0; k < 3; k++) { float a = 1 - (t - k * 8) / 18; if (a > 0 && a < 1) m.wave(0, 0.15f, 0, 0, 1, 0, 9f, a, CURSE); }
    }

    private static void bite(MagicMesh m, float t) {
        float shut = ease(t / 6), on = 1 - clamp((t - 9) / 5);
        circle(m, SIGIL_VOID, 0, 3, 1.6f, t, 2, 5, 15, BLOODD, BLOOD);
        murk(m, t, 0, 0.8f, 3, 0.9f, 8, PITCH, on);
        for (int s = -1; s <= 1; s += 2) {                                          // two jaws of curse light close on the foe
            float y = 1.3f + s * (1.3f - 1.05f * shut);
            for (int k = 0; k <= 12; k++) { float f = k / 12f, x = -1.4f + 2.8f * f; m.point(x, y + s * 0.6f * (float) Math.sin(3.1416f * f), 3, 0.22f * (float) Math.sin(3.1416f * f) * on + 0.03f, alpha(blend(CURSE, BLOOD, (float) Math.sin(3.1416f * f)), on)); }
            m.ribbon(FLAME, true, 1.5f, -t * 0.1f * s);
            for (int i = 0; i < 5; i++) { float x = -0.9f + 0.45f * i, p = (x + 1.4f) / 2.8f, root = y + s * 0.6f * (float) Math.sin(3.1416f * p), len = (i == 0 || i == 4 ? 0.5f : 0.32f); m.streak(STREAK, true, x, root, 3.05f, 0, -s * len, 0, 0.07f * on, alpha(CURSE, on), alpha(BONE, on)); }
        }
        float a = (t - 6) / 8;
        if (a >= 0 && a < 1) { m.wave(0, 1.3f, 3, 0, 0, 1, 2.4f, a, BLOOD); sparks(m, 0, 1.3f, 3, a, 2.4f, BONE, BLOOD, 22, 73); }
        for (int i = 0; i < 6; i++) { float q = (t - 6 - i) / 9; if (q <= 0 || q >= 1) continue; for (int k = 0; k <= 6; k++) { float f = k / 6f, p = Math.max(0, q - 0.25f * (1 - f)); m.point(sin(p * 6 + i) * 0.5f, 1.3f - 0.1f * p + 0.4f * (float) Math.sin(3.1416f * p), 3 * (1 - p), 0.1f * f, alpha(blend(CURSED, BLOOD, f), f)); } m.ribbon(STREAK, true, 1f, -t * 0.2f); }
    }

    private static void fade(MagicMesh m, float t) {
        float on = life(t, 30, 8), r = 8 * ease(t / 10);
        circle(m, SIGIL_VOID, 0, 0, 3.2f, t, 5, 7, 30, PITCH, CURSED);
        for (int i = 0, n = m.some(16, 10); i < n; i++) { float g = TAU * i / n + t * 0.02f; for (int k = 0; k <= 8; k++) { float f = k / 8f; m.point(cos(g + 0.25f * (1 - f)) * r * f, 0.6f + 0.9f * f, sin(g + 0.25f * (1 - f)) * r * f, 0.55f * f * on + 0.02f, alpha(PITCH, 0.85f * f * on)); } m.ribbon(FLAME, false, 1.5f, -t * 0.08f); }
        murk(m, t, 0, 0.6f, 0, r * 0.8f, 18, PITCH, on);
        m.sigil(SIGIL_MOON, 0, 2.8f, 0, 0, 0, 1, 1.5f * ease(t / 8), t * 0.04f, 0.05f, 1, smooth((t - 23) / 7), CURSE, CURSEP); m.halo(0, 2.8f, 0, 0.75f, 1.7f, alpha(CURSE, on));
        float a = (t - 4) / 20; if (a >= 0 && a < 1) m.wave(0, 0.15f, 0, 0, 1, 0, 11f, a, CURSED);
    }

    private static void spit(MagicMesh m, float t) {
        circle(m, SIGIL_THORN, 0, 0, 1.8f, t, 3, 4, 19, VENOMD, VENOM);
        float q = clamp((t - 2) / 8);
        if (t >= 2 && t < 10) {
            for (int k = 0; k <= 12; k++) { float f = k / 12f, p = Math.max(0, q - 0.45f * (1 - f)); m.point(0.12f * sin(p * 14) * (1 - f), 1.35f + 0.5f * (float) Math.sin(3.1416f * p), 1 + 11 * p, 0.42f * f + 0.02f, alpha(blend(VENOMD, VENOMP, f * f), f)); }
            m.ribbon(FLAME, true, 1.4f, -t * 0.15f);
            float y = 1.35f + 0.5f * (float) Math.sin(3.1416f * q), z = 1 + 11 * q;
            m.halo(0, y, z, 0.2f, 1.0f, alpha(VENOM, 1)); m.sprite(SOFT, true, 0, y, z, 0.4f, 0, VENOMP);
        }
        float a = (t - 10) / 9;
        impact(m, 0, 12, a, 2.6f, VENOMP, VENOM, VENOMD, false);
        if (a >= 0 && a < 1) { m.ring(0, 2.0f * ease(a), alpha(VENOM, 0.7f * (1 - a))); m.ring(1.0f, 1.6f * ease(a), alpha(VENOMD, 0)); m.turned(AURORA, true, 0, 0, 12, 0, 1, 0, 18, 2, 1f, -t * 0.05f, 0, 0, EVEN); }
    }

    private static void cloud(MagicMesh m, float t) {
        float on = life(t, 40, 10), grow = ease(t / 10);
        circle(m, SIGIL_THORN, 0, 0, 6f * grow, t, 8, 10, 40, VENOMD, VENOM);
        for (int i = 0, n = m.some(34, 18); i < n; i++) { float g = TAU * rnd(i, 1) + t * 0.03f, r = 6 * (float) Math.sqrt(rnd(i, 2)) * grow; m.sprite(SMOKE, false, cos(g) * r, 0.6f + 1.2f * rnd(i, 3) + 0.2f * sin(t * 0.2f + i), sin(g) * r, 0.6f + 0.7f * rnd(i, 4), g + t * 0.02f * (i % 2 == 0 ? 1 : -1), alpha(i % 3 == 0 ? VENOM : i % 3 == 1 ? VENOMD : CURSED, 0.6f * on)); }
        for (int i = 0, n = m.some(22, 12); i < n; i++) { float g = TAU * rnd(i, 8) - t * 0.02f, r = 5.5f * (float) Math.sqrt(rnd(i, 9)) * grow; m.sprite(SOFT, true, cos(g) * r, 0.7f + 0.9f * rnd(i, 3), sin(g) * r, 0.7f + 0.8f * rnd(i, 4), 0, alpha(i % 4 == 0 ? CURSED : VENOMD, 0.5f * on)); }
        for (int i = 0, n = m.some(20, 10); i < n; i++) { float g = TAU * rnd(i, 5), r = 5 * rnd(i, 6) * grow, y = 2.4f * frac(t * 0.03f + rnd(i, 7)); m.halo(cos(g) * r, y, sin(g) * r, 0.07f, 0.18f, alpha(VENOM, on * (1 - y / 2.6f))); }
    }

    private static void hex(MagicMesh m, float t) {
        circle(m, SIGIL_VOID, 0, 0, 1.8f, t, 3, 5, 24, CURSED, CURSE);
        for (int i = 0; i < 3; i++) {
            float q = (t - 1 - i * 2) / 7;
            if (q <= 0 || q >= 1) continue;
            for (int k = 0; k <= 10; k++) { float f = k / 10f, p = Math.max(0, q - 0.4f * (1 - f)); m.point((i - 1) * 1.4f * (float) Math.sin(3.1416f * p), 1.35f + (i - 1) * (i - 1) * 0.3f * (float) Math.sin(3.1416f * p), 1 + 11 * p, 0.2f * f, alpha(blend(CURSED, CURSEP, f), f)); }
            m.ribbon(STREAK, true, 1.2f, -t * 0.2f);
        }
        float on = life(t - 9, 15, 5);
        if (on <= 0.02f) return;
        float shrink = 1 + 1.5f * (1 - ease((t - 9) / 5));
        m.sigil(SIGIL_VOID, 0, 1.3f, 12, 0, 0, 1, 1.5f * shrink, t * 0.25f, 0.05f, 1, 1 - on, CURSE, CURSEP); m.sigil(SIGIL_SEAL, 0, 0.1f, 12, 0, 1, 0, 1.6f, -t * 0.1f, 0.05f, 1, 1 - on, CURSED, CURSE);
        m.halo(0, 1.3f, 12, 0.5f, 2.0f, alpha(CURSE, 0.8f * on)); impact(m, 0, 12, (t - 9) / 9, 2.0f, CURSEP, CURSE, CURSED, false);
    }

    private static void chain(MagicMesh m, float t, float r, float y, float speed, int col, float on) {
        for (int k = 0; k <= 30; k++) { float a = TAU * k / 30 + t * speed; m.point(cos(a) * r, y + 0.12f * sin(a * 5 + t * 0.3f), sin(a) * r, 0.07f + 0.04f * sin(a * 9), alpha(col, on)); }
        m.ribbon(RIBBON, true, 4f, -t * 0.08f);
    }

    private static void ward(MagicMesh m, float t) {
        float on = life(t, 48, 8);
        circle(m, SIGIL_SEAL, 0, 0, 2.2f, t, 8, 8, 48, CURSED, BONE);
        chain(m, t, 1.5f * ease(t / 9), 1.2f, 0.07f, BLOOD, on); chain(m, t, 1.6f * ease(t / 9), 0.6f, -0.05f, CURSE, on * 0.8f);
        for (int i = 0; i < 6; i++) { float a = TAU * i / 6 + t * 0.07f, x = cos(a) * 1.5f, z = sin(a) * 1.5f, y = 1.2f + 0.25f * sin(t * 0.25f + i); m.halo(x, y, z, 0.2f, 0.9f, alpha(CURSE, 0.55f * on)); aura(m, t + i * 4, x, y - 0.7f, z, 0.2f, 1.5f, CURSEP, CURSE, CURSED, 3, 0.55f * on); }
        m.shell(SOFT, true, 0, 1.2f, 0, 1.75f * ease(t / 9), t * 0.01f, alpha(CURSE, 0.22f * on), RIM);
    }

    private static void yinyang(MagicMesh m, float t) {
        float on = life(t, 48, 8), r = 4.0f * ease(t / 10);
        circle(m, SIGIL_SEAL, 0, 0, r * 1.35f, t, 10, 8, 48, CURSED, BONE);
        for (int k = 0; k < 2; k++) {                                              // two energies chase each other round the rim, white and black
            for (int i = 0; i <= 24; i++) { float f = i / 24f, a = t * 0.08f + 3.1416f * k + f * 3.0f; m.point(cos(a) * r * 1.12f, 0.35f + 0.9f * (1 - f) * 0.4f, sin(a) * r * 1.12f, 0.45f * f * on + 0.02f, alpha(k == 0 ? BONE : PITCH, f * on)); }
            m.ribbon(FLAME, k == 0, 1.6f, -t * 0.12f);
            float a = t * 0.08f + 3.1416f * k + 3.0f; aura(m, t + k * 9, cos(a) * r * 1.12f, 0, sin(a) * r * 1.12f, 0.45f, 2.2f, k == 0 ? BONE : CURSE, k == 0 ? CURSEP : CURSED, PITCH, 5, on);
        }
        pillar(m, t, 0, 0, 0, 0.55f * on, 7f, CURSE, BONE, 0.7f * on);
        float a = (t - 8) / 16; if (a >= 0 && a < 1) { m.wave(0, 0.2f, 0, 0, 1, 0, 10f, a, BONE); m.wave(0, 0.5f, 0, 0, 1, 0, 8.5f, a, CURSE); }
        motes(m, t, 0, 0, 4f, 3.4f, BONE, CURSE, 26, 0.13f, 0.02f, on);
    }

    private static void wall(MagicMesh m, float t) {
        float on = life(t, 48, 8);
        circle(m, SIGIL_SEAL, 0, 0, 2.7f, t, 8, 8, 48, BLOODD, BONE);
        float up = ease(t / 9);
        chain(m, t, 1.95f, 0.12f, 0.04f, CURSE, on); chain(m, t, 1.95f, 1.1f * up, -0.05f, BLOOD, on); chain(m, t, 1.95f, 2.2f * up, 0.04f, CURSE, on);
        for (int i = 0; i < 8; i++) { float a = TAU * (i + 0.5f) / 8, x = cos(a) * 1.9f, z = sin(a) * 1.9f; for (int k = 0; k <= 6; k++) { float f = k / 6f; m.point(x, 2.6f * up * f, z, 0.5f * (1 - f * 0.5f), alpha(blend(CURSE, CURSED, f), on * 0.45f * (1 - f * 0.7f))); } m.blade(SOFT, true, 0, 0.5f, -sin(a), 0, cos(a)); }
        float q = (t - 2) / 14; if (q >= 0 && q < 1) m.wave(0, 0.15f, 0, 0, 1, 0, 5f, q, CURSE);
    }

    private static void swamp(MagicMesh m, float t) {
        float on = life(t, 24, 7);
        circle(m, SIGIL_THORN, 0, 0, 3.4f, t, 4, 7, 24, VENOMD, VENOM);
        for (int k = 0; k < 3; k++) {
            float q = (t - 2 - k * 3.5f) / 11;
            if (q < 0 || q >= 1) continue;
            float r = 1 + 8 * ease(q), h = 1.8f * (float) Math.sin(3.1416f * q);
            m.ring(0, r, alpha(VENOMD, 0.95f)); m.ring(h, r - 0.55f, alpha(k == 1 ? VENOMD : VENOM, 0.8f * (1 - q))); m.turned(FLAME, false, 0, 0, 0, 0, 1, 0, 34, 9, 1f, -t * 0.05f, k, 0.3f, EVEN);
            m.ring(h * 0.75f, r - 0.45f, alpha(VENOM, 0)); m.ring(h * 1.05f, r - 0.55f, alpha(VENOMP, 0.8f * (1 - q))); m.turned(STREAK, true, 0, 0, 0, 0, 1, 0, 34, 9, 1f, t * 0.04f, k, 0.3f, EVEN);
        }
        for (int i = 0, n = m.some(22, 12); i < n; i++) { float g = TAU * rnd(i, 1), r = 6 * rnd(i, 2) * ease(t / 9), y = 1.6f * frac(t * 0.05f + rnd(i, 3)); m.halo(cos(g) * r, y, sin(g) * r, 0.09f, 0.2f, alpha(VENOM, on * (1 - y / 1.8f))); }
    }

    private static void seal(MagicMesh m, float t) {
        float on = life(t, 24, 6);
        circle(m, SIGIL_VOID, 0, 0, 1.8f, t, 3, 5, 24, BLOODD, BLOOD);
        circle(m, SIGIL_SEAL, 0, 12, 2.6f, t, 4, 6, 24, BLOOD, BONE);
        for (int i = 0; i < 4; i++) {
            float a = TAU * i / 4 + 0.7854f, h = 4.0f - 2.8f * ease((t - i) / 6), x = cos(a) * 1.2f, z = 12 + sin(a) * 1.2f;
            for (int k = 0; k <= 6; k++) { float f = k / 6f; m.point(x, h + 2.4f * (1 - f), z, 0.2f * f * on, alpha(blend(BLOODD, INK, f), f)); } m.ribbon(FLAME, true, 1f, -t * 0.15f);
            if (t > 8) { for (int k = 0; k <= 8; k++) { float f = k / 8f; m.point(x * (1 - f), h + (1.2f - h) * f, z + (12 - z) * f, 0.07f, alpha(BLOOD, on)); } m.ribbon(RIBBON, true, 2f, -t * 0.2f); }
        }
        float b = (t - 10) / 9;
        impact(m, 0, 12, b, 3.0f, BONE, BLOOD, BLOODD, true);
        if (b >= 0 && b < 1) { slash(m, 0, 1.3f, 12, 0.7071f, 0.7071f, 0, -0.7071f, 0.7071f, 0, 2.2f, 0.5f, clamp(b * 3 - 1), clamp(b * 3), BLOOD, BONE, 1 - b); slash(m, 0, 1.3f, 12, 0.7071f, -0.7071f, 0, 0.7071f, 0.7071f, 0, 2.2f, 0.5f, clamp(b * 3 - 1), clamp(b * 3), BLOOD, BONE, 1 - b); pillar(m, t, 0, 0, 12, 0.6f * (1 - b), 7f, BLOOD, BONE, 1 - b); }
    }
}
