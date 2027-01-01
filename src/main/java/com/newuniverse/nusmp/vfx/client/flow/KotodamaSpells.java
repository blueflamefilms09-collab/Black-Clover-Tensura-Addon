package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.Veil.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Kotodama Magic: the spoken word is the magic. Every word stands there in great letters with depth, and the word itself does what it says: it falls, binds, breaks, presses, blows away. */
final class KotodamaSpells extends MagicArt {
    private static final String[] PAGES = {"halt", "shatter", "heal", "underworld", "trident", "demon_swords", "seal", "reject", "fall", "reveal", "sleep", "petrify", "cower", "banish", "reverse", "drain", "ultimate_kotodama"};
    private static final int HALT = 0, SHATTER = 1, HEAL = 2, SLUDGE = 3, TRIDENT = 4, SWORDS = 5, SEAL = 6, REJECT = 7, FALL = 8, REVEAL = 9, SLEEP = 10, PETRIFY = 11, COWER = 12, BANISH = 13, REVERSE = 14, DRAIN = 15, ULTIMATE = 16;
    @Override String[] pages() { return PAGES; }
    @Override float blow(int spell, float dur) { return spell == ULTIMATE && dur > 180 ? 130 : spell == FALL ? 9 : spell == HALT ? 7 : -1; }

    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        start(spell, -1.5f); boolean said = Math.abs(len - 3.8f) < 0.07f && p > 0.42f;
        if (!said && spell == SHATTER) { if (p < 0.5f || len > 1.6f) homing(m, t, dur, len); } else if (!said && spell == SWORDS) flung(m, t, dur, len); else if (!said && spell == DRAIN) siphon(m, t, dur, len); else spoken(m, spell, t, dur); return true;
    }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        start(spell, 0); switch (spell) {
            case HALT -> halt(m, t, dur, r); case SHATTER -> shatter(m, t, dur, r); case HEAL -> heal(m, t, dur, r); case SLUDGE -> devour(m, t, dur, r); case TRIDENT -> trident(m, t, dur); case SWORDS -> swords(m, t, dur, r); case SEAL -> seal(m, t, dur, r); case REJECT -> reject(m, t, dur, r);
            case FALL -> fall(m, t, dur, r); case REVEAL -> reveal(m, t, dur, r); case SLEEP -> sleep(m, t, dur, r); case PETRIFY -> petrify(m, t, dur, r); case COWER -> cower(m, t, dur, r); case BANISH -> banish(m, t, dur, r); case REVERSE -> reverse(m, t, dur, r); case DRAIN -> drain(m, t, dur, r); case ULTIMATE -> end(m, t, dur, r); default -> { return false; }
        } return true;
    }
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        start(spell, -0.95f); switch (spell) { case HALT, SEAL, BANISH, SLEEP, PETRIFY, SWORDS, SLUDGE -> branded(m, spell, t, dur, p); default -> { return false; } } return true;
    }

    // ------------------------------------------------------------------ letters
    private static final int KIT = picture("magic_kit_kotodama"), WHITE = 0xFFFFFFFF, VIOLET = 0xFF8A4CFF, PALE = 0xFFE4D8FF, NIGHT = 0xFF120A26, DUSK = 0xFF34206A, DUST = 0xFFB0A8BC, ROCK = 0xFFC4C2CC;
    private static final float WU = 508f / 512, WV = 380f / 512, HY = -0.34f, HZ = 0.36f;
    private static final PaintFigure FORK = figure("kotodama_trident"), SWORD = figure("kotodama_sword"), HAND = figure("kotodama_hand"), DREAD = figure("kotodama_devil"), EYE = figure("kotodama_eye"), LOCK = figure("kotodama_lock");
    private static PaintFigure figure(String name) { return new PaintFigure(name, KIT); }
    private static final String[] WORDS = {"HALT", "SHATTER", "HEAL", "DEVOUR", "TRIDENT", "SWORDS", "SEAL", "REJECT", "FALL", "REVEAL", "SLEEP", "PETRIFY", "COWER", "BANISH", "REVERSE", "DRAIN", "END"};
    /** A to Z on 5 by 7: each letter a few beams x0 y0 x1 y1. */
    private static final int[][] FONT = {
        {0,0,1,6, 4,0,5,6, 1,6,4,7, 1,3,4,4},
        {0,0,1,7, 1,6,4,7, 1,3,4,4, 1,0,4,1, 4,4,5,6, 4,1,5,3},
        {0,1,1,6, 1,6,5,7, 1,0,5,1},
        {0,0,1,7, 4,1,5,6, 1,6,4,7, 1,0,4,1},
        {0,0,1,7, 1,6,5,7, 1,0,5,1, 1,3,4,4},
        {0,0,1,7, 1,6,5,7, 1,3,4,4},
        {0,1,1,6, 1,6,5,7, 1,0,5,1, 4,1,5,4, 3,3,4,4},
        {0,0,1,7, 4,0,5,7, 1,3,4,4},
        {2,0,3,7, 0,6,5,7, 0,0,5,1},
        {3,1,4,7, 1,0,3,1, 2,6,5,7, 0,1,1,2},
        {0,0,1,7, 1,3,2,4, 2,4,3,5, 2,2,3,3, 3,5,4,6, 3,1,4,2, 4,6,5,7, 4,0,5,1},
        {0,0,1,7, 1,0,5,1},
        {0,0,1,7, 4,0,5,7, 2,3,3,5, 1,5,2,6, 3,5,4,6},
        {0,0,1,7, 4,0,5,7, 1,4,2,6, 3,1,4,3, 2,3,3,4},
        {0,1,1,6, 4,1,5,6, 1,6,4,7, 1,0,4,1},
        {0,0,1,7, 1,6,4,7, 1,3,4,4, 4,4,5,6},
        {0,1,1,6, 4,2,5,6, 1,6,4,7, 1,0,3,1, 2,2,3,3, 3,1,4,2, 4,0,5,1},
        {0,0,1,7, 1,6,4,7, 1,3,4,4, 4,4,5,6, 2,2,3,3, 3,1,4,2, 4,0,5,1},
        {0,0,4,1, 1,6,5,7, 1,3,4,4, 0,4,1,6, 4,1,5,3},
        {2,0,3,7, 0,6,5,7},
        {0,1,1,7, 4,1,5,7, 1,0,4,1},
        {0,3,1,7, 4,3,5,7, 1,1,2,3, 3,1,4,3, 2,0,3,1},
        {0,0,1,7, 4,0,5,7, 2,2,3,4, 1,1,2,2, 3,1,4,2},
        {0,5,1,7, 0,0,1,2, 4,5,5,7, 4,0,5,2, 1,4,2,5, 1,2,2,3, 2,3,3,4, 3,4,4,5, 3,2,4,3},
        {2,0,3,4, 0,5,1,7, 4,5,5,7, 1,4,2,5, 3,4,4,5},
        {0,6,5,7, 0,0,5,1, 0,1,1,2, 1,2,2,3, 2,3,3,4, 3,4,4,5, 4,5,5,6}};
    /** How the letters are painted: the top and the foot of their face, their sides, the dark behind them. */
    private static int HIGH, LOW, SIDE, EDGE;
    private static float G;
    private static void start(int spell, float ground) { n = 0; G = ground; PaintFigure.rest(); switch (spell) { case HEAL, REVEAL -> ink(0xFFFFFFFF, 0xFFFFD98A, 0xFF9A6A2A, 0xFF4A2C5E); case PETRIFY -> ink(0xFFF2F0F6, 0xFFA8A6B4, 0xFF5C5A68, 0xFF24222C); case COWER, SLUDGE -> ink(0xFFFFA8D8, 0xFFB01E6A, 0xFF3A0A38, 0xFF14040F); default -> ink(0xFFFFFFFF, 0xFFA66CFF, 0xFF4418A0, 0xFF150830); } }
    private static void ink(int high, int low, int side, int edge) { HIGH = high; LOW = low; SIDE = side; EDGE = edge; }
    private static final float[] Q = new float[20]; private static final int[] C = new int[4];
    /** The way a word lies: its row A, its height B, and D towards whoever reads it. */
    private static float Ax, Ay, Az, Bx, By, Bz, Dx, Dy, Dz;
    /** Sets it for a word at x y z; seen from behind it turns round, so that everybody can read it. */
    private static void lay(MagicMesh m, float x, float y, float z, float ax, float ay, float az, float bx, float by, float bz) { float l = 1 / Math.max(1e-4f, far(ax, ay, az)); Ax = ax * l; Ay = ay * l; Az = az * l; l = 1 / Math.max(1e-4f, far(bx, by, bz)); Bx = bx * l; By = by * l; Bz = bz * l; Dx = Ay * Bz - Az * By; Dy = Az * Bx - Ax * Bz; Dz = Ax * By - Ay * Bx; if ((m.eye(0) - x) * Dx + (m.eye(1) - y) * Dy + (m.eye(2) - z) * Dz < 0) { Ax = -Ax; Ay = -Ay; Az = -Az; Dx = -Dx; Dy = -Dy; Dz = -Dz; } }
    private static void side(MagicMesh m, float x, float y, float z, float px, float py, float pz, float qx, float qy, float qz, int low, int high) { for (int k = 0; k < 4; k++) { float p = k == 1 || k == 2 ? 1 : -1, q = k > 1 ? 1 : -1; Q[k * 5] = x + px * p + qx * q; Q[k * 5 + 1] = y + py * p + qy * q; Q[k * 5 + 2] = z + pz * p + qz * q; Q[k * 5 + 3] = WU; Q[k * 5 + 4] = WV; C[k] = q > 0 ? high : low; } m.face(KIT, false, Q, C); }
    /** One letter, its middle at x y z, {@code c} blocks for a cell, {@code apart} blows its beams away from each other. */
    private static void letter(MagicMesh m, char ch, float x, float y, float z, float c, float deep, float apart, int salt) {
        c *= debris(m, x, y, z); if (ch < 'A' || ch > 'Z' || c < 0.008f) return; int[] f = FONT[ch - 'A']; float h = deep * c / 2, s = 1 - 0.75f * clamp(apart / 3); if (s < 0.05f) return;
        for (int i = 0; i < f.length; i += 4) {
            float u = ((f[i] + f[i + 2]) * 0.5f - 2.5f) * c, v = ((f[i + 1] + f[i + 3]) * 0.5f - 3.5f) * c, a = (f[i + 2] - f[i]) * 0.5f * c * s, b = (f[i + 3] - f[i + 1]) * 0.5f * c * s, w = (rnd(i, salt) - 0.4f) * apart * 5 * c; u *= 1 + apart * (0.6f + 0.8f * rnd(i, salt + 1)); v = v * (1 + apart * (0.6f + 0.8f * rnd(i, salt + 2))) - apart * apart * c * 0.8f;
            float X = x + Ax * u + Bx * v + Dx * w, Y = y + Ay * u + By * v + Dy * w, Z = z + Az * u + Bz * v + Dz * w, ex = m.eye(0) - X, ey = m.eye(1) - Y, ez = m.eye(2) - Z, eu = ex * Ax + ey * Ay + ez * Az, ev = ex * Bx + ey * By + ez * Bz, o = c * 0.24f, d = -h * 0.9f;
            int low = blend(LOW, HIGH, clamp((v - b) / (7 * c) + 0.5f)), high = blend(LOW, HIGH, clamp((v + b) / (7 * c) + 0.5f));
            side(m, X + Dx * d, Y + Dy * d, Z + Dz * d, Ax * (a + o), Ay * (a + o), Az * (a + o), Bx * (b + o), By * (b + o), Bz * (b + o), EDGE, EDGE);
            if (Math.abs(eu) > a) { float g = eu > 0 ? a : -a; side(m, X + Ax * g, Y + Ay * g, Z + Az * g, Dx * h, Dy * h, Dz * h, Bx * b, By * b, Bz * b, SIDE, blend(SIDE, LOW, 0.35f)); }
            if (Math.abs(ev) > b) { float g = ev > 0 ? b : -b; int k = ev > 0 ? blend(SIDE, HIGH, 0.45f) : blend(SIDE, EDGE, 0.4f); side(m, X + Bx * g, Y + By * g, Z + Bz * g, Ax * a, Ay * a, Az * a, Dx * h, Dy * h, Dz * h, k, k); }
            side(m, X + Dx * h, Y + Dy * h, Z + Dz * h, Ax * a, Ay * a, Az * a, Bx * b, By * b, Bz * b, low, high);
        }
    }
    /** What a word does while it stands: {@code APART} breaks it, {@code SWAY} rocks its letters, {@code DROOP} lets them sink one after another. */
    private static float APART, SWAY, DROOP;
    /** The word along the way that is set, {@code shown} letters of it (they spring up one by one). */
    private static void word(MagicMesh m, String s, float x, float y, float z, float c, float shown, float t) {
        int l = s.length(); if (c < 0.01f) return; float bright = near(m, x, y, z) * clamp(shown) * (1 - clamp(APART)); for (int i = 0; i < 3; i++) { float u = (i - 1) * l * 1.9f * c; m.sprite(SOFT, false, x + Ax * u - Dx * c, y + Ay * u - Dy * c, z + Az * u - Dz * c, 6.5f * c, 0, alpha(LOW, 0.55f * bright)); }
        for (int i = 0; i < l; i++) { float q = clamp(shown - i); if (q <= 0) continue; float u = (i - (l - 1) / 2f) * 6.1f * c, v = SWAY * c * sin(t * 0.35f + i * 1.3f) - DROOP * c * smooth(clamp(DROOP / 6 * 1.6f - i * 0.12f)), k = c * (1 + 0.7f * (1 - q)) * smooth(q * 1.6f); letter(m, s.charAt(i), x + Ax * u + Bx * v, y + Ay * u + By * v, z + Az * u + Bz * v, k, 1.7f, APART, i * 7 + l); }
    }
    private static void whole() { APART = SWAY = DROOP = 0; }
    /** The word standing at an angle of the circle, across the way out. {@code tip}: leaning outward (+) or over those inside (-). */
    private static void around(MagicMesh m, String s, float a, float r, float y, float c, float tip, float shown, float t) { float x = cos(a) * r, z = sin(a) * r; lay(m, x, y, z, -sin(a), 0, cos(a), cos(a) * tip, 1, sin(a) * tip); word(m, s, x, y, z, c, shown, t); }
    /** Letters all round a circle, like a band that is being read. */
    private static void band(MagicMesh m, String s, int many, float r, float y, float a0, float c, float shown, float tip, float t) {
        int l = s.length(); for (int i = 0; i < many; i++) { float q = clamp(shown - i); if (q <= 0) break; if (s.charAt(i % l) == ' ') continue; int b = i, e = i; while (b > 0 && s.charAt((b - 1) % l) != ' ') b--; while (e < many - 1 && s.charAt((e + 1) % l) != ' ') e++;
            float mid = (b + e) / 2f, am = a0 + TAU * mid / many; int way = (m.eye(0) - cos(am) * r) * cos(am) + (m.eye(2) - sin(am) * r) * sin(am) < 0 ? 1 : -1;      // every word reads right for the one who looks at it
            float a = am + way * TAU * (i - mid) / many, x = cos(a) * r, z = sin(a) * r, v = y + SWAY * c * sin(t * 0.2f + i * 0.9f); lay(m, x, v, z, -sin(a), 0, cos(a), cos(a) * tip, 1, sin(a) * tip); letter(m, s.charAt(i % l), x, v, z, c * (1 + 0.6f * (1 - q)), 1.5f, APART, i); }
    }

    // ------------------------------------------------------------------ what goes with them
    private static int shade(int c, float k) { return c & 0xFF000000 | Math.min(255, (int) ((c >> 16 & 255) * k)) << 16 | Math.min(255, (int) ((c >> 8 & 255) * k)) << 8 | Math.min(255, (int) ((c & 255) * k)); }
    private static float lamp(float nx, float ny, float nz) { return 0.60f + 0.50f * clamp(0.42f - 0.30f * nx + 0.66f * ny + 0.28f * nz); }
    /** A figure from Blender: its left side along X, its height along Y, its front along X x Y, each side lit as it turns to the sky. Bends set before are used and cleared. */
    private static void place(MagicMesh m, PaintFigure f, float x, float y, float z, float Xx, float Xy, float Xz, float Yx, float Yy, float Yz, float size, int tone) {
        float Zx = Xy * Yz - Xz * Yy, Zy = Xz * Yx - Xx * Yz, Zz = Xx * Yy - Xy * Yx; int from = m.quads(); f.draw(m, 0, 0, 0, size, 0, 0, -99, 99, 1, tone); PaintFigure.rest();
        for (int p = from * 12; p < m.quads() * 12; p += 3) { float a = m.pos[p], b = m.pos[p + 1], c = m.pos[p + 2]; m.pos[p] = x + Xx * a + Yx * b + Zx * c; m.pos[p + 1] = y + Xy * a + Yy * b + Zy * c; m.pos[p + 2] = z + Xz * a + Yz * b + Zz * c; }
        lit(m, from);
    }
    private static void lit(MagicMesh m, int from) {
        for (int i = from; i < m.quads(); i++) { int p = i * 12; float ax = m.pos[p + 3] - m.pos[p], ay = m.pos[p + 4] - m.pos[p + 1], az = m.pos[p + 5] - m.pos[p + 2], bx = m.pos[p + 9] - m.pos[p], by = m.pos[p + 10] - m.pos[p + 1], bz = m.pos[p + 11] - m.pos[p + 2], nx = ay * bz - az * by, ny = az * bx - ax * bz, nz = ax * by - ay * bx, l = 1 / Math.max(1e-9f, far(nx, ny, nz)); if (nx * (m.eye(0) - m.pos[p]) + ny * (m.eye(1) - m.pos[p + 1]) + nz * (m.eye(2) - m.pos[p + 2]) < 0) l = -l;
            float k = lamp(nx * l, ny * l, nz * l); for (int c = i * 4; c < i * 4 + 4; c++) m.col[c] = shade(m.col[c], k); }
    }
    /** The figure with its front along d; {@code roll} turns it round that line. */
    private static void aim(MagicMesh m, PaintFigure f, float x, float y, float z, float dx, float dy, float dz, float roll, float size, int tone) {
        float l = 1 / Math.max(1e-4f, far(dx, dy, dz)); dx *= l; dy *= l; dz *= l; boolean steep = Math.abs(dy) > 0.95f; float ux = steep ? 1 : 0, uy = steep ? 0 : 1, k = ux * dx + uy * dy; ux -= dx * k; uy -= dy * k; float uz = -dz * k; l = 1 / far(ux, uy, uz); ux *= l; uy *= l; uz *= l;
        float sx = uy * dz - uz * dy, sy = uz * dx - ux * dz, sz = ux * dy - uy * dx, c = cos(roll), s = sin(roll), Yx = ux * c + sx * s, Yy = uy * c + sy * s, Yz = uz * c + sz * s; place(m, f, x, y, z, Yy * dz - Yz * dy, Yz * dx - Yx * dz, Yx * dy - Yy * dx, Yx, Yy, Yz, size, tone);
    }

    private static float R(float r) { return Math.max(3.4f, Math.min(6.0f, r * 0.8f)); }
    private static float gone(float t, float dur, float over) { return 1 - smooth((t - dur + over) / over); }
    /** The voice: bows of pressed air that widen on their way. */
    private static void voice(MagicMesh m, float x0, float x1, float y, float q, float k) { for (int i = 0; i < 3; i++) { float e = clamp(q * 1.5f - 0.22f * i); if (e <= 0 || e >= 1) continue; for (int s = -1; s < 2; s += 2) { n = 0; float X = mix(x0, x1, e), r = 0.45f + 1.2f * e; for (int j = 0; j <= 10; j++) { float a = -0.95f + 1.9f * j / 10; to(X - 0.35f * (1 - cos(a)), y + sin(a) * r * 0.75f, s * cos(a) * r, 0.11f * cos(a * 1.4f)); } flow(m, DUSK, LOW, WHITE, k * (1 - e), k * (1 - e), 0); } } }
    private static void streak(MagicMesh m, float x, float y0, float y1, float z, float w, float k) { n = 0; for (int i = 0; i <= 5; i++) to(x, mix(y0, y1, i / 5f), z, w * (0.2f + 0.8f * i / 5)); flow(m, DUSK, LOW, WHITE, 0, k, 0); }
    private static void puffs(MagicMesh m, float x, float z, float r, float e, float life, int many, float size, int c, int salt, float t) { if (e <= 0 || e >= life) return; float q = e / life; for (int i = 0, k = m.some(many, many / 2); i < k; i++) { float a = TAU * (i + rnd(i, salt)) / k, d = r * (0.35f + 0.65f * ease(q * 1.6f)) * (0.8f + 0.3f * rnd(i, salt + 1)); mist(m, x + cos(a) * d, G + 0.2f + 0.6f * q * rnd(i, salt + 2), z + sin(a) * d, size * (0.6f + 0.8f * q), c, 0.8f * (1 - q), i, t); } }
    /** Blocks of the ground pressed up round a place. */
    private static void heaved(MagicMesh m, float x, float z, float r, float e, float life, int many, float size, int salt) { if (e <= 0 || e >= life) return; for (int i = 0, c = m.some(many, many / 2 + 1); i < c; i++) { float a = TAU * (i + 0.5f * rnd(i, salt)) / c, up = ease(e / 3) * (1 - smooth((e - life * 0.65f) / (life * 0.35f))), s = size * (0.7f + 0.6f * rnd(i, salt + 1)); block(m, KIT, x + cos(a) * r, G + s * (1.1f * up - 1), z + sin(a) * r, s, a, 0.55f * up, EARTH, SOD); } }

    // ------------------------------------------------------------------ the word is said
    /** The letters spring into the air before the mouth, one after another; then the word drives forward. */
    private static void spoken(MagicMesh m, int spell, float t, float dur) {
        String s = WORDS[spell]; int l = s.length(); float say = dur * 0.4f, go = smooth((t - dur * 0.62f) / (dur * 0.36f)), x = 3.2f + 3.4f * go * go, y = 0.85f + 0.2f * go, c = Math.min(0.085f, 0.46f / l) * (1 + 0.6f * go); whole(); APART = 2.6f * smooth((go - 0.55f) / 0.45f); lay(m, x, y, 0, 0, 0, 1, 0.08f, 1, 0);
        word(m, s, x, y + 0.02f * sin(t * 1.7f) * (1 - go), 0, c, (t + 1.5f) / say * l, t); voice(m, 1.6f, 6, 0.25f, clamp(t / (dur * 0.9f)), 0.8f); int last = (int) ((t + 1.5f) / say * l); if (last < l) { float z = (last - (l - 1) / 2f) * 6.1f * c; glow(m, x - 0.1f, y, z * Az, 0.5f, LOW, 1); }
    }
    private static void homing(MagicMesh m, float t, float dur, float len) { float f = clamp((t + 1) / (dur * 0.85f)), k = gone(t, dur, 4); whole(); for (int i = 0; i < 5; i++) { float g = clamp(f * 1.3f - 0.075f * i), x = mix(0, len, g), b = sin(PI * g); if (g <= 0 || g >= 1) continue; float y = 0.6f * b * sin(i * 2.4f), z = 0.6f * b * cos(i * 2.4f); lay(m, x, y, z, 0, sin(t * 0.4f + i), cos(t * 0.4f + i), 0, cos(t * 0.4f + i), -sin(t * 0.4f + i)); letter(m, "SHATTER".charAt(i + 1), x, y, z, 0.045f * k, 1.6f, 0.4f, i); spark(m, x - 0.7f * Math.min(1, len / 4), y, z, 0.6f * Math.min(1, len / 4), 0, 0, 0.08f, LOW, k); } glow(m, len * f, 0, 0, 0.5f, VIOLET, k * 0.8f); }
    private static void flung(MagicMesh m, float t, float dur, float len) {
        float f = clamp((t + 0.5f) / (dur * 0.78f)), k = gone(t, dur, 4), x = mix(1.9f, Math.max(2, len - 1.4f), f), z = 0.5f * (1 - f); sword(m, x, -0.1f, z, 1, 0, 0, t * 0.9f, 0.038f * ease((t + 2) / 4) * k); for (int s = 0; s < 3; s++) { n = 0; for (int i = 0; i <= 12; i++) { float q = i / 12f, X = mix(Math.max(1.2f, x - 4), x + 0.6f, q), a = X * 1.6f + s * TAU / 3, r = 0.32f * (0.3f + 0.7f * q); to(X, -0.1f + sin(a) * r, z + cos(a) * r, 0.02f + 0.11f * q); } flow(m, DUSK, s == 0 ? PALE : VIOLET, WHITE, 0, k, -t * 0.1f); }
        if (f >= 1) sparks(m, len, -0.1f, 0, -0.5f, 0.3f, 0, t - dur * 0.78f, dur * 0.22f + 1, 14, 1.3f, 0.07f, PALE, VIOLET, 5);
    }
    /** The weapon with its point along d; x y z is the pommel. */
    private static void sword(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float roll, float size) { if (size < 0.003f) return; axes(dx, dy, dz); float c = cos(roll), s = sin(roll), l = 1 / far(dx, dy, dz); place(m, SWORD, x, y, z, UX * c + VX * s, UY * c + VY * s, UZ * c + VZ * s, dx * l, dy * l, dz * l, size, WHITE); }
    /** What is torn from the foe comes back as letters on a cord of light. */
    private static void siphon(MagicMesh m, float t, float dur, float len) { float f = clamp((t + 1) / (dur * 0.6f)), k = gone(t, dur, 6); for (int s = 0; s < 3; s++) { n = 0; for (int i = 0; i <= 14; i++) { float q = i / 14f * f, a = q * 6 + s * TAU / 3 + t * 0.35f, r = 0.45f * sin(PI * q); to(mix(0, len, q), sin(a) * r + 0.35f * sin(PI * q), cos(a) * r, 0.05f + 0.12f * i / 14f); } flow(m, DUSK, s == 0 ? PALE : VIOLET, WHITE, 0.4f * k, k, -t * 0.15f); } whole(); for (int i = 0; i < 5; i++) { float q = frac(t / 14 + i * 0.2f) * f, y = 0.35f * sin(PI * q), z = 0.12f * sin(i * 2 + t * 0.3f); lay(m, len * q, y, z, 1, 0, 0, 0, 1, 0); letter(m, "DRAIN".charAt(i), len * q, y, z, 0.05f * k * sin(PI * clamp(q * 1.1f)), 1.6f, 0, i); } }

    // ------------------------------------------------------------------ what each word does
    /** HALT: the word comes down like a gate on every side and stands in the ground; nothing gets past it. */
    private static void halt(MagicMesh m, float t, float dur, float r) {
        float R = R(r), out = gone(t, dur, 9), c = 0.15f; whole(); int k = m.some(5, 4); for (int i = 0; i < k; i++) { float a = TAU * i / k + 0.4f, f = clamp((t + 1 - i * 0.6f) / 6), e = t - 5 - i * 0.6f, y = c * 3.2f + 5.5f * (1 - f * f) - c * 7 * (1 - out); if (f <= 0) continue; SWAY = e > 0 && e < 6 ? 0.5f * (1 - e / 6) : 0; around(m, "HALT", a, R, y, c, 0.06f, 9, t * 6); float x = cos(a) * R, z = sin(a) * R; if (f < 1) { streak(m, x, y + 2.4f, y + 0.5f, z, 0.3f, 0.8f); } puffs(m, x, z, 1.6f, e, 14, 6, 0.5f, DUST, i, t); heaved(m, x, z, 1.5f, e, dur - 9, 5, 0.17f, i * 3); }
        SWAY = 0; float e = t - 6; if (e > 0) swell(m, 0, 0, 0, Math.min(R * 0.96f, R * ease(e / 7)), 0.6f, 0.35f, DUSK, PALE, 0.8f * out, 4);
    }
    /** SHATTER: the word stands round the caster like glass, bursts at one blow, and the splinters of it come home as light. */
    private static void shatter(MagicMesh m, float t, float dur, float r) {
        float R = 2.9f, br = t - dur * 0.3f, q = clamp(br / (dur * 0.45f)); whole(); APART = q <= 0 ? 0 : 3.0f * ease(q); SWAY = q <= 0 ? 0.3f * smooth(t / (dur * 0.3f)) : 0; for (int i = 0; i < 3 && q < 1; i++) around(m, "SHATTER", TAU * i / 3 + 0.5f, R * (1 + 0.35f * ease(q)), 0.62f + 0.25f * q, 0.105f, -0.12f, (t + 2) * 1.6f, t * 5);
        if (br <= 0) return; for (int i = 0; i < 3; i++) { float a = TAU * i / 3 + 0.5f; sparks(m, cos(a) * R, 0.8f, sin(a) * R, cos(a), 0.3f, sin(a), br, 15, 14, 1.8f, 0.08f, WHITE, VIOLET, i * 5); } swell(m, 0, 0, 0, R + 2 * ease(br / 12), 0.6f, 0.4f * (1 - clamp(br / 14)), DUSK, PALE, 0.9f * (1 - clamp(br / 14)), 3);
        for (int i = 0, c = m.some(14, 8); i < c; i++) { float g = clamp((br - 6 - 6 * rnd(i, 1)) / 11), a = TAU * i / c, d = mix(4.4f, own(m) ? 2.3f : 0.5f, ease(g)); if (g > 0 && g < 1) glow(m, cos(a + g) * d, 0.4f + 1.4f * rnd(i, 2), sin(a + g) * d, 0.24f, i % 2 == 0 ? PALE : VIOLET, sin(PI * g)); }
    }
    /** HEAL: the letters walk round the wounded in golden light and rise. */
    private static void heal(MagicMesh m, float t, float dur, float r) {
        float out = gone(t, dur, 9), g = clamp((t + 1) / 10); boolean own = own(m); float R = own ? 2.9f : 1.35f; whole(); SWAY = 0.6f; band(m, "HEAL HEAL ", own ? 20 : 15, R, own ? 0.75f : 0.9f + 0.35f * smooth(t / dur), t * 0.05f, (own ? 0.085f : 0.065f) * out, (t + 1) * 2.2f, 0, t); SWAY = 0;
        pool(m, 0, 0, 0, 2.6f * ease(g), 0xFF7A4CC0, 0xFFFFE6A0, 0.75f * out, t, 4); for (int s = 0; s < 4; s++) { float q = frac(t / 24 + s * 0.25f); n = 0; for (int i = 0; i <= 14; i++) { float f = clamp(q * 1.5f - 0.5f * (1 - i / 14f)), a = s * TAU / 4 + f * 4; to(cos(a) * R * (1 - 0.35f * f), 0.1f + (own ? 1.0f : 2.5f) * f, sin(a) * R * (1 - 0.35f * f), 0.03f + 0.12f * i / 14f); } flow(m, 0xFF7A4CC0, 0xFFFFD070, WHITE, 0, 0.9f * out * sin(PI * q), -t * 0.1f); }
        for (int i = 0, c = m.some(18, 10); i < c; i++) { float q = frac(t * 0.03f + rnd(i, 2)), a = TAU * rnd(i, 3), d = R * (0.8f + 1.1f * rnd(i, 4)); glow(m, cos(a) * d, 0.1f + 2.5f * q, sin(a) * d, 0.2f, i % 3 == 0 ? VIOLET : 0xFFFFD070, out * sin(PI * q)); }
    }
    /** DEVOUR: the ground turns to black water, the word sinks in it, and hands come up. */
    private static void devour(MagicMesh m, float t, float dur, float r) {
        float out = gone(t, dur, 24), R = R(r) * ease((t + 2) / 14) * (0.5f + 0.5f * out); boolean own = own(m); pool(m, 0, 0, 0, R * 1.12f, NIGHT, 0xFFB01E6A, 0.95f * out, t, 5); pool(m, 0, 0.03f, 0, R * 0.62f, 0xFF050208, 0xFF5A1050, 0.9f * out, -t, 8); whole();
        for (int i = 0; i < 3; i++) { float q = frac(t / 90 + i / 3f), y = t < 30 ? mix(1.1f, 0.35f, t / 30) : 0.9f - 1.6f * q; SWAY = 0.7f; if (y > -0.5f) around(m, "DEVOUR", TAU * i / 3 + 0.3f + 0.4f * (int) (t / 90 + i / 3f), R(r) * 0.92f, y, 0.115f * out * (t < 30 ? 1 : smooth(q * 6)), -0.25f, (t + 2) * 0.8f, t); } SWAY = 0;
        for (int i = 0; i < 6; i++) { float a = TAU * i / 6 + 0.45f, d = Math.max(own ? 2.7f : 0, R(r) * (0.45f + 0.35f * rnd(i, 3))), up = ease(clamp((t - 6 - i * 2) / 10)) * out, sway = sin(t * 0.09f + i * 2), grab = 25 + 30 * sin(t * 0.2f + i); if (up < 0.03f) continue; for (int f = 2; f < 12; f++) HAND.bend(f, grab * 0.6f, 0, 0); place(m, HAND, cos(a) * d, -1.4f * (1 - up), sin(a) * d, -sin(a), 0, cos(a), -cos(a) * 0.15f * sway, 1, -sin(a) * 0.15f * sway, 0.044f, WHITE); }
        for (int i = 0, c = m.some(10, 6); i < c; i++) { float q = frac(t * 0.02f + rnd(i, 5)), a = TAU * rnd(i, 6), d = Math.max(own ? 2.3f : 0.4f, R * 0.9f * rnd(i, 7)); mist(m, cos(a) * d, 0.15f + 0.8f * q, sin(a) * d, 0.35f + 0.3f * q, i % 2 == 0 ? 0xFF4A1848 : 0xFF20102E, 0.8f * out * sin(PI * q), i, t); }
    }
    /** TRIDENT: the word is said, folds together, and stands there as the weapon. */
    private static void trident(MagicMesh m, float t, float dur) {
        float out = gone(t, dur, 7), g = smooth((t - 5) / 9), x = 3.0f, z = own(m) ? 1.4f : 0.9f, up = ease(clamp((t - 8) / 9)); whole(); pool(m, x, 0, z, 1.25f * ease((t + 2) / 6) * out, NIGHT, VIOLET, 0.95f * out, t, 6); if (g < 1) { lay(m, x, 1.5f, z, 0, 0, 1, 0, 1, 0); for (int i = 0; i < 7; i++) { float q = clamp((t + 2) * 1.6f - i), u = (i - 3) * 0.6f * (1 - g) * Az; if (q > 0) letter(m, "TRIDENT".charAt(i), x, mix(1.5f, 0.4f + 0.35f * i, g), z + u, 0.095f * (1 - 0.7f * g), 1.7f, 0, i); } }
        if (up > 0.02f) { place(m, FORK, x, -2.6f * (1 - up) + 0.12f + 0.05f * sin(t * 0.2f), z, 0, 0, -1, 0, 1, 0, 0.040f * out, WHITE); glow(m, x, 2.5f * up, z, 1.1f, VIOLET, 0.6f * out); } for (int s = 0; s < 3; s++) { float q = clamp((t - 8 - s * 2) / 14); n = 0; for (int i = 0; i <= 14; i++) { float f = clamp(q * 1.5f - 0.5f * (1 - i / 14f)), a = s * TAU / 3 + f * 7; to(x + cos(a) * (0.85f - 0.55f * f), 0.1f + 2.7f * f, z + sin(a) * (0.85f - 0.55f * f), 0.03f + 0.12f * i / 14f); } flow(m, DUSK, s == 0 ? PALE : VIOLET, WHITE, 0, out * (1 - smooth((q - 0.8f) * 5)), -t * 0.1f); }
        sparks(m, x, 2.3f, z, 0, 0.3f, 0, t - 15, 16, 22, 1.5f, 0.07f, WHITE, VIOLET, 4); puffs(m, x, z, 1.8f, t - 8, 16, 8, 0.5f, 0xFF6A5A90, 3, t); heaved(m, x, z, 1.25f, t - 8, dur - 9, 7, 0.18f, 5);
    }
    /** SWORDS: the word hangs in the sky and lets its letters go, and each of them strikes as a blade. */
    private static void swords(MagicMesh m, float t, float dur, float r) {
        float out = gone(t, dur, 10), R = Math.max(2.6f, Math.min(4.2f, r * 0.6f)), top = 5.4f; whole(); boolean seen = !own(m); int c = m.some(8, 6);
        for (int i = 0; i < c; i++) { float a = i * 2.4f + 0.5f, d = R * (0.55f + 0.45f * rnd(i, 1)), x = cos(a) * d, z = sin(a) * d, born = 4 + i * 2.4f, f = clamp((t - born) / 5), y = mix(top, 1.55f, f * f), e = t - born - 4.5f; if (t < born) { lay(m, x, top, z, -sin(a), 0, cos(a), 0, 1, 0); letter(m, "SWORDS".charAt(i % 6), x, top, z, 0.12f * clamp((t + 2) * 1.2f - i), 1.7f, 0, i); continue; } sword(m, x, y, z, 0.07f * (rnd(i, 3) - 0.5f), -1, 0.07f * (rnd(i, 4) - 0.5f), a, 0.042f * out); if (e < 3) streak(m, x, y + 3.2f, y, z, 0.24f, 1 - clamp(e / 3)); glow(m, x, 0.25f, z, 1.1f, PALE, e > 0 ? 1 - clamp(e / 5) : 0); puffs(m, x, z, 1.1f, e, 12, 5, 0.4f, DUST, i, t); heaved(m, x, z, 0.6f, e, dur - born - 8, 4, 0.14f, i * 3); sparks(m, x, 0.3f, z, 0, 0.7f, 0, e, 11, 9, 1.1f, 0.06f, WHITE, VIOLET, i * 4); }
        if (seen && t < 30) mist(m, 0, top + 0.6f, 0, 1.6f, DUSK, 0.6f * (1 - clamp((t - 20) / 10)), 3, t);
    }
    /** SEAL: a band of letters runs round the place, draws tight and is locked. */
    private static void seal(MagicMesh m, float t, float dur, float r) {
        float R = R(r), out = gone(t, dur, 9), g = smooth((t - 6) / 9), shut = t - 15; boolean own = own(m); whole(); band(m, "SEAL ", 25, mix(R * 1.15f, R * 0.88f, g), 0.45f, t * 0.03f * (1 - g), 0.105f * out, (t + 1) * 3.4f, 0, t); band(m, "SEAL ", 20, mix(R * 1.1f, R * 0.88f, g), own ? 2.9f : 1.75f, -t * 0.03f * (1 - g) + 0.3f, 0.095f * out, (t - 2) * 3f, own ? -0.2f : 0, t);
        for (int i = 0; i < 4; i++) { float a = TAU * i / 4 + 0.75f, q = ease(clamp((t - 8 - i) / 6)); if (q < 0.03f) continue; float x = cos(a) * R * 0.93f, z = sin(a) * R * 0.93f; place(m, LOCK, x, 0.75f + (shut < 0 ? 0.25f : 0), z, -sin(a), 0, cos(a), 0, 1, 0, 0.050f * q * out, WHITE); glow(m, x, 1.2f, z, 0.9f, PALE, shut > 0 ? 1 - clamp(shut / 5) : 0); sparks(m, x, 1.2f, z, 0, 0.2f, 0, shut, 10, 7, 0.9f, 0.05f, WHITE, VIOLET, i * 3); }
        pool(m, 0, 0, 0, R * 0.95f * ease((t + 1) / 10), NIGHT, VIOLET, 0.45f * out, t, 7); if (shut > 0) swell(m, 0, 0, 0, R * (1 - 0.6f * ease(shut / 10)), 0.6f, 0.4f, DUSK, PALE, 0.8f * (1 - clamp(shut / 12)), 3);
    }
    /** REJECT: the word is a wall that shoves outward on all sides; what stood there as a ward goes to pieces before it. */
    private static void reject(MagicMesh m, float t, float dur, float r) {
        float R = Math.max(4.5f, Math.min(8, r * 1.1f)), f = ease(clamp((t - 2) / (dur * 0.45f))), d = mix(2.4f, R, f), k = 1 - smooth((t - dur * 0.55f) / (dur * 0.3f)); whole(); APART = 2.8f * (1 - k); for (int i = 0; i < 4 && k > 0.02f; i++) { float a = TAU * i / 4 + 0.45f; around(m, "REJECT", a, d, 0.55f + 0.2f * f, 0.10f + 0.045f * f, 0.12f, (t + 3) * 2.2f, t); for (int j = -1; j < 2; j++) { n = 0; for (int q = 0; q <= 8; q++) { float e = mix(Math.max(2.0f, d - 3), d - 0.2f, q / 8f), b = a + j * 0.36f; to(cos(b) * e, 0.35f + 0.3f * (j & 1), sin(b) * e, 0.02f + 0.15f * q / 8f); } flow(m, DUSK, j == 0 ? PALE : VIOLET, WHITE, 0, k * smooth(f * 4) * (1 - smooth((f - 0.9f) * 9)), -t * 0.1f); } }
        swell(m, 0, 0, 0, d, 0.8f, 0.7f * (1 - f) + 0.2f, DUSK, PALE, 0.9f * k, 4); puffs(m, 0, 0, d * 1.05f, t - 1, dur * 0.7f, 16, 0.55f, DUST, 5, t); for (int i = 0; i < 8; i++) { float a = TAU * i / 8 + 0.2f; sparks(m, cos(a) * R * 0.8f, 1.0f, sin(a) * R * 0.8f, cos(a), 0.4f, sin(a), t - dur * 0.3f, dur * 0.4f, 6, 1.6f, 0.08f, WHITE, VIOLET, i * 3); }
    }
    /** FALL: the word lies flat over the place like a lid of stone and comes down with all its weight. */
    private static void fall(MagicMesh m, float t, float dur, float r) {
        float R = R(r), f = clamp((t + 1) / 10), y = mix(5.5f, 0.22f, f * f * f), e = t - 9, out = gone(t, dur, 9); whole(); for (int i = 0; i < 4; i++) { float a = TAU * i / 4 + 0.6f, x = cos(a) * R * 0.85f, z = sin(a) * R * 0.85f; lay(m, x, y - 0.4f * (1 - out), z, -sin(a), 0, cos(a), cos(a), 0, sin(a)); if (Dy < 0) { Ax = -Ax; Az = -Az; } word(m, "FALL", x, y - 0.4f * (1 - out), z, 0.17f, (t + 3) * 3, t); if (f < 1) for (int j = -1; j < 2; j++) streak(m, x - sin(a) * j * 1.6f, y + 3, y + 0.3f, z + cos(a) * j * 1.6f, 0.22f, 0.7f); heaved(m, x, z, 2.0f, e, dur - 11, 7, 0.24f, i * 5); puffs(m, x, z, 2.3f, e, 16, 6, 0.65f, DUST, i * 3, t); }
        if (e > 0) { swell(m, 0, 0, 0, R * 1.3f * ease(e / 12), 0.9f, 0.8f * (1 - clamp(e / 16)), DUSK, PALE, 0.9f * (1 - clamp(e / 18)), 4); } for (int i = 0, c = m.some(12, 7); i < c; i++) { float q = frac(t / 10 + rnd(i, 1)), a = TAU * rnd(i, 2), d = Math.max(2.4f, R * 1.1f * rnd(i, 3)); spark(m, cos(a) * d, 3.4f - 3.0f * q, sin(a) * d, 0, -0.7f, 0, 0.06f, i % 2 == 0 ? PALE : VIOLET, out * sin(PI * q)); }
    }
    /** REVEAL: the letters open like a lid, an eye looks out and its light walks over the ground. */
    private static void reveal(MagicMesh m, float t, float dur, float r) {
        float out = gone(t, dur, 9), open = ease(clamp((t - 4) / 7)), R = R(r), x = own(m) ? R : 0, y = own(m) ? 4.4f : 3.9f, look = 0.5f * sin(t * 0.12f); whole(); lay(m, x, y, 0, 0, 0, 1, 0, 1, 0); float s = Dx; place(m, EYE, x, y, 0, 0, 0, -s, 0, Math.max(0.05f, open), 0, 0.075f * out, WHITE); glow(m, x, y, 0, 2.2f, 0xFFFFD98A, 0.4f * open * out);
        SWAY = 0.35f; lay(m, x, y, 0, 0, 0, 1, 0, 1, 0); float up = 0.35f + 1.25f * open; word(m, "REVEAL", x, y - up, 0, 0.115f * out, (t + 2) * 1.5f, t); SWAY = 0;
        for (int i = 0; i < 4; i++) { float a = look * (i % 2 * 2 - 1) + TAU * i / 4 + 0.7f, d = R * 0.8f, X = cos(a) * d, Z = sin(a) * d, k = open * out; for (int j = 0; j <= 6; j++) { float q = j / 6f, w = mix(0.08f, 1.0f, q), px = mix(x, X, q), py = mix(y, 0.05f, q), pz = mix(0, Z, q); for (int o = -1; o < 2; o++) m.node(px - sin(a) * w * o, py, pz + cos(a) * w * o, 0.5f, 0.5f, alpha(0xFFFFE9B0, near(m, px, py, pz) * k * (o == 0 ? mix(0.55f, 0.28f, q) : 0))); } m.net(SOFT, true, 3); pool(m, X, 0, Z, 1.1f * open, 0xFFFFE9B0, WHITE, 0.7f * k, t, i); for (int j = 0; j < 3; j++) { float q = frac(t / 20 + j / 3f + i * 0.2f); glow(m, X + 0.5f * cos(j * 2 + i), 1.3f * q, Z + 0.5f * sin(j * 2 + i), 0.18f, 0xFFFFD98A, k * sin(PI * q)); } }
    }
    /** SLEEP: the letters grow heavy, nod and sink one after another into a low mist. */
    private static void sleep(MagicMesh m, float t, float dur, float r) {
        float R = R(r), k = smooth((t + 2) / 8) * gone(t, dur, 12); whole(); SWAY = 1.0f; DROOP = 6 * smooth((t - 8) / (dur * 0.7f)); for (int i = 0; i < 4; i++) { float a = TAU * i / 4 + 0.4f + 0.004f * t; around(m, "SLEEP", a, R * 0.92f, 1.05f, 0.115f * k, -0.35f * smooth(t / dur), (t + 3) * 0.8f, t * 0.35f); } SWAY = DROOP = 0;
        for (int i = 0, c = m.some(26, 14); i < c; i++) { float a = TAU * i / c * 3 + t * 0.012f, d = Math.max(2.1f, R * (0.45f + 0.75f * rnd(i, 1))); mist(m, cos(a) * d, 0.25f + 0.2f * sin(t * 0.06f + i), sin(a) * d, 0.75f + 0.3f * rnd(i, 2), i % 3 == 0 ? 0xFFB9A4F0 : i % 3 == 1 ? 0xFF7E8CE0 : 0xFFD9D4FA, 0.65f * k, i, t); } for (int i = 0; i < 9; i++) { float q = frac(t / 50 + rnd(i, 3)), a = TAU * i / 9, d = Math.max(2.3f, R * (0.4f + 0.5f * rnd(i, 4))), z = 0.05f + 0.04f * q, x = cos(a) * d + 0.25f * sin(q * 9), w = sin(a) * d; lay(m, x, 0.7f + 2.4f * q, w, -sin(a), 0, cos(a), 0, 1, 0); letter(m, 'Z', x, 0.7f + 2.4f * q, w, z * k * sin(PI * q), 1.4f, 0, i); }
    }
    /** PETRIFY: the word itself turns to stone, letter by letter, and the ground round it with it. */
    private static void petrify(MagicMesh m, float t, float dur, float r) {
        float R = R(r), out = gone(t, dur, 10), g = clamp(t / (dur * 0.4f)); whole(); boolean own = own(m); for (int i = 0; i < 3; i++) { float a = TAU * i / 3 + 0.5f, x = cos(a) * R * 0.95f, z = sin(a) * R * 0.95f; lay(m, x, 0.75f, z, -sin(a), 0, cos(a), 0, 1, 0); for (int j = 0; j < 7; j++) { float q = clamp((t + 3) * 1.6f - j), s = smooth(g * 8 - j), u = (j - 3) * 6.1f * 0.125f; if (q <= 0) continue; ink(blend(WHITE, 0xFFE6E4EA, s), blend(0xFFA66CFF, 0xFF8C8A96, s), blend(0xFF4418A0, 0xFF4E4C58, s), blend(0xFF150830, 0xFF1E1C24, s)); letter(m, "PETRIFY".charAt(j), x + Ax * u, 0.62f - 0.12f * s - 1.2f * (1 - out), z + Az * u, 0.125f * (1 + 0.4f * (1 - q)), 1.7f + 0.8f * s, 0, j); if (s > 0 && s < 1) glow(m, x + Ax * u, 0.8f, z + Az * u, 0.6f, PALE, sin(PI * s)); } }
        for (int i = 0, c = m.some(26, 14); i < c; i++) { float a = i * 2.4f, d = Math.max(own ? 2.6f : 0.9f, R * 0.88f * (float) Math.sqrt((i + 0.5f) / c)), e = clamp((t - 4 - d * 2) / 6), s = (0.22f + 0.26f * rnd(i, 1)) * out; if (e > 0) block(m, KIT, cos(a) * d, s * (1.25f * ease(e) - 1) , sin(a) * d, s, a, 0.5f * rnd(i, 2) * e, STONE, STONE); }
        pool(m, 0, 0, 0, R * 1.1f * ease(t / 14), 0xFF6E6C78, ROCK, 0.85f * out, 0, 4); puffs(m, 0, 0, R, t - 3, 24, 16, 0.6f, 0xFFB8B6C0, 6, t);
    }
    /** COWER: the word hangs over them, huge and shaking, and horned shapes lean in between. */
    private static void cower(MagicMesh m, float t, float dur, float r) {
        float R = R(r), out = gone(t, dur, 10), g = ease(clamp((t + 1) / 9)); whole(); for (int i = 0; i < 3; i++) { float a = TAU * i / 3 + 0.35f; SWAY = 0.35f; around(m, "COWER", a, R, 2.55f + 0.04f * sin(t * 2.6f + i), 0.17f * g * out, -0.35f - 0.25f * smooth((t - 8) / 14), (t + 3) * 1.1f, t * 8); SWAY = 0; float b = a + PI / 3, up = ease(clamp((t - 3 - i * 2) / 10)) * out, lean = 0.10f + 0.16f * ease(clamp((t - 16) / 10)) + 0.03f * sin(t * 0.3f + i), x = cos(b) * R, z = sin(b) * R; if (up > 0.03f) { place(m, DREAD, x, -1.6f * (1 - up), z, sin(b), 0, -cos(b), -cos(b) * lean, 1, -sin(b) * lean, 0.052f, WHITE); for (int j = 0; j < 4; j++) mist(m, x + 0.6f * cos(j * 1.7f + t * 0.05f), 0.3f + 0.45f * j, z + 0.6f * sin(j * 1.7f + t * 0.05f), 0.55f - 0.06f * j, j % 2 == 0 ? 0xFF3A0A38 : 0xFF1A0820, 0.7f * up, j, t); } }
        pool(m, 0, 0, 0, R * 1.05f * g, NIGHT, 0xFFB01E6A, 0.7f * out, t, 9); for (int i = 0; i < 5; i++) { float q = frac(t / 22 + i / 5f), a = TAU * i / 5 + q; n = 0; for (int j = 0; j <= 10; j++) { float b = a + 1.1f * j / 10, d = mix(R * 1.1f, 2.2f, q); to(cos(b) * d, 0.12f + 0.12f * sin(j + t * 0.2f), sin(b) * d, 0.16f * sin(PI * clamp(0.05f + j / 11f))); } flow(m, 0xFF1A0820, 0xFFB01E6A, 0xFFFFA8D8, 0.8f * out * sin(PI * q), 0.8f * out * sin(PI * q), -t * 0.08f); }
    }
    /** BANISH: the word is blown out of the middle and takes everything with it. */
    private static void banish(MagicMesh m, float t, float dur, float r) {
        float R = Math.max(4.5f, Math.min(8, r * 1.15f)), f = clamp((t - 3) / (dur * 0.65f)), k = gone(t, dur, 10); whole(); for (int i = 0; i < 4; i++) { float a0 = TAU * i / 4 + 0.3f; for (int j = 0; j < 6; j++) { float g = ease(clamp(f * 1.35f - 0.05f * j)), a = a0 + 0.20f * (j - 2.5f) * (1 - 0.3f * g) + 0.55f * g, d = mix(2.7f, R * 1.15f, g), y = 0.75f + 1.1f * g * rnd(j, i) + 0.15f * sin(t * 0.5f + j), c = 0.087f * (1 + 0.5f * g) * (1 - smooth((g - 0.65f) / 0.35f)), w = g * 1.6f * (rnd(j, i + 5) - 0.5f); lay(m, cos(a) * d, y, sin(a) * d, -sin(a), w, cos(a), sin(a) * w, 1, -cos(a) * w); letter(m, "BANISH".charAt(Az * cos(a) - Ax * sin(a) > 0 ? j : 5 - j), cos(a) * d, y, sin(a) * d, c * clamp((t + 3) * 2 - j), 1.6f, 0.5f * g, j); } }
        for (int i = 0, c = m.some(12, 7); i < c; i++) { float g = clamp(f * 1.4f - 0.35f * rnd(i, 1)), a = TAU * i / c, h = 0.3f + 1.7f * rnd(i, 2); if (g <= 0 || g >= 1) continue; n = 0; for (int j = 0; j <= 12; j++) { float q = Math.max(0, g - 0.35f * (1 - j / 12f)), b = a + q * 1.3f, d = 2.0f + (R - 1.4f) * ease(q); to(cos(b) * d, h * (0.7f + 0.5f * q), sin(b) * d, 0.03f + 0.17f * j / 12f); } flow(m, DUSK, i % 3 == 0 ? PALE : VIOLET, WHITE, 0, k * sin(PI * clamp(g * 1.05f)), -t * 0.12f); }
        swell(m, 0, 0, 0, 1.2f + R * ease(f), 0.9f, 0.6f * (1 - f), DUSK, PALE, 0.85f * (1 - smooth((f - 0.6f) / 0.4f)) * smooth(t / 3), 5); puffs(m, 0, 0, R, t - 3, dur * 0.7f, 16, 0.6f, DUST, 7, t);
    }
    /** REVERSE: the word stands mirrored, turns over on itself and reads right; whoever wears it sees it come round at the edge of the view. */
    private static void reverse(MagicMesh m, float t, float dur, float r) {
        float k = smooth((t + 2) / 8) * gone(t, dur, 12); boolean own = own(m); whole(); float R = own ? 3.3f : 1.7f; for (int i = 0; i < 3; i++) { float a = TAU * i / 3 + t * 0.018f, q = frac(t / 60 + i / 3f), turn = PI * smooth((q - 0.4f) / 0.2f), x = cos(a) * R, z = sin(a) * R, y = own ? 0.55f : 1.0f; lay(m, x, y, z, -sin(a), 0, cos(a), 0, 1, 0); float ax = Ax, az = Az, dx = Dx, dz = Dz, c = own ? 0.078f : 0.066f; if (q < 0.5f) { ax = -ax; az = -az; } float co = cos(turn), si = sin(turn); for (int j = 0; j < 7; j++) { float u = (j - 3) * 6.1f * c; Ax = ax; Az = az; float f = Math.abs(co) < 0.08f ? 0.08f : Math.abs(co); letter(m, "REVERSE".charAt(j), x + ax * u * f + dx * u * si * 0.5f, y, z + az * u * f + dz * u * si * 0.5f, c * k * (0.55f + 0.45f * f), 1.6f, 0, j); } glow(m, x, y, z, 1.0f, PALE, k * si * 0.8f); }
        for (int s = 0; s < 2; s++) { float w = s * 2 - 1, h = own ? 0.25f : 0.5f + 0.9f * s; n = 0; for (int i = 0; i <= 18; i++) { float a = w * (t * 0.09f - 2.6f * (1 - i / 18f)) + s * PI; to(cos(a) * R * 0.92f, h + 0.15f * sin(a * 2), sin(a) * R * 0.92f, 0.02f + 0.11f * i / 18f); } flow(m, DUSK, s == 0 ? PALE : VIOLET, WHITE, 0, 0.9f * k, -t * 0.1f * w); } if (own) edges(m, 1.55f, t, DUSK, VIOLET, DUSK, PALE, WHITE, 0.5f * k, 4);
    }
    /** DRAIN: the letters are hauled in from all sides on long cords of light, and go out in the middle. */
    private static void drain(MagicMesh m, float t, float dur, float r) {
        float R = R(r) * 1.1f, k = smooth((t + 2) / 5) * gone(t, dur, 8), in = own(m) ? 2.2f : 0.5f; whole(); pool(m, 0, 0, 0, R * 0.6f, NIGHT, VIOLET, 0.6f * k, -t * 2, 5); for (int i = 0; i < 6; i++) { float a0 = TAU * i / 6; for (int j = 0; j < 5; j++) { float q = frac(t / 26 + 0.13f * (4 - j) * -1 + i * 0.31f + 1), d = mix(R, in, q * q), a = a0 + 1.5f * q, y = 0.35f + 0.85f * q; if (i % 2 == 0) { lay(m, cos(a) * d, y, sin(a) * d, -sin(a), 0, cos(a), 0, 1, 0); letter(m, "DRAIN".charAt(j), cos(a) * d, y, sin(a) * d, 0.085f * k * sin(PI * clamp(0.1f + q * 0.95f)), 1.6f, 0, j); } }
            n = 0; for (int j = 0; j <= 16; j++) { float q = j / 16f, d = mix(R, in, q * q), a = a0 + 1.5f * q; to(cos(a) * d, 0.2f + 0.95f * q + 0.08f * sin(j * 1.1f - t * 0.5f), sin(a) * d, 0.17f * sin(PI * clamp(0.05f + 0.9f * q))); } flow(m, DUSK, i % 2 == 0 ? VIOLET : PALE, WHITE, 0.7f * k, k, -t * 0.16f); } glow(m, 0, 1.1f, 0, 1.3f, VIOLET, 0.7f * k * (0.7f + 0.3f * sin(t * 0.6f)));
    }
    /** The word on the one it was spoken to: it is struck onto the body, and stays true for a moment. */
    private static void branded(MagicMesh m, int spell, float t, float dur, float p) {
        float s = Math.max(0.8f, Math.min(1.4f, p)), q = clamp((t + 1) / dur), hit = ease(q * 6), out = 1 - smooth((q - 0.72f) / 0.28f), ex = m.eye(0), ez = m.eye(2), l = 1 / Math.max(1e-3f, far(ex, 0, ez)); ex *= l; ez *= l; String w = WORDS[spell]; float c = Math.min(0.075f, 0.36f / w.length()) * s * (1 + 1.4f * (1 - hit)), f = 0.55f + 0.9f * (1 - hit), y = 0.2f; whole(); switch (spell) { case HALT -> SWAY = 0.6f * (1 - clamp(q * 3)); case SLEEP -> DROOP = 6 * smooth(q * 1.3f); case BANISH -> { y += 1.8f * smooth((q - 0.3f) / 0.6f); APART = 2 * smooth((q - 0.5f) / 0.5f); } case SLUDGE -> y -= 1.1f * smooth((q - 0.35f) / 0.6f); case PETRIFY -> f += 0.4f; default -> APART = 2.4f * smooth((q - 0.7f) / 0.3f); }
        lay(m, ex * f, y, ez * f, ez, 0, -ex, 0, 1, 0); word(m, w, ex * f, y, ez * f, c * out, 99, t * 5); glow(m, 0, 0.2f, 0, 1.4f * s, LOW, 1 - clamp(q * 4)); sparks(m, 0, 0.2f, 0, 0, 0.2f, 0, t - dur * 0.08f, dur * 0.6f, 18, 1.4f * s, 0.06f, HIGH, LOW, spell);
        switch (spell) { case SEAL -> { band(m, "SEAL ", 15, mix(1.6f, 0.72f, hit) * s, -0.35f, t * 0.05f, 0.05f * out, 99, 0, t); place(m, LOCK, ex * 0.75f, -0.85f, ez * 0.75f, ez, 0, -ex, 0, 1, 0, 0.026f * s * hit * out, WHITE); } case SWORDS -> { for (int i = 0; i < 3; i++) { float a = TAU * i / 3 + 0.6f, d = 1.9f - 1.0f * hit; sword(m, cos(a) * d, 1.6f - 0.4f * hit, sin(a) * d, -cos(a), -1.2f, -sin(a), a, 0.026f * out); } } case BANISH -> { for (int i = 0; i < 4; i++) { n = 0; for (int j = 0; j <= 12; j++) { float g = clamp(q * 1.6f - 0.6f * (1 - j / 12f)), a = i * TAU / 4 + g * 5; to(cos(a) * (0.9f - 0.3f * g), -0.9f + 2.9f * g, sin(a) * (0.9f - 0.3f * g), 0.03f + 0.12f * j / 12f); } flow(m, DUSK, i % 2 == 0 ? VIOLET : PALE, WHITE, 0, out, -t * 0.1f); } }
            case PETRIFY -> { for (int i = 0, k = m.some(12, 7); i < k; i++) { float a = i * 2.4f, h = clamp(q * 2.5f - 0.8f * i / k); if (h > 0) block(m, KIT, cos(a) * 0.45f, -0.85f + 1.5f * i / k, sin(a) * 0.45f, 0.24f * ease(h) * out, a, 0.2f, STONE, STONE); } } case SLEEP -> { for (int i = 0; i < 7; i++) mist(m, 0.7f * cos(i * 0.9f + t * 0.04f), 0.7f - 0.15f * i, 0.7f * sin(i * 0.9f + t * 0.04f), 0.42f, i % 2 == 0 ? 0xFFB9A4F0 : 0xFFD9D4FA, 0.8f * out * hit, i, t); } case SLUDGE -> { pool(m, 0, -0.95f, 0, 1.4f * hit, NIGHT, 0xFFB01E6A, 0.95f * out, t, 4); for (int i = 0; i < 5; i++) { float a = TAU * i / 5; n = 0; for (int j = 0; j <= 10; j++) { float g = j / 10f * hit; to(cos(a + g * 1.5f) * (0.95f - 0.4f * g), -0.95f + 1.3f * g, sin(a + g * 1.5f) * (0.95f - 0.4f * g), 0.17f * (1.05f - j / 10f)); } flow(m, NIGHT, 0xFF7A1650, 0xFFFFA8D8, out, out, -t * 0.08f); } }
            default -> { swell(m, 0, -0.95f, 0, 1.5f * s * hit, 0.4f, 0.25f, DUSK, PALE, 0.8f * out, 2); for (int i = 0; i < 4; i++) { float a = TAU * i / 4 + 0.78f; n = 0; for (int j = 0; j <= 6; j++) to(cos(a) * mix(1.5f, 0.55f, hit), -0.95f + 2.1f * j / 6, sin(a) * mix(1.5f, 0.55f, hit), 0.08f * sin(PI * clamp(0.1f + j / 7f))); flow(m, DUSK, VIOLET, WHITE, 0.9f * out, 0.9f * out, 0); } } }
    }
    /** The Word That Ends the World. 0-30 a sentence is read round the field; 30-96 a second stands above it and one great word is written in the sky; 100-130 it holds its breath; 130 END comes down on all sides; from 180 on it crumbles. */
    private static void end(MagicMesh m, float t, float dur, float r) {
        float after = t - 130, out = gone(t, dur, 34), tm = t < 100 ? t : t < 130 ? 100 : t - 30, R = r * 0.78f, f = clamp((after + 6) / 8), drop = f * f * f, e = after - 2; whole(); boolean far = m.detail() < 0.6f; ink(WHITE, 0xFFA66CFF, 0xFF4418A0, 0xFF150830);
        pool(m, 0, 0, 0, r * 0.95f * ease(t / 40), NIGHT, VIOLET, 0.75f * out, tm, 7); APART = e > 0 ? 3 * smooth(e / 22) : 0; if (e < 22) { band(m, "THE WORD THAT ENDS THE WORLD ", 29, R, r * 0.042f, 0.2f + tm * 0.006f, r * 0.0125f, (t + 1) * 1.05f, 0, tm); if (t > 30) band(m, "THE WORD THAT ENDS THE WORLD ", 29, R * 1.05f, r * 0.50f, -tm * 0.006f, r * 0.015f, (t - 30) * 1.0f, -0.35f, tm); }
        APART = 3 * smooth((t - dur + 40) / 36); if (t > 48) for (int i = 0; i < 3 && APART < 2.95f; i++) { float a = TAU * i / 3 + 0.42f, c = r * 0.036f * ease(clamp((t - 48) / 22)), y = mix(r * 0.32f, c * 3.0f, drop), x = cos(a) * r * 0.72f, z = sin(a) * r * 0.72f; SWAY = after < 0 && t > 100 ? 0.12f : 0; around(m, "END", a, r * 0.72f, y, c, -0.3f * (1 - drop), (t - 48) / 8, t * 5); if (after > -6 && after < 4) for (int j = -1; j < 2; j++) streak(m, x - sin(a) * j * 5 * c, y + r * 0.4f, y + c * 2, z + cos(a) * j * 5 * c, 0.5f, 0.9f); heaved(m, x, z, r * 0.26f, e, dur - 150, 6, 0.55f, i * 5); }
        SWAY = 0; if (after < -6) for (int i = 0; i < 6; i++) { float q = frac(tm / 34 + i / 6f), a0 = TAU * i / 6; n = 0; for (int j = 0; j <= 14; j++) { float g = clamp(q * 1.4f - 0.4f * (1 - j / 14f)), a = a0 + g * 1.6f, d = mix(R, r * 0.5f, g); to(cos(a) * d, 0.2f + r * 0.36f * g * g, sin(a) * d, 0.04f + 0.26f * j / 14f); } flow(m, DUSK, i % 2 == 0 ? VIOLET : PALE, WHITE, 0, smooth((t - 20) / 20) * sin(PI * q), -tm * 0.1f); }
        if (e <= 0) return; for (int i = 0; i < 3; i++) { float q = clamp((e - 7 * i) / 24); if (q > 0) swell(m, 0, 0, 0, r * ease(q * 1.2f), 1.6f, (2.4f - 0.6f * i) * (1 - q), DUSK, i == 1 ? VIOLET : PALE, 0.95f * (1 - smooth((q - 0.4f) / 0.6f)), i * 4); } puffs(m, 0, 0, r * 0.9f, e, 40, 18, 1.5f, DUST, 3, t); for (int i = 0; i < 3; i++) { float a = TAU * i / 3 + 0.42f; sparks(m, cos(a) * r * 0.72f, 1, sin(a) * r * 0.72f, 0, 0.7f, 0, e, 30, 12, r * 0.25f, 0.15f, WHITE, VIOLET, i * 5); } glow(m, 0, own(m) ? 4 : 1.5f, 0, 5, PALE, 1 - clamp(e / 6));
    }
}
