package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * The second set of attacks of the Sovereign of Hollow Stars: dead-star stone, silver, night glass and gold seams really built ({@link HollowBModels}, from Blender), set in falling starlight and black flame.
 * The poses are in docs/owner/art/follower_rework/hollow_star/effects; the moments here follow them. Render thread only, nothing is allocated while drawing.
 */
final class HollowBMoves {
    private HollowBMoves() {}

    static final java.util.Set<String> MOVES = java.util.Set.of("hollow_starfall_beam", "hollow_rift_gate", "hollow_lens_ring", "hollow_gravity_mine", "hollow_constellation_seal", "hollow_sun_nova", "hollow_dark_corona", "hollow_galactic_mending", "hollow_crack_of_stars");
    private static final int VOID = 0xFF0A0614, NIGHT = 0xFF1C1248, INDIGO = 0xFF3A2A96, VIOLET = 0xFF8450F4, LILAC = 0xFFC4A8FF, PALE = 0xFFF6F0FF, GOLD = 0xFFFFC24A, AMBER = 0xFFC87414, CREAM = 0xFFFFF2D0, DUST = 0xFF6E6480, EARTH = 0xFF6A4C34, ASH = 0xFF5E5866;
    private static final float TAU = 6.2832f, PI = 3.1416f;

    static boolean draw(String move, MagicMesh m, float t) {
        switch (move) {
            case "hollow_starfall_beam" -> starfall(m, t);
            case "hollow_rift_gate" -> rift(m, t);
            case "hollow_lens_ring" -> lens(m, t);
            case "hollow_gravity_mine" -> mine(m, t);
            case "hollow_constellation_seal" -> crane(m, t);
            case "hollow_sun_nova" -> nova(m, t);
            case "hollow_dark_corona" -> corona(m, t);
            case "hollow_galactic_mending" -> mending(m, t);
            case "hollow_crack_of_stars" -> crack(m, t);
            default -> { return false; }
        }
        return true;
    }

    // ------------------------------------------------------------------ small parts all of them use
    /** The way a thing is turned: side and up. */
    private static float sx, sy, sz, ux, uy, uz;
    private static void axes(float a, float b, float c, float d, float e, float f) { sx = a; sy = b; sz = c; ux = d; uy = e; uz = f; }
    /** Front along (sin a, 0, cos a), then leaned: its top goes to the front by {@code lean}. */
    private static void face(float a, float lean) { float c = cos(a), s = sin(a), p = cos(lean), q = sin(lean); axes(c, 0, -s, s * q, p, c * q); }
    /** Tumbling. */
    private static void tumble(float a, float b, float c) {
        float ca = cos(a), sa = sin(a), cb = cos(b), sb = sin(b), cc = cos(c), sc = sin(c), fx = sa * cb, fy = sb, fz = ca * cb, vx = -fy * sa, vy = cb, vz = -fy * ca;
        axes(ca * cc + vx * sc, vy * sc, -sa * cc + vz * sc, vx * cc - ca * sc, vy * cc, vz * cc + sa * sc);
    }
    private static void put(MagicMesh m, Props.Model d, float x, float y, float z, float scale, float hot, int light, float gone) { Props.thing(m, KIT_HOLLOWB, d, x, y, z, ux, uy, uz, sx, sy, sz, scale, -99, 99, 1, hot, light, gone); }
    private static void put(MagicMesh m, Props.Model d, float x, float y, float z, float scale) { put(m, d, x, y, z, scale, 0, 0, 0); }

    /** A star that is seen against a bright sky too: a violet shade round it, then its light. */
    private static void star(MagicMesh m, float x, float y, float z, float half, float turn, float on) {
        if (on <= 0.02f) return;
        m.sprite(SOFT, false, x, y, z, half * 0.75f, 0, alpha(INDIGO, 0.75f * on)); m.sprite(SPARK, true, x, y, z, half * 1.5f, turn, alpha(LILAC, on)); m.sprite(SPARK, true, x, y, z, half * 0.8f, turn, alpha(PALE, on));
    }
    /** A puff that hangs over the ground. */
    private static void puff(MagicMesh m, int k, float t, float x, float y, float z, float half, int argb, float on) { if (on > 0.03f) m.sprite(k % 2 == 0 ? SMOKE : CLOUD, false, x, Math.max(y, half * 0.6f), z, half, k * 1.9f + t * 0.03f, alpha(argb, on)); }
    /** Pieces that are thrown up, turn over and fall. */
    private static void rubble(MagicMesh m, Props.Model a, Props.Model b, int salt, float x, float y, float z, float wide, float far, float up, float size, int many, float e) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0; i < many; i++) {
            float g = i * 2.4f + salt, q = 0.35f + 0.65f * rnd(i, salt), d = wide + far * q * e, h = y * (1 - e * e) + up * (0.5f + 0.5f * rnd(i, salt + 1)) * 4 * e * (1 - e), s = size * (0.6f + 0.8f * rnd(i, salt + 2)) * clamp((1 - e) * 4);
            tumble(g + e * 5, e * 8 * (rnd(i, salt + 3) - 0.3f), i + e * 4); put(m, i % 2 == 0 ? a : b, x + cos(g) * d, Math.max(0.1f, h), z + sin(g) * d, s);
        }
    }
    /** Sparks of starlight that fly off a point and fall. */
    private static void sparks(MagicMesh m, int n, int salt, float x, float y, float z, float wide, float up, float e, int tail, int head) {
        if (e <= 0 || e >= 1) return;
        float o = ease(e), left = 1 - e;
        for (int i = 0; i < n; i++) {
            float a = i * 2.4f + salt, q = 0.3f + 0.7f * rnd(i, salt), vx = cos(a) * wide * q, vz = sin(a) * wide * q, vy = up * (0.4f + 0.6f * rnd(i, salt + 1)), Y = Math.max(0.05f, y + vy * o - up * 0.9f * e * e), s = 0.18f * left + 0.03f;
            m.streak(SPARK, true, x + vx * o, Y, z + vz * o, vx * s, (vy * left - up * e) * s, vz * s, 0.06f + 0.12f * left, alpha(tail, 0.8f * left), alpha(head, left));
        }
    }
    /** An upright shaft of light, brightest where it faces you, with a dark body so that it stands against the sky. */
    private static void shaft(MagicMesh m, float t, float x, float y0, float y1, float z, float r, float on, int dark, int mid, int core) {
        if (on <= 0.02f || y1 - y0 < 0.05f || r < 0.02f) return;
        for (int i = 0; i < 4; i++) m.point(x, i == 0 ? y0 : i == 1 ? mix(y0, y1, 0.15f) : i == 2 ? mix(y0, y1, 0.85f) : y1, z, r * 1.35f, alpha(dark, on * (i == 0 || i == 3 ? 0.2f : 1)));
        m.ribbon(SOFT, false, 0, 0.5f);
        for (int i = 0; i <= 8; i++) { float c = cos(i * TAU / 8) * r * 0.95f, s = sin(i * TAU / 8) * r * 0.95f; for (int j = 0; j < 3; j++) m.node(x + c, mix(y0, y1, j == 0 ? 0 : j == 1 ? 0.12f : 1), z + s, 0.5f, 0.5f, alpha(dark, on * (j == 0 ? 0 : 0.62f))); }
        m.net(SOFT, false, 3);
        for (int k = 1; k < 3; k++) {
            float w = r * (k == 0 ? 1.10f : k == 1 ? 0.95f : 0.22f); int c = k == 0 ? dark : k == 1 ? mid : core; float a = on * (k == 0 ? 0.95f : k == 1 ? 0.62f : 0.7f);
            for (int i = 0; i <= 3; i++) { float f = i == 0 ? 0 : i == 1 ? 0.10f : i == 2 ? 0.85f : 1; m.ring((y1 - y0) * f, w * (i == 0 ? 1.25f : 1), alpha(c, a * (i == 0 ? 0.15f : i == 3 ? 0.3f : 1))); }
            m.turned(k == 0 ? SMOKE : STREAK, k > 0, x, y0, z, 0, 1, 0, k == 2 ? 5 : 8, k == 0 ? 3 : 2, (y1 - y0) * (k == 0 ? 0.4f : 0.16f), t * (0.10f + 0.05f * k), t * 0.01f * (k - 1), 0, k == 0 ? EVEN : CORE);
        }
    }

    /** Tongues of black fire with a violet edge that stand side by side on a circle, turned to the eye, swaying, each going through its four pictures. */
    private static void fire(MagicMesh m, float t, float x, float y, float z, float r, float high, float back, int many, float on) {
        for (int i = 0; i < many; i++) {
            float a = TAU * i / many, beat = t * 0.45f + i * 1.7f, h = high * (0.72f + 0.5f * rnd(i, 3)) * (0.90f + 0.10f * sin(t * 0.7f + i * 2.3f)) * on, w = h * 0.34f + 0.35f * on; int cell = Math.floorMod((int) beat + i, 4); if (h < 0.05f) continue;
            float X = x + cos(a) * r, Z = z + sin(a) * r, ex = m.eye(0) - X, ez = m.eye(2) - Z, l = 1 / Math.max(0.01f, (float) Math.sqrt(ex * ex + ez * ez)), sx = -ez * l, sz = ex * l, u = (cell < 2 ? cell : cell + 4) / 8f, flip = i % 2 == 0 ? 1 : -1;
            for (int j = 0; j < 4; j++) {
                float f = j / 3f, off = 0.16f * h * f * sin(f * 2.6f - t * 0.34f + i * 2.1f), in = back * f * f;
                for (int s = -1; s <= 1; s += 2) m.node(X - cos(a) * in + sx * (off + s * w * flip), y + h * f, Z - sin(a) * in + sz * (off + s * w * flip), u + (s < 0 ? 0.002f : 0.123f), 0.998f - 0.121f * f, 0xFAFFFFFF);
            }
            m.net(KIT_HOLLOWB, false, 2);
        }
    }

    // ------------------------------------------------------------------ Starfall Beam
    private static final float HIGH = 8.6f;
    /** One after another down the line a round silver window opens in the sky, its eight leaves swing down, and a column of falling starlight with star stones sinking in it stands on the spot and burns a star into it. */
    private static void starfall(MagicMesh m, float t) {
        for (int k = 0; k < 3; k++) {
            float hit = 18 + 6 * k, x = 0, z = 5.5f + 6.5f * k, come = ease((t - 1 - 5 * k) / 7), late = k == 2 ? 5 : k, go = clamp((t - hit - 10 - late) / 7), s = 1.12f * come * (1 - go * go), open = smooth((t - hit + 9) / 7) * (1 - smooth((t - hit - 8 - late) / 6));
            if (t < 1 + 5 * k) continue; burn(m, t, x, z, t - hit, k, 57 - hit); if (go >= 1) continue;
            float spin = (1 - come) * 1.8f + t * 0.012f, y = HIGH + 1.2f * (1 - come);
            face(spin, 0); put(m, HollowBModels.WINDOW, x, y, z, s, 0.5f * (1 - come), LILAC, 0);
            for (int i = 0; i < 8; i++) {                                         // hinged on the ring, the points meet in the middle
                float a = spin + TAU * i / 8, th = 1.95f * open + 0.10f * sin(t * 0.5f + i) * open, c = cos(th), d = sin(th), ox = sin(a), oz = cos(a);
                axes(oz, 0, -ox, -d * ox, c, -d * oz); put(m, HollowBModels.PETAL, x + ox * 1.44f * s, y - 0.05f * s, z + oz * 1.44f * s, s);
            }
            m.halo(x, y, z, 0.6f, 2.6f * s, alpha(VIOLET, 0.45f * open));
            float fall = clamp((t - hit + 2.4f) / 2.4f); fall *= fall; float on = clamp(1 - (t - hit - 6 - late) / 6), foot = (y - 0.3f) * (1 - fall), r = 1.2f * (0.55f + 0.45f * ease((t - hit + 1) / 3)) * (0.35f + 0.65f * on);
            if (fall > 0 && on > 0.04f) {
                shaft(m, t, x, foot, y - 0.25f, z, r, on, INDIGO, VIOLET, PALE);
                for (int i = 0, n = 3; i < n; i++) {                              // the broken star sinks in it, stone by stone
                    float f = frac(i / (float) n + (t - hit) * 0.045f), h = foot + (y - 1.2f - foot) * (1 - f), a = i * 2.4f + t * 0.06f, q = 0.55f * r * (0.4f + 0.6f * rnd(i, 7));
                    tumble(a, t * 0.09f + i, i); put(m, HollowBModels.STARSTONE, x + cos(a) * q, h, z + sin(a) * q, (0.75f + 0.55f * rnd(i, 8)) * clamp(f * 6) * clamp((1 - f) * 9) * (0.3f + 0.7f * on), 0.18f, LILAC, 0);
                }
                for (int i = 0, n = m.some(4, 3); i < n; i++) { float f = frac(i * 0.37f + t * 0.11f), a = i * 2.4f, q = r * 1.12f; m.streak(SPARK, true, x + cos(a) * q, foot + (y - 1 - foot) * (1 - f), z + sin(a) * q, 0, 1.5f, 0, 0.16f, alpha(PALE, on), alpha(VIOLET, 0.2f * on)); }
            }
        }
    }
    /** The star burnt into the ground: eight rays, long and short in turn, dark with a glowing middle line; crust and sparks fly from it. */
    private static void burn(MagicMesh m, float t, float x, float z, float e, int k, float len) {
        if (e <= 0 || e >= len) return;
        float grow = ease(e / 4), on = 1 - smooth((e - 13) / (len - 13));
        for (int p = 0; p < 2; p++) for (int i = 0; i < 8; i++) {
            float a = TAU * i / 8 + 0.2f, l = (i % 2 == 0 ? 2.9f : 1.7f) * grow, w = (i % 2 == 0 ? 0.42f : 0.34f) * (p == 0 ? 1.25f : 0.8f), c = cos(a), s = sin(a), y = 0.05f + 0.02f * p + 0.004f * i; int col = p == 0 ? VOID : VIOLET;
            m.point(x, y, z, w * 0.7f, alpha(col, on)); m.point(x + c * l * 0.3f, y, z + s * l * 0.3f, w, alpha(col, on)); m.point(x + c * l, y, z + s * l, 0.02f, alpha(p == 0 ? NIGHT : PALE, on));
            m.blade(p == 0 ? SOFT : RIBBON, p == 1, p == 0 ? 0 : 1, p == 0 ? 0.5f : -t * 0.05f, -s, 0, c);
        }
        float f = clamp(1 - e / 5); m.sprite(SOFT, true, x, 0.5f, z, 2.6f * f, 0, alpha(LILAC, 0.8f * f)); star(m, x, 0.5f, z, 2.4f * f, 0, f);
        rubble(m, HollowBModels.STARSTONE, HollowBModels.CLOD0, 3 + k * 7, x, 0.3f, z, 0.7f, 2.2f, 1.1f, 0.50f, 3, e / 15);
        sparks(m, m.some(6, 4), 11 + k, x, 0.3f, z, 2.6f, 2.4f, e / 13, VIOLET, PALE);
        for (int i = 0, n = m.some(3, 2); i < n; i++) { float g = clamp(e / 14), a = i * 2.4f + k; puff(m, i, t, x + cos(a) * (0.9f + 1.4f * ease(g)), 0.3f + 0.5f * g, z + sin(a) * (0.9f + 1.4f * ease(g)), 0.5f + 0.5f * g, DUST, 0.7f * (1 - g) * clamp(g * 8)); }
    }

    // ------------------------------------------------------------------ Rift Gate
    private static final float[] WALK = {-2.2f, 1.8f, -1.6f, -2.0f, 1.2f, 3.6f}, HURT = {3.4f, 2.6f, -3.6f, 2.2f, 2.2f, -3.4f, -2.6f, -3.0f};
    /** Where the allies stand; a picture without a game has its own three. */
    private static int count(MagicMesh m) { return m.places < 0 ? 3 : Math.min(4, m.places); }
    private static float ally(MagicMesh m, float[] own, int k, int axis) { return m.places < 0 ? axis == 1 ? 0 : own[k * 2 + axis / 2] : m.place[k * 3 + axis]; }
    private static final float AX = 2.3f, AZ = 0.6f, AT = 0.62f, BX = 0.9f, BZ = 10.2f, BT = -0.30f, GS = 0.86f;
    /** The road from gate to gate: an easy bend. */
    private static float roadX(float f) { float g = 1 - f; return g * g * g * AX + 3 * g * g * f * (AX + 2.0f) + 3 * g * f * f * (BX + 1.4f) + f * f * f * BX; }
    private static float roadZ(float f) { float g = 1 - f; return g * g * g * AZ + 3 * g * g * f * (AZ + 2.9f) + 3 * g * f * f * (BZ - 3.4f) + f * f * f * BZ; }
    /** Two horned gates of dead-star stone rise out of the ground, their keystones drop into place, both eyes open on the same night; a road of lit steps comes up between them and comets run along it. */
    private static void rift(MagicMesh m, float t) {
        for (int g = 0; g < 2; g++) {
            float x = g == 0 ? AX : BX, z = g == 0 ? AZ : BZ, turn = g == 0 ? AT : BT, up = ease((t - 1 - 3 * g) / 10) * (1 - smooth((t - 50) / 9)), H = 5.5f, open = smooth((t - 11 - g) / 5) * (1 - smooth((t - 46) / 5)), c = cos(turn), s = sin(turn);
            if (up <= 0.01f) continue;
            float shake = up < 0.97f && t < 14 ? 0.025f * sin(t * 7 + g) : 0;
            face(turn, 0); Props.thing(m, KIT_HOLLOWB, HollowBModels.ARCH, x + shake, -H * GS * (1 - up), z, 0, 1, 0, c, 0, -s, GS, H * (1 - up), 99, 1, 0, 0, 0);
            if (open > 0.02f) {                                                   // the eye opens from the middle
                Props.thing(m, KIT_HOLLOWB, HollowBModels.PANE, x, -H * GS * (1 - up), z, 0, 1, 0, c * open, 0, -s * open, GS, 0, 99, 1, 0.7f * (1 - smooth((t - 14 - g) / 5)), LILAC, 0);
                float fx = m.eye(0) - x, fz = m.eye(2) - z, front = fx * s + fz * c > 0 ? 0.09f : -0.09f;
                for (int k = 0; k < 3; k++) {                                     // slow curls of light in it
                    for (int i = 0; i <= 6; i++) { float f = i / 6f, a = k * 2.1f + f * 3.2f + t * 0.09f, r = 0.15f + 0.68f * f, q = cos(a) * r * open * GS, h = (2.2f + sin(a) * r * 1.6f) * GS; m.point(x + c * q + s * front, h, z - s * q + c * front, 0.20f * sin(PI * clamp(f * 0.9f + 0.05f)), alpha(k == 0 ? PALE : k == 1 ? VIOLET : LILAC, open * 0.85f * (1 - 0.6f * f))); }
                    m.ribbon(RIBBON, true, 0.8f, -t * 0.03f);
                }
                star(m, x + s * front, 2.2f * GS, z + c * front, 0.55f * open, 0, open);
                m.halo(x, 2.2f, z, 0.8f, 3.0f, alpha(VIOLET, 0.38f * open));
            }
            for (int k = 0; k < 3; k++) {                                         // three loose keystones over the point
                float in = ease((t - 7 - 2 * k - 2 * g) / 6) * (1 - smooth((t - 48) / 5)), h = (4.55f + 0.62f * k) * GS + 3.0f * (1 - in) + 0.07f * sin(t * 0.18f + k * 2); if (in <= 0.02f) continue;
                face(turn + (1 - in) * 4 + 0.12f * sin(t * 0.1f + k), 0); put(m, HollowBModels.KEYSTONE, x, h, z, GS * (0.92f - 0.20f * k) * in);
            }
            float e = t - 2 - 3 * g; if (e < 16) for (int i = 0, n = m.some(8, 5); i < n; i++) { float q = i / (n - 1f) - 0.5f, f = clamp(e / 15 - 0.05f * (i % 3)); puff(m, i, t, x + c * q * 4.4f + s * (i % 2 - 0.5f) * 2, 0.2f + 0.7f * f, z - s * q * 4.4f + c * (i % 2 - 0.5f) * 2, 0.45f + 0.45f * f, i % 3 == 0 ? EARTH : DUST, 0.75f * (1 - f) * clamp(f * 9)); }
        }
        for (int i = 0; i < 9; i++) {                                             // the road
            float f = (i + 1.1f) / 10.2f, up = ease((t - 12 - 0.8f * i) / 4), down = smooth((t - 45 - 0.8f * i) / 5), x = roadX(f), z = roadZ(f), dx = roadX(f + 0.02f) - x, dz = roadZ(f + 0.02f) - z;
            if (up <= 0.02f || down >= 1) continue;
            float h = 0.26f * up - 0.5f * down + 0.03f * sin(t * 0.2f + i) - 0.4f * (1 - up), pulse = clamp(1 - Math.abs(frac(t * 0.045f) * 14 - 2 - i) * 0.6f);
            face((float) Math.atan2(dx, dz), 0); put(m, HollowBModels.STEP, x, h, z, 1.15f * (1 - down * 0.6f), 0.12f + 0.5f * pulse, LILAC, 0); m.sprite(SOFT, true, x, h + 0.25f, z, 0.8f, 0, alpha(VIOLET, (0.35f + 0.4f * pulse) * up * (1 - down)));
        }
        for (int k = 0; k < 6; k++) {                                             // comets run along it
            float b = 17 + k * 4.2f, f = (t - b) / 11; if (f <= 0 || f >= 1.35f) continue;
            float side = (k % 3 - 1) * 0.55f, high = 0.65f + 0.5f * rnd(k, 5);
            for (int p = 0; p < 2; p++) {
                for (int i = 0; i <= 10; i++) { float q = clamp(f - 0.36f * (1 - i / 10f)), g = i / 10f; m.point(roadX(q) + side * sin(PI * q), high + 0.3f * sin(q * 7 + k), roadZ(q), (p == 0 ? 0.30f : 0.13f) * g + 0.01f, alpha(p == 0 ? INDIGO : g > 0.8f ? PALE : LILAC, g * clamp((1.35f - f) * 3))); }
                m.ribbon(p == 0 ? SOFT : RIBBON, p == 1, p == 0 ? 0 : 1, p == 0 ? 0.5f : -t * 0.1f);
            }
            if (f < 1) star(m, roadX(f) + side * sin(PI * f), high + 0.3f * sin(f * 7 + k), roadZ(f), 0.55f, 0, 1);
        }
        for (int k = 0; k < count(m); k++) {                         // a comet of their own under everybody's feet
            float x = ally(m, WALK, k, 0), y = ally(m, WALK, k, 1), z = ally(m, WALK, k, 2), on = span(t, 15 + k, 19 + k, 40, 48); if (on <= 0.02f) continue;
            for (int q = 0; q < 2; q++) {
                for (int p = 0; p < 2; p++) {
                    for (int i = 0; i <= 9; i++) { float g = i / 9f, a = t * 0.34f + q * PI - 2.5f * (1 - g), r = 0.70f; m.point(x + cos(a) * r, y + 0.14f + 0.22f * g, z + sin(a) * r, (p == 0 ? 0.20f : 0.09f) * g + 0.01f, alpha(p == 0 ? INDIGO : g > 0.7f ? PALE : LILAC, on * g)); }
                    m.ribbon(SOFT, p == 1, 0, 0.5f);
                }
                float a = t * 0.34f + q * PI; star(m, x + cos(a) * 0.70f, y + 0.36f, z + sin(a) * 0.70f, 0.26f, 0, on);
            }
            m.sprite(SOFT, true, x, y + 0.1f, z, 0.9f, 0, alpha(VIOLET, 0.5f * on));
        }
    }

    // ------------------------------------------------------------------ Lens Ring
    /** Six great lenses in silver forks swing up round her on jointed arms, a star in the middle feeds them, they tip together and throw bent light outward; then they stand guard. */
    private static void lens(MagicMesh m, float t) {
        float feed = span(t, 7, 11, 13.5f, 16), push = clamp((t - 13.2f) / 9), spin = 0.30f + t * 0.008f;
        for (int k = 0; k < 6; k++) {
            float a = spin + TAU * k / 6, late = 0.7f * (k % 3), up = smooth((t - 1 - late) / 8), end = smooth((t - 42 - late) / 9), stand = up * (1 - end), c = cos(a), s = sin(a);
            if (t < 1 + late || end >= 1) continue;
            float size = clamp((t - 1 - late) / 3) * clamp((1 - end) * 4), kick = span(t, 11.5f, 14, 15, 21), lean = 1.65f * (1 - stand) - 0.26f * span(t, 9, 11.5f, 12, 13.6f) + 0.42f * kick - 0.20f * stand;
            // the arm: from the ground beside her out and up to the fork
            float r0 = 1.05f, r1 = 1.25f + 1.05f * stand, h1 = 0.12f + 0.46f * stand, dr = r1 - r0, dh = h1 - 0.08f, l = (float) Math.sqrt(dr * dr + dh * dh); dr /= l; dh /= l;
            axes(c, 0, -s, s * dr, dh, c * dr); Props.thing(m, KIT_HOLLOWB, HollowBModels.STRUT, s * r0, 0.08f, c * r0, ux * l, uy * l, uz * l, sx, sy, sz, size, -99, 99, 1, 0, 0, 0);
            face(a, lean); float x = s * r1, y = h1 + 0.02f, z = c * r1; put(m, HollowBModels.LENS, x, y, z, 0.88f * size, 0.45f * kick, LILAC, 0);
            float X = x + ux * 0.86f * size, Y = y + uy * 0.86f * size, Z = z + uz * 0.86f * size;           // the middle of the glass
            if (feed > 0.02f) { m.streak(RIBBON, true, 0, 1.75f, 0, X, Y - 1.75f, Z, 0.16f, alpha(PALE, feed), alpha(VIOLET, 0.9f * feed)); m.sprite(SOFT, true, X * 1.06f, Y, Z * 1.06f, 0.9f, 0, alpha(LILAC, 0.7f * feed)); }
            if (push > 0 && push < 1) bend(m, t, a, push);
        }
        if (feed > 0.02f) star(m, 0, 1.75f, 0, 0.8f * feed, t * 0.05f, feed);
        float g = clamp((t - 14) / 10); for (int i = 0, n = 6; i < n && g > 0 && g < 1; i++) { float a = TAU * i / n; puff(m, i, t, cos(a) * (2.6f + 2.0f * ease(g)), 0.25f + 0.3f * g, sin(a) * (2.6f + 2.0f * ease(g)), 0.4f + 0.5f * g, DUST, 0.65f * (1 - g) * clamp(g * 6)); }
    }
    /** What one lens throws: three crescents of bent light, tall in the middle and thin at the ends, one before the other, that widen as they run out. */
    private static void bend(MagicMesh m, float t, float a, float e) {
        for (int k = 0; k < 2; k++) {
            float f = clamp(e * 1.15f - 0.13f * k), o = ease(f), on = clamp(f * 8) * (1 - f * f) * (1 - f * f * f), r = 2.5f + (3.1f - 0.5f * k) * o, wide = 0.36f + 0.16f * o, tall = (0.55f + 0.75f * o) * (1 - 0.12f * k); if (on <= 0.02f) continue;
            for (int p = 0; p < 2; p++) {
                for (int i = 0; i <= 6; i++) { float u = i / 3f - 1, d = 1 - u * u, g = a + u * wide, q = r + 0.45f * d; m.point(sin(g) * q, 1.25f, cos(g) * q, tall * (0.45f + 0.55f * d) * (p == 0 ? 1.12f : 0.9f), alpha(p == 0 ? INDIGO : k == 0 ? LILAC : VIOLET, on * (p == 0 ? 0.95f : 0.7f) * d)); }
                m.blade(SOFT, p == 1, 0, 0.5f, 0, 1, 0);
            }
            for (int i = 0; i <= 6; i++) { float u = i / 3f - 1, d = 1 - u * u, g = a + u * wide, q = r + 0.45f * d + 0.05f; m.point(sin(g) * q, 1.25f, cos(g) * q, 0.17f * d + 0.01f, alpha(PALE, on * d)); }
            m.ribbon(SOFT, true, 0, 0.5f);
        }
    }

    // ------------------------------------------------------------------ Gravity Well Mine
    private static final float MZ = 8, WIDE = 4.25f;
    private static final float[] TICKS = {15, 20.5f, 25};
    /** The rings of the ground that bends: three of turf, the others of star cloth; and the two knots of a fold. */
    private static final float[] RINGS = {WIDE, 3.85f, 3.42f, 3.05f, 2.70f, 2.30f, 1.85f, 1.35f, 0.80f, 0.02f};
    /** Its folds: 1 on a crest, -1 in a valley. They run inward and turn a little, like cloth pulled into a drain. */
    private static float fold(float r, float a, float t) { float s = 0.55f * (WIDE - r) + 0.012f * t; return 0.62f * sin(9 * (a + 0.42f * s)) + 0.38f * sin(5 * (a - 0.10f) + 2.6f * s); }
    /** How high the ground lies {@code r} from the mine: up to a soft rim, then down into the dent. */
    private static float cloth(float t, float r) {
        float q = r / WIDE, dent = smooth((t - 6.5f) / 8) * (1 + 0.35f * smooth((t - 14) / 14)) * (1 - ease((t - 28.5f) / 2)), rim = (q - 0.66f) / (q > 0.66f ? 0.17f : 0.27f), h = 0.04f + 0.74f * dent * (float) Math.exp(-rim * rim);
        float e = t - 28.5f; if (e > 0) { float up = 2.5f * ease(e / 2.0f) * (1 - smooth((e - 1.8f) / 6)), w = (q - clamp(e / 11) * 1.1f) / 0.18f; h += up * (float) Math.exp(-q * q / 0.10f) + 0.70f * (float) Math.exp(-w * w) * clamp(1 - e / 14) * clamp(e); }
        return h * clamp((1.0f - q) * 8);
    }
    private static float ground(float t, float r, float a) { return cloth(t, r) * (1 + 0.30f * fold(r, a, t) * smooth((WIDE - r) / 1.2f) * clamp(r / 1.2f)); }
    /** An iron ball with blunt silver horns comes down and sinks in; the turf round it bends, tears and slides into a dent of dark star cloth that lies in soft folds; stars, sods and pebbles run in, it ticks three times, and the dent snaps up. */
    private static void mine(MagicMesh m, float t) {
        m.hold(MZ);
        float in = clamp(t / 3), drop = clamp((t - 4) / 4), y = 2.6f + 0.12f * sin(t * 0.8f) - 2.2f * drop * drop - 0.20f * smooth((t - 8) / 6), beat = 0, blow = t - 28.5f;
        for (float b : TICKS) beat = Math.max(beat, clamp((t - b) * 2) * clamp(1 - (t - b) / 3.2f));
        float open = ease((t - 5.5f) / 9) * (1 - smooth((t - 41) / 14)), flash = blow > 0 ? clamp(1 - blow / 6) : 0;
        if (open > 0.03f) for (int half = 0; half < 2; half++) for (int p = 0; p < 2; p++) {                 // two halves, so the strip of the picture ends where it begins; turf outside, star cloth inside
            for (int i = p == 0 ? 0 : 2, last = p == 0 ? 2 : 9; i <= last; i++) for (int j = 0; j <= 14; j++) {
                float a = PI * (half + j / 14f), r = RINGS[i] * open * (i == 2 ? 1 + 0.045f * sin(a * 11) + 0.03f * sin(a * 23) : i == 0 ? 1 + 0.05f * sin(a * 7) : 1), k = fold(r, a, t), h = ground(t, r, a), far = open < 1 ? smooth((open - 0.05f) * 3) : 1;
                float side = 0.5f * (ground(t, r, a + 0.12f) - ground(t, r, a - 0.12f)) / Math.max(0.3f, 0.24f * r), slope = (cloth(t, r + 0.2f) - cloth(t, r - 0.2f)) / 0.4f, lit = 0.80f + 0.26f * k + 0.9f * side - 0.30f * slope * (sin(a) * -0.8f + cos(a) * 0.5f);
                int c = p == 0 ? alpha(blend(0xFF000000, 0xFFFFFFE0, clamp(1.0f + 0.30f * (lit - 0.8f) - (i == 2 ? 0.30f : 0))), i == 0 ? 0 : 1) : blend(blend(0xFF141026, 0xFFF4ECFF, clamp(lit)), 0xFFFFFFFF, 0.5f * beat * clamp(1.2f - r / 2.2f) + 0.6f * flash);
                float u, v;
                if (p == 0) { u = (0.5f + 15.5f * (j % 2) * 0.96f + 16 * (i % 2)) / 256f; v = (112.5f + 15 * i) / 256f; } else { u = (64.5f + 95 * j / 14f) / 256f; v = (240.4f + 15.2f * (i - 2) / 7f) / 256f; }
                m.node(cos(a) * r, h * far + 0.02f, MZ + sin(a) * r, u, v, c);
            }
            m.net(KIT_HOLLOWB, false, 15);
        }
        if (blow < 0.2f) {
            tumble(0.4f + t * 0.10f * (1 - drop), 0.2f * (1 - drop), 0); put(m, HollowBModels.MINE, 0, y, MZ, in * (1 + 0.07f * beat), 0.35f * beat, VIOLET, 0);
            m.halo(0, y, MZ, 0.7f, 1.7f * in + 0.8f * beat, alpha(VIOLET, 0.35f * in + 0.5f * beat));
            if (beat > 0) { star(m, 0, y + 0.75f, MZ, 0.9f * beat, 0, beat); }
        }
        for (int i = 0; i < 11; i++) {                                             // torn sods lie over the edge of the dent and slip down it
            float a = TAU * (i + 0.35f * rnd(i, 3)) / 11, g = smooth((t - 9 - 3 * rnd(i, 4)) / 4), slip = clamp((t - 12 - 5 * rnd(i, 5)) / 16), r = mix(3.55f, i % 3 == 0 ? 1.5f : 2.75f, slip * slip); if (g <= 0 || blow > 1) continue;
            float tilt = -0.9f * (cloth(t, r - 0.5f) - cloth(t, r + 0.1f)); face(a + PI, tilt); put(m, i % 2 == 0 ? HollowBModels2.TURF0 : HollowBModels2.TURF1, sin(a) * (r + 0.35f), ground(t, r, PI * 0.5f - a) + 0.04f, MZ + cos(a) * (r + 0.35f), g * (0.85f + 0.3f * rnd(i, 6)));
        }
        for (int i = 0, n = m.some(14, 8); i < n && t > 9 && blow < 0; i++) {     // pebbles and clods roll after them
            float f = clamp((t - 9 - 5 * rnd(i, 5)) / 17), a = i * 2.4f + 0.7f * f * f, r = mix(4.1f - rnd(i, 6), 0.75f, f * f), s = (0.20f + 0.18f * rnd(i, 7)) * clamp(f * 8); tumble(a, -f * 9, i);
            put(m, i % 3 == 0 ? HollowBModels.CLOD0 : HollowBModels2.PEBBLE, cos(a) * r, ground(t, r, a) + s * 0.4f, MZ + sin(a) * r, s);
        }
        for (int i = 0, n = m.some(6, 4); i < n && t > 10 && blow < 0; i++) {     // star dust is drawn in over the folds, long soft arms that turn
            float a0 = TAU * i / n + t * 0.045f, on = smooth((t - 10) / 5) * clamp(-blow / 2);
            for (int j = 0; j <= 8; j++) { float q = j / 8f, r = mix(3.5f, 0.55f, q), a = a0 + 1.5f * q * q; m.point(cos(a) * r, ground(t, r, a) + 0.13f, MZ + sin(a) * r, 0.34f * sin(PI * clamp(0.08f + 0.88f * q)), alpha(i % 2 == 0 ? VIOLET : 0xFF6E5AD8, 0.75f * on * sin(PI * clamp(q * 0.9f + 0.05f)))); }
            m.ribbon(SMOKE, false, 1.0f, -t * 0.05f);
        }
        for (int i = 0, n = m.some(20, 10); i < n && t > 9 && blow < 0; i++) {     // and its stars with it
            float f = frac(t * 0.045f + i * 0.618f), a = i * 2.4f + 1.4f * f * f, r = mix(3.4f, 0.5f, f), on = sin(PI * f) * smooth((t - 9) / 4); m.sprite(SPARK, true, cos(a) * r, ground(t, r, a) + 0.14f, MZ + sin(a) * r, 0.17f + 0.20f * rnd(i, 9) * (1 + beat), a, alpha(i % 4 == 0 ? GOLD : PALE, on));
        }
        if (blow > 0) {
            float e = clamp(blow / 20); rubble(m, HollowBModels.CLOD0, HollowBModels2.PEBBLE, 5, 0, 0.6f, MZ, 0.6f, 4.0f, 3.4f, 0.85f, 16, blow / 21);
            for (int i = 0; i < 9 && blow < 15; i++) { float g = blow / 15, a = TAU * i / 9 + 0.3f, r = 1.4f + 3.2f * ease(g); tumble(a, 7 * g, 2 * g + i); put(m, i % 2 == 0 ? HollowBModels2.TURF0 : HollowBModels2.TURF1, sin(a) * r, 0.3f + (3.4f + 1.4f * rnd(i, 2)) * 4 * g * (1 - g) * 0.8f, MZ + cos(a) * r, 1.05f * clamp((1 - g) * 5)); }
            float f = clamp(1 - blow / 6); star(m, 0, 2.6f, MZ, 3.2f * f, 0.4f, f); m.halo(0, 2.2f, MZ, 0.5f, 4.2f * f, alpha(VIOLET, 0.8f * f));
            for (int i = 0, n = m.some(12, 8); i < n && blow < 12; i++) {           // violet weight that shoots up with the cone and opens
                float a = TAU * i / n + 0.2f * rnd(i, 8), g = ease(blow / 5), k = clamp(1 - blow / 12); for (int j = 0; j <= 4; j++) { float q = j / 4f, r = 0.35f + (0.6f + 1.7f * g) * q * q, h = (3.4f + 1.2f * rnd(i, 9)) * g * q; m.point(cos(a) * r, 0.2f + h, MZ + sin(a) * r, 0.34f * sin(PI * clamp(0.12f + 0.8f * q)), alpha(q > 0.6f ? LILAC : VIOLET, k * (1 - 0.4f * q))); }
                m.ribbon(FLAME, true, 0.8f, -t * 0.08f);
            }
            sparks(m, m.some(16, 9), 21, 0, 1.4f, MZ, 4.2f, 4.0f, blow / 16, VIOLET, PALE);
            for (int i = 0, n = m.some(14, 8); i < n; i++) { float a = i * 2.4f; puff(m, i, t, cos(a) * (0.8f + 3.0f * ease(e) * (0.5f + 0.5f * rnd(i, 4))), 0.4f + 1.3f * e, MZ + sin(a) * (0.8f + 3.0f * ease(e) * (0.5f + 0.5f * rnd(i, 4))), 0.6f + 0.8f * e, i % 2 == 0 ? EARTH : DUST, 0.8f * (1 - e) * clamp(e * 10)); }
        }
        m.hold(-1);
    }
    // ------------------------------------------------------------------ Constellation Seal
    /** The stars of the crane, in its own directions: head, neck, breast, tail; then of the left wing along its two joints. */
    private static final float[] BODY = {0, 2.24f, 2.7f, 0, 2.30f, 1.85f, 0, 1.15f, 1.65f, 0, 0.32f, 1.1f, 0, 0.1f, 0, 0, 0.0f, -1.1f, 0, 0, -2.2f};
    private static final float FY = 3.7f, FZ = -0.3f, FS = 1.06f;
    /** The middle of the crane and how far its breast is raised: cosine and sine. */
    private static float cy, cp, sp;
    private static float Y(float y, float z) { return cy + (y * cp + z * sp) * FS; }
    private static float Z(float y, float z) { return FZ + (z * cp - y * sp) * FS; }
    /** The dead stars leave her hat and take their places, lines join them, night glass fills the figure: a great crane rises over her, folds its wings up and strikes them down, and starlight sweeps the ground in the shape of two wings. */
    private static void crane(MagicMesh m, float t) {
        float join = smooth((t - 5) / 6), there = smooth((t - 8.5f) / 6), leave = clamp((t - 38) / 14), pitch = key(t, 8, 0.62f, 15, 0.62f, 20, 0.70f, 24, 0.10f, 30, 0.22f, 44, 0.60f);
        cy = FY + 0.5f * smooth((t - 12) / 7) - 0.75f * span(t, 20, 24, 27, 40) + 1.2f * smooth((t - 38) / 18); cp = cos(pitch); sp = sin(pitch);
        // the wings: open, folded up, struck down, slowly up again
        float flap = key(t, 8, 0.10f, 15, 0.38f, 20, 1.02f, 24, -0.66f, 30, -0.40f, 44, 0.35f), hand = key(t, 8, -0.05f, 15, 0.05f, 20, 0.55f, 24, -0.30f, 30, -0.25f, 44, 0.10f);
        float hot = 0.55f * span(t, 20, 23.5f, 25, 31), gone = Math.max(1 - there, leave), on = clamp(t / 2) * (1 - smooth((t - 46) / 10));
        boolean solid = there > 0.01f && leave < 1;
        if (solid) { axes(1, 0, 0, 0, cp, -sp); put(m, HollowBModels.CRANE, 0, cy, FZ, FS, hot, LILAC, gone); m.halo(0, cy + 0.5f, FZ, 1.5f, 4.5f, alpha(VIOLET, 0.30f * there * (1 - leave))); }
        for (int i = 0; i < BODY.length / 3; i++) spot(m, t, i, BODY[i * 3] * FS, Y(BODY[i * 3 + 1], BODY[i * 3 + 2]), Z(BODY[i * 3 + 1], BODY[i * 3 + 2]), i > 0, join, on);
        for (int s = 1; s >= -1; s -= 2) {
            float c = cos(flap), d = sin(flap), c2 = cos(hand + flap), d2 = sin(hand + flap), x0 = 0.30f * s, y0 = 0.22f, x1 = x0 + s * c * 2, y1 = y0 + d * 2; int b = s > 0 ? 10 : 20;
            if (solid) {
                axes(c, s * d * cp, -s * d * sp, -s * d, c * cp, -c * sp); put(m, s > 0 ? HollowBModels.WING_L : HollowBModels.WING_R, x0 * FS, Y(y0, 0.15f), Z(y0, 0.15f), FS, hot, LILAC, gone);
                axes(c2, s * d2 * cp, -s * d2 * sp, -s * d2, c2 * cp, -c2 * sp); put(m, s > 0 ? HollowBModels.TIP_L : HollowBModels.TIP_R, x1 * FS, Y(y1, 0.15f), Z(y1, 0.15f), FS, hot, LILAC, gone);
            }
            lx = 0; ly = Y(0.32f, 0.5f); lz = Z(0.32f, 0.5f);
            wing(m, t, b, x0, y0 + 0.06f, 0.45f, join, on); wing(m, t, b + 1, x1, y1 + 0.06f, 0.55f, join, on); wing(m, t, b + 2, x1 + s * c2 * 1.4f, y1 + d2 * 1.4f, 0.1f, join, on); wing(m, t, b + 3, x1 + s * c2 * 2.9f, y1 + d2 * 2.9f, -0.2f, join, on);
            lx = x1 * FS; ly = Y(y1, 0.55f); lz = Z(y1, 0.55f); wing(m, t, b + 4, x1 + s * 0.2f, y1, -1.7f, join, on);
        }
        sweep(m, t, clamp((t - 23) / 14));
    }
    private static float lx, ly, lz;
    private static void wing(MagicMesh m, float t, int i, float x, float y, float z, float join, float on) { spot(m, t, i, x * FS, Y(y, z), Z(y, z), true, join, on); }
    /** One star on its way from her hat to its place, and the line to the one before it. */
    private static void spot(MagicMesh m, float t, int i, float x, float y, float z, boolean line, float join, float on) {
        float f = ease((t - 0.35f * (i % 10)) / 7), a = i * 1.7f; x = mix(0.4f * cos(a), x, f); y = mix(2.5f, y, f) + 0.6f * sin(PI * f); z = mix(0.4f * sin(a), z, f);
        if (on <= 0) return;
        if (line && join > 0.02f) { m.streak(SOFT, false, lx, ly, lz, (x - lx) * join, (y - ly) * join, (z - lz) * join, 0.09f, alpha(INDIGO, 0.8f * on), alpha(INDIGO, 0.8f * on)); m.streak(SOFT, true, lx, ly, lz, (x - lx) * join, (y - ly) * join, (z - lz) * join, 0.05f, alpha(LILAC, on), alpha(LILAC, on)); }
        star(m, x, y, z, (i % 3 == 0 ? 0.55f : 0.40f) * (0.9f + 0.1f * sin(t * 0.5f + i)), 0, on); lx = x; ly = y; lz = z;
    }
    /** The blow on the ground: on either side one wing of light, nine feathers from a bent arm, the first ones long, the last ones short; it runs to the edge of the reach and folds back. */
    private static void sweep(MagicMesh m, float t, float e) {
        if (e <= 0 || e >= 1) return;
        float o = ease(e), on = clamp(e * 9) * (1 - e * e);
        for (int p = 0; p < 2; p++) for (int s = 1; s >= -1; s -= 2) {
            for (int i = 0; i < 9; i++) {
                float f = i / 8f, arm = 0.7f + (3.4f * (1 - 0.72f * f)) * o, a0 = 0.95f + 0.75f * f, bx = sin(a0) * arm, bz = cos(a0) * arm + 0.4f, a = 0.95f + 1.65f * f + 0.25f * (1 - o), l = (4.4f - 1.5f * f) * o, w = 0.62f * (0.4f + 0.6f * o);
                for (int j = 0; j <= 4; j++) { float g = j / 4f, b = a + 0.35f * g * g, W = w * (p == 0 ? 1.18f : 0.92f) * (g < 0.75f ? 0.40f + 0.80f * g : (1 - g) * 4.0f + 0.02f); m.point(s * (bx + sin(b) * l * g), 0.10f + 0.02f * i + 0.05f * p + 0.9f * g * g * (1 - 0.5f * e), bz + cos(b) * l * g, W, alpha(p == 0 ? NIGHT : j > 2 ? LILAC : VIOLET, on * (p == 0 ? 0.95f : 0.9f))); }
                m.blade(p == 0 ? SOFT : RIBBON, p == 1, p == 0 ? 0 : 1, p == 0 ? 0.5f : -t * 0.04f, cos(a) * s, 0.3f, -sin(a));
            }
            for (int j = 0; j <= 5; j++) { float g = j / 5f, a0 = 0.95f + 0.75f * (1 - g), arm = 0.7f + (3.4f * (0.28f + 0.72f * g)) * o; m.point(s * sin(a0) * arm * (0.2f + 0.8f * g), 0.35f + 0.25f * sin(PI * g), cos(a0) * arm * (0.2f + 0.8f * g) + 0.4f * g, (p == 0 ? 0.34f : 0.20f) * (1 - 0.6f * g), alpha(p == 0 ? NIGHT : PALE, on)); }
            m.ribbon(p == 0 ? SOFT : RIBBON, p == 1, p == 0 ? 0 : 1, p == 0 ? 0.5f : 0);     // the arm of the wing
        }
        sparks(m, m.some(18, 10), 31, 0, 0.6f, 0, 6.5f, 2.0f, e, VIOLET, PALE);
        for (int i = 0, n = m.some(12, 7); i < n; i++) { float a = TAU * i / n; puff(m, i, t, cos(a) * (1.4f + 4.8f * o), 0.3f + 0.4f * e, sin(a) * (1.4f + 4.8f * o), 0.5f + 0.6f * e, DUST, 0.55f * (1 - e) * clamp(e * 6)); }
    }
    /** A value that slides through moments: tick, value, tick, value ... */
    private static float key(float t, float t0, float v0, float t1, float v1, float t2, float v2, float t3, float v3, float t4, float v4, float t5, float v5) {
        if (t < t1) return mix(v0, v1, smooth((t - t0) / (t1 - t0)));
        if (t < t2) return mix(v1, v2, smooth((t - t1) / (t2 - t1)));
        if (t < t3) return mix(v2, v3, (float) Math.pow(clamp((t - t2) / (t3 - t2)), 2.2));
        if (t < t4) return mix(v3, v4, smooth((t - t3) / (t4 - t3)));
        return mix(v4, v5, smooth((t - t4) / (t5 - t4)));
    }

    // ------------------------------------------------------------------ Sun Nova
    /** Her sigil draws itself in the sky, the black sun comes out of it in its cracked crust and sinks between her hands; plate after plate breaks off, it folds in, and a low broad wave of black flame rolls out. */
    private static void nova(MagicMesh m, float t) {
        float drawn = clamp(t / 14), broken = clamp((t - 24) / 9), out = ease((t - 9) / 8), sink = smooth((t - 15) / 10), fold = clamp((t - 26.5f) / 3.5f), x = 0, y = mix(5.2f, 1.75f, sink), z = mix(0.3f, 2.0f, sink), r = 1.55f * out * mix(1, 0.62f, sink) * (1 - 0.93f * fold * fold);
        m.sigil(SIGN_HOLLOWB, 0, 5.2f, 0.1f, 0, 0.5f, 0.86f, 3.1f, t * 0.02f, 0.35f, drawn, broken, alpha(VIOLET, 1), alpha(LILAC, 1));
        if (t > 9 && t < 30) {
            float beat = 0.5f + 0.5f * sin(t * 1.1f);
            m.halo(x, y, z, r, r * 3.2f, alpha(VIOLET, 0.6f)); face(t * 0.03f, 0.2f); put(m, HollowBModels.HEART, x, y, z, r); m.globe(FLAME, true, x, y, z, r * 1.02f, t * 0.05f, alpha(VIOLET, 0.7f * out), EVEN); m.sprite(SOFT, true, x, y, z, r * 1.5f, 0, alpha(VIOLET, 0.35f + 0.25f * beat));
            for (int k = 0; k < 6; k++) { float a = k * TAU / 6 + t * 0.05f; for (int j = 0; j <= 4; j++) { float f = j / 4f, q = r * (1.0f + 0.5f * f), b = a + 0.9f * f; m.point(x + cos(b) * q, y + sin(b) * q * 0.9f, z + sin(b * 2 + k) * 0.35f * r, 0.26f * r * (1 - f) + 0.01f, alpha(f < 0.4f ? PALE : VIOLET, 0.8f * (1 - f) * out)); } m.ribbon(FLAME, true, 1, -t * 0.06f); }
        }
        for (int k = 0; k < 8 && t > 9; k++) {                                     // the crust: eight plates, one after another breaks away
            float off = t - 15.5f - 1.45f * ((k * 3) % 8), a = TAU * (k % 4) / 4 + t * 0.022f + (k > 3 ? 0.4f : 0); int s = k < 4 ? 1 : -1; if (off > 20) continue;
            float gap = 1.16f + 0.06f * sin(t * 0.9f + k) + (off > -3 ? 0.06f * (off + 3) : 0), c = cos(a), d = sin(a);
            // the plate's own middle looks along (1, 1, 1); side and front take its x and z, the lower four are turned over
            float ex = c + d, ez = c - d, X = x, Y = y, Z = z, S = r * gap, fly = 0;
            if (off > 0) { float e = off / 20; X = 0; Y = mix(5.2f, 1.75f, smooth((t - off - 15) / 10)); Z = mix(0.3f, 2.0f, smooth((t - off - 15) / 10)); S = 1.55f * mix(1, 0.62f, smooth((t - off - 15) / 10)) * 1.2f * clamp((1 - e) * 4); fly = e; }
            float dx, dy = s * 0.58f, dz; if (s > 0) axes(c, 0, -d, 0, 1, 0); else axes(c, 0, -d, 0, -1, 0);
            float zx = sy * uz - sz * uy, zz = sx * uy - sy * ux; dx = (sx + zx) * 0.58f; dz = (sz + zz) * 0.58f;
            if (fly > 0) { float w = off * 0.16f, cw = cos(w), sw = sin(w), vx = ux, vy = uy, vz = uz; X += dx * (3.6f * ease(fly)); Z += dz * (3.6f * ease(fly)); Y = Math.max(0.35f, Y + dy * 2 * ease(fly) + 1.6f * fly - 9.5f * fly * fly); ux = vx * cw + zx * sw; uy = vy * cw; uz = vz * cw + zz * sw; }
            put(m, HollowBModels.PLATE, X, Y, Z, S, 0.12f, VIOLET, 0);
            if (off > 0 && off < 8) sparks(m, 4, k * 5, X, Y, Z, 1.5f, 1.2f, off / 8, VIOLET, PALE);
        }
        for (int i = 0, n = m.some(18, 10); i < n && fold > 0 && fold < 1; i++) { float a = i * 2.4f, h = 1 - 2 * (i + 0.5f) / n, w = (float) Math.sqrt(1 - h * h), q = 3.2f * (1 - fold) + 0.3f; m.streak(RIBBON, true, x + cos(a) * w * q * 1.4f, y + h * q * 1.4f, z + sin(a) * w * q * 1.4f, -cos(a) * w * q * 0.6f, -h * q * 0.6f, -sin(a) * w * q * 0.6f, 0.14f, alpha(VIOLET, 0), alpha(PALE, fold)); }
        if (t > 29) {
            float f = clamp(1 - (t - 29) / 6); star(m, x, y, z, 4.0f * f, 0, f); m.halo(x, y, z, 0, 4 * f, alpha(VIOLET, 0.8f * f));
            wave(m, t, clamp((t - 29.5f) / 27));
        }
    }
    /** The rolling wave: a dark foot, a high back, a crest that leans over with a white-violet lip, tongues of black flame on it. */
    private static void wave(MagicMesh m, float t, float e) {
        if (e <= 0 || e >= 1) return;
        float o = 1 - (float) Math.pow(1 - e, 1.9), R = 1.0f + 11.0f * o, tall = 2.1f * clamp(e * 7) * (1 - 0.75f * e * e), on = clamp((1 - e) * 3.2f) * clamp(e * 12), zc = 2.0f * (1 - clamp(e * 3)); int n = 36;
        for (int p = 0; p < 2; p++) {
            for (int i = 0; i <= n; i++) {
                float a = TAU * i / n, c = cos(a), s = sin(a), h = tall * (0.85f + 0.22f * sin(a * 5 + t * 0.12f) + 0.10f * sin(a * 11 - t * 0.2f)), w = 1.0f + 1.6f * clamp(o * 2);
                for (int j = 0; j < 5; j++) { float q = j == 0 ? -1.5f : j == 1 ? -0.7f : j == 2 ? -0.1f : j == 3 ? 0.30f : 0.42f, H = j == 0 ? 0.02f : j == 1 ? 0.45f : j == 2 ? 0.92f : j == 3 ? 0.95f : 0.62f, r = Math.max(0.05f, R + (q + 0.06f * p) * w); m.node(c * r, H * h + 0.03f, zc + s * r, a / TAU * (p == 0 ? 10 : 14), j * 0.35f - t * (0.05f + 0.03f * p), alpha(p == 0 ? VOID : j > 2 ? INDIGO : NIGHT, on * (j == 0 ? 0.25f : p == 0 ? 1 : 0.75f))); }
            }
            m.net(p == 0 ? SMOKE : FLAME, false, 5);
        }
        for (int i = 0; i <= n; i++) {                                               // the lip
            float a = TAU * i / n, c = cos(a), s = sin(a), h = tall * (0.85f + 0.22f * sin(a * 5 + t * 0.12f) + 0.10f * sin(a * 11 - t * 0.2f)), w = 1.0f + 1.6f * clamp(o * 2);
            for (int j = 0; j < 3; j++) { float r = Math.max(0.05f, R + (j == 0 ? 0.02f : j == 1 ? 0.30f : 0.44f) * w); m.node(c * r, h * (j == 0 ? 1.04f : j == 1 ? 1.01f : 0.74f) + 0.05f, zc + s * r, a / TAU * 12, j * 0.5f - t * 0.05f, alpha(j == 1 ? LILAC : VIOLET, on * (j == 1 ? 0.85f : 0.05f))); }
        }
        m.net(FLAME, true, 3);
        fire(m, t, 0, tall * 0.5f, zc, R + 0.1f, 2.0f * clamp(tall * 0.8f), 0.9f, m.some(44, 28), clamp((1 - e) * 4));
    }

    // ------------------------------------------------------------------ Dark Corona
    /** A crown as wide as a house comes out of the ground round her, twelve prongs of burnt silver on a jewelled band; black fire stands up between them, the grass turns to ash, and the ash falls upward. */
    private static void corona(MagicMesh m, float t) {
        float grey = ease((t - 2) / 22), off = smooth((t - 55) / 24), lit = smooth((t - 18) / 8) * (1 - smooth((t - 57) / 14)), blaze = span(t, 21, 26, 28, 40);
        if (t > 0 && off < 1) for (int p = 0; p < 2; p++) {                         // the dead ground
            for (int j = 0; j <= 4; j++) { float f = j / 4f; m.ring(0, 0.2f + 11.8f * grey * f, alpha(p == 0 ? ASH : VOID, (1 - off) * (p == 0 ? 0.95f : 0.45f) * (j == 4 ? 0 : 1))); }
            m.turned(p == 0 ? WEAVE : FLAME, false, 0, 0.03f + 0.02f * p, 0, 0, 1, 0, 24, p == 0 ? 8 : 5, p == 0 ? 2 : 2.4f, 0, p * 0.3f + t * 0.002f, 0, EVEN);
        }
        for (int k = 0; k < 12; k++) {
            float a = TAU * k / 12, c = cos(a), s = sin(a), up = ease((t - 4 - 0.9f * ((k * 5) % 12)) / 9); if (up <= 0.01f || off >= 1) continue;
            float low = 6.4f * (1 - up); axes(c, 0, -s, 0, 1, 0);
            Props.thing(m, KIT_HOLLOWB, HollowBModels.PRONG, s * 8.5f, -low - 0.03f, c * 8.5f, 0, 1, 0, c, 0, -s, 1, low, 99, 1, 0.22f * blaze, VIOLET, off);
        }
        if (lit > 0.01f) fire(m, t, 0, 1.0f, 0, 8.45f, 2.6f * lit * (1 + 0.12f * blaze), -0.45f, m.some(36, 24), clamp(lit * 1.5f));      // black fire between the prongs
        for (int i = 0, n = m.some(70, 34); i < n; i++) {                            // ash falls upward
            float f = frac(t * (0.018f + 0.012f * rnd(i, 1)) + rnd(i, 2)), born = t - f / 0.024f, a = i * 2.4f, r = 1.6f + 9.6f * (float) Math.sqrt(rnd(i, 3)), on = clamp((t - 14) / 10) * (1 - off) * clamp(f * 8) * clamp((1 - f) * 5); if (born < 6 || on < 0.03f) continue;
            m.sprite(i % 4 == 0 ? SPARK : LICK, i % 4 == 0, cos(a) * r + 0.3f * sin(t * 0.12f + i), 0.1f + 5.2f * f, sin(a) * r + 0.3f * cos(t * 0.1f + i), i % 4 == 0 ? 0.24f : 0.16f + 0.14f * rnd(i, 5), t * 0.12f + i, alpha(i % 4 == 0 ? LILAC : i % 4 == 1 ? 0xFF8A8494 : ASH, on));
        }
        for (int i = 0, n = m.some(22, 12); i < n && t < 26; i++) { float f = clamp((t - 4 - 9 * rnd(i, 6)) / 11), a = TAU * i / n; puff(m, i, t, sin(a) * 8.9f, 0.3f + 0.8f * f, cos(a) * 8.9f, 0.6f + 0.7f * f, i % 2 == 0 ? EARTH : DUST, 0.75f * (1 - f) * clamp(f * 9)); }
        if (blaze > 0.02f) sparks(m, m.some(16, 8), 41, 0, 1.5f, 0, 10, 6, (t - 24) / 22, VIOLET, PALE);
    }

    // ------------------------------------------------------------------ Galactic Mending
    /** The mended bowl, as wide as a table, forms over the group out of its gold seams; a small galaxy turns in it, it tips, and starlight runs in slow threads on everyone, where gold seams close over the body. */
    private static void mending(MagicMesh m, float t) {
        float form = smooth((t - 1) / 11), off = clamp((t - 60) / 11), tip = 0.42f * smooth((t - 15) / 8) * (1 - smooth((t - 52) / 9)), way = 0.8f + t * 0.055f, y = 4.3f + 0.10f * sin(t * 0.12f) + 0.6f * off, S = 1.0f;
        float lx = cos(way) * sin(tip), lz = sin(way) * sin(tip), ly = cos(tip), l = (float) Math.sqrt(ly * ly + lx * lx); axes(ly / l, -lx / l, 0, lx, ly, lz);
        if (off < 1 && form > 0) {
            Props.thing(m, KIT_HOLLOWB, HollowBModels.BOWL, 0, y, 0, ux, uy, uz, sx, sy, sz, S, -9, 0.05f + 1.75f * form, 1, 0.35f * (1 - smooth((t - 10) / 6)), GOLD, off);
            float zx = sy * uz - sz * uy, zy = sz * ux - sx * uz, zz = sx * uy - sy * ux, open = smooth((t - 9) / 8) * (1 - off);
            if (form < 1) for (int i = 0, n = 14; i < n; i++) { float a = i * 2.4f + t * 0.1f, r = 0.5f + 1.9f * form, H = 1.75f * form; star(m, (sx * cos(a) + zx * sin(a)) * r + ux * H, y + (sy * cos(a) + zy * sin(a)) * r + uy * H, (sz * cos(a) + zz * sin(a)) * r + uz * H, 0.26f, 0, clamp(t / 2)); }
            // the galaxy stands half out of the bowl and leans to whoever looks, so it is never seen edge-on
            float gx = m.eye(0), gz = m.eye(2), g = 0.95f / Math.max(0.5f, (float) Math.sqrt(gx * gx + gz * gz)), nx = ux * 0.75f + gx * g, ny = uy * 0.75f, nz = uz * 0.75f + gz * g, q = 1 / (float) Math.sqrt(nx * nx + ny * ny + nz * nz), cx = ux * 2.05f, cy = y + uy * 2.05f, cz = uz * 2.05f; nx *= q; ny *= q; nz *= q;
            q = 1 / (float) Math.sqrt(nx * nx + nz * nz + 1e-4f); float ax = nz * q, az = -nx * q, bx = ny * az, by = nz * ax - nx * az, bz = -ny * ax, turn = -t * 0.085f;
            m.halo(cx, cy, cz, 0.4f, 2.9f, alpha(VIOLET, 0.40f * open)); m.sprite(SOFT, false, cx, cy, cz, 2.3f * open, 0, alpha(NIGHT, 0.75f * open));
            for (int p = 0; p < 2; p++) for (int k = 0; k < 4; k++) {                 // four arms, two of them long
                for (int i = 0; i <= 9; i++) { float f = i / 9f, a = k * TAU / 4 + 3.6f * (float) Math.sqrt(f) + turn, r = (k % 2 == 0 ? 2.05f : 1.45f) * f * open, u = cos(a) * r, v = sin(a) * r; m.point(cx + ax * u + bx * v, cy + by * v, cz + az * u + bz * v, (p == 0 ? 0.52f : 0.26f) * (1 - 0.6f * f), alpha(p == 0 ? INDIGO : f < 0.3f ? CREAM : k % 2 == 0 ? LILAC : VIOLET, open * (p == 0 ? 0.85f : 0.70f) * clamp((1 - f) * 4))); }
                m.ribbon(p == 0 ? SOFT : FLAME, p == 1, p == 0 ? 0 : 1.4f, p == 0 ? 0.5f : t * 0.02f);
            }
            for (int i = 0, n = m.some(18, 10); i < n; i++) { float e = rnd(i, 2), a = i * 2.4f + turn * (1.6f - 0.6f * e), r = 0.3f + 1.8f * e, u = cos(a) * r, v = sin(a) * r; m.sprite(SPARK, true, cx + ax * u + bx * v, cy + by * v, cz + az * u + bz * v, 0.18f + 0.16f * rnd(i, 4), 0, alpha(i % 3 == 0 ? GOLD : PALE, open)); }
            m.sprite(SOFT, true, cx, cy, cz, 0.75f * open, 0, alpha(CREAM, 0.9f * open));
        }
        int n = m.places < 0 ? 4 : Math.min(4, m.places);
        for (int k = 0; k <= n; k++) {                                              // the last thread is her own
            float X = k < n ? ally(m, HURT, k, 0) : 0, Y = k < n ? ally(m, HURT, k, 1) : 0, Z = k < n ? ally(m, HURT, k, 2) : 0.25f, d = (float) Math.sqrt(X * X + Z * Z), a = k < n ? (float) Math.atan2(Z, X) : 1.3f;
            float lean = cos(a) * lx + sin(a) * lz, vx = cos(a) - lx * lean, vy = -ly * lean, vz = sin(a) - lz * lean, w = 2.32f / (float) Math.sqrt(vx * vx + vy * vy + vz * vz);    // the rim nearest to them
            pour(m, t, k, lx * 1.70f + vx * w, y + ly * 1.70f + vy * w, lz * 1.70f + vz * w, X, Y, Z, d);
        }
    }
    /** One slow thread of starlight from the rim to a body, and the gold seams that close over it. */
    private static void pour(MagicMesh m, float t, int k, float x0, float y0, float z0, float x, float y, float z, float d) {
        float run = clamp((t - 17 - 0.5f * k) / 7), stop = clamp((t - 48 - 0.5f * k) / 9), head = y + 1.95f; if (run <= 0) return;
        float bow = 0.5f + 0.25f * d;
        if (stop < 1) for (int p = 0; p < 3; p++) {
            for (int i = 0; i <= 10; i++) {
                float f = mix(stop, run, i / 10f), g = f * f * (0.4f + 0.6f * f), w = (p == 0 ? 0.30f : p == 1 ? 0.17f : 0.05f) * (0.75f + 0.25f * sin(f * 14 - t * 0.5f)) * clamp((1 - Math.abs(i / 5f - 1)) * 4 + 0.15f);
                m.point(mix(x0, x, clamp(f * 1.25f) * (2 - clamp(f * 1.25f))), mix(y0, head, g) + 0.35f * sin(PI * clamp(f * 1.6f)) * (1 - f), mix(z0, z, clamp(f * 1.25f) * (2 - clamp(f * 1.25f))), w, alpha(p == 0 ? INDIGO : p == 1 ? (k % 2 == 0 ? LILAC : GOLD) : PALE, p == 0 ? 0.85f : p == 1 ? 0.8f : 0.9f));
            }
            m.ribbon(p == 0 ? SOFT : p == 1 ? RIBBON : STREAK, p == 2, p == 0 ? 0 : 1.6f, p == 0 ? 0.5f : -t * 0.045f);
        }
        float fill = smooth((t - 23 - 0.5f * k) / 13), on = clamp((t - 23) / 3) * (1 - smooth((t - 58) / 11)); if (on <= 0.02f) return;
        for (int q = 0; q < 4; q++) for (int p = 0; p < 2; p++) {                    // seams of gold run up the body from the ground and close
            float a = q * TAU / 4 + 0.5f + k;
            for (int i = 0; i <= 7; i++) { float f = fill * i / 7f, b = a + 0.42f * (rnd(q * 9 + i, 17) - 0.5f) + 0.12f * i, r = (0.47f - 0.09f * f * f) * (f > 0.86f ? 1 - (f - 0.86f) * 4 : 1); m.point(x + cos(b) * r, y + 0.08f + 2.0f * f, z + sin(b) * r, (p == 0 ? 0.13f : 0.055f) * (i == 7 ? 0.3f : 1), alpha(p == 0 ? AMBER : i == 7 ? PALE : GOLD, on)); }
            m.ribbon(p == 0 ? SOFT : RIBBON, false, p == 0 ? 0 : 1, p == 0 ? 0.5f : -t * 0.03f);
        }
        m.halo(x, y + 1.1f, z, 0.5f, 1.4f, alpha(GOLD, 0.30f * on)); star(m, x, y + 2.15f, z, 0.6f * on * (1 - 0.4f * fill), 0, on * run);
        for (int i = 0; i < 4; i++) { float f = frac(t * 0.035f + i / 4f), a = i * 2.4f + t * 0.05f; m.sprite(SPARK, true, x + cos(a) * 0.65f, y + 0.2f + 2.0f * f, z + sin(a) * 0.65f, 0.17f, 0, alpha(i % 2 == 0 ? GOLD : LILAC, on * sin(PI * f))); }
    }

    // ------------------------------------------------------------------ Crack of Stars
    private static final int ROWS = 9;
    /** How far the slabs of a row stand open, 0..1. */
    private static float lid(float t, int row, int side) {
        float a = t - 9.5f - 1.25f * row - 0.4f * side, b = t - 43 - 1.35f * row - 0.5f * side; float up = a <= 0 ? 0 : a < 5 ? ease(a / 5) * 1.08f : 1 + 0.08f * (1 - smooth((a - 5) / 4)); return up * (1 - (float) Math.pow(clamp(b / 5), 2.4));
    }
    /** A line of light runs from her down the lane, then its ground opens like a zip: two rows of thick slabs with black glass under them stand up away from the split, and a white-gold river of stars shines out of the deep; they fall shut one after another. */
    private static void crack(MagicMesh m, float t) {
        float far = 1.2f + 23.6f * smooth((t - 6) / 7), shut = clamp((t - 43) / 17);
        // the first thin split, light leaks out of it
        float thin = clamp((t - 6) / 2) * (1 - smooth((t - 46) / 14));
        if (thin > 0) for (int p = 0; p < 2; p++) {
            for (int i = 0; i <= 24; i++) { float f = i / 24f, z = 1.0f + (far - 1.0f) * f; m.point(0.34f * (rnd(i, 3) - 0.5f) * (z < 23 ? 1 : 0), 0.07f + 0.02f * p, z, (p == 0 ? 0.30f : 0.16f) * clamp((1 - f) * 6 + 0.1f), alpha(p == 0 ? AMBER : CREAM, thin)); }
            m.blade(p == 0 ? SOFT : STREAK, p == 1, p == 0 ? 0 : 6, p == 0 ? 0.5f : -t * 0.05f, 1, 0, 0);
        }
        for (int i = 0; i < ROWS; i++) {
            float z = 2.4f + 2.6f * i, o0 = lid(t, i, 0), o1 = lid(t, i, 1), o = Math.min(o0, o1); if (o0 <= 0 && o1 <= 0) continue;
            for (int s = 0; s < 2; s++) {
                float th = (s == 0 ? o0 : o1) * (1.02f + 0.42f * (rnd(i * 2 + s, 5) - 0.5f)) + (t < 40 ? 0.012f * sin(t * 1.7f + i * 2 + s) * o : 0), c = cos(th), d = sin(th), q = s == 0 ? 1 : -1; if (th <= 0.004f) continue;
                axes(-q * c, d, 0, q * d, c, 0); Props.thing(m, KIT_HOLLOWB, (i + s) % 3 == 0 ? HollowBModels.SLAB0 : (i + s) % 3 == 1 ? HollowBModels.SLAB1 : HollowBModels.SLAB2, q * 2.72f, 0.03f, z, ux, uy, uz, sx, sy, sz, 0.99f + 0.10f * (rnd(i + 9 * s, 6) - 0.5f), -99, 99, 1, 0, 0, 0);
            }
            float slam = t - 48 - 1.35f * i; if (slam > 0 && slam < 7) for (int k = 0; k < 3; k++) puff(m, k + i, t, (k - 1) * 1.8f, 0.2f + 0.08f * slam, z, 0.45f + 0.08f * slam, k == 1 ? AMBER : DUST, 0.6f * (1 - slam / 7));
        }
        for (int s = 0; s < 2; s++) for (int p = 0; p < 2; p++) {                                                        // the lips of the wound burn white-gold
            float q = s == 0 ? 1 : -1; for (int i = 0; i <= ROWS * 2; i++) { int k = Math.min(ROWS - 1, i / 2); float o = lid(t, k, s), th = o * (1.02f + 0.42f * (rnd(k * 2 + s, 5) - 0.5f)), l = 2.36f + 0.14f * sin(i * 2.7f + s); m.point(q * (2.72f - l * cos(th)), 0.08f + l * sin(th), 1.1f + 1.3f * i, p == 0 ? 0.34f : 0.10f, alpha(p == 0 ? AMBER : CREAM, clamp(o * 3) * (p == 0 ? 0.6f : 0.95f) * (i == 0 || i == ROWS * 2 ? 0 : 1))); } m.ribbon(SOFT, true, 0, 0.5f);
        }
        river(m, t);
        // the light that was under the field: white-gold curtains shoot up out of the crack behind its running tip, sink, and glow on until it shuts
        float glow = smooth((t - 7) / 3) * (1 - smooth((t - 44) / 9)), jet = (float) Math.exp(-Math.max(0, t - 12) * 0.10f);
        if (glow > 0) for (int p = 0; p < 3; p++) {                                                                       // tall enough to stand well over the slabs from the side; the two outer ones are solid gold, so they also show in daylight
            for (int i = 0; i <= 26; i++) { float z = 1.2f + 22.6f * i / 26f, came = clamp((far - z) / 3) * smooth(Math.min(i, 26 - i) / 3f + 0.02f), h = came * (3.9f + 1.7f * jet + (1.3f + 1.2f * jet) * sin(i * 1.15f + t * 0.22f + p * 2.1f) * sin(i * 0.43f - t * 0.13f + p)) * (1 - smooth((t - 42 - i * 0.2f) / 8)), x = 0.55f * (p - 1) + 0.18f * sin(i * 1.7f + p); for (int j = 0; j < 4; j++) { float f = j / 3f; m.node(x * (1 + 0.8f * f) + 0.30f * f * sin(i * 0.9f + t * 0.2f), 0.02f + h * f, z, p == 1 ? 0.03f + 0.94f * (0.5f + 0.5f * sin(i * 0.62f - t * 0.05f)) : 0.5f, p == 1 ? 1 - f : 0.5f, alpha(p == 1 ? (j < 2 ? GOLD : AMBER) : j == 0 ? CREAM : j == 1 ? 0xFFFFDC7A : j == 2 ? GOLD : AMBER, glow * came * (j == 3 ? 0 : p == 1 ? 0.62f : j == 0 ? 0.80f : j == 1 ? 0.62f : 0.38f))); } }
            m.net(p == 1 ? AURORA : SOFT, p == 1, 4);
        }
        float tip = clamp((t - 6) / 7); if (tip > 0 && t < 17) { float left = 1 - smooth((t - 12.5f) / 4); m.light(0, 0.7f, Math.min(far, 24), 1.9f, CREAM, left); for (int i = 0; i < 12; i++) { float a = 3.1416f * (i + 0.5f) / 12, l = 1.6f + 1.8f * rnd(i, 81); m.streak(STREAK, true, 0, 0.2f, Math.min(far, 24), cos(a) * l * 0.8f, sin(a) * l, -0.8f, 0.13f, alpha(PALE, left), alpha(GOLD, 0)); } }
        for (int i = 0, n = m.some(20, 10); i < n && glow > 0; i++) { float z = 1.6f + 21.5f * rnd(i, 82), f = frac(t * 0.045f + rnd(i, 83)); if (z > far) continue; m.sprite(SPARK, true, 1.5f * (rnd(i, 84) - 0.5f) + 0.3f * sin(f * 6 + i), 0.3f + 4.2f * f, z, 0.30f * (1 - 0.6f * f), i, alpha(i % 3 == 0 ? LILAC : CREAM, glow * sin(3.1416f * f))); }
    }
    /** The river of stars in the open lane: a dark deep, bands of gold that flow away from her, white threads in the middle, light that stands up out of it, stars that ride on it. */
    private static void river(MagicMesh m, float t) {
        for (int p = 0; p < 3; p++) {
            for (int i = 0; i <= ROWS * 2; i++) {
                float z = 1.0f + 1.3f * i, o = clamp(lid(t, Math.min(ROWS - 1, i / 2), 0) * (i == 0 ? 0.4f : 1) * (i == ROWS * 2 ? 0.2f : 1)), w = (p == 0 ? 2.45f : p == 1 ? 2.0f : 0.85f) * o + 0.02f, sway = p == 0 ? 0 : 0.28f * sin(z * 0.7f - t * 0.12f + p);
                for (int j = 0; j < 5; j++) { float u = j / 2f - 1; m.node(u * w + sway * o, 0.05f + 0.05f * p + 0.06f * p * (1 - u * u), z, p == 0 ? 0.5f : z * 0.14f - t * (0.03f + 0.04f * p), p == 0 ? 0.5f : j * (p == 2 ? 0.25f : 0.5f), alpha(p == 0 ? blend(NIGHT, VOID, Math.abs(u) * 0.8f) : p == 1 ? blend(CREAM, GOLD, Math.abs(u)) : GOLD, o * (j == 0 || j == 4 ? (p == 0 ? 1 : 0.05f) : p == 2 ? 0.6f : 1))); }
            }
            m.net(p == 0 ? SOFT : p == 1 ? MILKY : AURORA, p > 0, 5);
        }
        for (int p = 0; p < 2; p++) {                                                  // curtains of light that stand up out of the split
            for (int i = 0; i <= ROWS * 2; i++) {
                float z = 1.0f + 1.3f * i, o = clamp(lid(t, Math.min(ROWS - 1, i / 2), p)) * (i == 0 || i == ROWS * 2 ? 0 : 1), h = (3.4f + 0.9f * sin(z * 1.3f + t * 0.15f + p * 2)) * o + 0.05f, x = (p - 0.5f) * 1.5f + 0.35f * sin(z * 0.8f - t * 0.1f + p);
                for (int j = 0; j < 3; j++) { float f = j / 2f; m.node(x * (1 + 0.6f * f) + 0.25f * f * sin(z + t * 0.2f), 0.05f + h * f, z, z * 0.12f - t * 0.02f, 1 - f, alpha(j == 0 ? CREAM : GOLD, o * (j == 0 ? 0.35f : j == 1 ? 0.55f : 0))); }
            }
            m.net(AURORA, true, 3);
        }
        for (int i = 0, n = m.some(46, 24); i < n; i++) {                              // stars ride away on it, some leap out
            float f = frac(t * 0.022f + rnd(i, 21)), z = 1.4f + 22.6f * f, o = clamp(lid(t, Math.min(ROWS - 1, (int) ((z - 1) / 2.6f)), 0)), leap = i % 3 == 0 ? 2.6f * Math.abs(sin(f * 16 + i)) : 0.35f, x = (rnd(i, 22) - 0.5f) * 3.0f; if (o < 0.15f) continue;
            float s = (0.26f + 0.24f * rnd(i, 23)) * o; if (i % 3 == 0) star(m, x, 0.3f + leap, z, s * 1.2f, 0, o); else m.sprite(SPARK, true, x, 0.2f + leap, z, s * 1.3f, 0, alpha(i % 2 == 0 ? CREAM : GOLD, o));
        }
        float hit = span(t, 19, 22, 23, 32); if (hit > 0.02f) m.sprite(SOFT, true, 0, 1.2f, 23.6f, 2.6f * hit, 0, alpha(GOLD, 0.8f * hit));
        rubble(m, HollowBModels.CLOD0, HollowBModels.CLOD1, 61, 0, 0.4f, 6, 0.8f, 3.5f, 1.8f, 0.55f, 6, (t - 12) / 16); rubble(m, HollowBModels.CLOD1, HollowBModels.CLOD0, 71, 0, 0.4f, 14, 0.8f, 3.5f, 1.8f, 0.55f, 6, (t - 17) / 16); rubble(m, HollowBModels.CLOD0, HollowBModels.CLOD1, 81, 0, 0.4f, 21, 0.8f, 3.2f, 1.8f, 0.55f, 5, (t - 21) / 16);
    }
}
