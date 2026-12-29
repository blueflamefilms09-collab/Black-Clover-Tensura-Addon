package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Compass Magic: brass dials, cut roses and long needles in a field of dark magnetic mana. The mana stands up in spikes wherever the pull goes, and every needle bends its way to the one it points at. */
final class CompassSpells extends MagicArt {
    private static final String[] PAGES = {"useless_north", "willful_compass", "another_atlas", "compass_rose", "needle_flick", "bearing_step", "magnet_draw", "true_heading", "lodestone_snare", "cardinal_volley", "declination_wave", "dead_reckoning", "safe_bearing", "magnetic_storm", "meridian_lance", "cardinal_burst", "ultimate_compass"};
    private static final int NORTH = 0, WILL = 1, ATLAS = 2, ROSE = 3, FLICK = 4, STEP = 5, DRAW = 6, HEADING = 7, SNARE = 8, VOLLEY = 9, WAVE = 10, RECKON = 11, SAFE = 12, STORM = 13, LANCE = 14, BURST = 15, ULTIMATE = 16;
    @Override String[] pages() { return PAGES; }
    private static final float HX = 0.70f, HY = -0.34f, HZ = 0.36f;
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        clear(); G = -1.55f; switch (spell) {
            case NORTH, ATLAS, ROSE -> hunt(m, spell, t, dur, len); case FLICK -> flick(m, t, dur, len); case STEP -> { int q = m.quads(); step(m, t, dur, len); OwnEye.ahead(m, q, len, 1.6f); } case DRAW -> draw(m, t, dur, len); case SNARE -> snare(m, t, dur, len); case VOLLEY -> volley(m, t, dur, len); case WAVE -> wave(m, t, dur, p); case RECKON -> reckon(m, t, dur, len); case LANCE -> lance(m, t, dur, len); default -> { return false; }
        } return true;
    }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        clear(); G = 0.03f; switch (spell) { case NORTH -> marked(m, t, dur, r); case ATLAS -> atlas(m, t, dur, r); case ROSE -> { if (r > 3) rose(m, t, dur, r); else marked(m, t, dur, r); } case SAFE -> safe(m, t, dur, r); case STORM -> storm(m, t, dur, r); case BURST -> quarters(m, t, dur, r); case ULTIMATE -> lodestar(m, t, dur, r); default -> { return false; } } return true;
    }
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        clear(); G = -0.95f; switch (spell) { case NORTH -> sphere(m, t, dur); case WILL -> { if (dur > 60) guard(m, t, dur); else turned(m, t, dur, p); } case ATLAS -> little(m, t, dur); case FLICK -> stuck(m, t, dur, p); case HEADING -> heading(m, t, dur); case VOLLEY -> crossed(m, t, dur, p); default -> { return false; } } return true;
    }
    @Override float blow(int spell, float dur) { return switch (spell) { case BURST, LANCE -> 0.5f; case ULTIMATE -> dur > 200 ? 160 : -1; default -> -1; }; }

    // ------------------------------------------------------------------ the kit of this magic
    static final int WHITE = 0xFFFFFFFF, INK = 0xFF0B0A10, DUST = 0xFF8E7F70, MUD = 0xFF5A4238;
    static final float TAU = 6.2832f, PI = 3.1416f;
    static final int KIT = picture("magic_kit_compass");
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
    private static final PaintFigure MINI = figure("compass_mini"), DIAL = figure("compass_dial"), NEEDLE = figure("compass_needle"), SPEAR = figure("compass_lance"), LETTERS = figure("compass_letters"), LODE = figure("compass_lodestone"), MAGNET = figure("compass_magnet"),
        COGS = figure("compass_bits"), LEGS = figure("compass_dividers"), STAR = figure("compass_star"), PIN = figure("compass_pin"), MAP = figure("compass_map");
    private static PaintFigure figure(String name) { return new PaintFigure(name, KIT); }
    private static void clear() { n = 0; g = 0; TEAR = 0; HAIR = 0.72f; MAT = 0; PaintFigure.rest(); }
    private static final int JADE = 0xFF5CDCA8, DEEP = 0xFF0E6650, PALE = 0xFFB4FFDC, GOLD = 0xFFF4C440, BRASS = 0xFF9A6212, RED = 0xFFD83C24;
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
    // ------------------------------------------------------------------ cut faces: needles, roses, rings
    private static final int IVORY = 0, CRIMSON = 1, NIGHT = 2, GILT = 3, GREEN = 4;
    /** One cut face, lit by the sky; the ones turned away are left out if {@code out} (the middle of the body) is given. */
    private static void cut(MagicMesh m, float ax, float ay, float az, float bx, float by, float bz, float cx, float cy, float cz, float ox, float oy, float oz, int tile, int tone) {
        float ux = bx - ax, uy = by - ay, uz = bz - az, vx = cx - ax, vy = cy - ay, vz = cz - az, nx = uy * vz - uz * vy, ny = uz * vx - ux * vz, nz = ux * vy - uy * vx, l = far(nx, ny, nz); if (l < 1e-6f) return; l = 1 / l;
        if (nx * (ax - ox) + ny * (ay - oy) + nz * (az - oz) < 0) l = -l; nx *= l; ny *= l; nz *= l; if (nx * (m.eye(0) - ax) + ny * (m.eye(1) - ay) + nz * (m.eye(2) - az) < 0) return;
        int c = shade(tone, lamp(nx, ny, nz)); float u = (129 + 32 * tile) / 512f, w = 30f / 512; C[0] = C[1] = C[2] = C[3] = c; spot(0, ax, ay, az, u + w / 2, 145f / 512); spot(1, bx, by, bz, u, 175f / 512); spot(2, cx, cy, cz, u + w, 175f / 512); spot(3, cx, cy, cz, u + w, 175f / 512); m.face(KIT, false, Q, C);
    }
    private static void spot(int k, float x, float y, float z, float u, float v) { Q[k * 5] = x; Q[k * 5 + 1] = y; Q[k * 5 + 2] = z; Q[k * 5 + 3] = u; Q[k * 5 + 4] = v; }
    /** A cut needle, its middle at x y z, its ivory half forward along d: {@code L} long, {@code w} half as wide as it is at the collar. */
    private static void dart(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float L, float w, float roll) {
        if (L < 0.02f) return; L *= 0.5f; axes(dx, dy, dz); float c = cos(roll), s = sin(roll), ax = AAX * c + BBX * s, ay = AAY * c + BBY * s, az = AAZ * c + BBZ * s, bx = BBX * c - AAX * s, by = BBY * c - AAY * s, bz = BBZ * c - AAZ * s, fx = DX, fy = DY, fz = DZ;
        for (int i = 0; i < 4; i++) {
            float p = i == 0 ? w : i == 2 ? -w : 0, q = i == 1 ? 0.42f * w : i == 3 ? -0.42f * w : 0, P = i == 3 ? w : i == 1 ? -w : 0, R = i == 0 ? 0.42f * w : i == 2 ? -0.42f * w : 0, X = x + ax * p + bx * q, Y = y + ay * p + by * q, Z = z + az * p + bz * q, U1 = x + ax * P + bx * R, V1 = y + ay * P + by * R, W1 = z + az * P + bz * R;
            cut(m, x + fx * L, y + fy * L, z + fz * L, X, Y, Z, U1, V1, W1, x, y, z, IVORY, WHITE); cut(m, x - fx * L * 0.8f, y - fy * L * 0.8f, z - fz * L * 0.8f, X, Y, Z, U1, V1, W1, x, y, z, CRIMSON, WHITE);
        }
        block(m, x, y, z, ax, ay, az, bx, by, bz, w * 0.62f, w * 0.62f, w * 0.62f, OWN, OWN, WHITE);
    }
    /**
     * The compass rose, cut like a stone, lying across the direction n: eight points, each of a light and a dark side with a ridge {@code h} high. {@code open} 0..1 pushes them out one after another, {@code lift} raises their tips
     * ({@code lift} blocks at the tip), the first point is crimson and lies {@code turn} round from the first axis.
     */
    private static void star(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float turn, float R, float h, float lift, float open, int salt) {
        axes(nx, ny, nz); float ax = AAX, ay = AAY, az = AAZ, bx = BBX, by = BBY, bz = BBZ, cx = DX, cy = DY, cz = DZ;
        for (int pass = 1; pass >= 0; pass--) for (int i = pass; i < 8; i += 2) {
            float o = clamp(open * 1.8f - 0.8f * rnd(i, salt)), k = ease(o); if (k <= 0.02f) continue; float a = turn + TAU * i / 8, l = R * (i % 2 == 0 ? 1 : 0.62f) * k, r = R * 0.23f * k, e = i % 2 == 0 ? h : h * 0.7f, u = lift * k * (i % 2 == 0 ? 1 : 0.6f);
            float tx = cos(a) * l, tz = sin(a) * l, px = cos(a - 0.39f) * r, pz = sin(a - 0.39f) * r, qx = cos(a + 0.39f) * r, qz = sin(a + 0.39f) * r, X = x + ax * tx + bx * tz + cx * u, Y = y + ay * tx + by * tz + cy * u, Z = z + az * tx + bz * tz + cz * u, cX = x + cx * e, cY = y + cy * e, cZ = z + cz * e;
            float pX = x + ax * px + bx * pz, pY = y + ay * px + by * pz, pZ = z + az * px + bz * pz, qX = x + ax * qx + bx * qz, qY = y + ay * qx + by * qz, qZ = z + az * qx + bz * qz;
            float ix = ax * cos(a) + bx * sin(a), iy = ay * cos(a) + by * sin(a), iz = az * cos(a) + bz * sin(a), sx = (qX - pX) * 0.22f, sy = (qY - pY) * 0.22f, sz = (qZ - pZ) * 0.22f, d = R * 0.07f, b = -0.02f * R;
            corner(0, x + cx * b, y + cy * b, z + cz * b, INK); corner(1, pX - sx + cx * b, pY - sy + cy * b, pZ - sz + cz * b, INK); corner(2, X + ix * d + cx * b, Y + iy * d + cy * b, Z + iz * d + cz * b, INK); corner(3, qX + sx + cx * b, qY + sy + cy * b, qZ + sz + cz * b, INK); m.face(KIT, false, Q, C);
            boolean big = i % 2 == 0; float ox = x - cx * 9 * R, oy = y - cy * 9 * R, oz = z - cz * 9 * R; cut(m, X, Y, Z, cX, cY, cZ, pX, pY, pZ, ox, oy, oz, i == 0 ? CRIMSON : big ? IVORY : GILT, WHITE); cut(m, X, Y, Z, cX, cY, cZ, qX, qY, qZ, ox, oy, oz, i == 0 ? CRIMSON : big ? NIGHT : GREEN, i == 0 ? 0xFFB0A0A8 : WHITE);
        }
    }
    /**
     * A graduated ring of brass across n: {@code R} to its outer edge, {@code w} broad, {@code h} thick, in eight pieces. {@code grown} 0..1 lays them round one after another; from {@code fall} &gt;= 0 (ticks) on they drop out of it, tumble and sink.
     */
    private static void gauge(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float turn, float R, float w, float h, float grown, float fall, int salt) {
        axes(nx, ny, nz); float ax = AAX, ay = AAY, az = AAZ, bx = BBX, by = BBY, bz = BBZ, cx = DX, cy = DY, cz = DZ; if (cx * (m.eye(0) - x) + cy * (m.eye(1) - y) + cz * (m.eye(2) - z) < 0) { cx = -cx; cy = -cy; cz = -cz; }
        int seg = m.some(4, 2); for (int i = 0; i < 8; i++) {
            float k = clamp(grown * 8 - i); if (k <= 0.02f) continue; float e = fall < 0 ? 0 : Math.max(0, fall - 3 * rnd(i, salt)), a0 = turn + TAU * i / 8, mid = a0 + TAU / 16, out = 0.05f * e * R * 0.3f, dy = -0.045f * e * e, mx = x + (ax * cos(mid) + bx * sin(mid)) * (R + out), my = y + (ay * cos(mid) + by * sin(mid)) * (R + out), mz = z + (az * cos(mid) + bz * sin(mid)) * (R + out), low = G - 0.10f - my, sink = e > 14 ? (e - 14) * 0.05f : 0; if (e > 0 && dy < low) dy = low; dy -= sink; if (sink > w + h) continue;
            float roll = e * 0.10f * (rnd(i, salt + 1) - 0.5f) * (dy <= low ? 0.6f : 1), cr = cos(roll), sr = sin(roll);
            for (int j = 0; j <= seg; j++) { float a = a0 + TAU / 8 * k * j / seg, c = cos(a), s = sin(a), rx = ax * c + bx * s, ry = ay * c + by * s, rz = az * c + bz * s, wu = (i * 0.5f + 0.5f * j / seg) % 2, uu = (129 + 254 * (wu > 1 ? 2 - wu : wu)) / 512;
                for (int q = 0; q < 4; q++) { float r = q < 2 ? R - w : R, d = q == 0 || q == 3 ? -h : 0, X = x + rx * r + cx * d, Y = y + ry * r + cy * d, Z = z + rz * r + cz * d, fx = q == 0 ? -rx : q == 3 ? rx : cx, fy = q == 0 ? -ry : q == 3 ? ry : cy, fz = q == 0 ? -rz : q == 3 ? rz : cz;
                    if (e > 0) { float ex = X - x - (ax * cos(mid) + bx * sin(mid)) * R, ey = Y - y - (ay * cos(mid) + by * sin(mid)) * R, ez = Z - z - (az * cos(mid) + bz * sin(mid)) * R; X = mx + ex * cr - ey * sr; Y = my + ex * sr + ey * cr + dy; Z = mz + ez; }
                    m.node(X, Y, Z, uu, (q == 0 ? 104.5f : q == 1 ? 106 : q == 2 ? 134 : 135.5f) / 512, shade(WHITE, lamp(fx, fy, fz))); } }
            m.net(KIT, false, 4);
        }
    }
    /** The painted face of a dial, a shallow bowl across n. */
    private static void face(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float turn, float R, float sunk, int tone) {
        if (R < 0.02f) return; axes(nx, ny, nz); int c = m.some(20, 12); for (int j = 0; j < 3; j++) for (int i = 0; i <= c; i++) { float a = TAU * (i % c) / c, r = j == 0 ? 0 : j == 1 ? 0.55f : 1, u = cos(a + turn) * R * r, v = sin(a + turn) * R * r, d = -sunk * (1 - r * r); m.node(x + AAX * u + BBX * v + DX * d, y + AAY * u + BBY * v + DY * d, z + AAZ * u + BBZ * v + DZ * d, (64 + 62 * r * cos(a)) / 512, (168 + 62 * r * sin(a)) / 512, shade(tone, lamp(DX, DY, DZ) + 0.10f * (r - 0.5f) * sin(a))); } m.net(KIT, false, c + 1);
    }
    /** A whole great dial: ring, painted face, rose and a needle that stands before it and points {@code at} round. */
    private static void dial(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float turn, float at, float R, float grown, float fall, int salt) {
        gauge(m, x, y, z, nx, ny, nz, turn, R, R * 0.20f, R * 0.13f, grown, fall, salt); if (fall >= 0) { if (fall > 7) return; grown = 1 - fall / 7; } float k = ease(clamp(grown * 1.5f - 0.3f)); if (k <= 0) return;
        axes(nx, ny, nz); float cx = DX, cy = DY, cz = DZ, ax = AAX, ay = AAY, az = AAZ, bx = BBX, by = BBY, bz = BBZ; face(m, x - cx * R * 0.05f, y - cy * R * 0.05f, z - cz * R * 0.05f, nx, ny, nz, turn, R * 0.84f * k, R * 0.06f, WHITE); star(m, x - cx * R * 0.05f, y - cy * R * 0.05f, z - cz * R * 0.05f, nx, ny, nz, turn, R * 0.62f, R * 0.10f, 0, k, salt);
        float c = cos(at), s = sin(at), o = R * 0.16f; dart(m, x + cx * o, y + cy * o, z + cz * o, ax * c + bx * s, ay * c + by * s, az * c + bz * s, R * 1.62f * k, R * 0.13f, abs(cy) > 0.95f ? 0 : 0.5f * PI);
    }
    private static float abs(float a) { return Math.abs(a); }
    /** One tooth of dark mana: it stands on x y z along d, {@code h} high, and leans over towards b (blocks at its tip). */
    private static void tooth(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float h, float r, float bx, float by, float bz, int salt) {
        if (h < 0.04f) return; axes(dx, dy, dz); int c = m.some(6, 4), rows = m.some(5, 3); for (int j = 0; j < rows; j++) { float q = 1 - j / (rows - 1f), w = r * (float) Math.pow(1 - q, 1) * (0.55f + 0.45f * (1 - q)) + (j == 0 ? 0 : 0.012f), H = h * q, b = q * q; for (int i = 0; i <= c; i++) { float a = TAU * (i % c) / c + salt, u = cos(a) * w, v = sin(a) * w; put(x + DX * H + bx * b + AAX * u + BBX * v, y + DY * H + by * b + AAY * u + BBY * v, z + DZ * H + bz * b + AAZ * u + BBZ * v); } }
        MAT = 0; skin(m, c + 1, true, 0.02f + 0.05f * r, 0, WHITE, salt);
    }
    /** The sphere of dark mana, open towards d as far as {@code mouth} (0..1): its lip is torn and stands out in teeth. */
    private static void orb(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float r, float mouth, float t, int salt) {
        if (r < 0.03f) return; axes(dx, dy, dz); int c = m.some(20, 12), rows = m.some(9, 6); for (int j = 0; j < rows; j++) { float q = j / (rows - 1f), open = PI * 0.52f * mouth; for (int i = 0; i <= c; i++) { int k = i % c; float a = TAU * k / c, th = PI - (PI - open * (k % 2 == 0 ? 0.62f : 1.12f)) * q, R = r * (1 + 0.045f * sin(a * 3 + t * 0.35f + q * 5) + 0.035f * sin(a * 5 - t * 0.5f) + (j == rows - 1 && k % 2 == 0 ? 0.30f * mouth : 0)), o = cos(th) * R, w = sin(th) * R; put(x + DX * o + AAX * cos(a) * w + BBX * sin(a) * w, y + DY * o + AAY * cos(a) * w + BBY * sin(a) * w, z + DZ * o + AAZ * cos(a) * w + BBZ * sin(a) * w); } }
        MAT = 0; float[] f = SEE; m.facing(x, y, z, f); for (int i = 0; i <= c; i++) { float a = TAU * (i % c) / c, k = r * 1.09f + 0.02f, u = cos(a) * k, v = sin(a) * k, b = -0.35f * r; m.node(x + f[0] * b, y + f[1] * b, z + f[2] * b, WU, WV, INK); m.node(x + f[3] * u + f[6] * v + f[0] * b, y + f[4] * u + f[7] * v + f[1] * b, z + f[5] * u + f[8] * v + f[2] * b, WU, WV, INK); } if (mouth <= 0) m.net(KIT, false, 2); else m.net(KIT, false, 2);
        skin(m, c + 1, true, 0.02f + 0.04f * r, 0, WHITE, salt);
    }
    // ------------------------------------------------------------------ the pull
    private static float SX, SY, SZ, EX, EY, EZ, OY, OZ;
    /** A needle's way from s to e, bowed {@code oy} up and {@code oz} to the right in the middle. */
    private static void way(float sx, float sy, float sz, float ex, float ey, float ez, float oy, float oz) { SX = sx; SY = sy; SZ = sz; EX = ex; EY = ey; EZ = ez; OY = oy; OZ = oz; }
    private static void on(float f) { float b = 4 * f * (1 - f); AX = mix(SX, EX, f); AY = mix(SY, EY, f) + OY * b; AZ = mix(SZ, EZ, f) + OZ * b; }
    private static void flies(MagicMesh m, float f, float L, float w, float roll) { on(f + 0.02f); float x = AX, y = AY, z = AZ; on(f - 0.02f); x -= AX; y -= AY; z -= AZ; on(f); dart(m, AX, AY, AZ, x, y, z, L, w, roll); }
    /** What is left on that way from a to b: a cord of the field, coiled {@code coil} round it, thinnest at the tail. */
    private static void wake(MagicMesh m, float a, float b, float w, float coil, float turns, float ph, int mat, int points) {
        if (b - a < 0.02f) return; n = 0; int c = m.some(points, points * 3 / 5); for (int i = 0; i <= c; i++) { float s = i / (float) c, f = mix(a, b, s), q = turns * TAU * f + ph; on(f); float k = coil * sin(PI * Math.min(1, s * 1.15f) * 0.87f + 0.1f); to(AX, AY + k * cos(q), AZ + k * sin(q), w * (0.10f + 0.90f * s)); } MAT = mat; rope(m, 3, ph * 4, 1, 1, WHITE, w > 0.03f); MAT = 0;
    }
    /** One line of force: out of the pole x y z along n, round and back into it, {@code L} wide, in the half plane {@code a}. */
    private static void loop(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float a, float L, float w, float ph, float drawn) {
        axes(nx, ny, nz); n = 0; int c = m.some(20, 12); float ca = cos(a), sa = sin(a); for (int i = 0; i <= c; i++) { float th = 0.18f + (PI - 0.36f) * drawn * i / c, s = sin(th), r = L * s * s, o = cos(th) * r, u = s * r; to(x + DX * o + (AAX * ca + BBX * sa) * u, y + DY * o + (AAY * ca + BBY * sa) * u, z + DZ * o + (AAZ * ca + BBZ * sa) * u, w * (0.55f + 0.45f * sin(i * 0.9f - ph))); } MAT = 1; rope(m, 2, ph, 1, 2, WHITE, w > 0.03f); MAT = 0;
    }
    /** Iron filings drawn from a ring of radius {@code R} into the place x y z. */
    private static void filings(MagicMesh m, float x, float y, float z, float R, float t, int many, float size, int salt) { for (int i = 0, k = m.some(many, many / 2); i < k; i++) { float q = (t * (0.05f + 0.03f * rnd(i, salt)) + rnd(i, salt + 1)) % 1, a = TAU * rnd(i, salt + 2) + q * 1.2f, r = R * (1 - q * q), h = R * 0.45f * rnd(i, salt + 3) * (1 - q), l = size * (0.5f + q), c = cos(a), s = sin(a); dash(m, x + c * r, y + h, z + s * r, -c * l, -h * 0.4f * l, -s * l, 0.10f * size, DEEP, i % 3 == 0 ? GOLD : JADE); } }
    private static void letter(MagicMesh m, int k, float x, float y, float z, float Xx, float Xz, float size) { if (size < 0.004f) return; for (int i = 0; i < 4; i++) if (i != k) LETTERS.bend(i, 0, -999, 0); place(m, LETTERS, x, y, z, Xx, 0, Xz, 0, 1, 0, size, WHITE); }
    /** Rings of the field that go out from a blow over the ground. */
    private static void shock(MagicMesh m, float x, float z, float R, float h, float tear, float ph, int salt) { if (tear >= 1) return; TEAR = tear; MAT = 1; crest(m, x, z, R, h, 9, 0.35f, ph, salt); TEAR = 0; MAT = 0; }

    // ------------------------------------------------------------------ the three spells of the wiki and the rose
    /** Useless North: a sphere of dark mana hangs over his shoulder, a long needle in it; the needle swings to the one he chose, the sphere opens, and it is loosed again and again. */
    private static void sphere(MagicMesh m, float t, float dur) {
        float in = ease(clamp(t / 5)), out = clamp((t - dur + 8) / 8), swing = smooth(clamp((t - 1) / 5)), a = 2.4f * (1 - swing) + 0.10f * sin(t * 1.4f) * (1 - out); boolean me = own(m, 0, 0);      // for his own eyes it hangs ahead to the right, not over his shoulder
        float x = me ? 3.0f : -0.35f, y = me ? 0.95f : 1.55f, z = me ? 2.5f : 1.15f, beat = (t - 6) / 3, kick = t > 6 && t < 20 ? (float) Math.exp(-((beat % 1) + 0) * 3) : 0, r = 0.62f * in * (1 + 0.10f * kick) * (1 - 0.75f * out);
        if (out < 1) { orb(m, x, y, z, cos(a), -0.12f, sin(a), r, smooth(clamp((t - 2) / 4)) * (1 - out), t, 3); float L = 1.55f * in * (1 - out), b = t > 6 ? 0.55f * (1 - kick) + 0.05f : 0.3f; dart(m, x + cos(a) * b, y - 0.05f, z + sin(a) * b, cos(a), -0.12f, sin(a), L, 0.13f, t * 0.12f); }
        gauge(m, x, y, z, cos(a) * 0.35f, 1, sin(a) * 0.35f, t * 0.05f, 0.98f * in, 0.15f, 0.07f, clamp(t / 5), t > dur - 14 ? t - dur + 14 : -1, 5); loop(m, x, y, z, cos(a), -0.12f, sin(a), 1.0f, 1.5f * in * (1 - out), 0.035f, t * 0.7f, 1); loop(m, x, y, z, cos(a), -0.12f, sin(a), 3.6f, 1.3f * in * (1 - out), 0.035f, t * 0.7f + 2, 1);
        if (kick > 0.4f) sparks(m, x + 0.7f, y - 0.1f, z, 1, 0, 0, (beat % 1) * 3, 6, 6, 0.10f, 0.7f, (int) beat);
        for (int i = 0; i < 5; i++) if (out > 0) { float e = (t - dur + 8), q = e / 8; dash(m, x + (rnd(i, 1) - 0.5f) * r, y - 0.03f * e * e, z + (rnd(i, 2) - 0.5f), 0, -0.25f * (1 - q), 0, 0.06f, INK, DEEP); }
    }
    /** The hunting needle of the three great spells: it never flies straight, it leans its way to the foe, twice as long as a man's arm, dark mana torn off behind it. */
    private static void hunt(MagicMesh m, int spell, float t, float dur, float len) {
        float fly = Math.min(9, 3 + len * 0.35f), f = clamp(t / fly), e = t - fly, side = ((int) (len * 37) % 3 - 1) * 0.9f + 0.25f; way(0, 0, 0, len, 0, 0, spell == ATLAS ? 0.35f * Math.min(4, len * 0.3f) : 0.10f * Math.min(4, len * 0.3f), side * Math.min(1.2f, len * 0.10f)); float gone = clamp((t - 1.5f) / (dur - 3)); gone *= gone;
        if (gone < 1) { wake(m, gone * f, f, 0.085f, 0.07f, len * 0.25f, -t * 0.5f, 0, 22); wake(m, mix(gone, 1, 0.15f) * f, f, 0.040f, 0.20f, len * 0.35f, t * 0.6f, 1, 26); }
        if (e < 0) { flies(m, f, 2.6f, 0.27f, t * 0.9f); on(f); if (f > 0.1f) for (int i = 0; i < 3; i++) { on(f - 0.05f * i - 0.05f); dash(m, AX, AY + 0.12f, AZ + (i - 1) * 0.15f, -0.5f, 0.10f, (i - 1) * 0.12f, 0.04f, JADE, PALE); } } else if (e < 5) { dart(m, len - 0.5f, 0, 0, 1, 0, -side * 0.3f, 2.2f * (1 - e / 5), 0.24f, 0.4f + 0.5f * sin(e * 3)); flash(m, len, 0, 0, 0.75f, e, WHITE, JADE, 3); sparks(m, len, 0, 0, -0.6f, 0.4f, 0, e, 7, 8, 0.16f, 0.9f, 4); }
        if (t < 3) { MAT = 1; bell(m, 0.15f, 0, 0, 1, 0, 0, 0.05f, 0.22f + 0.12f * t, 0.10f, 0, 1, 0, 8, 0.5f, 2); MAT = 0; }
    }
    /** The mark at the feet of a foe: a cut rose under them and teeth of dark mana that bend in and cannot let go. */
    private static void marked(MagicMesh m, float t, float dur, float r) {
        float k = clamp(r / 1.6f), in = ease(clamp(t / 4)), out = clamp((t - dur + 7) / 7), R = r * 0.92f; star(m, 0, G + 0.02f, 0, 0, 1, 0, 0.4f + 0.5f * (1 - in) + t * 0.01f, R * 0.9f, 0.16f * k, 0, Math.min(in, 1 - out), 2); gauge(m, 0, G + 0.10f, 0, 0, 1, 0, -t * 0.03f, R, R * 0.15f, 0.08f, clamp(t / 4), t > dur - 12 ? t - dur + 12 : -1, 4);
        for (int i = 0, c = 6; i < c; i++) { float a = TAU * i / c + 0.3f, q = ease(clamp((t - 2 - 0.4f * i) / 3)) * (1 - out), hit = 0.18f * sin(t * 2.1f + i) * (t > 8 && t < 24 ? 1 : 0), h = (0.75f + 0.45f * rnd(i, 3)) * k * q * (1 + hit), d = R * 0.86f; tooth(m, cos(a) * d, G - 0.05f, sin(a) * d, 0, 1, 0, h, 0.17f * k, -cos(a) * 0.42f * h, 0, -sin(a) * 0.42f * h, i); }
        filings(m, 0, G + 0.1f, 0, r * 1.7f * (1 - out), t, 14, 0.30f, 7); if (t < 3) rubble(m, 0, 0, t, 14, 6, R, 0.5f, 0.10f, 5);
    }
    /** Willful Compass: five upright dials stand guard in a ring round him, low enough to see over; every needle swings on its own until something comes. */
    private static void guard(MagicMesh m, float t, float dur) {
        float in = clamp(t / 10), end = t - dur + 16; boolean lo = m.detail() < 0.6f; for (int i = 0; i < 5; i++) { float a = 0.63f + TAU * i / 5 + t * 0.012f, k = ease(clamp(in * 2 - i * 0.2f)), R = 2.15f, x = cos(a) * R, z = sin(a) * R, y = mix(G + 0.1f, -0.42f + 0.06f * sin(t * 0.13f + i * 2), k), at = 1.57f + 1.1f * sin(t * 0.17f + i * 1.7f) * (float) Math.exp(-0.02f * (t % 60)); if (k <= 0) continue;
            if (end < 0) { if (i % 2 == 0 && !lo) dial(m, x, y, z, cos(a), 0.12f, sin(a), 0, at, 0.40f, k, -1, i); else { place(m, MINI, x, y, z, 0, 1, 0, cos(a), 0, sin(a), 0.043f * k, WHITE); } } else gauge(m, x, y, z, cos(a), 0.12f, sin(a), 0, 0.40f, 0.12f, 0.07f, 1, end, i); }
        if (end >= 9) return; float q = end > 0 ? 1 - end / 9 : 1; n = 0; int c = m.some(40, 24); for (int i = 0; i <= c; i++) { float a = TAU * (i % c) / c; to(cos(a) * 2.15f, G + 0.12f + 0.07f * sin(a * 5 + t * 0.2f), sin(a) * 2.15f, 0.055f * q * Math.min(1, in * 2) * (0.6f + 0.4f * sin(a * 3 - t * 0.3f))); } MAT = 1; rope(m, 2, t, 1, 3, WHITE, true); MAT = 0;
        for (int i = 0; i < m.some(8, 4); i++) { float a = TAU * i / 8 + t * 0.012f; tooth(m, cos(a) * 2.15f, G - 0.04f, sin(a) * 2.15f, 0, 1, 0, (0.28f + 0.10f * sin(t * 0.2f + i * 2)) * q * in, 0.10f, cos(a) * 0.12f, 0, sin(a) * 0.12f, i); }
    }
    /** Where a shot is bent: a great dial stands in its way, its needle is wrenched round, and the field swings with it like a door. */
    private static void turned(MagicMesh m, float t, float dur, float p) {
        float in = ease(clamp(t / 1.8f)), a = mix(3.0f, 0.15f, ease(clamp((t - 1) / 3))), R = 1.15f * Math.max(0.8f, Math.min(1.4f, p)); dial(m, 0, 0, 0, 0.35f, 0.10f, 1, 0, a, R * in, 1, t > dur - 8 ? t - dur + 8 : -1, 2); axes(0.35f, 0.10f, 1); float ax = AAX, ay = AAY, az = AAZ, bx = BBX, by = BBY, bz = BBZ, gone = clamp((t - 4) / 7);
        if (t > 1 && gone < 1) for (int k = 0; k < 3; k++) { n = 0; int c = m.some(16, 9); for (int i = 0; i <= c; i++) { float s = i / (float) c, w = mix(3.0f, a, s * (1 - gone) + gone), r = R * (1.12f + 0.22f * k); to((ax * cos(w) + bx * sin(w)) * r, (ay * cos(w) + by * sin(w)) * r, (az * cos(w) + bz * sin(w)) * r + 0.1f, (0.10f - 0.02f * k) * R * (0.1f + 0.9f * s) * (1 - gone)); } MAT = k == 1 ? 0 : 1; rope(m, 3, t, 1, k, WHITE, true); } MAT = 0;
        flash(m, ax * R, ay * R + 0.1f, az * R, 0.8f * R, t - 2.5f, WHITE, GOLD, 5); sparks(m, ax * R, 0, az * R, ax, 0.4f, az, t - 2.5f, 9, 12, 0.20f, 1, 6);
    }
    /** Another Atlas: a dial as wide as a house stands in the sky over the foe. It spins, and whatever is under it is pulled apart: dark threads and splinters of turf rise into it. */
    private static void atlas(MagicMesh m, float t, float dur, float r) {
        float in = clamp(t / 12), out = t - dur + 18, H = G + 4.6f - 0.5f * ease(clamp((t - 6) / 10)), spin = t < 10 ? 0.02f * t * t : 2 + 0.42f * (t - 10), q = out > 0 ? Math.max(0, 1 - out / 8) : 1; float beat = (t % 30) / 30, R = r * 1.05f;
        dial(m, 0, H, 0, -0.45f, -1, 0, spin * 0.10f, -spin, R, in, out > 0 ? out : -1, 3); if (out < 0) gauge(m, 0, H + 0.12f, 0, -0.45f, -1, 0, -spin * 0.16f, R * 1.38f, R * 0.13f, R * 0.09f, clamp(in * 1.4f - 0.4f), -1, 5); else gauge(m, 0, H + 0.12f, 0, -0.45f, -1, 0, -spin * 0.16f, R * 1.38f, R * 0.13f, R * 0.09f, 1, out, 5);
        if (t > 7 && q > 0) for (int k = 0; k < m.some(5, 3); k++) { n = 0; int c = m.some(14, 8); for (int i = 0; i <= c; i++) { float s = i / (float) c, a = TAU * k / 5 + spin * 0.25f + s * 2.2f, d = R * mix(1.05f, 0.45f, s) ; to(cos(a) * d, mix(G, H - 0.25f, s), sin(a) * d, 0.055f * q * sin(PI * clamp(s * 0.94f + 0.03f)) * (0.6f + 0.4f * sin(s * 12 - t * 0.6f))); } MAT = k % 2; rope(m, 2, t, 1, k, WHITE, true); } MAT = 0;
        for (int i = 0; i < m.some(12, 6) && q > 0 && t > 6; i++) { float u = (t * 0.025f + rnd(i, 4)) % 1, a = TAU * rnd(i, 5) + u * 5, d = R * mix(1.1f, 0.4f, u), s = 0.13f * (1 - u) * q; clod(m, cos(a) * d, mix(G, H - 0.3f, u * u), sin(a) * d, t * 0.2f + i, s, i % 3 == 0 ? OWN : EARTH); }
        if (q > 0) { star(m, 0, G + 0.02f, 0, 0, 1, 0, -spin * 0.05f, R * 0.55f, 0.10f, 0, in * q, 6); shock(m, 0, 0, R * (1.4f - 1.2f * beat), 0.22f * sin(PI * beat) * q, 0, t, 3); }
    }
    /** ... and the small compass in front of him, low at his left hand, that turns as the great one does. */
    private static void little(MagicMesh m, float t, float dur) {
        float in = ease(clamp(t / 6)), out = clamp((t - dur + 8) / 8), spin = t < 10 ? 0.02f * t * t : 2 + 0.42f * (t - 10), x = 1.05f, y = 0.0f + 0.03f * sin(t * 0.15f), z = -0.48f, k = in * (1 - out); if (k <= 0.01f) return;
        MINI.bend(1, 0, spin * 57, 0); place(m, MINI, x, y, z, 0, 0, 1, -0.45f, 0.89f, 0, 0.045f * k, WHITE); for (int i = 0; i < 2; i++) loop(m, x, y, z, -0.45f, 0.89f, 0, spin * 0.3f + PI * i, 0.75f * k, 0.022f, t * 0.6f, 1);
        gauge(m, x, y - 0.05f, z, -0.45f, 0.89f, 0, -spin * 0.2f, 0.52f * k, 0.07f, 0.035f, in, -1, 2);
    }
    /** Compass Rose: the rose itself comes out of the ground, eight cut points as long as a cart, opens like a flower and stands its tips up: every one of them is a needle about to go. */
    private static void rose(MagicMesh m, float t, float dur, float r) {
        float open = clamp(t / 6), up = ease(clamp((t - 5) / 4)) * (1 - smooth(clamp((t - 20) / 8))), out = clamp((t - dur + 9) / 9), turn = 0.5f * (1 - ease(clamp(t / 7))); star(m, 0, G + 0.03f - 0.5f * out, 0, 0, 1, 0, turn, r * 0.95f, 0.34f, r * 0.30f * up, 1 - 0.9f * smooth(out) - (1 - open), 3);
        gauge(m, 0, G + 0.14f, 0, 0, 1, 0, -turn * 2, r * 0.62f, r * 0.07f, 0.14f, clamp((t - 1) / 5), t > dur - 14 ? t - dur + 14 : -1, 7);
        for (int i = 0; i < 8; i++) { float a = turn + TAU * i / 8 + PI / 8, k = ease(clamp((t - 2 - 0.3f * i) / 3)) * (1 - out), d = r * 0.70f; tooth(m, cos(a) * d, G - 0.05f, sin(a) * d, 0, 1, 0, (0.7f + 0.5f * rnd(i, 3)) * k * (1 + 0.12f * sin(t + i * 2)), 0.22f, cos(a) * 0.35f, 0, sin(a) * 0.35f, i); }
        for (int i = 0; i < 4; i++) { float a = turn + TAU * i / 4, k = ease(clamp((t - 6 - i) / 3)) * (1 - out), d = r * 1.06f, h = 0.4f + r * 0.30f * up; letter(m, i, cos(a) * d, G + h + 0.1f, sin(a) * d, -sin(a), cos(a), 0.055f * k); }
        shock(m, 0, 0, r * 1.25f * ease(clamp((t - 4) / 7)), 0.55f * (1 - clamp((t - 4) / 12)) * clamp(t - 4), clamp((t - 9) / 6), t, 5); scar(m, 0, 0, r * 1.1f, t - 1, 1 - out, 8, 5); rubble(m, 0, 0, t - 1, 20, 12, r, 1.1f, 0.16f, 6); ringDust(m, 0, 0, r * 0.8f, t - 4, 14, 8, 3);
    }

    // ------------------------------------------------------------------ the simple pages
    /** Needle Flick: a small lid snaps open at the hand and one needle springs out of it, spinning; it leaves the marks of a ruler in the air. */
    private static void flick(MagicMesh m, float t, float dur, float len) {
        float f = clamp(t * 1.6f / len), gone = clamp((t - 3) / Math.max(4, len / 1.6f)); way(HX, HY, HZ, len, 0, 0, 0.05f, 0.05f); float k = ease(clamp(t / 1.2f)) * (1 - smooth(clamp((t - 8) / 4))); if (k > 0) { MINI.bend(1, 0, t * 70, 0); place(m, MINI, HX + 0.10f, HY + 0.02f, HZ + 0.12f, 0, 0, 1, 0.5f, 0.86f, 0, 0.020f * k, WHITE); }
        if (f < 1) flies(m, f, 1.7f, 0.20f, t * 1.8f); if (gone < 1) wake(m, gone * f, f, 0.065f, 0.09f, len * 0.3f, -t * 0.9f, 1, 24);
        for (int i = 1; i < len / 1.6f; i++) { float e = t - i; if (e < 0 || e > 9) continue; on(i * 1.6f / len); float s = (i % 4 == 0 ? 0.30f : 0.15f) * (1 - e / 9), y = AY - 0.012f * e * e; dash(m, AX, y - s, AZ + 0.12f, 0, s * 2, 0, 0.030f, BRASS, i % 4 == 0 ? WHITE : GOLD); }
        if (t < 3) sparks(m, HX, HY, HZ, 1, 0.2f, 0, t, 5, 5, 0.08f, 0.5f, 3);
    }
    private static void stuck(MagicMesh m, float t, float dur, float p) {
        float in = ease(clamp(t / 2)), out = clamp((t - dur + 7) / 7), q = 0.30f * sin(t * 2.4f) * (float) Math.exp(-0.22f * t), d = 0.045f * Math.max(0, t - dur + 7) * Math.max(0, t - dur + 7); star(m, -0.42f, 0.05f, 0, -1, 0.1f, 0, t * 0.05f, 0.95f * p, 0.16f, 0.2f * p, Math.min(in, 1 - out), 2); dart(m, -0.75f, 0.10f - d, 0, 1, -0.15f + q, q * 0.6f, 1.7f * (1 - out * 0.6f), 0.19f, t * 0.1f);
        for (int i = 0; i < 2; i++) loop(m, -0.42f, 0.05f, 0, -1, 0.1f, 0, PI * i + 0.7f, 1.3f * p * in * (1 - out), 0.035f, t, 1); flash(m, -0.5f, 0.05f, 0, 0.9f * p, t, WHITE, GOLD, 3); sparks(m, -0.5f, 0.05f, 0, -0.8f, 0.4f, 0, t, 9, 10, 0.18f, 0.9f, 4);
    }
    /** Bearing Step: a pair of brass dividers strides over the ground ahead of him, twice, and lays a rule along the way; the field pulls him after it. */
    private static void step(MagicMesh m, float t, float dur, float len) {
        G = -1.0f; float f = ease(clamp(t / 5)), gone = clamp((t - 6) / (dur - 7)); int c = m.some(20, 12); n = 0; if (gone < 1) { for (int i = 0; i <= c; i++) { float x = len * mix(gone * f, f, i / (float) c), a = x / 4 % 2, u = (129 + 254 * (a > 1 ? 2 - a : a)) / 512; for (int q = 0; q < 4; q++) m.node(x, G + (q == 0 || q == 3 ? -0.02f : 0.06f), (q < 2 ? -1 : 1) * 0.24f, u, (q == 0 ? 104.5f : q == 1 ? 106 : q == 2 ? 134 : 135.5f) / 512, shade(WHITE, 0.95f)); } m.net(KIT, false, 4); }
        float s = clamp(t / 6) * 2, w = s % 1, wide = 22 + 26 * abs(cos(w * PI)), x = len * (0.12f + 0.78f * clamp(t / 6)), h = 0.35f * sin(w * PI), out = clamp((t - 9) / (dur - 9)); if (out < 1) { LEGS.bend(1, 0, 0, -wide); LEGS.bend(2, 0, 0, wide); place(m, LEGS, x, G + h - 0.25f - 1.2f * out * out, 1.45f, 1, 0, 0, 0, cos(out * 1.2f), -sin(out * 1.2f), 0.085f, WHITE); }
        for (int k = 0; k < 4; k++) { float a = TAU * k / 4 + 0.6f, r = 0.95f; way(-0.3f, 0, 0, len, 0, 0, 0.1f, 0); SY = EY = -0.55f + cos(a) * r * 0.35f; SZ = EZ = sin(a) * r; if (gone < 0.9f) wake(m, clamp(gone * 1.1f) * f, f, 0.035f, 0.12f, 1.2f, t * 0.4f + k, k % 2, 16); }
        star(m, len, G + 0.05f, 0, 0, 1, 0, 0, 0.95f, 0.14f, 0, Math.min(clamp((t - 3.5f) / 2), 1 - clamp((t - dur + 3) / 3)), 4); if (t < 5) for (int i = 0; i < 4; i++) dust(m, -0.2f - 0.2f * i, G + 0.2f, (i - 1.5f) * 0.3f, 0.25f + 0.05f * t, i, 0.5f * (1 - t / 5));
        rubble(m, 0, 0, t, dur, 5, 0.8f, 0.5f, 0.10f, 5);
    }
    /** Magnet Draw: a horseshoe magnet as big as an anvil hangs before his hand; its lines close round the foe like the bars of a basket, and everything of iron comes with them. */
    private static void draw(MagicMesh m, float t, float dur, float len) {
        float in = ease(clamp(t / 2.5f)), out = clamp((t - dur + 5) / 5), pull = smooth(clamp((t - 3) / 6)), hum = 0.02f * sin(t * 3.1f) * (1 - out), x = 1.35f, y = -0.62f, z = 0.70f, k = in * (1 - out); if (k > 0.02f) aim(m, MAGNET, x + 0.25f * (1 - pull) - 0.15f * pull, y + hum, z, len, 0.4f, -0.7f, 0, 0.040f * k, WHITE);
        float ex = len - 0.8f * pull * Math.min(2, len * 0.2f); for (int s = 0; s < 4; s++) { float side = s % 2 * 2 - 1, up = s < 2 ? 1 : -0.6f; way(x + 0.3f, y, z + side * 0.28f, ex, 0.1f + up * 0.35f, side * 0.5f, up * (0.6f + 0.07f * len), side * (0.9f + 0.06f * len)); float a = 0, b = ease(clamp((t - 1) / 3)); if (out > 0) b = 1 - out; if (b > 0.05f) wake(m, a, b, 0.075f, 0.05f, 2, -t * 0.8f, s < 2 ? 1 : 0, 20); }
        for (int i = 0; i < m.some(12, 6); i++) { float q = (t * 0.09f + rnd(i, 3)) % 1, r = 1 - q; if (t < 3 || out > 0.6f) break; int s = i % 4; float side = s % 2 * 2 - 1, up = s < 2 ? 1 : -0.6f; way(x + 0.3f, y, z + side * 0.28f, ex, 0.1f + up * 0.35f, side * 0.5f, up * (0.6f + 0.07f * len), side * (0.9f + 0.06f * len)); on(r); if (i % 3 == 0) { COGS.bend(i % 2, 0, -999, 0); aim(m, COGS, AX, AY, AZ, -1, sin(t * 0.3f + i), cos(t * 0.4f + i), t * 0.3f, 0.028f, WHITE); } else dash(m, AX, AY, AZ, -0.35f, 0.05f, 0, 0.035f, BRASS, i % 2 == 0 ? GOLD : PALE); }
        if (t > 3) { axes(1, 0, 0); for (int i = 0; i < 2; i++) { TEAR = out; hoop(m, ex + 0.25f - 0.5f * i, -0.25f + 0.45f * i, 0, 1, 0.3f - 0.6f * i, 0.2f, 0.85f - 0.12f * i, 0.08f, 4, t * 1.2f + i, 0.07f); } TEAR = 0; for (int i = 0; i < 5; i++) { float s = ex + 0.5f + 0.35f * i * pull; if (out < 1) dust(m, s, G + 0.15f, (rnd(i, 3) - 0.5f) * 0.8f, 0.22f + 0.08f * i, i, 0.45f * pull * (1 - out)); } scar(m, ex + 0.6f * pull, 0, 0.9f, t - 4, 1 - out, 4, 6); }
    }
    /** True Heading: a dial opens under his feet and settles; the long needle keeps to true north, the way he looks, for as long as it carries him. */
    private static void heading(MagicMesh m, float t, float dur) {
        float in = clamp(t / 6), rest = smooth(clamp((t - 16) / 10)), end = t - dur + 14, R = mix(1.35f, 0.80f, rest), a = t < 14 ? 5.2f * (1 - ease(t / 12)) + 0.5f * sin(t * 1.1f) * (1 - t / 14) : 0.05f * sin(t * 0.23f); boolean lo = rest > 0.95f;
        if (end < 8) dial(m, 0, G + 0.12f, 0, 0, 1, 0, 0, HEADS + a, R, in, end > 0 ? end : -1, 4); else gauge(m, 0, G + 0.12f, 0, 0, 1, 0, 0, R, R * 0.2f, R * 0.13f, 1, end, 4);
        float q = 1 - clamp(end / 8); if (t > 8 && q > 0) for (int i = 0; i < 3; i++) { float u = (t * 0.05f + i / 3f) % 1, x = R + 0.25f + 1.1f * u, w = 0.30f * sin(PI * u) * q; for (int s = -1; s <= 1; s += 2) dash(m, x - 0.32f, G + 0.05f, s * w * 1.6f, 0.45f, 0, -s * w * 1.6f, 0.10f * sin(PI * u) * q, DEEP, PALE); }
        for (int i = 0; i < 4 && q > 0; i++) { float b = TAU * i / 4 + PI / 4; tooth(m, cos(b) * R * 1.04f, G - 0.04f, sin(b) * R * 1.04f, 0, 1, 0, (0.55f * (1 - rest) + 0.20f) * in * q, 0.10f, 0.25f, 0, 0, i); }
        if (t < 24) { float k = 1 - clamp((t - 17) / 6); for (int i = 0; i < 2; i++) loop(m, 0, G + 0.3f, 0, 1, 0, 0, 0.55f + 2.1f * i, 2.2f * ease(clamp((t - 3) / 6)) * k, 0.05f, t * 0.8f, 1); place(m, STAR, 1.35f, 1.35f + 0.05f * sin(t * 0.3f), 0, 0, 0, -1, 0, 1, 0, 0.030f * ease(clamp((t - 6) / 4)) * k, WHITE); shock(m, 0, 0, 0.6f + 0.22f * t, 0.30f * (1 - t / 24), clamp((t - 8) / 8), t, 3); }
    }
    private static final float HEADS = 1.5708f;
    /** Lodestone Snare: a heavy needle drops out of the air through the foe's shadow into a lodestone, and the field shuts over them in a cage of lines. */
    private static void snare(MagicMesh m, float t, float dur, float len) {
        float x = len, fall = clamp(t / 3), land = t - 3, out = clamp((t - dur + 9) / 9), g0 = G; if (t < 3) { way(HX, HY, HZ, x, 0.4f, 0, Math.min(4, 1.5f + 0.2f * len), 0); flies(m, fall, 1.7f, 0.18f, t); wake(m, clamp(fall - 0.5f), fall, 0.06f, 0.1f, 2, t, 1, 18); return; }
        float in = ease(clamp(land / 4)), shake = 0.10f * sin(land * 2.6f) * (float) Math.exp(-0.25f * land); place(m, LODE, x, g0 - 0.62f + 0.55f * in - 0.8f * out, 0.95f, 0, 0, 1, 0, 1, 0, 0.062f * (1 - 0.3f * out), WHITE); dart(m, x, g0 + 0.95f - 0.2f * in - 1.6f * out, 0.95f, shake, -1, shake, 1.9f, 0.18f, 0.5f);
        for (int i = 0; i < m.some(6, 4); i++) { float a = TAU * i / 6 + 0.02f * t; float k = ease(clamp((land - 1 - 0.5f * i) / 4)); if (k <= 0) continue; TEAR = 0; loop(m, x, -0.55f, 0, 0, 1, 0, a, 1.55f * (1 + 0.03f * sin(t * 0.5f + i)), 0.062f * (1 - out), t * 0.5f + i, k * (1 - 0.5f * out)); }
        for (int i = 0; i < 7; i++) { float a = TAU * i / 7 + 0.4f, k = ease(clamp((land - 0.3f * i) / 3)) * (1 - out), d = 1.0f, h = (0.55f + 0.5f * rnd(i, 2)) * k; tooth(m, x + cos(a) * d, g0 - 0.05f, sin(a) * d, 0, 1, 0, h, 0.17f, -cos(a) * 0.5f * h, 0, -sin(a) * 0.5f * h, i); }
        filings(m, x, g0 + 0.1f, 0, 2.3f * (1 - out), t, 12, 0.32f, 5); flash(m, x, g0 + 0.2f, 0.6f, 1.1f, land, WHITE, GOLD, 3); sparks(m, x, g0 + 0.2f, 0.8f, 0, 0.9f, 0, land, 12, 12, 0.20f, 1, 4); rubble(m, x, 0.4f, land, 22, 9, 1.4f, 0.9f, 0.14f, 6); scar(m, x, 0.5f, 1.8f, land, 1 - out, 7, 4); ringDust(m, x, 0.4f, 1.1f, land, 10, 6, 5);
    }
    /** Cardinal Volley: north above him, south at his feet, west and east at his hands: four needles spring from four letters and close on the foe in four bows. */
    private static void volley(MagicMesh m, float t, float dur, float len) {
        float f = clamp((t - 2) / Math.max(5, len / 1.9f)), gone = clamp((t - 4) / (dur - 5)); for (int i = 0; i < 4; i++) { float sy = i == 0 ? 1.25f : i == 2 ? -1.15f : 0.05f, sz = i == 1 ? 1.45f : i == 3 ? -1.45f : 0, k = ease(clamp(t / 1.6f)) * (1 - clamp((t - 8) / 5)); if (k > 0) letter(m, i, 0.95f, sy - 0.28f * k, sz, 0, 1, 0.040f * k);
            way(1.1f, sy, sz, len, 0, 0, sy * 1.15f, sz * 1.15f); float q = clamp(f - 0.02f * i), a = Math.min(q, gone * 1.05f); if (q > 0 && q < 1) flies(m, q, 2.1f, 0.22f, t * 0.8f + i); if (q > a) { wake(m, a, q, 0.070f, 0.05f, 2, t, i % 2, 18); wake(m, mix(a, q, 0.3f), q, 0.028f, 0.16f, 4, -t * 0.8f, 1 - i % 2, 18); } }
        if (t < 4) flash(m, 0.95f, 0.05f, 0, 0.22f, t - 1.6f, WHITE, JADE, 3);
    }
    private static void crossed(MagicMesh m, float t, float dur, float p) {
        float in = clamp(t / 3), out = clamp((t - dur + 7) / 7), k = Math.min(p, 1.6f); for (int i = 0; i < 4; i++) { float a = TAU * i / 4 + PI / 4, e = ease(clamp((t - i * 0.7f) / 1.5f)), d = 0.9f * (1 - e) + 0.35f; dart(m, -cos(a) * d * 0.3f - 0.3f, sin(a) * d, cos(a) * d, 0.5f, -sin(a), -cos(a), 1.35f * e * (1 - out), 0.13f, 0.4f); }
        star(m, -0.35f, 0, 0, -1, 0, 0, 0.785f, 1.05f * k, 0.18f, 0.35f * k, Math.min(in, 1 - out), 3); gauge(m, -0.30f, 0, 0, -1, 0, 0, t * 0.05f, 1.15f * k, 0.17f, 0.09f, in, t > 5 ? t - 5 : -1, 3); MAT = 1; TEAR = clamp((t - 4) / 7); if (TEAR < 1) bell(m, -0.4f, 0, 0, -1, 0, 0, 0.3f * k, k * (0.6f + 0.9f * ease(t / 6)), 0.25f, 0.05f, 2, t, 0, 0, 5); TEAR = 0; MAT = 0;
        flash(m, -0.4f, 0, 0, 1.2f * k, t, WHITE, JADE, 3); sparks(m, -0.4f, 0, 0, -0.7f, 0.4f, 0, t, 10, 14, 0.20f, 1, 5);
    }
    /** Declination Wave: the ground in front of him bristles: rank after rank of dark teeth stands up, all bent off the true line to the right, and the lines of force comb over them. */
    private static void wave(MagicMesh m, float t, float dur, float p) {
        float L = 4 * p, run = ease(clamp(t / (dur * 0.55f))), out = clamp((t - dur + 5) / 5); int ranks = 5; for (int k = 0; k < ranks; k++) { float q = (k + 0.7f) / ranks, d = L * q, e = t - dur * 0.45f * q; if (e < 0) continue; int c = m.some(4 + k, 2 + k / 2); float up = ease(clamp(e / 2)) * (1 - smooth(clamp((e - 6) / 5))); for (int i = 0; i < c; i++) { float a = ((i + 0.5f) / c - 0.5f) * 1.9f + 0.10f * (rnd(i, k) - 0.5f), x = cos(a) * d + 0.5f, z = sin(a) * d, h = (0.65f + 0.95f * q) * (0.7f + 0.6f * rnd(i, k + 3)) * up; tooth(m, x, G - 0.05f, z, cos(a) * 0.35f, 1, sin(a) * 0.35f, h, 0.16f + 0.13f * q, cos(a) * 0.35f * h, 0, 0.75f * h, i + k * 7); } }
        for (int k = 0; k < m.some(7, 4); k++) { float a = (k / 6f - 0.5f) * 1.9f; way(1.6f, -1.0f, 0.1f, cos(a) * L * 1.1f, -0.85f + 0.3f * (k % 2), sin(a) * L * 1.1f + 1.6f, 0.25f + 0.10f * (k % 3), -1.1f); float b = run, c = clamp((t - 4) / (dur - 4)); if (b > c) wake(m, c * b, b, 0.045f, 0.05f, 1.5f, t * 0.6f + k, 1, 18); }
        for (int i = 0; i < 6; i++) { float a = ((i + 0.5f) / 6 - 0.5f) * 1.7f, d = L * run * (0.7f + 0.3f * rnd(i, 4)); COGS.bend(i % 2, 0, -999, 0); if (out < 1) place(m, COGS, cos(a) * d + 0.4f, G + 0.5f + 1.2f * run * (1 - run) * 4 * rnd(i, 5) - out * 0.5f, sin(a) * d + 1.2f * run * run, cos(t * 0.5f + i), sin(t * 0.5f + i), 0, -sin(t * 0.5f + i), cos(t * 0.5f + i), 0, 0.034f * (1 - out), WHITE); }
        for (int i = 0; i < m.some(8, 4); i++) { float a = ((i + 0.5f) / 8 - 0.5f) * 1.9f, d = L * run; dust(m, cos(a) * d + 0.5f, G + 0.2f, sin(a) * d, 0.4f + 0.05f * t, i, 0.5f * (1 - t / dur)); } scar(m, 1.2f, 0, 1.5f, t, 1 - out, 5, 3);
    }
    /** Dead Reckoning: the course is plotted first, stroke after stroke over the ground to a red cross; then the needle comes and goes through all of it. */
    private static void reckon(MagicMesh m, float t, float dur, float len) {
        float plot = clamp(t / 3), f = clamp((t - 2.5f) / 5), out = clamp((t - 9) / (dur - 9)); int c = (int) (len / 1.1f); for (int i = 1; i < c; i++) { float q = i / (float) c, x = len * q; if (q > plot || i % 5 == 0) continue; float s = ease(clamp((plot - q) * 12)) * (1 - clamp((out - q * 0.6f) * 3)), lift = f > q ? 0.06f + 0.5f * clamp((f - q) * 5) * (1 - out) : 0.04f, turn = f > q ? (f - q) * 7 * (i % 2 * 2 - 1) : 0; if (s > 0) block(m, x, G + lift, 0, cos(turn), 0, sin(turn), 0, 1, 0, 0.34f * s, 0.045f, 0.10f * s, OWN, OWN, WHITE); }
        if (plot > 0.95f) { float s = ease(clamp((t - 2.6f) / 1.5f)) * (1 - out); for (int k = -1; k <= 1; k += 2) dart(m, len - 0.1f, G + 0.10f, 0, 1, 0, k, 1.8f * s, 0.15f, 0); PIN.rest(); place(m, PIN, len - 0.1f, G + 0.05f + 2.0f * (1 - clamp((t - 2) / 1.5f)), 0.9f, 1, 0, 0, 0, 1, 0, 0.050f * s, WHITE); }
        float k = ease(clamp(t / 2)) * (1 - clamp((t - 11) / 4)); if (k > 0) { place(m, MAP, 1.15f, -0.95f, -0.75f, 0, 0, 1, -0.55f, 0.83f, 0, 0.024f * k, WHITE); }
        way(HX, HY, HZ, len, -0.35f, 0, 0, 0); if (t > 2.5f) { float a = clamp((t - 6) / (dur - 7)); if (f < 1 || out < 0.3f) flies(m, Math.min(f, 0.985f), 2.6f * (1 - clamp(out * 3)), 0.22f, t * 0.7f); if (a < 1) { wake(m, a * f, f, 0.11f, 0.04f, 1, t, 0, 22); wake(m, mix(a, 1, 0.1f) * f, f, 0.045f, 0.30f, len * 0.22f, -t * 0.7f, 1, 34); }
            for (int i = 0; i < 6; i++) { float q = (i + 0.5f) / 6, e = (f - q) * 8; if (e > 0 && e < 4) dust(m, len * q, G + 0.2f, (i % 2 - 0.5f) * 0.8f, 0.3f + 0.12f * e, i, 0.5f * (1 - e / 4)); } }
        if (f >= 1) { flash(m, len, -0.35f, 0, 1.0f, t - 7.5f, WHITE, RED, 4); sparks(m, len, -0.35f, 0, -0.5f, 0.6f, 0, t - 7.5f, 9, 12, 0.22f, 1, 3); }
    }
    /** Safe Bearing: a wide ring is laid round them, needles stand up out of it like signposts and lean in: this way home. Grains of gold rise off the star in the middle. */
    private static void safe(MagicMesh m, float t, float dur, float r) {
        float in = clamp(t / 9), end = t - dur + 14, q = 1 - clamp(end / 9), H = G + 3.3f; gauge(m, 0, G + 0.10f, 0, 0, 1, 0, t * 0.008f, r, 0.42f, 0.12f, in, end > 0 ? end : -1, 3); star(m, 0, G + 0.03f, 0, 0, 1, 0, 0, 1.5f, 0.12f, 0, Math.min(clamp((t - 3) / 5), q), 5);
        for (int i = 0; i < 8; i++) { float a = TAU * i / 8 + 0.2f, k = ease(clamp((t - 2 - 0.7f * i) / 4)) * q, c = cos(a), s = sin(a), d = r - 0.2f, bob = 0.05f * sin(t * 0.25f + i); if (k > 0) dart(m, c * d, G + 0.2f + 0.95f * k + bob, s * d, -c * 0.45f, 1 - 0.55f, -s * 0.45f, 1.5f * k, 0.15f, 0.8f); }
        place(m, STAR, 0, H + 0.08f * sin(t * 0.2f) - 1.2f * (1 - ease(clamp(t / 7))), 0, cos(t * 0.06f), 0, sin(t * 0.06f), 0, 1, 0, 0.050f * ease(clamp((t - 1) / 5)) * q, WHITE);
        for (int k = 0; k < m.some(8, 4); k++) { float a = TAU * k / 8 + 0.2f, b = ease(clamp((t - 6 - 0.4f * k) / 6)); if (q <= 0 || b <= 0) continue; way(0, H, 0, 0, 0, 0, 0, 0); n = 0; int c = m.some(14, 8); for (int i = 0; i <= c; i++) { float f = b * i / c, d = r * f; to(cos(a) * d, mix(H, G + 1.4f, f * f) + 0.35f * sin(f * PI), sin(a) * d, 0.050f * q * (0.55f + 0.45f * sin(f * 14 - t * 0.6f))); } MAT = 1; rope(m, 2, t, 1, k, WHITE, true); } MAT = 0;
        for (int i = 0; i < m.some(20, 10) && q > 0; i++) { float u = (t * 0.03f + rnd(i, 2)) % 1, a = TAU * rnd(i, 3) + u, d = r * (0.25f + 0.7f * rnd(i, 4)), s = 0.16f * sin(PI * u) * q; if (own(m, cos(a) * d, sin(a) * d)) continue; dash(m, cos(a) * d, G + 0.2f + 2.2f * u, sin(a) * d, 0, s * 1.8f, 0, 0.35f * s, GOLD, i % 3 == 0 ? PALE : HOT); }
        shock(m, 0, 0, r * ease(clamp((t - 4) / 9)), 0.30f * (1 - clamp((t - 4) / 14)) * clamp(t - 4), clamp((t - 11) / 6), t, 4);
    }
    /** Magnetic Storm: no needle knows its north any more. A shoal of them whirls in two streams round a pillar of dark mana whose teeth point wherever the pull is just now. */
    private static void storm(MagicMesh m, float t, float dur, float r) {
        float in = ease(clamp(t / 7)), out = clamp((t - dur + 9) / 9), k = in * (1 - out), sp = 0.15f * t + 0.8f; int rows = m.some(8, 5), c = m.some(14, 8); for (int j = 0; j < rows; j++) { float q = 1 - j / (rows - 1f), y = G + 3.7f * k * q; for (int i = 0; i <= c; i++) { int b = i % c; float a = TAU * b / c + q * 2.2f - sp * 2, R = (0.16f + 1.05f * (1 - q) * (1 - q) * (1 - q) + 0.12f * q) * (0.6f + 0.4f * k) * (b % 2 == 0 ? 1 + 1.5f * (0.4f + 0.6f * rnd(b + j * 13, 3)) * (0.7f + 0.3f * sin(t * 0.8f + b + j)) : 0.60f); put(cos(a) * R + 0.35f * sin(q * 4 - t * 0.2f) * q, y, sin(a) * R + 0.35f * cos(q * 4 - t * 0.2f) * q); } } TEAR = out; MAT = 0; if (k > 0.02f) skin(m, c + 1, true, 0.04f, 0.04f, WHITE, 3); TEAR = 0;
        for (int i = 0, z = m.some(20, 10); i < z; i++) { boolean a0 = i % 2 == 0; float a = TAU * i / z + (a0 ? sp * 1.6f : -sp * 1.1f), d = r * (a0 ? 0.62f : 0.92f) * (0.85f + 0.15f * sin(t * 0.3f + i)) * (0.3f + 0.7f * in), y = G + (a0 ? 1.7f : 0.75f) + 0.65f * sin(a * 2 + i) * (a0 ? 1 : 0.6f), w = clamp(k * 2 - rnd(i, 4)), s = a0 ? 1 : -1; if (w <= 0) continue; y = mix(G, y, 1 - out); dart(m, cos(a) * d, y, sin(a) * d, -sin(a) * s - cos(a) * 0.25f, 0.3f * cos(a * 2 + i), cos(a) * s - sin(a) * 0.25f, 1.15f * w, 0.12f, t * 0.4f + i); }
        for (int q = 0; q < 3; q++) { n = 0; int e = m.some(18, 10); float s = q % 2 == 0 ? 1 : -1, a0 = TAU * q / 3 + s * sp * 1.6f, d = r * (q == 1 ? 0.92f : 0.66f), y0 = q == 1 ? 0.7f : 1.7f; for (int i = 0; i <= e; i++) { float f = i / (float) e, a = a0 + s * f * 2.4f; to(cos(a) * d * (0.92f + 0.08f * f), G + y0 + 0.5f * sin(a * 2), sin(a) * d * (0.92f + 0.08f * f), 0.10f * k * sin(PI * f)); } MAT = 1; rope(m, 3, t, 1, q, WHITE, true); } MAT = 0;
        gauge(m, 0, G + 0.08f, 0, 0, 1, 0, 0.06f * sin(t * 0.5f), r, 0.34f, 0.10f, clamp(t / 6), out > 0 ? t - dur + 9 : -1, 2); for (int i = 0; i < m.some(8, 5); i++) { float a = TAU * i / 8 + 0.5f, pull = sp * 1.7f, h = (0.6f + 0.4f * sin(t * 0.35f + i * 2)) * k; tooth(m, cos(a) * r * 0.78f, G - 0.05f, sin(a) * r * 0.78f, 0, 1, 0, h, 0.16f, cos(pull) * 0.5f * h, 0, sin(pull) * 0.5f * h, i); }
        ringDust(m, 0, 0, r * 0.8f, t % 20, 18, 8, 3); filings(m, 0, G + 0.3f, 0, r * k, t, 12, 0.35f, 6);
    }
    /** Meridian Lance: the hoops of a globe stand one behind the other along the line; one needle as long as a mast goes through them all and tears the ground open under it. */
    private static void lance(MagicMesh m, float t, float dur, float len) {
        float f = clamp((t - 1) / 5), out = clamp((t - 10) / (dur - 10)); boolean own = own(m, 0, 0); int hoops = 6; for (int i = 0; i < hoops; i++) { float q = (i + 0.8f) / hoops, x = len * q, e = t - 0.45f * i, R = (0.9f + 1.0f * sin(PI * (i + 0.7f) / hoops)) ; float hit = (f * len - x) / len * 5; if (e < 0) continue; gauge(m, x, -0.05f, 0, 1, 0.10f * (i % 2 * 2 - 1), 0.08f, i * 0.4f + t * 0.03f, R * ease(clamp(e / 2)), 0.20f, 0.11f, 1, hit > 0 ? hit * 2.2f : -1, i); }
        if (t < 1.2f && !own) return; float x = HX + 1.2f + (len - 2) * f, k = ease(clamp(t / 1.5f)) * (1 - smooth(clamp((t - 9) / 4))); if (k > 0.02f && !(own && f < 0.12f)) { aim(m, SPEAR, x - 1.6f, -0.10f, 0, 1, 0, 0, t * 0.5f, 0.088f * k, WHITE); MAT = 1; TEAR = clamp((t - 7) / 4); if (TEAR < 1) bell(m, x + 0.4f, -0.10f, 0, 1, 0, 0, 0.25f, 1.05f, 1.5f, 0.06f, 2, t * 1.5f, 8, 0.35f, 4); TEAR = 0; MAT = 0; }
        way(0.8f, -0.25f, 0.1f, len, -0.1f, 0, 0, 0); float a = clamp((t - 6) / (dur - 7)); if (f > 0.05f && a < 1) for (int s = 0; s < 3; s++) wake(m, a * f, f, 0.10f, 0.50f, len * 0.10f, TAU * s / 3 - t * 0.5f, s == 0 ? 0 : 1, 30);
        for (int i = 0; i < 7; i++) { float q = (i + 0.6f) / 7, e = (f - q) * 5 + Math.max(0, t - 6); if (f < q || out >= 1) continue; for (int s = -1; s <= 1; s += 2) { float up = ease(clamp(e / 1.5f)) * (1 - smooth(out)), z = 0.10f + 0.55f + 0.2f * rnd(i, s + 3), h = 0.36f + 0.22f * rnd(i, s + 5); block(m, len * q + 0.3f * s, G - 0.30f + 0.42f * up, s * z, 1, 0, 0.12f * s, 0, cos(0.7f * up), s * sin(0.7f * up), h * 1.3f, 0.10f, h, EARTH, SOD, WHITE); } if (e < 6) dust(m, len * q, G + 0.3f + 0.05f * e, 0, 0.45f + 0.07f * e, i, 0.5f * (1 - e / 6)); }
        if (f >= 1) { flash(m, len, 0, 0, 1.7f, t - 6, WHITE, JADE, 3); sparks(m, len, 0, 0, -0.5f, 0.6f, 0, t - 6, 11, 16, 0.28f, 1.2f, 3); }
    }
    /** Cardinal Burst: he stamps, and the four quarters answer: four needles as long as beams are driven out of the ground to N, E, S and W, turf and all, the letters thrown up over them. */
    private static void quarters(MagicMesh m, float t, float dur, float r) {
        float go = ease(clamp(t / 4)), back = smooth(clamp((t - dur + 8) / 8)); star(m, 0, G + 0.04f, 0, 0, 1, 0, 0, r * 0.42f, 0.22f, 0.12f * r * go, Math.min(clamp(t / 2), 1 - back), 4);
        for (int i = 0; i < 4; i++) { float a = TAU * i / 4, c = cos(a), s = sin(a), d = r * (0.12f + 0.50f * go), y = G + (own(m, 0, 0) ? 0.12f : 0.42f + 0.10f * r * go) - 1.7f * back, sh = 0.05f * sin(t * 2.5f + i) * (1 - clamp(t / 10)); aim(m, SPEAR, c * d, y, s * d, c, 0.16f + sh, s, PI / 4, 0.070f * ease(clamp(t / 1.5f)) * (1 - 0.4f * back), WHITE);
            float k = ease(clamp((t - 2) / 3)) * (1 - back); letter(m, i, c * r * 0.80f, G + 1.5f + 1.1f * sin(PI * clamp((t - 2) / 16)) * 0.6f, s * r * 0.80f, -s, c, 0.062f * k);
            for (int j = 0; j < 3; j++) { float q = 0.35f + 0.22f * j, e = t - 1 - j * 0.8f; if (e < 0) continue; for (int b = -1; b <= 1; b += 2) { float up = ease(clamp(e / 1.5f)) * (1 - back), w = 0.42f + 0.05f * j, h = 0.30f + 0.14f * rnd(i * 3 + j, b + 2); block(m, c * r * q - s * w * b, G - 0.24f + 0.36f * up, s * r * q + c * w * b, c, 0, s, -s * b * sin(0.7f * up), cos(0.7f * up), c * b * sin(0.7f * up), h * 1.25f, 0.09f, h, EARTH, SOD, WHITE); } } }
        for (int i = 0; i < m.some(8, 4); i++) { float a = TAU * (i / 2 + (i % 2 == 0 ? 0.38f : 0.62f)) / 4, k = ease(clamp((t - 1.5f) / 2.5f)) * (1 - back), h = (0.8f + 0.5f * rnd(i, 2)) * k, d = r * 0.42f; tooth(m, cos(a) * d, G - 0.05f, sin(a) * d, cos(a) * 0.5f, 1, sin(a) * 0.5f, h, 0.20f, cos(a) * 0.4f * h, 0, sin(a) * 0.4f * h, i); }
        shock(m, 0, 0, r * 1.05f * ease(clamp(t / 8)), 0.75f * (1 - clamp(t / 13)) * clamp(t), clamp((t - 6) / 6), t, 6); rubble(m, 0, 0, t, 18, 14, r * 0.9f, 1.3f, 0.17f, 7); ringDust(m, 0, 0, r * 0.7f, t, 13, 8, 4); sparks(m, 0, G + 0.3f, 0, 0, 0.7f, 0, t, 12, 14, 0.30f, 1.1f, 5);
    }

    // ------------------------------------------------------------------ the Ultimate
    /** Lodestar Rift: 0 a star is hung high over the field and a sphere of dark mana grows round it; 40-130 three rings of a sky globe close about it and needle after needle in the air turns to it; 145 dead still;
     *  160 the one great needle falls and every tooth on the field bows to the middle, and the ground goes with it, three times; 182-250 the globe comes down in pieces. */
    private static void lodestar(MagicMesh m, float t, float dur, float r) {
        float H = G + 7.4f, grow = ease(clamp(t / 60)), after = t - 160, end = clamp((t - 200) / 40), calm = clamp((t - 135) / 8) * (after < 0 ? 1 : 0), spin = t < 145 ? t : 145; boolean lo = m.detail() < 0.6f;
        // the sphere, its needle, the star before
        float orbR = 1.75f * grow * (1 + 0.04f * sin(t * 0.4f) * (1 - calm)) * (after > 0 ? Math.max(0.55f, 1 - after * 0.05f) : 1) * (1 - end); if (orbR > 0.05f) orb(m, 0, H, 0, 0, -1, 0, orbR, smooth(clamp((t - 100) / 40)), calm > 0 ? 0 : t, 3);
        float drop = after < 0 ? 0 : clamp(after / 3); drop *= drop; float ny = after < 0 ? H - 1.0f * smooth(clamp((t - 100) / 40)) + 0.25f * calm : mix(H - 1, G + 2.0f, drop), stay = clamp((t - 216) / 16); if (own(m, 0, 0)) ny = Math.max(ny, G + 6.0f); if (t > 40 && stay < 1) aim(m, SPEAR, 0, ny - 2.5f * stay * stay, 0, 0.02f, -1, 0.02f * sin(t) * clamp(after) * (float) Math.exp(-0.2f * Math.max(0, after)), calm > 0 || after > 0 ? 2.9f : t * 0.02f, 0.115f * ease(clamp((t - 40) / 25)) * (1 - 0.5f * stay), WHITE);
        // the three rings of the globe
        for (int i = 0; i < 3; i++) { float g0 = clamp((t - 30 - 25 * i) / 26); if (g0 <= 0) continue; float a = 0.9f * i + spin * (0.012f + 0.006f * i) * (i % 2 * 2 - 1), k = i == 0 ? 1 : cos(a) * 0.6f; float fall = after > 24 + 5 * i ? after - 24 - 5 * i : -1; if (fall < 44) gauge(m, 0, H, 0, i == 0 ? 0.12f : sin(a), i == 0 ? 1 : 0.35f, i == 0 ? 0.08f : cos(a), spin * 0.01f, 2.9f + 0.75f * i, 0.42f, 0.20f, g0, fall, i * 5); }
        // needles hang in the sky and turn to it
        for (int i = 0, c = lo ? 8 : 16; i < c; i++) { float a = TAU * i / c + 0.2f, e = t - 45 - 5 * i * (16f / c) * 0.9f, k = ease(clamp(e / 6)); if (k <= 0) continue; float d = r * (0.55f + 0.30f * rnd(i, 2)), y = G + 3.2f + 2.8f * rnd(i, 3) + 0.15f * sin(t * 0.15f + i) * (1 - calm), turn = smooth(clamp((e - 8) / 10)), go = after < 0 ? 0 : clamp((after - (i % 3) * 11) / 5); if (go >= 1) continue; go *= go; float w = i * 2.3f, tx = -cos(a) * d, ty = 1.5f - y, tz = -sin(a) * d, l = 1 / far(tx, ty, tz);
            float x = cos(a) * d + tx * go, Y = y + ty * go, z = sin(a) * d + tz * go; dart(m, x, Y, z, mix(cos(w), tx * l, turn), mix(sin(w), ty * l, turn), mix(sin(w * 1.7f), tz * l, turn), 2.0f * k, 0.20f, 0.6f + i); }
        // the field of teeth: they lean to and fro, then to the middle
        for (int i = 0, c = lo ? 14 : 26; i < c; i++) { float a = 2.39996f * i, d = r * (0.24f + 0.72f * (float) Math.sqrt((i + 0.5f) / c)), k = ease(clamp((t - 20 - 90 * i / (float) c) / 10)) * (1 - smooth(clamp((t - 198 - 14 * rnd(i, 5)) / 16))); if (k <= 0) continue; float pulse = 0; for (int j = 0; j < 3; j++) { float e = after - 11 * j - d * 0.15f; if (e > 0 && e < 9) pulse = Math.max(pulse, sin(PI * e / 9)); } float lean = after < 0 ? mix(0.35f * sin(t * 0.12f + d), 0.45f, clamp((t - 110) / 25)) : 0.55f + 0.7f * pulse, h = (1.0f + 1.3f * rnd(i, 4)) * k * (1 + 0.45f * pulse); tooth(m, cos(a) * d, G - 0.08f, sin(a) * d, 0, 1, 0, h, 0.34f, -cos(a) * lean * h, 0, -sin(a) * lean * h, i); }
        // three times the ground goes with it
        if (after >= 0) { for (int j = 0; j < 3; j++) { float e = after - 11 * j, q = clamp(e / 10); if (e > 0 && q < 1) { MAT = 1; TEAR = clamp((q - 0.75f) * 4); crest(m, 0, 0, r * (1.02f - 0.90f * q * q), 1.0f * sin(PI * clamp(q + 0.12f)), 9, 0.3f, t, j); TEAR = 0; MAT = 0; } } slabs(m, 0, 0, 2.2f, after - 2, 60, 10, 0.8f, 4); scar(m, 0, 0, r * 0.7f, after - 2, 1 - end, 9, 6); flash(m, 0, G + 0.8f, 0, 4, after - 3, WHITE, JADE, 5); sparks(m, 0, G + 0.5f, 0, 0, 1, 0, after - 3, 16, 18, 0.45f, 1.6f, 6); ringDust(m, 0, 0, 3.2f, after - 3, 20, 9, 5);
            for (int i = 0; i < m.some(14, 7); i++) { float e = (after - 11 * (i % 3)) / 10; if (e <= 0 || e >= 1) continue; float a = TAU * rnd(i, 8), d = r * (0.85f - 0.75f * e * e); clod(m, cos(a) * d, G + 0.3f + 1.3f * sin(PI * e) * rnd(i, 9), sin(a) * d, t * 0.3f + i, 0.24f, i % 3 == 0 ? OWN : EARTH); } }
        else { star(m, 0, G + 0.04f, 0, 0, 1, 0, spin * 0.004f, r * 0.30f, 0.25f, 0, clamp((t - 6) / 30), 2); if (calm <= 0) filings(m, 0, G + 0.4f, 0, r * 0.95f * grow, t, 16, 0.6f, 4); }
    }
}
