package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.SolidSpells;
import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Mercury Magic after Nozel: liquid silver that mirrors sky and ground, runs together, hardens into spears and flows apart again. No light of its own. */
final class MercuryFlow implements FlowTrio {
    private static final int GLINT = 0xFFFFFFFF, COOL = 0xFFB8C8E4;

    /** A spear of silver from its tail along a direction; {@code soft} 1 = still liquid, 0 = hard and straight. */
    private static void spear(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float half, float soft, float t, float left) {
        axes(dx, dy, dz); float ax = F[3], ay = F[4], az = F[5], bx = F[6], by = F[7], bz = F[8]; int n = 9;
        for (int i = 0; i < n; i++) { float f = i / (float) (n - 1), w = soft * half * 0.8f * sin(f * 8 - t * 0.6f), v = soft * half * 0.8f * cos(f * 6 - t * 0.5f), r = f < 0.62f ? mix(0.10f, 0.72f, smooth(f / 0.5f)) + (f > 0.5f ? 0.28f : 0) : 1 - (f - 0.62f) / 0.38f; X[i] = x + dx * f + ax * w + bx * v; Y[i] = y + dy * f + ay * w + by * v; Z[i] = z + dz * f + az * w + bz * v; W[i] = Math.max(0.002f, half * (r + soft * 0.35f * sin(f * 11 + t * 0.8f) * sin(PI * f))); }
        metal(m, n, 9, left);
    }

    /** It gathers in the hand, is drawn into a spear and flies; a thread of silver stays behind and breaks up into drops. */
    @Override public void cast(MagicMesh m, float t, float dur, float L, float p, int kind) {
        float form = Math.min(3, 0.2f * dur), arrive = 0.66f * dur, go = clamp((t - form) / (arrive - form)), h = t - arrive, l = Math.min(2.3f * p, 0.7f * L + 0.4f), head = Math.max(0.3f * p, L * go);
        if (t < form) { float k = smooth(t / form); for (int i = 0; i < 6; i++) { float q = 0.8f * p * (1 - k); drop(m, way(i, 6, 0) * q, way(i, 6, 1) * q, way(i, 6, 2) * q, -way(i, 6, 0) * 0.2f, -way(i, 6, 1) * 0.2f, -way(i, 6, 2) * 0.2f, 0.09f * p, 1); } drop(m, 0, 0, 0, 0.1f, 0, 0, 0.20f * p * k + 0.02f, 1); return; }
        if (h < 0) {
            float pull = smooth((t - form) / 3), len = l * (0.25f + 0.75f * pull); if (kind != SolidSpells.MERCURY_BLADE) spear(m, head - len, 0, 0, len, 0, 0, 0.23f * p, 1 - pull, t, 1);
            m.sprite(SPARK, true, head, 0, 0, 0.16f * p, t * 0.3f, GLINT);
        }
        int n = m.some(11, 4);
        for (int i = 0; i < n; i++) { float f = (i + 0.4f) / n * 0.9f, born = form + (arrive - form) * f + 1, a = (t - born) / 9; if (a <= 0 || a >= 1) continue; float w = i * 2.4f, q = 0.35f * p * a; drop(m, L * f + 0.5f * a, cos(w) * q + 0.35f * p * a - 1.7f * a * a, sin(w) * q, 0.10f, 0.08f - 0.35f * a, 0.03f, p * (0.05f + 0.05f * rnd(i, 3)) * (1 - 0.5f * a), 1); }
        if (h < 3 && head > l * 1.1f) { float a = h < 0 ? 0 : h / 3, from = Math.max(0, head - l - 2.4f * p), to = head - l * 0.95f; for (int i = 0; i < 12; i++) { float f = i / 11f; X[i] = mix(from, to, f); Y[i] = 0.07f * p * sin(f * 9 + t * 0.7f); Z[i] = 0.07f * p * cos(f * 7 + t * 0.6f); W[i] = p * 0.038f * f * (1 + 0.8f * sin(f * 26 - t)) * (1 - a) + 0.003f; } metal(m, 12, 5, 1); }
        if (h >= 0) { float e = clamp(h / (dur - arrive)); splash(m, L, 0, 0, -1, 0, 0, 1.05f * p, e, 16); m.light(L, 0, 0, 0.6f * p * (1 - e), COOL, 0.8f * (1 - e)); }
    }

    /** Drops thrown back along a direction. */
    private static void splash(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float r, float e, int many) {
        axes(nx, ny, nz); float ax = F[3], ay = F[4], az = F[5], bx = F[6], by = F[7], bz = F[8];
        for (int i = 0, n = m.some(many, 4); i < n; i++) { float a = i * 2.4f, u = 0.5f + 0.7f * rnd(i, 21), o = 0.5f + 0.8f * rnd(i, 22), c = cos(a) * o, s = sin(a) * o, vx = nx * u + ax * c + bx * s, vy = ny * u + ay * c + by * s, vz = nz * u + az * c + bz * s; drop(m, x + vx * r * e, y + vy * r * e + 0.9f * r * e - 2.2f * r * e * e, z + vz * r * e, vx * 0.2f, vy * 0.2f + 0.2f - 0.7f * e, vz * 0.2f, r * (0.08f + 0.08f * rnd(i, 23)) * (1 - e), 1); }
    }

    /** A pool of silver spreads; spears rise out of it, harden, and hang in a ring with their points to the middle. */
    @Override public void zone(MagicMesh m, float t, float dur, float r) {
        float come = ease(t / 12), sink = smooth((t - dur + 10) / 10), R = r * come * (1 - 0.55f * sink), thick = 0.10f * (1 - sink); if (sink >= 1 || R < 0.05f) return;
        int rows = m.some(9, 5), cols = m.some(60, 24);
        for (int i = 0; i <= rows; i++) for (int k = 0; k <= cols; k++) {
            float f = i / (float) rows, a = TAU * k / cols, edge = 1 + 0.055f * sin(a * 5 + t * 0.06f) + 0.04f * sin(a * 9 - t * 0.09f), q = R * f * edge, w = f * r * 4.2f - t * 0.34f, rim = f > 0.86f ? (1 - f) / 0.14f : 1, y = 0.025f + thick * (float) Math.sqrt(Math.max(0, rim)) + 0.030f * sin(w) * rim, s = 0.38f * cos(w) + 0.22f * sin(a * 3 + f * 9 - t * 0.12f) - (f > 0.86f ? 0.9f : 0), x = cos(a) * q, z = sin(a) * q;
            m.node(x, Math.max(0.025f, y), z, 0.4f, 0.4f, silver(m, x, y, z, -cos(a) * s, 1, -sin(a) * s, 1));
        }
        m.net(MOON, false, cols + 1);
        int n = 8; float size = 0.75f + 0.26f * r;
        for (int c = 0; c < n; c++) {
            float a = TAU * c / n + t * 0.012f, u = (t - 7 - c * 0.8f) / 9, rise = clamp(u) - sink; if (rise <= 0.03f) continue;
            float hard = smooth((u - 0.8f) * 1.6f) * (1 - sink), q = r * 0.86f, y = mix(0, 0.85f + 0.10f * sin(t * 0.1f + c), hard) * size, lean = 0.62f * hard, up = size * 1.75f * smooth(rise), ix = -cos(a), iz = -sin(a);
            spear(m, cos(a) * q - ix * 0.35f * lean * size, y, sin(a) * q - iz * 0.35f * lean * size, ix * up * lean, up * (1 - 0.95f * hard * 0.9f) + 0.02f, iz * up * lean, 0.105f * size * (1 + 0.8f * (1 - hard)), 1 - hard, t + c * 3, 1);
            if (hard > 0.3f) { float d = frac(t * 0.045f + c * 0.31f); drop(m, cos(a) * q, Math.max(0.06f, y * (1 - d * d)), sin(a) * q, 0, -0.25f * d, 0, 0.055f * size, 1); float g = frac(t * 0.02f + c * 0.13f); if (g < 0.2f) m.sprite(SPARK, true, cos(a) * q + ix * up * lean * g * 5, y + up * 0.14f * g * 5, sin(a) * q + iz * up * lean * g * 5, 0.20f * size * sin(PI * g * 5), 0.4f, GLINT); }
        }
    }

    /** A drop that strikes and throws up a crown of silver; the crown breaks into drops. */
    @Override public void burst(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), up = sin(PI * clamp(e * 1.15f + 0.05f)), open = 0.35f + 1.05f * ease(e * 1.3f), left = 1 - smooth((e - 0.75f) / 0.25f); int teeth = 8, cols = m.some(teeth * 9, teeth * 3), rows = 7;
        if (up > 0.04f && left > 0.02f) for (int side = 0; side < 2; side++) {
            for (int i = 0; i <= rows; i++) for (int k = 0; k <= cols; k++) {
                float f = i / (float) rows, a = TAU * k / cols, tooth = 0.5f + 0.5f * cos(a * teeth), hi = p * up * (0.70f + 0.55f * smooth(tooth) * (0.8f + 0.2f * sin(a * 3 + 1))), q = p * open * (0.62f + 0.42f * f * f + 0.10f * f * f * f * smooth(tooth)) - side * 0.05f * p * (1 - f), y = -0.35f * p + hi * f, x = cos(a) * q, z = sin(a) * q, bend = 0.9f * f + 0.55f * sin(a * teeth) * f, g = side == 0 ? 1 : -1;
                m.node(x, y, z, 0.4f, 0.4f, silver(m, x, y, z, (cos(a) - sin(a) * bend * 0.6f) * g, -0.75f * f * g + 0.25f, (sin(a) + cos(a) * bend * 0.6f) * g, left));
            }
            m.net(MOON, false, cols + 1);
        }
        for (int i = 0, n = m.some(teeth * 3, 8); i < n; i++) { float k = clamp((e - 0.12f - 0.10f * rnd(i, 1)) / 0.8f); if (k <= 0 || k >= 1) continue; float a = TAU * i / teeth + (i >= teeth ? 0.6f * rnd(i, 5) : 0), o = p * (0.9f + (i < teeth ? 1.25f : 0.2f + rnd(i, 6)) * k), v = p * (i < teeth ? 1.0f : 1.2f + 0.8f * rnd(i, 4)); drop(m, cos(a) * o, 0.2f * p + v * 2.1f * k - 3.0f * p * k * k, sin(a) * o, cos(a) * 0.15f, 0.35f - 1.1f * k, sin(a) * 0.15f, p * (0.035f + 0.055f * rnd(i, 2)) * (1 - 0.4f * k), 1); }
        float c = clamp((e - 0.1f) / 0.6f); if (c > 0 && c < 1) { float hi = p * 1.5f * sin(PI * c); for (int i = 0; i < 9; i++) { float f = i / 8f; X[i] = 0.05f * p * sin(f * 4 + t * 0.3f); Z[i] = 0; Y[i] = -0.35f * p + hi * f; W[i] = Math.max(0.002f, p * (i == 8 ? 0 : i == 7 ? 0.13f : i == 6 ? 0.15f : 0.30f * (1 - f) * (1 - f) + 0.045f)); } metal(m, 9, 9, 1); }
        ripple(m, 0, -0.33f * p, 0, 0, 1, 0, 2.7f * p, e, COOL); m.light(0, 0, 0, 0.8f * p * (1 - e) * (1 - e), COOL, 0.8f * (1 - e));
    }
}
