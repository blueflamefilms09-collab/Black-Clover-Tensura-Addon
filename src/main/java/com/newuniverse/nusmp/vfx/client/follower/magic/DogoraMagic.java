package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;
import static com.newuniverse.nusmp.vfx.client.follower.magic.PartyMagic.*;

/** Dogora's flowing magic: the arcs his axes leave, fire, broken ground, war auras. His axes, rocks and plates are the solid shapes underneath. */
final class DogoraMagic {
    private DogoraMagic() {}

    private static final int ORANGE = 0xFFFF7A18, AMBER = 0xFFFFC040, FLAMEC = 0xFFFF4A10, BLOOD = 0xFFE81828, DARKRED = 0xFF700810, ASH = 0xFF8A7A70, SKYW = 0xFFB8DCFF, BLUEW = 0xFF5A8CFF, SUN = 0xFFFFF4D0, GILT = 0xFFFFD060;

    static final java.util.Set<String> ALL = java.util.Set.of("party_dogora_might", "party_dogora_heavy_blow", "party_dogora_ground_cleave", "party_dogora_war_roar", "party_dogora_blast_break", "party_dogora_slaughter",
            "party_dogora_peerless_slash", "party_dogora_peerless_fire", "party_dogora_fighting_spirit", "party_dogora_shield_bash", "party_dogora_exploding_flame", "party_dogora_formation_breaker",
            "party_dogora_asura_double_hit", "party_dogora_molten_hide", "party_dogora_kagutsuchi", "party_dogora_dual_axes");

    static void draw(String move, MagicMesh m, float t) {
        switch (move.substring("party_dogora_".length())) {
            case "might" -> might(m, t);
            case "heavy_blow" -> heavy(m, t);
            case "ground_cleave" -> cleave(m, t);
            case "war_roar" -> roar(m, t);
            case "blast_break" -> blast(m, t);
            case "slaughter" -> slaughter(m, t);
            case "peerless_slash" -> peerless(m, t, SKYW, WHITE, false);
            case "peerless_fire" -> peerless(m, t, ORANGE, AMBER, true);
            case "fighting_spirit" -> spirit(m, t);
            case "shield_bash" -> bash(m, t);
            case "exploding_flame" -> exploding(m, t);
            case "formation_breaker" -> breaker(m, t);
            case "asura_double_hit" -> asura(m, t);
            case "molten_hide" -> hide(m, t);
            case "kagutsuchi" -> kagutsuchi(m, t);
            case "dual_axes" -> dual(m, t);
            default -> { }
        }
    }

    private static void might(MagicMesh m, float t) {
        float on = life(t, 30, 7);
        circle(m, SIGIL_DRAGON, 0, 0, 2.0f, t, 6, 7, 30, FLAMEC, AMBER);
        aura(m, t, 0, 0, 0, 0.85f, 3.4f, HOT, ORANGE, RED, 16, on);
        for (int k = 0; k < 3; k++) m.wave(0, 0.2f + 0.8f * k, 0, 0, 1, 0, 1.6f, frac(t * 0.07f + k / 3f), AMBER);
        pillar(m, t, 0, 0, 0, 0.55f, 4.5f, ORANGE, PALE, 0.5f * on);
        motes(m, t, 0, 0, 1.3f, 3.4f, HOT, ORANGE, 20, 0.14f, 0.05f, on);
    }

    private static void heavy(MagicMesh m, float t) {
        float swing = (float) Math.pow(clamp((t - 2) / 6), 1.7);
        slash(m, 0, 1.7f, 1.0f, 0, 1, 0, 0, 0, 1, 3.3f, 1.0f, -0.5f + 2.2f * Math.max(0, swing - 0.55f), -0.5f + 2.2f * swing, ORANGE, AMBER, 1 - smooth((t - 9) / 4));
        impact(m, 0, 3.5f, (t - 8) / 10, 2.8f, HOT, ORANGE, RED, true);
    }

    private static void cleave(MagicMesh m, float t) {
        float front = 1 + 11 * ease((t - 2) / 9), fade = 1 - smooth((t - 16) / 7);
        if (t < 2 || fade <= 0) return;
        for (int o = 0; o < 3; o++) {                                             // the burning seam the blow runs along
            for (int q = 0; q <= 16; q++) { float f = q / 16f, z = mix(0.8f, front, f); m.point((rnd(q, 3) - 0.5f) * 0.5f, 0.09f + 0.02f * o, z, o == 0 ? 0.9f : o == 1 ? 0.32f : 0.09f, alpha(o == 0 ? FLAMEC : o == 1 ? ORANGE : SUN, fade * (o == 0 ? 0.6f : 1) * (0.35f + 0.65f * f))); }
            m.blade(o == 0 ? SOFT : o == 1 ? FLAME : RIBBON, true, o == 0 ? 0 : 6, o == 0 ? 0.5f : -t * 0.1f, 1, 0, 0);
        }
        m.sign(CRACK, true, 0, 0.06f, front - 2, 0, 1, 0, 2.2f, 0.7f, alpha(ORANGE, fade));
        for (int i = 0; i < 12; i++) { float z = 1.2f + i; if (z > front) break; float age = clamp((front - z) / 4); aura(m, t + i * 3, 0, 0, z, 0.3f, 1.7f * (float) Math.sin(3.1416f * Math.min(1, age + 0.15f)) * fade, HOT, ORANGE, RED, 3, fade); }
        if (t < 13) { slash(m, 0, 1.0f, front - 1.4f, 0, 1, 0, 0, 0, 1, 1.7f, 0.8f, -0.5f, 2.0f, ORANGE, AMBER, 1 - smooth((t - 10) / 3)); m.light(0, 0.6f, front, 1.8f, ORANGE, 0.7f); }
        impact(m, 0, front, (t - 10) / 10, 2.0f, HOT, ORANGE, RED, true);
    }

    private static void roar(MagicMesh m, float t) {
        float on = life(t, 24, 7);
        circle(m, SIGIL_DRAGON, 0, 0, 2.2f, t, 4, 7, 24, BLOOD, ORANGE);
        for (int k = 0; k < 4; k++) { float a = (t - 1 - k * 2.5f) / 11; if (a >= 0 && a < 1) { m.wave(0, 0.15f + 0.1f * k, 0, 0, 1, 0, 7.5f, a, k % 2 == 0 ? BLOOD : ORANGE); m.wave(0, 1.6f, 0, 0, 0, 1, 3.6f, a, FLAMEC); } }
        for (int i = 0, n = m.some(18, 10); i < n; i++) { float a = TAU * i / n, r = 1 + 3.8f * ease(t / 8); m.streak(FLAME, true, cos(a) * r, 1.4f + 0.5f * sin(i * 3), sin(a) * r, cos(a) * 1.6f * on, 0.3f * on, sin(a) * 1.6f * on, 0.22f * on, alpha(BLOOD, 0), alpha(i % 2 == 0 ? BLOOD : AMBER, on)); }
        aura(m, t, 0, 0, 0, 0.8f, 3f, AMBER, BLOOD, DARKRED, 12, on);
        m.light(0, 1.6f, 0, 2.6f * on, BLOOD, 0.7f * on);
    }

    private static void blast(MagicMesh m, float t) {
        impact(m, 0, 0, (t - 3) / 14, 4.6f, HOT, ORANGE, RED, true);
        float a = (t - 3) / 14;
        if (a < 0 || a >= 1) return;
        m.wave(0, 0.3f, 0, 0, 1, 0, 8f, clamp(a * 1.4f), ASH);
        for (int i = 0, n = m.some(14, 8); i < n; i++) { float g = i * 2.4f, r = 5 * ease(a) * (0.6f + 0.4f * rnd(i, 4)); m.sprite(SMOKE, false, cos(g) * r, 0.5f + 1.5f * a * rnd(i, 5), sin(g) * r, 0.6f + a, g + a, alpha(0xFF6A5848, 0.75f * (1 - a))); }
    }

    private static void slaughter(MagicMesh m, float t) {
        for (int k = 0; k < 5; k++) {
            float a = (t - 1 - k * 2.2f) / 5.5f;
            if (a < 0 || a >= 1) continue;
            float roll = k == 0 ? -0.9f : k == 1 ? 0.9f : k == 2 ? -0.3f : k == 3 ? 0.4f : 1.5f;
            slash(m, 0, 1.2f, 3.2f, cos(roll), sin(roll), 0, -sin(roll) * 0.6f, cos(roll) * 0.6f, 0.8f, 1.9f + 0.12f * k, 0.75f, -0.3f + 2.0f * Math.max(0, a - 0.4f), 0.4f + 2.9f * ease(a * 1.5f), BLOOD, k == 4 ? AMBER : WHITE, 1 - a * a);
            sparks(m, 0, 1.2f, 3.4f, a, 2.2f, WHITE, BLOOD, 14, k + 7);
        }
        float e = (t - 10) / 8;
        if (e >= 0 && e < 1) { m.wave(0, 1.2f, 3.2f, 0, 0, 1, 3f, e, BLOOD); m.sprite(SPARK, true, 0, 1.2f, 3.2f, 4f * (1 - e), e, alpha(PALE, 1 - e)); m.light(0, 1.2f, 3.2f, 2.5f * (1 - e) + 0.2f, BLOOD, 1 - e); }
    }

    private static void peerless(MagicMesh m, float t, int col, int edge, boolean fire) {
        float a = clamp((t - 2) / 8), fade = 1 - smooth((t - 11) / 5);
        if (t < 2) return;
        float to = -0.6f + TAU * Math.min(1, a * 1.25f + 0.02f), from = -0.6f + Math.max(0, a * 1.3f - 0.75f) * TAU;
        slash(m, 0, 1.15f, 0, 1, 0, 0, 0, 0, 1, 4.2f, 1.5f, from, to, col, edge, fade);
        slash(m, 0, 1.5f, 0, 1, 0, 0, 0, 0, 1, 3.2f, 0.55f, from, to, edge, WHITE, fade);
        slash(m, 0, 0.8f, 0, 1, 0, 0, 0, 0, 1, 4.9f, 0.3f, from, to, col, edge, fade * 0.8f);
        float b = (t - 8) / 9;
        if (b >= 0 && b < 1) { m.wave(0, 1.15f, 0, 0, 1, 0, 8f, b, edge); m.sign(SOFT, true, 0, 0.05f, 0, 0, 1, 0, 5f, 0, alpha(col, 0.5f * (1 - b))); }
        circle(m, fire ? SIGIL_DRAGON : SIGIL_STORM, 0, 0, 2.0f, t, 4, 6, 18, col, edge);
        if (fire) aura(m, t, 0, 0, 0, 4.0f, 2.2f, HOT, ORANGE, RED, 30, a * fade);
        sparks(m, 0, 1.2f, 0, (t - 6) / 12, 6f, WHITE, col, 30, 33);
    }

    private static void spirit(MagicMesh m, float t) {
        float on = life(t, 44, 8);
        circle(m, SIGIL_THORN, 0, 0, 2.3f, t, 7, 8, 44, BLOOD, AMBER);
        aura(m, t, 0, 0, 0, 0.8f, 3.0f, AMBER, BLOOD, DARKRED, 16, on);
        for (int k = 0; k < 2; k++) {                                              // two red ribbons of spirit climb round him
            for (int q = 0; q <= 18; q++) { float f = q / 18f, a = f * 8 - t * 0.3f + 3.1416f * k, r = 1.35f - 0.4f * f; m.point(cos(a) * r, 0.2f + 3.0f * f, sin(a) * r, 0.04f + 0.16f * (float) Math.sin(3.1416f * f), alpha(blend(BLOOD, AMBER, f), on)); }
            m.ribbon(FLAME, true, 2f, -t * 0.1f);
        }
        motes(m, t, 0, 0, 1.5f, 3.2f, AMBER, BLOOD, 18, 0.13f, 0.045f, on);
        m.halo(0, 1.3f, 0, 0.7f, 2.2f, alpha(BLOOD, 0.4f * on));
    }

    private static void bash(MagicMesh m, float t) {
        float z = 1.0f + 2.2f * ease(t / 5), on = 1 - smooth((t - 9) / 4);
        m.sigil(SIGIL_SEAL, 0, 1.3f, z + 0.15f, 0, 0, 1, 1.5f, t * 0.1f, 0.12f, clamp(t / 3), smooth((t - 9) / 5), GILT, SUN);
        for (int i = 0, n = m.some(10, 6); i < n; i++) m.streak(STREAK, true, (rnd(i, 1) - 0.5f) * 2f, 1.3f + (rnd(i, 2) - 0.5f) * 2f, z - 2.2f, 0, 0, 1.8f, 0.07f, alpha(SKYW, 0), alpha(WHITE, on));
        float b = (t - 5) / 9;
        if (b >= 0 && b < 1) { m.wave(0, 1.3f, 3.5f, 0, 0, 1, 3.2f, b, WHITE); m.wave(0, 1.3f, 3.6f, 0, 0, 1, 2.0f, clamp(b * 1.5f), GILT); m.sprite(SPARK, true, 0, 1.3f, 3.5f, 4f * (1 - b), b * 0.5f, alpha(WHITE, 1 - b)); m.light(0, 1.3f, 3.5f, 2.6f * (1 - b) + 0.2f, GILT, 0.8f * (1 - b)); sparks(m, 0, 1.3f, 3.5f, b, 3.4f, WHITE, GILT, 24, 41); }
    }

    private static void exploding(MagicMesh m, float t) {
        float fall = (float) Math.pow(clamp(t / 8), 2);
        circle(m, SIGIL_DRAGON, 0, 0, 5.5f, t, 7, 8, 24, FLAMEC, AMBER);
        if (t < 10) { float y = 8 - 8 * fall; for (int o = 0; o < 2; o++) { for (int q = 0; q <= 10; q++) { float f = q / 10f; m.point(0, y + 6 * (1 - f) * fall + 0.5f, -0.3f + 0.6f * fall, (o == 0 ? 1.3f : 0.5f) * (0.1f + 0.9f * f), alpha(o == 0 ? FLAMEC : AMBER, f)); } m.ribbon(FLAME, true, 2f, -t * 0.2f + o * 0.3f); } m.halo(0, y + 0.8f, 0.2f, 0.8f, 3f, alpha(ORANGE, 0.8f)); }
        float a = (t - 8) / 15;
        if (a < 0 || a >= 1) return;
        impact(m, 0, 0, a, 5.0f, HOT, ORANGE, RED, true);
        aura(m, t, 0, 0, 0, 1.2f + 2.6f * ease(a), 6.5f * (float) Math.sin(3.1416f * clamp(a * 0.85f + 0.12f)), HOT, ORANGE, RED, 20, 1 - a * a);
        aura(m, t + 5, 0, 0, 0, 4.8f * (0.4f + ease(a)), 3f * (1 - a), AMBER, FLAMEC, DARKRED, 26, 1 - a);
        pillar(m, t, 0, 0, 0, 1.3f * (1 - a) + 0.1f, 9f, ORANGE, AMBER, 1 - a);
    }

    private static void breaker(MagicMesh m, float t) {
        float a = clamp((t - 2) / 16);
        circle(m, SIGIL_DRAGON, 0, 0, 3.0f, t, 4, 8, 20, ORANGE, AMBER);
        if (a <= 0 || a >= 1) return;
        float left = 1 - a;
        m.sign(CRACK, true, 0, 0.08f, 0, 0, 1, 0, 8f * ease(a * 1.8f), 1.2f, alpha(AMBER, left * 1.5f)); m.sign(CRACK, true, 0, 0.09f, 0, 0, 1, 0, 6f * ease(a * 1.8f), 3.1f, alpha(FLAMEC, left * 1.5f));
        for (int k = 0; k < 3; k++) { float q = clamp(a * 1.3f - k * 0.15f); if (q > 0) m.wave(0, 0.2f + 0.3f * k, 0, 0, 1, 0, 9.5f, q, k == 0 ? ORANGE : k == 1 ? HOT : ASH); }
        aura(m, t, 0, 0, 0, 1 + 6.5f * ease(a), 1.8f * (float) Math.sin(3.1416f * a), HOT, ORANGE, RED, 34, left);
        for (int i = 0, n = m.some(12, 7); i < n; i++) { float g = i * 2.4f, r = 7 * ease(a); m.sprite(SMOKE, false, cos(g) * r, 0.6f + a, sin(g) * r, 0.7f + a, g + a, alpha(0xFF5A4438, 0.7f * left)); }
        m.light(0, 0.8f, 0, 4f * left + 0.2f, ORANGE, 0.8f * left);
    }

    private static void asura(MagicMesh m, float t) {
        for (int k = 0; k < 2; k++) {
            float a = (t - (k == 0 ? 2 : 7)) / 9, roll = k == 0 ? -0.75f : 0.75f + 3.1416f;
            if (a < 0 || a >= 1) continue;
            float on = 1 - a * a, from = 0.1f + 1.8f * Math.max(0, a - 0.5f), to = 0.3f + 2.8f * ease(a * 1.8f);
            slash(m, 0, 0.8f, 4, cos(roll), sin(roll), 0, -sin(roll), cos(roll), 0.35f, 3.1f, 1.2f, from, to, k == 0 ? ORANGE : BLOOD, AMBER, on);
            slash(m, 0, 0.8f, 4, cos(roll), sin(roll), 0, -sin(roll), cos(roll), 0.35f, 3.9f, 0.35f, from, to, DARKRED, BLOOD, on);
            sparks(m, 0, 1.4f, 4, a, 3.4f, WHITE, ORANGE, 22, 50 + k);
            m.wave(0, 1.4f, 4, 0, 0, 1, 3.2f, a, AMBER); m.light(0, 1.4f, 4, 2.4f * on + 0.2f, ORANGE, 0.7f * on);
        }
        impact(m, 0, 4, (t - 14) / 9, 2.6f, HOT, ORANGE, RED, true);
    }

    private static void hide(MagicMesh m, float t) {
        float on = life(t, 44, 8);
        circle(m, SIGIL_DRAGON, 0, 0, 2.0f, t, 7, 8, 44, FLAMEC, AMBER);
        for (int k = 0; k < 3; k++) {                                              // lava running between the plates
            m.ring(-0.22f, 1.02f, alpha(FLAMEC, 0)); m.ring(0, 1.05f, alpha(k == 1 ? AMBER : ORANGE, 0.85f * on)); m.ring(0.22f, 1.02f, alpha(FLAMEC, 0));
            m.turned(FLAME, true, 0, 0.45f + 0.7f * k, 0, 0, 1, 0, 20, 4, 1f, t * 0.02f, t * 0.03f * (k % 2 == 0 ? 1 : -1), 0, EVEN);
        }
        aura(m, t, 0, 0, 0, 1.15f, 1.6f, HOT, FLAMEC, DARKRED, 12, 0.8f * on);
        motes(m, t, 0, 0, 1.4f, 3f, AMBER, FLAMEC, 16, 0.11f, 0.035f, on);
    }

    private static void kagutsuchi(MagicMesh m, float t) {
        float on = life(t, 40, 8);
        circle(m, SIGIL_DAWN, 0, 0, 3.0f, t, 8, 8, 40, GILT, SUN);
        m.sigil(SIGIL_HEAVEN, 0, 3.0f, 0, 0, 1, 0, 1.3f, -t * 0.08f, 0.2f, clamp(t / 8), smooth((t - 32) / 8), GILT, SUN);
        pillar(m, t, 0, 0, 0, 1.05f, 8f, GILT, SUN, 0.8f * on);
        aura(m, t * 1.3f, 0, 0, 0, 0.8f, 4.4f, WHITE, AMBER, ORANGE, 16, on);
        aura(m, t, 0, 0, 0, 1.5f, 2.2f, SUN, ORANGE, RED, 14, 0.8f * on);
        motes(m, t, 0, 0, 2.0f, 4.5f, SUN, GILT, 26, 0.16f, 0.05f, on);
    }

    private static void dual(MagicMesh m, float t) {
        float on = life(t, 30, 7);
        circle(m, SIGIL_DRAGON, 0, 0, 2.0f, t, 6, 7, 30, ORANGE, AMBER);
        for (int i = 0; i < 2; i++) {
            float a = 3.1416f * i + t * 0.28f * (1 - 0.5f * ease(t / 16));
            slash(m, 0, 1.9f, 0, 1, 0, 0, 0, 0, 1, 1.6f, 0.55f, a - 2.4f, a, i == 0 ? ORANGE : SKYW, WHITE, on);
            aura(m, t + i * 9, cos(a) * 1.5f, 0.3f, sin(a) * 1.5f, 0.25f, 1.6f, i == 0 ? HOT : WHITE, i == 0 ? ORANGE : SKYW, i == 0 ? RED : BLUEW, 5, on);
        }
        m.halo(0, 1.4f, 0, 0.6f, 1.8f, alpha(ORANGE, 0.35f * on));
    }
}
