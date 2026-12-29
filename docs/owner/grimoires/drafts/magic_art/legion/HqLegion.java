package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Legion Magic: a chess army of ivory and crimson armour. Soldiers, a mounted knight, the great lance, the banner, the rook's wall, the Empress. */
final class HqLegion extends MagicArt {
    private static final String[] PAGES = {"legion_strike", "pawn_march", "muster_soldiers", "knight_gambit", "soldier_snare", "commanders_banner", "rook_barricade", "blink_castling", "gehenna_game", "endless_domination", "end_empress", "bishops_reach", "queens_charge", "checkmate_field"};
    private static final int STRIKE = 0, MARCH = 1, MUSTER = 2, GAMBIT = 3, SNARE = 4, BANNER = 5, WALL = 6, CASTLING = 7, GEHENNA = 8, DOMINION = 9, EMPRESS = 10, BISHOP = 11, QUEEN = 12, CHECKMATE = 13;
    @Override String[] pages() { return PAGES; }
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        clear(); G = -1.55f; switch (spell) { case STRIKE -> strike(m, t, dur, len); case MARCH -> march(m, t, dur, len); case GAMBIT -> gambit(m, t, dur, len); case CASTLING -> castling(m, t, dur, len); case DOMINION -> lunge(m, t, dur, len); case EMPRESS -> merge(m, t, dur, len); case BISHOP -> bishop(m, t, dur, len); case QUEEN -> queen(m, t, dur, len); default -> { return false; } } return true;
    }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        clear(); G = 0.03f; switch (spell) { case MUSTER -> muster(m, t, dur); case SNARE -> snare(m, t, dur, r); case BANNER -> banner(m, t, dur, r); case WALL -> wall(m, t, dur, r); case CASTLING -> swap(m, t, dur, r); case GEHENNA -> gehenna(m, t, dur, r); case DOMINION -> domination(m, t, dur, r); case EMPRESS -> empress(m, t, dur, r); case CHECKMATE -> checkmate(m, t, dur, r); default -> { return false; } } return true;
    }
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        clear(); G = -0.95f; switch (spell) { case STRIKE -> planted(m, t, dur); case MARCH -> bash(m, t, dur); case GAMBIT -> horseshoe(m, t, dur); default -> { return false; } } return true;
    }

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
    private static final PaintFigure PAWN = figure("legion_pawn"), ROOK = figure("legion_rook"), QUEENF = figure("legion_queen"), RIDER = figure("legion_rider"), LANCE = figure("legion_lance"), FLAG = figure("legion_banner"), BRICK = figure("legion_brick"), MERLON = figure("legion_merlon"), GIANT = figure("legion_colossus"), SHIELD = figure("legion_shield"), STEED = figure("legion_steed");
    private static final PaintFigure[] SMALL = {figure("legion_sp"), figure("legion_sr"), figure("legion_sn"), figure("legion_sb"), figure("legion_sq"), figure("legion_sk")};
    private static PaintFigure figure(String name) { return new PaintFigure(name, KIT); }
    private static void clear() { n = 0; g = 0; TEAR = 0; HAIR = 0.72f; MAT = 0; PaintFigure.rest(); }
    private static final int[] HOST = {0, 1, 2, 3, 4, 5, 3, 1};
    private static final int W0 = 0xFFFFFFFF, IVORY = 0xFFF2E6E2, EBONY = 0xFF4A3050, CRIMSON = 0xFFE0203F, GOLD = 0xFFE8B848, SUN = 0xFFFFFCE6, ROSE = 0xFFFF8090, SHADE = 0xFF9A80B4;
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
    // ------------------------------------------------------------------ pieces
    private static void box(MagicMesh m, float x, float y, float z, float yaw, float a, float b, float c, int tone) { float co = cos(yaw), si = sin(yaw); block(m, x, y, z, co, 0, si, 0, 1, 0, a, b, c, OWN, OWN, tone); }
    private static float fade(float t, float dur, float n) { return 1 - clamp((t - dur + n) / n); }
    private static void line(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float bow, float upto, float w, int mat, float t, int salt) { if (upto < 0.04f || w < 0.006f) return; n = 0; int c = m.some(12, 8); for (int i = 0; i <= c; i++) { float q = upto * i / c; to(mix(x0, x1, q), mix(y0, y1, q) + bow * sin(PI * q), mix(z0, z1, q), w * (0.3f + 0.7f * sin(PI * (0.08f + 0.84f * i / c)))); } MAT = mat; rope(m, 3, t, 0.05f, salt, W0, true); MAT = 0; }
    private static void ring(MagicMesh m, float x, float y, float z, float R, float w, int mat) { if (w < 0.008f) return; MAT = mat; hoop(m, x, y, z, 0, 1, 0, R, 0.04f, 6, 0, w * (own(m, x, z) ? 0.45f : 1)); MAT = 0; }
    private static void facing(MagicMesh m, float R, float w, int mat) { if (w < 0.008f) return; float ex = m.eye(0), ez = m.eye(2), l = 1 / Math.max(1e-4f, far(ex, 0, ez)); MAT = mat; hoop(m, 0, 0.1f, 0, -ex * l, 0, -ez * l, R, 0.03f, 6, 0, w); MAT = 0; }
    private static void rays(MagicMesh m, float x, float y, float z, float e, float R, int many, float w, int mat, int mat2, float t) { if (e < 0 || e > 12) return; float ex = m.eye(2) - z, ez = x - m.eye(0), l = 1 / Math.max(1e-4f, far(ex, 0, ez)); ex *= l; ez *= l; float q = ease(clamp(e / 5)); for (int i = 0; i < many; i++) { float a = TAU * i / many + 0.3f, c = cos(a), s = sin(a), d0 = R * (0.3f + 0.6f * q), d1 = R * (0.5f + (i % 2 == 0 ? 1.0f : 0.6f) * q); line(m, x + ex * c * d0, y + s * d0, z + ez * c * d0, x + ex * c * d1, y + s * d1, z + ez * c * d1, 0, 1, w * (1 - clamp((e - 4) / 8)), i % 2 == 0 ? mat : mat2, t, i); } }
    private static void cubes(MagicMesh m, float x, float y, float z, float e, float life, int many, float speed, int tone, int salt) { if (e < 0 || e >= life) return; for (int i = 0, k = m.some(many, many / 2); i < k; i++) { float a = TAU * rnd(i, salt), up = rnd(i, salt + 1) * 2 - 1, fl = (float) Math.sqrt(1 - up * up), d = speed * e * (0.4f + rnd(i, salt + 2)), s = 0.085f * (1 - e / life); box(m, x + cos(a) * fl * d, y + up * d - 0.006f * e * e, z + sin(a) * fl * d, a + e * 0.3f, s, s, s, i % 3 == 0 ? SUN : tone); } }
    private static int tone(int rgb, float k) { return (k >= 0.999f ? 255 : (int) (clamp(k) * 19)) << 24 | rgb & 0xFFFFFF; }
    /** 0 where a figure would stand on your own camera, 1 from three blocks off. */
    private static float near(MagicMesh m, float x, float z) { return ease(clamp((far(x - m.eye(0), 0, z - m.eye(2)) - 1.5f) / 1.3f)); }
    /** A soldier on its feet: step swings the legs, right and left raise the arms, form 0..1 builds it from the ground up. */
    private static void soldier(MagicMesh m, PaintFigure f, float x, float y, float z, float size, float yaw, float step, float right, float left, float tip, float form, float keep, int rgb) {
        keep *= near(m, x, z); if (keep <= 0.02f || form <= 0.02f || size <= 0.002f) return;
        PaintFigure.rest(); if (step != 0) { PaintFigure.bend(1, step, 0, 0); PaintFigure.bend(2, -step, 0, 0); } PaintFigure.bend(3, right, 0, 0); PaintFigure.bend(4, left, 0, 0);
        f.draw(m, x, y, z, size, yaw, tip, -99, form >= 1 ? 99 : 62 * size * form, 0.1f, tone(rgb, keep)); PaintFigure.rest(); }
    private static void prop(MagicMesh m, PaintFigure f, float x, float y, float z, float size, float yaw, float tip, float keep) { if (keep <= 0.02f || size <= 0.002f) return; PaintFigure.rest(); f.draw(m, x, y, z, size, yaw, tip, -99, 99, 0.1f, tone(W0, keep)); }
    /** One square of the board, lying flat. */
    private static void tile(MagicMesh m, float x, float y, float z, float half, float turn, int rgb) { if (half > 0.03f) box(m, x, y, z, turn, half, 0.035f, half, rgb | 0xFF000000); }
    private static void patch(MagicMesh m, float x, float y, float z, int c, float cell, float open) { for (int i = 0; i < c; i++) for (int j = 0; j < c; j++) { float ox = (i - (c - 1) * 0.5f) * cell, oz = (j - (c - 1) * 0.5f) * cell; tile(m, x + ox, y, z + oz, cell * 0.48f * ease(clamp(open * 2 - (Math.abs(ox) + Math.abs(oz)) / (c * cell))), 0, (i + j & 1) == 0 ? IVORY : EBONY); } }
    /** The red cold flame that stands off a soldier of mana. */
    private static void aura(MagicMesh m, float x, float y, float z, float r, float high, float t, int seed, float on) { on *= near(m, x, z); if (on <= 0.05f) return; for (int k = 0, c = m.some(4, 3); k < c; k++) { float a = TAU * k / c + seed, h = high * (0.65f + 0.35f * sin(t * 0.5f + k * 2.1f)); line(m, x + cos(a) * r, y, z + sin(a) * r, x + cos(a) * r * 0.6f, y + h, z + sin(a) * r * 0.6f, 0, 1, 0.1f * on, k % 2 == 0 ? 0 : 2, t, k); } }
    private static void shock(MagicMesh m, float x, float y, float z, float R, float open, float w, int mat) { if (open > 0 && open < 1) ring(m, x, y, z, R * ease(open), w * (1 - open), mat); }
    private static void streamer(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float w, float t, int k, float on) { if (on <= 0.05f) return; n = 0; for (int i = 0; i <= 10; i++) { float f = i / 10f, wv = 0.4f * f * sin(f * 9 - t * 1.4f + k); to(mix(x1, x0, f), mix(y1, y0, f) + wv * 0.6f, mix(z1, z0, f) + wv, w * (1 - 0.8f * f) * on); } MAT = k % 3 == 2 ? 3 : 0; rope(m, 3, t, 0.03f, k, W0, true); MAT = 0; }

    // ------------------------------------------------------------------ the pages
    /** Legion Strike: a soldier at your shoulder throws his great lance; pennants stream behind it. */
    private static void strike(MagicMesh m, float t, float dur, float len) { float L = Math.max(5, len), out = fade(t, dur, 4), x = Math.min(L, 1.6f * t + 1.4f), f = x / L, z = 1.7f * (1 - f * f * f), y = -0.2f + 0.5f * sin(PI * f), th = ease(clamp((t - 1) / 3));
        soldier(m, PAWN, 1.2f + 0.4f * th, G, 2.4f, 0.047f, PI / 2, 0.5f * th, mix(-0.6f, 1.5f, th), -0.5f, 0.2f * th, ease(clamp(t / 2)), 1 - clamp((t - 8) / 5), W0);
        prop(m, LANCE, x, y, z, 0.075f * (0.5f + 0.5f * ease(clamp(t / 2))), PI / 2, 0, out);
        for (int k = 0; k < 3; k++) { float a = TAU * k / 3 + t * 0.5f; streamer(m, Math.max(1.2f, x - 9), y + 1.2f * sin(a), z + 1.5f * cos(a), x - 1, y + 0.25f * sin(a), z + 0.25f * cos(a), 0.12f, t, k, out); }
        for (int k = 0; k < 10; k++) { float at = 3 + k * 1.7f; if (at > x) break; float age = (x - at) / 1.6f, up = sin(PI * clamp(age / 13)), side = k % 2 == 0 ? 1 : -1; float s = 0.3f * up * out; if (s > 0.03f) box(m, at, G + 2.4f * up, side * (0.9f + 1.8f * ease(clamp(age / 9))), age * 0.3f * side + k, s, s * 0.3f, s, (k % 2 == 0 ? IVORY : CRIMSON)); }
        for (int k = 0; k < 6; k++) { float a = TAU * k / 6 + t * 0.12f, q = 0.5f + 0.5f * ease(clamp(t / 6)), s = 0.14f * (1 - clamp((t - 4) / 5)); if (s > 0.02f) box(m, 1.8f, -0.4f + sin(a) * q, 0.7f + cos(a) * q, a, 0.03f, s, s, k % 2 == 0 ? IVORY : CRIMSON); } }
    private static void planted(MagicMesh m, float t, float dur) { float out = fade(t, dur, 7), in = ease(clamp(t / 3)), lean = 1.15f, s = 0.085f, reach = 40 * s;
        prop(m, LANCE, -cos(lean) * reach - (1 - in) * 1.5f, G + sin(lean) * reach + (1 - in) * 2, 0, s, PI / 2, lean, out);
        flash(m, 0, -0.3f, 0, 1.2f, t - 2, SUN, CRIMSON, 2); shock(m, 0, G + 0.1f, 0, 2.6f, (t - 2) / 14, 0.35f, 0); shock(m, 0, G + 0.14f, 0, 1.8f, (t - 5) / 14, 0.25f, 3);
        for (int i = 0; i < 8; i++) { float a = TAU * i / 8 + 0.2f; line(m, cos(a) * 0.6f, G + 0.05f, sin(a) * 0.6f, cos(a) * 2.0f, G + 0.9f + (i % 2) * 0.5f, sin(a) * 2.0f, 0.3f, ease(clamp((t - 2) / 5)), 0.15f * (1 - clamp((t - 9) / 9)), i % 2 == 0 ? 0 : 3, t, i); }
        for (int i = 0; i < 10; i++) { float a = TAU * i / 10, e = clamp((t - 2) / 12), d = 0.6f + 1.6f * ease(e), sz = 0.2f * out * (t > 2 ? 1 : 0); if (sz > 0.03f) box(m, cos(a) * d, G + 0.05f + 1.4f * sin(PI * e) * (0.4f + rnd(i, 3)), sin(a) * d, a + e * 4, sz, sz * 0.3f, sz, i % 2 == 0 ? IVORY : EBONY); }
        streamer(m, -1.9f, 0.9f, 1.3f, -0.9f, 1.4f, 0, 0.35f * in, t, 1, out); }
    /** Pawn March: five pawns step out in a wedge and march down the line. */
    private static void march(MagicMesh m, float t, float dur, float len) { float L = Math.max(6, len), out = fade(t, dur, 5);
        for (int i = 0; i < 5; i++) { int row = (i + 1) / 2; float z = i == 0 ? 0 : (i % 2 == 1 ? -1 : 1) * row * 1.25f, x = Math.min(L - row * 0.9f, 2.6f - row * 0.5f + Math.max(0, t - 3 - row) * 0.55f), form = ease(clamp((t - row) / 4)), hop = Math.abs(sin(t * 0.9f + i)) * 0.12f;
            if (i == 0) z = -1.5f * (1 - clamp((x - 3) / 4)) * 0; soldier(m, SMALL[0], x, G + hop, z, 0.038f, PI / 2, sin(t * 0.9f + i) * 0.55f, 1.2f, 0.5f, 0.06f, form, out, W0);
            if (form > 0.1f) { tile(m, x - 0.9f, G + 0.04f, z, 0.3f * out, 0, i % 2 == 0 ? CRIMSON : IVORY); line(m, Math.max(1.6f, x - 3), G + 0.08f, z, x - 0.4f, G + 0.08f, z, 0, form, 0.09f * out, 0, t, i); } }
        line(m, 2, G + 0.1f, -2.9f, 2 + 0.55f * t, G + 0.1f, -2.9f, 0, 1, 0.07f * out, 1, t, 8); line(m, 2, G + 0.1f, 2.9f, 2 + 0.55f * t, G + 0.1f, 2.9f, 0, 1, 0.07f * out, 1, t, 9); }
    private static void bash(MagicMesh m, float t, float dur) { float out = fade(t, dur, 6), in = ease(clamp(t / 2)), push = 0.5f * sin(PI * clamp(t / 6));
        prop(m, SHIELD, -0.7f + push, 0.15f, 0, 0.055f * (0.6f + 0.4f * in), PI / 2, 0, out);
        flash(m, 0, 0.2f, 0, 1.2f, t, SUN, CRIMSON, 3); rays(m, 0, 0.2f, 0, t, 1.3f, 10, 0.13f, 0, 3, t); shock(m, 0, G + 0.1f, 0, 2.4f, t / 12, 0.3f, 0);
        cubes(m, 0, 0.2f, 0, t, 13, 14, 0.17f, CRIMSON, 4); }
    /** Muster Soldiers: the board opens ahead and three soldiers rise out of it. */
    private static void muster(MagicMesh m, float t, float dur) { float out = fade(t, dur, 7); patch(m, 0, 0.04f, 0, 6, 0.75f, ease(clamp(t / 8)) * out);
        for (int i = 0; i < 3; i++) { float z = (i - 1) * 1.55f, e = t - 3 - Math.abs(i - 1) * 2, up = ease(clamp(e / 10)); if (e < 0) continue; PaintFigure f = i == 1 ? ROOK : PAWN; float salute = ease(clamp((e - 12) / 4));
            soldier(m, f, 0, 0, z, i == 1 ? 0.056f : 0.048f, -PI / 2, 0, mix(0.1f, 1.5f, salute), 0.25f * salute, 0, up, out, W0);
            aura(m, 0, 0.05f, z, 0.6f, 2.6f, t, i * 2, out * (1 - clamp((e - 16) / 8))); shock(m, 0, 0.12f, z, 1.4f, e / 10, 0.22f, i == 1 ? 1 : 0); cubes(m, 0, 0.4f, z, e, 12, 7, 0.14f, IVORY, i); }
        for (int s = -1; s <= 1; s += 2) line(m, -2.4f, 0.1f, s * 2.4f, 2.4f, 0.1f, s * 2.4f, 0, ease(clamp(t / 8)), 0.11f * out, 1, t, s + 2); }
    /** Knight Gambit: the mounted knight leaps down the line. */
    private static void gambit(MagicMesh m, float t, float dur, float len) { float L = Math.max(6, len), out = fade(t, dur, 4), f = clamp((t - 2) / (dur * 0.65f)), x = mix(3.0f, L, f), z = 1.6f * (1 - ease(clamp(f * 1.6f))), y = G + 2.2f * sin(PI * f);
        float run = sin(t * 0.9f); PaintFigure.rest(); PaintFigure.bend(1, -0.7f * run, 0, 0); PaintFigure.bend(2, -0.7f * run + 0.25f, 0, 0); PaintFigure.bend(3, 0.7f * run, 0, 0); PaintFigure.bend(4, 0.7f * run + 0.25f, 0, 0); PaintFigure.bend(5, 0.15f * run, 0, 0);
        float keep = out * ease(clamp(t / 3)) * near(m, x, z); if (keep > 0.02f) RIDER.draw(m, x, y, z, 0.052f, PI / 2, -0.25f * cos(PI * f), -99, 99, 0.1f, tone(W0, keep)); PaintFigure.rest();
        for (int k = 0; k < 3; k++) streamer(m, Math.max(1.5f, x - 6), y + 1.6f + (k - 1) * 0.5f, z + (k - 1) * 0.8f, x - 0.8f, y + 1.7f, z + (k - 1) * 0.25f, 0.13f, t, k, out * ease(clamp(t / 4)));
        for (int k = 0; k < 14; k++) { float at = 2.6f + k * 0.9f; if (at > x) break; tile(m, at, G + 0.04f, 0, 0.4f * out * ease(clamp((x - at) / 1.5f)), 0, k % 2 == 0 ? CRIMSON : IVORY); } }
    private static void horseshoe(MagicMesh m, float t, float dur) { float out = fade(t, dur, 7), fall = clamp(t / 6), y = mix(3.6f, G, fall * fall) + 0.35f * sin(PI * clamp((t - 6) / 5));
        prop(m, STEED, 0.9f, y, 0, 0.055f, -PI / 2, 0, out);
        float e = t - 6; flash(m, 0, G + 0.6f, 0, 1.3f, e, SUN, GOLD, 2); shock(m, 0, G + 0.1f, 0, 3, e / 12, 0.45f, 0); shock(m, 0, G + 0.16f, 0, 2.2f, (e - 2) / 12, 0.3f, 1);
        for (int i = 0; i < 9; i++) { float a = PI * 0.25f + PI * 1.5f * i / 8; tile(m, cos(a) * 1.6f, G + 0.05f, sin(a) * 1.6f, 0.26f * out * ease(clamp(e / 3)), a, i % 2 == 0 ? GOLD : IVORY); }
        cubes(m, 0, G + 0.3f, 0, e, 13, 14, 0.18f, IVORY, 5); }
    /** Soldier Snare: three pawns rush in from three sides and lock their spears across him. */
    private static void snare(MagicMesh m, float t, float dur, float r) { float out = fade(t, dur, 7), rush = ease(clamp(t / 5)), q = Math.max(1, r / 1.6f), d = mix(3.3f, 1.6f, rush) * q, hit = ease(clamp((t - 3) / 3));
        for (int i = 0; i < 3; i++) { float a = TAU * i / 3 + 0.5f, x = cos(a) * d, z = sin(a) * d, b = a + TAU / 3;
            soldier(m, PAWN, x, 0, z, 0.045f * q, (float) Math.atan2(-x, -z), t < 5 ? sin(t * 1.6f) * 0.6f : 0, mix(0.1f, 0.9f, hit) + 0.03f * sin(t * 1.6f), mix(0.2f, 0.9f, hit), 0.14f * hit, ease(clamp(t / 2 + 0.3f)), out, W0);
            aura(m, x, 0.02f, z, 0.6f * q, 2.2f * q, t, i, 0.7f * out); tile(m, x, 0.04f, z, 0.55f * rush * out, a, i % 2 == 0 ? IVORY : EBONY);
            for (int k = 0; k < 2; k++) line(m, x * 0.8f, 0.55f + 0.75f * k, z * 0.8f, cos(b) * d * 0.8f, 0.55f + 0.75f * k, sin(b) * d * 0.8f, -0.12f, hit, 0.1f * out, k == 0 ? 0 : 1, t, i + k * 3); }
        shock(m, 0, 0.08f, 0, 2.8f * q, (t - 4) / 10, 0.35f, 0); flash(m, 0, 1.1f, 0, 0.9f, t - 5, SUN, CRIMSON, 3); }
    /** Commander's Banner: the standard drops beside him, a gold ring goes out, ten pennants rise at the rim. */
    private static void banner(MagicMesh m, float t, float dur, float r) { float out = fade(t, dur, 10), fall = 1 - ease(clamp(t / 5)), bx = own(m, 0, 0) ? 3.4f : 0.6f, bz = own(m, 0, 0) ? 2.6f : 1.9f;
        PaintFigure.rest(); for (int k = 1; k <= 3; k++) PaintFigure.bend(k, (0.1f + 0.12f * sin(t * 0.33f - k * 1.1f)) * clamp(t / 6), 0.1f * sin(t * 0.21f - k), 0);
        FLAG.draw(m, bx, 6 * fall, bz, 0.048f, -PI / 2 + 0.25f, 0, -99, 99, 0.1f, tone(W0, out)); PaintFigure.rest();
        patch(m, bx, 0.04f, bz, 3, 0.62f, ease(clamp((t - 3) / 5)) * out); shock(m, bx, 0.1f, bz, 2.6f, (t - 4) / 10, 0.35f, 0); shock(m, 0, 0.1f, 0, r, (t - 5) / 18, 0.55f, 1); shock(m, 0, 0.14f, 0, r, (t - 14) / 18, 0.4f, 0);
        for (int i = 0; i < 10; i++) { float a = TAU * i / 10 + 0.3f, up = ease(clamp((t - 14 - i * 0.4f) / 8)) * out, x = cos(a) * r * 0.92f, z = sin(a) * r * 0.92f; if (up <= 0.03f) continue; box(m, x, 1.3f * up, z, 0, 0.06f, 1.3f * up, 0.06f, GOLD); line(m, x, 2.45f * up, z, x - sin(a) * 1.1f, 2.15f * up, z + cos(a) * 1.1f, 0.15f * sin(t * 0.4f + i), 1, 0.14f * up, i % 2 == 0 ? 0 : 3, t, i); }
        for (int i = 0; i < 6; i++) { float e = frac((t + i * 7) / 40) * 40, a = TAU * i / 6; if (t > 16 && e < 20) { float y = 0.2f + e * 0.1f, x = cos(a) * 2.2f, z = sin(a) * 2.2f; line(m, x - 0.25f, y, z, x, y + 0.3f, z, 0, 1, 0.07f * out, 1, t, i); line(m, x + 0.25f, y, z, x, y + 0.3f, z, 0, 1, 0.07f * out, 1, t, i); } } }
    /** Rook Barricade: blocks of the rook drop into a wall five wide and three high, crowned, with a tower at each end. */
    private static void wall(MagicMesh m, float t, float dur, float r) { float out = fade(t, dur, 8), s = 1.02f / 16;
        for (int w = -2; w <= 2; w++) for (int h = 0; h < 3; h++) { float late = h * 3.4f + Math.abs(w) * 0.7f, f = clamp((t - late) / 5); if (t < late) continue; PaintFigure.rest(); BRICK.draw(m, 0, h + (1 - f * f) * 6, w, s, PI / 2, 0, -99, 99, 0.1f, tone((w + h & 1) == 0 ? W0 : 0xD8C8D4, out)); if (h == 0 && f >= 1) { float e = t - late - 5; cubes(m, -0.6f, 0.15f, w, e, 9, 4, 0.13f, IVORY, w + 3); } }
        for (int w = -2; w <= 2; w++) { float late = 13 + Math.abs(w), f = clamp((t - late) / 4); if (t >= late) prop(m, MERLON, 0, 3 + (1 - f * f) * 4, w, s * 0.93f, PI / 2, 0, out); }
        for (int e = -1; e <= 1; e += 2) { float up = ease(clamp((t - 16) / 8)); prop(m, SMALL[1], 0, 3.45f - (1 - up) * 1.2f, 2 * e, 0.026f * up, -PI / 2, 0, out); line(m, -0.7f, 0.08f, 3 * e, 0.7f, 0.08f, 3 * e, 0, up, 0.12f * out, 0, t, e + 2); line(m, 0, 0.1f, 2.8f * e, 0, 2.6f, 2.8f * e, 0, ease(clamp((t - 12) / 8)), 0.11f * out, 1, t, e + 4); }
        shock(m, 0, 0.1f, 0, 3.4f, (t - 8) / 14, 0.4f, 0); }
    /** Blink Castling: two rooks, ivory and crimson, cross over in front of you. */
    private static void castling(MagicMesh m, float t, float dur, float len) { float L = Math.max(5, len), out = fade(t, dur, 4), q = ease(clamp((t - 3) / (dur * 0.5f)));
        for (int k = -1; k <= 1; k += 2) { float x = mix(k < 0 ? 3 : L, k < 0 ? L : 3, q), z = k * (1.8f - 0.2f * sin(PI * q)), y = G + 1.3f * sin(PI * q); soldier(m, SMALL[1], x, y, z, 0.04f, k < 0 ? PI / 2 : -PI / 2, 0, 0.6f, 0.6f, 0, ease(clamp(t / 4)), out, k < 0 ? W0 : 0xFF8090);
            streamer(m, k < 0 ? 3 : L, G + 0.8f, k * 1.8f, x, y + 1, z, 0.13f, t, k < 0 ? 3 : 0, out * clamp(t - 3)); tile(m, k < 0 ? 3 : L, G + 0.05f, z > 0 ? 1.8f : -1.8f, 0.7f * out * ease(clamp(t / 4)), 0, k < 0 ? IVORY : CRIMSON); } }
    private static void swap(MagicMesh m, float t, float dur, float r) { float out = fade(t, dur, 7), in = ease(clamp(t / 4)); boolean own = own(m, 0, 0); float R = own ? 2.2f : 1.3f;
        patch(m, 0, 0.04f, 0, 4, 0.55f, in * out);
        for (int k = 0; k < 2; k++) { n = 0; for (int i = 0; i <= 16; i++) { float a = i / 16f * TAU * 0.75f + k * PI + t * 0.45f; to(cos(a) * R, 0.2f + i * (own ? 0.04f : 0.14f), sin(a) * R, (own ? 0.09f : 0.17f) * in * out * sin(PI * (0.08f + 0.84f * i / 16))); } MAT = k == 0 ? 0 : 3; rope(m, 3, t, 0.02f, k, W0, true); MAT = 0; }
        for (int k = 0; k < 2; k++) { float a = t * 0.3f + k * PI; if (!(own && cos(a) < 0)) prop(m, SMALL[1], cos(a) * R * 1.15f, 1.0f, sin(a) * R * 1.15f, 0.018f * in, -a, 0, out); }
        shock(m, 0, 0.1f, 0, 2.6f, t / 12, 0.35f, 0); flash(m, own ? 3 : 0, 1.4f, 0, 1.0f, t, SUN, CRIMSON, 2); }
    /** Gehenna Game: the whole board opens under the field and two armies play on it. */
    private static void gehenna(MagicMesh m, float t, float dur, float r) { float out = fade(t, dur, 10), cell = r / 4; boolean lo = m.detail() < 0.6f;
        for (int i = 0; i < 8; i++) for (int j = 0; j < 8; j++) { float x = (i - 3.5f) * cell, z = (j - 3.5f) * cell, d = far(x, 0, z); if (d > r * 1.02f) continue; float open = ease(clamp((t - d / r * 9) / 6)) * out; tile(m, x, 0.07f + (1 - open) * 1.4f, z, cell * 0.47f * open, (1 - open) * 2, (i + j & 1) == 0 ? IVORY : EBONY); }
        for (int i = 0, c = lo ? 5 : 6; i < c; i++) { float a = TAU * i / c + 0.35f, step = ease(clamp((t % 24 - (i % 2) * 8) / 6)), ph = (float) Math.floor(t / 24), a2 = a + (ph + step) * 0.2f * (i % 2 == 0 ? 1 : -1), R = r * 0.72f, x = cos(a2) * R, z = sin(a2) * R; float hop = step < 1 && step > 0 ? sin(PI * step) * 0.6f : 0;
            soldier(m, SMALL[HOST[i]], x, 0.1f + hop, z, 0.042f, (float) Math.atan2(-x, -z), 0, 0.9f + 0.5f * sin(PI * step), 0.4f, 0, ease(clamp((t - 6 - i) / 9)), out, i % 2 == 0 ? W0 : SHADE); }
        ring(m, 0, 0.14f, 0, r * 1.05f * ease(clamp(t / 12)), 0.22f * out, 0); ring(m, 0, 0.18f, 0, r * 1.14f * ease(clamp(t / 14)), 0.1f * out, 1);
        for (int i = 0; i < 9; i++) { float a = TAU * i / 9 + t * 0.01f, x = cos(a) * r * 1.05f, z = sin(a) * r * 1.05f; line(m, x, 0.1f, z, x * 1.02f, 0.1f + 1.3f * (0.6f + 0.4f * sin(t * 0.3f + i * 1.7f)), z * 1.02f, 0, ease(clamp((t - 6) / 8)), 0.15f * out * near(m, x, z), i % 2 == 0 ? 0 : 2, t, i); }
        for (float e0 = 24; e0 < dur - 14; e0 += 24) shock(m, 0, 0.22f, 0, r, (t - e0) / 14, 0.3f, 3); }
    /** Endless Domination: eight soldiers wheel round him, each with a wake of red. */
    private static void domination(MagicMesh m, float t, float dur, float r) { float out = fade(t, dur, 14); boolean lo = m.detail() < 0.6f; int c = lo ? 6 : 8;
        for (int i = 0; i < c; i++) { float a = TAU * i / c + t * 0.1f, x = cos(a) * r, z = sin(a) * r, up = ease(clamp((t - i * 1.2f) / 12)), y = 0.3f + 0.18f * sin(t * 0.2f + i * 1.9f);
            soldier(m, SMALL[HOST[i]], x, y * up, z, 0.04f, (float) Math.atan2(cos(a) - 0.8f * sin(a), sin(a) + 0.8f * cos(a)), 0, 1.25f + 0.2f * sin(t * 0.6f + i), 0.55f, 0.14f, up, out, W0);
            float w = (own(m, 0, 0) ? 0.1f : 0.2f) * up * out * near(m, x, z); if (w > 0.02f) { n = 0; for (int k = 0; k <= 8; k++) { float f = k / 8f, b = a - 0.65f * (1 - f) - 0.08f; to(cos(b) * r, y * up + (own(m, 0, 0) ? 0.55f : 1.1f) - 0.3f * (1 - f), sin(b) * r, w * (0.15f + 0.85f * f)); } MAT = i % 2 == 0 ? 0 : 3; rope(m, 3, t, 0.04f, i, W0, true); MAT = 0; }
            tile(m, x, 0.05f, z, 0.5f * up * out, a, i % 2 == 0 ? IVORY : EBONY); }
        for (int i = 0; i < 20; i++) { float a = TAU * i / 20 + t * 0.1f; tile(m, cos(a) * (r - 1.15f), 0.03f, sin(a) * (r - 1.15f), 0.27f * out * ease(clamp(t / 8 - i * 0.05f)), a, i % 2 == 0 ? CRIMSON : EBONY); }
        shock(m, 0, 0.1f, 0, r + 3, t / 20, 0.5f, 0); for (float e0 = 60; e0 < dur - 20; e0 += 60) { shock(m, 0, 0.1f, 0, r + 2, (t - e0) / 16, 0.45f, 0); shock(m, 0, 0.14f, 0, r + 2, (t - e0 - 5) / 16, 0.3f, 3); } }
    private static void lunge(MagicMesh m, float t, float dur, float len) { float L = Math.max(5, len), out = fade(t, dur, 4), q = clamp((t - 1) / (dur * 0.55f)), x = mix(2.6f, L, q), z = 1.6f * (1 - q);
        soldier(m, SMALL[3], x, G + 0.5f, z, 0.042f, PI / 2, 0, 1.45f, 0.4f, 0.35f, ease(clamp(t / 2)), out, W0); for (int k = 0; k < 3; k++) streamer(m, Math.max(1.4f, x - 5), -0.6f + (k - 1) * 0.5f, z + (k - 1) * 0.7f, x - 0.5f, -0.2f, z, 0.25f, t, k, out); }
    /** End Empress: the soldiers stream in and stand up as one giant; three times she beats the ground. */
    private static void merge(MagicMesh m, float t, float dur, float len) { float L = Math.max(5, Math.min(14, len)), out = fade(t, dur, 5);
        for (int i = 0; i < 6; i++) { float q = ease(clamp((t - i * 1.5f) / 14)); if (q <= 0 || q >= 1) continue; float side = i % 2 == 0 ? -1 : 1, x = mix(2.5f, L, q), z = side * mix(2.2f + i * 0.3f, 0.2f, q), y = G + 2.6f * sin(PI * q) + 1.5f * q;
            soldier(m, SMALL[HOST[i]], x, y, z, 0.03f * (1 - q * 0.4f), PI / 2 - side * 0.3f, 0, 1.2f, 1.2f, 0.4f, 1, out, W0); streamer(m, Math.max(1.6f, x - 3), y - 0.4f, z + side * 0.8f, x, y + 0.7f, z, 0.16f, t, i, out); } }
    private static void empress(MagicMesh m, float t, float dur, float r) { float k = r / 8, out = fade(t, dur, 14), build = ease(clamp((t - 3) / 22)), fall = ease(clamp((t - 25) / 5)), after = t - 30, beat = after > 0 ? after % 20 : 0, lift = after > 0 && after < 141 ? sin(PI * clamp((beat - 9) / 11)) : 0, size = 0.1f * k;
        size *= 0.45f + 0.55f * ease(clamp((far(m.eye(0), 0, m.eye(2)) - 3) / 7));
        PaintFigure.rest(); PaintFigure.bend(1, t < 30 ? -0.25f * build : 0.2f * (1 - clamp(after / 8)), 0, 0); PaintFigure.bend(2, t < 30 ? 1.1f * build * (1 - fall) : 0.3f * lift, 0, 0.1f); PaintFigure.bend(3, t < 30 ? 0.7f * build * (1 - fall) : 0.1f, 0, -0.2f * build); PaintFigure.bend(4, -0.75f * lift, 0, 0); PaintFigure.bend(6, 0.12f + 0.08f * sin(t * 0.2f), 0, 0);
        if (build > 0.02f) GIANT.draw(m, 0, (1 - fall * fall) * 3.5f * k, 0, size, -PI / 2 + 0.5f, 0, -99, build >= 1 ? 99 : 115 * size * build, 0.1f, tone(W0, out)); PaintFigure.rest();
        patch(m, 0, 0.04f, 0, 6, 1.1f * k, ease(clamp(t / 12)) * out);
        if (t < 31) for (int i = 0; i < 8; i++) { float a = TAU * i / 8; n = 0; for (int j = 0; j <= 10; j++) { float f = j / 10f, g = clamp(f * 0.7f + t / 30 - 0.4f), b = a + g * 3.4f + t * 0.05f, q = (1 - g) * 6.5f * k + 0.6f; to(cos(b) * q, 0.15f + g * g * 6 * k, sin(b) * q, 0.22f * sin(PI * (0.08f + 0.84f * f)) * clamp(t / 4) * (1 - clamp((t - 26) / 5))); } MAT = i % 2 == 0 ? 0 : 3; rope(m, 3, t, 0.02f, i, W0, true); MAT = 0; }
        flash(m, 0, 5 * k, 0, 3.0f * k, t - 30, SUN, CRIMSON, 4); shock(m, 0, 0.12f, 0, r * 1.3f, (t - 30) / 16, 0.8f, 0); shock(m, 0, 0.16f, 0, r, (t - 33) / 16, 0.5f, 1); cubes(m, 0, 0.5f, 0, t - 30, 22, 18, 0.4f, CRIMSON, 2);
        for (int b = 0; b < 6; b++) { float e = t - 30 - 9 - b * 20; if (e < 0 || e > 16 || 30 + 9 + b * 20 > 175) continue; shock(m, 0, 0.14f, 0, r * 1.15f, e / 16, 0.55f, b % 2 == 0 ? 0 : 3); for (int i = 0; i < 10; i++) { float a = TAU * i / 10 + b; line(m, cos(a) * r * 0.45f, 0.1f, sin(a) * r * 0.45f, cos(a) * r * 0.62f, 1.6f, sin(a) * r * 0.62f, 0, ease(clamp(e / 4)), 0.22f * (1 - clamp((e - 6) / 9)), i % 2 == 0 ? 0 : 2, t, i); } } }
    /** Bishop's Reach: the bishop beside you lays a slanting road of diamonds to the foe. */
    private static void bishop(MagicMesh m, float t, float dur, float len) { float L = Math.max(6, len), out = fade(t, dur, 5);
        soldier(m, SMALL[3], 2.6f, G, 2.0f, 0.045f, PI / 2 - 0.2f, 0, mix(0.1f, 1.4f, ease(clamp((t - 2) / 4))), 0.3f, 0, ease(clamp(t / 4)), out, W0);
        for (int i = 0; i < 9; i++) { float q = i / 8f, e = t - 3 - i * 0.9f; if (e < 0) continue; float x = mix(2.8f, L, q), z = mix(1.5f, 0, q), y = -0.45f, s = 0.42f * ease(clamp(e / 3)) * out, a = t * 0.15f + i * 0.6f;
            float c = cos(a) * s, v = sin(a) * s; MAT = i % 2 == 0 ? 0 : 3; line(m, x, y + c, z + v, x, y - v, z + c, 0, 1, 0.1f * out, MAT, t, i); line(m, x, y - v, z + c, x, y - c, z - v, 0, 1, 0.1f * out, MAT, t, i); line(m, x, y - c, z - v, x, y + v, z - c, 0, 1, 0.1f * out, MAT, t, i); line(m, x, y + v, z - c, x, y + c, z + v, 0, 1, 0.1f * out, MAT, t, i); MAT = 0;
            tile(m, x, G + 0.05f, z, 0.32f * ease(clamp(e / 3)) * out, PI / 4, i % 2 == 0 ? CRIMSON : IVORY); }
        streamer(m, 2.8f, -0.45f, 1.5f, Math.min(L, 2.8f + 1.2f * Math.max(0, t - 3)), -0.45f, 0, 0.18f, t, 0, out * clamp(t - 3)); flash(m, L, -0.3f, 0, 0.9f, t - 12, SUN, CRIMSON, 2); }
    /** Queen's Charge: the queen glides down the line, three red roads under her. */
    private static void queen(MagicMesh m, float t, float dur, float len) { float L = Math.max(7, len), out = fade(t, dur, 5), q = ease(clamp((t - 4) / (dur * 0.6f))), x = mix(3.2f, L, q), z = 1.5f * (1 - clamp(q * 2)), form = ease(clamp(t / 5));
        soldier(m, QUEENF, x, G + 0.25f + 0.1f * sin(t * 0.4f), z, 0.05f, PI / 2, 0, 1.3f, 0.6f, 0.1f * q, form, out, W0); aura(m, x, G + 0.1f, z, 0.9f, 2.4f, t, 3, out * form);
        for (int k = -1; k <= 1; k++) { float end = Math.max(2, x - 0.5f); line(m, 1.8f, G + 0.08f, k * 1.5f, end, G + 0.08f, k * 0.6f + z, 0, 1, 0.2f * out * clamp(t - 4), k == 0 ? 0 : 2, t, k + 2); streamer(m, Math.max(1.5f, x - 6), 0.3f + k * 0.3f, z + k * 1.4f, x - 0.4f, 0.1f, z + k * 0.3f, 0.22f, t, k + 1, out * clamp(t - 4)); }
        for (int i = 0; i < 10; i++) { float at = 2.5f + i * 0.9f; if (at > x - 0.8f) break; tile(m, at, G + 0.04f, 0, 0.4f * out * ease(clamp((x - at) / 2)), 0, i % 2 == 0 ? CRIMSON : IVORY); } }
    /** Checkmate Field: a red and ivory board, a fence of spears round it, the king comes down in the far corner. */
    private static void checkmate(MagicMesh m, float t, float dur, float r) { float out = fade(t, dur, 7), half = r * 0.74f, cell = half / 3;
        for (int i = 0; i < 6; i++) for (int j = 0; j < 6; j++) { float x = (i - 2.5f) * cell, z = (j - 2.5f) * cell; tile(m, x, 0.06f, z, cell * 0.48f * ease(clamp((t - (i + j) * 0.7f) / 5)) * out, 0, (i + j & 1) == 0 ? IVORY : CRIMSON); }
        for (int s = 0; s < 4; s++) { float ax = s == 0 ? 1 : s == 2 ? -1 : 0, az = s == 1 ? 1 : s == 3 ? -1 : 0, up = ease(clamp((t - 2 - s) / 7)) * out;
            for (int i = 0; i < 6; i++) { float q = -half + i * half / 3, x = ax * half - az * q, z = az * half + ax * q, h = (own(m, 0, 0) ? 0.55f : 1.05f) * up * (i == 0 ? 1.35f : 1) * (0.15f + 0.85f * near(m, x, z)); if (h < 0.05f) continue; box(m, x, h, z, 0, 0.07f, h, 0.07f, i == 0 ? GOLD : IVORY); box(m, x, h * 2 + 0.1f, z, PI / 4, 0.14f, 0.12f, 0.14f, i == 0 ? GOLD : CRIMSON); }
            for (int o = 0; o < 2; o++) line(m, ax * half - az * -half, own(m, 0, 0) ? 0.4f : 0.55f + 0.7f * o, az * half + ax * -half, ax * half - az * half, own(m, 0, 0) ? 0.4f : 0.55f + 0.7f * o, az * half + ax * half, -0.1f, up, 0.09f * up * near(m, ax * half, az * half), o == 0 ? 0 : 1, t, s + o * 4); }
        float drop = clamp((t - 14) / 7), kx = half * 0.62f; if (t > 14) { soldier(m, SMALL[5], kx, (1 - drop * drop) * 6, 0, 0.055f, -PI / 2, 0, 1.2f, 0.3f, 0, 1, out, W0); float e = t - 21; flash(m, kx, 1.2f, 0, 1.2f, e, SUN, CRIMSON, 3); shock(m, kx, 0.14f, 0, half * 1.6f, e / 14, 0.45f, 1); cubes(m, kx, 0.3f, 0, e, 14, 12, 0.2f, IVORY, 8); }
        for (float e0 = 36; e0 < dur - 12; e0 += 20) shock(m, 0, 0.18f, 0, half * 1.35f, (t - e0) / 14, 0.25f, 0); }
}
