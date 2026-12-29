package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Glass Magic, after Hamon Caseus: clear glass with white edges and a green heart in the cut. A sword of glass, shards that stand like a hedge, flowers of glass over them; in the end all of it breaks. */
final class GlassFlow implements FlowTrio {
    private static final int DEEP = 0xFF5FA79B, PALE = 0xFFE9FFFA, EDGE = 0xFFFFFFFF, CUT = 0xFF9FE6D6, SUN = 0xFFFFF6DC;

    /** A flat shard from its foot along d, wide along s: four clear faces, white edges, a band of light that runs over it. 14 to 20 faces. */
    private static void shard(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float sx, float sy, float sz, float half, float foot, float belly, float gleam, float left) {
        float l = len(dx, dy, dz); if (l < 0.03f || left < 0.04f) return;
        float ux = dx / l, uy = dy / l, uz = dz / l, k = sx * ux + sy * uy + sz * uz; sx -= k * ux; sy -= k * uy; sz -= k * uz; k = Math.max(1e-4f, len(sx, sy, sz)); sx /= k; sy /= k; sz /= k;
        float nx = uy * sz - uz * sy, ny = uz * sx - ux * sz, nz = ux * sy - uy * sx, thick = half * 0.34f; boolean front = nx * (m.eye(0) - x) + ny * (m.eye(1) - y) + nz * (m.eye(2) - z) > 0; if (!front) { nx = -nx; ny = -ny; nz = -nz; }
        for (int pass = 0; pass < 2; pass++) for (int e = -1; e < 2; e += 2) {                                          // the far sides, then the near ones
            float o = pass == 0 ? -1 : 1, fx = nx * o + sx * e * 0.5f, fy = ny * o + sy * e * 0.5f, fz = nz * o + sz * e * 0.5f, lit = clamp(0.42f + 0.60f * (fx * 0.36f + fy * 0.75f + fz * 0.30f) + (e > 0 ? 0.16f : 0));
            for (int i = 0; i < 4; i++) { float f = i == 0 ? 0 : i == 1 ? belly * 0.5f : i == 2 ? belly : 1, w = i == 0 ? foot : i == 1 ? (foot + 1) / 2 : i == 2 ? 1 : 0, g = clamp(1 - 4.5f * Math.abs(f - gleam)); int c = alpha(blend(blend(DEEP, PALE, lit), EDGE, g), left * ((pass == 0 ? 0.26f : 0.34f) + 0.22f * lit * lit + 0.45f * g));
                m.node(x + dx * f + nx * o * thick * w, y + dy * f + ny * o * thick * w, z + dz * f + nz * o * thick * w, 0.5f, 0.5f, c); m.node(x + dx * f + sx * e * half * w, y + dy * f + sy * e * half * w, z + dz * f + sz * e * half * w, 0.5f, 0.5f, c); }
            m.net(SOFT, false, 2);
        }
        for (int e = -1; e < 2; e++) {                                                                                  // its rims, and the ridge that faces you
            for (int i = 0; i < 3; i++) { float f = i == 0 ? 0 : i == 1 ? belly : 1, w = i == 0 ? foot : i == 1 ? 1 : 0; m.point(x + dx * f + (e == 0 ? nx * thick : sx * e * half) * w, y + dy * f + (e == 0 ? ny * thick : sy * e * half) * w, z + dz * f + (e == 0 ? nz * thick : sz * e * half) * w, Math.max(0.010f, half * (e == 0 ? 0.05f : 0.10f)), alpha(e == 0 ? CUT : EDGE, left * (e == 0 ? 0.65f : 0.95f))); }
            m.ribbon(SOFT, false, 0, 0.5f);
        }
    }
    /** A flower of glass that looks along n: eight pointed petals, every second one short, round a bright heart. */
    private static void flower(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float r, float open, float spin, float gleam, float left) {
        if (r < 0.04f || left < 0.04f) return; axes(nx, ny, nz); float ax = F[0], ay = F[1], az = F[2], bx = F[3], by = F[4], bz = F[5], cx = F[6], cy = F[7], cz = F[8]; int k = m.some(8, 5); float g = 0.25f + 1.0f * open, co = cos(g), si = sin(g);
        for (int i = 0; i < k; i++) { float a = spin + i * TAU / k, c = cos(a), d = sin(a), ox = bx * c + cx * d, oy = by * c + cy * d, oz = bz * c + cz * d, l = r * (i % 2 == 0 ? 1 : 0.66f); shard(m, x, y, z, (ox * si + ax * co) * l, (oy * si + ay * co) * l, (oz * si + az * co) * l, cx * c - bx * d, cy * c - by * d, cz * c - bz * d, 0.23f * r, 0.12f, 0.55f, frac(gleam + 0.13f * i) * 1.6f - 0.3f, left); }
        m.light(x + ax * 0.12f * r, y + ay * 0.12f * r, z + az * 0.12f * r, 0.34f * r, SUN, 0.8f * left);
    }
    /** Broken glass: splinters that fly off, turn, glint and fall. {@code e} 0..1. */
    private static void splinters(MagicMesh m, float x, float y, float z, float reach, float size, float e, int many, int salt, float ground) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, n = m.some(many, many / 3); i < n; i++) {
            float d = reach * (0.35f + 0.85f * rnd(i, salt)) * ease(e * 1.3f), px = x + way(i, n, 0) * d, py = Math.max(ground + 0.03f, y + way(i, n, 1) * d * 0.8f + 0.7f * reach * e - 2.3f * reach * e * e), pz = z + way(i, n, 2) * d, a = i * 1.7f + e * 9 * (py > ground + 0.04f ? 1 : 0), l = size * (0.55f + 0.9f * rnd(i, salt + 1)) * (1 - smooth((e - 0.72f) / 0.28f));
            shard(m, px, py, pz, cos(a) * l, sin(a * 1.3f) * l * 0.8f, sin(a) * l, -sin(a), 0.4f, cos(a), 0.30f * l, 0.5f, 0.4f, frac(e * 3 + rnd(i, 5)), 1);
            if (i % 5 == 0) m.sprite(SPARK, true, px, py, pz, 0.9f * l * (0.5f + 0.5f * sin(e * 30 + i)), a, EDGE);
        }
    }

    /** Verre Epee: a sword of clear glass grows out of splinters, flies point first, runs through the target and shatters in it. */
    @Override public void cast(MagicMesh m, float t, float dur, float L, float p, int kind) {
        float arrive = 0.42f * dur, go = clamp(t / arrive), h = clamp((t - arrive) / (dur - arrive)), grow = ease(t / (0.35f * arrive)), l = Math.min(2.7f * p, 0.5f * L + 0.5f) * grow, tip = L * go * (0.5f + 0.5f * go) + 0.75f * p * smooth(h * 3), broke = clamp((h - 0.26f) / 0.74f), c = 0.92f, s = 0.39f;
        if (broke <= 0) {
            float x = tip - l, gleam = frac(t * 0.10f) * 1.5f - 0.25f, w = 0.24f * p * grow;
            shard(m, x + 0.24f * l, 0, 0, 0.76f * l, 0, 0, 0, c, s, w, 0.74f, 0.80f, gleam, 1);
            for (int e = -1; e < 2; e += 2) shard(m, x + 0.235f * l, 0, 0, 0.06f * l, e * 0.62f * p * c * grow, e * 0.62f * p * s * grow, 1, 0, 0, 0.13f * p, 1, 0.35f, gleam, 1);
            shard(m, x + 0.24f * l, 0, 0, -0.20f * l, 0, 0, 0, c, s, 0.075f * p, 1, 0.94f, gleam, 1); flower(m, x + 0.03f * l, 0, 0, -1, 0, 0, 0.26f * p * grow, 1, t * 0.05f, t * 0.05f, 1);
            for (int i = 0, n = m.some(12, 5); i < n; i++) { float f = frac(t * 0.13f + rnd(i, 3)), a = i * 2.4f + t * 0.2f, q = p * (0.30f + 0.30f * rnd(i, 4)), d = 0.24f * p * (1 - f); shard(m, Math.max(0.1f, x - 1.9f * p * f + 0.4f * l), cos(a) * q, sin(a) * q, d, 0.3f * d, 0, 0, c, s, 0.30f * d, 0.4f, 0.5f, f, smooth(go * 5)); }
            m.halo(tip - 0.4f * l, 0, 0, 0.1f, 0.8f * p, alpha(PALE, 0.22f));
        }
        if (h <= 0) return;
        m.light(L, 0, 0, 1.0f * p, EDGE, clamp(1 - Math.abs(h - 0.27f) * 7)); splinters(m, L - 0.2f * p, 0, 0, 1.75f * p, 0.52f * p, broke, 34, 11, -0.95f * p); ripple(m, L, 0, 0, 1, 0, 0, 1.6f * p, broke * 2.2f, PALE);
    }

    /** Verre Fleur: shards push out of the ground in tufts along the rim and lean outwards, flowers of glass open over them and turn in the light; at the end it all cracks and falls. */
    @Override public void zone(MagicMesh m, float t, float dur, float r) {
        float s = 0.42f + 0.15f * r, fall = clamp((t - dur + 9) / 9); int n = Math.max(6, Math.min(12, Math.round(4 + r))), per = m.some(n > 8 ? 3 : 4, 2);
        for (int i = 0; i < n; i++) {
            float a = i * TAU / n, d = 0.45f * i % 3, up = ease((t - d * 2) / 6), c = cos(a), z = sin(a); if (up <= 0) continue;
            if (fall <= 0) for (int k = 0; k < per; k++) { float b = a + (k - 1.5f) * 0.15f * 6 / n * (1 + 0.4f * rnd(i, k)), q = r * (0.97f + 0.05f * (k % 2)), lean = 0.12f + 0.30f * rnd(i * 5 + k, 2), hi = s * (k % 2 == 0 ? 2.1f : 1.25f) * (0.75f + 0.5f * rnd(i * 5 + k, 1)) * up, g = frac(t * 0.018f + rnd(i * 5 + k, 6)) * 4 - 1.5f; shard(m, cos(b) * q, -0.05f, sin(b) * q, cos(b) * lean * hi, hi, sin(b) * lean * hi, -sin(b), 0.25f * (k - 1.5f), cos(b), s * (0.24f + 0.10f * rnd(i * 5 + k, 4)), 0.80f, 0.62f, g, 1); }
            else if (i % 2 == 0) splinters(m, c * r, 0.8f * s, z * r, 1.1f * s, 0.55f * s, fall, 72 / (n + 1), i, 0);
        }
        for (int i = 0, k = Math.max(3, m.some(Math.min(5, n / 2 + 1), 3)); i < k; i++) { float a = (i + 0.5f) * TAU / k + t * 0.008f, up = ease((t - 6 - i) / 9), y = s * (2.35f + 0.55f * (i % 2)) * (0.55f + 0.45f * up) + 0.08f * s * sin(t * 0.07f + i * 2) - 1.8f * s * fall * fall, q = r * (0.84f + 0.10f * (i % 2)); flower(m, cos(a) * q, y, sin(a) * q, cos(a) * 0.55f, 0.35f, sin(a) * 0.55f, s * (0.72f + 0.16f * (i % 2)) * up, up, t * 0.02f + i, t * 0.012f, 1 - smooth(fall * 1.4f)); }
    }

    /** Glass Shatter: long shards shoot up round the target like a hedge and cross over it; a breath later they break all at once. */
    @Override public void burst(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), foot = -0.95f * p, broke = clamp((e - 0.40f) / 0.60f); int n = m.some(15, 7);
        if (broke <= 0) for (int i = 0; i < n; i++) { float a = i * TAU / n + 0.2f, ring = i % 3 == 0 ? 0.62f : i % 3 == 1 ? 0.95f : 1.25f, up = ease((e - 0.012f * (i % 5)) / 0.16f), lean = i % 3 == 0 ? -0.16f : 0.22f + 0.25f * rnd(i, 2), hi = p * (i % 3 == 0 ? 2.6f : i % 3 == 1 ? 2.0f : 1.3f) * (0.8f + 0.4f * rnd(i, 1)) * up; shard(m, cos(a) * ring * p, foot - 0.05f * p, sin(a) * ring * p, cos(a) * lean * hi, hi, sin(a) * lean * hi, -sin(a), 0.3f * (rnd(i, 3) - 0.5f), cos(a), p * (0.22f + 0.10f * rnd(i, 4)), 0.8f, 0.66f, e * 4.5f - 0.5f - 0.06f * (i % 4), 1); }
        splinters(m, 0, 0.1f * p, 0, 2.1f * p, 0.66f * p, broke, 46, 21, foot); splinters(m, 0, foot + 0.2f * p, 0, 1.4f * p, 0.30f * p, clamp(e / 0.5f), 12, 31, foot);
        m.light(0, 0, 0, 1.5f * p, EDGE, clamp(1 - Math.abs(e - 0.40f) * 11)); ripple(m, 0, foot + 0.1f * p, 0, 0, 1, 0, 2.6f * p, broke * 1.8f, PALE);
    }

    /** A ring of low shards round the feet, small flowers of glass between them. */
    @Override public void armour(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 7) / 7), s = 0.24f + 0.08f * r;
        for (int i = 0, n = m.some(13, 7); i < n; i++) { float a = (i + 0.4f * rnd(i, 1)) * TAU / n, c = cos(a), d = sin(a), hi = s * (1.3f + 1.4f * rnd(i, 3)) * ease((t - 3 * rnd(i, 2)) / 6) * left; shard(m, c * r, -0.03f, d * r, c * 0.35f * hi, hi, d * 0.35f * hi, -d, 0, c, 0.24f * s, 0.8f, 0.62f, frac(t * 0.02f + rnd(i, 4)) * 4 - 1.5f, 1); }
        for (int i = 0, n = m.some(3, 2); i < n; i++) { float a = i * TAU / n + t * 0.03f, g = ease((t - 4 - i) / 7) * left; flower(m, cos(a) * r, 0.9f + 0.12f * sin(t * 0.08f + i * 2), sin(a) * r, cos(a), 0.4f, sin(a), 0.75f * s * g, g, t * 0.03f + i, t * 0.012f, 1); }
    }
}
