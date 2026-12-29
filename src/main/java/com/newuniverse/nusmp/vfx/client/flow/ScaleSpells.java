package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Scale Magic: golden balances whose pans level every magic; court weights that fall, seals of teal light, a judge's gavel. */
final class ScaleSpells extends MagicArt {
    private static final String[] PAGES = {"attribute_bolt", "attribute_cut", "attribute_field", "attribute_domain", "attribute_guard", "scale_volley", "scale_serpent", "scale_shield", "scale_mail", "scale_tide",
        "scale_dart", "scale_slide", "scale_cyclone", "scale_dragon_tail", "scale_reef", "ultimate_scale"};
    private static final int BOLT = 0, CUT = 1, FIELD = 2, DOMAIN = 3, GUARD = 4, VOLLEY = 5, SERPENT = 6, SHIELD = 7, MAIL = 8, TIDE = 9, DART = 10, SLIDE = 11, CYCLONE = 12, TAIL = 13, REEF = 14, ULTIMATE = 15;
    private static final float W0 = 192, W1 = 448;
    private static PaintFigure fg(String s) { return new PaintFigure("scale_" + s, picture("magic_kit_scale")); }
    private static final PaintFigure GAVEL = fg("gavel"), BLOCK = fg("block"), WEIGHT = fg("weight"), COLUMN = fg("column"), WYRM = fg("wyrmhead"), SEG = fg("seg"), WING = fg("wing"), KITE = fg("kite"), POST = fg("post"), BEAM = fg("beam"), PAN = fg("pan");
    private static final int GOLD = 0xFFFFD85A, PALE = 0xFFFFF4C0, TEAL = 0xFF63E8D8, VIOLET = 0xFFB070FF;
    private static final int G_PLATE = 0, G_DARK = 32, MARBLE = 64, LIT = 96, FOE = 128, SEAL = 160;
    @Override String[] pages() { return PAGES; }
    @Override boolean turns(int spell) { return spell == GUARD || spell == MAIL; }
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        G = -1.5f; if (len < 0.6f) { small(m, HX, HY, HZ, t, dur); return true; }
        switch (spell) { case BOLT -> bolt(m, t, dur, len); case CUT -> cut(m, t, dur, len); case VOLLEY -> volley(m, t, dur, len); case DART -> dart(m, t, dur, len); case SLIDE -> { G = -0.98f; slide(m, t, dur); OwnEye.ahead(m, 0, len, 1.6f); } case TAIL -> tail(m, t, dur, len); default -> { return false; } } return true;
    }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        G = 0.02f;
        if (dur <= 22.5f && r < 1.79f) { seal(m, 0, 0, 0.9f * out(t, dur, 6), t * 0.1f, out(t, dur, 6)); return true; }   // the cast circle every cast sends to the feet
        switch (spell) { case FIELD -> field(m, t, dur, Math.max(3, Math.min(7, r))); case DOMAIN -> domain(m, t, dur, Math.max(3.5f, Math.min(9, r))); case SERPENT -> serpent(m, t, dur); case SHIELD -> shield(m, t, dur);
            case TIDE -> tide(m, t, dur, Math.max(4, Math.min(9, r))); case CYCLONE -> cyclone(m, t, dur, Math.max(3.5f, Math.min(7, r))); case REEF -> reef(m, t, dur, Math.max(4, Math.min(8, r))); case ULTIMATE -> judgement(m, t, dur); default -> { return false; } } return true;
    }
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        G = -0.97f;
        switch (spell) { case BOLT -> boltHit(m, t, dur); case GUARD -> guard(m, t, dur); case VOLLEY -> volleyHit(m, t, dur); case MAIL -> mail(m, t, dur); case DART -> regulate(m, t, dur); default -> { return false; } } return true;
    }
    @Override float blow(int spell, float dur) { return switch (spell) { case ULTIMATE -> dur > 200 ? 160 : -1; default -> -1; }; }
    static final int WHITE = 0xFFFFFFFF, DUST = 0xFF8E7F70, MUD = 0xFF5A4238, SOIL = 0xFF6B4A32, TURF = 0xFF5C8A3A;
    static final float TAU = 6.2832f, PI = 3.1416f;
    static final int KIT = picture("magic_kit_scale");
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
    // ---------------------------------------------------------------- shared shapes
    private static float out(float t, float dur, float fade) { return 1 - smooth((t - dur + fade) / fade); }
    private static float pop(float t) { if (t <= 0) return 0; if (t >= 1) return 1; float u = t - 1; return 1 + 2.7f * u * u * u + 1.7f * u * u; }
    private static void fig(MagicMesh m, PaintFigure f, float x, float y, float z, float s, float yaw, float tip) { if (s > 0.003f) { f.draw(m, x, y, z, s, yaw, tip, -999, 999, 0.1f, WHITE); PaintFigure.rest(); } }
    private static void gem(MagicMesh m, float x, float y, float z, float half, float a, int swatch) {
        half *= debris(m, x, y, z); if (half < 0.012f) return; float c = cos(a) * half, s = sin(a) * half;
        for (int f = 0; f < 8; f++) { int k = f % 4; float ax = k == 0 ? c : k == 1 ? -s : k == 2 ? -c : s, az = k == 0 ? s : k == 1 ? c : k == 2 ? -s : -c, bx = k == 0 ? -s : k == 1 ? -c : k == 2 ? s : c, bz = k == 0 ? c : k == 1 ? -s : k == 2 ? -c : s, h = (f < 4 ? 1.7f : -1.7f) * half;
            float[] q = Q; q[0] = x + ax; q[1] = y; q[2] = z + az; q[5] = x + bx; q[6] = y; q[7] = z + bz; q[10] = x; q[11] = y + h; q[12] = z; q[15] = x; q[16] = y + h; q[17] = z;
            for (int v = 0; v < 4; v++) { q[v * 5 + 3] = (swatch + (v == 1 || v == 2 ? 31.5f : 0.5f)) / 512; q[v * 5 + 4] = (448 + (v > 1 ? 31.5f : 0.5f)) / 512; C[v] = shade(WHITE, f < 4 ? 1 - 0.12f * k : 0.7f - 0.08f * k); }
            m.face(KIT, false, Q, C); }
    }
    /** A flat ring of plates on the ground, with a swatch on it. */
    private static void band(MagicMesh m, float x, float y, float z, float r, float wide, int n, int swatch, float turn, float left) {
        if (r < 0.05f || left <= 0.02f) return; n = m.some(n, n / 2);
        for (int i = 0; i < n; i++) { float a = turn + TAU * i / n, b = turn + TAU * (i + 0.86f) / n;
            for (int v = 0; v < 4; v++) { float g = v == 0 || v == 3 ? a : b, d = v < 2 ? r : r + wide; Q[v * 5] = x + cos(g) * d; Q[v * 5 + 1] = y; Q[v * 5 + 2] = z + sin(g) * d; Q[v * 5 + 3] = (swatch + (v == 0 || v == 3 ? 0.5f : 31.5f)) / 512; Q[v * 5 + 4] = (448 + (v < 2 ? 0.5f : 31.5f)) / 512; C[v] = alpha(WHITE, left); }
            m.face(KIT, false, Q, C); }
    }
    /** The court's seal: two teal rings, a turning square of gold and a light in the middle. */
    private static void seal(MagicMesh m, float x, float z, float r, float turn, float left) {
        if (r < 0.1f) return; band(m, x, G + 0.015f, z, r, r * 0.08f, 24, SEAL, turn, left); band(m, x, G + 0.02f, z, r * 0.72f, r * 0.05f, 16, G_PLATE, -turn, left);
        band(m, x, G + 0.025f, z, r * 0.5f, r * 0.05f, 4, G_PLATE, turn * 1.6f, left);
    }
    /** A chain of gold links from a to b, sagging by {@code sag}. */
    private static void chain(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float sag, float size, int n) {
        n = m.some(n, n / 2); for (int i = 0; i <= n; i++) { float f = i / (float) n; gem(m, x0 + (x1 - x0) * f, y0 + (y1 - y0) * f - sag * sin(PI * f), z0 + (z1 - z0) * f, size * (i % 2 == 0 ? 1 : 0.65f), i * 0.8f, G_PLATE); }
    }
    /** The pivot of a standing balance is {@code 62 * s} over its foot; the pans' ends are {@code 30 * s} to each side. Yaw 0: the beam lies along x. */
    private static void beam(MagicMesh m, float x, float y, float z, float s, float yaw, float tilt) {
        PaintFigure.rest(); PaintFigure.bend(0, 0, 0, tilt); fig(m, BEAM, x, y, z, s, yaw, 0);
        for (int a = -1; a <= 1; a += 2) { float d = a * 30 * s * cos(tilt); fig(m, PAN, x + cos(yaw) * d, y + a * 30 * s * sin(tilt), z - sin(yaw) * d, s, yaw, 0); }
    }
    private static void balance(MagicMesh m, float x, float y, float z, float s, float yaw, float tilt) { fig(m, POST, x, y, z, s, yaw, 0); beam(m, x, y + 62 * s, z, s, yaw, tilt); }
    /** Where a pan's dish is, to lay something in it: side -1 or 1. */
    private static float panX(float x, float s, float yaw, float tilt, int a) { return x + cos(yaw) * a * 30 * s * cos(tilt); }
    private static float panY(float y, float s, float tilt, int a) { return y + a * 30 * s * sin(tilt) - 30 * s; }
    private static float panZ(float z, float s, float yaw, float tilt, int a) { return z - sin(yaw) * a * 30 * s * cos(tilt); }
    /** A court weight that drops from {@code high} and strikes at {@code T} ticks: dust, a seal, clods. */
    private static void fall(MagicMesh m, float x, float z, float t, float T, float high, float s, float stay, int salt) {
        if (t < 0) return; float q = clamp(t / T), e = t - T, left = 1 - smooth((t - stay + 6) / 6); if (left <= 0) return;
        fig(m, WEIGHT, x, G + high * (1 - q * q), z, s * left * pop(t / 3), salt * 0.9f + (q < 1 ? t * 0.2f : T * 0.2f), 0);
        if (q < 1) m.streak(STREAK, true, x, G + high * (1 - q * q) + 26 * s, z, 0, 26 * s + high * q * 0.4f, 0, 8 * s, alpha(GOLD, 0), alpha(GOLD, 0.4f));
        if (e >= 0) { seal(m, x, z, 26 * s * pop(e / 3), salt + e * 0.05f, left * (1 - e / (stay + 1))); clods(m, x, z, e, 12, 5, 9 * s, 16 * s, 0.7f, 2.4f * s, salt); ringDust(m, x, z, 16 * s, e, 9, 5, salt); if (e < 6) m.wave(x, G + 0.1f, z, 0, 1, 0, 34 * s, e / 6, GOLD); }
    }
    private static void small(MagicMesh m, float x, float y, float z, float t, float dur) {
        float on = pop(t / 4) * out(t, dur, 6); if (on < 0.05f) return; beam(m, x, y + 0.2f, z, 0.008f * on, PI / 2, 0.3f * sin(t * 0.4f) * (1 - clamp(t / dur))); for (int i = 0; i < 4; i++) { float a = i * PI / 2 + t * 0.2f; gem(m, x + cos(a) * 0.22f, y + 0.1f, z + sin(a) * 0.22f, 0.025f * on, a, LIT); }
    }
    // ---------------------------------------------------------------- casts (eye at 0, along +x, ground G)
    /** Scale Bolt: the judge's weight, flung spinning from the hand, teal rings coming off it. */
    private static void bolt(MagicMesh m, float t, float dur, float len) {
        float end = Math.max(5, len), go = clamp((t - 3) / (dur - 6)), left = out(t, dur, 3), x = 1.6f + (end - 1.6f) * go, y = -0.55f + sin(PI * go) * 1.1f - 0.2f * go, s = 0.045f * pop(t / 3);
        fig(m, WEIGHT, x, y - 12 * s, 0, s * left, t * 0.55f, go > 0 ? t * 0.3f : 0);
        for (int i = 1; i <= 5; i++) { float g = go - i * 0.085f; if (g <= 0) continue; float px = 1.6f + (end - 1.6f) * g, py = -0.55f + sin(PI * g) * 1.1f - 0.2f * g; m.wave(px, py, 0, 1, 0, 0, 0.7f - 0.08f * i, 0.25f + i * 0.1f, i % 2 == 0 ? TEAL : GOLD); gem(m, px, py + 0.3f * sin(i * 2 + t), 0.3f * cos(i * 2 + t), 0.07f * left, t + i, i % 2 == 0 ? LIT : G_PLATE); }
        if (t < 8) for (int i = 0; i < 8; i++) { float a = i * PI / 4 + t * 0.3f, d = 0.3f + 0.12f * t; gem(m, 2.1f, -0.55f + sin(a) * d, cos(a) * d, 0.06f * (1 - t / 8), a, G_PLATE); }
    }
    /** The weight strikes: it crushes down, the ground seals it in, and a small balance over it tips right over. */
    private static void boltHit(MagicMesh m, float t, float dur) {
        float left = out(t, dur, 6); fall(m, 0, 0, t, 4, 2.6f, 0.06f, dur, 3);
        float e = t - 4; if (e < 0) return; beam(m, 0, 2.0f, 0, 0.02f * pop(e / 4) * left, 0, -0.55f * pop(e / 6)); m.wave(0, 0.3f, 0, 0, 1, 0, 2.6f, e / 9, TEAL);
    }
    /** Scale Cut: a golden balance beam as long as a lance drives out, hangs level, then tips and sweeps down. */
    private static void cut(MagicMesh m, float t, float dur, float len) {
        float end = Math.max(6, Math.min(len, 14)), go = ease(t / 6), tip = ease((t - 8) / 5), left = out(t, dur, 5); float x = 1.8f + (end - 2.2f) * go;
        float s = 0.075f * pop(t / 4) * left, tilt = 0.15f * sin(t * 0.7f) * (1 - tip) - 1.15f * tip;
        beam(m, x, 0.55f - 0.55f * tip, 0, s, PI / 2, tilt);
        for (int i = 0; i < 9; i++) { float f = i / 9f; if (f * end < x) gem(m, 1.6f + f * (x - 1.6f), -0.6f + 0.9f * f, 0.25f * sin(i * 2.1f + t * 0.3f), 0.08f * left * (1 - tip * 0.6f), t * 0.4f + i, i % 3 == 0 ? SEAL : G_PLATE); }
        if (tip > 0) for (int k = 0; k < 2; k++) { float side = k == 0 ? -1 : 1; for (int i = 0; i < 14; i++) { float f = i / 13f, a = -1.15f * ease((t - 8) / 5 - f * 0.5f); gem(m, x - 0.15f - 0.1f * k, 0.55f + side * 2.2f * sin(a) * (0.5f + f * 0.5f), side * 2.2f * cos(a) * (0.5f + f * 0.5f), 0.09f * (1 - smooth((t - 14) / 6)) * f, a * 3, k == 0 ? LIT : SEAL); } }
        float e = t - 12; if (e >= 0) { m.wave(x, -0.3f, 0, 1, 0, 0, 3.2f, e / 8, GOLD); clods(m, x, -2.0f, e, 14, 12, 0.3f, 1.6f, 1.1f, 0.14f, 4); ringDust(m, x, -2, 1.4f, e, 10, 8, 3); seal(m, x, -2, 1.6f * pop(e / 3), e * 0.1f, 1 - e / (dur - 11)); }
    }
    /** Weight Volley: five weights lift into a fan over the hand and go one after another. */
    private static void volley(MagicMesh m, float t, float dur, float len) {
        float end = Math.max(5, len);
        for (int i = 0; i < 5; i++) { float a = (i - 2) * 0.55f, hang = 3 + i * 1.4f, go = clamp((t - hang) / Math.max(4, dur - 10)), x = 2.4f + (end - 2.4f) * go * go, up = pop((t - i * 0.5f) / 4);
            float y = -0.35f + 0.9f * cos(a) * (1 - go) + 0.1f * sin(t * 0.5f + i), z = 1.7f * sin(a) * (1 - go);
            if (go >= 1) continue; fig(m, WEIGHT, x, y - 0.25f, z, 0.022f * up, t * 0.3f + i, go * 4);
            if (go > 0) m.streak(STREAK, true, x - 1.6f, y, z, 1.6f, 0, 0, 0.3f, alpha(GOLD, 0), alpha(GOLD, 0.5f)); else { gem(m, x, y - 0.5f, z, 0.05f * up, t * 0.4f, SEAL); } }
    }
    private static void volleyHit(MagicMesh m, float t, float dur) {
        for (int i = 0; i < 3; i++) { float a = i * 2.3f; fall(m, i == 0 ? 0 : cos(a) * 0.9f, i == 0 ? 0 : sin(a) * 0.9f, t - i * 2, 3, 2.2f, 0.035f, dur - i * 2, i + 5); }
    }
    /** Scale Regulate, the cast: a small weight darts out trailing a fine chain back to the hand. */
    private static void dart(MagicMesh m, float t, float dur, float len) {
        float end = Math.max(5, len), go = ease(t / 8), left = out(t, dur, 5), x = 1.5f + (end - 1.5f) * go, y = -0.4f + 0.3f * go;
        fig(m, WEIGHT, x, y - 0.18f, 0, 0.016f * pop(t / 3) * left, t * 0.6f, 0);
        chain(m, HX, HY - 0.15f, HZ, x - 0.3f, y, 0, 0.5f * (1 - go) + 0.15f, 0.045f * left, 24);
        m.wave(x, y, 0, 1, 0, 0, 0.8f, clamp((t - 8) / 8), TEAL); beam(m, 1.9f, 0.55f, 0.9f, 0.011f * pop(t / 4) * left, PI / 2, 0.4f - 0.4f * go);
    }
    /** ... and where it lands: a balance stands over the foe, its magic heaped on one pan; weights drop on the other till it hangs level. */
    private static void regulate(MagicMesh m, float t, float dur) {
        float left = out(t, dur, 7), up = pop(t / 5), level = smooth((t - 8) / 9), tilt = 0.5f * (1 - level) + 0.06f * sin(t) * sin(PI * clamp((t - 17) / 8)), s = 0.042f * up * left, y = 2.1f;
        beam(m, 0, y, 0, s, 0, tilt); if (s < 0.01f) return;
        for (int i = 0; i < 4; i++) gem(m, panX(0, s, 0, tilt, 1) + (i - 1.5f) * 0.2f, panY(y, s, tilt, 1) + 0.25f, (i % 2) * 0.2f - 0.1f, (0.16f - 0.02f * i) * (1 - 0.65f * level) * left, t * 0.1f + i, FOE);
        for (int i = 0; i < 3; i++) { float q = clamp((t - 6 - i * 3) / 4); if (q <= 0) continue; float tx = panX(0, s, 0, tilt, -1), ty = panY(y, s, tilt, -1) + 0.05f + 0.18f * i; fig(m, WEIGHT, tx, ty + 2.5f * (1 - q * q), 0, 0.016f * left * (1 - i * 0.15f), i, 0); }
        for (int i = 0; i < 8; i++) { float f = frac(t * 0.05f + i / 8f), a = i * 2.4f; gem(m, cos(a) * 0.55f, G + 0.2f + 1.7f * (1 - f), sin(a) * 0.55f, 0.06f * sin(PI * f) * (1 - level) * left, t * 0.3f, FOE); }
        seal(m, 0, 0, 1.5f * up, t * 0.06f, left); if (t > 17) m.wave(0, 0.2f, 0, 0, 1, 0, 2.4f, (t - 17) / 8, TEAL);
    }
    /** Weightless Step: the weight that held you drops away behind and pale wings of the balance open at your sides. */
    private static void slide(MagicMesh m, float t, float dur) {
        float left = out(t, dur, 5), open = pop(t / 5), flap = 0.25f * sin(t * 0.6f);
        for (int a = -1; a <= 1; a += 2) { PaintFigure.rest(); PaintFigure.bend(0, 0, 0, a * (flap - 0.1f)); fig(m, WING, 3.0f, -0.95f, a * (1.7f + 0.3f * open), 0.026f * open * left, a < 0 ? -PI / 2 - 0.5f : PI / 2 + 0.5f, 0); }
        float q = clamp(t / 7); fig(m, WEIGHT, 2.6f - 1.0f * q, -0.9f - (0.6f - 0.6f * q) - 0.2f * q, 0.9f - 0.9f * q, 0.02f * (1 - smooth((t - 8) / 6)), t * 0.2f, 0);
        if (t > 6) { seal(m, 1.8f, 0, 1.2f * pop((t - 6) / 4), t * 0.1f, left); clods(m, 1.8f, 0, t - 6, 9, 6, 0.3f, 1.1f, 0.5f, 0.09f, 6); }
        for (int i = 0, k = m.some(22, 14); i < k; i++) { float f = frac(t * 0.07f + i / (float) k), a = i * 2.4f; m.streak(STREAK, true, 7 - 6 * f, sin(a) * (0.9f + f), cos(a) * (1.1f + f), -1.4f, 0, 0, 0.05f, alpha(i % 3 == 0 ? TEAL : PALE, 0.8f * left), alpha(PALE, 0)); }
    }
    /** Scale Tail: a chain of weights as long as a wyrm's tail whips round from the side and lays itself down the line. */
    private static void tail(MagicMesh m, float t, float dur, float len) {
        float end = Math.max(8, Math.min(len, 14)), left = out(t, dur, 5); int n = 11; float px = 1.3f, py = -0.9f, pz = 1.2f;
        for (int i = 1; i <= n; i++) { float f = i / (float) n, q = ease((t - 1 - f * 4) / 7); if (t < i * 0.4f) break; float a = 1.7f * (1 - q), d = 1.5f + (end - 1.5f) * f, x = d * cos(a), z = d * sin(a), y = G + 0.45f + (2.0f * sin(PI * f) + 0.3f) * (1 - q) + 0.3f * sin(f * 9 - t * 0.6f) * (1 - q);
            chain(m, px, py, pz, x, y + 0.2f, z, 0.1f, 0.08f * left, 4); fig(m, WEIGHT, x, y - 0.3f, z, (0.018f + 0.022f * f) * left, f * 5 + t * 0.1f, 0); px = x; py = y + 0.2f; pz = z;
            float e = t - 8 - f * 4; if (e >= 0 && i % 2 == 0) { clods(m, x, z, e, 13, 6, 0.3f, 1.0f, 0.8f, 0.11f, i); ringDust(m, x, z, 0.9f, e, 9, 4, i); seal(m, x, z, 0.9f * pop(e / 3), e * 0.1f, left * (1 - e / 14)); } }
        float e = t - 12; if (e >= 0) m.wave(end, G + 0.6f, 0, 0, 1, 0, 2.6f, e / 8, GOLD);
    }
    // ---------------------------------------------------------------- zones (ground 0, the middle at 0)
    /** Scale Field: little balances spring up all over the ground, each tipping until a weight settles it. */
    private static void field(MagicMesh m, float t, float dur, float r) {
        float left = out(t, dur, 8); seal(m, 0, 0, r * pop(t / 6), t * 0.03f, left);
        for (int i = 0, c = m.some(5, 3); i < c; i++) { float a = i * 2.39996f, d = r * (0.55f + 0.45f * (float) Math.sqrt((i + 0.5f) / c)), x = cos(a) * d, z = sin(a) * d, e = t - 3 - d; if (e < 0 || own(m, x, z)) continue;
            float s = (0.017f + 0.005f * rnd(i, 1)) * pop(e / 6) * left, yaw = -a + PI / 2, tilt = 0.6f * cos(e * 0.3f) * (float) Math.exp(-e * 0.05f); balance(m, x, G, z, s, yaw, tilt);
            if (s > 0.008f) for (int k = -1; k <= 1; k += 2) gem(m, panX(x, s, yaw, tilt, k), panY(G + 62 * s, s, tilt, k) + 0.12f, panZ(z, s, yaw, tilt, k), 5 * s, i + k, k < 0 ? LIT : FOE);
            clods(m, x, z, e, 10, 3, 0.2f, 0.6f, 0.4f, 0.08f, i); }
    }
    /** Scale Domain: eight great weights hang over the rim and slam down together; columns of the court stand up between them. */
    private static void domain(MagicMesh m, float t, float dur, float r) {
        float left = out(t, dur, 7); seal(m, 0, 0, r * pop(t / 5), -t * 0.02f, left);
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + 0.25f; fall(m, cos(a) * r * 0.95f, sin(a) * r * 0.95f, t - 2 - i % 3, 9, 6.5f, 0.045f, dur - 3 - i % 3, i + 1);
            float g = a + TAU / 12, up = pop((t - 13 - i * 0.6f) / 6); if (up > 0) fig(m, COLUMN, cos(g) * r * 1.2f, G - 64 * 0.05f * (1 - up), sin(g) * r * 1.2f, 0.05f * left, -g, 0); }
        float e = t - 12; if (e >= 0) { m.wave(0, G + 0.15f, 0, 0, 1, 0, r * 1.25f, e / 9, GOLD); ringDust(m, 0, 0, r, e, 12, 14, 7);
            if (!own(m, 0, 0)) { fig(m, BLOCK, 0, G, 0, 0.05f * pop(e / 4) * left, 0, 0); float sw = ease((e - 6) / 4); fig(m, GAVEL, 0, G + 0.9f + 2.4f * (1 - sw), 0, 0.05f * pop(e / 4) * left, 0, 0); if (e > 10) m.wave(0, G + 0.6f, 0, 0, 1, 0, 3, (e - 10) / 7, PALE); } }
    }
    /** Scale Guard: three little balances wheel round the body, levelling whatever comes near. */
    private static void guard(MagicMesh m, float t, float dur) {
        float left = out(t, dur, 7), on = pop(t / 6), mine = own(m, 0, 0) ? 1 : 0, d = 1.05f + 0.75f * mine;
        for (int i = 0; i < 3; i++) { float a = i * TAU / 3 + t * 0.09f, x = cos(a) * d, z = sin(a) * d; beam(m, x, 0.75f + 0.12f * mine + 0.1f * sin(t * 0.15f + i), z, 0.0155f * on * left, -a + PI / 2, 0.3f * sin(t * 0.2f + i * 2)); chain(m, x, 0.85f, z, cos(a + TAU / 3) * d, 0.85f, sin(a + TAU / 3) * d, 0.3f, 0.03f * on * left, 10); }
        seal(m, 0, 0, 1.6f * on, -t * 0.05f, left); for (int i = 0; i < 6; i++) { float f = frac(t * 0.025f + i / 6f), a = i * PI / 3 - t * 0.04f; gem(m, cos(a) * d, G + 1.6f * f, sin(a) * d, 0.05f * sin(PI * f) * left, t * 0.2f, SEAL); }
    }
    /** Sea Dragon's Scale Mail: a coat of overlapping gold discs clasps round the body and counterweights hang from chains round the shoulders. */
    private static void mail(MagicMesh m, float t, float dur) {
        float left = out(t, dur, 10), on = pop(t / 8), mine = own(m, 0, 0) ? 1 : 0;
        if (mine == 0) for (int row = 0; row < 4; row++) for (int i = 0; i < 9; i++) { float a = i * TAU / 9 + row * 0.35f + t * 0.01f, d = 0.45f + 0.04f * row + 1.4f * (1 - clamp(t / 8 - row * 0.1f)); gem(m, cos(a) * d, 0.35f - row * 0.24f, sin(a) * d, 0.085f * on * left, -a, G_PLATE); }
        band(m, 0, 0.55f, 0, 0.55f + 0.7f * mine, 0.07f, 16, G_PLATE, t * 0.02f, left);
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + 0.4f + t * 0.025f, d = 1.05f + 0.55f * mine, x = cos(a) * d, z = sin(a) * d, y = G + 0.35f + 0.65f * mine + 0.1f * sin(t * 0.12f + i * 2); chain(m, cos(a) * (0.55f + 0.7f * mine), 0.55f, sin(a) * (0.55f + 0.7f * mine), x, y + 0.34f, z, -0.1f, 0.03f * on * left, 7); fig(m, WEIGHT, x, y, z, 0.0135f * on * left, -a, 0); }
        seal(m, 0, 0, 1.5f * on * (1 - smooth((t - 30) / 20)), t * 0.05f, left); ringDust(m, 0, 0, 1.2f, t - 7, 10, 6, 2);
    }
    /** Rebalance: a great beam comes down overhead crooked, swings level, and a flat ring of gold rolls out from under it. */
    private static void tide(MagicMesh m, float t, float dur, float r) {
        float left = out(t, dur, 7), level = ease((t - 6) / 8), tilt = 0.55f * (1 - level) - 0.1f * sin(PI * clamp((t - 14) / 7)), s = 0.085f * pop(t / 5) * left;
        float mine = own(m, 0, 0) ? 1 : 0; beam(m, 4.5f * mine, G + 4.6f - 1.3f * mine + 1.5f * (1 - clamp(t / 6)), 0, s * (1 - 0.35f * mine), PI / 2, tilt); seal(m, 0, 0, 2.4f * pop(t / 5), t * 0.04f, left);
        float e = t - 14; if (e < 0) { for (int i = 0; i < 12; i++) { float a = i * 2.4f + t * 0.1f, d = r * (1 - t / 16); gem(m, cos(a) * d, G + 0.4f + 0.2f * sin(i + t), sin(a) * d, 0.09f, a, i % 2 == 0 ? LIT : FOE); } return; }
        for (int k = 0; k < 3; k++) { float q = (e - k * 2.5f) / 12; if (q < 0 || q > 1) continue; float d = 0.8f + (r - 0.8f) * ease(q); band(m, 0, G + 0.35f - k * 0.1f, 0, d, 0.55f - 0.3f * q, 34, k == 1 ? SEAL : G_PLATE, k * 0.3f + q, 1 - q * q);
            if (k == 0) for (int i = 0; i < 18; i++) { float a = i * TAU / 18; gem(m, cos(a) * d, G + 0.5f + 0.4f * sin(PI * q), sin(a) * d, 0.16f * (1 - q), a, i % 2 == 0 ? LIT : G_PLATE); } }
        ringDust(m, 0, 0, r * 0.8f, e, 14, 18, 3);
    }
    /** Weight Cyclone: weights on their chains whirl round the ring, wider and wider, then are let fly and strike. */
    private static void cyclone(MagicMesh m, float t, float dur, float r) {
        float left = out(t, dur, 7), let = 16, spin = Math.min(t, let) * 0.32f + Math.min(t, let) * Math.min(t, let) * 0.008f; seal(m, 0, 0, r * 0.6f * pop(t / 6), -spin * 0.4f, left);
        for (int i = 0; i < 7; i++) { float a = i * TAU / 7 + spin, d = 1.2f + (r - 1.6f) * ease(Math.min(t, let) / let), y = G + 0.9f + 0.5f * sin(i * 2 + t * 0.3f);
            if (t < let) { float x = cos(a) * d, z = sin(a) * d; fig(m, WEIGHT, x, y - 0.35f, z, 0.03f * pop(t / 4), a * 2, 0); chain(m, cos(a - 0.5f) * 0.9f, G + 1.0f, sin(a - 0.5f) * 0.9f, x, y, z, 0.1f, 0.05f, 9); m.wave(x, y, z, 0, 1, 0, 0.7f, 0.5f, GOLD); }
            else { float q = clamp((t - let) / 5), far = d + 2.2f * q, x = cos(a + q * 0.4f) * far, z = sin(a + q * 0.4f) * far, e = t - let - 5; fig(m, WEIGHT, x, y - 0.35f + (G - y + 0.35f) * q * q, z, 0.03f * left, a * 2, 0);
                if (e >= 0) { clods(m, x, z, e, 12, 5, 0.3f, 0.9f, 0.7f, 0.11f, i); ringDust(m, x, z, 0.9f, e, 9, 4, i); seal(m, x, z, 0.9f * pop(e / 3), e * 0.1f, left); } } }
        for (int i = 0, k = m.some(16, 10); i < k; i++) { float a = i * TAU / k + spin * 1.4f, d = r * (0.3f + 0.65f * rnd(i, 4)); dust(m, cos(a) * d, G + 0.2f + 0.4f * rnd(i, 5), sin(a) * d, 0.35f, i, 0.45f * left * clamp(t / 8)); }
    }
    /** Scale Serpent: a wyrm of linked golden discs rears out of a seal, sways and strikes. */
    private static void serpent(MagicMesh m, float t, float dur) {
        float left = out(t, dur, 7), rise = ease(t / 10), bite = ease((t - 16) / 3) * (1 - smooth((t - 23) / 6)), off = own(m, 0, 0) ? 3.0f : 0, z0 = off * 0.6f; int n = 10; seal(m, 2 + off, z0, 1.8f * pop(t / 5), t * 0.05f, left);
        for (int i = 0; i < n; i++) { float f = i / (float) n, a = f * 7 + t * 0.14f, x = off + 0.9f + 1.4f * f + sin(a) * 0.55f * (1 - f) + 2.3f * bite * f * f, y = G + 0.2f + 3.0f * rise * (float) Math.pow(f, 0.85f) - 1.3f * bite * f * f, z = z0 * (1 - f * bite) + cos(a) * 0.55f * (1 - f);
            fig(m, SEG, x, y, z, (0.062f - 0.025f * f) * pop((t - i * 0.4f) / 3) * left, PI / 2 + 0.4f * sin(a), -0.5f * (1 - f)); }
        float hx = off + 2.45f + 2.4f * bite, hy = G + 0.25f + 3.0f * rise - 1.35f * bite; PaintFigure.bend(1, 0.35f + 0.2f * sin(t * 0.4f) - 0.55f * smooth((t - 18) / 2), 0, 0); fig(m, WYRM, hx, hy, z0 * (1 - bite), 0.066f * pop((t - 3) / 4) * left, PI / 2, 0.15f * bite);
        clods(m, 2 + off, z0, t, 14, 8, 0.6f, 1.2f, 0.9f, 0.14f, 3); if (t > 19) m.wave(hx + 0.9f, hy, 0, 1, 0, 0, 1.8f, (t - 19) / 7, GOLD);
    }
    /** Scale Shield: the law's kite shield stands before you, gold discs wheeling round its edge. Drawn 1.9 ahead of the caster. */
    private static void shield(MagicMesh m, float t, float dur) {
        float left = out(t, dur, 7), on = pop(t / 5), x = 1.9f - 0.9f * (1 - clamp(t / 5));
        float mine = own(m, 0, 0) ? 1 : 0; fig(m, KITE, x + 0.9f * mine, G + 1.15f - 0.6f * mine, 0, (0.034f - 0.014f * mine) * on * left, PI / 2, 0);
        for (int i = 0; i < 10; i++) { float a = i * TAU / 10 + t * 0.08f, d = 1.35f + 0.1f * sin(t * 0.3f + i); gem(m, x - 0.1f, G + 1.15f + sin(a) * d * 1.1f, cos(a) * d, 0.1f * pop((t - i * 0.4f) / 4) * left, a, i % 2 == 0 ? G_PLATE : SEAL); }
        seal(m, x, 0, 1.2f * on, t * 0.06f, left); if (t < 12) m.wave(x + 0.2f, G + 1.15f, 0, 1, 0, 0, 2.4f, t / 12, GOLD);
    }
    /** Scale Dominate: a winged balance wider than a house hangs overhead; chains lash down on the ring and drag its magic up into one pan, where it is crushed. */
    private static void reef(MagicMesh m, float t, float dur, float r) {
        float left = out(t, dur, 9), up = pop(t / 8), y = G + 6.2f, crush = smooth((t - 18) / 8), tilt = -0.35f * sin(PI * clamp((t - 8) / 22)), s = 0.08f * up * left;
        for (int a = -1; a <= 1; a += 2) { PaintFigure.rest(); PaintFigure.bend(0, 0, 0, a * 0.22f * sin(t * 0.2f)); fig(m, WING, 0, y + 0.2f, a * 2.4f * up, 0.11f * up * left, a < 0 ? PI / 2 : -PI / 2, 0); }
        beam(m, 0, y, 0, s, PI / 2, tilt); seal(m, 0, 0, r * pop(t / 7), t * 0.025f, left); if (s < 0.02f) return;
        float pz = panZ(0, s, PI / 2, tilt, 1), py = panY(y, s, tilt, 1) + 0.2f;
        for (int i = 0; i < 7; i++) { float a = i * TAU / 7 + 0.3f, x = cos(a) * r * 0.85f, z = sin(a) * r * 0.85f, q = ease((t - 6 - i) / 5); if (q <= 0) continue; chain(m, 0, y - 0.4f, 0, x * q, y - 0.4f + (G + 0.2f - y + 0.4f) * q, z * q, 0.5f * (1 - q), 0.07f * left, 14);
            if (q >= 1) { seal(m, x, z, 0.8f, -t * 0.1f, left); float f = frac((t - 11 - i) * 0.06f); gem(m, x * (1 - f), G + 0.3f + (py - G - 0.3f) * f + sin(PI * f) * 0.8f, z + (pz - z) * f, 0.17f * left * (1 - crush * 0.6f), t * 0.3f + i, FOE); } }
        for (int i = 0; i < 5; i++) gem(m, (i % 2) * 0.3f - 0.15f, py + 0.1f, pz + (i - 2) * 0.22f * (1 - crush * 0.7f), 0.2f * clamp((t - 12 - i) / 5) * (1 - crush) * left, i, FOE);
        fall(m, 0, pz, t - 18, 4, 2.0f, 0, 1, 1); if (t > 22) { m.wave(0, py, pz, 0, 1, 0, 2.6f, (t - 22) / 8, VIOLET); float d = (t - 22) * 0.35f; for (int i = 0; i < 12; i++) { float a = i * 2.4f; gem(m, cos(a) * d, py + 1.2f * sin(a * 3) * d * 0.4f - (t - 22) * (t - 22) * 0.012f, pz + sin(a) * d, 0.11f * left * (1 - smooth((t - 30) / 8)), t, FOE); } }
    }
    /** Judgement Scale: a balance as tall as a tower is raised over the field. The guilty pan sinks; weights rain under it; at the verdict the gavel falls. */
    private static void judgement(MagicMesh m, float t, float dur) {
        float left = out(t, dur, 30), rise = ease((t - 10) / 70), blow = t - 160, mine = own(m, 0, 0) ? 1 : 0;
        float s = 0.3f * left, tilt = 0.22f * sin((t - 80) * 0.09f) * smooth((t - 80) / 20) * (1 - smooth((t - 130) / 10)) - 0.38f * ease((t - 135) / 24), fx = 13, bx = fx + 2.5f * mine;
        seal(m, 0, 0, 16 * pop(t / 40), t * 0.008f, left); if (s > 0.02f) balance(m, bx, G - 62 * s * (1 - rise), 0, s, PI / 2, tilt);
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + 0.52f, up = ease((t - 20 - i * 5) / 16); if (up > 0) { fig(m, COLUMN, cos(a) * 15, G - 64 * 0.13f * (1 - up), sin(a) * 15, 0.13f * left, -a, 0); clods(m, cos(a) * 15, sin(a) * 15, t - 20 - i * 5, 18, 5, 0.9f, 1.8f, 1.4f, 0.3f, i + 20); } }
        for (int i = 0, k = m.some(9, 7); i < k; i++) { float a = i * 2.39996f, d = 3.5f + 9 * rnd(i, 2); if (mine == 0 || cos(a) < 0.5f || d > 9) fall(m, cos(a) * d, sin(a) * d, t - 70 - i * 7, 10, 11, 0.075f, dur - 90 - i * 7, i + 30); }
        if (t > 60 && blow < 0) for (int i = 0, k = m.some(20, 14); i < k; i++) { float f = frac((t - 60) * 0.012f + i / (float) k), a = i * 2.4f, d = 12 * rnd(i, 7) + 2; gem(m, cos(a) * d, G + 8 * f, sin(a) * d, 0.2f * sin(PI * f), t * 0.1f + i, i % 2 == 0 ? FOE : LIT); }
        if (t > 120) { float sw = ease((t - 148) / 12), d = mine > 0 ? 11 : 0; fig(m, BLOCK, d, G, 0, (0.14f - 0.05f * mine) * pop((t - 120) / 10) * left, 0, 0); fig(m, GAVEL, d, G + 2.6f + 8 * (1 - sw), 0, (0.14f - 0.05f * mine) * pop((t - 122) / 10) * left, 0, 0); }
        if (blow >= 0) { for (int k = 0; k < 3; k++) { float q = (blow - k * 5) / 26; if (q >= 0 && q < 1) band(m, 0, G + 0.3f, 0, 2 + 15 * ease(q), 1.4f * (1 - q) + 0.2f, 30, k == 1 ? SEAL : G_PLATE, k, 1 - q * q); }
            m.wave(0, G + 0.5f, 0, 0, 1, 0, 17, blow / 18, PALE); ringDust(m, 0, 0, 12, blow, 24, 24, 9); clods(m, 0, 0, blow, 30, 24, 3, 9, 3.6f, 0.3f, 11);
            for (int i = 0; i < 12; i++) { float a = i * TAU / 12, d = 4 + 11 * ease(blow / 14); gem(m, cos(a) * d, G + 0.5f + 5 * sin(PI * clamp(blow / 30)), sin(a) * d, 0.4f * (1 - smooth((blow - 20) / 25)), a + t * 0.1f, i % 2 == 0 ? G_PLATE : LIT); } }
    }
}
