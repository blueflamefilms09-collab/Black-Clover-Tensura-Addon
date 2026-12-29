package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Copy Magic: whatever is copied is printed out of the grimoire, in pale paper and dark ink, with a second, fainter print of itself lagging behind. */
final class CopySpells extends MagicArt {
    private static final String[] PAGES = {"echo_bolt", "copy", "mimic_volley", "reflection_double", "borrowed_strike", "echo_step", "touch_and_learn", "returned_blow", "delayed_echo", "mimic_fan", "imitated_fetters", "copycat_pounce", "hall_of_echoes", "chorus_of_copies", "perfect_reproduction", "ultimate_copy"};
    private static final int BOLT = 0, COPY = 1, VOLLEY = 2, DOUBLE = 3, STRIKE = 4, STEP = 5, TOUCH = 6, BLOW = 7, DELAYED = 8, FAN = 9, FETTERS = 10, POUNCE = 11, HALL = 12, CHORUS = 13, PERFECT = 14, ULTIMATE = 15;
    @Override String[] pages() { return PAGES; }
    private static final float HX = 0.70f, HY = -0.34f, HZ = 0.36f;
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        clear(); G = -1.55f; switch (spell) {
            case BOLT -> bolt(m, t, dur, len); case VOLLEY -> volley(m, t, dur, len); case STRIKE -> strike(m, t, dur, len); case STEP -> { G = -0.98f; int q = m.quads(); step(m, t, dur, len); OwnEye.ahead(m, q, len, 1.8f); } case DELAYED -> punch(m, t, dur, len); case FAN -> fan(m, t, dur, len); case FETTERS -> fetters(m, t, dur, len); case POUNCE -> pounce(m, t, dur, len); default -> { return false; }
        } return true;
    }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        clear(); G = 0.03f; switch (spell) { case TOUCH -> touch(m, t, dur, r); case DELAYED -> again(m, t, dur, r); case HALL -> hall(m, t, dur, r); case CHORUS -> chorus(m, t, dur, r); case PERFECT -> perfect(m, t, dur, r); case ULTIMATE -> mirrorOfAll(m, t, dur, r); default -> { return false; } } return true;
    }
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        clear(); G = -0.95f; switch (spell) { case COPY -> copying(m, t, dur, p); case VOLLEY -> stuck(m, t, dur, p); case DOUBLE -> printed(m, t, dur, p); case BLOW -> returned(m, t, dur, p); default -> { return false; } } return true;
    }
    @Override float blow(int spell, float dur) { return spell == ULTIMATE && dur > 180 ? 130 : -1; }

    // ------------------------------------------------------------------ the kit of this magic
    static final int WHITE = 0xFFFFFFFF, INK = 0xFF0B0A10, DUST = 0xFF8E7F70, MUD = 0xFF5A4238;
    static final float TAU = 6.2832f, PI = 3.1416f;
    static final int KIT = picture("magic_kit_copy");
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
    private static final PaintFigure DBL = figure("copy_double"), SWORD = figure("copy_sword"), ARROW = figure("copy_arrow"), FIST = figure("copy_fist"), HAND = figure("copy_hand"), BOOK = figure("copy_book");
    private static PaintFigure figure(String name) { return new PaintFigure(name, KIT); }
    private static void clear() { n = 0; g = 0; TEAR = 0; HAIR = 0.72f; MAT = 0; PaintFigure.rest(); }
    private static final int PAPER = 0xFFE4EAFC, DEEP = 0xFF342E86, BLUE = 0xFF5C9CFF, PALE = 0xFFC0E4FF, NIGHT = 0xFF171440;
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
            for (int c = 0; c < cols; c++) { float q = torn(ring ? c % (cols - 1) : c, salt), k = w * (1 - 0.6f * clamp(q)), dx = GX[e + c] - GX[f + c], dy = GY[e + c] - GY[f + c], dz = GZ[e + c] - GZ[f + c], l = far(dx, dy, dz); l = l < 1e-3f ? 0 : k / l; int col = alpha(DEEP, clamp((1.6f - q) / 0.6f) * (tone >>> 24) / 255f); m.node(GX[e + c], GY[e + c], GZ[e + c], WU, WV, col); m.node(GX[e + c] + dx * l, GY[e + c] + dy * l, GZ[e + c] + dz * l, WU, WV, col); } m.net(KIT, false, 2); }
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
    // ------------------------------------------------------------------ writing, printing, and the copy that lags behind
    /** One letter of the copied writing: two or three strokes, facing the viewer. */
    private static void letter(MagicMesh m, float x, float y, float z, float s, int i, int tone) {
        s *= 1.8f; if (s < 0.02f) return; float ex = m.eye(0) - x, ez = m.eye(2) - z, l = 1 / Math.max(1e-4f, far(ex, 0, ez)), ax = ez * l, az = -ex * l;
        for (int k = 0, c = 2 + i % 2; k < c; k++) { float u = (rnd(i, k) - 0.5f) * 1.4f, v = (rnd(i, k + 4) - 0.5f) * 1.4f, du = k == 0 ? 0 : (rnd(i, k + 8) - 0.3f) * 1.4f, dv = k == 0 ? 1.5f : (k == 1 ? 0 : -1.0f); if (k == 0) u = -0.3f; dash(m, x + ax * u * s, y + v * s - (k == 0 ? 0.6f * s : 0), z + az * u * s, ax * du * s, dv * s, az * du * s, 0.20f * s, DEEP, tone); }
    }
    /** Letters streaming from a to b in a loose spiral; {@code from..to} of the way are filled. */
    private static void script(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float t, float from, float to, float rad, float s, int many, int salt) {
        if (to - from < 0.02f) return; for (int i = 0, k = m.some(many, many / 2); i < k; i++) { float q = (t * 0.045f + i / (float) k) % 1; if (q < from || q > to) continue; float a = TAU * rnd(i, salt) + q * 8, r = rad * sin(PI * q); letter(m, mix(x0, x1, q), mix(y0, y1, q) + cos(a) * r, mix(z0, z1, q) + sin(a) * r, s * (0.7f + 0.6f * rnd(i, salt + 1)), i + salt, i % 3 == 0 ? PALE : BLUE); }
    }
    /** The bright line that prints a shape out of nothing, at height y, half-width w. */
    private static void scan(MagicMesh m, float x, float y, float z, float w, float wide) { if (wide < 0.004f) return; n = 0; for (int i = 0; i <= 16; i++) { float a = TAU * (i % 16) / 16; to(x + cos(a) * w, y, z + sin(a) * w, wide * 0.7f); } rope(m, 2, 0, 0, 1, WHITE, true); MAT = 0; }
    /** A double of the caster printed at (x, feet y, z), looking along (fx, fz), {@code grown} 0..1 from the feet up; arms swung by {@code arm} degrees. */
    private static void printDouble(MagicMesh m, float x, float y, float z, float fx, float fz, float grown, float arm, float s, int tone) {
        if (grown <= 0.02f || s < 0.003f) return; float l = 1 / Math.max(1e-4f, far(fx, 0, fz)); fx *= l; fz *= l; DBL.bend(2, -arm, 0, 4); DBL.bend(3, -arm * 0.35f, 0, -4); float up = Math.min(1, grown); place(m, DBL, x, y, z, fz, 0, -fx, 0, up, 0, s, tone); PaintFigure.rest();
        if (grown < 1) scan(m, x, y + 32 * s * up, z, 9 * s, 0.028f);
    }
    /** The lagging second print of a figure: paler, see-through. */
    private static void lag(MagicMesh m, PaintFigure f, float x, float y, float z, float dx, float dy, float dz, float roll, float size, float a) { if (size > 0.003f && a > 0.04f) aim(m, f, x, y, z, dx, dy, dz, roll, size, alpha(PALE, a)); }
    private static void fig(MagicMesh m, PaintFigure f, float x, float y, float z, float dx, float dy, float dz, float roll, float size) { if (size > 0.003f) aim(m, f, x, y, z, dx, dy, dz, roll, size, WHITE); }
    /** The open grimoire, lying, its halves up by {@code open} degrees and one page turning with t. */
    private static void book(MagicMesh m, float x, float y, float z, float fx, float fz, float s, float t, float open) {
        if (s < 0.003f) return; float l = 1 / Math.max(1e-4f, far(fx, 0, fz)); fx *= l; fz *= l; BOOK.bend(1, 0, 0, open); BOOK.bend(2, 0, 0, -open); BOOK.bend(3, 0, 0, open + (180 - 2 * open) * smooth((t % 14) / 14f)); place(m, BOOK, x, y, z, fz, 0, -fx, 0, 1, 0, s, WHITE); PaintFigure.rest();
    }
    /** A flat torn-off page fluttering. */
    private static void leaf(MagicMesh m, float x, float y, float z, float a, float b, float s, int tone) {
        if (s < 0.02f) return; float ux = cos(a) * s, uz = sin(a) * s, vx = -sin(a) * cos(b) * s * 1.3f, vy = sin(b) * s * 1.3f, vz = cos(a) * cos(b) * s * 1.3f;
        for (int j = 0; j < 2; j++) for (int i = 0; i < 2; i++) { float p = i - 0.5f, q = j - 0.5f; m.node(x + ux * p + vx * q, Math.max(G - 0.02f, y + vy * q), z + uz * p + vz * q, (98 + 28 * i) / 512f, (290 + 28 * j) / 512f, tone); } m.net(KIT, false, 2);
    }
    private static void leaves(MagicMesh m, float x, float y, float z, float t, int many, float spread, float up, float size, float life, int salt) {
        if (t < 0 || t >= life) return; for (int i = 0, k = m.some(many, many / 2); i < k; i++) { float a = TAU * rnd(i, salt), v = spread * (0.4f + 0.6f * rnd(i, salt + 1)) * ease(clamp(t / 10)), h = y + up * (0.2f + rnd(i, salt + 2)) * ease(clamp(t / 7)) - 0.0035f * t * t; leaf(m, x + cos(a) * v, h, z + sin(a) * v, a + t * 0.15f * (i % 2 * 2 - 1), t * 0.3f + i, size * (1 - clamp((t - life * 0.6f) / (life * 0.4f))), i % 3 == 0 ? PALE : WHITE); }
    }
    /** A liquid stroke of ink or paper along a bowed way, from a to b of it. */
    private static void stroke(MagicMesh m, float sx, float sy, float sz, float ex, float ey, float ez, float oy, float oz, float a, float b, float w, float t, int mat, int salt) {
        if (b - a < 0.02f || w < 0.004f) return; n = 0; int c = m.some(18, 12); for (int i = 0; i <= c; i++) { float f = mix(a, b, i / (float) c), h = 4 * f * (1 - f), s = i / (float) c; to(mix(sx, ex, f), mix(sy, ey, f) + oy * h, mix(sz, ez, f) + oz * h, w * (i == c ? 0.2f : (0.15f + 0.85f * s) * (1 + 0.16f * sin(f * 24 - t * 1.5f + salt)))); } MAT = mat; rope(m, 3, t, 0.6f, salt, WHITE, true); MAT = 0;
    }
    private static void shock(MagicMesh m, float x, float z, float R, float h, float tear, float ph, int salt, int mat) { if (tear >= 1 || h <= 0.02f) return; TEAR = tear; MAT = 2; h *= own(m, x, z) ? 0.5f : 1; crest(m, x, z, R, h, 9, 0.25f, ph, salt); TEAR = 0; MAT = 0; }
    private static void stamp(MagicMesh m, float x, float y, float z, float r, float e) { flash(m, x, y, z, r, e, WHITE, BLUE, 3); leaves(m, x, y, z, e, 7, r * 1.1f, r * 0.7f, 0.16f, 16, 5); sparks(m, x, y, z, 0, 0.4f, 0, e, 8, 8, 0.16f, 0.8f, 3); }

    // ------------------------------------------------------------------ the pages
    /** Echo Bolt: the copied arrow flies, and two fainter prints of it come after. */
    private static void bolt(MagicMesh m, float t, float dur, float len) {
        float fly = Math.min(11, 3 + len * 0.3f), grow = ease(clamp(t / 2)); if (t < 5) book(m, HX + 0.05f, HY - 0.16f, HZ + 0.05f, 1, 0, 0.014f * (1 - clamp((t - 3) / 2)), t * 2, 25);
        for (int i = 2; i >= 0; i--) { float f = clamp((t - 1 - i * 2.6f) / fly); if (t < i * 2.6f || f >= 1) continue; float x = HX + 0.4f + (len - HX - 0.4f) * f, y = mix(HY, 0, clamp(f * 2.5f)), z = mix(HZ, 0, clamp(f * 2.5f));
            if (i == 0) fig(m, ARROW, x, y, z, 1, 0, 0, t * 0.5f, 0.08f * grow); else lag(m, ARROW, x, y, z, 1, 0, 0, t * 0.5f, 0.08f * grow, 0.75f - 0.25f * i); stroke(m, HX, HY, HZ, len, 0, 0, 0, 0, Math.max(0, f - 0.28f), Math.max(0, f - 0.04f), 0.09f - 0.02f * i, t, i == 0 ? 2 : 0, i); }
        float gone = clamp((t - 8) / (dur - 9)); script(m, HX, HY, HZ, len, 0, 0, t, gone, clamp(t / fly), 0.35f, 0.075f, 14, 3); if (t > fly) stamp(m, len - 0.3f, 0, 0, 0.6f, t - fly);
    }
    /** Copy: the grimoire opens before him and the foe's spell is drawn into it as writing; the page turns, and the copy stands over it. */
    private static void copying(MagicMesh m, float t, float dur, float p) {
        float in = ease(clamp(t / 5)), out = clamp((t - dur + 9) / 9), done = ease(clamp((t - 18) / 6)); book(m, 0.1f, -0.25f, 0, -1, 0, 0.065f * in * (1 - out), t, 22);
        script(m, 4.2f, 0.5f, 0, 0.1f, -0.15f, 0, t * 1.4f, clamp((t - 16) / 10), clamp(t / 8), 0.8f, 0.13f, 26, 7); script(m, 2.5f, 1.6f, -1.2f, 0.1f, -0.15f, 0, t * 1.2f, clamp((t - 14) / 10), clamp((t - 3) / 8), 0.4f, 0.10f, 10, 17);
        if (done > 0 && out < 1) { for (int i = 0; i < 3; i++) { float a = TAU * i / 3 + t * 0.14f; fig(m, i == 0 ? SWORD : i == 1 ? ARROW : FIST, 0.1f + 0.55f * cos(a) * done, 0.55f + 0.08f * sin(a * 2), 0.75f * sin(a) * done, 0.1f, 1, 0.1f, t * 0.1f, (i == 2 ? 0.024f : 0.020f) * done * (1 - out)); } }
        stamp(m, 0.1f, 0.15f, 0, 0.9f, t - 18); if (!own(m, 0, 0)) scan(m, 0.1f, -0.5f + ((t * 0.05f) % 1) * 1.6f, 0, 0.75f, 0.022f * in * (1 - out));
    }
    /** Mimic Volley: the page fires copies, each on its own curve. */
    private static void volley(MagicMesh m, float t, float dur, float len) {
        float fly = Math.min(12, 4 + len * 0.4f); book(m, HX + 0.2f, HY - 0.25f, HZ + 0.1f, 1, 0, 0.018f * ease(clamp(t / 2)) * (1 - clamp((t - 7) / 4)), t * 3, 20);
        for (int i = 0; i < 6; i++) { float f = clamp((t - 0.8f * i) / fly); if (f <= 0 || f >= 1) continue; float a = TAU * i / 6 + 0.5f, R = 0.9f + 0.5f * (i % 3), env = sin(PI * f), x = HX + (len - HX - 0.4f) * f, y = mix(HY, 0, f) + env * R * (0.6f * sin(a) + 0.35f), z = mix(HZ, 0, f) + env * R * cos(a) * 1.2f, dy = PI * cos(PI * f) * R * (0.6f * sin(a) + 0.35f) / len, dz = PI * cos(PI * f) * R * cos(a) * 1.2f / len;
            if (i % 2 == 0) fig(m, ARROW, x, y, z, 1, dy, dz, t * 0.6f + i, 0.062f); else lag(m, ARROW, x, y, z, 1, dy, dz, t * 0.6f + i, 0.062f, 0.75f);
            n = 0; int c = m.some(12, 8); for (int j = 0; j <= c; j++) { float q = mix(Math.max(0, f - 0.35f), f, j / (float) c), e = sin(PI * q); to(HX + (len - HX - 0.4f) * q - 0.3f, mix(HY, 0, q) + e * R * (0.6f * sin(a) + 0.35f), mix(HZ, 0, q) + e * R * cos(a) * 1.2f, 0.08f * j / c); } MAT = i % 2 == 0 ? 2 : 0; rope(m, 2, t, 1, i, WHITE, true); MAT = 0; }
    }
    private static void stuck(MagicMesh m, float t, float dur, float p) {
        float k = Math.min(1.5f, Math.max(0.7f, p)), out = clamp((t - dur + 6) / 6); for (int i = 0; i < 7; i++) { float a = TAU * i / 7, e = ease(clamp((t - i * 0.5f) / 2.5f)), d = 0.65f + 2.2f * (1 - e), dy = 0.35f * sin(a * 2.3f) + 0.15f; if (e > 0 && out < 1) fig(m, ARROW, cos(a) * d * k, dy * d, sin(a) * d * k, -cos(a), -dy, -sin(a), i, 0.034f * k * (1 - out)); }
        stamp(m, 0, 0.1f, 0, 1.1f * k, t - 2); shock(m, 0, 0, 0.4f + 0.12f * t, 0.3f * (1 - t / 14), clamp((t - 7) / 7), t, 2, 0);
    }
    /** Reflection Double: a copy of the caster prints itself from the ground, mimes a cast, then falls apart into pages. */
    private static void printed(MagicMesh m, float t, float dur, float p) {
        float grown = ease(clamp(t / 12)), end = t - dur + 14, mime = sin(clamp((t - 14) / 8) * PI * 0.5f) * (80 + 8 * sin(t * 0.35f)); float s = 0.056f;
        if (end < 3) { printDouble(m, 0, G, 0, -1, 0, grown, mime, s, WHITE); if (t > 12) printDouble(m, 0.22f + 0.05f * sin(t * 0.2f), G, 0.28f * sin(t * 0.13f), -1, 0, 1, mime * 0.9f, s, alpha(PALE, 0.35f)); }
        for (int i = 0; i < 2; i++) scan(m, 0, G + 0.05f + 0.04f * i, 0, 0.75f + 0.35f * i + 0.1f * sin(t * 0.2f), 0.03f * grown * (1 - clamp(end / 8)));
        script(m, 0, G, 0, 0, G + 2.4f, 0, t, clamp((t - 14) / 8), clamp(t / 6), 0.8f, 0.09f, 14, 5); leaves(m, 0, 0, 0, end, 16, 1.4f, 1.3f, 0.26f, 14, 9); if (end > 0) flash(m, 0, 0.1f, 0, 1.3f, end, WHITE, BLUE, 3);
    }
    /** Borrowed Strike: a great printed blade sweeps across in front, its own second print a beat behind. */
    private static void strike(MagicMesh m, float t, float dur, float len) {
        float R = Math.max(2.2f, Math.min(4.2f, len)), go = smooth(clamp((t - 2) / 6)), out = clamp((t - dur + 6) / 6), a = -1.25f + 2.5f * go;
        for (int i = 2; i >= 0; i--) { float b = a - 0.34f * i * (1 - clamp((t - 9) / 4)); float x = cos(b) * (R * 0.55f), z = sin(b) * (R * 0.55f), y = -0.55f - 0.12f * sin(b * 1.2f); if (out >= 1 || t < i) continue; if (i == 0) fig(m, SWORD, x, y, z, cos(b), 0.04f, sin(b), 0, 0.085f * ease(clamp(t / 2)) * (1 - out)); else lag(m, SWORD, x, y, z, cos(b), 0.04f, sin(b), 0, 0.085f, (0.6f - 0.22f * i) * (1 - out)); }
        float tail = Math.max(-1.25f, a - 2.0f + 2.0f * clamp((t - 8) / 8)); if (a - tail > 0.1f) { for (int k = 0; k < 2; k++) { n = 0; int c = m.some(20, 14); for (int i = 0; i <= c; i++) { float q = i / (float) c, b = mix(tail, a, q); to(cos(b) * (R - 0.45f * k), -0.58f - 0.12f * sin(b * 1.2f), sin(b) * (R - 0.45f * k), (0.14f - 0.08f * k) * q); } MAT = k == 0 ? 0 : 2; rope(m, 3, t, 0.4f, k, WHITE, true); MAT = 0; } }
        script(m, cos(-1.2f) * R, -0.5f, sin(-1.2f) * R, cos(1.2f) * R, -0.5f, sin(1.2f) * R, t * 2, clamp((t - 9) / 6), go, 0.3f, 0.08f, 12, 3); if (t > 5) stamp(m, R * 0.95f, -0.6f, 0, 0.55f, t - 5);
    }
    /** Echo Step: he goes; three prints of him stay along the way, one after another turning to pages. */
    private static void step(MagicMesh m, float t, float dur, float len) {
        float L = Math.max(4, len); boolean me = OwnEye.arrived(m, len); for (int i = 0; i < 3; i++) { float x = 0.3f + L * i / 3.2f, born = i * 1.6f, end = t - (15 + i * 6), z = me ? (i % 2 == 0 ? 1.5f : -1.5f) : i == 0 ? 0.55f : (i % 2 == 0 ? 0.25f : -0.25f); if (t < born) continue; if (end < 0) { printDouble(m, x, G, z, 1, 0, ease(clamp((t - born) / 4)), 20 + 30 * i, 0.052f, i == 0 ? WHITE : alpha(PALE, 0.85f - 0.2f * i)); scan(m, x, G + 0.05f, z, 0.6f, 0.025f); } else leaves(m, x, -0.6f, z, end, 9, 0.9f, 1.0f, 0.22f, 13, 4 + i); }
        float f = ease(clamp(t / 6)), gone = clamp((t - 6) / 14); for (int k = 0; k < 3; k++) stroke(m, 0.3f, -0.45f - 0.3f * k, (k - 1) * 0.55f, L, -0.45f - 0.3f * k, (k - 1) * 0.3f, 0, 0, gone * f, f, 0.055f, t, k == 1 ? 2 : 0, k);
        script(m, 0, G + 0.2f, 0, L, G + 0.6f, 0, t, gone, f, 0.5f, 0.09f, 16, 6); stamp(m, L, -0.6f, 0, 0.9f, t - 6);
    }
    /** Touch and Learn: open printed hands reach in from a ring and each takes a little writing home. */
    private static void touch(MagicMesh m, float t, float dur, float r) {
        float reach = sin(PI * clamp((t - 2) / 16)), out = clamp((t - dur + 8) / 8), R = Math.max(2.0f, r); for (int i = 0; i < 6; i++) { float a = TAU * (i + 0.5f) / 6, d = mix(own(m, 0, 0) ? 1.9f : 0.8f, own(m, 0, 0) ? R + 0.8f : R, reach), in = ease(clamp((t - i * 0.5f) / 4)); float c = cos(a), s = sin(a); if (in <= 0 || out >= 1) continue; HAND.bend(1, -25 * clamp((t - 10) / 4), 0, 0); fig(m, HAND, c * d, G + 1.25f, s * d, c, 0.05f, s, 0, 0.052f * in * (1 - out)); PaintFigure.rest(); lag(m, HAND, c * (d - 0.45f), G + 1.2f, s * (d - 0.45f), c, 0.05f, s, 0, 0.05f * in, 0.3f * (1 - out));
            stroke(m, c * (own(m, 0, 0) ? 1.9f : 0.3f), G + 0.9f, s * (own(m, 0, 0) ? 1.9f : 0.3f), c * (own(m, 0, 0) ? d : d - 0.5f), G + 1.25f, s * (own(m, 0, 0) ? d : d - 0.5f), 0.25f, 0, 0, clamp(t / 5) * (1 - out), 0.06f, t, i % 2 * 2, i);
            script(m, c * R, G + 0.9f, s * R, 0, G + 0.7f, 0, t * 1.6f + i * 5, clamp((t - 24) / 8), clamp((t - 9) / 5), 0.2f, 0.09f, 6, i * 3); if (!own(m, c * R, s * R)) stamp(m, c * R, G + 0.9f, s * R, 0.45f, t - 10 - i * 0.3f); }
        shock(m, 0, 0, 0.4f + R * ease(clamp((t - 9) / 8)), 0.35f * sin(PI * clamp((t - 9) / 14)), clamp((t - 17) / 6), t, 4, 0); scan(m, 0, G + 0.05f, 0, R * 0.55f, 0.04f * ease(clamp(t / 6)) * (1 - out));
    }
    /** Returned Blow: every blow that comes is printed and sent back: swords and fists flick outward from him, pages turning round him. */
    private static void returned(MagicMesh m, float t, float dur, float p) {
        float in = ease(clamp(t / 4)), out = clamp((t - dur + 6) / 6); for (int i = 0; i < 6; i++) { float a = TAU * i / 6 + t * 0.11f, r = 1.05f; leaf(m, cos(a) * r, 0.05f + 0.25f * sin(t * 0.2f + i * 2), sin(a) * r, a + PI / 2, 1.45f, 0.42f * in * (1 - out), WHITE); }
        for (int k = 0; k < 3; k++) { float e = t - 2 - k * 4; if (e < 0 || e > 9) continue; float a = k * 2.4f + 0.3f, d = 0.7f + 2.3f * ease(e / 7), c = cos(a), s = sin(a), z = 1 - clamp((e - 6) / 3); fig(m, k == 1 ? FIST : SWORD, c * d, 0.1f, s * d, c, 0, s, e * 0.4f, (k == 1 ? 0.04f : 0.045f) * z); lag(m, k == 1 ? FIST : SWORD, c * (d - 0.6f), 0.1f, s * (d - 0.6f), c, 0, s, e * 0.4f, 0.04f, 0.45f * z); stroke(m, c * 0.6f, 0.1f, s * 0.6f, c * (d - 0.3f), 0.1f, s * (d - 0.3f), 0, 0, clamp((e - 4) / 5), 1, 0.07f * z, t, 0, k); flash(m, c * 0.9f, 0.1f, s * 0.9f, 0.6f, e, WHITE, BLUE, 3); }
        for (int i = 0; i < 1; i++) scan(m, 0, G + 0.1f, 0, 0.95f, 0.028f * in * (1 - out));
    }
    /** Delayed Echo: a printed fist drives into the foe ... */
    private static void punch(MagicMesh m, float t, float dur, float len) {
        float f = clamp((t - 1) / Math.min(7, 2 + len * 0.25f)), out = clamp((t - 10) / (dur - 11)), x = HX + 0.2f + (len - 0.7f - HX) * f; if (out < 1) { fig(m, FIST, x, mix(HY, 0, clamp(f * 2)), mix(HZ, 0, clamp(f * 2)), 1, 0, 0, f * 2.0f, 0.052f * ease(clamp(t / 2)) * (1 - out)); if (f < 1) lag(m, FIST, x - 0.7f, mix(HY, 0, clamp(f * 2 - 0.2f)), mix(HZ, 0, clamp(f * 2 - 0.2f)), 1, 0, 0, f * 2.0f, 0.05f, 0.45f); }
        for (int k = 0; k < 2; k++) stroke(m, HX, HY + 0.12f * (k * 2 - 1), HZ + 0.15f * (k * 2 - 1), len - 0.8f, 0, 0, 0, 0.3f * (k * 2 - 1), clamp((t - 5) / 8), f, 0.05f, t, k * 2, k); if (f >= 1) stamp(m, len - 0.25f, 0, 0, 0.9f, t - 8);
    }
    /** ... and a moment later the same blow lands again, paler and from above, ringed. */
    private static void again(MagicMesh m, float t, float dur, float r) {
        float wait = clamp(t / 8), hit = clamp((t - 8) / 4), out = clamp((t - dur + 8) / 8), y = G + 3.6f - 2.6f * hit * hit; if (hit < 1 || out < 1) { if (t > 1 && out < 1) lag(m, FIST, -0.25f * (1 - hit), y, 0, 0.12f, -1, 0, t * 0.05f, 0.085f * ease(wait) * (1 - out), 0.85f * (1 - out)); if (hit < 1) lag(m, FIST, 0, y + 0.8f, 0, 0.12f, -1, 0, t * 0.05f, 0.07f * wait, 0.35f); }
        scan(m, 0, G + 0.06f, 0, r * (1.0f - 0.45f * wait), 0.035f * (1 - hit) * wait); scan(m, 0, G + 0.07f, 0, r * 0.4f * wait, 0.025f * (1 - hit)); float e = t - 12; stamp(m, 0, G + 0.5f, 0, 1.3f, e); shock(m, 0, 0, 0.4f + r * ease(clamp(e / 9)), 0.55f * (1 - clamp(e / 12)) * clamp(e), clamp((e - 6) / 6), t, 3, 0); scar(m, 0, 0, r * 0.7f, e, 1 - out, 7, 3); rubble(m, 0, 0, e, dur - 12, 7, r * 0.6f, 0.8f, 0.10f, 4);
    }
    /** Mimic Fan: the page is flung open and a fan of printed blades leaves it. */
    private static void fan(MagicMesh m, float t, float dur, float len) {
        float L = Math.max(4, len), go = ease(clamp((t - 2) / 9)), out = clamp((t - 14) / (dur - 14)); book(m, HX + 0.2f, HY - 0.3f, HZ, 1, 0, 0.018f * ease(clamp(t / 2)) * (1 - clamp((t - 8) / 4)), t * 3, 15);
        for (int i = 0; i < 5; i++) { float a = (i - 2) * 0.27f, d = 1.0f + (L - 1.4f) * go, x = cos(a) * d, z = sin(a) * d; if (t < 2 || out >= 1) continue; if (i % 2 == 0) fig(m, SWORD, x, -0.45f, z, cos(a), 0, sin(a), 1.5f, 0.040f * (1 - out)); else lag(m, SWORD, x, -0.45f, z, cos(a), 0, sin(a), 1.5f, 0.040f, 0.65f * (1 - out)); stroke(m, 0.9f, -0.6f, 0, x, -0.45f, z, 0, 0, clamp((t - 7) / 10), go, 0.06f, t, i % 2 * 2, i); if (t > 10) stamp(m, cos(a) * (L - 0.2f), -0.45f, sin(a) * (L - 0.2f), 0.35f, t - 10 - Math.abs(i - 2)); }
        script(m, 0.8f, -0.6f, 0, L, -0.3f, 0, t * 1.5f, out, go, 1.4f, 0.09f, 18, 8);
    }
    /** Imitated Fetters: ropes of two colours, ink and paper, borrowed from other mages, wind round the foe, and printed hands seize them. */
    private static void fetters(MagicMesh m, float t, float dur, float len) {
        float f = ease(clamp(t / 7)), coil = ease(clamp((t - 6) / 8)), out = clamp((t - dur + 8) / 8), x = len - 0.1f; if (out >= 1) return;
        for (int k = 0; k < 2; k++) { n = 0; int c = m.some(22, 14); float sgn = k * 2 - 1; for (int i = 0; i <= c; i++) { float q = f * i / c; to(mix(HX, x - 0.5f, q), mix(HY, -0.5f + 0.4f * k, q) + 0.3f * sin(q * PI) , mix(HZ, sgn * 0.45f, q) + sin(q * 9 + k * PI - t * 0.5f) * 0.18f * sin(PI * q), 0.055f * (1 - out)); } MAT = k; rope(m, 3, t, 1, k, WHITE, true); MAT = 0;
            if (coil > 0) { n = 0; int cc = m.some(34, 20); for (int i = 0; i <= cc; i++) { float q = coil * i / cc, a = q * 12 + k * PI + t * 0.08f, rr = 0.55f * (1 - 0.18f * clamp((t - 14) / 3)); to(x + cos(a) * rr, -0.75f + 1.45f * q + 0.12f * k, sin(a) * rr, 0.07f * (1 - out)); } MAT = k; rope(m, 3, t, 1, k + 2, WHITE, true); MAT = 0; } }
        for (int i = 0; i < 2; i++) { float sg = i * 2 - 1, e = ease(clamp((t - 9) / 4)); if (e > 0) { HAND.bend(1, -55 * e, 0, 0); fig(m, HAND, x - 0.1f, 0.05f, sg * (1.6f - 0.95f * e), 0, 0, -sg, sg * 1.57f, 0.042f * (1 - out)); PaintFigure.rest(); } }
        stamp(m, x, 0.1f, 0, 0.8f, t - 14); script(m, x, -0.9f, 0, x, 1.2f, 0, t, clamp((t - 24) / 8), coil, 0.8f, 0.08f, 10, 2);
    }
    /** Copycat Pounce: a print of him leaps over, turns in the air behind the foe and cuts. */
    private static void pounce(MagicMesh m, float t, float dur, float len) {
        float L = Math.max(4, len), f = smooth(clamp((t - 1) / 10)), x = (own(m, 0, 0) ? 2.6f : 0.6f) + (L + 0.9f - (own(m, 0, 0) ? 2.6f : 0.6f)) * f, y = G + 2.1f * sin(PI * f) + 0.0f, z = 0.9f * sin(PI * f), end = t - 19;
        if (end < 0) { float face = f > 0.7f ? -1 : 1; printDouble(m, x, y, z, face, 0, 1, f < 1 ? 140 : 40 + 100 * (1 - clamp((t - 11) / 3)), 0.052f, WHITE); if (f < 1) printDouble(m, 0.6f + (L + 0.3f) * clamp(f - 0.18f), G + 2.1f * sin(PI * clamp(f - 0.18f)), 0.9f * sin(PI * clamp(f - 0.18f)), 1, 0, 1, 120, 0.052f, alpha(PALE, 0.4f)); } else leaves(m, x, -0.4f, 0, end, 10, 1.0f, 1.0f, 0.24f, dur - 19, 3);
        stroke(m, 0.6f, -0.6f, 0, L + 0.9f, -0.6f, 0, 2.1f, 0.9f, clamp((t - 8) / 8), f, 0.09f, t, 0, 1);
        if (t >= 11 && end < 2) { float a = -1.3f + 2.6f * ease(clamp((t - 11) / 4)); fig(m, SWORD, L + 0.3f, 0.35f - 0.9f * ease(clamp((t - 11) / 4)), 0.7f * sin(a), -1, 0.7f * cos(a) - 0.2f, sin(a) * 0.5f, 1.2f, 0.045f); n = 0; for (int i = 0; i <= 12; i++) { float q = i / 12f, b = mix(-1.3f, a, q); to(L + 0.2f - 0.9f * cos(b), 0.9f - 1.5f * (b + 1.3f) / 2.6f, 1.0f * sin(b), 0.11f * q * (1 - clamp((t - 15) / 5))); } rope(m, 3, t, 0, 3, WHITE, true); }
        stamp(m, L - 0.2f, 0.1f, 0, 1.0f, t - 13);
    }
    /** Hall of Echoes: tall pages stand in a ring like mirrors; in each a print of him; blows echo across the hall one after another. */
    private static void hall(MagicMesh m, float t, float dur, float r) {
        float out = clamp((t - dur + 14) / 14), R = Math.max(2.5f, r * 0.9f); for (int i = 0; i < 6; i++) { float a = TAU * (i + 0.5f) / 6, up = ease(clamp((t - i) / 8)) * (1 - out), c = cos(a), s = sin(a); if (up <= 0) continue;
            n = 0; float w = 0.75f, H = 2.6f * up, ax = -s * w, az = c * w, cx = c * R, cz = s * R; to(cx - ax, G, cz - az, 0.06f); to(cx - ax, G + H * 0.8f, cz - az, 0.06f); to(cx - ax * 0.6f, G + H, cz - az * 0.6f, 0.06f); to(cx + ax * 0.6f, G + H, cz + az * 0.6f, 0.06f); to(cx + ax, G + H * 0.8f, cz + az, 0.06f); to(cx + ax, G, cz + az, 0.06f); rope(m, 3, 0, 0, i, WHITE, true);
            if (i % 2 == 0 && t > 10 + i) { float beat = ((t + i * 5) % 18) / 18f; printDouble(m, c * (R - 0.15f), G, s * (R - 0.15f), -c, -s, clamp((t - 10 - i) / 6), 30 + 120 * (beat < 0.3f ? beat / 0.3f : 1 - (beat - 0.3f) / 0.7f), 0.050f * (1 - out), alpha(PALE, 0.8f)); }
            scan(m, cx, G + 0.04f, cz, 0.55f * up, 0.02f); }
        for (int k = 0; k < 4; k++) { float e = (t - 10 - k * 4.5f); if (e < 0 || t > dur - 12) continue; int beat = (int) (e / 18); e %= 18; if (e > 9) continue; float a = TAU * rnd(beat * 4 + k, 2), b = a + PI + (rnd(beat * 4 + k, 3) - 0.5f) * 1.6f, y = G + 0.5f + 1.3f * rnd(beat * 4 + k, 4), head = ease(clamp(e / 5));
            stroke(m, cos(a) * R, y, sin(a) * R, cos(b) * R, G + 0.4f + 1.2f * rnd(beat + k, 5), sin(b) * R, 0.3f, 0, clamp((e - 4) / 5), head, 0.13f, t, k % 2 * 2, k); flash(m, cos(b) * R * 0.94f, y, sin(b) * R * 0.94f, 0.55f, e - 5, WHITE, BLUE, 3); }
        for (int i = 0; i < 10; i++) { float a = TAU * rnd(i, 7), d = R * 0.8f * rnd(i, 8), q = (t * 0.025f + rnd(i, 9)) % 1; if (t > 6 && out < 0.5f && !own(m, cos(a) * d, sin(a) * d)) letter(m, cos(a) * d, G + 0.2f + 2.2f * q, sin(a) * d, 0.11f * sin(PI * q), i, BLUE); }
        scan(m, 0, G + 0.05f, 0, R * 0.6f, 0.035f * ease(clamp(t / 10)) * (1 - out));
    }
    /** Chorus of Copies: a choir of prints rises in a ring, lifts its arms together and sings; the song goes out as walls of writing. */
    private static void chorus(MagicMesh m, float t, float dur, float r) {
        float out = clamp((t - dur + 9) / 9), R = Math.max(3.4f, r * 0.55f); boolean own = own(m, 0, 0); for (int i = 0; i < 7; i++) { float a = TAU * (i + 0.5f) / 7, c = cos(a), s = sin(a); if (own && c > 0.93f) continue; printDouble(m, c * R, G - 1.0f * out, s * R, c, s, ease(clamp((t - i * 0.6f) / 8)), 150 * ease(clamp((t - 10) / 6)), 0.045f * (1 - out * 0.6f), out > 0.3f ? alpha(PALE, 1 - out) : WHITE);
            script(m, c * R, G + 1.5f, s * R, c * R * 2.4f, G + 2.0f, s * R * 2.4f, t * 1.3f + i * 3, clamp((t - 32) / 6), clamp((t - 14) / 8), 0.25f, 0.11f, 5, i * 5); }
        for (int k = 0; k < 3; k++) { float e = t - 17 - 5 * k; if (e < 0) continue; float q = ease(clamp(e / 11)); shock(m, 0, 0, R * 0.6f + (r * 1.05f - R * 0.6f) * q, (0.9f - 0.2f * k) * sin(PI * clamp(q + 0.08f)), clamp((q - 0.7f) * 3.4f), t + k * 7, k + 2, k == 1 ? 2 : 0); }
        flash(m, 0, G + 2.4f, 0, 1.6f, t - 17, WHITE, BLUE, 4); leaves(m, 0, G + 1.4f, 0, t - 17, 14, r * 0.8f, 1.6f, 0.28f, dur - 17, 5); ringDust(m, 0, 0, R * 1.3f, t - 17, 14, 7, 3);
    }
    /** Perfect Reproduction: everything at once: blades, fists, arrows and hands fly out from him in a ring, the ground stamped like a page, and what they held comes back to him as writing. */
    private static void perfect(MagicMesh m, float t, float dur, float r) {
        float out = clamp((t - dur + 10) / 10), R = Math.max(3, r), go = ease(clamp((t - 8) / 10)), ch = ease(clamp(t / 8)); boolean own = own(m, 0, 0);
        book(m, own ? 2.2f : 0, G + (own ? 0.45f : 2.7f), 0, 1, 0, 0.05f * ch * (1 - out), t * 1.6f, 18);
        for (int i = 0; i < 10; i++) { float a = TAU * (i + 0.5f) / 10, c = cos(a), s = sin(a), d = mix(1.3f * ch, R * 0.95f, go), y = G + 0.9f + 0.4f * sin(i * 2.1f) * (1 - go); if (t < 1 || out >= 1) continue; PaintFigure f = i % 4 == 0 ? SWORD : i % 4 == 1 ? FIST : i % 4 == 2 ? ARROW : HAND; float sz = (i % 4 == 0 ? 0.048f : 0.040f) * ch * (1 - out); fig(m, f, c * d, y, s * d, c, 0, s, t * 0.05f + i, sz); if (i % 3 == 0 && go > 0.02f && go < 0.98f) lag(m, f, c * (d - 0.7f), y, s * (d - 0.7f), c, 0, s, t * 0.05f + i, sz, 0.4f); if (i % 2 == 0) stroke(m, c * 0.7f, y, s * 0.7f, c * (d - 0.3f), y, s * (d - 0.3f), 0, 0, clamp((t - 14) / 10), go, 0.07f, t, i % 4 / 2 * 2, i); }
        for (int i = 0; i < 4; i++) { float a = TAU * i / 4; script(m, cos(a) * R, G + 1, sin(a) * R, 0, G + 1.3f, 0, t * 1.5f + i * 7, clamp((t - 40) / 8), clamp((t - 24) / 8), 0.4f, 0.13f, 5, i * 7); }
        shock(m, 0, 0, 0.6f + R * go, 0.95f * sin(PI * clamp(go + 0.1f)), clamp((go - 0.75f) * 4), t, 1, 0); flash(m, 0, G + 1.4f, 0, 2.2f, t - 8, WHITE, BLUE, 4); scar(m, 0, 0, R * 0.6f, t - 8, 1 - out, 8, 3); slabs(m, 0, 0, 2.0f, t - 8, 30, 7, 0.6f, 4);
        for (int k = 0; k < 2; k++) scan(m, 0, G + 0.06f + 0.02f * k, 0, R * (0.4f + 0.35f * k) * ch, 0.05f * (1 - out));
    }
    /** Mirror of Every Art: 0 a grimoire as large as a house rises and turns its pages; 20-90 a ring of prints stands up, each with a copied weapon over its head; 100 dead still; 130 every art goes off at once, wave on wave; 180 it all falls as loose pages. */
    private static void mirrorOfAll(MagicMesh m, float t, float dur, float r) {
        float grow = ease(clamp((t - 8) / 40)), after = t - 130, end = clamp((t - dur + 36) / 30), still = clamp((t - 100) / 8) * (after < 0 ? 1 : 0), tm = t < 100 ? t : t < 130 ? 100 : t - 30; boolean lo = m.detail() < 0.6f, own = own(m, 0, 0); float R = r * 0.42f;
        float H = G + 6.6f + 1.2f * smooth(end); book(m, 2.5f, H - 3.5f * (1 - grow), 0, -1, 0, 0.24f * grow * (1 - smooth(end)), after > 0 ? tm * 3 : tm * 0.8f, 26 + 14 * still);
        for (int i = 0, c = lo ? 4 : 6; i < c; i++) { float a = TAU * (i + 0.5f) / c, cs = cos(a), sn = sin(a), born = 22 + i * 9, up = ease(clamp((t - born) / 14)); if (up <= 0 || after > 44) continue; if (own && cs > 0.9f) continue;
            printDouble(m, cs * R, G, sn * R, after < 0 ? -cs : cs, after < 0 ? -sn : sn, up, after < 0 ? 165 * up : 90, 0.075f, after > 30 ? alpha(PALE, 1 - clamp((after - 30) / 14)) : WHITE);
            float go = ease(clamp((after - (i % 3) * 3) / 9)), d = R + (r * 0.95f - R) * go, y = mix(G + 3.4f + 0.12f * sin(tm * 0.12f + i), G + 0.9f, go); PaintFigure f = i % 3 == 0 ? SWORD : i % 3 == 1 ? FIST : ARROW; float sz = (i % 3 == 1 ? 0.075f : 0.085f) * up; fig(m, f, cs * d, y, sn * d, after < 0 ? -cs : cs, after < 0 ? -0.2f : 0, after < 0 ? -sn : sn, tm * 0.04f + i, sz);
             if (after >= 0) stroke(m, cs * R, G + 1.2f, sn * R, cs * d, y, sn * d, 0, 0, clamp((after - 8) / 12), go, 0.16f, t, i % 2 * 2, i); }
        for (int i = 0; i < 3 && after < 0; i++) { float a = TAU * i / 3; script(m, cos(a) * r * 0.9f, G + 0.3f, sin(a) * r * 0.9f, 2.5f, H, 0, tm * 1.1f + i * 9, clamp((t - 86) / 10), clamp((t - 30) / 20), 0.9f, 0.20f, 6, i * 11); }
        float draw = ease(clamp((t - 6) / 40)) * (1 - end); scan(m, 0, G + 0.08f, 0, r * 0.62f * draw, 0.07f); scan(m, 0, G + 0.09f, 0, r * 0.3f * draw, 0.05f);
        for (int i = 0; i < 12; i++) { float a = TAU * i / 12 + tm * 0.006f; if (t > 10 && end < 0.5f) letter(m, cos(a) * r * 0.46f * draw, G + 0.35f, sin(a) * r * 0.46f * draw, 0.30f * draw, i + 40, PALE); }
        if (after >= 0) { flash(m, 2.5f, H, 0, 4, after, WHITE, BLUE, 5); for (int k = 0; k < 3; k++) { float e = after - 10 * k; if (e < 0) continue; float q = ease(clamp(e / 12)); shock(m, 0, 0, 0.8f + r * q, (1.5f - 0.3f * k) * sin(PI * clamp(q + 0.08f)), clamp((q - 0.72f) * 3.6f), t, k, k == 1 ? 2 : 0); }
            scar(m, 0, 0, r * 0.7f, after, 1 - end, 10, 4); slabs(m, 0, 0, 3.0f, after, 60, 6, 0.8f, 6); leaves(m, 2.5f, H, 0, after - 2, lo ? 8 : 14, r * 0.9f, 2.0f, 0.6f, dur - 132, 3); }
    }
}
