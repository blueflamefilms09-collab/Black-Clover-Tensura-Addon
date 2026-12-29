package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Dice Magic: great dice that tumble, land and burst. Violet fate, gold luck, red for the fumble; chips, cups, pins and the lucky seven. */
final class HqDice extends MagicArt {
    private static final String[] PAGES = {"elemental_dice", "fate_die", "gamblers_fallacy", "loaded_dice", "snake_eyes", "pip_toss", "lucky_seven", "dice_cup_shake", "critical_roll", "double_or_nothing", "bowling_roll", "snare_roll", "reroll", "craps_table", "rain_of_dice", "ultimate_dice"};
    private static final int ELEMENT = 0, FATE = 1, FALLACY = 2, LOADED = 3, SNAKE = 4, PIPS = 5, SEVEN = 6, SHAKE = 7, CRIT = 8, DOUBLE = 9, BOWL = 10, SNARE = 11, REROLL = 12, CRAPS = 13, RAIN = 14, ULTIMATE = 15;
    @Override String[] pages() { return PAGES; }
    private static final float HX = 0.70f, HY = -0.34f, HZ = 0.36f;
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        clear(); G = -1.55f; switch (spell) { case ELEMENT -> element(m, t, dur, len); case FATE -> fate(m, t, dur, len); case FALLACY -> fallacy(m, t, dur, len); case SNAKE -> snake(m, t, dur, len); case PIPS -> pips(m, t, dur, len); case SHAKE -> shake(m, t, dur); case CRIT -> crit(m, t, dur, len); case BOWL -> bowl(m, t, dur, len); case SNARE -> snare(m, t, dur, len); case RAIN -> rain(m, t, dur, len); default -> { return false; } } return true;
    }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        clear(); G = 0.03f; switch (spell) { case LOADED -> loaded(m, t, dur); case SEVEN -> seven(m, t, dur); case CRAPS -> craps(m, t, dur, r); case ULTIMATE -> jackpot(m, t, dur, r); default -> { return false; } } return true;
    }
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        clear(); G = -0.95f; switch (spell) { case ELEMENT -> erupt(m, t, dur); case FATE -> verdictHit(m, t, dur); case FALLACY -> stack(m, t, dur); case SNAKE -> eyes(m, t, dur); case PIPS -> pipHit(m, t, dur); case CRIT -> critHit(m, t, dur); case DOUBLE -> doubled(m, t, dur); case REROLL -> rerolled(m, t, dur); case RAIN -> pelt(m, t, dur); default -> { return false; } } return true;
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
    private static final PaintFigure IVORY = figure("dice_d6"), RED = figure("dice_d6r"), GOLDEN = figure("dice_d6g"), JADE = figure("dice_d6s"), FATED = figure("dice_d20"), CRITD = figure("dice_d20g"), FUMBLE = figure("dice_d20r"), CHIPR = figure("dice_chipr"), CHIPG = figure("dice_chipg"), CHIPK = figure("dice_chipk"), CUP = figure("dice_cup"), PIN = figure("dice_pin"), BIG7 = figure("dice_seven"), CLOVER = figure("dice_clover"), TABLE = figure("dice_table"), ARROW = figure("dice_arrow");
    private static PaintFigure figure(String name) { return new PaintFigure(name, KIT); }
    private static void clear() { n = 0; g = 0; TEAR = 0; HAIR = 0.72f; MAT = 0; PaintFigure.rest(); }
    private static final int VIOLET = 0xFFA050FF, LILAC = 0xFFE0C0FF, GOLD = 0xFFFFD868, DEEPGOLD = 0xFFD89018, SUN = 0xFFFFFCE6, SCARLET = 0xFFE0323C, LEAF = 0xFF3CC45C, W0 = 0xFFFFFFFF;
    private static final float[] D20 = {-0.7854f, -0.6155f, -0.3649f, 0.0000f, 0.3649f, 0.0000f, 0.7854f, -0.6155f, -0.0000f, -1.2059f, -0.7854f, 0.6155f, -1.5708f, -0.3649f, -3.1416f, -1.2059f, 1.5708f, -0.3649f, 0.7854f, 0.6155f, -2.3562f, -0.6155f, -1.5708f, 0.3649f, -0.0000f, 1.2059f, 1.5708f, 0.3649f, 2.3562f, -0.6155f, -3.1416f, 1.2059f, -2.3562f, 0.6155f, -2.7767f, 0.0000f, 2.7767f, 0.0000f, 2.3562f, 0.6155f};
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
    private static void d6(MagicMesh m, PaintFigure f, float x, float y, float z, float s, int n, float ax, float az, float yaw) {
        if (s < 0.03f) return; PaintFigure.rest(); PaintFigure.bend(0, (n == 1 ? PI : n == 5 ? -PI / 2 : n == 2 ? PI / 2 : 0) + ax, 0, (n == 3 ? PI / 2 : n == 4 ? -PI / 2 : 0) + az); f.draw(m, x, y, z, s / 16, yaw, 0, -99, 99, 0.1f, W0); PaintFigure.rest(); }
    private static void d20(MagicMesh m, PaintFigure f, float x, float y, float z, float s, int n, float ax, float az, float yaw) {
        if (s < 0.03f) return; PaintFigure.rest(); PaintFigure.bend(0, D20[n * 2 - 2] + ax, 0, D20[n * 2 - 1] + az); f.draw(m, x, y, z, s / 20, yaw, 0, -99, 99, 0.1f, W0); PaintFigure.rest(); }
    private static void put(MagicMesh m, PaintFigure f, float x, float y, float z, float size, float yaw, float tip) { if (size < 0.002f) return; PaintFigure.rest(); f.draw(m, x, y, z, size, yaw, tip, -99, 99, 0.1f, W0); }
    private static void chip(MagicMesh m, int k, float x, float y, float z, float s, float ax, float az) { if (s < 0.03f) return; PaintFigure.rest(); PaintFigure.bend(0, ax, 0, az); (k % 3 == 0 ? CHIPR : k % 3 == 1 ? CHIPG : CHIPK).draw(m, x, y, z, s / 11, k * 0.7f, 0, -99, 99, 0.1f, W0); PaintFigure.rest(); }
    private static void box(MagicMesh m, float x, float y, float z, float yaw, float a, float b, float c, int tone) { float co = cos(yaw), si = sin(yaw); block(m, x, y, z, co, 0, si, 0, 1, 0, a, b, c, OWN, OWN, tone); }
    private static float fade(float t, float dur, float n) { return 1 - clamp((t - dur + n) / n); }
    private static void line(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float bow, float upto, float w, int mat, float t, int salt) { if (upto < 0.04f || w < 0.006f) return; n = 0; int c = m.some(12, 8); for (int i = 0; i <= c; i++) { float q = upto * i / c; to(mix(x0, x1, q), mix(y0, y1, q) + bow * sin(PI * q), mix(z0, z1, q), w * (0.3f + 0.7f * sin(PI * (0.08f + 0.84f * i / c)))); } MAT = mat; rope(m, 3, t, 0.05f, salt, W0, true); MAT = 0; }
    private static void ring(MagicMesh m, float x, float y, float z, float R, float w, int mat) { if (w < 0.008f) return; MAT = mat; hoop(m, x, y, z, 0, 1, 0, R, 0.04f, 6, 0, w * (own(m, x, z) ? 0.45f : 1)); MAT = 0; }
    private static void facing(MagicMesh m, float R, float w, int mat) { if (w < 0.008f) return; float ex = m.eye(0), ez = m.eye(2), l = 1 / Math.max(1e-4f, far(ex, 0, ez)); MAT = mat; hoop(m, 0, 0.1f, 0, -ex * l, 0, -ez * l, R, 0.03f, 6, 0, w); MAT = 0; }
    /** Rays thrown out from a hit, facing the eye. */
    private static void rays(MagicMesh m, float x, float y, float z, float e, float R, int many, float w, int mat, int mat2, float t) { if (e < 0 || e > 12) return; float ex = m.eye(2) - z, ez = x - m.eye(0), l = 1 / Math.max(1e-4f, far(ex, 0, ez)); ex *= l; ez *= l; float q = ease(clamp(e / 5)); for (int i = 0; i < many; i++) { float a = TAU * i / many + 0.3f, c = cos(a), s = sin(a), d0 = R * (0.3f + 0.6f * q), d1 = R * (0.5f + (i % 2 == 0 ? 1.0f : 0.6f) * q); line(m, x + ex * c * d0, y + s * d0, z + ez * c * d0, x + ex * c * d1, y + s * d1, z + ez * c * d1, 0, 1, w * (1 - clamp((e - 4) / 8)), i % 2 == 0 ? mat : mat2, t, i); } }
    private static void cubes(MagicMesh m, float x, float y, float z, float e, float life, int many, float speed, int tone, int salt) { if (e < 0 || e >= life) return; for (int i = 0, k = m.some(many, many / 2); i < k; i++) { float a = TAU * rnd(i, salt), up = rnd(i, salt + 1) * 2 - 1, fl = (float) Math.sqrt(1 - up * up), d = speed * e * (0.4f + rnd(i, salt + 2)), s = 0.085f * (1 - e / life); box(m, x + cos(a) * fl * d, y + up * d - 0.006f * e * e, z + sin(a) * fl * d, a + e * 0.3f, s, s, s, i % 3 == 0 ? SUN : tone); } }
    /** A die thrown from a to b on an arc, tumbling, showing face n when it arrives. Returns how far along. */
    private static float fly(MagicMesh m, PaintFigure f, boolean twenty, float e, float T, float x0, float y0, float z0, float x1, float y1, float z1, float arc, float s, int n) { if (e < 0) return -1; float q = clamp(e / T), x = mix(x0, x1, q), y = mix(y0, y1, q) + arc * sin(PI * q), z = mix(z0, z1, q), left = (1 - q) * (1 - q); if (twenty) d20(m, f, x, y, z, s * (0.6f + 0.4f * q), n, left * 9, left * 6, left * 3); else d6(m, f, x, y, z, s * (0.6f + 0.4f * q), n, left * 9, left * 6, left * 3); return q; }
    private static void trail(MagicMesh m, float e, float T, float x0, float y0, float z0, float x1, float y1, float z1, float arc, float w, int mat, float t) { if (e < 1) return; float q = clamp(e / T), q0 = Math.max(0, q - 0.45f); n = 0; for (int i = 0; i <= 8; i++) { float u = mix(q0, q, i / 8f); to(mix(x0, x1, u), mix(y0, y1, u) + arc * sin(PI * u), mix(z0, z1, u), w * (i + 0.5f) / 9 * (1 - clamp((e - T) / 4))); } MAT = mat; if (e < T + 4) rope(m, 3, t, 0.04f, 1, W0, true); MAT = 0; }

    // ------------------------------------------------------------------ the pages
    /** Elemental Dice: two dice fly side by side; where they land the element goes up. */
    private static void element(MagicMesh m, float t, float dur, float len) { float L = Math.max(5, len), out = fade(t, dur, 4); if (out <= 0) return; for (int i = 0; i < 2; i++) { float z = i * 2 - 1, e = t - i; fly(m, i == 0 ? RED : GOLDEN, false, e, 9, 1.5f, -0.6f, 0.6f, L, -0.6f, z * 0.6f, 0.8f, 0.48f * out, i == 0 ? 5 : 4); trail(m, e, 9, 1.5f, -0.6f, 0.6f, L, -0.6f, z * 0.6f, 0.8f, 0.16f, i == 0 ? 2 : 1, t); } }
    private static void erupt(MagicMesh m, float t, float dur) { float out = fade(t, dur, 8); d6(m, RED, 0, 1.3f, 0.45f, 0.55f * ease(clamp(t / 3)) * out, 5, 0, 0, t * 0.1f); d6(m, GOLDEN, 0, 1.7f, -0.45f, 0.55f * ease(clamp(t / 3)) * out, 4, 0, 0, -t * 0.1f); flash(m, 0, 0.2f, 0, 1.3f, t, SUN, SCARLET, 2); for (int i = 0; i < 7; i++) { float a = TAU * i / 7, q = ease(clamp((t - i % 3) / 6)); line(m, cos(a) * 0.9f, G, sin(a) * 0.9f, cos(a) * 0.35f, G + 2.3f, sin(a) * 0.35f, 0.3f, q, 0.19f * (1 - clamp((t - 7) / 9)), i % 3 == 0 ? 1 : 2, t, i); } ring(m, 0, G + 0.1f, 0, 1.8f * ease(clamp(t / 7)), 0.25f * (1 - clamp(t / 13)), 1); cubes(m, 0, 0.2f, 0, t, 14, 16, 0.18f, SCARLET, 3); }
    /** Fate Die: one great d20 rolls down the line, and the number is known where it stops. */
    private static void fate(MagicMesh m, float t, float dur, float len) { float L = Math.max(5, len), out = fade(t, dur, 5); d20(m, FATED, 1.7f, -0.45f, 0.65f, 0.55f * ease(clamp(t / 3)) * (1 - clamp((t - 6) / 3)), 17, t, t * 0.7f, 0); if (t > 6) { fly(m, FATED, true, t - 6, 13, 1.7f, -0.45f, 0.65f, L, -0.5f, 0, 1.2f, 0.95f * out, 17); trail(m, t - 6, 13, 1.7f, -0.45f, 0.65f, L, -0.5f, 0, 1.2f, 0.26f, 0, t); } for (int i = 0; i < 2; i++) { float e = t - 1 - i * 3; if (e > 0 && e < 8) { MAT = i; hoop(m, 1.7f, -0.45f, 0.65f, 1, 0, 0, 0.7f - e * 0.06f, 0, 6, e * 0.3f, 0.06f); MAT = 0; } } }
    private static void verdictHit(MagicMesh m, float t, float dur) { float out = fade(t, dur, 8); d20(m, CRITD, 0, 1.55f, 0, 0.9f * ease(clamp(t / 4)) * out, 20, 3 * (1 - ease(clamp(t / 9))), 2 * (1 - ease(clamp(t / 9))), 0); flash(m, 0, 0.2f, 0, 1.2f, t, SUN, VIOLET, 4); rays(m, 0, 0.2f, 0, t, 1.2f, 12, 0.13f, 0, 1, t); facing(m, 1.6f * ease(clamp(t / 7)), 0.18f * (1 - clamp(t / 12)), 0); cubes(m, 0, 0.2f, 0, t, 14, 14, 0.17f, VIOLET, 6); }
    /** Gambler's Fallacy: three d20s, one after another, each bigger; on the foe they stack up with chips. */
    private static void fallacy(MagicMesh m, float t, float dur, float len) { float L = Math.max(5, len), out = fade(t, dur, 4); if (out <= 0) return; for (int i = 0; i < 3; i++) { float e = t - i * 6, z = (i - 1) * 0.5f; if (e < 0 || e > 14) continue; PaintFigure f = i == 0 ? FUMBLE : i == 1 ? FATED : CRITD; fly(m, f, true, e, 10, 1.6f, -0.55f, 0.6f, L, -0.4f, z, 0.5f + 0.3f * i, (0.4f + 0.13f * i) * (1 - clamp((e - 11) / 3)), i == 0 ? 4 : i == 1 ? 9 : 19); trail(m, e, 10, 1.6f, -0.55f, 0.6f, L, -0.4f, z, 0.5f + 0.3f * i, 0.12f, i == 0 ? 2 : i == 1 ? 0 : 1, t); } }
    private static void stack(MagicMesh m, float t, float dur) { float out = fade(t, dur, 8); for (int i = 0; i < 3; i++) { float e = t - i * 2; if (e < 0) continue; d20(m, i == 0 ? FUMBLE : i == 1 ? FATED : CRITD, 0, 1.3f + 0.55f * i, 0, (0.4f + 0.14f * i) * ease(clamp(e / 4)) * out, i == 0 ? 4 : i == 1 ? 9 : 19, 3 * (1 - ease(clamp(e / 8))), 0, i * 0.8f); flash(m, 0, 0.2f, 0, 0.6f + 0.25f * i, e, SUN, i == 0 ? SCARLET : i == 1 ? VIOLET : GOLD, i); } for (int i = 0; i < 10; i++) { float a = TAU * i / 10 + t * 0.1f, e = clamp((t - 3 - i % 3) / 10); if (e > 0) chip(m, i, cos(a) * (0.5f + 0.8f * ease(e)), Math.max(G + 0.1f, 0.2f + 1.6f * sin(PI * e) - e), sin(a) * (0.5f + 0.8f * ease(e)), 0.28f * out, e * 7, i); } ring(m, 0, G + 0.1f, 0, 1.5f * ease(clamp(t / 8)), 0.15f * out, 1); }
    /** Loaded Dice: two golden dice circle him, a turning arrow under them: every roll twice. */
    private static void loaded(MagicMesh m, float t, float dur) { float out = fade(t, dur, 8), in = ease(clamp(t / 8)); boolean own = own(m, 0, 0); float R = own ? 2.6f : 1.3f, y = own ? 1.25f : 1.5f; for (int i = 0; i < 2; i++) { float a = t * 0.09f + i * PI; if (!(own && cos(a) < -0.2f)) d6(m, GOLDEN, cos(a) * R, y + 0.15f * sin(t * 0.2f + i * 3), sin(a) * R, 0.42f * in * out, 6, t * 0.12f * (1 - clamp((t - 30) / 10)), 0, t * 0.1f); line(m, cos(a - 1.4f) * R, y, sin(a - 1.4f) * R, cos(a - 0.25f) * R, y, sin(a - 0.25f) * R, 0.1f, in, 0.08f * out, 1, t, i); } for (int k = 0; k < 2; k++) put(m, ARROW, 0, 0.1f + 0.03f * k, 0, (own ? 2.6f : 1.6f) / 20 * in * out, t * 0.12f + k * PI, 0); for (int i = 0; i < 3; i++) { float e = t - i * 14; if (e > 0 && e < 16) ring(m, 0, 0.1f, 0, 0.6f + 1.8f * e / 16, 0.12f * (1 - e / 16), 0); } }
    /** Snake Eyes: two green dice showing one; they burst and two eyes open. */
    private static void snake(MagicMesh m, float t, float dur, float len) { float L = Math.max(5, len), out = fade(t, dur, 4); if (out <= 0) return; for (int i = 0; i < 2; i++) { float z = i * 2 - 1; fly(m, JADE, false, t, 10, 1.5f, -0.6f, 0.55f + z * 0.25f, L, -0.5f, z * 0.45f, 0.5f, 0.42f * out, 1); n = 0; for (int k = 0; k <= 10; k++) { float u = clamp(t / 10) * k / 10; to(mix(1.5f, L, u), -0.6f + 0.5f * sin(PI * u) - 0.15f, mix(0.55f, 0, u) + z * (0.25f + 0.2f * u) + 0.25f * sin(u * 12 + i * 3 - t * 0.6f), 0.09f * (k + 1) / 11 * (1 - clamp((t - 10) / 5))); } if (t > 1 && t < 15) { MAT = 1; rope(m, 3, t, 0.02f, i, 0xFF8AE06A, true); MAT = 0; } } }
    private static void eyes(MagicMesh m, float t, float dur) { float out = fade(t, dur, 7), o = ease(clamp(t / 4)) * out, ex = m.eye(2), ez = -m.eye(0), l = 1 / Math.max(1e-4f, far(ex, 0, ez)); ex *= l; ez *= l; flash(m, 0, 0.1f, 0, 1.0f, t, SUN, LEAF, 3); for (int k = -1; k <= 1; k += 2) { d6(m, JADE, ex * k * 0.55f, 1.35f, ez * k * 0.55f, 0.6f * o, 1, 0, 0, (float) Math.atan2(ex, ez)); box(m, ex * k * 0.55f, 0.75f, ez * k * 0.55f, 0, 0.04f, 0.2f * o, 0.04f, LEAF); } for (int i = 0; i < 2; i++) ring(m, 0, -0.6f + i * 0.7f, 0, 0.5f + 0.9f * ease(clamp((t - i * 3) / 8)), 0.12f * (1 - clamp((t - i * 3) / 14)), 3); cubes(m, 0, 0.1f, 0, t, 14, 14, 0.16f, LEAF, 7); }
    /** Pip Toss: three small dice in a fan. */
    private static void pips(MagicMesh m, float t, float dur, float len) { float L = Math.max(5, len), out = fade(t, dur, 4); if (out <= 0) return; for (int i = 0; i < 3; i++) { float z = (i - 1) * 1.5f; fly(m, i == 1 ? RED : IVORY, false, t - i, 9, 1.5f, -0.65f, 0.6f, L, -0.4f, z, 0.5f, 0.36f * out, i + 2); trail(m, t - i, 9, 1.5f, -0.65f, 0.6f, L, -0.4f, z, 0.5f, 0.1f, i == 1 ? 2 : 3, t); } }
    private static void pipHit(MagicMesh m, float t, float dur) { float out = fade(t, dur, 7); d6(m, IVORY, 0, 1.4f, 0, 0.55f * ease(clamp(t / 3)) * out, 3, 2.5f * (1 - ease(clamp(t / 7))), 0, 0.4f); flash(m, 0, 0.2f, 0, 0.8f, t, SUN, VIOLET, 2); rays(m, 0, 0.2f, 0, t, 0.8f, 6, 0.11f, 3, 0, t); facing(m, 1.1f * ease(clamp(t / 6)), 0.11f * (1 - clamp(t / 10)), 3); cubes(m, 0, 0.2f, 0, t, 12, 9, 0.15f, W0, 4); }
    /** Lucky Seven: a golden seven rises, two dice making seven beside it, clovers spinning round. */
    private static void seven(MagicMesh m, float t, float dur) { float out = fade(t, dur, 7), in = ease(clamp(t / 6)); boolean own = own(m, 0, 0); float x = own ? 3.6f : 0, y = own ? 2.5f : 3.0f, k = own ? 0.8f : 1; put(m, BIG7, x, mix(0.6f, y, in), own ? 0 : 0, 0.05f * k * in * out, own ? PI / 2 * -1 : PI / 2 * -1, 0); d6(m, GOLDEN, x, y - 0.3f, 1.3f * k, 0.5f * k * ease(clamp((t - 4) / 5)) * out, 4, 0, 0, t * 0.05f); d6(m, GOLDEN, x, y - 0.3f, -1.3f * k, 0.5f * k * ease(clamp((t - 6) / 5)) * out, 3, 0, 0, -t * 0.05f);
        for (int i = 0; i < 4; i++) { float a = t * 0.11f + PI / 2 * i, R = own ? 2.6f : 1.1f; if (own && cos(a) < 0) continue; put(m, CLOVER, cos(a) * R, 0.5f + 0.35f * i + 0.03f * t % 1, sin(a) * R, 0.028f * in * out, -a, 0); }
        for (int i = 0; i < 4; i++) { float a = TAU * i / 4 + t * 0.14f, R = own ? 2.2f : 0.75f; line(m, cos(a - 1.3f) * R, 0.1f, sin(a - 1.3f) * R, cos(a) * R, own ? 0.9f : 2.3f, sin(a) * R, 0, ease(clamp((t - i) / 10)), 0.08f * out, 1, t, i); }
        flash(m, x, y, 0, own ? 1.0f : 1.4f, t - 6, SUN, GOLD, 2); ring(m, 0, 0.1f, 0, 2.2f * ease(clamp((t - 6) / 10)), 0.2f * (1 - clamp((t - 10) / 14)), 1); }
    /** Dice Cup Shake: a cup rattles before him, then tips and pours dice out in a cone. */
    private static void shake(MagicMesh m, float t, float dur) { float out = fade(t, dur, 5), rattle = t < 8 ? sin(t * 2.6f) * 0.12f : 0, tip = -2.1f * ease(clamp((t - 8) / 3)); put(m, CUP, 1.8f, -0.55f + rattle, 0.7f + rattle, 0.028f * ease(clamp(t / 3)) * (1 - clamp((t - 14) / 5)), 0, tip * 0.9f);
        if (t < 8) for (int i = 0; i < 2; i++) { float a = t * 0.9f + i * PI; line(m, 1.8f + cos(a) * 0.35f, -0.2f, 0.7f + sin(a) * 0.35f, 1.8f + cos(a + 2) * 0.35f, -0.15f, 0.7f + sin(a + 2) * 0.35f, 0.15f, 1, 0.05f, 0, t, i); }
        float e = t - 9; if (e < 0) return; for (int i = 0, k = m.some(9, 6); i < k; i++) { float z = (rnd(i, 1) - 0.5f) * 4.2f, far_ = 3.5f + 2.5f * rnd(i, 2), q = clamp(e / (8 + 3 * rnd(i, 3))); fly(m, i % 3 == 0 ? RED : i % 3 == 1 ? IVORY : GOLDEN, false, e, 8 + 3 * rnd(i, 3), 2.0f, -0.6f, 0.5f, far_, G + 0.2f, z, 0.9f * rnd(i, 4) + 0.3f, 0.3f * out, 1 + i % 6); }
        for (int k = -1; k <= 1; k++) line(m, 2.0f, -0.6f, 0.5f, 5.6f, -0.9f, k * 2.0f, 0.3f, ease(clamp(e / 6)), 0.2f * (1 - clamp((e - 5) / 7)), k == 0 ? 3 : 0, t, k + 2); }
    /** Critical Roll: a golden d20 held, flung; on the foe the 20 blazes. */
    private static void crit(MagicMesh m, float t, float dur, float len) { float L = Math.max(4, Math.min(8, len)), out = fade(t, dur, 4); fly(m, CRITD, true, t - 3, 9, 1.7f, -0.45f, 0.65f, L, -0.3f, 0, 0.7f, 0.7f * out, 20); if (t < 3) d20(m, CRITD, 1.7f, -0.45f, 0.65f, 0.42f * ease(clamp(t / 2)), 20, t * 2, t, 0); trail(m, t - 3, 9, 1.7f, -0.45f, 0.65f, L, -0.3f, 0, 0.7f, 0.22f, 1, t); }
    private static void critHit(MagicMesh m, float t, float dur) { float out = fade(t, dur, 8); d20(m, CRITD, 0, 1.6f, 0, 1.0f * ease(clamp(t / 3)) * out, 20, 0, 0, 0); flash(m, 0, 0.2f, 0, 1.7f, t, SUN, GOLD, 2); rays(m, 0, 0.2f, 0, t, 1.6f, 14, 0.17f, 1, 3, t); facing(m, 2.0f * ease(clamp(t / 7)), 0.22f * (1 - clamp(t / 12)), 1); ring(m, 0, G + 0.1f, 0, 1.8f * ease(clamp(t / 8)), 0.18f * (1 - clamp((t - 4) / 10)), 1); cubes(m, 0, 0.2f, 0, t, 16, 18, 0.2f, GOLD, 5); }
    /** Double or Nothing: two dice drop from either side and slam round him; the burst is red and gold halves. */
    private static void doubled(MagicMesh m, float t, float dur) { float out = fade(t, dur, 9); boolean own = own(m, 0, 0); float R = own ? 1.8f : 1.5f, x = own ? 3.6f : 0, fall = ease(clamp(t / 8)), y = mix(4.5f, G + 0.35f, fall * fall) + 0.5f * sin(PI * clamp((t - 8) / 6));
        for (int k = -1; k <= 1; k += 2) d6(m, k < 0 ? RED : GOLDEN, x, y, k * R, 0.65f * out, k < 0 ? 3 : 4, 4 * (1 - fall), 3 * (1 - fall), 0);
        float e = t - 8; if (e < 0) return; for (int k = -1; k <= 1; k += 2) { flash(m, x, G + 0.5f, k * R, own ? 0.6f : 1.0f, e, SUN, k < 0 ? SCARLET : GOLD, k + 2); cubes(m, x, G + 0.3f, k * R, e, 14, 10, 0.16f, k < 0 ? SCARLET : GOLD, k + 4); }
        ring(m, 0, G + 0.1f, 0, 3.8f * ease(clamp(e / 9)), 0.34f * (1 - clamp(e / 15)), 2); ring(m, 0, G + 0.14f, 0, 2.6f * ease(clamp((e - 3) / 9)), 0.24f * (1 - clamp((e - 3) / 14)), 1); for (int i = 0; i < 12; i++) { float a = TAU * i / 12; if (own && cos(a) > 0.5f && false) continue; line(m, cos(a) * 1.2f, G + 0.1f, sin(a) * 1.2f, cos(a) * 3.2f, G + 0.1f, sin(a) * 3.2f, own ? 0.3f : 0.9f, ease(clamp((e - 1) / 6)), 0.13f * (1 - clamp((e - 7) / 9)), i % 2 == 0 ? 2 : 1, t, i); } }
    /** Bowling Roll: a heavy die thunders along the ground through standing pins. */
    private static void bowl(MagicMesh m, float t, float dur, float len) { float L = Math.max(7, len), out = fade(t, dur, 4), f = clamp((t - 2) / (dur * 0.6f)), x = mix(1.9f, L, f), z = 0.5f * (1 - clamp(f * 2)); if (out <= 0) return; d6(m, RED, x, G + 0.55f + 0.18f * Math.abs(sin(f * PI * 5)), z, 1.0f * ease(clamp(t / 3)) * out, 6, 0, -f * PI * 7, 0);
        for (int k = -1; k <= 1; k += 2) line(m, Math.max(1.6f, x - 4), G + 0.08f, k * 0.6f, x, G + 0.08f, k * 0.6f, 0, f > 0 ? 1 : 0, 0.13f * (1 - clamp((t - dur * 0.6f) / 6)), 0, t, k + 2);
        for (int i = 0; i < 6; i++) { int row = i == 0 ? 0 : i < 3 ? 1 : 2; float px = L * 0.62f + row * 0.7f, pz = (i - (row == 0 ? 0 : row == 1 ? 1.5f : 4)) * 0.75f, hit = Math.max(0, t - 2 - dur * 0.6f * (px - 1.9f) / (L - 1.9f)), side = pz >= 0 ? 1 : -1; put(m, PIN, px + 0.22f * hit, G + 0.02f + Math.max(0, 0.28f * hit - 0.018f * hit * hit), pz + side * 0.2f * hit, 0.04f * ease(clamp((t - i * 0.4f) / 4)) * out, 0, -hit * side * 0.35f); if (row == 0) flash(m, px, G + 0.8f, 0, 1.0f, hit - 0.2f, SUN, SCARLET, 3); } }
    /** Snare Roll: a d20 flung; where it lands a cage of its edges and ropes holds the foe. */
    private static void snare(MagicMesh m, float t, float dur, float len) { float L = Math.max(4, Math.min(8, len)), out = fade(t, dur, 4), e = t - 9; fly(m, FATED, true, t - 1, 8, 1.6f, -0.45f, 0.65f, L, 0.95f, 0, 0.8f, 0.55f * out, 1 + 6); trail(m, t - 1, 8, 1.6f, -0.45f, 0.65f, L, 0.95f, 0, 0.8f, 0.14f, 0, t); if (e < 0) return; float in = ease(clamp(e / 4)); for (int i = 0; i < 6; i++) { float a = TAU * i / 6; line(m, L, 0.8f, 0, L + cos(a) * 1.05f, G + 0.1f, sin(a) * 1.05f, 0.35f, in, 0.08f * out, i % 2 * 1, t, i); } ring(m, L, G + 0.1f, 0, 1.05f * in, 0.12f * out, 0); ring(m, L, -0.55f, 0, mix(1.4f, 0.55f, in), 0.09f * out, 1); flash(m, L, 0.9f, 0, 0.8f, e, SUN, VIOLET, 2); }
    /** Reroll: the bad die falls away black; an arrow turns round him and a bright one rises. */
    private static void rerolled(MagicMesh m, float t, float dur) { float out = fade(t, dur, 8), in = ease(clamp(t / 5)); boolean own = own(m, 0, 0); float x = own ? 3.4f : 0, R = own ? 2.4f : 1.1f;
        d20(m, FUMBLE, x + 0.1f * t, 1.6f - 0.02f * t * t, own ? 1.6f : 0.8f, 0.6f * (1 - clamp((t - 8) / 5)), 1, t * 0.25f, t * 0.2f, 0);
        d20(m, CRITD, x, mix(-0.4f, own ? 1.5f : 1.9f, ease(clamp((t - 9) / 8))), 0, 0.7f * ease(clamp((t - 9) / 5)) * out, 20, 4 * (1 - ease(clamp((t - 9) / 12))), 0, t * 0.04f);
        for (int k = 0; k < 2; k++) put(m, ARROW, 0, -0.4f + 0.6f * k, 0, R / 20 * in * out, -t * 0.25f + k * PI, 0);
        for (int i = 0; i < 3; i++) line(m, cos(TAU * i / 3) * R * 0.7f, G, sin(TAU * i / 3) * R * 0.7f, cos(TAU * i / 3 + 2) * R * 0.5f, 1.2f, sin(TAU * i / 3 + 2) * R * 0.5f, 0, ease(clamp((t - 10 - i) / 8)), 0.09f * out, 3, t, i);
        flash(m, x, 1.4f, 0, 1.0f, t - 15, SUN, GOLD, 2); }
    /** Craps Table: the green table opens at the spot, two dice keep tumbling over it, chips stacked round. */
    private static void craps(MagicMesh m, float t, float dur, float r) { float out = fade(t, dur, 8), in = ease(clamp(t / 6)), R = Math.max(2.6f, Math.min(3.6f, r)); put(m, TABLE, 0, 0.04f, 0, R / 40 * in * out, 0, 0); ring(m, 0, 0.16f, 0, R * 1.06f * in, 0.13f * out, 1);
        for (int i = 0; i < 2; i++) { float T = 16, e = (t + i * 8) % T, q = e / T, a = 2.4f * ((int) ((t + i * 8) / T)) + i * PI, x = cos(a) * R * 0.55f * (1 - 2 * q), z = sin(a) * R * 0.55f * (1 - 2 * q); if (own(m, 0, 0)) x = Math.abs(x) + 1.6f; d6(m, i == 0 ? RED : IVORY, x, 0.45f + 1.9f * sin(PI * q), z, 0.62f * in * out, 1 + (int) ((t + i * 8) / T + i * 3) % 6, q < 0.75f ? (0.75f - q) * 9 : 0, q < 0.75f ? (0.75f - q) * 5 : 0, i); if (e < 4 && t > 6) ring(m, x, 0.18f, z, 0.3f + e * 0.3f, 0.09f * (1 - e / 4), 3); }
        for (int i = 0; i < 6; i++) { float a = TAU * i / 6 + 0.3f; if (own(m, 0, 0) && cos(a) < -0.5f) continue; for (int k = 0; k < 2 + i % 3; k++) chip(m, i, cos(a) * R * 0.86f, 0.16f + 0.1f * k + Math.max(0, 1 - clamp((t - i - k) / 5)) * 1.5f, sin(a) * R * 0.86f, 0.42f * in * out, 0, 0); }
        for (float e0 = 10; e0 < dur - 10; e0 += 10) { float e = t - e0; if (e > 0 && e < 9) ring(m, 0, 0.2f, 0, R * e / 9, 0.14f * (1 - e / 9), 0); } }
    /** Rain of Dice: five dice go up and come down on their foes. */
    private static void rain(MagicMesh m, float t, float dur, float len) { float L = Math.max(6, len), out = fade(t, dur, 4); if (out <= 0) return; for (int i = 0; i < 5; i++) { float e = t - i * 1.6f, z = (i - 2) * 1.2f, x = L - (i % 2) * 1.5f; PaintFigure f = i % 3 == 0 ? RED : i % 3 == 1 ? IVORY : GOLDEN; fly(m, f, false, e, 13, 1.4f, -0.3f, 0.6f, x, -0.6f, z, 2.6f + 0.3f * (i % 2), 0.45f * out, 1 + i); trail(m, e, 13, 1.4f, -0.3f, 0.6f, x, -0.6f, z, 2.6f + 0.3f * (i % 2), 0.11f, i % 3 == 0 ? 2 : i % 3 == 1 ? 3 : 1, t); } }
    private static void pelt(MagicMesh m, float t, float dur) { float out = fade(t, dur, 6), fall = clamp(t / 4); d6(m, GOLDEN, 0, mix(3.5f, 1.3f, fall * fall) + 0.5f * sin(PI * clamp((t - 4) / 6)), 0, 0.55f * out, 6, 3 * (1 - fall), 0, 0.6f); float e = t - 4; flash(m, 0, 0.5f, 0, 0.9f, e, SUN, VIOLET, 2); ring(m, 0, G + 0.1f, 0, 1.3f * ease(clamp(e / 6)), 0.16f * (1 - clamp(e / 10)), 0); cubes(m, 0, 0.9f, 0, e, 12, 12, 0.15f, VIOLET, 3); }
    /** All-or-Nothing Jackpot: 0-30 the table of the whole field; 30-100 chips and dice rise, a great d20 above; 100-130 still; 130 it drops, shows 1 and everything bursts red. */
    private static void jackpot(MagicMesh m, float t, float dur, float r) {
        float after = t - 130, end = fade(t, dur, 28), tm = t < 100 ? t : t < 130 ? 100 : t - 30; boolean own = own(m, 0, 0), lo = m.detail() < 0.6f; float R = Math.max(9, Math.min(12, r * 0.75f));
        put(m, TABLE, 0, 0.04f, 0, R / 40 * ease(clamp(t / 28)) * end, 0, 0); for (int k = 0; k < 2; k++) ring(m, 0, 0.2f + 0.05f * k, 0, R * (1.05f - 0.3f * k) * ease(clamp((t - k * 8) / 26)) * end, 0.25f * end, k == 0 ? 1 : 0);
        for (int i = 0; i < 8; i++) { float a = TAU * i / 8 + 0.39f, x = cos(a) * R * 0.85f, z = sin(a) * R * 0.85f; for (int k = 0; k < (lo ? 2 : 3); k++) chip(m, i, x, 0.3f + 0.35f * k + Math.max(0, 1 - clamp((tm - 16 - i * 2 - k * 4) / 8)) * 4, z, 1.5f * end * clamp((tm - 16 - i * 2 - k * 4) / 3), 0, 0); }
        for (int i = 0, c = lo ? 6 : 9; i < c; i++) { float a = TAU * i / c + tm * 0.02f, d = R * 0.55f, up = ease(clamp((tm - 36 - i * 4) / 18)); if (up <= 0) continue; float fall = clamp((after - 6 - i % 3 * 8) / 8); d6(m, i % 3 == 0 ? RED : i % 3 == 1 ? IVORY : GOLDEN, cos(a) * d, mix(up * (3.5f + i % 3), 0.7f, fall * fall), sin(a) * d, 1.2f * up * end, 1, (1 - fall) * (tm * 0.07f + i), (1 - fall) * tm * 0.05f, i); if (fall >= 1) flash(m, cos(a) * d, 0.8f, sin(a) * d, 1.4f, after - 14 - i % 3 * 8, SUN, SCARLET, i); }
        float big = ease(clamp((tm - 50) / 45)); if (big > 0.02f) { float drop = ease(clamp(after / 6)), x = own ? 9 : 0, y = mix(own ? 5.5f : 8.5f, own ? 2.5f : 2.6f, drop * drop), still = drop; d20(m, after >= 6 ? FUMBLE : FATED, x, y, 0, (own ? 3.0f : 4.2f) * big * end, after >= 6 ? 1 : 13, (1 - still) * tm * 0.06f, (1 - still) * tm * 0.045f, 0); }
        if (after >= 6) for (int k = 0; k < 3; k++) { float e = after - 6 - k * 10; if (e >= 0 && e < 22) { ring(m, 0, 0.3f, 0, R * 1.15f * ease(e / 17), 0.7f * (1 - e / 22), k == 1 ? 1 : 2); cubes(m, own ? 9 : 0, 2.0f, 0, e, 22, lo ? 12 : 20, 0.45f, SCARLET, k); } }
    }
}
