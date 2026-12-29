package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Soul Magic: cold teal soul fire, hollow-eyed spirits, chains, the reaper's scythe. It gathers out of the ground and the air, takes hold, and drifts away upward. */
final class SoulSpells extends MagicArt {
    private static final String[] PAGES = {"attribute_bolt", "attribute_cut", "attribute_field", "attribute_domain", "attribute_guard", "soul_wisps", "soul_bind", "soul_harvest", "soul_ascension",
        "soul_chill", "soul_spirit_drain", "soul_ward", "soul_mend", "imprint_of_ideals", "grimoire_tower_link", "ultimate_soul"};
    private static final int BOLT = 0, CUT = 1, VORTEX = 2, RELEASE = 3, MANTLE = 4, WISPS = 5, BIND = 6, HARVEST = 7, ASCEND = 8, CHILL = 9, DRAIN = 10, WARD = 11, MEND = 12, IMPRINT = 13, TOWER = 14, ULTIMATE = 15;
    private static final int COLD = 0xFF0E6878, WARM = 0xFF1FB0AC, HOT = 0xFF66E6CC, PALE = 0xFFE0FFF6, GOLD = 0xFFF2CC62, ICE = 0xFFA8DCFF, MURK = 0xFF2A1238;
    private static final float W0 = 236, W1 = 300;
    @Override String[] pages() { return PAGES; }
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        G = -1.5f; if (len < 0.6f || dur < 13 && len < 2.2f) { sparks(m, HX, HY, HZ, t, dur, 6, 0.4f, 0.3f, 0.025f, 3); return true; }
        switch (spell) { case BOLT -> orb(m, t, dur, len); case CUT -> sever(m, t, dur, len); case BIND -> { if (p >= 0.9f) shackle(m, t, dur, len); else stream(m, t, dur, len); } case CHILL -> chill(m, t, dur, len); case DRAIN -> drain(m, t, dur, len); default -> { return false; } } return true;
    }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        G = 0.02f; switch (spell) { case VORTEX -> vortex(m, t, dur, r); case MANTLE -> mantle(m, t, dur); case WISPS -> wisps(m, t, dur); case BIND -> bound(m, t, dur, r); case HARVEST -> { harvest(m, t, dur, r); OwnEye.calm(m, t, dur); } case ASCEND -> { ascend(m, t, dur); OwnEye.calm(m, t, dur); } case WARD -> ward(m, t, dur); case MEND -> mend(m, t, dur); case IMPRINT -> imprint(m, t, dur, r); case TOWER -> towers(m, t, dur, r); case ULTIMATE -> reaper(m, t, dur); default -> { return false; } } return true;
    }
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        G = -0.97f; switch (spell) { case BOLT -> boltHit(m, t, dur); case RELEASE -> { if (p > 1.5f) release(m, t, dur, p * 2.3f); else torn(m, t, dur); } case DRAIN -> drainHit(m, t, dur); default -> torn(m, t, dur); } return true;
    }
    @Override float blow(int spell, float dur) { return switch (spell) { case ASCEND -> 40; case IMPRINT -> 6; case TOWER -> 20; case ULTIMATE -> dur > 185 ? 181 : -1; default -> -1; }; }
    static final int WHITE = 0xFFFFFFFF, DUST = 0xFF8E7F70, MUD = 0xFF5A4238, SOIL = 0xFF6B4A32, TURF = 0xFF5C8A3A;
    static final float TAU = 6.2832f, PI = 3.1416f;
    static final int KIT = picture("magic_kit_soul");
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
    // ------------------------------------------------------------------ the fire: a surface of knots, drawn twice. Below the glow, over it the black, eaten away a little further, so that every tongue has a burning edge of its own
    private static final int GRID = 700;
    private static final float[] GX = new float[GRID], GY = new float[GRID], GZ = new float[GRID], GL = new float[GRID], GU = new float[GRID], GV = new float[GRID]; private static int gn;
    /** One knot: place, where on the endless picture of licks (v falls towards the tips), how much burns there. */
    private static void knot(float x, float y, float z, float u, float v, float left) { if (gn >= GRID) return; GX[gn] = x; GY[gn] = y; GZ[gn] = z; GU[gn] = u; GV[gn] = v; GL[gn++] = clamp(left); }
    /** The colour of the glow where that much is left. */
    private static int heat(float q) { return q < 0.45f ? blend(COLD, WARM, q / 0.45f) : q < 0.75f ? blend(WARM, HOT, (q - 0.45f) / 0.3f) : blend(HOT, PALE, (q - 0.75f) / 0.25f); }
    /** Draws the knots, {@code across} in a row. {@code gap}: how much more of the black is burnt away: small = thin bright edges, great = much glow; 9 = only glow. */
    private static void burn(MagicMesh m, int across, float gap) {
        int rows = gn / across; gn = 0;
        for (int pass = 0; pass < 2; pass++) { if (pass == 1 && gap > 1) return;
            for (int i = 0; i + 1 < rows; i++) for (int k = 0; k + 1 < across; k++) {
                int a = i * across + k; float most = 0, u0 = 9e9f, v0 = 9e9f; for (int j = 0; j < 4; j++) { int c = a + (j == 1 || j == 2 ? 1 : 0) + (j > 1 ? across : 0); most = Math.max(most, GL[c] - (pass == 1 ? gap * 0.38f : 0)); u0 = Math.min(u0, GU[c]); v0 = Math.min(v0, GV[c]); } if (most < 0.03f) continue; u0 = (float) Math.floor(u0); v0 = (float) Math.floor(v0);
                for (int j = 0; j < 4; j++) { int c = a + (j == 1 || j == 2 ? 1 : 0) + (j > 1 ? across : 0); float L = GL[c], x = GX[c], y = GY[c], z = GZ[c]; if (pass == 1) { float dx = m.eye(0) - x, dy = m.eye(1) - y, dz = m.eye(2) - z, s = 0.006f + 0.016f / Math.max(0.3f, (float) Math.sqrt(dx * dx + dy * dy + dz * dz)); x += dx * s; y += dy * s; z += dz * s; }
                    Q[j * 5] = x; Q[j * 5 + 1] = y; Q[j * 5 + 2] = z; Q[j * 5 + 3] = ((pass == 0 ? 0 : 128) + clamp((GU[c] - u0) / 2) * 127.9f + 0.05f) / 512; Q[j * 5 + 4] = (384 + clamp((GV[c] - v0) / 2) * 127.9f + 0.05f) / 512; C[j] = pass == 0 ? alpha(heat(L), 0.4f * L) : alpha(WHITE, Math.max(0, L - gap * (1 - 0.62f * smooth((L - 0.70f) / 0.28f)))); }
                m.face(KIT, false, Q, C);
            }
        }
    }
    private static void to(float x, float y, float z, float w, float left) { if (n < MOST) { PX[n] = x; PY[n] = y; PZ[n] = z; PW[n] = Math.max(0.004f, w); PL[n++] = left; } }
    /** A body of fire along the points given, round, {@code seg} sides. The licks run along it with {@code speed} tiles a tick, {@code around} tiles round it, {@code grain} tiles to a block; it swells and sways by itself. */
    private static void tube(MagicMesh m, int seg, float t, float speed, float around, float grain, int salt, float gap, float wild) {
        int c = n; n = 0; if (c < 2) return; float ax = PX[c - 1] - PX[0], ay = PY[c - 1] - PY[0], az = PZ[c - 1] - PZ[0], al = (float) Math.sqrt(ax * ax + ay * ay + az * az), along = 0; boolean up = Math.abs(ay) > 0.6f * al;
        for (int i = 0; i < c; i++) {
            int a = Math.max(0, i - 1), b = Math.min(c - 1, i + 1); float dx = PX[b] - PX[a], dy = PY[b] - PY[a], dz = PZ[b] - PZ[a], l = 1 / Math.max(1e-4f, (float) Math.sqrt(dx * dx + dy * dy + dz * dz)); dx *= l; dy *= l; dz *= l;
            float sx = up ? 0 : -dz, sy = up ? dz : 0, sz = up ? -dy : dx; l = 1 / Math.max(1e-4f, (float) Math.sqrt(sx * sx + sy * sy + sz * sz)); sx *= l; sy *= l; sz *= l; float ox = sy * dz - sz * dy, oy = sz * dx - sx * dz, oz = sx * dy - sy * dx;
            if (i > 0) along += (float) Math.sqrt((PX[i] - PX[i - 1]) * (PX[i] - PX[i - 1]) + (PY[i] - PY[i - 1]) * (PY[i] - PY[i - 1]) + (PZ[i] - PZ[i - 1]) * (PZ[i] - PZ[i - 1])); float v = t * speed - along * grain + salt * 0.37f;
            for (int k = 0; k <= seg; k++) { float g = TAU * (k % seg) / seg, r = PW[i] * (1 + wild * (0.6f * sin(g * 2 + along * 2.1f - t * 0.55f + salt) + 0.5f * sin(g * 3 - along * 3.3f + t * 0.8f + salt * 2))); knot(PX[i] + (sx * cos(g) + ox * sin(g)) * r, PY[i] + (sy * cos(g) + oy * sin(g)) * r, PZ[i] + (sz * cos(g) + oz * sin(g)) * r, around * k / seg + salt * 0.61f, v, PL[i]); }
        }
        burn(m, seg + 1, gap);
    }
    /** A ring of fire standing on the ground; {@code lean} blocks its tips hang outward; {@code from}..{@code full}: the part of the round that burns. */
    private static void wall(MagicMesh m, float x, float z, float r, float high, float t, float speed, float left, float lean, int sides, int salt, float gap) {
        if (r < 0.05f || left < 0.03f) return; int s = m.some(sides, sides / 2 + 2); float tiles = Math.max(2, Math.round(r * 2.2f)) * 1f;
        for (int i = 0; i < 4; i++) { float f = i / 3f; for (int k = 0; k <= s; k++) { float a = TAU * (k % s) / s, h = high * (0.72f + 0.30f * sin(a * 3 + salt + t * 0.05f) + 0.24f * sin(a * 7 - t * 0.09f + salt * 2)), R = r + lean * f * f + 0.10f * sin(a * 5 + t * 0.2f + f * 4) * f; knot(x + cos(a) * R, G + 0.01f + h * f, z + sin(a) * R, tiles * k / s, t * speed - f * Math.max(0.5f, high * 0.55f) + salt * 0.37f, left * (1 - 0.88f * f)); } }
        burn(m, s + 1, gap);
    }
    /** A single small tongue that turns to the eye, foot at x y z. */
    private static void lick(MagicMesh m, float x, float y, float z, float high, float t, int salt, float left) {
        high *= left * (0.78f + 0.22f * sin(t * 0.9f + salt * 2.4f)); if (high < 0.04f) return; float w = high * 0.34f, f = 0.10f * sin(t * 0.7f + salt); boolean flip = salt % 2 == 0; m.facing(x, y, z, SEE);
        for (int p = 0; p < 2; p++) { float k = p == 0 ? 1 : 0.92f, near = p * (0.02f + 0.004f * SEE[9]); for (int i = 0; i < 4; i++) { float a = (i == 1 || i == 2 ? w : -w) * k + (i > 1 ? f * high : 0), b = i > 1 ? high * k : 0; Q[i * 5] = x + SEE[3] * a + SEE[0] * near; Q[i * 5 + 1] = y + b; Q[i * 5 + 2] = z + SEE[5] * a + SEE[2] * near; Q[i * 5 + 3] = (256 + 36 * p + ((i == 1 || i == 2) != flip ? 31.9f : 0.1f)) / 512; Q[i * 5 + 4] = (336 + (i > 1 ? 0.1f : 47.9f)) / 512; C[i] = p == 0 ? i > 1 ? WARM : HOT : WHITE; } m.face(KIT, false, Q, C); }
    }
    private static void ember(MagicMesh m, float x, float y, float z, float half) { half *= debris(m, x, y, z); bit(m, x, y, z, half, half, 0, 330, 336, 8, 8, WHITE); }
    /** Sparks and scraps of ash that rise and turn round a place, all the time. */
    private static void embers(MagicMesh m, float x, float y, float z, float r, float high, float t, int many, float size, int salt, float live) {
        for (int i = 0, k = m.some(many, many / 2); i < k; i++) { float q = frac(t * (0.018f + 0.022f * rnd(i, salt)) + rnd(i, salt + 1)), a = TAU * rnd(i, salt + 2) + 1.4f * q * (i % 2 == 0 ? 1 : -1), d = r * (float) Math.sqrt(rnd(i, salt + 3)) * (1 - 0.3f * q), s = size * live * smooth(q * 8) * (1 - q * q) * (0.6f + 0.8f * rnd(i, salt + 4)), X = x + cos(a) * d, Y = y + high * q, Z = z + sin(a) * d; if (i % 3 == 2) bit(m, X, Y, Z, s * 1.5f * debris(m, X, Y, Z), s * 1.5f, q * 5 + i, 342 + 14 * (i / 3 % 3), 336, 12, 12, WHITE); else ember(m, X, Y, Z, s); }
    }
    /** Sparks thrown out from a place that fall. */
    private static void sparks(MagicMesh m, float x, float y, float z, float e, float life, int many, float far, float up, float size, int salt) {
        if (e < 0 || e >= life) return; for (int i = 0, k = m.some(many, many / 2); i < k; i++) { float T = life * (0.5f + 0.5f * rnd(i, salt)), q = e / T; if (q >= 1) continue; float a = TAU * (i + rnd(i, salt + 1)) / k, d = far * (0.3f + 0.7f * rnd(i, salt + 2)) * ease(q), Y = Math.max(G + 0.04f, y + up * (rnd(i, salt + 3) * 1.4f - 0.2f) * 2 * q - (up + y - G) * 0.8f * q * q); ember(m, x + cos(a) * d, Y, z + sin(a) * d, size * (1 - q) * (0.5f + rnd(i, salt + 4))); }
    }
    private static void soot(MagicMesh m, float x, float z, float r, float left, int salt) { lay(m, x, G + 0.012f + 0.002f * (salt % 4), z, r, salt * 1.3f, 256, 384, 96, WHITE, left); }
    /** Fire thrown out from one point: a ball that opens, tears and is gone, and tongues that fly out of it. */
    private static void blast(MagicMesh m, float x, float y, float z, float R, float e, float life, int tongues, int salt, boolean half) {
        float q = e / life; if (q <= 0 || q >= 1) return; float r = R * (0.22f + 0.78f * ease(q * 1.5f)), left = (1 - smooth((q - 0.12f) / 0.80f)) * 0.98f; int s = m.some(12, 7);
        for (int i = 0; i <= 5; i++) { float b = half ? PI / 2 * i / 5 : PI * i / 5 - PI / 2, w = Math.max(0.02f, cos(b)); for (int k = 0; k <= s; k++) { float a = TAU * (k % s) / s, o = r * (1 + 0.16f * sin(a * 3 + b * 4 + salt) + 0.10f * sin(a * 5 - b * 3 + salt * 2)); knot(x + cos(a) * w * o, Math.max(G + 0.02f, y + sin(b) * o * 0.92f + 0.4f * R * q * q), z + sin(a) * w * o, 4f * k / s, e * 0.12f - i * 0.36f + salt * 0.3f, left); } } burn(m, s + 1, 0.16f + 0.25f * q);
        for (int i = 0; i < tongues; i++) { float a = TAU * (i + 0.7f * rnd(i, salt)) / tongues, up = half ? 0.25f + 0.9f * rnd(i, salt + 1) : 1.5f * rnd(i, salt + 1) - 0.5f, l = R * (0.7f + 0.7f * rnd(i, salt + 2)) * ease(q * 1.6f), from = r * 0.55f + R * 0.5f * q, c = cos(a), d = sin(a), h = 1 / (float) Math.sqrt(1 + up * up); for (int k = 0; k < 5; k++) { float f = k / 4f, g = from + l * f; to(x + c * g * h, Math.max(G + 0.05f, y + up * g * h - 0.10f * g * f + 0.5f * q * f), z + d * g * h, R * 0.17f * (k == 0 ? 0.7f : 1.15f - f) * (1 - 0.4f * q), (1 - smooth((q - 0.25f) / 0.7f)) * (1 - 0.72f * f)); } tube(m, 5, e, 0.10f, 1, 0.5f, i + salt, 0.24f, 0.14f); }
    }
    private static final PaintFigure SPIRIT = new PaintFigure("soul_spirit", KIT), HAND = new PaintFigure("soul_hand", KIT), HOLY = new PaintFigure("soul_holy", KIT), SCYTHE = new PaintFigure("soul_scythe", KIT), SHIELD = new PaintFigure("soul_shield", KIT), TOWERF = new PaintFigure("soul_tower", KIT), BOOK = new PaintFigure("soul_book", KIT), LINK = new PaintFigure("soul_link", KIT);
    private static float clear(MagicMesh m, float x, float y, float z, float r) { float a = m.eye(0) - x, b = m.eye(1) - y, c = m.eye(2) - z; return smooth(((float) Math.sqrt(a * a + b * b + c * c) - r) / (r * 0.35f)); }
    private static void fig(MagicMesh m, PaintFigure f, float x, float y, float z, float size, float yaw, float tip, float left) { if (left > 0.05f) { int was = m.quads(); f.draw(m, x, y, z, size, yaw, tip, -99, 99, 0.1f, alpha(WHITE, left)); lit(m, was); } PaintFigure.rest(); }
    private static void rise(MagicMesh m, PaintFigure f, float x, float y, float z, float size, float yaw, float left) { if (left > 0.05f) { int was = m.quads(); f.draw(m, x, y, z, size, yaw, 0, G - y, 99, 0.12f, alpha(WHITE, left)); lit(m, was); } PaintFigure.rest(); }
    /** A spirit whose middle is at x y z, with its own glow and the tongues that stream off it; {@code reach}: its arms from spread to grasping. */
    private static void spirit(MagicMesh m, float x, float y, float z, float size, float yaw, float tip, float reach, float t, int salt, float left) {
        left *= clear(m, x, y, z, size * 22); if (left <= 0.05f) return; float sway = 0.12f * sin(t * 0.5f + salt * 2);
        PaintFigure.bend(1, -0.2f + sway, -0.7f * (1 - reach), 0); PaintFigure.bend(2, -0.2f - sway, 0.7f * (1 - reach), 0); fig(m, SPIRIT, x, y - 16 * size, z, size, yaw, tip, left);
        m.light(x, y + 8 * size, z, size * 15, COLD, 0.5f * left); lick(m, x, y + 13 * size, z, size * 16, t, salt, left); lick(m, x - 6 * size * sin(yaw), y + 8 * size, z - 6 * size * cos(yaw), size * 12, t, salt + 1, left);
    }
    /** A trail of soul fire from a head backwards along -x. */
    private static void trail(MagicMesh m, float x, float y, float z, float len, float w, float t, int salt, float left) {
        if (len < 0.2f || left < 0.05f) return; for (int k = 0; k <= 7; k++) { float f = k / 7f; to(x - len * (1 - f), y + 0.12f * sin(f * 5 - t * 0.8f + salt) * (1 - f), z + 0.12f * cos(f * 4 - t * 0.7f + salt) * (1 - f), w * (0.15f + 0.85f * f), left * clear(m, x - len * (1 - f), y, z, 0.8f) * (0.35f + 0.65f * f)); } tube(m, 7, t, 0.12f, 2, 0.45f, salt, 0.55f, 0.22f);
    }
    /** The chain of the soul from a to b, drawn as far as {@code grow}; it hangs by {@code sag}. */
    private static void chain(MagicMesh m, float ax, float ay, float az, float bx, float by, float bz, float size, float grow, float sag, float left) {
        float dx = bx - ax, dy = by - ay, dz = bz - az, L = (float) Math.sqrt(dx * dx + dy * dy + dz * dz); if (L < 0.2f || left < 0.05f) return; int k = Math.max(2, Math.min(16, (int) (L / (7.4f * size)))); dx /= L; dy /= L; dz /= L;
        boolean up = Math.abs(dy) > 0.8f; float sx = up ? 0 : -dz, sy = up ? dz : 0, sz = up ? -dy : dx, l = 1 / Math.max(1e-4f, (float) Math.sqrt(sx * sx + sy * sy + sz * sz)); sx *= l; sy *= l; sz *= l; float ux = dy * sz - dz * sy, uy = dz * sx - dx * sz, uz = dx * sy - dy * sx;
        for (int i = 0; i < k; i++) { float f = (i + 0.5f) / k; if (f > grow) break; float x = mix(ax, bx, f), y = mix(ay, by, f) - sag * sin(PI * f), z = mix(az, bz, f); float here = left * clear(m, x, y, z, 0.7f); if (here < 0.3f) continue;
            float s = L / k / 7.6f; if (i % 2 == 0) place(m, LINK, x, y, z, sx, sy, sz, ux, uy, uz, s, 1, 1); else place(m, LINK, x, y, z, ux, uy, uz, -sx, -sy, -sz, s, 1, 1); if (i % 3 == 0) m.light(x, y, z, size * 6, WARM, 0.35f * left); }
    }
    private static void circle(MagicMesh m, float x, float y, float z, float half, float turn, int tone, float left) {
        if (left < 0.04f || half < 0.05f) return; for (int i = 0; i < 4; i++) { float g = turn + (i + 0.5f) * PI / 2; Q[i * 5] = x + cos(g) * half * 1.4142f; Q[i * 5 + 1] = y; Q[i * 5 + 2] = z + sin(g) * half * 1.4142f; Q[i * 5 + 3] = (384 + (i == 0 || i == 3 ? 127.9f : 0.1f)) / 512; Q[i * 5 + 4] = (256 + (i < 2 ? 0.1f : 127.9f)) / 512; C[i] = alpha(tone, left); } m.face(KIT, false, Q, C);
    }
    private static void cracks(MagicMesh m, float x, float z, float half, float turn, float left, int salt) { lay(m, x, G + 0.014f + 0.002f * (salt % 5), z, half, turn, 256, 384, 96, WHITE, left); }
    private static void pool(MagicMesh m, float x, float z, float half, float left, int salt) { lay(m, x, G + 0.008f + 0.002f * (salt % 3), z, half, salt * 1.9f, 352, 384, 96, WHITE, left); }
    /** The sweep of a blade: an arc round c in the plane of a and b, hollow like a sickle. */
    private static void stroke(MagicMesh m, float x, float y, float z, float ax, float ay, float az, float bx, float by, float bz, float r, float a0, float a1, float wide, float grow, float left) {
        if (grow < 0.05f || left < 0.03f) return; int seg = 10;
        for (int k = 0; k < seg; k++) { float f0 = grow * k / seg; if (f0 + grow / seg < 0.9f * (1 - left)) continue; for (int i = 0; i < 4; i++) { float f = grow * (k + (i == 1 || i == 2 ? 1 : 0)) / seg, g = mix(a0, a1, f), c = cos(g), d = sin(g), in = i > 1 ? 1 : 0, R = r - in * wide; Q[i * 5] = x + (ax * c + bx * d) * R; Q[i * 5 + 1] = y + (ay * c + by * d) * R; Q[i * 5 + 2] = z + (az * c + bz * d) * R; Q[i * 5 + 3] = (160.1f + 127.8f * f / Math.max(0.3f, grow)) / 512; Q[i * 5 + 4] = (i > 1 ? 295.9f : 261.5f) / 512; C[i] = alpha(WHITE, left); } m.face(KIT, false, Q, C); }
    }
    /** The scythe held at x y z: handle up along h, blade towards b. */
    private static void scythe(MagicMesh m, float x, float y, float z, float hx, float hy, float hz, float bx, float by, float bz, float size) {
        place(m, SCYTHE, x, y, z, hy * bz - hz * by, hz * bx - hx * bz, hx * by - hy * bx, hx, hy, hz, size, 1, 1);
    }
    /** A soul fire in the palm, low at the right. */
    private static void kindle(MagicMesh m, float t, float hold, float size) { float left = span(t, -0.5f, 0.5f, hold, hold + 4); if (left <= 0.03f) return; for (int i = 0; i < 3; i++) lick(m, HX + 0.05f * i - 0.05f, HY - 0.06f, HZ - 0.05f * i + 0.05f, size * (1 - 0.2f * i), t, 7 + i, left); m.light(HX, HY, HZ, size, WARM, 0.5f * left); }

    private static void orb(MagicMesh m, float t, float dur, float len) {
        kindle(m, t, 3, 0.3f); float x = 1.7f + 1.5f * t; if (x > len) return; float left = 1 - smooth((t - dur + 4) / 4), in = smooth(t / 3), y = -0.45f * (1 - in), z = 0.35f * (1 - in);
        trail(m, x - 0.2f, y, z, Math.min(3.2f, x - 0.9f), 0.40f, t, 2, left); spirit(m, x, y, z, 0.030f + 0.030f * smooth(t / 5), PI / 2, 0.35f, 0.3f, t, 4, left); embers(m, x - 0.8f, y, z, 0.45f, 0.5f, t, 8, 0.04f, 11, left);
    }
    private static void boltHit(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 7) / 7); blast(m, 0, 0, 0, 1.6f, t, 12, 9, 4, false); wall(m, 0, 0, 0.4f + 1.5f * ease(t / 7), 0.9f * (1 - smooth((t - 4) / 10)), t, 0.15f, 1, 0.35f, 14, 5, 0.6f);
        cracks(m, 0, 0, 1.5f * ease(t / 3), 0.6f, left, 1); sparks(m, 0, 0, 0, t, dur, 14, 2.2f, 1.2f, 0.06f, 8);
        float e = t - 4; if (e > 0) spirit(m, 0, 0.3f + 2.2f * ease(e / 16), 0, 0.04f, -PI / 2, -0.3f, 0, t, 9, (1 - smooth((e - 8) / 8)) * smooth(e / 2));
    }
    /** A soul pulled out of a body and let go upwards. */
    private static void torn(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 6) / 6); spirit(m, 0, 0.1f + 2.0f * ease(t / dur), 0, 0.042f, -PI / 2 + 0.4f * sin(t * 0.3f), -0.25f, 0, t, 3, left * smooth(t / 3));
        for (int k = 0; k <= 5; k++) { float f = k / 5f, top = 0.1f + 2.0f * ease(t / dur) - 0.45f; to(0.10f * sin(f * 6 + t * 0.6f) * f, mix(0, Math.max(0.05f, top), f), 0.10f * cos(f * 5 + t * 0.5f) * f, 0.11f * (1 - 0.6f * f), left * (1 - smooth((t - 8) / 8))); } tube(m, 6, t, 0.1f, 2, 0.6f, 5, 0.55f, 0.2f);
        wall(m, 0, 0, 0.35f + 0.8f * ease(t / 6), 0.5f * (1 - smooth((t - 3) / 9)), t, 0.15f, 1, 0.25f, 12, 2, 0.6f);
    }
    private static void sever(MagicMesh m, float t, float dur, float len) {
        float left = 1 - smooth((t - dur + 5) / 5);
        float a = mix(1.5f, -1.7f, ease((t - 0.3f) / 3.6f)), here = span(t, -0.5f, 0.3f, 4.5f, 6);
        if (here > 0.3f) { float c = cos(a), s = sin(a); scythe(m, 1.45f + 0.35f * c, -0.62f, 0.55f * s, 0.55f * c, 0.35f, 0.75f * s, -s, 0.1f, c, 0.024f); }
        stroke(m, 0.9f, -0.45f, 0, 1, 0, 0, 0, 0.55f, 0.83f, 1.9f, 1.4f, -1.4f, 0.9f, clamp((t - 0.6f) / 2.6f), 1 - smooth((t - 3) / 4));
        float e = t - 2.2f; if (e <= 0) return; float x = Math.min(len, 2.4f + 2.1f * e);
        stroke(m, x - 1.9f, -0.35f, 0, 1, 0, 0, 0, 0.66f, 0.75f, 2.0f, 1.25f, -1.25f, 1.3f, 1, left); stroke(m, x - 2.8f, -0.42f, 0, 1, 0, 0, 0, 0.66f, 0.75f, 1.8f, 1.1f, -1.1f, 0.85f, 1, left * 0.7f); m.light(x, -0.35f, 0, 1.4f, WARM, 0.45f * left);
        for (int i = 0; i < 4; i++) { float at = 3 + i * len / 4.6f, since = e - (at - 2.4f) / 2.1f; if (since <= 0) continue; float z = (i % 2 == 0 ? 0.9f : -0.9f); cracks(m, at, z * 0.3f, 0.75f, i * 1.7f, left, i); for (int k = 0; k < 2; k++) lick(m, at + 0.3f * k, G, z * (0.5f + 0.4f * k), 0.9f * (1 - smooth((since - 4) / 6)), t, i * 3 + k, left);
            spirit(m, at, -0.6f + 0.22f * since, z, 0.028f, -PI / 2, -0.3f, 0, t, i, left * smooth(since)); }
    }
    private static void vortex(MagicMesh m, float t, float dur, float r) {
        float open = ease(t / 8), left = 1 - smooth((t - dur + 10) / 10), spin = t * 0.11f;
        pool(m, 0, 0, r * 1.05f * open, left, 1); circle(m, 0, G + 0.03f, 0, r * open, -t * 0.02f, HOT, left);
        for (int a = 0; a < 5; a++) { for (int k = 0; k <= 9; k++) { float f = k / 9f, g = a * TAU / 5 + spin + f * 3.6f, d = r * open * (1 - 0.88f * f); to(cos(g) * d, G + 0.12f + 0.5f * f * f, sin(g) * d, (0.08f + 0.26f * sin(PI * f)) * left, left * clear(m, cos(g) * d, G + 0.4f, sin(g) * d, 0.9f)); } tube(m, 6, t, 0.14f, 2, 0.35f, a, 0.5f, 0.3f); }
        for (int k = 0; k <= 6; k++) { float f = k / 6f; to(0.25f * sin(f * 5 - spin * 3), G + 3.2f * f * open, 0.25f * cos(f * 5 - spin * 3), (0.45f - 0.38f * f) * open, left * clear(m, 0, G + 1, 0, 1.4f) * (1 - 0.5f * f)); } tube(m, 8, t, -0.16f, 3, 0.4f, 9, 0.55f, 0.35f);
        for (int i = 0; i < 4; i++) { float g = i * TAU / 4 + spin * 0.9f + 0.4f, d = r * (0.62f + 0.12f * sin(t * 0.13f + i * 2)) * open; spirit(m, cos(g) * d, G + 1.25f + 0.3f * sin(t * 0.2f + i), sin(g) * d, 0.042f, -g, 0.45f, 0.8f, t, i, left * smooth((t - 3 - i) / 4)); }
        float beat = t % 20; wall(m, 0, 0, r * (1 - 0.85f * ease(beat / 9)), 0.75f * (1 - smooth((beat - 5) / 5)), t, 0.15f, left * (1 - smooth((beat - 6) / 4)), -0.3f, 20, 3, 0.55f);
        embers(m, 0, G, 0, r * 0.8f, 2.4f, t, 26, 0.05f, 21, left);
    }
    private static void release(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 9) / 9), R = 0.8f + (r - 0.8f) * ease(t / 11);
        wall(m, 0, 0, R, 1.5f * (1 - 0.6f * smooth((t - 9) / 14)), t, 0.18f, left * 0.95f, 0.5f, 34, 2, 0.6f); wall(m, 0, 0, R * 0.55f, 0.5f, t, 0.15f, left * (1 - smooth((t - 6) / 8)), 0.3f, 22, 7, 0.55f);
        circle(m, 0, G + 0.03f, 0, R, t * 0.04f, HOT, left * (1 - smooth((t - 14) / 10))); pool(m, 0, 0, R * 0.9f, left * 0.8f, 1);
        for (int i = 0; i < 9; i++) { float g = i * TAU / 9 + 0.35f, d = r * (0.34f + 0.5f * rnd(i, 4)), e = t - 2 - d * 0.9f; if (e <= 0) continue; cracks(m, cos(g) * d, sin(g) * d, 0.8f, g, left, i);
            spirit(m, cos(g) * d, G + 0.5f + 3.0f * ease(e / 20) * (0.7f + 0.5f * rnd(i, 6)), sin(g) * d, 0.045f, PI / 2 - g, -0.25f, 0, t, i, left * smooth(e / 2)); for (int k = 0; k < 2; k++) lick(m, cos(g) * d + 0.2f * k, G, sin(g) * d - 0.2f * k, 1.4f * (1 - smooth((e - 5) / 9)), t, i * 2 + k, left); }
        embers(m, 0, G, 0, R, 3.2f, t, 30, 0.06f, 31, left);
    }
    private static void mantle(MagicMesh m, float t, float dur) {
        float in = ease(t / 8), left = 1 - smooth((t - dur + 9) / 9); boolean me = own(m, 0, 0); float rest = me ? smooth((t - 20) / 9) : 0, go = me ? smooth((t - dur + 9) / 8) : 0, X = me ? 3.3f + 5 * go : 0, W = me ? 2.5f + 0.75f * rest + 1.5f * go : 1, sz = 0.052f * (1 - 0.4f * rest), dim = 1 - 0.5f * rest * (1 - go);      // his own eyes see the two spirits ahead at both sides, not behind his back; after a second they draw back to the edges, small and pale, and at the end they sweep off ahead
        for (int s = -1; s < 2; s += 2) { float y = G + 0.5f + 1.25f * in + 0.07f * sin(t * 0.3f + s); spirit(m, X - 0.55f, y, s * 0.85f * W, sz, PI / 2 - s * 0.35f, 0.25f, in, t, 3 + s, left * in * dim);
            for (int k = 0; k <= 5; k++) { float f = k / 5f; to(X - 0.6f + 0.15f * f, mix(G + 0.05f, y - 0.5f, f), s * W * mix(0.25f, 0.85f, f), (0.10f + 0.10f * f) * (1 - 0.4f * rest), left * in * dim); } tube(m, 6, t, -0.12f, 2, 0.6f, 4 + s, 0.55f, 0.25f); }
        circle(m, 0, G + 2.45f + 0.04f * sin(t * 0.2f), 0, 0.55f * in, t * 0.08f, PALE, left); circle(m, 0, G + 0.03f, 0, 1.3f * in, -t * 0.05f, HOT, left);
        for (int i = 0; i < 9; i++) { float g = PI * 0.42f + i * PI * 1.16f / 8; lick(m, cos(g) * 0.75f, G, sin(g) * 0.75f, (0.7f + 0.5f * rnd(i, 2)) * in, t, i, left); }
        wall(m, 0, 0, (0.5f + 1.6f * ease(t / 6)) * (me ? 1.5f : 1), 0.6f * (me ? 1.5f : 1) * (1 - smooth((t - 3) / 8)), t, 0.15f, 1 - smooth((t - 4) / 8), 0.3f, 14, 3, 0.55f); embers(m, 0, G, 0, 0.9f, 2.4f, t, 14, 0.035f, 41, left);
    }
    private static void wisps(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 8) / 8); circle(m, 0, G + 0.03f, 0, 2.5f * ease(t / 6), t * 0.05f, HOT, left);
        for (int i = 0; i < 3; i++) { float g = i * TAU / 3, x = cos(g) * 2.2f, z = sin(g) * 2.2f, up = ease(t / 14); cracks(m, x, z, 0.8f, g, left, i); pool(m, x, z, 0.9f * ease(t / 4), left, i);
            for (int k = 0; k <= 8; k++) { float f = k / 8f * up, a = f * 7 + t * 0.35f + i; to(x + cos(a) * 0.45f * (1 - f), G + 0.05f + 1.6f * f, z + sin(a) * 0.45f * (1 - f), 0.17f * (1 - 0.6f * f), left * clear(m, x, G + 0.8f, z, 0.8f) * (1 - smooth((t - 14) / 10))); } tube(m, 6, t, -0.15f, 2, 0.5f, i, 0.55f, 0.25f);
            for (int k = 0; k < 3; k++) lick(m, x + 0.3f * cos(g + k * 2.1f), G, z + 0.3f * sin(g + k * 2.1f), 1.0f * (1 - smooth((t - 8) / 12)), t, i * 3 + k, left);
            float born = t - 12; if (born > 0) { wall(m, x, z, 0.2f + 0.9f * ease(born / 8), 0.4f * (1 - smooth((born - 3) / 7)), t, 0.15f, 1 - smooth((born - 4) / 8), 0.3f, 10, i, 0.55f); sparks(m, x, G + 1.6f, z, born, 14, 9, 0.9f, 0.6f, 0.05f, i); } }
        embers(m, 0, G, 0, 2.4f, 2.0f, t, 16, 0.04f, 51, left);
    }
    private static void shackle(MagicMesh m, float t, float dur, float len) {
        kindle(m, t, dur - 6, 0.3f); float grow = ease(t / 4), left = 1 - smooth((t - dur + 4) / 4), x = 0.9f + (len - 0.9f) * grow;
        chain(m, 0.9f, -0.42f, 0.34f, Math.max(1.1f, x), 0, 0, 0.055f, 1, 0.25f * (1 - grow), left); if (t < 6) spirit(m, x, 0, 0, 0.032f, PI / 2, 0.35f, 1, t, 2, 1 - smooth((t - 4) / 2));
        for (int i = 0; i < 2; i++) { for (int k = 0; k <= 9; k++) { float f = k / 9f, a = f * len * 1.4f - t * 0.7f + i * PI; to(mix(0.9f, x, f), mix(-0.42f, 0, f) + 0.22f * sin(a), mix(0.34f, 0, f) + 0.22f * cos(a), 0.045f, left * clear(m, mix(0.9f, x, f), 0, 0, 0.9f)); } tube(m, 5, t, 0.2f, 1, 0.5f, i, 0.7f, 0.1f); }
    }
    private static void stream(MagicMesh m, float t, float dur, float len) {
        float left = 1 - smooth((t - dur + 4) / 4);
        for (int i = 0; i < 3; i++) { float x = len * clamp((t - i * 1.4f) / (dur - 4)); if (x <= 0.3f || x >= len - 0.4f) continue; float a = i * 2.1f + t * 0.5f, y = 0.45f * sin(PI * x / len) * sin(a), z = 0.6f * sin(PI * x / len) * cos(a);
            trail(m, x, y, z, Math.min(1.8f, x), 0.11f, t, i, left * clear(m, x, y, z, 1.0f)); if (clear(m, x, y, z, 1.2f) > 0.5f) { bit(m, x, y, z, 0.11f, 0.11f, t * 0.4f, 330, 336, 8, 8, WHITE); m.light(x, y, z, 0.4f, HOT, 0.6f * left); } }
    }
    private static void bound(MagicMesh m, float t, float dur, float r) {
        float in = ease(t / 5), left = 1 - smooth((t - dur + 8) / 8), R = Math.max(1.3f, r * 1.25f);
        circle(m, 0, G + 0.03f, 0, R * in, t * 0.04f, HOT, left); pool(m, 0, 0, R * 1.1f * in, left, 2);
        for (int i = 0; i < 3; i++) { float g = i * TAU / 3 + 0.5f, x = cos(g) * R, z = sin(g) * R; cracks(m, x, z, 0.55f, g, left, i); for (int k = 0; k < 2; k++) lick(m, x + 0.15f * k, G, z - 0.15f * k, 0.8f, t, i * 2 + k, left); chain(m, x, G + 0.05f, z, cos(g + PI * 0.75f) * 0.33f, G + 0.9f + 0.2f * i, sin(g + PI * 0.75f) * 0.33f, 0.045f, in, 0.12f * (1 - in) - 0.02f, left); }
        for (int k = 0; k < 2; k++) for (int i = 0; i <= 10; i++) { float a = i * TAU / 10 + (k == 0 ? t * 0.12f : -t * 0.1f); to(cos(a) * 0.45f, G + 0.7f + 0.55f * k + 0.05f * sin(a * 2 + t * 0.2f), sin(a) * 0.45f, 0.05f, left * in); if (i == 10) tube(m, 5, t, 0.2f, 1, 0.7f, k, 0.65f, 0.1f); }
        float beat = t % 20; if (t < 46) { wall(m, 0, 0, 0.3f + 1.3f * ease(beat / 6), 0.55f * (1 - smooth((beat - 2) / 6)), t, 0.15f, 1 - smooth((beat - 3) / 6), 0.3f, 12, 4, 0.55f); torsoWisp(m, beat, left); }
    }
    private static void torsoWisp(MagicMesh m, float e, float left) { if (e > 12) return; spirit(m, 0, G + 1.6f + 0.09f * e, 0, 0.026f, -PI / 2, -0.3f, 0, e, 2, left * (1 - smooth((e - 6) / 6)) * smooth(e / 2)); }
    private static void harvest(MagicMesh m, float t, float dur, float r) {
        float in = ease(t / 10), left = 1 - smooth((t - dur + 14) / 14);
        circle(m, 0, G + 0.03f, 0, r * in, t * 0.012f, HOT, left * (0.5f + 0.5f * (1 - smooth((t - 20) / 20))));
        for (int i = 0; i < 12; i++) { float g = i * TAU / 12 + 0.2f * sin(i * 3.0f), d = r * (0.95f + 0.1f * rnd(i, 3)) * in; cracks(m, cos(g) * d, sin(g) * d, 0.55f, g, left, i); lick(m, cos(g) * d, G, sin(g) * d, (0.55f + 0.5f * rnd(i, 5)) * in, t, i, left); }
        float a = t * 0.07f, y = G + 1.7f + 0.15f * sin(t * 0.12f);
        if (left > 0.4f && t > 3) { float c = cos(a), s = sin(a); float l = clear(m, c * 2.8f, y, s * 2.8f, 1.6f); if (l > 0.9f) scythe(m, c * 2.8f, y, s * 2.8f, c * 0.25f, 0.95f, s * 0.25f, -s, 0, c, 0.055f * in); stroke(m, 0, y + 1.3f, 0, 1, 0, 0, 0, 0, 1, 2.9f, a - 2.0f, a + 0.2f, 0.9f, 1, 0.9f); }
        for (int i = 0; i < 4; i++) { float g = i * TAU / 4 - t * 0.045f; spirit(m, cos(g) * 3.7f, G + 1.0f + 0.2f * sin(t * 0.2f + i * 2), sin(g) * 3.7f, 0.028f, -g, 0.25f, 0.3f, t, i, left * ease(t / 10)); }
        for (int i = 0; i < 7; i++) { float q = frac(t * 0.022f + i / 7f), g = i * 2.4f + q * 2, d = r * (1 - q); float x = cos(g) * d, z = sin(g) * d, h = G + 0.3f + 1.6f * q + 0.8f * sin(PI * q); float l = left * in * smooth(q * 6) * (1 - smooth((q - 0.8f) * 5)) * clear(m, x, h, z, 1.0f);
            if (l > 0.1f) { bit(m, x, h, z, 0.09f, 0.09f, t * 0.3f + i, 330, 336, 8, 8, WHITE); m.light(x, h, z, 0.2f, HOT, 0.45f * l); lick(m, x, h, z, 0.5f, t, i, l); } }
    }
    private static void ascend(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 12) / 12), in = ease(t / 10); circle(m, 0, G + 0.03f, 0, 3.2f * in, t * 0.06f, HOT, left);
        float e = t - 40;
        for (int i = 0; i < 3; i++) { float g = i * TAU / 3, x = cos(g) * 2.2f, z = sin(g) * 2.2f; pool(m, x, z, 1.1f * in, left, i); cracks(m, x, z, e > 0 ? 2.2f : 1.0f, g, left, i);
            if (e < 6) { for (int s = 0; s < 2; s++) { for (int k = 0; k <= 7; k++) { float f = k / 7f * ease(t / 26), a = f * 9 + t * 0.25f + s * PI; to(x + cos(a) * (0.75f - 0.55f * f), G + 0.05f + 3.6f * f, z + sin(a) * (0.75f - 0.55f * f), (own(m, 0, 0) ? 0.14f : 0.26f) * (1 - 0.6f * f), clear(m, x, G + 1.5f, z, 1.0f) * (1 - smooth(e / 6))); } tube(m, 5, t, -0.18f, 1, 0.5f, i + s, 0.45f, 0.45f); }
                for (int k = 0; k < 1; k++) { float q = frac(t * 0.035f + k * 0.5f + i * 0.33f); spirit(m, x + 0.4f * cos(q * 9), G + 0.4f + 3.0f * q, z + 0.4f * sin(q * 9), 0.025f, -g - PI / 2, -0.3f, 0.2f, t, k + i, smooth(q * 4) * (1 - q) * in); } }
            if (e >= 0) { wall(m, x, z, 0.35f + 0.55f * ease(e / 8), (own(m, 0, 0) ? 2.6f : 4.6f) * (1 - smooth((e - 6) / 14)), t, 0.22f, (1 - smooth((e - 8) / 14)) * clear(m, x, G + 1.5f, z, 1.0f), 0.15f, 12, i, 0.5f); wall(m, x, z, 0.4f + 4.0f * ease(e / 10), 0.7f * (1 - smooth((e - 4) / 12)), t, 0.18f, 1 - smooth((e - 6) / 12), 0.5f, 14, i + 3, 0.6f); sparks(m, x, G + 1, z, e, 22, 12, 3.5f, 1.8f, 0.07f, i); } }
        if (e >= 0) { spirit(m, 0, G + 3.0f + 4.5f * ease(e / 28), 0, 0.10f, PI / 2 + e * 0.03f, -0.2f, 0, t, 1, left * smooth(e / 3)); for (int k = 0; k <= 7; k++) { float f = k / 7f; to(0.2f * sin(f * 6 - t * 0.3f), G + f * (2.0f + 4.0f * ease(e / 28)), 0.2f * cos(f * 6 - t * 0.3f), 0.5f - 0.3f * f, left * clear(m, 0, G + 1, 0, 1.6f) * (0.4f + 0.6f * f)); } tube(m, 8, t, -0.15f, 3, 0.35f, 6, 0.55f, 0.3f); }
        embers(m, 0, G, 0, 3.0f, 4.0f, t, 24, 0.055f, 61, left);
    }
    private static void chill(MagicMesh m, float t, float dur, float len) {
        float left = 1 - smooth((t - dur + 5) / 5), out = ease(t / 5);
        for (int i = 0; i < 4; i++) { float side = (i - 1.5f) * 0.5f, f = clamp(out - 0.08f * (i % 2)), x = 1.2f + (len - 1.2f) * f * (0.85f + 0.2f * rnd(i, 3)), z = side * (0.5f + 1.3f * f), y = -0.55f + 0.18f * sin(i * 2.1f + t * 0.4f);
            float grasp = 0.75f * smooth((t - 4) / 3); PaintFigure.bend(1, grasp, 0, 0); PaintFigure.bend(2, grasp * 1.1f, 0, 0); PaintFigure.bend(3, grasp * 1.1f, 0, 0); PaintFigure.bend(4, grasp, 0, 0);
            fig(m, HAND, x, y, z, 0.022f, PI / 2 + side * 0.4f, 0, left * clear(m, x, y, z, 0.9f));
            for (int k = 0; k <= 6; k++) { float g = k / 6f; to(mix(0.9f, x - 0.15f, g), mix(-0.5f, y, g) + 0.12f * sin(g * 6 - t + i), mix(0.3f, z, g) + 0.1f * cos(g * 5 - t + i), 0.03f + 0.07f * g, left * g * clear(m, mix(0.9f, x, g), y, mix(0.3f, z, g), 0.9f)); } tube(m, 5, t, 0.25f, 1, 0.6f, i, 0.55f, 0.2f);
            cracks(m, x * 0.8f, z * 0.8f, 0.7f * f, i * 1.3f, left, i); }
        for (int i = 0; i < 10; i++) { float q = clamp((t - i * 0.25f) / 9), x = 1.6f + (len - 1) * q * (0.5f + 0.6f * rnd(i, 7)), z = (rnd(i, 8) - 0.5f) * 3.2f * q; m.sprite(SMOKE, false, x, -0.95f + 0.4f * rnd(i, 9), z, 0.25f + 0.35f * q, i * 1.7f, alpha(ICE, 0.75f * (1 - 0.5f * q) * left));
            cube(m, x + 0.2f, -0.4f - 0.6f * q * rnd(i, 10), z * 0.8f, 0.04f * left, i + t * 0.3f, t * 0.2f, ICE, PALE); }
    }
    private static void drain(MagicMesh m, float t, float dur, float len) {
        kindle(m, t, 3, 0.25f); float x = 1.7f + 1.6f * t; if (x > len) return; float left = 1 - smooth((t - dur + 4) / 4), in = smooth(t / 3), y = -0.45f * (1 - in), z = 0.35f * (1 - in);
        trail(m, x - 0.25f, y, z, Math.min(2.6f, x - 0.9f), 0.16f, t, 6, left); spirit(m, x, y, z, 0.030f + 0.022f * smooth(t / 5), PI / 2, 0.5f, 0.55f + 0.35f * sin(t * 1.3f), t, 7, left);
        for (int i = 0; i < 2; i++) { for (int k = 0; k <= 7; k++) { float f = k / 7f, g = f * 6 - t * 0.9f + i * PI, xx = x - Math.min(2.4f, x - 0.9f) * (1 - f); to(xx, y + 0.42f * sin(g) * (1 - 0.5f * f), z + 0.42f * cos(g) * (1 - 0.5f * f), 0.04f, left * clear(m, xx, y, z, 0.8f)); } tube(m, 4, t, 0.2f, 1, 0.7f, i + 2, 0.7f, 0.1f); }
    }
    /** +x is where the caster looks: the soul bites, and what it takes flows back. */
    private static void drainHit(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 5) / 5), shut = ease(t / 4);
        for (int s = -1; s < 2; s += 2) { PaintFigure.bend(1, 0.6f * shut, 0, 0); PaintFigure.bend(4, 0.6f * shut, 0, 0); fig(m, HAND, 0.1f, 0.15f, s * (1.2f - 0.75f * shut), 0.026f, s > 0 ? PI : 0, 0, left * (1 - smooth((t - 9) / 5))); }
        spirit(m, 0.8f - 0.7f * shut, 0.9f, 0, 0.042f, -PI / 2, 0.45f, shut, t, 3, left * (1 - smooth((t - 5) / 6)));
        wall(m, 0, 0, 0.3f + 1.0f * ease(t / 6), 0.6f * (1 - smooth((t - 3) / 9)), t, 0.15f, 1 - smooth((t - 6) / 8), 0.3f, 12, 3, 0.55f); cracks(m, 0, 0, 1.1f * shut, 2.0f, left, 3);
        for (int i = 0; i < 4; i++) { float e = t - 4 - i * 1.5f; if (e <= 0 || e > 12) continue; float q = e / 12, x = -4.5f * q, y = 0.2f + 1.1f * sin(PI * q) * (0.5f + 0.3f * (i % 2)), z = (i - 1.5f) * 0.6f * sin(PI * q);
            for (int k = 0; k <= 5; k++) { float f = k / 5f, p = Math.max(0, q - 0.3f * (1 - f)); to(-4.5f * p, 0.2f + 1.1f * sin(PI * p) * (0.5f + 0.3f * (i % 2)), (i - 1.5f) * 0.6f * sin(PI * p), 0.09f * f + 0.01f, f * left); } tube(m, 5, t, 0.2f, 1, 0.6f, i, 0.65f, 0.1f);
            bit(m, x, y, z, 0.1f, 0.1f, t * 0.4f, 330, 336, 8, 8, WHITE); m.light(x, y, z, 0.35f, HOT, 0.6f * left); }
        sparks(m, 0, 0.2f, 0, t, 14, 10, 1.4f, 0.9f, 0.05f, 9);
    }
    private static void ward(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 8) / 8); circle(m, 0, G + 0.03f, 0, 2.9f * ease(t / 6), t * 0.02f, HOT, left);
        for (int i = 0; i < 6; i++) { float g = i * TAU / 6 + 0.52f + 0.25f * ease(t / dur), up = ease((t - i * 0.7f) / 7), x = cos(g) * 2.4f, z = sin(g) * 2.4f, y = G - 1.3f * (1 - up) - 1.4f * smooth((t - dur + 9) / 9) + 0.12f * up; if (up <= 0) continue;
            float l = clear(m, x, G + 1, z, 1.3f); if (l > 0.3f) rise(m, SHIELD, x, y, z, 0.048f, PI / 2 - g, l); cracks(m, x, z, 0.65f * up, g, left, i);
            if (t < 12) { lick(m, x, G, z, 1.6f * (1 - smooth((t - 4) / 8)), t, i, left); sparks(m, x, G, z, t - i * 0.7f, 10, 5, 0.6f, 0.8f, 0.04f, i); }
            float a = g + TAU / 6; for (int k = 0; k <= 6; k++) { float f = k / 6f, h = mix(g, a, f); to(cos(h) * 2.4f, G + 0.9f + 0.18f * sin(PI * f), sin(h) * 2.4f, 0.035f, left * smooth((t - 6) / 4) * clear(m, cos(h) * 2.4f, G + 0.9f, sin(h) * 2.4f, 1.0f)); } tube(m, 4, t, 0.2f, 1, 0.8f, i, 0.65f, 0.1f); }
        embers(m, 0, G, 0, 2.4f, 1.8f, t, 14, 0.035f, 71, left);
    }
    private static void mend(MagicMesh m, float t, float dur) {
        float in = ease(t / 8), left = 1 - smooth((t - dur + 9) / 9); circle(m, 0, G + 0.03f, 0, 1.6f * in, t * 0.04f, GOLD, left);
        for (int s = -1; s < 2; s += 2) { PaintFigure.bend(1, -0.35f, 0, 0); PaintFigure.bend(2, -0.4f, 0, 0); PaintFigure.bend(3, -0.4f, 0, 0); PaintFigure.bend(4, -0.35f, 0, 0); float z = s * (1.25f - 0.3f * in), y = G + 0.55f + 0.65f * in + 0.5f * smooth((t - 14) / 24); if (left > 0.4f) fig(m, HOLY, -0.1f, y, z, 0.034f, s > 0 ? PI : 0, -1.35f, in); m.light(0, y, z, 0.5f, GOLD, 0.35f * left * in); }
        for (int i = 0; i < 10; i++) { float e = t - 3 - (i % 5) * 1.6f; if (e <= 0 || e > 16) continue; float q = e / 16, g = i * 2.4f, d = 0.35f + 2.2f * ease(q), x = cos(g) * d, z = sin(g) * d, y = G + 0.6f + (i % 4) * 0.3f + 0.8f * q;
            float l = clear(m, x, y, z, 0.9f); if (q < 0.65f) { if (l > 0.3f) cube(m, x, y, z, 0.085f * (1 - q), g + t * 0.2f, t * 0.15f, MURK, 0xFF6A3A80); } else { lick(m, x, y, z, 0.45f * (1 - q) * 3, t, i, l); sparks(m, x, y, z, (q - 0.65f) * 16, 6, 4, 0.5f, 0.4f, 0.035f, i); } }
        for (int i = 0; i < 2; i++) { for (int k = 0; k <= 12; k++) { float f = k / 12f * ease(t / 18), a = f * 11 + i * PI + t * 0.12f; to(cos(a) * 0.75f, G + 0.1f + 2.3f * f, sin(a) * 0.75f, 0.06f * (1 - 0.5f * f), left * clear(m, cos(a) * 0.75f, G + 0.1f + 2.3f * f, sin(a) * 0.75f, 0.9f)); } tube(m, 4, t, -0.15f, 1, 0.7f, i, 0.65f, 0.1f); }
        float out = t - 14; if (out > 0) wall(m, 0, 0, 0.8f + 7 * ease(out / 14), 0.4f, t, 0.15f, (1 - smooth(out / 14)) * 0.9f, 0.3f, 30, 2, 0.55f); embers(m, 0, G, 0, 1.3f, 2.8f, t, 20, 0.04f, 81, left);
    }
    private static void imprint(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 10) / 10), down = smooth(t / 6), lift = smooth((t - 16) / 14), y = G + 3.7f - 1.1f * down * down + 0.9f * lift;
        circle(m, 0, G + 2.15f + 1.2f * (1 - down), 0, 0.75f, t * 0.1f, GOLD, left); float e = t - 6; circle(m, 0, G + 0.03f, 0, 0.5f + 1.3f * ease(Math.max(0, e) / 6), -t * 0.04f, GOLD, left * smooth(e + 1));
        if (left > 0.4f) { PaintFigure.bend(1, 0.3f, 0, 0); PaintFigure.bend(2, 0.3f, 0, 0); PaintFigure.bend(3, 0.3f, 0, 0); PaintFigure.bend(4, 0.3f, 0, 0); fig(m, HOLY, -0.8f, y, 0, 0.066f, PI / 2, 0.55f, smooth(t / 2)); }
        m.light(0, y, 0, 1.1f, GOLD, 0.45f * left);
        if (e > 0) { wall(m, 0, 0, 0.3f + 1.6f * ease(e / 8), 0.6f * (1 - smooth((e - 3) / 9)), t, 0.15f, 1 - smooth((e - 5) / 9), 0.4f, 16, 3, 0.6f); cracks(m, 0, 0, 1.4f, 0.7f, left, 1); sparks(m, 0, G + 2, 0, e, 16, 12, 1.5f, 0.3f, 0.05f, 3); }
        for (int i = 0; i < 4; i++) { float g = i * TAU / 4 + t * 0.09f, x = cos(g) * 0.95f, z = sin(g) * 0.95f; PaintFigure.bend(1, 0, 0, 0.35f * sin(t * 0.8f + i)); PaintFigure.bend(2, 0, 0, -0.35f * sin(t * 0.8f + i)); float l = left * down * clear(m, x, G + 1.9f, z, 0.9f); if (l > 0.4f) fig(m, BOOK, x, G + 1.9f + 0.12f * sin(t * 0.3f + i), z, 0.016f, -g - PI / 2, 0.5f, l); }
        embers(m, 0, G, 0, 1.0f, 2.6f, t, 10, 0.035f, 91, left);
    }
    private static void towers(MagicMesh m, float t, float dur, float r) {
        r = Math.max(5, r); float left = 1 - smooth((t - dur + 10) / 10), up = ease(t / 14), sink = smooth((t - dur + 14) / 14); circle(m, 0, G + 0.03f, 0, r * ease(t / 8), t * 0.015f, HOT, left); circle(m, 0, G + 0.04f, 0, r * 0.4f * ease(t / 8), -t * 0.04f, GOLD, left);
        float e = t - 20;
        for (int i = 0; i < 4; i++) { float g = i * TAU / 4 + 0.8f, x = cos(g) * r, z = sin(g) * r, top = G + 3.0f * up - 3.0f * sink; cracks(m, x, z, 1.3f * up, g, left, i); if (t < 16) { ringDust(m, x, z, 0.9f, t, 16, 8, i); clods(m, x, z, t, 20, 4, 0.5f, 1.0f, 0.9f, 0.09f, i); }
            if (clear(m, x, G + 1.5f, z, 1.5f) > 0.5f) rise(m, TOWERF, x, G - 3.0f * (1 - up) - 3.0f * sink, z, 0.052f, PI / 2 - g, 1);
            float a = g + t * 0.06f; if (i < m.some(4, 1)) fig(m, BOOK, x + 0.5f * cos(a * 3), top + 0.7f + 0.15f * sin(t * 0.3f + i), z + 0.5f * sin(a * 3), 0.022f, a, 0.4f, left * up * clear(m, x, top + 0.7f, z, 1.2f));
            float flow = clamp((t - 11) / 8); if (flow > 0 && left > 0.1f) { for (int k = 0; k <= 7; k++) { float f = k / 7f * flow, xx = x * (1 - f), zz = z * (1 - f), yy = mix(top + 0.3f, G + 3.6f, f) + 1.0f * sin(PI * f); to(xx, yy, zz, 0.09f + 0.06f * sin(PI * f), (1 - smooth((e - 8) / 10)) * clear(m, xx, yy, zz, 0.9f)); } tube(m, 4, t, 0.22f, 1, 0.35f, i, 0.6f, 0.18f); } }
        if (t > 14 && e < 3) { spirit(m, 0, G + 3.6f, 0, 0.05f * smooth((t - 14) / 6), PI / 2 + t * 0.15f, 0, 0, t, 2, 1 - smooth(e / 3)); }
        if (e >= 0) { blast(m, 0, G + 3.4f, 0, 2.2f, e, 14, 5, 5, false); wall(m, 0, 0, 0.6f + (r - 0.6f) * ease(e / 10), 1.3f * (1 - smooth((e - 4) / 14)), t, 0.18f, 1 - smooth((e - 8) / 14), 0.5f, 15, 4, 0.6f);
            for (int i = 0; i < 3; i++) { float g = i * TAU / 3, d = r * 0.55f, q = e / 22; if (q < 1 && i < m.some(3, 1)) spirit(m, cos(g) * d * (1 - 0.6f * q), G + 1.0f + 3.0f * q, sin(g) * d * (1 - 0.6f * q), 0.032f, PI / 2 - g, -0.3f, 0, t, i, (1 - q) * smooth(e / 2)); } }
        embers(m, 0, G, 0, r, 3.5f, t, 18, 0.06f, 101, left);
    }
    private static void reaper(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 22) / 22), gather = smooth((t - 10) / 120), e = t - 181, up = ease((t - 60) / 90) - 0.85f * smooth((t - dur + 30) / 30);
        circle(m, 0, G + 0.03f, 0, 7.0f * ease(t / 60), t * 0.008f, HOT, left); circle(m, 0, G + 0.05f, 0, 3.0f * ease((t - 20) / 40), -t * 0.02f, PALE, left);
        for (int i = 0; i < 16; i++) { float g = i * 2.4f, d = 4 + 13 * rnd(i, 3), born = 20 + i * 8, x = cos(g) * d, z = sin(g) * d; if (t < born) continue; float o = ease((t - born) / 14); pool(m, x, z, 1.8f * o, left, i); cracks(m, x, z, 1.1f * o, g, left, i);
            for (int k = 0; k < 2; k++) lick(m, x + 0.4f * k, G, z - 0.3f * k, (1.0f + rnd(i, 4)) * o, t, i * 2 + k, left);
            if (i < 10) { float pull = e < 0 ? 0 : ease((e - (d / 17) * 30) / 16); spirit(m, x * (1 - 0.3f * gather), G + 0.3f + 1.4f * o + 0.3f * sin(t * 0.1f + i) + 4.0f * pull, z * (1 - 0.3f * gather), 0.05f, -g - PI / 2, -0.25f * pull, 1 - pull, t, i, o * left * (1 - smooth((pull - 0.5f) * 2))); } }
        if (t > 60 && up > 0.02f) { float bx = -3.6f - (own(m, 0, 0) ? 1.5f : 0), y = G - 6.5f * (1 - up);
            PaintFigure.bend(1, -0.5f, -0.2f, 0); PaintFigure.bend(2, -0.5f, 0.2f, 0); rise(m, SPIRIT, bx, y + 1.0f * up, 0, 0.19f, PI / 2, left); m.light(bx, y + 5.6f, 0, 2.6f, COLD, 0.55f * left);
            pool(m, bx, 0, 3.5f, left, 2); for (int i = 0; i < 10; i++) { float g = i * TAU / 10; lick(m, bx + 1.6f * cos(g), G, 1.6f * sin(g), 2.2f * up, t, i, left * clear(m, bx + 1.6f * cos(g), G + 1, 1.6f * sin(g), 1.5f)); }
            float n = e < 0 ? 0 : Math.min(2, (int) (e / 20)), since = e - n * 20, sweep = e < 0 ? -1.3f * smooth((t - 150) / 25) : mix(-1.3f, 1.3f, ease(since / 6)) * (n % 2 == 0 ? 1 : -1);
            float c = cos(sweep), s = sin(sweep), lean = e < 0 ? 0.1f : 0.1f + 0.7f * ease(since / 5); if (left > 0.4f) scythe(m, bx + 1.4f + 1.4f * c, y + 4.2f, 2.2f * s, c * lean, 1 - 0.6f * lean, s * lean, c, -0.15f, s, 0.10f); }
        if (e >= 0) for (int n = 0; n < 3; n++) { float since = e - n * 20; if (since < 0 || since > 24) continue; float R = 4 + 14 * ease(since / 12), fade = 1 - smooth((since - 9) / 12), a = n % 2 == 0 ? -1.5f : 1.5f;
            stroke(m, -3.0f, G + 1.9f - 0.3f * n, 0, 1, 0, 0, 0, 0.06f, 1, R, a, -a, 4.5f + n, clamp(since / 5), fade * left); stroke(m, -3.0f, G + 1.6f - 0.3f * n, 0, 1, 0, 0, 0, 0.06f, 1, R * 0.8f, a, -a, 2.2f, clamp((since - 1) / 5), fade * left * 0.7f);
            wall(m, 0, 0, 2 + 16 * ease(since / 14), 1.4f * (1 - smooth((since - 6) / 14)), t, 0.18f, fade * left, 0.6f, 34, n, 0.6f); sparks(m, 0, G + 1, 0, since, 22, 18, 9, 2.5f, 0.12f, n); }
        embers(m, 0, G, 0, 13, 5, t, 40, 0.09f, 111, left * smooth(t / 40));
    }
}
