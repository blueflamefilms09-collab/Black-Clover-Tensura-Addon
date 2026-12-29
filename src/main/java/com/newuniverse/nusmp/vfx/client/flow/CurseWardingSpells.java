package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Curse-Warding Magic: curses written as strands of pale violet runes, wound, laid, snapped shut and unwound. */
final class CurseWardingSpells extends MagicArt {
    private static final String[] PAGES = {"curse_warding_strike", "hex_eater", "curse_cleanse", "rune_step", "malevolent_femcantation", "curse_transfer", "mirror_ward", "unbound_slave", "ward_circle", "decaying_world", "exploding_life", "undying_curse", "spell_severing_curse", "quickening_curse", "detonation_hex", "rune_field", "ultimate_cursewarding"};
    private static final int STRIKE = 0, EATER = 1, CLEANSE = 2, STEP = 3, CHANT = 4, TRANSFER = 5, MIRROR = 6, SLAVE = 7, WARD = 8, DECAY = 9, EXPLODE = 10, UNDYING = 11, SEVER = 12, QUICKEN = 13, DETONATE = 14, FIELD = 15, ULTIMATE = 16;
    private static final float W0 = 192, W1 = 448;
    private static final int S_LILAC = 0, S_VIOL = 32, S_DEEP = 64, S_LIT = 96, S_INK = 128, S_PALE = 160;
    private static PaintFigure fg(String s) { return new PaintFigure("curse_warding_" + s, picture("magic_kit_curse_warding")); }
    private static final PaintFigure CHANTER = fg("chanter"), MAW = fg("eater"), SHEARS = fg("shears"), HEART = fg("heart"), CHARGE = fg("charge"), STONE = fg("stone"), BAR = fg("bar"), FRAME = fg("frame");
    @Override String[] pages() { return PAGES; }
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        G = -1.5f;
        switch (spell) { case STRIKE -> strike(m, t, dur, len); case EATER -> maw(m, t, dur, len); case STEP -> { step(m, t, dur, len); OwnEye.glimpse(m, t, len, 1.6f); } case CHANT -> chant(m, t, dur, len); case TRANSFER -> transfer(m, t, dur, len);
            case MIRROR -> reflect(m, t, dur, len); case SLAVE -> leash(m, t, dur, len); case EXPLODE -> dart(m, t, dur, len); case SEVER -> snip(m, t, dur, len); default -> { return false; } } return true;
    }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        G = 0.02f;
        switch (spell) { case CLEANSE -> peel(m, t, dur, Math.max(3, Math.min(9, r))); case CHANT -> singer(m, t, dur, Math.max(2.5f, Math.min(5, r))); case MIRROR -> panes(m, t, dur); case SLAVE -> collar(m, t, dur);
            case WARD -> ward(m, t, dur, Math.max(3, Math.min(8, r))); case DECAY -> decay(m, t, dur, Math.max(4, Math.min(9, r))); case EXPLODE -> shock(m, t, dur, Math.max(3, Math.min(7, r)));
            case UNDYING -> loop(m, t, dur); case ULTIMATE -> purge(m, t, dur); case FIELD -> field(m, t, dur, Math.max(3, Math.min(8, r))); default -> { return false; } } return true;
    }
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        G = -0.97f;
        switch (spell) { case STRIKE -> clamped(m, t, dur, p); case EATER -> bite(m, t, dur, p); case CLEANSE -> unwind(m, t, dur, p); case CHANT -> ear(m, t, dur); case TRANSFER -> sink(m, t, dur);
            case MIRROR -> { flash(m, t, dur, p); OwnEye.round(m, G); } case WARD -> flash(m, t, dur, p); case DECAY -> spill(m, t, dur, p); case EXPLODE -> swell(m, t, dur, p); case UNDYING -> flare(m, t, dur);
            case SEVER -> cut(m, t, dur); case QUICKEN -> quicken(m, t, dur); case DETONATE -> detonate(m, t, dur); default -> { return false; } } return true;
    }
    @Override float blow(int spell, float dur) { return switch (spell) { case ULTIMATE -> dur > 230 ? 190 : -1; default -> -1; }; }
    static final int WHITE = 0xFFFFFFFF, DUST = 0xFF8E7F70, MUD = 0xFF5A4238, SOIL = 0xFF6B4A32, TURF = 0xFF5C8A3A;
    static final float TAU = 6.2832f, PI = 3.1416f;
    static final int KIT = picture("magic_kit_curse_warding");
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
        for (int i = 0, k = m.some(many, many / 2); i < k; i++) { float a = i * 2.39996f + salt, up = rnd(i, salt) * 2 - 1, r = far * ease(q) * (0.4f + 0.6f * rnd(i, salt + 1)); gem(m, x + cos(a) * r * (1 - up * up * 0.5f), y + up * r * 0.8f, z + sin(a) * r * (1 - up * up * 0.5f), 0.07f * (1 - q), a + e, i % 3 == 0 ? S_LIT : i % 3 == 1 ? S_VIOL : S_LILAC); }
    }
    // ---------------------------------------------------------------- writing: the tape of glyphs, bare (BARE) or on its ink band (BAND)
    private static final int BARE = 352, BAND = 384;
    /** One quad of writing from a to b, {@code ux..uz} half its height; {@code cells} glyphs starting at {@code first}. */
    private static void slip(MagicMesh m, float ax, float ay, float az, float bx, float by, float bz, float ux, float uy, float uz, int row, int first, int cells, float aa, float ab) {
        if (aa <= 0.02f && ab <= 0.02f) return; int k = Math.floorMod(first, 17 - cells);
        for (int v = 0; v < 4; v++) { boolean end = v == 1 || v == 2; float w = v < 2 ? 1 : -1; Q[v * 5] = (end ? bx : ax) + ux * w; Q[v * 5 + 1] = (end ? by : ay) + uy * w; Q[v * 5 + 2] = (end ? bz : az) + uz * w; Q[v * 5 + 3] = (k + (end ? cells : 0)) * 32 / 512f; Q[v * 5 + 4] = (row + (v < 2 ? 0.5f : 31.5f)) / 512; C[v] = alpha(WHITE, end ? ab : aa); }
        m.face(KIT, false, Q, C);
    }
    /** A ribbon of writing round x,y,z: radius r0 to r1, climbing {@code rise}, from angle a0 through {@code sweep}; upright, or lying on the ground. */
    private static void arc(MagicMesh m, float x, float y, float z, float r0, float r1, float rise, float a0, float sweep, int n, float half, int row, int scroll, float left, boolean lie) {
        if (left <= 0.03f || r0 + r1 < 0.05f || half < 0.01f) return; if (!lie) half *= 1.5f; n = m.some(n, Math.max(3, n * 2 / 3));
        int cells = Math.max(1, Math.min(8, Math.round(Math.abs(sweep) * (r0 + r1) * 0.5f / n / (half * 2))));
        for (int i = 0; i < n; i++) { float q = (float) i / n, p = (float) (i + 1) / n, a = a0 + sweep * q, b = a0 + sweep * p, r = r0 + (r1 - r0) * q, s = r0 + (r1 - r0) * p, ca = cos(a), sa = sin(a), cb = cos(b), sb = sin(b);
            float ax = x + ca * r, az = z + sa * r, bx = x + cb * s, bz = z + sb * s;
            if (lie) slip(m, ax, y + rise * q, az, bx, y + rise * p, bz, ca * half, 0, sa * half, row, scroll + i * cells, cells, left, left);
            else slip(m, ax, y + rise * q, az, bx, y + rise * p, bz, 0, half, 0, row, scroll + i * cells, cells, left * near(m, ax, y + rise * q, az), left * near(m, bx, y + rise * p, bz)); }
    }
    /** A strand of writing from a to b that waves sideways and arches; only the first {@code grow} of it is out yet. */
    private static void strand(MagicMesh m, float ax, float ay, float az, float bx, float by, float bz, float wave, float waves, float phase, float arch, int n, float half, int row, int scroll, float grow, float left) {
        if (left <= 0.03f || grow <= 0.02f) return; half *= 1.55f; n = m.some(n, Math.max(3, n * 2 / 3));
        float dx = bx - ax, dy = by - ay, dz = bz - az, flat = (float) Math.sqrt(dx * dx + dz * dz), sx = flat < 0.01f ? 1 : -dz / flat, sz = flat < 0.01f ? 0 : dx / flat;
        int cells = Math.max(1, Math.min(8, Math.round((float) Math.sqrt(flat * flat + dy * dy) / n / (half * 2))));
        float px = ax, py = ay, pz = az, ph = half * 0.5f;
        for (int i = 1; i <= n; i++) { float q = grow * i / n, bow = sin(PI * q), w = wave * sin(q * waves * TAU + phase) * bow, x = ax + dx * q + sx * w, y = ay + dy * q + arch * bow, z = az + dz * q + sz * w, h = half * (0.55f + 0.45f * bow);
            slip(m, px, py, pz, x, y, z, 0, (ph + h) * 0.5f, 0, row, scroll + i * cells, cells, left * near(m, px, py, pz), left * near(m, x, y, z)); px = x; py = y; pz = z; ph = h; }
    }
    /** One glyph hanging in the air, turned to the eye. */
    private static void sign(MagicMesh m, float x, float y, float z, float half, int which, float turn, float left) {
        half *= 1.35f * near(m, x, y, z); if (left > 0.03f) bit(m, x, y, z, half, half, turn, (which & 15) * 32, BARE, 32, 32, alpha(WHITE, left));
    }
    /** One glyph written on the ground (or on a flat face over it). */
    private static void mark(MagicMesh m, float x, float y, float z, float half, int which, float turn, float left) { lay(m, x, y, z, half, turn, (which & 15) * 32, BARE, 32, WHITE, left); }
    /** Glyphs torn loose from a point: they tumble outwards and drift up, getting small. */
    private static void loose(MagicMesh m, float x, float y, float z, float e, float life, int many, float far, float half, int salt) {
        if (e < 0 || e > life) return; float q = e / life;
        for (int i = 0, k = m.some(many, many / 2); i < k; i++) { float a = i * 2.39996f + salt, r = far * ease(q) * (0.45f + 0.55f * rnd(i, salt)); sign(m, x + cos(a) * r, y + (rnd(i, salt + 1) * 1.6f - 0.6f) * r * 0.6f + 0.7f * q * q, z + sin(a) * r, half * (1 - q * q), i + salt, 0.9f * sin(e * 0.3f + i), 1); }
    }
    // ---------------------------------------------------------------- casts (eye at 0, along +x, ground G)
    /** The wind-up at the pointing hand: a small wheel of writing. */
    private static void point(MagicMesh m, float t, float dur) {
        float o = pop(t / 3) * out(t, dur, 4);
        for (int i = 0; i < 6; i++) { float a = t * 0.4f + i * TAU / 6; sign(m, HX + 0.25f, HY + 0.22f * sin(a) * o, HZ + 0.22f * cos(a) * o, 0.05f * o, i, a, o); }
    }
    /** Ward Strike: a spear of light wound in its own curse. */
    private static void strike(MagicMesh m, float t, float dur, float len) {
        point(m, t, Math.min(8, dur)); float end = Math.max(3, len), go = ease(clamp((t - 2) / Math.max(4, dur * 0.55f))), left = out(t, dur, 4); if (t < 2) return;
        float x = 1.3f + (end - 1.3f) * go, y = -0.45f + 0.15f * go, z = 0.4f * (1 - go);
        gem(m, x, y, z, 0.26f * left * (0.4f + 0.6f * near(m, x, y, z)), t * 0.8f, S_LIT); gem(m, x - 0.28f, y, z, 0.19f * left, -t, S_LILAC); gem(m, x - 0.5f, y, z, 0.08f * left, t, S_VIOL);
        for (int h = 0; h < 2; h++) { float tail = Math.max(0.9f, x - 3.2f), px = x, py = y, pz = z;
            for (int i = 1; i <= 8; i++) { float q = i / 8f, X = x + (tail - x) * q, a = t * 0.9f - q * 7 + h * PI, r = 0.12f + 0.3f * sin(PI * q), Y = y + sin(a) * r, Z = z + cos(a) * r; slip(m, px, py, pz, X, Y, Z, 0, 0.085f * (1 - 0.5f * q), 0, h == 0 ? BAND : BARE, i + h * 5 - (int) t, 2, left * near(m, px, py, pz), left * (1 - q * 0.7f) * near(m, X, Y, Z)); px = X; py = Y; pz = Z; } }
        strand(m, HX, HY, HZ, x - 0.6f, y, z, 0.15f, 1.5f, -t, 0, 8, 0.05f, BARE, (int) t, 1, 0.7f * left * out(t, dur * 0.8f, 6));
    }
    /** Hex Eater: a maw of black runes flies out, snapping, on a leash of writing. */
    private static void maw(MagicMesh m, float t, float dur, float len) {
        point(m, t, Math.min(8, dur)); if (t < 2) return; float end = Math.max(3, len), go = smooth((t - 2) / Math.max(5, dur * 0.6f)), left = out(t, dur, 4);
        float x = 1.8f + (end - 2.3f) * go, y = -0.55f + 0.2f * go + 0.1f * sin(t), z = 0.55f * (1 - go), open = 0.5f + 0.5f * sin(t * 1.3f);
        PaintFigure.bend(1, 0.75f * open, 0, 0); fig(m, MAW, x, y, z, 0.05f * pop((t - 2) / 4) * left * (0.3f + 0.7f * near(m, x, y, z)), PI / 2, -0.25f * open);
        strand(m, HX, HY, HZ, x - 0.35f, y, z, 0.3f, 1.2f, -t * 0.8f, -0.1f, 10, 0.07f, BAND, -(int) t, 1, left);
        for (int i = 0; i < 4; i++) sign(m, x - 0.4f - 0.3f * i, y + 0.25f * sin(t + i * 2), z + 0.25f * cos(t + i * 2), 0.06f * left, i + 3, t * 0.2f + i, 1);
    }
    /** Rune Step: footprints of writing stamped along the dash, ruled off by two lines. */
    private static void step(MagicMesh m, float t, float dur, float len) {
        float end = Math.max(3, len), left = out(t, dur, 8); int k = Math.max(4, Math.min(12, (int) (end * 1.3f)));
        for (int i = 0; i < k; i++) { float e = t - i * 0.6f; if (e < 0) break; float x = 0.9f + (end - 0.9f) * i / k, z = (i & 1) == 0 ? 0.34f : -0.34f, o = pop(e / 3), fade = left * (1 - 0.5f * smooth((e - 14) / 20));
            mark(m, x, G + 0.03f, z, 0.3f * o, i * 3, -PI / 2, fade); flat(m, x, G + 0.025f, z, 0.36f * o, 0.05f, 6, S_VIOL, i, fade);
            float up = out(e, 12, 8); if (e < 12) sign(m, x, G + 0.25f + e * 0.09f, z, 0.14f * up, i * 3, 0, up); }
        float run = clamp(t / 6);
        for (int s = -1; s <= 1; s += 2) strand(m, 0.7f, G + 0.09f, s * 0.75f, 0.7f + (end - 0.7f) * run, G + 0.09f, s * 0.75f, 0.1f, end / 4, t * 0.3f + s, 0, 8, 0.07f, BAND, s * (int) t, 1, left);
    }
    /** Malevolent Femcantation: the spoken curse coils out from the mouth to the ear. */
    private static void chant(MagicMesh m, float t, float dur, float len) {
        float end = Math.max(3, len), go = ease(clamp(t / Math.max(6, dur * 0.6f))), left = out(t, dur, 5);
        for (int h = 0; h < 2; h++) { float px = 0.8f, py = -0.2f, pz = h == 0 ? 0.3f : -0.3f;
            for (int i = 1; i <= 16; i++) { float q = go * i / 16f, x = 0.8f + (end - 0.8f) * q, r = 0.3f + 0.45f * sin(PI * q), a = q * end * 0.9f - t * 0.55f + h * PI, y = -0.25f + sin(a) * r, z = cos(a) * r; if (i > 1) slip(m, px, py, pz, x, y, z, 0, 0.1f, 0, h == 0 ? BAND : BARE, i * 2 + h * 7 - (int) t, 2, left * near(m, px, py, pz), left * near(m, x, y, z)); px = x; py = y; pz = z; } }
        for (int i = 0; i < 4; i++) { float e = (t * 0.07f + i * 0.25f) % 1, x = 0.9f + (end - 0.9f) * e; if (e < go) hoop(m, x, -0.3f, 0, 0.12f + 0.35f * sin(PI * e), 0.035f, 11, S_LILAC, t * 0.1f + i, left * near(m, x, -0.3f, 0)); }
    }
    /** Curse Transfer: dark knots of curse drawn out of the friend and hauled into the foe along twisted cords. */
    private static void transfer(MagicMesh m, float t, float dur, float len) {
        float end = Math.max(3, len), go = clamp(t / 6), left = out(t, dur, 5);
        strand(m, 0.8f, -0.55f, 0.25f, end, -0.3f, 0, 0.45f, end / 6, t * 0.4f, 0.6f, 12, 0.08f, BAND, -(int) t, go, left);
        strand(m, 0.8f, -0.55f, -0.25f, end, -0.3f, 0, 0.45f, end / 6, t * 0.4f + PI, 0.6f, 12, 0.08f, BARE, -(int) t, go, left);
        for (int i = 0; i < 4; i++) { float q = (t * 0.06f + i * 0.25f) % 1; if (q > go) continue; float x = 0.8f + (end - 0.8f) * q, y = -0.55f + 0.25f * q + 0.6f * sin(PI * q), s = (0.1f + 0.09f * sin(PI * q)) * left * near(m, x, y, 0);
            gem(m, x, y, 0, s, t * 0.5f + i, S_INK); arc(m, x, y, 0, s * 2.2f, s * 2.2f, 0, t * 0.6f + i, TAU, 8, 0.05f, BARE, i * 3, left, false); }
    }
    /** Mirror Ward answering: a pane of writing kicks the curse back. */
    private static void reflect(MagicMesh m, float t, float dur, float len) {
        float end = Math.max(3, len), go = ease(clamp(t / Math.max(4, dur * 0.5f))), left = out(t, dur, 5), x = 1.4f + (end - 1.4f) * go;
        for (int i = 0; i < 3; i++) slip(m, x - i * 0.35f, -0.45f + 0.26f * (i - 1), -0.5f, x - i * 0.35f, -0.45f + 0.26f * (i - 1), 0.5f, 0, 0.1f * left, 0, i == 1 ? BAND : BARE, i * 5 + (int) t, 5, left * near(m, x, 0, 0), left * near(m, x, 0, 0));
        beam(m, 1.1f, -0.45f, 0.45f, x, -0.45f, 0.45f, 0.01f, 0.05f, S_LIT, 0, left, true); beam(m, 1.1f, -0.45f, -0.45f, x, -0.45f, -0.45f, 0.01f, 0.05f, S_LIT, 0, left, true);
    }
    /** Unbound Slave: five strands leap from the fingers and take hold. */
    private static void leash(MagicMesh m, float t, float dur, float len) {
        float end = Math.max(3, len), go = ease(clamp(t / Math.max(4, dur * 0.4f))), left = out(t, dur, 5), pull = smooth((t - dur * 0.5f) / 4);
        for (int i = 0; i < 5; i++) { float s = i - 2; strand(m, HX, HY + 0.04f * s, HZ + 0.06f * s, end, -0.15f + 0.1f * (i % 2), 0.12f * s, (0.3f - 0.25f * pull) * (i % 2 == 0 ? 1 : -1), 1, t * 0.5f + i, (0.5f - 0.12f * i) * (1 - pull), 9, 0.045f, i % 2 == 0 ? BAND : BARE, i * 3 - (int) t, go, left); }
        if (go > 0.9f) hoop(m, end, -0.15f, 0, 0.55f - 0.25f * pull, 0.09f, 13, S_VIOL, t * 0.2f, left);
    }
    /** Exploding Life going in: a dark seed with two small circles round it. */
    private static void dart(MagicMesh m, float t, float dur, float len) {
        point(m, t, Math.min(8, dur)); float end = Math.max(3, len), go = ease(clamp((t - 2) / Math.max(4, dur * 0.6f))), left = out(t, dur, 4); if (t < 2) return;
        float x = 1.3f + (end - 1.3f) * go, y = -0.45f + 0.15f * go, z = 0.4f * (1 - go);
        gem(m, x, y, z, 0.17f * left, t * 0.6f, S_INK);
        hoop(m, x, y, z, 0.34f * left, 0.045f, 13, S_LIT, t * 0.5f, left); ring(m, x, y, z, cos(t * 0.4f), 0, sin(t * 0.4f), 0, 1, 0, 0.45f * left, 0.045f, 13, S_LILAC, t * 0.3f, left);
        for (int i = 0; i < 6; i++) sign(m, x - 0.3f - 0.3f * i, y + 0.2f * sin(t * 0.8f + i), z + 0.2f * cos(t * 0.8f + i), 0.09f * left * (1 - i / 7f), i, t * 0.1f, 1);
    }
    /** Spell-Severing Curse: a pair of thin blades of writing snips what is in front of them. */
    private static void snip(MagicMesh m, float t, float dur, float len) {
        float end = Math.max(3, len), go = ease(clamp(t / Math.max(5, dur * 0.6f))), left = out(t, dur, 4), shut = smooth((t - dur * 0.45f) / 3);
        float x = 1.6f + (end - 1.6f) * go, open = 0.55f * (1 - shut);
        PaintFigure.bend(1, 0, open, 0); PaintFigure.bend(2, 0, -open, 0); fig(m, SHEARS, x, -0.5f, 0, 0.033f * pop(t / 4) * left, PI / 2, 0);
        for (int s = -1; s <= 1; s += 2) strand(m, HX, HY, HZ, x - 0.45f, -0.5f, s * 0.3f, s * 0.3f, 0.5f, 0, 0, 7, 0.05f, BARE, s * (int) t, 1, left * 0.9f);
        if (shut > 0.5f) { float e = t - dur * 0.45f - 2, w = out(e, 8, 6); if (e >= 0) { beam(m, x + 0.6f, 0.3f, -0.8f, x + 0.6f, -1.2f, 0.8f, 0.0f, 0.05f, S_LIT, w, w, true); sparks(m, x + 0.6f, -0.45f, 0, e, 8, 8, 1.2f, 4); } }
    }
    // ---------------------------------------------------------------- on the ground (the caster stands at 0, looking along +x)
    /** Curse Cleanse: the writing on everyone nearby is peeled up, unwound and let go. */
    private static void peel(MagicMesh m, float t, float dur, float r) {
        float left = out(t, dur, 8), w = ease(clamp(t / 9)), e = 0.9f + (r - 0.9f) * w;
        arc(m, 0, 0.12f, 0, e, e, 0, t * 0.05f, TAU, 36, 0.11f, BARE, (int) t, left * (1 - 0.6f * smooth((t - 14) / 10)), false);
        flat(m, 0, G + 0.02f, 0, e, 0.09f, 40, S_LILAC, t * 0.02f, left);
        for (int i = 0; i < 3; i++) { float q = clamp((t - 2 - i * 3) / 16f), a = i * TAU / 3 + t * 0.13f; if (q > 0 && q < 1) arc(m, 0, 0.2f + q * 0.6f, 0, 1.1f + q, 1.3f + q * 2, 1.4f * q, a, 3.6f, 14, 0.13f * (1 - 0.6f * q), BAND, i * 5 - (int) t, (1 - q * q) * left, false); }
        for (int i = 0, k = m.some(24, 14); i < k; i++) { float q = frac(t * 0.028f + rnd(i, 2)), a = i * 2.39996f, d = 1.2f + (r - 1.2f) * rnd(i, 4); if (d > e) continue; sign(m, cos(a) * d, 0.2f + 2.6f * q, sin(a) * d, 0.13f * sin(PI * q), i, 0.6f * sin(t * 0.2f + i), left); }
    }
    /** The burst on one who was freed: a column of writing unwinds off them and drifts apart. */
    private static void unwind(MagicMesh m, float t, float dur, float p) {
        float q = clamp(t / Math.max(8, dur)), left = out(t, dur, 8);
        for (int h = 0; h < 2; h++) arc(m, 0, G + 0.2f + q * 0.9f, 0, 0.6f + 0.5f * q * q, 0.65f + 1.1f * q * q, 1.6f, h * PI + t * 0.2f, 5.0f, 16, 0.1f * (1 - 0.5f * q), h == 0 ? BAND : BARE, h * 7 - (int) t, left, false);
        flat(m, 0, G + 0.03f, 0, 0.4f + ease(q) * 0.9f, 0.08f, 20, S_PALE, 0, left); loose(m, 0, 0.4f, 0, t - 4, dur - 4, 10, 1.6f, 0.1f, 5);
    }
    /** Malevolent Femcantation: the singer rises behind the cursed one and the song spreads over the ground in rings of writing. */
    private static void singer(MagicMesh m, float t, float dur, float r) {
        float left = out(t, dur, 8), up = ease(clamp(t / 8)), mouth = 0.5f + 0.5f * sin(t * 0.9f);
        PaintFigure.bend(2, 0.28f * mouth, 0, 0); PaintFigure.bend(3, 0, 0, -0.45f * up); PaintFigure.bend(4, 0, 0, 0.45f * up); fig(m, CHANTER, 1.3f, G + 0.35f * up + 0.1f * sin(t * 0.2f), 0, 0.072f * pop(t / 6) * left, -PI / 2, -0.08f);
        for (int i = 0; i < 3; i++) { float q = frac(t / 18f + i / 3f), e = 0.6f + (r - 0.6f) * q; if (t > i * 6) arc(m, 0, G + 0.04f + i * 0.004f, 0, e, e, 0, i * 2 + t * 0.03f, TAU, 30, 0.2f, BARE, i * 5, (1 - q) * left, true); }
        arc(m, 0, G + 0.2f, 0, 0.9f, 0.9f, 2.0f, -t * 0.2f, TAU * 1.6f, 30, 0.09f, BAND, (int) t, left * up, false);
        for (int i = 0, k = m.some(10, 6); i < k; i++) { float q = frac(t * 0.05f + i * 0.1f), a = PI + (i - 4.5f) * 0.3f, d = q * 3.2f; sign(m, 1.0f + cos(a) * d, G + 2.2f + 0.3f * sin(q * 9 + i) - 0.4f * q, sin(a) * d, 0.16f * sin(PI * q), i, 0.5f * sin(t * 0.3f + i), left); }
    }
    /** The curse reaches the ear: a narrowing coil round the head. */
    private static void ear(MagicMesh m, float t, float dur) {
        float q = ease(clamp(t / 8)), left = out(t, dur, 6), r = 1.5f - 1.05f * q;
        for (int i = 0; i < 3; i++) arc(m, 0, 0.55f + 0.2f * i - 0.2f, 0, r + 0.12f * i, r + 0.1f * i, 0.12f, i * 2.1f + t * (i == 1 ? -0.35f : 0.35f), 4.4f, 12, 0.08f, i == 1 ? BARE : BAND, i * 4 - (int) t, left, false);
        if (t > 8) { float e = t - 8; flat(m, 0, G + 0.03f, 0, 0.5f + 1.8f * ease(e / 10), 0.12f, 22, S_VIOL, 0, out(e, 12, 9)); sparks(m, 0, 0.7f, 0, e, 9, 9, 1.3f, 8); }
    }
    /** The knots arrive: they are wrapped round the foe and pulled tight. */
    private static void sink(MagicMesh m, float t, float dur) {
        float q = ease(clamp(t / 7)), left = out(t, dur, 7);
        for (int i = 0; i < 5; i++) { float a = i * TAU / 5 + t * 0.15f, d = 1.7f * (1 - q) + 0.42f, y = -0.6f + 0.33f * i; gem(m, cos(a) * d, y, sin(a) * d, 0.11f * left, t + i, S_INK); strand(m, cos(a) * d, y, sin(a) * d, cos(a + 2) * 0.4f, y + 0.2f, sin(a + 2) * 0.4f, 0.2f, 1, t + i, 0, 5, 0.05f, i % 2 == 0 ? BAND : BARE, i * 3, 1, left); }
        arc(m, 0, -0.35f, 0, 1.4f - 0.9f * q, 1.4f - 0.9f * q, 0.3f, t * 0.3f, TAU, 18, 0.11f, BAND, -(int) t, left, false); flat(m, 0, G + 0.03f, 0, 1.0f, 0.1f, 20, S_VIOL, t * 0.05f, left);
    }
    /** Mirror Ward: three standing panes of writing turn about the caster; the way ahead stays open. */
    private static void panes(MagicMesh m, float t, float dur) {
        float left = out(t, dur, 8), up = ease(clamp(t / 7));
        for (int i = 0; i < 3; i++) { float a = PI + (i - 1) * 1.95f + 0.18f * sin(t * 0.07f + i), x = cos(a) * 1.55f, z = sin(a) * 1.55f, tx = -sin(a) * 0.55f, tz = cos(a) * 0.55f, y = G + 1.2f * up + 0.07f * sin(t * 0.2f + i * 2), o = up * left;
            fig(m, FRAME, x, y - 0.85f * up, z, 0.075f * up * left, (float) Math.atan2(-x, -z), 0);
            for (int j = 0; j < 3; j++) slip(m, x - tx, y - 0.42f + j * 0.42f, z - tz, x + tx, y - 0.42f + j * 0.42f, z + tz, 0, 0.13f * up, 0, j == 1 ? BAND : BARE, j * 4 + i * 3 + (int) (t * (j % 2 == 0 ? 0.6f : -0.6f)), 4, (j % 2 == 0 ? 0.75f : 1) * o, (j % 2 == 0 ? 0.75f : 1) * o); }
        flat(m, 0, G + 0.02f, 0, 1.55f, 0.08f, 30, S_LILAC, -t * 0.03f, left); arc(m, 0, G + 0.035f, 0, 1.95f, 1.95f, 0, t * 0.04f, TAU, 30, 0.17f, BARE, 0, left, true);
    }
    /** A pane takes a blow: a ring of writing flashes outwards. */
    private static void flash(MagicMesh m, float t, float dur, float p) {
        float q = ease(clamp(t / 9)), left = out(t, dur, 8), s = Math.max(0.5f, Math.min(1.6f, p));
        hoop(m, 0, 0, 0, (0.4f + 1.1f * q) * s, 0.08f, 22, S_LIT, t * 0.1f, left); arc(m, 0, 0, 0, (0.3f + 1.0f * q) * s, (0.3f + 1.0f * q) * s, 0, t * 0.15f, TAU, 16, 0.12f, BARE, (int) t, left, false);
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + 0.3f; beam(m, cos(a) * 0.3f * s, sin(a) * 0.3f * s, 0, cos(a) * (0.5f + 1.4f * q) * s, sin(a) * (0.5f + 1.4f * q) * s, 0, 0.04f, 0.005f, S_LILAC, left, 0, false); }
        loose(m, 0, 0, 0, t, dur, 8, 1.7f * s, 0.11f, 9);
    }
    /** Unbound Slave: the control bar over the foe, its strands hanging, the collar of writing closing round the neck. */
    private static void collar(MagicMesh m, float t, float dur) {
        float left = out(t, dur, 8), shut = ease(clamp(t / 10)), jerk = 0.12f * sin(t * 0.55f) * sin(t * 0.13f), y = G + 3.3f + 0.2f * sin(t * 0.17f);
        fig(m, BAR, 0, y, jerk, 0.05f * pop(t / 6) * left, t * 0.04f, jerk);
        for (int i = 0; i < 5; i++) { float a = i * TAU / 5 + t * 0.04f; strand(m, cos(a) * 0.65f, y, sin(a) * 0.65f + jerk, cos(a) * 0.42f, G + 1.45f, sin(a) * 0.42f, 0.1f, 1.5f, t * 0.4f + i, 0, 6, 0.045f, i % 2 == 0 ? BAND : BARE, i * 3 + (int) t, shut, left); }
        float r = 1.3f - 0.82f * shut + 0.05f * sin(t * 0.7f);
        arc(m, 0, G + 1.45f, 0, r, r, 0, t * 0.1f, TAU, 16, 0.13f, BAND, (int) (t * 0.5f), left, false); flat(m, 0, G + 1.62f, 0, r, 0.05f, 16, S_LIT, 0, left); flat(m, 0, G + 1.28f, 0, r, 0.05f, 16, S_LIT, 0, left);
        arc(m, 0, G + 0.035f, 0, 1.4f, 1.4f, 0, -t * 0.05f, TAU, 24, 0.19f, BARE, 3, left, true);
    }
    /** Ward Circle: a sanctuary ruled on the ground, four stones, a slow wall of writing turning over its rim. */
    private static void ward(MagicMesh m, float t, float dur, float r) {
        float left = out(t, dur, 12), w = ease(clamp(t / 14)), e = r * w;
        flat(m, 0, G + 0.015f, 0, e, 0.11f, 48, S_PALE, 0, left); flat(m, 0, G + 0.015f, 0, e * 0.62f, 0.07f, 36, S_LILAC, 0, left); flat(m, 0, G + 0.015f, 0, Math.min(1.2f, e * 0.25f), 0.06f, 20, S_VIOL, t * 0.02f, left);
        arc(m, 0, G + 0.03f, 0, e * 0.81f, e * 0.81f, 0, t * 0.02f, TAU, 40, 0.34f, BARE, 0, left * 0.95f, true); arc(m, 0, G + 0.032f, 0, e * 0.42f, e * 0.42f, 0, -t * 0.03f, TAU, 24, 0.24f, BARE, 7, left * 0.8f, true);
        for (int i = 0; i < 4; i++) { float a = i * TAU / 4 + PI / 4, x = cos(a) * r, z = sin(a) * r, up = ease(clamp((t - 4 - i * 2) / 8f));
            if (up <= 0) continue; fig(m, STONE, x, G - 2.0f * (1 - up) * 0.9f, z, 0.07f * left, (float) Math.atan2(-x, -z), 0); clods(m, x, z, t - 4 - i * 2, 20, 5, 0.4f, 1.1f, 0.8f, 0.09f, i + 3);
            sign(m, x * 0.97f, G + 2.4f + 0.15f * sin(t * 0.15f + i), z * 0.97f, 0.22f, i * 4 + 1, 0, up * left); }
        for (int k = 0; k < 2; k++) arc(m, 0, G + 0.3f + 2.3f * k, 0, e, e, 0, t * (k == 0 ? 0.025f : -0.025f), TAU, 36, 0.085f, k == 0 ? BAND : BARE, k * 6, left * (k == 0 ? 0.8f : 0.65f) * w, false);
        for (int i = 0, n = m.some(14, 8); i < n; i++) { float q = frac(t * 0.016f + rnd(i, 7)), a = i * 2.39996f, d = 1.3f + (r - 1.8f) * rnd(i, 8); sign(m, cos(a) * d, G + 0.2f + 2.2f * q, sin(a) * d, 0.11f * sin(PI * q) * w, i, 0, left); }
    }
    /** Decaying World: long strands of writing pour out of the caster in all directions, crawl and unmake. */
    private static void decay(MagicMesh m, float t, float dur, float r) {
        float left = out(t, dur, 14), go = ease(clamp((t - 2) / 16));
        for (int i = 0, k = m.some(14, 10); i < k; i++) { float a = i * TAU / k + 0.2f * sin(i * 3.1f) + t * 0.006f, len = r * (0.7f + 0.3f * rnd(i, 1)), ca = cos(a), sa = sin(a), high = (i % 3 == 0 ? 2.4f : i % 3 == 1 ? 0.5f : 1.2f) * (own(m, 0, 0) ? 0.4f : 1);      // low before its caster's own eyes
            strand(m, ca * 1.1f, G + 0.15f, sa * 1.1f, ca * len, G + 0.12f + (i % 3 == 0 ? 1.4f * (0.5f + 0.5f * sin(t * 0.09f + i)) : 0), sa * len, 0.7f, 1.2f, t * 0.17f + i * 2, high * (0.6f + 0.4f * sin(t * 0.07f + i)), 11, 0.13f, i % 2 == 0 ? BAND : BARE, i * 5 - (int) (t * 0.7f), go, left);
            if (go > 0.9f) { float e = frac(t * 0.05f + rnd(i, 2)); sign(m, ca * len, G + 0.3f + 1.4f * e, sa * len, 0.2f * sin(PI * e), i, 0, left); } }
        arc(m, 0, G + 0.03f, 0, 1.0f, 1.0f, 0, t * 0.08f, TAU, 20, 0.22f, BARE, 2, left, true); arc(m, 0, G + 0.028f, 0, r * go, r * go, 0, -t * 0.02f, TAU, 44, 0.3f, BAND, 0, left * 0.85f, true);
        for (int i = 0, k = m.some(22, 12); i < k; i++) { float q = frac(t * 0.025f + rnd(i, 5)), a = i * 2.39996f, d = 1.8f + (r - 1.8f) * rnd(i, 6); gem(m, cos(a) * d * go, G + 2.0f * q, sin(a) * d * go, 0.08f * sin(PI * q) * left, t * 0.2f + i, i % 2 == 0 ? S_VIOL : S_INK); }
    }
    /** Decaying World breaking out: a ring of strands thrown from the middle. */
    private static void spill(MagicMesh m, float t, float dur, float p) {
        float q = ease(clamp(t / 12)), left = out(t, dur, 10);
        for (int i = 0, k = m.some(9, 6); i < k; i++) { float a = i * TAU / k + 0.3f; strand(m, cos(a) * 0.4f, -0.2f, sin(a) * 0.4f, cos(a) * 3.2f, G + 0.1f, sin(a) * 3.2f, 0.35f, 1, i * 2 + t * 0.2f, 1.6f, 9, 0.11f, i % 2 == 0 ? BAND : BARE, i * 3 - (int) t, q, left); }
        flat(m, 0, G + 0.03f, 0, 0.5f + 3.0f * q, 0.14f, 32, S_VIOL, 0, left);
    }
    /** Exploding Life: two circles of writing round a dark mass in the belly, the body swelling with light; the last one bursts. */
    private static void swell(MagicMesh m, float t, float dur, float p) {
        if (p >= 1.5f) { blast(m, t, dur, 1.35f); return; }
        float g = Math.max(0.3f, p) * 1.5f, left = out(t, dur, 3), beat = 1 + 0.18f * sin(t * 1.6f);
        gem(m, 0, -0.1f, 0, 0.16f * g * beat, t * 0.3f, S_INK); gem(m, 0, -0.1f, 0, 0.09f * g * beat, -t * 0.5f, S_VIOL);
        ring(m, 0, -0.1f, 0, 1, 0, 0, 0, cos(0.5f), sin(0.5f), (0.5f + 0.35f * g) * beat, 0.06f, 20, S_LIT, t * 0.4f, left); ring(m, 0, -0.1f, 0, cos(0.7f), sin(0.7f), 0, 0, 0, 1, (0.65f + 0.4f * g) * beat, 0.06f, 20, S_LILAC, -t * 0.4f, left);
        arc(m, 0, -0.1f, 0, 0.55f + 0.3f * g, 0.55f + 0.3f * g, 0, t * 0.25f, TAU, 14, 0.08f, BARE, (int) t, left, false);
        for (int i = 0; i < 7; i++) { float a = i * 2.39996f, up = rnd(i, 3) - 0.5f, o = frac(t * 0.11f + rnd(i, 4)) * g; beam(m, cos(a) * 0.25f, -0.1f + up * 0.5f, sin(a) * 0.25f, cos(a) * (0.3f + o), -0.1f + up * (0.6f + o), sin(a) * (0.3f + o), 0.035f, 0.0f, S_LIT, left, 0, true); }
    }
    /** The burst itself: light, broken circles, writing flung every way, the ground heaved up. */
    private static void blast(MagicMesh m, float t, float dur, float s) {
        float q = ease(clamp(t / 9)), left = out(t, dur, 12);
        if (t < 7) { float c = 1 - t / 7; gem(m, 0, 0, 0, (0.3f + 0.6f * q) * s * c, t, S_LIT); }
        for (int i = 0, k = m.some(14, 9); i < k; i++) { float a = i * 2.39996f, up = rnd(i, 13) * 1.6f - 0.5f, d = (0.4f + 3.4f * q) * s * (0.6f + 0.4f * rnd(i, 14)), c = out(t, 16, 11);
            beam(m, cos(a) * d * 0.35f, up * d * 0.3f, sin(a) * d * 0.35f, cos(a) * d, up * d * 0.8f, sin(a) * d, 0.09f * s, 0.01f, i % 3 == 0 ? S_LIT : i % 3 == 1 ? S_LILAC : S_INK, c, c * 0.3f, true); }
        ring(m, 0, 0, 0, 1, 0, 0, 0, 0.8f, 0.6f, (0.6f + 2.6f * q) * s, 0.14f * (1 - q) + 0.03f, 28, S_LILAC, t * 0.1f, left); ring(m, 0, 0, 0, 0.7f, 0.7f, 0, 0, 0, 1, (0.5f + 2.1f * q) * s, 0.12f * (1 - q) + 0.03f, 28, S_PALE, -t * 0.1f, left);
        loose(m, 0, 0, 0, t, dur, 18, 3.6f * s, 0.2f * s, 17); flat(m, 0, G + 0.04f, 0, (0.5f + 3.2f * q) * s, 0.2f * (1 - q) + 0.05f, 36, S_VIOL, 0, left);
        clods(m, 0, 0, t, dur, 14, 0.5f, 2.2f * s, 1.6f * s, 0.12f, 21); ringDust(m, 0, 0, 2.4f * s, t, 18, 10, 23);
    }
    /** What Exploding Life leaves on the ground: scorched rings of writing. */
    private static void shock(MagicMesh m, float t, float dur, float r) {
        float q = ease(clamp(t / 10)), left = out(t, dur, 10);
        arc(m, 0, G + 0.03f, 0, r * q, r * q, 0, 0, TAU, 36, 0.3f, BAND, 1, left, true); arc(m, 0, G + 0.035f, 0, r * q * 0.55f, r * q * 0.55f, 0, 1, TAU, 22, 0.22f, BARE, 8, left, true);
        for (int i = 0; i < 9; i++) { float a = i * TAU / 9 + 0.2f * sin(i * 5f); strand(m, cos(a) * 0.5f, G + 0.08f, sin(a) * 0.5f, cos(a) * r * (0.75f + 0.25f * rnd(i, 1)), G + 0.08f, sin(a) * r * (0.75f + 0.25f * rnd(i, 1)), 0.35f, 1.3f, i, 0, 6, 0.07f, BARE, i, q, left); }
    }
    /** Undying Curse: the heart over the caster inside a closed loop of writing, which breaks once and closes again. */
    private static void loop(MagicMesh m, float t, float dur) {
        float left = out(t, dur, 10), w = ease(clamp(t / 9)), beat = 1 + 0.14f * Math.max(0, sin(t * 0.55f)), y = G + 2.75f, gap = 1.5f * smooth((t - dur * 0.45f) / 5) * (1 - smooth((t - dur * 0.62f) / 8));
        loose(m, 0, G + 1.1f, 0, t, 16, 10, 2.2f, 0.12f, 7); fig(m, HEART, 0, y, 0, 0.03f * pop(t / 7) * beat * left, PI / 2, 0);
        ring(m, 0, y, 0, 0, 0, 1, 0, 1, 0, 0.55f * w, 0.05f, 20, S_LIT, t * 0.1f, left);
        arc(m, 0, G + 1.1f, 0, 0.95f, 0.95f, 0, PI + gap / 2 + t * 0.09f, (TAU - gap) * w, 24, 0.12f, BAND, (int) (t * 0.5f), left, false);
        if (gap > 0.1f) sparks(m, cos(t * 0.09f + PI) * 0.95f, G + 1.1f, sin(t * 0.09f + PI) * 0.95f, t - dur * 0.45f, 12, 9, 1.1f, 31);
        for (int i = 0; i < 2; i++) strand(m, cos(i * PI + t * 0.09f) * 0.95f, G + 1.15f, sin(i * PI + t * 0.09f) * 0.95f, 0, y - 0.25f, 0, 0.2f, 1, t * 0.3f + i * 3, 0, 7, 0.045f, BARE, i * 4 - (int) t, w, left);
        arc(m, 0, G + 0.03f, 0, 1.3f * w, 1.3f * w, 0, t * 0.04f, TAU, 24, 0.2f, BARE, 4, left, true);
    }
    /** The loop answers the deadly blow. */
    private static void flare(MagicMesh m, float t, float dur) {
        float q = ease(clamp(t / 9)), left = out(t, dur, 10);
        for (int i = 0; i < 3; i++) { float e = clamp((t - i * 3) / 10f); if (e > 0) arc(m, 0, G + 0.3f + i * 0.55f, 0, 1.6f - 1.0f * ease(e), 1.6f - 1.0f * ease(e), 0, i * 2 + t * 0.2f, TAU, 16, 0.1f, i == 1 ? BARE : BAND, i * 5, left, false); }
        flat(m, 0, G + 0.03f, 0, 0.4f + 2.0f * q, 0.14f, 28, S_LILAC, 0, left); for (int i = 0; i < 6; i++) { float a = i * TAU / 6, up = 2.6f * ease(clamp((t - i) / 14f)); beam(m, cos(a) * 0.8f, G, sin(a) * 0.8f, cos(a) * 0.55f, G + up, sin(a) * 0.55f, 0.02f, 0.003f, S_LIT, left * near(m, cos(a), G + 1.6f, sin(a)), 0, false); }
    }
    /** The snip lands: a clean cut across, and the two ends of what was tied fall apart. */
    private static void cut(MagicMesh m, float t, float dur) {
        float q = ease(clamp(t / 5)), left = out(t, dur, 8), fall = Math.max(0, t - 5) * 0.09f;
        beam(m, 0, 1.0f, -1.2f, 0, 1.0f - 2.0f * q, -1.2f + 2.4f * q, 0.005f, 0.09f, S_LIT, out(t, 10, 7), out(t, 10, 7), true); beam(m, 0.02f, 1.0f, 1.2f, 0.02f, 1.0f - 2.0f * q, 1.2f - 2.4f * q, 0.005f, 0.06f, S_LILAC, out(t, 12, 7), out(t, 12, 7), true);
        for (int s = -1; s <= 1; s += 2) strand(m, 0, 0.1f, s * 0.15f, 0, 0.35f - fall * 1.6f, s * (1.5f + fall), 0.25f, 1, t * 0.4f + s, -0.2f, 7, 0.09f, BAND, s * 3, 1, left);
        sparks(m, 0, 0, 0, t - 3, 9, 12, 1.4f, 33); loose(m, 0, 0, 0, t - 3, dur - 3, 8, 1.5f, 0.11f, 35);
    }
    /** Quickening Curse: writing that races round the body faster and faster, streaking upwards. */
    private static void quicken(MagicMesh m, float t, float dur) {
        float left = out(t, dur, 8), spin = t * 0.2f + t * t * 0.012f;
        for (int i = 0; i < 3; i++) { float y = G + 0.25f + frac(t * 0.045f + i / 3f) * 1.7f; arc(m, 0, y, 0, 0.85f, 0.85f, 0.25f, spin + i * 2.1f, 2.6f, 9, 0.085f, i == 1 ? BAND : BARE, i * 5 - (int) t, left, false); }
        for (int i = 0; i < 9; i++) { float a = i * 2.39996f, e = frac(t * 0.1f + rnd(i, 41)); beam(m, cos(a) * 0.9f, G + 2.2f * e, sin(a) * 0.9f, cos(a) * 0.9f, G + 2.2f * e + 0.5f, sin(a) * 0.9f, 0.022f, 0.002f, S_LIT, left * sin(PI * e), 0, false); }
        flat(m, 0, G + 0.03f, 0, 1.05f * pop(t / 5), 0.09f, 22, S_LILAC, spin, left); loose(m, 0, 0.3f, 0, t, 14, 10, 2.0f, 0.1f, 43); arc(m, 0, G + 0.035f, 0, 1.35f, 1.35f, 0, -spin * 0.5f, TAU, 22, 0.19f, BARE, 6, left, true);
    }
    /** Detonation Hex: a dial of glyphs counts down on the charge, then it goes off. */
    private static void detonate(MagicMesh m, float t, float dur) {
        if (t >= 9) { blast(m, t - 9, Math.max(14, dur - 9), 1.0f); return; }
        float q = t / 9, o = pop(t / 3);
        fig(m, CHARGE, 0, -0.1f, 0, 0.042f * o * (1 + 0.3f * q * sin(t * 2.6f)), t * 0.4f, 0);
        for (int i = 0; i < 8; i++) { float a = -i * TAU / 8 + PI / 2; boolean lit = i <= t; sign(m, 0, -0.1f + sin(a) * 1.05f * o, cos(a) * 1.05f * o, lit ? 0.19f : 0.1f, i, 0, lit ? 1 : 0.55f); }
        hoop(m, 0, -0.1f, 0, 1.35f - 0.5f * q, 0.05f, 22, S_LIT, -t * 0.3f, 1); flat(m, 0, G + 0.03f, 0, 3.4f * o, 0.07f, 36, S_VIOL, t * 0.1f, 1);
    }
    /** Rune Field: loose glyphs written all over the ground wake in waves and stand up out of it. */
    private static void field(MagicMesh m, float t, float dur, float r) {
        float left = out(t, dur, 12);
        flat(m, 0, G + 0.012f, 0, r * ease(clamp(t / 8)), 0.1f, 44, S_LILAC, t * 0.01f, left); flat(m, 0, G + 0.012f, 0, r * 0.93f * ease(clamp(t / 10)), 0.04f, 44, S_VIOL, -t * 0.01f, left);
        for (int i = 0, k = m.some(46, 30); i < k; i++) { float a = i * 2.39996f, d = 1.1f + (r - 1.6f) * (float) Math.sqrt((i + 0.5f) / k), x = cos(a) * d, z = sin(a) * d, born = t - d * 1.4f; if (born < 0) continue;
            float wave = frac(t / 26f - d / (r * 1.3f)), lit = Math.max(0, 1 - wave * 4); float o = pop(born / 5);
            mark(m, x, G + 0.025f, z, (0.3f + 0.14f * lit) * o, i * 5, a * 1.7f, left); flat(m, x, G + 0.018f, z, 0.36f * o, 0.05f, 6, lit > 0.3f ? S_PALE : S_VIOL, a, left);
            if (lit > 0.05f && i % 2 == 0) { sign(m, x, G + 0.3f + 1.3f * (1 - lit), z, 0.24f * lit, i * 5, 0, left); beam(m, x, G, z, x, G + 1.5f * lit, z, 0.05f, 0.005f, S_LILAC, lit * left, 0, false); } }
    }
    /** The Ultimate: writing gathers in a great turning tower about the caster, then sweeps the whole field clean. */
    private static void purge(MagicMesh m, float t, float dur) {
        float hit = dur > 230 ? 190 : dur * 0.67f, left = out(t, dur, 20);
        if (t < hit) { float w = t / hit, g = ease(clamp(t / 40));
            arc(m, 0, G + 0.035f, 0, 16 * ease(clamp(t / 60)), 16 * ease(clamp(t / 60)), 0, t * 0.006f, TAU, 56, 0.55f, BAND, 0, 0.9f, true); arc(m, 0, G + 0.04f, 0, 9 * ease(clamp((t - 20) / 50)), 9 * ease(clamp((t - 20) / 50)), 0, -t * 0.01f, TAU, 40, 0.45f, BARE, 3, 1, true); flat(m, 0, G + 0.02f, 0, 3.0f * g, 0.14f, 32, S_PALE, t * 0.01f, 1);
            for (int i = 0; i < 6; i++) { float born = clamp((t - 10 - i * 18) / 30f); if (born <= 0) continue; float rr = 3.0f + i * 0.45f; arc(m, 0, G + (i == 0 ? 0.3f : 1.6f + i * 1.05f), 0, rr, rr + 0.3f, 0.5f, t * (i % 2 == 0 ? 0.03f : -0.03f) + i + t * t * 0.00012f * (i % 2 == 0 ? 1 : -1), 5.2f * born, 24, 0.19f, i % 2 == 0 ? BAND : BARE, i * 3, born, false); }
            float up = ease(clamp((t - 60) / 40f)); if (up > 0) { PaintFigure.bend(2, 0.2f + 0.2f * sin(t * 0.35f), 0, 0); PaintFigure.bend(3, 0, 0, -1.0f * up); PaintFigure.bend(4, 0, 0, 1.0f * up); fig(m, CHANTER, -4.0f, G + 2.0f * up + 0.2f * sin(t * 0.08f), 0, 0.22f * up, PI / 2, 0.05f); }
            for (int i = 0, k = m.some(44, 28); i < k; i++) { float q = frac(t * 0.012f * (1 + w) + rnd(i, 1)), a = i * 2.39996f + t * 0.02f, d = 14 * (1 - q) + 1.5f; sign(m, cos(a) * d, G + 0.3f + 7 * q * q * rnd(i, 2), sin(a) * d, 0.3f * sin(PI * q) * g, i, sin(t * 0.1f + i), 1); }
            for (int i = 0; i < 8; i++) { float a = i * TAU / 8, born = clamp((t - 100 - i * 6) / 20f); strand(m, cos(a) * 14, G + 0.2f, sin(a) * 14, cos(a) * 3, G + 5.5f, sin(a) * 3, 0.8f, 1.5f, t * 0.12f + i, 2.0f, 12, 0.14f, i % 2 == 0 ? BAND : BARE, i * 5 + (int) (t * 0.6f), born, 1); }
            if (w > 0.85f) { float c = (w - 0.85f) / 0.15f; gem(m, 0, G + 8.5f, 0, 1.2f * c, t * 0.2f, S_LIT); arc(m, 0, G + 8.5f, 0, 2.6f - c, 2.6f - c, 0, t * 0.2f, TAU, 16, 0.2f, BARE, 2, c, false); }
        } else { float e = t - hit, q = ease(clamp(e / 26)), rr = 3 + 14 * q, fade = out(e, dur - hit, 30);
            for (int i = 0; i < 4; i++) { float h = i == 0 ? 0.35f : 1.7f + i * 0.9f, off = rr - i * 0.7f; arc(m, 0, G + h, 0, off, off, 0, i + t * 0.02f * (i % 2 == 0 ? 1 : -1), TAU, 44, 0.42f - 0.06f * i, i % 2 == 0 ? BARE : BAND, i * 4, fade * (1 - 0.5f * q), false); }
            flat(m, 0, G + 0.03f, 0, rr + 0.5f, 0.6f * (1 - q) + 0.12f, 56, S_PALE, 0, fade); arc(m, 0, G + 0.04f, 0, rr * 0.75f, rr * 0.75f, 0, t * 0.004f, TAU, 48, 0.6f, BAND, 1, fade, true);
            if (e < 14) { float c = 1 - e / 14; gem(m, 0, G + 8.5f, 0, 1.2f + e * 0.2f * c, t, S_LIT); beam(m, 0, G, 0, 0, G + 8.5f, 0, 0.8f * c, 0.4f * c, S_LIT, c, c, false); }
            for (int i = 0, k = m.some(36, 22); i < k; i++) { float a = i * 2.39996f, d = rr * (0.5f + 0.55f * rnd(i, 3)); sign(m, cos(a) * d, G + 0.4f + 3.0f * rnd(i, 4) + e * 0.05f, sin(a) * d, 0.32f * fade, i, sin(t * 0.2f + i), fade); }
            clods(m, 0, 0, e, 60, 16, 2.5f, 7, 2.5f, 0.18f, 51); ringDust(m, 0, 0, rr, e, 40, 16, 53);
        }
    }
    /** Ward Strike lands: three loops of writing slam shut round the foe and break. */
    private static void clamped(MagicMesh m, float t, float dur, float p) {
        float q = ease(clamp(t / 6)), left = out(t, dur, 7), r = 1.7f - 1.2f * q + Math.max(0, t - 8) * 0.12f;
        for (int i = 0; i < 3; i++) { float tilt = (i - 1) * 0.7f; arc(m, 0, -0.35f + 0.4f * i, 0, r, r + 0.1f, tilt * 0.3f, i * 2.2f + t * (i == 1 ? -0.3f : 0.3f), 4.8f, 13, 0.1f, i == 1 ? BARE : BAND, i * 5, left, false); }
        if (t < 8) gem(m, 0, 0, 0, 0.35f * (1 - t / 8), t, S_LIT);
        if (t >= 5) { float e = t - 5; flat(m, 0, G + 0.03f, 0, 0.4f + 1.7f * ease(e / 9), 0.12f, 24, S_VIOL, 0, out(e, 11, 8)); sparks(m, 0, 0, 0, e, 10, 12, 1.6f, 2); loose(m, 0, 0, 0, e, dur - 5, 7, 1.5f, 0.1f, 4); }
    }
    /** Hex Eater lands: the maw snaps twice on the foe and tears the blessings out of it. */
    private static void bite(MagicMesh m, float t, float dur, float p) {
        float left = out(t, dur, 5), open = t < 8 ? Math.abs(cos(t * PI / 7)) : 0.25f + 0.2f * sin(t);
        PaintFigure.bend(1, 0.85f * open, 0, 0); fig(m, MAW, -0.25f, 0.15f, 0, 0.075f * pop(t / 3) * left, PI / 2, -0.3f * open);
        for (int i = 0; i < 6; i++) { float e = t - 5 - i * 0.6f; if (e < 0 || e > 10) continue; float q = e / 10, a = i * 1.2f; gem(m, -2.4f * q + 0.4f * cos(a) * (1 - q), 0.2f + 0.9f * sin(PI * q) + 0.3f * sin(a), 0.7f * sin(a) * (1 - q), 0.13f * (1 - q * 0.5f), t + i, i % 2 == 0 ? S_LIT : S_PALE); }
        if (t > 3) strand(m, -0.4f, 0.1f, 0, -3.0f, -0.2f, 0.3f, 0.4f, 1.3f, t * 0.6f, 0.6f, 10, 0.09f, BAND, (int) t, clamp((t - 3) / 7f), left);
        flat(m, 0, G + 0.03f, 0, 1.0f * pop(t / 4), 0.1f, 20, S_VIOL, t * 0.1f, left);
    }
}
