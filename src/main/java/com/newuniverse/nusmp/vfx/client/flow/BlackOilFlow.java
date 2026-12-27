package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowWet.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Black Oil Magic: heavy black tar round a churned, glowing magenta liquid, and small white candle flames that burn on it: the Curse Candle Ritual. */
final class BlackOilFlow implements FlowTrio {
    private static final int BLACK = 0xFF07030B, TAR = 0xFF3A2438, SHEEN = 0xFFFF9BE4, DEEP = 0xFF7A0A4C, HOT = 0xFFFF2FA0, PINK = 0xFFFFA6E2, WHITE = 0xFFFFF6FF;

    private static void tar() { dye(BLACK, TAR, SHEEN); }
    private static void oil() { dye(DEEP, HOT, WHITE); }

    /** A candle flame: a firm white drop that licks upward, pink light round it, on a black wick of tar. */
    private static void candle(MagicMesh m, float x, float y, float z, float h, float t, int seed) {
        if (h < 0.03f) return; float lick = 1 + 0.10f * sin(t * 0.9f + seed * 2), b = 0.10f * h * sin(t * 0.45f + seed);
        m.halo(x, y + 0.35f * h, z, 0.3f * h, 1.5f * h, alpha(HOT, 0.75f)); m.halo(x, y + 0.35f * h, z, 0.2f * h, 0.75f * h, alpha(WHITE, 0.6f));
        int n = 7, sides = m.some(7, 4);
        for (int i = 0; i < n; i++) for (int s = 0; s <= sides; s++) { float f = i / (n - 1f), q = h * 0.24f * (float) Math.pow(sin(PI * (float) Math.pow(f * 0.98f + 0.01f, 0.55f)), 0.9f), a = TAU * (s % sides) / sides; m.node(x + cos(a) * q + b * f * f, y + h * lick * f, z + sin(a) * q + 0.6f * b * f * f, 0.4f, 0.4f, blend(blend(0xFFFFB8EA, 0xFFFFFFFF, smooth(f * 4)), PINK, 0.55f * smooth((f - 0.6f) * 2.5f)) | 0xFF000000); } m.net(MOON, false, sides + 1);
    }

    /** Oil Shot: drops of tar are sucked together and take in a glowing heart; it flies as a heavy drop bound with black ropes, a candle flame on its back, dragging a thread that sags and drips; it bursts on the target, clings, and burns there with small flames. */
    @Override public void cast(MagicMesh m, float t, float dur, float L, float p, int kind) {
        float arrive = 0.42f * dur, draw = clamp(t / (0.15f * dur)), go = clamp((t - 0.09f * dur) / (0.33f * dur)), h = clamp((t - arrive) / (dur - arrive)), x = L * go * (0.6f + 0.4f * go), lift = 0.05f * L * Math.min(1, 3 / Math.max(1, L)) * 4 * go * (1 - go);
        tar(); if (draw < 1) for (int i = 0, n = m.some(8, 4); i < n; i++) { float a = i * TAU / n + 2 * draw, q = p * 0.8f * (1 - draw * draw); glob(m, 0, cos(a) * q, sin(a) * q, 0, -cos(a), -sin(a), 0.10f * p, 0.8f, t, i, 7, 1); }
        float r = 0.34f * p * draw;
        if (h <= 0) {
            oil(); m.halo(x, lift, 0, 0.3f * p, 0.95f * p * draw, alpha(HOT, 0.6f)); glob(m, x, lift, 0, 1, 0.12f * (0.5f - go), 0, r, 1.5f, t, 1, 16, 1); tar();
            for (int k = 0; k < 3; k++) { int n = 12; for (int i = 0; i < n; i++) { float f = i / (n - 1f), at = 1.0f - 2.9f * f, q = r * (at > 0 ? (float) Math.sqrt(Math.max(0, 1 - at * at)) : 1 - 0.40f * at * at * 0.6f) * 1.06f, a = k * TAU / 3 + f * 2.6f - t * 0.35f; q = Math.max(0.02f, q * (at < -1.2f ? 1 - (-1.2f - at) : 1)); X[i] = x + at * r; Y[i] = lift + cos(a) * q; Z[i] = sin(a) * q; W[i] = r * 0.26f * (0.5f + 0.6f * sin(PI * f)) + 0.004f; } rope(m, n, 6, 1); }
            candle(m, x - 0.2f * r, lift + r * 1.02f, 0, 0.55f * p * draw * smooth(go * 5), t, 1);
        }
        float tail = Math.min(x, 3.2f * p) * (1 - smooth(h * 3));                               // the thread it drags
        if (tail > 0.3f * p) { int n = 16; tar(); for (int i = 0; i < n; i++) { float f = i / (n - 1f); X[i] = x - r * 1.6f * (h <= 0 ? 1 : 0) - tail * f; Y[i] = lift - 0.16f * tail * f * (0.6f + f) + 0.05f * p * sin(f * 9 + t * 0.5f) * f; Z[i] = 0.06f * p * sin(f * 6 - t * 0.4f) * f; W[i] = p * (0.10f * (1 - f) * (1 + 0.45f * sin(f * 17 + t * 0.7f)) + 0.010f); } rope(m, n, 7, 1);
            for (int i = 0, k = m.some(7, 3); i < k; i++) { float f = frac(t * 0.09f + i / (float) k), at = (i + 0.5f) / k; glob(m, x - 0.4f * p - tail * at, lift - 0.16f * tail * at * (0.6f + at) - 1.2f * p * f * f - 0.08f * p, 0, 0, -1, 0, p * 0.06f * (1 - 0.6f * f), 1.2f, t, i, 6, 1); } }
        if (h > 0) {
            float grow = ease(h * 5), melt = smooth((h - 0.55f) / 0.42f); m.light(L, 0, 0, 1.3f * p, HOT, clamp(1 - h * 5)); tar(); crown(m, L - 0.15f * p, 0, 0, -1, 0.25f, 0, 1.15f * p, 0.65f * p, h * 1.6f, 9, 3, 1);
            oil(); glob(m, L, -0.5f * p * melt, 0, 0, 1, 0, 0.46f * p * grow * (1 - melt), 0.1f, t, 4, 14, 1); tar();
            for (int k = 0, n = m.some(7, 4); k < n; k++) { float a = k * TAU / n, c = cos(a), d = sin(a), l = p * (0.95f + 0.5f * rnd(k, 1)); int q = 9; for (int i = 0; i < q; i++) { float f = i / (q - 1f); X[i] = L + c * l * f * grow; Z[i] = d * l * f * grow; Y[i] = p * (0.38f - 1.1f * f * f * (0.4f + 0.6f * clamp(h * 2)) - 0.9f * melt); W[i] = p * (0.17f * (1 - 0.7f * f) + (i == q - 1 ? 0.05f : 0)) * (1 - 0.85f * melt) + 0.004f; } rope(m, q, 7, 1); }     // tar that runs down off the target
            for (int i = 0; i < 3; i++) { float a = i * 2.1f + 0.6f; candle(m, L + cos(a) * 0.45f * p, 0.42f * p - 0.9f * p * melt, sin(a) * 0.45f * p, 0.62f * p * smooth((h - 0.12f - 0.05f * i) * 7) * (1 - smooth((h - 0.75f) / 0.2f)), t, i); }
            for (int i = 0, n = m.some(16, 6); i < n; i++) { float d = p * (0.3f + 1.6f * ease(h * 1.2f) * (0.6f + 0.6f * rnd(i, 5))), y = FlowSolids.way(i, n, 1) * d + 0.8f * p * h - 2.4f * p * h * h; if (i % 3 == 0) oil(); else tar(); glob(m, L + FlowSolids.way(i, n, 0) * d, y, FlowSolids.way(i, n, 2) * d, FlowSolids.way(i, n, 0), FlowSolids.way(i, n, 1) + 0.6f - 3 * h, FlowSolids.way(i, n, 2), p * (0.06f + 0.06f * rnd(i, 6)) * (1 - h * h), 0.8f, t, i, 6, 1); }
        }
    }

    /** The pool: churned glowing oil inside a thick ragged rim of tar. {@code r} its radius now, {@code s} the size of its waves. */
    private static void pool(MagicMesh m, float y, float r, float s, float t, float left) {
        if (r < 0.1f) return; int n = m.some(30, 14), rows = m.some(8, 5);
        for (int k = 0; k <= rows; k++) for (int i = 0; i <= n; i++) {                          // cooled skin and hot cracks, slowly turning against each other
            float f = k / (float) rows, a = TAU * (i % n) / n, q = r * 0.93f * f, u = cos(a) * q / s, v = sin(a) * q / s, w = sin(u * 2.3f + 1.2f * sin(v * 1.7f + t * 0.05f) + t * 0.06f) + sin(v * 2.6f - 1.3f * sin(u * 1.4f - t * 0.04f) - t * 0.05f), ridge = 1 - Math.abs(w) * 0.8f; ridge = clamp(ridge); ridge *= ridge;
            m.node(cos(a) * q, y + s * (0.05f + 0.07f * ridge + 0.02f * sin(f * 9 - t * 0.2f)), sin(a) * q, 0.4f, 0.4f, blend(blend(0xFFB4116E, HOT, 0.5f + 0.5f * clamp(w * 0.6f)), blend(PINK, WHITE, 0.4f * ridge), ridge) | 0xFF000000);
        } m.net(MOON, false, n + 1);
        tar(); int c = m.some(32, 16), sides = m.some(5, 4);
        for (int i = 0; i <= c; i++) for (int k = 0; k <= sides; k++) { float a = TAU * (i % c) / c, b = PI * k / sides, thick = s * (0.20f + 0.07f * sin(a * 5 + 1) + 0.05f * sin(a * 9 + t * 0.08f)), q = r * (0.965f + 0.035f * sin(a * 7 + 2)) + cos(b) * thick, py = y + sin(b) * thick * 0.95f, x = cos(a) * q, z = sin(a) * q; m.node(x, py, z, 0.4f, 0.4f, wet(m, x, py, z, cos(a) * cos(b), sin(b) + 0.2f, sin(a) * cos(b), 1)); } m.net(MOON, false, sides + 1);
        m.ring(0, r * 0.90f, alpha(HOT, 0.50f * left)); m.ring(0.7f * s, r * 0.96f, alpha(HOT, 0)); m.turned(SOFT, true, 0, y + 0.05f, 0, 0, 1, 0, m.some(30, 12), 0, 0, 0.5f, 0.5f, 0, EVEN);
    }

    /** Oil Pool: the owner's picture. The oil spreads, its rim of tar rises in slow tongues, bubbles swell and burst, white candles burn over it. */
    @Override public void zone(MagicMesh m, float t, float dur, float r) {
        float over = clamp((t - dur + 9) / 9), left = 1 - smooth(over), s = 0.42f + 0.15f * r, in = ease(t / 9), live = in * left; if (live <= 0.03f) return;
        pool(m, 0.01f, r * live, s, t, left);
        for (int i = 0, n = m.some(11, 6); i < n; i++) {                                        // tongues of tar that rise out of the rim, bend over and sink again
            float a = (i + 0.4f * rnd(i, 1)) * TAU / n, beat = 0.5f + 0.5f * sin(t * 0.075f + i * 2.1f), g = smooth((t - 3) / 9) * left * (0.35f + 0.65f * beat), l = s * (0.75f + 0.75f * rnd(i, 2)) * g; if (l < 0.08f) continue; int c = 8; float c0 = cos(a), d0 = sin(a), side = rnd(i, 3) - 0.5f;
            for (int j = 0; j < c; j++) { float f = j / (c - 1f), bend = 0.55f * l * f * f * (0.8f + 0.4f * sin(t * 0.11f + i)); X[j] = c0 * (r * live * 0.97f - bend) - d0 * side * l * f; Z[j] = d0 * (r * live * 0.97f - bend) + c0 * side * l * f; Y[j] = l * (1.35f * f - 0.45f * f * f * f); W[j] = s * (0.17f * (1 - f) * (1 - f) + 0.045f + (j == c - 2 ? 0.045f : 0)) * (j == c - 1 ? 0.2f : 1) * smooth(g * 3); } rope(m, c, 6, 1);
        }
        for (int i = 0, n = r > 5.5f ? 6 : 5; i < n; i++) { float a = i * TAU / n + 0.5f + t * 0.006f, q = r * (0.60f + 0.10f * (i % 2)), g = smooth((t - 7 - 1.5f * i) / 5) * (1 - smooth((t - dur + 9 - i * 0.6f) / 5)), y = s * (0.72f + 0.28f * (i % 3) + 0.06f * sin(t * 0.12f + i * 2)); candle(m, cos(a) * q, y, sin(a) * q, 0.78f * s * g, t, i); if (g > 0.05f) { glob(m, cos(a) * q, y - 0.02f * s, sin(a) * q, 0, -1, 0, 0.12f * s * g, 0.4f, t, i, 7, 1); } }
        for (int i = 0, n = m.some(6, 3); i < n; i++) { float f = frac(t * 0.022f + rnd(i, 4)), c = (float) Math.floor(t * 0.022f + rnd(i, 4)), a = rnd(i, 5 + (int) c) * TAU, q = r * (0.25f + 0.55f * rnd(i, 6 + (int) c)) * live, g = s * 0.17f * (0.6f + 0.6f * rnd(i, 7)) * smooth(f * 1.4f) * left; if (f < 0.86f) { oil(); glob(m, cos(a) * q, 0.06f * s + g * 0.4f, sin(a) * q, 0, 1, 0, g, -0.5f, t, i, 8, 1); } else crown(m, cos(a) * q, 0.08f * s, sin(a) * q, 0, 1, 0, g * 2.0f, g * 1.6f, (f - 0.86f) / 0.14f, 5, i, 1); }
    }

    /** Oil Burst: everything is drawn together for a moment, then the oil blows up: pillars of tar leap out of a glowing splash, bend over and fall back; candle flames go on burning on what is left. */
    @Override public void burst(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), suck = clamp(e / 0.10f), h = clamp((e - 0.10f) / 0.90f), foot = -0.95f * p, melt = smooth((h - 0.55f) / 0.42f);
        if (h <= 0) { oil(); m.halo(0, 0, 0, 0.6f * p, 1.4f * p, alpha(HOT, 0.6f)); glob(m, 0, 0, 0, 0, 1, 0, p * (0.75f - 0.25f * suck), 0, t, 1, 14, 1); tar(); for (int i = 0; i < 8; i++) { float d = 1.8f * p * (1 - suck); glob(m, FlowSolids.way(i, 8, 0) * d, FlowSolids.way(i, 8, 1) * d, FlowSolids.way(i, 8, 2) * d, -FlowSolids.way(i, 8, 0), -FlowSolids.way(i, 8, 1), -FlowSolids.way(i, 8, 2), 0.14f * p, 1.0f, t, i, 7, 1); } return; }
        m.light(0, 0, 0, 1.9f * p, HOT, clamp(1 - h * 4)); pool(m, foot, 1.65f * p * ease(h * 4) * (1 - 0.9f * melt), 0.62f * p, t, 1 - melt); tar();
        crown(m, 0, foot, 0, 0, 1, 0, 1.9f * p, 0.8f * p, h * 1.9f, 7, 5, 1);
        for (int i = 0, n = m.some(8, 5); i < n; i++) {                                         // the pillars
            float a = i * TAU / n + 0.5f * rnd(i, 1), g = clamp((h - 0.04f * (i % 3)) * 4), up = ease(g) * (1 - 0.88f * smooth((h - 0.40f) / 0.45f)), l = p * (1.9f + 1.3f * rnd(i, 2)) * up, out = p * (0.55f + 0.5f * rnd(i, 3)); if (l < 0.1f * p) continue; int c = 9;
            for (int j = 0; j < c; j++) { float f = j / (c - 1f), q = 0.70f * p * (1 - 0.6f * melt) + out * f * (0.35f + 0.9f * f * f), b = a + 0.35f * f * sin(i * 2.0f); X[j] = cos(b) * q; Z[j] = sin(b) * q; Y[j] = foot + l * (1.45f * f - 0.55f * f * f * f); W[j] = p * (0.24f * (1 - f) * (1 - f) + 0.075f + 0.055f * smooth((f - 0.75f) * 5)) * (j == c - 1 ? 0.2f : 1) * smooth(up * 4); } rope(m, c, 7, 1);
        }
        oil(); glob(m, 0, foot + 0.35f * p, 0, 0, 1, 0, 0.55f * p * ease(h * 5) * (1 - smooth((h - 0.35f) / 0.4f)), 0.2f, t, 3, 14, 1);
        for (int i = 0, n = m.some(14, 6); i < n; i++) { float a = i * 2.4f, v = 0.5f + 0.7f * rnd(i, 4), d = 2.4f * p * v * ease(h), y = p * (3.0f * v * h - 5.0f * h * h); if (y < foot) continue; if (i % 3 == 0) oil(); else tar(); glob(m, cos(a) * d, y, sin(a) * d, cos(a), 1.5f * v - 5 * h, sin(a), p * (0.07f + 0.07f * rnd(i, 5)) * (1 - 0.4f * h), 0.9f, t, i, 6, 1); }
        for (int i = 0; i < 4; i++) { float a = i * TAU / 4 + 0.7f, q = p * (0.75f + 0.25f * (i % 2)); candle(m, cos(a) * q, foot + 0.12f * p, sin(a) * q, 0.75f * p * smooth((h - 0.22f - 0.05f * i) * 6) * (1 - smooth((h - 0.80f) / 0.17f)), t, i); }
    }
}
