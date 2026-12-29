package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Eyeball Magic: summoned floating eyes, white orbs with red irises and tails of violet light, that watch, mark, shoot and swarm. */
final class EyeballSpells extends MagicArt {
    private static final String[] PAGES = {"eyeball_strike", "sniper_eye", "roving_eyes", "petrifying_gaze", "magicule_scan", "eye_swap", "sight_share", "guardian_eyes", "scouting_eyes", "jamming_gaze_field", "catoblepas_s_evil_eye", "swarm_of_eyes", "eyeball_volley", "optic_beam", "eyeball_storm", "ultimate_eyeball"};
    private static final int STRIKE = 0, SNIPER = 1, ROVING = 2, PETRIFY = 3, SCAN = 4, SWAP = 5, SHARE = 6, GUARD = 7, SCOUT = 8, JAM = 9, EVIL = 10, SWARM = 11, VOLLEY = 12, OPTIC = 13, STORM = 14, ULTIMATE = 15;
    private static final float W0 = 192, W1 = 448;
    private static PaintFigure fg(String s) { return new PaintFigure("eyeball_" + s, picture("magic_kit_eyeball")); }
    private static final PaintFigure BIG = fg("big"), MID = fg("mid"), TINY = fg("tiny"), LID = fg("lidded"), BOOK = fg("book"), STONE = fg("stone");
    private static final int PALE = 0xFFFFF0EC, REDC = 0xFFFF4A40, VIOL = 0xFF9060E0, GREYC = 0xFFB0B0B4;
    private static final int S_WHITE = 0, S_RED = 32, S_DEEP = 64, S_LIT = 96, S_GREY = 128;
    @Override String[] pages() { return PAGES; }
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        G = -1.5f; if (len < 0.6f) { small(m, t, dur); return true; }
        switch (spell) { case STRIKE -> fly(m, t, dur, len); case SNIPER -> snipe(m, t, dur, len); case ROVING -> rove(m, t, dur, len); case PETRIFY -> gaze(m, t, dur, len); case SCAN -> ping(m, t, dur, len); case SWAP -> { cross(m, t, dur, len); OwnEye.ahead(m, 0, len, 1.6f); }
            case GUARD -> shoot(m, t, dur, len); case SCOUT -> send(m, t, dur, len); case JAM -> jolt(m, t, dur, len); case EVIL -> foresee(m, t, dur, len); case SWARM -> dart(m, t, dur, len); case VOLLEY -> volley(m, t, dur, len); case OPTIC -> optic(m, t, dur, len); default -> { return false; } } return true;
    }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        G = 0.02f;
        if (dur <= 22.5f && r < 1.79f) { seal(m, t, dur); return true; }
        switch (spell) { case SCAN -> net(m, t, dur, Math.max(8, Math.min(20, r))); case GUARD -> guards(m, t, dur, Math.max(2.5f, Math.min(4, r))); case SCOUT -> scouts(m, t, dur, Math.max(6, Math.min(14, r)));
            case JAM -> jamField(m, t, dur, Math.max(4, Math.min(8, r))); case EVIL -> spread(m, t, dur); case SWARM -> swarm(m, t, dur); case STORM -> storm(m, t, dur, Math.max(4, Math.min(8, r))); case ULTIMATE -> vigil(m, t, dur); default -> { return false; } } return true;
    }
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        G = -0.97f;
        switch (spell) { case STRIKE -> smash(m, t, dur); case SNIPER -> scoped(m, t, dur); case ROVING -> circled(m, t, dur); case PETRIFY -> stoned(m, t, dur); case SWAP -> swapped(m, t, dur); case SHARE -> { G = -1.58f; shared(m, t, dur); }
            case GUARD -> broke(m, t, dur); case EVIL -> pinned(m, t, dur); case SWARM -> nipped(m, t, dur); case VOLLEY -> volleyHit(m, t, dur); default -> { return false; } } return true;
    }
    @Override float blow(int spell, float dur) { return switch (spell) { case ULTIMATE -> dur > 220 ? 180 : -1; default -> -1; }; }
    // ---------------------------------------------------------------- shared shapes
    static final int WHITE = 0xFFFFFFFF, DUST = 0xFF8E7F70, MUD = 0xFF5A4238, SOIL = 0xFF6B4A32, TURF = 0xFF5C8A3A;
    static final float TAU = 6.2832f, PI = 3.1416f;
    static final int KIT = picture("magic_kit_eyeball");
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
    /** Shrinks what would stand right in front of the viewer's own eyes. */
    private static float near(MagicMesh m, float x, float y, float z) { float dx = m.eye(0) - x, dy = m.eye(1) - y, dz = m.eye(2) - z; return clamp(((float) Math.sqrt(dx * dx + dy * dy + dz * dz) - 1.2f) / 2.8f); }
    /** Little diamonds of light thrown from a point. */
    private static void sparks(MagicMesh m, float x, float y, float z, float e, float life, int many, float far, int salt) {
        if (e < 0 || e > life) return; float q = e / life;
        for (int i = 0, k = m.some(many, many / 2); i < k; i++) { float a = i * 2.39996f + salt, up = rnd(i, salt) * 2 - 1, r = far * ease(q) * (0.4f + 0.6f * rnd(i, salt + 1)); gem(m, x + cos(a) * r * (1 - up * up * 0.5f), y + up * r * 0.8f, z + sin(a) * r * (1 - up * up * 0.5f), 0.07f * (1 - q), a + e, i % 3 == 0 ? S_LIT : i % 3 == 1 ? S_DEEP : S_RED); }
    }
    /** An orb {@code r} blocks in radius looking along d; {@code wag} waves its tail of light. */
    private static void orb(MagicMesh m, PaintFigure f, float x, float y, float z, float r, float dx, float dy, float dz, float wag, float roll) {
        if (r < 0.015f) return; PaintFigure.rest();
        if (f == BIG) { PaintFigure.bend(1, 0.12f * sin(wag * 0.37f), 0.2f * sin(wag * 0.23f), 0); PaintFigure.bend(2, 0.3f * sin(wag), 0.25f * cos(wag), 0); PaintFigure.bend(3, 0.35f * sin(wag - 1), 0.3f * cos(wag - 1), 0); PaintFigure.bend(4, 0.4f * sin(wag - 2), 0.3f * cos(wag - 2), 0); }
        else if (f == MID) { PaintFigure.bend(1, 0.12f * sin(wag * 0.37f), 0.22f * sin(wag * 0.23f), 0); PaintFigure.bend(2, 0.3f * sin(wag), 0.3f * cos(wag), 0); PaintFigure.bend(3, 0.45f * sin(wag - 1), 0.35f * cos(wag - 1), 0); }
        else PaintFigure.bend(1, 0.4f * sin(wag), 0.4f * cos(wag), 0);
        f.draw(m, x, y, z, r / (f == TINY ? 5.2f : 7f), (float) Math.atan2(dx, dz), (float) Math.atan2(-dy, Math.sqrt(dx * dx + dz * dz)) + roll, -99, 99, 0.1f, WHITE); PaintFigure.rest();
    }
    private static void lidded(MagicMesh m, float x, float y, float z, float r, float dx, float dy, float dz, float open) {
        if (r < 0.02f) return; PaintFigure.rest(); float shut = 0.72f * (1 - open); PaintFigure.bend(2, shut, 0, 0); PaintFigure.bend(3, -shut, 0, 0);
        LID.draw(m, x, y, z, r / 7f, (float) Math.atan2(dx, dz), (float) Math.atan2(-dy, Math.sqrt(dx * dx + dz * dz)), -99, 99, 0.1f, WHITE); PaintFigure.rest();
    }
    private static void stone(MagicMesh m, float x, float y, float z, float r, float yaw, float tip) { if (r > 0.02f) { STONE.draw(m, x, y, z, r / 4.5f, yaw, tip, -99, 99, 0.1f, WHITE); PaintFigure.rest(); } }
    // ---------------------------------------------------------------- casts (eye at 0, along +x, ground G)
    private static void small(MagicMesh m, float t, float dur) { orb(m, TINY, HX + 0.2f, HY + 0.15f, HZ, 0.1f * pop(t / 4) * out(t, dur, 6), 1, 0, 0, t * 0.5f, 0); }
    /** The circle every cast sends to the feet: a red ring and three tiny eyes that look up once. */
    private static void seal(MagicMesh m, float t, float dur) {
        float left = out(t, dur, 7), o = pop(t / 5);
        flat(m, 0, G + 0.03f, 0, 0.9f * o, 0.08f, 20, S_RED, t * 0.05f, left); flat(m, 0, G + 0.035f, 0, 0.55f * o, 0.06f, 12, S_DEEP, -t * 0.08f, left);
        for (int i = 0; i < 3; i++) { float a = i * TAU / 3 + t * 0.09f; orb(m, TINY, cos(a) * 0.9f, G + 0.2f + 0.25f * sin(PI * clamp(t / dur)), sin(a) * 0.9f, 0.1f * o * left, -cos(a), 0.6f, -sin(a), t * 0.4f + i, 0); }
    }
    /** A wavering ribbon of violet light behind something that flies along x: from q0 back. */
    private static void wake(MagicMesh m, float x, float y, float z, float back, float wide, float t, float left) {
        for (int i = 0; i < 6; i++) { float a = x - back * i / 6, b = x - back * (i + 1) / 6, wa = 0.12f * sin(t * 1.3f - i), wb = 0.12f * sin(t * 1.3f - i - 1); if (b < 1.2f) break;
            beam(m, b, y + wb, z - wb, a, y + wa, z - wa, wide * (1 - (i + 1) / 6f), wide * (1 - i / 6f), S_DEEP, left * (1 - (i + 1) / 6f), left * (1 - i / 6f), true); }
    }
    /** Eyeball Strike: one great eye is flung from the hand, rolling as it goes. */
    private static void fly(MagicMesh m, float t, float dur, float len) {
        float end = Math.max(6, len), go = clamp((t - 2) / Math.max(4, dur - 4)), x = 1.9f + (end - 1.9f) * go * (0.6f + 0.4f * go), y = -0.55f + 0.5f * go, left = out(t, dur, 3);
        orb(m, BIG, x, y, 0.45f * (1 - go), 0.42f * pop(t / 3) * left, 1, 0.05f, 0, t * 1.4f, 0);
        wake(m, x - 0.4f, y, 0.45f * (1 - go), 3.0f, 0.16f, t, left);
        for (int i = 0; i < 2; i++) { float q = go - 0.2f - 0.3f * i; if (q > 0) hoop(m, 1.9f + (end - 1.9f) * q, -0.55f + 0.5f * q, 0, 0.35f + 0.8f * (go - q), 0.07f, 14, i == 0 ? S_RED : S_DEEP, t * 0.3f + i, left * clamp(1 - (go - q) * 1.6f)); }
    }
    /** Sniper Eye: an eye hangs out to the side, sighting through rings, and puts one needle of light on the mark. */
    private static void snipe(MagicMesh m, float t, float dur, float len) {
        float end = Math.max(6, len), left = out(t, dur, 7), ex = 3.0f, ey = 0.7f, ez = 1.7f, aim = ease(t / 3);
        float dx = end - ex, dy = -0.35f - ey, dz = -ez;
        orb(m, MID, ex, ey, ez, 0.27f * pop(t / 3) * left, dx, dy, dz, t * 0.5f, 0);
        for (int i = 0; i < 3; i++) { float q = 0.07f + 0.07f * i; ring(m, ex + dx * q, ey + dy * q, ez + dz * q, 0.29f, 0, 0.96f, 0, 1, 0, (0.3f - 0.06f * i) * aim, 0.035f, 10, i == 1 ? S_DEEP : S_RED, t * 0.3f * (i - 1), left); }
        float shot = ease((t - 3) / 2); if (shot > 0) { beam(m, ex, ey, ez, ex + dx * shot, ey + dy * shot, ez + dz * shot, 0.05f, 0.025f, S_LIT, left, left, true); beam(m, ex, ey, ez, ex + dx * shot, ey + dy * shot, ez + dz * shot, 0.11f * left, 0.05f, S_RED, 0.6f * left, 0.6f * left, false); }
    }
    /** Roving Eyes: a grimoire lies open in the air and four eyes slip out of it, wandering toward the mark, looking about. */
    private static void rove(MagicMesh m, float t, float dur, float len) {
        float end = Math.max(6, len), left = out(t, dur, 3), book = pop(t / 3) * (1 - smooth((t - 10) / 6));
        if (book > 0.03f) { BOOK.draw(m, 1.9f, -0.75f, -0.9f, 0.055f * book, -0.5f, -0.45f, -99, 99, 0.1f, WHITE); PaintFigure.rest(); }
        for (int k = 0; k < 4; k++) { float g = clamp((t - 2 - k * 1.3f) / Math.max(5, dur - 7)), a = k * 1.7f + 0.4f;
            float leave = smooth(g * 4), x = 1.9f + (end - 1.9f) * g, y = -0.75f + 0.45f * leave + 0.55f * sin(g * 7 + a) * sin(PI * g), z = -0.9f * (1 - leave) + 1.5f * sin(g * 5 + a * 2) * sin(PI * g);
            orb(m, MID, x, y, z, 0.22f * pop((t - k * 1.3f) / 4) * left, 1, 0.4f * sin(t * 0.3f + k), 0.8f * sin(t * 0.22f + k * 2), t * 0.7f + k, 0); }
    }
    /** Petrifying Gaze: a great eye stops before the caster, opens wide and pours a grey cone at the foe. */
    private static void gaze(MagicMesh m, float t, float dur, float len) {
        float end = Math.max(5, len), left = out(t, dur, 4), open = ease(t / 4);
        float ex = 3.0f, ey = 0.75f, ez = 1.6f, dx = end - ex, dy = -0.45f - ey, dz = -ez;
        lidded(m, ex, ey, ez, 0.42f * pop(t / 3) * left, dx, dy, dz, open);
        if (t < 3) return; float reach = ease((t - 3) / 5);
        for (int i = 0; i < 6; i++) { float q = frac(t * 0.08f + i / 6f) * reach; if (q < 0.08f) continue; ring(m, ex + dx * q, ey + dy * q, ez + dz * q, 0.3f, 0, 0.95f, 0, 1, 0, 0.2f + 0.75f * q, 0.09f, 14, S_GREY, i + t * 0.05f, left); }
        beam(m, ex + 0.4f, ey - 0.08f, ez - 0.2f, ex + dx * reach, ey + dy * reach, ez + dz * reach, 0.06f, 0.55f * reach, S_GREY, 0.7f * left, 0.35f * left, true);
        for (int i = 0, k = m.some(8, 5); i < k; i++) { float q = frac(t * 0.06f + rnd(i, 2)) * reach; stone(m, ex + dx * q, ey + dy * q - 0.9f * rnd(i, 3), ez + dz * q + (rnd(i, 4) - 0.5f), 0.07f * left, i + t * 0.2f, t * 0.3f); }
    }
    /** Magicule Scan, one ping: a line to the one found and a box drawn round it. */
    private static void ping(MagicMesh m, float t, float dur, float len) {
        float end = Math.max(3, len), left = out(t, dur, 4), r = ease(t / 3);
        beam(m, 1.2f, -0.45f, 0.3f, 1.2f + (end - 1.2f) * r, -0.45f, 0.3f * (1 - r), 0.012f, 0.012f, S_RED, left, left, true);
        float h = 0.95f + 0.6f * (1 - ease((t - 2) / 4));
        for (int sy = -1; sy <= 1; sy += 2) for (int sz = -1; sz <= 1; sz += 2) { beam(m, end, -0.45f + sy * h, sz * h * 0.6f, end, -0.45f + sy * h * 0.55f, sz * h * 0.6f, 0.05f, 0.05f, S_RED, left * r, left * r, false); beam(m, end, -0.45f + sy * h, sz * h * 0.6f, end, -0.45f + sy * h, sz * h * 0.25f, 0.05f, 0.05f, S_RED, left * r, left * r, true); }
    }
    /** Eye Swap: two eyes shoot past each other on crossing arcs. */
    private static void cross(MagicMesh m, float t, float dur, float len) {
        float end = Math.max(5, len), go = ease(t / Math.max(4, dur - 3)), left = out(t, dur, 3);
        for (int k = -1; k <= 1; k += 2) { float g = k > 0 ? go : 1 - go, x = 1.8f + (end - 1.8f) * g, z = k * 1.5f * sin(PI * go), y = -0.45f + k * 0.35f * sin(PI * go);
            orb(m, MID, x, y, z, 0.3f * pop(t / 3) * left, k, 0, 0, t + k, 0);
            for (int i = 1; i <= 6; i++) { float q = go - i * 0.06f; if (q <= 0) continue; float gq = k > 0 ? q : 1 - q; gem(m, 1.8f + (end - 1.8f) * gq, -0.45f + k * 0.35f * sin(PI * q), k * 1.5f * sin(PI * q), 0.08f * left * (1 - i * 0.13f), i + t, k > 0 ? S_RED : S_LIT); } }
    }
    /** Guardian Eyes shooting a projectile down: a quick bolt with a small ring at each end. */
    private static void shoot(MagicMesh m, float t, float dur, float len) {
        float left = out(t, dur, 3), r = ease(t / 2); beam(m, 0.4f, 0, 0, len * r, 0, 0, 0.09f, 0.04f, S_LIT, left, left, true); beam(m, 0.4f, 0, 0, len * r, 0, 0, 0.14f * left, 0.07f, S_RED, 0.6f * left, 0.6f * left, false); hoop(m, len * r, 0, 0, 0.2f + 0.3f * ease(t / 5), 0.06f, 10, S_RED, t, left);
    }
    /** Scouting Eyes, sent off: three eyes leave the hand and climb away toward the spot. */
    private static void send(MagicMesh m, float t, float dur, float len) {
        float end = Math.max(6, len), left = out(t, dur, 3);
        for (int k = -1; k <= 1; k++) { float g = ease((t - 1 - (k + 1)) / Math.max(5, dur - 3)), x = 2.0f + (end - 2.0f) * g, y = -0.4f + 3.0f * g * g + 0.3f * sin(PI * g), z = k * (0.35f + 1.2f * sin(PI * g));
            orb(m, MID, x, y, z, 0.2f * pop(t / 4) * left, 1, 0.5f * g, 0, t * 0.8f + k, 0); for (int i = 1; i <= 4; i++) { float q = g - i * 0.07f; if (q > 0) gem(m, 2.0f + (end - 2.0f) * q, -0.4f + 3.0f * q * q + 0.3f * sin(PI * q), k * (0.35f + 1.2f * sin(PI * q)), 0.06f * left, i + t, S_DEEP); } }
    }
    /** Jamming Gaze, one jolt: a broken line of static from the field to the caught one, ending in a cross. */
    private static void jolt(MagicMesh m, float t, float dur, float len) {
        float left = out(t, dur, 3), px = 1.6f, py = 0, pz = 0;
        for (int i = 1; i <= 6; i++) { float q = i / 6f, x = 1.6f + (len - 1.6f) * q, y = i == 6 ? 0 : (rnd(i + (int) (t * 0.7f), 3) - 0.5f) * 0.6f, z = i == 6 ? 0 : (rnd(i + (int) (t * 0.7f), 4) - 0.5f) * 0.6f; beam(m, px, py, pz, x, y, z, 0.05f, 0.05f, i % 2 == 0 ? S_LIT : S_RED, left, left, true); px = x; py = y; pz = z; }
        for (int s = -1; s <= 1; s += 2) beam(m, len, -0.45f, -0.45f * s, len, 0.45f, 0.45f * s, 0.07f, 0.07f, S_RED, left, left, false);
    }
    /** Catoblepas's Evil Eye, the foresight: the path the foe will take is drawn ahead of them, step by step, to a snipe mark. */
    private static void foresee(MagicMesh m, float t, float dur, float len) {
        float end = Math.max(4, len), left = out(t, dur, 3), r = ease(t / 3);
        orb(m, MID, 2.0f, 0.55f, 0.95f, 0.22f * pop(t / 3) * left, end - 2.0f, -1.0f, -0.95f, t, 0);
        for (int i = 1; i <= 9; i++) { float q = i / 9f; if (q > r) break; float x = 2.0f + (end - 2.0f) * q, y = 0.55f - 1.0f * q + 0.7f * sin(PI * q), z = 0.95f * (1 - q) + 0.5f * sin(q * 9) * sin(PI * q); gem(m, x, y, z, (0.05f + 0.05f * q) * left, i + t, i % 2 == 0 ? S_LIT : S_RED); }
        hoop(m, end, -0.45f, 0, 0.9f - 0.45f * r, 0.08f, 16, S_RED, t * 0.3f, left * r);
    }
    /** Swarm of Eyes, one dart: a tiny eye zips to the foe on a jagged little path. */
    private static void dart(MagicMesh m, float t, float dur, float len) {
        float go = clamp(t / Math.max(3, dur - 2)), left = out(t, dur, 2);
        float x = len * go, y = 0.5f * sin(go * 9) * (1 - go), z = 0.5f * cos(go * 7) * (1 - go);
        orb(m, TINY, x, y, z, 0.19f * left, 1, 0, 0, t * 2, 0); for (int i = 1; i <= 4; i++) { float q = go - 0.08f * i; if (q > 0) gem(m, len * q, 0.5f * sin(q * 9) * (1 - q), 0.5f * cos(q * 7) * (1 - q), 0.06f * left * (1 - i * 0.2f), i + t, S_DEEP); }
    }
    /** Eyeball Volley: three eyes hurled in a fan, each tumbling, each with its tail of light. */
    private static void volley(MagicMesh m, float t, float dur, float len) {
        float end = Math.max(6, len), left = out(t, dur, 3);
        for (int k = -1; k <= 1; k++) { float g = clamp((t - 1 - Math.abs(k) * 1.5f) / Math.max(4, dur - 5)), x = 1.8f + (end - 1.8f) * g, y = -0.5f + 0.4f * g + (k == 0 ? 0.7f : 0.15f) * sin(PI * g), z = k * (0.45f + 1.6f * sin(PI * g));
            orb(m, MID, x, y, z, 0.27f * pop(t / 3) * left, 1, 0, -k * cos(PI * g), t * 1.6f + k, sin(t * 0.9f + k) * 0.5f); wake(m, x - 0.25f, y, z, 1.8f, 0.07f, t + k, left); }
    }
    /** Optic Beam: five eyes take their places in an arc ahead, fire into one point, and one heavy beam goes on from it. */
    private static void optic(MagicMesh m, float t, float dur, float len) {
        float end = Math.max(8, len), left = out(t, dur, 4), join = 4.4f, fire = ease((t - 4) / 3), main = ease((t - 6) / 4);
        for (int i = -2; i <= 2; i++) { float a = i * 0.55f, p = pop((t - Math.abs(i)) / 3), x = 2.6f - 0.25f * Math.abs(i), y = -0.3f + cos(a) * 1.15f - 0.25f, z = sin(a) * 1.8f;
            orb(m, MID, x, y, z, 0.19f * p * left, join - x, -0.35f - y, -z, t * 0.6f + i, 0);
            if (fire > 0) beam(m, x, y, z, x + (join - x) * fire, y + (-0.35f - y) * fire, z - z * fire, 0.025f, 0.045f, S_RED, left, left, true); }
        if (main > 0) { float x = join + (end - join) * main, w = (0.26f + 0.04f * sin(t * 2)) * left;
            beam(m, join, -0.35f, 0, x, -0.35f, 0, w * 0.5f, w * 0.5f, S_LIT, left, left, true); beam(m, join, -0.35f, 0, x, -0.35f, 0, w * 0.5f, w * 0.5f, S_LIT, left, left, false);
            beam(m, join, -0.35f, 0, x, -0.35f, 0, w * 1.2f, w * 1.2f, S_RED, 0.5f * left, 0.5f * left, true); beam(m, join, -0.35f, 0, x, -0.35f, 0, w * 1.2f, w * 1.2f, S_RED, 0.5f * left, 0.5f * left, false);
            for (int i = 0; i < 4; i++) { float q = frac(t * 0.12f + i / 4f); hoop(m, join + (x - join) * q, -0.35f, 0, 0.42f, 0.06f, 12, S_DEEP, t + i, left); }
            sparks(m, x, -0.35f, 0, t - 9, 10, 14, 1.5f, 2); }
    }
    // ---------------------------------------------------------------- bursts (round the middle of the one hit, ground G)
    private static void smash(MagicMesh m, float t, float dur) {
        float left = out(t, dur, 6);
        orb(m, BIG, -0.2f, 0.15f, 0, 0.55f * (1 - smooth((t - 3) / 4)), 1, 0, 0, t, 0);
        for (int i = 0; i < 8; i++) { float a = i * TAU / 8 + 0.3f, q = ease(t / 9), d = 0.3f + 1.7f * q; orb(m, TINY, cos(a) * d, 0.1f + 1.4f * q * (rnd(i, 1) - 0.3f) - 1.2f * clamp((t - 9) / 8), sin(a) * d, 0.17f * left * clamp(t / 2), cos(a), 0, sin(a), t + i, t * 0.3f); }
        for (int i = 0; i < 2; i++) flat(m, 0, i == 0 ? 0.1f : G + 0.04f, 0, 0.3f + (1.7f - 0.4f * i) * ease(t / 8), 0.14f * (1 - clamp(t / dur)), 20, i == 0 ? S_RED : S_DEEP, i + t * 0.05f, left);
        sparks(m, 0, 0.1f, 0, t, 11, 18, 1.9f, 5); clods(m, 0, 0, t, dur, 7, 0.4f, 1.0f, 0.6f, 0.09f, 2);
    }
    /** Sniper Eye: a scope of rings and four bars closes on the point. */
    private static void scoped(MagicMesh m, float t, float dur) {
        float left = out(t, dur, 6), c = 1 - ease(t / 5);
        hoop(m, 0, 0.1f, 0, 0.75f + 1.0f * c, 0.09f, 20, S_RED, t * 0.1f, left); hoop(m, 0.02f, 0.1f, 0, 0.3f + 0.5f * c, 0.06f, 12, S_DEEP, -t * 0.14f, left);
        for (int i = 0; i < 4; i++) { float a = i * PI / 2; beam(m, 0, 0.1f + sin(a) * (0.35f + c), cos(a) * (0.35f + c), 0, 0.1f + sin(a) * (1.15f + c), cos(a) * (1.15f + c), 0.05f, 0.05f, S_RED, left, left, i % 2 == 0); }
        sparks(m, 0, 0.1f, 0, t, 9, 14, 1.3f, 7); flat(m, 0, G + 0.03f, 0, 0.5f + 0.9f * ease(t / 8), 0.07f, 18, S_RED, 0, left);
    }
    /** Roving Eyes arriving: they circle the foe once, staring in, and wink out. */
    private static void circled(MagicMesh m, float t, float dur) {
        float left = out(t, dur, 6);
        for (int k = 0; k < 4; k++) { float a = k * PI / 2 + ease(t / dur) * 4.5f, d = 1.5f - 0.5f * ease(t / dur), x = cos(a) * d, z = sin(a) * d, y = 0.15f + 0.4f * sin(a * 2 + k); float on = left * near(m, x, y, z); orb(m, MID, x, y, z, 0.26f * on, -x, -y, -z, t + k, 0); gem(m, x * 0.55f, y * 0.55f, z * 0.55f, 0.07f * on, t + k, S_RED); }
        flat(m, 0, G + 0.03f, 0, 1.5f * ease(t / 6), 0.08f, 24, S_DEEP, t * 0.1f, left); sparks(m, 0, 0.1f, 0, t - dur + 9, 9, 12, 1.5f, 3);
    }
    /** Petrifying Gaze: stone creeps up over the foe from the ground while a great eye looks on. */
    private static void stoned(MagicMesh m, float t, float dur) {
        float left = out(t, dur, 10);
        for (int i = 0; i < 13; i++) { float e = t - i * 1.1f; if (e < 0) continue; float a = i * 2.39996f, h = i / 13f, d = 0.6f - 0.2f * h; stone(m, cos(a) * d, G + 0.2f + 1.55f * h - 0.2f * (1 - ease(e / 4)), sin(a) * d, (0.3f - 0.1f * h) * pop(e / 4) * left, a, 0.15f * sin(i)); }
        float ex = -1.8f, ey = 1.3f; lidded(m, ex, ey, 0.9f, 0.45f * pop(t / 4) * out(t, Math.min(dur, 40), 8), -ex, -ey, -0.9f, 1);
        flat(m, 0, G + 0.03f, 0, 1.3f * ease(t / 10), 0.16f, 22, S_GREY, 0, left); ringDust(m, 0, 0, 1.0f, t, 14, 8, 4);
    }
    /** Eye Swap arriving: a ring closes down the body and an eye blinks out above. */
    private static void swapped(MagicMesh m, float t, float dur) {
        float left = out(t, dur, 5);
        for (int i = 0; i < 3; i++) { float q = clamp((t - i * 2) / 10); if (q > 0 && q < 1) flat(m, 0, 1.3f - 2.2f * q, 0, 0.55f + 0.5f * sin(PI * q), 0.1f, 18, i == 1 ? S_LIT : S_RED, i + t * 0.2f, left); }
        orb(m, MID, 0, 1.45f, 0, 0.27f * pop(t / 3) * (1 - smooth((t - 8) / 6)), -1, 0, 0, t, 0); sparks(m, 0, 0.1f, 0, t, 10, 12, 1.2f, 9);
    }
    /** Sight Share: a small eye rides over an ally's head and lights them from above. */
    private static void shared(MagicMesh m, float t, float dur) {
        float left = out(t, dur, 8), o = pop(t / 5); boolean me = own(m, 0, 0); float y = 1.55f + 0.06f * sin(t * 0.25f);
        if (!me) { orb(m, MID, 0, y, 0, 0.26f * o * left, -1, -0.2f, 0.4f * sin(t * 0.1f), t * 0.3f, 0); for (int i = 0; i < 6; i++) { float q = frac(t * 0.05f + i / 6f), a = i * TAU / 6 + t * 0.07f; gem(m, cos(a) * 0.7f * q, y - 0.25f - (y - 0.35f - G) * q, sin(a) * 0.7f * q, 0.11f * left * sin(PI * q), t + i, i % 2 == 0 ? S_LIT : S_RED); } }
        else for (int s = -1; s < 2; s += 2) { orb(m, MID, 2.6f, 0.25f + 0.05f * sin(t * 0.25f + s), s * 1.75f, 0.26f * o * left, -0.8f, -0.1f, -s * 0.6f, t * 0.3f, 0); for (int i = 0; i < 4; i++) { float q = frac(t * 0.05f + i / 4f); gem(m, 2.6f + 3.5f * q, 0.2f - 0.6f * q, s * (1.75f - 0.6f * q), 0.10f * left * sin(PI * q), t + i, i % 2 == 0 ? S_LIT : S_RED); } }      // the shared eyes float at both edges
        flat(m, 0, G + 0.04f, 0, 0.8f * o, 0.07f, 18, S_RED, t * 0.08f, left); flat(m, 0, G + 0.3f + 1.6f * clamp(t / 16), 0, 0.6f, 0.05f, 14, S_LIT, -t * 0.1f, left * (1 - clamp(t / 16)));
    }
    private static void broke(MagicMesh m, float t, float dur) { float left = out(t, dur, 4); hoop(m, 0, 0, 0, 0.2f + 0.9f * ease(t / 7), 0.1f * left, 14, S_RED, t, left); ring(m, 0, 0, 0, 1, 0, 0, 0, 1, 0, 0.15f + 0.7f * ease(t / 7), 0.07f * left, 12, S_LIT, -t, left); sparks(m, 0, 0, 0, t, 10, 14, 1.4f, 6); }
    /** Evil Eye's snipe: a mark pinned on the foe from above by three lines of sight. */
    private static void pinned(MagicMesh m, float t, float dur) {
        float left = out(t, dur, 6), o = ease(t / 4);
        for (int i = 0; i < 3; i++) { float a = i * TAU / 3 + t * 0.04f, x = cos(a) * 1.7f, z = sin(a) * 1.7f, on = left * near(m, x, 1.6f, z); orb(m, TINY, x, 1.6f, z, 0.2f * o * on, -x, -1.4f, -z, t * 0.5f + i, 0); beam(m, x, 1.6f, z, x * (1 - o), 1.6f - 1.5f * o, z * (1 - o), 0.02f, 0.05f, S_RED, on, on, true); }
        flat(m, 0, G + 0.03f, 0, 1.1f - 0.5f * ease(t / 10), 0.1f, 20, S_RED, t * 0.12f, left); hoop(m, 0, 0.1f, 0, 0.45f + 0.8f * (1 - o), 0.07f, 16, S_RED, -t * 0.1f, left); sparks(m, 0, 0.1f, 0, t - 3, 9, 10, 1.1f, 2);
    }
    private static void nipped(MagicMesh m, float t, float dur) { float left = out(t, dur, 4); for (int i = 0; i < 4; i++) { float a = i * PI / 2 + t * 0.35f, d = 0.8f * (1 - 0.6f * ease(t / 6)); orb(m, TINY, cos(a) * d, 0.15f * (i % 2), sin(a) * d, 0.14f * left, -cos(a), 0, -sin(a), t + i, 0); } sparks(m, 0, 0, 0, t, 8, 8, 0.9f, 4); }
    private static void volleyHit(MagicMesh m, float t, float dur) {
        float left = out(t, dur, 5);
        for (int i = 0; i < 3; i++) { float a = i * TAU / 3 + 0.5f, q = clamp(t / 3 - i * 0.4f); if (q <= 0) continue; float d = 1.5f * (1 - q); orb(m, MID, cos(a) * d, 0.2f * i - 0.1f, sin(a) * d, 0.3f * (1 - smooth((t - 4 - i) / 3)), -cos(a), 0, -sin(a), t, 0); ring(m, 0, 0.1f, 0, cos(a), 0, sin(a), 0, 1, 0, 0.3f + 1.4f * ease((t - 3 - i) / 8), 0.1f * (1 - clamp(t / dur)), 18, i == 1 ? S_DEEP : S_RED, i, t > 3 + i ? left : 0); }
        sparks(m, 0, 0.1f, 0, t - 3, 11, 20, 2.0f, 8); flat(m, 0, G + 0.03f, 0, 1.6f * ease(t / 8), 0.1f, 22, S_RED, 0, left); clods(m, 0, 0, t - 3, dur - 3, 8, 0.4f, 1.1f, 0.7f, 0.09f, 6);
    }
    // ---------------------------------------------------------------- zones (ground G at the middle)
    /** Magicule Scan: a ring of sight sweeps out over the land, spokes turn like a radar, eyes ride its rim. */
    private static void net(MagicMesh m, float t, float dur, float r) {
        float left = out(t, dur, 8), out_ = r * ease(t / 16);
        flat(m, 0, G + 0.05f, 0, out_, 0.3f, 56, S_RED, 0, left); flat(m, 0, G + 0.04f, 0, out_ * 0.66f, 0.1f, 40, S_DEEP, t * 0.02f, left); flat(m, 0, G + 0.045f, 0, out_ * 0.33f, 0.08f, 24, S_DEEP, -t * 0.03f, left);
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + t * 0.09f; beam(m, 0, G + 0.06f, 0, cos(a) * out_, G + 0.06f, sin(a) * out_, 0.02f, 0.09f, i == 0 ? S_LIT : S_RED, 0.3f * left, 0.8f * left, false); }
        for (int i = 0; i < 8; i++) { float a = i * TAU / 8 + t * 0.03f; orb(m, MID, cos(a) * out_, G + 1.6f, sin(a) * out_, 0.35f * pop(t / 5) * left, cos(a), 0, sin(a), t * 0.3f + i, 0); }
    }
    /** Guardian Eyes: four eyes circle the body, each watching outward. */
    private static void guards(MagicMesh m, float t, float dur, float r) {
        float left = out(t, dur, 10); boolean me = own(m, 0, 0); float ring_ = Math.min(2.4f, r * 0.6f);
        for (int i = 0; i < 4; i++) { float a = i * PI / 2 + t * 0.07f, x = cos(a) * ring_, z = sin(a) * ring_, y = G + 1.35f + 0.18f * sin(t * 0.13f + i * 2) - (me ? 0.45f : 0);
            orb(m, MID, x, y, z, 0.29f * pop((t - i * 2) / 5) * left, x, 0.15f * sin(t * 0.1f + i), z, t * 0.35f + i, 0);
            for (int k = 1; k <= 3; k++) { float b = a - 0.14f * k; gem(m, cos(b) * ring_, y, sin(b) * ring_, 0.055f * left * (1 - 0.25f * k), t + k, S_DEEP); } }
        flat(m, 0, G + 0.03f, 0, ring_ * ease(t / 8), 0.06f, 30, S_RED, t * 0.03f, left);
    }
    /** Scouting Eyes: three eyes hang high over the spot, turning slowly, each laying a faint cone of sight on the ground. */
    private static void scouts(MagicMesh m, float t, float dur, float r) {
        float left = out(t, dur, 20);
        for (int i = 0; i < 3; i++) { float a = i * TAU / 3 + t * 0.012f, x = cos(a) * 2.2f, z = sin(a) * 2.2f, y = G + 4.2f + 0.25f * sin(t * 0.09f + i * 2), look = a + 0.8f * sin(t * 0.05f + i), gx = cos(look) * r * 0.55f, gz = sin(look) * r * 0.55f;
            orb(m, MID, x, y, z, 0.42f * pop((t - i * 3) / 6) * left, gx - x, G - y, gz - z, t * 0.2f + i, 0);
            float on = clamp((t - 8) / 8) * left; for (int j = 0; j < 4; j++) { float b = j * PI / 2 + t * 0.06f; beam(m, x, y - 0.3f, z, gx + cos(b) * 0.75f, G + 0.05f, gz + sin(b) * 0.75f, 0.008f, 0.025f, S_RED, 0.8f * on, 0.3f * on, true); } flat(m, gx, G + 0.04f, gz, 0.75f, 0.07f, 14, S_RED, t * 0.1f, on); }
        flat(m, 0, G + 0.03f, 0, r * ease(t / 14), 0.1f, 48, S_DEEP, t * 0.004f, 0.8f * left);
    }
    /** Jamming Gaze Field: one lidded eye hangs over a disc and its stare falls in rings; crosses mark the ground. */
    private static void jamField(MagicMesh m, float t, float dur, float r) {
        float left = out(t, dur, 12), open = ease((t - 4) / 8); boolean shut = (t % 60) > 56;
        lidded(m, 0, G + 3.9f + 0.15f * sin(t * 0.08f), 0, 1.25f * pop(t / 7) * left, -1, -0.55f, 0, shut ? 0 : open);
        for (int i = 0; i < 3; i++) { float q = frac(t * 0.028f + i / 3f); flat(m, 0, G + 3.0f * (1 - q) + 0.05f, 0, 0.6f + (r - 0.6f) * q, 0.14f, 36, i == 1 ? S_DEEP : S_RED, t * 0.03f + i, left * open * sin(PI * (0.05f + 0.9f * q))); }
        flat(m, 0, G + 0.03f, 0, r * ease(t / 10), 0.18f, 48, S_RED, -t * 0.01f, left);
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + 0.4f, x = cos(a) * r * 0.62f, z = sin(a) * r * 0.62f, p = pop((t - 6 - i) / 5) * 0.5f;
            beam(m, x - p, G + 0.045f, z - p, x + p, G + 0.045f, z + p, 0.09f, 0.09f, S_DEEP, left, left, false); beam(m, x - p, G + 0.05f, z + p, x + p, G + 0.05f, z - p, 0.09f, 0.09f, S_DEEP, left, left, false); }
    }
    /** Catoblepas's Evil Eye: eyes scatter over a wide field and hang at many heights, all turned to the middle of the fight. */
    private static void spread(MagicMesh m, float t, float dur) {
        float left = out(t, dur, 14);
        for (int i = 0, k = m.some(18, 12); i < k; i++) { float a = i * 2.39996f, d = 3.5f + 8.5f * (i / 18f), go = ease((t - i * 0.5f) / 10); if (go <= 0) continue; float x = cos(a) * d * go, z = sin(a) * d * go, y = G + 1.4f + (1.4f + 2.4f * rnd(i, 3)) * go + 0.2f * sin(t * 0.09f + i);
            float on = left * near(m, x, y, z); orb(m, i % 3 == 0 ? MID : TINY, x, y, z, (i % 3 == 0 ? 0.42f : 0.27f) * pop((t - i * 0.5f) / 4) * on, -x, G + 1 - y, -z, t * 0.3f + i, 0);
            if ((i + (int) (t / 8)) % 5 == 0) beam(m, x, y, z, x * 0.45f, G + 0.06f, z * 0.45f, 0.006f, 0.018f, S_RED, 0.7f * on, 0.1f * on, false); }
        flat(m, 0, G + 0.03f, 0, 12 * ease(t / 14), 0.12f, 56, S_RED, t * 0.004f, left); flat(m, 0, G + 0.035f, 0, 6 * ease(t / 12), 0.07f, 36, S_DEEP, -t * 0.008f, left);
    }
    /** Swarm of Eyes: a cloud of small eyes boils round the caster. */
    private static void swarm(MagicMesh m, float t, float dur) {
        float left = out(t, dur, 14); boolean me = own(m, 0, 0);
        for (int i = 0, k = m.some(30, 20); i < k; i++) { float w = (0.05f + 0.06f * rnd(i, 1)) * (i % 2 == 0 ? 1 : -1), a = i * 2.39996f + t * w, d = (me ? 2.9f : 1.6f) + (me ? 2.2f : 3.0f) * rnd(i, 2) + 0.4f * sin(t * 0.11f + i), y = G + 0.5f + 2.6f * rnd(i, 3) + 0.35f * sin(t * 0.17f + i * 2) - (me ? 0.5f : 0), x = cos(a) * d, z = sin(a) * d;
            orb(m, TINY, x, y, z, 0.2f * pop((t - i * 0.4f) / 4) * left * near(m, x, y, z), -sin(a) * w, 0, cos(a) * w, t * 0.9f + i, 0); }
        flat(m, 0, G + 0.03f, 0, 3.4f * ease(t / 10), 0.07f, 36, S_RED, t * 0.06f, left);
    }
    /** Eyeball Storm: two fast rings of eyes wheel round each other and drag streaks. */
    private static void storm(MagicMesh m, float t, float dur, float r) {
        float left = out(t, dur, 10), R_ = Math.min(4.4f, r * 0.75f); boolean me = own(m, 0, 0);
        for (int k = 0; k < 2; k++) { int s = k == 0 ? 1 : -1; float rr = R_ * (k == 0 ? 1 : 0.62f), h = G + (k == 0 ? 1.1f : 2.3f) - (me ? 0.5f : 0);
            for (int i = 0; i < 7; i++) { float a = s * (t * 0.22f) + i * TAU / 7, x = cos(a) * rr, z = sin(a) * rr, y = h + 0.3f * sin(a * 2 + i);
                float on = pop((t - i) / 5) * left * near(m, x, y, z); orb(m, MID, x, y, z, 0.3f * on, -sin(a) * s, 0, cos(a) * s, t + i, 0);
                for (int j = 1; j <= 4; j++) { float b = a - s * 0.13f * j, c = b - s * 0.13f; beam(m, cos(b) * rr, y, sin(b) * rr, cos(c) * rr, y, sin(c) * rr, 0.055f * (1 - j / 5f), 0.055f * (1 - (j + 1) / 5f), S_DEEP, on, 0.5f * on, true); } } }
        flat(m, 0, G + 0.03f, 0, R_ * 1.15f * ease(t / 9), 0.14f, 44, S_RED, t * 0.2f, left); ringDust(m, 0, 0, R_, t % 24, 22, 8, 3);
    }
    /** Argus Vigil: a dome of eyes wakes overhead, a great eye opens at its crown, and at the blow every eye fires to the ground. */
    private static void vigil(MagicMesh m, float t, float dur) {
        float left = out(t, dur, 24), hit = t - 180; boolean me = own(m, 0, 0);
        flat(m, 0, G + 0.03f, 0, 18 * ease(t / 40), 0.16f, 48, S_RED, t * 0.004f, left); flat(m, 0, G + 0.035f, 0, 11 * ease((t - 20) / 40), 0.12f, 40, S_DEEP, -t * 0.006f, left);
        for (int i = 0; i < 26; i++) { float a = i * 2.39996f, q = i / 26f, d = 14.5f - 10 * q, e = t - 10 - i * 5.0f; if (e < 0) continue; float x = cos(a) * d, z = sin(a) * d, y = G + 2.2f + 6.0f * q + 0.2f * sin(t * 0.07f + i);
            float on = pop(e / 6) * left; orb(m, i % 2 == 0 ? MID : TINY, x, y, z, (i % 2 == 0 ? 0.72f : 0.55f) * on, -x, G - y, -z, t * 0.2f + i, 0);
            if (hit >= 0 && hit < 30 && !(me && (x * x + z * z < 49 || Math.abs(z) < 1.5f))) { float s = ease(hit / 4), f = 1 - smooth((hit - 14) / 16); beam(m, x, y, z, x * (1 - 0.55f * s), y + (G - y) * s, z * (1 - 0.55f * s), 0.04f, 0.17f * f, i % 3 == 0 ? S_LIT : S_RED, 0.85f * f, 0.5f * f, false); if (hit > 3 && i % 2 == 0) flat(m, x * 0.45f, G + 0.06f, z * 0.45f, 0.2f + 1.2f * ease((hit - 3) / 10), 0.12f * f, 12, S_LIT, i, f); } }
        float gx = me ? 16 : 0, gy = G + (me ? 6.2f : 11.5f); float wake_ = t < 180 ? 0.25f * smooth((t - 120) / 50) : ease(hit / 4);
        if (t > 100) lidded(m, gx, gy, 0, (me ? 2.3f : 3.2f) * pop((t - 100) / 30) * left, -1, me ? -0.25f : -0.15f, 0, wake_);
        if (hit >= 0) { for (int i = 0; i < 2; i++) { float q = clamp((hit - i * 7) / 26); if (q > 0 && q < 1) flat(m, 0, G + 0.08f + 0.01f * i, 0, 18 * ease(q), 1.0f * (1 - q), 48, i == 0 ? S_LIT : S_RED, i, left); }
            clods(m, 0, 0, hit, 40, 12, 1.5f, 7, 2.6f, 0.2f, 7); ringDust(m, 0, 0, 6, hit, 24, 10, 2); sparks(m, 0, G + 1.5f, 0, hit, 22, 14, 8, 3); }
    }
}
