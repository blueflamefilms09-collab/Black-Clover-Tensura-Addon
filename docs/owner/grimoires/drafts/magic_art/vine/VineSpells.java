package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Vine Magic: living green vines in pixel bark, braided and whipping, with broad leaves, curling tendrils, small flowers and a little lime light. */
final class VineSpells extends MagicArt {
    private static final String[] PAGES = {"attribute_bolt", "attribute_cut", "attribute_field", "attribute_domain", "attribute_guard", "vine_serpent", "vine_wall", "vine_swing",
        "strangling_bloom", "lash_barrage", "hooking_vine", "thrashing_vines", "vine_whirl", "sapping_vine", "creeping_overgrowth"};
    private static final int KIT = NAMES.length - 1;
    private static final PaintFigure DART = fig("dart"), HOOK = fig("hook"), HEAD = fig("serpent"), BLOOM = fig("bloom"), BUD = fig("bud");
    private static PaintFigure fig(String n) { return new PaintFigure("vine_" + n, KIT); }

    private static final int LIME = 0xFFB6FF5A, PALE = 0xFFF0FFC8, SAP = 0xFF9AF03C, PINK = 0xFFFF86B0, WHITE = 0xFFFFFFFF, SUN = 0xFFFFDC40, CORAL = 0xFFFF7468,
        THORN_D = 0xFF6A5024, THORN_L = 0xFFF2E4A8;
    /** the swatches of the sheet: left edge and size in pixels; all start at row 448 */
    private static final int BARK = 0, LEAF = 32, YOUNG = 64, PETAL = 96, MOSS = 112, SOIL = 144, SOLID = 192;

    /** the path of the vine being built */
    private static final float[] AX = new float[40], AY = new float[40], AZ = new float[40], AW = new float[40], Q = new float[20];
    private static final int[] C = new int[4];

    @Override String[] pages() { return PAGES; }

    // ------------------------------------------------------------------ faces from the sheet
    private static void v(int k, float x, float y, float z, float u, float w, int c) { Q[k * 5] = x; Q[k * 5 + 1] = y; Q[k * 5 + 2] = z; Q[k * 5 + 3] = u / 512f; Q[k * 5 + 4] = w / 512f; C[k] = c; }
    private static void emit(MagicMesh m) { m.face(KIT, false, Q, C); }
    private static int lit(int tone, float k) {
        return tone & 0xFF000000 | (int) (((tone >> 16) & 255) * k) << 16 | (int) (((tone >> 8) & 255) * k) << 8 | (int) ((tone & 255) * k);
    }
    private static float light(float x, float y, float z) { return clamp(0.66f + 0.36f * (x * 0.36f + y * 0.86f + z * 0.36f)); }

    /** A round vine in pixel bark through the first n points of X, Y, Z with the half widths W. */
    private static void tube(MagicMesh m, int n, int sides, int tone) {
        if (n < 2) return;
        sides = m.some(sides, 3);
        float ux = 0.31f, uy = 0.2f, uz = 0.93f, px = 0, py = 0, pz = 0, qx = 0, qy = 0, qz = 0;
        for (int i = 0; i < n; i++) {
            int a = Math.max(0, i - 1), b = Math.min(n - 1, i + 1);
            float dx = X[b] - X[a], dy = Y[b] - Y[a], dz = Z[b] - Z[a], l = Math.max(1e-5f, len(dx, dy, dz)); dx /= l; dy /= l; dz /= l;
            float k = ux * dx + uy * dy + uz * dz; ux -= k * dx; uy -= k * dy; uz -= k * dz; l = Math.max(1e-5f, len(ux, uy, uz)); ux /= l; uy /= l; uz /= l;
            float wx = dy * uz - dz * uy, wy = dz * ux - dx * uz, wz = dx * uy - dy * ux;
            if (i > 0) for (int s = 0; s < sides; s++) {
                float g0 = TAU * s / sides, g1 = TAU * (s + 1) / sides, c0 = cos(g0), e0 = sin(g0), c1 = cos(g1), e1 = sin(g1);
                float n0x = px * c0 + qx * e0, n0y = py * c0 + qy * e0, n0z = pz * c0 + qz * e0, n1x = px * c1 + qx * e1, n1y = py * c1 + qy * e1, n1z = pz * c1 + qz * e1;
                float m0x = ux * c0 + wx * e0, m0y = uy * c0 + wy * e0, m0z = uz * c0 + wz * e0, m1x = ux * c1 + wx * e1, m1y = uy * c1 + wy * e1, m1z = uz * c1 + wz * e1;
                float u0 = BARK + 32f * s / sides + 0.05f, u1 = BARK + 32f * (s + 1) / sides - 0.05f, t0 = 448 + (i - 1) % 2 * 16 + 0.05f, t1 = t0 + 15.9f, r0 = W[i - 1], r1 = W[i];
                v(0, X[i - 1] + n0x * r0, Y[i - 1] + n0y * r0, Z[i - 1] + n0z * r0, u0, t0, lit(tone, light(n0x, n0y, n0z)));
                v(1, X[i - 1] + n1x * r0, Y[i - 1] + n1y * r0, Z[i - 1] + n1z * r0, u1, t0, lit(tone, light(n1x, n1y, n1z)));
                v(2, X[i] + m1x * r1, Y[i] + m1y * r1, Z[i] + m1z * r1, u1, t1, lit(tone, light(m1x, m1y, m1z)));
                v(3, X[i] + m0x * r1, Y[i] + m0y * r1, Z[i] + m0z * r1, u0, t1, lit(tone, light(m0x, m0y, m0z)));
                emit(m);
            }
            px = ux; py = uy; pz = uz; qx = wx; qy = wy; qz = wz;
        }
    }

    /** The path as it is, one vine. */
    private static void vine(MagicMesh m, int n, int sides, int tone) {
        for (int i = 0; i < n; i++) { X[i] = AX[i]; Y[i] = AY[i]; Z[i] = AZ[i]; W[i] = AW[i]; }
        tube(m, n, sides, tone);
    }
    /** Two strands twisted round the path: a braided whip. */
    private static void rope(MagicMesh m, int n, float off, float turns, float spin) {
        for (int k = 0; k < 2; k++) {
            for (int i = 0; i < n; i++) {
                int a = Math.max(0, i - 1), b = Math.min(n - 1, i + 1);
                float dx = AX[b] - AX[a], dy = AY[b] - AY[a], dz = AZ[b] - AZ[a], sx = -dz, sz = dx, l = len(sx, 0, sz);
                if (l < 1e-4f) { sx = 1; sz = 0; l = 1; } sx /= l; sz /= l;
                float l2 = Math.max(1e-5f, len(dx, dy, dz)), tx = -dy * sz / l2, ty = (dx * sz - dz * sx) / l2, tz = dy * sx / l2;
                float g = spin + TAU * turns * i / (n - 1f) + k * PI, c = cos(g) * off * (AW[i] / Math.max(0.01f, AW[0])), s = sin(g) * off * (AW[i] / Math.max(0.01f, AW[0]));
                X[i] = AX[i] + sx * c + tx * s; Y[i] = AY[i] + ty * s; Z[i] = AZ[i] + sz * c + tz * s; W[i] = AW[i] * (k == 0 ? 1f : 0.82f);
            }
            tube(m, n, 4, k == 0 ? WHITE : 0xFFD8FF9A);
        }
    }

    /** Appends a curling tendril to the path: it goes on from the last point and rolls up toward u. */
    private static int curl(int n, float ux, float uy, float uz, float r, float turns, int steps) {
        float x = AX[n - 1], y = AY[n - 1], z = AZ[n - 1], dx = x - AX[n - 2], dy = y - AY[n - 2], dz = z - AZ[n - 2], l = Math.max(1e-5f, len(dx, dy, dz)), w = AW[n - 1];
        dx /= l; dy /= l; dz /= l;
        float k = ux * dx + uy * dy + uz * dz; ux -= k * dx; uy -= k * dy; uz -= k * dz; l = Math.max(1e-5f, len(ux, uy, uz)); ux /= l; uy /= l; uz /= l;
        for (int i = 1; i <= steps && n < 40; i++) {
            float f = i / (float) steps, a = TAU * turns * f, q = r * (1 - 0.75f * f), s = sin(a) * q, c = r * (1 - 0.3f * f) - cos(a) * q;
            AX[n] = x + dx * s + ux * c; AY[n] = y + dy * s + uy * c; AZ[n] = z + dz * s + uz * c; AW[n] = w * (1 - 0.6f * f); n++;
        }
        return n;
    }

    /** A broad leaf folded along its middle: from the stalk at p, lying along d; roll turns it about d. */
    private static void leaf(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float size, float roll, int tone, int sheet) {
        if (size < 0.04f) return;
        float l = Math.max(1e-5f, len(dx, dy, dz)); dx /= l; dy /= l; dz /= l;
        float sx = -dz, sz = dx, sl = len(sx, 0, sz); if (sl < 1e-4f) { sx = 1; sz = 0; sl = 1; } sx /= sl; sz /= sl;
        float nx = -dy * sz, ny = dx * sz - dz * sx, nz = dy * sx, c = cos(roll), s = sin(roll);
        float ax = sx * c + nx * s, ay = ny * s, az = sz * c + nz * s, bx = nx * c - sx * s, by = ny * c, bz = nz * c - sz * s;
        float h = size * 0.46f, up = size * 0.15f, lum = light(bx, Math.abs(by), bz), tx = x + dx * size, ty = y + dy * size, tz = z + dz * size;
        for (int side = -1; side <= 1; side += 2) {
            int col = lit(tone, side < 0 ? lum * 0.86f : lum), edge = lit(col, 0.8f);
            float ox = ax * h * side + bx * up, oy = ay * h * side + by * up, oz = az * h * side + bz * up;
            v(0, x, y, z, sheet + 16, 474, col);
            v(1, x + dx * size * 0.26f + ox, y + dy * size * 0.26f + oy, z + dz * size * 0.26f + oz, sheet + 16 + 9 * side, 470, edge);
            v(2, x + dx * size * 0.66f + ox * 0.82f, y + dy * size * 0.66f + oy * 0.82f, z + dz * size * 0.66f + oz * 0.82f, sheet + 16 + 9 * side, 458, edge);
            v(3, tx, ty, tz, sheet + 16, 453, col);
            emit(m);
        }
    }
    /** Leaves along the path, one side and the other. */
    private static void leaves(MagicMesh m, int n, int from, int every, float size, float t, int salt) {
        for (int i = from, k = 0; i < n - 1; i += every, k++) {
            float dx = AX[i + 1] - AX[i], dy = AY[i + 1] - AY[i], dz = AZ[i + 1] - AZ[i], l = Math.max(1e-5f, len(dx, dy, dz)); dx /= l; dy /= l; dz /= l;
            float side = k % 2 == 0 ? 1 : -1, sx = -dz * side, sz = dx * side, up = 0.15f + 0.7f * rnd(k, salt);
            if (len(sx, 0, sz) < 0.2f) { float a = k * 2.4f + salt; sx = cos(a); sz = sin(a); }
            leaf(m, AX[i], AY[i], AZ[i], sx + dx * 0.6f, up + dy * 0.6f, sz + dz * 0.6f, size * (0.7f + 0.6f * rnd(k, salt + 1)), 0.25f * sin(t * 0.3f + k), WHITE, k % 3 == 2 ? YOUNG : LEAF);
        }
    }

    /** A block with a swatch on it (the bottom is left out). */
    private static void cube(MagicMesh m, float x, float y, float z, float h, float spin, int sheet, int tone) {
        if (h < 0.01f) return;
        float c = cos(spin) * h, s = sin(spin) * h;
        for (int f = 0; f < 5; f++) {
            float nx = f == 0 ? c : f == 1 ? -c : f == 2 ? -s : f == 3 ? s : 0, nz = f == 0 ? s : f == 1 ? -s : f == 2 ? c : f == 3 ? -c : 0, ny = f == 4 ? h : 0;
            float ax = f == 4 ? c : -nz, az = f == 4 ? s : nx, bx = f == 4 ? -s : 0, by = f == 4 ? 0 : h, bz = f == 4 ? c : 0;
            int col = lit(tone, light(nx / h, ny / h, nz / h));
            v(0, x + nx - ax - bx, y + ny - by, z + nz - az - bz, sheet, 456, col); v(1, x + nx + ax - bx, y + ny - by, z + nz + az - bz, sheet + 8, 456, col);
            v(2, x + nx + ax + bx, y + ny + by, z + nz + az + bz, sheet + 8, 448, col); v(3, x + nx - ax + bx, y + ny + by, z + nz - az + bz, sheet, 448, col);
            emit(m);
        }
    }
    /** A flat patch on the ground: moss or broken soil. */
    private static void patch(MagicMesh m, float x, float y, float z, float half, float turn, int sheet, int tone) {
        if (half < 0.03f) return;
        for (int q = 0; q < 2; q++) {
            for (int k = 0; k < 4; k++) {
                int i = (q * 3 + k) % 6;
                float a = turn + TAU * i / 6, d = half * (0.85f + 0.55f * rnd(i, (int) (turn * 10)));
                v(k, x + cos(a) * d, y, z + sin(a) * d, sheet + 16 + cos(a) * 15, 464 + sin(a) * 15, tone);
            }
            emit(m);
        }
    }
    /** A small five petal flower that faces n; open 0 a cup .. 1 flat. */
    private static void flower(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float r, float open, float spin, int tone) {
        if (r < 0.05f) return;
        axes(nx, ny, nz);
        float lift = 1.15f - 0.85f * open, c = cos(lift), s = sin(lift);
        for (int i = 0; i < 5; i++) {
            float a = spin + TAU * i / 5, ox = F[3] * cos(a) + F[6] * sin(a), oy = F[4] * cos(a) + F[7] * sin(a), oz = F[5] * cos(a) + F[8] * sin(a);
            float px = -F[3] * sin(a) + F[6] * cos(a), py = -F[4] * sin(a) + F[7] * cos(a), pz = -F[5] * sin(a) + F[8] * cos(a);
            float dx = (ox * c + F[0] * s) * r, dy = (oy * c + F[1] * s) * r, dz = (oz * c + F[2] * s) * r, h = r * 0.37f;
            int col = lit(tone, 0.82f + 0.18f * (i % 2));
            v(0, x, y, z, PETAL + 8, 461, lit(col, 0.85f)); v(1, x + dx * 0.68f + px * h, y + dy * 0.68f + py * h, z + dz * 0.68f + pz * h, PETAL + 11.5f, 455, col);
            v(2, x + dx, y + dy, z + dz, PETAL + 8, 450, col); v(3, x + dx * 0.68f - px * h, y + dy * 0.68f - py * h, z + dz * 0.68f - pz * h, PETAL + 4.5f, 455, col);
            emit(m);
        }
        cube(m, x + F[0] * r * 0.16f, y + F[1] * r * 0.16f, z + F[2] * r * 0.16f, Math.min(0.11f, r * 0.2f), spin, SOLID, tone == SUN ? 0xFFC8781C : SUN);
    }
    /** Clods of soil thrown out of the ground; e 0..1. */
    private static void clods(MagicMesh m, float x, float y, float z, float reach, float high, float size, float e, int many, int salt) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, n = m.some(many, many / 3); i < n; i++) {
            float a = i * 2.39996f + salt, d = reach * (0.3f + 0.7f * rnd(i, salt)) * ease(e), up = high * (0.4f + 0.9f * rnd(i, salt + 1)) * 4 * e * (1 - e);
            cube(m, x + cos(a) * d, y + 0.05f + up, z + sin(a) * d, size * (0.6f + 0.7f * rnd(i, salt + 2)) * (1 - e * e), a + e * 7, SOIL, i % 4 == 0 ? 0xFF9CDC70 : WHITE);
        }
    }
    /** Leaves torn off and thrown outward; e 0..1. */
    private static void scatter(MagicMesh m, float x, float y, float z, float reach, float high, float size, float e, int many, int salt) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, n = m.some(many, many / 3); i < n; i++) {
            float a = i * 2.39996f + salt, d = reach * (0.35f + 0.65f * rnd(i, salt)) * ease(e), up = high * (rnd(i, salt + 1) - 0.2f) * 3 * e * (1 - e * 0.6f), turn = a + e * 9;
            leaf(m, x + cos(a) * d, y + up, z + sin(a) * d, cos(turn), 0.5f * sin(turn * 1.3f), sin(turn), size * (0.6f + 0.7f * rnd(i, salt + 2)) * (1 - e * e), e * 8 + i, WHITE, i % 3 == 0 ? YOUNG : LEAF);
        }
    }
    /** Square motes of lime light that rise. */
    private static void motes(MagicMesh m, float x, float y, float z, float r, float high, int many, int salt, float t, float on, int tone) {
        if (on <= 0.03f) return;
        for (int i = 0, n = m.some(many, many / 3); i < n; i++) {
            float f = frac(t * 0.035f * (0.6f + 0.8f * rnd(i, salt)) + rnd(i, salt + 1)), a = i * 2.39996f + salt, q = r * (float) Math.sqrt(rnd(i, salt + 2));
            m.sprite(SPARK, true, x + cos(a) * q, y + high * f, z + sin(a) * q, (0.09f + 0.09f * rnd(i, salt + 3)) * sin(PI * f) * on, t * 0.1f + i, tone);
        }
    }
    private static void glow(MagicMesh m, float x, float y, float z, float r, int tone, float a) { if (a > 0.03f && r > 0.03f) m.sprite(SOFT, true, x, y, z, r, 0, alpha(tone, a)); }
    /** A snap of light where something strikes: a ring across n and short rays. */
    private static void snap(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float r, float e, int salt) {
        if (e <= 0 || e >= 1) return;
        m.wave(x, y, z, nx, ny, nz, r, e, LIME);
        sparks(m, x, y, z, r, e, m.some(14, 6), salt, PALE, 0xFF3C9A1E);
        glow(m, x, y, z, r * 0.6f, PALE, 0.7f * (1 - e * 2.5f));
    }
    /** Grows past its size and settles. */
    private static float pop(float t) { if (t <= 0) return 0; if (t >= 1) return 1; float u = t - 1; return 1 + 2.7f * u * u * u + 1.7f * u * u; }
    private static void put(MagicMesh m, PaintFigure f, float x, float y, float z, float s, float yaw, float tip) {
        if (s > 0.003f) f.draw(m, x, y, z, s, yaw, tip, -999, 999, 0.1f, WHITE);
    }
    /** A figure that flies along d, rolled about its own length. */
    private static void fly(MagicMesh m, PaintFigure f, float x, float y, float z, float dx, float dy, float dz, float s, float roll) {
        PaintFigure.rest(); PaintFigure.bend(0, 0, 0, roll);
        put(m, f, x, y, z, s, (float) Math.atan2(dx, dz), -(float) Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)));
    }

    // ------------------------------------------------------------------ casts
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        switch (spell) {
            case 0 -> dartCast(m, t, dur, len);
            case 1 -> whipCast(m, t, dur, len);
            case 2 -> podCast(m, t, dur, len);
            case 7 -> swingCast(m, t, dur, len);
            case 8 -> bindCast(m, t, dur, len);
            case 10 -> hookCast(m, t, dur, len);
            case 11 -> thrashCast(m, t, dur, len);
            case 13 -> sapCast(m, t, dur, len);
            default -> { return false; }
        }
        return true;
    }

    /** Thorn Dart: a great thorn with leaf vanes, flung on a braided vine that corkscrews after it; a wheel of leaves bursts open at the hand. */
    private void dartCast(MagicMesh m, float t, float dur, float len) {
        float head = 2.2f + len * t / dur, out = 1 - smooth((t - dur + 4) / 4);
        float open = pop(t / 4), gone = smooth((t - 10) / 10);
        for (int i = 0, n = m.some(9, 6); i < n && gone < 1; i++) {
            float a = TAU * i / n + t * 0.09f, r = 0.55f + 1.0f * open + gone;
            leaf(m, 2.3f + gone * 2, sin(a) * r * 0.55f, cos(a) * r * 0.55f, 0.35f, sin(a), cos(a), 1.0f * open * (1 - gone), 0.5f, WHITE, i % 2 == 0 ? YOUNG : LEAF);
        }
        float from = Math.max(1.7f, head - 24), to = Math.max(from + 0.4f, head - 1.4f);
        int n = 34;
        for (int k = 0; k < 2; k++) {
            for (int i = 0; i < n; i++) {
                float f = i / (n - 1f), x = mix(from, to, f), a = x * 0.85f - t * 0.5f + k * PI, r = (1.7f - 1.1f * f) * out;
                AX[i] = x; AY[i] = -0.15f + sin(a) * r; AZ[i] = cos(a) * r + 0.8f * clamp(1 - (x - 1.7f) / 6f); AW[i] = (0.14f + 0.08f * f) * out;
            }
            vine(m, n, 4, k == 0 ? WHITE : 0xFFD8FF9A);
            leaves(m, n, 2 + k, 3, 0.85f * out, t, 3 + k);
        }
        float grow = pop(t / 3) * out;
        fly(m, DART, head, 0, 0, 1, 0, 0, 0.15f * grow, t * 0.7f);
        m.streak(STREAK, true, head - 2.6f, 0, 0, 3.6f, 0, 0, 0.55f * grow, alpha(LIME, 0), alpha(LIME, 0.45f));
        glow(m, head + 1.3f, 0, 0, 0.5f, PALE, 0.55f * grow);
    }

    /** Vine Whip: a thick braided whip rears over the right shoulder, cracks down the line and hauls back. */
    private void whipCast(MagicMesh m, float t, float dur, float len) {
        float back = smooth(t / 5), crack = ease((t - 5) / 4.5f), haul = smooth((t - 13) / (dur - 13)), out = 1 - smooth((t - dur + 3) / 3);
        float reach = mix(mix(1.0f, 2.4f, back), len, crack) * (1 - 0.6f * haul);
        for (int ghost = crack > 0 && crack < 1 ? 1 : 0; ghost >= 0; ghost--) {
            float c = ghost == 1 ? Math.max(0, crack - 0.22f) : crack;
            float r = ghost == 1 ? mix(2.4f, len, c) : reach;
            int n = 24;
            for (int i = 0; i < n; i++) {
                float f = i / (n - 1f), loop = sin(PI * Math.min(1, f * (1.05f - 0.2f * c)));
                float high = mix(3.1f * back, 1.4f, c), wide = mix(2.4f * back, 2.6f, c), wave = sin(f * 8.5f - t * 1.5f) * (0.15f + 0.65f * f * (1 - c) + haul * 0.5f) * f;
                AX[i] = 1.4f + (r - 1.4f) * f - (1 - c) * back * 1.1f * sin(PI * f);
                AY[i] = mix(-0.9f, 0.15f, f) + loop * high + wave * 0.8f;
                AZ[i] = mix(0.95f, 0, f) + loop * wide + wave * 0.5f;
                AW[i] = (0.24f - 0.15f * f) * (0.4f + 0.6f * pop(t / 3)) * out;
            }
            if (ghost == 1) {
                for (int i = 0; i < n; i++) m.point(AX[i], AY[i], AZ[i], 0.55f * AW[i] / 0.24f, alpha(LIME, 0.5f * f(i, n)));
                m.ribbon(STREAK, true, 1, t * 0.1f);
                continue;
            }
            rope(m, n, 0.14f, 4, t * 0.3f);
            leaves(m, n, 3, 3, 0.72f * out, t, 11);
            float tx = AX[n - 1], ty = AY[n - 1], tz = AZ[n - 1], dx = tx - AX[n - 3], dy = ty - AY[n - 3], dz = tz - AZ[n - 3];
            for (int k = -1; k <= 1; k++) leaf(m, tx, ty, tz, dx + 0.1f * k, dy + 0.35f * k, dz + 0.25f * k, 0.95f * out, k * 0.9f, WHITE, k == 0 ? YOUNG : LEAF);
            flower(m, tx, ty + 0.05f, tz, -0.6f, 0.5f, -0.4f, 0.34f * out, 1, t * 0.3f, WHITE);
        }
        float hit = (t - 9) / 7;
        snap(m, len, 0.15f, 0, 1, 0, 0, 2.0f, hit, 5);
        scatter(m, len, 0.15f, 0, 2.2f, 1.6f, 0.55f, hit, 10, 9);
    }
    private static float f(int i, int n) { return i / (n - 1f); }

    /** Thicket: a bud as big as a head is lobbed over to the point, a curling tendril unwinding behind it. */
    private void podCast(MagicMesh m, float t, float dur, float len) {
        float k = clamp(t / dur), x = 1.6f + (len - 1.6f) * k, high = Math.min(4f, 1.5f + len * 0.16f);
        float y = -0.3f + high * 4 * k * (1 - k) - 1.2f * k * k, out = 1 - smooth((t - dur + 2) / 2);
        fly(m, BUD, x, y, 0, len, high * 4 * (1 - 2 * k), 0, 0.34f * pop(t / 3) * out, t * 0.8f);
        int n = 24;
        for (int i = 0; i < n; i++) {
            float f = i / (n - 1f), q = Math.max(0, k - 0.6f * (1 - f)), a = f * 17 - t * 0.9f, r = 0.55f * sin(PI * f) + 0.05f;
            AX[i] = 1.6f + (len - 1.6f) * q - 0.4f * (1 - f); AY[i] = -0.3f + high * 4 * q * (1 - q) - 1.2f * q * q + sin(a) * r; AZ[i] = cos(a) * r + 0.7f * (1 - f);
            AW[i] = (0.1f + 0.18f * f) * out;
        }
        vine(m, n, 4, WHITE);
        leaves(m, n, 3, 4, 0.7f * out, t, 21);
        for (int i = 0; i < 7; i++) {
            float a = TAU * i / 7 + t * 0.2f, r = 0.5f + 0.12f * t;
            if (t < 9) leaf(m, 2.0f, -0.2f + sin(a) * r, cos(a) * r, 0.4f, sin(a), cos(a), 0.85f * (1 - smooth((t - 3) / 6)), 0, WHITE, YOUNG);
        }
        glow(m, x, y, 0, 1.8f, LIME, 0.45f * out);
    }

    /** Vine Swing: a heavy vine is thrown to the point, its tip coils and takes hold, then it reels you along it. */
    private void swingCast(MagicMesh m, float t, float dur, float len) {
        float go = ease(t / 9), reel = smooth((t - 10) / (dur - 11)), out = 1 - smooth((t - dur + 2) / 2);
        float from = 1.6f + (len - 3.2f) * reel, to = 1.8f + (len - 1.8f) * go;
        int n = 30;
        float slack = 1 - smooth((t - 6) / 6);
        for (int i = 0; i < n; i++) {
            float f = i / (n - 1f), x = mix(from, Math.max(from + 0.5f, to), f), a = sin(PI * f);
            AX[i] = x; AY[i] = -0.55f + 0.55f * f + a * (2.4f * slack * go + 1.0f * (1 - slack) * (1 - reel)) + sin(f * 14 - t * 1.4f) * 0.35f * slack * a;
            AZ[i] = (1 - f) * 0.85f + a * (1.5f * (1 - reel) + 0.7f * slack) + cos(f * 11 - t) * 0.25f * slack * a; AW[i] = 0.27f * out;
        }
        rope(m, n, 0.15f, len / 4f, t * 0.45f);
        leaves(m, n, 2, 3, 0.72f * out, t, 31);
        float hold = pop((t - 7) / 6) * out, tx = Math.max(from + 0.5f, to);
        for (int ring = 0; ring < 3; ring++) {                                  // the tip winds round what it caught
            int s = 12; float r = (1.25f - 0.25f * ring) * (1.5f - 0.5f * hold);
            for (int i = 0; i < s; i++) { float a = TAU * i / (s - 1f) * 1.05f + ring * 2 + t * 0.1f; AX[i] = tx - ring * 0.45f + 0.35f * sin(a * 2 + ring); AY[i] = sin(a) * r; AZ[i] = cos(a) * r; AW[i] = 0.12f * hold * (i > s - 3 ? 0.5f : 1); }
            if (hold > 0.02f) vine(m, s, 4, ring == 1 ? 0xFFD8FF9A : WHITE);
        }
        for (int i = 0; i < 6 && hold > 0.02f; i++) { float a = TAU * i / 6 + 0.3f; leaf(m, tx, sin(a) * 1.1f, cos(a) * 1.1f, 0.25f, sin(a), cos(a), 1.0f * hold, 0.4f, WHITE, i % 2 == 0 ? LEAF : YOUNG); }
        snap(m, len, 0, 0, 1, 0, 0, 2.4f, (t - 8) / 8, 13);
        for (int i = 0; i < 8 && t < 11; i++) {                                 // the throw: leaves wheel out from the arm
            float a = TAU * i / 8 - t * 0.25f, r = 0.6f + 1.3f * ease(t / 8);
            leaf(m, 2.2f, sin(a) * r * 0.6f - 0.2f, cos(a) * r * 0.6f + 0.3f, 0.3f, sin(a + 1.2f), cos(a + 1.2f), 0.8f * (1 - smooth((t - 4) / 7)), 0, WHITE, YOUNG);
        }
        glow(m, tx, 0, 0, 1.0f, LIME, 0.5f * hold * (1 - reel));
        for (int i = 0; i < 9 && t > 6; i++) {
            float f = frac(t * 0.05f + i / 9f), a = i * 2.39996f;
            leaf(m, 2.0f + f * 2.5f, sin(a) * (0.7f + 1.2f * f) - f * f, cos(a) * (0.9f + 1.2f * f), cos(a + t * 0.3f), 0.4f, sin(a + t * 0.3f), 0.6f * sin(PI * f) * out, t * 0.2f + i, WHITE, i % 2 == 0 ? LEAF : YOUNG);
        }
    }

    /** Strangling Bloom, the reach: a thin tendril snakes to the foe, a closed bud for its head. */
    private void bindCast(MagicMesh m, float t, float dur, float len) {
        float go = ease(t / (dur * 0.75f)), head = 1.8f + (len - 1.8f) * go, out = 1 - smooth((t - dur + 3) / 3);
        int n = 30;
        for (int i = 0; i < n; i++) {
            float f = i / (n - 1f), x = mix(1.5f, head, f), a = x * 1.15f - t * 0.55f, r = 1.25f * sin(PI * f) * (1 - 0.45f * go);
            AX[i] = x; AY[i] = -0.6f + 0.6f * f + 0.25f * sin(a * 0.7f) * sin(PI * f); AZ[i] = sin(a) * r + 0.6f * (1 - f) + 1.5f * sin(PI * f); AW[i] = (0.21f - 0.06f * f) * out;
        }
        vine(m, n, 5, WHITE);
        leaves(m, n, 2, 2, 0.55f * out, t, 41);
        fly(m, BUD, head + 0.35f, 0, 0, AX[n - 1] - AX[n - 3], 0, AZ[n - 1] - AZ[n - 3], 0.1f * pop(t / 3) * out, t * 0.3f);
        for (int i = 0; i < 6 && t < 9; i++) { float a = TAU * i / 6 + 0.5f, r = 0.5f + 0.9f * ease(t / 7); flower(m, 2.0f, sin(a) * r, cos(a) * r, -1, 0.1f, 0, 0.3f * (1 - smooth((t - 4) / 5)), 1, t * 0.2f, PINK); }
        glow(m, head + 0.4f, 0, 0, 0.8f, PINK, 0.4f * out);
    }

    /** Hooking Vine: three vines with barbed claws are flung wide, snag at the point and drag back toward you. */
    private void hookCast(MagicMesh m, float t, float dur, float len) {
        float go = ease(t / 8), haul = smooth((t - 11) / (dur - 12)), out = 1 - smooth((t - dur + 2) / 2), snag = pop((t - 7) / 5);
        for (int k = -1; k <= 1; k++) {
            float tip = 1.8f + (len - 2.6f) * go * (1 - 0.55f * haul), tz = k * 2.0f * go * (1 - 0.35f * haul), ty = (k == 0 ? 0.6f : -0.1f) + 2.2f * sin(PI * go) * (k == 0 ? 1 : 0.4f);
            int n = 22;
            for (int i = 0; i < n; i++) {
                float f = i / (n - 1f), a = sin(PI * f);
                AX[i] = mix(1.5f, tip, f); AY[i] = mix(-0.7f, ty, f) + a * (k == 0 ? 1.7f : 0.5f) * (1 - haul); AZ[i] = mix(0.35f * k + 0.3f, tz, f) + a * k * 2.4f * (1 - 0.8f * haul) + sin(f * 13 - t * 1.6f) * 0.2f * (1 - snag) * a; AW[i] = (0.17f - 0.05f * f) * out;
            }
            rope(m, n, 0.08f, 4, t * 0.4f + k);
            leaves(m, n, 3, 4, 0.55f * out, t, 51 + k);
            float roll = k * 0.7f + (t < 9 ? t * 0.9f : 7.6f);
            PaintFigure.rest(); PaintFigure.bend(0, 0, 0, roll);
            put(m, HOOK, tip, ty, tz, 0.11f * pop(t / 3) * out, PI / 2 - k * 0.3f * (1 - haul), 0);
            if (haul > 0 && haul < 1) {
                m.streak(STREAK, true, tip + 3.5f, ty, tz * 1.2f, -3.2f, 0, 0, 0.3f, alpha(LIME, 0), alpha(LIME, 0.6f * (1 - haul)));
                clods(m, len - 1.6f - haul * 2.5f, -1.5f, tz, 0.8f, 1.2f, 0.14f, frac(haul * 2 + k * 0.3f), 6, 55 + k);
            }
        }
        snap(m, len - 0.3f, 0, 0, 1, 0, 0, 2.8f, (t - 7) / 8, 57);
        scatter(m, len - 0.3f, 0, 0, 2.6f, 2.0f, 0.55f, (t - 8) / 12, 14, 59);
    }

    /** Thrashing Vines: a row of vines bursts from the ground in front and flails across the whole cone, slamming down. */
    private void thrashCast(MagicMesh m, float t, float dur, float len) {
        float out = 1 - smooth((t - dur + 5) / 5), ground = -1.55f;
        for (int k = 0; k < 6; k++) {
            float side = (k - 2.5f) / 2.5f, bx = 1.9f + (k % 2) * 0.8f, bz = side * 2.4f, rise = pop((t - k % 3) / 5) * out;
            if (rise <= 0.02f) continue;
            float beat = t * 0.62f + k * 2.1f, swing = sin(beat) * 0.9f, slam = smooth(0.5f + 0.9f * sin(beat * 0.73f + k));
            float heading = side * 0.75f + swing * 0.55f, reach = Math.max(2.2f, len - bx + 0.6f);
            int n = 18;
            for (int i = 0; i < n; i++) {
                float f = i / (n - 1f), along = reach * f * (0.35f + 0.65f * slam), up = sin(PI * f * (0.45f + 0.5f * slam)) * mix(3.0f, 1.9f, slam) + f * (1 - slam) * 0.7f;
                float lag = sin(beat - f * 2.6f) * 0.8f * f;
                AX[i] = bx + cos(heading) * along; AY[i] = ground + Math.max(0.05f, up) * rise; AZ[i] = bz + sin(heading) * along + lag * rise; AW[i] = (0.31f - 0.22f * f) * rise;
            }
            int all = curl(n, 0, 1, 0, 0.3f * rise, 1.1f, 9);
            vine(m, all, 5, k % 2 == 0 ? WHITE : 0xFFD8FF9A);
            leaves(m, n, 3, 3, 0.75f * rise, t, 61 + k);
            patch(m, bx, ground + 0.02f + k * 0.002f, bz, 0.75f * rise, k, SOIL, WHITE);
            clods(m, bx, ground, bz, 1.2f, 1.4f, 0.15f, (t - k % 3) / 11, 5, k);
            if (slam > 0.85f) m.wave(AX[n - 1], ground + 0.1f, AZ[n - 1], 0, 1, 0, 1.1f, (slam - 0.85f) / 0.15f * 0.8f + 0.1f, LIME);
        }
        scatter(m, len * 0.8f, -0.6f, 0, len * 0.6f, 2.0f, 0.5f, (t - 3) / (dur - 4), 14, 67);
    }

    /** Sapping Vine: a trunk of vine as thick as a leg shoots out behind a great coral mouth, two feeder vines wound wide round it; beads of stolen life run back down to your hand. */
    private void sapCast(MagicMesh m, float t, float dur, float len) {
        float head = 2.4f + len * t / dur, out = 1 - smooth((t - dur + 3) / 3), from = 1.6f, to = Math.max(from + 0.4f, head - 0.6f);
        int n = 38;
        for (int i = 0; i < n; i++) {
            float f = i / (n - 1f), x = mix(from, to, f), bead = (float) Math.pow(Math.max(0, sin(x * 1.5f + t * 1.1f)), 6);
            AX[i] = x; AY[i] = -0.2f + 0.9f * sin(x * 0.75f - t * 0.45f) * (1 - f * f); AZ[i] = 0.9f * cos(x * 0.75f - t * 0.45f) * (1 - f * f) + 0.8f * clamp(1 - (x - 1.6f) / 5f); AW[i] = (0.42f + 0.3f * bead) * out;
        }
        vine(m, n, 5, 0xFFC0F890);
        for (int i = 1; i < n - 1; i++) if (AW[i] > 0.68f * out && AW[i] >= AW[i - 1] && AW[i] >= AW[i + 1]) { glow(m, AX[i], AY[i], AZ[i], 1.1f, PINK, 0.85f * out); m.sprite(SPARK, true, AX[i], AY[i] + 0.2f, AZ[i], 0.55f * out, t * 0.3f, PALE); }
        leaves(m, n, 2, 4, 1.35f * out, t, 71);
        int q = 28;
        for (int k = 0; k < 2; k++) {                                                     // the feeders: they corkscrew wide, so the vine shows all round the caster
            for (int i = 0; i < q; i++) {
                float f = i / (q - 1f), x = mix(Math.max(from, head - 16), to, f), a = x * 0.7f - t * 0.5f + k * PI, r = (2.1f - 1.5f * f * f) * out * smooth((x - 1.4f) / 2);
                AX[i] = x; AY[i] = -0.2f + sin(a) * r * 0.75f; AZ[i] = cos(a) * r; AW[i] = (0.1f + 0.1f * f) * out;
            }
            vine(m, q, 4, k == 0 ? WHITE : 0xFFD8FF9A);
            leaves(m, q, 3 + k, 4, 0.8f * out, t, 73 + k);
            flower(m, AX[q / 2], AY[q / 2], AZ[q / 2], -1, 0.2f, 0, 0.55f * out, 1, t * 0.2f + k, PINK);
        }
        float g = pop(t / 4) * out, hx = head;
        flower(m, hx, 0, 0, 1, 0, 0, 3.0f * g, 0.45f, t * 0.15f, CORAL);        // the mouth: a coral bloom round a bud
        flower(m, hx - 0.25f, 0, 0, 1, 0, 0, 3.5f * g, 0.75f, t * 0.15f + 0.6f, 0xFF78C83C);
        fly(m, BUD, hx + 0.2f, 0, 0, 1, 0, 0, 0.44f * g, -t * 0.5f);
        glow(m, hx + 1.2f, 0, 0, 1.4f, SAP, 0.65f * g);
        for (int i = 0; i < 5 && t < 12; i++) { float a = TAU * i / 5 + t * 0.12f, r = 0.7f + 1.6f * ease(t / 8); flower(m, 2.0f, sin(a) * r * 0.8f, cos(a) * r, -1, 0.2f, 0, 0.75f * (1 - smooth((t - 6) / 6)), ease(t / 5), t * 0.2f, i % 2 == 0 ? CORAL : WHITE); }
    }

    // ------------------------------------------------------------------ zones (and everything that stands on the ground)
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        // the small effect of the same shape that follows the caster as he casts (22 ticks or less; under 1.79 wide, except on the whirl where the row triples it) is not the spell itself
        if (dur <= 22 && (spell == 12 || r < 1.79f && (spell == 2 || spell == 3 || spell == 8 || spell == 9))) { sprouts(m, t, dur); return true; }
        switch (spell) {
            case 1 -> whipHit(m, t, dur, r);
            case 2 -> thicket(m, t, dur, r);
            case 3 -> { if (r > 3) maelstrom(m, t, dur, r); else column(m, t, dur, r); }
            case 5 -> serpentRise(m, t, dur);
            case 6 -> wallRise(m, t, dur);
            case 7 -> landing(m, t, dur, r);
            case 8 -> strangle(m, t, dur);
            case 9 -> barrage(m, t, dur, r);
            case 12 -> whirl(m, t, dur, r);
            case 14 -> overgrowth(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }

    /** The cast sign of the vine pages: a small ring of curled shoots and leaves pushing up round the caster's feet. */
    private void sprouts(MagicMesh m, float t, float dur) {
        float out = 1 - smooth((t - dur + 6) / 6), up = pop(t / 6) * out;
        for (int k = 0; k < 6; k++) {
            float a = TAU * k / 6 + 0.3f;
            int n = 7;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f); AX[i] = cos(a) * (1.1f + 0.2f * f); AY[i] = 0.05f + 0.6f * f * up; AZ[i] = sin(a) * (1.1f + 0.2f * f); AW[i] = (0.09f - 0.04f * f) * up; }
            int all = curl(n, cos(a), 0, sin(a), 0.2f * up, 1.1f, 8);
            vine(m, all, 4, WHITE);
            leaf(m, cos(a + 0.5f) * 1.0f, 0.05f, sin(a + 0.5f) * 1.0f, cos(a + 0.5f), 0.5f, sin(a + 0.5f), 0.55f * up, 0, WHITE, k % 2 == 0 ? LEAF : YOUNG);
        }
        m.wave(0, 0.08f, 0, 0, 1, 0, 1.8f, t / 12, LIME);
        motes(m, 0, 0, 0, 1.2f, 1.2f, 8, 241, t, out, LIME);
    }

    /** Vine Whip, the catch: coils snap tight round the foe and the tail pulls back toward the caster (-x). */
    private void whipHit(MagicMesh m, float t, float dur, float r) {
        float wrap = ease(t / 6), out = 1 - smooth((t - dur + 5) / 5), tight = 1.8f - 0.85f * pop(t / 8);
        int n = 34;
        for (int i = 0; i < n; i++) {
            float f = i / (n - 1f) * wrap, a = PI + f * TAU * 2.4f;
            AX[i] = cos(a) * tight; AY[i] = 0.1f + f * 2.1f + 0.12f * sin(a); AZ[i] = sin(a) * tight; AW[i] = (0.27f - 0.09f * f) * out;
        }
        vine(m, n, 5, WHITE);
        leaves(m, n, 3, 3, 1.0f * out, t, 81);
        int s = 14;
        for (int i = 0; i < s; i++) { float f = i / (s - 1f); AX[i] = -tight - 2.8f * (1 - f) - 0.6f * smooth((t - 6) / 10); AY[i] = 0.25f + 0.6f * (1 - f) + 0.25f * sin(f * 9 - t) * (1 - f); AZ[i] = 0.3f * sin(f * 6 + t) * (1 - f); AW[i] = 0.25f * out; }
        rope(m, s, 0.09f, 2.5f, t * 0.5f);
        for (int side = -1; side <= 1; side += 2) {                              // the loose ends lash up and out, wide of the foe
            int q = 11;
            for (int i = 0; i < q; i++) { float f = i / (q - 1f) * wrap; AX[i] = -0.4f * f; AY[i] = 1.2f + 2.4f * sin(f * 2.2f) * (0.6f + 0.4f * pop(t / 7)); AZ[i] = side * (0.7f + 2.8f * f * f); AW[i] = (0.33f - 0.2f * f) * out; }
            flower(m, AX[q - 1] - 0.2f, AY[q - 1] + 0.2f, AZ[q - 1], -1, 0.4f, 0, 0.6f * wrap * out, 1, side * t * 0.1f, WHITE);
            int all = curl(q, 0, -1, side, 0.6f * wrap * out, 1.0f, 8);
            vine(m, all, 4, side < 0 ? WHITE : 0xFFD8FF9A);
            leaves(m, q, 2, 3, 1.15f * out, t, 87 + side);
        }
        snap(m, 0, 1.1f, 0, 1, 0, 0, 3.0f, t / 9, 83);
        scatter(m, -0.4f, 1.1f, 0, 3.0f, 2.2f, 0.75f, t / dur, 16, 85);
        flower(m, cos(PI + wrap * TAU * 2.4f) * tight, 1.9f, sin(PI + wrap * TAU * 2.4f) * tight, -0.6f, 0.7f, 0, 0.45f * pop((t - 4) / 6) * out, 1, t * 0.15f, WHITE);
    }

    /** Pale thorns standing off the path, turning round it. */
    private static void thorns(MagicMesh m, int n, int every, float size, int salt) {
        for (int i = 2; i < n - 1; i += every) {
            float a = i * 2.1f + salt;
            leaf(m, AX[i], AY[i], AZ[i], cos(a), 0.3f + sin(a * 1.7f), sin(a), size, a, THORN_L, SOLID);
        }
    }

    /** Thicket: a fence of thorny hoops stands round the rim, and in the middle a twisted trunk throws six boughs that arch over and root again, a great flower on top. */
    private void thicket(MagicMesh m, float t, float dur, float r) {
        float out = 1 - smooth((t - dur + 16) / 14), crown = Math.min(4.4f, 1.8f + 0.45f * r);
        for (int k = 0; k < 9; k++) {                                                     // the hoops: separate, so you see between them
            float grow = ease((t - 3 - k * 0.8f) / 9), g = TAU * k / 9, g2 = g + TAU / 9 * 0.92f;
            if (grow <= 0.02f || out < 0.02f) continue;
            float x0 = cos(g) * r * 0.97f, z0 = sin(g) * r * 0.97f, x1 = cos(g2) * r * 0.97f, z1 = sin(g2) * r * 0.97f, high = (k % 2 == 0 ? 1.7f : 1.15f) * out;
            int n = 11;
            for (int i = 0; i < n; i++) {
                float f = i / (n - 1f) * grow;
                AX[i] = mix(x0, x1, f); AY[i] = sin(PI * f) * high + 0.02f; AZ[i] = mix(z0, z1, f); AW[i] = (0.2f - 0.07f * sin(PI * f)) * (0.5f + 0.5f * out);
            }
            vine(m, n, 4, k % 2 == 0 ? WHITE : 0xFFD8FF9A);
            thorns(m, n, 2, 0.55f * out, k);
            leaves(m, n, 4, 5, 0.75f * out, t, k);
            patch(m, x0, 0.02f + k * 0.002f, z0, 0.5f * grow * out, g, MOSS, WHITE);
        }
        for (int k = 0; k < 3; k++) {                                                     // the trunk: three strands twisted together
            float grow = ease((t - 4) / 10) * out;
            if (grow <= 0.02f) break;
            int n = 14;
            for (int i = 0; i < n; i++) {
                float f = i / (n - 1f), a = TAU * k / 3 + f * 5 + t * 0.02f, q = 0.55f - 0.3f * f + 0.5f * (float) Math.pow(1 - f, 4);
                AX[i] = cos(a) * q; AY[i] = f * crown * grow; AZ[i] = sin(a) * q; AW[i] = (0.38f - 0.14f * f) * (0.5f + 0.5f * out);
            }
            vine(m, n, 5, k == 0 ? 0xFFD8FF9A : WHITE);
            thorns(m, n, 3, 0.65f * out, k + 11);
        }
        for (int k = 0; k < 6; k++) {                                                     // the boughs
            float grow = ease((t - 9 - k * 0.7f) / 11), g = TAU * k / 6 + 0.25f;
            if (grow <= 0.02f || out < 0.02f) continue;
            int n = 16;
            float reach = r * (k % 2 == 0 ? 0.72f : 0.55f), sway = 0.1f * sin(t * 0.11f + k);
            for (int i = 0; i < n; i++) {
                float f = i / (n - 1f) * grow, q = reach * f, y = crown * (1 - f * f) + sin(PI * f) * (k % 2 == 0 ? 1.0f : 0.6f);
                AX[i] = cos(g + sway * f) * q; AY[i] = y * out + 0.02f; AZ[i] = sin(g + sway * f) * q; AW[i] = (0.25f - 0.12f * f) * (0.5f + 0.5f * out);
            }
            vine(m, n, 4, k % 2 == 0 ? WHITE : 0xFFD8FF9A);
            thorns(m, n, 3, 0.5f * out, k + 23);
            leaves(m, n, 3, 4, 0.95f * out, t, k + 31);
            int mid = n / 2;
            flower(m, AX[mid], AY[mid] + 0.22f, AZ[mid], cos(g), 0.9f, sin(g), 0.55f * pop((t - 22 - k) / 7) * out, 1, k, k % 2 == 0 ? PINK : WHITE);
        }
        float bloom = pop((t - 16) / 10) * out;
        flower(m, 0, crown + 0.1f, 0, 0, 1, 0, 1.5f * bloom, 0.8f, t * 0.04f, CORAL);
        flower(m, 0, crown + 0.3f, 0, 0, 1, 0, 0.85f * bloom, 0.5f, -t * 0.05f, PINK);
        motes(m, 0, 0.3f, 0, r, 2.8f, 26, 7, t, out * smooth((t - 10) / 8), LIME);
        clods(m, 0, 0, 0, r, 1.6f, 0.2f, (t - 6) / 16, 16, 93);
        if (t < 22) m.wave(0, 0.1f, 0, 0, 1, 0, r, (t - 5) / 17, LIME);
    }

    /** Verdant Maelstrom, the floor: long vines lie in a great spiral and drag everything round and inward. */
    private void maelstrom(MagicMesh m, float t, float dur, float r) {
        float out = 1 - smooth((t - dur + 8) / 8), grow = ease(t / 10), turn = t * 0.11f;
        for (int k = 0, many = m.some(8, 5); k < many; k++) {
            float g = TAU * k / many + turn;
            int n = 22;
            for (int i = 0; i < n; i++) {
                float f = i / (n - 1f), q = r * (1.02f - 0.9f * f * grow), a = g + 2.7f * f;
                float up = 0.3f + 0.65f * Math.max(0, sin(f * 11 - t * 0.6f + k)) + (i == 0 ? 0 : 0.5f * f * f);
                AX[i] = cos(a) * q; AY[i] = (up + 1.5f * (float) Math.pow(1 - f, 5)) * out; AZ[i] = sin(a) * q; AW[i] = (0.14f + 0.27f * sin(PI * (0.12f + 0.75f * f))) * out;
            }
            vine(m, n, 4, k % 2 == 0 ? WHITE : 0xFFD8FF9A);
            leaves(m, n, 2, 3, 1.0f * out, t, k + 100);
            for (int i = 0; i < n; i++) m.point(AX[i] * 0.97f, 0.08f, AZ[i] * 0.97f, 0.5f * (1 - i / (float) n) + 0.1f, alpha(LIME, 0.45f * out * sin(PI * (i + 0.5f) / n)));
            m.ribbon(STREAK, true, 2, -t * 0.12f);
        }
        for (int i = 0, n = m.some(34, 14); i < n; i++) {                       // torn leaves run in along the spiral
            float f = frac(t * 0.045f + rnd(i, 5)), q = r * (1 - 0.85f * f), a = i * 2.39996f + turn + 2.7f * f;
            leaf(m, cos(a) * q, 0.4f + 1.6f * rnd(i, 6) * sin(PI * f), sin(a) * q, -sin(a) - cos(a) * 0.6f, 0.3f * sin(t * 0.4f + i), cos(a) - sin(a) * 0.6f, 0.65f * sin(PI * f) * out, i, WHITE, i % 3 == 0 ? YOUNG : LEAF);
        }
        for (int k = 0; k < 2; k++) m.wave(0, 0.12f, 0, 0, 1, 0, r, 1 - frac(t / 22 + k * 0.5f), alpha(LIME, 0.7f * out));
        glow(m, 0, 0.5f, 0, 2.2f, LIME, 0.4f * out);
    }

    /** Verdant Maelstrom, the heart: a whirling tower of vines twisting up out of the middle. */
    private void column(MagicMesh m, float t, float dur, float p) {
        float out = 1 - smooth((t - dur + 9) / 9), grow = ease(t / 14), turn = t * 0.2f, high = 5.6f * grow;
        for (int k = 0; k < 6; k++) {
            float g = TAU * k / 6 + turn;
            int n = 20;
            for (int i = 0; i < n; i++) {
                float f = i / (n - 1f), q = (3.0f - 4.2f * f + 4.0f * f * f) * (0.4f + 0.6f * grow), a = g + 3.4f * f;
                AX[i] = cos(a) * q; AY[i] = f * high * (0.85f + 0.15f * (k % 3) / 2f); AZ[i] = sin(a) * q; AW[i] = (0.4f - 0.25f * f) * out;
            }
            int all = curl(n, cos(g + 3.4f), -0.2f, sin(g + 3.4f), 0.6f * grow, 1.1f, 9);
            vine(m, all, 4, k % 2 == 0 ? WHITE : 0xFFD8FF9A);
            leaves(m, n, 3, 3, 0.95f * out, t, k + 110);
            if (k % 2 == 0) flower(m, AX[n - 1], AY[n - 1] + 0.15f, AZ[n - 1], AX[n - 1], 1.2f, AZ[n - 1], 0.55f * pop((t - 12) / 8) * out, 1, t * 0.2f, k == 2 ? PINK : WHITE);
        }
        for (int i = 0, n = m.some(26, 10); i < n; i++) {
            float f = frac(t * 0.04f + rnd(i, 15)), a = i * 2.39996f + turn * 1.7f, q = 1.2f + 1.8f * rnd(i, 16);
            leaf(m, cos(a) * q, f * high, sin(a) * q, -sin(a), 0.6f, cos(a), 0.6f * sin(PI * f) * out * grow, i + t * 0.2f, WHITE, i % 3 == 0 ? YOUNG : LEAF);
        }
        flower(m, 0, high + 0.35f, 0, -0.55f, 0.85f, 0, 1.9f * pop((t - 14) / 10) * out, ease((t - 14) / 12), turn, WHITE);
        glow(m, 0, high * 0.6f, 0, 2.0f, LIME, 0.45f * out);
        glow(m, 0, high * 0.6f, 0, 0.8f, PALE, 0.6f * out);
        motes(m, 0, 0, 0, 2.5f, high, 18, 117, t, out, PALE);
        clods(m, 0, 0, 0, 4.0f, 2.6f, 0.28f, t / 18, 18, 119);
        snap(m, 0, 1.5f, 0, 0, 1, 0, 4.5f, t / 14, 121);
    }

    /** Vine Serpent, the birth: the ground splits, a great coil winds up and a serpent's head rears out of it facing your foes. */
    private void serpentRise(MagicMesh m, float t, float dur) {
        float out = 1 - smooth((t - dur + 9) / 9), up = pop(t / 12) * out, ground = 0.03f;
        patch(m, 0, ground, 0, 1.6f * ease(t / 5) * (0.4f + 0.6f * out), 0.7f, SOIL, WHITE);
        clods(m, 0, 0, 0, 2.2f, 2.0f, 0.24f, t / 16, 16, 131);
        float high = 2.6f * up, strike = smooth((t - 16) / 5) * (1 - smooth((t - 24) / 5));
        int n = 34;
        for (int i = 0; i < n; i++) {
            float f = i / (n - 1f), a = -2.5f * TAU * (1 - f), rad = (1.25f - 0.8f * f * f) * (1 - smooth((f - 0.8f) / 0.2f) * 0.7f);
            float neck = smooth((f - 0.62f) / 0.38f);
            AX[i] = cos(a) * rad * (1 - neck) + (-0.45f + 0.35f * sin(PI * neck)) * neck + strike * 0.7f * neck; AY[i] = high * f * f * 0.55f + high * f * 0.45f - neck * strike * 0.4f;
            AZ[i] = sin(a) * rad * (1 - neck) + 0.14f * sin(t * 0.25f) * neck; AW[i] = (0.26f + 0.2f * sin(PI * (0.15f + 0.8f * f))) * (0.3f + 0.7f * up);
        }
        vine(m, n, 6, WHITE);
        for (int i = 6; i < n - 4; i += 3) thorn(m, AX[i], AY[i] + AW[i] * 0.8f, AZ[i], AX[i] * 0.25f, 0.34f, AZ[i] * 0.25f, 0.09f * up, THORN_D, THORN_L);
        leaves(m, n, 3, 4, 0.7f * up, t, 133);
        float hx = AX[n - 1] + 0.6f, hy = AY[n - 1] + 0.12f, hz = AZ[n - 1];
        PaintFigure.rest(); PaintFigure.bend(1, 0.75f * smooth((t - 10) / 5) - 0.6f * smooth((t - 22) / 3), 0, 0);
        put(m, HEAD, hx, hy, hz, 0.115f * pop((t - 2) / 10) * out, PI / 2 + 0.22f * sin(t * 0.22f) * (1 - strike), 0.12f * strike);
        glow(m, hx + 0.4f, hy + 0.2f, hz, 0.9f, SUN, 0.3f * up);
        for (int k = 0; k < 7; k++) { float a = TAU * k / 7; leaf(m, cos(a) * 1.0f, 0.1f, sin(a) * 1.0f, cos(a), 0.45f, sin(a), 1.2f * up, 0, WHITE, k % 2 == 0 ? LEAF : YOUNG); }
        m.wave(0, 0.12f, 0, 0, 1, 0, 3.0f, (t - 1) / 12, LIME);
        motes(m, 0, 0, 0, 1.6f, 2.8f, 14, 137, t, out, LIME);
    }

    /** Thicket Wall, the growth: a line of vines shoots up across your front and weaves itself into a lattice. */
    private void wallRise(MagicMesh m, float t, float dur) {
        float out = 1 - smooth((t - dur + 7) / 7);
        for (int k = 0; k < 7; k++) patch(m, 0, 0.02f + k * 0.003f, -2.2f + k * 0.73f, 0.7f * ease((t - Math.abs(k - 3) * 0.6f) / 4) * (0.3f + 0.7f * out), k * 1.7f, SOIL, WHITE);
        for (int k = 0; k < 9; k++) {
            float z = -2.1f + k * 0.525f, grow = pop((t - Math.abs(k - 4) * 0.7f) / 9) * out, dir = k % 2 == 0 ? 1 : -1;
            if (grow <= 0.02f) continue;
            int n = 14;
            float high = (2.5f + 0.45f * rnd(k, 9)) * grow;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f); AX[i] = 0.16f * dir * cos(f * 9 + k); AY[i] = high * f; AZ[i] = z + dir * 0.55f * sin(f * 5.2f + k * 0.4f) * f; AW[i] = 0.2f - 0.11f * f; }
            int all = curl(n, dir * 0.4f, -0.3f, dir, 0.24f * grow, 1.0f, 8);
            vine(m, all, 4, k % 3 == 0 ? 0xFFD8FF9A : WHITE);
            leaves(m, n, 2, 3, 0.62f * grow, t, k + 140);
            for (int i = 3; i < n - 2; i += 4) thorn(m, AX[i], AY[i], AZ[i], -0.3f * dir, 0.1f, 0.2f * ((i & 4) == 0 ? 1 : -1), 0.07f * grow, THORN_D, THORN_L);
            if (k % 2 == 1) flower(m, -0.25f, high * (0.62f + 0.3f * rnd(k, 3)), z, -1, 0.3f, 0, 0.32f * pop((t - 9 - k) / 6) * out, 1, k, k % 4 == 1 ? PINK : WHITE);
        }
        for (int row = 0; row < 3; row++) {                                     // braids that tie the uprights
            float grow = ease((t - 5 - row * 2) / 9) * out;
            if (grow <= 0.05f) continue;
            int n = 20;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), z = -2.2f * grow + 4.4f * grow * f; AX[i] = 0.24f * sin(f * 19 + row * 2); AY[i] = (0.5f + row * 0.8f) * out + 0.18f * sin(f * 9 + row * 3); AZ[i] = z; AW[i] = 0.13f; }
            vine(m, n, 4, WHITE);
        }
        clods(m, 0, 0, 0, 2.6f, 2.4f, 0.22f, t / 15, 18, 141);
        scatter(m, 0, 1.6f, 0, 2.8f, 1.8f, 0.5f, (t - 4) / 18, 14, 143);
        for (int k = -1; k <= 1; k++) glow(m, 0, 0.3f, k * 1.4f, 1.1f, LIME, 0.4f * (1 - smooth((t - 8) / 14)));
    }

    /** Vine Swing, the landing: a ring of vines lashes up all round you and clamps down on whoever stands there. */
    private void landing(MagicMesh m, float t, float dur, float r) {
        float out = 1 - smooth((t - dur + 6) / 6), up = pop(t / 6) * out, clamp = smooth((t - 5) / 7);
        for (int k = 0, many = m.some(10, 7); k < many; k++) {
            float g = TAU * k / many + 0.2f;
            int n = 15;
            for (int i = 0; i < n; i++) {
                float f = i / (n - 1f), a = f * (1.35f + 1.3f * clamp), q = r - sin(a) * r * 0.34f - f * r * 0.12f * clamp, side = 0.3f * sin(f * 6 + k + t * 0.3f) * f;
                AX[i] = cos(g) * q - sin(g) * side; AY[i] = Math.max(0.08f, (1 - cos(a)) * 0.72f - clamp * f * f * 0.5f) * up; AZ[i] = sin(g) * q + cos(g) * side; AW[i] = (0.22f - 0.14f * f) * up;
            }
            int all = curl(n, 0, -1, 0, 0.3f * up, 1.0f, 8);
            vine(m, all, 4, k % 2 == 0 ? WHITE : 0xFFD8FF9A);
            leaves(m, n, 2, 3, 0.7f * up, t, k + 150);
            patch(m, cos(g) * r, 0.02f + k * 0.002f, sin(g) * r, 0.6f * up, g, k % 2 == 0 ? SOIL : MOSS, WHITE);
        }
        m.wave(0, 0.12f, 0, 0, 1, 0, r * 1.15f, t / 10, LIME);
        clods(m, 0, 0, 0, r * 1.1f, 0.9f, 0.14f, t / 14, 16, 157);
        scatter(m, 0, 0.3f, 0, r * 1.2f, 0.8f, 0.5f, t / dur, 16, 159);
    }

    /** Strangling Bloom: vines wind up the foe and draw tight again and again, and a great flower opens over its head and drinks. */
    private void strangle(MagicMesh m, float t, float dur) {
        if (dur < 40) { t *= 40 / Math.max(1, dur); dur = 40; }                  // a short hold (bosses) still shows the whole wind and bloom
        float out = 1 - smooth((t - dur + 7) / 7), wind = ease(t / 12);
        float beat = frac(t / 20f), squeeze = beat < 0.18f ? sin(PI * beat / 0.18f) : 0;
        for (int k = 0; k < 3; k++) {
            float g = TAU * k / 3;
            int n = 30;
            for (int i = 0; i < n; i++) {
                float f = i / (n - 1f) * wind, a = g + f * 8.4f + t * 0.02f, q = (0.72f - 0.14f * squeeze) * (1 + 0.9f * Math.max(0, 1 - f * 6));
                AX[i] = cos(a) * q; AY[i] = f * (1.75f + 0.12f * k); AZ[i] = sin(a) * q; AW[i] = (0.13f - 0.04f * f) * out;
            }
            vine(m, n, 4, k == 1 ? 0xFFD8FF9A : WHITE);
            leaves(m, n, 4, 5, 0.55f * out, t, k + 160);
            int s = 9;                                                          // roots that grip the ground
            for (int i = 0; i < s; i++) { float f = i / (s - 1f) * wind, q = 0.8f + 1.3f * f; AX[i] = cos(g + 0.5f + sin(f * 7) * 0.25f) * q; AY[i] = 0.1f + 0.3f * sin(PI * f); AZ[i] = sin(g + 0.5f + sin(f * 7) * 0.25f) * q; AW[i] = (0.16f - 0.12f * f) * out; }
            vine(m, s, 4, WHITE);
            patch(m, cos(g) * 1.4f, 0.02f + k * 0.003f, sin(g) * 1.4f, 0.75f * wind * out, g, MOSS, WHITE);
        }
        float open = pop((t - 10) / 14), by = 3.15f - 0.12f * squeeze + 0.06f * sin(t * 0.13f);
        int s = 8;
        for (int i = 0; i < s; i++) { float f = i / (s - 1f); AX[i] = 0.6f * sin(PI * f) + 0.45f * f; AY[i] = 1.4f + (by - 1.5f) * f * wind; AZ[i] = 0.3f * sin(PI * f); AW[i] = 0.2f * out; }
        vine(m, s, 5, WHITE);
        PaintFigure.rest();
        for (int k = 0; k < 6; k++) {
            float g = TAU * k / 6, a = -1.4f + 1.32f * open - 0.22f * squeeze * open + 0.04f * sin(t * 0.3f + k);
            PaintFigure.bend(1 + k, a * cos(g), 0, -a * sin(g));
        }
        put(m, BLOOM, 0.4f, by, 0, 0.1f * pop((t - 6) / 10) * out * (1 + 0.06f * squeeze), -PI / 2, 0.95f);
        for (int i = 0, n = m.some(14, 7); i < n; i++) {                        // life pulled up out of the foe into the flower
            float f = frac(t * 0.06f + i / (float) n), a = i * 2.39996f + f * 4, q = 0.55f * sin(PI * f) + 0.12f;
            float on = out * smooth((t - 14) / 6) * sin(PI * f);
            m.sprite(SPARK, true, cos(a) * q + 0.2f * f, 1.0f + (by - 1.0f) * f, sin(a) * q, 0.2f * on, t * 0.2f, i % 2 == 0 ? PINK : PALE);
        }
        glow(m, 0.2f, by, 0, 1.6f, PINK, 0.35f * open * out);
        if (squeeze > 0 && t > 4) m.wave(0, 1.0f, 0, 0, 1, 0, 1.8f, beat / 0.18f, LIME);
        clods(m, 0, 0, 0, 2.0f, 1.4f, 0.17f, t / 12, 12, 167);
        scatter(m, 0, by, 0, 2.6f, 1.4f, 0.45f, (t - 11) / 20, 10, 169);
    }

    /** Lash Barrage: whips of vine rise in a ring about you and crack outward one after another. */
    private void barrage(MagicMesh m, float t, float dur, float r) {
        float out = 1 - smooth((t - dur + 8) / 8), far = Math.max(5.4f, r);
        for (int k = 0, many = m.some(7, 5); k < many; k++) {
            float g = TAU * k / many + 0.45f, rise = pop((t - k) / 6) * out * (1 - 0.35f * Math.max(0, -cos(g))), q0 = 2.7f;
            if (rise <= 0.02f) continue;
            float beat = frac((t + k * 5.3f) / 17f), rear = smooth(beat / 0.55f), crack = ease((beat - 0.55f) / 0.18f), back = smooth((beat - 0.8f) / 0.2f);
            float c = crack * (1 - back), aim = g + 0.35f * sin(k * 7 + (int) ((t + k * 5.3f) / 17f) * 2.3f);
            int n = 18;
            for (int i = 0; i < n; i++) {
                float f = i / (n - 1f), along = mix(-0.5f * rear * sin(PI * f) + 0.25f * f, (far - q0) * f, c);
                float up = mix(2.1f * f - 0.3f * rear * f * f, 1.25f * sin(PI * Math.min(1, f * 0.93f)) + 0.1f, c) + sin(f * 9 - t * 1.3f + k) * 0.18f * f;
                float a = mix(g, aim, f * c), side = sin(f * 7 - t * 0.9f + k * 2) * 0.35f * f * (1 - c);
                AX[i] = cos(a) * (q0 + along) - sin(a) * side; AY[i] = Math.max(0.05f, up) * rise; AZ[i] = sin(a) * (q0 + along) + cos(a) * side; AW[i] = (0.19f - 0.13f * f) * rise;
            }
            rope(m, n, 0.1f, 3, t * 0.4f + k);
            leaves(m, n, 3, 3, 0.55f * rise, t, k + 170);
            float tx = AX[n - 1], ty = AY[n - 1], tz = AZ[n - 1];
            leaf(m, tx, ty, tz, cos(g), c > 0.5f ? -0.2f : 0.3f, sin(g), 0.45f * rise, 0, WHITE, LEAF);
            if (crack > 0.02f && back < 0.7f) {
                for (int i = 6; i < n; i++) m.point(AX[i], AY[i] + 0.2f, AZ[i], 0.3f, alpha(LIME, 0.5f * (1 - crack * 0.6f) * (1 - back) * f(i, n)));
                m.ribbon(STREAK, true, 1, t * 0.2f);
            }
            snap(m, tx, ty + 0.2f, tz, cos(g), 0.3f, sin(g), 1.5f, (beat - 0.68f) / 0.28f, k + 173);
            clods(m, tx, 0, tz, 1.0f, 1.3f, 0.14f, (beat - 0.68f) / 0.3f, 6, k + 180);
            patch(m, cos(g) * q0, 0.02f + k * 0.002f, sin(g) * q0, 0.65f * rise, g, SOIL, WHITE);
        }
        scatter(m, 0, 0.5f, 0, far, 0.7f, 0.4f, frac(t / 30f), 12, 187);
    }

    /** Vine Whirl: long vines fling round you in a wheel, waist high, and hurl everything outward. */
    private void whirl(MagicMesh m, float t, float dur, float r) {
        float out = 1 - smooth((t - dur + 6) / 6), reach = ease(t / 8), turn = t * 0.42f;
        for (int k = 0, many = m.some(6, 4); k < many; k++) {
            float g = TAU * k / many + turn;
            int n = 22;
            for (int i = 0; i < n; i++) {
                float f = i / (n - 1f), q = 0.9f + (r - 0.9f) * f * reach, a = g - 1.75f * f;
                AX[i] = cos(a) * q; AY[i] = (0.25f + 0.45f * sin(PI * f * 0.9f) + 0.12f * sin(f * 8 - t * 0.9f + k)) * out; AZ[i] = sin(a) * q; AW[i] = (0.22f - 0.14f * f) * out;
            }
            rope(m, n, 0.1f, 3.5f, -t * 0.5f);
            leaves(m, n, 4, 4, 0.6f * out, t, k + 190);
            float a = g - 1.75f;
            flower(m, AX[n - 1], AY[n - 1] + 0.1f, AZ[n - 1], cos(a), 0.8f, sin(a), 0.5f * out * reach, 1, t * 0.5f, WHITE);
            for (int i = 0; i < 12; i++) { float f = i / 11f, q = (r - 0.3f) * reach * (0.75f + 0.05f * f), b = g - 1.75f + 1.5f * (1 - f) - 0.2f; m.point(cos(b) * q, 0.9f * out, sin(b) * q, 0.3f * f * out, alpha(PALE, 0.4f * f * out)); }
            m.ribbon(STREAK, true, 1.5f, -t * 0.2f);
        }
        m.wave(0, 0.15f, 0, 0, 1, 0, r * 1.15f, t / 14, LIME);
        clods(m, 0, 0, 0, r, 0.7f, 0.12f, t / 18, 20, 197);
        scatter(m, 0, 0.5f, 0, r * 1.25f, 0.6f, 0.42f, (t - 3) / (dur - 3), 22, 199);
    }

    /** Creeping Overgrowth: a carpet of moss and runners crawls out over the ground and breaks into flower. */
    private void overgrowth(MagicMesh m, float t, float dur, float r) {
        float out = 1 - smooth((t - dur + 14) / 12);
        for (int i = 0, n = m.some(44, 24); i < n; i++) {
            float q = r * (float) Math.sqrt((i + 0.5f) / n) * 0.92f, a = i * 2.39996f, grow = pop((t - q / r * 22) / 8) * out;
            patch(m, cos(a) * q, 0.015f + (i % 11) * 0.004f, sin(a) * q, (0.65f + 0.65f * rnd(i, 3)) * grow, a * 3, MOSS, i % 3 == 0 ? 0xFFC8F0A0 : WHITE);
        }
        for (int k = 0, many = m.some(9, 6); k < many; k++) {                  // runners that wind outward and roll up at the tip
            float g = TAU * k / many + rnd(k, 5) * 0.3f, grow = ease((t - 2) / 26);
            int n = 18;
            for (int i = 0; i < n; i++) {
                float f = i / (n - 1f) * grow, q = r * 0.93f * f, a = g + sin(f * 8 + k * 2) * 0.28f + f * 0.5f;
                AX[i] = cos(a) * q; AY[i] = (0.12f + 0.3f * Math.max(0, sin(f * 17 + k)) + 0.05f * sin(t * 0.12f + f * 9)) * out; AZ[i] = sin(a) * q; AW[i] = (0.17f - 0.09f * f) * out;
            }
            int all = curl(n, 0, 1, 0, 0.55f * grow * out, 1.4f, 10);
            vine(m, all, 4, k % 2 == 0 ? WHITE : 0xFFD8FF9A);
            leaves(m, n, 2, 2, 0.55f * out, t * 0.3f, k + 200);
        }
        for (int i = 0, n = m.some(30, 16); i < n; i++) {
            float q = r * (float) Math.sqrt(rnd(i, 11)) * 0.95f, a = i * 2.39996f + 1, born = 6 + q / r * 22 + 14 * rnd(i, 12);
            float grow = pop((t - born) / 7) * out, high = 0.2f + 0.45f * rnd(i, 13);
            flower(m, cos(a) * q, high * grow, sin(a) * q, sin(a) * 0.25f, 1, cos(a) * 0.25f, (0.3f + 0.18f * rnd(i, 14)) * grow, ease((t - born) / 14), a, i % 5 == 0 ? SUN : i % 3 == 0 ? PINK : WHITE);
        }
        for (int k = 0; k < 6; k++) {                                           // shoots that snatch at ankles
            float g = TAU * k / 6 + 0.55f, q = r * (0.45f + 0.3f * rnd(k, 17)), grow = pop((t - 18 - k * 2) / 10) * out;
            if (grow <= 0.02f) continue;
            int n = 8;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), sw = sin(t * 0.2f + k + f * 4) * 0.2f * f; AX[i] = cos(g) * q + sw; AY[i] = f * 2.3f * grow; AZ[i] = sin(g) * q - sw; AW[i] = (0.14f - 0.07f * f) * grow; }
            int all = curl(n, cos(g + 1.6f), 0, sin(g + 1.6f), 0.34f * grow, 1.3f, 11);
            vine(m, all, 4, WHITE);
        }
        motes(m, 0, 0.1f, 0, r, 1.6f, 22, 207, t, out * smooth((t - 16) / 10), PALE);
        if (t < 30) m.wave(0, 0.1f, 0, 0, 1, 0, r * 1.05f, t / 30, LIME);
    }

    // ------------------------------------------------------------------ bursts (round a point in the air or round a body)
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        switch (spell) {
            case 0 -> dartHit(m, t, dur, p);
            case 4 -> mantle(m, t, dur);
            case 13 -> sapHit(m, t, dur, p);
            default -> { return false; }
        }
        return true;
    }

    /** Thorn Dart, the end: the thorn bursts into a star of long thorns and whipping shoots, and drips venom. */
    private void dartHit(MagicMesh m, float t, float dur, float p) {
        float e = t / dur, out = 1 - smooth((e - 0.65f) / 0.35f), g = pop(t / 5) * out;
        for (int i = 0, n = m.some(14, 8); i < n; i++) {
            float x = way(i, n, 0) * 0.6f, y = way(i, n, 1) + 0.15f, z = way(i, n, 2), d = 0.25f + 0.8f * ease(e * 2), l = (0.9f + 0.8f * rnd(i, 3)) * p * g;
            thorn(m, x * d * p, y * d * p, z * d * p, x * l, y * l, z * l, 0.2f * p * out, THORN_D, THORN_L);
        }
        for (int k = 0; k < 6; k++) {
            float a = TAU * k / 6 + 0.5f;
            int n = 10;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f) * ease(t / 7), q = f * 2.4f * p; AX[i] = 0.45f * sin(f * 4 + k); AY[i] = sin(a) * q + 0.35f * sin(f * 7 + k) * f; AZ[i] = cos(a) * q; AW[i] = (0.3f - 0.16f * f) * p * out; }
            flower(m, AX[n - 1] - 0.2f, AY[n - 1], AZ[n - 1], -1, 0.2f, 0, 0.5f * p * g, ease(t / 6), k, k % 2 == 0 ? WHITE : CORAL);
            int all = curl(n, 1, 0.3f, 0, 0.55f * p * g, 1.1f, 8);
            vine(m, all, 4, 0xFFD8FF9A);
            leaves(m, n, 2, 3, 0.95f * p * g, t, k + 210);
        }
        for (int i = 0, n = m.some(10, 5); i < n; i++) {                        // venom drops
            float a = i * 2.39996f, d = (0.4f + 1.2f * rnd(i, 7)) * p * ease(e), y = 0.2f + (1.4f * rnd(i, 8) - 0.3f) * p * ease(e) - 1.4f * e * e, s = (0.1f + 0.08f * rnd(i, 9)) * p * (1 - e);
            if (s < 0.02f) continue;
            FlowWet.dye(0xFF34105E, 0xFFB060EE, 0xFFF6E8FF); FlowWet.glob(m, cos(a) * d, y, sin(a) * d, cos(a), 1 - 3 * e, sin(a), s, 0.9f, t, i, 7, 1);
        }
        snap(m, 0, 0.2f, 0, 1, 0, 0, 2.8f * p, t / 10, 213);
        scatter(m, 0, 0.2f, 0, 2.8f * p, 2.2f, 0.6f * p, e, 14, 215);
    }

    /** Thorn Mantle: two thorned vines wind up out of the ground and keep turning about your body, below the eyes. */
    private void mantle(MagicMesh m, float t, float dur) {
        float out = 1 - smooth((t - dur + 14) / 14), grow = ease(t / 18), turn = t * 0.07f, ground = -1f;
        for (int k = 0; k < 2; k++) {
            int n = 34;
            for (int i = 0; i < n; i++) {
                float f = i / (n - 1f) * grow, a = k * PI + turn + f * TAU * 1.1f, q = 1.3f - 0.22f * sin(PI * f) + 0.04f * sin(t * 0.2f + f * 12);
                AX[i] = cos(a) * q; AY[i] = ground + 0.1f + f * 1.05f * (0.3f + 0.7f * out); AZ[i] = sin(a) * q; AW[i] = (0.15f - 0.05f * f) * out;
            }
            vine(m, n, 5, k == 0 ? WHITE : 0xFFD8FF9A);
            for (int i = 2; i < n - 1; i += 2) thorn(m, AX[i], AY[i], AZ[i], AX[i] * 0.33f, 0.1f * ((i & 2) - 1), AZ[i] * 0.33f, 0.09f * out * grow, THORN_D, THORN_L);
            leaves(m, n, 3, 7, 0.48f * out, t, k + 220);
            flower(m, AX[n - 1], AY[n - 1], AZ[n - 1], AX[n - 1], 0.9f, AZ[n - 1], 0.3f * pop((t - 16) / 8) * out, 1, t * 0.05f, k == 0 ? WHITE : PINK);
        }
        for (int k = 0; k < 6; k++) {                                           // the shoots at the feet, and their leaf guards
            float a = TAU * k / 6 - turn, g = pop((t - k) / 10) * out;
            if (g <= 0.02f) continue;
            int n = 7;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f); AX[i] = cos(a) * (1.25f + 0.35f * f); AY[i] = ground + 0.1f + 0.9f * f * g; AZ[i] = sin(a) * (1.25f + 0.35f * f); AW[i] = (0.13f - 0.06f * f) * g; }
            int all = curl(n, cos(a), 0, sin(a), 0.24f * g, 1.1f, 9);
            vine(m, all, 4, WHITE);
            patch(m, cos(a) * 1.25f, ground + 0.02f + k * 0.003f, sin(a) * 1.25f, 0.34f * g, a, SOIL, WHITE);
        }
        m.wave(0, ground + 0.1f, 0, 0, 1, 0, 3.0f, t / 14, LIME);
        clods(m, 0, ground, 0, 2.0f, 1.2f, 0.15f, t / 14, 14, 223);
        motes(m, 0, ground, 0, 1.6f, 1.7f, 10, 225, t, out * grow, LIME);
    }

    /** Sapping Vine, the bite: tendrils close over the spot, then beads of life stream back toward you (-x). */
    private void sapHit(MagicMesh m, float t, float dur, float p) {
        float e = t / dur, out = 1 - smooth((e - 0.72f) / 0.28f), shut = ease(t / 8), g = pop(t / 6) * out;
        float R = 2.9f * p;
        for (int k = 0; k < 7; k++) {
            float a = TAU * k / 7 + 0.2f;
            int n = 14;
            for (int i = 0; i < n; i++) {
                float f = i / (n - 1f), b = f * (1.2f + 1.7f * shut), q = sin(b) * R * (1.15f - 0.25f * shut);
                AX[i] = -cos(b) * R; AY[i] = sin(a + f) * q; AZ[i] = cos(a + f) * q; AW[i] = (0.42f - 0.26f * f) * p * out;
            }
            int all = curl(n, -AX[n - 1], -AY[n - 1], -AZ[n - 1], 0.3f * p * g, 1.0f, 7);
            vine(m, all, 4, k % 2 == 0 ? WHITE : 0xFFD8FF9A);
            leaves(m, n, 2, 3, 1.0f * p * g, t, k + 230);
            flower(m, AX[n / 2] - 0.3f, AY[n / 2] * 1.1f, AZ[n / 2] * 1.1f, -1, 0, 0, 0.55f * p * g, ease(t / 10), k, k % 2 == 0 ? PINK : WHITE);
        }
        flower(m, 0.1f, 0, 0, -1, 0.1f, 0, 1.5f * p * g, 1 - 0.55f * shut, t * 0.1f, CORAL);            // the drinking bloom, closing on what it caught
        for (int i = 0, n = m.some(16, 8); i < n; i++) {                        // life running home
            float f = frac(t * 0.06f + i / (float) n), a = i * 2.39996f + f * 3, q = (1 - f) * 1.1f * p + 0.1f, on = smooth((t - 5) / 4) * out * sin(PI * f);
            float x = -f * 4.6f, y = sin(a) * q * 0.6f + 0.3f * f, z = cos(a) * q * 0.6f;
            glow(m, x, y, z, 0.42f * on, i % 2 == 0 ? PINK : SAP, 0.9f);
            m.streak(STREAK, true, x + 0.7f, y, z, -0.7f, 0, 0, 0.1f * on, alpha(SAP, 0), alpha(PALE, on));
        }
        snap(m, 0, 0, 0, 1, 0, 0, 3.4f * p, t / 9, 233);
        glow(m, 0, 0, 0, 1.3f * p, PINK, 0.5f * out);
    }
}
