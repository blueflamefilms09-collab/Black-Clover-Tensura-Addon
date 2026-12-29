package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Water Magic after Noelle Silva. Water is heavy here: a dark firm body, bright bands that run on it, torn strokes with an inked edge where it breaks, drops that fall. Nothing fades: it falls, runs off or closes up. */
final class WaterSpells extends MagicArt {
    /** Noelle's forms, the Scale Mail and the serpent keep their place in the list, but are armour or an idea and are not drawn here. */
    private static final String[] PAGES = {"roar", "sea_dragons_nest", "valkyrie_dress", "waterball", "cradle", "sea_dragons_wrath", "tide_lance", "scale_mail", "torrent", "spirit_dive", "point_blank_roar", "mermaid_form", "sea_dragon_god_form", "black_dragon_form", "sea_dragon_god_vortex", "sea_dragon_god_tail", "holy_water_assassination_bullet", "cascade_destroyer", "aqua_curtain", "idea_serpent_bind", "aqua_javelin", "riptide_undertow", "riptide_dash", "tidal_geyser", "ultimate_water"};
    static final int KIT = picture("magic_kit_water"), OWN = picture("magic_own_water");
    static final int INK = 0xFF030A24, NAVY = 0xFF0A2560, DEEP = 0xFF0E459C, BLUE = 0xFF1C78D8, SKY = 0xFF46B4F0, PALE = 0xFFB4ECFF, FOAM = 0xFFF2FBFF;
    static final float TAU = 6.2832f, PI = 3.1416f;
    private static final PaintFigure LANCE = new PaintFigure("water_lance", KIT);
    private static final WaterHead DRAGON = new WaterHead("water_dragon_wet"), SMALL = new WaterHead("water_dragon_small");
    /** What every torn piece is multiplied with (white, or nearly black for the black dragon), the steps of a running crest, and which feathers the wings are made of. Set back after use. */
    private static int tint = 0xFFFFFFFF;
    /** In a worn form: how near to her own eyes a loose piece may come. */
    private static float clear;
    private static boolean close(MagicMesh m, float x, float y, float z) { return clear > 0 && len(m.eye(0) - x, (m.eye(1) - y) * 0.8f, m.eye(2) - z) < clear; }
    private static int[] crest;
    /** A line through the world, filled point by point, then drawn as a tube or a stroke. */
    private static final float[] X = new float[48], Y = new float[48], Z = new float[48], R = new float[48], P = new float[3], D = new float[3], SEE = new float[10];
    @Override String[] pages() { return PAGES; }

    /** Of the pages that send their hit by itself only the length tells the hit from the flight; those that cannot be told apart have no blow. */
    @Override float blow(int spell, float dur) { return switch (spell) { case 0 -> dur == 26 ? 1 : -1; case 8 -> 3; case 10 -> dur == 22 ? 3 : -1; case 14 -> dur - 15; case 15 -> 8; case 23 -> 2; case 24 -> dur > 62 ? dur - 1 : -1; default -> -1; }; }

    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) { switch (spell) { case 0 -> roar(m, t, dur, len, p); case 3 -> waterball(m, t, dur, len, p); case 5 -> wrath(m, t, dur, len, p); case 6 -> tide(m, t, dur, len, p); case 8 -> torrent(m, t, dur, len, p); case 10 -> pointBlank(m, t, dur, len, p); case 15 -> tail(m, t, dur, len, p); case 16 -> bullet(m, t, dur, len, p); case 17 -> cascade(m, t, dur, len, p); case 20 -> javelin(m, t, dur, len, p); case 21 -> undertow(m, t, dur, len, p); case 22 -> dash(m, t, dur, len, p); default -> { return false; } } return true; }
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) { switch (spell) { case 0 -> crash(m, 0, -1, 0, t, dur, 3.1f * p); case 3 -> rear(m, 0, -1, t, dur, p); case 5 -> splash(m, 0, -1, 0, t, dur, 2.6f * p); case 6 -> land(m, 0, -1, 0, t, dur, 2.4f * p); case 16 -> land(m, 0, -1, 0, t, dur, 2.6f * p); case 17 -> land(m, 0, -1, 0, t, dur, 1.7f * p); case 20 -> land(m, 0, -1, 0, t, dur, 4.4f * p); case 23 -> geyser(m, t, dur, p); case 24 -> deluge(m, t, dur, p); case 10 -> { if (t > 2.4f) crash(m, 0, -1, 0, t - 2.4f, dur - 2.4f, 2.1f * p); } default -> { return false; } } return true; }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) { switch (spell) { case 1 -> nest(m, t, dur, r); case 4 -> cradle(m, t, dur, r); case 14 -> vortex(m, t, dur, r); case 18 -> curtain(m, t, dur, r); case 24 -> calling(m, t, dur, r); default -> { return false; } } return true; }

    // ------------------------------------------------------------------ the water itself
    static float len(float x, float y, float z) { return (float) Math.sqrt(x * x + y * y + z * z); }
    private static void at(int i, float x, float y, float z, float r) { X[i] = x; Y[i] = y; Z[i] = z; R[i] = r; }
    /** Water as one body: a surface is laid down point by point (place, foam 0..1, where it lies in the running light), then drawn once as firm water, shaded by how it is seen, and once with the light that runs over it. */
    private static final float[] G = new float[2048 * 6];
    private static int laid;
    private static void lay(float x, float y, float z, float foam, float u, float v) { int o = laid * 6; if (o + 6 > G.length) return; G[o] = x; G[o + 1] = y; G[o + 2] = z; G[o + 3] = foam; G[o + 4] = u; G[o + 5] = v; laid++; }
    /** Seen straight on water is deep and dark, along its edge thin and bright; the sun stands on it as one wet white glint. */
    static int wet(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float foam) {
        float vx = m.eye(0) - x, vy = m.eye(1) - y, vz = m.eye(2) - z, l = Math.max(1e-4f, len(vx, vy, vz)); vx /= l; vy /= l; vz /= l; float d = nx * vx + ny * vy + nz * vz; if (d < 0) { d = -d; nx = -nx; ny = -ny; nz = -nz; }
        float hx = vx - 0.35f, hy = vy + 0.80f, hz = vz - 0.48f; l = Math.max(1e-4f, len(hx, hy, hz)); float g = Math.max(0, (nx * hx + ny * hy + nz * hz) / l), e = 1 - d; g *= g; g *= g; g *= g; g *= g; e *= e * (1.5f - 0.5f * e); boolean black = crest != null;
        int c = blend(black ? INK : 0xFF062968, black ? 0xFF0C1A44 : 0xFF166CC8, clamp(0.45f + 0.62f * ny)); c = blend(c, black ? 0xFF2C78FF : 0xFF7FE0FF, clamp(e * 0.88f)); c = blend(c, FOAM, clamp(foam)); return blend(c, 0xFFFFFFFF, clamp(g * 1.15f));
    }
    /** Where on the ball of water of the kit sheet a point lies that leans along n: deep where it faces you, light along its edge, veins of light in between that wander with {@code bend}; foam 0..1 moves it over to the foam beside the ball. Fills AU, AV. */
    static float AU, AV;
    static void look(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float foam, float bend) {
        float vx = m.eye(0) - x, vy = m.eye(1) - y, vz = m.eye(2) - z, l = Math.max(1e-4f, len(vx, vy, vz)); vx /= l; vy /= l; vz /= l; if (nx * vx + ny * vy + nz * vz < 0) { nx = -nx; ny = -ny; nz = -nz; }
        float h = Math.max(1e-3f, (float) Math.sqrt(vx * vx + vz * vz)), rx = vz / h, rz = -vx / h, a = nx * rx + nz * rz, b = nx * (-vx * vy / h) + ny * h + nz * (-vz * vy / h);
        a += 0.15f * sin(bend); b += 0.13f * sin(bend * 1.37f + 1.9f); l = len(a, b, 0); if (l > 0.96f) { a *= 0.96f / l; b *= 0.96f / l; }
        if (foam > 1) { bend = Math.abs(bend * 0.16f) % 2; AU = (709.5f + 33 * (foam - 1)) / 1024f; AV = (328 + 100 * (bend > 1 ? 2 - bend : bend)) / 512f; return; }
        foam = clamp(foam); AU = (656 + 50 * a * (1 - foam) + 85 * foam) / 1024f; AV = (378 - 50 * b * (1 - foam) + foam * 44 * sin(bend * 2.3f)) / 512f;
    }
    /** What water is multiplied with: white, or the night blue of the black dragon. */
    static int shade(float k) { return crest != null ? 0xFF000000 | (int) (48 * k) << 16 | (int) (76 * k) << 8 | (int) (178 * k) : 0xFF000000 | (int) (255 * k) << 16 | (int) (255 * k) << 8 | (int) (255 * k); }
    /** A tongue of water in the air along the first n points (root first), R = half its width, (sx, sy, sz) = the way its width lies: a hollow sheet that tears into fingers and drops. moment 0 just thrown, 1 tearing, 2 torn. */
    private static void tongue(MagicMesh m, int n, float sx, float sy, float sz, float cup, int moment, boolean turn, float light) {
        if (close(m, X[0], Y[0], Z[0]) || close(m, X[n / 2], Y[n / 2], Z[n / 2]) || close(m, X[n - 1], Y[n - 1], Z[n - 1])) return;
        for (int i = 0; i < n; i++) {
            int a = Math.max(0, i - 1), b = Math.min(n - 1, i + 1); float dx = X[b] - X[a], dy = Y[b] - Y[a], dz = Z[b] - Z[a], l = Math.max(1e-4f, len(dx, dy, dz)), ox = (sy * dz - sz * dy) / l, oy = (sz * dx - sx * dz) / l, oz = (sx * dy - sy * dx) / l;
            for (int j = -2; j <= 2; j++) { float c = j / 2f, w = c * R[i], q = cup * R[i] * (0.55f - c * c), u = turn ? 1 - (j + 2) / 4f : (j + 2) / 4f; m.node(X[i] + sx * w + ox * q, Y[i] + sy * w + oy * q, Z[i] + sz * w + oz * q, (746.5f + 93 * moment + 91 * u) / 1024f, (509.6f - 185 * i / (n - 1f)) / 512f, shade(light * (1 - 0.10f * (j + 2) * 0.5f))); }
        }
        m.net(KIT, false, 5);
    }
    /** The first n points the other way round. */
    private static void back(int n) { for (int i = 0, j = n - 1; i < j; i++, j--) { float x = X[i], y = Y[i], z = Z[i], r = R[i]; X[i] = X[j]; Y[i] = Y[j]; Z[i] = Z[j]; R[i] = R[j]; X[j] = x; Y[j] = y; Z[j] = z; R[j] = r; } }
    /** The breaking edge of a wave: rows of two points (foot, tip) have been laid; every {@code each} rows the band of torn foam starts anew. */
    private static void lip(MagicMesh m, int each) {
        int rows = laid / 2; for (int from = 0; from < rows - 1; from += each) { int to = Math.min(rows - 1, from + each); for (int i = from; i <= to; i++) for (int j = 0; j < 2; j++) { int o = (i * 2 + j) * 6; m.node(G[o], G[o + 1], G[o + 2], (604.5f + 139 * (i - from) / each) / 1024f, j == 0 ? 509.5f / 512 : 434.5f / 512, shade(1)); } m.net(KIT, false, 2); } laid = 0;
    }
    /** Layer 0 of a two layer drawing is laid down as water, whiter the lighter its colour; layer 1 is the light that runs on it. */
    private static void put(MagicMesh m, int o, float x, float y, float z, float u, float v, int argb) { if (o == 0) { lay(x, y, z, clamp(((argb >> 16 & 255) - 150) / 170f), 0, 0); } else m.node(x, y, z, u, v, argb); }
    /** Draws what was laid: rows of {@code across} points. shine = how strong the running light is (0 = none, saves half the faces). */
    private static void skin(MagicMesh m, int across, float shine, float left) {
        int rows = laid / across; if (rows < 2) { laid = 0; return; } boolean round = Math.abs(G[0] - G[(across - 1) * 6]) + Math.abs(G[1] - G[(across - 1) * 6 + 1]) + Math.abs(G[2] - G[(across - 1) * 6 + 2]) < 1e-3f;
        for (int o = 0; o < (shine > 0 ? 2 : 1); o++) {
            for (int j = 0; j < rows; j++) for (int i = 0; i < across; i++) {
                int q = (j * across + i) * 6, a = (j * across + (i > 0 ? i - 1 : round ? across - 2 : 0)) * 6, b = (j * across + (i < across - 1 ? i + 1 : round ? 1 : i)) * 6, c = (Math.max(0, j - 1) * across + i) * 6, d = (Math.min(rows - 1, j + 1) * across + i) * 6;
                float ax = G[b] - G[a], ay = G[b + 1] - G[a + 1], az = G[b + 2] - G[a + 2], bx = G[d] - G[c], by = G[d + 1] - G[c + 1], bz = G[d + 2] - G[c + 2], nx = ay * bz - az * by, ny = az * bx - ax * bz, nz = ax * by - ay * bx, l = len(nx, ny, nz); if (l < 1e-7f) { nx = 0; ny = 1; nz = 0; } else { nx /= l; ny /= l; nz /= l; }
                float x = G[q], y = G[q + 1], z = G[q + 2]; if (o == 0) { look(m, x, y, z, nx, ny, nz, G[q + 3], G[q + 5] * 34 + i * (G[q + 3] > 1 ? 0.5f : 0.9f)); m.node(x, y, z, AU, AV, alpha(shade(1), left)); continue; }
                float s = nx * (m.eye(0) - x) + ny * (m.eye(1) - y) + nz * (m.eye(2) - z) < 0 ? -0.02f : 0.02f; m.node(x + nx * s, y + ny * s, z + nz * s, G[q + 4], G[q + 5], alpha(crest != null ? 0xFF3C84FF : blend(PALE, FOAM, Math.min(1, G[q + 3])), shine * 0.8f * left));
            }
            m.net(o == 0 ? KIT : OWN, false, across);
        }
        laid = 0;
    }

    /** There and back over the first strip of the see-through sheet, so that no seam shows. */
    private static float fold(float x) { x = Math.abs(x) % 2; return 0.003f + 0.244f * (x > 1 ? 2 - x : x); }
    private static void rope(MagicMesh m, int n, int sides, float run, float repeat, float left, float shine) {
        float px = 0.05f, py = 1, pz = 0.04f, along = 0; laid = 0;
        for (int i = 0; i < n; i++) {
            int a = Math.max(0, i - 1), b = Math.min(n - 1, i + 1); float dx = X[b] - X[a], dy = Y[b] - Y[a], dz = Z[b] - Z[a], l = Math.max(1e-5f, len(dx, dy, dz)); dx /= l; dy /= l; dz /= l; if (i > 0) along += len(X[i] - X[i - 1], Y[i] - Y[i - 1], Z[i] - Z[i - 1]);
            float k = px * dx + py * dy + pz * dz; px -= k * dx; py -= k * dy; pz -= k * dz; l = Math.max(1e-5f, len(px, py, pz)); px /= l; py /= l; pz /= l; float qx = dy * pz - dz * py, qy = dz * px - dx * pz, qz = dx * py - dy * px;
            for (int s = 0; s <= sides; s++) { float g = TAU * (s % sides) / sides, c = cos(g), e = sin(g), w = R[i] * (1 + 0.13f * sin(along * 2.1f - run * 9 + g * 2) + 0.07f * sin(along * 4.7f - run * 14)); lay(X[i] + (px * c + qx * e) * w, Y[i] + (py * c + qy * e) * w, Z[i] + (pz * c + qz * e) * w, 0, fold(sides >= 8 ? s * 0.5f : s), along * repeat - run); }
        }
        skin(m, sides + 1, shine, left);
    }

    /** The dragon of Sea Dragon's Nest and the small one on the Valkyrie's hand stay the drawn ones the owner approved. */
    private static final PaintFigure INKED = new PaintFigure("water_dragon", KIT);
    private static final float[] TURN = {-0.75f, 0, 0.75f, 1.45f, 1.60f, 2.45f, PI, TAU - 2.45f, TAU - 1.60f, TAU - 1.45f, TAU - 0.75f}, RISE = {0, 0.50f, 0.50f, 0.86f, 0.86f, 1};
    private static final int[] STEP = {INK, INK, NAVY, PALE, DEEP, SKY, SKY, DEEP, PALE, NAVY}, BLADE = {NAVY, DEEP, BLUE, SKY, FOAM, FOAM};
    private static void inked(MagicMesh m, int n, float run, float high) {
        for (int o = 0; o < 3; o++) {                                             // the body, the light that runs on it, the fin
            float along = 0;
            for (int i = 0; i < n; i++) {
                int a = Math.max(0, i - 1), b = Math.min(n - 1, i + 1); float dx = X[b] - X[a], dy = Y[b] - Y[a], dz = Z[b] - Z[a], l = Math.max(1e-5f, len(dx, dy, dz)); dx /= l; dy /= l; dz /= l; if (i > 0) along += len(X[i] - X[i - 1], Y[i] - Y[i - 1], Z[i] - Z[i - 1]);
                float px = -dy * dx, py = 1 - dy * dy, pz = -dy * dz; l = Math.max(1e-3f, len(px, py, pz)); px /= l; py /= l; pz /= l; float qx = dy * pz - dz * py, qy = dz * px - dx * pz, qz = dx * py - dy * px, w = R[i];
                if (o == 0) for (int s = 0; s < 20; s++) { float g = TURN[(s + 1) / 2], c = cos(g) * w, e = sin(g) * w; m.node(X[i] + px * c + qx * e, Y[i] + py * c + qy * e, Z[i] + pz * c + qz * e, 0.4f, 0.4f, STEP[s / 2]); }
                else if (o == 1) for (int s = 0; s <= 8; s++) { float g = TAU * s / 8, c = cos(g) * w * 1.04f, e = sin(g) * w * 1.04f; m.node(X[i] + px * c + qx * e, Y[i] + py * c + qy * e, Z[i] + pz * c + qz * e, fold(s * 0.5f), along * 0.07f - run, alpha(SKY, 0.34f)); }
                else for (int j = 0; j < 6; j++) { float f = RISE[j], saw = 0.62f + 0.38f * sin(along * 1.7f / Math.max(0.3f, high)) + 0.16f * sin(along * 4.3f + 1), h = w * 0.75f + high * w * f * saw, back = 0.7f * f * high * w; m.node(X[i] + px * h - dx * back, Y[i] + py * h - dy * back, Z[i] + pz * h - dz * back, 0.4f, 0.4f, BLADE[j]); }
            }
            m.net(o == 1 ? OWN : MOON, false, o == 0 ? 20 : o == 1 ? 9 : 6);
        }
    }
    /** How much of a sea dragon's body burns to white water from the neck back, 0..1. */
    private static float burn = 1;
    /** A sea dragon's body along the first n points (tail first): one long swell of water, and a wave that stands on its back and breaks backwards. */
    private static void serpent(MagicMesh m, int n, float run, float high) {
        for (int o = 0; o < 2; o++) {
            float along = 0; laid = 0;
            for (int i = 0; i < n; i++) {
                int a = Math.max(0, i - 1), b = Math.min(n - 1, i + 1); float dx = X[b] - X[a], dy = Y[b] - Y[a], dz = Z[b] - Z[a], l = Math.max(1e-5f, len(dx, dy, dz)); dx /= l; dy /= l; dz /= l; if (i > 0) along += len(X[i] - X[i - 1], Y[i] - Y[i - 1], Z[i] - Z[i - 1]);
                float px = -dy * dx, py = 1 - dy * dy, pz = -dy * dz; l = Math.max(1e-3f, len(px, py, pz)); px /= l; py /= l; pz /= l; float qx = dy * pz - dz * py, qy = dz * px - dx * pz, qz = dx * py - dy * px, w = R[i], big = Math.max(0.3f, w);
                if (o == 0) for (int s = 0; s <= 10; s++) { float g = TAU * (s % 10) / 10, h = w * (1 + 0.10f * sin(along * 1.6f / big - run * 11 + g) + 0.06f * sin(along * 3.1f / big + g * 3 - run * 7)), c = cos(g) * h, e = sin(g) * h; float back = burn * smooth((1 - i / (n - 1f)) * 1.35f), band = clamp(0.5f + 1.5f * sin(along * 2.6f / (0.5f + big) + 2.3f * sin(g) - run * 16)); lay(X[i] + px * c + qx * e, Y[i] + py * c + qy * e, Z[i] + pz * c + qz * e, burn > 0 ? 1.001f + 0.99f * clamp(1.05f * back + (band - 0.58f) * 1.0f * smooth(back * 3)) : 0, fold(s * 0.4f), along * 0.05f - run); }
                else { float saw = 0.80f + 0.25f * sin(along * 1.7f / Math.max(0.3f, high) - run * 6) + 0.18f * sin(along * 4.3f + 1 - run * 9), h = high * w * saw * 1.5f, bow = 0.35f * w * sin(along * 0.9f - run * 5); lay(X[i] + px * w * 0.70f, Y[i] + py * w * 0.70f, Z[i] + pz * w * 0.70f, 0, 0, 0); lay(X[i] + px * (w * 0.7f + h) - dx * h * 0.55f + qx * bow, Y[i] + py * (w * 0.7f + h) - dy * h * 0.55f + qy * bow, Z[i] + pz * (w * 0.7f + h) - dz * h * 0.55f + qz * bow, 0, 0, 0); }
            }
            if (o == 0) skin(m, 11, 0.45f, 1); else lip(m, 5);
            if (o == 0 && burn > 0) for (int i = 0; i < n - 3; i += 2) { float k = 1 - i / (n - 1f); m.sprite(SOFT, true, X[i], Y[i], Z[i], R[i] * 2.1f, 0, alpha(0xFF66E6F2, 0.20f * k * burn)); }
        }
    }

    /** A strip through the first n points that turns to you, u and v taken from a part of a picture. */
    private static void strip(MagicMesh m, int tex, int n, float u0, float u1, float v0, float v1, int argb, float wide) {
        for (int i = 0; i < n; i++) {
            int a = Math.max(0, i - 1), b = Math.min(n - 1, i + 1); float dx = X[b] - X[a], dy = Y[b] - Y[a], dz = Z[b] - Z[a], vx = m.eye(0) - X[i], vy = m.eye(1) - Y[i], vz = m.eye(2) - Z[i], x = dy * vz - dz * vy, y = dz * vx - dx * vz, z = dx * vy - dy * vx, k = R[i] * wide / Math.max(1e-5f, len(x, y, z)), v = mix(v0, v1, i / (n - 1f));
            m.node(X[i] - x * k, Y[i] - y * k, Z[i] - z * k, u0, v, argb); m.node(X[i] + x * k, Y[i] + y * k, Z[i] + z * k, u1, v, argb);
        }
        m.net(tex, false, 2);
    }
    /** One torn stroke of water, head first (point 0): another drawing of it every second tick, as in a hand drawn film. */
    private static void lash(MagicMesh m, int n, int seed, float t) { if (close(m, X[0], Y[0], Z[0]) || close(m, X[n / 2], Y[n / 2], Z[n / 2])) return; int f = (seed + (int) (t / 2)) & 3; float u = f * 32 / 1024f; boolean turn = (seed & 1) == 0; strip(m, KIT, n, turn ? u : u + 0.0307f, turn ? u + 0.0307f : u, 344.4f / 512, 503.5f / 512, tint, 1); }
    /** A drop flying along v, blunt end first. */
    private static void drop(MagicMesh m, float x, float y, float z, float vx, float vy, float vz, float half, float long_, int k) {
        if (half < 0.012f || close(m, x, y, z)) return; float l = Math.max(1e-5f, len(vx, vy, vz)), u = (208 + 16 * (k % 6)) / 1024f; long_ *= half / l; at(0, x + vx * long_, y + vy * long_, z + vz * long_, half); at(1, x - vx * long_, y - vy * long_, z - vz * long_, half); strip(m, KIT, 2, u, u + 0.0135f, 400.2f / 512, 431.8f / 512, tint, 1);
    }
    private static void clump(MagicMesh m, float x, float y, float z, float half, float turn, int k) {
        if (half < 0.03f || close(m, x, y, z)) return; float u = (208 + 48 * (k % 3)) / 1024f, a = 0.0467f, c = cos(turn) * half, s = sin(turn) * half; m.facing(x, y, z, SEE);
        for (int j = -1; j <= 1; j += 2) for (int i = -1; i <= 1; i += 2) { float r = i * c - j * s, h = i * s + j * c; m.node(x + SEE[3] * r + SEE[6] * h, y + SEE[7] * h, z + SEE[5] * r + SEE[8] * h, i < 0 ? u : u + a, j < 0 ? 391.7f / 512 : 344.2f / 512, tint); }
        m.net(KIT, false, 2);
    }
    /** Breath of fine spray: grey blue, never a glow. */
    private static void mist(MagicMesh m, float x, float y, float z, float half, float turn, float a) { m.sprite(SMOKE, false, x, y, z, half, turn, alpha(0xFFC6E4F6, a)); }

    /** Water thrown up from a spot: every stroke is the way its drops have flown, so it rises, hangs and comes down. e = ticks since the throw. */
    private static void fountain(MagicMesh m, float x, float gy, float z, float e, float reach, float up, float dirX, float lean, int n, int salt) {
        for (int i = 0; i < n; i++) {
            float late = 1.6f * rnd(i, salt), a = TAU * (i + 0.7f * rnd(i, salt + 1)) / n, v = up * (0.40f + 0.60f * rnd(i, salt + 2)), air = 0.5f + 0.5f * rnd(i, salt + 3), g = 0.125f, o = reach * air / Math.max(6, 2 * v / g), vx = cos(a) * o + dirX * lean * o, vz = sin(a) * o, land = 2 * v / g, now = e - late, head = Math.min(now, land + 5), tail = Math.max(0, e - late - (4.5f + 4.5f * rnd(i, salt + 4))); float peak = v / g; if (head > peak) tail = Math.max(tail, now - mix(5, 2.6f, clamp((head - peak) / peak)));     // it falls in heavy lumps, and where it lands it bends onto the ground and runs off

            if (head <= 0.1f || tail >= head - 0.05f) continue;
            for (int q = 0; q <= 6; q++) { float k = mix(head, tail, q / 6f), far = Math.max(0, k - land) * reach * 0.07f; at(q, x + vx * k + cos(a) * (reach * 0.12f + far), Math.max(gy + 0.03f, gy + v * k - g * k * k / 2), z + vz * k + sin(a) * (reach * 0.12f + far), 0); }
            float long_ = 0; for (int q = 1; q <= 6; q++) long_ += len(X[q] - X[q - 1], Y[q] - Y[q - 1], Z[q] - Z[q - 1]); for (int q = 0; q <= 6; q++) R[q] = Math.min(reach * (0.09f + 0.15f * rnd(i, salt + 5)), long_ * 0.21f);
            if (head < peak + 1.5f || tail > land - 1.5f) { back(7); for (int q = 0; q <= 6; q++) R[q] *= 1.7f; tongue(m, 7, -sin(a), 0, cos(a), 0.45f, head < peak * 0.6f ? 0 : tail > 0.4f ? 2 : 1, i % 2 == 0, 1); continue; }
            float x0 = X[0], y0 = Y[0], z0 = Z[0], x1 = X[3], y1 = Y[3], z1 = Z[3], x2 = X[5], y2 = Y[5], z2 = Z[5], s = Math.min(0.30f, R[0]), w = v - g * head;      // coming down it is no stroke any more: a torn sheet or a few heavy round drops
            if (i % 3 == 0) clump(m, x1, y1, z1, s * 1.5f, PI + 0.5f * sin(i + e * 0.3f), i); else { drop(m, x0, y0, z0, vx, w, vz, s * 0.75f, 1.1f, i); drop(m, x1 + s * 0.6f, y1, z1, vx, w, vz, s * 0.50f, 1.1f, i + 1); drop(m, x2 - s * 0.5f, y2, z2 + s * 0.4f, vx, w, vz, s * 0.33f, 1.1f, i + 2); }
        }
    }
    /** Loose drops with weight; those that reach the ground leap up once more, small. */
    private static void rain(MagicMesh m, float x, float gy, float z, float e, float reach, float up, float dirX, int n, int salt, float half) {
        for (int i = 0; i < n; i++) {
            float k = e - 1.5f * rnd(i, salt), a = TAU * rnd(i, salt + 1), v = up * (0.4f + 0.75f * rnd(i, salt + 2)), g = 0.125f, o = reach * (0.3f + 0.9f * rnd(i, salt + 3)) / 20, end = 2 * v / g; if (k <= 0) continue; float s = half * (0.5f + 0.8f * rnd(i, salt + 4));
            if (k > end) { k -= end; v *= 0.22f; if (k > 2 * v / g) continue; x += 0; s *= 0.55f; o *= 0.9f; float bx = x + (cos(a) + dirX) * o * (end + k), bz = z + sin(a) * o * (end + k); drop(m, bx, gy + v * k - g * k * k / 2 + 0.04f, bz, cos(a) * o, v - g * k, sin(a) * o, s, 1.3f, i); continue; }
            drop(m, x + (cos(a) + dirX) * o * k, gy + v * k - g * k * k / 2, z + sin(a) * o * k, (cos(a) + dirX) * o, v - g * k, sin(a) * o, s, 1.5f + 1.2f * Math.abs(v - g * k), i);
        }
    }
    /** Cut through the running wave from its foot over the lip down its back (outward, up), and its flat steps of colour. */
    private static final float[] WAVE = {0.05f, 0, 0.02f, 0.45f, 0.30f, 0.92f, 0.20f, 1.06f, -0.15f, 1, -0.75f, 0.72f, -1.8f, 0.28f, -3.2f, 0};
    private static final int[] CREST = {INK, NAVY, SKY, FOAM, FOAM, SKY, BLUE, DEEP}, NIGHT = {INK, INK, 0xFF101A30, 0xFF1660F0, 0xFF9CE4FF, 0xFF0B1226, INK, INK};
    /** The flood that runs outward over the ground: a dark crest with torn foam on it, behind it a thin skin of water that breaks into holes and runs dry. k 0..1. */
    private static void surge(MagicMesh m, float x, float gy, float z, float from, float to, float k, float high, float t, int salt) {
        if (k <= 0 || k >= 1) return; int n = to < 3.4f ? m.some(18, 12) : m.some(28, 16); float run = mix(from, to, ease(k * 1.15f)), h = high * (1 - smooth(k * 1.25f)) * smooth(k * 9), dry = smooth((k - 0.45f) / 0.55f);
        for (int o = 0; o < 2; o++) { for (int i = 0; i <= n; i++) for (int j = 0; j <= 3; j++) { float a = TAU * (i % n) / n, f = j / 3f, w = 1 + 0.17f * cos(a) + 0.13f * sin(a * 3 + salt) + 0.09f * sin(a * 5 - salt * 2), q = mix(run * w * mix(0.05f, 0.75f, dry), run * w, f); m.node(x + cos(a) * q, gy + 0.02f + 0.01f * o, z + sin(a) * q, o == 0 ? 0.5f : j == 3 ? 0.735f : 0.755f + 0.24f * (j % 2), o == 0 ? 0.5f : i * 3f / n + t * 0.01f, alpha(crest != null ? o == 0 ? INK : 0xFF1C62E0 : o == 0 ? BLUE : SKY, (o == 0 ? (crest != null ? 0.80f : 0.42f) * smooth(f * 4) : j == 3 ? 0.45f : 0.85f) * (1 - dry) * smooth(k * 6))); }
            m.net(o == 0 ? SOFT : OWN, false, 4); }
        if (h > 0.05f) { laid = 0; for (int i = 0; i <= n; i++) { float a = TAU * (i % n) / n, w = 1 + 0.17f * cos(a) + 0.13f * sin(a * 3 + salt) + 0.09f * sin(a * 5 - salt * 2), H = h * Math.max(0.07f, 0.56f + 0.38f * sin(a * 2 + salt * 2) + 0.34f * sin(a * 3 - salt + t * 0.05f) + 0.26f * sin(a * 7 + t * 0.25f) + 0.14f * sin(a * 13 + salt) + 0.16f * cos(a)); for (int j = 0; j < WAVE.length; j += 2) { float q = run * w + WAVE[j] * H; lay(x + cos(a) * q, gy + 0.03f + WAVE[j + 1] * H, z + sin(a) * q, j == 6 ? 0.95f : j == 4 || j == 8 ? 0.45f : 0, fold(j * 0.15f), i * 4f / n + 0.05f * j - t * 0.02f); } } skin(m, WAVE.length / 2, high > 0.8f ? 0.45f : 0, 1);
            for (int i = 0; i <= n; i++) { float a = TAU * (i % n) / n, w = 1 + 0.17f * cos(a) + 0.13f * sin(a * 3 + salt) + 0.09f * sin(a * 5 - salt * 2), H = h * Math.max(0.07f, 0.56f + 0.38f * sin(a * 2 + salt * 2) + 0.34f * sin(a * 3 - salt + t * 0.05f) + 0.26f * sin(a * 7 + t * 0.25f) + 0.14f * sin(a * 13 + salt) + 0.16f * cos(a)), q = run * w; lay(x + cos(a) * (q + 0.05f * H), gy + 0.03f + H * 0.55f, z + sin(a) * (q + 0.05f * H), 0, 0, 0); lay(x + cos(a) * (q + 0.75f * H), gy + 0.03f + H * 1.75f, z + sin(a) * (q + 0.75f * H), 0, 0, 0); } lip(m, 4); }
    }

    // ------------------------------------------------------------------ Sea Dragon's Roar
    /** The place on the dragon's way that lies {@code lag} blocks behind its head: the head keeps to the crosshair, the body swings wider and wider. */
    private static float aside, shy;
    private static void way(float head, float lag, float t) {
        float s = Math.max(0.8f, head - lag), u = clamp((s - 0.8f) / Math.max(1, head - 0.8f)), bow = Math.min(3.0f, 0.34f * head);      // one wide bow to her left, from the ground at her side to the head, and a slow rise and fall in it
        P[0] = s; P[1] = -1.25f * (1 - u) * (1 - u) - 0.30f * sin(PI * u) + 0.38f * sin(TAU * u - 0.6f - t * 0.10f) * sin(PI * u); P[2] = -bow * sin(PI * (float) Math.pow(u, 0.8f)) - 0.45f * (1 - u) - aside * (1 - smooth(lag / 6));
        P[1] -= shy * u * (0.55f + 0.07f * head); P[2] -= shy * u * (1.5f + 0.13f * head);      // low and to the left, so that the crosshair stays free until the bite
    }

    /** Water is dragged together before her, a sea dragon breaks out of it, runs down the crosshair with its jaws opening and bites; then it is only water again, tons of it. The server's bolt flies 0.9 blocks a tick. */
    private static void roar(MagicMesh m, float t, float dur, float len, float p) {
        float hit = Math.min(dur, len / 0.9f), size = 0.050f * p * (1 + 0.85f * smooth((t - 4) / (hit - 6))), gy = -1.5f, gone = t - hit, born = ease((t - 1.5f) / 4);
        float q = clamp((t - 4) / (hit - 4)), look = 1.30f * smooth((t - 2) / 4) - 0.85f * smooth((t - hit + 8) / 5.5f), head = mix(3.6f, len - 25 * size * cos(look), 0.45f * q + 0.55f * q * q), back = 15 * p, tail = gone > 0 ? smooth(gone / 5) : 0; aside = 25 * size * sin(look); shy = (1 - smooth((t - hit + 5) / 4)) * (len(m.eye(0), m.eye(1), m.eye(2)) < 1.5f ? 1 : 0.15f);       // it comes in from the side, so that its jaws are seen, and the jaws keep to the crosshair
        way(3.6f, 0, t); gather(m, t, p, gy, P[0], P[1], P[2]);
        if (born > 0 && gone < 5.5f) {
            float long_ = Math.min(back, head - 0.9f) * (1 - tail); int n = gone > 0 || len < 5 ? 14 : m.some(26, 14);
            if (long_ > 0.4f) {
                for (int i = 0; i < n; i++) { float f = i / (n - 1f), lag = long_ * (1 - f); way(head, lag, t); at(i, P[0], P[1], P[2], size * 6.6f * born * (1 - tail) * (0.02f + 0.98f * smooth(f * 1.5f)) * (1 + 0.5f * (1 - f) * (1 - f))); }
                float tx = X[0], tz = Z[0], ax = X[2] - tx, az = Z[2] - tz, al = Math.max(0.01f, len(ax, 0, az)); serpent(m, n, t * 0.10f, 1.25f);
                for (int i = 0; i < 4 && gone < 1.8f; i++) { float g = 0.75f * (i - 1.5f) + 0.1f * sin(t * 0.5f + i), cx = (ax * cos(g) - az * sin(g)) / al, cz = (az * cos(g) + ax * sin(g)) / al, tall = p * (0.75f + 0.5f * rnd(i, 38)) * (1 + 0.12f * sin(t * 0.8f + i * 2)) * (1 - smooth(gone / 2)) * born; for (int j = 0; j <= 5; j++) { float f = j / 5f; at(j, tx + cx * (0.1f + 0.75f * f * f * tall) - ax / al * 0.25f, gy + tall * (f - 0.34f * f * f * f), tz + cz * (0.1f + 0.75f * f * f * tall) - az / al * 0.25f, p * 0.42f * (1 - 0.15f * f)); } tongue(m, 6, -cz, 0, cx, 0.35f, ((int) (t / 3) + i) % 2, i % 2 == 0, 1); }      // it is drawn up out of a breaking wave
            }
            float rear = smooth((t - hit + 8) / 4) * (1 - smooth((t - hit + 2.2f) / 2));      // it rears up, then the head comes down
            way(head, 0.5f, t); float bx = P[0], by = P[1], bz = P[2]; way(head, 0, t); float dx = P[0] - bx, dy = P[1] - by, dz = P[2] - bz;
            float open = gone < 0 ? 0.06f + 0.80f * smooth((t - hit + 9) / 5) + 0.05f * sin(t * 1.3f) : 0.86f * (1 - clamp(gone / 1.1f)), melt = clamp((gone - 0.3f) / 2.2f);
            DRAGON.pose(-0.10f * open - 0.42f * rear, open);
            DRAGON.draw(m, P[0], P[1] - 0.05f, P[2], size * born, PI / 2 - look, -(float) Math.atan2(dy, len(dx, 0, dz)), melt, t, -1);
            if (gone < 0.5f) shroud(m, t, head, p, size * born, clamp((t - 4) / 5));
        }
        for (int i = 0, n = m.some(26, 9); i < n; i++) {                          // drops shed along the way: they stay behind and fall
            float f = (i + rnd(i, 1)) / n, x = mix(2.6f, len - 1.5f, f), pass = 4 + (hit - 4) * (float) Math.pow(f, 0.62f), k = t - pass; if (k < 0 || k > 15) continue; float a = TAU * rnd(i, 2), v = 0.10f + 0.16f * rnd(i, 3), y = sin(a) * 0.9f + v * k - 0.03f * k * k; if (y < gy) continue;
            drop(m, x + 0.12f * k, y, cos(a) * (0.9f + 0.09f * k), 0.12f, v - 0.06f * k, cos(a) * 0.09f, 0.07f + 0.08f * rnd(i, 4), 1.8f, i);
        }
        wake(m, t, hit, len, p, gy);
    }

    /** A ball of water that wobbles. */
    private static void ball(MagicMesh m, float x, float y, float z, float r, float t) {
        if (r < 0.03f) return; laid = 0; for (int j = 0; j <= 7; j++) for (int i = 0; i <= 12; i++) { float a = TAU * (i % 12) / 12, b = PI * j / 7, c = cos(a) * sin(b), d = cos(b), e = sin(a) * sin(b), q = r * (1 + 0.13f * sin(c * 3 + t * 0.9f) + 0.11f * sin(d * 4 - t * 0.7f + e * 2)); lay(x + c * q, y + d * q, z + e * q, 0, fold(i * 0.33f), j * 0.06f - t * 0.03f); } skin(m, 13, 0.55f, 1);
    }
    private static void gather(MagicMesh m, float t, float p, float gy, float cx, float cy, float cz) {
        if (t > 6) return;
        for (int i = 0, n = m.some(9, 6); i < n; i++) {                           // ropes of water come up from the ground and out of the air, and wind into one ball
            float a = TAU * (i + 0.6f * rnd(i, 11)) / n, late = 1.2f * rnd(i, 12), k = (t - late + 1.2f) / 3.4f; if (k <= 0 || k >= 1.4f) continue; float turn = 1.5f * (0.6f + 0.6f * rnd(i, 13)), far = (2.6f + 1.5f * rnd(i, 14)) * p * 0.8f, fat = (0.13f + 0.09f * rnd(i, 16)) * p * 0.8f * (1 - smooth((k - 1) / 0.4f));
            for (int q = 0; q <= 9; q++) { float f = Math.min(1, k * k * 0.9f + 0.10f - 0.062f * q * (0.6f + k)); if (f < 0) f *= 0.35f; float r = far * (1 - f) * (1 - f) + 0.25f * f, g = a + turn * f; at(q, cx + mix(-1.7f + 1.2f * rnd(i, 15), 0, f), Math.max(gy + 0.05f, cy + sin(g) * r), cz + cos(g) * r, q == 9 || q == 0 ? 0 : fat * (1 - 0.72f * smooth(q / 6f) + (q == 7 ? 0.30f : q == 8 ? 0.34f : 0)) * (1 + 0.25f * sin(q * 1.7f + i - t))); }
            rope(m, 10, 6, t * 0.09f, 0.12f, 1, 0);
        }
        ball(m, cx, cy, cz, 0.62f * p * 0.8f * ease(t / 3) * (1 - smooth((t - 3.5f) / 2)), t);
        for (int i = 0, n = m.some(12, 6); i < n; i++) { float k = frac(t * 0.16f + rnd(i, 21)), a = TAU * rnd(i, 22), r = 3.4f * (1 - k * k) + 0.4f, on = 1 - smooth((t - 4) / 2); drop(m, cx - 0.2f - 1.4f * (1 - k), Math.max(gy, cy + sin(a) * r), cz + cos(a) * r, 0.25f, -sin(a), -cos(a), 0.10f * on * smooth(k * 4), 1.8f, i); }
    }

    /** The water it is made of streams off the head: long torn strokes from brow, cheeks and jaw, and white spray in its slipstream. */
    private static void shroud(MagicMesh m, float t, float head, float p, float size, float on) {
        for (int i = 0, n = m.some(7, 4); i < n; i++) {
            float a = TAU * (i + 0.5f * rnd(i, 31)) / n, k = frac(t * 0.11f + rnd(i, 32)), l = Math.min((1.6f + 1.4f * rnd(i, 33)) * p * 0.8f, head * 0.5f) * on, r0 = size * 9.5f;
            l *= 1.25f; for (int q = 0; q <= 5; q++) { float f = q / 5f, lag = 0.3f + 1.2f * k + l * f; way(head, lag, t); float r = r0 * (0.80f + 1.05f * f * (0.5f + rnd(i, 34))), g = a + 0.4f * f; at(q, P[0], P[1] + sin(g) * r, P[2] + cos(g) * r, size * (5.5f + 4 * rnd(i, 35)) * smooth(k * 5) * (1 - 0.6f * k)); }
            tongue(m, 6, 0, cos(a), -sin(a), 0.4f, k < 0.45f ? 1 : 2, i % 2 == 0, 1);
        }
        for (int i = 0, n = m.some(12, 5); i < n; i++) { float k = frac(t * 0.13f + i / (float) n), a = i * 2.4f; mist(m, head - 1 - 3 * k, sin(a) * (0.6f + k) - 0.4f, cos(a) * (0.6f + k) - aside * 0.7f, (0.5f + 0.9f * k) * p * 0.8f, i, 0.42f * on * (1 - k)); }
    }

    /** The ground under its way: water is torn up to both sides, a wet track stays and runs dry. */
    private static void wake(MagicMesh m, float t, float hit, float len, float p, float gy) {
        for (int i = 0, n = m.some(6, 4); i < n; i++) {
            float f = (i + 1.1f + 0.8f * (rnd(i, 41) - 0.5f)) / n, pass = 4 + (hit - 4) * (float) Math.pow(f, 0.62f), k = (t - pass) / 9; if (k <= 0 || k >= 1) continue; float side = i % 2 == 0 ? 1 : -1, fat = 0.35f + 0.6f * rnd(i, 43) * rnd(i, 43), x = mix(2.2f, len - 0.5f, f), w = 0.35f + 1.7f * ease(k), h = (0.55f + 0.5f * rnd(i, 42)) * p * 0.7f * sin(PI * Math.min(1, k * 1.1f));
            for (int q = 0; q <= 4; q++) { float g = q / 4f; at(q, x - 1.5f * g, gy + 0.04f + Math.max(0, h * (1 - g) * (1 - 0.3f * g)), side * (w - 0.8f * g * ease(k)), 0.26f * p * fat * (1 - 0.8f * k * k)); } lash(m, 5, i, t);
        }
        float front = clamp((t - 4) / (hit - 4)), dry = smooth((t - hit - 4) / 14); if (front <= 0 || dry >= 1) return;
        for (int i = 0; i <= 14; i++) for (int j = 0; j <= 2; j++) { float f = i / 14f, x = mix(2, mix(2, len, (float) Math.pow(front, 1.6f)), f), w = (0.7f + 0.3f * sin(i * 1.9f) + 0.15f * sin(i * 4.1f)) * p * 0.75f; m.node(x, gy + 0.025f, (j - 1) * w, 0.76f + 0.115f * j, x * 0.10f, alpha(BLUE, (j == 1 ? 0.80f : 0.38f) * (1 - dry) * smooth(f * 6))); }
        m.net(OWN, false, 3);
    }
    /** Water thrown up by a blow that came along +x: single torn sheets of every height, thrown further ahead than back, one after the other; they rise, tear, bend over and fall. e = ticks since the blow. */
    private static void burst(MagicMesh m, float x, float gy, float z, float e, float r, float force, float ahead, int n, int salt) {
        for (int i = 0; i < n; i++) {
            float a = TAU * (i + 0.85f * rnd(i, salt)) / n, fwd = cos(a), late = 2.6f * rnd(i, salt + 1), k = e - late; if (k <= 0) continue; boolean in = i % 3 == 0;
            float v = force * (in ? 0.72f + 0.42f * rnd(i, salt + 2) : 0.34f + 0.44f * rnd(i, salt + 2)) * (1 + 0.34f * fwd), air = 2 * v / 0.125f; if (k > air + 1) continue;
            float out = r * (in ? 0.014f + 0.022f * rnd(i, salt + 3) : 0.038f + 0.036f * rnd(i, salt + 3)) * (1 + 0.45f * fwd), wide = r * (0.24f + 0.24f * rnd(i, salt + 4)) * (0.45f + 0.55f * smooth(k / 4)) * (1 - 0.5f * smooth((k - air * 0.7f) / (air * 0.3f))), foot = r * (in ? 0.06f : 0.16f), twist = 0.5f * (rnd(i, salt + 5) - 0.5f), top = 0;
            for (int q = 0; q <= 6; q++) { float f = q / 6f, y = Math.max(0, v * (float) Math.pow(f, 0.8f) * k - 0.0625f * k * k * (0.75f + 0.25f * f)), d = foot + out * k * (0.22f + 0.60f * f + 0.075f * k * f * f), g = a + twist * f; top = Math.max(top, y); at(q, x + cos(g) * d + ahead * r * 0.046f * k * f, gy + 0.02f + y, z + sin(g) * d, wide * (0.90f + 0.75f * f * smooth(k / 7))); }
            if (top < 0.16f) continue; tongue(m, 7, -sin(a), 0, cos(a), 0.45f, k < 2.6f ? 0 : k < air * 0.70f ? 1 : 2, rnd(i, salt + 6) < 0.5f, 1);
        }
    }
    /** The bite: the dragon is water again, tons of it. It stands up as one thick crown, hangs, sags, comes down and runs off over the ground. */
    private static void crash(MagicMesh m, float x, float gy, float z, float e, float dur, float r) {
        float k = clamp(e / dur), up = sin(PI * clamp((e + 1) / 14)), wide = r * (0.20f + 0.26f * ease(e / 9));
        if (e < 13) {                                                             // the mass in the middle: a heavy hill of water that heaps up and sinks
            int n = m.some(16, 9); laid = 0; for (int j = 0; j <= 6; j++) for (int i = 0; i <= n; i++) { float a = TAU * (i % n) / n, f = j / 6f, lump = 1 + 0.26f * sin(a * 3 + e * 0.35f + f * 2) + 0.16f * sin(a * 5 - e * 0.5f) + 0.22f * cos(a), h = r * 0.36f * up * sin(f * 1.5708f) * (0.8f + 0.2f * lump), w = wide * lump * (float) Math.sqrt(Math.max(0, 1 - f * f)) * 1.1f; lay(x + cos(a) * w, gy + h, z + sin(a) * w, clamp(f * 1.2f - 0.6f), comb(i * 0.5f), f * 0.32f + e * 0.045f); }
            skin(m, n + 1, e > 2.5f ? 0.45f : 0, 1);
        }
        float force = (float) Math.sqrt(r / 3.1f); burst(m, x, gy, z, e, r, 0.86f * force, 1, m.some(r > 3 ? 21 : 11, r > 3 ? 10 : 8), 301);
        rain(m, x, gy, z, e - 2, r * 1.2f, 1.15f, 0.4f, m.some(46, 14), 71, 0.10f);
        surge(m, x, gy, z, r * 0.2f, r * 1.3f, k, r * 0.29f, e, 3); if (e > 13) surge(m, x, gy, z, r * 0.1f, r * 0.95f, clamp((e - 13) / (dur - 13)), r * 0.17f, e, 8);
        for (int i = 0, n = m.some(14, 6); i < n; i++) { float a = i * 2.4f, q = clamp((e - 0.5f - 3 * rnd(i, 91)) / 16); if (q <= 0 || q >= 1) continue; mist(m, x + cos(a) * r * 0.75f * ease(q), gy + 0.5f + r * 0.35f * rnd(i, 92) + 0.4f * q, z + sin(a) * r * 0.75f * ease(q), r * (0.22f + 0.30f * q), i, 1.0f * (1 - q * q) * smooth(q * 8)); }
    }

    /** A smaller hit: one jet, a few heavy drops, the wave round it. */
    private static void splash(MagicMesh m, float x, float gy, float z, float e, float dur, float r) {
        float k = clamp(e / dur), force = (float) Math.sqrt(r / 2.6f); burst(m, x, gy, z, e, r, 0.80f * force, 1, m.some(10, 6), 321); fountain(m, x, gy, z, e - 0.6f, r * 0.80f, 0.95f * force, 0.7f, 0.4f, m.some(6, 4), 201); rain(m, x, gy, z, e, r * 1.2f, 0.85f, 0.4f, m.some(16, 6), 211, 0.08f); surge(m, x, gy, z, r * 0.2f, Math.min(3.3f, r * 1.25f), k, r * 0.30f, e, 6);
        for (int i = 0, n = m.some(5, 3); i < n; i++) { float a = i * 2.4f, q = (e - 2 * rnd(i, 221)) / 10; if (q <= 0 || q >= 1) continue; float o = r * (0.2f + 0.7f * rnd(i, 222)) * ease(q); clump(m, x + cos(a) * o, gy + r * (0.15f + 1.7f * q * (1 - q)), z + sin(a) * o, r * 0.26f * sin(PI * (0.18f + 0.8f * q)), 0.5f * sin(a), i); }
    }

    /** A collar of torn water round something that comes up out of the ground. */
    private static void collar(MagicMesh m, float x, float gy, float z, float r, float high, float t, int salt) {
        if (high < 0.04f) return; int n = m.some(13, 9); for (int o = 0; o < 2; o++) { for (int i = 0; i <= n; i++) { float a = TAU * (i % n) / n, H = high * (0.70f + 0.34f * sin(a * 3 + salt + t * 0.3f) + 0.24f * sin(a * 7 - t * 0.45f)); for (int j = 0; j < WAVE.length; j += 2) { float q = Math.max(0.02f, r * (1 + 0.10f * sin(a * 2 + salt)) + WAVE[j] * H * 0.45f + 0.02f * o); put(m, o, x + cos(a) * q, gy + 0.03f + WAVE[j + 1] * H + 0.02f * o, z + sin(a) * q, o == 0 ? 0.4f : fold(j * 0.15f), o == 0 ? 0.4f : i * 3f / n + 0.05f * j - t * 0.03f, o == 0 ? CREST[j / 2] : alpha(SKY, 0.6f)); } } if (o == 0) skin(m, CREST.length, 0, 1); else m.net(OWN, false, CREST.length); }
        for (int i = 0, k = m.some(7, 4); i < k; i++) { float b = frac(t * 0.11f + rnd(i, salt)), a = TAU * (i + rnd(i, salt + 1)) / k, q = r + 0.7f * high * b; clump(m, x + cos(a) * q, gy + high * (0.5f + 2.2f * b * (1 - b)), z + sin(a) * q, high * 0.42f * sin(PI * (0.15f + 0.8f * b)), a + b, i); }
    }
    /** What is thrown comes from beside the right shoulder and keeps to the crosshair only further out, so that her view stays free. Fills P with how far it lies aside at x. */
    private static void beside(float x, float len) { float k = 1 - clamp((x - 0.5f) / Math.max(1, len - 1.5f)); k *= mix(1, k, 0.35f); P[1] = -0.62f * k; P[2] = 0.95f * k; }
    /** Out of the back of what was hit: long flat strokes that sink and break on the ground. */
    private static void pierced(MagicMesh m, float x, float gy, float b, float p) {
        if (b <= 0) return;
        for (int i = 0, k = m.some(32, 14); i < k; i++) {
            float late = 2.2f * rnd(i, 451), e = b - late, a = TAU * rnd(i, 452), v = 0.85f + 0.65f * rnd(i, 453), w = 0.10f + 0.22f * rnd(i, 454); if (e <= 0 || e > 9) continue;
            for (int q = 0; q <= 5; q++) { float k0 = Math.max(0, e - 0.65f * q), s = (1 - (float) Math.pow(0.80f, k0)) * 5; at(q, x + 0.3f + v * s, Math.max(gy + 0.05f, sin(a) * (0.25f + w * s * 1.4f) - 0.030f * k0 * k0), cos(a) * (0.25f + w * s * 1.4f), (0.12f + 0.20f * rnd(i, 455)) * p * (1 - e / 9)); } lash(m, 6, i, b); }
        for (int i = 0, k = m.some(18, 7); i < k; i++) { float e = b - 2 * rnd(i, 461), a = TAU * rnd(i, 462); if (e <= 0 || e > 13) continue; float s = (1 - (float) Math.pow(0.86f, e)) * 7 * (0.5f + 0.7f * rnd(i, 463)), y = sin(a) * 0.25f * s + 0.06f * e - 0.028f * e * e; if (y < gy) continue; if (i % 2 == 0) clump(m, x + s, y, cos(a) * 0.28f * s, 0.40f * p * sin(PI * clamp(0.2f + e / 14)), a + 0.2f * e, i); else drop(m, x + s, y, cos(a) * 0.28f * s, 0.4f, 0.06f - 0.056f * e, cos(a) * 0.1f, 0.10f * p, 1.6f, i); }
    }

    // ------------------------------------------------------------------ water one looks through: long strands that run
    /** There and back over the solid part of the streaked strip of the see-through sheet. */
    private static float comb(float x) { x = Math.abs(x) % 2; return 0.287f + 0.172f * (x > 1 ? 2 - x : x); }
    /** How far a wall with this level normal is seen from its edge: 0 = straight on (clear), 1 = along it (dense). */
    private static float edge(MagicMesh m, float x, float y, float z, float nx, float ny, float nz) { float dx = m.eye(0) - x, dy = m.eye(1) - y, dz = m.eye(2) - z, c = Math.abs(nx * dx + ny * dy + nz * dz) / Math.max(1e-4f, len(dx, dy, dz)); return (1 - c) * (1 - c); }
    /** Foam that runs out from a round line on the ground, white where the water lands, lace further out; and the spray that hangs over it. */
    private static void foot(MagicMesh m, float x, float gy, float z, float r, float wide, float t, float left, int salt) {
        if (left < 0.02f) return; int n = m.some(r < 1.5f ? 16 : 28, 12);
        for (int i = 0; i <= n; i++) for (int j = 0; j < 4; j++) { float a = TAU * (i % n) / n, q = r + wide * (j - 1) / 2f * (1 + 0.30f * sin(a * 3 + salt) + 0.22f * sin(a * 7 + t * 0.15f)); m.node(x + cos(a) * Math.max(0.02f, q), gy + 0.035f + (j == 1 ? 0.05f : 0), z + sin(a) * Math.max(0.02f, q), j == 0 ? 0.70f : j == 1 ? 0.53f : j == 2 ? 0.63f : 0.74f, i * 4f / n + 0.10f * j - t * 0.02f, alpha(j == 1 ? FOAM : SKY, (j == 0 || j == 3 ? 0 : 0.95f) * left)); }
        m.net(OWN, false, 4);
        for (int i = 0, k = m.some(r < 1.5f ? 5 : 14, 4); i < k; i++) { float b = frac(t * 0.045f + rnd(i, salt)), a = TAU * (i + rnd(i, salt + 1)) / k; mist(m, x + cos(a) * (r + 0.25f * wide * b), gy + 0.12f + 0.75f * b, z + sin(a) * (r + 0.25f * wide * b), 0.45f + 0.60f * b, i + b, 0.65f * sin(PI * b) * left); }
    }
    /** A round fall: water wells over a thin lip at the height high and falls in unbroken strands to foot (0 = ground). Clear where one looks straight through, dense along its outline. window 0..1 = how far it opens before the caster's own eyes (they look along +x). */
    private static void roundFall(MagicMesh m, float x, float gy, float z, float r, float high, float low, float t, float left, float window) {
        if (high - low < 0.03f || left < 0.02f) return; int n = m.some(36, 20);
        for (int o = 0; o < 3; o++) {
            for (int j = 0; j <= 7; j++) for (int i = 0; i <= n; i++) {
                int s = i % n; float a = TAU * s / n, f = Math.max(0, (j - 2) / 5f), d = (high - low) * f, wave = high * (0.022f * sin(a * 2 + t * 0.06f) + 0.008f * sin(a * 5 - t * 0.09f)) * (1 - f), q = r * (j == 0 ? 0.90f : j == 1 ? 0.965f : 1 + 0.05f * (float) Math.sqrt(f)) + 0.018f * o, y = high - d + wave + (j == 0 ? -0.05f : j == 1 ? 0.035f : 0);
                float c = cos(a), e = sin(a), px = x + c * q, pz = z + e * q, rim = edge(m, px, gy + y, pz, c, 0, e), see = 1 - window * smooth((c - 0.80f) * 6) * smooth(f * 5 - 0.2f);
                float k = o == 0 ? j < 3 ? 0.60f : 0.24f + 0.62f * rim : (j < 2 ? 0.55f : o == 1 ? 0.30f + 0.5f * rim : 0.30f + 0.4f * rim) * (o == 1 ? 1 : 0.6f + 0.4f * sin(a * 3 + 1));
                m.node(px, gy + y, pz, o == 0 ? 0.5f : comb(i * (o == 1 ? 0.5f : 1) + 0.13f * o), o == 0 ? 0.5f : 0.20f * (float) Math.sqrt(d + 0.02f) + i % 4 * 0.012f - t * (o == 1 ? 0.045f : 0.065f), alpha(o == 0 ? f > 0.9f ? BLUE : DEEP : j < (window > 0 ? 2 : 3) ? FOAM : f > 0.9f ? FOAM : o == 1 ? window > 0 && f < 0.3f ? BLUE : SKY : f < 0.3f && window <= 0 ? PALE : BLUE, clamp(k) * left * see));
            }
            m.net(o == 0 ? SOFT : OWN, false, n + 1);
        }
    }
    /** Two falls back to back: water wells up in the middle of a level line (along z, half as long as wide) and pours down both sides in a wide arc. */
    private static void pour(MagicMesh m, float x, float gy, float z, float wide, float reach, float high, float t, float left) {
        if (high < 0.05f || left < 0.02f) return; int n = m.some(10, 7);
        for (int o = 0; o < 3; o++) {
            for (int j = 0; j <= 8; j++) for (int i = 0; i <= n; i++) {
                float s = i * 2f / n - 1, k = j / 4f - 1, a = Math.abs(k), H = high * (1 + 0.03f * sin(s * 3 + t * 0.10f)) * (1 - 0.22f * s * s * s * s), y = H * (1 - k * k), side = Math.abs(s), w = wide * (1 + 0.10f * a * a + 0.03f * sin(k * 4 + s * 3));
                float ends = smooth((1 - side) * (o == 0 ? 7 : 4)), thick = o == 0 ? (0.52f + 0.25f * smooth((side - 0.72f) * 5) + 0.30f * (1 - smooth(a * 3))) * ends : (o == 1 ? 0.62f : 0.60f) * ends;
                m.node(x + (reach * k + 0.02f * o * (k < 0 ? -1 : 1)) * (1 - 0.15f * s * s), gy + 0.03f + y + 0.015f * o, z + s * w, o == 0 ? 0.5f : comb(i * (o == 1 ? 0.5f : 1) + 0.2f * o), o == 0 ? 0.5f : a * 0.24f + i % 3 * 0.012f - t * (o == 1 ? 0.045f : 0.065f), alpha(o == 0 ? side > 0.8f ? BLUE : a < 0.6f ? NAVY : DEEP : a < 0.15f ? FOAM : a > 0.93f ? PALE : o == 1 ? SKY : a < 0.4f ? PALE : BLUE, clamp(thick) * left));
            }
            m.net(o == 0 ? SOFT : OWN, false, n + 1);
        }
        for (int q = -1; q <= 1; q += 2) {                                        // where it lands: foam and hanging spray
            for (int i = 0; i <= n; i++) for (int j = 0; j < 4; j++) { float s = i * 2f / n - 1; m.node(x + q * (reach * (1 - 0.15f * s * s) + (j - 1) * 0.30f * (1 + 0.4f * sin(s * 6 + t * 0.2f))), gy + 0.04f + (j == 1 ? 0.07f : 0), z + s * wide * 1.12f, j == 0 ? 0.70f : j == 1 ? 0.53f : j == 2 ? 0.63f : 0.74f, i * 1.5f / n + 0.1f * j - t * 0.02f, alpha(j == 1 ? FOAM : SKY, (j == 0 || j == 3 ? 0 : 0.95f) * smooth((1 - Math.abs(s)) * 5) * left)); } m.net(OWN, false, 4);
            for (int i = 0, k = m.some(6, 3); i < k; i++) { float b = frac(t * 0.05f + rnd(i, 881 + q)), s = (i + 0.5f) * 2 / k - 1; mist(m, x + q * (reach + 0.3f * b), gy + 0.15f + 0.8f * b, z + s * wide, 0.55f + 0.65f * b, i + b, 0.75f * sin(PI * b) * left); } }
    }
    /** Water in flight along the first n points (point 0 = the front): firm (a dark body, bright over the first lead blocks) or a clear jacket (firm = false). The strands run back along it and wind round it (twist = turns a block). */
    private static void stream(MagicMesh m, int n, int sides, boolean firm, float twist, float lead, float t, float left) {
        for (int o = 0; o < 2; o++) {
            float along = 0;
            for (int i = 0; i < n; i++) {
                int a = Math.max(0, i - 1), b = Math.min(n - 1, i + 1); float dx = X[a] - X[b], dy = Y[a] - Y[b], dz = Z[a] - Z[b], l = Math.max(1e-5f, len(dx, dy, dz)); dx /= l; dy /= l; dz /= l; if (i > 0) along += len(X[i] - X[i - 1], Y[i] - Y[i - 1], Z[i] - Z[i - 1]);
                boolean steep = Math.abs(dy) > 0.8f; float ux = steep ? 1 - dx * dx : -dy * dx, uy = steep ? -dx * dy : 1 - dy * dy, uz = steep ? -dx * dz : -dy * dz; l = Math.max(1e-3f, len(ux, uy, uz)); ux /= l; uy /= l; uz /= l; float qx = dy * uz - dz * uy, qy = dz * ux - dx * uz, qz = dx * uy - dy * ux, f = i / (n - 1f), near = 1 - clamp(along / Math.max(0.01f, lead)), thin = left * (firm ? 1 : smooth((1 - f) * 4));
                for (int s = 0; s <= sides; s++) {
                    float g = TAU * (s % sides) / sides + TAU * twist * along - t * 0.25f, c = cos(g), e = sin(g), nx = ux * c + qx * e, ny = uy * c + qy * e, nz = uz * c + qz * e, w = R[i] * (1 + 0.05f * sin(g * 2 + along * 2 - t * 0.7f)) + 0.02f * o, x = X[i] + nx * w, y = Y[i] + ny * w, z = Z[i] + nz * w, rim = edge(m, x, y, z, nx, ny, nz);
                    int body = near > 0.55f ? FOAM : near > 0.25f ? PALE : near > 0 ? SKY : firm ? ny > 0.65f ? DEEP : ny > -0.2f ? NAVY : INK : BLUE;
                    m.node(x, y, z, o == 0 ? firm ? 0.4f : 0.5f : firm && near <= 0 ? fold(s * 0.33f + 0.1f) : comb(s * 0.5f), o == 0 ? firm ? 0.4f : 0.5f : along * (firm ? 0.22f : 0.13f) - t * 0.16f, o == 0 ? firm ? wet(m, x, y, z, nx, ny, nz, near * 0.8f) : alpha(body, (0.20f + 0.60f * rim) * thin) : alpha(near > 0.3f ? FOAM : firm ? SKY : s % 4 == 0 ? PALE : SKY, (firm ? near > 0.3f ? 0.8f : 0.62f : 0.62f) * thin));
                }
            }
            m.net(o == 1 ? OWN : firm ? MOON : SOFT, false, sides + 1);
        }
    }
    /** A ring of clear strands that stands up from the ground, radius q, height H, leaning outward. */
    private static void crown(MagicMesh m, float x, float gy, float z, float e, float q, float H) {
        if (H < 0.06f) return; float r = q * 1.4f; int n = m.some(r < 2 ? 9 : 14, 7);
        for (int i = 0; i < n; i++) {
            float a = TAU * (i + 0.8f * rnd(i, 311)) / n, h = H * (0.40f + 0.95f * rnd(i, 312)) * (1 + 0.28f * cos(a)), lean = (0.25f + 0.75f * rnd(i, 313)) * (1 + 0.4f * cos(a)), late = clamp((e + 0.8f - 1.6f * rnd(i, 314)) / 1.5f), wide = q * (0.34f + 0.26f * rnd(i, 315)); h *= late; if (h < 0.10f) continue;
            for (int k = 0; k <= 5; k++) { float f = k / 5f, d = q * (i % 3 == 0 ? 0.45f : 0.85f) + h * lean * f * f * (1 + 0.06f * e); at(k, x + cos(a) * d, gy + 0.02f + h * (float) Math.sin(f * (1.25f + 0.05f * e)), z + sin(a) * d, wide * (0.85f + 0.5f * f)); }
            tongue(m, 6, -sin(a), 0, cos(a), 0.45f, e < 2.2f ? 0 : e < 7.5f ? 1 : 2, rnd(i, 316) < 0.5f, 1);
        }
    }
    /** One cross-section (8 points: foot, hollow front, lip, crest, long back) of a clear breaking wave at x, z that runs along dx, dz; o = 0 body, 1 strands that run up the front, 2 foam on the lip. */
    private static boolean solid;
    private static void section(MagicMesh m, int o, float x, float gy, float z, float dx, float dz, float H, float u, float t, float left) {
        for (int j = 0; j < 8; j++) { float q = WAVE[j * 2] * H, y = WAVE[j * 2 + 1] * H, a = o == 0 ? j == 0 ? 0.35f : j < 5 ? 0.86f : j == 5 ? 0.70f : j == 6 ? 0.40f : 0 : o == 1 ? j == 7 ? 0 : j > 4 ? 0.45f : 0.75f : j == 3 ? 1 : j == 4 ? 0.8f : j == 2 || j == 5 ? 0.30f : 0;
            if (o == 0 && solid) lay(x + dx * q, gy + 0.03f + y, z + dz * q, j == 3 ? 0.5f : 0, 0, 0); else m.node(x + dx * (q + 0.02f * o), gy + 0.03f + y + 0.02f * o, z + dz * (q + 0.02f * o), o == 0 ? 0.5f : o == 1 ? u < 0 ? fold(j * 0.15f) : comb(u) : j == 3 ? 0.55f : j == 4 ? 0.64f : 0.72f, o == 0 ? 0.5f : o == 1 ? u < 0 ? -u * 0.45f + 0.06f * j - t * 0.012f : 0.10f * j + t * 0.05f : Math.abs(u) * 0.35f, alpha(o == 0 ? j < 2 ? NAVY : j < 3 ? DEEP : j < 5 ? BLUE : DEEP : o == 1 ? solid ? PALE : j < 2 ? BLUE : SKY : FOAM, a * left)); }
    }
    /** Water that lands: a clear crown of strands springs up in a ring, leans outward, tears at its rim and sinks; foam runs out on the ground, a wave after it, drops and spray over it. */
    private static void land(MagicMesh m, float x, float gy, float z, float e, float dur, float r) {
        if (e < 0) return; float up = sin(PI * clamp((e + 0.8f) / 11)), q = r * (0.25f + 0.50f * ease(e / 9)), H = r * 0.85f * up, dry = 1 - smooth((e - dur * 0.55f) / (dur * 0.4f));
        crown(m, x, gy, z, e, q, H);
        foot(m, x, gy, z, q * 0.95f, r * 0.75f, e, smooth(e) * dry, 891); if (r >= 2) surge(m, x, gy, z, r * 0.2f, r * 1.3f, clamp(e / dur), r * 0.20f, e, 4);
        for (int i = 0, k = m.some(r < 2 ? 12 : 26, 8); i < k; i++) { float b = e - 1.5f * rnd(i, 901), a = TAU * rnd(i, 902), v = 0.45f + 0.55f * rnd(i, 903), y = v * b - 0.0625f * b * b, d = q * 0.5f + r * 0.055f * b * (0.4f + rnd(i, 904)); if (b > 0 && y > 0) drop(m, x + cos(a) * d, gy + y, z + sin(a) * d, cos(a) * 0.1f, v - 0.125f * b, sin(a) * 0.1f, 0.035f + 0.045f * rnd(i, 905), 1.7f, i); }
    }

    // ------------------------------------------------------------------ Sea Dragon's Waterball
    /** The hit: the coiled dragon springs open, its head rears up out of the splash with torn jaws, and it falls as water. */
    private static void rear(MagicMesh m, float x, float gy, float e, float dur, float p) {
        splash(m, x, gy, 0, e, dur, 1.7f * p); fountain(m, x, gy, 0, e, 1.5f * p, 1.30f, 0, 0, m.some(9, 5), 291);
        float up = ease((e + 0.8f) / 3), down = clamp((e - 4.6f) / 3), size = 0.056f * p; if (down >= 1) return; int n = m.some(17, 11); float high = 5.0f * p * up;
        for (int i = 0; i < n; i++) { float f = i / (n - 1f), g = 2.2f + 6.6f * f, o = 1.15f * p * (1 - 0.75f * f) * (0.4f + 0.6f * up); at(i, x + cos(g) * o - 0.5f * f, gy + 0.05f + high * (float) Math.pow(f, 1.2f) * (1 - 0.75f * down * down), sin(g) * o, size * 6.6f * (0.15f + 0.85f * smooth(f * 3)) * (1 - down)); }
        serpent(m, n, e * 0.2f, 1.1f); DRAGON.pose(-0.25f, 0.95f * up); DRAGON.draw(m, X[n - 1], Y[n - 1] + 0.1f, Z[n - 1], size * (0.7f + 0.3f * up) * (1 - 0.92f * down), -PI / 2 - 0.65f, -0.30f * up + 0.9f * down, down, e, -1);
        if (down > 0) for (int i = 0; i < 12; i++) { float a = i * 2.4f, q = 0.6f * p * (0.3f + 0.9f * down) * (0.5f + rnd(i, 281)); clump(m, x + cos(a) * q, gy + high * (0.25f + 0.7f * rnd(i, 282)) * (1 - 0.9f * down * down), sin(a) * q, 0.46f * p * sin(PI * mix(0.2f, 0.95f, down)), a, i); }
    }
    /** A small sea dragon winds itself into a ball over her palm, rolls off along the crosshair and snaps at what it meets. */
    private static void waterball(MagicMesh m, float t, float dur, float len, float p) {
        if (dur > 25) { float hit = Math.min(15, 5.5f + len / 1.6f); if (t > hit) rear(m, len, -1.5f, t - hit, dur - hit, p); dur = hit + 1; }      // the page sends nothing when its ball arrives: one long cast brings its own hit
        float go = 4.5f, q = clamp((t - go) / (dur - go - 1)), x = mix(2.1f, len, q * (0.7f + 0.3f * q)), wind = ease((t + 0.5f) / 4.5f), big = 0.42f * p * (0.45f + 0.55f * wind) * (1 + 0.7f * q), gone = t - dur + 1, turn = t * 0.30f; beside(mix(0.5f, 0.5f + 0.75f * len, q), len); float y = P[1] + 0.04f * sin(t * 0.7f), z = P[2]; int n = m.some(30, 18);
        if (gone <= 0) {      // it lies coiled like a snake, two loops, tail below; the neck comes up on her side and the head looks over the coil: first aside, so that its face is seen, then where it flies
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), g = turn + TAU * 2.25f * (f - 1) * wind + 2.6f, neck = smooth((f - 0.80f) / 0.20f), o = big * (1.0f - 0.30f * f) * (1 - 0.35f * neck); at(i, x + cos(g) * o, y + big * (-0.75f + 1.15f * f + 0.55f * neck), z + sin(g) * o, big * 0.33f * (0.06f + 0.94f * smooth(f * 2.4f)) * (1 - 0.25f * neck)); }
            serpent(m, n, t * 0.1f, 0.9f); float look = mix(PI * 0.93f, PI / 2 + 0.30f, smooth((t - go) / 5)); DRAGON.pose(-0.05f, 0.12f + 0.75f * smooth((t - go) / 3)); DRAGON.draw(m, X[n - 1], Y[n - 1] + big * 0.10f, Z[n - 1], big * 0.034f * (0.3f + 0.7f * wind), look, 0.10f, 0, t, -1);
        }
        for (int i = 0, k = m.some(7, 4); i < k; i++) {                            // water dragged into it while it winds, streaming off it when it flies
            float a = TAU * i / k + t * 0.25f, run = frac(t * 0.16f + rnd(i, 231)), l = q > 0 ? Math.min(x - 1.9f, 1.8f * p) : 0.9f; for (int j = 0; j <= 5; j++) { float f = j / 5f, o = q > 0 ? big * (1.0f - 0.35f * f) : mix(big, 1.2f, clamp((1 - run) + 0.25f * f)), g = a + (q > 0 ? 0.8f : -1.6f) * f; at(j, x - (q > 0 ? 0.1f + l * f + 0.3f * run : 0) + (q > 0 ? 0 : cos(g) * o), y + (q > 0 ? sin(g) * o : -0.7f * big), z + (q > 0 ? cos(g) : sin(g)) * o, 0.075f * p * (q > 0 ? 1 - 0.4f * run : sin(PI * run)) * (gone > 0 ? 0 : 1)); } lash(m, 6, i, t);
        }
        for (int i = 0, k = m.some(16, 6); i < k; i++) { float f = (i + rnd(i, 241)) / k, at = go + (dur - go) * f, e = t - at; if (e < 0) continue; float dx = mix(2.4f, len, f); beside(mix(0.5f, 0.5f + 0.75f * len, f), len); float dy = P[1] + 0.1f + 0.06f * e - 0.05f * e * e; if (dy > -1.45f) drop(m, dx, dy, P[2] + (rnd(i, 242) - 0.5f) * 0.7f, 0.1f, 0.06f - 0.1f * e, 0, 0.045f + 0.04f * rnd(i, 243), 1.4f, i); }
    }

    // ------------------------------------------------------------------ Sea Dragon's Wrath
    /** One of the three dragons (the server sends three, fanned out): low and furious, jaws torn open from the start, it leaps in long bounds and tears the ground open beside it. The bolt flies 0.95 blocks a tick and goes through what it meets. */
    private static void wrath(MagicMesh m, float t, float dur, float len, float p) {
        float hit = Math.min(dur, len / 0.95f), q = clamp(t / hit), size = 0.050f * p * (0.45f + 0.55f * smooth(t / 11)), head = Math.max(2.2f, 0.95f * t - 24 * size), gone = t - hit + 1.5f; 
        if (gone > 1.5f) return; float sink = gone > 0 ? smooth(gone / 1.5f) : 0;
        int n = m.some(12, 9); float l = Math.min(13f * p, head - 1.2f) * (1 - sink);
        for (int i = 0; i < n; i++) { float f = i / (n - 1f), lag = l * (1 - f); bound(head, lag, p); at(i, P[0], P[1], P[2], size * 7.0f * (1 - sink) * (0.03f + 0.97f * smooth(f * 1.7f))); }
        if (l > 0.3f) { burn = 0.8f; serpent(m, n, t * 0.12f, 1.2f); burn = 1; }
        bound(head, 0.4f, p); float by = P[1]; bound(head, 0, p); float snap = 0.80f + 0.12f * sin(t * 1.9f);
        SMALL.pose(-0.22f, snap); SMALL.draw(m, P[0], P[1], P[2], size * (1 - sink), PI / 2 - 0.30f, -(float) Math.atan2(P[1] - by, 0.4f), 0, t, -1);
        for (int i = 0, k = m.some(8, 4); i < k; i++) {                            // the ground beside it is torn up
            float f = (i + 0.5f) / k, x = mix(2.5f, len - 1, f), e = (t - (x + 2) / 0.95f) / 8, side = i % 2 == 0 ? 1 : -1; if (e <= 0 || e >= 1) continue; clump(m, x, -1.45f + 0.75f * p * sin(PI * e), side * (0.4f + 0.9f * e), 0.42f * p * sin(PI * (0.15f + 0.8f * e)), side * 0.5f, i);
        }
        for (int i = 0, k = m.some(9, 4); i < k; i++) { float f = (i + rnd(i, 251)) / k, x = mix(2, len, f), e = t - (x + 1) / 0.95f; if (e < 0 || e > 12) continue; float y = 0.12f * e - 0.03f * e * e; if (y > -1.45f) drop(m, x + 0.15f * e, y, (rnd(i, 252) - 0.5f) * (0.6f + 0.12f * e), 0.15f, 0.12f - 0.06f * e, 0, 0.07f * p, 1.5f, i); }
    }
    /** Its way: long leaps, up out of the ground and down again; it starts low so that the view over it stays free. */
    private static void bound(float head, float lag, float p) { float s = Math.max(1.0f, head - lag), low = 1 - smooth((s - 5) / 10); P[0] = s; P[1] = -1.20f * low + 0.55f * p * sin(s * 0.55f) * (1 - low) - 0.1f; P[2] = 0.35f * sin(s * 0.8f) * (1 - low); }

    // ------------------------------------------------------------------ Sea Dragon's Nest
    /** Whirlpools on the glass: where (angle, height angle), how wide, which way they turn. */
    private static final float[] POOL = {0.55f, 0.62f, 0.27f, 1, 1.75f, 0.42f, 0.22f, -1, 2.75f, 0.70f, 0.29f, 1, 3.95f, 0.48f, 0.24f, 1, 5.05f, 0.74f, 0.25f, -1};
    /** Calm bands of current on the glass: where they start, height angle, length, slope, width. */
    private static final float[] BAND = {0.2f, 0.95f, 2.0f, -0.35f, 0.055f, 2.2f, 0.20f, 1.7f, 0.16f, 0.045f, 3.1f, 1.05f, 1.6f, 0.22f, 0.050f, 4.5f, 0.24f, 1.5f, 0.20f, 0.050f};
    /** For the film: something thrown at the nest (angle, height angle, tick it hits). The server only makes it vanish today. */
    static float[] prey;

    /** A ball of clear deep water, the mod's one dome in the colours of the sea: closes upwards behind a foaming lip, a ring of foam at its foot; as it goes it is one sheet of water that drops. gone = ticks since it lost its hold, below 0 while it stands. */
    private static void ball(MagicMesh m, float t, float r, float cy, float close, float heat, float gone, boolean in) {
        float foot = (float) Math.sqrt(r * r - cy * cy), on = gone < 0 ? 1 : 1 - clamp(gone / 5);
        float tear = clamp(gone / 7), rip = 1 - 0.80f * tear * tear; if (tear < 1) Dome.glass(m, cy, r, gone < 0 ? close : rip, heat, 1, 0xFF8CDCFF, in ? 0x2A1668C8 : 0x5A0E50B4, FOAM);
        if (close > 0.05f && close < 0.97f) { float g = mix((float) Math.acos(cy / r), PI, close), q = sin(Math.min(g, PI * close)) * r, y = cy - cos(PI * close) * r; if (y > 0) for (int i = 0, n = m.some(20, 9); i < n; i++) {      // the lip breaks: torn foam leans over it
            float a = TAU * (i + 0.8f * rnd(i, 111)) / n + t * 0.05f, h = r * (0.10f + 0.12f * rnd(i, 112)); for (int j = 0; j <= 4; j++) { float f = j / 4f, o = q * (1.01f - 0.16f * (1 - f) * smooth(close * 2 - 0.7f)) + h * 0.35f * (1 - f); at(j, cos(a - 0.30f * f) * o, Math.max(0.03f, y + h * (1 - f) * (1 - f) - 0.25f * h * f), sin(a - 0.30f * f) * o, h * 0.42f); } lash(m, 5, i, t); } }
        float shore = foot * smooth(t / 7);                                       // the ring of foam at the foot
        if (on > 0) { for (int i = 0; i <= 32; i++) for (int j = 0; j < 4; j++) { float a = TAU * (i % 32) / 32, w = 0.05f + 0.022f * sin(a * 5 + 1 + t * 0.03f) + 0.018f * sin(a * 9 - t * 0.05f); m.node(cos(a) * (shore + r * w * (j - 1.1f)), 0.03f + (j == 1 ? 0.03f * r * on : 0), sin(a) * (shore + r * w * (j - 1.1f)), j == 0 ? 0.62f : j == 1 ? 0.515f : j == 2 ? 0.60f : 0.74f, i * 6f / 32 - t * 0.006f, alpha(j == 3 ? SKY : FOAM, (j == 0 || j == 3 ? 0.55f : 1) * on)); } m.net(OWN, false, 4); }
        for (int i = 0, n = m.some(15, 7); i < n; i++) {                          // and there it churns a little: torn water runs along the glass and falls back
            float a0 = TAU * rnd(i, 121) + t * 0.03f, k = frac(t * 0.05f + rnd(i, 122)), h = on * sin(PI * k) * smooth((t - 4) / 6), l = 0.20f + 0.22f * rnd(i, 123); for (int q = 0; q <= 5; q++) { float f = q / 5f, a = a0 + l * (1 - f), o = foot * (1.02f + 0.07f * k * (1 - f)); at(q, cos(a) * o, 0.05f + r * 0.10f * h * (1 - f) * (1 - f), sin(a) * o, r * (0.026f + 0.022f * rnd(i, 124)) * h); } lash(m, 6, i, t);
        }
        if (gone > 0 && gone < 9) {                                               // it tears open at the crown: torn sheets and heavy drops run down the glass from the rim of the tear
            float g0 = mix((float) Math.acos(cy / r), PI, 1) * rip;
            for (int i = 0; i <= 40; i++) for (int j = 0; j < 4; j++) { float a = TAU * (i % 40) / 40, g = Math.max(0.7f, g0 + 0.07f * sin(a * 5 + gone * 0.5f) * tear - (0.13f + 0.09f * sin(a * 3 + 1) + 0.07f * sin(a * 8 + 2)) * smooth(gone / 2) * j), o = sin(g) * r * (1.012f + 0.05f * tear); m.node(cos(a) * o, Math.max(0.05f, cy - cos(g) * r), sin(a) * o, 0.512f + 0.078f * j, i * 5f / 40 + gone * 0.02f, alpha(j == 0 ? FOAM : j == 1 ? SKY : BLUE, j == 3 ? 0.5f : 1)); }
            m.net(OWN, false, 4);
            for (int i = 0, k = m.some(24, 10); i < k; i++) { float a = TAU * (i + 0.8f * rnd(i, 136)) / k, late = 5.5f * rnd(i, 137), e = gone - late; if (e <= 0) continue; float g = PI * (1 - 0.80f * late * late / 49), y = cy - cos(g) * r + 0.10f * e - 0.24f * e * e, o = Math.max(0.35f * r, sin(g) * r) + 0.16f * e; if (y > 0.1f) { if (i % 2 == 0) clump(m, cos(a) * o, y, sin(a) * o, r * (0.05f + 0.04f * rnd(i, 138)), PI * smooth(e / 5) + a, i); else drop(m, cos(a) * o, y, sin(a) * o, 0.1f * cos(a), 0.1f - 0.48f * e, 0.1f * sin(a), r * (0.018f + 0.016f * rnd(i, 138)), 1.15f, i); } }
            for (int i = 0, k = m.some(20, 8); i < k; i++) {                      // foam where its foot breaks on the ground
                float a = TAU * (i + 0.8f * rnd(i, 131)) / k, e = clamp((gone - 3.5f - 2 * rnd(i, 132)) / 6), o = r * (1.02f + 0.45f * ease(e)); if (e <= 0 || e >= 1) continue; clump(m, cos(a) * o, r * (0.04f + 0.09f * sin(PI * e)), sin(a) * o, r * 0.08f * sin(PI * (0.15f + 0.8f * e)), 0.4f * sin(i * 2), i);
            }
        }
    }
    /** A calm band of current on the glass. */
    private static void current(MagicMesh m, float t, float r, float cy, int i, float on, boolean in) {
        for (int q = 0; q <= 14; q++) { float f = q / 14f, a = BAND[i] - t * 0.008f + BAND[i + 2] * f, h = BAND[i + 1] + BAND[i + 3] * (f - 0.5f) + 0.05f * sin(f * 7 + i - t * 0.03f), w = BAND[i + 4] * r * sin(PI * mix(0.04f, 0.96f, f)) * on, d = r * 1.006f; if (in) h += 0.45f; float nx = cos(a) * cos(h), ny = sin(h), nz = sin(a) * cos(h), ux = -sin(h) * cos(a), uy = cos(h), uz = -sin(h) * sin(a);
            m.node(nx * d - ux * w, Math.max(0.05f, cy + ny * d - uy * w), nz * d - uz * w, 0.258f, f * 1.2f - t * 0.02f, alpha(SKY, in ? 0.22f : 0.55f)); m.node(nx * d + ux * w, Math.max(0.05f, cy + ny * d + uy * w), nz * d + uz * w, 0.492f, f * 1.2f - t * 0.02f, alpha(PALE, in ? 0.26f : 0.75f)); }
        m.net(OWN, false, 2);
    }
    /** One whirlpool, flat and round on the glass: broad bands turning into a dark heart, a white rim. */
    private static void pool(MagicMesh m, float t, float r, float cy, int i, float on, boolean in) {
        float a = POOL[i] - t * 0.005f, h = in ? 0.38f * POOL[i + 1] : POOL[i + 1], s = POOL[i + 3], gulp = prey != null && Math.abs(prey[0] - POOL[i]) < 0.01f ? smooth((t - prey[2] + 3) / 5) * (1 - smooth((t - prey[2] - 12) / 8)) : 0, w = POOL[i + 2] * r * on * (in ? 0.72f : 1) * (1 + 0.35f * gulp), nx = cos(a) * cos(h), ny = sin(h), nz = sin(a) * cos(h), tx = -sin(a), tz = cos(a), ux = -sin(h) * cos(a), uy = cos(h), uz = -sin(h) * sin(a);
        if (w < 0.03f || !in && nx * (m.eye(0) - nx * r) + ny * (m.eye(1) - cy - ny * r) + nz * (m.eye(2) - nz * r) < 0) return;
        float spin = t * (0.055f + 0.02f * rnd(i, 3)) + gulp * 1.5f;
        for (int k = 0; k <= 28; k++) for (int j = 0; j < 3; j++) { float g = TAU * (k % 28) / 28, o = w * j / 2f, x = cos(g) * o, y = sin(g) * o, d = r * (in ? 0.97f : 1.012f) - o * o / (2 * r) - (j == 0 ? r * 0.012f : 0), q = (g + spin) * s; m.node(nx * d + tx * x + ux * y, cy + ny * d + uy * y, nz * d + tz * x + uz * y, (427f + 74.5f * j / 2f * cos(q)) / 1024, (419f + 74.5f * j / 2f * sin(q)) / 512, 0xFFFFFFFF); }
        m.net(KIT, false, 3);
        if (prey == null || Math.abs(prey[0] - POOL[i]) > 0.01f) return; float k = t - prey[2], cx = nx * r, cyy = cy + ny * r, cz = nz * r;      // what is thrown at her sinks into it
        if (k > -9 && k < 0) { float o = -k * 0.95f; m.point(cx + nx * o, cyy + ny * o, cz + nz * o, 0.16f, INK); m.point(cx + nx * (o + 1.7f), cyy + ny * (o + 1.7f), cz + nz * (o + 1.7f), 0.02f, INK); m.ribbon(SOFT, false, 0, 0.5f); }
        else if (k >= 0 && k < 12) for (int j = 0; j < 8; j++) { float g = TAU * j / 8 + rnd(j, 5), o = w * (0.2f + 0.14f * k), v = r * 0.05f * k * (1 - k / 12) * (0.6f + rnd(j, 6)); at(0, cx + (tx * cos(g) + ux * sin(g)) * o + nx * v, cyy + uy * sin(g) * o + ny * v, cz + (tz * cos(g) + uz * sin(g)) * o + nz * v, 0.10f * (1 - k / 12)); at(1, cx + (tx * cos(g) + ux * sin(g)) * o * 0.8f, cyy + uy * sin(g) * o * 0.8f, cz + (tz * cos(g) + uz * sin(g)) * o * 0.8f, 0.10f * (1 - k / 12)); at(2, cx + (tx * cos(g) + ux * sin(g)) * o * 0.6f, cyy + uy * sin(g) * o * 0.6f, cz + (tz * cos(g) + uz * sin(g)) * o * 0.6f, 0.05f); lash(m, 3, j, t); }
    }

    /** Water runs in over the ground and closes over her as one clear ball; whirlpools turn on it, a sea dragon swims a wide slow ring round it; at the end the ball is one sheet of water, drops and floods outward. */
    private static void nest(MagicMesh m, float t, float dur, float r) {
        float end = dur - 17, gone = t - end, cy = r * 0.42f, close = ease((t - 3) / 14), on = smooth((t - 14) / 6) * (1 - clamp(gone / 2)), heat = prey == null ? 0 : smooth((t - prey[2]) / 1.5f) * (1 - smooth((t - prey[2] - 2) / 8));
        boolean in = len(m.eye(0), m.eye(1) - cy, m.eye(2)) < r;
        if (t < 12) for (int i = 0, n = m.some(16, 8); i < n; i++) {             // first the water is drawn in over the ground
            float a = TAU * (i + 0.7f * rnd(i, 101)) / n, k = (t - 1.5f * rnd(i, 102) + 1.2f) / 7; if (k <= 0 || k >= 1.5f) continue;
            for (int q = 0; q <= 7; q++) { float f = clamp(k - 0.075f * q), g = a + 1.3f * f, o = r * mix(1.75f, 0.92f, f); at(q, cos(g) * o, 0.10f, sin(g) * o, r * 0.07f * (1 - smooth((k - 1) / 0.5f))); } lash(m, 8, i, t);
        }
        if (on > 0.02f) { for (int i = 0; i < BAND.length; i += 5) current(m, t, r, cy, i, on, in); for (int i = 0; i < POOL.length; i += 4) pool(m, t, r, cy, i, on, in); }
        swimmer(m, t, r * 1.27f, r, smooth((t - 12) / 8), smooth(gone / 5f), in);
        ball(m, t, r, cy, close, heat, gone, in);
        if (gone > 5) { surge(m, 0, 0, 0, r * 1.2f, r * 1.85f, clamp((gone - 4.5f) / 12.5f), r * 0.22f, t, 5); rain(m, 0, 0.02f, 0, gone - 3, r * 1.5f, 0.35f, 0, m.some(24, 8), 141, 0.09f); }
    }
    /** The sea dragon that swims round the ball and guards her. */
    private static void swimmer(MagicMesh m, float t, float wide, float r, float on, float sunk, boolean in) {
        if (on < 0.03f || sunk >= 1) return; dive = r * (sunk * 0.42f + (in ? 0.17f : 0)); int n = sunk > 0 ? 14 : m.some(25, 16); float lead = -t * 0.040f, size = r * (in ? 0.0075f : 0.0125f);      // from inside only its back and fin cut through the foam, low under her view
       
        for (int i = 0; i < n; i++) { float f = i / (n - 1f); ring(lead + (1 - f) * 4.1f * on, t, wide, r); at(i, P[0], P[1], P[2], size * 7.4f * on * (0.03f + 0.97f * smooth(f * 1.9f))); }
        inked(m, n, t * 0.05f, 0.95f);
        ring(lead + 0.03f, t, wide, r); float x = P[0], y = P[1], z = P[2]; ring(lead - 0.05f, t, wide, r); float dx = P[0] - x, dy = P[1] - y, dz = P[2] - z, open = 0.22f + 0.16f * sin(t * 0.13f); PaintFigure.rest(); PaintFigure.bend(1, open, 0, 0);
        INKED.draw(m, x, y, z, size * on, (float) Math.atan2(dx, dz), -(float) Math.atan2(dy, len(dx, 0, dz)), -99, 99, 0.1f, 0xFFFFFFFF);
        for (int i = 0, k = m.some(9, 4); i < k; i++) { float c = frac(t * 0.045f + rnd(i, 143)), a = lead + 0.5f + 3.2f * rnd(i, 144); ring(a, t, wide, r); drop(m, P[0], P[1] - size * 6 - r * 0.25f * c * c, P[2], 0, -1, 0, 0.05f * on * smooth(c * 6), 1.8f, i); }      // water runs off it
    }
    /** Its way: one low ring that rises and sinks a little, under her line of sight. */
    private static float dive;
    private static void ring(float a, float t, float wide, float r) { P[0] = cos(a) * wide; P[1] = r * (0.105f + 0.030f * sin(a * 3 - t * 0.05f) + 0.02f * sin(a * 2 + 1)) - dive; P[2] = sin(a) * wide; }

    // ------------------------------------------------------------------ Sea Dragon's Cradle
    /** The same clear ball, small and close, held in a cradle: two great waves stand left and right of her with their lips curled over, and rock slowly from side to side; two white swells run round the glass. It goes where she goes. */
    private static void cradle(MagicMesh m, float t, float dur, float r) {
        float end = dur - 16, gone = t - end, cy = r * 0.46f, close = ease((t - 5) / 11), on = smooth((t - 3) / 8) * (1 - smooth(gone / 6)), rock = 0.16f * sin(t * 0.085f); boolean in = len(m.eye(0), m.eye(1) - cy, m.eye(2)) < r; int n = m.some(20, 12);
        if (on > 0.02f) for (int s = -1; s <= 1; s += 2) for (int o = 0; o < 2; o++) {      // the waves: high in the middle, running out thin before and behind her
            for (int i = 0; i <= n; i++) { float f = i / (float) n * 2 - 1, a = s * PI / 2 + f * 1.25f, H = r * 0.40f * on * Math.max(0, 1 - f * f) * (1 + s * rock * 1.6f + 0.13f * sin(f * 7 + t * 0.12f) + 0.07f * sin(f * 15 - t * 0.2f)), q0 = r * 1.16f; for (int j = 0; j < WAVE.length; j += 2) { float q = q0 - WAVE[j] * H * 0.55f + 0.02f * o; put(m, o, cos(a) * q, 0.03f + WAVE[j + 1] * H + 0.02f * o, sin(a) * q, o == 0 ? 0.4f : fold(j * 0.15f), o == 0 ? 0.4f : i * 2f / n + 0.05f * j - t * 0.014f, o == 0 ? CREST[j / 2] : alpha(SKY, 0.6f)); } }
            if (o == 0) skin(m, CREST.length, 0, 1); else m.net(OWN, false, CREST.length);
        }
        for (int i = 0, k = m.some(14, 6); i < k && on > 0.05f; i++) { float s = i % 2 == 0 ? 1 : -1, c = frac(t * 0.045f + rnd(i, 261)), f = (rnd(i, 262) - 0.5f) * 1.4f, a = s * PI / 2 + f * 1.25f, h = r * 0.42f * (1 - f * f) * on; at(0, cos(a - 0.10f) * r * (1.05f - 0.05f * c), h * (1.02f - 0.9f * c * c), sin(a - 0.10f) * r * (1.05f - 0.05f * c), r * 0.035f * sin(PI * c)); at(1, cos(a - 0.03f) * r * 1.10f, h * (1.06f - 0.6f * c * c), sin(a - 0.03f) * r * 1.10f, R[0]); at(2, cos(a + 0.05f) * r * 1.13f, h * (1.0f - 0.3f * c), sin(a + 0.05f) * r * 1.13f, R[0]); lash(m, 3, i, t); }      // the lip drips over
        float swell = smooth((t - 12) / 8) * (1 - clamp(gone / 2)); if (swell > 0.02f) for (int b = 0; b < 2; b++) {      // the white swells on the glass
            for (int i = 0; i <= 36; i++) { float a = TAU * (i % 36) / 36, h = (b == 0 ? in ? 0.20f : 0.30f : 0.86f) + (in ? 0.05f : 0.10f) * sin(a * 3 + t * 0.05f * (b == 0 ? 1 : -1)) + rock * 0.8f * sin(a), w = r * (0.075f + 0.030f * sin(a * 2 + t * 0.04f + b)) * swell, d = r * 1.008f; for (int j = 0; j < 3; j++) { float g = h + (j - 1) * w / r; m.node(cos(a) * cos(g) * d, cy + sin(g) * d, sin(a) * cos(g) * d, j == 2 ? 0.53f : j == 1 ? 0.62f : 0.735f, i * 6f / 36 - t * 0.012f * (b == 0 ? 1 : -1), alpha(j == 2 ? FOAM : SKY, (j == 0 ? 0.45f : 0.95f) * (in ? 0.62f : 1))); } }
            m.net(OWN, false, 3);
        }
        for (int i = 0, k = m.some(10, 5); i < k && swell > 0.1f; i++) { float c = frac(t * 0.018f + rnd(i, 271)), a = TAU * rnd(i, 272) + t * 0.01f, o = r * (0.35f + 0.45f * rnd(i, 273)); drop(m, cos(a) * o, 0.2f + 1.9f * c, sin(a) * o, 0, 1, 0, 0.045f * sin(PI * c) * swell, 1.5f, i); }      // healing drops rise off the ground
        ball(m, t, r, cy, close, 0, gone, in);
        if (gone > 5) surge(m, 0, 0, 0, r * 1.05f, r * 1.6f, clamp((gone - 4.5f) / 11.5f), r * 0.16f, t, 5);
    }

    // ------------------------------------------------------------------ Valkyrie Tide Lance
    /** She throws the lance; it bores through the air in a narrow, clear jacket of water that winds round it, and the bore stands behind it from her shoulder to the target until it closes up and drops. */
    private static void tide(MagicMesh m, float t, float dur, float len, float p) {
        float hit = len / 2.4f, head = Math.min(len + 1, 2.4f + 2.4f * t), gone = t - hit; boolean in = len(m.eye(0), m.eye(1), m.eye(2)) < 1.5f; float size = (in ? 0.046f : 0.060f) * p, from = in ? 4.2f : 1.0f, back = Math.max(in ? 2.0f : 0.4f, head - 60 * size);
        if (gone < 0.8f) { beside(back, len); float y = P[1], z = P[2]; beside(head, len); float far = Math.max(1, head - back), k = in ? smooth((t + 0.3f) / 1.3f) : 1; PaintFigure.rest(); PaintFigure.bend(0, 0, 0, 0.4f - t * 1.4f); LANCE.draw(m, back, y, z, size * (0.5f + 0.5f * k), PI / 2 + (float) Math.atan2(z - P[2], far), -(float) Math.atan2(P[1] - y, far), -99, 99, 0.1f, 0xFFFFFFFF); }
        float tip = Math.min(len, head - 62 * size), slim = in ? 0.62f : 0.8f; int n = m.some(26, 15);
        if (tip > from + 0.4f && gone < 9) {                                     // the bore: tight at the point, open round the shaft, behind it an even pipe that draws together to a thread
            for (int o = 0; o < 2; o++) { for (int i = 0; i < n; i++) { float f = i / (n - 1f), x = mix(tip, from, f), age = Math.max(0, t - (x - 2.4f) / 2.4f), shut = smooth((age - 5) / 7), w = p * slim * (0.07f + 0.27f * smooth((tip - x) / 2.6f)) * (1 - 0.93f * shut); beside(x, len); at(i, x, P[1] - 0.45f * shut * shut, P[2], w * (o == 0 ? 1 : 0.72f)); } stream(m, n, o == 0 ? 12 : 6, false, o == 0 ? 0.16f : -0.10f, o == 0 ? 0.5f : 0, t, (o == 0 ? 0.75f : 0.35f) * (1 - smooth((gone - 5) / 4))); }
        }
        for (int i = 0, k = m.some(18, 8); i < k; i++) {                         // where it has closed up it falls as drops
            float x = mix(from + 0.8f, len - 0.6f, (i + rnd(i, 311)) / k), e = t - (x - 2.4f) / 2.4f - 7 - 2 * rnd(i, 312); if (e <= 0 || e > 9) continue; beside(x, len); float y = P[1] - 0.3f - 0.05f * e * e; if (y > -1.45f) drop(m, x, y, P[2] + 0.15f * (rnd(i, 313) - 0.5f), 0.02f, -0.1f * e, 0, 0.075f * p, 1.8f, i); }
    }

    /** The river's crest is seen from behind: a dark back under the foam. */
    private static final int[] RIVER = {INK, NAVY, SKY, FOAM, FOAM, BLUE, NAVY, INK};
    // ------------------------------------------------------------------ Sea Dragon's Torrent
    /** A river breaks loose before her feet: three walls of water, one behind the other, run out nine blocks in a wide fan and break; behind them the ground is running water. */
    private static void torrent(MagicMesh m, float t, float dur, float len, float p) {
        float gy = -1.5f, half = 0.98f, dry = smooth((t - 13) / 13); int n = m.some(20, 11); boolean in = len(m.eye(0), m.eye(1), m.eye(2)) < 1.5f;
        for (int i = 0; i <= 9; i++) for (int j = 0; j <= 12; j++) { float f = i / 9f, g = (j / 6f - 1) * half, reach = Math.min(len * 1.05f, 1.0f + 1.0f * t), q = mix(0.7f + (len * 0.8f) * dry, reach, f); m.node(cos(g) * q, gy + 0.05f + 0.05f * sin(q * 2 - t), sin(g) * q, 0.758f + 0.236f * Math.abs(j / 6f - 1), q * 0.13f - t * 0.075f, alpha(j == 0 || j == 12 ? FOAM : f > 0.8f ? SKY : BLUE, (1 - dry) * smooth(t / 2) * smooth(f * 7))); } m.net(OWN, false, 13);
        for (int i = 0; i <= 5; i++) for (int j = 0; j <= 8; j++) { float f = i / 5f, g = (j / 4f - 1) * half * 0.97f, reach = Math.min(len, 1.0f + 1.0f * t), q = mix(0.6f + (len * 0.8f) * dry, reach, f); m.node(cos(g) * q, gy + 0.03f, sin(g) * q, 0.5f, 0.5f, alpha(DEEP, 0.72f * (1 - dry) * smooth(t / 2) * smooth(f * 5) * (j == 0 || j == 8 ? 0 : 1))); } m.net(SOFT, false, 9);
        for (int c = 0; c < 3; c++) {
            float e = t - c * 3.2f; if (e <= 0) continue; float far = len * (1 - 0.24f * c), run = mix(0.9f, far, clamp(e / 9.5f)), H = p * (c == 0 ? 1.45f : c == 1 ? 1.0f : 0.7f) * smooth((e + 0.6f) / 3) * (1 - smooth((e - 8.5f) / 7)); if (H < 0.05f) continue;
            for (int o = 0; o < 3; o++) { for (int i = 0; i <= n; i++) { float f = i / (float) n * 2 - 1, g = f * half * (1 - 0.06f * c), side = 1 - 0.85f * f * f * f * f * f * f, h = H * side * (0.88f + 0.09f * sin(f * 5 + c * 2 + t * 0.2f) + 0.07f * sin(f * 11 - t * 0.35f + c)), w = run * (1 + 0.05f * sin(f * 5 + c * 3) - 0.10f * f * f); for (int j = 0; j < WAVE.length; j += 2) { float q = Math.max(0.5f, w + WAVE[j] * h + 0.02f * o); put(m, o, cos(g) * q, gy + 0.03f + WAVE[j + 1] * h + 0.02f * o, sin(g) * q, o == 0 ? 0.4f : o == 1 ? fold(j * 0.15f) : 0.53f + 0.05f * Math.abs(j - 6) / 2, o == 0 ? 0.4f : f * 1.4f + 0.05f * j - t * 0.02f, o == 0 ? RIVER[j / 2] : o == 1 ? alpha(PALE, 0.42f) : alpha(FOAM, j == 6 ? 0.90f : j == 8 ? 0.35f : 0)); } }
                if (o == 0) skin(m, CREST.length, 0, 1); else m.net(OWN, false, CREST.length); }
            for (int i = 0; i <= n; i++) { float f = i / (float) n * 2 - 1, g = f * half * (1 - 0.06f * c), side = 1 - 0.85f * f * f * f * f * f * f, h = H * side * (0.88f + 0.09f * sin(f * 5 + c * 2 + t * 0.2f) + 0.07f * sin(f * 11 - t * 0.35f + c)), q = run * (1 + 0.05f * sin(f * 5 + c * 3) - 0.10f * f * f); lay(cos(g) * (q + 0.02f * h), gy + 0.85f * h, sin(g) * (q + 0.02f * h), 0, 0, 0); lay(cos(g) * (q + 0.55f * h), gy + h * (1.30f + 0.12f * sin(i * 2.3f + t * 0.4f)), sin(g) * (q + 0.55f * h), 0, 0, 0); } lip(m, 4);
            for (int i = 0, k = m.some(c == 0 ? 20 : 10, 6); i < k; i++) {        // the crest is torn forward
                float f = (i + rnd(i, 361 + c)) / k * 2 - 1, g = f * half, beat = frac(e * 0.12f + rnd(i, 364)), l = H * (0.8f + 1.1f * rnd(i, 365)) * sin(PI * beat), h = H * (1 - Math.abs(f * f * f) * 0.85f); if (l < 0.12f) continue; if (in || i % 2 == 0) { float up = gy + h * (0.95f + 0.30f * sin(PI * beat)), d = run + 0.5f * l; drop(m, cos(g) * d, up + 0.1f, sin(g) * d, 0.2f, 0.12f - 0.3f * beat, g * 0.2f, l * 0.09f, 1.6f, i); drop(m, cos(g + 0.03f) * d, up - 0.12f, sin(g + 0.03f) * d, 0.2f, 0.05f - 0.3f * beat, g * 0.2f, l * 0.06f, 1.6f, i + 1); if (i % 4 == 0) clump(m, cos(g) * d, up, sin(g) * d, l * 0.26f, 1.5f + 1.2f * sin(i * 2) + beat, i); continue; } for (int j = 0; j <= 4; j++) { float b = 1 - j / 4f, q = run - 0.15f * h + l * b * 1.1f; at(j, cos(g) * q, gy + h * (0.95f + 0.55f * (1 - b) * b * 2 - 0.5f * b * beat), sin(g) * q, l * 0.17f); } lash(m, 5, i + c, t); }
        }
        if (t < 13 && !in) for (int i = 0, k = m.some(9, 5); i < k; i++) {                // it is fed from her hand
            float g = ((i + 0.5f) / k * 2 - 1) * 0.8f, s = clamp(t * 0.22f - 0.05f - 0.04f * (i % 3)), b = clamp((t - 8) / 5); for (int q = 0; q <= 6; q++) { float f = mix(b, s, 1 - q / 6f), l = 0.9f + 3.6f * f; at(q, cos(g * f) * l, -0.35f + 0.12f * sin(PI * f) - 1.05f * f * f, sin(g * f) * l - 0.05f, 0.10f + 0.20f * f); } if (s > b) lash(m, 7, i, t); }
        for (int i = 0, k = m.some(34, 12); i < k; i++) { float g = (rnd(i, 371) * 2 - 1) * half, at = 11 * rnd(i, 372), e = t - at; if (e <= 0 || e > 13) continue; float q = 1.2f + (len - 1.6f) * at / 11 + 0.28f * e, y = gy + 0.9f * p + 0.17f * e - 0.032f * e * e; if (y < gy + 0.05f) continue; if (i % 3 == 0) clump(m, cos(g) * q, y, sin(g) * q, 0.24f * p * sin(PI * clamp(0.2f + e / 14)), 1.6f + i + 0.2f * e, i); else drop(m, cos(g) * q, y, sin(g) * q, cos(g) * 0.28f, 0.17f - 0.064f * e, sin(g) * 0.28f, 0.09f * p, 1.5f, i); }
        for (int i = 0, k = m.some(10, 4); i < k; i++) { float e = (t - 2 - 7 * rnd(i, 381)) / 13, g = (rnd(i, 382) * 2 - 1) * half; if (e <= 0 || e >= 1) continue; mist(m, cos(g) * len * (0.4f + 0.6f * e), gy + 0.7f + 0.5f * e, sin(g) * len * (0.4f + 0.6f * e), p * (0.6f + 0.7f * e), i, 0.30f * (1 - e) * smooth(e * 6)); }
    }

    // ------------------------------------------------------------------ Point-Blank Roar
    /** No flight: the dragon's head stands in her palm at once, as large as she is, and bites through what is in front of her; behind the target the whole weight of the water comes out in one flat blast. */
    private static void pointBlank(MagicMesh m, float t, float dur, float len, float p) {
        boolean in = len(m.eye(0), m.eye(1), m.eye(2)) < 1.5f;
        float grow = ease((t + 0.8f) / 2.4f), size = (in ? 0.032f : 0.050f) * p * (0.35f + 0.65f * grow), gone = t - 5, bite = clamp((t - 2.4f) / 1.0f), gy = -1.5f, x = mix(1.7f, Math.max(2.4f, len - 26 * size), grow), z = (in ? -1.0f : -1.15f) * grow, y = mix(-0.3f, in ? -0.38f : 0.42f, grow);
        if (gone < 1.4f) {      // it leaps out of her hand, its neck bends out to the left, and from there it turns its open jaws on the target: she sees horns and mane from behind
            int n = m.some(14, 9); for (int i = 0; i < n; i++) { float f = i / (n - 1f); at(i, mix(0.55f, x, f), mix(-0.55f, y, f) - 0.35f * sin(PI * f), mix(0.35f, z, f) - 0.35f * sin(PI * f), size * 6.6f * mix(0.10f, 1, smooth(f * 1.3f)) * (1 - 0.5f * clamp(gone))); } serpent(m, n, t * 0.5f, 1.1f);
            WaterHead head = gone < -0.2f ? DRAGON : SMALL; head.pose(-0.30f * (1 - bite), 1.10f * (1 - bite) * smooth((t + 0.6f) / 1.6f) + 0.10f); head.draw(m, x, y + 0.05f, z, size, PI / 2 - (float) Math.atan2(-z, len - x + (in ? 0 : 0.8f)) - (in ? 0.08f : 0), in ? -0.04f : 0.20f, clamp(gone), t, -1);
        }
        if (!in) for (int i = 0, k = m.some(16, 8); i < k; i++) {                 // the recoil at her hand (before her own eyes it would hide the dragon)
            float a = TAU * (i + 0.7f * rnd(i, 441)) / k, e = (t - 0.6f * rnd(i, 442)) / 7; if (e <= 0 || e >= 1) continue; float l = p * (0.9f + 0.9f * rnd(i, 443)); for (int q = 0; q <= 4; q++) { float f = clamp(ease(e) - 0.11f * q * (1 - e)), r = 0.30f + l * f; at(q, 1.5f - 1.0f * f, Math.max(gy + 0.05f, sin(a) * r - 1.2f * e * e), cos(a) * r, 0.17f * p * (1 - e * e)); } lash(m, 5, i, t); }
        float b = t - 2.6f; pierced(m, len, gy, b, p);
    }

    // ------------------------------------------------------------------ Sea Dragon God's Vortex
    /** The ground becomes a maelstrom: a raised torn rim, a steep dark throat, four heavy arms of foam that are dragged round and down into it. At the end it shuts, and what it has swallowed is spat out in one pillar. */
    private static void vortex(MagicMesh m, float t, float dur, float r) {
        float end = dur - 15, gone = t - end, open = ease(t / 6), shut = smooth(gone / 4), on = open * (1 - shut), R0 = r * (0.35f + 0.65f * open) * (1 - 0.75f * shut), rim = r * 0.17f * on, spin = 0.10f * t + 0.0011f * t * t; int n = m.some(32, 18);
        if (on > 0.02f) for (int o = 0; o < 2; o++) {
            for (int j = 0; j <= 8; j++) for (int i = 0; i <= n; i++) { float f = DEPTH[j], a = TAU * (i % n) / n, wave = 1 + 0.16f * sin(a * 3 - spin * 2) + 0.10f * sin(a * 7 - spin * 3), h = rim * SLOPE[j] * wave, q = R0 * f * (1 + 0.04f * sin(a * 2 - spin) + (j == 8 ? 0.03f * sin(a * 5 + 1) : 0)), tw = a + spin + 1.9f * (1 - f) * (1 - f); put(m, o, cos(tw) * q, 0.04f + h + 0.015f * o, sin(tw) * q, o == 0 ? 0.4f : fold(j * 0.23f), o == 0 ? 0.4f : i * 4f / n + 0.25f * j - t * 0.02f, o == 0 ? HOLE[j] : alpha(j == 6 ? PALE : j > 6 ? PALE : SKY, j < 2 || j == 8 ? 0 : j > 6 ? 0.45f : 0.72f)); }
            if (o == 0) skin(m, n + 1, 0, 1); else m.net(OWN, false, n + 1); }
        if (on > 0.02f) for (int o = 0; o < 2; o++) {                             // round it the ground is covered by thin running water that ends in lace
            for (int i = 0; i <= n; i++) for (int j = 0; j < 4; j++) { float a = TAU * (i % n) / n + spin * 0.6f, q = R0 * (1.16f + (0.17f + 0.07f * sin(a * 3 + 1) + 0.05f * sin(a * 7)) * j); m.node(cos(a) * q, 0.03f + 0.02f * o + (j == 0 ? rim * 0.10f : 0), sin(a) * q, o == 0 ? 0.5f : 0.76f + 0.075f * j, o == 0 ? 0.5f : i * 5f / n + 0.12f * j, alpha(o == 0 ? NAVY : j == 0 ? BLUE : SKY, (o == 0 ? 0.95f - 0.32f * j : j == 3 ? 0 : 0.9f - 0.15f * j) * on)); } m.net(o == 0 ? SOFT : OWN, false, 4); }
        if (on > 0.1f) for (int k = 0; k < 4; k++) {                              // the arms: thick at the rim, torn, gone in the throat
            for (int q = 0; q <= 14; q++) { float f = 1 - q / 14f * 0.86f, a = TAU * k / 4 + 0.4f * rnd(k, 621) + spin * 1.0f + 3.4f * (1 - f) * (1 - f) + 1.2f * (1 - f), w = 0.13f * r * f * (0.7f + 0.3f * sin(q * 1.7f + k * 2 - t * 0.2f)) * on, h = rim * slope(f) + 0.06f; for (int j = 0; j < 3; j++) { float d = R0 * f + (j - 1) * w; m.node(cos(a) * d, 0.05f + h + (j == 1 ? 0.10f * r * 0.3f * f : 0), sin(a) * d, j == 2 ? 0.51f : j == 1 ? 0.56f : 0.72f, q * 0.16f - t * 0.05f + k * 0.3f, j == 0 ? SKY : FOAM); } } m.net(OWN, false, 3); }
        if (on > 0.05f) for (int i = 0, k = m.some(34, 13); i < k; i++) {         // the rim is flung off, and runs in from outside
            float a = TAU * (i + rnd(i, 631)) / k + spin * 0.9f, c = frac(t * 0.07f + rnd(i, 632)), out = i % 3 == 0 ? 1 : 0, l = 0.40f + 0.2f * rnd(i, 633); for (int q = 0; q <= 5; q++) { float f = q / 5f, g = a - l * f, d = out > 0 ? R0 * (1.02f + 0.16f * c * (1 - f)) : R0 * mix(1.55f, 1.0f, clamp(c * 1.2f - 0.12f * f)); at(q, cos(g) * d, out > 0 ? 0.1f + rim * (0.95f + 0.45f * sin(PI * c) * (1 - f) * (1 - f)) : 0.07f + rim * 0.5f * smooth(c * 3 - 2), sin(g) * d, r * (out > 0 ? 0.034f : 0.050f) * sin(PI * c) * on); } lash(m, 6, i, t); }
        if (on > 0.05f) for (int i = 0, k = m.some(16, 7); i < k; i++) { float c = frac(t * 0.028f + rnd(i, 641)), f = 1.35f - 1.2f * c, a = TAU * rnd(i, 642) + spin * 1.2f + 3.4f * c * c; float d = R0 * f; clump(m, cos(a) * d, 0.16f + rim * slope(Math.min(1, f)), sin(a) * d, r * 0.075f * sin(PI * clamp(c * 1.1f)) * on, a, i); }
        if (gone > 1.5f) { float e = gone - 1.5f; fountain(m, 0, 0.03f, 0, e, r * 0.42f, 1.45f, 0, 0, m.some(22, 10), 651); fountain(m, 0, 0.03f, 0, e - 1, r * 0.8f, 0.8f, 0, 0, m.some(12, 6), 661); rain(m, 0, 0.05f, 0, e, r * 0.8f, 1.2f, 0, m.some(26, 9), 671, 0.10f); surge(m, 0, 0, 0, r * 0.15f, r * 1.25f, e / 14.5f, r * 0.20f, t, 5); }
    }
    /** Cut through the maelstrom from the heart outward: where, how high (1 = the rim), which colour. */
    private static final float[] DEPTH = {0, 0.12f, 0.26f, 0.45f, 0.66f, 0.84f, 0.95f, 1.06f, 1.24f}, SLOPE = {0, 0.01f, 0.04f, 0.14f, 0.38f, 0.74f, 1.0f, 0.72f, 0};
    private static final int[] HOLE = {0xFF000208, 0xFF000208, INK, NAVY, NAVY, DEEP, SKY, DEEP, NAVY};
    private static float slope(float f) { for (int i = 1; i < 9; i++) if (f <= DEPTH[i]) return mix(SLOPE[i - 1], SLOPE[i], (f - DEPTH[i - 1]) / (DEPTH[i] - DEPTH[i - 1])); return 0; }

    // ------------------------------------------------------------------ Sea Dragon God's Tail
    /** The fluke: two great sheets of water that sweep out to both sides, tear and break at their edge. big = how far it reaches. */
    private static void fluke(MagicMesh m, float x, float y, float z, float yaw, float roll, float big, float t) {
        float fx = sin(yaw), fz = cos(yaw), cr = cos(roll), sr = sin(roll), rx = fz * cr, ry = sr, rz = -fx * cr;      // ahead, and to the side
        for (int i = 0; i < 7; i++) {
            int way = i < 3 ? 1 : i < 6 ? -1 : 0; float g = way * (1.18f - 0.40f * (i % 3)), l = big * (way == 0 ? 0.55f : 1 - 0.13f * (i % 3)) * (1 + 0.05f * sin(t * 0.9f + i * 2)), nx = -fx * sr * 0 + fz * -sr, ny = cr, nz = fx * sr;
            for (int k = 0; k <= 6; k++) { float f = k / 6f, a = g * (1 - 0.35f * f * f), s = sin(a) * l * f, c = cos(a) * l * f * 0.85f - 0.05f * big, b = big * (0.10f * sin(PI * f) + 0.05f * sin(f * 5 - t * 0.7f + i)); at(k, x + fx * c + rx * s + nx * b, y + ry * s + ny * b, z + fz * c + rz * s + nz * b, big * (0.15f + 0.16f * f)); }
            float a = g * 0.8f, c = -sin(a), d = cos(a); tongue(m, 7, fx * c + rx * d, ry * d, fz * c + rz * d, 0.5f, ((int) (t / 3) + i) % 3 == 0 ? 0 : 1, i % 2 == 0, 1);
        }
    }
    /** One blow of a tail as thick as a trunk: it comes out of the ground behind her right side, cracks round before her in a wide low arc with the great fluke last, and slams down; the water it has torn along stands behind it as a wall and falls outward. */
    private static void tail(MagicMesh m, float t, float dur, float len, float p) {
        float gy = -1.5f, q = clamp((t - 1.5f) / 7), swing = q * q * (3 - 2 * q), now = mix(1.45f, -1.15f, swing), grow = ease((t + 1.5f) / 3.5f), gone = t - 9.5f, sink = smooth(gone / 7), size = 0.082f * p; int n = m.some(20, 12); boolean in = len(m.eye(0), m.eye(1), m.eye(2)) < 1.5f;
        if (sink < 1) {
            float lagging = 0.85f * sin(PI * q), long_ = Math.max(2, len - 24 * size) * grow;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), g = now + lagging * f * f, d = 0.95f + (long_ - 0.95f) * f; at(i, cos(g) * d - 0.6f * (1 - f) * (1 - f), gy + (0.35f + 0.55f * sin(PI * f) * (1 - 0.5f * q) + (0.45f + 0.85f * sin(PI * q)) * f * f) * (1 - sink) - 0.95f * (1 - smooth(f * 5)), sin(g) * d, p * mix(0.60f, 0.30f, f) * (1 - sink)); }
            float rx = X[1], rz = Z[1];
            float x = X[n - 1], y = Y[n - 1], z = Z[n - 1], dx = x - X[n - 2], dz = z - Z[n - 2]; burn = 0.42f; serpent(m, n, -t * 0.08f, 0.8f); burn = 1; fluke(m, x, y, z, (float) Math.atan2(dx, dz) + 0.35f * sin(PI * q), -1.35f * smooth(q * 4) * (1 - smooth((q - 0.8f) * 5)), 30 * size * grow * (1 - 0.6f * sink), t);
            collar(m, rx, gy, rz, 0.62f * p, 0.62f * p * Math.min(1, grow * 1.3f) * (1 - sink), t, 5);      // out of the water it breaks up from
        }
        int w = m.some(18, 11); for (int o = 0; o < 2; o++) {                     // the wall of water behind the stroke
            for (int i = 0; i <= w; i++) { float f = i / (float) w, g = mix(1.35f, -1.35f, f), pass = 3 + 6.5f * (0.10f + 0.80f * f), e = t - pass, k = clamp(e / 13), h = e <= 0 ? 0 : p * 0.85f * ease(e / 2.5f) * (1 - k * k) * (0.80f + 0.22f * sin(f * 11) + 0.14f * sin(f * 23 + t * 0.3f)) * smooth(f * 3) * smooth((1 - f) * 3), run = len * 0.80f + 0.22f * Math.max(0, e); for (int j = 0; j < WAVE.length; j += 2) { float d = run + WAVE[j] * h * 0.8f + 0.02f * o; put(m, o, cos(g) * d, gy + 0.03f + WAVE[j + 1] * h + 0.02f * o, sin(g) * d, o == 0 ? 0.4f : fold(j * 0.15f), o == 0 ? 0.4f : f * 3 + 0.05f * j + t * 0.03f, o == 0 ? alpha(RIVER[j / 2], h > 0.02f ? 1 : 0) : alpha(SKY, h > 0.02f ? 0.65f : 0)); } }
            if (o == 0) skin(m, CREST.length, 0, 1); else m.net(OWN, false, CREST.length); }
        for (int i = 0; i <= w; i++) { float f = i / (float) w, g = mix(1.35f, -1.35f, f), pass = 3 + 6.5f * (0.10f + 0.80f * f), e = t - pass, k = clamp(e / 13), h = e <= 0 ? 0 : p * 0.85f * ease(e / 2.5f) * (1 - k * k) * (0.80f + 0.22f * sin(f * 11) + 0.14f * sin(f * 23 + t * 0.3f)) * smooth(f * 3) * smooth((1 - f) * 3), d = len * 0.80f + 0.22f * Math.max(0, e); lay(cos(g) * d, gy + 0.8f * h, sin(g) * d, 0, 0, 0); lay(cos(g) * (d + 0.6f * h), gy + 1.55f * h, sin(g) * (d + 0.6f * h), 0, 0, 0); } lip(m, 4);
        for (int i = 0, k = in ? 13 : m.some(22, 11); i < k; i++) {                         // torn along by the stroke: long flat strokes on its track
            float f = (i + rnd(i, 681)) / k, g = mix(1.35f, -1.35f, f), e = (t - 2.5f - 6.5f * (0.10f + 0.80f * f)) / 7; if (e <= 0 || e >= 1) continue; float d = len * (0.35f + 0.60f * rnd(i, 682)), l = 0.55f + 0.3f * rnd(i, 683); for (int j = 0; j <= 5; j++) { float b = j / 5f, a = g + l * (b - 0.55f) * (1 - 0.4f * e) - 0.25f * e, dd = d + 1.1f * e * (1 - b * 0.5f); at(j, cos(a) * dd, gy + 0.15f + (in ? 0.45f : 1.1f) * p * rnd(i, 684) * sin(PI * mix(0.25f, 1, e)), sin(a) * dd, (in ? 0.16f : 0.24f) * p * (1 - e) * smooth(e * 8)); } lash(m, 6, i, t); }
        for (int i = 0, k = m.some(34, 12); i < k; i++) { float f = rnd(i, 691), g = mix(1.35f, -1.35f, f), e = t - 2.5f - 6.5f * (0.10f + 0.80f * f) - 1.5f * rnd(i, 692), v = 0.16f + 0.16f * rnd(i, 693); if (e <= 0 || e > 14) continue; float d = len * (0.6f + 0.35f * rnd(i, 694)) + v * e, a = g - 0.03f * e, y = gy + 0.5f + 0.24f * e - 0.036f * e * e; if (y < gy + 0.03f) continue; if (i % 3 == 0) clump(m, cos(a) * d, y, sin(a) * d, 0.38f * p * sin(PI * clamp(0.2f + e / 14)), 0.25f * e + i, i); else drop(m, cos(a) * d, y, sin(a) * d, v * cos(a), 0.24f - 0.072f * e, v * sin(a), 0.09f * p, 1.5f, i); }
        float dry = smooth((t - 15) / 10); for (int i = 0; i <= 16; i++) for (int j = 0; j <= 2; j++) { float f = i / 16f, g = mix(1.35f, -1.35f, f), on = clamp((t - 2.5f - 6.5f * (0.10f + 0.80f * f)) / 1.5f), d = len * (0.45f + 0.27f * j) + 0.2f * sin(i * 2.1f); m.node(cos(g) * d, gy + 0.03f, sin(g) * d, 0.76f + 0.115f * j, f * 2.2f, alpha(j == 1 ? BLUE : SKY, on * (1 - dry) * (j == 1 ? 0.85f : 0.4f) * smooth(f * 6) * smooth((1 - f) * 6))); } m.net(OWN, false, 3);      // the scar it leaves: wet ground
        if (gone > 0 && dur > gone) splash(m, cos(-1.15f) * len * 0.8f, gy, sin(-1.15f) * len * 0.8f, gone, dur - 9.5f, 1.9f * p);      // where the fluke slams down
    }

    // ------------------------------------------------------------------ Holy Water Assassination Bullet (Solid Silva)
    /** No creature, no show: one great bullet of water pressed until it is black and hard as lead, a white cone of broken air on its nose. Behind it hangs the clear pipe it has shot, a few torn pieces fall out of that. The bolt flies 2.4 blocks a tick through everything. */
    private static void bullet(MagicMesh m, float t, float dur, float len, float p) {
        float hit = len / 2.4f, x = Math.min(len + 2, 2.6f + 2.4f * t), gone = t - hit, big = 0.80f * p * (0.7f + 0.3f * smooth(t / 2)); boolean in = len(m.eye(0), m.eye(1), m.eye(2)) < 1.5f; if (in) { x = Math.max(4.8f, x + 1.2f); big *= 0.80f; } x = Math.min(x, len + 2);
        if (gone < 0.6f) {
            int n = m.some(13, 10); for (int i = 0; i < n; i++) { float f = i / (n - 1f), d = f * f * 5.2f * big, w = d < 1.9f * big ? (float) Math.pow(d / (1.9f * big), 0.60f) : 1 - 0.97f * smooth((d - 1.9f * big) / (3.3f * big)); float px = Math.max(0.6f, x - d); beside(px, len); at(i, px, P[1], P[2], big * w); }
            stream(m, n, 12, true, 0.10f / big, 1.25f * big, t, 1);
            for (int o = 0; o < 2; o++) { int s = m.some(18, 12); beside(x, len); float cy = P[1], cz = P[2]; for (int j = 0; j < 4; j++) for (int i = 0; i <= s; i++) { float a = TAU * (i % s) / s, f = j / 3f, w = big * (0.05f + 1.75f * (float) Math.pow(f, 0.8f)) + 0.03f * o, px = x + 0.45f * big - 3.0f * big * f; m.node(px, cy + sin(a) * w, cz + cos(a) * w, o == 0 ? 0.5f : 0.53f + 0.07f * j, o == 0 ? 0.5f : i * 2f / s + f * 0.2f - t * 0.13f, alpha(j == 0 ? FOAM : PALE, (o == 0 ? 0.35f : 1) * (1 - f * f))); } m.net(o == 0 ? SOFT : OWN, false, s + 1); }      // the cone
        }
        float from = in ? 5.5f : 1.6f, tail = Math.min(len, x - 4.2f * big); int n = m.some(22, 13);
        if (tail > from + 0.5f && gone < 9) { for (int i = 0; i < n; i++) { float f = i / (n - 1f), px = mix(tail, from, f), age = Math.max(0, t - (px - 2.6f) / 2.4f), shut = smooth((age - 4) / 7); beside(px, len); at(i, px, P[1] - 0.5f * shut * shut, P[2], p * (0.20f + 0.16f * smooth(age / 3)) * (1 - 0.92f * shut)); } stream(m, n, 10, false, 0.07f, 0, t, 1 - smooth((gone - 5) / 4)); }
        for (int i = 0, k = m.some(22, 9); i < k; i++) {                         // what falls out of the pipe, only behind the bullet
            float f = (i + rnd(i, 731)) / k, dx = mix(from + 0.5f, len, f), e = t - (dx - 2.6f) / 2.4f - 2.5f - 5 * rnd(i, 732); if (e <= 0 || e > 10) continue; beside(dx, len); float a = TAU * rnd(i, 733), r = p * (0.35f + 0.05f * e), y = P[1] + sin(a) * r + 0.03f * e - 0.03f * e * e; if (y < -1.45f) continue; if (i % 5 == 0) clump(m, dx, y, P[2] + cos(a) * r, 0.26f * p * sin(PI * clamp(0.2f + e / 11)), a, i); else drop(m, dx, y, P[2] + cos(a) * r, 0.05f, 0.03f - 0.06f * e, 0, 0.07f * p, 1.7f, i); }
    }

    // ------------------------------------------------------------------ Cascade Destroyer (Selena Silva)
    /** Left and right of her a waterfall wells up out of nothing and pours down both ways; four heavy masses of water roll out of them, one every two ticks, a white brow in front, a long tail of falling water behind, and burst where they strike. */
    private static void cascade(MagicMesh m, float t, float dur, float len, float p) {
        float gy = -1.5f, up = ease((t + 1) / 4), down = smooth((t - 9) / 6), high = 3.1f * p * up * (1 - down * down); boolean in = len(m.eye(0), m.eye(1), m.eye(2)) < 1.5f;
        if (!in) for (int q = -1; q <= 1; q += 2) pour(m, 1.4f, gy, -0.35f + q * 3.1f * p, 1.25f * p, 0.95f * p * (1 + 0.5f * down), high, t, 1 - smooth((t - 12.5f) / 2.5f));
        for (int k = 0; k < 4; k++) {
            float e = t - 2 * k, a = (k - 1.5f) * 0.12f, reach = len / 1.5f, r = (in ? 0.50f : 0.70f) * p * smooth((e + 2) / 2.5f); if (e < -2 || in && e < 0.8f) continue;
            if (e < reach) boulder(m, e, a, ((k & 1) * 2 - 1) * (1.5f + 0.35f * k) * p, (in ? 1.0f : 1.7f) * p, in ? 2.6f : 1.0f, r, t);
        }
    }
    /** One heavy mass on its way (flown for e ticks along the angle a, from beside her): round and dark in front with a white rolling brow, the water it loses drawn out behind it on the path it came. */
    private static void boulder(MagicMesh m, float e, float a, float side, float lift, float back, float r, float t) {
        if (r < 0.05f) return;
        for (int o = 1; o >= 0; o--) { int n = o == 0 ? m.some(8, 6) : m.some(7, 5);
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), g = o == 0 ? (1 - cos(PI * f)) * 1.15f : 0.9f + 5.6f * f, d = 1.5f * e - g * r, free = smooth(d / 7), w = o == 0 ? sin(PI * mix(0.02f, 0.97f, f)) * (1 + 0.07f * sin(t * 0.9f + f * 7)) : 0.88f * (1 - 0.75f * f); at(i, d < 0 ? back + d * 0.6f : mix(back, 0, free) + cos(a) * d, 0.05f + lift * (1 - free) - (o == 0 ? 0 : 0.30f * r * f * f), sin(a) * Math.max(0, d) + side * (1 - free), r * w); }
            stream(m, n, o == 0 ? 12 : 8, o == 0, 0.04f / r, o == 0 ? 0.55f * r : 0, t, 1); }
        float hx = X[0], hy = Y[0], hz = Z[0], dx = X[1] - X[3], dy = Y[1] - Y[3], dz = Z[1] - Z[3], l = Math.max(1e-3f, len(dx, dy, dz)); dx /= l; dy /= l; dz /= l;
        for (int i = 0; i <= 10; i++) for (int j = 0; j < 4; j++) { float g = (i / 5f - 1) * 1.5f, f = j / 3f, w = r * (0.55f + 0.95f * f - 0.22f * f * f), ax = 0.05f * r - 1.7f * r * f * f; m.node(hx + dx * ax - dz * sin(g) * w, hy + dy * ax + cos(g) * w * 1.05f, hz + dz * ax + dx * sin(g) * w, 0.52f + 0.07f * j, i * 0.14f - t * 0.10f, alpha(j == 0 ? PALE : FOAM, (1 - 0.5f * f) * smooth((1 - Math.abs(i / 5f - 1)) * 4))); } m.net(OWN, false, 4);      // the brow that rolls over
        for (int i = 0; i < 5; i++) { float b = frac(t * 0.13f + rnd(i, 752)), q = 1 + 4.5f * b; drop(m, hx - dx * r * q, hy - dy * r * q - r * (0.6f + 2.2f * b * b), hz - dz * r * q + r * 0.5f * (rnd(i, 753) - 0.5f), -0.1f, -0.5f * b - 0.1f, 0, r * 0.13f * sin(PI * (0.2f + 0.8f * b)), 1.8f, i); }
    }
    // ------------------------------------------------------------------ Aqua Curtain (Rhya)
    /** A ring of water is lifted over his head and wells over all round: a thin round fall, closed, clear enough to look through, inside it the glass dome. When it ends the lip lets go: the last water falls, lands and runs off. Before his own eyes only the sides and the upper edge are left. */
    private static void curtain(MagicMesh m, float t, float dur, float r) {
        float end = dur - 13, gone = t - end, lift = ease((t - 1) / 8), size = r * 0.86f, o1 = size * 1.10f, let = clamp(gone / 5); boolean in = len(m.eye(0), m.eye(1) - 1.6f, m.eye(2)) < 0.7f; float high = (in ? 2.65f : size * 1.12f) * lift, low = high * (1 - clamp((t - 1.5f) / 6));
        if (gone < 5) Dome.glass(m, size * 0.30f, size, gone < 0 ? ease((t - 2) / 9) : 1 - let, 0, 1, 0xFF7CD0F8, in ? 0x0C1E78D0 : 0x180E50B4, 0xFF123A66);
        roundFall(m, 0, 0, 0, o1, high * (1 - let * let), low, t, 1, in ? 1 : 0);
        float wet = smooth((t - 5) / 3) * (1 - smooth((gone - 6) / 7)); foot(m, 0, 0, 0, o1 * 1.03f, 1.1f, t, wet, 791);
        for (int i = 0, k = m.some(22, 9); i < k && gone < 3 && t > 7; i++) { float b = frac(t * 0.10f + rnd(i, 795)), a = TAU * rnd(i + (int) (t * 0.10f + rnd(i, 795)) * 31, 796), q = o1 + 0.75f * b; drop(m, cos(a) * q, 0.05f + 1.5f * b * (1 - b), sin(a) * q, cos(a) * 0.1f, 0.2f - 0.4f * b, sin(a) * 0.1f, 0.045f, 1.4f, i); }      // it leaps where it lands
        if (gone > 3) { surge(m, 0, 0, 0, o1, o1 + 1.5f, (gone - 3) / 10, 0.45f, t, 5); rain(m, 0, 0.05f, 0, gone - 4, o1 * 1.2f, 0.5f, 0, m.some(22, 8), 791, 0.08f); }
    }

    // ------------------------------------------------------------------ the basic pages: plain water, no beast, no armour
    /** Aqua Javelin: a long spear of dark water, a white leaf-shaped tip on a thin shaft, thrown from beside the shoulder; the clear track it cut hangs in the air for a moment, sags and falls. */
    private static void javelin(MagicMesh m, float t, float dur, float len, float p) {
        float v = 2.6f, hit = len / v, gone = t - hit; boolean in = len(m.eye(0), m.eye(1), m.eye(2)) < 1.5f; float x = Math.min(len + 0.5f, (in ? 5.0f : 3.4f) + v * t), from = in ? 3.0f : 0.5f, thick = in ? 0.7f : 1; int n = m.some(18, 12);
        if (gone < 0.5f) { float long_ = Math.min(9.5f * p, x - (in ? 2.2f : 0.2f));
            for (int i = 0; i < n; i++) { float d = i < 7 ? 1.9f * p * i / 6f : mix(1.9f * p, long_, (i - 6) / (n - 7f)), k = d / (1.9f * p), px = x - d; beside(px, len); at(i, px, P[1], P[2], p * thick * (k < 1 ? k < 0.55f ? 0.40f * k / 0.55f : mix(0.40f, 0.09f, (k - 0.55f) / 0.45f) : 0.09f * (1 - 0.9f * smooth((d / long_ - 0.45f) * 1.8f)))); }
            stream(m, n, 10, true, 0.18f, 1.5f * p, t, 1); }
        if (gone < 9) { float to = Math.min(len, x - 2.2f * p); n = m.some(26, 14);
            if (to > from + 0.4f) { for (int i = 0; i < n; i++) { float f = i / (n - 1f), px = mix(to, from, f), age = Math.max(0, t - (px - 3.4f) / v), shut = smooth((age - 5) / 6); beside(px, len); at(i, px, P[1] - 0.6f * shut * shut, P[2], p * thick * (0.12f + 0.20f * smooth(age / 2.5f)) * (1 - 0.9f * shut)); } stream(m, n, 10, false, 0.12f, 0, t, 1 - smooth((gone - 5) / 4)); } }
        for (int i = 0, k = m.some(24, 9); i < k; i++) { float px = mix(from + 1, len, (i + rnd(i, 911)) / k), e = t - (px - 3.4f) / v - 5 - 2 * rnd(i, 914); if (e <= 0) continue; beside(px, len); float y = P[1] - 0.4f - 0.045f * e * e; if (y > -1.45f) drop(m, px, y, P[2] + 0.25f * (rnd(i, 912) - 0.5f), 0.04f, -0.09f * e, 0, (0.05f + 0.04f * rnd(i, 913)) * p, 1.8f, i); }
    }
    /** Riptide Undertow: a flat current shoots over the ground to the target, closes round its legs as a low whirl, and then everything on it runs back towards the caster. */
    private static void undertow(MagicMesh m, float t, float dur, float len, float p) {
        float gy = -1.5f, reach = Math.min(len, 0.8f + 1.9f * t), end = dur - 10, dry = smooth((t - end) / 9), back = smooth((t - 9) / 4), run = t < 9 ? -t * 0.16f : -1.44f + (t - 9) * 0.075f * back; int n = m.some(24, 14); float from = mix(1.0f, len - 1.2f, dry);
        if (reach > from + 0.2f) for (int o = 0; o < 3; o++) { for (int i = 0; i <= n; i++) for (int j = 0; j <= 6; j++) { float f = i / (float) n, x = mix(from, reach, f), s = j / 3f - 1, front = t < 9 ? smooth(1 - Math.abs((reach - x) - 0.5f) / 1.1f) : 0, w = p * (0.55f + 0.35f * f) * (1 + 0.16f * sin(x * 1.3f - run * 5 + s) + 0.10f * sin(x * 3.1f + s * 2)) * smooth(f * 6 + 0.2f), hump = (0.10f + 0.10f * Math.max(0, sin(x * 1.1f + run * 9)) + 0.42f * front) * p * (1 - s * s) * (1 - 0.7f * dry); put(m, o, x, gy + 0.03f + hump + 0.012f * o, 0.25f * sin(x * 0.55f) * sin(PI * x / len) + s * w, o == 0 ? 0.5f : o == 1 ? comb(j * 0.5f) : 0.60f + 0.14f * (1 - Math.abs(s)), o == 0 ? 0.5f : x * 0.12f + run, alpha(o == 0 ? Math.abs(s) > 0.9f ? BLUE : DEEP : o == 1 ? front > 0.4f ? FOAM : PALE : FOAM, (o == 0 ? Math.abs(s) > 0.9f ? 0 : 0.72f : o == 1 ? Math.abs(s) > 0.9f ? 0 : 0.50f : Math.abs(s) > 0.9f ? 0.7f : 0.2f) * smooth(f * 8 + 0.1f) * (1 - dry))); } if (o == 0) skin(m, 7, 0, 1); else m.net(OWN, false, 7); }
        float grip = smooth((t - len / 1.9f) / 4) * (1 - smooth((t - end) / 7)), r0 = p * 0.85f;
        if (grip > 0.02f) { int k = m.some(22, 14); for (int o = 0; o < 3; o++) { for (int j = 0; j <= 4; j++) for (int i = 0; i <= k; i++) { float a = TAU * (i % k) / k, f = j / 4f, h = p * 0.95f * grip * (1 + 0.14f * sin(a * 2 - t * 0.35f)), w = r0 * (1.25f - 0.55f * f + 0.25f * f * f) * (1 + 0.05f * sin(a * 3 - t * 0.4f)) + 0.02f * o, c = cos(a), d = sin(a), rim = edge(m, len + c * w, gy + h * f, d * w, c, 0.3f, d); put(m, o, len + c * w, gy + 0.03f + h * f, d * w, o == 0 ? 0.5f : o == 1 ? comb(j * 0.5f) : 0.58f + 0.05f * (4 - j), o == 0 ? 0.5f : i * 2f / k + f * 0.35f + t * 0.055f, alpha(o == 0 ? f < 0.4f ? DEEP : BLUE : o == 1 ? PALE : FOAM, (o == 0 ? 0.40f + 0.5f * rim : o == 1 ? 0.48f : j < 3 ? 0 : j == 3 ? 0.35f : 0.85f) * smooth(grip * 3))); } if (o == 0) skin(m, k + 1, 0, 1); else m.net(OWN, false, k + 1); } foot(m, len, gy, 0, r0 * 1.25f, 0.7f * p, -t, grip, 921); }
        for (int i = 0, k = m.some(14, 6); i < k && t > 9; i++) { float b = frac(t * 0.05f + rnd(i, 931)), x = mix(len, from, b); drop(m, x, gy + 0.20f + 0.9f * b * (1 - b) * rnd(i, 932), (rnd(i, 933) - 0.5f) * p, -0.3f, 0.1f - 0.2f * b, 0, 0.05f * p * sin(PI * b) * (1 - dry), 1.6f, i); }
    }
    /** Riptide Dash: one low wave breaks open in front of the caster's feet and carries them: white crest ahead, its two arms trail back as an opening V, the ground stays wet. Where they stand again the wave runs on alone, rears up once more and breaks. */
    private static void dash(MagicMesh m, float t, float dur, float len, float p) {
        boolean own = m.eye(0) > -1 && m.eye(0) < len + 1 && len(0, m.eye(1) - 0.6f, m.eye(2)) < 0.9f; float gy = -1, go = own ? 1 : smooth((t + 0.8f) / 4.6f), on = clamp((t - 4) / 7), front = (own ? 2.9f : 0.9f) + len * go + (own ? 2.2f : 3.4f) * ease(on), sink = smooth((t - 8.5f) / 5), H = p * (own ? 0.62f : 1) * (0.72f + 0.38f * sin(PI * clamp((t - 3) / 7))) * smooth((t + 1) / 2) * (1 - sink), dry = smooth((t - dur + 9) / 9), way = Math.min(7.5f, front - 0.4f); int n = m.some(34, 20);
        for (int o = 0; o < 2; o++) { for (int i = 0; i <= 12; i++) for (int j = 0; j <= 4; j++) { float f = i / 12f, s = j / 2f - 1, x = mix(0.2f, front - 0.2f, f), w = p * (0.75f + 0.17f * Math.min(6, front - x) * (1 - 0.5f * f)) * (1 + 0.16f * sin(x * 1.9f + j) + 0.08f * sin(x * 4.3f)); m.node(x, gy + 0.025f + 0.012f * o, s * w, o == 0 ? 0.5f : 0.76f + 0.22f * Math.abs(s), o == 0 ? 0.5f : x * 0.16f - t * 0.012f, alpha(o == 0 ? NAVY : SKY, (o == 0 ? 0.50f : 0.70f * (1 - 0.6f * smooth(t / 14))) * (1 - Math.abs(s) * Math.abs(s) * (o == 0 ? 1 : 0.6f)) * smooth(f * 7) * (1 - dry))); } m.net(o == 0 ? SOFT : OWN, false, 5); }      // the wet way
        if (H > 0.03f) for (int o = 0; o < 3; o++) { solid = true; for (int i = 0; i <= n; i++) { float s = i * 2f / n - 1, g = Math.abs(s), side = s < 0 ? -1 : 1, b = way * (float) Math.pow(g, 1.9f), z = side * p * (1.35f * smooth(g * 1.9f) + 0.27f * b), turn = smooth(g * 1.6f) * 1.15f, h = H * (1 - 0.72f * g) * (1 + 0.14f * sin(s * 9 + t * 0.5f) + 0.08f * sin(s * 19 - t * 0.7f)) * smooth((1 - g) * 6); section(m, o, front - b, gy, z, cos(turn), side * sin(turn), h, i * 0.5f, t, o == 1 ? 1.1f : 1); } solid = false; if (o == 0) skin(m, 8, 0, 1); else m.net(OWN, false, 8); }
        if (t > 7) { float e = t - 7, k = 1 - smooth((e - 5) / 9); for (int i = 0; i <= 12; i++) for (int j = 0; j < 5; j++) { float s = i / 6f - 1, f = j / 4f, d = front - 0.6f + f * 1.9f * ease(e / 7) * (1 + 0.3f * sin(s * 5 + 1) + 0.16f * sin(s * 11)) * (1 - 0.5f * s * s); m.node(d, gy + 0.05f + 0.10f * sin(PI * f) * (1 - smooth(e / 8)), s * p * 1.9f, 0.55f + 0.19f * f, i * 0.3f - e * 0.01f, alpha(j == 4 ? SKY : FOAM, (j == 0 || i == 0 || i == 12 ? 0 : 0.95f) * smooth(e) * k)); } m.net(OWN, false, 5); }      // it breaks and runs out
        for (int i = 0, k = m.some(26, 10); i < k; i++) { boolean last = i % 2 == 0; float s = rnd(i, 942) * 2 - 1, from = last ? 7 + rnd(i, 943) : 5 * rnd(i, 943), b = t - from, up = last ? 0.45f : 0.32f, y = (up + 0.15f * rnd(i, 944)) * b - 0.06f * b * b; if (b <= 0 || y <= 0) continue; float x = last ? front - 0.3f + 0.22f * b : 0.9f + len * smooth((from + 0.8f) / 4.6f) + 0.15f * b; drop(m, x, gy + 0.35f + y, s * p * 1.4f + s * 0.10f * b, 0.2f, up - 0.12f * b, s * 0.1f, 0.040f, 1.5f, i); }
        for (int i = 0, k = m.some(9, 4); i < k; i++) { float b = (t - 6 - 3 * rnd(i, 951)) / 11; if (b > 0 && b < 1) mist(m, front + 0.4f + b, gy + 0.3f + 0.6f * b, (rnd(i, 952) - 0.5f) * 3 * p, 0.4f + 0.6f * b, i, 0.55f * sin(PI * b)); }
    }
    /** Tidal Geyser: the ground bursts, a tall column of clear water shoots up, opens into a wide head and falls round itself in long strands; then the pressure goes and it drops into its own foam. */
    private static void geyser(MagicMesh m, float t, float dur, float p) {
        float gy = -1, up = ease((t + 0.7f) / 4), down = smooth((t - 11) / 6), H = 6.2f * p * up * (1 - down), hang = clamp((t - 1.5f) / 7), dry = 1 - smooth((t - dur + 6) / 6); int n = m.some(24, 14);
        if (H > 0.08f) for (int o = 0; o < 3; o++) { float way = 0; for (int j = 0; j <= 13; j++) { float f = j / 13f, q, y; if (j <= 6) { float k = j / 6f; q = p * (0.95f - 0.45f * smooth(k * 2.2f) + 0.18f * k * k * k); y = H * k * (1 - 0.03f * k); } else { float k = (j - 6) / 7f; q = p * (0.68f + 1.75f * (float) Math.sqrt(k) * (0.35f + 0.65f * hang)); y = H * 0.97f + H * 0.16f * sin(PI * Math.min(1, k * 1.7f)) * (1 - k) - H * 0.96f * hang * k * k * k; }
                if (j > 0) way += j <= 6 ? H / 6 : 0.55f * p + H * 0.12f * hang; for (int i = 0; i <= n; i++) { float a = TAU * (i % n) / n, w = q * (1 + (j > 6 ? 0.10f : 0.05f) * sin(a * 3 + j * 0.3f - t * 0.2f) + 0.05f * sin(a * 7 + t * 0.3f)) + 0.02f * o, c = cos(a), d = sin(a), rim = edge(m, c * w, gy + y, d * w, c, 0.2f, d), torn = j == 13 ? 0 : 1; m.node(c * w, gy + 0.03f + y + (j > 8 ? 0.25f * p * sin(a * 5 + 2) * (f - 0.6f) : 0), d * w, o == 0 ? 0.5f : o == 1 ? comb(i * 0.5f + j * 0.05f) : 0.53f + (j == 8 ? 0.03f : 0.13f), o == 0 ? 0.5f : o == 1 ? way * 0.11f - t * 0.09f : i * 4f / n, alpha(o == 0 ? j < 7 ? NAVY : j < 10 ? DEEP : BLUE : o == 1 ? j < 7 ? j % 7 < 2 ? SKY : BLUE : j < 10 ? PALE : SKY : FOAM, (o == 0 ? j < 7 ? 0.80f + 0.2f * rim : 0.42f + 0.50f * rim : o == 1 ? 0.85f : j == 8 ? 0.95f : j == 7 || j == 9 ? 0.4f : 0) * torn)); } }
            m.net(o == 0 ? SOFT : OWN, false, n + 1); }
        if (H > 0.6f) for (int i = 0, k = m.some(9, 6); i < k; i++) {             // its head is torn as well, higher here and lower there
            float a = TAU * (i + 0.7f * rnd(i, 951)) / k, h = p * (0.7f + 1.5f * rnd(i, 952)) * (1 - 0.6f * hang) * up, d0 = p * (0.45f + 0.7f * hang), out = p * (0.5f + 0.7f * rnd(i, 953)); for (int j = 0; j <= 5; j++) { float f = j / 5f, d = d0 + out * f * (0.4f + 0.6f * f); at(j, cos(a) * d, gy + H * 0.94f + h * (float) Math.sin(f * (1.7f + 0.7f * hang)), sin(a) * d, p * (0.36f + 0.22f * f)); } tongue(m, 6, -sin(a), 0, cos(a), 0.4f, t < 3 ? 0 : t < 8 ? 1 : 2, i % 2 == 0, 1); }
        foot(m, 0, gy, 0, p * mix(0.9f, 2.5f, ease((t - 1) / 11)), p * 1.5f, t, smooth(t + 0.5f) * dry, 961);
        for (int i = 0, k = m.some(34, 12); i < k; i++) { float b = t - 7 * rnd(i, 971), a = TAU * rnd(i, 972), v = 0.75f + 0.6f * rnd(i, 973), y = v * b - 0.055f * b * b, d = p * (0.5f + (0.10f + 0.12f * rnd(i, 974)) * b); if (b > 0 && y > 0) drop(m, cos(a) * d, gy + y, sin(a) * d, cos(a) * 0.12f, v - 0.11f * b, sin(a) * 0.12f, (0.05f + 0.05f * rnd(i, 975)) * p, 1.8f, i); }
        for (int i = 0, k = m.some(8, 4); i < k; i++) { float b = (t - 10 - 3 * rnd(i, 981)) / 11, a = TAU * (i + rnd(i, 982)) / k; if (b > 0 && b < 1) mist(m, cos(a) * p * (0.8f + 1.4f * b), gy + 0.5f + 0.8f * b, sin(a) * p * (0.8f + 1.4f * b), p * (0.7f + 0.8f * b), i, 0.6f * sin(PI * b)); }
    }
    /** How far out the sky sea's under side is sampled, how far its ragged edge reaches at an angle, and how deep it hangs at a place (1 = its deepest bulge). */
    private static final float[] SKYSEA = {0, 0.22f, 0.42f, 0.62f, 0.82f, 1};
    private static float rimAt(float a, float S, float t) { return S * (0.94f + 0.13f * sin(a * 2 + 1.3f) + 0.09f * sin(a * 3 - t * 0.02f) + 0.06f * sin(a * 7 + 2)); }
    private static float sag(float x, float z, float S, float t) { float k = clamp(1 - (x * x + z * z) / (S * S)), a = bulge(x - 0.40f * S, z - 0.16f * S, S * 0.34f), b = bulge(x + 0.30f * S, z - 0.42f * S, S * 0.28f), c = bulge(x + 0.36f * S, z + 0.36f * S, S * 0.32f), d = bulge(x - 0.12f * S, z + 0.52f * S, S * 0.26f); return (0.30f * k + (1.05f + 0.10f * sin(t * 0.09f)) * a + (0.75f + 0.10f * sin(t * 0.08f + 2)) * b + (1.25f + 0.10f * sin(t * 0.07f + 4)) * c + 0.85f * d) * Math.min(1, k * 3 + 0.15f); }
    private static float bulge(float x, float z, float w) { float k = clamp(1 - (x * x + z * z) / (w * w)); return k * k; }
    /** Ultimate, the wind-up: the ground turns into a flat dark sea as wide as the spell; one after another three spouts climb out of it and feed a second sea that hangs in the sky, belly down. In the last ticks the spouts are drawn up and the whole sky sea comes down, to land exactly when the server lets go. */
    private static void calling(MagicMesh m, float t, float dur, float r) {
        float fall = clamp((t - dur + 9) / 9), low = 1 - fall * fall, grown = ease((t - 22) / 110), S = r * 0.74f * grown * (1 + 0.15f * fall), Y = r * 0.46f, wide = r * ease(t / 60), belly = 1.2f + 1.6f * smooth((t - 90) / 70); int n = m.some(24, 18); n -= n % 6;
        for (int o = 0; o < 2; o++) { for (int i = 0; i <= n; i++) for (int j = 0; j <= 5; j++) { float a = TAU * (i % n) / n, f = j / 5f, q = wide * f * (1 + 0.05f * sin(a * 3 + 1) + 0.04f * sin(a * 7)), y = 0.04f + 0.012f * o + 0.07f * (1 + sin(q * 1.1f + a * 2 + t * 0.10f)) * f; m.node(cos(a) * q, y, sin(a) * q, o == 0 ? 0.5f : 0.76f + 0.22f * Math.abs(i % 6 / 3f - 1), o == 0 ? 0.5f : q * 0.11f + t * 0.012f, alpha(o == 0 ? j < 3 ? NAVY : DEEP : j == 5 ? FOAM : SKY, (o == 0 ? j == 0 ? 0.35f : j == 5 ? 0.10f : 0.62f : j == 5 ? 0.9f : 0.50f * f) * smooth(t / 4))); } m.net(o == 0 ? SOFT : OWN, false, 6); }      // the sea on the ground, drawn inward
        if (S > 0.4f) {
            for (int o = 0; o < 3; o++) { for (int i = 0; i <= n; i++) for (int j = 0; j <= 8; j++) { float a = TAU * (i % n) / n, f = j < 6 ? SKYSEA[j] : j == 6 ? 0.93f : j == 7 ? 0.55f : 0, torn = 0.5f + 0.5f * sin(a * 5 + 2 * sin(a * 2 + t * 0.02f)), q = rimAt(a, S, t) * f, x = cos(a) * q, z = sin(a) * q, y = (Y + (j < 6 ? -sag(x, z, S, t) * belly : (j == 6 ? 0.9f : j == 7 ? 1.7f : 1.4f) + 0.55f * sin(a * 3 + f * 4) * f) * smooth(S / 6) + 0.9f * sin(a * 2 + 0.7f) * f * f * smooth(S / 6)); y = Math.max(0.12f + 0.05f * j, y - Y * (1 - low));
                m.node(x, y - 0.02f * o, z, o == 0 ? 0.5f : o == 1 ? 0.76f + 0.22f * Math.abs(i % 6 / 3f - 1) : 0.62f + (j == 5 ? 0 : 0.12f), o == 0 ? 0.5f : o == 1 ? q * 0.10f - t * 0.014f : i * 6f / n, alpha(o == 0 ? j < 3 ? INK : j < 5 ? NAVY : j == 5 ? DEEP : DEEP : o == 1 ? j < 3 ? BLUE : SKY : PALE, o == 0 ? j == 5 ? 0.70f : 0.88f : o == 1 ? j > 6 ? 0.3f : 0.72f : j == 5 ? 0.80f * torn * torn : 0)); } m.net(o == 0 ? SOFT : OWN, false, 9); }      // the sea in the sky: a heavy sagging under side, a ragged edge, a humped back
            for (int c = 0, w = m.some(8, 4); c < w; c++) {                       // it already tears: ropes of water hang out of its bulges and its edge, stretch, break off and fall
                float life = 26 + 8 * rnd(c, 1021), e = (t + 40 * rnd(c, 1022)) % life, b = e / life, a = TAU * (c * 0.382f), q = c % 3 == 0 ? S * 0.42f : rimAt(a, S, t) * 0.93f, x = cos(a) * q, z = sin(a) * q, top = Y + (c % 3 == 0 ? -sag(x, z, S, t) * belly : -0.3f), off = Math.max(0, b - 0.55f) / 0.45f, long_ = (1.2f + 2.6f * rnd(c, 1023)) * smooth(b * 2.2f), y0 = top - long_ - 9 * off * off, y1 = top + 0.3f - 6.5f * off * off; if (S < 4 || fall > 0 || y0 < 0.2f || y1 - y0 < 0.2f) continue;
                for (int i = 0; i < 6; i++) { float f = i / 5f; at(i, x + 0.12f * sin(f * 4 + c + t * 0.1f), mix(y0, y1, f), z, (0.24f + 0.20f * rnd(c, 1024)) * (i == 0 ? 0.45f : i == 1 ? 1.15f : off > 0 ? 1.1f - 0.9f * f : 0.70f + 1.1f * f * f)); } stream(m, 6, 6, false, 0.05f, 0, t, 1);
            }
            for (int i = 0, k = m.some(12, 6); i < k; i++) { float b = frac(t * 0.05f + rnd(i, 985)), a = TAU * rnd(i + (int) (t * 0.05f + rnd(i, 985)) * 41, 986), q = S * (0.98f + 0.07f * sin(a * 3 + t * 0.03f)); if (fall <= 0) drop(m, cos(a) * q, Y * (1 - b * b), sin(a) * q, 0, -0.4f - b, 0, 0.11f, 2.2f, i); }      // drops fall from its edge
        }
        for (int c = 0; c < 3; c++) {                                             // the three spouts, unlike in place, size and time
            float e = t - 14 - 24 * c, a = c == 0 ? 0.40f : c == 1 ? -0.55f : 2.75f, d = r * (c == 0 ? 0.58f : c == 1 ? 0.44f : 0.50f), z = r / 18, big = z * (c == 0 ? 1.0f : c == 1 ? 0.75f : 1.25f), head = (Y - 0.5f) * ease(e / 20), tail = (Y - 0.5f) * smooth((t - dur + 30 - 3 * c) / 16); if (e <= 0 || head - tail < 0.3f) continue; int k = m.some(14, 9);
            for (int i = 0; i < k; i++) { float f = i / (k - 1f), y = mix(head, tail, f), g = y / Y, sway = 0.55f * big * sin(g * 4 - t * 0.13f + c * 2) * sin(PI * Math.min(1, g)); at(i, cos(a) * d + sway, y + 0.05f, sin(a) * d + 0.6f * sway, big * (0.55f + 0.55f * (1 - g) * (1 - g) * (1 - g) + 1.2f * g * g * g) * smooth((head - y) / 1.5f + (head > Y * 0.9f ? 1 : 0.15f))); } stream(m, k, 10, false, 0.045f, head < Y * 0.9f ? 1.2f : 0, t, 1);
            if (tail < 0.1f) foot(m, cos(a) * d, 0.05f, sin(a) * d, big * 1.0f, big * 1.2f, t, smooth(e / 4), 991 + c);
        }
        for (int i = 0, k = m.some(12, 6); i < k; i++) { float b = frac(t * 0.022f + rnd(i, 995)), a = TAU * rnd(i, 996), d = r * 0.85f * (float) Math.sqrt(rnd(i, 997)); if (t < 20 || d < 2.5f || fall > 0) continue; drop(m, cos(a) * d, b * b * (Y - 1), sin(a) * d, 0, 0.3f, 0, 0.10f * sin(PI * b), 2.0f, i); }      // single drops rise as well
    }
    /** The cut through a breaking wave, forward and up: foot, hollow front, under the lip, the lip that hangs over, crest, and the long back. */
    private static final float[] BREAK = {0.22f, 0, 0.02f, 0.30f, 0.10f, 0.66f, 0.62f, 0.78f, 0.52f, 0.97f, 0.12f, 1, -0.55f, 0.70f, -1.5f, 0.28f, -2.7f, 0};
    /** One broken front of a wave: an arc round the middle, highest in its middle, gone at both ends; it leans outward and its lip curls over and tears. */
    private static void breaker(MagicMesh m, float gy, float a0, float half, float run, float H, float curl, int salt, float t, float left) {
        if (H < 0.05f || left < 0.02f) return; int n = m.some(H > 0.9f ? 13 : 10, 7); boolean near = len(m.eye(0), m.eye(1) - 0.6f, m.eye(2)) < 0.9f;      // the caster's own eyes: the same drifting pattern as the flood, no upright streaks
        for (int o = 0; o < 3; o++) {
            for (int i = 0; i <= n; i++) {
                float s = i * 2f / n - 1, a = a0 + half * s, h = H * (float) Math.pow(Math.max(0, 1 - Math.abs(s * s * s)), 1.15f) * (0.80f + 0.20f * sin(s * 3 + salt) + 0.10f * sin(s * 7 + salt * 2 - t * 0.2f)), q = run * (1 - 0.10f * s * s + 0.04f * sin(s * 6 + salt)), c = cos(a), d = sin(a), ends = smooth((1 - Math.abs(s)) * 4), rag = 0.5f + 0.5f * sin(s * 7.5f + salt * 1.7f + t * 0.12f);
                for (int j = 0; j < 9; j++) {
                    float f = BREAK[j * 2] * (j == 3 || j == 4 ? 0.35f + 0.85f * curl : 1), y = BREAK[j * 2 + 1] - (j == 3 ? 0.22f * curl * (0.6f + rag) : 0), w = q + f * h + 0.02f * o, x = c * w, z = d * w, k = o == 0 ? j == 0 ? 0.30f : j < 3 ? 0.80f : j < 5 ? 0.62f : j == 5 ? 0.55f : j == 6 ? 0.34f : j == 7 ? 0.16f : 0 : o == 1 ? j < 6 ? 0.78f : j == 6 ? 0.42f : j == 7 ? 0.22f : 0 : j == 3 ? 0.42f + 0.40f * rag : j == 4 ? 0.10f + 0.22f * rag * rag : j == 0 ? 0.40f : 0;
                    m.node(x, gy + 0.03f + Math.max(0, y) * h + 0.02f * o, z, o == 0 ? 0.5f : o == 1 ? near ? 0.76f + 0.22f * Math.abs((i + 2) % 6 / 3f - 1) : comb(i * 0.5f) : j == 3 ? 0.60f : j == 4 ? 0.70f : 0.72f, o == 0 ? 0.5f : o == 1 ? 0.13f * j * Math.min(1.4f, 0.4f + H * 0.25f) - t * 0.035f + (near ? 0.08f * sin(s * 3 + salt) : i % 3 * 0.03f) : i * 0.21f + salt * 0.3f, alpha(o == 0 ? j < 2 ? NAVY : j < 4 ? DEEP : BLUE : o == 1 ? j < 2 ? BLUE : j == 3 ? PALE : SKY : FOAM, k * ends * left));
                }
            }
            m.net(o == 0 ? SOFT : OWN, false, 9);
        }
    }
    /** The crown where the sky sea strikes: tall uneven tongues of water that lean outward, tear at their ends and come down again. */
    private static void tower(MagicMesh m, float gy, float t, float q, float H, boolean in, float left) {
        if (H < 0.1f || left < 0.02f) return; int n = m.some(36, 24);
        for (int o = 0; o < 2; o++) {
            for (int i = 0; i <= n; i++) { int s = i % n; float a = TAU * s / n, tall = 0.62f + 0.30f * sin(a * 3 + 0.6f) + 0.20f * sin(a * 5 + 2) + 0.10f * sin(a * 11 + t * 0.2f), h = H * Math.max(0.12f, tall), c = cos(a), d = sin(a);
                for (int j = 0; j <= 6; j++) { float f = j / 6f, y = h * (float) Math.sin(f * 1.75f), w = q * (1 + 0.10f * sin(a * 4)) + (0.10f + 0.42f * tall) * h * f * f + 0.03f * o, rim = edge(m, c * w, gy + y, d * w, c, 0.2f, d); m.node(c * w, gy + 0.03f + y, d * w, o == 0 ? 0.5f : in ? 0.76f + 0.22f * Math.abs((i + 2) % 6 / 3f - 1) : comb(i * 0.5f), o == 0 ? 0.5f : in ? f * h * 0.13f - t * 0.05f + 0.1f * sin(a * 2) : f * h * 0.10f - t * 0.05f + i % 4 * 0.02f, alpha(o == 0 ? f < 0.4f ? NAVY : f < 0.7f ? DEEP : BLUE : f > 0.9f ? FOAM : f > 0.6f ? PALE : f < 0.2f ? BLUE : SKY, (o == 0 ? (0.30f + 0.55f * rim) * (1 - f * f) : f > 0.99f ? 0 : 0.74f - 0.14f * f) * left)); } }
            m.net(o == 0 ? SOFT : OWN, false, 7);
        }
    }
    /** A clod of torn turf, a small block of earth with grass on top, tumbling. */
    private static void turf(MagicMesh m, float x, float y, float z, float s, float turn) {
        float c = cos(turn) * s, e = sin(turn) * s, w = 0.45f * sin(turn * 1.7f) * s;
        for (int k = 0; k < 6; k++) for (int v = 0; v < 4; v++) { int b = CUBE[k * 4 + v]; float px = (b & 1) * 2 - 1, py = (b >> 1 & 1) * 2 - 1, pz = (b >> 2 & 1) * 2 - 1; m.node(x + px * c - pz * e, y + py * s + px * w, z + px * e + pz * c, 0.4f, 0.4f, k == 0 ? 0xFF5E9A3C : k == 1 ? 0xFF3A2616 : k < 4 ? 0xFF7A5434 : 0xFF5F4028); if (v == 3) m.net(MOON, false, 2); }
    }
    private static final int[] CUBE = {2, 3, 6, 7, 0, 1, 4, 5, 0, 1, 2, 3, 4, 5, 6, 7, 0, 4, 2, 6, 1, 5, 3, 7};
    /** For each front of the great wave: its middle angle, half its width, how much later it runs, how high it stands. */
    private static final float[] FRONT = {0.55f, 0.72f, 0, 1.0f, 1.85f, 0.62f, 1.6f, 0.80f, 3.05f, 0.75f, 0.6f, 1.08f, -1.95f, 0.66f, 2.2f, 0.86f, -0.72f, 0.60f, 1.0f, 0.92f};
    /** Ultimate, the release (60 ticks) and its two echoes (40 ticks, at +10 and +20): the sky sea strikes, a crown higher than a house shoots up and falls, and five broken fronts of one wave, taller than a man, roll out over the turf they tear up; each echo sends three lower swells after them. Behind them the ground stands under clear water. The caster stands in a dry hollow. */
    private static void deluge(MagicMesh m, float t, float dur, float p) {
        boolean first = dur > 50, in = len(m.eye(0), m.eye(1) - 0.6f, m.eye(2)) < 0.9f; float gy = -1, r = (first ? 3.0f : 3.6f) * p, z = r / 18; int c = first ? 5 : 3;
        for (int i = 0; i < c; i++) {
            float late = FRONT[i * 4 + 2] * (first ? 1 : 2.2f), e = t + 1 - late, k = e / (first ? 19 : 21); if (e <= 0 || k > 1.25f) continue; float run = mix(in ? 3.4f : 2.4f, r * 0.96f, 1 - (1 - clamp(k)) * (1 - clamp(k) * 0.55f)), H = (first ? 4.6f : 2.0f) * z * FRONT[i * 4 + 3] * smooth(e / 3.5f) * (1 - smooth((k - 0.74f) / 0.46f)); if (in) H *= 0.40f + 0.60f * smooth((run - 5) / 5);
            float a = FRONT[i * 4] + (first ? 0 : 0.75f + 1.1f * i + rnd(i, 1031) * 0.6f), half = FRONT[i * 4 + 1] * (first ? 1 : 0.85f) * (1.05f - 0.20f * clamp(k)); breaker(m, gy, a, half, run, H, smooth((k - 0.12f) / 0.45f), i * 3 + (first ? 1 : 20), t, 1);
            for (int d = 0, w = first ? m.some(9, 3) : m.some(4, 2); d < w; d++) { float s = rnd(d + i * 11, 1041) * 1.5f - 0.75f, b = frac(t * 0.13f + rnd(d + i * 11, 1042)), g = a + half * s, h = H * (1 - s * s), q = run + h * (0.65f + 0.9f * b), y = h * (0.85f + 0.5f * b - 1.7f * b * b); if (h > 0.3f && y > 0) drop(m, cos(g) * q, gy + y, sin(g) * q, cos(g) * 0.4f, 0.25f - 0.6f * b, sin(g) * 0.4f, (0.09f + 0.10f * rnd(d, 1043)) * (first ? 1 : 0.7f), 1.7f, d); }      // thrown ahead of the lip
            for (int d = 0, w = first ? 3 : 1; d < w; d++) { float g = a + half * (d - (w - 1) / 2f) * 0.55f, b = frac(t * 0.07f + d * 0.37f + i * 0.21f); mist(m, cos(g) * (run + 0.6f * H), gy + H * (0.75f + 0.5f * b), sin(g) * (run + 0.6f * H), (0.8f + 0.9f * b) * Math.min(1.4f, 0.4f + H * 0.35f), d + b, 0.62f * sin(PI * b) * smooth(H)); }
            if (first) for (int d = 0, w = m.some(4, 2); d < w; d++) { float s = rnd(d + i * 7, 1051) * 1.4f - 0.7f, b = frac(t * 0.075f + rnd(d + i * 7, 1052)), g = a + half * s, q = run + 0.4f + (1.5f + 2.5f * rnd(d, 1053)) * b, y = (1.3f + 1.6f * rnd(d + i, 1054)) * 4 * b * (1 - b); if (H > 1.2f && e > 2) turf(m, cos(g) * q, gy + 0.05f + y * 0.7f, sin(g) * q, 0.10f + 0.10f * rnd(d + i, 1055), t * 0.35f + d * 2 + i); }
        }
        if (!first) return; float dry = 1 - smooth((t - dur + 24) / 22), wide = Math.min(1, (t + 1) / 17) * r * 0.86f;
        for (int o = 0; o < 2; o++) { int w = m.some(30, 18); w -= w % 6; for (int i = 0; i <= w; i++) for (int j = 0; j <= 4; j++) { float a = TAU * (i % w) / w, f = j / 4f, q = mix(1.6f + (r - 4) * 0.70f * (1 - dry), Math.max(2, wide * (1 + 0.10f * sin(a * 3 + 1) + 0.07f * sin(a * 7))), f); m.node(cos(a) * q, gy + 0.03f + 0.012f * o + 0.06f * (1 + sin(q - t * 0.25f + a * 3)) * dry, sin(a) * q, o == 0 ? 0.5f : 0.76f + 0.22f * Math.abs(i % 6 / 3f - 1), o == 0 ? 0.5f : q * 0.11f - t * 0.02f, alpha(o == 0 ? DEEP : SKY, (j == 0 || j == 4 ? 0 : o == 0 ? 0.42f : 0.50f) * dry * smooth(t + 0.5f))); } m.net(o == 0 ? SOFT : OWN, false, 5); }      // clear water stands behind the wave
        float up = clamp((t + 2) / 17); if (up < 1) tower(m, gy, t, (in ? 5.5f : 3.0f) * z + 3.8f * z * ease(t / 14), (in ? 7.5f : 11.5f) * z * (float) Math.sin(PI * Math.pow(up, 0.72f)), in, in ? 0.72f : 1);
        for (int i = 0, w = m.some(34, 12); i < w; i++) { float b = t - 3 - 5 * rnd(i, 1001), a = TAU * rnd(i, 1002), v = 0.55f * rnd(i, 1003), y = (4 + 5.5f * rnd(i, 1006)) * z + v * b - 0.045f * b * b, d = (4.5f + 2.5f * rnd(i, 1007)) * z + (0.10f + 0.22f * rnd(i, 1004)) * b; if (b > 0 && y > 0) drop(m, cos(a) * d, gy + y, sin(a) * d, cos(a) * 0.3f, v - 0.09f * b, sin(a) * 0.3f, 0.09f + 0.13f * rnd(i, 1005), 1.8f, i); }      // the crown's ends tear off
    }
}
