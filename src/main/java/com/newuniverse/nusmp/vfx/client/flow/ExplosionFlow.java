package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSoft.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Explosion Magic: power packed into a small hard charge that ticks faster and faster, draws in, and goes off: flash, boiling fireball, a ring of pressure, smoke. */
final class ExplosionFlow implements FlowTrio {
    private static final int SHELL = 0xFF3A2620, METAL = 0xFFB56A3A, SMOKE = 0xFF9A8E88, DARK = 0xFF4B423F, FIRE = 0xFFFFA136, WHITE = 0xFFFFF4CC;

    /** The charge: a burning core in two crossed hoops. {@code beat} 0..1 lights it up and swells it. */
    private static void charge(MagicMesh m, float x, float y, float z, float r, float turn, float beat) {
        if (r < 0.015f) return; lump(m, x, y, z, r * (0.78f + 0.14f * beat), 0.62f + 0.38f * beat, SMOKE, 1, turn * 3);
        for (int i = 0, n = m.some(2, 1); i < n; i++) { float a = turn + i * PI / 2; hoop(m, x, y, z, cos(a), 0.35f, sin(a), r * 1.08f, r * 0.10f, r * 0.17f, turn, 8, SHELL, blend(METAL, FIRE, beat), 1); }
        m.halo(x, y, z, r, r * (1.6f + 1.2f * beat), alpha(FIRE, 0.35f + 0.45f * beat));
    }

    /** One blast: {@code e} 0..1, radius r, round x, y, z. {@code up} 1 = on the ground, so it goes upwards and leaves a pillar of smoke. */
    private static void blast(MagicMesh m, float x, float y, float z, float r, float e, int lumps, float up, int seed, float t) {
        if (e <= 0 || e >= 1) return;
        float open = ease(e * 3.2f), hot = 1.04f - 1.65f * e, gone = smooth((e - 0.30f) / 0.34f);
        if (gone < 1) for (int i = 0; i < lumps; i++) { float wx = way(i, lumps, 0), wy = way(i, lumps, 1), wz = way(i, lumps, 2), v = 0.70f + 0.45f * rnd(i, seed), d = r * 0.72f * open * v * (1 - 0.45f * gone); if (up > 0) wy = Math.abs(wy) * 1.15f; lump(m, x + wx * d, y + wy * d + r * 0.45f * up * e, z + wz * d, r * (0.24f + 0.22f * rnd(i, seed + 1)) * open * (1 - gone * gone), hot + 0.22f * (rnd(i, seed + 2) - 0.5f), SMOKE, i + seed, t); }
        for (int i = 0, n = Math.max(3, lumps * 3 / 5); i < n; i++) { float c = clamp((e - 0.10f) / 0.90f), a = i * 2.4f + seed, d = r * (0.45f + 0.5f * rnd(i, seed + 3)) * (0.6f + 0.6f * e); puff(m, x + cos(a) * d, y + r * (way(i, n, 1) * 0.6f * (1 - up) + up * (0.10f + 0.85f * rnd(i, seed + 4))) + r * 0.75f * e * (0.5f + 0.5f * rnd(i, seed + 6)), z + sin(a) * d, r * (0.46f + 0.34f * c), DARK, SMOKE, 0.80f * smooth(c * 4) * (1 - smooth((c - 0.35f) / 0.65f)), i + seed, t); }
        if (e < 0.16f) { m.light(x, y + 0.3f * r * up, z, r * 1.9f, WHITE, 1 - e / 0.16f); for (int i = 0; i < 8; i++) { float a = i * TAU / 8 + seed, l = r * (1.5f + 0.7f * rnd(i, seed + 5)) * ease(e * 9); m.streak(STREAK, true, x + cos(a) * l * 0.6f, y + (up > 0 ? 0.55f : sin(a * 3)) * l * 0.5f, z + sin(a) * l * 0.6f, cos(a) * l * 0.6f, (up > 0 ? 0.55f : sin(a * 3)) * l * 0.5f, sin(a) * l * 0.6f, r * 0.13f, alpha(FIRE, 0), alpha(WHITE, 1 - e / 0.16f)); } }
    }

    /** Stones and sparks thrown out, falling. */
    private static void debris(MagicMesh m, float x, float y, float z, float r, float e, int n, float floor, int seed) {
        for (int i = 0; i < n; i++) { float a = i * 2.4f + seed, v = 0.6f + 0.7f * rnd(i, seed), q = r * 1.7f * v * ease(e * 1.3f), h = y + r * (3.0f * v * e - 4.0f * e * e); if (h < floor) continue; rock(m, x + cos(a) * q, h, z + sin(a) * q, r * 0.085f * (0.6f + rnd(i, seed + 1)), i + e * 9, SHELL, e < 0.3f ? blend(0xFFFF9A3C, 0xFF7A6660, e / 0.3f) : 0xFF7A6660); }
    }

    /** Burst Shot: the charge flies, beating faster and faster, with small bangs behind it that drive it on; on the target it draws in for a moment and goes off. */
    @Override public void cast(MagicMesh m, float t, float dur, float L, float p, int kind) {
        float arrive = 0.42f * dur, go = clamp(t / arrive), h = clamp((t - arrive) / (dur - arrive)), x = L * go * (0.75f + 0.25f * go), beat = 0.5f + 0.5f * sin(go * go * 26); if (h < 0.08f) charge(m, x, 0, 0, 0.32f * p * ease(t / 2.5f) * (1 - 0.45f * smooth(h / 0.08f)), t * 0.4f, h > 0 ? 1 : beat);
        for (int i = 0; i < 4; i++) { float f = 0.12f + 0.22f * i, a = (t - arrive * f) / 8; float at = L * f * (0.75f + 0.25f * f); if (a > 0 && a < 1) blast(m, at, 0, 0, p * 0.40f, a, m.some(4, 2), 0, i * 5, t); }
        if (h <= 0.05f) return; float e = (h - 0.05f) / 0.95f; blast(m, L, 0, 0, p * 1.05f, e, m.some(17, 7), 0, 40, t); debris(m, L, 0, 0, p * 0.9f, e, m.some(14, 5), -9, 3); ripple(m, L, 0, 0, 1, 0, 0, 2.0f * p, e * 2.2f, WHITE); ripple(m, L, 0, 0, 0, 1, 0, 2.2f * p, e * 1.7f, FIRE);
    }

    /** Chain Detonation: charges lie in the ground, joined by burning fuses; one sets off the next, round and round, and each comes back before its turn. */
    @Override public void zone(MagicMesh m, float t, float dur, float r) {
        float in = ease(t / 8), left = 1 - smooth((t - dur + 8) / 8), s = 0.42f + 0.15f * r; int n = r < 2.2f ? 4 : 6; if (left <= 0) return; float step = 4.5f, round = n * step;
        for (int i = 0; i < n; i++) {
            float a = i * TAU / n, q = r * (i % 2 == 0 ? 0.82f : 0.56f), x = cos(a) * q, z = sin(a) * q, c = (t - 9 - i * step) / round, f = frac(c); boolean on = c >= 0 && t < dur - 6 + i * 0.5f; float since = on ? f * round : 99, wait = c < 0 ? 0 : f, b = 0.34f * s, grown = c < 0 ? in : smooth((f - 0.55f) / 0.2f);
            charge(m, x, b * 1.1f, z, b * grown * left, t * 0.12f + i, on || c < 0 ? 0.5f + 0.5f * sin(8 * (c < 0 ? 0 : wait * wait) * TAU) * (c < 0 ? 0 : 1) : 0);
            m.sign(SOFT, false, x, 0.03f, z, 0, 1, 0, 0.75f * s, 0, alpha(0xFF1C1412, 0.75f * in * left));
            if (since < 13) { float e = since / 13; blast(m, x, 0.15f * s, z, 1.35f * s, e, m.some(8, 4), 1, i * 9, t); debris(m, x, 0.1f, z, 1.15f * s, e, m.some(7, 3), 0, i * 3); ripple(m, x, 0.08f, z, 0, 1, 0, 2.0f * s, e * 1.9f, FIRE); }
            float a1 = (i + 1) % n * TAU / n, q1 = r * ((i + 1) % n % 2 == 0 ? 0.82f : 0.56f), x1 = cos(a1) * q1, z1 = sin(a1) * q1;   // the fuse to the next one, and the spark on it
            for (int j = 0; j < 7; j++) { float g = j / 6f; X[j] = mix(x, x1, g) + 0.12f * s * sin(g * 9 + i); Y[j] = 0.06f + 0.03f * s; Z[j] = mix(z, z1, g) + 0.12f * s * cos(g * 7 + i); W[j] = 0.045f * s * in * left; } stem(m, 7, 4, SHELL, METAL, FIRE, 0, t);
            if (on && since < step) { int j = Math.min(5, (int) (since / step * 6)); float g = since / step * 6 - j; m.light(mix(X[j], X[j + 1], g), 0.14f * s, mix(Z[j], Z[j + 1], g), 0.30f * s, WHITE, left); }
        }
    }

    /** Grand Explosion: everything is drawn in to one point, then the ball of fire stands on the ground, a wall of pressure runs out and a pillar of smoke is left. */
    @Override public void burst(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), foot = -0.95f * p, pull = clamp(e / 0.14f), h = (e - 0.14f) / 0.86f;
        if (h <= 0) { charge(m, 0, 0, 0, p * (0.55f - 0.25f * pull), t * 0.6f, 1); for (int i = 0, n = m.some(14, 6); i < n; i++) { float d = p * 2.2f * (1 - pull) * (0.6f + 0.6f * rnd(i, 1)) + 0.2f * p, x = way(i, n, 0), y = way(i, n, 1), z = way(i, n, 2); m.streak(STREAK, true, x * d, y * d, z * d, -x * 0.6f * p, -y * 0.6f * p, -z * 0.6f * p, 0.07f * p, alpha(FIRE, 0), alpha(FIRE, 0.9f * pull)); } return; }
        blast(m, 0, foot + 0.35f * p, 0, 1.75f * p, h, m.some(30, 11), 1, 7, t); debris(m, 0, foot + 0.2f * p, 0, 1.5f * p, h, m.some(20, 8), foot, 11);
        float run = ease(h * 1.8f), wall = 1 - smooth((h - 0.10f) / 0.45f); int n = m.some(28, 14);                          // the wall of pressure and dust
        if (wall > 0.02f) { for (int j = 0; j < 4; j++) for (int i = 0; i <= n; i++) { float a = i * TAU / n, f = j / 3f, q = p * (0.6f + 2.4f * run) * (1 + 0.10f * sin(f * PI) + 0.03f * sin(a * 7)); m.node(cos(a) * q, foot + p * 0.75f * f * (0.4f + 0.6f * run), sin(a) * q, 0.5f, 0.5f, alpha(j < 2 ? 0xFFE8CDB0 : WHITE, wall * (j == 0 ? 0.55f : j == 1 ? 0.45f : j == 2 ? 0.25f : 0))); } m.net(SOFT, false, n + 1); }
        for (int i = 0, k = m.some(14, 7); i < k; i++) { float a = i * TAU / k, q = p * (0.7f + 2.1f * run) * (0.9f + 0.2f * rnd(i, 2)); puff(m, cos(a) * q, foot + 0.20f * p, sin(a) * q, p * (0.24f + 0.30f * run), DARK, 0xFFC9B6A6, 0.62f * (1 - smooth((h - 0.15f) / 0.6f)), i, t); }
        ripple(m, 0, foot + 0.1f * p, 0, 0, 1, 0, 3.1f * p, h * 1.8f, WHITE); m.sign(SOFT, false, 0, foot + 0.04f * p, 0, 0, 1, 0, 2.1f * p, 0, alpha(0xFF15100E, 0.8f * smooth(h * 6) * (1 - smooth((h - 0.75f) / 0.25f))));
    }
}
