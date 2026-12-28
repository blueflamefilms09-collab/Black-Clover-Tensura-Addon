package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowWet.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** World Tree Magic, Vangeance's: ancient wood with green light that runs in it, roots that hold and drink, and whole trees that come up out of the ground log by log, built of the same cubes as the world they stand in. */
final class WorldTreeFlow implements FlowTrio {
    private static final int BARKD = 0xFF3A2413, BARK = 0xFFB08858, SAP = 0xFF3CE08A, PALE = 0xFFE4FFE8, LEAFD = 0xFF0E7A44, LEAF = 0xFF8CF5A0, GOLD = 0xFFF2FF9C;

    /** A leaf with a fold in its middle, from its stalk along d; {@code w} the way it lies across. */
    private static void leaf(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float wx, float wy, float wz, float l, float lit) {
        if (l < 0.015f) return; float a = l / Math.max(1e-4f, len(dx, dy, dz)), b = 0.34f * l / Math.max(1e-4f, len(wx, wy, wz)), nx = dy * wz - dz * wy, ny = dz * wx - dx * wz, nz = dx * wy - dy * wx, k = Math.max(1e-4f, len(nx, ny, nz)); if (ny < 0) k = -k; nx /= k; ny /= k; nz /= k; dx *= a; dy *= a; dz *= a; wx *= b; wy *= b; wz *= b; float ux = wx / b, uy = wy / b, uz = wz / b, f = 0.12f * l;
        for (int s = -1; s <= 1; s += 2) { int c = blend(shade(LEAFD, LEAF, nx + 0.6f * s * ux, ny + 0.6f * s * uy, nz + 0.6f * s * uz), GOLD, lit * (s > 0 ? 0.55f : 0.25f)) | 0xFF000000; m.node(x, y, z, 0.4f, 0.4f, c); m.node(x + dx * 0.45f + wx * s, y + dy * 0.45f + wy * s, z + dz * 0.45f + wz * s, 0.4f, 0.4f, c); m.node(x + dx * 0.5f + nx * f, y + dy * 0.5f + ny * f, z + dz * 0.5f + nz * f, 0.4f, 0.4f, blend(c, PALE, 0.35f)); m.node(x + dx, y + dy, z + dz, 0.4f, 0.4f, blend(c, PALE, 0.2f)); m.net(MOON, false, 2); }
    }
    /** A tuft of leaves that stands round a point, its middle along d. */
    private static void tuft(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float l, int n, int salt, float lit) {
        if (l < 0.03f) return; axes(dx, dy, dz); float a0 = F[0], a1 = F[1], a2 = F[2], b0 = F[3], b1 = F[4], b2 = F[5], c0 = F[6], c1 = F[7], c2 = F[8];
        for (int i = 0; i < n; i++) { float a = i * 2.4f + salt, up = 0.95f - 1.25f * (i + 0.5f) / n, o = (float) Math.sqrt(1 - up * up), c = cos(a) * o, d = sin(a) * o, ex = a0 * up + b0 * c + c0 * d, ey = a1 * up + b1 * c + c1 * d, ez = a2 * up + b2 * c + c2 * d; leaf(m, x + ex * 0.12f * l, y + ey * 0.12f * l, z + ez * 0.12f * l, ex, ey, ez, -b0 * sin(a) + c0 * cos(a), -b1 * sin(a) + c1 * cos(a), -b2 * sin(a) + c2 * cos(a), l * (0.8f + 0.4f * rnd(i, salt)), lit * rnd(i, salt + 2)); }
    }
    private static void wood(MagicMesh m, int n, int sides, float glow, float t) { stem(m, n, sides, BARKD, BARK, SAP, glow, t); }
    private static void motes(MagicMesh m, float x, float y, float z, float r, float high, int n, float t, float left) { for (int i = 0, k = m.some(n, n / 3); i < k; i++) { float f = frac(rnd(i, 8) + t * 0.017f * (0.7f + 0.6f * rnd(i, 9))), a = i * 2.4f + 1.2f * f, q = r * (float) Math.sqrt(rnd(i, 10)); m.sprite(SPARK, false, x + cos(a) * q, y + high * f, z + sin(a) * q, 0.05f * high * (0.6f + 0.7f * rnd(i, 11)), 0, alpha(i % 3 == 0 ? GOLD : i % 3 == 1 ? PALE : SAP, left * sin(PI * f))); } }

    /** Mistilteinn: three roots braid themselves into a lance and grow to the target; they wind round it, a crown of leaves opens over it, and its mana runs back along the wood to the caster. */
    @Override public void cast(MagicMesh m, float t, float dur, float L, float p, int kind) {
        float arrive = 0.42f * dur, go = clamp(t / arrive), h = clamp((t - arrive) / (dur - arrive)), x = L * go * (0.6f + 0.4f * go), gone = smooth((h - 0.70f) / 0.28f), glow = 0.35f + 0.65f * smooth(h * 4), foot = -0.95f * p; int n = m.some(20, 8);
        for (int k = 0; k < 3; k++) { for (int i = 0; i < n; i++) { float f = i / (n - 1f), at = x * f, a = at * 1.5f / p + k * TAU / 3 + 0.05f * t, q = 0.17f * p * smooth(at / p * 0.8f + 0.1f) * (1 - 0.75f * smooth((f - 0.8f) / 0.2f) * (h > 0 ? 0 : 1)); X[i] = at; Y[i] = cos(a) * q - 0.20f * p * sin(PI * f); Z[i] = sin(a) * q; W[i] = p * (0.105f - 0.045f * f) * smooth(at / p * 1.4f + 0.15f) * (1 - gone); } wood(m, n, 6, glow * (1 - gone), -t); }
        for (int i = 0, c = m.some(16, 5); i < c; i++) { float at = (i + 0.7f) / c * L; if (at > x - 0.3f * p) break; float a = i * 2.4f, g = ease((x - at) / (0.9f * p)) * (1 - gone), y = cos(a), z = sin(a); leaf(m, at, y * 0.22f * p - 0.20f * p * sin(PI * at / Math.max(0.1f, x)), z * 0.22f * p, 0.55f, y, z, 0, -z, y, 0.36f * p * g, rnd(i, 1)); }
        if (h < 0.12f) { point3(m, x - 0.15f * p, 0, 0, 0.85f * p * smooth(go * 5), 0, 0, 0.17f * p, 0.10f * p, 0.28f, 1, 6, t * 0.5f, BARKD, BARK, 1); m.halo(x + 0.35f * p, 0, 0, 0.2f * p, 0.7f * p, alpha(SAP, 0.55f)); m.streak(SOFT, false, x + 0.6f * p, 0, 0, -1.5f * p, 0, 0, 0.12f * p, alpha(SAP, 0), alpha(PALE, 0.7f)); }
        if (h <= 0) return; float w = ease(h * 3); m.light(L, 0, 0, 1.0f * p, SAP, clamp(1 - h * 5)); sparks(m, L, 0, 0, 1.5f * p, h * 1.8f, 12, 4, PALE, SAP);
        for (int k = 0; k < 3; k++) { int c = m.some(17, 8); for (int i = 0; i < c; i++) { float f = i / (c - 1f) * w, a = k * TAU / 3 + f * 5.0f, q = p * (0.80f - 0.12f * f); X[i] = L + cos(a) * q; Y[i] = foot + p * (0.05f + 1.75f * f) * (1 - 0.5f * gone); Z[i] = sin(a) * q; W[i] = p * (0.105f - 0.07f * i / (c - 1f)) * (1 - gone) * smooth(w * 4); } wood(m, c, 6, 0.8f * (1 - gone), t); }
        float b = ease((h - 0.20f) * 3) * (1 - gone); for (int k = 0; k < 6; k++) { float a = k * TAU / 6 + 0.3f, c = cos(a), d = sin(a); tuft(m, L + c * 0.58f * p, foot + 1.80f * p, d * 0.58f * p, c * 0.6f, 1, d * 0.6f, 0.46f * p * b, m.some(9, 4), k, 0.9f); }
        if (h > 0.15f) for (int i = 0; i < 9; i++) { float f = clamp((h - 0.15f - 0.05f * i) * 2.0f); if (f <= 0 || f >= 1) continue; float at = L * (1 - f); m.halo(at, 0.32f * p * sin(f * 9 + i) - 0.2f * p * sin(PI * f), 0.32f * p * cos(f * 9 + i), 0, 0.34f * p, alpha(SAP, 0.8f)); m.sprite(SPARK, false, at, 0.32f * p * sin(f * 9 + i) - 0.2f * p * sin(PI * f), 0.32f * p * cos(f * 9 + i), 0.24f * p, t * 0.2f, PALE); }
    }

    /** One block that jumps into its place: {@code g} 0..1. {@code kind} 0 log, 1 leaves, 2 root with green light in it. */
    private static void cube(MagicMesh m, float x, float y, float z, float half, float g, int kind, int salt, float lit) {
        if (g < 0.04f) return; float s = half * ease(g * 1.2f) * (g < 0.8f ? 1 : 1 + 0.12f * sin(PI * (g - 0.8f) / 0.2f)), k = 0.88f + 0.24f * rnd(salt, 5); int dark = kind == 1 ? LEAFD : BARKD, light = kind == 1 ? blend(LEAF, 0xFF4CC070, rnd(salt, 6)) : BARK;
        light = blend(0xFF000000, light, Math.min(1, k)); if (lit > 0.02f) { light = blend(light, kind == 1 ? GOLD : 0xFF7CFFB4, 0.85f * lit); dark = blend(dark, SAP, 0.85f * lit); }
        for (int f = 0; f < 6; f++) {
            int o = f / 2; float d = f % 2 == 0 ? 1 : -1, nx = o == 0 ? d : 0, ny = o == 1 ? d : 0, nz = o == 2 ? d : 0; if (f == 3 && y - s < 0.05f || nx * (m.eye(0) - x) + ny * (m.eye(1) - y) + nz * (m.eye(2) - z) < s) continue; int c = shade(dark, light, nx, ny, nz); boolean plain = m.some(100, 0) < 60;
            // bark: three strips with the grain; leaves: four patches, every one another green, one of them a gap
            int w = plain ? 1 : kind == 1 ? 2 : 3, h = plain || kind != 1 ? 1 : 2, gap = (int) (rnd(salt, f + 9) * 5); for (int i = 0; i < w; i++) for (int j = 0; j < h; j++) {
                float a0 = -1 + 2f * i / w, a1 = a0 + 2f / w, b0 = -1 + 2f * j / h, b1 = b0 + 2f / h; int q = plain ? c : kind == 1 ? i * 2 + j == gap ? blend(c, LEAFD, 0.75f) : blend(c, 0xFFE8FFC0, 0.22f * rnd(salt + i * 2 + j, f + 7)) : blend(c, i == 1 ? 0xFF000000 : 0xFFFFFFFF, i == 1 ? 0.16f : 0.05f);
                for (int e = 0; e < 4; e++) { float u = (e % 2 == 0 ? a0 : a1) * s, v = (e < 2 ? b0 : b1) * s; m.node(x + nx * s + (o == 0 ? 0 : u), y + ny * s + (o == 1 ? 0 : v), z + nz * s + (o == 0 ? u : o == 1 ? v : 0), 0.4f, 0.4f, q); } m.net(MOON, false, 2);
            }
        }
    }
    /** A tree of blocks {@code c} wide, {@code high} logs tall, with a crown {@code wide} blocks out; {@code g} 0..1 grown, from below to above. */
    private static void tree(MagicMesh m, float x, float foot, float z, float c, int high, float wide, float g, float t, int salt, float drink) {
        if (g < 0.02f) return; float half = c / 2, all = high + wide * 1.6f, now = g * (all + 2);
        for (int i = 0; i < high; i++) { float pulse = clamp(1 - Math.abs(frac(t / 24) * (high + 4) - i) * 0.6f) * drink; cube(m, x, foot + c * i + half, z, half * 0.98f, clamp(now - i), 0, salt + i, pulse); }
        for (int k = 0; k < 4; k++) { float a = k * TAU / 4, dx = Math.round(cos(a)), dz = Math.round(sin(a)); cube(m, x + dx * c, foot + half * 0.9f, z + dz * c, half * 0.9f, clamp(now - 0.6f), 0, salt + 40 + k, 0); if (high > 5) { cube(m, x + dx * c, foot + c * 1.5f, z + dz * c, half * 0.62f, clamp(now - 1.5f), 0, salt + 44 + k, 0); cube(m, x + dx * c, foot + c * (high - 1.6f), z + dz * c, half * 0.70f, clamp(now - high + 1), 0, salt + 48 + k, 0); } }     // feet and boughs
        int w = (int) Math.ceil(wide); boolean few = m.some(100, 0) < 60; for (int iy = -1; iy <= w; iy++) for (int ix = -w; ix <= w; ix++) for (int iz = -w; iz <= w; iz++) {
            float d = (float) Math.sqrt(ix * ix + iz * iz + iy * iy * 1.9f), edge = wide - 0.35f * rnd(ix * 7 + iz * 13 + iy * 31 + 200, salt); if (d > edge || d < edge - 1.15f) continue; if (few && (ix + iy + iz & 1) == 0) continue; int id = ix * 7 + iz * 13 + iy * 31 + 300;
            cube(m, x + ix * c, foot + c * (high + iy) + half + 0.03f * c * sin(t * 0.12f + ix + iz), z + iz * c, half * (few ? 1.25f : 0.98f), clamp(now - high - iy * 0.8f - d * 0.4f), 1, id, 0.45f * clamp(sin(t * 0.10f + ix * 0.9f + iz * 1.3f + iy) - 0.55f)); }
    }
    /** A root of blocks that runs out over the ground from the middle and dips in and out of it. */
    private static void root(MagicMesh m, float a, float from, float to, float foot, float c, float g, float t, int salt) {
        float x = cos(a) * from, z = sin(a) * from, q = from; int i = 0; while (q < to && i < 18) { float f = (q - from) / (to - from), s = c * (0.46f - 0.20f * f), y = foot + c * (0.20f + 0.42f * Math.abs(sin(i * 1.25f + salt))), b = a + 0.32f * sin(i * 0.9f + salt * 2); cube(m, cos(b) * q, y, sin(b) * q, s, clamp(g * 16 - i), 2, salt * 17 + i, clamp(1 - Math.abs(frac(t / 20 + salt * 0.13f) * 14 - (13 - i)) * 0.45f)); q += c * (0.66f - 0.24f * f); i++; }
    }

    /** World Tree Awakening: roots of blocks run out over the ground to the rim, a great tree goes up in the middle log by log and spreads its crown over the place, and green light climbs in the wood; at the end it goes back into the earth. */
    @Override public void zone(MagicMesh m, float t, float dur, float r) {
        float end = clamp((t - dur + 12) / 12), g = clamp(t / 22) * (1 - end); if (g <= 0) return; float c = 0.32f + 0.105f * r; int high = 5;
        tree(m, 0, 0, 0, c, high, 3.4f, g, t, 3, 1);
        for (int k = 0, n = m.some(8, 5); k < n; k++) root(m, k * TAU / n + 0.3f, 1.4f * c, r * 0.98f, 0, c, clamp(t / 16) * (1 - end), t, k + 1);
        motes(m, 0, 0.1f, 0, 0.9f * r, 1.5f + 0.7f * r, 26, t, g); for (int i = 0, n = m.some(26, 8); i < n && g > 0.8f; i++) { float f = frac(rnd(i, 1) + t * 0.014f), a = i * 2.4f + 2 * f, q = r * 0.8f * (float) Math.sqrt(rnd(i, 2)), b = t * 0.2f + i; leaf(m, cos(a) * q, (high + 0.5f) * c * (1 - f), sin(a) * q, cos(b), 0.5f * sin(b * 0.7f), sin(b), -sin(b), 0.4f, cos(b), 0.42f * c * smooth(f * 8) * (1 - smooth((f - 0.9f) / 0.1f)), rnd(i, 3)); }
    }

    /** Magic Tree Descent: the ground breaks, a young tree shoots up out of it block by block and throws its roots round; it stands, breathes out green light, and sinks. */
    @Override public void burst(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), end = smooth((e - 0.76f) / 0.24f), g = ease(e * 2.6f) * (1 - end), foot = -0.95f * p, c = 0.36f * p; m.light(0, foot + 0.3f * p, 0, 1.3f * p, SAP, clamp(1 - e * 4)); ripple(m, 0, foot + 0.05f * p, 0, 0, 1, 0, 2.6f * p, e * 1.8f, SAP);
        tree(m, 0, foot, 0, c, 5, 2.35f, g, t, 9, 1); for (int k = 0, n = m.some(7, 4); k < n; k++) root(m, k * TAU / n + 0.2f, 1.3f * c, 2.0f * p, foot, c, ease(e * 3.2f) * (1 - end), t, k + 2);
        for (int i = 0, n = m.some(14, 5); i < n; i++) { float a = i * 2.4f, v = 0.6f + 0.6f * rnd(i, 6), y = foot + p * (3.4f * v * e - 6.0f * e * e), q = p * (0.4f + 2.4f * v * e); if (y > foot) cube(m, cos(a) * q, y, sin(a) * q, 0.10f * p, 1, 0, i + 70, 0); }
        for (int i = 0, n = m.some(34, 10); i < n; i++) { float a = i * 2.4f + 1.2f * e, v = 0.5f + 0.7f * rnd(i, 3), q = p * (0.5f + 1.7f * v * ease(e * 1.3f)), y = foot + p * (1.4f + 1.6f * rnd(i, 4)) * (1 - 0.8f * e * e), b = e * 9 + i; leaf(m, cos(a) * q, Math.max(foot + 0.03f * p, y), sin(a) * q, cos(b), 0.6f * sin(b * 0.7f), sin(b), -sin(b), 0.5f, cos(b), 0.22f * p * smooth((e - 0.2f) * 7) * (1 - smooth((e - 0.80f) / 0.2f)), rnd(i, 5)); }
        motes(m, 0, foot, 0, 1.5f * p, 2.7f * p, 20, t, smooth(e * 4) * (1 - end));
    }
}
