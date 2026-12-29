package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;
import static com.newuniverse.nusmp.vfx.client.follower.magic.PartyMagic.*;

/** Merle's flowing magic: the golem engineer. Cyan core energy over her solid stone and brass: exhaust, shock rings, hex edges, beams. */
final class MerleMagic {
    private MerleMagic() {}


    static final java.util.Set<String> ALL = java.util.Set.of("party_merle_golem_arm", "party_merle_rock_shell", "party_merle_rubble_throw", "party_merle_rocket_arm", "party_merle_vibration_fist", "party_merle_shell_shield", "party_merle_repair_kit", "party_merle_dungeon_master", "party_merle_super_combine", "party_merle_eye_beams", "party_merle_rail_cannon");

    static void draw(String move, MagicMesh m, float t) {
        switch (move.substring("party_merle_".length())) {
            case "golem_arm" -> arm(m, t);
            case "rock_shell" -> rock(m, t);
            case "rubble_throw" -> rubble(m, t);
            case "rocket_arm" -> rocket(m, t);
            case "vibration_fist" -> vibe(m, t);
            case "shell_shield" -> shield(m, t);
            case "repair_kit" -> repair(m, t);
            case "dungeon_master" -> dungeon(m, t);
            case "super_combine" -> combine(m, t);
            case "eye_beams" -> eyes(m, t);
            case "rail_cannon" -> rail(m, t);
            default -> { }
        }
    }

    private static final int CORE = 0xFF50E8FF, COREP = 0xFFDCFCFF, CORED = 0xFF1470C0, DUST = 0xFFC8A878, DUSTD = 0xFF786048, JETH = 0xFFFFE090, JET = 0xFFFF8428, JETD = 0xFFC03008, LASER = 0xFFFF4830, BRASS = 0xFFFFC850;
    private static final float[] YS_0 = {0.55f, 1.35f, 2.1f};
    private static final float[] KS_1 = {1f, 0.95f, 0.7f};
    private static final float[][] G_2 = {{-0.7f, 2.4f, 0.6f}, {0.35f, 2.95f, 0.45f}, {0.8f, 1.9f, 0.3f}};
    private static final float[][] TO_3 = {{0, 2.4f}, {-1.5f, 1.6f}, {1.5f, 1.6f}, {-0.75f, 0.35f}, {0.75f, 0.35f}, {0, 3.6f}};

    private static void dust(MagicMesh m, float t, float x, float z, float r, float age, int n) {
        if (age <= 0 || age >= 1) return;
        for (int i = 0, c = m.some(n, n / 2); i < c; i++) { float g = TAU * i / c + rnd(i, 3), d = r * ease(age) * (0.5f + 0.5f * rnd(i, 4)); m.sprite(SMOKE, false, x + cos(g) * d, 0.3f + 1.1f * age * rnd(i, 5), z + sin(g) * d, 0.35f + 0.6f * age, g + t * 0.03f, alpha(i % 2 == 0 ? DUST : DUSTD, 0.75f * (1 - age))); }
    }

    private static void arm(MagicMesh m, float t) {
        float z = t < 8 ? 1 + 6 * ease(t / 5) : 7 - 5.5f * clamp((t - 8) / 6), on = 1 - clamp((t - 15) / 3);
        circle(m, SIGIL_CLOCK, 0, 0, 1.6f, t, 3, 4, 18, CORED, CORE);
        for (int k = 0; k < 2; k++) { for (int i = 0; i <= 18; i++) { float f = i / 18f, zz = 0.5f + (z - 0.5f) * f, a = zz * 2.2f - t * 0.8f + 3.1416f * k; m.point(cos(a) * 0.32f, 1.35f + sin(a) * 0.32f, zz, 0.05f + 0.08f * f, alpha(blend(CORED, COREP, f), on * f)); } m.ribbon(STREAK, true, 2f, -t * 0.2f); }
        m.halo(0, 1.35f, z + 0.6f, 0.3f, 1.3f, alpha(CORE, on * 0.8f));
        float a = (t - 5) / 8; if (a >= 0 && a < 1) { m.wave(0, 1.35f, z + 0.6f, 0, 0, 1, 2.6f, a, CORE); m.wave(0, 1.35f, z + 0.6f, 0, 0, 1, 1.7f, a, COREP); sparks(m, 0, 1.35f, 7.5f, a, 2.4f, COREP, CORE, 20, 61); }
    }

    private static void rubble(MagicMesh m, float t) {
        circle(m, SIGIL_SEAL, 0, 0, 1.8f, t, 3, 4, 19, DUSTD, DUST);
        for (int i = 0; i < 7; i++) {
            float q = (t - 1 - i * 0.6f) / 9;
            if (q <= 0 || q >= 1) continue;
            for (int k = 0; k <= 8; k++) { float f = k / 8f, p = Math.max(0, q - 0.28f * (1 - f)); m.point((rnd(i, 2) - 0.5f) * 2 * p, 1.4f + 1.4f * (float) Math.sin(3.1416f * p) * (0.4f + rnd(i, 3)), 1 + 11 * p, 0.2f * f, alpha(blend(DUSTD, JETH, f), f * 0.9f)); }
            m.ribbon(FLAME, true, 1f, -t * 0.12f);
        }
        float a = (t - 10) / 9; impact(m, 0, 12, a, 2.8f, JETH, DUST, DUSTD, true); dust(m, t, 0, 12, 3.4f, a, 16);
    }

    private static void rocket(MagicMesh m, float t) {
        circle(m, SIGIL_CLOCK, 0, 0, 1.8f, t, 3, 4, 18, JETD, JETH);
        float z = 1.2f + 11 * clamp(t / 9);
        if (t < 10) {
            float back = Math.min(z - 0.6f, 5.5f);
            for (int k = 0; k < 3; k++) { for (int i = 0; i <= 12; i++) { float f = i / 12f, zz = z - 0.7f - back * (1 - f), a = TAU * k / 3 + zz * 1.6f - t; m.point(cos(a) * 0.3f * (1.4f - f), 1.35f + sin(a) * 0.3f * (1.4f - f), zz, (0.45f - k * 0.08f) * f + 0.02f, alpha(blend(JETD, k == 0 ? JETH : JET, f), f)); } m.ribbon(FLAME, true, 1.4f, -t * 0.2f + k * 0.3f); }
            m.halo(0, 1.35f, z - 0.8f, 0.2f, 1.4f, alpha(JET, 0.9f)); m.sprite(SPARK, true, 0, 1.35f, z - 0.9f, 1.3f, t * 0.4f, JETH);
        }
        dust(m, t, 0, 1.2f, 1.8f, t / 12, 10);
        impact(m, 0, 12, (t - 9) / 9, 3.4f, JETH, JET, JETD, true);
    }

    private static void vibe(MagicMesh m, float t) {
        circle(m, SIGIL_CLOCK, 0, 0, 2.8f, t, 3, 4, 18, CORED, CORE);
        float down = clamp(t / 4), on = 1 - clamp((t - 13) / 5);
        if (t < 8) { for (int i = 0; i <= 8; i++) { float f = i / 8f; m.point(0, 6 - 5.2f * down * f, 1.2f, 0.55f * f * (1 - clamp((t - 4) / 4)), alpha(blend(CORE, COREP, f), f)); } m.ribbon(STREAK, true, 1f, -t * 0.2f); }
        impact(m, 0, 1.2f, (t - 4) / 11, 3.0f, COREP, CORE, CORED, false);
        for (int k = 0; k < 4; k++) { float a = (t - 3 - k * 2.2f) / 9; if (a >= 0 && a < 1) m.wave(0, 0.12f + 0.3f * k, 0, 0, 1, 0, 9f - k, a, k % 2 == 0 ? CORE : COREP); }
        for (int i = 0; i < 8; i++) { float g = TAU * i / 8 + 0.2f, reach = 4.5f * ease((t - 4) / 5); if (t < 4) break; for (int k = 0; k <= 6; k++) { float f = k / 6f, w = k == 0 ? 0 : (rnd(i * 7 + k, 2) - 0.5f) * 0.8f; m.point(cos(g) * reach * f - sin(g) * w, 0.12f, sin(g) * reach * f + cos(g) * w, 0.13f * (1 - f) + 0.015f, alpha(blend(COREP, CORE, f), on)); } m.ribbon(STREAK, true, 1f, -t * 0.1f); }
        dust(m, t, 0, 0, 4f, (t - 4) / 14, 16);
    }

    /** The light edges of the hexagon plates the solid part of the shell is made of. */
    private static void shell(MagicMesh m, float t, float r, int col, int pale) {
        float on = life(t, 48, 8);
        if (on <= 0.02f) return;
        for (int row = 0; row < 3; row++) for (int i = 0; i < 6; i++) {
            float an = TAU * (i + row * 0.5f) / 6 + t * 0.03f, rr = r * KS_1[row] * (1 + 1.2f * (1 - ease(t / 7))), dx = cos(an), dz = sin(an), glint = 0.55f + 0.45f * sin(t * 0.3f + i + row * 2);
            for (int j = 0; j <= 6; j++) { float a = TAU * j / 6, s = cos(a) * 0.4f * on; m.point(dx * rr * 1.02f - dz * s, YS_0[row] + sin(a) * 0.4f * on, dz * rr * 1.02f + dx * s, 0.085f, alpha(blend(col, pale, glint), on)); }
            m.ribbon(SOFT, true, 1f, 0);
        }
        m.sigil(SIGIL_CLOCK, 0, 2.95f, 0, 0, 1, 0, 0.75f * on, -t * 0.09f, 0.06f, 1, 0, col, pale); m.halo(0, 2.95f, 0, 0.4f, 1.0f, alpha(col, 0.5f * on));
        m.shell(SOFT, true, 0, 1.3f, 0, r * 1.05f * on, t * 0.012f, alpha(col, 0.2f * on), RIM);
        float a = (t - 2) / 14; if (a >= 0 && a < 1) m.wave(0, 0.15f, 0, 0, 1, 0, r * 2.6f, a, col);
    }

    private static void rock(MagicMesh m, float t) { circle(m, SIGIL_SEAL, 0, 0, 2.0f, t, 6, 8, 48, DUSTD, BRASS); shell(m, t, 1.5f, BRASS, COREP); dust(m, t, 0, 0, 2.4f, t / 16, 12); }

    private static void shield(MagicMesh m, float t) { circle(m, SIGIL_CLOCK, 0, 0, 2.8f, t, 8, 8, 48, CORED, CORE); shell(m, t, 2.0f, CORE, COREP); }

    private static void repair(MagicMesh m, float t) {
        float on = life(t, 30, 7);
        circle(m, SIGIL_CLOCK, 0, 0, 1.7f, t, 5, 7, 30, CORED, 0xFFA8FFD0);
        for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = TAU * i / n + t * 0.1f, e = frac(t * 0.05f + rnd(i, 1)), x = cos(a), z = sin(a), y = 0.2f + 2.2f * e, k = 0.2f * on * (1 - e * 0.5f); m.streak(STREAK, true, x - k, y, z, 2 * k, 0, 0, k * 0.35f, alpha(0xFFA8FFD0, on * (1 - e)), alpha(COREP, on * (1 - e))); m.streak(STREAK, true, x, y - k, z, 0, 2 * k, 0, k * 0.35f, alpha(COREP, on * (1 - e)), alpha(0xFFA8FFD0, on * (1 - e))); }
        for (float[] c : G_2) { m.halo(c[0], c[1], 0, c[2] * on, c[2] * 2 * on, alpha(BRASS, 0.6f * on)); for (int k = 0; k < 2; k++) m.sprite(SPARK, true, c[0] + cos(t * 0.7f + k * 3) * c[2], c[1] + sin(t * 0.7f + k * 3) * c[2], 0.05f, 0.35f * on, t * 0.2f, BRASS); }
    }

    private static void dungeon(MagicMesh m, float t) {
        float on = life(t, 48, 8);
        circle(m, SIGIL_CLOCK, 0, 0, 3.6f, t, 10, 8, 48, CORED, CORE);
        for (int i = 0; i < 8; i++) {
            float a = TAU * i / 8, b = TAU * (i + 1) / 8, x = cos(a) * 3.2f, z = sin(a) * 3.2f, h = 2.2f * ease((t - i) / 10) * on;
            if (h <= 0.1f) continue;
            m.sprite(SPARK, true, x, h + 0.3f, z, 0.8f * on, t * 0.1f + i, COREP); m.halo(x, h + 0.3f, z, 0.1f, 0.7f, alpha(CORE, 0.8f * on));
            for (int k = 0; k <= 10; k++) { float f = k / 10f, g = a + (b - a) * f; m.point(cos(g) * 3.2f, h + 0.3f - 0.5f * (float) Math.sin(3.1416f * f) + 0.06f * sin(t + f * 20), sin(g) * 3.2f, 0.07f, alpha(CORE, on)); }
            m.ribbon(STREAK, true, 2f, -t * 0.15f);
            float q = (t - i - 8) / 8; if (q >= 0 && q < 1) dust(m, t, x, z, 1.2f, q, 6);
        }
        m.sigil(SIGIL_CLOCK, 0, 3.6f, 0, 0, 1, 0, 1.6f * ease(t / 12) * on, -t * 0.08f, 0.1f, 1, 0, CORE, COREP);
        pillar(m, t, 0, 0, 0, 0.45f, 5f, CORE, COREP, 0.5f * on); motes(m, t, 0, 0, 3f, 3f, COREP, CORE, 22, 0.12f, 0.03f, on);
    }

    private static void combine(MagicMesh m, float t) {
        float on = life(t, 48, 8);
        circle(m, SIGIL_CLOCK, 0, 0, 3.0f, t, 8, 8, 48, CORED, CORE);
        for (int i = 0; i < 6; i++) {                                              // each golem part rides in on a beam of core light
            float a = (t - i * 1.5f) / 9, dx = cos(TAU * i / 6), dy = 0.5f, dz = sin(TAU * i / 6);
            if (a <= 0 || a >= 1.5f) continue;
            float d = 6 * (1 - ease(a)), fade = 1 - clamp((a - 1) / 0.5f);
            for (int k = 0; k <= 8; k++) { float f = k / 8f, e = d + 3.5f * (1 - f); m.point(TO_3[i][0] + dx * e, TO_3[i][1] + dy * e, -0.9f + dz * e, 0.22f * f, alpha(blend(CORED, COREP, f), f * fade)); }
            m.ribbon(STREAK, true, 1f, -t * 0.2f);
        }
        float b = (t - 14) / 10;
        if (b >= 0 && b < 1) { m.wave(0, 1.8f, -0.9f, 0, 0, 1, 4.5f, b, CORE); m.wave(0, 0.2f, 0, 0, 1, 0, 9f, b, COREP); m.light(0, 2f, -0.9f, 3f * (1 - b), CORE, 0.8f * (1 - b)); sparks(m, 0, 2f, -0.9f, b, 4f, COREP, BRASS, 30, 67); }
        if (t > 14) { aura(m, t, 0, 0, -0.6f, 1.2f, 3.4f, COREP, CORE, CORED, 8, 0.7f * on); m.sigil(SIGIL_CLOCK, 0, 2.2f, -1.6f, 0, 0, 1, 2.2f * ease((t - 14) / 8), t * 0.05f, 0.1f, 1, 1 - on, CORE, COREP); }
    }

    private static void eyes(MagicMesh m, float t) {
        circle(m, SIGIL_CLOCK, 0, 0, 1.8f, t, 4, 6, 24, 0xFFA01808, LASER);
        float on = life(t, 24, 6);
        for (int s = -1; s <= 1; s += 2) {
            float x = s * 0.32f;
            m.halo(x, 2.68f, -0.38f, 0.1f, 0.7f, alpha(LASER, on)); m.sprite(SPARK, true, x, 2.68f, -0.36f, 1.1f * on, t * 0.3f * s, JETH);
            if (t <= 4 || t >= 19) continue;
            float ex = s * (3.5f - 7 * clamp((t - 4) / 14));
            for (int k = 0; k < 2; k++) { for (int i = 0; i <= 10; i++) { float f = i / 10f; m.point(x + (ex - x) * f, 2.68f + (0.2f - 2.68f) * f, -0.4f + 7.4f * f, (k == 0 ? 0.24f : 0.09f) * (0.6f + 0.4f * f), k == 0 ? alpha(LASER, 0.9f) : JETH); } m.ribbon(k == 0 ? FLAME : SOFT, true, 3f, -t * 0.3f); }
            m.halo(ex, 0.3f, 7, 0.2f, 1.2f, alpha(JET, 1)); sparks(m, ex, 0.3f, 7, frac(t * 0.25f + s * 0.5f), 1.4f, JETH, LASER, 10, 71 + s);
            for (int q = 1; q <= 4; q++) { float age = q / 4f, px = s * (3.5f - 7 * clamp((t - 4 - q * 2) / 14)); if (t - q * 2 > 4) aura(m, t + q * 3, px, 0, 7, 0.25f, 1.2f * (1 - age * 0.7f), JETH, JET, JETD, 2, 1 - age * 0.8f); }
        }
    }

    private static void rail(MagicMesh m, float t) {
        circle(m, SIGIL_CLOCK, 0, 0, 2.0f, t, 3, 5, 19, CORED, CORE);
        float charge = clamp(t / 6), on = 1 - clamp((t - 13) / 6);
        for (int i = 0; i < 4; i++) m.sigil(SIGIL_CLOCK, 0, 1.35f, 1.2f + i * 0.75f, 0, 0, 1, (0.65f - i * 0.06f) * ease(t / 4) * on, t * 0.6f * (i % 2 == 0 ? 1 : -1), 0.02f, 1, 0, CORE, COREP);
        if (t < 7) {
            for (int i = 0, n = m.some(14, 8); i < n; i++) { float g = TAU * rnd(i, 1), e = frac(t * 0.18f + rnd(i, 2)), r = 1.6f * (1 - e); m.streak(STREAK, true, cos(g) * r, 1.35f + sin(g) * r, 1.6f, -cos(g) * 0.4f, -sin(g) * 0.4f, 0, 0.07f, alpha(CORE, 0), alpha(COREP, e)); }
            m.sprite(SPARK, true, 0, 1.35f, 1.65f, 1.6f * charge, t * 0.4f, COREP); m.halo(0, 1.35f, 1.6f, 0.3f * charge, 1.0f * charge, alpha(CORE, 1));
        } else if (on > 0.02f) {
            for (int k = 0; k < 2; k++) { for (int i = 0; i <= 14; i++) { float f = i / 14f; m.point(0, 1.35f, 1.6f + 10.8f * f, (k == 0 ? 0.55f : 0.2f) * on, k == 0 ? alpha(CORE, 0.85f * on) : alpha(COREP, on)); } m.ribbon(k == 0 ? FLAME : SOFT, true, 3f, -t * 0.35f); }
            for (int k = 0; k < 2; k++) { for (int i = 0; i <= 28; i++) { float f = i / 28f, a = f * 22 - t * 1.4f + 3.1416f * k; m.point(cos(a) * 0.55f, 1.35f + sin(a) * 0.55f, 1.6f + 10.8f * f, 0.06f * on, alpha(COREP, on)); } m.ribbon(STREAK, true, 3f, 0); }
            for (int i = 0; i < 4; i++) m.wave(0, 1.35f, 2.5f + i * 3f, 0, 0, 1, 1.6f, clamp((t - 7 - i) / 8), CORE);
        }
        impact(m, 0, 12.4f, (t - 8) / 11, 3.0f, COREP, CORE, CORED, false);
    }
}
