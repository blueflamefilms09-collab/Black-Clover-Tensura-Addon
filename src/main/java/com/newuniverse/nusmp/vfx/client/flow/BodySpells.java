package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Body Magic: flesh reshaped and enlarged. Huge fists, legs and arms of the body itself, bound in cloth, with its force running in orange lines; muscle strands, pushed air, broken ground. */
final class BodySpells extends MagicArt {
    private static final String[] PAGES = {"body_strike", "bullet_fist", "rapid_barrage", "body_compression", "tendon_sever", "hardened_frame", "tissue_mend", "leg_spring", "quake_stomp", "titan_form", "flesh_regrowth", "shoulder_tackle", "pressure_point_jab", "adrenaline_surge", "second_wind", "titan_shockwave", "ultimate_body"};
    private static final int STRIKE = 0, BULLET = 1, BARRAGE = 2, COMPRESS = 3, TENDON = 4, FRAME = 5, MEND = 6, LEAP = 7, STOMP = 8, TITAN = 9, REGROW = 10, TACKLE = 11, JAB = 12, SURGE = 13, WIND = 14, SHOCK = 15, ULTIMATE = 16;
    @Override String[] pages() { return PAGES; }
    private static final float HX = 0.70f, HY = -0.34f, HZ = 0.36f;
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        clear(); G = -1.55f; switch (spell) { case STRIKE -> strike(m, t, dur, len); case BULLET -> bullet(m, t, dur, len); case BARRAGE -> barrage(m, t, dur, len); case COMPRESS -> compress(m, t, dur, len, p); case TENDON -> tendon(m, t, dur, len); case TACKLE -> tackle(m, t, dur, len); case JAB -> jab(m, t, dur, len); default -> { return false; } } return true;
    }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        clear(); G = 0.03f; switch (spell) { case FRAME -> frame(m, t, dur); case MEND -> mend(m, t, dur, r); case LEAP -> landing(m, t, dur, r); case STOMP -> stomp(m, t, dur, r); case TITAN -> titan(m, t, dur); case REGROW -> regrow(m, t, dur, r); case SURGE -> surge(m, t, dur); case WIND -> wind(m, t, dur, r); case SHOCK -> slam(m, t, dur, r); case ULTIMATE -> overdrive(m, t, dur, r); default -> { return false; } } return true;
    }
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        clear(); G = -0.95f; switch (spell) { case STRIKE -> smash(m, t, dur, p, 1.2f); case BULLET -> smash(m, t, dur, p * 0.5f, 1.4f); case BARRAGE -> smash(m, t, dur, p * 0.4f, 0.9f); case COMPRESS -> round(m, t, dur, p); case TENDON -> snapped(m, t, dur); case JAB -> pressed(m, t, dur); case MEND -> healed(m, t, dur); case REGROW -> healed(m, t, dur); case LEAP -> sprung(m, t, dur); case STOMP -> tossed(m, t, dur); default -> { return false; } } return true;
    }
    @Override float blow(int spell, float dur) { return spell == ULTIMATE && dur > 180 ? 130 : -1; }

    // ------------------------------------------------------------------ the kit of this magic
    static final int WHITE = 0xFFFFFFFF, INK = 0xFF0B0A10, DUST = 0xFF8E7F70, MUD = 0xFF5A4238;
    static final float TAU = 6.2832f, PI = 3.1416f;
    static final int KIT = picture("magic_kit_body");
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
    private static final PaintFigure FIST = figure("body_fist"), ARMS = figure("body_arms"), POINT = figure("body_point"), LEG = figure("body_leg"), RUBBLE = figure("body_rubble"), HEART = figure("body_heart"), BARREL = figure("body_barrel"), PLATE = figure("body_plate"), RAM = figure("body_ram");
    private static PaintFigure figure(String name) { return new PaintFigure(name, KIT); }
    private static void clear() { n = 0; g = 0; TEAR = 0; HAIR = 0.72f; MAT = 0; PaintFigure.rest(); }
    private static final int BLAZE = 0xFFFFA838, PALE = 0xFFFFF4C8, CLOTH = 0xFFF2E8CC, GREEN = 0xFFA8F090;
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
    private static final int W0 = 0xFFFFFFFF;
    /** Pushed air: a ring of force facing along (dx, dy, dz) that opens and thins. */
    private static void air(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float e, float life, float R, int mat, int salt) { if (e < 0 || e >= life) return; float q = e / life; MAT = mat; hoop(m, x, y, z, dx, dy, dz, R * (0.2f + 0.8f * ease(q)), 0.05f, 6, e * 0.3f + salt, (own(m, x, z) ? 0.045f : 0.12f) * (1 - q) * R); MAT = 0; }
    /** A strand of muscle from one point to another, bowed by (bx, by, bz). */
    private static void sinew(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float bx, float by, float bz, float upto, float w, int mat, float t, int salt) { if (upto < 0.04f || w < 0.006f) return; n = 0; int c = m.some(14, 9); for (int i = 0; i <= c; i++) { float q = upto * i / c, b = sin(PI * q); to(mix(x0, x1, q) + bx * b, mix(y0, y1, q) + by * b, mix(z0, z1, q) + bz * b, w * (0.35f + 0.65f * sin(PI * (0.1f + 0.8f * i / c)))); } MAT = mat; rope(m, 3, t, 0.12f, salt, W0, true); MAT = 0; }
    private static void coil(MagicMesh m, float x, float z, float y0, float y1, float R0, float R1, float a0, float turns, float w, float upto, int mat, float t) { if (upto < 0.05f || w < 0.006f) return; n = 0; int c = m.some(20, 12); for (int i = 0; i <= c; i++) { float q = upto * i / c, a = a0 + q * turns, R = mix(R0, R1, q); to(x + cos(a) * R, mix(y0, y1, q), z + sin(a) * R, w * sin(PI * (0.06f + 0.88f * i / c))); } MAT = mat; rope(m, 3, t, 0.2f, (int) (a0 * 5), W0, true); MAT = 0; }
    /** A fist flying along (dx, dy, dz). */
    private static void fist(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float roll, float size, float a) { if (size < 0.003f || a < 0.03f) return; aim(m, FIST, x, y, z, dx, dy, dz, roll, size, alpha(W0, a)); }
    private static void chunk(MagicMesh m, int joint, float x, float y, float z, float a, float roll, float size) { if (size < 0.003f || far(x - m.eye(0), y - m.eye(1), z - m.eye(2)) < 2.6f) return; for (int j = 1; j <= 3; j++) if (j != joint) RUBBLE.bend(j, 0, 0, 0); float c = cos(a), s = sin(a), cr = cos(roll), sr = sin(roll); block(m, x, y, z, c * cr, sr, s * cr, -c * sr, cr, -s * sr, size, size * 0.8f, size, joint == 1 ? SOD : STONE, joint == 1 ? SOD : STONE, W0); }
    private static void thrown(MagicMesh m, float x, float z, float e, float life, int many, float out, float up, float size, int salt) { if (e < 0 || e >= life) return; for (int i = 0, k = m.some(many, many / 2); i < k; i++) { float a = TAU * (i + rnd(i, salt)) / k, v = out * (0.5f + 0.7f * rnd(i, salt + 1)) * e, y = G + up * (0.6f + rnd(i, salt + 2)) * e - 0.012f * e * e; if (y < G - 0.05f) y = G + 0.03f; chunk(m, i % 3 == 0 ? 1 : 2, x + cos(a) * v, y + size * 0.4f, z + sin(a) * v, a, e * 0.2f * (y > G + 0.1f ? 1 : 0) + i, size * (0.5f + rnd(i, salt + 3)) * (1 - clamp((e - life + 8) / 8))); } }
    private static void shock(MagicMesh m, float x, float z, float R, float h, float tear, float ph, int mat, int salt) { if (tear >= 1 || h <= 0.02f) return; TEAR = tear; MAT = mat; h *= own(m, x, z) ? 0.45f : 1; crest(m, x, z, R, h, 9, 0.22f, ph, salt); TEAR = 0; MAT = 0; }
    private static void gather(MagicMesh m, float x, float y, float z, float e, float life, int many, float R, int mat, int salt) { if (e < 0 || e >= life) return; for (int i = 0, k = m.some(many, many / 2); i < k; i++) { float q = clamp(e / life * 1.5f - rnd(i, salt) * 0.5f); if (q <= 0 || q >= 1) continue; float a = TAU * rnd(i, salt + 1), up = rnd(i, salt + 2) * 2 - 1, fl = (float) Math.sqrt(1 - up * up), d0 = R * (1 - q * q), d1 = d0 * 0.55f; dash(m, x + cos(a) * fl * d0, y + up * d0, z + sin(a) * fl * d0, -cos(a) * fl, -up, -sin(a) * fl, 0.045f, mat == 2 ? BLAZE : PALE, W0); } }

    // ------------------------------------------------------------------ the pages
    /** Titan Strike: the arm throws a great fist of its own shape that runs down the line, pushing rings of air. */
    private static void strike(MagicMesh m, float t, float dur, float len) {
        float out = clamp((t - dur + 4) / 4), L = Math.max(5, len), f = ease(clamp((t - 2) / Math.max(5, dur * 0.65f))), x = mix(2.0f, L, f), grow = clamp(f * 2.2f); if (out >= 1) return;
        float y = mix(-0.55f, -0.15f, grow), z = mix(0.55f, 0, grow); fist(m, x, y, z, 1, 0, 0, sin(t * 0.3f) * 0.1f, (0.022f + 0.085f * grow) * ease(clamp(t / 3)) * (1 - out), 1);
        air(m, 1.6f, -0.45f, 0.45f, 1, 0, 0, t - 1, 9, 0.45f, 3, 1); for (int i = 1; i <= 3; i++) air(m, mix(2.0f, L, i / 3.6f), -0.15f, 0, 1, 0, 0, t - 2 - dur * 0.65f * i / 5, 11, 0.6f + 0.35f * i, i % 2 * 3, i);
        for (int k = 0; k < 3; k++) { float a = TAU * k / 3 + 0.5f; sinew(m, HX, HY, HZ, x - 0.6f * grow - 0.4f, y + sin(a) * 0.3f * grow, z + cos(a) * 0.3f * grow, 0, sin(a) * 0.45f, cos(a) * 0.45f, 1, 0.07f * (1 - clamp((t - dur * 0.5f) / 6)), k % 2 == 0 ? 0 : 2, t, k); }
    }
    private static void smash(MagicMesh m, float t, float dur, float p, float big) {
        float k = big * Math.min(1.3f, Math.max(0.8f, p)), out = clamp((t - dur + 7) / 7), ex = m.eye(0), ez = m.eye(2), l = 1 / Math.max(1e-4f, far(ex, 0, ez)); ex *= l; ez *= l; flash(m, 0, 0.1f, 0, 0.9f * k, t, PALE, BLAZE, 3);
        for (int i = 0; i < 3; i++) air(m, 0, 0.1f, 0, -ex, 0, -ez, t - i * 2, 11, (1.6f - 0.3f * i) * k, i % 2 == 0 ? 3 : 2, i);
        for (int i = 0; i < 7; i++) { float a = TAU * i / 7 + 0.3f, e = ease(clamp(t / 5)), d0 = 0.35f + 1.0f * e * k, d1 = 0.2f + 1.7f * e * k; if (out < 1 && t < 11) sinew(m, -ez * cos(a) * d0, 0.1f + sin(a) * d0, ex * cos(a) * d0, -ez * cos(a) * d1, 0.1f + sin(a) * d1, ex * cos(a) * d1, 0, 0, 0, 1, 0.13f * k * (1 - clamp((t - 4) / 7)), i % 2 == 0 ? 2 : 0, t, i); }
        sparks(m, 0, 0.1f, 0, ex, 0.4f, ez, t, 12, 14, 0.2f * k, 0.05f, 5); for (int i = 0; i < 6; i++) { float a = TAU * i / 6, e = t - 1; if (e > 0 && e < 14) chunk(m, 2, cos(a) * 0.14f * e, Math.max(G + 0.05f, 0.1f + 0.08f * e * sin(a * 2) - 0.012f * e * e), sin(a) * 0.14f * e, a, e * 0.3f, 0.13f * k * (1 - e / 14)); }
    }
    /** Bullet Fist: the whole body is the bullet: a fist leads, a cone of pushed air and muscle strands stream back past him. */
    private static void bullet(MagicMesh m, float t, float dur, float len) {
        float out = clamp((t - dur + 5) / 5), L = Math.max(5, len), f = ease(clamp(t / Math.max(6, dur * 0.8f))), x = mix(1.9f, L, f), z = own(m, 0, 0) ? 0.6f * (1 - f) : 0; if (out >= 1) return;
        fist(m, x, -0.35f, z, 1, 0, 0, 0, (0.022f + 0.055f * clamp(f * 2)) * (1 - out), 1);
        for (int i = 0; i < 3; i++) { float q = 0.45f * i + 0.35f; air(m, x - q, -0.35f, z, 1, 0, 0, (t + i * 2) % 8, 8, 0.5f + 0.35f * i, i == 1 ? 2 : 3, i); }
        for (int k = 0; k < 4; k++) { float a = PI / 4 + PI / 2 * k; sinew(m, x - 0.2f, -0.35f + sin(a) * 0.3f, z + cos(a) * 0.3f, Math.max(1.0f, x - 3.5f), -0.35f + sin(a) * 0.9f, z + cos(a) * 0.9f, 0, sin(a) * 0.2f, cos(a) * 0.2f, clamp(f * 2), 0.09f * (1 - out), k % 2 * 2, t, k); }
        for (int i = 1; i <= 5; i++) { float at = i / 6f, e = t - dur * 0.8f * at; if (f > at) thrown(m, mix(1.9f, L, at), z, e, 14, 5, 0.09f, 0.1f, 0.16f, i); }
    }
    /** Rapid Barrage: five fists, one after another, into the same place. */
    private static void barrage(MagicMesh m, float t, float dur, float len) {
        float L = Math.max(3, Math.min(len, 6));
        for (int i = 0; i < 5; i++) { float e = t - i * 1.5f; if (e < 0 || e > 5) continue; float q = ease(clamp(e / 3)), side = (i % 2 == 0 ? 1 : -1) * (0.55f - 0.06f * i), y = -0.45f + 0.18f * (i % 3), x = mix(1.8f, L - 0.2f, q), z = mix(side * 1.2f + 0.2f, side * 0.25f, q), size = (i == 4 ? 0.085f : 0.045f) * (1 - clamp((e - 3) / 2)); fist(m, x, y, z, 1, -y * 0.1f, -side * 0.15f, i % 2 == 0 ? -0.5f : 0.5f, size * clamp(0.5f + q), 1); sinew(m, HX, HY, HZ, x - 0.4f, y, z, 0, 0.15f, side * 0.4f, 1, 0.05f * (1 - clamp(e / 5)), i % 2 * 2, t, i); if (e > 2) { air(m, L, y * 0.5f, side * 0.25f, 1, 0, 0, e - 2, 5, i == 4 ? 1.3f : 0.6f, 3, i); flash(m, L - 0.1f, y * 0.5f, side * 0.25f, i == 4 ? 0.8f : 0.35f, e - 2, PALE, BLAZE, i); } }
    }
    /** Body Compression: the forearm becomes a barrel; power under 1 is the forming, else a round leaves it. */
    private static void compress(MagicMesh m, float t, float dur, float len, float p) {
        float out = clamp((t - dur + 4) / 4), L = Math.max(6, len), in = ease(clamp(t / 5)), kick = t > 2 ? 0.12f * (1 - clamp((t - 2) / 4)) : 0; if (out >= 1) return;
        aim(m, BARREL, 1.05f - kick, -0.6f, 0.55f, 1, 0.05f, -0.06f, 0, 0.019f * (0.6f + 0.4f * in) * (1 - out), W0);
        gather(m, 1.7f, -0.55f, 0.5f, t, 6, 14, 0.7f, 2, 3); float f = clamp((t - 2) / 4);
        if (f > 0) { float x = mix(1.8f, L, f), z = mix(0.5f, 0, clamp(f * 2)), y = mix(-0.55f, -0.15f, clamp(f * 2)); if (f < 1) chunk(m, 2, x, y, z, t, t * 0.7f, 0.12f * (1 + clamp(p - 1))); sinew(m, mix(1.8f, L, Math.max(0, f - 0.6f)), mix(-0.55f, -0.15f, clamp(f * 2 - 1.2f)), mix(0.5f, 0, clamp(f * 2 - 1.2f)), x, y, z, 0, 0, 0, 1, 0.08f * (1 - clamp((t - 7) / 6)), 2, t, 1); air(m, 1.8f, -0.55f, 0.5f, 1, 0, 0, t - 2, 7, 0.35f, 3, 1); for (int i = 1; i <= 3; i++) air(m, mix(1.8f, L, i / 3.3f), -0.15f, 0, 1, 0, 0, t - 3 - i, 9, 0.45f, 3, i); }
    }
    private static void round(MagicMesh m, float t, float dur, float p) { float k = Math.min(1.5f, Math.max(0.7f, p)), ex = m.eye(0), ez = m.eye(2), l = 1 / Math.max(1e-4f, far(ex, 0, ez)); ex *= l; ez *= l; flash(m, 0, 0.1f, 0, 0.8f * k, t, PALE, BLAZE, 6); air(m, 0, 0.1f, 0, -ex, 0, -ez, t, 9, 1.0f * k, 3, 1); air(m, 0, 0.1f, 0, -ex, 0, -ez, t - 3, 9, 1.4f * k, 2, 2); sparks(m, 0, 0.1f, 0, -ex, 0.2f, -ez, t, 12, 16, 0.24f * k, 0.045f, 7); thrown(m, 0, 0, t - 1, 14, 6, 0.08f, 0.09f, 0.13f * k, 3); }
    /** Tendon Sever: a pointing hand, a thin hard cut that runs low to the foe. */
    private static void tendon(MagicMesh m, float t, float dur, float len) {
        float out = clamp((t - dur + 4) / 4), L = Math.max(4, len), f = ease(clamp((t - 2) / Math.max(4, dur * 0.45f))); if (out >= 1) return;
        aim(m, POINT, 1.3f, -0.65f, 0.55f, 1, -0.05f, -0.1f, 0, 0.022f * ease(clamp(t / 3)) * (1 - clamp((t - dur * 0.6f) / 5)), W0);
        float x = mix(1.8f, L, f); for (int k = -1; k <= 1; k += 2) sinew(m, Math.max(1.8f, x - 3), -0.8f + k * 0.1f, 0.3f * (1 - f) + k * 0.25f, x, -0.75f, 0, 0, k * 0.12f, k * 0.1f, f > 0 ? 1 : 0, 0.05f * (1 - out), k < 0 ? 2 : 0, t, k + 2);
        n = 0; for (int i = 0; i <= 12; i++) { float a = -1.3f + 2.6f * i / 12; to(x - (1 - cos(a)) * 0.7f, -0.75f + sin(a) * 0.12f, sin(a) * 0.8f, 0.1f * sin(PI * (i + 0.3f) / 12.6f) * (1 - out)); } MAT = 3; if (f > 0.05f) rope(m, 2, t, 0, 1, W0, true); MAT = 0;
    }
    private static void snapped(MagicMesh m, float t, float dur) { float out = clamp((t - dur + 8) / 8), e = ease(clamp(t / 5)); flash(m, 0, -0.45f, 0, 0.7f, t, PALE, BLAZE, 2); for (int i = 0; i < 6; i++) { float a = TAU * i / 6 + 0.4f, d = 0.25f + 0.75f * e; sinew(m, cos(a) * 0.15f, -0.45f, sin(a) * 0.15f, cos(a) * d, -0.45f + (i % 2 == 0 ? 0.55f : -0.4f) * e, sin(a) * d, cos(a) * 0.1f, 0.25f, sin(a) * 0.1f, 1, 0.09f * (1 - out), i % 2 * 1, t, i); } air(m, 0, -0.45f, 0, 0, 1, 0, t, 12, 1.2f, 0, 1); coil(m, 0, 0, -0.9f, 0.6f, 0.65f, 0.45f, t * 0.25f, 7, 0.06f * (1 - out), clamp((t - 3) / 8), 0, t); }
    /** Shoulder Tackle: a ram of the shoulder's shape drives forward, ground breaking under it. */
    private static void tackle(MagicMesh m, float t, float dur, float len) {
        float out = clamp((t - dur + 5) / 5), L = Math.max(4, len), f = ease(clamp(t / Math.max(5, dur * 0.7f))), x = mix(2.0f, L, f), z = own(m, 0, 0) ? 0.9f * (1 - f) : 0; if (out >= 1) return;
        aim(m, RAM, x, -0.6f, z, 1, 0, 0, 0, (0.02f + 0.025f * clamp(f * 2)) * (1 - out), W0); for (int i = 0; i < 3; i++) air(m, x + 0.25f - 0.6f * i, -0.6f, z, 1, 0, 0, (t + i * 3) % 9, 9, 0.7f + 0.3f * i, i == 1 ? 2 : 3, i);
        for (int k = -1; k <= 1; k += 2) sinew(m, 1.5f, -0.9f, 0.6f * k, x, -0.55f, z + 0.55f * k, 0, 0.35f, 0.25f * k, clamp(f * 1.5f), 0.1f * (1 - out), k < 0 ? 0 : 2, t, k + 2);
        for (int i = 1; i <= 6; i++) { float at = i / 7f; if (f > at) thrown(m, mix(2.0f, L, at), z, t - dur * 0.7f * at, 14, 4, 0.07f, 0.12f, 0.18f, i); }
    }
    /** Pressure Point Jab: one finger, long and exact, and rings closing on the spot it touches. */
    private static void jab(MagicMesh m, float t, float dur, float len) {
        float out = clamp((t - dur + 4) / 4), L = Math.max(2.5f, Math.min(len, 5)), f = ease(clamp((t - 2) / 5)), x = mix(1.5f, L - 0.5f, f); if (out >= 1) return;
        aim(m, POINT, x, mix(-0.65f, -0.2f, f), mix(0.55f, 0.08f, f), 1, 0.04f, -0.08f, t * 0.05f, 0.032f * ease(clamp(t / 3)) * (1 - out), W0); sinew(m, HX, HY, HZ, x - 0.3f, mix(-0.65f, -0.2f, f), mix(0.55f, 0.08f, f), 0, -0.2f, 0.2f, 1, 0.07f * (1 - out), 0, t, 1);
        for (int i = 0; i < 3; i++) { float e = t - 3 - i * 2; if (e > 0 && e < 8) { MAT = 2; hoop(m, L, -0.15f, 0, 1, 0, 0, 0.9f * (1 - e / 8) + 0.06f, 0, 6, i, 0.06f); MAT = 0; } } flash(m, L, -0.15f, 0, 0.6f, t - 8, PALE, BLAZE, 3);
    }
    private static void pressed(MagicMesh m, float t, float dur) { float out = clamp((t - dur + 8) / 8), ex = m.eye(0), ez = m.eye(2), l = 1 / Math.max(1e-4f, far(ex, 0, ez)); ex *= l; ez *= l; flash(m, 0, 0.3f, 0, 0.8f, t, PALE, BLAZE, 4);
        for (int i = 0; i < 6; i++) { n = 0; float a = TAU * i / 6 + 0.5f, u = 0, v = 0; to(0, 0.3f, 0, 0.07f); for (int j = 1; j <= 5; j++) { float d = 0.17f * j, b = a + (rnd(i * 7 + j, 3) - 0.5f) * 1.3f; u = cos(b) * d; v = sin(b) * d; to(-ez * u + ex * 0.3f, 0.3f + v, ex * u + ez * 0.3f, 0.07f * (1 - j / 6f)); } MAT = i % 2 == 0 ? 2 : 0; if (t > 1 && out < 1) rope(m, 2, t, 0, i, alpha(W0, 1 - out), true); MAT = 0; } air(m, 0, 0.3f, 0, ex, 0, ez, t, 10, 0.9f, 2, 1); air(m, 0, 0.3f, 0, ex, 0, ez, t - 5, 10, 1.2f, 0, 2); }
    /** Hardened Frame: plates of packed bone rise from the ground and lock round him. */
    private static void frame(MagicMesh m, float t, float dur) {
        float out = clamp((t - dur + 7) / 7); boolean own = own(m, 0, 0); float R = own ? 2.2f : 0.95f;
        for (int i = 0; i < 6; i++) { float a = TAU * i / 6 + 0.35f, c = cos(a), s = sin(a); if (own && c > 0.8f) continue; float e = ease(clamp((t - i) / 8)), d = R * (1.7f - 0.7f * ease(clamp((t - 8) / 8))); place(m, PLATE, c * d, G + (own ? 1.05f : 1.1f) * e, s * d, -s, 0, c, 0, 1, 0, (own ? 0.055f : 0.075f) * e * (1 - out), W0); }
        for (int k = 0; k < 2; k++) air(m, 0, G + 0.08f, 0, 0, 1, 0, t - 10 - k * 6, 12, own ? 3.4f : 2.2f, 3, k); for (int i = 0; i < 3; i++) coil(m, 0, 0, G + 0.1f, G + (own ? 0.8f : 2.2f), R * 1.15f, R * 0.8f, TAU * i / 3 + t * 0.18f, 3f, 0.07f * (1 - out), ease(clamp((t - 3) / 12)), i == 1 ? 3 : 0, t);
        thrown(m, 0, 0, t - 1, 16, 10, own ? 0.16f : 0.09f, 0.08f, 0.17f, 4);
    }
    /** Tissue Mend: green-gold threads knit round him and every friend in reach; a heart beats over him. */
    private static void mend(MagicMesh m, float t, float dur, float r) {
        float out = clamp((t - dur + 7) / 7), R = Math.max(3.5f, Math.min(5f, r)); boolean own = own(m, 0, 0); float beat = 1 + 0.18f * Math.max(0, sin(t * 0.55f));
        place(m, HEART, own ? 2.3f : 0, own ? G + 2.55f : G + 2.7f, 0, own ? 0 : 1, 0, own ? 1 : 0, 0, 1, 0, (own ? 0.016f : 0.026f) * beat * ease(clamp(t / 5)) * (1 - out), W0);
        for (int i = 0; i < 4; i++) coil(m, 0, 0, G + 0.1f, G + (own ? 1.0f : 2.2f), own ? 2.0f : 0.8f, own ? 1.6f : 0.35f, TAU * i / 4 + t * 0.2f, 4f, 0.055f * (1 - out), ease(clamp((t - i) / 12)), i % 2 == 0 ? 0 : 2, t);
        for (int k = 0; k < 2; k++) air(m, 0, G + 0.08f, 0, 0, 1, 0, t - 2 - k * 7, 18, R, k == 0 ? 2 : 0, k);
        for (int i = 0; i < 5; i++) { float a = TAU * i / 5 + 0.6f, q = ease(clamp((t - 4 - i) / 10)); sinew(m, cos(a) * 0.7f, G + 0.1f, sin(a) * 0.7f, cos(a) * R * 0.8f, G + 0.1f, sin(a) * R * 0.8f, -sin(a) * 0.5f, 0.6f, cos(a) * 0.5f, q, 0.07f * (1 - clamp((t - 18) / 8)), 0, t, i); if (q >= 1) plus(m, cos(a) * R * 0.8f, G + 0.5f + 0.04f * (t - 14), sin(a) * R * 0.8f, 0.17f * (1 - clamp((t - 20) / 8))); }
        for (int i = 0, c = m.some(10, 6); i < c; i++) { float q = (t * 0.035f + rnd(i, 1)) % 1, a = TAU * rnd(i, 2), d = (own ? 2.2f : 0.9f) * (0.6f + rnd(i, 3)); if (t > 3) plus(m, cos(a) * d, G + 0.2f + 2.3f * q, sin(a) * d, 0.11f * sin(PI * q) * (1 - out)); }
    }
    private static void plus(MagicMesh m, float x, float y, float z, float s) { if (s < 0.015f) return; float ex = m.eye(2) - z, ez = x - m.eye(0), l = 1 / Math.max(1e-4f, far(ex, 0, ez)); ex *= l; ez *= l; block(m, x, y, z, ex, 0, ez, 0, 1, 0, s * 2.6f, s * 0.8f, s * 0.8f, OWN, OWN, GREEN); block(m, x, y, z, ex, 0, ez, 0, 1, 0, s * 0.8f, s * 2.6f, s * 0.8f, OWN, OWN, GREEN); }
    private static void healed(MagicMesh m, float t, float dur) { float out = clamp((t - dur + 8) / 8); for (int i = 0; i < 2; i++) coil(m, 0, 0, -0.9f, 1.0f, 0.65f, 0.4f, PI * i + t * 0.3f, 6, 0.06f * (1 - out), clamp(t / 8), i * 2, t); air(m, 0, -0.85f, 0, 0, 1, 0, t, 13, 1.3f, 2, 1); for (int i = 0; i < 6; i++) { float q = clamp((t - i) / 14), a = TAU * i / 6; if (q > 0 && q < 1) plus(m, cos(a) * 0.7f, -0.6f + 2.0f * q, sin(a) * 0.7f, 0.11f * sin(PI * q)); } }
    /** Leg Spring landing: the great leg comes down, the ground jumps in a ring of blocks. */
    private static void landing(MagicMesh m, float t, float dur, float r) {
        float out = clamp((t - dur + 9) / 9), R = Math.max(3.2f, Math.min(4.5f, r)); boolean own = own(m, 0, 0); float drop = 1 - ease(clamp(t / 4));
        place(m, LEG, own ? 2.8f : 0.7f, G + 2.6f * drop, own ? 2.1f : 0.55f, 0, 0, 1, 0, 1, 0, 0.05f * (1 - ease(clamp((t - 12) / 6))), W0);
        shock(m, 0, 0, 0.6f + R * ease(clamp((t - 3) / 12)), 1.0f * clamp((t - 3) / 3) * (1 - clamp((t - 10) / 14)), clamp((t - 13) / 10), t, 3, 2); scar(m, 0, 0, R * 0.9f, t - 3, 1 - out, 11, 5); thrown(m, 0, 0, t - 3, 26, 18, 0.14f, 0.17f, 0.3f, 7); ringDust(m, 0, 0, R, t - 3, 18, 14, 3);
        for (int k = 0; k < 2; k++) air(m, 0, G + 0.1f, 0, 0, 1, 0, t - 4 - k * 4, 13, R * 1.15f, k == 0 ? 2 : 3, k); flash(m, 0, G + 0.3f, 0, own ? 0 : 1.3f, t - 3, PALE, BLAZE, 3);
    }
    private static void sprung(MagicMesh m, float t, float dur) { float out = clamp((t - dur + 6) / 6); for (int i = 0; i < 3; i++) air(m, 0, -0.85f + 0.55f * i, 0, 0, 1, 0, t - i * 2, 11, 1.3f - 0.25f * i, i == 1 ? 2 : 3, i); coil(m, 0, 0, -0.95f, 0.9f, 0.7f, 0.5f, t * 0.4f, 14, 0.09f * (1 - out), clamp(t / 4), 0, t); sparks(m, 0, -0.9f, 0, 0, 1, 0, t, 12, 12, 0.14f, 0.05f, 2); thrown(m, 0, 0, t, 14, 8, 0.1f, 0.08f, 0.14f, 6); }
    /** Quake Stomp: a foot comes down and the earth answers in three rings, each farther. */
    private static void stomp(MagicMesh m, float t, float dur, float r) {
        float out = clamp((t - dur + 8) / 8), R = Math.max(3.5f, Math.min(6f, r)); boolean own = own(m, 0, 0); float drop = 1 - ease(clamp(t / 4));
        place(m, LEG, own ? 2.6f : 0.9f, G + 1.8f * drop, own ? 1.8f : 0.3f, 0, 0, 1, 0, 1, 0, 0.05f * (1 - ease(clamp((t - 14) / 6))), W0);
        for (int k = 0; k < 3; k++) { float e = t - 3 - k * 4.5f; if (e <= 0) continue; float d = R * (0.35f + 0.32f * k), up = sin(PI * clamp(e / 12)); int c = m.some(8 + 3 * k, 7); for (int i = 0; i < c; i++) { float a = TAU * (i + 0.5f * k) / c, x = cos(a) * d, z = sin(a) * d; if (own && x > 0.5f && d < 2.5f) continue; if (e < 14 && i % 1 == 0) chunk(m, (i + k) % 3 == 0 ? 2 : 1, x, G - 0.1f + up * (0.45f - 0.07f * k), z, -a, up * 0.5f * (i % 2 * 2 - 1), 0.55f * (1 - clamp((e - 9) / 5))); } air(m, 0, G + 0.08f, 0, 0, 1, 0, e, 12, d * 1.1f, k % 2 == 0 ? 3 : 2, k); }
        scar(m, 0, 0, R, t - 3, 1 - out, 11, 9); ringDust(m, 0, 0, R, t - 5, 20, 14, 8); flash(m, 1.0f, G + 0.2f, 0, own ? 0 : 1.0f, t - 3, PALE, BLAZE, 3);
    }
    private static void tossed(MagicMesh m, float t, float dur) { thrown(m, 0, 0, t, 16, 8, 0.07f, 0.16f, 0.2f, 4); air(m, 0, -0.85f, 0, 0, 1, 0, t, 11, 1.1f, 3, 1); sparks(m, 0, -0.8f, 0, 0, 1, 0, t, 11, 10, 0.12f, 0.05f, 8); }
    /** Titan Form: two giant arms swell from his shoulders and flex, steam pouring up. */
    private static void titan(MagicMesh m, float t, float dur) {
        float out = clamp((t - dur + 9) / 9); boolean own = own(m, 0, 0); float grow = ease(clamp((t - 3) / 10)) * (1 - out), flex = ease(clamp((t - 12) / 8));
        ARMS.bend(2, 0, 0, mix(10, 62, flex)); ARMS.bend(4, 0, 0, mix(-10, -62, flex)); ARMS.bend(1, 0, 0, mix(-30, -8, flex)); ARMS.bend(3, 0, 0, mix(30, 8, flex));
        place(m, ARMS, own ? 3.4f : 0, G + (own ? 0.7f : 1.5f), 0, 0, 0, 1, 0, 1, 0, (own ? 0.06f : 0.07f) * grow, W0); PaintFigure.rest();
        gather(m, 0, G + 1.2f, 0, t, 7, own ? 0 : 20, 2.0f, 2, 1); air(m, 0, G + 0.08f, 0, 0, 1, 0, t - 10, 14, own ? 3.6f : 2.6f, 2, 1); air(m, 0, G + 0.08f, 0, 0, 1, 0, t - 16, 14, own ? 3.6f : 3.0f, 3, 2);
        for (int i = 0, c = m.some(12, 7); i < c; i++) { float q = (t * 0.045f + rnd(i, 1)) % 1, a = TAU * rnd(i, 2), d = own ? 2.0f : 0.7f; if (t > 6) dust(m, cos(a) * d, G + 0.3f + 2.6f * q, sin(a) * d, 0.2f * sin(PI * q), i, 1 - out); }
        for (int i = 0; i < 2; i++) coil(m, 0, 0, G + 0.1f, G + (own ? 0.7f : 2.0f), own ? 2.4f : 0.9f, own ? 2.0f : 0.5f, PI * i + t * 0.22f, 4f, 0.06f * (1 - out), ease(clamp(t / 10)), 2, t);
    }
    /** Flesh Regrowth: a great heart, muscle weaving back up round him from the ground, and the same for the friends near. */
    private static void regrow(MagicMesh m, float t, float dur, float r) {
        float out = clamp((t - dur + 8) / 8), R = Math.max(4f, Math.min(7f, r * 0.8f)); boolean own = own(m, 0, 0); float beat = 1 + 0.2f * Math.max(0, sin(t * 0.5f)), in = ease(clamp((t - 8) / 8));
        place(m, HEART, own ? 2.8f : 0, G + (own ? 2.9f : 3.3f), 0, own ? 0 : 1, 0, own ? 1 : 0, 0, 1, 0, (own ? 0.026f : 0.045f) * in * beat * (1 - out), W0);
        for (int i = 0; i < 6; i++) { float a = TAU * i / 6 + 0.4f, c = cos(a), s = sin(a); if (own && c > 0.8f) continue; float d = own ? 2.2f : 1.3f; sinew(m, c * d * 1.5f, G + 0.05f, s * d * 1.5f, c * d * 0.45f, G + (own ? 1.0f : 1.9f), s * d * 0.45f, c * 0.55f, 0.2f, s * 0.55f, ease(clamp((t - i) / 12)), 0.13f * (1 - out), i % 2, t, i); }
        for (int i = 0; i < 2; i++) coil(m, 0, 0, G + 0.1f, G + (own ? 0.9f : 2.4f), own ? 2.3f : 1.0f, own ? 1.9f : 0.5f, PI * i + t * 0.2f, 5f, 0.06f * (1 - out), ease(clamp((t - 6) / 12)), 2, t);
        for (int k = 0; k < 2; k++) air(m, 0, G + 0.08f, 0, 0, 1, 0, t - 14 - k * 7, 20, R, k == 0 ? 0 : 2, k); for (int i = 0; i < 9; i++) { float q = clamp((t - 12 - i) / 18), a = TAU * i / 9; if (q > 0 && q < 1) plus(m, cos(a) * R * 0.7f, G + 0.3f + 2.2f * q, sin(a) * R * 0.7f, 0.17f * sin(PI * q)); }
    }
    /** Adrenaline Surge: a heart pounding, hot lines racing up him, afterimages of speed at his feet. */
    private static void surge(MagicMesh m, float t, float dur) {
        float out = clamp((t - dur + 9) / 9); boolean own = own(m, 0, 0); float R = own ? 2.0f : 0.65f, beat = 1 + 0.3f * Math.max(0, sin(t * 0.9f));
        place(m, HEART, own ? 2.0f : 0, G + (own ? 2.45f : 2.55f), own ? 0 : 0, own ? 0 : 1, 0, own ? 1 : 0, 0, 1, 0, (own ? 0.012f : 0.02f) * beat * ease(clamp(t / 4)) * (1 - out), W0);
        for (int i = 0, c = m.some(12, 8); i < c; i++) { float q = (t * 0.09f + rnd(i, 1)) % 1, a = TAU * i / c, x = cos(a) * R, z = sin(a) * R; if (own && x > 1.4f) continue; float y = G + 2.3f * q; sinew(m, x, Math.max(G, y - 0.7f), z, x, y, z, cos(a) * 0.08f, 0, sin(a) * 0.08f, 1, 0.055f * sin(PI * q) * (1 - out), 2, t, i); }
        for (int k = 0; k < 3; k++) air(m, 0, G + 0.08f, 0, 0, 1, 0, (t + k * 5) % 15, 15, own ? 3.0f : 1.6f, k == 1 ? 0 : 2, k); flash(m, 0, G + 1.0f, 0, own ? 0 : 1.1f, t, PALE, BLAZE, 2);
    }
    /** Second Wind: a gust wheels up round him and his friends and the sickness is blown off. */
    private static void wind(MagicMesh m, float t, float dur, float r) {
        float out = clamp((t - dur + 8) / 8), R = Math.max(3.2f, Math.min(4.5f, r)); boolean own = own(m, 0, 0);
        for (int i = 0; i < 4; i++) coil(m, 0, 0, G + 0.1f, G + (own ? 1.0f : 3.0f), own ? R * 0.8f : 0.7f, own ? R : 1.9f, TAU * i / 4 + t * 0.25f, 4.5f, 0.1f * (1 - out), ease(clamp((t - i) / 14)), i % 2 == 0 ? 3 : 2, t);
        for (int k = 0; k < 3; k++) air(m, 0, G + 0.1f + 0.3f * k, 0, 0, 1, 0, t - k * 5, 17, R * (1.1f - 0.15f * k), k % 2 == 0 ? 3 : 2, k);
        for (int i = 0, c = m.some(16, 10); i < c; i++) { float q = clamp((t - 3 - rnd(i, 1) * 8) / 15), a = TAU * rnd(i, 2) + q * 3, d = (own ? 2.0f : 0.5f) + 2.0f * q; if (q > 0 && q < 1) { if (i % 2 == 0) plus(m, cos(a) * d, G + 0.3f + 2.2f * q, sin(a) * d, 0.13f * sin(PI * q)); else block(m, cos(a) * d, G + 0.3f + 2.6f * q, sin(a) * d, 1, 0, 0, 0, 1, 0, 0.12f * (1 - q), 0.12f * (1 - q), 0.12f * (1 - q), OWN, OWN, 0xFF5A4A70); } }
    }
    /** Titan Shockwave: two giant fists slam down and the wave runs out. */
    private static void slam(MagicMesh m, float t, float dur, float r) {
        float out = clamp((t - dur + 9) / 9), R = Math.max(4f, Math.min(6f, r)); boolean own = own(m, 0, 0); float fall = ease(clamp(t / 5)), up = clamp((t - 14) / 8);
        for (int k = -1; k <= 1; k += 2) { float x = own ? 3.8f : 1.4f, z = k * (own ? 1.7f : 0.85f); fist(m, x, mix(G + 3.4f, G + 0.35f, fall * fall) + up * 1.2f, z, 0.12f, -1, -k * 0.1f, 0, (own ? 0.042f : 0.085f) * ease(clamp(t / 2)) * (1 - up), 1); if (t < 8) sinew(m, x, G + 4.2f, z, x, mix(G + 3.6f, G + 0.9f, fall * fall), z, 0, 0, k * 0.15f, 1, 0.12f * (1 - t / 8), k < 0 ? 0 : 2, t, k + 2); }
        float e = t - 5; if (e <= 0) return; shock(m, 0, 0, 0.8f + R * ease(clamp(e / 13)), 1.3f * clamp(e / 3) * (1 - clamp((e - 8) / 14)), clamp((e - 11) / 10), t, 3, 4); shock(m, 0, 0, 0.5f + R * 0.6f * ease(clamp((e - 4) / 14)), 0.8f * clamp((e - 4) / 3) * (1 - clamp((e - 12) / 12)), clamp((e - 14) / 9), t, 2, 8);
        scar(m, 1.4f, 0, R * 0.8f, e, 1 - out, 11, 3); thrown(m, own ? 2.6f : 1.4f, 0, e, 24, 16, 0.14f, 0.2f, 0.32f, 2); ringDust(m, 0, 0, R, e, 18, 14, 6); air(m, 0, G + 0.1f, 0, 0, 1, 0, e - 1, 14, R * 1.2f, 2, 1); flash(m, own ? 2.6f : 1.4f, G + 0.3f, 0, own ? 0.9f : 1.6f, e, PALE, BLAZE, 5);
    }
    /** Overdrive Apex: 0-30 muscle roots run over the ground into him; 30-96 the titan arms swell and rise, ground floating; 100-130 dead still; 130 both fists come down and the world answers; 180 it falls back. */
    private static void overdrive(MagicMesh m, float t, float dur, float r) {
        float after = t - 130, end = clamp((t - dur + 30) / 26), tm = t < 100 ? t : t < 130 ? 100 : t - 30; boolean lo = m.detail() < 0.6f, own = own(m, 0, 0); float R = Math.max(6f, r * 0.6f);
        for (int i = 0; i < 8; i++) { float a = TAU * i / 8 + 0.25f, c = cos(a), s = sin(a), q = ease(clamp((t - i) / 26)); sinew(m, c * R * 1.2f, G + 0.08f, s * R * 1.2f, c * (own ? 1.8f : 0.5f), G + 0.15f, s * (own ? 1.8f : 0.5f), -s * 1.0f, 0.25f, c * 1.0f, q, 0.2f * (1 - end), i % 2 == 0 ? 0 : 2, tm, i); }
        scar(m, 0, 0, R * 1.1f, t - 8, 1 - end, 11, 2);
        float grow = ease(clamp((t - 30) / 55)) * (1 - end), strike = ease(clamp(after / 5));
        if (grow > 0.02f) { ARMS.bend(2, 0, 0, mix(mix(20, 70, grow), -5, strike)); ARMS.bend(4, 0, 0, mix(mix(-20, -70, grow), 5, strike)); ARMS.bend(1, 0, 0, mix(-10, -35, strike)); ARMS.bend(3, 0, 0, mix(10, 35, strike)); place(m, ARMS, own ? 6.0f : 0, G + (own ? 2.8f : 3.4f) - strike * 2.2f, 0, 0, 0, 1, 0, 1, 0, (own ? 0.075f : 0.13f) * grow, W0); PaintFigure.rest(); }
        for (int i = 0, c = m.some(16, 10); i < c; i++) { float a = TAU * rnd(i, 1), d = R * (0.3f + 0.8f * rnd(i, 2)), up = ease(clamp((t - 40 - rnd(i, 3) * 30) / 30)); if (up <= 0 || after > 0) continue; chunk(m, i % 3 == 0 ? 1 : 2, cos(a) * d, G + up * (0.6f + 2.2f * rnd(i, 4)) + 0.08f * sin(tm * 0.1f + i), sin(a) * d, a, tm * 0.02f + i, 0.3f + 0.3f * rnd(i, 5)); }
        gather(m, 0, G + 2.0f, 0, t - 66, 34, own ? 0 : 26, 6, 2, 4); for (int i = 0; i < 3; i++) coil(m, 0, 0, G + 0.1f, G + (own ? 1.0f : 5.5f), R * 0.45f, own ? R * 0.4f : 0.6f, TAU * i / 3 + tm * 0.07f, 4f, (own ? 0.08f : 0.15f) * (1 - end), clamp((t - 40) / 40), i % 2 == 0 ? 2 : 0, tm);
        if (after >= 0) { float e = after - 4; flash(m, 0, G + (own ? 3.8f : 1.5f), 0, own ? 1.8f : 4.0f, e, PALE, BLAZE, 5); for (int k = 0; k < 3; k++) { float ek = e - 9 * k; if (ek < 0) continue; float q = ease(clamp(ek / 15)); if (k < 2) shock(m, 0, 0, 0.8f + r * q, (2.0f - 0.6f * k) * sin(PI * clamp(q + 0.08f)), clamp((q - 0.68f) * 3.2f), t, k == 0 ? 3 : 2, k); air(m, 0, G + 0.1f, 0, 0, 1, 0, ek, 18, r, k % 2 == 0 ? 2 : 3, k); } thrown(m, 0, 0, e, 40, lo ? 16 : 24, 0.27f, 0.24f, 0.55f, 9); ringDust(m, 0, 0, R * 1.3f, e, 26, 18, 7); }
    }
}
