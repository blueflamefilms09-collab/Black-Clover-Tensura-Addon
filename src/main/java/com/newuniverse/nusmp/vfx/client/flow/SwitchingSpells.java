package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Switching Magic: two things trade. Everything comes in a gold and a blue half that turn about each other and change places. */
final class SwitchingSpells extends MagicArt {
    private static final String[] PAGES = {"attribute_bolt", "attribute_cut", "attribute_field", "attribute_domain", "attribute_guard", "switching_place_swap", "blink_switch", "switching_inversion_pulse", "ailment_swap", "aggro_switch", "foe_swap", "up_down_switch", "switching_tangle_field", "shuffling_barrage", "grand_reversal", "ultimate_switching"};
    private static final int BOLT = 0, CUT = 1, FIELD = 2, DOMAIN = 3, GUARD = 4, SWAP = 5, BLINK = 6, PULSE = 7, AILMENT = 8, AGGRO = 9, FOES = 10, UPDOWN = 11, TANGLE = 12, BARRAGE = 13, REVERSAL = 14, ULTIMATE = 15;
    @Override String[] pages() { return PAGES; }
    private static final float HX = 0.70f, HY = -0.34f, HZ = 0.36f;
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        clear(); G = -1.55f; switch (spell) { case BOLT -> bolt(m, t, dur, len); case CUT -> cut(m, t, dur, len); case BLINK -> blink(m, t, dur, len); case AILMENT -> ailment(m, t, dur, len); case BARRAGE -> barrage(m, t, dur, len); case FIELD, DOMAIN, UPDOWN, TANGLE, FOES -> flourish(m, t, dur); default -> { return false; } } return true;
    }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        clear(); G = 0.03f; switch (spell) { case FIELD -> field(m, t, dur, r); case DOMAIN -> domain(m, t, dur, r); case GUARD -> guard(m, t, dur); case PULSE -> pulse(m, t, dur, r); case AGGRO -> aggro(m, t, dur, r); case FOES -> foeSwap(m, t, dur, r); case UPDOWN -> upDown(m, t, dur, r); case TANGLE -> tangle(m, t, dur, r); case REVERSAL -> reversal(m, t, dur, r); case ULTIMATE -> totalSwap(m, t, dur, r); default -> { return false; } } return true;
    }
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        clear(); G = -0.95f; switch (spell) { case BOLT -> struck(m, t, dur, p); case SWAP -> placeSwap(m, t, dur, p); case AGGRO -> anger(m, t, dur); case FOES -> traded(m, t, dur); case BARRAGE -> dragged(m, t, dur); case REVERSAL -> moved(m, t, dur); default -> { return false; } } return true;
    }
    @Override float blow(int spell, float dur) { return spell == ULTIMATE && dur > 180 ? 130 : -1; }

    // ------------------------------------------------------------------ the kit of this magic
    static final int WHITE = 0xFFFFFFFF, INK = 0xFF0B0A10, DUST = 0xFF8E7F70, MUD = 0xFF5A4238;
    static final float TAU = 6.2832f, PI = 3.1416f;
    static final int KIT = picture("magic_kit_switching");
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
    private static final PaintFigure CARD = figure("switching_card"), CRATE = figure("switching_cube"), GOLDMAN = figure("switching_ghost_gold"), BLUEMAN = figure("switching_ghost_blue"), BLOCKS = figure("switching_block"), ANGER = figure("switching_anger");
    private static PaintFigure figure(String name) { return new PaintFigure(name, KIT); }
    private static void clear() { n = 0; g = 0; TEAR = 0; HAIR = 0.72f; MAT = 0; PaintFigure.rest(); }
    private static final int GOLD = 0xFFFFC820, AZURE = 0xFF2A66F0, PALEG = 0xFFFFF0B0, PALEB = 0xFFB4DCFF;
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
    // ------------------------------------------------------------------ the trade
    private static void cube(MagicMesh m, float x, float y, float z, float s, float a, int tone) { if (s < 0.015f) return; block(m, x, y, z, cos(a), 0, sin(a), -sin(a) * 0.5f, 0.87f, cos(a) * 0.5f, s, s, s, OWN, OWN, tone); }
    private static void burstCubes(MagicMesh m, float x, float y, float z, float e, float life, int many, float speed, float size, int salt) { if (e < 0 || e >= life) return; for (int i = 0, k = m.some(many, many / 2); i < k; i++) { float a = TAU * rnd(i, salt), up = rnd(i, salt + 1) * 1.6f - 0.6f, v = speed * (0.4f + rnd(i, salt + 2)); cube(m, x + cos(a) * v * e, Math.max(G + 0.04f, y + up * v * e), z + sin(a) * v * e, size * (1 - e / life), e * 0.25f + i, i % 2 == 0 ? GOLD : AZURE); } }
    /** The mark of this magic: a gold and a blue arc, each with its head, chasing each other round. (dx, dy, dz) the face's normal. */
    private static void arrows(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float R, float turn, float w) {
        if (R < 0.05f || w < 0.005f) return; float l = 1 / Math.max(1e-4f, far(dx, dy, dz)); dx *= l; dy *= l; dz *= l;
        float ax = Math.abs(dy) > 0.9f ? 1 : -dz, ay = 0, az = Math.abs(dy) > 0.9f ? 0 : dx; l = 1 / Math.max(1e-4f, far(ax, ay, az)); ax *= l; az *= l; float bx = dy * az - dz * ay, by = dz * ax - dx * az, bz = dx * ay - dy * ax;
        for (int k = 0; k < 2; k++) { float a0 = turn + PI * k; n = 0; int c = m.some(12, 8); for (int i = 0; i <= c; i++) { float q = i / (float) c, a = a0 + q * 2.4f, cs = cos(a) * R, sn = sin(a) * R; to(x + ax * cs + bx * sn, y + ay * cs + by * sn, z + az * cs + bz * sn, w * (0.25f + 0.75f * q)); }
            MAT = k * 2; rope(m, 2, 0, 0, k, 0xFFFFFFFF, true); float a = a0 + 2.4f;
            for (int j = -1; j <= 1; j += 2) { n = 0; float tip = a + 0.34f; to(x + ax * cos(tip) * R + bx * sin(tip) * R, y + ay * cos(tip) * R + by * sin(tip) * R, z + az * cos(tip) * R + bz * sin(tip) * R, w * 0.15f); float back = R + j * Math.min(R * 0.3f, w * 3.6f); to(x + ax * cos(a) * back + bx * sin(a) * back, y + ay * cos(a) * back + by * sin(a) * back, z + az * cos(a) * back + bz * sin(a) * back, w * 0.9f); MAT = k * 2; rope(m, 2, 0, 0, k + 3, 0xFFFFFFFF, true); } }
        MAT = 0;
    }
    /** A streak from one point to another, bowing by (bx, by, bz); it is drawn from {@code from} to {@code upto}. */
    private static void arc(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float bx, float by, float bz, float from, float upto, float w, int mat, float t, int salt) { if (upto - from < 0.03f || w < 0.005f) return; n = 0; int c = m.some(16, 10); for (int i = 0; i <= c; i++) { float q = mix(from, upto, i / (float) c), b = sin(PI * clamp(q)); to(mix(x0, x1, q) + bx * b, mix(y0, y1, q) + by * b, mix(z0, z1, q) + bz * b, w * (0.15f + 0.85f * i / c)); } MAT = mat; rope(m, 2, t, 0.15f, salt, 0xFFFFFFFF, true); MAT = 0; }
    private static void card(MagicMesh m, float x, float y, float z, float fx, float fz, float flip, float size, float a) { if (size < 0.004f || a < 0.03f) return; float c = cos(flip), s = sin(flip), nx = fx * c - fz * s, nz = fz * c + fx * s; float l = 1 / Math.max(1e-4f, far(nx, 0, nz)); nx *= l; nz *= l; place(m, CARD, x, y, z, nz, 0, -nx, 0, 1, 0, size, alpha(0xFFFFFFFF, a)); }
    private static void crate(MagicMesh m, float x, float y, float z, float a, float roll, float size) { if (size < 0.004f) return; float c = cos(a), s = sin(a), cr = cos(roll), sr = sin(roll); place(m, CRATE, x, y, z, c * cr, sr, s * cr, -c * sr, cr, -s * sr, size, 0xFFFFFFFF); }
    private static void man(MagicMesh m, boolean gold, float x, float y, float z, float fx, float fz, float size, float a, float walk) { if (size < 0.004f || a < 0.03f || own(m, x, z) && far(x - m.eye(0), 0, z - m.eye(2)) < 1.1f) return; float l = 1 / Math.max(1e-4f, far(fx, 0, fz)); fx *= l; fz *= l; PaintFigure f = gold ? GOLDMAN : BLUEMAN; place(m, f, x, y + 16 * size, z, fz, 0, -fx, 0, 1, 0, size, alpha(0xFFFFFFFF, a)); }
    private static void sigil(MagicMesh m, float x, float y, float z, float R, float wide, float turn) { if (R < 0.1f || wide < 0.004f) return; for (int k = 0; k < 2; k++) { n = 0; for (int i = 0; i <= 4; i++) { float a = turn + PI / 4 * k + PI / 2 * i; to(x + cos(a) * R, y + 0.004f * k, z + sin(a) * R, wide); } MAT = k * 2; rope(m, 2, 0, 0, k + 1, 0xFFFFFFFF, true); MAT = 0; } }
    private static void shock(MagicMesh m, float x, float z, float R, float h, float tear, float ph, int mat, int salt) { if (tear >= 1 || h <= 0.02f) return; TEAR = tear; MAT = mat; h *= own(m, x, z) ? 0.45f : 1; crest(m, x, z, R, h, 8, 0.2f, ph, salt); TEAR = 0; MAT = 0; }
    /** Two halves of one swap: where the gold was the blue is going, and back, along two bowed paths. */
    private static void trade(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float e, float life, float bow, float w, float t) {
        float q = clamp(e / life), out = clamp((e - life) / 7); if (e <= 0 || out >= 1) return; float dx = x1 - x0, dz = z1 - z0, l = 1 / Math.max(1e-4f, far(dx, 0, dz)), sx = -dz * l * bow, sz = dx * l * bow;
        arc(m, x0, y0, z0, x1, y1, z1, sx, bow * 0.35f, sz, clamp(q - 0.55f + out), ease(q), w * (1 - out), 0, t, 1); arc(m, x1, y1, z1, x0, y0, z0, -sx, -bow * 0.2f, -sz, clamp(q - 0.55f + out), ease(q), w * (1 - out), 2, t, 2);
    }

    // ------------------------------------------------------------------ the pages
    private static void flourish(MagicMesh m, float t, float dur) { float out = clamp((t - dur + 6) / 6), in = ease(clamp(t / 5)); arrows(m, 1.25f, HY, HZ + 0.06f, 1, 0, 0, 0.24f * in, t * 0.45f, 0.03f * (1 - out)); for (int k = 0; k < 2; k++) { float a = t * 0.45f + PI * k; cube(m, 1.25f, HY + sin(a) * 0.14f, HZ + 0.06f + cos(a) * 0.14f, 0.07f * in * (1 - out), t * 0.3f, k == 0 ? GOLD : AZURE); } }
    /** Bolt: a two-coloured crate spinning, gold and blue winding round each other behind it. */
    private static void bolt(MagicMesh m, float t, float dur, float len) {
        float f = clamp((t - 2) / Math.max(4, dur * 0.7f)), x = mix(1.3f, len, f), y = mix(HY, -0.1f, f), z = mix(HZ, 0, f), grow = ease(clamp(t / 3)), out = clamp((t - dur + 4) / 4); if (out >= 1) return;
        crate(m, x, y, z, t * 0.5f, t * 0.35f, (0.008f + 0.019f * clamp(f * 2.5f)) * grow * (1 - out)); arrows(m, x, y, z, 1, 0, 0, 0.18f + 0.34f * clamp(f * 2.5f), t * 0.6f, 0.045f * grow * (1 - out));
        for (int k = 0; k < 2; k++) { n = 0; int c = m.some(20, 12); for (int i = 0; i <= c; i++) { float q = Math.max(0, f - 0.4f) + Math.min(f, 0.4f) * i / c, a = q * 14 + PI * k; to(mix(1.3f, len, q), mix(HY, -0.1f, q) + sin(a) * 0.24f * clamp(q * 4), mix(HZ, 0, q) + cos(a) * 0.24f * clamp(q * 4), 0.06f * i / c * (1 - out)); } if (f > 0.03f) { MAT = k * 2; rope(m, 2, t, 0, k, 0xFFFFFFFF, true); MAT = 0; } }
    }
    private static void struck(MagicMesh m, float t, float dur, float p) {
        float k = Math.min(1.5f, Math.max(0.8f, p)), out = clamp((t - 8) / 7); flash(m, 0, 0.1f, 0, 1.0f * k, t, PALEG, GOLD, 3); arrows(m, 0, 0.1f, 0, 1, 0, 0, (0.4f + 0.9f * ease(clamp(t / 6))) * k, t * 0.4f, 0.09f * (1 - out)); arrows(m, 0, 0.1f, 0, 0, 1, 0, (0.3f + 0.8f * ease(clamp(t / 7))) * k, -t * 0.4f, 0.07f * (1 - out)); burstCubes(m, 0, 0.1f, 0, t, 14, 14, 0.13f * k, 0.2f * k, 5);
    }
    /** Manifestation: cards dealt down the line, each turning from gold to blue as the switch runs past. */
    private static void cut(MagicMesh m, float t, float dur, float len) {
        float out = clamp((t - dur + 6) / 6), L = Math.max(4, len), f = ease(clamp((t - 2) / Math.max(5, dur * 0.5f)));
        for (int i = 0, c = 6; i < c; i++) { float x = 2.6f + (L - 2.6f) * i / (c - 1), at = 2 + dur * 0.5f * i / c, e = t - at; if (e < 0) continue; float side = (i % 2 == 0 ? 1 : -1) * 0.5f; card(m, x, -0.1f + 0.08f * sin(t * 0.3f + i), side, -1, 0, ease(clamp((e - 3) / 8)) * PI, 0.038f * ease(clamp(e / 4)) * (1 - out), 1); if (e < 9) flash(m, x, -0.1f, side, 0.4f, e - 1, PALEG, GOLD, i); }
        for (int k = 0; k < 2; k++) { n = 0; int c = m.some(24, 14); for (int i = 0; i <= c; i++) { float q = f * i / c, x = mix(1.2f, L, q), a = q * 3 * PI + PI * k; to(x, -0.1f + 0.1f * sin(a * 2), sin(a) * 0.75f * clamp(q * 5), 0.11f * sin(PI * (0.06f + 0.88f * i / c)) * (1 - out)); } if (f > 0.05f) { MAT = k * 2; rope(m, 2, t, 0, k, 0xFFFFFFFF, true); MAT = 0; } }
        arrows(m, L, -0.1f, 0, 1, 0, 0, 0.9f * ease(clamp((t - dur * 0.45f) / 6)), t * 0.3f, 0.08f * (1 - out));
    }
    /** Field: a chessboard of gold and blue tiles that keep flipping over. */
    private static void field(MagicMesh m, float t, float dur, float r) {
        float out = clamp((t - dur + 10) / 10), in = ease(clamp(t / 10)), R = Math.max(2.4f, Math.min(4.5f, r * 0.8f)); int half = 3; float s = R / (half + 0.5f);
        for (int i = -half; i <= half; i++) for (int j = -half; j <= half; j++) { if (i * i + j * j > half * half + 2 || (i & 1) == 1 && (j & 1) == 1 && m.detail() < 0.6f) continue; float born = (Math.abs(i) + Math.abs(j)) * 1.3f, q = clamp((t - born) / 6); if (q <= 0) continue; float ph = ((t + (i * 7 + j * 13 + 70) % 24) % 24) / 24f, flip = ph > 0.75f ? (ph - 0.75f) * 4 : 0; boolean gold = (i + j & 1) == 0 ^ flip > 0.5f ^ ((int) ((t + (i * 7 + j * 13 + 70) % 24) / 24) & 1) == 1; float a = flip * PI, up = sin(a) * (own(m, 0, 0) && far(i * s, 0, j * s) < 2.5f ? 0.08f : 0.45f); if (own(m, 0, 0) && far(i * s, 0, j * s) < 2.5f) a = 0; block(m, i * s, G + 0.05f + up, j * s, cos(a), sin(a), 0, -sin(a), cos(a), 0, s * 0.82f * q * (1 - out), 0.07f, s * 0.82f * q * (1 - out), OWN, OWN, gold ? GOLD : AZURE); }
        arrows(m, 0, G + 0.14f, 0, 0, 1, 0, R * 1.08f * in, t * 0.06f, 0.13f * (1 - out));
        for (int k = 0; k < 4; k++) { float a = PI / 2 * k + t * 0.03f, y = G + 1.0f + 0.25f * sin(t * 0.12f + k); card(m, cos(a) * R * 0.8f, y, sin(a) * R * 0.8f, -cos(a), -sin(a), t * 0.14f + k, 0.035f * in * (1 - out), 1); }
    }
    /** Domain: the whole spot is turned: a ring of crates hurled outward while two great arrows sweep round. */
    private static void domain(MagicMesh m, float t, float dur, float r) {
        float out = clamp((t - dur + 10) / 10), R = Math.max(3.0f, Math.min(6.5f, r * 0.8f)), e = ease(clamp((t - 2) / 16)); boolean own = own(m, 0, 0);
        flash(m, 0, G + 1.2f, 0, own ? 0 : 1.8f, t, PALEG, GOLD, 2); shock(m, 0, 0, 0.6f + R * e, 1.0f * clamp(t / 3) * (1 - clamp((t - 10) / 14)), clamp((t - 12) / 10), t, 0, 3); shock(m, 0, 0, 0.3f + R * 0.75f * ease(clamp((t - 8) / 16)), 0.8f * clamp((t - 8) / 3) * (1 - clamp((t - 18) / 12)), clamp((t - 20) / 9), t, 2, 6);
        for (int i = 0; i < 8; i++) { float a = TAU * i / 8 + t * 0.045f, d = Math.max(own ? 2.6f : 0.6f, R * e * (i % 2 == 0 ? 1 : 0.7f)), y = G + 0.5f + (i % 2) * 1.2f + 0.3f * sin(t * 0.2f + i); crate(m, cos(a) * d, y, sin(a) * d, t * 0.2f + i, t * 0.15f, 0.033f * ease(clamp(t / 6)) * (1 - out)); }
        arrows(m, 0, G + 0.1f, 0, 0, 1, 0, R * e, t * 0.09f, 0.16f * (1 - out)); arrows(m, 0, G + 2.7f, 0, 0, 1, 0, R * 0.55f * e, -t * 0.12f, 0.1f * (1 - out)); burstCubes(m, 0, G + (own ? 3.6f : 1.0f), 0, t - 4, 26, 22, 0.24f, 0.3f, 9);
    }
    /** Guard: four cards wheel round him, turning gold to blue and back, inside two arrow rings. */
    private static void guard(MagicMesh m, float t, float dur) {
        float out = clamp((t - dur + 12) / 12), in = ease(clamp(t / 10)); boolean own = own(m, 0, 0); float R = own ? 2.3f : 1.1f;
        for (int i = 0; i < 6; i++) { float a = TAU * i / 6 + t * 0.07f, c = cos(a), s = sin(a); if (own && c > 0.85f) continue; card(m, c * R, G + (own ? 1.35f : 1.1f) + 0.12f * sin(t * 0.15f + i * 2), s * R, c, s, ease(clamp(((t + i * 9) % 40) / 10)) * PI, 0.032f * in * (1 - out), 0.9f); }
        arrows(m, 0, G + 0.12f, 0, 0, 1, 0, R * 1.15f * in, t * 0.09f, 0.09f * (1 - out)); arrows(m, 0, G + (own ? 2.2f : 2.05f), 0, 0, 1, 0, R * 0.8f * in, -t * 0.12f, 0.06f * (1 - out));
    }
    /** Place Swap: at each end, a person of one colour sinks into cubes and one of the other rises; arrows wheel; power under 1 marks the caster's end. */
    private static void placeSwap(MagicMesh m, float t, float dur, float p) {
        boolean gold = p < 1; float out = clamp((t - dur + 8) / 8), x = 0, z = 0; boolean close = far(m.eye(0), 0, m.eye(2)) < 1.6f;
        arrows(m, x, G + 0.08f, z, 0, 1, 0, 1.0f * ease(clamp(t / 5)), t * 0.35f, 0.1f * (1 - out)); if (!close) { float leave = clamp(t / 8), come = clamp((t - 7) / 9); man(m, gold, x, G + leave * 0.6f, z, -m.eye(0), -m.eye(2), 0.058f * (1 - leave), 0.9f, 0); man(m, !gold, x, G, z, -m.eye(0), -m.eye(2), 0.058f * come, 0.85f * (1 - out), 0); }
        burstCubes(m, x, 0, z, t - 1, 15, 16, 0.1f, 0.19f, gold ? 3 : 7); for (int k = 0; k < 2; k++) { n = 0; int c = m.some(18, 10); float up = ease(clamp((t - 2 - k * 3) / 10)); for (int i = 0; i <= c; i++) { float q = up * i / c, a = q * 7 + PI * k + t * 0.2f, rr = 0.75f - 0.25f * q; to(x + cos(a) * rr, G + 0.1f + 2.2f * q, z + sin(a) * rr, 0.09f * sin(PI * (0.06f + 0.88f * i / c)) * (1 - clamp((t - 18) / 8))); } if (up > 0.05f) { MAT = k * 2; rope(m, 2, t, 0, k, 0xFFFFFFFF, true); MAT = 0; } }
        flash(m, x, 0.1f, z, close ? 0 : 0.9f, t - 7, PALEG, gold ? GOLD : AZURE, 4);
    }
    /** Blink Switch: an empty gold frame where he goes, a blue one where he was, and the two trade. */
    private static void blink(MagicMesh m, float t, float dur, float len) {
        float out = clamp((t - dur + 6) / 6), L = Math.max(4, len); trade(m, 1.2f, -0.6f, 0, L, -0.6f, 0, t - 1, 10, 0.9f, 0.1f, t);
        frame(m, L, -0.6f, 0, ease(clamp(t / 5)) * (1 - out), GOLD, t); arrows(m, L, G + 0.06f, 0, 0, 1, 0, 0.85f * ease(clamp(t / 6)), t * 0.35f, 0.09f * (1 - out)); man(m, false, L, G + 0.02f, 0, -1, 0, 0.056f * (1 - clamp((t - 6) / 8)), 0.8f * (1 - out), 0); man(m, true, L, G, 0, -1, 0, 0.056f * clamp((t - 9) / 6), 0.85f * (1 - out), 0);
        arrows(m, 0, G + 0.06f, 0, 0, 1, 0, 1.6f * ease(clamp((t - 8) / 8)), -t * 0.3f, 0.08f * (1 - out)); burstCubes(m, L, -0.5f, 0, t - 9, 12, 10, 0.1f, 0.16f, 5);
    }
    private static void frame(MagicMesh m, float x, float y, float z, float s, int tone, float t) { if (s < 0.05f) return; for (int i = -1; i <= 1; i += 2) { for (int j = -1; j <= 1; j += 2) { block(m, x + i * 0.45f, y, z + j * 0.45f, 1, 0, 0, 0, 1, 0, 0.07f * s, 1.9f * s, 0.07f * s, OWN, OWN, tone); block(m, x + i * 0.45f, y + j * 0.95f * s, z, 1, 0, 0, 0, 1, 0, 0.07f * s, 0.07f * s, 0.9f, OWN, OWN, tone); block(m, x, y + j * 0.95f * s, z + i * 0.45f, 1, 0, 0, 0, 1, 0, 0.9f, 0.07f * s, 0.07f * s, OWN, OWN, tone); } } }
    /** Inversion Pulse: the ring comes IN: walls of gold and blue close on him, arrows pointing home. */
    private static void pulse(MagicMesh m, float t, float dur, float r) {
        float out = clamp((t - dur + 7) / 7), R = Math.max(3.2f, Math.min(4.5f, r)); boolean own = own(m, 0, 0);
        for (int k = 0; k < 3; k++) { float e = clamp((t - k * 5) / 14); if (e <= 0 || e >= 1) continue; float rr = mix(R * 1.15f, own ? 1.9f : 0.6f, e * e); shock(m, 0, 0, rr, 0.85f * sin(PI * clamp(e + 0.1f)), clamp((e - 0.7f) * 3.3f), t, k % 2 * 2, k + 1); }
        for (int i = 0; i < 8; i++) { float a = TAU * i / 8 + 0.2f, c = cos(a), s = sin(a), e = ease(clamp((t - 2 - (i % 2) * 3) / 16)); if (e <= 0) continue; float d = mix(R, own ? 1.9f : 0.9f, e); arc(m, c * R * 1.1f, G + 0.25f, s * R * 1.1f, c * d, G + 0.25f, s * d, 0, 0.7f, 0, 0, 1, 0.13f * (1 - out), i % 2 * 2, t, i); cube(m, c * d, G + 0.3f + 0.4f * sin(PI * e), s * d, 0.3f * (1 - out), t * 0.4f + i, i % 2 == 0 ? GOLD : AZURE); }
        arrows(m, 0, G + 0.08f, 0, 0, 1, 0, mix(R, 1.6f, ease(clamp(t / 18))), -t * 0.12f, 0.12f * (1 - out)); flash(m, 0, G + 1.0f, 0, own ? 0 : 1.2f, t - 16, PALEG, GOLD, 3);
    }
    /** Ailment Swap: the sickness leaves him as dark cubes and is in the foe; clean light comes back. */
    private static void ailment(MagicMesh m, float t, float dur, float len) {
        float out = clamp((t - dur + 6) / 6), L = Math.max(3, len); arrows(m, L, -0.1f, 0, 1, 0, 0, 0.8f * ease(clamp((t - 8) / 6)), t * 0.3f, 0.08f * (1 - out));
        for (int i = 0, c = m.some(18, 10); i < c; i++) { int kind = i % 3; int tone = kind == 0 ? 0xFF7A3AA8 : kind == 1 ? 0xFF4E9A2A : 0xFF5A6070; float q = clamp((t - 2 - i * 0.45f) / 12); if (q <= 0 || q >= 1) continue; float a = TAU * kind / 3 + q * 5; cube(m, mix(1.1f, L, q), mix(-0.6f, -0.1f, q) + sin(PI * q) * (0.5f + 0.35f * sin(a)), sin(PI * q) * (kind - 1) * 1.1f + 0.3f * cos(a), 0.15f, t * 0.4f + i, tone); }
        for (int k = 0; k < 2; k++) { float q = ease(clamp((t - 7 - k * 3) / 12)); arc(m, L, -0.1f, 0, 1.3f, -0.75f, 0.2f, 0, -0.3f, (k * 2 - 1) * 1.4f, clamp(q - 0.5f), q, 0.08f * (1 - out), k * 2, t, k); }
        burstCubes(m, L, -0.1f, 0, t - 14, 12, 10, 0.09f, 0.14f, 3); arrows(m, 0.1f, G + 0.08f, 0, 0, 1, 0, 1.7f * ease(clamp(t / 8)), -t * 0.25f, 0.07f * (1 - out));
    }
    /** Aggro Switch: a ring of red angry faces that each turn to the next one. */
    private static void aggro(MagicMesh m, float t, float dur, float r) {
        float out = clamp((t - dur + 7) / 7), R = Math.max(3.0f, Math.min(6f, r)), in = ease(clamp(t / 7)), turn = ease(clamp((t - 8) / 12)) * TAU / 6;
        for (int i = 0; i < 6; i++) { float a = TAU * i / 6 + turn, c = cos(a), s = sin(a), y = G + 1.5f + 0.1f * sin(t * 0.3f + i); place(m, ANGER, c * R * 0.85f, y, s * R * 0.85f, -s * cos(turn * 6), 0, c, 0, 1, 0, 0.033f * in * (1 - out), 0xFFFFFFFF);
            float b = a + TAU / 6, q = ease(clamp((t - 10 - i) / 8)); arc(m, c * R * 0.85f, y, s * R * 0.85f, cos(b) * R * 0.85f, y, sin(b) * R * 0.85f, (c + cos(b)) * 0.25f, 0.5f, (s + sin(b)) * 0.25f, clamp(q - 0.7f), q, 0.08f * (1 - out), i % 2 * 2, t, i); }
        arrows(m, 0, G + 0.08f, 0, 0, 1, 0, R * in, t * 0.14f, 0.11f * (1 - out));
    }
    private static void anger(MagicMesh m, float t, float dur) {
        float out = clamp((t - dur + 7) / 7), in = ease(clamp(t / 4)), ex = m.eye(0), ez = m.eye(2), l = 1 / Math.max(1e-4f, far(ex, 0, ez)); float fx = ex * l, fz = ez * l, shake = sin(t * 2.4f) * 0.05f * (1 - clamp(t / 16));
        place(m, ANGER, shake * fz, 1.55f + 0.1f * in, -shake * fx, fz, 0, -fx, 0, 1, 0, 0.038f * in * (1 - out), 0xFFFFFFFF); arrows(m, 0, 0.45f, 0, 0, 1, 0, 0.65f * in, t * 0.4f, 0.06f * (1 - out)); burstCubes(m, 0, 1.4f, 0, t - 1, 10, 8, 0.08f, 0.12f, 2);
    }
    /** Foe Swap: two places, a gold ring and a blue ring, and two figures that fly across to each other. */
    private static void foeSwap(MagicMesh m, float t, float dur, float r) {
        float out = clamp((t - dur + 7) / 7), in = ease(clamp(t / 5)); float ex = m.eye(2), ez = -m.eye(0), l = 1 / Math.max(1e-4f, far(ex, 0, ez)); ex *= l * 2.2f; ez *= l * 2.2f;
        for (int k = -1; k <= 1; k += 2) { arrows(m, k * ex, G + 0.08f, k * ez, 0, 1, 0, 0.9f * in, k * t * 0.3f, 0.09f * (1 - out)); float q = ease(clamp((t - 3) / 14)), x = mix(k * ex, -k * ex, q), z = mix(k * ez, -k * ez, q), b = sin(PI * q) * k; man(m, k < 0, x - ez * 0.4f * b, G + sin(PI * q) * (k < 0 ? 1.6f : 0.3f), z + ex * 0.4f * b, -k * ex, -k * ez, 0.052f, 0.85f * (1 - out) * in, 0); }
        trade(m, -ex, G + 0.9f, -ez, ex, G + 0.9f, ez, t - 2, 13, 1.1f, 0.11f, t); burstCubes(m, -ex, G + 0.9f, -ez, t - 16, 11, 9, 0.09f, 0.15f, 3); burstCubes(m, ex, G + 0.9f, ez, t - 16, 11, 9, 0.09f, 0.15f, 8);
    }
    private static void traded(MagicMesh m, float t, float dur) {
        float out = clamp((t - dur + 8) / 8); arrows(m, 0, 0.15f, 0, m.eye(0), 0, m.eye(2), 1.0f * ease(clamp(t / 5)), t * 0.35f, 0.09f * (1 - out)); for (int k = 0; k < 3; k++) { float a = t * 0.35f + TAU * k / 3; cube(m, cos(a) * 0.5f, 1.25f + 0.08f * sin(t * 0.4f + k), sin(a) * 0.5f, 0.16f * (1 - out), t * 0.3f, k % 2 == 0 ? GOLD : AZURE); } burstCubes(m, 0, 0.1f, 0, t, 13, 12, 0.1f, 0.15f, 4); flash(m, 0, 0.1f, 0, 0.8f, t, PALEG, GOLD, 2);
    }
    /** Up-Down Switch: the earth goes up and the sky comes down: grass blocks rise, sky blocks fall, past each other. */
    private static void upDown(MagicMesh m, float t, float dur, float r) {
        float out = clamp((t - dur + 9) / 9), in = ease(clamp(t / 6)), R = Math.max(2.6f, Math.min(4f, r * 0.8f)); boolean own = own(m, 0, 0);
        for (int i = 0; i < 8; i++) { float a = TAU * i / 8 + 0.35f, c = cos(a), s = sin(a), q = ease(clamp((t - 2 - (i % 3) * 2) / 18)); if (own && c > 0.8f) continue; float d = R * (i % 2 == 0 ? 1 : 0.68f), y = G + 3.3f * (i % 2 == 0 ? q : 1 - q); float x = c * d, z = s * d, size = 0.036f * in * (1 - out), roll = q * PI;
            BLOCKS.bend(1, 0, 0, 0); place(m, BLOCKS, x, y + (i % 2 == 0 ? 0.3f : 0.2f), z, cos(roll), sin(roll), 0, -sin(roll), cos(roll), 0, size, 0xFFFFFFFF); PaintFigure.rest();
            arc(m, x, G + 3.3f * (i % 2), z, x, y, z, c * 0.12f, 0, s * 0.12f, 0, 1, 0.09f * (1 - out) * sin(PI * clamp(q)), i % 2 * 2, t, i); }
        arrows(m, 0, G + 0.08f, 0, 0, 1, 0, R * 1.1f * in, t * 0.1f, 0.12f * (1 - out)); arrows(m, 0, G + 3.7f, 0, 0, 1, 0, R * 0.8f * in, -t * 0.1f, 0.09f * (1 - out));
        float ex = m.eye(2), ez = -m.eye(0), l = 1 / Math.max(1e-4f, far(ex, 0, ez)); arrows(m, 0, G + 1.8f, 0, ex * l, 0, ez * l, own ? 0 : 1.6f * in, t * 0.22f, 0.11f * (1 - out));
    }
    /** Tangle Field: left is right: two serpentine lines cross and cross again over the field, and pulse to the middle. */
    private static void tangle(MagicMesh m, float t, float dur, float r) {
        float out = clamp((t - dur + 10) / 10), in = ease(clamp(t / 9)), R = Math.max(2.6f, Math.min(5f, r * 0.85f));
        for (int i = 0; i < 6; i++) { float a = TAU * i / 6; n = 0; int c = m.some(14, 8); for (int j = 0; j <= c; j++) { float q = j / (float) c * in, d = R * (1 - q), w = sin(q * 9 - t * 0.25f + i * PI) * 0.55f * sin(PI * q); to(cos(a) * d - sin(a) * w, G + 0.12f + 0.25f * sin(PI * q), sin(a) * d + cos(a) * w, 0.1f * (1 - out) * (1 - 0.5f * q)); } MAT = i % 2 * 2; rope(m, 2, t, 0.2f, i, 0xFFFFFFFF, true); MAT = 0; }
        for (int k = 0; k < 3; k++) { float e = (t + k * 7) % 21 / 21f; arrows(m, 0, G + 0.1f, 0, 0, 1, 0, R * (1 - e * 0.8f) * in, (k % 2 * 2 - 1) * t * 0.1f + k, 0.07f * sin(PI * e) * (1 - out)); }
        for (int i = 0; i < 4; i++) { float a = PI / 2 * i + PI / 4, x = cos(a) * R * 0.75f, z = sin(a) * R * 0.75f; crate(m, x, G + 0.9f + 0.3f * sin(t * 0.2f + i * 2), z, t * 0.12f * (i % 2 * 2 - 1), sin(t * 0.17f + i) * 0.5f, 0.02f * in * (1 - out)); }
    }
    /** Shuffling Barrage: five cards fly out, crossing each other's lanes. */
    private static void barrage(MagicMesh m, float t, float dur, float len) {
        float out = clamp((t - dur + 4) / 4), L = Math.max(4, len); if (out >= 1) return; arrows(m, 1.3f, HY, HZ, 1, 0, 0, 0.3f * ease(clamp(t / 4)), t * 0.5f, 0.035f * (1 - clamp((t - 8) / 6)));
        for (int i = 0; i < 5; i++) { float f = clamp((t - 1 - i * 1.4f) / Math.max(4, dur * 0.55f)); if (f <= 0) continue; float lane = (i - 2) * 0.55f, swap = sin(f * PI * 2) * (i % 2 == 0 ? 0.6f : -0.6f), x = mix(1.3f, L, f), y = mix(HY, -0.1f, f) + sin(PI * f) * (0.15f + 0.2f * (i % 3)), z = mix(HZ, 0, f) + sin(PI * f) * (lane + swap * 0.5f); card(m, x, y, z, -1, 0, f * PI * 3 + i, (0.008f + 0.018f * clamp(f * 2.5f)) * (1 - out), 1);
            n = 0; int c = m.some(10, 6); for (int j = 0; j <= c; j++) { float q = Math.max(0, f - 0.25f) + Math.min(f, 0.25f) * j / c, sw = sin(q * PI * 2) * (i % 2 == 0 ? 0.6f : -0.6f); to(mix(1.3f, L, q), mix(HY, -0.1f, q) + sin(PI * q) * (0.15f + 0.2f * (i % 3)), mix(HZ, 0, q) + sin(PI * q) * (lane + sw * 0.5f), 0.055f * j / c * (1 - out)); } MAT = i % 2 * 2; rope(m, 2, t, 0, i, 0xFFFFFFFF, true); MAT = 0; }
    }
    private static void dragged(MagicMesh m, float t, float dur) {
        float out = clamp((t - dur + 5) / 5), ex = m.eye(0), ez = m.eye(2), l = 1 / Math.max(1e-4f, far(ex, 0, ez)); ex *= l; ez *= l; flash(m, 0, 0.1f, 0, 0.7f, t, PALEG, GOLD, 5);
        for (int k = 0; k < 3; k++) { float q = ease(clamp((t - k * 2) / 8)); arc(m, 0, -0.4f + 0.45f * k, 0, ex * 1.8f, -0.4f + 0.45f * k, ez * 1.8f, 0, 0, 0, clamp(q - 0.6f), q, 0.09f * (1 - out), k % 2 * 2, t, k); }
        card(m, ex * 0.4f, 0.25f, ez * 0.4f, ex, ez, t * 0.5f, 0.03f * (1 - clamp((t - 6) / 8)), 1); burstCubes(m, 0, 0.1f, 0, t, 11, 9, 0.11f, 0.14f, 6);
    }
    /** Grand Reversal: a wheel of eight places: every figure is carried one place on, high over each other. */
    private static void reversal(MagicMesh m, float t, float dur, float r) {
        float out = clamp((t - dur + 12) / 12), in = ease(clamp(t / 10)), R = Math.max(4f, Math.min(7f, r * 0.85f)), q = ease(clamp((t - 12) / 24)); boolean own = own(m, 0, 0);
        for (int i = 0; i < 8; i++) { float a = TAU * i / 8 + 0.39f, b = a + TAU / 8 * q, lift = sin(PI * q) * (i % 2 == 0 ? 2.2f : 0.6f), x = cos(b) * R, z = sin(b) * R; arrows(m, cos(a) * R, G + 0.08f, sin(a) * R, 0, 1, 0, 0.75f * in, t * 0.2f + i, 0.07f * (1 - out)); man(m, i % 2 == 0, x, G + lift, z, -x, -z, 0.055f * in, 0.85f * (1 - out), 0);
            if (q > 0 && q < 1) { n = 0; for (int j = 0; j <= 8; j++) { float s = Math.max(0, q - 0.6f) + Math.min(q, 0.6f) * j / 8, sa = a + TAU / 8 * s; to(cos(sa) * R, G + 1.0f + sin(PI * s) * (i % 2 == 0 ? 2.2f : 0.6f), sin(sa) * R, 0.1f * j / 8 * (1 - out)); } MAT = i % 2 * 2; rope(m, 2, t, 0, i, 0xFFFFFFFF, true); MAT = 0; } }
        arrows(m, 0, G + 0.1f, 0, 0, 1, 0, R * 0.62f * in, t * 0.1f, 0.14f * (1 - out)); arrows(m, 0, G + 3.6f, 0, 0, 1, 0, (own ? 2.4f : 1.8f) * in, -t * 0.16f, 0.1f * (1 - out));
    }
    private static void moved(MagicMesh m, float t, float dur) {
        float out = clamp((t - dur + 8) / 8), in = ease(clamp(t / 4)); arrows(m, 0, -0.85f, 0, 0, 1, 0, 0.9f * in, t * 0.35f, 0.08f * (1 - out)); arrows(m, 0, 0.1f, 0, m.eye(0), 0, m.eye(2), 0.75f * in, -t * 0.3f, 0.07f * (1 - clamp((t - 12) / 10))); burstCubes(m, 0, 0.1f, 0, t, 14, 12, 0.1f, 0.16f, 8); flash(m, 0, 0.1f, 0, 0.8f, t, PALEG, AZURE, 6);
        for (int k = 0; k < 3; k++) { float a = -t * 0.3f + TAU * k / 3; cube(m, cos(a) * 0.55f, 1.2f, sin(a) * 0.55f, 0.15f * (1 - out), t * 0.3f, k % 2 == 0 ? GOLD : AZURE); }
    }
    /** Total Swap: 0-30 the board lays itself; 30-96 cards and crates rise on two great rings; 100-130 all stops; 130 the whole world turns over; 180 it comes apart. */
    private static void totalSwap(MagicMesh m, float t, float dur, float r) {
        float after = t - 130, end = clamp((t - dur + 30) / 26), tm = t < 100 ? t : t < 130 ? 100 : t - 30; boolean lo = m.detail() < 0.6f, own = own(m, 0, 0); float R = Math.max(6f, r * 0.5f), turn = after < 0 ? 0 : ease(clamp(after / 16)) * PI;
        for (int i = 0; i < 12; i++) { float a = TAU * i / 12 + tm * 0.008f, q = ease(clamp((t - i * 1.5f) / 14)); boolean gold = i % 2 == 0 ^ turn > PI / 2; block(m, cos(a) * R, G + 0.06f + sin(turn) * 2.2f * (i % 2 + 1) / 2, sin(a) * R, cos(turn), sin(turn), 0, -sin(turn), cos(turn), 0, 1.5f * q * (1 - end), 0.09f, 1.5f * q * (1 - end), OWN, OWN, gold ? GOLD : AZURE); }
        arrows(m, 0, G + 0.15f, 0, 0, 1, 0, R * 1.22f * ease(clamp(t / 30)), tm * 0.02f, (own ? 0.1f : 0.2f) * (1 - end)); arrows(m, 0, G + 0.2f, 0, 0, 1, 0, R * 0.6f * ease(clamp((t - 10) / 24)), -tm * 0.03f, 0.13f * (1 - end));
        int c = lo ? 6 : 8; for (int i = 0; i < c; i++) { float up = ease(clamp((t - 30 - i * 6) / 24)); if (up <= 0 || end >= 1) continue; float a = TAU * i / c + tm * 0.018f + turn, y = G + 0.6f + up * (2.2f + 1.6f * (i % 2)), d = R * (after > 2 && after < 22 ? mix(1, i % 2 == 0 ? 0.35f : 1.5f, sin(PI * clamp((after - 2) / 20))) : 1) * 0.82f, x = cos(a) * d, z = sin(a) * d;
            if (i % 2 == 0) card(m, x, y, z, -x, -z, tm * 0.06f + i + turn, 0.065f * (1 - end), 1); else crate(m, x, y, z, tm * 0.04f + i, turn, 0.07f * (1 - end));
            arc(m, x, G + 0.1f, z, x, y - 0.6f, z, -sin(a) * 0.4f, 0, cos(a) * 0.4f, 0, 1, 0.09f * (1 - end) * up, i % 2 * 2, tm, i);
            float g2 = a + TAU / c; man(m, i % 2 == 1, cos(g2 + turn) * R * 0.55f, G + sin(turn) * (i % 2 == 0 ? 3f : 1f), sin(g2 + turn) * R * 0.55f, -cos(g2), -sin(g2), 0.062f * clamp((t - 44) / 10) * (i < 6 ? 1 : 0), 0.8f * (1 - end), 0); }
        float ex = m.eye(2), ez = -m.eye(0), l = 1 / Math.max(1e-4f, far(ex, 0, ez)); arrows(m, 0, G + 6.2f, 0, ex * l, 0, ez * l, (own ? 2.0f : 3.0f) * ease(clamp((t - 60) / 30)), tm * 0.05f + turn * 2, 0.25f * (1 - end));
        if (after >= 0) { flash(m, 0, G + (own ? 4.2f : 2), 0, own ? 2 : 4.5f, after - 4, PALEG, GOLD, 5); for (int k = 0; k < 2; k++) { float e = after - 6 - 14 * k; if (e < 0) continue; float q = ease(clamp(e / 16)); shock(m, 0, 0, 0.8f + r * q, (1.8f - 0.5f * k) * sin(PI * clamp(q + 0.08f)), clamp((q - 0.68f) * 3.2f), t, k * 2, k); } burstCubes(m, 0, G + (own ? 4.6f : 2), 0, after - 8, 34, lo ? 14 : 22, 0.3f, 0.45f, 7); }
    }
}
