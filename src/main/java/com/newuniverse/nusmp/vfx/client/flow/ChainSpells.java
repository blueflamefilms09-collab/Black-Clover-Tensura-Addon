package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Chain Magic: cold black iron with weight. Every link can be read; slack chain hangs and curls, a chain that has caught something snaps straight; the end of the chain says which spell it is. The only light is the spark iron strikes from iron. */
final class ChainSpells extends MagicArt {
    private static final String[] PAGES = {"chain_strike", "chain_whip", "scorpio_chain", "pitless_viper", "kunai_chains", "heavy_chain", "grapple_chain", "chain_aegis", "chain_cage", "iron_chain_formation", "chain_reckoning", "chain_hook_throw", "chain_whirl", "chain_downpour", "ultimate_chain", "chain_armament"};
    private static final int STRIKE = 0, WHIP = 1, SCORPIO = 2, VIPER = 3, KUNAI = 4, HEAVY = 5, GRAPPLE = 6, AEGIS = 7, CAGE = 8, FORMATION = 9, RECKONING = 10, HOOK = 11, WHIRL = 12, DOWNPOUR = 13, ULTIMATE = 14, ARMAMENT = 15;
    @Override String[] pages() { return PAGES; }
    /** Chain Armament is worn: it turns, walks and strikes with its wearer. */
    @Override boolean caster(int spell) { return spell == ARMAMENT; }
    @Override boolean turns(int spell) { return spell == ARMAMENT; }
    private static final float HX = 0.70f, HY = -0.34f, HZ = 0.36f;
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) { clear(); G = -1.55f; switch (spell) { case STRIKE -> strike(m, t, dur, len); case WHIP -> whip(m, t, dur, len); case SCORPIO -> scorpio(m, t, dur, len); case VIPER -> viper(m, t, dur, len); case KUNAI -> kunai(m, t, dur, len); case HEAVY -> heavy(m, t, dur, len); case GRAPPLE -> grapple(m, t, dur, len); case FORMATION -> weave(m, t, dur, len); case RECKONING -> run(m, t, dur, len); case HOOK -> hook(m, t, dur, len); default -> { return false; } } return true; }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) { clear(); G = 0.03f; switch (spell) { case HEAVY -> crush(m, t, dur, r); case AEGIS -> { aegis(m, t, dur, r); OwnEye.calm(m, t, dur); } case CAGE -> cage(m, t, dur, r); case FORMATION -> formation(m, t, dur, r); case RECKONING -> serpents(m, t, dur, r); case WHIRL -> whirl(m, t, dur, r); case DOWNPOUR -> downpour(m, t, dur, r); case ULTIMATE -> prison(m, t, dur, r); case ARMAMENT -> armament(m, t, dur); default -> { return false; } } return true; }
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) { clear(); G = -0.95f; switch (spell) { case SCORPIO -> stung(m, t, dur, p); case VIPER -> coiled(m, t, dur, p); case GRAPPLE -> bitten(m, t, dur, p); case RECKONING -> crossed(m, t, dur, p); default -> { return false; } } return true; }
    @Override float blow(int spell, float dur) { return switch (spell) { case HEAVY -> 0.5f; case FORMATION -> 8; case ULTIMATE -> dur > 160 ? 151 : -1; default -> -1; }; }

    // ------------------------------------------------------------------ the kit of this magic
    static final int WHITE = 0xFFFFFFFF, INK = 0xFF0B0A10, DUST = 0xFF8E7F70, MUD = 0xFF5A4238;
    static final float TAU = 6.2832f, PI = 3.1416f;
    static final int KIT = picture("magic_kit_chain");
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
    private static final PaintFigure SPEAR = figure("chain_spear"), ARROW = figure("chain_arrow"), BLADE = figure("chain_kunai"), SNAKE = figure("chain_viper"), STING = figure("chain_sting"), BALL = figure("chain_ball"), CLAW = figure("chain_grapple"), GAFF = figure("chain_hook");
    private static PaintFigure figure(String name) { return new PaintFigure(name, KIT); }
    // ------------------------------------------------------------------ chain
    /** Ticks since the chain broke (below 0 = whole), how fast the break runs along it (ticks a block), and how much of it has sunk away 0..1. */
    private static float FALL, RUN, SINK; private static int TONE;
    private static void clear() { n = 0; FALL = -1; RUN = 0; SINK = 0; TONE = WHITE; MAT = 0; PaintFigure.rest(); }
    /** One link (far away {@code chain} takes fewer and bigger ones) round x y z: long along a, flat across c (both unit), of the size u. {@code s} 8 = round shoulders, 4 = a plain frame. */
    private static void link(MagicMesh m, float x, float y, float z, float ax, float ay, float az, float cx, float cy, float cz, float u, int s) {
        float bx = ay * cz - az * cy, by = az * cx - ax * cz, bz = ax * cy - ay * cx, h = 0.80f * u, w = 0.44f * u, r = 0.185f * u, k0 = s == 8 ? 1.08f : 1.4142f, vx = m.eye(0) - x, vy = m.eye(1) - y, vz = m.eye(2) - z, q = 1 / Math.max(1e-4f, far(vx, vy, vz)); vx *= q; vy *= q; vz *= q;
        for (int i = 0; i <= s; i++) { float g = TAU * ((i % s) + 0.5f) / s, c = cos(g) * k0 * h, d = sin(g) * k0 * w, X = x + ax * c + bx * d, Y = y + ay * c + by * d, Z = z + az * c + bz * d, tx = -sin(g) * h, tw = cos(g) * w, dx = ax * tx + bx * tw, dy = ay * tx + by * tw, dz = az * tx + bz * tw, sx = dy * vz - dz * vy, sy = dz * vx - dx * vz, sz = dx * vy - dy * vx, l = far(sx, sy, sz); 
            if (l < 1e-3f * u) { sx = bx; sy = by; sz = bz; l = 1; } l = 1 / l; sx *= l; sy *= l; sz *= l; float L = 1 / Math.max(1e-4f, far(dx, dy, dz)); dx *= L; dy *= L; dz *= L; float ox = sy * dz - sz * dy, oy = sz * dx - sx * dz, oz = sx * dy - sy * dx;
            for (int k = -1; k <= 1; k++) { float a = k * r, b = k == 0 ? r : 0; mirror(m, X, Y, Z, k == 0 ? ox : sx * k, k == 0 ? oy : sy * k, k == 0 ? oz : sz * k, 0); m.node(X + sx * a + ox * b, Y + sy * a + oy * b, Z + sz * a + oz * b, U, W, TONE); } }
        m.net(KIT, false, 3);
    }
    private static final float PITCH = 1.30f;
    /** Links of the size u on the path from {@code a} to {@code b} blocks along it, counted from b back, so that they travel with its end. {@code twist}: turns of the whole chain. The path stays. */
    private static void chain(MagicMesh m, float u, float a, float b, float twist) {
        if (m.detail() < 0.6f) u *= m.detail() < 0.3f ? 1.9f : 1.4f; float s = b - 0.62f * PITCH * u; for (int k = 0; k < 400; k++) { at(Math.max(0, s)); float step = PITCH * u * Math.max(0.3f, AW); if (k > 0) s -= step; if (s < a || m.quads() > FULL) break; float e = FALL - (b - s) * RUN; along(s, step * 0.5f); float x = AX, y = AY, z = AZ, ax = TX, ay = TY, az = TZ, size = u * AW, turn = (k & 1) * PI / 2 + twist * TAU * s + 0.12f * sin(k * 2.3f);
            if (FALL >= 0 && e > 0) { float v = 0.05f + 0.07f * rnd(k, 71), d = TAU * rnd(k, 72), q = Math.min(e, 14); x += cos(d) * v * q; z += sin(d) * v * q; float drop = 0.10f * rnd(k, 73) * e - 0.042f * e * e, floor = G + 0.18f * u; boolean down = y + drop <= floor; y = Math.max(floor, y + drop) - SINK * u * 0.5f; float w = down ? 1.9f * rnd(k, 74) : 0.25f * e * (rnd(k, 75) - 0.5f), c = cos(w), i = sin(w), X = ax * c - az * i; az = ax * i + az * c; ax = X; if (down) { ay *= 0.15f; float l = 1 / Math.max(0.05f, far(ax, ay, az)); ax *= l; ay *= l; az *= l; if (far(ax, ay, az) < 0.5f) { ax = 1; ay = az = 0; } turn = 0.5f * (rnd(k, 76) - 0.5f); } else turn += 0.3f * e; size *= 1 - SINK; }
            if (size < 0.03f) continue; float ux = Math.abs(ay) > 0.92f ? 1 : 0, uy = 1 - ux, g = ux * ax + uy * ay, cx = ux - ax * g, cy = uy - ay * g, cz = -az * g, l = 1 / Math.max(1e-4f, far(cx, cy, cz)); cx *= l; cy *= l; cz *= l; float c = cos(turn), i = sin(turn), bx = ay * cz - az * cy, by = az * cx - ax * cz, bz = ax * cy - ay * cx, dx = x - m.eye(0), dy = y - m.eye(1), dz = z - m.eye(2); link(m, x, y, z, ax, ay, az, cx * c + bx * i, cy * c + by * i, cz * c + bz * i, size, dx * dx + dy * dy + dz * dz < 900 * u * u && m.detail() > 0.6f && m.quads() < ROUND ? 8 : 4); }
    }
    /** Past so many faces links are plain frames. */
    private static int ROUND = 1100;
    private static final int FULL = 2150;
    /** The figure on the end of the chain, at {@code s} along the path. */
    private static void tip(MagicMesh m, PaintFigure f, float s, float size, float roll) { along(s, 0.12f); aim(m, f, AX - TX * size, AY - TY * size, AZ - TZ * size, TX, TY, TZ, roll, size, WHITE); }
    /** Lines of speed round something that flies along +x. */
    private static void speed(MagicMesh m, float x, float y, float z, float r, float len, float t, int many, float left) { for (int i = 0; i < many; i++) { float a = TAU * rnd(i, 31), q = frac(t * 0.37f + rnd(i, 32)), o = r * (0.6f + 0.8f * rnd(i, 33)), l = len * (0.4f + 0.6f * rnd(i, 34)); dash(m, x - len * 0.8f * q - l, y + sin(a) * o, z + cos(a) * o, l, 0, 0, 0.035f * left, 0xFF56617A, 0xFFEAF2FF); } }

    // ------------------------------------------------------------------ Chain Strike: one chain, straight as a spear
    private static void strike(MagicMesh m, float t, float dur, float len) {
        float head = Math.min(len, 1.0f + 1.6f * Math.max(0, t - 0.8f)), hit = 0.8f + (len - 1) / 1.6f, e = t - hit, loose = 1 - smooth(t / 5), hum = e > 0 ? 0.16f * (float) Math.exp(-e * 0.5f) * sin(e * 4) : 0, end = t - Math.max(hit + 3, dur - 10);
        to(-1.5f, -1.5f, 1.0f, 0.6f); to(-0.9f, -1.25f, 1.1f, 0.7f); to(-0.2f, -0.95f, 0.85f, 0.7f); to(0.4f, -0.55f, 0.52f, 0.7f);
        for (int i = 0; i <= 24; i++) { float f = i / 24f, x = mix(HX, head, f), a = 0.55f * loose * sin(f * PI) * clamp((head - 1.2f) / 3), g = f * 9 - t * 0.9f; to(x, HY * (1 - f) + sin(g) * a + hum * sin(f * PI * 2), HZ * (1 - f) + cos(g) * a, mix(0.7f, 1.1f, smooth(f * 2))); }
        if (end > 0) { FALL = end; RUN = 0.12f; SINK = smooth((t - dur + 4) / 4); }
        float s = whole(); ROUND = 1300; chain(m, 0.30f, 0.2f, s, 0); if (end < 0) tip(m, SPEAR, s, 0.052f, t * 0.35f * (e < 0 ? 1 : 0)); n = 0;
        if (e < 0) speed(m, head, 0, 0, 0.45f, 3.4f, t, 9, 1); if (t < 4) sparks(m, HX + 0.4f, HY, HZ, 0.8f, 0.2f, 0, t, 7, 10, 0.22f, 0.6f, 5);
        flash(m, len + 0.5f, 0, 0, 0.8f, e, HOT, AMBER, 3); sparks(m, len + 0.8f, 0, 0, -0.5f, 0.3f, 0, e, 11, 22, 0.32f, 1, 7);
    }
    // ------------------------------------------------------------------ Chain Whip: the crack across the front
    private static void whip(MagicMesh m, float t, float dur, float r) {
        float q = t < 1.5f ? 0.12f * smooth(t / 1.5f) : 0.12f + 0.88f * ease((t - 1.5f) / 4.2f), end = t - 9.5f;
        for (int i = 0; i <= 26; i++) { float f = i / 26f, lag = 1.15f * f * f * (1 - smooth((t - 4) / 4)), a = 1.30f - 2.6f * q + lag, d = mix(0.75f, r + 0.2f, f) * (0.55f + 0.45f * smooth((t + 0.6f) / 2.6f)), h = mix(HY, -0.75f, f) + 0.9f * sin(f * PI) * (1 - q) - 0.25f * f * q; to(cos(a) * d, h, sin(a) * d + HZ * (1 - f), mix(0.65f, 1.15f, smooth(f * 2.5f))); }
        if (end > 0) { FALL = end; RUN = 0.35f; SINK = smooth((t - dur + 4) / 4); } float s = whole(); at(s); float X = AX, Y = AY, Z = AZ; chain(m, 0.27f, 0, s, 0); if (end < 0) tip(m, BLADE, s, 0.040f, 0); n = 0;
        // what the end of it tears out of the air and the ground
        float from = 1.18f, now = 1.30f - 2.6f * q + 1.15f * (1 - smooth((t - 4) / 4)) * 0.92f; if (t > 1.6f && t < 9) { for (int i = 0; i <= 20; i++) { float a = mix(from, now, i / 20f); to(cos(a) * (r + 0.55f), -0.78f + 0.5f * (1 - i / 20f) * (1 - q), sin(a) * (r + 0.55f), 0.5f + 1.5f * i / 20f); } smear(m, 0, -0.4f, 0, smooth((t - 4) / 5), WHITE); }
        for (int i = 0; i < 9; i++) { float a = mix(1.1f, -1.2f, i / 8f), T = 2.0f + 0.36f * i, e = t - T; if (e < 0) continue; float c = cos(a) * r, d = sin(a) * r; ringDust(m, c, d, 0.7f, e, 9, 3, i + 40); if (i % 2 == 0) sparks(m, c, G + 0.1f, d, -sin(a) * -0.6f, 0.5f, -cos(a) * 0.6f, e, 8, 7, 0.22f, 0.8f, i + 60); }
        if (t > 2) { float left = 1 - smooth((t - dur + 5) / 5); for (int i = 0; i <= 16; i++) { float a = mix(1.15f, Math.max(-1.3f, now), i / 16f), w = 0.10f * sin(PI * i / 16) * left * (0.6f + 0.6f * rnd(i, 8)); m.node(cos(a) * (r - w), G + 0.012f, sin(a) * (r - w), WU, WV, INK); m.node(cos(a) * (r + w), G + 0.012f, sin(a) * (r + w), WU, WV, INK); } m.net(KIT, false, 2); }
        flash(m, X, Y, Z, 0.7f, t - 5.4f, HOT, AMBER, 4);
    }
    // ------------------------------------------------------------------ Scorpio Chain: over the head like a tail, and down
    private static void scorpio(MagicMesh m, float t, float dur, float len) {
        MAT = 1; float raise = ease(t / 2.6f), stab = t < 3.2f ? 0 : Math.min(1, (t - 3.2f) / 2.6f); stab *= stab; float e = t - 5.8f, end = t - (dur - 8), pull = e > 0 ? smooth(e / 5) : 0;
        float hx = mix(mix(-1.8f, 2.7f, raise), len, stab), hy = mix(mix(-1.2f, 1.75f, raise), 0.05f, stab) + 1.1f * sin(stab * PI), hz = mix(0.7f, 0, stab), top = 3.4f * raise * (1 - 0.75f * stab) * (1 - pull);
        // foot behind him, the bend over his head, the sting
        for (int i = 0; i <= 28; i++) { float f = i / 28f, g = 1 - f, a = g * g * g, b = 3 * g * g * f, c = 3 * g * f * f, d = f * f * f, sway = 0.45f * sin(f * 9 - t * 0.6f) * f * g * 4 * (1 - pull) * (0.4f + stab); to(a * -1.2f + b * -2.6f + c * mix(0.6f, len * 0.7f, stab) + d * hx, a * G + b * (0.6f + top) + c * (top * 1.35f + hy * 0.3f) + d * hy, a * 0.9f + b * 1.3f + c * 0.8f * (1 - stab) + d * hz + sway); }
        if (end > 0) { FALL = end; RUN = 0.10f; SINK = smooth((t - dur + 3) / 3); } float s = whole(); chain(m, 0.30f, 0, s, 0); if (end < 0) { if (stab > 0 && stab < 1) tip(m, STING, s, 0.062f, 0); else { along(s, 0.12f); float k = stab >= 1 ? 1 : smooth((t - 1.2f) / 2) ; aim(m, STING, AX, AY, AZ, mix(TX, 1, k), mix(TY, -0.55f * (1 - stab), k), mix(TZ, 0, k), 0, 0.062f, WHITE); } } n = 0;
        slabs(m, -1.2f, 0.9f, 0.55f, t, dur, 6, 0.42f, 3); ringDust(m, -1.2f, 0.9f, 0.9f, t, 9, 7, 4); if (stab > 0 && stab < 1) speed(m, hx, hy, hz, 0.35f, 2.4f, t, 6, 1);
    }
    private static final int VENOM = 0xFF7BE03A, BILE = 0xFF1F5A16;
    /** Where the dart went in: iron grips, venom runs out of it and the chain hauls at it. */
    private static void stung(MagicMesh m, float t, float dur, float p) {
        MAT = 1; float end = t - dur + 7, tug = 0.18f * (float) Math.exp(-t * 0.25f) * sin(t * 2.6f), in = ease(t / 1.5f);
        for (int i = 0; i <= 26; i++) { float f = i / 26f, a = 5.4f + f * TAU * 1.75f * in + 0.05f * t, r = mix(0.95f, 0.50f, in) + 0.04f * sin(f * 20); to(cos(a) * r + tug, -0.45f + 0.95f * f + 0.05f * sin(a * 2), sin(a) * r * 1.18f); } if (end > 0) { FALL = end; RUN = 0.6f; SINK = smooth((end - 3) / 4); } float s = whole(); chain(m, 0.20f, 0, s, 0); if (end < 0) { at(s); aim(m, STING, AX, AY + 0.1f, AZ, -AX, -0.25f, -AZ, 0, 0.040f, WHITE); } n = 0;
        for (int i = 0, k = m.some(16, 8); i < k; i++) { float a = TAU * rnd(i, 3), v = 0.05f + 0.10f * rnd(i, 4), e = t - 6 * rnd(i, 5) * rnd(i, 6), q = e / 9; if (e < 0 || q > 1) continue; float d = 0.4f + v * e, y = 0.25f + 0.16f * e - 0.028f * e * e; if (y < G + 0.02f) y = G + 0.02f; float w = 0.085f * (1 - q); dash(m, cos(a) * d, y, sin(a) * d, cos(a) * w * 2, (0.16f - 0.056f * e) * 1.4f, sin(a) * w * 2, w, BILE, VENOM); }
        flash(m, 0, 0.35f, 0, 0.9f * p, t, 0xFFF2FFD8, VENOM, 6); sparks(m, 0, 0.3f, 0, 0, 0.3f, 0, t, 10, 14, 0.24f, 0.8f, 9); ringDust(m, 0, 0, 1.1f, t, 10, 8, 14);
    }
    // ------------------------------------------------------------------ Dance of the Pitless Viper: five of these come one after another, from five sides
    private static void viper(MagicMesh m, float t, float dur, float len) {
        float back = smooth((t + 0.6f) / 2.2f) * (1 - smooth((t - 2) / 1.2f)), go = clamp((t - 2) / 2.6f), k = go * go, e = t - 4.6f, out = smooth((t - dur + 6) / 6), x = mix(-0.6f - 0.9f * back, len - 0.55f, k) - 2.6f * out, y = mix(0.45f + 0.75f * back, 0.10f, k) + 0.7f * out, z = 0.5f * sin(t * 0.9f) * (1 - k), low = -3.3f;
        for (int i = 0; i <= 26; i++) { float f = i / 26f, g = 1 - f, a = g * g * g, b = 3 * g * g * f, c = 3 * g * f * f, d = f * f * f, w = sin(f * 10 - t * 1.1f) * 0.42f * sin(f * PI) * (1 - 0.6f * k); to(a * -1.9f + b * -2.5f + c * (x - 1.9f) + d * (x - 0.35f), a * low + b * 0.9f + c * (y + 0.55f - 0.3f * k) + d * y, w + z * f); }
        SINK = 0; float s = whole(); ROUND = 900; chain(m, 0.30f, 0, s * (1 - 0.0f * out), 0.10f); n = 0; float gape = Math.max(span(t, 0.8f, 2.4f, 3.9f, 4.7f), 0.35f * span(e, 1, 2, 3, 5)), shake = e > 0 ? 0.35f * sin(e * 2.4f) * (float) Math.exp(-e * 0.35f) : 0;
        PaintFigure.bend(0, -0.45f * gape, 0, 0); PaintFigure.bend(1, 0.95f * gape, 0, 0); aim(m, SNAKE, x - 0.45f, y, z, 1, mix(-0.25f * back, -0.12f, k), shake, shake * 0.6f, 0.060f, WHITE);
        if (go > 0 && go < 1) speed(m, x, y, z, 0.42f, 1.8f, t, 6, 1); flash(m, len - 0.2f, 0.1f, 0, 0.55f, e, HOT, AMBER, 2); sparks(m, len - 0.2f, 0.1f, 0, -0.6f, 0.3f, 0, e, 8, 12, 0.22f, 0.8f, 5);
    }
    /** The last bite: the body winds itself round the foe and squeezes. */
    private static void coiled(MagicMesh m, float t, float dur, float p) {
        float in = ease(t / 4), end = t - dur + 8, squeeze = 0.06f * span(t, 6, 8, 9, 13) + 0.06f * span(t, 12, 13.5f, 14, 18), rise = ease(t / 5);
        for (int i = 0; i <= 44; i++) { float f = i / 44f, a = -f * TAU * 3.1f * rise - 0.10f * t + 2.6f, r = (1.05f - 0.40f * f) * mix(1.7f, 1, in) - squeeze * 2; to(cos(a) * r, G + 0.10f + 2.05f * f * rise, sin(a) * r); } if (end > 0) { FALL = end; RUN = 0.25f; SINK = smooth((end - 4) / 4); } float s = whole(); ROUND = 900; chain(m, 0.25f, 0, s, 0.05f);
        if (end < 0) { along(s, 0.2f); float g = span(t, 1, 4, 5.5f, 6.5f) + 0.4f * span(t, 9, 11, 12, 13); PaintFigure.bend(0, -0.4f * g, 0, 0); PaintFigure.bend(1, 0.9f * g, 0, 0); float l = 1.0f; aim(m, SNAKE, AX * 1.15f, AY + 0.18f, AZ * 1.15f, TX * (1 - in) - AX * l, -0.35f, TZ * (1 - in) - AZ * l, 0, 0.055f, WHITE); } n = 0;
        for (int i = 0; i < 6; i++) { float a = i * 2.4f, e = frac(t * 0.09f + i / 6f) * 11; if (t < 5 || t > dur - 5) break; dash(m, cos(a) * 0.55f, 0.5f - 0.02f * e * e, sin(a) * 0.55f, 0, -0.12f - 0.03f * e, 0, 0.045f, BILE, VENOM); }
        sparks(m, 0, 0.2f, 0, 0, 0.4f, 0, t - 6.5f, 9, 16, 0.24f, 0.9f, 21); ringDust(m, 0, 0, 1.4f, t, 11, 10, 22); scar(m, 0, 0, 1.6f * p, t, 1 - smooth((t - dur + 5) / 5), 7, 23);
    }
    // ------------------------------------------------------------------ Kunai Chains: a hand of five that opens and closes on its prey
    private static void kunai(MagicMesh m, float t, float dur, float len) {
        float head = Math.min(1, Math.max(0.03f, (t - 0.6f) / Math.max(2, len / 1.7f))), hit = 0.6f + Math.max(2, len / 1.7f), e = t - hit, end = t - Math.max(hit + 2, dur - 8), wide = Math.min(3.2f, 0.30f * len + 0.4f);
        for (int j = 0; j < 5; j++) { float a = PI * (j - 2) / 4.4f, sy = cos(a) * 0.55f, sz = sin(a), lag = 0.10f * Math.abs(j - 2), f1 = clamp(head * (1 + 0.1f) - lag * (1 - head)); n = 0; for (int i = 0; i <= 18; i++) { float f = f1 * i / 18, o = sin(f * PI) * wide * (0.75f + 0.25f * f), curl = 0.16f * sin(f * 16 - t * 1.2f + j) * (1 - smooth(e / 1.5f)); to(mix(HX - 0.2f, len, f), HY * (1 - f) + sy * o + curl, HZ * (1 - f) + sz * o + curl * 0.6f, mix(0.42f, 1.15f, smooth(f * 2.2f))); }
            if (end > 0) { FALL = end; RUN = 0.10f; SINK = smooth((t - dur + 3) / 3); } float s = whole(); ROUND = 100 + 190 * j; chain(m, 0.29f * Math.max(1, len / 13), 0.25f, s, 0); if (end < 0) tip(m, BLADE, s, 0.040f, a + t * (e < 0 ? 0.5f : 0)); if (e < 0 && head > 0.1f) { along(s, 0.2f); if (AX > 4) dash(m, AX - TX * 2.2f, AY - TY * 2.2f, AZ - TZ * 2.2f, TX * 2, TY * 2, TZ * 2, 0.05f, 0xFF56617A, 0xFFEAF2FF); } }
        n = 0; flash(m, len + 0.1f, 0, 0, 0.8f, e, HOT, AMBER, 5); sparks(m, len, 0, 0, -0.4f, 0.4f, 0, e, 10, 20, 0.28f, 0.9f, 8); if (t < 4) flash(m, HX + 0.3f, HY, HZ, 0.35f, t, 0xFFEAF2FF, 0xFF56617A, 1);
    }
    // ------------------------------------------------------------------ Heavy Chain: once round over the head, then it comes down
    private static void heavy(MagicMesh m, float t, float dur, float len) {
        float q = clamp((t - 3.4f) / 4.6f), a = -2.2f + 2.05f * Math.min(t, 3.4f) + 0.4f * t * t * 0.09f, r = 2.5f, x = cos(a) * r * (1 - q) + len * q, z = sin(a) * r * (1 - q), y = 2.0f * (1 - q * q) + 4.4f * q * (1 - q) + 0.35f * q, end = t - 8.6f;
        for (int i = 0; i <= 22; i++) { float f = i / 22f, b = a - 0.9f * (1 - f) * (1 - q), d = r * f; to(mix(mix(0.15f, HX, q), 0, f) + (cos(b) * d) * (1 - q) + x * q * f, mix(0.75f * (1 - q) + HY * q, y, f) - 0.8f * sin(f * PI) * q * (1 - q) * 2, mix(HZ + 0.1f, 0, f) + sin(b) * d * (1 - q) + z * q * f, mix(0.35f, 1.1f, smooth(f * 1.6f))); }
        if (end > 0) { FALL = end; RUN = 0.05f; SINK = smooth((t - dur + 3) / 3); } float s = whole(); chain(m, 0.34f, 0.3f, s, 0); if (t < 8.4f) { along(s, 0.2f); float k = 0.085f; aim(m, BALL, AX + TX * 0.75f, AY + TY * 0.75f, AZ + TZ * 0.75f, TX, TY, TZ, t * 0.5f, k, WHITE); } n = 0;
        if (t < 5) { for (int i = 0; i <= 18; i++) { float b = a - 2.4f * (1 - i / 18f) * smooth(t / 2.5f); to(cos(b) * (r + 0.9f), 2.0f, sin(b) * (r + 0.9f), 0.25f + 1.0f * i / 18); } smear(m, 0, 1.9f, 0, smooth((t - 3.2f) / 1.8f), WHITE); }
        if (q > 0 && q < 1) speed(m, x, y, z, 0.8f, 2.2f, t, 8, 1.4f);
    }
    /** It lies in its own hole: turf stands up, stones fly, the ground runs away from it in a ring. */
    private static void crush(MagicMesh m, float t, float dur, float r) {
        float in = ease(t / 1.2f), end = smooth((t - dur + 7) / 7), jolt = 0.10f * (float) Math.exp(-t * 0.5f) * sin(t * 3);
        aim(m, BALL, 0, 0.42f - 0.9f * (1 - in) * 0 + jolt + 0.35f - 1.6f * end, 0, -0.55f, 0.75f, 0.35f, 0.6f, 0.17f, WHITE);
        for (int i = 0; i < 3; i++) flash(m, 1.3f * cos(i * 2.1f), 0.5f + 0.5f * i, 1.3f * sin(i * 2.1f), 1.5f, t - 3 - 3 * i, HOT, AMBER, i + 4); ringDust(m, 0, 0, 2.6f, t - 3, 12, 4, 9);
        for (int i = 0; i <= 18; i++) { float f = i / 18f; to(-0.55f - 2.6f * f, 0.12f + 1.15f * (1 - f) * (1 - f) * (1 - 0.7f * smooth(t / 8)) + 0.5f * sin(f * 7) * (1 - f) * 0.3f - end, 0.4f + 0.9f * sin(f * 4.2f) * f); } chain(m, 0.50f, 0, whole() * (1 - 0.2f * end), 0); n = 0;
        slabs(m, 0, 0, 0.42f * r, t, dur, 11, 0.24f * r, 3); slabs(m, 0, 0, 0.78f * r, t - 1.5f, dur, 13, 0.13f * r, 5); rubble(m, 0, 0, t, dur, 24, r * 1.05f, 2.6f, 0.22f, 7); scar(m, 0, 0, r * 1.05f, t, 1 - end, 11, 9); ringDust(m, 0, 0, r * 0.95f, t, 15, 22, 11); flash(m, 0, 1.1f, 0, r * 0.55f, t, HOT, AMBER, 7); sparks(m, 0, 0.7f, 0, 0, 0.5f, 0, t, 14, 26, 0.42f, 1.2f, 13);
    }
    // ------------------------------------------------------------------ Grapple Chain: the claw bites, the slack runs out, and it pulls him over
    private static void grapple(MagicMesh m, float t, float dur, float len) {
        float fly = Math.min(1, t / 3.2f), e = t - 3.2f, taut = smooth(e / 1.4f), eat = e < 1 ? 0 : 0.94f * smooth((e - 1) / Math.max(5, dur - 6)), x0 = 0.25f + (len - 0.25f) * eat, end = t - (dur - 5);
        for (int i = 0; i <= 28; i++) { float f = i / 28f, g = 1 - f, o = (1 - taut) * 0.55f * sin(f * PI) * (0.35f + fly), a = f * 15 - t * 1.4f, hum = e > 0 ? 0.10f * sin(f * PI * 3) * sin(t * 5) * (float) Math.exp(-e * 0.3f) : 0; to(mix(x0, Math.max(x0 + 0.3f, 0.8f + (len - 0.8f) * fly), f), HY * g + sin(a) * o * fly + hum, HZ * g + cos(a) * o * fly, mix(0.6f, 1.1f, smooth(f * 2.5f))); }
        if (end > 0) { FALL = end; SINK = smooth(end / 5); } float s = whole(); chain(m, 0.28f, 0.1f, s, 0); if (t < dur - 1) { along(s, 0.15f); aim(m, CLAW, AX - TX * 0.6f, AY - TY * 0.6f, AZ - TZ * 0.6f, TX, TY, TZ, e < 0 ? t * 0.9f : 2.9f, 0.058f * (1 - smooth((t - dur + 4) / 4)), WHITE); } n = 0;
        if (e < 0) speed(m, 0.8f + (len - 0.8f) * fly, 0, 0, 0.5f, 3, t, 8, 1); flash(m, len, 0, 0, 0.6f, e, HOT, AMBER, 2); sparks(m, len - 0.2f, 0, 0, -0.9f, 0.4f, 0, e, 11, 22, 0.28f, 0.9f, 5); for (int i = 0; i < 7; i++) { float q = e / 9, a = i * 2.4f; if (e < 0 || q > 1) break; clod(m, len - 0.3f - 0.13f * e * (0.5f + rnd(i, 4)), cos(a) * 0.10f * e + 0.05f * e - 0.03f * e * e, sin(a) * 0.09f * e, i + e * 0.4f, 0.11f * (1 - q), STONE); }
    }
    private static void bitten(MagicMesh m, float t, float dur, float p) {
        float shut = ease(t / 1.5f), end = smooth((t - dur + 6) / 6); for (int j = 0; j < 3; j++) { float a = TAU * j / 3 + 0.5f, r = mix(1.5f, 0.62f, shut); n = 0; for (int i = 0; i <= 12; i++) { float f = i / 12f; to(cos(a + f * 1.5f) * r * (1 + 1.3f * (1 - f) * (1 - f)), mix(G, 0.25f + 0.25f * j, f), sin(a + f * 1.5f) * r * (1 + 1.3f * (1 - f) * (1 - f))); } if (end > 0) { FALL = 7 * end; SINK = end; } float s = whole(); chain(m, 0.21f, 0, s, 0); if (end <= 0) { at(s); aim(m, CLAW, AX * 1.3f, AY + 0.1f, AZ * 1.3f, -AX, -0.1f, -AZ, j, 0.034f, WHITE); } }
        n = 0; flash(m, 0, 0.3f, 0, 0.9f * p, t, HOT, AMBER, 4); sparks(m, 0, 0.3f, 0, 0, 0.3f, 0, t, 10, 18, 0.26f, 0.9f, 6); ringDust(m, 0, 0, 1.2f, t, 10, 8, 7);
    }
    // ------------------------------------------------------------------ Chain Aegis: two heavy rings that run against each other; every half second one end lashes out
    private static void aegis(MagicMesh m, float t, float dur, float r) {
        float up = ease(t / 9), end = t - dur + 12; for (int j = 0; j < 2; j++) { float way = j == 0 ? 1 : -1, tilt = j == 0 ? 0.07f : 0.13f, R = r * (j == 0 ? 0.80f : 0.96f) * (0.35f + 0.65f * up), h = own(m, 0, 0) ? (j == 0 ? 0.15f : 0.40f) : j == 0 ? 0.36f : 0.76f, spin = way * (0.11f * t + 0.5f * (1 - up)), full = TAU * Math.min(1, t / 8); n = 0; for (int i = 0; i <= 40; i++) { float a = spin + full * 0.97f * i / 40 * way; to(cos(a) * R, mix(0.1f, h, up) + sin(a + 0.8f * j) * R * tilt * up + 0.05f * sin(a * 6 + t * 0.3f), sin(a) * R); } if (end > 0) { FALL = end; RUN = 0.15f; SINK = smooth((end - 6) / 6); } float s = whole(); ROUND = j == 0 ? 700 : 1300; chain(m, 0.10f * r + 0.03f, 0, s, 0); if (end < 0) tip(m, ARROW, s, 0.017f * r, way * 1.57f); }
        for (int i = 0; i < 6; i++) { float a = TAU * i / 6 + 0.3f, x = cos(a) * r * 0.92f, z = sin(a) * r * 0.92f; flash(m, x, 0.8f, z, 1.1f, t - 4 - i * 1.5f, HOT, AMBER, i); sparks(m, x, 0.6f, z, x * 0.2f, 0.6f, z * 0.2f, t - 4 - i * 1.5f, 8, 8, 0.25f, 1.0f, i + 50); } ringDust(m, 0, 0, r, t - 3, 12, 4, 9);
        // the lash: from the lower ring straight outward, and home
        int k = (int) (t / 10); float e = t - 10 * k - 2; if (k > 0 && e > 0 && e < 8 && end < 0) { float a = k * 2.4f, o = r * (0.7f + 0.75f * (e < 2 ? ease(e / 2) : 1 - smooth((e - 2.5f) / 5))), c = cos(a), d = sin(a), y = 0.75f; n = 0; for (int i = 0; i <= 10; i++) { float f = i / 10f, w = 0.28f * sin(f * 6 + e) * smooth((e - 2) / 2); to(c * mix(r * 0.55f, o, f) - d * w, y + 0.5f * sin(f * PI) * f, d * mix(r * 0.55f, o, f) + c * w); } chain(m, 0.26f, 0, whole(), 0); tip(m, SPEAR, whole(), 0.040f, 0); sparks(m, c * r, y, d * r, c, 0.2f, d, e - 1.6f, 7, 12, 0.22f, 0.8f, k); }
        n = 0; ringDust(m, 0, 0, r * 0.8f, t, 14, 12, 3); for (int i = 0; i < 3; i++) { float a = 0.11f * t + 2.1f * i; if (end < 0) dust(m, cos(a) * r * 0.9f, 0.18f, sin(a) * r * 0.9f, 0.35f + 0.1f * sin(t * 0.3f + i), i, 0.35f * up); }
    }
    // ------------------------------------------------------------------ Chain Cage: bars of chain out of the ground that close over the middle
    private static void cage(MagicMesh m, float t, float dur, float r) {
        float end = t - dur + 13, grow = clamp(t / 7), rattle = 0; int now = (int) (t / 20); if (t > 9) rattle = 0.10f * (float) Math.exp(-(t - 20 * now) * 0.35f) * sin(t * 4); float u = 0.115f * r; if (end > 0) { FALL = end; RUN = 0.12f; SINK = smooth((end - 7) / 6); }
        for (int j = 0; j < 8; j++) { float a = TAU * j / 8 + 0.2f, c = cos(a), d = sin(a); n = 0; for (int i = 0; i <= 12; i++) { float f = i / 12f * 1.0f, g = f * PI / 2, R = r * (float) Math.pow(Math.max(0, cos(g)), 0.62f), y = r * 1.12f * (float) Math.pow(Math.max(0, sin(g)), 0.85f); to(c * (R + rattle * sin(f * 9 + j)) - d * rattle * sin(f * 7), y - 0.35f * (1 - f), d * (R + rattle * sin(f * 9 + j)) + c * rattle * sin(f * 7)); } ROUND = 170 * j; float s = whole() * (0.05f + 0.95f * ease(grow)); chain(m, u, 0, s, 0); if (grow < 1) tip(m, ARROW, s, 0.018f * r, 0); }
        for (int j = 0; j < 2; j++) { float in = ease((t - 6 - 2 * j) / 6), g = j == 0 ? 0.34f : 0.86f, R = r * (float) Math.pow(Math.max(0, cos(g)), 0.62f) * 1.04f, y = r * 1.12f * (float) Math.pow(Math.max(0, sin(g)), 0.85f); if (in <= 0) break; n = 0; for (int i = 0; i <= 40; i++) { float a = (j == 0 ? 1 : -1) * (TAU * in * i / 40 + 0.4f); to(cos(a) * (R + rattle * sin(a * 5)), y - 0.10f * r * Math.abs(sin(a * 4 - 0.8f)) + 0.08f, sin(a) * (R + rattle * sin(a * 5))); } ROUND = 1500; chain(m, u * 0.92f, 0, whole(), 0); }
        n = 0; for (int j = 0; j < 8; j++) { float a = TAU * j / 8 + 0.2f, X = cos(a) * r, Z = sin(a) * r; slabs(m, X, Z, 0.45f, t - 0.3f * j * 0, dur, 3, 0.36f, 10 + j); if (t < 12) sparks(m, X, 0.3f, Z, 0, 0.8f, 0, t - 1, 8, 4, 0.2f, 0.8f, 30 + j); } ringDust(m, 0, 0, r, t, 14, 18, 5); if (t > 9 && end < 0) sparks(m, 0, r * 1.1f, 0, 0, -0.2f, 0, t - 20 * now, 10, 14, 0.24f, 1, now + 50); if (end > 0) ringDust(m, 0, 0, r * 0.9f, end - 4, 9, 14, 6);
    }
    // ------------------------------------------------------------------ Magic Binding Iron Chain Formation
    /** Three chains with arrow heads wind round one another on their way. */
    private static void weave(MagicMesh m, float t, float dur, float len) {
        float head = clamp(t / 4.2f), gone = smooth((t - 3.6f) / 4.4f); if (gone >= 1) return; for (int j = 0; j < 3; j++) { n = 0; for (int i = 0; i <= 26; i++) { float f = head * i / 26, a = TAU * j / 3 + f * 9 - t * 0.35f, o = Math.min(0.62f, 0.09f * len) * sin(clamp(f * 1.02f) * PI) + 0.08f; to(mix(HX - 0.1f, len, f), (HY - 0.12f) * (1 - f) + sin(a) * o, (HZ + 0.1f) * (1 - f) + cos(a) * o, mix(0.6f, 1, smooth(f * 2))); } float s = whole(); ROUND = 330 * j + 160; chain(m, 0.25f, 0.2f + s * gone, s, 0); if (t < 6) tip(m, ARROW, s, 0.046f, t * 0.4f); }
        n = 0; if (head < 1) speed(m, len * head, 0, 0, 1, 3, t, 9, 1); sparks(m, HX, HY, HZ, 1, 0.2f, 0, t, 7, 10, 0.24f, 0.7f, 5);
    }
    /** Round and round the chest, tight, layer on layer; then the ends run out like tent ropes and bite into the ground. */
    private static void formation(MagicMesh m, float t, float dur, float r) {
        float wind = clamp(t / 5.5f), in = ease((t - 2) / 4), bite = clamp((t - 5) / 2.6f), end = t - dur + 11; int beat = (int) ((t - 8) / 20); float b = t - 8 - 20 * beat, pull = t < 8 ? 0 : (float) Math.exp(-b * 0.4f), hum = pull * 0.05f * sin(t * 5); if (end > 0) { FALL = end; RUN = 0.05f; SINK = smooth((end - 5) / 5); pull = 0; }
        n = 0; int k = 60; for (int i = 0; i <= k; i++) { float f = i / (float) k * wind, a = f * TAU * 4.0f + 0.7f, o = (mix(1.75f, 1, in) - 0.05f * pull) * (own(m, 0, 0) ? 5.2f : 1), lay = 0.03f * sin(f * 23); to(cos(a) * (0.36f + lay) * o, 0.74f + 0.86f * f + 0.04f * sin(a * 1.5f + 1) + 0.9f * (1 - in) * (1 - f), sin(a) * (0.60f + lay) * o); } ROUND = 420; chain(m, 0.20f, 0, whole(), 0);
        for (int j = 0; j < 5; j++) { float a = TAU * j / 5 + 0.62f, R = r * (1.12f + 0.25f * rnd(j, 6)), c = cos(a), d = sin(a), y = 0.95f + 0.16f * (j % 3), q = bite * bite; if (bite <= 0) break; n = 0; for (int i = 0; i <= 12; i++) { float f = i / 12f * q, sag = (1 - smooth((t - 7.6f) / 1.2f)) * 0.5f * sin(f * PI) + hum * sin(f * PI * 3); to(c * mix(own(m, 0, 0) ? 1.95f : 0.34f, R, f), mix(y, 0.05f, f) + sag, d * mix(own(m, 0, 0) ? 1.95f : 0.55f, R, f)); } ROUND = 1350; float s = whole(); chain(m, 0.21f, 0.05f, s, 0); if (end < 0) { along(s, 0.1f); aim(m, ARROW, AX - TX * 0.42f, AY - TY * 0.42f + 0.02f, AZ - TZ * 0.42f, TX, TY, TZ, 0, 0.040f, WHITE); } float X = c * R, Z = d * R, e = t - 7.6f; scar(m, X, Z, 0.75f, e, 1 - smooth(end / 8), 5, j + 3); if (e > 0 && e < 12) { sparks(m, X, 0.1f, Z, 0, 0.7f, 0, e, 9, 5, 0.2f, 0.7f, j + 20); ringDust(m, X, Z, 0.6f, e, 9, 3, j + 30); } }
        n = 0; if (t < 7) ringDust(m, 0, 0, 1.2f, t, 9, 8, 3); flash(m, 0, 1.2f, 0, 0.9f, t - 8, HOT, AMBER, 5); if (t > 8 && end < 0) sparks(m, 0, 1.2f, 0, 0, 0.2f, 0, b, 9, beat == 0 ? 18 : 8, 0.2f, 0.7f, beat + 40);
    }
    // ------------------------------------------------------------------ Chain Reckoning: every chain he ever made
    /** They leap out of the ground all round like sea snakes and dive back into it. */
    private static void serpents(MagicMesh m, float t, float dur, float r) {
        for (int j = 0; j < 9; j++) { float a = TAU * (j + 0.4f * rnd(j, 3)) / 9, R = r * (0.42f + 0.42f * rnd(j, 4)), wide = 1.5f + 1.1f * rnd(j, 5), high = 2.6f + 2.6f * rnd(j, 6), e = t - 3.5f * rnd(j, 7), way = j % 2 == 0 ? 1 : -1; if (e < 0) continue; float c = cos(a), d = sin(a), cx = c * R, cz = d * R; n = 0; for (int i = 0; i <= 18; i++) { float f = i / 18f, g = f * PI, w = 0.35f * sin(f * 8 + j - t * 0.2f); to(cx - d * way * cos(g) * -wide + c * w, -0.7f + high * (float) Math.pow(Math.max(0, sin(g)), 0.8f), cz + c * way * cos(g) * -wide + d * w); }
            float s = whole(), go = ease(e / 9) * 1.02f, tail = smooth((t - dur + 15) / 14); ROUND = 160 * j; chain(m, 0.44f, s * tail, s * Math.min(1, go), 0); if (go < 0.97f) tip(m, j % 3 == 0 ? SPEAR : ARROW, s * go, j % 3 == 0 ? 0.066f : 0.075f, e * 0.2f); at(0); float X = AX, Z = AZ; at(s); slabs(m, X, Z, 0.55f, e, dur - 3, 4, 0.45f, j * 3); slabs(m, AX, AZ, 0.5f, e - 6, dur - 9, 4, 0.36f, j * 3 + 1); if (e < 12) ringDust(m, X, Z, 1, e, 10, 3, j); if (e > 5.5f && e < 16) { ringDust(m, AX, AZ, 0.9f, e - 5.5f, 9, 3, j + 9); sparks(m, AX, 0.2f, AZ, 0, 0.9f, 0, e - 5.5f, 9, 4, 0.26f, 0.9f, j + 40); } }
        n = 0;
    }
    /** One goes through the foe and out behind him. */
    private static void run(MagicMesh m, float t, float dur, float len) {
        float far = len + 2.6f, x = Math.max(0.8f, far * clamp(t / 4.4f)), e = t - 4.4f, end = t - 9; for (int i = 0; i <= 24; i++) { float f = i / 24f, X = mix(HX, x, f), o = 0.5f * (1 - smooth((t - 2) / 3)) * sin(f * PI) * clamp((x - 1) / 4); to(X, HY * clamp(1 - X / len) + sin(f * 10 - t) * o, HZ * clamp(1 - X / len) + cos(f * 10 - t) * o); } if (end > 0) { FALL = end; RUN = 0.05f; SINK = smooth((t - dur + 5) / 5); }
        float s = whole(); ROUND = 260; chain(m, 0.32f, 0.2f, s, 0); if (end < 0) tip(m, ARROW, s, 0.062f, t * (e < 0 ? 0.4f : 0)); n = 0; if (e < 0) speed(m, x, 0, 0, 0.4f, 2.6f, t, 5, 1); float h = t - len / far * 4.4f; flash(m, len, 0, 0, 0.7f, h, HOT, AMBER, 3); sparks(m, len, 0, 0, 0.8f, 0.2f, 0, h, 8, 8, 0.28f, 0.9f, 4);
    }
    /** Two crossed over the chest, pulled tight from both sides. */
    private static void crossed(MagicMesh m, float t, float dur, float p) {
        float in = ease(t / 3), end = t - dur + 8, pull = (float) Math.exp(-Math.max(0, t - 3) * 0.35f) * 0.05f * sin(t * 4); if (end > 0) { FALL = end; RUN = 0.2f; SINK = smooth((end - 4) / 4); }
        for (int j = 0; j < 2; j++) { n = 0; for (int i = 0; i <= 34; i++) { float f = i / 34f, a = (j == 0 ? 1 : -1) * (f - 0.5f) * TAU * 1.12f, o = mix(1.9f, 1, in) + pull; to(cos(a) * 0.40f * o, 0.18f + (j == 0 ? 0.42f : -0.42f) * sin(a * 0.5f + 0.4f) * 1.1f, sin(a) * 0.64f * o); } ROUND = 700; chain(m, 0.205f, 0, whole(), 0); }
        n = 0; flash(m, 0, 0.2f, 0, 0.8f * p, t - 2.6f, HOT, AMBER, 6); sparks(m, 0, 0.2f, 0, 0, 0.3f, 0, t - 2.6f, 9, 10, 0.24f, 0.8f, 7); ringDust(m, 0, 0, 1.1f, t, 9, 5, 8);
    }
    // ------------------------------------------------------------------ Hooked Chain: swung wide, caught, dragged home
    private static void hook(MagicMesh m, float t, float dur, float len) {
        float reach = Math.max(1.5f, len / 1.6f), q = clamp(t / reach), e = t - reach, home = e < 1.2f ? 0 : smooth((e - 1.2f) / 9), x = mix(len * q, 2.8f, home), side = Math.min(2.2f, 0.22f * len + 0.5f), end = t - dur + 6; if (e < 0) x = Math.max(1.5f, x);
        for (int i = 0; i <= 26; i++) { float f = i / 26f, X = mix(HX, x, f), b = X / Math.max(1, len), arc = side * sin(b * PI) * (1 - smooth(e / 1.5f)); to(X, HY * (1 - f) + 0.18f * sin(f * 9 - t * 0.8f) * (1 - smooth(e / 1.5f)) - (e > 0 ? 0 : 0.2f * sin(f * PI)), HZ * (1 - f) + arc * (1 - 0.25f * f), mix(0.6f, 1.1f, smooth(f * 2.5f))); } if (end > 0) { FALL = end; RUN = 0.05f; SINK = smooth((end - 2) / 4); }
        float s = whole(); chain(m, 0.31f, 0.2f, s, 0); if (end < 0) { along(s, 0.2f); aim(m, GAFF, AX - TX * 0.5f, AY - TY * 0.5f, AZ - TZ * 0.5f, TX, TY, TZ, PI, 0.060f * mix(0.5f, 1, smooth((x - 1.5f) / 3)), WHITE); } if (e < 3) { n = 0; float h = Math.min(q, 1); for (int i = 0; i <= 18; i++) { float f = Math.max(0, h - 0.55f) + Math.min(0.55f, h) * i / 18; to(len * f, 0, side * sin(f * PI) * 0.8f + 0.5f, 0.25f + 0.75f * i / 18); } smear(m, len * 0.5f, 0, -1, smooth(e / 3), WHITE); }
        n = 0; flash(m, len, 0, 0, 0.75f, e, HOT, AMBER, 3); sparks(m, len, 0, 0, -1, 0.3f, 0, e, 10, 18, 0.26f, 0.9f, 4); if (home > 0 && home < 1) for (int i = 0; i < 5; i++) { float g = x + 0.3f + 0.5f * i; dust(m, g, G + 0.2f, 0.4f * sin(i * 2.1f), 0.25f + 0.10f * i, i, 0.5f * (1 - i / 5f)); }
    }
    // ------------------------------------------------------------------ Chain Whirl: two weights round him, wider with every turn
    private static void whirl(MagicMesh m, float t, float dur, float r) {
        float open = smooth(t / 7), end = t - dur + 9, T = Math.min(t, dur - 9), spin = 1.2f * T - 0.015f * T * T; if (end > 0) { FALL = end; RUN = 0.2f; SINK = smooth((end - 4) / 5); }
        for (int j = 0; j < 2; j++) { float a0 = spin + PI * j, R = r * (0.25f + 0.72f * open); n = 0; for (int i = 0; i <= 26; i++) { float f = i / 26f, a = a0 - (1 - f) * -1.5f - 1.5f, d = mix(0.45f, R, f); to(cos(a) * d, 0.95f + 0.35f * f * open * (j == 0 ? 1 : -0.9f) + 0.06f * sin(f * 12 - t), sin(a) * d); } float s = whole(); ROUND = 800; chain(m, 0.30f, 0, s, 0); at(s); float X = AX, Y = AY, Z = AZ; if (end < 0) tip(m, SPEAR, s, 0.050f, 0);
            if (end < 3) { n = 0; for (int i = 0; i <= 26; i++) { float f = i / 26f, a = a0 - 2.5f * open * (1 - f); to(cos(a) * (R + 1.0f), Y, sin(a) * (R + 1.0f), 0.3f + 1.7f * f); } smear(m, 0, 0.8f, 0, smooth((t - dur + 13) / 9), WHITE); } if (end < 0 && t > 2) sparks(m, X, Y, Z, -sin(a0), 0, cos(a0), frac(t / 4) * 4, 4, 5, 0.25f, 0.8f, (int) (t / 4) + 9 * j); }
        n = 0; for (int i = 0, k = m.some(14, 7); i < k; i++) { float a = spin - 0.42f * i, q = frac(t * 0.05f + i / 14f), d = r * (0.25f + 0.72f * open) * (0.8f + 0.3f * q); if (t > dur - 2) break; dust(m, cos(a) * d, 0.15f + 0.6f * q, sin(a) * d, 0.35f + 0.5f * q, i, 0.55f * (1 - q) * open * (1 - smooth(end / 7))); } scar(m, 0, 0, r * 0.5f, t, 0.6f * (1 - smooth(end / 7)), 6, 4);
    }
    // ------------------------------------------------------------------ Chain Downpour: they fall out of the sky, stand taut for a breath, and let go
    private static void downpour(MagicMesh m, float t, float dur, float r) {
        int many = 20; for (int i = 0; i < many; i++) { float T = i < 7 ? 0.5f * i : 1 + Math.max(2.8f, (dur - 24) / many) * (i + 0.6f * rnd(i, 3)), e = t - T; if (e < 0 || e > 20) continue; float a = i * 2.399f + 0.5f * rnd(i, 4), d = r * 0.90f * (float) Math.sqrt((i % 11 + 0.6f) / 11), X = cos(a) * d, Z = sin(a) * d, high = 8.5f, lx = 0.9f * (rnd(i, 5) - 0.5f), lz = 0.9f * (rnd(i, 6) - 0.5f), f = clamp(e / 2.6f), y = high * (1 - f * f), hum = e > 2.6f ? 0.16f * (float) Math.exp(-(e - 2.6f) * 0.6f) * sin(e * 4) : 0; 
            n = 0; for (int k = 0; k <= 10; k++) { float g = k / 10f; to(X + lx * high * 0.35f * (1 - g) * (1 - 0) + hum * sin(g * PI * 2), mix(high + 1.5f, y, g), Z + lz * high * 0.35f * (1 - g) + hum * cos(g * 5), smooth(g * 3)); } FALL = -1; if (e > 8) { FALL = e - 8; RUN = 0.35f; SINK = smooth((e - 15) / 5); } else SINK = 0; float s = whole(); ROUND = 260; chain(m, i < 7 ? 0.62f : 0.42f, 0, s, 0); if (e < 17) { float k = 0.062f * (1 - smooth((e - 12) / 5)); aim(m, ARROW, X - lx * 0.3f, y + 0.75f, Z - lz * 0.3f, -lx * 0.35f, -1, -lz * 0.35f, i, k, WHITE); }
            float h = e - 2.6f; if (h > 0) { scar(m, X, Z, 1.0f, h, 1 - smooth((e - 14) / 6), 5, i); if (h < 14) { slabs(m, X, Z, 0.42f, h, 14, 3, 0.32f, i + 5); ringDust(m, X, Z, 0.9f, h, 9, 3, i + 6); sparks(m, X, 0.15f, Z, 0, 0.8f, 0, h, 8, 5, 0.24f, 0.9f, i + 7); } } }
        n = 0;
    }
    // ------------------------------------------------------------------ Prison of a Thousand Links
    /** Seven and a half seconds long the great chains break out round him and stand up like cobras; then all of them throw themselves on the middle, pull tight into one knot over it, and wring it three times before it bursts. */
    private static void prison(MagicMesh m, float t, float dur, float r) {
        float hit = Math.min(151, dur * 0.62f), e = t - hit, k0 = Math.min(1, r / 16), knot = 7.2f * k0, end = t - dur + 26; int many = 10; if (end > 0) { FALL = end; RUN = 0.10f; SINK = smooth((end - 15) / 11); }
        for (int j = 0; j < many; j++) {
            float T = hit * (0.04f + 0.052f * j), g = t - T; if (g < 0) continue; float a = TAU * ((j * 3) % many + 0.25f * rnd(j, 3)) / many, c = cos(a), d = sin(a), R = r * (0.84f + 0.12f * rnd(j, 4)), up = smooth(g / 34), high = (8.5f + 3.5f * rnd(j, 5)) * k0 * up, sway = sin(t * 0.055f + j * 1.7f), rear = smooth((t - hit + 16) / 13), go = clamp((t - hit + 2.5f) / 4.5f); go = go * go;
            float beat = 0; for (int i = 0; i < 3; i++) { float b = e - 12 - 11 * i; if (b > 0) beat = 0.35f * (float) Math.exp(-b * 0.35f) * sin(b * 2.2f); }
            n = 0; for (int i = 0; i <= 26; i++) { float f = i / 26f, lean = f * f, x1 = R + (1.6f * rear - 5.0f * lean * (1 - 0.7f * rear)) * f * k0, y1 = -1.2f + (high + 1.2f + 2.2f * rear * k0) * (float) Math.sin(Math.min(1, f * 1.12f) * PI * 0.60f), s1 = (1.5f * sway * f * f + 0.6f * sin(f * 7 + t * 0.08f + j)) * k0 * up, gx = mix(R, 0, f), gy = mix(-0.8f, knot, (float) Math.pow(f, 0.82f)) + 0.6f * beat * sin(f * PI), gs = beat * sin(f * PI * 2); to(c * mix(x1, gx, go) - d * mix(s1, gs, go), mix(y1, gy, go), d * mix(x1, gx, go) + c * mix(s1, gs, go)); }
            ROUND = 100 * j; float s = whole(), u = 0.98f * k0; chain(m, u, 0, s * Math.min(1, 0.06f + up), 0); if (go < 1) { along(s * Math.min(1, 0.06f + up), 0.4f); float z = 0.16f * k0; aim(m, j % 3 == 1 ? SPEAR : ARROW, AX - TX * z, AY - TY * z, AZ - TZ * z, TX, TY, TZ, 0, j % 3 == 1 ? 0.15f * k0 : 0.19f * k0, WHITE); }
            slabs(m, c * R, d * R, 1.0f * k0, g, dur - T - 8, 5, 1.05f * k0, j * 2 + 3); if (g < 16) ringDust(m, c * R, d * R, 2, g, 15, 4, j);
        }
        // the knot
        if (e > 0.5f) { float in = ease((e - 0.5f) / 3), wring = 0; for (int i = 0; i < 3; i++) wring += smooth((e - 12 - 11 * i) / 2); for (int j = 0; j < 3; j++) { n = 0; float o = (2.2f - 0.28f * wring) * in * k0; for (int i = 0; i <= 24; i++) { float a = TAU * i / 24, X = cos(a) * o, Y = sin(a) * o, q = j * 1.05f + 0.35f * wring, l = 0.9f * j - 0.6f; to(X * cos(q), knot + Y * cos(l) + X * sin(q) * sin(l), X * sin(q) * cos(l) - Y * sin(l)); } ROUND = 0; chain(m, 0.98f * k0, 0, whole(), 0); } }
        n = 0; flash(m, 0, knot, 0, 5 * k0, e - 1.2f, HOT, AMBER, 7); sparks(m, 0, knot, 0, 0, 0.1f, 0, e - 1.2f, 22, 34, 0.75f, 2.6f, 5); for (int i = 0; i < 3; i++) { float b = e - 12 - 11 * i; sparks(m, 0, knot, 0, 0, 0, 0, b, 12, 16, 0.6f, 2.2f, i + 60); ringDust(m, 0, 0, r * 0.5f, b, 11, 10, i + 70); }
        scar(m, 0, 0, r * 0.95f, t / hit * 2.5f, 1 - smooth((t - dur + 12) / 12), 12, 4); if (e > 0) { ringDust(m, 0, 0, r * 0.75f, e, 20, 22, 8); rubble(m, 0, 0, e, 40, 16, r * 0.8f, 4, 0.30f, 9); } if (end > 0) { ringDust(m, 0, 0, r * 0.7f, end - 12, 13, 20, 77); sparks(m, 0, knot, 0, 0, 0.2f, 0, end, 14, 22, 0.6f, 2, 78); }
    }

    // ------------------------------------------------------------------ Chain Armament: chains come up out of the ground, wind round both fists and across the chest, and stay there
    private static final float PIXEL = 0.9375f / 16;
    /** A point of the path on the body, in pixels of the player's model: {@code f} forward, {@code u} up from the feet, {@code s} to the right; the upper body leans when they sneak. */
    private static void on(float f, float u, float s) { if (SITE.caster && SITE.sneaks) { float a = u - 20.8f; to((f * 0.878f + a * 0.479f) * PIXEL, (20.8f - f * 0.479f + a * 0.878f) * PIXEL, s * PIXEL); } else to(f * PIXEL, u * PIXEL, s * PIXEL); }
    /** How far forward an arm is swung now, as the game does it. */
    private static float swung(int side) { CastSite s = SITE; if (!s.caster) return 0; float a = cos(s.step * 0.6662f) * s.stride, h = 1 - s.blow; return (side > 0 ? a + sin((1 - h * h * h * h) * PI) * 1.2f : -a) - (s.sneaks ? 0.4f : 0); }
    private static void armament(MagicMesh m, float t, float dur) {
        float end = t - dur + 12; boolean own = own(m, 0, 0); if (end > 0) { FALL = end; RUN = 0.6f; SINK = smooth((end - 7) / 5); }
        for (int side = -1; side < 2; side += 2) {
            float up = ease((t - (side > 0 ? 0 : 1.5f)) / 7);
            if (t < 12) { n = 0; float gone = smooth((t - 5) / 6); for (int i = 0; i <= 12; i++) { float f = i / 12f, a = side * (1.4f + 2.2f * f); if (own) to(2.4f - 1.4f * f, 0.45f + 0.70f * f, side * (1.5f - 0.75f * f)); else to(cos(a) * (1.5f - 0.9f * f), 1.0f * f * f, sin(a) * (1.5f - 0.9f * f)); } float s = whole() * Math.min(1, up * 1.3f); chain(m, 0.15f, whole() * gone, s, 0); if (gone < 0.5f) tip(m, SPEAR, s, 0.026f, 0); }      // the chain on its way up
            if (own) continue;
            float a = swung(side), c = cos(a), d = sin(a), x = side * (SITE.caster && SITE.slim ? 5.5f : 6), low = SITE.caster && SITE.sneaks ? 18.8f : 22; n = 0;      // round the forearm, down over the fist
            for (int i = 0; i <= 28; i++) { float f = i / 28f, g = side * TAU * i / 8 + 0.4f, w = 1 / Math.max(Math.abs(cos(g)), Math.abs(sin(g))), r = 2.9f * Math.min(w, 1.22f), F = r * cos(g), U = -3.2f - 7.2f * f; to((F * c - U * d) * PIXEL, (low + F * d + U * c) * PIXEL, (x + r * sin(g)) * PIXEL); }
            ROUND = 700; chain(m, 0.105f, 0, whole() * smooth((t - 4) / 8), 0);
        }
        if (!own) for (int side = -1; side < 2; side += 2) {      // two chains cross on the chest and on the back
            float in = smooth((t - 7 - (side > 0 ? 0 : 1.5f)) / 7); if (in <= 0) continue; n = 0; float o = side > 0 ? 0 : 0.7f;
            on(3 + o, 12.5f, -4.2f * side); on(3.2f + o, 18.5f, 0); on(3 + o, 24, 3.4f * side); on(0, 25.2f + o, 3.9f * side); on(-3 - o, 24, 3.4f * side); on(-3.2f - o, 18.5f, 0); on(-3 - o, 12.5f, -4.2f * side); on(0, 11.8f, -5 * side); on(3 + o, 12.5f, -4.2f * side);
            ROUND = 700; chain(m, 0.115f, 0, whole() * in, 0);
        }
        n = 0; if (t < 14) ringDust(m, 0, 0, 1.2f, t, 14, 12, 21); if (own) return;
        for (int side = -1; side < 2; side += 2) sparks(m, 0.1f, 0.75f, 0.36f * side, 0.2f, 0.4f, side, t - 12, 7, 10, 0.16f, 0.8f, 40 + side); if (end > 0) sparks(m, 0.15f, 1.1f, 0, 0.6f, 0.4f, 0, end, 7, 12, 0.18f, 0.8f, 44);
    }
}
