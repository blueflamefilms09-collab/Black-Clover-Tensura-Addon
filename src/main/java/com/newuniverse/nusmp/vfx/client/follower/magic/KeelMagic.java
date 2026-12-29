package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;
import static com.newuniverse.nusmp.vfx.client.follower.magic.PartyMagic.*;

/** Keel's flowing magic: the Saint. Gold drops, haloes, domes and walls of light, the herb garden, wings. */
final class KeelMagic {
    private KeelMagic() {}

    private static final int GILT = 0xFFFFC840, CREAM = 0xFFFFF4D0, SUN = 0xFFFFFAE8, MINTW = 0xFFC8FFE0, HERB = 0xFF48C868, HERB2 = 0xFF1E7A40, SKYW = 0xFFC0E4FF, BLUEW = 0xFF5A8CFF, PETAL = 0xFFFFB8D0, DARKV = 0xFF2A0A48;

    static final java.util.Set<String> ALL = java.util.Set.of("party_keel_tear", "party_keel_dawn_touch", "party_keel_purify", "party_keel_drops", "party_keel_heal", "party_keel_sanctuary", "party_keel_radiant_smite",
            "party_keel_blessing", "party_keel_cleanse", "party_keel_holy_wall", "party_keel_undead_break", "party_keel_herb_garden", "party_keel_cure_all", "party_keel_last_prayer", "party_keel_prayer_light", "party_keel_holy_prayer");

    static void draw(String move, MagicMesh m, float t) {
        switch (move.substring("party_keel_".length())) {
            case "tear" -> tear(m, t);
            case "dawn_touch" -> dawn(m, t);
            case "purify" -> purify(m, t);
            case "drops" -> drops(m, t);
            case "heal" -> heal(m, t);
            case "sanctuary" -> sanctuary(m, t);
            case "radiant_smite" -> smite(m, t);
            case "blessing" -> blessing(m, t);
            case "cleanse" -> cleanse(m, t);
            case "holy_wall" -> wall(m, t);
            case "undead_break" -> undead(m, t);
            case "herb_garden" -> garden(m, t);
            case "cure_all" -> cure(m, t);
            case "last_prayer" -> prayer(m, t);
            case "prayer_light" -> prayerLight(m, t);
            case "holy_prayer" -> holyPrayer(m, t);
            default -> { }
        }
    }

    /** A falling drop of gold light with its thread behind it. */
    private static void drop(MagicMesh m, float x, float y, float z, float k, float t) {
        if (k <= 0.03f) return;
        for (int q = 0; q <= 8; q++) { float f = q / 8f; m.point(x, y + 1.6f * (1 - f), z, 0.13f * k * f, alpha(blend(GILT, SUN, f), f)); }
        m.ribbon(STREAK, true, 1f, -t * 0.1f);
        m.halo(x, y, z, 0.08f * k, 0.6f * k, alpha(GILT, 0.85f)); m.sprite(SPARK, true, x, y, z, 0.7f * k, t * 0.1f, SUN); m.sprite(SOFT, true, x, y, z, 0.22f * k, 0, SUN);
    }

    private static void angel(MagicMesh m, float t, float y, float span, float on, int col, int pale) {
        if (on <= 0.02f) return;
        for (int side = -1; side <= 1; side += 2) for (int i = 0; i < 7; i++) {
            float lift = 0.8f - i * 0.22f + 0.08f * sin(t * 0.2f + i);
            for (int q = 0; q <= 8; q++) { float f = q / 8f, d = f * span * (1.6f - i * 0.11f); m.point(side * (0.25f + d), y + 0.35f - i * 0.12f + lift * d * 0.75f - 0.35f * f * f, -0.4f - 0.1f * f, 0.2f * (1 - f) * on + 0.03f, alpha(blend(pale, col, f), on * (1 - 0.35f * f))); }
            m.ribbon(FLAME, true, 1f, -t * 0.04f + i * 0.19f);
        }
    }

    private static void haloRing(MagicMesh m, float t, float y, float r, float on) {
        if (on <= 0.02f) return;
        m.sigil(SIGIL_HEAVEN, 0, y, 0, 0, 1, 0, r * 1.25f, t * 0.06f, 0.08f, clamp(t / 6), 0, alpha(GILT, on), alpha(SUN, on));
        m.halo(0, y, 0, r * 0.8f, r * 1.7f, alpha(GILT, 0.45f * on));
    }

    private static void tear(MagicMesh m, float t) {
        float on = life(t, 30, 8);
        circle(m, SIGIL_HEAVEN, 0, 0, 1.8f, t, 6, 8, 30, GILT, CREAM);
        if (t < 11) drop(m, 0, 3.6f - 2.4f * (float) Math.pow(clamp(t / 10), 2), 0, 1.3f, t);
        float b = (t - 10) / 14;
        if (b >= 0 && b < 1) { for (int k = 0; k < 3; k++) { float q = clamp(b - k * 0.15f); if (q > 0) m.wave(0, 0.1f, 0, 0, 1, 0, 3.2f, q, k == 1 ? SUN : GILT); } m.light(0, 1.2f, 0, 2.4f * (1 - b) + 0.2f, GILT, 1 - b); m.sprite(SPARK, true, 0, 1.2f, 0, 3.4f * (1 - b), b, alpha(SUN, 1 - b)); pillar(m, t, 0, 0, 0, 0.45f, 4.5f, GILT, CREAM, 1 - b); }
        motes(m, t, 0, 0, 1.2f, 2.8f, CREAM, GILT, 18, 0.13f, 0.045f, on);
    }

    private static void drops(MagicMesh m, float t) {
        float on = life(t, 44, 8), g = life(t - 12, 32, 8);
        circle(m, SIGIL_DAWN, 0, 0, 2.6f, t, 8, 8, 44, GILT, SUN);
        for (int i = 0; i < 5; i++) { float fall = clamp((t - i * 1.5f) / 14), a = TAU * i / 5 + t * 0.08f, r = 1.4f * (1 - fall * 0.7f); if (fall < 1) drop(m, cos(a) * r, 4.4f - 3.2f * fall * fall, sin(a) * r, on, t); }
        if (t > 12) { haloRing(m, t - 12, 3.0f, 0.9f, g); angel(m, t, 1.3f, 1.4f * ease((t - 12) / 8), g, GILT, SUN); pillar(m, t, 0, 0, 0, 0.9f, 7f, GILT, CREAM, 0.75f * g); aura(m, t, 0, 0, 0, 0.9f, 2.8f, SUN, GILT, 0xFFE08830, 12, g); }
        m.wave(0, 0.15f, 0, 0, 1, 0, 4.5f, clamp((t - 14) / 12), SUN);
        motes(m, t, 0, 0, 1.8f, 4f, SUN, GILT, 26, 0.16f, 0.04f, on);
    }

    private static void dawn(MagicMesh m, float t) {
        float on = life(t, 26, 8), y = 2.5f + 0.5f * ease(t / 12);
        circle(m, SIGIL_DAWN, 0, 0, 1.6f, t, 5, 7, 26, GILT, CREAM);
        for (int i = 0; i < 9; i++) { float a = 3.1416f * (i + 0.5f) / 9, len = (1.3f + 0.2f * sin(t * 0.5f + i)) * on; for (int q = 0; q <= 5; q++) { float f = q / 5f; m.point(cos(a) * (0.45f + len * f), y + sin(a) * (0.45f + len * f), -0.6f, 0.11f * (1 - f) * on + 0.01f, alpha(blend(SUN, GILT, f), on * (1 - 0.6f * f))); } m.ribbon(STREAK, true, 1f, -t * 0.08f); }
        m.sprite(SOFT, true, 0, y, -0.6f, 0.75f * on, 0, alpha(GILT, on)); m.sprite(SPARK, true, 0, y, -0.6f, 1.6f * on, t * 0.03f, alpha(SUN, on));
        motes(m, t, 0, 0, 1.0f, 2.4f, PETAL, CREAM, 18, 0.13f, 0.04f, on);
    }

    private static void heal(MagicMesh m, float t) {
        float on = life(t, 26, 7);
        circle(m, SIGIL_NATURE, 0, 0, 1.7f, t, 5, 7, 26, HERB, MINTW);
        for (int i = 0, n = m.some(10, 6); i < n; i++) {                           // green crosses of light rising
            float a = TAU * i / n + t * 0.09f, e = frac(t * 0.05f + rnd(i, 2)), x = cos(a) * 0.95f, z = sin(a) * 0.95f, y = 0.2f + 2.4f * e, k = 0.24f * on * (1 - e * 0.6f);
            m.streak(STREAK, true, x - k, y, z, 2 * k, 0, 0, k * 0.34f, alpha(i % 2 == 0 ? MINTW : SUN, on * (1 - e)), alpha(HERB, on * (1 - e)));
            m.streak(STREAK, true, x, y - k, z, 0, 2 * k, 0, k * 0.34f, alpha(HERB, on * (1 - e)), alpha(i % 2 == 0 ? MINTW : SUN, on * (1 - e)));
        }
        for (int k = 0; k < 2; k++) { for (int q = 0; q <= 14; q++) { float f = q / 14f, a = f * 7 - t * 0.3f + 3.1416f * k; m.point(cos(a) * 0.8f, 0.1f + 2.4f * f, sin(a) * 0.8f, 0.02f + 0.09f * (float) Math.sin(3.1416f * f), alpha(k == 0 ? MINTW : HERB, on)); } m.ribbon(RIBBON, true, 2f, -t * 0.1f); }
        m.halo(0, 1.2f, 0, 0.5f, 2.0f, alpha(HERB, 0.45f * on));
    }

    private static void purify(MagicMesh m, float t) {
        float on = life(t, 24, 6);
        circle(m, SIGIL_FROST, 0, 0, 1.7f, t, 4, 6, 24, SKYW, SUN);
        for (int k = 0; k < 3; k++) { float y = frac(t * 0.075f + k / 3f), a = on * (float) Math.sin(3.1416f * y), r = 1.15f - 0.15f * y; m.ring(-0.14f, r, alpha(SKYW, a)); m.ring(0.14f, r, alpha(SUN, a)); m.turned(STAR_RUNES, true, 0, 0.15f + 2.5f * y, 0, 0, 1, 0, 22, 2, 1f, 0, t * 0.02f * (k % 2 == 0 ? 1 : -1), 0, EVEN); }
        pillar(m, t, 0, 0, 0, 0.55f, 5f, SKYW, SUN, 0.55f * on);
        for (int i = 0, n = m.some(12, 7); i < n; i++) { float q = clamp((t - rnd(i, 1) * 8) / 14), a = TAU * i / n; if (q > 0 && q < 1) m.sprite(SMOKE, false, cos(a) * (0.4f + 2.2f * q), 0.4f + 1.6f * rnd(i, 2) + q * 0.5f, sin(a) * (0.4f + 2.2f * q), 0.25f + 0.2f * q, a, alpha(DARKV, 0.85f * (1 - q))); }
        motes(m, t, 0, 0, 0.9f, 3f, SUN, SKYW, 18, 0.11f, 0.07f, on);
    }

    private static void sanctuary(MagicMesh m, float t) {
        float on = life(t, 48, 8), grow = ease(t / 9) * (1 - smooth((t - 40) / 8)), r = 2.3f * grow;
        circle(m, SIGIL_HEAVEN, 0, 0, 2.7f, t, 8, 8, 48, GILT, CREAM);
        if (r > 0.1f) {
            m.shell(SOFT, true, 0, 0.2f, 0, r, t * 0.01f, alpha(GILT, 0.35f * on), RIM);
            for (int i = 0; i < 8; i++) { float a = TAU * i / 8 + t * 0.02f; for (int q = 0; q <= 10; q++) { float el = 1.5708f * q / 10f; m.point(cos(a) * cos(el) * r, 0.08f + sin(el) * r * 1.05f, sin(a) * cos(el) * r, 0.07f, alpha(blend(GILT, SUN, q / 10f), on)); } m.ribbon(RIBBON, true, 2f, -t * 0.05f); }
            for (int k = 0; k < 2; k++) { float y = k == 0 ? 0.5f : 1.45f, rr = (float) Math.sqrt(Math.max(0, r * r - y * y)); m.ring(-0.13f, rr, alpha(GILT, on)); m.ring(0.13f, rr, alpha(CREAM, on)); m.turned(STAR_RUNES, true, 0, y, 0, 0, 1, 0, 26, 3, 1f, 0, t * 0.012f * (k == 0 ? 1 : -1), 0, EVEN); }
        }
        haloRing(m, t, 3.0f, 0.55f, on); motes(m, t, 0, 0, 1.8f, 2.4f, CREAM, GILT, 18, 0.11f, 0.03f, on);
    }

    private static void smite(MagicMesh m, float t) {
        circle(m, SIGIL_DAWN, 0, 0, 3.0f, t, 6, 6, 22, GILT, SUN);
        for (int i = 0; i < 7; i++) {
            float start = i == 0 ? 6 : i - 0.0f, a = TAU * (i - 1) / 6f, d = i == 0 ? 0 : 4.6f, q = (t - start) / 11;
            if (q < 0 || q >= 1) continue;
            float x = cos(a) * d, z = sin(a) * d, w = i == 0 ? 1.0f : 0.55f, on = (float) Math.sin(3.1416f * clamp(q * 0.85f + 0.12f));
            pillar(m, t + i * 3, x, 0, z, w * on, i == 0 ? 11f : 8f, GILT, CREAM, on);
            m.sigil(SIGIL_HEAVEN, x, i == 0 ? 6f : 4.5f, z, 0, 1, 0, w * 1.7f, t * 0.1f, 0.1f, clamp(q * 4), smooth(q * 1.6f - 0.5f), GILT, SUN);
            impact(m, x, z, q, w * 2.2f, SUN, GILT, 0xFFD07820, i == 0);
        }
        m.wave(0, 0.2f, 0, 0, 1, 0, 8f, clamp((t - 8) / 12), SUN);
    }

    private static void blessing(MagicMesh m, float t) {
        float on = life(t, 44, 8);
        circle(m, SIGIL_NATURE, 0, 0, 2.6f, t, 8, 8, 44, HERB, GILT);
        for (int k = 0; k < 3; k++) { float q = (t - k * 6) / 22; if (q >= 0 && q < 1) { m.wave(0, 0.15f, 0, 0, 1, 0, 12f, q, k == 1 ? GILT : k == 0 ? HERB : MINTW); m.wave(0, 0.8f, 0, 0, 1, 0, 11f, q, CREAM); } }
        haloRing(m, t, 3.2f, 1.1f, on); pillar(m, t, 0, 0, 0, 0.6f, 6f, HERB, MINTW, 0.6f * on);
        for (int i = 0, n = m.some(36, 18); i < n; i++) { float a = i * 2.4f + t * 0.025f, r = 7 * (float) Math.sqrt(rnd(i, 2)), y = 4.5f * (1 - frac(t * 0.022f + rnd(i, 3))); m.sprite(LEAF, false, cos(a) * r, y, sin(a) * r, 0.16f, t * 0.15f + i, alpha(i % 3 == 0 ? PETAL : i % 3 == 1 ? HERB : CREAM, on)); }
        motes(m, t, 0, 0, 5f, 3f, MINTW, GILT, 30, 0.14f, 0.03f, on);
    }

    private static void cleanse(MagicMesh m, float t) {
        float on = life(t, 24, 7), a = (t - 2) / 20;
        circle(m, SIGIL_HEAVEN, 0, 0, 2.4f, t, 5, 7, 24, SKYW, SUN);
        if (a >= 0 && a < 1) { m.wave(0, 0.15f, 0, 0, 1, 0, 14f, a, SUN); m.wave(0, 0.9f, 0, 0, 1, 0, 12f, a, SKYW); for (int i = 0, n = m.some(24, 14); i < n; i++) { float g = TAU * i / n, r = 12 * ease(a); m.streak(STREAK, true, cos(g) * r, 0.2f, sin(g) * r, 0, 2.2f * (1 - a), 0, 0.14f, alpha(SKYW, 0), alpha(WHITE, 1 - a)); } }
        m.sigil(SIGIL_DAWN, 0, 3.2f, 0, 0, 0, 1, 1.1f, t * 0.12f, 0.15f, clamp(t / 6), smooth((t - 17) / 7), SKYW, SUN); m.sprite(SPARK, true, 0, 3.2f, 0, 2.6f * on, 0, alpha(SUN, on)); m.halo(0, 3.2f, 0, 0.3f, 2.4f, alpha(SKYW, 0.7f * on));
        motes(m, t, 0, 0, 2.5f, 3f, SUN, SKYW, 24, 0.14f, 0.05f, on);
    }

    private static void wall(MagicMesh m, float t) {
        float on = life(t, 48, 8), up = ease(t / 8) * (1 - smooth((t - 40) / 8));
        circle(m, SIGIL_SEAL, 0, 0, 2.6f, t, 8, 8, 48, GILT, CREAM);
        if (up <= 0.05f) return;
        for (int i = 0; i < 8; i++) {                                               // eight panes of light stand up, each with its sigil
            float a = TAU * i / 8 + t * 0.015f, cx = cos(a) * 2.0f, cz = sin(a) * 2.0f, h = 2.4f * up;
            m.sigil(SIGIL_HEAVEN, cx, h * 0.55f, cz, cos(a), 0, sin(a), 0.55f * up, t * 0.08f * (i % 2 == 0 ? 1 : -1), 0.05f, clamp(t / 10), 0, GILT, SUN);
            for (int q = 0; q <= 4; q++) { float f = q / 4f; m.point(cx, h * f, cz, 0.62f, alpha(blend(GILT, CREAM, f), on * (0.42f - 0.3f * f))); } m.blade(SOFT, true, 0, 0.5f, -sin(a), 0, cos(a));
            float a2 = a + TAU / 16; for (int q = 0; q <= 4; q++) { float f = q / 4f; m.point(cos(a2) * 2.0f, h * 1.05f * f, sin(a2) * 2.0f, 0.06f, alpha(SUN, on)); } m.ribbon(RIBBON, true, 1f, -t * 0.08f);
        }
        m.ring(-0.12f, 2.06f, alpha(GILT, on)); m.ring(0.12f, 2.06f, alpha(CREAM, on)); m.turned(STAR_RUNES, true, 0, 2.35f * up, 0, 0, 1, 0, 28, 3, 1f, 0, t * 0.01f, 0, EVEN);
    }

    private static void undead(MagicMesh m, float t) {
        float a = (t - 2) / 16, on = life(t, 22, 7);
        circle(m, SIGIL_DAWN, 0, 0, 3.4f, t, 4, 6, 22, CREAM, GILT);
        if (a >= 0 && a < 1) {
            for (int arm = 0; arm < 4; arm++) for (int i = 0; i < 6; i++) { float z = 1.0f + i * 0.95f, age = a * 1.7f - i * 0.1f, g = TAU * arm / 4; if (age > 0 && age < 1) pillar(m, t + i, cos(g) * z, 0, sin(g) * z, 0.28f * (1 - age), 4.5f * (float) Math.sin(3.1416f * age), GILT, SUN, 1 - age); }
            m.wave(0, 0.15f, 0, 0, 1, 0, 8f, a, SUN); m.wave(0, 0.9f, 0, 0, 0, 1, 4f, a, GILT); sparks(m, 0, 0.9f, 0, a, 5f, SUN, GILT, 34, 21);
        }
        m.sprite(SPARK, true, 0, 3.0f, 0, 2.8f * on, 0, alpha(SUN, on)); m.halo(0, 3.0f, 0, 0.3f, 2.2f, alpha(GILT, 0.7f * on));
    }

    private static void garden(MagicMesh m, float t) {
        float on = life(t, 48, 8), grow = ease(t / 12);
        circle(m, SIGIL_NATURE, 0, 0, 8f * grow, t, 12, 8, 48, HERB, MINTW);
        circle(m, SIGIL_HEAVEN, 0, 0, 3f, t, 8, 8, 48, HERB2, GILT);
        m.ring(0, 8f * grow, alpha(HERB, 0.6f * on)); m.ring(1.6f, 8f * grow, alpha(HERB2, 0)); m.turned(AURORA, true, 0, 0, 0, 0, 1, 0, 34, 7, 1f, -t * 0.02f, t * 0.004f, 0.2f, EVEN);
        for (int i = 0; i < 12; i++) { float a = i * 2.39996f, r = 0.9f + 6.4f * (float) Math.sqrt((i + 0.5f) / 12), k = ease((t - r * 1.3f) / 8) * on; if (k > 0.05f) { m.halo(cos(a) * r, 0.9f * k, sin(a) * r, 0.1f, 0.8f * k, alpha(i % 2 == 0 ? HERB : GILT, 0.55f * on)); aura(m, t + i * 5, cos(a) * r, 0, sin(a) * r, 0.3f, 1.3f * k, MINTW, HERB, HERB2, 3, on); } }
        motes(m, t, 0, 0, 7f, 3.2f, MINTW, GILT, 40, 0.14f, 0.025f, on); m.light(0, 1f, 0, 2.6f * on, HERB, 0.5f * on);
    }

    private static void cure(MagicMesh m, float t) {
        float on = life(t, 36, 8), open = ease(t / 7);
        circle(m, SIGIL_HEAVEN, 0, 0, 3.0f, t, 6, 8, 36, SKYW, SUN);
        m.sigil(SIGIL_DAWN, 0, 5.0f, 0, 0, 1, 0, 3.4f * open, t * 0.05f, 0.35f, open, smooth((t - 29) / 7), GILT, SUN);
        m.sprite(SPARK, true, 0, 5.0f, 0, 4.2f * open * on, 0, alpha(SUN, on)); m.halo(0, 5.0f, 0, 1.0f, 4.5f * open, alpha(GILT, 0.6f * on));
        pillar(m, t, 0, 0, 0, 0.8f, 5f, GILT, SUN, 0.5f * on);
        if (t > 5) for (int i = 0, n = m.some(48, 24); i < n; i++) { float a = i * 2.4f, r = 9 * (float) Math.sqrt(rnd(i, 2)), y = 4.8f * (1 - frac(t * 0.065f + rnd(i, 3))); m.streak(STREAK, true, cos(a) * r, y + 0.8f, sin(a) * r, 0, -0.8f, 0, 0.06f, alpha(SKYW, 0), alpha(i % 3 == 0 ? MINTW : SUN, on)); }
        float q = (t - 8) / 20; if (q >= 0 && q < 1) m.wave(0, 0.15f, 0, 0, 1, 0, 13f, q, CREAM);
    }

    private static void prayer(MagicMesh m, float t) {
        float on = life(t, 48, 10);
        circle(m, SIGIL_HEAVEN, 0, 0, 3.6f, t, 10, 10, 48, GILT, SUN);
        pillar(m, t, 0, 0, -0.3f, 0.85f * on, 12f, GILT, CREAM, on);
        angel(m, t, 1.6f, 2.6f * ease(t / 14), on, CREAM, SUN);
        haloRing(m, t, 3.3f, 0.9f, on);
        m.sigil(SIGIL_DAWN, 0, 2.0f, -1.0f, 0, 0, 1, 2.6f * ease(t / 12), t * 0.03f, 0.2f, clamp(t / 12), smooth((t - 40) / 8), GILT, SUN);
        motes(m, t, 0, 0, 3.4f, 5f, SUN, GILT, 34, 0.17f, 0.022f, on);
    }

    private static void prayerLight(MagicMesh m, float t) {
        float on = life(t, 20, 6);
        circle(m, SIGIL_DAWN, 0, 0, 2.2f, t, 4, 6, 20, GILT, CREAM);
        m.sprite(SOFT, true, 0, 2.9f, 0, 0.55f * on, 0, alpha(GILT, on)); m.sprite(SPARK, true, 0, 2.9f, 0, 2.0f * on, t * 0.08f, alpha(SUN, on)); m.halo(0, 2.9f, 0, 0.4f, 2.4f, alpha(GILT, 0.7f * on));
        for (int i = 0; i < 10; i++) { float a = TAU * i / 10 + t * 0.05f, len = 3.4f * ease(t / 6); for (int q = 0; q <= 6; q++) { float f = q / 6f; m.point(cos(a) * len * f, 2.9f - 1.4f * f * len / 3.4f, sin(a) * len * f, 0.16f * f + 0.02f, alpha(blend(SUN, GILT, f), on * (1 - f * 0.85f))); } m.ribbon(STREAK, true, 1f, -t * 0.08f); }
        float q = (t - 2) / 14; if (q >= 0 && q < 1) { m.wave(0, 0.15f, 0, 0, 1, 0, 9f, q, GILT); m.wave(0, 0.7f, 0, 0, 1, 0, 8f, q, CREAM); }
        motes(m, t, 0, 0, 5f, 2.6f, CREAM, GILT, 26, 0.13f, 0.035f, on);
    }

    private static void holyPrayer(MagicMesh m, float t) {
        float on = life(t, 44, 8);
        circle(m, SIGIL_HEAVEN, 0, 0, 2.3f, t, 8, 8, 44, GILT, SUN);
        haloRing(m, t, 2.6f - 0.5f * ease(t / 10), 0.9f, on);
        for (int i = 0; i < 9; i++) { float a = TAU * i / 9 + t * 0.02f, r = 2.4f - 1.4f * ease(t / 30); for (int q = 0; q <= 8; q++) { float f = q / 8f; m.point(cos(a) * r * mix(2.2f, 0.35f, f), 7f * (1 - f) + 0.1f, sin(a) * r * mix(2.2f, 0.35f, f), 0.1f * (float) Math.sin(3.1416f * f) + 0.03f, alpha(i % 3 == 0 ? SUN : i % 3 == 1 ? GILT : CREAM, on)); } m.ribbon(STREAK, true, 2f, -t * 0.12f + i * 0.2f); }
        m.halo(0, 1.2f, 0, 0.6f, 2.2f, alpha(GILT, 0.5f * on)); motes(m, t, 0, 0, 1.3f, 3f, SUN, GILT, 20, 0.12f, 0.025f, on);
    }
}
