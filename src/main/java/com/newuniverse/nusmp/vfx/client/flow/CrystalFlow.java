package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Crystal Magic: see-through six-sided crystals that grow, catch the light and break. */
final class CrystalFlow implements FlowTrio {
    private static final int DEEP = 0xFF3C86C8, PALE = 0xFFC8FAFF, WHITE = 0xFFFFFFFF, ROSE = 0xFFFFB4E0, GOLDEN = 0xFFFFF0A8;
    private static final int[] SPLIT = {ROSE, GOLDEN, PALE, 0xFF9CB4FF};

    /** A thin splinter of glass that flashes as it turns: clear in the middle, bright along its edges. */
    private static void splinter(MagicMesh m, float x, float y, float z, float spin, float size, float left) {
        axes(cos(spin), 0.6f * sin(spin * 0.7f), sin(spin)); float flash = Math.abs(sin(spin * 1.4f));
        for (int k = 0; k < 4; k++) { float g = spin + (k == 0 ? 0 : k == 1 ? 1.2f : k == 2 ? PI + 0.4f : PI + 1.4f), q = size * (k % 2 == 0 ? 1.25f : 0.5f); if (k == 2) g = spin + PI + 1.4f; else if (k == 3) g = spin + PI + 0.2f; X[k] = x + (F[3] * cos(g) + F[6] * sin(g)) * q; Y[k] = y + (F[4] * cos(g) + F[7] * sin(g)) * q; Z[k] = z + (F[5] * cos(g) + F[8] * sin(g)) * q; m.node(x + (F[3] * cos(g) + F[6] * sin(g)) * q, y + (F[4] * cos(g) + F[7] * sin(g)) * q, z + (F[5] * cos(g) + F[8] * sin(g)) * q, 0.5f, 0.5f, alpha(blend(DEEP, PALE, 0.25f + (k % 2 == 0 ? 0.65f : 0.35f) * flash), left * (0.38f + 0.22f * flash))); }
        m.net(SOFT, false, 2);
        for (int k = 0; k < 5; k++) { int c = k == 2 ? 3 : k == 3 ? 2 : k % 4; m.point(X[c], Y[c], Z[c], 0.010f + 0.055f * size, alpha(blend(PALE, WHITE, flash), left)); }
        m.ribbon(RIBBON, false, 0, 0.5f);
    }
    private static void shatter(MagicMesh m, float x, float y, float z, float r, float e, int many, int salt) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, n = m.some(many, many / 3); i < n; i++) { float d = r * (0.35f + 0.9f * rnd(i, salt)) * ease(e); splinter(m, x + way(i, n, 0) * d, y + way(i, n, 1) * d - 0.9f * r * e * e, z + way(i, n, 2) * d, i + e * 9 * (0.5f + rnd(i, salt + 1)), r * (0.05f + 0.08f * rnd(i, salt + 2)), 1 - e * e); }
    }

    /** A lance of crystal with smaller ones round it; the light it breaks trails behind in thin colours. */
    @Override public void cast(MagicMesh m, float t, float dur, float L, float p, int kind) {
        float arrive = 0.62f * dur, go = clamp(t / arrive), h = t - arrive, head = L * go, grow = ease(t / 4), l = Math.min(1.9f * p, 0.6f * L + 0.3f) * grow;
        if (h < 0) {
            for (int c = 0; c < 4; c++) { float a = c * TAU / 4 + t * 0.35f; for (int i = 0; i <= 8; i++) { float f = i / 8f, x = Math.max(0, head - l - 2.6f * p * (1 - f)), q = 0.10f * p * (1 - f * 0.4f); m.point(x, cos(a + f * 2.2f) * q, sin(a + f * 2.2f) * q, 0.045f * p * f, alpha(SPLIT[c], 0.95f * f)); } m.ribbon(RIBBON, false, 1, 0.5f); }
            for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + t * 0.22f, q = 0.34f * p * grow, x = head - l * (0.55f + 0.13f * (i % 3)); crystal(m, x, cos(a) * q, sin(a) * q, 0.62f * p * grow, -cos(a) * 0.10f * p, -sin(a) * 0.10f * p, 0.060f * p, t * 0.2f + i, DEEP, PALE, 1); }
            m.halo(head - 0.5f * l, 0, 0, 0.4f, 0.8f * p, alpha(PALE, 0.35f)); crystal(m, head - l, 0, 0, l, 0, 0, 0.19f * p, t * 0.16f, DEEP, PALE, 1); m.sprite(SPARK, true, head, 0, 0, 0.26f * p, t * 0.2f, WHITE);
        } else {
            float e = clamp(h / (dur - arrive)); shatter(m, L, 0, 0, 1.3f * p, e, 24, 3); m.light(L, 0, 0, 0.9f * p * (1 - e), PALE, 1 - e);
            for (int i = 0; i < 7; i++) { float g = ease(e * 4) * (1 - smooth((e - 0.5f) / 0.3f)); crystal(m, L, 0, 0, -0.7f * p * g, cos(i * 0.9f) * 1.05f * p * g, sin(i * 0.9f) * 1.05f * p * g, 0.11f * p * g, i, DEEP, PALE, g > 0.02f ? 1 : 0); }
        }
        for (int i = 0, n = m.some(12, 4); i < n; i++) { float f = (i + 0.5f) / n, a = (t - arrive * f - 2) / 8; if (a <= 0 || a >= 1) continue; m.sprite(SPARK, true, L * f, (rnd(i, 5) - 0.5f) * 0.6f * p - 0.3f * a, (rnd(i, 6) - 0.5f) * 0.6f * p, 0.11f * p * sin(PI * a), i + a, SPLIT[i % 4]); }
    }

    /** Crystals grow out of the ground in clusters along the rim, small ones inside; light walks from one to the next. */
    @Override public void zone(MagicMesh m, float t, float dur, float r) {
        float over = t - dur + 8, left = 1 - smooth(over / 2.5f); int n = m.some(14, 8); float s = 0.55f + 0.16f * r;
        m.sign(SOFT, false, 0, 0.03f, 0, 0, 1, 0, r * 1.4f, 0, alpha(0xFF123A5A, 0.40f * smooth(t / 8) * left));
        int far = Math.round(((float) Math.atan2(m.eye(2), m.eye(0)) + PI) / TAU * n);
        for (int j = 0; j < n; j++) {                                                      // the farthest first: they are see-through
            int i = Math.floorMod(far + (j % 2 == 0 ? 1 : -1) * ((j + 1) / 2), n); float a = TAU * (i + 0.5f * (rnd(i, 21) - 0.5f)) / n, o = r * (0.9f + 0.2f * rnd(i, 22)), x = cos(a) * o, z = sin(a) * o, lit = clamp(1 - Math.abs(frac(a / TAU - t * 0.018f) - 0.5f) * 7);
            for (int c = 0; c < 3; c++) {
                float g = ease((t - 1 - 5 * rnd(i, 1) - 2 * c) / 7), hi = s * (c == 0 ? 1.0f + 2.0f * rnd(i, 2) * rnd(i, 23) + 0.3f * (i % 3) : 0.7f + 0.6f * rnd(i, 3 + c)) * g, side = c == 0 ? 0 : c == 1 ? 0.55f : -0.55f, ox = -sin(a) * side * 0.42f * s, oz = cos(a) * side * 0.42f * s, lean = 0.5f * (rnd(i, 7) - 0.4f); if (g < 0.03f || left < 0.03f) continue;
                crystal(m, x + ox, 0, z + oz, (-cos(a) * lean - sin(a) * side * 0.75f) * hi, hi, (-sin(a) * lean + cos(a) * side * 0.75f) * hi, s * (c == 0 ? 0.24f : 0.15f) * (0.4f + 0.6f * g), i + c, blend(DEEP, PALE, 0.35f * lit), blend(PALE, WHITE, lit), left);
                if (c == 0 && lit > 0.05f) m.sprite(SPARK, true, x - cos(a) * lean * hi, hi, z - sin(a) * lean * hi, 0.5f * s * lit, t * 0.1f, alpha(WHITE, left));
            }
        }
        for (int i = 0; i < 9; i++) { float a = i * 2.4f + 0.7f, q = r * (0.35f + 0.35f * rnd(i, 11)), g = ease((t - 8 - i) / 6), hi = s * (0.35f + 0.3f * rnd(i, 12)) * g; if (g > 0.03f) crystal(m, cos(a) * q, 0, sin(a) * q, 0.2f * hi * cos(i), hi, 0.2f * hi * sin(i), 0.09f * s, i, DEEP, PALE, left); }
        if (over > 0) for (int i = 0; i < 6; i++) { float a = TAU * i / 6; shatter(m, cos(a) * r, 0.8f * s, sin(a) * r, 1.3f * s, clamp(over / 8), 9, 30 + i); }
        for (int i = 0, k = m.some(18, 6); i < k; i++) { float f = frac(t * 0.016f + rnd(i, 15)), a = i * 2.4f, q = r * (0.15f + 0.85f * rnd(i, 16)); m.sprite(SPARK, true, cos(a) * q, 0.1f + 2.2f * f, sin(a) * q, 0.10f * sin(PI * f), a + t * 0.05f, alpha(SPLIT[i % 4], left)); }
    }

    /** Crystal Armor: plates of crystal that grow on whoever wears it, a collar round the shoulders, a belt round the hips, greaves below, the face left free; it breaks when its time is over. {@code y} 0 is the belt. */
    @Override public void armour(MagicMesh m, float t, float dur, float p) {
        float over = t - dur + 9, left = 1 - smooth(over / 3), s = Math.min(1.15f, 0.75f + 0.3f * p);
        if (left > 0.03f) for (int row = 0; row < 3; row++) {
            int n = m.some(row == 0 ? 10 : 8, 6); float at = row == 0 ? 0.32f : row == 1 ? -0.10f : -0.62f, out = row == 0 ? 0.40f : 0.36f, spin = (row == 1 ? 0.2f : 0) + (row == 1 ? -1 : 1) * t * 0.006f;
            for (int i = 0; i < n; i++) {
                float a = spin + TAU * i / n, g = ease((t - 2 - 4 * row - 0.8f * i) / 7), c = cos(a), d = sin(a), h = s * (row == 0 ? 0.42f + 0.16f * (i % 2) : 0.40f + 0.10f * (i % 2)) * g, up = row == 0 ? 0.06f : -0.85f, o = row == 0 ? 0.9f : 0.5f, lit = clamp(1 - Math.abs(frac(i / (float) n - t * 0.02f - row * 0.3f) - 0.5f) * 6);
                if (g < 0.04f) continue;
                crystal(m, c * out, at, d * out, c * o * h, up * h, d * o * h, 0.10f * s * (0.5f + 0.5f * g), a, blend(DEEP, PALE, 0.35f * lit), blend(PALE, WHITE, lit), left);
            }
        }
        if (t < 16) m.light(0, 0, 0, 0.9f * s, PALE, 1 - t / 16);
        for (int i = 0; i < 5; i++) { float f = frac(t * 0.02f + rnd(i, 41)), a = i * 2.4f + (int) (t * 0.02f + rnd(i, 41)) * 1.7f; m.sprite(SPARK, true, cos(a) * 0.6f, -0.6f + 1.2f * rnd(i, 42), sin(a) * 0.6f, 0.11f * s * sin(PI * f), a, alpha(SPLIT[i % 4], left)); }
        shatter(m, 0, 0, 0, 1.5f * s, clamp(over / 9), 34, 9);
    }

    /** A flower of crystal springs open, stands for a moment, and breaks. */
    @Override public void burst(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), g = ease(e * 4.5f), brk = (e - 0.48f) / 0.52f, left = 1 - smooth(brk * 8); int n = m.some(18, 9);
        if (left > 0.03f) { float vx = m.eye(0), vy = m.eye(1), vz = m.eye(2); for (int pass = 0; pass < 2; pass++) for (int i = 0; i < n; i++) { float dx = way(i, n, 0), dy = way(i, n, 1), dz = way(i, n, 2); if ((dx * vx + dy * vy + dz * vz > 0) != (pass == 1)) continue; float q = p * (1.05f + 0.95f * rnd(i, 1)) * g; crystal(m, dx * 0.12f * p, dy * 0.12f * p, dz * 0.12f * p, dx * q, dy * q, dz * q, p * (0.12f + 0.06f * rnd(i, 2)) * (0.4f + 0.6f * g), i, DEEP, PALE, left); } }
        shatter(m, 0, 0, 0, 2.4f * p, clamp(brk), 40, 9); shatter(m, 0, 0, 0, 1.7f * p, clamp(e * 1.9f), 12, 14);
        m.light(0, 0, 0, 1.2f * p * (1 - e), PALE, 0.8f * clamp(1 - e * 2.2f) + 0.7f * (brk > 0 ? clamp(1 - brk * 3) : 0));
        for (int i = 0; i < 8; i++) { float k = clamp(e * 2.2f); m.streak(STREAK, true, 0, 0, 0, way(i, 8, 0) * 2.5f * p * k, way(i, 8, 1) * 2.5f * p * k, way(i, 8, 2) * 2.5f * p * k, 0.10f * p, alpha(SPLIT[i % 4], 0.9f * (1 - k)), alpha(SPLIT[i % 4], 0)); }
    }
}
