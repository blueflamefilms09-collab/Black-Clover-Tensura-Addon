package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Gravity Magic: a black ball round which light itself is bent; stones that lose their weight and get it back; a press that nobody stands up under. */
final class GravityFlow implements FlowTrio {
    private static final int BLACK = 0xFF07030F, NIGHT = 0xFF1B0B33, VIOLET = 0xFFB45AFF, PALE = 0xFFEBD3FF, WHITE = 0xFFFFFFFF, ROCK = 0xFF1C1826, LIT = 0xFF8D80A6;

    /** A black ball with the light bent round it: a thin bright edge, and a tilted disc of light that runs before and behind it. */
    private static void hole(MagicMesh m, float x, float y, float z, float r, float t, float left) {
        if (r < 0.02f || left < 0.03f) return;
        m.halo(x, y, z, 0.7f * r, 3.0f * r, alpha(VIOLET, 0.55f * left)); disc(m, x, y, z, r, t, left, false);
        m.orb(MOON, false, x, y, z, r, 0, alpha(BLACK, left), EVEN, 20); m.orb(SOFT, true, x, y, z, r * 1.10f, 0, alpha(PALE, left), RIM, 20);
        disc(m, x, y, z, r, t, left, true);
    }
    /** One half of the disc of light: the one before the ball or the one behind it. */
    private static void disc(MagicMesh m, float x, float y, float z, float r, float t, float left, boolean near) {
        axes(0.30f, 1, 0.22f); float ex = m.eye(0) - x, ez = m.eye(2) - z, a0 = (float) Math.atan2(F[6] * ex + F[8] * ez, F[3] * ex + F[5] * ez) + (near ? 0 : PI); int n = Math.max(6, m.some(12, 6));
        for (int k = 0; k < 4; k++) for (int i = 0; i <= n; i++) {
            float a = a0 - PI / 2 + PI * i / n, q = r * (k == 0 ? 1.25f : k == 1 ? 1.45f : k == 2 ? 1.95f : 2.6f), c = cos(a) * q, s = sin(a) * q, lump = 0.65f + 0.35f * sin(a * 3 - t * 0.9f + k); m.node(x + F[3] * c + F[6] * s, y + F[4] * c + F[7] * s, z + F[5] * c + F[8] * s, 0.5f, 0.5f, alpha(k == 1 ? WHITE : k == 2 ? VIOLET : PALE, left * lump * (k == 0 || k == 3 ? 0 : k == 1 ? 0.95f : 0.5f)));
        }
        m.net(SOFT, true, n + 1);
    }

    private static void rock(MagicMesh m, float x, float y, float z, float s, float turn, float left) { FlowSolids.rock(m, x, y, z, s * 1.25f * left, turn, ROCK, LIT); }

    /** Gravity Sphere: the ball draws the light and the stones on its way in after it; where it stops everything falls into it, and it lets go in one shove. */
    @Override public void cast(MagicMesh m, float t, float dur, float L, float p, int kind) {
        float arrive = 0.44f * dur, go = clamp(t / arrive), x = L * go * go * (1.6f - 0.6f * go), h = t - arrive, e = clamp(h / (0.52f * dur)), r = 0.34f * p * (h < 0 ? 0.4f + 0.6f * smooth(t / 3) : e < 0.35f ? 1 + 0.55f * smooth(e / 0.35f) : 1.55f * (1 - smooth((e - 0.35f) / 0.12f)));
        float pull = h < 0 ? 1 : 1 - smooth(e / 0.4f);
        for (int k = 0, n = m.some(7, 3); k < n; k++) {                                         // lines of light bent into it from behind
            float a = k * TAU / n + t * 0.16f; for (int i = 0; i <= 10; i++) { float f = i / 10f, b = a + 2.2f * f * f, q = p * (0.95f * (1 - f) + 0.30f * f) * smooth(f * 5 + 0.2f), at = x - 2.9f * p * (1 - f) * Math.min(1, go * 1.6f); m.point(Math.max(at, 0), cos(b) * q, sin(b) * q, 0.05f * p * f, alpha(k % 2 == 0 ? VIOLET : PALE, pull * 0.85f * f)); } m.ribbon(RIBBON, true, 0, 0.5f);
        }
        for (int i = 0, n = m.some(11, 5); i < n; i++) { float f = frac(rnd(i, 1) + t * 0.055f), a = i * 2.4f + t * 0.22f + 3 * f, q = p * mix(1.05f, 0.25f, f * f), at = x - 2.4f * p * (1 - f); if (at < 0 || pull <= 0.02f) continue; rock(m, at, cos(a) * q, sin(a) * q, p * 0.13f * (0.6f + 0.7f * rnd(i, 2)) * (1 - 0.6f * f), a, pull); }
        hole(m, x, 0, 0, r, t, 1);
        if (e > 0.42f) { float b = (e - 0.42f) / 0.58f; ripple(m, L, 0, 0, 1, 0, 0, 2.0f * p, b, WHITE); ripple(m, L, 0, 0, 0, 1, 0, 2.3f * p, b * 0.9f, VIOLET); m.light(L, 0, 0, 1.4f * p, PALE, clamp(1 - b * 2.4f)); for (int i = 0, n = m.some(12, 6); i < n; i++) { float d = p * (0.2f + 1.9f * ease(b)) * (0.6f + 0.6f * rnd(i, 4)); rock(m, L + way(i, n, 0) * d, way(i, n, 1) * d - 1.2f * p * b * b, way(i, n, 2) * d, 0.13f * p, i + t * 0.4f, 1 - smooth((b - 0.5f) / 0.5f)); } }
    }

    /** Gravity Well: stones and light lose their weight and rise along the rim; then ring after ring of weight comes down and presses everything flat, in towards the ball in the middle. */
    @Override public void zone(MagicMesh m, float t, float dur, float r) {
        float in = smooth(t / 9), left = 1 - smooth((t - dur + 9) / 9), s = 0.42f + 0.15f * r, beat = 20, b = frac(t / beat); if (left <= 0) return;
        m.sign(SOFT, false, 0, 0.03f, 0, 0, 1, 0, r * 1.35f, 0, alpha(BLACK, 0.80f * in * left));
        for (int k = 0, n = m.some(26, 10); k < n; k++) {                                       // light runs in over the ground, sinks and turns
            float a0 = k * TAU / n, f0 = frac(t / 24 + rnd(k, 1)); for (int i = 0; i <= 9; i++) { float f = clamp(f0 * 1.55f - 0.55f + 0.55f * i / 9f), q = r * (1 - 0.92f * f), a = a0 + 1.5f * f * f, y = 0.10f + 0.55f * s * (1 - f) * (1 - f) * sin(PI * clamp(1 - f)); m.point(cos(a) * q, y, sin(a) * q, 0.065f * s * i / 9f + 0.01f, alpha(k % 3 == 0 ? PALE : VIOLET, left * in * 0.9f * i / 9f * smooth((1 - f0) * 5) * smooth(f0 * 5))); } m.ribbon(RIBBON, true, 0, 0.5f);
        }
        for (int k = 0; k < 2; k++) {                                                           // the weight: a heavy dark ring that falls and hits the ground
            float f = frac(t / beat + 0.5f * k), fall = clamp(f / 0.42f), y = 3.6f * s * (1 - fall * fall), show = smooth(f * 8) * left * (1 - smooth((f - 0.42f) / 0.25f)), q = r * (k == 0 ? 1 : 0.62f); if (t < beat * (0.5f * k) && k == 1) continue;
            hoop(m, 0, y + 0.10f * s, 0, 0, 1, 0, q, 0.10f * s, 0.10f * s, 0, 36, BLACK, 0xFF5B3A8C, show);
            for (int o = -1; o < 2; o += 2) { int n = Math.min(60, m.some(40, 18)); for (int i = 0; i <= n; i++) { float a = TAU * i / n; m.point(cos(a) * q * (1 + 0.02f * o), y + 0.10f * s * (1 + o), sin(a) * q * (1 + 0.02f * o), 0.045f * s, alpha(o < 0 ? PALE : VIOLET, show)); } m.ribbon(RIBBON, true, 0, 0.5f); }
            for (int i = 0, n = m.some(14, 6); i < n; i++) { float a = i * TAU / n + k; m.streak(STREAK, true, cos(a) * q, y + 1.5f * s, sin(a) * q, 0, -1.4f * s, 0, 0.05f * s, alpha(VIOLET, 0), alpha(VIOLET, 0.8f * show * (1 - fall * fall * 0.3f))); }
            if (f > 0.42f) { float e = (f - 0.42f) / 0.5f; ripple(m, 0, 0.10f, 0, 0, 1, 0, q * 1.25f, 0.45f + 0.55f * e, PALE); }
        }
        float lift = b < 0.42f ? smooth(b / 0.42f) : 1 - ease((b - 0.42f) / 0.10f);
        for (int i = 0, n = m.some(30, 9); i < n; i++) { float a = i * 2.39996f + 0.004f * t, q = r * (0.35f + 0.72f * (float) Math.sqrt(rnd(i, 2))), hi = s * (0.5f + 1.5f * rnd(i, 3)) * lift * in, big = s * (0.10f + 0.14f * rnd(i, 4)); rock(m, cos(a) * q, 0.4f * big + hi, sin(a) * q, big, i + lift * (rnd(i, 5) - 0.5f) * 2, left * in); if (lift < 0.98f && b > 0.42f && b < 0.6f) m.streak(STREAK, true, cos(a) * q, 0.3f + hi + 1.2f * s, sin(a) * q, 0, -1.1f * s, 0, 0.06f * s, alpha(PALE, 0), alpha(PALE, 0.5f * left)); }
        hole(m, 0, 2.9f * s + 0.08f * s * sin(t * 0.15f), 0, 0.42f * s * in * left, t, left);
        m.streak(SOFT, true, 0, 2.7f * s, 0, 0, -2.6f * s, 0, 0.8f * s, alpha(VIOLET, 0.45f * left * in), alpha(VIOLET, 0.05f * left));
    }

    /** Weight: everything round about is torn loose and drawn in to one point, for a moment nothing moves, then the whole weight comes down. */
    @Override public void burst(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), in = clamp(e / 0.40f), out = clamp((e - 0.46f) / 0.54f), foot = -0.95f * p; int n = m.some(20, 9);
        if (out <= 0) {
            float g = in * in; for (int i = 0; i < n; i++) { float f = 1 - g, a = i * 2.4f + 4.5f * g, q = 2.3f * p * (0.7f + 0.4f * rnd(i, 1)) * f + 0.25f * p, y = foot * f + way(i, n, 1) * 1.3f * p * f * smooth(in * 2.5f); rock(m, cos(a) * q, y, sin(a) * q, p * (0.12f + 0.12f * rnd(i, 2)) * (0.35f + 0.65f * f), a, smooth(e * 12)); }
            for (int k = 0, c = m.some(9, 4); k < c; k++) { for (int i = 0; i <= 9; i++) { float f = i / 9f, a = k * TAU / c + 2.4f * f + 3 * g, q = p * mix(2.6f * (1 - 0.6f * g), 0.3f, f); m.point(cos(a) * q, (k % 3 - 1) * 0.8f * p * (1 - f), sin(a) * q, 0.05f * p * f, alpha(k % 2 == 0 ? VIOLET : PALE, 0.9f * f * smooth(in * 4))); } m.ribbon(RIBBON, true, 0, 0.5f); }
            hole(m, 0, 0, 0, p * 0.55f * smooth(in * 1.6f) * (1 - 0.55f * smooth((e - 0.36f) / 0.1f)), t, 1);
        } else {
            float left = 1 - smooth((out - 0.45f) / 0.55f), press = ease(out * 3); m.light(0, 0, 0, 1.6f * p, PALE, clamp(1 - out * 4));
            for (int k = 0; k < 3; k++) { float d = clamp(out * 3.2f - 0.35f * k), y = mix(1.7f * p, foot + 0.08f * p, d * d); hoop(m, 0, y, 0, 0, 1, 0, p * (0.8f + 0.55f * k) * (1 + 0.25f * press), 0.045f * p, 0.05f * p, 0, 28, BLACK, 0xFF5B3A8C, (1 - smooth(out * 1.7f - 0.15f)) * smooth(d * 5)); for (int i = 0; i <= 36; i++) { float a = i * TAU / 36, q = p * (0.8f + 0.55f * k) * (1 + 0.25f * press); m.point(cos(a) * q, y + 0.05f * p, sin(a) * q, 0.05f * p, alpha(k == 1 ? PALE : VIOLET, left * smooth(d * 5))); } m.ribbon(RIBBON, true, 0, 0.5f); if (d > 0) ripple(m, 0, y, 0, 0, 1, 0, p * (1.0f + 0.55f * k) * 1.2f, 0.35f + 0.65f * out, k == 1 ? PALE : VIOLET); }
            ripple(m, 0, foot + 0.06f * p, 0, 0, 1, 0, 3.0f * p, out * 1.3f, WHITE);
            for (int i = 0, c = m.some(18, 8); i < c; i++) { float a = i * TAU / c; m.streak(STREAK, true, cos(a) * p * (0.4f + 1.0f * rnd(i, 3)), 2.6f * p, sin(a) * p * (0.4f + 1.0f * rnd(i, 3)), 0, -3.3f * p * press, 0, 0.08f * p, alpha(VIOLET, 0), alpha(PALE, 0.8f * left * (1 - out))); }
            for (int i = 0; i < n; i++) { float a = i * 2.4f + 4.5f, d = p * (0.3f + 2.2f * ease(out) * (0.6f + 0.5f * rnd(i, 1))), y = foot + p * 0.12f + p * 0.7f * Math.max(0, sin(PI * clamp(out * 2.2f))) * rnd(i, 4); rock(m, cos(a) * d, y, sin(a) * d, p * (0.10f + 0.10f * rnd(i, 2)), a + out * 5, left); }
            sparks(m, 0, foot + 0.2f * p, 0, 1.9f * p, out * 1.2f, 18, 5, WHITE, VIOLET);
        }
    }
}
