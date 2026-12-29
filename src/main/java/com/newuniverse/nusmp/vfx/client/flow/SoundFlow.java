package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Sound Magic: sound that can be seen. Rings of pressed air, a wave form that shivers along its way, ground that stands in waves like sand on a drum. */
final class SoundFlow implements FlowTrio {
    private static final int DEEP = 0xFF0E4C78, CYAN = 0xFF70C8F0, PALE = 0xFFD6F6FF, WHITE = 0xFFFFFFFF, STEEL = 0xFF1C2A3A;

    /** A round ring of pressed air, thick and see-through: dark blue at its edges, white where it is densest. */
    private static void hoop(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float r, float thick, float left) {
        if (r < 0.02f || left < 0.03f) return;
        axes(nx, ny, nz); int n = m.some(36, 18);
        for (int o = 0; o < 3; o++) { for (int i = 0; i <= n; i++) { float a = TAU * i / n, c = cos(a) * r, d = sin(a) * r; m.point(x + F[3] * c + F[6] * d, y + F[4] * c + F[7] * d, z + F[5] * c + F[8] * d, thick * (o == 0 ? 2.1f : o == 1 ? 1.15f : 0.5f), alpha(o == 0 ? DEEP : o == 1 ? CYAN : WHITE, left * (o == 0 ? 0.45f : o == 1 ? 0.8f : 1))); } m.ribbon(SOFT, false, 0, 0.5f); }
    }

    /** A front of pressed air running out in the plane across n: a hard white lip, and air that is still falling back in behind it. {@code dish} bends it like a bowl. */
    private static void front(MagicMesh m, float nx, float ny, float nz, float r, float dish, float left) {
        if (r < 0.02f || left < 0.03f) return;
        for (int i = 0; i < 6; i++) { float q = i == 0 ? 0.42f : i == 1 ? 0.66f : i == 2 ? 0.84f : i == 3 ? 0.945f : i == 4 ? 1 : 1.035f; m.ring(dish * r * q * q, r * q, alpha(i < 2 ? DEEP : i < 4 ? CYAN : WHITE, left * (i == 0 || i == 5 ? 0 : i == 1 ? 0.18f : i == 2 ? 0.38f : i == 3 ? 0.75f : 1))); }
        m.turned(SOFT, false, 0, 0, 0, nx, ny, nz, 36, 0, 0, 0.5f, 0.5f, 0, EVEN);
    }

    /** A wave form through x0..x1 in the plane turned by {@code turn}: tall where it is loud. */
    private static void form(MagicMesh m, float x0, float x1, float turn, float high, float t, float half, int argb, float left) {
        if (x1 - x0 < 0.05f || left < 0.03f) return;
        int n = Math.min(78, m.some(64, 20));
        for (int o = 0; o < 2; o++) { for (int i = 0; i <= n; i++) { float f = i / (float) n, x = x0 + (x1 - x0) * f, loud = sin(PI * (float) Math.pow(f, 1.8f)) * (0.55f + 0.45f * sin(x * 2.1f - t * 0.6f)), y = high * loud * sin(x * 9.5f - t * 2.4f + turn); m.point(x, y * cos(turn), y * sin(turn), half * (o == 0 ? 3 : 1), alpha(o == 0 ? DEEP : argb, left * (o == 0 ? 0.55f : 1) * clamp(f * 9))); } m.ribbon(o == 0 ? SOFT : RIBBON, false, 0, 0.5f); }
    }

    /** A cone of pressed air breaks through the air; the wave form shivers behind it and rings stay hanging where it passed. */
    @Override public void cast(MagicMesh m, float t, float dur, float L, float p, int kind) {
        float arrive = 0.55f * dur, go = clamp(t / arrive), h = t - arrive, x = L * go * (0.7f + 0.3f * go), left = 1 - smooth((t - 0.66f * dur) / (0.3f * dur));
        for (int i = 0, n = m.some(7, 4); i < n; i++) { float f = (i + 0.4f) / n, b = (t - arrive * f) / (0.42f * dur); if (b > 0 && b < 1) hoop(m, L * f, 0, 0, 1, 0, 0, p * (0.18f + 0.62f * ease(b)), 0.075f * p * (1 - 0.6f * b), (1 - b) * 0.95f); }
        for (int k = 0; k < 3; k++) form(m, Math.max(0, x - 4.6f * p) + (L - Math.max(0, x - 4.6f * p)) * 0.6f * (1 - left), x, k * PI / 3 + t * 0.05f, 0.44f * p, t + k * 2, 0.020f * p, k == 0 ? WHITE : CYAN, left);
        if (h < 0) {
            float s = p * smooth(t / 3); m.halo(x, 0, 0, 0.5f, 1.1f * p, alpha(CYAN, 0.6f));
            for (int o = 0; o < 2; o++) { for (int i = 0; i <= 7; i++) { float f = i / 7f; m.ring(-1.35f * s * f * (o == 0 ? 1 : 0.7f), Math.max(0.004f, s * (o == 0 ? 0.62f : 0.36f) * (float) Math.pow(f, 0.62f)), alpha(o == 0 ? CYAN : WHITE, (1 - f) * (o == 0 ? 0.85f : 1))); } m.turned(o == 0 ? STREAK : SOFT, false, x + 0.35f * s, 0, 0, 1, 0, 0, 20, 5, 0.8f, t * 0.12f, 0, 0, o == 0 ? EVEN : RIM); }
            hoop(m, x - 0.25f * s, 0, 0, 1, 0, 0, 0.48f * s, 0.08f * s, 1); hoop(m, x - 0.75f * s, 0, 0, 1, 0, 0, 0.66f * s, 0.05f * s, 0.7f);
        } else {
            float e = clamp(h / (dur - arrive)); m.light(L, 0, 0, 1.2f * p * (1 - e), CYAN, 1 - e);
            for (int o = 0; o < 3; o++) { float b = clamp(e * 1.5f - 0.18f * o); if (b > 0 && b < 1) hoop(m, L, 0, 0, 1, o == 1 ? 0.5f : 0, o == 2 ? 0.5f : 0, p * (0.3f + 1.35f * ease(b)), 0.12f * p * (1 - b), 1 - b); }
            for (int i = 0; i < 12; i++) { float a = i * TAU / 12, q = p * (0.5f + 1.3f * ease(e)); m.streak(SPARK, true, L, cos(a) * q, sin(a) * q, -0.2f * p, cos(a) * 0.5f * p * (1 - e), sin(a) * 0.5f * p * (1 - e), 0.06f * p, alpha(CYAN, 1 - e), alpha(WHITE, 1 - e)); }
        }
    }

    /** Resonance Field: the ground itself stands in rolling waves of light, columns on the rim leap to the beat, rings of air lift off the middle. */
    @Override public void zone(MagicMesh m, float t, float dur, float r) {
        float in = smooth(t / 8), left = 1 - smooth((t - dur + 11) / 10), s = 0.55f + 0.13f * r, beat = (float) Math.pow(0.5f + 0.5f * cos(t * TAU / 20), 4); if (left <= 0) return;
        m.sign(SOFT, false, 0, 0.03f, 0, 0, 1, 0, r * 1.35f, 0, alpha(STEEL, 0.75f * in * left));
        int round = m.some(36, 18), deep = m.some(15, 8);
        for (int i = 0; i <= deep; i++) for (int k = 0; k <= round; k++) {
            float f = i / (float) deep, a = TAU * k / round, q = r * 0.97f * f * in, w = sin(f * 15 - t * 0.55f) * (0.72f + 0.28f * cos(a * 6)) * (1 - 0.55f * f), up = 0.20f * s * (1 + w) * smooth(f * 5) * (0.6f + 0.6f * beat);
            m.node(cos(a) * q, 0.06f + up * left, sin(a) * q, 0.5f, 0.5f, alpha(w < 0 ? blend(CYAN, DEEP, -w * 1.4f) : blend(CYAN, WHITE, w * 1.2f), left * in * (0.34f + 0.50f * clamp(w))));
        }
        m.net(SOFT, false, round + 1);
        for (int i = 0, n = m.some(30, 16); i < n; i++) {
            float a = TAU * i / n, hi = s * (0.25f + 1.45f * Math.abs(sin(t * (0.13f + 0.09f * rnd(i, 1)) + i * 1.7f)) * (0.55f + 0.45f * beat)) * smooth((t - 0.15f * i) / 6) * left, c = cos(a), d = sin(a), w = Math.min(0.11f * s, 1.9f * r / n); if (hi < 0.05f) continue;
            for (int f = 0; f < 4; f++) {
                float nx = f == 0 ? c : f == 1 ? -d : f == 2 ? -c : d, nz = f == 0 ? d : f == 1 ? c : f == 2 ? -d : -c; if (nx * (m.eye(0) - c * r) + nz * (m.eye(2) - d * r) <= 0) continue;
                for (int j = 0; j < 3; j++) for (int e = -1; e < 2; e += 2) m.node(c * r + (nx - nz * e) * w, j == 0 ? 0 : j == 1 ? hi * 0.6f : hi, d * r + (nz + nx * e) * w, 0.4f, 0.4f, blend(j == 0 ? DEEP : j == 1 ? CYAN : WHITE, STEEL, f % 2 == 0 ? 0 : 0.25f));
                m.net(MOON, false, 2);
            }
            m.node(c * r - (c + d) * w, hi, d * r - (d - c) * w, 0.4f, 0.4f, WHITE); m.node(c * r - (c - d) * w, hi, d * r - (d + c) * w, 0.4f, 0.4f, WHITE); m.node(c * r + (c - d) * w, hi, d * r + (d + c) * w, 0.4f, 0.4f, WHITE); m.node(c * r + (c + d) * w, hi, d * r + (d - c) * w, 0.4f, 0.4f, WHITE); m.net(MOON, false, 2);
        }
        for (int o = 0; o < 3; o++) { float f = frac(t / 40 + o / 3f); hoop(m, 0, 0.4f + 2.6f * s * f, 0, 0, 1, 0, s * (0.7f + 1.1f * f), 0.07f * s * (1 - 0.5f * f), 0.85f * in * left * smooth(f * 6) * (1 - f)); }
    }

    /** Sonic Boom: the air is pressed into a white shell and breaks; three thick rings run out through each other and a wreath of vapour is left. */
    @Override public void burst(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), left = 1 - smooth((e - 0.45f) / 0.55f), k = ease(e * 1.5f);
        m.light(0, 0, 0, 2.0f * p, CYAN, 1 - clamp(e * 3.2f));
        m.orb(SOFT, false, 0, 0, 0, p * (0.3f + 1.75f * k), 0, alpha(PALE, 0.95f * (1 - smooth(e * 2.1f))), RIM, 22);
        for (int i = 0, n = m.some(34, 14); i < n; i++) { float a = TAU * i / n + 0.2f * rnd(i, 1), q = p * (0.4f + (i % 2 == 0 ? 1.95f : 1.6f) * k); m.sprite(CLOUD, false, cos(a) * q, 0.35f * p * (rnd(i, 2) - 0.4f), sin(a) * q, p * (0.40f + 0.40f * e), a + e, alpha(i % 3 == 0 ? blend(CYAN, PALE, 0.55f) : PALE, 0.5f * left * smooth(e * 7))); }
        for (int o = 0; o < 4; o++) { float b = clamp(e * 1.4f - 0.11f * o), a = o * 2.1f + 0.5f; if (b > 0 && b < 1) front(m, o == 0 ? 0 : cos(a) * 0.8f, o == 0 ? 1 : 0.6f, o == 0 ? 0 : sin(a) * 0.8f, p * (0.3f + (o == 0 ? 2.45f : 1.9f - 0.15f * o) * ease(b)), o == 0 ? 0.06f : 0.22f, (o == 0 ? 1 : 0.8f) * (1 - b * b)); }
        for (int i = 0, n = m.some(16, 8); i < n; i++) {
            float x = way(i, n, 0), y = way(i, n, 1), z = way(i, n, 2), q0 = p * 2.2f * ease(e * 1.3f - 0.18f), q1 = p * 2.5f * ease(e * 1.9f); axes(x, y, z);
            for (int j = 0; j <= 9; j++) { float f = j / 9f, q = q0 + (q1 - q0) * f, w = 0.17f * p * sin(PI * f) * (j % 2 == 0 ? 1 : -1); m.point(x * q + F[3] * w, y * q + F[4] * w, z * q + F[5] * w, 0.030f * p, alpha(i % 2 == 0 ? WHITE : CYAN, 1 - smooth(e * 1.5f))); } m.ribbon(RIBBON, false, 0, 0.5f);
        }
    }
}
