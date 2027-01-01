package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Wing Magic: white-lilac feathers on golden wing bones: great wings that cut and press, razor quills, a hawk, raptor feet, drafts full of feathers. */
final class WingSpells extends MagicArt {
    private static final String[] PAGES = {"attribute_bolt", "attribute_cut", "attribute_field", "attribute_domain", "attribute_guard", "wing_dash", "feather_storm", "hawk_strike", "feather_flick",
        "wing_downbeat", "glide_grace", "wing_soaring_leap", "wing_talon_rake", "feather_mantle", "skyward_gale", "ultimate_wing"};
    private static final int BOLT = 0, CUT = 1, FIELD = 2, DOMAIN = 3, GUARD = 4, DASH = 5, STORM = 6, HAWKS = 7, FLICK = 8, DOWNBEAT = 9, GRACE = 10, LEAP = 11, RAKE = 12, CLOAK = 13, GALE = 14, ULTIMATE = 15;
    private static final float W0 = 192, W1 = 448;
    private static PaintFigure fg(String s) { return new PaintFigure("wing_" + s, picture("magic_kit_wing")); }
    private static final PaintFigure FEATHER = fg("feather"), BLADE = fg("blade"), WING = fg("one"), LITE = fg("lite"), TINY = fg("tiny"), HAWK = fg("hawk"), TALON = fg("talon"), DOWN = fg("down"), MANTLE = fg("mantle");
    private static final int PALE = 0xFFF6F4FF, LILAC = 0xFFB49CE8, GOLD = 0xFFFFD465, DUSTW = 0xFFD8D4E8;
    private static final int S_WHITE = 0, S_LILAC = 32, S_GOLD = 64, S_LIT = 96, S_DEEP = 128;
    @Override String[] pages() { return PAGES; }
    @Override boolean turns(int spell) { return spell == GUARD || spell == CLOAK; }
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        G = -1.5f; if (len < 0.6f) { small(m, HX, HY, HZ, t, dur); return true; }
        switch (spell) { case BOLT -> bolt(m, t, dur, len); case CUT -> cut(m, t, dur, len); case DASH -> { G = -0.98f; dash(m, t, dur, len); OwnEye.ahead(m, 0, len, 1.6f); } case HAWKS -> dive(m, t, dur, len); case FLICK -> flick(m, t, dur, len); case RAKE -> rake(m, t, dur, len); default -> { return false; } } return true;
    }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        G = 0.02f;
        if (dur <= 22.5f || spell == GRACE && r < 5.5f || spell == GALE && r < 3.5f) { tuft(m, 0, 0, t, 22); return true; }      // the cast circle, sent with the same effect
        switch (spell) { case FIELD -> draft(m, t, dur, Math.max(2.5f, Math.min(6, r))); case DOMAIN -> aloft(m, t, dur); case STORM -> storm(m, t, dur, Math.max(3, Math.min(6, r))); case DOWNBEAT -> downbeat(m, t, dur);
            case GRACE -> grace(m, t, dur, Math.max(4, Math.min(8, r))); case LEAP -> leap(m, t, dur); case GALE -> gale(m, t, dur); case ULTIMATE -> skyfall(m, t, dur); default -> { return false; } } return true;
    }
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        G = -0.97f; if (spell == CLOAK && dur <= 22.5f) return true;      // the cast circle again
        switch (spell) { case BOLT -> quills(m, t, dur); case GUARD -> guard(m, t, dur); case HAWKS -> strike(m, t, dur); case FLICK -> puff(m, t, dur); case CLOAK -> cloak(m, t, dur); default -> { return false; } } return true;
    }
    @Override float blow(int spell, float dur) { return switch (spell) { case ULTIMATE -> dur > 180 ? 130 : -1; default -> -1; }; }
    static final int WHITE = 0xFFFFFFFF, DUST = 0xFF8E7F70, MUD = 0xFF5A4238, SOIL = 0xFF6B4A32, TURF = 0xFF5C8A3A;
    static final float TAU = 6.2832f, PI = 3.1416f;
    static final int KIT = picture("magic_kit_wing");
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
    /** A feather or blade {@code len} blocks long, middle at x,y,z, pointing along yaw and tip (nose down), rolled about its own length. */
    private static void plume(MagicMesh m, PaintFigure f, float x, float y, float z, float len, float yaw, float tip, float roll) {
        if (len < 0.03f) return; PaintFigure.rest(); PaintFigure.bend(0, 0, 0, roll); f.draw(m, x, y, z, len / (f == BLADE ? 37f : 27f), yaw, tip, -99, 99, 0.1f, WHITE); PaintFigure.rest();
    }
    /** One wing, shoulder at x,y,z, {@code span} blocks to the point; {@code side} picks which; {@code face} is where the owner looks. */
    private static void wing(MagicMesh m, PaintFigure f, float x, float y, float z, float span, float face, int side, float sweep, float raise, float outer, float roll) {
        if (span < 0.05f) return; PaintFigure.rest(); PaintFigure.bend(1, 0, side * sweep, raise); if (f == WING) PaintFigure.bend(2, 0, side * sweep * 0.5f, outer);
        f.draw(m, x, y, z, span / (f == WING ? 45f : f == LITE ? 42f : 36f), face + (side > 0 ? 0 : PI), side * roll, -99, 99, 0.1f, WHITE); PaintFigure.rest();
    }
    private static void pair(MagicMesh m, PaintFigure f, float x, float y, float z, float half, float span, float face, float sweep, float raise, float outer) {
        float ux = cos(face), uz = -sin(face);
        wing(m, f, x + ux * half, y, z + uz * half, span, face, 1, sweep, raise, outer, 0); wing(m, f, x - ux * half, y, z - uz * half, span, face, -1, sweep, raise, outer, 0);
    }
    /** Small feathers thrown from a point, spinning, then fluttering down to lie on the ground. */
    private static void shed(MagicMesh m, float x, float y, float z, float e, float stay, int many, float speed, float len, int salt) {
        if (e < 0 || e > stay) return; float left = 1 - smooth((e - stay + 6) / 6);
        for (int i = 0, k = m.some(many, many * 2 / 3); i < k; i++) { float a = i * 2.39996f + salt, v = speed * (0.5f + 0.5f * rnd(i, salt)), d = v * (1 - (float) Math.exp(-e * 0.22f)) * 4.5f;
            float h = y + v * 2.2f * sin(PI * clamp(e / 9)) - Math.max(0, e - 6) * 0.055f * (0.6f + rnd(i, salt + 1)), px = x + cos(a) * d + 0.25f * sin(e * 0.3f + i), pz = z + sin(a) * d;
            boolean down = h < G + 0.03f; plume(m, FEATHER, px, down ? G + 0.03f : h, pz, len * (0.7f + 0.6f * rnd(i, salt + 2)) * left, a + (down ? 0 : e * 0.25f), down ? 0 : 0.5f * sin(e * 0.4f + i), down ? 0 : sin(e * 0.3f + i * 2)); }
    }
    /** A curved strip in the flat or upright plane: an arc round x,y,z using the axes u and v, thick at its leading end. */
    private static void sweepArc(MagicMesh m, float x, float y, float z, float ux, float uy, float uz, float vx, float vy, float vz, float r, float a0, float a1, float wide, float left) {
        if (left < 0.04f || Math.abs(a1 - a0) < 0.05f) return; int n = m.some(14, 8);
        for (int i = 0; i < n; i++) {
            for (int v = 0; v < 4; v++) { int k = i + (v == 1 || v == 2 ? 1 : 0); float g = k / (float) n, a = a0 + (a1 - a0) * g, w = wide * sin(PI * (0.08f + 0.86f * g)) * (0.25f + 0.75f * g), d = v < 2 ? r : r - w, c = cos(a), s = sin(a);
                Q[v * 5] = x + (ux * c + vx * s) * d; Q[v * 5 + 1] = y + (uy * c + vy * s) * d - (v < 2 ? 0 : w * 0.45f * (1 - Math.abs(vy))); Q[v * 5 + 2] = z + (uz * c + vz * s) * d; Q[v * 5 + 3] = (S_WHITE + (v == 0 || v == 3 ? 0.5f : 31.5f)) / 512; Q[v * 5 + 4] = (448 + (v < 2 ? 0.5f : 31.5f)) / 512; C[v] = alpha(v < 2 ? WHITE : LILAC, left * smooth(g * 3)); }
            m.face(KIT, false, Q, C); }
        for (int i = 0; i <= n; i += 2) { float g = i / (float) n, a = a0 + (a1 - a0) * g, c = cos(a), s = sin(a); gem(m, x + (ux * c + vx * s) * (r + 0.06f), y + (uy * c + vy * s) * (r + 0.06f), z + (uz * c + vz * s) * (r + 0.06f), 0.045f * left * g, a, S_GOLD); }
    }
    /** Torn ground where something heavy and sharp has gone. */
    private static void gouge(MagicMesh m, float x, float z, float e, float wide, int salt) { if (e < 0) return; clods(m, x, z, e, 14, 6, 0.2f, wide, 0.8f, 0.11f, salt); ringDust(m, x, z, wide, e, 10, 5, salt); }
    private static void small(MagicMesh m, float x, float y, float z, float t, float dur) {
        float on = pop(t / 4) * out(t, dur, 6); if (on < 0.05f) return; pair(m, TINY, x, y + 0.12f, z, 0.03f, 0.22f * on, PI / 2, 0.2f, 0.5f * sin(t * 0.7f), 0);
    }
    /** The cast circle every cast sends to the feet: a few feathers that lift and settle. */
    private static void tuft(MagicMesh m, float x, float z, float t, float dur) {
        float left = out(t, dur, 6); for (int i = 0; i < 7; i++) { float a = i * TAU / 7 + t * 0.06f, d = 0.75f + 0.15f * (i % 2); plume(m, FEATHER, x + cos(a) * d, G + 0.05f + 0.35f * sin(PI * clamp(t / dur)) * (i % 2), z + sin(a) * d, 0.34f * pop(t / 4) * left, a + PI / 2, 0, 0.3f * sin(t * 0.4f + i)); }
    }
    // ---------------------------------------------------------------- casts (eye at 0, along +x, ground G)
    /** Feather Shot: three long quills fanned from the hand, each shedding down as it goes. */
    private static void bolt(MagicMesh m, float t, float dur, float len) {
        float end = Math.max(6, len), go = clamp((t - 2) / (dur - 6)), left = out(t, dur, 3);
        for (int k = -1; k <= 1; k++) { float g = clamp(go - Math.abs(k) * 0.05f), x = 1.6f + (end - 1.6f) * g, z = k * 1.5f * sin(PI * g * 0.8f) + k * 0.45f * (1 - g), y = -0.5f + 0.5f * g + 0.1f * sin(t + k);
            plume(m, BLADE, x, y, z, (k == 0 ? 1.5f : 1.15f) * pop(t / 3) * left, (float) Math.atan2(end - 1.6f, k * 1.5f * 0.8f * PI * cos(PI * g * 0.8f)), 0, t * 0.7f + k);
            for (int i = 1; i <= 5; i++) { float q = g - i * 0.07f; if (q <= 0) continue; float px = 1.6f + (end - 1.6f) * q, pz = k * 1.5f * sin(PI * q * 0.8f) + k * 0.45f * (1 - q); gem(m, px, -0.5f + 0.5f * q + 0.18f * sin(i * 2 + t + k), pz + 0.15f * cos(i + t), 0.05f * left * (1 - i * 0.14f), t + i, i % 2 == 0 ? S_LIT : S_LILAC); }
            if (go > 0 && go < 1) m.streak(STREAK, true, x - 1.9f, y, z, 1.4f, 0, 0, 0.09f, alpha(LILAC, 0), alpha(PALE, 0.8f)); }
        if (t < 10) for (int i = -1; i <= 1; i += 2) wing(m, LITE, 1.7f, -0.5f, i * 0.75f, 1.0f * pop(t / 3) * (1 - smooth((t - 6) / 4)), PI / 2, -i, 0.5f - 0.1f * t, 0.3f, 0, 0);
    }
    /** Wing Slash: one great wing swings across the path and its edge leaves a long curved cut through the air and the ground. */
    private static void cut(MagicMesh m, float t, float dur, float len) {
        float end = Math.max(5, Math.min(len, 11)), q = ease((t - 2) / 8), left = out(t, dur, 6), cx = 1.2f;
        float a = -1.5f + 2.9f * q, rad = end - cx;
        float fly = 2.4f + (end - 2.4f) * ease((t - 4) / 10), gone = 1 - smooth((t - 15) / 8), draw = clamp((t - 3) / 4);
        sweepArc(m, fly - 0.6f, -1.25f, -1.0f, -0.25f, 0, 1, 0, 1, 0, 2.9f, 1.75f, 1.75f - 1.7f * draw, 1.0f, gone);
        sweepArc(m, fly - 1.7f, -1.25f, -1.0f, -0.25f, 0, 1, 0, 1, 0, 2.2f, 1.65f, 1.65f - 1.5f * draw, 0.55f, gone * 0.85f);
        wing(m, WING, cx + 0.5f, -0.75f, 1.7f, (rad * 0.62f) * pop(t / 3) * (1 - smooth((t - 9) / 5)), PI / 2, -1, -0.5f + 1.9f * q, 0.25f - 0.3f * q, -0.3f, 0);
        for (int i = 0; i < 5; i++) { float g = -1.3f + 2.6f * i / 4f, e = t - 3 - i * 1.6f; float x = cx + cos(g) * rad * 0.8f, z = sin(g) * rad * 0.8f; gouge(m, x, z, e, 0.8f, i + 2); shed(m, x, -0.5f, z, e, dur - 3 - i * 1.6f, 4, 0.22f, 0.42f, i + 1); }
    }
    /** Wing Dash: the wings open wide behind, beat once, and the path is a straight storm of streaks and left feathers. */
    private static void dash(MagicMesh m, float t, float dur, float len) {
        float end = Math.max(4, len), left = out(t, dur, 5), beat = ease((t - 3) / 4);
        pair(m, WING, 1.9f, -0.75f, 0, 1.15f, 2.6f * pop(t / 3) * left * (1 - 0.6f * smooth((t - 8) / 8)), PI / 2, 0.2f + 0.9f * beat, 0.6f - 1.1f * beat, -0.3f);
        for (int i = 0, k = m.some(24, 16); i < k; i++) { float f = frac(t * 0.11f + i / (float) k), a = i * 2.4f; m.streak(STREAK, true, 1 + (end + 2) * (1 - f), -0.3f + sin(a) * (0.9f + rnd(i, 1)), cos(a) * (1.2f + rnd(i, 2)), -1.8f, 0, 0, 0.05f, alpha(i % 3 == 0 ? LILAC : PALE, 0.9f * left), alpha(PALE, 0)); }
        for (int i = 0; i < 6; i++) { float x = 1.5f + (end - 1.5f) * i / 5f, e = t - 3 - i; shed(m, x, -0.7f, (i % 2 - 0.5f) * 1.6f, e, dur - 3 - i, 4, 0.14f, 0.5f, i + 4); gouge(m, x, (i % 2 - 0.5f) * 0.5f, e, 0.7f, i); }
    }
    /** Hawk Strike, the flight: the white hawk climbs from the hand, folds and dives along the line. */
    private static void dive(MagicMesh m, float t, float dur, float len) {
        float end = Math.max(6, len), go = clamp((t - 1) / Math.max(4, dur - 3)), x = 2.0f + (end - 2.0f) * go * (0.5f + 0.5f * go), y = -0.3f + 1.7f * sin(PI * go) - 0.2f * go, z = 1.1f * (1 - go), left = out(t, dur, 3);
        float tip = -1.0f * cos(PI * go) * 0.8f, flap = 0.6f * sin(t * 0.9f) * (1 - go);
        PaintFigure.rest(); PaintFigure.bend(1, 0, 0, flap); PaintFigure.bend(3, 0, 0, -flap); HAWK.draw(m, x, y, z, 0.055f * pop(t / 4) * left, PI / 2, tip, -99, 99, 0.1f, WHITE); PaintFigure.rest();
        for (int i = 1; i <= 7; i++) { float q = go - i * 0.06f; if (q <= 0) continue; float px = 2.0f + (end - 2.0f) * q * (0.5f + 0.5f * q), py = -0.3f + 1.7f * sin(PI * q) - 0.2f * q; plume(m, FEATHER, px, py - 0.1f * i + 0.3f * sin(i * 2), 1.1f * (1 - q) + 0.3f * cos(i * 3), 0.4f * left * (1 - i * 0.1f), i + t * 0.3f, 0.4f, i + t * 0.2f); }
    }
    /** Feather Flick: one quill snapped from two fingers, thin and very fast. */
    private static void flick(MagicMesh m, float t, float dur, float len) {
        float end = Math.max(6, len), go = clamp((t - 1) / Math.max(4, dur - 4)), x = 1.3f + (end - 1.3f) * go, y = -0.4f + 0.4f * go, left = out(t, dur, 3);
        plume(m, BLADE, x, y, 0.25f * (1 - go), 1.0f * left, PI / 2, 0, t * 1.8f); m.streak(STREAK, true, Math.max(1.2f, x - 3.5f), y, 0.25f * (1 - go), Math.min(3.5f, x - 1.2f), 0, 0, 0.06f, alpha(LILAC, 0), alpha(PALE, 0.9f * left));
        for (int i = 0; i < 3; i++) { float q = go - 0.12f - i * 0.18f; if (q > 0) m.wave(1.3f + (end - 1.3f) * q, -0.4f + 0.4f * q, 0, 1, 0, 0, 0.55f, clamp((go - q) * 2.5f), LILAC); }
        for (int i = 0; i < 6; i++) { float a = i * 1.05f; plume(m, FEATHER, 1.5f + 0.05f * t, HY + sin(a) * (0.2f + 0.04f * t), HZ + cos(a) * (0.2f + 0.04f * t), 0.22f * (1 - smooth((t - 6) / 6)), a, 0, a + t * 0.3f); }
    }
    /** Talon Rake: three raptor feet strike down and drag forward, leaving three long curved furrows. */
    private static void rake(MagicMesh m, float t, float dur, float len) {
        float end = Math.max(5, Math.min(len, 10)), left = out(t, dur, 5);
        for (int k = -1; k <= 1; k++) { float e = t - 1 - (k + 1) * 1.5f; if (e < 0) continue; float q = ease(e / 8), x = 2.0f + (end - 2.0f) * q, z = k * 1.45f, y = G + 1.0f + 2.0f * (1 - ease(e / 3));
            TALON.draw(m, x, y, z, 0.066f * pop(e / 2) * left * (1 - smooth((e - 10) / 5)), PI / 2, 0.55f * q - 0.3f, -99, 99, 0.1f, WHITE);
            sweepArc(m, x - 1.6f, G + 1.5f, z, 1, 0, 0, 0, 1, 0, 1.9f, 1.4f, 1.4f - 2.3f * clamp(e / 6), 0.55f, 1 - smooth((e - 7) / 5));
            for (int i = 0; i < 7; i++) { float gx = 2.0f + (end - 2.0f) * i / 6f; if (gx > x) break; band(m, gx, G + 0.02f + 0.002f * i, z, 0.02f, 0.2f, 5, S_DEEP, i, left); }
            gouge(m, x, z, e - 3, 0.9f, k + 5); shed(m, x, G + 0.8f, z, e - 5, dur - 8, 4, 0.18f, 0.45f, k + 7); }
    }
    // ---------------------------------------------------------------- bursts (middle of the body at 0, ground G)
    /** Where the three shots land: the quills stand stuck in the ground in a fan and a cloud of down goes up. */
    private static void quills(MagicMesh m, float t, float dur) {
        float left = out(t, dur, 7);
        for (int i = 0; i < 7; i++) { float a = i * TAU / 7 + 0.4f, d = 0.7f + 0.35f * (i % 2), q = clamp((t - i * 0.4f) / 3); if (q <= 0) continue; float h = G + 0.45f + 2.6f * (1 - q);
            plume(m, BLADE, cos(a) * (d + 1.2f * (1 - q)), h, sin(a) * (d + 1.2f * (1 - q)), 1.1f * left, -a - PI / 2, 1.15f, 0.4f * sin(t * 2 + i) * (float) Math.exp(-t * 0.2f)); if (q >= 1) gouge(m, cos(a) * d, sin(a) * d, t - 3 - i * 0.4f, 0.35f, i); }
        shed(m, 0, 0.1f, 0, t - 2, dur - 2, 16, 0.4f, 0.45f, 9); if (t > 2) { m.wave(0, 0.1f, 0, 0, 1, 0, 2.2f, (t - 2) / 8, PALE); ringDust(m, 0, 0, 1.3f, t - 2, 10, 7, 4); }
    }
    private static void puff(MagicMesh m, float t, float dur) {
        float left = out(t, dur, 6); for (int i = 0; i < 4; i++) { float a = i * PI / 2 + 0.5f; plume(m, BLADE, cos(a) * 0.55f, 0.2f * sin(i * 2), sin(a) * 0.55f, 0.85f * pop(t / 3) * left, -a - PI / 2, 0.3f, i); }
        for (int i = 0; i < 10; i++) { float a = i * 2.4f, d = 0.3f + 1.1f * ease(t / 8); PaintFigure.rest(); DOWN.draw(m, cos(a) * d, 0.2f + 0.6f * sin(i * 3) - Math.max(0, t - 6) * 0.03f, sin(a) * d, 0.035f * (1 - smooth((t - 10) / 8)), t * 0.2f + i, 0.3f, -99, 99, 0.1f, WHITE); }
        shed(m, 0, 0, 0, t, dur, 9, 0.3f, 0.34f, 3); m.wave(0, 0, 0, 1, 0, 0, 1.5f, t / 7, LILAC);
    }
    /** Hawk Strike, the hit: the hawk comes down with wings thrown up and both feet forward, and the ground breaks. */
    private static void strike(MagicMesh m, float t, float dur) {
        float left = out(t, dur, 7), q = ease(t / 4), up = 0.9f - 1.2f * ease((t - 6) / 7), rise = smooth((t - 13) / 10);
        PaintFigure.rest(); PaintFigure.bend(1, 0, 0, up); PaintFigure.bend(3, 0, 0, -up); HAWK.draw(m, -0.2f + 1.6f * rise, 1.6f + 2.4f * (1 - q) + 2.2f * rise, 0, 0.072f * left * (own(m, 0, 0) ? 0.6f : 1), PI / 2, 0.55f * (1 - rise) - 0.5f * rise, -99, 99, 0.1f, WHITE); PaintFigure.rest();
        for (int k = -1; k <= 1; k += 2) TALON.draw(m, 0.1f, 0.35f + 2.4f * (1 - q) + 2.6f * rise, k * 0.45f, 0.046f * left, PI / 2, 0.2f, -99, 99, 0.1f, WHITE);
        float e = t - 4; if (e < 0) return; for (int k = -1; k <= 1; k++) sweepArc(m, 0, 0.3f, k * 0.45f, 1, 0, 0, 0, 1, 0, 1.25f, 1.7f, 1.7f - 2.6f * clamp(e / 3), 0.4f, 1 - smooth((e - 4) / 4));
        gouge(m, 0, 0, e, 1.6f, 2); shed(m, 0, 0.5f, 0, e, dur - 4, 18, 0.42f, 0.55f, 5); m.wave(0, G + 0.1f, 0, 0, 1, 0, 2.8f, e / 8, PALE);
    }
    /** Wing Guard: two great wings fold round the wearer and turn slowly, opening a crack in front. */
    private static void guard(MagicMesh m, float t, float dur) {
        float left = out(t, dur, 8), on = pop(t / 7), mine = own(m, 0, 0) ? 1 : 0, wrap = ease(t / 9), rad = 0.75f + 1.1f * mine, turn = t * 0.035f;
        for (int k = 0; k < 2; k++) { float a = turn + k * PI; for (int i = 0; i < 6; i++) { float g = a + (i - 2.5f) * 0.42f * wrap, h = (mine > 0 ? 0.0f : 0.05f) - 0.14f * Math.abs(i - 2.5f);
                plume(m, FEATHER, cos(g) * rad, h, sin(g) * rad, (1.55f - 0.12f * Math.abs(i - 2.5f) - 0.6f * mine) * on * left, -g + PI / 2, 1.45f, 0.15f * sin(t * 0.2f + i)); gem(m, cos(g) * rad, h + 0.75f - 0.35f * mine, sin(g) * rad, 0.06f * on * left, -g, S_GOLD); }
            sweepArc(m, 0, (mine > 0 ? 0.3f : 0.85f), 0, 1, 0, 0, 0, 0, 1, rad + 0.05f, a - 1.15f * wrap, a + 1.15f * wrap, 0.16f, left); }
        tuft(m, 0, 0, Math.min(t, 16), 40); if (t < 10) { m.wave(0, 0, 0, 0, 1, 0, 2.3f, t / 10, PALE); ringDust(m, 0, 0, 1.2f, t, 10, 6, 1); }
    }
    /** Feather Mantle: rows of feathers lay themselves down the back like a cloak, with a collar, and a few drift off it. */
    private static void cloak(MagicMesh m, float t, float dur) {
        float left = out(t, dur, 10), on = pop(t / 8), mine = own(m, 0, 0) ? 1 : 0;
        if (mine == 0) { float sway = 0.12f * sin(t * 0.1f); PaintFigure.rest(); PaintFigure.bend(1, sway * 0.5f, 0, 0); PaintFigure.bend(2, sway, 0, 0); PaintFigure.bend(3, sway, 0, 0); MANTLE.draw(m, -0.05f, 0.12f, 0, 0.062f * on * left, PI / 2, 0, -99, 99, 0.1f, WHITE); PaintFigure.rest(); }
        for (int i = 0; i < 6; i++) { float f = frac(t * 0.018f + i / 6f), a = i * TAU / 6 + t * 0.02f, d = 0.9f + 0.9f * mine; plume(m, FEATHER, cos(a) * d, 0.6f + 0.4f * mine - 1.5f * f, sin(a) * d, 0.34f * sin(PI * f) * on * left, a * 2, 0.3f, a + t * 0.1f); }
        if (mine == 0) shed(m, 0, 0.3f, 0, t, 30, 10, 0.26f, 0.5f, 2);
    }
    // ---------------------------------------------------------------- zones (ground 0, the caster or the middle at 0)
    /** Updraft: feathers corkscrew up from a ring on the ground, faster the higher they go, with curled wind strips between them. */
    private static void draft(MagicMesh m, float t, float dur, float r) {
        float left = out(t, dur, 8), on = pop(t / 8); band(m, 0, G + 0.02f, 0, r * on, 0.09f, 28, S_LILAC, t * 0.05f, left);
        for (int i = 0, n = m.some(36, 24); i < n; i++) { float f = frac(t * 0.028f + i / (float) n), a = i * 2.39996f + t * 0.13f + f * 5, d = r * (0.95f - 0.45f * f), x = cos(a) * d, z = sin(a) * d; if (own(m, x, z)) continue;
            plume(m, FEATHER, x, G + 0.1f + 5.0f * f, z, (0.55f + 0.3f * rnd(i, 1)) * sin(PI * f) * on * left, -a, -0.6f, 0.6f * sin(a * 2)); }
        for (int k = 0; k < 3; k++) { float a = t * 0.2f + k * TAU / 3, h = G + 0.3f + 1.4f * k + 0.3f * sin(t * 0.1f + k); sweepArc(m, 0, h, 0, 1, 0, 0, 0, 0.12f, 1, r * (0.9f - 0.13f * k), a, a + 2.1f, 0.45f, 0.85f * on * left); }
        for (int i = 0; i < 8; i++) { float a = i * TAU / 8 + t * 0.04f; dust(m, cos(a) * r, G + 0.25f, sin(a) * r, 0.5f, i, 0.5f * left * on); }
    }
    /** Lifting Wings (the domain): wings snap open under the caster's arms and two hawks spiral up round them. */
    private static void aloft(MagicMesh m, float t, float dur) {
        float left = out(t, dur, 7), on = pop(t / 6), rise = ease(t / 20), mine = own(m, 0, 0) || flies(m) ? 1 : 0, flap = sin(t * 0.45f);
        pair(m, WING, -0.3f + 6.0f * mine, G + 1.1f + 1.8f * rise - 0.3f * mine, 0, 0.3f + 1.4f * mine, (3.0f - 1.0f * mine) * on * left, PI / 2, 0.25f, 0.35f * flap, 0.3f * flap);
        for (int k = 0, c = m.some(2, 1); k < c; k++) { float a = t * 0.16f + k * PI, d = 2.6f + 2.0f * mine, x = cos(a) * d + 1.5f * mine, z = sin(a) * d, y = G + 0.7f + (3.6f - 2.2f * mine) * rise + 0.4f * sin(a * 2);
            PaintFigure.rest(); PaintFigure.bend(1, 0, 0, 0.5f * sin(t * 0.8f + k)); PaintFigure.bend(3, 0, 0, -0.5f * sin(t * 0.8f + k)); HAWK.draw(m, x, y, z, 0.032f * on * left, -a, -0.3f, -99, 99, 0.1f, WHITE); PaintFigure.rest();
            sweepArc(m, 1.5f * mine, y - 0.35f, 0, 1, 0, 0, 0, 0, 1, d, a - 1.9f, a - 0.3f, 0.3f, 0.8f * on * left); }
        ride(m); gouge(m, 0, 0, t - 2, 2.0f, 3); shed(m, 0, G + 0.3f, 0, t - 2, dur - 4, 9, 0.45f, 0.55f, 8); if (t > 2 && t < 14) m.wave(0, G + 0.1f, 0, 0, 1, 0, 4, (t - 2) / 12, PALE);
    }
    /** Feather Storm: four long blades wheel round the body, cutting rings into the ground. */
    private static void storm(MagicMesh m, float t, float dur, float r) {
        float left = out(t, dur, 7), on = pop(t / 6), spin = t * 0.34f, rad = r * 0.72f * ease(t / 8);
        for (int k = 0; k < 4; k++) { float a = spin + k * PI / 2, x = cos(a) * rad, z = sin(a) * rad, y = G + 0.85f + 0.22f * sin(t * 0.3f + k * 2);
            plume(m, BLADE, x, y, z, 2.3f * on * left, -a, 0.08f, 0.5f); sweepArc(m, 0, y, 0, 1, 0, 0, 0, 0, 1, rad + 0.45f, a - 1.25f, a, 0.55f, 0.9f * on * left);
            gem(m, cos(a) * (rad + 1.2f), y, sin(a) * (rad + 1.2f), 0.13f * on * left, a * 3, S_LIT); dust(m, x, G + 0.15f, z, 0.45f, k, 0.5f * left * on); }
        band(m, 0, G + 0.02f, 0, rad + 0.5f, 0.08f, 28, S_DEEP, -spin * 0.2f, left * on); band(m, 0, G + 0.025f, 0, rad * 0.6f, 0.06f, 20, S_LILAC, spin * 0.2f, left * on);
        for (int i = 0; i < 6; i++) { float e = t - 4 - i * 4; float a = i * 2.4f; shed(m, cos(a) * rad, G + 0.8f, sin(a) * rad, e, 18, 3, 0.2f, 0.4f, i); clods(m, cos(a) * rad, sin(a) * rad, e, 12, 3, 0.2f, 0.7f, 0.6f, 0.09f, i + 3); }
    }
    /** Downbeat: a pair of wings as wide as a house rises ahead and slams down; the air is pressed flat in rings and the ground cracks. */
    private static void downbeat(MagicMesh m, float t, float dur) {
        float left = out(t, dur, 7), on = pop(t / 4), slam = ease((t - 7) / 3), x = own(m, 0, 0) ? 7.0f : 3.0f;
        pair(m, WING, x - 0.6f, G + 3.2f - 1.9f * slam, 0, 1.3f, 3.8f * on * left, PI / 2, 0.15f, 0.9f - 1.3f * slam, 0.5f - 0.8f * slam);
        float e = t - 9; if (e < 0) { for (int i = 0; i < 10; i++) { float a = i * 2.4f, q = t / 9; gem(m, x + cos(a) * 3 * (1 - q), G + 0.3f + 2.6f * q, sin(a) * 3 * (1 - q), 0.07f, a, S_LIT); } return; }
        for (int k = 0; k < 3; k++) { float q = (e - k * 2.2f) / 10; if (q < 0 || q > 1) continue; band(m, x + 1, G + 0.06f + 0.01f * k, 0, 0.6f + 4.8f * ease(q), 0.5f - 0.35f * q, 32, k == 1 ? S_LILAC : S_WHITE, k, 1 - q * q); }
        for (int i = 0; i < 9; i++) { float a = i * TAU / 9 + 0.2f, d = 1.0f + 0.5f * (i % 3); for (int j = 0; j < 3; j++) band(m, x + 1 + cos(a) * (d + j * 0.6f), G + 0.015f, sin(a) * (d + j * 0.6f), 0.02f, 0.2f - 0.05f * j, 5, S_DEEP, a, left); }
        ringDust(m, x + 1, 0, 3.0f, e, 13, 16, 2); clods(m, x + 1, 0, e, 16, 14, 1.2f, 3.0f, 1.3f, 0.13f, 7); shed(m, x + 1, G + 0.3f, 0, e, dur - 9, 22, 0.55f, 0.6f, 6);
    }
    /** Glide Grace: a little pair of wings opens over every standing place round the caster and feathers come down softly. */
    private static void grace(MagicMesh m, float t, float dur, float r) {
        float left = out(t, dur, 8); band(m, 0, G + 0.02f, 0, r * pop(t / 7), 0.08f, 36, S_GOLD, t * 0.03f, left);
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + 0.45f, d = r * (0.55f + 0.3f * (i % 2)), x = cos(a) * d, z = sin(a) * d, e = t - 2 - i; if (e < 0) continue; float flap = 0.35f * sin(e * 0.35f);
            pair(m, TINY, x, G + 2.3f + 0.2f * sin(e * 0.15f + i) - 0.6f * (1 - clamp(e / 8)), z, 0.1f, 0.95f * pop(e / 5) * left, PI / 2, 0.2f, 0.2f + flap, 0); band(m, x, G + 0.03f, z, 0.6f * pop(e / 5), 0.07f, 14, S_WHITE, -e * 0.08f, left);
            for (int k = 0; k < 3; k++) { float f = frac(e * 0.03f + k / 3f); plume(m, FEATHER, x + 0.3f * sin(f * 8 + k), G + 2.1f * (1 - f), z + 0.3f * cos(f * 7 + i), 0.3f * sin(PI * f) * left, f * 6 + k, 0.2f, sin(f * 9)); } }
        pair(m, TINY, -0.2f, G + 2.5f, 0, 0.15f, 1.2f * pop(t / 6) * left * (own(m, 0, 0) ? 0 : 1), PI / 2, 0.2f, 0.3f * sin(t * 0.35f), 0);
    }
    /** Is the one who looks up in the air over or past this spot, thrown there by the page? */
    private static boolean flies(MagicMesh m) { return m.eye(1) > 2.6f && m.eye(0) > -0.9f && m.eye(0) < 16 && Math.abs(m.eye(2)) < 0.9f; }
    /** The wings go up with who flies, so they stay in their view. */
    private static void ride(MagicMesh m) { if (flies(m)) for (int i = 0, n = m.quads() * 12; i < n; i += 3) { m.pos[i] += m.eye(0); m.pos[i + 1] += m.eye(1) - 1.62f; } }
    /** Soaring Leap: great wings open at the back and beat once, the ground bursts, and a high arc of feathers shows the way. */
    private static void leap(MagicMesh m, float t, float dur) {
        float left = out(t, dur, 6), on = pop(t / 4), beat = ease((t - 5) / 4), mine = own(m, 0, 0) || flies(m) ? 1 : 0;
        pair(m, WING, -0.4f + 5.4f * mine, G + 1.3f - 0.1f * mine, 0, 0.3f + 2.0f * mine, (3.3f - 1.1f * mine) * on * left, PI / 2, 0.15f + 0.4f * beat, 1.0f - 1.55f * beat, 0.4f - 0.7f * beat);
        for (int i = 0; i < 12; i++) { float f = i / 11f; if (t < 5 + f * 8) break; plume(m, FEATHER, f * 9, G + 1.0f + 4.6f * sin(PI * f * 0.85f), 0.45f * sin(i * 2.3f) + 0.9f * mine * (i % 2 * 2 - 1), 0.75f * left, PI / 2 + 0.3f * sin(i), -0.9f + 1.8f * f, i + t * 0.1f); }
        if (t > 6) { sweepArc(m, 4.5f, G + 0.6f, mine * 1.4f, 1, 0, 0, 0, 1, 0, 4.6f, 3.0f, 3.0f - 2.2f * ease((t - 6) / 7), 0.45f, 1 - smooth((t - 14) / 7)); m.wave(0, G + 0.1f, 0, 0, 1, 0, 3.4f, (t - 6) / 10, PALE); }
        ride(m); gouge(m, 0, 0, t - 6, 1.9f, 4); shed(m, 0, G + 0.3f, 0, t - 6, dur - 6, 18, 0.4f, 0.55f, 11);
    }
    /** Skyward Gale: five gusts burst up from the ground one after another ahead, each a column of feathers. */
    private static void gale(MagicMesh m, float t, float dur) {
        float left = out(t, dur, 7);
        for (int k = 0; k < 5; k++) { float x = 3.2f + 1.5f * (k % 3) + k * 0.5f, z = (k - 2) * 1.6f, e = t - 1 - k * 2.2f; if (e < 0) continue; float up = ease(e / 7), fade = left * (1 - smooth((e - 20) / 8));
            band(m, x, G + 0.02f, z, 0.85f * pop(e / 3), 0.1f, 14, S_LILAC, e * 0.2f, fade);
            for (int i = 0; i < 7; i++) { float f = frac(e * 0.07f + i / 7f), a = i * 2.4f + e * 0.45f, d = 0.35f + 0.4f * f; if (f * 4.6f > up * 4.6f) continue; plume(m, FEATHER, x + cos(a) * d, G + 4.6f * f, z + sin(a) * d, 0.65f * sin(PI * (0.1f + 0.85f * f)) * fade, -a, -1.1f, a); }
            for (int j = 0; j < 2; j++) sweepArc(m, x, G + 0.9f + 1.5f * j, z, 1, 0, 0, 0, 0.25f, 1, 0.75f, e * 0.45f + j * 2.5f, e * 0.45f + j * 2.5f + 2.6f, 0.3f, up * fade);
            m.streak(STREAK, true, x, G, z, 0, 4.8f * up, 0, 0.22f, alpha(LILAC, 0.7f * fade * (1 - clamp(e / 12))), alpha(PALE, 0)); clods(m, x, z, e, 14, 5, 0.3f, 1.0f, 1.2f, 0.1f, k); ringDust(m, x, z, 1.0f, e, 10, 4, k); }
    }
    /** Skyfall Feathers: wings wider than the field open in the sky, feathers fall thick, the foes' ground lifts them, and then one great downbeat drives everything flat. */
    private static void skyfall(MagicMesh m, float t, float dur) {
        float left = out(t, dur, 30), open = ease((t - 12) / 55), blow = t - 130, mine = own(m, 0, 0) ? 1 : 0, slam = ease((t - 122) / 8), fx = 11;
        float high = G + 13 - 4.5f * slam;
        if (t > 8) { pair(m, WING, fx + 4, high, 0, 0.6f, 13.5f * open * left, PI / 2, 0.15f, 0.75f * (1 - slam) - 0.35f * slam + 0.1f * sin(t * 0.09f), 0.45f - 0.8f * slam);
            for (int i = 0; i < 3; i++) gem(m, fx + 4 + cos(i * PI / 3 + t * 0.03f) * 1.4f, high + 0.6f + sin(i * PI / 3 + t * 0.03f) * 1.4f * 0.6f, sin(i * PI / 3 + t * 0.03f) * 1.4f, 0.28f * open * left, t * 0.05f, i % 2 == 0 ? S_GOLD : S_LIT); }
        band(m, fx, G + 0.02f, 0, 9 * pop(t / 30), 0.22f, 30, S_LILAC, t * 0.01f, left); band(m, fx, G + 0.03f, 0, 7.6f * pop((t - 8) / 30), 0.12f, 24, S_GOLD, -t * 0.012f, left);
        for (int i = 0, n = m.some(22, 15); i < n; i++) { float f = frac((t - 30) * 0.012f + rnd(i, 3)); if (t < 30 + rnd(i, 4) * 20 || blow > 6) break; float a = i * 2.39996f, d = 9.5f * (float) Math.sqrt(rnd(i, 5)), x = fx + cos(a) * d, z = sin(a) * d; if (mine > 0 && x < 6) continue;
            plume(m, i % 9 == 0 ? BLADE : FEATHER, x + 0.6f * sin(f * 9 + i), G + 11 * (1 - f), z, (i % 9 == 0 ? 1.6f : 0.85f) * left, a + f * 4, i % 9 == 0 ? 1.2f : 0.4f * sin(f * 8), sin(f * 7 + i)); }
        if (t > 60 && blow < 0) for (int k = 0; k < 4; k++) { float a = k * TAU / 4 + 0.6f, x = fx + cos(a) * 4.5f, z = sin(a) * 4.5f; for (int j = 0; j < 2; j++) sweepArc(m, x, G + 0.4f + 1.1f * j + frac(t * 0.02f) , z, 1, 0, 0, 0, 0.2f, 1, 1.1f - 0.2f * j, t * 0.3f + j * 2 + k, t * 0.3f + j * 2 + k + 2.4f, 0.35f, clamp((t - 60) / 12)); dust(m, x, G + 0.3f, z, 0.8f, k, 0.5f); }
        if (blow >= 0) { for (int k = 0; k < 3; k++) { float q = (blow - k * 5) / 24; if (q >= 0 && q < 1) band(m, fx, G + 0.15f + 0.02f * k, 0, 1 + 12 * ease(q), 1.3f * (1 - q) + 0.2f, 32, k == 1 ? S_LILAC : S_WHITE, k, 1 - q * q); }
            m.wave(fx, G + 0.6f, 0, 0, 1, 0, 14, blow / 18, PALE); ringDust(m, fx, 0, 9, blow, 26, 24, 5); clods(m, fx, 0, blow, 30, 8, 2, 8, 2.8f, 0.28f, 3);
            for (int i = 0; i < 6; i++) { float a = i * TAU / 6, d = 2 + 5.5f * (i % 2) + 0.5f, q = clamp(blow / 6); if (mine == 0 || cos(a) > -0.4f) plume(m, BLADE, fx + cos(a) * d, G + 1.0f + 8 * (1 - q), sin(a) * d, 2.6f * left, -a - PI / 2, 1.25f, 0.2f); }
            shed(m, fx, G + 0.8f, 0, blow, 60, 4, 1.3f, 0.9f, 13); }
    }
}
