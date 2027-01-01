package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Demon Fire Magic: the devil's fire that burns everything, shadow and light too. Black as ink inside, and it glows only where it eats: a thin violet and pink edge round every tongue. It crawls, bites and holds on; what it leaves is soot with cracks that still glow. */
final class DemonFireSpells extends MagicArt {
    private static final String[] PAGES = {"demon_fire_strike", "black_flame_bullets", "soul_scorch", "ignition_blast", "black_flame_pillar", "hellfire_wave", "flame_step", "flame_body",
        "black_flame_twister", "black_flame_veil", "demon_fire_apocalypse", "cinder_rebirth", "cinder_lash", "soul_brand", "inferno_gate", "ultimate_demonfire"};
    private static final int STRIKE = 0, BULLETS = 1, SCORCH = 2, IGNITION = 3, PILLAR = 4, WAVE = 5, STEP = 6, BODY = 7, TWISTER = 8, VEIL = 9, APOCALYPSE = 10, REBIRTH = 11, LASH = 12, BRAND = 13, GATE = 14, ULTIMATE = 15;
    private static final int COLD = 0xFF5A1CB0, WARM = 0xFFB040FF, HOT = 0xFFFF62FA, PALE = 0xFFFFA6FF;
    private static final float W0 = 384, W1 = 336;
    @Override String[] pages() { return PAGES; }
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) { G = spell == WAVE ? -0.9f : spell == STEP ? -1 : -1.5f; switch (spell) { case STRIKE -> lance(m, t, dur, len); case BULLETS -> bullet(m, t, dur, len); case SCORCH -> thread(m, t, dur, len); case IGNITION -> fuse(m, t, dur, len); case WAVE -> wave(m, t, dur, len); case STEP -> step(m, t, dur, len); case LASH -> lash(m, t, dur, len); case BRAND -> iron(m, t, dur, len);  default -> { return false; } } return true; }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) { G = 0.02f; switch (spell) { case PILLAR -> pillar(m, t, dur, r); case STEP -> footprint(m, t, dur, r); case BODY -> body(m, t, dur, r); case TWISTER -> twister(m, t, dur, r); case VEIL -> { veil(m, t, dur, r); OwnEye.calm(m, t, dur); } case APOCALYPSE -> abyss(m, t, dur, r); case REBIRTH -> cinders(m, t, dur, r); case GATE -> gate(m, t, dur, r); case ULTIMATE -> throne(m, t, dur, r); default -> { return false; } } return true; }
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) { G = -0.97f; if (p < (spell == BULLETS ? 0.38f : 0.5f)) { still(m, t, dur); return true; } switch (spell) { case STRIKE -> pierced(m, t, dur, p); case BULLETS -> spat(m, t, dur, p); case SCORCH -> seized(m, t, dur, p); case IGNITION -> ignite(m, t, dur, p); case BODY -> kindle(m, t, dur); case APOCALYPSE -> fall(m, t, dur, p); case REBIRTH -> wings(m, t, dur, p); case BRAND -> branded(m, t, dur, p); default -> { return false; } } return true; }
    @Override float blow(int spell, float dur) { return switch (spell) { case PILLAR -> 18; case REBIRTH -> 1; case ULTIMATE -> dur > 175 ? 171 : -1; default -> -1; }; }
    static final int WHITE = 0xFFFFFFFF, DUST = 0xFF8E7F70, MUD = 0xFF5A4238, SOIL = 0xFF6B4A32, TURF = 0xFF5C8A3A;
    static final float TAU = 6.2832f, PI = 3.1416f;
    static final int KIT = picture("magic_kit_demon_fire");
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
    private static final PaintFigure CLAW = new PaintFigure("demon_fire_claw", KIT), DOOR = new PaintFigure("demon_fire_gate", KIT), THRONE = new PaintFigure("demon_fire_throne", KIT);
    /** The hand that throws it: for a moment a sleeve of black fire, low at the right. */
    private static void sleeve(MagicMesh m, float t, float hold, float size) {
        float left = span(t, -0.5f, 0.6f, hold, hold + 5); if (left <= 0.03f) return; for (int k = 0; k < 5; k++) { float f = k / 4f; to(HX - 0.55f + 0.75f * f, HY - 0.16f + 0.13f * f, HZ + 0.10f - 0.08f * f, size * (0.10f + 0.10f * sin(PI * f)) , left * (0.95f - 0.6f * f * f)); } tube(m, 6, t, 0.12f, 1, 0.9f, 3, 0.22f, 0.12f);
        embers(m, HX, HY - 0.05f, HZ, 0.18f, 0.7f, t, 6, 0.028f, 60, left);
    }
    /** The burn that goes on by itself, once a second: a few tongues on the body, no more. */
    private static void still(MagicMesh m, float t, float dur) { float left = span(t, 0, 2, dur * 0.45f, dur); for (int i = 0; i < 6; i++) { float a = i * 2.4f, y = -0.6f + 0.24f * i; lick(m, cos(a) * 0.32f, y, sin(a) * 0.32f, 0.55f + 0.25f * rnd(i, 5), t, i, left * smooth((t - i * 0.5f) / 2)); } embers(m, 0, -0.6f, 0, 0.4f, 1.8f, t, 6, 0.045f, 61, left); }

    // ------------------------------------------------------------------ Demon Flame Strike: a lance that does not stop
    private static void lance(MagicMesh m, float t, float dur, float len) {
        float end = 1 - smooth((t - 13.5f) / 2.5f), x = 0.9f + 1.6f * t, born = ease(t / 1.6f), long_ = Math.min(5.4f, 0.8f + 1.7f * t); if (x > len + 6) return;
        float hy = HY * (1 - smooth(t / 3)), hz = HZ * (1 - smooth(t / 3));
        for (int k = 0; k <= 8; k++) { float f = k / 8f; to(Math.max(0.8f, x - long_ * (1 - f)), hy + 0.05f * sin(k + t) * (1 - f), hz + 0.05f * sin(k * 1.7f + t * 1.3f) * (1 - f), born * (0.45f + 0.55f * smooth((x - 2) / 6)) * (f > 0.99f ? 0 : 0.34f * (float) Math.pow(Math.sin(PI * (0.12f + 0.84f * f)), 0.8)), end * (0.18f + 0.82f * smooth(f * 1.5f))); } tube(m, 7, t, 0.20f, 2, 0.42f, 1, 0.20f, 0.10f);
        for (int s = 0; s < 2; s++) { for (int k = 0; k <= 9; k++) { float f = k / 9f, a = s * PI + f * 7.5f - t * 1.1f, X = x - 0.7f - long_ * 0.95f * (1 - f), r = born * (0.24f + 0.52f * (1 - f)) * (0.15f + 0.85f * smooth((X - 1.5f) / 5)); to(Math.max(0.9f, X), hy + sin(a) * r, hz + cos(a) * r, 0.085f * born * (0.4f + 1.1f * sin(PI * f)), end * (0.15f + 0.85f * f)); } tube(m, 4, t, 0.18f, 1, 0.5f, s + 5, 0.26f, 0); }
        m.light(x - 0.3f, hy, hz, 1.1f * born, WARM, 0.55f * end); sparks(m, x - 1.2f, hy, hz, frac(t * 0.2f) * 6, 6, 9, 1.3f, 0.7f, 0.07f * end, 7 + (int) (t * 0.2f));
        for (int i = 0; i < 9; i++) { float X = 1.8f + 2.3f * i, e = t - (X - 0.9f) / 1.6f; if (e < 0 || X > len) continue; float live = span(e, 0, 1.4f, 4, 10); lick(m, X, G, (i % 2 == 0 ? 0.16f : -0.16f), 0.75f - 0.03f * i, t, i, live); lick(m, X + 0.5f, G, (i % 2 == 0 ? -0.28f : 0.24f), 0.45f, t, i + 9, live); }
    }
    private static void pierced(MagicMesh m, float t, float dur, float p) {
        soot(m, 0, 0, 1.3f * ease(t / 3), 0.9f * (1 - smooth((t - dur + 7) / 7)), 1); blast(m, 0, 0.1f, 0, 1.85f, t + 0.6f, dur * 0.7f, 7, 3, false); clods(m, 0, 0, t, dur, 7, 0.3f, 1.8f, 1.2f, 0.13f, 4); sparks(m, 0, 0.2f, 0, t, 12, 16, 2.4f, 1.1f, 0.09f, 9); ringDust(m, 0, 0, 1.5f, t, 11, 7, 3); for (int i = 0; i < 6; i++) { float a = i * 1.05f; lick(m, cos(a) * 0.75f, G, sin(a) * 0.75f, 0.8f, t, i, span(t, 2 + i * 0.4f, 5, dur - 8, dur - 1)); }
    }

    // ------------------------------------------------------------------ Black Flame Bullets: a spat ember, a small thing with teeth
    private static void bullet(MagicMesh m, float t, float dur, float len) {
        float x = 0.8f + 1.5f * t, end = 1 - smooth((t - dur + 2) / 2), born = ease(t / 1.2f), k0 = 1 - smooth(t / 3), y = HY * k0, z = HZ * k0; sleeve(m, t, 1.5f, 0.8f); if (x > len + 2) return; float long_ = Math.min(2.2f, 0.5f + t);
        for (int k = 0; k <= 5; k++) { float f = k / 5f; to(x - long_ * (1 - f), y + 0.10f * (1 - f) * sin(t * 1.4f + k * 1.3f), z + 0.10f * (1 - f) * cos(t * 1.4f + k * 1.3f), born * (f > 0.99f ? 0.03f : 0.05f + 0.20f * smooth(f * 1.2f)), end * (0.2f + 0.8f * f)); } tube(m, 6, t, 0.22f, 1, 0.8f, 2, 0.17f, 0.16f);
        m.light(x - 0.1f, y, z, 0.6f * born, WARM, 0.5f * end); for (int i = 0; i < 5; i++) { float q = frac(t * 0.21f + i * 0.2f); ember(m, x - 0.5f - 1.8f * q, y + 0.16f * sin(i * 2.1f) - 0.5f * q * q, z + 0.16f * cos(i * 2.1f), 0.055f * (1 - q) * end); }
    }
    private static void spat(MagicMesh m, float t, float dur, float p) { blast(m, 0, 0, 0, 1.25f, t + 0.5f, 11, 6, 12, false); sparks(m, 0, 0, 0, t, 11, 12, 1.4f, 0.7f, 0.08f, 13); for (int i = 0; i < 4; i++) { float a = i * 1.6f + 0.4f; lick(m, cos(a) * 0.3f, -0.55f + 0.3f * i, sin(a) * 0.3f, 0.6f, t, i, span(t, 1, 4, dur - 6, dur)); } }

    // ------------------------------------------------------------------ Soul Scorch: a thread that finds the soul, and the claw that comes out of it
    private static void thread(MagicMesh m, float t, float dur, float len) {
        float out = len * ease(t / 2.2f), left = 1 - smooth((t - dur + 6) / 6), eaten = len * smooth((t - dur + 7) / 7);
        for (int s = 0; s < 3; s++) { for (int k = 0; k <= 14; k++) { float f = k / 14f, x = mix(Math.max(0.2f, eaten), out, f), g = clamp(x / len), swell = (float) Math.sin(PI * g), a = g * 9 + s * 2.1f - t * 0.7f, r = (0.05f + 0.16f * swell) * (s == 0 ? 0.3f : 1); to(x + (HX - 0.2f) * (1 - g) * 0.5f, HY * (1 - g) + sin(a) * r - 0.12f * swell, HZ * (1 - g) + cos(a) * r, (s == 0 ? 0.10f : 0.05f) * (1 + 0.3f * sin(x * 3 - t * 1.4f)), left * (s == 0 ? 1 : 0.72f)); } tube(m, s == 0 ? 6 : 4, t, 0.24f, 1, 0.6f, s, s == 0 ? 0.12f : 0.34f, 0.10f); }
        for (int i = 0; i < 7; i++) { float q = 1 - frac(t * 0.11f + i / 7f), x = len * q; if (x > out || x < eaten) continue; m.sprite(SOFT, true, x, HY * (1 - q) - 0.1f, HZ * (1 - q), 0.20f, 0, alpha(PALE, 0.8f * left)); ember(m, x, HY * (1 - q) - 0.1f, HZ * (1 - q), 0.06f * left); }
    }
    private static void seized(MagicMesh m, float t, float dur, float p) {
        float come = ease((t - 0.5f) / 4), close = smooth((t - 3) / 3), end = smooth((t - dur + 9) / 9), pull = smooth((t - 6) / 12), left = 1 - end; soot(m, 0.35f, 0, 0.95f * come, left, 2);
        // the claw stands up behind the foe out of a gate of fire and shuts over the chest
        float bx = 1.02f, by = mix(-1.9f, 0.05f, come) - 2.2f * end * end; for (int f = 0; f < 3; f++) { PaintFigure.bend(1 + f * 2, mix(-0.35f, 0.62f, close), 0, (1 - f) * 0.10f); PaintFigure.bend(2 + f * 2, mix(-0.1f, 0.85f, close), 0, 0); } PaintFigure.bend(7, mix(-0.3f, 0.5f, close), 0, 0);
        place(m, CLAW, bx, by, 0, 0, 0, 1, -0.17f * close, 0.985f, 0, 0.062f, 1, 1); for (int i = 0; i < 3; i++) { float a = i * 2.1f; for (int k = 0; k < 5; k++) { float f = k / 4f; to(bx + cos(a + f * 2) * 0.42f, G + (by + 0.5f - G) * f, sin(a + f * 2) * 0.42f, 0.20f * (1.2f - f), come * left * (1 - 0.7f * f)); } tube(m, 5, t, 0.09f, 1, 0.55f, i, 0.22f, 0.12f); }
        // the soul: a pale lick that is drawn out of the chest upwards and burns from below
        float y = 0.1f + 1.55f * pull; for (int k = 0; k <= 7; k++) { float f = k / 7f; to(0.05f + 0.10f * sin(t * 0.4f + f * 4) * f, mix(0.05f, y + 0.55f, f), 0.10f * cos(t * 0.35f + f * 3) * f, 0.17f * (float) Math.pow(Math.sin(PI * (0.06f + 0.90f * f)), 0.7) * smooth((t - 4) / 4), clamp(1.15f - smooth((t - 15) / 11) * 1.3f * (1.2f - f))); } int was = m.quads(); tube(m, 6, t, 0.05f, 1, 0.5f, 6, 9, 0.10f); for (int c = was * 4; c < m.quads() * 4; c++) m.col[c] = m.col[c] & 0xFF000000 | blend(m.col[c], PALE, 0.55f) & 0xFFFFFF;
        m.light(0, y, 0, 0.9f, HOT, 0.5f * span(t, 4, 8, dur - 12, dur - 4)); embers(m, 0, 0, 0, 0.5f, 2.2f, t, 10, 0.055f, 21, left); sparks(m, 0, 0.1f, 0, t - 5.5f, 9, 12, 1.5f, 0.8f, 0.08f, 23); clods(m, 0.7f, 0, t, dur, 6, 0.3f, 1.0f, 0.9f, 0.12f, 24);
    }

    // ------------------------------------------------------------------ Ignition Blast: a black sun on a burning cord
    private static void fuse(MagicMesh m, float t, float dur, float len) {
        float x = 1.0f + 1.3f * t, end = 1 - smooth((t - dur + 1.5f) / 1.5f), born = ease(t / 2.4f), k0 = 1 - smooth(t / 4), y = HY * k0, z = HZ * k0, spark = mix(0, 1, smooth(t / dur)), r = 0.40f * born * (1 + 0.08f * sin(t * 1.9f));
        for (int k = 0; k <= 6; k++) { float g = PI * k / 6; to(x - cos(g) * r, y, z, Math.max(0.02f, sin(g) * r), end * 0.98f); } tube(m, 8, t, 0.10f, 2, 0.7f, 2, 0.12f, 0.05f); m.halo(x, y, z, 0.6f, 1.25f * born, alpha(WARM, 0.75f * end));
        for (int s = 0; s < 3; s++) { float a = s * 2.1f + t * 0.5f; for (int k = 0; k < 5; k++) { float f = k / 4f; to(x - 0.15f - 1.3f * f, y + sin(a + f * 2.4f) * (0.34f + 0.12f * f) * born, z + cos(a + f * 2.4f) * (0.34f + 0.12f * f) * born, 0.13f * born * (1.1f - f), end * (1 - 0.8f * f)); } tube(m, 4, t, 0.16f, 1, 0.5f, s, 0.25f, 0.1f); }
        for (int k = 0; k <= 16; k++) { float f = mix(spark, 1, k / 16f), X = mix(HX, x - 0.35f, f), sag = -0.45f * sin(PI * f) + 0.08f * sin(f * 14 + t * 0.3f); m.point(X, mix(HY, y, f) + sag, mix(HZ, z, f) + 0.10f * sin(f * 9 + t * 0.2f), 0.030f, alpha(0xFF08040E, end)); } m.ribbon(SOFT, false, 1, 0);
        float X = mix(HX, x - 0.35f, spark), Y = mix(HY, y, spark) - 0.45f * sin(PI * spark) + 0.08f * sin(spark * 14 + t * 0.3f), Z = mix(HZ, z, spark) + 0.10f * sin(spark * 9 + t * 0.2f); m.light(X, Y, Z, 0.45f, HOT, end); ember(m, X, Y, Z, 0.09f * end); for (int i = 0; i < 6; i++) { float q = frac(t * 0.3f + i / 6f), a = i * 2.3f + (int) (t * 0.3f + i / 6f); ember(m, X + cos(a) * 0.35f * q - 0.3f * q, Y + 0.25f * sin(a) * q - 0.3f * q * q, Z + sin(a * 1.7f) * 0.35f * q, 0.045f * (1 - q) * end); }
    }
    private static void ignite(MagicMesh m, float t, float dur, float p) {
        float R = 3.8f * p / 1.54f, e = t - 1.2f; if (e < 0) { m.light(0, 0, 0, 1.6f * (1 - t / 1.2f), HOT, 1); for (int i = 0; i < 10; i++) { float a = i * 0.63f, d = 2.2f * (1 - t / 1.3f); ember(m, cos(a) * d, 0.5f * sin(i * 2.2f) * d, sin(a) * d, 0.07f); } return; }
        soot(m, 0, 0, R * 0.95f * ease(e / 4), 1 - smooth((t - dur + 6) / 6), 1); blast(m, 0, -0.5f, 0, R * 0.80f, e + 0.8f, 15, 9, 5, true); wall(m, 0, 0, R * ease(e / 6), 1.5f * (1 - 0.6f * e / dur), t, 0.10f, 1 - smooth((e - 5) / 12), 0.5f, 22, 2, 0.24f);
        clods(m, 0, 0, e, dur - 1.2f, 14, 0.5f, R * 1.1f, 2.6f, 0.20f, 6); sparks(m, 0, 0.3f, 0, e, 16, 26, R * 1.3f, 2.2f, 0.13f, 8); ringDust(m, 0, 0, R * 1.15f, e, 14, 12, 7); m.light(0, 0.3f, 0, R * 1.1f, WARM, 1 - smooth(e / 5));
    }
    // ------------------------------------------------------------------ Pillar of Black Flame: the ground goes black first, then it stands up
    private static void pillar(MagicMesh m, float t, float dur, float r) {
        float mark = ease(t / 9), e = t - 18, gone = smooth((t - dur + 5) / 5); soot(m, 0, 0, r * 1.18f * mark, 1 - gone, 1); if (e < 0) { float q = mark * (0.75f + 0.25f * sin(t * 1.3f)); wall(m, 0, 0, r * (1.05f - 0.12f * mid(t, 10, 18)), 0.45f + 0.45f * mid(t, 6, 18), t, 0.09f, 0.95f * mark, -0.25f, 20, 1, 0.20f);
            for (int i = 0; i < 14; i++) { float k = frac(t * 0.055f + i / 14f), a = i * 2.4f + k * 1.6f, d = r * 1.1f * (1 - k * k); ember(m, cos(a) * d, G + 0.10f + 0.5f * k, sin(a) * d, 0.075f * q * smooth(k * 5)); } m.light(0, 0.2f, 0, r * 0.55f * mid(t, 8, 18), HOT, 0.6f * q); return; }
        float up = 9 * ease(e / 3.2f), end = dur - 18, eat = smooth((e - end * 0.50f) / (end * 0.48f)), wide = 1 + 0.45f * (1 - smooth(e / 4));
        for (int k = 0; k <= 9; k++) { float f = k / 9f, w = r * (0.62f + 0.42f * (float) Math.pow(1 - f, 3) + 0.10f * f + 0.10f * sin(f * 9 - t * 0.9f)) * wide * (f > 0.99f ? 0.45f : 1) * (1 - 0.35f * eat); to(0.22f * sin(f * 5 - t * 0.35f) * f, G + up * f, 0.22f * cos(f * 4 - t * 0.3f) * f, w, 0.99f * clamp(1.24f - 1.02f * f * f - 1.7f * eat * (1.25f - f * 0.6f))); } tube(m, 14, t, 0.26f, 4, 0.30f, 1, 0.20f, 0.10f);
        for (int s = 0; s < 7; s++) { float q = frac(e * 0.055f + s * 0.37f), y0 = up * (0.05f + 0.72f * q), l = 2.6f + 1.4f * rnd(s, 5), a0 = s * 2.4f - t * 0.10f, on = smooth(q * 6) * smooth((1 - q) * 4); for (int k = 0; k < 7; k++) { float f = k / 6f, a = a0 - 1.1f * f, d = r * (0.62f + 0.62f * f * f) * wide; to(cos(a) * d, G + y0 + l * f, sin(a) * d, 0.46f * (float) Math.pow(1.02f - f, 0.8), on * (1 - 1.3f * eat) * (1 - 0.65f * f)); } tube(m, 6, t, 0.22f, 1, 0.42f, s + 3, 0.22f, 0.20f); }
        wall(m, 0, 0, r * (0.95f + 0.45f * ease(e / 7)), 1.5f * (1 - smooth(e / 14)) + 0.5f, t, 0.10f, 1 - eat, 0.5f, 22, 4, 0.22f); clods(m, 0, 0, e, end, 14, r * 0.7f, 2.4f, 3.2f, 0.20f, 5); ringDust(m, 0, 0, r * 1.5f, e, 14, 12, 6); sparks(m, 0, 1, 0, e, 16, 20, r * 1.7f, 2.8f, 0.12f, 7); embers(m, 0, 0.3f, 0, r * 1.3f, 7, t, 26, 0.10f, 31, (1 - gone) * smooth(e / 3)); m.light(0, 0.4f, 0, r * 1.4f, WARM, 0.8f * (1 - smooth(e / 8)));
    }

    // ------------------------------------------------------------------ Hellfire Wave: a breaker of fire that rolls over the field
    private static void wave(MagicMesh m, float t, float dur, float len) {
        float reach = Math.min(16, len), front = Math.min(reach, 0.8f + 1.35f * t), down = smooth((t - 12.5f) / 5.5f), born = smooth(t / 6), high = (0.35f + 2.05f * born) * (1 - 0.75f * down);
        if (down < 1) for (int i = 0; i < 9; i++) { float f = i / 8f, b = f * 1.12f, X = front - 2.3f * (1 - f) * (1 - f) + 0.95f * smooth((b - 0.45f) / 0.65f) * born, Y = high * (f < 0.72f ? (float) Math.sin(PI / 2 * f / 0.72f) : 1 - 0.32f * (f - 0.72f) / 0.28f);
            for (int k = 0; k <= 12; k++) { float z = -1 + k / 6f, side = 1 - 0.42f * z * z, bump = 1 + 0.10f * sin(z * 5 + t * 0.5f) + 0.05f * sin(z * 9 - t * 0.7f); knot(X - 0.75f * z * z + 0.18f * sin(z * 5 + t * 0.4f) * f, G + 0.03f + Y * side * bump, z * (1.7f + 0.25f * f), k / 12f * 3, t * 0.20f - f * 1.5f, (1 - down) * (f < 0.4f ? 0.80f + 0.42f * f : f < 0.62f ? 0.97f : 0.97f - 2.35f * (f - 0.62f)) * (1 - 0.55f * z * z * z * z)); } } burn(m, 13, 0.18f);
        for (int s = 0; s < 9 && down < 1; s++) { float z = -1.7f + 0.42f * s + 0.15f * sin(t * 0.6f + s), h = high * (1.0f - 0.13f * z * z), l = 0.7f + 0.7f * rnd(s, 8) + 0.25f * sin(t * 0.8f + s * 2); for (int k = 0; k < 6; k++) { float f = k / 5f; to(front - 0.75f - 0.20f * z * z + (0.55f + 0.55f * l) * f, G + h * (0.70f + 0.16f * f) + l * f * (1.05f - 0.95f * f), z + 0.22f * sin(f * 4 + t * 0.5f + s) * f, 0.27f * (1.08f - f), (1 - down) * (0.98f - 0.6f * f)); } tube(m, 5, t, 0.24f, 1, 0.6f, s, 0.24f, 0.12f); }
        for (int s = 0; s < 4; s++) { float x = 1.9f + 3.9f * s, e = (front - x) / 1.35f; if (e < 0) continue; soot(m, x, 0.5f * sin(s * 2.4f), (1.8f + 0.7f * rnd(s, 2)) * ease(e / 3), 1 - smooth((t - dur + 4) / 4), s); for (int i = 0; i < 6; i++) { float a = i * 2.4f + s; lick(m, x + 1.6f * (rnd(i, s) - 0.5f) * 2, G, 1.6f * cos(a), 0.9f * (0.6f + 0.6f * rnd(i, s + 9)), t, i + s, span(e, 0.6f, 3, 6 + 3 * rnd(i, 3), 13)); } }
        clods(m, front, 0, frac(t / 3) * 3 + 1, 7, 6, 0.4f, 1.4f, 1.1f * (1 - down), 0.15f, 3 + (int) (t / 3)); embers(m, front - 1.6f, G + 0.3f, 0, 2.0f, 2.8f, t, 18, 0.085f, 41, 1 - down); m.light(front + 0.2f, G + 0.6f * high, 0, 1.6f, WARM, 0.5f * (1 - down) * born);
    }

    // ------------------------------------------------------------------ Flame Step: what stands there burns away, and the fire has already gone
    private static void step(MagicMesh m, float t, float dur, float len) {
        boolean mine = m.eye(0) * m.eye(0) + m.eye(2) * m.eye(2) < 1; float go = ease(t / 3), left = 1 - smooth((t - 3) / 8), head = len * go, tail = len * smooth((t - 2) / 7);
        for (int k = 0; k <= 6; k++) { float f = k / 6f; to(0.12f * sin(f * 5 + t * 0.5f) * f - 0.10f * f, G + 1.95f * f + 0.25f * smooth(t / 9) * f, 0.10f * sin(f * 4 - t * 0.6f), 0.34f * (f < 0.2f ? 0.75f + f : f > 0.8f ? 0.72f * (1.9f - f) : 1) * (f > 0.99f ? 0.2f : 1), left * clamp(1.25f - 0.8f * f * smooth(t / 5)) - 0.05f); } if (mine) n = 0; tube(m, 9, t, 0.16f, 2, 0.6f, 1, 0.16f, 0.12f);
        for (int s = 0; s < 4; s++) { float z = -0.45f + 0.30f * s; for (int k = 0; k <= 9; k++) { float f = k / 9f, x = mix(tail, head, f); to(x, G + 0.18f + 0.22f * (s % 2) + 0.16f * sin(x * 1.6f + s * 2 - t) , z + 0.18f * sin(x * 1.1f + s), 0.20f * (float) Math.sin(PI * (0.08f + 0.86f * f)) * (mine ? 0.8f : 1.15f), (1 - smooth((t - 9) / 6)) * (0.35f + 0.6f * f)); } tube(m, 5, t, 0.28f, 1, 0.42f, s, 0.24f, 0.10f); }
        float e = t - 2.6f; if (e > 0) { for (int s = -1; s < 2; s += 2) for (int j = 0; j < 3; j++) { float open = ease(e / 3), a = 0.5f + 0.42f * j, l = (2.1f - 0.45f * j) * open; for (int k = 0; k < 6; k++) { float f = k / 5f; to(len - 0.35f - l * f * 0.75f, G + 1.0f + l * f * sin(a) * 0.75f - 0.3f * f * f, s * (0.28f + l * f * 0.62f), 0.22f * (1.08f - f), (1 - smooth((e - 3) / 6)) * (1 - 0.6f * f)); } tube(m, 5, t, 0.22f, 1, 0.55f, j, 0.24f, 0.1f); } blast(m, len, G + 0.2f, 0, 1.1f, e, 8, 0, 4, true); clods(m, len, 0, e, dur - 2.6f, 7, 0.3f, 1.3f, 0.9f, 0.13f, 2); ringDust(m, len, 0, 1.2f, e, 9, 6, 3); }
        { float a = t + 0.9f, far = 2.6f + 3.4f * ease(a / 6); blast(m, len + 3.3f, G + 0.15f, 0, 1.55f, a, 11, 7, 6, true); soot(m, len + 3.3f, 0, 1.7f * ease(a / 4), 1 - smooth((t - dur + 5) / 5), 3);      // the fire he came in runs on ahead of him and bursts
            for (int i = 0; i < 14; i++) { int s = i % 2 * 2 - 1; float X = 2.2f + 0.42f * i; if (X > far + 0.6f) continue; lick(m, len + X, G, s * (0.55f + 0.17f * X + 0.12f * (i % 3)), 1.15f - 0.045f * i, t, i, span(a - (X - 2.2f) * 0.8f, -0.5f, 1.2f, 7, 14)); } sparks(m, len + 3.3f, G + 0.5f, 0, a, 13, 16, 2.6f, 1.4f, 0.10f, 14); }
        soot(m, 0, 0, 0.8f * go, 1 - smooth((t - dur + 4) / 4), 2); if (!mine) embers(m, 0, G + 0.2f, 0, 0.5f, 2.6f, t, 14, 0.07f, 5, left); sparks(m, head, G + 0.5f, 0, t - 2, 9, 12, 1.8f, 0.8f, 0.08f, 8);
    }
    private static void footprint(MagicMesh m, float t, float dur, float r) {
        float left = span(t, 0, 3, dur - 14, dur); soot(m, 0, 0, r * 0.95f * ease(t / 4), left, 1); for (int i = 0; i < 9; i++) { float a = i * 2.4f, d = r * 0.75f * (float) Math.sqrt((i + 0.4f) / 9); lick(m, cos(a) * d, G, sin(a) * d, (0.95f - 0.40f * d / r) * (0.7f + 0.5f * rnd(i, 4)), t, i, left * smooth((t - i * 0.4f) / 3)); } embers(m, 0, 0.1f, 0, r * 0.7f, 1.3f, t, 8, 0.055f, 7, left);
    }

    // ------------------------------------------------------------------ Flame Body: the body gives way to flame
    private static void kindle(MagicMesh m, float t, float dur) {
        boolean mine = own(m, 0, 0); float left = 1 - smooth((t - 9) / 12); wall(m, 0, 0, 0.7f + 1.9f * ease(t / 9), (mine ? 0.7f : 1.5f) * (1 - 0.5f * t / dur), t, 0.12f, left, 0.4f, 18, 1, 0.22f); ringDust(m, 0, 0, 2.2f, t, 12, 9, 2); soot(m, 0, 0, 1.3f * ease(t / 5), 1 - smooth((t - dur + 6) / 6), 3); sparks(m, 0, 0, 0, t, 14, 18, 2.6f, 1.5f, 0.09f, 4); if (mine) return;
        for (int s = 0; s < 4; s++) { for (int k = 0; k <= 8; k++) { float f = k / 8f, a = s * PI / 2 + f * 5 - t * 0.45f, d = 0.62f - 0.22f * f + 0.25f * smooth(t / 12); to(cos(a) * d, G + 2.5f * f * ease(t / 6), sin(a) * d, 0.17f * (1.1f - f), left * (1 - 0.6f * f)); } tube(m, 5, t, 0.22f, 1, 0.55f, s, 0.23f, 0.12f); }
    }
    private static void body(MagicMesh m, float t, float dur, float r) {
        boolean mine = own(m, 0, 0); float left = span(t, 0, 8, dur - 12, dur), y1 = mine ? 0.85f : 2.05f; wall(m, 0, 0, r * 0.98f, 0.42f, t, 0.07f, left * 0.86f, 0.10f, 26, 2, 0.26f);
        for (int i = 0; i < 9; i++) { float a = i * 2.4f + t * 0.012f, d = r * (0.45f + 0.45f * rnd(i, 3)); lick(m, cos(a) * d, G, sin(a) * d, 0.55f + 0.35f * rnd(i, 5), t, i, left * smooth(sin(t * 0.06f + i * 1.7f) + 0.6f)); }
        for (int s = 0; s < 3; s++) { for (int k = 0; k <= 8; k++) { float f = k / 8f, a = s * 2.1f + f * 3.6f - t * 0.24f, d = 0.66f - 0.20f * f * f + 0.05f * sin(t * 0.3f + s); to(cos(a) * d, G + 0.05f + y1 * f, sin(a) * d, (mine ? 0.09f : 0.15f) * (float) Math.sin(PI * (0.15f + 0.80f * f)) + 0.01f, left * (0.92f - 0.62f * f)); } tube(m, 5, t, 0.16f, 1, 0.6f, s, 0.24f, 0.12f); }
        if (!mine) { for (int j = 0; j < 5; j++) { float a = j * 1.256f + 0.3f, x = cos(a) * 0.26f, z = sin(a) * 0.26f, h = 0.55f + 0.3f * rnd(j, 2) + 0.12f * sin(t * 0.5f + j * 2); for (int k = 0; k < 4; k++) { float f = k / 3f; to(x * (1 + 0.5f * f) + 0.08f * sin(t * 0.4f + j + f * 3) * f, G + 1.30f + 0.12f * j + h * f, z * (1 + 0.5f * f), 0.11f * (1.1f - f), left * (0.9f - 0.6f * f)); } tube(m, 4, t, 0.16f, 1, 0.8f, j, 0.24f, 0); } }
        embers(m, 0, 0.2f, 0, mine ? r * 0.9f : 0.8f, mine ? 0.8f : 2.7f, t, 16, 0.06f, 9, left);
    }
    // ------------------------------------------------------------------ Black Flame Twister
    private static void twister(MagicMesh m, float t, float dur, float r) {
        float up = ease(t / 10), end = smooth((t - dur + 14) / 14), left = 1 - end, H = 8.2f * up * (1 + 0.15f * end); soot(m, 0, 0, r * 0.62f * up, left, 1);
        for (int k = 0; k <= 11; k++) { float f = k / 11f; to(sway(f, t, 0), G + H * f, sway(f, t, 1), funnel(f, r) * (0.5f + 0.5f * up), left * (0.80f - 0.42f * f * f)); } tube(m, 14, t, 0.17f, 5, 0.24f, 1, 0.20f, 0.10f);
        for (int s = 0; s < 4; s++) { for (int k = 0; k <= 13; k++) { float f = k / 13f, a = s * PI / 2 + f * 8.5f - t * 0.50f, d = funnel(f, r) * 1.22f + 0.22f; to(sway(f, t, 0) + cos(a) * d, G + 0.1f + (H + 0.6f) * f, sway(f, t, 1) + sin(a) * d, (0.16f + 0.26f * f) * (f > 0.93f ? 0.35f : 1), left * (0.96f - 0.50f * f)); } tube(m, 5, t, 0.20f, 1, 0.40f, s + 2, 0.24f, 0.12f); }
        for (int s = 0; s < 3; s++) { for (int k = 0; k <= 9; k++) { float f = k / 9f, a = s * 2.1f + f * 2.3f - t * 0.16f, d = r * (0.95f - 0.75f * f); to(cos(a) * d, G + 0.14f + 0.25f * f * f, sin(a) * d, 0.20f * (float) Math.sin(PI * (0.05f + 0.9f * f)) + 0.02f, left * up * (0.35f + 0.6f * f)); } tube(m, 5, t, -0.18f, 1, 0.42f, s, 0.24f, 0.12f); }
        for (int i = 0, k = m.some(22, 12); i < k; i++) { float q = frac(t * (0.010f + 0.008f * rnd(i, 1)) + rnd(i, 2)), a = i * 2.4f - t * (0.42f - 0.16f * q), d = funnel(q, r) * 1.35f + 0.5f + 0.9f * (1 - smooth(q * 4)) * r * 0.4f, s = (0.10f + 0.14f * rnd(i, 3)) * smooth(q * 7) * smooth((1 - q) * 6) * left * up; cube(m, sway(q, t, 0) + cos(a) * d, G + 0.2f + H * q * 0.9f, sway(q, t, 1) + sin(a) * d, s, t * 0.3f + i, t * 0.2f, SOIL, i % 2 == 0 ? TURF : SOIL); }
        wall(m, 0, 0, 1.15f, 0.9f, t, 0.12f, left * up, 0.45f, 16, 3, 0.22f); embers(m, 0, 0.3f, 0, r * 0.75f, 7, t, 26, 0.10f, 11, left * up); for (int i = 0; i < 9; i++) { float q = frac(t * 0.06f + i / 9f), a = i * 2.4f - t * 0.2f, d = r * (1 - 0.7f * q); dust(m, cos(a) * d, G + 0.25f, sin(a) * d, 0.5f + 0.4f * q, i, 0.5f * left * up * (float) Math.sin(PI * q)); }
    }
    private static float funnel(float f, float r) { return 0.42f + r * 0.44f * (float) Math.pow(f, 1.5); }
    private static float sway(float f, float t, int axis) { return f * (axis == 0 ? 0.75f * sin(t * 0.13f + f * 2.6f) : 0.75f * cos(t * 0.11f + f * 2.2f)) - (axis == 0 ? 0 : 0.75f * f * f); }

    // ------------------------------------------------------------------ Veil of Black Flame: a wall no spell climbs
    private static void veil(MagicMesh m, float t, float dur, float r) {
        boolean mine = own(m, 0, 0); float left = span(t, 0, 7, dur - 14, dur), h = (mine ? 1.05f : 2.5f) * ease(t / 9) * (0.6f + 0.4f * left); wall(m, 0, 0, r, h, t, 0.115f, left * 0.98f, -0.25f, 30, 1, 0.17f); wall(m, 0, 0, r * 1.09f, h * 0.55f, t, 0.085f, left * 0.92f, 0.35f, 26, 4, 0.24f);
        if (!mine) for (int s = 0; s < 7; s++) { float a = s * TAU / 7 + t * 0.02f, H = h * (1.15f + 0.35f * sin(t * 0.21f + s * 2.3f)); for (int k = 0; k < 6; k++) { float f = k / 5f; to(cos(a + 0.5f * f) * (r - 0.35f * f), G + H * f, sin(a + 0.5f * f) * (r - 0.35f * f), 0.30f * (1.08f - f), left * (0.95f - 0.62f * f)); } tube(m, 5, t, 0.14f, 1, 0.45f, s, 0.24f, 0.14f); }
        for (int i = 0; i < 10; i++) { float a = i * TAU / 10 + 0.2f; float d = r * (0.94f + 0.12f * rnd(i, 4)); lay(m, cos(a) * d, G + 0.012f + 0.001f * i, sin(a) * d, (1.2f + 0.8f * rnd(i, 3)) * ease(t / 6), a * 3, 256, 384, 96, WHITE, left); } for (int i = 0, k = m.some(24, 12); i < k; i++) { float q = frac(t * (0.02f + 0.02f * rnd(i, 1)) + rnd(i, 2)), a = i * 2.4f + t * 0.03f; ember(m, cos(a) * r, G + (mine ? 1.2f : 3.3f) * q, sin(a) * r, 0.085f * left * (1 - q) * smooth(q * 8)); } ringDust(m, 0, 0, r * 1.15f, t, 12, 12, 5);
    }

    // ------------------------------------------------------------------ Demon Fire Apocalypse: the sky burns through, and what is behind it falls
    private static void abyss(MagicMesh m, float t, float dur, float r) {
        float open = ease(t / 14), end = smooth((t - dur + 16) / 16), left = 1 - end, y = 9.4f; int s = m.some(26, 16);
        for (int i = 0; i < 7; i++) { float f = i / 6f; for (int k = 0; k <= s; k++) { float a = TAU * (k % s) / s, d = r * 0.62f * open * f * (1 + 0.16f * sin(a * 3 + 1) + 0.12f * sin(a * 5 - t * 0.04f) + 0.05f * sin(a * 9)); knot(cos(a - 0.8f * (1 - f)) * d, y + 1.1f * (1 - f) + 0.35f * sin(a * 2 + t * 0.1f) * f, sin(a - 0.8f * (1 - f)) * d, 6f * k / s, t * 0.07f + f * 1.9f, left * (f < 0.6f ? 1 : 1 - 2.0f * (f - 0.6f))); } } burn(m, s + 1, 0.10f);
        for (int j = 0; j < 6; j++) { float a = j * 1.05f + 0.3f - t * 0.012f; for (int k = 0; k < 6; k++) { float f = k / 5f, d = r * 0.60f * open * (0.75f + 0.5f * f); to(cos(a + 0.55f * f) * d, y - 0.15f - 0.9f * f * f, sin(a + 0.55f * f) * d, 0.42f * (1.1f - f), left * open * (0.95f - 0.6f * f)); } tube(m, 5, t, 0.12f, 1, 0.35f, j, 0.24f, 0.14f); }
        soot(m, 0, 0, r * 0.62f * open, left, 0); for (int i = 0; i < 8; i++) { float a = i * PI / 4 + 0.6f * rnd(i, 2), d = r * (0.45f + 0.4f * rnd(i, 5)); soot(m, cos(a) * d, sin(a) * d, r * (0.22f + 0.20f * rnd(i, 7)) * ease((t - 6 - i) / 10), left, i + 1); }
        for (int i = 0, k = m.some(26, 14); i < k; i++) { float a = i * 2.4f, d = r * 0.92f * (float) Math.sqrt((i + 0.5f) / 26); lick(m, cos(a) * d, G, sin(a) * d, 0.9f + 0.8f * rnd(i, 6), t, i, left * smooth((t - 14 - 40 * rnd(i, 7)) / 4)); }
        for (int i = 0, k = m.some(34, 18); i < k; i++) { float q = frac(t * (0.022f + 0.02f * rnd(i, 1)) + rnd(i, 2)), a = i * 2.4f + 0.7f * q, d = r * (0.15f + 0.75f * rnd(i, 3)), Y = y - 0.4f - (y - 0.5f) * q, S = 0.11f * left * open * smooth(q * 6) * smooth((1 - q) * 5); if (i % 3 == 0) bit(m, cos(a) * d, Y, sin(a) * d, S * 1.6f, S * 1.6f, t * 0.2f + i, 342 + 14 * (i / 3 % 3), 336, 12, 12, WHITE); else ember(m, cos(a) * d, Y, sin(a) * d, S); }
    }
    private static void fall(MagicMesh m, float t, float dur, float p) {
        float top = G + 9.6f, head = top - 9.6f * smooth(t / 2.4f), e = t - 2.2f, eat = smooth((t - 9) / 11), up = mix(0, 0.96f, smooth((t - 8) / 12));
        for (int k = 0; k <= 8; k++) { float f = k / 8f; to(0.16f * sin(f * 6 + t * 0.5f), mix(head, top, f), 0.16f * cos(f * 5 + t * 0.4f), (0.62f + 0.22f * f + (e > 0 ? 0.75f * (float) Math.pow(1 - f, 5) : 0.25f * f)) * (e < 0 && k == 0 ? 0.1f : 1), clamp(1.02f - 1.6f * eat * (0.35f + f)) * 0.98f); } tube(m, 8, t, -0.30f, 3, 0.32f, 2, 0.18f, 0.13f);
        if (e < 0) return; soot(m, 0, 0, 2.1f * ease(e / 3), 1 - smooth((t - dur + 5) / 5), 1); blast(m, 0, G + 0.1f, 0, 1.9f, e + 0.6f, 13, 6, 3, true); wall(m, 0, 0, 0.7f + 1.5f * ease(e / 7), 0.9f, t, 0.11f, 1 - smooth((e - 4) / 10), 0.4f, 13, 2, 0.23f); clods(m, 0, 0, e, dur - 2.2f, 9, 0.5f, 2.2f, 2.3f, 0.18f, 4); ringDust(m, 0, 0, 2.4f, e, 12, 8, 6); sparks(m, 0, 0, 0, e, 13, 14, 2.6f, 1.8f, 0.11f, 7);
        for (int i = 0; i < 6; i++) { float a = i * 1.05f + 0.4f; lick(m, cos(a) * 1.1f, G, sin(a) * 1.1f, 1.1f, t, i, span(t, 6, 10, dur - 6, dur)); }
    }

    // ------------------------------------------------------------------ Cinder Rebirth: burnt to a cinder, and out of it two wings
    private static void cinders(MagicMesh m, float t, float dur, float r) {
        boolean mine = own(m, 0, 0); float q = ease(t / 9), left = 1 - smooth((t - dur + 10) / 10); soot(m, 0, 0, r * 0.80f * q, left, 1); wall(m, 0, 0, 0.6f + (r - 0.6f) * q, (mine ? 1.2f : 2.1f) * (1 - 0.55f * mid(t, 0, 16)), t, 0.13f, 1 - smooth((t - 7) / 12), 0.7f, 28, 3, 0.20f); clods(m, 0, 0, t, dur, 16, 1.2f, r * 0.75f, 2.4f, 0.20f, 5); ringDust(m, 0, 0, r * 1.05f, t, 16, 14, 6); sparks(m, 0, 0.8f, 0, t, 18, 26, r * 1.0f, 2.6f, 0.13f, 8);
        for (int i = 0; i < 22; i++) { float a = i * 2.4f, d = r * 0.85f * (float) Math.sqrt((i + 2f) / 24); lick(m, cos(a) * d, G, sin(a) * d, 0.8f + 0.6f * rnd(i, 4), t, i, span(t, 2 + d * 1.2f, 6 + d * 1.2f, dur - 16 + 8 * rnd(i, 5), dur - 1)); } embers(m, 0, 0.2f, 0, r * 0.7f, 3.4f, t, 24, 0.10f, 12, left * smooth(t / 5));
    }
    private static void wings(MagicMesh m, float t, float dur, float p) {
        boolean mine = own(m, 0, 0); float open = ease((t - 5) / 7), shut = 1 - smooth((t - 1) / 7), left = span(t, 3, 7, dur - 12, dur - 1), beat = 0.16f * sin((t - 12) * 0.32f) * smooth((t - 12) / 4);
        if (!mine && shut > 0) { for (int k = 0; k <= 6; k++) { float f = k / 6f; to(0.06f * sin(f * 5 + t), G + 2.2f * f, 0.06f * cos(f * 4 + t), (0.62f - 0.18f * f) * (k == 6 ? 0.2f : 1), shut * (1 - 0.35f * f)); } tube(m, 10, t, 0.20f, 3, 0.5f, 1, 0.18f, 0.14f); }
        for (int s = -1; s < 2; s += 2) for (int j = -1; j < 8; j++) {
            // the arm: up and out to the wrist, then down to the tip; feathers hang from it, longest at the wrist
            int last = j < 0 ? 8 : 6; float g = j / 7f, len = j < 0 ? 0 : (1.25f + 1.55f * (float) Math.sin(PI * (0.18f + 0.62f * g))) * (0.4f + 0.6f * open), hang = mix(-1.45f, mix(-1.62f, -0.30f, g * g), open) + beat * g;
            for (int k = 0; k <= last; k++) { float f = k / (float) last, w = j < 0 ? f : 0.10f + 0.90f * g, out = mix(0.35f, 1, open) * 3.0f * w, high = 0.45f + (2.0f * (float) Math.sin(PI * 0.62f * w) - 0.25f * w) * (0.45f + 0.55f * open) + beat * 1.6f * w, c = hang + 0.35f * f; if (j < 0) to(-0.32f - 0.35f * w, high, s * (0.14f + out), 0.17f * (1.15f - 0.75f * f), left); else to(-0.36f - 0.35f * w - 0.30f * f, high + len * f * sin(c), s * (0.14f + out + len * f * cos(c)), (0.20f + 0.09f * (float) Math.sin(PI * f)) * (f > 0.99f ? 0.1f : 1.05f - 0.45f * f), left * (1 - 0.60f * f * f)); }
            tube(m, 5, t, 0.15f, 1, 0.42f, j + (s > 0 ? 9 : 0), 0.19f, 0.10f); }
        embers(m, -0.6f, G + 0.3f, 0, 2.6f, 3.2f, t, 22, 0.085f, 14, left); if (!mine) m.light(-0.35f, 0.35f, 0, 1.0f, WARM, 0.6f * span(t, 4, 7, 12, 22));
    }

    // ------------------------------------------------------------------ Cinder Lash: one crack across the cone
    private static void lash(MagicMesh m, float t, float dur, float len) {
        float R = 6, hit = 6, left = 1 - smooth((t - 10) / 7);
        if (left > 0) { for (int s = 0; s < 2; s++) { for (int k = 0; k <= 15; k++) { float f = k / 15f, e = t - f * 2.6f - s * 0.8f, a = mix(-1.25f, 0.95f, smooth(e / 5.5f)), out = R * f * (0.30f + 0.70f * smooth(t / 3.5f)) * (s == 0 ? 1 : 0.86f), curl = 0.45f * sin(f * 6 - t * 0.9f + s) * f * (1 - 0.5f * smooth(t / 7)); to(HX + out * cos(a) - 0.2f, HY * (1 - f) + (G + 0.35f) * smooth(f * 1.1f) * 0.75f * smooth(t / 5) + 0.9f * sin(PI * f) * (1 - smooth((t - 2) / 5)) + curl * 0.4f, HZ * (1 - f) + out * sin(a) + curl * cos(a), (s == 0 ? 0.20f : 0.10f) * (0.45f + 0.75f * (float) Math.sin(PI * (0.12f + 0.86f * f))) * smooth(0.3f + f * 4), left * (0.98f - (s == 0 ? 0.25f : 0.5f) * f)); } tube(m, 6, t, 0.22f, 1, 0.42f, s, s == 0 ? 0.17f : 0.28f, 0.12f); } }
        for (int i = 0; i < 17; i++) { float g = i / 16f, a = mix(-0.92f, 0.92f, g), e = t - 2.6f - 5.2f * g, d = R * (i % 3 == 0 ? 0.92f : i % 3 == 1 ? 0.74f : 0.55f); lick(m, d * cos(a), G, d * sin(a), 1.15f * (0.7f + 0.5f * rnd(i, 3)), t, i, span(e, 0, 1.6f, 5, 10)); if (i % 3 == 0) { soot(m, d * 0.9f * cos(a), d * 0.9f * sin(a), 0.95f * smooth(e / 3), 1 - smooth((t - dur + 4) / 4), i / 3); clods(m, d * cos(a), d * sin(a), e, 9, 4, 0.1f, 0.9f, 1.0f, 0.12f, i); } }
        float x = R * cos(0.9f) , z = R * sin(0.9f); sparks(m, x, G + 0.4f, z, t - 8, 9, 14, 1.7f, 1.0f, 0.09f, 6); if (t > 7.6f && t < 11) m.light(x, G + 0.6f, z, 1.0f, HOT, 1 - (t - 7.6f) / 3.4f);
    }

    // ------------------------------------------------------------------ Soul Brand: the iron flies, and the mark stays
    private static void iron(MagicMesh m, float t, float dur, float len) {
        float x = 1.1f + 1.4f * t, end = 1 - smooth((t - dur + 1.5f) / 1.5f), born = ease(t / 3), k0 = 1 - smooth(t / 4), y = HY * k0, z = HZ * k0, r = 0.42f * born * (0.55f + 0.45f * smooth(t / 5));
        for (int k = 0; k <= 10; k++) { float a = TAU * k / 10; to(x + 0.10f * sin(a * 2 + t), y + sin(a + t * 0.35f) * r, z + cos(a + t * 0.35f) * r, 0.105f * born, end * 0.95f); } tube(m, 5, t, 0.12f, 1, 0.8f, 1, 0.24f, 0.10f);
        for (int i = 0; i < 4; i++) { float a = t * 0.35f + i * PI / 2 + 0.78f, h = i < 2 ? 0.85f : 0.6f; for (int k = 0; k < 3; k++) { float f = k / 2f; to(x + 0.55f * f, y + sin(a) * r * (1 - h * f * 0.8f), z + cos(a) * r * (1 - h * f * 0.8f), 0.075f * born * (1.05f - f), end); } tube(m, 4, t, 0.1f, 1, 0.8f, i, 0.30f, 0); }
        for (int s = 0; s < 3; s++) { float a = s * 2.1f - t * 0.5f; for (int k = 0; k < 6; k++) { float f = k / 5f; to(Math.max(0.8f, x - 2.3f * f * born), y + sin(a + f * 2.6f) * r * (1 - 0.45f * f), z + cos(a + f * 2.6f) * r * (1 - 0.45f * f), 0.10f * (1.1f - f), end * (0.9f - 0.65f * f)); } tube(m, 4, t, 0.2f, 1, 0.5f, s, 0.26f, 0.1f); } m.light(x + 0.2f, y, z, 0.6f * born, HOT, 0.6f * end); embers(m, x - 1, y - 0.2f, z, 0.35f, 0.4f, t, 7, 0.05f, 3, end);
    }
    private static void branded(MagicMesh m, float t, float dur, float p) {
        float in = ease(t / 4), left = 1 - smooth((t - dur + 8) / 8), R = 2.9f; lay(m, 0, G + 0.03f, 0, R * (1.12f - 0.12f * in), 0.35f, 0, 256, 128, WHITE, Math.min(1 - smooth((t - dur + 11) / 9), 0.25f + 0.75f * in)); soot(m, 0, 0, R * 1.25f * in, left, 0); wall(m, 0, 0, R * 0.93f, 0.95f * (1 - 0.6f * mid(t, 3, 18)) * in, t, 0.11f, left * (1 - smooth((t - 9) / 13)), -0.2f, 24, 2, 0.22f);
        for (int s = 0; s < 5; s++) { float a = s * TAU / 5 + 0.4f, w = ease((t - 0.5f) / 5), f1 = 1 - smooth((t - 11) / 9); for (int k = 0; k < 8; k++) { float f = k / 7f * w, d = 1.9f * (1 - f * f * 0.86f), g = a + 0.8f * f; to(cos(g) * d, G + 0.05f + 2.15f * (float) Math.sin(PI * 0.62f * f), sin(g) * d, 0.20f * (1.12f - k / 7f), f1 * (1 - 0.45f * k / 7f)); } tube(m, 5, t, 0.16f, 1, 0.5f, s, 0.20f, 0.12f); }
        sparks(m, 0, 0.1f, 0, t, 13, 18, 2.6f, 1.3f, 0.10f, 5); clods(m, 0, 0, t, dur, 9, 0.6f, 2.2f, 1.4f, 0.14f, 6); ringDust(m, 0, 0, 2.9f, t, 12, 10, 7); embers(m, 0, G + 0.2f, 0, 2.3f, 2.2f, t, 18, 0.075f, 9, left); m.light(0, 0.1f, 0, 1.5f, HOT, 1 - smooth(t / 5));
    }

    // ------------------------------------------------------------------ Inferno Gate: it comes out of the ground, and it is open
    private static void gate(MagicMesh m, float t, float dur, float r) {
        float up = smooth(t / 11), down = smooth((t - dur + 13) / 13), size = 0.078f, sink = -6.3f * (1 - up) - 6.3f * down * down, shake = (1 - up) * 0.05f * sin(t * 4.1f), left = 1 - down, h = 44 * size, w = 16 * size, open = smooth((t - 9) / 6) * left;
        soot(m, 0, 0, r * 0.85f * ease(t / 9), 1 - smooth((t - dur + 6) / 6), 1); if (sink > -6.2f) place(m, DOOR, 0, G + sink, shake, 0, 0, 1, 0, 1, 0, size, 1, 1);
        if (open > 0.02f) { for (int i = 0; i < 7; i++) { float f = i / 6f; for (int k = 0; k <= 8; k++) { float q = k / 8f * 2 - 1; knot(-0.05f - 0.22f * sin(f * 5 + t * 0.35f + q * 3) * (1 - q * q), Math.max(G + 0.02f, G + sink + h * f * open), q * w * (f > 0.8f ? 1 - 0.25f * (f - 0.8f) * 5 : 1), 2.4f * k / 8, t * 0.11f - f * 2, open * (0.98f - 0.25f * f)); } } burn(m, 9, 0.12f); m.halo(-0.3f, G + h * 0.5f, 0, 0.7f, 2.3f, alpha(WARM, 0.35f * open)); }
        float pulse = frac(Math.max(0, t - 12) / 20) * 20, live = t > 12 ? left : 0;
        for (int s = 0; s < 6; s++) { float a = PI + (s - 2.5f) * 0.42f, far = r * (0.55f + 0.45f * ease(pulse / 7)); for (int k = 0; k < 8; k++) { float f = k / 7f, d = far * f, z0 = (s - 2.5f) * 0.36f; to(d * cos(a), G + 0.16f + 0.85f * (1 - f) * (1 - f) * 0.9f + 0.10f * sin(d * 2 - t * 0.7f + s), z0 * (1 - f) + d * sin(a), 0.30f * (float) Math.sin(PI * (0.30f + 0.68f * f)), live * (1 - 0.35f * f - 0.35f * smooth((pulse - 9) / 11))); } tube(m, 6, t, 0.20f, 1, 0.42f, s, 0.20f, 0.14f); }
        if (live > 0) wall(m, 0, 0, 0.5f + (r - 0.5f) * ease(pulse / 9), 1.0f * (1 - 0.5f * pulse / 20), t, 0.10f, live * (1 - smooth((pulse - 6) / 10)), 0.35f, 26, 5, 0.23f);
        for (int i = 0; i < 12; i++) { float a = i * 2.4f, d = r * 0.85f * (float) Math.sqrt((i + 1f) / 13); lick(m, cos(a) * d, G, sin(a) * d, 0.8f + 0.5f * rnd(i, 4), t, i, live * smooth((t - 14 - i) / 5)); }
        clods(m, 0, 0, t, 26, 14, 0.8f, 2.4f, 1.9f, 0.20f, 5); ringDust(m, 0, 0, 2.6f, t, 18, 12, 6); if (t > dur - 14) ringDust(m, 0, 0, 2.4f, t - dur + 14, 14, 10, 8); embers(m, 0, 0.3f, 0, r * 0.6f, 5, t, 26, 0.10f, 21, left * up);
    }

    // ------------------------------------------------------------------ Hellfire Throne
    private static void throne(MagicMesh m, float t, float dur, float r) {
        boolean mine = own(m, 0, 0); float wind = 170, up = smooth(t / 60), down = smooth((t - dur + 26) / 26), left = 1 - down, size = 0.105f, X = -5.6f, sink = -10 * (1 - up) - 10 * down * down, gather = span(t, 10, 40, wind - 6, wind), k0 = mid(t, 60, wind);
        soot(m, 0, 0, r * 0.40f * smooth(t / 80) + r * 0.12f * ease((t - wind) / 6), left, 0); for (int i = 0; i < 11 && t > wind; i++) { float a = i * 2.4f, d = r * (0.34f + 0.52f * rnd(i, 3)), z = r * (0.16f + 0.20f * rnd(i, 4)) * ease((t - wind - d * 0.6f) / 6); lay(m, cos(a) * d, G + 0.016f + 0.002f * i, sin(a) * d, z, a, 256, 384, 96, WHITE, left); } soot(m, X, 0, 4.2f * smooth(t / 26), left, 2); if (sink > -9.9f) place(m, THRONE, X, G + sink, (1 - up) * 0.06f * sin(t * 3.7f), 0, 0, -1, 0, 1, 0, size, 1, 1);
        clods(m, X, 0, frac(t / 15) * 15, 14, t < 60 ? 12 : 0, 1.8f, 1.8f, 1.6f, 0.24f, 5 + (int) (t / 15)); if (t < 66) ringDust(m, X, 0, 3.6f, frac(t / 15) * 15, 15, 9, (int) (t / 15));
        for (int s = -1; s < 2 && up > 0.5f; s += 2) for (int j = 0; j < 3; j++) { float h = 2.6f + 1.2f * k0 - 0.7f * j + 0.3f * sin(t * 0.3f + j * 2), y = G + sink + 8.2f - 2.2f * j; for (int k = 0; k < 7; k++) { float f = k / 6f; to(X - 0.7f - 0.8f * f, y + h * f * (0.7f + 0.3f * f), s * (2.0f + 0.35f * j + 0.9f * sin(PI * 0.6f * f)), 0.42f * (1.08f - f), left * mid(up, 0.5f, 1) * (0.98f - 0.55f * f)); } tube(m, 6, t, 0.13f, 1, 0.30f, j + (s > 0 ? 4 : 0), 0.19f, 0.13f); }
        for (int j = 0; j < 6 && gather > 0; j++) { float a = (j - 2.5f) * 0.80f, q = frac(t * 0.012f + j * 0.37f); for (int k = 0; k <= 9; k++) { float f = k / 9f, d = r * 0.72f * (1 - f); to(mix(cos(a) * d, X + 1.2f, f * f * f), G + 0.20f + 0.9f * f * f * f + 0.08f * sin(f * 9 - t * 0.4f + j), sin(a + 0.35f * f) * d, 0.26f * (float) Math.sin(PI * (0.06f + 0.84f * f)), gather * (0.25f + 0.65f * f) * (0.75f + 0.25f * sin(TAU * q))); } tube(m, 5, t, 0.19f, 1, 0.33f, j, 0.23f, 0.13f); }
        for (int i = 0, k = m.some(24, 14); i < k; i++) { float a = i * 2.4f, d = 2.2f + (r - 3) * (float) Math.sqrt((i + 0.5f) / 24); lick(m, cos(a) * d, G, sin(a) * d, 1.0f + 0.9f * rnd(i, 6), t, i, left * (0.55f * smooth((t - 40 - 5 * i) / 8) + 0.45f * smooth((t - wind - d * 0.5f) / 4))); }
        embers(m, 0, 0.3f, 0, r * 0.6f, 7, t, 36, 0.10f, 17, left * smooth(t / 30)); if (up > 0.95f && left > 0.5f) for (int s = -1; s < 2; s += 2) m.light(X + 1.0f, G + 54.4f * size, s * 2.8f * size, 0.45f + 0.5f * k0, HOT, left * k0);
        // the collapse: three waves, each its own height, out over the field
        for (int w = 0; w < 3; w++) { float e = t - wind - 10 * w; if (e < 0 || e > 22) continue; wall(m, 0, 0, 1.2f + (r - 1.2f) * ease(e / 13), (3.6f - 0.6f * w) * (1 - 0.65f * e / 22) * (mine ? 0.75f : 1), t, 0.14f, 1 - smooth((e - 8) / 13), 1.3f, 34, w * 3 + 1, 0.19f); if (e < 14) { ringDust(m, 0, 0, r * 0.62f, e, 14, 12, w); clods(m, 0, 0, e, 14, 12, 2.5f, r * 0.5f, 3, 0.26f, w * 5); } }
        float e = t - wind; if (e > 0 && e < 34) for (int j = 0; j < 7; j++) { float a = j * TAU / 7 + 0.45f, d = r * (0.38f + 0.34f * rnd(j, 9)), b = e - 2 - j * 1.3f; if (b < 0) continue; for (int k = 0; k <= 6; k++) { float f = k / 6f; to(cos(a) * d + 0.2f * sin(f * 5 + t * 0.4f), G + (5 + 3 * rnd(j, 6)) * ease(b / 4) * f, sin(a) * d + 0.5f * sin(f * 3 - t * 0.3f + j) * f, 0.80f * (0.55f + 1.0f * (1 - f) * (1 - f)) * (k == 6 ? 0.1f : 1), clamp(1.05f - 0.75f * f - 1.5f * smooth((b - 8) / 12))); } tube(m, 7, t, 0.24f, 2, 0.32f, j, 0.20f, 0.12f); }
    }
}
