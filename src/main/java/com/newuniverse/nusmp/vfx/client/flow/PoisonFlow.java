package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSoft.puff;
import static com.newuniverse.nusmp.vfx.client.flow.FlowWet.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Poison Magic, after Gordon: violet and wine-red poison that rolls like smoke and drips like syrup. Basilisk's Breath, a boiling pool of poison, Verbotenes Obst. */
final class PoisonFlow implements FlowTrio {
    private static final int DARK = 0xFF2E0B33, WINE = 0xFFA544A6, SMOKE0 = 0xFF3D1246, SMOKE1 = 0xFFB76BC4, GLOSS = 0xFFFFC4F6, EYE = 0xFFFF2E9A, SOOT = 0xFF14061A;

    /** Bubbles that swell on something wet and burst. */
    private static void bubble(MagicMesh m, float x, float y, float z, float r, float f, int seed) { if (f <= 0 || f >= 1) return; float k = smooth(f * 1.5f); if (f < 0.86f) { dye(DARK, WINE, GLOSS); glob(m, x, y + 0.25f * r * k, z, 0, 1, 0, r * k, 0, seed + f * 3, seed, 8, 1); } else crown(m, x, y, z, 0, 1, 0, 1.3f * r, 0.9f * r, (f - 0.86f) / 0.14f, 6, seed, 1); }
    private static void drops(MagicMesh m, float x, float y, float z, float reach, float size, float e, int many, int salt, float ground) { if (e <= 0 || e >= 1) return; dye(DARK, WINE, GLOSS); for (int i = 0, n = m.some(many, many / 3); i < n; i++) { float a = i * 2.4f, d = reach * (0.3f + 0.9f * rnd(i, salt)) * ease(e * 1.2f), v = 1.2f + rnd(i, salt + 1), py = y + reach * (v * e - 2.6f * e * e); if (py < ground) continue; glob(m, x + cos(a) * d, py, z + sin(a) * d, cos(a), v - 5.2f * e, sin(a), size * (0.5f + 0.9f * rnd(i, salt + 2)) * (1 - 0.5f * e), 0.9f, i, i, 6, 1); } }

    /** Basilisk's Breath: the head of a basilisk of thick violet poison, a crown on its brow and burning eyes, rushes forward with open jaws, a long rolling body behind it, and breaks over the target. */
    @Override public void cast(MagicMesh m, float t, float dur, float L, float p, int kind) {
        float arrive = 0.42f * dur, go = clamp(t / arrive), h = clamp((t - arrive) / (dur - arrive)), s = p * (0.35f + 0.65f * ease(t / (0.6f * arrive))), x = 0.3f * p + (L - 0.75f * p) * go, y = 0.10f * p + 0.10f * p * sin(t * 0.7f) * (1 - go), bite = smooth(h * 9), gone = clamp((h - 0.05f) / 0.2f);
        int n = m.some(13, 6); for (int i = 0; i < n; i++) { float f = (i + 1f) / n, back = x - 0.35f * s - f * Math.min(3.3f * p, x), w = 0.34f * s * sin(f * 5 - t * 0.6f) * f; float thin = (1 - 0.45f * f) * (1 - smooth((h - 0.1f - 0.35f * (1 - f)) / 0.5f)); if (thin > 0.03f) puff(m, back, y + w * 0.7f + 0.12f * s * sin(i * 2.3f), w + 0.15f * s * cos(i * 1.9f), s * (0.62f - 0.24f * f + 0.10f * rnd(i, 2)) * (1 + 0.6f * h), i % 3 == 0 ? SOOT : SMOKE0, i % 3 == 0 ? SMOKE0 : SMOKE1, 0.95f * thin, i, t); }
        if (gone < 1) {
            float left = 1 - smooth(gone), open = (0.55f + 0.10f * sin(t * 0.9f)) * (1 - 0.85f * bite); dye(DARK, WINE, GLOSS);
            glob(m, x - 0.10f * s, y + 0.20f * s, 0, 1, -0.10f, 0, 0.50f * s, 0.55f, t, 1, 14, left);                                     // skull
            glob(m, x + 0.36f * s, y + (0.12f + 0.12f * open) * s, 0, -1, -0.32f * open, 0, 0.32f * s, 1.5f, t, 2, 12, left);                       // upper jaw
            glob(m, x + 0.18f * s, y - (0.14f + 0.16f * open) * s, 0, -1, 0.75f * open, 0, 0.24f * s, 1.9f, t, 3, 10, left);                       // lower jaw
            for (int k = -1; k < 2; k += 2) {
                for (int j = 0; j < 2; j++) { point3(m, x + (0.96f - 0.27f * j) * s, y + (-0.04f + (0.30f - 0.08f * j) * open) * s, (0.13f + 0.07f * j) * s * k, -0.05f * s, -0.32f * s * (1 - 0.3f * j), 0, 0.055f * s, 0.05f * s, 0.2f, 1, 4, 0, 0xFFB79BC2, 0xFFFFF4FF, left); point3(m, x + (0.70f - 0.22f * j) * s, y - (0.06f + (0.56f - 0.16f * j) * open) * s, (0.10f + 0.05f * j) * s * k, -0.02f * s, 0.24f * s, 0, 0.045f * s, 0.04f * s, 0.2f, 1, 4, 0, 0xFFB79BC2, 0xFFFFF4FF, left); }
                float ex = x + 0.20f * s, ey = y + 0.40f * s, ez = 0.35f * s * k; m.orb(MOON, false, ex, ey, ez, 0.125f * s, 0, alpha(EYE, left), EVEN, 9); m.orb(MOON, false, ex + 0.05f * s, ey + 0.02f * s, ez + 0.06f * s * k, 0.06f * s, 0, alpha(0xFFFFF0FA, left), EVEN, 7); m.light(ex + 0.04f * s, ey, ez + 0.05f * s * k, 0.36f * s, EYE, 0.8f * left);
                point3(m, x + 0.00f * s, y + 0.60f * s, 0.32f * s * k, 0.46f * s, -0.08f * s, 0.10f * s * k, 0.10f * s, 0.05f * s, 0.4f, 0.6f, 4, 0, SOOT, WINE, left);                      // the angry brow
            }
            for (int j = -2; j < 3; j++) point3(m, x - 0.20f * s, y + (0.68f - 0.03f * j * j) * s, 0.19f * s * j, -0.16f * s, (0.44f - 0.07f * Math.abs(j)) * s, 0.06f * s * j, 0.075f * s, 0.07f * s, 0.25f, 0.8f, 4, 0, DARK, WINE, left);               // the crown
            for (int j = 0; j < m.some(5, 2); j++) { float f = frac(t * 0.10f + j * 0.37f); glob(m, x + (0.5f - 0.5f * f) * s, y - 0.55f * s - 0.9f * s * f * f, (j - 2) * 0.12f * s, 0, -1, 0, 0.06f * s * (1 - f), 1.2f, t, j, 6, left); }
        }
        if (h <= 0) return;
        float lx = L - 0.1f * p; dye(DARK, WINE, GLOSS); crown(m, lx, 0, 0, -1, 0.1f, 0, 1.05f * p, 0.8f * p, clamp(h * 2.6f), 10, 4, 1 - smooth((h * 2.6f - 0.5f) / 0.2f)); drops(m, lx, 0, 0, 1.5f * p, 0.11f * p, clamp(h * 1.6f), 18, 3, -0.95f * p);
        for (int i = 0, k = m.some(14, 6); i < k; i++) { float q = p * (0.45f + 0.75f * ease(h * 2.2f)); puff(m, lx + way(i, k, 0) * q, way(i, k, 1) * q * 0.9f + 0.3f * p * h, way(i, k, 2) * q, p * (0.42f + 0.35f * h), i % 3 == 0 ? SOOT : SMOKE0, SMOKE1, 0.85f * smooth(h * 9) * (1 - smooth((h - 0.35f) / 0.6f)), i, t); }
    }

    /** Poison Cloud's Abode: poison wells up along the rim and boils: a thick wet ring with bubbles that swell and burst, tongues of it that lick up, and heavy violet vapour. */
    @Override public void zone(MagicMesh m, float t, float dur, float r) {
        float s = 0.42f + 0.15f * r, end = smooth((t - dur + 10) / 10), up = ease(t / 9), live = up * (1 - end);
        if (live < 0.03f) return; dye(DARK, WINE, GLOSS);
        int n = Math.min(39, m.some(37, 19)); for (int i = 0; i < n; i++) { float a = i * TAU / (n - 1), w = 0.05f * r * sin(a * 5 + 1) + 0.03f * r * sin(a * 3 - t * 0.05f); X[i] = cos(a) * (r + w); Z[i] = sin(a) * (r + w); W[i] = s * live * (0.20f + 0.09f * sin(a * 7 + t * 0.16f) + 0.05f * sin(a * 4 - t * 0.11f)); Y[i] = 0.02f * s; } rope(m, n, 6, 1);
        int b = m.some(Math.min(7, Math.round(4 + r)), 4); for (int i = 0; i < b; i++) { float f = frac(t / (15 + 6 * rnd(i, 5)) + rnd(i, 1)), turn = (float) Math.floor(t / (15 + 6 * rnd(i, 5)) + rnd(i, 1)), a = i * TAU / b + 0.7f * rnd(i, (int) turn), q = r * (1 + 0.05f * sin(i * 4f)); bubble(m, cos(a) * q, 0.22f * s * live, sin(a) * q, s * live * (0.20f + 0.16f * rnd(i, 7)), f, i); }
        int cols = Math.min(44, m.some(Math.round(30 + 4 * r), 18)), rows = 4;                                                          // the torn curtain: poison that climbs, tears and runs down again
        for (int side = 0; side < 2; side++) {
            for (int j = 0; j <= rows; j++) for (int i = 0; i <= cols; i++) {
                float f = j / (float) rows, a = TAU * (i % cols) / cols, tooth = Math.max(0, 0.42f + 0.34f * sin(a * 9 + t * 0.10f) + 0.24f * sin(a * 14 - t * 0.13f + 2) + 0.20f * sin(a * 5 - t * 0.05f)), hi = s * live * (0.32f + 1.35f * tooth), in = 0.22f * s * f * f + 0.07f * s * sin(a * 11 + f * 4 - t * 0.2f), th = s * live * 0.13f * (1 - f) * (side == 0 ? 1 : -1), q = r - in + th, c = cos(a), d = sin(a), o = side == 0 ? 1 : -1, wave = 0.7f * cos(a * 11 + f * 4 - t * 0.2f);
                float blot = smooth(sin(a * 6 + f * 3 + t * 0.05f) + 0.6f * sin(a * 10 - f * 5 - t * 0.07f)); dye(blend(DARK, SOOT, blot), blend(WINE, 0xFF5A2466, blot), GLOSS); m.node(c * q, 0.05f * s + hi * f, d * q, 0.4f, 0.4f, wet(m, c * q, hi * f, d * q, o * (c - d * wave), 0.35f, o * (d + c * wave), 1));
            }
            m.net(MOON, false, cols + 1);
        }
        int v = m.some(Math.min(9, Math.round(6 + r)), 5); for (int i = 0; i < v; i++) { float f = frac(t / 34 + i * 0.381f), a = i * 2.4f + 0.2f * sin(t * 0.03f + i), q = r * (0.96f - 0.12f * f); puff(m, cos(a) * q, s * (0.35f + 1.9f * f), sin(a) * q, s * (0.42f + 0.45f * f), i % 3 == 0 ? SOOT : SMOKE0, SMOKE1, 0.75f * live * sin(PI * clamp(f * 1.05f)), i, t); }
        for (int i = 0, c = m.some(7, 3); i < c; i++) { float f = frac(t / 26 + i / (float) c), a = i * 2.1f; m.light(cos(a) * r, s * (0.4f + 1.6f * f), sin(a) * r, 0.16f * s, EYE, 0.7f * live * sin(PI * f)); }
    }

    /** Verbotenes Obst, the forbidden fruit: poison closes round the target like the peel of a fruit, ripens, dark and shining, on a crooked stalk with thorns, and bursts. */
    @Override public void burst(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), shut = ease(e / 0.24f), ripe = clamp((e - 0.24f) / 0.20f), h = clamp((e - 0.44f) / 0.56f), foot = -0.95f * p, r = p * (1.45f + 0.16f * sin(ripe * PI * 5) * ripe + 0.12f * ripe);
        if (h <= 0) {
            dye(DARK, WINE, GLOSS); int n = m.some(8, 5);
            if (shut < 0.98f) for (int i = 0; i < n; i++) { float a = i * TAU / n, c = cos(a), d = sin(a); for (int j = 0; j < 9; j++) { float g = -PI / 2 + PI * shut * j / 8f, q = cos(g) * r * 1.02f + 0.06f * p, tw = 0.5f * (g + PI / 2) * 0.4f; X[j] = cos(a + tw) * q; Y[j] = 0.15f * p + sin(g) * r * 1.08f; Z[j] = sin(a + tw) * q; W[j] = 0.40f * p * (0.35f + 0.65f * cos(g)) * (1 - 0.55f * j / 8f * (1 - shut)) * (0.4f + 0.6f * shut) * (1 - (float) Math.pow(j / 8f, 4)); } rope(m, 9, 8, 1); }        // arms of poison climb and close
            else {
                fruit(m, 0, 0.15f * p, 0, r, t, ripe); for (int i = 0; i < 2; i++) { float f = frac(t * 0.09f + i * 0.5f), a = i * PI + 0.7f; glob(m, cos(a) * r * 0.75f, 0.15f * p - r * (0.55f + 0.5f * f), sin(a) * r * 0.75f, 0, -1, 0, 0.10f * p * (1 - f), 1.2f, t, i, 6, 1); }
                for (int j = 0; j < 7; j++) { float f = j / 6f; X[j] = 0.30f * p * f * f; Y[j] = 0.15f * p + r * 0.86f + 0.85f * p * f; Z[j] = 0.12f * p * sin(f * 5); W[j] = p * (0.13f - 0.055f * f); } dye(SOOT, 0xFF6B3A6E, GLOSS); rope(m, 7, 7, 1);
                for (int k = 0; k < 5; k++) { float a = k * TAU / 5 + 0.3f; point3(m, 0.02f * p, 0.15f * p + r * 0.90f, 0, cos(a) * 0.62f * p, 0.16f * p - 0.10f * p * (k % 2), sin(a) * 0.62f * p, 0.17f * p, 0.05f * p, 0.4f, 0.25f, 4, 0, SOOT, 0xFF8A3E8C, 1); }                                    // its leaves
            }
        }
        for (int i = 0, k = m.some(9, 4); i < k && h < 0.2f; i++) { float a = i * TAU / k + t * 0.04f; puff(m, cos(a) * r * 1.05f, foot + 0.25f * p, sin(a) * r * 1.05f, 0.45f * p, SMOKE0, SMOKE1, 0.6f * smooth(e * 6) * (1 - h * 5), i, t); }
        if (h <= 0) return; dye(DARK, WINE, GLOSS);
        int n = m.some(15, 6); for (int i = 0; i < n; i++) {                                                                          // torn peel and juice, drawn out into thick jets
            float k = ease(h * 1.9f), x = way(i, n, 0), y = way(i, n, 1) * 0.8f + 0.2f, z = way(i, n, 2), far = p * (1.0f + 2.0f * k * (0.6f + 0.6f * rnd(i, 1))), near = far * (0.35f + 0.55f * k), w = 0.26f * p * (1 - smooth(h * 1.9f)); if (w < 0.02f) break;
            for (int j = 0; j < 5; j++) { float f = j / 4f, q = mix(near, far, f); X[j] = x * q; Y[j] = Math.max(foot, 0.15f * p + y * q - 1.6f * p * h * h * (0.5f + f)); Z[j] = z * q; W[j] = w * (0.25f + 0.75f * f); } rope(m, 5, 6, 1); glob(m, X[4], Y[4], Z[4], x, y - h, z, w * 1.25f, 0.5f, t, i, 8, 1);
        }
        crown(m, 0, foot, 0, 0, 1, 0, 1.9f * p, 1.0f * p, clamp(h * 1.7f), 9, 6, 1 - smooth((h * 1.7f - 0.55f) / 0.25f)); drops(m, 0, 0.1f * p, 0, 2.4f * p, 0.16f * p, clamp(h * 1.4f), 15, 8, foot); m.light(0, 0.1f * p, 0, 1.6f * p, EYE, 0.8f * clamp(1 - h * 5)); ripple(m, 0, foot + 0.1f * p, 0, 0, 1, 0, 3.2f * p, h * 2, WINE);
        for (int i = 0, k = m.some(12, 5); i < k; i++) { float q = p * (0.6f + 1.7f * ease(h * 1.5f)); puff(m, way(i, k, 0) * q, Math.max(foot + 0.3f * p, way(i, k, 1) * q * 0.7f + 0.5f * p * h), way(i, k, 2) * q, p * (0.55f + 0.55f * h), i % 3 == 0 ? SOOT : SMOKE0, SMOKE1, 0.85f * smooth(h * 8) * (1 - smooth((h - 0.3f) / 0.65f)), i, t); }
    }
    /** The fruit: a wet ball with a dent at its stalk, blotches of black that wander over it. */
    private static void fruit(MagicMesh m, float x, float y, float z, float r, float t, float ripe) {
        int n = m.some(24, 12), rows = m.some(14, 8);
        for (int k = 0; k <= rows; k++) for (int i = 0; i <= n; i++) {
            float a = PI * k / rows, b = TAU * (i % n) / n, c = -cos(a), s = sin(a), dent = 1 - 0.20f * (float) Math.exp(-14 * (1 - c)) - 0.07f * (float) Math.exp(-10 * (1 + c)), rib = 1 + 0.030f * cos(b * 6) * s, q = r * dent * rib * (1 + 0.02f * sin(b * 3 + t * 0.6f + a * 4)), nx = cos(b) * s, nz = sin(b) * s, px = x + nx * q, py = y + c * q, pz = z + nz * q;
            float blot = smooth((sin(b * 2 + t * 0.08f + c * 3) + sin(b * 3 - t * 0.06f - c * 5) + 0.5f * sin(c * 9 + b)) * 1.1f - 0.2f); dye(blend(DARK, SOOT, blot), blend(blend(WINE, 0xFFC22F8E, ripe), 0xFF40184A, 0.9f * blot), GLOSS); m.node(px, py, pz, 0.4f, 0.4f, wet(m, px, py, pz, nx, c, nz, 1));
        }
        m.net(MOON, false, n + 1);
    }

    /** Poison that boils round the feet: bubbles that swell and burst, drops, violet vapour that climbs the body. */
    @Override public void armour(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 7) / 7), up = ease(t / 6) * left, s = 0.24f + 0.08f * r; if (up < 0.03f) return;
        for (int i = 0, n = m.some(9, 5); i < n; i++) { float a = (i + 0.4f * rnd(i, 1)) * TAU / n, b = s * (0.40f + 0.25f * rnd(i, 3)) * up * (1 + 0.12f * sin(t * 0.2f + i)); dye(DARK, WINE, GLOSS); glob(m, cos(a) * r, 0.3f * b, sin(a) * r, 0, 1, 0, b, 0.2f, t * 0.1f, i, 8, 1); }
        for (int i = 0, n = m.some(7, 4); i < n; i++) { float f = frac(t / 18 + i * 0.37f), a = i * 2.4f; bubble(m, cos(a) * r, 0.1f, sin(a) * r, 0.55f * s * up, f, i); }
        for (int i = 0, n = m.some(8, 4); i < n; i++) { float f = frac(t / 30 + i * 0.381f), a = i * 2.4f + 0.03f * t; puff(m, cos(a) * r * (1 - 0.2f * f), 0.2f + 1.7f * f, sin(a) * r * (1 - 0.2f * f), s * (0.8f + 0.7f * f), i % 3 == 0 ? SOOT : SMOKE0, SMOKE1, 0.6f * up * sin(PI * f), i, t); }
    }
}
