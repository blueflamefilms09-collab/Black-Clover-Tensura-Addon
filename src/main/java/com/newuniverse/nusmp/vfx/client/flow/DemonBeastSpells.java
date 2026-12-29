package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Demon Beast Magic: an aura like shaggy black hair with a violet rim, out of which the beasts of the underworld push their heads, paws and tails. They come, bite, and fall apart into rags of hair; what stays is the torn ground. */
final class DemonBeastSpells extends MagicArt {
    private static final String[] PAGES = {"demon_beast_strike", "chimera_claw_rend", "demon_porcupine_stingers", "chimeras_roar", "chimera_fang_lunge", "terror_howl", "horned_spirit_rush", "chimera_hunting_ground", "demon_beast_mantle",
        "underworld_hide", "hydras_many_heads", "hydras_regrowth", "chimera_tail_lash", "cerberus_triple_bite", "underworld_stampede", "ultimate_demonbeast"};
    private static final int STRIKE = 0, REND = 1, STINGERS = 2, ROAR = 3, LUNGE = 4, HOWL = 5, RUSH = 6, GROUND = 7, MANTLE = 8, HIDE = 9, HEADS = 10, REGROWTH = 11, TAIL = 12, CERBERUS = 13, STAMPEDE = 14, ULTIMATE = 15;
    private static final int VIOLET = 0xFF7A3CD8, PALE = 0xFFFFFFFF, AMBER = 0xFFFFB020;
    private static final float W0 = 236, W1 = 300;
    @Override String[] pages() { return PAGES; }
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) { G = spell == LUNGE || spell == RUSH ? -1 : -1.5f; switch (spell) { case STRIKE -> strike(m, t, dur, len); case REND -> rend(m, t, dur, len); case STINGERS -> stingers(m, t, dur, len); case ROAR -> roar(m, t, dur, len); case LUNGE -> lunge(m, t, dur, len); case RUSH -> rush(m, t, dur, len); case HEADS -> neck(m, t, dur, len); case TAIL -> tail(m, t, dur, len); case CERBERUS -> cerberus(m, t, dur, len); case STAMPEDE -> stampede(m, t, dur, len); default -> { return false; } } return true; }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) { G = 0.02f; switch (spell) { case HOWL -> howl(m, t, dur, r); case GROUND -> hunting(m, t, dur, r); case HEADS -> heads(m, t, dur, r); case ULTIMATE -> packs(m, t, dur, r); default -> { return false; } } return true; }
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) { G = -0.97f; switch (spell) { case STRIKE -> bitten(m, t, dur, p); case REND, GROUND, LUNGE -> { if (p < 0.47f) bleeding(m, t, dur); else if (spell == LUNGE) lunged(m, t, dur, p); else if (spell == REND) torn(m, t, dur, p); else clawed(m, t, dur, p); } case STINGERS -> { if (p > 0.6f) bristle(m, t, dur, p); else pricked(m, t, dur, p); } case ROAR -> roared(m, t, dur, p); case RUSH -> trampled(m, t, dur, p); case MANTLE -> mantle(m, t, dur, p); case HIDE -> hide(m, t, dur, p); case HEADS -> { if (p > 1) called(m, t, dur, p); else if (p < 0.5f) bleeding(m, t, dur); else hydraBite(m, t, dur, p); } case REGROWTH -> regrowth(m, t, dur, p); case CERBERUS -> snapped(m, t, dur, p); default -> { return false; } } return true; }
    @Override float blow(int spell, float dur) { return switch (spell) { case ROAR -> dur > 27 ? 3 : -1; case HOWL -> 5; case ULTIMATE -> dur > 175 ? 171 : -1; default -> -1; }; }

    static final int WHITE = 0xFFFFFFFF, DUST = 0xFF8E7F70, MUD = 0xFF5A4238, SOIL = 0xFF6B4A32, TURF = 0xFF5C8A3A;
    static final float TAU = 6.2832f, PI = 3.1416f;
    static final int KIT = picture("magic_kit_demon_beast");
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
    // ------------------------------------------------------------------ the aura: hair of darkness. A surface of knots, drawn twice: below the pale hair, over it the black, torn away a little further, so that every strand has a rim of its own
    private static final int GRID = 700;
    private static final float[] GX = new float[GRID], GY = new float[GRID], GZ = new float[GRID], GL = new float[GRID], GU = new float[GRID], GV = new float[GRID]; private static int gn;
    /** One knot: place, where on the endless picture of hair (v falls towards the tips), how thick it is there. */
    private static void knot(float x, float y, float z, float u, float v, float left) { if (gn >= GRID) return; GX[gn] = x; GY[gn] = y; GZ[gn] = z; GU[gn] = u; GV[gn] = v; GL[gn++] = clamp(left); }
    /** Draws the knots, {@code across} in a row. {@code gap}: how much more of the black is torn away: small = thin pale edges; 9 = only the pale hair. */
    private static void coat(MagicMesh m, int across, float gap) {
        int rows = gn / across; gn = 0;
        for (int pass = 0; pass < 2; pass++) { if (pass == 1 && gap > 1) return;
            for (int i = 0; i + 1 < rows; i++) for (int k = 0; k + 1 < across; k++) {
                int a = i * across + k; float most = 0, u0 = 9e9f, v0 = 9e9f; for (int j = 0; j < 4; j++) { int c = a + (j == 1 || j == 2 ? 1 : 0) + (j > 1 ? across : 0); most = Math.max(most, GL[c] - (pass == 1 ? gap : 0)); u0 = Math.min(u0, GU[c]); v0 = Math.min(v0, GV[c]); } if (most < 0.03f) continue; u0 = (float) Math.floor(u0); v0 = (float) Math.floor(v0);
                for (int j = 0; j < 4; j++) { int c = a + (j == 1 || j == 2 ? 1 : 0) + (j > 1 ? across : 0); float L = GL[c], x = GX[c], y = GY[c], z = GZ[c]; if (pass == 1) { float dx = m.eye(0) - x, dy = m.eye(1) - y, dz = m.eye(2) - z, s = 0.006f + 0.016f / Math.max(0.3f, (float) Math.sqrt(dx * dx + dy * dy + dz * dz)); x += dx * s; y += dy * s; z += dz * s; }
                    Q[j * 5] = x; Q[j * 5 + 1] = y; Q[j * 5 + 2] = z; Q[j * 5 + 3] = ((pass == 0 ? 0 : 128) + clamp((GU[c] - u0) / 2) * 127.9f + 0.05f) / 512; Q[j * 5 + 4] = (384 + clamp((GV[c] - v0) / 2) * 127.9f + 0.05f) / 512; C[j] = pass == 0 ? alpha(PALE, L) : alpha(WHITE, Math.max(0, L - gap)); }
                m.face(KIT, false, Q, C);
            }
        }
    }
    /** Draws the knots as a scaled hide. */
    private static void scales(MagicMesh m, int across) {
        int rows = gn / across; gn = 0; for (int i = 0; i + 1 < rows; i++) for (int k = 0; k + 1 < across; k++) { int a = i * across + k; if (GL[a] < 0.03f && GL[a + across] < 0.03f) continue; float u0 = (float) Math.floor(Math.min(GU[a], GU[a + 1])), v0 = (float) Math.floor(Math.min(GV[a], GV[a + across]));
            for (int j = 0; j < 4; j++) { int c = a + (j == 1 || j == 2 ? 1 : 0) + (j > 1 ? across : 0); Q[j * 5] = GX[c]; Q[j * 5 + 1] = GY[c]; Q[j * 5 + 2] = GZ[c]; Q[j * 5 + 3] = (256 + clamp((GU[c] - u0) / 2) * 127.9f + 0.05f) / 512; Q[j * 5 + 4] = (304 + clamp(GV[c] - v0) * 63.9f + 0.05f) / 512; C[j] = alpha(WHITE, GL[c]); }
            int q = m.quads(); m.face(KIT, false, Q, C); lit(m, q); }
    }
    private static void to(float x, float y, float z, float w, float left) { if (n < MOST) { PX[n] = x; PY[n] = y; PZ[n] = z; PW[n] = Math.max(0.004f, w); PL[n++] = left; } }
    /** A body of streaming hair along the points given, round, {@code seg} sides. {@code gap} below 0: it wears scales. The hairs run along it with {@code speed} tiles a tick, {@code around} tiles round it, {@code grain} tiles to a block; it swells and sways by itself. */
    private static void fur(MagicMesh m, int seg, float t, float speed, float around, float grain, int salt, float gap, float wild) {
        int c = n; n = 0; if (c < 2) return; float ax = PX[c - 1] - PX[0], ay = PY[c - 1] - PY[0], az = PZ[c - 1] - PZ[0], al = (float) Math.sqrt(ax * ax + ay * ay + az * az), along = 0; boolean up = Math.abs(ay) > 0.6f * al;
        for (int i = 0; i < c; i++) {
            int a = Math.max(0, i - 1), b = Math.min(c - 1, i + 1); float dx = PX[b] - PX[a], dy = PY[b] - PY[a], dz = PZ[b] - PZ[a], l = 1 / Math.max(1e-4f, (float) Math.sqrt(dx * dx + dy * dy + dz * dz)); dx *= l; dy *= l; dz *= l;
            float sx = up ? 0 : -dz, sy = up ? dz : 0, sz = up ? -dy : dx; l = 1 / Math.max(1e-4f, (float) Math.sqrt(sx * sx + sy * sy + sz * sz)); sx *= l; sy *= l; sz *= l; float ox = sy * dz - sz * dy, oy = sz * dx - sx * dz, oz = sx * dy - sy * dx;
            if (i > 0) along += (float) Math.sqrt((PX[i] - PX[i - 1]) * (PX[i] - PX[i - 1]) + (PY[i] - PY[i - 1]) * (PY[i] - PY[i - 1]) + (PZ[i] - PZ[i - 1]) * (PZ[i] - PZ[i - 1])); float v = t * speed - along * grain + salt * 0.37f;
            for (int k = 0; k <= seg; k++) { float g = TAU * (k % seg) / seg, r = PW[i] * (1 + wild * (0.6f * sin(g * 2 + along * 2.1f - t * 0.55f + salt) + 0.5f * sin(g * 3 - along * 3.3f + t * 0.8f + salt * 2))); knot(PX[i] + (sx * cos(g) + ox * sin(g)) * r, PY[i] + (sy * cos(g) + oy * sin(g)) * r, PZ[i] + (sz * cos(g) + oz * sin(g)) * r, around * k / seg + salt * 0.61f, v, PL[i]); }
        }
        if (gap < 0) scales(m, seg + 1); else coat(m, seg + 1, gap);
    }
    /** A ring of torn hair standing on the ground; {@code lean} blocks its tips hang outward; {@code from}..{@code full}: the part of the round that is there. */
    private static void wall(MagicMesh m, float x, float z, float r, float high, float t, float speed, float left, float lean, int sides, int salt, float gap) {
        if (r < 0.05f || left < 0.03f) return; int s = m.some(sides, sides / 2 + 2); float tiles = Math.max(2, Math.round(r * 2.2f)) * 1f;
        for (int i = 0; i < 4; i++) { float f = i / 3f; for (int k = 0; k <= s; k++) { float a = TAU * (k % s) / s, h = high * (0.72f + 0.30f * sin(a * 3 + salt + t * 0.05f) + 0.24f * sin(a * 7 - t * 0.09f + salt * 2)), R = r + lean * f * f + 0.10f * sin(a * 5 + t * 0.2f + f * 4) * f; knot(x + cos(a) * R, G + 0.01f + h * f, z + sin(a) * R, tiles * k / s, t * speed - f * Math.max(0.5f, high * 0.55f) + salt * 0.37f, left * (1 - 0.88f * f)); } }
        coat(m, s + 1, gap);
    }
    /** How much of a thing of that size may be drawn so close to the eye: nothing stands in the caster's own face. */
    private static float clear(MagicMesh m, float x, float y, float z, float r) { float a = m.eye(0) - x, b = m.eye(1) - y, c = m.eye(2) - z; return smooth(((float) Math.sqrt(a * a + b * b + c * c) - r) / (r * 0.35f)); }
    /** One lock of the mane: rooted at x y z, along dx dy dz for {@code len}, bent by {@code drop} blocks (down below 0) at its tip, always broad to the eye. */
    private static void lock(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float len, float half, float drop, int salt, float left) {
        if (left < 0.04f || len < 0.05f) return; len *= 0.72f; half *= 1.55f; drop -= 0.22f * len; float l = 1 / Math.max(1e-4f, (float) Math.sqrt(dx * dx + dy * dy + dz * dz)); dx *= l; dy *= l; dz *= l; float ex = m.eye(0) - x, ey = m.eye(1) - y, ez = m.eye(2) - z, sx = dy * ez - dz * ey, sy = dz * ex - dx * ez, sz = dx * ey - dy * ex; l = half / Math.max(1e-4f, (float) Math.sqrt(sx * sx + sy * sy + sz * sz)); sx *= l; sy *= l; sz *= l; int u = 26 * (salt % 6); float turn = 0.22f * sin(salt * 2.7f) * len;
        for (int k = 0; k < 3; k++) { for (int i = 0; i < 4; i++) { float f = (k + (i > 1 ? 1 : 0)) / 3f, s = i == 1 || i == 2 ? 1 : -1, w = s * (1 - 0.12f * f), b = turn * f * f / half; Q[i * 5] = x + dx * len * f + sx * (w + b); Q[i * 5 + 1] = y + dy * len * f + sy * (w + b) + drop * f * f; Q[i * 5 + 2] = z + dz * len * f + sz * (w + b); Q[i * 5 + 3] = (u + (s > 0 ? 23.9f : 0.1f)) / 512; Q[i * 5 + 4] = (320 - 63.9f * f - 0.05f) / 512; C[i] = alpha(WHITE, left); } m.face(KIT, false, Q, C); }
    }
    /** The stroke of one claw: an arc round c in the plane of a and b (unit), from {@code a0} to {@code a1}, hollow like a blade; {@code grow}: how far it is drawn, {@code left}: it thins from behind. */
    private static void stroke(MagicMesh m, float x, float y, float z, float ax, float ay, float az, float bx, float by, float bz, float r, float a0, float a1, float wide, float grow, float left) {
        if (grow < 0.05f || left < 0.03f) return; float nx = ay * bz - az * by, ny = az * bx - ax * bz, nz = ax * by - ay * bx; int seg = 9;
        for (int s = -1; s < 2; s += 2) for (int k = 0; k < seg; k++) { float f0 = grow * k / seg; if (f0 + grow / seg < 0.9f * (1 - left)) continue; for (int i = 0; i < 4; i++) { float f = grow * (k + (i == 1 || i == 2 ? 1 : 0)) / seg, g = mix(a0, a1, f), c = cos(g), d = sin(g), in = i > 1 ? 1 : 0, R = r - in * wide * 0.92f, o = in * s * wide * 0.36f; Q[i * 5] = x + (ax * c + bx * d) * R + nx * o; Q[i * 5 + 1] = y + (ay * c + by * d) * R + ny * o; Q[i * 5 + 2] = z + (az * c + bz * d) * R + nz * o; Q[i * 5 + 3] = (160.1f + 127.8f * f / Math.max(0.3f, grow)) / 512; Q[i * 5 + 4] = (i > 1 ? 288.9f : 261.5f) / 512; C[i] = alpha(WHITE, left); } m.face(KIT, false, Q, C); }
    }
    /** Three claws tearing across the place x y z, seen full from where the blow comes from: {@code lean} the way they travel (0 straight down, above 0 towards the right), {@code R} the bend, {@code half} half the angle of the arc. */
    private static void rake(MagicMesh m, float x, float y, float z, float lean, float R, float half, float wide, float gap, float e, float left) {
        float dy = -cos(lean), dz = sin(lean), ny = sin(lean), nz = cos(lean); for (int k = -1; k < 2; k++) { float o = gap * k - R, h = half * (k == 0 ? 1 : 0.8f); stroke(m, x - 0.12f * Math.abs(k), y + ny * o, z + nz * o, -0.12f, ny, nz, 0, dy, dz, R, -h, h, wide * (k == 0 ? 1 : 0.82f), clamp((e - (k == 0 ? 0 : 0.35f)) / 1.6f), left); }
    }
    private static void scar(MagicMesh m, float x, float z, float half, float turn, float left, int salt) { lay(m, x, G + 0.014f + 0.002f * (salt % 5), z, half, turn, 256, 384, 96, WHITE, left); }
    private static void shadow(MagicMesh m, float x, float z, float half, float left, int salt) { lay(m, x, G + 0.008f + 0.002f * (salt % 3), z, half, salt * 1.9f, 352, 384, 96, WHITE, left); }
    /** A spike with four sides: {@code u v w h} its picture, point above. */
    private static void spike(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float len, float half, int u, int v, int w, int h, float left) {
        if (left < 0.04f || len < 0.03f) return; float l = 1 / Math.max(1e-4f, (float) Math.sqrt(dx * dx + dy * dy + dz * dz)); dx *= l; dy *= l; dz *= l; boolean up = Math.abs(dy) > 0.8f; float sx = up ? 0 : -dz, sy = up ? dz : 0, sz = up ? -dy : dx; l = 1 / Math.max(1e-4f, (float) Math.sqrt(sx * sx + sy * sy + sz * sz)); sx *= l; sy *= l; sz *= l; float ox = sy * dz - sz * dy, oy = sz * dx - sx * dz, oz = sx * dy - sy * dx; int was = m.quads();
        for (int k = 0; k < 4; k++) { for (int i = 0; i < 4; i++) { float g = (k + (i == 1 || i == 2 ? 1 : 0)) * PI / 2, r = half * (i > 1 ? 0.12f : 1), f = i > 1 ? len : 0, c = cos(g) * r, s = sin(g) * r; Q[i * 5] = x + dx * f + sx * c + ox * s; Q[i * 5 + 1] = y + dy * f + sy * c + oy * s; Q[i * 5 + 2] = z + dz * f + sz * c + oz * s; Q[i * 5 + 3] = (u + (i == 1 || i == 2 ? w - 0.1f : 0.1f)) / 512; Q[i * 5 + 4] = (v + (i > 1 ? 0.1f : h - 0.1f)) / 512; C[i] = alpha(WHITE, left); } m.face(KIT, false, Q, C); } lit(m, was);
    }
    private static void quill(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float len, float half, float left) { spike(m, x, y, z, dx, dy, dz, len, half, 188, 300, 8, 64, left); }
    private static void tooth(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float len, float half) { spike(m, x, y, z, dx, dy, dz, len, half, 200, 300, 8, 24, 1); }
    /** The magic circle, facing along n (flat on the ground or upright). */
    private static void circle(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float half, float turn, float left) {
        if (left < 0.04f || half < 0.05f) return; boolean flat = Math.abs(ny) > 0.8f; float sx = flat ? 1 : -nz, sz = flat ? 0 : nx, ux = flat ? 0 : 0, uy = flat ? 0 : 1, uz = flat ? 1 : 0; for (int i = 0; i < 4; i++) { float g = turn + (i + 0.5f) * PI / 2, c = cos(g) * half * 1.4142f, s = sin(g) * half * 1.4142f; Q[i * 5] = x + sx * c + ux * s; Q[i * 5 + 1] = y + uy * s; Q[i * 5 + 2] = z + sz * c + uz * s; Q[i * 5 + 3] = (384 + (i == 0 || i == 3 ? 127.9f : 0.1f)) / 512; Q[i * 5 + 4] = (256 + (i < 2 ? 0.1f : 127.9f)) / 512; C[i] = alpha(WHITE, left); } m.face(KIT, false, Q, C); m.halo(x, y, z, half * 0.9f, half * 1.5f, alpha(VIOLET, 0.35f * left));
    }
    /** A beast looking along {@code yaw} (PI / 2: along +x), each side lit; {@code left} below 1: its coat falls apart hair by hair. Bends set before are used. */
    private static void beast(MagicMesh m, PaintFigure f, float x, float y, float z, float size, float yaw, float tip, float left) { if (left > 0.05f) { int was = m.quads(); f.draw(m, x, y, z, size, yaw, tip, -99, 99, 0.1f, alpha(WHITE, left)); lit(m, was); } PaintFigure.rest(); }
    /** Climbs out of the ground: only what is above it is drawn. */
    private static void rise(MagicMesh m, PaintFigure f, float x, float y, float z, float size, float yaw, float left) { int was = m.quads(); f.draw(m, x, y, z, size, yaw, 0, G - y, 99, 0.12f, alpha(WHITE, left)); lit(m, was); PaintFigure.rest(); }
    /** The legs of a running beast; {@code first} its first hip, {@code shin} its first shin or -1. */
    private static void gallop(int first, int shin, float phase, float wide) { for (int k = 0; k < 4; k++) { float a = phase + (k == 1 ? 0.55f : k == 2 ? 2.7f : k == 3 ? 3.2f : 0), s = sin(a); PaintFigure.bend(first + k, wide * s, 0, 0); if (shin >= 0) PaintFigure.bend(shin + k, wide * (0.55f + 0.75f * Math.max(0, cos(a))), 0, 0); } }
    private static void run(float t, int i, float wide) { float a = t * 1.5f + i * 1.7f; gallop(3, 7, a, wide); PaintFigure.bend(0, 0.10f * sin(a + 0.8f), 0, 0); PaintFigure.bend(1, 0.10f - 0.12f * sin(a + 0.8f), 0, 0); PaintFigure.bend(2, 0.35f + 0.15f * sin(a * 0.7f), 0, 0); PaintFigure.bend(11, 0.25f * sin(a), 0.2f * sin(a * 0.6f), 0); }
    private static void eye(MagicMesh m, float x, float y, float z, float half, float left) { m.sprite(SOFT, true, x, y, z, half, 0, alpha(AMBER, left)); m.sprite(SOFT, true, x, y, z, half * 0.4f, 0, alpha(0xFFFFF4C0, left)); }
    /** Rags of hair thrown out from a place: what is left of a beast. */
    private static void rags(MagicMesh m, float x, float y, float z, float e, float life, int many, float far, float up, float size, int salt) {
        if (e < 0 || e >= life) return; for (int i = 0, k = m.some(many, many / 2); i < k; i++) { float T = life * (0.5f + 0.5f * rnd(i, salt)), q = e / T; if (q >= 1) continue; float a = TAU * (i + rnd(i, salt + 1)) / k, d = far * (0.25f + 0.75f * rnd(i, salt + 2)) * ease(q), Y = Math.max(G + 0.1f, y + up * (rnd(i, salt + 3) * 1.6f - 0.4f) * ease(q) - 0.5f * q * q), s = size * (0.6f + 0.8f * rnd(i, salt + 4)) * (1 - q * q), h = up * (rnd(i, salt + 3) * 1.6f - 0.4f); lock(m, x + cos(a) * d, Y, z + sin(a) * d, cos(a) * far, h, sin(a) * far, s * 1.7f, s * 0.42f, 0.3f * s * sin(i * 2.1f + e * 0.3f), i + salt, 1); }
    }
    /** Dark drops that fly and fall. */
    private static void drops(MagicMesh m, float x, float y, float z, float e, float life, int many, float far, float up, float size, int salt) {
        if (e < 0 || e >= life) return; for (int i = 0, k = m.some(many, many / 2); i < k; i++) { float T = life * (0.5f + 0.5f * rnd(i, salt)), q = e / T; if (q >= 1) continue; float a = TAU * (i + rnd(i, salt + 1)) / k, d = far * (0.3f + 0.7f * rnd(i, salt + 2)) * ease(q), Y = Math.max(G + 0.03f, y + up * rnd(i, salt + 3) * 2 * q - (up + y - G) * q * q), s = size * (0.5f + rnd(i, salt + 4)) * (1 - 0.6f * q); bit(m, x + cos(a) * d, Y, z + sin(a) * d, s, s, 0, 212, 300, 8, 8, WHITE); }
    }
    /** Motes of the aura that rise. */
    private static void motes(MagicMesh m, float x, float y, float z, float r, float high, float t, int many, float size, int salt, float live) { for (int i = 0, k = m.some(many, many / 2); i < k; i++) { float q = frac(t * (0.018f + 0.02f * rnd(i, salt)) + rnd(i, salt + 1)), a = TAU * rnd(i, salt + 2) + q, d = r * (float) Math.sqrt(rnd(i, salt + 3)), s = size * live * smooth(q * 8) * (1 - q * q) * (0.6f + 0.8f * rnd(i, salt + 4)); bit(m, x + cos(a) * d, y + high * q, z + sin(a) * d, s, s, 0, 224, 300, 8, 8, WHITE); } }
    /** The jaws that come from both sides and shut on a place: gather, snap, tear. They look along +x. {@code e} ticks since. */
    private static void bite(MagicMesh m, float x, float y, float z, float size, float e, float stay) {
        if (e < 0 || e > stay + 3) return; float shut = ease((e - 0.6f) / 1.5f), pull = smooth((e - 3) / 3), left = 1 - smooth((e - stay) / 3); PaintFigure.bend(1, -0.95f * (1 - shut) + 0.06f * sin(e * 2) * shut, 0, 0); PaintFigure.bend(2, 0.85f * (1 - shut), 0, 0); beast(m, MAW, x - 14 * size - 1.2f * (1 - ease(e / 1.6f)) - 0.35f * pull, y - 1.5f * size + 0.15f * pull, z, size, PI / 2, 0, left * smooth(e / 0.8f));
        for (int i = 0; i < 9; i++) { float a = (i + 0.5f) * PI / 9 * 2, c = cos(a), s = sin(a); lock(m, x - 13 * size - 0.35f * pull, y + c * 8 * size, z + s * 8 * size, -1, 0.75f * c, 0.75f * s, size * (17 + 7 * rnd(i, 5)), size * 4.4f, -size * 3, i, left); }
    }
    private static final PaintFigure HOUND = new PaintFigure("demon_beast_hound", KIT), PUP = new PaintFigure("demon_beast_pup", KIT), ELK = new PaintFigure("demon_beast_elk", KIT), BOAR = new PaintFigure("demon_beast_boar", KIT), LION = new PaintFigure("demon_beast_lion", KIT), MAW = new PaintFigure("demon_beast_maw", KIT),
        PAW = new PaintFigure("demon_beast_paw", KIT), DOG = new PaintFigure("demon_beast_cerberus", KIT), PIG = new PaintFigure("demon_beast_porcupine", KIT), VIPER = new PaintFigure("demon_beast_serpent", KIT), HYDRA = new PaintFigure("demon_beast_hydra", KIT);
    /** The hand that throws it: for a moment a sleeve of hair, low at the right. */
    private static void sleeve(MagicMesh m, float t, float hold, float size) {
        float left = span(t, -0.5f, 0.6f, hold, hold + 4); if (left <= 0.03f) return; for (int k = 0; k < 5; k++) { float f = k / 4f; to(HX - 0.55f + 0.70f * f, HY - 0.18f + 0.13f * f, HZ + 0.10f - 0.08f * f, size * (0.09f + 0.07f * sin(PI * f)), left * (0.97f - 0.4f * f * f)); } fur(m, 6, t, -0.16f, 1, 0.9f, 3, 0.10f, 0.14f);
        for (int i = 0; i < 4; i++) { float a = i * 1.6f + 0.6f; lock(m, HX - 0.25f + 0.1f * i, HY - 0.08f + 0.10f * sin(a), HZ + 0.10f * cos(a), -0.8f, 0.5f * sin(a), 0.5f * cos(a), 0.42f * size, 0.09f * size, -0.05f, i, left); }
    }
    /** The wound that bleeds on: a few dark drops, a little hair of the aura on it. */
    private static void bleeding(MagicMesh m, float t, float dur) { drops(m, 0, 0.1f, 0, t, dur, 7, 0.45f, 0.35f, 0.055f, 70); float left = span(t, 0, 1.5f, dur * 0.4f, dur - 1); for (int i = 0; i < 3; i++) lock(m, 0.05f, 0.15f - 0.2f * i, 0.18f * (i - 1), -0.3f, 0.4f, i - 1, 0.35f * left, 0.08f, 0.05f, i, left); }

    // ------------------------------------------------------------------ Underworld Beast Strike: a horned maw that snaps its way through the air
    private static void strike(MagicMesh m, float t, float dur, float len) {
        float x = 1.2f + 1.6f * t, k0 = 1 - smooth(t / 3.5f), y = HY * k0, z = HZ * k0, born = ease(t / 2.2f), left = 1 - smooth((t - dur + 3) / 3), chew = 0.5f + 0.5f * cos(t * 1.25f), s = 0.060f * born * (0.45f + 0.55f * smooth(t / 3)); sleeve(m, t, 2, 1);
        PaintFigure.bend(1, -0.62f * chew, 0, 0); PaintFigure.bend(2, 0.60f * chew, 0, 0); beast(m, MAW, x, y, z, s, PI / 2, 0, left); eye(m, x + 0.80f * s / 0.06f, y + 0.62f * s / 0.06f, z - 0.30f, 0.16f, left); eye(m, x + 0.80f * s / 0.06f, y + 0.62f * s / 0.06f, z + 0.30f, 0.16f, left);
        float back = Math.min(3.8f, 1.35f * t); for (int k = 0; k <= 7; k++) { float f = k / 7f; to(x - 0.25f - back * f, y - 0.05f + 0.16f * sin(f * 5 - t) * f, z + 0.16f * cos(f * 4 - t) * f, 0.42f * born * (1 - 0.80f * f), left * (1 - 0.75f * f * f)); } fur(m, 8, t, -0.10f, 2, 0.42f, 2, 0.10f, 0.16f);
        for (int i = 0; i < 12; i++) { float a = i * 2.4f, q = (i % 6) / 6f, c = cos(a), d = sin(a), r = 0.40f * born * (1 - 0.55f * q); lock(m, x - 0.45f - 1.7f * q * Math.min(1, back / 3), y + 0.12f + c * r, z + d * r, -1, 0.50f * c, 0.50f * d, born * (1.05f - 0.35f * q), 0.22f * born, 0.12f * sin(t + i), i, left); }
        for (int i = 0; i < 6; i++) { float X = 2 + 2.7f * i, e = t - (X - 1.2f) / 1.6f; if (e > 0 && X < len) scar(m, X, (i % 2 - 0.5f) * 0.5f, 0.55f * ease(e / 1.5f), PI / 2 + 0.3f * (i % 3 - 1), left * 0.95f, i); }
    }
    private static void bitten(MagicMesh m, float t, float dur, float p) {
        shadow(m, 0, 0, 1.5f * ease(t / 3), 1 - smooth((t - dur + 6) / 6), 1); bite(m, 0, 0.05f, 0, 0.082f, t + 0.4f, dur - 10); drops(m, 0, 0, 0, t - 2, 12, 12, 1.2f, 0.8f, 0.07f, 3); clods(m, 0, 0, t - 1.5f, dur - 2, 9, 0.4f, 1.6f, 1.1f, 0.13f, 4); ringDust(m, 0, 0, 1.4f, t - 1.8f, 11, 7, 5); rags(m, -0.6f, 0.2f, 0, t - dur + 10, 10, 12, 1.5f, 0.9f, 0.40f, 6);
        for (int i = 0; i < 3; i++) scar(m, 0.2f - 0.3f * i, (i - 1) * 0.55f, 0.6f * ease((t - 1.8f) / 1.5f), PI / 2 + (i - 1) * 0.5f, 1 - smooth((t - dur + 4) / 4), i);
    }

    // ------------------------------------------------------------------ Chimera Claw Rend: the paw comes over the caster's shoulder, three times
    private static void rend(MagicMesh m, float t, float dur, float len) {
        for (int k = 0; k < 3; k++) {
            float e = t - 4 * k; if (e < -1.6f || e > 8) continue; float side = k == 1 ? -1 : 1, a = k == 2 ? 0 : 0.80f * side, u = cos(a), v = sin(a), go = clamp(e / 1.9f), r = 1.45f, x = len - 1.05f;
            // the plane of the swipe: forward (+x) and across (u up, v to the side); the claws run over the foe from above
            float left = 1 - smooth((e - 3) / 4); rake(m, len - 0.45f, 0.05f, 0, -a, r, k == 2 ? 1.15f : 1.0f, k == 2 ? 0.80f : 0.66f, 0.42f, e, left);
            float show = span(e, -1.4f, -0.4f, 0.7f, 2.0f); if (show > 0.05f) { float g = mix(-0.25f, 2.35f, ease(clamp((e + 0.5f) / 2.4f))), c = cos(g), d = sin(g), R = 0.10f, X = x - 1.05f + d * R, Y = u * c * 1.15f, Z = v * c * 1.15f; float Fx = 0.35f + 0.65f * d, Fy = c * 0.8f - 0.35f, l = 1 / (float) Math.sqrt(Fx * Fx + Fy * Fy); Fx *= l; Fy *= l;
                float s = 0.075f; m.facing(X, Y, Z, SEE); aim(m, PAW, X, Y + 0.25f, Z, Fx, Fy * u, Fy * v, -Fy, Fx * u, Fx * v, s, show); for (int i = 0; i < 3; i++) { float q = i * 2.1f, c2 = cos(q), s2 = sin(q); lock(m, X - Fx * 0.55f, Y + 0.25f - Fy * u * 0.2f + 0.24f * c2, Z + 0.24f * s2, -Fx, -Fy * u + 0.45f * c2, -Fy * v + 0.45f * s2, 0.75f, 0.16f, 0.10f, i + k, show); } }
            for (int i = 0; i < 2; i++) scar(m, len - 0.3f + 0.4f * i, side * (0.35f + 0.3f * i), 0.62f * ease((e - 1) / 1.2f), PI / 2 + 0.4f * side, 1 - smooth((t - dur + 5) / 5), k * 2 + i); drops(m, len, 0, 0, e - 1, 7, 6, 0.9f, 0.5f, 0.055f, k * 9);
        }
    }
    /** A figure that looks along F with its top along Y (both unit and square to each other). */
    private static void aim(MagicMesh m, PaintFigure f, float x, float y, float z, float Fx, float Fy, float Fz, float Yx, float Yy, float Yz, float size, float left) {
        if (left < 0.05f) { PaintFigure.rest(); return; } float Xx = Yy * Fz - Yz * Fy, Xy = Yz * Fx - Yx * Fz, Xz = Yx * Fy - Yy * Fx; int from = m.quads(); f.draw(m, 0, 0, 0, size, 0, 0, -999, 999, 1, alpha(WHITE, left)); PaintFigure.rest();
        for (int p = from * 12; p < m.quads() * 12; p += 3) { float a = m.pos[p], b = m.pos[p + 1], c = m.pos[p + 2]; m.pos[p] = x + Xx * a + Yx * b + Fx * c; m.pos[p + 1] = y + Xy * a + Yy * b + Fy * c; m.pos[p + 2] = z + Xz * a + Yz * b + Fz * c; } lit(m, from);
    }
    private static void torn(MagicMesh m, float t, float dur, float p) {
        float left = 1 - smooth((t - 6) / 8); for (int s = -1; s < 2; s += 2) rake(m, -0.45f, 0.1f, 0, 0.8f * s, 1.35f, 1.05f, 0.62f, 0.36f, t - (s > 0 ? 0.8f : 0), left); drops(m, 0, 0.1f, 0, t, dur, 14, 1.3f, 0.9f, 0.075f, 11); clods(m, 0, 0, t, dur, 7, 0.3f, 1.3f, 0.9f, 0.12f, 12); rags(m, 0, 0.1f, 0, t - 1, 12, 9, 1.3f, 0.8f, 0.34f, 13); shadow(m, 0, 0, 1.2f * ease(t / 3), 1 - smooth((t - dur + 5) / 5), 2);
    }
    private static void clawed(MagicMesh m, float t, float dur, float p) { rake(m, -0.45f, 0.05f, 0, 0.7f, 1.1f, 1.0f, 0.50f, 0.34f, t, 1 - smooth((t - 4) / 5)); drops(m, 0, 0.1f, 0, t, dur, 7, 0.8f, 0.6f, 0.06f, 14); }

    // ------------------------------------------------------------------ Demon Porcupine's Stingers: the back bristles, the quills fly
    /** Seven quills in a fan, as the server sends them. */
    private static void stingers(MagicMesh m, float t, float dur, float len) {
        float left = 1 - smooth((t - dur + 2) / 2); for (int k = 0; k < 7; k++) { float off = (k - 3) * 0.09f, l = 1 / (float) Math.sqrt(1 + off * off), d = (own(m, 0, 0) ? 2.9f : 1.0f) + 1.5f * t, x = d * l, z = d * off * l, y = -0.10f - 0.10f * (k % 2); if (d > len) continue; float b = ease(t / 1.2f);
            quill(m, x - 1.15f * l, y, z - 1.15f * off * l, 1, 0.02f * (k % 3 - 1), off, 1.7f * b, 0.115f * (0.4f + 0.6f * clamp(t / 3)), left); lock(m, x - 1.0f, y, z - off, -1, 0.10f * (k % 3 - 1), -off, (0.3f + Math.min(0.4f, 0.15f * t)) * b, 0.07f, 0, k, left); m.light(x + 0.15f, y, z, 0.20f, VIOLET, 0.5f * left); }
    }
    /** What stands behind the caster while they fly: the porcupine itself, all quills up. */
    private static void bristle(MagicMesh m, float t, float dur, float p) {
        float up = ease(t / 2.6f), left = 1 - smooth((t - dur + 6) / 6), x = -3.5f, jolt = t < 3 ? 0 : 0.25f * (float) Math.exp(-(t - 3) * 0.5f); G = -1.1f; shadow(m, x, 0, 1.7f * up, left, 0); boolean own = own(m, -1, 0); if (own) return; int was = m.quads(); PaintFigure.bend(1, -0.15f, 0, 0); PaintFigure.bend(2, 0.30f * up - jolt, 0, 0); rise(m, PIG, x - jolt, G - 2.0f * (1 - up), 0, 0.105f, PI / 2, left);
        for (int i = 0; i < 22; i++) { float a = (i + 0.5f) / 22 * PI, q = 0.75f + 0.5f * rnd(i, 5), c = cos(a), s = sin(a), e = ease((t - 0.8f - 1.6f * rnd(i, 6)) / 1.6f), gone = i % 3 == 0 ? smooth((t - 2.5f) / 0.5f) : 0; quill(m, x - 0.35f - 0.3f * rnd(i, 7), G + 0.85f * up + 0.35f * s, 0.55f * c, -0.55f + 0.5f * rnd(i, 8), 0.25f + s, c * 1.1f, 1.9f * q * e, 0.055f, left * (1 - gone)); }
        for (int i = 0; i < 10; i++) { float a = i * 0.63f; lock(m, x + 0.5f * cos(a), G, 0.8f * sin(a), 0.6f * cos(a), 0.9f, 0.6f * sin(a), 0.9f * up, 0.24f, 0.1f * sin(t * 0.6f + i), i, left); }
        for (int p3 = was * 12; p3 < m.quads() * 12; p3 += 3) m.pos[p3 + 2] -= 1.5f;
    }
    private static void pricked(MagicMesh m, float t, float dur, float p) {
        float left = 1 - smooth((t - dur + 2.5f) / 2.5f), shake = 0.06f * (float) Math.exp(-t * 0.5f) * sin(t * 5); for (int i = 0; i < 3; i++) { float y = 0.28f - 0.30f * i, z = (i % 2 - 0.4f) * 0.34f; quill(m, -1.05f, y + 0.20f * (i - 1) * 0.4f, z * 1.5f, 1, -0.08f * (i - 1) + shake, -z * 0.5f, 1.25f, 0.085f, left); } m.light(-0.2f, 0, 0, 0.45f, VIOLET, 0.8f * (1 - smooth(t / 3))); drops(m, -0.2f, 0, 0, t, dur, 7, 0.6f, 0.5f, 0.05f, 21); rags(m, -0.4f, 0, 0, t, dur, 5, 0.7f, 0.5f, 0.24f, 22);
    }

    // ------------------------------------------------------------------ Chimera's Roar: two circles behind, the horned lion round the arm, the blast out of its mouth
    private static void roar(MagicMesh m, float t, float dur, float len) {
        float up = ease(t / 2.2f), left = 1 - smooth((t - dur + 7) / 7), gape = ease((t - 1.6f) / 1.2f) * (1 - smooth((t - 16) / 5)), blow = t - 2.2f, x0 = own(m, 0, 0) ? 2.3f : 1.35f, y0 = own(m, 0, 0) ? -0.78f : -0.36f, z0 = own(m, 0, 0) ? 1.25f : 0.62f, kick = blow < 0 ? 0 : 0.16f * (float) Math.exp(-blow * 0.25f);
        circle(m, -1.0f, 0.45f, -1.25f, 1, 0, 0, 0.95f * up, t * 0.05f, left); circle(m, -1.0f, 0.45f, 1.25f, 1, 0, 0, 0.95f * up, -t * 0.05f, left);
        PaintFigure.bend(0, -0.22f * gape, 0, 0); PaintFigure.bend(1, 0.85f * gape, 0, 0); beast(m, LION, x0 - kick, y0, z0, (own(m, 0, 0) ? 0.040f : 0.052f) * up, PI / 2, 0, left);
        for (int k = 0; k <= 5; k++) { float f = k / 5f; to(mix(-0.35f, x0 - 0.2f - kick, f), mix(-0.55f, y0, f), mix(0.42f, z0, f), 0.16f + 0.42f * f * f, up * left * (0.35f + 0.65f * f)); } fur(m, 8, t, 0.08f, 2, 0.6f, 4, 0.10f, 0.16f);
        for (int i = 0; i < 16; i++) { float a = i * TAU / 16, c = cos(a), s = sin(a); lock(m, x0 - 0.65f - kick, y0 + 0.62f * c * up, z0 + 0.62f * s * up, -1 - 1.2f * gape, c * 0.9f, s * 0.9f, (0.95f + 0.4f * rnd(i, 3)) * up, 0.22f, 0.10f * sin(t * 1.4f + i), i, left); }
        if (blow > 0) {
            float head = len * ease(blow / 5), foot = len * 0.9f * smooth((blow - 9) / 9), end = 1 - smooth((blow - 8) / 10), gx = x0 + 0.45f; int s = m.some(14, 9);
            for (int j = 0; j <= 7; j++) { float f = j / 7f, X = mix(gx + foot, gx + Math.max(0.3f, head - gx), f), d = (X - gx) / len, r = 0.16f + 3.0f * d * (0.75f + 0.25f * ease(blow / 6)); for (int k = 0; k <= s; k++) { float a = TAU * (k % s) / s, w = r * (1 + 0.13f * sin(a * 3 + X * 1.2f - t * 0.9f) + 0.09f * sin(a * 5 - X * 1.7f + t * 1.3f)); knot(X, Math.max(G + 0.03f, mix(y0, 0, clamp(d * 1.5f)) + cos(a) * w), mix(z0, 0, clamp(d * 1.5f)) + sin(a) * w, 4f * k / s, X * 0.42f - t * 0.55f, end * (1.0f - 0.35f * f * f)); } } coat(m, s + 1, 0.34f);
            for (int w = 0; w < 4; w++) { float e = blow - 1.8f * w, d = e / 6; if (d <= 0 || d >= 1.1f) continue; float X = gx + (len - gx) * d, r = 0.35f + 3.1f * d, y = mix(y0, 0, clamp(d * 1.5f)), z = mix(z0, 0, clamp(d * 1.5f)); int c = m.some(13, 8); for (int i = 0; i < c; i++) { float a = TAU * (i + 0.5f * rnd(i, w)) / c; lock(m, X, Math.max(G + 0.1f, y + cos(a) * r), z + sin(a) * r, 0.9f, cos(a), sin(a), 0.55f + 1.0f * d, 0.13f + 0.20f * d, 0, i + w, 1 - smooth((d - 0.7f) / 0.4f)); } }
            m.light(gx, y0, z0, 0.9f, VIOLET, 0.8f * end); for (int i = 0; i < 9; i++) { float X = 2 + (len - 2) * i / 9f, z = (i % 2 == 0 ? 1 : -1) * (0.35f + 0.17f * i); scar(m, X, z, 0.75f * ease((blow - X / len * 5) / 1.5f), PI / 2 - 0.25f * z, 1 - smooth((t - dur + 4) / 4), i); } clods(m, len * 0.45f, 0, blow - 2, 16, 12, 0.4f, 3.2f, 1.6f, 0.17f, 5);
            for (int i = 0; i < 8; i++) { float q = frac(blow * 0.09f + i / 8f), X = gx + (len - gx) * q; if (X < head) dust(m, X, G + 0.45f, (i % 2 == 0 ? 1 : -1) * 2.2f * q, 0.40f + 0.5f * q, i, 0.75f * end * (1 - 0.4f * q)); }
        }
    }
    private static void roared(MagicMesh m, float t, float dur, float p) { float e = t - 6; G = -1.5f; ringDust(m, 0, 0, 2.2f, e, 14, 9, 31); rags(m, -0.5f, -0.2f, 0, e, 13, 14, 2.4f, 1.2f, 0.42f, 32); }

    // ------------------------------------------------------------------ Chimera Fang Lunge: the whole chimera leaps with him
    private static void lunge(MagicMesh m, float t, float dur, float len) {
        float q = clamp(t / 4.6f), x = 0.2f + (len - 0.4f) * q, hop = 1.15f * 4 * q * (1 - q), y = 0.35f + hop, slope = 0.9f * (1 - 2 * q) * 1.15f * 4 / Math.max(4, len), left = 1 - smooth((t - 6) / 6); left *= clear(m, x, y, 0, 1.3f) * (own(m, 0, 0) ? smooth((x - 2.2f) / 1.2f) : 1);
        PaintFigure.bend(1, 0.75f * (1 - smooth((q - 0.8f) / 0.2f)), 0, 0); beast(m, LION, x, y, 0, 0.056f, PI / 2, -slope * 0.8f, left);
        for (int s = -1; s < 2; s += 2) { PaintFigure.bend(1, 0.25f * smooth(q * 1.4f) - 0.3f, 0, 0); beast(m, PAW, x + 0.1f + 0.3f * q, y - 0.62f + 0.12f * s, 0.62f * s, 0.042f, PI / 2 - 0.10f * s, -0.45f + 0.9f * q, left); }
        for (int k = 0; k <= 9; k++) { float f = k / 9f, X = Math.max(-0.2f, x - 0.25f - 3.2f * f * Math.min(1, t / 2)), g = clamp((X - 0.2f) / (len - 0.4f)); to(X, 0.25f + 1.15f * 4 * g * (1 - g) + 0.10f * sin(f * 6 - t), 0.12f * sin(f * 5 - t * 1.2f) * f, 0.55f * (1 - 0.72f * f), left * (1 - 0.55f * f * f)); } fur(m, 9, t, -0.08f, 2, 0.40f, 7, 0.10f, 0.14f);
        for (int i = 0; i < 12; i++) { float a = i * 2.4f, f = (i % 4) / 4f, X = Math.max(-0.2f, x - 0.8f - 1.6f * f), c = cos(a), s = sin(a), r = 0.55f * (1 - 0.4f * f); lock(m, X, y + c * r - 0.1f * f, s * r, -1, 0.55f * c, 0.55f * s, 1.05f - 0.3f * f, 0.24f, 0.1f * sin(t + i), i, left); }
        shadow(m, 0.2f, 0, 1.1f * ease(t / 2), 1 - smooth((t - dur + 6) / 6), 0); for (int i = 0; i < 4; i++) scar(m, 0.1f + 0.35f * (i % 2), (i < 2 ? 0.45f : -0.45f), 0.55f * ease(t / 1.5f), PI / 2 + 0.2f * (i - 1.5f), 1 - smooth((t - dur + 6) / 6), i); clods(m, 0, 0, t, dur, 8, 0.2f, 1.2f, 0.9f, 0.12f, 41); ringDust(m, 0, 0, 1.1f, t, 10, 6, 42);
    }
    private static void lunged(MagicMesh m, float t, float dur, float p) {
        float e = t - 2.6f; shadow(m, 0, 0, 1.4f * ease(e / 3), 1 - smooth((t - dur + 5) / 5), 3); bite(m, 0, 0.1f, 0, 0.066f, e, dur - 9); float left = 1 - smooth((e - 4) / 6); rake(m, -0.5f, 0.1f, 0.3f, 0.6f, 1.3f, 1.0f, 0.55f, 0.34f, e - 0.5f, left); rake(m, -0.5f, 0.1f, -0.3f, -0.6f, 1.3f, 1.0f, 0.55f, 0.34f, e - 0.9f, left);
        drops(m, 0, 0, 0, e - 1.6f, 13, 13, 1.2f, 0.9f, 0.07f, 43); clods(m, 0, 0, e - 1, dur - 4, 8, 0.4f, 1.5f, 1, 0.13f, 44); rags(m, -0.5f, 0.2f, 0, t - dur + 8, 8, 9, 1.3f, 0.8f, 0.36f, 45);
    }

    // ------------------------------------------------------------------ Terror Howl: something behind him lifts its head
    private static void howl(MagicMesh m, float t, float dur, float r) {
        float up = ease(t / 4), left = 1 - smooth((t - dur + 9) / 9), lift = smooth((t - 2.5f) / 2.5f) * (1 - 0.8f * smooth((t - 25) / 6)), x = own(m, 0, 0) ? -5.2f : -2.7f, tremble = lift * 0.02f * sin(t * 4); shadow(m, x + 0.4f, 0, 2.6f * up, left, 1); shadow(m, 0.8f, 0, 1.8f * up, left, 2);
        PaintFigure.bend(1, 0.30f - 1.30f * lift + tremble, 0, 0); PaintFigure.bend(2, 0.15f + 0.55f * lift, 0, 0); PaintFigure.bend(0, -0.10f * lift, 0, 0); PaintFigure.bend(3, -0.12f, 0, 0); PaintFigure.bend(4, 0.10f, 0, 0); PaintFigure.bend(11, -0.5f, 0.15f * sin(t * 0.4f), 0); rise(m, HOUND, x, G - 3.6f * (1 - up), 0, 0.125f, PI / 2, left);
        if (lift < 0.35f) for (int s = -1; s < 2; s += 2) eye(m, x + 2.45f, G + 3.0f * up, 0.33f * s, 0.25f, up * left);
        for (int i = 0; i < 18; i++) { float a = i * 2.4f, q = (i % 6) / 6f, c = cos(a), s = Math.abs(sin(a)), X = x + 1.0f - 2.4f * q; lock(m, X, G - 3.6f * (1 - up) + 1.9f + 0.5f * s, 0.45f * c, -0.7f, 0.5f + 0.6f * s, 0.7f * c, (1.25f - 0.3f * q), 0.30f, 0.12f * sin(t * 0.8f + i) - 0.3f, i, up * left); }
        for (int w = 0; w < 3; w++) { float e = t - 5 - 4.5f * w, q = e / 13; if (q <= 0 || q >= 1) continue; float R = 0.8f + (r - 0.8f) * ease(q * 1.1f), fade = 1 - smooth((q - 0.35f) / 0.65f); wall(m, 0, 0, R, 1.5f * (1 - 0.55f * q) + 0.2f, t, 0.10f, 0.95f * fade, 0.9f, 26, w * 3, 0.14f); }
        for (int i = 0; i < 16; i++) { float a = TAU * (i + 0.6f * rnd(i, 2)) / 16, d = r * (0.30f + 0.6f * rnd(i, 3)), e = t - 5 - 9 * d / r; if (e > 0) scar(m, cos(a) * d, sin(a) * d, 0.8f * ease(e / 2), PI / 2 - a + PI / 2 + PI / 2, 1 - smooth((t - dur + 7) / 7), i); } ringDust(m, 0, 0, r * 0.8f, t - 5, 16, 14, 51); clods(m, 0, 0, t - 5, dur - 8, 14, 1, r * 0.6f, 1.2f, 0.15f, 52);
    }

    // ------------------------------------------------------------------ Horned Spirit Beast Rush
    private static void rush(MagicMesh m, float t, float dur, float len) {
        float x = -0.8f + (len + 1.2f) * ease(t / 6.5f) + 0.16f * t, left = 1 - smooth((t - 9) / 6), a = t * 1.15f, hop = 0.12f * Math.abs(sin(a)); left *= clear(m, x + 0.4f, 1.4f, 0, 1.6f) * (own(m, 0, 0) ? smooth((x - 2.2f) / 1.5f) : 1);
        gallop(3, -1, a, 0.8f); PaintFigure.bend(0, 0.08f * sin(a), 0, 0); PaintFigure.bend(1, 0.62f, 0, 0); PaintFigure.bend(2, 0.3f, 0, 0); beast(m, ELK, x, G + hop, 0, 0.066f, PI / 2, 0.06f, left);
        for (int i = 0; i < 26; i++) { float q = (i % 9) / 9f, s = (i % 3 - 1), X = x + 0.7f - 1.9f * q; lock(m, X, G + hop + 1.75f - 0.35f * Math.abs(s), 0.36f * s, -1, 0.45f - 0.2f * Math.abs(s), 0.35f * s, 1.15f + 0.4f * rnd(i, 4), 0.26f, 0.15f * sin(t * 1.3f + i), i, left); }
        for (int k = 0; k <= 7; k++) { float f = k / 7f; to(Math.max(-0.4f, x - 0.9f - 3.6f * f), G + 1.15f - 0.35f * f, 0.15f * sin(f * 5 - t) * f, 0.50f * (1 - 0.75f * f), left * (0.9f - 0.6f * f)); } fur(m, 8, t, -0.09f, 2, 0.35f, 9, 0.12f, 0.15f);
        for (int i = 0; i < 12; i++) { float X = 0.4f + (len + 1) * i / 12f, e = t - 6.5f * (1 - (float) Math.cbrt(Math.max(0, 1 - X / (len + 1.2f)))); if (e < 0) continue; scar(m, X, (i % 2 == 0 ? 0.42f : -0.42f), 0.60f * ease(e / 1.2f), PI / 2 + 0.25f * (i % 3 - 1), 1 - smooth((t - dur + 5) / 5), i); if (i % 2 == 0 && e < 9) dust(m, X, G + 0.3f + 0.05f * e, (i % 4 - 1) * 0.5f, 0.35f + 0.06f * e, i, 0.85f * (1 - e / 9)); if (i % 3 == 0) clods(m, X, 0, e, 12, 4, 0.2f, 0.9f, 0.9f, 0.12f, 60 + i); }
    }
    private static void trampled(MagicMesh m, float t, float dur, float p) { float e = t - 5; ringDust(m, 0, 0, 1.6f, e, 13, 9, 61); clods(m, 0, 0, e, 16, 9, 0.4f, 1.6f, 1.2f, 0.14f, 62); shadow(m, 0, 0, 1.7f * ease(e / 3), 1 - smooth((t - dur + 5) / 5), 1); for (int i = 0; i < 10; i++) { float a = i * 0.63f; lock(m, 0.75f * cos(a), G, 0.75f * sin(a), cos(a), 0.55f, sin(a), 1.0f * ease(e / 2), 0.24f, 0.15f, i, 1 - smooth((e - 5) / 7)); } }

    // ------------------------------------------------------------------ Chimera Hunting Ground: a border of claw marks, and what walks along it
    private static void hunting(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 10) / 10), open = ease(t / 6); for (int i = 0; i < 18; i++) { float a = TAU * (i + 0.35f * rnd(i, 3)) / 18, e = t - 0.35f * i; if (e > 0) scar(m, cos(a) * r * (0.95f + 0.07f * rnd(i, 4)), sin(a) * r * (0.95f + 0.07f * rnd(i, 4)), 1.15f * ease(e / 1.6f), -a + 0.35f * (rnd(i, 5) - 0.5f), left, i); }
        for (int i = 0; i < 4; i++) { float a = i * 2.4f, d = r * (0.15f + 0.13f * i); shadow(m, cos(a) * d, sin(a) * d, (2.2f + 0.7f * (i % 3)) * open, 0.8f * left, i); }
        for (int i = 0; i < 5; i++) { float a = TAU * (i + 0.5f * rnd(i, 7)) / 5 + 0.4f, c = cos(a), s = sin(a), e = ease((t - 3 - i) / 3) * (1 - smooth((t - dur + 9 - i) / 6)), h = 1.5f + 0.9f * rnd(i, 8), X = c * r * 1.02f, Z = s * r * 1.02f; if (e < 0.05f) continue; tooth(m, X, G - 0.2f, Z, c * 0.25f, 1, s * 0.25f, h * 0.62f * e, 0.24f); tooth(m, X + c * 0.1f, G - 0.2f + h * 0.40f * e, Z + s * 0.1f, -c * 0.45f, 1, -s * 0.45f, h * 0.80f * e, 0.17f); }
        for (int i = 0, k = m.some(34, 20); i < k; i++) { float a = TAU * (i + 0.7f * rnd(i, 9)) / k, d = r * (0.90f + 0.14f * rnd(i, 10)), h = (0.55f + 0.7f * rnd(i, 11)) * ease((t - 1 - 5 * rnd(i, 12)) / 3) * left; lock(m, cos(a) * d, G, sin(a) * d, 0.35f * sin(a), 1, -0.35f * cos(a), h, 0.10f + 0.16f * h, 0.12f * sin(t * 0.25f + i), i, 1); }
        // one walks the border, low, its eyes on the middle; the other crosses again and again
        float in = ease((t - 4) / 6), out = 1 - smooth((t - dur + 10) / 7), a = 2.2f + t * 0.055f, X = cos(a) * r * 0.78f, Z = sin(a) * r * 0.78f, w = t * 0.42f; gallop(3, 7, w, 0.42f); PaintFigure.bend(1, 0.55f, 0.75f, 0); PaintFigure.bend(2, 0.15f + 0.12f * sin(t * 0.3f), 0, 0); PaintFigure.bend(11, 0.2f, 0.3f * sin(t * 0.2f), 0); rise(m, HOUND, X, G - 2.2f * (1 - in), Z, 0.075f, -a - PI / 2 + PI / 2 + PI, out); 
        eye(m, X - sin(a) * -0.0f, G + 1.45f * in, Z, 0.01f, 0);
        for (int k = 0; k < 3; k++) { float e = t - 14 - 40 * k, q = e / 13; if (q <= 0 || q >= 1) continue; float b = 0.9f + k * 2.2f, c = cos(b), s = sin(b), d = r * (1.0f - 2.0f * q), side = 1.1f - 0.7f * k, y = 1.3f * 4 * q * (1 - q) * (q > 0.2f && q < 0.8f ? 1 : 1), px = c * d - s * side, pz = s * d + c * side; run(t, k, 0.95f); beast(m, HOUND, px, G + 0.6f * y, pz, 0.080f, -b - PI / 2, 0.35f * (q - 0.5f), span(q, 0, 0.14f, 0.84f, 1)); for (int i = 0; i < 7; i++) lock(m, px + c * (0.2f + 0.25f * i), G + 0.6f * y + 1.5f - 0.05f * i, pz + s * (0.2f + 0.25f * i), c, 0.6f, s, 0.9f, 0.20f, 0, i, span(q, 0, 0.14f, 0.84f, 1)); }
    }

    // ------------------------------------------------------------------ Demon Beast Mantle: the beast leaps into him and stays as fur
    private static void mantle(MagicMesh m, float t, float dur, float p) {
        float come = clamp(t / 6), left = 1 - smooth((t - dur + 12) / 12), on = ease((t - 4) / 5); boolean own = own(m, 0, 0); shadow(m, 0, 0, 1.4f * on, left, 0);
        if (t < 8 && !own) { run(t * 0.6f, 0, 0.7f); PaintFigure.bend(2, 0.6f, 0, 0); beast(m, HOUND, -3.6f + 3.4f * ease(come), G + 1.1f * sin(PI * come) - 0.1f, 0, 0.080f, PI / 2, -0.35f + 0.5f * come, span(t, 0, 1.2f, 4.5f, 7)); }
        for (int ring = 0; ring < 4; ring++) { int k = 11 - ring % 2; for (int i = 0; i < k; i++) { float a = TAU * (i + 0.5f * (ring % 2)) / k + 0.1f * sin(i * 3f), c = cos(a), s = sin(a), y = 0.52f - 0.36f * ring; if (own && y > 0.1f) continue; float e = ease((t - 4 - ring * 0.8f - 1.5f * rnd(i, ring)) / 3), w = t * 0.35f + i * 1.3f + ring; lock(m, c * (0.24f + 0.04f * ring), y, s * (0.24f + 0.04f * ring), c, ring == 0 ? 0.55f : 0.10f, s, (0.60f + 0.30f * rnd(i, 3) + 0.05f * sin(w)) * e, 0.17f, -0.42f + 0.06f * sin(w) + (ring == 0 ? 0.1f : 0), i + ring, left); } }
        // ears and a tail of the beast
        if (!own) { for (int s = -1; s < 2; s += 2) for (int k = 0; k < 2; k++) lock(m, 0.02f * k, 0.70f, s * (0.17f + 0.04f * k), -0.15f, 1, s * (0.45f + 0.2f * k), 0.62f * ease((t - 7) / 3), 0.11f - 0.03f * k, 0.12f, 1 + k, left);
            float wag = sin(t * 0.3f); for (int k = 0; k <= 7; k++) { float f = k / 7f; to(-0.25f - 1.25f * f * on, -0.35f - 0.35f * sin(PI * f) + 0.75f * f * f, 0.45f * f * f * wag, 0.15f - 0.09f * f, left * on); } fur(m, 6, t, -0.07f, 1, 0.9f, 11, 0.10f, 0.14f); for (int i = 0; i < 4; i++) lock(m, -1.48f * on, 0.38f, 0.45f * wag, -0.5f, 0.7f, 0.4f * (i - 1.5f), 0.42f * on, 0.10f, -0.05f, i, left); }
        motes(m, 0, -0.8f, 0, 0.7f, own ? 0.8f : 2.4f, t, 12, 0.035f, 71, on * left); if (!own) for (int s = -1; s < 2; s += 2) eye(m, 0.30f, 0.62f, 0.11f * s, 0.10f, on * left); rags(m, 0, 0, 0, t - dur + 12, 12, 10, 1.2f, 1.2f, 0.32f, 72); ringDust(m, 0, 0, 1.1f, t - 5, 12, 7, 73);
    }

    // ------------------------------------------------------------------ Underworld Hide: scale upon scale from the ground to the neck, then into the skin
    private static void hide(MagicMesh m, float t, float dur, float p) {
        boolean own = own(m, 0, 0); float in = smooth((t - 20) / 9), left = 1 - smooth((t - 27) / 5); shadow(m, 0, 0, 1.2f * ease(t / 4), 1 - smooth((t - dur + 8) / 8), 2);
        if (left > 0.02f) for (int row = 0; row < 8; row++) { float y = -0.62f + 0.185f * row; if (own && row > 4) continue; int k = row < 3 ? 6 : row == 7 ? 7 : 9; for (int i = 0; i < k; i++) { if (row == 7 && i % 2 == 1) continue;
            float born = clamp((t - 0.6f - row * 0.95f - 0.12f * ((i * 7) % k)) / 2.6f); if (born <= 0) continue; float e = ease(born), a = TAU * (i + 0.5f * (row % 2)) / k + (1 - e) * 1.6f, c = cos(a), s = sin(a), r = mix(1.7f, (row < 3 ? 0.27f : row < 4 ? 0.34f : row < 7 ? 0.40f + 0.05f * (row - 4) : 0.46f) - 0.14f * in, e), Y = mix(G + 0.1f, y, e) + 0.35f * sin(PI * e), h = 0.34f + 0.05f * ((i + row) % 3), w = row < 3 ? 0.11f : 0.15f, glint = 1 + 0.8f * (float) Math.exp(-Math.pow((t - 12 - row * 0.8f) / 0.9f, 2)); int was = m.quads();
            for (int v = 0; v < 2; v++) { for (int j = 0; j < 4; j++) { float g = (v + (j > 1 ? 0 : 1)) / 2f, q = j == 1 || j == 2 ? 1 : -1, R = r + 0.17f * g * g + 0.02f, W = w; Q[j * 5] = c * R - s * q * W; Q[j * 5 + 1] = Y + h * (0.5f - g); Q[j * 5 + 2] = s * R + c * q * W; Q[j * 5 + 3] = (160 + (q > 0 ? 23.9f : 0.1f)) / 512; Q[j * 5 + 4] = (300 + 31.9f * g + 0.05f) / 512; C[j] = alpha(shade(WHITE, 1), left); } m.face(KIT, false, Q, C); }
            lit(m, was); if (glint > 1.05f) for (int j = was * 4; j < m.quads() * 4; j++) m.col[j] = shade(m.col[j], glint); } }
        for (int i = 0; i < 9; i++) { float a = i * 2.4f + 0.3f, y = -0.45f + 0.13f * i, e = ease((t - 9 - 0.3f * i) / 1.8f) * (1 - smooth((t - 19) / 4)); if (own && y > 0.1f || e < 0.05f) continue; spike(m, cos(a) * 0.50f, y, sin(a) * 0.50f, cos(a), 0.35f, sin(a), 0.42f * e, 0.055f, 200, 300, 8, 24, left); }
        if (t > 20) for (int i = 0; i < 6; i++) { float q = frac((t - 20) * 0.07f + i / 6f), a = i * 2.4f + (int) ((t - 20) * 0.07f + i / 6f), y = -0.6f + 0.22f * i; if (own && y > 0.1f) continue; m.sprite(SOFT, true, cos(a) * 0.34f, y, sin(a) * 0.34f, 0.20f * sin(PI * q), 0, alpha(0xFF8A9AE8, 0.9f * (1 - smooth((t - dur + 6) / 6)))); }
        ringDust(m, 0, 0, 1.2f, t - 8, 11, 7, 74);
    }

    // ------------------------------------------------------------------ Hydra's Many Heads: three necks out of one shadow
    private static void headAt(MagicMesh m, float rx, float rz, float x, float y, float z, float dx, float dy, float dz, float gape, float size, float t, int salt, float left) {
        float l = 1 / Math.max(1e-4f, (float) Math.sqrt(dx * dx + dy * dy + dz * dz)); dx *= l; dy *= l; dz *= l; float hl = 1 / Math.max(1e-3f, (float) Math.sqrt(dx * dx + dz * dz)), Yx = -dx * dy * hl, Yy = 1 / hl, Yz = -dz * dy * hl;
        for (int k = 0; k <= 9; k++) { float f = k / 9f, g = 1 - f, a = g * g, b = 2 * g * f * 0.0f + g * f * 2, c = f * f, cx = rx * 1.25f + 0.1f * sin(t * 0.3f + salt), cz = rz * 1.25f, cy = y + 0.9f; to(rx * a + cx * b * 0.5f + (x - dx * 0.55f) * (c + b * 0.5f), (G - 0.2f) * a + cy * b + (y - dy * 0.55f) * c, rz * a + cz * b * 0.5f + (z - dz * 0.55f) * (c + b * 0.5f), size * (5.2f - 2.0f * f), left); } fur(m, 7, 0, 0, 2, 0.8f, salt, -1, 0.05f);
        PaintFigure.bend(1, 0.12f + 0.75f * gape, 0, 0); PaintFigure.bend(0, -0.25f * gape, 0, 0); aim(m, HYDRA, x - Yx * 27 * size - dx * 4 * size, y - Yy * 27 * size - dy * 4 * size, z - Yz * 27 * size - dz * 4 * size, dx, dy, dz, Yx, Yy, Yz, size, left);
    }
    private static void heads(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 5) / 5), in = smooth((t - dur + 11) / 11); boolean own = own(m, 0, 0); shadow(m, 0, 0, 2.4f * ease(t / 5), left, 0); shadow(m, 0.8f, 0.6f, 1.7f * ease(t / 7), left, 1);
        for (int h = 0; h < 3; h++) { float up = ease((t - 1.5f * h) / 6) * (1 - in); if (up < 0.06f) continue; float a = t * 0.05f + h * 2.0944f, c = cos(a), s = sin(a), beat = frac((t - 1) / 10f) * 10, jab = t > 8 ? span(beat, 0, 1.5f, 3, 7) : 0, d = (own ? 2.9f : 2.0f) + 0.5f * jab, y = G + (2.75f + 0.18f * sin(t * 0.22f + h * 2) - 0.5f * jab) * up; headAt(m, c * 0.85f * (own ? 2 : 1), s * 0.85f * (own ? 2 : 1), c * d, y, s * d, c, -0.35f + 0.25f * (1 - jab), s, Math.max(jab, 0.25f + 0.2f * sin(t * 0.4f + h)), own ? 0.036f : 0.056f, t, h, left); }
        for (int i = 0; i < 12; i++) { float a = i * 0.524f + 0.2f * sin(i * 3f); lock(m, cos(a) * 1.5f, G, sin(a) * 1.5f, cos(a), 1, sin(a), (0.5f + 0.4f * rnd(i, 3)) * ease(t / 5) * left, 0.18f, 0.1f * sin(t * 0.3f + i), i, 1); } for (int i = 0; i < 6; i++) { float a = i * 1.05f; scar(m, cos(a) * 1.9f, sin(a) * 1.9f, 0.8f * ease((t - 2) / 3), -a, left, i); } clods(m, 0, 0, t - 1, 26, 10, 0.8f, 1.5f, 1.2f, 0.14f, 81);
    }
    /** One head shoots out to a foe and back. */
    private static void neck(MagicMesh m, float t, float dur, float len) {
        float out = ease(t / 2.4f) * (1 - 0.75f * smooth((t - 4) / (dur - 4))), left = span(t, 0, 0.5f, dur - 2, dur), x = 0.6f + (len - 1.1f) * out; for (int k = 0; k <= 9; k++) { float f = k / 9f; to(x * f, 0.55f * sin(PI * f) * (1 - 0.5f * out) + 0.08f * sin(f * 7 - t), 0.16f * sin(f * 6 - t * 1.5f) * sin(PI * f), 0.24f - 0.07f * f, left); } fur(m, 7, 0, 0, 2, 0.8f, 5, -1, 0.05f); PaintFigure.bend(1, 0.9f * span(t, 0, 1, 2.2f, 3), 0, 0); aim(m, HYDRA, x - 0.15f, -27 * 0.050f, 0, 1, 0, 0, 0, 1, 0, 0.050f, left);
    }
    private static void hydraBite(MagicMesh m, float t, float dur, float p) { float left = 1 - smooth((t - 3) / 6); for (int s = -1; s < 2; s += 2) for (int i = 0; i < 4; i++) tooth(m, -0.35f + 0.22f * i, s * (0.62f - 0.42f * ease(t / 1.3f)), 0.30f * (i % 2 == 0 ? 1 : -1), 0.15f, -s, 0, 0.34f * left, 0.055f); drops(m, 0, 0, 0, t, dur, 9, 0.8f, 0.6f, 0.06f, 82); m.light(0, 0, 0, 0.5f, VIOLET, 0.7f * (1 - smooth(t / 4))); }
    private static void called(MagicMesh m, float t, float dur, float p) { ringDust(m, 0, 0, 1.8f, t, 14, 9, 83); motes(m, 0, -0.9f, 0, 1.4f, 1.6f, t, 10, 0.04f, 84, 1 - smooth((t - dur + 8) / 8)); }

    // ------------------------------------------------------------------ Hydra's Regrowth: two circles, and the flesh knits itself
    private static void regrowth(MagicMesh m, float t, float dur, float p) {
        float on = ease(t / 5), left = 1 - smooth((t - dur + 8) / 8), knit = smooth((t - 5) / 18), fade = 1 - smooth((t - 26) / 9); boolean own = own(m, 0, 0); circle(m, 0, G + 0.03f, 0, 0, 1, 0, 1.55f * on, t * 0.035f, left); if (!own) circle(m, -0.95f, 0.55f, 0, 1, 0, 0, 1.15f * on, -t * 0.035f, left);
        // strands of new flesh out of both circles, winding up the body, thinner and tighter until they are gone in it
        for (int s = 0; s < 6; s++) { float grow = clamp((t - 2 - 0.7f * s) / 11); if (grow < 0.05f || fade < 0.04f) continue; float a0 = s * TAU / 6; int k = 13; float PX0 = 0, PY0 = 0, PZ0 = 0; for (int i = 0; i <= k; i++) { float f = i / (float) k * grow, a = a0 + f * 7.5f + t * 0.03f, w = smooth(f * 2.6f), r = mix(1.15f, 0.36f - 0.10f * knit, w), y = G + 0.05f + 1.75f * f; if (own && y > 0.0f) y = 0; PX0 = cos(a) * r; PY0 = y; PZ0 = sin(a) * r; to(PX0, y, PZ0, (0.075f + 0.025f * sin(i * 1.7f)) * (1 - 0.5f * f), fade); } fur(m, 5, t, -0.14f, 1, 1.4f, s, 9, 0.10f); m.light(PX0, PY0, PZ0, 0.16f, 0xFFE8B8FF, fade); }
        for (int i = 0; i < 5; i++) { float g = clamp((t - 9 - i) / 8), a = i * 2.5f; if (g <= 0 || g >= 1) continue; float y = -0.5f + 0.24f * i; if (own && y > 0) continue; m.sprite(SOFT, true, cos(a) * 0.30f, y, sin(a) * 0.30f, 0.34f * sin(PI * g), 0, alpha(0xFFE8B8FF, 0.9f)); }
        m.halo(0, 0, 0, 0.6f, 1.5f, alpha(0xFFB07CFF, own ? 0 : 0.40f * span(t, 14, 24, 26, 40))); motes(m, 0, -0.9f, 0, 1.0f, own ? 0.7f : 2.3f, t, 18, 0.04f, 85, on * left); drops(m, 0, 0.1f, 0, t - 1, 12, 6, 0.6f, 0.2f, 0.05f, 86);
    }

    // ------------------------------------------------------------------ Chimera Tail Lash
    private static void tail(MagicMesh m, float t, float dur, float len) {
        float rear = ease(t / 2.6f), hit = ease((t - 2.8f) / 1.9f), back = smooth((t - 8) / 8), left = 1 - smooth((t - dur + 4) / 4), rx = -1.0f, ry = -1.35f, rz = 0.75f; float ex = mix(mix(-1.2f, -0.6f, rear), len, hit * (1 - back)), ey = mix(mix(-1.2f, 1.75f, rear), -0.35f, hit) + 0.9f * back, ez = mix(1.0f, 0, hit), cx = mix(-2.2f, len * 0.42f, hit * (1 - 0.6f * back)), cy = mix(1.2f, 1.9f * (1 - 0.55f * hit), rear) , cz = mix(1.2f, 1.05f, hit);
        for (int k = 0; k <= 15; k++) { float f = k / 15f, g = 1 - f, a = g * g, b = 2 * g * f, c = f * f, wave = 0.18f * sin(f * 8 - t * 1.2f) * sin(PI * f); to(rx * a + cx * b + ex * c, ry * a + cy * b + ey * c + wave * 0.6f, rz * a + cz * b + ez * c + wave, 0.30f - 0.15f * f, left); } float hx = PX[n - 1] - PX[n - 2], hy = PY[n - 1] - PY[n - 2], hz = PZ[n - 1] - PZ[n - 2], l = 1 / Math.max(1e-4f, (float) Math.sqrt(hx * hx + hy * hy + hz * hz)); hx *= l; hy *= l; hz *= l;
        for (int k = 1; k < 15; k += 1) lock(m, PX[k], PY[k] + PW[k] * 0.7f, PZ[k], PX[k - 1] - PX[k], PY[k - 1] - PY[k] + 0.35f, PZ[k - 1] - PZ[k], 0.50f, 0.13f, 0, k, left * clear(m, PX[k], PY[k], PZ[k], 0.8f)); fur(m, 8, 0, 0, 2, 0.8f, 1, -1, 0.04f);
        if (hit < 0.5f) { float w = smooth(rear); hx = mix(hx, 0.95f, w); hy = mix(hy, -0.3f, w); hz = mix(hz, 0, w); l = 1 / (float) Math.sqrt(hx * hx + hy * hy + hz * hz); hx *= l; hy *= l; hz *= l; } float hl = 1 / Math.max(1e-3f, (float) Math.sqrt(hx * hx + hz * hz)); PaintFigure.bend(1, 0.15f + 0.75f * span(t, 1, 2.5f, 4.4f, 5.2f), 0, 0); PaintFigure.bend(0, -0.2f * span(t, 1, 2.5f, 4.4f, 5.2f), 0, 0); aim(m, VIPER, ex, ey, ez, hx, hy, hz, -hx * hy * hl, 1 / hl, -hz * hy * hl, 0.072f, left * clear(m, ex, ey, ez, 0.8f));
        float e = t - 4.6f; for (int i = 0; i < 6; i++) scar(m, 1.6f + (len - 1.4f) * i / 6f, 0.25f * (i % 2 * 2 - 1), 0.62f * ease((e + 0.8f - i * 0.12f) / 1.2f), PI / 2 + 0.2f * (i % 3 - 1), 1 - smooth((t - dur + 4) / 4), i); clods(m, len, 0, e, 15, 9, 0.3f, 1.5f, 1.2f, 0.14f, 91); ringDust(m, len, 0, 1.3f, e, 12, 7, 92); drops(m, len, -0.4f, 0, e, 10, 7, 0.9f, 0.7f, 0.055f, 93);
    }

    // ------------------------------------------------------------------ Cerberus Triple Bite: one neck, three heads, one after the other
    private static void cerberus(MagicMesh m, float t, float dur, float len) {
        sleeve(m, t, 3, 1.2f); for (int h = 0; h < 3; h++) { int o = h == 0 ? 0 : h == 1 ? 1 : -1; float e = t - 1.3f * h, out = ease(e / 4.2f), left = span(e, 0, 0.8f, dur - 6, dur - 3); if (e <= 0 || left < 0.04f) continue; float x = 0.8f + (len - 1.6f) * out * (1 - 0.25f * smooth((e - 6) / 5)), z = o * (0.35f + 1.05f * sin(PI * 0.62f * out)) + HZ * (1 - out), y = mix(HY, 0.10f, out) + (h == 0 ? 0.35f : 0) * sin(PI * out), gape = span(e, 0.5f, 2, 3.8f, 4.6f) + 0.5f * span(e, 5.4f, 6, 6.4f, 7);
            for (int k = 0; k <= 8; k++) { float f = k / 8f; to(mix(0.35f, x - 0.30f, f), mix(HY - 0.2f, y, f) + 0.25f * sin(PI * f), mix(HZ, z, f) + 0.10f * sin(f * 6 - t * 1.3f) * f, (own(m, 0, 0) ? 0.04f : 0.09f) + (own(m, 0, 0) ? 0.09f : 0.17f) * f, left * (0.35f + 0.65f * f)); } fur(m, 7, t, 0.10f, 2, 0.45f, h, 0.22f, 0.11f);
            PaintFigure.bend(0, -0.35f * gape, 0, 0); PaintFigure.bend(1, 0.80f * gape, 0, 0); beast(m, DOG, x, y, z, 0.070f, PI / 2 + 0.25f * o * (0.5f - out), 0, left); for (int i = 0; i < 6; i++) { float a = i * TAU / 6, c = cos(a), s = sin(a); lock(m, x - 0.45f, y + 0.28f * c, z + 0.28f * s, -1, 0.55f * c, 0.55f * s, 0.70f, 0.13f, 0.1f * sin(t + i), i + h, left); } }
        for (int i = 0; i < 4; i++) scar(m, 1.8f + 1.7f * i, (i % 2 - 0.5f) * 1.1f, 0.6f * ease((t - 2 - i) / 1.5f), PI / 2 + 0.3f * (i % 3 - 1), 1 - smooth((t - dur + 4) / 4), i);
    }
    private static void snapped(MagicMesh m, float t, float dur, float p) { float shut = ease(t / 1.4f), left = 1 - smooth((t - 4) / 7); for (int s = -1; s < 2; s += 2) for (int i = 0; i < 5; i++) tooth(m, -0.40f + 0.20f * i, s * (0.80f - 0.55f * shut), 0.36f * (i % 2 == 0 ? 1 : -1), 0.10f, -s, 0, 0.42f * left, 0.065f); drops(m, 0, 0, 0, t - 0.8f, 13, 10, 1.0f, 0.7f, 0.065f, 94); rags(m, -0.4f, 0.1f, 0, t - 1.5f, 12, 8, 1.2f, 0.8f, 0.32f, 95); clods(m, 0, 0, t - 1, 15, 5, 0.3f, 1, 0.8f, 0.11f, 96); }

    // ------------------------------------------------------------------ Underworld Stampede: the stag, two boars, the dogs
    private static void stampede(MagicMesh m, float t, float dur, float len) {
        for (int k = 0; k < 7; k++) { float late = k == 0 ? 0 : k < 3 ? 1.6f + 0.7f * k : 3.2f + 0.8f * k, side = k == 0 ? 0 : k < 3 ? (k == 1 ? 1.35f : -1.25f) : (k == 3 ? 0.7f : k == 4 ? -0.6f : k == 5 ? 1.7f : -1.8f), e = t - late, x = -1.6f + 1.02f * e, q = x / (len + 1); if (e < 0 || q > 1.15f) continue; float left = smooth(e / 1.5f) * (1 - smooth((q - 0.92f) / 0.2f)) * clear(m, x, 0, side, 1.5f) * (own(m, 0, 0) ? smooth((x - 3.0f) / 1.5f) : 1), a = t * (k == 0 ? 1.1f : 1.35f) + k * 1.9f, hop = 0.16f * Math.abs(sin(a)), X = x, y = G + hop; if (left < 0.04f) continue;
            if (k == 0) { gallop(3, -1, a, 0.85f); PaintFigure.bend(1, 0.55f + 0.08f * sin(a), 0, 0); PaintFigure.bend(0, 0.07f * sin(a), 0, 0); beast(m, ELK, X, y, side, 0.074f, PI / 2, 0, left); } else if (k < 3) { gallop(2, -1, a, 0.8f); PaintFigure.bend(1, 0.18f + 0.1f * sin(a), 0, 0); beast(m, BOAR, X, y, side, 0.082f, PI / 2, 0.07f * sin(a), left); } else { run(t, k, 0.95f); beast(m, PUP, X, y, side, 0.070f, PI / 2, 0.06f * sin(a), left); }
            for (int i = 0; i < 4; i++) lock(m, X + 0.4f - 0.45f * i, y + (k == 0 ? 2.0f : k < 3 ? 1.65f : 1.45f), side + 0.1f * (i % 2 * 2 - 1), -1, 0.45f, 0.2f * (i % 2 * 2 - 1), 1.0f, 0.24f, 0.1f * sin(t + i), i + k, left);
            for (int i = 0; i < 2; i++) { float d = 1.0f + 1.1f * i; dust(m, X - d, G + 0.35f + 0.15f * i, side + 0.3f * (i * 2 - 1), 0.42f + 0.22f * i, i + k, left * 0.85f); } }
        for (int i = 0; i < 16; i++) { float X = 0.3f + len * i / 16f, e = t - (X + 1.6f) / 1.02f; if (e < 0) continue; scar(m, X, 1.45f * (2 * rnd(i, 6) - 1), (0.55f + 0.35f * rnd(i, 7)) * ease(e / 1.2f), PI / 2 + 0.5f * (rnd(i, 8) - 0.5f), 1 - smooth((t - dur + 6) / 6), i); if (i % 4 == 1) clods(m, X, 0, e, 14, 5, 0.4f, 1.5f, 1.2f, 0.15f, 97 + i); }
    }

    // ------------------------------------------------------------------ the Ultimate: Hellhound Stampede. Eyes in the dark, the pack climbs out, and then it crosses the field three times
    private static void packs(MagicMesh m, float t, float dur, float r) {
        float hit = 171, left = 1 - smooth((t - 238) / 22), e = t - hit; for (int i = 0; i < 9; i++) { float a = i * 2.4f + 0.5f, d = r * (0.28f + 0.075f * i), g = ease((t - 4 - 6 * i) / 26); shadow(m, cos(a) * d, sin(a) * d, (2.6f + 0.5f * (i % 3)) * g, 0.72f * left, i); }
        // the eyes, then the pack itself, in a ring far out; all look at the middle
        for (int i = 0; i < 9; i++) { float a = TAU * (i + 0.45f * rnd(i, 2)) / 9 + 0.25f, d = r * (0.66f + 0.20f * rnd(i, 3)), c = cos(a), s = sin(a), up = smooth((t - 62 - 5 * i) / 26), away = smooth((t - hit + 5) / 5), x = c * d, z = s * d, open = span(t, 14 + 5 * i, 22 + 5 * i, 62 + 5 * i, 84 + 5 * i), blink = Math.abs(sin(t * 0.045f + i * 2.1f)) < 0.05f ? 0 : 1; if (open > 0.03f) for (int q = -1; q < 2; q += 2) eye(m, x - c * 0.6f - s * 0.22f * q, G + 0.75f, z - s * 0.6f + c * 0.22f * q, 0.34f, open * blink);
            if (up < 0.03f || away > 0.95f) continue; float howl = span(t, 118 + 3 * i, 126 + 3 * i, 140 + i, 150), low = smooth((t - 150) / 12); PaintFigure.bend(1, 0.35f - 1.35f * howl + 0.25f * low, 0, 0); PaintFigure.bend(2, 0.15f + 0.55f * howl + 0.2f * low * Math.abs(sin(t * 0.8f + i)), 0, 0); PaintFigure.bend(0, 0.14f * low, 0, 0); PaintFigure.bend(3, -0.35f * low, 0, 0); PaintFigure.bend(4, 0.2f * low, 0, 0); PaintFigure.bend(11, 0.2f, 0.3f * sin(t * 0.15f + i), 0); rise(m, PUP, x, G - 2.6f * (1 - up), z, 0.095f, -a - PI / 2, 1 - away); }
        // the leader stands up behind the caster
        float big = smooth((t - 84) / 34), leap = clamp(e / 9), bx = (own(m, 0, 0) ? -10.5f : -4.6f) + (own(m, 0, 0) ? 23 : 17) * leap, by = G - 6.0f * (1 - big) + 5.0f * 4 * leap * (1 - leap), gone = smooth((e - 7) / 4); if (big > 0.03f && gone < 0.95f) { float howl = span(t, 122, 134, 146, 158), low = smooth((t - 158) / 10) * (1 - leap); if (e > 0) run(t * 0.5f, 0, 0.8f); PaintFigure.bend(1, 0.30f - 1.30f * howl, 0, 0); PaintFigure.bend(2, 0.15f + 0.55f * howl + 0.4f * smooth(e / 3), 0, 0); PaintFigure.bend(0, 0.16f * low, 0, 0); rise(m, HOUND, bx, by, 0, 0.20f, PI / 2, 1 - gone);
            for (int i = 0; i < 15; i++) { float q = (i % 5) / 5f, s = i / 5 - 1; lock(m, bx + 1.5f - 3.4f * q, by + 3.6f + 0.5f * (1 - Math.abs(s)), 0.7f * s, -0.8f, 0.8f, 0.6f * s, 2.0f, 0.50f, -0.5f + 0.2f * sin(t * 0.4f + i), i, (1 - gone) * big); } if (howl < 0.3f && e < 0) for (int s = -1; s < 2; s += 2) eye(m, bx + 3.9f, by + 4.7f, 0.5f * s, 0.42f, big); }
        // three crossings: from the left, from the right, and from behind, each its own lane
        for (int w = 0; w < 3; w++) { float f = e - 1 - 12.5f * w; if (f < 0 || f > 12.4f) continue; float b = w == 0 ? 1.35f : w == 1 ? -1.75f : 0.08f, c = cos(b), s = sin(b), lx = w == 2 ? 0 : 6.5f; for (int k = m.detail() < 0.6f ? 1 : 0; k < m.some(9, 8); k++) { float lane = (k - 4) * 1.75f + 0.7f * (rnd(k, w) - 0.5f), along = -r * 1.05f - 5.5f * rnd(k, w + 5) + 3.6f * f, hop = 0.35f * Math.abs(sin(t * 1.4f + k * 1.7f)), off = w == 2 && Math.abs(lane) < 1.6f ? (own(m, 0, 0) ? 3.6f : 1.9f) * (lane < 0 ? -1 : 1) : 0; if (Math.abs(along) > r * 1.12f) continue; float x = lx + c * along - s * (lane + off), z = s * along + c * (lane + off), show = clamp((r * 1.12f - Math.abs(along)) / 2.5f) * clear(m, x, 1, z, own(m, 0, 0) ? 4.0f : 1.9f); run(t * 1.1f, k, 1.0f); beast(m, PUP, x, G + hop, z, 0.115f, PI / 2 - b, 0, show); if (k % 2 == 0) dust(m, x - c * 1.8f, G + 0.7f, z - s * 1.8f, 0.95f, k, 0.9f * show); if (k % 3 == 1) lock(m, x - c * 0.2f, G + hop + 2.2f, z - s * 0.2f, -c, 0.5f, -s, 1.6f, 0.36f, 0, k, show); } }
        if (e > 0) { for (int i = 0; i < 30; i++) { int w = i % 3; float b = w == 0 ? 1.35f : w == 1 ? -1.75f : 0.08f, d = r * (1.8f * rnd(i, 21) - 0.9f), lane = 7 * (rnd(i, 22) * 2 - 1), f = e - 1 - 12.5f * w - (d + r * 1.3f) / 3.6f; if (f > 0) scar(m, (w == 2 ? 0 : 6.5f) + cos(b) * d - sin(b) * lane, sin(b) * d + cos(b) * lane, (1.0f + 0.7f * rnd(i, 23)) * ease(f / 2), PI / 2 - b, left, i); } for (int w = 0; w < 3; w++) { clods(m, w == 2 ? 3 : 6.5f, w - 1, e - 5 - 12.5f * w, 26, 9, 2, 8, 2.6f, 0.24f, 110 + w); } ringDust(m, 3, 0, r * 0.75f, e - 36, 26, 16, 113); rags(m, 4, 1.2f, 0, e - 37, 22, 14, 8, 2.4f, 0.8f, 114); }
        motes(m, 0, 0, 0, r * 0.8f, 3, t, 26, 0.07f, 115, ease(t / 40) * left);
    }
}
