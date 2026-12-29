package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Sound Magic: air you can see being pushed. A note is a fluted bell of blue pressure with a hard lip, bass is the same in violet and lifts the ground, silence is grey and flat; whatever it passes trembles, hops or comes apart. */
final class SoundSpells extends MagicArt {
    private static final String[] PAGES = {"attribute_bolt", "attribute_cut", "attribute_field", "attribute_domain", "attribute_guard", "sound_speaker", "sound_silence", "sound_resonance", "sound_boom", "tuning_fork_strike", "piercing_shriek", "sonic_echolocation", "bass_drop", "subsonic_lance", "sound_barrier", "ultimate_sound"};
    private static final int BOLT = 0, CUT = 1, FIELD = 2, BOOM = 3, PLATE = 4, STACK = 5, SILENCE = 6, SHATTER = 7, MACH = 8, FORK = 9, SHRIEK = 10, ECHO = 11, BASS = 12, LANCE = 13, BARRIER = 14, ULTIMATE = 15;
    @Override String[] pages() { return PAGES; }
    private static final float HX = 0.70f, HY = -0.34f, HZ = 0.36f;
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) { if (dur < 13 && len < 2.2f) return true; clear(); G = -1.55f; switch (spell) { case BOLT -> bolt(m, t, dur, len); case CUT -> cut(m, t, dur, len); case MACH -> mach(m, t, dur, len); case FORK -> fork(m, t, dur, len); case SHRIEK -> shriek(m, t, dur, len); case LANCE -> lance(m, t, dur, len); default -> { return false; } } return true; }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) { clear(); G = 0.03f; switch (spell) { case FIELD -> field(m, t, dur, r); case BOOM -> boom(m, t, dur, r); case PLATE -> { plate(m, t, dur, r); OwnEye.calm(m, t, dur); } case STACK -> stack(m, t, dur, r); case SILENCE -> silence(m, t, dur, r); case SHATTER -> shatter(m, t, dur, r); case MACH -> broke(m, t, dur, r); case ECHO -> echo(m, t, dur, r); case BASS -> bass(m, t, dur, r); case BARRIER -> barrier(m, t, dur, r); case ULTIMATE -> collapse(m, t, dur, r); default -> { return false; } } return true; }
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) { clear(); G = -0.95f; switch (spell) { case BOLT -> rung(m, t, dur, p); case FORK -> note(m, t, dur, p); default -> { return false; } } return true; }
    @Override float blow(int spell, float dur) { return switch (spell) { case BOOM, BASS -> 0.5f; case ULTIMATE -> dur > 140 ? 110 : -1; default -> -1; }; }

    // ------------------------------------------------------------------ the kit of this magic
    static final int WHITE = 0xFFFFFFFF, INK = 0xFF0B0A10, DUST = 0xFF8E7F70, MUD = 0xFF5A4238;
    static final float TAU = 6.2832f, PI = 3.1416f;
    static final int KIT = picture("magic_kit_sound");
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
    private static final PaintFigure TINES = figure("sound_fork"), MALLET = figure("sound_mallet"), BELL = figure("sound_bell");
    private static PaintFigure figure(String name) { return new PaintFigure(name, KIT); }
    private static void clear() { n = 0; g = 0; TEAR = 0; HAIR = 0.72f; MAT = 0; PaintFigure.rest(); }
    private static final int PALE = 0xFFFFFFFF, SKY = 0xFFA8ECFB, BLUE = 0xFF1B78B4, LILAC = 0xFFD2AAFA, PLUM = 0xFF5829A0, ASH = 0xFF9CA0AE, SOOT = 0xFF3E404C;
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
        if (G < -1.2f && dx > 0.7f && own(m, 0, 0)) { float k = 0.45f + 0.55f * clamp((x - 2) / 6); r1 *= k; r0 = r1 * 0.9f; sweep *= 0.25f; amp *= 0.3f; spike *= 0.4f; }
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
    /** Broken glass of a note: small lit plates that tumble and fall. */
    private static void shards(MagicMesh m, float x, float y, float z, float e, float life, int many, float speed, float size, int salt) {
        if (e < 0 || e > life) return; for (int i = 0, k = m.some(many, many / 2); i < k; i++) { float a = TAU * (i + rnd(i, salt)) / k, v = speed * (0.5f + 0.5f * rnd(i, salt + 1)), f = (1 - (float) Math.exp(-0.14f * e)) / 0.14f, Y = Math.max(G + 0.04f, y + (0.4f + 1.1f * rnd(i, salt + 2)) * v * f - 0.030f * e * e), w = e * 0.5f * (0.4f + rnd(i, salt + 3)) + i, c = cos(w), s = sin(w), b = cos(w * 0.7f), d = sin(w * 0.7f), r = size * (0.5f + 0.7f * rnd(i, salt + 4)) * (1 - smooth((e - life + 5) / 5)); block(m, x + cos(a) * v * f, Y, z + sin(a) * v * f, c * b, s, c * d, -s * b, c, -s * d, r, r * 0.6f, r * 0.12f, OWN, OWN, MAT == 1 ? 0xFFE0A0FF : WHITE); }
    }

    // ------------------------------------------------------------------ Sonic Bolt: the flying fork drags its own note behind it
    private static void bolt(MagicMesh m, float t, float dur, float len) {
        float head = 0.9f + 2.4f * t, over = Math.max(0, head - len); TEAR = smooth((t - dur + 3.5f) / 3.5f);
        for (int i = 0; i < 5; i++) { float x = head - 0.9f - 2.1f * i - over * 0.4f, age = i * 0.9f; if (x < 0.8f || x > len) continue; float r = (0.42f + 0.26f * age) * (own(m, 0, 0) ? 1.7f : 1), k = 0.25f + 0.75f * smooth((x - 0.8f) / 5), y = HY * (1 - x / len), z = HZ * (1 - x / len); MAT = 0; bell(m, x, y, z, 1, 0, 0, r * 0.45f * k, r * k, 0.55f + 0.12f * i, 0.13f, 1.5f, t * 1.6f + i, 0, 0, i + 2); }
        float tail = Math.max(HX + 0.3f, head - 11); if (head > 2.5f) trace(m, tail, HY * (1 - tail / len), HZ, Math.min(len, head - 0.8f), 0, 0, 0.34f, t * 1.5f, 0.035f, 30, 4);
        float e = t * 1.2f; TEAR = clamp((e - 2) / 3); if (e < 5) bell(m, HX + 0.5f + 0.25f * e, HY, HZ, 1, 0, 0, 0.10f + 0.05f * e, 0.22f + 0.11f * e, 0.2f, 0.05f, 1, e, 0, 0, 9); TEAR = 0; bits(m, HX + 0.5f, HY, HZ, 0.9f, 0, 0, t, 6, 10, 0.24f, 0.6f, BLUE, PALE, 4);
    }
    private static void rung(MagicMesh m, float t, float dur, float p) {
        float o = ease(t / 6), end = clamp((t - 5) / (dur - 6)); for (int i = 0; i < 2; i++) { float s = i * 2 - 1; TEAR = clamp(end * 1.1f - 0.1f * i); bell(m, s * (0.25f + 0.75f * o) * p, 0.1f, 0, s, 0, 0, (0.25f + 0.75f * o) * p, (0.55f + 1.35f * o) * p, 0.55f * p, 0.14f * p, 2, t * 1.4f, 0, 0, i + 3); }
        TEAR = clamp((t - 4) / (dur - 6)); float buzz = 0.30f * p * (float) Math.exp(-t * 0.10f); for (int i = 0; i < 3; i++) hoop(m, 0, (-0.55f + 0.6f * i) * p, 0, 0, 1, 0, (0.62f + 0.05f * t) * p, buzz, 6, t * 2.6f + i * 1.3f, 0.05f * p); TEAR = 0;
        flash(m, 0, 0.1f, 0, 1.0f * p, t, PALE, SKY, 5); bits(m, 0, 0.1f, 0, 0, 0.1f, 0, t, 12, 22, 0.40f * p, 0.9f, BLUE, SKY, 8); ringDust(m, 0, 0, 1.1f * p, t, 11, 9, 3);
    }
    // ------------------------------------------------------------------ Sound Wave: a wide bow of rippling air through everything in the line
    private static void cut(MagicMesh m, float t, float dur, float len) {
        float head = 1.6f + 1.75f * t;
        for (int b = 0; b < 3; b++) { float x = head - 1.5f * b, late = clamp((x - len + 1) / 4); if (x < 1.4f) continue; TEAR = clamp(Math.max(late, (t - dur + 4 - b * 0.0f) / 4)); x = Math.min(x, len + 0.6f); float wide = (0.9f + 2.3f * smooth(x / 9)) * (1 - 0.14f * b), high = (0.62f - 0.13f * b) * smooth(x / 4); int c = m.some(34, 18), rows = 5;
            for (int j = 0; j < rows; j++) { float q = j / (rows - 1f); for (int i = 0; i <= c; i++) { float f = i / (float) c * 2 - 1, thin = 1 - f * f, a = f * 1.25f, beat = 0.42f * high * sin(f * 15 + t * 1.9f + b) * (0.4f + 0.6f * thin); put(x - 1.05f * wide * (1 - cos(a)) - (1 - q) * (i % 2 == 0 ? 0.5f : 1.0f + 0.9f * rnd(i, b + 9)) * (0.35f + 0.55f * thin) * (0.6f + 0.4f * wide), -0.55f + beat + high * (0.15f + thin) * sin(q * PI * 1.0f - PI * 0.5f) * (j == rows - 1 ? 0.15f : 1), sin(a) * wide); } }
            skin(m, c + 1, false, 0.07f, 0.03f, WHITE, b + 3); }
        TEAR = 0; for (int i = 0; i < 9; i++) { float x = 2.2f + (len - 2.2f) * i / 8, e = t - (x - 1.6f) / 1.75f; if (e < 0) continue; float w = 0.9f + 2.0f * smooth(x / 9); for (int s = -1; s <= 1; s += 2) { ringDust(m, x, s * w * 0.8f, 0.8f, e, 9, 3, i * 2 + s + 20); bits(m, x, -0.6f, s * w, 0.8f, 0.2f, s * 0.6f, e, 6, 4, 0.22f, 0.7f, BLUE, PALE, i * 2 + s); } }
        for (int s = -1; s <= 1; s += 2) { float a = Math.max(1.5f, head - 7), b = Math.min(len, head - 1.8f); TEAR = clamp((t - dur + 5) / 5); if (b > a + 1) trace(m, a, -0.6f, s * (0.7f + 1.2f * smooth(a / 9)), b, -0.6f, s * (0.7f + 1.7f * smooth(b / 9)), 0.30f, t * 1.3f, 0.035f, 22, 6 + s); }
    }
    // ------------------------------------------------------------------ Resonance Field: sand draws the note on the ground, and every second another one
    private static void field(MagicMesh m, float t, float dur, float r) {
        float in = ease(t / 7), end = clamp((t - dur + 9) / 9), beat = t % 20; int turn = (int) (t / 20) % 5, fold = turn == 0 ? 6 : turn == 1 ? 8 : turn == 2 ? 5 : turn == 3 ? 10 : 7, was = turn == 0 ? 6 : turn == 1 ? 6 : turn == 2 ? 8 : turn == 3 ? 5 : 10; float go = smooth(beat / 5), hop = beat < 5 && t > 5 ? sin(beat / 5 * PI) : 0;
        MAT = 3; for (int k = 0; k < 3; k++) { float R = r * (0.24f + 0.30f * k) * in, w = (0.10f + 0.035f * k) * (r / 5) * (1 - end); int c = m.some(60, 34); if (w < 0.01f) continue;
            for (int j = 0; j < 3; j++) for (int i = 0; i <= c; i++) { float a = TAU * (i % c) / c, A = cos(was * a + k * PI), B = cos(fold * a + k * PI), v = mix(A, B, go) * (k == 2 ? 0.13f : 0.24f), d = R * (1 + v) + (j - 1) * w * (1 + 0.5f * rnd(i % c, k)), h = (j == 1 ? w * 0.85f : 0) + hop * (0.10f + 0.22f * rnd(i % c, k + 4)) * (j == 1 ? 1 : 0.6f); put(cos(a) * d, G + h, sin(a) * d); }
            skin(m, c + 1, true, 0.025f, 0.025f, WHITE, k + 2); }
        // grains that hop
        if (hop > 0) for (int i = 0, k = m.some(46, 20); i < k; i++) { float a = TAU * rnd(i, 3), d = r * (0.15f + 0.8f * (float) Math.sqrt(rnd(i, 4))), h = hop * (0.35f + 0.9f * rnd(i, 5)), s = 0.035f + 0.04f * rnd(i, 6), c = cos(i + t * 0.4f), q = sin(i + t * 0.4f); block(m, cos(a) * d, G + h, sin(a) * d, c, 0, q, 0, 1, 0, s, s, s, EARTH, EARTH, i % 3 == 0 ? 0xFFFFE8B8 : WHITE); }
        // the two notes run in from the sides and meet
        MAT = 0; for (int s = -1; s <= 1; s += 2) { float q = beat / 9; if (q < 1 && end <= 0) { TEAR = smooth((q - 0.55f) / 0.45f); float x = s * r * (0.92f - 0.85f * q); bell(m, x, 0.95f, 0, -s, 0, 0, 0.30f + 0.5f * q, 0.65f + 1.5f * q, 0.5f, 0.12f, 1.5f, t * 1.5f, 0, 0, s + 4); TEAR = 0; } }
        if (t > 5 && beat > 7 && beat < 15) { TEAR = clamp((beat - 9) / 6); float q = beat - 7; bell(m, 0, 0.5f + 0.24f * q, 0, 0, 1, 0, 0.25f + 0.10f * q, 0.7f + 0.22f * q, 0.45f, 0.12f, 1.5f, t * 1.5f, 0, 0, 7); TEAR = 0; bits(m, 0, 0.8f, 0, 0, 0.5f, 0, q, 7, 12, 0.24f, 0.8f, BLUE, SKY, 5); }
        if (end < 1) { TEAR = end; hoop(m, 0, 0.12f, 0, 0, 1, 0, r * in, 0.10f + 0.12f * (float) Math.exp(-beat * 0.2f), 18, t * 1.7f, 0.05f); TEAR = 0; }
        ringDust(m, 0, 0, r * 0.8f, beat - 0.5f, 10, 9, turn * 5 + 4); ringDust(m, 0, 0, r * 0.7f, t - dur + 9, 9, 12, 60);
    }
    // ------------------------------------------------------------------ Sonic Boom: one hard wall of air, and the turf goes with it
    private static void boom(MagicMesh m, float t, float dur, float r) {
        for (int i = 0; i < 3; i++) { float e = t - 1.7f * i; if (e < 0) continue; float q = 1 - (float) Math.exp(-e * 0.26f), R = r * (1.02f - 0.10f * i) * q; TEAR = clamp((e - 7) / (9 - i)); if (TEAR >= 1) continue; crest(m, 0, 0, 0.6f + R, (1.75f - 0.45f * i) * r / 8 * smooth(e / 2) * (1 - 0.45f * q), 9 + i * 4, 0.20f, t * 1.1f, i + 3); }
        TEAR = clamp((t - 4) / 7); float up = ease(t / 8); bell(m, 0, 3.2f + 1.4f * up, 0, 0, 1, 0, 0.8f + 1.5f * up, 1.5f + 3.0f * up, 1.1f, 0.20f, 2, t * 1.5f, 0, 0, 6); TEAR = 0;
        float run = r * (1 - (float) Math.exp(-t * 0.26f)); for (int k = 1; k <= 3; k++) { float R = r * (0.12f + 0.27f * k), e = t - (float) (-Math.log(Math.max(0.03f, 1 - R / r)) / 0.26f); if (e < 0) continue; int c = m.some(6 + 4 * k, 3 + 2 * k); for (int i = 0; i < c; i++) { float a = TAU * (i + 0.6f * rnd(i, k)) / c, T = 9 + 4 * rnd(i, k + 3), q = Math.min(1, e / T), h = (1.1f + 1.6f * rnd(i, k + 4)) * 4 * q * (1 - q) * r / 8, s = (0.17f + 0.14f * rnd(i, k + 5)) * r / 8 * (1 - smooth((t - dur + 5) / 5)), d = R + 1.6f * q; clod(m, cos(a) * d, G + h + s * 0.7f, sin(a) * d, i + (q < 1 ? e * 0.35f : 0.35f * T), s, i % 3 == 0 ? STONE : EARTH); } }
        for (int i = 0, c = m.some(18, 9); i < c; i++) { float a = TAU * (i + rnd(i, 7)) / c, d = 1.4f + run * (0.55f + 0.4f * rnd(i, 8)), l = 1.1f * (1 - smooth((t - 5) / 7)); if (l > 0.02f) dash(m, cos(a) * d, 0.35f + 1.2f * rnd(i, 9), sin(a) * d, cos(a) * l * 1.6f, 0.1f, sin(a) * l * 1.6f, 0.06f * l, BLUE, PALE); }
        ringDust(m, 0, 0, Math.max(1, run), t, dur * 0.8f, 26, 5); scar(m, 0, 0, r * 0.55f, t, 1 - smooth((t - dur + 7) / 7), 9, 4); flash(m, 0, 0.4f, 0, 1.6f, t - 0.3f, PALE, SKY, 3);
    }
    // ------------------------------------------------------------------ Echo Plate: four fluted plates of held sound walk round him and answer each other
    private static void plate(MagicMesh m, float t, float dur, float r) {
        HAIR = 0; float in = ease(t / 8), end = clamp((t - dur + 9) / 9); for (int i = 0; i < 4; i++) { HAIR = 0; float a = TAU * i / 4 + t * 0.035f + 0.75f * (1 - in), c = cos(a), s = sin(a), d = (own(m, 0, 0) ? 2.3f : 1.55f) * in, y = (own(m, 0, 0) ? 0.62f : 0.86f) + 0.07f * sin(t * 0.11f + i * 1.6f), hit = ((t - i * 15) % 60 + 60) % 60, ring = t > 10 ? (float) Math.exp(-hit * 0.16f) : 0; TEAR = clamp(end * 1.3f - 0.1f * i);
            if (TEAR < 1) { bell(m, c * d, y, s * d, c, 0.10f, s, 0.05f, 0.60f * in, 0.22f, 0.035f + 0.05f * ring, 2.5f, ring > 0.05f ? t * 2.2f : i, 0, 0, i + 2); bell(m, c * (d + 0.10f), y, s * (d + 0.10f), c, 0.10f, s, 0.03f, 0.20f * in, -0.05f, 0, 1, 0, 0, 0, i + 8); }
            HAIR = 0.6f; TEAR = clamp((hit - 3) / 7); if (t > 10 && hit < 10 && end <= 0) { float q = hit / 10; bell(m, c * (d + 0.5f + 1.3f * q), y, s * (d + 0.5f + 1.3f * q), c, 0.05f, s, 0.35f + 0.5f * q, 0.62f + 0.75f * q, 0.35f, 0.07f, 1, t, 0, 0, i + 20); }
            TEAR = 0; if (end > 0) bits(m, c * d, y, s * d, c * 0.6f, 0, s * 0.6f, t - dur + 9 - i * 0.7f, 8, 8, 0.2f, 0.7f, BLUE, SKY, i + 30); }
        TEAR = Math.max(1 - in, end); if (TEAR < 1) hoop(m, 0, 0.10f, 0, 0, 1, 0, (own(m, 0, 0) ? 2.3f : 1.55f) * in, 0.05f, 12, t * 1.2f, 0.030f);
    }
    // ------------------------------------------------------------------ Speaker Stack: the first beat of the two towers
    private static void stack(MagicMesh m, float t, float dur, float r) {
        for (int s = -1; s <= 1; s += 2) { float z = 2.3f * s; for (int i = 0; i < 3; i++) { float e = t - 2 - 2.6f * i; if (e < 0) continue; float q = ease(e / 11); TEAR = clamp((e - 4) / 7); if (TEAR >= 1) continue; bell(m, 1.1f + 3.6f * q, 0.95f, z * (1 - 0.25f * q), 1, 0.03f, -0.10f * s, (0.25f + 0.65f * q), 0.6f + 1.25f * q, 0.45f + 0.3f * q, 0.12f, 2, t * 1.7f, 0, 0, i * 2 + s + 3); }
            TEAR = 0; slabs(m, 0.6f, z, 0.75f, t, dur, 6, 0.34f, s + 5); ringDust(m, 0.6f, z, 1.1f, t, 11, 8, s + 9); bits(m, 1.1f, 1, z, 1.2f, 0, 0, t - 2, 9, 10, 0.3f, 0.8f, BLUE, SKY, s + 12);
            for (int i = 0; i < 5; i++) { float up = clamp((t - 0.6f * i) / 3) * (1 - smooth((t - dur + 6 - i * 0.6f) / 4)), h = (0.45f + 1.5f * Math.abs(sin(t * 0.55f + i * 1.9f + s))) * up; int k = 1 + (int) (h / 0.24f); for (int j = 0; j < k && up > 0.05f; j++) block(m, 0.35f + 0.1f * i, G + 0.12f + 0.24f * j, z + s * (1.05f + 0.27f * i), 1, 0, 0, 0, 1, 0, 0.10f, 0.10f, 0.10f, OWN, OWN, j == k - 1 ? WHITE : 0xFFC0D8F0); } }
    }
    // ------------------------------------------------------------------ Silence: a dumb bell comes down, and every note round it goes flat
    private static void silence(MagicMesh m, float t, float dur, float r) {
        MAT = 2; float down = ease(t / 7), end = clamp((t - dur + 12) / 12), front = r * ease((t - 6) / 11), y = 5.9f + 5 * (1 - down) + 0.05f * sin(t * 0.1f), sway = 0.10f * (float) Math.exp(-Math.max(0, t - 7) * 0.12f) * sin(t * 0.8f);
        PaintFigure.rest(); BELL.bend(0, 0, 0, sway); BELL.bend(1, 0, 0, -sway * 0.4f); int from = m.quads(); BELL.draw(m, 0, y, 0, 0.105f, 0.4f, 0, -99, 1.2f - 6.2f * end, 0.5f, WHITE); PaintFigure.rest(); lit(m, from);
        // the voices round it: they swing until the edge of the silence reaches them, then they are straight, then they fall
        for (int i = 0, k = m.some(16, 8); i < k; i++) { float a = TAU * (i + 0.5f * rnd(i, 3)) / k, d = r * (0.42f + 0.55f * rnd(i, 4)), loud = 1 - smooth((front - d + 0.6f) / 1.4f), h = (1.5f + 1.7f * rnd(i, 5)) * ease(t / 4) * (1 - ease((t - dur + 14 - 6 * rnd(i, 6)) / 7)), c = cos(a), s = sin(a); if (h < 0.05f) continue; MAT = loud > 0.5f ? 0 : 2; string(m, c * d, G, s * d, c * d, G + h, s * d, -s, 0, c, 0.42f * loud, 5, t * 2.3f + i, 0.05f, 14); MAT = 2; block(m, c * d, G + 0.05f, s * d, c, 0, s, 0, 1, 0, 0.12f, 0.06f, 0.12f, STONE, STONE, WHITE); }
        if (t > 6) { TEAR = end; hoop(m, 0, 0.10f, 0, 0, 1, 0, front, 0.45f * (1 - smooth((t - 6) / 10)), 14, t * 2, 0.07f); hoop(m, 0, 0.06f, 0, 0, 1, 0, front * 0.62f, 0, 14, 0, 0.035f); TEAR = clamp((t - 9) / 8); if (TEAR < 1) crest(m, 0, 0, front, 0.65f * (1 - 0.5f * smooth((t - 6) / 11)), 8, 0.1f, 0, 4); TEAR = 0; }
        ringDust(m, 0, 0, Math.max(1, front), t - 6, 18, 16, 5);
    }
    // ------------------------------------------------------------------ Resonant Shatter: the note already in the foe is found, and breaks
    private static void shatter(MagicMesh m, float t, float dur, float r) {
        float e = t - 3, p = r; if (e < 0) { float q = smooth(t / 3); for (int i = 0; i < 4; i++) hoop(m, 0, (0.25f + 0.55f * i) * p, 0, 0, 1, 0, mix(1.5f, 0.62f, q) * p, 0.26f * p, 5 + i, t * 3 + i, 0.055f * p); return; }
        float o = ease(e / 6); TEAR = clamp((e - 3) / (dur - 8)); for (int i = 0; i < 4; i++) { float a = i * PI / 2 + 0.6f, c = cos(a), s = sin(a), u = i % 2 == 0 ? 0.35f : -0.10f; bell(m, c * (0.4f + 1.0f * o) * p, (1.05f + u * o) * p, s * (0.4f + 1.0f * o) * p, c, u, s, (0.12f + 0.35f * o) * p, (0.45f + 0.75f * o) * p, 0.4f * p, 0.10f * p, 1.5f, t * 1.6f, 7, 0.35f, i + 3); }
        TEAR = 0; flash(m, 0, 1.05f * p, 0, 1.3f * p, e, PALE, SKY, 6); shards(m, 0, 1.0f * p, 0, e, dur - 3, 30, 0.22f * p, 0.20f * p, 5); bits(m, 0, 1.0f * p, 0, 0, 0, 0, e, 10, 18, 0.42f * p, 1, BLUE, PALE, 9); scar(m, 0, 0, 1.6f * p, e, 1 - smooth((t - dur + 5) / 5), 7, 3); ringDust(m, 0, 0, 1.2f * p, e, 11, 9, 4);
    }
    // ------------------------------------------------------------------ Mach Step: he is the bullet
    private static void mach(MagicMesh m, float t, float dur, float len) {
        G = -1; float head = 1.6f * t; for (int i = 0; i < 4; i++) { float x = 1.4f + 3.0f * i, e = t - x / 1.6f; if (x > len || e < 0 || e > 9) continue; TEAR = clamp((e - 2) / 6); float q = ease(e / 6); bell(m, x - 0.3f * e, -0.05f, 0, 1, 0, 0, 0.75f + 0.55f * q, 1.05f + 1.15f * q, 1.0f + 0.5f * q, 0.10f, 1.5f, t * 1.5f, 0, 0, i + 2); }
        TEAR = 0; float left = 1 - smooth((t - dur + 5) / 5); if (left > 0) for (int i = 0; i < 9; i++) { float a = TAU * (i + 0.3f) / 9, x1 = Math.min(len, head + 0.6f), x0 = Math.max(0, x1 - 5.5f * left); if (x1 - x0 < 0.6f) continue; n = 0; for (int k = 0; k <= 8; k++) { float f = k / 8f; to(mix(x0, x1, f), -0.05f + sin(a) * (0.95f + 0.1f * sin(f * 9 + t + i)), cos(a) * (0.95f + 0.1f * sin(f * 9 + t + i)), 0.05f * f * left); } rope(m, 1, 0, 0, i, WHITE, false); }
        for (int i = 0; i < 7; i++) { float x = i * len / 6; ringDust(m, x, 0, 0.8f, t - x / 1.6f, 10, 4, i + 5); }
    }
    private static void broke(MagicMesh m, float t, float dur, float r) {
        for (int i = 0; i < 2; i++) { float e = t - 1.5f * i, q = 1 - (float) Math.exp(-Math.max(0, e) * 0.3f); TEAR = clamp((e - 5) / 8); if (e > 0 && TEAR < 1) crest(m, 0, 0, 0.4f + (3.0f - 0.7f * i) * r * q, (0.62f - 0.15f * i) * r, 8, 0.2f, t, i + 3); } float o = ease(t / 7); TEAR = clamp((t - 3) / 8);
        if (TEAR < 1) for (int i = 1; i < 2; i++) bell(m, 0, 2.3f + (0.5f + 0.7f * o) * r, 0, 0, 1, 0, (0.5f + (0.8f - 0.3f * i) * o) * r, (0.8f + (1.4f - 0.5f * i) * o) * r, 0.45f * r, 0.10f, 1.5f, t * 1.5f, 0, 0, i + 6);
        TEAR = 0; slabs(m, 0, 0, 1.0f * r, t, dur, 8, 0.42f, 3); ringDust(m, 0, 0, 1.8f * r, t, 14, 14, 4); rubble(m, 0, 0, t, dur, 10, 2.4f * r, 1.2f, 0.14f, 6); scar(m, 0, 0, 1.7f * r, t, 1 - smooth((t - dur + 6) / 6), 8, 4); flash(m, 0, 0.5f, 0, 1.2f, t, PALE, SKY, 8);
    }
    // ------------------------------------------------------------------ Tuning Fork Strike: struck beside him, and the pure note goes
    private static void fork(MagicMesh m, float t, float dur, float len) {
        float out = 1 - smooth((t - 11) / 4), hit = t - 0.8f, ring = hit < 0 ? 0 : 0.10f * (float) Math.exp(-hit * 0.12f) * sin(hit * 3.1f), in = ease((t + 0.8f) / 1.4f) * out;
        if (in > 0.02f) { TINES.bend(1, 0, 0, ring); TINES.bend(2, 0, 0, -ring); place(m, TINES, 2.1f, -0.75f, 1.15f, 0, 0, 1, 0, 1, 0, 0.046f * in, WHITE); float sw = t < 0.8f ? mix(-0.5f, 0.35f, t / 0.8f) : mix(0.35f, -1.0f, ease(hit / 4)), c = cos(sw), s = sin(sw); place(m, MALLET, 2.0f, -0.42f, 0.18f - 0.25f * (1 - c), 0, -s, c, 0, c, s, 0.040f * in * (1 - smooth((t - 4) / 3)), WHITE); }
        flash(m, 2.0f, 0.10f, 0.72f, 0.5f, hit, PALE, SKY, 4); bits(m, 2.0f, 0.1f, 0.75f, 0.6f, 0.2f, 0, hit, 7, 12, 0.22f, 0.6f, BLUE, PALE, 6); if (hit > 0 && hit < 12) for (int i = 0; i < 2; i++) { TEAR = clamp((hit - 3 - i * 2) / 5); if (TEAR < 1) hoop(m, 2.1f, 0.05f, 1.15f, 1, 0, 0, 0.45f + 0.22f * hit - 0.3f * i, 0.06f, 8, t * 2, 0.03f); } TEAR = 0;
        float head = Math.min(len, 1.4f + 1.6f * t), late = clamp((t - (len - 1.4f) / 1.6f) / 4); TEAR = late; if (TEAR < 1) for (int i = 0; i < 4; i++) { float x = head - 0.85f * i, k = smooth((x - 1.2f) / 3); if (x < 1.5f) continue; hoop(m, x, 0.25f * HY * (1 - x / len), 0.6f * (1 - smooth(x / 6)), 1, 0, 0, (0.62f + 0.25f * Math.abs(sin(t * 0.9f + i * 0.8f)) - 0.10f * i) * k, (0.34f - 0.05f * i) * k, 6, t * 2.2f + i * 0.9f, (0.085f - 0.014f * i) * k); }
        TEAR = 0; if (late <= 0 && head > 4) for (int i = 0; i < 8; i++) { float a = TAU * i / 8 + t * 0.3f, l = 1.6f + rnd(i, 4) * 1.6f; dash(m, head - 2.6f - l, sin(a) * 0.75f, cos(a) * 0.75f, l, 0, 0, 0.03f, BLUE, SKY); }
    }
    private static void note(MagicMesh m, float t, float dur, float p) {
        float loud = (float) Math.exp(-t * 0.10f), end = clamp((t - dur + 9) / 9); TEAR = end; for (int i = 0; i < 3; i++) { float a = i * PI / 3, q = 0.85f + 0.09f * t; hoop(m, 0, 0.1f, 0, cos(a), 0.35f, sin(a), q * p, 0.30f * p * loud, 7, t * 2.4f + i, 0.055f * p); } TEAR = clamp((t - 2) / 7); if (TEAR < 1) crest(m, 0, 0, (0.5f + 1.7f * ease(t / 7)) * p, 0.42f * p, 6, 0.2f, t, 5);
        TEAR = 0; for (int i = 0; i < 10; i++) { float a = TAU * i / 10, l = (0.9f + 0.6f * (i % 2)) * p * loud * smooth(t / 1.5f), d = (0.55f + 0.09f * t) * p; if (l > 0.08f) dash(m, cos(a) * d, 0.1f, sin(a) * d, cos(a) * l, 0.25f * l * (i % 2 * 2 - 1), sin(a) * l, 0.07f * p * loud, BLUE, PALE); } flash(m, 0, 0.1f, 0, 0.9f * p, t, PALE, SKY, 9); ringDust(m, 0, 0, 1.0f * p, t, 11, 8, 7);
    }
    // ------------------------------------------------------------------ Piercing Shriek: torn stars out of the open mouth
    private static void shriek(MagicMesh m, float t, float dur, float len) {
        MAT = 1; float r = Math.min(len, 7); for (int i = 0; i < 4; i++) { float e = t - 1.7f * i; if (e < 0) continue; float x = 0.8f + 1.35f * e, q = clamp(x / r); if (x > r + 1.5f) continue; TEAR = clamp((x - r + 1.0f) / 2.2f); bell(m, x, -0.12f - 0.05f * x, 0, 1, -0.03f, 0, (0.10f + 1.25f * q), (0.22f + 2.0f * q), 0.35f + 0.5f * q, 0.05f + 0.06f * q, 1, t * 2 + i, 13, 0.42f, i + 2); }
        TEAR = 0; for (int i = 0, k = m.some(26, 13); i < k; i++) { float a = TAU * (i + rnd(i, 3)) / k, w = 0.25f + 0.38f * rnd(i, 4), q = frac(t * 0.16f + rnd(i, 5)), x = 0.8f + q * r, l = 0.7f + 0.8f * rnd(i, 6), left = 1 - smooth((t - dur + 4) / 4); if (left <= 0 || x > 1.2f * t + 1) continue; dash(m, x, -0.15f - 0.05f * x + sin(a) * w * x * 0.75f, cos(a) * w * x * 0.75f, l, sin(a) * w * l * 0.75f, cos(a) * w * l * 0.75f, 0.035f * left * (0.4f + q), PLUM, 0xFFFFF2FF); }
        for (int i = 0; i < 5; i++) { float x = 1.8f + i; ringDust(m, x, 0, 0.5f + 0.35f * i, t - x / 1.35f, 9, 5, i + 3); }
    }
    // ------------------------------------------------------------------ Echolocation: out, and back
    private static void echo(MagicMesh m, float t, float dur, float r) {
        for (int i = 0; i < 2; i++) { float e = t - 4 * i, q = clamp(e / 17); if (e < 0) continue; TEAR = clamp((e - 13) / 5); if (TEAR < 1) { crest(m, 0, 0, 0.6f + (r - 0.6f) * q, (0.75f - 0.16f * i) * smooth(e / 2), 0, 0, 0, i + 2); hoop(m, 0, 1.15f, 0, 0, 1, 0, 0.5f + (r - 0.5f) * q, 0.40f, 20, t * 2 + i, 0.05f + 0.03f * q); } }
        // what is out there answers: small rings that come back, and the ground that stirred
        for (int i = 0; i < 6; i++) { float a = TAU * (i + 0.6f * rnd(i, 3)) / 6, d = r * (0.62f + 0.3f * rnd(i, 4)), e = t - 17 * d / r; if (e < 0) continue; float c = cos(a), s = sin(a), back = clamp((e - 1.5f) / 15); TEAR = clamp((back - 0.65f) / 0.35f); if (TEAR < 1) for (int k = 0; k < 1; k++) { float D = mix(d, 1.2f, clamp(back - 0.06f * k)), w = mix(1.2f, 0.35f, back) - 0.2f * k; bell(m, c * D, 1.0f, s * D, -c, 0, -s, w * 0.5f, w, 0.35f, 0.07f, 1, t * 1.6f, 0, 0, i + 5); } TEAR = 0; ringDust(m, c * d, s * d, 0.7f, e, 10, 4, i + 9); bits(m, c * d, 0.6f, s * d, 0, 0.4f, 0, e, 8, 6, 0.2f, 0.9f, BLUE, PALE, i + 12); }
        TEAR = 0; if (t < 4) flash(m, 0, 1.1f, 0, 0.9f, t, PALE, SKY, 3);
    }
    // ------------------------------------------------------------------ Bass Drop: the ground is the drum
    private static void bass(MagicMesh m, float t, float dur, float r) {
        MAT = 1; float left = 1 - smooth((t - dur + 6) / 6); for (int k = 0; k < 4; k++) { float R = r * (0.24f + 0.235f * k); int c = 7 + 5 * k; if (m.detail() < 0.6f) c = 4 + 3 * k; for (int i = 0; i < c; i++) { float a = TAU * (i + 0.5f * (k % 2)) / c, e = t - 1.4f * k - 1.2f * rnd(i, k + 3); if (e < 0) continue; float b = Math.max(0, e - 11), h = (1.35f - 0.18f * k) * (0.7f + 0.6f * rnd(i, k + 7)) * (e < 11 ? sin(clamp(e / 11) * PI) * (1 - 0.3f * e / 11) : b < 6 ? 0.28f * sin(b / 6 * PI) : 0) * r / 5, w = PI * R / c * 0.80f, tilt = 0.10f * (rnd(i, k + 9) - 0.5f) + 0.16f * h, cc = cos(a), ss = sin(a), tall = 0.55f; block(m, cc * R, G + h - tall + 0.10f * left + 0.02f, ss * R, -ss, 0, cc, -cc * tilt, 1, -ss * tilt, w, tall, Math.min(w, r * 0.10f), EARTH, SOD, WHITE); } }
        for (int i = 0; i < 3; i++) { float e = t - 3.4f * i, q = 1 - (float) Math.exp(-Math.max(0, e) * 0.24f); if (e <= 0) continue; TEAR = clamp((e - 7) / 8); if (TEAR < 1) crest(m, 0, 0, 0.5f + (r + 0.6f) * q, (0.95f - 0.2f * i) * r / 5 * smooth(e / 2), 6, 0.12f, t * 0.5f, i + 3); }
        TEAR = 0; scar(m, 0, 0, r * 0.9f, t, left, 10, 4); ringDust(m, 0, 0, r * 0.9f, t, 16, 18, 5); bits(m, 0, 0.3f, 0, 0, 0.6f, 0, t, 13, 18, 0.35f, 1.1f, PLUM, LILAC, 6);
    }
    // ------------------------------------------------------------------ Subsonic Lance: a note too low to hear, beaded along its length
    private static void lance(MagicMesh m, float t, float dur, float len) {
        MAT = 1; float head = Math.min(len + 0.5f, 1.5f + 3.6f * t), end = clamp((t - dur + 6) / 6); int c = m.some(12, 8), rows = m.some(44, 28); TEAR = end;
        for (int j = 0; j < rows; j++) { float f = j / (rows - 1f), x = mix(HX + 0.2f, head, f), rest = head - x, k = clamp(rest / 1.8f), bead = 0.30f + 0.70f * Math.abs(sin(rest * 1.15f - 0.4f)), w = (0.05f + 0.36f * smooth(x / 5) * bead) * (k < 1 ? (float) Math.sqrt(k) : 1) * (1 + 0.12f * sin(t * 1.4f + x)), s = 1 - smooth(x / 7), y = HY * s, z = HZ * s + 0.06f * sin(x * 0.9f - t); for (int i = 0; i <= c; i++) { float a = TAU * (i % c) / c; put(x, y + sin(a) * w, z + cos(a) * w); } } skin(m, c + 1, true, 0, 0, WHITE, 3);
        for (int i = 0; i < 5; i++) { float x = len * (0.16f + 0.19f * i), e = t - (x - 1.5f) / 3.6f; if (e < 0) continue; TEAR = clamp((e - 3) / 8); if (TEAR < 1) { float q = ease(e / 8); bell(m, x + 0.4f * q, 0, 0, 1, 0, 0, 0.55f + 0.55f * q, 0.85f + 1.1f * q, 0.35f, 0.10f, 1.5f, t, 0, 0, i + 5); } TEAR = 0; ringDust(m, x, 0, 0.9f, e, 12, 5, i + 4); scar(m, x, 0, 0.9f, e, 1 - smooth((t - dur + 5) / 5), 5, i + 6); rubble(m, x, 0, e, dur, 4, 1.1f, 0.6f, 0.11f, i + 11); }
        TEAR = 0; float e = t - (len - 1.5f) / 3.6f; flash(m, len + 0.4f, 0, 0, 1.1f, e, 0xFFFFF2FF, LILAC, 4); bits(m, len, 0, 0, 0.6f, 0.2f, 0, e, 12, 18, 0.36f, 1, PLUM, LILAC, 5);
    }
    // ------------------------------------------------------------------ Sound Barrier: a harp stood in a ring, every string of it humming
    private static void barrier(MagicMesh m, float t, float dur, float r) {
        float end = clamp((t - dur + 9) / 9), beat = t % 20, loud = 0.35f + 0.9f * (float) Math.exp(-beat * 0.14f); int k = m.some(22, 12); for (int i = 0; i < k; i++) { float a = TAU * i / k, up = ease((t - 3 * rnd(i, 3)) / 6) * (1 - ease((t - dur + 9 - 4 * rnd(i, 4)) / 5)), h = (1.9f + 0.95f * Math.abs(cos(a * 2.5f))) * up, c = cos(a), s = sin(a); if (h < 0.05f) continue; for (int j = -1; j <= 1; j += 2) string(m, c * r, G, s * r, c * r * 0.97f, G + h, s * r * 0.97f, -s, 0, c, j * 0.24f * loud, 3 + i % 2, t * 2.1f + i * 0.7f, 0.040f, 9); }
        TEAR = Math.max(1 - ease(t / 6), end); if (TEAR < 1) { hoop(m, 0, 0.10f, 0, 0, 1, 0, r, 0.05f, 11, t * 1.5f, 0.085f); n = 0; int c = m.some(60, 36); float up = ease(t / 7); for (int i = 0; i <= c; i++) { float a = TAU * (i % c) / c; to(cos(a) * r * 0.97f, G + (1.9f + 0.95f * Math.abs(cos(a * 2.5f))) * up * (1 - 0.6f * end), sin(a) * r * 0.97f, 0.075f * (rnd(i % c, 5) < TEAR ? 0 : 1)); } rope(m, 2, 0, 0, 2, WHITE, true); }
        TEAR = clamp((beat - 4) / 7); if (TEAR < 1 && end <= 0) { crest(m, 0, 0, r + 0.2f + 1.5f * ease(beat / 9), 0.75f * smooth(beat / 2), 11, 0.2f, t, 4); } TEAR = 0; ringDust(m, 0, 0, r, beat, 10, 14, 6); if (end > 0) bits(m, 0, 1.2f, 0, 0, 0, 0, t - dur + 8, 8, 24, 0.9f, 1, BLUE, SKY, 8);
    }
    // ------------------------------------------------------------------ Resonance Collapse: seven great forks stand up round the field and ring it to pieces
    private static void collapse(MagicMesh m, float t, float dur, float r) {
        float hit = dur > 140 ? 110 : dur * 0.55f, k = r / 21, e = t - hit, hum = smooth((t - hit * 0.40f) / (hit * 0.42f)) * (1 - smooth((t - hit + 10) / 3)), lift = smooth((t - hit * 0.40f) / (hit * 0.45f));
        for (int j = 0; j < 7; j++) {
            float a = TAU * j / 7 + 0.3f, c = cos(a), s = sin(a), T = hit * (0.03f + 0.045f * ((j * 3) % 7)), b = t - T; if (b < 0) continue; float up = ease(b / 20), fall = e < 0 ? 0 : clamp((e - 38 - 2.5f * j) / 13), sink = smooth((t - dur + 16) / 16), R = r * 0.86f, size = 0.265f * k, y = (mix(-7.5f, 5.0f, up) - 11 * sink * sink) * k, tilt = 0.10f * up - 1.25f * fall * fall, ct = cos(tilt), st = sin(tilt);
            float shake = e < 0 ? 0.045f * hum * sin(t * 2.7f + j) : 0.15f * (float) Math.exp(-e * 0.05f) * sin(e * 2.3f + j); TINES.bend(1, 0, 0, shake); TINES.bend(2, 0, 0, -shake); if (up > 0 && sink < 1) place(m, TINES, c * (R + 5.0f * k * (fall > 0 ? (1 - ct) * 0.6f : 0)), Math.max(G + 0.5f * k * fall - 11 * sink * sink * k, y - 4.2f * k * fall * fall), s * (R + 5.0f * k * (fall > 0 ? (1 - ct) * 0.6f : 0)), -s, 0, c, -c * st, ct, -s * st, size, WHITE);
            slabs(m, c * R, s * R, 1.35f * k, b, dur - T - 6, 6, 0.95f * k, j * 3 + 2); ringDust(m, c * R, s * R, 2.4f * k, b, 16, 5, j); if (fall > 0) ringDust(m, c * (R + 6 * k), s * (R + 6 * k), 2.6f * k, e - 50 - 2.5f * j, 13, 5, j + 30);
            // the note that stands between its tines, and the one that goes to the next fork
            if (hum > 0.02f && e < 0) { float q = frac(t * 0.03f + j * 0.31f), Y = (5.4f + 6.0f * q) * k, w = 0.75f * k, lean = R - 0.10f * (Y - 5 * k); string(m, c * lean + s * w, Y, s * lean - c * w, c * lean - s * w, Y, s * lean + c * w, 0, 1, 0, 0.75f * k * hum, 3, t * 2.4f + j, 0.10f * k, 10);
                float n1 = TAU * (j + 1) / 7 + 0.3f, H = 11.0f * k, D = R - 0.6f * k; if (b > 24) string(m, c * D, H, s * D, cos(n1) * D, H, sin(n1) * D, 0, 1, 0, 0.95f * k * hum, 4, t * 2.1f + j, 0.11f * k, 16); }
        }
        scar(m, 0, 0, r * 0.8f, t / hit * 2.5f, 1 - smooth((t - dur + 12) / 12), 12, 5);
        // the ground in the middle comes loose, hangs dead still for half a breath, and is thrown
        if (lift > 0 && e < 30) for (int i = 0, c = m.some(26, 13); i < c; i++) { float a = TAU * (i + rnd(i, 3)) / c, d = r * (0.14f + 0.55f * rnd(i, 4)), h = (0.8f + 3.6f * rnd(i, 5)) * k * lift, tr = 0.12f * k * hum * sin(t * 2.9f + i), f = e > 0 ? (1 - (float) Math.exp(-0.12f * e)) / 0.12f : 0, D = d + f * 1.0f * k, H = h + tr + (e > 0 ? f * 0.45f * k - 0.03f * e * e * k : 0), s = (0.28f + 0.36f * rnd(i, 6)) * k * lift * (1 - smooth((e - 23) / 7)); clod(m, cos(a) * D, Math.max(G + s * 0.6f, H), sin(a) * D, i + (e > 0 ? e * 0.3f : 0.012f * Math.min(t, hit - 9)), s, i % 3 == 0 ? EARTH : STONE); }
        // rings run in from the forks to the middle
        for (int i = 0; i < 3; i++) { float q = frac((t - hit * 0.40f) / 22 + i / 3f); if (e < -9 && hum > 0.1f) { TEAR = clamp((q - 0.8f) / 0.2f); if (TEAR < 1) hoop(m, 0, (0.4f + 0.5f * q) * k, 0, 0, 1, 0, r * (0.84f - 0.70f * q), 0.60f * k * hum, 14, t * 2.1f + i, 0.13f * k); TEAR = 0; } }
        if (e > -10 && e < 0) { hoop(m, 0, 0.12f, 0, 0, 1, 0, r * 0.84f, 0, 6, 0, 0.10f * k); hoop(m, 0, 0.12f, 0, 0, 1, 0, r * 0.42f, 0, 6, 0, 0.08f * k); }
        if (e < 0) return;
        for (int i = 0; i < 3; i++) { float b = e - 11 * i, q = 1 - (float) Math.exp(-Math.max(0, b) * 0.17f); if (b <= 0) continue; TEAR = clamp((b - 11) / 11); if (TEAR < 1) { MAT = i == 1 ? 1 : 0; crest(m, 0, 0, 2 * k + r * 1.02f * q, (4.4f - 1.1f * i) * k * smooth(b / 2.5f) * (1 - 0.4f * q), 7 + 2 * i, 0.22f, t * 0.8f, i + 3); } TEAR = clamp((b - 5) / 10); if (TEAR < 1) { float o = ease(b / 11); bell(m, 0, (5.5f + 9 * o) * k, 0, 0, 1, 0, (1.5f + 4 * o) * k, (3.0f + 7.5f * o) * k, 2.6f * k, 0.5f * k, 2, t, 0, 0, i + 7); } MAT = 0; ringDust(m, 0, 0, Math.max(3, r * q), b, 18, 16, i + 20); }
        TEAR = 0; flash(m, 0, 7 * k, 0, 6 * k, e, PALE, SKY, 5); bits(m, 0, 6 * k, 0, 0, 0.2f, 0, e, 20, 30, 1.1f * k, 3, BLUE, PALE, 6);
    }
}
