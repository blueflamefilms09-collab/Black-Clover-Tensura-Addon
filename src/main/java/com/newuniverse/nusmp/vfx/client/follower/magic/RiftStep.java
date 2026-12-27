package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Rift Step: two round gates of night. Each opens inside a void sigil like a whirl of dark water that goes back into the depth (from both sides), with a thin rim of light and stars far inside; she falls into one and a streak of violet runs to the other. */
final class RiftStep {
    private static final int WHITE = 0xFFF6EEFF, LILAC = 0xFFC4A2FF, VIOLET = 0xFF8A3CF4, DEEP = 0xFF4A1CA0, VOID = 0xFF08040F, GOLD = 0xFFFFC65A;
    private static final float GX = 0.5f, GY = 1.55f, TAU = 6.2832f;

    private RiftStep() {}

    static void draw(MagicMesh m, float t) {
        float a = ease(t / 6) * (1 - smooth((t - 11) / 6)), b = ease((t - 9) / 5) * (1 - smooth((t - 19) / 7));
        gate(m, t, -1.1f, a, clamp(t / 5), clamp((t - 11) / 6));
        gate(m, t + 40, 6.9f, b, clamp((t - 8) / 5), clamp((t - 19) / 7));
        float run = clamp((t - 9) / 5), end = 1 - smooth((t - 14) / 6);
        if (run > 0 && end > 0) for (int k = 0; k < 4; k++) {                    // what is seen of her on the way
            for (int q = 0; q <= 12; q++) { float f = q / 12f, z = mix(-0.7f, 6.6f, f * run), w = k * 1.571f + z * 0.9f - t * 0.3f, r = 0.32f * sin(3.1416f * f); m.point(GX * (0.4f + 0.6f * Math.abs(2 * f - 1)) + cos(w) * r, 1.4f + sin(w) * r, z, (k == 0 ? 0.24f : 0.09f) * sin(3.1416f * clamp(f * 0.92f + 0.04f)), alpha(k == 0 ? VIOLET : k == 1 ? WHITE : LILAC, end * (0.35f + 0.65f * f))); }
            m.ribbon(k == 0 ? FLAME : RIBBON, true, 2.4f, -t * 0.16f);
        }
    }

    private static void gate(MagicMesh m, float t, float z, float open, float drawn, float broken) {
        if (open <= 0.02f) return;
        float ex = m.eye(0) - GX, ey = m.eye(1) - GY, ez = m.eye(2) - z, r = 1.3f * open, on = clamp(open * 1.6f);
        float face = clamp(1.4f * Math.abs(ez) / (float) Math.sqrt(ex * ex + ey * ey + ez * ez + 0.01f)), s = ez < 0 ? -1 : 1, deep = 0.95f * open * face * s;      // the depth always lies behind the rim: from the back it is the same gate, edge on it is a line
        m.sigil(SIGIL_VOID, GX, GY, z - 0.12f, 0, 0, 1, 1.95f * (0.5f + 0.5f * open), t * 0.05f, 0.14f, drawn, broken, VIOLET, 0);      // only its two rings: the gate is its figure
        for (int i = 0; i <= 3; i++) { float f = i / 3f; m.ring(-deep * (1 - f * f), r * (0.05f + 0.95f * (float) Math.sqrt(f)), VOID); }
        m.turned(MOON, false, GX, GY, z, 0, 0, 1, 20, 2, 1, 0, 0, 0, EVEN);
        for (int k = 0; k < 2; k++) {                                           // the whirl on its walls runs inward and down
            for (int i = 0; i <= 4; i++) { float f = i / 4f; m.ring(-deep * (1 - f * f) * 0.94f + 0.02f * s, r * (0.08f + 0.9f * (float) Math.sqrt(f)), alpha(blend(k == 0 ? DEEP : VIOLET, k == 0 ? VIOLET : LILAC, f), on * (0.3f + 0.55f * f))); }
            m.turned(FLAME, true, GX, GY, z, 0, 0, 1, 18, 2 + k, 1.1f, t * (0.03f + 0.015f * k), t * 0.025f, 0.8f, EVEN);
        }
        m.ring(0.02f * s, r * 0.94f, alpha(WHITE, on)); m.ring(0.05f * s, r * 1.05f, alpha(LILAC, 0.8f * on)); m.ring(0.02f * s, r * 1.3f, alpha(VIOLET, 0.35f * on)); m.ring(-0.1f * s, r * 1.6f, alpha(DEEP, 0.03f * on));
        m.turned(FLAME, true, GX, GY, z, 0, 0, 1, 24, 4, 0.8f, -t * 0.03f, t * 0.03f, 0.35f, EVEN);
        for (int q = 0; q <= 28; q++) { float a = TAU * q / 28; m.point(GX + cos(a) * r, GY + sin(a) * r, z + 0.04f * s, 0.045f, alpha(WHITE, on)); }
        m.ribbon(RIBBON, true, 4, t * 0.05f);
        m.halo(GX, GY, z, 0.8f, r * 2.2f, alpha(VIOLET, 0.4f * on)); m.light(GX, GY, z - deep * 0.8f, 0.5f * r, LILAC, 0.8f * on);
        for (int i = 0; i < 9; i++) { float q = rnd(i, 1), a = i * 2.4f + t * 0.05f, f = 0.25f + 0.6f * q; m.sprite(SPARK, true, GX + cos(a) * r * f, GY + sin(a) * r * f, z - deep * (0.75f - 0.6f * f), 0.09f + 0.1f * rnd(i, 2), 0, alpha(i % 4 == 0 ? GOLD : WHITE, on)); }
        for (int i = 0; i < 7; i++) {                                           // scraps of light are drawn in from outside
            float v = frac(t * 0.06f + rnd(i, 3)), a = i * 0.9f + 2.2f * v;
            for (int q = 0; q <= 5; q++) { float g = clamp(v - 0.05f * q), w = i * 0.9f + 2.2f * g, d = mix(2.5f, 0.9f, g) * open; m.point(GX + cos(w) * d, GY + sin(w) * d, z + 0.9f * (1 - g), 0.06f * (1 - q / 6f), alpha(i % 3 == 0 ? GOLD : LILAC, on * sin(3.1416f * v) * (1 - q / 6f))); }
            m.ribbon(RIBBON, true, 0.6f, i * 0.2f);
        }
    }
}
