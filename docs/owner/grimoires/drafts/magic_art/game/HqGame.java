package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Game Magic: the world as a game table. Squares of a board, a tumbling d20, game pieces, a toy monster, the Dungeon Master's gavel; gold, navy, crimson. */
final class HqGame extends MagicArt {
    private static final String[] PAGES = {"game_board", "monster_toy", "temple_shuffle", "initiative", "dm_verdict", "trap_squares", "health_potion", "warp_tile", "button_mash", "skip_turn", "fog_of_war", "combo_chain", "loot_drop", "boss_arena", "random_encounter", "ultimate_game"};
    private static final int BOARD = 0, TOY = 1, SHUFFLE = 2, INIT = 3, VERDICT = 4, TRAPS = 5, POTION = 6, WARP = 7, MASH = 8, SKIP = 9, FOG = 10, COMBO = 11, LOOT = 12, ARENA = 13, ENCOUNTER = 14, ULTIMATE = 15;
    @Override String[] pages() { return PAGES; }
    private static final float HX = 0.70f, HY = -0.34f, HZ = 0.36f;
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        clear(); G = -1.55f; switch (spell) { case WARP -> warp(m, t, dur); case MASH -> mash(m, t, dur, len); case SKIP -> skip(m, t, dur, len); case COMBO -> combo(m, t, dur, len); default -> { return false; } } return true;
    }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        clear(); G = 0.03f; switch (spell) { case BOARD -> board(m, t, dur, r); case TOY -> toy(m, t, dur); case SHUFFLE -> { if (r < 4) shuffled(m, t, dur); else shuffle(m, t, dur, r); } case INIT -> { if (r < 4) lost(m, t, dur); else initiative(m, t, dur, r); } case VERDICT -> { if (r < 4) stamped(m, t, dur); else verdict(m, t, dur, r); } case TRAPS -> { if (r < 3) sprung(m, t, dur); else traps(m, t, dur, r); } case POTION -> potion(m, t, dur, r); case FOG -> fog(m, t, dur, r); case LOOT -> loot(m, t, dur, r); case ARENA -> arena(m, t, dur, r); case ENCOUNTER -> encounter(m, t, dur, r); case ULTIMATE -> raid(m, t, dur, r); default -> { return false; } } return true;
    }
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        clear(); G = -0.95f; if (spell != MASH) return false; crit(m, t, dur, p); return true;
    }
    @Override float blow(int spell, float dur) { return spell == ULTIMATE && dur > 180 ? 130 : -1; }

    // ------------------------------------------------------------------ the kit of this magic
    static final int WHITE = 0xFFFFFFFF, INK = 0xFF0B0A10, DUST = 0xFF8E7F70, MUD = 0xFF5A4238;
    static final float TAU = 6.2832f, PI = 3.1416f;
    static final int KIT = NAMES.length - 1;
    /** Height of the ground in the frame that is drawn. */
    static float G = -1.5f;
    private static final float WU = 508f / 512, WV = 380f / 512;
    private static float U, W;
    /** Which of the four painted surfaces (sky, horizon and ground as this stuff mirrors them) is used. */
    private static int MAT;
    private static void mirror(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float bend) {
        float vx = m.eye(0) - x, vy = m.eye(1) - y, vz = m.eye(2) - z, l = 1 / Math.max(1e-4f, (float) Math.sqrt(vx * vx + vy * vy + vz * vz)); vx *= l; vy *= l; vz *= l;
        float d = 2 * (nx * vx + ny * vy + nz * vz), h = 1 / Math.max(0.05f, (float) Math.sqrt(vx * vx + vz * vz)), side = (nx * vz - nz * vx) * h, e = clamp((1 - (d * ny - vy)) * 0.5f + bend);
        U = (2 + 128 * MAT + 124 * clamp(0.5f + 0.5f * side + bend * 0.6f)) / 512; W = (386 + 124 * e) / 512;
    }
    private static final int MOST = 64;
    /** The points of the path that is drawn next, their width and how far along they lie. */
    private static final float[] PX = new float[MOST], PY = new float[MOST], PZ = new float[MOST], PW = new float[MOST], PS = new float[MOST];
    private static int n;
    private static void to(float x, float y, float z) { to(x, y, z, 1); }
    private static void to(float x, float y, float z, float w) { if (n >= MOST) return; PX[n] = x; PY[n] = y; PZ[n] = z; PW[n] = Math.max(0, w); PS[n] = n == 0 ? 0 : PS[n - 1] + far(x - PX[n - 1], y - PY[n - 1], z - PZ[n - 1]); n++; }
    private static float far(float x, float y, float z) { return (float) Math.sqrt(x * x + y * y + z * z); }
    private static float whole() { return n == 0 ? 0 : PS[n - 1]; }
    private static float AX, AY, AZ, AW, TX, TY, TZ;
    /** The place {@code s} blocks along the path -> AX AY AZ, the path's own width there -> AW. */
    private static void at(float s) { int i = 1; while (i < n - 1 && PS[i] < s) i++; float k = (s - PS[i - 1]) / Math.max(1e-4f, PS[i] - PS[i - 1]); k = Math.max(-0.5f, Math.min(1.5f, k)); AX = mix(PX[i - 1], PX[i], k); AY = mix(PY[i - 1], PY[i], k); AZ = mix(PZ[i - 1], PZ[i], k); AW = mix(PW[i - 1], PW[i], k); }
    /** The same, and the direction there -> TX TY TZ. {@code d}: how far to both sides it is measured. */
    private static void along(float s, float d) { at(s + d); float x = AX, y = AY, z = AZ; at(s - d); x -= AX; y -= AY; z -= AZ; float l = 1 / Math.max(1e-4f, far(x, y, z)); TX = x * l; TY = y * l; TZ = z * l; at(s); }
    /** A round band through the points: the half you see, mirroring, before a line of ink. {@code wave} makes it run like a liquid. */
    private static void rope(MagicMesh m, int seg, float t, float wave, int salt, int tone, boolean ink) {
        int c = n; n = 0; if (c < 2) return;
        for (int pass = ink ? 0 : 1; pass < 2; pass++) {
            for (int i = 0; i < c; i++) {
                int a = Math.max(0, i - 1), b = Math.min(c - 1, i + 1); float dx = PX[b] - PX[a], dy = PY[b] - PY[a], dz = PZ[b] - PZ[a], l = Math.max(1e-4f, far(dx, dy, dz)), tilt = (PW[a] - PW[b]) / l; dx /= l; dy /= l; dz /= l;
                float vx = m.eye(0) - PX[i], vy = m.eye(1) - PY[i], vz = m.eye(2) - PZ[i], sx = dy * vz - dz * vy, sy = dz * vx - dx * vz, sz = dx * vy - dy * vx; l = 1 / Math.max(1e-4f, far(sx, sy, sz)); sx *= l; sy *= l; sz *= l;
                float ox = sy * dz - sz * dy, oy = sz * dx - sx * dz, oz = sx * dy - sy * dx, r = PW[i];
                if (pass == 0) { float w = r <= 0.004f ? 0 : r + 0.018f + 0.10f * r; for (int k = -1; k <= 1; k += 2) m.node(PX[i] + sx * w * k, PY[i] + sy * w * k, PZ[i] + sz * w * k, WU, WV, alpha(INK, (tone >>> 24) / 255f)); continue; }
                float bend = (0.075f * sin(PS[i] * 5.1f - t * 0.55f + salt) + 0.05f * sin(PS[i] * 11.3f + t * 0.4f + salt * 2.3f)) * wave;
                for (int k = 0; k <= seg; k++) { float g = -PI / 2 + PI * k / seg, s = sin(g), o = cos(g), nx = sx * s + ox * o + dx * tilt, ny = sy * s + oy * o + dy * tilt, nz = sz * s + oz * o + dz * tilt, q = 1 / far(nx, ny, nz), x = PX[i] + (sx * s + ox * o) * r, y = PY[i] + (sy * s + oy * o) * r, z = PZ[i] + (sz * s + oz * o) * r; mirror(m, x, y, z, nx * q, ny * q, nz * q, bend); m.node(x, y, z, U, W, tone); }
            }
            m.net(KIT, false, pass == 0 ? 2 : seg + 1);
        }
    }
    private static int shade(int c, float k) { return c & 0xFF000000 | Math.min(255, (int) ((c >> 16 & 255) * k)) << 16 | Math.min(255, (int) ((c >> 8 & 255) * k)) << 8 | Math.min(255, (int) ((c & 255) * k)); }
    private static float lamp(float nx, float ny, float nz) { return 0.60f + 0.50f * clamp(0.42f - 0.30f * nx + 0.66f * ny + 0.28f * nz); }
    /** A figure from Blender: its left side along X, its height along Y, its front along X x Y, each side lit as it turns to the sky. Bends set before are used and cleared. */
    private static void place(MagicMesh m, PaintFigure f, float x, float y, float z, float Xx, float Xy, float Xz, float Yx, float Yy, float Yz, float size, int tone) {
        float Zx = Xy * Yz - Xz * Yy, Zy = Xz * Yx - Xx * Yz, Zz = Xx * Yy - Xy * Yx; int from = m.quads(); f.draw(m, 0, 0, 0, size, 0, 0, -99, 99, 1, tone); PaintFigure.rest();
        for (int p = from * 12; p < m.quads() * 12; p += 3) { float a = m.pos[p], b = m.pos[p + 1], c = m.pos[p + 2]; m.pos[p] = x + Xx * a + Yx * b + Zx * c; m.pos[p + 1] = y + Xy * a + Yy * b + Zy * c; m.pos[p + 2] = z + Xz * a + Yz * b + Zz * c; }
        lit(m, from);
    }
    private static void lit(MagicMesh m, int from) {
        for (int i = from; i < m.quads(); i++) { int p = i * 12; float ax = m.pos[p + 3] - m.pos[p], ay = m.pos[p + 4] - m.pos[p + 1], az = m.pos[p + 5] - m.pos[p + 2], bx = m.pos[p + 9] - m.pos[p], by = m.pos[p + 10] - m.pos[p + 1], bz = m.pos[p + 11] - m.pos[p + 2], nx = ay * bz - az * by, ny = az * bx - ax * bz, nz = ax * by - ay * bx, l = 1 / Math.max(1e-9f, far(nx, ny, nz)); if (nx * (m.eye(0) - m.pos[p]) + ny * (m.eye(1) - m.pos[p + 1]) + nz * (m.eye(2) - m.pos[p + 2]) < 0) l = -l;
            float k = lamp(nx * l, ny * l, nz * l); for (int c = i * 4; c < i * 4 + 4; c++) m.col[c] = shade(m.col[c], k); }
    }
    /** The figure with its front along d; {@code roll} turns it round that line. */
    private static void aim(MagicMesh m, PaintFigure f, float x, float y, float z, float dx, float dy, float dz, float roll, float size, int tone) {
        float l = 1 / Math.max(1e-4f, far(dx, dy, dz)); dx *= l; dy *= l; dz *= l; boolean steep = Math.abs(dy) > 0.95f; float ux = steep ? 1 : 0, uy = steep ? 0 : 1, k = ux * dx + uy * dy; ux -= dx * k; uy -= dy * k; float uz = -dz * k; l = 1 / far(ux, uy, uz); ux *= l; uy *= l; uz *= l;
        float sx = uy * dz - uz * dy, sy = uz * dx - ux * dz, sz = ux * dy - uy * dx, c = cos(roll), s = sin(roll), Yx = ux * c + sx * s, Yy = uy * c + sy * s, Yz = uz * c + sz * s; place(m, f, x, y, z, Yy * dz - Yz * dy, Yz * dx - Yx * dz, Yx * dy - Yy * dx, Yx, Yy, Yz, size, tone);
    }
    private static final float[] Q = new float[20]; private static final int[] C = new int[4];
    /** The painted tiles of 32 pixels for boxes. */
    private static final int STONE = 0, SOD = 1, EARTH = 2, OWN = 3;
    /** A block of ground or whatever a tile shows: half sizes a b c along X, Y and X x Y. Only the sides you see. */
    private static void block(MagicMesh m, float x, float y, float z, float Xx, float Xy, float Xz, float Yx, float Yy, float Yz, float a, float b, float c, int tile, int top, int tone) {
        if (a < 0.01f) return; float Zx = Xy * Yz - Xz * Yy, Zy = Xz * Yx - Xx * Yz, Zz = Xx * Yy - Xy * Yx, ex = m.eye(0) - x, ey = m.eye(1) - y, ez = m.eye(2) - z;
        for (int i = 0; i < 6; i++) { int g = i / 2; float s = i % 2 * 2 - 1, nx = (g == 0 ? Xx : g == 1 ? Yx : Zx) * s, ny = (g == 0 ? Xy : g == 1 ? Yy : Zy) * s, nz = (g == 0 ? Xz : g == 1 ? Yz : Zz) * s, h = g == 0 ? a : g == 1 ? b : c; if (nx * ex + ny * ey + nz * ez <= h) continue;
            int t = i == 3 ? top : tile, col = shade(tone, lamp(nx, ny, nz));
            for (int k = 0; k < 4; k++) { float p = k == 1 || k == 2 ? 1 : -1, q = k > 1 ? 1 : -1, A = g == 0 ? s : p, B = g == 1 ? s : q, D = g == 2 ? s : g == 0 ? p : q; Q[k * 5] = x + Xx * A * a + Yx * B * b + Zx * D * c; Q[k * 5 + 1] = y + Xy * A * a + Yy * B * b + Zy * D * c; Q[k * 5 + 2] = z + Xz * A * a + Yz * B * b + Zz * D * c; float w = Math.min(1, 2.2f * (g == 0 ? c : a)), v = Math.min(1, 2.2f * (g == 1 ? c : b)); Q[k * 5 + 3] = (64.5f + 32 * (t % 2) + 31 * (p > 0 ? w : 0)) / 512; Q[k * 5 + 4] = (256.5f + 32 * (t / 2) + 31 * (q > 0 ? 0 : v)) / 512; C[k] = col; }
            m.face(KIT, false, Q, C); }
    }
    /** A clod on its throw, turned by g. */
    private static void clod(MagicMesh m, float x, float y, float z, float g, float r, int tile) { r *= debris(m, x, y, z); float c = cos(g), s = sin(g), d = cos(g * 0.7f), e = sin(g * 0.7f); block(m, x, y, z, c * d, s, c * e, -s * d, c, -s * e, r, r * 0.8f, r * 0.9f, tile, tile, WHITE); }
    /** Clods thrown out of the ground: they fly, land, lie and sink. */
    private static void rubble(MagicMesh m, float x, float z, float e, float stay, int many, float out, float up, float size, int salt) {
        if (e < 0 || e > stay) return; for (int i = 0, k = m.some(many, many / 2); i < k; i++) { float a = TAU * (i + rnd(i, salt)) / k, T = 6 + 5 * rnd(i, salt + 1), q = Math.min(1, e / T), d = out * (0.35f + 0.65f * rnd(i, salt + 2)) * (0.25f + 0.75f * q), r = size * (0.5f + 0.8f * rnd(i, salt + 3)) * (1 - smooth((e - stay + 5) / 5)), h = up * (0.45f + 0.55f * rnd(i, salt + 4)) * 4 * q * (1 - q); clod(m, x + cos(a) * d, G + h + r * 0.6f, z + sin(a) * d, i + e * (q < 1 ? 0.35f + 0.3f * rnd(i, salt + 5) : 0) + (q < 1 ? 0 : 0.35f * T), r, i % 3 == 0 ? EARTH : STONE); }
    }
    /** The ground broken open round a place: slabs of turf that stand up leaning outward, and go down again at the end. */
    private static void slabs(MagicMesh m, float x, float z, float r, float e, float stay, int many, float size, int salt) {
        if (e < 0 || e > stay) return; float up = ease(e / 2.2f) * (1 - smooth((e - stay + 6) / 6));
        for (int i = 0, k = m.some(many, many / 2 + 1); i < k; i++) { float a = TAU * (i + 0.5f * rnd(i, salt)) / k, s = size * (0.6f + 0.7f * rnd(i, salt + 1)), lean = (0.45f + 0.5f * rnd(i, salt + 2)) * up, c = cos(a), d = sin(a), R = r * (0.9f + 0.25f * rnd(i, salt + 3)), cl = cos(lean), sl = sin(lean); block(m, x + c * R, G + s * 0.55f * up - s * 0.35f, z + d * R, -d, 0, c, -c * sl, cl, -d * sl, s * 0.8f, s * 0.36f, s * 0.62f, EARTH, SOD, WHITE); }
    }
    static void dust(MagicMesh m, float x, float y, float z, float half, int i, float left) { m.sprite(SMOKE, false, x, y, z, half, i * 1.7f, alpha(blend(DUST, MUD, rnd(i, 9)), left)); }
    private static void ringDust(MagicMesh m, float x, float z, float r, float e, float life, int many, int salt) { for (int i = 0, k = m.some(many, many / 2); i < k; i++) { float q = e / (life * (0.7f + 0.3f * rnd(i, salt))); if (q >= 1 || q < 0) continue; float a = TAU * (i + rnd(i, salt + 1)) / k, d = r * (0.6f + 0.6f * ease(q)); dust(m, x + cos(a) * d, G + 0.15f + 0.5f * q, z + sin(a) * d, r * (0.12f + 0.20f * q), i, 0.7f * (1 - q)); } }
    /** Dark cracks in the ground. */
    private static void scar(MagicMesh m, float x, float z, float r, float e, float left, int arms, int salt) { if (left <= 0 || e <= 0) return; for (int i = 0; i < arms; i++) { float a = TAU * (i + 0.7f * rnd(i, salt)) / arms, l = r * (0.5f + 0.6f * rnd(i, salt + 1)) * ease(e / 2.5f), X = x, Z = z; for (int k = 0; k <= 4; k++) { float w = Math.min(0.20f, 0.05f + 0.03f * r) * (1 - k / 4f) * left; m.node(X - sin(a) * w, G + 0.012f, Z + cos(a) * w, WU, WV, INK); m.node(X + sin(a) * w, G + 0.012f, Z - cos(a) * w, WU, WV, INK); float b = a + (rnd(i * 5 + k, salt + 2) - 0.5f) * 1.4f; X += cos(b) * l / 4; Z += sin(b) * l / 4; } m.net(KIT, false, 2); } }
    /** A thin splinter of colour from its tail to its head, turned to you: sparks, lines of speed. */
    private static void dash(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float w, int tail, int head) {
        float vx = m.eye(0) - x, vy = m.eye(1) - y, vz = m.eye(2) - z, sx = dy * vz - dz * vy, sy = dz * vx - dx * vz, sz = dx * vy - dy * vx, l = w / Math.max(1e-4f, far(sx, sy, sz)); sx *= l; sy *= l; sz *= l; float mx = x + dx * 0.7f, my = y + dy * 0.7f, mz = z + dz * 0.7f;
        corner(0, x, y, z, tail); corner(1, mx + sx, my + sy, mz + sz, blend(tail, head, 0.6f)); corner(2, x + dx, y + dy, z + dz, head); corner(3, mx - sx, my - sy, mz - sz, blend(tail, head, 0.6f)); m.face(KIT, false, Q, C);
    }
    private static void corner(int k, float x, float y, float z, int c) { Q[k * 5] = x; Q[k * 5 + 1] = y; Q[k * 5 + 2] = z; Q[k * 5 + 3] = WU; Q[k * 5 + 4] = WV; C[k] = c; }
    private static final int HOT = 0xFFFFF6D0, AMBER = 0xFFFFA62E, EMBER = 0xFF9A2E10;
    /** Sparks of struck iron: thrown from a point along d (0 = to all sides), they fall, bounce and go out. */
    private static void sparks(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float e, float life, int many, float speed, float size, int salt) {
        if (e < 0 || e > life) return; for (int i = 0, k = m.some(many, many / 2); i < k; i++) { float L = life * (0.45f + 0.55f * rnd(i, salt)), q = e / L; if (q >= 1) continue; float a = TAU * rnd(i, salt + 1), h = rnd(i, salt + 2) * 2 - 1, o = (float) Math.sqrt(1 - h * h), v = speed * (0.4f + 0.6f * rnd(i, salt + 3)), vx = (cos(a) * o + dx * 1.4f) * v, vy = (Math.abs(h) * 0.9f + dy * 1.4f) * v, vz = (sin(a) * o + dz * 1.4f) * v, f = (1 - (float) Math.exp(-0.16f * e)) / 0.16f, Y = y + vy * f - 0.022f * e * e, g = vy * (1 - 0.16f * f) - 0.044f * e;
            if (Y < G + 0.03f) { Y = G + 0.03f + (G - Y) * 0.25f; g = 0.1f; } float s = 1 - 0.16f * f, l = size * (1.2f - q); dash(m, x + vx * f, Y, z + vz * f, vx * s * l * 3.2f, g * l * 3.2f, vz * s * l * 3.2f, 0.028f * l, q < 0.35f ? AMBER : EMBER, q < 0.3f ? HOT : q < 0.65f ? AMBER : EMBER); }
    }
    /** The blink of a hit: a torn star with a pale heart, two or three ticks. */
    private static void flash(MagicMesh m, float x, float y, float z, float r, float e, int in, int out, int salt) {
        if (e < 0 || e > 3) return; float[] f = SEE; m.facing(x, y, z, f); float k = r * (0.5f + 0.5f * ease(e / 1.2f)), thin = 1 - 0.85f * smooth(e / 3);
        for (int ring = 0; ring < 2; ring++) { for (int i = 0; i <= 18; i++) { int j = i % 18; float a = TAU * j / 18 + salt, d = j % 2 == 0 ? k * (0.55f + 0.45f * rnd(j, salt)) * (ring == 0 ? 1 : 0.7f) : k * 0.24f * thin * (ring == 0 ? 1 : 0.6f), c = cos(a) * d, s = sin(a) * d, b = ring * 0.03f; m.node(x + f[0] * b, y + f[1] * b, z + f[2] * b, WU, WV, ring == 0 ? out : in); m.node(x + f[3] * c + f[6] * s + f[0] * b, y + f[7] * s + f[1] * b, z + f[5] * c + f[8] * s + f[2] * b, WU, WV, ring == 0 ? out : in); } m.net(KIT, false, 2); }
    }
    private static final float[] SEE = new float[10];
    /** What a stroke leaves in the air: a strip along the path whose sharp edge is the path and whose torn side hangs {@code PW} blocks towards x y z. It is torn off from the tail. */
    private static void smear(MagicMesh m, float x, float y, float z, float gone, int tone) {
        int c = n; n = 0; if (c < 2) return; for (int i = 0; i < c; i++) { float s = i / (float) (c - 1), k = clamp((s - gone) * 3), dx = x - PX[i], dy = y - PY[i], dz = z - PZ[i], w = PW[i] * k / Math.max(1e-4f, far(dx, dy, dz)); int col = alpha(tone, clamp(k * 1.5f)); m.node(PX[i], PY[i], PZ[i], (1 + 62 * s) / 512, 257f / 512, col); m.node(PX[i] + dx * w, PY[i] + dy * w, PZ[i] + dz * w, (1 + 62 * s) / 512, 319f / 512, col); } m.net(KIT, false, 2);
    }
    /** His own eyes are at this place. */
    private static boolean own(MagicMesh m, float x, float z) { return Math.abs(m.eye(0) - x) < 0.7f && Math.abs(m.eye(2) - z) < 0.6f; }
    private static final PaintFigure PIECES = figure("game_pieces"), FISH = figure("game_fish"), CHEST = figure("game_chest"), BOTTLE = figure("game_potion"), GAVEL = figure("game_gavel"), STAMP = figure("game_stamp"), BUTTON = figure("game_button"), MINIS = figure("game_minis"), GLASS = figure("game_hourglass");
    private static PaintFigure figure(String name) { return new PaintFigure(name, KIT); }
    private static void clear() { n = 0; g = 0; TEAR = 0; HAIR = 0.72f; MAT = 0; PaintFigure.rest(); }
    private static final int GOLD = 0xFFFCC214, SUN = 0xFFFFE250, NAVY = 0xFF362E7A, CRIM = 0xFFC62634, IVORY = 0xFFEEE2C0, ROSE = 0xFFFF4672, LIME = 0xFF4AE070, AZURE = 0xFF4C96FF, W0 = 0xFFFFFFFF;
    // ------------------------------------------------------------------ surfaces of pushed air
    private static final int NODES = 640;
    private static final float[] GX = new float[NODES], GY = new float[NODES], GZ = new float[NODES];
    private static int g;
    /** Darkens what a surface mirrors. */
    private static float BIAS = -0.04f;
    /** 0 = whole, 1 = gone: every column of the surface lets go at its own moment and runs back into the lip, which then breaks up. */
    private static float TEAR;
    private static void put(float x, float y, float z) { if (g < NODES) { GX[g] = x; GY[g] = y; GZ[g] = z; g++; } }
    private static float torn(int c, int salt) { return TEAR <= 0 ? 0 : TEAR * 2.6f - rnd(c, salt); }
    /** The points put row by row ({@code cols} in a row, the last one again the first if it is a ring): a mirroring skin, a line of ink along its last row ({@code ink} wide) and its first ({@code back} wide). */
    private static void skin(MagicMesh m, int cols, boolean ring, float ink, float back, int tone, int salt) {
        int rows = g / cols; g = 0; if (rows < 2) return; int last = (rows - 1) * cols;
        if (TEAR > 0) for (int c = 0; c < cols; c++) { float k = clamp(torn(ring ? c % (cols - 1) : c, salt)); k = k * k; for (int r = 0; r < rows - 1; r++) { int i = r * cols + c; GX[i] = mix(GX[i], GX[last + c], k); GY[i] = mix(GY[i], GY[last + c], k); GZ[i] = mix(GZ[i], GZ[last + c], k); } }
        for (int pass = 0; pass < 2; pass++) { float w = pass == 0 ? ink : back; if (w <= 0) continue; int e = pass == 0 ? last : 0, f = pass == 0 ? last - cols : cols;
            for (int c = 0; c < cols; c++) { float q = torn(ring ? c % (cols - 1) : c, salt), k = w * (1 - 0.6f * clamp(q)), dx = GX[e + c] - GX[f + c], dy = GY[e + c] - GY[f + c], dz = GZ[e + c] - GZ[f + c], l = far(dx, dy, dz); l = l < 1e-3f ? 0 : k / l; int col = alpha(INK, clamp((1.6f - q) / 0.6f) * (tone >>> 24) / 255f); m.node(GX[e + c], GY[e + c], GZ[e + c], WU, WV, col); m.node(GX[e + c] + dx * l, GY[e + c] + dy * l, GZ[e + c] + dz * l, WU, WV, col); } m.net(KIT, false, 2); }
        for (int r = 0; r < rows; r++) for (int c = 0; c < cols; c++) {
            int i = r * cols + c, a = c > 0 ? i - 1 : ring ? i + cols - 2 : i, b = c < cols - 1 ? i + 1 : ring ? i - cols + 2 : i, u = r > 0 ? i - cols : i, v = r < rows - 1 ? i + cols : i;
            float ax = GX[b] - GX[a], ay = GY[b] - GY[a], az = GZ[b] - GZ[a], bx = GX[v] - GX[u], by = GY[v] - GY[u], bz = GZ[v] - GZ[u], nx = ay * bz - az * by, ny = az * bx - ax * bz, nz = ax * by - ay * bx, l = far(nx, ny, nz); if (l < 1e-7f) { nx = 0; ny = 1; nz = 0; l = 1; } l = 1 / l;
            if (nx * (m.eye(0) - GX[i]) + ny * (m.eye(1) - GY[i]) + nz * (m.eye(2) - GZ[i]) < 0) l = -l; mirror(m, GX[i], GY[i], GZ[i], nx * l, ny * l, nz * l, MAT == 3 ? 0 : BIAS + 0.13f * sin(r * 1.7f + c * 0.8f + salt)); m.node(GX[i], GY[i], GZ[i], U, W, alpha(tone, clamp((1.6f - torn(ring ? c % (cols - 1) : c, salt)) / 0.6f) * (tone >>> 24) / 255f)); }
        m.net(KIT, false, cols);
    }
    /** Two sides of the direction d (unit) -> A, B. */
    private static float DX, DY, DZ, AAX, AAY, AAZ, BBX, BBY, BBZ;
    private static void axes(float x, float y, float z) { float l = 1 / Math.max(1e-4f, far(x, y, z)); DX = x * l; DY = y * l; DZ = z * l; float ux = Math.abs(DY) > 0.95f ? 1 : 0, uy = 1 - ux; AAX = uy * DZ; AAY = -ux * DZ; AAZ = ux * DY - uy * DX; l = 1 / far(AAX, AAY, AAZ); AAX *= l; AAY *= l; AAZ *= l; BBX = AAY * DZ - AAZ * DY; BBY = AAZ * DX - AAX * DZ; BBZ = AAX * DY - AAY * DX; }
    /** Where the torn inner edge of a front begins at this column, 0 = its middle, 1 = its lip. */
    private static float HAIR = 0.72f; private static float hair(int i, int salt) { return HAIR * (i % 2 == 0 ? 0.55f + 0.45f * rnd(i, salt + 50) : 0.30f * rnd(i, salt + 50)); }
    /**
     * One wave front on its way along d, open in the middle: from r0 to its lip at r1, the lip {@code sweep} blocks behind. {@code amp}: depth of its ripples, {@code many} of them, {@code ph} how far they have run.
     * {@code star} points in the lip, {@code spike} deep.
     */
    private static void bell(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float r0, float r1, float sweep, float amp, float many, float ph, int star, float spike, int salt) {
        axes(dx, dy, dz); int c = star > 0 ? star * 2 : m.some(24, 12), rows = m.detail() > 0.6f ? 7 : 5;
        for (int j = 0; j < rows; j++) { for (int i = 0; i <= c; i++) { float a = TAU * (i % c) / c + salt, q = mix(hair(i % c, salt), 1, j / (rows - 1f)), up = star > 0 ? (i % 2 == 0 ? spike * (0.5f + 0.7f * rnd(i % c, salt)) : -0.35f * spike) * q * q : 0, r = mix(r0, r1, q) * (1 + up), o = -sweep * q * q * (1 + 0.5f * up) + amp * sin(q * many * TAU - ph) * (0.35f + 0.65f * q), u = cos(a) * r, v = sin(a) * r; put(x + DX * o + AAX * u + BBX * v, y + DY * o + AAY * u + BBY * v, z + DZ * o + AAZ * u + BBZ * v); } }
        skin(m, c + 1, true, 0.03f + 0.035f * r1, r0 > 0.1f ? 0.02f + 0.02f * r1 : 0, WHITE, salt);
    }
    /** A ring of one standing note round x y z across d: it swings {@code amp} to and fro in {@code lobes} places. */
    private static void hoop(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float r, float amp, int lobes, float ph, float w) {
        axes(dx, dy, dz); n = 0; int c = m.some(Math.min(56, Math.max(28, lobes * 4)), Math.min(40, Math.max(16, lobes * 4))); for (int i = 0; i <= c; i++) { float a = TAU * (i % c) / c, s = amp * sin(lobes * a) * sin(ph), R = r + 0.35f * amp * cos(lobes * a) * cos(ph), u = cos(a) * R, v = sin(a) * R; to(x + DX * s + AAX * u + BBX * v, y + DY * s + AAY * u + BBY * v, z + DZ * s + AAZ * u + BBZ * v, w * (1 - TEAR) * (TEAR > 0 && rnd(i % c, 9) < TEAR ? 0 : 1)); }
        rope(m, 2, 0, 0, 1, WHITE, true);
    }
    /** A wave that runs outward over the ground, R from the middle, h high, its crest curled over; {@code lobes} heights round it, {@code dent} deep. */
    private static void crest(MagicMesh m, float x, float z, float R, float h, int lobes, float dent, float ph, int salt) {
        if (h < 0.02f || R < 0.05f) return; int c = m.some(44, 22); for (int j = 0; j < 6; j++) { float o = j == 0 ? -1.7f : j == 1 ? -0.95f : j == 2 ? -0.35f : j == 3 ? 0.10f : j == 4 ? 0.48f : 0.50f, u = j == 0 ? 0 : j == 1 ? 0.20f : j == 2 ? 0.62f : j == 3 ? 0.95f : j == 4 ? 0.92f : 0.62f; for (int i = 0; i <= c; i++) { float a = TAU * (i % c) / c, k = h * (1 + dent * sin(lobes * a + ph) + 0.25f * dent * sin(a * 3 + salt)), d = Math.max(0.02f, R + o * k * (j == 0 ? (i % 2 == 0 ? 0.62f : 1.1f + 0.9f * rnd(i % c, salt)) : 1)); put(x + cos(a) * d, G + 0.01f + u * k, z + sin(a) * d); } }
        BIAS = own(m, x, z) ? 0.30f : 0.10f; skin(m, c + 1, true, 0.03f + 0.05f * h, 0, WHITE, salt); BIAS = -0.04f;
    }
    /** A line that hums between two places: {@code cycles} waves, swinging {@code amp} along u; its ends are held. */
    private static void string(MagicMesh m, float x, float y, float z, float X, float Y, float Z, float ux, float uy, float uz, float amp, float cycles, float ph, float w, int points) { n = 0; for (int i = 0; i <= points; i++) { float f = i / (float) points, s = amp * sin(f * PI * cycles) * sin(ph) ; to(mix(x, X, f) + ux * s, mix(y, Y, f) + uy * s, mix(z, Z, f) + uz * s, w * (0.45f + 0.55f * sin(f * PI))); } rope(m, 2, 0, 0, 1, WHITE, w > 0.06f); }
    /** The jagged trace of a voice from x to X along the first axis: teeth of uneven height. */
    private static void trace(MagicMesh m, float x, float y, float z, float X, float Y, float Z, float amp, float t, float w, int points, int salt) { n = 0; for (int i = 0; i <= points; i++) { float f = i / (float) points, s = (i % 2 * 2 - 1) * amp * sin(f * PI) * (0.25f + 0.75f * rnd(i + (int) t * 7, salt)); to(mix(x, X, f), mix(y, Y, f) + s, mix(z, Z, f), w * (1 - TEAR)); } rope(m, 2, 0, 0, 1, WHITE, false); }
    /** Splinters of sound: thrown, slowed by the air, gone. */
    private static void bits(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float e, float life, int many, float speed, float size, int lo, int hi, int salt) {
        if (e < 0 || e > life) return; for (int i = 0, k = m.some(many, many / 2); i < k; i++) { float q = e / (life * (0.5f + 0.5f * rnd(i, salt))); if (q >= 1) continue; float a = TAU * (i + rnd(i, salt + 1)) / k, h = rnd(i, salt + 2) * 1.6f - 0.6f, o = (float) Math.sqrt(Math.max(0, 1 - h * h)), v = speed * (0.5f + 0.5f * rnd(i, salt + 3)), vx = (cos(a) * o + dx) * v, vy = (h + dy) * v, vz = (sin(a) * o + dz) * v, f = (1 - (float) Math.exp(-0.2f * e)) / 0.2f, s = size * (1 - 0.6f * q) * 3, X = x + vx * f, Y = Math.max(G + 0.03f, y + vy * f), Z = z + vz * f; if (far(X - m.eye(0), Y - m.eye(1), Z - m.eye(2)) < 2.2f) continue; dash(m, X, Y, Z, vx * s, vy * s, vz * s, 0.045f * size * (1 - q), lo, hi); }
    }
    // ------------------------------------------------------------------ the parts of the magic
    private static void box(MagicMesh m, float x, float y, float z, float yaw, float a, float b, float c, int tone) { float co = cos(yaw), si = sin(yaw); block(m, x, y, z, co, 0, si, 0, 1, 0, a, b, c, OWN, OWN, tone); }
    /** A square of the board lying on the ground, rimmed in gold. */
    private static void square(MagicMesh m, float x, float y, float z, float s, float yaw, int tone) { if (s < 0.03f) return; box(m, x, y, z, yaw, s, 0.04f, s, GOLD); box(m, x, y + 0.035f, z, yaw, s * 0.82f, 0.03f, s * 0.82f, tone); }
    /** A square outline, four bars. */
    private static void frame(MagicMesh m, float x, float y, float z, float s, float w, float yaw, int tone) { if (s < 0.05f || w < 0.01f) return; float co = cos(yaw), si = sin(yaw); for (int k = -1; k <= 1; k += 2) { box(m, x - si * s * k, y, z + co * s * k, yaw, s + w, w, w, tone); box(m, x + co * s * k, y, z + si * s * k, yaw, w, w, s - w, tone); } }
    private static final float PHI = 1.618f;
    private static final float[][] IV = {{-1, PHI, 0}, {1, PHI, 0}, {-1, -PHI, 0}, {1, -PHI, 0}, {0, -1, PHI}, {0, 1, PHI}, {0, -1, -PHI}, {0, 1, -PHI}, {PHI, 0, -1}, {PHI, 0, 1}, {-PHI, 0, -1}, {-PHI, 0, 1}};
    private static final int[][] IF = {{0, 11, 5}, {0, 5, 1}, {0, 1, 7}, {0, 7, 10}, {0, 10, 11}, {1, 5, 9}, {5, 11, 4}, {11, 10, 2}, {10, 7, 6}, {7, 1, 8}, {3, 9, 4}, {3, 4, 2}, {3, 2, 6}, {3, 6, 8}, {3, 8, 9}, {4, 9, 5}, {2, 4, 11}, {6, 2, 10}, {8, 6, 7}, {9, 8, 1}};
    private static final float[] DV = new float[36];
    /** A d20 of radius R, tumbled by a about two axes. Gold faces, dark edges. */
    private static void die(MagicMesh m, float x, float y, float z, float R, float a, float b, int tone) {
        if (R < 0.02f) return; float ca = cos(a), sa = sin(a), cb = cos(b), sb = sin(b), k = R / 1.902f;
        for (int i = 0; i < 12; i++) { float px = IV[i][0] * k, py = IV[i][1] * k, pz = IV[i][2] * k, qy = py * ca - pz * sa, qz = py * sa + pz * ca; DV[i * 3] = px * cb - qy * sb; DV[i * 3 + 1] = px * sb + qy * cb; DV[i * 3 + 2] = qz; }
        for (int f = 0; f < 20; f++) { int i = IF[f][0] * 3, j = IF[f][1] * 3, l = IF[f][2] * 3; float nx = DV[i] + DV[j] + DV[l], ny = DV[i + 1] + DV[j + 1] + DV[l + 1], nz = DV[i + 2] + DV[j + 2] + DV[l + 2], L = 1 / Math.max(1e-4f, far(nx, ny, nz)); nx *= L; ny *= L; nz *= L;
            if (nx * (m.eye(0) - x) + ny * (m.eye(1) - y) + nz * (m.eye(2) - z) <= 0) continue;
            float mx = (DV[i] + DV[j] + DV[l]) / 3, my = (DV[i + 1] + DV[j + 1] + DV[l + 1]) / 3, mz = (DV[i + 2] + DV[j + 2] + DV[l + 2]) / 3; int col = shade(tone, lamp(nx, ny, nz) * (f % 2 == 0 ? 1.1f : 0.92f)), edge = shade(tone, 0.35f);
            for (int q = 0; q < 2; q++) { float s = q == 0 ? 1 : 0.8f, o = q == 0 ? 1 : 1.012f; int c = q == 0 ? edge : col; corner(0, x + (mx + (DV[i] - mx) * s) * o, y + (my + (DV[i + 1] - my) * s) * o, z + (mz + (DV[i + 2] - mz) * s) * o, c); corner(1, x + (mx + (DV[j] - mx) * s) * o, y + (my + (DV[j + 1] - my) * s) * o, z + (mz + (DV[j + 2] - mz) * s) * o, c); corner(2, x + (mx + (DV[l] - mx) * s) * o, y + (my + (DV[l + 1] - my) * s) * o, z + (mz + (DV[l + 2] - mz) * s) * o, c); corner(3, x + (mx + (DV[l] - mx) * s) * o, y + (my + (DV[l + 1] - my) * s) * o, z + (mz + (DV[l + 2] - mz) * s) * o, c); m.face(KIT, false, Q, C); }
        }
    }
    /** A die thrown from a height: it falls, bounces twice and comes to rest. */
    private static void thrownDie(MagicMesh m, float x, float z, float e, float from, float R, float gone, int tone) { if (e < 0 || gone >= 1) return; float q = e / 9, y = q < 1 ? from * (1 - q * q) : q < 1.7f ? from * 0.22f * sin(PI * (q - 1) / 0.7f) : 0, roll = e < 15 ? e * 0.55f : 8.25f; die(m, x, G + R * 0.82f + y, z, R * (1 - gone), roll, roll * 0.7f + 0.4f, tone); }
    /** One sort of game piece: 0 pawn, 2 rook, 4 knight, 6 king; +1 for the crimson one. */
    private static void piece(MagicMesh m, int joint, float x, float y, float z, float s) { if (s > 0.004f) PIECES.part(m, joint, x, y, z, s); }
    private static void coins(MagicMesh m, float x, float y, float z, float e, float life, int many, float out, float up, int salt) { if (e < 0 || e >= life) return; for (int i = 0, k = m.some(many, many / 2); i < k; i++) { float a = TAU * (i + rnd(i, salt)) / k, v = out * (0.4f + 0.8f * rnd(i, salt + 1)) * e, h = y + up * (0.6f + rnd(i, salt + 2)) * e - 0.012f * e * e; box(m, x + cos(a) * v, Math.max(G + 0.05f, h), z + sin(a) * v, a + e * 0.4f, 0.1f, 0.1f, 0.025f, i % 3 == 0 ? SUN : GOLD); } }
    private static void bitsOfGame(MagicMesh m, float x, float y, float z, float e, float life, int many, float speed, int salt) { if (e < 0 || e >= life) return; for (int i = 0, k = m.some(many, many / 2); i < k; i++) { float a = TAU * rnd(i, salt), up = rnd(i, salt + 1) * 2 - 1, fl = (float) Math.sqrt(1 - up * up), d = speed * e * (0.4f + rnd(i, salt + 2)), s = 0.09f * (1 - e / life); box(m, x + cos(a) * fl * d, y + up * d, z + sin(a) * fl * d, a + e * 0.3f, s, s, s, i % 4 == 0 ? CRIM : i % 4 == 1 ? NAVY : i % 4 == 2 ? IVORY : SUN); } }
    private static void ring(MagicMesh m, float y, float R, float w, int mat) { if (w < 0.01f) return; MAT = mat; hoop(m, 0, y, 0, 0, 1, 0, R, 0.04f, 6, 0, w * (own(m, 0, 0) ? 0.45f : 1)); MAT = 0; }
    private static void line(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float bow, float upto, float w, int mat, float t, int salt) { if (upto < 0.04f || w < 0.006f) return; n = 0; int c = m.some(12, 8); for (int i = 0; i <= c; i++) { float q = upto * i / c; to(mix(x0, x1, q), mix(y0, y1, q) + bow * sin(PI * q), mix(z0, z1, q), w * (0.3f + 0.7f * sin(PI * (0.08f + 0.84f * i / c)))); } MAT = mat; rope(m, 3, t, 0.05f, salt, W0, true); MAT = 0; }
    private static float fade(float t, float dur, float n) { return 1 - clamp((t - dur + n) / n); }

    // ------------------------------------------------------------------ the pages
    /** Game Board: squares light in rings outward, pieces drop onto them, one die is thrown in the middle. */
    private static void board(MagicMesh m, float t, float dur, float r) {
        float out = fade(t, dur, 8); boolean own = own(m, 0, 0); float R = Math.max(8, r), cell = 1.9f;
        for (int i = -4; i <= 4; i++) for (int j = -4; j <= 4; j++) { float x = i * cell, z = j * cell, d = far(x, 0, z); if (d > 8.4f || d < 1) continue; float in = ease(clamp((t - d * 1.5f) / 5)) * out; if (in <= 0) continue; if ((i + j & 1) == 0) square(m, x, 0.06f, z, cell * 0.46f * in, 0, NAVY); else frame(m, x, 0.06f, z, cell * 0.38f * in, 0.045f, 0, GOLD); }
        frame(m, 0, 0.1f, 0, R * ease(clamp(t / 14)) * out, 0.12f, 0, SUN);
        for (int i = 0; i < 8; i++) { float a = TAU * i / 8 + 0.39f, q = i % 2 == 0 ? 6.6f : 4.4f, in = clamp((t - 7 - i) / 8), y = (1 - in) * (1 - in) * 6, x = cos(a) * q, z = sin(a) * q; if (in > 0) piece(m, i / 2 * 2 + i % 2, x, y + 0.1f, z, 0.085f * out); air(m, x, z, t - 15 - i); }
        thrownDie(m, own ? 4.2f : 2.4f, own ? -0.8f : 1.0f, t - 6, 5, own ? 0.6f : 0.85f, 1 - out, GOLD);
    }
    private static void air(MagicMesh m, float x, float z, float e) { if (e < 0 || e >= 9) return; frame(m, x, 0.12f, z, 0.5f + e * 0.11f, 0.07f * (1 - e / 9), 0, SUN); }
    /** Monster Toy: the toy chest bursts open and a wind-up monster fish leaps out, then stands as the piece grows. */
    private static void toy(MagicMesh m, float t, float dur) {
        float out = fade(t, dur, 7); boolean own = own(m, 0, 0); float ox = own ? 4.2f : 1.8f, oz = own ? -1.2f : 0, in = ease(clamp(t / 6));
        square(m, ox, 0.06f, oz, 1.7f * in * out, 0, NAVY); frame(m, ox, 0.12f, oz, 2.2f * in * out, 0.08f, t * 0.04f, GOLD);
        PaintFigure.bend(1, -2.0f * ease(clamp((t - 4) / 5)), 0, 0); CHEST.draw(m, ox, 0.1f, oz, 0.075f * in * out, PI, 0, -99, 99, 0.1f, W0); PaintFigure.rest();
        float f = clamp((t - 7) / 20);
        if (f > 0) { float y = 1.0f + 2.6f * sin(PI * Math.min(f, 0.75f)), x = ox - 1.0f * f, z = oz + 2.2f * f; PaintFigure.bend(1, 0.15f + 0.6f * Math.abs(sin(t * 0.55f)), 0, 0); PaintFigure.bend(2, 0, 0.45f * sin(t * 0.8f), 0); PaintFigure.bend(3, 0, 0.6f * sin(t * 0.8f - 1), 0); PaintFigure.bend(4, 0, t * 0.7f, 0); FISH.draw(m, x, y, z, 0.075f * ease(clamp(f * 4)) * out, -PI / 2 - 0.4f, -cos(PI * f) * 0.5f, -99, 99, 0.3f, W0); PaintFigure.rest(); }
        coins(m, ox, 0.8f, oz, t - 6, 18, 16, 0.12f, 0.2f, 2); bitsOfGame(m, ox, 1.0f, oz, t - 6, 14, 14, 0.18f, 4);
        thrownDie(m, ox - 1.4f, oz - 1.8f, t - 3, 3.5f, 0.4f, 1 - out, CRIM);
    }
    /** Temple Shuffle: the squares slide and trade places; arcs show who goes where. */
    private static void shuffle(MagicMesh m, float t, float dur, float r) {
        float out = fade(t, dur, 8); boolean own = own(m, 0, 0); float R = Math.max(5, Math.min(7, r)), q = ease(clamp((t - 6) / 18));
        for (int i = 0; i < 8; i++) { float a = TAU * i / 8 + 0.2f, b = a + (i % 2 == 0 ? 3 : -3) * TAU / 8, d = i % 2 == 0 ? R : R * 0.62f, x0 = cos(a) * d, z0 = sin(a) * d, x1 = cos(b) * d, z1 = sin(b) * d, in = ease(clamp((t - i * 0.6f) / 5)) * out, x = mix(x0, x1, q), z = mix(z0, z1, q), y = 0.1f + (own ? 0.5f : 1.8f) * sin(PI * q);
            frame(m, x0, 0.07f, z0, 0.75f * in, 0.06f, a, GOLD); frame(m, x1, 0.07f, z1, 0.75f * in, 0.06f, b, CRIM); square(m, x, y, z, 0.65f * in, a + q * PI, i % 2 == 0 ? NAVY : CRIM); piece(m, i % 4 * 2 + i % 2, x, y + 0.1f, z, 0.055f * in);
            line(m, x0, 0.2f, z0, x, y, z, 0.5f, q > 0.05f ? 1 : 0, 0.09f * fade(t, 30, 8), i % 2 * 2, t, i); }
        ring(m, 0.1f, R * ease(clamp(t / 10)), 0.16f * out, 0); if (t > 22 && t < 32) frame(m, 0, 0.15f, 0, (t - 22) * 0.7f, 0.1f * (1 - (t - 22) / 10), 0, SUN);
    }
    private static void shuffled(MagicMesh m, float t, float dur) { float out = fade(t, dur, 6); for (int i = 0; i < 4; i++) { float a = TAU * i / 4 + t * 0.35f, d = 1.5f - 0.5f * ease(clamp(t / 8)); square(m, cos(a) * d, 0.3f + 0.45f * i, sin(a) * d, 0.3f * out, a, i % 2 == 0 ? NAVY : CRIM); line(m, cos(a - 1.6f) * d, 0.3f + 0.45f * i, sin(a - 1.6f) * d, cos(a) * d, 0.3f + 0.45f * i, sin(a) * d, 0.2f, 1, 0.07f * out, i % 2 * 2, t, i); } frame(m, 0, 0.08f, 0, 1.3f * out, 0.08f, t * 0.2f, GOLD); bitsOfGame(m, 0, 1.0f, 0, t - 6, 12, 10, 0.12f, 6); }
    /** Initiative: a great d20 is thrown; where it lands the order of turns runs out. */
    private static void initiative(MagicMesh m, float t, float dur, float r) {
        float out = fade(t, dur, 8); boolean own = own(m, 0, 0); float R = Math.max(5, Math.min(8, r)), x = own ? 4.5f : 0, y0 = own ? 0 : 2.4f;
        if (own) thrownDie(m, x, 0, t - 1, 5, 1.1f, 1 - out, GOLD); else thrownDie(m, 0, 2.2f, t - 1, 6, 1.1f, 1 - out, GOLD);
        float hit = t - 10; if (hit > 0) { flash(m, x, 0.8f, 0, own ? 0.8f : 1.2f, hit, IVORY, SUN, 3); bitsOfGame(m, own ? x : 0, 0.8f, own ? 0 : 2.2f, hit, 14, 16, 0.22f, 2); }
        for (int k = 0; k < 2; k++) { float e = t - 10 - k * 5; if (e > 0 && e < 16) frame(m, 0, 0.1f + k * 0.02f, 0, R * ease(e / 14), 0.14f * (1 - e / 16), k * PI / 4, k == 0 ? SUN : CRIM); }
        for (int i = 0; i < 6; i++) { float a = TAU * i / 6 + 0.5f, d = own ? 4.6f : 3.4f, in = ease(clamp((t - 12 - i * 2) / 5)) * out; if (own && cos(a) < -0.2f) continue; square(m, cos(a) * d, 0.07f, sin(a) * d, 0.6f * in, a, i % 2 == 0 ? NAVY : CRIM); piece(m, i % 4 * 2, cos(a) * d, 0.1f, sin(a) * d, 0.05f * in); }
    }
    /** A beaten foe: the hourglass turns over its head and red cards close round it. */
    private static void lost(MagicMesh m, float t, float dur) {
        float out = fade(t, dur, 7), in = ease(clamp(t / 5));
        GLASS.draw(m, 0, 3.0f, 0, 0.07f * in * out, t * 0.05f, PI * ease(clamp((t - 6) / 10)), -99, 99, 0.1f, W0);
        for (int i = 0; i < 4; i++) { float a = PI / 2 * i + t * 0.06f, d = mix(2.8f, 1.25f, ease(clamp(t / 6))), x = cos(a) * d, z = sin(a) * d, h = 0.75f * in * out; box(m, x, h + 0.2f, z, a, 0.05f, h, h * 0.68f, CRIM); box(m, x * 1.06f, h + 0.2f, z * 1.06f, a, 0.02f, h * 0.1f, h * 0.45f, IVORY); }
        frame(m, 0, 0.08f, 0, 1.5f * in * out, 0.1f, PI / 4, CRIM);
    }
    /** Dungeon Master's Verdict: the great gavel strikes its block and the ruling runs over the board. */
    private static void verdict(MagicMesh m, float t, float dur, float r) {
        float out = fade(t, dur, 8); boolean own = own(m, 0, 0); float R = Math.max(5, Math.min(8, r)), s = 0.1f * ease(clamp(t / 3)) * out, x = own ? 5.0f : 2.8f, z = own ? 1.4f : 0.6f, pz = z + 1.6f, hit = t - 8;
        float swing = t < 4 ? mix(0.3f, -0.45f, t / 4) : t < 8 ? mix(-0.45f, 1.57f, (t - 4) * (t - 4) / 16) : 1.57f - 0.3f * sin(PI * clamp((t - 8) / 7));
        GAVEL.part(m, 1, x, 0, pz - 29 * s, s);
        PaintFigure.bend(0, swing, 0, 0); GAVEL.part(m, 0, x, 1.25f, pz - 29 * s - 0.6f, s); PaintFigure.rest();
        if (hit > 0) { flash(m, x, 1.2f, z - 1, own ? 1.0f : 1.6f, hit, IVORY, SUN, 3); for (int k = 0; k < 3; k++) { float e = hit - k * 4; if (e > 0 && e < 18) ring(m, 0.1f, R * ease(e / 15), 0.3f * (1 - e / 18), k % 2 == 0 ? 0 : 2); } bitsOfGame(m, x, 0.8f, z, hit, 16, 18, 0.25f, 4);
            for (int i = 0; i < 6; i++) { float a = TAU * i / 6 + 0.8f, d = R * 0.7f, in = ease(clamp((hit - 4 - i) / 5)) * out; if (own && cos(a) < -0.2f) continue; square(m, cos(a) * d, 0.07f, sin(a) * d, 0.55f * in, a, CRIM); thrownDie(m, cos(a) * d, sin(a) * d, hit - 4 - i, 2.5f, 0.35f, 1 - out, IVORY); } }
    }
    private static void stamped(MagicMesh m, float t, float dur) {
        float out = fade(t, dur, 8), fall = ease(clamp(t / 6)), y = mix(5.5f, 2.3f, fall * fall) + 2 * clamp((t - 14) / 8);
        STAMP.draw(m, 0, y, 0, 0.065f * ease(clamp(t / 2)) * (1 - clamp((t - 16) / 6)), t * 0.03f, 0, -99, 99, 0.1f, W0);
        float hit = t - 6; if (hit > 0) { frame(m, 0, 0.08f, 0, 1.6f * ease(clamp(hit / 4)) * out, 0.14f, PI / 4, CRIM); frame(m, 0, 0.1f, 0, 1.1f * ease(clamp(hit / 4)) * out, 0.09f, 0, SUN); flash(m, 0, 2.1f, 0, 0.9f, hit, IVORY, SUN, 5); ring(m, 0.1f, 2.4f * ease(clamp(hit / 9)), 0.2f * (1 - clamp(hit / 12)), 2); bitsOfGame(m, 0, 1.8f, 0, hit, 12, 14, 0.18f, 7); }
    }
    /** A trap square: brass teeth and a snapping snare. */
    private static void teeth(MagicMesh m, float x, float z, float s, float up, int many, float yaw) { if (s < 0.05f) return; for (int i = 0; i < many; i++) { float a = TAU * i / many + yaw, c = cos(a), d = sin(a), lean = 0.5f * up, h = s * (0.25f + 0.65f * up); block(m, x + c * s * (1 - 0.35f * up), 0.1f + h * 0.5f, z + d * s * (1 - 0.35f * up), -d, 0, c, -c * sin(lean), cos(lean), -d * sin(lean), s * 0.2f, h * 0.55f, s * 0.07f, OWN, OWN, i % 2 == 0 ? IVORY : GOLD); } }
    private static void traps(MagicMesh m, float t, float dur, float r) {
        float out = fade(t, dur, 8); boolean own = own(m, 0, 0); float hide = clamp((t - 24) / 9);
        for (int i = 0; i < 6; i++) { float a = TAU * i / 6 + 0.5f, d = i % 2 == 0 ? 3.4f : 5.0f, x = cos(a) * d, z = sin(a) * d, in = ease(clamp((t - 2 - i * 2) / 5)), s = 0.8f * in * (1 - hide) * out; line(m, own ? 2.0f : 0, own ? 0.1f : 1.0f, 0, x, 0.2f, z, own ? 0.5f : 2.2f, clamp((t - i * 2) / 6), 0.08f * (1 - clamp((t - i * 2 - 8) / 5)), 0, t, i); square(m, x, 0.06f, z, s, a, NAVY); teeth(m, x, z, s, sin(PI * clamp((t - 8 - i * 2) / 14)), 8, a); box(m, x, 0.16f, z, a + PI / 4, s * 0.28f, 0.05f, s * 0.28f, CRIM); if (hide > 0 && hide < 1) frame(m, x, 0.1f, z, 0.8f + hide * 0.4f, 0.05f * (1 - hide), a, SUN); }
        ring(m, 0.1f, 5.6f * ease(clamp((t - 14) / 12)), 0.12f * (1 - clamp((t - 20) / 10)), 0);
    }
    private static void sprung(MagicMesh m, float t, float dur) { float out = fade(t, dur, 8), up = ease(clamp(t / 3)); square(m, 0, 0.06f, 0, 1.2f * out, 0, NAVY); teeth(m, 0, 0, 1.2f * out, up, 10, 0); for (int i = 0; i < 4; i++) { float a = PI / 2 * i + PI / 4; line(m, cos(a) * 1.5f, 0.1f, sin(a) * 1.5f, -cos(a) * 0.25f, 1.1f + 0.2f * i, -sin(a) * 0.25f, 0.6f, ease(clamp((t - 2) / 5)), 0.09f * out, i % 2 * 2, t, i); } flash(m, 0, 1.0f, 0, 0.8f, t - 2, IVORY, SUN, 3); bitsOfGame(m, 0, 0.6f, 0, t - 2, 12, 12, 0.14f, 3); }
    private static void plus(MagicMesh m, float x, float y, float z, float s, int tone) { if (s < 0.015f) return; float ex = m.eye(2) - z, ez = x - m.eye(0), l = 1 / Math.max(1e-4f, far(ex, 0, ez)); ex *= l; ez *= l; block(m, x, y, z, ex, 0, ez, 0, 1, 0, s * 2.6f, s * 0.8f, s * 0.8f, OWN, OWN, tone); block(m, x, y, z, ex, 0, ez, 0, 1, 0, s * 0.8f, s * 2.6f, s * 0.8f, OWN, OWN, tone); }
    /** Health Potion: a great bottle tips and pours its red light down over him and his friends. */
    private static void potion(MagicMesh m, float t, float dur, float r) {
        float out = fade(t, dur, 8), in = ease(clamp(t / 5)), tip = 2.3f * ease(clamp((t - 7) / 8)); boolean own = own(m, 0, 0); float x = own ? 3.0f : -0.2f, y = own ? 1.9f : 3.1f, z = own ? -1.5f : -0.7f, R = Math.max(3, Math.min(4.5f, r));
        BOTTLE.draw(m, x, y, z, 0.05f * in * (1 - clamp((t - 24) / 8)), 0.3f, tip * 0.8f, -99, 99, 0.1f, W0);
        for (int i = 0; i < 3; i++) line(m, x, y + 0.3f, z + 0.8f, own ? 2.2f + i * 0.5f : (i - 1) * 0.5f, 0.1f, own ? (i - 1) * 0.9f : (i - 1) * 0.3f, 0.5f, clamp((t - 11 - i) / 6), 0.08f * (1 - clamp((t - 24) / 7)), 2, t, i);
        for (int k = 0; k < 2; k++) { float e = t - 14 - k * 6; if (e > 0 && e < 16) ring(m, 0.1f, R * ease(e / 13), 0.22f * (1 - e / 16), 2); }
        for (int i = 0, c = m.some(12, 7); i < c; i++) { float q = clamp((t - 14 - rnd(i, 1) * 8) / 14), a = TAU * rnd(i, 2), d = (own ? 2.3f : 0.7f) + rnd(i, 3) * 1.6f; if (q > 0 && q < 1) plus(m, cos(a) * d, 0.2f + 2.4f * q, sin(a) * d, 0.11f * sin(PI * q), i % 3 == 0 ? ROSE : LIME); }
        frame(m, 0, 0.07f, 0, (own ? 2.4f : 1.3f) * in * out, 0.07f, 0, ROSE);
    }
    /** A warp tile: squares turning inside one another, standing light over them. */
    private static void warpTile(MagicMesh m, float x, float y, float z, float t, float s, float out) { float in = ease(clamp(t / 4)) * out; if (in <= 0) return; for (int i = 0; i < 4; i++) frame(m, x, y + 0.02f * i, z, s * (1 - 0.22f * i) * in, 0.05f * s, t * 0.14f * (i % 2 == 0 ? 1 : -1) + i * 0.4f, i % 2 == 0 ? GOLD : AZURE); for (int i = 0; i < 4; i++) { float a = PI / 2 * i + t * 0.1f, q = (t * 0.07f + i * 0.25f) % 1; box(m, x + cos(a) * s * 0.7f, y + q * 1.6f * s, z + sin(a) * s * 0.7f, a, 0.05f * s * (1 - q), 0.2f * s * sin(PI * q), 0.05f * s * (1 - q), AZURE); } }
    private static void warp(MagicMesh m, float t, float dur) {
        float out = fade(t, dur, 5);
        warpTile(m, 1.9f, G + 0.05f, 0, t, 0.8f, 1 - clamp((t - 10) / 8)); warpTile(m, 8.0f, G + 0.05f, 0, t - 3, 1.1f, out);
        for (int i = 0; i < 6; i++) { float q = clamp((t - 2 - i) / 6), x = mix(2.2f, 7.8f, i / 5f); if (q > 0 && q < 1) frame(m, x, G + 0.1f, 0, 0.3f + 0.4f * q, 0.06f * (1 - q), 0, SUN); }
        for (int k = -1; k <= 1; k += 2) line(m, 1.9f, G + 0.3f, k * 0.6f, mix(1.9f, 8, ease(clamp((t - 2) / 8))), G + 0.3f, k * 0.6f, 1.6f, t > 2 ? 1 : 0, 0.1f * (1 - clamp((t - 9) / 8)), k < 0 ? 1 : 0, t, k + 2);
        die(m, mix(1.6f, 8, ease(clamp((t - 2) / 10))), -0.7f + 1.2f * sin(PI * clamp((t - 2) / 10)), 0.7f, 0.22f * out, t * 0.6f, t * 0.4f, AZURE);
        if (t > 11) { flash(m, 8, -0.4f, 0, 1.2f, t - 11, IVORY, SUN, 4); bitsOfGame(m, 8, -0.6f, 0, t - 11, 10, 12, 0.18f, 5); }
    }
    /** Button Mash: the arcade button is hammered and four dice shoot out one after another. */
    private static void mash(MagicMesh m, float t, float dur, float len) {
        float out = fade(t, dur, 4), L = Math.max(4, len), press = Math.abs(sin(t * PI / 3)); int hue = (int) (t / 3) % 4;
        BUTTON.part(m, 0, 1.6f - 0.06f * press, -0.75f, 0.85f, 0.022f * ease(clamp(t / 3)) * out); BUTTON.part(m, 1 + hue, 1.6f - 0.12f * press, -0.75f, 0.85f, 0.022f * ease(clamp(t / 3)) * out);
        for (int i = 0; i < 4; i++) { float e = t - 2 - i * 3; if (e < 0 || e > 7) continue; float f = e / 6, x = mix(1.9f, L, Math.min(1, f)), y = mix(-0.6f, -0.2f, Math.min(1, f)) + 0.25f * sin(PI * clamp(f)) * (i % 2 == 0 ? 1 : -1), z = mix(0.7f, 0, clamp(f * 2)); int c = i == 0 ? CRIM : i == 1 ? AZURE : i == 2 ? LIME : GOLD; die(m, x, y, z, 0.2f, e * 0.8f, e * 0.5f, c); line(m, Math.max(1.7f, x - 1.8f), y, z + 0.05f, x - 0.2f, y, z, 0, 1, 0.07f * (1 - clamp((e - 4) / 3)), i % 4, t, i); }
        for (int i = 0; i < 3; i++) { float e = (t + i * 2) % 6; if (t < 12) frame(m, 1.6f, -0.75f, 0.85f, 0.25f + e * 0.07f, 0.02f * (1 - e / 6), 0, SUN); }
    }
    private static void crit(MagicMesh m, float t, float dur, float p) { float out = fade(t, dur, 7); flash(m, 0, 0.2f, 0, 1.1f, t, IVORY, SUN, 2); die(m, 0, 0.5f + 0.9f * ease(clamp(t / 6)), 0, 0.42f * ease(clamp(t / 2)) * out, t * 0.45f * (1 - clamp(t / 14)), t * 0.3f * (1 - clamp(t / 14)), GOLD); for (int i = 0; i < 8; i++) { float a = TAU * i / 8 + 0.3f, ex = m.eye(2), ez = -m.eye(0), l = 1 / Math.max(1e-4f, far(ex, 0, ez)); ex *= l; ez *= l; float e = ease(clamp(t / 6)); line(m, ex * cos(a) * 0.5f, 0.2f + sin(a) * 0.5f, ez * cos(a) * 0.5f, ex * cos(a) * (0.6f + e), 0.2f + sin(a) * (0.6f + e), ez * cos(a) * (0.6f + e), 0, 1, 0.1f * (1 - clamp((t - 4) / 8)), i % 2 == 0 ? 0 : 2, t, i); } bitsOfGame(m, 0, 0.2f, 0, t, 14, 16, 0.16f, 9); }
    /** Skip Turn: a card with a ban is flicked at the foe; an hourglass lies down over it and it is frozen in a square cage. */
    private static void skip(MagicMesh m, float t, float dur, float len) {
        float out = fade(t, dur, 6), L = Math.max(3.5f, len), f = ease(clamp((t - 1) / 7));
        if (f < 1) { float x = mix(1.5f, L, f), z = mix(0.6f, 0, f); block(m, x, -0.45f + 0.4f * f, z, cos(t), 0, sin(t), 0, 1, 0, 0.04f, 0.36f, 0.25f, OWN, OWN, CRIM); line(m, HX, HY, HZ, x, -0.45f + 0.4f * f, z, 0.3f, 1, 0.07f, 2, t, 1); return; }
        float e = t - 8, in = ease(clamp(e / 4)) * out;
        flash(m, L - 0.2f, 0, 0, 0.9f, e, IVORY, SUN, 3);
        for (int i = 0; i < 4; i++) { float a = PI / 2 * i + PI / 4, x = L + cos(a) * 0.9f, z = sin(a) * 0.9f; box(m, x, -0.35f, z, 0, 0.06f, 1.2f * in, 0.06f, GOLD); }
        for (int k = 0; k < 3; k++) frame(m, L, -1.5f + 1.15f * k, 0, 0.66f * in, 0.05f * in, 0, k == 1 ? CRIM : GOLD);
        GLASS.draw(m, L, 1.55f, 0, 0.038f * in, t * 0.08f, PI / 2 * ease(clamp(e / 8)), -99, 99, 0.1f, W0);
    }
    private static final int[] HUES = {CRIM, AZURE, LIME, GOLD, 0xFFB060FF};
    /** Combo Chain: hit after hit along the run, each a new colour, the last the largest. */
    private static void combo(MagicMesh m, float t, float dur, float len) {
        float L = Math.max(7, Math.min(9, len));
        line(m, 1.8f, -0.7f, 0, mix(1.8f, L, ease(clamp(t / 12))), -0.7f, 0, 0, 1, 0.13f * (1 - clamp((t - 14) / 7)), 0, t, 2);
        for (int i = 0; i < 5; i++) { float e = t - 1 - i * 3, x = mix(2.6f, L, i / 4f), z = (i % 2 == 0 ? 0.45f : -0.45f), y = -0.5f + 0.3f * (i % 3); if (e < 0 || e > 10) continue; float s = (i == 4 ? 1.1f : 0.6f) * ease(clamp(e / 3)); flash(m, x, y, z, s, e, IVORY, SUN, i);
            for (int k = 0; k < 4; k++) { float a = PI / 2 * k + PI / 4 + i * 0.5f, d = s * (0.4f + e * 0.11f); box(m, x, y + sin(a) * d, z + cos(a) * d, 0, 0.05f, 0.11f * s * (1 - e / 10) + 0.02f, 0.11f * s * (1 - e / 10) + 0.02f, HUES[i]); }
            die(m, x, y + 0.55f + e * 0.05f, z, 0.17f * (1 - clamp((e - 6) / 4)), e * 0.5f, e * 0.3f, HUES[i]); }
        bitsOfGame(m, L, -0.3f, 0, t - 13, 12, 18, 0.2f, 8);
    }
    /** A soft flat cube of fog. */
    private static void puff(MagicMesh m, float x, float y, float z, float yaw, float s, int tone) { float co = cos(yaw), si = sin(yaw); for (int f = 0; f < 6; f++) { int ax = f / 2; float d = f % 2 == 0 ? 1 : -1, nx = ax == 0 ? co * d : ax == 2 ? -si * d : 0, ny = ax == 1 ? d : 0, nz = ax == 0 ? si * d : ax == 2 ? co * d : 0; if (nx * (m.eye(0) - x) + ny * (m.eye(1) - y) + nz * (m.eye(2) - z) <= s) continue; int col = shade(tone, lamp(nx, ny, nz) * 1.15f); for (int k = 0; k < 4; k++) { float a = k == 1 || k == 2 ? s : -s, b = k > 1 ? s : -s, lx = ax == 0 ? d * s : a, ly = ax == 1 ? d * s * 0.75f : ax == 0 ? b * 0.75f : b * 0.75f, lz = ax == 2 ? d * s : ax == 1 ? b : a; if (ax == 0) { lz = a; ly = b * 0.75f; } corner(k, x + co * lx - si * lz, y + ly, z + si * lx + co * lz, col); } m.face(KIT, false, Q, C); } }
    /** Fog of War: blocks of fog roll out and cover the squares of the map. */
    private static void fog(MagicMesh m, float t, float dur, float r) {
        float out = fade(t, dur, 12); boolean own = own(m, 0, 0); float R = Math.max(5, Math.min(6.5f, r));
        frame(m, 0, 0.08f, 0, R * ease(clamp(t / 8)) * out, 0.1f, 0, NAVY);
        for (int i = 0, c = m.some(30, 18); i < c; i++) { float a = TAU * i / c + rnd(i, 1) * 0.4f + t * 0.006f, d = (own ? 2.8f : 1.4f) + (R - (own ? 2.8f : 1.4f)) * rnd(i, 2), in = ease(clamp((t - d * 1.4f) / 7)) * out, s = (0.35f + 0.35f * rnd(i, 3)) * in, x = cos(a) * d, z = sin(a) * d, y = s * 0.7f + 0.12f * sin(t * 0.1f + i);
            if (s < 0.05f) continue; int tone = i % 3 == 0 ? 0xC8CFCBE4 : i % 3 == 1 ? 0xC8F2F0FA : 0xC8A8A2C4; puff(m, x, y, z, a, s, tone); puff(m, x + s * 0.7f, y + s * 0.55f, z - s * 0.3f, a + 0.7f, s * 0.55f, tone); puff(m, x - s * 0.6f, y - s * 0.2f, z + s * 0.5f, a - 0.5f, s * 0.6f, tone); if (i % 5 == 0) frame(m, x, 0.07f, z, 0.55f * in, 0.04f, 0, NAVY); }
        for (int k = 0; k < 2; k++) { float e = t - k * 8; if (e > 0 && e < 18) ring(m, 0.12f, R * ease(e / 15), 0.2f * (1 - e / 18), 1); }
    }
    /** Loot Drop: chests spring from the ground round him, coins and dice shower out, a little of it flies back. */
    private static void loot(MagicMesh m, float t, float dur, float r) {
        float out = fade(t, dur, 8); boolean own = own(m, 0, 0);
        for (int i = 0; i < 5; i++) { float a = TAU * i / 5 + 0.6f, d = own ? 4.0f : 2.8f, x = cos(a) * d, z = sin(a) * d, e = t - 1 - i * 1.5f; if (e < 0 || (own && cos(a) < -0.3f)) continue; float hop = 1.3f * sin(PI * clamp(e / 8)); PaintFigure.bend(1, -2.1f * ease(clamp((e - 5) / 4)), 0, 0); CHEST.draw(m, x, hop + 0.08f, z, 0.055f * ease(clamp(e / 4)) * out, (float) Math.atan2(-x, -z), 0, -99, 99, 0.1f, W0); PaintFigure.rest(); square(m, x, 0.06f, z, 0.7f * ease(clamp(e / 4)) * out, a, NAVY); coins(m, x, 0.7f, z, e - 7, 18, 9, 0.09f, 0.19f, i); flash(m, x, 0.9f, z, 0.6f, e - 6, IVORY, SUN, i); if (e > 14) { float q = clamp((e - 14) / 8); if (q < 1) plus(m, mix(x, 0, q), 0.8f + sin(PI * q), mix(z, 0, q), 0.1f, LIME); } }
        ring(m, 0.1f, 5 * ease(clamp(t / 12)), 0.2f * (1 - clamp((t - 8) / 14)), 0); ring(m, 0.1f, (own ? 2.2f : 1.0f), 0.1f * ease(clamp((t - 18) / 5)) * out, 3);
    }
    /** Boss Arena: walls of board squares slam up round the spot, a tower at each corner, pulses inside. */
    private static void arena(MagicMesh m, float t, float dur, float r) {
        float out = fade(t, dur, 10), R = Math.max(5, Math.min(6, r));
        frame(m, 0, 0.1f, 0, R * ease(clamp(t / 8)) * out, 0.16f, 0, GOLD); frame(m, 0, 0.09f, 0, R * 0.55f * ease(clamp(t / 10)) * out, 0.07f, PI / 4, CRIM);
        for (int side = 0; side < 4; side++) { float a = PI / 2 * side, c = cos(a), s = sin(a); for (int i = -2; i <= 2; i++) { float x = c * R - s * i * R * 0.34f, z = s * R + c * i * R * 0.34f, up = ease(clamp((t - 3 - Math.abs(i) * 2) / 7)) * out, h = ((i & 1) == 0 ? 0.75f : 1.05f) * up * (own(m, 0, 0) ? 0.45f : 1); if (h < 0.05f || far(x - m.eye(0), 0, z - m.eye(2)) < 2.5f) continue; box(m, x, h, z, a, 0.08f, h, R * 0.14f, (i & 1) == 0 ? NAVY : CRIM); box(m, x, h * 2 + 0.07f, z, a, 0.14f, 0.08f, R * 0.15f, GOLD); } }
        for (int i = 0; i < 4; i++) { float a = PI / 2 * i + PI / 4, x = cos(a) * R * 1.41f, z = sin(a) * R * 1.41f, in = ease(clamp((t - 2) / 9)); piece(m, 2 + i % 2, x, (in - 1) * 3, z, 0.11f * out); }
        for (float e0 = 10; e0 < dur - 14; e0 += 10) { float e = t - e0; if (e > 0 && e < 9) ring(m, 0.12f, R * e / 9, 0.25f * (1 - e / 9), 2); }
        for (int i = 0; i < 3; i++) { float a = TAU * i / 3 + t * 0.05f; die(m, cos(a) * R * 0.7f, 2.9f + 0.2f * sin(t * 0.15f + i * 2), sin(a) * R * 0.7f, 0.4f * ease(clamp((t - 8) / 6)) * out, t * 0.12f + i, t * 0.07f, i == 0 ? GOLD : i == 1 ? CRIM : IVORY); }
    }
    /** Random Encounter: a board opens under them; monsters stand up out of the squares and each die rolls. */
    private static void encounter(MagicMesh m, float t, float dur, float r) {
        float out = fade(t, dur, 8); boolean own = own(m, 0, 0);
        for (int i = -2; i <= 2; i++) for (int j = -2; j <= 2; j++) { float d = far(i, 0, j), in = ease(clamp((t - d * 2) / 5)) * out; if (in > 0 && !(i == 0 && j == 0)) { if ((i + j & 1) == 0) square(m, i * 1.6f, 0.06f, j * 1.6f, 0.76f * in, 0, NAVY); else square(m, i * 1.6f, 0.06f, j * 1.6f, 0.76f * in, 0, CRIM); } }
        for (int i = 0; i < 3; i++) { float a = TAU * i / 3 + 1.1f, x = own ? 5.0f + i % 2 : cos(a) * 2.6f, z = own ? (i - 1) * 2.4f : sin(a) * 2.6f, in = ease(clamp((t - 8 - i * 3) / 7)); MINIS.part(m, i, x, (in - 1) * 1.6f + 0.1f, z, 0.075f * out * (in > 0 ? 1 : 0)); if (t > 9 + i * 3) air(m, x, z, t - 9 - i * 3); thrownDie(m, x * 0.55f, z * 0.55f, t - 14 - i * 2, 3.5f, 0.36f, 1 - out, i == 0 ? CRIM : i == 1 ? IVORY : GOLD); }
        frame(m, 0, 0.1f, 0, 4.2f * ease(clamp(t / 10)) * out, 0.12f, 0, SUN);
    }
    /** Final Boss Raid: 0-30 the arena is laid; 30-100 walls and towers, the boss pieces rise, dice gather overhead; 100-130 still; 130 they fall in three pulses. */
    private static void raid(MagicMesh m, float t, float dur, float r) {
        float after = t - 130, end = fade(t, dur, 28), tm = t < 100 ? t : t < 130 ? 100 : t - 30; boolean own = own(m, 0, 0), lo = m.detail() < 0.6f; float R = Math.max(10, Math.min(13, r * 0.75f));
        for (int i = -5; i <= 5; i++) for (int j = -5; j <= 5; j++) { float x = i * 2.6f, z = j * 2.6f, d = far(x, 0, z); if ((i + j & 1) != 0 || d > R + 1 || d < 2) continue; float in = ease(clamp((t - d * 2) / 8)) * end; if (in > 0) square(m, x, 0.06f, z, 1.2f * in, 0, NAVY); }
        frame(m, 0, 0.12f, 0, R * ease(clamp(t / 28)) * end, 0.25f, 0, GOLD); frame(m, 0, 0.11f, 0, R * ease(clamp((t - 8) / 28)) * end, 0.14f, PI / 4, CRIM);
        for (int i = 0; i < 8; i++) { float a = TAU * i / 8 + 0.39f, x = cos(a) * R, z = sin(a) * R, in = ease(clamp((tm - 30 - i * 3) / 22)); if (in <= 0) continue; piece(m, i % 4 * 2 + i % 2, x, (in - 1) * 4, z, 0.14f * end); }
        float boss = ease(clamp((tm - 50) / 45)) * end; if (boss > 0.02f) MINIS.part(m, 2, own ? 14 : 0, own ? (boss - 1) * 2 : (boss - 1) * 2 + 2.6f, 0, (own ? 0.22f : 0.28f) * boss);
        for (int i = 0, c = lo ? 6 : 10; i < c; i++) { float a = TAU * i / c + tm * 0.018f, d = own ? 6.5f : R * 0.55f, in = ease(clamp((tm - 40 - i * 4) / 14)) * end; if (in <= 0) continue; float fall = clamp((after - i % 3 * 12) / 8), y = mix(6.5f + 0.4f * sin(tm * 0.1f + i), 0.7f, fall * fall), x = cos(a) * d, z = sin(a) * d; die(m, x, y, z, (own ? 0.5f : 0.8f) * in, tm * 0.08f + i, tm * 0.05f, i % 3 == 0 ? CRIM : i % 3 == 1 ? IVORY : GOLD); if (fall >= 1) { float e = after - i % 3 * 12 - 8; flash(m, x, 0.9f, z, 1.5f, e, IVORY, SUN, i); bitsOfGame(m, x, 0.7f, z, e, 14, 8, 0.22f, i); } }
        if (after >= 0) for (int k = 0; k < 3; k++) { float e = after - k * 12; if (e >= 0 && e < 22) { frame(m, 0, 0.2f, 0, R * ease(e / 16), 0.4f * (1 - e / 22), k * 0.4f, k == 1 ? CRIM : SUN); ring(m, 0.14f, R * 1.1f * ease(e / 18), 0.6f * (1 - e / 22), k % 2 == 0 ? 0 : 2); } }
    }
}
