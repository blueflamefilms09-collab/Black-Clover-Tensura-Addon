package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Scale Magic: the hide of a dragon. Bulging scales that lie over one another like tiles; a tail of them strikes, a hide of them covers the ground, and what is worn is shed. */
final class ScaleFlow implements FlowTrio {
    private static final int DEEP = 0xFF0C3B45, TEAL = 0xFF3FA79F, PALE = 0xFFC9FFF2, GOLD = 0xFFFFE2A0, GLOW = 0xFF63E8D8, WHITE = 0xFFFFFFFF;

    /** One scale from its root at x, y, z along d (its length) with its back to n; {@code half} its half width. 3 rows of 4 faces, bulged, a pale rim. */
    private static void scale(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float nx, float ny, float nz, float half, float hue, float left) {
        float l = len(dx, dy, dz), h = len(nx, ny, nz); if (l < 0.02f || h < 1e-4f || left < 0.04f) return;
        nx /= h; ny /= h; nz /= h; float bx = (dy * nz - dz * ny) / l, by = (dz * nx - dx * nz) / l, bz = (dx * ny - dy * nx) / l, bulge = half * 0.42f;
        int across = m.some(100, 20) < 45 ? 3 : 5, low = blend(DEEP, 0xFF1D2A66, hue), high = blend(TEAL, 0xFF6F9BE0, hue * 0.7f);
        for (int r = 0; r < 4; r++) for (int k = 0; k < across; k++) {
            float u = 2f * k / (across - 1) - 1, f = r / 3f, w = r == 0 ? 0.55f : r == 1 ? 1 : r == 2 ? 0.88f : 0.30f, tip = r == 3 ? -0.05f * u * u : r == 2 ? -0.10f * u * u : 0, up = bulge * (1 - u * u) * (r == 3 ? 0.35f : 1) + bulge * 0.35f * f, a = f + tip, s = u * w * half;
            int c = shade(low, r == 0 ? low : high, nx + bx * u * 0.8f + dx / l * (f - 0.4f), ny + by * u * 0.8f + dy / l * (f - 0.4f), nz + bz * u * 0.8f + dz / l * (f - 0.4f));
            float rim = r == 0 ? 0 : Math.max(r == 3 ? 0.85f : 0, Math.abs(u) > 0.9f && r > 0 ? 0.55f : 0) + (k == across / 2 && r < 3 ? 0.18f : 0);
            m.node(x + dx * a + bx * s + nx * up, y + dy * a + by * s + ny * up, z + dz * a + bz * s + nz * up, 0.4f, 0.4f, alpha(blend(c, PALE, rim), left));
        }
        m.net(MOON, false, across);
    }

    /** Dragon Tail: a tail of overlapping scales whips out in a wave, its three spines strike, and it falls apart into single scales. */
    @Override public void cast(MagicMesh m, float t, float dur, float L, float p, int kind) {
        float arrive = 0.42f * dur, go = ease(t / arrive), h = t - arrive, off = clamp((t - 0.62f * dur) / (0.38f * dur)), body = Math.min(L, 6.2f * p), head = L * go, s = 0.34f * p; if (off >= 1) return;
        int rows = m.some(Math.min(26, Math.max(6, Math.round(body / (0.22f * p)))), 7);
        for (int i = 0; i < rows; i++) {
            float f = i / (float) (rows - 1), x = head - body * f * go, g = (float) Math.pow(1 - f, 1); if (x < 0) continue;
            float wave = 0.42f * p * sin(x * 1.1f / p - t * 0.75f) * (1 - go * 0.35f) * smooth(x / (0.9f * p)) * smooth((L - x) / p + 0.15f), dw = 0.46f * cos(x * 1.1f / p - t * 0.75f) * (1 - go * 0.35f), thick = s * (0.30f + 0.70f * smooth(f * 2.2f)) * (1 - 0.35f * smooth(f * 2 - 1));
            int n = 5; for (int k = 0; k < n; k++) {
                float a = (k + 0.5f * (i % 2)) * TAU / n + 0.2f * t * (1 - go), c = cos(a), d = sin(a), r = thick * (1 + 3.4f * off * (0.5f + rnd(i * 5 + k, 3))), sink = 1.6f * p * off * off, l = thick * 1.65f;
                scale(m, x - l * 0.5f, wave + c * r - sink, d * r, l, l * dw + 0.16f * l * c, 0.16f * l * d, off > 0 ? c + off * sin(i + t) : c, off > 0 ? d + off : c, off > 0 ? d + off * cos(k + t) : d, thick * 0.86f, 0.5f + 0.5f * sin(i * 0.8f + k), (1 - off) * smooth(t * 0.6f - f));
            }
        }
        if (off <= 0) for (int k = 0; k < 3; k++) { float a = k * TAU / 3 + 0.5f, y = 0.42f * p * sin(head * 1.1f / p - t * 0.75f) * (1 - go * 0.35f) * 0.1f; point3(m, head - 0.15f * p, y + 0.05f * p * cos(a), 0.05f * p * sin(a), 0.85f * p, 0.20f * p * cos(a), 0.20f * p * sin(a), 0.10f * p, 0.07f * p, 0.25f, 0.7f, 5, a, 0xFF6A5A3A, 0xFFFFF3D0, 1); }
        for (int o = 0; o < 2; o++) { for (int i = 0; i <= 12; i++) { float f = i / 12f, x = head * f, a = f * 7 - t * 0.7f + o * PI; m.point(x, 0.62f * p * cos(a) * sin(PI * f), 0.62f * p * sin(a) * sin(PI * f), 0.07f * p * f, alpha(GLOW, 0.75f * f * (1 - off))); } m.ribbon(RIBBON, true, 0, 0.5f); }
        if (h > 0) { float e = clamp(h / (0.4f * dur)); ripple(m, L - 0.1f * p, 0, 0, 1, 0, 0, 1.5f * p, e * 1.1f, PALE); sparks(m, L, 0, 0, 1.4f * p, e, 16, 4, WHITE, GLOW); m.light(L, 0, 0, 0.9f * p, GLOW, clamp(1 - e * 2)); }
    }

    /** Scale Reef: the ground grows a dragon's hide from the middle out; it breathes, and in waves the scales stand up, sharp edge first. */
    @Override public void zone(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 9) / 9); if (left <= 0) return; float s = 0.36f + 0.085f * r;
        m.sign(SOFT, false, 0, 0.03f, 0, 0, 1, 0, r * 1.35f, 0, alpha(0xFF07262C, 0.6f * left * smooth(t / 8)));
        int rings = m.some(8, 3);
        for (int j = 0; j < rings; j++) {
            float f = (j + 0.6f) / rings, q = r * f, g = ease((t - 9 * f) / 6); int n = Math.max(5, Math.round((5 + 25 * f) * (rings / 8f) * (rings < 6 ? 1.3f : 1))); if (g <= 0) continue;
            float half = PI * q / n * 1.22f, l = r / rings * 2.1f;
            for (int i = 0; i < n; i++) {
                float a = (i + 0.5f * (j % 2)) * TAU / n, c = cos(a), d = sin(a), wave = sin(t * 0.20f - f * 5.2f + 0.7f * sin(a * 3)), open = 0.10f + (j == rings - 1 ? 0.45f : 0.62f * smooth(wave * 2 - 0.9f)), low = 1.3f * (1 - left);
                float along = l * cos(open * 1.35f) * g, up = l * sin(open * 1.35f) * g; scale(m, c * q - c * l * 0.45f, 0.05f - low, d * q - d * l * 0.45f, c * along, up, d * along, -c * up, along, -d * up, half * g, 0.5f + 0.5f * sin(a * 2 + j), left);
            }
        }
        for (int i = 0, n = m.some(9, 5); i < n; i++) {                                         // spines of the ridge between them
            float a = i * TAU / n + 0.35f, c = cos(a), d = sin(a), g = ease((t - 9 - 0.6f * i) / 5), hi = s * (1.9f + 0.6f * rnd(i, 2)) * g * left; if (g <= 0) continue;
            point3(m, c * r * 0.97f, -0.05f, d * r * 0.97f, -c * 0.45f * hi, hi, -d * 0.45f * hi, 0.17f * s, 0.15f * s, 0.2f, 0.65f, 5, a, 0xFF6A5A3A, 0xFFFFF3D0, left);
        }
        for (int i = 0, n = m.some(10, 4); i < n; i++) { float life = 26 + 8 * rnd(i, 1), f = frac(t / life + rnd(i, 4)), a = i * 2.39996f, q = r * (0.25f + 0.65f * rnd(i, 5)), y = 2.6f * s * f, b = 0.28f * s * sin(PI * f); scale(m, cos(a + f) * q, 0.3f + y, sin(a + f) * q, b * cos(t * 0.2f + i), b * sin(t * 0.2f + i), 0.4f * b, sin(i), 0.4f, cos(i + t * 0.1f), b * 0.6f, 0.3f, left * smooth(t / 12)); }
        ripple(m, 0, 0.12f, 0, 0, 1, 0, r * 1.2f, t / 14, PALE);
    }

    /** Scale Mail: row by row, from the hips up, scales grow out of the body and lie over one another; a shimmer runs up them, and at the end they are shed. */
    @Override public void armour(MagicMesh m, float t, float dur, float p) {
        float over = clamp((t - dur + 10) / 10), s = Math.min(1.12f, 0.8f + 0.22f * p); int n = m.some(10, 7);
        for (int row = 0; row < 4; row++) for (int i = 0; i < n; i++) {
            float at = t - 1 - 2.4f * row - 0.25f * i, g = ease(at / 5), fall = clamp(over * 1.5f - 0.5f * rnd(i, row)), a = (i + 0.5f * (row % 2)) * TAU / n, c = cos(a), d = sin(a); if (at <= 0) continue;
            float far = (row == 3 ? 0.40f : 0.47f) * s + 0.02f * (3 - row) + 0.55f * fall, y = (-0.26f + 0.27f * row) * s - 1.0f * fall * fall, l = 0.40f * s * g, open = 0.16f + 0.5f * (1 - g) + 1.1f * fall, lit = smooth(1 - Math.abs(frac(t * 0.05f - 0.16f * row) - 0.5f) * 5);
            scale(m, c * far, y, d * far, c * open * l, -l, d * open * l, c, open * 0.6f, d, 0.20f * s * g, 0.5f + 0.5f * sin(i * 1.9f + row), 1 - smooth((fall - 0.6f) / 0.4f));
            if (lit > 0.05f && fall <= 0) m.light(c * (far + 0.10f), y - 0.8f * l, d * (far + 0.10f), 0.09f * s, GLOW, 0.8f * lit);
        }
        if (t < 16) m.light(0, 0, 0, 0.8f, GLOW, 0.6f * (1 - t / 16));
        if (over > 0) sparks(m, 0, -0.1f, 0, 1.0f, over, 12, 6, WHITE, GLOW);
    }

    /** Shedding: a coat of scales closes round the middle, cracks with light from inside, and is thrown off in one wave. */
    @Override public void burst(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), shut = ease(e / 0.22f), out = clamp((e - 0.34f) / 0.66f), left = 1 - smooth((out - 0.6f) / 0.4f); int n = m.some(66, 26);
        float glow = smooth((e - 0.12f) / 0.2f) * (1 - smooth(out * 3)); m.light(0, 0, 0, 1.7f * p * (0.6f + glow), GLOW, glow);
        for (int i = 0; i < n; i++) {
            float a = way(i, n, 0), b = way(i, n, 1), c = way(i, n, 2), v = 0.75f + 0.5f * rnd(i, 3), far = p * (0.92f + 1.3f * (1 - shut)) + 2.3f * p * v * ease(out), y = b * far * 1.15f - 1.5f * p * out * out, l = 0.80f * p * (0.4f + 0.6f * shut), spin = out * (5 + 4 * v);
            float tx = b * a, ty = -(1 - b * b), tz = b * c, q = Math.max(0.05f, len(tx, ty, tz)), cs = cos(spin), sn = sin(spin); tx /= q; ty /= q; tz /= q;
            scale(m, a * far - tx * l * 0.4f, y - ty * l * 0.4f, c * far - tz * l * 0.4f, l * (tx * cs + a * (0.25f + sn)), l * (ty * cs + b * (0.25f + sn)), l * (tz * cs + c * (0.25f + sn)), a * cs - tx * sn, b * cs - ty * sn, c * cs - tz * sn, 0.40f * p * (0.4f + 0.6f * shut), 0.5f + 0.5f * sin(i * 1.3f), left * smooth(e * 14));
        }
        if (out > 0) { ripple(m, 0, -0.1f * p, 0, 0, 1, 0, 2.7f * p, out * 1.15f, PALE); ripple(m, 0, -0.1f * p, 0, 0, 1, 0, 2.0f * p, out * 1.5f, GLOW); sparks(m, 0, 0, 0, 2.2f * p, out, 20, 9, WHITE, GLOW); }
    }
}
