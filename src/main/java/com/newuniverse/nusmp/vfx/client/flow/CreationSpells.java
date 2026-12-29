package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Creation Magic: raw mana, white-silver and colourless, is drawn as a plan of bright lines, filled with little cubes and stands there solid; when it is spent it falls back into cubes. */
final class CreationSpells extends MagicArt {
    private static final String[] PAGES = {"created_blade", "created_wall", "arsenal", "created_crystal_armor", "wind_hawk", "climbing_coelacanth", "created_spear", "created_shield", "created_arrows", "created_chains", "created_hammer", "created_steed", "created_cage", "created_repairs", "created_colossus", "ultimate_creation"};
    private static final int BLADE = 0, WALLP = 1, ARSENAL = 2, ARMOR = 3, HAWK = 4, FISH = 5, SPEARP = 6, SHIELDP = 7, ARROWS = 8, CHAINS = 9, HAMMERP = 10, STEED = 11, CAGE = 12, REPAIRS = 13, COLOSSUS = 14, ULTIMATE = 15;
    @Override String[] pages() { return PAGES; }
    private static final float HX = 0.70f, HY = -0.34f, HZ = 0.36f;
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        clear(); G = -1.55f; switch (spell) {
            case BLADE -> blade(m, t, dur, len); case WALLP -> wall(m, t, dur, len); case HAWK -> hawks(m, t, dur, len); case FISH -> fish(m, t, dur, len); case SPEARP -> spear(m, t, dur, len); case ARROWS -> arrows(m, t, dur, len); case CHAINS -> chains(m, t, dur, len); case STEED -> steed(m, t, dur, len); default -> { return false; }
        } if (spell != WALLP) OwnEye.out(m, 0, G); return true;
    }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        clear(); G = 0.03f; switch (spell) { case ARSENAL -> arsenal(m, t, dur, r); case ARMOR -> { armor(m, t, dur, r); OwnEye.out(m, 0, G); OwnEye.calm(m, t, dur); } case SHIELDP -> shield(m, t, dur, r); case HAMMERP -> hammer(m, t, dur, r); case CAGE -> cage(m, t, dur, r); case REPAIRS -> repairs(m, t, dur, r); case COLOSSUS -> colossus(m, t, dur, r); case ULTIMATE -> genesis(m, t, dur, r); default -> { return false; } } return true;
    }
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        clear(); G = -0.95f; switch (spell) { case HAWK -> struck(m, t, dur, p, false); case ARROWS -> struck(m, t, dur, p, true); default -> { return false; } } return true;
    }
    @Override float blow(int spell, float dur) { return spell == ULTIMATE && dur > 180 ? 130 : spell == HAMMERP ? 13 : -1; }

    // ------------------------------------------------------------------ the kit of this magic
    static final int WHITE = 0xFFFFFFFF, INK = 0xFF0B0A10, DUST = 0xFF8E7F70, MUD = 0xFF5A4238;
    static final float TAU = 6.2832f, PI = 3.1416f;
    static final int KIT = picture("magic_kit_creation");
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
    private static final PaintFigure BLADEF = figure("creation_blade"), SPEARF = figure("creation_spear"), AXE = figure("creation_axe"), HAMMERF = figure("creation_hammer"), BOW = figure("creation_bow"), SHIELDF = figure("creation_shield"), ARROW = figure("creation_arrow"), HORSE = figure("creation_steed"),
        HAWKF = figure("creation_hawk"), FISHF = figure("creation_coelacanth"), WALLF = figure("creation_wall"), BAR = figure("creation_bar"), LOCK = figure("creation_lock"), ANVIL = figure("creation_anvil"), BENCH = figure("creation_bench"), FURNACE = figure("creation_furnace"), MALLET = figure("creation_mallet"), GIANT = figure("creation_colossus"), CUIRASS = figure("creation_cuirass"), PAULDRON = figure("creation_pauldron"), GREAVE = figure("creation_greave");
    private static PaintFigure figure(String name) { return new PaintFigure(name, KIT); }
    private static void clear() { n = 0; g = 0; TEAR = 0; HAIR = 0.72f; MAT = 0; PaintFigure.rest(); }
    private static final int SILVER = 0xFFD8E6F0, TEAL = 0xFF2AB498, MINT = 0xFF9CF0D0, DEEP = 0xFF17665E;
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
    // ------------------------------------------------------------------ making and unmaking
    /** A small cube of raw mana, tumbling. */
    private static void cube(MagicMesh m, float x, float y, float z, float s, float a, int i) { if (s < 0.015f) return; block(m, x, y, z, cos(a), 0, sin(a), -sin(a) * 0.5f, 0.87f, cos(a) * 0.5f, s, s, s, OWN, OWN, i % 3 == 0 ? WHITE : i % 3 == 1 ? 0xFFC8FFF0 : SILVER); }
    /** Cubes falling together into a shape of half-width w and height h standing on (x, y, z); {@code q} 0..1 of the way. */
    private static void gather(MagicMesh m, float x, float y, float z, float w, float h, float q, float s, int many, int salt) { if (q <= 0 || q >= 1) return; for (int i = 0, k = m.some(many, many / 2); i < k; i++) { float e = ease(clamp(q * 1.6f - 0.6f * rnd(i, salt))), a = TAU * rnd(i, salt + 1), d = (1 - e) * (0.5f + 0.35f * Math.min(2, h) + 0.5f * rnd(i, salt + 2)), tx = x + (rnd(i, salt + 3) - 0.5f) * w * 2, ty = y + rnd(i, salt + 4) * h, tz = z + (rnd(i, salt + 5) - 0.5f) * w * 2; if (e < 0.99f) cube(m, tx + cos(a) * d, ty + (rnd(i, salt + 6) - 0.3f) * d, tz + sin(a) * d, s * (0.4f + 0.6f * e), (1 - e) * 5 + i, i); } }
    /** The same cubes falling apart again. */
    private static void unmake(MagicMesh m, float x, float y, float z, float w, float h, float e, float s, int many, float life, int salt) { if (e < 0 || e >= life) return; for (int i = 0, k = m.some(many, many / 2); i < k; i++) { float a = TAU * rnd(i, salt), v = (0.03f + 0.07f * rnd(i, salt + 1)) * e, ty = y + rnd(i, salt + 2) * h; cube(m, x + (rnd(i, salt + 3) - 0.5f) * w * 2 + cos(a) * v, Math.max(G + 0.04f, ty + 0.05f * e - 0.012f * e * e), z + (rnd(i, salt + 4) - 0.5f) * w * 2 + sin(a) * v, s * (1 - e / life), e * 0.3f + i, i); } }
    /** A square frame of light at height y: the plan being filled. */
    private static void frame(MagicMesh m, float x, float y, float z, float w, float d, float wide, float a) { if (wide < 0.004f) return; float c = cos(a), s = sin(a); n = 0; for (int i = 0; i <= 4; i++) { float u = (i % 4 == 1 || i % 4 == 2) ? w : -w, v = i % 4 >= 2 ? d : -d; to(x + u * c - v * s, y, z + u * s + v * c, wide); } MAT = 1; rope(m, 2, 0, 0, 1, WHITE, false); MAT = 0; }
    /**
     * A thing made: standing on (x, y, z), its front to (fx, fz), {@code q} 0..1 made (cubes first, then it fills from the foot up inside its plan). w and h are its half-width and height in blocks, for the plan and the cubes.
     */
    private static void make(MagicMesh m, PaintFigure f, float x, float y, float z, float fx, float fz, float size, float q, float w, float h, int salt) {
        if (q <= 0.01f || size < 0.003f) return; float l = 1 / Math.max(1e-4f, far(fx, 0, fz)); fx *= l; fz *= l; float up = ease(clamp((q - 0.3f) / 0.7f));
        gather(m, x, y, z, w, h, q, 0.06f + 0.03f * Math.min(2, h), 12, salt);
        if (up > 0.03f) place(m, f, x, y, z, fz, 0, -fx, 0, up, 0, size, WHITE);
        if (q < 1) { float a = (float) Math.atan2(fx, fz); frame(m, x, y + h * up, z, w, w * 0.6f, 0.022f, -a); frame(m, x, y + 0.02f, z, w * 1.1f, w * 0.7f, 0.016f, -a); }
    }
    /** A weapon flying or hanging with its long axis (the figure's y) along d. */
    private static void along(MagicMesh m, PaintFigure f, float x, float y, float z, float dx, float dy, float dz, float roll, float size) {
        if (size < 0.003f) return; float l = 1 / Math.max(1e-4f, far(dx, dy, dz)); dx *= l; dy *= l; dz *= l; axes(dx, dy, dz); float c = cos(roll), s = sin(roll); place(m, f, x, y, z, AAX * c + BBX * s, AAY * c + BBY * s, AAZ * c + BBZ * s, dx, dy, dz, size, WHITE);
    }
    /** A flat slash of mana. */
    private static void sweep(MagicMesh m, float sx, float sy, float sz, float ex, float ey, float ez, float oy, float oz, float a, float b, float w, float t, int mat, int salt) {
        if (b - a < 0.02f || w < 0.004f) return; n = 0; int c = m.some(18, 12); for (int i = 0; i <= c; i++) { float f = mix(a, b, i / (float) c), h = 4 * f * (1 - f), s = i / (float) c; to(mix(sx, ex, f), mix(sy, ey, f) + oy * h, mix(sz, ez, f) + oz * h, w * (i == c ? 0.2f : 0.15f + 0.85f * s)); } MAT = mat; rope(m, 3, t, 0.6f, salt, WHITE, true); MAT = 0;
    }
    private static void shock(MagicMesh m, float x, float z, float R, float h, float tear, float ph, int salt) { if (tear >= 1 || h <= 0.02f) return; TEAR = tear; MAT = 1; h *= own(m, x, z) ? 0.5f : 1; crest(m, x, z, R, h, 9, 0.25f, ph, salt); TEAR = 0; MAT = 0; }
    private static void clink(MagicMesh m, float x, float y, float z, float r, float e) { flash(m, x, y, z, r, e, WHITE, MINT, 3); sparks(m, x, y, z, 0, 0.4f, 0, e, 8, 8, 0.15f, 0.8f, 3); }

    // ------------------------------------------------------------------ the pages
    /** Created Blade: the sword is drawn out of nothing over the hand, then thrown with its crescent. */
    private static void blade(MagicMesh m, float t, float dur, float len) {
        float made = clamp(t / 7), go = clamp((t - 8) / Math.min(8, 3 + len * 0.2f)), out = clamp((t - 9) / (dur - 10)), x = HX + 0.4f + (len - HX - 0.6f) * go;
        if (t < 8) { gather(m, HX + 0.5f, HY + 0.2f, HZ + 0.2f, 0.15f, 0.9f, made, 0.07f, 14, 3); along(m, BLADEF, HX + 0.5f, HY - 0.1f, HZ + 0.2f, 0.25f, 1, 0.25f, t * 0.1f, 0.030f * ease(made)); }
        else if (go < 1) along(m, BLADEF, x - 0.9f, mix(HY, -0.1f, go), mix(HZ, 0, go), 1, 0, 0, 1.57f + t * 0.9f, 0.036f);
        if (t > 7 && out < 1) for (int k = 0; k < 2; k++) { n = 0; int c = m.some(18, 12); for (int i = 0; i <= c; i++) { float a = -1.2f + 2.4f * i / c, w = sin(PI * i / c); to(x - 0.2f - 0.9f * (1 - cos(a)) - 0.5f * k, -0.15f + 0.1f * a, sin(a) * (1.3f - 0.3f * k), (0.16f - 0.07f * k) * w * (1 - out) * clamp(go * 3)); } MAT = k == 0 ? 0 : 1; rope(m, 3, t, 0, k, WHITE, true); MAT = 0; }
        clink(m, len - 0.3f, -0.1f, 0, 1.0f, t - 8 - 8); unmake(m, x - 0.4f, -0.3f, 0, 0.3f, 0.6f, t - 15, 0.09f, 14, dur - 15, 7);
    }
    /** Created Wall: along the way (its left end at 0 0 0, the caster behind it at +z) a plan is ruled round the blocks of the spell, stone cubes stream into it and a carved gilded footing stands up on both its faces, low enough to be seen over. */
    private static void wall(MagicMesh m, float t, float dur, float len) {
        G = 0.03f; float L = Math.max(3, Math.min(len, 6)), mid = L / 2, out = t - dur + 14, w = L / 6, s = w / 37.2f; for (int i = 0; i < 6; i++) { int f = i < 3 ? 1 : -1; float x = L * (i % 3 + 0.5f) / 3, z = f * 1.0f, q = clamp((t - 1 - i % 3 * 2.5f) / 11); if (out < 2) make(m, WALLF, x, G, z, 0, f, s, q * 1.001f, w, s * 58, i * 7 + 1); else unmake(m, x, G, z, w, s * 56, out - 2, 0.13f, 9, 12, i + 2); }
        gather(m, mid, G, 0, mid, 2.9f, clamp((t + 1) / 9), 0.16f, 18, 40); sweep(m, mid + 0.4f, 1.3f, 2.2f, mid, G + 0.1f, 1.1f, 0.4f, 0, clamp((t - 2) / 5), ease(clamp(t / 4)), 0.05f, t, 1, 1); frame(m, mid, G + 0.02f, 0, mid + 0.25f, 1.45f, 0.04f * clamp(t / 3) * (1 - clamp((t - 16) / 6)), 0); for (int i = 0; i < 4; i++) dust(m, L * (i + 0.5f) / 4, 0.3f, i % 2 * 2.4f - 1.2f, 0.5f + 0.04f * t, i, 0.6f * clamp(t / 3) * (1 - clamp((t - 8) / 12)));
    }
    /** Arsenal: a ring of weapons is made round him, one after another, turning, and goes out in volleys. */
    private static void arsenal(MagicMesh m, float t, float dur, float r) {
        float out = clamp((t - dur + 12) / 12), spin = t * 0.035f; boolean own = own(m, 0, 0); float R = own ? 2.6f : 1.9f; for (int i = 0; i < 8; i++) { float a = TAU * i / 8 + spin, q = clamp((t - i * 2.4f) / 10); if (q <= 0) continue; PaintFigure f = i % 4 == 0 ? BLADEF : i % 4 == 1 ? SPEARF : i % 4 == 2 ? AXE : BOW; float cycle = (t + i * 7) % 56, fly = t > 30 && out == 0 ? clamp((cycle - 44) / 6) : 0, d = R + fly * r * 1.2f, c = cos(a), s = sin(a), y = G + (own ? 1.75f : 1.0f) + 0.12f * sin(t * 0.13f + i * 1.9f);
            if (out >= 1) continue; if (fly <= 0) { along(m, f, c * d, y - 0.55f * ease(q), s * d, c * 0.15f, 1, s * 0.15f, spin * 2, 0.026f * ease(q) * (1 - out)); if (q < 1) gather(m, c * d, y - 0.5f, s * d, 0.2f, 1.1f, q, 0.09f, 7, i * 5); } else if (fly < 1) { along(m, f, c * d, y, s * d, c, 0, s, t * 0.8f, 0.030f); sweep(m, c * R, y, s * R, c * (d - 0.4f), y, s * (d - 0.4f), 0, 0, 0, 1, 0.06f, t, 1, i); } }
        frame(m, 0, G + 0.04f, 0, R * 0.72f, R * 0.72f, 0.03f * ease(clamp(t / 8)) * (1 - out), spin); frame(m, 0, G + 0.05f, 0, R * 0.72f, R * 0.72f, 0.02f * ease(clamp(t / 8)) * (1 - out), spin + PI / 4); unmake(m, 0, G + 0.6f, 0, R, 0.8f, t - dur + 12, 0.11f, 24, 12, 3);
    }
    /** Crystal Armour: plates of crystal made out of the air close on him. */
    private static void armor(MagicMesh m, float t, float dur, float r) {
        float in = ease(clamp(t / 12)), out = clamp((t - dur + 8) / 8); boolean own = own(m, 0, 0); float far = own ? 1.55f : 0.36f, s = 0.062f; if (out < 1) { float d = mix(2.4f, far, in), y = G, spin = (1 - in) * 3 + (own ? t * 0.04f : 0);
            for (int i = 0; i < 2; i++) { float a = spin + (i == 0 ? 0 : PI), c = cos(a), sn = sin(a); make(m, CUIRASS, c * d * (own ? 1 : 0.25f), y + (own ? 1.15f : 0.78f), sn * d * (own ? 1 : 0.25f), c, sn, s * (1 - out), clamp(t / 10), 0.3f, 0.75f, i + 1); }
            for (int i = 0; i < 2; i++) { float a = spin + PI / 2 + i * PI, c = cos(a), sn = sin(a); make(m, PAULDRON, c * d * (own ? 1 : 1.1f), y + (own ? 1.65f : 1.35f), sn * d * (own ? 1 : 1.1f), 1, 0, s * (1 - out), clamp((t - 3) / 9), 0.2f, 0.5f, i + 5); make(m, GREAVE, c * d * 0.55f * (own ? 1 : 1.0f), y + (own ? 0.7f : 0), sn * d * 0.55f, 1, 0, s * (1 - out), clamp((t - 1) / 9), 0.18f, 0.55f, i + 9); } }
        for (int i = 0; i < 2; i++) frame(m, 0, G + 0.04f + (own ? 0 : 1.95f * (((t * 0.04f) + i * 0.5f) % 1)), 0, own ? 1.1f : 0.55f, own ? 1.1f : 0.55f, 0.025f * in * (1 - out), t * 0.07f + i); clink(m, own ? 1.4f : 0, G + 1.0f, 0, 0.8f, t - 12); unmake(m, 0, G + 0.3f, 0, far, 1.3f, t - dur + 8, 0.09f, 18, 8, 4);
    }
    /** Wind Hawks: two hawks of wind streams are made above the hand and hunt, one high, one low. */
    private static void hawks(MagicMesh m, float t, float dur, float len) {
        float fly = Math.min(13, 6 + len * 0.3f); for (int i = 0; i < 2; i++) { float sgn = i * 2 - 1, f = clamp((t - 5 - i) / fly), e = sin(PI * f), x = mix(0.9f, len - 0.4f, f), y = mix(0.25f, 0, f) + e * (0.9f - i * 0.5f), z = mix(sgn * 0.9f, 0, f) + e * sgn * 1.2f;
            if (t < 5) gather(m, 1.0f, 0.1f, sgn * 0.9f, 0.3f, 0.4f, clamp(t / 6), 0.07f, 8, i + 2);
            if (f < 1) { float flap = sin(t * 1.5f + i * 2) * 28, size = 0.020f * ease(clamp(t / 5)); HAWKF.bend(1, 0, 0, flap); HAWKF.bend(2, 0, 0, -flap); HAWKF.bend(3, 0, 0, flap * 0.5f); HAWKF.bend(4, 0, 0, -flap * 0.5f); aim(m, HAWKF, x, y, z, 1, cos(PI * f) * 0.3f, -sgn * cos(PI * f) * 0.35f, sgn * 0.25f * e, size, WHITE); PaintFigure.rest(); }
            for (int k = -1; k <= 1; k += 2) sweep(m, 0.9f, 0.25f, sgn * 0.9f, len - 0.4f, 0, 0, 0.9f - i * 0.5f, sgn * 1.2f + k * 0.22f, Math.max(0, f - 0.4f), Math.max(0, f - 0.05f), 0.055f, t, k < 0 ? 3 : 1, i * 2 + k + 2); }
    }
    private static void struck(MagicMesh m, float t, float dur, float p, boolean stuck) {
        float k = Math.min(1.5f, Math.max(0.7f, p)), out = clamp((t - dur + 6) / 6); if (stuck) for (int i = 0; i < 4; i++) { float a = TAU * i / 4 + 0.4f, dy = 0.5f - 0.33f * i, e = ease(clamp((t - i) / 2.5f)), d = 0.35f + 1.8f * (1 - e); if (t > i && out < 1) along(m, ARROW, cos(a) * d * k, dy * 0.4f, sin(a) * d * k, -cos(a), -dy * 0.5f, -sin(a), i, 0.030f * k * (1 - out)); }
        else for (int i = 0; i < 3; i++) { float a0 = TAU * i / 3; n = 0; int c = m.some(18, 12); for (int j = 0; j <= c; j++) { float f = j / (float) c * ease(clamp(t / 8)), a = a0 + f * 7 + t * 0.4f, rr = (0.3f + 0.9f * f) * k; to(cos(a) * rr, -0.8f + 2.0f * f, sin(a) * rr, 0.08f * sin(PI * j / c) * (1 - out)); } MAT = i == 1 ? 1 : 3; rope(m, 3, t, 0.5f, i, WHITE, true); MAT = 0; }
        clink(m, 0, 0.1f, 0, 1.2f * k, t); shock(m, 0, 0, 0.4f + 0.12f * t, 0.3f * (1 - t / 14), clamp((t - 7) / 7), t, 2); unmake(m, 0, -0.4f, 0, 0.4f, 0.8f, t - 4, 0.09f, 12, 12, 3);
    }
    /** Climbing Coelacanth: a great old fish of mana swims up through the air in a slow wave, lifting what it passes. */
    private static void fish(MagicMesh m, float t, float dur, float len) {
        float f = clamp((t - 2) / (dur - 6)), x0 = own(m, 0, 0) ? 2.8f : 1.6f, x = mix(x0, len + 0.5f, f), y = -0.7f + 1.5f * f + 0.35f * sin(f * 9), grow = ease(clamp(t / 5)), out = clamp((t - dur + 5) / 5), wag = sin(t * 0.8f) * 22; gather(m, x0, -1.0f, 0, 0.6f, 0.8f, clamp(t / 6), 0.08f, 16, 3);
        if (out < 1) { for (int j = 1; j < 5; j++) FISHF.bend(j, 0, wag * (j % 2 == 0 ? -0.5f : 1), j > 2 ? wag * 0.4f : 0); aim(m, FISHF, x, y, 0.15f * sin(f * 7), 1, 0.22f + 0.25f * cos(f * 9), 0.1f * cos(f * 7), 0.1f * sin(t * 0.4f), 0.042f * grow * (1 - out), WHITE); PaintFigure.rest(); }
        for (int k = 0; k < 3; k++) { n = 0; int c = m.some(20, 12); for (int i = 0; i <= c; i++) { float q = Math.max(0, f - 0.45f * (1 - i / (float) c)); to(mix(x0, len + 0.5f, q) - 0.9f, -0.7f + 1.5f * q + 0.35f * sin(q * 9) + (k - 1) * 0.35f, 0.15f * sin(q * 7) + (k - 1) * 0.3f + 0.15f * sin(q * 25 + k * 2), 0.07f * i / c * (1 - out)); } MAT = k == 1 ? 1 : 0; rope(m, 3, t, 0.8f, k, WHITE, true); MAT = 0; }
        for (int i = 0, z = m.some(14, 8); i < z; i++) { float q = rnd(i, 3) * f, up = (t - q * (dur - 6) - 2); if (up > 0 && up < 14) cube(m, mix(1.6f, len, q) + (rnd(i, 4) - 0.5f), -1.45f + 0.16f * up, (rnd(i, 5) - 0.5f) * 1.6f, 0.11f * (1 - up / 14), up * 0.4f, i); } unmake(m, x, y - 0.3f, 0, 0.8f, 0.6f, t - dur + 5, 0.18f, 20, 8, 5);
    }
    /** Created Spear: drawn long beside him as a plan, filled, and thrust. */
    private static void spear(MagicMesh m, float t, float dur, float len) {
        float made = ease(clamp(t / 6)), go = ease(clamp((t - 6) / 5)), out = clamp((t - 13) / (dur - 13)), L = Math.max(4, len), x = HX - 0.5f + (L - 2.4f) * go;
        if (out < 1) along(m, SPEARF, x, mix(HY - 0.05f, -0.15f, go), mix(HZ + 0.25f, 0.15f, go), 1, 0, 0, t * 0.15f, 0.042f * made * (1 - out)); if (t < 7) gather(m, x + 1.0f, HY - 0.2f, HZ + 0.25f, 0.8f, 0.3f, clamp(t / 6), 0.06f, 14, 3);
        for (int i = 1; i < 4; i++) { float at = L * i / 4, e = t - 6 - i; if (e >= 0 && e < 6) { float R = 0.3f + 0.1f * e; n = 0; for (int k = 0; k <= 4; k++) { float a = TAU * k / 4 + 0.79f + e * 0.2f; to(at, -0.15f + sin(a) * R, cos(a) * R, 0.03f * (1 - e / 6)); } MAT = 1; rope(m, 2, 0, 0, 1, WHITE, false); MAT = 0; } }
        for (int k = 0; k < 2; k++) sweep(m, HX, -0.15f + (k * 2 - 1) * 0.2f, (k * 2 - 1) * 0.25f, L, -0.15f, 0, 0, 0, clamp((t - 9) / 8), go, 0.055f, t, k, k); clink(m, L - 0.2f, -0.15f, 0, 1.0f, t - 11); unmake(m, x + 1.0f, -0.4f, 0.15f, 0.9f, 0.4f, t - 13, 0.08f, 14, dur - 13, 8);
    }
    /** Created Shield: a shield made at his side goes round him. */
    private static void shield(MagicMesh m, float t, float dur, float r) {
        float out = clamp((t - dur + 10) / 10), q = clamp(t / 12); boolean own = own(m, 0, 0); float a = t * 0.11f, R = own ? 2.0f : 1.05f, c = cos(a), s = sin(a), y = G + (own ? 0.35f : 0.75f) + 0.08f * sin(t * 0.2f);
        if (out < 1) { make(m, SHIELDF, c * R, y, s * R, c, s, 0.044f * (1 - out), q, 0.45f, 1.0f, 3); if (t > 12) for (int k = 0; k < 2; k++) { n = 0; int cc = m.some(16, 10); for (int i = 0; i <= cc; i++) { float b = a - 1.7f * (1 - i / (float) cc) - 0.35f; to(cos(b) * R, y + 0.2f + 0.6f * k, sin(b) * R, 0.05f * i / cc * (1 - out)); } MAT = k; rope(m, 2, t, 0, k, WHITE, true); MAT = 0; } }
        frame(m, 0, G + 0.04f, 0, 0.8f, 0.8f, 0.025f * ease(clamp(t / 8)) * (1 - out), -a * 0.4f); unmake(m, c * R, y, s * R, 0.4f, 0.9f, t - dur + 10, 0.09f, 14, 10, 2);
    }
    /** Arrow Volley: four arrows are made over the hand and leave, each on its own curve. */
    private static void arrows(MagicMesh m, float t, float dur, float len) {
        float fly = Math.min(12, 5 + len * 0.3f); for (int i = 0; i < 4; i++) { float sx = 0.9f, sy = 0.15f + 0.3f * (i % 2), sz = (i - 1.5f) * 0.55f + 0.2f, q = clamp((t - i * 0.6f) / 6), f = clamp((t - 7 - i) / fly), e = sin(PI * f), x = mix(sx, len - 0.3f, f), y = mix(sy, 0, f) + e * (0.5f + 0.3f * i % 2), z = mix(sz, 0, f) + e * (i - 1.5f) * 0.9f;
            if (q < 1) gather(m, sx + 0.3f, sy - 0.1f, sz, 0.3f, 0.2f, q, 0.05f, 6, i); if (f < 1 && q > 0) along(m, ARROW, x, y, z, 1, PI * cos(PI * f) * 0.6f / len, PI * cos(PI * f) * (i - 1.5f) * 0.9f / len, t * 0.5f + i, 0.032f * ease(q));
            if (f > 0) sweep(m, sx, sy, sz, len - 0.3f, 0, 0, 0.5f + 0.3f * i % 2, (i - 1.5f) * 0.9f, Math.max(0, f - 0.35f), f < 1 ? f : 1 - clamp((t - 7 - i - fly) / 4) * 0.01f, 0.05f * (1 - clamp((t - 7 - i - fly) / 4)), t, i % 2, i); }
    }
    /** Created Chains: links made one by one reach out, wrap the foe and are locked shut. */
    private static void chains(MagicMesh m, float t, float dur, float len) {
        float f = clamp(t / 9), coil = clamp((t - 8) / 10), out = clamp((t - dur + 8) / 8), x = len - 0.05f; if (out >= 1) { unmake(m, x, -0.7f, 0, 0.6f, 1.4f, t - dur + 8, 0.1f, 18, 8, 3); return; }
        for (int k = 0; k < 2; k++) { float sg = k * 2 - 1; int c = m.some(11, 7); for (int i = 0; i < c; i++) { float q = (i + 0.5f) / c; if (q > f) continue; link(m, mix(HX, x - 0.6f, q), mix(HY, -0.25f + 0.55f * k, q) + 0.3f * sin(PI * q), mix(HZ, sg * 0.55f, q), i % 2 == 0 ? 0.3f : 1.45f, 0.15f * (1 - out) * (0.35f + 0.65f * q), (float) i); } }
        for (int k = 0; k < 2; k++) { int c = m.some(13, 9); for (int i = 0; i < c; i++) { float q = (i + 0.5f) / c; if (q > coil) continue; float a = q * 9 + k * PI + t * 0.03f, rr = 0.55f - 0.10f * clamp((t - 20) / 3); link(m, x + cos(a) * rr, -0.75f + 1.3f * q + 0.25f * k, sin(a) * rr, i % 2 == 0 ? a : a + 1.5f, 0.16f * (1 - out), i + k); } }
        make(m, LOCK, x - 0.75f, -0.35f, 0, -1, 0, 0.034f * (1 - out), clamp((t - 17) / 7), 0.28f, 0.6f, 4); clink(m, x - 0.75f, -0.1f, 0, 0.8f, t - 22);
    }
    private static void link(MagicMesh m, float x, float y, float z, float a, float r, float i) { if (r < 0.02f) return; n = 0; for (int k = 0; k <= 8; k++) { float w = TAU * (k % 8) / 8; to(x + cos(w) * r * cos(a), y + sin(w) * r * (((int) i) % 2 == 0 ? 0.7f : 0.25f), z + cos(w) * r * sin(a) + (((int) i) % 2 == 0 ? 0 : sin(w) * r * 0.6f), r * 0.28f); } rope(m, 3, 0, 0, 1, WHITE, true); }
    /** Created Hammer: a giant's hammer is made high over the spot and comes down. */
    private static void hammer(MagicMesh m, float t, float dur, float r) {
        float q = clamp(t / 9), fall = clamp((t - 10) / 3), hit = t - 13, out = clamp((t - dur + 9) / 9), ang = -0.55f * (1 - fall * fall) - 0.25f * smooth(clamp(t / 10)) * (1 - fall);
        float H = 2.9f; float px = -1.9f, hx = px + sin(ang + 1.57f * fall * fall) * 0; if (out < 1) { float tilt = mix(-0.6f, 1.45f, fall * fall), sx = sin(tilt), cy = cos(tilt), by = G + 2.9f * (1 - fall * fall) + 0.55f * fall * fall, bx = -2.4f * fall * fall + 0.2f; if (t < 9) gather(m, bx, by, 0, 0.8f, 3.0f, q, 0.18f, 22, 3); along(m, HAMMERF, bx, by - (hit > 0 && hit < 4 ? 0.1f : 0), 0, sx, cy, 0, 0, 0.060f * ease(q) * (1 - out)); }
        if (fall > 0 && hit < 3) { n = 0; for (int i = 0; i <= 12; i++) { float u = mix(Math.max(0, fall - 0.7f), fall, i / 12f), tilt = mix(-0.6f, 1.45f, u * u), bx = -2.4f * u * u + 0.2f, by = G + 2.9f * (1 - u * u) + 0.55f * u * u; to(bx + sin(tilt) * 3.2f, by + cos(tilt) * 3.2f, 0, 0.35f * i / 12f); } MAT = 0; rope(m, 3, t, 0, 2, WHITE, true); }
        float ix = 0.9f; clink(m, ix, G + 0.3f, 0, 1.8f, hit); shock(m, ix, 0, 0.5f + r * 0.8f * ease(clamp(hit / 9)), 0.8f * (1 - clamp(hit / 12)) * clamp(hit), clamp((hit - 6) / 6), t, 3); scar(m, ix, 0, r * 0.7f, hit, 1 - out, 9, 3); rubble(m, ix, 0, hit, dur - 13, 12, r * 0.6f, 1.0f, 0.15f, 5); slabs(m, ix, 0, 1.3f, hit, dur - 13, 6, 0.55f, 4); ringDust(m, ix, 0, r * 0.5f, hit, 16, 8, 3); unmake(m, -1.2f, G + 0.2f, 0, 1.0f, 1.4f, t - dur + 9, 0.17f, 24, 9, 7);
    }
    /** Created Steed: a horse of mana is made under him and gallops out in one rush. */
    private static void steed(MagicMesh m, float t, float dur, float len) {
        float L = Math.max(5, len), q = clamp(t / 6), go = clamp((t - 7) / 12), out = clamp((t - dur + 4) / 4), x0 = own(m, 0, 0) ? 2.8f : 1.7f, x = x0 + (L - x0) * go; if (t < 7) gather(m, x0, G, 0.2f, 0.6f, 1.4f, q, 0.07f, 18, 3);
        if (out < 1) { float g = sin(t * 1.3f) * 35 * (go < 1 ? 1 : 0); HORSE.bend(1, g * 0.3f, 0, 0); HORSE.bend(2, -g, 0, 0); HORSE.bend(3, -g * 0.7f, 0, 0); HORSE.bend(4, g, 0, 0); HORSE.bend(5, g * 0.7f, 0, 0); HORSE.bend(6, 12 + g * 0.4f, 0, 0); place(m, HORSE, x, G + 0.15f * Math.abs(sin(t * 1.3f)) * (go < 1 ? 1 : 0), 0.2f, 0, 0, -1, 0, ease(clamp((q - 0.3f) / 0.7f)) * (1 - out) + 0.001f, 0, 0.048f, WHITE); PaintFigure.rest(); }
        if (go > 0) { for (int k = 0; k < 3; k++) sweep(m, 1.7f, G + 0.35f + 0.45f * k, 0.2f + (k - 1) * 0.5f, L, G + 0.35f + 0.45f * k, 0.2f + (k - 1) * 0.3f, 0, 0, clamp((t - 10) / 8), go, 0.06f, t, k == 1 ? 1 : 0, k); for (int i = 0; i < 6; i++) { float at = 2.0f + (L - 2) * i / 6, e = t - 6 - i * 1.4f; if (e > 0 && e < 10) { frame(m, at, G + 0.03f, 0.2f + (i % 2 == 0 ? 0.25f : -0.25f), 0.14f, 0.14f, 0.025f * (1 - e / 10), 0); dust(m, at, G + 0.12f, 0.2f, 0.15f + 0.03f * e, i, 0.5f * (1 - e / 10)); } } }
        unmake(m, x, G + 0.1f, 0.2f, 0.6f, 1.4f, t - dur + 4, 0.14f, 20, 8, 5);
    }
    /** Created Cage: a floor of light, bars that drop from the air one by one, a lid, a lock. */
    private static void cage(MagicMesh m, float t, float dur, float r) {
        float out = t - dur + 10, R = Math.max(1.3f, Math.min(2.4f, r * 0.45f)); for (int i = 0; i < 12; i++) { float a = TAU * (i + 0.5f) / 12, land = 4 + i * 0.6f, fall = clamp((t - i * 0.6f) / 4), y = G + 3.5f * (1 - fall * fall); if (t < i * 0.6f || out >= 2) continue; if (own(m, 0, 0) && cos(a) > 0.93f) continue; place(m, BAR, cos(a) * R, y, sin(a) * R, -sin(a), 0, cos(a), 0, 1, 0, 0.038f, WHITE); float e = t - land; if (e >= 0 && e < 8) dust(m, cos(a) * R, G + 0.15f, sin(a) * R, 0.2f + 0.04f * e, i, 0.5f * (1 - e / 8)); }
        if (out < 2) { float lid = ease(clamp((t - 10) / 5)); for (int k = 0; k < 2; k++) { frame(m, 0, G + (k == 0 ? 0.05f : 2.25f + 1.4f * (1 - lid)), 0, R * 0.72f, R * 0.72f, 0.07f * (k == 0 ? clamp(t / 4) : lid), 0); frame(m, 0, G + (k == 0 ? 0.06f : 2.26f + 1.4f * (1 - lid)), 0, R * 0.72f, R * 0.72f, 0.07f * (k == 0 ? clamp(t / 4) : lid), PI / 4); } }
        make(m, LOCK, R * 0.0f, G + 2.3f, 0, m.eye(0), m.eye(2), 0.040f, out < 2 ? clamp((t - 14) / 7) : 0, 0.3f, 0.7f, 2); clink(m, 0, G + 2.6f, 0, 0.9f, t - 20); for (int i = 0; i < 12; i += 1) { float a = TAU * (i + 0.5f) / 12; if (i % 2 == 0) unmake(m, cos(a) * R, G, sin(a) * R, 0.1f, 2.2f, out - 2, 0.12f, 6, 8, i); }
    }
    /** Field Repairs: a little workshop is made round them; hammer and anvil ring, and each ring mends. */
    private static void repairs(MagicMesh m, float t, float dur, float r) {
        float out = clamp((t - dur + 9) / 9), R = Math.max(2.2f, r * 0.5f); boolean own = own(m, 0, 0); for (int i = 0; i < 3; i++) { float a = own ? (i == 0 ? 0.5f : i == 1 ? -0.55f : PI) : TAU * i / 3 + 0.5f, c = cos(a), s = sin(a), q = clamp((t - i * 3) / 10); if (out >= 1) continue; make(m, i == 0 ? ANVIL : i == 1 ? FURNACE : BENCH, c * R, G, s * R, -c, -s, (i == 0 ? 0.042f : 0.045f) * (1 - out), q, 0.5f, i == 0 ? 0.7f : 1.0f, i * 3 + 1); }
        float beat = (t % 9) / 9f, a0 = 0.5f, ax = cos(a0) * R, az = sin(a0) * R; if (t > 9 && out < 0.5f) { float sw = beat < 0.6f ? beat / 0.6f : 1 - (beat - 0.6f) / 0.4f; along(m, MALLET, ax - 0.55f - 0.2f * sw, G + 0.75f + 0.55f * sw, az, 0.9f - 0.8f * sw, 0.4f + 0.6f * sw, 0, 0, 0.028f); if (beat >= 0 && t % 9 < 6) clink(m, ax, G + 0.75f, az, 0.55f, t % 9); }
        for (int i = 0; i < 3; i++) { float e = t - 9 - i * 9; if (e > 0 && e < 14) shock(m, 0, 0, 0.4f + R * ease(clamp(e / 11)), 0.22f * sin(PI * clamp(e / 14)), clamp((e - 7) / 7), t, i + 2); }
        for (int i = 0, z = m.some(16, 9); i < z; i++) { float q = (t * 0.03f + rnd(i, 2)) % 1, a = TAU * rnd(i, 3), d = R * 0.9f * (float) Math.sqrt(rnd(i, 4)); if (t > 6 && out < 0.6f && !own(m, cos(a) * d, sin(a) * d)) { float s = 0.13f * sin(PI * q), x = cos(a) * d, z2 = sin(a) * d, y = G + 0.2f + 2.0f * q; dash(m, x, y - s, z2, 0, 2 * s, 0, 0.35f * s, DEEP, MINT); float ex = m.eye(2) - z2, ez = -(m.eye(0) - x), l = 1 / Math.max(1e-4f, far(ex, 0, ez)); dash(m, x - ex * l * s, y, z2 - ez * l * s, ex * l * 2 * s, 0, ez * l * 2 * s, 0.35f * s, DEEP, MINT); } }
        unmake(m, 0, G, 0, R, 0.8f, t - dur + 9, 0.12f, 24, 9, 6);
    }
    /** Colossus: a giant of mana is made round him, lifts both fists over its head and brings them down. */
    private static void colossus(MagicMesh m, float t, float dur, float r) {
        float q = clamp(t / 16), up = smooth(clamp((t - 16) / 8)), slam = clamp((t - 26) / 4), hit = t - 30, out = t - dur + 8; boolean own = own(m, 0, 0); float x = own ? -1.6f : -1.0f, s = 0.050f;
        if (t < 17) gather(m, x, G, 0, 2.0f, 5.0f, q, 0.3f, 30, 3);
        if (out < 0) { float arm = -170 * up * (1 - slam) - 70 * slam; GIANT.bend(1, 0, 0, 0); for (int j = 2; j < 4; j++) GIANT.bend(j, arm, 0, 0); float lean = 0.28f * slam; place(m, GIANT, x, G, 0, 0, 0, -1, lean, ease(clamp((q - 0.3f) / 0.7f)) + 0.001f, 0, s, WHITE); PaintFigure.rest(); frame(m, x, G + 0.04f, 0, 1.5f, 2.3f, 0.04f * (1 - clamp((t - 20) / 6)), 0); }
        if (own && out < 0 && q > 0.5f) { float fy = G + 1.1f + 2.0f * up * (1 - slam) - 0.6f * slam, fx = 2.7f + 0.3f * slam, fs = 0.6f * ease(clamp((q - 0.5f) * 2)); for (int k = -1; k <= 1; k += 2) { block(m, fx, fy, k * mix(2.3f, 1.2f, slam), 1, 0, 0, 0, 1, 0, fs, fs, fs, STONE, STONE, WHITE); block(m, fx - 0.75f, fy, k * mix(2.5f, 1.5f, slam), 1, 0, 0, 0, 1, 0, fs * 0.9f, fs * 0.6f, fs * 0.6f, STONE, STONE, SILVER); frame(m, fx, fy - 0.45f, k * mix(2.3f, 1.2f, slam), 0.55f, 0.55f, 0.03f, 0); } } clink(m, 2.2f, G + 0.3f, 0, 2.0f, hit); shock(m, 1.0f, 0, 0.8f + r * ease(clamp(hit / 9)), 1.1f * (1 - clamp(hit / 12)) * clamp(hit), clamp((hit - 7) / 6), t, 3); scar(m, 1.8f, 0, r * 0.8f, hit, 1 - clamp(out / 8), 10, 3); rubble(m, 1.8f, 0, hit, dur - 30, 14, r * 0.7f, 1.2f, 0.2f, 5); slabs(m, 2.0f, 0, 1.6f, hit, dur - 30, 8, 0.7f, 6); ringDust(m, 1.0f, 0, r * 0.7f, hit, 14, 9, 4); unmake(m, x, G, 0, 1.6f, 4.6f, out, 0.34f, 40, 8, 4);
    }
    /** Genesis Armoury: 0 a floor plan is ruled over the whole field; 10-90 shelves of light are built in the sky and weapons made on them, row after row; 95 they all turn point down; 100-130 dead still; 130 the armoury rains; 180 everything falls back to cubes. */
    private static void genesis(MagicMesh m, float t, float dur, float r) {
        float after = t - 130, end = clamp((t - dur + 34) / 30), turn = smooth(clamp((t - 92) / 12)); boolean lo = m.detail() < 0.6f; float draw = ease(clamp((t - 4) / 30)), H = G + (own(m, 0, 0) ? 4.4f : 7.2f), tm = t < 100 ? t : t < 130 ? 100 : t - 30;
        frame(m, 0, G + 0.06f, 0, r * 0.55f * draw, r * 0.55f * draw, 0.05f * (1 - end), 0); frame(m, 0, G + 0.08f, 0, r * 0.55f * draw, r * 0.55f * draw, 0.06f * (1 - end), PI / 4); frame(m, 0, G + 0.07f, 0, r * 0.25f * draw, r * 0.25f * draw, 0.05f * (1 - end), tm * 0.02f);
        for (int k = 0; k < 3; k++) { float e = ease(clamp((t - 10 - 16 * k) / 14)); if (e <= 0 || end >= 0.6f) continue; float R = r * (0.22f + 0.19f * k), y = H + 1.1f * (1 - k) ; frame(m, 0, y - 0.15f, 0, R * e, R * e, 0.06f * (1 - end), k * 0.4f + tm * 0.004f); frame(m, 0, y - 0.15f, 0, R * e * 0.93f, R * e * 0.93f, 0.03f * (1 - end), k * 0.4f + PI / 4 - tm * 0.004f); }
        for (int i = 0, c = lo ? 6 : 9; i < c; i++) { int k = i % 3; float a = TAU * i / c + k * 0.6f, R = r * (0.24f + 0.19f * k), born = 18 + i * 62f / c, q = clamp((t - born) / 14); if (q <= 0 || end >= 0.8f) continue; float go = after < 0 ? 0 : clamp((after - (i % 4) * 3) / 6); go *= go; float x = cos(a) * R, z = sin(a) * R, y = mix(H + 1.1f * (1 - k) + 0.9f + 0.15f * sin(tm * 0.1f + i), G + 1.9f, go);
            PaintFigure f = i % 4 == 0 ? BLADEF : i % 4 == 1 ? SPEARF : i % 4 == 2 ? AXE : HAMMERF; float s = (i % 4 == 3 ? 0.05f : 0.07f) * ease(q) * (1 - end); along(m, f, x, y + 0.8f - 1.6f * (1 - turn), z, 0, mix(1, -1, turn), 0.001f, tm * 0.03f + i, s);
            if (q < 1) gather(m, x, y - 0.8f, z, 0.4f, 2.2f, q, 0.2f, 4, i * 7); if (go > 0.02f && go < 1) sweep(m, x, H + 1.1f * (1 - k) + 1.5f, z, x, y + 1, z, 0, 0, 0, 1, 0.14f, t, i % 2, i);
            if (go >= 1) { float e = after - (i % 4) * 3 - 6; if (i % 3 == 0) flash(m, x, G + 0.4f, z, 1.1f, e, WHITE, MINT, 4); if (e < 16 && i % 5 == 0) shock(m, x, z, 0.4f + 0.18f * e, 0.6f * (1 - e / 16), clamp((e - 8) / 8), t, i); } }
        if (after >= 0) { flash(m, 0, H, 0, 4, after, WHITE, MINT, 5); for (int k = 0; k < 2; k++) { float e = after - 8 - 13 * k; if (e < 0) continue; float q = ease(clamp(e / 13)); shock(m, 0, 0, 0.8f + r * q, (1.4f - 0.4f * k) * sin(PI * clamp(q + 0.08f)), clamp((q - 0.72f) * 3.6f), t, k); }
            scar(m, 0, 0, r * 0.7f, after - 6, 1 - end, 10, 4); slabs(m, 0, 0, 3.0f, after - 6, 60, 4, 0.8f, 6); rubble(m, 0, 0, after - 6, 50, 8, r * 0.6f, 1.4f, 0.22f, 5); }
        unmake(m, 0, G + 0.3f, 0, r * 0.5f, 1.8f, after - 46, 0.3f, lo ? 10 : 16, 40, 3); if (end > 0 && end < 1) unmake(m, 0, H - 1, 0, r * 0.4f, 2.0f, t - dur + 34, 0.35f, 14, 30, 9);
    }
}
