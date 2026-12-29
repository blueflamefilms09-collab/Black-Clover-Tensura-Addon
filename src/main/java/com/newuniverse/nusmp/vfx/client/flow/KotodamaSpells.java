package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Kotodama Magic: a spoken word stands in the air in great blocky letters of our own alphabet, black mana with a violet lip, and what was said happens at once. */
final class KotodamaSpells extends MagicArt {
    private static final String[] PAGES = {"halt", "shatter", "heal", "underworld", "trident", "demon_swords", "seal", "reject", "fall", "reveal", "sleep", "petrify", "cower", "banish", "reverse", "drain", "ultimate_kotodama"};
    private static final int HALT = 0, SHATTER = 1, HEAL = 2, SLUDGE = 3, TRIDENT = 4, SWORDS = 5, SEAL = 6, REJECT = 7, FALL = 8, REVEAL = 9, SLEEP = 10, PETRIFY = 11, COWER = 12, BANISH = 13, REVERSE = 14, DRAIN = 15, ULTIMATE = 16;
    @Override String[] pages() { return PAGES; }
    private static final float HX = 0.70f, HY = -0.34f, HZ = 0.36f;
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        clear(); G = -1.55f; boolean said = Math.abs(len - 3.8f) < 0.07f && p > 0.42f;
        if (!said && spell == SHATTER) { if (p < 0.5f || len > 1.6f) homing(m, t, dur, len); }
        else if (!said && spell == SWORDS) thrownSword(m, t, dur, len);
        else if (!said && spell == DRAIN) siphon(m, t, dur, len);
        else word(m, spell, t, dur);
        return true;
    }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        clear(); G = 0.03f; switch (spell) {
            case HALT -> stakes(m, t, dur, r); case SHATTER -> dome(m, t, dur, r); case HEAL -> mend(m, t, dur, r); case SLUDGE -> underworld(m, t, dur, r); case TRIDENT -> trident(m, t, dur, r); case SWORDS -> swordRain(m, t, dur, r); case SEAL -> lockRing(m, t, dur, r); case REJECT -> strikeOut(m, t, dur, r);
            case FALL -> tablets(m, t, dur, r); case REVEAL -> greatEye(m, t, dur, r); case SLEEP -> lullaby(m, t, dur, r); case PETRIFY -> stone(m, t, dur, r); case COWER -> dread(m, t, dur, r); case BANISH -> gale(m, t, dur, r); case REVERSE -> mirrors(m, t, dur, r); case DRAIN -> vortex(m, t, dur, r); case ULTIMATE -> endWord(m, t, dur, r); default -> { return false; }
        } return true;
    }
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        clear(); G = -0.95f; switch (spell) { case SEAL -> padlock(m, t, dur, p); case BANISH -> sendBack(m, t, dur, p); case HALT, SLEEP, PETRIFY, SWORDS, SLUDGE -> soulBreak(m, t, dur, p); default -> { return false; } } return true;
    }
    @Override float blow(int spell, float dur) { return spell == ULTIMATE && dur > 180 ? 130 : spell == FALL ? 9 : spell == HALT ? 7 : -1; }

    // ------------------------------------------------------------------ the kit of this magic
    static final int WHITE = 0xFFFFFFFF, INK = 0xFF0B0A10, DUST = 0xFF8E7F70, MUD = 0xFF5A4238;
    static final float TAU = 6.2832f, PI = 3.1416f;
    static final int KIT = picture("magic_kit_kotodama");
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
    private static final PaintFigure FORK = figure("kotodama_trident"), SWORD = figure("kotodama_sword"), HAND = figure("kotodama_hand"), DREAD = figure("kotodama_devil"), EYE = figure("kotodama_eye"), LOCK = figure("kotodama_lock"), STAKE = figure("kotodama_stake");
    private static PaintFigure figure(String name) { return new PaintFigure(name, KIT); }
    private static void clear() { n = 0; g = 0; TEAR = 0; HAIR = 0.72f; MAT = 0; PaintFigure.rest(); }
    private static final int VIOLET = 0xFF8A4CFF, PALE = 0xFFE4D8FF, DUSK = 0xFF34206A, NIGHT = 0xFF130C22;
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
    // ------------------------------------------------------------------ the alphabet
    private static final int[] LETTERS = {4, 7, 4, 6, 7, 6, 4, 6, 4, 6, 5, 7, 5, 6, 7, 5, 3};
    private static final int[][] GLYPHS = {
            {2,0,3,7, 0,6,5,7, 0,0,2,1, 4,3,5,5}, {0,0,1,7, 1,6,4,7, 4,4,5,6, 1,3,4,4, 4,0,5,2}, {0,5,5,6, 2,0,3,5, 0,0,1,3, 4,0,5,3, 2,6,3,7}, {0,0,5,1, 4,1,5,6, 1,6,5,7, 0,3,1,6, 2,3,4,4},
            {0,0,1,5, 4,2,5,7, 0,4,5,5, 2,6,3,7, 2,0,3,2}, {0,6,5,7, 0,0,1,6, 1,0,4,1, 3,2,5,3, 4,4,5,6}, {2,0,3,7, 0,4,2,5, 3,2,5,3, 0,6,1,7, 4,0,5,1}, {0,1,1,7, 1,0,2,1, 3,0,5,1, 4,1,5,7, 2,4,3,7},
            {0,6,5,7, 0,3,5,4, 0,0,5,1, 4,4,5,6, 0,1,1,3}, {0,0,1,7, 4,0,5,4, 1,4,4,5, 3,5,4,7, 2,1,3,2}, {1,6,4,7, 0,4,1,6, 4,4,5,6, 2,0,3,5, 0,1,5,2}, {0,0,1,4, 0,5,1,7, 1,3,5,4, 3,4,4,7, 4,0,5,2},
            {0,6,3,7, 4,5,5,7, 2,2,3,6, 0,0,5,1, 0,2,1,4}, {0,2,5,3, 1,3,2,7, 3,4,4,6, 2,0,3,2, 4,0,5,1}, {0,0,1,7, 1,6,5,7, 2,2,5,3, 4,0,5,2}, {4,0,5,7, 0,5,4,6, 0,2,1,5, 1,0,3,1, 2,3,3,4}};
    /** A letter of blocks, centre (x, y, z), its row running along (rx, rz), cell size c; {@code apart} blows it to pieces. */
    private static void glyph(MagicMesh m, int id, float x, float y, float z, float rx, float rz, float c, float apart, int tone) {
        if (c < 0.008f) return; int[] g2 = GLYPHS[id & 15]; float nx = rz, nz = -rx;
        for (int i = 0; i < g2.length; i += 4) { float u = ((g2[i] + g2[i + 2]) * 0.5f - 2.5f) * c, v = ((g2[i + 1] + g2[i + 3]) * 0.5f - 3.5f) * c, hw = (g2[i + 2] - g2[i]) * 0.5f * c, hh = (g2[i + 3] - g2[i + 1]) * 0.5f * c, au = u * (1 + apart), av = v * (1 + apart), k = 1 - 0.6f * clamp(apart);
            block(m, x + rx * au + nx * (rnd(i, id) - 0.5f) * apart, y + av, z + rz * au + nz * (rnd(i, id + 1) - 0.5f) * apart, rx, 0, rz, 0, 1, 0, hw * 2 * k, hh * 2 * k, c * 0.9f * k, OWN, OWN, tone); }
    }
    private static int toneOf(int spell) { return spell == HEAL || spell == REVEAL ? WHITE : spell == PETRIFY ? 0xFFC8C4D0 : spell == COWER ? 0xFFFF9AD8 : spell == ULTIMATE ? 0xFFF0D8FF : 0xFFE8E0FF; }
    /** The word said: its letters snap into the air one by one before the mouth, hang, and are driven outward, breaking into pieces. */
    private static void word(MagicMesh m, int spell, float t, float dur) {
        int many = LETTERS[spell]; float go = ease(clamp((t - dur * 0.55f) / (dur * 0.4f))), x = 3.0f + 2.6f * go, y = 0.62f + 0.25f * go, c = 0.043f, step = 7.4f * c;
        for (int i = 0; i < many; i++) { float born = i * 1.1f, q = clamp((t - born) / 3); if (q <= 0 || go >= 1) continue; float z = (i - (many - 1) * 0.5f) * step * (1 + 0.5f * go), pop = 1 + 0.7f * (1 - q), jolt = q < 1 ? 0 : 0.03f * sin(t * 2.3f + i * 2);
            glyph(m, spell * 3 + i * 5 + 1, x - 0.4f * (1 - q), y + jolt, z, 0, 1, c * pop * (1 - 0.3f * go), go * go * 2.2f, toneOf(spell));
            if (q < 1) flash(m, x + 0.1f, y, z, 0.4f, t - born, PALE, VIOLET, i); }
        for (int k = 0; k < 3; k++) { float e = clamp((t - 2 - k * 3) / 12); if (k != 1 && e > 0 && e < 1) { n = 0; for (int i = 0; i <= 14; i++) { float a = -1.1f + 2.2f * i / 14, R = 0.5f + 1.6f * e; to(1.4f + 2.0f * e + 0.5f * cos(a), -0.1f + sin(a) * R * 0.6f - 0.3f * (k - 1), (k - 1) * R, 0.07f * (1 - e) * sin(PI * i / 14)); } MAT = k == 1 ? 2 : 0; rope(m, 2, t, 0, k, WHITE, true); MAT = 0; } }
    }

    // ------------------------------------------------------------------ parts
    private static void shock(MagicMesh m, float x, float z, float R, float h, float tear, float ph, int mat, int salt) { if (tear >= 1 || h <= 0.02f) return; TEAR = tear; MAT = mat; h *= own(m, x, z) ? 0.5f : 1; crest(m, x, z, R, h, 9, 0.25f, ph, salt); TEAR = 0; MAT = 0; }
    private static void cube(MagicMesh m, float x, float y, float z, float s, float a, int tone) { if (s < 0.015f) return; block(m, x, y, z, cos(a), 0, sin(a), -sin(a) * 0.5f, 0.87f, cos(a) * 0.5f, s, s, s, OWN, OWN, tone); }
    /** Word-cubes thrown out of a point. */
    private static void burstCubes(MagicMesh m, float x, float y, float z, float e, float life, int many, float speed, float size, int salt) { if (e < 0 || e >= life) return; for (int i = 0, k = m.some(many, many / 2); i < k; i++) { float a = TAU * rnd(i, salt), up = rnd(i, salt + 1) * 1.4f - 0.3f, v = speed * (0.4f + rnd(i, salt + 2)); cube(m, x + cos(a) * v * e, Math.max(G + 0.04f, y + up * v * e - 0.012f * e * e), z + sin(a) * v * e, size * (1 - e / life), e * 0.3f + i, i % 3 == 0 ? PALE : 0xFFB090FF); } }
    /** A flat figure of the floor: two squares turned against each other. */
    private static void sigil(MagicMesh m, float y, float R, float wide, float turn, int mat) { if (R < 0.1f || wide < 0.004f) return; for (int k = 0; k < 2; k++) { n = 0; for (int i = 0; i <= 4; i++) { float a = turn + PI / 4 * k + PI / 2 * i; to(cos(a) * R, y + 0.004f * k, sin(a) * R, wide); } MAT = mat; rope(m, 2, 0, 0, k + 1, WHITE, true); MAT = 0; } }
    private static void link(MagicMesh m, float x, float y, float z, float dx, float dz, float r, int i) { if (r < 0.02f) return; n = 0; for (int k = 0; k <= 6; k++) { float w = TAU * (k % 6) / 6; to(x + dx * cos(w) * r - dz * (i % 2 == 0 ? 0 : sin(w) * r * 0.6f), y + sin(w) * r * (i % 2 == 0 ? 0.7f : 0.2f), z + dz * cos(w) * r + dx * (i % 2 == 0 ? 0 : sin(w) * r * 0.6f), r * 0.3f); } MAT = 1; rope(m, 2, 0, 0, 1, WHITE, true); MAT = 0; }
    private static void chain(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float upto, float r, float sag) { float l = far(x1 - x0, y1 - y0, z1 - z0); if (l < 0.1f) return; int c = m.some(Math.min(8, (int) (l / (r * 2.2f)) + 2), 5); float dx = (x1 - x0) / l, dz = (z1 - z0) / l; for (int i = 0; i < c; i++) { float q = (i + 0.5f) / c; if (q > upto) break; link(m, mix(x0, x1, q), mix(y0, y1, q) - sag * sin(PI * q), mix(z0, z1, q), dx, dz, r, i); } }
    /** Twisting strands of mana. */
    private static void strand(MagicMesh m, float x, float z, float y0, float y1, float R0, float R1, float a0, float turns, float w, float upto, float t, int mat) { if (upto < 0.05f || w < 0.005f) return; n = 0; int c = m.some(18, 10); for (int i = 0; i <= c; i++) { float q = upto * i / c, a = a0 + q * turns, R = mix(R0, R1, q); to(x + cos(a) * R, mix(y0, y1, q), z + sin(a) * R, w * sin(PI * (0.08f + 0.84f * i / c))); } MAT = mat; rope(m, 2, t, 0.4f, (int) (a0 * 7), WHITE, true); MAT = 0; }
    private static float R(float r) { return Math.max(3.0f, Math.min(6.0f, r * 0.7f)); }

    // ------------------------------------------------------------------ what each word does
    /** Halt: great square nails fall in a ring and chains run between them. */
    private static void stakes(MagicMesh m, float t, float dur, float r) {
        float out = clamp((t - dur + 8) / 8), R = R(r); int c = 7; for (int i = 0; i < c; i++) { float a = TAU * (i + 0.5f) / c, x = cos(a) * R, z = sin(a) * R, land = 5 + i * 0.5f, f = clamp((t - i * 0.5f) / 5), y = G + 4.5f * (1 - f * f); if (t < i * 0.5f || out >= 1) continue; place(m, STAKE, x, y - 0.1f - 1.8f * out, z, -sin(a), 0, cos(a), 0, 1, 0, 0.052f, WHITE); float e = t - land; flash(m, x, G + 0.2f, z, 0.7f, e, PALE, VIOLET, i); if (e >= 0 && e < 10) dust(m, x, G + 0.2f, z, 0.3f + 0.05f * e, i, 0.6f * (1 - e / 10)); rubble(m, x, z, e, dur - 14, 3, 0.7f, 0.6f, 0.11f, i + 3); scar(m, x, z, 0.9f, e, 1 - out, 4, i);
            float a2 = TAU * (i + 1.5f) / c; chain(m, x, G + 1.25f, z, cos(a2) * R, G + 1.25f, sin(a2) * R, clamp((t - 9 - i * 0.4f) / 6) * (1 - out), 0.17f, 0.25f); }
        sigil(m, G + 0.05f, R * 0.9f, 0.05f * ease(clamp(t / 6)) * (1 - out), t * 0.01f, 0); shock(m, 0, 0, 0.5f + R * ease(clamp((t - 7) / 9)), 0.5f * clamp((t - 7) / 2) * (1 - clamp((t - 9) / 10)), clamp((t - 12) / 7), t, 0, 2);
    }
    /** Shatter: everything flying at him breaks on a shell of black glass and returns to him as motes. */
    private static void dome(MagicMesh m, float t, float dur, float r) {
        float grow = ease(clamp(t / 6)), br = t - 12, R = 2.6f * grow; boolean own = own(m, 0, 0);
        for (int i = 0, c = m.some(26, 16); i < c; i++) { float a = TAU * i / c * 3 + i, h = 0.1f + 0.8f * rnd(i, 4), y = G + 0.9f + sin((h - 0.35f) * 2) * R, q = cos((h - 0.35f) * 2) * R, x = cos(a) * q, z = sin(a) * q, e = br - rnd(i, 7) * 6; if (own && x > 1.2f && Math.abs(y - 1.6f) < 0.9f && Math.abs(z) < 1.2f) continue;
            float k = e < 0 ? 0 : e; x *= 1 + 0.07f * k; z *= 1 + 0.07f * k; y = Math.max(G + 0.05f, y + 0.02f * k - 0.012f * k * k); float s = 0.34f * grow * (1 - clamp(k / 14)); if (s > 0.03f) block(m, x, y, z, -sin(a + k * 0.2f), 0, cos(a + k * 0.2f), 0, cos(k * 0.3f), sin(k * 0.3f), s, s * (0.8f + rnd(i, 2)), 0.05f, OWN, OWN, 0xFFC8B0FF); }
        for (int i = 0; i < 6; i++) { float a = TAU * i / 6; strand(m, 0, 0, G + 0.1f, G + (own ? 1.0f : 2.6f), 2.6f, own ? 1.6f : 0.2f, a + t * 0.04f, 1.2f, 0.06f * (1 - clamp((t - 14) / 6)), grow, t, i % 2 * 2); }
        for (int i = 0, c = m.some(18, 10); i < c; i++) { float q = clamp((t - 16 - rnd(i, 5) * 8) / 12); if (q <= 0 || q >= 1) continue; float a = TAU * rnd(i, 6), d = 3.6f * (1 - ease(q)) + 0.25f; cube(m, cos(a) * d, G + 0.5f + rnd(i, 8) * 1.6f, sin(a) * d, 0.12f * sin(PI * q) + 0.03f, q * 6 + i, PALE); }
        clink(m, 0, G + 2.6f, 0, 1.2f, br); shock(m, 0, 0, 1 + 3.0f * ease(clamp(br / 10)), 0.6f * clamp(br / 2) * (1 - clamp(br / 12)), clamp((br - 5) / 7), t, 1, 3);
    }
    private static void clink(MagicMesh m, float x, float y, float z, float r, float e) { flash(m, x, y, z, r, e, WHITE, VIOLET, 3); burstCubes(m, x, y, z, e, 12, 9, 0.16f, 0.11f, 9); }
    /** Heal: a halo comes down over him and pale strands climb; crosses of light rise. */
    private static void mend(MagicMesh m, float t, float dur, float r) {
        float out = clamp((t - dur + 8) / 8), in = ease(clamp(t / 8)); boolean own = own(m, 0, 0); float R = own ? 2.2f : 1.1f;
        for (int k = 0; k < 2; k++) { float y = G + (k == 0 ? (own ? 2.3f : 2.7f) : 0.06f); hoop(m, 0, y - (k == 0 ? 0.4f * (1 - in) : 0), 0, 0, 1, 0, R * (k == 0 ? 0.75f : 1.15f) * in, 0.02f, 6, t * 0.1f, 0.07f * (1 - out)); }
        for (int i = 0; i < 4; i++) strand(m, 0, 0, G + 0.05f, G + (own ? 1.1f : 2.5f), R, R * (own ? 0.9f : 0.55f), TAU * i / 4 + t * 0.09f, 2.4f, (own ? 0.05f : 0.09f) * (1 - out), clamp(t / 14), t, i % 2 == 0 ? 2 : 0);
        for (int i = 0, c = m.some(16, 9); i < c; i++) { float q = (t * 0.035f + rnd(i, 2)) % 1, a = TAU * i / c, d = R * (0.8f + 0.9f * rnd(i, 4)), x = cos(a) * d, z = sin(a) * d, y = G + 0.2f + 2.3f * q, s = 0.17f * sin(PI * q) * in * (1 - out); if (s < 0.02f) continue; float ex = m.eye(2) - z, ez = -(m.eye(0) - x), l = 1 / Math.max(1e-4f, far(ex, 0, ez)); ex *= l; ez *= l; block(m, x, y, z, ex, 0, ez, 0, 1, 0, s * 0.55f, s * 2, s * 0.3f, OWN, OWN, WHITE); block(m, x, y, z, ex, 0, ez, 0, 1, 0, s * 2, s * 0.55f, s * 0.3f, OWN, OWN, WHITE); }
        flash(m, 0, G + (own ? 2.3f : 2.4f), 0, 1.4f, t - 6, WHITE, PALE, 2); shock(m, 0, 0, 0.5f + 2.6f * ease(clamp((t - 8) / 14)), 0.3f * clamp((t - 8) / 2) * (1 - clamp((t - 14) / 10)), clamp((t - 14) / 8), t, 2, 5);
    }
    /** Devour: the floor opens into underworld matter; hands reach up out of it and pull. */
    private static void underworld(MagicMesh m, float t, float dur, float r) {
        float out = clamp((t - dur + 24) / 24), grow = ease(clamp(t / 16)), R = R(r) * grow * (1 - 0.5f * out); if (R > 0.2f) { for (int k = 0; k < 3; k++) { n = 0; int c = 22; for (int i = 0; i <= c; i++) { float a = TAU * (i % c) / c + k * 0.3f, q = R * (1 - 0.3f * k) * (1 + 0.12f * sin(a * 5 + k * 2 + t * 0.07f) + 0.07f * sin(a * 9 - t * 0.11f)); to(cos(a) * q, G + 0.04f + 0.05f * k, sin(a) * q, (k == 0 ? 0.22f : 0.16f) * (1 - out)); } MAT = k == 1 ? 0 : 1; rope(m, 2, t, 0.3f, k, WHITE, true); MAT = 0; } block(m, 0, G + 0.01f, 0, 1, 0, 0, 0, 1, 0, R * 1.0f, 0.02f, R * 1.0f, OWN, OWN, 0xFF605080); block(m, 0, G + 0.015f, 0, 0.707f, 0, 0.707f, 0, 1, 0, R * 1.05f, 0.02f, R * 1.05f, OWN, OWN, 0xFF483868); }
        boolean own = own(m, 0, 0); for (int i = 0; i < 7; i++) { float a = TAU * i / 7 + 0.45f, d = R(r) * (0.45f + 0.4f * rnd(i, 3)), up = ease(clamp((t - 8 - i * 2) / 10)) * (1 - out), sway = sin(t * 0.09f + i * 2); if (up < 0.03f) continue; float x = cos(a) * d, z = sin(a) * d, grab = 25 + 30 * sin(t * 0.2f + i); for (int f = 2; f < 12; f++) HAND.bend(f, grab * 0.6f, 0, 0); place(m, HAND, x, G - 1.3f * (1 - up), z, -sin(a), 0, cos(a), -cos(a) * 0.15f * sway, 1, -sin(a) * 0.15f * sway, own ? 0.046f : 0.040f, WHITE); PaintFigure.rest(); }
        for (int i = 0, c = m.some(12, 6); i < c; i++) { float q = (t * 0.02f + rnd(i, 5)) % 1, a = TAU * rnd(i, 6), d = R * 0.85f * rnd(i, 7); if (t > 10) cube(m, cos(a) * d, G + 1.1f * q, sin(a) * d, 0.16f * (1 - q) * (1 - out), q * 4 + i, 0xFFB090FF); }
    }
    /** Trident: a black rift opens before him and the otherworld trident stands up out of it. */
    private static void trident(MagicMesh m, float t, float dur, float r) {
        float out = clamp((t - dur + 6) / 6), up = ease(clamp((t - 4) / 12)), x = 2.6f, z = own(m, 0, 0) ? 1.5f : 0.9f; if (out >= 1) return; float open = ease(clamp(t / 6)) * (1 - clamp((t - 24) / 8));
        for (int k = 0; k < 2; k++) { n = 0; for (int i = 0; i <= 16; i++) { float a = TAU * (i % 16) / 16; to(x + cos(a) * (0.9f - 0.3f * k) * open, G + 0.06f + 0.04f * k, z + sin(a) * (0.9f - 0.3f * k) * open, 0.13f * open); } MAT = k; rope(m, 2, t, 0.4f, k, WHITE, true); MAT = 0; }
        if (up > 0.02f) place(m, FORK, x, G - 3.0f * (1 - up) + 0.15f * up + 0.06f * sin(t * 0.2f), z, 0, 0, -1, 0, 1, 0, 0.036f * (1 - out), WHITE);
        for (int i = 0; i < 3; i++) strand(m, x, z, G + 0.1f, G + 2.6f, 0.75f, 0.2f, TAU * i / 3 + t * 0.2f, 4f, 0.06f * (1 - out), clamp((t - 6) / 10), t, i == 0 ? 2 : 0);
        for (int i = 0; i < 4 && t > 14; i++) { float a = TAU * rnd(i, (int) (t / 3)); trace(m, x, G + 2.3f, z, x + cos(a) * 0.9f, G + 1.2f + rnd(i, 3 + (int) (t / 3)) * 1.6f, z + sin(a) * 0.9f, 0.22f, t, 0.04f * (1 - out), 6, i); }
        flash(m, x, G + 2.4f, z, 1.0f, t - 16, WHITE, VIOLET, 4); burstCubes(m, x, G + 0.2f, z, t - 5, 14, 10, 0.1f, 0.14f, 11); rubble(m, x, z, t - 5, dur - 10, 8, 0.9f, 0.8f, 0.13f, 4);
    }
    /** Swords: a storm of demon swords falls on the place. */
    private static void swordRain(MagicMesh m, float t, float dur, float r) {
        float out = clamp((t - dur + 10) / 10), R = Math.max(1.8f, Math.min(3.5f, r * 0.5f)); hoop(m, 0, G + 5.6f, 0, 0, 1, 0, R * ease(clamp(t / 6)), 0.12f, 9, t * 0.15f, 0.16f * (1 - clamp((t - 30) / 8))); sigil(m, G + 5.6f, R * 0.7f * ease(clamp(t / 6)), 0.06f * (1 - clamp((t - 30) / 8)), t * 0.05f, 2);
        for (int i = 0, c = m.some(7, 5); i < c; i++) { float a = i * 2.4f, d = R * (float) Math.sqrt((i + 0.5f) / c), x = cos(a) * d, z = sin(a) * d, born = 5 + i * 2.2f, f = clamp((t - born) / 5), y = G + 5.6f - 4.3f * f * f; if (t < born || out >= 1) continue; along(m, SWORD, x, y + 1.9f * 0, z, 0.06f * (rnd(i, 3) - 0.5f), -1, 0.06f * (rnd(i, 4) - 0.5f), a, 0.038f * (1 - out)); if (f < 1) smearDown(m, x, y, z, i, t); float e = t - born - 5; flash(m, x, G + 0.2f, z, 0.8f, e, PALE, VIOLET, i); if (e >= 0 && e < 12 && i % 2 == 0) shock(m, x, z, 0.2f + 0.08f * e, 0.5f * (1 - e / 12), clamp((e - 5) / 7), t, 0, i); rubble(m, x, z, e, dur - born - 8, 3, 0.6f, 0.7f, 0.1f, i); scar(m, x, z, 0.7f, e, 1 - out, 3, i); }
    }
    private static void smearDown(MagicMesh m, float x, float y, float z, int i, float t) { n = 0; for (int k = 0; k <= 4; k++) to(x, y + 0.3f + 0.45f * k, z, 0.12f * (1 - k / 4.5f)); MAT = 2; rope(m, 2, t, 0, i, WHITE, true); MAT = 0; }
    /** A weapon with its long axis (the figure's y) along d, the point at the far end; (x, y, z) is the pommel. */
    private static void along(MagicMesh m, PaintFigure f, float x, float y, float z, float dx, float dy, float dz, float roll, float size) { if (size < 0.003f) return; float l = 1 / Math.max(1e-4f, far(dx, dy, dz)); dx *= l; dy *= l; dz *= l; axes(dx, dy, dz); float c = cos(roll), s = sin(roll); place(m, f, x, y, z, AAX * c + BBX * s, AAY * c + BBY * s, AAZ * c + BBZ * s, dx, dy, dz, size, WHITE); }
    private static void thrownSword(MagicMesh m, float t, float dur, float len) {
        float f = clamp((t - 2) / Math.max(5, dur - 8)), x = mix(1.2f, len - 1.9f, f), out = clamp((t - dur + 4) / 4); if (out >= 1) return; along(m, SWORD, x, -0.1f, 0.5f * (1 - f), 1, 0, -0.5f * (1 - f) / len, t * 1.2f, 0.038f * ease(clamp(t / 3)) * (1 - out));
        for (int k = 0; k < 3; k++) { n = 0; for (int i = 0; i <= 10; i++) { float q = Math.max(0, f - 0.35f * (1 - i / 10f)), a = t * 1.2f + q * 14 + k * 2.1f; to(mix(1.2f, len - 1.9f, q) + 0.5f, -0.1f + sin(a) * 0.28f, 0.5f * (1 - q) + cos(a) * 0.28f, 0.06f * i / 10f * (1 - out)); } MAT = k == 0 ? 2 : 0; rope(m, 2, t, 0, k, WHITE, true); MAT = 0; }
        clink(m, len - 0.2f, -0.1f, 0, 1.2f, t - dur + 6);
    }
    /** Seal: a great lock stands over each side of the ring and chains cross between them, snapping shut. */
    private static void lockRing(MagicMesh m, float t, float dur, float r) {
        float out = clamp((t - dur + 8) / 8), R = R(r), shut = clamp((t - 12) / 3); for (int i = 0; i < 5; i++) { float a = TAU * i / 5 + 0.63f, x = cos(a) * R, z = sin(a) * R, q = ease(clamp((t - i) / 6)); if (q <= 0 || out >= 1) continue; LOCK.bend(1, 0, 0, 0); float y = G + 1.0f + 0.1f * sin(t * 0.12f + i) - 0.3f * (1 - q); place(m, LOCK, x, y, z, -sin(a), 0, cos(a), 0, 1, 0, 0.056f * q * (1 - out), WHITE); flash(m, x, y + 0.5f, z, 0.9f, t - 14 - i * 0.5f, PALE, VIOLET, i);
            float b = TAU * ((i + 2) % 5) / 5 + 0.63f; chain(m, x, y + 0.2f, z, cos(b) * R, G + 0.2f, sin(b) * R, clamp((t - 4 - i) / 8) * (1 - out), 0.17f, 0); }
        sigil(m, G + 0.05f, R, 0.06f * ease(clamp(t / 8)) * (1 - out), 0.63f, 0); shock(m, 0, 0, 0.5f + R * ease(clamp((t - 14) / 8)), 0.5f * clamp((t - 14) / 2) * (1 - clamp((t - 18) / 8)), clamp((t - 18) / 7), t, 0, 2);
    }
    private static void padlock(MagicMesh m, float t, float dur, float p) {
        float k = Math.min(1.4f, Math.max(0.8f, p)), q = ease(clamp(t / 4)), out = clamp((t - dur + 6) / 6); if (out < 1) { for (int i = 0; i < 2; i++) { float y = -0.3f + 0.55f * i; for (int j = 0, c = m.some(14, 9); j < c; j++) { float a = TAU * j / c + t * (i == 0 ? 0.08f : -0.08f); link(m, cos(a) * 0.7f * k * (2 - q), y + 0.2f * sin(a + i * 3), sin(a) * 0.7f * k * (2 - q), -sin(a), cos(a), 0.15f * (1 - out), j); } } float ex = m.eye(0), ez = m.eye(2), l = 1 / Math.max(1e-4f, far(ex, 0, ez)); ex *= l; ez *= l; place(m, LOCK, ex * 0.6f, -0.35f, ez * 0.6f, ez, 0, -ex, 0, 1, 0, 0.040f * k * (1 - out), WHITE); } clink(m, 0, 0.2f, 0, 1.0f, t - 5);
    }
    /** Reject: a great cross is struck through the air and every ward around breaks. */
    private static void strikeOut(MagicMesh m, float t, float dur, float r) {
        float out = clamp((t - dur + 8) / 8), R = R(r); float x = own(m, 0, 0) ? 6.0f : 3.4f; for (int k = 0; k < 2; k++) { float f = ease(clamp((t - 1 - k * 4) / 4)), sg = k * 2 - 1; if (f <= 0 || out >= 1) continue; n = 0; for (int i = 0; i <= 12; i++) { float u = f * i / 12; to(x, G + 4.6f - 2.8f * u, sg * (1.5f - 3.0f * u), 0.17f * sin(PI * (0.1f + 0.8f * i / 12f)) * (1 - out)); } MAT = k * 2; rope(m, 3, t, 0, k, WHITE, true); MAT = 0; }
        flash(m, x, G + 3.2f, 0, 1.6f, t - 8, WHITE, VIOLET, 3); burstCubes(m, x, G + 3.2f, 0, t - 8, 16, 16, 0.2f, 0.18f, 5);
        for (int i = 0; i < 8; i++) { float a = TAU * i / 8 + 0.2f, e = t - 10 - (i % 3), d = R * ease(clamp(t / 8)); if (e < 0) { if (t > 2) block(m, cos(a) * d, G + 1.1f, sin(a) * d, -sin(a), 0, cos(a), 0, 1, 0, 0.85f, 1.5f, 0.07f, OWN, OWN, 0xFFC8B0FF); } else for (int j = 0; j < 5 && e < 14; j++) { float v = 0.06f + 0.05f * rnd(j, i); cube(m, cos(a) * (d + v * e) + (rnd(j, i + 1) - 0.5f) * 0.6f, Math.max(G + 0.05f, G + 0.5f + 0.3f * j + 0.06f * e - 0.012f * e * e), sin(a) * (d + v * e) + (rnd(j, i + 2) - 0.5f) * 0.6f, 0.26f * (1 - e / 14), e * 0.3f + j, 0xFFC8B0FF); } }
        sigil(m, G + 0.05f, R, 0.05f * (1 - out) * ease(clamp(t / 6)), t * 0.02f, 0);
    }
    /** Fall: stone words as big as doors are hammered down out of the sky. */
    private static void tablets(MagicMesh m, float t, float dur, float r) {
        float out = clamp((t - dur + 8) / 8), R = R(r); for (int i = 0; i < 6; i++) { float a = TAU * i / 6 + 0.52f, fr = own(m, 0, 0) ? 1.45f : 0.95f, x = cos(a) * R * fr, z = sin(a) * R * fr, born = i * 0.6f, f = clamp((t - born) / 7), y = G + 6.0f * (1 - f * f) + 0.95f - 1.9f * out; if (t < born || out >= 1) continue; float tx = -sin(a), tz = cos(a); block(m, x, y, z, tx, 0, tz, 0, 1, 0, own(m, 0, 0) ? 1.0f : 1.3f, 1.9f, 0.34f, STONE, STONE, WHITE); glyph(m, i * 3 + 2, x - cos(a) * 0.22f, y + 0.1f, z - sin(a) * 0.22f, tx, tz, 0.14f, 0, WHITE);
            float e = t - born - 7; flash(m, x, G + 0.2f, z, 0.9f, e, PALE, VIOLET, i); rubble(m, x, z, e, dur - born - 10, 4, 1.0f, 0.8f, 0.14f, i + 1); scar(m, x, z, 1.3f, e, 1 - out, 5, i); ringDust(m, x, z, 0.8f, e, 14, 4, i); }
        float hit = t - 9; shock(m, 0, 0, 0.6f + R * ease(clamp(hit / 9)), 0.7f * clamp(hit / 2) * (1 - clamp(hit / 12)), clamp((hit - 6) / 6), t, 3, 4); for (int i = 0; i < 8; i++) { float a = TAU * i / 8, d = R * 0.55f, e = (t + i * 3) % 14; if (t > 9 && out < 0.5f) { n = 0; for (int k = 0; k <= 3; k++) to(cos(a) * d, G + 2.6f - 0.16f * e - 0.3f * k, sin(a) * d, 0.05f * (1 - k / 3.5f)); MAT = 2; rope(m, 2, 0, 0, i, WHITE, true); MAT = 0; } }
    }
    /** Reveal: a great eye opens above and its light sweeps the ground. */
    private static void greatEye(MagicMesh m, float t, float dur, float r) {
        float out = clamp((t - dur + 10) / 10), open = ease(clamp((t - 3) / 8)), R = R(r); boolean own = own(m, 0, 0); float x = own ? 5.5f : 2.0f, y = G + (own ? 3.6f : 4.2f), look = 0.5f * sin(t * 0.08f); if (out >= 1) return;
        float fx = -1 * cos(look), fz = sin(look); place(m, EYE, x, y, 0, -fz, 0, fx, 0, Math.max(0.05f, open) * (1 - out), 0, 0.072f * (1 - out * 0.5f), WHITE); flash(m, x - 0.5f, y, 0, 2.2f, t - 10, WHITE, PALE, 3);
        hoop(m, x + 0.3f, y, 0, 1, 0, 0, 1.6f * open, 0.14f, 12, t * 0.1f, 0.09f * (1 - out)); for (int i = 0; i < 5; i++) { float a = TAU * i / 5 + t * 0.045f, d = R * (0.45f + 0.4f * ((i * 3) % 5) / 5f); if (t < 10) continue; n = 0; to(x - 0.4f, y, 0, 0.05f); to((x - 0.4f + cos(a) * d) / 2, (y + G) / 2, sin(a) * d / 2, 0.05f * (1 - out)); to(cos(a) * d, G + 0.1f, sin(a) * d, 0.08f * (1 - out)); MAT = 2; rope(m, 4, t, 0, i, WHITE, false); MAT = 0; hoop(m, cos(a) * d, G + 0.08f, sin(a) * d, 0, 1, 0, 0.55f, 0.03f, 6, t * 0.2f + i, 0.06f * (1 - out)); }
        sigil(m, G + 0.05f, R, 0.05f * ease(clamp(t / 8)) * (1 - out), -t * 0.01f, 2);
    }
    /** Sleep: a crescent hangs over them, soft letters drift and a mist lies on the floor. */
    private static void lullaby(MagicMesh m, float t, float dur, float r) {
        float out = clamp((t - dur + 12) / 12), in = ease(clamp(t / 12)), R = R(r); boolean own = own(m, 0, 0); float x = own ? 5.0f : 0, y = G + (own ? 3.3f : 3.9f) + 0.1f * sin(t * 0.07f);
        for (int k = 0; k < 2; k++) { n = 0; for (int i = 0; i <= 16; i++) { float a = 0.75f + 4.6f * i / 16, rr = (1.0f - 0.22f * k) * in; to(x, y + sin(a) * rr, cos(a) * rr + 0.3f * k, (0.3f - 0.12f * k) * sin(PI * (i + 0.6f) / 17.2f) * (1 - out)); } MAT = k == 0 ? 2 : 0; rope(m, 2, 0, 0, k, WHITE, true); MAT = 0; }
        for (int i = 0, c = m.some(10, 6); i < c; i++) { float q = (t * 0.016f + rnd(i, 2)) % 1, a = TAU * i / c + 0.3f, d = R * (0.45f + 0.5f * rnd(i, 3)); if (t > 6) glyph(m, 10 + i, cos(a) * d + 0.25f * sin(q * 9 + i), G + 0.5f + 2.2f * q, sin(a) * d, -sin(a), cos(a), 0.06f * sin(PI * q) * (1 - out), 0, 0xFFD8C8FF); }
        for (int i = 0; i < 5; i++) { float a = TAU * i / 5 + t * 0.012f, d = R * (0.3f + 0.14f * i); strand(m, 0, 0, G + 0.12f + 0.06f * i, G + 0.2f + 0.08f * i, d, d * 1.08f, a, 2.6f, 0.17f * (1 - out), in, t * 0.4f, i % 2 == 0 ? 0 : 3); }
        shock(m, 0, 0, 0.5f + R * ease(clamp(t / 20)), 0.3f * clamp(t / 4) * (1 - clamp((t - 14) / 12)), clamp((t - 16) / 10), t * 0.3f, 3, 6);
    }
    /** Petrify: stone runs out over the floor and rises in jagged teeth. */
    private static void stone(MagicMesh m, float t, float dur, float r) {
        float out = clamp((t - dur + 8) / 8), R = R(r); boolean own = own(m, 0, 0); for (int ring = 0; ring < 3; ring++) { int c = 6 + ring * 4; float d = R * (0.45f + 0.28f * ring), born = 3 + ring * 4; for (int i = 0; i < c; i++) { float a = TAU * (i + 0.3f * ring) / c, up = ease(clamp((t - born - (i % 3)) / 4)) * (1 - out), h = (0.55f + 0.5f * rnd(i, ring + 1) + 0.25f * ring) * up; if (h < 0.03f || own && ring == 0 && cos(a) > 0.8f) continue; float x = cos(a) * d, z = sin(a) * d, lx = cos(a) * 0.3f, lz = sin(a) * 0.3f;
            for (int k = 0; k < 3; k++) { float w = 0.55f - 0.16f * k, yy = G + h * (0.22f + 0.36f * k); block(m, x + lx * h * k * 0.4f, yy, z + lz * h * k * 0.4f, cos(a + k * 0.5f), 0, sin(a + k * 0.5f), 0, 1, 0, w, h * 0.45f, w, STONE, STONE, k == 2 ? 0xFFD8D0E8 : WHITE); } }
            ringDust(m, 0, 0, d, t - born, 12, 8, ring + 2); }
        shock(m, 0, 0, 0.5f + R * ease(clamp(t / 14)), 0.4f * clamp(t / 3) * (1 - clamp((t - 10) / 8)), clamp((t - 12) / 8), t, 3, 3); sigil(m, G + 0.04f, R * 0.9f, 0.06f * ease(clamp(t / 8)) * (1 - out), 0.2f, 3); rubble(m, 0, 0, t - dur + 9, 9, 14, R * 0.8f, 1.0f, 0.18f, 7);
    }
    /** Cower: horned shadows of dread rise all round and lean in. */
    private static void dread(MagicMesh m, float t, float dur, float r) {
        float out = clamp((t - dur + 10) / 10), R = R(r); boolean own = own(m, 0, 0); for (int i = 0; i < 4; i++) { float a = TAU * i / 4 + (own ? 0.55f : 0.78f), up = ease(clamp((t - 2 - i * 2) / 10)) * (1 - out), lean = 0.18f * ease(clamp((t - 18) / 10)) + 0.04f * sin(t * 0.3f + i); if (up < 0.03f) continue; float x = cos(a) * R, z = sin(a) * R; place(m, DREAD, x, G - 1.6f * (1 - up), z, sin(a), 0, -cos(a), -cos(a) * lean, 1, -sin(a) * lean, 0.052f, 0xFFFFFFFF); for (int k = 0; k < 2; k++) strand(m, x, z, G + 0.05f, G + 2.2f * up, 0.9f, 0.3f, k * PI + t * 0.15f + i, 3f, 0.09f * (1 - out), up, t, k); }
        for (int k = 0; k < 2; k++) { float e = (t - 8 - k * 14); if (e > 0 && e < 16) shock(m, 0, 0, R * (1 - e / 17f) + 0.6f, 0.45f * sin(PI * e / 16), clamp((e - 9) / 7), t, 1, k); } sigil(m, G + 0.05f, R * 1.05f, 0.08f * ease(clamp(t / 8)) * (1 - out), 0.78f, 1);
    }
    /** Banish: a wall of black wind goes out and everything is swept away. */
    private static void gale(MagicMesh m, float t, float dur, float r) {
        float e = clamp(t / 16), R = (own(m, 0, 0) ? 2.8f : 0.8f) + (R(r) + 1.5f) * ease(e), fade = clamp((t - 14) / 12); boolean own = own(m, 0, 0); if (fade < 1) { TEAR = fade; MAT = 1; crest(m, 0, 0, R, (own ? 0.45f : 1.7f) * sin(PI * clamp(e * 0.8f + 0.2f)), 10, 0.3f, t, 2); TEAR = 0; MAT = 0; }
        for (int i = 0; i < 8; i++) { float a = TAU * i / 8 + t * 0.12f; if (fade < 1) strand(m, 0, 0, G + 0.3f + (i % 4) * 0.45f, G + 0.6f + (i % 4) * 0.5f, R * 0.7f, R * 1.15f, a, 1.5f, 0.1f * (1 - fade), clamp(t / 6), t, i % 2 == 0 ? 2 : 0); }
        for (int i = 0, c = m.some(24, 12); i < c; i++) { float a = TAU * rnd(i, 1) + t * 0.09f, d = R * (0.75f + 0.45f * rnd(i, 2)); if (fade < 1) cube(m, cos(a) * d, G + 0.2f + 1.8f * rnd(i, 3), sin(a) * d, 0.24f * (1 - fade), t * 0.3f + i, i % 3 == 0 ? PALE : 0xFFB090FF); }
        scar(m, 0, 0, R(r), t, 1 - clamp((t - dur + 8) / 8), 9, 3); rubble(m, 0, 0, t, dur - 6, 10, R(r) * 0.8f, 0.9f, 0.15f, 8);
    }
    private static void sendBack(MagicMesh m, float t, float dur, float p) {
        float k = Math.min(1.4f, Math.max(0.8f, p)), up = ease(clamp((t - 3) / 12)), out = clamp((t - dur + 6) / 6); for (int i = 0; i < 3; i++) strand(m, 0, 0, -0.95f, -0.3f + 2.4f * up, 0.95f * k, 0.15f, TAU * i / 3 + t * 0.35f, 4f, 0.11f * (1 - out), clamp(t / 6), t, i == 1 ? 2 : 1);
        for (int i = 0, c = m.some(16, 9); i < c; i++) { float a = TAU * rnd(i, 2) + t * 0.2f, q = clamp((t - 2 - rnd(i, 3) * 6) / 12); if (q > 0 && q < 1) cube(m, cos(a) * 0.6f * k * (1 - q), -0.8f + 3.0f * q, sin(a) * 0.6f * k * (1 - q), 0.19f * (1 - q), t * 0.4f + i, 0xFFB090FF); }
        hoop(m, 0, -0.9f, 0, 0, 1, 0, 0.9f * k * ease(clamp(t / 4)), 0.05f, 7, t * 0.3f, 0.1f * (1 - out)); flash(m, 0, 1.9f, 0, 1.2f, t - 12, WHITE, VIOLET, 4);
    }
    /** Reverse: mirrors of black glass wheel round him and every blow turns back. */
    private static void mirrors(MagicMesh m, float t, float dur, float r) {
        float out = clamp((t - dur + 12) / 12), in = ease(clamp(t / 10)); boolean own = own(m, 0, 0); float R = own ? 2.7f : 1.5f, spin = t * 0.05f;
        for (int i = 0; i < 6; i++) { float a = TAU * i / 6 + spin, c = cos(a), s = sin(a), y = G + (own ? 0.95f : 1.1f) + 0.12f * sin(t * 0.12f + i), w = 0.62f * in * (1 - out), h = 1.15f * in * (1 - out); if (w < 0.03f) continue; if (own && c > 0.8f) continue;
            for (int k = -1; k <= 1; k += 2) { block(m, c * R - s * k * w * 0.5f, y, s * R + c * k * w * 0.5f, -s, 0, c, 0, 1, 0, 0.09f, h, 0.09f, OWN, OWN, PALE); block(m, c * R, y + k * h * 0.5f, s * R, -s, 0, c, 0, 1, 0, w + 0.09f, 0.09f, 0.09f, OWN, OWN, PALE); }
            float gl = ((t * 0.05f + i * 0.37f) % 1); dash(m, c * R - s * (gl - 0.6f) * w, y - h * 0.4f, s * R + c * (gl - 0.6f) * w, -s * w * 0.35f, h * 0.8f, c * w * 0.35f, 0.04f, VIOLET, WHITE); }
        for (int i = 0; i < 2; i++) { float a = -spin * 2 + PI * i; n = 0; for (int k = 0; k <= 12; k++) { float b = a + 2.2f * k / 12; to(cos(b) * R * 1.2f, G + 0.45f + i * 0.9f, sin(b) * R * 1.2f, 0.11f * k / 12 * (1 - out) * in); } to(cos(a + 2.45f) * R * 1.2f, G + 0.45f + i * 0.9f, sin(a + 2.45f) * R * 1.2f, 0.01f); MAT = i * 2; rope(m, 2, t, 0, i, WHITE, true); MAT = 0; }
        for (int i = 0; i < 3; i++) { float e = (t + i * 11) % 33, a = TAU * rnd(i, (int) ((t + i * 11) / 33)); if (t > 10 && out < 0.3f) flash(m, cos(a) * R, G + 1.2f, sin(a) * R, 0.7f, e, WHITE, VIOLET, i); }
        sigil(m, G + 0.05f, R * 1.1f, 0.05f * in * (1 - out), spin, 0);
    }
    /** Drain: a whirl on the floor and ropes of mana dragged into him. */
    private static void vortex(MagicMesh m, float t, float dur, float r) {
        float out = clamp((t - dur + 8) / 8), in = ease(clamp(t / 8)), R = R(r) + 0.8f; boolean own = own(m, 0, 0);
        for (int i = 0; i < 5; i++) strand(m, 0, 0, G + 0.08f, G + 0.12f + 0.02f * i, R, 0.5f, TAU * i / 5 - t * 0.13f, 3.2f, 0.22f * (1 - out), in, t, i % 2);
        for (int i = 0; i < 4; i++) { float a = TAU * i / 4 + 0.65f, fx = cos(a) * R * 0.85f, fz = sin(a) * R * 0.85f; if (t < 3 + i) continue; n = 0; int c = 14; for (int k = 0; k <= c; k++) { float q = k / (float) c * clamp((t - 3 - i) / 6); to(mix(fx, own ? 1.0f : 0.2f, q) - sin(a) * 0.4f * sin(q * 9 - t * 0.5f), G + 1.0f + 0.5f * sin(PI * q), mix(fz, (own ? 0.7f : 0.15f) * Math.signum(fz), q) + cos(a) * 0.4f * sin(q * 9 - t * 0.5f), 0.09f * (1 - out)); } MAT = i % 2 == 0 ? 2 : 1; rope(m, 2, t, 0.3f, i, WHITE, true); MAT = 0;
            for (int j = 0; j < 3; j++) { float q = (t * 0.05f + j / 3f + i * 0.2f) % 1; cube(m, mix(fx, own ? 1.0f : 0.2f, q), G + 1.0f + 0.5f * sin(PI * q) + 0.12f, mix(fz, (own ? 0.7f : 0.15f) * Math.signum(fz), q), 0.17f * sin(PI * q) * (1 - out), t * 0.3f + j, PALE); } }
    }
    private static void siphon(MagicMesh m, float t, float dur, float len) {
        float f = clamp(t / 7), out = clamp((t - dur + 6) / 6); if (out >= 1) return; for (int k = 0; k < 3; k++) { n = 0; int c = m.some(20, 12); for (int i = 0; i <= c; i++) { float q = i / (float) c * f, x = mix(HX + 0.3f, len - 0.2f, q), a = q * 9 + t * 0.5f + k * 2.1f, rr = 0.34f * sin(PI * q); to(x, mix(HY, -0.1f, q) + sin(a) * rr, mix(HZ, 0, q) + cos(a) * rr, (0.035f + 0.06f * q) * (1 - out)); } MAT = k == 0 ? 2 : k == 1 ? 1 : 0; rope(m, 3, t, 0.3f, k, WHITE, true); MAT = 0; }
        for (int j = 0, c = m.some(9, 5); j < c; j++) { float q = 1 - (t * 0.07f + j / (float) c) % 1; if (q < f) cube(m, mix(HX + 0.3f, len - 0.2f, q), mix(HY, -0.1f, q) + 0.3f * sin(PI * q), mix(HZ, 0, q), 0.1f * (1 - out) * (0.4f + q), t * 0.3f + j, PALE); }
        hoop(m, len - 0.2f, -0.1f, 0, 1, 0, 0, 0.55f * ease(f), 0.08f, 7, -t * 0.5f, 0.09f * (1 - out));
    }
    private static void homing(MagicMesh m, float t, float dur, float len) {
        float f = clamp((t - 2) / Math.max(5, dur - 8)), out = clamp((t - dur + 4) / 4); for (int k = -2; k <= 2; k++) { n = 0; for (int i = 0; i <= 10; i++) { float q = Math.max(0, f - 0.4f * (1 - i / 10f)), e = sin(PI * q); to(mix(1.0f, len - 0.2f, q), -0.1f + e * (0.5f - 0.22f * Math.abs(k)), e * k * 0.55f, 0.08f * i / 10f * (1 - out)); } MAT = k % 2 == 0 ? 0 : 2; rope(m, 2, t, 0, k, WHITE, true); MAT = 0; float e = sin(PI * f); if (f < 1) cube(m, mix(1.0f, len - 0.2f, f), -0.1f + e * (0.5f - 0.22f * Math.abs(k)), e * k * 0.55f, 0.18f, t * 0.6f + k, PALE); }
        clink(m, len - 0.2f, -0.1f, 0, 1.0f, t - dur + 6);
    }
    /** The soul struck: a violet cross of light through the body and black shards thrown off. */
    private static void soulBreak(MagicMesh m, float t, float dur, float p) {
        float k = Math.min(1.4f, Math.max(0.8f, p)), out = clamp((t - dur + 5) / 5); float ex = m.eye(2), ez = -m.eye(0), l = 1 / Math.max(1e-4f, far(ex, 0, ez)); ex *= l; ez *= l;
        for (int j = 0; j < 2; j++) { float f = ease(clamp((t - j * 2) / 3)), sg = j * 2 - 1; if (f <= 0 || out >= 1) continue; n = 0; for (int i = 0; i <= 8; i++) { float u = -1 + 2 * f * i / 8; to(ex * u * 0.9f * k * sg, -u * 0.9f * k, ez * u * 0.9f * k * sg, 0.14f * sin(PI * (0.1f + 0.8f * i / 8f)) * (1 - out)); } MAT = j * 2; rope(m, 2, t, 0, j, WHITE, true); MAT = 0; }
        flash(m, 0, 0, 0, 1.1f * k, t - 3, WHITE, VIOLET, 4); burstCubes(m, 0, 0, 0, t - 3, 13, 11, 0.12f, 0.17f, 5); hoop(m, 0, -0.9f, 0, 0, 1, 0, (0.3f + 0.1f * t) * k, 0.06f, 7, t * 0.2f, 0.08f * (1 - out));
    }
    /** The Word That Ends the World: 0-30 a ring of letters is spoken round the field; 30-96 more rings climb, a great word forms; 100-130 everything stops; 130 the word drops and the world answers; 180 it crumbles. */
    private static void endWord(MagicMesh m, float t, float dur, float r) {
        float after = t - 130, end = clamp((t - dur + 30) / 26), tm = t < 100 ? t : t < 130 ? 100 : t - 30; boolean lo = m.detail() < 0.6f, own = own(m, 0, 0); float R = Math.max(6, r * 0.55f), top = G + (own ? 4.3f : 6.4f);
        for (int k = 0; k < 3; k++) { float born = 4 + k * 26, q = clamp((t - born) / 20); if (q <= 0 || end >= 1) continue; float d = R * (1 - 0.22f * k), y = G + 0.9f + 1.5f * k + (after > 0 ? -(0.9f + 1.5f * k - 0.6f) * ease(clamp(after / 5)) : 0); int c = lo ? 8 : 12 - k * 2; for (int i = 0; i < c; i++) { float w = clamp(q * c - i); if (w <= 0) continue; float a = TAU * i / c + tm * 0.008f * (k % 2 == 0 ? 1 : -1) + k; glyph(m, i + k * 5, cos(a) * d, y, sin(a) * d, -sin(a), cos(a), 0.095f * w * (1 - end), clamp((t - dur + 34) / 20), 0xFFE8D8FF); }
            hoop(m, 0, y - 0.5f, 0, 0, 1, 0, d * ease(q), 0.02f, 8, tm * 0.02f, 0.06f * (1 - end)); }
        float big = ease(clamp((t - 56) / 30)); if (big > 0 && after < 6) { float fall = clamp(after / 5), y = mix(top, G + (own ? 3.6f : 1.4f), fall * fall), x = own ? mix(7.0f, 4.5f, fall) : 0; float fx = own ? 0 : m.eye(2), fz = own ? 1 : -m.eye(0), l = 1 / Math.max(1e-4f, far(fx, 0, fz)); for (int i = 0; i < 3; i++) glyph(m, 12 + i * 3, x + fx * l * (i - 1) * 1.6f, y, fz * l * (i - 1) * 1.6f, fx * l, fz * l, 0.24f * big, fall * 0.4f, WHITE); }
        if (t > 90 && t < 130) for (int i = 0; i < 9; i++) { float a = TAU * i / 9; strand(m, cos(a) * R * 0.8f, sin(a) * R * 0.8f, G + 0.05f, G + 3.6f, 0.15f, 0.15f, a, 2f, 0.07f, clamp((t - 90) / 10), tm, i % 2 * 2); }
        sigil(m, G + 0.06f, R * 1.1f * ease(clamp(t / 30)), (own ? 0.05f : 0.11f) * (1 - end), tm * 0.01f, 0); sigil(m, G + 0.08f, R * 0.6f * ease(clamp((t - 10) / 30)), 0.08f * (1 - end), -tm * 0.014f, 2);
        if (after >= 0) { flash(m, 0, G + 1.4f, 0, 5, after, WHITE, VIOLET, 5); for (int k = 0; k < 3; k++) { float e = after - 4 - 11 * k; if (e < 0) continue; float q = ease(clamp(e / 14)); shock(m, 0, 0, 0.8f + r * q, (1.8f - 0.4f * k) * sin(PI * clamp(q + 0.08f)), clamp((q - 0.7f) * 3.4f), t, k % 2 == 0 ? 0 : 1, k); }
            scar(m, 0, 0, r * 0.75f, after - 4, 1 - end, 11, 4); slabs(m, 0, 0, 3.2f, after - 4, 60, 5, 0.8f, 6); rubble(m, 0, 0, after - 4, 50, 10, r * 0.6f, 1.4f, 0.24f, 5); burstCubes(m, 0, G + 1.4f, 0, after, 30, lo ? 14 : 28, 0.3f, 0.3f, 7); }
    }
}
