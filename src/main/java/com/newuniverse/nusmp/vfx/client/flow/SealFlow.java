package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Sealing Magic as flowing magic, after the same design as ArcaneSpellLayer + ArcaneSpellSealFx (which stay): gold seal circles, chains that close, a padlock, three circles that turn into a crystal. The target stands at 0,0,0; {@code p} 1 = as tall as a player. Ticks. */
final class SealFlow {
    private SealFlow() {}
    private static final int WHITE = 0xFFFFFFFF, DARK = 0xFF1C1008;
    /** The four colours of Sealing Magic, as SealTint: gold, blue (Secre's), blue with gold metal, blue with silver metal. Light, the glow behind it, palest light; metal in shade, metal in light, the glow of the metal, the bow of a lock. */
    private static final int[][] INKS = {{0xFFFFB646, 0xFFE07E1C, 0xFFFFE2A0, 0xFF7C4E1C, 0xFFF2C25A, 0xFFE07E1C, 0xFFF0E0BC}, {0xFF4A9CFF, 0xFF1F5CE8, 0xFFCDE8FF, 0xFF153A8C, 0xFF6CB4FF, 0xFF1F5CE8, 0xFFCDE8FF},
            {0xFF4A9CFF, 0xFF1F5CE8, 0xFFCDE8FF, 0xFF7C4E1C, 0xFFF2C25A, 0xFFE07E1C, 0xFFF0E0BC}, {0xFF4A9CFF, 0xFF1F5CE8, 0xFFCDE8FF, 0xFF5A6478, 0xFFF0F4FA, 0xFF8FB8E8, 0xFFF0F4FA}};
    static int GOLD, AMBER, CREAM, BRONZE, BRASS, RIM_GLOW, STEEL;
    static { ink(0); }
    /** The colours of what is drawn next. Render thread only. */
    static void ink(int look) { int[] c = INKS[look]; GOLD = c[0]; AMBER = c[1]; CREAM = c[2]; BRONZE = c[3]; BRASS = c[4]; RIM_GLOW = c[5]; STEEL = c[6]; }
    private static final float[] B = new float[9];

    // ------------------------------------------------------------------ Seal, Grand Seal, Sealing Chains
    /** As SEAL_CHAINS: a seal circle under the target, chains round it, a rune band at the chest, a padlock. New, after Revchi's binding in the anime: four chains shoot out of the circle, wind tightly round the body and pull taut to the ground; the padlock snaps shut and jerks them tight. */
    static void chains(MagicMesh m, float t, float dur, float p) {
        if (t < 0 || t >= dur) return;
        float snap = 18, h = t - snap, end = smooth((t - dur + 11) / 11), left = 1 - end, kick = h < 0 ? 0 : clamp(1 - h / 9), tight = h < 0 ? 0 : ease(h / 2.5f), mid = 0.95f * p;
        m.sign(SOFT, true, 0, 0.03f, 0, 0, 1, 0, 2.2f * p, 0, alpha(AMBER, 0.30f * smooth(t / 6) * left));
        m.sigil(SIGIL_SEAL, 0, 0.06f, 0, 0, 1, 0, 1.9f * p, t * 0.02f, 0.02f, clamp(t / 10), end, GOLD, alpha(CREAM, 0.95f));
        for (int i = 0; i < 4; i++) chain(m, i, t, h, tight, left, p, mid);
        // the rune band closes in with them
        float bandR = p * mix(1.18f, 0.98f, tight) * (1 + 0.15f * end), y = mid + 0.10f * p + 0.03f * p * sin(t * 0.08f);
        TimeFlow.strip(m, 0, RUNES_SEAL, true, 16, GOLD, AMBER, 0, y, 0, 0.10f * sin(t * 0.04f), 1, 0.10f * cos(t * 0.04f), bandR, bandR, 0, -t * 0.045f, Math.max(0.03f, smooth((t - 2) / 9)), 0.15f * p, 36, 0, 0.45f * left, 0.35f * kick);
        // the lock hangs in front of the chest, on the side you see
        float ex = m.eye(0), ez = m.eye(2), l = Math.max(0.01f, len(ex, 0, ez)), out = mix(1.05f, 0.74f, tight) * p, in = ease((t - 9) / 6), swing = 0.16f * sin(t * 0.55f) * (kick + 0.12f);
        if (t > 9 && end < 0.35f) { float x = ex / l * out, z = ez / l * out, ly = mid - 0.22f * p + 1.2f * p * (1 - in); lock(m, x, ly, z, 0.21f * p * (1 + 0.15f * kick), swing, h < 0 ? 1 : 1 - ease(h / 1.5f), smooth((t - 9) / 3), 0.35f + 0.65f * kick + 0.15f * sin(t * 0.25f)); m.halo(x, ly, z, 0.3f, 0.6f * p, alpha(AMBER, 0.3f * in + 0.4f * kick)); }
        if (h >= 0 && h < 11) {
            float e = h / 11; ripple(m, 0, 0.08f, 0, 2.6f * p, e, GOLD); m.light(ex / l * out, mid - 0.2f * p, ez / l * out, 1.0f * p * kick, GOLD, 0.8f * kick);
            sparks(m, ex / l * out, mid, ez / l * out, p, e, 18, 51);
        }
        for (int i = 0, n = m.some(14, 5); i < n; i++) { float k = frac(t * 0.022f + rnd(i, 1)), a = i * 2.4f + t * 0.02f, r = (0.5f + 0.9f * rnd(i, 2)) * p; m.streak(SPARK, true, cos(a) * r, 0.1f + 2.2f * p * k, sin(a) * r, 0, 0.16f, 0, 0.05f, alpha(AMBER, 0.4f * left * (1 - k)), alpha(CREAM, left * smooth(k * 6) * smooth((1 - k) * 4))); }
        if (end > 0) { float e = end; sparks(m, 0, mid, 0, p * 1.2f, e, 40, 77); m.light(0, mid, 0, 1.8f * p * (1 - e), GOLD, 0.8f * (1 - e)); }
    }

    /** The same shape worn as a ward (Sealing Barrier): the circle, a low band of runes and three chains that turn wide round the one inside. Nothing hangs at the height of the eyes, and nothing binds them. */
    static void ward(MagicMesh m, float t, float dur, float p) {
        if (t < 0 || t >= dur) return;
        float end = smooth((t - dur + 11) / 11), left = 1 - end, r = 0.88f * p;
        m.sign(SOFT, true, 0, 0.03f, 0, 0, 1, 0, 1.3f * p, 0, alpha(AMBER, 0.22f * smooth(t / 6) * left));
        m.sigil(SIGIL_SEAL, 0, 0.06f, 0, 0, 1, 0, 1.15f * p, t * 0.012f, 0.02f, clamp(t / 10), end, GOLD, alpha(CREAM, 0.9f));
        for (int i = 0; i < 3; i++) {
            float dir = i == 1 ? -1 : 1, lean = 0.10f, yaw = i * 2.1f + t * 0.006f, open = ease((t - 2 - 2 * i) / 12) * left; if (open < 0.03f) continue;
            float nx = sin(lean) * cos(yaw), nz = sin(lean) * sin(yaw), ny = cos(lean), y = i == 0 ? 0.42f : i == 1 ? 0.95f : 2.45f, q = r * (i == 1 ? 1 : 0.94f), turn = dir * t * 0.022f + i;
            if (m.some(100, 30) < 60) { TimeFlow.strip(m, 0, CHAIN, false, 6, GOLD, AMBER, 0, y, 0, nx, ny, nz, q, q, 0, turn, open, 0.10f, 24, 0, left, 0); continue; }      // far away: flat
            int n = Math.round(TAU * q / 0.355f) / 2 * 2;                                // an even number, so that the ends hook into each other
            for (int k = 0; k < n * open; k++) {
                axes(nx, ny, nz); float a = turn + TAU * k / n, c = cos(a), s = sin(a), run = clamp(1 - 9 * Math.abs(frac(k / (float) n - t * 0.02f) - 0.5f));
                link(m, (F[3] * c + F[6] * s) * q, y + (F[4] * c + F[7] * s) * q, (F[5] * c + F[8] * s) * q, F[6] * c - F[3] * s, F[7] * c - F[4] * s, F[8] * c - F[5] * s, k % 2 == 1, 0.226f, 0.115f, 0.030f, 0.8f * run, left);
            }
        }
        TimeFlow.strip(m, 0, RUNES_SEAL, true, 16, GOLD, AMBER, 0, 0.62f, 0, 0, 1, 0, 1.04f * p, 1.04f * p, 0, -t * 0.02f, Math.max(0.03f, smooth((t - 2) / 9)), 0.24f, 40, 0, 0.5f * left, 0);
        for (int i = 0, n = m.some(14, 5); i < n; i++) { float k = frac(t * 0.018f + rnd(i, 1)), a = i * 2.4f, d = p * (0.75f + 0.35f * rnd(i, 2)); m.streak(SPARK, true, cos(a) * d, 0.1f + 2.4f * k, sin(a) * d, 0, 0.16f, 0, 0.05f, alpha(AMBER, 0.4f * left * (1 - k)), alpha(CREAM, left * smooth(k * 6) * smooth((1 - k) * 4))); }
    }

    /** One chain: out of its seal, across the air, one and a half times round the body, each at its own height and slant. */
    private static void chain(MagicMesh m, int i, float t, float h, float tight, float left, float p, float mid) {
        float side = i % 2 == 0 ? 1 : -1, a0 = 0.7f + TAU * i / 4, sy = 0.05f, dist = 1.62f * p, sx = cos(a0) * dist, sz = sin(a0) * dist, go = smooth((t - 5 - 0.9f * i) / 8);
        if (t > 3 + i && t < 14 + i) m.light(sx, sy + 0.1f, sz, 0.5f * p * clamp(1 - Math.abs(t - 7 - i) / 5), GOLD, 0.7f);
        if (go <= 0.02f) return;
        int n = 52, last = Math.max(2, Math.round(n * go)); float r = p * mix(0.78f, 0.58f, tight) * (1 + 0.04f * sin(t * 0.3f + i) * (1 - tight)), base = p * (0.58f + 0.21f * i), slant = p * 0.06f * side, length = 0; float sag = 0.14f * p * (1 - tight), shake = h >= 0 ? 0.05f * p * clamp(1 - h / 7) : 0;
        for (int q = 0; q <= n; q++) {
            float f = q / (float) n * go, x, y, z;
            if (f < 0.3f) { float g = f / 0.3f, s = smooth(g), tx = cos(a0 + side * 1.35f) * r, tz = sin(a0 + side * 1.35f) * r; x = mix(sx, tx, g); z = mix(sz, tz, g); y = mix(sy, base, g) - sag * 4 * g * (1 - g) + shake * sin(q * 2.1f + t * 4) * 4 * g * (1 - g); }
            else { float g = (f - 0.3f) / 0.7f, a = a0 + side * (1.35f + TAU * 1.02f * g); x = cos(a) * r; z = sin(a) * r; y = base + slant * sin(a + i) + 0.04f * p * (g - 0.3f); }
            if (q > 0) length += len(x - LX, y - LY, z - LZ); LX = x; LY = y; LZ = z; P[q * 3] = x; P[q * 3 + 1] = y; P[q * 3 + 2] = z;
        }
        float half = 0.062f * p, run = frac(t * 0.045f + i * 0.25f), flash = h >= 0 ? clamp(1 - h / 9) : 0;
        for (int q = 0; q <= n; q++) { float pulse = clamp(1 - Math.abs(q / (float) n - run * 1.2f) * 9); m.point(P[q * 3], P[q * 3 + 1], P[q * 3 + 2], half * 2.4f, alpha(AMBER, left * (0.10f + 0.40f * pulse + 0.45f * flash))); } m.ribbon(SOFT, true, 0, 0.5f);
        if (m.some(100, 30) < 60) { for (int q = 0; q <= n; q++) m.point(P[q * 3], P[q * 3 + 1], P[q * 3 + 2], half, alpha(GOLD, left)); m.ribbon(CHAIN, false, Math.round(length / (3 * half)), 0); }   // far away: flat
        else {
            float pitch = 0.215f * p, need = pitch * 0.5f, walked = 0; int k = 0;
            for (int q = 1; q <= n && k < 26; q++) {
                float ax = P[q * 3 - 3], ay = P[q * 3 - 2], az = P[q * 3 - 1], dx = P[q * 3] - ax, dy = P[q * 3 + 1] - ay, dz = P[q * 3 + 2] - az, l = len(dx, dy, dz); if (l < 1e-5f) continue;
                for (; walked + l >= need && k < 26; need += pitch, k++) { float f = (need - walked) / l; link(m, ax + dx * f, ay + dy * f, az + dz * f, dx / l, dy / l, dz / l, k % 2 == 1, 0.137f * p, 0.072f * p, 0.0185f * p, clamp(1 - Math.abs(need / length - run * 1.2f) * 9) * 0.8f + 0.5f * flash, left); }
                walked += l;
            }
        }
        if (go < 1) { m.streak(SPARK, true, LX, LY, LZ, 0, 0.01f, 0, 0.2f * p, WHITE, WHITE); m.light(LX, LY, LZ, 0.45f * p, GOLD, 0.9f); }
    }
    private static float LX, LY, LZ;
    private static final float[] P = new float[53 * 3];

    /** One link of solid metal: an oval bent from a square bar, lying flat or on its edge so that it hooks into its neighbours. Only the sides that face you are drawn: at most 16 faces. */
    private static final float[] LU = {1, 1, 0.62f, -0.62f, -1, -1, -0.62f, 0.62f}, LV = {-0.42f, 0.42f, 1, 1, 0.42f, -0.42f, -1, -1}, NU = {0.92f, 0.92f, 0.38f, -0.38f, -0.92f, -0.92f, -0.38f, 0.38f}, NV = {-0.38f, 0.38f, 0.92f, 0.92f, 0.38f, -0.38f, -0.92f, -0.92f}, E = new float[9];
    private static void link(MagicMesh m, float x, float y, float z, float tx, float ty, float tz, boolean edge, float half, float wide, float bar, float hot, float left) {
        float ax = tz, ay = 0, az = -tx, l = len(ax, ay, az); if (l < 0.05f) { ax = 1; az = 0; l = 1; } ax /= l; az /= l;
        float bx = ty * az - tz * ay, by = tz * ax - tx * az, bz = tx * ay - ty * ax;
        E[0] = tx; E[1] = ty; E[2] = tz; E[3] = edge ? bx : ax; E[4] = edge ? by : ay; E[5] = edge ? bz : az; E[6] = edge ? -ax : bx; E[7] = edge ? -ay : by; E[8] = edge ? -az : bz;
        for (int i = 0; i < 8; i++) {
            int j = (i + 1) % 8; float ou = NU[i] + NU[j], ov = NV[i] + NV[j], o = (float) Math.sqrt(ou * ou + ov * ov); ou /= o; ov /= o;
            float cu = (LU[i] + LU[j]) * 0.5f * half, cv = (LV[i] + LV[j]) * 0.5f * wide, ex = m.eye(0) - x - E[0] * cu - E[3] * cv, ey = m.eye(1) - y - E[1] * cu - E[4] * cv, ez = m.eye(2) - z - E[2] * cu - E[5] * cv;
            float so = (E[0] * ou + E[3] * ov) * ex + (E[1] * ou + E[4] * ov) * ey + (E[2] * ou + E[5] * ov) * ez >= 0 ? 1 : -1, sz = E[6] * ex + E[7] * ey + E[8] * ez >= 0 ? 1 : -1;
            for (int f = 0; f < 2; f++) {
                float nx = f == 0 ? (E[0] * ou + E[3] * ov) * so : E[6] * sz, ny = f == 0 ? (E[1] * ou + E[4] * ov) * so : E[7] * sz, nz = f == 0 ? (E[2] * ou + E[5] * ov) * so : E[8] * sz;
                int c = alpha(blend(shade(BRONZE, BRASS, nx, ny, nz), CREAM, clamp(hot + (f == 0 && so > 0 ? 0.18f : 0))), left);
                for (int k = 0; k < 4; k++) { int g = k < 2 ? i : j; float d = k % 2 == 0 ? -bar : bar, n = f == 0 ? so * bar : d, w = f == 0 ? d : sz * bar, u = LU[g] * half + NU[g] * n, v = LV[g] * wide + NV[g] * n; m.node(x + E[0] * u + E[3] * v + E[6] * w, y + E[1] * u + E[4] * v + E[7] * w, z + E[2] * u + E[5] * v + E[8] * w, 0.4f, 0.4f, c); }
                m.net(MOON, false, 2);
            }
        }
    }

    /** A clean thin ring that runs out: no ragged edge. */
    private static void ripple(MagicMesh m, float x, float y, float z, float r, float open, int argb) { float o = ease(open) * r, w = 0.10f * r * (1 - 0.5f * open); m.ring(0, Math.max(0.01f, o - w), alpha(argb, 0)); m.ring(0, o, alpha(argb, 0.9f * (1 - open))); m.ring(0, o + 0.35f * w, alpha(argb, 0)); TimeFlow.plain(m, true, x, y, z, 0, 1, 0, 48, EVEN); }

    /** Sparks of gold that spring from a point and fall. */
    private static void sparks(MagicMesh m, float x, float y, float z, float p, float e, int many, int salt) {
        for (int i = 0, n = m.some(many, many / 3); i < n && e < 1; i++) { float u = 1 - 2 * (i + 0.5f) / n, a = i * 2.39996f, s = (float) Math.sqrt(1 - u * u), d = p * (0.5f + 1.3f * rnd(i, salt)) * ease(e), dx = cos(a) * s, dz = sin(a) * s, fall = 1.1f * p * e * e, py = Math.max(0.05f, y + u * d + 0.3f * p * e - fall); m.streak(SPARK, true, x + dx * d, py, z + dz * d, dx * 0.22f * p, (u * 0.2f - 0.4f * e) * p, dz * 0.22f * p, 0.075f * p, alpha(AMBER, 1 - e), alpha(i % 3 == 0 ? WHITE : GOLD, 1 - e * e)); }
    }

    // ------------------------------------------------------------------ the padlock
    /** A solid padlock that faces you, leaning by {@code swing}; {@code open} lifts its shackle and turns it aside. */
    static void lock(MagicMesh m, float x, float y, float z, float s, float swing, float open, float on, float glow) { lock(m, x, y, z, s, swing, open, on, glow, BRONZE, BRASS, CREAM, STEEL, GOLD); }
    static void lock(MagicMesh m, float x, float y, float z, float s, float swing, float open, float on, float glow, int dark, int light, int shine, int bow, int lamp) {
        float ex = m.eye(0) - x, ez = m.eye(2) - z, l = Math.max(0.01f, len(ex, 0, ez)), c = cos(swing), d = sin(swing); ex /= l; ez /= l;
        B[6] = ex; B[7] = 0; B[8] = ez; B[0] = ez * c; B[1] = d; B[2] = -ex * c; B[3] = -ez * d; B[4] = c; B[5] = ex * d;
        // the shackle: legs into the body, a round bow over them
        float up = s * (0.62f + 0.55f * open);
        for (int i = 0; i <= 12; i++) { float f = i / 12f, u, v; if (i <= 2) { u = -0.52f; v = -0.6f + 0.5f * i / 2f * 1.2f; } else if (i >= 10) { u = 0.52f; v = (open > 0.5f ? 0.05f : -0.6f + 0.6f * (12 - i) / 2f); if (open > 0.5f && i > 10) v -= 0.12f * (i - 10); } else { float g = PI * (i - 3) / 6f; u = -0.52f * cos(g); v = 0.02f + 0.62f * sin(g); } put(i, x, y, z, u * s, v * s + up, -0.02f * s); W[i] = 0.135f * s; }
        stem(m, 13, 8, alpha(dark, 1), bow, light, 0, 0);
        box(m, x, y, z, 0, 0, 0, 0.86f * s, 0.68f * s, 0.26f * s, dark, light); box(m, x, y, z, 0, 0, 0.03f * s, 0.74f * s, 0.56f * s, 0.28f * s, light, shine);
        for (int q = 0; q < 4; q++) box(m, x, y, z, (q % 2 == 0 ? -0.72f : 0.72f) * s, (q < 2 ? -0.54f : 0.54f) * s, 0.06f * s, 0.10f * s, 0.10f * s, 0.27f * s, dark, light);
        // the keyhole: a dark round and wedge, light in it
        for (int k = 0; k < 2; k++) { float f = 0.335f * s + 0.004f, w = k == 0 ? 1.45f : 1; int col = k == 0 ? dark : blend(DARK, lamp, clamp(glow)); for (int i = 0; i <= 12; i++) { float a = TAU * i / 12; node(m, x, y, z, 0, 0.12f * s, f + 0.006f * k, col); node(m, x, y, z, cos(a) * 0.17f * s * w, 0.12f * s + sin(a) * 0.17f * s * w, f + 0.006f * k, col); } m.net(MOON, false, 2); node(m, x, y, z, -0.07f * s * w, 0.10f * s, f + 0.006f * k, col); node(m, x, y, z, 0.07f * s * w, 0.10f * s, f + 0.006f * k, col); node(m, x, y, z, -0.14f * s * w, -0.32f * s * (0.9f + 0.1f * w), f + 0.006f * k, col); node(m, x, y, z, 0.14f * s * w, -0.32f * s * (0.9f + 0.1f * w), f + 0.006f * k, col); m.net(MOON, false, 2); }
        m.sprite(SOFT, true, x + ex * 0.4f * s, y, z + ez * 0.4f * s, 0.55f * s, 0, alpha(lamp, 0.55f * glow));
    }
    private static void put(int i, float x, float y, float z, float u, float v, float w) { X[i] = x + B[0] * u + B[3] * v + B[6] * w; Y[i] = y + B[1] * u + B[4] * v + B[7] * w; Z[i] = z + B[2] * u + B[5] * v + B[8] * w; }
    private static void node(MagicMesh m, float x, float y, float z, float u, float v, float w, int c) { m.node(x + B[0] * u + B[3] * v + B[6] * w, y + B[1] * u + B[4] * v + B[7] * w, z + B[2] * u + B[5] * v + B[8] * w, 0.4f, 0.4f, c); }
    private static void box(MagicMesh m, float x, float y, float z, float cu, float cv, float cw, float hu, float hv, float hw, int dark, int light) {
        for (int f = 0; f < 6; f++) {
            int ax = f / 2; float g = f % 2 == 0 ? 1 : -1; if (ax == 2 && g < 0) continue;
            int col = shade(dark, light, B[ax * 3] * g + B[6] * 0.35f, B[ax * 3 + 1] * g, B[ax * 3 + 2] * g + B[8] * 0.35f);
            for (int k = 0; k < 4; k++) { float a = (k & 1) * 2 - 1, b = (k >> 1) * 2 - 1; node(m, x, y, z, cu + hu * (ax == 0 ? g : a), cv + hv * (ax == 1 ? g : ax == 0 ? a : b), cw + hw * (ax == 2 ? g : b), ax == 2 ? blend(col, light, 0.25f + 0.25f * b) : col); }
            m.net(MOON, false, 2);
        }
    }

    // ------------------------------------------------------------------ Trinity Seal
    /** As SEAL_TRINITY: three seal circles rise round the target, turn, come together and crystallise; clean rings run out, crystals fly. New: light runs between the circles while they charge, the crystal is a real see-through body that breaks. */
    static void trinity(MagicMesh m, float t, float dur, float p) {
        if (t < 0 || t >= dur) return;
        float hit = 24, h = t - hit, rise = ease(t / 8), conv = clamp((t - 10) / 13.5f), end = smooth((t - dur + 7) / 7), left = 1 - end, mid = 1.0f * p; conv = conv * conv * conv;
        float gone = h < 0 ? 1 : 1 - clamp(h / 2);
        if (gone > 0) {
            float r = mix(2.35f, 0.10f, conv) * p, spin = 0.5f + t * 0.03f + 2.2f * conv, y = mix(-0.6f, 1.25f, rise) * p * (1 - 0.2f * conv);
            for (int k = 0; k < 3; k++) {
                float a = spin + TAU * k / 3, x = cos(a) * r, z = sin(a) * r, nx = -cos(a), nz = -sin(a), half = mix(1.18f, 0.95f, conv) * p;
                m.sigil(SIGIL_SEAL, x, y, z, nx, 0.05f, nz, half, (k % 2 == 0 ? 1 : -1) * t * (0.03f + 0.10f * conv), 0.10f * p * (1 - 0.6f * conv), clamp((t - 1 - k) / 7), 0, alpha(k == 1 ? CREAM : GOLD, gone), alpha(k == 1 ? GOLD : CREAM, gone));
                m.halo(x, y, z, 0.4f, half * 1.3f, alpha(AMBER, 0.38f * rise * gone));
                float on = span(t, 6, 9, 22, 24), b = spin + TAU * (k + 1) / 3;              // light from seal to seal and into the middle
                for (int o = 0; o < 2 && on > 0; o++) { for (int q = 0; q <= 8; q++) { float f = q / 8f, bow = 1 + 0.12f * sin(PI * f); m.point(mix(x, cos(b) * r, f) * bow, y + 0.06f * p * sin(f * 9 + t * 0.9f + k), mix(z, sin(b) * r, f) * bow, (o == 0 ? 0.20f : 0.05f) * p, alpha(o == 0 ? AMBER : CREAM, on * (o == 0 ? 0.4f : 1))); } m.ribbon(o == 0 ? SOFT : RIBBON, true, o == 0 ? 0 : 2, o == 0 ? 0.5f : -t * 0.2f); }
                if (on > 0) { m.streak(RIBBON, true, x, y, z, -x * 0.96f, mid - y, -z * 0.96f, 0.10f * p, alpha(GOLD, 0.9f * on), alpha(CREAM, 0.6f * on)); m.streak(FLAME, true, x, y, z, -x * 0.96f, mid - y, -z * 0.96f, 0.30f * p, alpha(AMBER, 0.5f * on), alpha(GOLD, 0.35f * on)); }
            }
            for (int i = 0, n = m.some(44, 16); i < n; i++) { float k = frac(t * (0.045f + 0.05f * conv) + rnd(i, 1)), o = 1 - k, a = i * 2.4f + 1.4f * k, d = 3.0f * p * o, yy = mid + (rnd(i, 2) - 0.4f) * 2.6f * p * o, on = smooth(t / 6) * smooth(k * 5) * gone; m.streak(SPARK, true, cos(a) * d, yy, sin(a) * d, cos(a) * 0.4f * p, (yy - mid) * 0.12f, sin(a) * 0.4f * p, 0.06f * p, alpha(CREAM, on), alpha(AMBER, 0.2f * on)); }
            m.light(0, mid, 0, (0.4f + 1.0f * conv) * p, GOLD, 0.3f * smooth(t / 8) + 0.6f * conv);
        }
        float side = 1.95f * p, shut = 1 - smooth((t - dur + 7) / 1.5f);
        for (int k = 0; k < 3; k++) { float in = ease((t - 12 - 3 * k) / 6); if (in > 0 && shut > 0) for (int d = -1; d <= 1; d += 2) wall(m, k, d, side, (1 - in) * 1.5f * p, in * shut, h < 0 ? 0 : clamp(1 - h / 9), t); }
        if (h < 0) return;
        float e = clamp(h / 9), burst = smooth((t - dur + 7) / 1.5f), flash = (1 - e) * (1 - e);
        TimeFlow.strip(m, 0, RUNES_SEAL, true, 16, GOLD, AMBER, 0, side * 0.5f, 0, 0, 1, 0, 1.52f * p, 1.52f * p, 0, -t * 0.05f, 1, 0.13f * p, 40, 0, 0.7f * (1 - burst) * smooth(h / 3), 0.3f * flash);
        m.light(0, mid, 0, 3.0f * p * flash, GOLD, flash);
        if (h < 11) { float w = h / 11; ripple(m, 0, 0.07f, 0, 3.2f * p, w, GOLD); sparks(m, 0, mid, 0, 1.7f * p, w, 26, 91); }
        if (burst > 0) {
            float b = clamp((t - dur + 7) / 7); m.light(0, mid, 0, 2.2f * p * (1 - b), CREAM, 1 - b);
            for (int i = 0, n = m.some(34, 14); i < n; i++) { float a = i * 2.39996f, u = (i + 0.5f) / n, d = p * (0.7f + 1.7f * ease(b) * (0.5f + 0.7f * rnd(i, 61))), y = Math.max(0.05f, 2.6f * p * u + 0.4f * p * b - 2.2f * p * b * b * (0.4f + 0.6f * rnd(i, 62))), s = i + b * 7 * (0.5f + rnd(i, 63)), k = p * (0.16f + 0.2f * rnd(i, 64)); piece(m, cos(a) * d, y, sin(a) * d, s, k, i % 3 == 0 ? CREAM : GOLD, 1 - b * b); }
        }
    }

    /** One of the six walls of the clear box: each seal shuts one pair (left and right, front and back, floor and lid). Glass that is thin in the middle, bright edges, a glint that wanders. */
    private static void wall(MagicMesh m, int pair, int d, float side, float away, float on, float flash, float t) {
        float half = side * 0.5f, off = d * (half + away), nx = pair == 0 ? d : 0, ny = pair == 2 ? d : 0, nz = pair == 1 ? d : 0;
        float ux = pair == 0 ? 0 : half, uz = pair == 0 ? half : 0, vy = pair == 2 ? 0 : half, vz = pair == 2 ? half : 0;
        float cx = pair == 0 ? off : 0, cy = half + 0.03f + (pair == 2 ? off : 0), cz = pair == 1 ? off : 0; if (cy < 0.03f) cy = 0.03f;
        float ex = m.eye(0) - cx, ey = m.eye(1) - cy, ez = m.eye(2) - cz, see = Math.abs(nx * ex + ny * ey + nz * ez) / Math.max(0.01f, len(ex, ey, ez));
        for (int a = 0; a < 5; a++) for (int b = 0; b < 5; b++) { float u = a * 0.5f - 1, v = b * 0.5f - 1, rim = Math.max(Math.abs(u), Math.abs(v)); m.node(cx + ux * u, cy + vy * v, cz + uz * u + vz * v, 0.5f, 0.5f, alpha(blend(GOLD, CREAM, 0.35f + 0.4f * flash + 0.15f * (pair == 2 ? 1 : pair)), on * (0.07f + 0.10f * (1 - see) + 0.20f * rim * rim * rim + 0.30f * flash))); }
        m.net(SOFT, false, 5);
        for (int k = 0; k < 4; k++) {
            float u0 = k < 2 ? -1 : k == 2 ? 1 : -1, v0 = k == 0 ? -1 : k == 1 ? 1 : -1, x = cx + ux * u0, y = cy + vy * v0, z = cz + uz * u0 + vz * v0, dx = k < 2 ? 2 * ux : 0, dy = k < 2 ? 0 : 2 * vy, dz = k < 2 ? 2 * uz : 2 * vz;
            for (int pass = 0; pass < 2; pass++) { for (int q = 0; q < 2; q++) m.point(x + dx * q, y + dy * q, z + dz * q, side * (pass == 0 ? 0.050f : 0.011f), alpha(pass == 0 ? AMBER : CREAM, pass == 0 ? 0.40f * on : on)); m.ribbon(pass == 0 ? SOFT : RIBBON, true, 0, 0.5f); }
        }
        if (pair < 2) { float g = frac(t * 0.03f + pair * 0.4f + d * 0.2f) * 2.6f - 1.3f; for (int b = 0; b < 2; b++) for (int a = 0; a < 3; a++) { float v = b * 1.8f - 0.9f, u = Math.max(-1, Math.min(1, g + (a - 1) * 0.16f + v * 0.25f)); m.node(cx + ux * u, cy + vy * v, cz + uz * u, 0.5f, 0.5f, alpha(WHITE, a == 1 ? 0.30f * on : 0)); } m.net(SOFT, true, 3); }
    }
    /** A splinter of it: a flat three-cornered piece that flashes when it turns. */
    private static void piece(MagicMesh m, float x, float y, float z, float spin, float size, int argb, float left) {
        axes(cos(spin), 0.6f * sin(spin * 0.7f), sin(spin)); float flash = 0.4f + 0.6f * Math.abs(sin(spin * 1.4f));
        for (int k = 0; k < 4; k++) { float g = spin * 0.6f + TAU * Math.min(k, 2) / 3 + (k == 1 ? 0.5f : 0), c = cos(g) * size, d = sin(g) * size; m.node(x + F[3] * c + F[6] * d, y + F[4] * c + F[7] * d, z + F[5] * c + F[8] * d, 0.5f, 0.5f, alpha(k == 0 ? CREAM : argb, left * (k == 0 ? 0.45f + 0.5f * flash : 0.35f + 0.2f * flash))); }
        m.net(SOFT, false, 2);
        for (int k = 0; k < 4; k++) { float g = spin * 0.6f + TAU * (k % 3) / 3 + (k == 1 ? 0.5f : 0), c = cos(g) * size, d = sin(g) * size; m.point(x + F[3] * c + F[6] * d, y + F[4] * c + F[7] * d, z + F[5] * c + F[8] * d, 0.014f + 0.03f * size, alpha(blend(GOLD, CREAM, flash), left)); }
        m.ribbon(RIBBON, false, 0, 0.5f);
    }
}
