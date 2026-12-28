package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;
import static com.newuniverse.nusmp.vfx.client.follower.magic.PartyMagic.*;

/** Shia's flowing magic: beast martial arts. Claw marks, fists with comet tails, ground cracks and a fighting aura. */
final class ShiaMagic {
    private ShiaMagic() {}


    static final java.util.Set<String> ALL = java.util.Set.of("party_shia_wind_claws", "party_shia_panther", "party_shia_tiger", "party_shia_bear", "party_shia_wind_god", "party_shia_exploding_fists", "party_shia_beast_form");

    static void draw(String move, MagicMesh m, float t) {
        switch (move.substring("party_shia_".length())) {
            case "wind_claws" -> claws(m, t);
            case "panther" -> panther(m, t);
            case "tiger" -> tiger(m, t);
            case "bear" -> bear(m, t);
            case "wind_god" -> wind(m, t);
            case "exploding_fists" -> fists(m, t);
            case "beast_form" -> form(m, t);
            default -> { }
        }
    }

    private static final int JADE = 0xFF78FFB0, JADEP = 0xFFEAFFF4, JADED = 0xFF189858, TIGO = 0xFFFF9028, TIGP = 0xFFFFE888, TIGD = 0xFFC03808, NIGHTV = 0xFF5820A0, VIOL = 0xFFC078FF, EARTH = 0xFFD89850, EARTHD = 0xFF7A4418;
    private static final float[] ANG_0 = {0.7f, -0.8f, 1.9f, -2.2f, 0.2f};

    /** Claw marks torn through the air: n bent cuts side by side. */
    private static void claw(MagicMesh m, float x, float y, float z, float k, float ang, int n, float gap, float r, int col, int pale) {
        if (k <= 0 || k >= 1) return;
        float ux = cos(ang), uy = sin(ang), px = -uy, py = ux, head = ease(k * 1.8f), tail = clamp(k * 2 - 0.8f), on = 1 - k * k;
        for (int i = 0; i < n; i++) {
            float o = (i - (n - 1) / 2f) * gap;
            for (int q = 0; q <= 12; q++) { float f = q / 12f, s = tail + (head - tail) * f, along = (s - 0.5f) * 2 * r, bend = o + 0.28f * r * (float) Math.sin(3.1416f * s); m.point(x + ux * along + px * bend, y + uy * along + py * bend, z + 0.4f * s, 0.2f * (float) Math.sin(3.1416f * f * 0.9f + 0.1f) * on + 0.015f, alpha(blend(col, pale, f), on)); }
            m.ribbon(STREAK, true, 1f, 0);
        }
    }

    private static void claws(MagicMesh m, float t) {
        circle(m, SIGIL_NATURE, 0, 0, 1.6f, t, 2, 5, 15, JADED, JADE);
        for (int i = 0; i < 5; i++) {
            float k = (t - 1 - i * 2) / 6;
            claw(m, 0, 1.2f, 3, k, ANG_0[i], 3, 0.36f, 1.7f, i % 2 == 0 ? JADE : JADED, JADEP);
            if (k > 0 && k < 1) sparks(m, 0, 1.2f, 3.3f, k, 1.5f, JADEP, JADE, 8, 90 + i);
        }
    }

    private static void tiger(MagicMesh m, float t) {
        float z = 1.0f + 3.0f * ease(t / 6), on = 1 - clamp((t - 10) / 5);
        circle(m, SIGIL_SEAL, 0, 0, 1.8f, t, 2, 5, 15, TIGD, TIGO);
        aura(m, t, 0, 1.0f, z - 0.3f, 0.9f, 1.8f, TIGP, TIGO, TIGD, 8, on);
        for (int i = 0; i <= 10; i++) { float f = i / 10f; m.point(0, 1.35f, z * f, 0.55f * f * on, alpha(blend(TIGD, TIGO, f), f * on * 0.8f)); } m.ribbon(FLAME, true, 1.4f, -t * 0.2f);
        float k = (t - 5) / 9;
        claw(m, 0, 1.2f, 4.6f, k, 0.9f, 4, 0.42f, 2.2f, TIGO, TIGP); claw(m, 0, 1.2f, 4.7f, (t - 7) / 8, 2.25f, 4, 0.42f, 2.2f, TIGD, TIGP);
        if (k > 0 && k < 1) { m.wave(0, 1.3f, 4.8f, 0, 0, 1, 3.0f, k, TIGO); sparks(m, 0, 1.3f, 4.8f, k, 3.0f, TIGP, TIGD, 26, 96); }
    }

    private static void panther(MagicMesh m, float t) {
        float front = -14 + 14 * ease(t / 7), on = 1 - clamp((t - 9) / 6);
        circle(m, SIGIL_VOID, 0, 0, 1.6f, t, 3, 5, 15, NIGHTV, VIOL);
        for (int i = 0; i < 5; i++) {                                               // streams of night behind the leap
            float ox = (rnd(i, 1) - 0.5f) * 1.4f, oy = 0.3f + 1.4f * rnd(i, 2), len = 4 + 4 * rnd(i, 3);
            for (int q = 0; q <= 8; q++) { float f = q / 8f; m.point(ox + 0.15f * sin(f * 7 + t * 0.6f + i), oy, front - len * (1 - f), (i == 0 ? 0.6f : 0.16f) * f * on + 0.01f, alpha(blend(NIGHTV, i % 2 == 0 ? VIOL : 0xFFE8D0FF, f), f * on)); }
            m.ribbon(i == 0 ? FLAME : STREAK, true, 1.4f, -t * 0.2f);
        }
        for (int s = -1; s <= 1; s += 2) m.sprite(SPARK, true, s * 0.3f, 1.25f, front + 1.6f, 0.55f * on, 0, alpha(0xFFFFF0A0, on));
        claw(m, 0, 1.1f, 0.8f, (t - 6) / 7, 1.2f, 3, 0.4f, 1.7f, VIOL, JADEP);
        float a = (t - 6) / 9; if (a >= 0 && a < 1) m.wave(0, 0.1f, 0, 0, 1, 0, 3.5f, a, VIOL);
    }

    private static void bear(MagicMesh m, float t) {
        float on = life(t, 24, 6);
        circle(m, SIGIL_SEAL, 0, 0, 3.0f, t, 3, 6, 24, EARTHD, EARTH);
        aura(m, t, 0, 1.4f, -0.3f, 1.3f, 2.8f, TIGP, EARTH, EARTHD, 10, on);
        float drop = (float) Math.pow(clamp((t - 4) / 4), 2);
        if (t > 3 && t < 11) for (int s = -1; s <= 1; s += 2) { for (int q = 0; q <= 8; q++) { float f = q / 8f; m.point(s * 2.0f, 3.0f - 2.6f * drop * f + 1.2f * (1 - f), 1.2f, 0.7f * f, alpha(blend(EARTHD, TIGP, f), f)); } m.ribbon(FLAME, true, 1f, -t * 0.2f); }
        for (int s = -1; s <= 1; s += 2) impact(m, s * 2.0f, 1.2f, (t - 8) / 11, 2.6f, TIGP, EARTH, EARTHD, true);
        float b = (t - 8) / 11;
        if (b >= 0 && b < 1) {
            for (int i = 0; i < 10; i++) { float g = TAU * i / 10 + 0.15f, reach = 4.8f * ease(b * 2); for (int k = 0; k <= 6; k++) { float f = k / 6f, w = k == 0 ? 0 : (rnd(i * 7 + k, 2) - 0.5f) * 0.8f; m.point(cos(g) * reach * f - sin(g) * w, 0.12f, sin(g) * reach * f + cos(g) * w, 0.2f * (1 - f) + 0.02f, alpha(blend(TIGP, TIGO, f), 1 - b)); } m.ribbon(STREAK, true, 1f, 0); }
            m.wave(0, 0.2f, 0, 0, 1, 0, 9f, b, EARTH);
        }
    }

    private static void wind(MagicMesh m, float t) {
        float on = life(t, 30, 8), up = ease(t / 10);
        circle(m, SIGIL_STORM, 0, 0, 4.4f, t, 5, 7, 30, JADED, JADE);
        for (int i = 0; i < 7; i++) {
            float r0 = i < 4 ? 2.0f : 4.2f;
            for (int q = 0; q <= 20; q++) { float f = q / 20f, a = TAU * i / 4.3f + t * (i < 4 ? 0.55f : -0.35f) - f * 4f, r = r0 * (0.5f + 0.5f * f) * up; m.point(cos(a) * r, (i < 4 ? 4.6f : 1.8f) * f * up + 0.15f, sin(a) * r, (i < 4 ? 0.34f : 0.18f) * (float) Math.sin(3.1416f * f * 0.94f) + 0.02f, alpha(blend(JADED, i % 2 == 0 ? JADEP : JADE, f), on)); }
            m.ribbon(i < 4 ? FLAME : STREAK, true, 1.8f, -t * 0.15f + i * 0.2f);
        }
        m.halo(0, 4.4f, 0, 0.7f, 2.0f, alpha(JADE, 0.8f * on)); for (int s = -1; s <= 1; s += 2) m.sprite(SPARK, true, s * 0.35f, 4.5f, 0.3f, 0.8f * on, 0, alpha(JADEP, on));
        for (int k = 0; k < 3; k++) claw(m, 0, 2.4f, 1.6f, (t - 6 - k * 6) / 9, 0.6f + k * 1.9f, 3, 0.45f, 2.6f, JADE, JADEP);
        float a = (t - 4) / 16; if (a >= 0 && a < 1) m.wave(0, 0.2f, 0, 0, 1, 0, 7f, a, JADE);
    }

    private static void fists(MagicMesh m, float t) {
        circle(m, SIGIL_SEAL, 0, 0, 1.8f, t, 2, 4, 17, TIGD, TIGP);
        aura(m, t, 0, 0, 0, 0.6f, 2.2f, TIGP, TIGO, TIGD, 7, life(t, 17, 4));
        for (int i = 0; i < 6; i++) {
            float k = (t - 1 - i * 1.7f) / 4;
            if (k < 0 || k >= 2) continue;
            float x = (rnd(i, 1) - 0.5f) * 2.0f, y = 0.8f + rnd(i, 2) * 1.2f, z = 1.4f + 2.6f * ease(k * 1.6f);
            if (k < 0.9f) { for (int q = 0; q <= 8; q++) { float f = q / 8f; m.point(x * f, 1.3f + (y - 1.3f) * f, 0.6f + (z - 0.6f) * f, 0.45f * f * f + 0.01f, alpha(blend(TIGD, i % 2 == 0 ? TIGP : TIGO, f), f)); } m.ribbon(FLAME, true, 1f, -t * 0.25f); m.sprite(SPARK, true, x, y, z, 0.9f, i + t * 0.3f, TIGP); }
            float e = (k - 0.5f) / 1.2f;
            if (e >= 0 && e < 1) { m.wave(x, y, 4, 0, 0, 1, 1.8f, e, TIGO); sparks(m, x, y, 4, e, 1.8f, TIGP, TIGD, 14, 100 + i); m.sprite(SPARK, true, x, y, 4, 2.0f * (1 - e), i, alpha(TIGP, 1 - e)); }
        }
    }

    private static void form(MagicMesh m, float t) {
        float on = life(t, 44, 8);
        circle(m, SIGIL_SEAL, 0, 0, 2.4f, t, 5, 8, 44, TIGD, TIGO);
        aura(m, t, 0, 0, 0, 0.85f, 3.6f, TIGP, TIGO, TIGD, 14, on);
        float big = ease((t - 4) / 9) * on;
        for (int s = -1; s <= 1; s += 2) {                                          // the beast's ears and eyes standing in the aura
            for (int q = 0; q <= 8; q++) { float f = q / 8f; m.point(s * (0.55f + 0.35f * f), 3.3f + 1.2f * f, -0.3f, 0.34f * (1 - f) * big + 0.01f, alpha(blend(TIGP, TIGD, f), big)); } m.ribbon(FLAME, true, 1f, -t * 0.1f);
            m.sprite(SPARK, true, s * 0.35f, 3.2f, -0.2f, 0.8f * big, 0, alpha(0xFFFFF8C0, big));
        }
        for (int k = 0; k < 2; k++) { float a = (t - 4 - k * 12) / 18; if (a >= 0 && a < 1) m.wave(0, 0.2f, 0, 0, 1, 0, 5.5f, a, TIGO); }
        if (t > 6 && t < 30) for (int s = -1; s <= 1; s += 2) claw(m, s * 1.4f, 1.4f, 0.3f, (t % 12) / 12, s * 1.2f, 3, 0.26f, 0.9f, TIGO, TIGP);
    }
}
