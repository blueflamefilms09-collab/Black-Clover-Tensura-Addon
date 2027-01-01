package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Spike Magic: grey steel-hard stone in long points. Every spike bursts out of the one before it; a garden of them stabs up through the ground; a crown of them breaks out. */
final class SpikeFlow implements FlowTrio {
    private static final int DARK = 0xFF14171D, STEEL = 0xFFA3AFC2, WHITE = 0xFFFFFFFF, DUST = 0xFF9A948A, COLD = 0xFFBFD8FF;

    /** One spike: a flat-sided point with a bright edge towards the light. 10 to 12 faces. */
    private static void spike(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float half, float turn, float left) {
        float l = len(dx, dy, dz); if (l < 0.04f || left < 0.04f) return;
        point3(m, x, y, z, dx, dy, dz, half, half * 0.86f, 0.24f, 1, 5, turn, DARK, STEEL, left);
        axes(dx, dy, dz); float best = -9; int at = 0; for (int k = 0; k < 5; k++) { float a = turn + TAU * k / 5, w = (F[3] * cos(a) + F[6] * sin(a)) * (m.eye(0) - x) + (F[4] * cos(a) + F[7] * sin(a)) * (m.eye(1) - y) + (F[5] * cos(a) + F[8] * sin(a)) * (m.eye(2) - z); if (w > best) { best = w; at = k; } }
        float a = turn + TAU * at / 5, c = cos(a) * half * 1.04f, s = sin(a) * half * 1.04f, u = F[3] * c + F[6] * s, v = F[4] * c + F[7] * s, w = F[5] * c + F[8] * s;
        m.point(x + u * 0.86f, y + v * 0.86f, z + w * 0.86f, half * 0.05f, alpha(COLD, 0.2f * left)); m.point(x + dx * 0.24f + u, y + dy * 0.24f + v, z + dz * 0.24f + w, half * 0.10f, alpha(WHITE, 0.8f * left)); m.point(x + dx, y + dy, z + dz, half * 0.03f, alpha(WHITE, left)); m.ribbon(RIBBON, false, 0, 0.5f);
    }

    private static void rubble(MagicMesh m, float x, float y, float z, float s, int seed, int n, float left) { for (int k = 0; k < n; k++) { float a = k * TAU / n + seed; rock(m, x + cos(a) * s, y + 0.10f * s, z + sin(a) * s, s * (0.26f + 0.16f * rnd(k, seed)) * left, a * 2 + k, 0xFF2B2926, DUST); } }

    /** Spike Lance: spikes that burst out of spikes, each a stride further on, until the last and longest runs the target through. */
    @Override public void cast(MagicMesh m, float t, float dur, float L, float p, int kind) {
        float arrive = 0.40f * dur, over = clamp((t - 0.70f * dur) / (0.30f * dur)), left = 1 - smooth(over); if (left <= 0) return;
        int n = Math.max(2, Math.min(m.some(13, 6), Math.round(L / (0.95f * p)))); float step = L / n;
        for (int i = 0; i < n; i++) {
            float t0 = t - arrive * i / n, g = ease(t0 / (0.16f * dur)); if (t0 <= 0) continue; boolean last = i == n - 1;
            float x = step * i, a = i * 2.4f, off = 0.10f * p, l = (last ? step + 1.0f * p : step * 1.75f) * g, half = p * (last ? 0.27f : 0.19f + 0.04f * rnd(i, 1)), y = cos(a) * off, z = sin(a) * off, drop = 1.4f * p * over * over;
            spike(m, x - 0.25f * p, y - drop, z, l, -y * 1.2f, -z * 1.2f, half, a, left);
            for (int k = 0, sides = m.some(4, 2); k < sides; k++) { float b = a + k * TAU / sides, c = cos(b), d = sin(b), o = ease((t0 - 0.05f * dur - k * 0.3f) / (0.13f * dur)), q = p * (0.75f + 0.45f * rnd(i * 7 + k, 2)) * o; spike(m, x + 0.25f * step, c * 0.10f * p - drop, d * 0.10f * p, q * 0.85f, c * q, d * q, 0.105f * p, b, left); }
            if (g < 1) sparks(m, x, 0, 0, 0.7f * p, g, 7, i, WHITE, COLD);
        }
        float h = t - arrive; if (h > 0) { float e = clamp(h / (0.4f * dur)); ripple(m, L, 0, 0, 1, 0, 0, 1.4f * p, e * 1.2f, COLD); sparks(m, L, 0, 0, 1.4f * p, e, 16, 5, WHITE, COLD); m.light(L, 0, 0, 0.7f * p, COLD, clamp(1 - e * 2.5f)); }
        if (over > 0) for (int i = 0, c = m.some(12, 5); i < c; i++) { float x = L * (i + 0.5f) / c, b = i * 2.4f, q = p * 0.5f * over; m.sprite(SMOKE, false, x, cos(b) * q - 0.5f * p * over, sin(b) * q, 0.55f * p * (0.5f + over), i, alpha(DUST, 0.5f * sin(PI * over))); }
    }

    /** Spike Garden: a wall of spikes leans in along the rim, and inside it the ground stabs upward, now here, now there. */
    @Override public void zone(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 8) / 8), s = 0.42f + 0.15f * r; if (left <= 0) return; int rim = m.some(18, 9);
        m.sign(SOFT, false, 0, 0.03f, 0, 0, 1, 0, r * 1.3f, 0, alpha(0xFF15161A, 0.55f * left * smooth(t / 8)));
        for (int i = 0; i < rim; i++) {
            float a = (i + 0.3f * (rnd(i, 9) - 0.5f)) * TAU / rim, t0 = t - 0.4f * i, g = ease(t0 / 3.5f) * left; if (t0 <= 0) continue;
            float c = cos(a), d = sin(a), hi = s * (i % 2 == 0 ? 2.1f : 1.35f) * (0.85f + 0.4f * rnd(i, 3)) * g; spike(m, c * r, -0.1f, d * r, -c * 0.42f * hi, hi, -d * 0.42f * hi, s * (i % 2 == 0 ? 0.27f : 0.20f), a, 1); if (i % 2 == 0) spike(m, c * r * 1.06f, -0.1f, d * r * 1.06f, c * 0.5f * hi, hi * 0.55f, d * 0.5f * hi, s * 0.17f, a + 1, 1);
            rubble(m, c * r * 0.94f, 0, d * r * 0.94f, 0.30f * s, i, 2, g);
        }
        if (r < 2) return;                                                                      // round one body or a pair of feet: only the wall
        for (int i = 0, n = m.some(15, 6); i < n; i++) {
            float life = 24 + 8 * rnd(i, 1), at = t - 5 - 1.6f * i; if (at < 0) continue; int turn = (int) (at / life) * 31 + i; float f = at % life, a = turn * 2.39996f, q = r * 0.80f * (float) Math.sqrt(rnd(turn, 2)), x = cos(a) * q, z = sin(a) * q, up = f < 3 ? 0.10f * f / 3 : 0.10f + 0.90f * ease((f - 3) / 2.2f), down = 1 - smooth((f - life + 6) / 6), hi = s * (2.0f + 0.9f * rnd(turn, 5)) * up * down * left, lx = 0.35f * (rnd(turn, 3) - 0.5f), lz = 0.35f * (rnd(turn, 4) - 0.5f);
            spike(m, x, -0.1f, z, lx * hi, hi, lz * hi, 0.26f * s, a, 1);
            for (int k = 0; k < 3; k++) { float b = a + k * TAU / 3, l = hi * (0.42f + 0.18f * rnd(turn + k, 6)); spike(m, x + cos(b) * 0.12f * s, -0.1f, z + sin(b) * 0.12f * s, cos(b) * 0.62f * l, l, sin(b) * 0.62f * l, 0.14f * s, b, 1); }
            rubble(m, x, 0, z, 0.36f * s, turn, 4, down * left * Math.min(1, f));
            if (f > 3 && f < 12) { float e = (f - 3) / 9; sparks(m, x, 0.2f, z, 1.0f * s, e, 8, turn, WHITE, DUST); ripple(m, x, 0.08f, z, 0, 1, 0, 1.0f * s, e, DUST); }
        }
    }

    /** Spike Armor: three bands of dark stone close round the body, and out of them spikes burst one after the other; at the end they crumble. */
    @Override public void armour(MagicMesh m, float t, float dur, float p) {
        float over = clamp((t - dur + 9) / 9), left = 1 - smooth((over - 0.35f) / 0.65f), s = Math.min(1.12f, 0.8f + 0.22f * p);
        for (int row = 0; row < 3; row++) {
            float g = ease((t - 1 - 2.5f * row) / 5), far = (0.43f + 0.02f * (row == 1 ? 1 : 0)) * s, y = (-0.27f + 0.29f * row) * s - 0.9f * over * over; if (g < 0.05f) continue;
            hoop(m, 0, y, 0, 0, 1, 0, far * (1.6f - 0.6f * g), 0.045f * s, 0.135f * s, 0.2f * row, 16, DARK, STEEL, left * smooth(g * 3));
            for (int i = 0, n = m.some(8, 6); i < n; i++) {
                float o = ease((t - 5 - 2.5f * row - 0.45f * ((i * 3) % n)) / 3), a = (i + 0.5f * (row % 2)) * TAU / n, c = cos(a), d = sin(a), up = row == 0 ? -0.10f : row == 1 ? 0.12f : 0.75f, l = s * (row == 2 ? 0.42f : 0.36f) * (0.85f + 0.3f * rnd(i, row)) * o * (1 - 0.5f * over); if (o <= 0) continue;
                spike(m, c * far * 0.96f, y, d * far * 0.96f, c * l, up * l, d * l, 0.075f * s, a, left);
            }
        }
        if (over > 0) rubble(m, 0, -0.95f, 0, 0.55f * (0.6f + 0.4f * over), 2, m.some(9, 5), smooth(over * 3) * (1 - smooth((over - 0.7f) / 0.3f)));
        if (t < 14) sparks(m, 0, 0, 0, 0.9f, t / 14, 12, 8, WHITE, COLD);
    }

    /** Impaling crown: the ground swells, then spikes break out of it all round and lean outward, a second ring steeper behind them; at the end they crumble. */
    @Override public void burst(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), foot = -0.95f * p, over = clamp((e - 0.72f) / 0.28f), left = 1 - smooth(over * 1.1f), hit = clamp((e - 0.10f) / 0.9f);
        for (int ring = 0; ring < 3; ring++) for (int i = 0, n = m.some(ring == 0 ? 11 : ring == 1 ? 8 : 5, ring == 0 ? 6 : 4); i < n; i++) {
            float a = (i + 0.37f * ring) * TAU / n + 0.25f * (rnd(i, ring) - 0.5f), t0 = e - 0.10f - 0.035f * ring - 0.02f * rnd(i, 8), g = t0 <= 0 ? 0.05f * smooth(e * 10) : 0.05f + 0.95f * ease(t0 / 0.11f), c = cos(a), d = sin(a), hi = p * (ring == 0 ? 1.55f : ring == 1 ? 2.3f : 1.1f) * (0.8f + 0.4f * rnd(i, 4 + ring)) * g * (1 - 0.7f * over), lean = ring == 0 ? 1.15f : ring == 1 ? 0.62f : 2.4f, q = p * (ring == 2 ? 0.75f : 0.42f);
            spike(m, c * q, foot - 0.1f * p, d * q, c * lean * hi * 0.7f, hi * 0.85f, d * lean * hi * 0.7f, p * (ring == 1 ? 0.24f : ring == 0 ? 0.20f : 0.13f), a, left);
        }
        rubble(m, 0, foot, 0, 0.95f * p, 1, m.some(13, 6), smooth(e * 8) * left);
        if (hit > 0 && hit < 1) {
            ripple(m, 0, foot + 0.08f, 0, 0, 1, 0, 2.6f * p, hit * 1.5f, WHITE); sparks(m, 0, foot + 0.3f * p, 0, 2.2f * p, hit * 1.2f, 22, 3, WHITE, COLD); m.light(0, foot + 0.4f * p, 0, 1.3f * p, COLD, clamp(1 - hit * 5));
            for (int i = 0, n = m.some(12, 6); i < n; i++) { float a = i * TAU / n + 0.5f, v = 0.7f + 0.6f * rnd(i, 6), d = p * (0.5f + 2.1f * v * ease(hit)), y = foot + p * (3.0f * v * hit - 3.6f * hit * hit); if (y > foot) rock(m, cos(a) * d, y, sin(a) * d, p * 0.13f * v, a + t * 0.4f, 0xFF2B2926, DUST); }
            for (int i = 0, n = m.some(9, 5); i < n; i++) { float a = i * TAU / n; m.sprite(SMOKE, false, cos(a) * p * (0.6f + 1.4f * ease(hit)), foot + 0.25f * p, sin(a) * p * (0.6f + 1.4f * ease(hit)), p * (0.4f + 0.5f * hit), i, alpha(DUST, 0.5f * (1 - hit))); }
        }
    }
}
