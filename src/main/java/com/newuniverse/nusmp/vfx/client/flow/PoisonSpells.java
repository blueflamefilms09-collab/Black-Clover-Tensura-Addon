package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Poison Magic: wet violet venom with dark bubbles that pours, pools and splashes, beasts made of it, and clouds that eat the ground. */
final class PoisonSpells extends MagicArt {
    private static final String[] PAGES = {"venom_bolt", "toxic_cloud", "plague_nova", "acid_ball", "curse_workers_neighbor", "verbotenes_obst", "poison_clouds_abode", "venom_needle_volley", "blight_spit", "badger_burrow",
        "withering_touch", "miasma_mantle", "antidote_draught", "paralytic_sting", "poison_fog_bomb", "venom_rain", "pestilence_stream", "deluge_of_venom", "ultimate_poison"};
    private static final int BOLT = 0, CURTAIN = 1, NOVA = 2, ACID = 3, CURSE = 4, FRUIT = 5, ABODE = 6, NEEDLE = 7, SPIT = 8, BURROW = 9, WITHER = 10, MANTLE = 11, ANTIDOTE = 12, STING = 13, BOMB = 14, RAIN = 15, STREAM = 16, DELUGE = 17, ULTIMATE = 18;
    private static final float W0 = 456, W1 = 456;
    @Override String[] pages() { return PAGES; }
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        int from = m.quads();
        G = -1.5f; if (len < 0.6f) { wisp(m, HX, HY, HZ, 0.28f, t, dur, 8, 3, VIOL); return true; }
        switch (spell) { case BOLT -> badgers(m, t, dur, len); case CURTAIN -> curtain(m, t, dur); case NOVA -> basilisk(m, t, dur, len); case ACID -> acid(m, t, dur, len); case FRUIT -> fruit(m, t, dur, len); case NEEDLE -> needles(m, t, dur, len);
            case SPIT -> spit(m, t, dur, len); case BURROW -> { G = -0.98f; burrow(m, t, dur, len); OwnEye.ahead(m, 0, len, 1.6f); }      // a dash is sent one block over the feet
            case WITHER -> wither(m, t, dur, len); case STREAM -> stream(m, t, dur, len); default -> { return false; } } if (spell == CURTAIN) part(m, from); return true;
    }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        G = 0.02f;
        switch (spell) { case CURSE -> neighbors(m, t, dur, Math.max(3, Math.min(8, r))); case ABODE -> abode(m, t, dur); case MANTLE -> { mantle(m, t, dur); OwnEye.calm(m, t, dur); } case ANTIDOTE -> draught(m, t, dur); case STING -> sting(m, t, dur); case BOMB -> bomb(m, t, dur);
            case RAIN -> rain(m, t, dur, Math.max(3, Math.min(9, r))); case DELUGE -> deluge(m, t, dur); case ULTIMATE -> venoms(m, t, dur); default -> { return false; } } return true;
    }
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        G = -0.97f;
        switch (spell) { case FRUIT -> fruitHit(m, t, dur); case NEEDLE -> needleHit(m, t, dur); case SPIT -> spitHit(m, t, dur); default -> { return false; } } return true;
    }
    @Override float blow(int spell, float dur) { return switch (spell) { case ULTIMATE -> dur > 200 ? 160 : -1; default -> -1; }; }
    static final int WHITE = 0xFFFFFFFF, DUST = 0xFF8E7F70, MUD = 0xFF5A4238, SOIL = 0xFF6B4A32, TURF = 0xFF5C8A3A;
    static final float TAU = 6.2832f, PI = 3.1416f;
    static final int KIT = picture("magic_kit_poison");
    /** Where the ground lies in the frame that is drawn. */
    private static float G = -1.5f;
    /** Where in the frame of a cast (from the eyes along the look) the right hand is. */
    private static final float HX = 0.70f, HY = -0.34f, HZ = 0.36f;
    private static final float[] SEE = new float[10], Q = new float[20]; private static final int[] C = new int[4];
    private static final int MOST = 40;
    private static final float[] PX = new float[MOST], PY = new float[MOST], PZ = new float[MOST], PW = new float[MOST], PL = new float[MOST]; private static int n;
    private static boolean own(MagicMesh m, float x, float z) { return Math.abs(m.eye(0) - x) < 0.7f && Math.abs(m.eye(2) - z) < 0.6f; }
    private static int shade(int c, float k) { return c & 0xFF000000 | Math.min(255, (int) ((c >> 16 & 255) * k)) << 16 | Math.min(255, (int) ((c >> 8 & 255) * k)) << 8 | Math.min(255, (int) ((c & 255) * k)); }
    private static float mid(float t, float a, float b) { return clamp((t - a) / (b - a)); }
    /** A small picture of the sheet (its corner u, v and size in pixels) that turns to the eye; {@code turn} rolls it. */
    private static void bit(MagicMesh m, float x, float y, float z, float half, float tall, float turn, int u, int v, int w, int h, int tone) {
        if (half < 0.008f) return; m.facing(x, y, z, SEE); float c = cos(turn), s = sin(turn);
        for (int i = 0; i < 4; i++) { float a = i == 1 || i == 2 ? 1 : -1, b = i > 1 ? 1 : -1, A = (a * c - b * s) * half, B = (a * s + b * c) * tall; Q[i * 5] = x + SEE[3] * A + SEE[6] * B; Q[i * 5 + 1] = y + SEE[7] * B; Q[i * 5 + 2] = z + SEE[5] * A + SEE[8] * B; Q[i * 5 + 3] = (u + (a > 0 ? w - 0.05f : 0.05f)) / 512; Q[i * 5 + 4] = (v + (b > 0 ? 0.05f : h - 0.05f)) / 512; C[i] = tone; }
        m.face(KIT, false, Q, C);
    }
    /** A picture of the sheet lying on the ground, {@code left} of it (its thin parts go first). */
    private static void lay(MagicMesh m, float x, float y, float z, float half, float turn, int u, int v, int w, int tone, float left) {
        if (half < 0.02f || left <= 0.01f) return; for (int i = 0; i < 4; i++) { float a = turn + (i + 0.5f) * PI / 2, r = half * 1.4142f; Q[i * 5] = x + cos(a) * r; Q[i * 5 + 1] = y; Q[i * 5 + 2] = z + sin(a) * r; Q[i * 5 + 3] = (u + (i == 0 || i == 3 ? w - 0.05f : 0.05f)) / 512; Q[i * 5 + 4] = (v + (i < 2 ? w - 0.05f : 0.05f)) / 512; C[i] = alpha(tone, left); }
        m.face(KIT, false, Q, C);
    }
    /** A clod of the meadow or a stone: a little cube in plain colours, lit from above; {@code W0}: the white spot of the sheet. */
    private static void cube(MagicMesh m, float x, float y, float z, float half, float a, float b, int side, int top) {
        half *= debris(m, x, y, z); if (half < 0.015f) return; float ca = cos(a), sa = sin(a), cb = cos(b), sb = sin(b);
        for (int f = 0; f < 6; f++) { float ny = 0; for (int k = 0; k < 4; k++) { float p = k == 1 || k == 2 ? 1 : -1, q = k > 1 ? 1 : -1, g = f % 2 == 0 ? 1 : -1, X = f < 2 ? g : p, Y = f < 2 ? q : f < 4 ? g : q, Z = f < 2 ? p : f < 4 ? q : g, X2 = X * ca - Z * sa, Z2 = X * sa + Z * ca, Y2 = Y * cb - Z2 * sb, Z3 = Y * sb + Z2 * cb; Q[k * 5] = x + X2 * half; Q[k * 5 + 1] = y + Y2 * half; Q[k * 5 + 2] = z + Z3 * half; Q[k * 5 + 3] = (W0 + 4f) / 512; Q[k * 5 + 4] = (W1 + 4f) / 512; ny += Y2 * 0.25f; }
            int c = shade(f == 2 ? top : side, 0.72f + 0.30f * ny + 0.05f * (f % 3)); for (int k = 0; k < 4; k++) C[k] = c; m.face(KIT, false, Q, C); }
    }
    /** Clods torn out of the ground: up, over and down again; they roll to a stop and sink away. {@code e} ticks since. */
    private static void clods(MagicMesh m, float x, float z, float e, float stay, int many, float from, float far, float up, float size, int salt) {
        if (e < 0 || e > stay) return; for (int i = 0, k = m.some(many, many / 2); i < k; i++) { float a = TAU * (i + rnd(i, salt)) / k, T = 7 + 7 * rnd(i, salt + 1), q = e / T, h = up * (0.4f + 0.6f * rnd(i, salt + 2)), s = size * (0.5f + 0.7f * rnd(i, salt + 3)) * (1 - smooth((e - stay * (0.7f + 0.3f * rnd(i, salt + 4)) + 4) / 4)), d = from + far * (0.3f + 0.7f * rnd(i, salt + 5)) * (q < 1 ? q : 1 + 0.12f * ease(q - 1)), y = G + s * 0.8f + (q < 1 ? h * 4 * q * (1 - q) : 0), g = Math.min(e, T) * (0.3f + 0.3f * rnd(i, salt + 6)); cube(m, x + cos(a) * d, y, z + sin(a) * d, s, g + i, g * 1.3f, SOIL, i % 2 == 0 ? TURF : SOIL); }
    }
    private static void dust(MagicMesh m, float x, float y, float z, float half, int i, float left) { m.sprite(SMOKE, false, x, y, z, half, i * 1.7f, alpha(blend(DUST, MUD, rnd(i, 9)), left)); }
    private static void ringDust(MagicMesh m, float x, float z, float r, float e, float life, int many, int salt) { if (e < 0) return; for (int i = 0, k = m.some(many, many / 2); i < k; i++) { float q = e / (life * (0.7f + 0.3f * rnd(i, salt))); if (q >= 1) continue; float a = TAU * (i + rnd(i, salt + 1)) / k, d = r * (0.6f + 0.6f * ease(q)); dust(m, x + cos(a) * d, G + 0.15f + 0.5f * q, z + sin(a) * d, r * (0.12f + 0.20f * q), i, 0.7f * (1 - q)); } }
    /** A figure from Blender with its own x axis along X and its height along Y ({@code tall} stretches it, {@code flip} -1 mirrors it), each side lit as it turns to the sky. Bends set before are used and cleared. */
    private static void place(MagicMesh m, PaintFigure f, float x, float y, float z, float Xx, float Xy, float Xz, float Yx, float Yy, float Yz, float size, float tall, float flip) {
        float Zx = Xy * Yz - Xz * Yy, Zy = Xz * Yx - Xx * Yz, Zz = Xx * Yy - Xy * Yx; int from = m.quads(); f.draw(m, 0, 0, 0, size, 0, 0, -999, 999, 1, WHITE); PaintFigure.rest();
        for (int p = from * 12; p < m.quads() * 12; p += 3) { float a = m.pos[p] * flip, b = m.pos[p + 1] * tall, c = m.pos[p + 2]; m.pos[p] = x + Xx * a + Yx * b + Zx * c; m.pos[p + 1] = y + Xy * a + Yy * b + Zy * c; m.pos[p + 2] = z + Xz * a + Yz * b + Zz * c; }
        lit(m, from);
    }
    private static void lit(MagicMesh m, int from) {
        for (int i = from; i < m.quads(); i++) { int p = i * 12; float ax = m.pos[p + 3] - m.pos[p], ay = m.pos[p + 4] - m.pos[p + 1], az = m.pos[p + 5] - m.pos[p + 2], bx = m.pos[p + 9] - m.pos[p], by = m.pos[p + 10] - m.pos[p + 1], bz = m.pos[p + 11] - m.pos[p + 2], nx = ay * bz - az * by, ny = az * bx - ax * bz, nz = ax * by - ay * bx, l = 1 / Math.max(1e-9f, (float) Math.sqrt(nx * nx + ny * ny + nz * nz)); if (nx * (m.eye(0) - m.pos[p]) + ny * (m.eye(1) - m.pos[p + 1]) + nz * (m.eye(2) - m.pos[p + 2]) < 0) l = -l;
            float k = 0.60f + 0.50f * clamp(0.42f - 0.30f * nx * l + 0.66f * ny * l + 0.28f * nz * l); for (int c = i * 4; c < i * 4 + 4; c++) m.col[c] = shade(m.col[c], k); }
    }
    /** In the caster's own view a wall or cloud parts ahead of them: faces in the middle of the view are folded away. */
    private static void part(MagicMesh m, int from) {
        if (!own(m, 0, 0)) return;
        for (int q = from; q < m.quads(); q++) { int i = q * 12; float x = (m.pos[i] + m.pos[i + 3] + m.pos[i + 6] + m.pos[i + 9]) / 4, z = (m.pos[i + 2] + m.pos[i + 5] + m.pos[i + 8] + m.pos[i + 11]) / 4;
            if (x > 0 && Math.abs(z) < x * 0.45f) for (int k = 3; k < 12; k++) m.pos[i + k] = m.pos[i + k % 3]; }
    }
    private static final PaintFigure BADGER = fg("badger"), BASILISK = fg("basilisk"), TOAD = fg("toad"), STINGT = fg("sting"), CLAW = fg("claw"), HOUSE = fg("house"), DOLL = fg("doll"), HAND = fg("hand"),
        MASK = fg("mask"), BOTTLE = fg("bottle"), CAULDRON = fg("cauldron"), BOMBF = fg("bomb"), NEEDLEF = fg("needle");
    private static PaintFigure fg(String n) { return new PaintFigure("poison_" + n, KIT); }
    private static final int VIOL = 0xFF9C50CC, DEEP = 0xFF622A8C, LILAC = 0xFFCC98EC, ACIDC = 0xFFB0E444, SICK = 0xFF729C2C, MUSTARD = 0xFFC4AC3C, MINT = 0xFF90F0CC, PALE = 0xFFF0E8F8, DIRTC = 0xFF9A7450;
    private static float clear(MagicMesh m, float x, float y, float z, float r) { float a = m.eye(0) - x, b = m.eye(1) - y, c = m.eye(2) - z; return smooth(((float) Math.sqrt(a * a + b * b + c * c) - r) / (r * 0.35f)); }
    private static void fig(MagicMesh m, PaintFigure f, float x, float y, float z, float size, float yaw, float tip, float left) { if (left > 0.05f && size > 0.001f) { int was = m.quads(); f.draw(m, x, y, z, size, yaw, tip, -99, 99, 0.1f, alpha(WHITE, left)); lit(m, was); } PaintFigure.rest(); }
    /** A figure that pushes up out of the ground; only what is above it is drawn. {@code up} 0..1. */
    private static void rise(MagicMesh m, PaintFigure f, float x, float z, float size, float tall, float up, float yaw, float left) {
        if (up <= 0.02f || left <= 0.05f) { PaintFigure.rest(); return; } float y = G - (1 - clamp(up)) * tall; int was = m.quads(); f.draw(m, x, y, z, size, yaw, 0, G - y - 0.02f, 99, 0.1f, alpha(WHITE, left)); lit(m, was); PaintFigure.rest();
    }
    private static void puff(MagicMesh m, float x, float y, float z, float half, int i, float a, int tone) {
        if (a > 1) a = 1; a *= clear(m, x, y, z, half * 0.9f + 0.6f); if (a < 0.06f || half < 0.03f) return;
        bit(m, x, y, z, half, half * 0.92f, (rnd(i, 17) - 0.5f) * 0.5f, (i & 3) * 64, 384, 64, 64, alpha(tone, a));
    }
    private static void drop(MagicMesh m, float x, float y, float z, float half, int tone) { if (half > 0.008f && y > G - 0.05f) bit(m, x, y, z, half * clear(m, x, y, z, 0.8f), half * 1.3f * clear(m, x, y, z, 0.8f), 0, 320, 384, 16, 16, tone); }
    private static void pool(MagicMesh m, float x, float z, float r, float turn, float left, int tone) { lay(m, x, G + 0.02f + 0.012f * frac(turn), z, r, turn, 0, 448, 64, tone, left); }
    private static void to(float x, float y, float z, float w) { if (n < MOST) { PX[n] = x; PY[n] = y; PZ[n] = z; PW[n++] = w; } }
    /** The points collected with {@code to} as one stream of liquid, its width along (upx, upy, upz); it runs with {@code flow}. */
    private static void rope(MagicMesh m, float upx, float upy, float upz, float flow, int tone) {
        for (int i = 0; i + 1 < n; i++) { float u0 = 258 + 30 * frac(i * 0.37f - flow); for (int j = 0; j < 4; j++) { int k = j == 1 || j == 2 ? i + 1 : i; float s = j > 1 ? 1 : -1; Q[j * 5] = PX[k] + upx * PW[k] * s; Q[j * 5 + 1] = PY[k] + upy * PW[k] * s; Q[j * 5 + 2] = PZ[k] + upz * PW[k] * s; Q[j * 5 + 3] = (j == 1 || j == 2 ? u0 + 30 : u0) / 512f; Q[j * 5 + 4] = (j > 1 ? 386 : 446) / 512f; C[j] = tone; } m.face(KIT, false, Q, C); }
        n = 0;
    }
    /** A wet lump: a few tumbling blocks of venom, with drips falling off it. */
    private static void lump(MagicMesh m, float x, float y, float z, float r, float t, int salt, int side, int top) {
        if (r < 0.02f) return; cube(m, x, y, z, r * 0.72f, t * 0.21f + salt, t * 0.16f, side, top);
        for (int i = 0, k = m.some(7, 5); i < k; i++) { float a = i * 2.4f + t * 0.3f, b = i * 1.7f + t * 0.22f; cube(m, x + cos(a) * r * 0.62f, y + sin(b) * r * 0.55f, z + sin(a) * r * 0.62f, r * (0.3f + 0.12f * sin(t * 0.5f + i)), a, b, i % 3 == 0 ? top : side, top); }
        for (int i = 0; i < 4; i++) { float q = frac(t * 0.11f + i * 0.27f + salt * 0.1f); drop(m, x - q * r * 1.6f, y - r - q * q * 1.3f, z + (rnd(i, salt) - 0.5f) * r, r * 0.2f * (1 - q), side); }
    }
    /** A splash: a crown of liquid tongues that rise and fall back, thrown drops, and the pool it leaves. */
    private static void splash(MagicMesh m, float x, float z, float size, float e, float left, int tone, int drops, int salt) {
        if (e < 0 || left <= 0.05f) return; float q = e / 13;
        pool(m, x, z, size * (0.35f + 0.85f * ease(e / 9)), salt * 0.7f, left, tone);
        if (q < 1) for (int i = 0, k = m.some(9, 7); i < k; i++) { float a = i * TAU / k + rnd(i, salt), h = size * (0.55f + 0.7f * rnd(i, salt + 1)), c = cos(a), s = sin(a);
            for (int j = 0; j <= 4; j++) { float f = j / 4f * Math.min(1, q * 2.2f), d = size * (0.3f + 0.9f * ease(q) * (0.4f + f)); to(x + c * d, G + h * sin(PI * Math.min(1, f * 0.85f)) * (1 - q * q), z + s * d, size * 0.17f * (1 - 0.75f * j / 4f) * (1 - q * 0.6f)); }
            rope(m, -s, 0, c, t0(e), alpha(tone, left)); drop(m, x + c * size * (0.9f + 1.3f * q), G + h * (0.4f + 1.6f * q - 1.9f * q * q), z + s * size * (0.9f + 1.3f * q), size * 0.11f, drops); }
    }
    private static float t0(float e) { return e * 0.13f; }
    /** Bubbles that swell on a pool and pop. */
    private static void bubbles(MagicMesh m, float x, float z, float r, float t, float on, int many, int salt, int tone) {
        if (on <= 0.05f) return; for (int i = 0, k = m.some(many, many / 2); i < k; i++) { float q = frac(t * 0.035f * (0.7f + rnd(i, salt)) + rnd(i, salt + 1)), a = i * 2.4f + salt, d = r * (float) Math.sqrt((i + 0.5f) / k); drop(m, x + cos(a) * d, G + 0.06f + q * q * 0.5f, z + sin(a) * d, (0.05f + 0.1f * q) * on * (q < 0.92f ? 1 : 0), tone); }
    }
    /** Fumes that drift up off a place. */
    private static void fumes(MagicMesh m, float x, float y, float z, float r, float high, float size, int many, int salt, float t, float on, int a, int b) {
        if (on <= 0.05f) return; for (int i = 0, k = m.some(many, many * 2 / 3); i < k; i++) { float q = frac(t * 0.022f * (0.7f + rnd(i, salt)) + rnd(i, salt + 1)), g = i * 2.39996f + salt, d = r * (float) Math.sqrt((i + 0.5f) / k); puff(m, x + cos(g + t * 0.012f) * d, y + high * q, z + sin(g + t * 0.012f) * d, size * (0.5f + 0.9f * q), i + salt, on * (1 - q) * 1.5f * smooth(q * 6), i % 3 == 0 ? b : a); }
    }
    private static void wisp(MagicMesh m, float x, float y, float z, float r, float t, float dur, int many, int salt, int tone) {
        float left = 1 - smooth((t - dur + 5) / 5);
        for (int i = 0, k = m.some(many, many / 2); i < k; i++) { float q = frac(t * 0.045f + rnd(i, salt)), a = TAU * rnd(i, salt + 1) + t * 0.2f, d = r * (0.3f + 0.6f * q); puff(m, x + cos(a) * d, y + r * (1.4f * q - 0.4f), z + sin(a) * d, r * (0.3f + 0.3f * q), i + salt, (1 - q) * 1.3f * left, tone); drop(m, x + cos(a + 1) * d, y + r * q, z + sin(a + 1) * d, r * 0.13f * (1 - q) * left, LILAC); }
    }
    /** A ring of cloud that rolls outward along the ground. */
    private static void ring(MagicMesh m, float x, float z, float r, float t, float life, int many, float half, int a, int b) {
        float q = t / life; if (q >= 1 || q < 0) return; float d = r * ease(q);
        for (int i = 0, k = m.some(many, many * 2 / 3); i < k; i++) { float g = i * TAU / k; puff(m, x + cos(g) * d, G + half * 0.7f, z + sin(g) * d, half * (0.6f + q), i, 1.1f - q, i % 2 == 0 ? a : b); }
    }
    private static float fly(float t, float dur) { return clamp((t - 2) / Math.max(1, dur - 3)); }
    private static float out(float t, float dur, float over) { return 1 - smooth((t - dur + over) / over); }
    private static float atanYaw(float x, float z) { return (float) Math.atan2(x, z); }
    // Aufwachen Dachs: three badgers of venom break out of a puddle at the caster's feet and run the foe down
    private static void badgers(MagicMesh m, float t, float dur, float len) {
        float left = out(t, dur, 4); pool(m, 1.6f, 0.9f, 0.9f * ease(t / 4), 0.3f, left, VIOL); wisp(m, HX, HY, HZ, 0.26f, t, 9, 8, 4, VIOL);
        for (int i = 0; i < 3; i++) { float e = t - 1 - i * 2.2f; if (e < 0) continue; float go = clamp(e / Math.max(6, dur - 8)), x = 1.7f + (Math.max(4, len) - 1.7f) * go, z = (i == 0 ? 0.95f : i == 1 ? -1.25f : 2.0f) * (1 - smooth((go - 0.65f) / 0.35f) * 0.75f), hop = Math.abs(sin(e * 0.62f + i)), in = ease(e / 4), sw = sin(e * 1.24f + i) * 0.8f;
            PaintFigure.bend(3, sw, 0, 0); PaintFigure.bend(4, sw * 0.7f, 0, 0); PaintFigure.bend(5, -sw, 0, 0); PaintFigure.bend(6, -sw * 0.7f, 0, 0); PaintFigure.bend(2, 0.35f + 0.3f * hop, 0, 0); PaintFigure.bend(7, -0.4f + 0.3f * hop, sin(e * 0.7f) * 0.4f, 0);
            fig(m, BADGER, x, G + hop * 0.45f, z, (i == 0 ? 0.052f : 0.043f) * in, PI / 2, (0.5f - hop) * 0.3f, left);
            for (int k = 1; k < 5; k++) { float back = x - 0.7f * k; if (back < 1.5f) break; pool(m, back, z + 0.1f * sin(k * 2f + i), 0.36f - 0.05f * k, i + k * 0.31f, left * (1 - k / 5.5f), k % 2 == 0 ? DEEP : VIOL); drop(m, back + 0.3f, G + 0.25f + 0.5f * frac(e * 0.13f + k * 0.3f), z + (rnd(k, i) - 0.5f) * 0.7f, 0.09f, LILAC); }
            puff(m, x - 0.9f, G + 0.35f, z, 0.4f * in, i, left * 0.9f, DEEP);
            if (go >= 1) splash(m, x + 0.3f, z, 0.9f, e - Math.max(6, dur - 8), left, VIOL, LILAC, i + 2); }
    }
    // Violett Schirm: an umbrella of liquid poison stands before the caster and pours down in a curtain
    private static void curtain(MagicMesh m, float t, float dur) {
        float left = out(t, dur, 7), up = ease(t / 6), open = ease((t - 3) / 6), cx = 3.4f, top = G + 3.6f * up;
        for (int j = 0; j <= 5; j++) to(HX + (cx - HX) * Math.min(1, up) * j / 5f, HY + (top - HY) * sin(PI / 2 * j / 5f) * up, HZ * (1 - j / 5f), 0.09f); rope(m, 0, 0, 1, t * 0.09f, alpha(VIOL, left * out(t, 12, 5)));
        if (open > 0.02f) for (int i = 0, k = m.some(13, 11); i < k; i++) { float a = -1.45f + 2.9f * i / (k - 1f), c = cos(a), s = sin(a), R = 2.7f * open;
            for (int j = 0; j <= 4; j++) { float f = j / 4f; to(cx + (c - 1) * R * 0.5f * f + c * R * 0.3f * f, top + 0.45f * sin(PI * f) - 0.85f * f * f, s * R * f, 0.08f + 0.2f * f * open); } rope(m, -s, 0, c, t * 0.07f + i * 0.2f, alpha(i % 2 == 0 ? VIOL : DEEP, left));
            float ex = cx + (c - 1) * R * 0.5f + c * R * 0.3f, ez = s * R, ey = top - 0.85f, fall = ease((t - 7 - (i % 3)) / 7);
            for (int j = 0; j <= 4; j++) { float f = j / 4f * fall; to(ex + 0.06f * sin(t * 0.4f + j * 1.7f + i), ey + (G - ey) * f, ez + 0.05f * sin(t * 0.3f + j + i * 2), (0.13f + 0.05f * sin(j * 2.2f - t * 0.6f + i)) * (1 - 0.3f * f)); } if (fall > 0.02f) rope(m, -s, 0, c, t * 0.16f + i * 0.4f, alpha(i % 3 == 0 ? LILAC : VIOL, 0.92f * left)); else n = 0;
            if (fall > 0.98f) { pool(m, ex, ez, 0.5f, i * 0.37f, left, DEEP); drop(m, ex + 0.3f * sin(i + t * 0.4f), G + 0.1f + 0.5f * frac(t * 0.1f + i * 0.3f), ez, 0.08f, LILAC); }
            drop(m, ex, ey - 1.5f * frac(t * 0.08f + i * 0.37f), ez + 0.2f, 0.07f, LILAC); }
        for (int i = 0, k = m.some(9, 7); i < k; i++) { float a = i * 2.4f + t * 0.03f, d = 1.5f * open * (float) Math.sqrt((i + 0.5f) / k); puff(m, cx + cos(a) * d * 0.6f, top + 0.45f, sin(a) * d, 0.55f * open, i, left, i % 3 == 0 ? DEEP : VIOL); }
        bubbles(m, cx, 0, 2.4f, t, left * open, 12, 3, LILAC);
    }
    // Basilisk's Breath: the head of a basilisk rears beside the caster and breathes a cone of venom cloud
    private static void basilisk(MagicMesh m, float t, float dur, float len) {
        float left = out(t, dur, 6), up = ease(t / 7), bx = 2.0f, bz = 1.75f, lunge = ease((t - 9) / 3) * 0.6f;
        float aim = (float) Math.atan2(8, -bz); PaintFigure.bend(3, -0.25f + 0.25f * ease((t - 8) / 3), 0, 0); PaintFigure.bend(4, 0.65f * ease((t - 8) / 3) * out(t, dur, 8), 0, 0);
        rise(m, BASILISK, bx + lunge, bz - lunge * 0.3f, 0.08f, 2.9f, up, aim, left);
        pool(m, bx, bz, 1.5f * ease(t / 6), 0.2f, left, DEEP); bubbles(m, bx, bz, 1.3f, t, left, 9, 4, LILAC); splash(m, bx, bz, 1.0f, t, left * out(t, 14, 6), VIOL, LILAC, 5);
        float e = t - 10; if (e < 0) return; float reach = Math.min(len, 1.1f * e + 1), mx = bx + 1.2f, my = G + 2.0f, mz = bz - 0.45f;
        for (int i = 0, k = m.some(34, 24); i < k; i++) { float f = frac(e * 0.05f + i / (float) k), d = f * reach, g = i * 2.39996f, wide = 0.12f + d * 0.2f, x = mx + d, y = Math.max(G + 0.3f, my - d * 0.1f + sin(g) * wide * 0.6f), z = mz * Math.max(0, 1 - d / 6) + cos(g) * wide;
            puff(m, x, y, z, 0.22f + d * 0.075f, i, left * out(e, dur - 10, 9) * (1.3f - f), i % 4 == 0 ? ACIDC : i % 2 == 0 ? VIOL : DEEP); if (i % 2 == 0) drop(m, x + 0.3f, y - 0.4f, z, 0.07f + 0.004f * d, i % 4 == 0 ? ACIDC : LILAC); }
        for (int i = 0; i < 6; i++) { float x = 3 + i * 1.4f; if (x < mx + reach) pool(m, x, (i % 2 == 0 ? 0.7f : -0.6f), 0.55f + 0.08f * i, i * 0.43f, left, i % 2 == 0 ? DEEP : SICK); }
    }
    // Acid Ball: a hissing sphere of acid thrown from the hand
    private static void acid(MagicMesh m, float t, float dur, float len) {
        float go = fly(t, dur), x = HX + (len - HX) * go, in = smooth(t / 3), y = HY * (1 - ease(go * 3)), z = HZ * (1 - ease(go * 3)), left = out(t, dur, 1.5f);
        if (go < 1) { lump(m, x, y, z, 0.42f * in * left, t, 3, SICK, ACIDC); for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + t * 0.55f; drop(m, x + cos(a * 0.5f) * 0.15f, y + sin(a) * 0.38f, z + cos(a) * 0.38f, 0.06f * in * left, ACIDC); } }
        for (int i = 1, k = m.some(14, 10); i < k; i++) { float back = x - 0.42f * i; if (back < HX) break; puff(m, back, y + 0.02f * i * sin(i * 2f), z + 0.02f * i * cos(i * 2.7f), 0.1f + 0.012f * i, i, (1 - i / 14f) * left, i % 2 == 0 ? ACIDC : SICK); drop(m, back, y - 0.05f * i - 0.2f * frac(t * 0.1f + i * 0.3f), z + 0.2f * sin(i * 1.9f), 0.05f, ACIDC); }
        for (int i = 3; i < 12; i += 2) if (i < x) pool(m, i, 0.15f * sin(i), 0.3f, i * 0.29f, out(t, dur, 4), SICK);
        if (go < 0.02f) wisp(m, HX, HY, HZ, 0.3f, t, dur, 8, 5, ACIDC);
    }
    // Verbotenes Obst: a heavy fruit of liquid venom swells above the hands and is thrown
    private static void fruit(MagicMesh m, float t, float dur, float len) {
        float grow = ease(t / 8), go = clamp((t - 9) / Math.max(1, dur - 10)), x = 1.5f + (len - 1.5f) * go, y = 0.55f * (1 - go) + sin(PI * go) * 1.3f - 0.1f, z = 0.55f * (1 - go), r = 0.66f * grow * out(t, dur, 1);
        lump(m, x, y, z, r, t * 0.45f, 7, DEEP, VIOL);
        for (int i = 0; i < 3; i++) { to(x, y + r * 0.8f, z, 0.05f); to(x + 0.1f * (i - 1), y + r * 1.15f, z + 0.12f * (i - 1), 0.05f); to(x + 0.34f * (i - 1), y + r * 1.25f + 0.06f, z + 0.3f * (i - 1), 0.11f * grow); to(x + 0.55f * (i - 1), y + r * 1.15f, z + 0.46f * (i - 1), 0.01f); rope(m, 0.7f, 0, 0.7f, 0, alpha(SICK, out(t, dur, 1))); }
        if (go <= 0) for (int i = 0; i < 5; i++) { float a = i * TAU / 5 + t * 0.25f; for (int j = 0; j <= 4; j++) { float f = j / 4f; to(HX + (x - HX) * f + 0.3f * sin(PI * f) * cos(a), HY + (y - HY) * f + 0.3f * sin(PI * f) * sin(a), HZ + (z - HZ) * f, 0.022f * sin(PI * f) + 0.008f); } rope(m, 0, 0.7f, 0.7f, t * 0.2f, alpha(VIOL, grow)); }
        else for (int i = 1; i < 9; i++) { float g = go - i * 0.045f; if (g < 0) break; float bx = 1.5f + (len - 1.5f) * g, by = 0.55f * (1 - g) + sin(PI * g) * 1.3f - 0.1f; puff(m, bx, by, 0.55f * (1 - g), 0.3f - 0.02f * i, i, 1 - i / 9f, i % 2 == 0 ? VIOL : DEEP); drop(m, bx, by - 0.35f - 0.1f * i, 0.55f * (1 - g), 0.08f, LILAC); }
    }
    private static void fruitHit(MagicMesh m, float t, float dur) {
        float left = out(t, dur, 8); splash(m, 0, 0, 2.6f, t, left, VIOL, LILAC, 2); splash(m, 0.3f, -0.2f, 1.5f, t - 3, left, DEEP, VIOL, 9);
        for (int i = 0, k = m.some(14, 10); i < k; i++) { float a = i * 2.4f, q = t / 14, d = 0.3f + 2.2f * ease(q) * (0.5f + 0.5f * rnd(i, 2)); if (q < 1) lump(m, cos(a) * d, -0.2f + (rnd(i, 3) * 2.6f - 0.3f) * q * 2 - 1.9f * q * q, sin(a) * d, 0.16f * (1 - q * 0.6f), t, i, DEEP, VIOL); }
        fumes(m, 0, G + 0.2f, 0, 1.6f, 2.6f, 0.45f, 12, 3, t, left * ease((t - 5) / 6), VIOL, ACIDC); bubbles(m, 0, 0, 2.0f, t, left, 12, 7, LILAC);
    }
    // Venom Needle Volley: four barbed needles in a fan from a flick of the hand
    private static void needles(MagicMesh m, float t, float dur, float len) {
        float left = out(t, dur, 1.5f); wisp(m, HX, HY, HZ, 0.28f, t, 8, 8, 6, SICK);
        for (int i = 0; i < 4; i++) { float e = t - i * 1.1f; if (e < 0) continue; float go = clamp(e / Math.max(1, dur - 4)), side = i - 1.5f, x = HX + 0.4f + (len - HX - 0.4f) * go, y = HY + (i % 2 == 0 ? 0.28f : 0.02f) * sin(PI * go) - HY * go, z = HZ * (1 - go) + side * 0.62f * sin(PI * Math.min(1, go * 0.9f + 0.05f));
            fig(m, NEEDLEF, x, y, z, 0.036f * ease(e / 2), PI / 2 - side * 0.12f * cos(PI * go), 0, left);
            for (int j = 0; j <= 4; j++) { float back = x - j * 0.55f; if (back < HX) break; to(back, y, z - side * 0.02f * j, 0.085f * (1 - j / 4.3f)); } rope(m, 0, 0.75f, 0.66f, t * 0.3f + i, alpha(i % 2 == 0 ? ACIDC : VIOL, left));
            for (int j = 1; j < 4; j++) drop(m, x - 0.6f * j, y - 0.12f * j - 0.15f * frac(t * 0.13f + j * 0.3f), z, 0.045f, ACIDC); }
    }
    private static void needleHit(MagicMesh m, float t, float dur) {
        float left = out(t, dur, 6), e = ease(t / 3);
        for (int i = 0; i < 4; i++) { float side = i - 1.5f, z = side * 0.4f, y = -0.25f + (i % 2) * 0.55f; fig(m, NEEDLEF, -0.55f - 0.5f * (1 - e), y, z, 0.038f, PI / 2 - side * 0.3f, (i % 2 == 0 ? -1 : 1) * 0.2f, left);
            for (int j = 0; j <= 4; j++) { float f = j / 4f, q = ease(t / 7); to(0.1f + f * 1.3f * q, y + f * (0.3f - 1.1f * f) * q, z * (1 + f * q), 0.1f * (1 - f) * out(t, 13, 6)); } rope(m, 0, 0, 1, t * 0.2f, alpha(i % 2 == 0 ? ACIDC : VIOL, left)); }
        splash(m, 0.2f, 0, 1.2f, t - 1, left, VIOL, ACIDC, 4); for (int i = 0, k = m.some(10, 7); i < k; i++) { float a = i * 2.4f, d = 0.2f + 1.3f * ease(t / 10); puff(m, cos(a) * d * 0.7f, 0.1f + sin(a) * d * 0.6f, sin(a * 1.7f) * d, 0.3f + 0.02f * t, i, left * (1.2f - t / 18), i % 2 == 0 ? SICK : VIOL); }
    }
    // Blight Spit: a squat toad of blight heaves up beside the caster and spits a lumpy glob
    private static void spit(MagicMesh m, float t, float dur, float len) {
        float up = ease(t / 6), left = out(t, dur, 4), tx = 2.7f, tz = 1.6f, gape = ease((t - 6) / 3) * out(t, 20, 6);
        PaintFigure.bend(1, 0.8f * gape, 0, 0); rise(m, TOAD, tx, tz, 0.062f, 1.3f, up, (float) Math.atan2(7, -tz), left); pool(m, tx, tz, 1.2f * ease(t / 5), 0.6f, left, MUSTARD); bubbles(m, tx, tz, 1.1f, t, left, 8, 3, MUSTARD);
        float go = clamp((t - 8) / Math.max(1, dur - 9)); if (t < 8) return; float x = tx + 0.6f + (len - tx - 0.6f) * go, y = G + 0.75f + (0 - G - 0.75f) * go + sin(PI * go) * 1.2f, z = tz * (1 - go) - 0.15f * (1 - go);
        if (go < 1) lump(m, x, y, z, 0.34f, t, 11, SICK, MUSTARD);
        for (int i = 1; i < 10; i++) { float g = go - i * 0.04f; if (g < 0) break; float bx = tx + 0.6f + (len - tx - 0.6f) * g, by = G + 0.75f + (0 - G - 0.75f) * g + sin(PI * g) * 1.2f, bz = tz * (1 - g); puff(m, bx, by, bz, 0.26f - 0.016f * i, i, (1 - i / 10f) * left, i % 2 == 0 ? MUSTARD : SICK); drop(m, bx, by - 0.25f - 0.08f * i, bz, 0.07f, MUSTARD); }
    }
    private static void spitHit(MagicMesh m, float t, float dur) {
        float left = out(t, dur, 8); splash(m, 0, 0, 1.7f, t, left, MUSTARD, SICK, 8);
        for (int i = 0, k = m.some(14, 10); i < k; i++) { float a = i * 2.4f, q = ease(t / 8), d = q * (0.3f + 1.3f * rnd(i, 2)); puff(m, cos(a) * d, -0.35f + rnd(i, 3) * 1.5f * q - 0.015f * t, sin(a) * d, 0.3f + 0.25f * rnd(i, 4), i, left * (1.3f - t / 26), i % 3 == 0 ? SICK : MUSTARD); }
        clods(m, 0, 0, t, 24, 10, 0.3f, 1.6f, 1.2f, 0.12f, 5); fumes(m, 0, G + 0.2f, 0, 1.3f, 1.8f, 0.35f, 8, 9, t, left * ease((t - 8) / 6), SICK, MUSTARD);
    }
    // Poison Badger Burrow: the earth humps and breaks along a tunnel, and the badger bursts out at its end
    private static void burrow(MagicMesh m, float t, float dur, float len) {
        float left = out(t, dur, 6), end = Math.max(5, Math.min(len, 12)), go = clamp(t / Math.max(1, dur * 0.6f)), head = 1.8f + (end - 1.8f) * go, e = t - dur * 0.6f;
        for (float x = 1.8f; x < head; x += 0.62f) { int i = (int) (x * 7); float age = (head - x) / ((end - 1.8f) / (dur * 0.6f)), hump = ease(age / 2.5f) * (1 - 0.35f * ease((age - 4) / 8)), z = sin(x * 1.3f) * 0.3f;
            cube(m, x, G + 0.14f * hump, z, 0.25f * hump * left, i, i * 0.4f, SOIL, TURF); cube(m, x + 0.2f, G + 0.07f, z + 0.42f, 0.14f * hump * left, i * 2, i, SOIL, SOIL); cube(m, x - 0.1f, G + 0.07f, z - 0.45f, 0.15f * hump * left, i * 3, i, SOIL, TURF);
            if (i % 3 == 0) { pool(m, x, z, 0.5f, i * 0.17f, left, DEEP); puff(m, x, G + 0.4f + 0.02f * age, z, 0.28f + 0.012f * age, i, left * (1 - age / 22), VIOL); } }
        if (go < 1) { clods(m, head, sin(head * 1.3f) * 0.3f, frac(t * 0.16f) * 7, 8, 6, 0.2f, 0.7f, 0.8f, 0.11f, (int) (t * 0.16f)); return; }
        float q = clamp(e / 9), leapY = G - 0.9f + 3.0f * sin(PI * 0.72f * q), x = end + 0.9f * q; splash(m, end, 0, 1.5f, e, left, VIOL, LILAC, 6); clods(m, end, 0, e, 20, 12, 0.3f, 1.8f, 1.8f, 0.16f, 11);
        PaintFigure.bend(2, 0.8f, 0, 0); PaintFigure.bend(3, -0.9f, 0, 0); PaintFigure.bend(4, -0.9f, 0, 0); PaintFigure.bend(5, 0.7f, 0, 0); PaintFigure.bend(6, 0.7f, 0, 0); fig(m, BADGER, x, leapY, 0, 0.07f * ease(e / 2), PI / 2, -0.75f + 1.1f * q, left);
    }
    // Withering Touch: two rotting hands reach out of the caster's sides; what their breath passes over dies
    private static void wither(MagicMesh m, float t, float dur, float len) {
        float left = out(t, dur, 6), reach = ease(t / 8), end = Math.max(4, Math.min(len, 9));
        for (int s = -1; s <= 1; s += 2) { float x = 1.2f + (end * 0.55f) * reach, z = s * (2.0f - 1.0f * ease((t - 8) / 8)), y = -0.45f + 0.15f * sin(t * 0.35f + s), curl = 0.15f + 0.8f * ease((t - 8) / 5);
            for (int k = 0; k < 4; k++) { PaintFigure.bend(2 + k * 2, curl * 0.6f, 0, 0); PaintFigure.bend(3 + k * 2, curl, 0, 0); } fig(m, HAND, x, y, z, 0.043f, PI / 2 + s * 0.3f, 0.05f, left * ease(t / 3));
            for (int j = 0; j <= 6; j++) { float f = j / 6f, bx = 0.5f + (x - 1.3f) * f; to(bx, y - 0.5f * sin(PI * f) - 0.25f * (1 - f) + 0.08f * sin(t * 0.4f + j), z * f + s * 0.45f * (1 - f) + s * 0.25f * sin(PI * f), 0.06f + 0.11f * f); } rope(m, 0, 0.9f, 0.4f * s, t * 0.08f, alpha(DEEP, left)); }
        float e = t - 7; if (e < 0) return;
        for (int i = 0, k = m.some(20, 14); i < k; i++) { float f = frac(e * 0.05f + i / (float) k), d = f * Math.min(end, e * 0.8f + 1), g = i * 2.4f; puff(m, 1.8f + d, -0.7f + sin(g) * (0.1f + d * 0.08f) - d * 0.06f, cos(g) * (0.15f + d * 0.14f), 0.18f + d * 0.055f, i, left * (1.2f - f), i % 3 == 0 ? MUSTARD : DEEP); }
        for (int i = 0; i < 12; i++) { float x = 2.4f + i * (end - 1.5f) / 12, z = sin(i * 2.4f) * (0.4f + i * 0.12f), a = ease((e - i * 0.7f) / 5); pool(m, x, z, 0.6f * a, i * 0.31f, left, 0xFF6A5634);
            for (int k = 0; k < 3; k++) { float g = k * 2.1f + i, h = 0.45f * (1 - ease((e - i * 0.7f - 3) / 9) * 0.8f); to(x + cos(g) * 0.15f, G, z + sin(g) * 0.15f, 0.04f); to(x + cos(g) * 0.3f, G + h * a, z + sin(g) * 0.3f, 0.025f); to(x + cos(g) * (0.45f + 0.4f - h), G + h * h * a, z + sin(g) * (0.45f + 0.4f - h), 0.008f); rope(m, -sin(g), 0, cos(g), 0, alpha(0xFF9A7C40, left * a)); } }
    }
    // Pestilence Stream: the plague doctor's mask hangs at the shoulder and breathes a long ribbon of pestilence
    private static void stream(MagicMesh m, float t, float dur, float len) {
        float left = out(t, dur, 7), in = ease(t / 6), end = Math.max(6, Math.min(len, 14));
        fig(m, MASK, 2.2f, 0.05f + 0.06f * sin(t * 0.3f), 1.6f, 0.038f * in, PI / 2 - 0.12f, 0.12f, left); puff(m, 1.9f, -0.2f, 1.7f, 0.4f * in, 2, left, DEEP);
        float e = t - 5; if (e < 0) return; float reach = Math.min(end, e * 0.9f);
        for (int s = 0; s < 3; s++) { for (int j = 0; j <= 9; j++) { float f = j / 9f, d = reach * f, g = d * 0.9f - t * 0.45f + s * TAU / 3, w = (0.1f + 0.5f * f) * Math.min(1, f * 4); to(2.1f + d, -0.25f - 0.5f * f + sin(g) * w, 1.1f * Math.max(0, 1 - d / 4) + cos(g) * w, 0.07f + 0.15f * sin(PI * Math.min(0.95f, f + 0.04f))); }
            rope(m, 0, 0.75f, 0.66f, t * 0.12f + s, alpha(s == 0 ? VIOL : s == 1 ? SICK : DEEP, left)); }
        for (int i = 0, k = m.some(24, 16); i < k; i++) { float f = frac(e * 0.04f + i / (float) k), d = f * reach, g = i * 2.4f; puff(m, 2.3f + d, -0.3f - 0.5f * f + sin(g) * (0.1f + f * 0.7f), 1.1f * Math.max(0, 1 - d / 4) + cos(g) * (0.1f + f * 0.8f), 0.18f + 0.45f * f, i, left * (1.15f - f), i % 3 == 0 ? ACIDC : i % 3 == 1 ? DEEP : VIOL); if (i % 2 == 0) drop(m, 2.3f + d, -0.7f - f - 0.4f * frac(t * 0.09f + i), cos(g) * f, 0.07f, LILAC); }
        for (int i = 0; i < 6; i++) { float x = 3.5f + i * 1.6f; if (x < 2.1f + reach) pool(m, x, (i % 2 == 0 ? 0.5f : -0.5f), 0.5f + 0.06f * i, i * 0.39f, left, i % 2 == 0 ? DEEP : SICK); }
    }
    // Curse-Worker's Neighbor: stitched curse dolls rise in a ring and draw the dark threads through the neighbours
    private static void neighbors(MagicMesh m, float t, float dur, float r) {
        float left = out(t, dur, 7); pool(m, 0, 0, 1.1f * ease(t / 6), 0.1f, left, DEEP);
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + 0.5f, x = cos(a) * r, z = sin(a) * r, up = ease((t - 2 - i * 1.3f) / 7), bob = 0.1f * sin(t * 0.3f + i);
            PaintFigure.bend(2, 0, 0, -0.9f - 0.3f * sin(t * 0.25f + i)); PaintFigure.bend(3, 0, 0, 0.9f + 0.3f * sin(t * 0.25f + i)); PaintFigure.bend(1, 0, 0, 0.25f * sin(t * 0.19f + i * 2));
            rise(m, DOLL, x, z, 0.045f, 1.15f, up + (up >= 1 ? bob * 0.3f : 0), atanYaw(-x, -z), left * clear(m, x, 0.7f, z, 1.0f)); pool(m, x, z, 0.6f * up, i * 0.41f, left, DEEP);
            float run = ease((t - 9 - i) / 9); if (run <= 0) continue; for (int j = 0; j <= 6; j++) { float f = j / 6f * run; to(x * (1 - f) + sin(a) * 0.5f * sin(PI * f), 0.6f + 0.55f * sin(PI * f) + 0.06f * sin(t * 0.5f + j + i), z * (1 - f) - cos(a) * 0.5f * sin(PI * f), 0.05f); } rope(m, 0, 1, 0, -t * 0.1f, alpha(i % 2 == 0 ? VIOL : SICK, left * clear(m, 0, 0.9f, 0, 1.2f)));
            float q = frac(t * 0.04f + i * 0.17f); puff(m, x * (1 - q), 0.6f + 0.55f * sin(PI * q), z * (1 - q), 0.22f, i, left * run, DEEP); }
        fumes(m, 0, G + 0.1f, 0, 0.9f, 2.6f, 0.25f, 7, 5, t, left * ease((t - 14) / 8), DEEP, VIOL); ring(m, 0, 0, r + 1, t - 14, 16, 16, 0.3f, DEEP, VIOL);
    }
    // Poison Cloud's Abode: the witch-roofed house of poison sinks its foundations and its chimney pours a great low cloud
    private static void abode(MagicMesh m, float t, float dur) {
        float left = out(t, dur, 14), up = ease(t / 12);
        rise(m, HOUSE, 0.5f, 0, 0.1f, 3.9f, up, -PI / 2, left); pool(m, 0.5f, 0, 3.6f * ease(t / 14), 0.15f, left, DEEP); bubbles(m, 0.5f, 0, 3.0f, t, left, 16, 5, LILAC); clods(m, 0.5f, 0, t, 30, 14, 1.2f, 1.5f, 1.3f, 0.18f, 3);
        for (int i = 0, k = m.some(36, 26); i < k; i++) { float born = t - 8 - i * 0.5f; if (born < 0) continue; float a = i * 2.39996f + t * 0.01f, d = 1.4f + 3.6f * (float) Math.sqrt((i + 0.5f) / k) * ease(born / 16); puff(m, 0.5f + cos(a) * d, G + 0.45f + 0.35f * rnd(i, 1) + 0.1f * sin(t * 0.08f + i), sin(a) * d, 0.55f + 0.35f * rnd(i, 2), i, left * ease(born / 5), i % 4 == 0 ? ACIDC : i % 2 == 0 ? VIOL : DEEP); }
        for (int i = 0; i < 9; i++) { float q = frac(t * 0.022f + i / 9f); puff(m, -0.3f - 1.2f * q * q, G + 3.6f + 2.6f * q, 0.2f * sin(q * 7 + i), 0.3f + 0.8f * q, i + 40, left * ease((t - 12) / 6) * (1.3f - q), i % 2 == 0 ? DEEP : VIOL); }
    }
    // Miasma Mantle: a haze coils about the caster from the feet, with pale faces in it
    private static void mantle(MagicMesh m, float t, float dur) {
        float left = out(t, dur, 7), in = ease(t / 8), mine = own(m, 0, 0) ? 1 : 0;
        for (int s = 0; s < 3; s++) { for (int j = 0; j <= 9; j++) { float f = j / 9f * in, a = f * 5.5f + t * 0.17f + s * TAU / 3, d = (mine > 0 ? 2.1f : 0.95f) - 0.3f * f; to(cos(a) * d, G + 0.1f + f * (mine > 0 ? 0.9f : 1.9f), sin(a) * d, 0.04f + 0.11f * sin(PI * j / 9f)); } rope(m, 0, 1, 0, t * 0.1f + s, alpha(s == 0 ? SICK : s == 1 ? VIOL : DEEP, left)); }
        for (int i = 0, k = m.some(18, 12); i < k; i++) { float a = i * 2.4f + t * (0.09f + 0.02f * (i % 3)), h = frac(t * 0.012f + i / (float) k), d = (mine > 0 ? 1.9f : 0.8f) + 0.5f * rnd(i, 3); puff(m, cos(a) * d, G + 0.15f + h * (mine > 0 ? 0.8f : 1.9f), sin(a) * d, 0.24f + 0.16f * rnd(i, 4), i, left * in * (1 - h * 0.6f), i % 3 == 0 ? SICK : DEEP); }
        for (int i = 0; i < 3; i++) { float a = i * TAU / 3 + t * 0.07f; fig(m, MASK, cos(a) * (mine > 0 ? 2.3f : 1.35f), G + (mine > 0 ? 0.7f : 1.05f) + 0.2f * sin(t * 0.14f + i * 2), sin(a) * (mine > 0 ? 2.3f : 1.35f), 0.02f * ease((t - 4 - i * 2) / 6), atanYaw(cos(a), sin(a)), 0.1f, left * 0.9f); }
        pool(m, 0, 0, 1.5f * in, t * 0.004f, left, DEEP); bubbles(m, 0, 0, 1.4f, t, left, 8, 9, LILAC);
    }
    // Antidote Draught: a flask of mint light tips over the place and rains clear drops; rings spread where they land
    private static void draught(MagicMesh m, float t, float dur) {
        float left = out(t, dur, 8), in = ease(t / 7), y = G + (own(m, 0, 0) ? 3.3f : 2.9f) + 0.08f * sin(t * 0.2f), tip = 1.9f * ease((t - 8) / 8);
        float bx = own(m, 0, 0) ? 2.3f : 0; fig(m, BOTTLE, bx, y - (own(m, 0, 0) ? 0.9f : 0), 0, 0.045f * in, t * 0.03f, tip, left);
        float pour = ease((t - 13) / 5) * out(t, dur, 14); if (pour > 0.02f) for (int s = 0; s < 2; s++) { for (int j = 0; j <= 7; j++) { float f = j / 7f; to(bx * (1 - f * f) + 0.12f * sin(t * 0.4f + f * 5 + s * 3) + 0.5f * f * s, y - f * (y - G), 0.55f + 0.1f * sin(j + t * 0.3f) - 0.9f * s * f, (0.17f - 0.05f * f) * pour); } rope(m, 1, 0, 0, t * 0.2f + s, alpha(MINT, left)); }
        for (int i = 0, k = m.some(26, 18); i < k; i++) { float q = frac(t * 0.07f + rnd(i, 1)), a = i * 2.4f, d = 0.3f + 2.0f * (float) Math.sqrt(rnd(i, 2)); drop(m, cos(a) * d, y - q * (y - G), sin(a) * d, 0.075f * left * ease((t - 14) / 6), MINT); }
        pool(m, 0, 0.3f, 1.6f * ease((t - 16) / 14), 0.05f, left * 0.9f, MINT); splash(m, 0, 0.5f, 0.8f, t - 17, left, MINT, PALE, 3);
        for (int k = 0; k < 3; k++) { float q = frac((t - 18) * 0.045f + k / 3f); if (t < 18) break; for (int j = 0; j <= 14; j++) { float a = j * TAU / 14; to(cos(a) * (0.4f + 2.4f * q), G + 0.07f, sin(a) * (0.4f + 2.4f * q), 0.06f * (1 - q)); } rope(m, 0, 1, 0, q, alpha(MINT, left * (1 - q))); }
        for (int i = 0; i < 8; i++) { float q = frac(t * 0.03f + i / 8f), a = i * 2.4f; drop(m, cos(a) * 0.9f, G + 2.0f * q, sin(a) * 0.9f, 0.06f * sin(PI * q) * left * ease((t - 20) / 8), PALE); }
    }
    // Paralytic Sting: a scorpion tail of venom rises behind the foe and stabs; yellow jolts run over the ground
    private static void sting(MagicMesh m, float t, float dur) {
        float left = out(t, dur, 6), up = ease(t / 7), wind = ease((t - 6) / 4), stab = ease((t - 10) / 2.5f);
        float bend = 0.18f - 0.28f * wind + 0.55f * stab; for (int k = 0; k < 6; k++) PaintFigure.bend(k, bend * (k == 0 ? 0.3f : 1), 0, 0);
        rise(m, STINGT, 2.0f, 0, 0.075f, 3.4f, up, -PI / 2, left); pool(m, 2.0f, 0, 1.3f * up, 0.4f, left, DEEP); clods(m, 2.0f, 0, t, 24, 10, 0.5f, 1.0f, 1.2f, 0.15f, 7);
        for (int s = -1; s <= 1; s += 2) { PaintFigure.bend(2, 0, 0, -s * 0.5f * stab); PaintFigure.bend(3, 0, 0, s * 0.5f * stab); rise(m, CLAW, 0.6f, s * (1.9f - 0.6f * stab), 0.045f, 1.6f, ease((t - 3) / 7), -PI / 2 + s * 0.5f, left); pool(m, 0.6f, s * 1.8f, 0.6f * up, s * 0.3f, left, DEEP); }
        float e = t - 12; if (e < 0) return; splash(m, 0, 0, 1.2f, e, left, SICK, ACIDC, 12);
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + 0.3f, run = ease(e / 5); for (int j = 0; j <= 6; j++) { float d = j / 6f * 2.8f * run, w = (j % 2 == 0 ? 1 : -1) * 0.22f * (j == 0 || j == 6 ? 0 : 1); to(cos(a) * d - sin(a) * w, G + 0.08f, sin(a) * d + cos(a) * w, 0.055f * (1 - j / 7f)); } rope(m, -sin(a), 0, cos(a), 0, alpha(MUSTARD, left * out(e, 26, 10))); }
        for (int i = 0, k = m.some(8, 6); i < k; i++) { float q = frac(e * 0.06f + i / 8f), a = i * 2.4f + e * 0.2f; for (int j = 0; j <= 3; j++) to(cos(a + j * 0.35f) * 0.65f, G + q * 1.7f + (j % 2) * 0.16f, sin(a + j * 0.35f) * 0.65f, 0.035f); rope(m, 0, 1, 0, 0, alpha(MUSTARD, left * (1 - q))); }
    }
    // Poison Fog Bomb: an iron bomb drops, ticks on the ground and bursts into a thick rolling fog
    private static void bomb(MagicMesh m, float t, float dur) {
        float left = out(t, dur, 12), fall = clamp(t / 9), e = t - 16;
        if (e < 0) { float sq = fall >= 1 ? 0.12f * Math.abs(sin((t - 9) * 1.3f)) : 0; fig(m, BOMBF, 0.6f * (1 - fall), G + 0.4f + 3.2f * (1 - fall * fall) + sq, 0, 0.055f * (1 + sq), t * 0.3f * (1 - fall) - PI / 2, (1 - fall) * 2.5f, left); drop(m, 0.6f * (1 - fall), G + 1.2f + 3.2f * (1 - fall * fall), 0, 0.14f * (0.5f + 0.5f * sin(t * 2)), ACIDC);
            for (int i = 0; i < 6; i++) { float q = frac(t * 0.12f + i / 6f); puff(m, cos(i * 2.4f) * q * 0.8f, G + 0.3f + q * 0.6f, sin(i * 2.4f) * q * 0.8f, 0.18f, i, fall * (1 - q), SICK); } return; }
        splash(m, 0, 0, 1.6f, e, left, VIOL, ACIDC, 4); ring(m, 0, 0, 4.2f, e, 18, 20, 0.6f, VIOL, SICK); clods(m, 0, 0, e, 26, 12, 0.4f, 2.2f, 1.5f, 0.15f, 13);
        for (int i = 0, k = m.some(38, 28); i < k; i++) { float a = i * 2.39996f + e * 0.015f, h = rnd(i, 3), d = (0.4f + 2.6f * (float) Math.sqrt((i + 0.5f) / k)) * ease(e / 9) * (1 - 0.3f * h); puff(m, cos(a) * d, G + 0.4f + 2.2f * h * ease(e / 12) + 0.1f * sin(e * 0.1f + i), sin(a) * d, 0.5f + 0.45f * rnd(i, 4), i, left * (1.2f - e / 70), i % 4 == 0 ? ACIDC : i % 4 == 1 ? DEEP : i % 4 == 2 ? SICK : VIOL); }
        for (int i = 0; i < 10; i++) { float a = i * 2.4f, q = e / 12; if (q < 1) cube(m, cos(a) * 3 * q, G + 0.4f + 3 * q * (1 - q) + rnd(i, 1) * q, sin(a) * 3 * q, 0.13f, i + e, e * 0.6f, 0xFF3A3446, 0xFF70667E); }
    }
    // Venom Rain: a swollen violet cloud gathers overhead and sheds venom that pools and eats
    private static void rain(MagicMesh m, float t, float dur, float r) {
        float left = out(t, dur, 12), in = ease(t / 14), top = G + 5.2f;
        for (int i = 0, k = m.some(30, 22); i < k; i++) { float a = i * 2.39996f + t * 0.008f, d = r * (float) Math.sqrt((i + 0.5f) / k) * (1.4f - 0.4f * in); puff(m, cos(a) * d, top + 0.4f * rnd(i, 1) + 0.6f * (1 - d / r / 1.4f), sin(a) * d, 0.7f + 0.5f * rnd(i, 2), i, left * in, i % 3 == 0 ? VIOL : DEEP); }
        float on = ease((t - 10) / 8) * out(t, dur, 16); if (on > 0.02f) for (int i = 0, k = m.some(54, 36); i < k; i++) { float q = frac(t * 0.085f * (0.8f + 0.4f * rnd(i, 3)) + rnd(i, 4)), a = i * 2.4f, d = r * (float) Math.sqrt((i + 0.5f) / k), x = cos(a) * d, z = sin(a) * d, y = top - q * (top - G);
            to(x, y, z, 0.015f); to(x, y + 0.5f, z, 0.045f * on); rope(m, 0.7f, 0, 0.7f, 0, alpha(i % 5 == 0 ? ACIDC : LILAC, clear(m, x, y, z, 1.2f))); drop(m, x, y, z, 0.085f * on, i % 5 == 0 ? ACIDC : VIOL); }
        for (int i = 0; i < 9; i++) { float a = i * 2.4f + 1, d = r * (float) Math.sqrt((i + 0.5f) / 9f); pool(m, cos(a) * d, sin(a) * d, 0.95f * ease((t - 14 - i) / 18), i * 0.23f, left, i % 3 == 0 ? SICK : DEEP); splash(m, cos(a) * d, sin(a) * d, 0.55f, (t - 12 - i * 2) % 17, left * on, VIOL, LILAC, i); }
        bubbles(m, 0, 0, r * 0.85f, t, on, 16, 3, LILAC); fumes(m, 0, G + 0.1f, 0, r * 0.8f, 1.2f, 0.4f, 9, 7, t, on, VIOL, SICK);
    }
    // Deluge of Venom: the witch's cauldron tips and a broad wave of venom pours from it over everything ahead
    private static void deluge(MagicMesh m, float t, float dur) {
        float left = out(t, dur, 10), up = ease(t / 7), tip = 1.25f * ease((t - 8) / 6), cx = -3.2f;
        float tall = G + 1.8f * up, side = 2.6f; if (up > 0.02f) fig(m, CAULDRON, cx, tall, side, 0.065f * up, PI / 2, tip, left * clear(m, cx, tall + 0.8f, side, 2.0f));
        float e = t - 11; if (e < 0) { fumes(m, cx, tall + 1.4f, side, 0.8f, 1.2f, 0.3f, 7, 3, t, left * up, VIOL, ACIDC); return; }
        float reach = Math.min(8, e * 0.75f);
        for (int s = -3; s <= 3; s++) { for (int j = 0; j <= 8; j++) { float f = j / 8f, x = cx + 1.2f + f * (reach + 1.8f), y = j < 3 ? tall + 0.7f - (tall + 0.7f - G - 0.25f) * (j / 3f) * (j / 3f) : G + 0.14f + 0.34f * Math.max(0, sin(f * 11 - t * 0.55f + s)) * (1 - f * 0.4f); to(x, y, side * (1 - ease(f * 1.3f)) + s * (0.16f + 0.56f * ease(f * 1.6f)), 0.14f + 0.28f * ease(f * 2)); } rope(m, 0, 0, 1, t * 0.14f + s * 0.3f, alpha((s & 1) == 0 ? VIOL : DEEP, left * out(t, dur, 12))); }
        float front = cx + 3 + reach;
        for (int s = -3; s <= 3; s++) { float h = (1.5f - 0.1f * s * s) * ease(e / 6) * out(e, 40, 14); for (int j = 0; j <= 5; j++) { float f = j / 5f; to(front - 0.6f + sin(PI * 0.8f * f) * 0.9f, G + h * sin(PI * 0.72f * f), s * 0.68f, 0.38f * (1 - 0.55f * f)); } rope(m, 0, 0, 1, t * 0.2f + s, alpha(s % 2 == 0 ? LILAC : VIOL, left)); drop(m, front + 0.6f + 0.3f * sin(t + s), G + h * 0.9f + 0.3f * frac(t * 0.1f + s * 0.3f), s * 0.7f, 0.14f, LILAC); }
        for (int i = 0; i < 10; i++) { float x = cx + 1.8f + i * 0.85f; if (x > front) break; pool(m, x, sin(i * 2.4f) * 1.1f, 1.2f, i * 0.29f, left, i % 3 == 0 ? SICK : DEEP); }
        bubbles(m, cx + 4, 0, 3, t, left * ease(e / 8), 16, 5, LILAC); for (int i = 0, k = m.some(14, 10); i < k; i++) { float a = i * 2.4f; puff(m, front + 0.3f * sin(a), G + 0.3f + 0.4f * rnd(i, 1), cos(a) * 2.4f * rnd(i, 2), 0.4f, i, left * out(e, 34, 12), i % 2 == 0 ? VIOL : SICK); }
    }
    // Ten Thousand Venoms: the whole ground turns to poison, basilisks and badgers rise from it, and every venom boils up at once
    private static void venoms(MagicMesh m, float t, float dur) {
        float left = out(t, dur, 22), e = t - 160, spread = ease(t / 110);
        for (int i = 0, k = m.some(19, 13); i < k; i++) { float a = i * 2.39996f, d = 16 * (float) Math.sqrt((i + 0.3f) / k); pool(m, cos(a) * d, sin(a) * d, 3.4f * ease((t - d * 4.5f) / 26), i * 0.19f, left, i % 4 == 0 ? SICK : i % 4 == 2 ? VIOL : DEEP); }
        bubbles(m, 0, 0, 15 * spread, t, left, 12, 11, LILAC);
        for (int i = 0, k = m.some(4, 3); i < k; i++) { float a = i * TAU / k + 0.75f, x = cos(a) * 11, z = sin(a) * 11, up = ease((t - 40 - i * 14) / 24) * (1 - ease((e - 30) / 30)); PaintFigure.bend(3, -0.2f, 0.3f * sin(t * 0.08f + i), 0); PaintFigure.bend(4, 0.75f * ease((t - 120) / 20), 0, 0);
            rise(m, BASILISK, x, z, 0.2f, 7.4f, up, atanYaw(-x, -z), left); splash(m, x, z, 2.6f, t - 40 - i * 14, left, VIOL, LILAC, i);
            float breath = t - 126 - i * 5; if (breath > 0 && e < 6) for (int j = 0; j < 5; j++) { float f = frac(breath * 0.05f + j / 7f); puff(m, x * (1 - 0.25f - 0.6f * f), G + 5.2f - 3.6f * f, z * (1 - 0.25f - 0.6f * f), 0.5f + 1.1f * f, j + i * 7, left * (1.2f - f) * ease(breath / 6), j % 2 == 0 ? ACIDC : VIOL); } }
        for (int i = 0; i < 3; i++) { float a = i * TAU / 3 + 0.2f + t * 0.012f, x = cos(a) * 5.5f, z = sin(a) * 5.5f, k = t - 70 - i * 6, hop = Math.abs(sin(t * 0.3f + i)), sw = sin(t * 0.6f + i) * 0.7f; if (k < 0 || e > 0) continue;
            PaintFigure.bend(3, sw, 0, 0); PaintFigure.bend(4, sw * 0.7f, 0, 0); PaintFigure.bend(5, -sw, 0, 0); PaintFigure.bend(6, -sw * 0.7f, 0, 0); fig(m, BADGER, x, G + hop * 0.7f, z, 0.055f * ease(k / 6), atanYaw(-sin(a), cos(a)), (0.5f - hop) * 0.3f, left); }
        for (int i = 0, k = m.some(16, 9); i < k; i++) { float a = i * 2.39996f + t * 0.014f, d = 7 + 11 * (float) Math.sqrt((i + 0.5f) / k) * (1 - 0.35f * ease((t - 120) / 38) * (e < 0 ? 1 : 0)); puff(m, cos(a) * d, G + 0.7f + 0.5f * sin(t * 0.05f + i), sin(a) * d, 1.3f + 0.7f * rnd(i, 3), i, left * ease((t - 20 - i) / 14), i % 4 == 0 ? ACIDC : i % 4 == 1 ? SICK : i % 4 == 2 ? DEEP : VIOL); }
        if (e < 0) { float g = ease((t - 100) / 56); lump(m, 0, G + 3.5f + 3.5f * g, 0, 2.2f * g, t * 0.3f, 5, DEEP, VIOL);
            for (int i = 0; i < 8; i++) { float a = i * TAU / 8 + t * 0.03f; for (int j = 0; j <= 7; j++) { float f = j / 7f; to(cos(a + f) * 8 * (1 - f), G + (3.5f + 3.5f * g) * f * f, sin(a + f) * 8 * (1 - f), 0.12f + 0.2f * f); } if (g > 0.05f) rope(m, -sin(a), 0, cos(a), t * 0.1f, alpha(i % 3 == 0 ? ACIDC : VIOL, g * left)); else n = 0; } return; }
        float rise = ease(e / 30);
        for (int i = 0, c = m.some(12, 8); i < c; i++) { float a = i * TAU / c, q = clamp(e / 24); if (q >= 1) break; for (int j = 0; j <= 6; j++) { float f = j / 6f * ease(q * 2), d = 7 + 9 * ease(q) * (0.3f + f); to(cos(a) * d, G + 0.5f + 8 * sin(PI * Math.min(1, f * 0.8f)) * (1 - q), sin(a) * d, 0.9f * (1 - 0.7f * j / 6f) * (1 - q * 0.6f)); } rope(m, -sin(a), 0, cos(a), e * 0.1f, alpha(i % 3 == 0 ? ACIDC : i % 3 == 1 ? VIOL : DEEP, left)); }
        for (int i = 0, k = m.some(26, 14); i < k; i++) { float a = i * 2.4f, f = i / (float) k, d = (0.6f + 6.5f * smooth((f - 0.45f) * 2.5f)) * rise; puff(m, cos(a) * d, G + 1 + 12 * rise * Math.min(1, f * 1.7f) + rnd(i, 6) * 2 - d * 0.15f, sin(a) * d, 1.6f + f, i, left, i % 4 == 0 ? ACIDC : i % 4 == 1 ? DEEP : VIOL); }
        for (int i = 0, k = m.some(22, 11); i < k; i++) { float q = frac(e * 0.03f + rnd(i, 4)), a = i * 2.4f, d = 3 + 12 * rnd(i, 5); drop(m, cos(a) * d, G + 10 * (1 - q), sin(a) * d, 0.22f * left * ease((e - 8) / 6), i % 3 == 0 ? ACIDC : LILAC); }
        ring(m, 0, 0, 17, e, 30, 18, 1.3f, VIOL, SICK); clods(m, 0, 0, e, 28, 14, 3, 9, 3, 0.4f, 9);
    }
}
