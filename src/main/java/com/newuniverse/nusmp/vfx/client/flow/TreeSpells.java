package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Tree Magic: square oak logs that burst out of torn ground, pale heartwood where they break, leaf blocks, acorns and amber sap. It heaves up, takes hold and settles back into the earth. */
final class TreeSpells extends MagicArt {
    private static final String[] PAGES = {"attribute_bolt", "attribute_cut", "attribute_field", "attribute_domain", "attribute_guard", "heartwood_guardian", "seedling_volley", "timber_wall", "verdant_canopy",
        "heartwood_fist", "acorn_barrage", "branch_snap", "sap_trap", "rooted_stance", "whirling_leaf_storm", "ultimate_tree"};
    private static final int BOLT = 0, CUT = 1, GROVE = 2, TRUNK = 3, BARK = 4, GUARD = 5, SEEDS = 6, WALL = 7, CANOPY = 8, FIST = 9, ACORN = 10, SNAP = 11, SAP = 12, ROOTED = 13, STORM = 14, ULTIMATE = 15;
    private static final int GREEN = 0xFF6FB83C, AMBER = 0xFFFFB024, CREAM = 0xFFF4DC9C;
    private static final float W0 = 456, W1 = 456;
    @Override String[] pages() { return PAGES; }
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        G = -1.5f; if (len < 0.6f) { flutter(m, HX, HY, HZ, 0.35f, t, dur, 6, 3); return true; }
        switch (spell) { case BOLT -> shaft(m, t, dur, len); case CUT -> lances(m, t, dur, len); case SEEDS -> seedFly(m, t, dur, len); case FIST -> { fist(m, t, dur, len); OwnEye.ahead(m, 0, len, 1.6f); } case ACORN -> acornFly(m, t, dur, len); case SNAP -> snap(m, t, dur, len); default -> { return false; } } return true;
    }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        G = 0.02f; switch (spell) { case GROVE -> grove(m, t, dur, r); case TRUNK -> heave(m, t, dur, r); case BARK -> barkGuard(m, t, dur); case WALL -> timber(m, t, dur); case CANOPY -> canopy(m, t, dur, r); case SAP -> sapHold(m, t, dur); case ROOTED -> rooted(m, t, dur); case STORM -> storm(m, t, dur, r); case ULTIMATE -> ancients(m, t, dur); default -> { return false; } } return true;
    }
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        G = -0.97f; switch (spell) { case BOLT -> shaftHit(m, t, dur); case TRUNK -> trunkBreak(m, t, dur); case GUARD -> guardian(m, t, dur); case SEEDS -> sprout(m, t, dur); case WALL -> wallBreak(m, t, dur); case ACORN -> acornHit(m, t, dur); default -> { return false; } } return true;
    }
    @Override float blow(int spell, float dur) { return switch (spell) { case TRUNK -> dur < 40 ? 0 : 10; case ULTIMATE -> dur > 205 ? 201 : -1; default -> -1; }; }
    static final int WHITE = 0xFFFFFFFF, DUST = 0xFF8E7F70, MUD = 0xFF5A4238, SOIL = 0xFF6B4A32, TURF = 0xFF5C8A3A;
    static final float TAU = 6.2832f, PI = 3.1416f;
    static final int KIT = picture("magic_kit_tree");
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
    private static final PaintFigure SHAFT = new PaintFigure("tree_shaft", KIT), CHIP = new PaintFigure("tree_chip", KIT), ACORNF = new PaintFigure("tree_acorn", KIT), CAP = new PaintFigure("tree_cap", KIT), SEED = new PaintFigure("tree_seed", KIT), LANCE = new PaintFigure("tree_lance", KIT), SPROUT = new PaintFigure("tree_sprout", KIT), PLATE = new PaintFigure("tree_plate", KIT), FISTF = new PaintFigure("tree_fist", KIT), BRANCH = new PaintFigure("tree_branch", KIT);
    private static float clear(MagicMesh m, float x, float y, float z, float r) { float a = m.eye(0) - x, b = m.eye(1) - y, c = m.eye(2) - z; return smooth(((float) Math.sqrt(a * a + b * b + c * c) - r) / (r * 0.35f)); }
    private static void fig(MagicMesh m, PaintFigure f, float x, float y, float z, float size, float yaw, float tip, float left) { if (left > 0.05f) { int was = m.quads(); f.draw(m, x, y, z, size, yaw, tip, -99, 99, 0.1f, alpha(WHITE, left)); lit(m, was); } PaintFigure.rest(); }
    private static void rise(MagicMesh m, PaintFigure f, float x, float y, float z, float size, float yaw, float left) { if (left > 0.05f) { int was = m.quads(); f.draw(m, x, y, z, size, yaw, 0, G - y, 99, 0.12f, alpha(WHITE, left)); lit(m, was); } PaintFigure.rest(); }
    private static void to(float x, float y, float z, float w) { if (n < MOST) { PX[n] = x; PY[n] = y; PZ[n] = z; PW[n++] = w; } }
    private static void vert(int i, float x, float y, float z, float u, float v) { Q[i * 5] = x; Q[i * 5 + 1] = y; Q[i * 5 + 2] = z; Q[i * 5 + 3] = u / 512; Q[i * 5 + 4] = v / 512; }
    /** A square log from a to b, half as thick as {@code r0} and {@code r1} at its ends: bark on the sides, growth rings on the ends. */
    private static void log(MagicMesh m, float ax, float ay, float az, float bx, float by, float bz, float r0, float r1) {
        float dx = bx - ax, dy = by - ay, dz = bz - az, L = (float) Math.sqrt(dx * dx + dy * dy + dz * dz); if (L < 0.03f || r0 < 0.008f) return; dx /= L; dy /= L; dz /= L;
        boolean up = Math.abs(dy) > 0.8f; float sx = up ? 0 : -dz, sy = up ? dz : 0, sz = up ? -dy : dx, l = 1 / Math.max(1e-4f, (float) Math.sqrt(sx * sx + sy * sy + sz * sz)); sx *= l; sy *= l; sz *= l; float ox = sy * dz - sz * dy, oy = sz * dx - sx * dz, oz = sx * dy - sy * dx;
        int from = m.quads(); float v = 449 + Math.min(62, L * 34); for (int c = 0; c < 4; c++) C[c] = WHITE;
        for (int f = 0; f < 4; f++) { float g = f * PI / 2 + PI / 4, h = g + PI / 2, ux = sx * cos(g) + ox * sin(g), uy = sy * cos(g) + oy * sin(g), uz = sz * cos(g) + oz * sin(g), wx = sx * cos(h) + ox * sin(h), wy = sy * cos(h) + oy * sin(h), wz = sz * cos(h) + oz * sin(h), a = r0 * 1.41f, b = r1 * 1.41f;
            float u = 1 + (f % 2) * 20, U = u + Math.min(42, r0 * 2 * 40);
            vert(0, ax + ux * a, ay + uy * a, az + uz * a, u, 449); vert(1, ax + wx * a, ay + wy * a, az + wz * a, U, 449); vert(2, bx + wx * b, by + wy * b, bz + wz * b, U, v); vert(3, bx + ux * b, by + uy * b, bz + uz * b, u, v); m.face(KIT, false, Q, C); }
        for (int e = 0; e < 2; e++) { float cx = e == 0 ? ax : bx, cy = e == 0 ? ay : by, cz = e == 0 ? az : bz, a = (e == 0 ? r0 : r1) * 1.41f;
            for (int i = 0; i < 4; i++) { float g = i * PI / 2 + PI / 4; vert(i, cx + (sx * cos(g) + ox * sin(g)) * a, cy + (sy * cos(g) + oy * sin(g)) * a, cz + (sz * cos(g) + oz * sin(g)) * a, i == 1 || i == 2 ? 319 : 257, i > 1 ? 511 : 449); } m.face(KIT, false, Q, C); }
        lit(m, from);
    }
    /** The points given with {@code to}, joined by logs; only as far as {@code grow} (0..1) of the way. */
    private static void stem(MagicMesh m, float grow) {
        int c = n; n = 0; if (c < 2 || grow <= 0) return; float at = grow * (c - 1);
        for (int i = 0; i < c - 1 && i < at; i++) { float f = Math.min(1, at - i); float w1 = mix(PW[i], PW[i + 1], f); if (f < 1) w1 *= 0.6f; log(m, PX[i], PY[i], PZ[i], mix(PX[i], PX[i + 1], f), mix(PY[i], PY[i + 1], f), mix(PZ[i], PZ[i + 1], f), PW[i], w1); }
    }
    /** A block of leaves, its holes cut through; {@code left} shrinks it away. */
    private static void leaves(MagicMesh m, float x, float y, float z, float half, float yaw, float left) {
        half *= left * debris(m, x, y, z); if (half < 0.03f) return; float c = cos(yaw), s = sin(yaw); int from = m.quads(); for (int k = 0; k < 4; k++) C[k] = WHITE;
        for (int f = 0; f < 6; f++) { for (int k = 0; k < 4; k++) { float p = k == 1 || k == 2 ? 1 : -1, q = k > 1 ? 1 : -1, g = f % 2 == 0 ? 1 : -1, X = f < 2 ? g : p, Y = f < 2 ? q : f < 4 ? g : q, Z = f < 2 ? p : f < 4 ? q : g;
                vert(k, x + (X * c - Z * s) * half, y + Y * half, z + (X * s + Z * c) * half, 129 + (f % 3) * 8 + (p > 0 ? 40 : 0), 449 + (q > 0 ? 40 : 0) + (f / 3) * 16); } m.face(KIT, false, Q, C); }
        lit(m, from);
    }
    /** A clump of leaf blocks of radius {@code r}. */
    private static void crown(MagicMesh m, float x, float y, float z, float r, int salt, float t, float left) {
        if (r < 0.08f || left < 0.05f) return; float sway = 0.04f * sin(t * 0.15f + salt);
        leaves(m, x + sway, y, z, r * 0.68f, salt, left);
        for (int i = 0, k = m.some(5, 3); i < k; i++) { float g = i * 2.51f + salt, d = r * 0.66f; leaves(m, x + cos(g) * d + sway, y + r * (0.55f * rnd(i, salt) - 0.2f) + (i == 4 ? r * 0.55f : 0), z + sin(g) * d, r * (0.34f + 0.16f * rnd(i, salt + 1)), g, left); }
    }
    private static void leaf(MagicMesh m, float x, float y, float z, float half, float turn) { half *= debris(m, x, y, z); bit(m, x, y, z, half, half * (0.55f + 0.45f * Math.abs(sin(turn * 2.3f))), turn, 320, 448, 48, 48, WHITE); }
    /** Leaves that whirl and sink round a place. */
    private static void flutter(MagicMesh m, float x, float y, float z, float r, float t, float dur, int many, int salt) {
        float left = 1 - smooth((t - dur + 6) / 6); for (int i = 0, k = m.some(many, many / 2); i < k; i++) { float q = frac(t * (0.02f + 0.02f * rnd(i, salt)) + rnd(i, salt + 1)), a = TAU * rnd(i, salt + 2) + t * 0.09f, d = r * (0.3f + 0.7f * rnd(i, salt + 3)); leaf(m, x + cos(a) * d, y + r * 0.8f * (0.5f - q), z + sin(a) * d, Math.min(0.12f, 0.04f + r * 0.05f) * left * smooth(q * 6) * (1 - q), t * 0.3f + i); }
    }
    /** Splinters of wood thrown out from a place; they fall and lie. {@code e} ticks since. */
    private static void splinters(MagicMesh m, float x, float y, float z, float e, float life, int many, float far, float up, float size, int salt) {
        if (e < 0 || e >= life) return; for (int i = 0, k = m.some(many, many / 2); i < k; i++) { float T = 8 + 6 * rnd(i, salt), q = Math.min(1, e / T), a = TAU * (i + rnd(i, salt + 1)) / k, d = far * (0.35f + 0.65f * rnd(i, salt + 2)) * ease(q * 0.9f), Y = Math.max(G + 0.06f, y + up * (0.3f + rnd(i, salt + 3)) * 3 * q * (1 - q) - (y - G) * q * q), s = size * (0.6f + 0.7f * rnd(i, salt + 4)) * (1 - smooth((e - life + 6) / 6)) * debris(m, x + cos(a) * d, Y, z + sin(a) * d);
            if (s > 0.004f) fig(m, CHIP, x + cos(a) * d, Y, z + sin(a) * d, s, a + e * 0.3f * (1 - q), Math.min(e, T) * 0.5f, 1); }
    }
    private static void scar(MagicMesh m, float x, float z, float half, float turn, float left) { lay(m, x, G + 0.012f + 0.002f * ((int) (turn * 7) & 3), z, half, turn, 384, 448, 64, WHITE, left); }
    /** A root that comes up out of the ground at a, arches and bites in again (or ends in the air) at b. */
    private static void root(MagicMesh m, float ax, float az, float bx, float by, float bz, float arch, float w, float grow) {
        for (int k = 0; k <= 4; k++) { float f = k / 4f; to(mix(ax, bx, f) + (k % 4 == 0 ? 0 : 0.12f * sin(k * 2.7f + ax * 3)), mix(G - 0.15f, by, f) + arch * sin(PI * f), mix(az, bz, f) + (k % 4 == 0 ? 0 : 0.12f * cos(k * 3.1f + az * 3)), w * (1 - 0.65f * f)); } stem(m, grow);
    }
    /** The ground breaking open: clods, dust and a scar. */
    private static void erupt(MagicMesh m, float x, float z, float size, float e, float left, int salt) {
        if (e < 0) return; scar(m, x, z, size * ease(e / 4), salt * 1.3f, left); ringDust(m, x, z, size, e, 14, 7, salt); clods(m, x, z, e, 18, 7, size * 0.3f, size, 1.1f, 0.09f, salt);
    }
    /** A young oak: crooked trunk, two boughs, a crown. {@code h} blocks tall when grown. */
    private static void oak(MagicMesh m, float x, float z, float h, float w, float grow, int salt, float t, float left) {
        if (grow <= 0 || left <= 0.02f) return; h *= left; float lx = 0.14f * h * (rnd(salt, 3) - 0.5f), lz = 0.14f * h * (rnd(salt, 4) - 0.5f), up = ease(grow);
        to(x, G - 0.1f, z, w * 1.35f); to(x, G + h * 0.14f * up, z, w); to(x + lx, G + h * 0.45f * up, z + lz, w * 0.8f); to(x + lx * 0.4f, G + h * 0.72f * up, z + lz * 0.4f, w * 0.55f); stem(m, 1);
        for (int i = 0; i < 3; i++) { float g = i * TAU / 3 + salt; log(m, x, G + 0.12f, z, x + cos(g) * w * 3.2f * up, G, z + sin(g) * w * 3.2f * up, w * 0.55f * left, w * 0.25f); }
        float cg = clamp(grow * 1.6f - 0.6f);
        for (int i = 0; i < 2; i++) { float g = i * PI + salt * 2.1f, ex = x + lx + cos(g) * h * 0.24f, ez = z + lz + sin(g) * h * 0.24f, ey = G + h * (0.66f + 0.08f * i) * up; log(m, x + lx, G + h * 0.45f * up, z + lz, ex, ey, ez, w * 0.45f * cg, w * 0.25f * cg); crown(m, ex, ey + h * 0.06f, ez, h * 0.15f * cg, salt + i, t, clear(m, ex, ey, ez, h * 0.3f + 0.8f)); }
        crown(m, x + lx * 0.4f, G + h * 0.8f * up, z + lz * 0.4f, h * 0.24f * cg, salt + 5, t, clear(m, x, G + h * 0.8f, z, h * 0.3f + 0.8f));
    }
    private static void shaft(MagicMesh m, float t, float dur, float len) {
        float x = 1.6f + 1.5f * t; flutter(m, HX + 0.3f, HY, HZ, 0.4f, t, 10, 8, 2); if (x > len) return; float in = smooth(t / 2.5f), y = -0.4f * (1 - in), z = 0.32f * (1 - in);
        fig(m, SHAFT, x, y, z, 0.034f + 0.022f * in, PI / 2, 0, clear(m, x, y, z, 1.0f));
        for (int i = 0; i < 14; i++) { float b = i * 0.34f, xx = x - 0.8f - b; if (xx < 1.3f) break; float a = i * 2.2f + t * 0.8f, d = 0.18f + 0.03f * i; float yy = y + sin(a) * d, zz = z + cos(a) * d; if (i % 3 == 2) fig(m, CHIP, xx, yy, zz, 0.022f, a, a, clear(m, xx, yy, zz, 0.9f)); else leaf(m, xx, yy, zz, 0.11f * (1 - i / 16f) * clear(m, xx, yy, zz, 0.9f), a); }
    }
    private static void shaftHit(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 6) / 6); splinters(m, 0, 0, 0, t, dur, 18, 3.0f, 1.3f, 0.06f, 5); flutter(m, 0, 0.2f, 0, 0.4f + 1.4f * ease(t / 8), t, dur, 18, 7);
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + 0.3f, b = (i % 3 - 0.7f) * 0.8f, o = 2.0f * ease(t / 3), s = left; if (s > 0.1f) log(m, 0.1f * cos(a), 0.1f * b, 0.1f * sin(a), cos(a) * o, b * o * 0.7f, sin(a) * o, 0.18f * (1 - smooth((t - 5) / 7)), 0.015f); }
        erupt(m, 0.3f, 0, 1.0f, t, left, 3);
    }
    private static void lances(MagicMesh m, float t, float dur, float len) {
        float left = 1 - smooth((t - dur + 5) / 5); int k = Math.max(4, Math.min(7, Math.round(len / 2)));
        for (int i = 0; i < k; i++) { float x = 2.0f + i * (len - 2.0f) / (k - 1), z = (i % 2 == 0 ? 0.65f : -0.65f), e = t - i * 1.3f; if (e < 0) continue; float up = ease(e / 3.5f), s = 0.036f + 0.006f * i, l = clear(m, x, -0.6f, z, 1.0f);
            PaintFigure.bend(1, (i % 2 == 0 ? -0.22f : 0.22f), 0, 0.15f); PaintFigure.bend(2, (i % 2 == 0 ? -0.2f : 0.2f), 0, 0.2f); if (l > 0.3f) rise(m, LANCE, x, G - 46 * s * (1 - up * left), z, s, i * 1.9f, l); else PaintFigure.rest();
            erupt(m, x, z, 0.75f, e, left, i); splinters(m, x, G + 0.2f, z, e - 1, 14, 5, 1.0f, 0.9f, 0.022f, i + 11); if (e < 8) root(m, x - 1.1f, z * 2.2f, x - 0.2f, G + 0.15f, z, 0.45f, 0.11f, ease(e / 4) * left); }
    }
    private static void grove(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 12) / 12); scar(m, 0, 0, r * 0.5f * ease(t / 8), 0.4f, left);
        for (int i = 0; i < 6; i++) { float g = i * TAU / 6 + 0.5f, d = r * (i % 2 == 0 ? 0.82f : 0.55f), x = cos(g) * d, z = sin(g) * d, born = 1 + i * 1.6f, e = t - born;
            erupt(m, x, z, 0.8f, e, left, i); if (i < 4 || r > 3) oak(m, x, z, 2.5f + 1.2f * rnd(i, 7), 0.15f, clamp(e / 14), i + 1, t, left);
            float a = g + TAU / 12; if (i % 2 == 0) root(m, x, z, cos(g + 1.6f) * d, G, sin(g + 1.6f) * d, 0.35f, 0.1f, ease((e - 4) / 10) * left); else root(m, 0, 0, cos(a) * r, G + 0.05f, sin(a) * r, 0.3f, 0.12f, ease((e - 2) / 10) * left); }
        for (int i = 0; i < 16; i++) { float q = frac(t * 0.012f + rnd(i, 2)), g = TAU * rnd(i, 3) + t * 0.02f, d = r * rnd(i, 4); leaf(m, cos(g) * d, G + 2.8f * (1 - q), sin(g) * d, 0.09f * left * smooth((t - 14) / 8), t * 0.2f + i); }
    }
    /** The one great trunk: roots run in to the middle, it heaves up, spreads, and sinks again. */
    private static void heave(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 10) / 10), e = t - 10, up = ease(e / 7) * left;
        for (int i = 0; i < 7; i++) { float g = i * TAU / 7 + 0.3f, d = r * (0.85f + 0.3f * rnd(i, 2)); scar(m, cos(g) * d * 0.6f, sin(g) * d * 0.6f, 0.8f * ease(t / 6), i * 2.0f, left); root(m, cos(g) * d, sin(g) * d, cos(g) * 0.4f, G + 0.2f + 1.5f * up, sin(g) * 0.4f, 0.5f + 0.3f * rnd(i, 3), 0.2f, ease((t - i * 0.6f) / 8) * left); }
        if (e < 0) { ringDust(m, 0, 0, 1.6f, t, 12, 10, 8); return; }
        erupt(m, 0, 0, 2.2f, e, left, 1); float h = 6.2f * up; if (h < 0.3f) return;
        to(0, G - 0.2f, 0, 1.05f); to(0.1f, G + h * 0.2f, -0.05f, 0.68f); to(-0.2f, G + h * 0.52f, 0.15f, 0.58f); to(0.1f, G + h * 0.8f, 0, 0.4f); if (!own(m, 0, 0)) stem(m, 1); else n = 0;
        for (int i = 0; i < 5; i++) { float g = i * TAU / 5 + 0.9f, x = cos(g) * h * 0.34f, z = sin(g) * h * 0.34f, y = G + h * (0.72f + 0.14f * (i % 2)); log(m, 0, G + h * 0.55f, 0, x, y, z, 0.24f * up, 0.1f); crown(m, x, y + 0.25f, z, h * 0.17f, i + 3, t, clear(m, x, y, z, 2.0f)); }
        crown(m, 0, G + h * 0.97f, 0, h * 0.24f, 9, t, clear(m, 0, G + h, 0, 2.5f));
        flutter(m, 0, G + h * 0.7f, 0, h * 0.55f, t, dur, 16, 21);
    }
    private static void trunkBreak(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 8) / 8);
        for (int i = 0; i < 8; i++) { float g = i * TAU / 8, o = 1.0f + 2.2f * ease(t / 4), h = (1.2f + 0.8f * rnd(i, 2)) * ease(t / 3); log(m, cos(g) * o * 0.55f, G, sin(g) * o * 0.55f, cos(g) * o, G + h * (1 - 0.8f * smooth((t - 12) / 14)), sin(g) * o, 0.2f * left, 0.015f); }
        splinters(m, 0, 0.6f, 0, t, dur, 22, 4.5f, 2.4f, 0.06f, 9); flutter(m, 0, 1.2f, 0, 1.0f + 2.5f * ease(t / 10), t, dur, 30, 31); ringDust(m, 0, 0, 3.4f, t, 20, 16, 5);
    }
    private static void barkGuard(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 7) / 7), in = ease(t / 8);
        for (int i = 0; i < 5; i++) { float g = i * TAU / 5 + t * 0.055f, d = (own(m, 0, 0) ? 1.7f : 1.15f) + 1.2f * (1 - in), x = cos(g) * d, z = sin(g) * d, y = G + (own(m, 0, 0) ? 0.55f : 1.05f) + 0.14f * sin(t * 0.2f + i * 1.7f) - 1.4f * (1 - in) - 0.8f * smooth((t - dur + 9) / 9);
            fig(m, PLATE, x, y, z, 0.038f * left, PI / 2 - g, 0, clear(m, x, y, z, 1.0f));
            float a = g + 0.63f; to(x * 0.9f, G + 0.05f, z * 0.9f, 0.09f); to(cos(a) * 0.95f, G + 0.5f, sin(a) * 0.95f, 0.065f); to(cos(a + 0.7f) * 0.55f, G + 0.95f, sin(a + 0.7f) * 0.55f, 0.035f); stem(m, ease((t - i) / 8) * left); }
        erupt(m, 0, 0, 1.3f, t, left, 4); flutter(m, 0, G + 1.2f, 0, 1.3f, t, dur, 12, 41);
    }
    /** The guardian itself is a model of its own: here the roots that throw it out of the ground, and its landing. */
    private static void guardian(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 9) / 9), up = ease(t / 5);
        for (int i = 0; i < 9; i++) { float g = i * TAU / 9 + 0.2f; root(m, cos(g) * 2.6f, sin(g) * 2.6f, cos(g + 0.5f) * 0.9f, G + (1.8f + 1.0f * rnd(i, 3)) * up, sin(g + 0.5f) * 0.9f, 0.45f, 0.19f, ease((t - i * 0.35f) / 6) * left * clear(m, 0, 0, 0, 1.5f)); }
        erupt(m, 0, 0, 2.3f, t, left, 2); splinters(m, 0, G + 0.4f, 0, t - 3, 20, 14, 3.0f, 2.0f, 0.04f, 13); flutter(m, 0, 0.6f, 0, 2.0f, t, dur, 20, 51);
        for (int i = 0; i < 3; i++) { float g = i * TAU / 3 + 1.0f; crown(m, cos(g) * 1.4f, G + 2.0f * up, sin(g) * 1.4f, 0.42f * smooth((t - 4) / 5), i, t, left * clear(m, cos(g) * 1.4f, G + 2, sin(g) * 1.4f, 1.2f)); }
    }
    private static void seedFly(MagicMesh m, float t, float dur, float len) {
        flutter(m, HX + 0.3f, HY, HZ, 0.35f, t, 8, 6, 5);
        for (int i = 0; i < 5; i++) { float e = t - (i % 3) * 0.8f; if (e < 0) continue; float x = 1.4f + 1.05f * e; if (x > len) continue; float f = x / len, a = i * TAU / 5 + e * 0.25f, o = 0.75f * sin(PI * clamp(f * 0.9f)) + 0.1f, y = o * sin(a) - 0.25f * (1 - clamp(e / 3)), z = o * cos(a) + 0.3f * (1 - clamp(e / 3));
            fig(m, SEED, x, y, z, 0.038f * smooth(e / 2 + 0.4f), PI / 2, 0.1f * sin(a), clear(m, x, y, z, 0.8f)); for (int k = 1; k < 4; k++) if (x - 0.4f * k > 1.2f) leaf(m, x - 0.4f * k, y + 0.08f * sin(a + k), z + 0.08f * cos(a + k), 0.07f * (1 - k / 4f), a + k); }
    }
    private static void sprout(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 6) / 6), open = ease(t / 6);
        for (int k = 0; k < 4; k++) PaintFigure.bend(1 + k, k % 2 == 0 ? 0 : (k == 1 ? -1.1f : 1.1f) * (1 - open), 0, k % 2 == 1 ? 0 : (k == 0 ? 1.1f : -1.1f) * (1 - open));
        rise(m, SPROUT, 0, G - 1.0f * (1 - open) - 1.2f * smooth((t - dur + 8) / 8), 0, 0.078f, 0.4f, 1); erupt(m, 0, 0, 1.3f, t, left, 6); splinters(m, 0, 0, 0, t, 14, 10, 2.0f, 1.2f, 0.038f, 17); flutter(m, 0, 0.3f, 0, 0.9f, t, dur, 10, 61);
    }
    private static void timber(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 12) / 12);
        for (int i = -4; i <= 4; i++) { float z = i * 0.56f, x = -0.14f * Math.abs(i) * Math.abs(i) * 0.4f, e = t - Math.abs(i) * 0.9f; if (e < 0) continue; float h = (2.5f + 0.5f * rnd(i + 5, 3) - 0.1f * Math.abs(i)) * (ease(e / 5) + 0.08f * sin(PI * clamp((e - 5) / 4))) * left * (own(m, -3, 0) ? 0.45f : 1);
            if (h > 0.1f) { log(m, x, G - 0.1f, z, x + 0.05f * sin(i * 2.0f), G + h, z, 0.24f, 0.22f); log(m, x + 0.05f * sin(i * 2.0f), G + h, z, x + 0.05f * sin(i * 2.0f), G + h + 0.28f * clamp(h), z, 0.13f, 0.012f); }
            erupt(m, x + 0.1f, z, 0.55f, e, left, i + 4); if (i % 3 == 0) if (!own(m, -3, 0)) crown(m, x - 0.1f, G + h * 0.78f, z + 0.2f, 0.28f * smooth((e - 5) / 5), i + 7, t, left * clear(m, x, G + h * 0.8f, z, 1.0f)); }
        float grip = ease((t - 6) / 8); for (int s = -1; s < 2; s += 2) { to(-0.4f, G + 0.1f, s * 2.6f, 0.12f); to(0.34f, G + 0.8f, s * 1.5f, 0.1f); to(-0.26f, G + 1.3f, s * 0.5f, 0.08f); to(0.32f, G + 1.6f, -s * 0.6f, 0.05f); stem(m, grip * left); }
    }
    private static void wallBreak(MagicMesh m, float t, float dur) { float left = 1 - smooth((t - dur + 6) / 6); ringDust(m, 0, 0, 2.2f, t, 16, 12, 9); splinters(m, 0, -0.3f, 0, t, dur, 10, 2.4f, 1.4f, 0.035f, 19); clods(m, 0, 0, t, 18, 12, 0.6f, 1.8f, 1.2f, 0.1f, 7); flutter(m, 0, 0.2f, 0, 1.4f, t, dur, 10, 71); }
    private static void canopy(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 16) / 16), up = ease(t / 16) * left, rr = Math.max(3.0f, r * 0.75f);
        for (int i = 0; i < 4; i++) { float g = i * TAU / 4 + 0.785f, x = cos(g) * rr, z = sin(g) * rr; erupt(m, x, z, 1.1f, t - i, left, i); if (up <= 0.02f) continue;
            to(x * 1.1f, G - 0.2f, z * 1.1f, 0.42f); to(x, G + 0.7f * up, z, 0.27f); to(x * 0.93f, G + 2.3f * up, z * 0.93f, 0.23f); to(x * 0.66f, G + 3.8f * up, z * 0.66f, 0.17f); to(x * 0.25f, G + 4.5f * up, z * 0.25f, 0.09f); stem(m, 1);
            for (int k = 0; k < 2; k++) root(m, x * 1.1f, z * 1.1f, x + 1.1f * cos(g + k * 2.6f - 1.3f), G, z + 1.1f * sin(g + k * 2.6f - 1.3f), 0.2f, 0.13f, up); }
        float grow = smooth((t - 9) / 10) * left;
        for (int i = 0; i < 13; i++) { float g = i * 2.4f, d = i == 0 ? 0 : rr * (i < 6 ? 0.55f : 0.95f), x = cos(g) * d, z = sin(g) * d, y = G + 4.8f - 0.55f * d / rr * d / rr * 2 + 0.3f * rnd(i, 5); crown(m, x, y * up + G * (1 - up), z, (1.0f + 0.3f * rnd(i, 6)) * grow, i, t, clear(m, x, y, z, 2.0f)); }
        scar(m, 0, 0, 1.6f * ease(t / 8), 1.0f, left);
        for (int i = 0; i < 24; i++) { float q = frac(t * 0.009f + rnd(i, 2)), g = TAU * rnd(i, 3), d = rr * rnd(i, 4); float x = cos(g) * d + 0.3f * sin(t * 0.08f + i), z = sin(g) * d, y = G + 4.2f * (1 - q); leaf(m, x, y, z, 0.09f * grow * clear(m, x, y, z, 1.2f), t * 0.15f + i); }
    }
    private static void fist(MagicMesh m, float t, float dur, float len) {
        float go = ease(t / 6), x = 1.4f + (Math.max(2.5f, len) - 1.4f) * go, left = 1 - smooth((t - dur + 5) / 5), in = smooth(t / 2), y = -0.5f * (1 - in) - 0.1f, z = 0.4f * (1 - in);
        fig(m, FISTF, x, y, z, 0.072f * smooth(t / 3 + 0.3f) * left, PI / 2, 0, clear(m, x, y, z, 1.6f));
        float back = x - 1.6f; if (back > 1.0f) { for (int i = 0; i < 2; i++) { for (int k = 0; k <= 5; k++) { float f = k / 5f, a = f * 5 + i * PI; to(mix(0.9f, back, f), mix(-0.9f, y, f) + 0.2f * sin(a), mix(0.45f, z, f) + 0.25f * cos(a), 0.05f + 0.09f * f); } stem(m, left); } }
        if (t > 4) { splinters(m, x + 0.5f, y, z, t - 5, 14, 12, 1.8f, 1.0f, 0.038f, 23); flutter(m, x, y, z, 0.9f, t, dur, 14, 81); }
    }
    private static void acornFly(MagicMesh m, float t, float dur, float len) {
        flutter(m, HX + 0.3f, HY, HZ, 0.35f, t, 8, 6, 9);
        for (int i = 0; i < 4; i++) { float e = t - i * 1.2f; if (e < 0) continue; float x = 1.5f + 1.25f * e; if (x > len) continue; float f = clamp(x / len), in = clamp(e / 3), y = ((i % 2) * 0.5f - 0.1f) * in - 0.35f * (1 - in) + 0.5f * sin(PI * f), z = (i - 1.5f) * 0.36f * in + 0.3f * (1 - in);
            fig(m, ACORNF, x, y, z, 0.036f, PI / 2 + i, e * 0.9f, clear(m, x, y, z, 0.8f)); for (int k = 1; k < 5; k++) if (x - 0.35f * k > 1.2f) m.sprite(SMOKE, false, x - 0.35f * k, y, z, 0.11f * (1 - k / 6f), k + i, alpha(CREAM, 0.6f * (1 - k / 5f))); }
    }
    private static void acornHit(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 6) / 6), q = Math.min(1, t / 14);
        for (int i = 0; i < 2; i++) fig(m, CAP, (i * 2 - 1) * 1.3f * ease(q), Math.max(G + 0.1f, 0.2f + 2.0f * q * (1 - q) - 1.2f * q * q), (i - 0.5f) * 0.7f * q, 0.046f * left, i * 2 + t * 0.2f * (1 - q), t * 0.35f * (1 - q) + i, 1);
        splinters(m, 0, 0, 0, t, dur, 14, 2.4f, 1.2f, 0.048f, 29); flutter(m, 0, 0.2f, 0, 0.9f, t, dur, 8, 91); ringDust(m, 0, 0, 1.1f, t, 12, 8, 11);
        if (t < 8) for (int i = 0; i < 5; i++) { float a = i * TAU / 5 + 0.4f, o = 1.6f * ease(t / 3); log(m, 0, 0, 0, cos(a) * o, (i % 2 - 0.3f) * o, sin(a) * o, 0.13f * (1 - t / 8), 0.008f); }
    }
    private static void snap(MagicMesh m, float t, float dur, float len) {
        float left = 1 - smooth((t - dur + 5) / 5), swing = ease(t / 6), a = -1.25f + 2.2f * swing, L = Math.max(3.5f, len);
        float c = cos(a), s = sin(a), y = -0.55f; float bx = 0.9f, bz = 0.7f * (1 - swing);
        for (int k = 0; k <= 5; k++) { float f = k / 5f, bend = a - 0.7f * f * sin(PI * clamp(t / 7)); to(bx + cos(bend) * f * L, y + 0.25f * sin(PI * f), bz + sin(bend) * f * L, 0.24f * (1 - 0.7f * f)); } int was = n; if (t < 8) { stem(m, ease(t / 3)); } else n = 0;
        float ex = bx + cos(a) * L * 0.62f, ez = bz + sin(a) * L * 0.62f;
        if (t < 8) { float g = a + 0.8f; log(m, ex, y + 0.25f, ez, ex + cos(g) * 0.9f, y + 0.6f, ez + sin(g) * 0.9f, 0.09f, 0.04f); crown(m, ex + cos(g) * 1.0f, y + 0.65f, ez + sin(g) * 1.0f, 0.34f, 3, t, clear(m, ex, y, ez, 1.2f)); crown(m, bx + cos(a - 0.5f) * L, y, bz + sin(a - 0.5f) * L, 0.3f, 4, t, clear(m, bx + cos(a - 0.5f) * L, y, bz + sin(a - 0.5f) * L, 1.2f)); }
        else { splinters(m, ex, y, ez, t - 8, 14, 14, 1.8f, 0.8f, 0.04f, 33); flutter(m, ex, y, ez, 1.3f, t, dur, 16, 101); log(m, ex, y - 0.1f * (t - 8), ez, bx + cos(a - 0.3f) * L * (1 + 0.04f * (t - 8)), y - 0.25f * (t - 8), bz + sin(a - 0.3f) * L, 0.14f * left, 0.03f); }
        for (int k = 0; k <= 9; k++) { float f = k / 9f, b = a - 1.1f * f; float x = bx + cos(b) * L * 0.95f, z = bz + sin(b) * L * 0.95f; leaf(m, x, y + 0.2f * sin(k * 2.0f), z, 0.12f * swing * (1 - f) * left * clear(m, x, y, z, 1.0f), t * 0.4f + k); }
    }
    private static void amber(MagicMesh m, float x, float y, float z, float half, float turn) { half *= debris(m, x, y, z); if (half < 0.012f) return; bit(m, x, y, z, half, half, turn, 193, 449, 62, 62, WHITE); }
    private static void sapHold(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 9) / 9), in = ease(t / 5);
        for (int i = 0; i < 4; i++) { float g = i * TAU / 4 + 0.5f; root(m, cos(g) * 1.6f, sin(g) * 1.6f, cos(g + 1.3f) * 0.42f, G + 0.55f + 0.22f * i, sin(g + 1.3f) * 0.42f, 0.4f, 0.13f, ease((t - i) / 7) * left); scar(m, cos(g) * 1.4f, sin(g) * 1.4f, 0.5f * in, g, left); }
        for (int i = 0; i < 26; i++) { float g = i * 2.4f, h = 1.6f * rnd(i, 3) * rnd(i, 3), drip = frac(t * 0.012f + rnd(i, 4)), d = 0.42f + 0.1f * rnd(i, 5); float y = G + Math.max(0.05f, h - 0.5f * drip); cube(m, cos(g) * d, y * in, sin(g) * d, (0.075f + 0.05f * rnd(i, 6)) * left * in * (own(m, 0, 0) ? 0 : 1), g, 0.3f, 0xFFC86A00, 0xFFFFD060); }
        for (int i = 0; i < 9; i++) { float g = i * TAU / 9, d = 0.55f + 0.7f * rnd(i, 8) * in; cube(m, cos(g) * d, G + 0.02f, sin(g) * d, 0.09f * left, g, 0, 0xFFB45A00, 0xFFE89820); }
        m.light(0, G + 0.6f, 0, 0.8f, AMBER, 0.3f * left);
    }
    private static void rooted(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 9) / 9);
        for (int i = 0; i < 7; i++) { float g = i * TAU / 7 + 0.2f, d = 2.0f + 0.9f * rnd(i, 2), grow = ease((t - i * 0.5f) / 7) * left; root(m, cos(g) * 0.45f, sin(g) * 0.45f, cos(g) * d, G - 0.1f, sin(g) * d, 0.55f, 0.2f, grow); float h = g + 0.45f; root(m, cos(g) * 1.1f, sin(g) * 1.1f, cos(h) * (d + 0.5f), G - 0.05f, sin(h) * (d + 0.5f), 0.25f, 0.09f, grow); }
        for (int i = 0; i < 4; i++) { float g = i * TAU / 4 + 0.7f; to(cos(g) * 0.75f, G - 0.05f, sin(g) * 0.75f, 0.13f); to(cos(g + 0.5f) * 0.45f, G + 0.45f, sin(g + 0.5f) * 0.45f, 0.09f); to(cos(g + 1.2f) * 0.38f, G + 0.85f, sin(g + 1.2f) * 0.38f, 0.04f); stem(m, ease((t - 5) / 7) * left); }
        erupt(m, 0, 0, 1.4f, t, left, 8); flutter(m, 0, G + 1.0f, 0, 1.0f, t, dur, 8, 111);
    }
    private static void storm(MagicMesh m, float t, float dur, float r) {
        float in = ease(t / 10), left = 1 - smooth((t - dur + 14) / 14);
        for (int i = 0, k = m.some(240, 120); i < k; i++) { float h = rnd(i, 3), g = i * 2.4f + t * (0.2f - 0.08f * rnd(i, 4)) , d = r * in * (0.22f + 0.78f * (float) Math.sqrt(rnd(i, 5))) * (0.75f + 0.25f * h), x = cos(g) * d, z = sin(g) * d, y = G + 0.15f + 3.6f * h * h + 0.3f * sin(g * 2 + i); leaf(m, x, y, z, 0.23f * left * in * clear(m, x, y, z, 1.6f), t * 0.5f + i); }
        for (int i = 0; i < 10; i++) { float g = i * 1.9f + t * 0.16f, d = r * in * (0.4f + 0.6f * rnd(i, 7)), y = G + 0.4f + 2.2f * rnd(i, 8), x = cos(g) * d, z = sin(g) * d; if (i % 2 == 0) fig(m, SEED, x, y, z, 0.022f * left, -g, 0.3f, clear(m, x, y, z, 1.2f)); else { float a = g - 0.35f; log(m, x, y, z, cos(a) * d, y + 0.1f, sin(a) * d, 0.035f * left * clear(m, x, y, z, 1.2f), 0.012f); } }
        for (int i = 0; i < 9; i++) { float g = i * TAU / 9 + t * 0.12f, d = r * 0.8f * in; dust(m, cos(g) * d, G + 0.3f, sin(g) * d, 0.7f, i, 0.4f * left * clear(m, cos(g) * d, G, sin(g) * d, 1.6f)); }
    }
    /** The old grove: six ancient oaks rise round the whole field, lean in and strike its middle with their boughs. */
    private static void ancients(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 16) / 16), R = 15, lean = smooth((t - 150) / 40), hit = clamp((t - 192) / 9), back = smooth((t - 225) / 30), e = t - 201;
        for (int i = 0; i < 12; i++) { float g = i * TAU / 12 + 0.2f; root(m, cos(g) * R * 1.15f, sin(g) * R * 1.15f, cos(g) * R * 0.25f, G, sin(g) * R * 0.25f, 0.5f, 0.3f, ease((t - 10 - i * 2) / 60) * left); }
        for (int i = 0; i < 6; i++) { float g = i * TAU / 6 + 0.5f, x = cos(g) * R, z = sin(g) * R, born = 25 + i * 9, up = ease((t - born) / 45) * left; erupt(m, x, z, 2.6f, t - born, left, i); if (up <= 0.02f) continue;
            float in = 0.24f * lean * (1 - back), tx = x * (1 - in), tz = z * (1 - in), h = 10.5f * up;
            to(x * 1.04f, G - 0.3f, z * 1.04f, 1.5f); to(x, G + h * 0.16f, z, 0.95f); to(mix(x, tx, 0.4f), G + h * 0.55f, mix(z, tz, 0.4f), 0.75f); to(tx, G + h * 0.86f, tz, 0.5f); stem(m, 1);
            float s = hit * hit * (1 - back), ax = tx * mix(0.62f, 0.18f, s), az = tz * mix(0.62f, 0.18f, s), ay = G + mix(h * 1.05f, 0.6f, s);
            to(mix(x, tx, 0.6f), G + h * 0.68f, mix(z, tz, 0.6f), 0.55f); to(tx * 0.72f - tz * 0.04f, G + mix(h * 0.98f, h * 0.55f, s), tz * 0.72f + tx * 0.04f, 0.38f); to(ax, ay, az, 0.2f); stem(m, up);
            if (t < 150 || e >= 0) {} crown(m, tx, G + h, tz, 2.3f * up, i + 1, t, clear(m, tx, G + h, tz, 4)); crown(m, ax, ay + 0.4f * (1 - s), az, 1.0f * up, i + 9, t, clear(m, ax, ay, az, 2.5f));
            for (int k = 0; k < 3; k++) { float a = g + k * 1.3f - 1.3f; root(m, x, z, x + cos(a) * 3.0f, G - 0.1f, z + sin(a) * 3.0f, 0.5f, 0.4f, up); } }
        for (int i = 0; i < 30; i++) { float q = frac(t * 0.011f + rnd(i, 2)), g = TAU * rnd(i, 3) + t * 0.01f, d = R * rnd(i, 4); leaf(m, cos(g) * d, G + 9 * (1 - q), sin(g) * d, 0.2f * left * smooth((t - 60) / 30), t * 0.15f + i); }
        if (e >= 0) { scar(m, 0, 0, 7.5f * ease(e / 6), 0.7f, left); ringDust(m, 0, 0, 3 + 12 * ease(e / 16), e, 24, 24, 3); splinters(m, 0, 0.3f, 0, e, 45, 26, 9, 4, 0.11f, 43); clods(m, 0, 0, e, 30, 26, 1, 8, 3.5f, 0.28f, 9);
            for (int i = 0; i < 14; i++) { float g = i * TAU / 14 + 0.1f, d = 3.0f + 4.0f * rnd(i, 6), h = (1.8f + 2.6f * rnd(i, 7)) * ease((e - rnd(i, 8) * 3) / 4) * (1 - smooth((e - 45) / 30)) * left; if (h > 0.1f) log(m, cos(g) * d, G - 0.2f, sin(g) * d, cos(g) * (d + h * 0.35f), G + h, sin(g) * (d + h * 0.35f), 0.42f, 0.02f); } }
    }
}
