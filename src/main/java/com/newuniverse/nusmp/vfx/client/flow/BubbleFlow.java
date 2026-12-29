package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowWet.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Bubble Magic: soap bubbles, thin as breath, with the rainbow running over their skin and a window of light in it; white foam where they are born, and a spray of drops when they burst. */
final class BubbleFlow implements FlowTrio {
    private static final int SKY = 0xFFBFE6FF, WHITE = 0xFFFFFFFF, ROSE = 0xFFFF9ADC, AQUA = 0xFF6CE4FF, GOLD = 0xFFFFE88A, VIOLET = 0xFFB08CFF, FOAMD = 0xFF8FB8DE;

    /** One bubble: clear in the middle, its colours stronger to the rim, trembling. {@code high} stretches it, {@code from} cuts it off below (-1 whole, 0 a dome). */
    private static void bubble(MagicMesh m, float x, float y, float z, float r, float high, float from, float t, int seed, int sides, float left) {
        if (r < 0.03f || left < 0.04f) return; int n = m.some(sides, 6), rows = Math.max(4, n * 2 / 3); float a0 = from <= -1 ? 0 : (float) Math.acos(-from);
        for (int k = 0; k <= rows; k++) for (int i = 0; i <= n; i++) {
            float a = mix(a0, PI, k / (float) rows), b = TAU * (i % n) / n, c = -cos(a), s = sin(a), wob = 1 + 0.045f * sin(b * 2 + t * 0.45f + seed) * s + (from > -1 ? 0.018f : 0.035f) * sin(a * 3 - t * 0.38f + seed * 2), u = cos(b) * s, w = sin(b) * s, px = x + u * r * wob, py = y + c * r * high * wob, pz = z + w * r * wob;
            float ex = m.eye(0) - px, ey = m.eye(1) - py, ez = m.eye(2) - pz, l = Math.max(1e-4f, len(ex, ey, ez)), rim = 1 - Math.abs(u * ex + c * ey + w * ez) / l, hue = frac(0.5f * c + 0.35f * sin(b + t * 0.05f + seed) + 0.9f * rim + t * 0.012f + seed * 0.37f) * 4; int q = (int) hue; float f = smooth(hue - q);
            int col = q == 0 ? blend(AQUA, ROSE, f) : q == 1 ? blend(ROSE, GOLD, f) : q == 2 ? blend(GOLD, VIOLET, f) : blend(VIOLET, AQUA, f); col = blend(col, WHITE, 0.25f + 0.5f * rim * rim * rim); m.node(px, py, pz, 0.5f, 0.5f, alpha(col, left * clamp(0.13f + 0.85f * rim * rim)));
        }
        m.net(SOFT, false, n + 1);
        for (int k = 0; k < (sides > 9 ? 2 : 1); k++) {                                         // the window in it: a bent patch of light, upper left, and its faint twin below on the other side
            float vx = m.eye(0) - x, vz = m.eye(2) - z, l = Math.max(1e-4f, len(vx, 0, vz)), base = (float) Math.atan2(vz / l, vx / l) + (k == 0 ? 0.55f : -2.5f); if (from > -1 && k == 1) continue;
            for (int i = 0; i <= 8; i++) { float f = i / 8f, up = (k == 0 ? 0.42f : -0.62f) + 0.42f * f, b = base + 0.35f * (1 - f), s = (float) Math.sqrt(Math.max(0, 1 - up * up)); m.point(x + cos(b) * s * r * 0.97f, y + up * r * high * 0.97f, z + sin(b) * s * r * 0.97f, 0.085f * r * sin(PI * (0.08f + 0.84f * f)), alpha(WHITE, left * (k == 0 ? 0.95f : 0.4f))); } m.ribbon(SOFT, false, 0, 0.5f);
        }
    }

    /** A heap of foam: lumps that swell and sink a little. */
    private static void foam(MagicMesh m, float x, float y, float z, float s, int lumps, int seed, float t, float left) { if (s < 0.03f) return; dye(FOAMD, WHITE, WHITE); for (int i = 0; i < lumps; i++) { float a = i * 2.4f + seed, q = s * (i == 0 ? 0 : 0.75f + 0.3f * rnd(i, seed)), r = s * (i == 0 ? 0.85f : 0.42f + 0.28f * rnd(i, seed + 1)) * (1 + 0.08f * sin(t * 0.3f + i * 2)); glob(m, x + cos(a) * q, y + r * 0.35f + (i % 3 == 2 ? 0.5f * s : 0), z + sin(a) * q, 0, 1, 0, r, 0, 0, i, i == 0 ? 8 : 6, left); } }

    /** The skin tears: rags of it curl away in a ball, drops fly. {@code e} 0..1. */
    private static void pop(MagicMesh m, float x, float y, float z, float r, float e, int many, int seed) {
        if (e <= 0 || e >= 1) return; sparks(m, x, y, z, r * 1.7f, e, many, seed, WHITE, AQUA);
        dye(0xFF4CA8E0, 0xFFE4F8FF, WHITE); for (int i = 0, n = m.some(many, many / 3); i < n; i++) { float v = r * (1 + 0.9f * ease(e) * (0.5f + rnd(i, seed))), dx = way(i, n, 0), dy = way(i, n, 1), dz = way(i, n, 2); glob(m, x + dx * v, y + dy * v - 1.5f * r * e * e, z + dz * v, dx, dy - 2.5f * e, dz, r * (0.05f + 0.05f * rnd(i, seed + 1)) * (1 - e * e), 0.6f, 0, i, 5, 1); }
        for (int i = 0, n = m.some(7, 3); i < n; i++) { float a = i * TAU / n + seed, v = r * (0.98f + 0.5f * e), up = 0.6f * sin(i * 2.1f); for (int k = 0; k <= 9; k++) { float f = k / 9f, b = a + (f - 0.5f) * 1.0f * (1 - 0.4f * e), s = (float) Math.sqrt(1 - up * up); m.point(x + cos(b) * s * v, y + (up + 0.10f * sin(f * 3 + i)) * v - r * e * e, z + sin(b) * s * v, r * 0.19f * sin(PI * f) * (1 - e), alpha(blend(i % 2 == 0 ? ROSE : AQUA, WHITE, 0.6f), 0.55f * (1 - e))); } m.ribbon(SOFT, false, 0, 0.5f); }
    }

    /** Bubble Strike: a bubble swells on the hand, tears itself loose and wobbles away with a string of small ones behind it; it swallows the target, holds it for a breath and bursts. */
    @Override public void cast(MagicMesh m, float t, float dur, float L, float p, int kind) {
        float arrive = 0.42f * dur, grow = smooth(t / (0.16f * dur)), go = clamp((t - 0.10f * dur) / (0.32f * dur)), h = clamp((t - arrive) / (dur - arrive)), x = 0.35f * p + (L - 0.35f * p) * go, held = clamp(h / 0.46f), gone = clamp((h - 0.46f) / 0.54f);
        for (int i = 0, n = m.some(13, 6); i < n; i++) { float f = (i + 0.4f) / n, age = (t - 0.10f * dur - 0.32f * dur * f) / (0.55f * dur); if (age <= 0 || age >= 1) continue; float r = p * (0.07f + 0.11f * rnd(i, 1)) * smooth(age * 6), a = i * 2.4f; if (age < 0.85f) bubble(m, L * f, p * (0.22f * sin(a) + 0.9f * age), p * (0.30f * cos(a) + 0.2f * sin(age * 6 + i)), r, 1, -1, t, i, 7, 1); else sparks(m, L * f, p * (0.22f * sin(a) + 0.9f * age), p * 0.30f * cos(a), 3 * r, (age - 0.85f) / 0.15f, 6, i, WHITE, AQUA); }
        if (h <= 0) { float squash = 1 + 0.16f * sin(t * 0.9f) * (1 - 0.5f * go); m.halo(x, 0, 0, 0.2f * p, 0.9f * p * grow, alpha(SKY, 0.35f)); bubble(m, x, 0.06f * p * sin(t * 0.6f), 0, 0.50f * p * grow, squash, -1, t, 3, 14, 1); if (go > 0) for (int i = 0; i < 2; i++) { float a = t * 0.35f + i * PI; bubble(m, x - 0.05f * p, cos(a) * 0.62f * p, sin(a) * 0.62f * p, 0.13f * p, 1, -1, t, i + 5, 7, 1); } }
        else {
            float r = p * mix(0.55f, 1.22f, ease(held * 2.4f)) * (1 + 0.06f * sin(held * 14) * (1 - held)), lift = 0.18f * p * smooth(held); if (gone <= 0) { bubble(m, L, lift, 0, r, 1.04f, -1, t, 3, 20, 1); for (int i = 0, n = m.some(7, 3); i < n; i++) { float f = frac(held * 0.9f + rnd(i, 2)), a = i * 2.4f + f * 2; bubble(m, L + cos(a) * 0.62f * p, lift + p * (1.5f * f - 0.75f), sin(a) * 0.62f * p, 0.10f * p * sin(PI * f), 1, -1, t, i, 6, 1); } }
            else { m.light(L, lift, 0, 1.2f * p, SKY, clamp(1 - gone * 4)); pop(m, L, lift, 0, 1.22f * p, gone, 22, 4); for (int i = 0, n = m.some(5, 3); i < n; i++) { float a = i * TAU / n + 0.4f, g = clamp(gone * 1.2f), d = p * (0.5f + 0.7f * ease(g)); foam(m, L + cos(a) * d, -0.95f * p, sin(a) * d, 0.24f * p * smooth(g * 8) * (1 - smooth((g - 0.5f) / 0.5f)), 3, i, t, 1); } }
        }
    }

    /** The Great Bubble: foam wells up along the rim, a skin rises out of it and closes overhead; inside, bubbles climb and press against it; at the end it bursts. A small one wraps a body whole. */
    @Override public void zone(MagicMesh m, float t, float dur, float r) {
        float end = Math.min(8, dur * 0.35f), over = clamp((t - dur + end) / end), up = ease(t / 9), s = 0.42f + 0.15f * r, high = Math.max(1, 2.45f / r) * (r > 3.5f ? 0.80f : 1); int c = m.some(14, 7);
        for (int i = 0; i < c; i++) { float a = i * TAU / c + 0.15f * rnd(i, 3), g = smooth((t - 0.25f * i) / 5) * (1 - smooth(over)); foam(m, cos(a) * r, 0, sin(a) * r, Math.min(0.42f * s, r * 0.21f) * (0.7f + 0.5f * rnd(i, 4)) * g, i % 2 == 0 ? 3 : 2, i, t, 1); }
        if (over <= 0.02f) { bubble(m, 0, 0.02f, 0, r * (0.80f + 0.20f * up), high * up, 0, t, 2, 26, smooth(t / 5)); } else pop(m, 0, 0.35f * r * high, 0, r * 0.9f, over, 24, 8);
        for (int i = 0, n = m.some(13, 6); i < n; i++) {                                         // they climb, touch the skin and are gone
            float f = frac(t * (0.010f + 0.006f * rnd(i, 1)) + rnd(i, 2)), a = i * 2.4f + 1.2f * f, q = r * (0.25f + 0.6f * rnd(i, 5)), roof = r * high * (float) Math.sqrt(Math.max(0, 1 - q * q / (r * r))), b = s * (0.10f + 0.20f * rnd(i, 6)) * smooth(f * 7) * (1 - smooth(over * 3)) * smooth(t / 8); if (b < 0.03f) continue;
            float y = f / 0.93f * Math.max(0.2f, roof - b); if (f < 0.93f) bubble(m, cos(a) * q, y, sin(a) * q, b, 1, -1, t, i, i % 3 == 0 ? 9 : 7, 1); else sparks(m, cos(a) * q, Math.max(0.2f, roof - b), sin(a) * q, 2.2f * b, (f - 0.93f) / 0.07f, 6, i, WHITE, AQUA);
        }
    }

    /** Bubble Burst: foam boils up from the ground, one bubble swells round the body and bursts; the small ones it was full of fly out, rise and pop one after another. */
    @Override public void burst(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), swell = clamp(e / 0.24f), h = clamp((e - 0.24f) / 0.76f), foot = -0.95f * p;
        for (int i = 0, n = m.some(9, 5); i < n; i++) { float a = i * TAU / n, d = p * (0.55f + 0.75f * ease(e * 1.6f)); foam(m, cos(a) * d, foot, sin(a) * d, p * (0.30f + 0.12f * rnd(i, 2)) * smooth(e * 9) * (1 - smooth((e - 0.45f) / 0.5f)), 3, i, t, 1); }
        if (h <= 0) { bubble(m, 0, 0, 0, p * (0.35f + 0.95f * ease(swell)), 1 + 0.10f * sin(swell * 9), -1, t, 2, 20, 1); return; }
        m.light(0, 0, 0, 1.2f * p, SKY, 0.5f * clamp(1 - h * 5)); pop(m, 0, 0, 0, 1.3f * p, h * 1.8f, 24, 3);
        for (int i = 0, n = m.some(20, 8); i < n; i++) { float life = 0.45f + 0.5f * rnd(i, 1), g = h / life, v = p * (0.8f + 1.8f * ease(Math.min(1, g) * 1.2f) * (0.5f + 0.6f * rnd(i, 4))), r = p * (0.11f + 0.17f * rnd(i, 2)) * smooth(g * 8), x = way(i, n, 0) * v, y = Math.max(foot + r, way(i, n, 1) * v * 0.6f + 1.1f * p * h), z = way(i, n, 2) * v; if (g < 1) bubble(m, x, y, z, r, 1, -1, t, i, i % 3 == 0 ? 9 : 7, 1); else sparks(m, x, y, z, 2.4f * r, (h - life) / 0.14f, 6, i, WHITE, AQUA); }
    }
}
