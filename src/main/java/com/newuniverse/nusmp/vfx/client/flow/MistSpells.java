package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Mist Magic after Foyal Migusteau (hands of mist, unseen in his fog) and Nebra Silva (doubles, the forest of mist). Mist here is cold and lies in level layers; it is thick where one looks through its middle and gone at its rim. What stands in it is a flat dark figure, paler the further off. It never fades: it is pulled apart sideways, layer by layer. */
final class MistSpells extends MagicArt {
    private static final String[] PAGES = {"mist_prison", "mist_doubles", "sea_of_fog", "concealing_fog", "mist_bullets", "mist_ambush", "mist_veil", "ultimate_mist", "mist_step", "dew_needles", "rolling_fog", "chilling_haze", "vapor_lance", "morning_mist", "mist_cloak", "steam_ball"};
    static final int KIT = picture("magic_kit_mist"), OWN = picture("magic_own_mist");
    static final int WHITE = 0xFFDCE7EC, PALE = 0xFFB2C5CF, COLD = 0xFF859DAC, SLATE = 0xFF546C7C, DUSK = 0xFF30434F, NIGHT = 0xFF17232C;
    static final float TAU = 6.2832f, PI = 3.1416f;
    /** Where the strips of the see-through sheet begin: a bank from its foot up, thin layers, an even veil, threads that hang out of a dense line. */
    private static final float BANK = 0.0005f, WISP = 0.03175f, VEIL = 0.063f, TATTER = 0.09425f, STRIP = 0.03025f;
    /** A line through the world with its thickness; which way is broad on it (all 0 = round). */
    private static final float[] X = new float[24], Y = new float[24], Z = new float[24], R = new float[24], B = new float[3], Q = new float[20];
    private static final int[] C = new int[4];
    /** The hand in first person; null in the game until the limbs are handed over. */
    static float[] hand;
    @Override String[] pages() { return PAGES; }
    /** The tick of the hit for each page, -1 = the screen stays still. The Ultimate strikes with its release (60 ticks), not in its wind-up or its later swells. */
    private static final float[] HITS = {6, -1, 8, 8, 7.5f, 3, 4, 1, -1, -1, -1, 6, 4, -1, -1, 9.5f};
    @Override float blow(int spell, float dur) { return spell == 7 && (dur < 50 || dur > 80) || HITS[spell] >= dur ? -1 : HITS[spell]; }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) { switch (spell) { case 0 -> prison(m, t, dur, r); case 1 -> doubles(m, t, dur, r); case 2 -> sea(m, t, dur, r); case 3 -> conceal(m, t, dur, r); case 6 -> web(m, t, dur, r); case 7 -> rising(m, t, dur, r * 20 / 18); case 11 -> chill(m, t, dur, r); case 13 -> morning(m, t, dur, r); case 14 -> cloak(m, t, dur, r); default -> { return false; } } return true; }

    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) { switch (spell) { case 4 -> bullet(m, t, dur, len, p); case 5 -> ambush(m, t, dur, len, p); case 8 -> step(m, t, dur, len, p); case 9 -> needle(m, t, dur, len, p); case 10 -> roll(m, t, dur, len); case 12 -> lance(m, t, dur, len, p); case 15 -> steam(m, t, dur, len, p); default -> { return false; } } return true; }
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) { if (spell == 11) { breath(m, t, dur); return true; } if (spell != 7) return false; if (dur > 50) fall(m, t, dur, 2 * p); else swell(m, t, dur, p * 10 / 3); return true; }

    // ------------------------------------------------------------------ the mist itself
    static float len(float x, float y, float z) { return (float) Math.sqrt(x * x + y * y + z * z); }
    private static void at(int i, float x, float y, float z, float r) { X[i] = x; Y[i] = y; Z[i] = z; R[i] = r; }
    private static float fold(float x) { x = Math.abs(x) % 2; return STRIP * (x > 1 ? 2 - x : x); }
    /** 1 = one looks straight at this wall, 0 = along it: so a body is thick in its middle and has no rim. */
    private static float deep(MagicMesh m, float x, float y, float z, float nx, float ny, float nz) { float dx = m.eye(0) - x, dy = m.eye(1) - y, dz = m.eye(2) - z; return Math.abs(nx * dx + ny * dy + nz * dz) / Math.max(1e-4f, len(dx, dy, dz)); }
    /** A thing right before the eye is not drawn. */
    private static float off(MagicMesh m, float x, float y, float z, float from, float to) { return smooth((len(m.eye(0) - x, m.eye(1) - y, m.eye(2) - z) - from) / (to - from)); }

    /** Condensed mist along the first n points: a dense heart and a loose coat round it, light from above. flat = how thin it is across the broad side B. */
    private static void body(MagicMesh m, int n, int sides, float flat, float pale0, float pale1, boolean coat, float t, float left) {
        if (left < 0.02f) return;
        for (int o = 0; o < (coat ? 2 : 1); o++) {
            for (int i = 0; i < n; i++) {
                int a = Math.max(0, i - 1), b = Math.min(n - 1, i + 1); float dx = X[b] - X[a], dy = Y[b] - Y[a], dz = Z[b] - Z[a], l = Math.max(1e-5f, len(dx, dy, dz)); dx /= l; dy /= l; dz /= l;
                float ux = B[0], uy = B[1], uz = B[2]; if (ux == 0 && uy == 0 && uz == 0) { if (Math.abs(dy) > 0.8f) ux = 1; else uy = 1; } float k = ux * dx + uy * dy + uz * dz; ux -= k * dx; uy -= k * dy; uz -= k * dz; l = Math.max(1e-4f, len(ux, uy, uz)); ux /= l; uy /= l; uz /= l;
                float qx = dy * uz - dz * uy, qy = dz * ux - dx * uz, qz = dx * uy - dy * ux;
                for (int s = 0; s <= sides; s++) {
                    float g = TAU * (s % sides) / sides, c = cos(g), e = sin(g), nx = ux * c * flat + qx * e, ny = uy * c * flat + qy * e, nz = uz * c * flat + qz * e, w = R[i] * (o == 0 ? 1 : 1.55f); l = Math.max(1e-4f, len(nx, ny, nz));
                    float x = X[i] + (ux * c + qx * e * flat) * w, y = Y[i] + (uy * c + qy * e * flat) * w, z = Z[i] + (uz * c + qz * e * flat) * w, see = deep(m, x, y, z, nx / l, ny / l, nz / l), up = ny / l;
int c0 = up > 0.6f ? PALE : up > 0.1f ? COLD : up > -0.55f ? blend(COLD, SLATE, 0.6f) : DUSK; float f = i / (n - 1f);
                    m.node(x, y, z, o == 0 ? 0.5f * fold(s * 0.5f) / STRIP : VEIL + fold(s * 0.4f), o == 0 ? 0.52f + 0.46f * fold(y * 0.45f + x * 0.08f) / STRIP : i * 0.05f - t * 0.012f, o == 0 ? alpha(blend(c0, PALE, 0.55f * mix(pale0, pale1, f)), left > 0.97f ? pale0 > 0.9f ? i == 0 ? 0.16f : i == 1 ? 0.62f : 1 : 1 : 0.38f * left) : alpha(blend(c0, WHITE, 0.4f), 0.60f * see * see * left));
                }
            }
            m.net(o == 0 ? KIT : OWN, false, sides + 1);
        }
    }
    /** A level layer of fog, thin at its rim and round its middle (hole = how much of it is free). Seen along its edge it is gone, so it never shows as a line. */
    private static void layer(MagicMesh m, float x, float y, float z, float r, float hole, float heave, float t, int col, float left) {
        if (left < 0.02f) return; int n = m.some(24, 14);
        for (int j = 0; j <= 4; j++) for (int i = 0; i <= n; i++) {
            float a = TAU * (i % n) / n, f = hole + (1 - hole) * j / 4f, q = r * f * (1 + 0.10f * sin(a * 3 + y * 5) * f), px = x + cos(a) * q, pz = z + sin(a) * q, h = y + heave * (sin(px * 0.9f + t * 0.10f) + sin(pz * 0.7f - t * 0.08f + 1)) * 0.5f, see = clamp(deep(m, px, h, pz, 0, 1, 0) * 4);
            m.node(px, h, pz, VEIL + fold(px * 0.16f + 7 + t * 0.006f), pz * 0.05f + y, alpha(col, (j == 4 || j == 0 && hole > 0 ? 0 : j == 3 ? 0.48f : 0.68f) * see * left * off(m, px, h, pz, 0.7f, 2)));
        }
        m.net(OWN, false, n + 1);
    }
    /** A standing bank of fog along an arc: dense at its foot, torn on top. from, to = angles; it leans by lean at the top. */
    private static void bank(MagicMesh m, float x, float y, float z, float r, float from, float to, float high, float lean, float t, int salt, int foot, int top, float left) {
        if (left < 0.02f || high < 0.05f) return; int n = m.some(Math.max(6, Math.round(Math.abs(to - from) * 5)), 6); boolean round = Math.abs(to - from) > 6.2f;
        for (int i = 0; i <= n; i++) for (int j = 0; j <= 3; j++) {
            float f = i / (float) n, a = mix(from, to, f), g = round ? a : a + salt, w = sin(g * 2 + salt * 2.3f) * 0.13f + sin(g * 5 - t * 0.05f + salt) * 0.05f, k = j / 3f, q = r * (1 + w) + lean * k * k, h = high * (0.85f + 0.25f * sin(g * 2 + salt * 1.7f + t * 0.03f)), px = x + cos(a) * q, pz = z + sin(a) * q, py = y + h * k, ends = round ? 1 : smooth(f * 4) * smooth((1 - f) * 4);
            m.node(px, py, pz, BANK + STRIP * (0.02f + 0.96f * k), (round ? Math.round(r * 0.35f) + 1 : r * Math.abs(to - from) * 0.09f) * f + salt * 0.37f + t * 0.004f * (salt % 2 == 0 ? 1 : -1), alpha(j < 1 ? foot : j < 2 ? blend(foot, top, 0.6f) : top, (j == 0 ? 0 : 0.52f) * ends * left * off(m, px, py, pz, 1.2f, 3)));
        }
        m.net(OWN, false, 4);
    }
    /** Long thin layers of fog that drift apart: a level strip each, gone at both ends, a little bent. */
    private static void strand(MagicMesh m, float x, float y, float z, float dx, float dz, float half, float high, int col, float v, float left) {
        left *= off(m, x, y, z, 1.5f, 4) * 0.85f; if (left < 0.03f || half < 0.02f) return;
        for (int i = 0; i <= 6; i++) { float f = i / 3f - 1, b = half * 0.16f * f * f, h = high * (1.25f - 0.6f * f * f), y1 = y + 0.05f * half * sin(f * 2.4f + v * 20); for (int s = 0; s < 2; s++) m.node(x + dx * half * f + dz * b, y1 + (s == 0 ? -h : h), z + dz * half * f - dx * b, WISP + s * STRIP, v + 0.045f * half * f, alpha(col, i == 0 || i == 6 ? 0 : i == 1 || i == 5 ? left * 0.62f : left)); }
        m.net(OWN, false, 2);
    }
    /** The fog itself: a wide low patch without any edge, always turned to the eye and always level. */
    private static void haze(MagicMesh m, float x, float y, float z, float wide, float high, int col, float left) {
        float dx = m.eye(0) - x, dz = m.eye(2) - z, l = Math.max(0.01f, len(dx, 0, dz)); left *= off(m, x, y, z, 1.2f + wide * 0.3f, 2 + wide); if (left < 0.02f) return; dx /= l; dz /= l;
        Q[0] = Q[15] = x - dz * wide; Q[2] = Q[17] = z + dx * wide; Q[5] = Q[10] = x + dz * wide; Q[7] = Q[12] = z - dx * wide; Q[1] = Q[6] = y - high; Q[11] = Q[16] = y + high; Q[3] = Q[18] = 0; Q[8] = Q[13] = 1; Q[4] = Q[9] = 1; Q[14] = Q[19] = 0; C[0] = C[1] = C[2] = C[3] = alpha(col, left); m.face(SOFT, false, Q, C);
    }

    // ------------------------------------------------------------------ hands of mist
    /** Along a line of mist: how much of it is there, how dark it is, how far its strands lie apart. */
    private static final float[] A = new float[24], D = new float[24], L = new float[24], F = new float[10];
    /** One soft band along the first n points, always broad side to the eye. off = how far beside the line it runs (in its thickness, more where it is loose). */
    private static void rope(MagicMesh m, int n, boolean torn, float wide, float off, float v, float run, int pale, int dark, float left) {
        float sx = 0, sy = 0, sz = 1;
        for (int i = 0; i < n; i++) {
            int a = Math.max(0, i - 1), b = Math.min(n - 1, i + 1); float dx = X[b] - X[a], dy = Y[b] - Y[a], dz = Z[b] - Z[a], ex = m.eye(0) - X[i], ey = m.eye(1) - Y[i], ez = m.eye(2) - Z[i], ux = dy * ez - dz * ey, uy = dz * ex - dx * ez, uz = dx * ey - dy * ex, l = len(ux, uy, uz), broad = l / Math.max(1e-5f, len(dx, dy, dz) * len(ex, ey, ez)), near = smooth((len(ex, ey, ez) - 0.9f) / 1.2f) * smooth(broad * 3 - 0.5f);
            if (broad > 0.02f) { ux /= l; uy /= l; uz /= l; float k = ux * sx + uy * sy + uz * sz < 0 && i > 0 ? -1 : 1; sx = ux * k; sy = uy * k; sz = uz * k; }
            float w = R[i] * wide, o = off * R[i] * (0.50f + L[i]), x = X[i] + sx * o, y = Y[i] + sy * o, z = Z[i] + sz * o; int col = alpha(blend(pale, dark, D[i]), A[i] * left * near);
            m.node(x - sx * w, y - sy * w, z - sz * w, torn ? WISP : 0, torn ? v + i * run : 0.5f, col); m.node(x + sx * w, y + sy * w, z + sz * w, torn ? WISP + STRIP : 1, torn ? v + i * run : 0.5f, col);
        }
        m.net(torn ? OWN : SOFT, false, 2);
    }
    /** A limb of mist along the first n points: a dark soft coat, a paler soft heart, and three thin torn strands that only show where it comes loose (L). */
    private static void limb(MagicMesh m, int n, float v, float run, float t, float left) {
        if (left < 0.02f) return; if (n >= 12) rope(m, n, false, 1.75f, 0, 0, 0, COLD, NIGHT, 0.62f * left); for (int o = 0; o < 2; o++) for (int i = 0; i < n; i++) { float w = R[i] * (1 + 0.12f * sin(i * 2.3f + v * 20 + t * 0.3f)), thin = 1 - 0.6f * Math.min(1, L[i]); if (o == 0) { puff(m, X[i], Y[i], Z[i], w * 1.75f, blend(COLD, NIGHT, D[i]), A[i] * thin * 0.42f * left); rag(m, X[i], Y[i], Z[i], w * 2.2f, i * 1.9f + v * 9 + t * 0.03f, i, blend(i % 2 == 0 ? PALE : COLD, DUSK, D[i]), A[i] * thin * 0.62f * left); } else puff(m, X[i], Y[i] + 0.25f * w, Z[i], w * 1.35f, blend(WHITE, COLD, D[i]), A[i] * thin * 0.50f * left); }
        for (int k = 0; k < 3; k++) rope(m, n, true, k == 1 ? 0.62f : 0.50f, 1.5f * (k - 1), v + k * 0.31f - t * 0.006f, run, k == 1 ? COLD : PALE, k == 1 ? NIGHT : COLD, 0.55f * left);
    }
    /** One hand of mist, wrist at x, y, z: d = where the fingers point, n = where the palm looks, s = its size, curl = how far the fingers are bent, wide = how far they are spread, press = how dark it is where it holds, loose = its fingers come apart into strands. Five rays run from the wrist through the palm into the fingers; the wrist is hardly there. */
    private static void hand(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float nx, float ny, float nz, float s, float curl, float wide, float press, float loose, boolean fine, int salt, float t, float left) {
        float k = nx * dx + ny * dy + nz * dz, l; nx -= k * dx; ny -= k * dy; nz -= k * dz; l = Math.max(1e-4f, len(nx, ny, nz)); nx /= l; ny /= l; nz /= l; float wx = dy * nz - dz * ny, wy = dz * nx - dx * nz, wz = dx * ny - dy * nx; int palm = fine ? 3 : 2, part = fine ? 4 : 2, n = palm + 3 * part + 1;
        for (int i = 0; i < 4; i++) { float f = 0.42f + 0.16f * i, w = (i % 2 == 0 ? 0.10f : -0.12f); puff(m, x + (dx * f + wx * w) * s, y + (dy * f + wy * w) * s, z + (dz * f + wz * w) * s, s * (0.44f + 0.07f * i), blend(COLD, DUSK, 0.25f + 0.6f * press), 0.62f * left * (0.5f + 0.17f * i)); }      // the palm, darkest in its hollow
        for (int j = 0; j < 5; j++) {
            boolean th = j == 4; float o = th ? -0.30f : (j - 1.5f) * 0.265f, q = th ? 0.42f : 0.98f - 0.05f * Math.abs(j - 1.4f), live = loose * (0.6f + 0.4f * sin(t * 0.31f + j * 1.9f + salt));
            for (int i = 0; i <= palm; i++) { float f = i / (float) palm, c = o * (0.55f + 0.45f * f); at(i, x + (dx * q * f + wx * c - nx * 0.08f * sin(PI * f)) * s, y + (dy * q * f + wy * c - ny * 0.08f * sin(PI * f)) * s, z + (dz * q * f + wz * c - nz * 0.08f * sin(PI * f)) * s, s * mix(0.13f, 0.155f, f)); A[i] = 0.06f + 0.80f * f * f; D[i] = 0.35f + 0.40f * press * sin(PI * Math.min(1, f + 0.15f)) - 0.25f * f; L[i] = 0.25f * (1 - f) + 0.3f * live * (1 - f); }
            float sp = th ? -1.0f + 0.55f * press : (j - 1.5f) * 0.17f * wide, fx = dx + wx * sp, fy = dy + wy * sp, fz = dz + wz * sp, bx = th ? nx * 0.75f + wx * 0.65f : nx, by = th ? ny * 0.75f + wy * 0.65f : ny, bz = th ? nz * 0.75f + wz * 0.65f : nz, a = 0, size = s * (th ? 0.92f : j == 0 ? 1.05f : j == 3 ? 0.98f : j == 1 ? 1.18f : 1.22f); l = len(fx, fy, fz); fx /= l; fy /= l; fz /= l; k = bx * fx + by * fy + bz * fz; bx -= k * fx; by -= k * fy; bz -= k * fz; l = Math.max(1e-4f, len(bx, by, bz)); bx /= l; by /= l; bz /= l;
            float px = X[palm], py = Y[palm], pz = Z[palm], bend = curl * (th ? 1.35f : 0.92f + 0.06f * j);
            for (int i = 1; i <= 3 * part; i++) { int joint = (i - 1) / part, seg = (i - 1) % part; a += bend * (joint == 0 ? 0.24f : joint == 1 ? 0.44f : 0.32f) * (part == 2 ? seg == 0 ? 0.65f : 0.35f : seg == 0 ? 0.40f : seg == 1 ? 0.30f : 0.15f); float f = i / (3f * part), step = size * (joint == 0 ? 0.44f : joint == 1 ? 0.32f : 0.24f) / part; px += (fx * cos(a) + bx * sin(a)) * step; py += (fy * cos(a) + by * sin(a)) * step; pz += (fz * cos(a) + bz * sin(a)) * step;
                int b = palm + i; at(b, px, py, pz, s * mix(0.135f, 0.085f, f) * (1 + 0.5f * live * f)); A[b] = (0.95f - 0.25f * live) * (i == 3 * part ? 0.35f : 1); D[b] = 0.12f + press * 0.88f * smooth(f * 1.5f - 0.35f); L[b] = (0.04f + 1.7f * live * f) ; }
            limb(m, n, j * 0.27f + salt * 0.13f, 0.055f * (fine ? 1 : 1.7f), t, left);
        }
    }
    /** A round soft patch of mist, turned to the eye. */
    private static void puff(MagicMesh m, float x, float y, float z, float half, int col, float left) { left *= off(m, x, y, z, 0.8f + half * 0.5f, 1.5f + half); if (left > 0.02f) m.sprite(SOFT, false, x, y, z, half, 0, alpha(col, left)); }
    /** A torn patch of mist, turned to the eye; turn in radians, three kinds. */
    private static void rag(MagicMesh m, float x, float y, float z, float half, float turn, int kind, int col, float left) {
        left *= off(m, x, y, z, 0.8f + half * 0.5f, 1.5f + half); if (left < 0.02f) return; m.facing(x, y, z, F); float c = cos(turn) * half * 1.414f, e = sin(turn) * half * 1.414f, u = 0.1255f + 0.0625f * (kind & 1), v = 0.004f + 0.5f * (kind >> 1 & 1);
        for (int i = 0; i < 4; i++) { float a = i == 0 ? c : i == 1 ? -e : i == 2 ? -c : e, b = i == 0 ? e : i == 1 ? c : i == 2 ? -e : -c; Q[i * 5] = x + F[3] * a + F[6] * b; Q[i * 5 + 1] = y + F[4] * a + F[7] * b; Q[i * 5 + 2] = z + F[5] * a + F[8] * b; Q[i * 5 + 3] = u + (i == 1 || i == 2 ? 0.0615f : 0); Q[i * 5 + 4] = v + (i > 1 ? 0.492f : 0); C[i] = alpha(col, left); } m.face(OWN, false, Q, C);
    }
    /** A torn shred of mist that lies level: long and low, never turned. */
    private static void shred(MagicMesh m, float x, float y, float z, float wide, float high, int kind, int col, float left) {
        left *= off(m, x, y, z, 0.8f + wide * 0.4f, 1.5f + wide); if (left < 0.02f) return; m.facing(x, y, z, F); float u = 0.1255f + 0.0625f * (kind & 1), v = 0.004f + 0.5f * (kind >> 1 & 1), f = kind / 4 % 2 == 0 ? -1 : 1;
        for (int i = 0; i < 4; i++) { float a = i == 0 || i == 3 ? -wide : wide, b = i < 2 ? -high : high; Q[i * 5] = x + F[3] * a + F[6] * b; Q[i * 5 + 1] = y + F[7] * b; Q[i * 5 + 2] = z + F[5] * a + F[8] * b; Q[i * 5 + 3] = u + (a * f > 0 ? 0.0615f : 0); Q[i * 5 + 4] = v + (i > 1 ? 0.492f : 0); C[i] = alpha(col, left); } m.face(OWN, false, Q, C);
    }
    /** For each small hand: on which side it stands (angle), how far off, how high its wrist comes, its size. */
    private static final float[] GRIP = {1.75f, 2.35f, 0.45f, 0.95f, -1.55f, 2.6f, 0.60f, 0.90f, 2.55f, 1.75f, 0.05f, 0.80f, -2.6f, 1.95f, 0.10f, 0.80f};
    /** Fog floods in along the ground, hands of mist rise out of it and take hold of arms and legs, and one great hand opens behind the foe and closes round the whole of it. Its fingers come apart into strands and draw together again, and each time they press harder. At the end they come loose for good and sink into the layers, which part. */
    private static void prison(MagicMesh m, float t, float dur, float r) {
        float s = r / 1.7f, in = ease((t + 1) / 6), end = clamp((t - dur * 0.80f) / (dur * 0.20f)), left = 1 - smooth(end * 1.5f - 0.5f), sink = 1 - smooth(end * 1.35f), solid = 1 - smooth(end * 1.5f - 0.35f), grip = smooth((t - 5) / 4.5f), beat = frac((t - 10) / 13), hold = t < 10 ? 0 : smooth(beat * 5) * (1 - smooth(beat * 1.8f - 0.7f)), open = t < 10 ? 1 - grip : (0.85f * smooth((beat - 0.40f) * 3.5f) * (1 - smooth((beat - 0.86f) * 7))) * (1 - end), loose = Math.max(open * 0.9f, end * 1.6f);
        float ring = r * (2.6f - 0.9f * in + 0.9f * end * end);                    // it runs together, and at the end apart
        for (int i = 0; i < 3; i++) layer(m, 0, 0.10f + 0.24f * i * s * in, 0, ring * (1.05f - 0.16f * i), 0, 0.08f * s, t + 20 * i, i == 0 ? COLD : i == 1 ? PALE : WHITE, (0.95f - 0.12f * i) * smooth(t / 3 + 0.25f) * left);
        float rise = ease((t - 0.3f) / 5) * sink, turn = 0.28f * smooth((t - 4) / 4.5f), hx = s * mix(1.25f, 0.95f, grip), hy = s * (mix(-3.4f, 0.10f, rise) - 0.12f * hold), hz = -0.55f * s * grip, lean = mix(-0.12f, 0.14f, grip) + 0.05f * hold;      // the great one: opens behind the foe, presses it to its palm and bends its fingers over it
        for (int i = 0; i < 6; i++) { float f = i / 5f; at(i, mix(1.5f * s, hx, f), Math.max(0, hy) * smooth(f * 1.3f), mix(hz - 1.1f * s * grip, hz, f), s * mix(0.62f, 0.36f, f)); A[i] = 0.42f * (1 - 0.4f * f) * smooth(hy / s); D[i] = 0.1f; L[i] = 0.5f + loose; } limb(m, 6, 0.4f, 0.06f, t, solid);
        hand(m, hx, hy, hz, -sin(lean), cos(turn), sin(turn), -1, 0, 0, 2.5f * s, mix(0.15f, 1.30f, grip) + 0.45f * hold - 0.40f * open * grip - 0.8f * end, mix(1.7f, 1.05f, grip), 0.2f + 0.5f * grip + 0.30f * hold - 0.4f * end, loose, true, 1, t, solid * smooth(rise * 3));
        for (int i = 0; i < 4; i++) {                                              // the smaller ones: straight up out of the fog, then they bend over it and hold
            int o = i * 4; float late = 0.55f * i, k = ease((t - 0.3f - late) / 4.5f) * sink, g = smooth((t - 4.5f - late * 0.7f) / 3), a = GRIP[o], c = cos(a), e = sin(a), far = GRIP[o + 1] * s, z0 = GRIP[o + 3] * s, wy = mix(-1.9f * z0, GRIP[o + 2] * s, k), near = far * (1 - 0.28f * g), tilt = 0.10f + 0.80f * g; if (wy < -1.8f * z0) continue;
            hand(m, c * near, wy, e * near, -c * sin(tilt), cos(tilt), -e * sin(tilt), -c * cos(tilt), -sin(tilt), -e * cos(tilt), z0, 0.35f + 1.45f * g + 0.2f * hold, 1.1f, 0.2f + 0.45f * g + 0.3f * hold, loose, false, i + 2, t, solid * smooth(k * 3));
            for (int j = 0; j < 2; j++) haze(m, c * far, (0.25f + 0.25f * j) * s, e * far, s * (0.95f - 0.2f * j), s * 0.42f, j == 0 ? WHITE : PALE, 0.62f * smooth(t / 3 - 0.1f * i) * left);
        }
        for (int i = 0, n = m.some(60, 26); i < n; i++) { float a = TAU * rnd(i, 31) + t * 0.006f, d = ring * (0.10f + 1.15f * rnd(i, 32)), h = s * (0.30f + 0.65f * rnd(i, 33)) * (0.3f + 0.7f * in); haze(m, cos(a) * d, h * 0.95f, sin(a) * d, s * (1.2f + 1.5f * rnd(i, 34)) * (1 + 0.7f * end), h * (1 - 0.6f * end), i % 3 == 0 ? COLD : i % 3 == 1 ? PALE : WHITE, 0.62f * smooth(t / 4 + 0.3f - 0.4f * rnd(i, 35)) * left); }
        for (int i = 0; i < 5; i++) haze(m, hx + 0.6f * s, (0.6f + 0.55f * i) * s * rise, s * 0.5f * sin(i * 2.4f), s * (1.7f - 0.1f * i), s * 0.75f, i % 2 == 0 ? PALE : COLD, 0.34f * rise * left);
        for (int i = 0, n = m.some(16, 7); i < n; i++) { float a = TAU * rnd(i, 3) + t * 0.012f, d = ring * (0.35f + 0.6f * rnd(i, 4)) * (1 + 0.5f * end), y = s * (0.25f + 2.1f * rnd(i, 5) * in); strand(m, cos(a) * d, y, sin(a) * d, -sin(a), cos(a), s * (0.6f + 0.7f * rnd(i, 6)) * (1 + end), s * (0.045f + 0.05f * rnd(i, 7)), i % 3 == 0 ? WHITE : PALE, rnd(i, 8) + t * 0.004f, 0.70f * smooth(t / 4 - 0.4f * rnd(i, 9)) * left); }
    }

    // ------------------------------------------------------------------ Mist Doubles
    /** Where the ground is under the figures. */
    private static float floor;
    /** One level slab of a figure (a box without a floor), turned to look along c, e: middle x, z in its own frame (forward, right). */
    private static void slab(MagicMesh m, float x, float z, float c, float e, float fwd, float side, float y0, float y1, float d, float w, float shift, int low, int high, boolean top) {
        side += shift; y0 += floor; y1 += floor; float x0 = fwd - d, x1 = fwd + d, z0 = side - w, z1 = side + w;
        for (int k = 0; k < (top ? 5 : 4); k++) { float ax = k == 0 || k == 3 ? x1 : x0, az = k == 0 || k == 1 ? z0 : z1, bx = k == 0 || k == 1 ? x0 : x1, bz = az; if (k == 1) { bx = x0; bz = z1; ax = x0; az = z0; } else if (k == 3) { ax = x1; az = z1; bx = x1; bz = z0; } else if (k == 2) { ax = x0; bx = x1; }
            if (k < 4) { put(0, x + ax * c - az * e, y0, z + ax * e + az * c); put(1, x + bx * c - bz * e, y0, z + bx * e + bz * c); put(2, x + bx * c - bz * e, y1, z + bx * e + bz * c); put(3, x + ax * c - az * e, y1, z + ax * e + az * c); float s = k == 1 || k == 3 ? 1 : 0.86f; C[0] = C[1] = shade(low, s); C[2] = C[3] = shade(high, s); }
            else { put(0, x + x0 * c - z0 * e, y1, z + x0 * e + z0 * c); put(1, x + x1 * c - z0 * e, y1, z + x1 * e + z0 * c); put(2, x + x1 * c - z1 * e, y1, z + x1 * e + z1 * c); put(3, x + x0 * c - z1 * e, y1, z + x0 * e + z1 * c); C[0] = C[1] = C[2] = C[3] = blend(high, WHITE, 0.18f); }
            m.face(MOON, false, Q, C); }
    }
    private static void put(int i, float x, float y, float z) { Q[i * 5] = x; Q[i * 5 + 1] = y; Q[i * 5 + 2] = z; Q[i * 5 + 3] = Q[i * 5 + 4] = 0.4f; }
    private static int shade(int c, float k) { return 0xFF000000 | (int) ((c >> 16 & 255) * k) << 16 | (int) ((c >> 8 & 255) * k) << 8 | (int) ((c & 255) * k); }
    /** A figure of the caster's own shape in flat grey, walking (step), darkest at the head and pale towards its feet. apart 0..1: it is pulled to both sides in level slabs, from the head down. */
    private static void figure(MagicMesh m, float x, float z, float turn, float step, float dark, float apart, int salt) {
        float c = cos(turn), e = sin(turn); int head = blend(PALE, NIGHT, dark), foot = blend(PALE, SLATE, dark * 0.6f);
        for (int i = 0; i < 16; i++) {                                             // 16 slabs of an eighth of a block
            float y = i * 0.125f, f = y / 2, a = clamp(apart * 2.4f - (1 - f) * 1.2f - 0.25f * rnd(i, salt)), shift = (i % 2 == 0 ? 1 : -1) * (0.15f + 1.5f * rnd(i, salt + 1)) * a * a, thin = 1 - a, h = 0.125f * thin; if (thin < 0.04f) continue;
            int lo = blend(foot, head, smooth(f * 1.3f)), hi = blend(foot, head, smooth((f + 0.0625f) * 1.3f)); lo = blend(lo, WHITE, a * 0.8f); hi = blend(hi, WHITE, a * 0.8f); float y0 = y + (0.125f - h) / 2, grow = 1 + 1.8f * a * a; boolean top = i == 15 || i == 11 || a > 0.05f;
            if (i < 6) { float s = step * (0.75f - y) * 0.62f; slab(m, x, z, c, e, s, -0.125f, y0, y0 + h, 0.12f * thin, 0.12f * grow, shift, lo, hi, a > 0.05f); slab(m, x, z, c, e, -s, 0.125f, y0, y0 + h, 0.12f * thin, 0.12f * grow, shift, lo, hi, a > 0.05f); }
            else if (i < 12) { float s = step * (1.5f - y) * 0.50f; slab(m, x, z, c, e, 0, 0, y0, y0 + h, 0.125f * thin, 0.25f * grow, shift, lo, hi, top); slab(m, x, z, c, e, -s, -0.375f, y0, y0 + h, 0.12f * thin, 0.12f * grow, shift, lo, hi, top); slab(m, x, z, c, e, s, 0.375f, y0, y0 + h, 0.12f * thin, 0.12f * grow, shift, lo, hi, top); }
            else slab(m, x, z, c, e, 0, 0, y0, y0 + h, 0.25f * thin, 0.25f * grow, shift, lo, hi, top);
        }
    }
    /** Each double: where it walks to (angle from the way the caster looks, distance), when it steps out. */
    private static final float[] WALK = {0.42f, 1.0f, 0, -0.46f, 0.95f, 1.5f, 1.15f, 0.85f, 3, -1.2f, 0.9f, 2.2f, 2.3f, 0.75f, 4, -2.35f, 0.7f, 5};
    /** A wall of fog stands up in level layers and swallows the caster; out of it six of them walk to all sides, grey and faceless. Then each is pulled apart into layers, and nobody is there. */
    private static void doubles(MagicMesh m, float t, float dur, float r) {
        float up = ease((t + 1) / 5), end = clamp((t - dur * 0.80f) / (dur * 0.20f)), left = 1 - smooth(end), out = ease(t / 26);
        for (int i = 0; i < 6; i++) { int o = i * 3; float k = t - WALK[o + 2] * 0.8f; if (k < 0) continue; float a = WALK[o], go = ease(k / 34), side = hand != null ? 1 - smooth((k - 3) / 15) : 0, d = mix(0.7f, r * WALK[o + 1], hand != null ? Math.max(go, 0.62f) : go); a += (a < 0 ? -1 : 1) * Math.max(0, 1.55f - Math.abs(a)) * side; float dark = hand != null ? smooth((k - 4) / 16) : 1;      // for the caster's own eyes they come out of the fog at the sides
            float apart = clamp((t - dur * 0.56f - 2.2f * i) / 11), pace = sin(k * 0.55f) * (1 - go * go) * 1.3f + 0.35f * go; float near = off(m, cos(a) * d, 1, sin(a) * d, 0.9f, 1.3f); if (near < 0.5f || apart >= 1) continue; figure(m, cos(a) * d, sin(a) * d, a * 0.8f, pace, (mix(0.95f, 0.62f, go) - 0.1f * (i % 3)) * dark, apart, 40 + i * 7);
            float x = cos(a) * d, z = sin(a) * d, ex = m.eye(0) - x, ez = m.eye(2) - z, l = Math.max(0.1f, len(ex, 0, ez)); for (int k0 = 0; k0 < 3; k0++) haze(m, x + ex / l * 0.6f, 0.25f + 0.32f * k0, z + ez / l * 0.6f, 1.5f - 0.2f * k0, 0.45f, k0 == 0 ? COLD : WHITE, (0.62f - 0.14f * k0) * smooth(k / 5) * left); }
        for (int i = 0; i < 9; i++) haze(m, 0.5f * sin(i * 2.4f), 0.4f + 0.24f * i * up, 0.5f * cos(i * 2.4f), 1.6f - 0.09f * i, 0.55f, i % 3 == 0 ? COLD : i % 3 == 1 ? PALE : WHITE, 0.62f * up * (1 - smooth((t - 9) / 12)));
        for (int i = 0; i < 3; i++) layer(m, 0, 0.08f + 0.22f * i, 0, r * (0.35f + 0.85f * out) * (1.1f - 0.13f * i), 0, 0.09f, t + 30 * i, i == 2 ? WHITE : PALE, 0.55f * up * left);
        for (int i = 0, n = m.some(64, 28); i < n; i++) { float a = TAU * rnd(i, 21), d = r * (0.15f + 1.0f * rnd(i, 22)) * mix(0.35f, 1, out), h = (0.45f + 0.95f * rnd(i, 23)) * up * (1 - 0.6f * end); haze(m, cos(a) * d, h * 0.95f, sin(a) * d, 1.3f + 1.9f * rnd(i, 24), h, i % 3 == 0 ? COLD : i % 3 == 1 ? PALE : WHITE, 0.55f * smooth(t / 5 + 0.3f - 0.5f * rnd(i, 25)) * left); }
        for (int i = 0, n = m.some(26, 12); i < n; i++) { float a = TAU * rnd(i, 13), d = r * (0.25f + 0.85f * rnd(i, 14)) * (0.4f + 0.7f * out), y = 0.3f + 2.0f * rnd(i, 15) * up, drift = (rnd(i, 16) - 0.5f) * 0.05f * t; strand(m, cos(a) * d - sin(a) * drift, y, sin(a) * d + cos(a) * drift, -sin(a), cos(a), 0.8f + 1.3f * rnd(i, 17), 0.10f + 0.14f * rnd(i, 18), i % 3 == 0 ? WHITE : i % 3 == 1 ? PALE : COLD, rnd(i, 19), 0.85f * smooth(t / 5 - rnd(i, 20)) * left); }
        for (int i = 0; i < 6; i++) { int o = i * 3; float apart = clamp((t - dur * 0.56f - 2.2f * i) / 11), a = WALK[o], d = r * WALK[o + 1]; if (apart > 0.1f) for (int j = 0; j < 4; j++) { float y = 1.75f - 0.45f * j, k = clamp(apart * 2 - 0.22f * j); strand(m, cos(a) * d, y, sin(a) * d, -sin(a * 0.8f), cos(a * 0.8f), 0.3f + 2.1f * k, 0.16f * (1 - 0.4f * k), j == 0 ? COLD : WHITE, 0.3f * j + i * 0.17f, sin(PI * clamp(k * 0.93f)) * left); } }
    }

    // ------------------------------------------------------------------ Sea of Fog: the forest of mist
    private static int bark(float f, float dark, float a) { return blend(blend(PALE, NIGHT, dark * (0.55f + 0.45f * smooth(f * 1.6f))), PALE, 0.85f * a); }
    /** A dead tree as a flat dark shape, always turned to the eye; paler the further off. apart = pulled to both sides in level strips, from the top down. */
    private static void tree(MagicMesh m, float x, float z, float high, int kind, float ex, float ez, float dark, float apart, int salt) {
        float dx = ex - x, dz = ez - z, l = Math.max(0.01f, len(dx, 0, dz)), sx = -dz / l, sz = dx / l, half = high * 0.25f, u = (kind % 4) * 0.25f, u1 = u + 0.25f; if (kind > 3) { float o = u; u = u1; u1 = o; } if (l < 2.2f) return; int n = apart > 0 ? 18 : 2;
        for (int i = 0; i < n; i++) {
            float f = i / (float) n, g = (i + 1f) / n, a = clamp(apart * 2.3f - (1 - f) * 1.1f - 0.2f * rnd(i, salt)), o = (i % 2 == 0 ? 1 : -1) * (0.4f + 2.2f * rnd(i, salt + 1)) * a * a, thin = (1 - a) * (1 - a), y0 = high * mix((f + g) / 2, f, thin), y1 = high * mix((f + g) / 2, g, thin), w = half * (1 + 2.2f * a * a); if (thin < 0.03f) continue;
            Q[0] = Q[15] = x + sx * (o - w); Q[2] = Q[17] = z + sz * (o - w); Q[5] = Q[10] = x + sx * (o + w); Q[7] = Q[12] = z + sz * (o + w); Q[1] = Q[6] = y0; Q[11] = Q[16] = y1; Q[3] = Q[18] = u; Q[8] = Q[13] = u1; Q[4] = Q[9] = 0.5f - 0.5f * f; Q[14] = Q[19] = 0.5f - 0.5f * g;
C[0] = C[1] = bark(f, dark, a); C[2] = C[3] = bark(g, dark, a); m.face(KIT, false, Q, C);
        }
    }
    /** The fog comes in from all sides like a tide and drowns the ground; a forest of dead trees and still figures stands in it, some come apart and others stand there instead; with every wound a wave of it closes in on the middle. */
    private static void sea(MagicMesh m, float t, float dur, float r) {
        float in = ease((t + 1) / 9), end = clamp((t - dur * 0.80f) / (dur * 0.20f)), left = 1 - smooth(end * 2 - 1); float ex = m.eye(0), ez = m.eye(2);
        for (int i = 0; i < 26; i++) {                                             // two rounds of trees: each stands a while, then comes apart, and the next stands elsewhere
            float life = dur * (0.40f + 0.25f * rnd(i, 53)), born = 2 + 9 * rnd(i, 54) + (i >= 14 ? dur * 0.36f + dur * 0.12f * rnd(i, 55) : 0), k = t - born; if (k < 0 || k > life + 9) continue; float a = TAU * (i * 0.382f + 0.05f * rnd(i, 56)), d = r * (0.58f + 0.44f * (float) Math.sqrt(rnd(i, 57))), x = cos(a) * d, z = sin(a) * d, far = len(x - ex, 0, z - ez), dark = clamp(1.05f - far / (r * 3.2f)), apart = clamp(Math.max((k - life) / 9, end * 1.7f - 0.4f * rnd(i, 59)));
            tree(m, x, z, r * (0.62f + 0.42f * rnd(i, 58)) * (0.35f + 0.65f * ease(k / 6)), i * 5 % 8, ex, ez, dark * smooth(k / 5), apart, i * 3 + 60);
        }
        for (int i = 0; i < 4; i++) { float a = 0.75f + 1.62f * i + 0.2f * sin(i * 5), d = r * (0.62f + 0.10f * (i % 2)), x = cos(a) * d, z = sin(a) * d; if (t > 8 + 5 * i && len(x - ex, 0, z - ez) > 2) figure(m, x, z, a + PI, 0.12f, 0.95f * smooth((t - 8 - 5 * i) / 6) * clamp(1.05f - len(x - ex, 0, z - ez) / (r * 3.4f)), clamp((t - dur * 0.74f - 3 * i) / 10), 90 + i); }
        for (int i = 0; i < 4; i++) layer(m, 0, 0.10f + 0.30f * i * in, 0, r * (1.12f - 0.07f * i), mix(0.95f, i == 0 ? 0 : 0.10f + 0.10f * i, in), 0.16f, t + 25 * i, i < 1 ? SLATE : i < 2 ? COLD : i < 3 ? PALE : WHITE, 0.92f * in * left);
        for (int o = 0; o < 2; o++) for (int i = 0; i < 5; i++) { float a = TAU * (i + 0.33f * o) / 5 + (o - 1) * 0.004f * t, q = mix(1.5f, o == 0 ? 1.05f : o == 1 ? 0.80f : 0.56f, in) * r, h = r * (o == 0 ? 0.42f : o == 1 ? 0.26f : 0.13f) * in * (0.8f + 0.3f * rnd(i, 71 + o)) * (1 - 0.6f * end); bank(m, 0, 0.02f, 0, q, a - 0.85f, a + 0.85f, h, -0.10f * r * (o == 0 ? 1 : 0.4f), t, i + o * 5 + 1, o == 0 ? COLD : SLATE, o == 1 ? PALE : WHITE, 0.92f * smooth(t / 5 + 0.2f) * left); }
        float beat = t % 10; if (t > 8 && t < dur - 8) { float k = beat / 10; bank(m, 0, 0.05f, 0, r * mix(0.95f, 0.16f, ease(k)), 0, TAU, r * 0.13f * sin(PI * clamp(k * 1.05f)), -0.4f, t, 21, COLD, WHITE, 0.95f * sin(PI * clamp(k * 1.05f))); }
        for (int i = 0, n = m.some(90, 36); i < n; i++) { float a = TAU * rnd(i, 91) + t * 0.002f, q = (float) Math.sqrt(rnd(i, 92)), d = r * (0.30f + 0.85f * q) * mix(1.4f, 1, in), h = r * (0.08f + 0.24f * rnd(i, 93) * q) * in * (1 - 0.6f * smooth(end * 2 - 1)); haze(m, cos(a) * d, h * (0.95f + (i % 4 == 0 ? 1.1f : 0)), sin(a) * d, r * (0.22f + 0.26f * rnd(i, 94)), h, i % 4 == 1 ? COLD : i % 4 == 2 ? WHITE : PALE, 0.58f * smooth(t / 7 + 0.2f - 0.6f * rnd(i, 95)) * left); }
        for (int i = 0, n = m.some(34, 14); i < n; i++) { float a = TAU * rnd(i, 81) + t * 0.004f * (i % 2 == 0 ? 1 : -1), d = r * (0.45f + 0.65f * rnd(i, 82)), y = 0.5f + r * 0.52f * rnd(i, 83) * in; strand(m, cos(a) * d, y, sin(a) * d, -sin(a), cos(a), r * (0.18f + 0.20f * rnd(i, 84)) * (1 + 0.8f * end), r * (0.018f + 0.026f * rnd(i, 85)), i % 3 == 0 ? COLD : i % 3 == 1 ? PALE : WHITE, rnd(i, 86) + t * 0.002f, 0.88f * smooth(t / 6 - rnd(i, 87)) * left); }
    }

    // ------------------------------------------------------------------ Concealing Fog: the false giants
    /** The caster's own shape, huge, thrown on the fog like a shadow, its feet lost in it; arm = how far it has thrown out its arm, as the caster does. */
    private static void giant(MagicMesh m, float x, float z, float high, float arm, int side, int col, float left) {
        float ex = m.eye(0), ez = m.eye(2), far = len(ex, 0, ez), dx = ex - x, dz = ez - z, l = Math.max(0.01f, len(dx, 0, dz)), w = high * 0.45f; left *= smooth((l - 2) / 2) * (1 - 0.8f * smooth((x * ex + z * ez) / Math.max(0.1f, len(x, 0, z) * far) * 4 - 1.5f) * smooth((far - 2) / 2)); if (left < 0.03f) return;      // one that stands between the watcher and the caster hides nothing
        for (int k = 0; k < 2; k++) { float on = left * Math.min(1, 2 * (k == 0 ? 1 - arm : arm)), u = 0.43825f + 0.03125f * k; if (on < 0.03f) continue; for (int i = 0; i < 4; i++) { float s = i == 0 || i == 3 ? -w : w; Q[i * 5] = x - dz / l * s; Q[i * 5 + 1] = i < 2 ? -0.05f * high : high; Q[i * 5 + 2] = z + dx / l * s; Q[i * 5 + 3] = u + ((i == 0 || i == 3) == side > 0 ? 0 : 0.02975f); Q[i * 5 + 4] = i < 2 ? 0.997f : 0.003f; C[i] = alpha(col, mix(0.60f, 1, on) * (i < 2 ? 0.66f : 1)); } m.face(OWN, false, Q, C); }
    }
    /** Fog closes round the caster and goes with them; on its wall stand their shadows, thrice their size, now here, now there, each doing what the caster does. Nobody knows which way they are. */
    private static void conceal(MagicMesh m, float t, float dur, float r) {
        float in = ease((t + 1) / 8), end = clamp((t - dur * 0.82f) / (dur * 0.18f)), left = 1 - smooth(end * 1.4f - 0.4f);
        for (int i = 0; i < 3; i++) layer(m, 0, 0.10f + 0.26f * i * in, 0, r * (1.15f - 0.08f * i) * in, i == 0 ? 0 : 0.25f, 0.12f, t + 22 * i, i == 0 ? COLD : i == 1 ? PALE : WHITE, 0.85f * left);
        for (int o = 0; o < 2; o++) {                                              // the fog behind the shadows, the shadows, the fog before them
            for (int i = 0, n = m.some(58, 24); i < n; i++) { float a = TAU * (i * 0.382f) + t * 0.004f * (o == 0 ? 1 : -1), q = o == 0 ? 0.98f + 0.18f * rnd(i, 201) : 0.62f + 0.34f * rnd(i, 202), h = r * (o == 0 ? 0.20f + 0.30f * rnd(i, 203) : 0.10f + 0.13f * rnd(i, 204)) * in * (1 - 0.65f * end), d = r * q * mix(1.35f, 1, in); haze(m, cos(a) * d, h * (0.9f + (o == 0 && i % 3 == 0 ? 0.9f : 0)), sin(a) * d, r * (0.26f + 0.22f * rnd(i, 205)) * (1 + 0.6f * end), h, i % 4 == 0 ? COLD : i % 4 == 1 ? WHITE : PALE, (o == 0 ? 0.62f : 0.50f) * smooth(t / 6 + 0.3f - 0.5f * rnd(i, 206)) * left); }
            if (o == 0) for (int i = 0; i < 9; i++) { float life = 34 + 8 * rnd(i, 211), born = 5 + i * dur * 0.085f, k = (t - born) / life; if (k <= 0 || k >= 1) continue; float a = 0.55f + i * 2.40f + 0.25f * (k - 0.5f) * (i % 2 == 0 ? 1 : -1), show = smooth(k * 4) * smooth((1 - k) * 4) * left, arm = smooth((k - 0.30f) * 5) * (1 - smooth((k - 0.74f) * 5)); giant(m, cos(a) * r * 1.45f, sin(a) * r * 1.45f, r * (0.62f + 0.14f * rnd(i, 212)) * (1 + 0.10f * k), arm, i % 2 == 0 ? 1 : -1, i % 3 == 0 ? SLATE : DUSK, 0.92f * show); }
        }
        for (int i = 0, n = m.some(18, 8); i < n; i++) { float a = TAU * rnd(i, 221) + t * 0.006f, d = r * (0.55f + 0.5f * rnd(i, 222)), y = 0.4f + r * 0.42f * rnd(i, 223) * in; strand(m, cos(a) * d, y, sin(a) * d, -sin(a), cos(a), r * (0.18f + 0.18f * rnd(i, 224)) * (1 + end), r * 0.02f, i % 2 == 0 ? PALE : WHITE, rnd(i, 225) + t * 0.002f, smooth(t / 6 - rnd(i, 226)) * left); }
    }

    // ------------------------------------------------------------------ Condensed Mist Bullets
    /** A picture of the see-through sheet on a plate: middle, half axis a (to its right), half axis b (upwards), u from..to. */
    private static void plate(MagicMesh m, float x, float y, float z, float ax, float ay, float az, float bx, float by, float bz, float u0, float u1, int col, float left) {
        if (left < 0.02f) return; for (int i = 0; i < 4; i++) { float a = i == 0 || i == 3 ? -1 : 1, b = i < 2 ? -1 : 1; Q[i * 5] = x + ax * a + bx * b; Q[i * 5 + 1] = y + ay * a + by * b; Q[i * 5 + 2] = z + az * a + bz * b; Q[i * 5 + 3] = a < 0 ? u0 : u1; Q[i * 5 + 4] = b < 0 ? 0.997f : 0.003f; C[i] = alpha(col, left); } m.face(OWN, false, Q, C);
    }
    /** A torn hoop across the line of flight: dense along its inner edge (radius in), it hangs outward in threads as broad as wide; lean = how far the threads lag along x. */
    private static void hoop(MagicMesh m, float x, float in, float wide, float lean, float v, int col, int far, float left) {
        if (left < 0.02f || Math.abs(m.eye(0) - x) < 1.3f && len(0, m.eye(1), m.eye(2)) < in + wide + 1) return; int n = m.some(20, 12);
        for (int o = 0; o < 3; o++) { for (int i = 0; i <= n; i++) for (int j = 0; j <= 2; j++) { float a = TAU * (i % n) / n, f = j / 2f, q = in * (1 + 0.04f * sin(a * 3 + v * 9)) + wide * (f - 0.5f) * (o == 0 ? 2.6f : o == 1 ? 1.5f : 1.2f) * (0.85f + 0.25f * sin(a * 4 + v * 17)) + (o == 1 ? -0.12f : 0.1f) * wide; m.node(x + lean * f * f, sin(a) * q, cos(a) * q, o < 2 ? f : WISP + STRIP * f, o < 2 ? 0.5f : 2f * i / n + v, alpha(o == 0 ? far : o == 1 ? shade(col, 0.85f + 0.15f * sin(a)) : blend(col, far, 0.5f), left * (o == 0 ? 0.62f : o == 1 ? 0.80f : 0.50f))); } m.net(o < 2 ? SOFT : OWN, false, 3); }
    }
    /** The spell leaves the hand a little below the eye and is on the crosshair after nine blocks. */
    private static float low(float x) { float k = Math.max(0, 1 - x / 9); return -0.34f * k * k; }
    /** True for the caster's own eyes in a cast: they are on the line of the spell. */
    private static boolean mine(MagicMesh m, float len) { return m.eye(0) > -0.7f && m.eye(0) < len + 1 && Math.abs(m.eye(2)) < 0.45f && Math.abs(m.eye(1)) < 0.9f; }
    /** Where each of the four waits round the palm (up, right), how big it is and which way it is wound. */
    private static final float[] FOUR = {0.16f, -1.00f, 1.00f, 1, -0.34f, 0.92f, 0.78f, -1, 0.66f, 0.55f, 1.18f, -1, -0.62f, -0.42f, 0.66f, 1};
    /** Condensed Mist Bullets, the whole volley in one: the fog of the place runs in over the ground, once, and up into the palm; out of it four shells are wound, none like the other. One after the other they leave, swing round each other and strike the same foe, blow on blow. */
    private static void bullet(MagicMesh m, float t, float dur, float len, float p) {
        for (int i = 0, n = m.some(18, 9); i < n && t < 8.5f; i++) for (int j = 0; j < 7; j++) {      // the ground fog draws together in long low streams
            float a = TAU * (i + 0.4f * rnd(i, 231)) / n, k = clamp((t + 0.6f) / 8.5f), far = 6.5f + 1.5f * rnd(i, 232), q = far * (1 - ease(clamp(k * 1.9f - 0.9f * (1 - j / 6f) * 0.8f))) * (0.35f + 0.65f * j / 6f), w = a + 0.9f * (1 - q / far), up = smooth(1 - q / 1.5f); if (q < 0.12f) continue;
            haze(m, 1.5f + cos(w) * q, mix(-1.38f + 0.03f * q, -0.25f, up), sin(w) * q, (0.95f + 0.18f * q) * (1 - 0.6f * up), (0.24f + 0.05f * q) * (1 + 0.6f * up), (i + j) % 4 == 0 ? SLATE : (i + j) % 4 == 1 ? COLD : (i + j) % 4 == 2 ? PALE : WHITE, 0.66f * smooth(t + 0.6f) * smooth(q * 2) * (1 - smooth(k * 4 - 3))); }
        for (int o = 0; o < 4; o++) {
            float late = 1.5f * o, u = t + 0.6f - late, x = Math.min(len, Math.max(2.3f, 1.8f * u)), f = clamp((x - 2.3f) / (len - 2.3f)), y0 = FOUR[o * 4], z0 = FOUR[o * 4 + 1], way = FOUR[o * 4 + 3], s = 0.44f * FOUR[o * 4 + 2] * (0.25f + 0.75f * smooth((t + 1.2f - 0.4f * o) / 3)), hit = u - len / 1.8f, turn = 2.6f * f * way, y = (y0 * cos(turn) - z0 * sin(turn)) * (1 - f) + 0.25f * y0 * f, z = (z0 * cos(turn) + y0 * sin(turn)) * (1 - f) + 0.25f * z0 * f;
            if (hit < 0.3f && s > 0.05f) {
                if (f > 0) for (int g = 0; g < 2; g++) { int n = 10; float tail = (1.8f + 0.7f * (o % 3)) * Math.min(1, 6 * f); for (int i = 0; i < n; i++) { float e = i / (n - 1f), a = way * (e * (4 + o) - t * 1.6f) + g * PI, q = s * (0.55f + 0.5f * e); at(i, Math.max(1.4f, x - tail * e), y + sin(a) * q, z + cos(a) * q, s * (0.85f - 0.55f * e)); A[i] = 1 - e * e; D[i] = 1 - e; L[i] = 0; } rope(m, n, false, 1, 0, 0, 0, g == 0 ? COLD : WHITE, DUSK, 0.66f); }
                puff(m, x, y, z, s * 2.6f, SLATE, 0.66f); puff(m, x, y, z, s * 1.4f, NIGHT, 1); for (int i = 0; i < 6; i++) { float a = way * (t * 0.9f) + i * 1.05f; puff(m, x - 0.2f * i * s, y + sin(a) * s * 0.95f, z + cos(a) * s * 0.95f, s * 0.85f, i % 3 == 0 ? COLD : i % 3 == 1 ? PALE : WHITE, 0.55f); }
                if (o != 1) coil(m, x, y, z, s * 1.55f, way * (-t * 1.1f + o), way, o == 2 ? 0.66f : 1, SLATE, 0.90f); coil(m, x, y, z, s * (o == 1 ? 1.55f : 1.25f), way * (-t * (1.5f + 0.25f * o) + 2), way, 1, o == 3 ? COLD : PALE, 0.92f); if (o != 3) coil(m, x + 0.1f, y, z, s * 0.85f, way * (-t * 2.2f + 4 + o), o == 2 ? -way : way, 1, 0xFFFFFFFF, 0.80f);
            }
            for (int i = 0; i < 6; i++) { float from = 3 + (len - 4) * (i + 0.17f * o) / 6, age = (x - from) / 1.8f + Math.max(0, hit); if (age < 0 || age > 8 || x <= 2.3f) continue; haze(m, from, 0.3f * y0 * (1 - from / len), 0.5f * z0 * (1 - from / len), 0.75f + 0.12f * age, 0.24f + 0.035f * age, i % 2 == 0 ? COLD : PALE, 0.66f * (1 - smooth(age / 8))); }
            if (hit > -0.2f) gust(m, len - 0.1f * o, 0.25f * y0, 0.25f * z0, -1.5f, hit, 1.05f + 0.60f * FOUR[o * 4 + 2], 8, o);
        }
    }
    /** A round blast of pressure in fog, hollow in its middle: a dense ring that thins as it widens, fog thrown outward round it, the grass laid flat below. */
    private static void gust(MagicMesh m, float x, float y, float z, float gy, float hit, float wide, float life, int salt) {
        float k = clamp((hit + 0.3f) / life); if (k >= 1) return; float e = ease(k * 1.15f), go = 1 - smooth(k * 1.4f - 0.4f), q = wide * (0.22f + 1.0f * e); m.facing(x, y, z, F); float ux = F[3], uz = F[5], vx = F[6], vy = F[7], vz = F[8];
        for (int i = 0; i < 20; i++) { float a = TAU * i / 20, w = q * (1 + 0.09f * sin(a * 3 + salt * 2)), c = cos(a), v = sin(a); puff(m, x + (ux * c + vx * v) * w, y + vy * v * w, z + (uz * c + vz * v) * w, wide * (0.46f + 0.18f * e), v < -0.2f ? DUSK : v < 0.4f ? SLATE : COLD, 0.72f * go); puff(m, x + (ux * c + vx * v) * w * 0.9f, y + vy * v * w * 0.9f + 0.1f, z + (uz * c + vz * v) * w * 0.9f, wide * (0.25f + 0.12f * e), i % 3 == 0 ? PALE : WHITE, 0.80f * go); }
        if (k < 0.3f) { puff(m, x - 0.2f, y, z, wide * 0.9f, WHITE, 0.95f * (1 - k * 3.3f)); puff(m, x - 0.25f, y, z, wide * 0.45f, 0xFFFFFFFF, 1 - k * 3.3f); }
        for (int i = 0; i < 10; i++) { float a = TAU * (i + 0.5f * rnd(i, salt + 236)) / 10, w = q * (1.15f + 0.35f * rnd(i, salt + 237)); haze(m, x + (ux * cos(a) + vx * sin(a)) * w, Math.max(gy + 0.2f, y + vy * sin(a) * w), z + (uz * cos(a) + vz * sin(a)) * w, wide * (0.45f + 0.45f * e), wide * (0.24f + 0.10f * e), i % 3 == 0 ? SLATE : i % 3 == 1 ? PALE : WHITE, 0.58f * go); }
        if (salt % 2 == 0) for (int i = 0; i < 10; i++) { float a = TAU * (i + 0.5f) / 10, w = wide * (0.5f + 1.7f * e); haze(m, x + cos(a) * w, gy + 0.18f, z + sin(a) * w, wide * (0.6f + 0.4f * e), 0.20f + 0.1f * e, i % 2 == 0 ? COLD : WHITE, 0.60f * go * smooth(hit + 0.6f)); lie(m, x + cos(a) * w * 0.8f, gy + 0.03f, z + sin(a) * w * 0.8f, cos(a) * wide * 0.6f, sin(a) * wide * 0.6f, 0.16f, PALE, 0.62f * go); }
    }
    /** A soft patch that lies on the ground: its long half axis dx, dz and how broad it is. */
    private static void lie(MagicMesh m, float x, float y, float z, float dx, float dz, float broad, int col, float left) {
        left *= off(m, x, y, z, 0.9f, 2); if (left < 0.02f) return; float l = Math.max(0.01f, len(dx, 0, dz)), wx = -dz / l * broad, wz = dx / l * broad; for (int i = 0; i < 4; i++) { float a = i == 0 || i == 3 ? -1 : 1, b = i < 2 ? -1 : 1; Q[i * 5] = x + dx * a + wx * b; Q[i * 5 + 1] = y; Q[i * 5 + 2] = z + dz * a + wz * b; Q[i * 5 + 3] = a < 0 ? 0 : 1; Q[i * 5 + 4] = b < 0 ? 0 : 1; C[i] = alpha(col, left); } m.face(SOFT, false, Q, C);
    }
    /** A shell of wrung layers: eight ribs, dark and pale by turns, that twist round it from the tail to the blunt nose. */
    private static void shell(MagicMesh m, float x, float s, float t, int mid, int dark, int pale) {
        puff(m, x, low(x), 0, s * 1.55f, dark, 1); puff(m, x, low(x), 0, s * 1.15f, dark, 1); coil(m, x - 0.35f * s, low(x), 0, s * 1.55f, -t * 1.1f, 1, 1, mid, 0.95f); coil(m, x, low(x), 0, s * 1.35f, -t * 1.6f + 2, 1, 1, blend(mid, pale, 0.75f), 0.98f); coil(m, x + 0.2f * s, low(x), 0, s * 0.95f, -t * 2.1f + 4, 1, 1, 0xFFFFFFFF, 0.90f);
    }
    /** Fog wound up round a deep eye, turned to whoever looks, spinning. */
    private static void coil(MagicMesh m, float x, float y, float z, float half, float turn, float way, float thin, int col, float left) {
        left *= off(m, x, y, z, 0.7f + half * 0.5f, 1.4f + half); if (left < 0.02f) return; m.facing(x, y, z, F); float c = cos(turn) * half, e = sin(turn) * half; plate(m, x, y, z, (F[3] * c + F[6] * e) * way, F[4] * c * way + F[7] * e * way, (F[5] * c + F[8] * e) * way, (F[6] * c - F[3] * e) * thin, (F[7] * c - F[4] * e) * thin, (F[8] * c - F[5] * e) * thin, 0.8755f, 0.9995f, col, left);
    }
    /** A round blow of air at x: an empty middle, a dense torn ring that runs outward; on the ground (gy) the grass is pressed flat away from it and the fog rolls off. wide = how far it reaches, life in ticks. */
    private static void blow(MagicMesh m, float x, float gy, float hit, float wide, float life, int pale, int dark) {
        float k = clamp((hit + 0.3f) / life); if (k >= 1) return; float e = ease(k * 1.2f), go = 1 - smooth(k * 1.35f - 0.35f);
        for (int o = 0; o < 2; o++) hoop(m, x - 0.15f * o, wide * (0.30f + 0.95f * e), wide * (0.42f + 0.42f * e) * (1 + 0.2f * o), (o == 0 ? -0.35f : 0.45f) * wide * e, 0.37f * o + 0.02f * hit, o == 0 ? dark : pale, o == 0 ? COLD : pale, (o == 0 ? 0.85f : 1) * go);
        for (int i = 0; i < 8; i++) { float a = TAU * i / 8, q = wide * (0.35f + 1.0f * e); m.facing(x, 0, 0, F); haze(m, x + (F[3] * cos(a) + F[6] * sin(a)) * q, F[7] * sin(a) * q, (F[5] * cos(a) + F[8] * sin(a)) * q, 0.55f * wide * (0.6f + 0.6f * e), 0.30f * wide, i % 2 == 0 ? COLD : pale, 0.72f * go); }
        for (int i = 0, n = m.some(22, 10); i < n; i++) { float a = TAU * (i + 0.5f * rnd(i, 236)) / n, q0 = wide * (0.25f + 0.9f * e) , q1 = q0 + wide * (0.35f + 0.35f * rnd(i, 237)) * (1 - 0.5f * k), c = cos(a), s = sin(a), w = 0.10f; for (int j = 0; j < 4; j++) { float q = j < 2 ? q0 : q1, o = j == 0 || j == 3 ? -w : w; Q[j * 5] = x + c * q - s * o; Q[j * 5 + 1] = gy + 0.03f + (j < 2 ? 0 : 0.05f); Q[j * 5 + 2] = s * q + c * o; Q[j * 5 + 3] = WISP + (o < 0 ? 0 : STRIP); Q[j * 5 + 4] = 0.1f * i + (j < 2 ? 0 : 0.12f); C[j] = alpha(i % 2 == 0 ? pale : dark, (j < 2 ? 0.95f : 0.45f) * go); } m.face(OWN, false, Q, C); }
        for (int i = 0, n = m.some(12, 6); i < n; i++) { float a = TAU * i / n + 0.2f, q = wide * (0.4f + 1.5f * e); haze(m, x + cos(a) * q, gy + 0.24f * wide * (0.5f + 0.5f * sin(PI * k)), sin(a) * q, wide * (0.40f + 0.3f * e), wide * 0.20f * (1 - 0.4f * k), i % 3 == 0 ? COLD : i % 3 == 1 ? PALE : pale, 0.70f * go * smooth(hit + 0.8f)); }
    }

    // ------------------------------------------------------------------ Mist Ambush
    /** The caster comes apart into level slabs, a hand of mist shoots over the ground and rakes through everything on the way, and behind the foe the mist stands up and closes to a body: there they are again. */
    private static void ambush(MagicMesh m, float t, float dur, float len, float p) {
        float gy = -1, go = ease((t + 0.5f) / 5), x = len * go, end = smooth((t - dur + 7) / 7), away = clamp((t - 0.2f) / 7);
        if (away < 1 && off(m, 0, 0.6f, 0, 1.0f, 1.6f) > 0.5f) { floor = gy; figure(m, 0, 0, 0, 0.35f, 0.95f, away, 301); floor = 0; }
        for (int i = 0, n = m.some(34, 14); i < n; i++) { float f = i / (float) n, at = len * f, k = (go * 1.05f - f) * 2.4f; if (k <= 0) continue; float h = 0.22f + 0.30f * rnd(i, 261); haze(m, at, gy + h, 0.55f * sin(i * 2.4f) * (1 + 0.8f * end), 1.0f + 0.7f * rnd(i, 262) + end, h * (1 - 0.5f * end), i % 3 == 0 ? COLD : i % 3 == 1 ? PALE : WHITE, 0.62f * smooth(k) * (1 - end)); }
        for (int o = 0; o < 4; o++) { float z = (o - 1.5f) * 0.40f, on = smooth((t - 0.5f) / 1.5f) * (1 - smooth((t - 9) / 7)); for (int i = 0; i < 12; i++) { float f = i / 11f; at(i, mix(Math.max(0.6f, x - 9), x + 0.8f, f), gy + 0.75f + 0.25f * sin(f * 5 + o) + (o % 2 == 0 ? 0.25f : 0), z * (1 + 0.5f * (1 - f) * end) + 0.10f * sin(f * 9 + o * 2), 0.11f * (0.4f + f)); A[i] = smooth(f * 1.6f) * (i == 11 ? 0 : 1); D[i] = 0.75f * f; L[i] = 0; } rope(m, 12, false, 2, 0, 0, 0, PALE, NIGHT, 0.55f * on); rope(m, 12, true, 1.5f, 0.3f, o * 0.27f + t * 0.03f, 0.07f, WHITE, COLD, 0.95f * on); }      // the four furrows its claws leave
        for (int i = 0; i < 10; i++) { float k = clamp((t - 0.3f * (i % 4)) / 10), side = i % 2 == 0 ? 1 : -1; if (k > 0 && k < 1) { float x2 = len + 1.6f + 6.5f * ease(k) + 0.6f * (i / 2), y = gy + 0.30f + 0.42f * i % 1.9f, z = side * (1.7f + 0.3f * (i % 3) + 1.3f * k); haze(m, x2, y, z, 2.0f - 0.7f * k, 0.30f, i % 3 == 0 ? COLD : i % 3 == 1 ? PALE : WHITE, 0.75f * sin(PI * k)); if (i % 3 == 0) shred(m, x2 + 0.5f, y + 0.1f, z, 1.3f, 0.13f, i, PALE, 0.55f * sin(PI * k)); } }      // what came along runs on past the caster on both sides
        for (int o = 0; o < 4; o++) { float k = ease((t - 3.2f - 0.35f * o) / 2.4f), tear = smooth((t - 7 - 0.4f * o) / (dur - 9)); if (k <= 0) continue; for (int i = 0; i < 13; i++) { float f = i / 12f, q = f * k, w = q * 2 - 1, body = sin(PI * clamp(q * 0.94f + 0.03f)) * smooth((1 - f) * 3.5f + 0.02f); at(i, len - 2.0f - 0.5f * (1 - w * w) + 0.35f * o * 0.3f, gy + 1.15f + (1.15f - 0.48f * o) - 0.80f * w + tear * 0.25f * sin(o * 2 + i * 0.7f), 2.5f * w + 0.25f * o - tear * (o % 2 == 0 ? 0.9f : -0.7f), 0.24f * body * (1 - 0.5f * tear)); A[i] = (0.35f + 0.65f * f) * (1 - tear); D[i] = 0.5f; L[i] = 0; } rope(m, 13, false, 2.0f, 0, 0, 0, DUSK, NIGHT, 0.85f); rope(m, 13, true, 1.25f, 0, 0.23f * o, 0.05f, WHITE, WHITE, 1); rope(m, 13, false, 0.55f, 0, 0, 0, WHITE, WHITE, 0.95f); }      // four claws of mist rake across the foe
        for (int o = 0; o < 2; o++) { float u = t - 0.2f - 2.4f * o; if (u > 0 && u < 14) crescent(m, len + 2.6f + 2.4f * ease(u / 9), gy + 1.75f, 0, 2.5f + 0.7f * ease(u / 9), o == 0 ? 0.62f : 2.52f, ease(u / 2.2f), 0.40f * (1 - 0.6f * smooth((u - 4) / 9)), o + 3, 1 - smooth((u - 5) / 8)); if (u > 0 && u < 14) for (int i = 0; i < 9; i++) { float a = 2.3f * i / 8 - 1.15f, w = 2.5f + 0.7f * ease(u / 9), g = o == 0 ? 0.62f : 2.52f, h = w * sin(a), v = w * 0.75f * (cos(a) - 0.62f), k = 0.25f + 0.09f * u; puff(m, len + 2.5f + 2.4f * ease(u / 9) + 0.35f * w * cos(a), gy + 1.75f + h * sin(g) + v * cos(g), h * cos(g) - v * sin(g), k + 0.15f * rnd(i, 475), i % 3 == 0 ? COLD : i % 3 == 1 ? PALE : WHITE, 0.60f * smooth((ease(u / 2.2f) * 8 - i)) * (1 - smooth((u - 6) / 8))); } }      // its two cuts cross and run on ahead of the caster
        if (t > 2) { float k = clamp((t - 2) / 9); for (int i = 0, n = m.some(26, 12); i < n; i++) { float a = TAU * i * 0.382f + t * 0.10f, f = i / (float) n, d = 0.30f + 1.7f * (1 - ease(k)) * (0.5f + f), y = gy + 2.0f * f; shred(m, len + cos(a) * d, y, sin(a) * d, 0.62f, 0.20f, i, i % 3 == 0 ? SLATE : i % 3 == 1 ? COLD : WHITE, 0.72f * sin(PI * clamp(k * 1.02f))); } float wide = ease((t - 7) / 9); for (int i = 0; i < 10; i++) { float a = TAU * i / 10; haze(m, len + cos(a) * 2.2f * wide, gy + 0.3f, sin(a) * 2.2f * wide, 1.0f, 0.3f, i % 2 == 0 ? PALE : WHITE, 0.55f * smooth(t - 6) * (1 - end)); } }
    }

    /** One curved cut of mist standing across the way: thin at both ends, thick in its belly, drawn from one end to the other. tilt = how it lies, drawn 0..1 = how much of it is there. */
    private static void crescent(MagicMesh m, float x, float y, float z, float wide, float tilt, float drawn, float fat, int salt, float left) {
        if (left < 0.03f || drawn < 0.05f) return; float c = cos(tilt), e = sin(tilt);
        for (int i = 0; i < 15; i++) { float f = i / 14f * drawn, a = 2.5f * f - 1.25f, u = wide * sin(a), v = wide * 0.75f * (cos(a) - 0.62f); at(i, x + 0.35f * wide * cos(a), y + u * e + v * c, z + u * c - v * e, fat * (float) Math.pow(sin(PI * clamp(i / 14f * 0.96f + 0.02f)), 1.3f)); A[i] = 1; D[i] = 0.35f + 0.5f * (1 - i / 14f); L[i] = 0; }
        rope(m, 15, false, 1.9f, 0.25f, 0, 0, SLATE, NIGHT, 0.75f * left); rope(m, 15, true, 1.5f, 0.35f, salt * 0.31f, 0.06f, WHITE, COLD, 0.95f * left); rope(m, 15, false, 0.42f, -0.35f, 0, 0, 0xFFFFFFFF, WHITE, left);
    }

    // ------------------------------------------------------------------ Mist Veil: the web of mist
    /** One thread of the web: hangs a little between two places. */
    private static void thread(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float sag, float w, int n, int col, float left) {
        if (left < 0.02f) return; for (int i = 0; i < n; i++) { float f = i / (n - 1f); at(i, mix(x0, x1, f), mix(y0, y1, f) - sag * 4 * f * (1 - f), mix(z0, z1, f), w); A[i] = 1; D[i] = L[i] = 0; } rope(m, n, false, 5.5f, 0, 0, 0, COLD, COLD, 0.42f * left); rope(m, n, false, 1.5f, 0, 0, 0, WHITE, WHITE, 0.72f * left);
    }
    private static float webX, webY, webZ;
    /** A knot of the web: spoke i, turn f (0 = middle, 1 = rim); the web is a wide low funnel. */
    private static void knot(int i, float f, float r, float t) { float a = TAU * (i + 0.5f) / 13 + 0.10f * sin(i * 3.1f), q = r * (0.22f + 0.78f * f) * (1 + 0.07f * sin(i * 2.3f)); webX = cos(a) * q; webZ = sin(a) * q; webY = 0.12f + (0.45f + 1.75f * (0.75f + 0.25f * sin(i * 1.9f))) * f * f + 0.03f * sin(t * 0.8f + i + f * 6); }
    /** Out of the caster's feet threads of mist shoot to all sides and up; a second thread runs round and round and ties them to a web hung with dew, all the way out to its rim. Then it is torn, thread by thread, and what is left drifts off as fog. */
    private static void web(MagicMesh m, float t, float dur, float r) {
        float shot = ease((t + 1) / 5), end = clamp((t - dur * 0.62f) / (dur * 0.38f)), left = 1 - smooth(end * 1.6f - 0.6f);
        layer(m, 0, 0.07f, 0, r * 1.05f * shot, 0, 0.06f, t, COLD, 0.70f * left);
        for (int i = 0; i < 13; i++) { float cut = clamp(end * 2 - rnd(i, 271)); knot(i, 0, r, t); float x = webX, y = webY, z = webZ; knot(i, 0.55f * shot, r, t); thread(m, x, y, z, webX, webY - 0.5f * cut, webZ, 0.05f, 0.026f, 3, WHITE, 1 - cut); x = webX; y = webY - 0.5f * cut; z = webZ; knot(i, 1.06f * shot, r, t); thread(m, x, y, z, webX, webY - 0.7f * cut, webZ, 0.03f + 0.2f * cut, 0.030f, 4, WHITE, 1 - cut); }
        for (int i = 0; i < 13 * 6; i++) { float f = i / 78f, on = clamp((t * 1.9f - 2 - f * 13)), cut = clamp(end * 2.4f - 1.3f * rnd(i, 272)); if (on <= 0 || cut >= 1) continue; knot(i % 13, 0.10f + 0.92f * f, r, t); float x = webX, y = webY, z = webZ; knot((i + 1) % 13, 0.10f + 0.92f * (i + 1) / 78f, r, t); thread(m, x, y - 0.8f * cut * cut, z, mix(x, webX, on), mix(y, webY, on) - 0.4f * cut * cut, mix(z, webZ, on), (0.03f + 0.10f * f) * on + 0.3f * cut, 0.018f + 0.010f * f, 4, i % 4 == 0 ? PALE : WHITE, 0.9f * (1 - cut)); }
        for (int o = 0; o <= 4; o++) for (int i = 0; i <= 13; i++) { float f = o / 4f, on = smooth((t * 1.9f - 4 - f * 13) / 4), low = 1 - 0.75f * smooth(end * 1.3f); knot(i % 13, 0.12f + 0.90f * f, r, t); m.node(webX, webY * low, webZ, VEIL + fold(i * 0.77f), f * 0.55f + 0.004f * t, alpha(o < 2 ? COLD : PALE, 0.66f * on * left * (o == 0 || o == 4 ? 0.35f : 1) * off(m, webX, webY, webZ, 1.2f, 2.4f))); } m.net(OWN, false, 14);      // the veil that hangs in it
        for (int i = 0; i < 26; i++) { float f = 0.45f + 0.5f * rnd(i, 295), on = smooth((t * 1.9f - 4 - f * 13) / 4); knot(i % 13, f, r, t); haze(m, webX, webY * (1 - 0.6f * end) * (0.55f + 0.4f * rnd(i, 296)), webZ, 0.7f + 0.5f * rnd(i, 297) + end, 0.28f, i % 2 == 0 ? PALE : WHITE, 0.42f * on * left); }
        for (int i = 0, n = m.some(44, 16); i < n; i++) { float f = 0.2f + 0.8f * rnd(i, 281), on = smooth((t * 1.9f - 4 - f * 13) / 3); if (on <= 0) continue; knot(i * 5 % 13, 0.10f + 0.92f * (((int) (f * 6)) * 13 + i * 5 % 13) / 78f, r, t); float drop = Math.max(0, t - dur * 0.62f - 5 * rnd(i, 282)), y = webY - 0.05f - 0.045f * drop * drop; if (y < 0.03f) continue; puff(m, webX, y, webZ, 0.075f * on, DUSK, 0.55f); puff(m, webX, y + 0.012f, webZ, 0.045f * on, WHITE, 0.95f); }      // dew on the knots; it falls when the web tears
        for (int i = 0, n = m.some(30, 12); i < n; i++) { float a = TAU * i * 0.382f + t * 0.01f, d = r * (0.25f + 0.85f * (float) Math.sqrt(rnd(i, 291))) * (0.5f + 0.5f * shot), h = 0.16f + 0.26f * rnd(i, 292) + 0.35f * end; haze(m, cos(a) * d, h, sin(a) * d, 0.9f + 0.8f * rnd(i, 293) + end, h, i % 3 == 0 ? COLD : i % 3 == 1 ? PALE : WHITE, 0.50f * smooth(t / 4 + 0.2f) * left); }
    }

    // ------------------------------------------------------------------ Ultimate: the one who stands in the fog
    /** The hooded giant of mist, R = the field's radius; it stands at the far side of the field and looks at the caster. up = how far it is out of the fog, lift = its arms go up, down = its hands fall to the ground between them. */
    private static void colossus(MagicMesh m, float R, float up, float lift, float down, float loose, float t, float left) {
        if (up < 0.03f || left < 0.02f) return; float h = R * 0.55f, top = h * up, bx = 1.32f * R, bend = 0.17f * R * down, sway = 0.012f * R * sin(t * 0.045f), dx = m.eye(0) - bx, dz = m.eye(2), l = Math.max(0.1f, len(dx, 0, dz)); dx /= l; dz /= l;
        float hx = bx - bend * 0.68f, hy = top - 0.175f * h - 0.10f * h * down, sz = sway * 0.7f, sx = bx - bend * 0.45f, sy = top - 0.31f * h - 0.06f * h * down;
        for (int o = 0; o < 2; o++) {                                              // its cloak: a dark one behind, a pale one before it, between them the empty hood
            for (int j = 0; j <= 7; j++) for (int i = 0; i <= 4; i++) { float g = j / 7f, s = (i / 2f - 1) * h * (o == 0 ? 0.62f : 0.58f), bulge = 0.10f * h * (1 - (i / 2f - 1) * (i / 2f - 1)) - (o == 0 ? 0.05f * h : 0), back = bend * g * g; m.node(bx - back + dx * bulge - dz * s, top * g * (1 - 0.10f * down * g) + (o == 0 ? 0.015f * h : 0), dz * bulge + dx * s + sway * g + 0.010f * R * sin(g * 7 - t * 0.05f + o * 2) * (1 - g), 0.251f + 0.03075f * i, 0.003f + 0.994f * up * (1 - g), alpha(o == 0 ? DUSK : j < 3 ? COLD : SLATE, left * (j == 0 ? 0.50f : o == 0 ? 0.88f : 1) * (1 - 0.35f * loose * (0.5f + 0.5f * sin(i * 2.3f + j * 1.7f))))); } m.net(OWN, false, 5);
            if (o == 0) for (int k = 0; k < 5; k++) puff(m, hx + dx * 0.01f * h, hy + (k - 2) * 0.020f * h, sz + dz * 0.01f * h, h * 0.125f, k % 2 == 0 ? NIGHT : 0xFF0B1319, smooth(up * 3 - 0.9f) * smooth(left * 2) * (1 - smooth(loose * 1.6f - 0.5f)));
        }
        for (int i = 0; i < 16; i++) { float g = i / 15f; haze(m, bx + dx * 0.15f * R - dz * R * 0.55f * sin(i * 2.4f) * (1 - 0.4f * g), R * (0.03f + 0.20f * g * g * up), dz * 0.15f * R + dx * R * 0.55f * sin(i * 2.4f) * (1 - 0.4f * g), R * (0.26f - 0.08f * g), R * (0.09f + 0.02f * (i % 3)), i % 3 == 0 ? COLD : i % 3 == 1 ? PALE : WHITE, 0.85f * smooth(up * 3) * left); }      // it stands in fog up to its knees
        for (int s = -1; s <= 1; s += 2) {                                         // shoulder, elbow, wrist; then the hand
            float wx = mix(mix(bx - 0.05f * R, 1.08f * R, lift), 0.62f * R, down), wy = mix(mix(top * 0.30f, top * 0.76f, lift), 0.16f * R, down), wz = s * R * mix(mix(0.17f, 0.38f, lift), 0.22f, down), ex = mix(sx, wx, 0.45f) + 0.03f * R, ey = mix(sy, wy, 0.42f) + 0.02f * R * lift, ez = s * R * mix(0.22f, 0.33f, Math.max(lift, down));
            for (int i = 0; i <= 8; i++) for (int k = 0; k <= 4; k++) { float f = 0.04f + 0.92f * i / 8, g = 1 - f, q = k / 4f, hang = R * 0.30f * (0.35f + 0.65f * sin(PI * Math.min(1, f * 0.72f + 0.18f))) * mix(0.75f, 1, lift); m.node(g * g * sx + 2 * g * f * ex + f * f * wx + 0.03f * R * q * q * down, Math.max(0.05f, g * g * sy + 2 * g * f * ey + f * f * wy + 0.02f * R - hang * q), sz * g + g * g * s * 0.10f * R + 2 * g * f * ez + f * f * wz + 0.012f * R * sin(f * 9 + q * 3 + t * 0.07f) * q, 0.37575f + 0.061f * i / 8, 0.003f + 0.994f * q, alpha(k < 2 ? SLATE : COLD, left * smooth(up * 2 - 0.5f) * (1 - 0.18f * q) * (1 - 0.3f * loose))); } m.net(OWN, false, 5);      // its sleeve hangs from the arm like a curtain
            for (int i = 0; i < 9; i++) { float f = i / 8f, g = 1 - f; at(i, g * g * sx + 2 * g * f * ex + f * f * wx, g * g * sy + 2 * g * f * ey + f * f * wy, sz * g + g * g * s * 0.10f * R + 2 * g * f * ez + f * f * wz, R * mix(0.045f, 0.030f, f)); A[i] = 0.92f - 0.35f * f; D[i] = 0.18f; L[i] = 0.2f + loose; } limb(m, 9, 0.3f + s * 0.1f, 0.09f, t, left);
            palm(m, wx, wy, wz, mix(-0.22f, -0.85f, down), mix(1, -0.62f, down), s * mix(0.20f, -0.22f, down), mix(-1, 0.6f, down), mix(-0.25f, -0.8f, down), 0, R * 0.235f, mix(0.18f, 0.12f, down) + 0.10f * sin(t * 0.07f + s), s < 0, loose, t, smooth(up * 2 - 0.6f) * left);
        }
    }
    /** One great hand, painted: broad palm, tapered fingers, folds and torn edges like the sleeves; d = where the fingers point, n = where the palm looks. A dark one lies behind a pale one. */
    private static void palm(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float nx, float ny, float nz, float s, float curl, boolean mirror, float loose, float t, float left) {
        float l = len(dx, dy, dz); dx /= l; dy /= l; dz /= l; float k = nx * dx + ny * dy + nz * dz; nx -= k * dx; ny -= k * dy; nz -= k * dz; l = Math.max(1e-4f, len(nx, ny, nz)); nx /= l; ny /= l; nz /= l; float wx = dy * nz - dz * ny, wy = dz * nx - dx * nz, wz = dx * ny - dy * nx;
        for (int o = 0; o < 2; o++) { for (int j = 0; j <= 8; j++) { float f = j / 8f, bend = curl * 2.2f * Math.max(0, f - 0.42f) * Math.max(0, f - 0.42f), e = (f - 0.10f) * (1 - 0.35f * bend) * s; for (int i = 0; i <= 6; i++) { float q = i / 3f - 1, cup = (0.10f * q * q + bend - 0.012f * o + 0.02f * sin(f * 8 + q * 4 + t * 0.08f)) * s, w = q * 0.5f * s; m.node(x + dx * e + nx * cup + wx * w, y + dy * e + ny * cup + wy * w, z + dz * e + nz * cup + wz * w, 0.501f + 0.123f * (mirror ? 1 - i / 6f : i / 6f), 0.997f - 0.994f * f, alpha(o == 0 ? DUSK : f > 0.6f ? blend(COLD, PALE, 0.35f) : f > 0.3f ? COLD : SLATE, left * (o == 0 ? 0.55f : 0.95f) * (1 - 0.35f * loose * (0.5f + 0.5f * sin(i * 2.3f + j * 1.7f))))); } } m.net(OWN, false, 7); }
        for (int i = 0; i < 4; i++) haze(m, x + dx * s * 0.10f * (i - 1), y + dy * s * 0.10f * (i - 1), z + dz * s * 0.10f * (i - 1), s * 0.30f, s * 0.10f, i % 2 == 0 ? COLD : PALE, 0.55f * left);      // the wrist is lost in fog
    }
    /** The field of fog of the ultimate: n wide patches, high = how deep it is, spread = how far out it lies. */
    private static void flood(MagicMesh m, float R, float spread, float high, float t, int n, int salt, float left) {
        for (int i = 0; i < n; i++) { float a = TAU * i * 0.382f + t * 0.002f, q = (float) Math.sqrt((i + 0.5f) / n), d = R * spread * (0.16f + 0.90f * q), h = high * (0.35f + 0.65f * rnd(i, salt)) * (0.35f + 0.65f * q); haze(m, cos(a) * d, h * 0.95f, sin(a) * d, R * (0.16f + 0.16f * rnd(i, salt + 1)), h, i % 4 == 0 ? SLATE : i % 4 == 1 ? WHITE : i % 4 == 2 ? COLD : PALE, 0.62f * left); }
        for (int i = 0, k = m.some(34, 14); i < k; i++) { float a = TAU * i * 0.382f - t * 0.006f, d = 1.8f + 5.2f * (i + 0.5f) / k, h = 0.16f + 0.05f * d * rnd(i, salt + 2); haze(m, cos(a) * d, h, sin(a) * d, 0.9f + 0.22f * d, h * 1.1f, i % 3 == 0 ? COLD : i % 3 == 1 ? WHITE : PALE, 0.70f * left * Math.min(1, spread * 1.5f)); }      // and small ones close round the caster
    }
    /** Ultimate, the wind-up (140 ticks): fog floods the field, and behind the caster something vast stands up out of it, hooded, without a face; it spreads its arms, its sleeves hang down like the thousand fogs, and it lifts both hands over the field. */
    private static void rising(MagicMesh m, float t, float dur, float R) {
        float k = t / dur, spread = ease(k * 1.7f + 0.03f); flood(m, R, spread, 0.6f + 1.3f * smooth(k * 1.4f), t, m.some(150, 60), 311, smooth(t / 6 + 0.2f)); colossus(m, R, ease(clamp((k - 0.10f) / 0.45f)), smooth((k - 0.42f) / 0.42f), 0, 0.25f * (1 - smooth(k * 1.5f)), t, 1);
        for (int i = 0, n = m.some(20, 8); i < n; i++) { float a = TAU * rnd(i, 321) + t * 0.004f, d = R * (0.35f + 0.6f * rnd(i, 322)), y = 1 + R * 0.35f * rnd(i, 323) * smooth(k * 2); strand(m, cos(a) * d, y, sin(a) * d, -sin(a), cos(a), R * (0.08f + 0.10f * rnd(i, 324)), R * 0.010f, i % 2 == 0 ? PALE : WHITE, rnd(i, 325) + t * 0.002f, 0.75f * smooth(k * 5 - rnd(i, 326))); }
    }
    /** A wave of fog that rolls out over the field in broken banks: how far it is (0..1), its height, how many banks. */
    private static void bore(MagicMesh m, float R, float k, float high, int banks, int salt, float t, float left) {
        if (k <= 0 || left < 0.02f) return; for (int b = 0; b < banks; b++) { float mid = TAU * (b + 0.35f * rnd(b, salt)) / banks, half = PI / banks * 1.05f, late = clamp(k * (0.86f + 0.24f * rnd(b, salt + 1))), run = R * mix(0.24f, 1, late); float h = high * (0.8f + 0.4f * rnd(b, salt + 2)) * smooth(k * 6), was = left; left *= smooth(k * 5); bank(m, 0, -0.1f, 0, Math.max(0.5f, run - h * 0.5f), mid - half, mid + half, h * 1.15f, h * 0.5f, t, salt + b, COLD, PALE, left); bank(m, 0, -0.1f, 0, run, mid - half * 1.1f, mid + half * 1.1f, h * 0.75f, h * 0.6f, t + 9, salt + b + 3, PALE, WHITE, left);
            int n = m.some(8, 4); for (int i = 0; i < n; i++) { float s = (i + 0.5f) * 2 / n - 1, a = mid + half * s, k1 = 1 - 0.5f * s * s, w = Math.max(h * 0.8f, run * half / n * 1.9f), x = cos(a) * run, z = sin(a) * run; haze(m, x, h * 0.50f * k1, z, w, h * 0.62f, i % 2 == 0 ? SLATE : COLD, 0.85f * left); haze(m, x + cos(a) * h * 0.7f, h * 0.22f, z + sin(a) * h * 0.7f, w * 1.3f, h * 0.36f, WHITE, 0.72f * left); haze(m, x + cos(a) * h * 0.2f, h * (0.85f + 0.12f * (i % 2)) * k1, z + sin(a) * h * 0.2f, w * 0.75f, h * 0.22f, WHITE, 0.75f * left); if (i % 2 == 0) shred(m, x, h * 1.02f * k1, z, w * 1.1f, h * 0.13f, i + b, PALE, 0.55f * left); } left = was; }
    }
    /** Ultimate, the release (60 ticks): both hands fall to the ground before the caster, the fog jumps up from under them and rolls out to the end of the field; the giant bends over it and sinks into its own fog, which lies thick and still over everybody until it is pulled apart. */
    private static void fall(MagicMesh m, float t, float dur, float R) {
        float down = smooth((t + 0.8f) / 3.2f), melt = smooth((t - 14) / 26), end = clamp((t - dur + 16) / 16), left = 1 - smooth(end);
        flood(m, R, 1 + 0.12f * end, mix(1.9f, 3.6f, smooth((t - 3) / 14)) * (1 - 0.6f * end), t + 140, m.some(150, 60), 311, left);
        colossus(m, R, 1 - 0.72f * melt, 1, down, 0.2f + 1.3f * melt, t + 140, 1 - smooth((t - 24) / 14)); bore(m, R, ease((t - 2) / 24), 4.6f * smooth((t - 2) / 4) * (1 - 0.5f * smooth((t - 18) / 14)), 6, 331, t, 1 - smooth((t - 24) / 12));
    }
    /** Its two echoes (40 ticks): one more, lower swell each runs out through the fog. */
    private static void swell(MagicMesh m, float t, float dur, float R) { bore(m, R, ease((t + 1) / 28), 2.6f * smooth((t + 1) / 5) * (1 - 0.6f * smooth((t - 18) / 16)), 4, 341, t, 1 - smooth((t - 22) / 15)); }

    // ------------------------------------------------------------------ the plain pages
    /** A person of fog, as tall as a player, turned to the eye. torn 0..1: the wind takes it from the head down and carries the rags off along x (way = 1 onward, -1 back); the feet go last. */
    private static void person(MagicMesh m, float x, float gy, float z, float torn, float way, int salt, float left) {
        float ex = m.eye(0) - x, ez = m.eye(2) - z, l = Math.max(0.1f, len(ex, 0, ez)), rx = -ez / l, rz = ex / l; left *= smooth((l - 0.9f) / 0.6f); if (left < 0.03f || torn >= 1) return;
        for (int o = 0; o < 2; o++) { for (int j = 0; j <= 14; j++) for (int i = 0; i <= 4; i++) { float f = j / 14f, q = i / 2f - 1, a = clamp(torn * 2.3f - (1 - f) * 1.15f - 0.18f * rnd(i + j * 5, salt)), b = a * a, w = q * 0.525f * (o == 0 ? 1.03f : 1) * (1 + 0.7f * b); m.node(x + rx * w + way * b * (1.6f + 1.5f * rnd(j, salt + 1)) + ex / l * 0.02f * o, gy + 2.1f * f + b * (0.35f - 0.5f * rnd(j * 3 + i, salt + 2)), z + rz * w + ez / l * 0.02f * o + b * 0.7f * (rnd(j, salt + 3) - 0.5f), 0.6255f + 0.0615f * i / 4, 0.997f - 0.994f * f, alpha(o == 0 ? SLATE : f > 0.7f ? PALE : f > 0.35f ? blend(COLD, PALE, 0.4f) : blend(PALE, WHITE, 0.4f), left * (o == 0 ? 0.6f : 0.86f + 0.10f * sin(j * 1.3f + i)) * (1 - smooth(a * 1.15f)))); } m.net(OWN, false, 5); }
        for (int i = 0; i < 6; i++) { float f = (i + 0.3f) / 6, a = clamp(torn * 2.3f - (1 - f) * 1.15f); haze(m, x + way * a * 1.5f + ex / l * 0.2f, gy + 2.0f * f, z + ez / l * 0.2f, 0.62f + 0.6f * a, 0.24f, i % 2 == 0 ? PALE : WHITE, 0.50f * (1 - a) * left); }
        for (int i = 0; i < 7; i++) { float a = clamp(torn * 2.3f - 0.17f * i), k = a; if (a <= 0.05f || a >= 1) continue; shred(m, x + way * (0.3f + 2.6f * ease(k)), gy + 1.85f - 0.27f * i + 0.2f * k, z + 0.5f * (rnd(i, salt + 4) - 0.5f), 0.35f + 0.55f * k, 0.15f, i, i % 3 == 0 ? COLD : i % 3 == 1 ? PALE : WHITE, 0.85f * sin(PI * k) * left); }
    }
    /** Fog that shuts the caster's own view from both sides and lets it go again: shut 0..1; the middle stays free. */
    private static void lids(MagicMesh m, float shut, float t) {
        if (shut < 0.02f) return; float x = m.eye(0) + 2.2f, y = m.eye(1); for (int s = -1; s <= 1; s += 2) { for (int o = 0; o < 5; o++) { for (int i = 0; i < 12; i++) { float f = i / 11f, w = 0.7f * o + 1.3f * s; at(i, x - 1.0f + 6.5f * f, y - 1.45f + 0.62f * o + 0.28f * sin(f * 5 - t * 0.5f + w * 3) + 0.25f * s * f, m.eye(2) + s * (mix(3.6f, 1.75f + 0.28f * (o % 3), shut) - 0.9f * f + 0.22f * sin(f * 7 - t * 0.4f + o * 2)), (0.34f + 0.10f * (o % 2)) * (1.1f - 0.7f * f)); A[i] = sin(PI * clamp(f * 0.94f + 0.03f)); D[i] = o % 2 == 0 ? 0.55f : 0.1f; L[i] = 0; }
            rope(m, 12, false, 1.8f, 0, 0, 0, WHITE, SLATE, 0.55f * shut); rope(m, 12, true, 1.5f, 0, 0.27f * o - 0.05f * t, 0.09f, 0xFFFFFFFF, COLD, 0.60f * shut); }      // long wisps the step drags along on both sides, no two alike
            for (int i = 0; i < 12; i++) m.sprite(SOFT, false, x + 0.1f * i, y - 1.5f + 0.28f * i, m.eye(2) + s * (mix(3.8f, i % 2 == 0 ? 1.85f : 2.4f, shut) + 0.2f * (i % 3)), 0.80f, 0, alpha(i % 3 == 0 ? COLD : i % 3 == 1 ? PALE : WHITE, 0.45f * shut)); }
    }
    /** Mist Step: the caster is gone at once, and a figure of fog stands where they were. The wind takes it, the head first; low over the ground its rags run ahead, and at the other end they stand up again and close round the caster. */
    private static void step(MagicMesh m, float t, float dur, float len, float p) {
        float gy = -1, run = ease((t + 0.4f) / 6), end = smooth((t - 9) / (dur - 9)); boolean me = mine(m, len);
        person(m, 0, gy, 0, clamp((t - 3.5f) / 10), 1, 351, 1);
        if (!me) for (int i = 0; i < 12; i++) { float k = clamp((t - 1 - 0.35f * i) / 8), a = 2.4f * i + 3 * k, q = 1.7f * (1 - ease(k)) + 0.12f, y = gy + 0.15f + 0.155f * i; if (k <= 0 || k >= 1) continue; haze(m, len + cos(a) * q - 0.8f * (1 - k), y, sin(a) * q, 0.62f, 0.22f, i % 3 == 0 ? COLD : i % 3 == 1 ? WHITE : PALE, 0.85f * sin(PI * Math.min(1, k * 1.05f))); shred(m, len + cos(a) * q - 1.3f * (1 - k), y + 0.05f, sin(a) * q, 0.55f, 0.13f, i, i % 2 == 0 ? PALE : COLD, 0.55f * sin(PI * k)); }      // fog winds itself round the place where the caster stands up
        for (int i = 0, n = m.some(20, 9); i < n; i++) { float f = i / (float) n, k = smooth((run * 1.1f - f) * 3); haze(m, len * f, gy + 0.22f, 0.35f * sin(i * 2.4f), 0.85f + 0.5f * end, 0.24f, i % 3 == 0 ? COLD : i % 3 == 1 ? PALE : WHITE, 0.62f * k * (1 - end)); }
        for (int i = 0; i < 9; i++) { float k = clamp((t - 0.5f * i) / 6), x = len * ease(k); if (k > 0 && k < 1 && off(m, x, 0, 0, 1.2f, 2) > 0.3f) shred(m, x, gy + 0.35f + 0.18f * i * k, 0.4f * sin(i * 2.4f), 0.9f, 0.20f, i, i % 2 == 0 ? PALE : COLD, 0.8f * sin(PI * k)); }
        for (int i = 0; i < 8; i++) { float g = TAU * i / 8, q = mix(1.7f, 0.55f, smooth(t / 7)) + 2.2f * end; haze(m, len + cos(g) * q, gy + 0.28f + 0.10f * (i % 3), sin(g) * q, 0.8f + 0.4f * end, 0.30f, i % 2 == 0 ? PALE : WHITE, 0.60f * smooth(t / 4) * (1 - end)); }
        for (int i = 0; i < 16; i++) { float k = clamp((t + 0.8f - 0.35f * i) / 9); if (k <= 0 || k >= 1) continue; int s = i % 2 * 2 - 1; float x = len + 2.0f + 6.5f * ease(k), y = gy + 0.25f + 0.24f * (i % 7) + 0.3f * k, z = s * (0.9f + 0.16f * (i % 5) + 0.9f * k); haze(m, x, y, z, 1.25f, 0.24f, i % 3 == 0 ? SLATE : i % 3 == 1 ? PALE : WHITE, 0.72f * sin(PI * Math.min(1, k + 0.12f))); shred(m, x, y, z, 1.25f, 0.24f, i, i % 2 == 0 ? PALE : WHITE, 0.50f * sin(PI * Math.min(1, k + 0.12f))); haze(m, x - 0.3f, gy + 0.25f, z * 1.2f, 1.0f, 0.26f, i % 2 == 0 ? PALE : WHITE, 0.62f * sin(PI * k)); }      // the wind of the step runs on past the caster
        if (me) lids(m, smooth((t + 0.6f) / 2) * (1 - smooth((t - 7) / 9)), t);
    }
    /** Each needle: where it condenses (forward, up, right), its length, when it flies, where it strikes (rise and side for each block of the way). */
    private static final float[] DEW = {2.9f, 0.80f, -1.45f, 3.4f, 0, 0.06f, -0.12f, 2.4f, -0.45f, 0.90f, 1.9f, 1.3f, 0, 0, 3.4f, 0.30f, 2.0f, 2.6f, 2.4f, 0.06f, 0.12f};
    /** Dew Needles, the volley in one: at three places in the air the wet gathers, drop to drop, and is drawn out into a needle as long as an arm and as thick as a wrist, each of its own length. They fly one after the other, and each breaks on what it strikes with one hard splash. */
    private static void needle(MagicMesh m, float t, float dur, float len, float p) {
        for (int o = 0; o < 3; o++) {
            int b = o * 7; float x0 = DEW[b], y0 = DEW[b + 1], z0 = DEW[b + 2], full = DEW[b + 3], u = t + 0.6f - DEW[b + 4], x1 = len, y1 = DEW[b + 5] * len, z1 = DEW[b + 6] * len, dx = x1 - x0, dy = y1 - y0, dz = z1 - z0, far = len(dx, dy, dz); dx /= far; dy /= far; dz /= far; float go = clamp(1.9f * (u - 0.8f) / far) * far, grow = smooth((u + 1.6f) / 2.6f), l = full * grow, hit = u - 0.8f - far / 1.9f, w = 0.20f * (0.8f + 0.12f * full) * (1.6f - 0.6f * grow);
            for (int i = 0; i < 9; i++) { float k = clamp((t + 1.4f - 0.16f * i - 0.5f * DEW[b + 4]) / 3.4f), a = i * 2.4f + o, q = (1.1f + 0.7f * rnd(i, 361 + o)) * (1 - k * k), f = i / 8f - 0.6f; if (k > 0 && k < 1) drop(m, x0 + dx * full * f + 0.3f * q, y0 + dy * full * f + sin(a) * q, z0 + dz * full * f + cos(a) * q, 0.05f + 0.10f * k); }      // the wet comes out of the air
            if (hit < 0.1f && l > 0.1f) { float x = x0 + dx * go, y = y0 + dy * go, z = z0 + dz * go;
                for (int c = 0; c < 2; c++) { for (int i = 0; i < 9; i++) { float f = i / 8f, e = (f - 0.62f) * l; at(i, x + dx * e, y + dy * e, z + dz * e, w * (f < 0.62f ? 0.10f + 0.90f * (float) Math.sin(f / 0.62f * 1.57f) : 1.02f * (float) Math.pow((1.001f - f) / 0.38f, 0.8f))); A[i] = 1; D[i] = 1 - f; L[i] = 0; } if (c == 0) rope(m, 9, false, 1.7f, 0, 0, 0, SLATE, DUSK, 0.45f); else clear(m, 9); }
                rope(m, 9, false, 0.42f, 0.9f, 0, 0, 0xFFFFFFFF, WHITE, 1); rope(m, 9, false, 0.22f, -1.1f, 0, 0, PALE, COLD, 0.9f); float g = frac(t * 0.21f + o * 0.3f) - 0.5f; puff(m, x + dx * l * g, y + dy * l * g + 0.05f, z + dz * l * g, 0.16f, 0xFFFFFFFF, 0.95f);
                if (go > 1) { for (int i = 0; i < 6; i++) { float f = i / 5f, e = -0.6f * l - Math.min(go, 2.6f) * (1 - f); at(i, x + dx * e, y + dy * e, z + dz * e, 0.10f * f); A[i] = f; D[i] = L[i] = 0; } rope(m, 6, false, 1, 0, 0, 0, WHITE, PALE, 0.6f); } }
            for (int i = 0; i < 7; i++) { float at = (i + 0.7f) / 7 * far, age = (go - at) / 1.9f + Math.max(0, hit); if (age > 0 && age < 8 && go > 0) drop(m, x0 + dx * at + 0.15f * age, y0 + dy * at - 0.022f * age * age, z0 + dz * at + 0.03f * age * sin(i * 3f + o), 0.085f * (1 - age / 9)); }
            if (hit > -0.1f && hit < 12) splash(m, x1, y1, z1, hit, 1.35f + 0.32f * full, o);
        }
    }
    /** Clear water along the first n points: one sees through its middle, its rim is dark, its back is lit. */
    private static void clear(MagicMesh m, int n) {
        for (int i = 0; i < n; i++) { int a = Math.max(0, i - 1), b = Math.min(n - 1, i + 1); float dx = X[b] - X[a], dy = Y[b] - Y[a], dz = Z[b] - Z[a], l = Math.max(1e-5f, len(dx, dy, dz)); dx /= l; dy /= l; dz /= l; float sx = -dz, sz = dx, h = Math.max(1e-4f, len(sx, 0, sz)); sx /= h; sz /= h; float ux = -dy * sz, uy = dx * sz - dz * sx, uz = dy * sx; if (uy < 0) { ux = -ux; uy = -uy; uz = -uz; }
            for (int s = 0; s <= 8; s++) { float g = TAU * (s % 8) / 8, c = cos(g), e = sin(g), nx = ux * c + sx * e, ny = uy * c, nz = uz * c + sz * e, x = X[i] + nx * R[i], y = Y[i] + ny * R[i], z = Z[i] + nz * R[i], ex = m.eye(0) - x, ey = m.eye(1) - y, ez = m.eye(2) - z, see = Math.abs(nx * ex + ny * ey + nz * ez) / Math.max(0.1f, len(ex, ey, ez)), rim = smooth(1.15f - see * 1.3f); m.node(x, y, z, 0.5f, 0.5f, alpha(blend(blend(0xFF9FC6D6, 0xFFE8F6FA, clamp(ny)), 0xFF2F5468, rim * (ny > 0.3f ? 0.55f : 0.95f)), mix(0.34f, 0.92f, rim) * off(m, x, y, z, 0.7f, 1.5f))); } }
        m.net(SOFT, false, 9);
    }
    /** Water that breaks on something hard: a white blow, spikes to all sides that shoot out and tear into drops. */
    private static void splash(MagicMesh m, float x, float y, float z, float hit, float s, int salt) {
        float k = clamp((hit + 0.2f) / 12), e = ease(k * 1.6f); if (k < 0.32f) { puff(m, x - 0.2f, y, z, s * 0.85f, SLATE, 0.8f * (1 - k * 2)); puff(m, x - 0.3f, y, z, s * 0.55f, 0xFFFFFFFF, 1 - k * 2.4f); }
        for (int i = 0; i < 10; i++) { float a = TAU * (i + 0.8f * rnd(i, salt + 371)) / 10, back = 0.15f + 0.55f * rnd(i, salt + 372), q = s * (0.35f + 1.05f * rnd(i, salt + 373)), c = cos(a), v = sin(a);
            if (k < 0.62f) { float in = q * smooth(k * 2.2f - 0.35f), out = q * e * 1.15f + 0.12f; for (int j = 0; j < 4; j++) { float g = mix(in, out, j / 3f); at(j, x - 0.15f - back * g, y + v * g - 0.6f * k * k, z + c * g, s * 0.30f * (j == 3 ? 0.1f : 1 - 0.22f * j) * (1 - k)); A[j] = 1; D[j] = 1 - j / 3f; L[j] = 0; } rope(m, 4, false, 1.5f, 0, 0, 0, COLD, DUSK, 0.9f); rope(m, 4, false, 0.8f, 0, 0, 0, 0xFFFFFFFF, WHITE, 1); }
            float g = q * (0.4f + 1.05f * e); drop(m, x - 0.15f - back * g, y + v * g + 0.3f * k - 1.6f * k * k, z + c * g, (0.09f + 0.08f * rnd(i, salt + 374)) * smooth(k * 5) * (1 - k)); }
    }
    /** A clear drop: dark below, white light above. */
    private static void drop(MagicMesh m, float x, float y, float z, float r) { if (r < 0.01f) return; puff(m, x, y, z, r * 1.9f, DUSK, 0.80f); puff(m, x, y - 0.25f * r, z, r * 1.2f, PALE, 0.75f); puff(m, x, y + 0.45f * r, z, r * 0.7f, 0xFFFFFFFF, 1); }

    /** Rolling Fog: a low wall of fog runs off and breaks over itself like slow surf, a second and a third behind it. Its crest is pale and topples forward, its belly is dark, and where it has gone over, the ground is no longer there. At the end the wall falls flat and runs out. */
    private static void roll(MagicMesh m, float t, float dur, float len) {
        float gy = -1.5f, go = clamp((t + 0.8f) / 15), fall = smooth((t - 14) / 6), end = smooth((t - 17) / (dur - 17)), left = 1 - end;
        for (int i = 0, n = m.some(64, 26); i < n; i++) { float f = rnd(i, 401), px = 1.2f + (1.9f + (len - 1.9f) * go - 1.2f) * f, wide = mix(1.2f, 3.9f, (px - 1.2f) / (len - 1.2f)), h = 0.26f + 0.24f * rnd(i, 403); haze(m, px + 1.2f * end * rnd(i, 402), gy + h * 0.8f, (rnd(i, 402) * 2 - 1) * wide, 1.1f + 0.9f * rnd(i, 404), h, i % 4 == 0 ? SLATE : i % 4 == 1 ? COLD : i % 4 == 2 ? PALE : WHITE, 0.62f * smooth(t / 3 + 0.3f) * left); }      // the ground it has swallowed
        for (int w = 2; w >= 0; w--) {
            float k = clamp(go * 1.05f - 0.16f * w); if (k <= 0) continue; float x = 1.7f + (len - 1.7f) * k * (1.45f - 0.45f * k), beat = sin(t * 0.55f - w * 2.1f), H = mix(0.60f, 1.85f, k) * (1 - 0.24f * w) * (1 + 0.10f * beat) * (1 - 0.55f * fall), half = mix(0.8f, 3.9f, k), topple = 0.35f + 0.25f * beat + 0.8f * fall; int n = m.some(9, 5);
            for (int o = 0; o < 4; o++) for (int i = 0; i < n; i++) {                // belly, back, shoulder, crest
                float q = (i + 0.5f) * 2 / n - 1, arc = -0.16f * half * q * q, thin = 1 - 0.45f * q * q, bump = 1 + 0.16f * sin(i * 2.4f + w * 2 + t * 0.13f), h = H * thin * bump, broad = half / n * 2.6f + 0.35f;
                if (o == 0) { haze(m, x + arc + 0.10f * h, gy + 0.34f * h, q * half, broad * 1.15f, h * 0.46f, DUSK, 0.62f * left); haze(m, x + arc - 0.45f * h, gy + 0.22f * h, q * half, broad, h * 0.40f, SLATE, 0.62f * left); }
                else if (o == 1) for (int j = 0; j < 3; j++) { float g = frac(t * 0.075f + j / 3f + 0.37f * i), a = PI * (1 - g); haze(m, x + arc + cos(a) * 0.62f * h - 0.1f * h, gy + (0.18f + 0.68f * sin(a)) * h, q * half + 0.12f * sin(i * 3 + j), broad * 0.95f, h * 0.36f, g < 0.3f ? SLATE : g < 0.6f ? COLD : PALE, 0.60f * sin(PI * g) * left); }      // it climbs up its own back
                else if (o == 2) haze(m, x + arc + 0.12f * h, gy + 0.80f * h, q * half + 0.1f * sin(t * 0.2f + i), broad * 1.05f, h * 0.36f, i % 2 == 0 ? COLD : PALE, 0.66f * left);
                else for (int j = 0; j < 2; j++) haze(m, x + arc + (0.30f + 0.55f * topple * (0.4f + j * 0.6f)) * h, gy + (1.0f - 0.30f * topple * j - 0.25f * fall) * h, q * half + 0.3f * (j - 0.5f) * broad, broad * (0.95f - 0.2f * j), h * (0.28f - 0.05f * j), j == 0 ? WHITE : 0xFFFFFFFF, 0.74f * left); }      // and over it falls the crest
        }
        for (int s = -1; s <= 1; s += 2) for (int i = 0; i < 6; i++) { float q = clamp((t + 1 - 1.1f * i) / 10); if (q > 0 && q < 1) haze(m, 1.6f + 4.5f * q, gy + 0.35f + 0.10f * i, s * (1.75f + 0.12f * i), 0.75f, 0.26f, i % 2 == 0 ? COLD : WHITE, 0.55f * sin(PI * q)); }      // on both sides of the caster it runs past
    }

    /** Chilling Haze: white cold, heavier than air, wells up at the shoulders, falls, strikes the ground and runs out over it in one low rim that rolls. Behind it the grass is pale. */
    private static void chill(MagicMesh m, float t, float dur, float r) {
        float out = ease((t + 0.6f) / 9), end = smooth((t - dur * 0.66f) / (dur * 0.34f)), pour = smooth(t + 0.8f) * (1 - smooth((t - 12) / 6)); boolean me = len(m.eye(0), 0, m.eye(2)) < 0.8f; int ice = 0xFFEAF6FC, blue = 0xFF86ABC4, deep = 0xFF4F7690;
        for (int i = 0, n = m.some(46, 20); i < n; i++) { float a = TAU * i * 0.382f, q = r * 0.96f * (float) Math.sqrt((i + 0.6f) / n), on = smooth((out * r * 1.05f - q) * 2) * (1 - smooth(end * 1.7f - 0.7f * rnd(i, 411))), g = 0.35f + 0.35f * rnd(i, 412); lie(m, cos(a) * q, 0.025f + 0.0004f * i, sin(a) * q, cos(i * 1.7f) * g * 1.5f, sin(i * 1.7f) * g * 1.5f, g, i % 3 == 0 ? 0xFFB9D3DC : 0xFFDCECEF, 0.44f * on); }      // the grass turns pale
        for (int i = 0; i < 15; i++) { float a = TAU * (i + 0.3f * rnd(i, 413)) / 15, c = cos(a), s = sin(a); if (me && c > 0.35f && Math.abs(s) < 0.75f) continue;
            for (int o = 0; o < 2; o++) { for (int j = 0; j < 9; j++) { float f = j / 8f, reach = clamp((t + 1) / 4.5f), g = f * reach, y = 1.52f * (1 - (float) Math.pow(g, 1.9f)) + 0.12f, q = 0.27f + 0.36f * g + 0.30f * g * g * g; at(j, c * q, me ? Math.min(y, 1.15f) : y, s * q * 1.1f, (0.13f + 0.17f * g) * (1 + 0.15f * sin(j * 2.1f - t * 0.9f + i))); A[j] = j == 0 ? 0.2f : j == 8 ? 0.2f : 0.9f; D[j] = o == 0 ? 0.6f : 0.35f * f; L[j] = 0; } rope(m, 9, false, o == 0 ? 2.6f : 1.8f, 0, 0, 0, o == 0 ? blue : ice, o == 0 ? deep : PALE, (o == 0 ? 0.34f : 0.36f) * pour); }
            for (int j = 0; j < 6; j++) { float g = frac(t * 0.10f + j / 6f + 0.31f * i), y = 1.5f * (1 - g * g) + 0.1f, q = 0.32f + 0.75f * g * g; if (t > 9 * g - 1) haze(m, c * q, y, s * q, 0.34f + 0.36f * g, 0.22f + 0.12f * g, (i + j) % 3 == 0 ? blue : ice, 0.62f * sin(PI * clamp(g + 0.08f)) * pour); } }      // it falls
        for (int i = 0, n = m.some(120, 46); i < n; i++) { float a = TAU * i * 0.382f, f = (float) Math.sqrt(rnd(i, 414)), q = (0.35f + (r * 1.02f - 0.35f) * f) * Math.max(0.08f, out), h = (0.24f + 0.22f * rnd(i, 415)) * (1 - 0.5f * end); haze(m, cos(a) * q, h * 0.9f, sin(a) * q, (0.95f + 0.85f * rnd(i, 416)) * (0.4f + 0.6f * out), h, i % 4 == 0 ? deep : i % 4 == 1 ? blue : ice, 0.64f * smooth((t + 0.5f) / 2) * (1 - smooth(end * 1.5f - 0.5f * f))); }      // lies
        curls(m, t, r, out, smooth((t + 0.5f) / 2) * (1 - end));
        for (int i = 0; i < 26; i++) { float a = TAU * (i + 0.4f * rnd(i, 417)) / 26, q = 0.5f + (r - 0.35f) * out, h = (0.30f + 0.20f * rnd(i, 418)) * smooth((t + 0.5f) / 2) * (1 - 0.7f * end), roll = t * 0.35f + i; if (h < 0.03f) continue; haze(m, cos(a) * q, h * 0.8f, sin(a) * q, 0.45f + 0.24f * q, h, i % 2 == 0 ? deep : blue, 0.66f * (1 - end)); haze(m, cos(a) * (q + 0.16f * cos(roll)), h * (1.2f + 0.45f * sin(roll)), sin(a) * (q + 0.16f * cos(roll)), 0.40f + 0.20f * q, h * 0.8f, ice, 0.74f * (1 - end)); }      // and its rim rolls outward
    }
    /** Cold that curls up off the rim in thin torn tongues, bends inward and is gone. */
    private static void curls(MagicMesh m, float t, float r, float out, float left) {
        for (int i = 0; i < 13; i++) { float life = 13 + 5 * rnd(i, 471), k = frac(t / life + rnd(i, 472)), a = TAU * (i + 0.5f * rnd(i, 473)) / 13, high = (1.1f + 1.0f * rnd(i, 474)) * ease(k * 1.4f), on = sin(PI * k) * left; if (on < 0.04f) continue;
            for (int j = 0; j < 8; j++) { float f = j / 7f, q = (0.5f + (r - 0.4f) * out) * (1 - 0.16f * f * f), b = a + 0.35f * f * f * (i % 2 == 0 ? 1 : -1) + 0.05f * sin(f * 7 - t * 0.3f + i); at(j, cos(b) * q, 0.15f + high * f, sin(b) * q, 0.34f * (1.15f - f)); A[j] = smooth(f * 4 + 0.2f) * (1 - 0.8f * f); D[j] = 1 - f; L[j] = 0; } rope(m, 8, false, 1.2f, 0, 0, 0, 0xFFEAF6FC, 0xFF86ABC4, 0.75f * on); rope(m, 8, true, 1.3f, 0, 0.29f * i, 0.07f, 0xFFFFFFFF, 0xFFEAF6FC, 0.55f * on); }
    }
    /** What the cold does at a foe's mouth (burst 24, one for each foe, +x = where the foe looks): three breaths that smoke and are drawn down by the cold. */
    private static void breath(MagicMesh m, float t, float dur) {
        for (int o = 0; o < 3; o++) for (int i = 0; i < 7; i++) { float k = clamp((t - 7.5f * o - 0.45f * i) / 9); if (k <= 0 || k >= 1) continue; float e = ease(k); haze(m, 0.30f + (0.35f + 0.10f * i) * e, 0.58f + 0.10f * sin(i * 2.4f) * e + 0.10f * e - 0.35f * k * k, 0.22f * sin(i * 1.9f + o) * e, 0.10f + 0.28f * e, 0.08f + 0.16f * e, i % 3 == 0 ? COLD : 0xFFFFFFFF, 0.72f * smooth(k * 6) * (1 - smooth(k * 1.6f - 0.6f))); }
    }

    /** Vapor Lance: a knight's lance of steam, longer than the caster is tall by thrice, with a broad guard; it leaves the hand in one thrust. Each block it bores through rings; then the shaft it has left bursts open from within and unwinds. */
    private static void lance(MagicMesh m, float t, float dur, float len, float p) {
        float go = clamp((t - 1.5f) / 5.5f), x = mix(2.2f + 5.3f * smooth((t + 0.8f) / 2.6f), len, go * go * (3 - 2 * go)), l = 6.2f, s = 0.8f + 0.2f * p, gone = smooth((t - 7) / 3), open = ease((t - 6) / 10), end = smooth((t - 9) / (dur - 9)), from = Math.max(1.5f, x - l);
        if (gone < 1) { for (int i = 0; i < 12; i++) { float f = i / 11f, at = mix(from, x, f); at(i, at, 1.7f * low(at), 0, (0.03f + 0.27f * smooth(f * 3) * (1 - f)) * s); A[i] = smooth(f * 8); D[i] = 1 - f; L[i] = 0; } rope(m, 12, false, 2.6f, 0, 0, 0, SLATE, NIGHT, 0.90f * (1 - gone)); rope(m, 12, true, 1.7f, 0, t * 0.11f, 0.10f, PALE, SLATE, 0.62f * (1 - gone)); rope(m, 12, false, 0.75f, 0.3f, 0, 0, 0xFFFFFFFF, WHITE, 0.98f * (1 - gone));
            for (int o = 0; o < 3; o++) { for (int i = 0; i < 20; i++) { float f = i / 19f, a = f * 15 - t * 1.4f + o * TAU / 3, q = (0.40f * (1 - f) * smooth(f * 3) + 0.03f) * s, at = mix(from, x, f); at(i, at, 1.7f * low(at) + sin(a) * q, cos(a) * q, 0.11f * (1.15f - f)); A[i] = i == 0 ? 0 : 1; D[i] = 0.4f; L[i] = 0; } rope(m, 20, false, 1, 0, 0, 0, o == 0 ? 0xFFFFFFFF : COLD, SLATE, 0.92f * (1 - gone)); }      // steam wound round it
            for (int o = 0; o < 3; o++) { float at = from + 0.5f + 0.55f * o; coil(m, at, 1.7f * low(at), 0, (0.40f - 0.09f * o) * s, -t * (1.2f + 0.3f * o) + o * 2, 1, 1, o == 0 ? SLATE : o == 1 ? PALE : 0xFFFFFFFF, 0.92f * (1 - gone)); } }      // and the whirl that drives it
        for (int i = 0; i < 6; i++) { float at = 3 + (len - 3.5f) * i / 5f, k = clamp((t - 6.8f * (at / len) - 0.2f) / 7); if (k <= 0 || k >= 1) continue; float q = (0.45f + 0.65f * ease(k)) * s; hoop(m, at, q, 0.55f * s, 0.5f * k, 0.23f * i, SLATE, i % 2 == 0 ? WHITE : PALE, 1 - smooth(k * 1.3f - 0.3f)); }
        if (t > 1) for (int o = 0; o < 4; o++) { for (int i = 0; i < 24; i++) { float f = i / 23f, a = f * 10 + o * PI / 2 + 0.05f * t, q = (0.16f + (0.75f + 0.25f * sin(f * 9 + o)) * open) * s; at(i, mix(1.9f, x, f), sin(a) * q * 0.9f + 0.7f * end, cos(a) * q, (0.10f + 0.20f * open)); A[i] = smooth(f * 5) * smooth((1 - f) * 6); D[i] = o % 2 == 0 ? 0.6f : 0; L[i] = 0; } rope(m, 24, false, 1.7f, 0, 0, 0, PALE, SLATE, 0.50f * smooth(t - 1) * (1 - end)); rope(m, 24, true, 1.1f, 0, 0.23f * o, 0.05f, WHITE, COLD, 0.66f * smooth(t - 1) * (1 - end)); }      // the shaft unwinds
        for (int i = 0, n = m.some(18, 8); i < n; i++) { float f = (i + 0.5f) / n, at = 2.2f + (len - 2.2f) * f; if (at > x) continue; haze(m, at, -0.10f + 0.9f * end * rnd(i, 431), 0.2f * sin(i * 2.4f), 0.75f + 0.8f * open, 0.24f + 0.35f * open, i % 3 == 0 ? COLD : i % 3 == 1 ? WHITE : PALE, 0.62f * (1 - end)); }
        if (go >= 1) blow(m, len, -1.5f, t - 7, 1.5f * s, 11, WHITE, SLATE);
    }
    /** Morning Mist: silver mist lies over the meadow up to the hips, layer on layer, and breathes. Somewhere behind it, to the left of where the caster looks, is a sun nobody sees, only a dull glow; its light combs through the layers in long slanting strands and wanders. On the grass hangs dew. */
    private static void morning(MagicMesh m, float t, float dur, float r) {
        float in = smooth((t + 2) / 9), end = smooth((t - dur * 0.70f) / (dur * 0.30f)), left = in * (1 - end), ux = 0.87f, uz = -0.49f, far = r * 1.25f; boolean me = len(m.eye(0), 0, m.eye(2)) < 0.8f; int silver = 0xFFD5DEE2, grey = 0xFF9AAAB3, gold = 0xFFF0CF8C;
        m.sprite(SOFT, false, ux * far, 1.5f, uz * far, r * 0.80f, 0, alpha(0xFFE9D9B6, 0.42f * left)); m.sprite(SOFT, false, ux * far, 1.35f, uz * far, r * 0.30f, 0, alpha(0xFFFFEBBE, 0.50f * left));
        for (int i = 0; i < 3; i++) { float y = 0.12f + 0.22f * i, d = i % 2 == 0 ? 1 : -1; layer(m, d * (0.25f * sin(t * 0.04f + i) + 1.4f * end), y * in + 0.25f * end, 0.2f * d * cos(t * 0.05f + i), r * (1.15f - 0.05f * i), me ? 0.30f : i < 2 ? 0 : 0.12f, 0.07f, t + 27 * i, i % 3 == 0 ? grey : i % 3 == 1 ? silver : PALE, (0.52f - 0.08f * i) * left); }
        for (int i = 0, n = m.some(150, 60); i < n; i++) { float a = TAU * i * 0.382f + t * 0.002f * (i % 2 == 0 ? 1 : -1), q = r * (0.16f + 1.0f * (float) Math.sqrt((i + 0.5f) / n)), y = (0.16f + 0.74f * rnd(i, 442)) * in + 0.35f * end, lit = smooth(0.35f + 0.65f * cos(a + 0.51f)); haze(m, cos(a) * q, y, sin(a) * q, 1.6f + 1.5f * rnd(i, 443), 0.36f + 0.26f * rnd(i, 444), i % 4 == 0 ? COLD : i % 4 == 1 ? grey : i % 4 == 2 && lit > 0.4f ? blend(silver, gold, 0.6f) : silver, (0.62f + 0.14f * rnd(i, 445)) * left); }
        for (int i = 0; i < 6; i++) {                                              // the light that combs through
            float s = i / 2.5f - 1 + 0.16f * (i % 2) + 0.05f * sin(t * 0.04f + i * 2), on = (0.55f + 0.45f * sin(t * 0.09f + i * 2.1f)) * left, hx = ux * far * 0.9f - uz * s * 4.4f, hz = uz * far * 0.9f + ux * s * 4.4f, fx = -uz * s * r * 0.95f + ux * r * (0.30f - 0.22f * (i % 3)), fz = ux * s * r * 0.95f + uz * r * (0.30f - 0.22f * (i % 3)); for (int j = 0; j < 6; j++) { float f = j / 5f; at(j, mix(hx, fx, f), mix(3.4f, 0.05f, f), mix(hz, fz, f), 0.40f + 0.45f * f); A[j] = j == 0 || j == 5 ? 0 : j == 1 ? 0.6f : 1; D[j] = f; L[j] = 0; } rope(m, 6, false, 1, 0, 0, 0, 0xFFFFE9B8, gold, 0.36f * on); }
        for (int i = 0, n = m.some(64, 26); i < n; i++) { float a = TAU * i * 0.382f + 0.7f, q = 1.3f + (r - 1.0f) * (float) Math.sqrt((i + 0.5f) / n), wink = 0.55f + 0.45f * sin(t * 0.25f + i * 2.7f), y = 0.09f + 0.12f * rnd(i, 446); puff(m, cos(a) * q, y, sin(a) * q, 0.10f, 0xFF7F98A0, 0.62f * left); puff(m, cos(a) * q, y + 0.03f, sin(a) * q, 0.055f * wink, i % 3 == 0 ? 0xFFFFE2A0 : 0xFFFFFFFF, left); }      // dew on the blades
        for (int i = 0, n = m.some(18, 8); i < n; i++) { float k = frac(t / 40 + rnd(i, 447)), a = TAU * rnd(i, 448), q = 1.7f + (r - 2) * rnd(i, 449); puff(m, cos(a) * q, 0.3f + 1.3f * k, sin(a) * q, 0.045f, 0xFFFFE2A0, 0.9f * sin(PI * k) * left); }
    }

    /** A cloth of fog round the caster's back: from neck height down to its torn hem, open in front. top, long = where it begins and how far it falls; out = how far it stands off; lost = how far it has come apart, from the hem up. */
    private static void cape(MagicMesh m, float top, float hang, float out, float half, int high, int low, float t, float on, float lost, float left) {
        for (int j = 0; j <= 8; j++) for (int i = 0; i <= 10; i++) { float f = j / 8f, q = i / 5f - 1, a = q * half, wave = f * f * (0.13f * sin(q * 5 - t * 0.35f + f * 3) + 0.06f * sin(q * 11 + t * 0.5f)), w = 0.36f + out + (0.20f + 0.16f * out) * f + wave, d = 0.21f + out + 0.24f * f + wave, x = -cos(a) * d - 0.55f * f * f * cos(a) * cos(a) - 0.7f * lost * f, z = sin(a) * w, y = top - (j == 0 ? 0 : 0.05f) - 0.10f * Math.abs(sin(a)) * (1 - f) - hang * f * (1 - 0.10f * sin(q * 7 + 1)) + 0.25f * lost * f; float fold = 0.5f + 0.5f * sin(q * 13 + f * 2);
            m.node(x, y, z, 0.37675f + 0.0585f * i / 10f, 0.01f + 0.97f * f, alpha(blend(blend(high, low, f), i % 2 == 0 ? NIGHT : WHITE, 0.22f * fold), left * smooth((on * 1.2f - f) * 6) * (1 - smooth(lost * 2 - 1 + f * 0.9f)) * (i == 0 || i == 10 ? 0.75f : 1) * off(m, x, y, z, 0.5f, 1))); }
        m.net(OWN, false, 11);
    }
    /** Mist Cloak: fog climbs the caster's back, lies down over the shoulders as a ragged hooded cloak and trails behind them. Under it the body goes, from the feet up; the hood is last, and then the cloak itself drifts off the shoulders and nobody was in it. */
    private static void cloak(MagicMesh m, float t, float dur, float r) {
        float on = ease((t + 1) / 8), fade = clamp((t - 8) / 14), lost = smooth((t - 25) / 13), end = smooth((t - 31) / (dur - 28)), ex = m.eye(0), ez = m.eye(2); boolean me = len(ex, 0, ez) < 0.9f;
        if (!me && lost < 1) {
            cape(m, 1.52f, 1.38f, 0.07f, 1.95f, SLATE, COLD, t, on, lost, 0.80f); cape(m, 1.54f, 1.22f, 0.02f, 1.75f, COLD, PALE, t + 4, on, lost, 0.74f); cape(m, 1.57f, 0.52f, 0.10f, 2.35f, PALE, COLD, t + 9, on, lost, 0.80f);      // two long ones and a short one over the shoulders
            float hood = smooth((t - 2) / 5) * (1 - smooth(lost * 1.6f - 0.3f)); for (int o = 0; o < 2; o++) { for (int j = 0; j <= 7; j++) for (int i = 0; i <= 12; i++) { float f = j / 7f, a = PI * (-0.32f + 1.64f * i / 12), s = (1 - 0.90f * f * f * f * f) * (o == 0 ? 1 : 1.09f), wave = 0.035f * sin(a * 4 + f * 5 - t * 0.2f + o * 2), x = 0.31f - 0.98f * f + (j == 0 ? 0.07f * sin(a) : 0) - 0.35f * lost * (1 + f), y = 1.73f - 0.50f * f * f * f + sin(a) * (sin(a) > 0 ? 0.47f : 0.36f) * s + 0.10f * sin(PI * Math.min(1, f * 1.6f)) * Math.max(0, sin(a)) + wave + 0.2f * lost, z = cos(a) * (0.40f + 0.05f * f) * s + wave; float fold = 0.5f + 0.5f * sin(i * 1.9f + f * 3); m.node(x, y, z, 0.37675f + 0.0585f * i / 12f, 0.04f + 0.20f * f + 0.56f * f * f * f, alpha(blend(blend(o == 0 ? SLATE : COLD, o == 0 ? COLD : PALE, clamp(0.35f + 0.5f * sin(a))), i % 2 == 0 ? NIGHT : WHITE, 0.24f * fold), (o == 0 ? 0.90f : 0.72f) * hood * (i == 0 || i == 12 ? 0.6f : 1) * (j == 0 ? 0.85f : 1))); } m.net(OWN, false, 13); }      // the hood: a cloth over the head, its tip hanging down the back
            puff(m, 0.08f, 1.74f, 0, 0.36f, NIGHT, 0.9f * smooth(fade * 5 - 4) * (1 - lost) * smooth(ex / Math.max(0.1f, len(ex, 0, ez)) * 3 - 0.6f)); }      // when the face is gone the hood is dark
        for (int i = 0; i < 40 && !me; i++) { float f = frac(t * 0.045f + rnd(i, 451)), z = (rnd(i, 452) * 2 - 1) * 0.65f; haze(m, -0.42f - 1.9f * f, 0.25f + 1.05f * rnd(i, 453) - 0.2f * f + 0.6f * lost * rnd(i, 454), z * (1 + 0.4f * f), 0.40f + 0.60f * f, 0.22f + 0.20f * f, i % 3 == 0 ? COLD : i % 3 == 1 ? PALE : WHITE, 0.56f * on * sin(PI * f) * (1 - end)); }      // its hem smokes away behind them
        for (int i = 0; i < 16 && !me; i++) { float f = frac(rnd(i, 455) + t * 0.05f), y = 1.45f * fade * f, a = i * 2.4f + t * 0.12f; haze(m, cos(a) * 0.24f, 0.10f + y, sin(a) * 0.30f, 0.42f + 0.16f * f, 0.24f, i % 2 == 0 ? PALE : COLD, 0.55f * smooth(fade * 6) * (1 - smooth((t - 22) / 8))); }      // where the body is going
        if (me) { float shut = smooth((t + 0.5f) / 5) * (1 - smooth((t - 26) / 10)), y0 = m.eye(1); for (int o = 0; o < 4; o++) { for (int i = 0; i < 20; i++) { float f = i / 19f, a = PI * (-0.12f + 1.24f * f), q = 1.10f + 0.16f * o + 0.06f * sin(f * 11 + t * 0.12f + o * 2) + 0.5f * (1 - shut); at(i, 2.4f + 0.1f * o, y0 + sin(a) * 1.15f * q, cos(a) * 2.15f * q, 0.20f + 0.06f * sin(f * 9 + o * 2 - t * 0.1f)); A[i] = smooth(f * 5) * smooth((1 - f) * 5); D[i] = o % 2 == 0 ? 0.15f : 0.75f; L[i] = 0; }
            rope(m, 20, false, 1.8f, 0, 0, 0, WHITE, SLATE, 0.50f * shut); rope(m, 20, true, 1.4f, 0, 0.23f * o + 0.012f * t * (o % 2 == 0 ? 1 : -1), 0.07f, 0xFFFFFFFF, COLD, 0.55f * shut); } }      // for the caster's own eyes: the hood's soft edge round the view
        for (int i = 0, n = m.some(34, 14); i < n; i++) { float a = TAU * i * 0.382f + t * 0.01f, q = (0.35f + 1.3f * rnd(i, 456)) * mix(1.7f, 1, on) + 1.8f * end * rnd(i, 457), h = 0.24f + 0.16f * rnd(i, 458); haze(m, cos(a) * q - 0.3f, h, sin(a) * q, 0.9f + 0.6f * rnd(i, 459), h, i % 4 == 0 ? SLATE : i % 4 == 1 ? COLD : i % 4 == 2 ? PALE : WHITE, 0.56f * smooth(t / 4 + 0.2f) * (1 - end)); }
    }

    /** Steam Ball: water and heat shut into a ball that can hardly hold them: white, hard, with glowing seams, and steam whistles out of it on all sides. It bursts upwards like the lid off a kettle: a white pillar that spreads at its top, and hot drops. */
    private static void steam(MagicMesh m, float t, float dur, float len, float p) {
        float way = Math.max(1.9f, 1.4f * (t + 0.8f)), x = Math.min(len, way), hit = t + 0.8f - len / 1.4f, s = 0.34f * (0.7f + 0.3f * p) * smooth(t / 2 + 0.4f) * (1 + 0.10f * sin(t * 2.6f)) * (1 + 0.35f * x / len); int white = 0xFFFFFBF4, cream = 0xFFE9DFD2, grey = 0xFFA79C93, dark = 0xFF5F5651, ember = 0xFFF0A860;
        if (hit < 0.3f) { shell(m, x, s, t * 0.35f, cream, grey, white); m.sprite(SOFT, true, x, 0, 0, s * 1.7f, 0, alpha(ember, 0.45f));
            for (int o = 0; o < 6; o++) { float a = TAU * o / 6 + t * 0.35f, b = 0.8f * sin(o * 2.4f + t * 0.5f), puls = 0.6f + 0.4f * sin(t * 2.1f + o * 1.7f); for (int i = 0; i < 6; i++) { float f = i / 5f; at(i, x - 0.5f * s * b - 1.1f * f * f - 0.4f * f, sin(a) * (s * 0.8f + 0.95f * f * puls) + 0.35f * f * f, cos(a) * (s * 0.8f + 0.95f * f * puls), 0.045f + 0.17f * f); A[i] = 1 - f * f; D[i] = f; L[i] = 0; } rope(m, 6, false, 1.8f, 0, 0, 0, white, cream, 0.85f); rope(m, 6, true, 1.2f, 0, 0.3f * o - t * 0.09f, 0.08f, white, grey, 0.8f); } }
        for (int i = 0, n = m.some(16, 7); i < n; i++) { float from = 2 + (len - 2.5f) * i / n, age = (way - from) / 1.4f; if (age < 0 || age > 14 || from > x) continue; float k = age / 14, y = 0.09f * age; haze(m, from, y, 0.12f * sin(i * 2.4f), 0.45f + 0.9f * ease(k), 0.28f + 0.35f * k, i % 3 == 0 ? grey : i % 3 == 1 ? white : cream, 0.70f * (1 - smooth(k))); if (i % 2 == 0) rag(m, from, y + 0.1f, 0, 0.32f + 0.5f * k, i + 0.05f * t, i, cream, 0.6f * (1 - smooth(k * 1.2f))); }
        if (hit > -0.3f) { float life = dur - len / 1.4f + 0.8f, k = clamp((hit + 0.3f) / Math.max(8, life)), e = ease(k * 1.3f), go = 1 - smooth(k * 1.5f - 0.5f); blow(m, len, -1.5f, hit, 1.35f * p, Math.max(7, life * 0.8f), white, grey);
            for (int i = 0, n = m.some(44, 18); i < n; i++) { float f = i / (n - 1f), y = -1.3f + 4.6f * p * f * e, head = smooth((f - 0.62f) * 4), q = (0.30f + 1.25f * head * e) * p, a = i * 2.4f, w = (0.72f + 0.55f * head * e) * p; haze(m, len + cos(a) * q * 0.8f, y - 0.35f * head * q, sin(a) * q * 0.8f, w, w * 0.72f, i % 6 == 0 ? grey : i % 3 == 1 ? cream : white, 0.85f * go); if (i % 3 == 0) rag(m, len + cos(a) * q * 0.7f, y, sin(a) * q * 0.7f, w * 1.25f, a + 0.04f * t, i / 3, i % 2 == 0 ? cream : white, 0.55f * go); }
            for (int i = 0, n = m.some(16, 7); i < n; i++) { float a = TAU * i * 0.382f, v = 0.10f + 0.13f * rnd(i, 461), y = 0.30f * hit * (0.6f + 0.6f * rnd(i, 462)) - 0.035f * hit * hit; if (hit < 0 || y < -1.45f) continue; puff(m, len + cos(a) * v * hit, y, sin(a) * v * hit, 0.13f, dark, 0.75f * go); puff(m, len + cos(a) * v * hit, y + 0.03f, sin(a) * v * hit, 0.075f, i % 3 == 0 ? ember : white, go); } }
    }
}
