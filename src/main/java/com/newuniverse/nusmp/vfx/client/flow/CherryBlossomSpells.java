package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.CherryBlossomSpells.Basic.*;
import static com.newuniverse.nusmp.vfx.client.flow.CherryBlossomSpells.Ink.*;
import static com.newuniverse.nusmp.vfx.client.flow.CherryBlossomSpells.Likeness.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * Cherry Blossom Magic, a magic of illusions: petals, and false sights made of petals. Kirsch's blizzard is a bank of petals with figures that dive in and out of it.
 * As in the show his doubles wear his own look: the caster's skin and the pose they hold now ({@link CasterDouble}); they come and go limb by limb under petals. Where nobody knows the caster they are figures of petals.
 */
final class CherryBlossomSpells extends MagicArt {
    private static final String[] PAGES = {"cherry_blossom_strike", "razor_petal_stream", "petal_fan", "blossom_snare", "petal_veil", "petal_step", "beautifying_bloom", "magic_cherry_blossom_blizzard", "everlasting_sakura_grove", "petal_burst", "blossom_spring", "sakura_lance", "petal_cyclone", "falling_petal_rain", "ultimate_cherryblossom",
            "clones_of_the_beautiful_me", "dance_of_100_million_cherry_blossoms", "blossom_blessing", "scent_of_spring"};
    /** How far each page is sent in spell_arts.txt: a cast that got that far met nobody. */
    private static final float[] REACH = {24, 24, 0, 18, 0, 0, 0, 0, 0, 4, 0, 17, 5, 0, 0, 0, 0, 0, 0};
    /** The tick of the blow, for the screen; -1 = none. */
    private static final float[] BLOW = {-1, -1, 6, -1, -1, -1, -1, -1, -1, 5, -1, 4, 6, -1, 140, -1, -1, -1, -1};
    /** A second packet of this size is what the first body on the way gets. */
    private static final float HIT = 0.6f;
    /** How far the drawing is lifted: 0 for a cast, which starts at the chest, 1.465 for an area, which starts on the grass. away = it stands at the foe, so nobody looks at it from the caster's eyes. met = somebody stands at the end of the cast. */
    private static float up; static boolean away, met;

    @Override String[] pages() { return PAGES; }
    @Override float blow(int spell, float dur) { return BLOW[spell]; }
    @Override boolean caster(int spell) { return spell != 3 && spell != 6 && spell != 9; }
    /** The Dance and the Blessing are worn: +x is where he looks now. */
    @Override boolean turns(int spell) { return spell == 16 || spell == 17; }
    /** Whom the clones throw at, whom the Dance cuts, to whom the Scent drifts. */
    @Override float seek(int spell, int part, float size) { return spell == 15 ? 12 : spell == 16 ? 21 : spell == 18 ? 7 : 0; }
    private static void begin(MagicMesh m, float lift, boolean far) { up = lift; away = far; met = false; sprite(m, SOFT, false, 0, -1.6f, 0, 0.02f, 0, 0x10000000); }

    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        begin(m, 0, false); if (t <= 0 || t >= dur) return true; met = len < REACH[spell] - 0.05f; boolean hit = p <= HIT;
        switch (spell) {
            case 0 -> { if (!hit) { Doubles.basic(m, 0, t, dur, Math.min(len, 12)); Basic.strike(m, t, dur, len); } else if (met) Basic.struck(m, t, len); }
            case 1 -> { Doubles.basic(m, 1, t, dur, len); Basic.stream(m, t, dur, len); }
            case 2 -> { Doubles.basic(m, 2, t, dur, len); Basic.fan(m, t, dur); }
            case 3 -> { if (met) Basic.runners(m, t, dur, len); }
            case 5 -> { Illusion.D = Math.max(2, Math.min(9, len - 0.3f)); Illusion.step(m, t, dur, len); }
            case 9 -> More.burst(m, t, dur, len);
            case 10 -> { Doubles.more(m, 2, t, dur, len); More.spring(m, t, dur); }
            case 11 -> { if (!hit) { Doubles.more(m, 3, t, dur, Math.min(len, 12)); More.lance(m, t, dur, len); } else if (met) More.pierced(m, t, len); }
            case 12 -> { Doubles.more(m, 4, t, dur, len); More.cyclone(m, t, dur, len); }
            default -> { return false; }
        }
        return true;
    }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        begin(m, 1.465f, spell == 3 || spell == 7 || spell == 8 || spell == 13); if (t <= 0 || t >= dur) return true;
        switch (spell) {
            case 3 -> { Basic.OPENS = dur - 36; Doubles.basic(m, 3, t, dur, 0); Basic.snare(m, t, dur, 0); }
            case 4 -> { Basic.LIFTED = dur - 22; Basic.veil(m, t, dur); }
            case 6 -> { Basic.wide = r; Basic.bloom(m, t, dur, 0); }
            case 7 -> { Illusion.broad = r; Illusion.blizzard(m, t, dur, 0); }
            case 8 -> { More.broad = r; Doubles.more(m, 0, t, dur, 0); More.grove(m, t, dur, 0); }
            case 13 -> { Doubles.more(m, 6, t, dur, 0); More.rain(m, t, dur, 0); }
            case 14 -> { Doubles.more(m, 7, t, dur, 0); More.thousand(m, t, dur); }
            case 15 -> { Likeness.clones(m, t, dur); OwnEye.calm(m, t, dur); }
            case 16 -> Likeness.dance(m, t, dur);
            case 17 -> Likeness.blessing(m, t, dur);
            case 18 -> Likeness.scent(m, t, dur);
            default -> { return false; }
        }
        return true;
    }
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        if (spell != 6) return false; begin(m, 0.45f, true); if (t > 0 && t < dur && len(m.eye(0), m.eye(1) - 0.6f, m.eye(2)) > 0.8f) Basic.healed(m, t, dur); return true;
    }

    static void node(MagicMesh m, float x, float y, float z, float u, float v, int c) { m.node(x, y + up, z, u, v, c); }
    static void point(MagicMesh m, float x, float y, float z, float half, int c) { m.point(x, y + up, z, half, c); }
    static void sprite(MagicMesh m, int tex, boolean light, float x, float y, float z, float half, float turn, int c) { m.sprite(tex, light, x, y + up, z, half, turn, c); }
    static void facing(MagicMesh m, float x, float y, float z, float[] out) { m.facing(x, y + up, z, out); }
    static float eye(MagicMesh m, int axis) { return m.eye(axis) - (axis == 1 ? up : 0); }

    static final class Ink {
        static final int INK = 0xFF16100F, BARK = 0xFF3A2826, RIND = 0xFF7A625A, ROSE = 0xFFB23E5C, PAPER = 0xFFF5EBE2;
        static final float TAU = 6.2832f, PI = 3.1416f;
        /** Own sheet: heaps of petals, streams of petals, single petals. */
        static final int OWN = picture("magic_own_cherry_blossom");

        static boolean own(MagicMesh m) { return !away && Math.abs(eye(m, 0)) < 1 && Math.abs(eye(m, 2)) < 1 && Math.abs(eye(m, 1)) < 1; }

        static float over(float k) { return k <= 0 ? 0 : k >= 1 ? 1 : 1 - (1 - k) * (1 - k) * cos(k * 5); }

        // ---- what every spell is made of
        /** One petal from its heart x, y, z along d; roll turns it round itself. Its back is greyer. big = with the notch at the tip. */
        static void petal(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float roll, float l, float w, boolean big) {
            float d = Math.max(1e-4f, len(dx, dy, dz)); dx /= d; dy /= d; dz /= d; boolean up = Math.abs(dy) > 0.9f; float ux = up ? 0 : -dz, uy = up ? dz : 0, uz = up ? -dy : dx, k = Math.max(1e-4f, len(ux, uy, uz)); ux /= k; uy /= k; uz /= k;
            float vx = dy * uz - dz * uy, vy = dz * ux - dx * uz, vz = dx * uy - dy * ux, c = cos(roll), s = sin(roll), sx = ux * c + vx * s, sy = uy * c + vy * s, sz = uz * c + vz * s, nx = vx * c - ux * s, ny = vy * c - uy * s, nz = vz * c - uz * s;
            boolean back = nx * (eye(m, 0) - x) + ny * (eye(m, 1) - y) + nz * (eye(m, 2) - z) < 0; float lit = 0.5f + 0.5f * (back ? -ny : ny); int heart = back ? 0xFFA8566A : 0xFFC4627A, mid = blend(back ? 0xFFD6B4BB : 0xFFEBCBD0, 0xFFFCEEEC, lit), tip = blend(back ? 0xFFDCC6C8 : 0xFFF0D9DB, 0xFFFFFAF6, lit), dim = blend(mid, 0xFFB98A95, 0.40f);
            int n = big ? 3 : 2; for (int r = 0; r < 3; r++) for (int q = 0; q < n; q++) { float o = big ? q - 1 : 2 * q - 1, e = r == 0 ? 0.06f : r == 1 ? 1 : 0.42f, f = r == 0 ? 0 : r == 1 ? 0.46f : big && q == 1 ? 0.84f : 1, b = l * (r == 1 ? (big && q == 1 ? 0.02f : 0.13f) : r == 2 ? 0.06f : 0); node(m, x + dx * l * f + sx * w * o * e + nx * b, y + dy * l * f + sy * w * o * e + ny * b, z + dz * l * f + sz * w * o * e + nz * b, .5f, .5f, r == 0 ? heart : r == 1 ? (q == n - 1 ? dim : mid) : q == n - 1 ? mid : tip); } m.net(SOFT, false, n);
        }
        /** A petal that lies on the ground. */
        static void fallen(MagicMesh m, float x, float z, float a, float l) { if (l < 0.02f) return; float c = cos(a) * l, s = sin(a) * l; node(m, x, -1.452f, z, .5f, .5f, 0xFFC9808F); node(m, x + 0.55f * c - 0.34f * s, -1.44f, z + 0.55f * s + 0.34f * c, .5f, .5f, 0xFFF0D0D5); node(m, x + 0.55f * c + 0.34f * s, -1.44f, z + 0.55f * s - 0.34f * c, .5f, .5f, 0xFFDDB0B8); node(m, x + c, -1.44f, z + s, .5f, .5f, 0xFFFDF1EE); m.net(SOFT, false, 2); }
        /** A band along the first n points of X, Y, Z, turned to the eye: a stream of petals, or a dry stroke of ink. It thins out at both ends, a = how full it is. */
        /** The shade of his petals in the story: violet, never black. */
        static final int SHADE = 0xFF9474B2;
        static void gust(MagicMesh m, int n, float w0, float w1, float rep, float run, boolean ink, int col, float a) {
            if (a <= 0.03f || n < 3) return; if (ink) col = blend(SHADE, 0xFFF6E2EE, clamp((col >> 8 & 255) / 255f - 0.1f)); for (int i = 0; i < n; i++) { int p = Math.max(0, i - 1), q = Math.min(n - 1, i + 1); float f = i / (n - 1f), ax = X[q] - X[p], ay = Y[q] - Y[p], az = Z[q] - Z[p], ex = eye(m, 0) - X[i], ey = eye(m, 1) - Y[i], ez = eye(m, 2) - Z[i], x = ay * ez - az * ey, y = az * ex - ax * ez, z = ax * ey - ay * ex, h = mix(w0, w1, f) * (ink ? 0.25f + 0.75f * smooth(f * 5) : 1) / Math.max(1e-4f, len(x, y, z)), k = a * (ink ? smooth(f * 6 + 0.3f) * smooth((1 - f) * 1.8f + 0.12f) : smooth(f * 4 + 0.15f) * smooth((1 - f) * 4 + 0.15f)), near = smooth((len(ex, ey, ez) - 0.9f) / 1.2f);
                for (int c = 0; c < 2; c++) node(m, X[i] + x * h * (2 * c - 1), Y[i] + y * h * (2 * c - 1), Z[i] + z * h * (2 * c - 1), (ink ? 0.6265f : 0.5015f) + 0.122f * c, (rep * f - run) / 4, alpha(col, k * near)); } m.net(OWN, false, 2);
        }
        /** Dark wood through X, Y, Z: knotted, black at both edges, lighter where it faces the sky. */
        static void bough(MagicMesh m, int n, float w0, float w1, int salt) {
            for (int i = 0; i < n; i++) { int p = Math.max(0, i - 1), q = Math.min(n - 1, i + 1); float f = i / (n - 1f), ax = X[q] - X[p], ay = Y[q] - Y[p], az = Z[q] - Z[p], ex = eye(m, 0) - X[i], ey = eye(m, 1) - Y[i], ez = eye(m, 2) - Z[i], x = ay * ez - az * ey, y = az * ex - ax * ez, z = ax * ey - ay * ex, l = Math.max(1e-4f, len(x, y, z)), h = mix(w0, w1, f) * (0.82f + 0.42f * rnd(i, salt)) / l * (y < 0 ? -1 : 1), turn = 0.35f * sin(1.7f * i + salt);
                for (int c = 0; c < 4; c++) { float o = c == 0 ? -1 : c == 1 ? -0.45f + turn : c == 2 ? 0.40f + turn : 1; node(m, X[i] + x * h * o, Y[i] + y * h * o, Z[i] + z * h * o, .5f, .5f, c == 0 ? INK : c == 1 ? blend(INK, BARK, 0.4f + 0.6f * rnd(i, salt + 1)) : c == 2 ? blend(BARK, RIND, rnd(i, salt + 2) * 0.8f) : 0xFF2A1C1B); } } m.net(SOFT, false, 4);
        }
        /** A crooked twig between two points into X, Y, Z. */
        static void crook(int n, float ax, float ay, float az, float bx, float by, float bz, float bend, int salt) { for (int i = 0; i < n; i++) { float f = i / (n - 1f), k = bend * sin(PI * f) + (i > 0 && i < n - 1 ? 0.35f * bend : 0); X[i] = mix(ax, bx, f) + k * (rnd(i, salt) - 0.5f); Y[i] = mix(ay, by, f) + k * (rnd(i, salt + 1) - 0.35f); Z[i] = mix(az, bz, f) + k * (rnd(i, salt + 2) - 0.5f); } }
        /** An open blossom that looks at you, a little aside. k = how far it is open. */
        static void blossom(MagicMesh m, float x, float y, float z, float r, float k, int salt) {
            if (k <= 0.02f) return; float ex = eye(m, 0) - x, ey = eye(m, 1) - y, ez = eye(m, 2) - z, l = Math.max(1e-4f, len(ex, ey, ez)); ex = ex / l + 0.9f * (rnd(salt, 1) - 0.5f); ey = ey / l + 0.9f * (rnd(salt, 2) - 0.3f); ez = ez / l + 0.9f * (rnd(salt, 3) - 0.5f); float h = Math.max(1e-3f, (float) Math.sqrt(ex * ex + ez * ez)), sx = -ez / h, sz = ex / h, ux = -ey * ex / h, uy = h, uz = -ey * ez / h;
            if (l < 26 * r) { int leap = l < 11 * r ? 1 : 2; for (int i = 0; i < 5; i++) { float a = TAU * i / 5 + salt, c = cos(a), s = sin(a), dx = sx * c + ux * s, dy = uy * s, dz = sz * c + uz * s, qx = -sx * s + ux * c, qy = uy * c, qz = -sz * s + uz * c, d = r * (0.35f + 0.65f * k); boolean lo = s < -0.2f; for (int j = 0; j < 6; j++) for (int q = 0; q < 5; q += leap) { if (leap == 2 && (j == 1 || j == 3)) continue; float f = ROUND[j], o = q / 2f - 1, w = WIDE[j] * (0.25f + 0.75f * k) * o, g = f * (1 - 0.16f * o * o * (j > 3 ? 1 : 0)) - (q == 2 && j == 5 ? 0.09f : 0), hi = (1 - k) * f * 0.9f + 0.10f * f * f + 0.07f * o * o * f + 0.006f * i; int cc = blend(j == 0 ? 0xFF8E2F4A : j == 1 ? ROSE : j == 2 ? 0xFFDF9FAC : j == 3 ? 0xFFF3D3D8 : 0xFFFDEFEC, 0xFFC993A0, (lo ? 0.22f : 0) + (q == 4 ? 0.20f : q == 1 || q == 3 ? j > 1 && j < 5 ? 0.10f : 0 : 0)); node(m, x + (dx * g + qx * w + ex * hi) * d, y + (dy * g + qy * w + ey * hi) * d, z + (dz * g + qz * w + ez * hi) * d, .5f, .5f, cc); } m.net(SOFT, false, leap == 1 ? 5 : 3); }
                if (leap == 1) for (int i = 0; i < 5; i++) { float a = TAU * (i + 0.5f) / 5 + salt, c = cos(a) * 0.30f * r * k, s = sin(a) * 0.30f * r * k, w = 0.016f * r, hi = 0.16f * r; for (int j = 0; j < 2; j++) { node(m, x + (sx * c + ux * s) * j - sx * sin(a) * w + ex * hi * j, y + uy * s * j + uy * cos(a) * w + ey * hi * j, z + (sz * c + uz * s) * j - sz * sin(a) * w + ez * hi * j, .5f, .5f, j == 0 ? 0xFF7A2A42 : 0xFFF3D9C4); node(m, x + (sx * c + ux * s) * j + sx * sin(a) * w * 2 + ex * hi * j, y + uy * s * j - uy * cos(a) * w * 2 + ey * hi * j, z + (sz * c + uz * s) * j + sz * sin(a) * w * 2 + ez * hi * j, .5f, .5f, j == 0 ? 0xFF7A2A42 : 0xFFF3D9C4); } m.net(SOFT, false, 2); } return; }
            for (int i = 0; i < 5; i++) { float a = TAU * i / 5 + salt, c = cos(a), s = sin(a), dx = sx * c + ux * s + ex * (1.2f - 0.8f * k), dy = uy * s + ey * (1.2f - 0.8f * k), dz = sz * c + uz * s + ez * (1.2f - 0.8f * k), qx = -sx * s + ux * c, qy = uy * c, qz = -sz * s + uz * c, d = r * k; boolean lo = s < 0; node(m, x, y, z, .5f, .5f, ROSE); node(m, x + (0.6f * dx + 0.46f * qx) * d, y + (0.6f * dy + 0.46f * qy) * d, z + (0.6f * dz + 0.46f * qz) * d, .5f, .5f, lo ? 0xFFE8CACF : 0xFFFBEBEA); node(m, x + (0.6f * dx - 0.46f * qx) * d, y + (0.6f * dy - 0.46f * qy) * d, z + (0.6f * dz - 0.46f * qz) * d, .5f, .5f, lo ? 0xFFD5ABB4 : 0xFFEFD3D7); node(m, x + dx * d, y + dy * d, z + dz * d, .5f, .5f, lo ? 0xFFF4E2E2 : 0xFFFFFAF6); m.net(SOFT, false, 2); }
        }
        static final float[] ROUND = {0.04f, 0.22f, 0.45f, 0.70f, 0.90f, 1.0f}, WIDE = {0.03f, 0.17f, 0.36f, 0.50f, 0.42f, 0.22f};
        /** One cut: a thin pale sliver with an ink edge. */
        static void sliver(MagicMesh m, float x, float y, float z, float a, float l, float k) { if (k <= 0 || k >= 1) return; float c = cos(a), s = sin(a), w = 0.055f * (1 - k), h = ease(k * 2) * l, b = smooth(k * 1.4f - 0.4f) * l; for (int j = 0; j < 2; j++) { for (int i = 0; i < 3; i++) { float o = mix(-l + 2 * b, -l + 2 * h, i / 2f), e = i == 1 ? (j == 0 ? 2.0f : 1) * w : 0; for (int q = -1; q < 2; q += 2) node(m, x - 0.3f - 0.02f * j, y + s * o + c * e * q, z + c * o - s * e * q, .5f, .5f, j == 0 ? INK : 0xFFFFF8F4); } m.net(SOFT, false, 2); } }

        // ---- Magic Cherry Blossom Blizzard
        static final float CALM = 160;
        /** The wind of the storm: it blows evenly and dies down after CALM. */
        static float wind(float t) { return t < CALM ? t : CALM + 9 * (1 - (float) Math.exp((CALM - t) / 9)); }
        static float gx, gy, gz;
    }

    static final class Basic {
        private static final float TAU = 6.2832f, PI = 3.1416f, G = -1.45f;

        /** From his own eyes, wherever along his way he is. */
        static boolean mine(MagicMesh m) { return !away && Math.abs(eye(m, 2)) < 0.5f && Math.abs(eye(m, 1)) < 1; }

        // ---- shared by the basic pages
        /** From his own eyes only: single petals that drift by at the left and right edge, never through the middle. */
        static void edges(MagicMesh m, float t, float dur, int n, float speed, float at) {
            if (!mine(m)) return; float k = smooth(t / 3) * (1 - smooth((t - dur + 7) / 6)); for (int i = 0; i < n; i++) { float f = (speed * t + rnd(i, 301)) % 1, s = i % 2 == 0 ? 1 : -1, x = 0.9f + 3.4f * f, l = 0.20f * k * smooth(f * 6) * smooth((1 - f) * 6); petal(m, at + x, 0.9f - 2.0f * rnd(i, 302) - 0.6f * f, s * x * (0.52f + 0.28f * rnd(i, 303)), 1, -0.3f, 0.3f * sin(0.2f * t + i), 0.25f * t + i, l, 0.36f * l, i % 3 == 0); }
        }
        /** Petals that come down round a place and lie there until the end. */
        static void settle(MagicMesh m, float t, float t0, float dur, float cx, float cz, float r, float top, int n, int salt) {
            float gone = 1 - smooth((t - dur + 7) / 6); for (int i = 0, k = m.some(n, n / 3); i < k; i++) { float q = (t - t0 - 7 * rnd(i, salt)) / (8 + 8 * rnd(i, salt + 1)), a = TAU * rnd(i, salt + 2), d = r * (float) Math.sqrt(rnd(i, salt + 3)), x = cx + cos(a) * d, z = cz + sin(a) * d; if (q <= 0) continue; if (q >= 1) { fallen(m, x, z, 9 * a, 0.21f * gone); continue; } petal(m, x + 0.22f * sin(6 * q + i), mix(top * (0.4f + 0.6f * rnd(i, salt + 4)), G, q), z + 0.22f * cos(5 * q + i), sin(4 * q + i), -0.35f, cos(4 * q + i), 5 * q + i, 0.22f * smooth(q * 6), 0.08f, i % 3 == 0); }
        }
        /** The petal as a weapon: long, keen, with a rose heart and one vein, and a thin edge of ink. It lies along d; roll as with a petal. */
        static void blade(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float roll, float l, float w, float ink) {
            if (l < 0.03f) return; float d = Math.max(1e-4f, len(dx, dy, dz)); dx /= d; dy /= d; dz /= d; boolean up = Math.abs(dy) > 0.9f; float ux = up ? 0 : -dz, uy = up ? dz : 0, uz = up ? -dy : dx, k = Math.max(1e-4f, len(ux, uy, uz)); ux /= k; uy /= k; uz /= k;
            float vx = dy * uz - dz * uy, vy = dz * ux - dx * uz, vz = dx * uy - dy * ux, c = cos(roll), s = sin(roll), sx = ux * c + vx * s, sy = uy * c + vy * s, sz = uz * c + vz * s, nx = vx * c - ux * s, ny = vy * c - uy * s, nz = vz * c - uz * s;
            for (int j = 0; j < 2; j++) { if (j == 0 && ink <= 0) continue; for (int i = 0; i < 7; i++) { float f = i / 6f, h = w * (float) Math.pow(f, 0.7f) * (1 - f * f) * 1.95f + (j == 0 ? ink * (i == 0 || i == 6 ? 0.5f : 1) : 0), a = (j == 0 ? mix(-0.03f, 1.05f, f) : f) * l, b = 0.16f * l * f * f; for (int q = 0; q < 5; q++) { float o = q / 2f - 1, e = b + 0.10f * w * o * o; int col = j == 0 ? INK : blend(f < 0.2f ? 0xFFA83F5C : f < 0.4f ? 0xFFD98C9D : f < 0.6f ? 0xFFF1CDD2 : 0xFFFFF4F0, 0xFFC08493, q == 2 ? 0.35f * (1 - f) : q > 2 ? 0.22f : 0); node(m, x + dx * a + sx * h * o + nx * e, y + dy * a + sy * h * o + ny * e, z + dz * a + sz * h * o + nz * e, .5f, .5f, col); } } m.net(SOFT, false, 5); }
        }

        // ---- Sakura Strike
        /** Strike: petals run together in the hand to one long petal, keen as a knife. It flies, and all that shows is a single thin line of ink drawn straight through the foe; then the line opens and lets its petals fall. */
        static void line(float s, float side) { float k = clamp(1 - s / 6); k *= k; gx = s; gy = -0.32f * k; gz = side * k; }
        static void strike(MagicMesh m, float t, float dur, float len) {
            float side = mine(m) ? 0.50f : 0.36f, head = mix(0.75f, 1.6f * t, smooth((t - 1) / 3)), far = Math.min(22.4f, len), gone = 1 - smooth((t - dur + 7) / 6);
            for (int i = 0; i < 26; i++) { float q = clamp(t / 2.4f - 0.3f * rnd(i, 11)), a = TAU * rnd(i, 12), r = 1.1f * (1 - ease(q)); if (q >= 1 || t > 3.4f) continue; petal(m, 0.75f + r * cos(a) * 0.6f, -0.3f + r * sin(a), side + r * 0.8f * sin(a + 1), -cos(a), -sin(a), 0.3f, 6 * q + i, 0.20f, 0.07f, false); }
            // the line, wet at first, dry and thin later
            float s1 = Math.min(head, far), dry = smooth((t - 9) / 13); if (t > 1.6f && dry < 1) { float s0 = 0.8f + 7 * ease((t - 12) / 14); for (int j = 0; j < 2; j++) { int n = 22; for (int i = 0; i < n; i++) { line(mix(s0, s1, i / (n - 1f)), side); X[i] = gx; Y[i] = gy + 0.02f * sin(3 * gx) + (j == 1 ? 0.05f : 0); Z[i] = gz; } if (j == 0) gust(m, n, 0.035f, mine(m) ? 0.13f : 0.11f, 6, 0, true, INK, 1.1f - 0.75f * dry); else { for (int i = 0; i < n; i++) { float w = 0.012f * (1 - dry) * smooth(i / 3f); point(m, X[i], Y[i], Z[i], w, 0xFFFFF6F2); } m.ribbon(SOFT, false, 0, 0.5f); } } }
            if (t < 15.5f && head < far + 0.6f) { line(head, side); float x = gx, y = gy, z = gz; line(head + 0.5f, side); float l = (mine(m) ? 1.3f : 1.9f) * over(clamp(t / 3)) * (1 - smooth((t - 13.5f) / 2)); blade(m, x - 0.8f, y - 0.30f, z, gx - x, gy - y + 0.20f, gz - z, 0.60f, l, 0.185f * l, 0.030f); }
            // what the line lets go
            for (int i = 0, k = m.some(44, 24); i < k; i++) { float s = 1.6f + (far - 1.9f) * (float) Math.pow(rnd(i, 21), 1.3f), at = s / 1.6f + 1 + 5 * rnd(i, 22), q = (t - at) / (9 + 8 * rnd(i, 23)); if (q <= 0) continue; line(s, side); float o = rnd(i, 24) - 0.5f, z = gz + o * 1.5f * smooth(q * 1.3f), x = s + 1.1f * ease(q); if (q >= 1) { fallen(m, x, z, i, 0.23f * gone); continue; } petal(m, x, mix(gy, G, q * (0.35f + 0.65f * q)) + 0.25f * sin(PI * q) * rnd(i, 25), z, 1 - q, -0.3f, o * 2, 5 * q + i, (0.18f + 0.12f * rnd(i, 26)) * smooth(q * 7), 0.09f, i % 3 == 0); }
            edges(m, t, dur, 14, 0.045f, 0);
        }
        /** What the strike does to the first body on its way. */
        static void struck(MagicMesh m, float t, float len) {
            // through the foe: a spray behind it, two cuts on it
            float hit = len / 1.6f; for (int i = 0; i < 24; i++) { float q = (t - hit) / (7 + 6 * rnd(i, 31)); if (q <= 0 || q >= 1) continue; float a = TAU * rnd(i, 32), r = 0.9f * rnd(i, 33) * ease(q); petal(m, len + 0.3f + 3.4f * ease(q) * (0.4f + 0.6f * rnd(i, 34)), r * sin(a) - 1.1f * q * q, r * cos(a), 1, 0.4f * sin(a), 0.4f * cos(a), t + i, 0.30f * (1 - q * q), 0.09f * (1 - q), true); }
            sliver(m, len, 0, 0, 0.6f, 1.5f, (t - hit) / 5); sliver(m, len, -0.1f, 0.05f, 2.4f, 0.7f, (t - hit - 2) / 5);
        }

        // ---- Razor Petal Stream
        /** Where stroke k is at f (0 hand .. 1 foe): each leaves another way and all come down on the foe like fingers of one hand. */
        static void finger(int k, float f, float len, float side) { float a = -0.35f + 1.047f * k + 0.55f * (rnd(k, 40) - 0.5f), r = (1.7f + 0.9f * rnd(k, 41)) * (float) Math.pow(Math.max(0, sin(PI * Math.min(1, f))), 0.8f) * (1 - 0.25f * f), h = (1 - f) * (1 - f) * (1 - f); gx = 0.7f + (len - 0.7f) * f; gy = Math.max(-1.2f, r * sin(a) * 1.05f - 0.25f * h - 0.15f * f); gz = r * cos(a) * 1.25f + side * h; }
        /** Stream: six strokes of a brush spring from the hand in six directions, a keen petal at the tip of each; they bend round and close on the foe from all sides. The six petals stick, then drop. */
        static void stream(MagicMesh m, float t, float dur, float len) {
            float side = mine(m) ? 0.45f : 0.32f, gone = 1 - smooth((t - dur + 7) / 6);
            for (int k = 0; k < 6; k++) { float go = (t - 0.35f * k) / (len / 1.5f), f = go < 1 ? clamp(go) * (0.75f + 0.25f * clamp(go)) : 1, on = len / 1.5f + 0.35f * k, dry = smooth((t - on) / 9); if (go <= 0.02f) continue;
                float f0 = Math.max(0, f - 0.62f) + 0.5f * dry * 0.62f; int n = 16; if (dry < 1) { for (int i = 0; i < n; i++) { finger(k, mix(f0, f, i / (n - 1f)), len, side); X[i] = gx; Y[i] = gy; Z[i] = gz; } gust(m, n, 0.03f, 0.17f, 2.2f, 0.1f * k, true, INK, 1.1f - 0.8f * dry); for (int i = 0; i < n; i++) { X[i] -= 0.15f; Y[i] -= 0.10f; } gust(m, n, 0.10f, 0.34f, 2.0f, 0.12f * t + 0.3f * k, false, k % 2 == 0 ? 0xFFFFEEEC : 0xFFEFC9CF, 1 - dry); }
                finger(k, f, len, side); float x = gx, y = gy, z = gz; finger(k, Math.max(0, f - 0.05f), len, side); float dx = x - gx, dy = y - gy, dz = z - gz, d = Math.max(1e-3f, len(dx, dy, dz)), drop = clamp((t - on - 9 - 0.8f * k) / 8), l = (1.05f + 0.35f * rnd(k, 42)) * over(clamp((t - 0.35f * k) / 3)) * gone; dx /= d; dy /= d; dz /= d;
                float sit = smooth((t - on) / 1.5f); dx *= 1 - 0.8f * sit; d = Math.max(1e-3f, len(dx, dy, dz)); dx /= d; dy /= d; dz /= d; y = mix(y, G + 0.05f, drop * drop); x += 0.5f * drop * (rnd(k, 43) - 0.7f); z += drop * (rnd(k, 44) - 0.5f) * 1.6f; if (drop > 0) { dy = mix(dy, 0, drop); dx = mix(dx, cos(k * 2), drop); dz = mix(dz, sin(k * 2), drop); }
                blade(m, x - dx * l * (0.75f + 0.05f * sit), y - dy * l * 0.75f * (1 - drop), z - dz * l * 0.75f, dx, dy, dz, 0.4f + k + 0.12f * sin(3 * t) * sit * (1 - smooth((t - on - 1) / 4)) + 1.2f * drop, l, 0.15f * l, 0.022f);
                if (met) sliver(m, len, -0.1f + 0.5f * (rnd(k, 45) - 0.5f), 0.4f * (rnd(k, 46) - 0.5f), 1.047f * k, 0.8f, (t - on) / 4);
                for (int i = 0; i < 13; i++) { float g = 0.12f + 0.85f * rnd(i + 20 * k, 47), at = 0.35f * k + g * len / 1.5f + 1, q = (t - at) / (9 + 8 * rnd(i + 20 * k, 48)); if (q <= 0) continue; finger(k, g, len, side); float o = rnd(i + 20 * k, 49) - 0.5f; if (q >= 1) { fallen(m, gx + 0.7f, gz + o, i, 0.21f * gone); continue; } petal(m, gx + 0.7f * q, mix(gy, G, q * q), gz + o * q, 1, -0.4f, o, 5 * q + i, 0.22f * smooth(q * 7), 0.08f, i % 3 == 0); }
            }
            settle(m, t, len / 1.5f + 1, dur, len + 0.2f, 0, 1.6f, 0.6f, 30, 51); edges(m, t, dur, 12, 0.05f, 0);
        }

        // ---- Petal Fan
        /** Fan: one sweep of the arm from his left to his right, and a surf of petals gets up along it, a dry stroke of ink under its crest. It rolls nine blocks out over the field, breaks, and leaves a carpet of petals. */
        static float surf(float a, float t) { return 1.0f + 8.0f * (float) Math.pow(clamp((t - 0.9f * (a + 1.2f)) / 11), 0.75f); }
        static void fan(MagicMesh m, float t, float dur) {
            float brk = smooth((t - 9) / 7), gone = 1 - smooth((t - dur + 9) / 8); boolean own = mine(m);
            // the carpet
            float lift = smooth((t - dur + 15) / 11); for (int c = 0; c < 2; c++) { for (int i = 0; i < 15; i++) for (int j = 0; j < 9; j++) { float x = 0.5f + 1.05f * j, z = 1.14f * (i - 7) + 0.4f * c, r = (float) Math.sqrt(x * x + z * z), a = (float) Math.atan2(z, x), k = smooth(surf(Math.max(-1.2f, Math.min(1.2f, a)), t) - r - 0.4f) * smooth((8.9f - r) / 1.2f) * smooth((r - 0.9f) / 0.9f) * smooth((1.32f - Math.abs(a)) / 0.22f); node(m, x + 0.38f * sin(1.4f * z + 2 * c), G - 0.004f * c, z + 0.38f * sin(1.6f * x + 3 * c), 0.5015f + 0.122f * ((c == 0 ? i : j) % 2), 0.2f * (c == 0 ? x : z), alpha(c == 0 ? 0xFFFFEEEC : 0xFFEFC9CF, k * (0.55f + 0.45f * rnd(i * 9 + j, 66 + c)) * (1 - lift))); } m.net(OWN, false, 9); }
            for (int i = 0, k = m.some(300, 110); i < k; i++) { float a = 2.44f * rnd(i, 61) - 1.22f, r = 1.7f + 7.0f * (float) Math.sqrt(rnd(i, 62)), at = (r - 1) / 8, q = t - 0.9f * (a + 1.2f) - 11 * at * at * (float) Math.sqrt(Math.sqrt(at)) - 1.5f; if (q <= 0) continue; float fly = smooth((t - dur + 16 - 6 * rnd(i, 63)) / 10), l = 0.26f * smooth(q / 3) * (1 - fly); if (i % 5 == 0 && fly > 0) { petal(m, r * cos(a) + 1.3f * fly, G + 0.7f * fly, r * sin(a), 1, 0.5f, 0, 6 * fly + i, 0.24f * (1 - fly), 0.08f, false); continue; } fallen(m, r * cos(a), r * sin(a), 7 * a + i, l); }
            if (brk < 1) for (int b = 0; b < 5; b++) { int n = 22; boolean ink = b == 0 || b == 3; float back = b == 0 ? 0 : b == 1 ? 0.75f : b == 2 ? 0.35f : b == 3 ? 0.10f : -0.05f, h = b == 0 ? -1.38f : b == 1 ? -1.1f : b == 2 ? -0.72f : b == 3 ? -0.36f : -0.10f, wide = ink ? 0.22f : b == 4 ? 0.42f : 0.60f; for (int i = 0; i < n; i++) { float f = i / (n - 1f), a = mix(-1.2f, Math.min(1.2f, -1.2f + t * 0.95f), f), r = surf(a, t), up = (float) Math.pow(Math.max(0, sin(PI * clamp((r - 1) / 8.8f))), 0.55f) * (0.82f + 0.18f * sin(5 * a + b)) * (1 - brk * brk); r += -back + 0.18f * sin(6 * a + 2 * b) + 1.1f * brk * (b > 1 ? 1 : 0); X[i] = r * cos(a); Z[i] = r * sin(a); Y[i] = mix(-1.32f, h + 0.12f * sin(9 * a + 0.5f * t + b), up); } gust(m, n, ink ? 0.10f : wide * 0.7f, wide, ink ? 3 : 7, ink ? 0 : 0.05f * t + 0.3f * b, ink, ink ? INK : b == 1 ? 0xFFDDB4BB : b == 2 ? 0xFFF8DCDE : 0xFFFFEEEC, (b == 0 ? 1.1f - 1.8f * brk : ink ? 1.1f - brk * 0.9f : 1 - brk)); }
            // the spray over the crest
            for (int i = 0, k = m.some(190, 70); i < k; i++) { float a = 2.4f * rnd(i, 71) - 1.2f, r = surf(a, t), g = clamp((r - 1) / 8), f = (0.12f * t + rnd(i, 72)) % 1, l = (0.20f + 0.22f * rnd(i, 73) * rnd(i, 74)) * smooth(g * 6) * sin(PI * f) * (1 - brk * brk); if (t < 0.9f * (a + 1.2f) + 0.5f) continue; r += 0.9f * f - 0.6f + 1.5f * brk * f; petal(m, r * cos(a), Math.max(-1.4f, -1.25f + 1.45f * sin(PI * f) * (0.4f + 0.6f * rnd(i, 75)) * sin(PI * Math.min(1, g * 1.05f))), r * sin(a), cos(a), 0.9f * cos(PI * f), sin(a), 0.6f * t + i, l * 1.2f, l * 0.40f, i % 3 == 0); }
            // the arm's own stroke in the air
            float q = t / 7; if (q < 1.6f) { int n = 14; float a0 = mix(-1.2f, 1.2f, ease(clamp(q * 1.2f - 0.35f))), a1 = mix(-1.2f, 1.2f, ease(clamp(q * 1.5f))); for (int i = 0; i < n; i++) { float a = mix(a0, a1, i / (n - 1f)); X[i] = 1.55f * cos(a); Y[i] = -0.35f - 0.10f * sin(a) - (own ? 0.35f : 0); Z[i] = 1.55f * sin(a); } gust(m, n, 0.04f, 0.15f, 1.2f, 0, true, INK, 1.1f - 0.7f * smooth((q - 0.8f) / 0.8f)); }
            edges(m, t, dur, 16, 0.06f, 0);
        }

        // ---- Blossom Snare
        /** One petal of the bud at the foe: k its number, o how far it is open. It is broad, veined, dark rose at the foot and nearly white at the top; it wraps over the next one. */
        static void sheath(MagicMesh m, float cx, int k, int ring, float grow, float o, float squeeze, float fall) {
            float phi = TAU * (k + 0.5f * ring) / 5 + 0.3f, high = (ring == 0 ? 2.55f : 2.42f) * grow * (1 - 0.10f * squeeze), swirl = ring == 0 ? 0.55f : 0.35f; if (grow < 0.05f || fall >= 1) return; float lx = cx - eye(m, 0), lz = -eye(m, 2), sun = 0;
            for (int i = 0; i < 9; i++) { float v = i / 8f, body = (0.12f + 2.15f * (float) Math.pow(v, 0.9f) * (float) Math.pow(1 - v, 0.58f)) * (1 - 0.13f * squeeze) * (ring == 0 ? 1.07f : 0.98f), out = o * (0.35f * v + 1.55f * v * v), y = G + 0.10f + high * (v - 0.84f * o * v * v), r = body * (1 - 0.35f * o * v) + out, w = (float) Math.pow(sin(PI * Math.min(1, 0.10f + 0.90f * v * (v > 0.8f ? 1 : 1))), 0.7f) * 0.84f; if (i == 8) w = 0.40f; for (int q = 0; q < 7; q++) { float u = q / 3f - 1, a = phi + swirl * v * (1 - o) + u * w * (1 - 0.45f * o), rr = r + 0.07f * u + 0.10f * o * u * u * v - (i > 6 ? 0.35f * o * (i == 8 ? (q == 3 ? 1.5f : 0.35f * u * u) : 0.25f * u * u) : 0), yy = mix(y - (i == 8 ? (q == 3 ? 0.20f : 0.10f * u * u) * (1 - o) : 0), G + 0.03f + 0.02f * k, fall * fall), edge = Math.abs(u);
                    float light = 0.5f + 0.5f * cos(a - 2.2f), pale = smooth((v - 0.02f) / 0.50f); int col = blend(blend(0xFF9E3A56, 0xFFF9E4E3, pale), 0xFFB07C8C, 0.42f * (1 - light) * (0.4f + 0.6f * pale)); if (q % 2 == 1) col = blend(col, 0xFFC27488, 0.34f * (1 - v)); if (q == 6) col = blend(col, 0xFF7E4456, 0.45f); if (q == 0) col = blend(col, 0xFFFFFAF6, 0.55f); if (i == 8) col = blend(col, 0xFFD890A0, 0.35f); node(m, cx + cos(a) * rr + 0.9f * fall * cos(phi), yy, sin(a) * rr + 0.9f * fall * sin(phi), .5f, .5f, alpha(col, 1 - smooth((fall - 0.8f) * 5))); } } m.net(SOFT, false, 7);
        }
        /** Snare: petals run over the ground to the foe and round its feet; five broad petals rise there and wrap it up in a bud, taller than itself. Every half second the bud draws tighter and the petals inside cut. At the end it opens wide and falls apart, petal by petal. */
        static float OPENS = 80;
        /** The two runners from the caster to the foe. */
        static void runners(MagicMesh m, float t, float dur, float len) {
            boolean own = mine(m);
            // to the foe, along the ground
            float run = ease(t / 5), hold = 1 - smooth((t - dur + 9) / 8); for (int s = -1; s < 2; s += 2) for (int j = 0; j < 2; j++) { int n = 16; for (int i = 0; i < n; i++) { float f = i / (n - 1f) * run, b = sin(PI * f); X[i] = mix(own ? 0.9f : 0.5f, len - 0.35f, f); Z[i] = s * (mix(own ? 0.95f : 0.45f, 0.25f, f) + (0.55f + 0.3f * j) * b + 0.10f * sin(9 * f - 0.3f * t)); Y[i] = mix(-0.62f, -1.33f, smooth(f * 3)); } gust(m, n, j == 0 ? 0.10f : 0.035f, j == 0 ? 0.34f : 0.10f, j == 0 ? 3.6f : 2, j == 0 ? 0.09f * t : 0, j == 1, j == 1 ? INK : s > 0 ? 0xFFFFEEEC : 0xFFEFC9CF, hold); }
        }
        static void snare(MagicMesh m, float t, float dur, float len) {
            float gone = 1 - smooth((t - dur + 7) / 6), beat = t > 9 && t < OPENS ? (t % 10) / 10 : 1, squeeze = beat < 1 ? smooth(beat * 7) * (1 - smooth((beat - 0.15f) / 0.6f)) : 0, grow = over(clamp((t - 3.5f) / 6)), o = ease((t - OPENS) / 9); boolean own = mine(m);
            // round its feet: a turn and a half of the brush
            float ring = ease((t - 4) / 6), dry = smooth((t - OPENS - 2) / 12); if (ring > 0 && dry < 1) { int k = 34; for (int i = 0; i < k; i++) { float f = i / (k - 1f) * ring, a = PI + 8.2f * f, r = 1.55f - 0.55f * f + 0.05f * sin(5 * a), h = (0.20f - 0.11f * f) * smooth(f * 12 + 0.4f); for (int c = 0; c < 2; c++) node(m, len + cos(a) * (r + h * (2 * c - 1)), G - 0.01f, sin(a) * (r + h * (2 * c - 1)), 0.6265f + 0.122f * c, 0.75f * f, alpha(SHADE, clamp(1.05f - 0.7f * smooth((f - 0.75f) / 0.25f) - dry))); } m.net(OWN, false, 2); }
            // the bud, the petals behind it first
            for (int side = 0; side < 2; side++) for (int r = 1; r >= 0; r--) for (int k = 0; k < 5; k++) { int ring2 = side == 0 ? 1 - r : r; float phi = TAU * (k + 0.5f * ring2) / 5 + 0.3f; boolean near = cos(phi) * (eye(m, 0) - len) + sin(phi) * eye(m, 2) > 0; if (near != (side == 1)) continue; float f = clamp((t - OPENS - (ring2 == 1 ? 3 : 11) - 1.1f * (k * 2 % 5)) / 9); sheath(m, len, k, ring2, clamp(grow - 0.05f * ring2) * (t < OPENS ? 1 : 1), o, squeeze, f); }
            // its threads, seen when it opens
            float th = smooth((t - OPENS - 3) / 5) * (1 - smooth((t - OPENS - 16) / 8)); if (th > 0.05f) for (int i = 0; i < 16; i++) { float a = TAU * i / 16 + 0.4f * rnd(i, 88), l = (0.75f + 0.45f * rnd(i, 89)) * th, x = len + 0.18f * cos(a), z = 0.18f * sin(a), x1 = len + (0.35f + 0.5f * l) * cos(a), z1 = (0.35f + 0.5f * l) * sin(a), y1 = G + 0.25f + l; point(m, x, G + 0.1f, z, 0.018f, 0xFF8E2F4A); point(m, (x + x1) / 2 - 0.05f * cos(a), G + 0.25f + 0.6f * l, (z + z1) / 2 - 0.05f * sin(a), 0.014f, 0xFFD98C9D); point(m, x1, y1, z1, 0.012f, 0xFFF3D3D8); m.ribbon(SOFT, false, 0, 0.5f); point(m, x1, y1 - 0.04f, z1, 0.045f, 0xFFF3D9C4); point(m, x1, y1 + 0.05f, z1, 0.045f, 0xFFE6B98E); m.ribbon(SOFT, false, 0, 0.5f); }
            // dark sepals at its foot
            float sep = over(clamp((t - 5) / 5)) * (1 - dry); for (int k = 0; k < 6; k++) { float a = TAU * k / 6 + 0.5f; if (sep > 0.05f) { node(m, len + 0.15f * cos(a - 0.7f), G, 0.15f * sin(a - 0.7f), .5f, .5f, INK); node(m, len + 0.15f * cos(a + 0.7f), G, 0.15f * sin(a + 0.7f), .5f, .5f, 0xFF3A2430); node(m, len + (0.62f + 0.3f * o) * cos(a - 0.22f), G + 0.42f * sep, (0.62f + 0.3f * o) * sin(a - 0.22f), .5f, .5f, 0xFF2A1A20); node(m, len + (0.62f + 0.3f * o) * cos(a + 0.22f), G + 0.42f * sep, (0.62f + 0.3f * o) * sin(a + 0.22f), .5f, .5f, 0xFF573642); node(m, len + (0.78f + 0.4f * o) * cos(a), G + 0.78f * sep, (0.78f + 0.4f * o) * sin(a), .5f, .5f, INK); node(m, len + (0.78f + 0.4f * o) * cos(a), G + 0.78f * sep, (0.78f + 0.4f * o) * sin(a), .5f, .5f, INK); m.net(SOFT, false, 2); } }
            // what bursts from the seams with every draw
            if (t > 9 && t < OPENS + 8) { int b = (int) (t / 10); for (int i = 0; i < 22; i++) { float q = (t % 10) / (6 + 4 * rnd(i, 81)); if (q >= 1) continue; float a = TAU * rnd(i + 30 * b, 82), r = 0.75f + 1.1f * ease(q) * (0.5f + 0.5f * rnd(i, 83)), y = -1.0f + 2.0f * rnd(i + 30 * b, 84) - 0.9f * q * q; petal(m, len + r * cos(a), Math.max(G, y), r * sin(a), cos(a), 0.4f - q, sin(a), t + i, 0.27f * (1 - q * q), 0.08f, true); } if (t < OPENS) sliver(m, len - 0.75f, -0.15f + 0.6f * (rnd(b, 85) - 0.5f), 0.3f * (rnd(b, 86) - 0.5f), PI * rnd(b, 87), 0.9f, (t % 10) / 4); }
            settle(m, t, 10, dur, len, 0, 2.0f, 0.4f, 34, 91); settle(m, t, OPENS + 5, dur, len, 0, 2.6f, 1.1f, 50, 96); edges(m, t, dur, 8, 0.03f, 0);
        }

        // ---- Petal Veil
        /** One hanging twig of the veil at f (0 crown .. 1 tip): each leaves in its own bow, bends round, and hangs as long as it likes. */
        static void hang(int k, float f, float t, float open) { float g = Math.min(1, f / 0.52f), low = f < 0.36f ? 0 : (f - 0.36f) / 0.64f, R = 2.7f + 1.75f * rnd(k, 102), bow = (rnd(k, 109) - 0.5f) * 1.5f, a = TAU * (k + 0.8f * rnd(k, 101)) / 22 + bow * (float) Math.pow(f, 1.3f) + 0.10f * sin(5 * f + 2.3f * k), r = 0.10f + (R - 0.10f) * open * (float) Math.pow(g, 0.8f + 0.6f * rnd(k, 106)) + 0.16f * g * sin(6 * f + 1.9f * k), sway = 0.30f * low * low * sin(0.11f * t + 0.8f * k) + 0.10f * low * sin(0.23f * t + 2 * k); a += sway * 0.35f; r += sway; gx = r * cos(a); gz = r * sin(a); gy = 1.50f + (0.70f + 0.95f * rnd(k, 100)) * sin(PI * 0.66f * g) + 0.14f * g * sin(7 * f + 1.7f * k) - (float) Math.pow(low, 1.25f) * (0.9f + 2.4f * rnd(k, 103) + longer) * open; }
        private static float longer;
        /** Where the veil has no twig. */
        private static boolean bald(int k) { return k == 4 || k == 11 || k == 12 || k == 17; }
        static final float VEILED = 12; static float LIFTED = 104;
        /** Veil: a weeping cherry without a trunk. Thin black twigs spring up over him and hang down all round, hung with petals; petals close over him, and when they fall he is not there any more. At the end the twigs let go of everything at once. */
        /** The beginning is quick: d ticks ahead at once, back in step again by the twenty-sixth. */
        static float soon(float t, float d) { return t + d * clamp(t / 1.5f) * (1 - smooth((t - 8) / 18)); }
        static void veil(MagicMesh m, float t, float dur) { t = soon(t, 4);
            float open = ease((t - 1) / 11), let = clamp((t - LIFTED) / 12), gone = 1 - smooth((t - dur + 7) / 6); boolean own = mine(m);
            // the false images leave it one after the other; the far half of the bank, then the twigs
            float bank = ease((t - 3) / 8) * (1 - smooth((t - LIFTED - 2) / 14)); Illusion.bank(m, t, bank, false, own); for (int k = 0; k < 3; k++) Illusion.decoy(m, k == 0 ? -0.52f : k == 1 ? 0.34f : -0.98f, t - 24 - 22 * k, 60 + 7 * k);
            longer = own ? 1.5f : 0; for (int pass = 0; pass < 2; pass++) for (int k = 0; k < 22; k++) { hang(k, 0.55f, t, 1); boolean near = gx * eye(m, 0) + gz * eye(m, 2) > 0; if (bald(k) || !own && near != (pass == 1) || own && (pass == 0 || gx > 0 && Math.abs(gz) < 0.42f * gx)) continue; float grow = clamp(open * 1.3f - 0.3f * rnd(k, 104)); if (grow < 0.05f) continue;
                int n = 13; if (let < 0.58f) { for (int i = 0; i < n; i++) { float f = i / (n - 1f); hang(k, f * grow, t, open); point(m, gx, gy - 2.5f * let * let, gz, (0.012f + 0.085f * (float) Math.pow(1 - f, 2.2f)) * (1 - smooth(let * 1.7f)), blend(0xFF1E1513, 0xFF4A3330, f)); } m.ribbon(SOFT, false, 0, 0.5f); }
                // the blossom on it: thick over the crown, thinner to the tip
                if (let < 0.9f) for (int j = 0; j < 3; j++) { int c = j == 2 ? 8 : 6; for (int i = 0; i < c; i++) { float f = i / (c - 1f), w = j == 2 ? mix(0.34f, 1, f) : mix(0.02f + 0.10f * j, 0.62f + 0.08f * j, f); hang(k, w * grow, t, open); X[i] = gx; Y[i] = gy + (j == 0 ? 0.13f : j == 1 ? -0.05f : 0) - 3 * let * let; Z[i] = gz; } gust(m, c, j == 2 ? 0.30f : 0.36f, j == 2 ? 0.20f : 0.42f, j == 2 ? 2.0f : 1.6f, 0.37f * k + 0.5f * j + 0.012f * t, false, (k + j) % 3 == 0 ? 0xFFDFAFB9 : (k + j) % 3 == 1 ? 0xFFF8DCDE : 0xFFFFEEEC, clamp(3 * grow - 0.3f) * (1 - let * let)); }
                for (int j = 0; j <= k % 2; j++) { hang(k, (0.10f + 0.34f * j + 0.22f * rnd(k, 105 + j)) * grow, t, open); blossom(m, gx, gy + 0.10f, gz, 0.20f + 0.10f * rnd(k, 107 + j), clamp((t - 8 - 5 * rnd(k, 108 + j)) / 4) * (1 - smooth(let * 3)), k + 30 * j); } }
            for (int j = 0; j < 4 && let < 0.9f && !own; j++) { float a = 1.57f * j; blossom(m, 0.22f * cos(a), 1.62f + 0.16f * sin(2.3f * j) - 3 * let * let, 0.22f * sin(a), 0.22f, clamp((t - 3 - 0.5f * j) / 4) * (1 - smooth(let * 3)), 90 + j); }
            Illusion.bank(m, t, bank, true, own);
            // over him, and off him
            for (int i = 0, c = m.some(66, 30); i < c; i++) { float in = clamp((t - 2 - 4 * rnd(i, 111)) / 6), off = clamp((t - VEILED - 1 - 5 * rnd(i, 112)) / (9 + 5 * rnd(i, 113))); if (in <= 0 || i % 3 > 0) continue; float a = own ? (i % 2 == 0 ? 1 : -1) * (0.5f + 1.2f * rnd(i, 114)) : TAU * rnd(i, 114) + 3.0f * (1 - in), r = mix(3.0f, 0.30f + (own ? 1.5f : 0), ease(in)) + 0.8f * off * rnd(i, 115), y = mix(1.5f, -1.35f + 1.85f * rnd(i, 116), ease(in)); if (off > 0) y = mix(y, G, off * off); if (off >= 1) { fallen(m, r * cos(a), r * sin(a), i, 0.22f * gone); continue; } petal(m, r * cos(a), y, r * sin(a), sin(a) * (1 - off), -0.8f, -cos(a) * (1 - off), 0.2f * t + i, (own ? 0.20f : 0.30f) * smooth(in * 4), own ? 0.08f : 0.12f, i % 3 == 0); }
            // always a few on their way down, and a ring of them on the ground
            for (int i = 0, c = m.some(44, 22); i < c; i++) { float per = 26 + 18 * rnd(i, 121), f = (t / per + rnd(i, 122)) % 1, a = TAU * rnd(i, 123), r = 2.6f + 1.9f * rnd(i, 124); if (t < 8 + 10 * rnd(i, 125) || t > LIFTED + 6) continue; if (own && Math.abs(a > PI ? a - TAU : a) < 0.4f) continue; Illusion.leaf(m, r * cos(a) + 0.2f * sin(9 * f + i), mix(2.0f, G, f), r * sin(a) + 0.2f * cos(8 * f + i), sin(5 * f + i), -0.5f, cos(5 * f + i), 7 * f + i, 0.20f * smooth(f * 8) * smooth((1 - f) * 12), i); }
            for (int i = 0; i < 34; i++) { float a = TAU * rnd(i, 131), r = 2.6f + 2.0f * rnd(i, 132); fallen(m, r * cos(a), r * sin(a), 5 * a, 0.22f * smooth((t - 14 - 0.8f * i) / 4) * gone); }
            for (int i = 0, c = m.some(34, 18); i < c; i++) { float q = (t - LIFTED - 5 * rnd(i, 141)) / (9 + 7 * rnd(i, 142)); if (q <= 0) continue; hang((i * 7) % 22, 0.35f + 0.6f * rnd(i, 143), LIFTED, 1); if (q >= 1) { fallen(m, gx, gz, i, 0.22f * gone); continue; } Illusion.leaf(m, gx + 0.25f * sin(6 * q + i), mix(gy, G, q * (0.4f + 0.6f * q)), gz + 0.25f * cos(6 * q + i), sin(5 * q + i), -0.5f, cos(5 * q + i), 6 * q + i, 0.22f, i); }
        }

        // ---- Beautifying Bloom
        static float wide = 8;
        private static float mx, mz, ma;
        /** Where the thing at x, y, z is seen in still water at the ground; ma = how much of it, nothing beyond the edge of the pool. */
        static void mirror(MagicMesh m, float x, float y, float z, float pool, float t) { float h = eye(m, 1) - G, k = h / (h + Math.max(0, y - G)); mx = eye(m, 0) + (x - eye(m, 0)) * k; mz = eye(m, 2) + (z - eye(m, 2)) * k; float r = (float) Math.sqrt(mx * mx + mz * mz), w = 0.045f * sin(2.6f * r - 0.35f * t) + 0.055f * sin(7.5f * r - 0.5f * t) * smooth((7.2f - r) / 2); mx += w * 0.3f; mz += w; ma = smooth((pool - 0.02f - r) / 0.2f); }
        /** A band through the first n points of X, Y, Z as the water shows it. */
        static void seen(MagicMesh m, int n, float w0, float w1, float pool, float t, boolean petals, int c0, int c1, float a, float rep, float run) {
            for (int i = 0; i < n; i++) { int p = Math.max(0, i - 1), q = Math.min(n - 1, i + 1); float f = i / (n - 1f), ax = X[q] - X[p], ay = Y[q] - Y[p], az = Z[q] - Z[p], ex = eye(m, 0) - X[i], ey = -eye(m, 1) + 2 * G - Y[i], ez = eye(m, 2) - Z[i], x = ay * ez - az * ey, y = az * ex - ax * ez, z = ax * ey - ay * ex, h = mix(w0, w1, f) / Math.max(1e-4f, len(x, y, z)); int k = petals ? 2 : 3; for (int c = 0; c < k; c++) { float o = petals ? 2 * c - 1 : c - 1; mirror(m, X[i] + x * h * o, Y[i] + y * h * o, Z[i] + z * h * o, pool, t); node(m, mx, G + 0.012f, mz, petals ? 0.005f + 0.49f * c : .5f, petals ? rep * f - run : .5f, alpha(c == 1 && !petals ? c1 : c0, a * ma * (petals ? smooth(f * 4 + 0.2f) * smooth((1 - f) * 4 + 0.2f) : 1))); } } m.net(petals ? OWN : SOFT, false, petals ? 2 : 3);
        }
        /** Bloom: the ground round him turns to still dark water, and in the water stands a cherry tree in full flower that is not there above it. Petals fall out of the empty air, meet their own picture in rings, and settle on him and his friends. */
        static void bloom(MagicMesh m, float t, float dur, float len) {
            float pool = wide * ease((t - 1) / 9), out = smooth((t - dur + 16) / 13), full = smooth((t - 6) / 8) * (1 - smooth((t - dur + 22) / 9)); boolean own = mine(m);
            // the water: the sky lies in it, blue at the rim; only under the tree it is dark
            float tx = 7.0f, tz = 3.3f, tall = own ? 2.05f : 5.6f; mirror(m, tx, G + 0.8f * tall, tz, 99, 0); float kx = mx, kz = mz;
            if (out < 1) { for (int i = 0; i < 44; i++) for (int j = 0; j < 10; j++) { float a = TAU * i / 43, f = j / 9f, r = pool * (1.06f * f + 0.03f * sin(3 * a + 1) * f), x = r * cos(a), z = r * sin(a), d = len(x - eye(m, 0), eye(m, 1) - G, z - eye(m, 2)), g = (float) Math.pow(1 - clamp((eye(m, 1) - G) / Math.max(0.1f, d)), 2), u = clamp(((x - kx) * (tx - kx) + (z - kz) * (tz - kz)) / Math.max(0.1f, (tx - kx) * (tx - kx) + (tz - kz) * (tz - kz))), e = len(x - mix(kx, tx, u), 0, z - mix(kz, tz, u)); int c = blend(blend(0xFF55779F, 0xFFB4D2EA, clamp(0.55f * g + 0.6f * f * f)), 0xFF24344C, 0.62f * full * (1 - smooth(e / (own ? 1.7f : 2.6f)))); node(m, x, G, z, .5f, .5f, alpha(c, 0.88f * (1 - out) * (1 - smooth((f - 0.80f) / 0.20f)))); } m.net(SOFT, false, 10); }
            // the tree in it, head down: it starts at the far shore and its crown comes towards you
            if (full > 0.02f) { int n = 13; for (int pass = 0; pass < 2; pass++) { for (int i = 0; i < n; i++) { float f = i / (n - 1f); X[i] = tx; Y[i] = G + 0.60f * tall * f; Z[i] = tz + tall * (0.07f * sin(4.6f * f) + 0.012f * sin(17 * f)); } if (pass == 0) { seen(m, n, 0.085f * tall, 0.030f * tall, 99, t, false, 0xFF120D10, 0xFF4A3634, full, 0, 0);
                    for (int k = 0; k < 4; k++) { float s = k < 2 ? -1 : 1; for (int i = 0; i < 4; i++) { float f = i / 3f; X[i] = tx; Y[i] = G + 0.10f * tall * (1 - f) * (1 - f); Z[i] = tz + s * tall * (0.05f + (0.07f + 0.05f * (k % 2)) * f); } seen(m, 4, 0.030f * tall, 0.006f * tall, 99, t, false, 0xFF120D10, 0xFF2E2222, full, 0, 0); } }
                // boughs from the fork; the second time over the blossom, thin, so that one sees them through it
                for (int k = 0; k < 7; k++) { float a = -1.25f + 2.5f * k / 6 + 0.2f * (rnd(k, 201) - 0.5f), l = tall * (0.36f + 0.10f * rnd(k, 202)), y0 = G + tall * (0.34f + 0.06f * (k * 3 % 7) / 2), z0 = tz + tall * 0.06f; if (pass == 1 && k % 2 == 0) continue; crook(6, tx, y0, z0, tx, y0 + l * cos(a) * 0.95f, z0 + l * sin(a) * 1.25f, 0.10f * tall, 210 + k); for (int i = 0; i < 6; i++) X[i] = tx; seen(m, 6, (pass == 0 ? 0.034f : 0.016f) * tall, 0.006f * tall, 99, t, false, 0xFF120D10, 0xFF3A2A2A, full * (pass == 0 ? 1 : 0.8f), 0, 0); }
                // the crown: tufts, each shaded below and pale above, with water between them
                if (pass == 0) for (int k = 0; k < 13; k++) { float a = k < 8 ? -1.45f + 2.9f * k / 7 : -0.9f + 1.8f * (k - 8) / 4, q = k < 8 ? 1 : 0.42f, y = G + tall * (0.60f + 0.36f * q * cos(a) + 0.03f * (rnd(k, 221) - 0.5f)), z = tz + tall * (0.04f + 0.47f * q * sin(a)), w = tall * (0.135f + 0.05f * rnd(k, 222)), h = tall * (0.075f + 0.025f * rnd(k, 223)); for (int i = 0; i < 13; i++) for (int j = 0; j < 3; j++) { float b = TAU * i / 12, r = j == 0 ? 0 : j == 1 ? 0.72f : 1 + 0.16f * sin(5 * b + k) + 0.08f * sin(9 * b); mirror(m, tx, y + h * r * sin(b), z + w * r * cos(b), 99, t); node(m, mx, G + 0.013f, mz, .5f, .5f, alpha(blend(0xFFB97488, 0xFFF9E3E4, clamp(0.5f + 0.55f * r * sin(b) + 0.15f * (rnd(k, 224) - 0.5f))), full * (j == 2 ? 0 : 0.95f))); } m.net(SOFT, false, 3); } }
                for (int k = 0; k < 30; k++) { float a = -1.6f + 3.2f * rnd(k, 231), q = (float) Math.sqrt(rnd(k, 232)) * 1.10f, y = G + tall * (0.60f + 0.31f * q * cos(a)), z = tz + tall * (0.04f + 0.50f * q * sin(a)), w = tall * (0.10f + 0.07f * rnd(k, 233)); for (int i = 0; i < 5; i++) { float f = i / 2f - 1; X[i] = tx; Y[i] = y - 0.25f * w * f * f; Z[i] = z + w * f; } seen(m, 5, 0.045f * tall, 0.045f * tall, 99, t, true, k % 4 == 0 ? 0xFFD79FAC : k % 4 == 1 ? 0xFFF2CFD4 : 0xFFFFF4F0, 0, full, own ? 0.8f : 1.3f, 0.3f * k); } }
            // ripples that run over the picture and cut it, and the soft edge of the water
            for (int k = 0; k < 6; k++) { float q = ((t - 6) / 34 + k / 6f) % 1, r = 1.2f + 6.4f * q, a0 = k * 2.4f, wide = 0.6f + 0.5f * rnd(k, 241), l = smooth(q * 6) * smooth((1 - q) * 5) * (1 - out) * smooth((t - 6) / 6); if (l < 0.03f) continue; for (int i = 0; i < 12; i++) { float f = i / 11f, a = a0 + wide * (2 * f - 1), w = 0.045f * sin(PI * f) * (0.7f + 0.6f * q), rr = r + 0.10f * sin(5 * a + k); for (int c = 0; c < 2; c++) node(m, cos(a) * (rr + w * (2 * c - 1)), G + 0.018f, sin(a) * (rr + w * (2 * c - 1)), .5f, .5f, alpha(k % 3 == 0 ? 0xFF3C587C : 0xFFE6F1F8, 0.75f * l)); } m.net(SOFT, false, 2); }
            // petals out of the empty air; where one meets the water, a ring
            for (int i = 0, c = m.some(120, 45); i < c; i++) { float a = TAU * rnd(i, 231), r = 1.3f + 6.3f * (float) Math.sqrt(rnd(i, 232)), at = 6 + 30 * rnd(i, 233), q = (t - at) / (13 + 7 * rnd(i, 234)), x = r * cos(a), z = r * sin(a); if (own && x > 0 && Math.abs(z) < 0.32f * x) z = (z < 0 ? -1 : 1) * (0.32f * x + 0.3f * rnd(i, 235)); if (q <= 0) continue; if (q < 1) { petal(m, x + 0.3f * sin(5 * q + i), mix(1.7f + 1.0f * rnd(i, 236), G + 0.02f, q), z + 0.3f * cos(5 * q + i) * (1 - q), sin(5 * q + i), -0.4f, cos(5 * q + i), 6 * q + i, 0.26f * smooth(q * 5), 0.10f, true); continue; }
                float w = (t - at) - (13 + 7 * rnd(i, 234)), k = w / 10; fallen(m, x + 0.02f * w, z, i + 0.03f * w, 0.24f * (1 - out)); if (k < 1 && i < 60) { float rr = 0.12f + 0.95f * ease(k), th = 0.07f * (1 - k); for (int j = 0; j < 13; j++) { float b = TAU * j / 12; node(m, x + cos(b) * rr, G + 0.02f, z + sin(b) * rr, .5f, .5f, alpha(0xFFE9EDF4, 0.75f * (1 - k))); node(m, x + cos(b) * (rr + th), G + 0.02f, z + sin(b) * (rr + th), .5f, .5f, alpha(0xFFE9EDF4, 0.75f * (1 - k))); } m.net(SOFT, false, 2); } }
            edges(m, t, dur, 12, 0.02f, 0);
        }

        /** On everyone the Bloom heals: petals settle and melt, and a likeness of petals rises. */
        static void healed(MagicMesh m, float t, float dur) {
            // and what settles on the two of them
            float cx = 0; int p = 0; for (int i = 0; i < 40; i++) { float q = clamp((t - 8 - 22 * rnd(i, 241)) / 12), a = TAU * rnd(i, 242) + 2.0f * (1 - q), h = rnd(i, 243), end = -1.2f + 1.75f * h, r = mix(1.5f, 0.30f, ease(q)), melt = smooth((t - 8 - 22 * rnd(i, 241) - 15) / 8); if (q <= 0 || melt >= 1) continue; petal(m, cx + r * cos(a), mix(1.9f, end, ease(q)), r * sin(a), 0.3f * sin(a), -1, -0.3f * cos(a), 4 * (1 - q) + a, 0.27f * smooth(q * 5) * (1 - melt), 0.11f * (1 - melt), i % 2 == 0); } blossom(m, cx - 0.05f, 0.62f, p == 0 ? -0.22f : 0.22f, 0.20f, over(clamp((t - 18) / 7)) * (1 - smooth((t - dur + 9) / 7)), 7 + p);
            float up = 1.9f * smooth((t - 18) / 34), form = smooth((t - 14) / 9) * (1 - smooth((t - 38) / 12)); if (form > 0.05f) Illusion.shape(m, 0, up, 0, 0, form, t, 30);
        }
    }

    static final class More {
        private static final float TAU = 6.2832f, PI = 3.1416f, G = -1.45f;
        private static final int PALE = 0xFFFFEEEC, SOFTROSE = 0xFFF8DCDE, DUSK = 0xFFDDB4BB;

        private static int hue(int k) { return k % 3 == 0 ? DUSK : k % 3 == 1 ? SOFTROSE : PALE; }

        // ---- Everlasting Sakura Grove
        /** Grove: the four trees are real ones (the server plants them). They take turns: one shakes itself, and its petals go right through the grove to the tree across from it. At the end all four let go together. */
        static float broad = 10;
        private static float px, pz;
        static void place(int k, float len) { px = len + 0.8f * broad * cos(k * PI / 2 + 0.6f); pz = 0.8f * broad * sin(k * PI / 2 + 0.6f); }
        static void grove(MagicMesh m, float t, float dur, float len) {
            float end = dur - 30, let = clamp((t - end) / 9), gone = 1 - smooth((t - dur + 7) / 6);
            // the shaking tree sends its petals to the other side
            for (int back = 0; back < 2; back++) { int beat = (int) (t / 20) - back; float s = 20 * beat, q = (t - s) / 17; if (beat < 1 || q <= 0 || q >= 1.25f || s >= end) continue; int k = beat % 4; place(k, len); float ax = px, az = pz; place((k + 2) % 4, len); float bx = px, bz = pz, head = ease(q * 1.5f), tail = smooth((q - 0.35f) / 0.9f);
                for (int b = 0; b < 5; b++) { int n = 16; boolean ink = b == 4; float off = (b - 1.5f) * 0.9f; for (int i = 0; i < n; i++) { float f = mix(tail, head, i / (n - 1f)), side = off * sin(PI * f) + 0.5f * sin(5 * f + b); X[i] = mix(ax, bx, f) - (bz - az) / 16 * side; Z[i] = mix(az, bz, f) + (bx - ax) / 16 * side; Y[i] = Math.max(-1.25f, mix(2.4f, -0.75f, smooth(f * 2.2f)) + 0.5f * smooth((f - 0.7f) * 3) + 0.35f * sin(6 * f + 2 * b)); } gust(m, n, ink ? 0.06f : 0.4f, ink ? 0.22f : 0.85f, ink ? 2.5f : 5, ink ? 0 : 0.05f * t, ink, ink ? INK : hue(b), (ink ? 1.1f : 1) * (1 - smooth((q - 0.85f) / 0.35f))); }
                for (int i = 0, c = m.some(70, 26); i < c; i++) { float g = q * 1.5f - 0.5f * rnd(i, 461); if (g <= 0) continue; float f = Math.min(1, ease(g)), side = 4.4f * (rnd(i, 462) - 0.5f) * sin(PI * Math.min(1, f + 0.15f)), y = mix(2.6f, -1.1f + 1.6f * rnd(i, 463), smooth(f * 2)); if (g > 1) y = mix(y, G, clamp((g - 1) * 3)); petal(m, mix(ax, bx, f) - (bz - az) / 16 * side, Math.max(G, y), mix(az, bz, f) + (bx - ax) / 16 * side, bx - ax, 3 * sin(t * 0.3f + i), bz - az, 0.5f * t + i, 0.34f * smooth(g * 6) * (1 - smooth((q - 1) / 0.25f)), 0.11f, i % 2 == 0); } }
            // the ground under them, whiter with every turn
            for (int i = 0, c = m.some(200, 80); i < c; i++) { float a = TAU * rnd(i, 471), r = broad * (float) Math.sqrt(rnd(i, 472)); fallen(m, len + r * cos(a), r * sin(a), 7 * a, 0.36f * smooth((t - 20 - 60 * rnd(i, 473)) / 5) * gone); }
            // the last fall
            if (let > 0) for (int i = 0, c = m.some(140, 60); i < c; i++) { int k = i % 4; place(k, len); float q = (t - end - 6 * rnd(i, 481)) / (11 + 9 * rnd(i, 482)), a = TAU * rnd(i, 483), r = 2.6f * (float) Math.sqrt(rnd(i, 484)); if (q <= 0) continue; float x = px + r * cos(a) + 1.2f * q * cos(a) + 0.3f * sin(6 * q + i), z = pz + r * sin(a) + 1.2f * q * sin(a); if (q >= 1) { fallen(m, x, z, i, 0.30f * gone); continue; } petal(m, x, mix(1.9f + 1.7f * rnd(i, 485), G, q), z, sin(5 * q + i), -0.6f, cos(5 * q + i), 6 * q + i, 0.32f, 0.11f, i % 3 == 0); }
            edges(m, t, dur, 10, 0.03f, 0);
        }

        // ---- Petal Burst
        /** One petal of the blossom he stands in, as long as a man: o 0 folded up over him, 1 thrown flat on the ground; thin = how far it has already come apart. */
        static void leaf(MagicMesh m, float cx, float cy, float cz, float a, float l, float w, float o, float thin, float ink) {
            if (l < 0.05f || thin >= 1) return; float c = cos(a), s = sin(a), r = 0.05f, y = 0.03f;
            for (int i = 0; i < 7; i++) { float f = i / 6f, e = mix(1.50f - 0.5f * f, 0.10f + 0.35f * (1 - f) - 0.45f * f, clamp(o * 1.5f - 0.5f * f)); if (i > 0) { r += l / 6 * cos(e); y = Math.max(0.03f, y + l / 6 * sin(e)); } float h = w * (float) Math.pow(sin(PI * (0.06f + 0.80f * f)), 0.8f) * (1 - thin);
                for (int q = 0; q < 7; q++) { float u = q / 3f - 1, notch = i == 6 ? (q == 3 ? -0.16f * l : -0.05f * l * u * u) : 0, up = 0.10f * w * u * u * (1 - 0.5f * o), rr = r + notch, x = cx + c * rr - s * h * u, z = cz + s * rr + c * h * u; int col = blend(blend(blend(0xFF9E3450, 0xFFE3A3B1, smooth(f * 3)), 0xFFFFF4F0, smooth((f - 0.18f) * 2)), 0xFFB98391, q % 2 == 1 ? 0.30f * (1 - 0.6f * f) : q == 6 ? 0.42f : 0); if (q == 0 || i == 6) col = blend(col, INK, ink * (i == 6 ? 0.55f : 0.35f)); node(m, x, cy + y + up, z, .5f, .5f, col); } } m.net(SOFT, false, 7);
        }
        /** Burst: five petals as long as a man fold up round him like a bud, and at once slam down flat on the ground to all sides. He stands in the middle of an open blossom; whoever stood where a petal fell is thrown back. Then the blossom blows away in shreds. */
        static final float SLAM = 5;
        static void burst(MagicMesh m, float t, float dur, float len) {
            boolean own = mine(m); float up = over(clamp(t / 3)), o = t < 3 ? 0 : over(clamp((t - 3) / 3.2f)), gone = 1 - smooth((t - dur + 7) / 6);
            for (int pass = 0; pass < 2; pass++) for (int k = 0; k < 5; k++) { float a = TAU * (k + 0.5f) / 5; boolean near = cos(a) * eye(m, 0) + sin(a) * eye(m, 2) > 0; if (!own && near != (pass == 1) || own && pass == 1) continue; float tear = smooth((t - 14 - 1.2f * (k * 2 % 5)) / 8); leaf(m, 0, G, 0, a, (own ? mix(0.9f, 3.6f, smooth(o)) : mix(2.0f, 3.6f, smooth(o))) * up, 1.30f, o, tear, 0.8f); }
            // what runs together for the bud
            for (int i = 0; i < 46; i++) { float q = clamp(t / 3.4f - 0.3f * rnd(i, 505)), a = (own ? (i % 2 == 0 ? 1 : -1) * (0.45f + 0.8f * rnd(i, 506)) : TAU * rnd(i, 506)) + 0.8f * (1 - q), d = mix(3.4f, 0.9f, ease(q)); if (q >= 1 || t > 4.4f) continue; petal(m, d * cos(a), -1.2f + 1.7f * rnd(i, 507), d * sin(a), -cos(a), 0.2f, -sin(a), 5 * q + i, 0.30f * smooth(q * 5), 0.11f, i % 2 == 0); }
            // ink thrown out between the petals
            float s = t - SLAM + 1; if (s > 0 && s < 17) for (int k = 0; k < 6; k++) { float a = TAU * (k + 0.1f * rnd(k, 501)) / 5, l = 3.0f + 1.6f * rnd(k, 502), h = ease(s / 4); if (k == 5) a = 0.9f; int n = 9; for (int i = 0; i < n; i++) { float f = i / (n - 1f), r = mix(3.6f, 3.6f + 0.55f * l * h, f), b = a + 0.12f * sin(3 * f + k); float w = 0.26f * (1 - 0.75f * f) * smooth(f * 6 + 0.4f); for (int c = 0; c < 2; c++) node(m, r * cos(b) - (2 * c - 1) * w * sin(b), G + 0.012f, r * sin(b) + (2 * c - 1) * w * cos(b), 0.6265f + 0.122f * c, 0.275f * f, alpha(SHADE, clamp(1.05f - 0.75f * f - smooth((s - 5) / 11)))); } m.net(OWN, false, 2); }
            // what flies: a low broken ring first, then the shreds of the blossom
            for (int i = 0, c = m.some(130, 50); i < c; i++) { float q = (t - 3.6f - 1.5f * rnd(i, 511)) / (9 + 8 * rnd(i, 512)), a = TAU * rnd(i, 513), r = 1.3f + (3.2f + 1.6f * rnd(i, 514)) * ease(q * 1.3f); if (q <= 0) continue; if (q >= 1) { fallen(m, r * cos(a), r * sin(a), i, 0.24f * gone); continue; } petal(m, r * cos(a), Math.max(G, -1.3f + (0.5f + 1.5f * rnd(i, 515)) * sin(PI * q)), r * sin(a), cos(a), 0.8f - 1.6f * q, sin(a), 0.6f * t + i, 0.34f * smooth(q * 9), 0.12f, i % 2 == 0); }
            for (int i = 0, c = m.some(130, 45); i < c; i++) { float a = TAU * ((i % 5) + 0.5f) / 5 + 0.62f * (rnd(i, 521) - 0.5f), q = (t - 14 - 1.2f * ((i % 5) * 2 % 5) - 5 * rnd(i, 522)) / (12 + 6 * rnd(i, 523)), r = 0.8f + 2.8f * rnd(i, 524); if (q <= 0) continue; float x = r * cos(a) + 1.5f * q, z = r * sin(a) + 0.4f * sin(5 * q + i); if (q >= 1) { fallen(m, x, z, i, 0.24f * gone); continue; } petal(m, x, G + 0.05f + 0.9f * sin(PI * q) * (0.4f + 0.6f * rnd(i, 525)), z, 1, 0.8f - 1.6f * q, sin(4 * q + i), 6 * q + i, 0.30f * smooth(q * 9), 0.11f, i % 3 == 0); }
            if (met) sliver(m, len, -0.2f, 0, 1.3f, 1.0f, (t - SLAM) / 5); edges(m, t, dur, 12, 0.05f, 0);
        }

        // ---- Blossom Spring
        static final float LANDS = 42;
        /** How far he has come, and how high he is. */
        static float far(float t) { return 12.2f * (1 - (float) Math.exp(-0.0943f * clamp(t / LANDS) * LANDS)); }
        static float high(float t) { return t <= 0 || t >= LANDS ? 0 : t < 11 ? 4.9f * (1 - (1 - t / 11) * (1 - t / 11)) : 4.9f * (1 - ((t - 11) / (LANDS - 11)) * ((t - 11) / (LANDS - 11))); }
        /** Spring: a blossom opens under his feet and throws him up; one stroke of petals follows him to the top of the leap and falls apart. */
        static void spring(MagicMesh m, float t, float dur) {
            float gone = 1 - smooth((t - dur + 7) / 6);
            // the blossom that threw him, and the one he lands in
            for (int j = 0; j < 1; j++) { float s = j == 0 ? t : t - LANDS + 2, o = j == 0 ? over(clamp(s / 3.5f)) : over(clamp(s / 5)), thin = smooth((s - 9) / 9); if (s <= 0 || thin >= 1) continue; for (int k = 0; k < 5; k++) leaf(m, j == 0 ? 0 : far(99), G, 0, TAU * (k + 0.5f) / 5, (j == 0 ? 1.8f : 1.5f) * smooth(s / 2), 0.68f, o * (1 - (j == 0 ? 0.35f * sin(PI * clamp((s - 3) / 6)) : 0)), thin, 0.6f); }
            // the stroke along the leap; it hangs in the air and dries from below
            float s0 = 11 * smooth((t - 9) / 17), s1 = Math.min(t - 0.8f, 12.5f), dry = smooth((t - 12) / 9); if (s1 > 0.6f && dry < 1) for (int b = 0; b < 4; b++) { int n = 20; boolean ink = b == 0 || b == 3; float oy = b == 0 ? 0 : b == 1 ? -0.42f : b == 2 ? -0.75f : 0.30f, oz = b == 0 ? 0 : b == 1 ? 0.40f : b == 2 ? -0.35f : -0.25f; for (int i = 0; i < n; i++) { float f = i / (n - 1f), s = mix(s0, s1, f), k = sin(PI * f); X[i] = far(s) - 0.35f * (b == 0 ? 0 : 1); Y[i] = G + 0.1f + high(s) + oy * k + 0.10f * sin(6 * f + 2 * b); Z[i] = oz * k * 1.3f + 0.12f * sin(5 * f + b); } gust(m, n, ink ? b == 0 ? 0.46f : 0.12f : 0.65f, ink ? b == 0 ? 0.16f : 0.05f : 0.35f, ink ? 2.4f : 4, ink ? 0 : 0.10f * t, ink, ink ? INK : hue(b), (ink ? 1.1f : 1) - dry); }
            // thrown up at the start; and the ones that sink beside him, each a little slower or faster than he
            for (int i = 0; i < 60; i++) { float q = (t - 1.2f) / (9 + 9 * rnd(i, 531)), a = TAU * rnd(i, 532), r = 1.9f * ease(q) * (0.4f + 0.6f * rnd(i, 533)); if (q <= 0) continue; float x = 0.4f + r * cos(a) + 0.8f * q, z = r * sin(a); if (q >= 1) { fallen(m, x, z, i, 0.24f * gone); continue; } petal(m, x, Math.max(G, G + 0.1f + 2.4f * sin(PI * q) * rnd(i, 534)), z, 0.5f * cos(a), 1.4f - 2.8f * q, 0.5f * sin(a), 0.5f * t + i, 0.30f, 0.11f, i % 2 == 0); }
        }

        // ---- Sakura Lance
        private static float reach(float t) { return mix(3.0f, 16.8f, ease((t - 2) / 3)); }
        /** One petal of the lance's head: narrow, along the lance, o 0 laid close .. 1 bent open. */
        static void shingle(MagicMesh m, float x, float z0, float y0, float a, float r, float l, float w, float o) {
            float c = cos(a), s = sin(a); for (int i = 0; i < 4; i++) { float f = i / 3f, e = -0.30f + (0.30f + 1.9f * f) * o, fx = x + l * f * cos(e), rr = Math.max(0.01f, r * (1 - 0.55f * f * (1 - o)) + l * f * Math.max(-0.25f, sin(e))), h = w * (i == 0 ? 0.45f : i == 1 ? 1 : i == 2 ? 0.82f + 0.25f * o : 0.06f + 0.55f * o); for (int q = 0; q < 3; q++) { float u = q - 1, notch = i == 3 && q == 1 ? 0.16f * l * o : 0, b = rr + (q == 1 ? 0.05f * l : 0) - notch * sin(e); node(m, fx - notch * cos(e), y0 + s * b + c * h * u, z0 + c * b - s * h * u, .5f, .5f, blend(i == 0 ? 0xFF9A3A54 : i == 1 ? 0xFFE0A2B0 : i == 2 ? 0xFFFBE9E8 : 0xFFFFFAF6, q == 0 ? 0xFF7C5563 : 0xFFFFFFFF, q == 0 ? 0.45f : q == 1 ? 0.12f : 0)); } } m.net(SOFT, false, 3);
        }
        /** What the lance does to the first body on its way. */
        static void pierced(MagicMesh m, float t, float len) {
            // where it goes through
            for (int j = 0; j < 1; j++) { float x = len, at = 2 + 3 * clamp(len / 17) * 0.6f; sliver(m, x, 0, 0, 0.5f + 1.2f * j, 1.2f, (t - at) / 5); for (int i = 0; i < 12; i++) { float q = (t - at) / (6 + 4 * rnd(i, 581)), a = TAU * rnd(i + 12 * j, 582), r = 0.4f + 1.0f * ease(q); if (q <= 0 || q >= 1) continue; petal(m, x + 1.6f * ease(q) * rnd(i, 583), r * sin(a) - 0.6f * q * q, r * cos(a), 0.7f, sin(a), cos(a), t + i, 0.32f * (1 - q * q), 0.11f, true); } }
        }
        /** Lance: petals close up over his fist like the scales of a cone, and the cone is thrust out over sixteen blocks, a shaft of twisted petals and ink behind it. It stands still for a breath; then the head opens like a flower and the shaft falls apart from the far end back to the hand. */
        static final float OPENS = 13;
        static void lance(MagicMesh m, float t, float dur, float len) {
            boolean own = mine(m); float side = own ? 0.62f : 0.34f, y0 = own ? -0.42f : -0.10f, tip = Math.min(reach(t), Math.max(3, len)), o = over(clamp((t - OPENS) / 5)), gone = 1 - smooth((t - dur + 7) / 6), fall = smooth((t - OPENS - 5) / 9);
            for (int i = 0; i < 40; i++) { float q = clamp(t / 2.6f - 0.35f * rnd(i, 561)), a = TAU * rnd(i, 562), r = 1.5f * (1 - ease(q)); if (q >= 1 || t > 4) continue; petal(m, 1.3f + r * cos(a), y0 + r * sin(a), side + r * sin(a + 1), -cos(a), -sin(a), 0.3f, 6 * q + i, own ? 0.15f : 0.26f, own ? 0.05f : 0.09f, false); }
            // the shaft: scales all along, two streams of petals and one line of ink wound round it; it comes apart from the far end
            float s1 = tip - 4.6f, cut = tip + 0.2f - 23 * smooth((t - OPENS) / 17), spin = 0.35f * Math.min(t, 6), grow = over(clamp(t / 3));
            for (int r = 15; r >= 0; r--) { float x = 1.3f + 0.78f * r; if (x > s1 + 0.6f) continue; float q = clamp((x - cut) / 5), k = clamp((x - 0.8f) / 8), rr = 0.10f + 0.20f * smooth((x - 0.8f) / 5); if (q >= 1) continue; for (int i = 0; i < 4; i++) { float a = TAU * (i + 0.5f * (r % 2)) / 4 + spin; shingle(m, x, side * (1 - k), mix(y0, 0, k) - 1.0f * q * q, a, rr, 1.25f * (1 - q * q), (0.10f + 0.16f * smooth(x / 5)) * (1 - q * q), 0.12f + 0.9f * q); } }
            float dry = smooth((t - OPENS - 3) / 9); if (s1 > 1 && dry < 1) for (int b = 0; b < 3; b++) { int n = 24; float ph = TAU * b / 3; for (int i = 0; i < n; i++) { float f = i / (n - 1f), x = mix(1.0f, s1 + 2, f), k = clamp((x - 0.8f) / 8), rr = 0.12f + 0.30f * smooth(x / 6) + 0.9f * dry, a = ph + 0.55f * x - 0.9f * Math.min(t, 6); X[i] = x; Y[i] = mix(y0, 0, k) + rr * sin(a) - 0.9f * dry * dry; Z[i] = side * (1 - k) + rr * cos(a); } gust(m, n, b == 2 ? 0.03f : 0.12f, b == 2 ? 0.10f : 0.34f, b == 2 ? 5 : 6, b == 2 ? 0 : -0.2f * Math.min(t, 6), b == 2, b == 2 ? INK : hue(b + 1), (b == 2 ? 1.1f : 1) - dry); }
            // the head, five blocks of it: ring over ring, the widest at the foot
            for (int r = 7; r >= 0 && fall < 1; r--) { float x = tip - 0.72f * (7 - r) * grow - 0.9f, k = clamp((x - 0.8f) / 8), f = (7 - r) / 7f, wide = (0.06f + 0.98f * (float) Math.pow(f, 0.85f)) * grow; if (x < 1.1f) continue; int c = r == 7 ? 3 : r == 6 ? 5 : r == 0 ? 9 : 7; float sz = own ? smooth(x / 6) : 1; for (int i = 0; i < c; i++) { float a = TAU * (i + 0.5f * (r % 2)) / c + spin; shingle(m, x + 0.1f * r * o, side * (1 - k), mix(y0, 0, k) - 1.2f * fall * fall, a, wide * sz * (1 - 0.35f * o), (1.55f + 0.5f * o) * grow * (1 - fall), (0.20f + 0.26f * f) * grow * sz * (1 - fall), clamp(o * 1.3f - 0.3f + 0.05f * r)); } }
            // what falls out of it, first at the far end
            for (int i = 0, c = m.some(170, 60); i < c; i++) { float x = 1.4f + (Math.max(3, Math.min(16.8f, len)) - 1.4f) * rnd(i, 571), at = OPENS + 1 + 10 * (1 - x / 16.6f) + 3 * rnd(i, 572), q = (t - at) / (9 + 9 * rnd(i, 573)), a = TAU * rnd(i, 574), r = 0.25f + (0.7f + 0.8f * rnd(i, 575)) * ease(q) * (x > 13 ? 1.7f : 1); if (q <= 0) continue; float z = side * (1 - clamp(x / 8)) + r * cos(a); if (own && x < 5 && Math.abs(z) < 0.3f * x) z = 0.3f * x + 0.3f; if (q >= 1) { fallen(m, x, z, i, 0.25f * gone); continue; } petal(m, x, Math.max(G, r * sin(a) * 0.7f - 1.4f * q * q), z, 0.4f + sin(4 * q + i), -0.4f, cos(4 * q + i), 5 * q + i, 0.31f * smooth(q * 8), 0.11f, i % 3 == 0); }
            edges(m, t, dur, 12, 0.05f, 0);
        }

        // ---- Petal Cyclone
        /** Cyclone: he turns once on his heel and the petals turn with him, first tight round his ankles, then wide and high like a skirt that flies up. After one and a half turns the wind lets go: every band runs off straight ahead, the way it was just going. */
        static final float LETS = 13;
        private static float turned(float t) { return 0.62f * Math.min(t, LETS) - 0.010f * Math.min(t, LETS) * Math.min(t, LETS); }
        static void cyclone(MagicMesh m, float t, float dur, float len) {
            boolean own = mine(m); float open = ease((t - 0.5f) / 9), off = Math.max(0, t - LETS), dry = smooth((off - 3) / 9), gone = 1 - smooth((t - dur + 7) / 6), on = smooth(t / 2);
            if (dry < 1) for (int b = 0; b < 12; b++) { boolean ink = b == 3 || b == 6 || b == 10; int n = 17; float h = b / 11f, R = mix(0.8f, 2.0f + 3.0f * h + 0.5f * rnd(b, 601), open), y = mix(-1.25f, -1.25f + 3.1f * h * h + 0.3f * rnd(b, 602), open), wide = 1.5f + 1.5f * rnd(b, 603), a1 = 2.4f * b + turned(t) * (1.15f - 0.25f * h), tilt = 0.16f * (rnd(b, 604) - 0.3f); if (own && y > -0.65f) y += 1.15f + 0.6f * h;
                for (int i = 0; i < n; i++) { float f = i / (n - 1f), a = a1 - wide * (1 - f), rr = R * (1 + 0.05f * sin(4 * a + b)), run = off * 0.62f - R * wide * (1 - f); if (off > 0 && run > 0) { X[i] = rr * cos(a1 - 0) - sin(a1) * run; Z[i] = rr * sin(a1) + cos(a1) * run; } else { float e = a + off * 0.62f / R; if (e > a1) e = a1; X[i] = rr * cos(e); Z[i] = rr * sin(e); } Y[i] = y + tilt * R * sin(a - b) * open + 0.12f * sin(5 * f + b + 0.3f * t); if (Y[i] < -1.3f) Y[i] = -1.3f; }
                gust(m, n, ink ? 0.03f : 0.30f, ink ? own ? 0.11f : 0.17f : 0.42f + 0.40f * h, ink ? 3 : 1.6f * wide, ink ? 0 : -0.06f * t, ink, ink ? INK : hue(b), ((ink ? 1.1f : 1) - dry) * on); }
            // the petals in the wall
            for (int i = 0, c = m.some(260, 90); i < c; i++) { float h = (float) Math.sqrt(rnd(i, 611)), R = mix(0.9f, 1.8f + 3.3f * h + 0.6f * (rnd(i, 612) - 0.5f), open), a = TAU * rnd(i, 613) + turned(t) * (1.2f - 0.3f * h), y = mix(-1.2f, -1.3f + 3.4f * h * h * (0.5f + 0.7f * rnd(i, 614)), open), q = clamp((off - 3 * rnd(i, 615)) / (9 + 9 * rnd(i, 616))), run = (1.5f + 6 * rnd(i, 618)) * ease(q); if (own && y > -0.6f) y += 1.2f; float x = R * cos(a) - sin(a) * run, z = R * sin(a) + cos(a) * run; if (own && x > 0 && Math.abs(z) < 0.35f * x && Math.abs(y) < 0.8f) continue; if (q >= 1) { fallen(m, x, z, i, 0.26f * gone); continue; } petal(m, x, mix(y, G, q * q), z, -sin(a), 0.15f - q, cos(a), 0.4f * t + i, (0.26f + 0.16f * rnd(i, 617)) * on, 0.11f, i % 3 == 0); }
            // his heel draws a turn on the ground
            float k = ease(t / 7), kd = smooth((t - 9) / 10); if (kd < 1) { int n = 30; for (int i = 0; i < n; i++) { float f = i / (n - 1f) * k, a = -0.6f + 7.4f * f, r = 0.75f + 0.45f * f + 0.05f * sin(5 * a), h = 0.17f * smooth(f * 8 + 0.3f) * (1 - 0.7f * f); for (int c = 0; c < 2; c++) node(m, cos(a) * (r + h * (2 * c - 1)), G + 0.012f, sin(a) * (r + h * (2 * c - 1)), 0.6265f + 0.122f * c, 0.75f * f, alpha(SHADE, clamp(1.05f - 0.6f * f - kd))); } m.net(OWN, false, 2); }
            if (met) { sliver(m, len, -0.1f, 0, 0.3f, 1.1f, (t - 5) / 5); sliver(m, len, 0.15f, 0.1f, 2.0f, 0.8f, (t - 7) / 5); } edges(m, t, dur, 12, 0.06f, 0);
        }

        // ---- Falling Petal Rain
        /** Rain: a brush full of grey water wipes a cloud on the sky over the foes, and it rains the way rain is cut in old woodblocks, in long thin slanting lines; at the end of each line is a petal, point down. They stick in the ground like thrown knives, then tip over. */
        static final float RAIN = 88;
        static void rain(MagicMesh m, float t, float dur, float len) { t = Basic.soon(t, 3);
            float gone = 1 - smooth((t - dur + 7) / 6), cloud = smooth((t - RAIN + 6) / 14);
            for (int b = 0; b < 18 && cloud < 1; b++) { int n = 10; float h = b / 17f, on = ease((t - 0.4f - 0.28f * b) / 4), x = len - 5.0f + 10 * ((b * 7) % 18) / 17f, y = 3.55f + 1.75f * h * h + 0.2f * rnd(b, 661), l = 6.6f * (float) Math.sqrt(Math.max(0.15f, 1 - (x - len) * (x - len) / 36)) * (1 - 0.35f * h) * (0.75f + 0.35f * rnd(b, 662)), z0 = 2.2f * (rnd(b, 663) - 0.5f) + 0.012f * t; if (on <= 0.05f) continue; for (int i = 0; i < n; i++) { float f = 2 * i / (n - 1f) * on - 1; X[i] = x + 0.5f * sin(2.2f * f + b); Y[i] = y + 0.55f * (1 - f * f) * (0.4f + 0.6f * h) + 0.10f * sin(4 * f + b); Z[i] = z0 + l * f * (b % 2 == 0 ? 1 : -1); } gust(m, n, 0.50f, 0.36f + 0.25f * h, 1.7f + rnd(b, 664), 0.2f * b, true, h < 0.28f ? 0xFF2C2830 : h < 0.55f ? 0xFF6F6873 : h < 0.8f ? 0xFFB3A5AE : 0xFFF3E4E4, 1.0f - cloud); }
            // its lower rim is torn: dry strokes of ink that break off, some dragged along, some hanging down
            for (int b = 0; b < 15 && cloud < 1; b++) { int n = 7; float on = ease((t - 1.5f - 0.3f * b) / 3), x = len - 4.6f + 9.2f * ((b * 4) % 15) / 14f, far = 5.4f * (float) Math.sqrt(Math.max(0.1f, 1 - (x - len) * (x - len) / 34)), z = far * (1.9f * rnd(b, 691) - 0.95f), l = 1.9f + 2.3f * rnd(b, 692), way = b % 2 == 0 ? 1 : -1; boolean hang = b % 3 == 2; if (on <= 0.05f) continue;
                for (int i = 0; i < n; i++) { float f = i / (n - 1f) * on; X[i] = x + 0.35f * l * f * way; Y[i] = 3.62f - 0.30f * rnd(b, 693) - (hang ? 0.34f * l * f * f : 0.16f * sin(5 * f + b) + 0.22f * f); Z[i] = z + way * l * (hang ? 0.75f * f : 1.25f * f); } gust(m, n, 0.09f + 0.11f * rnd(b, 694), 0.20f + 0.14f * rnd(b, 696), 0.9f + 0.7f * rnd(b, 695), 0.37f * b, true, b % 4 == 1 ? 0xFF2C2830 : INK, 0.86f * (1 - cloud)); }
            for (int i = 0, c = m.some(230, 80); i < c; i++) { float per = 26 + 8 * rnd(i, 671), w = t - 5 - per * rnd(i, 672); if (w < 0) continue; int turn = (int) (w / per); float q = w - turn * per, born = t - q; if (born > RAIN - 6) { q += per * (float) Math.ceil((born - RAIN + 6) / per); turn = (int) ((t - q - 5 - per * rnd(i, 672)) / per + 0.5f); if (turn < 0) continue; } int s = i + 977 * turn; float a = TAU * rnd(s, 673), r = 6 * (float) Math.sqrt(rnd(s, 674)), x = len + r * cos(a), z = r * sin(a), lean = 0.17f + 0.05f * (rnd(s, 675) - 0.5f), fall = q / 5.2f, l = 0.52f + 0.16f * rnd(s, 676);
                if (fall < 1) { float y = mix(4.2f, G, fall), top = Math.min(4.3f, y + 2.2f + 1.0f * rnd(s, 677)); point(m, x - lean * (top - G), top, z, 0.010f, alpha(SHADE, 0.6f)); point(m, x - lean * (y + 0.3f - G), y + 0.3f, z, 0.028f, SHADE); m.ribbon(SOFT, false, 0, 0.5f); petal(m, x - lean * (y + l - G), y + l, z, lean, -1, 0, a, l, 0.17f, false); continue; }
                float tip = clamp((q - 5.2f - 7 - 4 * rnd(s, 678)) / 4), old = clamp((q - per + 3) / 3); if (tip >= 1) { fallen(m, x - 0.2f, z, a, 0.36f * (1 - old) * gone); continue; } petal(m, x - lean * l * 0.8f - 0.2f * tip, G - 0.05f + l * (1 - tip * tip), z, lean + 2 * tip, -1 + 0.9f * tip, 0, a, l, 0.17f, false);
                if (q < 9.5f) for (int j = 0; j < 2; j++) { float g = (q - 5.2f) / 4.3f, b = a + 2.4f * j; point(m, x, G + 0.05f, z, 0.015f, INK); point(m, x + 0.45f * ease(g) * cos(b), G + 0.05f + 0.22f * sin(PI * Math.min(1, g)), z + 0.45f * ease(g) * sin(b), 0.012f * (1 - g), 0xFF4A3A42); m.ribbon(SOFT, false, 0, 0.5f); } }
            settle(m, t, 14, dur, len, 0, 6, -0.6f, 60, 681); settle(m, t, RAIN, dur, len, 0, 6, 3.2f, 60, 686); edges(m, t, dur, 8, 0.03f, 0);
        }

        // ---- Ultimate: Ten Thousand Petals
        static final float BLOW = 140;
        /** The cut through a wave, from its back over the lip to its hollow face: towards the middle, and up, in parts of its height. */
        private static final float[] PW = {-0.62f, -0.46f, -0.32f, -0.17f, 0.00f, 0.20f, 0.40f, 0.54f, 0.40f, 0.18f, 0.06f, 0.10f, 0.30f}, PY = {0, 0.26f, 0.56f, 0.83f, 1.0f, 1.07f, 0.99f, 0.78f, 0.82f, 0.66f, 0.40f, 0.16f, 0};
        private static float wx, wy, wz;
        /** A point of the wave on side s: u along its crest, v through the cut (0..12). h = its height, th = how far it has fallen over. */
        static void wave(float s, float u, float v, float h, float th, float t) {
            int i = Math.min(11, (int) v); float f = v - i, w = mix(PW[i], PW[i + 1], f), y = mix(PY[i], PY[i + 1], f), k = (float) Math.pow(Math.max(0, sin(PI * mix(0.03f, 0.97f, u))), 0.75f), hh = h * k * (0.86f + 0.14f * sin(7 * u + (s > 0 ? 0 : 2))) + 0.25f, c = cos(th), n = sin(th), lip = v > 4 && v < 9 ? 0.05f * sin(13 * u + 0.16f * t + s) : 0;
            float ww = (w + lip) * c + y * n, yy = Math.max(0, y * c - w * n * 0.6f); wx = mix(3.6f, 23, u) + 1.1f * hh * 0.12f * sin(5 * v * 0.4f); wz = s * (11.5f - 2.6f * sin(PI * u) - ww * hh); wy = G + yy * hh;
        }
        static void crest(MagicMesh m, float s, float h, float th, float t) {
            if (h < 0.2f) return; boolean out = eye(m, 2) * s > 9;
            // the body: ink in the hollow, rose above it, paper at the lip
            for (int p = 0; p < 16; p++) for (int q = 0; q < 13; q++) { int i = eye(m, 0) < 13 ? 15 - p : p, j = out ? 12 - q : q; float u = i / 15f; wave(s, u, j, h, th, t); int c = j < 4 ? blend(0xFFB98A98, 0xFFF3DADD, j / 4f) : j < 7 ? 0xFFFFF3F0 : j == 7 ? 0xFFFFFAF7 : j == 8 ? 0xFFD9A3B1 : j == 9 ? 0xFF8F5A70 : j == 10 ? 0xFF4A3444 : j == 11 ? 0xFF6A4A5C : 0xFFD7B2BB; node(m, wx, wy, wz, .5f, .5f, blend(c, 0xFFC38C9C, 0.35f * rnd(i, 700 + j))); } m.net(SOFT, false, 13);
            // the lines of the brush that run up the hollow and out over the lip
            for (int k = 0; k < 11; k++) { float u0 = 0.08f + 0.84f * k / 10 + 0.05f * (rnd(k, 711) - 0.5f); int n = 9; boolean ink = k % 3 != 1; for (int i = 0; i < n; i++) { float f = i / (n - 1f); wave(s, clamp(u0 + 0.07f * f * f), mix(12, ink ? 7.6f : 5.5f, f), h, th, t); X[i] = wx; Y[i] = wy; Z[i] = wz - s * 0.08f; } gust(m, n, ink ? 0.13f : 0.5f, ink ? 0.05f : 0.75f, ink ? 1.3f : 3, ink ? 0 : -0.05f * t, ink, ink ? INK : PALE, ink ? 1.0f : 0.9f); }
            // petals that stream along it
            for (int k = 0; k < 5; k++) { int n = 18; float v = k == 0 ? 11 : k == 1 ? 9.4f : k == 2 ? 8.2f : k == 3 ? 7 : 5.4f; for (int i = 0; i < n; i++) { wave(s, 0.03f + 0.94f * i / (n - 1f), v + 0.3f * sin(0.9f * i + k), h, th, t); X[i] = wx; Y[i] = wy + (k > 2 ? 0.12f : 0); Z[i] = wz - s * 0.12f; } gust(m, n, 0.55f, 0.75f, 9, -0.03f * t * (k % 2 == 0 ? 1 : 1.4f), false, k < 2 ? DUSK : k == 2 ? SOFTROSE : PALE, 1); }
            // the claws of the crest
            for (int i = 0, c = m.some(56, 28); i < c; i++) { float u = 0.04f + 0.92f * (i + 0.8f * rnd(i, 721)) / c, l = (0.55f + 0.75f * rnd(i, 722)) * smooth(h / 4); wave(s, u, 6.2f + 1.2f * rnd(i, 723), h, th, t); petal(m, wx, wy, wz, 0.5f * (rnd(i, 724) - 0.4f), -0.5f - 0.5f * th + 0.5f * sin(0.2f * t + i), -s, 0.4f * sin(0.15f * t + i) + 1.2f * (i % 2), l, 0.34f * l, true); }
        }
        /** A place on surge k: b 0 foot .. 4.5 crest, at the angle a. */
        static void lip(int k, float b, float a, float q, float e, float brk, float top) { float r = 2.2f + 15.6f * e + 0.5f * sin(3 * a + 2 * k) + 0.35f * sin(7 * a + b) - 0.9f + 0.28f * b + 0.9f * brk * clamp(b - 2), up = top * sin(PI * clamp(0.12f + 0.86f * q)) * (0.72f + 0.28f * sin(5 * a + k)) * (1 - brk); gx = r * cos(a); gz = r * sin(a); gy = Math.max(-1.3f, G + 0.15f + up * 0.24f * b); }
        /** Ten Thousand Petals: every petal of the land comes to him over the ground, until he stands in a pale sea. He lifts his arms, and on both sides of the field the sea gets up with them: two waves as high as a tower, ink in their hollows, a thousand claws of petals on their lips. They stand and lean over the foes for a breath. He claps his hands; they fall, and three surges run out from him over everything. Then it is only petals, coming down for a long while. */
        static void thousand(MagicMesh m, float t, float dur) {
            boolean own = mine(m); float sea = smooth((t - 3) / 40), h = 9.0f * smooth((t - 34) / 78) * (1 + 0.012f * sin(0.7f * t)), th = 0.10f * sin(0.05f * t) * smooth((t - 100) / 10) + 1.45f * (float) Math.pow(clamp((t - BLOW + 7) / 7), 2.2f), ebb = smooth((t - BLOW - 24) / 24), gone = 1 - smooth((t - dur + 8) / 7);
            // the sea
            if (sea > 0.02f && ebb < 1) { for (int i = 0; i < 21; i++) for (int j = 0; j < 6; j++) { float a = TAU * i / 20, r = 1.0f + 17.6f * (float) Math.pow(j / 5f, 1.2f); node(m, r * cos(a), G + 0.005f + 0.08f * (1 + sin(0.7f * r * cos(a) + 0.10f * t)) * smooth((r - 3) / 4) * sea, r * sin(a), .5f, .5f, alpha(blend(0xFFD9AEB8, 0xFFF6E2E2, rnd(i % 20 * 6 + j, 739)), 0.62f * smooth((sea * 21 - (18.6f - r)) / 5) * (j == 5 || j == 0 ? 0 : 1) * (1 - ebb))); } m.net(SOFT, false, 6); }
            if (sea > 0.02f && ebb < 1) for (int c = 0; c < 2; c++) { for (int i = 0; i < 27; i++) for (int j = 0; j < 7; j++) { float a = TAU * i / 26, r = 1.3f + 17 * (float) Math.pow(j / 6f, 1.25f), x = r * cos(a), z = r * sin(a), k = smooth((sea * 21 - (18.5f - r)) / 4) * smooth((18.4f - r) / 2.5f) * smooth((r - 1.2f) / 1.4f); node(m, x + 0.3f * sin(1.1f * z + 0.05f * t), G + 0.03f + 0.10f * c + 0.08f * (1 + sin(0.7f * x + 0.10f * t)) * smooth((r - 3) / 4) * sea, z + 0.3f * sin(1.3f * x - 0.05f * t), 0.5015f + 0.122f * (c == 0 ? i % 2 : j % 2), c == 0 ? 0.1125f * r + 0.005f * t : 0.8f * a, alpha(c == 0 ? DUSK : PALE, k * (0.60f + 0.40f * rnd(i % 26 * 9 + j, 731 + c)) * (1 - ebb))); } m.net(OWN, false, 7); }
            // petals that come over the ground, and those that already hang in the air and wait
            if (t < BLOW + 2) for (int i = 0, c = m.some(120, 46) / (t < BLOW ? 1 : 3); i < c; i++) { float a = TAU * rnd(i, 741), on = 2 + 34 * rnd(i, 742), q = clamp((t - on) / 26), r = mix(19, 2.4f + 14 * rnd(i, 743), ease(q)), up = smooth((t - 40 - 40 * rnd(i, 744)) / 46), y = G + 0.15f + (0.5f + 5.5f * rnd(i, 745)) * up + 0.5f * sin(PI * q) * rnd(i, 746); a += 0.9f * (1 - ease(q)); if (t < on) continue; float x = r * cos(a), z = r * sin(a); if (own && x > 0 && Math.abs(z) < 0.30f * x && r < 9) continue; float still = 1 - up; petal(m, x + 0.1f * sin(0.1f * t + i), y, z, mix(cos(a), -cos(a) - 0.6f * sin(a), still), 0.2f * still, mix(sin(a), -sin(a) + 0.6f * cos(a), still), still * 0.3f * t + i, 0.42f * smooth((t - on) / 4), 0.15f, i % 2 == 0); }
            if (t < BLOW + 0.9f) { crest(m, -1, h * (1 - 0.3f * smooth((t - BLOW) / 1.5f)), th, t); crest(m, 1, h * (1 - 0.3f * smooth((t - BLOW) / 1.5f)), th, t); }
            // the three surges
            for (int k = 0; k < 3; k++) { float q = (t - BLOW - 10 * k) / 13, e = ease(q), brk = smooth((q - 0.65f) / 0.45f), top = 3.9f - 0.9f * k; if (q <= 0 || q >= 1.1f) continue;
                for (int b = 0; b < 4; b++) { int n = 34; for (int i = 0; i < n; i++) { float a = TAU * i / (n - 1f) + 0.4f + 1.3f * b; lip(k, b + 1, a, q, e, brk, top); X[i] = gx; Y[i] = gy; Z[i] = gz; } gust(m, n, 1.05f, 1.05f, 20, 0.04f * t + 0.3f * b, false, b == 0 ? 0xFFCB97A5 : b == 1 ? DUSK : b == 2 ? SOFTROSE : PALE, 1 - brk); }
                // ink on it: torn strokes, no two alike
                for (int b = 0; b < 9; b++) { int n = 9; float a0 = TAU * (b + 0.7f * rnd(b + 9 * k, 755)) / 9, wide = 0.22f + 0.30f * rnd(b + 9 * k, 756); for (int i = 0; i < n; i++) { float f = i / (n - 1f); lip(k, 1.2f + 3.0f * rnd(b + 9 * k, 757) + 0.9f * sin(PI * f), a0 + wide * (2 * f - 1), q, e, brk, top); X[i] = gx; Y[i] = gy; Z[i] = gz; } gust(m, n, 0.06f, 0.20f, 1.4f, 0, true, INK, 1.1f - brk); }
                for (int i = 0, c = m.some(120, 40); i < c; i++) { float a = TAU * rnd(i + 120 * k, 751), f = clamp(q * 1.05f - 0.25f * rnd(i, 752)), r = 2 + 16.5f * ease(f), l = 0.55f + 0.35f * rnd(i, 753); if (f <= 0 || q > 1.05f) continue; petal(m, r * cos(a), Math.max(G, G + 0.4f + (top + 0.6f) * sin(PI * f) * (0.4f + 0.75f * rnd(i, 754))), r * sin(a), cos(a), 0.9f * cos(PI * f), sin(a), 0.6f * t + i, l * smooth(f * 8) * (1 - smooth((q - 0.85f) / 0.2f)), 0.30f * l, true); } }
            // afterwards
            for (int i = 0, c = m.some(260, 90); i < c; i++) { float q = (t - BLOW - 9 - 26 * rnd(i, 761)) / (20 + 12 * rnd(i, 762)), a = TAU * rnd(i, 763), r = 1.6f + 16 * (float) Math.sqrt(rnd(i, 764)), x = r * cos(a), z = r * sin(a); if (q <= 0) continue; if (q >= 1) { fallen(m, x, z, i, 0.34f * gone); continue; } petal(m, x + 0.5f * sin(5 * q + i), mix(5.5f + 2 * rnd(i, 765), G, q), z + 0.5f * cos(5 * q + i), sin(5 * q + i), -0.5f, cos(5 * q + i), 6 * q + i, 0.38f * smooth(q * 7), 0.14f, i % 3 == 0); }
            edges(m, t, dur, 14, 0.03f, 0);
        }
    }

    static final class Illusion {
        private static final float G = -1.45f, PX = 0.05859f, TAU = 6.2832f, PI = 3.1416f;
        private static final int LIGHT = 0xFFFBE3EE, PINK = 0xFFF3CBDF, LILAC = 0xFFCDA2D2, DUSK = 0xFF9A78BE, VIOLET = 0xFF54428F, NIGHT = 0xFF2A1C58;


        // ------------------------------------------------------------------ the likeness
        // ------------------------------------------------------------------ petals, banks, rivers
        /** One large petal: heart at x, y, z, along d, rolled round itself. */
        static void leaf(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float roll, float l, int kind) {
            if (l < 0.02f) return; float d = Math.max(1e-4f, len(dx, dy, dz)); dx /= d; dy /= d; dz /= d; boolean up = Math.abs(dy) > 0.9f; float ux = up ? 0 : -dz, uy = up ? dz : 0, uz = up ? -dy : dx, k = Math.max(1e-4f, len(ux, uy, uz)); ux /= k; uy /= k; uz /= k; float vx = dy * uz - dz * uy, vy = dz * ux - dx * uz, vz = dx * uy - dy * ux, c = cos(roll), s = sin(roll), qx = ux * c + vx * s, qy = uy * c + vy * s, qz = uz * c + vz * s, ny = vy * c - uy * s, h = 0.5f * l, v = (kind & 7) * 0.125f; int col = blend(0xFFDDB2D0, 0xFFFFEAF3, 0.5f + 0.5f * Math.abs(ny)), low = blend(col, 0xFFE59AC0, 0.5f);
            for (int i = 0; i < 4; i++) { float e = i % 2 == 0 ? -h : h, f = i < 2 ? 0 : l; node(m, x + dx * f + qx * e, y + dy * f + qy * e, z + dz * f + qz * e, i % 2 == 0 ? 0.877f : 0.998f, i < 2 ? v + 0.123f : v + 0.002f, i < 2 ? low : col); } m.net(OWN, false, 2);
        }
        /** A petal that lies in the grass. */
        static void lies(MagicMesh m, float x, float z, float a, float l) { leaf(m, x, G + 0.012f, z, cos(a), 0, sin(a), 0, l, (int) (a * 7) & 7); }
        private static final float[] SEE = new float[10];
        /** One heap of petals turned to the eye, pale above and lilac below; a = how much of it is there: it wears off from its edges. */
        static void puff(MagicMesh m, float x, float y, float z, float half, float turn, int cell, int top, int low, float a) {
            if (a < 0.05f || half < 0.05f) return; facing(m, x, y, z, SEE); a *= smooth((SEE[9] - 1.0f - 0.4f * half) / 1.2f); if (a < 0.05f) return; float c = cos(turn) * half * 1.25f, s = sin(turn) * half * 1.25f, u0 = (cell & 1) * 0.25f, v0 = (cell >> 1 & 3) * 0.25f;
            for (int i = 0; i < 4; i++) { float p = i % 2 == 0 ? -1 : 1, q = i < 2 ? -1 : 1, r = p * c - q * s, h = p * s + q * c; node(m, x + SEE[3] * r + SEE[6] * h, y + SEE[7] * h, z + SEE[5] * r + SEE[8] * h, p < 0 ? u0 + 0.002f : u0 + 0.248f, q < 0 ? v0 + 0.248f : v0 + 0.002f, alpha(blend(low, top, clamp(0.5f + 0.45f * h / half)), a)); } m.net(OWN, false, 2);
        }
        /** A river of petals along the first n points of X, Y, Z. */
        static void river(MagicMesh m, int n, float w0, float w1, float rep, float run, int top, int low, float a) {
            if (a <= 0.05f) return; for (int i = 0; i < n; i++) { int p = Math.max(0, i - 1), q = Math.min(n - 1, i + 1); float f = i / (n - 1f), ax = X[q] - X[p], ay = Y[q] - Y[p], az = Z[q] - Z[p], ex = eye(m, 0) - X[i], ey = eye(m, 1) - Y[i], ez = eye(m, 2) - Z[i], x = ay * ez - az * ey, y = az * ex - ax * ez, z = ax * ey - ay * ex, h = mix(w0, w1, f) * smooth(f * 5 + 0.1f) * smooth((1 - f) * 4 + 0.05f) / Math.max(1e-4f, len(x, y, z)) * (y < 0 ? -1 : 1), k = a * smooth((len(ex, ey, ez) - 0.9f) / 1.2f); node(m, X[i] + x * h, Y[i] + y * h, Z[i] + z * h, 0.7515f, (2.3f * rep * f - run) / 4, alpha(top, k)); node(m, X[i] - x * h, Y[i] - y * h, Z[i] - z * h, 0.8735f, (2.3f * rep * f - run) / 4, alpha(low, k)); } m.net(OWN, false, 2);
        }
        /** A burst of petals where a double was. */
        static void burst(MagicMesh m, float x, float y, float z, float q, float wide, int many, int few, int salt) { if (q <= 0 || q >= 22) return; for (int i = 0, n = m.some(many, few); i < n; i++) { float a = TAU * rnd(i, salt), v = 0.25f + 0.75f * rnd(i, salt + 1), o = ease(q / 9) * v * wide, py = y + 0.8f * (rnd(i, salt + 2) - 0.35f) * wide * ease(q / 7) - 0.0095f * q * q * (0.6f + 0.6f * rnd(i, salt + 3)); if (py < G + 0.03f) { lies(m, x + cos(a) * o, z + sin(a) * o, a, 0.22f * (1 - smooth((q - 16) / 6))); continue; } leaf(m, x + cos(a) * o, py, z + sin(a) * o, cos(a), 0.6f - 0.09f * q, sin(a), 0.5f * q + a, 0.26f * (1 - smooth((q - 16) / 6)), i); } }

        // ------------------------------------------------------------------ Magic Cherry Blossom Blizzard
        /** How far the bank stands open at the angle a round its middle: 0 shut, 1 a wide tear. Two tears, they wander against the wind; both shut when the storm closes and once more in its middle. */
        private static float tear(float a, float eye, float t) { float shut = Math.max(1 - smooth((t - 20) / 9), Math.max(smooth((t - 84) / 6) * (1 - smooth((t - 96) / 7)), smooth((t - 158) / 5))), b = a - eye - 0.32f * sin(0.06f * t); b -= TAU * Math.round(b / TAU); return (1 - smooth((Math.abs(b) - 0.52f - 0.10f * sin(0.11f * t)) / 0.26f)) * (1 - shut); }
        static float broad = 7;
        static void blizzard(MagicMesh m, float t, float dur, float len) { t = Basic.soon(t, 5);
            boolean own = own(m); float w = wind(t), rise = ease((t - 5) / 12), sink = smooth((t - CALM) / 17), Rr = broad, H = 5.2f * rise * (1 - sink), eye = (float) Math.atan2(eye(m, 2), eye(m, 0) - len), full = clamp((t - 5) / 7) * (1 - smooth((t - CALM - 7) / 13)), gone = 1 - smooth((t - dur + 9) / 8);
            // the floor of petals, turning like the storm above it
            if (full > 0.05f) for (int k = 0; k < 9; k++) { float r = 0.9f + 0.75f * k; int n = 13; for (int i = 0; i < n; i++) { float f = i / (n - 1f), a = TAU * rnd(k, 31) - 0.05f * w * (1.4f - 0.09f * k) - 2.7f * f; X[i] = len + cos(a) * r * (1 - 0.14f * f); Z[i] = sin(a) * r * (1 - 0.14f * f); Y[i] = G; } for (int i = 0; i < n; i++) { float f = i / (n - 1f), c = (X[i] - len) / r, s = Z[i] / r; for (int q = 0; q < 2; q++) node(m, X[i] + c * (q == 0 ? -0.55f : 0.55f), G + 0.012f + 0.003f * k, Z[i] + s * (q == 0 ? -0.55f : 0.55f), q == 0 ? 0.7515f : 0.8735f, r * 0.35f * f + 0.1f * k, alpha(k % 3 == 0 ? LILAC : PINK, full * 0.95f * smooth(f * 5) * smooth((1 - f) * 5))); } m.net(OWN, false, 2); }
            // inside it is violet: a wall of dark wind at the back, dragged into streaks
            float in = smooth((t - 9) / 7) * (1 - smooth((t - CALM - 1) / 9)); if (in > 0.05f) for (int k = 0; k < 4; k++) { int n = 17; for (int i = 0; i < n; i++) { float f = i / (n - 1f), a = eye + PI + 1.65f * (2 * f - 1), hi = H * (k + 1.25f) / 4, lo = H * k / 4 - 0.1f; for (int q = 0; q < 2; q++) node(m, len + cos(a) * (Rr - 0.7f - 0.1f * k), G + (q == 0 ? lo : hi), sin(a) * (Rr - 0.7f - 0.1f * k), q == 0 ? 0.632f : 0.744f, 0.6f * f + 0.012f * w * (1 + 0.3f * k) + 0.3f * k, alpha(blend(NIGHT, k > 1 ? 0xFF8A72C4 : VIOLET, (k + q) / 4f), in)); } m.net(OWN, false, 2); }
            int slots = 26; float step = TAU / slots, spin = -0.045f * w; int far = Math.round((eye + PI - spin) / step);
            // the bank, from the far side to the near one: two courses of heaps and a crest that boils over
            for (int j = 0; j < slots; j++) {
                int o = (j + 1) / 2 * (j % 2 == 0 ? -1 : 1), id = Math.floorMod(far + o, slots); float a = spin + (far + o) * step + 0.10f * sin(id * 2.3f), side = Math.abs(o) / (float) (slots / 2), late = clamp((t - 4 - 6 * rnd(id, 41)) / 7), open = tear(a, eye, t), r = Rr + 0.5f * (rnd(id, 42) - 0.5f), bump = 0.8f + 0.4f * rnd(id, 43);
                if (j == slots * 6 / 10) inside(m, t, w, len, eye, in);
                for (int c = 0; c < 3; c++) { if (side < 0.45f && c == 0) continue; float h = (c == 0 ? 0.10f : c == 1 ? 0.48f : 0.86f) * H * bump * late * (1 - open * (c == 0 ? 0.6f : 0.95f)), half = (c == 0 ? 1.15f : c == 1 ? 1.45f : 1.25f) * (0.85f + 0.4f * rnd(id, 44 + c)) * (0.4f + 0.6f * late) * (1 - (c > 0 ? 0.6f : 0.45f) * open), full2 = full * (c > 0 ? 1 - smooth(open * 1.5f - 0.3f) : 1); int top = c == 2 ? LIGHT : c == 1 ? PINK : 0xFFE9BBD8, low = c == 2 ? PINK : c == 1 ? LILAC : DUSK;
                    puff(m, len + cos(a) * r, G + (c == 0 ? Math.max(0.35f, 0.66f * half - 0.3f * h) : 0.35f) + h + 0.12f * sin(0.2f * t + id), sin(a) * r, half, 0.5f * (rnd(id, 47 + c) - 0.5f) - 0.02f * w * (c - 1), id * 3 + c, top, low, full2); }
            }
            // rivers that run round the bank and shoot off its rim, thin and pale
            for (int k = 0; k < 7; k++) { int n = 15; boolean out = k > 3; float a0 = TAU * rnd(k, 51) - w * (0.05f + 0.02f * rnd(k, 52)) , y0 = 0.4f + (H - 0.6f) * ((k * 0.62f) % 1), on = full * clamp((t - 10 - 2 * k) / 6); for (int i = 0; i < n; i++) { float f = i / (n - 1f), a = a0 + (out ? 1.5f : 2.0f) * f, r = Rr + 0.75f + (out ? 1.9f * f * f + 0.35f * sin(9 * f + k) : 0.25f * sin(5 * f + k)); X[i] = len + cos(a) * r; Z[i] = sin(a) * r; Y[i] = G + y0 + (out ? 1.7f * f * f : 0.5f * sin(4 * f + k)) + 0.3f * sin(0.15f * t + 3 * f); if (tear(a, eye, t) > 0.3f && !out) on *= 0.80f; } river(m, n, out ? 0.42f : 0.60f, out ? 0.12f : 0.5f, out ? 2.2f : 2.6f, 0.05f * w, LIGHT, PINK, on); }
            // the doubles: they come out of the bank, fly round and over it, dive in, and burst when they are struck
            for (int k = 0; k < 4; k++) { float per = 46, first = 15 + 11 * k, q = t - first; int turn = (int) Math.floor(q / per); q -= turn * per; if (t < first || first + turn * per > CALM - 24) continue; float f = q / per, side = k % 2 == 0 ? 1 : -1, a = eye + side * (own ? 1.25f : 1.45f) - side * 2.0f * smooth(f * 1.15f) + 0.25f * (k - 1.5f), r = mix(Rr + 1.0f, 2.3f, smooth((f - 0.55f) / 0.35f)), y = G + mix(1.6f + 0.5f * k, 4.2f, smooth(f / 0.35f)) * (1 - smooth((f - 0.55f) / 0.4f)) + 0.5f, z = sin(a) * r, x = len + cos(a) * r, heading = a - side * PI / 2 - side * 0.9f * smooth((f - 0.5f) / 0.3f), come = 1.35f * (1 - smooth(q / 9)), go = 1.35f * smooth((q - 37) / 9);
                twin(m, x, y - G, z, heading, Math.max(come, go), t, k * 5 + turn); if (go > 0) burst(m, x, y + 0.9f, z, q - 38, 1.5f, 16, 8, 300 + k * 7); 
                if (come <= 0 && go < 1) { int n = 9; for (int i = 0; i < n; i++) { float g = 0.55f * (1 - i / (n - 1f)), ff = Math.max(0.02f, f - 0.28f * (1 - i / (n - 1f))), aa = eye + side * (own ? 1.25f : 1.45f) - side * 2.0f * smooth(ff * 1.15f) + 0.25f * (k - 1.5f), rr = mix(Rr + 1.0f, 2.3f, smooth((ff - 0.55f) / 0.35f)); X[i] = len + cos(aa) * rr; Z[i] = sin(aa) * rr; Y[i] = G + mix(1.6f + 0.5f * k, 4.2f, smooth(ff / 0.35f)) * (1 - smooth((ff - 0.55f) / 0.4f)) + 1.1f - 0.3f * g; } river(m, n, 0.06f, 0.34f, 1.3f, 0.06f * t, LIGHT, PINK, 0.95f); } }
            // large petals: drawn round the bank in front, and past him from behind
            for (int i = 0, n = m.some(150, 60); i < n; i++) { float per = 30 + 24 * rnd(i, 61), f = (w / per + rnd(i, 62)) % 1, a = TAU * rnd(i, 63) - 0.05f * w - 1.6f * f, r = Rr + 1.0f + 1.9f * rnd(i, 64) - 1.5f * f, l = (0.20f + 0.24f * rnd(i, 65) * rnd(i, 66)) * smooth(f * 7) * smooth((1 - f) * 7) * clamp((t - 6 - 5 * rnd(i, 67)) / 4), y = G + 0.2f + (0.6f + 4.6f * rnd(i, 68)) * (1 - 0.3f * f), q = (t - CALM - 10 * rnd(i, 69)) / (9 + 8 * rnd(i, 70)); if (q > 0) { l = 0.28f; y = mix(y, G, Math.min(1, q * q)); if (q >= 1) { lies(m, len + cos(a) * r, sin(a) * r, i, l * gone); continue; } } leaf(m, len + cos(a) * r, y, sin(a) * r, sin(a), 0.4f * sin(0.2f * t + i), -cos(a), 0.3f * w + i, l, i); }
            for (int i = 0; i < 60; i++) { float a = TAU * rnd(i, 81), r = (broad + 1.6f) * (float) Math.sqrt(rnd(i, 82)); lies(m, len + cos(a) * r, sin(a) * r, 7 * a, 0.26f * smooth((t - 20 - 2 * i) / 4) * gone); }
        }
        /** What is to be seen inside: violet and pink wind across the foes, great pale petals, and figures that are only petals. */
        static void inside(MagicMesh m, float t, float w, float len, float eye, float in) {
            if (in <= 0.05f) return;
            for (int k = 0; k < 3; k++) { float q = (t - 30 - 17 * k) % 51, a = eye + 1.0f * (k - 1) + 0.5f, r = 4.6f - 0.4f * k, form = smooth(q / 10) * (1 - smooth((q - 26) / 10)); if (t < 30 + 17 * k || t > CALM - 4 || form < 0.05f) continue; shape(m, len + cos(a + PI) * r + 0.03f * q * sin(a), sin(a + PI) * r - 0.03f * q * cos(a), a, form, t, k); }
            for (int k = 0; k < 5; k++) { int n = 14; float a0 = TAU * rnd(k, 91) - 0.10f * w, r0 = 2.6f + 0.75f * k, y0 = G + 0.4f + 0.75f * k; for (int i = 0; i < n; i++) { float f = i / (n - 1f), a = a0 - 2.6f * f; X[i] = len + cos(a) * r0; Z[i] = sin(a) * r0; Y[i] = y0 + 0.5f * sin(a + k) + 0.4f * f; } river(m, n, 0.10f, k % 2 == 0 ? 0.30f : 0.20f, 1.8f, 0.10f * w, k % 2 == 0 ? PINK : 0xFFA98ED6, k % 2 == 0 ? LILAC : VIOLET, in * 0.9f); }
            for (int i = 0, n = m.some(70, 30); i < n; i++) { float a = TAU * rnd(i, 95) - 0.09f * w * (0.8f + 0.5f * rnd(i, 96)), r = 1.2f + 4.6f * rnd(i, 97), l = (0.18f + 0.22f * rnd(i, 98)) * in; leaf(m, len + cos(a) * r, G + 0.2f + 4.0f * rnd(i, 99) + 0.3f * sin(0.2f * t + i), sin(a) * r, sin(a), 0.3f * sin(i), -cos(a), 0.4f * w + i, l, i); }
        }
        /** A figure made of nothing but petals: head, body, arms, legs, loosely heaped; it raises its arms. */
        static void shape(MagicMesh m, float x, float z, float a, float form, float t, int salt) { shape(m, x, 0, z, a, form, t, salt); }
        static void shape(MagicMesh m, float x, float y0, float z, float a, float form, float t, int salt) {
            float sx = -sin(a), sz = cos(a), lift = 0.5f + 0.5f * sin(0.12f * t + salt); for (int i = 0, n = m.some(48, 32); i < n; i++) { int p = i % 8; float r1 = rnd(i, 111 + salt) - 0.5f, r2 = rnd(i, 112), s = 0, h; if (p == 0) { h = 1.50f + 0.42f * r2; s = 0.40f * r1; } else if (p < 4) { h = 0.72f + 0.72f * r2; s = 0.44f * r1; } else if (p < 6) { float g = p == 4 ? 1 : -1; s = g * (0.30f + 0.55f * r2 * (0.4f + 0.6f * lift)); h = 1.36f + r2 * (0.75f * lift - 0.45f) + 0.10f * r1; } else { s = (p == 6 ? 0.13f : -0.13f) + 0.18f * r1; h = 0.74f * r2; }
                float far = 1.6f * (1 - form) * (0.4f + rnd(i, 113)), b = TAU * rnd(i, 114); leaf(m, x + sx * s + far * cos(b), G + 0.1f + y0 + h + 0.6f * (1 - form) * rnd(i, 115), z + sz * s + far * sin(b), sx * r1 + 0.2f * cos(b), -1, sz * r1 + 0.2f * sin(b), a + 0.8f * (r2 - 0.5f), 0.30f * smooth(form * 2), i); }
        }

        // ------------------------------------------------------------------ Petal Step
        static final float STRUCK = 17;
        /** How far he gets: nine blocks, or to the wall. */
        static float D = 9;
        static float way(float t) { return D * ease((t - 2) / 5); }
        /** Petals pour nine blocks along the ground under him. Where he stood he still seems to stand; whoever strikes it strikes petals. */
        static void step(MagicMesh m, float t, float dur, float len) {
            boolean own = Math.abs(eye(m, 0) - way(t)) < 1 && Math.abs(eye(m, 2)) < 1 && Math.abs(eye(m, 1)) < 1; float at = way(t), gone = 1 - smooth((t - dur + 7) / 6), dry = smooth((t - 9) / 9), head = Math.min(D + 1.6f, at + 1.0f), tail = Math.max(0.5f, (D + 0.4f) * smooth((t - 5) / 11));
            // what stays behind
            if (t > 1.2f && t < STRUCK + 13 && (!own || at > 1.7f)) { twin(m, 0, 0, 0, 0.1f, 1.35f * smooth((t - STRUCK) / 11), t, 77); burst(m, 0, -0.55f, 0, t - STRUCK, 1.7f, 60, 26, 500); }
            // the pour: three rivers low over the ground, one inside the other, ragged at the head
            if (head - tail > 0.6f && dry < 1) for (int k = 0; k < 5; k++) { int n = 18; float s = k == 0 ? 0 : k % 2 == 0 ? -1 : 1, h = head - 0.5f * k * 0.6f, l = tail + 0.35f * k; if (own && k == 0 || h - l < 0.8f) continue; for (int i = 0; i < n; i++) { float f = i / (n - 1f), e = sin(PI * Math.min(1, f * 1.1f)); X[i] = mix(l, h, f); Z[i] = s * (k > 2 ? 0.95f : 0.50f) * e + 0.18f * sin(6 * f - 0.6f * t + 2 * k); Y[i] = G + (k == 0 ? 0.75f : k > 2 ? 0.35f : 0.95f) + 0.35f * e * (k % 2) + 0.14f * sin(8 * f + k - 0.5f * t); } river(m, n, 0.40f, k == 0 ? 0.95f : 0.62f, 2.6f, 0.20f * t + 0.3f * k, k < 3 ? LIGHT : PINK, k == 0 ? LILAC : PINK, clamp((t - 1.5f) / 1.5f) * (1 - dry)); }
            for (int i = 0; i < 9; i++) { float born = 2 + 0.55f * i, q = (t - born) / 11, x = way(born) - 0.3f; if (q <= 0 || q >= 1) continue; float s = i % 2 == 0 ? 1 : -1; if (own && i > 4) continue; puff(m, x, G + 0.45f + 0.35f * q, s * (0.55f + 0.9f * ease(q)), (0.55f + 0.35f * rnd(i, 511)) * (0.6f + 0.6f * ease(q)), i + q, i, LIGHT, LILAC, smooth(q * 8) * (1 - q * q)); }
            for (int i = 0, n = m.some(170, 74); i < n; i++) { float late = 4.5f * rnd(i, 521), q = (t - 8 - late) / (9 + 9 * rnd(i, 522)), s = (rnd(i, 523) - 0.5f) * 2.9f, x = way(Math.max(0, t - 0.3f * late)) + 2.6f * smooth((t - 5) / 7) * rnd(i, 525) - 1.3f * rnd(i, 526), y = G + 0.15f + 1.8f * rnd(i, 524); if (t < 1.4f + 0.5f * late) continue; if (own && Math.abs(s) < 0.75f) s = s < 0 ? s - 0.75f : s + 0.75f; if (q >= 1) { lies(m, x, s, i, 0.24f * gone); continue; } if (q > 0) y = mix(y, G, q * q); leaf(m, x, y, s, 1, 0.2f * sin(t + i) - Math.max(0, q), 0.3f * sin(i), 0.4f * t + i, 0.27f * smooth((t - 1.4f - 0.5f * late) / 2) * (own ? smooth((len(x - at, y, s) - 0.8f) / 1.4f) : 1), i); }
            // where he comes to a stand the pour splits and runs out to both sides of him
            float open = ease((t - 6) / 8), ebb = smooth((t - 12) / 11); if (open > 0 && ebb < 1) for (int k = 0; k < 4; k++) { int n = 12; float s = k % 2 == 0 ? 1 : -1, far = 1 + 0.35f * (k / 2); for (int i = 0; i < n; i++) { float f = i / (n - 1f) * open; X[i] = D + 0.7f + 0.4f * (k / 2) + 2.6f * f * far - 0.7f * f * f; Z[i] = s * (0.45f + 2.5f * f * f * far); Y[i] = G + 0.35f + (0.9f + 0.5f * (k / 2)) * sin(PI * 0.75f * f) * (1 - 0.7f * ebb) + 0.1f * sin(6 * f + k); } river(m, n, 0.42f, 0.24f, 3.2f, 0.14f * t, k < 2 ? LIGHT : PINK, k < 2 ? PINK : LILAC, 1 - ebb); }
        }
        // ------------------------------------------------------------------ for the veil
        /** A false image that runs out of the veil at angle a, born at the tick it starts, and bursts five blocks on. */
        static void decoy(MagicMesh m, float a, float t, int salt) {
            if (t <= 0 || t > 44) return; float r = 1.6f + 0.21f * Math.min(t, 26), fall = Math.max(1.35f * (1 - smooth(t / 7)), 1.35f * smooth((t - 27) / 10)), x = cos(a) * r, z = sin(a) * r;
            twin(m, x, 0, z, a, fall, t, salt); burst(m, x, G + 1, z, t - 28, 1.5f, 14, 8, 540 + salt);
            int n = 9; for (int i = 0; i < n; i++) { float b = mix(Math.max(1.2f, r - 2.6f), r, i / (n - 1f)); X[i] = cos(a) * b; Z[i] = sin(a) * b; Y[i] = G + 0.35f + 0.1f * sin(2 * b + 0.3f * t); } river(m, n, 0.10f, 0.45f, 1.3f, 0.1f * t, LIGHT, LILAC, clamp(t / 4) * (1 - smooth((t - 24) / 8)));
        }
        /** The low bank of petals that rolls round the hidden mage; half of it only, so that the far one is drawn first. Two rivers bind the heaps together. */
        static void bank(MagicMesh m, float t, float on, boolean near, boolean own) {
            if (on < 0.05f) return; float eye = (float) Math.atan2(eye(m, 2), eye(m, 0)), spin = 0.03f * t, step = TAU / 22; int far = Math.round((eye + PI - spin) / step);
            for (int j = near ? 11 : 0; j < (near ? 22 : 11); j++) { int o = (j + 1) / 2 * (j % 2 == 0 ? -1 : 1), id = Math.floorMod(far + o, 22); float a = spin + (far + o) * step, r = 2.7f + 1.3f * rnd(id, 561), half = (0.40f + 0.24f * rnd(id, 563)) * (0.5f + 0.5f * on), h = 0.60f * half + 0.10f * rnd(id, 562) + 0.03f * sin(0.13f * t + id); puff(m, cos(a) * r, G + h, sin(a) * r, half, 0.4f * (rnd(id, 564) - 0.5f), id, id % 3 == 0 ? PINK : LIGHT, id % 3 == 0 ? DUSK : LILAC, on); }
        }
    }

    static final class Doubles {
        private static final float G = -1.45f, TAU = 6.2832f, PI = 3.1416f;
        private static final int LIGHT = 0xFFFBE3EE, PINK = 0xFFF3CBDF;
        private Doubles() { }

        /** 1.35 = nothing but petals, 0 = whole: he closes from the tick on, and goes to pieces from the tick off. */
        private static float whole(float t, float on, float off) { return Math.max(1.35f * (1 - smooth((t - on) / 5)), 1.35f * smooth((t - off) / 9)); }
        static void stand(MagicMesh m, float x, float y, float z, float yaw, float t, float on, float off, int salt) {
            if (t < on || t > off + 9) return; twin(m, x, y, z, yaw, whole(t, on, off), t, salt); Illusion.burst(m, x, G + y + 1, z, t - off - 1, 1.4f, 26, 12, 600 + salt);
        }
        /** A river of petals out of a double's hand; it never gets to the foe. */
        private static void false1(MagicMesh m, float x, float z, float len, float t, float at, float bow) {
            float q = t - at, end = 1 - smooth((q - 6) / 6); if (q <= 0.3f || end <= 0) return; float head = 0.80f * ease(q / 5), tail = 0.62f * smooth((q - 2) / 8); int n = 14; if (head - tail < 0.05f) return;
            for (int i = 0; i < n; i++) { float f = mix(tail, head, i / (n - 1f)); X[i] = mix(x + 0.6f, len, f); Z[i] = z * (1 - f) + bow * sin(PI * f); Y[i] = -0.15f + 1.0f * sin(PI * f) + 0.05f * sin(9 * f + t); } Illusion.river(m, n, 0.05f, 0.30f, 1.8f, 0.12f * t, LIGHT, PINK, end); Illusion.burst(m, mix(x + 0.6f, len, 0.8f), 0.4f, bow * 0.59f + z * 0.2f, q - 5, 1.0f, 18, 10, 640 + (int) (z * 9));
        }
        private static float to(float x, float z, float len) { return (float) Math.atan2(-z, len - x); }

        /** The first book of pages, by its own numbers. */
        static void basic(MagicMesh m, int spell, float t, float dur, float len) {
            switch (spell) {
                // Strike: another of him steps out to the left and throws the same throw; only one of the two petals cuts
                case 0 -> { stand(m, 0.3f, 0, -1.9f, to(0.3f, -1.9f, len), t, 0.6f, 12, 11); false1(m, 0.3f, -1.9f, len, t, 2.5f, -0.5f); }
                // Stream: one on either side of him
                case 1 -> { for (int s = -1; s < 2; s += 2) { stand(m, 0.4f, 0, 2.2f * s, to(0.4f, 2.2f * s, len), t, 0.6f, 15 + 2 * s, 14 + s); false1(m, 0.4f, 2.2f * s, len, t, 2.5f, 1.2f * s); } }
                // Fan: two run out behind the crest and go to pieces when it breaks
                case 2 -> { for (int s = -1; s < 2; s += 2) { float a = 0.55f * s, r = Math.max(0.8f, Basic.surf(a, t) - 1.7f); stand(m, r * cos(a), 0, r * sin(a), a, t, 2.4f, 15 + s, 18 + s); } }
                // Snare: three figures of petals walk round the bud, hand up, and are gone when it opens
                case 3 -> { for (int k = 0; k < 3; k++) { float a = 0.045f * t + TAU * k / 3, form = smooth((t - 11 - 3 * k) / 10) * (1 - smooth((t - Basic.OPENS + 5) / 9)); if (form > 0.05f) Illusion.shape(m, len + 2.6f * cos(a), 0.05f * Math.abs(sin(0.4f * t + k)), 2.6f * sin(a), a + PI, form, t, 20 + k); } }
                default -> { }
            }
        }
        /** The second book of pages, by its own numbers. */
        static void more(MagicMesh m, int spell, float t, float dur, float len) {
            switch (spell) {
                // Grove: he stands between the trees, now here, now there
                case 0 -> { for (int j = 0; j < 4; j++) { float a = 0.6f + PI / 4 + PI / 2 * (j * 3 % 4) + 0.2f, x = len + 5.2f * cos(a), z = 5.2f * sin(a), on = 24 + 24 * j; stand(m, x, 0, z, (float) Math.atan2(-z, len - x), t, on, on + 25, 40 + j); } }
                // Spring: he is still standing where he jumped off
                case 2 -> { if (len(eye(m, 0), eye(m, 1), eye(m, 2)) > 1.6f) stand(m, 0, 0, 0, 0.1f, t, -9, 26, 45); }
                // Lance: another of him thrusts with him
                case 3 -> { stand(m, 0.2f, 0, -1.8f, to(0.2f, -1.8f, len), t, 0.6f, 13, 48); false1(m, 0.2f, -1.8f, len, t, 3, -0.4f); }
                // Cyclone: he turns in three places at once
                case 4 -> { for (int k = 0; k < 2; k++) { float a = 2.2f + 1.9f * k, turn = TAU * smooth((t - 2) / 12); stand(m, 3.0f * cos(a), 0, 3.0f * sin(a), -turn + a, t, 1, 17 + 3 * k, 50 + k); } }
                // Rain: he walks through it, again and again, and is gone
                case 6 -> { for (int k = 0; k < 3; k++) { float on = 12 + 22 * k, q = t - on, s = k % 2 == 0 ? 1 : -1; stand(m, len - 2.6f + 1.5f * k, 0, s * (-3.6f + 0.16f * q), s * PI / 2, t, on, on + 30, 60 + k); } }
                // Ten Thousand Petals: four of him ride on the sea; one after the other they go before the blow
                case 7 -> { for (int k = 0; k < 4; k++) { float a = 0.75f + PI / 2 * k + 0.004f * t, r = 6.2f; stand(m, r * cos(a), 0.55f + 0.18f * sin(0.12f * t + 2 * k), r * sin(a), a + PI, t, 46 + 7 * k, 92 + 9 * k, 70 + k); } }
                default -> { }
            }
        }
    }

    /** The caster once more, and the four pages that need to know who he is, how he stands and who is there. */
    static final class Likeness {
        private static final float G = -1.45f, TAU = 6.2832f, PI = 3.1416f, PX = 0.9375f / 16;
        private static final int LIGHT = 0xFFFBE3EE, PINK = 0xFFF3CBDF, PALE = 0xFFFFF3EE;
        private Likeness() { }

        /** When each limb goes, head, body, right and left arm, right and left leg: 0 to 1 of the way to petals. */
        private static final float[] GOES = {0.22f, 0.52f, 0.34f, 0.42f, 0.70f, 0.78f};
        /** The caster once more, whole and in his own skin, his feet y0 over the ground. fall 0 = whole; up to 1.35 his limbs go one by one, head first, each under a cloud of petals; the other way round he comes. */
        static void twin(MagicMesh m, float x, float y0, float z, float a, float fall, float t, int salt) {
            float k = clamp(fall / 1.35f); if (k >= 1) return; if (!SITE.caster) { Illusion.shape(m, x, y0, z, a, 1 - k, t, salt); return; }
            int parts = 0; for (int i = 0; i < 6; i++) if (k < GOES[i]) parts |= 1 << i; if (parts != 0) CasterDouble.draw(m, x, G + y0 + up, z, a, -1, parts, true); if (k <= 0) return;
            float sx = -sin(a), sz = cos(a), fx = cos(a), fz = sin(a), far = 0.9f * Math.max(0, k - 0.45f), l = 0.34f * smooth(k * 7) * smooth((1 - k) * 3); for (int i = 0, n = m.some(48, 30); i < n; i++) {
                int p = i % 6; float r1 = rnd(i, 1111 + salt) - 0.5f, r2 = rnd(i, 1112 + salt), b = TAU * rnd(i, 1113), side = p < 2 ? 0 : (p % 2 == 0 ? 1 : -1) * (p < 4 ? 0.36f : 0.13f), h = p == 0 ? 1.45f + 0.45f * r2 : p == 1 ? 0.75f + 0.65f * r2 : p < 4 ? 0.70f + 0.70f * r2 : 0.70f * r2, s = side + (p == 0 ? 0.55f : 0.34f) * r1, f = (i % 4 < 2 ? 0.20f : -0.20f) * (p == 0 ? 1.4f : 1);
                Illusion.leaf(m, x + sx * s + fx * f + far * cos(b), G + 0.05f + y0 + h - 0.5f * far * rnd(i, 1114), z + sz * s + fz * f + far * sin(b), sx * r1 + 0.3f * cos(b), -0.8f, sz * r1 + 0.3f * sin(b), a + 0.9f * (r2 - 0.5f) + 3 * k, l, i); }
        }

        // ---- who is there. Without a game: one foe eight blocks ahead, one friend five blocks to the side
        private static float hx, hy, hz;
        private static int there() { return SITE.foes < 0 ? 1 : SITE.foes; }
        /** The middle of the one with the number i, in the drawing's own heights. */
        private static void at(int i, float ox, float oz) { if (SITE.foes < 0) { hx = ox; hy = G + 1; hz = oz; } else { hx = SITE.x[i]; hy = SITE.y[i] + 0.6f * SITE.high[i] - up; hz = SITE.z[i]; } }
        /** The nearest one that is no friend; -1 = nobody. */
        private static int nearest(float x, float z) { int o = -1; float best = 1e9f; for (int i = 0; i < there(); i++) { if (SITE.foes >= 0 && SITE.friend[i]) continue; at(i, 8, 0); float d = (hx - x) * (hx - x) + (hz - z) * (hz - z); if (d < best) { best = d; o = i; } } return o; }

        // ---- Clones of the Beautiful Me
        private static float cx, cyy, cz, ca;
        /** Where the double k is at t: three places, turning as the server turns them, 0.12 rad a tick; before him they fly higher and further out, over the line of sight. */
        private static void station(int k, float t) { float round = 0.12f * t + TAU * k / 3; ca = round + 0.06f * sin(2 * round); float look = SITE.caster ? SITE.body + SITE.head : 0, front = (float) Math.pow(clamp(cos(ca - look)), 1.5f), out = (3.0f + 1.3f * front) * ease((t - 4) / 8); cx = cos(ca) * out; cz = sin(ca) * out; cyy = (0.28f + 1.45f * front + 0.12f * sin(0.2f * t + 2 * k)) * smooth((t - 6) / 8); }
        /** Three of him step out of his own body and take off. Which is he? They circle him and throw petals every half second at whoever is nearest to each. One after the other is struck, goes to pieces in petals, and closes again further on. */
        private static void clones(MagicMesh m, float t, float dur) {
            boolean own = own(m); float parted = dur - 24; if (t < 4) return;
            for (int k = 0; k < 3; k++) {
                float end = parted + 3 * k, hit = 53 + 35 * k, w = hit + 105 * (float) Math.floor((t - hit) / 105), broke = t < hit || w > end - 30 ? 0 : 1.35f * smooth((t - w) / 9) * (1 - smooth((t - w - 13) / 9)), fall = Math.max(broke, 1.35f * smooth((t - end) / 12)), q = t % 10;
                station(k, t); float x = cx, y = cyy, z = cz, way = ca + PI / 2; int foe = nearest(x, z); float face = foe < 0 ? way : (float) Math.atan2(hz - z, hx - x);
                int n = 12; for (int i = 0; i < n; i++) { station(k, Math.max(4, t - 9.5f * (1 - i / (n - 1f)))); X[i] = cx; Y[i] = G + cyy + 0.45f + 0.10f * sin(0.9f * i + 0.3f * t); Z[i] = cz; } Illusion.river(m, n, 0.05f, 0.42f, 1.7f, 0.10f * t, LIGHT, PINK, clamp((t - 6) / 5) * (1 - smooth((t - end) / 6)) * (broke > 0.4f ? 0.5f : 1));
                if (!own || t > 8.5f) twin(m, x, y, z, face, fall, t, k * 9 + 3); if (broke > 0) Illusion.burst(m, x, G + y + 1, z, t - w - 0.5f, 1.7f, 46, 22, 400 + 9 * k); Illusion.burst(m, x, G + y + 0.9f, z, t - end - 3, 1.3f, 34, 18, 430 + 9 * k);
                for (int i = 0, c = m.some(20, 10); i < c && t > 8 && t < end; i++) { float f = (t / (13 + 8 * rnd(i, 441)) + rnd(i, 442)) % 1, b = TAU * rnd(i, 443); station(k, Math.max(4, t - 11 * f)); Illusion.leaf(m, cx + 0.55f * cos(b), Math.max(G + 0.03f, G + cyy + 1.7f * rnd(i, 444) - 0.8f * f), cz + 0.55f * sin(b), sin(ca), -0.4f, -cos(ca), 0.3f * t + i, 0.21f * smooth(f * 6) * smooth((1 - f) * 5), i); }
                station(k, t - q); float ax = cx + 0.6f * cos(face), ay = G + cyy + 1.3f, az = cz + 0.6f * sin(face); if (foe >= 0 && t - q > 9 && t - q < parted && fall < 0.3f) { at(foe, 8, 0); for (int i = 0; i < 7; i++) { float f = (q - 0.4f - 0.25f * (i % 4)) / 4.6f; if (f <= 0 || f >= 1) continue; int v = i + 8 * (k + 3 * ((int) (t / 10) % 7)); float bend = ((rnd(v, 453) - 0.5f) * 1.6f + (k % 2 == 0 ? -0.5f : 0.5f)) * sin(PI * f), dx = hx - ax, dz = hz - az, d = Math.max(0.5f, len(dx, 0, dz)); Illusion.leaf(m, mix(ax, hx, f) - dz / d * bend, mix(ay, hy + 0.7f * (rnd(v, 451) - 0.5f), f), mix(az, hz, f) + dx / d * bend, dx, hy - ay, dz, 1.2f * t + i, 0.36f, i); }
                    int id = (int) (t / 10) * 3 + k; if (t - q > 14) sliver(m, hx, hy + 0.5f * (rnd(id, 231) - 0.5f), hz + 0.3f * (rnd(id, 232) - 0.5f), PI * rnd(id, 233), 0.9f, (q - 4.4f) / 4); }
            }
            for (int i = 0, n = m.some(90, 44); i < n && t < 18; i++) { int k = i % 3; float q = (t - 2.5f - 5 * rnd(i, 461)) / 9, b = TAU * rnd(i, 462); if (q <= 0 || q >= 1) continue; station(k, 13); float x = mix(0.3f * cos(b), cx, ease(q)), z = mix(0.3f * sin(b), cz, ease(q)); if (own && len(x, 0, z) < 1.2f) continue; Illusion.leaf(m, x + 0.3f * sin(4 * q + b), G + 0.1f + 1.8f * rnd(i, 463) + 0.4f * sin(PI * q), z + 0.3f * cos(4 * q + b), cx, 0.2f, cz, 5 * q + i, 0.27f * smooth(q * 6) * smooth((1 - q) * 4), i); }
        }

        // ---- Dance of 100 Million Cherry Blossoms
        private static final float SPEED = 1.5f;
        private static float DANCED, slope, side;
        private static float swing(float t) { return 0.45f * sin(0.2f * t); }
        /** Where the stream k (0 .. 4) is at the distance s: it left the fan s / 1.5 ticks ago, the way the fan pointed then. */
        private static void ray(float k, float s, float t) { float a = side + swing(Math.max(0, t - s / SPEED)) + (k - 2) * 0.16f, f = clamp((s - 2) / 9), o = Math.abs(k - 2); gx = s * cos(a); gz = s * sin(a); gy = mix(-0.55f, o < 0.5f ? -0.60f : o < 1.5f ? 0.55f : -0.95f, f) + 0.22f * sin(0.7f * s - 0.6f * t + 2 * k) * f - slope * s; }
        /** The Dance: a great fan of dark ribs and paper opens in his hand. He swings it from side to side, and with every swing five dense streams of petals leave it and whip over the field like ribbons, the foe is cut by each. Then the fan snaps shut and the last petals come down. */
        private static void dance(MagicMesh m, float t, float dur) {
            DANCED = dur - 22; side = SITE.caster ? SITE.body + SITE.head : 0; slope = SITE.caster ? clamp(0.5f + 0.5f * SITE.nod) * 2 - 1 : 0; slope = sin(slope) / Math.max(0.5f, cos(slope)); for (int s = -1; s < 2; s += 2) Doubles.stand(m, -0.5f, 0, 2.6f * s, side - 0.12f * s, t, 3, dur - 30 + 5 * s, 80 + s);
            boolean own = own(m); float s0 = Math.max(2.1f, SPEED * (t - DANCED)), s1 = Math.min(21, SPEED * t + 0.6f), gone = 1 - smooth((t - dur + 7) / 6); 
            if (s1 - s0 > 1) { for (int b = 0; b < 2; b++) for (int k = 0; k < 5; k++) { int n = 21; for (int i = 0; i < n; i++) { ray(k + (b == 0 ? 0.35f : 0), mix(s0, s1, i / (n - 1f)), t - (b == 0 ? 0.8f : 0)); X[i] = gx; Y[i] = Math.max(-1.25f, gy - (b == 0 ? 0.25f : 0)); Z[i] = gz; } gust(m, n, b == 0 ? 0.34f : 0.24f, b == 0 ? 1.05f : 0.80f, (s1 - s0) / 3.0f, (SPEED * t - s0) / 3.0f + 0.37f * k + 0.5f * b, false, b == 0 ? 0xFFDDB4BB : 0xFFFFEEEC, 1); }
                for (int k = 0; k < 6; k++) { float c = 13, q = (t + c * k / 6f) % c / c, h = mix(2.5f, 20, ease(q * 1.3f)), l = mix(2.5f, 17, smooth(q)); int n = 12; if (h > s1 || l < s0) continue; for (int i = 0; i < n; i++) { ray((k * 2.3f) % 4.6f - 0.3f, mix(l, h, i / (n - 1f)), t); X[i] = gx; Y[i] = gy + (k % 2 == 0 ? 0.45f : -0.30f); Z[i] = gz; } gust(m, n, 0.05f, 0.22f, 1.5f, 0, true, INK, 1.05f - 0.8f * q); } }
            for (int i = 0, k = m.some(290, 110); i < k; i++) { float s = 2.2f + (19 * rnd(i, 101) + SPEED * t) % 19, late = t - s / SPEED; if (late < 0 || late > DANCED) continue; ray(i % 5 + 0.9f * (rnd(i, 102) - 0.5f), s, t); float x = gx, y = gy, z = gz; ray(i % 5, s + 0.8f, t); float l = (0.20f + 0.20f * rnd(i, 103)) * smooth((s - 2) / 1.5f) * smooth((21.2f - s) / 2), up = (rnd(i, 104) - 0.5f) * (0.35f + 0.085f * s); petal(m, x, Math.max(-1.35f, y + up), z, gx - x + 0.25f * (rnd(i, 105) - 0.5f), 0.30f * (rnd(i, 106) - 0.5f), gz - z, 0.5f * t + i, l * 1.3f, l * 0.42f, i % 4 == 0); }
            for (int i = 0; i < 44; i++) { float s = 3 + 16 * rnd(i, 111), a = side + 1.5f * (rnd(i, 112) - 0.5f), q = (t - 8 - 74 * rnd(i, 113)) / (7 + 8 * rnd(i, 114)); if (q > 0 && q < 1) petal(m, s * cos(a) - 1.5f * (1 - q), mix(0.3f, -1.40f, q), s * sin(a) + 0.25f * sin(6 * q + i), 1, -0.3f, 0.6f * sin(i), 5 * q + i, 0.26f * smooth(q * 4) * smooth((1 - q) * 5), 0.09f, false); }
            // whoever stands in the fan's reach is cut, again and again
            for (int i = 0; i < there(); i++) { at(i, 8, 0); if (SITE.foes >= 0 && SITE.friend[i]) continue; float a = (float) Math.atan2(hz, hx) - side; a -= TAU * Math.round(a / TAU); if (Math.abs(a) > 0.85f) continue; for (int j = 0; j < 2; j++) { int n = (int) (t / 4) * 2 + j + 9 * i; if (t > 8 && t < DANCED + 8) sliver(m, hx, hy + 0.9f * (rnd(n, 121) - 0.5f), hz + 0.5f * (rnd(n, 122) - 0.5f), 0.5f * (rnd(n, 123) - 0.5f) + (n % 2 == 0 ? 0.3f : 2.8f), 1.1f, t % 4 / 4 - 0.15f * j); } }
            fan(m, t, own);
            for (int i = 0; i < 16; i++) { float q = (t - DANCED - 4 - 0.7f * i) / (12 + 5 * rnd(i, 131)); if (q <= 0 || q >= 1) continue; float a = 1.9f * (rnd(i, 132) - 0.5f), r = 1.6f + 2.2f * rnd(i, 133); petal(m, r * cos(a) + 0.8f * q, mix(1.1f + 0.6f * rnd(i, 134), -1.42f, q), r * sin(a) + 0.35f * sin(7 * q + i), sin(5 * q + i), -0.35f, cos(5 * q + i), 4 * q + i, 0.32f * smooth((1 - q) * 9), 0.11f, true); }
        }
        private static float spread(float t) { return over(clamp((t - 0.5f) / 4)) * (1 - ease((t - DANCED - 5) / 3)); }
        private static float px, py, pz, fx, fy, fz, sx, sz, sy, nx, ny, nz;
        /** A point of the fan: a = 0 middle, 1 and -1 the outer ribs; r along the rib; o off the paper, towards the eye. */
        private static void rib(float a, float r, float o) { float c = cos(1.22f * a), s = sin(1.22f * a); gx = px + (fx * c + sx * s) * r + nx * o; gy = py + (fy * c + sy * s) * r + ny * o; gz = pz + (fz * c + sz * s) * r + nz * o; }
        private static void fan(MagicMesh m, float t, boolean own) {
            float open = spread(t), all = smooth(t * 1.5f) * (1 - smooth((t - DANCED - 14) / 5)), y = side + swing(t) * 1.7f, tilt = own ? -0.20f : 0.98f, rock = 0.30f * cos(0.2f * t) * smooth(t / 6), R = 2.35f * mix(0.55f, 1, open) * all; if (all < 0.05f) return; px = own ? 1.0f : 0.62f; py = own ? -0.72f : -0.25f; pz = own ? 0.45f : 0.36f;
            fx = cos(y) * cos(tilt); fy = sin(tilt); fz = sin(y) * cos(tilt); sx = -sin(y) * cos(rock); sy = sin(rock); sz = cos(y) * cos(rock); nx = fy * sz - fz * sy; ny = fz * sx - fx * sz; nz = fx * sy - fy * sx; if (nx * (eye(m, 0) - px) + ny * (eye(m, 1) - py) + nz * (eye(m, 2) - pz) < 0) { nx = -nx; ny = -ny; nz = -nz; }
            for (int i = 0; i <= 12; i++) { float a = (i / 6f - 1) * Math.max(0.03f, open); for (int j = 0; j < 3; j++) { rib(a, R * (j == 0 ? -0.06f : j == 1 ? 0.45f : 0.97f), i % 2 == 0 ? 0.01f : -0.02f); X[j] = gx; Y[j] = gy; Z[j] = gz; } bough(m, 3, 0.045f, i == 0 || i == 12 ? 0.05f : 0.022f, 140 + i); }
            if (open > 0.05f) { for (int i = 0; i <= 24; i++) { float a = (i / 12f - 1) * open, fold = i % 2 == 0 ? 0.045f : -0.045f, rag = 0.05f * (rnd(i, 151) - 0.5f); boolean hi = i % 2 == 0; for (int j = 0; j < 5; j++) { rib(a, R * (j == 0 ? 0.40f : j == 1 ? 0.43f : j == 2 ? 0.70f : j == 3 ? 0.90f : 0.96f + rag), fold); node(m, gx, gy, gz, .5f, .5f, j < 1 ? INK : j < 3 ? hi ? 0xFFFAF2EA : 0xFFD8C8C2 : j == 3 ? hi ? 0xFFF1CDD1 : 0xFFCFA0AA : hi ? 0xFFC05A72 : 0xFF8E3C52); } } m.net(SOFT, false, 5);
                // painted on it: a branch, and its blossoms
                for (int i = 0; i < 12; i++) { float f = i / 11f; rib((-0.92f + 1.5f * f) * open, R * (0.50f + 0.26f * f + 0.05f * sin(9 * f) + 0.03f * sin(25 * f)), 0.07f); X[i] = gx; Y[i] = gy; Z[i] = gz; } bough(m, 12, 0.062f, 0.018f, 160); for (int j = 0; j < 4; j++) { float f = 0.25f + 0.2f * j; for (int i = 0; i < 4; i++) { rib((-0.92f + 1.5f * f + 0.10f * i) * open, R * (0.50f + 0.26f * f + (j % 2 == 0 ? 0.075f : -0.045f) * i), 0.075f); X[i] = gx; Y[i] = gy; Z[i] = gz; } bough(m, 4, 0.03f, 0.01f, 170 + j); rib((-0.92f + 1.5f * f + 0.30f) * open, R * (0.50f + 0.26f * f + (j % 2 == 0 ? 0.225f : -0.10f)), 0.10f); blossom(m, gx, gy, gz, 0.20f, open, 30 + j); }
                for (int i = 0; i < 27; i++) { float a = (i / 13f - 1) * open, w = 0.25f * sin(0.9f * t + i); rib(a, R * 0.95f, 0.02f); float x = gx, y1 = gy, z = gz; rib(a, R * 1.2f, 0.10f + 0.10f * w); petal(m, x, y1, z, gx - x, gy - y1, gz - z, PI / 2 + 0.6f * w + 0.4f * sin(3 * i), 0.34f + 0.12f * rnd(i, 181), 0.12f, true); } }
        }

        // ---- Blossom Blessing
        /** Hand, forward, up the arm, outwards: right and left. */
        private static final float[][][] ARM = new float[2][4][3];
        private static void put(float[] v, float f, float u, float s, float c, float q, float k) { v[0] = (c * f - q * s) * k; v[1] = u * k; v[2] = (q * f + c * s) * k; }
        /** Where his arms hang now, as {@link CasterDouble} draws them. */
        private static void arms(float t) {
            CastSite o = SITE; boolean known = o.caster; float walk = (known ? o.step : 0.8f * t) * 0.6662f, wide = known ? o.stride : 0.6f, h = 1 - blow(t), c = cos(known ? o.body : 0), q = sin(known ? o.body : 0); h = 1 - h * h * h * h;
            for (int s = 0; s < 2; s++) { float a = (s == 0 ? 1 : -1) * cos(walk) * wide + (s == 0 ? sin(h * PI) * 1.2f : 0) + (known && o.sneaks ? -0.4f : 0), ca = cos(a), sa = sin(a); float[][] A = ARM[s]; put(A[0], 9.4f * sa, 22 - 9.4f * ca - (known && o.sneaks ? 3.2f : 0), s == 0 ? 6 : -6, c, q, PX); A[0][0] += known ? o.cx : 0; A[0][1] += (known ? o.cy : 0) - up; A[0][2] += known ? o.cz : 0; put(A[1], ca, sa, 0, c, q, 1); put(A[2], -sa, ca, 0, c, q, 1); put(A[3], 0, 0, 1, c, q, 1); }
        }
        /** His blow now, 0 to 1; without a game he strikes now and then. */
        private static float blow(float t) { return SITE.caster ? SITE.blow : clamp((t % 20 - 12) / 6) % 1; }
        /** Blessing: petals lay themselves over both fists and forearms like the scales of a gauntlet, tied with a turn of ink; a blossom sits on the knuckles and springs open with each blow, a short dry stroke goes ahead of it. Every step leaves a blossom on the ground. */
        private static void blessing(MagicMesh m, float t, float dur) {
            float off = clamp((t - dur + 16) / 10), gone = 1 - smooth((t - dur + 7) / 6), hit = blow(t), bc = cos(SITE.caster ? SITE.body : 0), bd = sin(SITE.caster ? SITE.body : 0); boolean own = mine(m); arms(t);
            // from his own eyes the arm is the game's own, and moves otherwise: there he sees the strokes, the petals round him and the blossoms under his feet
            for (int s = 0; s < 2 && !own; s++) { float ex = ARM[s][0][0], ey = ARM[s][0][1], ez = ARM[s][0][2]; float blow = s == 0 && hit > 0 ? smooth(hit * 5) * smooth((1 - hit) * 2) : 0;
                for (int i = 0; i < 56; i++) { int row = i / 8, f = i % 8 / 2; float up = 0.02f + 0.088f * row, w = (i % 2 == 0 ? -0.055f : 0.055f) + (row % 2) * 0.03f, on = clamp((t - 3 - 0.9f * row - 3 * rnd(i, 301 + s)) / 4), leave = clamp((off * 10 - 5 * rnd(i, 303)) / 5); if (on <= 0 || leave >= 1) continue; float n0 = f == 0 ? 1 : f == 1 ? -1 : 0, n1 = f == 2 ? 1 : f == 3 ? -1 : 0, far = 0.137f + 1.0f * (1 - ease(on)) + 0.5f * leave; float bx = ex + ARM[s][2][0] * up, by = ey + ARM[s][2][1] * up, bz = ez + ARM[s][2][2] * up, nx = ARM[s][1][0] * n0 + ARM[s][3][0] * n1, ny = ARM[s][1][1] * n0 + ARM[s][3][1] * n1, nz = ARM[s][1][2] * n0 + ARM[s][3][2] * n1, sx = ARM[s][3][0] * n0 + ARM[s][1][0] * n1, sy = ARM[s][3][1] * n0 + ARM[s][1][1] * n1, sz = ARM[s][3][2] * n0 + ARM[s][1][2] * n1, lift = 0.22f + (own ? 0.18f : 0.5f) * blow + 0.05f * sin(0.3f * t + i);
                    scale(m, bx + ARM[s][2][0] * 0.10f + nx * far + sx * w, by + ARM[s][2][1] * 0.10f + ny * far + sy * w - 0.8f * leave * leave, bz + ARM[s][2][2] * 0.10f + nz * far + sz * w, -ARM[s][2][0] + nx * lift, -ARM[s][2][1] + ny * lift, -ARM[s][2][2] + nz * lift, sx, sy, sz, nx, ny, nz, (own ? 0.15f : 0.185f) * smooth(on * 3) * (1 - leave), own ? 0.062f : 0.078f, i); }
                // tied with ink, twice round
                float tie = clamp((t - 10) / 5) * (1 - smooth(off * 2)); if (tie > 0.05f) { int n = 15; for (int i = 0; i < n; i++) { float a = 2.2f + 11 * tie * i / (n - 1f), r = 0.215f, up = 0.44f + 0.12f * i / (n - 1f), c = cos(a) * r, d = sin(a) * r; X[i] = ex + ARM[s][2][0] * up + ARM[s][1][0] * c + ARM[s][3][0] * d; Y[i] = ey + ARM[s][2][1] * up + ARM[s][1][1] * c + ARM[s][3][1] * d; Z[i] = ez + ARM[s][2][2] * up + ARM[s][1][2] * c + ARM[s][3][2] * d; } for (int i = 0; i < n; i++) point(m, X[i], Y[i], Z[i], 0.026f, INK); m.ribbon(SOFT, false, 0, 0.5f); }
                float kn = over(clamp((t - 9) / 5)) * (1 - smooth(off * 2)); blossom(m, ex - ARM[s][2][0] * 0.09f, ey - ARM[s][2][1] * 0.09f, ez - ARM[s][2][2] * 0.09f, (own ? 0.075f : 0.17f) + (own ? 0.05f : 0.20f) * blow, kn * (0.45f + 0.55f * blow), 5 + s); }
            // the blow: a short dry stroke goes ahead of the fist, and petals jump off it
            if (hit > 0) { int n = 10; float h = 0.75f + 1.6f * ease(hit * 2.2f), l = 0.75f + 1.2f * smooth(hit); for (int i = 0; i < n; i++) { float f = mix(l, h, i / (n - 1f)), s = 0.30f * (1.6f - 0.5f * f); X[i] = bc * f - bd * s; Y[i] = -0.18f + (own ? -0.12f : 0) + 0.03f * sin(5 * f); Z[i] = bd * f + bc * s; } gust(m, n, 0.10f, 0.26f, 1.2f, 0, true, INK, 1.1f - 0.9f * hit);
                for (int i = 0; i < 16; i++) { float a = TAU * rnd(i, 312), r = 0.7f * ease(hit) * (0.3f + 0.7f * rnd(i, 313)), f = 1.1f + 0.8f * ease(hit) * rnd(i, 314), s = 0.2f + r * cos(a); petal(m, bc * f - bd * s, -0.2f + r * sin(a), bd * f + bc * s, bc, sin(a), bd, t + i, 0.24f * (1 - hit * hit), 0.08f, true); } }
            // steps: a blossom opens where he has trodden and stays there while he walks on
            float walk = SITE.caster ? SITE.step : 0.8f * t, stride = 4.7156f; int last = (int) Math.floor(walk / stride); for (int i = 0; i < 5; i++) { float back = (walk - (last - i) * stride) * 0.25f, s = (last - i) % 2 == 0 ? 0.14f : -0.14f, k = over(clamp(back * 4)) * (1 - smooth((back - 3.2f) / 1.6f)) * gone * smooth((t - 8) / 6) * (SITE.caster ? smooth(SITE.stride * 5) : 1); for (int j = 0; j < 5 && k > 0.05f; j++) { float a = TAU * j / 5 + i; fallen(m, -bc * back - bd * s + 0.06f * cos(a), -bd * back + bc * s + 0.06f * sin(a), a, 0.30f * k); } }
            for (int i = 0; i < 26; i++) { float f = (0.05f * t + rnd(i, 321)) % 1, a = TAU * rnd(i, 325) + 1.6f * f, r = 0.55f + 0.35f * rnd(i, 324), k = smooth((t - 12) / 4) * (1 - smooth(off * 2)); petal(m, r * cos(a), G + 0.1f + (own ? 0.9f : 1.7f) * f, r * sin(a), -sin(a), 0.5f, cos(a), 0.4f * t + i, 0.20f * k * smooth(f * 6) * smooth((1 - f) * 3), 0.07f, false); }
            edges(m, t, dur, 8, 0.03f, 0);
        }
        /** One petal that lies flat on a side of the arm: along d, across s, facing n. */
        private static void scale(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float sx, float sy, float sz, float nx, float ny, float nz, float l, float w, int i) {
            if (l < 0.02f || nx * (eye(m, 0) - x) + ny * (eye(m, 1) - y) + nz * (eye(m, 2) - z) < -0.05f) return; float lit = 0.55f + 0.45f * ny; for (int r = 0; r < 4; r++) for (int q = 0; q < 3; q++) { float o = q - 1, f = r == 0 ? 0 : r == 1 ? 0.45f : r == 2 ? 0.80f : q == 1 ? 0.90f : 1.0f, h = w * (r == 0 ? 0.35f : r == 1 ? 0.95f : r == 2 ? 1 : 0.45f); int c = r == 0 ? 0xFFB85A72 : r == 1 ? 0xFFE8BAC3 : r == 2 ? 0xFFFBEAE8 : 0xFFFFF8F4; node(m, x + dx * l * f + sx * h * o + nx * 0.012f * (1 - o * o), y + dy * l * f + sy * h * o + ny * 0.012f * (1 - o * o), z + dz * l * f + sz * h * o + nz * 0.012f * (1 - o * o), .5f, .5f, blend(blend(c, 0xFF9C6A7A, 0.55f * (1 - lit)), 0xFFB98A95, q == 2 ? 0.28f : 0.10f * rnd(i, 341))); } m.net(SOFT, false, 3);
        }

        // ---- Scent of Spring
        private static final float[] WAY = {0, 1.05f, -0.85f, 2.45f, -2.2f}, END = {4.0f, 5.0f, 4.6f, 3.9f, 4.4f}, TO = new float[5], FAR = new float[5];
        private static final boolean[] FRIEND = new boolean[5];
        /** The first curls go to the friends who are really there, the others idly to their own places. */
        private static void ends() { int k = 0; float look = SITE.caster ? SITE.body : 0; for (int i = 0; i < SITE.foes && k < 5; i++) if (SITE.friend[i]) { at(i, 0, 0); TO[k] = (float) Math.atan2(hz, hx); FAR[k] = Math.max(1.3f, len(hx, 0, hz)); FRIEND[k++] = true; } for (; k < 5; k++) { TO[k] = look + WAY[k]; FAR[k] = END[k]; FRIEND[k] = SITE.foes < 0 && k < 3; } }
        /** The way of one curl of scent: out of the hand, idly to and fro, then once round whoever stands at its end and up past him. */
        private static void drift(int k, float f, float t) { float g = Math.min(1, f / 0.60f), h = f <= 0.60f ? 0 : (f - 0.60f) / 0.40f, way = k % 2 == 0 ? 1 : -1, ca = cos(TO[k]), sa = sin(TO[k]), b = TO[k] + way * (6.9f * h - PI / 2), q = 0.62f + 0.12f * h; if (h > 0) { gx = FAR[k] * ca + q * cos(b); gz = FAR[k] * sa + q * sin(b); gy = -0.80f + 1.75f * h; return; } float r = mix(0.75f, FAR[k], g), side = way * -0.62f * smooth(g) + (k == 0 ? 0.35f : 1) * (0.75f * sin(4.2f * g + 2 * k) + 0.05f * sin(0.12f * t + 5 * f + k)) * sin(PI * g) * (1 - 0.6f * g); gx = r * ca - side * sa; gz = r * sa + side * ca; gy = -0.25f + 0.35f * sin(5.5f * g + 1.3f * k) * sin(PI * g) * (k == 0 ? -0.8f : 1) - 0.55f * smooth(g); }
        /** Scent: he holds a flowering twig and breathes over it. What you see is the scent itself: a few long pale curls of washed ink that wander off, find his friends, go once round each of them and rise. Where they have passed, blossoms open on the ground. */
        private static void scent(MagicMesh m, float t, float dur) {
            ends(); arms(t); boolean own = mine(m);
            // whoever it reaches is seen three times, blurred in petals
            for (int k = 0, n = 0; k < 5 && n < 2; k++) if (FRIEND[k]) { n++; float form = smooth((t - 20 - 3 * k) / 9) * (1 - smooth((t - 54) / 10)), a = TO[k], r = FAR[k], o = 0.85f * form; if (form > 0.05f) for (int s = -1; s < 2; s += 2) Illusion.shape(m, r * cos(a) - s * o * sin(a), 0, r * sin(a) + s * o * cos(a), a + PI, 0.8f * form, t, 52 + 2 * k + s); }
            float out = smooth((t - dur + 22) / 16), gone = 1 - smooth((t - dur + 7) / 6);
            for (int k = 0; k < 5; k++) { float s1 = ease((t - 5 - 1.5f * k) / 22), s0 = Math.max(own && k == 0 ? 0.42f : 0, 0.95f * smooth((t - 26 - 1.5f * k) / 26)); if (s1 < 0.03f || s0 > s1 - 0.02f) continue;
                // strands that wind round each other like the smoke of an incense stick: washed ink, and one line of dark
                for (int b = 0; b < 5; b++) { int n = 30; for (int i = 0; i < n; i++) { float f = mix(s0, s1, i / (n - 1f)), a = 1.7f * b + 17 * f - 0.10f * t, w = (0.05f + 0.13f * smooth((f - s0) * 5) * (0.5f + 0.5f * sin(9 * f + k))) * (b == 0 ? 0.3f : 1); drift(k, f, t); X[i] = gx + w * 0.6f * sin(a) * cos(a * 0.4f); Y[i] = gy + w * cos(a); Z[i] = gz + w * sin(a); } if (b == 4) gust(m, n, 0.10f, 0.22f, 6, 0.02f * t, false, PALE, 0.55f * (1 - out)); else gust(m, n, b == 0 ? 0.10f : b == 1 ? 0.018f : 0.035f, b == 0 ? 0.17f : b == 1 ? 0.045f : 0.075f, b == 0 ? 2.2f : 4, 0.012f * t, true, b == 0 ? 0xFFF3DDE0 : b == 1 ? 0xFF4A3A44 : b == 2 ? 0xFFFFF8F4 : 0xFFD0A6B0, (b == 0 ? 0.62f : 0.95f) * (1 - out)); }
                // blossoms on the ground, one after the other
                for (int j = 0; j < 6; j++) { float f = 0.12f + 0.16f * j, on = over(clamp((t - 8 - 1.5f * k - 20 * f) / 5)) * gone; drift(k, Math.min(0.98f, f), 0); if (on > 0.05f) for (int q = 0; q < 5; q++) { float a = TAU * q / 5 + j; fallen(m, gx + 0.25f * rnd(j + 6 * k, 621) + 0.05f * cos(a), gz + 0.25f * rnd(j + 6 * k, 622) + 0.05f * sin(a), a, (0.20f + 0.12f * rnd(j + 6 * k, 623)) * on); } }
                // round the friend
                for (int j = 0; j < 9; j++) { float q = ((t - 24 - 1.5f * k) / 20 + rnd(j, 631 + k)) % 1, on = smooth((t - 22 - 1.5f * k) / 5) * (1 - out); if (t < 22) continue; drift(k, 0.62f + 0.36f * q, t); petal(m, gx, gy + 0.1f * sin(j), gz, -gz, 0.6f, gx, 0.3f * t + j, 0.20f * on * sin(PI * q), 0.075f, j % 3 == 0); } }
            // the twig in his hand
            float ex = ARM[0][0][0], ey = ARM[0][0][1], ez = ARM[0][0][2], g = over(clamp((t - 1) / 4)) * (1 - smooth((t - dur + 12) / 6)); if (g > 0.05f) { float s = own ? 0.42f : 1; if (own) { float look = SITE.caster ? SITE.body + SITE.head : 0; ex = 1.05f * cos(look) - 0.52f * sin(look); ez = 1.05f * sin(look) + 0.52f * cos(look); ey = -0.62f; } crook(6, ex, ey, ez, ex + 0.25f * s * g, ey + 0.95f * s * g, ez - 0.12f * s, 0.16f * s, 641); bough(m, 6, 0.045f * s, 0.016f * s, 642); float tx = X[5], ty = Y[5], tz = Z[5], mx = X[3], my = Y[3], mz = Z[3]; for (int j = 0; j < 5; j++) blossom(m, (j < 3 ? tx : mx) + 0.16f * s * (rnd(j, 643) - 0.5f), (j < 3 ? ty : my) + 0.20f * s * (rnd(j, 644) - 0.4f), (j < 3 ? tz : mz) + 0.22f * s * (rnd(j, 645) - 0.5f), 0.15f * s, clamp((t - 3 - j) / 4) * g, 60 + j); }
            settle(m, t, dur - 24, dur, 0, 0, 5, 0.3f, 36, 651); edges(m, t, dur, 8, 0.02f, 0);
        }
    }
}
