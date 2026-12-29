package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Butoh Magic: the temple's water dance. Sleeves of sea water, the treasure blades, the dancer and his after-images, the Sea God. */
final class HqButoh extends MagicArt {
    private static final String[] PAGES = {"butoh_strike", "butoh_flowing_blade", "butoh_rhythm_wave", "butoh_sea_god_slash", "butoh_ebb_step", "butoh_trance_dance", "butoh_tidal_veil", "butoh_undertow",
        "butoh_metronome_field", "butoh_sea_god_descent", "butoh_seabed_hymn", "butoh_dance", "butoh_dash_deflect", "butoh_hand_sway", "butoh_heel_stamp", "butoh_mirror_step", "butoh_serpent_arm", "butoh_echo_step", "butoh_crescendo"};
    private static final int STRIKE = 0, BLADE = 1, RHYTHM = 2, SLASH = 3, EBB = 4, TRANCE = 5, VEIL = 6, UNDERTOW = 7, METRONOME = 8, DESCENT = 9, HYMN = 10, DANCE = 11, DEFLECT = 12, SWAY = 13, STAMP = 14, MIRROR = 15, SERPENT = 16, ECHO = 17, CRESCENDO = 18;
    @Override String[] pages() { return PAGES; }
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        clear(); G = -1.55f; switch (spell) { case STRIKE -> strike(m, t, dur, len); case BLADE -> flowing(m, t, dur); case SLASH -> slash(m, t, dur, len); case EBB -> ebb(m, t, dur, len); case DEFLECT -> deflect(m, t, dur, len); case SWAY -> sway(m, t, dur); case MIRROR -> mirror(m, t, dur, len); case SERPENT -> serpent(m, t, dur, len); default -> { return false; } } return true;
    }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        clear(); G = 0.03f; switch (spell) { case RHYTHM -> rhythm(m, t, dur, r); case EBB -> afterTide(m, t, dur); case TRANCE -> trance(m, t, dur, r); case VEIL -> veil(m, t, dur, r); case UNDERTOW -> { if (r < 3) surge(m, t, dur, r); else undertow(m, t, dur, r); } case METRONOME -> metronome(m, t, dur, r); case DESCENT -> { if (r < 4) godFalls(m, t, dur, r); else godComes(m, t, dur, r); } case HYMN -> hymn(m, t, dur, r); case DANCE -> footwork(m, t, dur, r); case STAMP -> stamp(m, t, dur, r); case ECHO -> echo(m, t, dur, r); case CRESCENDO -> crescendo(m, t, dur, r); default -> { return false; } } return true;
    }
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        clear(); G = -0.95f; switch (spell) { case STRIKE -> knot(m, t, dur); case SLASH -> cross(m, t, dur); case DEFLECT -> parry(m, t, dur); case DANCE -> dodge(m, t, dur); default -> { return false; } } return true;
    }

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
    private static final PaintFigure DANCER = figure("butoh_dancer"), HAND = figure("butoh_hand"), SWORD = figure("butoh_sword"), FOOT = figure("butoh_foot"), METRO = figure("butoh_metronome"), PILLAR = figure("butoh_pillar"), GATE = figure("butoh_gate"), GOD = figure("butoh_god");
    private static PaintFigure figure(String name) { return new PaintFigure(name, KIT); }
    private static void clear() { n = 0; g = 0; TEAR = 0; HAIR = 0.72f; MAT = 0; PaintFigure.rest(); }
    private static final int W0 = 0xFFFFFFFF, AQUA = 0xFF34AEEE, DEEPB = 0xFF1650AE, FOAM = 0xFFEEFAFF, CORAL = 0xFFF86A78, GOLDW = 0xFFFFD868, SUN = 0xFFF6FCFF, DARK = 0xFF334470;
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
    // ------------------------------------------------------------------ pieces
    private static void box(MagicMesh m, float x, float y, float z, float yaw, float a, float b, float c, int tone) { float co = cos(yaw), si = sin(yaw); block(m, x, y, z, co, 0, si, 0, 1, 0, a, b, c, OWN, OWN, tone); }
    private static float fade(float t, float dur, float n) { return 1 - clamp((t - dur + n) / n); }
    private static void line(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float bow, float upto, float w, int mat, float t, int salt) { if (upto < 0.04f || w < 0.006f) return; n = 0; int c = m.some(12, 8); for (int i = 0; i <= c; i++) { float q = upto * i / c; to(mix(x0, x1, q), mix(y0, y1, q) + bow * sin(PI * q), mix(z0, z1, q), w * (0.3f + 0.7f * sin(PI * (0.08f + 0.84f * i / c)))); } MAT = mat; rope(m, 3, t, 0.05f, salt, W0, true); MAT = 0; }
    private static void ring(MagicMesh m, float x, float y, float z, float R, float w, int mat) { if (w < 0.008f) return; MAT = mat; hoop(m, x, y, z, 0, 1, 0, R, 0.04f, 6, 0, w * (own(m, x, z) ? 0.45f : 1)); MAT = 0; }
    private static void facing(MagicMesh m, float R, float w, int mat) { if (w < 0.008f) return; float ex = m.eye(0), ez = m.eye(2), l = 1 / Math.max(1e-4f, far(ex, 0, ez)); MAT = mat; hoop(m, 0, 0.1f, 0, -ex * l, 0, -ez * l, R, 0.03f, 6, 0, w); MAT = 0; }
    private static void rays(MagicMesh m, float x, float y, float z, float e, float R, int many, float w, int mat, int mat2, float t) { if (e < 0 || e > 12) return; float ex = m.eye(2) - z, ez = x - m.eye(0), l = 1 / Math.max(1e-4f, far(ex, 0, ez)); ex *= l; ez *= l; float q = ease(clamp(e / 5)); for (int i = 0; i < many; i++) { float a = TAU * i / many + 0.3f, c = cos(a), s = sin(a), d0 = R * (0.3f + 0.6f * q), d1 = R * (0.5f + (i % 2 == 0 ? 1.0f : 0.6f) * q); line(m, x + ex * c * d0, y + s * d0, z + ez * c * d0, x + ex * c * d1, y + s * d1, z + ez * c * d1, 0, 1, w * (1 - clamp((e - 4) / 8)), i % 2 == 0 ? mat : mat2, t, i); } }
    private static void cubes(MagicMesh m, float x, float y, float z, float e, float life, int many, float speed, int tone, int salt) { if (e < 0 || e >= life) return; for (int i = 0, k = m.some(many, many / 2); i < k; i++) { float a = TAU * rnd(i, salt), up = rnd(i, salt + 1) * 2 - 1, fl = (float) Math.sqrt(1 - up * up), d = speed * e * (0.4f + rnd(i, salt + 2)), s = 0.085f * (1 - e / life); box(m, x + cos(a) * fl * d, y + up * d - 0.006f * e * e, z + sin(a) * fl * d, a + e * 0.3f, s, s, s, i % 3 == 0 ? SUN : tone); } }
    private static int tone(int rgb, float k) { return (k >= 0.999f ? 255 : (int) (clamp(k) * 19)) << 24 | rgb & 0xFFFFFF; }
    private static float near(MagicMesh m, float x, float z) { return ease(clamp((far(x - m.eye(0), 0, z - m.eye(2)) - 1.5f) / 1.3f)); }
    /** The temple dancer in a moment of the dance. */
    private static void dancer(MagicMesh m, float x, float y, float z, float size, float yaw, float pose, int rgb, float keep) {
        keep *= near(m, x, z); if (keep <= 0.03f) return; float a = sin(pose), b = cos(pose); PaintFigure.rest();
        PaintFigure.bend(1, 0.12f * b, 0.45f * a, 0.10f * a); PaintFigure.bend(2, 0.10f, -0.35f * a, 0.18f * b); PaintFigure.bend(3, -0.3f - 0.9f * clamp(b), 0, -1.45f - 0.85f * a); PaintFigure.bend(4, -0.5f - 0.9f * clamp(-b), 0, 1.15f - 0.8f * a); PaintFigure.bend(5, 0.2f - 0.75f * clamp(a), 0, -0.12f); PaintFigure.bend(6, -0.2f - 0.75f * clamp(-a), 0, 0.12f); PaintFigure.bend(7, 0.4f + 0.3f * b, 0.3f * a, 0);
        DANCER.draw(m, x, y, z, size, yaw, 0, -99, 99, 0.25f, tone(rgb, keep)); PaintFigure.rest(); }
    private static void prop(MagicMesh m, PaintFigure f, float x, float y, float z, float size, float yaw, float tip, float keep) { if (keep <= 0.03f || size <= 0.002f) return; PaintFigure.rest(); f.draw(m, x, y, z, size, yaw, tip, -99, 99, 0.1f, tone(W0, keep)); }
    /** A sleeve of water on a circle round c: u and v span its plane, from angle a0 to a1. */
    private static void sweep(MagicMesh m, float cx, float cy, float cz, float ux, float uy, float uz, float vx, float vy, float vz, float R, float a0, float a1, float w, int mat, float t) {
        if (w < 0.01f || a1 - a0 < 0.05f) return; n = 0; int c = m.some(14, 9); for (int i = 0; i <= c; i++) { float a = mix(a0, a1, i / (float) c), co = cos(a) * R, si = sin(a) * R; to(cx + ux * co + vx * si, cy + uy * co + vy * si, cz + uz * co + vz * si, w * (0.12f + 0.88f * sin(PI * (0.06f + 0.88f * i / c)))); } MAT = mat; rope(m, 3, t, 0.03f, mat, W0, true); MAT = 0; }
    /** A crown of water petals curling up and outwards round a circle. */
    private static void petals(MagicMesh m, float x, float y, float z, int many, float R, float H, float w, float open, float t) { if (open <= 0 || open >= 1) return; float up = sin(PI * clamp(open * 0.9f + 0.05f)); for (int i = 0, c = m.some(many, many / 2 + 1); i < c; i++) { float a = TAU * i / c, co = cos(a), si = sin(a), h = H * up * (i % 2 == 0 ? 1 : 0.65f), q = R * (0.5f + 0.5f * ease(open)); line(m, x + co * q * 0.75f, y, z + si * q * 0.75f, x + co * q * 1.25f, y + h, z + si * q * 1.25f, h * 0.25f, 1, w * (1 - open * open) * near(m, x + co * q, z + si * q), i % 3 == 0 ? 3 : i % 3 == 1 ? 1 : 0, t, i); } }
    private static void blade(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float size, float keep) { float h = (float) Math.sqrt(dx * dx + dz * dz); prop(m, SWORD, x, y, z, size, (float) Math.atan2(dx, dz), (float) -Math.atan2(dy, h), keep); }
    /** A flying crescent of the sea, its horns lying along the roll. */
    private static void moon(MagicMesh m, float x, float y, float z, float R, float roll, float w, int mat, float t) { float c = cos(roll), s = sin(roll); n = 0; for (int i = 0; i <= 10; i++) { float a = -1.35f + 2.7f * i / 10, u = sin(a) * R; to(x + (cos(a) - 0.7f) * R * 0.8f, y + u * s, z + u * c, w * sin(PI * (0.06f + 0.88f * i / 10))); } MAT = mat; rope(m, 3, t, 0.02f, mat, W0, true); MAT = 0; }

    // ------------------------------------------------------------------ the casts
    /** Dance Strike: a great hand of water is thrown from the shoulder, two sleeves winding after it. */
    private static void strike(MagicMesh m, float t, float dur, float len) { float L = Math.max(5, len), out = fade(t, dur, 4), x = Math.min(L, 2.2f + 1.7f * t), f = x / L, z = 1.5f * (1 - f) * (1 - f), y = -0.35f;
        prop(m, HAND, x, y, z, 0.026f + 0.012f * ease(clamp(t / 5)), PI / 2, PI / 2, out);
        for (int k = 0; k < 2; k++) { n = 0; for (int i = 0; i <= 14; i++) { float q = i / 14f, at = mix(Math.max(1.5f, x - 9), x - 0.5f, q), a = at * 1.1f - t * 0.6f + k * PI, rad = 0.75f * (1 - q * 0.5f); to(at, y + rad * sin(a), z + rad * cos(a), 0.17f * sin(PI * (0.06f + 0.88f * q)) * out); } MAT = k == 0 ? 1 : 3; rope(m, 3, t, 0.02f, k, W0, true); MAT = 0; }
        for (int i = 0; i < 3; i++) { float at = 3 + i * 3.5f, e = x - at; if (e > 0 && e < 7) { MAT = i % 2; hoop(m, at, y, 1.5f * (1 - at / L) * (1 - at / L), 1, 0, 0, 0.35f + e * 0.14f, 0, 6, t * 0.2f, 0.07f * (1 - e / 7)); MAT = 0; } }
        cubes(m, x - 1, y, z, t % 8, 8, 8, 0.09f, FOAM, 2); }
    private static void knot(MagicMesh m, float t, float dur) { float out = fade(t, dur, 7), o = ease(clamp(t / 4)), R = 1.0f + 0.7f * ease(clamp((t - 8) / 8));
        sweep(m, 0, 0.1f, 0, 1, 0, 0, 0, 0.45f, 0.9f, R, t * 0.3f, t * 0.3f + 5.2f * o, 0.2f * out, 1, t); sweep(m, 0, 0.1f, 0, 0, 0, 1, 0.9f, 0.45f, 0, R, t * 0.3f + 2, t * 0.3f + 2 + 5.2f * o, 0.18f * out, 0, t); sweep(m, 0, 0.1f, 0, 0.7f, 0, 0.7f, 0, 1, 0, R * 1.1f, -t * 0.3f, -t * 0.3f + 5.2f * o, 0.15f * out, 3, t);
        flash(m, 0, 0.1f, 0, 1.0f, t, SUN, AQUA, 2); petals(m, 0, G + 0.05f, 0, 10, 1.3f, 2.1f, 0.2f, clamp(t / 16), t); ring(m, 0, G + 0.1f, 0, 2.2f * ease(clamp(t / 10)), 0.22f * (1 - clamp(t / 16)), 3); cubes(m, 0, 0.1f, 0, t, 14, 14, 0.16f, AQUA, 3); }
    /** Flowing Water Blade: the blade turns round him, a rising cut from the right, then one back the other way. */
    private static void flowing(MagicMesh m, float t, float dur) { float out = fade(t, dur, 5);
        for (int k = 0; k < 2; k++) { float e = t - k * 9, s = k == 0 ? 1 : -1; if (e < 0 || e > 16) continue; float q = ease(clamp(e / 8)), a0 = s * 1.5f, a1 = mix(s * 1.5f, -s * 1.5f, q), R = 3.3f, w = 0.3f * (1 - clamp((e - 8) / 8)) * out;
            n = 0; int c = 14; for (int i = 0; i <= c; i++) { float a = mix(Math.max(-1.5f, Math.min(1.5f, a1 + s * 1.7f)), a1, i / (float) c); to(0.2f + cos(a) * R, -0.85f - s * sin(a) * 0.45f + k * 0.35f, sin(a) * R, w * (0.15f + 0.85f * i / c)); } if (e > 0.5f && e < 15) { MAT = k; rope(m, 3, t, 0.02f, k, W0, true); MAT = 0; }
            float bx = 0.2f + cos(a1) * R * 0.95f, bz = sin(a1) * R * 0.95f; blade(m, bx, -0.7f + k * 0.35f, bz, bx, 0, bz, 0.048f, out * (1 - clamp((e - 9) / 4)));
            sweep(m, 0.2f, -1.25f + k * 0.35f, 0, 1, 0, 0, 0, 0, 1, R * 0.75f, Math.min(a0, a1), Math.max(a0, a1), 0.11f * w * 3, 3, t); cubes(m, bx, -0.9f, bz, e - 4, 10, 8, 0.09f, FOAM, k); } }
    /** Sea God Slash: two treasure blades cut down on both sides and three crescents of the sea fly off in a fan. */
    private static void slash(MagicMesh m, float t, float dur, float len) { float L = Math.max(6, len), out = fade(t, dur, 4), cut = ease(clamp((t - 1) / 4));
        for (int k = -1; k <= 1; k += 2) { float a = mix(1.6f, -0.5f, cut); blade(m, 2.0f, -0.55f + sin(a) * 1.3f, k * 1.9f, cos(a), sin(a), -k * 0.2f, 0.055f, 1 - clamp((t - 9) / 5));
            sweep(m, 2.0f, -0.55f, k * 1.9f, 1, 0, 0, 0, 1, 0, 1.9f, a, mix(a, 1.6f, 1 - clamp((t - 6) / 5)), 0.24f * (1 - clamp((t - 8) / 5)), k < 0 ? 1 : 2, t); }
        float e = t - 4; if (e < 0) return; for (int k = -1; k <= 1; k++) { float x = Math.min(L, 2.5f + 1.6f * e), z = k * (x - 2.5f) * 0.26f * (1 - clamp((x - L * 0.6f) / (L * 0.4f)) * 0.8f); moon(m, x, -0.55f, z, k == 0 ? 1.25f : 0.95f, 1.57f + k * 0.55f, (k == 0 ? 0.26f : 0.2f) * out, k == 0 ? 1 : 0, t); moon(m, x - 0.9f, -0.55f, z, k == 0 ? 0.95f : 0.7f, 1.57f + k * 0.55f, 0.11f * out, 3, t); }
        cubes(m, Math.min(L, 2.5f + 1.6f * e) - 1.5f, -0.6f, 0, e % 7, 7, 10, 0.12f, FOAM, 5); }
    private static void cross(MagicMesh m, float t, float dur) { float out = fade(t, dur, 8), o = ease(clamp(t / 3)), ex = m.eye(2), ez = -m.eye(0), l = 1 / Math.max(1e-4f, far(ex, 0, ez)); ex *= l; ez *= l;
        for (int k = -1; k <= 1; k += 2) { float w = 0.36f * (1 - clamp((t - 6) / 9)); line(m, -ex * 2 * k, 0.1f - 1.0f, -ez * 2 * k, -ex * 2 * k + ex * 4 * k * o, 0.1f - 1.0f + 2.4f * o, -ez * 2 * k + ez * 4 * k * o, 0, 1, w, k < 0 ? 1 : 3, t, k + 2); }
        flash(m, 0, 0.2f, 0, 1.4f, t - 1, SUN, AQUA, 3); rays(m, 0, 0.2f, 0, t - 1, 1.4f, 10, 0.14f, 1, 3, t); ring(m, 0, G + 0.1f, 0, 3 * ease(clamp(t / 12)), 0.4f * (1 - clamp(t / 16)), 0); petals(m, 0, G + 0.05f, 0, 12, 1.6f, 1.9f, 0.19f, clamp((t - 2) / 15), t); cubes(m, 0, 0.3f, 0, t, 15, 18, 0.2f, FOAM, 6); }
    /** Ebb Step: the tide draws back the way he went, a curling lip at its head. */
    private static void ebb(MagicMesh m, float t, float dur, float len) { float L = Math.max(5, len), out = fade(t, dur, 5), x = Math.min(L, 2.0f + 1.4f * t);
        for (int k = -2; k <= 2; k++) { float z = k * 0.62f; n = 0; for (int i = 0; i <= 12; i++) { float q = i / 12f, at = mix(Math.max(1.4f, x - 8), x, q); to(at, G + 0.1f + 0.75f * q * q * q * (1 - Math.abs(k) * 0.2f) + 0.08f * sin(at * 2 - t), z + 0.15f * sin(at + k), (0.06f + 0.18f * q) * out); } MAT = (k & 1) == 0 ? 1 : 0; rope(m, 3, t, 0.02f, k + 3, W0, true); MAT = 0; }
        for (int i = 0; i < 6; i++) line(m, x + 0.1f, G + 0.8f, (i - 2.5f) * 0.5f, x - 0.5f, G + 0.35f, (i - 2.5f) * 0.55f, 0.5f, 1, 0.14f * out, 3, t, i);
        cubes(m, x, G + 0.9f, 0, t % 7, 7, 10, 0.1f, FOAM, 8); }
    /** Deflect Dash: the twin blades cross along the way; at its end a wheel of crescents whirls round him. */
    private static void deflect(MagicMesh m, float t, float dur, float len) { float L = Math.max(4, len), out = fade(t, dur, 4), x = Math.min(L, 2.2f + 2.2f * t);
        for (int k = -1; k <= 1; k += 2) { line(m, 1.6f, -0.55f + k * 0.55f, k * 1.3f, x, -0.55f - k * 0.55f, -k * 1.3f, 0, ease(clamp(t / 3)), 0.19f * out * (1 - clamp((t - 7) / 6)), k < 0 ? 1 : 3, t, k + 2); blade(m, x, -0.6f - k * 0.4f, -k * 1.2f, 1, 0, -k * 0.5f, 0.04f, out); }
        float e = t - 4; if (e < 0) return; for (int i = 0; i < 3; i++) { float a = e * 0.55f + TAU * i / 3; sweep(m, L, -0.45f + (i - 1) * 0.3f, 0, 1, 0, 0, 0, 0, 1, 1.6f, a, a + 1.6f, 0.2f * out, i == 1 ? 3 : 1, t); }
        ring(m, L, G + 0.1f, 0, 2.0f * ease(clamp(e / 6)), 0.18f * out, 0); }
    private static void parry(MagicMesh m, float t, float dur) { float out = fade(t, dur, 7), o = ease(clamp(t / 2)); for (int k = -1; k <= 1; k += 2) blade(m, 0, 0.2f - 0.5f * o, k * 0.6f * o, 0.2f, 0.8f, -k * 0.7f, 0.065f, out);
        flash(m, 0, 0.3f, 0, 1.0f, t - 1, SUN, AQUA, 2); rays(m, 0, 0.3f, 0, t - 1, 1.1f, 8, 0.12f, 3, 1, t); facing(m, 2.0f * ease(clamp(t / 7)), 0.2f * (1 - clamp(t / 13)), 1); facing(m, 1.3f * ease(clamp((t - 3) / 7)), 0.14f * (1 - clamp((t - 3) / 11)), 3); cubes(m, 0, 0.3f, 0, t, 13, 12, 0.18f, FOAM, 3); }
    /** Swaying Hand: a great hand of water drawn across the air in one slow arc, the water fanning out under it. */
    private static void sway(MagicMesh m, float t, float dur) { float out = fade(t, dur, 5), q = ease(clamp((t - 1) / (dur * 0.65f))), a = mix(-1.15f, 1.15f, q), R = 3.8f, hx = cos(a) * R, hz = sin(a) * R;
        prop(m, HAND, hx, -0.75f, hz, 0.033f * ease(clamp(t / 3)), PI / 2 - a, 0.35f, out);
        sweep(m, 0, -0.65f, 0, 1, 0, 0, 0, 0, 1, R, -1.15f, a - 0.12f, 0.22f * out, 1, t); sweep(m, 0, -1.0f, 0, 1, 0, 0, 0, 0, 1, R * 0.88f, -1.15f, a - 0.2f, 0.17f * out, 0, t); sweep(m, 0, -1.3f, 0, 1, 0, 0, 0, 0, 1, R * 1.14f, -1.15f, a - 0.05f, 0.11f * out, 3, t);
        for (int i = 0; i < 7; i++) { float b = -1.1f + i * 0.37f; if (b < a) line(m, cos(b) * 2.4f, G + 0.1f, sin(b) * 2.4f, cos(b) * 6, G + 0.1f, sin(b) * 6, 0, ease(clamp((a - b) * 1.6f)), 0.1f * out, i % 2 == 0 ? 0 : 1, t, i); }
        cubes(m, hx, -0.4f, hz, t % 6, 6, 8, 0.09f, FOAM, 4); }
    /** Mirror Step: a tall mirror of still water stands where the foe is; the dancer goes in and comes out the far side. */
    private static void mirror(MagicMesh m, float t, float dur, float len) { float L = Math.max(5, Math.min(12, len)), out = fade(t, dur, 5), up = ease(clamp(t / 5)), z = 0.9f;
        for (int k = -1; k <= 1; k += 2) line(m, L, G, z + k * 1.15f, L, G + 2.6f * up, z + k * 0.95f, 0, 1, 0.16f * out, 1, t, k + 2);
        sweep(m, L, G + 2.6f * up, z, 0, 0, 1, 0, 1, 0, 0.95f, 0, PI, 0.16f * out * up, 3, t); ring(m, L, G + 0.1f, z, 1.5f * up, 0.16f * out, 0);
        for (int i = 0; i < 5; i++) { float zz = z - 0.75f + i * 0.375f; line(m, L, G + 0.1f, zz, L, G + 2.4f * up, zz + 0.12f * sin(t * 0.4f + i), 0.05f, 1, 0.09f * out, i % 2 == 0 ? 0 : 1, t, i); }
        float go = clamp((t - 5) / 8), come = clamp((t - 13) / 7);
        if (go < 1 && t > 2) dancer(m, mix(2.6f, L - 0.3f, go), G, mix(2.2f, z, go), 0.052f, PI / 2, t * 0.5f, W0, out * (1 - clamp((go - 0.8f) * 5)));
        if (come > 0) dancer(m, L + 0.4f + 1.8f * come, G, z, 0.052f, -PI / 2, t * 0.5f, 0x66D0FA, out);
        flash(m, L, G + 1.3f, z, 0.9f, t - 12, SUN, AQUA, 3); }
    /** Serpent Arm: a long water snake winds out, the hand for its head; it loops round what it finds and drags back. */
    private static void serpent(MagicMesh m, float t, float dur, float len) { float L = Math.max(5, len), out = fade(t, dur, 4), go = ease(clamp(t / 7)), back = ease(clamp((t - 13) / 8)), x = mix(1.8f, L, go) - (L - 3.5f) * back;
        float hz = 0, hy = -0.55f; n = 0; for (int i = 0; i <= 20; i++) { float q = i / 20f, at = mix(1.4f, x, q), a = at * 1.15f - t * 0.55f, amp = 0.75f * sin(PI * q) + 0.05f; to(at, -0.75f + 0.25f * cos(a * 0.7f) * sin(PI * q), 0.8f * (1 - q) + amp * sin(a), (0.08f + 0.2f * q) * out); } MAT = 0; rope(m, 4, t, 0.02f, 1, W0, true);
        prop(m, HAND, x, hy, hz, 0.024f, PI / 2, PI / 2, out); if (t > 7) for (int i = 0; i < 3; i++) { float a = t * 0.4f + i * 2.1f; sweep(m, x, hy + (i - 1) * 0.35f, hz, 1, 0, 0, 0, 0, 1, 0.8f, a, a + 4.2f * ease(clamp((t - 7 - i) / 3)), 0.12f * out, i == 1 ? 3 : 1, t); }
        cubes(m, L, hy, 0, t - 7, 10, 10, 0.12f, FOAM, 9); }

    // ------------------------------------------------------------------ round him and on the field
    /** Rhythm Wave: with each beat a wall of sound in water races out, its crest a waveform. */
    private static void rhythm(MagicMesh m, float t, float dur, float r) { float out = fade(t, dur, 6); for (int k = 0; k < 2; k++) { float e = (t - k * 6) / Math.max(10, dur - 6); if (e <= 0 || e >= 1) continue; float R = r * ease(e), w = (1 - e * e) * out;
            int c = m.some(30, 20); n = 0; for (int i = 0; i <= c; i++) { float a = TAU * i / c; to(cos(a) * R, 0.15f + (0.25f + 0.65f * (1 - e)) * (i % 2 == 0 ? 1 : 0.15f), sin(a) * R, 0.13f * w); } MAT = k; rope(m, 3, t, 0.01f, k, W0, true); MAT = 0;
            ring(m, 0, 0.12f, 0, R, 0.24f * w, k == 0 ? 0 : 3); ring(m, 0, 0.1f, 0, R * 0.7f, 0.1f * w, 3); }
        cubes(m, 0, 0.6f, 0, t, 14, 14, r * 0.06f, FOAM, 2); }
    /** The place he left: a wet after-image of the dancer running away into its puddle, the shove going out round it. */
    private static void afterTide(MagicMesh m, float t, float dur) { float out = fade(t, dur, 6), x = own(m, 0, 0) ? 3.2f : 0; dancer(m, x, -1.2f * clamp(t / dur), 0, 0.055f, -PI / 2, 1.2f, 0x34AEEE, out * (1 - clamp((t - dur * 0.4f) / (dur * 0.6f))));
        ring(m, x, 0.1f, 0, 2.6f * ease(clamp(t / 10)), 0.3f * (1 - clamp(t / 16)), 1); ring(m, x, 0.12f, 0, 1.0f * ease(clamp(t / 6)), 0.2f * out, 0); petals(m, x, 0.05f, 0, 10, 1.1f, 1.6f, 0.16f, clamp(t / 20), t); cubes(m, x, 0.8f, 0, t, 16, 12, 0.1f, FOAM, 5); }
    /** Trance Dance: his own after-images dance round him over a slow spiral on the floor. */
    private static void trance(MagicMesh m, float t, float dur, float r) { float out = fade(t, dur, 10), in = ease(clamp(t / 10)), R = Math.max(2.4f, Math.min(3.4f, r)); boolean own = own(m, 0, 0);
        for (int i = 0; i < 4; i++) { float a = t * 0.07f + TAU * i / 4; dancer(m, cos(a) * R, 0.15f * Math.abs(sin(t * 0.2f + i)), sin(a) * R, 0.045f, -a, t * 0.22f + i * 1.6f, i % 2 == 0 ? 0x66D0FA : 0xF86A78, out * in); }
        for (int k = 0; k < 3; k++) { n = 0; for (int i = 0; i <= 14; i++) { float q = i / 14f, a = q * 4.2f - t * 0.1f + TAU * k / 3, rr = R * 1.15f * q * in; to(cos(a) * rr, 0.1f, sin(a) * rr, 0.16f * sin(PI * (0.08f + 0.84f * q)) * out); } MAT = k; rope(m, 3, t, 0.02f, k, W0, true); MAT = 0; }
        if (!own) for (int k = 0; k < 2; k++) sweep(m, 0, 1.0f + k * 0.5f, 0, 1, 0, 0, 0, 0.3f, 1, 1.5f, t * 0.2f + k * PI, t * 0.2f + k * PI + 2.6f, 0.14f * out * in, k == 0 ? 3 : 1, t); }
    /** Tidal Veil: two curtains of falling water swing round him like the sleeves of the dance. */
    private static void veil(MagicMesh m, float t, float dur, float r) { float out = fade(t, dur, 10), in = ease(clamp(t / 6)), R = Math.max(1.8f, Math.min(2.6f, r)); boolean own = own(m, 0, 0); float H = own ? 0.9f : 2.3f;
        for (int k = 0; k < 2; k++) { float a = t * 0.12f + k * PI; for (int h = 0; h < 3; h++) sweep(m, 0, 0.25f + H * (h + 0.3f) / 3 * in, 0, 1, 0, 0, 0, 0, 1, R + h * 0.12f, a - h * 0.25f, a + 2.1f - h * 0.25f, (own ? 0.11f : 0.19f) * out * in, h == 2 ? 3 : h, t);
            for (int i = 0; i < 4; i++) { float b = a + 0.2f + i * 0.5f; if (!(own && cos(b) > 0.4f)) line(m, cos(b) * R, H * in, sin(b) * R, cos(b) * R, 0.1f, sin(b) * R, 0, 1, 0.06f * out, i % 2 == 0 ? 1 : 3, t, i); } }
        ring(m, 0, 0.08f, 0, R * in, 0.18f * out, 0); cubes(m, 0, 0.3f, 0, t % 12, 12, 10, R / 12, FOAM, 6); }
    /** Undertow: a whirlpool on the floor, long arms of water coiling into its eye. */
    private static void undertow(MagicMesh m, float t, float dur, float r) { float out = fade(t, dur, 10), in = ease(clamp(t / 8));
        for (int k = 0; k < 5; k++) { n = 0; for (int i = 0; i <= 16; i++) { float q = i / 16f, a = -q * 3.6f - t * 0.16f + TAU * k / 5, rr = r * in * (1 - q * 0.88f); to(cos(a) * rr, 0.12f + 0.25f * (1 - q) * Math.abs(sin(a * 2 + t * 0.2f)), sin(a) * rr, 0.24f * sin(PI * (0.08f + 0.84f * q)) * out); } MAT = k % 3 == 2 ? 3 : k % 2; rope(m, 3, t, 0.02f, k, W0, true); MAT = 0; }
        ring(m, 0, 0.1f, 0, r * in, 0.28f * out, 0); for (int i = 0; i < 14; i++) { float a = TAU * i / 14 + t * 0.05f, x = cos(a) * r * in, z = sin(a) * r * in; line(m, x, 0.1f, z, cos(a + 0.25f) * r * 1.06f, 0.1f + 0.9f * in * (0.6f + 0.4f * sin(t * 0.4f + i * 2)), sin(a + 0.25f) * r * 1.06f, 0.15f, 1, 0.13f * out * near(m, x, z), i % 2 == 0 ? 1 : 3, t, i); }
        for (int i = 0; i < 8; i++) { float f = (t * 0.03f + i / 8f) % 1, a = i * 2.4f + f * 5, rr = r * (1 - f); box(m, cos(a) * rr, 0.2f, sin(a) * rr, a, 0.07f, 0.07f, 0.07f, FOAM); } }
    /** Undertow's surge: a water spout leaps out of the eye and opens into a torn crown. */
    private static void surge(MagicMesh m, float t, float dur, float r) { float e = clamp(t / dur), up = ease(clamp(e * 2.2f)), out = 1 - clamp((e - 0.6f) / 0.4f), H = 3.4f * r * up;
        for (int s = 0; s < 3; s++) { n = 0; for (int i = 0; i <= 14; i++) { float f = i / 14f, a = TAU * s / 3 + f * 4.5f - t * 0.5f, q = r * (0.3f + 0.3f * f * f); to(cos(a) * q, f * H, sin(a) * q, r * 0.17f * sin(PI * (0.1f + 0.8f * f)) * out * near(m, 0, 0)); } MAT = s == 2 ? 3 : s; rope(m, 3, t, 0.03f, s, W0, true); MAT = 0; }
        petals(m, 0, 0.05f, 0, 11, 1.25f * r, 1.1f * r, 0.16f * r, e, t); ring(m, 0, 0.1f, 0, 2.5f * r * ease(clamp(e * 1.8f)), 0.2f * r * (1 - clamp(e * 1.5f)), 3); cubes(m, 0, H * 0.8f, 0, t - 4, 14, 14, r * 0.12f, FOAM, 11); }
    /** Metronome Field: four great metronomes stand round a stage and beat together; every beat a ring goes out. */
    private static void metronome(MagicMesh m, float t, float dur, float r) { float g = ease(clamp(t / 10)), out = fade(t, dur, 12), e = (t % 20) / 20, swing = 0.55f * sin(PI * t / 20);
        ring(m, 0, 0.1f, 0, r * g, 0.24f * out, 0); ring(m, 0, 0.12f, 0, r * 0.45f * g, 0.12f * out, 1); ring(m, 0, 0.14f, 0, r * e * g, 0.14f * out * (1 - e), 3);
        for (int i = 0; i < 16; i++) { float a = TAU * i / 16, q = i % 2 == 0 ? 0.45f : 0.75f; line(m, cos(a) * r * q * g, 0.09f, sin(a) * r * q * g, cos(a) * r * g, 0.09f, sin(a) * r * g, 0, 1, 0.07f * out, i % 4 == 0 ? 2 : 1, t, i); }
        int lit = (int) (t / 20) % 8; for (int k = 0; k < 2; k++) { float a0 = TAU * (lit + k * 4) / 8; sweep(m, 0, 0.16f, 0, 1, 0, 0, 0, 0, 1, r * 0.6f, a0, a0 + TAU / 8, 0.28f * out * (1 - e * 0.6f), 3, t); }
        for (int k = 0; k < 4; k++) { float a = k * PI / 2 + PI / 4, x = cos(a) * (r - 0.9f), z = sin(a) * (r - 0.9f), up = ease(clamp((t - k * 2) / 9)); if (up <= 0.02f) continue;
            float keep = out * near(m, x, z); if (keep > 0.03f) { PaintFigure.rest(); PaintFigure.bend(1, 0, 0, swing); METRO.draw(m, x, 0, z, 0.052f * up * (1 + 0.05f * (1 - e)), (float) Math.atan2(-x, -z), 0, -99, 99, 0.1f, tone(W0, keep)); PaintFigure.rest(); }
            ring(m, x, 0.12f, z, 0.6f + 1.2f * e, 0.12f * out * (1 - e), 2); } }
    /** Sea God's Descent, the mark: a ring of waves on the floor and the Sea God coming down to it. */
    private static void godComes(MagicMesh m, float t, float dur, float r) { float g = ease(clamp(t / 7)), arrive = ease(clamp(t / (dur - 4))), out = fade(t, dur, 4);
        ring(m, 0, 0.1f, 0, r * g, 0.32f * out, 1); ring(m, 0, 0.12f, 0, r * 0.82f * g, 0.13f * out, 3); ring(m, 0, 0.14f, 0, r * 0.45f * g, 0.16f * out, 0);
        for (int i = 0; i < 18; i++) { float a = TAU * i / 18 + t * 0.02f, x = cos(a) * r * g, z = sin(a) * r * g; line(m, x, 0.1f, z, x * 1.05f, 0.1f + (0.5f + 0.5f * sin(t * 0.4f + i * 2)) * 1.1f * g, z * 1.05f, 0.12f, 1, 0.15f * out * near(m, x, z), i % 3 == 0 ? 3 : i % 3, t, i); }
        for (int i = 0; i < 6; i++) { float a = TAU * i / 6 + 0.3f, x = cos(a) * 2.6f, z = sin(a) * 2.6f; line(m, x, 0.1f, z, x * 0.8f, 12 * g, z * 0.8f, 0, 1, 0.09f * out * near(m, x, z), i % 2 == 0 ? 3 : 1, t, i); }
        float gx = own(m, 0, 0) ? 11 : 0, y = mix(12, 4.6f, arrive), keep = ease(clamp(t / 6)) * out; PaintFigure.rest(); PaintFigure.bend(2, 0, 0, -2.3f); PaintFigure.bend(3, 0, 0, -0.5f); PaintFigure.bend(4, 0, 0, 2.3f); PaintFigure.bend(5, 0, 0, 0.5f);
        if (keep > 0.03f) GOD.draw(m, gx, y, 0, 0.095f, (float) Math.atan2(m.eye(0) - gx, m.eye(2)), 0, -99, 99, 0.1f, tone(W0, keep)); PaintFigure.rest();
        sweep(m, 0, mix(10, 1.5f, arrive), 0, 1, 0, 0, 0, 0, 1, 3.8f, t * 0.25f, t * 0.25f + 3.8f, 0.28f * out, 1, t); }
    /** The landing: he comes down with both arms, the sea stands up round the ring, and he melts upward. */
    private static void godFalls(MagicMesh m, float t, float dur, float r) { float R = r * 2.5f, hit = 4, fall = clamp(t / hit), u = clamp((t - hit) / (dur - hit)), y = mix(4.6f, -0.1f, fall * fall), melt = ease(clamp((u - 0.5f) / 0.5f)), arm = ease(clamp((t - 1) / 4));
        PaintFigure.rest(); PaintFigure.bend(2, -1.3f * arm, 0, mix(-2.3f, -0.55f, arm)); PaintFigure.bend(3, -0.4f * arm, 0, -0.3f); PaintFigure.bend(4, -1.3f * arm, 0, mix(2.3f, 0.55f, arm)); PaintFigure.bend(5, -0.4f * arm, 0, 0.3f);
        float gx = own(m, 0, 0) ? 11 : 0; if (melt < 0.97f) GOD.draw(m, gx, y + 2.2f * melt, 0, 0.095f, (float) Math.atan2(m.eye(0) - gx, m.eye(2)), 0, Math.max(-y - 2.2f * melt, 7 * melt), 99, 0.6f, W0); PaintFigure.rest();
        if (t < hit) return; flash(m, 0, 1, 0, 2.5f, t - hit, SUN, AQUA, 4); ring(m, 0, 0.1f, 0, R * ease(clamp(u * 2.2f)), 0.55f * (1 - u), 3); ring(m, 0, 0.14f, 0, R * 1.3f * ease(clamp(u * 1.8f - 0.2f)), 0.4f * (1 - u), 1);
        petals(m, 0, 0.05f, 0, 18, R * 0.75f, 2.6f, 0.36f, clamp(u * 1.3f), t); petals(m, 0, 0.05f, 0, 8, R * 0.4f, 3.4f, 0.28f, clamp(u * 1.6f - 0.15f), t); cubes(m, gx, 1.0f, 0, t - hit, 26, 20, 0.18f, FOAM, 13); }
    /** Seabed Hymn: the temple under the sea rises round him, its gate ahead, while pearls of healing go up. */
    private static void hymn(MagicMesh m, float t, float dur, float r) { float out = fade(t, dur, 12), R = Math.max(4.5f, Math.min(6, r));
        float gu = ease(clamp(t / 16)); prop(m, GATE, R + 0.6f, -3.4f * (1 - gu), 0, 0.055f, -PI / 2, 0, out * gu);
        for (int i = 0; i < 6; i++) { float a = 0.75f + i * (TAU - 1.5f) / 5, x = cos(a) * R, z = sin(a) * R, up = ease(clamp((t - 3 - i) / 14)); prop(m, PILLAR, x, -3 * (1 - up), z, 0.055f, -a, 0, out * up * near(m, x, z)); }
        ring(m, 0, 0.1f, 0, R * ease(clamp(t / 12)), 0.2f * out, 1); ring(m, 0, 0.12f, 0, R * 0.55f * ease(clamp(t / 16)), 0.11f * out, 3);
        for (float e0 = 8; e0 < dur - 14; e0 += 20) { float e = (t - e0) / 18; if (e > 0 && e < 1) ring(m, 0, 0.14f, 0, R * ease(e), 0.24f * (1 - e), 0); }
        for (int k = 0; k < 2; k++) sweep(m, 0, 3.0f + k * 0.4f, 0, 1, 0, 0, 0, 0.12f, 1, R * 0.8f, t * 0.09f + k * PI, t * 0.09f + k * PI + 2.6f, 0.16f * out * ease(clamp(t / 14)), k == 0 ? 1 : 2, t);
        for (int i = 0, c = m.some(14, 8); i < c; i++) { float a = i * 2.4f, q = 1.6f + 2.6f * rnd(i, 3), f = (t * 0.018f + rnd(i, 1)) % 1; if (t > 8) box(m, cos(a) * q, 0.2f + 3.2f * f, sin(a) * q, a + t * 0.05f, 0.08f * (1 - f) * out, 0.08f * (1 - f) * out, 0.08f * (1 - f) * out, i % 3 == 0 ? CORAL : FOAM); } }
    /** Butoh Dance: the eight moves write their footfalls round him, and a ribbon winds up out of them. */
    private static void footwork(MagicMesh m, float t, float dur, float r) { float out = fade(t, dur, 8), R = Math.max(1.9f, Math.min(2.8f, r)); boolean own = own(m, 0, 0);
        for (int i = 0; i < 8; i++) { float e = t - i * 3, a = TAU * i / 8 + 0.3f; if (e < 0) continue; float in = ease(clamp(e / 3)), x = cos(a) * R, z = sin(a) * R, c = -sin(a), s = cos(a);
            box(m, x, 0.06f, z, (float) Math.atan2(s, c), 0.3f * in, 0.035f, 0.15f * in * out, i % 2 == 0 ? AQUA : FOAM); box(m, x - c * 0.4f, 0.06f, z - s * 0.4f, (float) Math.atan2(s, c), 0.1f * in * out, 0.035f, 0.11f * in * out, i % 2 == 0 ? AQUA : FOAM); ring(m, x, 0.1f, z, 0.2f + 0.5f * clamp(e / 9), 0.08f * (1 - clamp(e / 9)), 1); }
        for (int k = 0; k < 2; k++) { n = 0; float upto = ease(clamp(t / 24)); for (int i = 0; i <= 20; i++) { float q = i / 20f * upto, a = q * TAU * 1.4f + k * PI + t * 0.14f; to(cos(a) * R * (own ? 1.3f : 0.85f), 0.2f + q * (own ? 1.25f : 1.9f), sin(a) * R * (own ? 1.3f : 0.85f), (own ? 0.09f : 0.16f) * sin(PI * (0.06f + 0.88f * i / 20f)) * out); } MAT = k; rope(m, 3, t, 0.02f, k, W0, true); MAT = 0; }
        ring(m, 0, 0.08f, 0, R * 1.35f * ease(clamp(t / 14)), 0.12f * out, 0); }
    /** A blow finds nobody: ink figures of him slide off both ways and a ripple stays. */
    private static void dodge(MagicMesh m, float t, float dur) { float out = fade(t, dur, 7), o = ease(clamp(t / 6)), ex = m.eye(2), ez = -m.eye(0), l = 1 / Math.max(1e-4f, far(ex, 0, ez)); ex *= l; ez *= l;
        for (int k = -1; k <= 1; k += 2) { dancer(m, ex * k * 1.5f * o, G, ez * k * 1.5f * o, 0.052f, (float) Math.atan2(m.eye(0), m.eye(2)), k * 1.3f + t * 0.2f, 0x3C5A9A, out * (1 - clamp(t / dur))); line(m, 0, 0.1f, 0, ex * k * 1.9f * o, 0.1f, ez * k * 1.9f * o, 0.1f, 1, 0.12f * out, k < 0 ? 0 : 1, t, k + 2); }
        ring(m, 0, G + 0.1f, 0, 2.2f * ease(clamp(t / 10)), 0.22f * (1 - clamp(t / 16)), 1); ring(m, 0, G + 0.14f, 0, 1.3f * ease(clamp((t - 3) / 10)), 0.15f * (1 - clamp((t - 3) / 14)), 3); cubes(m, 0, 0.1f, 0, t, 10, 9, 0.12f, FOAM, 7); }
    /** Heel Stamp: a great heel with its bells drops out of the air, the floor cracks and water bursts up round him. */
    private static void stamp(MagicMesh m, float t, float dur, float r) { float out = fade(t, dur, 8), fall = clamp(t / 6), x = 0.6f, y = mix(5, 0.05f, fall * fall) + 1.8f * ease(clamp((t - 12) / 10));
        float keep = out * near(m, x, 0); if (keep > 0.03f) prop(m, FOOT, x, y, 0, 0.055f, PI / 2, 0, keep * (1 - clamp((t - 14) / 8)));
        float e = t - 6; if (e < 0) return; flash(m, x, 0.5f, 0, 1.5f, e, SUN, AQUA, 3);
        for (int i = 0; i < 9; i++) { float a = TAU * i / 9 + 0.2f, q = ease(clamp(e / 4)); line(m, cos(a) * 0.8f, 0.09f, sin(a) * 0.8f, cos(a) * (1 + 2.6f * q), 0.09f, sin(a) * (1 + 2.6f * q), 0, 1, 0.13f * (1 - clamp((e - 8) / 12)), 0, t, i); }
        petals(m, 0, 0.05f, 0, 14, 2.6f, 1.8f, 0.22f, clamp(e / 18), t); ring(m, 0, 0.12f, 0, 4.2f * ease(clamp(e / 12)), 0.4f * (1 - clamp(e / 15)), 1); cubes(m, x, 0.4f, 0, e, 14, 14, 0.2f, FOAM, 3); }
    /** Echo of the Dancer: an ink figure holds its pose inside two brush circles, then lifts away in drops of ink. */
    private static void echo(MagicMesh m, float t, float dur, float r) { float out = fade(t, dur, 10), in = ease(clamp(t / 4)), lift = clamp((t - dur * 0.55f) / (dur * 0.45f)), x = own(m, 0, 0) ? 4.8f : 0;
        dancer(m, x, 1.2f * lift * lift, 0, 0.058f, -PI / 2, 2.2f, 0x2C3C64, in * (1 - lift));
        sweep(m, x, 0.1f, 0, 1, 0, 0, 0, 0, 1, 1.5f, 0.3f, 0.3f + 5.6f * ease(clamp(t / 8)), 0.24f * out, 0, t); sweep(m, x, 0.14f, 0, 1, 0, 0, 0, 0, 1, 2.1f, 3, 3 + 5.0f * ease(clamp((t - 4) / 9)), 0.14f * out, 0, t);
        for (int i = 0, c = m.some(16, 9); i < c; i++) { float e = lift * 1.6f - rnd(i, 1) * 0.6f; if (e <= 0 || e >= 1) continue; float a = i * 2.4f; box(m, x + cos(a) * 0.6f, 0.4f + rnd(i, 2) * 1.6f + e * 1.4f, sin(a) * 0.6f, a, 0.09f * (1 - e), 0.13f * (1 - e), 0.09f * (1 - e), DARK); } }
    /** Crescendo: water bars round him leap higher on every beat, more sleeves join each time, the last beat breaks outward. */
    private static void crescendo(MagicMesh m, float t, float dur, float r) { float out = fade(t, dur, 8), R = Math.max(2.6f, Math.min(4.2f, r * 0.7f)); int beat = Math.min(3, (int) (t / 16)); float e = (t % 16) / 16, jump = (1 - e) * (1 - e); boolean own = own(m, 0, 0);
        for (int i = 0; i < 14; i++) { float a = TAU * i / 14, x = cos(a) * R, z = sin(a) * R, h = (0.25f + (own ? 0.18f : 0.38f) * (beat + 1) * jump * (0.6f + 0.4f * Math.abs(sin(i * 2.3f + beat)))) * ease(clamp(t / 5)); line(m, x, 0.08f, z, x, 0.08f + h, z, 0, 1, 0.13f * out * near(m, x, z), i % 3 == 0 ? 3 : i % 2, t, i); }
        ring(m, 0, 0.09f, 0, R * ease(clamp(t / 6)), 0.14f * out, 0); ring(m, 0, 0.13f, 0, R * (1 + 0.6f * e), 0.2f * out * (1 - e), 1);
        for (int k = 0; k <= beat; k++) { float a = t * (0.16f + k * 0.02f) + k * 1.6f; sweep(m, 0, 0.35f + k * (own ? 0.12f : 0.45f), 0, 1, 0, 0, 0, 0, 1, R * (0.5f + 0.09f * k), a, a + 2.4f, (own ? 0.09f : 0.15f) * out, k == 2 ? 2 : k % 2 == 0 ? 1 : 3, t); }
        float last = t - 64; if (last > 0) { petals(m, 0, 0.05f, 0, 12, R * 1.15f, 2.2f, 0.3f, clamp(last / 14), t); ring(m, 0, 0.16f, 0, R * 1.9f * ease(clamp(last / 12)), 0.45f * (1 - clamp(last / 15)), 3); } }
}
