package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Song Magic: what is sung is written. A long silk of music, rose or sea green, runs through every page; the voice itself opens like a blossom, and the notes are heavy brass things that ring, hop and fall. */
final class SongSpells extends MagicArt {
    private static final String[] PAGES = {"attribute_bolt", "attribute_cut", "attribute_field", "attribute_domain", "attribute_guard", "song_choir", "song_metronome", "song_harmony", "song_finale", "heal_lullaby", "mother_lullaby", "song_forte_bubbles", "song_silver_spiral", "ultimate_song"};
    private static final int BOLT = 0, KEYS = 1, FIELD = 2, CONCERTO = 3, ARIA = 4, CHOIR = 5, METRO = 6, HARMONY = 7, FINALE = 8, HEAL = 9, CRADLE = 10, FORTE = 11, SPIRAL = 12, ULTIMATE = 13;
    @Override String[] pages() { return PAGES; }
    private static final float HX = 0.70f, HY = -0.34f, HZ = 0.36f;
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) { clear(); G = -1.55f; if (len < 2.5f) { breath(m, t, dur, p); return true; } switch (spell) { case BOLT -> bolt(m, t, dur, len); case KEYS -> keys(m, t, dur, len); case FORTE -> forte(m, t, dur, len); case SPIRAL -> spiral(m, t, dur, len); default -> { return false; } } return true; }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) { clear(); G = 0.03f; switch (spell) { case FIELD -> field(m, t, dur, r); case CONCERTO -> concerto(m, t, dur, r); case ARIA -> aria(m, t, dur, r); case CHOIR -> choir(m, t, dur, r); case METRO -> metro(m, t, dur, r); case HARMONY -> harmony(m, t, dur, r); case FINALE -> finale(m, t, dur, r); case HEAL -> heal(m, t, dur, r); case CRADLE -> cradle(m, t, dur, r); case ULTIMATE -> requiem(m, t, dur, r); default -> { return false; } } return true; }
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) { clear(); G = -0.95f; switch (spell) { case BOLT -> struck(m, t, dur, p); case HARMONY -> chord(m, t, dur, p); case CRADLE -> sung(m, t, dur, p); case FORTE -> pop(m, t, dur, p); default -> { return false; } } return true; }
    @Override float blow(int spell, float dur) { return switch (spell) { case CONCERTO, FINALE -> 0.5f; case ULTIMATE -> dur > 140 ? 110 : -1; default -> -1; }; }

    // ------------------------------------------------------------------ the kit of this magic
    static final int WHITE = 0xFFFFFFFF, INK = 0xFF0B0A10, DUST = 0xFF8E7F70, MUD = 0xFF5A4238;
    static final float TAU = 6.2832f, PI = 3.1416f;
    static final int KIT = picture("magic_kit_song");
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
    private static final PaintFigure QUAVER = figure("song_note_brass"), ROSY = figure("song_note_rosy"), SILVER = figure("song_note_silver"), BEAM = figure("song_beam_brass"), BEAMR = figure("song_beam_rosy"), BEAMS = figure("song_beam_silver"),
        CLEF = figure("song_clef"), HARP = figure("song_harp"), MOONLET = figure("song_moon"), HORN = figure("song_horn"), BOOK = figure("song_book"), KEY = figure("song_key"), EBONY = figure("song_ebony");
    private static PaintFigure figure(String name) { return new PaintFigure(name, KIT); }
    private static void clear() { n = 0; g = 0; TEAR = 0; HAIR = 0.72f; MAT = 0; LEAN = false; PaintFigure.rest(); }
    private static final int PALE = 0xFFFFFFFF, PINK = 0xFFFFC9E8, ROSE = 0xFFD8489E, WINE = 0xFF7A1758, SEA = 0xFF1FA3B4, FOAM = 0xFFB8F6EC, GOLD = 0xFFFFE272, BRASS = 0xFFD08C18;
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

    // ------------------------------------------------------------------ the silk, the blossom, the notes, the bubbles
    private static final int RED = 0, GREEN = 1, NIGHT = 2;
    /**
     * A silk with music written on it along the points put before (their width is half its width). {@code turn} turns it round its own path, {@code twist} more so with every block; it is woven in one piece and its two ends run out in a point.
     * {@code from}: which note stands at its beginning, it may run.
     */
    private static void silk(MagicMesh m, int kind, float turn, float twist, float from, float left) {
        int c = n; n = 0; if (c < 2 || left <= 0.01f) return; float lx = 0, ly = 0, lz = 0, mx = 0, my = 0, mz = 0, rx = 0, ry = 0, rz = 0, kl = 0;
        int tick = (int) Math.floor(from); float V = (108.5f + 48 * kind) / 512, H = 23.5f / 512;
        for (int i = 0; i < c; i++) {
            int a = Math.max(0, i - 1), b = Math.min(c - 1, i + 1); float dx = PX[b] - PX[a], dy = PY[b] - PY[a], dz = PZ[b] - PZ[a], l = 1 / Math.max(1e-4f, far(dx, dy, dz)); dx *= l; dy *= l; dz *= l;
            float ux = Math.abs(dy) > 0.93f ? 1 : 0, uy = 1 - ux, k = ux * dx + uy * dy; ux -= dx * k; uy -= dy * k; float uz = -dz * k; l = 1 / Math.max(1e-4f, far(ux, uy, uz)); ux *= l; uy *= l; uz *= l;
            float vx = uy * dz - uz * dy, vy = uz * dx - ux * dz, vz = ux * dy - uy * dx, A = turn + twist * PS[i], q = cos(A), s = sin(A), wx = ux * q + vx * s, wy = uy * q + vy * s, wz = uz * q + vz * s, nx = vx * q - ux * s, ny = vy * q - uy * s, nz = vz * q - uz * s;
            float w = PW[i], sag = 0.26f * w * sin(i * 1.1f + from * 0.4f), X = PX[i], Y = PY[i], Z = PZ[i], ax = X + wx * w, ay = Y + wy * w, az = Z + wz * w, ox = X + nx * sag, oy = Y + ny * sag, oz = Z + nz * sag, bx = X - wx * w, by = Y - wy * w, bz = Z - wz * w;
            if (nx * (m.eye(0) - X) + ny * (m.eye(1) - Y) + nz * (m.eye(2) - Z) < 0) { nx = -nx; ny = -ny; nz = -nz; } float light = 0.80f + 0.34f * (lamp(nx, ny, nz) - 0.6f) * 2 + 0.10f * sin(i * 1.1f + from * 0.4f + 1);
            if (i > 0 && (w > 0.005f || PW[i - 1] > 0.005f)) { int f = Math.floorMod(i - 1 + tick, 8); float u0 = (f * 32 + 0.2f) / 512, u1 = (f * 32 + 31.8f) / 512; int c0 = alpha(shade(WHITE, Math.min(1, kl)), left), c1 = alpha(shade(WHITE, Math.min(1, light)), left);
                spot(0, lx, ly, lz, u0, V, c0); spot(1, ax, ay, az, u1, V, c1); spot(2, ox, oy, oz, u1, V + H, c1); spot(3, mx, my, mz, u0, V + H, c0); m.face(KIT, false, Q, C);
                spot(0, mx, my, mz, u0, V + H, shade(c0, 0.86f)); spot(1, ox, oy, oz, u1, V + H, shade(c1, 0.86f)); spot(2, bx, by, bz, u1, V + 2 * H, shade(c1, 0.86f)); spot(3, rx, ry, rz, u0, V + 2 * H, shade(c0, 0.86f)); m.face(KIT, false, Q, C); }
            lx = ax; ly = ay; lz = az; mx = ox; my = oy; mz = oz; rx = bx; ry = by; rz = bz; kl = light;
        }
    }
    private static void spot(int k, float x, float y, float z, float u, float v, int c) { Q[k * 5] = x; Q[k * 5 + 1] = y; Q[k * 5 + 2] = z; Q[k * 5 + 3] = u; Q[k * 5 + 4] = v; C[k] = c; }
    /** How wide the silk is at f of its length when it is being torn away from both ends. */
    private static float hem(float f, float gone) { return smooth(Math.min(f, 1 - f) * 7) * clamp((Math.min(f, 1 - f) * 2 + 1 - gone * 2.2f) * 3); }
    /** For pages with many blossoms: fewer faces in each. */
    private static boolean LEAN;
    /** The voice: a blossom that opens along d (unit), as deep as l, its mouth r wide, {@code petals} round it. */
    private static void bloom(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float root, float r, float l, int petals, float ph, int salt) {
        axes(dx, dy, dz); int k = m.detail() > 0.6f ? LEAN ? 3 : 4 : 2, c = petals * k, rows = m.detail() > 0.6f && !LEAN ? 7 : 5;
        for (int j = 0; j < rows; j++) { float q = j / (rows - 1f), fold = q > 0.8f ? (q - 0.8f) * 5 : 0, w = root + (r - root) * (float) Math.pow(q, 1.9f), o = l * (q - 0.28f * fold * fold); for (int i = 0; i <= c; i++) { float a = TAU * (i % c) / c, lobe = Math.abs(cos(a * petals * 0.5f)), R = w * (0.86f + 0.24f * lobe * q * q + 0.03f * sin(ph + q * 7)), O = o + l * 0.16f * (lobe - 0.5f) * q * q; put(x + DX * O + AAX * cos(a + salt) * R + BBX * sin(a + salt) * R, y + DY * O + AAY * cos(a + salt) * R + BBY * sin(a + salt) * R, z + DZ * O + AAZ * cos(a + salt) * R + BBZ * sin(a + salt) * R); } }
        skin(m, c + 1, true, 0.022f + 0.035f * r, 0, WHITE, salt);
    }
    /** A note that stands at x y z with its flat side to the direction a, tipped by {@code tilt} in its own plane; {@code size}: blocks from its foot to its top. */
    private static void tune(MagicMesh m, int kind, float x, float y, float z, float a, float tilt, float size) {
        if (size < 0.03f) return; float c = cos(a), s = sin(a), p = cos(tilt), q = sin(tilt); PaintFigure f = switch (kind % 6) { case 0 -> QUAVER; case 1 -> BEAMR; case 2 -> SILVER; case 3 -> ROSY; case 4 -> BEAM; default -> BEAMS; };
        place(m, f, x, y, z, s * p, q, -c * p, -s * q, p, c * q, size / 18, WHITE);
    }
    /** A soap bubble: you look through its middle, its rim is thick with colour. */
    private static void bubble(MagicMesh m, float x, float y, float z, float r, float wob, int salt) {
        if (r < 0.015f) return; float[] f = SEE; m.facing(x, y, z, f); int was = MAT, c = r > 0.3f && m.detail() > 0.6f ? 18 : 10; MAT = 2;
        for (int j = 0; j < 4; j++) { float b = j == 0 ? 0.60f : j == 1 ? 0.95f : j == 2 ? 1.28f : 1.5f, o = cos(b), s = sin(b); for (int i = 0; i <= c; i++) { float a = TAU * (i % c) / c, R = r * (1 + wob * sin(2 * a + salt)), A = cos(a) * s, B = sin(a) * s, nx = f[0] * o + f[3] * A + f[6] * B, ny = f[1] * o + f[7] * B, nz = f[2] * o + f[5] * A + f[8] * B; mirror(m, x + nx * R, y + ny * R, z + nz * R, nx, ny, nz, 0.05f * sin(i + salt)); m.node(x + nx * R, y + ny * R, z + nz * R, U, W, WHITE); } }
        m.net(KIT, false, c + 1); for (int i = 0; i <= c; i++) { float a = TAU * (i % c) / c, R = r * (1 + wob * sin(2 * a + salt)); for (int j = 0; j < 2; j++) { float w = R * (j == 0 ? 0.99f : 1.07f) + j * 0.012f; m.node(x + f[3] * cos(a) * w + f[6] * sin(a) * w, y + f[7] * sin(a) * w, z + f[5] * cos(a) * w + f[8] * sin(a) * w, WU, WV, WINE); } } m.net(KIT, false, 2);
        // two windows of light in the open middle
        float w = r * 0.17f, u = -0.34f * r, v = 0.36f * r, o = r * 0.86f; for (int k = 0; k < 2; k++) { for (int i = 0; i < 4; i++) { float A = u + (i == 1 || i == 2 ? w : -w), B = v + (i > 1 ? w * 1.2f : -w * 1.2f); spot(i, x + f[0] * o + f[3] * A + f[6] * B, y + f[1] * o + f[7] * B, z + f[2] * o + f[5] * A + f[8] * B, WU, WV, k == 0 ? WHITE : PINK); } m.face(KIT, false, Q, C); u = 0.38f * r; v = -0.34f * r; w = r * 0.08f; }
        MAT = was;
    }
    /** Notes thrown out in a ring: they fly, bounce once ringing, lie down and go. */
    private static void throwNotes(MagicMesh m, float x, float y, float z, float e, float life, int many, float out, float up, float size, int salt) {
        if (e < 0 || e > life) return; for (int i = 0, k = m.some(many, many / 2); i < k; i++) { float a = TAU * (i + 0.6f * rnd(i, salt)) / k, T = 9 + 3 * rnd(i, salt + 1), d = out * (0.55f + 0.45f * rnd(i, salt + 2)), q = e / T, h, tilt; if (q < 1) { h = mix(y, G, q) + up * (0.7f + 0.3f * rnd(i, salt + 3)) * 4 * q * (1 - q); tilt = sin(e * 0.35f + i) * 0.7f; } else { float b = Math.min(1, (e - T) / 6); h = G + 0.35f * up * 4 * b * (1 - b); tilt = mix(0.5f, 1.45f, b) * (i % 2 * 2 - 1); }
            float s = size * (0.75f + 0.5f * rnd(i, salt + 4)) * (1 - smooth((e - life + 5) / 5)) * smooth(e / 2), D = d * Math.min(1.12f, q < 1 ? q : 1 + 0.12f * Math.min(1, (e - T) / 6)); tune(m, i + salt, x + cos(a) * D, h + 0.05f, z + sin(a) * D, a + (q < 1 ? 0.25f * sin(e * 0.3f) : 0), tilt, s); }
    }
    private static void petals(MagicMesh m, float x, float y, float z, float e, float life, int many, float speed, float size, int salt) { bits(m, x, y, z, 0, 0.25f, 0, e, life, many, speed, size, salt % 2 == 0 ? ROSE : SEA, salt % 2 == 0 ? PINK : FOAM, salt); }

    /** The breath before a song: a small blossom at his hand. */
    private static void breath(MagicMesh m, float t, float dur, float p) { float q = t / dur; TEAR = clamp((q - 0.5f) / 0.5f); if (TEAR < 1) bloom(m, HX + 0.1f + 0.3f * q, HY, HZ, 1, 0, 0, 0.03f, 0.10f + 0.20f * ease(q * 2), 0.25f, 5, t, 2); TEAR = 0; petals(m, HX + 0.4f, HY, HZ, t, dur, 6, 0.08f, 0.35f, 4); }

    // ------------------------------------------------------------------ Staccato Bolt: three notes spat out short and hard, each with a rag of silk
    private static void bolt(MagicMesh m, float t, float dur, float len) {
        for (int k = 0; k < 3; k++) { float e = t - 4 * k; if (e < 0) continue; float head = 0.6f + 1.7f * e, y0 = -0.25f + 0.1f * (k - 1), over = clamp((head - len) / 4), side = 0.30f * (k - 1);
            if (over < 1) { int c = m.some(13, 8); float tail = Math.min(4.6f, head - 0.4f); for (int i = 0; i <= c; i++) { float f = i / (float) c, x = Math.min(len, head) - tail * (1 - over) * f, near = smooth(x / 3), S = 0.24f * f * near; to(x, y0 + S * sin(x * 1.25f + k * 2), side * near + S * cos(x * 1.25f + k * 2), 0.27f * near * (1 - 0.9f * f * f) * (1 - over)); } silk(m, k == 1 ? GREEN : RED, 0.5f * k, 0.55f, k * 3 - e * 0.5f, 1);
                if (head < len) tune(m, k == 1 ? 2 : k * 3, head - 0.1f, y0 - 0.30f, side, -PI / 2 + 0.35f * sin(e), 0.35f * sin(e * 1.4f), 0.62f); }
            TEAR = clamp((e - 1.5f) / 3); if (TEAR < 1) { MAT = k == 1 ? 1 : 0; bloom(m, HX + 0.35f + 0.22f * e, HY - 0.05f, HZ + 0.10f, 1, 0.05f, 0.1f, 0.03f, 0.13f + 0.05f * e, 0.26f, 5, e, k); } TEAR = 0; MAT = 0; petals(m, 1.2f, HY, 0.3f, e, 7, 7, 0.20f, 0.5f, k + 4); }
    }
    private static void struck(MagicMesh m, float t, float dur, float p) {
        float o = ease(t / 5), end = clamp((t - 6) / (dur - 7)); for (int k = 0; k < 2; k++) { MAT = k; TEAR = clamp((t - 3 - k) / 8); if (TEAR < 1) bloom(m, 0, (-0.75f + 0.25f * k) * p, 0, 0, 1, 0, 0.10f * p, (0.55f + (1.05f - 0.45f * k) * o) * p, (0.55f + 0.7f * k) * p * o, 5 + k, t, k * 2); } TEAR = 0; MAT = 0;
        for (int k = 0; k < 3; k++) { int c = m.some(9, 6); float a = TAU * k / 3 + 0.4f; for (int i = 0; i <= c; i++) { float f = i / (float) c, d = (0.3f + 1.7f * f * o) * p, b = a + 1.5f * f * o; to(cos(b) * d, (-0.1f + 0.9f * sin(f * 2.4f) * o - 0.9f * end * f) * p, sin(b) * d, 0.17f * p * hem(0.08f + 0.9f * f, end)); } silk(m, k == 1 ? GREEN : RED, 0.7f, 0.5f, k * 3, 1); }
        throwNotes(m, 0, 0, 0, t, dur, 3, 1.7f * p, 0.9f * p, 0.62f * p, 3); flash(m, 0, 0, 0, 0.9f * p, t, PALE, PINK, 5); petals(m, 0, 0, 0, t, 11, 16, 0.34f * p, 0.8f, 8);
    }
    // ------------------------------------------------------------------ Glissando: one hand drawn down the whole keyboard
    private static void keys(MagicMesh m, float t, float dur, float len) {
        float head = 1.2f + 1.55f * t, step = 0.52f; int c = Math.min(38, (int) ((len - 1.0f) / step)); boolean thin = m.detail() < 0.6f;
        for (int i = 0; i < c; i++) { float x = 1.3f + step * i, e = (head + 2.6f - x) / 1.55f; if (e < 0) continue; float near = smooth((x + 1) / 7), hit = (head - x) / 1.55f, down = hit > 0 ? (float) Math.exp(-hit * 0.35f) * cos(hit * 0.9f) : 0, f = clamp((t - dur + 6 - 3 * (float) i / c) / 4), y = mix(-1.32f, -0.72f, near) - 0.9f * (1 - ease(e / 2)) - 0.17f * down - 1.3f * f * f, s = 0.128f * (1 - smooth((f - 0.6f) / 0.4f)); if (s < 0.01f) continue; float tilt = 0.18f * down + 1.2f * f * (i % 2 * 2 - 1), a = cos(tilt), b = sin(tilt);
            place(m, KEY, x, y, 0, 1, 0, 0, 0, a, b, s, WHITE); int o = i % 7; if (o != 2 && o != 6 && i < c - 1) { float hb = (head - x - 0.26f) / 1.55f, d = hb > 0 ? (float) Math.exp(-hb * 0.35f) * cos(hb * 0.9f) : 0; place(m, EBONY, x + step / 2, y + 0.28f + 0.17f * down - 0.12f * d, 0.34f, 1, 0, 0, 0, 1, 0, s * 0.95f, WHITE); } }
        // the run itself: a silk that stands up out of the keys where the hand is, curls over and trails
        float gone = clamp((t - dur + 6) / 6), tip = Math.min(len, head); int q = m.some(40, 22); for (int i = 0; i <= q; i++) { float f = i / (float) q, x = tip - f * Math.min(13, tip - 1.0f), back = tip - x, near = smooth((x - 0.6f) / 5), lift = 1.35f * (float) Math.exp(-back * 0.16f) * near; to(x + 0.8f * (float) Math.exp(-back * 0.9f), -0.62f + 0.55f * lift + 0.28f * near * sin(back * 1.3f - t * 0.3f), (0.55f * sin(back * 0.8f) + 0.25f) * near, 0.42f * near * hem(0.06f + 0.94f * f, gone)); } silk(m, RED, 0.25f, 0.16f, -head * 1.2f, 1);
        for (int i = 0, k = thin ? 4 : 8; i < k; i++) { float x = 2.6f + (len - 3.2f) * i / (k - 1f), e = (head - x) / 1.55f; if (e < 0 || e > 11) continue; float z = (i % 2 * 2 - 1) * (0.55f + 0.07f * e); tune(m, i, x + 0.12f * e, -0.75f + 0.32f * e - 0.021f * e * e, z, -PI / 2 + 0.4f * sin(e * 0.4f + i), 0.4f * sin(e * 0.5f + i), 0.62f * (1 - smooth((e - 7) / 4)) * smooth(e / 1.5f)); }
        if (head < len + 1) petals(m, tip, -0.4f, 0, t % 3, 5, 10, 0.25f, 0.7f, (int) (t / 3) * 2); TEAR = clamp((t - (len - 1.2f) / 1.55f - 1) / 5); float e = t - (len - 1.2f) / 1.55f; if (e > 0 && TEAR < 1) bloom(m, len - 0.2f, -0.4f, 0, 0.95f, 0.3f, 0, 0.1f, 0.4f + 0.95f * ease(e / 4), 0.9f, 6, t, 3); TEAR = 0;
    }
    /** A silk that hovers in a ring, waving. */
    private static void band(MagicMesh m, int kind, float r, float y, float amp, int lobes, float ph, float wide, float from, float to, float turn, float run, int points) { int c = m.some(points, Math.max(12, points / 2)); for (int i = 0; i <= c; i++) { float f = i / (float) c, a = mix(from, to, f); to(cos(a) * r, y + amp * sin(lobes * a + ph), sin(a) * r, wide * (to - from > 6.2f ? 1 : hem(f, 0))); } silk(m, kind, turn, 0, run, 1); }
    /** Five thin lines of a staff, pressed into the ground in a ring. */
    private static void staff(MagicMesh m, float r0, float r1, float grow, float left, float t) { int was = MAT; for (int k = 0; k < 5; k++) { float R = mix(r0, r1, k / 4f), w = (0.028f + 0.012f * (k % 2)) * left; if (w < 0.004f) continue; int c = m.some(40, 24); for (int i = 0; i <= c; i++) { float a = TAU * grow * i / c + k * 0.5f + 0.01f * t; to(cos(a) * R, G + 0.02f, sin(a) * R, w); } MAT = k % 2; rope(m, 2, 0, 0, k, WHITE, false); } MAT = was; }
    // ------------------------------------------------------------------ Choir Field: the hymn book opens in the middle, and each verse goes round the ring
    private static void field(MagicMesh m, float t, float dur, float r) {
        float in = ease(t / 8), end = clamp((t - dur + 10) / 10), beat = t % 20, sing = (float) Math.exp(-beat * 0.16f); int verse = (int) (t / 20);
        staff(m, r * 0.52f, r * 0.94f, in, 1 - end, t);
        for (int k = 0; k < 2; k++) { int c = m.some(44, 24); float s = k * 2 - 1; for (int i = 0; i <= c; i++) { float f = i / (float) c, a = TAU * 0.86f * f * in + s * t * 0.025f + k * PI; to(cos(a) * r * (0.99f - 0.22f * k), G + 0.55f + 0.55f * k + (0.20f + 0.22f * sing) * sin(3 * a + t * 0.12f), sin(a) * r * (0.99f - 0.22f * k), (0.30f + 0.05f * k) * hem(f, end)); } silk(m, k, 0.25f * s, 0, s * t * 0.06f, 1); }
        float up = ease((t - 2) / 7) * (1 - smooth((t - dur + 8) / 7)), open = 1.35f * (1 - ease((t - 5) / 6)) + 0.30f + 0.05f * sin(t * 0.15f) - 0.18f * sing + 1.1f * end, bob = 0.05f * sin(t * 0.1f); BOOK.bend(1, 0, open, 0); BOOK.bend(2, 0, -open, 0);
        if (up > 0.02f) place(m, BOOK, 0, G + 0.75f + bob, 0, 0, 0, 1, 0.42f, 0.907f, 0, 0.062f * up * r / 5, WHITE); PaintFigure.rest();
        TEAR = clamp((beat - 6) / 8); if (t > 4 && TEAR < 1 && end <= 0) { MAT = verse % 2; bloom(m, 0, G + 1.5f + 0.05f * beat, 0, 0, 1, 0, 0.12f, (0.35f + 1.5f * ease(beat / 9)) * r / 5, 0.5f + 1.1f * ease(beat / 9), 6, t, verse); MAT = 0; } TEAR = 0;
        for (int i = 0, k = m.some(9, 5); i < k; i++) { float a = TAU * i / k + t * 0.012f, b = clamp((beat - 0.7f * (i % 3)) / 9), h = 4 * b * (1 - b), s = 0.72f * smooth((t - 3 - i * 0.6f) / 4) * (1 - ease((t - dur + 9 - i * 0.4f) / 5)); tune(m, i, cos(a) * r * 0.73f, G + 0.06f + 0.75f * h, sin(a) * r * 0.73f, a, 0.35f * h * (i % 2 * 2 - 1), s * r / 5); if (b >= 1 && beat < 14) ringDust(m, cos(a) * r * 0.73f, sin(a) * r * 0.73f, 0.4f, beat - 9 - 0.7f * (i % 3), 5, 3, i); }
        if (t > 4) petals(m, 0, 1.6f, 0, beat, 13, 16, 0.26f * r / 5, 0.8f, verse + 2);
    }
    // ------------------------------------------------------------------ Grand Concerto: six trumpets rise round him and blow at once
    private static void concerto(MagicMesh m, float t, float dur, float r) {
        float k = r / 7, blow = t < 2.5f ? smooth(t / 2.5f) : 1, back = (float) Math.exp(-Math.max(0, t - 1) * 0.22f), end = smooth((t - dur + 7) / 7); LEAN = true; int c = 6; boolean lo = m.detail() < 0.6f;
        for (int i = 0; i < c; i++) { float a = TAU * (i + 0.5f) / c, x = cos(a), z = sin(a), up = ease((t + 1.5f - 0.12f * i) / 2), h = 0.34f - 0.55f * end + 0.10f * back * sin(t * 1.9f + i), d = (1.15f + 0.5f * up - 0.45f * back * clamp(t)) * k, Y = G + (0.75f * up - 0.9f * end) * k + 0.25f, ch = cos(h), sh = sin(h), size = 0.074f * k * up * (1 - 0.7f * end); if (size < 0.004f) continue;
            if (!lo || i % 2 == 0) aim(m, HORN, x * d, Y, z * d, x * ch, sh, z * ch, 0, size, WHITE);
            float tip = d + 31 * size * ch, ty = Y + 31 * size * sh; for (int j = 0; j < 2; j++) { float e = t - 0.4f - 5.5f * j; if (e < 0 || j > 0 && (lo || i % 2 == 0)) continue; TEAR = clamp((e - 5) / 8); if (TEAR < 1) { float q = ease(e / 10), g = tip + (0.1f + 3.4f * q) * k; MAT = (i + j) % 2; bloom(m, x * g, ty + (0.1f + 1.3f * q) * k, z * g, x * ch, sh, z * ch, 0.10f * k, (0.35f + 0.95f * q) * k, (0.5f + 0.75f * q) * k, 5, t + i, i); } TEAR = 0; MAT = 0; } }
        for (int i = 0; i < 2; i++) { float e = t - 0.4f - 4 * i, q = 1 - (float) Math.exp(-Math.max(0, e) * 0.22f); TEAR = clamp((e - 8) / 9); if (e > 0 && TEAR < 1) { MAT = i; crest(m, 0, 0, (0.8f + 6.4f * q) * k, (1.15f - 0.35f * i) * k * smooth(e / 2) * (1 - 0.4f * q), 8, 0.22f, t * 0.6f, i + 3); } TEAR = 0; MAT = 0; }
        throwNotes(m, 0, 2.5f, 0, t - 0.4f, dur - 0.4f, 6, 5.8f * k, 2.0f * k, 0.95f * k, 4); ringDust(m, 0, 0, 5.5f * k * ease(t / 9), t, 18, 18, 6); petals(m, 0, 1.4f, 0, t, 14, 24, 0.75f * k, 1.2f, 6); flash(m, 0, 2.6f, 0, 1.5f * k, t, PALE, GOLD, 3);
    }
    // ------------------------------------------------------------------ Aria Armour: the written song wound round him from the knee to the shoulder
    private static void aria(MagicMesh m, float t, float dur, float r) {
        boolean own = own(m, 0, 0); float in = ease(t / 10), end = clamp((t - dur + 10) / 10), top = own ? 1.05f : 1.50f, beat = t % 40, sing = (float) Math.exp(-beat * 0.12f);
        for (int k = 0; k < 2; k++) { int c = m.some(38, 22); float s = k == 0 ? 1 : -1; for (int i = 0; i <= c; i++) { float f = i / (float) c, a = s * (TAU * 1.55f * f * in + t * 0.045f) + PI * k, y = 0.20f + (top - 0.20f) * f + 0.05f * sin(3 * a + t * 0.1f), R = (0.74f + 0.16f * k + 0.10f * sin(f * PI) + 0.20f * sing * sin(f * 9 - beat * 0.7f) * (1 - f)) * in * (own ? 2.6f : 1) + 0.9f * end * f; to(cos(a) * R, G + y - 0.8f * end * f, sin(a) * R, (0.20f - 0.05f * k) * hem(f, end)); } silk(m, k == 0 ? RED : GREEN, 0, 0, s * t * 0.05f, 1); }
        // the clef on his back is the clasp of it, three notes keep time round his knees
        float s = 0.026f * ease((t - 5) / 6) * (1 - end); if (s > 0.002f) place(m, CLEF, -0.92f - 0.05f * sing, G + (own ? 0.15f : 0.55f) - 0.6f * end, 0, 0, 0, 1, -0.06f, 0.998f, 0, s, WHITE);
        for (int i = 0; i < 3; i++) { float a = TAU * i / 3 + t * 0.06f, b = clamp((beat - 2 * i) / 10), h = 4 * b * (1 - b); tune(m, i * 2, cos(a) * 1.35f, G + 0.12f + 0.35f * h + 0.08f * sin(t * 0.15f + i), sin(a) * 1.35f, a, 0.3f * sin(t * 0.12f + i), 0.46f * in * (1 - ease(end * 1.4f - 0.15f * i))); }
        TEAR = clamp((beat - 3) / 8); if (t > 38 && beat < 11 && end <= 0) { MAT = 0; crest(m, 0, 0, 1.1f + 0.9f * ease(beat / 10), 0.30f * smooth(beat / 2), 6, 0.2f, t, 3); } TEAR = 0; if (end > 0) petals(m, 0, 0.8f, 0, t - dur + 10, 10, 20, 0.22f, 0.8f, 4); petals(m, 0, 0.3f, 0, t - 1, 12, 14, 0.2f, 0.7f, 6);
    }
    // ------------------------------------------------------------------ Choir of Spirits: three stages open for the three singers
    private static void choir(MagicMesh m, float t, float dur, float r) {
        float end = clamp((t - dur + 12) / 12); for (int k = 0; k < 3; k++) { float a = TAU * (k + 0.5f) / 3, cx = cos(a) * r * 0.62f, cz = sin(a) * r * 0.62f, e = t - 2 * k, in = ease(e / 9), R = r * 0.36f; if (e < 0) continue;
            // the silk runs from his feet, once round the place, and up as a curtain behind the singer
            int c = m.some(40, 24); for (int i = 0; i <= c; i++) { float f = i / (float) c * in, x, y, z; if (f < 0.25f) { float q = f / 0.25f; x = cx * q * (1 - R / (r * 0.62f)); z = cz * q * (1 - R / (r * 0.62f)); y = 0.10f + 0.30f * sin(q * PI); } else { float q = (f - 0.25f) / 0.75f, b = a + PI + TAU * 1.25f * q; x = cx + cos(b) * R * (1 - 0.15f * q); z = cz + sin(b) * R * (1 - 0.15f * q); y = 0.10f + 1.55f * q * q + 0.10f * sin(q * 14 + t * 0.2f); } to(x, G + 0.12f + y - 0.7f * end * f, z, 0.24f * hem(i / (float) c, end)); } silk(m, k == 1 ? GREEN : k == 2 ? NIGHT : RED, 0.15f, 0, k * 3 - t * 0.05f, 1);
            TEAR = Math.max(clamp((t - dur + 9) / 8), 0); MAT = k == 1 ? 1 : 0; if (TEAR < 1) bloom(m, cx, G + 0.02f, cz, 0, 1, 0, 0.05f, R * 0.95f * in, 0.42f * in, 6, t * 0.2f, k + 1); TEAR = 0; MAT = 0;
            for (int i = 0; i < 2; i++) { float q = frac(e / 22 + 0.5f * i), b = a + 2.4f * i + e * 0.06f; tune(m, k * 2 + i, cx + cos(b) * R * 0.8f, G + 0.3f + 1.9f * q, cz + sin(b) * R * 0.8f, b, 0.3f * sin(e * 0.2f + i), 0.55f * smooth(q * 5) * (1 - smooth((q - 0.7f) / 0.3f)) * (1 - end)); } petals(m, cx, 0.3f, cz, e, 13, 10, 0.22f, 0.8f, k + 3); }
        ringDust(m, 0, 0, r * 0.6f, t, 13, 12, 3);
    }
    // ------------------------------------------------------------------ Metronome: a brass dial in the ground, and the beat swings from side to side over it
    private static void metro(MagicMesh m, float t, float dur, float r) {
        float in = ease(t / 8), end = clamp((t - dur + 10) / 10), left = (1 - end), swing = cos(t * PI / 10), beat = t % 10; int side = (int) (t / 10) % 2 == 0 ? 1 : -1, step = (int) (t / 10) % 12;
        for (int i = 0; i < 24; i++) { float a = TAU * i / 24, big = i % 2 == 0 ? 1 : 0, now = i % 2 == 0 && i / 2 == step ? (float) Math.exp(-beat * 0.2f) : 0, h = (0.07f + 0.09f * big) * smooth((t - 0.25f * i) / 3) * (1 - smooth((t - dur + 9 - 0.2f * i) / 4)); if (h < 0.01f) continue; block(m, cos(a) * r * 0.93f, G + h + 0.30f * now, sin(a) * r * 0.93f, cos(a), 0, sin(a), 0, 1, 0, (0.16f + 0.30f * big), h, 0.10f + 0.06f * big, OWN, OWN, now > 0.3f ? WHITE : 0xFFE8D8C8); }
        staff(m, r * 0.60f, r * 0.80f, in, left, 0);
        // the arm: a brass rod with its weight, and the silk it drags through the air
        float A = 0.72f * swing * in, H = 3.9f * r / 6 * in * (1 - smooth(end * 1.3f)), px = -sin(A), py = cos(A); if (H > 0.1f) { MAT = 3; n = 0; for (int i = 0; i <= 4; i++) to(0, G + 0.5f + py * H * i / 4, px * H * i / 4, 0.055f * (1.3f - 0.12f * i)); rope(m, 4, 0, 0, 2, 0xFFFFD98A, true); float w = H * 0.80f; block(m, 0, G + 0.5f + py * w, px * w, 0, py, px, 0, px, -py, 0.24f, 0.34f, 0.17f, OWN, OWN, WHITE); tune(m, 4, 0, G + 0.5f + py * H, px * H, 0, -A, 0.7f); MAT = 0;
            int c = m.some(20, 12); for (int i = 0; i <= c; i++) { float f = i / (float) c, b = 0.72f * cos((t - 8.5f * f) * PI / 10) * in; to(-0.05f - 0.5f * f * f, G + 0.5f + cos(b) * H * (0.90f - 0.25f * f), -sin(b) * H * (0.90f - 0.25f * f), 0.24f * (1 - f) * smooth(f * 9 + 0.3f)); } silk(m, RED, 0.4f, 0.12f, 0, 1); }
        // every beat a half wave to the side it falls on
        TEAR = clamp((beat - 4) / 6); if (t > 8 && end <= 0) { MAT = side > 0 ? 0 : 1; float R = r * (0.15f + 0.75f * ease(beat / 10)), h = 0.55f * smooth(beat / 2) * r / 6; int c = m.some(20, 12); for (int j = 0; j < 5; j++) for (int i = 0; i <= c; i++) { float f = i / (float) c, a = (f - 0.5f) * 2.7f + side * PI / 2, k = h * sin(f * PI) * (1 + 0.2f * sin(f * 19)), d = R + (j == 0 ? -1.4f : j == 1 ? -0.7f : j == 2 ? -0.1f : j == 3 ? 0.45f : 0.5f) * k; put(cos(a) * d, G + 0.01f + (j == 0 ? 0 : j == 1 ? 0.35f : j == 2 ? 0.92f : j == 3 ? 0.95f : 0.6f) * k, sin(a) * d); } skin(m, c + 1, false, 0.04f, 0, WHITE, side + 4); MAT = 0; } TEAR = 0;
        ringDust(m, 0, 0, r * 0.9f, t, 12, 14, 3); if (end > 0) petals(m, 0, 1.5f, 0, t - dur + 10, 10, 16, 0.3f, 0.9f, 4);
    }
    // ------------------------------------------------------------------ Harmony: three voices, three silks, one braid
    private static void harmony(MagicMesh m, float t, float dur, float r) {
        float R = r * 0.94f * ease(t / 15), end = clamp((t - dur + 12) / 12), w = r / 12; for (int k = 0; k < 3; k++) { int c = m.some(64, 34); c = Math.min(c, 62); for (int i = 0; i <= c; i++) { float a = TAU * i / c, b = 6 * a + t * 0.18f + TAU * k / 3; to(cos(a) * (R + 0.55f * w * cos(b)), G + 0.85f * w + 0.55f * w * sin(b) * smooth(t / 5) - 0.6f * end * w, sin(a) * (R + 0.55f * w * cos(b)), 0.34f * w * (1 - clamp(end * 1.7f - 0.7f * rnd(i % c / 4, k)))); } silk(m, k, 0.2f, 0, k * 3 + t * 0.05f, 1); }
        for (int i = 0, k = m.some(9, 5); i < k; i++) { float a = TAU * i / k + t * 0.02f, s = 1.05f * w * smooth((t - 4) / 5) * (1 - ease((t - dur + 9 - 0.4f * i) / 6)); tune(m, i % 3 == 0 ? 4 : i % 3 == 1 ? 1 : 5, cos(a) * (R - 1.2f * w), G + 0.35f + 0.4f * w * Math.abs(sin(t * 0.22f + i * 1.1f)), sin(a) * (R - 1.2f * w), a, 0.2f * sin(t * 0.22f + i), s); }
        MAT = 1; TEAR = clamp((t - 9) / 11); if (TEAR < 1) crest(m, 0, 0, Math.max(0.3f, R * 0.90f), 0.6f * w * smooth(t / 3), 9, 0.2f, t * 0.4f, 4); TEAR = 0; MAT = 0; petals(m, 0, 1.2f, 0, t, 14, 18, 0.5f, 1, 4); ringDust(m, 0, 0, Math.max(1, R), t, 16, 12, 4);
    }
    /** What it does to each of them: the same braid round the body, and the chord of three over the head. */
    private static void chord(MagicMesh m, float t, float dur, float p) {
        boolean me = own(m, 0, 0); float R = me ? 2.2f : p, H = me ? 0.62f : 1, in = ease(t / 9), end = clamp((t - dur + 12) / 12); for (int k = 0; k < 3; k++) { int c = m.some(20, 12); for (int i = 0; i <= c; i++) { float f = i / (float) c, a = TAU * (1.05f * f * in + k / 3f) + t * 0.09f; to(cos(a) * (me ? 1 : 0.72f + 0.12f * sin(f * 9)) * R, (-0.85f + (1.6f * f * in + 1.1f * end * f) * H) * p, sin(a) * (me ? 1 : 0.72f + 0.12f * sin(f * 9)) * R, 0.13f * p * hem(f, end)); } silk(m, k, 0, 0, k * 3 + t * 0.07f, 1); }
        for (int k = 0; k < 3; k++) { float s = 0.55f * p * ease((t - 4 - 3 * k) / 5) * (1 - ease((t - dur + 10 - 2 * k) / 6)); tune(m, k == 0 ? 0 : k == 1 ? 3 : 2, 0, (1.15f + 0.16f * k + 0.05f * sin(t * 0.2f + k)) * p, (k - 1) * 0.46f * p, PI, 0.12f * sin(t * 0.18f + k), s); } petals(m, 0, 0, 0, t - 2, 12, 12, 0.18f * p, 0.7f, 5);
    }
    // ------------------------------------------------------------------ Grand Finale: the whole score is let go at once
    private static void finale(MagicMesh m, float t, float dur, float r) {
        boolean low = own(m, 0, 0); float k = r / 14, end = clamp((t - dur + 13) / 13), go = 1 - (float) Math.exp(-t * 0.13f);
        for (int j = 0; j < 4; j++) { int c = m.some(34, 18); float a0 = TAU * j / 4; for (int i = 0; i <= c; i++) { float f = i / (float) c, a = a0 + 2.9f * f + 0.020f * t + 0.9f * go, d = (0.9f + 12.6f * f * go) * k; to(cos(a) * d, G + ((low ? 0.25f : 2.7f * (1 - f) * (1 - f)) + (low ? 0.15f : 0.55f) + (low ? 0.25f : 0.75f) * sin(f * 9 - t * 0.30f) * (0.4f + 0.6f * f)) * k * (1 - 0.8f * end) + 0.1f, sin(a) * d, (0.42f + 0.40f * f) * k * hem(0.05f + 0.95f * f, end) * smooth(t / 2)); } silk(m, j == 1 ? GREEN : j == 3 ? NIGHT : RED, 0.35f, 0.04f, j * 2 - t * 0.12f, 1); }
        float up = ease((t + 1) / 4), ring = (float) Math.exp(-t * 0.10f) * sin(t * 1.5f), a = 0.10f * ring + 1.35f * end * end, c0 = cos(a), s0 = sin(a), y = G + (3.1f + 1.3f * (1 - up) - 2.4f * end * end) * k, sz = 0.135f * k * up * (1 - smooth((end - 0.75f) / 0.25f)); if (sz > 0.002f) place(m, CLEF, 0, y, 0, 0, s0, c0, 0, c0, -s0, sz, WHITE);
        for (int i = 0; i < 3; i++) { float e = t - 0.3f - 6.5f * i, q = 1 - (float) Math.exp(-Math.max(0, e) * 0.15f); TEAR = clamp((e - 12) / 13); if (e > 0 && TEAR < 1) { MAT = i % 2; crest(m, 0, 0, (1 + 13.2f * q) * k, (1.9f - 0.45f * i) * k * smooth(e / 2.5f) * (1 - 0.45f * q), 9 + 2 * i, 0.22f, t * 0.5f, i + 3); } TEAR = 0; MAT = 0; }
        TEAR = clamp((t - 7) / 10); if (TEAR < 1) bloom(m, 0, G + 2.2f * k, 0, 0, 1, 0, 0.6f * k, (1.4f + 3.6f * ease(t / 10)) * k, (1.4f + 1.8f * ease(t / 10)) * k, 7, t, 3); TEAR = 0;
        throwNotes(m, 0, 2.5f * k, 0, t, dur - 2, 10, 11.5f * k, 3.6f * k, 1.7f * k, 5); ringDust(m, 0, 0, 12 * k * go, t, 24, 20, 5); petals(m, 0, 3 * k, 0, t, 20, 30, 1.3f * k, 2.2f, 6); flash(m, 0, 4 * k, 0, 3.2f * k, t, PALE, GOLD, 4);
    }
    // ------------------------------------------------------------------ Heal Lullaby: a harp plays behind him over still water
    private static void heal(MagicMesh m, float t, float dur, float r) {
        float k = Math.min(1.3f, r / 8), in = ease(t / 9), end = clamp((t - dur + 14) / 14), sz = 0.094f * k * in * (1 - smooth((end - 0.5f) / 0.5f));
        if (sz > 0.004f) { float by = G + 0.05f - 0.6f * smooth(end); place(m, HARP, -1.55f * k, by, 0, 0, 0, 1, -0.05f, 0.9987f, 0, sz, WHITE); MAT = 1; for (int i = 0; i < 6; i++) { float z = (-6.4f + 2.76f * i) * sz, lo = (i == 0 ? 24.0f : i == 1 ? 19.4f : i == 2 ? 14.6f : i == 3 ? 9.8f : i == 4 ? 5.0f : 2.6f) * sz, b = ((t - 5 * i) % 30 + 30) % 30; string(m, -1.47f * k, by + lo, z, -1.47f * k, by + 28.2f * sz, z, 0, 0, 1, 0.09f * k * (float) Math.exp(-b * 0.12f), 2, t * 1.9f, 0.022f * k, 8); } MAT = 0; }
        MAT = 1; for (int i = 0; i < 3; i++) { float e = t - 3 - 13 * i, q = ease(e / 30); TEAR = clamp((e - 12) / 17); if (e > 0 && TEAR < 1) crest(m, 0, 0, 0.6f + r * 0.95f * q, 0.34f * smooth(e / 5) * (1 - 0.3f * q), 7 + i, 0.18f, t * 0.12f, i + 3); } TEAR = 0; MAT = 0;
        int c = m.some(56, 30); for (int i = 0; i <= c; i++) { float f = i / (float) c, a = PI - TAU * 1.08f * f * ease(t / 16) - t * 0.012f, d = (1.3f + (r * 0.60f - 1.3f) * smooth(f * 1.6f)) * (0.4f + 0.6f * in); to(cos(a) * d, G + (1.95f * (1 - f) * (1 - f) * (1 - f) * (1 - f) + 0.50f + 0.22f * sin(f * 13 + t * 0.10f)) * k - 0.6f * end, sin(a) * d, 0.30f * k * hem(f, end)); } silk(m, GREEN, 0.15f, 0, -t * 0.06f, 1);
        for (int i = 0, z = m.some(11, 6); i < z; i++) { float a = TAU * (i + rnd(i, 3)) / z, d = r * (0.22f + 0.6f * rnd(i, 4)), e = t - 4 - 1.6f * i, q = e / 34; if (e < 0 || q > 1) continue; bubble(m, cos(a) * d + 0.2f * sin(t * 0.1f + i), G + 0.2f + 2.6f * q, sin(a) * d, (0.16f + 0.20f * rnd(i, 5)) * k * smooth(e / 6) * (q > 0.94f ? 1.25f : 1), 0.06f * sin(t * 0.3f + i), i); }
        for (int i = 0, z = m.some(6, 3); i < z; i++) { float a = TAU * (i + 0.5f) / z, e = t - 6 - 3 * i, q = e / 30, d = r * 0.42f; if (e < 0 || q > 1) continue; tune(m, i % 2 == 0 ? 2 : 3, cos(a + 0.4f * sin(q * 6)) * d, G + 0.05f + 2.9f * (1 - q) * (1 - q), sin(a + 0.4f * sin(q * 6)) * d, a, 0.5f * sin(e * 0.18f + i), 0.62f * k * smooth(e / 5) * (1 - smooth((q - 0.85f) / 0.15f))); } petals(m, 0, 1, 0, t - 2, 20, 14, 0.2f, 0.6f, 3);
    }
    // ------------------------------------------------------------------ Mother Lullaby: the moon holds a cradle of silk, and rocks it
    private static void cradle(MagicMesh m, float t, float dur, float r) {
        float k = r / 1.6f, in = ease(t / 9), end = clamp((t - dur + 11) / 11), rock = 0.16f * sin(t * 0.13f) * in, up = G + (4.2f - 0.9f * in + 1.5f * end * end) * k, c0 = cos(rock), s0 = sin(rock), sz = 0.072f * k * in * (1 - smooth((end - 0.6f) / 0.4f));
        // the moon lies on its back over the sleeper, face down to him
        if (sz > 0.003f) place(m, MOONLET, 0, up - 15 * sz * s0, 15 * sz * c0, 0, c0, s0, 0, s0, -c0, sz, WHITE);
        for (int j = 0; j < 2; j++) { int c = m.some(30, 18); for (int i = 0; i <= c; i++) { float f = i / (float) c * 2 - 1, b = f * 1.45f, z = sin(b) * 1.0f, y = 3.0f - 2.55f * cos(b * 0.98f) * in; y = Math.max(0.35f - 0.12f * j, y); float Z = z + rock * (2.9f - y) * 1.1f, slack = 0.5f * end; to((0.42f - 0.84f * j) * k * (0.55f + 0.45f * cos(b)), G + (y - slack * cos(b)) * k, Z * k, 0.27f * k * hem((f + 1) / 2, end)); } silk(m, j == 0 ? RED : NIGHT, 1.15f - 2.3f * j, 0, j * 4, 1); }
        for (int i = 0, z = m.some(5, 3); i < z; i++) { float q = frac(t / 34 + i / (float) z), a = i * 2.4f; bubble(m, (0.35f + 0.4f * q) * cos(a + q * 2) * k, G + (1.4f + 1.9f * q) * k, (0.35f + 0.5f * q) * sin(a + q * 2) * k, 0.17f * k * smooth(q * 4) * (1 - smooth((q - 0.9f) / 0.1f)) * in * (1 - end), 0.05f, i); }
        for (int i = 0; i < 3; i++) { float a = TAU * i / 3 - t * 0.03f, e = 0.5f + 0.5f * sin(t * 0.13f + i * 2); tune(m, i == 1 ? 2 : 3, cos(a) * 1.25f * k, G + (0.35f + 0.5f * e) * k, sin(a) * 1.25f * k, a, 0.4f * sin(t * 0.13f + i), 0.42f * k * in * (1 - end)); }
        MAT = 1; TEAR = clamp((t - 6) / 12); if (TEAR < 1) crest(m, 0, 0, 0.5f + 1.3f * ease(t / 14) * k, 0.28f * k, 6, 0.15f, 0, 4); TEAR = 0; MAT = 0; if (end > 0) petals(m, 0, 1.6f, 0, t - dur + 11, 11, 18, 0.2f, 0.7f, 4);
    }
    /** What the singer does for it: a silk leaves the mouth in slow loops, and three notes with it. */
    private static void sung(MagicMesh m, float t, float dur, float p) {
        float in = ease(t / 14), end = clamp((t - dur + 14) / 14); int c = m.some(34, 20); for (int i = 0; i <= c; i++) { float f = i / (float) c * in, x = (0.75f + 3.4f * f) * p; to(x, (0.02f + 0.24f * sin(f * 6.5f - t * 0.10f) * f - 0.18f * f - 0.5f * end * f) * p, (0.15f + 0.62f * sin(f * 5 + 0.6f + t * 0.05f) * f) * p, 0.22f * p * hem(0.04f + 0.96f * i / c, end) * (0.35f + 0.65f * f)); } silk(m, RED, 0.3f, 0.22f, -t * 0.12f, 1);
        for (int i = 0; i < 3; i++) { float e = t - 5 * i, q = e / 24; if (e < 0 || q > 1) continue; tune(m, i == 1 ? 2 : 3, (1.0f + 3.0f * q) * p, (0.15f + 1.0f * q + 0.15f * sin(e * 0.3f)) * p, (0.45f - 0.8f * (i % 2)) * (0.4f + q) * p, -PI / 2 + 0.4f * sin(e * 0.2f), 0.3f * sin(e * 0.25f), 0.42f * p * smooth(e / 4) * (1 - smooth((q - 0.7f) / 0.3f))); } petals(m, 1.0f, 0.4f, 0.1f, t, 12, 8, 0.12f, 0.5f, 4);
    }
    // ------------------------------------------------------------------ Forte Bubbles: a note caught in soap
    private static void forte(MagicMesh m, float t, float dur, float len) {
        float head = 1.0f + 1.6f * t, over = head - len, r = 0.22f + 0.42f * smooth(t / 5); if (over < 1.5f) { float x = Math.min(head, len), near = 1 - smooth((x - 0.8f) / 4), y = HY * near + 0.12f * sin(x * 0.7f), z = HZ * near; bubble(m, x, y, z, r, 0.09f * sin(t * 1.3f), 1); tune(m, 1, x, y - 0.32f * r * 1.6f, z, -PI / 2 + 0.3f * sin(t * 0.5f), 0.5f * sin(t * 0.8f), r * 1.05f); }
        for (int i = 0, k = m.some(13, 7); i < k; i++) { float x = 1.3f + (len - 1.6f) * i / k, e = t - (x - 1.0f) / 1.6f; if (e < 0 || e > 11) continue; float a = i * 2.4f, d = 0.18f + 0.075f * e, s = (0.07f + 0.13f * rnd(i, 3)) * smooth(e / 2) * (e > 9.5f ? 1.3f : 1); bubble(m, x, 0.04f * e + d * sin(a), d * cos(a) + 0.2f, s, 0.06f * sin(t + i), i + 2); }
        TEAR = clamp((t - 2) / 4); if (TEAR < 1) { MAT = 1; bloom(m, HX + 0.35f + 0.22f * t, HY - 0.05f, HZ + 0.10f, 1, 0, 0.1f, 0.04f, 0.15f + 0.05f * t, 0.30f, 5, t, 1); MAT = 0; } TEAR = 0; petals(m, HX + 0.5f, HY, HZ, t, 7, 8, 0.16f, 0.5f, 3);
    }
    private static void pop(MagicMesh m, float t, float dur, float p) {
        float o = ease(t / 5), fall = clamp((t - 5) / (dur - 6)); for (int k = 0; k < 2; k++) { MAT = 1 - k; TEAR = clamp((t - 6 - 2 * k) / 9); if (TEAR < 1) bloom(m, 0, (-0.80f - 0.25f * fall) * p, 0, 0, 1, 0, (0.55f - 0.25f * k) * p, (1.0f + 1.25f * o - 0.55f * k) * p, (0.75f + 0.65f * o + 0.35f * k) * p * (1 - 0.55f * fall), 7 - k, t * 0.6f, k); } TEAR = 0;
        MAT = 1; TEAR = clamp((t - 5) / 9); if (TEAR < 1) crest(m, 0, 0, (0.6f + 2.2f * o) * p, 0.42f * p * smooth(t / 2), 8, 0.25f, t, 4); TEAR = 0; MAT = 0;
        for (int i = 0, k = m.some(12, 6); i < k; i++) { float a = TAU * (i + rnd(i, 3)) / k, v = 0.16f + 0.12f * rnd(i, 4), e = t - 0.4f * rnd(i, 7), f = (1 - (float) Math.exp(-0.14f * e)) / 0.14f, h = -0.2f + (0.5f + 0.9f * rnd(i, 5)) * f * 0.22f; if (e < 0 || e > dur * (0.55f + 0.4f * rnd(i, 6))) continue; bubble(m, cos(a) * v * f * 1.7f * p, h * p, sin(a) * v * f * 1.7f * p, (0.10f + 0.15f * rnd(i, 6)) * p, 0.1f * sin(t + i), i); }
        throwNotes(m, 0, 0, 0, t, dur, 4, 1.9f * p, 1.2f * p, 0.68f * p, 1); flash(m, 0, 0, 0, 1.1f * p, t, PALE, FOAM, 5); petals(m, 0, 0, 0, t, 13, 20, 0.40f * p, 1, 3); ringDust(m, 0, 0, 1.6f * p, t, 12, 8, 3);
    }
    // ------------------------------------------------------------------ Silver Spiral: a screw of silver and silk, bored through the air
    private static void spiral(MagicMesh m, float t, float dur, float len) {
        float head = Math.min(len + 0.4f, 1.4f + 1.9f * t), end = clamp((t - dur + 6) / 6), run = head - 1.0f; MAT = 3;
        for (int k = 0; k < 2; k++) { int c = m.some(58, 32); for (int i = 0; i <= c; i++) { float f = i / (float) c, x = head - run * f * (1 - end * 0.6f), back = head - x, R = (0.20f + 0.75f * smooth((x - 0.6f) / 6)) * smooth(back / 2.2f) * (1 + 0.5f * end), a = back * 1.35f - t * 0.75f + PI * k; to(x, HY * (1 - smooth(x / 5)) + sin(a) * R, HZ * (1 - smooth(x / 5)) + cos(a) * R, (0.05f + 0.10f * smooth(x / 6)) * hem(0.10f + 0.90f * f, end)); } if (k == 0) rope(m, m.detail() > 0.6f ? 4 : 2, 0, 0, 3, WHITE, true); else { for (int i = 0; i < n; i++) PW[i] *= 1.9f; silk(m, GREEN, 0, 0, -t, 1); } }
        if (head < len) { n = 0; for (int i = 0; i <= 5; i++) { float f = i / 5f; to(head + 0.9f - 1.5f * f, 0, 0, 0.26f * f * (f > 0.95f ? 0.2f : 1)); } rope(m, 4, 0, 0, 5, WHITE, true); } MAT = 0;
        for (int i = 0, k = m.some(7, 4); i < k; i++) { float back = 1.6f + 1.9f * i, x = head - back; if (x < 1.8f) continue; float R = 0.35f + 0.85f * smooth((x - 0.6f) / 6), a = back * 1.35f - t * 0.75f + PI * 0.5f; tune(m, i % 2 == 0 ? 2 : 5, x, sin(a) * R - 0.2f, cos(a) * R, -PI / 2 + 0.5f * sin(a), 0.4f * cos(a), 0.55f * (1 - end)); }
        for (int i = 0; i < 6; i++) { float x = len * (0.2f + 0.15f * i), e = t - (x - 1.4f) / 1.9f; if (e > 0) { ringDust(m, x, 0, 0.8f, e, 9, 4, i + 4); petals(m, x, -0.3f, 0, e, 7, 5, 0.25f, 0.6f, i * 2 + 1); } } float e = t - (len - 1.4f) / 1.9f; flash(m, len, 0, 0, 0.9f, e, PALE, FOAM, 3);
    }
    // ------------------------------------------------------------------ Requiem of the World: the score is written round the whole field, stops, and comes down
    private static void requiem(MagicMesh m, float t, float dur, float r) {
        float hit = dur > 140 ? 110 : dur * 0.55f, k = r / 21, e = t - hit, write = clamp(t / (hit * 0.62f)), hush = smooth((t - hit + 14) / 5) * (e < 0 ? 1 : 0), end = clamp((t - dur + 24) / 24), run = Math.min(t, hit - 12), low = e < 0 ? 0 : ease(e / 13); PaintFigure.rest();
        // two endless silks climb round the field; at the stroke they whip down and out over the ground
        for (int j = 0; j < 2; j++) { int c = 62; if (m.detail() < 0.6f) c = 36; for (int i = 0; i <= c; i++) { float f = i / (float) c, w = clamp(write * 1.15f - f * 0.15f), a = TAU * 1.45f * f * write + PI * j + run * 0.008f + 0.5f * low, d = mix(r * (0.90f - 0.34f * f), r * (0.35f + 0.70f * f), low), h = mix((1.6f + 11.5f * f + 0.8f * sin(5 * f * TAU + run * 0.07f + j) * (1 - 0.7f * hush)) * k, (0.75f + 0.65f * sin(f * 26 - t * 0.35f)) * k * (1 - 0.8f * end), low); to(cos(a) * d, G + h, sin(a) * d, (1.15f - 0.35f * f) * k * w * hem(f, end)); } silk(m, j == 0 ? NIGHT : RED, 0.12f + 0.5f * low, 0, j * 4 - run * 0.05f, 1); }
        // the great clef that opens the score, behind him, and falls with it
        float up = ease((t - 4) / 24), tip = e < 34 ? 0.05f * (e > 0 ? (float) Math.exp(-e * 0.08f) * sin(e * 1.1f) : 0) : 1.45f * Math.min(1, (e - 34) * (e - 34) / 260f), sink = smooth((t - dur + 12) / 12), cz = cos(tip), sz = sin(tip), size = 0.33f * k; if (up > 0.01f && sink < 1) place(m, CLEF, -r * 0.42f, G + (-12 * (1 - up) + 0.2f - 5 * sink) * k, 0, 0, sz, cz, 0, cz, -sz, size, WHITE); if (up > 0.01f) { slabs(m, -r * 0.42f, 0, 2.0f * k, t - 4, dur - 10, 7, 1.1f * k, 5); ringDust(m, -r * 0.42f, 0, 3 * k, t - 4, 24, 6, 5); if (e > 48) ringDust(m, -r * 0.42f, 6 * k, 4 * k, e - 49, 14, 7, 9); }
        // nine heavy notes, set into the score one after the other; they drop like bells and stand in the turf
        for (int i = 0; i < 9; i++) { float T = hit * (0.10f + 0.055f * i), b = t - T; if (b < 0) continue; float a = TAU * i / 9 + 0.35f, d = r * (0.66f - 0.20f * (i % 3 == 1 ? 1 : 0)), h = (5.2f + 1.3f * (i % 3)) * k, late = 1.2f * (i % 3), f = e < 0 ? 0 : clamp((e - late) / 6), y = mix(h + 0.35f * k * sin(run * 0.09f + i) * (1 - hush), 0.0f, f * f), after = e - late - 6, tilt = after > 0 ? 0.28f * (i % 2 * 2 - 1) * (1 + 0.4f * (float) Math.exp(-after * 0.12f) * sin(after * 1.2f)) + (i % 2 * 2 - 1) * 1.1f * smooth((t - dur + 26 - i) / 9) : 0.12f * sin(run * 0.07f + i) * (1 - hush), s = 3.1f * k * ease(b / 9) * (1 - smooth((t - dur + 9 - 0.4f * i) / 7)), X = cos(a) * d, Z = sin(a) * d; if (m.detail() < 0.6f && i % 2 == 1) continue; tune(m, i, X, G + y - (after > 0 ? 0.25f * k : 0), Z, a, tilt, s); if (b < 8 && e < 0) petals(m, X, G + h + k, Z, b, 9, 5, 0.35f * k, 1.6f, i);
            if (after > 0) { slabs(m, X, Z, 0.8f * k, after, dur - hit - late - 10, 5, 0.6f * k, i + 3); ringDust(m, X, Z, 1.7f * k, after, 14, 4, i + 20); } }
        // the three slow waves
        if (e > 0) { for (int i = 0; i < 3; i++) { float b = e - 11 * i, q = 1 - (float) Math.exp(-Math.max(0, b) * 0.11f); TEAR = clamp((b - 16) / 14); if (b <= 0 || TEAR >= 1) continue; MAT = i % 2; crest(m, 0, 0, (1.5f + 21 * q) * k, (4.0f - 0.9f * i) * k * smooth(b / 3.5f) * (1 - 0.4f * q), 8 + 2 * i, 0.22f, t * 0.35f, i + 3); ringDust(m, 0, 0, Math.max(2, 20 * q * k), b, 22, 10, i + 30); } TEAR = clamp((e - 9) / 12); MAT = 0; if (TEAR < 1) bloom(m, 0, G + 3.2f * k, 0, 0, 1, 0, 0.8f * k, (2.2f + 7 * ease(e / 14)) * k, (3 + 5 * ease(e / 14)) * k, 8, t, 2); TEAR = 0; }
        else { MAT = 0; staff(m, r * 0.30f, r * 0.50f, write, 1 - 0.5f * hush, run); }
        flash(m, 0, 6 * k, 0, 6 * k, e, PALE, PINK, 5); petals(m, 0, 5 * k, 0, e, 26, 30, 1.0f * k, 3, 4); scar(m, 0, 0, r * 0.6f, e, 1 - smooth((t - dur + 12) / 12), 10, 5);
    }
}
