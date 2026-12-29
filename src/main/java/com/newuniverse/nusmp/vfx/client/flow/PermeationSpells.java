package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Permeation Magic: out of step with the world. Thin cyan and violet, seen through; whatever is passed through ripples like water and the things are echoes, late copies and cubes coming apart. */
final class PermeationSpells extends MagicArt {
    private static final String[] PAGES = {"attribute_bolt", "attribute_cut", "attribute_field", "attribute_domain", "attribute_guard", "phase_step", "phase_through", "permeating_strike", "ghost_zone", "magic_slip", "seeping_touch", "vanish_from_sight", "unseen_creation", "seepage_trap", "permeation_hollow_beam", "ultimate_permeation"};
    private static final int BOLT = 0, CUT = 1, FIELD = 2, DOMAIN = 3, GUARD = 4, STEP = 5, THROUGH = 6, STRIKE = 7, GHOST = 8, SLIP = 9, TOUCH = 10, VANISH = 11, UNSEEN = 12, TRAP = 13, BEAM = 14, ULTIMATE = 15;
    @Override String[] pages() { return PAGES; }
    private static final float HX = 0.70f, HY = -0.34f, HZ = 0.36f;
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        clear(); G = -1.55f; switch (spell) { case BOLT -> bolt(m, t, dur, len); case CUT -> cut(m, t, dur, len); case STRIKE -> strike(m, t, dur, len); case TOUCH -> touch(m, t, dur, len); case UNSEEN -> soldier(m, t, dur, len); case TRAP -> trap(m, t, dur, len); case BEAM -> beam(m, t, dur, len); default -> { return false; } } return true;
    }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        clear(); G = 0.03f; switch (spell) { case FIELD -> field(m, t, dur, r); case DOMAIN -> domain(m, t, dur, r); case GUARD -> guard(m, t, dur, r); case STEP -> step(m, t, dur, r); case GHOST -> ghostZone(m, t, dur, r); case VANISH -> vanish(m, t, dur, r); case ULTIMATE -> allPhase(m, t, dur, r); default -> { return false; } } return true;
    }
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        clear(); G = -0.95f; switch (spell) { case BOLT -> struck(m, t, dur, p); case STEP -> flicker(m, t, dur, p); case THROUGH -> doors(m, t, dur, p); case STRIKE -> pierced(m, t, dur, p); case SLIP -> slip(m, t, dur, p); case UNSEEN -> slashes(m, t, dur, p); default -> { return false; } } return true;
    }
    @Override float blow(int spell, float dur) { return spell == ULTIMATE && dur > 180 ? 130 : -1; }

    // ------------------------------------------------------------------ the kit of this magic
    static final int WHITE = 0xFFFFFFFF, INK = 0xFF0B0A10, DUST = 0xFF8E7F70, MUD = 0xFF5A4238;
    static final float TAU = 6.2832f, PI = 3.1416f;
    static final int KIT = picture("magic_kit_permeation");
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
    private static final PaintFigure HANDF = figure("permeation_hand"), KNIGHT = figure("permeation_knight"), ECHO = figure("permeation_echo");
    private static PaintFigure figure(String name) { return new PaintFigure(name, KIT); }
    private static void clear() { n = 0; g = 0; TEAR = 0; HAIR = 0.72f; MAT = 0; PaintFigure.rest(); }
    private static final int CYAN = 0xFF3FD6F2, PALE = 0xFFC6F8FF, DEEP = 0xFF12789F, VIO = 0xFF7C5CF0, LILAC = 0xFFC9B8FF;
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
    // ------------------------------------------------------------------ what passing through looks like
    private static void cube(MagicMesh m, float x, float y, float z, float s, float a, int tone) { if (s < 0.015f) return; block(m, x, y, z, cos(a), 0, sin(a), -sin(a) * 0.5f, 0.87f, cos(a) * 0.5f, s, s, s, OWN, OWN, tone); }
    private static void burstCubes(MagicMesh m, float x, float y, float z, float e, float life, int many, float speed, float size, int salt) { if (e < 0 || e >= life) return; for (int i = 0, k = m.some(many, many / 2); i < k; i++) { float a = TAU * rnd(i, salt), up = rnd(i, salt + 1) * 1.6f - 0.6f, v = speed * (0.4f + rnd(i, salt + 2)); cube(m, x + cos(a) * v * e, Math.max(G + 0.04f, y + up * v * e), z + sin(a) * v * e, size * (1 - e / life), e * 0.25f + i, i % 3 == 0 ? LILAC : WHITE); } }
    /** The mark of this magic: three rings opening on the surface that was passed through, (dx, dy, dz) its normal. */
    private static void ripple(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float e, float life, float R, int salt) { if (e < 0 || e >= life) return; for (int k = 0; k < 3; k++) { float q = (e - k * life * 0.14f) / (life * 0.72f); if (q <= 0 || q >= 1) continue; MAT = k == 1 ? 2 : 0; hoop(m, x, y, z, dx, dy, dz, R * (0.25f + 0.75f * ease(q)) * (1 - 0.18f * k), 0.035f, 5, e * 0.3f + k * 2 + salt, 0.085f * (1 - q) * (1 - 0.2f * k)); } MAT = 0; }
    /** A sheet of glass standing across (ux, uz), framed. */
    private static void pane(MagicMesh m, float x, float y, float z, float ux, float uz, float w, float h, float a, int tone) { if (w < 0.03f || h < 0.03f || a < 0.03f) return; block(m, x, y, z, ux, 0, uz, 0, 1, 0, w, h, 0.012f, OWN, OWN, alpha(tone, a * 0.6f)); for (int k = -1; k <= 1; k += 2) { block(m, x + ux * k * w * 0.5f, y, z + uz * k * w * 0.5f, ux, 0, uz, 0, 1, 0, 0.022f, h, 0.022f, OWN, OWN, alpha(CYAN, a)); block(m, x, y + k * h * 0.5f, z, ux, 0, uz, 0, 1, 0, w, 0.022f, 0.022f, OWN, OWN, alpha(CYAN, a)); } }
    /** An echo of a person at (x, y, z), feet at y, facing (fx, fz). */
    private static void echo(MagicMesh m, float x, float y, float z, float fx, float fz, float a, int tone, float walk, float size) { if (a < 0.03f || own(m, x, z) && far(x - m.eye(0), 0, z - m.eye(2)) < 1.0f) return; float l = 1 / Math.max(1e-4f, far(fx, 0, fz)); fx *= l; fz *= l; float g2 = sin(walk) * 30; ECHO.bend(2, -g2, 0, 0); ECHO.bend(3, g2, 0, 0); ECHO.bend(4, g2, 0, 0); ECHO.bend(5, -g2, 0, 0); place(m, ECHO, x, y, z, fz, 0, -fx, 0, 1, 0, size, alpha(tone, a)); PaintFigure.rest(); }
    private static void strand(MagicMesh m, float x, float z, float y0, float y1, float R0, float R1, float a0, float turns, float w, float upto, float t, int mat) { if (upto < 0.05f || w < 0.005f) return; n = 0; int c = m.some(18, 10); for (int i = 0; i <= c; i++) { float q = upto * i / c, a = a0 + q * turns, R = mix(R0, R1, q); to(x + cos(a) * R, mix(y0, y1, q), z + sin(a) * R, w * sin(PI * (0.08f + 0.84f * i / c))); } MAT = mat; rope(m, 2, t, 0.4f, (int) (a0 * 7), WHITE, true); MAT = 0; }
    /** A wavy streak from the hand forward, {@code upto} the head's place. */
    private static void wake(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float from, float upto, float amp, float ph, float w, float t, int mat, int salt) { if (upto - from < 0.02f || w < 0.005f) return; n = 0; int c = m.some(20, 12); for (int i = 0; i <= c; i++) { float q = mix(from, upto, i / (float) c), a = q * 11 + ph, e = sin(PI * clamp(q)); to(mix(x0, x1, q), mix(y0, y1, q) + sin(a) * amp * e, mix(z0, z1, q) + cos(a) * amp * e, w * (0.2f + 0.8f * i / c)); } MAT = mat; rope(m, 2, t, 0.2f, salt, WHITE, true); MAT = 0; }
    private static void shock(MagicMesh m, float x, float z, float R, float h, float tear, float ph, int mat, int salt) { if (tear >= 1 || h <= 0.02f) return; TEAR = tear; MAT = mat; h *= own(m, x, z) ? 0.45f : 1; crest(m, x, z, R, h, 8, 0.2f, ph, salt); TEAR = 0; MAT = 0; }
    private static void sigil(MagicMesh m, float y, float R, float wide, float turn, int mat) { if (R < 0.1f || wide < 0.004f) return; for (int k = 0; k < 2; k++) { n = 0; for (int i = 0; i <= 6; i++) { float a = turn + PI / 6 * k + PI / 3 * i; to(cos(a) * R * (1 - 0.2f * k), y + 0.004f * k, sin(a) * R * (1 - 0.2f * k), wide); } MAT = mat + k * 2; rope(m, 2, 0, 0, k + 1, WHITE, true); MAT = 0; } }

    // ------------------------------------------------------------------ the pages
    /** Bolt: a cube of phase with two smaller ones spinning inside one another, leaving a double wake. */
    private static void bolt(MagicMesh m, float t, float dur, float len) {
        float f = clamp((t - 2) / Math.max(4, dur * 0.7f)), x = mix(1.1f, len, f), y = mix(HY, -0.1f, f), z = mix(HZ, 0, f), grow = ease(clamp(t / 3)), out = clamp((t - dur + 4) / 4); if (out >= 1) return;
        float s = (0.14f + 0.28f * clamp(f * 2.5f)) * grow * (1 - out); cube(m, x, y, z, s, t * 0.5f, alpha(WHITE, 0.85f)); cube(m, x, y, z, s * 0.6f, -t * 0.8f, LILAC); ripple(m, 1.1f, HY, HZ, 1, 0, 0, t - 1, 9, 0.24f, 1);
        for (int k = 0; k < 3; k++) wake(m, HX, HY, HZ, len, -0.1f, 0, Math.max(0, f - 0.3f), Math.max(0.01f, f), 0.18f, t * 0.9f + k * 2.1f, 0.045f * (1 - out), t, k, k);
        for (int i = 1; i <= 3; i++) { float q = f - 0.09f * i; if (q > 0) cube(m, mix(1.1f, len, q), mix(HY, -0.1f, q), mix(HZ, 0, q), s * (0.7f - 0.16f * i), t * 0.5f - i, alpha(i % 2 == 0 ? LILAC : WHITE, 0.6f)); }
        for (int i = 1; i < 4; i++) ripple(m, mix(1.1f, len, i / 4f), mix(HY, -0.1f, i / 4f), mix(HZ, 0, i / 4f), 1, 0, 0, t - 2 - dur * 0.7f * i / 4, 8, 0.5f, i);
    }
    private static void struck(MagicMesh m, float t, float dur, float p) {
        float k = Math.min(1.5f, Math.max(0.8f, p)); flash(m, 0, 0.1f, 0, 1.1f * k, t, WHITE, CYAN, 3); ripple(m, 0, 0.1f, 0, 1, 0, 0, t, 14, 1.6f * k, 1); ripple(m, 0, 0.1f, 0, 0, 0, 1, t - 2, 13, 1.2f * k, 4); burstCubes(m, 0, 0.1f, 0, t, 14, 14, 0.13f * k, 0.2f * k, 5);
        float s = 0.9f * k * ease(clamp(t / 4)) * (1 - clamp((t - 8) / 6)); if (s > 0.05f) { cube(m, 0, 0.1f, 0, s, t * 0.2f, alpha(WHITE, 0.45f)); cube(m, 0, 0.1f, 0, s * 0.6f, -t * 0.3f, alpha(LILAC, 0.6f)); }
    }
    /** Manifestation: a flat crescent of phase sweeps out and runs the line, leaving its late copies. */
    private static void crescent(MagicMesh m, float x, float y, float R, float roll, float w, int mat, float t, int salt) { if (w < 0.005f) return; n = 0; int c = m.some(18, 12); float cr = cos(roll), sr = sin(roll); for (int i = 0; i <= c; i++) { float a = -1.25f + 2.5f * i / c, side = sin(a) * R; to(x - (1 - cos(a)) * R * 0.8f, y + side * sr, side * cr, w * (0.1f + 0.9f * sin(PI * i / c))); } MAT = mat; rope(m, 3, t, 0, salt, WHITE, true); MAT = 0; }
    private static void cut(MagicMesh m, float t, float dur, float len) {
        float f = ease(clamp((t - 3) / Math.max(5, dur * 0.5f))), x = mix(2.8f, len, f), out = clamp((t - dur + 6) / 6), grow = ease(clamp(t / 4));
        if (out < 1) { crescent(m, x, -0.15f, 1.5f * grow, -0.35f, (0.08f + 0.12f * clamp(f * 2)) * (1 - out), 3, t, 1); for (int i = 1; i <= 3; i++) if (f > i * 0.1f) crescent(m, x - 0.9f * i * clamp(f * 4), -0.15f, 1.5f - 0.2f * i, -0.35f, (0.13f - 0.03f * i) * (1 - out), i % 2 * 2, t, i + 1); }
        for (int k = -1; k <= 1; k += 2) wake(m, 1.0f, -0.2f + 0.25f * k, k * 0.5f, len, -0.2f, k * 0.3f, 0, Math.max(0.01f, f), 0.06f, t * 0.6f, 0.05f * (1 - clamp((t - dur * 0.6f) / 8)), t, k + 1, k + 3);
        for (int i = 1; i <= 3; i++) ripple(m, len * i / 3.4f + 0.3f, -0.15f, 0, 1, 0, 0, t - 3 - dur * 0.5f * i / 4, 10, 0.55f, i); burstCubes(m, len - 0.2f, -0.15f, 0, t - 3 - dur * 0.45f, 12, 10, 0.12f, 0.16f, 7); ripple(m, 0.95f, HY, HZ, 1, 0, 0, t - 1, 8, 0.22f, 5);
    }
    /** Field: a hex figure on the ground; pillars of thin glass rise and sink through the floor. */
    private static void field(MagicMesh m, float t, float dur, float r) {
        float out = clamp((t - dur + 10) / 10), in = ease(clamp(t / 10)), R = Math.max(2.2f, Math.min(4.5f, r * 0.8f)); sigil(m, G + 0.05f, R * in, 0.09f * (1 - out), t * 0.02f, 0); shock(m, 0, 0, R * in, 0.45f * (1 - out) * (0.7f + 0.3f * sin(t * 0.2f)), clamp((t - dur + 16) / 14), t * 0.3f, 0, 2);
        for (int i = 0, c = m.some(9, 6); i < c; i++) { float a = i * 2.4f, d = R * 0.85f * (float) Math.sqrt((i + 0.5f) / c), x = cos(a) * d, z = sin(a) * d, q = ((t + i * 7) % 26) / 26f, h = 1.7f * sin(PI * q) * in * (1 - out); if (h < 0.1f || t < 5 || own(m, 0, 0) && cos(a) > 0.3f && d < 2.8f) continue; pane(m, x, G + h * 0.5f, z, -sin(a), cos(a), 0.42f, h, 0.55f, i % 2 == 0 ? WHITE : LILAC); cube(m, x, G + h + 0.22f + 0.2f * q, z, 0.2f * sin(PI * q), t * 0.2f + i, WHITE); ripple(m, x, G + 0.07f, z, 0, 1, 0, (t + i * 7) % 26, 14, 0.6f, i); }
    }
    /** Domain: a great box of phase snaps out round him, the walls pass through everything and leave. */
    private static void domain(MagicMesh m, float t, float dur, float r) {
        float out = clamp((t - dur + 10) / 10), R = Math.max(3.0f, Math.min(6.5f, r * 0.8f)); for (int k = 0; k < 2; k++) { float e = ease(clamp((t - 2 - k * 7) / 14)), d = R * e, fade = clamp((t - 14 - k * 7) / 14); if (e <= 0 || fade >= 1) continue; for (int i = 0; i < 4; i++) { float a = PI / 2 * i + k * PI / 4, c = cos(a), s = sin(a); for (int j = -1; j <= 1; j++) { float x = c * d - s * j * d * 0.62f, z = s * d + c * j * d * 0.62f; if (!(own(m, 0, 0) && x > 0.5f && j == 0)) pane(m, x, G + 1.0f + 0.25f * Math.abs(j), z, -s, c, d * 0.34f, 1.9f + 0.5f * Math.abs(j), 0.5f * (1 - fade), k == 0 ? WHITE : LILAC); } ripple(m, c * d, G + 1.3f, s * d, c, 0, s, t - 5 - k * 7, 14, 1.3f, i + k * 4); } }
        sigil(m, G + 0.05f, R * ease(clamp(t / 12)), 0.09f * (1 - out), -t * 0.015f, 0); shock(m, 0, 0, 0.6f + (R + 0.8f) * ease(clamp(t / 16)), 0.9f * clamp(t / 3) * (1 - clamp((t - 8) / 14)), clamp((t - 10) / 10), t, 3, 3); flash(m, 0, G + 1.2f, 0, own(m, 0, 0) ? 0 : 1.8f, t, WHITE, CYAN, 2);
        for (int i = 0, c = m.some(12, 8); i < c; i++) { float a = TAU * rnd(i, 1), q = clamp((t - 3 - rnd(i, 2) * 10) / 18); if (q > 0 && q < 1) cube(m, cos(a) * R * 1.15f * ease(q), G + 0.2f + 2.3f * rnd(i, 3), sin(a) * R * 1.15f * ease(q), 0.3f * sin(PI * q), t * 0.2f + i, i % 3 == 0 ? LILAC : WHITE); }
    }
    /** Guard: the Phase Shroud: tilted rings and a lattice of panes wheeling round him. */
    private static void guard(MagicMesh m, float t, float dur, float r) {
        float out = clamp((t - dur + 12) / 12), in = ease(clamp(t / 10)); boolean own = own(m, 0, 0); float R = own ? 2.4f : 1.05f, spin = t * 0.06f;
        for (int i = 0; i < 3; i++) { float a = spin * (i == 1 ? -1 : 1) + i * 2.1f, tilt = 0.28f; if (own && i > 0) continue; MAT = i == 1 ? 2 : 0; hoop(m, 0, G + 0.55f + 0.62f * i, 0, sin(a) * tilt, 1, cos(a) * tilt, R * in, 0.015f, 6, a, 0.075f * (1 - out)); MAT = 0; }
        for (int i = 0; i < 6; i++) { float a = TAU * i / 6 - spin * 0.7f, c = cos(a), s = sin(a); if (own && c > 0.75f) continue; float y = G + (own ? 0.7f : 1.0f) + 0.5f * (i % 2) + 0.08f * sin(t * 0.1f + i); pane(m, c * R, y, s * R, -s, c, 0.5f * in * (1 - out), 0.75f * in * (1 - out), 0.55f, i % 2 == 0 ? WHITE : LILAC); float e = (t + i * 13) % 50; ripple(m, c * R, y, s * R, c, 0, s, e, 11, 0.6f, i); }
        for (int i = 0; i < 4; i++) strand(m, 0, 0, G + 0.1f, G + (own ? 0.4f : 2.3f), R * 1.05f, R * 0.75f, TAU * i / 4 + spin, 2.2f, 0.05f * (1 - out), in, t, i % 2 * 2); ripple(m, 0, G + 0.08f, 0, 0, 1, 0, t, 16, 2.4f, 2);
    }
    /** Phase Step: echoes of him are left behind, one after another, and fade. */
    private static void step(MagicMesh m, float t, float dur, float r) {
        float out = clamp((t - dur + 8) / 8); boolean own = own(m, 0, 0); float R = own ? 3.4f : 1.2f;
        for (int i = 0; i < 4; i++) { float q = clamp((t - i * 3) / 12), a = own ? (i % 2 == 0 ? 1 : -1) * (0.6f + 0.22f * (i / 2)) : PI + (i - 1.5f) * 0.55f, d = R * (own ? 0.75f + 0.25f * ease(q) : (0.35f + 0.65f * ease(q)) * (0.7f + 0.3f * i)), x = cos(a) * d, z = sin(a) * d; if (q <= 0) continue; echo(m, x, G, z, 1, 0, 0.62f * (1 - out) * (1 - 0.12f * i), i % 2 == 0 ? WHITE : LILAC, t * 0.3f + i * 1.7f, 0.058f); ripple(m, x, G + 0.07f, z, 0, 1, 0, t - i * 3, 14, 0.8f, i); wake(m, x * 0.15f, G + 1.0f, z * 0.15f, x, G + 1.0f, z, 0.1f, Math.max(0.12f, q), 0.18f, t * 0.6f + i, 0.05f * (1 - clamp((t - 14) / 10)), t, i % 2 * 2, i); }
        for (int i = 0, c = m.some(14, 8); i < c; i++) { float q = (t * 0.04f + rnd(i, 2)) % 1, a = TAU * rnd(i, 3); if (t > 4) cube(m, cos(a) * R * 0.8f, G + 2.1f * q, sin(a) * R * 0.8f, 0.14f * sin(PI * q) * (1 - out), t * 0.2f + i, alpha(i % 3 == 0 ? LILAC : WHITE, 0.8f)); } sigil(m, G + 0.05f, R * 0.8f * ease(clamp(t / 6)), 0.05f * (1 - out), t * 0.04f, 0);
    }
    private static void flicker(MagicMesh m, float t, float dur, float p) {
        float out = clamp((t - dur + 6) / 6); ripple(m, 0, 0, 0, 1, 0, 0, t, 12, 1.3f, 1); ripple(m, 0, 0, 0, 0, 0, 1, t - 2, 11, 1.1f, 3); burstCubes(m, 0, 0, 0, t, 12, 10, 0.09f, 0.16f, 3);
        if (p > 0.75f) for (int k = -1; k <= 1; k += 2) { float d = 0.9f * ease(clamp(t / 6)); echo(m, k * d * m.eye(2) / Math.max(1e-3f, far(m.eye(0), 0, m.eye(2))), G, -k * d * m.eye(0) / Math.max(1e-3f, far(m.eye(0), 0, m.eye(2))), m.eye(0), m.eye(2), 0.55f * (1 - out), k < 0 ? WHITE : LILAC, 0, 0.056f); }
    }
    /** Phase Through: a door of glass where he went in and where he came out, the wall's face rippling. */
    private static void doors(MagicMesh m, float t, float dur, float p) {
        float open = ease(clamp(t / 5)), out = clamp((t - dur + 7) / 7), ex = m.eye(2), ez = -m.eye(0), l = 1 / Math.max(1e-4f, far(ex, 0, ez)); ex *= l; ez *= l; float nx = -ez, nz = ex; if (out >= 1) return; boolean close = far(m.eye(0), 0, m.eye(2)) < 2; float back = close ? -2.4f : 0; if (m.eye(0) * nx + m.eye(2) * nz < 0) back = -back;
        float cx = nx * back, cz = nz * back; for (int k = 0; k < 3; k++) { float s = open * (1 - 0.26f * k) * (1 - out); pane(m, cx + nx * 0.25f * (k - 1), 0.05f, cz + nz * 0.25f * (k - 1), ex, ez, 1.5f * s, 2.2f * s, close ? 0.22f : 0.42f, k == 1 ? LILAC : WHITE); }
        ripple(m, cx, 0.05f, cz, nx, 0, nz, t, 15, 1.7f, 1); ripple(m, cx, 0.05f, cz, nx, 0, nz, t - 7, 15, 1.4f, 4); burstCubes(m, cx, 0.05f, cz, t - 2, 16, 14, 0.1f, 0.17f, 9); sigilAt(m, cx, G + 0.05f, cz, 1.2f * open, 0.05f * (1 - out), t * 0.05f);
        for (int i = 0; i < 3 && !close; i++) echo(m, cx + nx * (i - 1) * 0.55f, G, cz + nz * (i - 1) * 0.55f, nx, nz, (0.55f - 0.13f * i) * (1 - out) * clamp((t - i * 3) / 4), WHITE, i, 0.056f);
    }
    private static void sigilAt(MagicMesh m, float x, float y, float z, float R, float wide, float turn) { if (R < 0.1f || wide < 0.004f) return; n = 0; for (int i = 0; i <= 6; i++) { float a = turn + PI / 3 * i; to(x + cos(a) * R, y, z + sin(a) * R, wide); } rope(m, 2, 0, 0, 1, WHITE, true); }
    /** Permeating Strike: a great fist of phase drives through; armour is only a ripple to it. */
    private static void strike(MagicMesh m, float t, float dur, float len) {
        float f = ease(clamp((t - 2) / 5)), x = mix(1.0f, len + 0.3f, f), out = clamp((t - dur + 5) / 5); if (out >= 1) return; float s = 0.055f * ease(clamp(t / 3)) * (1 - out);
        aim(m, HANDF, x, mix(HY, -0.1f, f), mix(HZ + 0.1f, 0, f), 1, 0.02f, -0.02f, 0.4f, s, alpha(WHITE, 0.92f)); for (int i = 1; i <= 3; i++) { float q = f - 0.14f * i; if (q > 0) aim(m, HANDF, mix(1.0f, len + 0.3f, q), mix(HY, -0.1f, q), mix(HZ + 0.1f, 0, q), 1, 0.02f, -0.02f, 0.4f, s * (1 - 0.14f * i), alpha(i % 2 == 0 ? WHITE : LILAC, 0.42f - 0.09f * i)); }
        for (int k = 0; k < 4; k++) { float a = PI / 4 + PI / 2 * k; wake(m, HX, HY + sin(a) * 0.2f, HZ + cos(a) * 0.2f, len, -0.1f + sin(a) * 0.55f, cos(a) * 0.55f, Math.max(0, f - 0.5f), Math.max(0.01f, f), 0, 0, 0.055f * (1 - out), t, k % 2 * 2 + 1, k); }
        for (int i = 1; i <= 3; i++) ripple(m, len * i / 3.3f + 0.2f, -0.12f, 0, 1, 0, 0, t - 2 - i, 9, 0.5f + 0.2f * i, i);
    }
    private static void pierced(MagicMesh m, float t, float dur, float p) {
        float k = Math.min(1.6f, Math.max(0.9f, p)); flash(m, 0, 0.1f, 0, 1.0f * k, t, WHITE, CYAN, 4); float ex = m.eye(2), ez = -m.eye(0), l = 1 / Math.max(1e-4f, far(ex, 0, ez)); ex *= l; ez *= l;
        for (int i = 0; i < 6; i++) { float a = TAU * i / 6 + 0.4f, e = clamp(t / 4), out = clamp((t - 6) / 6); if (out < 1) { n = 0; for (int j = 0; j <= 4; j++) { float d = (0.3f + 1.7f * e * j / 4f) * k; to(ex * cos(a) * d, 0.1f + sin(a) * d, ez * cos(a) * d, 0.11f * sin(PI * (j + 0.4f) / 4.8f) * (1 - out)); } MAT = i % 2 * 2; rope(m, 2, t, 0, i, WHITE, true); MAT = 0; } }
        for (int i = 0; i < 3; i++) ripple(m, 0, 0.1f, 0, -ez, 0, ex, t - i * 2, 12, (1.9f - 0.45f * i) * k, i); burstCubes(m, 0, 0.1f, 0, t - 1, 13, 12, 0.13f, 0.18f, 5); hoop(m, 0, G + 0.05f, 0, 0, 1, 0, (0.3f + 0.12f * t) * k, 0.03f, 6, t * 0.2f, 0.07f * (1 - clamp(t / 12)));
    }
    /** Ghost Zone: a domed boundary; within it everything floats a step out of the world. */
    private static void ghostZone(MagicMesh m, float t, float dur, float r) {
        float out = clamp((t - dur + 14) / 14), in = ease(clamp(t / 14)), R = Math.max(3.2f, Math.min(5.5f, r)); boolean own = own(m, 0, 0); sigil(m, G + 0.05f, R * in, 0.08f * (1 - out), t * 0.008f, 0);
        for (int i = 0; i < 6; i++) { float a = TAU * i / 6 + 0.52f, x = cos(a) * R, z = sin(a) * R; n = 0; for (int j = 0; j <= 8; j++) { float q = j / 8f * in, b = q * PI / 2; to(x * cos(b), G + 0.05f + R * 0.62f * sin(b), z * cos(b), 0.05f * (1 - out) * (1 - 0.6f * q)); } MAT = i % 2 * 2; rope(m, 2, t, 0, i, WHITE, true); MAT = 0; pane(m, x, G + 0.8f, z, -sin(a), cos(a), 0.6f * in * (1 - out), 1.6f * in * (1 - out), 0.45f, i % 2 == 0 ? WHITE : LILAC); ripple(m, x, G + 1.0f, z, cos(a), 0, sin(a), (t + i * 11) % 40, 14, 1.0f, i); }
        for (int i = 0, c = m.some(26, 14); i < c; i++) { float a = TAU * rnd(i, 1) + t * 0.004f * (i % 2 == 0 ? 1 : -1), d = R * (0.3f + 0.65f * rnd(i, 2)), q = (t * 0.008f + rnd(i, 3)) % 1; cube(m, cos(a) * d, G + 0.3f + 2.6f * q, sin(a) * d, 0.22f * sin(PI * q) * in * (1 - out), t * 0.05f + i, alpha(i % 3 == 0 ? LILAC : WHITE, 0.75f)); }
        ripple(m, 0, G + 0.08f, 0, 0, 1, 0, t % 36, 22, R, 3);
    }
    /** Magic Slip: arrows and bolts come at him, pass through, and go out the far side. */
    private static void slip(MagicMesh m, float t, float dur, float p) {
        float out = clamp((t - dur + 6) / 6), ex = m.eye(2), ez = -m.eye(0), l = 1 / Math.max(1e-4f, far(ex, 0, ez)); ex *= l; ez *= l; float nx = -ez, nz = ex; if (m.eye(0) * nx + m.eye(2) * nz < 0) { nx = -nx; nz = -nz; }
        for (int i = 0; i < 6; i++) { float e = t - i * 1.6f, side = (i % 2 == 0 ? 1 : -1) * (0.25f + 0.22f * (i / 2)), y = -0.3f + 0.27f * (i % 4), q = e / 9f; if (e < 0 || q >= 1.6f) continue; float d = (1 - q) * 4.0f; float x = nx * d + ex * side, z = nz * d + ez * side;
            if (far(x - m.eye(0), y - m.eye(1), z - m.eye(2)) > 1.0f) block(m, x, y, z, nx, 0, nz, 0, 1, 0, 0.65f, 0.09f, 0.09f, OWN, OWN, alpha(i % 3 == 0 ? LILAC : WHITE, q > 0.45f && q < 0.62f ? 0.35f : 0.95f)); wake(m, nx * (d + 1.4f) + ex * side, y, nz * (d + 1.4f) + ez * side, x + nx * 0.3f, y, z + nz * 0.3f, 0, 1, 0.02f, t, 0.045f * (1 - clamp(q - 0.9f)), t, i % 2 * 2, i);
            ripple(m, ex * side, y, ez * side, nx, 0, nz, e - 4.5f, 10, 0.55f, i); }
        for (int k = 0; k < 2; k++) hoop(m, 0, -0.95f + 1.0f * k + 0.9f * clamp(t / 20), 0, 0, 1, 0, 0.85f, 0.03f, 6, t * 0.3f + k, 0.05f * (1 - out)); burstCubes(m, -nx * 0.8f, 0.1f, -nz * 0.8f, t - 8, 14, 8, 0.1f, 0.13f, 6);
    }
    /** Seeping Touch: a hand slides out, sinks into the foe and draws something out of it. */
    private static void touch(MagicMesh m, float t, float dur, float len) {
        float L = Math.max(1.8f, Math.min(len, 3.0f)), reach = t < 8 ? ease(t / 8) : t < dur - 8 ? 1 : 1 - ease(clamp((t - dur + 8) / 8)), x = mix(0.9f, L, reach), out = clamp((t - dur + 3) / 3); if (out >= 1) return;
        float turn = t > 9 ? sin((t - 9) * 0.35f) * 0.5f : 0; aim(m, HANDF, x - 0.35f, mix(HY, -0.15f, reach), mix(HZ + 0.15f, 0.1f, reach), 1, 0.05f, -0.06f, turn, 0.040f * ease(clamp(t / 3)) * (1 - out), alpha(WHITE, 0.85f)); for (int k = 0; k < 3; k++) wake(m, HX, HY, HZ, x - 0.5f, -0.15f, 0.1f, 0, 1, 0.17f, t * 0.5f + k * 2.1f, 0.05f * (1 - out), t, k, k);
        ripple(m, L, -0.15f, 0, 1, 0, 0, t - 7, 12, 0.9f, 1); ripple(m, L, -0.15f, 0, 1, 0, 0, t - 13, 11, 0.7f, 3); for (int i = 0, c = m.some(12, 7); i < c; i++) { float q = (t * 0.07f + i / (float) c) % 1; if (t > 9 && t < dur - 4) cube(m, mix(L, HX, q), -0.15f + 0.3f * sin(q * 9 + i), 0.1f + 0.3f * cos(q * 9 + i), 0.11f * sin(PI * q), t * 0.3f + i, i % 2 == 0 ? LILAC : WHITE); }
    }
    /** Vanish from Sight: panes close round him, his outline comes apart into cubes and is gone. */
    private static void vanish(MagicMesh m, float t, float dur, float r) {
        float out = clamp((t - dur + 6) / 6), in = ease(clamp(t / 6)); boolean own = own(m, 0, 0); float R = own ? 2.3f : 0.85f, shut = ease(clamp((t - 6) / 10)), gone = clamp((t - 16) / 10);
        for (int i = 0; i < 4; i++) { float a = PI / 2 * i + PI / 4 + shut * PI / 2, c = cos(a), s = sin(a); if (own && c > 0.75f) continue; float d = R * (1.7f - 0.7f * shut); pane(m, c * d, G + (own ? 0.8f : 1.0f), s * d, -s, c, 0.85f * in * (1 - gone), 1.9f * in * (1 - gone), 0.5f, i % 2 == 0 ? WHITE : LILAC); ripple(m, c * d, G + 1.0f, s * d, c, 0, s, t - 15, 13, 1.0f, i); }
        if (!own) echo(m, 0, G, 0, 1, 0, 0.6f * clamp((t - 8) / 4) * (1 - gone), PALE, 0, 0.061f);
        for (int i = 0, c = m.some(30, 16); i < c; i++) { float e = t - 14 - rnd(i, 1) * 8; if (e < 0 || e > 14) continue; float a = TAU * rnd(i, 2), d = (own ? 2.0f : 0.35f) + e * 0.07f; cube(m, cos(a) * d, G + 0.1f + 1.9f * rnd(i, 3) + 0.05f * e, sin(a) * d, 0.2f * (1 - e / 14), e * 0.3f + i, i % 3 == 0 ? LILAC : WHITE); }
        ripple(m, 0, G + 0.08f, 0, 0, 1, 0, t - 1, 16, own ? 3.4f : 1.8f, 1); ripple(m, 0, G + 0.08f, 0, 0, 1, 0, t - 22, 16, own ? 4.0f : 2.4f, 5); for (int i = 0; i < 3; i++) strand(m, 0, 0, G + 0.1f, G + (own ? 1.1f : 2.3f), R, R * 0.5f, TAU * i / 3 + t * 0.2f, 3f, 0.05f * (1 - gone), in, t, i % 2 * 2);
    }
    /** Unseen Creation: a soldier you can hardly see walks out of the air and runs in with its blade. */
    private static void soldier(MagicMesh m, float t, float dur, float len) {
        float f = clamp((t - 3) / Math.max(5, dur - 8)), x = mix(1.8f, len - 0.9f, ease(f)), z = own(m, 0, 0) ? 0.95f * (1 - f) + 0.25f : 0.4f * (1 - f), a = ease(clamp(t / 4)), out = clamp((t - dur + 3) / 3); if (out >= 1) return;
        ripple(m, 1.8f, G + 1.0f, z, 1, 0, 0, t, 12, 0.42f, 1); float g2 = sin(t * 1.4f) * 35, chop = clamp((f - 0.7f) / 0.3f); KNIGHT.bend(2, mix(-25, -120 + 160 * chop, chop > 0 ? 1 : 0), 0, 0); KNIGHT.bend(3, g2, 0, 0); KNIGHT.bend(4, g2, 0, 0); KNIGHT.bend(5, -g2, 0, 0);
        place(m, KNIGHT, x, G + 0.08f * Math.abs(sin(t * 1.4f)), z, 0, 0, -1, 0, 1, 0, 0.052f * (1 - out * 0.5f), alpha(WHITE, 0.42f * a * (1 - out) + 0.45f * chop)); PaintFigure.rest();
        for (int i = 1; i <= 2; i++) { float q = f - 0.13f * i; if (q > 0) echo(m, mix(1.8f, len - 0.9f, ease(q)), G, z, 1, 0, 0.2f - 0.06f * i, LILAC, t * 1.4f - i, 0.052f); }
        for (int i = 0; i < 6; i++) { float at = i / 6f; if (f > at) ripple(m, mix(1.8f, len - 0.9f, ease(at)), G + 0.06f, z + (i % 2 == 0 ? 0.22f : -0.22f), 0, 1, 0, t - 3 - (dur - 8) * at, 9, 0.45f, i); }
        if (chop > 0 && chop < 1) crescent(m, len - 0.3f, 0.1f, 0.9f, 1.3f, 0.14f, 3, t, 2);
    }
    private static void slashes(MagicMesh m, float t, float dur, float p) {
        float k = Math.min(1.5f, Math.max(0.7f, p / 3)), ex = m.eye(2), ez = -m.eye(0), l = 1 / Math.max(1e-4f, far(ex, 0, ez)); ex *= l; ez *= l;
        for (int i = 0; i < 2; i++) { float e = clamp((t - i * 3) / 3), out = clamp((t - 5 - i * 3) / 5), sg = i * 2 - 1; if (e <= 0 || out >= 1) continue; n = 0; for (int j = 0; j <= 8; j++) { float u = -1 + 2 * e * j / 8, d = u * 1.2f * k; to(ex * d * sg, -u * 0.8f * k + 0.25f * (1 - u * u), ez * d * sg, 0.15f * sin(PI * (0.08f + 0.84f * j / 8f)) * (1 - out)); } MAT = i == 0 ? 3 : 2; rope(m, 3, t, 0, i, WHITE, true); MAT = 0; }
        flash(m, 0, 0, 0, 0.9f * k, t - 3, WHITE, CYAN, 2); burstCubes(m, 0, 0, 0, t - 3, 12, 9, 0.11f, 0.15f, 4); ripple(m, 0, 0, 0, -ez, 0, ex, t - 2, 12, 1.2f * k, 2); echo(m, -ex * 0.9f, -0.95f, -ez * 0.9f, ex, ez, 0.4f * (1 - clamp((t - 6) / 8)), WHITE, 1.2f, 0.054f);
    }
    /** Seepage Trap: the floor under the foe turns to water-glass; its tiles sink and hands of phase hold on. */
    private static void trap(MagicMesh m, float t, float dur, float len) {
        float out = clamp((t - dur + 7) / 7), in = ease(clamp((t - 4) / 8)), x = len; wake(m, HX, HY, HZ, len, G + 0.1f, 0, 0, ease(clamp(t / 5)), 0.1f, t, 0.06f * (1 - clamp((t - 8) / 6)), t, 0, 1); if (t < 4) return;
        for (int i = -2; i <= 2; i++) for (int j = -2; j <= 2; j++) { if (Math.abs(i) + Math.abs(j) > 3) continue; float q = clamp((t - 5 - (Math.abs(i) + Math.abs(j))) / 7), sink = 0.35f * sin(PI * clamp(q)) + 0.06f * sin(t * 0.3f + i * 2 + j), s = 0.4f * (1 - out); if (s > 0.02f && q > 0) block(m, x + i * 0.42f, G + 0.08f - sink * 0.15f + (Math.abs(i) == 2 || Math.abs(j) == 2 ? 0.14f * sin(PI * q) : 0), j * 0.42f, 1, 0, 0, 0, 1, 0, s, 0.05f, s, OWN, OWN, alpha((i + j & 1) == 0 ? WHITE : LILAC, 0.75f)); }
        for (int i = 0; i < 4; i++) { float a = PI / 2 * i + 0.6f, up = ease(clamp((t - 9 - i) / 6)) * (1 - out); if (up < 0.04f) continue; aim(m, HANDF, x + cos(a) * 0.75f, G + 0.1f + 0.75f * up, sin(a) * 0.75f, -cos(a) * 0.5f, 1, -sin(a) * 0.5f, a, 0.034f * up, alpha(WHITE, 0.75f)); }
        ripple(m, x, G + 0.12f, 0, 0, 1, 0, t - 4, 14, 1.9f, 1); ripple(m, x, G + 0.12f, 0, 0, 1, 0, t - 14, 14, 1.6f, 3); for (int i = 0; i < 2; i++) strand(m, x, 0, G + 0.1f, G + 1.7f, 1.0f, 0.3f, PI * i + t * 0.2f, 3.4f, 0.06f * (1 - out), in, t, i * 2); burstCubes(m, x, G + 0.2f, 0, t - 6, 14, 10, 0.08f, 0.14f, 8);
    }
    /** Hollow Beam: a tube of rings and threads that goes through everything. */
    private static void beam(MagicMesh m, float t, float dur, float len) {
        float f = ease(clamp((t - 4) / 6)), out = clamp((t - dur + 7) / 7), L = Math.max(4, len), x1 = mix(1.0f, L, f), w = ease(clamp(t / 4)) * (1 - out);
        if (t < 6) { cube(m, 1.0f, HY, HZ, 0.13f * ease(t / 4), t * 0.6f, alpha(WHITE, 0.8f)); ripple(m, 1.0f, HY, HZ, 1, 0, 0, t, 8, 0.24f, 2); } if (out >= 1) return;
        for (int k = 0; k < 4; k++) { float a0 = TAU * k / 4 + t * 0.35f; n = 0; int c = m.some(22, 12); for (int i = 0; i <= c; i++) { float q = i / (float) c, x = mix(1.0f, x1, q), a = a0 + q * 7, rr = (0.05f + 0.37f * clamp(q * 2.2f)) * w; to(x, mix(HY, -0.12f, clamp(q * 4)) + sin(a) * rr, mix(HZ, 0, clamp(q * 4)) + cos(a) * rr, 0.055f * w * (0.35f + 0.65f * clamp(q * 3))); } MAT = k % 2 == 0 ? 0 : 2; rope(m, 2, t, 0, k, WHITE, true); MAT = 0; }
        for (int i = 0, c = m.some(9, 6); i < c; i++) { float x = 3.4f + ((i * (L - 3.4f) / c + t * 0.7f) % (L - 3.4f)); if (x < x1) hoop(m, x, -0.12f, 0, 1, 0, 0, 0.55f * w, 0.03f, 6, t * 0.4f + i, 0.055f * w); }
        for (int i = 0, c = m.some(14, 8); i < c; i++) { float q = (t * 0.06f + rnd(i, 2)) % 1, x = 1.2f + (L - 1.2f) * q; if (x < x1) cube(m, x, -0.12f + 0.55f * sin(i * 2.4f + t * 0.1f) * w, 0.55f * cos(i * 2.4f + t * 0.1f) * w, 0.11f * w, t * 0.3f + i, alpha(i % 3 == 0 ? LILAC : WHITE, 0.8f)); }
        flash(m, L - 0.1f, -0.12f, 0, 1.1f, t - 10, WHITE, CYAN, 3); for (int i = 1; i <= 3; i++) ripple(m, L * i / 3.2f, -0.12f, 0, 1, 0, 0, t - 5 - i, 12, 1.0f, i);
    }
    /** Phase Through All: 0-30 a great hex figure and rising panes; 30-96 echoes of him gather all round; 100-130 everything stops; 130 they all pass inward and through; 180 it all comes apart into cubes. */
    private static void allPhase(MagicMesh m, float t, float dur, float r) {
        float after = t - 130, end = clamp((t - dur + 30) / 26), tm = t < 100 ? t : t < 130 ? 100 : t - 30; boolean lo = m.detail() < 0.6f, own = own(m, 0, 0); float R = Math.max(5.5f, r * 0.5f);
        sigil(m, G + 0.06f, R * 1.15f * ease(clamp(t / 30)), (own ? 0.06f : 0.12f) * (1 - end), tm * 0.006f, 0);
        for (int i = 0; i < 6; i++) { float a = TAU * i / 6 + 0.52f, up = ease(clamp((t - 6 - i * 2) / 18)), x = cos(a) * R * 1.15f, z = sin(a) * R * 1.15f; if (up > 0 && end < 1) pane(m, x, G + 2.2f * up, z, -sin(a), cos(a), 1.6f * (1 - end), 4.4f * up * (1 - end), 0.42f, i % 2 == 0 ? WHITE : LILAC); if (after >= 0 && i % 2 == 0) ripple(m, x, G + 2.0f, z, cos(a), 0, sin(a), after - 8 - (i % 3) * 2, 20, 2.2f, i); }
        int c = lo ? 6 : 7; for (int i = 0; i < c; i++) { float born = 30 + i * 62f / c, q = ease(clamp((t - born) / 8)); if (q <= 0 || end >= 0.8f) continue; float a = TAU * i / c + 0.2f, go = after < 0 ? 0 : clamp((after - (i % 3)) / 8), d = R * (1 - 2 * go * go), x = cos(a) * d, z = sin(a) * d; echo(m, x, G + (go > 0 && go < 1 ? 0.3f : 0), z, -cos(a), -sin(a), (0.3f + 0.45f * q) * (1 - end), i % 2 == 0 ? WHITE : LILAC, go > 0 && go < 1 ? i + after : i * 1.3f, 0.066f); if (t - born < 8) ripple(m, x, G + 0.08f, z, 0, 1, 0, t - born, 14, 1.0f, i); if (go > 0 && go < 1 && i % 2 == 0) wake(m, cos(a) * R, G + 1.1f, sin(a) * R, x, G + 1.1f, z, 0, 1, 0.1f, t, 0.11f, t, i % 2 * 2, i); }
        for (int i = 0; i < 3; i++) strand(m, 0, 0, G + 0.1f, G + (own ? 1.2f : 6.5f), R * 0.55f, own ? R * 0.5f : 0.3f, TAU * i / 3 + tm * 0.05f, 4f, (own ? 0.07f : 0.14f) * (1 - end), clamp((t - 50) / 40), tm, i % 2 * 2);
        for (int k = 0; k < 3; k++) { float y = G + 4.2f + 0.9f * k; if (own && k == 0) y += 0.8f; MAT = k % 2 * 2; if (t > 40 + k * 14 && end < 1) hoop(m, 0, y, 0, 0, 1, 0, (1.4f + 0.7f * k) * ease(clamp((t - 40 - k * 14) / 14)), 0.03f, 6, tm * 0.04f * (k == 1 ? -1 : 1), 0.11f * (1 - end)); MAT = 0; }
        if (after >= 0) { flash(m, 0, G + (own ? 3.6f : 1.2f), 0, own ? 2.2f : 5, after - 5, WHITE, CYAN, 5); for (int k = 0; k < 2; k++) { float e = after - 7 - 14 * k; if (e < 0) continue; float q = ease(clamp(e / 15)); shock(m, 0, 0, 0.8f + r * q, (1.9f - 0.45f * k) * sin(PI * clamp(q + 0.08f)), clamp((q - 0.68f) * 3.2f), t, k == 1 ? 2 : 0, k); if (k == 0) ripple(m, 0, G + 0.1f, 0, 0, 1, 0, e, 20, r, k); } burstCubes(m, 0, G + (own ? 4.6f : 1.4f), 0, after - 6, 34, lo ? 14 : 20, 0.28f, 0.42f, 7); }
        for (int i = 0, k = m.some(14, 8); i < k; i++) { float q = (tm * 0.008f + rnd(i, 4)) % 1, a = TAU * rnd(i, 5), d = R * (0.25f + 0.9f * rnd(i, 6)); if (t > 20) cube(m, cos(a) * d, G + 0.3f + 4.0f * q, sin(a) * d, 0.3f * sin(PI * q) * (1 - end), tm * 0.04f + i, alpha(i % 3 == 0 ? LILAC : WHITE, 0.8f)); }
    }
}
