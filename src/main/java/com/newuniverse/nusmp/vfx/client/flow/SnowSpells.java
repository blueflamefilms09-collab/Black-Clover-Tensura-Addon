package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Snow Magic: soft packed snow. Balls, mounds and blocks that heap up and burst into powder, hard ice only at the cutting edges; the meadow turns white where it falls. */
final class SnowSpells extends MagicArt {
    private static final String[] PAGES = {"attribute_bolt", "attribute_cut", "attribute_field", "attribute_domain", "attribute_guard", "snow_drift", "frost_crystal", "whiteout", "miniature_snow_garden",
        "snow_barrier", "snow_binding", "snow_powder_burst", "snowball_barrage", "frostbite_wind", "snow_avalanche", "ultimate_snow"};
    private static final int BOLT = 0, CUT = 1, BLIZZARD = 2, GOLEM = 3, ARMOUR = 4, DRIFT = 5, CRYSTAL = 6, WHITEOUT = 7, GARDEN = 8, BARRIER = 9, BINDING = 10, POWDER = 11, BARRAGE = 12, WIND = 13, AVALANCHE = 14, ULTIMATE = 15;
    private static final float W0 = 456, W1 = 456;
    @Override String[] pages() { return PAGES; }
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        G = -1.5f; if (len < 0.6f) { flurry(m, HX, HY, HZ, 0.35f, t, dur, 10, 3); return true; }
        switch (spell) { case BOLT -> bullet(m, t, dur, len, 0.040f); case BARRAGE -> bullet(m, t, dur, len, 0.028f); case CUT -> crescent(m, t, dur, len); case DRIFT -> { G = -0.98f; drift(m, t, dur, len); OwnEye.ahead(m, 0, len, 1.6f); } case WIND -> wind(m, t, dur, len); default -> { return false; } } return true;
    }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        G = 0.02f; if (r < 2 && (spell == BLIZZARD || spell == WHITEOUT || spell == GARDEN || spell == BARRIER)) { flurry(m, 0, G + 0.5f, 0, 0.8f, t, Math.min(dur, 22), 12, 5); return true; }      // the small circle of the cast
        switch (spell) { case BLIZZARD -> blizzard(m, t, dur, r); case GOLEM -> golem(m, t, dur); case CRYSTAL -> crystal(m, t, dur); case WHITEOUT -> whiteout(m, t, dur, r); case GARDEN -> garden(m, t, dur, r); case BARRIER -> barrier(m, t, dur, r); case BINDING -> binding(m, t, dur); case POWDER -> powderBurst(m, t, dur); case AVALANCHE -> avalanche(m, t, dur, r); case ULTIMATE -> requiem(m, t, dur); default -> { return false; } } return true;
    }
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        G = -0.97f; switch (spell) { case BOLT -> splat(m, t, dur, 1.5f); case BARRAGE -> splat(m, t, dur, 1.0f); case ARMOUR -> { armour(m, t, dur); OwnEye.calm(m, t, dur); } default -> { return false; } } return true;
    }
    @Override float blow(int spell, float dur) { return switch (spell) { case AVALANCHE -> 12; case ULTIMATE -> dur > 200 ? 170 : -1; default -> -1; }; }
    static final int WHITE = 0xFFFFFFFF, DUST = 0xFF8E7F70, MUD = 0xFF5A4238, SOIL = 0xFF6B4A32, TURF = 0xFF5C8A3A;
    static final float TAU = 6.2832f, PI = 3.1416f;
    static final int KIT = picture("magic_kit_snow");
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
    private static final PaintFigure BALL = new PaintFigure("snow_ball", KIT), BLOCK = new PaintFigure("snow_block", KIT), PINE = new PaintFigure("snow_pine", KIT), FRIEND = new PaintFigure("snow_friend", KIT), HOUSE = new PaintFigure("snow_house", KIT);
    private static final int SKY = 0xFFD8ECFF, SHADE = 0xFFB4CCEC, WARM = 0xFFFFD070;
    private static float clear(MagicMesh m, float x, float y, float z, float r) { float a = m.eye(0) - x, b = m.eye(1) - y, c = m.eye(2) - z; return smooth(((float) Math.sqrt(a * a + b * b + c * c) - r) / (r * 0.35f)); }
    private static void fig(MagicMesh m, PaintFigure f, float x, float y, float z, float size, float yaw, float tip, float left) { if (left > 0.05f && size > 0.001f) { int was = m.quads(); f.draw(m, x, y, z, size, yaw, tip, -99, 99, 0.1f, alpha(WHITE, left)); lit(m, was); } PaintFigure.rest(); }
    private static void ball(MagicMesh m, float x, float y, float z, float half, float spin) { half *= debris(m, x, y, z); fig(m, BALL, x, y, z, half / 7, spin, spin * 0.7f, 1); }
    /** A packed block of snow: {@code half} wide, turned by a, tumbled by b. */
    private static void lump(MagicMesh m, float x, float y, float z, float half, float a, float b) { half *= debris(m, x, y, z); if (half > 0.015f) fig(m, BLOCK, x, y, z, half / 8, a, b, 1); }
    private static void puff(MagicMesh m, float x, float y, float z, float half, int i, float a) { if (a > 0.02f && half > 0.02f) m.sprite(SMOKE, false, x, y, z, half, i * 1.7f, alpha(i % 3 == 0 ? SHADE : WHITE, clamp(a * clear(m, x, y, z, half + 0.5f)))); }
    private static void flake(MagicMesh m, float x, float y, float z, float half, float turn) { half *= 0.8f * clear(m, x, y, z, 1.4f); bit(m, x, y, z, half, half, turn, 256, 448, 16, 16, WHITE); }
    /** Snow lying on the meadow. */
    private static void patch(MagicMesh m, float x, float z, float half, float turn, float left) { lay(m, x, G + 0.015f + 0.003f * ((int) (turn * 7) & 7), z, half, turn, 192, 448, 64, WHITE, left); }
    /** A heap: blocks stacked wide to narrow, a ball on top; {@code grow} 0..1. */
    private static void heap(MagicMesh m, float x, float z, float size, float grow, int salt) {
        if (grow <= 0.02f) return; patch(m, x, z, size * 1.7f, salt, grow);
        for (int i = 0; i < 4; i++) { float a = i * 1.9f + salt, d = size * 0.6f * (i == 0 ? 0 : 1); lump(m, x + cos(a) * d, G + size * (i == 0 ? 0.45f : 0.25f) * grow, z + sin(a) * d, size * (i == 0 ? 0.65f : 0.42f) * grow, a, 0.08f * i); }
        lump(m, x, G + size * 1.05f * grow, z, size * 0.28f * grow, salt, 0.3f);
    }
    /** Flakes and a few puffs churning round a point. */
    private static void flurry(MagicMesh m, float x, float y, float z, float r, float t, float dur, int many, int salt) {
        float left = 1 - smooth((t - dur + 5) / 5);
        for (int i = 0, k = m.some(many, many / 2); i < k; i++) { float q = frac(t * 0.05f + rnd(i, salt)), a = TAU * rnd(i, salt + 1) + t * 0.25f, d = r * (0.3f + 0.7f * rnd(i, salt + 2)); flake(m, x + cos(a) * d, y + r * (0.7f - 1.4f * q), z + sin(a) * d, (0.025f + 0.05f * r * 0.3f) * left, t * 0.2f + i); }
        for (int i = 0; i < 3; i++) { float a = i * 2.1f + t * 0.3f; puff(m, x + cos(a) * r * 0.4f, y, z + sin(a) * r * 0.4f, r * 0.45f, i + salt, 0.45f * left); }
    }
    /** Snow thrown up and falling back: lumps, balls and powder. {@code e} ticks since. */
    private static void spray(MagicMesh m, float x, float z, float e, float stay, int many, float far, float up, float size, int salt) {
        if (e < 0 || e > stay) return; for (int i = 0, k = m.some(many, many / 2); i < k; i++) { float a = TAU * (i + rnd(i, salt)) / k, T = 7 + 7 * rnd(i, salt + 1), q = e / T, h = up * (0.4f + 0.6f * rnd(i, salt + 2)), s = size * (0.5f + 0.8f * rnd(i, salt + 3)) * (1 - smooth((e - stay + 8) / 8)), d = far * (0.25f + 0.75f * rnd(i, salt + 4)) * (q < 1 ? q : 1), y = G + s * 0.8f + (q < 1 ? h * 4 * q * (1 - q) : 0), g = Math.min(e, T) * 0.4f;
            if (i % 3 == 0) ball(m, x + cos(a) * d, y, z + sin(a) * d, s, g + i); else lump(m, x + cos(a) * d, y, z + sin(a) * d, s, g + i, g); }
    }
    private static void powder(MagicMesh m, float x, float z, float r, float e, float life, int many, float size, int salt) {
        if (e < 0) return; for (int i = 0, k = m.some(many, many / 2); i < k; i++) { float q = e / (life * (0.7f + 0.3f * rnd(i, salt))); if (q >= 1) continue; float a = TAU * (i + rnd(i, salt + 1)) / k, d = r * (0.25f + 0.75f * ease(q)) * (0.7f + 0.4f * rnd(i, salt + 2)); puff(m, x + cos(a) * d, G + size * (0.5f + 0.8f * q), z + sin(a) * d, size * (0.6f + q), i + salt, 0.9f * (1 - q)); }
    }
    /** A six-sided ice crystal from a foot along a direction, pointed. */
    private static void spike(MagicMesh m, float ax, float ay, float az, float bx, float by, float bz, float r) {
        float dx = bx - ax, dy = by - ay, dz = bz - az, l = (float) Math.sqrt(dx * dx + dy * dy + dz * dz); if (l < 0.04f || r < 0.01f) return; dx /= l; dy /= l; dz /= l;
        float ux = -dz, uz = dx, ul = (float) Math.sqrt(ux * ux + uz * uz); if (ul < 0.05f) { ux = 1; uz = 0; } else { ux /= ul; uz /= ul; } float vx = dy * uz, vy = dz * ux - dx * uz, vz = -dy * ux, sh = 0.76f;
        for (int k = 0; k < 6; k++) { float a0 = k * TAU / 6, a1 = (k + 1) * TAU / 6; float tone = 0.72f + 0.3f * clamp(0.5f + 0.6f * sin(a0 + 0.9f));
            for (int seg = 0; seg < 2; seg++) { for (int j = 0; j < 4; j++) { boolean far = j > 1; float a = j == 0 || j == 3 ? a0 : a1, f = seg == 0 ? (far ? sh : 0) : (far ? 1 : sh), w = seg == 0 ? r * (far ? 0.82f : 1) : (far ? 0.01f : r * 0.82f), c = cos(a) * w, s = sin(a) * w;
                    Q[j * 5] = ax + dx * l * f + ux * c + vx * s; Q[j * 5 + 1] = ay + dy * l * f + vy * s; Q[j * 5 + 2] = az + dz * l * f + uz * c + vz * s; Q[j * 5 + 3] = (128 + (j == 0 || j == 3 ? 2 : 30) + k * 5) / 512f; Q[j * 5 + 4] = (448 + (far ? 4 : 60)) / 512f; C[j] = shade(WHITE, seg == 1 ? tone * 1.1f : tone); }
                m.face(KIT, false, Q, C); } }
    }
    /** A band of blown snow or a blade: points added with {@code to}, {@code w} half-height; u picks the swatch (0 snow, 64 shaded, 128 ice). */
    private static void band(MagicMesh m, int u, float upx, float upy, float upz, int tone) {
        for (int i = 0; i + 1 < n; i++) { for (int j = 0; j < 4; j++) { int k = j == 1 || j == 2 ? i + 1 : i; float s = j > 1 ? 1 : -1; Q[j * 5] = PX[k] + upx * PW[k] * s; Q[j * 5 + 1] = PY[k] + upy * PW[k] * s; Q[j * 5 + 2] = PZ[k] + upz * PW[k] * s; Q[j * 5 + 3] = (u + (j == 1 || j == 2 ? 60 : 4)) / 512f; Q[j * 5 + 4] = (448 + (j > 1 ? 4 : 60)) / 512f; C[j] = tone; } m.face(KIT, false, Q, C); }
        n = 0;
    }
    private static void to(float x, float y, float z, float w) { if (n < MOST) { PX[n] = x; PY[n] = y; PZ[n] = z; PW[n++] = w; } }
    /** A streak of driven snow curving round (cx, cz). */
    private static void gust(MagicMesh m, float cx, float cz, float y, float d, float from, float arc, float w, float rise, float a) {
        if (a <= 0.03f) return; n = 0; for (int k = 0; k <= 6; k++) { float f = k / 6f, g = from + arc * f; to(cx + cos(g) * d, y + rise * f + 0.12f * sin(f * PI * 2), cz + sin(g) * d, w * sin(PI * (0.06f + 0.9f * f))); } band(m, 0, 0, 1, 0, alpha(SKY, a));
    }
    private static void bullet(MagicMesh m, float t, float dur, float len, float size) {
        float go = clamp((t - 2) / Math.max(1, Math.min(dur - 3, len / 1.3f))), x = HX + (len - HX) * go, in = smooth(t / 2), y = HY * (1 - ease(go * 3)) - 0.04f, z = HZ * (1 - ease(go * 3)), s = size * 9 * in * (1 - smooth((t - dur + 2) / 2));
        if (go < 0.02f) { flurry(m, HX, HY, HZ, 0.4f, t, dur, 12, 4); }
        ball(m, x, y, z, s, t * 0.7f);
        for (int i = 0, k = m.some(10, 6); i < k; i++) { float back = 0.25f + i * 0.32f, xx = x - back; if (xx < HX) break; float a = i * 2.2f - t * 0.9f, d = s * 0.5f + 0.02f * i; puff(m, xx, y + sin(a) * d * 0.6f, z + cos(a) * d * 0.6f, s * (1.25f - i * 0.07f), i, 0.75f * (1 - i / 11f)); if (i < 6) ball(m, xx + 0.1f, y + sin(a + 2) * (s + 0.08f), z + cos(a + 2) * (s + 0.08f), s * (0.34f - i * 0.035f), a); flake(m, xx - 0.1f, y + sin(a) * (s + 0.18f), z + cos(a) * (s + 0.18f), 0.07f, a); }
    }
    private static void splat(MagicMesh m, float t, float dur, float size) {
        float left = 1 - smooth((t - dur + 6) / 6), o = ease(t / 3);
        for (int i = 0, k = m.some(9, 6); i < k; i++) { float a = i * 2.4f, h = rnd(i, 3) - 0.4f, d = o * 1.5f * size; lump(m, cos(a) * d * (0.5f + rnd(i, 4)), h * d - t * t * 0.006f, sin(a) * d * (0.5f + rnd(i, 4)), 0.16f * size * (1 - smooth((t - 6) / 8)), a + t * 0.4f, t * 0.3f); }
        for (int i = 0, k = m.some(12, 8); i < k; i++) { float a = i * 2.4f, d = size * (0.3f + 0.9f * ease(t / 8)) * (0.5f + rnd(i, 6)); puff(m, cos(a) * d, (rnd(i, 7) - 0.5f) * d, sin(a) * d, size * (0.35f + 0.03f * t), i, 0.85f * (1 - t / 14f)); }
        for (int i = 0, k = m.some(14, 8); i < k; i++) { float a = i * 1.7f, d = size * (0.4f + 1.6f * ease(t / 10)) * (0.5f + rnd(i, 8)); flake(m, cos(a) * d, (rnd(i, 9) - 0.3f) * d - t * 0.03f, sin(a) * d, 0.08f * left, t * 0.3f + i); }
        spray(m, 0, 0, t - 3, dur, 6, 1.6f * size, 0.3f, 0.12f * size, 31);
        patch(m, 0, 0, 1.4f * size * ease(t / 6), 1, left);
    }
    private static void crescent(MagicMesh m, float t, float dur, float len) {
        float go = ease(t / Math.max(6, len * 0.8f)), x = 1.3f + (len - 1.3f) * go, in = smooth(t / 2), left = 1 - smooth((t - dur + 5) / 5), R = 1.35f * in * left;
        for (int layer = 0; layer < 2; layer++) { n = 0; for (int k = 0; k <= 10; k++) { float f = k / 10f, g = -1.35f + 2.7f * f; float taper = sin(PI * (0.03f + 0.94f * f)); to(x + (cos(g) - 0.7f) * R * 0.85f - layer * 0.13f, -0.45f + sin(g) * R * 0.5f, sin(g) * R * 1.2f, (layer == 0 ? 0.12f : 0.34f) * taper * in); } band(m, layer == 0 ? 128 : 0, 0.55f, 0.75f, -0.35f, alpha(WHITE, left)); }
        for (int k = 1; k < 8; k++) { float f = k / 8f, g = -1.35f + 2.7f * f, px = x + (cos(g) - 0.7f) * R * 0.85f - 0.34f, py = -0.45f + sin(g) * R * 0.5f, pz = sin(g) * R * 1.2f; ball(m, px, py, pz, 0.13f * sin(PI * f) * left, k + t * 0.3f); puff(m, px - 0.4f, py, pz, 0.4f, k, 0.55f * left); flake(m, px - 0.7f - 0.3f * rnd(k, 2), py + 0.2f * sin(t + k), pz, 0.08f * left, t + k); }
        for (int i = 0; i < 9; i++) { float xx = 1.2f + i * (len - 1.2f) / 9, e = x - xx; if (e < 0) break; float grow = ease(e / 2.5f) * (1 - smooth((t - dur + 9) / 9)); patch(m, xx, 0, 0.65f, i, grow); for (int s = -1; s < 2; s += 2) lump(m, xx, G + 0.14f * grow, s * (0.35f + 0.12f * rnd(i, s + 4)), 0.2f * grow * (0.6f + 0.6f * rnd(i, s + 6)), i + s, 0.2f * s); }
    }
    /** A wave of snow carries the caster: it curls up round the path and lies behind as a trail. */
    private static void drift(MagicMesh m, float t, float dur, float len) {
        float head = len * ease(t / 8), left = 1 - smooth((t - dur + 8) / 8);
        for (int i = 0, c = m.some(12, 9); i < c; i++) { float x = 0.5f + i * Math.max(1, len - 0.5f) / c, e = head - x; if (e < -0.3f) break; float fresh = 1 - clamp(e / 4), crest = smooth((e + 0.3f) / 1.0f) * left;
            patch(m, x, 0, 0.9f, i, crest);
            for (int s = -1; s < 2; s += 2) { float z = s * (0.7f + 0.15f * sin(i * 1.7f)); lump(m, x, G + (0.16f + 0.4f * fresh) * crest, z, (0.2f + 0.13f * fresh) * crest, i + s, 0.3f * s); ball(m, x + 0.2f, G + (0.3f + 0.75f * fresh) * crest, z - s * 0.18f * fresh, (0.09f + 0.11f * fresh) * crest, i * s + t * 0.4f); puff(m, x - 0.2f, G + 0.45f + 0.3f * fresh, z * 1.25f, 0.45f + 0.2f * fresh, i + s + 3, 0.6f * crest * fresh); }
            flake(m, x, G + 0.9f + 0.5f * rnd(i, 2) - e * 0.05f, (rnd(i, 3) - 0.5f) * 2.0f, 0.08f * crest, t * 0.4f + i); }
    }
    private static void wind(MagicMesh m, float t, float dur, float len) {
        float left = 1 - smooth((t - dur + 7) / 7), reach = Math.max(2, len) * ease(t / 9);
        for (int i = 0; i < 9; i++) { n = 0; float a = i * TAU / 9, sp = 0.35f + 0.65f * rnd(i, 4), q = frac(t * 0.07f + rnd(i, 5)); float x0 = 1.0f + q * Math.max(0.5f, reach - 2.4f);
            for (int k = 0; k <= 6; k++) { float x = x0 + k * 0.42f; if (x > reach + 0.6f) break; float cone = 0.15f + x * 0.27f * sp, g = a + x * 0.75f - t * 0.35f; to(x, -0.45f + sin(g) * cone * 0.55f, cos(g) * cone, 0.09f * sin(PI * (0.08f + 0.84f * k / 6f))); } band(m, 0, 0, 1, 0, alpha(SKY, 0.85f * left)); }
        for (int i = 0, k = m.some(20, 12); i < k; i++) { float q = frac(t * 0.075f + rnd(i, 1)), x = 0.8f + q * reach, cone = 0.1f + x * 0.3f * rnd(i, 2), g = i * 2.4f + x * 0.6f; float y = -0.45f + sin(g) * cone * 0.6f, z = cos(g) * cone; if (i % 2 == 0) spike(m, x, y, z, x + 0.55f, y + 0.05f * sin(g), z + 0.05f * cos(g), 0.055f * left * clear(m, x, y, z, 0.9f)); else { flake(m, x, y, z, 0.09f * left, t * 0.5f + i); puff(m, x, y, z, 0.3f + x * 0.07f, i, 0.35f * left); } }
        for (int i = 0; i < 6; i++) { float x = 1.5f + i * (len - 1.5f) / 6; if (x > reach) break; patch(m, x, (rnd(i, 8) - 0.5f) * x * 0.4f, 0.5f + x * 0.09f, i, left); }
    }
    private static void blizzard(MagicMesh m, float t, float dur, float r) {
        float in = ease(t / 14), left = 1 - smooth((t - dur + 18) / 18);
        for (int i = 0; i < 16; i++) { float d = r * (0.2f + 0.8f * (float) Math.sqrt(rnd(i, 1))), a = i * 2.4f; patch(m, cos(a) * d, sin(a) * d, 1.3f, i, smooth((t - i) / 14) * left); }
        for (int i = 0; i < 20; i++) { float a = i * 2.4f + t * (0.11f + 0.04f * rnd(i, 3)), d = r * (0.45f + 0.55f * rnd(i, 4)), y = G + 0.3f + 3.0f * rnd(i, 5); gust(m, 0, 0, y, d, a, 1.1f, 0.035f + 0.045f * rnd(i, 6), -0.5f, 0.65f * in * left * clear(m, cos(a + 0.55f) * d, y, sin(a + 0.55f) * d, 1.8f)); }
        for (int i = 0, k = m.some(170, 80); i < k; i++) { float q = frac(t * (0.025f + 0.012f * rnd(i, 7)) + rnd(i, 2)), a = TAU * rnd(i, 3) + t * 0.09f, d = r * (float) Math.sqrt(rnd(i, 4)) * in; flake(m, cos(a) * d, G + 0.1f + 3.8f * (1 - q), sin(a) * d, (0.06f + 0.05f * rnd(i, 9)) * left * in, t * 0.2f + i); }
        for (int i = 0; i < 18; i++) { float a = i * TAU / 18 + t * 0.085f, d = r * (0.55f + 0.45f * rnd(i, 8)) * in; puff(m, cos(a) * d, G + 0.45f + 0.3f * sin(t * 0.1f + i), sin(a) * d, 0.95f, i, 0.6f * left); }
        for (int i = 0; i < 7; i++) { float a = i * TAU / 7 + 0.4f, d = r * (0.8f + 0.15f * rnd(i, 10)); heap(m, cos(a) * d, sin(a) * d, 0.5f + 0.25f * rnd(i, 11), smooth((t - 14 - i * 6) / 26) * left, i); }
    }
    /** Snow heaps together where the golem stands up, and two little snow friends pop out beside it. */
    private static void golem(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 10) / 10), pull = ease(t / 9), burst = t - 9;
        for (int i = 0, k = m.some(16, 10); i < k; i++) { float a = i * 2.4f + t * 0.3f, d = 3.2f * (1 - pull) + 0.55f, y = G + 0.2f + 1.9f * rnd(i, 2) * pull; if (burst < 0) { ball(m, cos(a) * d, y, sin(a) * d, 0.2f + 0.14f * rnd(i, 3), a); puff(m, cos(a) * (d + 0.4f), y, sin(a) * (d + 0.4f), 0.5f, i, 0.6f); } }
        patch(m, 0, 0, 2.4f * pull, 2, left);
        if (burst >= 0) { powder(m, 0, 0, 2.6f, burst, 16, 16, 0.6f, 5); spray(m, 0, 0, burst, dur - 9, 16, 2.6f, 1.6f, 0.17f, 13); for (int i = 0; i < 8; i++) { float a = i * TAU / 8; lump(m, cos(a) * 0.95f, G + 0.18f * left, sin(a) * 0.95f, 0.27f * ease(burst / 4) * left, a, 0.1f); } }
        for (int s = -1; s < 2; s += 2) { float e = t - 12 - (s + 1) * 2, pop = ease(e / 5); if (e < 0) continue; PaintFigure.bend(2, 0, 0, sin(t * 0.5f) * 0.5f); PaintFigure.bend(3, 0, 0, -sin(t * 0.5f) * 0.5f); fig(m, FRIEND, 0.3f, G + 0.45f * sin(PI * clamp(e / 8)), s * 1.9f, 0.038f * pop * left, PI / 2, 0, 1); powder(m, 0.3f, s * 1.9f, 0.8f, e, 10, 7, 0.3f, 40 + s); }
    }
    /** A frosted layer: packed snow hugs the shoulders and waist, clumps circle the legs, flakes settle. */
    private static void armour(MagicMesh m, float t, float dur) {
        float in = ease(t / 8), left = 1 - smooth((t - dur + 14) / 14), on = in * left; boolean me = own(m, 0, 0); float far = me ? 1.75f : 0;      // its wearer sees it turn at the lower edge of the view
        for (int i = 0; i < 9; i++) { float a = i * TAU / 9 + t * 0.06f, d = far + 0.72f + 1.4f * (1 - in); lump(m, cos(a) * d, G + (me ? 0.62f : 0.16f) + 0.05f * sin(t * 0.12f + i), sin(a) * d, (0.13f + 0.05f * (i % 2)) * on, a, 0.1f); }
        for (int i = 0; i < 5; i++) { float a = i * TAU / 5 - t * 0.09f, d = far + 0.62f + 1.5f * (1 - in), y = -0.25f + 0.1f * sin(t * 0.1f + i * 2); float x = cos(a) * d, z = sin(a) * d; ball(m, x, y, z, 0.11f * on * clear(m, x, y, z, 0.8f), a); spike(m, x, y - 0.14f, z, x * 1.15f, y + 0.3f, z * 1.15f, 0.045f * on * clear(m, x, y, z, 0.8f)); }
        for (int i = 0, k = m.some(22, 12); i < k; i++) { float q = frac(t * 0.022f + rnd(i, 2)), a = TAU * rnd(i, 3) + t * 0.05f, d = far + 0.55f + 0.5f * rnd(i, 4); flake(m, cos(a) * d, G + 2.3f * (1 - q), sin(a) * d, 0.055f * on, t * 0.2f + i); }
        patch(m, 0, 0, 1.3f * in, 3, left);
        if (t < 16) powder(m, 0, 0, 1.6f, t, 16, 12, 0.45f, 8);
    }
    /** A standing six-sided frost crystal with its ring of smaller ones; a ring of powder every four seconds. */
    private static void crystal(MagicMesh m, float t, float dur) {
        float up = ease(t / 12), left = 1 - smooth((t - dur + 14) / 14), on = up * left;
        patch(m, 0, 0, 2.6f * up, 1, left); for (int i = 0; i < 6; i++) { float a = i * TAU / 6; patch(m, cos(a) * 2.6f, sin(a) * 2.6f, 1.0f, i, smooth((t - 6) / 10) * left); }
        spike(m, 0, G, 0, 0, G + 3.3f * on, 0, 0.46f * on);
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + 0.3f, e = smooth((t - 4 - i) / 8) * left; spike(m, cos(a) * 0.35f, G, sin(a) * 0.35f, cos(a) * 1.25f, G + (1.3f + 0.5f * (i % 2)) * e, sin(a) * 1.25f, 0.2f * e); spike(m, cos(a + 0.5f) * 2.4f, G, sin(a + 0.5f) * 2.4f, cos(a + 0.5f) * 3.0f, G + 0.9f * e, sin(a + 0.5f) * 3.0f, 0.13f * e); lump(m, cos(a + 0.5f) * 0.9f, G + 0.14f, sin(a + 0.5f) * 0.9f, 0.24f * e, a, 0); }
        for (int i = 0; i < 5; i++) { float a = i * TAU / 5 + t * 0.07f, x = cos(a) * 1.15f, z = sin(a) * 1.15f, y = G + 2.3f + 0.3f * sin(t * 0.09f + i * 2); spike(m, x, y - 0.22f, z, x, y + 0.26f, z, 0.09f * on); }
        for (int i = 0, k = m.some(30, 16); i < k; i++) { float q = frac(t * 0.012f + rnd(i, 2)), a = TAU * rnd(i, 3) + t * 0.03f, d = 0.6f + 2.4f * rnd(i, 4); flake(m, cos(a) * d, G + 0.2f + 3.2f * (1 - q), sin(a) * d, 0.065f * on, t * 0.15f + i); }
        float pulse = t % 80; powder(m, 0, 0, 4.2f, pulse, 18, 20, 0.45f, 9);
    }
    private static void whiteout(MagicMesh m, float t, float dur, float r) {
        float o = ease(t / 14), left = 1 - smooth((t - dur + 16) / 16), rr = 2.2f + (r - 2.2f) * o;
        for (int i = 0; i < 26; i++) { float d = r * (float) Math.sqrt((i + 0.5f) / 26f), a = i * 2.4f; if (d < rr) patch(m, cos(a) * d, sin(a) * d, r * 0.24f, i, left); }
        for (int i = 0, k = m.some(36, 22); i < k; i++) { float a = i * TAU / k, d = rr * (0.93f + 0.14f * rnd(i, 1)), h = (1.5f - 0.8f * o) * (0.6f + 0.6f * rnd(i, 2)); puff(m, cos(a) * d, G + h * 0.4f * o + 0.2f, sin(a) * d, 0.45f + 0.5f * o, i, 0.95f * left); if (i % 2 == 0) lump(m, cos(a) * d, G + 0.2f + h * 0.5f * (1 - o), sin(a) * d, 0.24f * left, a + t * 0.2f, t * 0.15f); if (i % 3 == 0) gust(m, 0, 0, G + 0.4f + h, rr * 0.9f, a + t * 0.05f, 0.5f, 0.06f, 0, 0.8f * left); }
        for (int i = 0, k = m.some(60, 30); i < k; i++) { float a = i * 2.4f + t * 0.08f, d = rr * (0.4f + 0.7f * rnd(i, 3)); flake(m, cos(a) * d, G + 0.3f + 2.6f * rnd(i, 4) - t * 0.012f, sin(a) * d, 0.09f * left, t * 0.3f + i); }
    }
    /** A little winter garden: snowy pines, a cottage with lit windows, snow friends, lamps, and slow snow. */
    private static void garden(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 10) / 10), R = Math.max(3, r);
        for (int i = 0; i < 14; i++) { float d = R * 0.9f * (float) Math.sqrt((i + 0.5f) / 14f), a = i * 2.4f; patch(m, cos(a) * d, sin(a) * d, R * 0.3f, i, smooth((t - i * 0.5f) / 7) * left); }
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + 0.45f, d = R * (0.72f + 0.14f * (i % 2)), e = t - 3 - i, pop = ease(e / 7) * (1 + 0.12f * sin(PI * clamp((e - 7) / 6))); fig(m, PINE, cos(a) * d, G, sin(a) * d, 0.042f * pop * left * clear(m, cos(a) * d, G + 1.2f, sin(a) * d, 1.4f), a, 0, 1); powder(m, cos(a) * d, sin(a) * d, 0.8f, e, 10, 5, 0.3f, i + 20); }
        fig(m, HOUSE, R * 0.42f, G, -R * 0.3f, 0.043f * ease((t - 6) / 8) * left, -0.6f, 0, 1);
        for (int i = 0; i < 3; i++) { float a = 2.2f + i * 1.5f, e = t - 10 - i * 4, pop = ease(e / 6); if (e < 0) continue; PaintFigure.bend(2, 0, 0, sin(t * 0.25f + i) * 0.45f); PaintFigure.bend(3, 0, 0, -sin(t * 0.25f + i) * 0.45f); PaintFigure.bend(1, 0, sin(t * 0.11f + i) * 0.4f, 0); float x = cos(a) * R * 0.42f, z = sin(a) * R * 0.42f; fig(m, FRIEND, x, G + 0.22f * Math.abs(sin(t * 0.18f + i * 2)), z, 0.031f * pop * left, -a + PI, 0, clear(m, x, G + 0.8f, z, 1.0f)); }
        for (int i = 0; i < 4; i++) { float a = i * TAU / 4 + 1.1f, x = cos(a) * R * 0.55f, z = sin(a) * R * 0.55f, e = ease((t - 12 - i * 2) / 6) * left; if (e <= 0.02f) continue; lump(m, x, G + 0.25f * e, z, 0.14f * e, 0, 0); lump(m, x, G + 0.85f * e, z, 0.11f * e, 0, 0); m.sprite(SOFT, true, x, G + 0.58f * e, z, 0.42f * e * clear(m, x, G + 0.6f, z, 0.8f), 0, alpha(WARM, 0.75f * e)); bit(m, x, G + 0.57f * e, z, 0.09f * e, 0.12f * e, 0, (int) W0, (int) W1, 8, 8, WARM); }
        for (int i = 0, k = m.some(70, 36); i < k; i++) { float q = frac(t * 0.011f + rnd(i, 2)), a = TAU * rnd(i, 3), d = R * (float) Math.sqrt(rnd(i, 4)); flake(m, cos(a) * d + 0.25f * sin(t * 0.07f + i), G + 3.4f * (1 - q), sin(a) * d, 0.055f * smooth(t / 12) * left, t * 0.08f + i); }
    }
    /** A curtain of whirling snow round the caster: low enough to see over, with torn streaks higher up. */
    private static void barrier(MagicMesh m, float t, float dur, float r) {
        float in = ease(t / 10), left = 1 - smooth((t - dur + 12) / 12), R = Math.max(3, r) * (0.3f + 0.7f * in);
        for (int i = 0; i < 16; i++) { float a = i * TAU / 16 + t * 0.14f, y = G + 0.12f + 0.26f * (i % 3), d = R + 0.25f * sin(i * 2.0f + t * 0.1f); gust(m, 0, 0, y, d, a, 0.75f, 0.10f - 0.02f * (i % 3), 0.2f, 0.95f * in * left); }
        for (int i = 0; i < 7; i++) { float a = i * TAU / 7 + t * 0.2f; gust(m, 0, 0, G + 2.3f + 0.9f * rnd(i, 4), R, a, 0.45f, 0.04f, 0.5f, 0.7f * in * left); }
        for (int i = 0; i < 24; i++) { float a = i * TAU / 24 + t * 0.09f, x = cos(a) * R, z = sin(a) * R; puff(m, x, G + 0.4f + 0.25f * sin(t * 0.13f + i * 2), z, 0.75f, i, 0.8f * in * left); lump(m, x * 1.03f, G + 0.13f, z * 1.03f, 0.2f * smooth((t - 4) / 10) * left, a, 0.15f * (i % 3)); patch(m, x, z, 0.9f, i, in * left); }
        for (int i = 0, k = m.some(150, 70); i < k; i++) { float a = TAU * rnd(i, 3) + t * (0.13f + 0.05f * rnd(i, 5)), d = R * (0.9f + 0.22f * rnd(i, 4)), y = G + 0.2f + 2.6f * rnd(i, 6) * rnd(i, 6); flake(m, cos(a) * d, y, sin(a) * d, 0.08f * in * left, t * 0.4f + i); }
    }
    /** Snow creeps to one foe, climbs round it in rings and packs hard. */
    private static void binding(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 8) / 8), pack = ease((t - 12) / 4);
        patch(m, 0, 0, 1.5f * ease(t / 6), 2, left);
        for (int ring = 0; ring < 5; ring++) for (int i = 0; i < 6; i++) { float e = t - ring * 2.2f - i * 0.25f; if (e < 0) continue; float c = ease(e / 5), a = i * TAU / 6 + ring * 0.55f + (1 - c) * 2.2f, d = (0.58f - 0.05f * ring) + 1.6f * (1 - c) - 0.07f * pack, y = G + 0.14f + ring * 0.27f * c; if (left > 0.95f) lump(m, cos(a) * d, y, sin(a) * d, 0.17f, a, 0.08f * (i % 2)); else lump(m, cos(a) * (d + (1 - left) * 0.8f), G + 0.14f + ring * 0.27f * left * left, sin(a) * (d + (1 - left) * 0.8f), 0.17f * (0.3f + 0.7f * left), a + (1 - left) * 3, 0.3f); }
        for (int i = 0; i < 4; i++) { float a = i * TAU / 4 + 0.6f, e = pack * left; spike(m, cos(a) * 0.85f, G, sin(a) * 0.85f, cos(a) * 0.5f, G + 1.55f * e, sin(a) * 0.5f, 0.1f * e); }
        powder(m, 0, 0, 1.4f, t - 12, 14, 12, 0.35f, 5); flurry(m, 0, G + 1.5f, 0, 0.8f, t, dur, 16, 6);
    }
    private static void powderBurst(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 8) / 8);
        patch(m, 0, 0, 3.2f * ease(t / 7), 4, left);
        for (int i = 0, k = m.some(30, 18); i < k; i++) { float a = i * TAU / k, q = t / 16f; if (q >= 1) continue; float d = 0.7f + 3.0f * ease(q * (0.8f + 0.4f * rnd(i, 1))); puff(m, cos(a) * d, G + 0.35f + 0.5f * rnd(i, 2) * (1 - q), sin(a) * d, 0.4f + 0.8f * q, i, 1 - q * q); }
        for (int i = 0; i < 14; i++) { float a = i * TAU / 14 + 0.2f, d = 0.7f + 2.6f * ease(t / 8), up = 1.1f * sin(PI * clamp(t / 11)); ball(m, cos(a) * d, G + 0.2f + up * rnd(i, 3), sin(a) * d, (0.13f + 0.1f * rnd(i, 4)) * left, a + t * 0.4f); }
        spray(m, 0, 0, t - 2, dur - 2, 12, 3.0f, 0.9f, 0.12f, 21);
        for (int i = 0, k = m.some(30, 16); i < k; i++) { float a = i * 2.4f, d = 3.4f * ease(t / 12) * (0.3f + 0.7f * rnd(i, 5)); flake(m, cos(a) * d, G + 0.2f + 1.8f * rnd(i, 6) - t * 0.025f, sin(a) * d, 0.07f * left, t * 0.3f + i); }
    }
    /** A wall of snow falls from above on the far side and tumbles over the whole field. */
    private static void avalanche(MagicMesh m, float t, float dur, float r) {
        float R = Math.max(5, r), left = 1 - smooth((t - dur + 10) / 10), roll = ease((t - 9) / 16), front = -R * 0.65f + R * 1.45f * roll, fall = clamp(t / 10);
        for (int i = 0; i < 16; i++) { float x = -R * 0.6f + R * 1.3f * frac(i * 0.381f), z = (rnd(i, 3) - 0.5f) * R * 1.5f; if (x < front) patch(m, x, z, 1.7f, i, left); }
        for (int i = 0, k = m.some(40, 26); i < k; i++) { float z = (i % 8 - 3.5f + 0.6f * (rnd(i, 1) - 0.5f)) * R * 0.19f, row = i / 8 * 0.2f; float x = front - 2.4f * row - 0.4f * Math.abs(z) / R * 2, y; float s = 0.3f + 0.3f * rnd(i, 2);
            if (t < 9 + row * 3) { float q = clamp(fall - row * 0.35f); x = -R * 0.65f - row * 2; y = G + (1 - q * q) * (6 + 2 * rnd(i, 4)) + 0.4f + row; } else y = G + s * 0.5f + Math.abs(sin(t * 0.33f + i * 1.3f)) * (1.7f - row * 1.4f) * (1 - roll * 0.75f);
            float a = clear(m, x, y, z, 1.6f); if (i % 6 == 0) ball(m, x, y, z, s * left * a, t * 0.45f + i); else lump(m, x, y, z, s * left * a, t * 0.3f + i, t * 0.4f); if (i % 2 == 0) puff(m, x - 0.6f, y + 0.3f, z, 1.0f + 0.4f * rnd(i, 5), i, 0.75f * left * smooth(t / 5)); }
        powder(m, front * 0.3f, 0, R * 0.9f, t - 20, 20, 22, 0.8f, 7);
        for (int i = 0; i < 6; i++) heap(m, R * 0.15f + R * 0.55f * rnd(i, 8), (i - 2.5f) * R * 0.27f, 0.45f + 0.35f * rnd(i, 9), smooth((t - 22 - i) / 7) * left, i);
    }
    /** The whole field turns white: the sky's snow circles in, the drifts rise, and at the blow walls of snow and ice close over it. */
    private static void requiem(MagicMesh m, float t, float dur) {
        float R = 19, left = 1 - smooth((t - dur + 18) / 18), gather = smooth(t / 160), e = t - 170;
        for (int i = 0, c = m.some(44, 24); i < c; i++) { float d = R * (float) Math.sqrt((i + 0.5f) / c), a = i * 2.4f; patch(m, cos(a) * d, sin(a) * d, 3.6f, i, smooth((t - 10 - d * 6) / 20) * left); }
        for (int i = 0, k = m.some(22, 14); i < k; i++) { float a = i * 2.4f + t * (0.03f + 0.05f * gather), d = R * (1.0f - 0.55f * gather * rnd(i, 1)) * (0.7f + 0.3f * rnd(i, 2)), y = G + 1.0f + 7.0f * rnd(i, 3); gust(m, 0, 0, y, d, a, 0.8f, 0.2f + 0.3f * gather, -1.0f, 0.85f * smooth((t - i * 3) / 25) * left * clear(m, cos(a) * d, y, sin(a) * d, 3)); }
        for (int i = 0, k = m.some(130, 60); i < k; i++) { float q = frac(t * (0.01f + 0.012f * gather) + rnd(i, 2)), a = TAU * rnd(i, 3) + t * 0.05f, d = R * (float) Math.sqrt(rnd(i, 4)); flake(m, cos(a) * d, G + 0.2f + 8 * (1 - q), sin(a) * d, (0.1f + 0.08f * rnd(i, 5)) * smooth(t / 40) * left, t * 0.2f + i); }
        for (int i = 0; i < 8; i++) { float a = i * TAU / 8 + 0.3f, d = R * (0.55f + 0.35f * (i % 2)), g = smooth((t - 30 - i * 9) / 60) * left; heap(m, cos(a) * d, sin(a) * d, 1.1f + 0.5f * rnd(i, 6), g, i); spike(m, cos(a + 0.3f) * d * 0.9f, G, sin(a + 0.3f) * d * 0.9f, cos(a + 0.3f) * d * 0.8f, G + (2.5f + 2 * rnd(i, 7)) * smooth((t - 90 - i * 6) / 30) * left, sin(a + 0.3f) * d * 0.8f, 0.45f * smooth((t - 90 - i * 6) / 30) * left); }
        if (e < -30) return;
        if (e < 0) { float c = smooth((e + 30) / 30); for (int i = 0; i < 26; i++) { float a = i * TAU / 26 + t * 0.04f; puff(m, cos(a) * R, G + 1.2f + 2.5f * c, sin(a) * R, 1.5f + 2 * c, i, 0.85f * c); lump(m, cos(a) * R, G + 0.5f + 5 * c * rnd(i, 8), sin(a) * R, 0.55f * c, t * 0.1f + i, t * 0.07f); } return; }
        float rush = ease(e / 16), rr = R * (1 - 0.48f * rush);
        for (int i = 0, k = m.some(34, 20); i < k; i++) { float a = i * TAU / k, h = rnd(i, 9), d = rr * (0.9f + 0.2f * rnd(i, 10)), y = G + 0.5f + 4.0f * h * (1 - 0.6f * rush); puff(m, cos(a) * d, y, sin(a) * d, 2.4f - 0.8f * rush, i, (1 - smooth((e - 20) / 24))); lump(m, cos(a) * d, y * (1 - smooth((e - 14) / 14)) + G * smooth((e - 14) / 14) + 0.4f, sin(a) * d, (0.35f + 0.3f * h) * left, t * 0.2f + i, t * 0.15f); }
        for (int i = 0; i < 14; i++) { float a = i * TAU / 14, d = 8.0f + 8.0f * rnd(i, 11), up = ease((e - 3 - d * 0.5f) / 5) * left; spike(m, cos(a) * d, G, sin(a) * d, cos(a) * d * 1.18f, G + (2.6f + 2.4f * rnd(i, 12)) * up, sin(a) * d * 1.18f, 0.42f * up); }
        powder(m, 0, 0, R, e, 36, 30, 1.6f, 11);
    }
}
