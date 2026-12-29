package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Eye Magic: enchantments cast through the caster's own eyes: great rose-and-gold eyes that open, look and shut, rings of gaze, gaze mirrors. */
final class EyeSpells extends MagicArt {
    private static final String[] PAGES = {"eye_strike", "piercing_glance", "seeker_eyes", "mark_of_sight", "blinding_flash", "evil_eye", "keen_sight", "iris_ward", "sight_step", "field_of_eyes", "reflect_iris", "all_seeing_eye", "hypnotic_gaze", "dazzle_sweep", "silencing_gaze", "watchful_circle", "ultimate_eye"};
    private static final int STRIKE = 0, GLANCE = 1, SEEK = 2, MARK = 3, FLASH = 4, EVIL = 5, KEEN = 6, WARD = 7, STEP = 8, FIELD = 9, REFLECT = 10, ALL = 11, HYPNO = 12, DAZZLE = 13, SILENCE = 14, WATCH = 15, ULTIMATE = 16;
    private static final float W0 = 192, W1 = 448;
    private static PaintFigure fg(String s) { return new PaintFigure("eye_" + s, picture("magic_kit_eye")); }
    private static final PaintFigure ORB = fg("white"), UP = fg("up"), LOW = fg("low"), IRIS = fg("iris"), SHUT = fg("shut"), MINI = fg("mini"), MIRROR = fg("mirror");
    private static final int PALE = 0xFFFFF4FA, ROSE = 0xFFFF9AC4, GOLDC = 0xFFFFD465;
    private static final int S_GOLD = 0, S_ROSE = 32, S_PLUM = 64, S_LIT = 96, S_PALE = 128;
    @Override String[] pages() { return PAGES; }
    @Override boolean turns(int spell) { return spell == KEEN; }
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        G = -1.5f; if (len < 0.6f) { if (spell == KEEN) keen(m, t, dur); else small(m, t, dur); return true; }
        switch (spell) { case STRIKE -> lance(m, t, dur, len); case GLANCE -> glance(m, t, dur, len); case SEEK -> seek(m, t, dur, len); case MARK -> brand(m, t, dur, len); case FLASH -> flash(m, t, dur, len);
            case EVIL -> stare(m, t, dur, len); case STEP -> { step(m, t, dur, len); if (OwnEye.arrived(m, len)) { OwnEye.ahead(m, 0, len, 1.6f); for (int i = 1, n = m.quads() * 12; i < n; i += 3) m.pos[i] -= 0.7f; } } case REFLECT -> glint(m, t, dur, len); case HYPNO -> hypno(m, t, dur, len); case DAZZLE -> sweep(m, t, dur, len); case SILENCE -> hush(m, t, dur, len); default -> { return false; } } return true;
    }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        G = 0.02f;
        if (dur <= 22.5f && r < 1.79f) { seal(m, t, dur); return true; }
        switch (spell) { case WARD -> ward(m, t, dur, Math.max(2.5f, Math.min(5, r))); case FIELD -> field(m, t, dur, Math.max(3, Math.min(8, r))); case REFLECT -> mirrors(m, t, dur, Math.max(4, Math.min(8, r)));
            case ALL -> allZone(m, t, dur, Math.max(6, Math.min(12, r))); case WATCH -> watch(m, t, dur, Math.max(3, Math.min(8, r))); case ULTIMATE -> thousand(m, t, dur); default -> { return false; } } return true;
    }
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        G = -0.97f;
        switch (spell) { case STRIKE -> struck(m, t, dur); case GLANCE -> pierced(m, t, dur); case SEEK -> popped(m, t, dur); case MARK -> marked(m, t, dur); case EVIL -> cursed(m, t, dur); case KEEN -> keen(m, t, dur);
            case WARD -> turned(m, t, dur); case STEP -> arrive(m, t, dur); case REFLECT -> refrain(m, t, dur); case ALL -> greatEye(m, t, dur); default -> { return false; } } return true;
    }
    @Override float blow(int spell, float dur) { return switch (spell) { case ULTIMATE -> dur > 200 ? 160 : -1; default -> -1; }; }
    // ---------------------------------------------------------------- shared shapes
    static final int WHITE = 0xFFFFFFFF, DUST = 0xFF8E7F70, MUD = 0xFF5A4238, SOIL = 0xFF6B4A32, TURF = 0xFF5C8A3A;
    static final float TAU = 6.2832f, PI = 3.1416f;
    static final int KIT = picture("magic_kit_eye");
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
    /** A ring of plates round x,y,z in the plane of the axes u and v. */
    private static void ring(MagicMesh m, float x, float y, float z, float ux, float uy, float uz, float vx, float vy, float vz, float r, float wide, int n, int swatch, float turn, float left) {
        if (r < 0.05f || left <= 0.02f) return; n = m.some(n, n / 2);
        for (int i = 0; i < n; i++) { float a = turn + TAU * i / n, b = turn + TAU * (i + 0.82f) / n;
            for (int v = 0; v < 4; v++) { float g = v == 0 || v == 3 ? a : b, d = v < 2 ? r : r + wide, c = cos(g) * d, s = sin(g) * d; Q[v * 5] = x + ux * c + vx * s; Q[v * 5 + 1] = y + uy * c + vy * s; Q[v * 5 + 2] = z + uz * c + vz * s; Q[v * 5 + 3] = (swatch + (v == 0 || v == 3 ? 0.5f : 31.5f)) / 512; Q[v * 5 + 4] = (448 + (v < 2 ? 0.5f : 31.5f)) / 512; C[v] = alpha(WHITE, left); }
            m.face(KIT, false, Q, C); }
    }
    private static void flat(MagicMesh m, float x, float y, float z, float r, float wide, int n, int swatch, float turn, float left) { ring(m, x, y, z, 1, 0, 0, 0, 0, 1, r, wide, n, swatch, turn, left); }
    /** An upright ring that faces along x. */
    private static void hoop(MagicMesh m, float x, float y, float z, float r, float wide, int n, int swatch, float turn, float left) { ring(m, x, y, z, 0, 0, 1, 0, 1, 0, r, wide, n, swatch, turn, left); }
    /** A straight bar of light from a to b, {@code wa} half wide at the start and {@code wb} at the end, upright ({@code up}) or flat. */
    private static void beam(MagicMesh m, float ax, float ay, float az, float bx, float by, float bz, float wa, float wb, int swatch, float aa, float ab, boolean up) {
        if (aa <= 0.02f && ab <= 0.02f) return; float dx = bx - ax, dz = bz - az, l = Math.max(1e-3f, (float) Math.sqrt(dx * dx + dz * dz)), sx = up ? 0 : -dz / l, sz = up ? 0 : dx / l, sy = up ? 1 : 0;
        for (int v = 0; v < 4; v++) { boolean end = v == 1 || v == 2; float w = (end ? wb : wa) * (v < 2 ? 1 : -1); Q[v * 5] = (end ? bx : ax) + sx * w; Q[v * 5 + 1] = (end ? by : ay) + sy * w; Q[v * 5 + 2] = (end ? bz : az) + sz * w; Q[v * 5 + 3] = (swatch + (end ? 31.5f : 0.5f)) / 512; Q[v * 5 + 4] = (448 + (v < 2 ? 0.5f : 31.5f)) / 512; C[v] = alpha(WHITE, end ? ab : aa); }
        m.face(KIT, false, Q, C);
    }
    /** An open eye {@code width} blocks across, looking along yaw; {@code open} 0 shut to 1 wide. */
    private static void eye(MagicMesh m, float x, float y, float z, float width, float yaw, float tip, float open) {
        float s = width / 34; if (s < 0.004f) return;
        if (open < 0.3f) { fig(m, SHUT, x, y, z, s, yaw, tip); return; }
        float lift = (open - 1) * 5 * s;
        fig(m, ORB, x, y, z, s, yaw, tip); fig(m, IRIS, x, y, z, s * (0.55f + 0.45f * open), yaw, tip);
        fig(m, UP, x, y + lift * cos(tip), z + lift * sin(tip) * cos(yaw), s, yaw, tip); fig(m, LOW, x, y - lift * cos(tip), z - lift * sin(tip) * cos(yaw), s, yaw, tip);
    }
    private static void mini(MagicMesh m, float x, float y, float z, float width, float yaw, float tip, float open) {
        if (open < 0.3f) fig(m, SHUT, x, y, z, width / 36, yaw, tip); else fig(m, MINI, x, y, z, width / 25 * (0.7f + 0.3f * open), yaw, tip);
    }
    /** Shrinks what would stand right in front of the viewer's own eyes. */
    private static float near(MagicMesh m, float x, float y, float z) { float dx = m.eye(0) - x, dy = m.eye(1) - y, dz = m.eye(2) - z; return clamp(((float) Math.sqrt(dx * dx + dy * dy + dz * dz) - 1.2f) / 2.8f); }
    /** Little diamonds of light thrown from a point. */
    private static void sparks(MagicMesh m, float x, float y, float z, float e, float life, int many, float far, int salt) {
        if (e < 0 || e > life) return; float q = e / life;
        for (int i = 0, k = m.some(many, many / 2); i < k; i++) { float a = i * 2.39996f + salt, up = rnd(i, salt) * 2 - 1, r = far * ease(q) * (0.4f + 0.6f * rnd(i, salt + 1)); gem(m, x + cos(a) * r * (1 - up * up * 0.5f), y + up * r * 0.8f, z + sin(a) * r * (1 - up * up * 0.5f), 0.07f * (1 - q), a + e, i % 3 == 0 ? S_LIT : i % 3 == 1 ? S_GOLD : S_ROSE); }
    }
    // ---------------------------------------------------------------- casts (eye at 0, along +x, ground G)
    private static void small(MagicMesh m, float t, float dur) { float on = pop(t / 4) * out(t, dur, 6); mini(m, HX + 0.2f, HY + 0.15f, HZ, 0.3f * on, PI / 2, 0, 1); }
    /** The circle every cast sends to the feet: a flat iris that dilates once. */
    private static void seal(MagicMesh m, float t, float dur) {
        float left = out(t, dur, 7), o = pop(t / 5);
        flat(m, 0, G + 0.03f, 0, 0.95f * o, 0.09f, 20, S_GOLD, t * 0.05f, left); flat(m, 0, G + 0.035f, 0, 0.45f + 0.2f * sin(t * 0.3f), 0.14f, 12, S_ROSE, -t * 0.08f, left);
    }
    /** Eye Strike: a great eye opens before the face and its iris leaves it as a lance, trailing rings. */
    private static void lance(MagicMesh m, float t, float dur, float len) {
        float end = Math.max(6, len), go = clamp((t - 3) / Math.max(4, dur - 6)), x = 2.2f + (end - 2.2f) * go, y = -0.3f + 0.3f * go, left = out(t, dur, 3);
        float shut = 1 - smooth((t - 7) / 4);
        eye(m, 2.0f, 0.62f, 0, 1.7f * pop(t / 3) * shut, PI / 2, 0, ease(t / 3) * shut + 0.001f);
        if (go <= 0) return;
        fig(m, IRIS, x, y, 0, 0.065f * left, PI / 2, 0);
        fig(m, IRIS, x - 0.55f, y, 0, 0.044f * left, PI / 2, 0); fig(m, IRIS, x - 1.0f, y, 0, 0.028f * left, PI / 2, 0);
        for (int i = 0; i < 3; i++) { float q = go - 0.14f - 0.2f * i; if (q > 0) hoop(m, 2.2f + (end - 2.2f) * q, -0.3f + 0.3f * q, 0, 0.45f + 1.0f * (go - q), 0.09f, 16, i % 2 == 0 ? S_GOLD : S_ROSE, t * 0.2f + i, left * clamp(1 - (go - q) * 1.4f)); }
        for (int i = -1; i <= 1; i += 2) beam(m, Math.max(1.4f, x - 3.5f), y, i * 0.2f, x, y, i * 0.42f, 0.01f, 0.09f, S_LIT, 0, 0.9f * left, true);
    }
    /** Piercing Glance: two slit eyes flash open by the temples and two lines of sight meet on the foe at once. */
    private static void glance(MagicMesh m, float t, float dur, float len) {
        float end = Math.max(5, len), left = out(t, dur, 5), o = ease(t / 2), reach = ease(t / 2);
        for (int i = -1; i <= 1; i += 2) {
            mini(m, 2.5f, 0.2f, i * 1.5f, 0.6f * pop(t / 3) * left, PI / 2, 0, o);
            beam(m, 2.6f, 0.15f, i * 1.4f, 2.6f + (end - 2.6f) * reach, -0.35f, i * 0.04f, 0.075f, 0.02f, S_LIT, left, left, true);
            beam(m, 2.6f, 0.15f, i * 1.4f, 2.6f + (end - 2.6f) * reach, -0.35f, i * 0.04f, 0.13f * left, 0.03f, S_ROSE, 0.55f * left, 0.55f * left, false);
        }
        for (int i = 0; i < 4; i++) { float q = frac(t * 0.13f + i * 0.25f); hoop(m, 2.6f + (end - 2.6f) * q, -0.33f, 0, 0.18f + 0.12f * (1 - q), 0.035f, 10, S_GOLD, t, left * reach); }
    }
    /** Seeker Eyes: four small eyes burst from the hand, spread, look about and close on the mark along curving paths. */
    private static void seek(MagicMesh m, float t, float dur, float len) {
        float end = Math.max(6, len), left = out(t, dur, 3);
        for (int k = 0; k < 4; k++) { float g = clamp((t - 1 - k) / Math.max(5, dur - 6)), a = k * PI / 2 + 0.7f, side = sin(PI * ease(g)) * 1.7f;
            float x = 2.8f + (end - 2.8f) * g * g * (0.55f + 0.45f * g), y = -0.35f + sin(a) * side * 0.7f, z = cos(a) * side + 0.1f * sin(t + k);
            mini(m, x, y, z, 0.62f * pop(t / 4) * left, PI / 2 + 0.35f * sin(t * 0.5f + k * 2), 0, (t + k * 5) % 11 < 1.5f ? 0 : 1);
            for (int i = 1; i <= 6; i++) { float q = g - i * 0.045f; if (q <= 0) continue; float s2 = sin(PI * ease(q)) * 1.7f; gem(m, 2.8f + (end - 2.8f) * q * q * (0.55f + 0.45f * q), -0.35f + sin(a) * s2 * 0.7f, cos(a) * s2, 0.06f * left * (1 - i * 0.13f), t + i, k % 2 == 0 ? S_GOLD : S_ROSE); } }
    }
    /** Mark of Sight, the throw: a small aimed ring that shrinks as it flies to the foe. */
    private static void brand(MagicMesh m, float t, float dur, float len) {
        float end = Math.max(5, len), go = ease(t / Math.max(3, dur - 5)), x = 1.5f + (end - 1.5f) * go, left = out(t, dur, 4);
        mini(m, 1.6f, 0.6f, 0, 0.75f * pop(t / 3) * (1 - smooth((t - 6) / 5)), PI / 2, 0, 1);
        hoop(m, x, -0.35f, 0, 0.75f - 0.35f * go, 0.07f, 14, S_GOLD, t * 0.3f, left); hoop(m, x - 0.01f, -0.35f, 0, 0.35f - 0.15f * go, 0.05f, 8, S_ROSE, -t * 0.4f, left);
        for (int i = 0; i < 4; i++) { float a = i * PI / 2 + t * 0.15f; gem(m, x, -0.35f + sin(a) * (1.0f - 0.45f * go), cos(a) * (1.0f - 0.45f * go), 0.09f * left, a, S_LIT); }
    }
    /** Blinding Flash: a wide eye snaps open above the view and throws a fan of hard light down and ahead. */
    private static void flash(MagicMesh m, float t, float dur, float len) {
        float end = Math.max(6, len), left = out(t, dur, 10), o = ease(t / 3), r = end * ease((t - 2) / 7);
        eye(m, 4.6f, 1.6f, 0, 3.2f * pop(t / 3) * left, PI / 2, 0, o);
        if (t < 2) return;
        for (int i = 0, k = m.some(11, 7); i < k; i++) { float a = -0.95f + 1.9f * i / (k - 1), w = i % 2 == 0 ? 0.34f : 0.14f, fade = left * (1 - smooth((t - 6) / 12));
            beam(m, 4.6f, 1.45f, sin(a) * 0.6f, 4.6f + cos(a) * r, G + 0.06f, sin(a) * r, 0.04f, w, i % 2 == 0 ? S_LIT : S_GOLD, 0.65f * fade, 0.05f * fade, false);
            gem(m, 4.6f + cos(a) * r, G + 0.3f, sin(a) * r, 0.16f * fade, t + i, S_LIT); }
        if (t < 6) m.wave(4.7f, 1.6f, 0, 1, 0, 0, 2.6f, t / 6, PALE);
    }
    /** Evil Eye: a heavy half-shut eye hangs over the hand and narrows while rings of its stare close down on the foe. */
    private static void stare(MagicMesh m, float t, float dur, float len) {
        float end = Math.max(5, len), left = out(t, dur, 6), narrow = 1 - 0.55f * smooth((t - 8) / 14);
        eye(m, 2.4f, 0.85f, 0, 2.0f * pop(t / 4) * left, PI / 2, 0.15f, ease(t / 5) * narrow);
        for (int i = 0, k = 7; i < k; i++) { float q = frac(t * 0.05f + i / (float) k), on = clamp((t - 3) / 6) * left * sin(PI * clamp(q * 0.9f + 0.05f)); if (q * 20 > t - 2) continue;
            float x = 2.6f + (end - 2.6f) * q, y = 0.8f - 1.15f * q; ring(m, x, y, 0, 0, 0, 1, 0, 1, 0, 0.75f - 0.45f * q, 0.11f, 14, i % 2 == 0 ? S_PLUM : S_ROSE, t * 0.1f + i, on); }
        beam(m, 2.6f, 0.75f, 0, end, -0.35f, 0, 0.05f, 0.14f, S_PLUM, 0.8f * left * clamp(t / 6), 0.5f * left * clamp(t / 10), false);
    }
    /** Sight Step: six aperture blades close over the way ahead, and small eyes blink open one after another along the path. */
    private static void step(MagicMesh m, float t, float dur, float len) {
        float end = Math.max(4, len), left = out(t, dur, 6);
        aperture(m, 4.5f, -0.35f, 0, 1.05f * pop(t / 3), ease(t / 5), left * (1 - smooth((t - 6) / 4)));
        for (int i = 0; i < 6; i++) { float x = 2.6f + (end - 2.6f) * i / 5f, e = t - 3 - i * 1.3f; if (e < 0) continue;
            mini(m, x, -0.5f, (i % 2 - 0.5f) * 1.5f, 0.7f * pop(e / 3) * left, PI / 2, 0, e < 7 ? 1 : 0); sparks(m, x, -0.5f, (i % 2 - 0.5f) * 1.5f, e, 8, 4, 0.7f, i); }
        for (int i = 0, k = m.some(14, 9); i < k; i++) { float f = frac(t * 0.12f + i / (float) k), a = i * 2.4f; m.streak(STREAK, true, 1.5f + (end - 1.5f) * f, -0.4f + sin(a) * 0.9f, cos(a) * 1.3f, -1.6f, 0, 0, 0.04f, alpha(ROSE, left), alpha(PALE, 0)); }
    }
    /** An iris diaphragm facing along x: six blades that turn and close as {@code shut} goes to 1. */
    private static void aperture(MagicMesh m, float x, float y, float z, float r, float shut, float left) {
        if (r < 0.05f || left <= 0.03f) return;
        for (int i = 0; i < 6; i++) { float a = i * PI / 3 + shut * 1.1f, b = a + PI / 3, in = r * (1 - 0.82f * shut), c = a + 0.9f * shut + 0.35f;
            for (int v = 0; v < 4; v++) { float g = v == 0 ? a : v == 1 ? b : v == 2 ? c + PI / 3 : c, d = v < 2 ? r : in; Q[v * 5] = x + (i % 2) * 0.012f; Q[v * 5 + 1] = y + sin(g) * d; Q[v * 5 + 2] = z + cos(g) * d; Q[v * 5 + 3] = ((i % 2 == 0 ? S_PLUM : S_ROSE) + (v == 0 || v == 3 ? 0.5f : 31.5f)) / 512; Q[v * 5 + 4] = (448 + (v < 2 ? 0.5f : 31.5f)) / 512; C[v] = alpha(WHITE, left); }
            m.face(KIT, false, Q, C); }
        hoop(m, x, y, z, r, r * 0.1f, 18, S_GOLD, shut, left);
    }
    /** Reflect Iris, the look: both eyes' light meets and breaks into glass. */
    private static void glint(MagicMesh m, float t, float dur, float len) {
        float left = out(t, dur, 5);
        eye(m, 1.9f, 0.55f, 0, 1.3f * pop(t / 3) * left, PI / 2, 0, ease(t / 3));
        for (int i = -1; i <= 1; i += 2) beam(m, 1.9f, 0.55f, i * 0.2f, 3.8f, -0.1f, i * 2.0f * ease(t / 8), 0.03f, 0.12f, S_LIT, left, 0.2f * left, false);
        sparks(m, 1.9f, 0.55f, 0, t - 3, 10, 14, 1.6f, 3);
    }
    /** Hypnotic Gaze: ring within ring leaves the eyes and spirals to the foe. */
    private static void hypno(MagicMesh m, float t, float dur, float len) {
        float end = Math.max(5, len), left = out(t, dur, 8);
        eye(m, 1.7f, 0.6f, 0, 1.2f * pop(t / 4) * (1 - smooth((t - dur + 10) / 8)), PI / 2, 0, ease(t / 4));
        for (int i = 0, k = 9; i < k; i++) { float q = t * 0.055f - i / (float) k; if (q < 0) continue; q = frac(q); float x = 1.9f + (end - 1.9f) * q, y = 0.45f - 0.75f * q, wob = 0.18f * sin(t * 0.4f + i * 1.4f);
            ring(m, x, y + wob, 0.18f * cos(t * 0.4f + i * 1.4f), 0, 0, 1, 0, 1, 0, 0.22f + 0.5f * q, 0.075f, 14, i % 3 == 0 ? S_ROSE : i % 3 == 1 ? S_GOLD : S_PALE, t * 0.25f * (i % 2 == 0 ? 1 : -1), left * sin(PI * (0.06f + 0.88f * q))); }
        float on = left * clamp((t - 9) / 5);
        for (int i = 0; i < 3; i++) flat(m, end, -0.1f + i * 0.28f - 0.3f, 0, 0.5f + 0.3f * sin(t * 0.35f + i * 2.1f), 0.06f, 14, i == 1 ? S_ROSE : S_GOLD, t * 0.3f * (1 - i), on);
    }
    /** Dazzle Sweep: the light of one wide eye drawn across the whole front like a fan, leaving a line of glare on the ground. */
    private static void sweep(MagicMesh m, float t, float dur, float len) {
        float end = Math.max(6, len), left = out(t, dur, 7), q = ease((t - 3) / 11), a = -1.15f + 2.3f * q;
        eye(m, 2.2f, 1.0f, sin(a) * 0.7f, 2.3f * pop(t / 3) * left, PI / 2 - a * 0.5f, 0, ease(t / 3));
        if (t < 3) return;
        for (int i = 0; i < 5; i++) { float b = a - i * 0.13f; if (b < -1.15f) break; beam(m, 2.3f, 0.85f, sin(a) * 0.7f, 2.3f + cos(b) * end, G + 0.08f, sin(b) * end, 0.05f, 0.6f - i * 0.08f, i == 0 ? S_LIT : i % 2 == 0 ? S_GOLD : S_ROSE, left * (0.95f - i * 0.17f), left * (0.3f - i * 0.05f), false); }
        for (int i = 0; i < 14; i++) { float b = -1.15f + 2.3f * i / 13f; if (b > a) break; float x = 2.3f + cos(b) * end * 0.8f, z = sin(b) * end * 0.8f; flat(m, x, G + 0.03f, z, 0.02f, 0.38f, 6, S_LIT, i, left * 0.7f); sparks(m, x, G + 0.3f, z, t - 4 - i * 0.8f, 9, 4, 0.8f, i); }
    }
    /** Silencing Gaze: a narrow band of sight runs out level with the foe's mouth and hands, shut eyes stamped along it. */
    private static void hush(MagicMesh m, float t, float dur, float len) {
        float end = Math.max(5, len), left = out(t, dur, 7), r = ease(t / 7);
        eye(m, 1.8f, 0.55f, 0, 1.2f * pop(t / 3) * (1 - smooth((t - 12) / 6)), PI / 2, 0, t < 9 ? ease(t / 3) : 0);
        float x = 1.8f + (end - 1.8f) * r;
        for (int i = -1; i <= 1; i += 2) beam(m, 1.8f, -0.3f, i * 0.12f, x, -0.3f, i * 1.25f, 0.02f, 0.05f, S_GOLD, 0.6f * left, left, true);
        beam(m, 1.8f, -0.3f, 0, x, -0.3f, 0, 0.05f, 1.25f, S_PLUM, 0.5f * left, 0.55f * left, false);
        for (int i = 1; i <= 3; i++) { float gx = 1.8f + (end - 1.8f) * i / 3f; if (gx > x + 0.01f) break; mini(m, gx, -0.3f, 0, (0.4f + 0.22f * i) * pop((t - i * 2) / 3) * left, PI / 2, 0, 0); }
        float on = clamp((t - 8) / 3) * left; flat(m, end, -0.3f, 0, 0.7f - 0.2f * on, 0.12f, 16, S_PLUM, t * 0.2f, on); flat(m, end, -0.75f, 0, 0.55f, 0.07f, 12, S_ROSE, -t * 0.2f, on);
    }
    // ---------------------------------------------------------------- bursts (round the middle of the one hit, ground G, his eyes about +0.6)
    private static void struck(MagicMesh m, float t, float dur) {
        float left = out(t, dur, 6), o = t < 6 ? 1 : 0;
        eye(m, 0, 1.55f, 0, 1.8f * pop(t / 3) * left, -PI / 2, 0, o);
        for (int i = 0; i < 2; i++) hoop(m, 0, 0, 0, 0.3f + 1.6f * ease((t - i * 2) / 8), 0.13f * (1 - clamp(t / dur)), 20, i == 0 ? S_GOLD : S_ROSE, i, t < i * 2 ? 0 : left);
        ring(m, 0, 0, 0, 1, 0, 0, 0, 1, 0, 0.3f + 1.4f * ease(t / 8), 0.12f * (1 - clamp(t / dur)), 20, S_ROSE, -t * 0.1f, left);
        flat(m, 0, G + 0.03f, 0, 0.4f + 1.5f * ease(t / 8), 0.14f, 20, S_ROSE, t * 0.05f, left);
        sparks(m, 0, 0.1f, 0, t, 12, 22, 2.0f, 5); clods(m, 0, 0, t, dur, 8, 0.4f, 1.1f, 0.7f, 0.09f, 2);
    }
    private static void pierced(MagicMesh m, float t, float dur) {
        float left = out(t, dur, 7), o = pop(t / 3);
        for (int i = -1; i <= 1; i += 2) { beam(m, 0, 0.05f, 0, i * 1.6f * o, 0.05f + 0.02f * i, 0, 0.09f * left, 0.01f, S_LIT, left, left, true); beam(m, 0, 0.05f, 0, 0, 0.05f + i * 1.0f * o, 0, 0.01f, 0.01f, S_LIT, 0, 0, true); gem(m, 0, 0.05f + i * 0.9f * o, 0, 0.13f * left, i, S_GOLD); gem(m, 0, 0.05f, i * 0.9f * o, 0.13f * left, i, S_ROSE); }
        mini(m, 0, 1.35f, 0, 0.8f * pop(t / 4) * left, -PI / 2, 0, t < 12 ? 1 : 0); sparks(m, 0, 0.05f, 0, t, 9, 14, 1.3f, 9);
        flat(m, 0, 0.05f, 0, 0.55f + 0.5f * ease(t / 10), 0.06f, 16, S_GOLD, t * 0.3f, left * (1 - clamp(t / 20)));
    }
    private static void popped(MagicMesh m, float t, float dur) {
        float left = out(t, dur, 5);
        mini(m, 0, 0.35f, 0, 1.2f * pop(t / 3) * (1 - smooth((t - 5) / 4)), -PI / 2, 0, t < 3 ? 1 : 0);
        hoop(m, 0, 0.1f, 0, 0.2f + 1.2f * ease(t / 7), 0.1f * (1 - clamp(t / dur)), 16, S_GOLD, t * 0.2f, left); sparks(m, 0, 0.2f, 0, t, 10, 14, 1.5f, 4);
    }
    /** Mark of Sight: an eye hangs over the marked one looking down, two rings and four corner brackets hold them. */
    private static void marked(MagicMesh m, float t, float dur) {
        float left = out(t, dur, 6), o = pop(t / 5), close = 1.9f - 1.0f * ease(t / 8);
        eye(m, 0, 1.75f + 0.08f * sin(t * 0.2f), 0, 1.25f * o * left, -PI / 2, 0, (t % 24) > 22 ? 0 : 1);
        flat(m, 0, 0.1f, 0, close * 0.8f, 0.07f, 20, S_GOLD, t * 0.09f, left); flat(m, 0, G + 0.03f, 0, close, 0.11f, 24, S_ROSE, -t * 0.05f, left);
        for (int i = 0; i < 4; i++) { float a = i * PI / 2 + PI / 4 + t * 0.03f, x = cos(a) * close * 0.85f, z = sin(a) * close * 0.85f;
            for (int k = -1; k <= 1; k += 2) { beam(m, x, 0.1f + k * 0.85f, z, x, 0.1f + k * 0.35f, z, 0.1f, 0.06f, S_GOLD, left, left, false); beam(m, x, 0.1f + k * 0.85f, z, x * 0.62f, 0.1f + k * 0.85f, z * 0.62f, 0.1f, 0.06f, S_GOLD, left, left, true); } }
        sparks(m, 0, 1.75f, 0, t, 10, 12, 1.2f, 2);
    }
    /** Evil Eye: plum rings press down over the foe one after another and a drooping eye weighs on them. */
    private static void cursed(MagicMesh m, float t, float dur) {
        float left = out(t, dur, 7);
        eye(m, 0, 1.85f - 0.2f * ease(t / 12), 0, 1.5f * pop(t / 4) * left, -PI / 2, 0, 0.62f);
        for (int i = 0; i < 4; i++) { float q = frac(t * 0.055f + i * 0.25f); flat(m, 0, 1.35f - 2.25f * q, 0, 0.6f + 0.35f * q, 0.14f, 18, i % 2 == 0 ? S_PLUM : S_ROSE, t * 0.08f + i, left * sin(PI * (0.08f + 0.84f * q))); }
        flat(m, 0, G + 0.03f, 0, 1.2f * pop(t / 6), 0.18f, 22, S_PLUM, -t * 0.04f, left);
        for (int i = 0, k = m.some(10, 6); i < k; i++) { float a = i * 2.4f, q = frac(t * 0.07f + rnd(i, 3)); gem(m, cos(a) * 0.8f, 1.0f - 1.9f * q, sin(a) * 0.8f, 0.08f * left * sin(PI * q), t + i, S_PLUM); }
    }
    /** Keen Sight: a ring of light runs up the body, two bright eyes open over the shoulders and circle. */
    private static void keen(MagicMesh m, float t, float dur) {
        float left = out(t, dur, 8); boolean me = own(m, 0, 0);
        for (int i = 0; i < 3; i++) { float q = clamp((t - i * 3) / 12); if (q > 0 && q < 1) flat(m, 0, G + 0.1f + 2.4f * q, 0, 1.0f - 0.2f * q, 0.09f, 18, i == 1 ? S_ROSE : S_GOLD, i + t * 0.1f, me ? 0.6f : 1); }
        for (int i = -1; i <= 1; i += 2) { float a = i * PI / 2 + t * 0.09f; if (me) { if (t < 9) mini(m, 1.7f, 0.55f, i * 1.15f, 0.55f * pop(t / 3) * (1 - smooth((t - 6) / 3)), PI / 2, 0, 1); }
            else { mini(m, cos(a) * 1.0f, 0.75f, sin(a) * 1.0f, 0.65f * pop(t / 4) * left, PI / 2 - a, 0, (t + i * 4) % 15 < 1.5f ? 0 : 1); sparks(m, cos(a) * 1.0f, 0.75f, sin(a) * 1.0f, t - 2, 9, 6, 0.6f, i + 3); } }
    }
    /** Iris Ward turning a shot: an eye opens where the shot was and a ring of light throws it back. */
    private static void turned(MagicMesh m, float t, float dur) {
        float left = out(t, dur, 4);
        mini(m, 0, 0, 0, 1.3f * pop(t / 2) * left, -PI / 2, 0, 1); hoop(m, 0, 0, 0, 0.4f + 1.1f * ease(t / 8), 0.12f * left, 18, S_GOLD, t, left); ring(m, 0, 0, 0, 1, 0, 0, 0, 1, 0, 0.3f + 0.9f * ease(t / 8), 0.08f * left, 14, S_ROSE, -t, left); sparks(m, 0, 0, 0, t, 9, 10, 1.3f, 6);
    }
    private static void arrive(MagicMesh m, float t, float dur) {
        float left = out(t, dur, 6); boolean me = own(m, 0, 0);
        if (!me) aperture(m, 0, 0.1f, 0, 1.4f, 1 - ease(t / 8), left * (1 - smooth((t - 9) / 5)));
        flat(m, 0, G + 0.03f, 0, 0.3f + 1.6f * ease(t / 8), 0.13f, 22, S_ROSE, t * 0.1f, left); flat(m, 0, G + 0.035f, 0, 0.2f + 1.0f * ease(t / 10), 0.07f, 16, S_GOLD, -t * 0.1f, left);
        for (int i = 0; i < 6; i++) { float a = i * PI / 3 + 0.3f; mini(m, cos(a) * 1.7f, G + 0.4f + 0.9f * ease(t / 10), sin(a) * 1.7f, 0.5f * pop((t - i) / 3) * left, PI / 2 - a, 0, t > 14 ? 0 : 1); }
        sparks(m, 0, 0.1f, 0, t, 11, 16, 1.8f, 8);
    }
    /** Reflect Refrain: the caught one's own reflection strikes: shards of mirror stab in from all sides. */
    private static void refrain(MagicMesh m, float t, float dur) {
        float left = out(t, dur, 6), in = ease(t / 4);
        for (int i = 0; i < 7; i++) { float a = i * TAU / 7 + 0.4f, d = 2.2f - 1.75f * in, y = 0.1f + 0.7f * sin(i * 2.3f);
            beam(m, cos(a) * (d + 1.1f), y * 1.3f, sin(a) * (d + 1.1f), cos(a) * d, y * 0.5f, sin(a) * d, 0.2f * left, 0.01f, i % 2 == 0 ? S_LIT : S_PALE, left, left, true); }
        mini(m, 0, 1.5f, 0, 0.9f * pop(t / 3) * left, -PI / 2, 0, 1); sparks(m, 0, 0.1f, 0, t - 4, 12, 24, 2.1f, 11); flat(m, 0, G + 0.03f, 0, 1.4f * ease(t / 6), 0.1f, 22, S_PALE, 0, left);
    }
    /** All-Seeing Eye: the great eye over the caster. */
    private static void greatEye(MagicMesh m, float t, float dur) {
        float left = out(t, dur, 10), o = ease((t - 4) / 7); boolean me = own(m, 0, 0);
        float x = me ? 6.5f : 0, y = me ? 3.0f : 3.7f, w = 5.0f * pop(t / 7) * left;
        eye(m, x, y, 0, w, -PI / 2, 0, o);
        hoop(m, x, y, 0, w * 0.68f, 0.14f, 28, S_GOLD, t * 0.04f, left); hoop(m, x + 0.05f, y, 0, w * 0.78f, 0.07f, 28, S_ROSE, -t * 0.05f, left);
        for (int i = 0; i < 12; i++) { float a = i * TAU / 12 + t * 0.03f; gem(m, x, y + sin(a) * w * 0.9f, cos(a) * w * 0.9f, 0.16f * o * left, a, i % 2 == 0 ? S_LIT : S_GOLD); }
    }
    // ---------------------------------------------------------------- zones (ground G at the middle)
    private static void allZone(MagicMesh m, float t, float dur, float r) {
        float left = out(t, dur, 10);
        for (int i = 0; i < 3; i++) { float q = clamp((t - 5 - i * 5) / 18); if (q > 0 && q < 1) { flat(m, 0, G + 0.04f, 0, r * ease(q), 0.3f * (1 - q) + 0.05f, 40, i == 1 ? S_ROSE : S_GOLD, i, left); } }
        for (int i = 0, k = m.some(16, 10); i < k; i++) { float a = i * 2.39996f, d = 2 + (r - 2) * rnd(i, 2), e = t - 8 - 8 * d / r * 2; if (e < 0) continue; mini(m, cos(a) * d, G + 0.3f + 0.4f * ease(e / 8), sin(a) * d, 0.55f * pop(e / 4) * left, PI / 2 - a, 0, e > 18 ? 0 : 1); }
    }
    /** Iris Ward: six irises hang round the guard and turn, over a ring on the ground. */
    private static void ward(MagicMesh m, float t, float dur, float r) {
        float left = out(t, dur, 10); boolean me = own(m, 0, 0);
        flat(m, 0, G + 0.03f, 0, r * ease(t / 8), 0.12f, 40, S_GOLD, t * 0.02f, left); flat(m, 0, G + 0.035f, 0, r * 0.82f * ease(t / 10), 0.07f, 30, S_ROSE, -t * 0.03f, left);
        for (int i = 0; i < 6; i++) { float a = i * PI / 3 + t * 0.045f, on = pop((t - i * 1.5f) / 5) * left, x = cos(a) * r * 0.9f, z = sin(a) * r * 0.9f, y = G + 1.25f + 0.2f * sin(t * 0.12f + i * 2) - (me ? 0.5f : 0);
            on *= near(m, x, y, z); eye(m, x, y, z, 1.1f * on, PI / 2 - a, 0, (t + i * 9) % 40 < 3 ? 0 : 1);
            ring(m, x, y, z, -sin(a), 0, cos(a), 0, 1, 0, 0.72f * on, 0.05f, 14, S_GOLD, t * 0.1f + i, 0.8f * left); }
    }
    /** Field of Eyes: irises open all over the floor, staring up; some rise and look about. */
    private static void field(MagicMesh m, float t, float dur, float r) {
        float left = out(t, dur, 10);
        flat(m, 0, G + 0.02f, 0, r * ease(t / 8), 0.14f, 44, S_ROSE, t * 0.01f, left); flat(m, 0, G + 0.025f, 0, r * 0.93f * ease(t / 9), 0.06f, 36, S_GOLD, -t * 0.015f, left);
        for (int i = 0, k = m.some(16, 12); i < k; i++) { float a = i * 2.39996f, d = r * 0.88f * (float) Math.sqrt((i + 0.5f) / 16f), e = t - 2 - i * 0.6f; if (e < 0) continue; float x = cos(a) * d, z = sin(a) * d;
            boolean shut = (t + i * 7) % 33 < 3; if (i % 5 == 0) eye(m, x, G + 0.07f, z, 1.7f * pop(e / 5) * left, a, -PI / 2, shut ? 0 : ease(e / 5)); else mini(m, x, G + 0.07f, z, 1.15f * pop(e / 5) * left, a, -PI / 2, shut || e < 3 ? 0 : 1); }
        for (int i = 0; i < 4; i++) { float a = i * PI / 2 + t * 0.025f, d = r * 0.55f, rise = sin(PI * clamp(frac(t / 60 + i * 0.25f))); mini(m, cos(a) * d, G + 0.3f + 1.5f * rise, sin(a) * d, 0.7f * rise * left, PI / 2 - a + 0.6f * sin(t * 0.2f + i), 0, 1); }
    }
    /** Reflect Iris: tall mirrors rise round the caster, and in every one an eye opens. */
    private static void mirrors(MagicMesh m, float t, float dur, float r) {
        float left = out(t, dur, 10), ring = Math.min(4.2f, r * 0.62f);
        for (int i = 0; i < 7; i++) { float a = i * TAU / 7 + 0.45f, rise = ease((t - i) / 8), x = cos(a) * ring, z = sin(a) * ring, y = G - 1.8f * (1 - rise) - 1.8f * (1 - left);
            fig(m, MIRROR, x, y + 0.2f, z, 0.062f, -PI / 2 - a, 0);
            float o = ease((t - 9 - i) / 5); if (o > 0) mini(m, x * 0.95f, y + 1.45f, z * 0.95f, 0.8f * o * left, -PI / 2 - a, 0, o > 0.4f ? 1 : 0);
            clods(m, x, z, t - i, 16, 3, 0.2f, 0.6f, 0.6f, 0.08f, i);
            float q = clamp((t - 18 - i * 2) / 6); if (q > 0 && t < 40) beam(m, x * 0.9f, y + 1.45f, z * 0.9f, x * 0.9f * (1 - q), y + 1.45f, z * 0.9f * (1 - q), 0.04f, 0.09f, S_LIT, 0.8f * left * (1 - smooth((t - 32) / 8)), 0.5f * left, false); }
        flat(m, 0, G + 0.03f, 0, ring * ease(t / 9), 0.09f, 36, S_PALE, 0, left); flat(m, 0, G + 0.035f, 0, r * ease(t / 14), 0.06f, 40, S_ROSE, t * 0.02f, left * 0.8f);
    }
    /** Watchful Circle: a ring of standing eyes that turns slowly, looking inward, blinking in turn. */
    private static void watch(MagicMesh m, float t, float dur, float r) {
        float left = out(t, dur, 10);
        flat(m, 0, G + 0.03f, 0, r * ease(t / 9), 0.08f, m.some(44, 22), S_GOLD, t * 0.012f, left); flat(m, 0, G + 0.035f, 0, r * 0.55f * ease(t / 9), 0.05f, m.some(24, 12), S_PLUM, -t * 0.02f, left);
        for (int i = 0, k = m.some(8, 6); i < k; i++) { float a = i * TAU / k + t * 0.012f, on = pop((t - i * 2) / 6) * left, x = cos(a) * r, z = sin(a) * r, y = G + 1.2f + 0.12f * sin(t * 0.08f + i * 1.7f); boolean shut = ((int) (t / 6) + i) % k == 0;
            on *= near(m, x, y, z); eye(m, x, y, z, 1.45f * on, -PI / 2 - a, 0, shut ? 0 : 1); beam(m, x, G + 0.03f, z, x * 0.75f, G + 0.03f, z * 0.75f, 0.14f, 0.01f, S_ROSE, 0.8f * left, 0, false);
            if (!shut) beam(m, x, y, z, x * 0.6f, G + 0.05f, z * 0.6f, 0.02f, 0.22f, S_LIT, 0.35f * on, 0, false); }
    }
    /** Gaze of the Thousand Eyes: eyes open in the sky in widening rings; at the blow the great one opens and every gaze falls as light. */
    private static void thousand(MagicMesh m, float t, float dur) {
        float left = out(t, dur, 24), hit = t - 160;
        boolean me = own(m, 0, 0);
        flat(m, 0, G + 0.03f, 0, 18 * ease(t / 40), 0.16f, 48, S_GOLD, t * 0.004f, left); flat(m, 0, G + 0.035f, 0, 12 * ease((t - 20) / 40), 0.12f, 44, S_ROSE, -t * 0.006f, left);
        for (int i = 0, n = m.some(20, 16); i < n; i++) { float a = i * 2.39996f, d = 3.5f + 13 * (i / (float) n), e = t - 10 - i * 5.2f; if (e < 0) continue; float x = cos(a) * d, z = sin(a) * d, y = G + 3.0f + 0.2f * d + 1.3f * rnd(i, 4) + 0.2f * sin(t * 0.07f + i);
            boolean shut = hit > 30 && hit > 30 + i; mini(m, x, y, z, (1.6f + 1.2f * rnd(i, 5)) * pop(e / 6) * left, PI / 2 - a, 0.35f, shut || e < 5 ? 0 : 1);
            if (hit >= 0 && hit < 34 && !(me && (x * x + z * z < 49 || Math.abs(z) < 1.5f))) { float q = ease(hit / 5), f = 1 - smooth((hit - 16) / 18); beam(m, x, y, z, x * 0.82f, y + (G - y) * q, z * 0.82f, 0.05f, 0.5f * f, i % 2 == 0 ? S_LIT : S_GOLD, 0.8f * f, 0.45f * f, false); if (hit > 4 && i % 2 == 0) flat(m, x * 0.82f, G + 0.06f, z * 0.82f, 0.2f + 1.3f * ease((hit - 4) / 10), 0.12f * f, 12, S_PALE, i, f); }
        }
        float wake = t < 160 ? smooth((t - 90) / 60) * 0.29f : ease(hit / 4);
        float gx = me ? 17 : 0; if (t > 90) { eye(m, gx, G + (me ? 5.8f : 12.5f), 0, (me ? 7 : 9) * pop((t - 90) / 30) * left, -PI / 2, me ? -0.2f : 0.2f, wake); hoop(m, gx, G + (me ? 5.8f : 12.5f), 0, 6 * pop((t - 100) / 30), 0.22f, 36, S_GOLD, t * 0.02f, left); }
        if (hit >= 0) { for (int i = 0; i < 2; i++) { float q = clamp((hit - i * 7) / 26); if (q > 0 && q < 1) flat(m, 0, G + 0.08f + 0.01f * i, 0, 20 * ease(q), 1.1f * (1 - q), 56, i == 0 ? S_LIT : S_ROSE, i, left); }
            clods(m, 0, 0, hit, 40, 14, 1.5f, 8, 2.6f, 0.2f, 7); ringDust(m, 0, 0, 6, hit, 24, 10, 2); sparks(m, 0, G + 1.5f, 0, hit, 22, 16, 9, 3); }
    }
}
