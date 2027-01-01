package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Dark Magic after Yami: black that swallows the light, with a thin violet edge. Nothing glows but that edge. */
final class DarkFlow implements FlowTrio {
    private static final int BLACK = 0xFF07040D, INK = 0xFF150B26, DEEP = 0xFF3A1C78, VIOLET = 0xFF9A5CFF, PALE = 0xFFE6D4FF;

    /** A black crescent standing in the plane of the axes F[3..5] and F[6..8], with a burning violet edge. */
    private static void crescent(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float r, float turn, float left) {
        axes(nx, ny, nz); int n = m.some(16, 8);
        for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i <= n; i++) {
                float f = i / (float) n, a = turn + (f - 0.5f) * 2.5f, w = 0.34f * r * sin(PI * f), c = cos(a), s = sin(a), hump = 0.09f * r * sin(PI * f);
                for (int k = 0; k < 3; k++) { float q = k == 0 ? r - w : k == 1 ? r - 0.35f * w : r, up = k == 1 ? (pass == 0 ? hump : -hump) : 0; m.node(x + (F[3] * c + F[6] * s) * q + F[0] * up, y + (F[4] * c + F[7] * s) * q + F[1] * up, z + (F[5] * c + F[8] * s) * q + F[2] * up, 0.4f, 0.4f, alpha(k == 0 ? DEEP : k == 1 ? INK : BLACK, left)); }
            }
            m.net(MOON, false, 3);
        }
        for (int o = 0; o < 3; o++) { for (int i = 0; i <= n; i++) { float f = i / (float) n, a = turn + (f - 0.5f) * 2.5f, c = cos(a), s = sin(a), q = r * 1.01f; m.point(x + (F[3] * c + F[6] * s) * q, y + (F[4] * c + F[7] * s) * q, z + (F[5] * c + F[8] * s) * q, r * (o == 0 ? 0.16f : o == 1 ? 0.05f : 0.022f) * sin(PI * (0.06f + 0.88f * f)), alpha(o == 0 ? DEEP : o == 1 ? VIOLET : PALE, left * (o == 0 ? 0.7f : 1))); } m.ribbon(o == 0 ? SOFT : RIBBON, o == 2, o == 0 ? 0 : 2, 0.5f); }
    }

    /** Torn black smoke with violet in its edges. */
    private static void smoke(MagicMesh m, float x, float y, float z, float r, float turn, float left) { m.sprite(CLOUD, false, x, y, z, r * 1.12f, turn, alpha(DEEP, 0.55f * left)); m.sprite(CLOUD, false, x, y, z, r, turn + 0.3f, alpha(BLACK, 0.92f * left)); }

    /** A thrust of darkness: a black point, tongues of black wound round it, smoke that is left hanging in the air. */
    @Override public void cast(MagicMesh m, float t, float dur, float L, float p, int kind) {
        float arrive = 0.6f * dur, go = clamp(t / arrive), h = t - arrive, left = 1 - smooth((t - 0.72f * dur) / (0.28f * dur)), head = L * (go * (1.5f - 0.5f * go)), tail = L * smooth((t - 0.35f * dur) / (0.6f * dur)); if (left <= 0) return;
        float body = Math.max(0.01f, head - tail);
        for (int i = 0, n = m.some(16, 6); i < n; i++) { float f = (i + 0.5f) / n, x = head * f, age = clamp((t - arrive * f) / (0.6f * dur)); if (age <= 0) continue; float a = i * 2.4f; smoke(m, x, cos(a) * 0.2f * p + 0.3f * p * age, sin(a) * 0.2f * p, p * (0.16f + 0.30f * age), a + age, smooth(age * 6) * (1 - age)); }
        for (int o = 0; o < 2; o++) { for (int i = 0; i <= 14; i++) { float f = i / 14f; m.point(tail + body * f, 0.05f * p * sin(f * 11 - t), 0.05f * p * cos(f * 9 - t), p * (o == 0 ? 0.60f : 0.26f) * (float) Math.sqrt(sin(PI * (0.04f + 0.92f * f))), alpha(o == 0 ? VIOLET : BLACK, left * (o == 0 ? 0.6f : 1))); } m.ribbon(SOFT, false, 0, 0.5f); }
        for (int o = 0; o < 5; o++) {
            for (int pass = 0; pass < 2; pass++) {
                for (int i = 0; i <= 18; i++) { float f = i / 18f, x = tail + body * f, a = o * TAU / 5 + x * 1.35f / p - t * 0.55f, q = p * (0.34f * (1 - f * f) + 0.05f); m.point(x, cos(a) * q, sin(a) * q, p * (pass == 0 ? 0.125f : 0.095f) * sin(PI * (0.05f + 0.9f * f)), alpha(pass == 0 ? VIOLET : BLACK, left)); }
                m.ribbon(LICK, false, 1.5f, -t * 0.09f + o * 0.3f);
            }
        }
        if (h < 0) {
            point3(m, head - 0.9f * p, 0, 0, 1.6f * p, 0, 0, 0.19f * p, 0.03f * p, 0.42f, 1, 6, t * 0.5f, BLACK, INK, 1);
            m.halo(head, 0, 0, 0.5f, 0.9f * p, alpha(VIOLET, 0.55f));
        } else { float e = clamp(h / (0.36f * dur)); for (int i = 0; i < 6; i++) { float dx = -0.3f, dy = cos(i * 1.05f + 0.4f), dz = sin(i * 1.05f + 0.4f), q = p * 1.25f * ease(e * 1.5f); point3(m, L, 0, 0, dx * q, dy * q, dz * q, 0.09f * p * (1 - e), 0.05f * p * (1 - e), 0.3f, 1, 4, i, BLACK, INK, 1); } ripple(m, L, 0, 0, 1, 0, 0, 1.5f * p, e, VIOLET); m.light(L, 0, 0, 0.8f * p * (1 - e), VIOLET, 1 - e); }
    }

    /** A hole in the ground that drinks the light: black arms of it turn inward, claws of darkness rise along the rim and bend over the middle, bright motes are torn in. */
    @Override public void zone(MagicMesh m, float t, float dur, float r) {
        float come = ease(t / 9), left = 1 - smooth((t - dur + 10) / 10), on = come * left; if (on <= 0.02f) return;
        m.sign(SOFT, false, 0, 0.03f, 0, 0, 1, 0, r * 1.7f * come, 0, alpha(0xFF05030A, 0.95f * on)); m.sign(SOFT, false, 0, 0.035f, 0, 0, 1, 0, r * 1.05f * come, 0, alpha(BLACK, on));
        for (int o = 0; o < 5; o++) {                                                      // arms: low black waves that turn inward, violet along their crests
            for (int i = 0; i <= 30; i++) {
                float f = i / 30f, a = TAU * o / 5 + 3.9f * f + t * 0.075f, q = r * come * (1.02f - 0.94f * f), hi = (0.05f + 0.42f * sin(PI * f) * (0.8f + 0.2f * sin(f * 17 - t * 0.5f + o))) * (r / 3.4f + 0.3f) * on, w = 0.20f * r * (1 - 0.75f * f) * sin(PI * (0.04f + 0.92f * f));
                X[i] = cos(a) * q; Y[i] = 0.04f + hi; Z[i] = sin(a) * q;
                m.node(cos(a - 0.05f) * (q + w), 0.04f, sin(a - 0.05f) * (q + w), 0.4f, 0.4f, alpha(BLACK, on)); m.node(X[i], Y[i], Z[i], 0.4f, 0.4f, alpha(INK, on)); m.node(cos(a) * (q - 0.45f * w), 0.05f, sin(a) * (q - 0.45f * w), 0.4f, 0.4f, alpha(BLACK, on));
            }
            m.net(MOON, false, 3);
            for (int pass = 0; pass < 2; pass++) { for (int i = 0; i <= 30; i++) { float f = i / 30f; m.point(X[i], Y[i] + 0.01f, Z[i], (pass == 0 ? 0.15f : 0.032f) * (0.5f + 0.15f * r) * sin(PI * (0.05f + 0.9f * f)), alpha(pass == 0 ? DEEP : VIOLET, on * (pass == 0 ? 0.9f : 1))); } m.ribbon(pass == 0 ? SOFT : RIBBON, false, pass == 0 ? 0 : 2, 0.5f); }
        }
        int claws = m.some(9, 6);
        for (int c = 0; c < claws; c++) {
            float a = TAU * c / claws + 0.35f * rnd(c, 1), up = ease((t - 3 - 0.8f * c) / 10) * left, hi = (1.2f + 0.7f * rnd(c, 2)) * (0.55f + 0.14f * r), sway = 0.12f * sin(t * 0.11f + c * 1.9f); if (up < 0.05f) continue;
            for (int i = 0; i <= 8; i++) { float f = i / 8f * up, q = r * (0.96f + 0.10f * sin(f * 3) - 0.62f * f * f * f), w = a + (sway + 0.35f) * f * f; X[i] = cos(w) * q; Y[i] = hi * sin(f * 1.9f) * 1.02f; Z[i] = sin(w) * q; W[i] = 0.17f * (0.5f + 0.15f * r) * (1 - 0.97f * i / 8f) * (0.4f + 0.6f * up); }
            for (int i = 0; i <= 8; i++) m.point(X[i], Y[i], Z[i], W[i] * 2.3f + 0.02f, alpha(VIOLET, 0.8f * on)); m.ribbon(SOFT, false, 0, 0.5f);
            stem(m, 9, 6, BLACK, INK, DEEP, 0, t);
        }
        for (int i = 0, n = m.some(30, 10); i < n; i++) { float k = frac(t * 0.03f + rnd(i, 5)), a = i * 2.4f + 2.6f * k * k + t * 0.02f, q = r * 1.25f * (1 - k * 0.93f), y = 1.5f * (1 - k) * (1 - k) * rnd(i, 6) + 0.12f; m.streak(SPARK, true, cos(a) * q, y, sin(a) * q, cos(a + 0.7f) * 0.35f, 0.1f, sin(a + 0.7f) * 0.35f, 0.07f, alpha(PALE, on * smooth(k * 6)), alpha(VIOLET, 0)); }
        for (int i = 0, n = m.some(12, 4); i < n; i++) { float k = frac(t * 0.018f + rnd(i, 8)), a = i * 2.4f + t * 0.03f; smoke(m, cos(a) * r * (1.05f - 0.3f * k), 0.2f + 0.5f * k, sin(a) * r * (1.05f - 0.3f * k), 0.22f + 0.26f * k, a + k, 0.75f * on * sin(PI * k)); }
    }

    /** Everything is drawn into one black point, then it tears open: black spikes, three crescents, a violet ring. */
    @Override public void burst(MagicMesh m, float t, float dur, float p) {
        float hit = 0.2f * dur, h = t - hit;
        if (h < 0) {
            float k = clamp(t / hit), r = p * mix(0.95f, 0.22f, k * k); m.halo(0, 0, 0, 0.6f, r * 2.3f, alpha(VIOLET, 0.8f)); m.orb(MOON, false, 0, 0, 0, r, 0, BLACK, EVEN, 18);
            for (int i = 0, n = m.some(18, 6); i < n; i++) { float d = p * (2.4f * (1 - k) + 0.3f); m.streak(STREAK, false, way(i, n, 0) * d, way(i, n, 1) * d, way(i, n, 2) * d, way(i, n, 0) * 0.6f * p, way(i, n, 1) * 0.6f * p, way(i, n, 2) * 0.6f * p, 0.05f * p, alpha(VIOLET, k), alpha(BLACK, 0)); }
            return;
        }
        float e = clamp(h / (dur - hit)), grow = ease(e * 3.2f), left = 1 - smooth((e - 0.45f) / 0.55f), thin = 1 - smooth((e - 0.35f) / 0.6f);
        for (int i = 0, n = m.some(12, 5); i < n; i++) { float d = p * (0.5f + 1.3f * ease(e)) * (0.5f + 0.6f * rnd(i, 3)); smoke(m, way(i, n, 0) * d, way(i, n, 1) * 0.7f * d + 0.3f * p * e, way(i, n, 2) * d, p * (0.35f + 0.4f * e), i + e, (1 - e) * smooth(e * 8)); }
        for (int i = 0, n = m.some(16, 9); i < n; i++) { float q = p * (1.35f + 1.25f * rnd(i, 7)) * grow, dx = way(i, n, 0), dy = way(i, n, 1), dz = way(i, n, 2); point3(m, dx * 0.1f * p, dy * 0.1f * p, dz * 0.1f * p, dx * q, dy * q, dz * q, 0.16f * p * thin, 0.10f * p * thin, 0.22f, 1, 5, i, BLACK, INK, 1); if (left > 0.05f) m.streak(SOFT, false, dx * 0.2f * q, dy * 0.2f * q, dz * 0.2f * q, dx * 0.85f * q, dy * 0.85f * q, dz * 0.85f * q, 0.30f * p, alpha(VIOLET, 0.75f * left), alpha(VIOLET, 0.35f * left)); }
        for (int i = 0; i < 3 && left > 0.03f; i++) { float a = i * 2.1f + 0.5f; crescent(m, cos(a) * 1.1f * p * ease(e), 0.15f * p * (i - 1), sin(a) * 1.1f * p * ease(e), sin(i * 1.7f) * 0.5f, 1, cos(i * 1.7f) * 0.5f, 1.35f * p * (0.6f + 0.4f * grow), (float) Math.atan2(cos(a), sin(a)) + 1.57f, left); }
        ripple(m, 0, 0, 0, 0, 1, 0, 3.0f * p, clamp(e * 1.4f), VIOLET); m.light(0, 0, 0, 1.2f * p * (1 - e) * (1 - e), VIOLET, 0.9f * (1 - e)); sparks(m, 0, 0, 0, 2.3f * p, e, 18, 11, PALE, VIOLET);
    }
}
