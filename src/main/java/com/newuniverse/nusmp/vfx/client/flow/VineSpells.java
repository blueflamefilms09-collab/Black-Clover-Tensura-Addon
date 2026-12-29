package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Vine Magic: thick barked vines braided and thorned, broad leaves, small flowers; they whip, coil, haul and burst out of broken soil. */
final class VineSpells extends MagicArt {
    private static final String[] PAGES = {"attribute_bolt", "attribute_cut", "attribute_field", "attribute_domain", "attribute_guard", "vine_serpent", "vine_wall", "vine_swing",
        "strangling_bloom", "lash_barrage", "hooking_vine", "thrashing_vines", "vine_whirl", "sapping_vine", "creeping_overgrowth", "ultimate_vine"};
    private static final int BOLT = 0, CUT = 1, FIELD = 2, DOMAIN = 3, GUARD = 4, SERPENT = 5, WALL = 6, SWING = 7, BLOOM_P = 8, LASH = 9, HOOKING = 10, THRASH = 11, WHIRL = 12, SAP_P = 13, CREEP = 14, ULTIMATE = 15;
    private static final float W0 = 192, W1 = 448;
    private static final PaintFigure DART = fg("dart"), HOOK = fg("hook"), HEAD = fg("serpent"), BLOOM = fg("bloom"), BUD = fg("bud");
    private static PaintFigure fg(String s) { return new PaintFigure("vine_" + s, picture("magic_kit_vine")); }
    private static final int LIME = 0xFFB6FF5A, PALE = 0xFFF0FFC8, PINK = 0xFFFF86B0, SUN = 0xFFFFDC40, CORAL = 0xFFFF7468, LIGHT = 0xFFD8FF9A, THORN_D = 0xFF6A5024, THORN_L = 0xFFF2E4A8;
    private static final int BARK = 0, LEAF = 32, YOUNG = 64, PETAL = 96, MOSS = 112, SOILS = 144, SOLID = 192;
    @Override String[] pages() { return PAGES; }
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        G = -1.5f; if (len < 0.6f) { sprouts(m, HX, HY, HZ, 0.3f, t, dur); return true; }
        switch (spell) { case BOLT -> darts(m, t, dur, len); case CUT -> whip(m, t, dur, len); case FIELD -> roots(m, t, dur, len); case SWING -> swing(m, t, dur, len); case BLOOM_P -> reach(m, t, dur, len);
            case HOOKING -> hook(m, t, dur, len); case THRASH -> thrash(m, t, dur, len); case SAP_P -> sap(m, t, dur, len); default -> { return false; } } return true;
    }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        G = 0.02f;
        if (dur <= 22.5f && (r < 1.79f || spell == WHIRL)) { sprouts(m, 0, G, 0, 0.55f, t, dur); return true; }   // the cast circle every cast sends to the feet
        switch (spell) { case FIELD -> field(m, t, dur, Math.max(2.5f, Math.min(7, r))); case DOMAIN -> maelstrom(m, t, dur, Math.max(3, Math.min(8, r))); case SERPENT -> serpent(m, t, dur); case WALL -> wall(m, t, dur);
            case CUT -> cutHit(m, t, dur); case SWING -> anchor(m, t, dur, Math.max(2.4f, Math.min(5, r))); case BLOOM_P -> bloom(m, t, dur); case LASH -> lash(m, t, dur, Math.max(4, Math.min(8, r)));
            case WHIRL -> whirl(m, t, dur, Math.max(3.5f, Math.min(8, r))); case CREEP -> creep(m, t, dur, Math.max(4, Math.min(9, r))); case SAP_P -> drink(m, t, dur); case ULTIMATE -> jungle(m, t, dur); default -> { return false; } } return true;
    }
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        G = -0.97f;
        switch (spell) { case BOLT -> dartHit(m, t, dur); case GUARD -> mantle(m, t, dur); case SAP_P -> drink(m, t, dur); default -> { return false; } } return true;
    }
    @Override float blow(int spell, float dur) { return switch (spell) { case ULTIMATE -> dur > 200 ? 170 : -1; default -> -1; }; }
    static final int WHITE = 0xFFFFFFFF, DUST = 0xFF8E7F70, MUD = 0xFF5A4238, SOIL = 0xFF6B4A32, TURF = 0xFF5C8A3A;
    static final float TAU = 6.2832f, PI = 3.1416f;
    static final int KIT = picture("magic_kit_vine");
    /** Where the ground lies in the frame that is drawn. */
    private static float G = -1.5f;
    /** Where in the frame of a cast (from the eyes along the look) the right hand is. */
    private static final float HX = 0.70f, HY = -0.34f, HZ = 0.36f;
    private static final float[] SEE = new float[10], Q = new float[20]; private static final int[] C = new int[4];
    private static final int MOST = 40;
    private static final float[] PX = new float[MOST], PY = new float[MOST], PZ = new float[MOST], PW = new float[MOST], PL = new float[MOST]; private static int n;
    private static boolean own(MagicMesh m, float x, float z) { return Math.abs(m.eye(0) - x) < 0.7f && Math.abs(m.eye(2) - z) < 0.6f; }
    private static int shade(int c, float k) { return c & 0xFF000000 | Math.min(255, (int) ((c >> 16 & 255) * k)) << 16 | Math.min(255, (int) ((c >> 8 & 255) * k)) << 8 | Math.min(255, (int) ((c & 255) * k)); }
    private static float mid(float t, float a, float b) { return clamp((t - a) / (b - a)); }
    /** A small picture of the sheet (its corner u, v and size in pixels) that turns to the eye; {@code turn} rolls it. */
    private static void bit(MagicMesh m, float x, float y, float z, float half, float tall, float turn, int u, int v, int w, int h, int tone) {
        if (half < 0.008f) return; m.facing(x, y, z, SEE); float c = cos(turn), s = sin(turn);
        for (int i = 0; i < 4; i++) { float a = i == 1 || i == 2 ? 1 : -1, b = i > 1 ? 1 : -1, A = (a * c - b * s) * half, B = (a * s + b * c) * tall; Q[i * 5] = x + SEE[3] * A + SEE[6] * B; Q[i * 5 + 1] = y + SEE[7] * B; Q[i * 5 + 2] = z + SEE[5] * A + SEE[8] * B; Q[i * 5 + 3] = (u + (a > 0 ? w - 0.05f : 0.05f)) / 512; Q[i * 5 + 4] = (v + (b > 0 ? 0.05f : h - 0.05f)) / 512; C[i] = tone; }
        m.face(KIT, false, Q, C);
    }
    /** A picture of the sheet lying on the ground, {@code left} of it (its thin parts go first). */
    private static void lay(MagicMesh m, float x, float y, float z, float half, float turn, int u, int v, int w, int tone, float left) {
        if (half < 0.02f || left <= 0.01f) return; for (int i = 0; i < 4; i++) { float a = turn + (i + 0.5f) * PI / 2, r = half * 1.4142f; Q[i * 5] = x + cos(a) * r; Q[i * 5 + 1] = y; Q[i * 5 + 2] = z + sin(a) * r; Q[i * 5 + 3] = (u + (i == 0 || i == 3 ? w - 0.05f : 0.05f)) / 512; Q[i * 5 + 4] = (v + (i < 2 ? w - 0.05f : 0.05f)) / 512; C[i] = alpha(tone, left); }
        m.face(KIT, false, Q, C);
    }
    /** A clod of the meadow or a stone: a little cube in plain colours, lit from above; {@code W0}: the white spot of the sheet. */
    private static void cube(MagicMesh m, float x, float y, float z, float half, float a, float b, int side, int top) {
        half *= debris(m, x, y, z); if (half < 0.015f) return; float ca = cos(a), sa = sin(a), cb = cos(b), sb = sin(b);
        for (int f = 0; f < 6; f++) { float ny = 0; for (int k = 0; k < 4; k++) { float p = k == 1 || k == 2 ? 1 : -1, q = k > 1 ? 1 : -1, g = f % 2 == 0 ? 1 : -1, X = f < 2 ? g : p, Y = f < 2 ? q : f < 4 ? g : q, Z = f < 2 ? p : f < 4 ? q : g, X2 = X * ca - Z * sa, Z2 = X * sa + Z * ca, Y2 = Y * cb - Z2 * sb, Z3 = Y * sb + Z2 * cb; Q[k * 5] = x + X2 * half; Q[k * 5 + 1] = y + Y2 * half; Q[k * 5 + 2] = z + Z3 * half; Q[k * 5 + 3] = (W0 + 4f) / 512; Q[k * 5 + 4] = (W1 + 4f) / 512; ny += Y2 * 0.25f; }
            int c = shade(f == 2 ? top : side, 0.72f + 0.30f * ny + 0.05f * (f % 3)); for (int k = 0; k < 4; k++) C[k] = c; m.face(KIT, false, Q, C); }
    }
    /** Clods torn out of the ground: up, over and down again; they roll to a stop and sink away. {@code e} ticks since. */
    private static void clods(MagicMesh m, float x, float z, float e, float stay, int many, float from, float far, float up, float size, int salt) {
        if (e < 0 || e > stay) return; for (int i = 0, k = m.some(many, many / 2); i < k; i++) { float a = TAU * (i + rnd(i, salt)) / k, T = 7 + 7 * rnd(i, salt + 1), q = e / T, h = up * (0.4f + 0.6f * rnd(i, salt + 2)), s = size * (0.5f + 0.7f * rnd(i, salt + 3)) * (1 - smooth((e - stay * (0.7f + 0.3f * rnd(i, salt + 4)) + 4) / 4)), d = from + far * (0.3f + 0.7f * rnd(i, salt + 5)) * (q < 1 ? q : 1 + 0.12f * ease(q - 1)), y = G + s * 0.8f + (q < 1 ? h * 4 * q * (1 - q) : 0), g = Math.min(e, T) * (0.3f + 0.3f * rnd(i, salt + 6)); cube(m, x + cos(a) * d, y, z + sin(a) * d, s, g + i, g * 1.3f, SOIL, i % 2 == 0 ? TURF : SOIL); }
    }
    private static void dust(MagicMesh m, float x, float y, float z, float half, int i, float left) { m.sprite(SMOKE, false, x, y, z, half, i * 1.7f, alpha(blend(DUST, MUD, rnd(i, 9)), left)); }
    private static void ringDust(MagicMesh m, float x, float z, float r, float e, float life, int many, int salt) { if (e < 0) return; for (int i = 0, k = m.some(many, many / 2); i < k; i++) { float q = e / (life * (0.7f + 0.3f * rnd(i, salt))); if (q >= 1) continue; float a = TAU * (i + rnd(i, salt + 1)) / k, d = r * (0.6f + 0.6f * ease(q)); dust(m, x + cos(a) * d, G + 0.15f + 0.5f * q, z + sin(a) * d, r * (0.12f + 0.20f * q), i, 0.7f * (1 - q)); } }
    /** A figure from Blender with its own x axis along X and its height along Y ({@code tall} stretches it, {@code flip} -1 mirrors it), each side lit as it turns to the sky. Bends set before are used and cleared. */
    private static void place(MagicMesh m, PaintFigure f, float x, float y, float z, float Xx, float Xy, float Xz, float Yx, float Yy, float Yz, float size, float tall, float flip) {
        float Zx = Xy * Yz - Xz * Yy, Zy = Xz * Yx - Xx * Yz, Zz = Xx * Yy - Xy * Yx; int from = m.quads(); f.draw(m, 0, 0, 0, size, 0, 0, -999, 999, 1, WHITE); PaintFigure.rest();
        for (int p = from * 12; p < m.quads() * 12; p += 3) { float a = m.pos[p] * flip, b = m.pos[p + 1] * tall, c = m.pos[p + 2]; m.pos[p] = x + Xx * a + Yx * b + Zx * c; m.pos[p + 1] = y + Xy * a + Yy * b + Zy * c; m.pos[p + 2] = z + Xz * a + Yz * b + Zz * c; }
        lit(m, from);
    }
    private static void lit(MagicMesh m, int from) {
        for (int i = from; i < m.quads(); i++) { int p = i * 12; float ax = m.pos[p + 3] - m.pos[p], ay = m.pos[p + 4] - m.pos[p + 1], az = m.pos[p + 5] - m.pos[p + 2], bx = m.pos[p + 9] - m.pos[p], by = m.pos[p + 10] - m.pos[p + 1], bz = m.pos[p + 11] - m.pos[p + 2], nx = ay * bz - az * by, ny = az * bx - ax * bz, nz = ax * by - ay * bx, l = 1 / Math.max(1e-9f, (float) Math.sqrt(nx * nx + ny * ny + nz * nz)); if (nx * (m.eye(0) - m.pos[p]) + ny * (m.eye(1) - m.pos[p + 1]) + nz * (m.eye(2) - m.pos[p + 2]) < 0) l = -l;
            float k = 0.60f + 0.50f * clamp(0.42f - 0.30f * nx * l + 0.66f * ny * l + 0.28f * nz * l); for (int c = i * 4; c < i * 4 + 4; c++) m.col[c] = shade(m.col[c], k); }
    }
    private static final float[] AX = new float[40], AY = new float[40], AZ = new float[40], AW = new float[40];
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
    /** Pale thorns standing off the path, turning round it. */
    private static void thorns(MagicMesh m, int n, int every, float size, int salt) {
        for (int i = 2; i < n - 1; i += every) {
            float a = i * 2.1f + salt;
            leaf(m, AX[i], AY[i], AZ[i], cos(a), 0.3f + sin(a * 1.7f), sin(a), size, a, THORN_L, SOLID);
        }
    }
    // ---------------------------------------------------------------- shared vine shapes
    private static float out(float t, float dur, float fade) { return 1 - smooth((t - dur + fade) / fade); }
    /** A vine from a to b with a rise in its middle, grown to {@code grow}; fills the path, returns its points. */
    private static int path(float x0, float y0, float z0, float x1, float y1, float z1, float arch, float wob, float w0, float w1, float grow, float t, int n, int salt) {
        float dx = x1 - x0, dz = z1 - z0, l = Math.max(0.01f, len(dx, 0, dz)), sx = -dz / l, sz = dx / l; if (len(dx, 0, dz) < 0.05f) { sx = 1; sz = 0; }
        for (int i = 0; i < n; i++) { float f = grow * i / (n - 1f), a = sin(PI * f), g = sin(f * 9 + salt * 1.7f - t * 0.25f) * wob * a, q = i / (n - 1f);
            AX[i] = x0 + dx * f + sx * g; AY[i] = y0 + (y1 - y0) * f + arch * a + cos(f * 7 + salt - t * 0.2f) * wob * 0.6f * a; AZ[i] = z0 + dz * f + sz * g; AW[i] = w0 + (w1 - w0) * q; }
        return n;
    }
    /** A thick single stem with leaves and thorns. */
    private static void stem(MagicMesh m, int n, float leaf, float thorn, float t, int salt, int tone) {
        if (AW[0] < 0.012f) return; vine(m, n, 4, tone); if (leaf > 0.04f) leaves(m, n, 2 + salt % 2, 4, leaf, t, salt); if (thorn > 0.02f) thorns(m, n, 3, thorn, salt);
    }
    /** Soil broken where a vine comes up. */
    private static void burstSoil(MagicMesh m, float x, float z, float r, float e, float life, int salt) {
        if (e < 0) return; float left = 1 - smooth((e - life + 8) / 8); patch(m, x, G + 0.012f + salt % 5 * 0.001f, z, r * pop(e / 3), salt * 0.7f, SOILS, alpha(0xFFFFFFFF, left)); clods(m, x, z, e, 14, 5, r * 0.3f, r * 1.1f, 0.6f, r * 0.17f, salt); ringDust(m, x, z, r * 0.8f, e, 9, 4, salt);
    }
    private static void sprouts(MagicMesh m, float x, float y, float z, float r, float t, float dur) {
        float on = pop(t / 4) * out(t, dur, 6); if (on < 0.05f) return;
        for (int i = 0; i < 4; i++) { float a = i * PI / 2 + t * 0.05f; int n = path(x, y - 0.1f, z, x + cos(a) * r * on, y + r * on, z + sin(a) * r * on, 0.1f, 0.05f, 0.03f, 0.012f, 1, t, 10, i); n = curl(n, cos(a), 1, sin(a), 0.07f, 0.9f, 8); vine(m, n, 3, LIGHT); }
    }

    // ---------------------------------------------------------------- casts (eye at 0, along +x, ground G)
    /** Thorn Dart: three great thorns, each on a vine that tears up out of the ground at the caster's side. */
    private static void darts(MagicMesh m, float t, float dur, float len) {
        float left = out(t, dur, 6); float reach = Math.max(3, Math.min(len, 16));
        for (int k = 0; k < 3; k++) { float e = t - k * 2.2f; if (e < 0) continue; float go = ease(e / 9), side = k == 0 ? 1.0f : k == 1 ? -1.1f : 0.45f, x = 1.4f + (reach - 1.4f) * go, y = -0.5f - 0.15f * k + sin(PI * go) * (0.5f + 0.3f * k), z = side * (1 - go) + 0.3f * (k - 1) * go;
            int n = path(1.3f, G, side * 1.2f, x - 0.5f * go, y, z, 0.25f, 0.28f, 0.14f * left, 0.07f * left, Math.max(0.05f, go), t, 20, k); stem(m, n, 0.55f * left, 0.1f * left, t, k, k == 1 ? LIGHT : WHITE);
            if (e < 10) fly(m, DART, x, y, z, 1, 0.12f * cos(PI * go), -side * 0.1f * (1 - go), 0.12f * pop(e / 3), e * 0.8f);
            burstSoil(m, 1.3f, side * 1.2f, 0.45f, e, dur - k * 2, k + 2); }
    }
    /** The dart goes in: thorns stand out every way, a knot of vine grips and a flower opens. */
    private static void dartHit(MagicMesh m, float t, float dur) {
        float left = out(t, dur, 6), on = pop(t / 4);
        for (int i = 0; i < 9; i++) { float a = i * 2.4f, u = 0.9f - 2f * (i + 0.5f) / 9, q = (float) Math.sqrt(1 - u * u); fly(m, DART, cos(a) * q * 0.75f * on, u * 0.75f * on + 0.1f, sin(a) * q * 0.75f * on, cos(a) * q, u, sin(a) * q, 0.055f * on * left, i); }
        for (int k = 0; k < 3; k++) { int n = 16; for (int i = 0; i < n; i++) { float a = TAU * i / (n - 1f) + k * 2.1f + t * 0.06f; AX[i] = cos(a) * (0.55f + 0.08f * k); AY[i] = -0.45f + k * 0.4f + sin(a * 2 + k) * 0.14f; AZ[i] = sin(a) * (0.55f + 0.08f * k); AW[i] = 0.09f * on * left; } stem(m, Math.max(3, (int) (n * clamp(t / 6))), 0.45f * left, 0.11f * left, t, k + 4, k == 1 ? LIGHT : WHITE); }
        flower(m, 0, 0.95f, 0, 0, 1, 0, 0.5f * pop((t - 4) / 6) * left, pop((t - 5) / 8), t * 0.05f, PINK);
        snap(m, 0, 0.1f, 0, 0, 1, 0, 1.6f, t / 8, 3); scatter(m, 0, 0.1f, 0, 1.8f, 1.2f, 0.45f, t / 14, 12, 5);
    }
    /** Vine Whip: a braided whip as thick as a trunk rears over the shoulder and cracks down the line. */
    private static void whip(MagicMesh m, float t, float dur, float len) {
        float back = smooth(t / 5), crack = ease((t - 5) / 4.5f), haul = smooth((t - 13) / Math.max(1, dur - 13)), left = out(t, dur, 4);
        float reach = mix(mix(1.4f, 2.6f, back), Math.max(5, len), crack) * (1 - 0.6f * haul); int n = 24;
        for (int i = 0; i < n; i++) { float f = i / (n - 1f), loop = sin(PI * Math.min(1, f * (1.05f - 0.2f * crack))), high = mix(3.0f * back, 1.2f, crack), wide = mix(2.2f * back, 2.0f, crack), wave = sin(f * 8.5f - t * 1.5f) * (0.15f + 0.6f * f * (1 - crack) + haul * 0.5f) * f;
            AX[i] = 1.4f + (reach - 1.4f) * f - (1 - crack) * back * 1.0f * sin(PI * f); AY[i] = mix(-1.1f, G + 0.6f, f * crack) + loop * high + wave * 0.8f; AZ[i] = mix(1.0f, 0, f) + loop * wide + wave * 0.5f; AW[i] = (0.22f - 0.13f * f) * (0.4f + 0.6f * pop(t / 3)) * left; }
        rope(m, n, 0.13f, 4, t * 0.3f); leaves(m, n, 3, 3, 0.7f * left, t, 11); thorns(m, n, 3, 0.16f * left, 11);
        int q = curl(n, 0, 1, 0.4f, 0.4f * left, 1.1f, 12); vine(m, q, 4, LIGHT);
        float e = t - 9.5f; if (e >= 0) { float x = Math.max(5, len); burstSoil(m, x - 0.3f, 0, 1.3f, e, dur - 9, 9); for (int i = 0; i < 5; i++) burstSoil(m, x - 1.5f - i * 1.3f, 0.1f * (i % 2), 0.55f - 0.06f * i, e - 0.4f * i, dur - 10 - i, 12 + i); snap(m, x, G + 0.8f, 0, 0, 1, 0, 2.0f, e / 7, 5); scatter(m, x, G + 0.8f, 0, 2.2f, 1.8f, 0.6f, e / 16, 14, 9); }
    }
    /** Where the whip lands: a cut slashed across, the ground split and thorns thrown up. */
    private static void cutHit(MagicMesh m, float t, float dur) {
        float e = t - 3; if (e < 0) return; float left = out(t, dur, 5), on = pop(e / 3);
        for (int k = 0; k < 2; k++) { float g = clamp(e / 3 - k * 0.5f + 0.1f), w = 1 - smooth((e - 8) / 8); if (g <= 0 || w <= 0.05f) continue; float side = k == 0 ? 1 : -1;
            int n = path(-0.2f + 0.3f * k, G + 0.15f, -1.9f * side, -0.2f + 0.3f * k, G + 2.3f, 1.9f * side, 0.35f, 0.1f, 0.24f * w, 0.05f * w, g, t, 20, k); vine(m, n, 5, k == 0 ? LIGHT : WHITE); thorns(m, n, 2, 0.3f * w, 7 + k); leaves(m, n, 3, 5, 0.6f * w, t, k); }
        for (int i = 0; i < 7; i++) { float z = (i - 3) * 0.6f; int n = path(rnd(i, 2) * 0.6f, G, z, rnd(i, 3) - 0.3f, G + (1.0f + 0.9f * rnd(i, 4)) * on * left, z + (rnd(i, 5) - 0.5f), 0.15f, 0.08f, 0.09f * left, 0.015f, 1, t, 10, i); stem(m, n, i % 2 == 0 ? 0.4f * left : 0, 0.13f * left, t, i, WHITE); }
        burstSoil(m, 0, 0, 1.4f, e, dur - 3, 4); scatter(m, 0, G + 1, 0, 2.4f, 1.4f, 0.5f, e / 14, 14, 2);
    }
    /** Thicket, the reach: roots race along the ground from the caster's feet to the place. */
    private static void roots(MagicMesh m, float t, float dur, float len) {
        float left = out(t, dur, 6), go = ease(t / 10);
        for (int k = 0; k < 3; k++) { float side = k - 1; int n = path(1.3f, G + 0.1f, side * 0.5f, Math.max(4, Math.min(len, 14)), G + 0.08f, side * 1.4f, 0.12f, 0.45f, 0.17f * left, 0.08f * left, Math.max(0.05f, go), t, 24, k * 3); stem(m, n, 0.45f * left, 0.14f * left, t, k, k == 1 ? LIGHT : WHITE);
            burstSoil(m, AX[n - 1], AZ[n - 1], 0.45f, t - 9, dur - 9, k + 20); }
    }
    /** Vine Swing: a heavy rope of vine is thrown out, takes hold, and draws tight. */
    private static void swing(MagicMesh m, float t, float dur, float len) {
        float go = ease(t / 8), tight = smooth((t - 9) / 6), left = out(t, dur, 4), end = Math.max(5, len);
        int n = path(1.3f, -0.95f, 0.85f, 1.8f + (end - 1.8f) * go, 0.1f, 0, 2.0f * (1 - tight) + 0.15f, 0.5f * (1 - tight), 0.19f * left, 0.14f * left, 1, t, 28, 1);
        rope(m, n, 0.11f, 6, t * 0.4f); leaves(m, n, 3, 3, 0.6f * left, t, 31);
        for (int i = 0; i < 2 && t > 6; i++) { int s = 14; for (int j = 0; j < s; j++) { float a = TAU * j / (s - 1f) + i * 2; AX[j] = end - 0.3f * i; AY[j] = 0.1f + sin(a) * (0.75f - 0.2f * i); AZ[j] = cos(a) * (0.75f - 0.2f * i); AW[j] = 0.09f * pop((t - 6) / 4) * left; } stem(m, s, 0.5f * left, 0.12f * left, t, i + 2, LIGHT); }
        snap(m, end, 0.1f, 0, 1, 0, 0, 2.0f, (t - 8) / 8, 13); scatter(m, end, 0.1f, 0, 2, 1.4f, 0.55f, (t - 8) / 14, 12, 3); burstSoil(m, 1.3f, 0.9f, 0.5f, t, dur, 6);
    }
    /** Strangling Bloom, the reach: a thin vine with a closed bud for a head snakes to the foe. */
    private static void reach(MagicMesh m, float t, float dur, float len) {
        float go = ease(t / 9), left = out(t, dur, 5), end = Math.max(5, len);
        int n = path(1.3f, G, 0.9f, 1.8f + (end - 1.8f) * go, G + 1.3f, 0, 0.5f, 0.6f, 0.12f * left, 0.08f * left, 1, t, 28, 4); stem(m, n, 0.45f * left, 0.1f * left, t, 3, WHITE);
        fly(m, BUD, AX[n - 1], AY[n - 1] + 0.05f, AZ[n - 1], AX[n - 1] - AX[n - 3], AY[n - 1] - AY[n - 3], AZ[n - 1] - AZ[n - 3], 0.17f * pop(t / 3) * left, t * 0.3f);
        for (int i = 0; i < 6; i++) { float a = i * 1.05f + t * 0.2f; flower(m, AX[n - 1] - 0.5f * i, AY[n - 1] + sin(a) * 0.5f, AZ[n - 1] + cos(a) * 0.5f, -1, 0, 0, 0.17f * left * (1 - i * 0.12f), 1, a, CORAL); }
        burstSoil(m, 1.3f, 0.9f, 0.4f, t, dur, 8);
    }
    /** Hooking Vine: a great three-clawed hook flies out on two vines and drags back, ploughing the ground. */
    private static void hook(MagicMesh m, float t, float dur, float len) {
        float go = ease(t / 8), back = smooth((t - 10) / Math.max(1, dur - 11)), left = out(t, dur, 4), end = Math.max(5, len), x = mix(1.8f, end, go) - (end - 2.6f) * back, y = -0.2f - 0.6f * back + sin(PI * go) * 0.8f;
        for (int k = -1; k <= 1; k += 2) { int n = path(1.3f, G + 0.3f, k * 0.9f, x - 0.3f, y, 0.12f * k, 0.5f * (1 - go) + 0.1f, 0.4f * (1 - back), 0.13f * left, 0.11f * left, 1, t, 22, k + 2); stem(m, n, 0.45f * left, 0.11f * left, t, k + 3, k < 0 ? LIGHT : WHITE); burstSoil(m, 1.3f, k * 0.9f, 0.4f, t, dur, k + 7); }
        fly(m, HOOK, x, y, 0, back > 0.02f ? -1 : 1, 0, 0, 0.12f * pop(t / 3) * left, back > 0.02f ? 0 : t * 0.6f);
        if (t > 8) for (int i = 0; i < 6; i++) { float px = end - i * (end - 2.6f) / 6; if (px > x) burstSoil(m, px, 0, 0.5f, t - 10 - i * 1.6f, 16, 30 + i); }
        snap(m, end, y, 0, 1, 0, 0, 1.6f, (t - 7) / 7, 4);
    }
    /** Thrashing Vines: in a cone ahead the ground heaves and thick lashes rise and slam down one after another. */
    private static void thrash(MagicMesh m, float t, float dur, float len) {
        float end = Math.max(8, Math.min(len, 13));
        for (int i = 0; i < 7; i++) { float e = t - i * 1.6f; if (e < 0) continue; float side = i % 2 == 0 ? 1 : -1, x = 3 + (end - 4) * i / 6f, z = side * (0.9f + 0.22f * i), up = smooth(e / 4), slam = ease((e - 5) / 3), left = 1 - smooth((e - 12) / 6); if (left <= 0.02f) continue;
            float tx = x + 0.8f * up + 1.2f * slam, ty = G + mix(3.0f * up, 0.25f, slam), tz = z - side * slam * (0.6f + 0.22f * i);
            int n = path(x, G - 0.1f, z, tx, ty, tz, 0.5f * up + 1.0f * slam * (1 - slam), 0.3f * (1 - slam), 0.2f * left, 0.05f * left, 1, t, 16, i); stem(m, n, 0.6f * left, 0.14f * left, t, i, i % 3 == 0 ? LIGHT : WHITE);
            burstSoil(m, x, z, 0.6f, e, 18, i + 40); if (e > 8) { burstSoil(m, tx, tz, 0.8f, e - 8, 10, i + 50); scatter(m, tx, G + 0.3f, tz, 1.4f, 1, 0.4f, (e - 8) / 10, 7, i); } }
    }
    /** Sapping Vine: a shoot lances out and pulses of light come back down it into the hand. */
    private static void sap(MagicMesh m, float t, float dur, float len) {
        float go = ease(t / 7), left = out(t, dur, 5), end = Math.max(5, len);
        int n = path(HX, HY - 0.25f, HZ + 0.25f, 1 + (end - 1) * go, -0.3f, 0, 0.35f, 0.3f, 0.07f * left, 0.11f * left, 1, t, 30, 5); rope(m, n, 0.06f, 7, t * 0.2f); leaves(m, n, 6, 4, 0.4f * left, t, 9); thorns(m, n, 4, 0.11f * left, 9);
        if (t > 7) for (int i = 0; i < 4; i++) { float f = 1 - frac((t - 7) * 0.07f + i / 4f); int k = Math.min(n - 1, (int) (f * (n - 1))); float s = (0.12f + 0.2f * f) * left; glow(m, AX[k], AY[k], AZ[k], s * 2.4f, LIME, 0.85f * left); cube(m, AX[k], AY[k], AZ[k], s * 0.55f, t * 0.4f + i, SOLID, PALE); }
        fly(m, BUD, AX[n - 1], AY[n - 1], AZ[n - 1], 1, 0, 0, 0.13f * pop(t / 3) * left, t * 0.5f);
    }
    // ---------------------------------------------------------------- zones (ground 0, the middle at 0)
    /** Thicket: a knee-high knot of thorned arches springs up all over the place, ringed with flowers. */
    private static void field(MagicMesh m, float t, float dur, float r) {
        float left = out(t, dur, 8);
        for (int i = 0; i < 16; i++) { float a = i * 2.39996f, d = r * (float) Math.sqrt((i + 0.5f) / 16f), x = cos(a) * d, z = sin(a) * d, e = t - d * 1.1f; if (e < 0 || own(m, x, z)) continue; float g = a + 1.9f, up = pop(e / 5);
            int n = path(x, G, z, x + cos(g) * 1.7f, G + 0.05f, z + sin(g) * 1.7f, (0.8f + 0.5f * rnd(i, 1)) * up * left, 0.2f, 0.11f * left, 0.04f * left, clamp(e / 6 + 0.05f), t, 12, i); stem(m, n, i % 2 == 0 ? 0.42f * left : 0, 0.14f * left, t, i, i % 4 == 0 ? LIGHT : WHITE);
            if (i % 3 == 0) flower(m, x + cos(g) * 0.8f, G + (1.0f + 0.4f * rnd(i, 1)) * up, z + sin(g) * 0.8f, 0, 1, 0, 0.3f * up * left, up, a, i % 2 == 0 ? PINK : WHITE);
            if (i % 2 == 0) { patch(m, x, G + 0.01f + i * 0.0005f, z, 0.9f * up * left, a, MOSS, WHITE); clods(m, x, z, e, 12, 3, 0.2f, 0.7f, 0.5f, 0.09f, i); } }
    }
    /** Verdant Maelstrom: six great vines sweep round and inward, carrying leaves, and twist up into one trunk. */
    private static void maelstrom(MagicMesh m, float t, float dur, float r) {
        float left = out(t, dur, 8), on = ease(t / 8), mine = own(m, 0, 0) ? 1 : 0;
        for (int k = 0; k < 6; k++) { int n = 18; for (int i = 0; i < n; i++) { float f = i / (n - 1f), d = mix(r, 0.35f + mine * 2.2f, ease(f)) , a = k * TAU / 6 + f * 3.4f - t * 0.17f; AX[i] = cos(a) * d; AZ[i] = sin(a) * d; AY[i] = G + 0.12f + 0.45f * sin(f * 9 + k - t * 0.4f) * sin(PI * f) + (1 - mine) * 3.2f * smooth((f - 0.72f) / 0.28f) * smooth((t - 10) / 14); AW[i] = (0.2f - 0.11f * f) * on * left; }
            int v = Math.max(3, (int) (n * clamp(t / 9 + 0.15f))); if (AW[0] > 0.012f) { vine(m, v, 6, k % 3 == 0 ? LIGHT : WHITE); leaves(m, v, 2 + k % 2, 3, 0.7f * left, t, k); thorns(m, v, 3, 0.2f * left, k); } }
        for (int i = 0, c = m.some(40, 24); i < c; i++) { float f = frac(t * 0.02f * (1 + rnd(i, 2)) + rnd(i, 3)), d = mix(r, 0.5f + mine * 2, f), a = i * 2.4f - t * 0.2f - f * 3; leaf(m, cos(a) * d, G + 0.2f + 2.4f * f * rnd(i, 4), sin(a) * d, -sin(a), 0.2f, cos(a), 0.4f * sin(PI * f) * left, t * 0.3f + i, WHITE, i % 3 == 0 ? YOUNG : LEAF); }
        if (mine == 0) flower(m, 0, G + 3.5f, 0, 0, 1, 0, 1.0f * pop((t - 22) / 8) * left, pop((t - 24) / 10), t * 0.04f, PINK);
        ringDust(m, 0, 0, r, t - 2, 12, 10, 3);
    }
    /** Vine Serpent: a neck as thick as a tree rears from broken ground, coils, and lunges with its jaws wide. */
    private static void serpent(MagicMesh m, float t, float dur) {
        float left = out(t, dur, 7), rise = ease(t / 9), draw = smooth((t - 9) / 6), bite = ease((t - 16) / 3.5f), back = smooth((t - 24) / 8), z = own(m, 0, 0) ? 1.8f : 0;
        float hx = -1.4f * draw + 4.2f * bite - 1.6f * back, hy = G + 3.4f * rise + 0.5f * draw - 2.3f * bite + 1.3f * back; int n = 26;
        for (int i = 0; i < n; i++) { float f = i / (n - 1f), a = f * 7.5f; AX[i] = -1.6f + (hx + 1.6f) * f + sin(a) * 0.8f * (1 - f) * (1 - bite * 0.5f); AY[i] = G + (hy - G) * (float) Math.pow(f, 0.8f); AZ[i] = z * (1 - f * bite) + cos(a) * 0.8f * (1 - f) * (1 - f * 0.4f); AW[i] = (0.42f - 0.2f * f) * pop(t / 4) * left; }
        vine(m, n, 7, WHITE); leaves(m, n, 3, 2, 0.75f * left, t, 3); thorns(m, n, 2, 0.24f * left, 3);
        float open = 0.55f * draw + 0.3f * sin(t * 0.4f) * (1 - draw) - 0.55f * smooth((t - 19) / 2);
        PaintFigure.rest(); PaintFigure.bend(1, Math.max(0, open), 0, 0); put(m, HEAD, hx, hy + 0.1f, z * (1 - bite), 0.1f * pop(t / 4) * left, PI / 2, 0.15f - 0.1f * draw + 0.35f * bite * (1 - back));
        burstSoil(m, -1.6f, z, 1.4f, t, dur, 11); if (t > 19) { snap(m, hx + 0.8f, hy, 0, 1, 0, 0, 1.8f, (t - 19) / 7, 5); scatter(m, hx, hy, 0, 2, 1.4f, 0.55f, (t - 19) / 14, 14, 4); burstSoil(m, 3, 0, 1.0f, t - 19, dur - 19, 13); }
    }
    /** Thicket Wall: trunks burst up in a row and braid across each other into a wall with flowers on it. */
    private static void wall(MagicMesh m, float t, float dur) {
        float left = out(t, dur, 8);
        for (int i = 0; i < 9; i++) { float z = (i - 4) * 0.85f, e = t - Math.abs(i - 4) * 0.8f; if (e < 0) continue; float up = pop(e / 7), side = i % 2 == 0 ? 1 : -1;
            int n = path(0.12f * side, G, z, -0.12f * side, G + (2.7f + 0.6f * rnd(i, 3)) * up * left, z + side * 1.5f, 0.2f, 0.16f, 0.2f * left, 0.07f * left, 1, t * 0.3f, 16, i); stem(m, n, 0.62f * left, i % 2 == 0 ? 0.17f * left : 0, t, i, i % 3 == 0 ? LIGHT : WHITE);
            if (i % 2 == 0) burstSoil(m, 0, z, 0.7f, e, dur - 4, i + 60); if (i % 2 == 1) flower(m, -0.4f, G + (1.2f + rnd(i, 7)) * up, z, -1, 0.2f, 0, 0.34f * up * left, pop((e - 6) / 8), i, i % 4 == 1 ? PINK : CORAL); }
        for (int k = 0; k < 3; k++) { float up = pop((t - 4 - k * 2) / 7); if (up <= 0) continue; int n = path(0, G + 0.5f + k * 0.8f, -3.8f, 0, G + 0.6f + k * 0.75f, 3.8f, 0.1f, 0.3f, 0.11f * left, 0.11f * left, clamp(up), t * 0.3f, 22, k + 3); stem(m, n, 0.5f * left, 0.14f * left, t, k, WHITE); }
    }
    /** Vine Swing, round the thrower: whip roots flick out of the ground in a ring. */
    private static void anchor(MagicMesh m, float t, float dur, float r) {
        float left = out(t, dur, 6);
        for (int i = 0; i < 7; i++) { float a = i * TAU / 7 + 0.4f, x = cos(a) * r, z = sin(a) * r, up = pop((t - i * 0.5f) / 6);  if (up <= 0) continue;
            int n = path(x, G, z, x * 0.55f - sin(a) * 1.1f, G + 1.0f * up * left, z * 0.55f + cos(a) * 1.1f, 0.5f * up, 0.2f, 0.12f * left, 0.025f, 1, t, 14, i); n = curl(n, 0, 1, 0, 0.3f * up, 1, 10); vine(m, n, 4, i % 2 == 0 ? LIGHT : WHITE); leaves(m, n, 3, 5, 0.4f * left, t, i); burstSoil(m, x, z, 0.5f, t - i * 0.5f, dur - 4, i + 70); }
    }
    /** Strangling Bloom: coils climb the foe and draw tight, and a flower as wide as a cart opens beneath it. */
    private static void bloom(MagicMesh m, float t, float dur) {
        float left = out(t, dur, 7), tight = ease((t - 6) / 10), squeeze = sin(PI * mid(t, 17, 23)) * 0.16f;
        PaintFigure.rest(); float open = pop(t / 9); for (int k = 0; k < 6; k++) { float g = k * TAU / 6, lift = 1.3f * (1 - open) + 0.12f * sin(t * 0.2f + k); PaintFigure.bend(1 + k, -cos(g) * lift, 0, sin(g) * lift); } put(m, BLOOM, 0, G + 0.32f, 0, 0.12f * pop(t / 5) * left, t * 0.02f, 0);
        for (int k = 0; k < 3; k++) { int n = 34; float grow = clamp((t - k) / 12); for (int i = 0; i < n; i++) { float f = i / (n - 1f) * grow, a = f * 13 + k * TAU / 3 + t * 0.05f, d = mix(1.6f, 0.55f - squeeze, tight) + 0.5f * (1 - clamp(f * 5)); AX[i] = cos(a) * d; AZ[i] = sin(a) * d; AY[i] = G + 0.2f + 2.1f * f; AW[i] = (0.11f - 0.06f * i / (n - 1f)) * left; }
            if (t > k) stem(m, n, k == 0 ? 0.4f * left : 0, 0.13f * left, t, k + 1, k == 1 ? LIGHT : WHITE); }
        flower(m, 0, G + 2.55f, 0, 0, 1, 0, 0.6f * pop((t - 16) / 7) * left, pop((t - 18) / 8), t * 0.05f, PINK);
        burstSoil(m, 0, 0, 1.9f, t, dur, 15); snap(m, 0, G + 1.1f, 0, 0, 1, 0, 1.8f, (t - 18) / 8, 6); scatter(m, 0, G + 1.4f, 0, 2.2f, 1.2f, 0.45f, (t - 19) / 14, 14, 8);
    }
    /** Lash Barrage: eight whips stand up around you and strike outward one after another, twice round. */
    private static void lash(MagicMesh m, float t, float dur, float r) {
        float left = out(t, dur, 6);
        for (int i = 0; i < 8; i++) { float a = i * TAU / 8 + 0.2f, x = cos(a) * 2.3f, z = sin(a) * 2.3f, up = pop((t - i * 0.4f) / 5); if (up <= 0) continue;
            float e = t - 6 - (i * 3 % 8) * 1.3f, q = e < 0 ? 0 : frac(e / 14), hit = e < 0 ? 0 : sin(PI * ease(clamp(q * 2.4f)) * 0.5f) * (1 - smooth((q - 0.55f) / 0.4f));
            float tx = cos(a) * mix(1.9f, r, hit), tz = sin(a) * mix(1.9f, r, hit), ty = G + mix(2.6f * up, 0.2f, hit);
            int n = path(x, G - 0.1f, z, tx, ty, tz, 0.6f + 1.2f * hit * (1 - hit), 0.35f * (1 - hit), 0.15f * left, 0.025f, up > 1 ? 1 : up, t, 18, i); stem(m, n, 0.45f * left, 0.12f * left, t, i, i % 2 == 0 ? LIGHT : WHITE);
            burstSoil(m, x, z, 0.55f, t - i * 0.4f, dur - 3, i + 80); float le = e - 3; if (le >= 0) { le = le % 14; burstSoil(m, cos(a) * r, sin(a) * r, 0.7f, le, 12, i + 90); snap(m, cos(a) * r, G + 0.2f, sin(a) * r, 0, 1, 0, 1.1f, le / 6, i); } }
    }
    /** Vine Whirl: two whips as long as the reach sweep the whole ring at the waist, mowing leaves and dust. */
    private static void whirl(MagicMesh m, float t, float dur, float r) {
        float left = out(t, dur, 5), on = pop(t / 4), spin = t * 0.55f;
        for (int k = 0; k < 2; k++) { int n = 34; for (int i = 0; i < n; i++) { float f = i / (n - 1f), a = spin + k * PI - f * 3.3f, d = 0.8f + (r - 0.8f) * f * on; AX[i] = cos(a) * d; AZ[i] = sin(a) * d; AY[i] = G + (own(m, 0, 0) ? 0.55f : 0.95f) + 0.2f * sin(f * 11 - t * 0.6f); AW[i] = (0.17f - 0.09f * f) * left; }
            rope(m, n, 0.1f, 6, t * 0.3f); leaves(m, n, 6, 4, 0.55f * left, t, k); thorns(m, n, 3, 0.18f * left, k); flower(m, AX[n - 1], AY[n - 1] + 0.1f, AZ[n - 1], 0, 1, 0, 0.3f * on * left, 1, t, WHITE); }
        for (int i = 0, c = m.some(16, 10); i < c; i++) { float a = i * TAU / c + spin * 0.6f, q = frac(t * 0.06f + rnd(i, 5)); dust(m, cos(a) * r * (0.75f + 0.3f * q), G + 0.15f + 0.5f * q, sin(a) * r * (0.75f + 0.3f * q), 0.25f + 0.5f * q, i, 0.6f * (1 - q) * left); }
        scatter(m, 0, G + 1, 0, r + 1, 1.0f, 0.5f, frac(t / 18), 14, (int) (t / 18));
    }
    /** Sapping Vine, at the drinker or the drunk: a cuff of vine closes and light runs up out of it. */
    private static void drink(MagicMesh m, float t, float dur) {
        float left = out(t, dur, 6), on = pop(t / 4);
        for (int k = 0; k < 2; k++) { int n = 24; for (int i = 0; i < n; i++) { float f = i / (n - 1f), a = f * 9 + k * PI + t * 0.12f, d = (0.75f - 0.15f * ease(t / 8)); AX[i] = cos(a) * d; AZ[i] = sin(a) * d; AY[i] = G + 1.5f * f; AW[i] = 0.08f * on * left * (1 - 0.4f * f); } stem(m, Math.max(3, (int) (n * clamp(t / 7 + 0.1f))), 0.34f * left, 0.11f * left, t, k + 1, k == 0 ? WHITE : LIGHT); }
        for (int i = 0; i < 7; i++) { float f = frac(t * 0.06f + i / 7f), a = i * 2.4f; cube(m, cos(a) * 0.6f * (1 - f), G + 0.3f + 1.9f * f, sin(a) * 0.6f * (1 - f), 0.06f * sin(PI * f) * left, t * 0.3f + i, SOLID, PALE); }
        glow(m, 0, G + 1, 0, 0.8f, LIME, 0.4f * left); patch(m, 0, G + 0.012f, 0, 0.9f * on * left, 0.4f, MOSS, WHITE);
    }
    /** Creeping Overgrowth: runners crawl outward in every direction, moss spreads behind them and flowers pop. */
    private static void creep(MagicMesh m, float t, float dur, float r) {
        float left = out(t, dur, 12), go = ease(t / Math.min(45, dur * 0.7f));
        for (int i = 0; i < 11; i++) { float a = i * TAU / 11 + 0.15f * sin(i * 3f), end = r * (0.8f + 0.3f * rnd(i, 1)); int n = path(cos(a) * 0.5f, G + 0.08f, sin(a) * 0.5f, cos(a + 0.5f) * end, G + 0.06f, sin(a + 0.5f) * end, 0.18f, 0.5f, 0.14f * left, 0.05f * left, Math.max(0.03f, go), t * 0.4f, 20, i); n = curl(n, 0, 1, 0, 0.28f * left, 1.1f, 8); stem(m, n, 0.42f * left, i % 2 == 0 ? 0.1f * left : 0, t, i, i % 3 == 0 ? LIGHT : WHITE); }
        for (int i = 0, k = m.some(34, 22); i < k; i++) { float a = i * 2.39996f, d = r * (float) Math.sqrt((i + 0.5f) / k), up = pop((go * r - d) / 1.2f); if (up <= 0) continue; float x = cos(a) * d, z = sin(a) * d;
            patch(m, x, G + 0.01f + i * 0.0004f, z, 0.95f * up * left, a, MOSS, WHITE); if (i % 2 == 0) flower(m, x, G + 0.25f, z, 0.2f, 1, 0.1f, 0.22f * up * left, up, a, i % 6 == 0 ? PINK : i % 6 == 2 ? SUN : WHITE); else leaf(m, x, G + 0.04f, z, cos(a * 3), 0.8f, sin(a * 3), 0.6f * up * left, a, WHITE, i % 4 == 1 ? YOUNG : LEAF); }
    }
    /** Jungle Strangle: vines thick as towers rise on every side, arch over and dive into the middle, knot there, and tear outward. */
    private static void jungle(MagicMesh m, float t, float dur) {
        float left = out(t, dur, 30), dive = ease((t - 110) / 55), blow = t - 170, mine = own(m, 0, 0) ? 1 : 0;
        for (int i = 0; i < 9; i++) { float a = i * TAU / 9 + 0.2f, d = 15 + rnd(i, 1) * 2, e = t - 12 - i * 7; if (e < 0) continue; float up = ease(e / 38), x = cos(a) * d, z = sin(a) * d, sway = sin(t * 0.05f + i) * 1.2f;
            float knot = mine > 0 ? 3.6f : 1.3f, tx = mix(x * 0.75f - sin(a) * sway, cos(a) * knot, dive), tz = mix(z * 0.75f + cos(a) * sway, sin(a) * knot, dive), ty = G + mix(9.5f * up, mine > 0 ? 6.5f : 1.6f, dive);
            int n = path(x, G - 0.3f, z, tx, ty, tz, 2.0f * up + 3.5f * dive * (1 - 0.5f * dive), 0.6f, 0.75f * left, 0.16f * left, clamp(up + 0.05f), t * 0.5f, 15, i); vine(m, n, 4, i % 3 == 0 ? LIGHT : WHITE); leaves(m, n, 3, 4, 1.6f * left, t, i); thorns(m, n, 4, 0.55f * left, i);
            burstSoil(m, x, z, 2.2f, e, dur - 20 - i * 7, i + 100); }
        for (int i = 0; i < 10; i++) { float a = i * 2.39996f, d = 6 + 9 * rnd(i, 4), x = cos(a) * d, z = sin(a) * d, e = t - 40 - i * 6; if (e < 0) continue; int n = path(x, G, z, x * 0.7f, G + 1.9f * pop(e / 8) * left, z * 0.7f, 0.5f, 0.3f, 0.2f * left, 0.03f, 1, t, 10, i); stem(m, n, 0.7f * left, 0, t, i, WHITE); patch(m, x, G + 0.015f + i * 0.001f, z, 2.2f * pop(e / 10) * left, a, MOSS, WHITE); }
        if (t > 120) { PaintFigure.rest(); float open = pop((t - 150) / 16); for (int k = 0; k < 6; k++) { float g = k * TAU / 6, lift = 1.3f * (1 - open); PaintFigure.bend(1 + k, -cos(g) * lift, 0, sin(g) * lift); } put(m, BLOOM, 0, G + (mine > 0 ? 7.2f : 0.9f), 0, 0.3f * pop((t - 130) / 14) * left, t * 0.01f, 0); }
        if (blow >= 0) { snap(m, 0, G + 1.6f, 0, 0, 1, 0, 11, blow / 14, 7); ringDust(m, 0, 0, 12, blow, 24, 26, 9); clods(m, 0, 0, blow, 30, 26, 5, 10, 4, 0.35f, 12);
            for (int i = 0; i < 16; i++) { float a = i * TAU / 16, reach = 5 + 9 * ease(blow / 12), h = (2.5f + 2 * rnd(i, 6)) * pop(blow / 6) * (1 - smooth((blow - 30) / 30)); if (h < 0.1f) continue; int n = path(cos(a) * reach * 0.7f, G, sin(a) * reach * 0.7f, cos(a) * reach, G + h, sin(a) * reach, 0.6f, 0.3f, 0.22f * left, 0.03f, 1, t, 9, i); stem(m, n, i % 2 == 0 ? 0.8f * left : 0, 0, t, i, LIGHT); }
            scatter(m, 0, G + 2, 0, 13, 5, 1.2f, blow / 40, 30, 11); }
    }
    /** Thorn Mantle: thorned ropes coil up round the body from broken ground and stay, turning, below the eyes. */
    private static void mantle(MagicMesh m, float t, float dur) {
        float left = out(t, dur, 8), mine = own(m, 0, 0) ? 1 : 0;
        for (int k = 0; k < 3; k++) { int n = 32; float grow = clamp((t - k * 2) / 9); if (grow <= 0) continue;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f) * grow, a = f * 10 + k * TAU / 3 + t * 0.07f, d = 0.62f + 0.85f * mine + 0.18f * sin(f * PI) + 1.0f * (1 - clamp(f * 6)) + 0.04f * sin(t * 0.2f + k); AX[i] = cos(a) * d; AZ[i] = sin(a) * d; AY[i] = G + 0.05f + (1.45f - 0.70f * mine) * f; AW[i] = (0.11f - 0.05f * i / (n - 1f)) * left; }
            stem(m, n, k == 0 ? 0.36f * left : 0, 0.19f * left, t, k + 2, k == 1 ? LIGHT : WHITE); }
        for (int i = 0; i < 4; i++) { float a = i * PI / 2 + t * 0.07f; flower(m, cos(a) * (0.85f + 0.85f * mine), G + 0.95f - 0.35f * mine, sin(a) * (0.85f + 0.85f * mine), cos(a), 0.4f, sin(a), 0.19f * pop((t - 8 - i) / 5) * left, 1, a, i % 2 == 0 ? PINK : WHITE); }
        burstSoil(m, 0, 0, 1.3f, t, dur, 17); scatter(m, 0, 0, 0, 1.9f, 1.3f, 0.4f, t / 14, 12, 2);
    }
}
