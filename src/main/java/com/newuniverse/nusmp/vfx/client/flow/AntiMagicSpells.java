package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * Asta's anti-magic: flat black bands, flames and torn pieces whose every edge burns red. Magic that is touched goes out and frays.
 * Two pages of {@link #PAGES} have no row in spell_arts.txt: causality_break needs to be told whose effects were lifted ({@link #marks}), black_form is a model of the body that is still being built.
 */
final class AntiMagicSpells extends MagicArt {
    private static final String[] PAGES = {"black_divider", "black_hurricane", "infinite_slash",
        "demon_slayer_slash", "black_meteorite", "bull_thrust", "causality_break", "infinite_slash_equinox", "black_form",
        "dispelling_thrust", "black_sweep", "black_guard", "ultimate_antimagic", "dweller_flight", "black_slash_barrage", "magic_negating_barrier"};
    private static final int KIT = picture("magic_kit_anti_magic"), WHITE = 0xFFFFFFFF, BLACK = 0xFF060405, SOOT = 0xFF1E1719, RED = 0xFFCE1422, SOIL = 0xFF5A4028;
    private static final float TAU = 6.2832f, PI = 3.1416f;
    private static float base;                                                 // how high the ground lies under the drawing's own zero
    /** Seen through his own eyes. */
    static boolean first;
    /** The grip, the way of the blade and the way its cutting edge looks, from the drawing's own zero. The game fills them in from the hand before it draws. */
    static final float[] hand = {0.6f, -0.2f, 0.3f}, dir = {0.6f, 0.7f, 0}, edge = {0, 0, -1};
    @Override String[] pages() { return PAGES; }
    private static final float[] HITS = {4.4f, -1, 2.2f, 5.3f, 2.2f, 1.6f, -1, 5.0f, -1, 1.4f, 1.8f, -1, 1.5f, -1, -1, -1};
    @Override float blow(int spell, float dur) { return spell == 12 && dur > LETS_GO ? -1 : HITS[spell]; }
    /** The Ultimate is drawn twice: its wind-up lasts longer than this, its release does not. */
    private static final float LETS_GO = 90;
    /** The five great cuts and the release of the Ultimate turn the world black and red as they land. */
    private static final ScreenColours[] WORLD = {world(4.4f), null, null, world(5.3f), world(2.2f), world(1.6f), null, world(5), null, null, null, null, world(1.5f), null, null, null};
    private static ScreenColours world(float at) { return new ScreenColours(at, 20, 0x080204, 0xD8141C); }
    @Override ScreenColours colours(int spell, float dur) { return spell == 12 && dur > LETS_GO ? null : WORLD[spell]; }
    /** Where the blade is, until the game says it (hand, dir, edge): the sword goes the way the drawing goes, its grip half a block before the right shoulder. */
    private static void pose(MagicMesh m, int spell, float t) {
        float a = spell == 0 ? sweep(t) : spell == 3 ? across(t) : fall(spell == 7 ? t - LATE : t), c = cos(a), s = sin(a), y = spell == 0 ? 0.34f * s - 0.03f : spell == 3 ? 0.76f * s : s, z = spell == 0 ? s : spell == 3 ? 0.65f * s : 0, l = (float) Math.sqrt(c * c + y * y + z * z);
        dir[0] = c / l; dir[1] = y / l; dir[2] = z / l; edge[0] = s; edge[1] = spell == 0 ? 0 : spell == 3 ? -0.76f * c : -c; edge[2] = spell == 0 ? -c : spell == 3 ? -0.65f * c : 0;
        hand[0] = 0.15f + 0.45f * dir[0]; hand[1] = -0.35f + 0.45f * dir[1]; hand[2] = 0.30f + 0.35f * dir[2];
        first = m.eye(0) * m.eye(0) + m.eye(1) * m.eye(1) + m.eye(2) * m.eye(2) < 0.5f;      // these are sent from the caster's eye
    }
    /** The server has already moved him when a charge is sent: the drawing starts where he is nearly there. */
    private static final float THERE = 3.2f;
    private static void charge(MagicMesh m, int spell, float t, float dur, float len, float p) {
        float x = m.eye(0) - len, y = m.eye(1) - 0.62f; first = x * x + y * y + m.eye(2) * m.eye(2) < 0.8f;
        if (spell == 4) meteorite(m, t + THERE, dur + THERE, len, p); else bull(m, t + THERE, dur + THERE, len, p);
    }
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        base = -1.62f; if (spell != 4 && spell != 5) pose(m, spell, t); if (spell == 0) divider(m, t, dur, len, p); else if (spell == 2) infinite(m, t, dur, len, p); else if (spell == 3) slash(m, t, dur, len, p); else if (spell == 6) causality(m, t, dur, p); else if (spell == 7) equinox(m, t, dur, len, p);
        else if (spell == 4 || spell == 5) { base = -1; charge(m, spell, t, dur, len, p); } else if (spell == 9) thrust(m, t, dur, len); else if (spell == 10) level(m, t, dur, len); else if (spell == 11) guard(m, t, dur); else if (spell == 14) barrage(m, t, dur, len);
        else if (spell == 13) { base = -1; float x = m.eye(0) - len, y = m.eye(1) - 0.62f; first = x * x + y * y + m.eye(2) * m.eye(2) < 0.8f; flight(m, t, dur, len); } else return false; return true;
    }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) { base = 0; float ey = m.eye(1) - 1.62f; first = m.eye(0) * m.eye(0) + ey * ey + m.eye(2) * m.eye(2) < 0.5f; if (spell == 1) hurricane(m, t, dur, r); else if (spell == 8) blackForm(m, t, dur, r); else if (spell == 12) { if (dur > LETS_GO) drains(m, t, dur, r); else nothing(m, t, dur, r); } else if (spell == 15) barrier(m, t, dur, r); else return false; return true; }
    /** For all pages: a spell that anti-magic touched. */
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) { base = -1; int c = drunk != 0 ? drunk : 0xFF9CC8F0; if (spell == 6) undo(m, t, dur, p, c); else out(m, t, dur, p, c); return true; }

    // ------------------------------------------------------------------ tools
    private static final int MOST = 40; private static float wide = 0.20f;        // no stroke is broader than this part of its way from the eye
    private static final float[] L = new float[MOST * 5];                      // x, y, z, half width, how much of it is left
    private static void at(int i, float x, float y, float z, float half, float left) { i *= 5; L[i] = x; L[i + 1] = y; L[i + 2] = z; L[i + 3] = half; L[i + 4] = left; }
    /** The points 0..n as one painted stroke: u0..u1 along the sheet, v0 (the lip) to v1. It turns its broad side to the eye; {@code side} -1 = the lip lies on the other side. */
    private static void stroke(MagicMesh m, int n, float u0, float u1, float v0, float v1, float side, int c) {
        for (int i = 0; i <= n; i++) {
            int k = i * 5, a = Math.max(0, i - 1) * 5, b = Math.min(n, i + 1) * 5; float dx = L[b] - L[a], dy = L[b + 1] - L[a + 1], dz = L[b + 2] - L[a + 2], ex = m.eye(0) - L[k], ey = m.eye(1) - L[k + 1], ez = m.eye(2) - L[k + 2];
            float X = dy * ez - dz * ey, Y = dz * ex - dx * ez, Z = dx * ey - dy * ex, h = side * Math.min(L[k + 3], wide * (float) Math.sqrt(ex * ex + ey * ey + ez * ez)) / Math.max(1e-4f, (float) Math.sqrt(X * X + Y * Y + Z * Z)), u = mix(u0, u1, i / (float) n) / 512; int q = alpha(c, L[k + 4]);
            m.node(L[k] + X * h, Math.max(base + 0.02f, L[k + 1] + Y * h), L[k + 2] + Z * h, u, v0 / 512, q); m.node(L[k] - X * h, Math.max(base + 0.02f, L[k + 1] - Y * h), L[k + 2] - Z * h, u, v1 / 512, q);
        }
        m.net(KIT, false, 2); glow(m, n, 1.55f, 0.05f);
    }
    /** The colour that burns round the black: red, or that of the spell the black is drawing out of somebody. */
    private static int rim = 0xFFE01624;
    /** What burns round a stroke: a soft band behind the points 0..n. */
    private static void glow(MagicMesh m, int n, float broad, float more) {
        int s = n > 16 && n % 2 == 0 ? 2 : 1; for (int i = 0; i <= n; i += s) { int k = i * 5; float ex = m.eye(0) - L[k], ey = m.eye(1) - L[k + 1], ez = m.eye(2) - L[k + 2], dx = L[Math.min(n, i + 1) * 5] - L[Math.max(0, i - 1) * 5], dy = L[Math.min(n, i + 1) * 5 + 1] - L[Math.max(0, i - 1) * 5 + 1], dz = L[Math.min(n, i + 1) * 5 + 2] - L[Math.max(0, i - 1) * 5 + 2], d2 = dx * dx + dy * dy + dz * dz, e2 = ex * ex + ey * ey + ez * ez, dot = dx * ex + dy * ey + dz * ez, side = smooth(2.2f * (float) Math.sqrt(Math.max(0, 1 - dot * dot / Math.max(1e-6f, d2 * e2))) - 0.25f);      // where it runs straight at the eye its glow would lie in a heap: fades there
            m.point(L[k] - 0.02f * ex, L[k + 1] - 0.02f * ey, L[k + 2] - 0.02f * ez, broad * Math.min(L[k + 3], wide * (float) Math.sqrt(ex * ex + ey * ey + ez * ez)) + more, alpha(rim, 0.80f * side * smooth(1.6f * L[k + 4] - 0.25f))); } m.ribbon(SOFT, false, 0, 0.5f);
    }
    /** A painted picture turned to the eye, tipped by {@code turn}. */
    private static void card(MagicMesh m, float x, float y, float z, float hx, float hy, float turn, float u, float v, float w, float h, int c, float left) {
        if (hy < 0.02f || left < 0.03f) return; float ex = m.eye(0) - x, ey = m.eye(1) - y, ez = m.eye(2) - z, l = Math.max(1e-4f, (float) Math.sqrt(ex * ex + ez * ez)), rx = ez / l, rz = -ex / l, W = Math.max(1e-4f, (float) Math.sqrt(l * l + ey * ey)), ux = -ey / W * ex / l, uy = l / W, uz = -ey / W * ez / l, s = sin(turn), k = cos(turn), cap = Math.min(1, 0.22f * W / Math.max(hx, hy)); hx *= cap; hy *= cap; if (W < 0.9f) return;
        for (int q = 0; q < 4; q++) { float a = q % 2 == 0 ? -hx : hx, b = q < 2 ? -hy : hy, A = a * k - b * s, B = a * s + b * k; m.node(x + rx * A + ux * B, Math.max(base + 0.03f, y + uy * B), z + rz * A + uz * B, (u + (q % 2 == 0 ? 0.5f : w - 0.5f)) / 512, (v + (q < 2 ? h - 0.5f : 0.5f)) / 512, alpha(c, left)); } m.net(KIT, false, 2);
    }
    private static void scrap(MagicMesh m, float x, float y, float z, float s, float turn, int i, int c, float left) { card(m, x, y, z, s, s, turn, 80 * (i % 6), 320, 80, 80, c, left); }
    /** A lick of anti-magic: foot at x, y, z, tip at X, Y, Z; both ends thin, bent like a hook. */
    private static void lick(MagicMesh m, float x, float y, float z, float X, float Y, float Z, float half, int i, float left) {
        if (left < 0.03f) return; float side = i % 8 < 4 ? 1 : -1, dx = X - x, dy = Y - y, dz = Z - z, u = 256 + 62 * (i & 3); int q = alpha(WHITE, left);
        for (int k = 0; k <= 4; k++) { float f = k / 4f, px = x + dx * f, py = y + dy * f, pz = z + dz * f, ex = m.eye(0) - px, ey = m.eye(1) - py, ez = m.eye(2) - pz, A = dy * ez - dz * ey, B = dz * ex - dx * ez, C = dx * ey - dy * ex, l = side / Math.max(1e-4f, (float) Math.sqrt(A * A + B * B + C * C)), h = 0.85f * Math.min(half, 0.13f * (float) Math.sqrt(ex * ex + ey * ey + ez * ez)) * (0.12f + 0.88f * sin(PI * clamp(0.02f + 1.1f * f))), o = 1.5f * half * (4 * f * (1 - f) - 0.5f), v = (311.5f - 95 * f) / 512;
            m.node(px + A * l * (o - h), Math.max(base + 0.02f, py + B * l * (o - h)), pz + C * l * (o - h), (u + 0.5f) / 512, v, q); m.node(px + A * l * (o + h), Math.max(base + 0.02f, py + B * l * (o + h)), pz + C * l * (o + h), (u + 59.5f) / 512, v, q); } m.net(KIT, false, 2);
        for (int k = 0; k <= 2; k++) { float f = 0.42f * k, o = 1.5f * half * (4 * f * (1 - f) - 0.5f), px = x + dx * f, py = y + dy * f, pz = z + dz * f, ex = m.eye(0) - px, ey = m.eye(1) - py, ez = m.eye(2) - pz, A = dy * ez - dz * ey, B = dz * ex - dx * ez, C = dx * ey - dy * ex, l = side * o / Math.max(1e-4f, (float) Math.sqrt(A * A + B * B + C * C)); m.point(px + A * l - 0.02f * ex, py + B * l - 0.02f * ey, pz + C * l - 0.02f * ez, 1.5f * Math.min(half, 0.13f * (float) Math.sqrt(ex * ex + ey * ey + ez * ez)) * (1 - 0.35f * k), alpha(rim, 0.65f * left)); } m.ribbon(SOFT, false, 0, 0.5f);
    }
    /** A cut in the ground from x, z to X, Z. */
    private static void cut(MagicMesh m, float x, float z, float X, float Z, float half, float to, float left) {
        float dx = X - x, dz = Z - z, l = Math.max(1e-4f, (float) Math.sqrt(dx * dx + dz * dz)), nx = -dz / l * half, nz = dx / l * half; if (to < 0.02f || left < 0.03f) return;
        for (int i = 0; i <= 8; i++) { float f = to * i / 8, w = 0.10f * l * 0.1f * (rnd(i, 3) - 0.5f) * (i % 8 == 0 ? 0 : 1); m.node(x + dx * f + nx * (1 + w), base + 0.025f, z + dz * f + nz * (1 + w), (511 * i / 8f + 0.5f) / 512, 404.5f / 512, alpha(WHITE, left)); m.node(x + dx * f - nx * (1 - w), base + 0.025f, z + dz * f - nz * (1 - w), (511 * i / 8f + 0.5f) / 512, 459.5f / 512, alpha(WHITE, left)); } m.net(KIT, false, 2);
    }
    private static final float[] G = new float[MOST * 8];
    /**
     * The great cut through the points 0..n: a torn black band, split open along its middle; deep in the split it burns, black pieces float in it, thin bright threads run through it.
     * {@code open} 0..1 = how wide it stands, X Y Z = the way the blade went, which its flames follow, {@code far} = their length.
     */
    private static void wound(MagicMesh m, int n, float open, float t, float X, float Y, float Z, float far, int flames, int seed) {
        if (open < 0.02f) return;
        for (int i = 0; i <= n; i++) { int k = i * 5, g = i * 8, a = Math.max(0, i - 1) * 5, b = Math.min(n, i + 1) * 5; float dx = L[b] - L[a], dy = L[b + 1] - L[a + 1], dz = L[b + 2] - L[a + 2], ex = m.eye(0) - L[k], ey = m.eye(1) - L[k + 1], ez = m.eye(2) - L[k + 2], A = dy * ez - dz * ey, B = dz * ex - dx * ez, C = dx * ey - dy * ex, l = Math.max(1e-4f, (float) Math.sqrt(A * A + B * B + C * C)); L[k + 3] = Math.min(L[k + 3], wide * (float) Math.sqrt(ex * ex + ey * ey + ez * ez)); System.arraycopy(L, k, G, g, 5); G[g + 5] = A / l; G[g + 6] = B / l; G[g + 7] = C / l; L[k + 3] *= 0.35f + 0.65f * open; }
        stroke(m, n, 1, 511, 0.5f, 95.5f, 1, WHITE); stroke(m, n, 1, 511, 140.5f, 211.5f, -1, WHITE);
        for (int o = 0; o < 4; o++) { int c = o == 0 ? 0xFF4C0410 : o == 1 ? 0xFFB80C1C : o == 2 ? 0xFFFF3A34 : 0xFFFFD8C4; float w = o == 0 ? 0.30f : o == 1 ? 0.20f : o == 2 ? 0.095f : 0.032f;
            for (int i = 0; i <= n; i++) { int g = i * 8; float f = i / (float) n, e = open * smooth(f * 7) * smooth((1 - f) * 7), up = G[g + 3] * w * e * (0.35f + 1.1f * rnd(i, seed + o)), dn = G[g + 3] * w * e * (0.35f + 1.1f * rnd(i, seed + 9 + o)), mid = G[g + 3] * 0.10f * sin(9 * f + seed), q = 0.012f + 0.006f * o, x = G[g] + (m.eye(0) - G[g]) * q, y = G[g + 1] + (m.eye(1) - G[g + 1]) * q, z = G[g + 2] + (m.eye(2) - G[g + 2]) * q; int k = alpha(c, G[g + 4]);
                m.node(x + G[g + 5] * (mid + up), Math.max(base + 0.04f, y + G[g + 6] * (mid + up)), z + G[g + 7] * (mid + up), 0.5f, 0.5f, k); m.node(x + G[g + 5] * (mid - dn), Math.max(base + 0.04f, y + G[g + 6] * (mid - dn)), z + G[g + 7] * (mid - dn), 0.5f, 0.5f, k); } m.net(SOFT, false, 2); }
        for (int i = 0, c = m.some(18, 8); i < c; i++) {                        // pieces of the world that hang in it, black, a few still bright
            float f = 0.12f + 0.76f * rnd(i, seed + 20), a = 3 * rnd(i, seed + 21) + 0.12f * t; int g = (int) (f * n) * 8; float R = G[g + 3], o = R * (1.3f * rnd(i, seed + 22) - 0.65f) * open, s = R * (0.07f + 0.15f * rnd(i, seed + 23)) * open, x = G[g] + (m.eye(0) - G[g]) * 0.04f + G[g + 5] * o, y = G[g + 1] + (m.eye(1) - G[g + 1]) * 0.04f + G[g + 6] * o, z = G[g + 2] + (m.eye(2) - G[g + 2]) * 0.04f + G[g + 7] * o; int k = i % 4 == 0 ? 0xFFFFB4A0 : i % 4 == 1 ? 0xFF7A0814 : BLACK; float ux = cos(a) * s, uy = sin(a) * s, vx = -sin(a) * s * 0.6f, vy = cos(a) * s * 0.6f;
            m.node(x + G[g + 5] * ux + X * uy, y + G[g + 6] * ux + Y * uy, z + G[g + 7] * ux + Z * uy, 0.5f, 0.5f, k); m.node(x + G[g + 5] * vx + X * vy, y + G[g + 6] * vx + Y * vy, z + G[g + 7] * vx + Z * vy, 0.5f, 0.5f, k); m.node(x - G[g + 5] * vx * 0.6f - X * vy, y - G[g + 6] * vx * 0.6f - Y * vy, z - G[g + 7] * vx * 0.6f - Z * vy, 0.5f, 0.5f, k); m.node(x - G[g + 5] * ux * 1.4f - X * uy, y - G[g + 6] * ux * 1.4f - Y * uy, z - G[g + 7] * ux * 1.4f - Z * uy, 0.5f, 0.5f, k); m.net(SOFT, false, 2); }
        for (int o = 0; o < 6; o++) { float d = 1.7f * rnd(o, seed + 30) - 0.85f, f0 = 0.30f * rnd(o, seed + 31), f1 = 1 - 0.30f * rnd(o, seed + 32); for (int i = 0; i <= 8; i++) { int g = (int) (mix(f0, f1, i / 8f) * n) * 8; float w = G[g + 3] * d * (o < 3 ? 0.5f : 1.25f), q = o < 3 ? 0.05f : 0.03f; m.point(G[g] + (m.eye(0) - G[g]) * q + G[g + 5] * w, Math.max(base + 0.05f, G[g + 1] + (m.eye(1) - G[g + 1]) * q + G[g + 6] * w), G[g + 2] + (m.eye(2) - G[g + 2]) * q + G[g + 7] * w, 0.030f * G[g + 3] * sin(PI * (0.05f + 0.9f * i / 8f)) + 0.004f, alpha(o < 3 ? 0xFFFFE6DA : 0xFFFF2C34, G[g + 4] * open)); } m.ribbon(SOFT, false, 0, 0.5f); }      // hairs of light, some beside the band
        for (int i = 0, c = m.some(flames, flames / 2); i < c; i++) {           // black fire off both lips, all of it leaning the way of the blade
            float f = 0.06f + 0.88f * (i + rnd(i, seed + 40)) / c; int g = (int) (f * n) * 8; float s = i % 2 == 0 ? 1 : -1, l = far * (0.45f + 0.9f * rnd(i, seed + 41)) * (0.4f + 0.6f * open) * (0.85f + 0.15f * sin(0.7f * t + 2 * i)), d = s * G[g + 3] * 0.55f, x = G[g] + G[g + 5] * d, y = G[g + 1] + G[g + 6] * d, z = G[g + 2] + G[g + 7] * d; if (y < base + 0.1f) continue;
            lick(m, x, y, z, x + l * (0.75f * X + s * 0.65f * G[g + 5]), y + l * (0.75f * Y + s * 0.65f * G[g + 6]), z + l * (0.75f * Z + s * 0.65f * G[g + 7]), (0.20f + 0.16f * rnd(i, seed + 42)) * l, i, G[g + 4] * open); }
    }
    /** How a cut stands open: springs open, stands, and claps shut in one beat. */
    private static float gape(float t, float stand) { return ease(t / 0.8f) * (1 - smooth((t - stand) / 1.1f)); }
    /** How dark the world stands round the cut, and in what colour: the film sets it; in the game the picture itself is darkened, then it stays 0. */
    static float dusk; static int night = 0xFF1A0406;
    private static final float[] R9 = new float[9];
    /** A box of soil: green on top, brown at the sides, turned by a (level) and tipped by b; the three sides the eye sees. */
    private static void clod(MagicMesh m, float x, float y, float z, float hx, float hy, float hz, float a, float b, int top, int side, float left) {
        float ca = cos(a), sa = sin(a), cb = cos(b), sb = sin(b); R9[0] = ca * cb * hx; R9[1] = sb * hx; R9[2] = sa * cb * hx; R9[3] = -ca * sb * hy; R9[4] = cb * hy; R9[5] = -sa * sb * hy; R9[6] = -sa * hz; R9[7] = 0; R9[8] = ca * hz;
        for (int f = 0; f < 3; f++) { int e = f * 3, u = (f + 1) % 3 * 3, v = (f + 2) % 3 * 3; float s = (m.eye(0) - x) * R9[e] + (m.eye(1) - y) * R9[e + 1] + (m.eye(2) - z) * R9[e + 2] >= 0 ? 1 : -1; int c = alpha(blend(f == 1 && s > 0 ? top : blend(0xFF000000, side, f == 0 ? 0.95f : f == 1 ? 0.55f : 0.75f), night, dusk), left);
            for (int q = 0; q < 4; q++) { float p = (q & 1) == 0 ? -1 : 1, w = q < 2 ? -1 : 1; m.node(x + s * R9[e] + p * R9[u] + w * R9[v], Math.max(base + 0.01f, y + s * R9[e + 1] + p * R9[u + 1] + w * R9[v + 1]), z + s * R9[e + 2] + p * R9[u + 2] + w * R9[v + 2], 0.5f, 0.5f, c); } m.net(SOFT, false, 2); }
    }
    /** The ground breaks along x, z .. X, Z: slabs of turf are heaved up on both sides and lie there, blocks fly and come down. {@code t} = ticks since the blade came by, it takes {@code over} ticks to the far end. */
    private static void ruin(MagicMesh m, float t, float over, float x, float z, float X, float Z, float big, int n, int seed, float left) {
        if (t < 0 || left < 0.03f) return; float dx = X - x, dz = Z - z, l = Math.max(0.1f, (float) Math.sqrt(dx * dx + dz * dz)), nx = -dz / l, nz = dx / l, way = (float) Math.atan2(dz, dx);
        for (int i = 0, c = m.some(n, n / 2); i < c; i++) { float f = (i + 0.8f * rnd(i, seed)) / c, q = t - over * f, s = i % 2 == 0 ? 1 : -1; if (q <= 0 || aside(x + dx * f) > 0.2f) continue; int turf = blend(0xFF46682A, 0xFF6E9440, rnd(i, seed + 1));
            if (rnd(i, seed + 10) < 0.25f) continue; float w = big * (0.14f + 0.40f * rnd(i, seed + 2) * rnd(i, seed + 11)), up = ease(q / 2.2f), tip = s * (0.35f + 0.75f * rnd(i, seed + 3)) * (up + 0.35f * sin(PI * clamp(q / 4))), o = s * (0.30f * big + w * 0.7f); clod(m, x + dx * f + nx * o, base + 0.02f + Math.abs(sin(tip)) * w * 0.8f * up, z + dz * f + nz * o, w, 0.10f * big, big * (0.14f + 0.42f * rnd(i, seed + 4)), way + 1.57f + 1.3f * (rnd(i, seed + 5) - 0.5f), -tip, turf, SOIL, left);
            for (int e = 0; e < 2; e++) { int j = i * 2 + e + 100; float v = big * (0.42f + 0.42f * rnd(j, seed + 6)), S = big * (0.06f + 0.13f * rnd(j, seed + 7) * rnd(j, seed + 7)), y = v * q - 0.045f * q * q, out = s * (0.25f + 0.17f * q * rnd(j, seed + 8)) * big; boolean lies = y < S; if (lies && q > 1 && e == 1) continue; float a = lies ? j : 0.3f * q + j; clod(m, x + dx * f + nx * out + 0.8f * (rnd(j, seed + 9) - 0.5f), base + Math.max(S * 0.8f, y), z + dz * f + nz * out, S, S, S, a, lies ? 0 : a * 0.8f, j % 3 == 0 ? SOIL : turf, SOIL, left); } }
    }
    /** Pale bands of air that go with a swing, along the points 0..n; {@code off} lifts them. */
    private static void swoosh(MagicMesh m, int n, float off, float half, float on) { if (on < 0.03f) return; for (int i = 0; i <= n; i++) { int k = i * 5; float f = i / (float) n; m.point(L[k], L[k + 1] + off, L[k + 2], half * f * (1.05f - f) * 3, alpha(0xFFF2E6E2, on * f)); } m.ribbon(SOFT, false, 0, 0.5f); }
    /** Dust and crumbs of soil thrown from a point. */
    private static void crumbs(MagicMesh m, float b, float x, float z, float dx, float dz, float far, int n, int seed) {
        if (b < 0) return; for (int i = 0; i < n; i++) { float v = rnd(i, seed), w = rnd(i, seed + 1) - 0.5f, g = b / (5 + 7 * v), y = 1.6f * v * g * (1 - g) * 4 * 0.7f; if (g >= 1) continue; float q = far * (0.3f + v) * ease(g), s = 0.035f + 0.05f * rnd(i, seed + 2), a = b * (0.4f + v) + i; int c = i % 3 == 0 ? 0xFF6E8E44 : SOIL;
            m.node(x + dx * q - dz * w * q - s * cos(a), base + 0.04f + y - s * sin(a), z + dz * q + dx * w * q, 0.5f, 0.5f, c); m.node(x + dx * q - dz * w * q + s * sin(a), base + 0.04f + y - s * cos(a), z + dz * q + dx * w * q + s, 0.5f, 0.5f, c); m.node(x + dx * q - dz * w * q - s * sin(a), base + 0.04f + y + s * cos(a), z + dz * q + dx * w * q - s, 0.5f, 0.5f, c); m.node(x + dx * q - dz * w * q + s * cos(a), base + 0.04f + y + s * sin(a), z + dz * q + dx * w * q, 0.5f, 0.5f, c); m.net(SOFT, false, 2); }
    }

    // ------------------------------------------------------------------ Black Divider: the anti-magic closes round the Demon-Slayer until the blade is many times its size; one sweep from right to left
    static final float DRAWN = 3.2f, THROUGH = 5.4f, TILT = 0.34f;
    /** Where the great blade points during the sweep: 0 = dead ahead, plus = right. */
    static float sweep(float t) { float f = clamp((t - DRAWN) / (THROUGH - DRAWN)); return mix(1.75f, -1.55f, f * f * (3 - 2 * f) * 0.5f + f * 0.5f); }
    private static float px, py, pz;
    private static void round(float a, float R) { px = cos(a) * R; py = 0.10f + sin(a) * R * TILT * (a < 0 ? 0.75f : 1); pz = sin(a) * R; }
    /** The blade of anti-magic round the sword in the hand. {@code far} = how long it is. */
    private static void great(MagicMesh m, float t, float far, float half, float left) {
        float s = first ? 1.35f : 0.55f, X = dir[0], Y = dir[1], Z = dir[2]; if (far < s + 0.2f || left < 0.03f) return;
        for (int i = 0; i <= 6; i++) { float d = mix(s, far, i / 6f); at(i, hand[0] + X * d, hand[1] + Y * d, hand[2] + Z * d, half * (0.55f + 0.45f * smooth(i / 2.5f)), left); }
        float ex = m.eye(0) - hand[0] - X * far / 2, ey = m.eye(1) - hand[1] - Y * far / 2, ez = m.eye(2) - hand[2] - Z * far / 2, lip = (Y * ez - Z * ey) * edge[0] + (Z * ex - X * ez) * edge[1] + (X * ey - Y * ex) * edge[2]; stroke(m, 6, 0.5f, 250, 216.5f, 311.5f, lip >= 0 ? 1 : -1, WHITE);
    }
    private static void divider(MagicMesh m, float t, float dur, float len, float p) {
        float grow = ease((t + 0.6f) / 3.4f), after = t - THROUGH, wane = smooth((after - 3.5f) / 6), far = mix(1.6f, len * 0.86f, grow) * (1 - 0.72f * wane), half = (0.30f + 0.78f * grow) * p / 2.4f * (1 - 0.55f * wane), a1 = sweep(t);
        if (t < DRAWN + 0.4f) for (int i = 0; i < 12; i++) {                    // black runs up the blade from the guard, licks lie down against it
            float q = frac(0.31f * t + rnd(i, 10)), d = mix(first ? 1.5f : 0.6f, far, q * 0.9f), o = (0.75f + 0.5f * rnd(i, 11)) * (1 - 0.6f * q) * (i % 2 == 0 ? 1 : -1) * half * 1.4f, x = hand[0] + dir[0] * d, y = hand[1] + dir[1] * d, z = hand[2] + dir[2] * d, h = d + 0.9f + 1.1f * q, e = 0.7f * o;
            lick(m, x + edge[0] * o, y + edge[1] * o, z + edge[2] * o, hand[0] + dir[0] * h + edge[0] * e, hand[1] + dir[1] * h + edge[1] * e, hand[2] + dir[2] * h + edge[2] * e, 0.10f + 0.08f * rnd(i, 12), i, 1 - smooth((q - 0.6f) * 2.5f)); }
        great(m, t, far, half * 1.15f, 1 - smooth((after - 5) / 6));
        if (t > DRAWN) {                                                        // the stroke it leaves in the air, seen broad from everywhere
            float b = Math.max(a1, -1.45f), open = after < 0 ? 0.55f * smooth((t - DRAWN) * 1.5f) : Math.max(0.55f * (1 - smooth(after - 5)), gape(after, 5.2f)); int N = 32;
            for (int i = 0; i <= N; i++) { float f = i / (float) N, a = mix(1.62f, b, f); round(a, len * 0.74f); at(i, px, py, pz, 1.55f * p / 2.4f * sin(PI * clamp(0.04f + 0.92f * f)) + 0.05f, 1 - 0.6f * smooth((after - 5) / 2)); }
            swoosh(m, N, 1.5f, 0.10f, 1 - smooth((after - 0.5f) / 3)); swoosh(m, N, -0.9f, 0.16f, 1 - smooth((after - 0.2f) / 3)); swoosh(m, N, 2.2f, 0.05f, 1 - smooth((after - 1) / 3));
            wound(m, N, open, t, 0.35f, 0.05f, -0.9f, 1.5f * p / 2.4f, 26, 400);
            for (int i = 0, n = m.some(26, 12); i < n; i++) {                   // what tears off: licks bent back along the way it went, then thin scraps
                float at = 1.5f - 2.9f * rnd(i, 20), b0 = DRAWN + (THROUGH - DRAWN) * (0.5f - at / 3.3f), q = (t - b0 - 0.4f - 2.5f * rnd(i, 21)) / 8; if (q <= 0 || q >= 1) continue; float R = len * (0.55f + 0.42f * rnd(i, 22)); round(at, R); float x = px, y = py + (1.3f * rnd(i, 23) - 0.8f) + 0.7f * q, z = pz + 1.1f * ease(q); float l = (0.9f + 0.9f * rnd(i, 24)) * (1 - 0.4f * q);
                if (i % 3 > 0) lick(m, x, y, z, x + 0.3f, y + l * (0.35f + 0.5f * q), z + l, 0.16f + 0.12f * rnd(i, 25), i, 1 - smooth((q - 0.25f) / 0.75f)); else scrap(m, x, y, z, 0.35f + 0.25f * q, i + q, i, SOOT, 1 - q); }
            ruin(m, t - 4.1f, 1.2f, cos(0.75f) * len * 0.80f, sin(0.75f) * len * 0.80f, cos(-1.05f) * len * 0.80f, sin(-1.05f) * len * 0.80f, 1.0f, 18, 440, 1 - smooth((t - dur + 6) / 5.5f)); float g = clamp((t - 4.4f) / 1.1f); if (g > 0) { float left = 1 - smooth((t - dur + 7) / 6.5f); float a = -0.42f, b0 = -1.25f; cut(m, cos(a) * len * 0.86f, sin(a) * len * 0.86f, cos(b0) * len * 0.80f, sin(b0) * len * 0.80f, 0.42f, g, left); crumbs(m, t - 4.8f, cos(-0.8f) * len * 0.84f, sin(-0.8f) * len * 0.84f, -0.35f, -0.94f, 2.6f, 16, 30); }
        }
    }

    // ------------------------------------------------------------------ Black Hurricane: he turns with the sword held out; every turn lays a torn black band round him, the bands widen, rise and fray
    /** How far he has turned: one turn in five ticks, so every blow of the spell is one pass of the blade. */
    static float turned(float t) { float s = Math.max(0, t), e = 40; return TAU / 5 * (s < 3 ? s * s / 6 : s < e ? s - 1.5f : e - 1.5f + 5 * (1 - (float) Math.exp(-(s - e) / 5))); }
    /** How the turn leans, a new way each time round. */
    static float lean(float g) { return 0.20f * sin(0.37f * g + 0.6f); }
    private static void hurricane(MagicMesh m, float t, float dur, float r) {
        float now = turned(t), stop = smooth((t - 40) / 7), end = smooth((t - 41) / 8), up = first ? 0.80f : 1.16f;
        for (int o = 0; o < 3; o++) {                                           // the newest turn: broad, black, just behind the blade
            float back = Math.min(now, (first ? 1.4f : o == 0 ? 3.9f : 3.1f) * (1 - 0.85f * stop)), R = o == 0 ? 2.35f : o == 1 ? 1.75f : 2.9f; int n = o == 0 ? 20 : 14; if (back < 0.3f) continue;
            for (int i = 0; i <= n; i++) { float f = i / (float) n, g = now - 0.12f - back * (1 - f); at(i, cos(g) * R, base + up + sin(g + 0.9f) * R * lean(now) * (first ? 0.6f : 1.6f) + (o == 1 ? -0.42f : o == 2 ? 0.40f : 0), -sin(g) * R, (o == 0 ? 0.52f : 0.24f) * (0.35f + 0.65f * f) * Math.min(1, 0.01f + 2.6f * (1 - f)) * Math.min(1, 0.01f + 2.4f * f), (0.60f + 0.40f * f) * (1 - stop)); }
            stroke(m, n, 1, 511, o == 0 ? 0.5f : 140.5f, o == 0 ? 95.5f : 211.5f, 1, WHITE); }
        for (int k = 0; k < 15; k++) {                                          // the turns before climb and widen: a funnel of torn bands, each with its own height and lean
            float born = 2.0f + 2.5f * k, q = (t - born) / 14; if (q <= 0 || q >= 1) continue; float w = frac(0.618f * k + 0.15f), y = 0.15f + 0.7f * w + (0.6f + 3.9f * w) * ease(q * 1.2f), R = (1.9f + 0.62f * y + 0.8f * q) * r / 4.6f, spin = turned(born) + 0.62f * t + 2.1f * k, tilt = 0.13f * (rnd(k, 41) - 0.5f) * 2, span = 4.9f - 1.4f * q, thin = first && y > 0.7f && y < 2.7f ? 0.3f : 1; int n = 24;
            for (int i = 0; i <= n; i++) { float f = i / (float) n, g = spin - span * (1 - f); at(i, cos(g) * R, Math.max(base + 0.25f, base + y + sin(g) * R * tilt + 0.26f * sin(2.6f * g + k) + 0.10f * sin(5 * g + k)), -sin(g) * R, thin * (0.40f + 0.42f * w) * (0.22f + 0.78f * smooth(1.4f * f)) * (0.70f + 0.42f * sin(7 * f + k)) * (0.01f + 0.99f * (float) Math.pow(Math.max(0, sin(PI * f)), 1.15f)) * (1 - 0.35f * q), smooth(q * 9) * (1 - 0.9f * smooth((q - 0.45f) / 0.55f)) * (1 - end)); }
            stroke(m, n, 1, 511, 140.5f, 211.5f, 1, WHITE); }
        if (!first) for (int i = 0; i < 8; i++) { float g = turned(t) * 0.35f + 0.785f * i, y = 0.75f + 0.75f * rnd(i, 57), on = smooth(t / 3) * (1 - end), R = 0.42f + 0.12f * sin(0.5f * t + i); scrap(m, cos(g) * R, base + y, -sin(g) * R, 0.17f + 0.10f * rnd(i, 58), g + i, i, BLACK, on); }      // torn pieces of it stay round his arms and body
        for (int i = 0, n = m.some(22, 10); i < n; i++) {                       // licks whipped off the bands
            float life = 6 + 5 * rnd(i, 50), c = t / life + rnd(i, 51), q = frac(c), g = 7 * rnd(i, 52 + (int) c) + 0.45f * t, R = 2.3f + (r - 2.2f) * q * (0.5f + 0.7f * rnd(i, 53)), y = 0.35f + 2.6f * rnd(i, 54) + 1.8f * q, on = smooth(t / 4) * (1 - end) * smooth(q * 6); if ((t - q * life) < 0) continue;
            float x = cos(g) * R, z = -sin(g) * R, l = 0.7f + 0.8f * rnd(i, 55); if (i % 3 > 0) lick(m, x, base + y, z, x + sin(g) * l + cos(g) * 0.4f, base + y + 0.35f * l, z + cos(g) * l - sin(g) * 0.4f, 0.13f + 0.13f * rnd(i, 56), i, on * (1 - smooth((q - 0.3f) / 0.7f))); else scrap(m, x, base + y, z, 0.25f + 0.30f * q, g, i, i % 2 == 0 ? SOOT : 0xFF574B4E, on * (1 - q)); }
        for (int i = 0; i < 7; i++) { float q = frac(t / 9 + i / 7f), g = 0.9f * i + 0.35f * t, R = 1.5f + (r - 1) * q, on = smooth(t / 3) * (1 - end); for (int k = 0; k <= 8; k++) { float a = g - 1.5f * (1 - k / 8f); at(k, cos(a) * R, base + 0.07f + 0.10f * k / 8f, -sin(a) * R, 0.20f * sin(PI * clamp(0.1f + 0.8f * k / 8f)), on * (0.9f - 0.8f * q)); } stroke(m, 8, 60, 400, 140.5f, 211.5f, 1, 0xFFB9A888); }      // the ground is swept
        if (t < 40) for (int i = 0; i < 4; i++) { float b = frac((t + 1.2f * i) / 5) * 5, g = turned(t - b); crumbs(m, b, cos(g) * 2.1f, -sin(g) * 2.1f, cos(g), -sin(g), 2, 4, 60 + i); }
    }

    // ------------------------------------------------------------------ Infinite Slash: from overhead, one straight cut that runs to the end; the air stands open for a moment
    static final float FALLS = 1.4f, DOWN = 2.8f;
    /** The lift of the katana during the cut: how far above straight ahead it points. */
    static float fall(float t) { float f = clamp((t - FALLS) / (DOWN - FALLS)); return mix(2.15f, -0.95f, f * f * (2 - f)); }
    private static void infinite(MagicMesh m, float t, float dur, float len, float p) {
        float run = clamp((t - 1.9f) / 3.6f), head = mix(1.6f, len, 1 - (1 - run) * (1 - run) * 0.6f - 0.4f * (1 - run)), after = t - 5.5f, shut = smooth((after - 2.2f) / 6), high = 9.0f * p / 1.6f;
        gather(m, t, smooth((t + 4) / 3) * (1 - smooth((t - FALLS - 0.3f) / 0.9f)), 1.7f, m.some(14, 8));
        float wet = smooth((t - FALLS) * 2) * (1 - smooth((t - DOWN) / 1.2f)); if (wet > 0) { for (int i = 0; i <= 5; i++) { float d = (first ? 0.75f : 0.35f) + 0.24f * i; at(i, hand[0] + dir[0] * d + edge[0] * 0.03f, hand[1] + dir[1] * d + edge[1] * 0.03f, hand[2] + dir[2] * d + edge[2] * 0.03f, 0.10f * (1 + 0.4f * wet), wet); } stroke(m, 5, 200, 500, 100.5f, 135.5f, 1, WHITE); }      // anti-magic lies thin on the edge
        if (t > FALLS && t < DOWN + 4.5f) {                                     // the way of the edge: over his head, down before him
            float a0 = 2.0f - 1.2f * smooth((t - DOWN) / 4), a1 = fall(t), left = 1 - 0.95f * smooth((t - DOWN - 0.4f) / 4); if (a0 - a1 > 0.1f) for (int o = 0; o < 2; o++) { float R = o == 0 ? 2.0f : 1.72f; for (int i = 0; i <= 14; i++) { float a = mix(a0, a1, i / 14f); at(i, 0.25f + cos(a) * R, Math.max(base + 0.1f, 0.05f + sin(a) * R), 0.02f, (o == 0 ? 0.20f : 0.10f) * (0.3f + 0.7f * i / 14f), left * (0.6f + 0.4f * i / 14f)); } stroke(m, 14, 1, 511, 100.5f, 135.5f, 1, WHITE); } }
        if (t < 1.9f) return;
        float open = after < 0 ? 0.35f + 0.65f * run : gape(after + 3, 7.0f), X = Math.min(head, 13); int n = 30;      // the cut itself: one standing line, bowed forward, that runs ahead; it stands open, then it claps shut
        for (int i = 0; i <= n; i++) { float f = i / (float) n, s = f * 1.18f - 0.18f; at(i, Math.max(1.6f, X - 0.18f * X * s * s), Math.max(base + 0.03f, 0.10f + (s > 0 ? s * high * (0.25f + 0.75f * X / 13) : s * 9)), 0, (0.18f + 0.075f * X) * sin(PI * clamp(0.05f + 0.90f * f)), 1); }
        wound(m, n, open, t, 0.55f, -0.8f, 0, 1.5f, 22, 480); ruin(m, t - 2.2f, 3.4f, 2.2f, 0, len, 0, 0.8f, 20, 520, 1 - smooth((t - dur + 6) / 5.5f));
        for (int o = 0; o < 5; o++) {                                           // dry strokes drawn out behind it, along its way
            float y = o == 0 ? 0.10f : o == 1 ? 0.62f : o == 2 ? 3.3f : o == 3 ? -1.05f : 1.45f, b = head - (0.6f + 0.09f * head) * (y > 0 ? y * y / high / high : 0.25f), a = mix(o == 0 ? 1.7f : 2.5f + 7 * rnd(o, 76), b, smooth((after - 0.4f - rnd(o, 77)) / 6)), left = 1 - 0.95f * smooth((after - rnd(o, 78)) / 5.5f); if (b - a < 0.5f || left < 0.05f || y > high) continue;
            for (int i = 0; i <= 10; i++) { float f = i / 10f; at(i, mix(a, b, f), y + 0.05f * sin(5 * f + o), 0, (o == 0 ? 0.24f : 0.17f) * (0.35f + 0.65f * f), left * (0.6f + 0.4f * f)); } stroke(m, 10, 1, 511, o % 2 == 0 ? 100.5f : 140.5f, o % 2 == 0 ? 135.5f : 211.5f, 1, WHITE); }
        cut(m, 1.6f, 0, head, 0, 0.30f * p / 1.6f, 1, 1 - smooth((t - dur + 6) / 5.8f));
        n = m.some(26, 12); for (int i = 0; i < n; i++) {                       // black that blows off the opened line
            float f = (i + rnd(i, 70)) / n, x = mix(2.2f, len, f), q = (t - 1.9f - 3.6f * f - 0.6f) / (6 + 3 * rnd(i, 71)); if (q <= 0 || q >= 1) continue; float side = i % 2 == 0 ? 1 : -1, y = base + 0.1f + 2.6f * rnd(i, 72) * rnd(i, 72), l = 0.6f + 0.7f * rnd(i, 73), z = side * (0.08f + 0.8f * ease(q) * rnd(i, 74));
            if (i % 4 > 0) lick(m, x, y, z, x - l * 0.7f, y + l * (0.5f + 0.4f * q), z + side * 0.2f, 0.12f + 0.08f * rnd(i, 75), i, 1 - smooth((q - 0.25f) / 0.75f)); else scrap(m, x, y + 0.6f * q, z, 0.28f, i, i, SOOT, 1 - q); }
        for (int k = 0; k < 5; k++) crumbs(m, t - 2.0f - 0.7f * k, 2.5f + (len - 3) * k / 4.5f, 0, k % 2 == 0 ? 0.2f : -0.2f, k % 2 == 0 ? 1 : -1, 1.3f, 5, 80 + k);
    }

    // ------------------------------------------------------------------ what the six moves share
    /** What the game tells: colour of the spell that was drunk or undone (0 = none), how far along the cut an ally stands, the places the tendrils reach for (x, y, z each). */
    static int drunk; static final float[] spared = {999, 999, 999, 999}, marks = {5.2f, 0.1f, -1.0f, 0.25f, -0.4f, 0.1f, 6.0f, 0.3f, 1.2f};
    /** How far his body has come on its way of {@code len}: the charge of the Black Meteorite, the Bull Thrust. */
    static float went(String page, float t, float len) { boolean bull = page.equals("bull_thrust"); float f = bull ? clamp((t - 1.4f) / 4.4f) : page.equals("black_meteorite") ? clamp((t - 1.4f) / 3.8f) : 0; return len * (bull ? 1 - (1 - f) * (1 - f) * (1 - 0.6f * f) : f * f * (1.8f - 0.8f * f)); }
    /** A tintable bundle of threads through the points 0..n. */
    private static void threads(MagicMesh m, int n, int i, int c) { stroke(m, n, 80 * (i % 6) + 2, 80 * (i % 6) + 78, 322, 398, 1, c); }
    /** Black that gathers for a cut from overhead: it hangs in from the upper rim of the picture and is drawn along the edge. k = how much, t runs. */
    private static void gather(MagicMesh m, float t, float k, float far, int n) {
        if (k < 0.03f) return;
        for (int i = 0; i < n; i++) {
            float q = frac(0.16f * t + rnd(i, 200)), z = far * (2 * (i + 0.5f) / n - 1) * (1 - 0.55f * q), l = (0.55f + 0.75f * rnd(i, 201)) * k * (0.7f + far * 0.12f);
            if (first) { float x = 2.5f + 0.5f * rnd(i, 202), y = 1.42f - 0.16f * Math.abs(z) - 0.10f * q; lick(m, x, y, z, x - 0.1f, y - l * (0.6f + 0.5f * q), z * 0.72f, 0.20f + 0.16f * rnd(i, 203), i, k * (1 - 0.8f * q * q)); }
            else { float a = TAU * i / n + 0.5f * t, d = 0.3f + 1.3f * rnd(i, 204), R = (far * 0.9f) * (1 - q) + 0.15f, x = hand[0] + dir[0] * d, y = hand[1] + dir[1] * d, zz = hand[2] + dir[2] * d; lick(m, x + cos(a) * R, y + 0.5f * R * sin(a * 1.7f) + 0.3f, zz + sin(a) * R, x + cos(a + 0.6f) * R * 0.45f, y + 0.05f, zz + sin(a + 0.6f) * R * 0.45f, 0.10f + 0.07f * far * rnd(i, 203), i, k * smooth(q * 5) * (1 - q * q)); }
        }
        for (int i = 0; i <= 5; i++) { float d = (first ? 0.7f : 0.3f) + 0.26f * i; at(i, hand[0] + dir[0] * d, hand[1] + dir[1] * d, hand[2] + dir[2] * d, (0.07f + 0.06f * far) * (0.5f + 0.5f * k), k); } stroke(m, 5, 40, 480, 462.5f, 509.5f, 1, WHITE);      // the edge itself runs black
    }

    // ------------------------------------------------------------------ Black Slash, Demon-Dweller: the sword drinks the spell, then throws it out again as one torn black cut
    static final float THROWN = 4.6f, SWUNG = 6.0f;
    /** The way of the blade: from over the right shoulder across to the lower left. 0 = dead ahead. */
    static float across(float t) { float f = clamp((t - THROWN) / (SWUNG - THROWN)); return mix(2.0f, -1.25f, f * f * (2 - f)); }
    private static void slash(MagicMesh m, float t, float dur, float len, float p) {
        float sip = clamp(t / THROWN), full = smooth((t - THROWN + 1.6f) / 1.5f) * (1 - smooth((t - SWUNG) / 1.5f)), wy = 0.76f, wz = 0.65f, s0 = first ? 0.8f : 0.45f;
        if (full > 0.03f) { for (int i = 0; i <= 6; i++) { float d = s0 + (2.15f - s0) * i / 6f; at(i, hand[0] + dir[0] * d, hand[1] + dir[1] * d, hand[2] + dir[2] * d, (0.10f + 0.30f * full) * (0.5f + 0.5f * sin(PI * i / 6f)), full); } stroke(m, 6, 1, 511, 462.5f, 509.5f, 1, WHITE); }      // the blade swells with what it drank
        if (drunk != 0 && t < THROWN + 1) for (int i = 0, n = m.some(13, 8); i < n; i++) {      // the spell is unwound into threads that run round the blade and turn black in it
            float b = 0.22f * i / n, q = clamp((sip - b) / 0.62f), on = smooth(q * 9) * (1 - smooth((q - 0.72f) / 0.28f)), up = 1.95f - 1.4f * q * q, a0 = 2.4f * i + 0.55f * t; if (on < 0.03f) continue;
            for (int k = 0; k <= 12; k++) { float f = k / 12f, d = up - 0.95f * (1 - f) * q, a = a0 + 5.5f * f, R = (0.62f * (1 - 0.75f * q) + 0.10f) * (0.35f + 0.65f * f), o = (1 - q) * f; at(k, hand[0] + dir[0] * d + edge[0] * R * cos(a) + 0.95f * o, hand[1] + dir[1] * d + edge[1] * R * cos(a) + R * 0.4f * sin(a), hand[2] + dir[2] * d + edge[2] * R * cos(a) + R * 0.6f * sin(a), 0.17f * sin(PI * clamp(0.06f + 0.9f * f)), on); }
            threads(m, 12, i, blend(drunk, i % 3 == 0 ? RED : BLACK, smooth((q - 0.35f) / 0.5f))); }
        for (int i = 0; i < 9 && t < THROWN; i++) { float q = frac(0.24f * t + rnd(i, 210)), d = 0.6f + 1.4f * rnd(i, 211), o = (i % 2 == 0 ? 1 : -1) * (0.30f + 0.25f * q); lick(m, hand[0] + dir[0] * d + edge[0] * o, hand[1] + dir[1] * d + edge[1] * o, hand[2] + dir[2] * d + edge[2] * o, hand[0] + dir[0] * (d + 0.5f) + edge[0] * o * 1.5f, hand[1] + dir[1] * (d + 0.5f) + 0.35f * q, hand[2] + dir[2] * (d + 0.5f) + edge[2] * o * 1.5f, 0.12f, i, full * (1 - q)); }
        if (t < THROWN) return;
        float a1 = across(t), old = 1 - 0.95f * smooth((t - SWUNG) / 3); if (old > 0.05f) for (int o = 0; o < 2; o++) { float R = o == 0 ? 2.05f : 1.6f, a0 = mix(1.75f, 0.2f, smooth((t - SWUNG) / 3)); if (a0 - a1 < 0.15f) continue; for (int i = 0; i <= 14; i++) { float a = mix(a0, a1, i / 14f); at(i, 0.3f + cos(a) * R, 0.05f + sin(a) * R * wy, 0.1f + sin(a) * R * wz, (o == 0 ? 0.34f : 0.16f) * (0.25f + 0.75f * i / 14f), old * (0.6f + 0.4f * i / 14f)); } stroke(m, 14, 1, 511, o == 0 ? 0.5f : 140.5f, o == 0 ? 95.5f : 211.5f, 1, WHITE); }
        float go = clamp((t - THROWN - 0.7f) / 6.2f), after = Math.max(0, t - THROWN - 6.9f), x = mix(1.7f, len, 0.25f * go + 0.75f * (1 - (1 - go) * (1 - go))) + 0.2f * after, big = (1.3f + 0.42f * x) * p / 1.3f, tear = 1 - 0.96f * smooth((after - 0.3f) / 6); if (go <= 0) return;
        int N = 30; for (int i = 0; i <= N; i++) { float f = i / (float) N, s = 2 * f - 1; at(i, x - 0.16f * big * s * s, Math.max(base + 0.03f, 0.05f - s * big * wy), -s * big * wz, (0.35f + 0.062f * x) * sin(PI * clamp(0.04f + 0.92f * f)), 1); }      // the cut that flies: open, burning, along the way of the blade; it grows until it crosses the whole view
        wound(m, N, after > 0 ? gape(after + 3, 5.0f) : 0.45f + 0.55f * go, t, 0.35f, -0.65f, -0.60f, 0.7f + 0.045f * x, 22, 560); ruin(m, t - 6.2f, 5, 3.2f, -1.6f, len, -2.4f, 0.75f, 16, 600, 1 - smooth((t - dur + 6) / 5.5f));
        for (int i = 0; i < 7; i++) {                                           // strokes drawn out behind it; the first ones still carry the colour of what it drank
            float s = 0.9f * (rnd(i, 215) - 0.5f), l = (2.0f + 3.5f * rnd(i, 216)) * go, on = tear * (1 - smooth((go - 0.75f) / 0.25f) * 0.6f); if (l < 0.3f) continue;
            for (int k = 0; k <= 7; k++) { float f = k / 7f; at(k, x - 0.4f - l * (1 - f), 0.05f - s * big * wy + 0.06f * sin(4 * f + i), -s * big * wz, (0.16f + 0.10f * rnd(i, 217)) * (0.25f + 0.75f * f), on * (0.55f + 0.45f * f)); }
            if (i < 3 && drunk != 0) threads(m, 7, i, blend(drunk, BLACK, smooth((go - 0.35f) / 0.6f))); else stroke(m, 7, 1, 511, 100.5f, 135.5f, i % 2 == 0 ? 1 : -1, WHITE); }
        for (int i = 0, n = m.some(16, 8); i < n; i++) { float s = 1.2f * (rnd(i, 220) - 0.5f), b = THROWN + 1 + 6.5f * rnd(i, 221), q = (t - b) / (4 + 3 * rnd(i, 222)); if (q <= 0 || q >= 1) continue; float X = mix(1.7f, len, clamp((b - THROWN - 0.7f) / 6.2f)) + 0.8f, y = 0.05f - s * big * wy, z = -s * big * wz, l = 0.7f + 0.6f * rnd(i, 223); if (i % 3 > 0) lick(m, X, y, z, X - l, y + 0.4f * l * q + 0.2f, z + 0.3f * s, 0.15f, i, 1 - smooth((q - 0.2f) / 0.8f)); else scrap(m, X, y + 0.4f * q, z, 0.3f + 0.2f * q, i + q, i, SOOT, 1 - q); }
        float g = clamp((t - 6.4f) / 4.5f); if (g > 0) cut(m, 3.0f, -1.5f, len * 0.95f, -1.9f, 0.20f, g, 1 - smooth((t - dur + 6) / 5.8f)); crumbs(m, t - 6.4f, 3.2f, -1.5f, 1, -0.2f, 3, 8, 226); crumbs(m, t - 9, 10, -1.7f, 1, 0.2f, 3, 8, 229);
    }

    // ------------------------------------------------------------------ Black Meteorite, Demon-Slayer: the black smells the magic, reaches for it and drags him along; at the end one rising cut
    static final float RISES = 5.0f, RISEN = 6.6f;
    /** The rising cut: from low on the right over the front to high on the left. */
    static float rise(float t) { float f = clamp((t - RISES) / (RISEN - RISES)); return mix(1.9f, -1.65f, f * 0.5f + 0.5f * f * f * (3 - 2 * f)); }
    private static void meteorite(MagicMesh m, float t, float dur, float len, float p) {
        float X = went("black_meteorite", t, len), k = X / len, after = Math.max(0, t - RISEN), reach = Math.min(len + 1.2f, X + (len * 0.75f) * ease(t / 1.6f)), hunt = smooth(t * 2) * (1 - smooth((t - 3.6f) / 0.9f));
        if (hunt > 0.03f) for (int i = 0; i < 6; i++) {                         // fingers of anti-magic that feel their way to the magic ahead
            float a = 1.05f * i + 1.3f * rnd(i, 231), R = (first ? 1.0f : 0.45f) * (0.8f + 0.7f * rnd(i, 232)), r = reach * (0.62f + 0.38f * rnd(i, 230)); if (r - X < 0.7f) continue;
            for (int q = 0; q <= 12; q++) { float f = q / 12f, w = (1 - f) * R + 0.50f * Math.min(1, (r - X) / 7) * sin(PI * f) * sin(5 * f + 2.3f * i + 0.9f * t) * (0.4f + 0.6f * f) + 0.12f; at(q, mix(X + (first ? 1.3f : 0.4f), r, f), 0.15f + sin(a) * w * 0.8f, cos(a) * w, 0.26f * (1 - 0.8f * f), hunt * (0.95f - 0.35f * f)); }
            stroke(m, 12, 1, 400, 100.5f, 135.5f, i % 2 == 0 ? 1 : -1, WHITE); }
        float fly = smooth((t - 1.2f) / 1) * (1 - smooth((t - 5.2f) / 1.2f));
        if (fly > 0.03f) for (int i = 0, n = m.some(20, 12); i < n; i++) {      // the head of the comet: black that is pressed back round him
            float q = frac(0.45f * t + rnd(i, 235)), a = 2.4f * i, r0 = 0.25f + 0.75f * smooth(q * 1.6f), x = X + 1.7f - 3.0f * q, r1 = r0 + 0.35f; if (!first && q > 0.25f && q < 0.62f && sin(a) > -0.2f && cos(a) > 0) continue; if (first) break;
            lick(m, x, 0.05f + sin(a) * r0 * 1.0f, cos(a) * r0, x - 1.9f, 0.05f + sin(a) * r1 * 1.1f, cos(a) * r1, 0.26f + 0.14f * rnd(i, 236), i, fly * (1 - 0.7f * q)); }
        rush(m, t, X, fly); float tail = X * smooth((t - 4.2f) / 7) * 0.92f, tear = 1 - 0.96f * smooth((t - 5.2f) / 7);
        if (X - tail > 0.8f && tear > 0.05f) for (int o = 0; o < 8; o++) {      // the train behind it: broad in the middle, dry outside
            float a = 0.8f * o + 0.3f, r = o == 0 ? 0 : 0.45f + 0.50f * rnd(o, 238), x0 = tail + (o == 0 ? 0 : 3 * rnd(o, 239)), x1 = X - 0.1f - (o == 0 ? 0 : 0.8f * rnd(o, 240)); if (x1 - x0 < 0.6f) continue; int n = o == 0 ? 20 : 12;
            for (int q = 0; q <= n; q++) { float f = q / (float) n; at(q, mix(x0, x1, f), 0.05f + sin(a) * r * (1.4f - 0.6f * f) + 0.08f * sin(7 * f + o), cos(a) * r * (1.4f - 0.6f * f) + (o == 0 ? 0 : 0.10f * sin(5 * f + 2 * o)), (o == 0 ? 0.85f : 0.34f) * (0.15f + 0.85f * f), tear * (0.45f + 0.55f * f)); }
            stroke(m, n, 1, 511, o == 0 ? 0.5f : o % 2 == 0 ? 140.5f : 100.5f, o == 0 ? 95.5f : o % 2 == 0 ? 211.5f : 135.5f, sin(a) >= 0 ? 1 : -1, WHITE); }
        cut(m, 0.6f, 0.2f, len, 0.2f, 0.26f, k, 1 - smooth((t - dur + 7) / 6.5f)); for (int i = 0; i < 4; i++) crumbs(m, t - 1.6f - 0.9f * i, len * (0.04f + 0.24f * i), 0.2f, -0.6f, i % 2 == 0 ? 0.8f : -0.8f, 2.2f, 6, 245 + i);
        if (t > RISES) {                                                        // the cut: rises from the right, across the middle, to the upper left
            float b = rise(t);
            int N = 30; for (int i = 0; i <= N; i++) { float f = i / (float) N, a = mix(first ? 1.35f : 1.85f, b, f); at(i, len + cos(a) * 4.1f, Math.max(base + 0.05f, 0.45f - sin(a) * 4.1f * 0.62f), sin(a) * 4.1f, 0.85f * p / 1.8f * sin(PI * clamp(0.05f + 0.90f * f)), 1); }
            swoosh(m, N, 0.9f, 0.10f, 1 - smooth((after - 0.4f) / 3)); swoosh(m, N, -0.7f, 0.07f, 1 - smooth((after - 0.4f) / 3));
            wound(m, N, after <= 0 ? 0.6f : Math.max(0.6f * (1 - smooth(after - 5)), gape(after, 5)), t, 0.2f, 0.6f, -0.8f, 1.05f, 22, 640); ruin(m, t - 5.6f, 0.8f, len + 2.4f, 2.4f, len + 3.2f, -2.2f, 0.9f, 14, 680, 1 - smooth((t - dur + 6) / 5.5f));
            for (int i = 0, n = m.some(24, 12); i < n; i++) { float a = 1.6f - 3.1f * rnd(i, 250), q = (t - RISES - (1.9f - a) / 3.55f * 1.6f - 0.3f - 2 * rnd(i, 251)) / 7; if (q <= 0 || q >= 1) continue; float R = 3.0f + 1.4f * rnd(i, 252), x = len + cos(a) * R, y = 0.45f - sin(a) * R * 0.62f + 0.9f * (rnd(i, 253) - 0.5f) + 0.5f * q, z = sin(a) * R - 0.8f * ease(q), l = 0.8f + 0.8f * rnd(i, 254);
                if (i % 4 > 0) lick(m, x, y, z, x + 0.5f, y + l * 0.55f, z - l * 0.8f, 0.17f + 0.10f * rnd(i, 255), i, 1 - smooth((q - 0.25f) / 0.75f)); else scrap(m, x, y, z, 0.35f + 0.2f * q, i, i, SOOT, 1 - q); }
        }
    }

    /** Seen through his own eyes: dry strokes that rush past at the rim of the picture. */
    private static void rush(MagicMesh m, float t, float X, float on) {
        if (first && on > 0.03f) for (int i = 0; i < 12; i++) { float c = 0.5f * t + rnd(i, 265), q = frac(c), a = 2.4f * i + 5 * rnd(i, 267 + (int) c), R = 1.5f + 0.9f * rnd(i, 266), x = X + 7 - 6 * q; for (int j = 0; j <= 4; j++) { float f = j / 4f; at(j, x + 2.2f * f, sin(a) * R * 0.8f, cos(a) * R, 0.07f * sin(PI * clamp(0.1f + 0.8f * f)), on * smooth(q * 4)); } stroke(m, 4, 1, 511, 100.5f, 135.5f, 1, WHITE); }
    }

    // ------------------------------------------------------------------ Bull Thrust, both swords ahead: he is the projectile; two black horns grow over the points, the mane streams behind
    private static void bull(MagicMesh m, float t, float dur, float len, float p) {
        float X = went("bull_thrust", t, len), k = X / len, up = ease(t / 1.8f), stop = Math.max(0, t - 5.8f), lose = 2.6f * ease(stop / 5), left = 1 - 0.96f * smooth((stop - (first ? 3 : 0.6f)) / (first ? 8 : 6));
        for (int s = -1; s < 2; s += 2) if (left > 0.05f) for (int o = 0; o < 3; o++) {      // the horns: out from the shoulder, forward, and in to the point; when he stops they run on
            float w = o == 0 ? 0.42f : 0.15f, off = o == 0 ? 0 : o == 1 ? 0.30f : -0.28f; int n = 16, near = first ? 4 : 0;
            for (int i = 0; i <= n; i++) { float f = near / 16f + (1 - near / 16f) * i / n, g = f * up; at(i, X + lose - 0.5f + 4.6f * g - (o == 0 ? 0 : 0.4f), -0.30f + 0.10f * off + 1.0f * g * g - 0.25f * sin(PI * g) + (o == 0 ? 0 : off * 0.4f), s * (0.55f * (1 - g) + (2.0f + off) * sin(PI * (float) Math.pow(g, 0.7f))), w * p / 1.4f * (float) Math.pow(1 - f, 0.55f) * (0.5f + 0.5f * smooth(f * 5)) + 0.015f, left * (0.9f + 0.1f * f)); }
            stroke(m, n, 60, 480, o == 0 ? 462.5f : 140.5f, o == 0 ? 509.5f : 211.5f, s, WHITE); }
        if (stop > 0 && stop < 13) for (int s = -1; s < 2; s += 2) {           // both points go in: two cuts, one across the other, stand open in front of him
            float out = ease(clamp((stop - (s < 0 ? 0 : 1.2f)) / 1.6f)), shut = 1 - smooth((stop - 5) / 7), R = 3.3f * out; if (out < 0.05f) continue;
            for (int i = 0; i <= 16; i++) { float f = i / 8f - 1; at(i, X + 5.4f - 0.9f * f * f, 0.35f + 0.66f * f * R, s * 0.9f * f * R, 0.62f * sin(PI * clamp(0.04f + 0.46f * (f + 1))), shut); } wound(m, 16, (0.25f + 0.75f * out) * shut, t, 0.9f, 0.2f, 0, 1.0f, 9, 880 + 20 * s); }
        float fly = smooth((t - 1.0f) / 1) * (1 - smooth((t - 5.8f) / 2));
        for (int i = 0, n = m.some(6, 4); i < n && fly > 0.03f; i++) {        // the mane: thick black tufts from the shoulders back
            float q = frac(0.40f * t + rnd(i, 260)), a = PI * (rnd(i, 261) * 1.5f - 0.25f), r0 = 0.45f + 0.3f * rnd(i, 262), x = X + 0.2f - 1.7f * q, l = 0.9f + 0.6f * rnd(i, 263); if (first) continue;
            lick(m, x, sin(a) * r0 * 0.9f, cos(a) * r0, x - l, sin(a) * (r0 + 0.35f) + 0.15f, cos(a) * (r0 + 0.25f), 0.15f + 0.08f * rnd(i, 264), i, fly * (1 - 0.65f * q)); }
        rush(m, t, X, fly);
        float tail = X * 0.95f * smooth((t - 3.6f) / 7), tear = 1 - 0.96f * smooth((t - 5.0f) / 7);
        if (X - tail > 0.8f && tear > 0.05f) for (int o = 0; o < 4; o++) {      // two clear lines, one from each horn, and a dry stroke beside each
            float s = o % 2 == 0 ? 1 : -1, z = s * (o < 2 ? 1.15f : 1.5f), y = o < 2 ? -0.10f : 1.5f * rnd(o, 269) - 0.7f, x0 = tail + (o < 2 ? 0 : 3.5f * rnd(o, 270)), x1 = X - (o < 2 ? 0.1f : 0.9f); if (x1 - x0 < 0.6f) continue;
            for (int q = 0; q <= 14; q++) { float f = q / 14f; at(q, mix(x0, x1, f), y + 0.05f * sin(6 * f + o), z * (1.15f - 0.15f * f), (o < 2 ? 0.24f : 0.09f) * (0.2f + 0.8f * f), tear * (0.5f + 0.5f * f)); } stroke(m, 14, 1, 511, o < 2 ? 0.5f : 140.5f, o < 2 ? 95.5f : 211.5f, 1, WHITE); }
        for (int s = -1; s < 2; s += 2) { cut(m, 0.8f, s * 0.62f, len + 0.6f, s * 0.55f, 0.20f, k, 1 - smooth((t - dur + 7) / 6.5f)); for (int i = 0; i < 4; i++) crumbs(m, t - 1.6f - 0.9f * i, len * (0.1f + 0.25f * i), s * 0.7f, -0.3f, s, 1.9f, 5, 270 + i); }
        for (int i = 0, n = m.some(18, 9); i < n; i++) { float q = (stop - 0.6f - 2.2f * rnd(i, 280)) / 7; if (q <= 0 || q >= 1) continue; float s = i % 2 == 0 ? 1 : -1, f = rnd(i, 281), x = X + 0.5f + 5 * f, y = -0.2f + 0.8f * f + 0.6f * q, z = s * (1.1f - 0.7f * f), l = 0.7f + 0.7f * rnd(i, 282); if (i % 4 > 0) lick(m, x, y, z, x - 0.3f * l, y + 0.6f * l, z + s * 0.6f * l, 0.16f, i, 1 - smooth((q - 0.2f) / 0.8f)); else scrap(m, x, y, z, 0.35f, i, i, SOOT, 1 - q); }
    }

    // ------------------------------------------------------------------ Causality Break, Demon-Destroyer: tendrils from the blade take hold of what a spell has done, and it runs backwards
    static final float HOLD = 3.4f, BACK = 13;
    /** The colours of what is drawn out: his own ill, the foe's gift. */
    private static final int MINE = 0xFF5A62FF, HIS = 0xFFE6A83A;
    /** One wavy column from x y z over to X Y Z, black, its rim and its grains in the colour of the effect; the part from..to of it is there. */
    private static void column(MagicMesh m, float x, float y, float z, float X, float Y, float Z, float from, float to, float high, int i, float t, int c) {
        float l = (float) Math.sqrt((X - x) * (X - x) + (Z - z) * (Z - z)), nx = -(Z - z) / Math.max(0.3f, l), nz = (X - x) / Math.max(0.3f, l); rim = c; int n = 18;
        for (int q = 0; q <= n; q++) { float g = q / (float) n, f = mix(from, to, g), s = smooth(f), b = sin(PI * Math.min(1, f * 1.05f)), w = 0.20f * sin(13 * f - 0.75f * t + 2 * i) * Math.min(1, 4 * f) * (1 - 0.6f * f); at(q, mix(x, X, s * f) + nx * w, Math.max(base + 0.08f, mix(y, Y, f) + b * high), mix(z, Z, s * f) + nz * w, mix(0.21f, 0.09f, f) * (0.8f + 0.35f * sin(9 * f + i + 0.5f * t)) * Math.min(1, 0.05f + 6 * g) * Math.min(1, 0.05f + 6 * (1 - g)) * (first ? 0.55f : 1), 1); }
        stroke(m, n, 1, 511, 140.5f, 211.5f, i % 2 == 0 ? 1 : -1, WHITE);
        for (int q = 0; q < 9; q++) { int k = (2 + (q * 7 + (int) (t * 1.5f)) % (n - 3)) * 5; float a = 2.4f * q + 0.3f * t, R = L[k + 3] * 1.5f + 0.05f; m.sprite(SOFT, false, L[k] + nx * cos(a) * R, L[k + 1] + sin(a) * R, L[k + 2] + nz * cos(a) * R, 0.035f + 0.03f * rnd(q, 291), 0, alpha(blend(c, WHITE, 0.25f), 0.9f)); }      // grains
    }
    private static void causality(MagicMesh m, float t, float dur, float p) {
        float wet = smooth(t / 2) * (1 - smooth((t - 15) / 5)), s0 = first ? 0.75f : 0.4f;
        if (wet > 0.03f) { for (int i = 0; i <= 6; i++) { float d = s0 + (2.0f - s0) * i / 6f; at(i, hand[0] + dir[0] * d, hand[1] + dir[1] * d, hand[2] + dir[2] * d, 0.17f * (0.6f + 0.4f * sin(PI * i / 6f)) * (0.4f + 0.6f * wet), wet * 0.8f); } stroke(m, 6, 1, 511, 462.5f, 509.5f, 1, WHITE); }
        if (t > 1.8f && t < 8) { float a1 = mix(-1.5f, 1.25f, smooth((t - 1.8f) / 1.6f)), a0 = mix(-1.45f, 1.1f, smooth((t - 3.6f) / 3.5f)), left = 1 - 0.95f * smooth((t - 3.6f) / 3.8f); if (a1 - a0 > 0.15f) for (int o = 0; o < 2; o++) { float R = o == 0 ? 2.3f : 1.8f; for (int i = 0; i <= 14; i++) { float f = i / 14f, a = mix(a0, a1, f); at(i, cos(a) * R, 0.05f + 0.16f * sin(a) * R + (o == 0 ? 0 : -0.35f), sin(a) * R, (o == 0 ? 0.30f : 0.15f) * (0.2f + 0.8f * f), left * (0.6f + 0.4f * f)); } stroke(m, 14, 1, 511, o == 0 ? 0.5f : 140.5f, o == 0 ? 95.5f : 211.5f, -1, WHITE); } }      // one level cut from left to right opens it
        if (first) wide = 0.028f;
        for (int i = 0; i < 6; i++) {                                           // the effect itself, drawn out of the body: thick wavy columns that stand up, bend over and are swallowed by the blade
            int k = i % 3 * 3; float out = ease((t - 3.4f - 0.5f * i) / 4.5f), in = smooth((t - BACK + 1 - 0.3f * i) / 3.2f), d = 0.9f + 0.22f * i; if (out <= 0.03f || in >= 0.97f) continue;
            if (first && marks[k] < 1.5f) { if (i < 4) column(m, 2.1f, -1.45f, 1.5f + 0.2f * i, hand[0] + dir[0] * 1.3f, hand[1] + dir[1] * 1.3f, hand[2] + dir[2] * 1.3f, in, out, 0.35f, i, t, MINE); continue; }      // his own ill, seen by himself: it comes up from beside him
            column(m, marks[k] + 0.22f * cos(2.1f * i), marks[k + 1] - 0.35f + 0.28f * i % 0.9f, marks[k + 2] + 0.25f * sin(2.1f * i), hand[0] + dir[0] * d, hand[1] + dir[1] * d, hand[2] + dir[2] * d, in, out, 0.9f + 0.5f * rnd(i, 290), i, t, k == 0 ? MINE : HIS); }
        rim = 0xFFE01624;
        wide = 0.20f;
    }
    /** An effect that sits on a body: dark blotches all over it, their rims in the colour of the effect. {@code k} = how far they have spread. */
    private static final float[] FACE = new float[10];
    static void crust(MagicMesh m, float k, float p, int c, float t) {
        if (first && m.eye(0) * m.eye(0) + m.eye(2) * m.eye(2) < 2) return;
        for (int i = 0; i < 22; i++) { float q = smooth((clamp(k) - 0.5f * rnd(i, 300)) / 0.5f), a = 2.4f * i, y = 0.85f - 1.7f * (i + 0.5f) / 22, r = y > 0.45f ? 0.34f : y < -0.3f ? 0.24f : 0.38f, x = cos(a) * r * 0.75f, z = sin(a) * r * 1.3f, s = (0.07f + 0.10f * rnd(i, 301)) * q * p * (1 + 0.08f * sin(0.4f * t + i)), ex = m.eye(0) - x, ez = m.eye(2) - z; if (s < 0.02f || ex * cos(a) + ez * sin(a) < 0) continue;
            for (int o = 0; o < 2; o++) { float d = 0.015f + 0.02f * o, R = o == 0 ? 1.35f * s : s; m.facing(x * p + d * ex, y * p, z * p + d * ez, FACE); for (int j = 0; j <= 8; j++) { float g = 0.7854f * j, w = R * (0.62f + 0.55f * rnd(j % 8, 303 + i)), A = cos(g) * w, B = sin(g) * w * 1.25f; int e = o == 0 ? alpha(c, 0.15f) : BLACK; m.node(x * p + d * ex + FACE[3] * A + FACE[6] * B, y * p + FACE[4] * A + FACE[7] * B, z * p + d * ez + FACE[5] * A + FACE[8] * B, 0.5f, 0.5f, e); m.node(x * p + d * ex, y * p, z * p + d * ez, 0.5f, 0.5f, o == 0 ? c : BLACK); } m.net(SOFT, false, 2); } }
    }
    /** Causality Break on one effect: the blotches draw together, what made them rises out of the body as wavy columns, backwards the way it once went in, and is gone. */
    private static void undo(MagicMesh m, float t, float dur, float p, int c) {
        base = -1; if (first && m.eye(0) * m.eye(0) + m.eye(2) * m.eye(2) < 2) return; float q = clamp(t / dur); crust(m, 1 - smooth(q / 0.7f), p, c, t);
        for (int i = 0; i < 4; i++) { float out = ease((q - 0.04f * i) / 0.45f), in = smooth((q - 0.35f - 0.05f * i) / 0.5f), a = 1.57f * i + 0.6f; if (out > 0.03f && in < 0.97f) column(m, 0.2f * cos(a), -0.3f + 0.25f * i, 0.24f * sin(a), 0.75f * cos(a), 2.0f + 0.3f * i, 0.8f * sin(a), in, out, 0.25f, i + 3, t, c); }
        rim = 0xFFE01624;
    }

    // ------------------------------------------------------------------ Infinite Slash Equinox: the largest cut there is; it goes round whoever he will not harm
    static final float LATE = 2.9f;                                            // the same fall of the katana as Infinite Slash, so much later
    /** How far the cut bends aside at x to pass an ally. */
    private static float aside(float x) { float b = 0; for (int i = 0; i < spared.length; i++) b = Math.max(b, 1 - smooth(Math.abs(x - spared[i]) / 2.0f)); return b; }
    private static void equinox(MagicMesh m, float t, float dur, float len, float p) {
        float cutAt = FALLS + LATE, k = smooth(t / 2.8f) * (1 - smooth((t - cutAt - 0.4f) / 1.1f)), run = clamp((t - cutAt - 0.5f) / 4.6f), head = mix(1.7f, len, 0.55f * run + 0.45f * run * run), after = t - cutAt - 5.1f, high = 19 * p / 2.5f; gather(m, t, k, 3.4f, m.some(26, 14));
        if (t < cutAt + 0.5f && t > 0.4f) for (int i = 0; i < 9; i++) { float q = frac(0.22f * t + rnd(i, 310)), a = 0.7f * i + 0.2f, R0 = 5.5f * (1 - q) + 0.7f; for (int j = 0; j <= 8; j++) { float f = j / 8f, R = R0 + 1.6f * (1 - f), b = a + 0.35f * f; at(j, cos(b) * R, base + 0.08f, sin(b) * R, 0.20f * sin(PI * clamp(0.08f + 0.86f * f)), k * smooth(q * 5) * (1 - 0.7f * q)); } stroke(m, 8, 1, 511, 140.5f, 211.5f, 1, WHITE); }      // it is drawn in over the ground from all sides
        float T = t - LATE; if (T > FALLS && T < DOWN + 5) { float a0 = 2.0f - 1.2f * smooth((T - DOWN) / 5), a1 = fall(T), left = 1 - 0.95f * smooth((T - DOWN - 0.6f) / 4.4f); if (a0 - a1 > 0.1f) for (int o = 0; o < 3; o++) { float R = o == 0 ? 2.6f : o == 1 ? 2.0f : 3.2f; for (int i = 0; i <= 16; i++) { float f = i / 16f, a = mix(a0, a1, f); at(i, 0.25f + cos(a) * R, Math.max(base + 0.1f, 0.05f + sin(a) * R), 0.02f, (o == 0 ? 0.46f : 0.18f) * (0.2f + 0.8f * f), left * (0.6f + 0.4f * f)); } stroke(m, 16, 1, 511, o == 0 ? 0.5f : 140.5f, o == 0 ? 95.5f : 211.5f, 1, WHITE); } }
        if (run <= 0) return;
        int n = 34;
        float X = Math.min(head, 24), near = aside(X); for (int i = 0; i <= n; i++) { float f = i / (float) n, s = f * 1.12f - 0.12f; at(i, Math.max(1.7f, X - 0.16f * X * s * s), Math.max(base + 0.03f, 0.10f + (s > 0 ? s * high * (0.22f + 0.78f * X / 24) : s * 14)), 0, (0.22f + 0.085f * X) * sin(PI * clamp(0.05f + 0.90f * f)) * (1 - 0.75f * near * (1 - smooth(f * 5 - 0.6f))), 1); }      // the front: a standing wound far higher than houses; at an ally it is drawn in to a hair
        wound(m, n, after < 0 ? 0.35f + 0.65f * run : gape(after + 3, 8.5f), t, 0.6f, -0.75f, 0, 2.6f, 22, 720);
        float open = after < 0 ? 0.4f + 0.6f * run : gape(after + 3, 8.5f), far = Math.min(head, 22), wide = 0.30f + 0.62f * ease(run * 2); if (open > 0.03f) {      // and across it the crescent itself, from one side of the sky to the other: it grows as it goes, so it never looks smaller
            for (int i = 0; i <= 30; i++) { float f = i / 15f - 1, z = f * wide * far; at(i, far * (1 - 0.34f * f * f), Math.max(base + 0.06f, 0.35f + 0.13f * far + 0.42f * z), z, 0.066f * far * (float) Math.pow(1 - f * f * 0.98f, 0.8f), 1); } wound(m, 30, open, t, 0.8f, 0.45f, 0, 2.2f, 16, 740); } ruin(m, t - cutAt - 0.7f, 4.6f, 2.6f, 0, len, 0, 1.25f, 34, 760, 1 - smooth((t - dur + 8) / 7.5f));
        for (int o = 0; o < 10; o++) {                                          // the opened way behind it: strokes at uneven heights, those below bend round the allies
            float y = o < 3 ? base + 0.35f + 0.62f * o : 1.1f + (high - 2) * rnd(o, 320) * (0.35f + 0.65f * o / 10f), b = head - (0.6f + 0.10f * head) * (y > 0 ? y * y / high / high : 0.25f) - 0.2f, a = mix(o < 3 ? 1.7f + o : 3 + 13 * rnd(o, 321), b, smooth((after + 0.2f - 1.5f * rnd(o, 322)) / 7)), left = 1 - 0.96f * smooth((after - 1.5f * rnd(o, 323)) / 6), s1 = o % 2 == 0 ? 1 : -1; if (b - a < 0.8f || left < 0.05f) continue; int N = o < 3 ? 34 : 14;
            for (int i = 0; i <= N; i++) { float f = i / (float) N, x = mix(a, b, f); at(i, x, y + 0.08f * sin(6 * f + o) + (o < 3 ? 0 : (f - 0.6f) * 3.2f * (rnd(o, 325) - 0.45f)), o < 3 ? s1 * 0.75f * aside(x) : 0, (o < 3 ? 0.30f : 0.26f + 0.18f * rnd(o, 324)) * (0.3f + 0.7f * f), left * (0.55f + 0.45f * f)); } stroke(m, N, 1, 511, o % 3 == 0 ? 0.5f : 140.5f, o % 3 == 0 ? 95.5f : 211.5f, 1, WHITE); }
        float shut = 1 - smooth((t - dur + 8) / 7.5f), from = 1.6f; for (int i = 0; i <= spared.length; i++) { float to = Math.min(len, i < spared.length ? spared[i] - 1.1f : len); if (to > from) cut(m, from, 0, to, 0, 0.75f * Math.min(1, (to - from) / 5 + 0.3f), clamp((head - from) / (to - from)), shut); if (i < spared.length) from = spared[i] + 1.1f; if (from > len) break; }      // the ground splits, but not under them
        n = m.some(46, 20); for (int i = 0; i < n; i++) {                       // black that is thrown up along the way
            float f = (i + rnd(i, 330)) / n, x = mix(2.6f, len, f), q = (t - cutAt - 0.8f - 4.6f * (float) Math.sqrt(f)) / (7 + 4 * rnd(i, 331)); if (q <= 0 || q >= 1 || aside(x) > 0.25f) continue; float side = i % 2 == 0 ? 1 : -1, y = base + 0.1f + 3.6f * rnd(i, 332) * rnd(i, 332) + 0.5f * q, l = (0.9f + 1.4f * rnd(i, 333)) * (0.8f + 0.02f * x), z = side * (0.15f + 1.6f * ease(q) * rnd(i, 334));
            if (i % 4 > 0) lick(m, x, y, z, x - l * 0.5f, y + l * (0.7f + 0.4f * q), z + side * 0.45f, 0.20f + 0.14f * rnd(i, 335), i, 1 - smooth((q - 0.25f) / 0.75f)); else scrap(m, x, y + q, z, 0.28f, i, i, SOOT, 1 - q); }
        for (int i = 0; i < 8; i++) { float x = 2.6f + 5.5f * i; if (aside(x) < 0.1f) crumbs(m, t - cutAt - 0.8f - 0.6f * i, x, 0, 0.1f, i % 2 == 0 ? 1 : -1, 2.6f, 7, 340 + i); }
    }

    // ------------------------------------------------------------------ Black Asta: what the form does to the air round him; the black on the body, the horn and the wing are a layer of the player
    /** How far the black has run over the body, how far the horn has grown, how far the wing stands open. */
    static float runs(float t) { return smooth((t - 1) / 12); }
    static float horn(float t) { float f = clamp((t - 8) / 5); return f + 0.18f * sin(PI * f); }
    static float wing(float t) { float f = clamp((t - 13.5f) / 3.2f); return ease(f) + 0.22f * sin(PI * clamp((t - 14.5f) / 6)) * smooth(f); }
    private static void blackForm(MagicMesh m, float t, float dur, float r) {
        float on = 1 - smooth((t - dur + 8) / 8), boil = smooth(t / 3) * (1 - smooth((t - 15) / 4)), burst = clamp((t - 14) / 9);
        for (int i = 0, n = m.some(16, 9); i < n && boil > 0.03f; i++) {        // it boils up out of the ground beside him and closes in from the right
            float q = frac(0.13f * t + rnd(i, 350)), a = 1.1f + 2.4f * rnd(i, 351), R = (first ? 1.7f : 0.70f) + 0.9f * rnd(i, 352) * (1 - 0.6f * q), x = cos(a) * R, z = sin(a) * R, y = base + 0.1f + 1.2f * q, l = 0.7f + 0.8f * rnd(i, 353); lick(m, x, y, z, x * 0.72f + 0.1f, y + l, z * 0.72f, 0.18f + 0.12f * rnd(i, 354), i, boil * smooth(q * 5) * (1 - 0.8f * q)); }
        for (int i = 0; i < 6; i++) { float a = 1.05f * i + 0.5f * rnd(i, 355), l = 1.5f + 1.3f * rnd(i, 356); cut(m, cos(a) * 0.45f, sin(a) * 0.45f, cos(a + 0.12f) * l, sin(a + 0.12f) * l, 0.15f, smooth((t - 1 - 0.5f * i) / 5), 1 - smooth((t - 24 - i) / 8)); }      // the ground cracks under him
        if (burst > 0 && burst < 1) { for (int i = 0; i < 9; i++) { float a = 0.7f * i, R = 0.9f + 3.6f * ease(burst) * (0.7f + 0.4f * rnd(i, 360)); for (int k = 0; k <= 8; k++) { float f = k / 8f, b = a + 0.62f * f; at(k, cos(b) * R, base + 0.12f + 0.25f * burst, sin(b) * R, 0.30f * sin(PI * clamp(0.05f + 0.9f * f)), 1 - smooth((burst - 0.25f) / 0.7f)); } stroke(m, 8, 1, 511, 140.5f, 211.5f, 1, WHITE); } for (int i = 0; i < 6; i++) crumbs(m, t - 14 - 0.2f * i, cos(i) * 0.8f, sin(i) * 0.8f, cos(i), sin(i), 2.6f, 5, 362 + i); }      // the wing beats open: the dust is swept off in torn arcs
        float idle = smooth((t - 6) / 10) * on; if (idle > 0.03f) for (int i = 0, n = m.some(14, 7); i < n; i++) {      // from then on thin black runs off his right side, upwards and back
            float life = 8 + 7 * rnd(i, 370), c = t / life + rnd(i, 371), q = frac(c); int g = (int) c; float a = rnd(i, 372 + g), z = 0.30f + 0.42f * rnd(i, 373 + g), y = base + 0.5f + 1.35f * a, x = -0.18f - 0.2f * rnd(i, 374 + g), l = 0.35f + 0.45f * rnd(i, 375 + g); if (first) { x += 0; if (y > base + 1.1f) continue; } lick(m, x - 0.5f * q, y + 0.4f * q, z + 0.2f * q, x - 0.5f * q - l * 0.8f, y + 0.4f * q + l, z + 0.35f * q, 0.09f + 0.05f * rnd(i, 376), i, idle * smooth(q * 5) * (1 - smooth((q - 0.3f) / 0.7f))); }
    }

    // ------------------------------------------------------------------ magic that was touched: it does not burst; the colour leaves it, it falls apart into threads and is gone
    static void out(MagicMesh m, float t, float dur, float p, int c) {
        float q = clamp(t / dur), grey = smooth(q * 4.5f), open = ease(q * 1.3f);
        for (int i = 0, n = m.some(15, 9); i < n; i++) {                       // the skin of it peels off in slivers, first in its own colour, then as ash that sinks
            float w = rnd(i, 90), a = 2.4f * i, h = 1 - 2 * (i + 0.5f) / n, k = (float) Math.sqrt(1 - h * h), R = p * (0.70f + 1.1f * open * (0.35f + w)), s = p * (0.55f + 0.3f * w) * (first ? clamp((float) Math.sqrt(m.eye(0) * m.eye(0) + m.eye(1) * m.eye(1) + m.eye(2) * m.eye(2)) / 6.5f) : 1), left = 1 - smooth((q - 0.12f - 0.40f * w) / 0.45f); int tone = blend(c, i % 3 == 0 ? BLACK : i % 3 == 1 ? 0xFF4C4346 : 0xFF6A6064, grey);
            card(m, cos(a) * k * R * 0.6f, h * R * 0.8f - 1.1f * p * q * q * (0.4f + w), sin(a) * k * R, s * (1 + 0.5f * open), s * (1 - 0.65f * open), a + 0.9f * q * (w - 0.5f), 80 * (i % 6), 320, 80, 80, blend(tone, night, 0.8f * dusk * grey), left); }
        for (int i = 0; i < 6; i++) { float a = 1.05f * i + rnd(i, 91), l = p * (0.8f + 0.7f * rnd(i, 92)) * ease(q * 2.5f); if (q < 0.6f) lick(m, cos(a) * p * 0.35f, sin(a) * p * 0.35f, 0.2f * p * (rnd(i, 93) - 0.5f), cos(a) * (l + 0.35f * p), sin(a) * (l + 0.35f * p), 0.5f * p * (rnd(i, 93) - 0.5f), 0.15f * p, i, 1 - smooth((q - 0.08f) / 0.5f)); }      // anti-magic eats out of the middle
    }

    // ------------------------------------------------------------------ the points of a ring round him, from angle a0 to a1; its height wavers
    private static void ring(int n, float a0, float a1, float R, float y, float sway, float half, float left, int seed) { for (int i = 0; i <= n; i++) { float f = i / (float) n, a = mix(a0, a1, f); at(i, cos(a) * R, y + sway * sin(2 * a + seed), sin(a) * R, half * (0.75f + 0.25f * sin(3 * a + seed)) * (a1 - a0 > 6.2f ? 1 : 0.05f + 0.95f * sin(PI * f)), left); } }

    // ------------------------------------------------------------------ Dispelling Thrust: one straight stab; the point goes through the magic, and what it was made of flies off behind it in black rags
    private static void thrust(MagicMesh m, float t, float dur, float len) {
        hand[0] = 0.35f; hand[1] = -0.35f; hand[2] = 0.30f; dir[0] = 1; dir[1] = 0.04f; dir[2] = -0.03f; edge[0] = 0; edge[1] = -1; edge[2] = 0;
        float far = len + 0.7f, run = ease((t - 0.2f) / 1.5f), x0 = first ? 1.6f : 0.7f, tail = mix(x0, far * 0.8f, smooth((t - 4) / 7)), X = mix(x0, far, run), left = 1 - smooth((t - 8) / (dur - 9)), e = t - 1.4f; gather(m, t, 1 - smooth((t - 0.8f) / 1.5f), 0.9f, m.some(8, 5));
        if (X - tail > 0.4f) { for (int i = 0; i <= 14; i++) { float f = i / 14f; at(i, mix(tail, X, f), -0.28f * (1 - f), 0.24f * (1 - f), 0.30f * (0.25f + 0.75f * smooth(3 * f)) * (float) Math.pow(1 - f, 0.45f) + 0.01f, left); } wound(m, 14, Math.max(0.35f * smooth(t), gape(t - 0.4f, 6)), t, 0.9f, 0.1f, 0, 0.55f, 9, 700); }
        if (e < 0) return; for (int o = 0; o < 2; o++) { float R = (o == 0 ? 1.25f : 0.75f) * ease(e / 4) + 0.1f; for (int i = 0; i <= 16; i++) { float a = TAU * i / 16 + o; at(i, len - 0.2f - (o == 0 ? 0.12f : -0.25f) * e * 0.3f, R * sin(a), R * cos(a), 0.17f * (0.6f + 0.6f * rnd(i % 16, 702 + o)), left * (1 - smooth((e - 3) / 6))); } stroke(m, 16, 1, 511, 140.5f, 211.5f, 1, WHITE); }      // the magic bursts open round the point
        for (int i = 0, n = m.some(16, 9); i < n; i++) { float q = (e - rnd(i, 704)) / 11; if (q <= 0 || q >= 1) continue; float a = 2.4f * i, R = 0.2f + 1.5f * ease(q) * (0.5f + 0.6f * rnd(i, 705)), x = len + 1.1f * ease(q) * (rnd(i, 706) - 0.25f), y = R * sin(a) + 0.4f * q, z = R * cos(a); if (i % 3 == 0) scrap(m, x, y, z, 0.24f, i + q, i, SOOT, 1 - q); else lick(m, x, y, z, x + 0.35f, y + 0.55f * sin(a) + 0.15f, z + 0.55f * cos(a), 0.12f, i, 1 - smooth((q - 0.3f) / 0.7f)); }
        crumbs(m, e, len, 0, 1, 0, 1.8f, 7, 708); }

    // ------------------------------------------------------------------ Black Sweep: level from right to left, the whole half circle before him
    private static void level(MagicMesh m, float t, float dur, float len) {
        float R = len * 0.82f, b = mix(1.55f, -1.5f, smooth((t + 0.3f) / 2.8f)), e = t - 2.4f, left = 1 - smooth((t - 8) / (dur - 9)); int N = 24;
        for (int i = 0; i <= N; i++) { float f = i / (float) N, a = mix(1.6f, b, f); at(i, cos(a) * R, -0.30f + 0.10f * sin(a), sin(a) * R, 0.60f * sin(PI * clamp(0.04f + 0.92f * f)) + 0.03f, left); }
        swoosh(m, N, 0.75f, 0.08f, 1 - smooth(e / 3)); swoosh(m, N, -0.6f, 0.10f, 1 - smooth(e / 3)); wound(m, N, e < 0 ? 0.5f : Math.max(0.5f * (1 - smooth(e - 4)), gape(e, 4)), t, 0.3f, 0.1f, -0.85f, 0.9f, 16, 720);
        for (int i = 0, n = m.some(16, 9); i < n; i++) { float f = rnd(i, 730), a = 1.5f - 2.9f * f, q = (t - 0.4f - 2 * f) / 9; if (q <= 0 || q >= 1) continue; float d = R + 1.3f * ease(q) * rnd(i, 731), x = cos(a) * d, y = -0.3f + 0.6f * (rnd(i, 732) - 0.5f) + 0.6f * q, z = sin(a) * d - 0.7f * ease(q), l = 0.55f + 0.5f * rnd(i, 733); if (i % 3 > 0) lick(m, x, y, z, x + 0.3f, y + 0.4f * l, z - l, 0.14f, i, 1 - smooth((q - 0.3f) / 0.7f)); else scrap(m, x, y, z, 0.28f, i + q, i, SOOT, 1 - q); }
        crumbs(m, t - 1.2f, cos(0.8f) * R, sin(0.8f) * R, 0.7f, -0.7f, 2, 7, 736); crumbs(m, t - 2.2f, cos(-0.8f) * R, sin(-0.8f) * R, 0.4f, -0.9f, 2, 7, 739); }

    // ------------------------------------------------------------------ Black Guard: the broad blade across his body; the black runs out over both its ends and stands before him
    private static void guard(MagicMesh m, float t, float dur) {
        float up = ease((t + 0.6f) / 2.2f), left = 1 - smooth((t - dur + 9) / 8.5f), x = first ? 2.3f : 1.35f, lean = mix(1.5f, 0.72f, up), c = cos(lean), s = sin(lean), low = first ? 1.05f * smooth((t - 4) / 3) : 0;      // through his own eyes it sinks to the lower right once it stands, so that he sees what comes
        for (int o = 0; o < 3; o++) { float h = (o == 0 ? 1.55f : 1.25f) * up, off = o == 0 ? 0 : o == 1 ? 0.42f : -0.42f; for (int i = 0; i <= 14; i++) { float f = i / 14f, d = (2 * f - 1) * h; at(i, x + (o == 0 ? 0.05f : -0.05f) - 0.45f * d * d / 2.4f, -0.25f + d * s + off * c - low, d * c - off * s + low, (o == 0 ? 0.42f : 0.15f) * sin(PI * clamp(0.05f + 0.9f * f)), left); } if (o == 0) wound(m, 14, 0.75f * up * left, t, 0.75f, 0.25f, 0, 0.75f, 14, 750); else stroke(m, 14, 1, 511, 140.5f, 211.5f, o == 1 ? 1 : -1, WHITE); }
        for (int i = 0, n = m.some(14, 8); i < n; i++) { float q = frac(t / 9 + rnd(i, 760)), d = 2.6f * (rnd(i, 761) - 0.5f), on = up * left * smooth(q * 6) * (1 - q), y = -0.25f + d * s - low, z = d * c + low, X = x + 0.2f + 1.1f * q; if (i % 2 == 0) scrap(m, X, y + 0.4f * q, z, 0.20f, i + q, i, i % 4 == 0 ? BLACK : SOOT, on); else lick(m, X, y, z, X + 0.5f, y + 0.35f, z + 0.2f * (i % 4 - 2), 0.12f, i, on); }
        crumbs(m, t - 1, x, 0, 1, 0, 1.6f, 7, 764); }

    // ------------------------------------------------------------------ Ultimate, Null Zone. Winding up: black cracks run out from his feet, the magic of the whole place is drawn in along them
    private static void drains(MagicMesh m, float t, float dur, float r) {
        float k = clamp(t / (dur * 0.9f)), R = r * (0.12f + 0.88f * smooth(k)), left = clamp((dur - t) / 3), on = smooth(t / 4) * left;
        for (int i = 0; i < 9; i++) { float a = TAU * i / 9 + 0.3f * rnd(i, 770), l = R * (0.75f + 0.25f * rnd(i, 771)); for (int q = 0; q <= 12; q++) { float f = q / 12f, w = a + (q % 12 == 0 ? 0 : 0.30f * (rnd(q, 772 + i) - 0.5f)), d = mix(1.6f, l + 1.6f, f); at(q, cos(w) * d, base + 0.07f, sin(w) * d, 0.34f * (float) Math.pow(1 - f, 0.6f) + 0.02f, on); } stroke(m, 12, 1, 511, 140.5f, 211.5f, i % 2 == 0 ? 1 : -1, WHITE); }
        for (int o = 0; o < 3; o++) { float g = (0.05f + 0.06f * k) * t * (o == 1 ? -1 : 1) + 2 * o, d = Math.max(2.2f, R * (o == 0 ? 1 : o == 1 ? 0.68f : 0.38f)); ring(26, g, g + 4.9f, d, base + 0.35f + 0.25f * o, 0.14f, 0.38f - 0.06f * o, on, o); stroke(m, 26, 1, 511, o == 0 ? 0.5f : 140.5f, o == 0 ? 95.5f : 211.5f, 1, WHITE); }
        for (int i = 0, n = m.some(26, 13); i < n; i++) { float q = frac(t * 0.07f + rnd(i, 780)), a = TAU * (i + rnd(i, 781)) / n, d = i % 3 == 0 ? 2.2f : R, l = (0.7f + 1.5f * k) * (0.6f + 0.7f * rnd(i, 782)) * smooth(q * 4), x = cos(a) * d, z = sin(a) * d; lick(m, x, base + 0.05f + 0.6f * q, z, x + 0.3f * sin(a), base + l + 0.8f * q, z - 0.3f * cos(a), 0.22f * l, i, on * (1 - smooth((q - 0.45f) / 0.55f))); }
        for (int i = 0; i < 10; i++) { float c = t * 0.035f * (1 + k) + rnd(i, 785), q = frac(c), a = TAU * rnd(i, 786 + (int) c), d0 = Math.max(4, r * 0.95f) * (1 - q), y = base + 0.8f + 2.2f * rnd(i, 787) * (1 - q); for (int j = 0; j <= 6; j++) { float f = j / 6f, d = 1.8f + d0 + 2.4f * f * (1 - q), w = a + 0.10f * sin(5 * f + t * 0.3f); m.point(cos(w) * d, y + 0.15f * sin(4 * f + i), sin(w) * d, 0.09f * sin(PI * clamp(0.05f + 0.9f * f)), alpha(blend(i % 2 == 0 ? 0xFF9CC8F0 : 0xFFE6C878, 0xFFE01624, smooth((q - 0.45f) / 0.4f)), on * smooth(q * 5) * (1 - smooth((q - 0.85f) / 0.15f)))); } m.ribbon(SOFT, false, 0, 0.5f); }      // bright as it was cast, red when the black has it
    }
    /** Let go: one cut in all directions at once; behind it no magic is left, only rags that sink. */
    private static void nothing(MagicMesh m, float t, float dur, float r) {
        float R = Math.max(1.8f, r * ease(t / 8)), e = t - 8, left = 1 - smooth((t - dur + 20) / 19), y = base + 1.5f; ring(36, -PI, PI, R, y, 0.45f, 1.7f, left, 3); for (int i = 0; i <= 36; i++) { int q = i % 36; L[i * 5 + 1] += 0.5f * (rnd(q, 801) - 0.5f); L[i * 5 + 3] *= 0.6f + 0.8f * rnd(q, 802); }
        wound(m, 36, e < 0 ? 0.7f * smooth(t + 0.6f) : Math.max(0.12f, gape(e, 9)), t, 0, 0.75f, 0, 2.6f, 32, 800); if (e < 4) { ring(36, -PI, PI, R * 0.93f, y + 0.9f, 0.10f, 0.10f, 1 - smooth(e / 4), 5); stroke(m, 36, 1, 511, 100.5f, 135.5f, 1, WHITE); }
        for (int o = 0; o < 2; o++) { ring(36, o == 0 ? -PI : 0.7f, o == 0 ? PI : 5.4f, R * (o == 0 ? 0.985f : 0.6f), base + 0.08f, 0, o == 0 ? 0.42f : 0.5f, left * smooth(t / 3), 7 + o); stroke(m, 36, 1, 511, 140.5f, 211.5f, 1, WHITE); }
        for (int i = 0, n = m.some(34, 17); i < n; i++) { float d = r * (0.15f + 0.8f * rnd(i, 810)), a = 2.4f * i, q = (t - 8 * d / r) / (dur - 12); if (q <= 0 || q >= 1) continue; float x = cos(a) * d, z = sin(a) * d, h = base + (1.2f + 2.2f * rnd(i, 811)) * ease(q * 6) * (1 - 0.9f * q); if (i % 3 > 0) scrap(m, x + 0.4f * sin(0.15f * t + i), h, z, 0.34f + 0.2f * rnd(i, 812), 0.08f * t + i, i, i % 2 == 0 ? BLACK : SOOT, 1 - smooth((q - 0.6f) / 0.4f)); else lick(m, x, h, z, x + 0.5f * cos(a), h + 0.8f, z + 0.5f * sin(a), 0.2f, i, 1 - smooth(q * 1.6f)); }
        for (int i = 0; i < 6; i++) { float a = TAU * i / 6 + 0.4f; crumbs(m, t - 5, cos(a) * r * 0.7f, sin(a) * r * 0.7f, cos(a), sin(a), 3, 5, 820 + i); } }

    // ------------------------------------------------------------------ Demon-Dweller Sword, Flight: he is there already; what he flew on lies in the air as one flat black wake and is torn up from its beginning
    private static void flight(MagicMesh m, float t, float dur, float len) {
        float tail = len * 0.96f * smooth((t - 1.5f) / (dur - 5)), left = 1 - smooth((t - dur + 7) / 6.5f), lose = 1.4f * ease(t / 5), X = len - 0.3f; rush(m, t + 2, X, 1 - smooth(t / 3));
        if (X - tail > 0.5f) for (int o = 0; o < 6; o++) { float s = o == 0 ? 0 : (o % 2 == 0 ? 1 : -1) * (0.38f + 0.22f * (o / 2)), x0 = tail + (o == 0 ? 0 : 2 * rnd(o, 830)), x1 = X - 0.35f * Math.abs(s); if (x1 - x0 < 0.5f) continue; int n = o == 0 ? 20 : 12;
            for (int i = 0; i <= n; i++) { float f = i / (float) n; at(i, mix(x0, x1, f), -0.80f + 0.35f * Math.abs(s) + 0.07f * sin(6 * f + o + 0.3f * t), s * (1.5f - 0.6f * f), (o == 0 ? 0.42f : 0.17f) * (0.12f + 0.88f * f) * Math.min(1, 0.05f + 7 * (1 - f)), left * (0.45f + 0.55f * f)); } stroke(m, n, 1, 511, o == 0 ? 0.5f : o < 3 ? 140.5f : 100.5f, o == 0 ? 95.5f : o < 3 ? 211.5f : 135.5f, s >= 0 ? 1 : -1, WHITE); }
        if (first) { float go = ease(t / 9), w = 1 - smooth((t - 6) / 9);        // through his own eyes: what the sword pushed ahead flies on in front of him, a black wing to each side
            for (int s = -1; s < 2; s += 2) for (int o = 0; o < 3; o++) { float R = (1.5f + 2.6f * go) * (1 + 0.28f * o), y = -0.95f + 0.55f * o + 0.5f * go; for (int i = 0; i <= 12; i++) { float f = i / 12f; at(i, X + 2.4f + 6.5f * go - 0.7f * o - 1.9f * f * f, y + (0.9f + 0.3f * o) * f * f, s * (0.12f + R * f), (o == 0 ? 0.42f : 0.24f) * sin(PI * clamp(0.10f + 0.86f * f)), w); } stroke(m, 12, 1, 511, o == 0 ? 0.5f : 140.5f, o == 0 ? 95.5f : 211.5f, s, WHITE); }
            for (int i = 0, n = m.some(16, 9); i < n; i++) { float q = clamp((t - 5 * rnd(i, 850)) / 8), s = i % 2 == 0 ? 1 : -1, x = X + 1.8f + 7 * q, z = s * (0.7f + 2.2f * rnd(i, 851)), y = -0.9f + 1.7f * rnd(i, 852); if (q > 0 && q < 1) lick(m, x, y, z, x + 1.0f, y + 0.25f, z * 1.08f, 0.15f, i, smooth(q * 6) * (1 - smooth((q - 0.4f) / 0.6f))); } }
        if (!first) for (int s = -1; s < 2; s += 2) { for (int i = 0; i <= 8; i++) { float f = i / 8f; at(i, X + lose * (1 - 0.4f * f) - 1.5f * f * f, -0.75f + 0.25f * f, s * (0.12f + 1.15f * f), 0.24f * (1 - f) + 0.02f, left * (1 - smooth(t / 9))); } stroke(m, 8, 60, 480, 462.5f, 509.5f, s, WHITE); }      // the bow wave runs on without him
        for (int i = 0, n = m.some(18, 9); i < n; i++) { float f = rnd(i, 840), q = (t - 1.5f - 8 * f) / 8; if (q <= 0 || q >= 1) continue; float x = X * f, z = (i % 2 == 0 ? 1 : -1) * (0.3f + 0.7f * q), y = -0.75f + 0.9f * q * rnd(i, 841); if (i % 3 > 0) lick(m, x, y, z, x - 0.6f, y + 0.35f, z * 1.3f, 0.14f, i, 1 - smooth((q - 0.3f) / 0.7f)); else scrap(m, x, y, z, 0.26f, i + q, i, SOOT, 1 - q); }
        for (int i = 0; i < 3; i++) crumbs(m, t - 0.5f * i, len * (0.2f + 0.3f * i), 0, -0.4f, i % 2 == 0 ? 0.9f : -0.9f, 1.6f, 5, 845 + i); }

    // ------------------------------------------------------------------ Black Slash Barrage: five cuts leave the blade one across the other; each of them flies as fast as its blow
    private static final float[] TILTS = {0.55f, -0.65f, 1.25f, -0.10f, 0.95f};
    private static void barrage(MagicMesh m, float t, float dur, float len) {
        int k = Math.floorMod(SITE.shot, 5); float x = 2.0f + 1.8f * t, big = 3.0f * smooth((t + 1.5f) / 4), left = 1 - smooth((x - len + 1) / 6), c = cos(TILTS[k]), s = sin(TILTS[k]); if (left < 0.03f) return;
        for (int o = 0; o < 3; o++) { float y = o == 0 ? 0 : (o == 1 ? 0.5f : -0.55f) * big, l = Math.min(x - 1.7f, 3.2f - 0.7f * o); if (l < 0.3f) continue; for (int i = 0; i <= 8; i++) { float f = i / 8f; at(i, x - 0.3f - l * (1 - f), y * s, y * c, 0.13f * sin(PI * clamp(0.05f + 0.8f * f)), left * f); } stroke(m, 8, 1, 511, 100.5f, 135.5f, 1, WHITE); }
        for (int i = 0; i <= 14; i++) { float f = i / 14f, a = 2.5f * (f - 0.5f), u = big * sin(a) * 1.15f; at(i, x - 1.15f * (1 - cos(a)), u * s, u * c, 0.34f * big * sin(PI * clamp(0.03f + 0.94f * f)), left); } wound(m, 14, 0.7f * left, t, -0.9f, 0, 0, 0.75f, 7, 850 + 20 * k);
        for (int i = 0; i < 4; i++) { float q = frac(0.22f * t + 0.25f * i), a = 2.4f * i + k, y = 0.8f * big * sin(a); if (x - 2.6f * q < 2) continue; scrap(m, x - 2.6f * q, y * s, y * c, 0.18f, i + 3 * q, i + k, SOOT, left * (1 - q)); } }

    // ------------------------------------------------------------------ Magic-Negating Barrier: one full turn of the blade leaves a ring of black fire round him; spells end at it
    private static void barrier(MagicMesh m, float t, float dur, float r) {
        float turn = ease(t / 5) * TAU, left = 1 - smooth((t - dur + 9) / 8.5f), g = 0.05f * t; if (turn < 0.3f) return;
        for (int o = 0; o < 3; o++) { float d = r * (o == 0 ? 0.97f : o == 1 ? 1.02f : 0.93f), way = o == 1 ? -g : g; ring(34, way - turn, way, d, base + (o == 0 ? 0.55f : o == 1 ? 1.35f : 0.12f), 0.12f, o == 0 ? 0.50f : o == 1 ? 0.24f : 0.30f, left * (first && o == 1 ? 0.7f : 1), o * 2); stroke(m, 34, 1, 511, o == 0 ? 0.5f : 140.5f, o == 0 ? 95.5f : 211.5f, 1, WHITE); }
        for (int i = 0, n = m.some(30, 15); i < n; i++) { float f = (i + rnd(i, 870)) / n, a = g - f * TAU, q = frac(0.09f * t + rnd(i, 871)), l = (0.8f + 0.8f * rnd(i, 872)) * (0.4f + 0.6f * smooth(q * 3)), x = cos(a) * r * 0.97f, z = sin(a) * r * 0.97f; if (f * TAU > turn) continue; lick(m, x, base + 0.35f + 0.5f * q, z, x + 0.4f * sin(a), base + 0.6f + l + 0.6f * q, z - 0.4f * cos(a), 0.22f * l, i, left * smooth(q * 5) * (1 - smooth((q - 0.5f) / 0.5f))); }
        for (int i = 0; i < 12; i++) { float q = frac(0.025f * t + rnd(i, 880)), a = 2.4f * i - 0.6f * g, d = r * (0.9f + 0.15f * rnd(i, 881)); scrap(m, cos(a) * d, base + 0.6f + 2.2f * q, sin(a) * d, 0.22f, 3 * q + i, i, i % 2 == 0 ? BLACK : SOOT, left * smooth(t / 5) * smooth(q * 5) * (1 - q)); }
        for (int i = 0; i < 5; i++) { float a = -TAU * i / 5; crumbs(m, t - i * 0.8f, cos(a) * r, sin(a) * r, cos(a), sin(a), 1.4f, 5, 885 + i); } }
}
