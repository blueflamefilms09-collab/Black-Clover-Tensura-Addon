package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowWet.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Body Magic, the Titan: bare muscle that is wound up like a spring and lets go: fists on arms of twisted sinew, a heartbeat you can see, and hot steam wherever it works. */
final class BodyFlow implements FlowTrio {
    private static final int RAW = 0xFF5E1610, FLESH = 0xFFE8714C, DARK = 0xFF3E0E0C, TENDON = 0xFFFFE6C8, HOT = 0xFFFF9A3C, WHITE = 0xFFFFF4E2, STEAM = 0xFFF1EEEA, SHADOW = 0xFFB9B2AE;

    private static void strand(int k) { if (k % 4 == 3) dye(0xFF9A7A5E, TENDON, WHITE); else dye(k % 2 == 0 ? RAW : DARK, k % 2 == 0 ? FLESH : 0xFFC94E36, 0xFFFFC8A4); }

    /** An arm of twisted sinew from a to b: {@code k} strands round one axis, thick in the middle of the forearm, thin at the wrist. */
    private static void arm(MagicMesh m, float ax, float ay, float az, float bx, float by, float bz, float half, int strands, float twist, float left) {
        float dx = bx - ax, dy = by - ay, dz = bz - az, l = len(dx, dy, dz); if (l < 0.08f || left < 0.05f) return;
        axes(dx, dy, dz); float ux = F[3], uy = F[4], uz = F[5], vx = F[6], vy = F[7], vz = F[8]; int n = Math.max(5, m.some(9, 5)); strands = Math.max(3, m.some(strands, 3));
        for (int k = 0; k < strands; k++) {
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), swell = (0.55f + 0.75f * sin(PI * (0.12f + 0.72f * f)) * (1 - 0.35f * f)) * smooth(0.08f + f * 3.5f), a = twist + k * TAU / strands + f * 2.3f, q = half * 0.62f * swell, c = cos(a) * q, d = sin(a) * q; X[i] = ax + dx * f + ux * c + vx * d; Y[i] = ay + dy * f + uy * c + vy * d; Z[i] = az + dz * f + uz * c + vz * d; W[i] = half * swell * (k % 4 == 3 ? 0.36f : 0.56f) * left; }
            strand(k); rope(m, n, 6, 1);
        }
    }

    /** A clenched fist that strikes along d; built of blocks, with bright knuckles. {@code s} its half height. */
    private static void fist(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float s, float roll) {
        if (s < 0.03f) return; axes(dx, dy, dz); float c = cos(roll), d = sin(roll), fx = F[0], fy = F[1], fz = F[2], sx = F[3] * c + F[6] * d, sy = F[4] * c + F[7] * d, sz = F[5] * c + F[8] * d, ux = F[6] * c - F[3] * d, uy = F[7] * c - F[4] * d, uz = F[8] * c - F[5] * d;
        block(m, x, y, z, fx, fy, fz, ux, uy, uz, sx, sy, sz, 0, 0.05f, 0, 0.62f, 0.72f, 0.80f, s, RAW, FLESH);
        block(m, x, y, z, fx, fy, fz, ux, uy, uz, sx, sy, sz, -0.72f, 0, 0, 0.18f, 0.60f, 0.62f, s, 0xFF9A7A5E, TENDON);                 // the cuff of tendons at the wrist
        for (int k = 0; k < 4; k++) { float w = (k - 1.5f) * 0.41f, l = k == 1 ? 0.06f : k == 3 ? -0.10f : 0; block(m, x, y, z, fx, fy, fz, ux, uy, uz, sx, sy, sz, 0.72f + l, 0.34f, w, 0.27f, 0.36f, 0.185f, s, 0xFF7A2216, 0xFFFFA27A); block(m, x, y, z, fx, fy, fz, ux, uy, uz, sx, sy, sz, 0.66f + l, -0.38f, w, 0.23f, 0.33f, 0.175f, s, RAW, FLESH); block(m, x, y, z, fx, fy, fz, ux, uy, uz, sx, sy, sz, 0.62f + l, 0.66f, w, 0.16f, 0.13f, 0.13f, s, 0xFFB07A50, TENDON); }
        block(m, x, y, z, fx, fy, fz, ux, uy, uz, sx, sy, sz, 0.50f, -0.58f, 0.28f, 0.30f, 0.20f, 0.56f, s, 0xFF7A2216, 0xFFFFA27A);
    }
    private static void block(MagicMesh m, float x, float y, float z, float fx, float fy, float fz, float ux, float uy, float uz, float sx, float sy, float sz, float a, float b, float c, float ha, float hb, float hc, float s, int dark, int light) { a *= s; b *= s; c *= s; ha *= s; hb *= s; hc *= s; box(m, x + fx * a + ux * b + sx * c, y + fy * a + uy * b + sy * c, z + fz * a + uz * b + sz * c, fx * ha, fy * ha, fz * ha, ux * hb, uy * hb, uz * hb, sx * hc, sy * hc, sz * hc, dark, light, 1); }

    /** A puff of hot steam: a round heap, darker below. */
    private static void steam(MagicMesh m, float x, float y, float z, float r, int seed, float left) { if (left < 0.04f || r < 0.02f) return; m.sprite(CLOUD, false, x, y - 0.15f * r, z, r, seed * 1.3f, alpha(SHADOW, 0.55f * left)); m.sprite(CLOUD, false, x, y + 0.1f * r, z, r * 0.86f, seed * 2.1f, alpha(STEAM, 0.75f * left)); }

    /** A ring of sinew across x. */
    private static void band(MagicMesh m, float x, float r, float half, float turn, int k) { int n = Math.max(9, m.some(23, 9)); for (int i = 0; i < n; i++) { float a = turn + TAU * i / (n - 1f); X[i] = x + (k == 3 ? 0 : 0.10f) * r * sin(a * 3 + k); Y[i] = cos(a) * r; Z[i] = sin(a) * r; W[i] = half * (1 + 0.25f * sin(a * 3)); } strand(k); rope(m, n, 6, 1); }

    /** Bullet Fist, by Body Compression: rings of muscle close to a barrel round the hand, then the arm lets go: a great fist on twisted sinew, steam behind it; it stops dead on the target, the blow runs out in rings, and the arm springs back in steam. */
    @Override public void cast(MagicMesh m, float t, float dur, float L, float p, int kind) {
        float arrive = 0.42f * dur, wind = clamp(t / (0.16f * dur)), go = clamp((t - 0.12f * dur) / (0.30f * dur)), h = clamp((t - arrive) / (dur - arrive)), back = smooth((h - 0.42f) / 0.5f), x = L * go * go * (1.6f - 0.6f * go) - 0.45f * p * wind * (1 - go) * 0.4f, size = 0.40f * p * (0.4f + 0.6f * wind) * (1 - back);
        if (h <= 0) for (int k = 0; k < 3; k++) { float g = clamp(wind * 1.6f - 0.25f * k), gone = 1 - smooth((go - 0.35f) * 3); if (g > 0 && gone > 0.05f) band(m, (0.25f + 0.42f * k) * p, p * (1.05f - 0.50f * ease(g)) * (1 + 0.5f * (1 - gone)), 0.085f * p * gone * g, t * 0.3f * (k % 2 == 0 ? 1 : -1), k); }          // the barrel
        float at = h <= 0 ? x : L - 0.42f * p - 0.9f * p * back + 0.10f * p * sin(clamp(h * 9) * PI), reach = Math.min(Math.max(0, at), (h <= 0 ? 3.4f : 3.4f * (1 - ease(h * 1.7f))) * p) + 0.35f * p; reach *= 1 - back;
        if (go > 0 || h > 0) { arm(m, at - reach, 0, 0, at - 0.5f * size, 0, 0, 0.30f * p * (0.5f + 0.5f * wind) * (1 - back), 6, t * 0.45f * (1 - h), 1); }
        fist(m, at, 0, 0, 1, 0, 0, size, 0.35f * (h <= 0 ? t * 0.9f * (1 - go) : 0));
        if (h <= 0 && go > 0) m.halo(at + 0.3f * p, 0, 0, 0.4f * p, 0.95f * p, alpha(HOT, 0.65f * go));
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float f = (i + 0.5f) / n, age = (t - 0.12f * dur - 0.30f * dur * (float) Math.sqrt(f)) / (0.46f * dur); if (age <= 0 || age >= 1) continue; steam(m, L * f - 0.3f * p, 0.7f * p * age * age + 0.12f * p * sin(i * 2.0f), 0.3f * p * (rnd(i, 1) - 0.5f) * (1 + 2 * age), p * (0.16f + 0.40f * ease(age)), i, (1 - age) * smooth(age * 6)); }
        if (h > 0) {
            m.light(L, 0, 0, 1.2f * p, HOT, clamp(1 - h * 5)); for (int k = 0; k < 2; k++) { float g = h * 1.9f - 0.12f * k; if (g > 0 && g < 0.9f) band(m, L - 0.15f * p + 0.25f * p * k, p * (0.5f + (1.5f - 0.4f * k) * ease(g)), 0.11f * p * (1 - g), g, 3); }
            for (int i = 0, n = m.some(9, 5); i < n; i++) { float a = i * TAU / n, g = ease(h * 1.7f), q = p * (0.35f + 1.35f * g * (0.8f + 0.4f * rnd(i, 2))); steam(m, L - 0.25f * p - 0.35f * p * g, cos(a) * q + 0.5f * p * h * h, sin(a) * q, p * (0.18f + 0.36f * g), i + 5, 1 - smooth((h - 0.2f) / 0.6f)); }
            sparks(m, L, 0, 0, 1.6f * p, h * 1.5f, 14, 3, WHITE, HOT);
            if (back > 0) for (int i = 0, n = m.some(6, 3); i < n; i++) steam(m, at - reach * i / n, 0.9f * p * back * back, 0.3f * p * (rnd(i, 7) - 0.5f), p * (0.25f + 0.35f * back), i + 20, sin(PI * back));
        }
    }

    /** One beat of a heart: hard, then soft, every 24 ticks. */
    private static float beat(float t) { float a = t % 24; return Math.max(0, 1 - a / 6) * smooth(a * 1.2f) + 0.55f * Math.max(0, 1 - Math.abs(a - 9) / 4); }

    /** The Titan's ground: a cable of muscle round the rim that beats like a heart, sinews that run inward with light in them, stones that jump at every beat, and steam that hisses out of the rim. */
    @Override public void zone(MagicMesh m, float t, float dur, float r) {
        float over = clamp((t - dur + 9) / 9), left = 1 - smooth(over), in = ease(t / 10), s = 0.42f + 0.15f * r, b = beat(t), live = in * left; if (live <= 0.03f) return; int cut = 4, n = Math.max(8, m.some(15, 8));
        for (int k = 0; k < 3; k++) for (int q = 0; q < cut; q++) {                              // the cable, three strands twisted
            float to = clamp(in * 1.02f); for (int i = 0; i < n; i++) { float f = (q + 1.04f * i / (n - 1f)) / cut * to, a = TAU * f + k * 0.02f, w = f * TAU * Math.max(5, Math.round(r * 2.4f)) + k * TAU / 3, d = 0.19f * s * (1 + 0.25f * b); X[i] = cos(a) * (r * 0.98f + cos(w) * d); Z[i] = sin(a) * (r * 0.98f + cos(w) * d); Y[i] = (0.17f * s + sin(w) * d) * left - 0.25f * s * over; W[i] = s * (0.175f + 0.055f * b) * (k == 2 ? 0.75f : 1) * live; } strand(k == 2 ? 3 : k); rope(m, n, 6, 1);
        }
        for (int i = 0, c = m.some(11, 6); i < c; i++) {                                         // the sinews
            float a = i * TAU / c + 0.2f, g = ease((t - 2 - 4 * rnd(i, 1)) / 9) * left, l = r * (0.55f + 0.18f * rnd(i, 2)); if (g < 0.06f) continue; int q = 9;
            for (int j = 0; j < q; j++) { float f = j / (q - 1f) * g, w = a + 0.34f * sin(f * 4 + i) * f; X[j] = cos(w) * (r * 0.97f - l * f); Z[j] = sin(w) * (r * 0.97f - l * f); Y[j] = s * (0.10f * (1 - f) + 0.05f); W[j] = s * (j == q - 1 || j == 0 ? 0.2f : 1) * (0.125f * (1 - 0.75f * f) * (1 + 0.5f * b * clamp(1 - 3 * Math.abs(f - frac(t / 24) * 1.4f))) + 0.012f); } strand(i % 2); rope(m, q, 6, 1);
            for (int j = 0; j < q; j++) m.point(X[j], Y[j] + W[j] * 1.1f, Z[j], W[j] * 0.55f, alpha(HOT, (0.25f + 0.75f * b) * live)); m.ribbon(RIBBON, true, 0, 0.5f);
        }
        for (int i = 0, c = m.some(24, 10); i < c; i++) { float a = i * 2.39996f, q = r * (0.30f + 0.62f * (float) Math.sqrt((i + 0.5f) / c)), hop = beat(t - 7 * q / r + 24) * (0.5f + 0.5f * rnd(i, 5)); rock(m, cos(a) * q, s * (0.05f + 0.70f * hop), sin(a) * q, 0.145f * s * (0.7f + 0.6f * rnd(i, 6)) * live, i * 1.7f + 1.5f * hop, 0xFF4A3A30, 0xFFB89C80); }
        for (int k = 0; k < 2; k++) { m.ring(0, r * 0.90f, alpha(HOT, 0.10f * live)); m.ring((0.25f + 0.10f * b) * s, r * 0.965f, alpha(HOT, (0.35f + 0.60f * b) * live)); m.ring((1.15f + 0.75f * b) * s, r * (1.0f + 0.05f * k), alpha(HOT, 0)); m.turned(k == 0 ? SOFT : FLAME, true, 0, 0.02f, 0, 0, 1, 0, m.some(30, 14), k * 9, 0, 0.5f, 0.5f, 0, EVEN); }      // its heat stands over the rim and leaps up at every beat
        for (int i = 0, c = m.some(6, 4); i < c; i++) { float a = i * TAU / c + 0.5f; for (int k = 0; k < 4; k++) { float f = frac(t * 0.045f + k / 4f + rnd(i, 7)); steam(m, cos(a) * r * (0.99f + 0.10f * f), s * (0.45f + 2.9f * f), sin(a) * r * (0.99f + 0.10f * f), s * (0.50f + 1.0f * f), i * 4 + k, live * (1 - f) * smooth(f * 7) * 0.95f); } }
    }

    /** Titan Form: bands of muscle wrap the body from the ground up and swell with two heartbeats; then the strength breaks out: fists to every side in one blow, steam roars up, and the arms go back into it. */
    @Override public void burst(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), wrap = clamp(e / 0.22f), h = clamp((e - 0.22f) / 0.78f), foot = -0.95f * p, out = ease(h * 6), back = smooth((h - 0.45f) / 0.42f), pulse = 1 + 0.12f * Math.abs(sin(wrap * TAU)), body = (1 - smooth(h * 4));
        if (body > 0.05f) for (int k = 0; k < 6; k++) { int n = Math.max(9, m.some(17, 9)); for (int i = 0; i < n; i++) { float f = i / (n - 1f) * clamp(wrap * 1.5f - 0.07f * k + 0.02f), a = k * TAU / 6 + f * 4.4f, q = p * (0.62f + 0.16f * sin(PI * f) + 0.7f * (1 - body)) * pulse; X[i] = cos(a) * q; Z[i] = sin(a) * q; Y[i] = foot + 2.05f * p * f; W[i] = p * (0.125f - 0.05f * f) * pulse * body * smooth((n - 1 - i) / 2.5f + 0.02f) * smooth(i / 1.5f + 0.1f) + 0.003f; } strand(k); rope(m, n, 6, 1); }
        m.light(0, 0, 0, 1.8f * p, HOT, h > 0 ? clamp(1 - h * 4.5f) : 0.4f * wrap); if (h <= 0) return;
        for (int i = 0, n = m.some(6, 5); i < n; i++) {                                         // the barrage
            float a = i * TAU / n + 0.35f, hi = i % 3 == 1 ? 0.75f : i % 3 == 2 ? 0.02f : 0.30f, c = cos(a) * cos(hi), d = sin(a) * cos(hi), y = sin(hi), l = p * (1.75f + 0.35f * rnd(i, 1)) * ease((h - 0.03f * (i % 3)) * 6) * (1 + 0.10f * sin(clamp(h * 7) * PI)) * (1 - back), s = 0.40f * p * out * (1 - back); if (s < 0.04f * p) continue;
            arm(m, c * 0.2f * p, y * 0.2f * p, d * 0.2f * p, c * (l - 0.2f * p), y * (l - 0.2f * p), d * (l - 0.2f * p), 0.27f * p * (1 - back), 4, i + 0.6f * h, 1); fist(m, c * l, y * l, d * l, c, y, d, s, 0.4f * i);
        }
        for (int i = 0, n = m.some(16, 8); i < n; i++) { float a = i * TAU / n + 0.2f * rnd(i, 6), c = cos(a), d = sin(a), q = p * (1.5f + 0.35f * rnd(i, 7)), g = ease((h - 0.02f) * 8) * (1 - smooth((h - 0.55f) / 0.35f)), l = p * (0.38f + 0.35f * rnd(i, 8)) * g; if (g > 0.05f) point3(m, c * q, foot - 0.05f * p, d * q, c * l * 0.7f, l, d * l * 0.7f, 0.20f * p, 0.24f * p, 0.45f, 0.45f, 5, a, 0xFF4A3A30, 0xFFB89C80, 1); }      // the ground breaks up round it
        for (int i = 0, n = m.some(12, 6); i < n; i++) { float a = i * 2.4f, g = ease(h * 1.3f), q = p * (0.3f + 1.6f * g * (0.6f + 0.5f * rnd(i, 3))), y = foot + p * (0.25f + (0.4f + 2.6f * rnd(i, 4)) * g + 0.8f * h * h); steam(m, cos(a) * q, y, sin(a) * q, p * (0.25f + 0.55f * g), i, (1 - smooth((h - 0.40f) / 0.58f)) * smooth(h * 8)); }
        for (int i = 0, n = m.some(10, 4); i < n; i++) { float a = i * 2.4f, v = 0.6f + 0.6f * rnd(i, 5), y = p * (2.2f * v * h - 4.4f * h * h) + foot * 0.7f; if (y < foot) continue; rock(m, cos(a) * 2.2f * p * v * ease(h), y, sin(a) * 2.2f * p * v * ease(h), 0.13f * p, i * 1.7f + 5 * h, 0xFF4A3A30, 0xFFB89C80); }
    }
}
