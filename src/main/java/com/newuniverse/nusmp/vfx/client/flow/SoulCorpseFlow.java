package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Soul Corpse Magic: a puppeteer at a grave. Threads that end in a coffin nail, hands of bone that climb out of the earth and close, the wooden cross that moves them. */
final class SoulCorpseFlow implements FlowTrio {
    private static final int EARTH = 0xFF1E1A26, SLATE = 0xFF6C7899, VIOLET = 0xFF9A7BE0, THREAD = 0xFFE4DBFF, SHADE = 0xFF7E7F9C, BONE = 0xFFF6F1E2, WHITE = 0xFFFFFFFF, WOOD = 0xFF4A3140, GRAIN = 0xFFA07C86;

    /** One taut thread: a dark sleeve so that it shows before the sky, then the thread. {@code hum} is how far it swings. */
    private static void thread(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float half, float hum, float t, float left) {
        if (left < 0.04f) return;
        for (int o = 0; o < 2; o++) { for (int i = 0; i <= 8; i++) { float f = i / 8f, w = hum * sin(PI * f) * sin(t * 1.9f + f * 9); m.point(x0 + (x1 - x0) * f, y0 + (y1 - y0) * f + w, z0 + (z1 - z0) * f + 0.6f * w, half * (o == 0 ? 2.6f : 1), alpha(o == 0 ? VIOLET : THREAD, left * (o == 0 ? 0.55f : 1))); } m.ribbon(o == 0 ? SOFT : RIBBON, false, 0, 0.5f); }
    }

    /** A bone finger, arm or splinter through the first n points. */
    private static void bone(MagicMesh m, int n, int sides) { stem(m, n, sides, SHADE, BONE, 0, 0, 0); }

    /**
     * A hand of bone on two arm bones. It stands on x, y, z along ux, uy, uz, its palm looks along px, py, pz; {@code shut} 0 spread open .. 1 a fist. About 120 faces.
     */
    private static void hand(MagicMesh m, float x, float y, float z, float ux, float uy, float uz, float px, float py, float pz, float s, float shut) {
        if (s < 0.05f) return;
        float l = len(ux, uy, uz); ux /= l; uy /= l; uz /= l; float k = px * ux + py * uy + pz * uz; px -= k * ux; py -= k * uy; pz -= k * uz; l = Math.max(1e-4f, len(px, py, pz)); px /= l; py /= l; pz /= l;
        float ax = uy * pz - uz * py, ay = uz * px - ux * pz, az = ux * py - uy * px;
        for (int b = -1; b < 2; b += 2) { for (int i = 0; i < 4; i++) { float f = i / 3f, a = s * (0.15f - 0.05f * f) * b; X[i] = x + ux * f * 0.95f * s + ax * a; Y[i] = y + uy * f * 0.95f * s + ay * a; Z[i] = z + uz * f * 0.95f * s + az * a; W[i] = s * (i == 0 || i == 3 ? 0.085f : 0.055f); } bone(m, 4, 4); }
        for (int q = 0; q < 5; q++) {
            boolean thumb = q == 4; float side = thumb ? -0.95f : (q - 1.5f) * 0.42f, bend = thumb ? 0.5f + 0.7f * shut : 0.12f + 0.95f * shut * (1 + 0.1f * q), a = thumb ? 0.2f : 0, u = 0.95f * s, w = side * 0.12f * s, v = 0, span = s * (thumb ? 0.62f : q == 0 || q == 3 ? 0.88f : 1);
            for (int i = 0; i < 6; i++) {
                X[i] = x + ux * u + ax * w + px * v; Y[i] = y + uy * u + ay * w + py * v; Z[i] = z + uz * u + az * w + pz * v; W[i] = s * (i == 0 ? 0.07f : i == 1 ? 0.085f : i == 2 ? 0.048f : i == 3 ? 0.07f : i == 4 ? 0.055f : 0.012f);
                float d = span * (i == 0 ? 0.42f : i == 1 ? 0.22f : i == 2 ? 0.2f : i == 3 ? 0.26f : 0.24f), open = i == 0 ? side * 0.85f : side * 0.42f * (1 - 0.7f * shut); if (i == 1 || i == 3 || i == 4) a += bend;
                u += d * cos(a); v += d * sin(a); w += d * open;
            }
            bone(m, 6, 4);
        }
    }

    /** The puppeteer's cross: two bars of wood, one on the other. */
    private static void cross(MagicMesh m, float x, float y, float z, float turn, float tip, float s, float left) {
        if (s < 0.03f || left < 0.04f) return;
        float c = cos(turn), d = sin(turn), e = sin(tip);
        box(m, x, y, z, c * s, e * s, d * s, -0.02f * s * c, 0.075f * s, 0, -d * 0.10f * s, 0, c * 0.10f * s, WOOD, GRAIN, left);
        box(m, x + c * 0.25f * s, y + 0.14f * s + e * 0.25f * s, z + d * 0.25f * s, -d * 0.72f * s, 0, c * 0.72f * s, 0, 0.07f * s, 0, c * 0.10f * s, 0, d * 0.10f * s, WOOD, GRAIN, left);
    }

    private static void splinters(MagicMesh m, float x, float y, float z, float reach, float e, int many, int salt) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, n = m.some(many, many / 3); i < n; i++) { float d = reach * (0.4f + 0.8f * rnd(i, salt)) * ease(e), a = i + e * 9, h = 0.10f * reach * (0.6f + rnd(i, salt + 2)); point3(m, x + way(i, n, 0) * d, y + way(i, n, 1) * d - 0.8f * reach * e * e, z + way(i, n, 2) * d, cos(a) * h, sin(a) * h, sin(a * 0.7f) * h, 0.018f * reach, 0.012f * reach, 0.4f, 1, 3, a, SHADE, BONE, 1 - e * e); }
    }

    /** Five threads run from the five fingers of the caster to one coffin nail; where it strikes they wind round the foe and pull tight. */
    @Override public void cast(MagicMesh m, float t, float dur, float L, float p, int kind) {
        float arrive = 0.5f * dur, go = clamp(t / arrive), h = t - arrive, left = 1 - smooth((t - 0.82f * dur) / (0.18f * dur)), x = L * go * (0.6f + 0.4f * go), hold = clamp(h / (dur - arrive)); if (left <= 0) return;
        cross(m, 0.15f * p, 0.10f * p, 0, 0.5f + 0.5f * hold, 0.3f - 0.8f * smooth(hold * 3), 0.34f * p * smooth(t / 3), left);
        for (int i = 0; i < 5; i++) { float a = (i - 2) * 0.17f * p; thread(m, 0.1f * p, 0.14f * p - Math.abs(a) * 0.25f, a, h < 0 ? x - 0.75f * p : L + 0.05f * p, h < 0 ? 0 : 0.5f * p * cos(i * 1.26f), h < 0 ? 0 : 0.5f * p * sin(i * 1.26f), 0.017f * p, p * (h < 0 ? 0.05f : 0.14f * (1 - hold)), t + i, left); }
        if (h < 0) {
            float s = 0.7f * p * smooth(t / 3); point3(m, x - 1.1f * s, 0, 0, 1.6f * s, 0, 0, 0.115f * s, 0.10f * s, 0.12f, 1, 4, t * 0.45f, 0xFF2B2E40, 0xFFC9CDE4, 1);
            box(m, x - 1.12f * s, 0, 0, 0.05f * s, 0, 0, 0, 0.24f * s * cos(t * 0.45f), 0.24f * s * sin(t * 0.45f), 0, -0.24f * s * sin(t * 0.45f), 0.24f * s * cos(t * 0.45f), 0xFF2B2E40, 0xFFC9CDE4, 1);
            m.halo(x, 0, 0, 0.4f, 0.8f * p, alpha(VIOLET, 0.6f));
            for (int o = 0; o < 2; o++) { for (int i = 0; i <= 12; i++) { float f = i / 12f, a = f * 8 - t * 0.6f + o * PI, q = 0.26f * p * f * (1.2f - f); m.point(x - 2.4f * p * (1 - f), cos(a) * q, sin(a) * q, 0.10f * p * f, alpha(VIOLET, 0.8f * f)); } m.ribbon(LICK, false, 1, -t * 0.07f); }
        } else {
            float tight = 1 - 0.35f * ease(hold * 2.5f);
            for (int o = 0; o < 2; o++) for (int c = 0; c < 2; c++) { for (int i = 0; i <= 30; i++) { float f = i / 30f, a = f * TAU * 3 * clamp(hold * 4) + c * PI, q = 0.62f * p * tight * (0.9f + 0.12f * sin(f * 9)); m.point(L + cos(a) * q, p * (-0.8f + 1.6f * f), sin(a) * q * (c == 0 ? 1 : -1), 0.019f * p * (o == 0 ? 2.6f : 1), alpha(o == 0 ? VIOLET : THREAD, left * (o == 0 ? 0.55f : 1))); } m.ribbon(o == 0 ? SOFT : RIBBON, false, 0, 0.5f); }
            m.light(L, 0, 0, 0.9f * p * (1 - hold), VIOLET, clamp(1 - hold * 2.2f)); ripple(m, L, 0, 0, 1, 0, 0, 1.4f * p, hold * 2, VIOLET); splinters(m, L, 0, 0, 1.3f * p, hold * 1.6f, 16, 3);
        }
    }

    /** Grave Field: broken earth, leaning stones, hands of bone that climb out, reach and close, all on threads of one great cross that turns overhead. */
    @Override public void zone(MagicMesh m, float t, float dur, float r) {
        float in = smooth(t / 9), out = smooth((t - dur + 11) / 10), left = 1 - out, s = 0.55f + 0.15f * r; if (left <= 0) return;
        m.sign(SOFT, false, 0, 0.03f, 0, 0, 1, 0, r * 1.35f, 0, alpha(EARTH, 0.85f * in * left));
        for (int i = 0, n = m.some(18, 7); i < n; i++) { float a = i * 2.4f + t * 0.01f, q = r * (0.2f + 0.85f * rnd(i, 1)); m.sprite(CLOUD, false, cos(a) * q, 0.22f * s, sin(a) * q, s * (0.7f + 0.4f * rnd(i, 2)), a, alpha(i % 3 == 0 ? VIOLET : SLATE, 0.26f * in * left)); }
        float cy = 3.45f * s, ct = t * 0.012f; int n = m.some(9, 5);
        cross(m, 0, cy + 0.08f * s * sin(t * 0.1f), 0, ct, 0.12f * sin(t * 0.13f), 1.15f * s * in, left);
        for (int i = 0; i < n; i++) {
            float a = i * TAU / n + 0.3f, q = r * (i % 3 == 0 ? 0.42f : 0.78f + 0.12f * rnd(i, 5)), g = ease((t - 2 - 1.4f * i) / 9) * left, shut = 0.12f + 0.8f * (float) Math.pow(0.5f + 0.5f * sin(t * 0.26f + i * 1.9f), 3), x = cos(a) * q, z = sin(a) * q, sz = s * (0.72f + 0.25f * rnd(i, 6)), sway = 0.16f * sin(t * 0.09f + i * 2), hy = (g - 1) * 1.9f * sz;
            for (int k = 0; k < 4; k++) { float b = k * 1.6f + i; stone(m, x + cos(b) * 0.30f * sz, 0.05f * sz, z + sin(b) * 0.30f * sz, 0.13f * sz * in * left, b, 0.5f, EARTH, SLATE); }
            if (g < 0.05f) continue;
            float px = -cos(a), pz = -sin(a); hand(m, x, hy, z, 0.28f * px + sway, 1, 0.28f * pz + sway * 0.6f, px, 0.1f, pz, sz, shut);
            float b = ct + (i % 4) * TAU / 4, e = (i % 4) % 2 == 0 ? 1.1f : 0.7f; thread(m, x + 0.27f * px * sz + sway * sz, hy + 0.95f * sz, z + 0.27f * pz * sz + 0.6f * sway * sz, cos(b) * e * s, cy, sin(b) * e * s, 0.012f * s, 0.04f * s, t + i, 0.9f * in * left);
        }
        for (int i = 0, k = m.some(7, 4); i < k; i++) {
            float a = (i + 0.5f) * TAU / k, g = ease((t - i) / 8) * left, x = cos(a) * r * 1.02f, z = sin(a) * r * 1.02f, lean = 0.22f * (rnd(i, 8) - 0.5f), w = 0.30f * s, hi = 0.46f * s, c = cos(a), d = sin(a), y = (2 * g - 1) * hi;
            box(m, x, y, z, -d * w, lean * w, c * w, lean * hi * 0.5f * d, hi, -lean * hi * 0.5f * c, c * 0.10f * s, 0, d * 0.10f * s, 0xFF3A3D52, 0xFFA3AAC4, 1);
            box(m, x + lean * hi * 0.5f * d, y + hi, z - lean * hi * 0.5f * c, -d * w * 0.66f, lean * w * 0.66f, c * w * 0.66f, 0, 0.13f * s, 0, c * 0.10f * s, 0, d * 0.10f * s, 0xFF3A3D52, 0xFFA3AAC4, 1);
        }
    }

    /** Necropolis: a crown of hands breaks out round the body, closes over it and lets go; the threads snap outward. */
    @Override public void burst(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), g = ease(e * 4) * (1 - smooth((e - 0.76f) / 0.24f)), shut = smooth((e - 0.24f) / 0.18f) * (1 - 0.6f * smooth((e - 0.62f) / 0.2f)), left = 1 - smooth((e - 0.6f) / 0.4f); int n = m.some(8, 5);
        m.light(0, 0, 0, 1.6f * p, VIOLET, 1 - clamp(e * 3.4f));
        for (int i = 0, k = m.some(14, 6); i < k; i++) { float a = i * 2.4f, q = p * (0.5f + 1.3f * ease(e)) * (0.6f + 0.5f * rnd(i, 3)); m.sprite(CLOUD, false, cos(a) * q, -0.55f * p + 0.5f * p * e * rnd(i, 4), sin(a) * q, p * (0.5f + 0.5f * e), a, alpha(i % 2 == 0 ? VIOLET : SLATE, 0.45f * smooth(e * 8) * left)); }
        for (int i = 0; i < n; i++) { float a = i * TAU / n + 0.2f, c = cos(a), d = sin(a), o = 0.75f * (1 - shut) - 0.42f * shut, sz = p * (0.86f + 0.14f * (i % 2)); if (g > 0.05f) hand(m, c * 1.05f * p, -1.0f * p + (g - 1) * 1.8f * sz, d * 1.05f * p, c * o, 1, d * o, -c, 0.15f, -d, sz, 0.05f + 0.75f * shut); }
        float snap = ease(e * 2.4f); for (int i = 0; i < 9; i++) { float x = way(i, 9, 0), y = way(i, 9, 1), z = way(i, 9, 2), q = 2.4f * p; thread(m, x * q * snap * 0.45f, y * q * snap * 0.45f, z * q * snap * 0.45f, x * q * snap, y * q * snap, z * q * snap, 0.016f * p, 0.10f * p, t + i, 1 - smooth(e * 1.7f)); }
        ripple(m, 0, -0.9f * p, 0, 0, 1, 0, 2.6f * p, e * 1.9f, VIOLET); splinters(m, 0, 0, 0, 2.1f * p, e * 1.5f, 26, 11);
    }
}
