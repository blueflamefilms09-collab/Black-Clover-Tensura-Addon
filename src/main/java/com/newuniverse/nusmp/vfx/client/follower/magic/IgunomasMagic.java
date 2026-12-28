package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;
import static com.newuniverse.nusmp.vfx.client.follower.magic.PartyMagic.*;

/** Igunomas's flowing magic: the spear and the sea. Water crescents, lance streaks, whirlpools, the water dragon, the parted current. */
final class IgunomasMagic {
    private IgunomasMagic() {}


    static final java.util.Set<String> ALL = java.util.Set.of("party_igunomas_fierce_slash", "party_igunomas_tide_step", "party_igunomas_thrust", "party_igunomas_whirlpool", "party_igunomas_water_dragon", "party_igunomas_riptide", "party_igunomas_leg_sweep");

    static void draw(String move, MagicMesh m, float t) {
        switch (move.substring("party_igunomas_".length())) {
            case "fierce_slash" -> fierce(m, t);
            case "tide_step" -> step(m, t);
            case "thrust" -> thrust(m, t);
            case "whirlpool" -> whirl(m, t);
            case "water_dragon" -> dragon(m, t);
            case "riptide" -> rip(m, t);
            case "leg_sweep" -> sweep(m, t);
            default -> { }
        }
    }

    private static final int WAT = 0xFF38C8F8, WATP = 0xFFE0FAFF, WATD = 0xFF1458B8, DEEPW = 0xFF082A68, FOAM = 0xFFFFFFFF;
    private static final float[][] AT_0 = {{-0.5f, 1.6f}, {0.5f, 1.0f}, {0, 1.35f}};

    private static void spray(MagicMesh m, float t, float x, float y, float z, float age, float r, int n, int seed) {
        if (age <= 0 || age >= 1) return;
        sparks(m, x, y, z, age, r, WATP, WATD, n, seed);
        for (int i = 0, c = m.some(n / 2, n / 4); i < c; i++) { float g = TAU * rnd(i, seed), d = r * 0.8f * ease(age) * rnd(i, seed + 1), k = 0.07f + 0.08f * rnd(i, seed + 2); m.sprite(SOFT, true, x + cos(g) * d, y + 1.6f * age * (1 - age) * rnd(i, seed + 3), z + sin(g) * d, k * 2, 0, alpha(WATP, 1 - age)); }
    }

    private static void fierce(MagicMesh m, float t) {
        float q = ease((t - 1) / 7), on = 1 - clamp((t - 9) / 5);
        circle(m, SIGIL_FROST, 0, 0, 2.0f, t, 2, 5, 14, WATD, WAT);
        float from = clamp(q - 0.6f);
        if (t > 1.5f) { slash(m, 0, 1.25f, 0, 0, 0, 1, 1, 0, 0, 3.8f, 1.15f * on, (-1.3f + 2.6f * from) / TAU, (-1.3f + 2.6f * q) / TAU, WAT, FOAM, on); slash(m, 0, 0.75f, 0, 0, 0, 1, 1, 0, 0, 2.9f, 0.45f * on, (-1.3f + 2.6f * from) / TAU, (-1.3f + 2.6f * q) / TAU, WATD, WATP, on); }
        spray(m, t, 0, 1.2f, 3.4f, (t - 5) / 9, 2.6f, 20, 81);
    }

    private static void thrust(MagicMesh m, float t) {
        circle(m, SIGIL_FROST, 0, 0, 1.6f, t, 2, 5, 16, WATD, WAT);
        for (int i = 0; i < 3; i++) {
            float k = (t - 1 - i * 3) / 4;
            if (k <= 0 || k >= 1.8f) continue;
            float x = AT_0[i][0], y = AT_0[i][1], z = 1.4f + 3.8f * ease(k), fade = 1 - clamp((k - 0.8f));
            for (int q = 0; q <= 8; q++) { float f = q / 8f; m.point(x * (1 - f * 0.5f), y, 0.6f + (z - 0.6f) * f, 0.3f * f * fade + 0.01f, alpha(blend(WATD, WATP, f), fade * f)); }
            m.ribbon(STREAK, true, 1f, -t * 0.2f);
            m.sprite(SPARK, true, x * 0.5f, y, z, 1.0f * fade, i, WATP);
            float a = (t - 3 - i * 3) / 7; if (a >= 0 && a < 1) { m.wave(x * 0.5f, y, 4.4f, 0, 0, 1, 1.5f, a, WAT); spray(m, t, x * 0.4f, y, 5, a, 1.4f, 12, 82 + i); }
        }
    }

    private static void current(MagicMesh m, float t, float front, float len, float on) {
        for (int i = 0; i < 2; i++) {                                               // two coils of water left along the path
            for (int q = 0; q <= 22; q++) { float f = q / 22f, z = front - len * (1 - f), a = z * 1.6f + 3.1416f * i - t * 0.6f; m.point(sin(a) * 0.65f, 0.9f + cos(a) * 0.5f, z, 0.3f * f * on + 0.01f, alpha(blend(WATD, i == 0 ? WATP : WAT, f), on * f)); }
            m.ribbon(FLAME, true, 1.6f, -t * 0.15f);
        }
    }

    private static void step(MagicMesh m, float t) {
        float front = -8 + 8 * ease(t / 7), on = 1 - clamp((t - 9) / 6);
        circle(m, SIGIL_FROST, 0, 0, 1.5f, t, 3, 5, 15, WATD, WAT);
        current(m, t, front, 6f, on);
        m.wave(0, 1.0f, front, 0, 0, 1, 1.6f, clamp(t / 9), WATP); m.halo(0, 1.0f, front, 0.4f, 1.3f, alpha(WAT, on));
        spray(m, t, 0, 0.8f, 0, (t - 5) / 10, 2.2f, 18, 84);
        for (int i = 0, n = m.some(12, 6); i < n; i++) m.halo((rnd(i, 1) - 0.5f) * 1.4f, 0.3f + 1.4f * rnd(i, 2), front - 7 * rnd(i, 3), 0.08f, 0.18f, alpha(WATP, on));
    }

    private static void whirl(MagicMesh m, float t) {
        float on = life(t, 30, 8);
        circle(m, SIGIL_FROST, 0, 0, 6.0f, t, 6, 8, 30, DEEPW, WAT);
        m.ring(0, 6.0f * ease(t / 8), alpha(WATD, 0.8f * on)); m.ring(0.7f, 2.6f, alpha(WAT, 0.55f * on)); m.turned(AURORA, true, 0, 0, 0, 0, 1, 0, 34, 4, 1f, -t * 0.06f, -t * 0.09f, 0.35f, EVEN);
        for (int k = 0; k < 5; k++) {
            for (int q = 0; q <= 26; q++) { float f = q / 26f, a = TAU * k / 5 + f * 6 - t * 0.45f, r = (5.8f - 4.8f * f) * ease(t / 7); m.point(cos(a) * r, 0.15f + 2.6f * f * f, sin(a) * r, 0.42f * (float) Math.sin(3.1416f * f * 0.92f) * on + 0.02f, alpha(blend(WATD, k % 2 == 0 ? WATP : WAT, f), on)); }
            m.ribbon(FLAME, true, 2f, -t * 0.14f + k * 0.2f);
        }
        pillar(m, t, 0, 0, 0, 0.5f, 4.5f, WAT, WATP, 0.6f * on);
        spray(m, t, 0, 2.4f, 0, frac(t / 15), 2.4f, 16, 85);
    }

    private static void dragon(MagicMesh m, float t) {
        float z = 1.2f + 11 * clamp((t - 1) / 10), fade = 1 - clamp((t - 14) / 6);
        circle(m, SIGIL_DRAGON, 0, 0, 2.2f, t, 3, 6, 21, WATD, WAT);
        if (fade > 0) {
            for (int k = 0; k < 3; k++) {
                for (int i = 0; i <= 22; i++) { float f = i / 22f, zz = z - Math.min(z - 0.8f, 7f) * (1 - f), a = zz * 0.9f + (k == 0 ? 0 : TAU * k / 3 + t * 0.8f), r = k == 0 ? 0 : 0.5f * (1 - f * 0.5f); m.point(sin(zz * 0.9f) * 0.65f + cos(a) * r, 1.35f + cos(zz * 0.9f) * 0.45f + sin(a) * r, zz, (k == 0 ? 0.75f : 0.2f) * f * fade + 0.02f, alpha(blend(DEEPW, k == 0 ? WAT : WATP, f), fade * (0.35f + 0.65f * f))); }
                m.ribbon(FLAME, true, 1.8f, -t * 0.14f + k * 0.3f);
            }
            float hx = sin(z * 0.9f) * 0.65f, hy = 1.35f + cos(z * 0.9f) * 0.45f;
            m.halo(hx, hy, z, 0.4f, 1.6f, alpha(WAT, fade));
            for (int s = -1; s <= 1; s += 2) { m.sprite(SPARK, true, hx + s * 0.3f, hy + 0.2f, z + 0.5f, 0.5f * fade, 0, alpha(FOAM, fade)); for (int i = 0; i <= 8; i++) { float f = i / 8f; m.point(hx + s * (0.4f + 1.2f * f), hy + 0.1f + 0.3f * sin(f * 6 + t), z - 2.2f * f, 0.11f * (1 - f) * fade + 0.01f, alpha(WATP, fade * (1 - f))); } m.ribbon(STREAK, true, 1f, -t * 0.2f); }
        }
        float a = (t - 11) / 9; impact(m, 0, 12, a, 3.4f, WATP, WAT, WATD, false); spray(m, t, 0, 1.2f, 12, a, 3.6f, 30, 86);
    }

    private static void rip(MagicMesh m, float t) {
        float front = -12 + 12 * ease(t / 7), on = 1 - clamp((t - 10) / 7);
        circle(m, SIGIL_FROST, 0, 0, 1.8f, t, 3, 6, 17, WATD, WAT);
        for (int s = -1; s <= 1; s += 2) {                                          // the current splits: two walls of water
            float len = Math.min(10f, front + 12);
            for (int q = 0; q <= 18; q++) { float f = q / 18f, z = front - len * (1 - f), h = (0.6f + 1.5f * (float) Math.sin(3.1416f * (0.15f + 0.85f * f))) * on; m.point(s * (1.1f + 0.8f * (1 - f)), h * 0.5f + 0.1f * sin(z * 2 + t), z, h * 0.55f, alpha(blend(WATD, WAT, f), 0.9f * on * (0.3f + 0.7f * f))); }
            m.blade(FLAME, true, 0, 0, s * 0.45f, 1, 0);
            for (int q = 0; q <= 18; q++) { float f = q / 18f, z = front - len * (1 - f), h = (0.6f + 1.5f * (float) Math.sin(3.1416f * (0.15f + 0.85f * f))) * on; m.point(s * (1.1f + 0.8f * (1 - f) + 0.45f * h * 0.55f), h * 1.02f + 0.1f * sin(z * 2 + t), z, 0.09f * f + 0.01f, alpha(FOAM, on * f)); }
            m.ribbon(STREAK, true, 2f, -t * 0.2f);
        }
        for (int q = 0; q <= 10; q++) { float f = q / 10f; m.point(0, 1.1f, front - 4 + 5.6f * f, 0.22f * f * on + 0.01f, alpha(blend(WAT, FOAM, f), on * f)); } m.ribbon(STREAK, true, 1f, -t * 0.25f);
        m.sprite(SPARK, true, 0, 1.1f, front + 1.6f, 1.6f * on, t * 0.2f, WATP);
        spray(m, t, 0, 0.8f, 0, (t - 6) / 10, 2.6f, 20, 87);
    }

    private static void sweep(MagicMesh m, float t) {
        float q = ease((t - 1) / 8), on = 1 - clamp((t - 10) / 5);
        circle(m, SIGIL_FROST, 0, 0, 2.2f, t, 2, 5, 16, WATD, WAT);
        if (q > 0.02f) { slash(m, 0, 0.4f, 0, 0, 0, 1, -1, 0, 0, 3.8f, 0.9f * on, 0.9f * clamp(q - 0.55f), 0.9f * q, WAT, FOAM, on); slash(m, 0, 0.25f, 0, 0, 0, 1, -1, 0, 0, 2.6f, 0.4f * on, 0.9f * clamp(q - 0.65f), 0.9f * q, WATD, WATP, on); }
        for (int i = 0; i < 12; i++) { float b = TAU * i / 12, k = (t - 3 - i * 0.4f) / 9; if (k > 0 && k < 1) aura(m, t + i * 3, cos(b) * 3.4f, 0, sin(b) * 3.4f, 0.25f, 2.0f * (float) Math.sin(3.1416f * k), WATP, WAT, WATD, 3, 1 - k * 0.6f); }
        float a = (t - 2) / 12; if (a >= 0 && a < 1) m.wave(0, 0.12f, 0, 0, 1, 0, 6f, a, WAT);
    }
}
