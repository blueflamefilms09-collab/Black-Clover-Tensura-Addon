package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Demon Ice Magic: the devil's ice that freezes everything, light and shadow too. Black and deep inside, white along every edge and crack. It does not flow and does not fade: it shoots up in one breath, stands dead still, and breaks. */
final class DemonIceSpells extends MagicArt {
    private static final String[] PAGES = {"demon_ice_strike", "demon_ice_shards", "demon_ice_lance", "demon_ice_wave", "demon_ice_soul", "demon_ice_shatter", "demon_ice_wall", "demon_ice_slide", "demon_ice_body",
        "demon_ice_blizzard", "demon_ice_zero", "demon_ice_winter", "demon_ice_fangs", "demon_ice_chains", "demon_ice_comet", "ultimate_demonice"};
    private static final int STRIKE = 0, SHARDS = 1, LANCE = 2, WAVE = 3, SOUL = 4, SHATTER = 5, WALL = 6, SLIDE = 7, BODY = 8, BLIZZARD = 9, ZERO = 10, WINTER = 11, FANGS = 12, CHAINS = 13, COMET = 14, ULTIMATE = 15;
    private static final int COLD = 0xFF2A78D8, FROST = 0xFF8CD8FF, PALE = 0xFFDCF6FF;
    private static final float W0 = 384, W1 = 336;
    @Override String[] pages() { return PAGES; }
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) { G = spell == SLIDE ? -1 : -1.5f; switch (spell) { case STRIKE -> bolt(m, t, dur, len); case SHARDS -> fan(m, t, dur, len); case LANCE -> needle(m, t, dur, len); case WAVE -> wave(m, t, dur, len); case SOUL -> reach(m, t, dur, len); case SLIDE -> skate(m, t, dur, len); case FANGS -> fangs(m, t, dur, len); case CHAINS -> chains(m, t, dur, len); default -> { return false; } } return true; }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) { G = 0.02f; switch (spell) { case SOUL -> block(m, t, dur, r); case WALL -> glacier(m, t, dur, r); case SLIDE -> start(m, t, dur, r); case BLIZZARD -> blizzard(m, t, dur, r); case ZERO -> zero(m, t, dur, r); case WINTER -> winter(m, t, dur, r); case COMET -> comet(m, t, dur, r); case ULTIMATE -> pit(m, t, dur, r); default -> { return false; } } return true; }
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) { G = -0.97f; switch (spell) { case STRIKE -> struck(m, t, dur, p); case SHARDS -> stuck(m, t, dur, p); case LANCE -> pierced(m, t, dur, p); case SOUL -> freed(m, t, dur, p); case SHATTER -> shatter(m, t, dur, p); case SLIDE -> brake(m, t, dur, p); case BODY -> body(m, t, dur, p); case ZERO -> { if (p > 1.3f) hush(m, t, dur, p); else shatter(m, t, dur, p); } case FANGS -> bite(m, t, dur, p); case COMET -> crash(m, t, dur, p); default -> { return false; } } return true; }
    @Override float blow(int spell, float dur) { return switch (spell) { case SHATTER -> 5; case COMET -> dur < 27 ? 0 : -1; case ZERO -> 58; case ULTIMATE -> dur > 185 ? 181 : -1; default -> -1; }; }
    static final int WHITE = 0xFFFFFFFF, DUST = 0xFF8E7F70, MUD = 0xFF5A4238, SOIL = 0xFF6B4A32, TURF = 0xFF5C8A3A;
    static final float TAU = 6.2832f, PI = 3.1416f;
    static final int KIT = picture("magic_kit_demon_ice");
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
    // ------------------------------------------------------------------ the ice: hard, with flat sides, black inside and white along every edge. It never fades: it grows in one breath, stands, and breaks
    private static final float[][] RX = new float[2][36];
    private static void to(float x, float y, float z, float w) { if (n < MOST) { PX[n] = x; PY[n] = y; PZ[n] = z; PW[n++] = w; } }
    /** A crystal along the points given, {@code seg} flat sides, no two alike; {@code tone} colours it. */
    private static void glass(MagicMesh m, int seg, int salt, int tone) {
        int c = n; n = 0; if (c < 2) return; float ax = PX[c - 1] - PX[0], ay = PY[c - 1] - PY[0], az = PZ[c - 1] - PZ[0]; boolean up = Math.abs(ay) > 0.7f * (float) Math.sqrt(ax * ax + ay * ay + az * az);
        for (int i = 0; i < c; i++) {
            int a = Math.max(0, i - 1), b = Math.min(c - 1, i + 1); float dx = PX[b] - PX[a], dy = PY[b] - PY[a], dz = PZ[b] - PZ[a], l = 1 / Math.max(1e-4f, (float) Math.sqrt(dx * dx + dy * dy + dz * dz)); dx *= l; dy *= l; dz *= l;
            float sx = up ? 0 : -dz, sy = up ? dz : 0, sz = up ? -dy : dx; l = 1 / Math.max(1e-4f, (float) Math.sqrt(sx * sx + sy * sy + sz * sz)); sx *= l; sy *= l; sz *= l; float ox = sy * dz - sz * dy, oy = sz * dx - sx * dz, oz = sx * dy - sy * dx; float[] R = RX[i % 2], P = RX[1 - i % 2];
            for (int k = 0; k < seg; k++) { float g = TAU * (k + 0.55f * rnd(k, salt)) / seg + salt * 1.7f, r = PW[i] * (0.82f + 0.36f * rnd(k + i * 7, salt + 3)); R[k * 3] = PX[i] + (sx * cos(g) + ox * sin(g)) * r; R[k * 3 + 1] = PY[i] + (sy * cos(g) + oy * sin(g)) * r; R[k * 3 + 2] = PZ[i] + (sz * cos(g) + oz * sin(g)) * r; }
            if (i > 0) for (int k = 0; k < seg; k++) {
                int j = (k + 1) % seg; for (int e = 0; e < 3; e++) { Q[e] = P[k * 3 + e]; Q[5 + e] = P[j * 3 + e]; Q[10 + e] = R[j * 3 + e]; Q[15 + e] = R[k * 3 + e]; }
                float ex = Q[10] - Q[0], ey = Q[11] - Q[1], ez = Q[12] - Q[2], fx = Q[15] - Q[5], fy = Q[16] - Q[6], fz = Q[17] - Q[7], nx = ey * fz - ez * fy, ny = ez * fx - ex * fz, nz = ex * fy - ey * fx; l = 1 / Math.max(1e-6f, (float) Math.sqrt(nx * nx + ny * ny + nz * nz)); nx *= l; ny *= l; nz *= l; if (nx * (Q[0] - PX[i - 1]) + ny * (Q[1] - PY[i - 1]) + nz * (Q[2] - PZ[i - 1]) < 0) { nx = -nx; ny = -ny; nz = -nz; }
                int u = 16 * ((k * 3 + salt * 5 & 0x7fffffff) % 8), t = shade(tone, 0.62f + 0.52f * clamp(0.42f - 0.34f * nx + 0.62f * ny + 0.24f * nz)); float v0 = 447.6f - 63.2f * (i - 1) / (c - 1), v1 = 447.6f - 63.2f * i / (c - 1);
                Q[3] = Q[18] = (u + 0.2f) / 512; Q[8] = Q[13] = (u + 15.8f) / 512; Q[4] = Q[9] = v0 / 512; Q[14] = Q[19] = v1 / 512; for (int e = 0; e < 4; e++) C[e] = t; m.face(KIT, false, Q, C);
            }
        }
    }
    /** One crystal: foot at x y z, along d (any length), broken once on its way to the point. */
    private static void spike(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float len, float w, int salt) {
        if (len < 0.04f) return; float l = len / Math.max(1e-4f, (float) Math.sqrt(dx * dx + dy * dy + dz * dz)), k = 0.09f * len * (rnd(salt, 7) - 0.5f), h = 0.52f + 0.2f * rnd(salt, 8); dx *= l; dy *= l; dz *= l; to(x, y, z, w); to(x + dx * h + k, y + dy * h, z + dz * h - k, w * 0.80f); to(x + dx, y + dy, z + dz, w * 0.05f); glass(m, w > 0.16f ? 5 : 4, salt, WHITE);
    }
    /** Out in one breath, a little too far, and back. */
    private static float pop(float e) { return e <= 0 ? 0 : e < 1.6f ? 1.12f * ease(e / 1.6f) : 1 + 0.12f * (1 - smooth((e - 1.6f) / 2)); }
    /** A group of crystals out of the ground that lean away from its middle; {@code e} ticks since, {@code gone} 0..1 sinks them. */
    private static void group(MagicMesh m, float x, float z, float r, float high, float e, float gone, int many, int salt) {
        if (e <= 0 || gone >= 1) return; for (int i = 0, k = m.some(many, many / 2 + 1); i < k; i++) { float d = i == 0 ? 0 : r * (float) Math.sqrt((i + 0.3f) / many), a = i * 2.4f + salt, q = pop(e - 0.5f * d / Math.max(0.3f, r) * 2 - 0.4f * rnd(i, salt)) * (1 - smooth(gone * 1.4f - 0.4f * rnd(i, salt + 5))), l = high * (1 - 0.50f * d / Math.max(0.1f, r)) * (0.65f + 0.55f * rnd(i, salt + 1)) * q, tilt = i == 0 ? 0.10f : 0.25f + 0.55f * d / r; if (l < 0.05f) continue; spike(m, x + cos(a) * d, G - 0.06f, z + sin(a) * d, cos(a) * tilt, 1, sin(a) * tilt, l, (0.06f + 0.115f * high * (0.5f + 0.5f * rnd(i, salt + 2))) * Math.min(1, q * 1.4f), salt * 7 + i); }
    }
    /** Pieces that fly, turn, fall and lie there until they are gone. */
    private static void splinters(MagicMesh m, float x, float y, float z, float e, float stay, int many, float far, float up, float size, int salt) {
        if (e < 0 || e >= stay) return; for (int i = 0, k = m.some(many, many / 2); i < k; i++) { float a = TAU * (i + rnd(i, salt)) / k, T = 6 + 5 * rnd(i, salt + 1), q = Math.min(1, e / T), d = far * (0.35f + 0.65f * rnd(i, salt + 2)) * (1 - (1 - q) * (1 - q) * 0.6f - 0.4f * (1 - q)), Y = y + up * (0.5f + rnd(i, salt + 3)) * 2 * q * (1 - q) + (G + 0.04f - y) * q * q, end = 1 - smooth((e - stay * (0.7f + 0.3f * rnd(i, salt + 4)) + 4) / 4), g = q < 1 ? e * 0.8f + i : i * 2, X = x + cos(a) * d, Z = z + sin(a) * d, l = size * (0.5f + rnd(i, salt + 5)) * end * debris(m, X, Y, Z); spike(m, X, Y, Z, cos(a) * cos(g), q < 1 ? sin(g) : 0.12f, sin(a) * cos(g), l, l * 0.26f, salt * 5 + i); }
    }
    /** Crystals out of one point in all directions, thrown up in one moment. */
    private static void star(MagicMesh m, float x, float y, float z, float len, float e, float gone, int many, int salt) { float q = pop(e) * (1 - gone); if (q <= 0.02f) return; for (int i = 0, k = m.some(many, many / 2 + 2); i < k; i++) { float v = 1 - 2 * (i + 0.5f) / k, h = (float) Math.sqrt(1 - v * v), a = i * 2.4f + salt, l = len * (0.55f + 0.65f * rnd(i, salt + 1)) * q; spike(m, x, y, z, cos(a) * h, v + 0.15f, sin(a) * h, l, 0.05f + len * 0.10f * q, salt * 9 + i); } }
    /** The frost that runs over the ground in ferns; it grows from the middle and goes from the rim. */
    private static void rime(MagicMesh m, float x, float z, float r, float left, int salt) { lay(m, x, G + 0.012f + 0.002f * (salt % 5), z, r, salt * 1.3f, 0, 256, 128, WHITE, left); }
    /** A sheet of black ice on the ground. */
    private static void sheet(MagicMesh m, float x, float z, float r, float left, int salt) { lay(m, x, G + 0.010f + 0.002f * (salt % 5), z, r, salt * 1.7f, 128, 256, 128, WHITE, left); }
    /** Cold air that lies on the ground and creeps. */
    private static void fog(MagicMesh m, float x, float z, float r, float t, float left, int many, int salt) { for (int i = 0, k = m.some(many, many / 2); i < k; i++) { float q = frac(t * 0.022f + i / (float) k + 0.1f * rnd(i, salt)), a = i * 2.4f + salt + 0.4f * q, d = r * (0.35f + 0.75f * q); m.sprite(SMOKE, false, x + cos(a) * d, G + 0.16f + 0.16f * q, z + sin(a) * d, (0.30f + 0.35f * q) * Math.min(1.8f, 0.6f + 0.25f * r), i * 1.7f + t * 0.01f, alpha(0xFFC4E4F6, 0.42f * left * (float) Math.sin(PI * q) * debris(m, x + cos(a) * d, G, z + sin(a) * d))); } }
    /** Snowflakes and dust of ice: {@code fall} blocks a tick, {@code wind} round the middle. */
    private static void flakes(MagicMesh m, float x, float y, float z, float r, float high, float t, float fall, float wind, int many, float size, int salt, float live) {
        if (live <= 0.03f) return; for (int i = 0, k = m.some(many, many / 2); i < k; i++) { float q = frac(rnd(i, salt) + t * fall / high * (0.6f + 0.8f * rnd(i, salt + 1))), a = TAU * rnd(i, salt + 2) + t * wind * (0.7f + 0.6f * rnd(i, salt + 3)) + 0.3f * sin(t * 0.07f + i), d = r * (float) Math.sqrt(rnd(i, salt + 4)), X = x + cos(a) * d, Y = y + high * (1 - q), Z = z + sin(a) * d, s = size * live * smooth(q * 6) * smooth((1 - q) * 6) * (0.6f + 0.8f * rnd(i, salt + 5)) * debris(m, X, Y, Z); if (i % 4 == 0) bit(m, X, Y, Z, s * 1.7f, s * 1.7f, t * 0.05f + i, 272 + 24 * (i / 4 % 2), 336, 24, 24, WHITE); else bit(m, X, Y, Z, s * 0.7f, s * 0.7f, i, 320, 336, 6, 6, WHITE); }
    }
    private static void crack(MagicMesh m, float x, float z, float r, float e, float left, int salt) { if (e <= 0 || left <= 0) return; for (int i = 0; i < 7; i++) { float a = TAU * (i + 0.7f * rnd(i, salt)) / 7, l = r * (0.5f + 0.6f * rnd(i, salt + 1)) * ease(e / 2.5f), X = x, Z = z; for (int k = 0; k <= 4; k++) { m.point(X, G + 0.035f, Z, 0.045f * (1.05f - k / 4f) * left, 0xFFE4F6FF); float b = a + (rnd(i * 5 + k, salt + 2) - 0.5f) * 1.5f; X += cos(b) * l / 4; Z += sin(b) * l / 4; } m.ribbon(SOFT, false, 1, 0); } }
    private static final PaintFigure GIANT = new PaintFigure("demon_ice_giant", KIT), STONE = new PaintFigure("demon_ice_comet", KIT), LINK = new PaintFigure("demon_ice_link", KIT);
    /** The hand that throws it: crystals burst out of the skin, low at the right, and the air smokes. */
    private static void grip(MagicMesh m, float t, float hold, float size) {
        float q = pop(t + 0.6f) * (1 - smooth((t - hold) / 4)); if (q <= 0.03f) return; for (int i = 0; i < 6; i++) { float a = i * 1.05f + 0.3f; spike(m, HX - 0.34f + 0.07f * i, HY - 0.10f, HZ + 0.06f, -0.55f, cos(a), sin(a), size * (0.20f + 0.16f * rnd(i, 3)) * q, 0.045f * size, 40 + i); }
        for (int i = 0; i < 4; i++) { float u = frac(t * 0.10f + i * 0.25f); m.sprite(SMOKE, false, HX - 0.2f - 0.3f * u, HY - 0.15f - 0.45f * u, HZ + 0.1f * sin(i * 2.4f), 0.10f + 0.16f * u, i, alpha(0xFFC8E8FA, 0.4f * q * sin(PI * u))); }
    }
    /** The cold air a thing drags behind it. */
    private static void wake(MagicMesh m, float x, float y, float z, float back, float half, float left, int salt) { for (int k = 0; k <= 6; k++) { float f = k / 6f; m.point(x - back * f, y + 0.05f * sin(k * 1.9f + x), z + 0.05f * cos(k * 1.7f + x), half * (1 - 0.7f * f), alpha(k < 2 ? PALE : FROST, left * (1 - f) * 0.7f)); } m.ribbon(SOFT, true, 1, 0); for (int i = 0; i < 7; i++) { float q = frac(x * 0.21f + i / 7f); bit(m, x - back * q, y + 0.35f * half * 3 * sin(i * 2.1f) * q - 0.3f * q * q, z + 0.35f * half * 3 * cos(i * 2.1f) * q, 0.05f * (1 - q) * left, 0.05f * (1 - q) * left, i + x, i % 3 == 0 ? 272 : 320, 336, i % 3 == 0 ? 24 : 6, i % 3 == 0 ? 24 : 6, WHITE); } }

    // ------------------------------------------------------------------ Demon Frost Strike: a thick bolt of black ice that grows while it flies
    private static void bolt(MagicMesh m, float t, float dur, float len) {
        grip(m, t, 3, 1.2f); float x = 0.9f + 1.6f * t, k0 = 1 - smooth(t / 3), y = HY * k0, z = HZ * k0, end = 1 - smooth((t - 13.5f) / 2.5f), s = (0.45f + 0.55f * smooth((x - 2) / 6)) * ease(t / 1.6f) * end;
        if (x < len + 5 && s > 0.02f) {
            float roll = t * 0.35f; for (int k = 0; k < 6; k++) { float f = k / 5f, b = 3.0f * s * Math.min(1, 0.35f + t * 0.2f); to(x - b * (1 - f), y + 0.09f * s * sin(k * 2.3f), z + 0.09f * s * cos(k * 1.9f), s * (k == 0 ? 0.03f : k == 5 ? 0.02f : 0.13f + 0.20f * f)); } glass(m, 6, 3, WHITE);
            for (int i = 0; i < 14; i++) { float f = 0.12f + 0.80f * frac(i * 0.37f), a = i * 2.4f + roll, b = 2.7f * s * Math.min(1, 0.35f + t * 0.2f), r = 0.12f * s; spike(m, x - b * (1 - f), y + sin(a) * r, z + cos(a) * r, 0.9f, sin(a), cos(a), s * (0.45f + 0.55f * rnd(i, 4)) * (1.15f - 0.5f * f), 0.085f * s, 60 + i); }
            wake(m, x - 1.4f * s, y, z, 3.2f * s, 0.30f * s, end, 1); m.light(x, y, z, 0.8f * s, FROST, 0.45f * end);
        }
        for (int i = 0; i < 12; i++) { float X = 2.2f + 1.75f * i, e = t - (X - 0.9f) / 1.6f - 0.6f; if (e < 0 || X > len) continue; float side = i % 2 == 0 ? 0.28f : -0.30f; group(m, X, side, 0.35f, 0.55f + 0.35f * rnd(i, 6), e, mid(t, dur - 5, dur), 3, i + 5); if (i % 2 == 0) rime(m, X, side * 0.5f, 0.85f * ease(e / 2), 0.9f * (1 - smooth((t - dur + 5) / 5)), i); }
    }
    private static void struck(MagicMesh m, float t, float dur, float p) {
        float gone = mid(t, dur - 5, dur); rime(m, 0, 0, 1.9f * ease(t / 3), 1 - gone, 1); crack(m, 0, 0, 1.9f, t, 1 - gone, 3); star(m, 0, -0.15f, 0, 1.15f, t + 0.4f, gone, 15, 2); group(m, 0.1f, 0, 1.0f, 1.0f, t - 0.6f, gone, 9, 4);
        splinters(m, 0, 0.1f, 0, t, dur, 14, 2.4f, 1.1f, 0.34f, 5); clods(m, 0, 0, t, dur, 6, 0.3f, 1.7f, 1.0f, 0.12f, 6); ringDust(m, 0, 0, 1.4f, t, 10, 6, 7); flakes(m, 0, G, 0, 1.6f, 2.2f, t, 0.03f, 0.02f, 16, 0.07f, 8, 1 - gone); m.light(0, 0, 0, 1.5f, FROST, 0.9f * (1 - smooth(t / 5)));
    }

    // ------------------------------------------------------------------ Frost Shards: seven splinters, all thrown by one sweep of the hand
    private static void fan(MagicMesh m, float t, float dur, float len) {
        grip(m, t, 2, 0.9f); for (int k = 0; k < 7; k++) { float off = (k - 3) * 0.12f, l = 1 / (float) Math.sqrt(1 + off * off * 1.25f), dx = l, dy = Math.abs(off) * 0.5f * l, dz = off * l, x = 1.0f + 1.5f * t, h = 1 - smooth(t / 3), left = 1 - smooth((t - dur + 2.5f) / 2.5f), s = ease((t + 0.6f - Math.abs(k - 3) * 0.12f) / 1.5f) * left; if (x > len + 2 || s < 0.03f) continue;
            float X = dx * x, Y = dy * x + HY * h, Z = dz * x + HZ * h, L = 1.05f + 0.35f * rnd(k, 2), a = k * 1.9f + t * 0.5f; to(X - dx * L * 0.55f * s, Y - dy * L * 0.55f * s, Z - dz * L * 0.55f * s, 0.015f); to(X - dx * 0.15f * s, Y - dy * 0.15f * s, Z - dz * 0.15f * s, 0.105f * s); to(X + dx * L * 0.55f * s, Y + dy * L * 0.55f * s, Z + dz * L * 0.55f * s, 0.008f); glass(m, 4, k + (int) (t * 0.0f), WHITE);
            spike(m, X - dx * 0.2f, Y - dy * 0.2f, Z - dz * 0.2f, dx * 0.8f + 0, dy + 0.5f * sin(a), dz + 0.5f * cos(a), 0.42f * s, 0.05f, 20 + k);
            for (int i = 0; i <= 4; i++) { float f = i / 4f, b = Math.min(2.6f, 0.4f + 1.2f * t) * f + 0.3f; m.point(X - dx * b, Y - dy * b, Z - dz * b, 0.075f * (1 - 0.75f * f), alpha(i < 2 ? PALE : FROST, left * (1 - f) * 0.85f)); } m.ribbon(SOFT, true, 1, 0);
            for (int i = 0; i < 4; i++) { float q = frac(t * 0.19f + i * 0.25f + k * 0.13f), b = 0.4f + 2.6f * q; bit(m, X - dx * b, Y - dy * b - 0.25f * q * q, Z - dz * b + 0.08f * sin(i * 3f), 0.045f * (1 - q) * left, 0.045f * (1 - q) * left, i, 320, 336, 6, 6, WHITE); } }
        if (t < 3) m.light(1.4f, -0.1f, 0.1f, 0.8f, FROST, 0.7f * (1 - t / 3));
    }
    private static void stuck(MagicMesh m, float t, float dur, float p) {
        float gone = mid(t, dur - 5, dur), q = pop(t + 0.7f) * (1 - gone); for (int i = 0; i < 3; i++) { float a = 0.5f * (i - 1); spike(m, -0.75f - 0.1f * i, 0.18f * (i - 1), 0.22f * (1 - i), 1, -0.25f * a, a * 0.4f, 1.1f * Math.min(1, q), 0.09f, 30 + i); }
        star(m, 0.05f, 0, 0, 0.62f, t - 0.3f, gone, 9, 12); splinters(m, 0, 0, 0, t, dur, 9, 1.5f, 0.8f, 0.24f, 13); rime(m, 0, 0, 0.9f * ease(t / 3), 0.85f * (1 - gone), 2); flakes(m, 0, G, 0, 0.9f, 1.7f, t, 0.03f, 0.03f, 10, 0.06f, 14, 1 - gone); m.light(0, 0, 0, 0.9f, FROST, 0.8f * (1 - smooth(t / 4)));
    }

    // ------------------------------------------------------------------ Piercing Lance: one very long needle that is simply there; then it falls to pieces
    private static void needle(MagicMesh m, float t, float dur, float len) {
        grip(m, t, 6, 1.3f); float out = len * ease((t + 0.4f) / 1.3f), snap = t - 8; int N = Math.min(13, Math.max(6, (int) (len / 2))); m.light(2, 0, 0.1f, 0.9f, FROST, 0.8f * (1 - smooth(t / 3)));
        for (int k = 0; k < N; k++) {
            float a = (float) k / N, b = (k + 1f) / N, x0 = 0.9f + (len - 0.9f) * a, x1 = Math.min(out, 0.9f + (len - 0.9f) * b); if (x1 <= x0 + 0.05f) continue; float cut = snap - 0.18f * k, f = Math.max(0, cut), drop = 0.045f * f * f, tip = (k % 2 == 0 ? 1 : -1) * 0.05f * f, live = 1 - smooth((t - dur + 4) / 4), w0 = (0.055f + 0.085f * smooth(x0 / 4)) * live * (1 - 0.65f * a), w1 = k == N - 1 ? 0.005f : (0.055f + 0.085f * smooth(x1 / 4)) * live * (1 - 0.65f * b);
            float h0 = 1 - smooth(x0 / 6), h1 = 1 - smooth(x1 / 6), y0 = Math.max(G + 0.06f, HY * h0 - drop - tip), y1 = Math.max(G + 0.06f, HY * h1 - drop + tip); to(x0, y0, HZ * h0, w0); to(mix(x0, x1, 0.12f), mix(y0, y1, 0.12f), HZ * mix(h0, h1, 0.12f), w0 * (cut > 0 ? 0.8f : 1.25f)); to(x1, y1, HZ * h1, cut > 0 ? w1 * 0.4f : w1); glass(m, 6, 5 + k, WHITE);
            if (k > 0 && cut < 9) for (int i = 0; i < 4; i++) { float g = i * 1.57f + k * 0.8f; spike(m, x0 + 0.1f, y0, HZ * h0, 1.3f, sin(g), cos(g), (0.50f + 0.25f * rnd(i, k)) * live * pop(t - 0.4f - 0.05f * k), 0.055f, k * 9 + i); }
            if (cut > 0 && cut < 9) for (int i = 0; i < 2; i++) { float q = cut / 9, g = i * 3 + k * 1.3f; spike(m, x1 + sin(g) * 0.5f * q, Math.max(G + 0.05f, HY * h1 + (0.5f * q - 1.9f * q * q)), cos(g) * 0.7f * q, sin(g + cut), cos(g + cut), sin(g), 0.24f * (1 - q * q), 0.05f, k * 5 + i); }
        }
        for (int s = 0; s < 2; s++) { for (int k = 0; k <= 10; k++) { float f = k / 10f, x = 1.4f + (out - 1.4f) * f; m.point(x, HY * (1 - smooth(x / 6)) + 0.18f * sin(f * 15 + s * PI - t), HZ * (1 - smooth(x / 6)) + 0.18f * cos(f * 15 + s * PI - t), 0.05f + 0.10f * smooth(t / 5), alpha(FROST, 0.75f * (1 - smooth(t / 6)))); } m.ribbon(SOFT, true, 1, 0); }
        flakes(m, len * 0.5f, G, 0, len * 0.42f, 1.7f, t, 0.03f, 0, 22, 0.06f, 9, smooth(t / 3) * (1 - smooth((t - dur + 5) / 5)));
    }
    private static void pierced(MagicMesh m, float t, float dur, float p) {
        float gone = mid(t, dur - 5, dur), q = pop(t + 0.5f) * (1 - gone); for (int i = 0; i < 12; i++) { float a = i * TAU / 12, l = (i % 2 == 0 ? 1.55f : 0.85f) * q; spike(m, 0, sin(a) * 0.1f, cos(a) * 0.1f, 0.30f, sin(a), cos(a), l, 0.13f, 70 + i); if (i % 2 == 0) for (int s = -1; s < 2; s += 2) spike(m, 0.25f * q, sin(a) * 0.72f * q, cos(a) * 0.72f * q, 0.25f, sin(a + s * 0.95f), cos(a + s * 0.95f), 0.5f * q, 0.06f, 90 + i + s); }
        spike(m, -0.9f, 0, 0, 1, 0, 0, 2.5f * q, 0.17f, 3); splinters(m, 0.2f, 0, 0, t, dur, 13, 2.3f, 1.0f, 0.30f, 15); rime(m, 0, 0, 1.5f * ease(t / 3), 1 - gone, 3); flakes(m, 0.2f, G, 0, 1.4f, 2.4f, t, 0.03f, 0.02f, 14, 0.07f, 16, 1 - gone); m.light(0, 0, 0, 1.7f, FROST, 1 - smooth(t / 5)); ringDust(m, 0, 0, 1.2f, t, 9, 5, 17);
    }

    // ------------------------------------------------------------------ Frostbite Wave: the ground itself freezes, a breaker of ice that runs out low
    private static void wave(MagicMesh m, float t, float dur, float len) {
        grip(m, t, 4, 1.2f); float front = 1.0f + 1.05f * t, gone = mid(t, dur - 7, dur);
        for (int row = 0; row < 8; row++) {
            float x = 1.5f + (len - 1.2f) * row / 7f, e = t - (x - 1.0f) / 1.05f; if (e < 0) continue; float half = 0.4f + 0.48f * x, crest = 0.45f + 0.03f * x * x, fall = smooth((e - 3 - row * 0.4f) / 6) * (row < 5 ? 0.55f : row < 6 ? 0.35f : 0.10f); int many = Math.min(12, 3 + (int) (half * 2.2f));
            for (int i = 0; i < many; i++) { float z = half * (2 * (i + 0.25f + 0.5f * rnd(i, row + 2)) / many - 1), c = 1 - 0.45f * z * z / (half * half), q = pop(e - 0.8f * Math.abs(z) / half) * (1 - fall) * (1 - smooth(gone * 1.5f - 0.5f * rnd(i, row))), X = x - 0.18f * Math.abs(z) + 0.3f * rnd(i, row + 9), l = crest * c * (0.35f + 1.0f * rnd(i, row + 5) * rnd(i, row + 5) + 0.25f * rnd(i, row + 6)) * q; spike(m, X, G - 0.05f, z, 0.95f + 0.4f * rnd(i, 3), 1, 0.35f * z / half, l, 0.10f + 0.13f * l, row * 13 + i); }
            if (row % 2 == 0) for (int s = -1; s < 2; s++) rime(m, x, s * half * 0.62f, (0.5f + 0.32f * half) * ease(e / 2), 1 - gone, row + s + 2);
        }
        if (front < len + 1.5f) for (int i = 0; i < 9; i++) { float half = 0.4f + 0.48f * front, z = half * (i / 4f - 1), X = front - 0.18f * Math.abs(z); m.sprite(SMOKE, false, X, G + 0.35f + 0.2f * rnd(i, 1), z, 0.35f + 0.05f * front, i + t * 0.2f, alpha(0xFFD8F0FC, 0.55f)); splinters(m, X, G + 0.3f, z, frac(t * 0.17f + i * 0.31f) * 5, 7, 2, 0.8f, 0.5f, 0.22f, i + (int) (t * 0.17f + i * 0.31f)); }
        clods(m, 3 + 0.4f * len, 0, t - 3, dur, 9, 0.5f, 3, 1.0f, 0.13f, 7); fog(m, len * 0.55f, 0, len * 0.42f, t, smooth((t - 3) / 5) * (1 - gone), 10, 8); flakes(m, len * 0.55f, G, 0, len * 0.40f, 2.2f, t, 0.04f, 0, 26, 0.075f, 18, smooth(t / 5) * (1 - gone));
    }

    // ------------------------------------------------------------------ Frozen Soul: a cold finger touches it, a black block closes, a soul glows inside
    private static void reach(MagicMesh m, float t, float dur, float len) {
        grip(m, t, 5, 1.1f); float out = len * ease(t / 2.4f), left = 1 - smooth((t - dur + 5) / 5); int N = Math.min(14, 4 + (int) len);
        for (int k = 0; k <= 16; k++) { float f = k / 16f, x = 0.7f + (out - 0.7f) * f, g = clamp(x / len); m.point(x, HY * (1 - g) + 0.14f * sin(g * 11) * sin(PI * g), HZ * (1 - g) + 0.14f * cos(g * 11) * sin(PI * g), 0.07f, alpha(FROST, 0.8f * left)); } m.ribbon(SOFT, true, 1, 0);
        for (int i = 0; i < N; i++) { float g = (i + 0.7f) / N, x = len * g; if (x > out) continue; float e = t - 2.4f * g, a = i * 2.4f, y = HY * (1 - g) + 0.14f * sin(g * 11) * sin(PI * g), z = HZ * (1 - g) + 0.14f * cos(g * 11) * sin(PI * g); for (int s = 0; s < 3; s++) spike(m, x, y, z, 0.8f, sin(a + s * 2.1f), cos(a + s * 2.1f), (0.16f + 0.22f * smooth(x / 4)) * pop(e) * left, 0.045f, i * 3 + s); }
    }
    private static void block(MagicMesh m, float t, float dur, float r) {
        float s = r / 1.2f, end = smooth((t - dur + 1.5f) / 1.5f), throb = 0.5f + 0.5f * sin(t * 0.35f); rime(m, 0, 0, 1.9f * s * ease(t / 5), 1 - end, 4); sheet(m, 0, 0, 1.15f * s * ease(t / 3), 1 - end, 5); if (end >= 1) return;
        for (int i = 0; i < 7; i++) { float a = i * TAU / 7 + 0.2f, e = pop(t - 0.35f * i), c = cos(a), z = sin(a), h = (1.9f + 0.7f * rnd(i, 7)) * s * e, w = 0.30f * s * Math.min(1, e); to(c * 0.92f * s, G - 0.06f, z * 0.92f * s, w); to(c * 0.80f * s, h * 0.55f, z * 0.80f * s, w * 0.95f); to(c * 0.50f * s, h * 0.93f, z * 0.50f * s, w * 0.55f); to(c * 0.30f * s, h * 1.15f, z * 0.30f * s, 0.02f); glass(m, 5, i + 3, WHITE); }
        for (int i = 0; i < 9; i++) { float a = i * 2.4f + 0.5f; spike(m, cos(a) * s, G - 0.05f, sin(a) * s, cos(a) * 0.9f, 1, sin(a) * 0.9f, (0.5f + 0.5f * rnd(i, 8)) * s * pop(t - 3 - 0.3f * i), 0.12f * s, 50 + i); }
        float in = smooth((t - 4) / 5); m.halo(0, 1.05f * s, 0, 0.25f * s, (0.75f + 0.12f * throb) * s, alpha(FROST, 0.85f * in)); m.light(0, 1.05f * s, 0, 0.45f * s, PALE, in * (0.7f + 0.3f * throb)); for (int k = 0; k <= 8; k++) { float f = k / 8f; m.point(0.07f * sin(t * 0.3f + f * 5) * f, (0.75f + 0.95f * f) * s, 0.07f * cos(t * 0.27f + f * 4) * f, 0.15f * s * (float) Math.sin(PI * (0.1f + 0.86f * f)), alpha(PALE, 0.9f * in * (1 - 0.5f * f))); } m.ribbon(SOFT, true, 2, 0);
        fog(m, 0, 0, 1.3f * s, t, smooth(t / 6) * (1 - end), 7, 6); flakes(m, 0, 0, 0, 1.5f * s, 2.6f * s, t, 0.02f, 0.01f, 14, 0.065f, 19, smooth(t / 5) * (1 - end)); clods(m, 0, 0, t, 24, 6, 0.7f, 0.9f, 0.7f, 0.11f, 20);
    }
    private static void freed(MagicMesh m, float t, float dur, float p) {
        float gone = mid(t, dur - 6, dur); for (int i = 0; i < 7; i++) { float a = i * TAU / 7 + 0.2f, T = 8 + 2 * rnd(i, 2), q = Math.min(1, t / T), d = 0.7f + 1.3f * q, tilt = q * 1.45f, l = (1.5f + 0.5f * rnd(i, 7)) * (1 - gone); spike(m, cos(a) * d, G + 0.08f + 0.9f * q * (1 - q), sin(a) * d, cos(a) * sin(tilt), cos(tilt), sin(a) * sin(tilt), l, 0.23f * (1 - gone), i + 3); }
        splinters(m, 0, 0.4f, 0, t, dur, 24, 2.9f, 1.5f, 0.42f, 21); crack(m, 0, 0, 2.0f, t, 1 - gone, 6); rime(m, 0, 0, 1.9f, 1 - gone, 4); ringDust(m, 0, 0, 1.6f, t, 10, 7, 22); m.light(0, 0.2f, 0, 1.9f, FROST, 1 - smooth(t / 6));
        for (int k = 0; k <= 8; k++) { float f = k / 8f, up = 1.9f * ease(t / 12); m.point(0.25f * sin(t * 0.3f + f * 5) * f, -0.2f + up + 1.1f * f, 0.25f * cos(t * 0.27f + f * 4) * f, 0.17f * (float) Math.sin(PI * (0.1f + 0.86f * f)), alpha(PALE, (1 - 0.6f * f) * (1 - smooth((t - 6) / 9)))); } m.ribbon(SOFT, true, 2, 0); flakes(m, 0, G, 0, 2.2f, 3, t, 0.04f, 0.02f, 20, 0.08f, 23, 1 - gone);
    }

    // ------------------------------------------------------------------ Shatter: cracks of light run over the frozen one, then it flies apart
    private static void shatter(MagicMesh m, float t, float dur, float p) {
        float e = t - 4.5f, gone = mid(t, dur - 6, dur); if (e < 0) {
            float q = t / 4.5f; for (int i = 0; i < 8; i++) { float a = i * TAU / 8 + 0.1f; spike(m, cos(a) * 0.56f, G - 0.05f + 0.55f * (i % 2), sin(a) * 0.56f, -cos(a) * 0.12f, 1, -sin(a) * 0.12f, 1.35f + 0.5f * rnd(i, 3), 0.22f * pop(t + 0.8f), i); }
            for (int i = 0; i < 9; i++) { float a = i * 2.4f, y = -0.75f + 0.22f * i; for (int k = 0; k <= 5; k++) { float f = q * k / 5f, b = a + (f * 1.5f) * (i % 2 == 0 ? 1 : -1) + 0.35f * (rnd(i * 6 + k, 2) - 0.5f), r = 0.86f; m.point(cos(b) * r, y + 0.7f * f * (rnd(i, 4) - 0.3f) + 0.22f * (rnd(i * 6 + k, 5) - 0.5f), sin(b) * r, 0.055f * (1.1f - k / 5f), alpha(PALE, 0.5f + 0.5f * q)); } m.ribbon(SOFT, true, 1, 0); }
            m.light(0, 0, 0, 0.6f + 0.9f * q, FROST, q); return; }
        m.light(0, 0, 0, 2.6f, PALE, 1 - smooth(e / 4)); splinters(m, 0, 0, 0, e, dur - 4.5f, 38, 3.6f, 1.9f, 0.55f, 24); star(m, 0, -0.1f, 0, 1.5f, e + 0.6f, smooth(e / 5), 14, 25); crack(m, 0, 0, 2.6f, e, 1 - gone, 7); rime(m, 0, 0, 2.4f * ease(e / 3), 1 - gone, 6); clods(m, 0, 0, e, dur - 5, 8, 0.4f, 2.4f, 1.5f, 0.14f, 26); ringDust(m, 0, 0, 2.0f, e, 11, 9, 27); flakes(m, 0, G, 0, 2.6f, 3.2f, t, 0.04f, 0.02f, 26, 0.085f, 28, 1 - gone);
        for (int i = 0; i < 16; i++) { float a = i * 2.4f, d = 2.6f * ease(e / 5); m.sprite(SMOKE, false, cos(a) * d * rnd(i, 1), 0.2f + 0.5f * rnd(i, 2), sin(a) * d * rnd(i, 1), 0.5f + 0.6f * ease(e / 6), i, alpha(0xFFDCF2FC, 0.5f * (1 - smooth(e / 9)))); }
    }

    // ------------------------------------------------------------------ Glacier Wall: slabs of black ice shoulder their way out of the ground, one after another, over the blocks
    private static void glacier(MagicMesh m, float t, float dur, float r) {
        float end = mid(t, dur - 9, dur), s = r / 3.5f; for (int i = 0; i < 11; i++) {
            float z = (i - 5) * 0.62f * s, late = 0.45f * Math.abs(i - 5) + 0.6f * rnd(i, 3), q = pop(t - late) * (1 - smooth(end * 1.5f - 0.5f * rnd(i, 4))), h = (5.0f - 0.22f * Math.abs(i - 5) + 1.1f * (rnd(i, 1) - 0.5f) + (i % 3 == 0 ? 0.6f : 0)) * s * q, lean = (i - 5) * 0.045f, w = (0.62f + 0.14f * rnd(i, 2)) * s; if (h < 0.05f) continue; float x = 0.18f * (i % 2 == 0 ? 1 : -1);
            to(x, G - 0.05f, z, w); to(x + 0.05f, h * 0.45f, z + lean * h * 0.4f, w * 0.98f); to(x - 0.05f, h * 0.80f, z + lean * h * 0.8f, w * 0.72f); to(x + 0.1f, h, z + lean * h, 0.05f); glass(m, 6, i + 2, WHITE); }
        for (int side = -1; side < 2; side += 2) for (int i = 0; i < 11; i++) { float z = (i - 5 + 0.4f * rnd(i, side + 6)) * 0.66f * s, l = (0.9f + 0.9f * rnd(i, side + 8)) * s * pop(t - 2 - 0.4f * Math.abs(i - 5)) * (1 - end); spike(m, side * 0.75f * s, G - 0.05f, z, side * (0.8f + 0.5f * rnd(i, side + 9)), 1, 0.3f * (rnd(i, side + 10) - 0.5f), l, 0.20f * s, i + side * 20 + 60); }
        for (int i = 0; i < 5; i++) { rime(m, (i % 2 == 0 ? 1.1f : -1.1f) * s, (i - 2) * 1.5f * s, 1.7f * s * ease((t - 1) / 4), 1 - end, i); } for (int i = 0; i < 6; i++) clods(m, i % 2 == 0 ? 0.9f : -0.9f, (i - 2.5f) * 1.1f * s, t - 0.3f * i, 26, 3, 0.2f, 1.6f, 1.4f, 0.15f, 30 + i);
        for (int i = 0; i < 10 && t < 14; i++) { float q = clamp((t - 0.3f * (i % 5)) / 12); dust(m, (i % 2 == 0 ? 1 : -1) * (0.9f + 0.9f * q), 0.3f + 0.6f * q, (i - 4.5f) * 0.7f * s, 0.4f + 0.5f * q, i, 0.7f * (1 - q)); }
        float live = smooth((t - 6) / 10) * (1 - end); for (int i = 0; i < 8; i++) { float q = frac(t * 0.012f + i / 8f); m.sprite(SMOKE, false, (i % 2 == 0 ? 0.9f : -0.9f) * (1 + 0.6f * q) * s, (3.6f - 3.4f * q) * s, (i - 3.5f) * 0.85f * s, 0.45f + 0.5f * q, i + t * 0.01f, alpha(0xFFCDE9F8, 0.35f * live * sin(PI * q))); } flakes(m, 0, 0, 0, 3.4f * s, 5 * s, t, 0.035f, 0, 20, 0.08f, 31, live);
        if (end > 0) for (int i = 0; i < 6; i++) splinters(m, 0, 2.6f * s * (1 - end), (i - 2.5f) * 1.1f * s, end * 8, 9, 4, 1.4f, 0.8f, 0.5f, 33 + i);
    }

    // ------------------------------------------------------------------ Glacier Slide: a track of black ice lies down under the feet, the edges cut up spray
    private static void skate(MagicMesh m, float t, float dur, float len) {
        float out = len * ease(t / 3.5f), left = 1 - smooth((t - dur + 10) / 10); int N = 14; for (int k = 0; k <= N; k++) { float f = k / (float) N, x = out * f, z = 0.42f * sin(f * 5.5f) * sin(PI * f); PX[k] = x; PZ[k] = z; PW[k] = 0.62f + 0.14f * rnd(k, 5); }
        for (int k = 0; k < N; k++) { float eat = smooth(left * 2.2f - 1.2f * (k / (float) N)); if (eat < 0.02f) continue; for (int e = 0; e < 4; e++) { int j = k + (e == 1 || e == 2 ? 1 : 0); float side = e > 1 ? 1 : -1; Q[e * 5] = PX[j]; Q[e * 5 + 1] = G + 0.03f; Q[e * 5 + 2] = PZ[j] + side * PW[j]; Q[e * 5 + 3] = (150 + 14 * ((k + (e == 1 || e == 2 ? 1 : 0)) % 6)) / 512f; Q[e * 5 + 4] = (e > 1 ? 352 : 288) / 512f; C[e] = alpha(WHITE, eat); } m.face(KIT, false, Q, C);
            for (int s = -1; s < 2; s += 2) { float x = PX[k], e = t - 3.5f * k / N * 0.7f; spike(m, x, G - 0.04f, PZ[k] + s * PW[k] * 0.95f, 0.9f, 0.7f, s * 1.0f, (0.28f + 0.55f * rnd(k, s + 3)) * pop(e) * eat, 0.085f, k * 2 + s + 9); } }
        for (int s = -1; s < 2; s += 2) { for (int k = 0; k <= N; k++) m.point(PX[k], G + 0.045f, PZ[k] + s * 0.16f, 0.028f, alpha(0xFFF4FCFF, left)); m.ribbon(SOFT, false, 1, 0); }
        for (int i = 0; i < 16; i++) { float at = i / 16f, e = t - 3.5f * at; if (e < 0 || e > 9) continue; float q = e / 9, s = i % 2 == 0 ? 1 : -1, x = len * at; m.sprite(SMOKE, false, x + 0.3f * q, G + 0.25f + 0.5f * q, s * (0.6f + 0.9f * q), 0.22f + 0.5f * q, i, alpha(0xFFE2F4FD, 0.65f * (1 - q))); splinters(m, x, G + 0.2f, s * 0.6f, e, 10, 2, 0.8f, 0.5f, 0.2f, i); }
        flakes(m, len * 0.5f, G, 0, len * 0.45f, 1.8f, t, 0.04f, 0, 20, 0.07f, 34, left);
    }
    private static void start(MagicMesh m, float t, float dur, float r) {
        float left = 1 - mid(t, dur - 8, dur); sheet(m, 0, 0, r * 0.72f * ease(t / 2.5f), left, 2); rime(m, 0, 0, r * ease(t / 4), left, 7); for (int i = 0; i < 12; i++) { float a = i * TAU / 12 + 0.4f * rnd(i, 1), d = r * (0.62f + 0.25f * rnd(i, 2)); spike(m, cos(a) * d, G - 0.05f, sin(a) * d, cos(a) * 1.1f, 0.8f, sin(a) * 1.1f, r * (0.18f + 0.22f * rnd(i, 3)) * pop(t - 1.5f - rnd(i, 4)) * left, 0.10f, i + 100); } crack(m, 0, 0, r * 0.8f, t, left, 35); fog(m, 0, 0, r * 0.8f, t, left * smooth(t / 5), 7, 36); splinters(m, 0, 0.2f, 0, t, 20, 9, r * 0.9f, 0.9f, 0.3f, 37);
    }
    private static void brake(MagicMesh m, float t, float dur, float p) {
        float gone = mid(t, dur - 6, dur); for (int i = 0; i < 13; i++) { float a = (i - 6) * 0.24f, q = pop(t - 0.12f * Math.abs(i - 6)) * (1 - gone), l = (1.75f - 0.13f * Math.abs(i - 6)) * (0.8f + 0.4f * rnd(i, 2)) * q; spike(m, cos(a) * 0.85f, G - 0.05f, sin(a) * 1.05f, cos(a) * 0.9f, 0.8f, sin(a) * 1.0f, l, 0.09f + 0.08f * l, i + 120); }
        splinters(m, 0.8f, -0.6f, 0, t, dur, 14, 2.2f, 1.1f, 0.3f, 38); rime(m, 0.5f, 0, 1.7f * ease(t / 3), 1 - gone, 8); for (int i = 0; i < 9; i++) { float q = clamp(t / 10), a = (i - 4) * 0.3f; m.sprite(SMOKE, false, 0.6f + (0.4f + 1.5f * q) * cos(a), G + 0.3f + 0.5f * q, (0.5f + 1.6f * q) * sin(a), 0.3f + 0.6f * q, i, alpha(0xFFE2F4FD, 0.7f * (1 - q))); } clods(m, 0.6f, 0, t, dur, 5, 0.3f, 1.3f, 0.8f, 0.11f, 39);
    }

    // ------------------------------------------------------------------ Frost Body: for one breath the caster stands in a skin of black ice; it cracks off, and the cold stays at the feet
    private static void body(MagicMesh m, float t, float dur, float p) {
        float s = p / 1.4f, left = 1 - mid(t, dur - 10, dur), crackAt = 9, e = t - crackAt; boolean me = own(m, 0, 0); rime(m, 0, 0, 1.35f * s * ease(t / 5) * (0.94f + 0.06f * sin(t * 0.12f)), left, 9); sheet(m, 0, 0, 0.75f * s * ease(t / 4), left, 10);
        for (int i = 0; i < 10; i++) { float a = i * 2.4f + 0.2f, d = (0.55f + 0.30f * rnd(i, 1)) * s, grow = pop(t - 1 - 0.35f * i) * (0.80f + 0.20f * sin(t * 0.05f + i * 1.7f)); spike(m, cos(a) * d, G - 0.05f, sin(a) * d, cos(a) * 0.7f, 1, sin(a) * 0.7f, (0.30f + 0.30f * rnd(i, 2)) * s * grow * left, 0.085f * s, i + 140); }
        if (t < 26) for (int row = 0; row < (me ? 2 : 5); row++) for (int i = 0; i < 6; i++) {      // the skin: plates that close from the feet up, stand, and are thrown off
            float a = (i + 0.5f * (row % 2)) * TAU / 6 + 0.2f, y = G + 0.02f + 0.40f * row, q = pop(t - 1.1f * row - 0.3f * rnd(i, row)), fly = Math.max(0, e - 0.3f * (4 - row)), d = 0.42f + 0.18f * fly, Y = Math.max(G + 0.06f, y + 0.16f * fly - 0.03f * fly * fly), live = 1 - smooth((fly - 8) / 5); spike(m, cos(a) * d, Y, sin(a) * d, cos(a) * (0.18f + 0.3f * fly), 1 - 0.10f * fly, sin(a) * (0.18f + 0.3f * fly), 0.62f * q * live, 0.19f * Math.min(1, q) * live, row * 7 + i + 150); }
        for (int i = 0; i < 6; i++) { float q = frac(t * 0.028f + i / 6f), a = i * 2.4f + t * 0.03f; m.sprite(SMOKE, false, cos(a) * (0.5f + 0.5f * q), G + 0.15f + 0.7f * q, sin(a) * (0.5f + 0.5f * q), 0.18f + 0.25f * q, i + t * 0.02f, alpha(0xFFCFEBFA, 0.38f * left * smooth(t / 5) * sin(PI * q))); }
        flakes(m, 0, G, 0, 1.1f * s, 2.3f * s, t, 0.025f, 0.02f, 14, 0.055f, 40, left * smooth(t / 6)); m.light(0, 0, 0, 1.3f, FROST, 0.8f * span(t, crackAt - 1, crackAt, crackAt + 1, crackAt + 6)); if (e > 0) splinters(m, 0, 0.1f, 0, e, 16, 12, 1.9f, 1.0f, 0.24f, 41);
    }

    // ------------------------------------------------------------------ Blizzard: the wind has a body of snow and ice needles, and it goes round one point
    /** A torn sheet of driven snow: a strip round the middle from {@code a}, {@code arc} long. */
    private static void drift(MagicMesh m, float r0, float r1, float y, float high, float a, float arc, float shift, int row, float left) {
        int N = 8; for (int k = 0; k < N; k++) { for (int e = 0; e < 4; e++) { float f = (k + (e == 1 || e == 2 ? 1 : 0)) / (float) N, up = e > 1 ? 1 : 0, b = a + arc * f, r = mix(r0, r1, up) * (1 + 0.05f * sin(f * 9 + shift)), thin = smooth(f * 4) * smooth((1 - f) * 2.5f); Q[e * 5] = cos(b) * r; Q[e * 5 + 1] = y + high * (up - 0.5f) * (0.35f + 0.65f * thin) + 0.35f * sin(f * 5 + shift * 0.6f); Q[e * 5 + 2] = sin(b) * r; float u = (frac(shift * 0.12f) * 64 + 0); Q[e * 5 + 3] = (256 + ((k % 2) + (e == 1 || e == 2 ? 1 : 0)) * 32f) / 512; Q[e * 5 + 4] = (384 + 64 * (row % 2) + 63.5f * (1 - up)) / 512; C[e] = alpha(row % 3 == 0 ? 0xFFFFFFFF : 0xFFD6ECF8, left * thin * (0.72f - 0.22f * up)); } m.face(KIT, false, Q, C); }
    }
    private static void blizzard(MagicMesh m, float t, float dur, float r) {
        float come = ease(t / 9), end = mid(t, dur - 12, dur), left = 1 - end; for (int i = 0; i < 7; i++) { float a = i * 2.4f, d = i == 0 ? 0 : r * 0.62f; rime(m, cos(a) * d, sin(a) * d, r * 0.42f * ease((t - i * 0.8f) / 8), left, i); }
        for (int i = 0; i < 15; i++) { float lay = i / 15f, R = r * (0.50f + 0.55f * rnd(i, 1)) * (0.6f + 0.4f * come), w = (0.115f + 0.05f * rnd(i, 2)) * 1.0f, a = i * 2.4f + t * w; drift(m, R, R * 1.13f, 0.5f + 3.6f * lay * come + 0.2f * sin(t * 0.05f + i), 0.8f + 0.8f * rnd(i, 3), a, 1.5f + 0.8f * rnd(i, 4), t * 0.3f + i, i, come * left * span(frac(t * 0.011f + rnd(i, 5)), 0, 0.12f, 0.85f, 1)); }
        for (int i = 0; i < 26; i++) { float q = frac(t * 0.030f + i / 26f), a = i * 2.4f + t * 0.17f, R = r * (0.35f + 0.65f * rnd(i, 6)), y = 0.3f + 4.2f * rnd(i, 7) + 0.4f * sin(t * 0.1f + i) - 0.8f * q, s = sin(PI * q) * come * left; spike(m, cos(a) * R, y, sin(a) * R, -sin(a), -0.18f, cos(a), (0.7f + 0.6f * rnd(i, 8)) * s, 0.075f, i + 170); }
        for (int i = 0; i < 14; i++) { float a = i * 2.4f + 1, d = r * (0.30f + 0.62f * rnd(i, 9)), e = t - 6 - 1.5f * i; group(m, cos(a) * d, sin(a) * d, 0.55f, 0.8f + 0.5f * rnd(i, 10), e, end, 3, i + 190); }
        for (int i = 0; i < 26; i++) { float a = i * 2.4f + t * (0.09f + 0.05f * rnd(i, 14)), R = r * (0.55f + 0.45f * rnd(i, 11)), y = 0.4f + 3.4f * rnd(i, 12), far = clamp((float) Math.sqrt((m.eye(0) - cos(a) * R) * (m.eye(0) - cos(a) * R) + (m.eye(2) - sin(a) * R) * (m.eye(2) - sin(a) * R)) / 3 - 0.5f); m.sprite(SMOKE, false, cos(a) * R, y, sin(a) * R, 0.9f + 0.9f * rnd(i, 13), i + t * 0.06f, alpha(i % 3 == 0 ? 0xFFB9D6E8 : 0xFFE8F5FC, 0.55f * far * come * left)); }
        flakes(m, 0, 0, 0, r, 5, t, 0.07f, 0.13f, 70, 0.10f, 42, come * left);
    }

    // ------------------------------------------------------------------ Absolute Zero: a ring runs out, everything stands still in the air; much later it all breaks at once
    private static void hush(MagicMesh m, float t, float dur, float p) { float q = ease(t / 6), left = 1 - smooth(t / 9); if (own(m, 0, 0) && t < 1) return; for (int s = 0; s < 3; s++) { for (int k = 0; k <= 24; k++) { float a = k * TAU / 24, r = 0.8f + 5.5f * q - 0.5f * s; m.point(cos(a) * r, G + 0.12f + 0.35f * s * q + 0.05f * sin(k * 3f), sin(a) * r, 0.14f * left, alpha(s == 0 ? PALE : FROST, left * (0.8f - 0.2f * s))); } m.ribbon(SOFT, true, 1, 0); } }
    private static void zero(MagicMesh m, float t, float dur, float r) {
        float run = r * ease(t / 7), e = t - 58, gone = smooth((e - 4) / 7), left = 1 - gone; boolean me = own(m, 0, 0);
        for (int i = 0; i < 9; i++) { float a = i * 2.4f, d = i == 0 ? 0 : r * (i < 4 ? 0.36f : 0.72f), g = t - 6 * d / r; rime(m, cos(a) * d, sin(a) * d, r * 0.36f * ease(g / 4), left, i); } for (int i = 0; i < 4; i++) { float a = i * 1.6f + 0.8f, d = r * 0.55f; sheet(m, cos(a) * d, sin(a) * d, r * 0.26f * ease((t - 4) / 5), left, i + 3); }
        if (t < 9) for (int i = 0; i < 18; i++) { float a = i * TAU / 18; m.sprite(SMOKE, false, cos(a) * run, 0.3f, sin(a) * run, 0.55f + 0.07f * run, i, alpha(0xFFE0F4FD, 0.6f * (1 - smooth((t - 4) / 5)))); }
        // the meadow turns to blades of ice, all leaning away from the one who did it
        for (int i = 0; i < 44; i++) { float d = r * (0.24f + 0.74f * (float) Math.sqrt((i + 0.5f) / 44)), a = i * 2.4f, g = t - 6 * d / r - 0.5f, l = (0.35f + 0.075f * d + 0.75f * rnd(i, 1) * d / r) * pop(g) * (e > 0 ? 1 - smooth(e / 1.5f) : 1); spike(m, cos(a) * d, G - 0.04f, sin(a) * d, cos(a) * (0.35f + 0.5f * rnd(i, 2)), 1, sin(a) * (0.35f + 0.5f * rnd(i, 2)), l, 0.09f + 0.09f * l, i + 200); }
        // what was in the air stays where it was: needles and flakes that do not move at all
        float hang = smooth((t - 3) / 4); if (e < 0) for (int i = 0; i < 26; i++) { float a = i * 2.4f + 0.7f, d = r * (0.35f + 0.6f * rnd(i, 3)), y = 0.9f + 2.6f * rnd(i, 4), l = (0.5f + 0.5f * rnd(i, 5)) * pop(t - 3 - 4 * d / r); if (me && d < 3.5f) continue; to(cos(a) * d, y - l * 0.6f, sin(a) * d, 0.01f); to(cos(a) * d, y - l * 0.1f, sin(a) * d, 0.09f); to(cos(a) * d, y + l * 0.5f, sin(a) * d, 0.01f); glass(m, 4, i, WHITE); }
        flakes(m, 0, 0, 0, r, 3.6f, Math.min(t, 6), 0.05f, 0, 60, 0.09f, 43, hang * (e > 0 ? 1 - smooth(e / 6) : 1));
        if (e >= 0) { for (int i = 0; i < 11; i++) { float a = i * 2.4f, d = i == 0 ? 0 : r * (0.30f + 0.55f * rnd(i, 6)); if (i == 0 && me) continue; splinters(m, cos(a) * d, 0.9f + 1.2f * rnd(i, 7), sin(a) * d, e, dur - 58, 6, 2.0f, 1.2f, 0.45f, i + 44); m.light(cos(a) * d, 0.9f, sin(a) * d, 1.7f, PALE, 0.8f * (1 - smooth(e / 4))); } for (int i = 0; i < 14; i++) { float a = i * 2.4f, d = r * (0.3f + 0.6f * rnd(i, 8)); m.sprite(SMOKE, false, cos(a) * d, 0.7f + 0.10f * e, sin(a) * d, 0.8f + 0.14f * e, i, alpha(0xFFE0F4FD, 0.55f * (1 - smooth(e / 11)))); } for (int i = 0; i < 4; i++) crack(m, cos(i * 1.6f) * r * 0.5f, sin(i * 1.6f) * r * 0.5f, r * 0.4f, e, left, i + 50); }
    }

    // ------------------------------------------------------------------ Eternal Winter: rime creeps out for many blocks, trees of black ice grow, and it snows without a sound
    private static void branch(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float len, float w, int salt, int deep, float grow) {
        float q = clamp(grow * 1.6f); if (q <= 0.02f || len < 0.12f) return; float k = 0.12f * len * (rnd(salt, 1) - 0.5f), ex = x + dx * len * q, ey = y + dy * len * q, ez = z + dz * len * q; to(x, y, z, w); to(mix(x, ex, 0.5f) + k, mix(y, ey, 0.5f), mix(z, ez, 0.5f) - k, w * 0.8f); to(ex, ey, ez, deep == 0 ? 0.012f : w * 0.55f); glass(m, w > 0.12f ? 5 : 3, salt, WHITE); if (deep == 0) return;
        for (int i = 0; i < (deep > 1 ? 4 : 3); i++) { float a = i * 2.2f + salt * 1.3f, f = deep > 1 ? 0.55f + 0.15f * i : 0.45f + 0.27f * i, ux = dx * 0.55f + cos(a) * 0.75f, uy = dy * 0.55f + 0.28f, uz = dz * 0.55f + sin(a) * 0.75f, l = 1 / (float) Math.sqrt(ux * ux + uy * uy + uz * uz); branch(m, mix(x, ex, f) + k * (1 - f), mix(y, ey, f), mix(z, ez, f) - k * (1 - f), ux * l, uy * l, uz * l, len * 0.62f, w * 0.5f, salt * 5 + i, deep - 1, grow - 0.30f); }
    }
    private static void winter(MagicMesh m, float t, float dur, float r) {
        float end = mid(t, dur - 24, dur), left = 1 - end; for (int i = 0; i < 16; i++) { float d = r * (float) Math.sqrt((i + 0.2f) / 16), a = i * 2.4f, g = t - 26 * d / r; rime(m, cos(a) * d, sin(a) * d, r * 0.27f * smooth(g / 16), smooth(left * 1.6f - 0.6f * d / r), i); if (i % 4 == 2) sheet(m, cos(a) * d, sin(a) * d, r * 0.16f * smooth((g - 8) / 16), left, i); }
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + 0.35f + 0.4f * (rnd(i, 1) - 0.5f), d = r * (0.58f + 0.26f * rnd(i, 2)), g = (t - 18 - 5 * i) / 26, lean = 0.18f * (rnd(i, 3) - 0.5f); branch(m, cos(a) * d, G - 0.05f, sin(a) * d, lean, 0.98f, -lean, (1.9f + 0.9f * rnd(i, 4)) * (1 - 0.0f), 0.24f, i + 3, 2, 2 * Math.min(1, g) * (1 - smooth(end * 1.5f - 0.5f * rnd(i, 5)))); }
        for (int i = 0; i < 20; i++) { float a = i * 2.4f + 1.1f, d = r * (0.22f + 0.72f * rnd(i, 6)); group(m, cos(a) * d, sin(a) * d, 0.4f, 0.55f + 0.5f * rnd(i, 7), t - 10 - 26 * d / r, end, 2, i + 260); }
        fog(m, 0, 0, r * 0.85f, t * 0.5f, smooth((t - 10) / 20) * left, 14, 45); for (int i = 0; i < 6; i++) { float q = frac(t * 0.008f + i / 6f), a = i * 1.05f + 0.6f * q; drift(m, r * (0.45f + 0.09f * i), r * (0.45f + 0.09f * i) + 0.2f, 0.55f + 0.25f * i, 0.55f, a + t * 0.012f, 0.75f, t * 0.1f + i, i, 0.75f * sin(PI * q) * left); }
        flakes(m, 0, 0, 0, r, 7, t, 0.035f, 0.004f, 120, 0.12f, 46, smooth(t / 18) * left);
    }

    // ------------------------------------------------------------------ Frost Fangs: three curved teeth of black ice; what they hit is bitten
    /** A tooth: from x y z along d, bent towards b. */
    private static void fang(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float bx, float by, float bz, float len, float w, int salt) { if (len < 0.05f) return; for (int k = 0; k <= 4; k++) { float f = k / 4f, b = 0.42f * len * f * f; to(x + dx * len * f + bx * b, y + dy * len * f + by * b, z + dz * len * f + bz * b, w * (k == 4 ? 0.04f : 1.05f - 0.75f * f)); } glass(m, 5, salt, WHITE); }
    private static void fangs(MagicMesh m, float t, float dur, float len) {
        grip(m, t, 2.5f, 1.1f); for (int k = 0; k < 3; k++) { float off = (k - 1) * 0.12f, l = 1 / (float) Math.sqrt(1 + off * off * 1.25f), dx = l, dy = Math.abs(off) * 0.5f * l, dz = off * l, x = 1.0f + 1.5f * t, h = 1 - smooth(t / 3), left = 1 - smooth((t - dur + 2.5f) / 2.5f), s = ease((t + 0.6f) / 1.8f) * left; if (x > len + 2 || s < 0.03f) continue;
            float roll = t * 0.55f + k * 2.1f, uy = sin(roll), uz = cos(roll), X = dx * x, Y = dy * x + HY * h, Z = dz * x + HZ * h; fang(m, X - dx * 0.8f * s, Y - uy * 0.22f * s, Z - uz * 0.22f * s, dx, dy, dz, 0, uy, uz, 1.55f * s, 0.20f * s, k + 5); for (int i = 0; i < 3; i++) spike(m, X - dx * (0.75f - 0.3f * i) * s, Y - uy * 0.20f * s, Z - uz * 0.20f * s, -0.7f, -uy, -uz, (0.42f - 0.09f * i) * s, 0.06f * s, k * 4 + i);
            for (int c = 0; c < 2; c++) { for (int i = 0; i <= 7; i++) { float f = i / 7f, b = Math.min(3.4f, 0.4f + 1.3f * t) * f + 0.2f, g = roll - f * 5 + c * PI; m.point(X - dx * b, Y - dy * b + sin(g) * 0.20f * (1 - f), Z - dz * b + cos(g) * 0.20f * (1 - f), 0.075f * (1 - 0.7f * f), alpha(i < 2 ? PALE : FROST, left * (1 - f) * 0.8f)); } m.ribbon(SOFT, true, 1, 0); } }
    }
    private static void bite(MagicMesh m, float t, float dur, float p) {
        float shut = smooth((t + 0.4f) / 1.8f), gone = mid(t, dur - 6, dur), fall = smooth((t - 6) / 5); for (int jaw = -1; jaw < 2; jaw += 2) { float y0 = jaw * mix(1.45f, 0.82f, shut) - 0.05f - (jaw > 0 ? 0.35f * fall : 0); for (int i = 0; i < 6; i++) { float a = PI + (i - 2.5f) * 0.52f, l = (i == 1 || i == 4 ? 0.95f : 0.62f) * pop(t + 1.2f) * (1 - gone), d = 0.78f; if (l < 0.03f) continue; fang(m, cos(a) * d, y0, sin(a) * d, cos(a) * 0.18f, -jaw, sin(a) * 0.18f, -cos(a), 0, -sin(a), l, 0.15f, i + (jaw > 0 ? 10 : 20)); fang(m, -cos(a) * d * 0.9f, y0, sin(a) * d, -cos(a) * 0.18f, -jaw, sin(a) * 0.18f, cos(a), 0, -sin(a), l * 0.8f, 0.13f, i + (jaw > 0 ? 30 : 40)); }
            for (int k = 0; k <= 10; k++) { float f = k / 10f, a = PI + (f - 0.5f) * 4.7f; to(cos(a) * 0.80f, y0 + jaw * (0.05f + 0.30f * (1 - sin(PI * f))), sin(a) * 0.80f, (0.06f + 0.10f * sin(PI * f)) * (1 - gone) * pop(t + 1.2f)); } glass(m, 4, jaw + 7, WHITE); }
        m.light(0, 0, 0, 1.1f, FROST, 0.9f * span(t, 0.6f, 1.6f, 2.5f, 6)); splinters(m, 0, 0, 0, t - 1.4f, dur, 12, 1.8f, 0.9f, 0.26f, 47); rime(m, 0, 0, 1.3f * ease(t / 3), 1 - gone, 11); flakes(m, 0, G, 0, 1.1f, 2, t, 0.03f, 0.02f, 10, 0.065f, 48, 1 - gone);
    }

    // ------------------------------------------------------------------ Frozen Chains: links of black ice out of the ground and out of the hand; they go tight, and rime closes them
    /** A chain from a to b that hangs through by {@code sag}, {@code out} 0..1 of it is there; its links lie across each other. */
    private static void chain(MagicMesh m, float ax, float ay, float az, float bx, float by, float bz, float sag, float out, int many, float size, float shake) {
        for (int i = 0; i < many; i++) { float f0 = i / (float) many * out, f1 = (i + 1f) / many * out, s0 = -sag * 4 * f0 * (1 - f0) + shake * sin(f0 * 13), s1 = -sag * 4 * f1 * (1 - f1) + shake * sin(f1 * 13), x = mix(ax, bx, f0), y = mix(ay, by, f0) + s0, z = mix(az, bz, f0), dx = mix(ax, bx, f1) - x, dy = mix(ay, by, f1) + s1 - y, dz = mix(az, bz, f1) - z, l = (float) Math.sqrt(dx * dx + dy * dy + dz * dz); if (l < 1e-3f) continue; dx /= l; dy /= l; dz /= l; float h = (float) Math.sqrt(dx * dx + dz * dz), sx, sz; if (h < 0.05f) { sx = 1; sz = 0; } else { sx = -dz / h; sz = dx / h; } float ux = -sz * dy, uy = sz * dx - sx * dz, uz = sx * dy; if (i % 2 == 1) { float q = sx; sx = ux; ux = -q; q = sz; sz = uz; uz = -q; place(m, LINK, x + dx * l * 0.5f, y + dy * l * 0.5f, z + dz * l * 0.5f, sx, uy, sz, dx, dy, dz, size, l * 1.45f / (13.2f * size), 1); } else place(m, LINK, x + dx * l * 0.5f, y + dy * l * 0.5f, z + dz * l * 0.5f, sx, 0, sz, dx, dy, dz, size, l * 1.45f / (13.2f * size), 1); }
    }
    private static void chains(MagicMesh m, float t, float dur, float len) {
        float left = 1 - smooth((t - dur + 3) / 3), tight = smooth((t - 3) / 3), end = t - dur + 6; if (left <= 0.02f) return; grip(m, t, dur - 8, 1.1f); float jerk = tight * 0.05f * sin(t * 1.3f) * (1 - smooth((t - 14) / 12)); int links = Math.min(14, Math.max(5, (int) (len * 1.15f)));
        if (end < 0) { chain(m, HX, HY - 0.05f, HZ, len - 0.35f, -0.35f, 0, 0.7f * (1 - tight) + 0.10f, ease(t / 3), links, 0.030f, jerk);
            for (int i = 0; i < 4; i++) { float a = i * PI / 2 + 0.6f, d = 1.9f + 0.4f * rnd(i, 2); chain(m, len + cos(a) * d, G, sin(a) * d, len + cos(a) * 0.32f, G + 0.65f + 0.35f * i, sin(a) * 0.32f, 0.45f * (1 - tight), ease((t - 1.5f - 0.4f * i) / 3), m.some(7, 5), 0.030f, jerk); }
            for (int c = 0; c < 2; c++) for (int i = 0; i < 9 && t > 3 + c; i++) { float a = i * TAU / 9, b = a + TAU / 9, y = G + 0.75f + 0.55f * c, r = 0.62f - 0.12f * tight, x = len + cos(a) * r, z = sin(a) * r, dx = cos(b) * r - cos(a) * r, dz = sin(b) * r - sin(a) * r, l = (float) Math.sqrt(dx * dx + dz * dz), tilt = 0.10f * sin(a + c); dx /= l; dz /= l; if (i % 2 == 0) place(m, LINK, x + dx * l / 2, y + tilt, z + dz * l / 2, 0, 1, 0, dx, 0, dz, 0.028f, l * 1.4f / (13.2f * 0.028f), 1); else place(m, LINK, x + dx * l / 2, y + tilt, z + dz * l / 2, -dz, 0, dx, dx, 0, dz, 0.028f, l * 1.4f / (13.2f * 0.028f), 1); } }
        for (int i = 0; i < 4; i++) { float a = i * PI / 2 + 0.6f, d = 1.9f + 0.4f * rnd(i, 2); group(m, len + cos(a) * d, sin(a) * d, 0.45f, 0.6f, t - 1 - 0.4f * i, mid(end, 0, 6), 5, i + 300); rime(m, len + cos(a) * d, sin(a) * d, 0.9f * ease((t - 1 - 0.4f * i) / 3), left, i); clods(m, len + cos(a) * d, sin(a) * d, t - 1.4f - 0.4f * i, 22, 3, 0.1f, 0.8f, 0.9f, 0.11f, i + 49); }
        for (int i = 0; i < 9; i++) { float a = i * 2.4f; spike(m, len + cos(a) * 0.5f, G - 0.05f, sin(a) * 0.5f, cos(a) * 0.25f, 1, sin(a) * 0.25f, (0.5f + 0.55f * rnd(i, 5)) * pop(t - 7 - 0.7f * i) * left, 0.13f, i + 310); } m.light(len, 0, 0, 1.0f, FROST, 0.6f * span(t, 3, 5, 6, 11));
        if (end >= 0) for (int i = 0; i < 5; i++) { float a = i * PI / 2 + 0.6f; splinters(m, i == 4 ? len * 0.5f : len + cos(a) * 1.1f, i == 4 ? -0.4f : G + 0.7f, i == 4 ? 0 : sin(a) * 1.1f, end, 7, 6, 1.2f, 0.7f, 0.24f, i + 50); } flakes(m, len, G, 0, 1.6f, 2.4f, t, 0.03f, 0.01f, 14, 0.07f, 51, smooth((t - 4) / 5) * left);
    }

    // ------------------------------------------------------------------ Black Comet: its cold arrives first, then its shadow, then the thing itself
    private static void comet(MagicMesh m, float t, float dur, float r) {
        float hit = 20, q = clamp(t / hit), left = 1 - smooth((t - hit) / 2); rime(m, 0, 0, r * 0.95f * smooth(t / hit), left * 0.95f, 12); for (int i = 0; i < 8; i++) { float a = i * TAU / 8 + 0.2f, d = r * 0.80f; spike(m, cos(a) * d, G - 0.05f, sin(a) * d, -cos(a) * 0.8f, 1, -sin(a) * 0.8f, 0.9f * pop(t - 1 - 0.8f * i) * left, 0.13f, i + 320); } fog(m, 0, 0, r * 0.7f, t, smooth(t / 8) * left, 8, 52);
        float fall = 1 - q * q * (0.55f + 0.45f * q), x = -7.5f * fall, y = 1.0f + 17 * fall, z = 3.0f * fall; if (t < hit + 0.5f) { float s = 0.085f, a = t * 0.10f; PaintFigure.bend(0, a, a * 0.7f, 0); place(m, STONE, x, y, z, 0.8f, 0.6f, 0, -0.6f, 0.8f, 0, s, 1, 1);
            for (int c = 0; c < 5; c++) { float b = c * TAU / 5 + t * 0.12f, long_ = (c % 2 == 0 ? 8.5f : 6) * smooth(t / 5); for (int k = 0; k <= 7; k++) { float f = k / 7f, w = 1.35f * (1 - 0.55f * f); m.point(x - 0.38f * long_ * f + cos(b + f * 1.8f) * w, y + 0.90f * long_ * f + 0.2f, z + 0.15f * long_ * f + sin(b + f * 1.8f) * w, 0.55f * (1.1f - f), alpha(k < 3 ? 0xFFF0FAFF : 0xFFA8D8F2, (1 - f) * 0.75f)); } m.ribbon(SOFT, false, 1, 0); }
            for (int i = 0; i < 14; i++) { float g = frac(t * 0.10f + i / 14f), b = i * 2.4f; spike(m, x - 2.9f * g + cos(b) * 1.5f, y + 6.5f * g, z + 1.2f * g + sin(b) * 1.5f, 0.35f, -1, -0.15f, 0.9f * (1 - g) * smooth(t / 4), 0.09f, i + 330); } m.halo(x, y, z, 1.2f, 2.9f, alpha(FROST, 0.6f)); }
        flakes(m, 0, 0, 0, r * 0.8f, 6, t, 0.12f, 0.02f, 26, 0.09f, 53, smooth(t / 5) * left);
    }
    private static void crash(MagicMesh m, float t, float dur, float p) {
        float r = 3 * p, gone = mid(t, dur - 7, dur); m.light(0, 0.5f, 0, r * 1.2f, PALE, 1 - smooth(t / 5)); crack(m, 0, 0, r * 1.05f, t, 1 - gone, 8); for (int i = 0; i < 6; i++) { float a = i * 1.05f, d = i == 0 ? 0 : r * 0.5f; rime(m, cos(a) * d, sin(a) * d, r * 0.55f * ease(t / 4), 1 - gone, i); } sheet(m, 0, 0, r * 0.45f * ease(t / 2), 1 - gone, 13);
        for (int ring = 0; ring < 3; ring++) { int many = 7 + 4 * ring; for (int i = 0; i < many; i++) { float a = (i + 0.6f * rnd(i, ring)) * TAU / many, d = r * (0.12f + 0.24f * ring), l = r * (0.62f - 0.12f * ring) * (0.65f + 0.6f * rnd(i, ring + 3)) * pop(t + 0.7f - 0.9f * ring) * (1 - smooth(gone * 1.4f - 0.4f * rnd(i, 5))); spike(m, cos(a) * d, G - 0.08f, sin(a) * d, cos(a) * (0.35f + 0.35f * ring), 1, sin(a) * (0.35f + 0.35f * ring), l, 0.14f + 0.07f * l, ring * 20 + i + 340); } }
        splinters(m, 0, 0.6f, 0, t, dur, 30, r * 1.25f, 3.0f, 0.75f, 54); clods(m, 0, 0, t, dur, 16, 0.8f, r * 1.2f, 3.2f, 0.24f, 55); ringDust(m, 0, 0, r * 1.1f, t, 14, 13, 56); for (int i = 0; i < 12; i++) { float a = i * 2.4f, q = ease(t / 9), d = r * (0.25f + 0.7f * q) * (0.6f + 0.4f * rnd(i, 1)); m.sprite(SMOKE, false, cos(a) * d, 0.2f + 1.5f * q * rnd(i, 2), sin(a) * d, 0.7f + 1.0f * q, i, alpha(0xFFE2F4FD, 0.6f * (1 - smooth(t / 13)))); } flakes(m, 0, G, 0, r, 4.5f, t, 0.05f, 0.01f, 36, 0.10f, 57, 1 - gone);
    }

    // ------------------------------------------------------------------ Ultimate: Cocytus Descent. The meadow becomes the lid of a frozen lake. Something huge is stuck in it, pulls itself up to the chest, and brings both fists down
    private static void pit(MagicMesh m, float t, float dur, float r) {
        float hit = 181, e = t - hit, gone = mid(t, dur - 22, dur), left = 1 - gone; boolean me = own(m, 0, 0);
        // the lake: one plate after another, dark and clear; white cracks run ahead of what comes
        for (int i = 0; i < 19; i++) { float d = r * 0.86f * (float) Math.sqrt(i / 18f), a = i * 2.4f, g = (t - 4 - 95 * d / r) / 22; sheet(m, cos(a) * d, sin(a) * d, r * 0.27f * smooth(g), smooth(left * 1.5f - 0.5f * d / r), i); if (i % 2 == 1) rime(m, cos(a + 0.5f) * d * 1.06f, sin(a + 0.5f) * d * 1.06f, r * 0.17f * smooth(g - 0.4f), left, i); }
        fog(m, 0, 0, r * 0.9f, t * 0.7f, smooth((t - 30) / 40) * left, 14, 60); flakes(m, 0, 0, 0, r, 8, t, 0.05f, 0.006f, 60, 0.13f, 61, smooth((t - 20) / 50) * left);
        // the thing in the ice: it stands behind the caster
        float rise = smooth((t - 60) / 26) * 0.42f + smooth((t - 104) / 30) * 0.58f, sink = smooth((e - 46) / 26), gx = -8.2f, S = 0.155f, y = mix(-7.6f, 0.3f, rise) - 8.5f * sink, tremble = 0.05f * sin(t * 1.7f) * span(t, 58, 64, 128, 136);
        if (rise > 0.01f && sink < 1) {
            float up = smooth((t - 142) / 26) * (1 - ease((e + 3) / 3)), down = ease((e + 3) / 3) * (1 - smooth((e - 22) / 20)), spread = smooth((t - 116) / 26), look = 0.10f * sin(t * 0.03f);
            PaintFigure.bend(1, 0.30f * (1 - rise) + 0.22f * down - 0.18f * up, look, 0); PaintFigure.bend(2, -1.35f * up - 0.55f * down, 0, 0.35f * up); PaintFigure.bend(3, -1.35f * up - 0.55f * down, 0, -0.35f * up); PaintFigure.bend(4, 0, 0.45f * (1 - spread), 0.55f * (1 - spread) - 0.12f * up); PaintFigure.bend(5, 0, -0.45f * (1 - spread), -0.55f * (1 - spread) + 0.12f * up);
            place(m, GIANT, gx + 1.6f * down, y + tremble, 0, 0, 0, -1, 0.28f * down, 1 - 0.04f * down, 0, S, 1, 1); float eye = smooth((t - 92) / 8) * (1 - sink); for (int s = -1; s < 2; s += 2) m.light(gx + 1.7f + 1.6f * down, y + 6.25f + tremble, s * 0.72f, 0.55f, FROST, eye * (0.8f + 0.2f * sin(t * 0.4f)));
            for (int i = 0; i < 13; i++) { float a = i * TAU / 13, d = 5.0f + 0.7f * rnd(i, 1), q = pop((t - 58 - 2.2f * rnd(i, 2)) / 2) * (1 - sink); spike(m, gx + cos(a) * d * 0.62f, G - 0.1f, sin(a) * d, cos(a) * 0.55f, 1, sin(a) * 0.55f, (1.6f + 1.5f * rnd(i, 3)) * q, 0.42f, i + 400); }
            if (t > 58 && t < 150) for (int i = 0; i < 6; i++) { float a = i * 1.05f; clods(m, gx + cos(a) * 3, sin(a) * 4.2f, frac((t - 58) / 40 + i * 0.17f) * 30, 30, 2, 0.4f, 2.0f, 1.8f, 0.26f, i + (int) ((t - 58) / 40 + i * 0.17f)); } }
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + 0.3f; crack(m, cos(a) * r * 0.36f, sin(a) * r * 0.36f, r * 0.42f, (t - 70 - 9 * i) / 4, left, i + 62); }
        // both fists: a wall of spires runs outwards, ring by ring, everything white for a moment, then it all falls to pieces
        if (e > -1) {
            float breaks = e - 44; for (int ring = 0; ring < 4; ring++) { int many = 9 + 4 * ring; for (int i = 0; i < many; i++) { float a = (i + 0.7f * rnd(i, ring + 7)) * TAU / many, d = r * (0.27f + 0.215f * ring) + 0.9f * rnd(i, ring + 8), q = pop((e - 2.6f * ring - 1.2f * rnd(i, 9)) * 0.9f) * (1 - smooth((breaks - 3 * ring - 3 * rnd(i, 4)) / 5)), l = (2.4f + 0.75f * ring + 1.6f * rnd(i, ring + 10)) * q; if (cos(a) * d < -4.5f && Math.abs(sin(a) * d) < 6) continue; spike(m, cos(a) * d, G - 0.1f, sin(a) * d, cos(a) * 0.38f, 1, sin(a) * 0.38f, l, 0.22f + 0.10f * l, ring * 31 + i + 420); } }
            for (int i = 0; i < 16; i++) { float a = i * TAU / 16, d = r * ease(e / 12); m.sprite(SMOKE, false, cos(a) * d, 0.7f, sin(a) * d, 1.3f + 0.10f * e, i, alpha(0xFFE6F6FE, 0.6f * (1 - smooth(e / 16)))); }
            clods(m, 0, 0, e, 40, 18, 3, r * 0.9f, 4, 0.30f, 63); if (!me) m.light(-3.5f, 0.6f, 3.6f, 3, PALE, 1 - smooth(e / 5)); if (!me) m.light(-3.5f, 0.6f, -3.6f, 3, PALE, 1 - smooth(e / 5));
            if (breaks > 0) for (int i = 0; i < 9; i++) { float a = i * 2.4f, d = r * (0.32f + 0.55f * rnd(i, 11)), b = breaks - 10 * d / r; splinters(m, cos(a) * d, 1.8f, sin(a) * d, b, 30, 5, 2.6f, 1.6f, 0.7f, i + 64); }
        }
    }
}
