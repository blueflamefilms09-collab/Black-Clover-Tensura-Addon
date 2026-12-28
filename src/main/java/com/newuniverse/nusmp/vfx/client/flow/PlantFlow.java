package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSoft.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Plant Magic, after Mimosa Vermillion: thick braided vines, big pink flowers with golden hearts, healing pollen. The flower at the end of the vine is a cannon. */
final class PlantFlow implements FlowTrio {
    private static final int STEM0 = 0xFF274A17, STEM1 = 0xFF86B848, LEAF0 = 0xFF2C6A20, LEAF1 = 0xFF9BD85A, DEEP = 0xFFD84A7C, PINK = 0xFFFFB0C6, PALE = 0xFFFFF0F2, HEART0 = 0xFFD8901C, HEART1 = 0xFFFFE88A, GOLD = 0xFFFFE070;

    /** A leaf or petal from its foot along d, its face to n, cupped along the middle and curled up at the tip. 6 faces. */
    private static void blade(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float nx, float ny, float nz, float s, float wide, float curl, int foot, int dark, int light) {
        if (s < 0.02f) return; float ux = ny * dz - nz * dy, uy = nz * dx - nx * dz, uz = nx * dy - ny * dx, l = Math.max(1e-4f, len(ux, uy, uz)); ux /= l; uy /= l; uz /= l;
        for (int v = 0; v < 4; v++) for (int u = -1; u <= 1; u++) {
            float f = v / 3f, w = u * s * wide * (v == 0 ? 0.14f : v == 1 ? 0.82f : v == 2 ? 1 : 0.10f), al = s * (f * (1 - 0.18f * curl * f)), up = s * (curl * f * f * 0.75f + (u == 0 ? 0 : 0.22f * wide)); int c = shade(dark, light, nx + ux * u * 0.55f - dx * curl * f, ny + uy * u * 0.55f - dy * curl * f, nz + uz * u * 0.55f - dz * curl * f);
            m.node(x + dx * al + ux * w + nx * up, y + dy * al + uy * w + ny * up, z + dz * al + uz * w + nz * up, 0.4f, 0.4f, v == 0 ? foot : v == 1 ? blend(foot, c, 0.65f) : c);
        }
        m.net(MOON, false, 3);
    }
    /** A flower that looks along n: two rings of petals round a golden heart; {@code open} 0 a bud .. 1 wide. {@code rich}: with a second ring and green leaves behind. */
    private static void flower(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float r, float open, float spin, boolean rich) {
        if (r < 0.03f) return; axes(nx, ny, nz); float ax = F[0], ay = F[1], az = F[2], bx = F[3], by = F[4], bz = F[5], cx = F[6], cy = F[7], cz = F[8];
        for (int ring = rich ? 0 : 1; ring < (rich ? 3 : 2); ring++) for (int i = 0, k = ring == 0 ? m.some(6, 4) : m.some(6, 5); i < k; i++) {
            float a = spin + (i + ring * 0.5f) * TAU / k, g = 0.16f + (ring == 0 ? 1.55f : ring == 1 ? 1.35f : 0.85f) * open, co = cos(g), si = sin(g), ox = bx * cos(a) + cx * sin(a), oy = by * cos(a) + cy * sin(a), oz = bz * cos(a) + cz * sin(a), s = r * (ring == 0 ? 1.12f : ring == 1 ? 1 : 0.68f);
            blade(m, x, y, z, ox * si + ax * co, oy * si + ay * co, oz * si + az * co, ax * si - ox * co, ay * si - oy * co, az * si - oz * co, s, ring == 0 ? 0.20f : 0.36f, ring == 0 ? -0.10f : 0.32f, ring == 0 ? LEAF0 : DEEP, ring == 0 ? LEAF0 : blend(DEEP, PINK, 0.35f), ring == 0 ? LEAF1 : ring == 1 ? PINK : PALE);
        }
        if (open > 0.25f) { float h = r * 0.24f * smooth((open - 0.25f) * 3); heap(m, x + ax * h * 0.6f, y + ay * h * 0.6f, z + az * h * 0.6f, h, 1, HEART0, HEART1, 2); }
    }
    /** A braid of vines through the middle line put into X, Y, Z (n points): {@code strands} stems wound round it, leaves on them. */
    private static void braid(MagicMesh m, float[] px, float[] py, float[] pz, int n, int strands, float wide, float half, float wind, float left, int leaves, float leaf) {
        strands = m.some(strands, 2);
        for (int c = 0; c < strands; c++) {
            for (int i = 0; i < n; i++) { int o = Math.max(0, i - 1), q = Math.min(n - 1, i + 1); axes(px[q] - px[o], py[q] - py[o], pz[q] - pz[o]); float f = i / (n - 1f), a = c * TAU / strands + f * wind, w = wide * (0.45f + 0.55f * sin(PI * Math.min(1, f * 1.15f))); X[i] = px[i] + (F[3] * cos(a) + F[6] * sin(a)) * w; Y[i] = py[i] + (F[4] * cos(a) + F[7] * sin(a)) * w; Z[i] = pz[i] + (F[5] * cos(a) + F[8] * sin(a)) * w; W[i] = half * (0.45f + 0.55f * smooth(f * 4)) * left; }
            stem(m, n, strands > 2 ? 5 : 4, STEM0, STEM1, 0, 0, 0);
        }
        for (int i = 0, k = m.some(leaves, 3); i < k; i++) { float f = (i + 0.6f) / k * (n - 1); int o = Math.min(n - 2, (int) f); f -= o; axes(px[o + 1] - px[o], py[o + 1] - py[o], pz[o + 1] - pz[o]); if (len(px[o + 1] - px[o], py[o + 1] - py[o], pz[o + 1] - pz[o]) < 0.01f) continue; float a = i * 2.4f, ux = F[3] * cos(a) + F[6] * sin(a), uy = F[4] * cos(a) + F[7] * sin(a), uz = F[5] * cos(a) + F[8] * sin(a), w = wide * 0.9f; blade(m, mix(px[o], px[o + 1], f) + ux * w, mix(py[o], py[o + 1], f) + uy * w, mix(pz[o], pz[o + 1], f) + uz * w, F[0] * 0.5f + ux * 0.86f, F[1] * 0.5f + uy * 0.86f, F[2] * 0.5f + uz * 0.86f, -F[0] * 0.86f + ux * 0.5f, -F[1] * 0.86f + uy * 0.5f, -F[2] * 0.86f + uz * 0.5f, leaf * (0.8f + 0.4f * rnd(i, 3)) * left, 0.27f, -0.25f, LEAF0, LEAF0, LEAF1); }
    }
    private static final float[] PX = new float[20], PY = new float[20], PZ = new float[20];
    /** Petals that fly off and rock down. */
    private static void petals(MagicMesh m, float x, float y, float z, float r, float e, int many, float size, float floor) { if (e <= 0 || e >= 1) return; for (int i = 0, n = m.some(many, many / 3); i < n; i++) { float d = r * (0.45f + 0.75f * rnd(i, 31)) * ease(e * 1.5f), a = i * 1.9f + e * 5, c = cos(a), s = sin(a), yy = Math.max(floor, y + way(i, n, 1) * d * 0.8f + 0.35f * r * e - 1.5f * r * e * e); blade(m, x + way(i, n, 0) * d, yy, z + way(i, n, 2) * d, c, 0.35f * s, s, -0.35f * s * c, 0.94f, -0.35f * s * s, size * (0.7f + 0.6f * rnd(i, 32)) * (1 - smooth((e - 0.7f) / 0.3f)), 0.36f, 0.4f, DEEP, blend(DEEP, PINK, 0.4f), i % 3 == 0 ? PALE : PINK); } }
    /** Pollen: small golden lights that float up. */
    private static void pollen(MagicMesh m, float x, float y, float z, float r, float high, int many, float size, float t, float on) { for (int i = 0, n = m.some(many, many / 3); i < n; i++) { float f = frac(t * 0.012f * (0.7f + 0.6f * rnd(i, 41)) + rnd(i, 42)), a = i * 2.4f + 0.4f * sin(t * 0.04f + i), q = r * (float) Math.sqrt(rnd(i, 43)); m.light(x + cos(a) * q, y + high * f, z + sin(a) * q, size * sin(PI * f), GOLD, 0.95f * on); } }

    /** Magic Cannon Flower: a braid of vines races at the target with a great bud at its head; the bud opens there and fires its golden light. */
    @Override public void cast(MagicMesh m, float t, float dur, float L, float p, int kind) {
        float arrive = 0.42f * dur, go = clamp(t / arrive), h = clamp((t - arrive) / (dur - arrive)), near = Math.max(0.3f * L, L - 0.95f * p), head = near * (go * (0.5f + 0.5f * go)), out = smooth((h - 0.60f) / 0.40f), tail = Math.max(Math.min(0.7f, 0.2f * L), head - 5.5f * p) + (near - 0.7f) * 0.85f * out, left = 1 - smooth((h - 0.80f) / 0.20f); int n = 18;
        if (head - tail > 0.15f && left > 0.03f) {
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), x = mix(tail, head, f), k = smooth(x / (0.9f * p)) * smooth((near - x) / (1.2f * p) + 0.15f); PX[i] = x; PY[i] = 0.42f * p * k * sin(x / p * 1.35f + 0.5f); PZ[i] = 0.34f * p * k * cos(x / p * 1.1f); }
            braid(m, PX, PY, PZ, n, 4, 0.13f * p, 0.085f * p, 10, left, 14, 0.42f * p);
            float y = PY[n - 1], z = PZ[n - 1], open = ease(h * 4.5f) * (1 - 0.6f * out), pump = h > 0 && h < 0.35f ? 0.10f * sin(h / 0.35f * PI) : 0;
            flower(m, head, y, z, 1, 0.06f, 0, p * (0.62f + 0.42f * open) * smooth(t / 3) * left, open, 0.4f + 0.02f * t, true);
            if (h > 0 && h < 0.55f) { float k = smooth(h * 9) * (1 - smooth((h - 0.30f) / 0.25f)); m.light(head + 0.35f * p, y, z, p * (0.8f + pump * 3), GOLD, k); for (int o = 0; o < 2; o++) { for (int i = 0; i < 6; i++) { float f = i / 5f; m.point(head + 0.2f * p + 2.1f * p * f, y * (1 - f), z * (1 - f), p * (o == 0 ? 0.34f : 0.15f) * k * (1 - 0.5f * f * f), alpha(o == 0 ? 0xFFFFC23C : 0xFFFFFDE8, k * (1 - 0.6f * f))); } m.ribbon(SOFT, o == 1, 0, 0.5f); } }
        }
        if (h > 0) { petals(m, L, 0, 0, 1.6f * p, h, 22, 0.27f * p, -0.95f * p); pollen(m, L, -0.8f * p, 0, 1.1f * p, 1.9f * p, 14, 0.15f * p, t, smooth(h * 5) * (1 - smooth((h - 0.7f) / 0.3f))); ripple(m, L, 0, 0, 1, 0, 0, 1.5f * p, h * 2.2f, GOLD); }
    }

    /** Princess-Healing Flower Paradise: vines run along the rim and arch up, flowers of every size open on and between them, golden pollen rises. */
    @Override public void zone(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 9) / 8), s = 0.42f + 0.15f * r; if (left < 0.03f) return; int arcs = Math.max(3, Math.min(5, Math.round(2.6f + 0.38f * r)));
        for (int c = 0; c < arcs; c++) {
            float g = ease((t - c * 0.8f) / 9), a0 = c * TAU / arcs, wide = TAU / arcs * 1.08f; int n = Math.max(6, m.some(9, 6)); if (g < 0.05f) continue;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f) * g, a = a0 + wide * f, q = r * (0.97f + 0.05f * sin(f * 9)); PX[i] = cos(a) * q; PY[i] = (-0.10f + s * (0.75f + 0.20f * (c % 2)) * sin(PI * f)) * left; PZ[i] = sin(a) * q; }
            braid(m, PX, PY, PZ, n, 2, 0.09f * s, 0.10f * s, 7, left, 7, 0.44f * s);
            float am = a0 + wide * 0.5f, o = ease((t - 7 - c) / 7) * left; flower(m, cos(am) * r * 1.0f, s * (0.78f + 0.20f * (c % 2)) * left, sin(am) * r * 1.0f, cos(am) * 0.35f, 0.94f, sin(am) * 0.35f, s * 0.86f * o, 0.35f + 0.65f * o, c, m.some(4, 1) > 2);
        }
        for (int i = 0, n = m.some(13, 5); i < n; i++) {                                                                // the bed: flowers on short stems, leaves at their feet
            float a = i * 2.39996f + 0.3f, q = r * (0.45f + 0.48f * (float) Math.sqrt(rnd(i, 1))), g = ease((t - 4 - 8 * rnd(i, 2)) / 7) * left, hi = s * (0.18f + 0.34f * rnd(i, 3)) * g, x = cos(a) * q, z = sin(a) * q, sway = 0.05f * s * sin(t * 0.07f + i); if (g < 0.05f) continue;
            if (m.some(4, 1) > 2) for (int k = 0; k < 3; k++) { X[k] = x + sway * k / 2; Y[k] = hi * k / 2 - 0.02f; Z[k] = z; W[k] = 0.028f * s; if (k == 2) stem(m, 3, 3, STEM0, STEM1, 0, 0, 0); }
            flower(m, x + sway, hi, z, 0.25f * cos(i * 1.7f), 1, 0.25f * sin(i * 1.7f), s * (0.34f + 0.16f * rnd(i, 4)) * g, g, i, false);
            for (int k = 0; k < 1; k++) { float b = i * 1.3f; blade(m, x, 0.02f, z, cos(b) * 0.9f, 0.42f, sin(b) * 0.9f, -cos(b) * 0.42f, 0.9f, -sin(b) * 0.42f, 0.46f * s * g, 0.25f, -0.2f, LEAF0, LEAF0, LEAF1); }
        }
        pollen(m, 0, 0.1f, 0, r * 0.95f, 1.5f + 0.25f * r, 26, 0.16f * s, t, smooth(t / 14) * left);
    }

    /** A giant flower opens out of the ground round the target: its petals stand up like a cup, close to a bud full of golden light, then fall open and come off. */
    @Override public void burst(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), foot = -0.95f * p, grow = ease(e / 0.16f), shut = smooth((e - 0.16f) / 0.20f) * (1 - smooth((e - 0.50f) / 0.10f)), wide = ease((e - 0.50f) / 0.16f), left = 1 - smooth((e - 0.72f) / 0.20f);
        if (left > 0.03f) for (int ring = 0; ring < 3; ring++) for (int i = 0, k = m.some(ring == 0 ? 8 : 7, 5); i < k; i++) {
            float a = (i + ring * 0.5f) * TAU / k + 0.2f, g = ring == 0 ? 1.42f : mix(mix(ring == 1 ? 0.62f : 0.42f, 0.10f, shut), ring == 1 ? 1.18f : 0.88f, wide), co = cos(g), si = sin(g), c = cos(a), s = sin(a), q = p * (ring == 0 ? 0.30f : 0.42f + 0.06f * (2 - ring)), l = p * (ring == 0 ? 1.45f : ring == 1 ? 1.75f : 1.55f) * grow * left;
            blade(m, c * q, foot + 0.02f * p, s * q, c * si, co, s * si, -c * co, si, -s * co, l, ring == 0 ? 0.20f : 0.30f, ring == 0 ? 0.12f : mix(0.30f + 0.30f * shut, 0.12f, wide), ring == 0 ? LEAF0 : DEEP, ring == 0 ? LEAF0 : blend(DEEP, PINK, 0.30f), ring == 0 ? LEAF1 : ring == 1 ? PINK : PALE);
        }
        for (int c = 0; c < 4; c++) { float a0 = c * TAU / 4 + 0.6f, g = ease((e - 0.02f * c) / 0.22f) * (1 - smooth((e - 0.74f) / 0.2f)); if (g < 0.05f) continue; int n = 10; for (int i = 0; i < n; i++) { float f = i / (n - 1f) * g, a = a0 + f * 2.2f, q = p * (1.25f - 0.15f * f); PX[i] = cos(a) * q; PY[i] = foot - 0.05f * p + p * 0.62f * f * f; PZ[i] = sin(a) * q; } braid(m, PX, PY, PZ, n, 2, 0.05f * p, 0.055f * p, 6, 1, 5, 0.30f * p); }
        float lit = smooth((e - 0.14f) / 0.2f) * (1 - smooth((e - 0.60f) / 0.14f)); m.light(0, 0.1f * p, 0, p * (1.1f + 0.9f * wide), GOLD, 0.75f * lit); pollen(m, 0, foot + 0.2f * p, 0, 1.2f * p, 2.6f * p, 24, 0.16f * p, t, smooth(e * 5) * (1 - smooth((e - 0.8f) / 0.2f)));
        petals(m, 0, 0.5f * p, 0, 2.0f * p, clamp((e - 0.54f) / 0.46f), 30, 0.32f * p, foot); if (e > 0.5f) ripple(m, 0, foot + 0.3f * p, 0, 0, 1, 0, 2.3f * p, (e - 0.5f) * 3, GOLD);
    }
    /** At a cast: a few small flowers open round the feet. */
    @Override public void armour(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 7) / 7), s = 0.30f + 0.10f * r;
        for (int i = 0, n = m.some(7, 4); i < n; i++) { float a = i * TAU / n + 0.4f, q = r * (0.80f + 0.18f * (i % 2)), g = ease((t - 0.8f * i) / 6) * left; if (g > 0.03f) flower(m, cos(a) * q, 0.05f + 0.10f * s * g, sin(a) * q, cos(a) * 0.35f, 0.94f, sin(a) * 0.35f, s * (i % 2 == 0 ? 1 : 0.75f) * g, g, i, false); }
        pollen(m, 0, 0.1f, 0, r, 1.5f, 9, 0.10f, t, smooth(t / 4) * left);
    }
}
