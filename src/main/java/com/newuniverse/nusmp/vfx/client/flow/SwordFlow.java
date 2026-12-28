package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Sword Magic, after Licht: great pale swords and slashes of white light with a golden rim. Origin Flash, Origin Flash Barrage, Conquering Eon. */
final class SwordFlow implements FlowTrio {
    private static final int WHITE = 0xFFFFFFFF, PALE = 0xFFFFF3BE, GOLD = 0xFFFFCB3A, AMBER = 0xFFFFB01C, STEEL0 = 0xFF55617E, STEEL1 = 0xFFF1F5FF, LINE = 0xFF3A4668, GRIP0 = 0xFF2B2438, GRIP1 = 0xFF8D82A8, BRASS0 = 0xFF8A5A14, BRASS1 = 0xFFFFDC7C;

    /** A slash of light: a firm crescent, thick in its middle, its front at x y z, flying along f, its tips along u. */
    private static void slash(MagicMesh m, float x, float y, float z, float fx, float fy, float fz, float ux, float uy, float uz, float r, float arc, float wide, float left) {
        if (left < 0.04f || wide < 0.01f || r < 0.02f) return; int n = m.some(16, 7); float nx = fy * uz - fz * uy, ny = fz * ux - fx * uz, nz = fx * uy - fy * ux;
        for (int i = 0; i <= n; i++) { float a = (i * 2f / n - 1) * arc, k = 1 - (a / arc) * (a / arc), c = cos(a), s = sin(a), q = r - 0.42f * wide * k; m.point(x + fx * (c * q - r) + ux * s * q, y + fy * (c * q - r) + uy * s * q, z + fz * (c * q - r) + uz * s * q, wide * (0.25f + 0.85f * k), alpha(GOLD, 0.50f * left * smooth(k * 2))); } m.ribbon(SOFT, false, 0, 0.5f);
        for (int i = 0; i <= n; i++) {
            float a = (i * 2f / n - 1) * arc, k = (float) Math.pow(Math.max(0, 1 - (a / arc) * (a / arc)), 0.75f), c = cos(a), s = sin(a), w = wide * k, h = 0.17f * wide * k;
            for (int j = 0; j < 5; j++) { float q = r - (j == 0 || j == 4 ? 0 : j == 2 ? w : 0.36f * w), o = j == 1 ? h : j == 3 ? -h : 0; m.node(x + fx * (c * q - r) + ux * s * q + nx * o, y + fy * (c * q - r) + uy * s * q + ny * o, z + fz * (c * q - r) + uz * s * q + nz * o, 0.4f, 0.4f, alpha(j == 0 || j == 4 ? PALE : j == 2 ? AMBER : WHITE, left)); }
        }
        m.net(MOON, false, 5);
    }

    /** One of Licht's swords: from the end of its grip at x y z along d, the flat of the blade across s; {@code l} its whole length. */
    private static void sword(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float sx, float sy, float sz, float l, boolean rich, float left) {
        if (left < 0.04f || l < 0.05f) return; float nx = dy * sz - dz * sy, ny = dz * sx - dx * sz, nz = dx * sy - dy * sx, w = 0.095f * l, h = 0.022f * l;
        for (int k = 0; k < 6; k++) { float f = k == 0 ? 0.245f : k == 1 ? 0.27f : k == 2 ? 0.34f : k == 3 ? 0.86f : k == 4 ? 0.95f : 1, b = k == 0 ? 0.6f : k == 1 ? 1.12f : k == 2 ? 0.92f : k == 3 ? 1 : k == 4 ? 0.62f : 0.02f, c = x + dx * f * l, d = y + dy * f * l, e = z + dz * f * l;
            for (int j = 0; j <= 6; j++) { int g = j % 6; float u = g == 0 ? -1 : g == 3 ? 1 : g == 1 || g == 5 ? -0.55f : 0.55f, v = g == 0 || g == 3 ? 0 : g < 3 ? 1 : -1, px = c + (sx * u * w + nx * v * h) * b, py = d + (sy * u * w + ny * v * h) * b, pz = e + (sz * u * w + nz * v * h) * b; FlowWet.dye(STEEL0, STEEL1, WHITE); m.node(px, py, pz, 0.4f, 0.4f, u * u == 1 ? alpha(WHITE, left) : FlowWet.wet(m, px, py, pz, nx * v + sx * u * 0.5f, ny * v + sy * u * 0.5f, nz * v + sz * u * 0.5f, left)); } }
        m.net(MOON, false, 7);
        float o = (m.eye(0) - x - dx * l / 2) * nx + (m.eye(1) - y - dy * l / 2) * ny + (m.eye(2) - z - dz * l / 2) * nz > 0 ? 1.12f * h : -1.12f * h;
        for (int j = -1; j < (rich ? 2 : 0); j += 2) { for (int k = 0; k < 4; k++) { float f = k == 0 ? 0.33f : k == 1 ? 0.36f : k == 2 ? 0.80f : 0.87f, u = (k == 0 || k == 3 ? 0 : 0.30f) * w * j; m.point(x + dx * f * l + sx * u + nx * o, y + dy * f * l + sy * u + ny * o, z + dz * f * l + sz * u + nz * o, 0.0055f * l, alpha(LINE, left)); } m.blade(MOON, false, 0, 0.5f, sx, sy, sz); }
        box(m, x + dx * 0.225f * l, y + dy * 0.225f * l, z + dz * 0.225f * l, dx * 0.022f * l, dy * 0.022f * l, dz * 0.022f * l, sx * 0.155f * l, sy * 0.155f * l, sz * 0.155f * l, nx * 0.032f * l, ny * 0.032f * l, nz * 0.032f * l, BRASS0, BRASS1, left);
        for (int j = -1; j < (rich ? 2 : 0); j += 2) point3(m, x + dx * 0.225f * l + sx * 0.14f * l * j, y + dy * 0.225f * l + sy * 0.14f * l * j, z + dz * 0.225f * l + sz * 0.14f * l * j, (dx + sx * j * 0.6f) * 0.11f * l, (dy + sy * j * 0.6f) * 0.11f * l, (dz + sz * j * 0.6f) * 0.11f * l, 0.026f * l, 0.026f * l, 0.3f, 1, 4, 0, BRASS0, BRASS1, left);
        profile(); turn(0, 0, BRASS0, BRASS1); turn(0.015f * l, 0.036f * l, BRASS0, BRASS1); if (rich) turn(0.045f * l, 0.034f * l, BRASS0, BRASS1); turn(0.055f * l, 0.018f * l, GRIP0, GRIP1); if (rich) turn(0.13f * l, 0.024f * l, GRIP0, GRIP1); turn(0.21f * l, 0.019f * l, GRIP0, GRIP1); lathe(m, x, y, z, dx, dy, dz, rich ? 7 : 5, 0, left);
    }
    /** Motes of light that rise and go out. */
    private static void motes(MagicMesh m, float x, float y, float z, float wide, float high, float e, int many, int salt) { if (e <= 0 || e >= 1) return; for (int i = 0, n = m.some(many, many / 3); i < n; i++) { float a = i * 2.4f, q = wide * (float) Math.sqrt(rnd(i, salt)) * (1 + 0.5f * e), s = 0.05f * wide * (0.6f + rnd(i, salt + 1)) * (1 - e * e), py = y + high * (rnd(i, salt + 2) + 0.6f * ease(e)); point3(m, x + cos(a) * q, py - s, z + sin(a) * q, 0, 2.4f * s, 0, 0.7f * s, 0, 0.5f, 1, 4, a, GOLD, WHITE, 1); } }

    /** Origin Flash: a crescent of white light as tall as a house door flies out, trailing gold, cuts through the target and thins out behind him. */
    @Override public void cast(MagicMesh m, float t, float dur, float L, float p, int kind) {
        float arrive = 0.42f * dur, go = clamp(t / arrive), h = clamp((t - arrive) / (dur - arrive)), at = 0.35f * p + (L - 0.35f * p) * go + 1.1f * p * ease(h * 2.2f), size = ease(t / (0.5f * arrive)), thin = 1 - smooth(h * 2.6f), uy = 0.94f, uz = 0.342f;
        slash(m, at, 0, 0, 1, 0, 0, 0, uy, uz, 1.6f * p * size, 1.25f, 0.85f * p * size * thin, thin);
        for (int i = 0, n = m.some(9, 4); i < n && h < 0.4f; i++) { float a = (i * 2f / (n - 1) - 1) * 1.05f, s = 1.45f * p * size * sin(a), b = at - 1.45f * p * size * (1 - cos(a)) - 0.5f * p, l = Math.min(b, p * (1.2f + 1.3f * rnd(i, 3))) * thin; if (l > 0.1f) m.streak(STREAK, false, b, uy * s, uz * s, -l, 0, 0, p * (0.05f + 0.05f * rnd(i, 4)), alpha(0xFFFFF0A8, 0.85f * thin), alpha(GOLD, 0)); }
        if (h <= 0) return; float k = clamp(h * 2);
        slash(m, L + 0.20f * p, 0, 0.12f * p, 0.25f, 0, 0.968f, 0, 1, 0, 2.6f * p * ease(h * 5), 0.62f, 0.38f * p * (1 - smooth(h * 1.25f)), 1);          // the cut that stays standing in the air
        m.light(L, 0, 0, 1.3f * p, 0xFFFFE9A0, clamp(1 - h * 4)); ripple(m, L, 0, 0, 1, 0, 0, 1.9f * p, h * 2.2f, GOLD); sparks(m, L, 0, 0, 1.7f * p, k, 16, 5, WHITE, GOLD); motes(m, L, -0.7f * p, 0, 0.9f * p, 1.2f * p, h, 18, 7);
    }

    /** Origin Flash Barrage: Licht's swords drop out of the sky and stand in a ring; slashes of light race round between them, one after another. */
    @Override public void zone(MagicMesh m, float t, float dur, float r) {
        float s = 0.42f + 0.15f * r, end = smooth((t - dur + 9) / 9); int n = Math.max(5, Math.min(7, Math.round(3.5f + 1.1f * r))); boolean rich = m.some(4, 1) > 2;
        for (int i = 0; i < n; i++) {
            float at = 1.1f * (i * 2 % n), g = clamp((t - at) / 5), a = i * TAU / n + PI / 2 + PI / n, c = cos(a), d = sin(a), l = s * (i % 2 == 0 ? 3.3f : 2.7f), y = 5 * s * (1 - g * g) + 0.05f * s * sin(PI * clamp((t - at - 5) / 3)), lx = 0.20f * c, lz = 0.20f * d, q = (float) Math.sqrt(1 - 0.04f); if (g <= 0) continue;
            sword(m, c * r + lx * 0.80f * l, y + 0.78f * l * q, d * r + lz * 0.80f * l, -lx, -q, -lz, -d, 0, c, l, rich, (1 - end) * smooth(g * 3));
            float k = clamp((t - at - 4.5f) / 9); for (int j = 0, w = m.some(5, 2); j < w && k > 0 && k < 1; j++) rock(m, c * r + cos(j * 2.4f) * 0.7f * s * ease(k), 1.1f * s * (k - k * k) * (0.7f + rnd(j, i)), d * r + sin(j * 2.4f) * 0.7f * s * ease(k), 0.12f * s * (1 - k * k), j + k * 5, 0xFF4A3524, 0xFFB08D62);
            for (int j = 0; j < 3 && rich && end < 0.7f; j++) rock(m, c * r + cos(j * 2.1f + i) * 0.26f * s, 0.02f, d * r + sin(j * 2.1f + i) * 0.26f * s, 0.10f * s * smooth(k * 6), j + i, 0xFF4A3524, 0xFFB08D62);
            motes(m, c * r, 0.2f * s, d * r, 0.45f * s, 2.2f * s, end, 6, i);
        }
        for (int i = 0, k = m.some(5, 2); i < k; i++) {                                                                  // the barrage
            float f = frac(t / 22 + i / (float) k), a = i * 2.51f + t * 0.10f, on = smooth(f * 5) * (1 - smooth((f - 0.75f) / 0.25f)) * smooth((t - 6) / 5) * (1 - end), c = cos(a), d = sin(a), q = r * (0.93f + 0.05f * (i % 2)), y = s * (0.55f + 0.62f * (i % 3)), tilt = i % 2 == 0 ? 0.35f : -0.5f; if (on < 0.05f) continue;
            slash(m, c * q, y, d * q, -d, 0, c, c * tilt, cos(tilt), d * tilt, 0.95f * s, 1.15f, 0.42f * s * on, on); m.streak(STREAK, false, c * q + d * 0.35f * s, y, d * q - c * 0.35f * s, d * 1.5f * s * on, 0, -c * 1.5f * s * on, 0.12f * s, alpha(PALE, 0.8f * on), alpha(GOLD, 0));
        }
    }

    /** Conquering Eon: a sword as high as a house falls out of the sky, stands in the ground over the target and lets go: a dome of light bursts from it and slashes run out over the ground on all sides. */
    @Override public void burst(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), hit = 0.20f, down = clamp(e / hit), h = clamp((e - hit) / (1 - hit)), foot = -0.95f * p, l = 4.3f * p, left = smooth(e / 0.04f) * (1 - smooth((h - 0.45f) / 0.22f)), y = foot - 0.55f * p + 7 * p * (1 - down * down * down) + 0.12f * p * sin(PI * clamp(h * 8)), tx = 0.10f, q = 0.995f;
        sword(m, -tx * l, y + q * l, 0, tx, -q, 0, 0.8f * q, 0.8f * tx, -0.6f, l, m.some(4, 1) > 1, left);
        for (int i = 0, n = m.some(10, 5); i < n && h <= 0; i++) { float a = i * TAU / n; m.streak(STREAK, false, cos(a) * 0.6f * p, y + 1.2f * p, sin(a) * 0.6f * p, 0, 2.6f * p, 0, 0.07f * p, alpha(PALE, 0.8f), alpha(GOLD, 0)); }
        if (h <= 0) return;
        float o = ease(h * 2.0f), fade = 1 - smooth((h - 0.10f) / 0.42f); if (fade > 0.03f) { m.orb(SOFT, false, 0, foot, 0, 2.7f * p * o, 0, alpha(0xFFFFE48A, 0.75f * fade), RIM, 20); m.orb(SOFT, false, 0, foot, 0, 1.9f * p * o, 0, alpha(PALE, 0.55f * fade), RIM, 16); }
        m.light(0, 0, 0, 2.0f * p, 0xFFFFE9A0, clamp(1 - h * 4)); ripple(m, 0, foot + 0.10f * p, 0, 0, 1, 0, 3.6f * p, h * 1.9f, GOLD);
        for (int i = 0, n = m.some(8, 5); i < n; i++) { float a = i * TAU / n + 0.35f, k = clamp((h - 0.03f * (i % 2)) * 2.2f), on = smooth(k * 6) * (1 - smooth((k - 0.45f) / 0.55f)), d = p * (0.7f + 2.6f * ease(k)); slash(m, cos(a) * d, foot + 0.72f * p, sin(a) * d, cos(a), 0, sin(a), 0, 1, 0, 1.0f * p, 1.15f, 0.46f * p * on, on); }
        for (int i = 0, n = m.some(16, 7); i < n; i++) { float a = i * 2.4f, k = clamp(h * 1.8f), d = p * (0.4f + 1.9f * ease(k) * (0.5f + 0.6f * rnd(i, 6))); if (k < 1) rock(m, cos(a) * d, foot + p * (2.4f * k - 2.5f * k * k) * (0.5f + 0.7f * rnd(i, 7)), sin(a) * d, 0.16f * p * (1 - k * k), a + k * 6, 0xFF4A3524, 0xFFB08D62); }
        sparks(m, 0, 0, 0, 2.2f * p, h * 2.2f, 18, 4, WHITE, GOLD); motes(m, 0, foot, 0, 0.6f * p, 4.2f * p, clamp((h - 0.45f) / 0.55f), 34, 9);
    }

    /** The ring of swords, small. */
    @Override public void armour(MagicMesh m, float t, float dur, float r) { zone(m, t, dur, r); }
}
