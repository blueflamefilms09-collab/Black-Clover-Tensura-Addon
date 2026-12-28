package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSoft.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Snow Magic, after Fragil and Neige: thick white snow in heaps and lumps, big flakes, little snowmen that stand about, and a hold that packs you in. */
final class SnowFlow implements FlowTrio {
    private static final int LOW = 0xFF9DBBDC, WHITE = 0xFFFFFFFF, BLUE = 0xFFBFE2FF, ICE = 0xFF7CB4E4, COAL = 0xFF1C1E2A, CARROT0 = 0xFFC85A10, CARROT1 = 0xFFFFA23C;

    /** A flake: six flat arms of ice with side twigs, looking along n. 18 faces, 6 when {@code small}. */
    private static void flake(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float r, float spin, float left, boolean small) {
        if (r * left < 0.02f) return; axes(nx, ny, nz); float ax = F[0], ay = F[1], az = F[2], bx = F[3], by = F[4], bz = F[5], cx = F[6], cy = F[7], cz = F[8];
        for (int i = 0; i < 6; i++) {
            float a = spin + i * TAU / 6; arm(m, x, y, z, bx * cos(a) + cx * sin(a), by * cos(a) + cy * sin(a), bz * cos(a) + cz * sin(a), ax, ay, az, r, 0.085f * r, left);
            if (!small) for (int k = -1; k <= 1; k += 2) { float o = a + k * 0.95f, ux = bx * cos(a) + cx * sin(a), uy = by * cos(a) + cy * sin(a), uz = bz * cos(a) + cz * sin(a); arm(m, x + ux * r * 0.52f, y + uy * r * 0.52f, z + uz * r * 0.52f, bx * cos(o) + cx * sin(o), by * cos(o) + cy * sin(o), bz * cos(o) + cz * sin(o), ax, ay, az, r * 0.36f, 0.06f * r, left); }
        }
    }
    private static void arm(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float nx, float ny, float nz, float l, float w, float left) { float ux = ny * dz - nz * dy, uy = nz * dx - nx * dz, uz = nx * dy - ny * dx; for (int v = 0; v < 2; v++) for (int u = -1; u <= 1; u += 2) { float al = l * v, q = u * w * (v == 0 ? 1 : 0.55f); m.node(x + dx * al + ux * q, y + dy * al + uy * q, z + dz * al + uz * q, 0.4f, 0.4f, alpha(u < 0 ? BLUE : WHITE, left)); } m.net(MOON, false, 2); }
    /** Falling snow: small soft flakes, now and then a big one. */
    private static void fall(MagicMesh m, float r, float high, int many, float size, float t, float on) { for (int i = 0, n = m.some(many, many / 3); i < n; i++) { float f = frac(rnd(i, 1) + t * 0.010f * (0.7f + 0.6f * rnd(i, 2))), a = i * 2.39996f + 0.35f * sin(t * 0.05f + i), q = r * (float) Math.sqrt(rnd(i, 3)), k = smooth(f * 6) * smooth((1 - f) * 8) * on; if (i % 9 == 0) flake(m, cos(a) * q, high * (1 - f), sin(a) * q, cos(i + t * 0.03f), 0.5f, sin(i + t * 0.03f), size * 2.4f, t * 0.03f + i, k, true); else m.sprite(SOFT, false, cos(a) * q, high * (1 - f), sin(a) * q, size * (0.8f + 0.5f * rnd(i, 4)), 0, alpha(WHITE, 0.95f * k)); } }
    /** A little snowman that looks along (c, d): two balls, coal eyes, a carrot, twig arms. */
    private static void man(MagicMesh m, float x, float y, float z, float c, float d, float s, float nod) {
        if (s < 0.04f) return; heap(m, x, y + 0.34f * s, z, 0.40f * s, 0.95f, LOW, WHITE, 1); float hx = x + c * nod * 0.12f * s, hy = y + 0.90f * s, hz = z + d * nod * 0.12f * s; heap(m, hx, hy, hz, 0.29f * s, 1, LOW, WHITE, 4);
        point3(m, hx + c * 0.25f * s, hy, hz + d * 0.25f * s, c * 0.30f * s, -0.03f * s, d * 0.30f * s, 0.055f * s, 0.055f * s, 0.1f, 1, 4, 0, CARROT0, CARROT1, 1);
        for (int k = -1; k <= 1; k += 2) { float ex = hx + (c * 0.27f - d * k * 0.11f) * s, ez = hz + (d * 0.27f + c * k * 0.11f) * s; stone(m, ex, hy + 0.09f * s, ez, 0.030f * s, 0, 0, COAL, COAL); point3(m, x - d * k * 0.34f * s, y + 0.45f * s, z + c * k * 0.34f * s, (-d * k * 0.42f + c * 0.1f) * s, (0.24f + 0.10f * nod) * s, (c * k * 0.42f + d * 0.1f) * s, 0.026f * s, 0.026f * s, 0.2f, 1, 3, 0, 0xFF3E2818, 0xFF8A6040, 1); }
        for (int k = 0; k < 2; k++) stone(m, x + c * 0.385f * s, y + (0.30f + 0.17f * k) * s, z + d * 0.385f * s, 0.028f * s, 0, 0, COAL, COAL);
    }
    /** Lumps of snow thrown out that fall back. */
    private static void chunks(MagicMesh m, float x, float y, float z, float r, float e, int many, int salt, float floor) { if (e <= 0 || e >= 1) return; for (int i = 0, n = m.some(many, many / 3); i < n; i++) { float d = r * (0.4f + 0.8f * rnd(i, salt)) * ease(e * 1.4f), s = r * (0.05f + 0.07f * rnd(i, salt + 1)) * (1 - smooth((e - 0.7f) / 0.3f)); heap(m, x + way(i, n, 0) * d, Math.max(floor, y + Math.abs(way(i, n, 1)) * d + 0.5f * r * e - 2.0f * r * e * e), z + way(i, n, 2) * d, s, 1, LOW, WHITE, i); } }

    /** A wave of snow rolls at the target, lumps tumbling over its crest, snowballs and flakes flying ahead; it breaks over the target in a burst of powder. */
    @Override public void cast(MagicMesh m, float t, float dur, float L, float p, int kind) {
        float arrive = 0.42f * dur, go = clamp(t / arrive), h = clamp((t - arrive) / (dur - arrive)), head = L * go, left = 1 - smooth((h - 0.30f) / 0.45f), back = Math.min(head, 3.6f * p); int n = m.some(17, 8);
        for (int i = 0; i < n; i++) { float f = i / (n - 1f), x = head - back * (1 - f), a = i * 2.39996f - t * 0.30f, k = smooth((x - 0.4f) / 0.8f), size = p * (0.13f + 0.30f * f * f) * k * left, q = p * 0.30f * (0.35f + 0.65f * f); if (size > 0.03f) heap(m, x, cos(a) * q - 0.25f * p * h, sin(a) * q * 1.2f, size, 1, LOW, WHITE, i); }
        for (int i = 0, k = m.some(9, 5); i < k; i++) { float f = i / (k - 1f), x = head - back * (1.05f - f) - 0.2f * p; puff(m, x, 0.10f * p * sin(i * 2f), 0.25f * p * cos(i * 2.4f), p * (0.25f + 0.42f * f) * smooth((x - 0.3f) / 0.8f), LOW, WHITE, 0.62f * left, i, t); }
        if (h <= 0) for (int i = 0; i < 5; i++) { float a = i * TAU / 5 + t * 0.2f, q = 0.46f * p, x = head + p * (0.30f + 0.28f * rnd(i, 1)); if (x < L + 0.2f) heap(m, x, cos(a) * q, sin(a) * q, 0.14f * p, 1, LOW, WHITE, i + 40); }
        for (int i = 0, k = m.some(7, 3); i < k; i++) { float f = (i + 0.5f) / k, a = (t - arrive * f - 1) / 13, o = i * 2.4f; if (a > 0 && a < 1 && L * f > 0.8f) flake(m, L * f, cos(o) * p * (0.45f + 0.2f * a) - 0.5f * p * a * a, sin(o) * p * (0.45f + 0.2f * a), 0.7f, 0.5f * cos(o), sin(o + t * 0.1f), p * 0.24f, t * 0.08f + i, 1 - a * a, m.some(4, 1) < 3); }
        if (h <= 0) return;
        for (int i = 0, k = m.some(11, 6); i < k; i++) { float g = ease(h * 2.2f), a = i * 2.39996f, u = 1 - 2 * (i + 0.5f) / k, w = (float) Math.sqrt(1 - u * u), q = p * 1.25f * g; puff(m, L + cos(a) * w * q * 0.8f, u * q, sin(a) * w * q, p * (0.35f + 0.35f * g), LOW, WHITE, 0.72f * (1 - smooth((h - 0.15f) / 0.75f)), i + 9, t); }
        chunks(m, L, 0, 0, 1.6f * p, h, 24, 5, -0.9f * p); for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + 0.5f, d = 1.35f * p * ease(h * 1.6f); flake(m, L - 0.3f * p, cos(a) * d - 0.6f * p * h * h, sin(a) * d, 1, 0.3f * cos(a), 0.3f * sin(a), 0.34f * p, i + h * 3, 1 - h * h, m.some(4, 1) < 3); }
        ripple(m, L, 0, 0, 1, 0, 0, 1.6f * p, h * 2, WHITE);
    }

    /** Miniature Garden of Illusory Snow: it snows, the ground goes white in heaps along the rim, and little snowmen come up between them, nod and look inward. */
    @Override public void zone(MagicMesh m, float t, float dur, float r) {
        float in = ease(t / 12), left = 1 - smooth((t - dur + 9) / 8), s = 0.42f + 0.15f * r, high = 2.4f + 0.35f * r; if (left < 0.03f) return;
        for (int i = 0, n = m.some(24, 11); i < n; i++) { float a = (i + 0.4f * rnd(i, 1)) * TAU / n, g = ease((t - 7 * rnd(i, 2)) / 9) * left, q = r * (0.90f + 0.10f * rnd(i, 3)), size = s * (0.42f + 0.34f * rnd(i, 4)) * g; heap(m, cos(a) * q, -0.05f, sin(a) * q, size, 0.62f, LOW, WHITE, i); }
        for (int i = 0, n = m.some(9, 4); i < n; i++) { float a = i * 2.39996f + 0.9f, q = r * (0.42f + 0.28f * rnd(i, 6)), g = ease((t - 5 - 6 * rnd(i, 7)) / 9) * left; heap(m, cos(a) * q, -0.06f, sin(a) * q, s * (0.24f + 0.22f * rnd(i, 8)) * g, 0.45f, LOW, WHITE, i + 30); }
        int men = Math.max(3, Math.min(6, Math.round(2.4f + 0.45f * r))); for (int i = 0; i < men; i++) { float a = i * TAU / men + 0.45f, g = ease((t - 9 - 2.5f * i) / 7), pop = g < 1 ? 1 + 0.18f * sin(PI * g) : 1, q = r * 0.86f; if (g > 0.03f) man(m, cos(a) * q, -s * 1.15f * (1 - left) + 0.10f * s, sin(a) * q, -cos(a), -sin(a), s * 0.98f * g * pop, sin(t * 0.13f + i * 1.9f)); }
        fall(m, r, high, 70, 0.055f * s + 0.02f, t, in * left);
        for (int c = 0, k = m.some(4, 2); c < k; c++) { float a0 = c * TAU / k + t * 0.045f; for (int i = 0; i < 12; i++) { float f = i / 11f, a = a0 + f * 1.7f; X[i] = cos(a) * r * (1.02f - 0.1f * f); Y[i] = s * (0.5f + 1.2f * f + 0.15f * sin(f * 6 + t * 0.1f)); Z[i] = sin(a) * r * (1.02f - 0.1f * f); W[i] = 0.20f * s * sin(PI * f); A[i] = sin(PI * f); } tube(m, 12, BLUE, WHITE, 0.55f * in * left); }
    }

    /** Snow Lime Rock: lumps of snow grow on each other from the ground up and pack the target in to the neck, flakes turn round it; then the heap bursts into powder. */
    @Override public void burst(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), foot = -0.95f * p, b = clamp((e - 0.62f) / 0.38f), left = 1 - smooth((e - 0.60f) / 0.08f);
        if (left > 0.03f) for (int row = 0; row < 4; row++) for (int i = 0, n = m.some(row < 2 ? 10 : 7, 3); i < n; i++) {
            float g = ease((e - 0.045f * row - 0.03f * rnd(i, row)) / 0.13f), a = (i + 0.5f * row + 0.3f * rnd(i, row + 5)) * TAU / n, q = p * (row == 0 ? 0.98f : row == 1 ? 0.74f : row == 2 ? 0.58f : row == 3 ? 0.50f : 0.36f), size = p * (row == 0 ? 0.32f : 0.31f - 0.02f * row) * (0.75f + 0.5f * rnd(i, row + 9)) * g * left; if (size < 0.03f) continue;
            heap(m, cos(a) * q, foot + p * (0.10f + 0.33f * row + 0.10f * rnd(i, row + 2)), sin(a) * q, size, 1, LOW, WHITE, i + row * 11);
        }
        if (left > 0.03f) for (int i = 0, n = m.some(7, 2); i < n; i++) { float g = ease((e - 0.12f - 0.012f * i) / 0.14f) * left, a = i * TAU / n + 0.2f, q = p * (0.80f + 0.2f * (i % 2)), l = p * (0.42f + 0.25f * rnd(i, 21)); for (int k = 0; k < 3; k++) { float f = (k + 1) / 3f * g; heap(m, cos(a + 0.2f * k) * (q + l * 0.45f * f), foot + p * (0.35f + 0.10f * (i % 3)) + l * f, sin(a + 0.2f * k) * (q + l * 0.45f * f), p * (0.17f - 0.035f * k) * g, 1, LOW, WHITE, i + k * 7); } }        // twigs of snow, like coral
        for (int i = 0; i < 4; i++) { float a = i * TAU / 4 + t * 0.07f, q = p * (1.35f + 0.9f * ease(b)); flake(m, cos(a) * q, 0.35f * p + 0.25f * p * sin(t * 0.08f + i * 2) - 0.8f * p * b * b, sin(a) * q, cos(a), 0.25f, sin(a), 0.32f * p, t * 0.05f + i, smooth(e * 7) * (1 - b * b), m.some(4, 1) < 3); }
        chunks(m, 0, 0, 0, 2.1f * p, b, 26, 3, foot);
        for (int i = 0, k = m.some(12, 6); i < k; i++) { float a = i * TAU / k, o = b > 0 ? ease(b) : 0, on = b > 0 ? 1 - b : 0.55f * smooth(e * 7); puff(m, cos(a) * p * (1.0f + 1.3f * o), foot + p * (0.20f + 0.5f * o * rnd(i, 7)), sin(a) * p * (1.0f + 1.3f * o), p * (0.36f + 0.34f * o), LOW, WHITE, 0.75f * on, i, t); }
        if (b > 0) ripple(m, 0, foot + 0.4f * p, 0, 0, 1, 0, 2.5f * p, b * 1.8f, WHITE);
    }
    /** At a cast: snow heaps up round the feet and a few big flakes turn over it. */
    @Override public void armour(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 7) / 7), s = 0.24f + 0.08f * r;
        for (int i = 0, n = m.some(11, 6); i < n; i++) { float a = (i + 0.4f * rnd(i, 1)) * TAU / n, g = ease((t - 3 * rnd(i, 2)) / 6) * left; heap(m, cos(a) * r * 0.9f, -0.03f, sin(a) * r * 0.9f, s * (0.7f + 0.6f * rnd(i, 3)) * g, 0.6f, LOW, WHITE, i); }
        for (int i = 0, n = m.some(4, 2); i < n; i++) { float a = i * TAU / n + t * 0.08f, f = clamp(t / dur); flake(m, cos(a) * r, 0.35f + 0.9f * f + 0.1f * i, sin(a) * r, cos(a), 0.3f, sin(a), 0.16f + 0.03f * r, t * 0.07f + i, smooth(t / 4) * left, m.some(4, 1) < 3); }
    }
}
