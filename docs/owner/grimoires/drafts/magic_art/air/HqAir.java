package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Air Magic: pressed air with a body: glass-pale streamers with a dark edge, dust, blocks torn from the ground, feathers. */
final class HqAir extends MagicArt {
    private static final String[] PAGES = {"attribute_bolt", "attribute_cut", "attribute_field", "attribute_domain", "attribute_guard", "air_step", "pressure_burst", "vacuum_seal", "air_gust_jab", "air_needles", "featherfall_gift", "air_updraft", "compression_lance", "air_pressure_wall", "pressure_rampart"};
    @Override String[] pages() { return PAGES; }
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        clear(); G = -1.55f; switch (spell) { case 0 -> bullet(m, t, dur, len); case 1 -> blade(m, t, dur, len); case 5 -> step(m, t, dur, len); case 8 -> jab(m, t, dur, len); case 9 -> needles(m, t, dur, len); case 12 -> lance(m, t, dur, len); default -> { return false; } } return true;
    }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        clear(); G = 0.03f; switch (spell) { case 2 -> deadAir(m, t, dur, r); case 3 -> storm(m, t, dur); case 4 -> cushion(m, t, dur); case 6 -> swell(m, t, dur); case 7 -> seal(m, t, dur, r); case 10 -> featherfall(m, t, dur, r); case 11 -> updraft(m, t, dur, r); case 13 -> wall(m, t, dur, r); case 14 -> rampart(m, t, dur, r); default -> { return false; } } return true;
    }
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        clear(); G = -0.95f; switch (spell) { case 0 -> pop(m, t, dur); case 1 -> cut(m, t, dur); case 4 -> forge(m, t, dur); case 6 -> quake(m, t, dur); case 9 -> prick(m, t, dur); default -> { return false; } } return true;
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
    private static final PaintFigure CLOD = figure("air_clod"), FEATHER = figure("air_feather"), ARROW = figure("air_arrow");
    private static PaintFigure figure(String name) { return new PaintFigure(name, KIT); }
    private static void clear() { n = 0; g = 0; TEAR = 0; HAIR = 0.72f; MAT = 0; PaintFigure.rest(); }
    private static final int W0 = 0xFFFFFFFF, DIRT = 0xFF8A7050, GRASS = 0xFF6CA83E, ROCK = 0xFF8A8A92, FOAM = 0xFFEEF8FF, SUN = 0xFFF6FCFF, PALE = 0xFFB8D4EA;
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
    /** A vertical ring of squeezed air on the way, its hole looking along x. */
    private static void halo(MagicMesh m, float x, float y, float z, float R, float w, int mat, float t) { if (w > 0.008f && R > 0.05f) { MAT = mat; hoop(m, x, y, z, 1, 0, 0, R, 0, 14, t * 0.2f, w); MAT = 0; } }
    /** Dust thrown low from a place: pale cubes of earth and grass. */
    private static void dust(MagicMesh m, float x, float y, float z, float e, float life, int many, float R, float s, int seed) { float f = e / life; if (f <= 0 || f >= 1) return; for (int i = 0, c = m.some(many, many / 2); i < c; i++) { float a = i * 2.4f + seed, q = R * ease(f) * (0.4f + 0.6f * rnd(i, seed)); box(m, x + cos(a) * q, y + sin(PI * f) * 0.7f * rnd(i, seed + 1), z + sin(a) * q, a + f * 3, s * (1 - f), s * (1 - f), s * (1 - f), i % 3 == 0 ? GRASS : DIRT); } }
    /** A block torn out of the ground, turning. */
    private static void clod(MagicMesh m, int i, float x, float y, float z, float s, float turn) { float keep = near(m, x, z); if (keep <= 0.03f) return; prop(m, CLOD, x, y, z, s, turn + i, turn * 0.7f, keep); }
    /** A star of pressed air: spikes out of one point. */
    private static void burstStar(MagicMesh m, float x, float y, float z, float e, float R, int many, float w, float t) { if (e <= 0 || e > 14) return; float o = ease(clamp(e / 4)), gone = clamp((e - 5) / 9);
        for (int i = 0, c = m.some(many, many / 2 + 2); i < c; i++) { float a = TAU * i / c + rnd(i, 3), v = rnd(i, 5) * 1.6f - 0.6f, dx = cos(a), dz = sin(a); float q = R * o * (0.6f + 0.4f * rnd(i, 7)), in = q * gone; line(m, x + dx * in, y + v * in * 0.7f, z + dz * in, x + dx * q, y + v * q * 0.7f, z + dz * q, 0, 1, w * (1 - gone * 0.7f), i % 3 == 0 ? 2 : 1, t, i); } }

    // ------------------------------------------------------------------ the casts
    /** Air Bullet: a fat slug of pressed air with a white nose; the air it shoved aside stays behind as widening rings. */
    private static void bullet(MagicMesh m, float t, float dur, float len) { float L = Math.max(6, len), out = fade(t, dur, 4), x = Math.min(L, 2.4f + 2.0f * t), y = -0.45f;
        for (int k = 0; k < 4; k++) { float a = TAU * k / 4 + t * 0.9f; n = 0; for (int i = 0; i <= 8; i++) { float q = i / 8f; float at = Math.max(1.6f, x - 3.2f * (1 - q)), rad = 0.42f * sin(PI * (0.3f + 0.7f * q)) * (i == 8 ? 0.1f : 1); to(at, y + rad * sin(a + q * 2), rad * cos(a + q * 2), 0.17f * sin(PI * (0.08f + 0.84f * q)) * out); } MAT = k % 2; rope(m, 3, t, 0.02f, k, W0, true); MAT = 0; }
        flash(m, x, y, 0, 0.35f, t % 3, SUN, PALE, 1);
        for (int i = 0; i < 4; i++) { float at = 2.2f + i * 3, e = x - at; if (e > 0 && e < 9 && at < L) halo(m, at, y, 0, 0.3f + e * 0.17f, 0.11f * (1 - e / 9) * out, i % 2, t); }
        dust(m, 2.5f, G + 0.1f, 0, t, 14, 8, 1.6f, 0.13f, 2); }
    private static void pop(MagicMesh m, float t, float dur) { float out = fade(t, dur, 8);
        flash(m, 0, 0.1f, 0, 1.3f, t, SUN, PALE, 3); burstStar(m, 0, 0.1f, 0, t, 2.8f, 12, 0.17f, t); facing(m, 2.2f * ease(clamp(t / 8)), 0.2f * (1 - clamp(t / 13)), 1); ring(m, 0, G + 0.1f, 0, 3.0f * ease(clamp(t / 10)), 0.35f * (1 - clamp(t / 16)), 0); dust(m, 0, G + 0.1f, 0, t, 18, 14, 2.6f, 0.2f, 4); }
    /** Air Blade: one wide crescent of pressed air, tipped to one side, ploughing up the ground under it. */
    private static void blade(MagicMesh m, float t, float dur, float len) { float L = Math.max(6, len), out = fade(t, dur, 4), x = Math.min(L, 2.6f + 1.7f * t);
        moon(m, x, -0.55f, 0, 2.0f * ease(clamp(t / 3) * 0.7f + 0.3f), 0.45f, 0.34f * out, 1, t); moon(m, x - 0.45f, -0.55f, 0, 1.8f, 0.45f, 0.2f * out, 0, t); moon(m, x - 1.2f, -0.55f, 0, 1.4f, 0.45f, 0.1f * out, 2, t);
        for (int i = 0; i < 6; i++) { float at = 2.5f + i * 2.4f, e = t - i * 1.4f; if (at < x && e > 0 && e < 14) { dust(m, at, G + 0.1f, 0, e, 14, 5, 0.9f, 0.14f, i); if (i % 2 == 0) clod(m, i, at, G + 1.4f * sin(PI * e / 14), (i % 4 - 1) * 0.6f, 0.05f * (1 - e / 14), e * 0.4f); } } }
    private static void cut(MagicMesh m, float t, float dur) { float out = fade(t, dur, 8), o = ease(clamp(t / 4));
        for (int k = -1; k <= 1; k += 2) moon(m, k * 0.8f * o, 0.1f, 0, 1.9f, 1.57f - k * (0.75f + 0.3f * o), 0.32f * (1 - clamp((t - 6) / 10)), k < 0 ? 1 : 0, t);
        flash(m, 0, 0.1f, 0, 1.2f, t, SUN, PALE, 3); ring(m, 0, G + 0.1f, 0, 2.6f * ease(clamp(t / 10)), 0.25f * (1 - clamp(t / 15)), 2); dust(m, 0, G + 0.1f, 0, t, 18, 12, 2.0f, 0.17f, 6); }
    /** Air Step: a disc of air stamped behind as a springboard, then pads that pop up under each stride. */
    private static void step(MagicMesh m, float t, float dur, float len) { float L = Math.max(5, len), out = fade(t, dur, 6);
        halo(m, 1.8f, G + 0.5f, 0, 0.3f + 0.45f * ease(clamp(t / 6)), 0.16f * (1 - clamp(t / 12)), 1, t); dust(m, 1.6f, G + 0.1f, 0, t, 14, 10, 1.7f, 0.16f, 1);
        for (int i = 0; i < 4; i++) { float at = 2.4f + (L - 2.4f) * i / 3, e = t - i * 2; if (e <= 0) continue; float in = ease(clamp(e / 3)), y = G + 0.35f + 0.12f * (i % 2), z = (i % 2 - 0.5f) * 0.7f, k = out * (1 - clamp((e - 14) / 8));
            MAT = 1; six(m, at, y, z, 0, 1, 0, 0.75f * in, 0.14f * k); MAT = 0; MAT = 2; six(m, at, y, z, 0, 1, 0, 0.45f * in, 0.07f * k); MAT = 0; if (e < 10) ring(m, at, y - 0.1f, z, 0.8f + 0.7f * clamp(e / 10), 0.1f * (1 - clamp(e / 10)), 0); }
        for (int k = -1; k <= 1; k += 2) line(m, 1.6f, G + 0.5f, k * 0.5f, L, G + 0.8f, k * 0.35f, 0, ease(clamp(t / 6)), 0.07f * out, 0, t, k + 2); }
    /** Gust Jab: a blunt fist of air punched out, rings widening behind its face like a cone. */
    private static void jab(MagicMesh m, float t, float dur, float len) { float L = Math.max(3.5f, Math.min(6, len)), out = fade(t, dur, 5), x = mix(1.5f, L, ease(clamp(t / 4))), y = -0.45f;
        for (int k = 0; k < 6; k++) { float a = TAU * k / 6; line(m, x - 1.4f, y + 0.25f * sin(a), 0.25f * cos(a), x + 0.35f, y + 0.55f * sin(a), 0.55f * cos(a), 0.3f, 1, 0.19f * out * (1 - clamp((t - 6) / 7)), k % 2, t, k); }
        flash(m, x + 0.3f, y, 0, 0.9f, t - 3, SUN, PALE, 2);
        for (int i = 0; i < 3; i++) { float e = t - i * 2; if (e > 0 && e < 11) halo(m, x - i * 0.7f, y, 0, 0.5f + e * 0.13f, 0.13f * (1 - e / 11), i == 1 ? 1 : 0, t); }
        dust(m, x, G + 0.1f, 0, t - 3, 12, 10, 1.3f, 0.14f, 3); }
    /** Air Needles: four long needles fan out, each with two drill rings, over one snap of air at the hand. */
    private static void needles(MagicMesh m, float t, float dur, float len) { float L = Math.max(6, len), out = fade(t, dur, 4);
        flash(m, 1.5f, -0.4f, 0.2f, 0.5f, t, SUN, PALE, 2); halo(m, 1.7f, -0.45f, 0, 0.3f + t * 0.14f, 0.1f * (1 - clamp(t / 7)), 1, t);
        for (int i = 0; i < 4; i++) { float x = Math.min(L, 2.2f + 2.2f * Math.max(0, t - i)); if (t < i) continue; float z = (i - 1.5f) * 0.11f * (x - 1.5f), y = -0.5f + (i % 2) * 0.25f, x0 = Math.max(1.4f, x - 2.6f), z0 = (i - 1.5f) * 0.11f * (x0 - 1.5f);
            line(m, x0, y, z0, x, y, z, 0, 1, 0.13f * out, i % 2 == 0 ? 1 : 0, t, i); for (int k = 0; k < 2; k++) if (x - 0.6f - k * 0.7f > 3.2f) halo(m, x - 0.6f - k * 0.7f, y, z - (k + 0.6f) * 0.07f, 0.24f + k * 0.1f, 0.055f * out, 2, t + k * 3); } }
    private static void prick(MagicMesh m, float t, float dur) { float out = fade(t, dur, 8);
        for (int i = 0; i < 7; i++) { float a = i * 2.4f, v = rnd(i, 2) * 1.6f - 0.5f, o = ease(clamp(t / 2)), R = 1.5f * o; line(m, cos(a) * R, 0.1f + v * R * 0.7f, sin(a) * R, cos(a) * 0.2f, 0.1f + v * 0.14f, sin(a) * 0.2f, 0, 1, 0.14f * out, i % 3 == 0 ? 2 : 1, t, i); }
        flash(m, 0, 0.1f, 0, 0.8f, t, SUN, PALE, 2); facing(m, 1.4f * ease(clamp(t / 7)), 0.12f * (1 - clamp(t / 11)), 0); dust(m, 0, G + 0.1f, 0, t, 14, 7, 1.2f, 0.12f, 8); }
    /** Compression Lance: the air is squeezed to a point, then a needle of it runs the whole line, strung with discs. */
    private static void lance(MagicMesh m, float t, float dur, float len) { float L = Math.max(6, len), out = fade(t, dur, 6), y = -0.45f;
        if (t < 4) { float q = 1 - t / 4; for (int i = 0; i < 6; i++) { float a = TAU * i / 6 + t; line(m, 2.2f, y + sin(a) * (0.2f + q), cos(a) * (0.2f + q), 2.2f, y, 0, 0.5f, 1, 0.09f, i % 2, t, i); } return; }
        float e = t - 4, x = Math.min(L, 2.2f + 6 * e), thin = 1 - clamp((e - 5) / 9);
        line(m, 2.0f, y, 0, x, y, 0, 0, 1, 0.26f * thin, 1, t, 1); for (int k = -1; k <= 1; k += 2) { n = 0; for (int i = 0; i <= 18; i++) { float q = i / 18f, at = mix(2.0f, x, q), a = at * 1.6f - t * 0.9f; float rad = 0.45f * sin(PI * (0.05f + 0.9f * q)); to(at, y + rad * sin(a) * k, rad * cos(a) * k, 0.09f * thin); } MAT = k < 0 ? 0 : 2; rope(m, 3, t, 0.02f, k + 2, W0, true); MAT = 0; }
        for (int i = 0; i < 5; i++) { float at = 3.0f + i * (L - 3) / 5; if (at < x) halo(m, at, y, 0, 0.5f + e * 0.09f, 0.12f * thin, i % 2, t); }
        flash(m, x, y, 0, 1.0f, e - 1, SUN, PALE, 3); burstStar(m, x, y, 0, e - 1, 1.6f, 8, 0.11f, t); }

    // ------------------------------------------------------------------ round him and on the field
    /** Dead Air: a still dome; arrows stop dead in it and drop, pebbles hang without moving. */
    private static void deadAir(MagicMesh m, float t, float dur, float r) { float out = fade(t, dur, 10), in = ease(clamp(t / 8)), R = Math.max(3, r) * in; boolean own = own(m, 0, 0);
        for (int k = 0; k < 5; k++) { float a = PI * k / 5 + 0.3f; sweep(m, 0, 0.05f, 0, cos(a), 0, sin(a), 0, 0.8f, 0, R, 0, PI, (own ? 0.04f : 0.13f) * out, k % 2, 0); }
        ring(m, 0, 0.1f, 0, R, 0.24f * out, 0); ring(m, 0, 0.12f, 0, R * 0.6f, 0.11f * out, 2);
        for (int i = 0; i < 4; i++) { float a = i * PI / 2 + 0.7f, stop = ease(clamp((t - i * 4) / 5)), q = mix(R * 1.6f, R * 0.62f, stop), fall = clamp((t - i * 4 - 14) / 8); if (t > i * 4) prop(m, ARROW, cos(a) * q, 1.7f * (1 - fall * fall) + 0.1f, sin(a) * q, 0.09f, (float) Math.atan2(-cos(a), -sin(a)), fall * 0.9f, out * near(m, cos(a) * q, sin(a) * q)); }
        for (int i = 0, c = m.some(18, 10); i < c; i++) { float a = i * 2.4f, q = R * (0.3f + 0.6f * rnd(i, 1)), y = 0.3f + 2.2f * rnd(i, 2) * in; if (near(m, cos(a) * q, sin(a) * q) > 0.5f) box(m, cos(a) * q, y, sin(a) * q, a, 0.08f * out, 0.08f * out, 0.08f * out, i % 3 == 0 ? ROCK : i % 3 == 1 ? DIRT : FOAM); } }
    /** Air Blade Storm: five crescents whirl out to their orbit and leave the wind of it behind. */
    private static void storm(MagicMesh m, float t, float dur) { float out = fade(t, dur, 12), R = 1.8f * ease(clamp(t / 8)); boolean own = own(m, 0, 0); float Y = own ? 0.75f : 1.3f, Q = own ? R * 1.7f : R;
        for (int i = 0; i < 5; i++) { float a = t * 0.14f + TAU * i / 5; sweep(m, 0, Y + 0.12f * sin(t * 0.2f + i * 2), 0, 1, 0, 0, 0, 0, 1, Q, a - 0.75f, a, 0.27f * out, 1, t); sweep(m, 0, Y + 0.12f * sin(t * 0.2f + i * 2), 0, 1, 0, 0, 0, 0, 1, Q * 0.86f, a - 1.0f, a - 0.2f, 0.11f * out, 0, t); sweep(m, 0, Y - 0.45f, 0, 1, 0, 0, 0, 0, 1, Q * 1.12f, a - 1.7f, a - 0.9f, 0.07f * out, 2, t); }
        ring(m, 0, 0.1f, 0, Q * 1.15f, 0.12f * out, 0); dust(m, 0, 0.1f, 0, t % 14, 14, 9, Q * 1.4f, 0.11f, 5); }
    /** Air Cushion Armour, while it lasts: a cushion of air to stand on and three small panes circling the hips. */
    private static void cushion(MagicMesh m, float t, float dur) { float out = fade(t, dur, 12), in = ease(clamp(t / 8)); boolean own = own(m, 0, 0);
        ring(m, 0, 0.12f, 0, 0.75f * in, 0.2f * out, 1); ring(m, 0, 0.1f, 0, (1.0f + 0.12f * sin(t * 0.25f)) * in, 0.09f * out, 0);
        for (int i = 0; i < 3; i++) { float a = t * 0.11f + TAU * i / 3, q = own ? 1.9f : 0.95f, x = cos(a) * q, z = sin(a) * q; MAT = 1; six(m, x, 0.85f + 0.1f * sin(t * 0.2f + i), z, cos(a), 0, sin(a), 0.3f * in, 0.085f * out * near(m, x, z)); MAT = 0; sweep(m, 0, 0.85f, 0, 1, 0, 0, 0, 0, 1, q, a - 0.9f, a - 0.25f, 0.06f * out, 0, t); } }
    private static void forge(MagicMesh m, float t, float dur) { float out = fade(t, dur, 8);
        for (int i = 0; i < 9; i++) { float e = t - i * 0.7f; if (e <= 0) continue; float o = ease(clamp(e / 5)), a = i * 2.4f, q = mix(2.6f, 0.62f, o), y = -0.55f + (i % 3) * 0.5f; float x = cos(a) * q, z = sin(a) * q; MAT = i % 2; six(m, x, y, z, cos(a), 0, sin(a), 0.33f, 0.09f * out * near(m, x, z)); MAT = 0; if (e < 5) line(m, cos(a) * (q + 1), y, sin(a) * (q + 1), x, y, z, 0, 1, 0.05f, 0, t, i); }
        ring(m, 0, -0.5f, 0, 0.5f + 2.0f * ease(clamp((t - 8) / 8)), t > 8 ? 0.17f * (1 - clamp((t - 8) / 10)) : 0, 1); facing(m, 1.6f * ease(clamp((t - 8) / 8)), t > 8 ? 0.11f * (1 - clamp((t - 8) / 10)) : 0, 2); }
    /** Pressure Burst, the second before: the orb swells and trembles, pulling streaks and dust into it. */
    private static void swell(MagicMesh m, float t, float dur) { float e = clamp(t / dur), in = ease(clamp(t / 5)), x = own(m, 0, 0) ? 3.4f : 0, y = 1.5f, R = (0.35f + 0.5f * e) * in * (1 + 0.06f * sin(t * 2.2f));
        for (int k = 0; k < 4; k++) { float a = t * (0.3f + 0.3f * e) + k * PI / 4; sweep(m, x, y, 0, cos(a), 0, sin(a), 0, 1, 0, R, a, a + 5.0f, 0.12f * in, k % 3, t); }
        flash(m, x, y, 0, R * 0.7f, t % 4, SUN, PALE, 1);
        for (int i = 0, c = m.some(14, 8); i < c; i++) { float f = (t * 0.07f + rnd(i, 1)) % 1, a = i * 2.4f, q = R + 2.6f * (1 - f), v = rnd(i, 2) - 0.5f; line(m, x + cos(a) * q, y + v * q, sin(a) * q, x + cos(a) * (q * 0.6f + R * 0.4f), y + v * q * 0.6f, sin(a) * (q * 0.6f + R * 0.4f), 0.2f, 1, 0.06f * f, i % 2, t, i); box(m, x + cos(a + 1) * q, 0.1f + y * f * f, sin(a + 1) * q, a, 0.08f * in, 0.08f * in, 0.08f * in, i % 2 == 0 ? DIRT : ROCK); }
        ring(m, x, 0.1f, 0, 6 * in, 0.11f, 2); ring(m, x, 0.12f, 0, 6 * (1 - (t * 0.08f) % 1), 0.07f * in, 0); }
    private static void quake(MagicMesh m, float t, float dur) { float out = fade(t, dur, 10), o = ease(clamp(t / 7));
        flash(m, 0, 0.4f, 0, 2.6f, t, SUN, PALE, 4); burstStar(m, 0, 0.3f, 0, t, 5.0f, 16, 0.26f, t); facing(m, 4.2f * o, 0.4f * (1 - clamp(t / 16)), 1); facing(m, 2.8f * ease(clamp((t - 2) / 8)), 0.25f * (1 - clamp(t / 18)), 0);
        ring(m, 0, G + 0.1f, 0, 6 * ease(clamp(t / 10)), 0.55f * (1 - clamp(t / 18)), 1); ring(m, 0, G + 0.14f, 0, 4 * ease(clamp((t - 3) / 10)), 0.35f * (1 - clamp(t / 18)), 2);
        for (int i = 0; i < 9; i++) { float a = i * 2.4f, q = 4.2f * o * (0.5f + 0.5f * rnd(i, 1)), y = G + 3.2f * sin(PI * clamp(t / 20)) * (0.4f + 0.6f * rnd(i, 2)); clod(m, i, cos(a) * q, y, sin(a) * q, 0.07f * out, t * 0.3f); } dust(m, 0, G + 0.1f, 0, t, 20, 18, 5, 0.3f, 9); }
    /** Vacuum Seal: three belts of air squeeze the one caught, a hollow bubble closes over the head and the air is sucked up out of it. */
    private static void seal(MagicMesh m, float t, float dur, float r) { float out = fade(t, dur, 10), in = ease(clamp(t / 10)), x = own(m, 0, 0) ? 3.6f : 0, sq = 1 + 0.08f * sin(t * 0.6f);
        for (int k = 0; k < 3; k++) { float R = mix(2.2f, 0.62f - k * 0.04f, in) * sq, y = 0.35f + k * 0.45f, a = t * (0.2f + k * 0.05f) * (k % 2 == 0 ? 1 : -1); sweep(m, x, y, 0, 1, 0, 0, 0, 0.12f, 1, R, a, a + 5.4f, 0.14f * out, k % 3, t); }
        for (int k = 0; k < 3; k++) { float a = PI * k / 3 + t * 0.05f; sweep(m, x, 1.75f, 0, cos(a), 0, sin(a), 0, 1, 0, 0.55f * in * sq, -0.9f, PI + 0.9f, 0.08f * out, k % 2, t); }
        for (int i = 0; i < 4; i++) { float f = (t * 0.06f + i / 4f) % 1; ring(m, x, 2.3f + 1.6f * f, 0, 0.45f * (1 - f) + 0.1f, 0.09f * in * out * (1 - f), i % 2); }
        for (int i = 0; i < 6; i++) { float a = i * 2.4f + t * 0.1f, f = (t * 0.05f + rnd(i, 1)) % 1; line(m, x + cos(a) * 0.4f, 2.1f, sin(a) * 0.4f, x + cos(a) * 0.1f, 2.1f + 2.0f * f, sin(a) * 0.1f, 0, 1, 0.05f * in * out * (1 - f), 1, t, i); }
        ring(m, x, 0.1f, 0, 1.3f * in, 0.14f * out, 0); }
    /** Featherfall Gift: the air turns thick as down underfoot and spreads round him; white feathers rock down. */
    private static void featherfall(MagicMesh m, float t, float dur, float r) { float out = fade(t, dur, 14), R = Math.max(5, r);
        for (int k = 0; k < 3; k++) { float e = clamp((t - k * 7) / 18); if (e > 0 && e < 1) ring(m, 0, 0.1f + k * 0.01f, 0, R * ease(e), 0.3f * (1 - e * e), k % 2); }
        ring(m, 0, 0.1f, 0, 1.3f * ease(clamp(t / 8)), 0.22f * out, 1); ring(m, 0, 0.14f, 0, 2.0f * ease(clamp(t / 12)), 0.09f * out, 2);
        for (int i = 0, c = m.some(22, 12); i < c; i++) { float a = i * 2.4f, q = 3.0f + (R - 3.5f) * rnd(i, 1), f = (t * 0.012f + rnd(i, 2)) % 1, x = cos(a) * q + 0.35f * sin(t * 0.12f + i), z = sin(a) * q; prop(m, FEATHER, x, 0.2f + 4 * (1 - f), z, 0.052f, a + t * 0.04f, 0.6f * sin(t * 0.12f + i), out * clamp(f * 8) * clamp((1 - f) * 5) * near(m, x, z) * ease(clamp(t / 8))); }
        for (int i = 0; i < 10; i++) { float a = TAU * i / 10; box(m, cos(a) * 1.15f, 0.12f, sin(a) * 1.15f, a, 0.14f * out, 0.07f * out, 0.14f * out, FOAM); } }
    /** Updraft: the ground bursts and a pillar of air roars up round him, blocks of earth riding it. */
    private static void updraft(MagicMesh m, float t, float dur, float r) { float out = fade(t, dur, 8), in = ease(clamp(t / 6)); boolean own = own(m, 0, 0); float R = own ? 4.2f : 1.6f, H = (own ? 5 : 6) * in;
        for (int s = 0; s < 4; s++) { n = 0; for (int i = 0; i <= 16; i++) { float f = i / 16f, a = TAU * s / 4 + f * 4.2f - t * 0.45f, q = R * (0.75f + 0.45f * f * f); if (own && cos(a) > 0.6f) q *= 1.35f; to(cos(a) * q, 0.1f + f * H, sin(a) * q, (own ? 0.11f : 0.2f) * sin(PI * (0.08f + 0.84f * f)) * out); } MAT = s % 2; rope(m, 3, t, 0.03f, s, W0, true); MAT = 0; }
        for (int i = 0; i < 3 && !own; i++) { float f = (t * 0.07f + i / 3f) % 1; ring(m, 0, 0.1f + H * f, 0, R * (0.8f + 0.6f * f), 0.14f * out * (1 - f) * (own && f < 0.4f ? 0.5f : 1), 2); }
        ring(m, 0, 0.1f, 0, 3.2f * ease(clamp(t / 10)), 0.3f * (1 - clamp(t / 20)), 1);
        for (int i = 0; i < 7; i++) { float f = (t * 0.035f + rnd(i, 1)) % 1, a = i * 2.4f + t * 0.2f, q = R * (1.0f + 0.3f * rnd(i, 2)); if (own && f < 0.45f) continue; clod(m, i, cos(a) * q, 0.3f + H * f, sin(a) * q, 0.05f * out * in, t * 0.2f + i); } dust(m, 0, 0.1f, 0, t, 18, 14, 3.2f, 0.2f, 12); }
    /** Pressure Wall (+x is where you look): a bowed pane of dense air; arrows smack into it and spin away. */
    private static void wall(MagicMesh m, float t, float dur, float r) { float out = fade(t, dur, 8), in = ease(clamp(t / 4)), D = 3.0f, W = Math.max(2.2f, Math.min(3, r)) * in, H = 2.6f * in;
        for (int k = 0; k < 2; k++) { float y = k == 0 ? 0.12f : H; n = 0; for (int i = 0; i <= 12; i++) { float q = i / 12f * 2 - 1; to(D + 0.6f * (1 - q * q), y + 0.04f * sin(q * 6 + t), q * W, 0.17f * out * (1 - 0.6f * q * q * q * q)); } MAT = 1; rope(m, 3, t, 0.02f, k, W0, true); MAT = 0; }
        for (int i = 0; i < 7; i++) { float q = i / 3f - 1, x = D + 0.6f * (1 - q * q); if (i == 0 || i == 6) line(m, x, 0.12f, q * W, x, H, q * W, 0, 1, 0.15f * out, 1, t, i); else line(m, x, 0.12f, q * W, x, H, q * W + 0.25f * sin(t * 0.3f + i), 0.06f, 1, 0.045f * out, i % 2 == 0 ? 0 : 2, t, i); }
        for (int i = 0; i < 3; i++) { float e = t - 7 - i * 6; if (e < -4) continue; float z = (i - 1) * 1.1f, y = 1.0f + (i % 2) * 0.7f, hit = D + 0.9f; if (e < 0) prop(m, ARROW, hit - e * 1.1f, y, z, 0.1f, -PI / 2, 0, out); else if (e < 12) { prop(m, ARROW, hit + e * 0.14f, y - e * e * 0.012f, z + e * 0.1f * (i - 1), 0.1f, -PI / 2 + e * 0.6f, e * 0.4f, 1 - e / 12); halo(m, hit - 0.1f, y, z, 0.2f + e * 0.09f, 0.09f * (1 - e / 12), 1, t); flash(m, hit, y, z, 0.6f, e, SUN, PALE, 2); } }
        dust(m, D, 0.1f, 0, t, 16, 12, W, 0.14f, 14); }
    /** Pressure Rampart: a turning ring of hard air, merlon and gap, that beats outward twice a second. */
    private static void rampart(MagicMesh m, float t, float dur, float r) { float out = fade(t, dur, 10), in = ease(clamp(t / 8)), R = Math.max(3.4f, r) * in, beat = (t % 10) / 10;
        ring(m, 0, 0.15f, 0, R, 0.26f * out, 1); ring(m, 0, 0.55f, 0, R * 0.99f, 0.11f * out, 0); ring(m, 0, 0.1f, 0, R * (1 + 0.3f * beat), 0.16f * out * (1 - beat), 2);
        for (int i = 0; i < 12; i++) { float a = TAU * i / 12 + t * 0.035f, x = cos(a) * R, z = sin(a) * R, w = 0.2f, h = (1.25f + 0.2f * (1 - beat)) * in, k = out * near(m, x, z); if (k < 0.03f) continue; float x1 = cos(a + w) * R, z1 = sin(a + w) * R; line(m, x, 0.15f, z, x, h, z, 0, 1, 0.11f * k, 1, t, i); line(m, x1, 0.15f, z1, x1, h, z1, 0, 1, 0.11f * k, 1, t, i + 20); line(m, x, h, z, x1, h, z1, 0, 1, 0.13f * k, 0, t, i + 40); }
        dust(m, 0, 0.1f, 0, t % 20, 20, 10, R * 1.15f, 0.12f, 15); }
    private static void six(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float R, float w) { if (w < 0.008f || R < 0.06f) return; axes(nx, ny, nz); n = 0; for (int i = 0; i <= 6; i++) { float a = 0.5f + TAU * i / 6, u = cos(a) * R, v = sin(a) * R; to(x + AAX * u + BBX * v, y + AAY * u + BBY * v, z + AAZ * u + BBZ * v, w); } rope(m, 2, 0, 0, 1, 0xFFFFFFFF, true); }
}
