package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Key Magic: every spell is a key and what it opens. A key that turns leaves a keyhole of gold, a door grows round the keyhole, and behind it lies the mage's own space, running like a whirlpool. */
final class KeySpells extends MagicArt {
    private static final String[] PAGES = {"key_strike", "skeleton_keys", "janus_baptism", "keyhole_prison", "door_step", "master_key", "bolted_door", "unlock", "locked_domain", "key_armory", "janus_abigail", "doom_s_gate", "gate_of_keys", "key_guard", "lock_pick", "ultimate_key"};
    private static final int STRIKE = 0, SKULLS = 1, BAPTISM = 2, PRISON = 3, DOORS = 4, MASTER = 5, BOLTED = 6, UNLOCK = 7, DOMAIN = 8, ARMORY = 9, ABIGAIL = 10, DOOM = 11, GATE = 12, GUARD = 13, PICK = 14, ULTIMATE = 15;
    @Override String[] pages() { return PAGES; }
    private static final float HX = 0.70f, HY = -0.34f, HZ = 0.36f;
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        clear(); G = -1.55f; switch (spell) {
            case STRIKE -> strike(m, t, dur, len); case SKULLS -> skulls(m, t, dur, len); case BAPTISM -> turning(m, t, dur, len); case PRISON -> sent(m, t, dur, len); case DOORS -> passage(m, t, dur, len); case ARMORY -> spear(m, t, dur, len); case ABIGAIL -> venting(m, t, dur, len); case DOOM -> beam(m, t, dur, len); case PICK -> pick(m, t, dur, len); default -> { return false; }
        } return true;
    }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        clear(); G = 0.03f; switch (spell) { case PRISON -> prison(m, t, dur, r); case DOORS -> door(m, t, dur, r); case MASTER -> mastery(m, t, dur, r); case BOLTED -> bolted(m, t, dur, r); case UNLOCK -> unlocked(m, t, dur, r); case DOMAIN -> domain(m, t, dur, r); case ARMORY -> crown(m, t, dur, r); case ULTIMATE -> lastLock(m, t, dur, r); default -> { return false; } } return true;
    }
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        clear(); G = -0.95f; switch (spell) { case STRIKE -> pierced(m, t, dur, p); case SKULLS -> bitten(m, t, dur, p); case BAPTISM -> petrified(m, t, dur, p); case PRISON -> thrown(m, t, dur, p); case MASTER -> raise(m, t, dur, p); case UNLOCK -> freed(m, t, dur, p); case DOMAIN -> shut(m, t, dur, p); case ARMORY -> nailed(m, t, dur, p); case ABIGAIL -> { if (dur > 34) magicDoor(m, t, dur, p); else element(m, t, dur, p); } case DOOM -> { if (dur > 55) doomGate(m, t, dur, p); else doomHit(m, t, dur, p); } case GATE -> gateRise(m, t, dur, p); case GUARD -> { guard(m, t, dur); OwnEye.calm(m, t, dur); } case PICK -> sprung(m, t, dur, p); default -> { return false; } } return true;
    }
    @Override float blow(int spell, float dur) { return switch (spell) { case DOOM -> 0.5f; case ULTIMATE -> dur > 180 ? 130 : -1; default -> -1; }; }

    // ------------------------------------------------------------------ the kit of this magic
    static final int WHITE = 0xFFFFFFFF, INK = 0xFF0B0A10, DUST = 0xFF8E7F70, MUD = 0xFF5A4238;
    static final float TAU = 6.2832f, PI = 3.1416f;
    static final int KIT = picture("magic_kit_key");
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
    private static final PaintFigure SPIKE = figure("key_spike"), SKULL = figure("key_skull"), JANUS = figure("key_janus"), GREAT = figure("key_master"), SPEAR = figure("key_spear"), PICKF = figure("key_pick"), DOOR = figure("key_door"), DOOMF = figure("key_doom"),
        VAULT = figure("key_vault"), WALL = figure("key_wall"), PADLOCK = figure("key_lock"), PLUG = figure("key_plug"), PINS = figure("key_pins"), BOOK = figure("key_book"), STONEBOOK = figure("key_bookstone"), MASK = figure("key_mask");
    private static PaintFigure figure(String name) { return new PaintFigure(name, KIT); }
    private static void clear() { n = 0; g = 0; TEAR = 0; HAIR = 0.72f; MAT = 0; PaintFigure.rest(); }
    private static final int GOLD = 0xFFF4C440, PALE = 0xFFFFE9A0, BRASS = 0xFF9A6212, CYAN = 0xFF38F0E0, VIOLET = 0xFF9A6CE0, ROSE = 0xFFF04A9C, STONEGREY = 0xFF9A9CA4, DARK = 0xFF1E1236;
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
    // ------------------------------------------------------------------ the keyhole and what lies behind it
    private static float KX, KY;
    /** A point of the keyhole outline, {@code k} of {@code c}: a round eye above a flaring slot; unit height about 2. */
    private static void outline(float k) {
        float a = k - (float) Math.floor(k); if (a < 0.72f) { float w = -0.33f * PI + (a / 0.72f) * 1.66f * PI; KX = cos(w) * 0.56f; KY = 0.38f + sin(w) * 0.56f; return; }
        float q = (a - 0.72f) / 0.28f; float x0 = cos(1.33f * PI) * 0.56f, y0 = 0.38f + sin(1.33f * PI) * 0.56f;
        if (q < 0.3f) { float f = q / 0.3f; KX = mix(x0, -0.52f, f); KY = mix(y0, -0.95f, f); } else if (q < 0.7f) { float f = (q - 0.3f) / 0.4f; KX = mix(-0.52f, 0.52f, f); KY = -0.95f; } else { float f = (q - 0.7f) / 0.3f; KX = mix(0.52f, -x0, f); KY = mix(-0.95f, y0, f); }
    }
    /**
     * A keyhole standing across the direction n (up stays up), {@code s} blocks from its middle to its foot: a golden frame with depth and, inside, the whirlpool {@code well} (0 sea, 1 night, 2 rose, -1 none) turning at {@code spin}.
     * {@code grown} 0..1 draws the frame round; {@code fall} from 0 on breaks it into its pieces.
     */
    private static void keyhole(MagicMesh m, float x, float y, float z, float nx, float nz, float s, float grown, float spin, int well, float fall) {
        if (s < 0.02f || grown <= 0.02f) return; float l = 1 / Math.max(1e-4f, far(nx, 0, nz)); nx *= l; nz *= l; if (nx * (m.eye(0) - x) + nz * (m.eye(2) - z) < 0) { nx = -nx; nz = -nz; } float ax = nz, az = -nx;
        int c = m.some(32, 20); float th = s * 0.10f;
        if (well >= 0 && grown > 0.55f && fall < 4) { float open = ease(clamp((grown - 0.55f) / 0.45f)) * (fall < 0 ? 1 : 1 - fall / 4);
            for (int j = 0; j < 3; j++) for (int i = 0; i <= c; i++) { outline((i % c) / (float) c); float r = (j == 0 ? 0.02f : j == 1 ? 0.55f : 1) * open, cy = -0.05f, X = KX * r, Y = cy + (KY - cy) * r, uu = X * cos(spin) - (Y - 0.1f) * sin(spin), vv = X * sin(spin) + (Y - 0.1f) * cos(spin);
                    m.node(x + ax * X * s - nx * th * (1 - r) * 2, y + Y * s, z + az * X * s - nz * th * (1 - r) * 2, (192 + 128 * well + 56 * uu) / 512, (320 + 56 * vv) / 512, WHITE); }
            m.net(KIT, false, c + 1); }
        int drawn = (int) Math.ceil(c * clamp(grown * 1.25f)); int pieces = fall < 0 ? 1 : 6;
        for (int piece = 0; piece < pieces; piece++) {
            int from = fall < 0 ? 0 : c * piece / 6, to = fall < 0 ? drawn : c * (piece + 1) / 6; if (to <= from) continue; float drop = fall < 0 ? 0 : -0.035f * fall * fall, out = fall < 0 ? 0 : 0.05f * fall * s, mid = TAU * (piece + 0.5f) / 6, spread = fall < 0 ? 0 : 1; if (fall > 0 && y + drop + s < G - 0.3f) continue;
            for (int i = from; i <= to; i++) { outline((i % c) / (float) c); float X0 = KX, Y0 = KY; outline(((i + 1) % c) / (float) c); float tx = KX - X0, ty = KY - Y0; outline(((i + c - 1) % c) / (float) c); tx += X0 - KX; ty += Y0 - KY; float q = 1 / Math.max(1e-4f, far(tx, ty, 0)), ox = ty * q, oy = -tx * q; if (ox * X0 + oy * (Y0 + 0.1f) < 0) { ox = -ox; oy = -oy; }
                for (int k = 0; k < 4; k++) { float w = k == 0 || k == 1 ? 0 : 0.24f, d = k == 1 || k == 2 ? th : -th, X = (X0 + ox * w) * s + spread * cos(mid) * out, Y = (Y0 + oy * w) * s + drop * (0.7f + 0.3f * rnd(piece, 3)); float lit = k == 0 ? lamp(-ax * ox, -oy, -az * ox) : k == 1 ? lamp(nx, 0.2f, nz) * 1.08f : k == 2 ? lamp(ax * ox, oy, az * ox) : 0.5f;
                    m.node(x + ax * X + nx * d, Math.max(G - 0.05f, y + Y), z + az * X + nz * d, (100 + 28 * (k == 1 ? 1 : 0)) / 512f, 300f / 512, shade(0xFFFFFFFF, lit)); } }
            m.net(KIT, false, 4);
            if (grown >= 1 && fall < 0 || fall >= 0) { n = 0; for (int i = from; i <= to; i++) { outline((i % c) / (float) c); float X = (KX * 1.27f) * s + spread * cos(mid) * out, Y = (KY * 1.22f + 0.02f) * s + drop * (0.7f + 0.3f * rnd(piece, 3)); to(x + ax * X - nx * th, Math.max(G - 0.05f, y + Y), z + az * X - nz * th, 0.035f * s + 0.012f); } rope(m, 2, 0, 0, 1, 0xFF20140A, false); }
        }
    }
    /** A round whirlpool across n. */
    private static void pool(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float r, float spin, int well, int tone) {
        if (r < 0.03f) return; axes(nx, ny, nz); int c = m.some(22, 14); for (int j = 0; j < 3; j++) for (int i = 0; i <= c; i++) { float a = TAU * (i % c) / c, q = j == 0 ? 0 : j == 1 ? 0.6f : 1, wob = j == 2 ? 1 + 0.08f * sin(a * 5 + spin * 4) + (i % 2 == 0 ? 0.06f : -0.03f) : 1, u = cos(a) * r * q * wob, v = sin(a) * r * q * wob; m.node(x + AAX * u + BBX * v, y + AAY * u + BBY * v, z + AAZ * u + BBZ * v, (192 + 128 * well + 60 * q * cos(a + spin)) / 512, (320 + 60 * q * sin(a + spin)) / 512, tone); } m.net(KIT, false, c + 1);
    }
    /** An arc of light round a lock, turning: the key's twist made visible. It runs from a0, {@code sweep} radians, thinnest at its tail. */
    private static void twist(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float r, float a0, float sweep, float w, int mat) {
        if (Math.abs(sweep) < 0.05f || w < 0.004f) return; axes(nx, ny, nz); n = 0; int c = m.some(20, 12); for (int i = 0; i <= c; i++) { float f = i / (float) c, a = a0 + sweep * f; to(x + (AAX * cos(a) + BBX * sin(a)) * r, y + (AAY * cos(a) + BBY * sin(a)) * r, z + (AAZ * cos(a) + BBZ * sin(a)) * r, w * (0.08f + 0.92f * f)); } MAT = mat; rope(m, 3, 0, 0.3f, 1, WHITE, true); MAT = 0;
    }
    /** A liquid stream poured out along a bowed way, from a to b of it, with a pointed head. */
    private static void pour(MagicMesh m, float sx, float sy, float sz, float ex, float ey, float ez, float oy, float oz, float a, float b, float w, float t, int mat, int tone, int salt) {
        if (b - a < 0.02f) return; n = 0; int c = m.some(20, 12); for (int i = 0; i <= c; i++) { float f = mix(a, b, i / (float) c), h = 4 * f * (1 - f), s = i / (float) c; to(mix(sx, ex, f), mix(sy, ey, f) + oy * h + 0.06f * sin(f * 17 - t + salt), mix(sz, ez, f) + oz * h + 0.06f * cos(f * 14 - t * 1.3f + salt), w * (i == c ? 0.15f : (0.2f + 0.8f * s) * (1 + 0.18f * sin(f * 26 - t * 1.6f + salt)))); } MAT = mat; rope(m, 3, t, 0.6f, salt, tone, true); MAT = 0;
    }
    private static void key(MagicMesh m, PaintFigure f, float x, float y, float z, float dx, float dy, float dz, float roll, float size) { if (size > 0.003f) aim(m, f, x, y, z, dx, dy, dz, roll, size, WHITE); }
    /** Grains of gold that leave a key as it flies. */
    private static void grains(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float t, int many, float size, int salt) { for (int i = 0, k = m.some(many, many / 2); i < k; i++) { float q = (t * 0.11f + rnd(i, salt)) % 1, f = rnd(i, salt + 1), s = size * (1 - q), X = mix(x0, x1, f) + (rnd(i, salt + 2) - 0.5f) * 0.3f, Y = mix(y0, y1, f) - 0.3f * q * q + (rnd(i, salt + 3) - 0.5f) * 0.3f, Z = mix(z0, z1, f) + (rnd(i, salt + 4) - 0.5f) * 0.3f; dash(m, X, Y - s, Z, 0, 2 * s, 0, 0.35f * s, BRASS, i % 3 == 0 ? PALE : GOLD); } }
    /** A crown of light: the lock clicking. */
    private static void click(MagicMesh m, float x, float y, float z, float r, float e) { flash(m, x, y, z, r, e, WHITE, GOLD, 3); sparks(m, x, y, z, -0.5f, 0.4f, 0, e, 8, 9, 0.16f, 0.8f, 4); }

    // ------------------------------------------------------------------ the pages
    /** Key Strike: the first key, a spike of gold: it is drawn out of a keyhole at the hand and flies straight, ringing. */
    private static void strike(MagicMesh m, float t, float dur, float len) {
        float fly = Math.min(9, 2.5f + len * 0.3f), f = clamp((t - 1) / fly), gone = clamp((t - 6) / (dur - 7)), x = HX + 0.3f + (len - HX - 0.6f) * f;
        float shut = clamp((t - 6) / 4); keyhole(m, HX + 0.55f, HY - 0.04f, HZ + 0.08f, -1, -0.45f, 0.16f * (1 - smooth(shut)), ease(clamp(t / 1.5f)), t * 0.5f, 0, -1);
        if (f < 1) { key(m, SPIKE, x, mix(HY, 0, clamp(f * 2)), mix(HZ, 0, clamp(f * 2)), 1, 0, 0, t * 0.9f, 0.064f * ease(clamp(t / 1.5f))); }
        if (t > 1 && gone < 1) { for (int k = 0; k < 2; k++) { n = 0; int c = m.some(20, 12); for (int i = 0; i <= c; i++) { float q = mix(gone * f, f, i / (float) c), a = q * len * 1.4f + PI * k - t * 0.4f, px = HX + 0.3f + (len - HX - 0.6f) * q - 0.5f; to(px, mix(HY, 0, clamp(q * 2)) + cos(a) * 0.16f, mix(HZ, 0, clamp(q * 2)) + sin(a) * 0.16f, 0.022f * (0.1f + 0.9f * i / (float) c)); } rope(m, 2, t, 0, k, WHITE, true); } }
        for (int i = 1; i < 4; i++) { float at = len * i / 4, e = t - 1 - at / len * fly; if (e >= 0 && e < 6) twist(m, at, 0, 0, 1, 0, 0, 0.28f + 0.09f * e, e * 0.5f + i, 4.6f * (1 - e / 6), 0.035f * (1 - e / 6), 0); }
        grains(m, mix(HX, x, gone), mix(HY, 0, clamp(gone * 2)), HZ * (1 - gone), x, 0, 0, t, 14, 0.09f * (1 - gone), 5);
    }
    private static void pierced(MagicMesh m, float t, float dur, float p) {
        float k = Math.min(p, 1.4f), out = clamp((t - dur + 6) / 6), ring = 0.09f * sin(t * 2.6f) * (float) Math.exp(-0.2f * t); keyhole(m, -0.45f, 0.05f, 0, -1, 0.35f, 0.75f * k, ease(clamp(t / 3)), t * 0.3f, 0, t > dur - 7 ? t - dur + 7 : -1);
        if (out < 1) key(m, SPIKE, -0.55f + 0.2f * ease(clamp(t / 1.5f)), 0.05f, ring, 1, ring * 2, 0, smooth(clamp((t - 2) / 3)) * 1.57f, 0.042f * (1 - out));
        click(m, -0.5f, 0.05f, 0, 0.9f * k, t); twist(m, -0.6f, 0.05f, 0, 1, 0, 0, 0.9f * k, t * 0.3f, 4.5f * clamp(t / 5) * (1 - clamp((t - 6) / 6)), 0.06f, 0);
    }
    /** Skeleton Keys: thin bone keys, each with a little skull, hunting in a weave; where one bites, a small lock is left. */
    private static void skulls(MagicMesh m, float t, float dur, float len) {
        float fly = Math.min(11, 4 + len * 0.45f), f = clamp(t / fly), gone = clamp((t - 6) / (dur - 7)), side = ((int) (len * 71) % 3) - 1;
        for (int i = 0; i < 2; i++) { float q = clamp(f - i * 0.09f), w = 9 * q + i * PI + side * 1.3f, env = sin(PI * q), x = HX + (len - HX - 0.4f) * q, y = mix(HY, 0, q) + env * (0.45f * sin(w) + 0.3f * side + 0.2f), z = mix(HZ, 0, q) + env * (0.5f * cos(w) + 0.6f * side + 0.3f * i), w2 = w + 0.4f;
            if (q > 0 && q < 1) key(m, SKULL, x, y, z, 1, 0.5f * env * cos(w) * 0.6f, -0.5f * env * sin(w) * 0.6f, t * 0.6f + i * 2, 0.060f * (0.35f + 0.65f * clamp(q * 2.5f)));
            if (q > 0 && gone < 1) { n = 0; int c = m.some(16, 10); for (int j = 0; j <= c; j++) { float s = mix(gone, 1, j / (float) c) * q, ww = 9 * s + i * PI + side * 1.3f, ee = sin(PI * s); to(HX + (len - HX - 0.4f) * s - 0.4f, mix(HY, 0, s) + ee * (0.45f * sin(ww) + 0.3f * side + 0.2f), mix(HZ, 0, s) + ee * (0.5f * cos(ww) + 0.6f * side + 0.3f * i), 0.024f * (0.1f + 0.9f * j / (float) c)); } MAT = 2; rope(m, 2, t, 1, i, WHITE, true); MAT = 0; } }
        if (t < 4) twist(m, HX + 0.2f, HY, HZ, 1, 0, 0, 0.18f + 0.06f * t, t, 4.5f * (1 - t / 4), 0.03f, 2);
    }
    private static void bitten(MagicMesh m, float t, float dur, float p) {
        float k = Math.min(p, 1.5f), out = clamp((t - dur + 7) / 7); for (int i = 0; i < 3; i++) { float a = -0.6f + i * 0.6f, e = ease(clamp((t - i) / 2)), d = 0.55f + 1.0f * (1 - e); if (t > i && out < 1) key(m, SKULL, -cos(a) * d, sin(a) * 0.6f * d + 0.05f, sin(a * 2 + 1) * 0.5f * d, cos(a), -sin(a) * 0.6f, -sin(a * 2 + 1) * 0.5f, smooth(clamp((t - i - 3) / 3)) * 1.6f, 0.050f * (1 - out)); }
        float shake = 0.04f * sin(t * 3) * (float) Math.exp(-0.2f * t); place(m, PADLOCK, -0.55f + shake, -0.15f - 0.9f * out * out, 0, 0, 0, 1, 0, 1, 0, 0.040f * ease(clamp((t - 2) / 2)) * (1 - out), WHITE); click(m, -0.5f, 0.05f, 0, 0.8f * k, t - 3);
        for (int i = 0; i < 2; i++) twist(m, 0, -0.15f - 0.45f * i, 0, 0, 1, 0, 0.62f - 0.06f * i, t * 0.25f + i * 3, 5.2f * ease(clamp((t - 3 - i) / 4)) * (1 - out), 0.05f, 2);
    }
    /** Janus Baptism: the two-faced key slides into the air before the foe ... */
    private static void turning(MagicMesh m, float t, float dur, float len) {
        float go = ease(clamp(t / 6)), x = mix(HX + 0.2f, len - 1.7f, go), y = mix(HY, 0.15f, go), z = mix(HZ, 0, go), turn = smooth(clamp((t - 6) / 4)) * 1.57f, out = clamp((t - dur + 3) / 3); if (t < 1) return;
        key(m, JANUS, x + 0.55f * smooth(clamp((t - 6) / 3)), y, z, 1, 0, 0, turn, 0.062f * ease(clamp(t / 2)) * (1 - out));
        float s = len - 0.75f - (mix(HX, len - 0.75f, 1) - (len - 0.75f)); keyhole(m, len - 0.62f, 0.15f, 0, -1, 0.3f, 0.55f * (1 - out), ease(clamp((t - 4) / 3)), t * 0.4f, 1, -1);
        if (go < 1) grains(m, HX, HY, HZ, x, y, z, t, 12, 0.10f, 3); if (t > 6) for (int i = 0; i < 2; i++) twist(m, x - 0.1f - 0.35f * i, y, z, 1, 0, 0, 0.55f - 0.1f * i, turn * 2 + i * 3, 4.6f * clamp((t - 6) / 4) * (1 - out), 0.045f, i == 0 ? 0 : 2);
        click(m, len - 0.65f, 0.15f, 0, 0.8f, t - 9);
    }
    /** ... and turns: a grey stone creeps up the foe's grimoire and locks of stone close over it. */
    private static void petrified(MagicMesh m, float t, float dur, float p) {
        float k = Math.min(p, 1.6f), stone = smooth(clamp((t - 6) / 10)), out = clamp((t - dur + 9) / 9), up = ease(clamp(t / 5)), bx = -0.75f, by = 0.55f + 0.05f * sin(t * 0.2f) * (1 - stone) - (t > 18 ? Math.min(1.45f, 0.012f * (t - 18) * (t - 18)) : 0);
        if (out < 1) { if (stone < 0.5f) place(m, BOOK, bx, by - 0.35f, 0, 0, 0, 1, 0, 1, 0, 0.052f * up, blend(WHITE, STONEGREY, stone * 2)); else place(m, STONEBOOK, bx, by - 0.35f, 0, 0, 0, 1, 0, 1, 0, 0.052f * (1 - out), WHITE); }
        keyhole(m, -0.50f, 0.05f, 0, -1, 0.25f, 0.9f * k * (1 - 0.5f * out), ease(clamp(t / 4)) * (1 - out), -t * 0.2f * (1 - stone), stone > 0.6f ? -1 : 1, t > dur - 9 ? t - dur + 9 : -1);
        for (int i = 0; i < 8; i++) { float a = TAU * i / 8 + 0.3f, e = ease(clamp((t - 7 - i * 0.6f) / 4)) * (1 - out), h = (0.45f + 0.7f * rnd(i, 2)) * e; if (h > 0.03f) { float cx = cos(a) * 0.55f, cz = sin(a) * 0.55f; block(m, cx, G + h * 0.5f, cz, cos(a * 3), 0, sin(a * 3), -cos(a) * 0.3f, 0.95f, -sin(a) * 0.3f, 0.10f, h * 0.55f, 0.10f, STONE, STONE, WHITE); } }
        dust(m, 0, G + 0.2f, 0.5f, 0.35f, 3, 0.5f * clamp((t - 8) / 4) * (1 - clamp((t - 14) / 10))); click(m, -0.6f, 0.05f, 0, 0.9f, t - 1); rubble(m, 0, 0, t - 8, 20, 6, 0.9f, 0.6f, 0.09f, 4);
    }
    /** Keyhole Prison: a small key flies and shows where the lock is ... */
    private static void sent(MagicMesh m, float t, float dur, float len) {
        float f = ease(clamp(t / 5)), out = clamp((t - 6) / (dur - 7)); if (f < 1) key(m, SPIKE, mix(HX, len - 0.4f, f), mix(HY, 0, f), mix(HZ, 0, f), 1, 0, 0, t, 0.030f); if (out < 1) pour(m, HX, HY, HZ, len, 0, 0, 0.3f, 0.4f, out * f, f, 0.05f, t, 1, WHITE, 2); click(m, len - 0.4f, 0, 0, 0.6f, t - 5);
    }
    /** ... a keyhole taller than a man opens behind the foe and draws them in: bands of light wind round them and pull back into it; no one outside knows where they went. */
    private static void prison(MagicMesh m, float t, float dur, float r) {
        float in = ease(clamp(t / 6)), shutIn = clamp((t - dur + 9) / 9); keyhole(m, 0.55f, 1.35f, 0, -1, 0, 1.35f, clamp(t / 7), t * 0.25f, 0, t > dur - 6 ? t - dur + 6 : -1);
        for (int k = 0; k < 4; k++) { float a0 = TAU * k / 4, grab = ease(clamp((t - 4 - k) / 6)) * (1 - shutIn); if (grab <= 0) continue; n = 0; int c = m.some(24, 14); float hy = 0.45f + 0.35f * k; for (int i = 0; i <= c; i++) { float f = grab * i / c, a = a0 + f * 5.4f + t * 0.12f, rr = mix(0.05f, 0.55f + 0.05f * sin(t * 0.3f + k), Math.min(1, f * 1.8f)); to(mix(0.55f, 0, Math.min(1, f * 2)) + cos(a) * rr, mix(1.45f, hy, Math.min(1, f * 2)) + sin(a * 0.5f) * 0.18f, sin(a) * rr, 0.085f * (1 - 0.6f * f)); } MAT = 1; rope(m, 3, t, 0.5f, k, WHITE, true); MAT = 0; }
        for (int i = 0, z = m.some(14, 8); i < z; i++) { float q = (t * 0.07f + rnd(i, 3)) % 1, a = TAU * rnd(i, 4), d = 1.6f * (1 - q), y = mix(G + 0.1f + 1.8f * rnd(i, 5), 1.4f, q); if (shutIn < 0.5f && t > 3) dash(m, -cos(a) * d * 0.8f, y, sin(a) * d, cos(a) * 0.25f + 0.2f * q, (1.4f - y) * 0.12f, -sin(a) * 0.25f, 0.03f, CYAN, PALE); }
        place(m, PADLOCK, 0, G + 0.1f, 0, 0, 0, 1, 1, 0, 0, 0.028f * in * (1 - shutIn), WHITE); for (int i = 0; i < 2; i++) twist(m, 0, G + 0.06f, 0, 0, 1, 0, 0.8f + 0.3f * i, t * (i == 0 ? 0.2f : -0.15f), 5.0f * in * (1 - shutIn), 0.05f, i);
    }
    private static void thrown(MagicMesh m, float t, float dur, float p) {
        keyhole(m, 0.45f, 0.35f, 0, -1, 0, 1.25f, 1, 0, -1, t > 1 ? t - 1 : -1); float q = clamp(t / 8); if (t < 10) pool(m, 0.35f, 0.3f, 0, -1, 0, 0, 0.5f + 1.2f * ease(q), t * 0.5f, 0, alpha(WHITE, 1 - q)); key(m, JANUS, 0.3f, 0.5f + 0.02f * t, 0, -1, 0.1f, 0, t * 0.8f, 0.055f * (1 - clamp((t - 5) / 6)));
        for (int i = 0; i < 6; i++) { float a = TAU * i / 6; pour(m, 0.2f, 0.1f, 0, -1.6f * p, 0.1f + 0.9f * sin(a), 1.3f * cos(a), 0.3f, 0, clamp((t - 3) / 9), ease(clamp(t / 6)), 0.10f, t, 1, WHITE, i); } click(m, 0, 0.1f, 0, 1.4f, t); rubble(m, 0, 0, t, dur, 7, 1.2f, 0.9f, 0.11f, 3); scar(m, 0, 0, 1.3f, t, 1 - clamp((t - dur + 8) / 8), 6, 2);
    }
    /** Door Step: the way between: one door opens where he stands and one where he goes, and a ribbon of the space behind runs from one to the other. */
    private static void passage(MagicMesh m, float t, float dur, float len) {
        float f = ease(clamp(t / 4)), out = clamp((t - 4) / (dur - 4)); if (out >= 1) return; for (int k = 0; k < 3; k++) { n = 0; int c = m.some(20, 12); for (int i = 0; i <= c; i++) { float q = mix(out, 1, i / (float) c) * f, a = TAU * k / 3 + q * 7 - t * 0.5f, rr = 0.7f * sin(PI * Math.min(1, q * 0.9f + 0.05f)); to(len * q, -0.25f + cos(a) * rr * 0.7f, sin(a) * rr, 0.075f * (1 - out) * (0.15f + 0.85f * i / (float) c)); } MAT = k == 1 ? 2 : 1; rope(m, 3, t, 0.6f, k, WHITE, true); MAT = 0; }
        grains(m, len * out * 0.8f, -0.2f, 0, len * f, -0.2f, 0, t, 16, 0.14f * (1 - out), 7); flash(m, len * f, 0, 0, 0.9f, t - 3.5f, WHITE, CYAN, 3);
    }
    private static void door(MagicMesh m, float t, float dur, float r) {
        float up = ease(clamp(t / 4)), open = ease(clamp((t - 3) / 5)) * (1 - smooth(clamp((t - dur + 10) / 6))), sink = smooth(clamp((t - dur + 5) / 5)), s = 0.078f, y = G - 2.7f * (1 - up) - 2.7f * sink; boolean own = own(m, 0.2f, 0);
        float x = own ? 2.4f : 0.35f; DOOR.bend(1, 0, open * 105, 0); DOOR.bend(2, 0, -open * 105, 0); place(m, DOOR, x, Math.max(G - 2.6f, y), 0, 0, 0, -1, 0, 1, 0, s, WHITE);
        if (open > 0.05f && !own) { keyhole(m, x + 0.06f, G + 1.0f, 0, -1, 0, 0.9f * open, 1, t * 0.4f, 0, -1); pool(m, x + 0.12f, G + 1.1f, 0, -1, 0, 0, 0.72f * open, t * 0.3f, 0, WHITE); }
        twist(m, x, G + 0.05f, 0, 0, 1, 0, 1.15f, t * 0.3f, 4.5f * up * (1 - sink), 0.05f, 1); ringDust(m, x, 0, 1.0f, t, 10, 8, 3); if (t < dur - 6) grains(m, x - 0.1f, G + 0.2f, -0.6f, x - 0.1f, G + 2.0f, 0.6f, t, 10, 0.09f, 9); scar(m, x, 0, 0.9f, t, 1 - sink, 5, 4);
    }
    /** Master Key: the great key of three rings comes down over the hand; the ground under him is a lock, and its pins click up one after another as long as it lasts. */
    private static void mastery(MagicMesh m, float t, float dur, float r) {
        float in = ease(clamp(t / 7)), out = clamp((t - dur + 10) / 10); float bob = 0.07f * sin(t * 0.17f), spin = t * 0.05f;
        key(m, GREAT, own(m, 0, 0) ? 2.4f : -0.75f * cos(spin * 0.4f), 1.35f + bob + 1.6f * (1 - in) , own(m, 0, 0) ? -1.7f : -0.75f * sin(spin * 0.4f) - 0.7f, 0, -1, 0.001f, spin, 0.040f * in * (1 - out));
        for (int i = 0; i < 3; i++) { float a = TAU * i / 3 + t * 0.09f, rr = 1.05f; if (out < 1) key(m, SPIKE, cos(a) * rr, G + (own(m, 0, 0) ? 0.35f : 0.9f) + 0.2f * sin(t * 0.2f + i * 2), sin(a) * rr, -sin(a), 0.15f, cos(a), t * 0.1f, 0.022f * in * (1 - out)); }
        for (int i = 0; i < 8; i++) { float a = TAU * i / 8, q = (t * 0.035f + i / 8f) % 1, h = 0.05f + 0.20f * (float) Math.exp(-14 * q) ; block(m, cos(a) * 1.35f, G + h * in * (1 - out), sin(a) * 1.35f, -sin(a), 0, cos(a), 0, 1, 0, 0.12f, h * in * (1 - out), 0.07f, OWN, OWN, WHITE); }
        twist(m, 0, G + 0.06f, 0, 0, 1, 0, 1.55f, t * 0.06f, 6.2f * in * (1 - out), 0.05f, 0); twist(m, 0, G + 0.06f, 0, 0, 1, 0, 1.15f, -t * 0.09f, 3.8f * in * (1 - out), 0.035f, 1); grains(m, -0.8f, G + 0.2f, -0.8f, 0.8f, G + 1.4f, 0.8f, t, 10, 0.07f * (1 - out), 4);
    }
    private static void raise(MagicMesh m, float t, float dur, float p) {
        float in = ease(clamp(t / 6)); if (!own(m, 0, 0)) twist(m, 0, -0.7f + 0.06f * t, 0, 0, 1, 0, 0.75f, t * 0.5f, 5.5f * (1 - clamp((t - dur + 10) / 10)), 0.075f, 0); if (!own(m, 0, 0)) twist(m, 0, -0.3f + 0.05f * t, 0, 0, 1, 0, 0.6f, -t * 0.55f + 2, 4.5f * (1 - clamp((t - dur + 8) / 8)), 0.05f, 0);
        click(m, 0, 1.55f, -0.7f, 0.7f, t - 6); sparks(m, 0, G + 0.3f, 0, 0, 0.8f, 0, t, 14, 12, 0.18f, 0.8f, 7); shock(m, 0, 0, 0.6f + 0.2f * t, 0.3f * (1 - t / 18), clamp((t - 7) / 8), t, 3);
    }
    private static void shock(MagicMesh m, float x, float z, float R, float h, float tear, float ph, int salt) { if (tear >= 1 || h <= 0) return; TEAR = tear; MAT = 0; crest(m, x, z, R, h, 8, 0.3f, ph, salt); TEAR = 0; }
    /** Bolted Door: six heavy doors of iron and oak fall from the air round him, one after another, and every bolt slides home. */
    private static void bolted(MagicMesh m, float t, float dur, float r) {
        int c = 6; float R = Math.max(1.9f, r * 0.8f), out = dur - t; boolean own = own(m, 0, 0); for (int i = 0; i < c; i++) { float a = TAU * (i + 0.5f) / c, land = 4 + i * 1.1f, e = t - land, fall = clamp((t - i * 1.1f) / 4), y = G + 4.5f * (1 - fall * fall) + (e > 0 && e < 3 ? 0.18f * sin(PI * e / 3) : 0), lean = out < 14 - i ? smooth(clamp((14 - i - out) / 9)) : 0; if (t < i * 1.1f || own && cos(a) > 0.8f) continue;
            float cx = cos(a) * R, cz = sin(a) * R, lx = cos(a) * lean, lz = sin(a) * lean; for (int b = 0; b < 3; b++) VAULT.bend(1 + b, 0, 0, 0);
            float Yx = lx * 0.99f, Yy = 1 - 0.99f * lean, Yz = lz * 0.99f, l = 1 / far(Yx, Yy, Yz); if (e > -4) place(m, VAULT, cx, y - (out < 4 ? (4 - out) * 0.12f : 0), cz, -sin(a), 0, cos(a), Yx * l, Yy * l, Yz * l, 0.052f, WHITE);
            if (e >= 0 && e < 12) { dust(m, cx * 1.05f, G + 0.2f, cz * 1.05f, 0.3f + 0.05f * e, i, 0.6f * (1 - e / 12)); } if (e >= 2 && e < 8) click(m, cx * 0.92f, G + 0.9f, cz * 0.92f, 0.45f, e - 2); }
        float in = clamp((t - 8) / 8), q = 1 - clamp((14 - out) / 8); twist(m, 0, G + 0.07f, 0, 0, 1, 0, R * 0.72f, t * 0.03f, 6.2f * in * q, 0.07f, 0); if (t > 9 && q > 0 && !own) keyhole(m, 0, G + 3.0f + 0.08f * sin(t * 0.1f), 0, m.eye(0), m.eye(2), 0.42f * ease(clamp((t - 9) / 6)) * q, 1, t * 0.2f, 0, -1);
        scar(m, 0, 0, R * 1.1f, t - 9, q, 8, 3); shock(m, 0, 0, R * (0.9f + 0.05f * t), 0.35f * (1 - clamp((t - 9) / 12)) * clamp(t - 9), clamp((t - 14) / 8), t, 5);
    }
    /** Unlock: every lock that held them falls open: padlocks spring, the shackles drop as broken links, a key turns backwards over each head. */
    private static void unlocked(MagicMesh m, float t, float dur, float r) {
        float out = clamp((t - dur + 10) / 10); int c = m.some(8, 5); for (int i = 0; i < c; i++) { float a = TAU * i / c + 0.2f, e = t - 3 - i * 0.7f, pop = ease(clamp(e / 3)), d = r * (0.45f + 0.4f * rnd(i, 2)), y = G + 1.15f - (e > 8 ? Math.min(1.0f, 0.014f * (e - 8) * (e - 8)) : 0); if (out >= 1) continue; PADLOCK.bend(1, 0, 0, -55 * pop);
            place(m, PADLOCK, cos(a) * d, y * ease(clamp(t / 4)), sin(a) * d, sin(a), 0, -cos(a), 0, 1, 0, 0.036f * (1 - out), WHITE); if (e >= 0) click(m, cos(a) * d, y, sin(a) * d, 0.5f, e); }
        for (int i = 0; i < c * 2; i++) { float a = TAU * i / (c * 2), e = t - 4 - (i % 4), d = r * 0.5f + 0.12f * Math.max(0, e); if (e < 0 || out >= 1) continue; float y = G + 0.9f - 0.018f * e * e; loopLink(m, cos(a) * d, Math.max(G + 0.05f, y), sin(a) * d, y < G + 0.06f ? 1.4f : e * 0.5f + i, 0.13f * (1 - out)); }
        float up = ease(clamp(t / 6)); key(m, GREAT, 0, G + 2.7f + 0.9f * (1 - up), 0, 0, -1, 0.001f, -t * 0.14f, 0.048f * up * (1 - out));
        for (int k = 0; k < 2; k++) { float q = clamp((t - 4 - 5 * k) / 14); if (q > 0 && q < 1 && !own(m, 0, 0)) twist(m, 0, G + 0.1f + 0.3f * q, 0, 0, 1, 0, r * ease(q), t * 0.1f, 6.28f, 0.11f * (1 - q), k); }
        for (int i = 0, z = m.some(16, 8); i < z; i++) { float q = (t * 0.035f + rnd(i, 6)) % 1, a = TAU * rnd(i, 7), d = r * (float) Math.sqrt(rnd(i, 8)), s = 0.18f * sin(PI * q) * (1 - out); if (!own(m, cos(a) * d, sin(a) * d)) dash(m, cos(a) * d, G + 0.1f + 2.0f * q, sin(a) * d, 0, s, 0, 0.28f * s, CYAN, PALE); }
    }
    private static void loopLink(MagicMesh m, float x, float y, float z, float a, float r) { if (r < 0.02f) return; n = 0; for (int i = 0; i <= 10; i++) { float w = TAU * (i % 10) / 10; to(x + cos(w) * r * cos(a), y + sin(w) * r * 0.7f, z + cos(w) * r * sin(a), r * 0.28f); } rope(m, 2, 0, 0, 1, 0xFFB8B0A8, true); }
    private static void freed(MagicMesh m, float t, float dur, float p) {
        float out = clamp((t - dur + 8) / 8); boolean me = own(m, 0, 0); if (me) for (int i = 0; i < 6; i++) { float a = TAU * i / 6 + 0.5f; keyhole(m, cos(a) * 2.6f, -0.35f + 0.03f * t, sin(a) * 2.6f, -cos(a), -sin(a), 0.22f * (1 - out), ease(clamp((t - i % 3) / 5)), -t * 0.3f, 0, -1); }
        for (int i = 0; i < 2; i++) twist(m, 0, -0.85f + (me ? 0.04f : 0.07f) * t + (me ? 0.3f : 0.5f) * i, 0, 0, 1, 0, me ? 2.2f : 0.55f, (i == 0 ? 1 : -1) * t * 0.4f + i * 3, 5f * (1 - out), 0.06f, i); keyhole(m, 0, 1.2f, 0, m.eye(0), m.eye(2), 0.30f * (1 - out), ease(clamp(t / 5)), -t * 0.3f, 0, -1); sparks(m, 0, 0.1f, 0, 0, 0.5f, 0, t, 12, 10, 0.12f, 0.7f, 2);
    }
    /** Locked Domain: a room with no door: walls of black stone, each with a great keyhole facing inward, rise round the spot; keys hang over the middle and point down. */
    private static void domain(MagicMesh m, float t, float dur, float r) {
        float out = clamp((t - dur + 14) / 14); int c = m.some(7, 6); float R = r * 0.92f; for (int i = 0; i < c; i++) { float a = TAU * (i + 0.5f) / c, up = ease(clamp((t - i * 0.6f) / 8)) * (1 - smooth(clamp(out * 1.6f - 0.06f * i))), h = 2.4f * 0.0625f; if (up <= 0) continue; float cx = cos(a) * R, cz = sin(a) * R; place(m, WALL, cx, G - 2.5f * (1 - up), cz, sin(a), 0, -cos(a), 0, 1, 0, 0.105f, WHITE);
            if (t > 8 + i && out < 0.3f) pool(m, cx * 0.96f, G + 1.32f, cz * 0.96f, -cos(a), 0, -sin(a), 0.26f * clamp((t - 8 - i) / 4), t * 0.2f + i, 0, WHITE); if (t < 16) dust(m, cx, G + 0.2f, cz, 0.45f, i, 0.6f * (1 - t / 16)); }
        float q = 1 - out, in = ease(clamp((t - 8) / 8)); for (int i = 0; i < 4; i++) { float a = TAU * i / 4 + t * 0.03f, stab = (t + i * 5) % 20 / 20f, dip = stab > 0.8f ? sin(PI * (stab - 0.8f) * 5) * 0.9f : 0; key(m, SPEAR, cos(a) * R * 0.45f, G + 3.6f - dip + 2f * (1 - in), sin(a) * R * 0.45f, 0, -1, 0.001f, t * 0.05f, 0.040f * in * q); }
        twist(m, 0, G + 0.08f, 0, 0, 1, 0, R * 0.75f, t * 0.04f, 6.25f * in * q, 0.09f, 1); twist(m, 0, G + 0.08f, 0, 0, 1, 0, R * 0.40f, -t * 0.07f, 5.0f * in * q, 0.07f, 0);
        for (int i = 0; i < c && !own(m, 0, 0); i += 2) { float a = TAU * (i + 0.5f) / c, b = TAU * (i + 3.5f) / c; n = 0; for (int j = 0; j <= 12; j++) { float f = j / 12f; to(mix(cos(a), cos(b), f) * R, G + 2.55f + 0.5f * sin(PI * f), mix(sin(a), sin(b), f) * R, 0.045f * in * q); } rope(m, 2, t, 0, i, WHITE, true); }
    }
    private static void shut(MagicMesh m, float t, float dur, float p) {
        keyhole(m, 0, 0.55f, 0, m.eye(0), m.eye(2), 0.8f * p * (1 - clamp((t - dur + 10) / 10)), ease(clamp(t / 5)), t * 0.3f, 0, t > dur - 8 ? t - dur + 8 : -1); click(m, 0, 0.3f, 0, 1.0f * p, t - 4); for (int i = 0; i < 3; i++) twist(m, 0, -0.5f + 0.5f * i, 0, 0, 1, 0, 0.7f + 0.15f * i, t * 0.3f * (i % 2 * 2 - 1) + i * 2, 4f * clamp(t / 6) * (1 - clamp((t - dur + 10) / 10)), 0.045f, i % 2);
    }
    /** Key Armory: keys of every size stand in a crown behind his back, points up, waiting. */
    private static void crown(MagicMesh m, float t, float dur, float r) {
        float out = clamp((t - dur + 10) / 10), in; boolean own = own(m, 0, 0); for (int i = 0; i < 9; i++) { float a = (i - 4) * 0.36f, e = ease(clamp((t - Math.abs(i - 4) * 1.2f) / 6)); if (e <= 0 || out >= 1) continue; float big = i % 2 == 0 ? 1 : 0.72f, x = -0.55f - 0.1f * Math.abs(i - 4) * 0.4f, y = G + 1.45f + cos(a) * 1.15f * e + 0.06f * sin(t * 0.14f + i * 1.7f), z = sin(a) * 1.75f * e;
            PaintFigure f = i == 4 ? GREAT : i % 4 == 0 ? SPEAR : i % 4 == 1 ? SPIKE : i % 4 == 2 ? SPEAR : SKULL; if (own && Math.abs(i - 4) < 2) continue; key(m, f, x, y - out * out * 1.6f, z, sin(out * 2) * 0.4f, cos(a * 0.8f), sin(a * 0.8f), t * 0.02f + i, (i == 4 ? 0.042f : 0.040f * big) * e * (1 - out)); if (t < 14) grains(m, x, G + 0.3f, z * 0.6f, x, y, z, t, 2, 0.12f, i); }
        keyhole(m, -0.75f, G + 1.45f, 0, 1, 0, 0.55f * (1 - out), own ? 0 : ease(clamp(t / 8)), t * 0.15f, 0, -1); twist(m, 0, G + 0.06f, 0, 0, 1, 0, 1.4f, t * 0.05f, 5f * clamp(t / 8) * (1 - out), 0.05f, 0);
    }
    private static void spear(MagicMesh m, float t, float dur, float len) {
        float f = clamp(t / Math.min(7, 3 + len * 0.25f)), gone = clamp((t - 5) / (dur - 6)), x = 0.3f + (len - 0.6f) * f, up = (int) (len * 53) % 2 == 0 ? 0.8f : 0.3f, side = ((int) (len * 31) % 5 - 2) * 0.35f;
        float b = sin(PI * f); if (f < 1) key(m, SPEAR, x, up * (1 - f) + 0.4f * b, side * (1 - f), 1, -up / len + 0.4f * PI * cos(PI * f) / len, -side / len, t * 0.7f, 0.038f);
        if (gone < 1) pour(m, 0.3f, up, side, len - 0.6f, 0, 0, 0.4f, 0, gone * f, f, 0.045f, t, 0, WHITE, 3); if (t < 4) twist(m, 0.3f, up, side, 1, 0, 0, 0.22f + 0.07f * t, t, 4.5f * (1 - t / 4), 0.035f, 0);
    }
    private static void nailed(MagicMesh m, float t, float dur, float p) {
        float k = Math.min(1.6f, Math.max(0.6f, p)), out = clamp((t - dur + 6) / 6); if (out < 1) key(m, SPEAR, -0.45f * k, 0.15f, 0, 1, -0.25f + 0.06f * sin(t * 3) * (float) Math.exp(-0.25f * t), 0.1f, 0.5f, 0.033f * k * (1 - out)); keyhole(m, -0.4f * k, 0.1f, 0, -1, 0.4f, 0.55f * k, ease(clamp(t / 3)), t * 0.3f, -1, t > dur - 8 ? t - dur + 8 : -1); click(m, -0.35f * k, 0.1f, 0, 0.8f * k, t); rubble(m, 0, 0, t, dur, 3, 0.6f * k, 0.5f, 0.07f, 3);
    }
    /** Janus Abigail: doors of the other space open in a ring overhead, one by one ... */
    private static void magicDoor(MagicMesh m, float t, float dur, float p) {
        boolean me = p > 1.5f && own(m, 0, 0); float X = me ? mix(3.6f, 0.4f, smooth((t - 12) / 14)) : 0; if (me && t > 27) return;      // whoever opens it sees it open ahead and goes through
        float open = ease(clamp(me ? t / 5 : (t - 4) / 7)), out = clamp((t - dur + 9) / 9), grow = ease(clamp(t / (me ? 3 : 6))), s = (p > 1.5f ? 0.085f : 0.052f) * grow * (1 - smooth(out)); if (s < 0.004f) return;
        DOOR.bend(1, 0, open * 112, 0); DOOR.bend(2, 0, -open * 112, 0); place(m, DOOR, X, -s * 17, 0, 0, 0, -1, 0, 1, 0, s, WHITE);
        if (open > 0.05f && !me) { int w = p > 1.5f ? 1 : (int) (Math.abs(m.eye(0) * 7 + m.eye(2) * 3)) % 3; pool(m, 0.08f, -s * 2, 0, 1, 0, 0, s * 9.5f * open, t * 0.35f, 1, WHITE); pool(m, -0.08f, -s * 2, 0, -1, 0, 0, s * 9.5f * open, -t * 0.35f, 1, WHITE); }
        if (p > 1.5f) { twist(m, X, 0, 0, 1, 0, 0, s * 22, t * 0.1f, 6.2f * grow * (1 - out), 0.06f, 2); twist(m, X, 0, 0, 1, 0, 0, s * 27, -t * 0.14f, 4.0f * grow * (1 - out), 0.04f, 0); }
        sparks(m, X + 0.1f, -s * 2, 0, 1, 0, 0, t - 5, 12, 8, 0.12f, 0.8f, 3);
    }
    /** ... and each pours out another's magic: fire, ice, lightning and wind, braided. */
    private static void venting(MagicMesh m, float t, float dur, float len) {
        float f = ease(clamp(t / 8)), gone = clamp((t - 8) / (dur - 9)); if (gone >= 1) return; int which = (int) (len * 97) % 4;
        for (int i = 0; i < 3; i++) { int k = (which + i) % 4; float a = TAU * i / 3 + which, w = 0.13f - 0.03f * i; int tone = k == 0 ? 0xFFFF8040 : k == 1 ? 0xFFC8F4FF : k == 2 ? 0xFFFFF27A : 0xFFB0FFB8; if (k == 2) { n = 0; int c = m.some(18, 12); for (int j = 0; j <= c; j++) { float q = mix(gone, 1, j / (float) c) * f; to(len * q, (j % 2 == 0 ? 0.28f : -0.22f) * sin(PI * q) * (0.5f + rnd(j + (int) t, 3)), (rnd(j + (int) t, 5) - 0.5f) * 0.7f * sin(PI * q), 0.07f * (1 - gone)); } rope(m, 2, 0, 0, 1, tone, true); }
            else pour(m, 0, 0, 0, len, 0, 0, cos(a) * 0.55f, sin(a) * 0.6f, gone * f, f, w * (1 - 0.6f * gone), t * (k == 3 ? 2 : 1), k == 1 ? 1 : 0, tone, i); }
        if (t < 6) pool(m, 0.05f, 0, 0, 1, 0, 0, 0.3f * (1 - t / 6), t, 1, WHITE);
    }
    private static void element(MagicMesh m, float t, float dur, float p) {
        float k = Math.min(1.5f, Math.max(0.8f, p * 1.6f)), out = clamp((t - dur + 7) / 7); for (int i = 0; i < 4; i++) { float a = TAU * i / 4 + 0.4f, e = ease(clamp((t - i * 0.6f) / 3)); int tone = i == 0 ? 0xFFFF8040 : i == 1 ? 0xFFC8F4FF : i == 2 ? 0xFFFFF27A : 0xFFB0FFB8; twist(m, 0, -0.3f + 0.25f * i, 0, 0.3f * cos(a), 1, 0.3f * sin(a), (0.45f + 0.16f * i) * k * e, a + t * 0.35f, 3.8f * (1 - out), 0.08f * (1 - out), 0);
            float d = 1.2f * k * e; if (e > 0 && out < 1) tooth(m, cos(a) * 0.35f, G - 0.05f, sin(a) * 0.35f, cos(a) * 0.5f, 1, sin(a) * 0.5f, d * (1 - out), 0.14f, cos(a) * 0.2f, 0, sin(a) * 0.2f, i, i == 0 ? 0xFFFFA860 : i == 3 ? 0xFFB8FFC0 : WHITE, i % 2 == 1 ? 1 : 0); }
        click(m, 0, 0.1f, 0, 1.1f * k, t); shock(m, 0, 0, 0.5f + 0.16f * t, 0.45f * (1 - t / 14) * clamp(t), clamp((t - 6) / 6), t, 2); rubble(m, 0, 0, t, dur, 5, 1.0f, 0.8f, 0.10f, 6);
    }
    /** A spike of one element: ice, flame or whatever its colour says. */
    private static void tooth(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float h, float r, float bx, float by, float bz, int salt, int tone, int mat) {
        if (h < 0.04f) return; axes(dx, dy, dz); int c = m.some(6, 4), rows = m.some(5, 3); for (int j = 0; j < rows; j++) { float q = 1 - j / (rows - 1f), w = r * (1 - q) * (0.55f + 0.45f * (1 - q)) + (j == 0 ? 0 : 0.012f), H = h * q, b = q * q; for (int i = 0; i <= c; i++) { float a = TAU * (i % c) / c + salt, u = cos(a) * w, v = sin(a) * w; put(x + DX * H + bx * b + AAX * u + BBX * v, y + DY * H + by * b + AAY * u + BBY * v, z + DZ * H + bz * b + AAZ * u + BBZ * v); } } MAT = mat; skin(m, c + 1, true, 0.02f + 0.05f * r, 0, tone, salt); MAT = 0;
    }
    /** Doom's Gate: a gate of black stone and horns as high as a house stands up out of the ground before him; chains are strung from it, its leaves part a crack and the dark light behind builds up. */
    private static void doomGate(MagicMesh m, float t, float dur, float p) {
        float up = ease(clamp(t / 22)), open = smooth(clamp((t - 34) / 14)), out = clamp((t - dur + 14) / 14), shake = (t < 22 ? 0.05f : 0.02f * open) * sin(t * 2.9f) * (1 - out), s = 0.105f, y = -0.95f - 6.4f * (1 - up) - 6.4f * smooth(out);
        DOOMF.bend(1, 0, open * 62, 0); DOOMF.bend(2, 0, -open * 62, 0); place(m, DOOMF, 0.2f + shake, Math.max(-6.9f, y), 0, 0, 0, -1, 0, 1, 0, s, WHITE);
        if (open > 0.02f && out < 0.7f) { pool(m, 0.35f, 1.2f, 0, -1, 0, 0, 1.5f * open * (1 - out), t * 0.25f, 2, WHITE); for (int i = 0, z = m.some(14, 8); i < z; i++) { float q = (t * 0.07f + rnd(i, 3)) % 1, a = TAU * rnd(i, 4), d = 2.8f * (1 - q); dash(m, -0.4f - 1.4f * (1 - q), 1.2f + sin(a) * d, cos(a) * d, 0.3f, -sin(a) * 0.3f, -cos(a) * 0.3f, 0.05f, DARK, ROSE); } }
        for (int k = -1; k <= 1; k += 2) for (int j = 0; j < 9 && up > 0.6f; j++) { float f = j / 9f, q = (up - 0.6f) * 2.5f * (1 - out); if (f > q) continue; loopLink(m, -1.5f * f, mix(2.9f, -0.9f, f), k * mix(1.9f, 3.0f, f) + 0.04f * sin(t * 0.6f + j), j % 2 * 1.57f + 0.4f, 0.17f); }
        scar(m, 0, 0, 3.2f, t, 1 - out, 10, 3); rubble(m, 0.2f, 0, t - 1, 30, 14, 2.6f, 1.2f, 0.2f, 5); ringDust(m, 0.2f, 0, 2.2f, t - 4, 22, 9, 4); slabs(m, 0.2f, 0, 2.6f, t - 2, dur - 4, 9, 0.6f, 6);
    }
    /** ... and the beam: a torrent out of the gate, twisted of black and rose, keys tumbling in it. */
    private static void beam(MagicMesh m, float t, float dur, float len) {
        float f = ease(clamp(t / 5)), gone = clamp((t - 12) / (dur - 12)), w = 0.75f * ease(clamp(t / 3)) * (1 - gone); if (w < 0.03f) return; G = -2.2f;
        n = 0; int c = m.some(30, 18); for (int i = 0; i <= c; i++) { float q = i / (float) c * f; to(len * q, 0, 0, w * (i == 0 ? 0.3f : i == c ? 0.5f : 1 + 0.12f * sin(q * len * 2 - t * 1.9f))); } MAT = 3; rope(m, m.some(8, 5), t, 0.3f, 1, WHITE, true); MAT = 0;
        for (int k = 0; k < 3; k++) { n = 0; for (int i = 0; i <= c; i++) { float q = i / (float) c * f, a = TAU * k / 3 + q * len * 0.55f - t * 0.6f; to(len * q, cos(a) * w * 1.45f, sin(a) * w * 1.45f, w * 0.20f * (0.3f + 0.7f * sin(PI * Math.min(1, q * 0.95f + 0.03f)))); } MAT = 2; rope(m, 3, t, 1, k, WHITE, true); MAT = 0; }
        for (int i = 0; i < 4 && gone < 0.6f; i++) { float q = (t * 0.075f + i / 4f) % 1; if (q < f) key(m, i % 2 == 0 ? SKULL : SPIKE, len * q, cos(i * 2.4f + t * 0.3f) * w * 1.5f, sin(i * 2.4f + t * 0.3f) * w * 1.5f, 1, cos(t * 0.5f + i), sin(t * 0.4f + i), t * 0.6f, 0.040f); }
        for (int i = 0; i < 6; i++) { float q = (i + 0.5f) / 6; if (q < f) { dust(m, len * q, G + 0.3f, (i % 2 - 0.5f) * 1.6f, 0.55f, i, 0.5f * (1 - gone)); } } rubble(m, len * 0.5f, 0, t - 3, 20, 8, len * 0.25f, 1.0f, 0.18f, 7);
    }
    private static void doomHit(MagicMesh m, float t, float dur, float p) {
        float k = Math.min(2.2f, p * 1.2f), out = clamp((t - dur + 10) / 10); flash(m, 0, 0.2f, 0, 2.2f * k, t, WHITE, ROSE, 3); float q = ease(clamp(t / 8)); if (t < 14) { TEAR = clamp((t - 6) / 8); MAT = 3; bell(m, 0, 0.2f, 0, -1, 0, 0, 0.2f, 0.6f + 1.8f * k * q, -0.6f, 0.08f, 2, t, 8, 0.5f, 3); TEAR = 0; MAT = 0; }
        for (int i = 0; i < 9; i++) { float a = TAU * i / 9 + 0.2f, e = ease(clamp((t - 1 - (i % 3)) / 3)) * (1 - out), d = 0.5f * k; tooth(m, cos(a) * d, G - 0.1f, sin(a) * d, cos(a) * 0.6f, 1, sin(a) * 0.6f, (1.1f + 1.0f * rnd(i, 2)) * k * e * 0.7f, 0.22f * k, cos(a) * 0.3f, 0, sin(a) * 0.3f, i, WHITE, i % 2 == 0 ? 2 : 3); }
        keyhole(m, 0, 1.2f, 0, m.eye(0), m.eye(2), 0.9f * k * (1 - out), ease(clamp((t - 2) / 5)), t * 0.3f, 2, t > dur - 10 ? t - dur + 10 : -1); rubble(m, 0, 0, t, dur, 12, 1.8f * k, 1.3f, 0.18f, 5); scar(m, 0, 0, 2.0f * k, t, 1 - out, 9, 4); ringDust(m, 0, 0, 1.2f * k, t, 18, 9, 3); sparks(m, 0, 0.2f, 0, 0, 0.6f, 0, t, 14, 16, 0.3f, 1.2f, 7);
    }
    /** Gate of Keys: the flourish of the gate rising (the gate itself is the mod's own prop); the strikes and the end of it are small clicks. */
    private static void gateRise(MagicMesh m, float t, float dur, float p) {
        if (dur < 22) { float k = Math.min(1, p * 1.4f); keyhole(m, 0, 0.1f, 0, m.eye(0), m.eye(2), 0.5f * k, ease(clamp(t / 3)), t * 0.4f, 0, t > 6 ? t - 6 : -1); click(m, 0, 0.1f, 0, 0.8f * k, t); twist(m, 0, 0.1f, 0, m.eye(0), 0, m.eye(2), 0.55f, t * 0.6f, 4.5f * (1 - clamp(t / dur)), 0.05f, 0); return; }
        float G0 = -2.35f; G = G0; float out = clamp((t - dur + 10) / 10); for (int i = 0; i < 3; i++) twist(m, 0, G0 + 0.1f + 0.09f * t + i * 0.7f, 0, 0, 1, 0, 1.5f - 0.2f * i, (i % 2 * 2 - 1) * t * 0.3f + i, 5f * (1 - out), 0.08f, i % 2 == 0 ? 0 : 2);
        for (int i = 0; i < 6; i++) { float a = TAU * i / 6 + t * 0.07f, up = ease(clamp((t - i) / 10)); if (out < 1 && up > 0) key(m, i % 2 == 0 ? SPIKE : SKULL, cos(a) * 1.9f, G0 + 2.4f * up, sin(a) * 1.9f, -sin(a) * 0.3f, 1, cos(a) * 0.3f, t * 0.2f, 0.028f * (1 - out)); }
        rubble(m, 0, 0, t, 24, 10, 1.7f, 0.9f, 0.14f, 3); ringDust(m, 0, 0, 1.4f, t, 16, 8, 5); scar(m, 0, 0, 2.0f, t, 1 - out, 8, 6); sparks(m, 0, G0 + 0.3f, 0, 0, 1, 0, t - 4, 16, 14, 0.2f, 1, 4);
    }
    /** Key Guard: three great keys with gem bows go round him like sentries, each drawing its own line. */
    private static void guard(MagicMesh m, float t, float dur) {
        float in = ease(clamp(t / 6)), out = clamp((t - dur + 8) / 8); boolean own = own(m, 0, 0); G = -0.95f;
        for (int i = 0; i < 3; i++) { float a = TAU * i / 3 + t * 0.19f, R = 0.4f + 1.15f * in, x = cos(a) * R, z = sin(a) * R, y = -0.15f + 0.18f * sin(t * 0.2f + i * 2);
            if (out < 1) key(m, GREAT, x, y - out, z, -sin(a), 0.0f, cos(a), 1.2f, 0.033f * in * (1 - out)); n = 0; int c = m.some(14, 9); for (int j = 0; j <= c; j++) { float f = j / (float) c, b = a - 1.5f * (1 - f) - 0.45f; to(cos(b) * R, -0.15f + 0.18f * sin((t - 6 * (1 - f)) * 0.2f + i * 2), sin(b) * R, 0.05f * f * (1 - out)); } MAT = i == 1 ? 2 : 0; rope(m, 2, t, 0, i, WHITE, true); MAT = 0; }
        if (!own) keyhole(m, 0, 1.35f, 0, m.eye(0), m.eye(2), 0.38f * (1 - out), ease(clamp(t / 8)), t * 0.2f, 1, -1); twist(m, 0, G + 0.05f, 0, 0, 1, 0, 1.1f, -t * 0.1f, 5.5f * in * (1 - out), 0.045f, 2); flash(m, 0, 0.4f, 0, 1.0f, t, WHITE, GOLD, 3);
    }
    /** Lock Pick: a thin steel pick, a quick jab; the lock springs. */
    private static void pick(MagicMesh m, float t, float dur, float len) {
        float f = clamp(t / Math.min(8, 2 + len * 0.3f)), gone = clamp((t - 4) / (dur - 5)), jig = 0.07f * sin(t * 4.1f); if (f < 1) key(m, PICKF, mix(HX, len - 0.4f, f), mix(HY, 0, clamp(f * 2)) + jig, mix(HZ, 0, clamp(f * 2)), 1, jig, 0, sin(t * 3) * 0.6f, 0.050f);
        if (gone < 1) { n = 0; int c = m.some(30, 18); for (int i = 0; i <= c; i++) { float q = mix(gone, 1, i / (float) c) * f, x = mix(HX, len - 0.4f, q) - 0.4f; to(x, mix(HY, 0, clamp(q * 2)) + (i % 2 * 2 - 1) * 0.06f, mix(HZ, 0, clamp(q * 2)), 0.028f * (0.2f + 0.8f * i / (float) c)); } rope(m, 2, t, 0, 1, WHITE, false); } if (t < 3) sparks(m, HX, HY, HZ, 1, 0.3f, 0, t, 5, 5, 0.08f, 0.5f, 2);
    }
    private static void sprung(MagicMesh m, float t, float dur, float p) {
        float open = ease(clamp((t - 5) / 4)), out = clamp((t - dur + 7) / 7), fall = t > 10 ? Math.min(1.2f, 0.012f * (t - 10) * (t - 10)) : 0; PADLOCK.bend(1, 0, 0, -65 * open); place(m, PADLOCK, -0.6f, 0.05f - fall, 0, 0, 0, 1, 0, 1, 0, 0.060f * ease(clamp(t / 3)) * (1 - out), WHITE); key(m, PICKF, -1.05f - 0.2f * open, 0.05f - 0.14f - fall, 0.02f * sin(t * 5), 1, 0.06f * sin(t * 6) * (1 - open), 0, open * 1.2f, 0.038f * (1 - out));
        click(m, -0.65f, 0.1f, 0, 1.0f, t - 5); for (int i = 0; i < 3; i++) { float e = t - 6 - i; if (e > 0 && e < 14) loopLink(m, -0.4f - 0.05f * e, Math.max(G + 0.05f, 0.4f + 0.1f * e - 0.02f * e * e + 0.2f * i), (i - 1) * 0.12f * e, e * 0.6f + i, 0.12f); } twist(m, -0.6f, 0.1f, 0, -1, 0, 0, 0.6f, -t * 0.4f, 4.2f * clamp(t / 4) * (1 - open), 0.045f, 1);
    }
    /** Gate of the Last Lock: 0 keys rise all round the field; 30-110 two doors as high as towers stand up on either side; 110 dead still; 130 the doors swing shut and every lock on the field turns at once; 190 on it all comes down. */
    private static void lastLock(MagicMesh m, float t, float dur, float r) {
        float grow = ease(clamp((t - 20) / 50)), after = t - 130, end = clamp((t - dur + 40) / 36), R = r * 0.86f; boolean lo = m.detail() < 0.6f, own = own(m, 0, 0); float shut = after < 0 ? 0 : ease(clamp(after / 5)), calm = after < 0 ? clamp((t - 112) / 6) : 0;
        // the two doors: far left and far right of him, swinging in
        for (int k = -1; k <= 1; k += 2) { float s = 0.30f * grow; if (s < 0.01f) continue; float ang = 1.25f * (1 - shut), cx = R * 0.62f, cz = k * R * 0.55f * (1 - 0.82f * shut), y = G - 11f * (1 - grow) - 11f * smooth(clamp((after - 26) / 22));
            DOOR.bend(1, 0, 0, 0); DOOR.bend(2, 0, 0, 0); float ox = -cos(k * ang * 0.5f), oz = -sin(k * ang * 0.5f); if (y > G - 10.5f && after < 48) place(m, DOOR, cx, y, cz, -oz, 0, ox, 0, 1, 0, s, WHITE); if (grow >= 1 && after < 6) pool(m, cx - 0.55f, G + 4.6f, cz, -1, 0, 0, 1.7f * (1 - shut), t * 0.1f * (1 - calm), k < 0 ? 0 : 1, WHITE); }
        // the keys: they rise, turn to the middle, and at the lock plunge
        for (int i = 0, c = lo ? 4 : 6; i < c; i++) { float a = TAU * i / c + 0.15f, e = t - 6 - i * 3 * (18f / c) * 0.8f, up = ease(clamp(e / 14)); if (up <= 0 || end >= 0.7f || after > 30) continue; float d = r * (0.42f + 0.36f * rnd(i, 2)), y = G + up * (3.0f + 2.8f * rnd(i, 3)) + 0.12f * sin(t * 0.12f + i) * (1 - calm), go = after < 0 ? 0 : clamp((after - (i % 4) * 2) / 5); go *= go; float x = cos(a) * d, z = sin(a) * d, turn = smooth(clamp((t - 85) / 25)); key(m, i % 3 == 1 ? SPIKE : SPEAR, x, mix(y, G + 0.7f, go), z, -cos(a) * 0.4f * turn, -(0.3f + 0.7f * turn), -sin(a) * 0.4f * turn, go > 0.99f ? 1.57f : t * 0.04f * (1 - calm) + i, 0.050f * (1 - clamp(end * 1.4f)));  }
        // the lock on the ground
        float draw = clamp((t - 10) / 60); twist(m, 0, G + 0.09f, 0, 0, 1, 0, r * 0.62f, -t * 0.02f * (1 - calm), 6.28f * draw * (1 - end), 0.14f, 0); twist(m, 0, G + 0.09f, 0, 0, 1, 0, r * 0.35f, t * 0.04f * (1 - calm), 6.28f * draw * (1 - end), 0.10f, 1);
        // the great keyhole and its key over the middle
        float H = G + 8.0f; if (!own || t > 12) { keyhole(m, 0, H, 0, 1, 0, 2.2f * grow * (1 - smooth(end)), clamp((t - 24) / 40), t * 0.12f * (1 - calm) + (after > 0 ? after * 0.3f : 0), 1, end > 0 ? end * 30 : -1); }
        float dive = after < 0 ? 0 : ease(clamp(after / 4)); key(m, GREAT, -2.4f - 1.2f * calm + 2.0f * dive, H, 0, 1, 0, 0, smooth(clamp((after - 4) / 6)) * 1.57f, 0.11f * ease(clamp((t - 55) / 20)) * (1 - clamp(end * 2)));
        if (after >= 0) { for (int j = 0; j < 2; j++) { float e = after - 14 * j, q = clamp(e / 10); if (e > 0 && q < 1) shock(m, 0, 0, r * (1.0f - 0.85f * q), 1.1f * sin(PI * clamp(q + 0.1f)), clamp((q - 0.75f) * 4), t, j); } flash(m, -0.4f, H, 0, 4, after - 4, WHITE, GOLD, 5); sparks(m, 0, H, 0, 0, -0.2f, 0, after - 4, 18, 12, 0.5f, 1.8f, 6); scar(m, 0, 0, r * 0.7f, after - 1, 1 - end, 10, 4); slabs(m, 0, 0, 3.0f, after, 70, 6, 0.8f, 6); }
    }
}
