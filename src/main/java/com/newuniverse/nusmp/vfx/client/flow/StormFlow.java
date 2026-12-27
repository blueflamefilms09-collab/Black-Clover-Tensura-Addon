package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSoft.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Storm Magic: weather in one hand. Black cloud, wind that shows because it carries cloud and rain with it, rain, hail and lightning. */
final class StormFlow implements FlowTrio {
    private static final int LOW = 0xFF2C3442, HIGH = 0xFF97A6BC, MIST = 0xFFDCE8F4, WIND = 0xFFB4D2E8, RAIN = 0xFFA9D4F5, GLOW = 0xFF5FB2FF, CORE = 0xFFF2FBFF, ICE0 = 0xFF6C8FB2, ICE1 = 0xFFF2FAFF;

    /** Lightning from one point to another that strikes, jumps to another path and dies: {@code life} 0..1. */
    private static void strike(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float size, float life, int seed) {
        if (life <= 0 || life >= 1) return; float on = life < 0.18f ? 1 : life < 0.30f ? 0.35f : 1 - smooth((life - 0.30f) / 0.70f); int s = seed + (life < 0.30f ? 0 : 7), n = m.some(3, 1); float wild = 0.16f * len(x1 - x0, y1 - y0, z1 - z0);
        bolt(m, x0, y0, z0, x1, y1, z1, wild, size, s, on, GLOW, CORE);
        for (int i = 1; i < n; i++) { float f = 0.25f + 0.35f * i / n, a = s * 2.4f + i * 2.1f, l = wild * 2.2f; float bx = mix(x0, x1, f), by = mix(y0, y1, f), bz = mix(z0, z1, f); bolt(m, bx, by, bz, bx + cos(a) * l, by + (y1 - y0) * 0.22f, bz + sin(a) * l, wild * 0.5f, size * 0.5f, s + i, on * 0.8f, GLOW, CORE); }
    }

    /** Rain: thin drops in a ring q0..q1, from y1 down to y0. */
    private static void rain(MagicMesh m, int n, float q0, float q1, float y0, float y1, float slant, float t, float on, float wide) {
        for (int i = 0; i < n; i++) { float f = frac(t * (0.085f + 0.02f * rnd(i, 3)) + rnd(i, 1)), a = i * 2.4f, q = mix(q0, q1, (float) Math.sqrt(rnd(i, 2))), l = (y1 - y0) * 0.15f, dx = -sin(a) * slant * l, dz = cos(a) * slant * l, y = mix(y1, y0 + l, f), k = (y1 - y) * slant; m.streak(SOFT, false, cos(a) * q - sin(a) * k, y, sin(a) * q + cos(a) * k, dx, -l, dz, wide, alpha(RAIN, 0.15f * on), alpha(RAIN, 0.85f * on)); }
    }

    /** The wall of a whirl, between the bands on it: a soft skin round an axis, w0 wide at the foot, w1 at the mouth, bands of cloud and light in it that climb; it thins out where it turns away from you, so it has no outline. {@code lie}: along x, else upright. */
    private static void wall(MagicMesh m, boolean lie, float from, float to, float w0, float w1, float bend, float turn, float on) {
        int n = m.some(20, 10), rows = m.some(9, 6); if (on < 0.03f) return;
        for (int j = 0; j <= rows; j++) for (int i = 0; i <= n; i++) {
            float f = j / (float) rows, a = i % n * TAU / n, q = mix(w0, w1, (float) Math.pow(f, bend)), c = cos(a) * q, s = sin(a) * q, at = mix(from, to, f), k = 0.5f + 0.5f * sin(a * 2 + f * 13 + turn * 2), z = 0.5f + 0.5f * sin(a * 3 + f * 21 + turn * 3), ex = m.eye(0) - (lie ? at : c), ey = m.eye(1) - (lie ? c : at), ez = m.eye(2) - s, rim = smooth(2.4f * Math.abs(cos(a) * (lie ? ey : ex) + sin(a) * ez) / Math.max(0.01f, len(ex, ey, ez))); int col = alpha(blend(LOW, HIGH, 0.15f + 0.6f * k * z + 0.2f * f), rim * on * (0.50f + 0.35f * k) * smooth(f * 6 + 0.2f) * (lie ? 1 - smooth((f - 0.8f) / 0.2f) : 1));
            if (lie) m.node(at, c, s, 0.5f, 0.5f, col); else m.node(c, at, s, 0.5f, 0.5f, col);
        }
        m.net(SOFT, false, n + 1);
    }

    /** A hailstone. */
    private static void hail(MagicMesh m, float x, float y, float z, float s, float turn) { rock(m, x, y, z, s, turn, ICE0, ICE1); }

    /** Storm Front: a storm lying on its side. It bores forward, dark cloud round a clear eye, wind and hail in its coils, lightning along it; at the target it opens up like a flower. */
    @Override public void cast(MagicMesh m, float t, float dur, float L, float p, int kind) {
        float arrive = 0.42f * dur, go = clamp(t / arrive), h = clamp((t - arrive) / (dur - arrive)), x = L * go, back = Math.min(x, 4.8f * p), left = 1 - smooth((h - 0.10f) / 0.55f), wide = 1 + 0.6f * ease(h * 2);
        if (left > 0.03f && back > 0.15f) {
            wall(m, true, x - back, x, 0.08f * p, 0.66f * p * wide, 1.3f, t * 0.75f, 0.85f * left);
            for (int c = 0, k = m.some(5, 3); c < k; c++) { for (int i = 0; i < 14; i++) { float f = i / 13f, a = c * TAU / k + f * 11f - t * 0.75f, q = p * (0.10f + 0.60f * (float) Math.pow(f, 1.3f)) * wide; X[i] = x - back * (1 - f); Y[i] = cos(a) * q; Z[i] = sin(a) * q; W[i] = p * (0.05f + 0.16f * f) * wide; A[i] = smooth(f * 3) * (i == 13 ? 0.2f : 1); } if (c % 2 == 0) tube(m, 14, LOW, HIGH, 0.92f * left); else tube(m, 14, WIND, MIST, 0.62f * left); }
            for (int i = 0, k = m.some(10, 4); i < k; i++) { float f = 0.35f + 0.65f * rnd(i, 1), a = i * 2.4f - t * 0.9f + f * 6, q = p * (0.16f + 0.62f * f) * wide; hail(m, x - back * (1 - f), cos(a) * q, sin(a) * q, p * 0.085f * (0.7f + 0.6f * rnd(i, 2)) * left, t * 0.4f + i); }
            for (int i = 0; i < 2; i++) { float beat = (t + i * 2.5f) / 5f; int b = (int) beat; float f0 = 0.25f + 0.3f * rnd(b, i), a = b * 2.4f + i * 3; strike(m, x - back * (1 - f0), cos(a) * 0.25f * p, sin(a) * 0.25f * p, x + 0.1f * p, cos(a + 1.5f) * 0.55f * p, sin(a + 1.5f) * 0.55f * p, 0.028f * p, frac(beat), b + i * 9); }
        }
        for (int i = 0, k = m.some(8, 4); i < k; i++) { float f = (i + 0.5f) / k, a = (t - arrive * f - 1) / 12; if (a > 0 && a < 1) puff(m, L * f, (rnd(i, 1) - 0.5f) * 0.6f * p + 0.2f * a, (rnd(i, 2) - 0.5f) * 0.8f * p, p * (0.22f + 0.30f * a), 0xFF55606F, HIGH, 0.42f * (1 - a), i, t); }
        if (h <= 0) return;
        for (int c = 0, k = m.some(6, 4); c < k; c++) { float g = ease(h * 1.6f), fade = 1 - smooth((h - 0.35f) / 0.55f); for (int i = 0; i < 10; i++) { float f = i / 9f, a = c * TAU / k + f * 2.0f - t * 0.35f, q = p * (0.25f + 1.35f * g * (0.45f + 0.55f * f)); X[i] = L - 0.15f * p - 0.35f * p * f * g; Y[i] = cos(a) * q; Z[i] = sin(a) * q; W[i] = p * 0.17f * sin(PI * (0.08f + 0.88f * f)); A[i] = sin(PI * f); } if (fade > 0.03f) tube(m, 10, c % 2 == 0 ? LOW : WIND, c % 2 == 0 ? HIGH : MIST, 0.85f * fade); }
        for (int i = 0; i < 4; i++) { float a = i * TAU / 4 + 0.6f, l = p * 1.25f; strike(m, L, 0, 0, L - 0.3f * p, cos(a) * l, sin(a) * l, 0.045f * p, (h - 0.03f * i) / 0.45f, i * 5 + 2); }
        for (int i = 0, k = m.some(14, 6); i < k; i++) { float d = p * (0.6f + rnd(i, 7)) * ease(h * 1.6f); if (h < 0.85f) hail(m, L + way(i, k, 0) * d * 0.6f, way(i, k, 1) * d + 0.3f * p * h - 2.4f * p * h * h, way(i, k, 2) * d, p * 0.10f * (1 - h), i + h * 9); }
        m.light(L, 0, 0, 1.4f * p, GLOW, clamp(1 - h * 3.5f)); ripple(m, L, 0, 0, 1, 0, 0, 1.9f * p, h * 1.7f, MIST);
    }

    /** Thundercloud: a heavy cloud hangs over the place and turns; rain falls out of it, wind runs round the edge, and again and again lightning comes down. */
    @Override public void zone(MagicMesh m, float t, float dur, float r) {
        float in = smooth(t / 12), left = 1 - smooth((t - dur + 10) / 9), on = in * left, s = 0.42f + 0.15f * r, high = 3.0f + 0.32f * r; if (on <= 0.02f) return;
        float beat = t / 9f; int b = (int) beat; float life = frac(beat) * 9 / 7, flash = t > 10 && on > 0.9f ? Math.max(0, 1 - life * 2.2f) : 0; int dark = blend(LOW, 0xFF8FB8E8, 0.55f * flash), pale = blend(HIGH, 0xFFF4FAFF, 0.7f * flash);
        for (int ring = 0; ring < 3; ring++) for (int i = 0, k = ring == 0 ? 1 : m.some(ring == 1 ? 6 : 11, ring == 1 ? 4 : 6); i < k; i++) {                                    // the cloud: a wide low roof of puffs, thicker in the middle
            float a = i * TAU / k + ring * 0.5f + t * (0.030f - 0.006f * ring), q = r * (ring == 0 ? 0 : ring == 1 ? 0.42f : 0.84f) * (0.4f + 0.6f * in), g = rnd(i, ring + 4); puff(m, cos(a) * q, high + s * (0.45f - 0.22f * ring + 0.25f * g), sin(a) * q, r * (ring == 0 ? 0.52f : 0.36f + 0.10f * g) * (0.5f + 0.5f * in), dark, pale, 0.96f * on, i + ring * 20, t);
        }
        for (int c = 0, k = m.some(5, 3); c < k; c++) { for (int i = 0; i < 12; i++) { float f = i / 11f, a = c * TAU / k + f * 2.2f + t * 0.05f, q = r * mix(0.95f, 0.30f, f) * (0.5f + 0.5f * in); X[i] = cos(a) * q; Y[i] = high - s * (0.35f + 0.30f * f); Z[i] = sin(a) * q; W[i] = s * 0.30f * sin(PI * (0.1f + 0.85f * f)); A[i] = sin(PI * f); } tube(m, 12, dark, pale, 0.80f * on); }
        rain(m, m.some(90, 30), 0.1f, r * 0.96f, 0.03f, high - 0.2f, 0.10f, t, on, 0.022f * s + 0.008f);
        for (int i = 0, k = m.some(14, 5); i < k; i++) { float f = frac(t * 0.10f + rnd(i, 5)); int o = (int) (t * 0.10f + rnd(i, 5)) * 5 + i; float a = o * 2.4f, q = r * 0.92f * (float) Math.sqrt(rnd(o, 6)); ripple(m, cos(a) * q, 0.04f, sin(a) * q, 0, 1, 0, 0.35f * s, f, alpha(RAIN, 0.7f * on)); }
        for (int c = 0, k = m.some(6, 3); c < k; c++) { float f0 = frac(t * 0.022f + c * 0.618f), lift = high * 0.75f * f0; for (int i = 0; i < 10; i++) { float f = i / 9f, a = c * 2.4f + f * 1.5f + t * 0.16f; X[i] = cos(a) * r; Y[i] = 0.25f + lift + 0.35f * s * f; Z[i] = sin(a) * r; W[i] = s * 0.10f * sin(PI * f); A[i] = sin(PI * f); } tube(m, 10, WIND, MIST, 0.55f * on * sin(PI * f0)); }
        if (t > 10 && on > 0.9f) { float a = b * 2.4f, q = r * (0.25f + 0.55f * rnd(b, 2)), x = cos(a) * q, z = sin(a) * q; strike(m, x * 0.6f, high - 0.2f, z * 0.6f, x, 0.05f, z, 0.05f * s, life, b * 3); if (life < 1) { m.light(x, 0.2f, z, 0.9f * s, GLOW, 1 - life); ripple(m, x, 0.06f, z, 0, 1, 0, 1.1f * s, life * 1.3f, CORE); } }
    }

    /** Maelstrom: the cloud drops, a column of wind stands round the target from the ground up to it, hail and rain fly round in it; then one great bolt down the middle, and the column is torn open. */
    @Override public void burst(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), foot = -0.95f * p, in = ease(e / 0.22f), hit = (e - 0.46f) / 0.54f, open = hit <= 0 ? 0 : ease(hit * 1.4f), left = 1 - smooth((e - 0.58f) / 0.36f), high = 3.3f * p, turn = t * 0.42f;
        if (left > 0.03f) {
            wall(m, false, foot, foot + high * in, p * (0.62f + 1.1f * open * 0.4f), p * (0.62f + 0.95f * in * in + 1.1f * open), 2, turn, 0.95f * left);
            for (int c = 0, k = m.some(6, 4); c < k; c++) { int n = m.some(23, 13); for (int i = 0; i < n; i++) { float g = i / (n - 1f), f = g * in, a = c * TAU / k + f * 9.5f - turn, q = p * (0.72f + 0.85f * f * f + 1.1f * open * (0.4f + 0.6f * f)); X[i] = cos(a) * q; Y[i] = foot + high * f; Z[i] = sin(a) * q; W[i] = p * (0.08f + 0.13f * f); A[i] = smooth((f + 0.03f) * 6) * sin(PI * (0.08f + 0.84f * g)); } if (c % 2 == 0) tube(m, n, LOW, HIGH, 0.88f * left); else tube(m, n, WIND, MIST, 0.50f * left); }
            for (int i = 0, k = m.some(9, 5); i < k; i++) { float a = i * TAU / k - turn * 0.5f, q = p * (1.15f + 0.9f * open); puff(m, cos(a) * q, foot + high * in + 0.10f * p, sin(a) * q, p * 0.72f * in, LOW, HIGH, 0.92f * left, i, t); }
            puff(m, 0, foot + high * in + 0.25f * p, 0, p * 1.0f * in, LOW, HIGH, 0.95f * left, 20, t);
            for (int i = 0, k = m.some(16, 7); i < k; i++) { float f = frac(rnd(i, 1) + t * 0.02f), a = i * 2.4f - turn * 1.3f, q = p * (0.85f + 0.7f * f + 1.4f * open); hail(m, cos(a) * q, foot + high * 0.85f * f * in, sin(a) * q, p * 0.085f * (0.7f + 0.6f * rnd(i, 2)) * left, t * 0.5f + i); }
            for (int i = 0, k = m.some(26, 9); i < k; i++) { float f = rnd(i, 4), a = i * 2.4f - turn * 1.6f, q = p * (0.95f + 0.8f * f + 1.2f * open); m.streak(SOFT, false, cos(a) * q, foot + high * f * in, sin(a) * q, sin(a) * 0.45f * p, -0.12f * p, -cos(a) * 0.45f * p, 0.022f * p, alpha(RAIN, 0), alpha(RAIN, 0.9f * left)); }
        }
        for (int i = 0, k = m.some(9, 5); i < k; i++) { float a = i * TAU / k - turn * 0.4f, q = p * (1.0f + 0.25f * rnd(i, 3) + 1.5f * open); puff(m, cos(a) * q, foot + 0.22f * p, sin(a) * q, p * (0.34f + 0.20f * open), 0xFF6B7686, MIST, 0.55f * in * (1 - smooth((e - 0.65f) / 0.33f)), i + 40, t); }
        if (hit > 0) {
            strike(m, 0, foot + high, 0, 0, foot, 0, 0.10f * p, hit / 0.75f, 5); m.light(0, foot + 0.4f * p, 0, 2.1f * p, GLOW, clamp(1 - hit * 2.2f));
            for (int i = 0, k = m.some(6, 3); i < k; i++) { float a = i * TAU / k + 0.3f, l = p * 1.7f; strike(m, 0, foot + 0.06f * p, 0, cos(a) * l, foot + 0.05f * p, sin(a) * l, 0.032f * p, (hit - 0.02f * i) / 0.45f, i * 3 + 1); }
            ripple(m, 0, foot + 0.08f * p, 0, 0, 1, 0, 2.8f * p, hit * 1.6f, CORE);
        }
    }
}
