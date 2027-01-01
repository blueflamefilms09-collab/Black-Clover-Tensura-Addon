package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Smoke Magic: heavy grey-violet clouds lit from above that wear away at their edges, ember flecks inside, and the things smoke packs itself into: a serpent, three doubles, a bomb, a garden. */
final class SmokeSpells extends MagicArt {
    private static final String[] PAGES = {"attribute_bolt", "attribute_cut", "attribute_field", "attribute_domain", "attribute_guard", "smoke_step", "coiling_serpent", "smoke_wave", "smoke_bomb",
        "hermits_thick_smoke", "smoke_double", "smoke_choking_fumes", "degenerate_kings_smoke_prison", "billowing_wall", "smoke_garden_of_usurpation", "ultimate_smoke"};
    private static final int BOLT = 0, CUT = 1, SCREEN = 2, CLONES = 3, GUARD = 4, STEP = 5, COIL = 6, WAVE = 7, BOMB = 8, HERMIT = 9, DOUBLE = 10, FUMES = 11, PRISON = 12, WALL = 13, GARDEN = 14, ULTIMATE = 15;
    private static final float W0 = 456, W1 = 456;
    @Override String[] pages() { return PAGES; }
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        int from = m.quads();
        G = -1.5f; if (len < 0.6f) { wisp(m, HX, HY, HZ, 0.28f, t, dur, 8, 3); return true; }
        switch (spell) { case BOLT -> bullet(m, t, dur, len); case STEP -> { streak(m, t, dur, len); OwnEye.ahead(m, 0, len, 1.6f); } case WAVE -> wave(m, t, dur, len); case BOMB -> bombFly(m, t, dur, len); case FUMES -> fumes(m, t, dur, len); default -> { return false; } } if (spell == WAVE) part(m, from); return true;
    }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        int from = m.quads();
        G = 0.02f; if (dur <= 22.5f && r < 1.3f) { ankles(m, t, dur); return true; }
        switch (spell) { case BOLT, SCREEN -> screen(m, t, dur, r); case CUT -> { if (dur > 22) wisp(m, 0, G + 0.7f, 0, 0.9f, t, dur, 14, 5); else serpent(m, t, dur); } case CLONES -> { if (dur > 40) clones(m, t, dur); else if (dur > 36) wisp(m, 0, G + 1.0f, 0, 1.0f, t, dur, 14, 6); } case STEP -> arrive(m, t, dur); case COIL -> { if (dur > 62) wisp(m, 0, G + 0.9f, 0, 1.1f, t - dur + 24, 24, 16, 7); else coil(m, t, dur); } case WAVE -> residue(m, t, dur); case HERMIT -> cocoon(m, t, dur); case DOUBLE -> decoy(m, t, dur); case PRISON -> prison(m, t, dur); case WALL -> billow(m, t, dur, r); case GARDEN -> garden(m, t, dur, r); case ULTIMATE -> veil(m, t, dur); default -> { return false; } } if (spell == WAVE || spell == WALL || spell == ULTIMATE) part(m, from); return true;
    }
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        G = -0.97f; switch (spell) { case BOLT -> boom(m, t, dur, 1); case BOMB -> bombBurst(m, t, dur); case GUARD -> guard(m, t, dur); default -> { return false; } } return true;
    }
    @Override float blow(int spell, float dur) { return switch (spell) { case ULTIMATE -> dur > 180 ? 140 : -1; default -> -1; }; }
    static final int WHITE = 0xFFFFFFFF, DUST = 0xFF8E7F70, MUD = 0xFF5A4238, SOIL = 0xFF6B4A32, TURF = 0xFF5C8A3A;
    static final float TAU = 6.2832f, PI = 3.1416f;
    static final int KIT = picture("magic_kit_smoke");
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
            if (x > 0 && Math.abs(z) < x * 0.28f) for (int k = 3; k < 12; k++) m.pos[i + k] = m.pos[i + k % 3]; }
    }
    private static final PaintFigure HEAD = new PaintFigure("smoke_head", KIT), SEG = new PaintFigure("smoke_seg", KIT), MAN = new PaintFigure("smoke_man", KIT), BOMBF = new PaintFigure("smoke_bomb", KIT), CROWN = new PaintFigure("smoke_crown", KIT), LOTUS = new PaintFigure("smoke_lotus", KIT);
    private static final int DIM = 0xFFC4BCD0, SOOT = 0xFF8A7C92, SICK = 0xFFC2CC8E, PLUM = 0xFFC79AD8;
    private static float clear(MagicMesh m, float x, float y, float z, float r) { float a = m.eye(0) - x, b = m.eye(1) - y, c = m.eye(2) - z; return smooth(((float) Math.sqrt(a * a + b * b + c * c) - r) / (r * 0.35f)); }
    private static void fig(MagicMesh m, PaintFigure f, float x, float y, float z, float size, float yaw, float tip, float left) { if (left > 0.05f && size > 0.001f) { int was = m.quads(); f.draw(m, x, y, z, size, yaw, tip, -99, 99, 0.1f, alpha(WHITE, left)); lit(m, was); } PaintFigure.rest(); }
    /** One cloud: a painted heap that faces the eye and keeps its lit top up; as {@code a} falls its edges wear away first. */
    private static void puff(MagicMesh m, float x, float y, float z, float half, int i, float a, int tone) {
        if (a > 1) a = 1; a *= clear(m, x, y, z, half * 0.9f + 0.6f); if (a < 0.06f || half < 0.03f) return;
        bit(m, x, y, z, half, half * 0.92f, (rnd(i, 17) - 0.5f) * 0.5f, (i & 3) * 64, 384, 64, 64, alpha(tone, a));
    }
    /** A heap that rolls: a big cloud with small ones turning round it. */
    private static void heap(MagicMesh m, float x, float y, float z, float half, float t, int i, float a, int tone) {
        puff(m, x, y, z, half, i, a, tone);
        for (int k = 0; k < 3; k++) { float g = i * 1.7f + k * 2.1f + t * 0.09f; puff(m, x + cos(g) * half * 0.75f, y + sin(g * 1.3f) * half * 0.35f, z + sin(g) * half * 0.75f, half * 0.55f, i + k + 1, a * 0.95f, k == 0 ? shade(tone, 1.12f) : tone); }
    }
    private static void ember(MagicMesh m, float x, float y, float z, float half, float turn) { bit(m, x, y, z, half * clear(m, x, y, z, 0.8f), half, turn, 320, 384, 16, 16, WHITE); }
    private static void to(float x, float y, float z, float w) { if (n < MOST) { PX[n] = x; PY[n] = y; PZ[n] = z; PW[n++] = w; } }
    /** A string of small clouds along the gathered points: a tongue or a jet of smoke, never a flat strip. */
    private static void band(MagicMesh m, float upx, float upy, float upz, int tone) {
        for (int i = 0; i + 1 < n; i++) for (int j = 0; j < 2; j++) { float f = j * 0.5f, x = mix(PX[i], PX[i + 1], f), y = mix(PY[i], PY[i + 1], f), z = mix(PZ[i], PZ[i + 1], f);
            puff(m, x, y, z, Math.max(0.05f, mix(PW[i], PW[i + 1], f)) * 1.5f, i * 2 + j, ((tone >>> 24) / 255f) * 1.4f, tone | 0xFF000000); }
        n = 0;
    }
    /** A curling tongue of smoke from a point: out along a, up by rise. */
    private static void curl(MagicMesh m, float x, float y, float z, float a, float reach, float rise, float w, float t, int i, float left) {
        if (left <= 0.05f) return; n = 0; for (int k = 0; k <= 6; k++) { float f = k / 6f, d = reach * f, g = a + 1.6f * f * f + 0.25f * sin(t * 0.12f + i + f * 4); to(x + cos(g) * d, y + rise * sin(f * PI * 0.75f), z + sin(g) * d, w * 1.5f * sin(PI * (0.08f + 0.86f * f))); }
        band(m, 0, 1, 0, alpha(DIM, 0.6f * left * clear(m, x, y, z, 1.0f)));
    }
    /** A small churn of smoke round a point. */
    private static void wisp(MagicMesh m, float x, float y, float z, float r, float t, float dur, int many, int salt) {
        float left = 1 - smooth((t - dur + 5) / 5);
        for (int i = 0, k = m.some(many, many / 2); i < k; i++) { float q = frac(t * 0.045f + rnd(i, salt)), a = TAU * rnd(i, salt + 1) + t * 0.2f, d = r * (0.3f + 0.6f * q); puff(m, x + cos(a) * d, y + r * (1.4f * q - 0.4f), z + sin(a) * d, r * (0.35f + 0.4f * q), i + salt, (1 - q) * 1.3f * left, i % 3 == 0 ? SOOT : WHITE); }
    }
    private static void ankles(MagicMesh m, float t, float dur) { float left = 1 - smooth((t - dur + 8) / 8); for (int i = 0; i < 9; i++) { float a = i * TAU / 9 + t * 0.07f, d = 0.45f + 0.5f * ease(t / 14); puff(m, cos(a) * d, G + 0.16f, sin(a) * d, 0.24f, i, left * 0.9f, WHITE); } }
    private static void boom(MagicMesh m, float t, float dur, float size) {
        float left = 1 - smooth((t - dur + 8) / 8), o = ease(t / 6);
        heap(m, 0, 0.1f + t * 0.012f, 0, size * (0.5f + 0.7f * o), t, 5, left, WHITE);
        for (int i = 0, k = m.some(14, 9); i < k; i++) { float a = i * 2.4f, h = rnd(i, 3) - 0.45f, d = size * o * (1.0f + 0.9f * rnd(i, 4)); puff(m, cos(a) * d, h * d * 0.8f, sin(a) * d, size * (0.3f + 0.3f * rnd(i, 5)) * (0.6f + 0.5f * o), i, left * (1.15f - t / 40f), i % 3 == 0 ? SOOT : WHITE); }
        for (int i = 0; i < 6; i++) curl(m, 0, 0, 0, i * TAU / 6 + 0.4f, size * 2.3f * o, size * (0.3f + 0.6f * (i % 2)), 0.16f * size, t, i, left);
        for (int i = 0, k = m.some(10, 6); i < k; i++) { float a = i * 1.9f, d = size * (0.4f + 1.9f * ease(t / 9)) * (0.6f + 0.4f * rnd(i, 7)); ember(m, cos(a) * d, (rnd(i, 8) - 0.3f) * d, sin(a) * d, 0.07f * (1 - smooth((t - 9) / 9)), a); }
    }
    private static void bullet(MagicMesh m, float t, float dur, float len) {
        float go = clamp((t - 2) / Math.max(1, Math.min(dur - 3, len / 1.9f))), x = HX + (len - HX) * go, in = smooth(t / 2), y = HY * (1 - ease(go * 3)) - 0.04f, z = HZ * (1 - ease(go * 3)), left = 1 - smooth((t - dur + 2) / 2);
        if (go < 0.02f) wisp(m, HX, HY, HZ, 0.36f, t, dur, 10, 4);
        puff(m, x, y, z, 0.42f * in, 1, left, SOOT);
        for (int k = 0; k < 4; k++) { float a = k * TAU / 4 + t * 1.1f; puff(m, x - 0.05f, y + sin(a) * 0.17f, z + cos(a) * 0.17f, 0.25f * in, k, left, WHITE); ember(m, x + 0.2f, y + sin(a) * 0.33f, z + cos(a) * 0.33f, 0.06f * left, a); }
        for (int i = 0, k = m.some(14, 9); i < k; i++) { float back = 0.3f + i * 0.34f, xx = x - back; if (xx < HX) break; float a = i * 1.9f - t * 0.5f; puff(m, xx, y + sin(a) * (0.05f + 0.012f * i) + 0.012f * i, z + cos(a) * (0.05f + 0.02f * i), 0.24f + 0.015f * i, i, 1.0f - i / 17f, i % 3 == 0 ? SOOT : WHITE); }
    }
    private static void screen(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 16) / 16), R = Math.max(1.6f, r);
        for (int i = 0, k = m.some(54, 32); i < k; i++) { float d = R * (float) Math.sqrt((i + 0.5f) / k), a = i * 2.4f + t * 0.012f * (i % 2 == 0 ? 1 : -1), in = ease((t - d * 1.6f) / 9); float tall = 0.45f + 0.7f * rnd(i, 3) * (1 - 0.4f * d / R), half = (0.55f + 0.4f * rnd(i, 4)) * (0.4f + 0.6f * in);
            puff(m, cos(a) * d, G + tall * in + 0.06f * sin(t * 0.09f + i), sin(a) * d, half * Math.min(1, R / 3), i, left * in, i % 5 == 0 ? SOOT : WHITE); }
        for (int i = 0; i < 9; i++) { float a = i * TAU / 9 + t * 0.01f; curl(m, cos(a) * R * 0.85f, G + 0.2f, sin(a) * R * 0.85f, a + 0.5f, R * 0.4f, 0.4f + 1.1f * rnd(i, 5), 0.14f, t, i, left * ease(t / 14)); }
        for (int i = 0, k = m.some(14, 8); i < k; i++) { float q = frac(t * 0.012f + rnd(i, 7)), a = TAU * rnd(i, 8), d = R * rnd(i, 9); ember(m, cos(a) * d, G + 0.2f + 2.0f * q, sin(a) * d, 0.055f * left * (1 - q), t * 0.2f + i); }
    }
    /** The serpent of smoke lunges out along the ground, jaws open, its body a chain of packed plates. */
    private static void serpent(MagicMesh m, float t, float dur) {
        float head = 2.2f + 8.5f * ease(t / Math.max(8, dur - 6)), left = 1 - smooth((t - dur + 6) / 6);
        for (int i = 11; i >= 0; i--) { float x = head - 0.62f * (i + 1); if (x < 1.3f) { if (x > 0) puff(m, 1.6f, G + 0.3f, 0, 0.45f, i, left, SOOT); continue; } float w = sin(x * 0.95f - t * 0.55f), y = G + 0.75f + 0.28f * sin(x * 0.7f - t * 0.4f) * clamp(i / 3f), z = 0.55f * w * clamp(i / 3f), yaw = PI / 2 - 0.45f * cos(x * 0.95f - t * 0.55f) * clamp(i / 3f);
            fig(m, SEG, x, y, z, 0.085f * (1 - i * 0.045f) * left, yaw, 0, clear(m, x, y, z, 1.0f)); if (i % 2 == 0) puff(m, x - 0.2f, y - 0.35f, z, 0.45f, i, 0.85f * left, i % 4 == 0 ? SOOT : WHITE); }
        PaintFigure.bend(1, 0.35f + 0.3f * sin(t * 0.7f), 0, 0); fig(m, HEAD, head, G + 0.85f, 0, 0.078f * smooth(t / 3 + 0.3f) * left, PI / 2, -0.1f, clear(m, head, G + 0.85f, 0, 1.0f));
        for (int i = 0; i < 4; i++) curl(m, head - 0.3f, G + 0.9f, i < 2 ? 0.25f : -0.25f, PI + (i < 2 ? -0.4f : 0.4f), 1.6f, 0.5f * (i % 2), 0.09f, t, i, left);
        for (int i = 0; i < 8; i++) { float x = 0.6f + i * 1.25f, e = head - x; if (e < 0) break; puff(m, x, G + 0.22f + e * 0.03f, (rnd(i, 2) - 0.5f) * 0.9f, 0.35f + e * 0.04f, i, (1 - e / 8) * left, WHITE); }
    }
    /** A smoke double stands up out of a heap. */
    private static void man(MagicMesh m, float x, float z, float yaw, float t, float e, float left, int i) {
        if (e < 0 || left <= 0.02f) return; float up = ease(e / 10), sway = sin(t * 0.13f + i * 2);
        PaintFigure.bend(1, 0, sway * 0.35f, 0); PaintFigure.bend(2, -0.25f - 0.3f * sway, 0, 0.12f); PaintFigure.bend(3, -0.25f + 0.3f * sway, 0, -0.12f);
        float y = G - (1 - up) * 1.4f; int was = m.quads(); MAN.draw(m, x, y, z, 0.058f, yaw, 0, G - y, 99, 0.12f, alpha(WHITE, left * clear(m, x, G + 1, z, 1.0f))); lit(m, was); PaintFigure.rest();
        for (int k = 0; k < 6; k++) { float a = k * TAU / 6 + t * 0.1f; puff(m, x + cos(a) * 0.45f, G + 0.2f + 0.12f * sin(a * 2), z + sin(a) * 0.45f, 0.3f + 0.25f * (1 - up), i * 7 + k, left, k % 2 == 0 ? SOOT : WHITE); }
    }
    private static void clones(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 8) / 8);
        for (int k = 0; k < 3; k++) { float a = k * TAU / 3 + 1.05f, x = cos(a) * 2.4f, z = sin(a) * 2.4f; man(m, x, z, PI / 2 - a, t, t - 2 - k * 2, left, k); for (int s = 0; s < 3; s++) curl(m, x, G + 0.3f + s * 0.6f, z, a + 2.2f * s + t * 0.15f, 1.0f, 0.3f, 0.1f, t, s + k, left * (1 - smooth((t - 16) / 10))); }
        for (int i = 0; i < 12; i++) { float q = t / 14f; if (q >= 1) break; float a = i * TAU / 12, d = 0.6f + 2.4f * ease(q); puff(m, cos(a) * d, G + 0.35f, sin(a) * d, 0.5f + 0.3f * q, i, 1 - q * q, WHITE); }
    }
    /** Smoke clings to the wearer: wisps circle low, and clumps peel off as decoys. */
    private static void guard(MagicMesh m, float t, float dur) {
        float in = ease(t / 8), left = 1 - smooth((t - dur + 10) / 10);
        for (int i = 0; i < 12; i++) { float a = i * TAU / 12 + t * 0.11f, d = 0.7f + 0.8f * (1 - in), y = -0.75f + 0.5f * frac(i * 0.37f) + 0.1f * sin(t * 0.15f + i); puff(m, cos(a) * d, y, sin(a) * d, 0.27f + 0.08f * (i % 3), i, left, i % 3 == 0 ? SOOT : WHITE); }
        for (int i = 0; i < 4; i++) curl(m, 0, -0.55f + 0.22f * i, 0, i * TAU / 4 + t * 0.14f, 1.05f, 0.18f, 0.09f, t, i, left * in);
        for (int i = 0, k = m.some(8, 5); i < k; i++) { float q = frac(t * 0.03f + rnd(i, 2)), a = TAU * rnd(i, 3) + t * 0.04f, d = 0.7f + 0.6f * q; puff(m, cos(a) * d, -0.6f + 1.2f * q, sin(a) * d, 0.2f * (1 - q) + 0.05f, i + 3, left * (1 - q), DIM); ember(m, cos(a + 0.5f) * d, -0.7f + 1.6f * q, sin(a + 0.5f) * d, 0.045f * left * (1 - q), t * 0.3f + i); }
    }
    /** The body becomes a streak along the path. */
    private static void streak(MagicMesh m, float t, float dur, float len) {
        float head = Math.max(1.5f, len) * ease(t / 6), left = 1 - smooth((t - dur + 9) / 9);
        for (int i = 0, k = m.some(36, 22); i < k; i++) { float x = 0.8f + i * Math.max(1, len - 0.8f) / k, e = head - x; if (e < -0.2f) break; float s = (i % 3 - 1) * 0.42f; puff(m, x, -1.25f + 0.40f * rnd(i, 3) * clamp(x / 4) - 0.2f * Math.abs(s), s + 0.1f * sin(i * 2.0f + t * 0.3f), (0.3f + 0.05f * Math.min(6, t)) * (0.55f + 0.45f * clamp(x / 6)), i, left * (1.1f - e * 0.06f), i % 4 == 0 ? SOOT : WHITE); }
        for (int s = -1; s < 2; s += 2) { n = 0; for (int k = 0; k <= 12; k++) { float x = 1.0f + (head - 1.0f) * k / 12; to(x, -0.75f + 0.18f * sin(x * 1.6f - t * 0.6f + s), s * (0.55f + 0.2f * sin(x * 1.1f - t * 0.4f)), 0.13f * sin(PI * (0.05f + 0.9f * k / 12f))); } band(m, 0, 1, 0, alpha(DIM, left)); }
    }
    private static void arrive(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 8) / 8);
        for (int i = 0, k = m.some(22, 14); i < k; i++) { float a = i * TAU / k, d = 0.5f + 2.4f * ease(t / 12) * (0.7f + 0.3f * rnd(i, 1)); puff(m, cos(a) * d, G + 0.3f + 0.3f * rnd(i, 2), sin(a) * d, 0.45f + 0.015f * t, i, left * (1.15f - t / 45f), i % 3 == 0 ? SOOT : WHITE); }
        for (int i = 0; i < 5; i++) curl(m, 0, G + 0.2f, 0, i * TAU / 5 + t * 0.1f, 2.0f * ease(t / 10), 0.8f, 0.14f, t, i, left);
    }
    /** The serpent winds up round one foe, ring over ring, and rears its head over them. */
    private static void coil(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 7) / 7), up = ease(t / 14), squeeze = 0.06f * sin(t * 0.5f);
        for (int i = 0, k = 22; i < k; i++) { float f = i / (float) k, a = f * TAU * 2.4f + t * 0.12f, d = 0.72f + squeeze + 1.3f * (1 - up), y = G + 0.14f + 1.55f * f * up; if (f > up + 0.1f) break;
            float x = cos(a) * d, z = sin(a) * d; fig(m, SEG, x, y, z, 0.05f * (0.65f + 0.35f * f) * left, -a, -0.12f, clear(m, x, y, z, 0.9f)); }
        float a = TAU * 2.4f + t * 0.12f, hx = cos(a) * 0.75f, hz = sin(a) * 0.75f, hy = G + 0.3f + 1.75f * up; PaintFigure.bend(1, 0.45f + 0.3f * sin(t * 0.6f), 0, 0); fig(m, HEAD, hx, hy, hz, 0.052f * up * left, atanYaw(-hx, -hz), 0.35f, clear(m, hx, hy, hz, 0.9f));
        for (int i = 0; i < 10; i++) { float g = i * TAU / 10 - t * 0.05f; puff(m, cos(g) * 1.1f, G + 0.2f, sin(g) * 1.1f, 0.42f, i, left * ease(t / 6), i % 2 == 0 ? SOOT : WHITE); }
        for (int i = 0; i < 5; i++) curl(m, 0, G + 0.3f + 0.35f * i, 0, i * 1.9f - t * 0.1f, 1.5f, 0.2f, 0.08f, t, i, left * up);
    }
    private static float atanYaw(float x, float z) { return (float) Math.atan2(x, z); }
    /** A rolling wall of smoke that widens as it goes. */
    private static void wave(MagicMesh m, float t, float dur, float len) {
        float left = 1 - smooth((t - dur + 9) / 9), front = 1.2f + Math.max(3, len) * ease(t / Math.max(10, dur - 8)), half = 0.5f + front * 0.34f;
        for (int i = 0, k = m.some(17, 11); i < k; i++) { float u = i / (float) (k - 1) * 2 - 1, z = u * half, x = front - 0.9f * u * u, roll = t * 0.35f + i * 1.3f, x2 = x + 0.25f * cos(roll);
            puff(m, x2, -1.1f + 0.2f * sin(roll), z, 0.66f, i, left, i % 3 == 0 ? SOOT : WHITE); puff(m, x2 - 0.35f, -0.7f + 0.25f * sin(roll + 1.4f), z + 0.2f, 0.52f, i + 1, left, WHITE); if (i % 2 == 0) puff(m, x2 - 1.2f, -1.15f, z * 0.85f, 0.55f, i + 2, left * 0.9f, SOOT);
            if (i % 3 == 1) curl(m, x2, -0.5f, z, 0.3f * u, 1.3f, 0.8f, 0.14f, t, i, left); }
        for (int i = 0, k = m.some(16, 10); i < k; i++) { float x = 0.8f + (front - 0.8f) * rnd(i, 2), z = (rnd(i, 3) - 0.5f) * (0.6f + x * 0.6f); puff(m, x, -1.4f, z, 0.18f + 0.17f * clamp(x / 5), i, left * 0.9f * clamp(1 - (front - x) / 6), DIM); ember(m, front - 0.3f, -0.8f + 0.9f * rnd(i, 4), (rnd(i, 5) - 0.5f) * 2 * half, 0.05f * left, t * 0.4f + i); }
    }
    private static void residue(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 14) / 14), in = ease((t - 4) / 10);
        for (int i = 0, k = m.some(22, 14); i < k; i++) { float d = 2.6f * (float) Math.sqrt((i + 0.5f) / k), a = i * 2.4f + t * 0.02f; puff(m, cos(a) * d, G + 0.28f + 0.2f * rnd(i, 1), sin(a) * d, 0.55f, i, in * left * 0.95f, i % 4 == 0 ? SOOT : WHITE); }
    }
    private static void bombFly(MagicMesh m, float t, float dur, float len) {
        float go = clamp((t - 2) / Math.max(1, dur - 3)), x = HX + (len - HX) * go, y = HY + (-0.3f - HY) * go + 1.0f * go * (1 - go), z = HZ * (1 - ease(go * 3)), in = smooth(t / 2), left = 1 - smooth((t - dur + 1) / 1);
        fig(m, BOMBF, x, y, z, 0.05f * in * left, t * 0.5f, t * 0.6f, 1);
        ember(m, x, y + 0.45f, z, 0.11f * in * left * (0.7f + 0.3f * sin(t * 2.3f)), t);
        for (int i = 0, k = m.some(12, 8); i < k; i++) { float back = 0.45f + i * 0.45f, xx = x - back; if (xx < HX) break; float g = go * (xx - HX) / Math.max(0.1f, x - HX); puff(m, xx, HY + (-0.3f - HY) * g + 1.0f * g * (1 - g) + 0.35f, z + 0.1f * sin(i + t), 0.16f + 0.025f * i, i, 1 - i / 14f, WHITE); }
    }
    private static void bombBurst(MagicMesh m, float t, float dur) {
        boom(m, t, dur, 1.5f); float left = 1 - smooth((t - dur + 8) / 8);
        for (int i = 0, k = m.some(14, 10); i < k; i++) { float a = i * TAU / k, d = 0.8f + 2.0f * ease(t / 8); puff(m, cos(a) * d, G + 0.35f, sin(a) * d, 0.65f, i, left * (1.1f - t / 50f), i % 2 == 0 ? SOOT : WHITE); }
        heap(m, 0, 0.6f + 1.1f * ease(t / 14), 0, 0.85f * ease(t / 6), t, 9, left, DIM);
        clods(m, 0, 0, t, 18, 10, 0.3f, 1.8f, 1.2f, 0.09f, 7);
    }
    /** A sooty, jagged gout in a cone, with two faces of smoke in it: nothing but eyes that glow. */
    private static void fumes(MagicMesh m, float t, float dur, float len) {
        float left = 1 - smooth((t - dur + 9) / 9), reach = 1.0f + Math.max(2.5f, len) * ease(t / 10);
        for (int i = 0, k = m.some(34, 22); i < k; i++) { float q = frac(t * 0.028f + i / (float) k), x = 0.9f + q * (reach - 0.9f), cone = 0.08f + x * 0.22f, a = i * 2.4f + x * 0.8f; puff(m, x, -0.95f + sin(a) * cone * 0.40f - 0.20f * q, cos(a) * cone, 0.18f + x * 0.09f, i, left * (1.15f - q * 0.5f), i % 3 == 0 ? SOOT : i % 3 == 1 ? SICK : DIM); }
        for (int i = 0; i < 8; i++) { float a = i * TAU / 8 + t * 0.06f; n = 0; for (int k = 0; k <= 6; k++) { float x = 0.9f + (reach - 0.9f) * k / 6f, cone = x * 0.26f, j = (k % 2 == 0 ? 1 : -1) * 0.12f * k / 3f; to(x, -0.95f + sin(a) * cone * 0.45f + j, cos(a) * cone - j, 0.07f * sin(PI * (0.08f + 0.84f * k / 6f))); } band(m, 0, 1, 0, alpha(SOOT, left)); }
        for (int s = -1; s < 2; s += 2) { float x = 2.6f + Math.max(0, reach - 2.6f) * 0.75f * ease((t - 3) / 14), y = 0.05f + 0.1f * sin(t * 0.3f + s), z = s * (0.55f + x * 0.2f); if (t < 3) continue; mask(m, x, y + 0.25f, z * 1.25f, 1.15f, t, s + 3, left); }
    }
    /** A head of smoke that looks at whoever looks at it: a lump of puffs, brows of soot, two slanted eyes. */
    private static void mask(MagicMesh m, float x, float y, float z, float r, float t, int salt, float left) {
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + 0.2f * sin(t * 0.2f + salt), d = i == 0 ? 0 : 0.42f * r; puff(m, x, y + sin(a) * d * 1.2f, z + cos(a) * d, r * (i == 0 ? 0.85f : 0.55f), i + salt, left, i % 2 == 0 ? SICK : DIM); }
        m.facing(x, y, z, SEE); float on = left * clear(m, x, y, z, 1.0f); if (on < 0.05f) return;
        for (int s = -1; s < 2; s += 2) { float u = s * 0.34f * r, v = 0.10f * r, ex = x + SEE[0] * r * 0.8f + SEE[3] * u + SEE[6] * v, ey = y + SEE[1] * r * 0.8f + SEE[7] * v, ez = z + SEE[2] * r * 0.8f + SEE[5] * u + SEE[8] * v, w = 0.24f * r;
            m.streak(MagicMesh.SOFT, false, ex - SEE[3] * s * w, ey - 0.06f * r, ez - SEE[5] * s * w, SEE[3] * s * w * 2, 0.16f * r, SEE[5] * s * w * 2, 0.26f * r, alpha(0xFF14101A, on), alpha(0xFF14101A, on));
            m.streak(MagicMesh.SOFT, true, ex - SEE[3] * s * w + SEE[0] * 0.03f, ey - 0.05f * r, ez - SEE[5] * s * w + SEE[2] * 0.03f, SEE[3] * s * w * 2, 0.13f * r, SEE[5] * s * w * 2, 0.17f * r, alpha(0xFFFFE27A, on), alpha(0xFFFF9A2A, on)); }
    }
    /** Hermit's smoke: a thick cocoon round the caster. In their own view only the low ring is drawn. */
    private static void cocoon(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 12) / 12), in = ease(t / 9); boolean mine = own(m, 0, 0);
        for (int i = 0, k = m.some(60, 36); i < k; i++) { float f = (i + 0.5f) / k, y = G + 0.2f + 2.4f * f, a = i * 2.4f + t * 0.09f, d = (1.25f - 0.6f * f * f) * (2.2f - 1.2f * in); if (mine && y > G + 0.8f) continue; puff(m, cos(a) * d, y, sin(a) * d, 0.5f - 0.1f * f, i, left, i % 4 == 0 ? SOOT : WHITE); }
        for (int i = 0; i < 6; i++) curl(m, 0, G + 0.2f + 0.15f * i, 0, i * TAU / 6 + t * 0.11f, 2.3f * in, 0.3f, 0.13f, t, i, left);
        for (int i = 0, k = m.some(16, 10); i < k; i++) { float a = i * 2.4f + t * 0.03f, d = 1.7f + 0.8f * rnd(i, 3) * ease(t / 20); puff(m, cos(a) * d, G + 0.2f, sin(a) * d, 0.42f, i, left * in, DIM); }
    }
    /** A double left standing while the caster slips away; it comes apart at the end. */
    private static void decoy(MagicMesh m, float t, float dur) {
        float gone = smooth((t - dur + 12) / 10), left = 1 - smooth((t - dur + 5) / 5);
        man(m, 0, 0, PI / 2, t, t, 1 - gone, 1);
        for (int i = 0, k = m.some(14, 9); i < k; i++) { float q = t / 13f; if (q >= 1) break; float a = i * 2.4f; puff(m, cos(a) * (0.3f + 1.5f * ease(q)), G + 0.2f + 1.5f * rnd(i, 1), sin(a) * (0.3f + 1.5f * ease(q)), 0.4f, i, 1 - q * q, WHITE); }
        if (t > dur - 12) for (int i = 0; i < 10; i++) { float a = i * 2.4f, e = t - dur + 12, d = 0.2f + e * 0.11f; puff(m, cos(a) * d, G + 0.2f + 1.7f * rnd(i, 2) + e * 0.03f, sin(a) * d, 0.34f, i + 4, left, i % 2 == 0 ? SOOT : WHITE); }
    }
    /** The degenerate king's prison: a dome of smoke shuts over one foe, jets spray in from its wall, and a tarnished crown turns above. */
    private static void prison(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 9) / 9), shut = ease(t / 12), R = 1.75f;
        for (int i = 0, k = m.some(56, 34); i < k; i++) { float f = (i + 0.5f) / k; if (f > shut + 0.05f) break; float h = f * 0.93f, c = (float) Math.sqrt(1 - h * h), a = i * 2.4f + t * 0.05f; puff(m, cos(a) * c * R, G + 0.15f + h * R * 1.3f, sin(a) * c * R, 0.44f, i, left, i % 4 == 0 ? SOOT : i % 4 == 1 ? PLUM : WHITE); }
        for (int i = 0; i < 6; i++) { float q = frac(t * 0.09f + i * 0.17f), a = i * 2.3f, h = 0.2f + 0.6f * rnd(i, 4), c = (float) Math.sqrt(1 - h * h); if (t < 12) break; n = 0; for (int k = 0; k <= 4; k++) { float f = Math.min(1, q + k * 0.09f), d = R * (1 - 0.72f * f); to(cos(a) * c * d, G + 0.15f + h * d * 1.3f + 0.2f * f, sin(a) * c * d, 0.11f * sin(PI * (0.08f + 0.84f * k / 4f))); } band(m, 0, 1, 0, alpha(PLUM, left)); }
        fig(m, CROWN, 0, G + 2.85f + 0.06f * sin(t * 0.15f), 0, 0.055f * ease((t - 8) / 8) * left, t * 0.05f, 0, clear(m, 0, G + 2.85f, 0, 0.9f));
        for (int i = 0; i < 12; i++) { float a = i * TAU / 12; puff(m, cos(a) * R * 1.12f, G + 0.14f, sin(a) * R * 1.12f, 0.34f, i, left * shut, SOOT); }
    }
    /** A ring of smoke rolling outward into a wall. */
    private static void billow(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 16) / 16), R = 1.0f + (Math.max(3, r) - 1.0f) * ease(t / 16);
        for (int i = 0, k = m.some(30, 20); i < k; i++) { float a = i * TAU / k, roll = t * 0.22f + i * 2.0f, d = R + 0.3f * cos(roll), x = cos(a) * d, z = sin(a) * d;
            puff(m, x, G + 0.45f + 0.15f * sin(roll), z, 0.72f, i, left, i % 3 == 0 ? SOOT : WHITE); puff(m, x * 0.95f, G + 1.0f + 0.25f * sin(roll + 1.5f), z * 0.95f, 0.45f, i + 1, left * ease((t - 5) / 8), WHITE);
            if (i % 4 == 0) curl(m, x, G + 1.1f, z, a + 1.6f, 1.2f, 0.8f, 0.13f, t, i, left * ease((t - 8) / 8)); }
        for (int i = 0, k = m.some(16, 10); i < k; i++) { float a = i * 2.4f - t * 0.04f, d = R * rnd(i, 3); puff(m, cos(a) * d, G + 0.14f, sin(a) * d, 0.45f, i, left * 0.8f, DIM); ember(m, cos(a) * R, G + 0.3f + 1.4f * frac(t * 0.02f + rnd(i, 4)), sin(a) * R, 0.055f * left, t * 0.2f + i); }
    }
    /** Smoke Garden of Usurpation: dark lotus flowers open out of low plumes, breathing a poisonous violet haze. */
    private static void garden(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 14) / 14), R = Math.max(3, r);
        for (int i = 0; i < 8; i++) { float d = i == 0 ? 0 : R * (i < 4 ? 0.45f : 0.82f), a = i * 2.4f, x = cos(a) * d, z = sin(a) * d, e = t - 2 - i * 2; if (e < 0) continue; float up = ease(e / 10), open = ease((e - 6) / 14);
            for (int k = 0; k < 8; k++) PaintFigure.bend(k + 1, -cos(k * PI / 4) * (1 - open) * 0.9f, 0, sin(k * PI / 4) * (1 - open) * 0.9f);
            fig(m, LOTUS, x, G - (1 - up) * 0.9f, z, (0.045f + 0.012f * rnd(i, 1)) * left, a, 0, clear(m, x, G + 0.8f, z, 1.1f));
            for (int k = 0; k < 3; k++) { float g = k * 2.1f + i + t * 0.05f; puff(m, x + cos(g) * 0.6f, G + 0.2f, z + sin(g) * 0.6f, 0.45f, i * 3 + k, left * up, k == 0 ? PLUM : SOOT); }
            float q = frac(t * 0.02f + rnd(i, 3)); puff(m, x + 0.2f * sin(t * 0.1f + i), G + 0.9f + 1.5f * q, z, 0.2f + 0.35f * q, i, (1 - q) * open * left, PLUM); }
        for (int i = 0, k = m.some(36, 22); i < k; i++) { float d = R * (float) Math.sqrt((i + 0.5f) / k), a = i * 2.4f - t * 0.02f; puff(m, cos(a) * d, G + 0.18f, sin(a) * d, 0.55f, i, left * ease((t - d * 2) / 10) * 0.9f, i % 2 == 0 ? PLUM : DIM); }
        for (int i = 0; i < 8; i++) { float a = i * TAU / 8 + t * 0.03f; curl(m, cos(a) * R * 0.9f, G + 0.2f, sin(a) * R * 0.9f, a + 1.9f, R * 0.35f, 0.9f, 0.12f, t, i, left * ease(t / 14)); }
    }
    /** Great Burning Veil: tall curtains of smoke rise round the whole field over burning edges, then fold inward. */
    private static void veil(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 20) / 20), e = t - 140, close = ease(e / 14), R = 19 - 9 * close, rise = smooth((t - 8) / 110), low = own(m, 0, 0) ? 0.42f : 1;      // the one who called it sees over it
        for (int i = 0, k = m.some(44, 30); i < k; i++) { float a = i * TAU / k + t * 0.006f, born = smooth((t - 6 - (i % 11) * 8) / 30), x = cos(a) * R, z = sin(a) * R;
            for (int j = 0; j < 5; j++) { float y = G + 0.8f * low + j * (0.9f + 1.0f * rise) * born * low, w = 0.35f * sin(t * 0.07f + i + j * 1.4f); float o = (rnd(i * 5 + j, 6) - 0.5f) * 3.2f, side = (rnd(i * 5 + j, 7) - 0.5f) * 2.6f; puff(m, x + cos(a) * (w + o) - sin(a) * side, y + ((rnd(i * 5 + j, 8) - 0.5f) * 1.6f + rnd(i, 9) * j * 0.7f * born) * low, z + sin(a) * (w + o) + cos(a) * side, (2.3f - j * 0.26f) * (0.3f + 0.7f * low) * (0.7f + 0.6f * rnd(i * 5 + j, 9)) * (0.4f + 0.6f * born), i * 3 + j, born * left * (1 - j * 0.07f), rnd(i * 5 + j, 10) < 0.45f ? SOOT : rnd(i * 5 + j, 11) < 0.35f ? PLUM : WHITE); }
            ember(m, x * 0.96f, G + 0.35f + 0.3f * sin(t * 0.3f + i), z * 0.96f, 0.45f * born * left, t * 0.1f + i);
            float q = frac(t * 0.018f + rnd(i, 2)); ember(m, x * (1 - 0.2f * q), G + 0.5f + 9 * q * born, z * (1 - 0.2f * q), 0.16f * born * left * (1 - q), t * 0.2f + i); }
        for (int i = 0; i < 14; i++) { float a = i * TAU / 14 + t * 0.02f; curl(m, cos(a) * R * 0.85f, G + 0.4f, sin(a) * R * 0.85f, a + 2.1f, 7, 2.5f + 3 * rnd(i, 3), 0.55f, t, i, left * rise); }
        if (e < 0) { for (int i = 0, k = m.some(30, 20); i < k; i++) { float d = 17 * (float) Math.sqrt((i + 0.5f) / k), a = i * 2.4f + t * 0.01f; puff(m, cos(a) * d, G + 0.2f, sin(a) * d, 1.4f * rise, i, left * rise * 0.9f, DIM); } return; }
        for (int i = 0, k = m.some(40, 26); i < k; i++) { float a = i * 2.4f, d = 6 + 14 * ease(e / 16) * (0.3f + 0.7f * rnd(i, 4)); puff(m, cos(a) * d, G + (0.8f + 2.5f * rnd(i, 5)) * low, sin(a) * d, 1.8f * low, i, left * (1.1f - e / 70f), i % 3 == 0 ? PLUM : WHITE); }
        for (int i = 0; i < 16; i++) { float a = i * TAU / 16, d = 6 + 9 * ease(e / 12); ember(m, cos(a) * d, G + 0.5f, sin(a) * d, 0.8f * (1 - smooth((e - 10) / 30)) * left, a); }
        clods(m, 0, 0, e, 26, 18, 8, 8, 3, 0.35f, 3);
    }
}
