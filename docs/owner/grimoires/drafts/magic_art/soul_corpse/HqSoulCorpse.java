package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Soul Corpse Magic: stitched dead worked like puppets, pale threads, cold blue-grey wisps and souls moved back and forth. */
final class HqSoulCorpse extends MagicArt {
    private static final String[] PAGES = {"attribute_bolt", "attribute_cut", "attribute_field", "attribute_domain", "attribute_guard", "corpse_reanimate", "corpse_marionette", "corpse_swap", "corpse_legion", "corpse_jimmy", "corpse_david", "corpse_alfredo", "corpse_carl", "corpse_michael_caesal", "true_soul_corpse", "grasping_dead", "corpse_bone_rattle", "corpse_puppet_strings", "corpse_death_rattle", "corpse_revenant_rush", "soul_abductor", "ultimate_soulcorpse"};
    private static final int BOLT_ = 0, CUT = 1, FIELD = 2, DOMAIN = 3, GUARD = 4, REANIMATE = 5, MARIONETTE = 6, SWAP = 7, LEGION = 8, JIMMY = 9, DAVID = 10, ALFREDO = 11, CARL = 12, MICHAEL = 13, PACT = 14, GRASP = 15, RATTLE = 16, STRINGS = 17, SCREAM = 18, RUSH = 19, ABDUCT = 20, ULTIMATE = 21;
    private static final float W0 = 192, W1 = 448;
    private static PaintFigure fg(String s) { return new PaintFigure("soul_corpse_" + s, NAMES.length - 1); }
    private static final PaintFigure ARM = fg("arm"), ZOMBIE = fg("zombie"), JIM = fg("jimmy"), DAV = fg("david"), ALF = fg("alfredo"), CARL_ = fg("carl"), MIKE = fg("michael"), DOLL = fg("doll"), BAR = fg("bar"), PLATE = fg("plate"), NAIL = fg("nail"), CHARM = fg("charm"), SOUL = fg("soul");
    private static final int PALE = 0xFFD8E4F6, WISPC = 0xFF6C7899, SHADOW = 0xFF34406A;
    private static final int S_THREAD = 0, S_WISP = 32, S_DEEP = 64, S_LIT = 96, S_CLOTH = 128, S_GOLD = 160;
    @Override String[] pages() { return PAGES; }
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        G = -1.5f; if (len < 2.9f) { beckon(m, t, dur); return true; }
        switch (spell) { case BOLT_ -> nail(m, t, dur, len); case CUT -> fan(m, t, dur, len); case RATTLE -> charm(m, t, dur, len); case STRINGS -> reel(m, t, dur, len); case RUSH -> rush(m, t, dur, len); default -> { return false; } } return true;
    }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        G = 0.02f;
        switch (spell) { case FIELD -> hands(m, t, dur, Math.max(3, Math.min(7, r))); case DOMAIN -> necro(m, t, dur, Math.max(3, Math.min(8, r * 2.4f))); case GUARD -> plates(m, t, dur); case REANIMATE -> climb(m, t, dur);
            case MARIONETTE -> puppet(m, t, dur); case SWAP -> swap(m, t, dur); case LEGION -> legion(m, t, dur); case JIMMY -> named(m, t, dur, JIM, 4, 1.7f, 1, 0.8f); case DAVID -> named(m, t, dur, DAV, 3, 2.9f, 2, 1.4f);
            case ALFREDO -> named(m, t, dur, ALF, 2, 2.3f, 0, 1.0f); case CARL -> named(m, t, dur, CARL_, 1, 2.8f, 3, 0.9f); case MICHAEL -> named(m, t, dur, MIKE, 0, 2.3f, 3, 1.0f); case PACT -> pact(m, t, dur, Math.max(2, Math.min(5, r * 1.8f)));
            case GRASP -> clutch(m, t, dur, Math.max(2.5f, Math.min(5, r))); case SCREAM -> shock(m, t, dur, Math.max(4, Math.min(8, r))); case ABDUCT -> souls(m, t, dur, 7); case ULTIMATE -> march(m, t, dur); default -> { return false; } } return true;
    }
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        G = 0.02f; if (spell == REANIMATE) { rite(m, t, dur); return true; } return false;
    }
    @Override float blow(int spell, float dur) { return switch (spell) { case ULTIMATE -> dur > 230 ? 190 : -1; default -> -1; }; }
    // ---------------------------------------------------------------- shared shapes
    static final int WHITE = 0xFFFFFFFF, DUST = 0xFF8E7F70, MUD = 0xFF5A4238, SOIL = 0xFF6B4A32, TURF = 0xFF5C8A3A;
    static final float TAU = 6.2832f, PI = 3.1416f;
    static final int KIT = NAMES.length - 1;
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
        for (int i = 0, k = m.some(many, many / 2); i < k; i++) { float a = i * 2.39996f + salt, up = rnd(i, salt) * 2 - 1, r = far * ease(q) * (0.4f + 0.6f * rnd(i, salt + 1)); gem(m, x + cos(a) * r * (1 - up * up * 0.5f), y + up * r * 0.8f, z + sin(a) * r * (1 - up * up * 0.5f), 0.07f * (1 - q), a + e, i % 3 == 0 ? S_LIT : i % 3 == 1 ? S_DEEP : S_WISP); }
    }
    /** One dead body at (x, z), standing on the ground; {@code up} 0..1 is how far it has climbed out, {@code pose} picks how it moves. */
    private static void body(MagicMesh m, PaintFigure f, float x, float y, float z, float tall, float yaw, float up, int pose, float t, int tone) {
        if (up <= 0.02f || tall < 0.05f) return; PaintFigure.rest();
        float w = sin(t * 0.45f + x), lean = 0.08f * w;
        if (pose == 0) { PaintFigure.bend(1, 0.2f, 0.2f * w, 0.1f); PaintFigure.bend(2, -1.2f - 0.25f * w, 0, 0); PaintFigure.bend(3, -0.9f + 0.25f * w, 0, 0); lean += 0.12f; }         // shambling, arms out
        else if (pose == 1) { float a = sin(t * 1.3f); PaintFigure.bend(0, 0.65f, 0, 0); PaintFigure.bend(1, -0.6f, 0.3f * a, 0); PaintFigure.bend(2, -0.9f + 0.7f * a, 0, 0.25f); PaintFigure.bend(3, -0.9f - 0.7f * a, 0, -0.25f); PaintFigure.bend(4, -0.6f - 0.4f * a, 0, 0); PaintFigure.bend(5, -0.6f + 0.4f * a, 0, 0); }     // crouched and quick
        else if (pose == 2) { PaintFigure.bend(2, -2.3f + 0.3f * w, 0, -0.2f); PaintFigure.bend(3, -2.3f - 0.3f * w, 0, 0.2f); PaintFigure.bend(1, 0.15f, 0, 0); }          // both fists up
        else if (pose == 3) { PaintFigure.bend(2, 0, 0, -0.35f - 0.1f * w); PaintFigure.bend(3, -1.5f, 0, 0.1f); PaintFigure.bend(1, 0, 0.15f * w, 0); }                  // one arm raised, still
        else { PaintFigure.bend(1, 0.55f, 0, 0.25f * w); PaintFigure.bend(2, 0.1f * w, 0, -0.1f); PaintFigure.bend(3, -0.1f * w, 0, 0.1f); }                              // hanging from strings
        f.draw(m, x, y - tall * (1 - up), z, tall / 32f, yaw, lean * 0.6f, y - 0.01f, 99, 0.12f, tone); PaintFigure.rest();
    }
    /** A taut pale thread. */
    private static void thread(MagicMesh m, float ax, float ay, float az, float bx, float by, float bz, float wide, float left) { if (left > 0.03f) beam(m, ax, ay, az, bx, by, bz, wide, wide, S_THREAD, left, left, true); }
    /** The dark ground a body climbs from, ringed with blue-grey wisps; gone with the body. */
    private static void pool(MagicMesh m, float x, float z, float r, float t, float left) {
        if (r < 0.05f) return; flat(m, x, G + 0.02f, z, r * 0.3f, r * 0.75f, 11, S_DEEP, t * 0.02f, 0.85f * left); flat(m, x, G + 0.018f, z, r * 0.3f, r * 0.75f, 11, S_DEEP, t * 0.02f + 0.2856f, 0.85f * left); flat(m, x, G + 0.035f, z, r, 0.08f, 13, S_WISP, -t * 0.08f, left);
        for (int i = 0; i < 5; i++) { float q = frac(t * 0.045f + rnd(i, 3)), a = i * TAU / 5 + t * 0.05f; gem(m, x + cos(a) * r * 0.85f, G + 1.3f * q, z + sin(a) * r * 0.85f, 0.09f * left * sin(PI * q), t + i, i % 2 == 0 ? S_WISP : S_THREAD); }
    }
    private static final int[] DIGITS = {0x7B6F, 0x2C97, 0x73E7, 0x73CF, 0x5BC9};
    /** The number of one of the special dead, in little lights above it. */
    private static void number(MagicMesh m, int n, float x, float y, float z, float left) {
        float ex = m.eye(0) - x, ez = m.eye(2) - z, d = (float) Math.sqrt(ex * ex + ez * ez) + 0.001f, ux = ez / d, uz = -ex / d;
        for (int r = 0; r < 5; r++) for (int c = 0; c < 3; c++) if ((DIGITS[n] >> (14 - r * 3 - c) & 1) != 0) gem(m, x + ux * (c - 1) * 0.13f, y - r * 0.13f, z + uz * (c - 1) * 0.13f, 0.075f * left, 0, S_GOLD);
    }
    // ---------------------------------------------------------------- casts (eye at 0, along +x, ground G)
    /** The conductor's beckon at the hand: the little bar tips and three threads fall from it. */
    private static void beckon(MagicMesh m, float t, float dur) {
        float o = pop(t / 4) * out(t, dur, 4), y = HY + 0.22f + 0.05f * sin(t);
        fig(m, BAR, HX + 0.35f, y, HZ + 0.05f, 0.012f * o, 1.2f + 0.3f * sin(t * 0.6f), 0.3f * sin(t * 0.9f));
        for (int i = -1; i <= 1; i++) thread(m, HX + 0.35f, y, HZ + 0.05f + i * 0.1f, HX + 0.45f + 0.1f * sin(t + i), y - 0.45f, HZ + 0.05f + i * 0.14f, 0.008f, o);
    }
    /** Marionette Thread: a coffin nail flies out with a thread behind it, bites, and is tugged. */
    private static void nail(MagicMesh m, float t, float dur, float len) {
        float end = Math.max(6, len), go = clamp(t / Math.max(4, dur * 0.55f)), left = out(t, dur, 4), tug = t > dur * 0.55f ? sin((t - dur * 0.55f) * 1.4f) * 0.35f : 0;
        float x = 1.6f + (end - 1.6f) * go - Math.abs(tug), y = -0.55f + 0.3f * go, z = 0.45f * (1 - go);
        fig(m, NAIL, x, y, z, 0.055f * pop(t / 3) * left, PI / 2, 0);
        float sag = tug == 0 ? 0.25f * (1 - go) : 0.05f * tug;
        float mx = (x + HX) / 2, my = (y + HY) / 2 - sag, mz = (z + HZ) / 2;
        thread(m, HX, HY, HZ, mx, my, mz, 0.014f, left); thread(m, mx, my, mz, x - 0.55f, y, z, 0.014f, left);
        for (int i = 1; i <= 4; i++) { float q = frac(t * 0.09f + i / 4f); gem(m, HX + (x - HX) * q, HY + (y - HY) * q - sag * sin(PI * q), HZ + (z - HZ) * q, 0.05f * left, t + i, S_WISP); }
    }
    /** Puppet Strings: a fan of threads lashes out, hooks, and draws back together. */
    private static void fan(MagicMesh m, float t, float dur, float len) {
        float end = Math.max(8, len), left = out(t, dur, 4), go = ease(t / 4), back = smooth((t - 8) / 6);
        fig(m, BAR, HX + 0.45f, HY + 0.18f, HZ, 0.016f * pop(t / 3) * left, PI / 2, 0.5f * back);
        for (int i = -3; i <= 3; i++) { float x = HX + (end * (1 - 0.3f * back) - HX) * go, z = i * 0.55f * (1 - 0.35f * back), y = -0.5f + 0.18f * (i % 2) + 0.25f * sin(t * 0.8f + i) * (1 - back);
            float mx = (HX + x) * 0.5f, my = y - 0.1f + 0.5f * (1 - go) , mz = (HZ + z) * 0.5f + i * 0.12f * (1 - back);
            thread(m, HX + 0.45f, HY + 0.15f, HZ + i * 0.05f, mx, my, mz, 0.014f, left); thread(m, mx, my, mz, x, y, z, 0.014f, left);
            gem(m, x, y, z, 0.1f * left, t * 0.5f + i, i % 2 == 0 ? S_LIT : S_WISP); }
    }
    /** Bone Rattle: a charm of bone tied in cloth flies spinning, shaking out rings. */
    private static void charm(MagicMesh m, float t, float dur, float len) {
        float end = Math.max(6, len), go = clamp(t / Math.max(4, dur - 3)), left = out(t, dur, 3), x = 1.7f + (end - 1.7f) * go, y = -0.5f + 0.2f * go + 0.09f * sin(t * 2.6f), z = 0.45f * (1 - go) + 0.09f * cos(t * 3.1f);
        fig(m, CHARM, x, y, z, 0.038f * pop(t / 3) * left, t * 0.9f, 0.7f * sin(t * 1.7f));
        for (int i = 0; i < 3; i++) { float q = go - 0.07f - 0.09f * i; if (q > 0.02f) hoop(m, 1.7f + (end - 1.7f) * q, -0.5f + 0.2f * q, 0.45f * (1 - q), 0.2f + 0.12f * i, 0.035f, 10, i == 1 ? S_THREAD : S_WISP, t + i, left * (1 - i * 0.25f)); }
    }
    /** Puppet Strings (the long pull): ropes of thread fly out, loop round, and are reeled hard back. */
    private static void reel(MagicMesh m, float t, float dur, float len) {
        float end = Math.max(8, len), left = out(t, dur, 3), go = ease(t / 4), back = smooth((t - 6) / Math.max(4, dur - 8)), tip = HX + (end - HX) * go * (1 - 0.65f * back);
        for (int k = 0; k < 3; k++) { float px = HX, py = HY, pz = HZ;
            for (int i = 1; i <= 8; i++) { float q = i / 8f, a = q * 9 + k * TAU / 3 - t * 0.9f, r = 0.28f * sin(PI * q) * (1 - 0.6f * back), x = HX + (tip - HX) * q, y = HY + (-0.45f - HY) * q + sin(a) * r, z = HZ * (1 - q) + cos(a) * r; thread(m, px, py, pz, x, y, z, 0.022f, left); px = x; py = y; pz = z; } }
        for (int i = 0; i < 2; i++) ring(m, tip, -0.45f, 0, 1, 0, 0, 0, 1, 0, 0.55f - 0.2f * back + 0.1f * i, 0.06f, 12, i == 0 ? S_THREAD : S_WISP, t * (i == 0 ? 0.5f : -0.5f), left * go);
        for (int i = 0; i < 4; i++) { float q = frac(-t * 0.1f + i / 4f); gem(m, HX + (tip - HX) * q, HY + (-0.45f - HY) * q, HZ * (1 - q), 0.07f * left * back, t + i, S_LIT); }
    }
    /** Revenant Rush: a stitched body lurches forward in jumps, leaving shadows of itself where it was. */
    private static void rush(MagicMesh m, float t, float dur, float len) {
        float end = Math.max(5, len), left = out(t, dur, 4); int step = (int) (t / 2);
        for (int k = 3; k >= 0; k--) { float q = clamp((step - k) * 2 / Math.max(6, dur - 4)); if (step - k < 0) continue; float x = 2.2f + (end - 2.2f) * q, z = 1.0f + ((step - k) % 2 == 0 ? 0.45f : -0.3f) * (1 - q);
            body(m, ZOMBIE, x, G, z, 1.9f * (k == 0 ? 1 : 0.92f) * left, PI / 2, 1, 1, t - k, k == 0 ? WHITE : alpha(SHADOW, 0.75f - 0.2f * k));
            if (k == 0) for (int i = 0; i < 3; i++) thread(m, x, -0.1f - 0.3f * i, z, x - 1.3f, -0.2f - 0.35f * i, z, 0.012f, left); }
        clods(m, end, 0, t - dur * 0.6f, dur * 0.4f, 6, 0.3f, 0.9f, 0.5f, 0.08f, 3);
    }
    // ---------------------------------------------------------------- zones (ground G at the middle)
    /** The caster's circle for a raising: a slow conductor's ring of thread, lifting. */
    private static void rite(MagicMesh m, float t, float dur) {
        float left = out(t, dur, 6), o = pop(t / 5);
        flat(m, 0, G + 0.03f, 0, 1.2f * o, 0.07f, 20, S_WISP, t * 0.06f, left); flat(m, 0, G + 0.04f, 0, 0.8f * o, 0.05f, 14, S_THREAD, -t * 0.1f, left);
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + t * 0.12f, x = cos(a) * 1.1f, z = sin(a) * 1.1f, h = 1.5f * ease(t / 12); thread(m, x, G, z, x * 0.7f, G + h, z * 0.7f, 0.008f, left * near(m, x, G + h, z)); gem(m, x * 0.7f, G + h, z * 0.7f, 0.07f * left * near(m, x * 0.7f, G + h, z * 0.7f), t + i, S_LIT); }
    }
    /** Grave Field: five bandaged hands break the ground, sway and close, under one great puppet bar. */
    private static void hands(MagicMesh m, float t, float dur, float r) {
        float left = out(t, dur, 10);
        flat(m, 0, G + 0.03f, 0, r * ease(t / 9), 0.12f, 36, S_WISP, t * 0.01f, left); flat(m, 0, G + 0.02f, 0, r * 0.55f * ease(t / 12), 0.07f, 24, S_THREAD, -t * 0.02f, 0.7f * left);
        float by = G + 4.2f + 0.15f * sin(t * 0.12f);
        fig(m, BAR, 0, by, 0, 0.075f * pop((t - 3) / 8) * left, t * 0.02f, 0.18f * sin(t * 0.16f));
        for (int k = 0; k < 5; k++) { float a = k * TAU / 5 + 0.3f, rr = r * (0.35f + 0.5f * ((k * 37 % 10) / 10f)), x = cos(a) * rr, z = sin(a) * rr, up = ease((t - 2 - k * 2) / 9), snap = 0.5f - 0.5f * cos(t * TAU / 24 + k);
            if (up <= 0) continue; PaintFigure.rest(); PaintFigure.bend(1, 0.9f * snap * snap, 0, 0); PaintFigure.bend(2, 1.1f * snap * snap, 0, 0);
            float h = 1.55f * up * left; ARM.draw(m, x, G - 1.5f * (1 - up), z, 0.062f, (float) Math.atan2(-x, -z), 0.18f * sin(t * 0.2f + k), G, 99, 0.12f, WHITE); PaintFigure.rest();
            thread(m, x, G - 1.5f * (1 - up) + 1.5f, z, x * 0.12f, by, z * 0.12f, 0.009f, left * up);
            clods(m, x, z, t - 2 - k * 2, 18, 5, 0.3f, 0.7f, 0.5f, 0.09f, k); }
    }
    /** Necropolis: a cold ring bursts outward and two of the dead climb out beside the caster. */
    private static void necro(MagicMesh m, float t, float dur, float r) {
        float left = out(t, dur, 8), q = ease(t / 10);
        flat(m, 0, G + 0.05f, 0, r * q, 0.9f * (1 - q) + 0.1f, 40, S_THREAD, 0, left); flat(m, 0, G + 0.04f, 0, r * q * 0.82f, 0.3f * (1 - q) + 0.08f, 36, S_WISP, 0.2f, left);
        for (int i = 0; i < 16; i++) { float a = i * 2.39996f, d = r * q * (0.7f + 0.3f * rnd(i, 1)), y = G + 2.2f * clamp((t - 2) / 18) * rnd(i, 2), x = cos(a) * d, z = sin(a) * d; gem(m, x, y, z, 0.13f * left * near(m, x, y, z), t * 0.4f + i, i % 3 == 0 ? S_LIT : S_WISP); }
        for (int s = -1; s <= 1; s += 2) { float x = 0.6f, z = s * 2.0f, up = ease((t - 3) / 14); pool(m, x, z, 0.9f * pop(t / 5), t, left); body(m, ZOMBIE, x, G, z, 1.9f * left, PI / 2, up, 0, t + s, WHITE); clods(m, x, z, t - 3, dur - 3, 5, 0.4f, 0.8f, 0.5f, 0.09f, s + 2); }
    }
    /** Corpse Plate: stitched plates fly in round the body and are sewn together by a running thread. */
    private static void plates(MagicMesh m, float t, float dur) {
        float left = out(t, dur, 6), in = ease(t / 8); boolean me = own(m, 0, 0);
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + 1.6f * (1 - in) + t * 0.03f, d = 0.75f + 2.0f * (1 - in), x = cos(a) * d, z = sin(a) * d, y = G + (me ? 0.55f : 0.95f) + (i % 2 == 0 ? 0.3f : -0.15f);
            fig(m, PLATE, x, y, z, 0.033f * pop((t - i) / 4) * left, (float) Math.atan2(x, z), 0);
            float b = a + TAU / 6; thread(m, x, y + 0.15f, z, cos(b) * d, G + (me ? 0.55f : 0.95f) + (i % 2 == 0 ? -0.15f : 0.3f) + 0.15f, sin(b) * d, 0.012f, left * clamp((t - 7) / 4)); }
        flat(m, 0, G + 0.03f, 0, 1.1f * in, 0.07f, 20, S_WISP, t * 0.1f, left);
    }
    /** Reanimation: the ground darkens and a body climbs out of it, pulled up on threads. */
    private static void climb(MagicMesh m, float t, float dur) {
        float left = out(t, dur, 6), up = ease((t - 4) / (dur * 0.6f));
        pool(m, 0, 0, 1.15f * pop(t / 5), t, left);
        body(m, ZOMBIE, 0, G, 0, 1.95f * left, -PI / 2, up, up < 0.99f ? 2 : 0, t, WHITE);
        fig(m, BAR, 0, G + 3.3f, 0, 0.038f * pop(t / 5) * left, PI / 2, 0.25f * sin(t * 0.3f));
        for (int s = -1; s <= 1; s += 2) thread(m, 0, G + 3.3f, s * 0.22f, 0, G + 1.9f * up, s * 0.35f, 0.01f, left);
        clods(m, 0, 0, t - 4, dur - 4, 7, 0.4f, 1.0f, 0.6f, 0.1f, 5);
    }
    /** Marionette: the bar works above and a stitched puppet jerks to its feet on five strings. */
    private static void puppet(MagicMesh m, float t, float dur) {
        float left = out(t, dur, 5), up = ease(t / 11), jerk = (int) (t / 3) % 2 == 0 ? 0.09f : 0;
        float x = 2.0f, by = G + 3.4f + 0.12f * sin(t * 0.8f), tilt = 0.3f * sin(t * 0.55f);
        pool(m, x, 0, 0.8f * pop(t / 4), t, left);
        body(m, ZOMBIE, x, G + jerk, 0, 1.9f * left, -PI / 2, up, 4, t, WHITE);
        fig(m, BAR, x, by, 0, 0.055f * pop(t / 4) * left, PI / 2, tilt);
        float h = G + 1.9f * up + jerk; thread(m, x, by, 0, x, h, 0, 0.012f, left);
        for (int s = -1; s <= 1; s += 2) { thread(m, x, by + s * tilt * 0.4f, s * 0.38f, x - 0.1f, h - 1.05f, s * 0.38f, 0.012f, left); thread(m, x + 0.4f, by, s * 0.38f, x, h - 1.7f, s * 0.14f, 0.008f, 0.8f * left); }
    }
    /** Corpse Swap: a button-eyed cloth doll is left standing where the caster was, and its threads snap. */
    private static void swap(MagicMesh m, float t, float dur) {
        float left = out(t, dur, 5);
        PaintFigure.rest(); PaintFigure.bend(1, 0.2f, 0, 0.4f * sin(t * 0.3f)); PaintFigure.bend(2, 0, 0, -0.5f); PaintFigure.bend(3, 0, 0, 0.3f);
        if (left > 0.02f) DOLL.draw(m, 0, G, 0, 0.056f * pop(t / 3) * left, -PI / 2, 0.12f * sin(t * 0.5f), -99, 99, 0.1f, WHITE); PaintFigure.rest();
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6, q = ease((t - 4) / 8), x = cos(a) * (0.2f + 1.2f * q), z = sin(a) * (0.2f + 1.2f * q); thread(m, x * 0.5f, G + 2.4f - 1.4f * q, z * 0.5f, x, G + 3.1f - 2.4f * q, z, 0.01f, left * (1 - q * 0.6f)); }
        flat(m, 0, G + 0.03f, 0, 0.3f + 1.4f * ease(t / 9), 0.14f * (1 - clamp(t / dur)), 22, S_THREAD, 0, left); ringDust(m, 0, 0, 0.7f, t, 14, 10, 4); sparks(m, 0, G + 1.2f, 0, t, 10, 12, 1.3f, 2);
    }
    /** Corpse Legion: four dead rise at the corners, one after another, all worked from one bar high over the middle. */
    private static void legion(MagicMesh m, float t, float dur) {
        float left = out(t, dur, 12); float by = G + 6.0f + 0.2f * sin(t * 0.14f);
        fig(m, BAR, 0, by, 0, 0.13f * pop(t / 10) * left, t * 0.012f, 0.16f * sin(t * 0.2f));
        flat(m, 0, G + 0.03f, 0, 5.2f * ease(t / 10), 0.14f, 44, S_WISP, t * 0.008f, left); flat(m, 0, G + 0.035f, 0, 2.4f * ease(t / 14), 0.08f, 28, S_THREAD, -t * 0.02f, left);
        for (int k = 0; k < 4; k++) { float a = k * PI / 2 + PI / 4, x = cos(a) * 3.8f, z = sin(a) * 3.8f, up = ease((t - 4 - k * 4) / 16);
            pool(m, x, z, 1.0f * pop((t - k * 4) / 5), t, left);
            body(m, ZOMBIE, x, G, z, 2.0f * left, (float) Math.atan2(x, z), up, k % 2 == 0 ? 0 : 2, t + k * 3, WHITE);
            thread(m, x, G + 2.0f * up, z, x * 0.16f, by, z * 0.16f, 0.012f, left * up); clods(m, x, z, t - 4 - k * 4, 20, 6, 0.4f, 1.0f, 0.6f, 0.11f, k); }
    }
    /** One of the special dead: it climbs from its pool, takes its stance, and its number lights above it. */
    private static void named(MagicMesh m, float t, float dur, PaintFigure f, int n, float tall, int pose, float wide) {
        float left = out(t, dur, 7), up = ease((t - 3) / (dur * 0.45f));
        pool(m, 0, 0, wide * 1.2f * pop(t / 5), t, left);
        body(m, f, 0, G, 0, tall * left, -PI / 2, up, pose, t, WHITE);
        number(m, n, 0, G + tall + 1.1f, 0, left * clamp((t - dur * 0.35f) / 5));
        clods(m, 0, 0, t - 3, dur - 3, 8, wide * 0.5f, wide * 1.1f, wide * 0.6f, 0.11f, n);
        if (n == 4) for (int i = 0; i < 2; i++) { float q = 0.78f + 0.22f * frac(t * 0.07f + i / 2f); hoop(m, -0.45f, G + tall * q, 0, 0.2f + 0.2f * frac(t * 0.07f + i / 2f), 0.04f, 10, S_GOLD, t + i, left * sin(PI * q) * 0.8f); }
        else if (n == 3) flat(m, 0, G + 0.06f, 0, 0.5f + 3.2f * ease((t - 12) / 12), 0.35f * (1 - clamp((t - 12) / 16)), 28, S_CLOTH, 0, left * clamp((t - 11) / 2));
        else if (n == 2) for (int i = 0; i < 10; i++) { float a = i * TAU / 10 + t * 0.07f, q = frac(t * 0.035f + rnd(i, 2)); gem(m, cos(a) * 0.9f, G + q * (tall + 0.5f), sin(a) * 0.9f, 0.11f * left * up * sin(PI * q), t + i, i % 2 == 0 ? S_THREAD : S_WISP); }
        else if (n == 1) for (int i = 0; i < 3; i++) flat(m, 0, G + 0.5f + i * 0.9f + 0.15f * sin(t * 0.15f + i), 0, 1.3f - 0.25f * i, 0.04f, 24, S_LIT, t * (0.03f + 0.02f * i), left * up);
        else for (int i = 0; i < 6; i++) { float a = i * TAU / 6 - t * 0.09f, x = cos(a) * 1.25f, z = sin(a) * 1.25f, y = G + 1.3f + 0.6f * sin(t * 0.1f + i * 2); fig(m, NAIL, x, y, z, 0.032f * up * left * near(m, x, y, z), a, PI / 2); }
    }
    /** True Soul Corpse: a bar high above, threads down to bound wrists all round, and a ring of thread on the floor. */
    private static void pact(MagicMesh m, float t, float dur, float r) {
        float left = out(t, dur, 14), by = G + 5.2f + 0.2f * sin(t * 0.1f); boolean me = own(m, 0, 0);
        fig(m, BAR, 0, by, 0, 0.1f * pop(t / 9) * left, t * 0.015f, 0.14f * sin(t * 0.11f));
        flat(m, 0, G + 0.03f, 0, r * ease(t / 10), 0.1f, 36, S_THREAD, t * 0.012f, left); flat(m, 0, G + 0.035f, 0, r * 0.7f * ease(t / 14), 0.07f, 28, S_WISP, -t * 0.02f, left);
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + t * 0.012f, x = cos(a) * r, z = sin(a) * r, y = G + 1.05f + 0.12f * sin(t * 0.2f + i), on = left * ease((t - i * 2) / 8) * near(m, x, y, z);
            thread(m, x * 0.1f, by, z * 0.1f, x * 0.6f, (by + y) * 0.5f - 0.4f, z * 0.6f, 0.012f, on); thread(m, x * 0.6f, (by + y) * 0.5f - 0.4f, z * 0.6f, x, y, z, 0.012f, on);
            hoop(m, x, y, z, 0.17f * on, 0.045f, 8, S_THREAD, t * 0.3f + i, on); hoop(m, x, y - 0.09f, z, 0.17f * on, 0.035f, 8, S_WISP, -t * 0.3f, on);
            fig(m, SOUL, x, G + 1.9f + 0.2f * sin(t * 0.13f + i * 2), z, 0.02f * on, (float) Math.atan2(-x, -z), 0); }
        if (!me) flat(m, 0, G + 0.04f, 0, 0.8f * pop(t / 6), 0.06f, 14, S_THREAD, -t * 0.15f, left);
    }
    /** Grasping Dead: a ring of hands bursts up and clutches at ankles. */
    private static void clutch(MagicMesh m, float t, float dur, float r) {
        float left = out(t, dur, 5), up = ease(t / 5), shut = ease((t - 5) / 4);
        flat(m, 0, G + 0.03f, 0, r * ease(t / 6), 0.1f, 30, S_WISP, 0, left);
        for (int i = 0; i < 9; i++) { float a = i * 2.39996f, d = r * (0.45f + 0.5f * rnd(i, 1)), x = cos(a) * d, z = sin(a) * d;
            flat(m, x, G + 0.02f, z, 0.18f, 0.34f, 10, S_DEEP, i, left * up); PaintFigure.rest(); PaintFigure.bend(1, 1.0f * shut, 0, 0); PaintFigure.bend(2, 1.1f * shut, 0, 0);
            if (left > 0.02f) ARM.draw(m, x, G - 1.5f * (1 - up), z, 0.058f * left, (float) Math.atan2(-x, -z), 0.45f * shut, G, 99, 0.08f, WHITE); PaintFigure.rest(); }
        clods(m, 0, 0, t, dur, 12, r * 0.4f, r, 0.6f, 0.09f, 7);
    }
    /** Death Rattle: a ragged shock of torn cloth and rattling charms races outward. */
    private static void shock(MagicMesh m, float t, float dur, float r) {
        float left = out(t, dur, 7), q = ease(t / 11), d = 0.6f + (r - 0.6f) * q;
        for (int i = 0; i < 28; i++) { float a = i * TAU / 28, b = a + TAU / 28, da = d * (i % 2 == 0 ? 1.12f : 0.9f), db = d * (i % 2 == 0 ? 0.9f : 1.12f); beam(m, cos(a) * da, G + 0.12f + (i % 2) * 0.25f * (1 - q), sin(a) * da, cos(b) * db, G + 0.12f + ((i + 1) % 2) * 0.25f * (1 - q), sin(b) * db, 0.2f * (1 - 0.6f * q), 0.2f * (1 - 0.6f * q), i % 3 == 0 ? S_THREAD : S_WISP, left, left, false); }
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + 0.3f, x = cos(a) * d * 0.8f, z = sin(a) * d * 0.8f, y = G + 0.5f + 1.3f * sin(PI * clamp(t / 14)); fig(m, CHARM, x, y, z, 0.038f * left * near(m, x, y, z), t + i, t * 0.5f); }
        ringDust(m, 0, 0, d, t, 22, 12, 2);
    }
    /** Soul Abductor: soul lights are drawn back down into living bodies. */
    private static void souls(MagicMesh m, float t, float dur, float r) {
        float left = out(t, dur, 8); boolean me = own(m, 0, 0);
        flat(m, 0, G + 0.03f, 0, r * ease(t / 12), 0.12f, 44, S_THREAD, t * 0.01f, left);
        for (int i = 0; i < 9; i++) { float e = clamp((t - i * 1.5f) / (dur * 0.55f)); if (e <= 0) continue; float a0 = i * 2.39996f, d0 = 2.5f + (r - 2.5f) * rnd(i, 1), tx = cos(a0) * d0 * 0.45f, tz = sin(a0) * d0 * 0.45f;
            float a = a0 + 3.4f * (1 - e), d = (1 - e) * (1 - e) * (d0 + 1.0f), x = tx + cos(a) * d, z = tz + sin(a) * d, y = G + 1.0f + 3.6f * (1 - e) * (1 - e) + 0.3f * sin(PI * e);
            float on = left * (1 - smooth((e - 0.88f) / 0.12f)) * near(m, x, y, z); fig(m, SOUL, x, y, z, 0.04f * pop(e * 6) * on, (float) Math.atan2(tx - x, tz - z), 0);
            for (int j = 1; j <= 3; j++) { float f = e - j * 0.05f; if (f <= 0) continue; float aa = a0 + 3.4f * (1 - f), dd = (1 - f) * (1 - f) * (d0 + 1.0f); gem(m, tx + cos(aa) * dd, G + 1.0f + 3.6f * (1 - f) * (1 - f) + 0.3f * sin(PI * f), tz + sin(aa) * dd, 0.09f * on * (1 - j * 0.25f), t + j, S_WISP); }
            if (e > 0.85f) { flat(m, tx, G + 0.05f, tz, 0.3f + 1.0f * (e - 0.85f) / 0.15f, 0.1f, 14, S_LIT, 0, left * (1 - smooth((t - i * 1.5f - dur * 0.55f) / 8))); } }
        fig(m, BAR, 0, G + (me ? 4.2f : 3.6f), 0, 0.05f * pop(t / 6) * left, t * 0.05f, 0.2f * sin(t * 0.2f));
        for (int i = 0; i < 4; i++) { float a = i * PI / 2 + t * 0.05f; thread(m, cos(a) * 0.4f, G + (me ? 4.2f : 3.6f), sin(a) * 0.4f, cos(a) * r * 0.3f, G + 0.05f, sin(a) * r * 0.3f, 0.007f, left * 0.7f); }
    }
    /** Legion of the Dead: loose crowds of shadows climb out all round, strings go taut from a vast bar, and at the blow they all haul downward. */
    private static void march(MagicMesh m, float t, float dur) {
        float left = out(t, dur, 26), hit = t - 190; boolean me = own(m, 0, 0); float by = G + 13;
        flat(m, 0, G + 0.03f, 0, 17 * ease(t / 40), 0.18f, 32, S_WISP, t * 0.004f, left); flat(m, 0, G + 0.035f, 0, 10 * ease((t - 16) / 40), 0.12f, 28, S_THREAD, -t * 0.006f, left);
        fig(m, BAR, me ? 9 : 0, by - (me ? 6 : 0), 0, (me ? 0.2f : 0.34f) * pop((t - 90) / 40) * left, t * 0.006f, 0.1f * sin(t * 0.07f) + (hit >= 0 ? 0.35f * sin(PI * clamp(hit / 14)) : 0));
        for (int i = 0, k = m.some(8, 6); i < k; i++) { float a = i * 2.39996f, d = (me ? 8.5f : 4.5f) + 8f * rnd(i, 5), e = t - 14 - i * 14; if (e < 0) continue; float up = ease(e / 30), haul = hit < 0 ? 0 : ease(hit / 9), x = cos(a) * d * (1 - 0.35f * haul), z = sin(a) * d * (1 - 0.35f * haul);
            if (me && x > 2 && Math.abs(z) < 2.2f) { z += z < 0 ? -2.6f : 2.6f; }
            pool(m, x, z, 1.3f * pop(e / 8), t, left);
            body(m, ZOMBIE, x, G, z, (2.3f + 0.9f * rnd(i, 6)) * left * near(m, x, G + 1.5f, z), (float) Math.atan2(-x, -z), hit > 14 ? up * (1 - ease((hit - 14) / 30)) : up, hit >= 0 ? 2 : i % 3 == 0 ? 4 : 0, t + i * 5, alpha(i % 4 == 0 ? WHITE : 0xFF8090C0, 0.95f));
            thread(m, x, G + 2.4f * up, z, (me ? 9 : 0) + x * 0.08f, by - (me ? 6 : 0), z * 0.08f, hit >= 0 ? 0.05f : 0.014f, left * up * clamp((t - 110) / 30) * (hit > 20 ? 0 : 1)); }
        if (hit >= 0) { for (int i = 0; i < 2; i++) { float q = clamp((hit - i * 8) / 24); if (q > 0 && q < 1) flat(m, 0, G + 0.08f + 0.01f * i, 0, 17 * (1 - ease(q)) + 1, 0.9f * q, 32, i == 0 ? S_THREAD : S_LIT, i, left); }
            for (int i = 0; i < 8; i++) { float e = hit - 4 - i * 2; if (e < 0 || e > 30) continue; float a = i * 2.39996f, d = 3 + 9 * rnd(i, 2), x = cos(a) * d, z = sin(a) * d, y = G + 1 + e * 0.28f; fig(m, SOUL, x, y, z, 0.05f * (1 - e / 30) * left * near(m, x, y, z), a, 0); }
            clods(m, 0, 0, hit, 40, 9, 1.5f, 8, 2.4f, 0.2f, 7); ringDust(m, 0, 0, 6, hit, 24, 6, 2); }
    }
}
