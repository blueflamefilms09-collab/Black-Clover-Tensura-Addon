package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;
import static com.newuniverse.nusmp.vfx.client.follower.magic.PartyMagic.*;

/** Krena's flowing magic: the Sword Saint. Clean white and gold cuts, rose Limit Break, light blades, dragon fire. Her swords are the solid shapes underneath. */
final class KrenaMagic {
    private KrenaMagic() {}

    private static final int ROSE = 0xFFFF6A88, CRIMSON = 0xFFE82030, DEEPR = 0xFF780818, GILT = 0xFFFFC840, CREAM = 0xFFFFF4D0, STEELB = 0xFFB8D8FF, BLUEW = 0xFF5A8CFF, MINTW = 0xFFC8FFE0, LEAFW = 0xFF48D890, ORANGE = 0xFFFF7A18, FIREC = 0xFFFF4A10, SKYW = 0xFFC0E4FF;

    static final java.util.Set<String> ALL = java.util.Set.of("party_krena_limit", "party_krena_limit_gold", "party_krena_slash", "party_krena_riposte", "party_krena_wind_step", "party_krena_true_slash",
            "party_krena_flying_sword", "party_krena_phoenix_break", "party_krena_healing_sword", "party_krena_overlord_sword", "party_krena_guard_break", "party_krena_dragon_aura", "party_krena_mount_dragon",
            "party_krena_super_charge", "party_krena_rider_dive", "party_krena_dimension_cut", "party_krena_karma_flight", "party_krena_wyrm_call");

    static void draw(String move, MagicMesh m, float t) {
        switch (move.substring("party_krena_".length())) {
            case "limit" -> limit(m, t, CRIMSON, ROSE, DEEPR);
            case "limit_gold" -> limit(m, t, GILT, CREAM, ORANGE);
            case "slash" -> slashOne(m, t);
            case "riposte" -> riposte(m, t);
            case "wind_step" -> step(m, t);
            case "true_slash" -> trueSlash(m, t);
            case "flying_sword" -> flying(m, t);
            case "phoenix_break" -> phoenix(m, t);
            case "healing_sword" -> healing(m, t);
            case "overlord_sword" -> overlord(m, t);
            case "guard_break" -> guard(m, t);
            case "dragon_aura" -> dragonAura(m, t);
            case "mount_dragon" -> mount(m, t);
            case "super_charge" -> charge(m, t);
            case "rider_dive" -> dive(m, t);
            case "dimension_cut" -> dimension(m, t);
            case "karma_flight" -> karma(m, t);
            case "wyrm_call" -> wyrm(m, t);
            default -> { }
        }
    }

    private static void limit(MagicMesh m, float t, int main, int pale, int dark) {
        float on = life(t, 30, 7);
        circle(m, SIGIL_HEAVEN, 0, 0, 2.0f, t, 5, 7, 30, main, pale);
        aura(m, t * 1.5f, 0, 0, 0, 0.8f, 3.6f, WHITE, main, dark, 18, on);
        pillar(m, t, 0, 0, 0, 0.6f, 5f, main, pale, 0.6f * on);
        for (int k = 0; k < 3; k++) {                                               // the chains on her limit burst
            float b = (t - 4 - k * 3) / 9, y = 0.6f + 0.55f * k;
            float r = b < 0 ? 0.75f : 0.75f + 2.2f * ease(b);
            if (b >= 1) continue;
            for (int q = 0; q <= 18; q++) { float a = TAU * q / 18 + t * 0.2f * (k % 2 == 0 ? 1 : -1); m.point(cos(a) * r, y, sin(a) * r, 0.12f, alpha(b < 0 ? STEELB : WHITE, b < 0 ? on : 1 - b)); }
            m.ribbon(CHAIN, true, 8, 0);
            if (b >= 0 && b < 0.4f) m.sprite(SPARK, true, 0, y, 0, 3f * (0.4f - b), b * 3, alpha(WHITE, 1 - b * 2.5f));
        }
        motes(m, t, 0, 0, 1.4f, 3.6f, pale, main, 22, 0.14f, 0.06f, on);
    }

    private static void cut(MagicMesh m, float a, float x, float y, float z, float roll, float tip, float r, float w, int col, int edge) {
        float on = 1 - a * a;
        slash(m, x, y, z, cos(roll), sin(roll), 0, -sin(roll) * tip, cos(roll) * tip, 1, r, w, -0.3f + 2.0f * Math.max(0, a - 0.45f), 0.3f + 2.7f * ease(a * 1.7f), col, edge, on);
    }

    private static void slashOne(MagicMesh m, float t) {
        float a = (t - 1) / 8;
        if (a >= 0 && a < 1) { cut(m, a, 0, 1.1f, 1.0f, 0.55f, -0.25f, 2.6f, 0.75f, STEELB, WHITE); }
        float b = (t - 4) / 7;
        if (b >= 0 && b < 1) { m.sprite(SPARK, true, 0, 1.2f, 3.6f, 3.2f * (1 - b), 0.55f, alpha(WHITE, 1 - b)); m.light(0, 1.2f, 3.6f, 1.6f * (1 - b) + 0.1f, BLUEW, 1 - b); sparks(m, 0, 1.2f, 3.6f, b, 2.2f, WHITE, STEELB, 18, 3); }
    }

    private static void riposte(MagicMesh m, float t) {
        float on = life(t, 30, 5);
        m.sigil(SIGIL_SEAL, 0, 1.25f, 1.3f, 0, 0, 1, 1.35f, t * 0.05f, 0.1f, clamp(t / 4), smooth((t - 25) / 5), STEELB, WHITE);
        m.sigil(SIGIL_HEAVEN, 0, 1.25f, 1.45f, 0, 0, 1, 0.7f, -t * 0.12f, 0.08f, clamp((t - 2) / 4), smooth((t - 25) / 5), BLUEW, SKYW);
        m.halo(0, 1.25f, 1.3f, 0.6f, 1.6f, alpha(BLUEW, 0.45f * on));
        float k = frac(t * 0.08f);
        m.sprite(SPARK, true, -1 + 2 * k, 1.25f + 0.8f - 1.6f * k, 1.25f, 1.1f * (float) Math.sin(3.1416f * k) * on, 0.785f, alpha(WHITE, on));
    }

    private static void step(MagicMesh m, float t) {
        float fade = 1 - smooth((t - 8) / 5), front = ease(t / 7);
        if (fade <= 0) return;
        for (int k = 0; k < 4; k++) {
            for (int q = 0; q <= 14; q++) { float f = q / 14f, z = -0.3f - 7f * front * (1 - f), a = z * 1.4f + TAU * k / 4 + t * 0.6f, r = 0.45f + 0.6f * (1 - f); m.point(cos(a) * r, 1.0f + sin(a) * r, z, (0.03f + 0.22f * (float) Math.sin(3.1416f * f)) * (k < 2 ? 1 : 0.6f), alpha(k % 2 == 0 ? MINTW : LEAFW, fade * f)); }
            m.ribbon(k < 2 ? STREAK : RIBBON, true, 2f, -t * 0.15f);
        }
        for (int i = 0, n = m.some(14, 8); i < n; i++) { float z = -1 - 6 * rnd(i, 1) * front; m.sprite(LEAF, false, (rnd(i, 2) - 0.5f) * 1.8f, 0.3f + 1.6f * rnd(i, 3), z, 0.13f, t * 0.3f + i, alpha(LEAFW, fade)); }
    }

    private static void trueSlash(MagicMesh m, float t) {
        float a = (t - 1) / 9;
        if (a < 0 || a >= 1) return;
        float on = 1 - a * a, from = 0.1f + 2.4f * Math.max(0, a - 0.5f), to = 0.35f + 2.6f * ease(a * 1.8f);
        slash(m, 0, 1.15f, 0, 1, 0, 0, 0, 0, 1, 3.2f, 1.3f, from, to, GILT, WHITE, on);
        slash(m, 0, 1.4f, 0, 1, 0, 0, 0, 0, 1, 2.3f, 0.45f, from, to, CREAM, WHITE, on);
        slash(m, 0, 0.95f, 0, 1, 0, 0, 0, 0, 1, 3.8f, 0.3f, from, to, GILT, CREAM, on);
        m.light(0, 1.15f, 2.6f, 2.2f * on, GILT, 0.6f * on); sparks(m, 0, 1.15f, 3.0f, a, 2.8f, WHITE, GILT, 22, 5);
    }

    private static void flying(MagicMesh m, float t) {
        float z = 1.5f + 11 * clamp((t - 2) / 9), fade = 1 - smooth((t - 13) / 5);
        m.sigil(SIGIL_HEAVEN, 0, 1.3f, 1.0f, 0, 0, 1, 1.2f, t * 0.15f, 0.15f, clamp(t / 3), smooth((t - 6) / 4), GILT, CREAM);
        if (t < 2 || fade <= 0) return;
        for (int k = 0; k < 3; k++) {
            for (int q = 0; q <= 14; q++) { float f = q / 14f, Z = Math.max(0.9f, z - (1 - f) * 6), a = Z * 1.8f + TAU * k / 3 - t, r = 0.5f * (1 - f) + 0.12f; m.point(cos(a) * r, 1.3f + sin(a) * r, Z, k == 0 ? 0.3f * f : 0.1f * f + 0.02f, alpha(k == 0 ? GILT : WHITE, fade * f)); }
            m.ribbon(k == 0 ? FLAME : RIBBON, true, 2f, -t * 0.14f);
        }
        m.wave(0, 1.3f, z - 0.9f, 0, 0, 1, 1.0f, frac(t * 0.25f), CREAM); m.halo(0, 1.3f, z, 0.4f, 1.6f, alpha(GILT, 0.8f * fade)); m.sprite(SPARK, true, 0, 1.3f, z + 1.2f, 1.4f * fade, t * 0.2f, alpha(WHITE, fade));
        float b = (t - 11) / 7;
        if (b >= 0 && b < 1) { m.wave(0, 1.3f, 12.4f, 0, 0, 1, 3f, b, GILT); m.sprite(SPARK, true, 0, 1.3f, 12.4f, 4f * (1 - b), b, alpha(WHITE, 1 - b)); sparks(m, 0, 1.3f, 12.4f, b, 3.4f, WHITE, GILT, 26, 7); }
    }

    private static void phoenix(MagicMesh m, float t) {
        float front = -11 + 11 * ease((t - 1) / 10), fade = 1 - smooth((t - 15) / 7);
        if (t < 1 || fade <= 0) return;
        float cy = 1.35f;
        for (int side = -1; side <= 1; side += 2) {                                 // wings of fire
            for (int i = 0; i < 6; i++) {
                float span = 0.6f + i * 0.5f, flap = sin(t * 0.7f - i * 0.25f) * 0.45f;
                for (int q = 0; q <= 8; q++) { float f = q / 8f; m.point(side * span * f * 1.4f, cy + flap * i * 0.18f * f + 0.6f * f * (1 - f), front - 0.25f * i - 2.2f * f * f, 0.42f * (1 - f) * (1 - i * 0.08f) + 0.04f, alpha(f < 0.35f ? blend(HOT, ORANGE, f * 3) : blend(ORANGE, DEEPR, (f - 0.35f) * 1.5f), fade * (1 - 0.5f * f))); }
                m.ribbon(FLAME, true, 1.2f, -t * 0.12f + i * 0.2f);
            }
        }
        for (int o = 0; o < 2; o++) { for (int q = 0; q <= 14; q++) { float f = q / 14f, z = front - 7 * (1 - f); m.point(sin(z * 2 + t + o * 3) * 0.25f * (1 - f), cy, Math.min(front, z), (o == 0 ? 0.8f : 0.25f) * (0.1f + 0.9f * f), alpha(o == 0 ? blend(FIREC, AMBERC, f) : blend(AMBERC, WHITE, f), fade * f)); } m.ribbon(o == 0 ? FLAME : RIBBON, true, 2f, -t * 0.15f); }
        m.halo(0, cy, front, 0.6f, 2.4f, alpha(ORANGE, 0.75f * fade)); m.sprite(SPARK, true, 0, cy, front + 0.4f, 1.6f * fade, t * 0.2f, alpha(PALE, fade));
        m.sign(CRACK, true, 0, 0.06f, front - 2, 0, 1, 0, 2.0f, 1.3f, alpha(ORANGE, fade));
    }
    private static final int AMBERC = 0xFFFFC040;

    private static void healing(MagicMesh m, float t) {
        float on = life(t, 26, 7);
        circle(m, SIGIL_NATURE, 0, 0, 2.0f, t, 6, 7, 26, LEAFW, MINTW);
        pillar(m, t, 0, 0, 0, 0.6f, 5f, LEAFW, MINTW, 0.65f * on);
        m.sigil(SIGIL_HEAVEN, 0, 2.9f, 0, 0, 1, 0, 0.8f, t * 0.1f, 0.12f, clamp(t / 6), smooth((t - 19) / 7), LEAFW, WHITE);
        for (int k = 0; k < 2; k++) { for (int q = 0; q <= 16; q++) { float f = q / 16f, a = f * 9 - t * 0.25f + 3.1416f * k; m.point(cos(a) * 0.95f, 0.15f + 2.6f * f, sin(a) * 0.95f, 0.02f + 0.11f * (float) Math.sin(3.1416f * f), alpha(k == 0 ? MINTW : LEAFW, on)); } m.ribbon(STREAK, true, 2f, -t * 0.1f); }
        motes(m, t, 0, 0, 1.3f, 3.2f, MINTW, WHITE, 24, 0.15f, 0.04f, on);
    }

    private static void overlord(MagicMesh m, float t) {
        float q = (float) Math.pow(clamp((t - 3) / 6), 1.8);
        m.sigil(SIGIL_HEAVEN, 0, 6.2f, 0.7f, 0, 0, 1, 1.6f, t * 0.1f, 0.2f, clamp(t / 4), smooth((t - 7) / 5), GILT, CREAM);
        if (t < 9) for (int o = 0; o < 2; o++) { for (int k = 0; k <= 10; k++) { float f = k / 10f, a = -0.55f + 2.15f * q; m.point(0, 1.6f + cos(a) * 4.8f * f, 0.7f + sin(a) * 4.8f * f, (o == 0 ? 0.75f : 0.22f) * (0.2f + 0.8f * f), alpha(o == 0 ? GILT : WHITE, smooth(t / 3) * (o == 0 ? 0.6f : 0.9f))); } m.ribbon(o == 0 ? FLAME : RIBBON, true, 2f, -t * 0.2f); }
        slash(m, 0, 1.6f, 0.7f, 0, 1, 0, 0, 0, 1, 4.2f, 1.7f, -0.55f + 2.15f * Math.max(0, q - 0.55f), -0.45f + 2.15f * q, GILT, WHITE, 1 - smooth((t - 10) / 4));
        float b = (t - 9) / 12;
        if (b < 0 || b >= 1) return;
        impact(m, 0, 3.0f, b, 3.2f, CREAM, GILT, ORANGE, true);
        for (int i = -1; i <= 1; i++) for (int k = 0; k < 4; k++) { float z = 1.4f + k * 1.1f; aura(m, t + k * 4 + i, i * z * 0.5f, 0, z, 0.18f, 2.4f * (float) Math.sin(3.1416f * clamp(b * 1.3f + 0.05f)), WHITE, GILT, ORANGE, 2, 1 - b); }
    }

    private static void guard(MagicMesh m, float t) {
        float b = (t - 4) / 11;
        m.sigil(SIGIL_SEAL, 0, 1.3f, 3.6f, 0, 0, 1, 1.4f, t * 0.04f, 0.1f, clamp(t / 3), smooth(b * 1.6f), STEELB, WHITE);
        if (t < 7) { float z = 1.4f + 2.2f * ease((t - 1) / 5); for (int q = 0; q <= 8; q++) { float f = q / 8f; m.point(0, 1.3f, Math.max(0.8f, z - 3 * (1 - f)), 0.16f * f, alpha(WHITE, f)); } m.ribbon(STREAK, true, 1f, -t * 0.3f); }
        if (b >= 0 && b < 1) {
            m.sprite(SPARK, true, 0, 1.3f, 3.6f, 4f * (1 - b) * (1 - b), 0.3f, alpha(WHITE, 1 - b)); m.wave(0, 1.3f, 3.6f, 0, 0, 1, 3.2f, b, SKYW); m.light(0, 1.3f, 3.6f, 2.4f * (1 - b) + 0.1f, BLUEW, 1 - b);
            for (int i = 0, n = m.some(20, 12); i < n; i++) { float a = i * 2.4f, r = 0.3f + 2.6f * ease(b) * (0.4f + 0.6f * rnd(i, 2)); m.shard(cos(a) * r, 1.3f + sin(a) * r - 1.8f * b * b, 3.6f + (rnd(i, 3) - 0.5f) * 1.6f * b, cos(a) * 0.3f, sin(a) * 0.3f, (rnd(i, 4) - 0.5f) * 0.3f, 0.16f * (1 - b), a + b * 6, alpha(i % 2 == 0 ? SKYW : WHITE, 1 - b * b)); }
        }
    }

    private static void dragonAura(MagicMesh m, float t) {
        float on = life(t, 44, 8), grown = clamp(t / 14);
        circle(m, SIGIL_DRAGON, 0, 0, 2.4f, t, 8, 8, 44, CRIMSON, GILT);
        aura(m, t, 0, 0, 0, 0.8f, 2.2f, AMBERC, CRIMSON, DEEPR, 12, 0.8f * on);
        for (int k = 0; k < 2; k++) {                                               // two dragons of fire wind up round her
            float hx = 0, hy = 0, hz = 0;
            for (int o = 0; o < 2; o++) {
                for (int q = 0; q <= 26; q++) { float f = q / 26f * grown, a = f * 8 - t * 0.25f + 3.1416f * k, r = 1.3f - 0.5f * f; float x = cos(a) * r, y = 0.15f + f * 3.4f, z = sin(a) * r; m.point(x, y, z, (o == 0 ? 0.34f : 0.11f) * (0.2f + 0.8f * f), alpha(o == 0 ? blend(DEEPR, ORANGE, f) : blend(CRIMSON, HOT, f), on)); if (q == 26) { hx = x; hy = y; hz = z; } }
                m.ribbon(o == 0 ? FLAME : RIBBON, true, 3f, -t * 0.14f);
            }
            m.halo(hx, hy, hz, 0.2f, 0.9f, alpha(ORANGE, 0.8f * on)); m.sprite(SPARK, true, hx, hy, hz, 0.8f * on, t * 0.2f, alpha(PALE, on));
        }
        motes(m, t, 0, 0, 1.6f, 3.6f, AMBERC, CRIMSON, 18, 0.12f, 0.05f, on);
    }

    private static void mount(MagicMesh m, float t) {
        float on = life(t, 20, 6);
        circle(m, SIGIL_DRAGON, 0, 0, 2.2f, t, 4, 6, 20, GILT, CREAM);
        for (int k = 0; k < 4; k++) m.wave(0, 0.2f + 0.6f * k, 0, 0, 1, 0, 1.9f, frac(t * 0.08f + k / 4f), k % 2 == 0 ? CREAM : GILT);
        pillar(m, t, 0, 0, 0, 0.75f, 5f, GILT, CREAM, 0.6f * on);
        motes(m, t, 0, 0, 1.4f, 3f, CREAM, GILT, 20, 0.14f, 0.07f, on);
    }

    private static void charge(MagicMesh m, float t) {
        float front = -11 + 11 * ease((t - 1) / 8), fade = 1 - smooth((t - 11) / 5);
        if (t < 1 || fade <= 0) return;
        for (int k = 0; k < 5; k++) {                                               // the lance of force and what it leaves
            for (int q = 0; q <= 12; q++) { float f = q / 12f, z = front - 8 * (1 - f), a = TAU * k / 5 + z * 0.9f - t, r = k == 0 ? 0 : (1.1f - f) * 0.9f; m.point(cos(a) * r, 1.3f + sin(a) * r, Math.min(front + 1.6f, z), (k == 0 ? 0.75f : 0.18f) * (0.1f + 0.9f * f), alpha(k == 0 ? GILT : k % 2 == 0 ? WHITE : CREAM, fade * f)); }
            m.ribbon(k == 0 ? FLAME : STREAK, true, 2f, -t * 0.2f);
        }
        for (int k = 0; k < 3; k++) m.wave(0, 1.3f, front - k * 1.4f, 0, 0, 1, 1.0f + 0.5f * k, frac(t * 0.2f + k * 0.3f), CREAM);
        m.halo(0, 1.3f, front + 1.4f, 0.5f, 2.2f, alpha(GILT, 0.8f * fade)); m.sprite(SPARK, true, 0, 1.3f, front + 1.8f, 2.4f * fade, t * 0.2f, alpha(WHITE, fade));
    }

    private static void dive(MagicMesh m, float t) {
        float q = (float) Math.pow(clamp((t - 2) / 8), 1.7);
        circle(m, SIGIL_DRAGON, 0, 12, 5f, t, 5, 6, 23, FIREC, AMBERC);
        if (t < 11) {
            float y = 14 * (1 - q) + 1.2f, z = 12 - 3 * (1 - q);
            for (int o = 0; o < 3; o++) { for (int k = 0; k <= 12; k++) { float f = k / 12f, b = (1 - f) * 7 * clamp(t / 4); m.point(sin(k * 2 + t + o) * 0.2f * (1 - f), y + b, z - b * 0.2f, (o == 0 ? 1.5f : o == 1 ? 0.8f : 0.25f) * (0.1f + 0.9f * f), alpha(o == 0 ? blend(DEEPR, FIREC, f) : o == 1 ? blend(FIREC, AMBERC, f) : blend(AMBERC, WHITE, f), f)); } m.ribbon(o == 2 ? RIBBON : FLAME, true, 2f, -t * (0.14f + 0.04f * o)); }
            m.halo(0, y, z, 0.8f, 3.4f, alpha(ORANGE, 0.75f));
        }
        float a = (t - 10) / 13;
        if (a >= 0 && a < 1) { impact(m, 0, 12, a, 5.2f, HOT, ORANGE, DEEPR, true); aura(m, t, 0, 0, 12, 1.2f + 2.8f * ease(a), 5.5f * (float) Math.sin(3.1416f * clamp(a * 0.85f + 0.12f)), HOT, ORANGE, RED, 18, 1 - a * a); pillar(m, t, 0, 0, 12, 1.2f * (1 - a) + 0.1f, 8f, ORANGE, AMBERC, 1 - a); }
    }

    private static void dimension(MagicMesh m, float t) {
        float a = clamp((t - 2) / 4), fade = 1 - smooth((t - 13) / 8), cy = 1.4f, cz = 4.5f;
        if (t < 2 || fade <= 0) return;
        float dx = 0.8f, dy = 0.6f, ln = 3.8f * ease(a), w = 0.55f * fade * (0.45f + 0.55f * ease((t - 6) / 3));
        m.sigil(SIGIL_VOID, 0, cy, cz + 0.25f, 0, 0, 1, 2.3f, -t * 0.1f, 0.2f, clamp((t - 2) / 4), smooth((t - 13) / 7), VIOLET, LILAC);
        for (int o = 0; o < 4; o++) {                                               // the wound in space: black heart, burning violet lips
            float side = o == 2 ? 1 : o == 3 ? -1 : 0, wide = o == 0 ? w * 2.4f : o == 1 ? w : 0.07f;
            for (int q = 0; q <= 14; q++) { float f = q / 14f * 2 - 1, taper = 1 - f * f; m.point(dx * f * ln - dy * side * w * taper, cy + dy * f * ln + dx * side * w * taper, cz - 0.02f * o, wide * (0.08f + 0.92f * taper), alpha(o == 0 ? DEEP : o == 1 ? 0xFF05010C : LILAC, fade * (o == 0 ? 0.7f : 1))); }
            m.ribbon(o == 0 ? FLAME : o == 1 ? RIBBON : STREAK, o != 1, 2f, -t * 0.1f * o);
        }
        for (int i = 0; i < 5; i++) { float f = (i - 2) * 0.4f; strike(m, dx * f * ln, cy + dy * f * ln, cz, dx * f * ln - dy * (i % 2 == 0 ? 1.4f : -1.4f), cy + dy * f * ln + dx * (i % 2 == 0 ? 1.4f : -1.4f), cz, 0.025f, 0.5f, (int) (t / 2) + i * 5, 0.7f * fade); }
        float b = (t - 6) / 10;
        if (b >= 0 && b < 1) { m.light(0, cy, cz, 3f * (1 - b) + 0.2f, VIOLET, 1 - b); sparks(m, 0, cy, cz, b, 3.4f, WHITE, VIOLET, 24, 11); }
    }

    private static void karma(MagicMesh m, float t) {
        for (int k = 0; k < 3; k++) {                                               // red after-images that rush in
            float z = 1.0f + k * 2.2f + 1.5f * ease((t - k * 2) / 8), f = clamp((t - k * 2) / 2) * (1 - clamp((t - 8 - k * 3) / 6));
            if (f <= 0) continue;
            aura(m, t * 1.5f + k * 7, 0, 0, z, 0.3f, 2.0f * f, ROSE, CRIMSON, DEEPR, 6, f);
            for (int q = 0; q <= 8; q++) { float g = q / 8f; m.point(0, 1.1f, z - 2.2f * (1 - g), 0.3f * g, alpha(CRIMSON, f * g * 0.8f)); } m.ribbon(FLAME, true, 1f, -t * 0.2f);
        }
        for (int i = 0; i < 4; i++) {
            float s = (t - 8 - i * 1.5f) / 6;
            if (s >= 0 && s < 1) cut(m, s, 0, 1.2f, 7.5f, i == 0 ? 0.7f : i == 1 ? -0.8f : i == 2 ? 1.9f : -2.0f, 0.5f, 2.6f, 0.8f, i % 2 == 0 ? ROSE : CRIMSON, WHITE);
        }
        float b = (t - 9) / 10;
        if (b >= 0 && b < 1) { m.wave(0, 1.2f, 8, 0, 0, 1, 3.4f, b, ROSE); m.light(0, 1.2f, 8, 2.8f * (1 - b) + 0.2f, CRIMSON, 1 - b); sparks(m, 0, 1.2f, 8, b, 3.6f, WHITE, CRIMSON, 26, 13); }
    }

    private static void wyrm(MagicMesh m, float t) {
        float on = life(t, 36, 8), rise = ease((t - 6) / 12);
        circle(m, SIGIL_DRAGON, 0, 12, 4.4f, t, 7, 8, 36, FIREC, AMBERC);
        if (rise <= 0 || on <= 0.02f) return;
        float hx = 0, hy = 0, hz = 12;
        for (int o = 0; o < 3; o++) {                                               // one great serpent of fire spirals up
            for (int q = 0; q <= 34; q++) { float f = q / 34f * rise, a = f * 10 + t * 0.3f, r = 2.0f - 1.1f * f; float x = cos(a) * r, y = f * 7.5f, z = 12 + sin(a) * r; m.point(x, y, z, (o == 0 ? 1.0f : o == 1 ? 0.55f : 0.16f) * (0.25f + 0.75f * q / 34f), alpha(o == 0 ? blend(DEEPR, FIREC, f) : o == 1 ? blend(FIREC, AMBERC, f) : blend(AMBERC, WHITE, f), on * (0.35f + 0.65f * q / 34f))); if (q == 34) { hx = x; hy = y; hz = z; } }
            m.ribbon(o == 2 ? RIBBON : FLAME, true, 4f, -t * (0.12f + 0.03f * o));
        }
        m.halo(hx, hy, hz, 0.7f, 3f, alpha(ORANGE, 0.8f * on)); m.sprite(SPARK, true, hx, hy, hz, 2.2f * on, t * 0.15f, alpha(PALE, on));
        aura(m, t, 0, 0, 12, 1.8f, 3.2f * rise, HOT, ORANGE, RED, 18, on);
        sparks(m, 0, 0.5f, 12, (t - 7) / 14, 5f, HOT, ORANGE, 26, 15);
    }
}
