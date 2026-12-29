package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Barrier Magic: six-sided walls of violet mana with a body, the voodoo regalia and the two realms. */
final class HqBarrier extends MagicArt {
    private static final String[] PAGES = {"barrier_strike", "hex_shards", "barrier_step", "voodoo_regalia", "barrier_cannon", "hexagon_wall", "deflecting_pane", "barrier_armour", "spatial_lock", "voodoo_shangrila", "voodoo_kingdom", "barrier_reclaim", "barrier_shove", "barrier_stairs", "barrier_lattice"};
    @Override String[] pages() { return PAGES; }
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        clear(); G = -1.55f; switch (spell) { case 0 -> strike(m, t, dur, len); case 1 -> shards(m, t, dur, len); case 2 -> track(m, t, dur, len); case 3 -> regalia(m, t, dur, len); case 4 -> cannon(m, t, dur, len); case 10 -> drop(m, t, dur, len); case 12 -> shove(m, t, dur, len); default -> { return false; } } return true;
    }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        clear(); G = 0.03f; switch (spell) { case 5 -> wall(m, t, dur, r); case 6 -> mirrors(m, t, dur, r); case 8 -> lock(m, t, dur, r); case 9 -> shangrila(m, t, dur, r); case 10 -> kingdom(m, t, dur, r); case 13 -> stairs(m, t, dur, r); case 14 -> lattice(m, t, dur, r); default -> { return false; } } return true;
    }
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        clear(); G = -0.95f; switch (spell) { case 0 -> stamp(m, t, dur); case 1 -> trefoil(m, t, dur); case 2 -> plate(m, t, dur); case 3 -> { if (dur > 60) kept(m, t, dur); else pins(m, t, dur); } case 4 -> shatter(m, t, dur); case 6 -> rebound(m, t, dur); case 7 -> armour(m, t, dur); case 9 -> { if (p > 1.1f) ritual(m, t, dur); else crack(m, t, dur); } case 10 -> { if (p > 1.5f) royal(m, t, dur); else seal(m, t, dur); } case 11 -> reclaim(m, t, dur); default -> { return false; } } return true;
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
    private static final PaintFigure SWORDF = figure("barrier_sword"), AXEF = figure("barrier_axe"), ARROWF = figure("barrier_arrow"), TRIDENTF = figure("barrier_trident"), LOCKF = figure("barrier_lock"), MASKF = figure("barrier_mask"), PINF = figure("barrier_pin"), TOWERF = figure("barrier_tower"), CROWNF = figure("barrier_crown");
    private static PaintFigure figure(String name) { return new PaintFigure(name, KIT); }
    private static void clear() { n = 0; g = 0; TEAR = 0; HAIR = 0.72f; MAT = 0; PaintFigure.rest(); }
    private static final int W0 = 0xFFFFFFFF, VIOLET = 0xFFA868F8, DEEPV = 0xFF541FB0, PINK = 0xFFF878D8, LILAC = 0xFFE4CCFF, SUN = 0xFFF8F0FF;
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
    private static float near(MagicMesh m, float x, float z) { return ease(clamp((far(x - m.eye(0), 0, z - m.eye(2)) - 1.5f) / 1.3f)); }
    private static void prop(MagicMesh m, PaintFigure f, float x, float y, float z, float size, float yaw, float tip, float keep) { if (keep <= 0.03f || size <= 0.002f) return; PaintFigure.rest(); f.draw(m, x, y, z, size, yaw, tip, -99, 99, 0.1f, tone(W0, keep)); }
    private static void sweep(MagicMesh m, float cx, float cy, float cz, float ux, float uy, float uz, float vx, float vy, float vz, float R, float a0, float a1, float w, int mat, float t) {
        if (w < 0.01f || a1 - a0 < 0.05f) return; n = 0; int c = m.some(14, 9); for (int i = 0; i <= c; i++) { float a = mix(a0, a1, i / (float) c), co = cos(a) * R, si = sin(a) * R; to(cx + ux * co + vx * si, cy + uy * co + vy * si, cz + uz * co + vz * si, w * (0.12f + 0.88f * sin(PI * (0.06f + 0.88f * i / c)))); } MAT = mat; rope(m, 3, t, 0.03f, mat, W0, true); MAT = 0; }
    private static void moon(MagicMesh m, float x, float y, float z, float R, float roll, float w, int mat, float t) { float c = cos(roll), s = sin(roll); n = 0; for (int i = 0; i <= 10; i++) { float a = -1.35f + 2.7f * i / 10, u = sin(a) * R; to(x + (cos(a) - 0.7f) * R * 0.8f, y + u * s, z + u * c, w * sin(PI * (0.06f + 0.88f * i / 10))); } MAT = mat; rope(m, 3, t, 0.02f, mat, W0, true); MAT = 0; }
    /** A six-sided pane facing (nx, ny, nz): a thick frame in {@code mat}, a second thin one inside. */
    private static void hex(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float R, float w, int mat, float roll, boolean inner) { if (w < 0.008f || R < 0.06f) return; float l = far(nx, ny, nz); if (l < 1e-4f) return; nx /= l; ny /= l; nz /= l;
        six(m, x, y, z, nx, ny, nz, R, w, mat, roll); if (inner) six(m, x, y, z, nx, ny, nz, R * 0.6f, w * 0.45f, mat == 3 ? 1 : 3, roll); }
    private static void six(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float R, float w, int mat, float roll) { axes(nx, ny, nz); n = 0; for (int i = 0; i <= 6; i++) { float a = roll + TAU * i / 6, u = cos(a) * R, v = sin(a) * R; to(x + AAX * u + BBX * v, y + AAY * u + BBY * v, z + AAZ * u + BBZ * v, w); } MAT = mat; rope(m, 2, 0, 0, 1, W0, true); MAT = 0; }
    /** A flat hexagon on the ground. */
    private static void floor(MagicMesh m, float x, float y, float z, float R, float w, int mat, boolean inner) { hex(m, x, y, z, 0, 1, 0, R, w, mat, 0.5236f, inner); }
    /** A dome of hexagon cells round (cx, 0, cz) that lock from the foot to the crown; cells near the eye are left open. */
    private static void dome(MagicMesh m, float cx, float cz, float R, float t, float w, int mat) { int[] ROW = {12, 9, 6, 3};
        for (int k = 0; k < 4; k++) { float el = 0.2f + k * 0.36f, up = ease(clamp((t - k * 4) / 6)); if (up <= 0) continue; for (int i = 0; i < ROW[k]; i++) { float a = TAU * (i + (k % 2) * 0.5f) / ROW[k], nx = cos(a) * cos(el), ny = sin(el), nz = sin(a) * cos(el); float q = R * (1.4f - 0.4f * up), x = cx + nx * q, z = cz + nz * q; if (cos(a) > 0.75f && own(m, cx, cz) && k < 2) continue; hex(m, x, ny * q, z, nx, ny, nz, R * (k == 3 ? 0.24f : 0.275f) * up, w * near(m, x, z), (i + k) % 4 == 0 ? (mat + 1) % 3 : mat, 0.5236f, false); } } }
    private static void splinters(MagicMesh m, float x, float y, float z, float t, int many, float R, float s) { float f = t / 16; if (f <= 0 || f >= 1) return; for (int i = 0, c = m.some(many, many / 2 + 1); i < c; i++) { float a = i * 2.4f, v = rnd(i, 3) * 2 - 0.7f, q = R * ease(f) * (0.5f + 0.5f * rnd(i, 5)); hex(m, x + cos(a) * q, y + v * q * 0.6f - f * f, z + sin(a) * q, cos(a), v, sin(a), s * (1 - f), s * 0.35f * (1 - f), i % 3 == 0 ? 3 : i % 3, a + f * 4, false); } }
    private static void weapon(MagicMesh m, PaintFigure f, float x, float y, float z, float size, float yaw, float tip, float keep) { prop(m, f, x, y, z, size, yaw, tip, keep * near(m, x, z)); }

    // ------------------------------------------------------------------ the casts
    /** Barrier Strike: one heavy hexagon spins in from his shoulder and punches a row of them out of the air behind it. */
    private static void strike(MagicMesh m, float t, float dur, float len) { float L = Math.max(6, len), out = fade(t, dur, 4), x = Math.min(L, 2.6f + 1.8f * t), f = clamp(x / L), y = -0.45f, z = 1.4f * (1 - f) * (1 - f), R = 0.55f + 0.5f * ease(clamp(t / 4));
        hex(m, x, y, z, 1, 0, 0, R, 0.2f * out, 1, t * 0.5f, true); hex(m, x - 0.35f, y, z, 1, 0, 0, R * 0.9f, 0.16f * out, 0, t * 0.5f, false);
        for (int i = 0; i < 6; i++) { float a = t * 0.5f + TAU * i / 6; line(m, x - 2.6f, y + sin(a) * R * 0.5f, z + cos(a) * R * 0.5f, x, y + sin(a) * R, z + cos(a) * R, 0.1f, 1, 0.09f * out, i % 2 == 0 ? 2 : 1, t, i); }
        for (int i = 0; i < 4; i++) { float at = 2.6f + i * 3.2f, e = x - at; if (e > 1 && e < 10 && at < L) hex(m, at, y, z * 0.5f, 1, 0, 0, 0.5f + e * 0.12f, 0.1f * (1 - e / 10) * out, 2, i, false); } }
    private static void stamp(MagicMesh m, float t, float dur) { float out = fade(t, dur, 8), o = ease(clamp(t / 4)), ex = m.eye(0), ez = m.eye(2);
        hex(m, 0, 0.15f, 0, ex, 0, ez, 1.6f * o, 0.24f * out, 1, t * 0.12f, true); hex(m, 0, 0.15f, 0, ex, 0, ez, 2.3f * ease(clamp((t - 3) / 6)), 0.16f * (1 - clamp((t - 3) / 12)), 2, -t * 0.1f, false);
        flash(m, 0, 0.15f, 0, 1.2f, t, SUN, VIOLET, 3); splinters(m, 0, 0.15f, 0, t, 10, 3.0f, 0.5f); floor(m, 0, G + 0.1f, 0, 2.8f * ease(clamp(t / 9)), 0.22f * (1 - clamp(t / 15)), 0, false); }
    /** Hex Shards: three small hexagons with swept wings swoop wide like swallows and close on the foe. */
    private static void shards(MagicMesh m, float t, float dur, float len) { float L = Math.max(6, len), out = fade(t, dur, 4);
        for (int k = -1; k <= 1; k++) { float f = clamp((t - (k + 1)) / 9); if (t < k + 1) continue; float x = mix(2.0f, L, f), wide = sin(PI * f) * (k == 0 ? 0 : 2.2f) + Math.abs(k) * 0.4f * (1 - f), z = k * wide, y = -0.5f + (k == 0 ? 1.0f * sin(PI * f) : -0.2f);
            hex(m, x, y, z, 1, 0, 0, 0.4f, 0.14f * out, k == 0 ? 2 : 1, t * 0.8f, true);
            for (int s = -1; s <= 1; s += 2) line(m, x, y, z, x - 1.1f, y + 0.12f, z + s * 0.85f, 0.25f, 1, 0.14f * out, k == 0 ? 2 : 0, t, k + s);
            n = 0; for (int i = 0; i <= 10; i++) { float q = f * i / 10f, at = mix(2.0f, L, q), w2 = sin(PI * q) * (k == 0 ? 0 : 2.2f) + Math.abs(k) * 0.4f * (1 - q); to(at, -0.5f + (k == 0 ? 1.0f * sin(PI * q) : -0.2f), k * w2, 0.08f * i / 10f * out); } if (f > 0.1f) { MAT = 0; rope(m, 3, t, 0.01f, k + 2, W0, true); } } }
    private static void trefoil(MagicMesh m, float t, float dur) { float out = fade(t, dur, 8), in = ease(clamp(t / 4)), split = ease(clamp((t - 9) / 7));
        for (int i = 0; i < 3; i++) { float a = TAU * i / 3 + 0.5f, q = mix(2.4f, 0.75f, in) + split * 1.3f; hex(m, cos(a) * q, 0.1f, sin(a) * q, cos(a), 0, sin(a), 0.85f, 0.17f * out, i == 0 ? 2 : 1, 0.5236f, true); }
        flash(m, 0, 0.1f, 0, 1.0f, t - 4, SUN, VIOLET, 3); splinters(m, 0, 0.1f, 0, t - 5, 9, 2.4f, 0.35f); }
    /** Barrier Step: a road of hexagon tiles unrolls under him, rails of light along its sides. */
    private static void track(MagicMesh m, float t, float dur, float len) { float L = Math.max(6, len), out = fade(t, dur, 6), go = 1.6f + 1.3f * t;
        for (int i = 0; i < 9; i++) { float x = 1.8f + i * 1.15f; if (x > Math.min(L, go)) break; float in = ease(clamp((go - x) / 2)); floor(m, x, G + 0.12f + 0.35f * (1 - in), (i % 2 - 0.5f) * 0.7f, 0.66f * in, 0.11f * out, i % 3 == 0 ? 2 : 1, i % 2 == 0); }
        for (int k = -1; k <= 1; k += 2) line(m, 1.8f, G + 0.15f, k * 1.15f, L, G + 0.15f, k * 1.15f, 0, clamp(go / L), 0.09f * out, 0, t, k + 2);
        float h = Math.min(L, go); hex(m, h, -0.9f, 0, 1, 0, 0, 0.55f, 0.1f * out * (1 - clamp((t - 10) / 8)), 3, t * 0.3f, false); splinters(m, h, G + 0.4f, 0, t % 10, 6, 1.0f, 0.2f); }
    private static void plate(MagicMesh m, float t, float dur) { float out = fade(t, dur, 7), o = ease(clamp(t / 4));
        floor(m, 0, G + 0.1f, 0, 1.3f * o, 0.2f * out, 1, true); floor(m, 0, G + 0.12f, 0, 2.4f * ease(clamp(t / 8)), 0.14f * (1 - clamp(t / 14)), 2, false);
        for (int i = 0; i < 6; i++) { float a = TAU * i / 6, x = cos(a) * 1.35f, z = sin(a) * 1.35f; hex(m, x, G + 0.25f + 0.8f * o, z, cos(a), 0, sin(a), 0.4f * o, 0.09f * out * near(m, x, z), i % 2 + 1, 0.5236f, false); } }
    /** Voodoo Regalia: sword, axe, arrow and trident leave four dark hexagon gates and sweep out in a fan. */
    private static void regalia(MagicMesh m, float t, float dur, float len) { float L = Math.max(6, len), out = fade(t, dur, 5);
        for (int i = 0; i < 4; i++) { float s = i < 2 ? -1 : 1, z0 = (i < 2 ? i * 0.9f - 2.7f : i * 0.9f), y0 = i == 0 || i == 3 ? -0.5f : 0.9f, open = ease(clamp(t / 4));
            hex(m, 4.2f, y0, z0, 1, 0, 0, 0.55f * open, 0.1f * out * (1 - clamp((t - 14) / 6)), i % 2 == 0 ? 0 : 2, t * 0.15f, true);
            float e = t - 3 - i; if (e <= 0) continue; float f = clamp(e * e / 120 + e / 30), x = mix(4.2f, L, f), y = mix(y0, -0.45f, f), z = z0 * (1 - f) + s * sin(PI * f) * 0.9f;
            PaintFigure fig = i == 0 ? SWORDF : i == 1 ? AXEF : i == 2 ? ARROWF : TRIDENTF; weapon(m, fig, x, y, z, 0.08f, PI / 2, i == 1 ? e * 0.7f : 0, out);
            line(m, 4.2f, y0, z0, x - 0.5f, y, z, 0.05f, 1, 0.1f * out, i % 2 == 0 ? 1 : 2, t, i); } }
    private static void pins(MagicMesh m, float t, float dur) { float out = fade(t, dur, 7), in = ease(clamp(t / 4)), ex = m.eye(0), ez = m.eye(2);
        hex(m, 0, 0.15f, 0, ex, 0, ez, 1.5f * in, 0.22f * out, 0, t * 0.1f, true);
        for (int i = 0; i < 6; i++) { float e = t - 2 - i * 0.6f; if (e <= 0) continue; float a = TAU * i / 6 + 0.3f, q = mix(3.0f, 1.15f, ease(clamp(e / 3))), v = (i % 3 - 1) * 0.6f, x = cos(a) * q, z = sin(a) * q; weapon(m, PINF, x, 0.1f + v * q * 0.5f, z, 0.07f, (float) Math.atan2(cos(a), sin(a)), PI / 2 - v * 0.4f, out); line(m, cos(a) * (q + 1.2f), 0.1f + v * (q + 1.2f) * 0.5f, sin(a) * (q + 1.2f), x, 0.1f + v * q * 0.5f, z, 0, 1, 0.08f * out * (1 - clamp(e / 8)), 2, t, i); }
        flash(m, 0, 0.1f, 0, 1.0f, t - 4, SUN, PINK, 3); }
    /** What is left of the regalia stays with him: a short sword and an axe circle his waist. */
    private static void kept(MagicMesh m, float t, float dur) { float out = fade(t, dur, 14), in = ease(clamp(t / 8)); boolean own = own(m, 0, 0); float R = own ? 2.2f : 1.0f;
        for (int i = 0; i < 2; i++) { float a = t * 0.09f + PI * i, x = cos(a) * R, z = sin(a) * R, y = (own ? -0.3f : 0) + 0.1f * sin(t * 0.15f + i); prop(m, i == 0 ? SWORDF : AXEF, x, y, z, 0.038f * in, -a, PI / 2, out); hex(m, x, y, z, cos(a), 0, sin(a), 0.4f * in, 0.05f * out, i + 1, t * 0.1f, false); sweep(m, 0, y, 0, 1, 0, 0, 0, 0, 1, R, a - 1.3f, a - 0.3f, 0.07f * out, i, t); } }
    /** Barrier Cannon: six long plates slam into a hexagonal barrel, the muzzle charges and a thick beam rams through rings of hexagons. */
    private static void cannon(MagicMesh m, float t, float dur, float len) { float L = Math.max(7, len), out = fade(t, dur, 5), in = ease(clamp(t / 5)), y = -0.8f, z = 1.35f;
        for (int i = 0; i < 6; i++) { float a = TAU * i / 6 + 0.5f, q = mix(1.4f, 0.34f, in); line(m, 2.4f, y + sin(a) * q, z + cos(a) * q, 4.0f, y + sin(a) * q, z + cos(a) * q, 0, 1, 0.14f * out, i % 2 == 0 ? 0 : 1, t, i); }
        hex(m, 4.1f, y, z, 1, 0, 0, 0.42f * in, 0.1f * out, 2, t * 0.3f, true); hex(m, 2.4f, y, z, 1, 0, 0, 0.42f * in, 0.09f * out, 0, t * 0.3f, false);
        if (t < 8) { flash(m, 4.2f, y, z, 0.6f * in, t % 4, SUN, PINK, 2); return; } float e = t - 8, x = Math.min(L, 4.2f + 3.5f * e), thin = 1 - clamp((e - 10) / 8);
        line(m, 4.2f, y, z, x, y, z * (1 - x / L), 0, 1, 0.45f * thin * out, 3, t, 7); for (int k = 0; k < 3; k++) { n = 0; for (int i = 0; i <= 18; i++) { float q = i / 18f, at = mix(4.2f, x, q), a = at * 1.3f - t * 0.8f + TAU * k / 3; to(at, y + sin(a) * 0.5f, z * (1 - at / L) + cos(a) * 0.5f, 0.13f * thin * out * sin(PI * (0.05f + 0.9f * q))); } MAT = k == 0 ? 0 : k; rope(m, 3, t, 0.02f, k, W0, true); MAT = 0; }
        for (int i = 0; i < 4; i++) { float at = 5 + i * (L - 5) / 4; if (at < x) hex(m, at, y, z * (1 - at / L), 1, 0, 0, 0.8f + e * 0.07f, 0.11f * thin * out, i % 2 + 1, i + t * 0.1f, false); } }
    private static void shatter(MagicMesh m, float t, float dur) { float o = ease(clamp(t / 6));
        flash(m, 0, 0.3f, 0, 2.0f, t, SUN, VIOLET, 4); splinters(m, 0, 0.3f, 0, t, 18, 4.5f, 0.65f); splinters(m, 0, 0.3f, 0, t - 3, 10, 3.0f, 0.4f);
        hex(m, 0, 0.3f, 0, m.eye(0), 0, m.eye(2), 3.0f * o, 0.3f * (1 - clamp(t / 15)), 1, t * 0.08f, false); floor(m, 0, G + 0.1f, 0, 4.0f * ease(clamp(t / 10)), 0.35f * (1 - clamp(t / 17)), 2, false); }
    private static void drop(MagicMesh m, float t, float dur, float len) { float L = Math.max(5, len), out = fade(t, dur, 4), f = clamp(t / 7), x = L, y = mix(3.6f, -0.3f, f * f);
        hex(m, x, 4.2f, 0, 0, 1, 0, 1.0f * ease(clamp(t / 3)), 0.17f * out, 0, t * 0.1f, true); weapon(m, TRIDENTF, x, y, 0, 0.09f, PI / 2, PI / 2, out); line(m, x, 4.2f, 0, x, y + 0.6f, 0, 0, 1, 0.13f * (1 - clamp((t - 7) / 6)), 1, t, 3); if (t > 7) floor(m, x, G + 0.12f, 0, 1.8f * ease(clamp((t - 7) / 5)), 0.2f * out, 2, false); }
    /** Barrier Shove: a wide wall of cells is rammed forward and cracks apart at the end of the push. */
    private static void shove(MagicMesh m, float t, float dur, float len) { float L = Math.max(4, Math.min(7, len)), out = fade(t, dur, 5), x = mix(3.8f, L, ease(clamp(t / 9))), br = ease(clamp((t - 10) / 7));
        for (int i = 0; i < 9; i++) { int row = i / 3, col = i % 3; float z = (col - 1) * 1.25f + (row % 2) * 0.6f - 0.3f, y = -1.3f + row * 0.68f; float bx = x + br * (rnd(i, 1) * 1.6f), bz = z * (1 + br * 0.8f), by = y + br * (rnd(i, 2) - 0.6f) * 1.2f; hex(m, bx, by, bz, 1, br * (rnd(i, 3) - 0.5f), br * (rnd(i, 4) - 0.5f), 0.66f * (1 - br * 0.6f), (own(m, 0, 0) ? 0.075f : 0.11f) * out, i % 3 == 0 ? 2 : 1, 0.5236f + br * i, false); }
        for (int k = -1; k <= 1; k += 2) { line(m, 1.8f, G + 0.15f, k * 1.6f, x, G + 0.15f, k * 1.6f, 0, 1, 0.1f * out, 0, t, k + 2); if (t < 12) hex(m, x - 0.8f - 0.3f * k, -0.4f, k * 0.2f, 1, 0, 0, 1.2f, 0.05f * out, 0, 0.5236f, false); } }

    // ------------------------------------------------------------------ round him and on the field
    /** Hexagon Wall: cell by cell the honeycomb flips in and locks from the foot in the middle outward; a light runs over it. */
    private static void wall(MagicMesh m, float t, float dur, float r) { float out = fade(t, dur, 14), D = own(m, 0, 0) ? 3.8f : 3.2f; int lit = (int) (t / 3) % 14; int i = 0;
        for (int row = 0; row < 4; row++) for (int col = -2; col <= 2; col++) { if (row % 2 == 1 && col == 2) continue; float z = (col + (row % 2) * 0.5f) * 1.05f, y = 0.55f + row * 0.9f, in = ease(clamp((t - Math.abs(z) * 2 - row * 2) / 6)); i++; if (in <= 0) continue; boolean glow = i % 14 == lit || i % 14 == (lit + 7) % 14;
            hex(m, D, y - (1 - in) * 0.4f, z, 1, 0, (1 - in) * 2, 0.6f * in, (glow ? 0.14f : 0.075f) * (own(m, 0, 0) ? 0.65f : 1) * out, glow ? 3 : (row + col & 1) == 0 ? 1 : 0, 0.5236f, false); }
        for (int k = -1; k <= 1; k += 2) line(m, D, 0.08f, k * 2.9f, D, 0.08f + 3.6f * ease(clamp(t / 12)), k * 2.9f, 0, 1, 0.14f * out, 2, t, k + 2); line(m, D, 0.1f, -2.9f, D, 0.1f, 2.9f, 0, ease(clamp(t / 8)), 0.16f * out, 1, t, 5); }
    /** Deflecting Pane: seven tall mirrors circle him inside two bright hoops; a glint runs from mirror to mirror. */
    private static void mirrors(MagicMesh m, float t, float dur, float r) { float out = fade(t, dur, 10), in = ease(clamp(t / 8)); boolean own = own(m, 0, 0); float R = own ? 3.4f : 2.0f;
        for (int i = 0; i < 7; i++) { float a = t * 0.05f + TAU * i / 7, x = cos(a) * R * in, z = sin(a) * R * in; boolean glint = (int) (t / 4) % 7 == i; hex(m, x, own ? 0.9f : 1.1f, z, cos(a), 0, sin(a), (own ? 0.5f : 0.7f) * in, (glint ? 0.16f : 0.09f) * out * near(m, x, z), glint ? 3 : 1, 0.5236f, !own); }
        ring(m, 0, 0.12f, 0, R * in, 0.14f * out, 0); ring(m, 0, own ? 0.2f : 2.1f, 0, R * in, 0.08f * out, 2); }
    private static void rebound(MagicMesh m, float t, float dur) { float out = fade(t, dur, 6), o = ease(clamp(t / 3)); hex(m, 0, 0.2f, 0, m.eye(0), 0, m.eye(2), 1.3f * o, 0.2f * out, 3, 0.5236f, true); flash(m, 0, 0.2f, 0, 1.0f, t, SUN, VIOLET, 2); rays(m, 0, 0.2f, 0, t, 1.3f, 9, 0.12f, 1, 2, t); hex(m, 0, 0.2f, 0, m.eye(0), 0, m.eye(2), 2.1f * ease(clamp(t / 8)), 0.11f * (1 - clamp(t / 12)), 2, 0.5236f, false); }
    /** Barrier Armour: bands wind up round his body, plates clamp over them, a thin coat runs out to friends. */
    private static void armour(MagicMesh m, float t, float dur) { float out = fade(t, dur, 10); boolean own = own(m, 0, 0); float up = ease(clamp(t / 14)), R = own ? 1.9f : 0.7f;
        for (int k = 0; k < 2; k++) { n = 0; for (int i = 0; i <= 24; i++) { float q = i / 24f * up, a = q * TAU * 2.4f + PI * k + t * 0.06f; to(cos(a) * R, G + 0.1f + q * (own ? 0.9f : 2.1f), sin(a) * R, 0.11f * sin(PI * (0.04f + 0.92f * i / 24f)) * out); } MAT = k + 1; rope(m, 3, t, 0.01f, k, W0, true); MAT = 0; }
        for (int i = 0; i < 6; i++) { float e = t - 8 - i; if (e <= 0) continue; float a = TAU * i / 6 + 0.4f, q = mix(own ? 3.6f : 2.4f, own ? 2.8f : R + 0.12f, ease(clamp(e / 5))), x = cos(a) * q, z = sin(a) * q; hex(m, x, G + (own ? 1.15f : 0.7f + (i % 2) * 0.6f), z, cos(a), 0, sin(a), 0.42f, 0.1f * out * (own ? 1 : near(m, x, z)), 1, 0.5236f, true); }
        floor(m, 0, G + 0.1f, 0, 5.0f * ease(clamp((t - 14) / 14)), t > 14 ? 0.18f * (1 - clamp((t - 14) / 20)) : 0, 2, false); floor(m, 0, G + 0.14f, 0, 1.4f * up, 0.14f * out, 0, false); }
    /** Spatial Lock: stakes slam down round the ground, bars snap between them and a great padlock shuts above. */
    private static void lock(MagicMesh m, float t, float dur, float r) { float out = fade(t, dur, 10), R = Math.max(3, Math.min(5, r)); boolean own = own(m, 0, 0); float cx = own ? 1.5f : 0;
        for (int i = 0; i < 6; i++) { float a = TAU * i / 6 + 0.5236f, a2 = a + TAU / 6, down = ease(clamp((t - i) / 5)), x = cx + cos(a) * R, z = sin(a) * R; if (down <= 0) continue; float top = 2.4f, lift = (1 - down) * 4;
            line(m, x, 0.05f + lift, z, x, top + lift, z, 0, 1, 0.2f * out * near(m, x, z), i % 2 == 0 ? 0 : 1, t, i);
            float bar = ease(clamp((t - 7 - i) / 4)); if (bar > 0) { float x2 = cx + cos(a2) * R, z2 = sin(a2) * R; line(m, x, top, z, x2, top, z2, 0, bar, 0.09f * out, 2, t, i + 6); line(m, x, 0.15f, z, x2, 0.15f, z2, 0, bar, 0.11f * out, 1, t, i + 12); line(m, x, top, z, cx, 4.0f, 0, 0, bar, 0.04f * out, 3, t, i + 18); } }
        float shut = ease(clamp((t - 12) / 5)); if (t > 12) { prop(m, LOCKF, cx, 4.2f + (1 - shut) * 1.5f, 0, 0.085f, (float) Math.atan2(m.eye(0) - cx, m.eye(2)), 0, out * shut); hex(m, cx, 4.5f, 0, m.eye(0) - cx, 0, m.eye(2), 1.3f * ease(clamp((t - 17) / 8)), t > 17 ? 0.13f * (1 - clamp((t - 17) / 10)) : 0, 3, 0.5236f, false); }
        floor(m, cx, 0.1f, 0, R * ease(clamp(t / 8)), 0.14f * out, 0, false); }
    /** Voodoo Shangrila: the dark dome knits shut over a ritual floor; giant pins stand round its rim, masks hang and watch. */
    private static void shangrila(MagicMesh m, float t, float dur, float r) { float out = fade(t, dur, 14), R = Math.max(5.5f, Math.min(7, r)); dome(m, 0, 0, R, t, 0.11f * out, 0);
        floor(m, 0, 0.1f, 0, R * ease(clamp(t / 10)), 0.28f * out, 0, false); float beat = (t % 14) / 14; ring(m, 0, 0.14f, 0, R * 0.85f * ease(beat), 0.18f * out * (1 - beat), 2);
        for (int i = 0; i < 6; i++) { float a = TAU * i / 6 + 0.55f, x = cos(a) * R * 0.74f, z = sin(a) * R * 0.74f, up = ease(clamp((t - 8 - i) / 6)); if (up > 0) weapon(m, PINF, x, 2.5f * (1 - up) - 0.2f, z, 0.13f, -a, 0.3f, out * up); }
        for (int i = 0; i < 3; i++) { float a = TAU * i / 3 + 0.75f, x = cos(a) * R * 0.55f, z = sin(a) * R * 0.55f; weapon(m, MASKF, x, 1.8f + 0.2f * sin(t * 0.1f + i * 2), z, 0.075f, (float) Math.atan2(m.eye(0) - x, m.eye(2) - z), 0, out * ease(clamp((t - 18) / 8))); }
        for (int i = 0; i < 8; i++) { float a = TAU * i / 8, x = cos(a) * R * 0.45f, z = sin(a) * R * 0.45f; line(m, x, 0.1f, z, x, 0.1f + (0.45f + 0.2f * sin(t * 0.8f + i)) * ease(clamp((t - 10) / 8)), z, 0, 1, 0.13f * out * near(m, x, z), 2, t, i); } }
    private static void ritual(MagicMesh m, float t, float dur) { float out = fade(t, dur, 10);
        n = 0; for (int i = 0; i <= 5; i++) { float a = TAU * (i * 2 % 5) / 5, q = 5 * ease(clamp(t / 6)); to(cos(a) * q, G + 0.12f, sin(a) * q, 0.18f * out); } MAT = 2; rope(m, 3, t, 0.01f, 1, W0, true); MAT = 0;
        floor(m, 0, G + 0.1f, 0, 5.4f * ease(clamp(t / 9)), 0.3f * out, 0, false); for (int i = 0; i < 5; i++) { float a = TAU * i / 5, x = cos(a) * 5 * ease(clamp(t / 6)), z = sin(a) * 5 * ease(clamp(t / 6)); line(m, x, G + 0.1f, z, x, G + 0.1f + 2.2f * sin(PI * clamp(t / 18)), z, 0, 1, 0.16f * out * near(m, x, z), 2, t, i); } }
    private static void crack(MagicMesh m, float t, float dur) { float out = fade(t, dur, 6), o = ease(clamp(t / 3)); hex(m, 0, 0.15f, 0, m.eye(0), 0, m.eye(2), 1.4f * o, 0.2f * out, 0, 0.5236f, true); flash(m, 0, 0.15f, 0, 0.8f, t, SUN, PINK, 2);
        for (int i = 0; i < 5; i++) { float a = i * 1.3f; line(m, 0, 0.15f, 0, sin(a) * 1.3f * o, 0.15f + cos(a) * 1.3f * o, 0.2f * sin(a * 3), 0.15f, 1, 0.07f * out, 3, t, i); } splinters(m, 0, 0.15f, 0, t - 1, 8, 2.2f, 0.35f); }
    /** Voodoo Kingdom: a greater dome with a battlement, four towers that rise, weapons hanging point down and the crown over all. */
    private static void kingdom(MagicMesh m, float t, float dur, float r) { float out = fade(t, dur, 14), R = Math.max(7, Math.min(9, r)); dome(m, 0, 0, R, t, 0.12f * out, 1);
        floor(m, 0, 0.1f, 0, R * ease(clamp(t / 10)), 0.3f * out, 1, false); floor(m, 0, 0.12f, 0, R * 0.55f * ease(clamp(t / 14)), 0.14f * out, 2, false);
        for (int i = 0; i < 4; i++) { float a = TAU * i / 4 + 0.7854f, x = cos(a) * R * 0.66f, z = sin(a) * R * 0.66f, up = ease(clamp((t - 6 - i * 2) / 10)); prop(m, TOWERF, x, -3.5f * (1 - up), z, 0.085f, -a, 0, out * up * near(m, x, z)); }
        for (int i = 0; i < 6; i++) { float a = TAU * i / 6 + 0.2f + t * 0.008f, x = cos(a) * R * 0.5f, z = sin(a) * R * 0.5f, in = ease(clamp((t - 14 - i) / 6)); weapon(m, i % 3 == 0 ? SWORDF : i % 3 == 1 ? TRIDENTF : AXEF, x, 3.6f + 0.15f * sin(t * 0.12f + i), z, 0.07f, -a, PI / 2, out * in); }
        float cr = ease(clamp((t - 20) / 10)); prop(m, CROWNF, 0, 5.2f + (1 - cr) * 2, 0, 0.11f, t * 0.03f, 0, out * cr); }
    private static void royal(MagicMesh m, float t, float dur) { float out = fade(t, dur, 10), q = 6 * ease(clamp(t / 8));
        floor(m, 0, G + 0.1f, 0, q, 0.35f * out, 1, false); floor(m, 0, G + 0.14f, 0, q * 0.6f, 0.18f * out, 2, false);
        for (int i = 0; i < 12; i++) { float a = TAU * i / 12, x = cos(a) * q, z = sin(a) * q; line(m, x, G + 0.1f, z, x, G + 0.1f + (i % 2 == 0 ? 1.6f : 0.9f) * sin(PI * clamp(t / 20)), z, 0, 1, 0.22f * out * near(m, x, z), i % 2 == 0 ? 0 : 1, t, i); } }
    private static void seal(MagicMesh m, float t, float dur) { float out = fade(t, dur, 7), o = ease(clamp(t / 4)); floor(m, 0, G + 0.1f, 0, 1.7f * o, 0.2f * out, 1, true);
        for (int i = 0; i < 4; i++) { float a = TAU * i / 4 + 0.6f, x = cos(a) * 1.3f, z = sin(a) * 1.3f, h = 2.0f * ease(clamp((t - 2 - i * 0.5f) / 3)); if (h > 0) line(m, x, G + 0.05f, z, x * 0.45f, G + h, z * 0.45f, 0.08f, 1, 0.22f * out * near(m, x, z), i % 2 == 0 ? 2 : 3, t, i); } flash(m, 0, 0.1f, 0, 1.0f, t - 2, SUN, VIOLET, 3); }
    /** Barrier Reclaim: every barrier of the day comes flying home and sinks into him, then he flares. */
    private static void reclaim(MagicMesh m, float t, float dur) { float out = fade(t, dur, 8);
        for (int i = 0, c = m.some(14, 9); i < c; i++) { float f = clamp((t - i * 0.9f) / 16); if (f <= 0 || f >= 1) continue; float a = i * 2.4f, q = 6 * (1 - ease(f)) + 0.3f, y = (rnd(i, 1) * 3 - 0.6f) * (1 - f), x = cos(a) * q, z = sin(a) * q; hex(m, x, y, z, cos(a), 0, sin(a), 0.55f * (1 - f * 0.7f), 0.11f * near(m, x, z), i % 3 == 0 ? 2 : 1, a + t * 0.2f, false); line(m, cos(a) * (q + 1.3f), y * 1.2f, sin(a) * (q + 1.3f), x, y, z, 0, 1, 0.07f * near(m, x, z), 0, t, i); }
        float e = t - 26; if (e > 0) { floor(m, 0, G + 0.1f, 0, 4 * ease(clamp(e / 8)), 0.35f * (1 - clamp(e / 18)), 3, false); hex(m, 0, G + 0.15f + 2.0f * clamp(e / 12), 0, 0, 1, 0, 1.2f, 0.18f * out * (1 - clamp(e / 16)), 1, 0.5236f, true); if (!own(m, 0, 0)) flash(m, 0, 0.3f, 0, 1.6f, e, SUN, VIOLET, 3); } }
    /** Barrier Stairs: thick hexagon steps pop up one above the other in front of him, arrows of light running up them. */
    private static void stairs(MagicMesh m, float t, float dur, float r) { float out = fade(t, dur, 8);
        for (int i = 0; i < 5; i++) { float e = t - i * 3; if (e <= 0) continue; float in = ease(clamp(e / 4)), x = 2.2f + i * 1.3f, y = 0.2f + i * 0.55f, w = 0.13f * out; floor(m, x, y * in, 0, 0.85f * in, w, i % 2 == 0 ? 1 : 0, true); floor(m, x, y * in - 0.16f, 0, 0.85f * in, w * 0.7f, 0, false); }
        float f = (t % 12) / 12; for (int k = 0; k < 2; k++) { float g0 = (f + k * 0.5f) % 1, x = 2.2f + g0 * 5.2f, y = 0.45f + g0 * 2.2f; if (t > 8) for (int s = -1; s <= 1; s += 2) line(m, x - 0.45f, y - 0.19f, s * 0.45f, x, y, 0, 0, 1, 0.08f * out, 3, t, k + s); } }
    /** Barrier Lattice: a honeycomb is laid over the ground from its middle; every half second a ring of cells heaves up and presses down. */
    private static void lattice(MagicMesh m, float t, float dur, float r) { float out = fade(t, dur, 10); float beat = (t % 10) / 10;
        for (int ring = 0; ring <= 3; ring++) for (int i = 0, c = ring == 0 ? 1 : ring * 6; i < c; i++) { float a = TAU * i / c, q = ring * 1.55f, x = cos(a) * q, z = sin(a) * q, in = ease(clamp((t - ring * 3) / 6)); if (in <= 0) continue; float hit = clamp(1 - Math.abs(beat * 4.5f - 0.5f - ring)), y = 0.1f + 0.7f * hit; floor(m, x, y, z, 0.8f * in, (0.08f + 0.07f * hit) * out, hit > 0.4f ? 3 : ring % 2, false); } }
}
