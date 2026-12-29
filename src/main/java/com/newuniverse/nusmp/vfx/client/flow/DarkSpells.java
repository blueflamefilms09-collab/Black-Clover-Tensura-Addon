package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Dark Magic without a sword: heavy, creeping dark that pulls like a weight. Hard black ink with a grey rim; light only where it is bent or burns at an edge, and that is always the same ember. */
final class DarkSpells extends MagicArt {
    private static final String[] PAGES = {"abyssal_pit", "black_star", "eclipse_fall", "shadow_embrace", "black_hole_collapse", "umbral_lance", "gloom_cloak", "void_snare", "midnight_wave", "devouring_shade", "ultimate_dark", "black_crescent_moon", "black_star_swarm", "black_warrior"};
    private static final int KIT = picture("magic_kit_dark");
    private static final int INK = 0xFF040206, DEEP = 0xFF0D1218, SLATE = 0xFF2C3946, FROST = 0xFF9DB0BC, BONE = 0xFFF2E6DA, WHITE = 0xFFFFFAF0, GOLD = 0xFFFFD084, EMBER = 0xFFFF8A2A, RUST = 0xFF8A2E0C, SOOT = 0xFF2A1410, DUST = 0xFF6A5C50, SAND = 0xFF9A8C78;
    private static final float TAU = 6.2832f;
    private static final PaintFigure ARM = new PaintFigure("dark_arm", KIT), THIN = new PaintFigure("dark_arm_thin", KIT), BITS = new PaintFigure("dark_bits", KIT), MOON_ = new PaintFigure("dark_moon", KIT),
        SHADE = new PaintFigure("dark_shade", KIT), LANCE = new PaintFigure("dark_lance", KIT), TRAP = new PaintFigure("dark_trap", KIT), HOUND = new PaintFigure("dark_hound", KIT), MAW = new PaintFigure("dark_maw", KIT), TITAN = new PaintFigure("dark_titan", KIT);
    private static final int GRASS = 0, DIRT = 1, ROCK = 2, CHIP = 3, WALL = 4;
    private static final float[] SEE = new float[10];
    /** Several at once: the second and every further one stays 450 faces smaller. */
    private static int spare(MagicMesh m) { return m.detail() < 1 ? 450 : 0; }
    @Override String[] pages() { return PAGES; }
    /** The tick of the heaviest moment, page by page. */
    private static final float[] BLOW = {5.5f, 45, 28, 20, 72, 10, -1, 4.8f, 10, 7, 40, 28, 31, -1};
    @Override float blow(int spell, float dur) { return BLOW[spell]; }

    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        switch (spell) {
            case 0 -> pit(m, t, dur, r); case 2 -> eclipse(m, t, dur, r); case 3 -> embrace(m, t, dur, r); case 4 -> landfall(m, t, dur, r); case 6 -> cloak(m, t, dur); case 7 -> snare(m, t, dur, r); case 10 -> night(m, t, dur, r); case 13 -> warrior(m, t, dur);
            default -> { return false; }
        }
        return true;
    }
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        switch (spell) {
            case 1 -> star(m, t, dur, len, p); case 5 -> lance(m, t, dur, len, p); case 8 -> wave(m, t, dur, len, p); case 9 -> devour(m, t, dur, len, p); case 11 -> newMoon(m, t, dur, len, p); case 12 -> swarm(m, t, dur, len, p);
            default -> { return false; }
        }
        return true;
    }

    // ------------------------------------------------------------------ the hand of this magic
    private static final float[] SX = new float[24], SY = new float[24], SZ = new float[24], SW = new float[24];
    private static int strokes;
    private static void dot(float x, float y, float z, float w) { SX[strokes] = x; SY[strokes] = y; SZ[strokes] = z; SW[strokes++] = w; }
    /** One stroke of the brush through the dots, turned to you, flat colour with a hard edge; {@code grow} blocks wider than drawn. */
    private static void stroke(MagicMesh m, float grow, float times, int from, int to, float left) {
        for (int i = 0; i < strokes; i++) {
            int a = Math.max(0, i - 1), b = Math.min(strokes - 1, i + 1);
            float dx = SX[b] - SX[a], dy = SY[b] - SY[a], dz = SZ[b] - SZ[a], vx = m.eye(0) - SX[i], vy = m.eye(1) - SY[i], vz = m.eye(2) - SZ[i], x = dy * vz - dz * vy, y = dz * vx - dx * vz, z = dx * vy - dy * vx, w = SW[i] <= 0 ? 0 : SW[i] * times + grow, k = w / Math.max(1e-5f, (float) Math.sqrt(x * x + y * y + z * z));
            int c = alpha(blend(from, to, i / (float) (strokes - 1)), left);
            m.node(SX[i] - x * k, SY[i] - y * k, SZ[i] - z * k, 0.5f, 0.5f, c); m.node(SX[i] + x * k, SY[i] + y * k, SZ[i] + z * k, 0.5f, 0.5f, c);
        }
        m.net(SOFT, false, 2);
    }
    private static void ink(MagicMesh m, float edge, int rim, float left) { if (pass != 2) stroke(m, edge, 1, rim, rim, left); if (pass != 1) stroke(m, 0, 1, INK, INK, left); strokes = 0; }
    /** 1 = only the edges, 2 = only the blacks, 0 = both: strokes that overlap grow into one black mass when all edges come first. */
    private static int pass;

    /** A stroke of ink that leaves along a and rolls over towards b, thick at the root, bent like a claw. A grey rim keeps it readable on black. */
    private static void hook(MagicMesh m, float x, float y, float z, float ax, float ay, float az, float bx, float by, float bz, float l, float w, float curl, int rim, float left) { if (m.quads() > 1830 - spare(m)) return;
        if (l < 0.04f || left < 0.02f) return;
        for (int q = 0; q <= 8; q++) {
            float f = q / 8f, a = curl * f * f * 1.25f, c = cos(a), s = sin(a);
            dot(x, y, z, q == 8 ? 0 : w * ((1 - f) * (1.05f - 0.25f * f) + 0.10f * smooth((f - 0.5f) * 4)));
            x += (ax * c + bx * s) * l / 8; y += (ay * c + by * s) * l / 8; z += (az * c + bz * s) * l / 8;
        }
        ink(m, 0.012f + 0.045f * w, rim, left);
    }

    private static void bit(MagicMesh m, int kind, float x, float y, float z, float s, float a, float b) { if (m.quads() > 1820 - 2 * spare(m)) return; if (s < 0.02f) return; PaintFigure.bend(kind, a, b, a * 0.6f); int first = m.quads(); BITS.part(m, kind, x, y, z, s * 0.125f); for (int i = first * 4; i < m.quads() * 4; i++) m.col[i] = day; }
    /** The colour of the light on the loose ground: a dark spell takes the day away. */
    private static int day = 0xFFFFFFFF;
    private static void dusk(float k) { day = blend(0xFFFFFFFF, 0xFF7E7888, k); }

    // ------------------------------------------------------------------ Abyssal Pit
    private static final float GRAB = 62;
    private static float openR, shutAt, spanAll;
    /** Is the ground gone in the cell with its middle at x, z? Every cell has its own moment. */
    private static float gone(float x, float z, float t) {
        float d = (float) Math.sqrt(x * x + z * z) / openR, own = rnd(Math.round(x * 2 + 40) * 97 + Math.round(z * 2 + 40), 3);
        if (d > 0.86f + 0.20f * own) return -1;
        float from = 3 + 11 * d * d + 3.5f * own, to = shutAt - 5.5f * d - 1.6f * own;
        return t < from ? -1 : t > to ? -1 : t - from;
    }
    private static float cell(float v) { return (float) Math.floor(v) + 0.5f; }

    /** What was just drawn and lies under the ground is pulled up along the line of sight, so that you look down into the hole and the ground does not hide it. Deep things go black. */
    private static void under(MagicMesh m, int first, float t, boolean shade) {
        float ex = m.eye(0), ey = m.eye(1), ez = m.eye(2);
        for (int i = first; i < m.quads(); i++) {
            boolean over = false, shut = false;
            for (int k = 0; k < 4; k++) {
                int o = i * 12 + k * 3; float x = m.pos[o], y = m.pos[o + 1], z = m.pos[o + 2];
                if (y >= 0.05f) { over = true; continue; }
                float d = 0.05f - y, h = 0.11f - 0.012f * Math.min(d, 5), g = (ey - h) / Math.max(0.05f, ey - y), X = ex + (x - ex) * g, Z = ez + (z - ez) * g;
                if (gone(cell(X), cell(Z), t) < 0) { shut = true; X = x; Z = z; }                    // the rim hides it: it ends at the rim's height
                m.pos[o] = X; m.pos[o + 1] = h; m.pos[o + 2] = Z;
                if (shade) { int c = m.col[i * 4 + k]; m.col[i * 4 + k] = c & 0xFF000000 | blend(0xFF000000 | c & 0xFFFFFF, INK, smooth(0.12f + d / 1.7f)) & 0xFFFFFF; }
            }
            if (shut && !over) for (int k = 0; k < 4; k++) m.col[i * 4 + k] &= 0xFFFFFF;
        }
    }

    private static void pit(MagicMesh m, float t, float dur, float r) {
        dusk(smooth(t / 5) * (1 - smooth((t - 0.86f * dur) / 6)));
        openR = r; shutAt = 0.90f * dur; spanAll = dur;
        int n = (int) Math.ceil(r) + 1;
        float crush = t - shutAt + 1.5f, here = smooth((t - 1) / 4) * (1 - smooth(crush / 7));
        // the shaft: black, with the walls of the ground on the far side
        for (int i = -n; i < n; i++) for (int j = -n; j < n; j++) {
            float x = i + 0.5f, z = j + 0.5f, q = gone(x, z, t); if (q < 0) continue;
            float f = Math.max(0, 1 - q / 5);
            for (int k = 0; k < 4; k++) m.node(x + (k % 2 == 0 ? -0.5f : 0.5f), 0.025f, z + (k < 2 ? -0.5f : 0.5f), 0.5f, 0.5f, INK);
            m.net(SOFT, false, 2);
            int first = m.quads();
            for (int s = 0; s < 4; s++) {
                float sx = s == 0 ? 1 : s == 1 ? -1 : 0, sz = s == 2 ? 1 : s == 3 ? -1 : 0;
                if (gone(x + sx, z + sz, t) >= 0 || (x + sx * 0.5f - m.eye(0)) * sx + (z + sz * 0.5f - m.eye(2)) * sz <= 0) continue;
                if (m.quads() < 700 - spare(m) / 2) for (int deep = 0; deep < 2; deep++) { PaintFigure.bend(WALL + deep, 0, s == 0 ? -1.5708f : s == 1 ? 1.5708f : s == 2 ? 3.1416f : 0, 0); BITS.part(m, WALL + deep, x + sx * 0.5f, -deep, z + sz * 0.5f, 0.125f); } for (int c = first * 4; c < m.quads() * 4; c++) m.col[c] = day;
            }
            if (q < 9) { float own = rnd(i * 31 + j, 5), fall = 0.05f * q * q; bit(m, own < 0.6f ? GRASS : own < 0.8f ? DIRT : ROCK, x * (1 - 0.02f * q), -0.5f - fall + 0.35f * sin(Math.min(q, 3)), z * (1 - 0.02f * q), 0.98f, q * 0.16f * (own - 0.3f), q * 0.10f); }
            under(m, first, t, true);
        }
        // it comes up again when it shuts: blocks slam back into the hole
        for (int i = -n; i < n; i++) for (int j = -n; j < n; j++) {
            float x = i + 0.5f, z = j + 0.5f, d = (float) Math.sqrt(x * x + z * z) / r, own = rnd((i * 2 + 41) * 97 + j * 2 + 41, 3), q = t - (shutAt - 5.5f * d - 1.6f * own); if (d > 0.86f + 0.20f * own || q < 0 || q > 7 || m.quads() > 720) continue;
            float up = 0.55f * (1 - d) * sin(3.1416f * clamp(q / 7)) + 0.25f * own * sin(3.1416f * clamp(q / 5)); if (up < 0.03f) continue;
            bit(m, GRASS, x, up - 0.5f, z, 1, 0.25f * up * (own - 0.5f), 0);
        }
        arms(m, t, r);
        // pieces of the ground round it are torn loose, roll to the rim and go over
        for (int i = 0, k = m.some(22, 8); i < k && m.quads() < 1850 - spare(m); i++) {
            float q = frac(t * (0.022f + 0.014f * rnd(i, 11)) + rnd(i, 12)), a = TAU * rnd(i, 13) + 0.5f * q, on = smooth((t - 8) / 4) * (1 - smooth((t - shutAt + 14) / 4)); if (on <= 0) break;
            float R = r * mix(1.75f, 0.45f, q * q), y = 0.12f + 0.9f * sin(3.1416f * clamp(q * 1.35f)) * rnd(i, 14) - (q > 0.8f ? 40 * (q - 0.8f) * (q - 0.8f) : 0);
            int first = m.quads(); bit(m, rnd(i, 15) < 0.5f ? GRASS : rnd(i, 15) < 0.75f ? CHIP : ROCK, cos(a) * R, y, sin(a) * R, (0.18f + 0.34f * rnd(i, 16)) * on * smooth(q * 8), t * 0.2f + i, t * 0.13f + i); if (y < 0.2f) under(m, first, t, true);
        }
        creep(m, t, r, here);
        // dust is drawn along the ground into it
        for (int i = 0, k = m.some(34, 12); i < k && m.quads() < 1850 - spare(m); i++) { float q = frac(t * 0.05f + rnd(i, 21)), a = TAU * (i + rnd(i, 22)) / k, R = r * mix(2.1f, 0.85f, q * q), v = r * 0.16f * (0.4f + 1.4f * q), y = 0.08f + 0.5f * rnd(i, 23) * (1 - q); m.streak(SOFT, false, cos(a) * (R + v), y, sin(a) * (R + v), -cos(a) * v, -0.05f, -sin(a) * v, 0.035f, alpha(SAND, 0), alpha(SAND, 0.8f * here * smooth(q * 4) * smooth((1 - q) * 6))); }
        if (crush > 0) crush(m, t, crush, dur - shutAt + 1.5f, r);
    }

    /** The dark climbs out: strokes of ink stand up round the rim and roll over outwards, others crawl away over the grass. */
    private static void creep(MagicMesh m, float t, float r, float here) {
        for (pass = 1; pass <= 2; pass++) for (int i = 0, k = m.some(20, 12); i < k && m.quads() < 1850 - spare(m); i++) {      // in five gusts: a tall claw in the middle of each, lower ones leaning on it
            int gust = i / 4, no = i % 4; float a = TAU * (gust + 0.7f * rnd(gust, 31)) / (k / 4f) + (no - 1.5f) * (0.13f + 0.05f * rnd(i, 36)), live = frac(t * (0.020f + 0.012f * rnd(gust, 32)) + rnd(gust, 33) - 0.03f * no), up = smooth(live * 3) * (1 - smooth((live - 0.7f) / 0.3f)) * here, l = r * (no == 1 ? 0.26f + 0.20f * rnd(gust, 34) : no == 2 ? 0.18f + 0.08f * rnd(i, 34) : 0.08f + 0.07f * rnd(i, 35)) * (0.5f + 0.5f * up) * 1.3f * (cos(a) < -0.2f ? 0.45f : 1), R = r * (0.86f + 0.10f * rnd(i, 37)), side = rnd(gust, 38) < 0.5f ? -1 : 1, c = cos(a), s = sin(a);
            hook(m, c * R, -0.05f, s * R, c * 0.25f, 0.93f, s * 0.25f, c * 0.5f - s * side * 0.85f, 0.05f, s * 0.5f + c * side * 0.85f, l * up, (0.16f + 0.16f * l) * up, 1.5f + 1.2f * rnd(i, 39) + 0.2f * sin(t * 0.2f + i), FROST, 1);
        }
        pass = 0;
        for (int i = 0, k = m.some(26, 10); i < k && m.quads() < 1850 - spare(m); i++) {                            // black haze lies on the hole and rolls over its edge
            float q = frac(t * 0.022f + rnd(i, 46)), a = TAU * rnd(i, 47) + 0.4f * q, R = r * (0.45f + 0.75f * q) * (0.7f + 0.4f * rnd(i, 48)); m.sprite(SMOKE, false, cos(a) * R, 0.02f + 0.30f * rnd(i, 49) + 0.25f * q, sin(a) * R, r * (0.11f + 0.13f * rnd(i, 50)), i + t * 0.03f, alpha(blend(INK, DEEP, rnd(i, 51)), 0.78f * here * smooth(q * 4) * (1 - smooth((q - 0.6f) / 0.4f))));
        }
        for (int i = 0, k = m.some(16, 8); i < k && m.quads() < 1850 - spare(m); i++) {                            // flat runners on the grass
            float a = TAU * (i + rnd(i, 41)) / k, on = smooth((t - 3 - 6 * rnd(i, 42)) / 9) * here, l = r * (0.18f + 0.30f * rnd(i, 43)) * on; if (l < 0.1f) continue;
            for (int q = 0; q <= 7; q++) { float f = q / 7f, R = r * 0.86f + l * f, b = a + 0.16f * sin(f * 5 + i) * f, w = (0.30f + 0.22f * rnd(i, 44)) * (1 - f * f) * (0.7f + 0.5f * rnd(i * 9 + q, 45)); float cx = cos(b) * R, cz = sin(b) * R; m.node(cx - sin(b) * w, 0.03f, cz + cos(b) * w, 0.5f, 0.5f, INK); m.node(cx + sin(b) * w, 0.03f, cz - cos(b) * w, 0.5f, 0.5f, INK); }
            m.net(SOFT, false, 2);
        }
    }

    /** Five arms of black flesh, heavy and starved ones: over the rim, each strikes the grass twice and drags; then all turn inwards, close on what stands in the middle and go down with it. */
    private static void arms(MagicMesh m, float t, float r) {
        float size = r * 0.0185f;
        for (int i = 0; i < (spare(m) > 0 ? 4 : 5); i++) {
            float a = i == 0 ? 0.55f : i == 1 ? -0.62f : i == 2 ? 1.85f : i == 3 ? -1.95f : 2.45f, born = 7 + (i == 0 ? 0 : i == 1 ? 2.5f : i == 2 ? 5 : i == 3 ? 3.5f : 8), big = i == 0 ? 1.50f : i == 1 ? 1.14f : i == 2 ? 1.18f : i == 3 ? 0.98f : 0.76f, q = t - born; if (q < 0) continue;
            float in = smooth((t - GRAB + 9 - 2 * rnd(i, 51)) / 8), down = smooth((t - GRAB - 3) / 10), rise = ease(q / 7), T = 25 + 3 * rnd(i, 52), beat = q < 11 ? 0 : (q - 11) / T, k = frac(beat), s = size * big; if (down >= 1) continue;
            // where the hand is: out over the rim o, high h
            float o0 = 0.5f * r, h0 = 4.6f * big * r / 5, o1 = r * 1.04f, h1 = 0.62f * s / 0.0825f, top = 5.0f * big * r / 5, o, h, point;
            if (q < 11) { float f = smooth((q - 6) / 5); f *= f; o = mix(o0 * 0.4f, o1, f); h = mix(h0 * rise, h1, f * f); point = mix(0.35f, 2.75f, f); }
            else if (k < 0.40f) { float f = smooth(k / 0.40f); o = mix(o1, r * 0.74f, f); h = h1 + 0.08f * sin(k * 60) * f; point = 2.75f + 0.25f * f; }                         // drags
            else if (k < 0.90f) { float f = ease((k - 0.40f) / 0.40f); o = mix(r * 0.74f, r * 0.80f, f) + 0.15f * sin(t * 0.3f + i); h = mix(h1, top, f); point = mix(3.0f, 0.75f, f) + 0.12f * sin(t * 0.25f + i * 2); }      // rears up, the claws open
            else { float f = (k - 0.90f) / 0.10f; f *= f; o = mix(r * 0.80f, o1, f); h = mix(top, h1, f); point = mix(0.75f, 2.75f, f); }                                        // and strikes
            if (in > 0) { float over = sin(3.1416f * in) * 1.1f * r / 5; o = mix(o, 0.10f * r + 0.35f * s / 0.0825f, in); h = mix(h, (i < 2 ? 2.75f : 3.0f) * r / 5, in) + over; point = mix(point > 1.6f ? point - 1.2f * in : point, i < 2 ? -2.0f : -2.6f, in); }
            h = mix(h, -4.2f * r / 5, down * down);
            float root = 0.50f * r, foot = -0.9f * r / 5 - 4 * (1 - rise), L1 = 26 * s, L2 = 24 * s, dx = o - root, dy = h - foot, D = Math.min((L1 + L2) * 0.995f, (float) Math.sqrt(dx * dx + dy * dy)), base = (float) Math.atan2(dx, dy);
            float way = 1 - 2 * in; float A = base - way * (float) Math.acos(clampOne((L1 * L1 + D * D - L2 * L2) / (2 * L1 * D))), E = way * (3.1416f - (float) Math.acos(clampOne((L1 * L1 + L2 * L2 - D * D) / (2 * L1 * L2))));
            float grip = q < 11 ? 0.25f + 0.5f * smooth((q - 8) / 3) : k < 0.40f ? 0.75f + 0.4f * k : k < 0.90f ? mix(0.9f, 0.05f, smooth((k - 0.40f) * 5)) : 0.5f; grip = mix(grip, 0.15f + 0.85f * smooth((t - GRAB + 3) / 3), in);
            PaintFigure.rest(); PaintFigure.bend(0, A, 0, 0.05f * sin(t * 0.2f + i)); PaintFigure.bend(1, E, 0, 0); PaintFigure.bend(2, point - A - E, 0, 0);
            for (int f = 0; f < 3; f++) { PaintFigure.bend(3 + f * 2, grip * (0.5f + 0.12f * f) - 0.25f, 0, (1 - f) * (0.22f - 0.1f * grip)); PaintFigure.bend(4 + f * 2, grip * 0.9f, 0, 0); }
            PaintFigure.bend(9, grip * 0.4f, 0, -0.25f + 0.4f * grip); PaintFigure.bend(10, 0.2f, 0, 0.3f * grip);
            int first = m.quads(); float c = cos(a), z = sin(a);
            (i == 0 || i == 2 ? ARM : THIN).draw(m, c * root, foot, z * root, s, (float) Math.atan2(c, z), 0, -99, 99, 0.1f, 0xFFFFFFFF);
            under(m, first, t, true);
            // the furrows its claws leave, and the sods it throws
            if (q > 10 && down < 0.5f) for (int j = 0; j < 3; j++) { float w = (j - 1) * 4.3f * s, R0 = r * 1.02f + 12 * s, R1 = q < 11 ? R0 : k < 0.40f ? o + 12 * s : r * 0.9f, on = q < 11 ? 0 : k < 0.40f ? 1 : 1 - smooth((k - 0.40f) * 3); for (int e = 0; e <= 4; e++) { float R = mix(R0, R1, e / 4f), W = 0.09f * (e == 0 ? 0.2f : 1) * (0.8f + 0.5f * rnd(e + j * 7, i)); m.node(c * R - z * (w - W), 0.035f, z * R + c * (w - W), 0.5f, 0.5f, alpha(0xFF1A120C, on)); m.node(c * R - z * (w + W), 0.035f, z * R + c * (w + W), 0.5f, 0.5f, alpha(0xFF1A120C, on)); } m.net(SOFT, false, 2); }
            float ex = root + L1 * sin(A), ey = foot + L1 * cos(A);
            if (down < 0.6f) for (int j = 0, n = i < 3 ? 4 : 2; j < n; j++) {                     // ink runs off the forearm and the hand and lets go in drops
                float f = (j + 0.6f * rnd(j, 57 + i)) / n, u = frac(t * 0.045f + rnd(j, 58 + i)), X = mix(ex, o, f), Y = mix(ey, h, f) - 0.2f, l = r * (0.05f + 0.13f * rnd(j, 59 + i)) * smooth(u * 2) * (1 - 0.6f * smooth((u - 0.6f) * 4)), w = 0.035f + 0.04f * rnd(j, 60 + i); if (Y - l < 0.15f) continue;
                for (int e = 0; e <= 3; e++) { float g = e / 3f; dot(c * X, Y - l * g, z * X, w * (e == 3 ? 0 : 1.5f - 1.1f * g + (e == 2 ? 0.5f : 0))); } ink(m, 0.016f, SLATE, 1);
                float fall = u - 0.6f; if (fall > 0 && Y - l - 14 * fall * fall * r / 5 > 0.1f) { float y = Y - l - 14 * fall * fall * r / 5; dot(c * X, y + 0.16f, z * X, 0); dot(c * X, y, z * X, 0.05f); dot(c * X, y - 0.07f, z * X, 0); ink(m, 0.014f, SLATE, 1); }
            }
            float slam = q < 11 ? q - 10 : k * T; boolean struck = slam > 0 && slam < 9 && in <= 0; if (!struck) continue;
            float X0 = c * (o1 + 9 * s), Z0 = z * (o1 + 9 * s), up = ease(slam / 2.5f) * (1 - smooth((slam - 3) / 5));
            for (int j = 0; j < 4; j++) { float g = a + (j - 1.5f) * 0.8f + 0.5f * rnd(j, 53 + i), cg = cos(g), sg = sin(g); hook(m, X0, 0.02f, Z0, cg * 0.7f, 0.75f, sg * 0.7f, cg, -0.5f, sg, r * (0.16f + 0.16f * rnd(j, 54 + i)) * big * up, 0.20f * up, 1.6f, SLATE, 1); }
            for (int j = 0; j < 4; j++) { float g = TAU * rnd(j, 53 + i), v = slam * (0.10f + 0.12f * rnd(j, 54)), y = 0.1f + slam * (0.30f + 0.2f * rnd(j, 55)) - 0.052f * slam * slam; if (y > 0) bit(m, j == 0 ? GRASS : j == 3 ? ROCK : DIRT, X0 + cos(g) * v, y, Z0 + sin(g) * v, (0.22f + 0.24f * rnd(j, 56)) * big, slam * 0.4f + j, slam * 0.25f); }
        }
    }
    private static float len(float x, float y, float z) { return (float) Math.sqrt(x * x + y * y + z * z); }
    private static float clampOne(float x) { return Math.max(-1, Math.min(1, x)); }

    /** It shuts: the ground claps together, ink is pressed out in one jet, dust goes out in a ring. */
    private static void crush(MagicMesh m, float t, float q, float all, float r) {
        float e = clamp(q / all), out = ease(e * 1.5f), jet = ease(q / 2.5f) * (1 - smooth((q - 3) / 5));
        for (int i = 0, k = m.some(11, 6); i < k && m.quads() < 1850 - spare(m); i++) {
            float a = TAU * (i + rnd(i, 61)) / k, tilt = 0.10f + 0.75f * rnd(i, 62), c = cos(a), s = sin(a), l = r * (1.25f - 0.75f * tilt) * (0.7f + 0.4f * rnd(i, 63)) * jet;
            hook(m, c * 0.3f, 0, s * 0.3f, c * tilt, 1 - 0.3f * tilt, s * tilt, c, -0.6f, s, l, 0.46f * (0.5f + 0.7f * rnd(i, 64)), 1.3f + 1.2f * rnd(i, 65), FROST, 1);
        }
        dirt(m, q, e, r, out);
        for (int i = 0, k = m.some(18, 8); i < k && m.quads() < 1850 - spare(m); i++) { float a = TAU * rnd(i, 81), v = r * (0.25f + 0.95f * rnd(i, 82)) * out, y = (1.2f + 2.6f * rnd(i, 83)) * 4 * e * (1 - e * 1.1f) * r / 5; if (y > 0) bit(m, i % 3 == 0 ? GRASS : i % 3 == 1 ? DIRT : CHIP, cos(a) * v, y, sin(a) * v, (0.20f + 0.25f * rnd(i, 84)) * (1 - e * e), i + q * 0.5f, i + q * 0.3f); }
        for (int i = 0; i < 9; i++) {                                              // the seam that stays: black, ragged, closing
            float a = TAU * (i + 0.6f * rnd(i, 91)) / 9, l = r * (0.4f + 0.55f * rnd(i, 92)) * (1 - 0.75f * smooth((e - 0.35f) / 0.65f)), w0 = 0.16f * (1 - smooth((e - 0.5f) * 2));
            for (int k = 0; k <= 5; k++) { float f = k / 5f, b = a + (rnd(i * 7 + k, 93) - 0.5f) * 0.35f, w = w0 * (1 - f); m.node(cos(b) * l * f - sin(a) * w, 0.03f, sin(b) * l * f + cos(a) * w, 0.5f, 0.5f, INK); m.node(cos(b) * l * f + sin(a) * w, 0.03f, sin(b) * l * f - cos(a) * w, 0.5f, 0.5f, INK); }
            m.net(SOFT, false, 2);
        }
    }

    /** What the clap presses out over the grass: a low torn skirt of dark earth, in tatters, with streaks of it flying in front. */
    private static void dirt(MagicMesh m, float q, float e, float r, float out) {
        float R = r * (0.45f + 0.95f * out), high = r * 0.11f * smooth(q / 1.5f) * (1 - smooth((e - 0.25f) / 0.6f)), left = 1 - smooth((e - 0.55f) / 0.4f); if (left <= 0) return;
        for (int o = 0; o < 2; o++) {
            for (int i = 0; i <= 48; i++) { int v = i % 48; float a = TAU * i / 48, body = clamp(0.66f + 0.4f * sin(a * 5 + 0.7f) + 0.4f * sin(a * 8 + 2) - 1.2f * e), tall = high * (0.5f + 1.0f * noise(v, 71 + o, 0)) * body * (o == 0 ? 1.25f : 0.9f), D = R * (0.90f + 0.16f * rnd(v, 73)) - o * 0.05f * r;
                for (int j = 0; j < 4; j++) { float w = D + (j == 0 ? -0.10f : j == 1 ? 0 : j == 2 ? 0.05f : 0.13f) * r, b = a + 0.03f * j; m.node(cos(b) * w, 0.03f + (j == 0 ? 0 : j == 1 ? 0.45f : j == 2 ? 0.8f : 0.5f + 1.7f * rnd(i % 48 + j, 79)) * tall * left, sin(b) * w, 0.5f, 0.5f, alpha(blend(o == 0 ? 0xFF1A120E : 0xFF0B0807, i % 3 == 0 ? 0xFF33251C : 0xFF120D0A, j / 3f), body <= 0 || left < 0.08f ? 0 : 1)); } }
            m.net(SOFT, false, 4);
        }
        for (int i = 0, k = m.some(22, 10); i < k; i++) { float a = TAU * (i + rnd(i, 74)) / k, D = r * (0.5f + (0.85f + 0.7f * rnd(i, 75)) * out), v = r * (0.05f + 0.14f * rnd(i, 76)) * (1 - e), y = 0.08f + 0.06f * r * rnd(i, 77) * (1 - e); m.streak(SOFT, false, cos(a) * D, y, sin(a) * D, cos(a) * v, 0.15f * v, sin(a) * v, 0.05f + 0.05f * rnd(i, 78), alpha(0xFF2A2220, 0), alpha(blend(DUST, 0xFF3C3028, rnd(i, 80)), left)); }
    }

    // ------------------------------------------------------------------ Black Star
    static final float THROW = 10, THERE = 17, POINT = 41, BREAK = 45;
    private static void star(MagicMesh m, float t, float dur, float len, float p) {
        dusk(smooth(t / 5) * (1 - smooth((t - 0.86f * dur) / 6)));
        float hx = 1.75f, hy = 0.36f, hz = 0.74f, fly = clamp((t - THROW) / (THERE - THROW)), k = fly * fly * (1.6f - 0.6f * fly), x = mix(hx, len, k), y = mix(hy, 0.15f, smooth(k * 1.3f)) , z = mix(hz, 0, smooth(k * 1.3f));
        float grown = smooth((t - THERE) / 7), r = 0.06f * smooth(t / 2) + 0.22f * smooth((t - 1) / 7) + 0.60f * k + 0.95f * p * grown, down = (t - POINT) / (BREAK - POINT);
        if (down > 0) r *= Math.max(0.03f, 1 - smooth(down) * (1 + 0.25f * sin(down * 9)));
        if (t < BREAK) {
            r *= 1 + 0.03f * sin(t * 1.7f);
            hole(m, t, x, y, z, r, smooth(t / 4), down > 0 ? 1 + 2.5f * down : 1);
            if (t < THROW + 1) gather(m, t, x, y, z, r); else if (t < THERE + 3) wake(m, t, x, y, z, hx, hy, hz, r, 1 - smooth((t - THERE) / 3));
            if (t > THERE - 1) pull(m, t, x, r, p, smooth((t - THERE) / 4), clamp(down));
        } else shock(m, t - BREAK, dur - BREAK, x, y, p);
    }

    /** The star itself: nothing at all, with the light round it bent into a burning ring that leans and turns, and the far side of that ring lifted over the top. */
    private static void hole(MagicMesh m, float t, float x, float y, float z, float r, float on, float fierce) {
        m.orb(MOON, false, x, y, z, r, 0, INK, EVEN, 22);
        m.facing(x, y, z, SEE); float rx = SEE[3], rz = SEE[5], ux = SEE[6], uy = SEE[7], uz = SEE[8];
        float lean = 0.38f + 0.22f * sin(t * 0.09f), way = t * 0.075f, nx = sin(lean) * cos(way), ny = cos(lean), nz = sin(lean) * sin(way);
        // tangent frame of the ring
        float ax = ny, ay = -nx, az = 0, l = (float) Math.sqrt(ax * ax + ay * ay); ax /= l; ay /= l; float bx = ny * az - nz * ay, by = nz * ax - nx * az, bz = nx * ay - ny * ax;
        for (int o = 0; o < 3; o++) {                                             // three sheets of torn fire, each with its own width and speed
            float in = r * (o == 0 ? 1.28f : o == 1 ? 1.45f : 1.36f), wide = r * (o == 0 ? 1.15f : o == 1 ? 0.75f : 0.22f);
            for (int i = 0; i <= 34; i++) { float a = TAU * i / 34, rough = 0.55f + 0.75f * noise(i % 34, o + (int) 0, t * 0.16f), c = cos(a), s = sin(a); for (int j = 0; j <= 2; j++) { float R = in + wide * rough * j / 2f * fierce; int col = o == 0 ? blend(EMBER, SOOT, j * 0.5f) : o == 1 ? blend(GOLD, RUST, j * 0.55f) : blend(WHITE, EMBER, j * 0.6f); m.node(x + (ax * c + bx * s) * R, y + (ay * c + by * s) * R, z + (az * c + bz * s) * R, j * 0.33f + o * 0.3f, i * 4f / 34 - t * (0.06f + 0.05f * o), alpha(col, on * (j == 2 ? 0.05f : j == 1 ? 0.75f : 0.98f))); } }
            m.net(FLAME, o == 2, 3);
        }
        for (int o = 0; o < 3; o++) {                                             // the ring of bent light round the black: thick over the top, a hair below
            for (int i = 0; i <= 40; i++) { float a = TAU * i / 40, top = 0.5f + 0.5f * sin(a), w = r * (0.03f + 0.16f * top * top * (0.6f + 0.6f * noise(i % 40, 9, t * 0.2f))) * (o == 0 ? 1.9f : o == 1 ? 1 : 0.28f), R = r * (1.07f + 0.13f * top * top); m.point(x + (rx * cos(a) + ux * sin(a)) * R, y + uy * sin(a) * R, z + (rz * cos(a) + uz * sin(a)) * R, w, alpha(o == 0 ? RUST : o == 1 ? EMBER : WHITE, on)); }
            m.ribbon(o == 2 ? SOFT : FLAME, o == 2, o == 2 ? 0 : 5, o == 2 ? 0.5f : t * 0.10f * (o + 1));
        }
        for (int i = 0, n = m.some(14, 7); i < n; i++) {                            // ink boils off its edge
            float q = frac(t * 0.06f + rnd(i, 101)), a = TAU * rnd(i, 102) + 0.4f * q, c = cos(a), s = sin(a), L = r * (0.45f + 0.7f * rnd(i, 103)) * sin(3.1416f * q), side = i % 2 == 0 ? 1 : -1, qx = rx * c + ux * s, qy = uy * s, qz = rz * c + uz * s, tx = (-rx * s + ux * c) * side, ty = uy * c * side, tz = (-rz * s + uz * c) * side;
            hook(m, x + qx * r * 0.95f, y + qy * r * 0.95f, z + qz * r * 0.95f, qx, qy, qz, tx, ty, tz, L, r * 0.10f, 2.8f, SLATE, on);
        }
    }
    private static float noise(int i, int salt, float t) { int b = (int) Math.floor(t); return mix(rnd(i * 13 + salt, b), rnd(i * 13 + salt, b + 1), smooth(t - b)); }

    /** Over the hand: the dark of the whole place runs together in short hard strokes. */
    private static void gather(MagicMesh m, float t, float x, float y, float z, float r) {
        float left = 1 - smooth((t - THROW + 1) / 2);
        for (int i = 0, n = m.some(22, 10); i < n; i++) {
            float q = clamp((t - 6 * rnd(i, 111)) / 4), a = TAU * i / n + rnd(i, 112), R = 0.65f + 0.5f * rnd(i, 113); if (q <= 0 || q >= 1) continue;
            for (int k = 0; k <= 7; k++) { float f = k / 7f, s = 1 - clamp(q * 1.5f - 0.5f * f), g = a + 1.5f * (1 - s), D = R * s * s; dot(x + 0.7f * s * (rnd(i, 114) - 0.2f), y + sin(g) * D, z + cos(g) * D, k == 0 || k == 7 ? 0 : (0.018f + 0.030f * rnd(i, 115)) * sin(3.1416f * (0.1f + 0.75f * f))); }
            ink(m, 0.007f, FROST, left);
        }
    }

    /** Thrown: a hole in the air with torn strokes behind it, straight and hard. */
    private static void wake(MagicMesh m, float t, float x, float y, float z, float hx, float hy, float hz, float r, float left) {
        float l = Math.min(8, x - hx); if (l < 0.3f || left <= 0) return; float dy = (hy - y) / Math.max(1, x - hx), dz = (hz - z) / Math.max(1, x - hx);
        for (int i = 0, n = m.some(24, 12); i < n; i++) {
            float a = TAU * i / n + rnd(i, 121), R = r * (0.4f + 1.3f * rnd(i, 122) * rnd(i, 125)), L = l * (0.25f + 0.75f * rnd(i, 123)), Y = sin(a) * R, Z = cos(a) * R, off = i % 3 == 0 ? L * 0.25f : 0;
            for (int k = 0; k <= 5; k++) { float f = k / 5f, B = off + (L - off) * f; dot(x - B, y + dy * B + Y * (1 + 0.25f * f), z + dz * B + Z * (1 + 0.25f * f), k == 5 ? 0 : r * (0.12f + 0.26f * rnd(i, 124)) * (1 - f) * (k == 0 && off > 0 ? 0 : 1) * left); }
            ink(m, 0.02f, i % 4 == 0 ? FROST : SLATE, 1);
        }
    }

    /** What stands near is drawn into its orbit: long strokes of earth and ink off the ground, stones and sods that turn with them. They stay low before the eye, so that the black stays open. */
    private static void pull(MagicMesh m, float t, float x, float r, float p, float on, float down) {
        float far = 5.4f * p * (1 - 0.85f * down), left = on * (1 - down * down); if (left <= 0) return;
        for (int i = 0, n = m.some(7, 5); i < n; i++) {                          // seven thick ropes, all wound the same way
            float a0 = TAU * (i + 0.45f * rnd(i, 131)) / n + t * 0.12f, turn = 2.3f + 0.35f * rnd(i, 132), R0 = far * (0.72f + 0.36f * rnd(i, 133)), wide = (0.20f + 0.22f * rnd(i, 134)) * on, head = smooth(clamp((t - THERE - 5 * rnd(i, 138)) / 7)); if (head <= 0.02f) continue;
            for (int k = 0; k <= 14; k++) { float f = k / 14f * head, g = a0 + turn * f * f, R = mix(R0, r * 1.5f, (float) Math.pow(f, 0.8f)), front = 0.5f - 0.5f * cos(g), y = mix(-1.43f, mix(0.55f * r * (rnd(i, 135) + 0.1f), -0.85f * r, front), smooth(f * 1.2f)); dot(x + cos(g) * R, y, sin(g) * R, k == 0 || k == 14 ? 0 : wide * sin(3.1416f * (0.10f + 0.8f * k / 14f)) * (0.75f + 0.5f * rnd(i * 5 + k, 139))); }
            int earth = i % 3 == 0 ? 0xFF55703A : i % 3 == 1 ? 0xFF7C5E44 : SAND; stroke(m, 0.05f, 1, earth, i % 2 == 0 ? SLATE : DEEP, left); stroke(m, 0, 1, i % 3 == 1 ? 0xFF3A2A20 : INK, INK, left); strokes = 0;
        }
        for (int i = 0, n = m.some(38, 14); i < n; i++) {                          // stones and sods, slow far out, fast near the black
            float q = frac((t - THERE) * (0.028f + 0.02f * rnd(i, 141)) + rnd(i, 142) * 0.55f), born = (t - THERE) * 0.07f - rnd(i, 142) * 0.4f; if (born < 0) continue;
            float s = q * q, g = TAU * rnd(i, 143) + 5.5f * s + t * 0.10f, R = mix(far * (0.75f + 0.4f * rnd(i, 144)), r * 1.25f, s), front = 0.5f - 0.5f * cos(g), y = mix(-1.35f, mix((rnd(i, 145) - 0.2f) * r * 1.8f, -0.9f * r, front), smooth(q * 1.5f)), size = (0.18f + 0.55f * rnd(i, 146) * rnd(i, 147)) * (1 - 0.75f * s) * smooth(q * 9) * (1 - down);
            bit(m, i % 4 == 0 ? CHIP : i % 4 == 1 ? GRASS : i % 4 == 2 ? DIRT : ROCK, x + cos(g) * R, y, sin(g) * R, size, t * 0.25f + i, t * 0.17f + i * 2);
        }
        for (int i = 0; i <= 30; i++) { float a = TAU * i / 30, R = far * (0.42f + 0.12f * rnd(i % 30, 151)); m.node(x, -1.465f, 0, 0.5f, 0.5f, alpha(INK, 0.8f * left)); m.node(x + cos(a) * R * 0.6f, -1.465f, sin(a) * R * 0.6f, 0.5f, 0.5f, alpha(INK, 0.65f * left)); m.node(x + cos(a) * R * 1.7f, -1.465f, sin(a) * R * 1.7f, 0.5f, 0.5f, alpha(INK, 0)); }
        m.net(SOFT, false, 3);
    }

    /** It lets go: a point of white, then black strokes in every direction, a rim of ember on them, everything it held is flung away. */
    private static void shock(MagicMesh m, float q, float all, float x, float y, float p) {
        float e = clamp(q / all), out = ease(q / 4.5f), left = 1 - smooth((e - 0.45f) / 0.55f), flash = 1 - clamp(q / 2.2f);
        m.light(x, y, 0, 3.6f * p * flash, GOLD, flash);
        m.facing(x, y, 0, SEE); float rx = SEE[3], rz = SEE[5], ux = SEE[6], uy = SEE[7], uz = SEE[8];
        float cy = Math.max(y, 0.4f * p), wide = (0.5f + 3.7f * out) * p, thin = 1 - smooth((q - 1) / 10);
        for (int o = 0; o < 3; o++) {                                             // the shock: a ring of black smoke torn into a few unequal arcs, thick in the middle of each, burning off to nothing at the ends
            for (int i = 0; i <= 56; i++) {
                int v = i % 56; float a = TAU * i / 56 + 0.3f, body = clamp((noise(v, 161, 0) * 0.35f + 0.60f + 0.75f * sin(a * 3 + 1.1f) + 0.55f * sin(a * 5 + 4)) * 1.1f - 0.25f - 2.6f * smooth((q - 3) / 11)), fat = p * (0.5f + 1.0f * rnd(v, 162)) * body * (0.35f + 0.65f * thin), g = o == 0 ? 0.10f * p * smooth(body * 4) : 0, c = cos(a), z = sin(a), W = wide * (0.94f + 0.12f * rnd(v, 163)), sh = body > 0 ? 1 : 0;
                for (int j = 0; j < 4; j++) { float D = W + (j == 0 ? -0.75f * fat - g : j == 1 ? -0.25f * fat : j == 2 ? 0.25f * fat : 1.05f * fat + g), b = a + 0.10f * j * body, cb = cos(b), sb = sin(b); m.node(x + (rx * cb + ux * sb) * D, cy + uy * sb * D, (rz * cb + uz * sb) * D, i * 9f / 56, j * 0.45f + o * 0.37f - q * 0.05f, alpha(o == 0 ? SLATE : o == 1 ? INK : DEEP, sh * (j == 3 ? 0.10f : j == 0 ? 0.45f : 1))); }
            }
            m.net(o == 2 ? SMOKE : FLAME, false, 4);
        }
        for (int i = 0, n = m.some(20, 10); i < n; i++) {                          // black splinters of it on every side, thrown clear of the middle
            float a = TAU * rnd(i, 165), b = rnd(i, 166) * 1.7f - 0.55f, c = cos(a) * cos(b), s = sin(a) * cos(b), u = sin(b), far = (1.2f + 4.6f * rnd(i, 167)) * out * p, l = (0.5f + 1.5f * rnd(i, 168)) * p * thin, w = (0.06f + 0.16f * rnd(i, 169)) * p * thin; if (w < 0.01f) continue;
            for (int k = 0; k <= 4; k++) { float f = k / 4f, D = far - l * f; dot(x + c * D, Math.max(-1.4f, cy + u * D), s * D, k == 0 || k == 4 ? 0 : w * (1.25f - f)); }
            ink(m, 0.03f, i % 3 == 0 ? FROST : SLATE, 1);
        }
        for (int i = 0, n = m.some(26, 10); i < n; i++) { float a = TAU * (i + rnd(i, 171)) / n, R = (0.8f + 5.2f * out) * p * (0.8f + 0.3f * rnd(i, 172)); m.sprite(SMOKE, false, x + cos(a) * R, -1.15f + 0.8f * out * rnd(i, 173), sin(a) * R, (0.4f + 0.95f * out) * p, i + e, alpha(blend(0xFF544840, 0xFF2A2426, rnd(i, 174)), 0.85f * (1 - e))); }
        for (int i = 0, n = m.some(12, 6); i < n; i++) { float a = TAU * rnd(i, 181), R = 2.4f * rnd(i, 182) * out * p; m.sprite(SMOKE, false, x + cos(a) * R * 0.5f, y + sin(a) * R * 0.8f + 0.7f * e, cos(a * 3) * R, (0.35f + 0.75f * out) * p, i * 2 + e, alpha(blend(INK, SLATE, e), left * smooth(q / 5))); }
        for (int i = 0, n = m.some(26, 10); i < n; i++) { float a = TAU * rnd(i, 191), v = (1.2f + 4.6f * rnd(i, 192)) * out * p, Y = y + (0.8f + 2.4f * rnd(i, 193)) * out - 0.030f * q * q; bit(m, i % 4 == 0 ? CHIP : i % 4 == 1 ? GRASS : i % 4 == 2 ? DIRT : ROCK, x + cos(a) * v, Math.max(-1.38f, Y - 0.6f), sin(a) * v, (0.16f + 0.26f * rnd(i, 194)) * (1 - smooth((e - 0.7f) / 0.3f)), i + Math.min(q, 11) * 0.5f, i + Math.min(q, 11) * 0.4f); }
        for (int i = 0, n = m.some(26, 10); i < n; i++) { float a = TAU * rnd(i, 201), b = rnd(i, 202) * 3 - 1.2f, R = (0.8f + 5 * rnd(i, 203)) * out * p, v = 0.5f * (1 - e); m.streak(SPARK, true, x + cos(a) * R, Math.max(-1.3f, y + b * R * 0.4f - 1.6f * e * e), sin(a) * R, cos(a) * v, b * 0.3f * v, sin(a) * v, 0.07f, alpha(RUST, 0), alpha(i % 4 == 0 ? WHITE : EMBER, left)); }
        for (int i = 0; i < 11; i++) { float a = TAU * (i + 0.6f * rnd(i, 211)) / 11, l = (1.6f + 2.6f * rnd(i, 212)) * p * out, w = 0.20f * (1 - smooth((e - 0.55f) / 0.45f)); for (int k = 0; k <= 5; k++) { float f = k / 5f, b = a + (rnd(i * 7 + k, 213) - 0.5f) * 0.25f, W = w * (1 - f) * (0.7f + 0.6f * rnd(i * 5 + k, 214)); m.node(x + cos(b) * l * f - sin(a) * W, -1.462f, sin(b) * l * f + cos(a) * W, 0.5f, 0.5f, INK); m.node(x + cos(b) * l * f + sin(a) * W, -1.462f, sin(b) * l * f - cos(a) * W, 0.5f, 0.5f, INK); } m.net(SOFT, false, 2); }
    }

    // ------------------------------------------------------------------ Eclipse Fall
    private static final float[] MID = {5.81f, 15.35f, 1.42f, -7.61f, 14.06f, 2.84f, 2.38f, 10.38f, -11.62f, 6.19f, 7.74f, 12.77f, -13.64f, 6.55f, -3.45f, 15.0f, 4.71f, -5.43f, -8.74f, 0.95f, 13.16f, -6.0f, 0.29f, -15.43f, 15.14f, -4.0f, 4.86f, -14.77f, -6.31f, 1.08f, 8.71f, -7.76f, -11.06f, 1.49f, -10.4f, 12.0f, -6.35f, -13.29f, -6.82f, 4.93f, -16.0f, 0.67f};
    static final float HANG = 22, HIT = 28;
    private static void eclipse(MagicMesh m, float t, float dur, float r) {
        dusk(smooth(t / 5) * (1 - smooth((t - 0.86f * dur) / 6)));
        float R = 0.36f * r, size = R / 22, out = ease(t / 15), k = clamp((t - HANG) / (HIT - HANG)), fall = k * k * k, y = mix(mix(r * 1.05f, r * 0.555f, out), R * 0.80f, fall) - 0.10f * sin(clamp((t - HANG + 5) / 5) * 3.14f) * -4 * (t < HANG ? 1 : 0), e = clamp((t - HIT) / (dur - HIT));
        tear(m, t, r, r * 0.98f, smooth(t / 5) * (1 - smooth((t - HIT + 2) / 6)));
        shade(m, t, r, t < HIT ? 0.25f + 0.55f * out + 0.25f * fall : (1.05f + 0.25f * ease(e * 3)) * shut(e), smooth(t / 5) * (e < 0.93f ? 1 : 0)); if (e > 0.40f) lastPull(m, t, r, e, 1.30f * r * shut(e));
        if (t < HIT) {
            float show = mix(r * 1.32f, 99, k);
            PaintFigure.rest(); float yaw = 0.35f + 0.012f * t, c = cos(yaw), s = sin(yaw), g = (0.35f + 0.65f * out) * smooth((t - 1) / 4); int first = m.quads();
            for (int i = 0; i < 14; i++) { float a = MID[i * 3] * size * g, b = MID[i * 3 + 1] * size * g, d = MID[i * 3 + 2] * size * g; PaintFigure.bend(i, 0, yaw, 0); MOON_.part(m, i, a * c + d * s, y + b, -a * s + d * c, size * g); }
            tone(m, first, 0xFFFFFFFF, 1);
            corona(m, t, y, R * g, smooth((t - 3) / 6), fall);
            rise(m, t, r, smooth((t - 6) / 8));
        } else {
            slabs(m, t, t - HIT, e, R, size, r);
            flood(m, t, t - HIT, e, r);
        }
    }
    private static void tone(MagicMesh m, int first, int c, float k) { if (c == 0xFFFFFFFF) return; for (int i = first * 4; i < m.quads() * 4; i++) m.col[i] = alpha(c, k); }

    /** The sky is ripped open: a black wound with hanging shreds, a hair of burning light along it. */
    private static void tear(MagicMesh m, float t, float r, float y, float on) {
        if (on <= 0) return;
        float L = r * 1.55f * on, x0 = r * 0.35f;
        for (int o = 0; o < 3; o++) {
            float g = (o == 0 ? 0.13f : o == 1 ? 0.045f : 0) * on;
            for (int i = 0; i <= 40; i++) { float s = i / 20f - 1, body = r * 0.24f * on * (float) Math.pow(Math.max(0, 1 - s * s), 0.6f), up = body * (0.5f + 0.8f * rnd(i, 221)), dn = body * (0.5f + (i % 3 == 0 ? 1.7f : 0.5f) * rnd(i, 222)) * (1 + 0.15f * sin(t * 0.4f + i)); float z = s * L, w = y + 0.12f * r * sin(s * 3.4f) + 0.10f * r * s; m.node(x0 + 0.8f * s * s, w + up + g, z, 0.5f, 0.5f, o == 0 ? FROST : o == 1 ? BONE : INK); m.node(x0 + 0.8f * s * s - 0.6f, w - dn - g, z, 0.5f, 0.5f, o == 0 ? FROST : o == 1 ? BONE : INK); }
            m.net(SOFT, false, 2);
        }
        for (int i = 0, n = m.some(15, 8); i < n; i++) { float s = (i + rnd(i, 231)) / n * 1.8f - 0.9f, body = r * 0.24f * (float) Math.pow(1 - s * s, 0.6f), side = i % 2 == 0 ? 1 : -1; hook(m, x0 - 0.4f, y + 0.12f * r * sin(s * 3.4f) + 0.10f * r * s - body * 0.4f, s * L, -0.2f, -0.98f, 0.1f * side, 0, 0.3f, side, r * (0.12f + 0.38f * rnd(i, 232)) * on * (0.8f + 0.2f * sin(t * 0.2f + i)), 0.12f + 0.12f * rnd(i, 233), 2.0f + 1.5f * rnd(i, 234), SLATE, on); }
        for (int i = 0, n = m.some(16, 8); i < n; i++) { float s = (i + rnd(i, 241)) / n * 2 - 1; m.sprite(SMOKE, false, x0 + 0.7f, y + 0.10f * r * s + 0.35f * r * (rnd(i, 242) - 0.3f), s * L * 1.05f, r * (0.18f + 0.16f * rnd(i, 243)) * on, i + t * 0.02f, alpha(blend(INK, SLATE, 0.6f * rnd(i, 244)), 0.85f * on)); }
    }

    /** The burning ring behind the moon: uneven, thick at one shoulder; when it falls the fire is torn upwards. */
    private static void corona(MagicMesh m, float t, float y, float R, float on, float fall) {
        m.facing(0, y, 0, SEE); float rx = SEE[3], rz = SEE[5], ux = SEE[6], uy = SEE[7], uz = SEE[8], back = 0.35f * R; float cx = -SEE[0] * back, cy = y - SEE[1] * back, cz = -SEE[2] * back;
        m.sprite(SOFT, true, cx, cy, cz, R * 2.3f, 0, alpha(EMBER, 0.55f * on));
        for (int o = 0; o < 3; o++) {
            for (int i = 0; i <= 44; i++) { float a = TAU * i / 44, lump = 0.35f + 0.65f * (float) Math.pow(0.5f + 0.5f * cos(a - 0.7f - 0.05f * t), 2), w = R * (o == 0 ? 0.95f : o == 1 ? 0.50f : 0.07f) * lump * (0.6f + 0.7f * noise(i % 44, 3 + o, t * 0.22f)), up = 0.5f + 0.5f * sin(a);
                for (int j = 0; j <= 2; j++) { float D = R * 1.13f + w * j / 2, lift = fall * j * up * R * 0.9f; m.node(cx + (rx * cos(a) + ux * sin(a)) * D, cy + uy * sin(a) * D + lift, cz + (rz * cos(a) + uz * sin(a)) * D, i * 7f / 44, j * 0.45f - t * 0.09f + o * 0.3f, alpha(o == 0 ? blend(EMBER, SOOT, j * 0.5f) : o == 1 ? blend(GOLD, EMBER, j * 0.5f) : WHITE, on * (o == 2 ? 1 - 0.9f * fall : 1) * (j == 2 ? 0.04f : j == 1 ? 0.72f : 1))); } }
            m.net(FLAME, o == 2, 3);
        }
        for (int i = 0, n = m.some(10, 6); i < n; i++) {                            // flares that leave the ring and bend back
            float q = frac(t * 0.05f + rnd(i, 251)), a = TAU * rnd(i, 252), l = R * (0.35f + 0.55f * rnd(i, 253)) * sin(3.1416f * q) * on, c = cos(a), s = sin(a), side = i % 2 == 0 ? 1 : -1;
            for (int k = 0; k <= 6; k++) { float f = k / 6f, b = a + side * 0.55f * f, D = R * 1.12f + l * f * (1.3f - 0.5f * f), lift = fall * f * R * 1.6f; m.point(cx + (rx * cos(b) + ux * sin(b)) * D, cy + uy * sin(b) * D + lift, cz + (rz * cos(b) + uz * sin(b)) * D, R * 0.26f * (1 - f) * (0.6f + f), alpha(blend(GOLD, RUST, f), on)); }
            m.ribbon(FLAME, false, 0.9f, i * 0.3f - t * 0.05f);
        }
        if (fall > 0) for (int i = 0, n = m.some(13, 7); i < n; i++) { float a = TAU * i / n + rnd(i, 261), D = R * (0.45f + 0.65f * rnd(i, 262)), l = R * (0.8f + 2.2f * rnd(i, 263)) * smooth(fall * 2.5f), w = R * (0.05f + 0.10f * rnd(i, 264)); for (int k = 0; k <= 3; k++) { float f = k / 3f; dot(cos(a) * D * (1 - 0.15f * f), y + R * 0.5f + l * f, sin(a) * D * (1 - 0.15f * f), w * (1 - f)); } ink(m, 0.03f, i % 3 == 0 ? FROST : SLATE, 1); }
    }

    /** Its shadow on the ground, round and hard, with a torn edge that creeps outwards and light only along the rim. */
    private static void shade(MagicMesh m, float t, float r, float wide, float on) {
        if (on <= 0) return;
        float R = r * wide;
        for (int i = 0; i <= 60; i++) { float a = TAU * i / 60, rag = rag(i, t); for (int j = 0; j <= 2; j++) { float D = R * rag * (0.97f + 0.065f * j); m.node(cos(a) * D, 0.028f, sin(a) * D, i * 11f / 60, j * 0.4f - t * 0.05f, alpha(j == 0 ? FROST : SLATE, on * (j == 0 ? 1 : j == 1 ? 0.8f : 0.03f))); } }
        m.net(FLAME, false, 3);
        for (int i = 0; i <= 60; i++) { float a = TAU * i / 60, rag = rag(i, t); m.node(0, 0.034f, 0, 0.5f, 0.5f, alpha(INK, on)); m.node(cos(a) * R * rag, 0.034f, sin(a) * R * rag, 0.5f, 0.5f, alpha(INK, on)); }
        m.net(SOFT, false, 2);
        for (int i = 0, n = m.some(15, 7); i < n; i++) {                             // slow folds in the black, drawn towards the middle
            float q = frac(t * 0.016f + rnd(i, 272)), a = TAU * i / n + 0.5f * rnd(i, 273), D = R * (0.88f - 0.62f * q); for (int k = 0; k <= 7; k++) { float f = k / 7f, b = a + (0.35f + 0.4f * rnd(i, 274)) * f; m.point(cos(b) * D * (1 - 0.12f * f), 0.045f, sin(b) * D * (1 - 0.12f * f), 0.10f * sin(3.1416f * f), alpha(i % 3 == 0 ? SLATE : DEEP, on * sin(3.1416f * q))); } m.blade(SOFT, false, 0, 0.5f, cos(a), 0, sin(a));
        }
    }

    /** How far the black disc is still open: it holds, gives a little, then snaps shut. */
    private static float shut(float e) { float k = clamp((e - 0.42f) / 0.51f); return 1 - 0.10f * smooth(k * 3) - 0.90f * k * k * k; }

    /** The disc takes the ground with it when it shuts: blocks plough in from all sides and tip over the edge, grass streams after them; then one gulp of black. */
    private static void lastPull(MagicMesh m, float t, float r, float e, float R) {
        float k = clamp((e - 0.42f) / 0.51f), on = smooth(k * 6), end = clamp((e - 0.93f) / 0.07f);
        for (int i = 0, n = m.some(24, 12); i < n; i++) {
            float a = TAU * (i + 0.7f * rnd(i, 401)) / n, D0 = r * (1.35f + 0.55f * rnd(i, 402)), D = D0 - (D0 + 0.6f * r) * (float) Math.pow(clamp(k * 1.45f - 0.42f * rnd(i, 403)), 2.2f), over = D < R ? (R - D) / 0.8f : 0, s = (0.45f + 0.5f * rnd(i, 404)) * on * (1 - smooth(over)); if (s < 0.03f || D < 0) continue;
            float c = cos(a), z = sin(a); bit(m, i % 4 == 0 ? DIRT : i % 4 == 1 ? ROCK : GRASS, c * D, 0.32f * s + 0.25f * on * rnd(i, 405) - 0.9f * over, z * D, s, 0.15f * sin(t + i) + over * 1.4f * z, 0.3f * rnd(i, 406) - over * 1.4f * c);
            float l = Math.min(D0 - D, 0.35f * r); if (l > 0.15f) { for (int j = 0; j < 2; j++) { float d = j == 0 ? D : D + l, w = j == 0 ? 0.30f * s : 0.05f; m.node(c * d - z * w, 0.031f, z * d + c * w, 0.5f, 0.5f, 0xFF1A120C); m.node(c * d + z * w, 0.031f, z * d - c * w, 0.5f, 0.5f, 0xFF1A120C); } m.net(SOFT, false, 2); }
        }
        for (int i = 0, n = m.some(30, 12); i < n; i++) { float u = frac(t * 0.07f + rnd(i, 411)), a = TAU * (i + rnd(i, 412)) / n + 0.3f * u, D = mix(R + 0.6f * r, R * 0.8f, u * u), v = r * (0.06f + 0.12f * u); m.streak(SOFT, false, cos(a) * (D + v), 0.10f + 0.4f * rnd(i, 413) * (1 - u), sin(a) * (D + v), -cos(a) * v, -0.04f, -sin(a) * v, 0.045f, alpha(SAND, 0), alpha(i % 3 == 0 ? 0xFF55703A : SAND, on * (1 - end) * smooth(u * 4))); }
        for (int i = 0, n = m.some(12, 7); i < n && end <= 0; i++) { float a = TAU * (i + rnd(i, 421)) / n, c = cos(a), z = sin(a), l = r * (0.10f + 0.16f * rnd(i, 422)) * on * smooth(R / r * 2); hook(m, c * R * 1.02f, 0, z * R * 1.02f, c * 0.3f, 0.95f, z * 0.3f, -c, 0.1f, -z, l, 0.10f + 0.10f * l, 2.2f, SLATE, 1); }
        float gulp = sin(3.1416f * clamp((e - 0.88f) / 0.12f)); if (gulp > 0.03f) for (int i = 0; i < 6; i++) { float a = TAU * (i + 0.5f * rnd(i, 431)) / 6, c = cos(a), z = sin(a); hook(m, c * 0.15f, 0, z * 0.15f, c * 0.35f, 0.94f, z * 0.35f, c, -0.4f, z, r * (0.12f + 0.20f * rnd(i, 432)) * gulp, 0.16f, 1.8f, FROST, 1); }
    }

    private static float rag(int i, float t) { return 0.90f + 0.13f * rnd(i % 60, 271) + 0.05f * noise(i % 60, 7, t * 0.1f); }

    /** Under its weight pieces of the ground come loose and climb towards it. */
    private static void rise(MagicMesh m, float t, float r, float on) {
        for (int i = 0, n = m.some(26, 10); i < n; i++) { float q = frac(t * (0.025f + 0.02f * rnd(i, 281)) + rnd(i, 282)), a = TAU * rnd(i, 283) + 0.6f * q, D = r * (0.35f + 0.75f * rnd(i, 284)) * (1 - 0.35f * q); bit(m, i % 4 == 0 ? ROCK : i % 4 == 1 ? GRASS : i % 4 == 2 ? DIRT : CHIP, cos(a) * D, 0.1f + 3.2f * q * q * r / 6, sin(a) * D, (0.14f + 0.36f * rnd(i, 285) * rnd(i, 286)) * on * smooth(q * 6) * (1 - smooth((q - 0.8f) * 5)), t * 0.12f + i, t * 0.09f + i); }
        for (int i = 0, n = m.some(16, 8); i < n; i++) { float q = frac(t * 0.05f + rnd(i, 291)), a = TAU * rnd(i, 292), D = r * (0.3f + 0.8f * rnd(i, 293)), l = r * 0.22f; m.streak(STREAK, false, cos(a) * D, r * 0.5f * q, sin(a) * D, 0, l, 0, 0.05f, alpha(DUST, 0), alpha(SAND, 0.8f * on * sin(3.1416f * q))); }
    }

    /** It breaks: fourteen lumps, burning inside, thrown out low, they strike the ground, roll and sink into the dark. */
    private static void slabs(MagicMesh m, float t, float q, float e, float R, float size, float r) {
        float sink = smooth((e - 0.36f) / 0.30f), flash = 1 - clamp(q / 3);
        m.light(0, R * 0.6f, 0, 3.2f * R * flash, EMBER, flash);
        for (int i = 0; i < 14; i++) {
            float a = MID[i * 3] * size, b = MID[i * 3 + 1] * size, d = MID[i * 3 + 2] * size, l = Math.max(0.2f, (float) Math.sqrt(a * a + d * d)), v = 0.6f + 0.8f * rnd(i, 301), go = ease(q / 11), D = l * (1 + 0.15f) + (r * 0.88f * v - l * 0.4f) * go * (b > 0 ? 0.80f : 1) * (a < 0 ? 0.72f : 1), Y = R * 0.8f + b, vy = (b > 0 ? 0.17f : 0.09f) * (0.6f + 0.8f * rnd(i, 302)) * R / 2.5f, land = 0.42f * R * 0.8f;
            Y += vy * q * 2 - 0.045f * q * q * R / 2.5f; float stop = Math.min(q, 9 + 3 * rnd(i, 303)); Y = Math.max(land * 0.75f, Y) - sink * R * 1.1f;
            PaintFigure.bend(i, 0.09f * stop * (rnd(i, 304) - 0.5f) * 2.4f, 0.35f + 0.012f * HIT, 0.09f * stop * (rnd(i, 305) - 0.5f) * 2.4f); int first = m.quads(); MOON_.part(m, i, a / l * D, Y, d / l * D, size);
        }
        for (int i = 0, n = m.some(24, 10); i < n && m.quads() < 2150 - spare(m); i++) { float a = TAU * rnd(i, 311), D = r * (0.2f + 1.3f * rnd(i, 312)) * ease(q / 9), Y = r * (0.15f + 0.6f * rnd(i, 313)) * 4 * clamp(q / 16) * (1 - clamp(q / 16)), v = 0.35f; m.streak(SPARK, true, cos(a) * D, 0.2f + Y, sin(a) * D, cos(a) * v, 0.15f, sin(a) * v, 0.09f, alpha(RUST, 0), alpha(i % 4 == 0 ? WHITE : EMBER, 1 - clamp(q / 16))); }
    }

    /** The darkness it was full of runs out: a heavy black wave with a rolling crest, hooks of ink on it, dust in front. */
    private static void flood(MagicMesh m, float t, float q, float e, float r) {
        float go = ease(q / 12), R = r * (0.25f + 1.0f * go), high = r * 0.34f * smooth(q / 2.5f) * (1 - smooth((q - 5) / 11)), left = 1 - smooth((q - 12) / 6);
        if (left > 0) {
            for (int o = 0; o < 2; o++) {
                for (int i = 0; i <= 44; i++) { float a = TAU * i / 44, h = high * (0.55f + 0.75f * noise(i % 44, 21, t * 0.15f)), c = cos(a), s = sin(a), rr = R * (0.93f + 0.12f * rnd(i % 44, 321));
                    for (int j = 0; j <= 4; j++) { float f = j / 4f, D = rr - (j == 0 ? 1.7f * high + 0.4f : j == 1 ? 0.55f * high : j == 2 ? 0 : j == 3 ? -0.30f * high : -0.10f * high) , Y = h * (j == 0 ? 0 : j == 1 ? 0.55f : j == 2 ? 1 : j == 3 ? 0.80f : 0.42f); m.node(c * D, Y + (o == 0 ? 0.07f : 0) + 0.04f, s * D, 0.5f, 0.5f, alpha(o == 0 ? j == 2 ? FROST : SLATE : j == 2 ? DEEP : INK, left * (o == 0 ? j == 2 || j == 3 ? 1 : 0 : 1))); } }
                m.net(SOFT, false, 5);
            }
            for (pass = 1; pass <= 2; pass++) for (int i = 0, n = m.some(22, 11); i < n && m.quads() < 2150 - spare(m); i++) { float a = TAU * (i + rnd(i, 331)) / n, c = cos(a), s = sin(a), l = high * (0.45f + 0.75f * rnd(i, 332)); hook(m, c * R * 0.97f, high * 0.55f, s * R * 0.97f, c * 0.35f, 0.94f, s * 0.35f, c, -0.2f, s, l, 0.10f + 0.12f * l, 1.5f + 0.7f * rnd(i, 333), SLATE, left); }
            pass = 0;
        }
        for (int i = 0, n = m.some(28, 12); i < n && m.quads() < 2150 - spare(m); i++) { float a = TAU * (i + rnd(i, 341)) / n, D = R * (1.05f + 0.22f * rnd(i, 342)); m.sprite(SMOKE, false, cos(a) * D, 0.4f + 0.9f * go * rnd(i, 343), sin(a) * D, r * (0.10f + 0.15f * go), i + e, alpha(blend(SAND, DUST, rnd(i, 344)), 0.8f * (1 - smooth((q - 6) / 12)))); }
        for (int i = 0, n = m.some(14, 8); i < n && m.quads() < 2150 - spare(m); i++) { float a = TAU * rnd(i, 351), D = r * 0.45f * rnd(i, 352) * go; m.sprite(SMOKE, false, cos(a) * D, r * (0.10f + 0.35f * go * rnd(i, 353)), sin(a) * D, r * (0.14f + 0.14f * go), i + e, alpha(blend(INK, SLATE, rnd(i, 354)), 0.9f * (1 - smooth((e - 0.3f) / 0.5f)))); }
    }

    // ------------------------------------------------------------------ what the summoned things share
    /** A puddle of the dark on the ground: torn edge, black to the rim. */
    private static void pool(MagicMesh m, float t, float x, float y, float z, float R, float long_, float on, int salt) {
        if (R < 0.05f || on < 0.02f) return;
        for (int o = 0; o < 2; o++) { for (int i = 0; i <= 40; i++) { float a = TAU * i / 40, rag = (i % 2 == 0 ? 0.80f + 0.32f * rnd(i % 40, salt) : 0.78f) + 0.05f * noise(i % 40, salt, t * 0.15f), w = R * rag + (o == 0 ? 0.05f : 0); m.node(x, y + o * 0.006f, z, 0.5f, 0.5f, alpha(o == 0 ? SLATE : INK, on)); m.node(x + cos(a) * w * long_, y + o * 0.006f, z + sin(a) * w, 0.5f, 0.5f, alpha(o == 0 ? SLATE : INK, on)); } m.net(SOFT, false, 2); }
    }
    /** A round wave runs through the ground: the blocks themselves hop up one after the other. */
    private static void hop(MagicMesh m, float q, float x, float y, float z, float far, float high, int salt) {
        float out = ease(q / 14), left = 1 - smooth((q - 6) / 8); if (q < 0 || left <= 0) return;
        for (int i = 0, n = m.some(far < 4 ? 13 : 30, far < 4 ? 7 : 14); i < n; i++) { float a = TAU * (i + 0.7f * rnd(i, salt)) / n, D = far * (0.18f + 0.82f * out) * (0.90f + 0.2f * rnd(i, salt + 1)), up = high * (0.35f + 0.8f * rnd(i, salt + 2)) * left * smooth(q); if (len(x + cos(a) * D - m.eye(0), 0, z + sin(a) * D - m.eye(2)) < 8 && far > 4) continue; bit(m, rnd(i, salt + 3) < 0.62f ? GRASS : rnd(i, salt + 3) < 0.85f ? DIRT : ROCK, x + cos(a) * D, y - 0.45f + up, z + sin(a) * D, far < 4 ? 0.50f : 0.95f, 0.5f * up * sin(a), -0.5f * up * cos(a)); }
    }
    /** Ragged black cracks in the ground that close again. */
    private static void cracks(MagicMesh m, float x, float y, float z, float far, float w0, int n, int salt) {
        if (w0 < 0.01f) return;
        for (int i = 0; i < n; i++) { float a = TAU * (i + 0.6f * rnd(i, salt)) / n, l = far * (0.4f + 0.6f * rnd(i, salt + 1)); for (int k = 0; k <= 5; k++) { float f = k / 5f, b = a + (rnd(i * 7 + k, salt + 2) - 0.5f) * 0.35f, w = w0 * (1 - f) * (0.7f + 0.6f * rnd(i * 5 + k, salt + 3)); m.node(x + cos(b) * l * f - sin(a) * w, y, z + sin(b) * l * f + cos(a) * w, 0.5f, 0.5f, INK); m.node(x + cos(b) * l * f + sin(a) * w, y, z + sin(b) * l * f - cos(a) * w, 0.5f, 0.5f, INK); } m.net(SOFT, false, 2); }
    }

    // ------------------------------------------------------------------ Shadow Embrace
    /** At the far side of the field, a little to the left, a hooded thing stands up out of the shadow, three times a man. Its torn sleeves come round both sides; every twenty ticks the hands close on what stands between them. */
    private static void embrace(MagicMesh m, float t, float dur, float r) {
        float end = t - (dur - 11), fall = smooth(end / 9), up = ease((t - 2) / 11), here = smooth(t / 4) * (1 - fall), beat = (float) Math.pow(0.5f + 0.5f * cos(TAU * t / 20), 4) * smooth((t - 14) / 5), turn = -0.42f, u = r / 7;
        dusk(0.9f * smooth(t / 6) * (1 - smooth((end - 3) / 7))); if (end > 0) beat = 1;
        pool(m, t, 0, 0.03f, 0, r * (0.12f + 0.98f * ease(t / 12)) * (1 - 0.93f * smooth((end - 5) / 6)), 1, 1, 501);
        float ct = cos(turn), st = sin(turn), S = 0.135f * u, bx = (1.02f - 0.10f * beat) * r, by = mix(-7.6f, -0.9f, up) * u - 7.4f * fall * fall * u;
        PaintFigure.rest(); PaintFigure.bend(0, 0.10f + 0.22f * beat, 0, 0.03f * sin(t * 0.13f)); PaintFigure.bend(2, 0.28f + 0.25f * beat, 0.14f * sin(t * 0.09f), 0.10f * sin(t * 0.07f)); PaintFigure.bend(1, -0.1f, 0, 0);
        SHADE.draw(m, bx * ct, by, bx * st, S, -1.5708f - turn, 0, 0.02f - by, 99, 0.1f, 0xFFFFFFFF);
        float out = ease((t - 5) / 13), top = by + 5.1f * u;
        for (pass = 1; pass <= 2; pass++) for (int side = -1; side <= 1; side += 2) {
            for (int i = 0; i <= 22; i++) {
                float f = i / 22f; sleeve(f, side, out, beat, r); float X = LX, Z = LZ, hi = (mix(top, 1.45f * u, smooth(f * 1.2f)) + 0.20f * u * sin(f * 9 + t * 0.2f)) * (1 - fall), rag = i % 2 == 0 ? 0 : 0.35f + 0.9f * rnd(i, 512 + side), lo = Math.max(0.02f, mix(hi * 0.62f, 0.25f, smooth(f * 1.5f)) - rag * u); hi = Math.max(0.03f, hi);
                float g = pass == 1 ? 0.055f * u : 0, fold = (i % 3 == 0 ? 0.28f : i % 3 == 1 ? 0.05f : -0.20f) * u;
                for (int j = 0; j <= 3; j++) { float w = j / 3f, y = mix(hi + g, lo - g, w), x = X + fold * w + 0.10f * u * sin(t * 0.2f + f * 8 + w * 2) * w, z = Z + side * (fold * 0.6f * w + 0.5f * u * w * (1 - f)); m.node(x * ct - z * st, Math.max(0.02f, y), x * st + z * ct, 0.5f, 0.5f, alpha(pass == 1 ? j == 0 || j == 3 ? FROST : SLATE : i % 3 == 0 ? j == 1 || j == 2 ? 0xFF1C2630 : DEEP : INK, here > 0.02f && out > 0.03f ? 1 : 0)); }
            }
            m.net(SOFT, false, 4);
        }
        pass = 0;
        for (int side = -1; side <= 1; side += 2) {                               // a starved hand at the end of each sleeve
            if (up < 0.5f || fall > 0.95f) continue; sleeve(0.90f, side, out, beat, r); float ax = LX, az = LZ; sleeve(1, side, out, beat, r); float dx = (LX - ax) * ct - (LZ - az) * st, dz = (LX - ax) * st + (LZ - az) * ct, l = Math.max(1e-4f, (float) Math.sqrt(dx * dx + dz * dz)), hx = LX * ct - LZ * st, hz = LX * st + LZ * ct, s = 0.062f * u, y = 1.12f * u * up - 2.6f * fall; dx /= l; dz /= l;
            float grip = 0.12f + 0.75f * beat; PaintFigure.rest(); PaintFigure.bend(0, 1.50f, 0, side * -1.25f); PaintFigure.bend(1, 0.10f + 0.3f * beat, 0, 0); PaintFigure.bend(2, 0.1f + 0.2f * beat, 0, 0); for (int k = 0; k < 3; k++) { PaintFigure.bend(3 + k * 2, grip * (0.8f + 0.1f * k), 0, (1 - k) * 0.16f); PaintFigure.bend(4 + k * 2, grip, 0, 0); } PaintFigure.bend(9, grip * 0.4f, 0, -0.2f); PaintFigure.bend(10, 0.2f, 0, 0.2f);
            THIN.draw(m, hx - dx * 34 * s, y, hz - dz * 34 * s, s, (float) Math.atan2(dx, dz), 0, -99, 99, 0.1f, 0xFFFFFFFF);
        }
        // what it drinks runs over the ground to the caster at every bite
        float sip = frac(t / 20), drink = smooth((t - 16) / 4) * (1 - fall) * smooth(sip * 8) * (1 - smooth((sip - 0.6f) * 4));
        if (drink > 0) for (int i = 0, n = m.some(6, 4); i < n; i++) { float a = -0.42f + 1.5f * ((i + rnd(i, 521)) / n * 2 - 1), h = ease(sip * 1.9f); for (int k = 0; k <= 9; k++) { float f = k / 9f, q = clamp(h * 1.25f - 0.45f * (1 - f)), R = mix(0.75f * r, 0.45f, q), b = a + 0.35f * sin(q * 5 + i); dot(cos(b) * R, 0.06f, sin(b) * R, k == 0 || k == 9 ? 0 : 0.13f * u * sin(3.1416f * f) * (0.7f + 0.6f * rnd(i * 11 + k, 522))); } stroke(m, 0, 1, DEEP, SLATE, drink); strokes = 0; }
        for (pass = 1; pass <= 2; pass++) for (int i = 0, n = m.some(16, 9); i < n; i++) { float a = TAU * (i + 0.8f * rnd(i, 531)) / n, live = frac(t * 0.03f + rnd(i, 532)), l = r * (0.10f + 0.16f * rnd(i, 533)) * sin(3.1416f * live) * here, c = cos(a), z = sin(a), R = r * (0.93f + 0.1f * rnd(i, 534)); hook(m, c * R, 0, z * R, c * 0.1f, 0.98f, z * 0.1f, -c, 0, -z, l, 0.16f * l + 0.05f, 1.6f, SLATE, 1); }
        pass = 0;
        for (int i = 0, n = m.some(22, 9); i < n; i++) { float a = TAU * rnd(i, 541) + t * 0.01f, R = r * (0.78f + 0.36f * rnd(i, 542)); m.sprite(SMOKE, false, cos(a) * R, 0.15f + 0.5f * rnd(i, 543), sin(a) * R, r * (0.08f + 0.09f * rnd(i, 544)), i + t * 0.02f, alpha(blend(INK, DEEP, rnd(i, 545)), 0.85f * here)); }
        if (end > 2) dirtless(m, end - 2, r);
    }
    private static float LX, LZ;
    /** A point of the sleeve: from the shoulder at the far end in a wide bow round the side, the hand turned in again. */
    private static void sleeve(float f, int side, float out, float beat, float r) { float g = f * out, a = 0.13f + (mix(1.45f, 0.95f, beat) - 0.13f) * g, R = r * (mix(1.0f, mix(0.62f, 0.52f, beat), g * g) + 0.22f * sin(3.1416f * g)); a -= 0.55f * smooth((g - 0.75f) * 4); LX = cos(a) * R; LZ = sin(a) * R * side; }
    /** The cloth falls flat: a low splash of ink where the sleeves met. */
    private static void dirtless(MagicMesh m, float q, float r) { float k = sin(3.1416f * clamp(q / 8)); for (pass = 1; pass <= 2; pass++) for (int i = 0, n = m.some(14, 8); i < n; i++) { float a = TAU * (i + rnd(i, 551)) / n, c = cos(a), z = sin(a), R = r * 0.8f * (1 - 0.8f * smooth((q - 2) / 7)); hook(m, c * R, 0, z * R, c * 0.5f, 0.85f, z * 0.5f, c, -0.3f, z, r * (0.10f + 0.14f * rnd(i, 552)) * k, 0.13f * k, 1.9f, FROST, 1); } pass = 0; }

    // ------------------------------------------------------------------ Black Hole Collapse
    static final float FALL_IN = 72;
    /** A hole hangs over the field, cold and without fire. The land under it stands up into it like the trunk of a tree. Then the hole is gone, and the land comes down again. */
    private static void landfall(MagicMesh m, float t, float dur, float r) {
        float q = t - FALL_IN, grown = ease(t / 16), H = 0.52f * r, R = 0.205f * r * grown * (1 + 0.02f * sin(t * 1.9f)), last = clamp((t - FALL_IN + 5) / 5), stand = smooth((t - 6) / 16) * (q > 0 ? Math.max(0, 1 - q * q / 40) : 1), e = clamp(q / (dur - FALL_IN));
        dusk(smooth(t / 6) * (1 - smooth((q - 12) / 14)));
        if (q < 0) R *= 1 + 0.10f * sin(last * 3.1416f) - 0.97f * last * last * last;
        trunk(m, t, r, H - R * 0.55f, stand, q);
        if (q < 0) {
            m.orb(MOON, false, 0, H, 0, R, 0, INK, EVEN, 22);
            m.facing(0, H, 0, SEE); float rx = SEE[3], rz = SEE[5], ux = SEE[6], uy = SEE[7], uz = SEE[8];
            for (int o = 0; o < 2; o++) { for (int i = 0; i <= 44; i++) { float a = TAU * i / 44 + 0.3f, lump = clamp(0.35f + 0.75f * noise(i % 44, 561, t * 0.12f) + 0.5f * sin(a * 2 + 0.6f)), D = R * (1.03f + 0.05f * lump); m.point(rx * cos(a) * D + ux * sin(a) * D, H + uy * sin(a) * D, rz * cos(a) * D + uz * sin(a) * D, R * (o == 0 ? 0.085f : 0.022f) * lump, o == 0 ? FROST : WHITE); } m.ribbon(SOFT, false, 0, 0.5f); }
            for (int i = 0, n = m.some(11, 6); i < n; i++) {                       // the sky bent round it: dry broken arcs of the brush
                float a0 = TAU * rnd(i, 571) + t * 0.035f * (0.6f + rnd(i, 572)), long_ = 0.45f + 1.1f * rnd(i, 573), D = R * (1.25f + 1.05f * rnd(i, 574)) * (1 - 0.5f * last), w = R * (0.03f + 0.06f * rnd(i, 575)); for (int k = 0; k <= 7; k++) { float f = k / 7f, a = a0 + long_ * f, d = D * (1 - 0.12f * f); dot(rx * cos(a) * d + ux * sin(a) * d, H + uy * sin(a) * d, rz * cos(a) * d + uz * sin(a) * d, k == 7 ? 0 : w * (k == 0 ? 0.3f : 1 - 0.7f * f) * (0.7f + 0.6f * rnd(i * 9 + k, 576))); } stroke(m, 0, 1, i % 3 == 0 ? FROST : i % 3 == 1 ? DEEP : SLATE, INK, grown); strokes = 0;
            }
            for (int i = 0, n = m.some(12, 6); i < n; i++) {                       // long dark strokes come down out of the sky and over the field, and end in it
                float u = frac(t * 0.045f + rnd(i, 581)), a = TAU * (i + rnd(i, 582)) / n, el = 0.15f + 1.0f * rnd(i, 583), far = r * (1.1f + 0.5f * rnd(i, 584)), on = smooth((t - 4) / 6); for (int k = 0; k <= 9; k++) { float f = k / 9f, v = clamp(1.35f * u - 0.35f * (1 - f)), d = mix(far, R * 0.7f, (float) Math.pow(v, 1.6f)), b = a + 1.1f * v * v; dot(cos(b) * cos(el) * d, H + sin(el) * d * (0.8f - 0.3f * v), sin(b) * cos(el) * d, k == 0 || k == 9 ? 0 : r * (0.010f + 0.020f * rnd(i, 585)) * sin(3.1416f * f)); } ink(m, 0.03f, i % 3 == 0 ? FROST : SLATE, on * smooth(u * 5) * (1 - smooth((u - 0.85f) * 6)));
            }
        } else if (q < 4) {                                                        // one hair of light where it was
            float k = 1 - q / 4; m.facing(0, H, 0, SEE); m.streak(SOFT, false, SEE[3] * -r * 0.55f * k, H, SEE[5] * -r * 0.55f * k, SEE[3] * r * 1.1f * k, 0, SEE[5] * r * 1.1f * k, 0.05f * k + 0.01f, WHITE, WHITE); 
        }
        // the turf round it is drawn in along the ground
        if (q < 0) for (int i = 0, n = m.some(34, 12); i < n; i++) { float u = frac(t * 0.05f + rnd(i, 591)), a = TAU * (i + rnd(i, 592)) / n + 0.5f * u, D = r * mix(1.5f, 0.5f, u * u), v = r * 0.12f * (0.4f + u); m.streak(SOFT, false, cos(a) * (D + v), 0.10f + 0.6f * rnd(i, 593) * u, sin(a) * (D + v), -cos(a) * v, 0.05f, -sin(a) * v, 0.045f, alpha(SAND, 0), alpha(i % 3 == 0 ? 0xFF55703A : SAND, 0.9f * grown * smooth(u * 4) * smooth((1 - u) * 5))); }
        if (q > 2.5f) { float w = q - 2.5f; hop(m, w, 0, 0, 0, r * 1.15f, 1.3f, 601); if (w < 22) dirt(m, w, clamp(w / 22), r, ease(w / 9)); cracks(m, 0, 0.035f, 0, r * 0.95f * ease(w / 3), 0.24f * (1 - smooth((e - 0.6f) / 0.4f)), 11, 611); }
    }
    /** The land that stands up: a twisted neck of earth, thick at the foot, black where the hole drinks it, with its own blocks climbing round it. */
    private static void trunk(MagicMesh m, float t, float r, float high, float on, float q) {
        if (on > 0.02f) for (int o = 0; o < 2; o++) {
            for (int i = 0; i <= 22; i++) for (int j = 0; j <= 8; j++) { float f = j / 8f, a = TAU * i / 22 + 2.2f * f + t * 0.05f * (0.3f + f), ridge = i % 22 % 3 == 0 ? 1.25f : 0.85f + 0.25f * rnd(i % 22, 621), D = r * (0.045f + 0.34f * (float) Math.pow(1 - f, 2.6f) + 0.045f * f * f) * (f > 0.9f ? 1 : ridge) + (o == 0 ? 0.05f : 0), y = high * on * (float) Math.pow(f, 1.25f) + (j == 0 ? 0.02f : 0); int col = o == 0 ? blend(0xFF6E5F50, FROST, f) : blend(i % 3 == 0 ? 0xFF46301F : 0xFF231811, INK, smooth(f * 1.35f)); m.node(cos(a) * D, y, sin(a) * D, 0.5f, 0.5f, alpha(col, o == 0 && (i % 3 != 0 || j < 2) ? 0 : 1)); }
            m.net(SOFT, false, 9);
        }
        for (int i = 0, n = m.some(44, 16); i < n; i++) {                          // sods, stones and earth on their way up; when the hole is gone they fall
            float u = frac(Math.min(t, FALL_IN) * (0.014f + 0.010f * rnd(i, 631)) + rnd(i, 632)), a = TAU * rnd(i, 633) + 5 * u + 0.05f * Math.min(t, FALL_IN), f = u, D = r * (0.10f + 0.50f * (float) Math.pow(1 - f, 2.4f)) * (0.95f + 0.3f * rnd(i, 634)), y = 0.1f + high * 0.96f * (float) Math.pow(f, 1.3f), s = (0.35f + 0.75f * rnd(i, 635) * rnd(i, 636)) * smooth(u * 9) * (1 - 0.65f * f) * smooth((t - 5 - 9 * rnd(i, 637)) / 5) * (u > 0.93f && q < 0 ? (1 - u) / 0.07f : 1);
            if (q > 0) { float o = q * (0.02f + 0.045f * rnd(i, 638)) * r / 4; D += o; y = Math.max(0.3f * s, y + 0.10f * q - 0.035f * q * q); s *= 1 - smooth((q - 16) / 10); }
            bit(m, i % 5 < 2 ? GRASS : i % 5 == 2 ? DIRT : i % 5 == 3 ? ROCK : CHIP, cos(a) * D, y, sin(a) * D, s, 0.12f * Math.min(t, FALL_IN + 12) * (0.4f + rnd(i, 639)) + i, i * 2 + 0.08f * Math.min(t, FALL_IN + 12));
        }
    }

    // ------------------------------------------------------------------ Umbral Lance
    static final float SPEED = 1.7f;
    /** A thorn as long as a horse grows out of a crack in the air beside the shoulder and is gone; where it strikes, a black briar bursts out of the wound and nails it to the ground. */
    private static void lance(MagicMesh m, float t, float dur, float len, float p) { p *= 1.25f;
        float HIT_ = (len + 0.6f) / SPEED, k = Math.min(t, HIT_), x = -0.9f + SPEED * k, side = 1 - smooth(x / (0.55f * len)), y = 0.42f * side - 0.02f, z = 0.80f * side, q = t - HIT_, s = 0.052f, e = clamp(q / (dur - HIT_));
        dusk(0.8f * smooth(t / 3) * (1 - smooth((t - 0.8f * dur) / 6)));
        float open = smooth(t / 1.2f) * (1 - smooth((t - 4) / 5));                 // the crack it comes out of
        if (open > 0) { for (pass = 1; pass <= 2; pass++) for (int i = 0; i < 3; i++) { for (int j = 0; j <= 8; j++) { float f = j / 4f - 1; dot(-0.35f + 0.10f * i, 0.42f + f * 0.85f * (1 - 0.25f * i), 0.80f + 0.16f * (rnd(j, 641 + i) - 0.5f) + 0.10f * (i - 1), (0.26f - 0.06f * i) * (1 - f * f) * open * (0.7f + 0.5f * rnd(j, 645 + i))); } ink(m, 0.03f, FROST, 1); } pass = 0; }
        float rot = 0.55f * k + (q > 0 ? 0.05f * sin(q * 2.6f) * Math.max(0, 1 - q / 8) : 0), sink = e > 0.62f ? smooth((e - 0.62f) / 0.25f) : 0;
        PaintFigure.rest(); PaintFigure.bend(0, q > 0 ? 0.03f * sin(q * 3.1f) * Math.max(0, 1 - q / 7) : 0, 0, rot); int first = m.quads();
        if (sink < 1) LANCE.draw(m, x, y, z, s * p, 1.5708f - 0.05f * side, 0, -99, 99, 0.1f, 0xFFFFFFFF);
        for (int i = first; i < m.quads(); i++) { float mx = m.pos[i * 12]; if (mx < -0.35f || sink > 0 && rnd(i / 6, 651) < sink) for (int c = 0; c < 4; c++) m.col[i * 4 + c] &= 0xFFFFFF; }      // it is only there where it has left the crack; at the end it goes piece by piece
        float tail = Math.min(7.5f, x + 0.4f), gone_ = 1 - smooth(q / 4);
        if (tail > 0.5f && gone_ > 0) for (pass = 1; pass <= 2; pass++) for (int i = 0, n = m.some(15, 8); i < n; i++) {      // torn strokes hang behind it, thick and few
            float a = TAU * i / n + 0.8f * rnd(i, 661), R = (0.10f + 0.34f * rnd(i, 662)) * p, L = tail * (0.30f + 0.70f * rnd(i, 663)), off = 0.8f + 1.6f * rnd(i, 664); for (int j = 0; j <= 6; j++) { float f = j / 6f, X = x - off - L * f + (q > 0 ? q * 0.5f : 0), sd = 1 - smooth(X / (0.55f * len)), b = a + 1.3f * f + 0.3f * k * 0.5f, w = R * (0.6f + 0.9f * f); dot(Math.max(-0.35f, X), 0.42f * sd + sin(b) * w, 0.80f * sd + cos(b) * w, j == 6 || j == 0 ? 0 : 0.11f * p * (1 - 0.8f * f) * gone_); } ink(m, 0.022f, i % 4 == 0 ? FROST : SLATE, 1);
        }
        pass = 0;
        for (int i = 0, n = m.some(16, 7); i < n; i++) { float X = 1.5f + (len - 2) * (i + rnd(i, 671)) / n, o = t - (X + 0.9f) / SPEED; if (o < 0 || o > 8) continue; float sd = i % 2 == 0 ? 1 : -1; bit(m, i % 3 == 0 ? DIRT : GRASS, X, -1.45f + 0.24f * o - 0.030f * o * o, sd * (0.15f + 0.07f * o), 0.17f + 0.18f * rnd(i, 672), o * 0.5f, i + o * 0.3f); }
        { float X1 = Math.min(x, len), left = 1 - smooth((t - 15) / 12); if (X1 > 1 && left > 0) { for (int j = 0; j <= 14; j++) { float f = j / 14f, X = 0.8f + (X1 - 0.8f) * f, w = 0.13f * left * (0.4f + 0.9f * rnd(j, 675)) * (f > 0.97f || f < 0.03f ? 0.1f : 1); m.node(X, -1.465f, 0.05f * sin(j * 2) - w, 0.5f, 0.5f, 0xFF1A120C); m.node(X, -1.465f, 0.05f * sin(j * 2) + w, 0.5f, 0.5f, 0xFF1A120C); } m.net(SOFT, false, 2); } }
        if (q > 0) briar(m, q, e, len, p);
    }
    private static void briar(MagicMesh m, float q, float e, float x, float p) {
        float grow = ease(q / 3.5f) * (1 + 0.05f * sin(q * 1.3f)), die = smooth((e - 0.58f) / 0.34f);
        for (pass = 1; pass <= 2; pass++) {
            for (int i = 0; i < 10; i++) {                                         // spines out of the wound, thick and nearly straight, mostly back and up, no two the same way
                float a = TAU * (i + 0.8f * rnd(i, 681)) / 10, b = -0.3f + 1.2f * rnd(i, 682), cx = -sin(b), cy = cos(a) * cos(b), cz = sin(a) * cos(b), l = (1.0f + 1.0f * rnd(i, 683) + (i % 3 == 0 ? 1.3f : 0)) * p * grow, drop = die * die * 1.4f; if (cy < -0.2f) l *= 0.55f; l *= 1 - die * (0.4f + 0.6f * rnd(i, 685));
                hook(m, x + cx * 0.1f, -drop, cz * 0.1f, cx, cy, cz, cz * 0.6f, -0.5f, -cx, l, 0.24f * p * (1 - die), 0.25f + 0.25f * rnd(i, 687), i % 3 == 0 ? BONE : FROST, 1);
            }
            for (int i = 0; i < 7; i++) { float a = TAU * (i + 0.5f * rnd(i, 691)) / 7, c = cos(a), z = sin(a), D = (1.0f + 0.5f * rnd(i, 693)) * p, g = ease((q - 1 - 0.4f * i) / 3) * (1 - die); hook(m, x + c * D, -1.5f, z * D, c * 0.10f, 1, z * 0.10f, -c, 0.1f, -z, (1.2f + 1.5f * rnd(i, 692)) * p * g, 0.27f * p * g, 0.9f, SLATE, 1); }      // and seven more out of the ground, bent over it
        }
        pass = 0;
        pool(m, q, x, -1.463f, 0, 1.5f * p * ease(q / 4) * (1 - smooth((e - 0.75f) / 0.25f)), 1, 1, 695);
        for (int i = 0, n = m.some(15, 7); i < n; i++) { float a = TAU * rnd(i, 696), v = (0.4f + 2.6f * rnd(i, 697)) * ease(q / 7) * p, Y = 0.2f + 0.26f * q * rnd(i, 698) - 0.026f * q * q; if (Y < -1.4f) continue; dot(x + cos(a) * v, Y, sin(a) * v, 0); dot(x + cos(a) * (v - 0.10f), Y + 0.04f, sin(a) * (v - 0.10f), 0.055f); dot(x + cos(a) * (v - 0.34f), Y + 0.02f * q * 0.5f, sin(a) * (v - 0.34f), 0); ink(m, 0.018f, SLATE, 1); }
        if (die > 0) for (int i = 0, n = m.some(16, 8); i < n; i++) { float a = TAU * rnd(i, 701), D = (0.2f + 1.9f * rnd(i, 702)) * p, w = q - 0.6f * 1, Y = 1.2f * rnd(i, 703) - 3.2f * die * die; if (Y < -1.4f) Y = -1.4f; float v = 0.16f * (1 - smooth((die - 0.7f) / 0.3f)); dot(x + cos(a) * D - v, Y, sin(a) * D, 0); dot(x + cos(a) * D, Y + v * 0.7f, sin(a) * D, 0.07f * v / 0.16f); dot(x + cos(a) * D + v, Y + 0.1f * v, sin(a) * D, 0); ink(m, 0.014f, i % 4 == 0 ? BONE : SLATE, 1); }
    }

    // ------------------------------------------------------------------ Gloom Cloak
    /** Something hooded stands up behind the caster, lays its own mantle round him and goes into it. The mantle lives: torn hem, black smoke, two starved hands that keep hold of the shoulders. The body looks along +x, its feet at 0. */
    private static void cloak(MagicMesh m, float t, float dur) {
        float end = t - (dur - 13), off = clamp(end / 13), up = ease((t - 1) / 8), go = smooth((t - 14) / 7), wear = smooth((t - 7) / 9) * (1 - smooth(off * 1.6f)); boolean own = Math.abs(m.eye(0)) < 0.6f && Math.abs(m.eye(2)) < 0.6f && m.eye(1) < 2.4f && m.eye(1) > 1;
        dusk(0.45f * smooth(t / 5) * (1 - smooth(off)));
        pool(m, t, -0.15f, 0.025f, 0, 1.35f * smooth(t / 6) * (1 - 0.35f * go) * (1 - off), 1, 1, 711);
        if (go < 1 && !own) { float s = 0.053f; PaintFigure.rest(); PaintFigure.bend(0, 0.12f + 0.55f * go, 0, 0.05f * sin(t * 0.3f)); PaintFigure.bend(2, 0.30f + 0.5f * go, 0, 0.12f); SHADE.draw(m, -0.95f + 0.45f * go, mix(-2.8f, 0, up) - 1.3f * go * go, 0, s * (1 - 0.35f * go), 1.5708f, 0, -99, 99, 0.1f, 0xFFFFFFFF); }
        if (wear > 0.02f) {
            float blow = 0.5f + 0.5f * sin(t * 0.11f);
            for (pass = 1; pass <= 2; pass++) {
                for (int i = 0; i <= 26; i++) { float f = i / 13f - 1, a = 3.1416f - f * 1.95f, tongue = i % 2 == 0 ? 0.10f + 0.28f * rnd(i, 721) : 0, full = 1.50f + (i % 2 == 0 ? 0 : 0.32f + 0.25f * rnd(i, 722)) , c = cos(a), z = sin(a);
                    for (int j = 0; j <= 5; j++) { float w = j / 5f, y0 = 1.53f - 0.10f * Math.abs(f), y = y0 - (full - 0.12f - (Math.abs(f) > 0.8f ? 0.5f : 0)) * w * wear, flare = 0.02f + 0.62f * w * w + 0.10f * w, wavy = 0.10f * w * sin(t * 0.33f + f * 6 + w * 3), D = 1 + flare * 0.5f, g = pass == 1 ? 0.028f : 0; y = Math.max(0.03f, y + (w > 0.8f ? tongue : 0));
                        float X = c * (0.24f * D + 0.5f * flare + wavy) - (0.30f + 0.35f * blow) * w * w, Z = z * (0.50f + 0.45f * flare + wavy * 0.6f); m.node(X + c * g, y + (j == 0 ? g : j == 5 ? -g : 0), Z + z * g * 1.5f, 0.5f, 0.5f, pass == 1 ? (j == 0 || i == 0 || i == 26 || j == 5 ? FROST : SLATE) : i % 4 == 1 && j > 0 && j < 5 ? 0xFF1C2630 : i % 2 == 0 ? DEEP : INK); } }
                m.net(SOFT, false, 6);
                if (!own) { for (int i = 0; i <= 12; i++) { float f = i / 6f - 1, a = 3.1416f - f * 2.05f, c = cos(a), z = sin(a), g = pass == 1 ? 0.016f : 0; for (int j = 0; j <= 4; j++) { float w = j / 4f, el = w * 1.5708f, D = (0.42f + g) * (float) Math.pow(Math.max(0, cos(el * 0.98f)), 0.40f), y = 1.44f + 0.26f * w + (0.40f + g) * sin(el) ; m.node(c * D - 0.05f * w + (Math.abs(f) > 0.9f ? 0.09f * w : 0), mix(1.40f, y, wear), z * D * 0.98f, 0.5f, 0.5f, pass == 1 ? (i == 0 || i == 12 || j == 0 ? FROST : 0xFF1C2630) : i % 3 == 0 && j < 4 ? 0xFF1C2630 : i % 3 == 1 ? DEEP : INK); } } m.net(SOFT, false, 5); }
                for (int i = 0, n = own ? 0 : m.some(13, 7); i < n; i++) {          // what stands off it: like smoke with claws, always backwards
                    float live = frac(t * 0.035f + rnd(i, 731)), f = (i + 0.5f) / n * 2 - 1, a = 3.1416f - f * 1.5f, h = 0.25f + 1.2f * rnd(i, 732), l = (0.25f + 0.55f * rnd(i, 733)) * sin(3.1416f * live) * wear, w = 1.5f - h; hook(m, cos(a) * (0.30f + 0.3f * w * w) - 0.3f * w * w, h, sin(a) * (0.52f + 0.28f * w), cos(a) * 0.8f - 0.4f, 0.15f, sin(a) * 0.7f, -0.4f, 0.95f, 0, l, 0.10f * wear, 1.5f, SLATE, 1); }
            }
            pass = 0;
            if (!own) for (int side = -1; side <= 1; side += 2) {                  // the hands on the shoulders
                float s = 0.0195f, grip = 0.55f + 0.10f * sin(t * 0.21f + side); PaintFigure.rest(); PaintFigure.bend(0, 0.15f, 0, side * 0.12f); PaintFigure.bend(1, 0.55f, 0, 0); PaintFigure.bend(2, 0.75f, 0, 0); for (int k = 0; k < 3; k++) { PaintFigure.bend(3 + k * 2, grip * 0.7f, 0, (1 - k) * 0.2f); PaintFigure.bend(4 + k * 2, grip, 0, 0); } PaintFigure.bend(9, 0.4f, 0, 0.1f); PaintFigure.bend(10, 0.3f, 0, 0.3f);
                THIN.draw(m, -0.52f, 1.56f - 46 * s * wear, side * 0.40f, s, 1.5708f, 0, 0.35f, 99, 0.25f, 0xFFFFFFFF); }
        }
        for (int i = 0, n = m.some(16, 7); i < n; i++) { float u = frac(t * 0.04f + rnd(i, 741)), a = 1.6f + 3.1f * rnd(i, 742), R = 0.55f + 0.6f * u; if (own && cos(a) > -0.3f) continue; m.sprite(SMOKE, false, cos(a) * R - 0.5f * u, 0.12f + 0.55f * u * rnd(i, 743), sin(a) * R, 0.20f + 0.25f * u, i + t * 0.03f, alpha(blend(INK, DEEP, rnd(i, 744)), 0.85f * wear * smooth(u * 4) * (1 - smooth((u - 0.6f) / 0.4f)))); }
        if (t < 16) for (pass = 1; pass <= 2; pass++) for (int i = 0; i < 9; i++) { float a = TAU * (i + 0.5f * rnd(i, 751)) / 9, l = (0.5f + 0.7f * rnd(i, 752)) * smooth((t - 1 - 0.5f * i) / 5) * (1 - smooth((t - 11) / 4)), c = cos(a), z = sin(a); hook(m, c * 1.0f - 0.15f, 0, z, -c * 0.4f, 0.9f, -z * 0.4f, -z * 0.8f, 0.4f, c * 0.8f, l, 0.12f, 1.1f, SLATE, 1); }
        pass = 0;
        if (off > 0) for (int i = 0, n = m.some(40, 16); i < n; i++) {              // it tears itself off: rags that beat like wings and go up and back
            float u = clamp(off * 1.3f - 0.3f * rnd(i, 761)), a = 3.1416f + (rnd(i, 762) - 0.5f) * 3.6f, h = 0.2f + 1.4f * rnd(i, 763), s = (0.08f + 0.13f * rnd(i, 764)) * smooth(u * 6) * (1 - smooth((u - 0.6f) / 0.4f)), X = cos(a) * 0.4f - 2.6f * u * u * (0.5f + rnd(i, 765)) , Y = h + 1.8f * u * rnd(i, 766), Z = sin(a) * (0.55f + 1.6f * u), flap = 0.9f * sin(t * 1.3f + i * 2); if (s < 0.02f) continue;
            for (int w = -1; w <= 1; w++) { float o = Math.abs(w); m.node(X - s * 0.6f * o - s, Y + s * flap * o, Z + w * s * 1.5f, 0.5f, 0.5f, INK); m.node(X + s * (1 - 0.9f * o), Y + s * flap * o * 1.1f, Z + w * s * 1.5f, 0.5f, 0.5f, i % 3 == 0 ? SLATE : DEEP); } m.net(SOFT, false, 2); }
        if (own && wear > 0.02f) for (int side = -1; side <= 1; side += 2) for (int i = 0; i < 3; i++) hook(m, 1.0f, 1.24f - 0.03f * i, side * (0.42f + 0.13f * i), 0.1f, 0.95f, side * 0.1f, 0.2f, 0.2f, side, (0.14f + 0.08f * rnd(i, 771) + 0.03f * sin(t * 0.3f + i)) * wear, 0.05f, 1.3f, SLATE, 1);      // in your own eyes only the edge of the collar
    }

    // ------------------------------------------------------------------ Void Snare
    /** Two half rings of ribs lie open in a puddle of dark under the target and clap shut. Every eleven ticks they gape a little and wrench tighter, and ink is squeezed out between the ribs. At the last one the cage breaks inward and the puddle swallows the pieces. */
    private static void snare(MagicMesh m, float t, float dur, float r) {
        float u = r / 1.5f, end = t - (dur - 11), open = smooth(t / 2.5f), snap = clamp((t - 2.6f) / 2.2f), beat = t - 4.8f, hit = 99, tight = 0, gape = 0;
        for (int k = 0; k < 5; k++) { float q = beat - 11 * k; if (q > -3.2f && q < 0 && k > 0) gape = smooth((q + 3.2f) / 2.4f); if (q >= 0) { hit = q; if (k > 0) tight += Math.min(1, ease(q / 1.6f)); } }
        float cave = end <= 0 ? 0 : clamp(end / 3.2f), kick = hit < 6 ? sin(hit * 2.6f) * (1 - hit / 6) : 0, sink = smooth((end - 3.5f) / 6), out = 1 - smooth((end - 4) / 6);
        dusk(0.75f * smooth(t / 4) * (1 - smooth((end - 3) / 7)));
        pool(m, t, 0, 0.028f, 0, (1.62f - 0.09f * tight + 0.10f * gape) * r * open * out, 1, 1, 781);
        float A = -1.05f + 1.33f * snap * snap - 0.015f * tight - 0.24f * gape * (1 - cave) - 0.06f * kick + 0.95f * cave * cave, s = 0.080f * u * (1 - 0.042f * tight + 0.03f * gape - 0.42f * cave * cave);
        if (sink < 1) { PaintFigure.rest(); PaintFigure.bend(0, 0.05f * kick, 0, 0.09f * kick); PaintFigure.bend(1, 0, 0, -A); PaintFigure.bend(2, 0, 0, A - 0.06f * snap); int first = m.quads(); TRAP.draw(m, 0, mix(-1.6f, -0.05f, open) - 0.35f * cave - 1.9f * sink, 0, s, 1.15f + 0.13f * tight, 0, -99, 99, 0.1f, 0xFF8E8A84); under2(m, first); }
        float hold = ease((t - 4) / 6) * (1 - smooth((end - 3) / 4)), w0 = 1 - 0.09f * tight;
        for (pass = 1; pass <= 2; pass++) for (int i = 0; i < 5; i++) {              // ropes of ink wind up the one that is held, one more turn at every wrench
            float a0 = TAU * i / 5 + 0.6f, h = (0.7f + 0.95f * rnd(i, 791)) * u * hold; for (int k = 0; k <= 12; k++) { float f = k / 12f, a = a0 + (2.0f + 1.4f * rnd(i, 792) + 0.55f * tight) * f, D = mix(0.95f * w0, 0.40f - 0.03f * tight, smooth(f * 1.7f)) * u * (1 - 0.6f * cave); dot(cos(a) * D, 0.03f + h * f, sin(a) * D, k == 12 ? 0 : (0.105f - 0.06f * f + 0.012f * tight) * hold * (0.8f + 0.5f * rnd(i * 13 + k, 793))); } ink(m, 0.022f, i % 2 == 0 ? FROST : SLATE, hold > 0.03f ? 1 : 0); }
        // squeezed out between the ribs: thick tongues that shoot out, bend down and run into the puddle
        float jet = hit < 9 && t > 4.8f && end < 8 ? hit : -1;
        if (jet >= 0) { int turn = Math.round((beat - hit) / 11); float far = ease(jet / 3.5f), thin = 1 - smooth((jet - 4) / 5);
            for (pass = 1; pass <= 2; pass++) for (int i = 0, n = m.some(8, 5); i < n; i++) { float a = TAU * (i + 0.7f * rnd(i, 811 + turn)) / n, c = cos(a), z = sin(a), l = (0.9f + 1.0f * rnd(i, 812 + turn)) * u * far, y0 = (0.55f + 0.75f * rnd(i, 813 + turn)) * u, fall = 0.06f * jet * jet; for (int k = 0; k <= 7; k++) { float f = k / 7f, D = 0.62f * u + l * f; dot(c * D, Math.max(0.05f, y0 + 0.55f * l * f - (0.75f + fall) * l * f * f), z * D, k == 7 ? 0 : (0.06f + 0.10f * f * (1.15f - f) * 3) * thin * (0.7f + 0.6f * rnd(i, 814))); } ink(m, 0.02f, i % 3 == 0 ? FROST : SLATE, 1); }
            pass = 0;
            for (int i = 0, n = m.some(14, 7); i < n; i++) { float a = TAU * rnd(i, 815 + turn), v = (0.8f + 0.24f * jet * (0.5f + rnd(i, 816))) * u, Y = (0.8f + 0.5f * rnd(i, 817)) * u + 0.22f * jet - 0.055f * jet * jet, g = 0.05f + 0.05f * rnd(i, 818); if (Y < 0.05f) continue; dot(cos(a) * (v - 0.22f), Y + 0.05f, sin(a) * (v - 0.22f), 0); dot(cos(a) * v, Y, sin(a) * v, g); dot(cos(a) * (v + 0.10f), Y - 0.02f, sin(a) * (v + 0.10f), 0); ink(m, 0.014f, SLATE, 1); }
            if (turn == 0) for (int i = 0, n = m.some(6, 3); i < n; i++) { float a = TAU * (i + rnd(i, 819)) / n, v = 1.2f * u + 0.16f * jet, Y = 0.15f + 0.33f * jet - 0.05f * jet * jet; if (Y > -0.1f) bit(m, i % 2 == 0 ? GRASS : DIRT, cos(a) * v, Y, sin(a) * v, 0.18f + 0.14f * rnd(i, 820), jet * 0.5f, i); } }
        // the end: splinters of the cage fall IN, turning, and go down with it
        if (end > 1.5f && end < 10) for (int i = 0, n = m.some(18, 9); i < n; i++) { float q = clamp((end - 1.5f - 1.2f * rnd(i, 826)) / 6.5f), a = TAU * (i + rnd(i, 827)) / n + 1.6f * q, D = (1.05f + 0.4f * rnd(i, 828)) * u * (1 - q), Y = (0.4f + 1.5f * rnd(i, 829)) * u * (1 - q * q) + 0.5f * sin(3.1416f * q), l = (0.22f + 0.30f * rnd(i, 830)) * u * (1 - 0.5f * q), b = t * 0.8f + i; if (q <= 0 || q >= 1) continue; dot(cos(a) * D - cos(b) * l, Y - sin(b) * l, sin(a) * D, 0.05f * u); dot(cos(a) * D, Y, sin(a) * D, 0.07f * u); dot(cos(a) * D + cos(b) * l, Y + sin(b) * l, sin(a) * D, 0); if (i % 2 == 0) { stroke(m, 0.02f, 1, INK, INK, 1); stroke(m, 0, 1, 0xFF6E6C68, 0xFFA8A49C, 1); strokes = 0; } else ink(m, 0.02f, SLATE, 1); }
        for (pass = 1; pass <= 2; pass++) for (int i = 0, n = m.some(15, 8); i < n; i++) { float a = TAU * (i + 0.7f * rnd(i, 801)) / n, live = frac(t * 0.04f + rnd(i, 802)), c = cos(a), z = sin(a), R = 1.40f * r * w0 * (1 - 0.7f * cave), l = r * (0.18f + 0.34f * rnd(i, 803)) * (0.25f + 0.75f * sin(3.1416f * live) + 0.5f * gape) * open * out; hook(m, c * R, 0, z * R, c * 0.25f, 0.95f, z * 0.25f, -c * 0.8f - z * 0.5f, 0, -z * 0.8f + c * 0.5f, l, 0.10f + 0.10f * l, 1.8f, SLATE, 1); }
        pass = 0;
        for (int i = 0, n = m.some(12, 6); i < n; i++) { float a = TAU * rnd(i, 821) + t * 0.02f, R = r * (0.75f + 0.65f * rnd(i, 822)); m.sprite(SMOKE, false, cos(a) * R, 0.10f + 0.25f * rnd(i, 823), sin(a) * R, r * (0.16f + 0.14f * rnd(i, 824)), i + t * 0.03f, alpha(blend(INK, DEEP, rnd(i, 825)), 0.8f * open * out)); }
    }
    /** What lies under the ground is not drawn. */
    private static void under2(MagicMesh m, int first) { for (int i = first; i < m.quads(); i++) { boolean over = false; for (int k = 0; k < 4; k++) over |= m.pos[i * 12 + k * 3 + 1] > 0; if (!over) for (int k = 0; k < 4; k++) m.col[i * 4 + k] &= 0xFFFFFF; } }

    // ------------------------------------------------------------------ Midnight Wave
    /** A breaker of night, chest high, rolls away from the feet with its torn crest hanging over. Three great hounds break out of the crest and run before it; where it falls they close on the target from both sides. What is left runs back to the caster in streaks. */
    private static final float[] RX = {-4.2f, -3.0f, -1.9f, -1.05f, -0.40f, 0.10f, 0.48f, 0.66f, 0.34f, 0.10f, 0.22f}, RY = {0, 0.20f, 0.46f, 0.76f, 0.99f, 1.10f, 1.02f, 0.80f, 0.66f, 0.34f, 0};
    private static void wave(MagicMesh m, float t, float dur, float len, float p) {
        float T = len / 1.55f + 1, k = clamp(t / T), X = -0.6f + (len + 0.6f) * (0.35f * k + 0.65f * smooth(k)), q = t - T, fall = clamp(q / 4.5f), high = 1.48f * p * smooth((t + 0.4f) / 4.5f) * (1 - fall * fall), W = 1.95f * p * (0.55f + 0.45f * smooth(t / 5)), G = -1.47f, tail = smooth(X / 4);
        dusk(0.85f * smooth(t / 3) * (1 - smooth((q - 11) / 9)));
        // wet streaks behind it, none like the other; at the end they run back to where they came from
        for (int o = 0; o < 2; o++) for (int i = 0, n = m.some(17, 9); i < n; i++) {
            float z = ((i + 1.6f * rnd(i, 831) - 0.3f) / n * 2 - 1) * W * 0.95f, a = 0.6f + 4.5f * rnd(i, 832), head = Math.min(X - 0.5f - 2.0f * rnd(i, 833) + (q > 0 ? 2.6f * ease(q / 5) : 0), len + 1.8f), home = smooth((q - 4 - 6 * rnd(i, 834)) / 9), b = mix(head, a, home), w = (0.04f + 0.24f * rnd(i, 835) * rnd(i, 837)) * p * (1 - 0.7f * home); if (b - a < 0.15f) continue;
            for (int c = 0; c <= 8; c++) { float f = c / 8f, v = c == 0 ? 0 : (w * (0.55f + 0.9f * rnd(i * 9 + c, 836)) * (c == 8 ? 1.5f : 1) * smooth(f * 3) + (o == 0 ? 0.03f : 0)), Z = z + 0.16f * sin(f * 7 + i * 2) * f; if (c == 8) v *= 0.5f; float x = mix(a, b, f); m.node(x, G + 0.006f * o + 0.0006f * i, Z - v, 0.5f, 0.5f, o == 0 ? SLATE : INK); m.node(x, G + 0.006f * o + 0.0006f * i, Z + v, 0.5f, 0.5f, o == 0 ? SLATE : INK); } m.net(SOFT, false, 2); }
        if (high > 0.05f) {
            for (int o = 0; o < 2; o++) {                                          // the breaker itself: a long back, a crest that hangs over, a hollow front; the folds run up and over it
                for (int j = 0; j <= 14; j++) { float z = j / 7f - 1, side = (float) Math.pow(Math.max(0, 1 - z * z * z * z), 0.6f), tall = side * (0.66f + 0.62f * noise(j, 843, t * 0.42f)), lead = 0.55f * noise(j, 844, t * 0.3f) - 1.3f * z * z + 0.9f * fall * (1 + rnd(j, 845));
                    for (int i = 0; i < 11; i++) { float back = i < 4 ? tail : 1, crest = i >= 4 && i <= 7 ? 1 : 0, y = high * RY[i] * tall * (i == 6 || i == 7 ? 0.86f + 0.3f * rnd(j * 3 + i, 846) : 1) * (i == 0 ? 0 : 1), roll = frac(i * 0.21f - t * 0.30f + 0.35f * rnd(j, 847) + j * 0.5f); m.node(X + RX[i] * p * back * (0.85f + 0.35f * rnd(j, 848)) + lead + crest * 0.22f * tall, G + y + (o == 0 && i > 0 && i < 10 ? 0.05f : 0), z * W + (o == 0 ? 0.05f * z : 0), 0.5f, 0.5f, o == 0 ? (i >= 4 && i <= 7 ? FROST : SLATE) : i >= 8 ? INK : roll < 0.22f ? 0xFF2A3743 : roll < 0.45f ? DEEP : INK); } }
                m.net(SOFT, false, 11);
            }
            for (pass = 1; pass <= 2; pass++) for (int i = 0, n = m.some(24, 12); i < n; i++) { float z = (i + 0.7f * rnd(i, 851)) / n * 2 - 1, side = (float) Math.sqrt(Math.max(0, 1 - z * z * z * z)), l = high * (0.40f + 0.85f * rnd(i, 854) * rnd(i, 852) + 0.15f * sin(t * 0.9f + i * 2)) * (0.5f + 0.5f * side); hook(m, X - 0.15f - 1.3f * z * z + 0.55f * noise(i, 844, t * 0.3f), G + high * 0.86f * side, z * W * 0.96f, 0.55f, 0.85f, z * 0.25f, 0.9f, -0.75f, z * 0.2f, l, 0.10f + 0.17f * l, 1.9f, i % 3 == 0 ? FROST : SLATE, 1); }      // the torn crest, claws of ink that lean forward
            pass = 0;
        }
        for (int i = 0; i < 3; i++) {                                              // the pack: out of the crest, down in front of it, on
            float born = 2.2f + 1.7f * i, age = t - born; if (age < 0) continue;
            float away = i == 0 ? 1 : i == 1 ? -1 : 0.15f, s = (i == 2 ? 0.098f : 0.112f) * p, free = smooth(age / 4), round = i == 2 ? 0 : smooth((q + 1.5f) / 5), leap = clamp((q - (i == 2 ? 0 : 2 + 1.5f * i)) / 9); if (leap >= 1) continue;
            float z = away * (1.35f + 0.9f * sin(3.1416f * round) + 0.45f * round) * p, x = X + mix(-1.3f, i == 2 ? 0.5f : 1.9f - 0.7f * i, free) + (i == 2 ? 0 : 1.2f * round), run = t * 1.0f + i * 2.1f, y = G - 0.10f + 0.42f * Math.max(0, sin(run)) + 1.15f * high * (1 - free) * (1 - free) + 0.9f * sin(3.1416f * free) * (i == 2 ? 0.6f : 0.35f), tip = 0.24f * sin(run + 1) + 0.5f * sin(3.1416f * free) * (free - 0.4f);
            if (leap > 0) { if (i == 2) x += 1.8f * leap; else z -= away * 2.5f * leap * p; y = G + 1.5f * sin(3.1416f * clamp(leap * 1.15f)) - 3.0f * leap * leap * leap; tip = -0.5f + 1.75f * leap; }
            float g = sin(run); PaintFigure.rest(); PaintFigure.bend(0, tip, 0, 0.05f * g); PaintFigure.bend(1, -0.15f - 0.12f * g - tip * 0.5f, 0.12f * sin(t * 0.7f + i), 0); PaintFigure.bend(2, 0.35f + 0.25f * Math.max(0, sin(run * 0.5f + 1)) + (leap > 0 ? 0.35f : 0), 0, 0); PaintFigure.bend(3, -0.85f * g - 0.1f, 0, 0); PaintFigure.bend(4, -0.85f * sin(run + 0.7f) - 0.1f, 0, 0); PaintFigure.bend(5, 0.80f * g, 0, 0); PaintFigure.bend(6, 0.80f * sin(run + 0.7f), 0, 0); PaintFigure.bend(7, 0.4f - 0.3f * g, 0.2f * g, 0);
            HOUND.draw(m, x, y, z, s * smooth(age / 1.5f), 1.5708f + (i == 2 ? 0 : away * (1.75f * round - 0.28f * (1 - round))), 0, G - y + 0.02f, 99, 0.04f, 0xFFFFFFFF);
            if (free > 0.97f && round < 0.5f) for (int j = 0; j < 3; j++) { float a = 0.35f * (j - 1); for (int c = 0; c <= 5; c++) { float f = c / 5f; dot(x - (0.1f + 1.7f * f * (0.7f + 0.4f * rnd(j + i * 3, 861))), y + (0.55f + 0.25f * a) * s * 18 + 0.16f * f * sin(t * 0.9f + j + f * 4), z + a * 0.5f + 0.10f * f * sin(t + j), c == 5 ? 0 : 0.15f * p * (1 - f) * (1 - 2 * round) + 0.02f); } ink(m, 0.02f, SLATE, 1); }
        }
        for (int i = 0, n = m.some(16, 7); i < n && q < 5; i++) { float z = (rnd(i, 871) * 2 - 1) * W, u = frac(t * 0.17f + rnd(i, 872)), sd = z > 0 ? 1 : -1; bit(m, i % 3 == 0 ? DIRT : i % 3 == 1 ? GRASS : ROCK, X + 0.6f - 3.0f * u, G + 0.1f + 2.0f * u * (1 - u) * 1.9f, sd * (W * 0.95f + 1.1f * u), (0.14f + 0.22f * rnd(i, 873)) * smooth(t / 2) * (1 - u * 0.4f), t * 0.4f + i, i); }
        if (q > 0 && q < 12) { float g = sin(3.1416f * clamp(q / 11)), o = ease(q / 8); for (pass = 1; pass <= 2; pass++) for (int i = 0, n = m.some(15, 8); i < n; i++) { float a = (i + rnd(i, 881)) / n * 4.2f - 2.1f, c = cos(a), z = sin(a); hook(m, X + 0.3f + c * 1.5f * o, G, z * (1.0f + 1.4f * o), c * 0.45f, 0.9f, z * 0.45f, c, -0.4f, z, (0.8f + 1.6f * rnd(i, 882) * rnd(i, 883)) * p * g, 0.24f * g, 1.9f, i % 3 == 0 ? FROST : SLATE, 1); } pass = 0; }
        for (int i = 0, n = m.some(18, 8); i < n && q < 9; i++) { float z = rnd(i, 891) * 2 - 1, f = rnd(i, 892); m.sprite(SMOKE, false, X + 0.3f - 3.2f * tail * f, G + 0.25f + 0.55f * rnd(i, 893), z * W * 1.1f, (0.35f + 0.40f * rnd(i, 894)) * p, i + t * 0.1f, alpha(blend(INK, DEEP, rnd(i, 895)), 0.85f * smooth(t / 3) * (1 - smooth(q / 9)))); }
    }

    // ------------------------------------------------------------------ Devouring Shade
    static final float BITE = 7;
    /** The shadow at the feet has a head: it comes up beside the caster on a neck of ink, throws itself forward, bites, worries what it has, swallows, and melts back into the puddle it is. */
    private static void devour(MagicMesh m, float t, float dur, float len, float p) {
        float rise = ease((t + 0.6f) / 3.2f), go = clamp((t - 3) / (BITE - 3)), g = go * go * (3 - 2 * go) * (0.4f + 0.6f * go), q = t - BITE, melt = smooth((t - 0.58f * dur) / (0.34f * dur)), s = 0.070f * p * len / 6, G = -1.47f;
        dusk(0.9f * smooth(t / 3) * (1 - smooth((t - 0.78f * dur) / 7)));
        float shake = q > 0 && q < 11 ? sin(q * 1.35f) * (1 - q / 11) : 0, way = mix(0.62f, 0.27f, g) - 0.05f * shake, far = mix(3.5f, 0.96f * len, g), yaw = 1.5708f - way + mix(0.25f, 1.90f, g) + 0.15f * shake;
        float x = cos(way) * far, z = sin(way) * far, y = mix(mix(G - 1.9f, G + 0.7f, rise), G + 0.05f, g) + 0.9f * sin(3.1416f * g) * (1 - 0.4f * g) - 3.6f * melt * melt + 0.12f * Math.abs(shake) + (q > 11 ? 0.55f * smooth((q - 11) / 3) * (1 - melt) : 0), fx = sin(yaw), fz = cos(yaw);
        float jaw = t < 3 ? 0.25f + 0.5f * rise : q < 0 ? mix(0.75f, 1.15f, clamp((t - 3) / 3)) * (go > 0.85f ? 1 - (go - 0.85f) / 0.15f * 0.58f : 1) : q < 11 ? 0.48f + 0.10f * Math.abs(shake) : 0.12f + 0.36f * (1 - smooth((q - 11) / 1.5f)) + (q < 15 ? 0.45f * sin((q - 11) * 0.785f) : 0) + 0.5f * melt, nod = mix(-0.30f, 0.08f, g) + (q > 11 ? -0.45f * smooth((q - 11) / 3) * (1 - smooth((q - 15) / 4)) : 0) + 0.4f * melt;
        pool(m, t, 1.0f, G, 1.9f, (1.15f + 0.4f * rise) * p * (1 - smooth((t - 0.75f * dur) / (0.22f * dur))) * smooth(t / 1.5f), 1.15f, 1, 901);
        if (q > 0) pool(m, t, 0.80f * len, G, 0.6f, 1.7f * p * ease(q / 5) * (1 - smooth((t - 0.80f * dur) / (0.2f * dur))), 1.2f, 1, 903);
        // the neck: from the puddle at the feet in a high bow to the skull
        float bx = 1.0f, bz = 2.4f, hx = x - fx * 0.75f * p, hy = y + 0.45f * p, hz = z - fz * 0.75f * p, ox = 1.6f, oz = 4.4f;
        if (t > 0.6f && t < 0.97f * dur) for (int o = 0; o < 2; o++) {
            for (int i = 0; i <= 12; i++) { float f = i / 12f, n = 1 - f, cx = mix(ox, hx, 0.4f), cy = Math.max(hy, G + 1) + 0.7f * (1 - melt), px = n * n * bx + 2 * n * f * cx + f * f * hx, py = n * n * (G - 0.1f) + 2 * n * f * cy + f * f * hy, pz = n * n * bz + 2 * n * f * mix(oz, hz, 0.3f) + f * f * hz + 0.12f * sin(t * 0.6f + f * 6) * f * n * 4, w = (0.50f - 0.14f * sin(3.1416f * f) + 0.16f * f) * p * (1 - 0.5f * melt) * rise * (1 - smooth((t - 0.86f * dur) / (0.14f * dur)));
                for (int j = 0; j <= 8; j++) { float a = TAU * j / 8, lump = j % 8 % 2 == 0 ? 1 : 0.78f + 0.3f * rnd(i * 9 + j % 8, 911), v = w * lump + (o == 0 ? Math.min(0.045f, 0.15f * w) : 0); m.node(px + sin(a) * v * 0.35f, Math.max(G, py + cos(a) * v), pz + sin(a) * v, 0.5f, 0.5f, o == 0 ? (j < 3 || j > 6 ? FROST : SLATE) : (i + j) % 3 == 0 ? 0xFF1C2630 : (i * 2 + j) % 3 == 0 ? DEEP : INK); } }
            m.net(SOFT, false, 9);
        }
        for (pass = 1; pass <= 2; pass++) for (int i = 0, k = m.some(15, 8); i < k; i++) { float f = (i + 0.5f * rnd(i, 921)) / k, n = 1 - f, cy = Math.max(hy, G + 1) + 0.7f * (1 - melt), px = n * n * bx + 2 * n * f * mix(ox, hx, 0.4f) + f * f * hx, py = n * n * (G - 0.1f) + 2 * n * f * cy + f * f * hy, pz = n * n * bz + 2 * n * f * mix(oz, hz, 0.3f) + f * f * hz, side = rnd(i, 922) - 0.5f; hook(m, px, py + 0.28f * p * (1 - melt), pz + side * 0.4f, -fx * 0.6f + side * 0.5f, 0.8f, -fz * 0.6f, -fx, 0.2f, -fz, (0.35f + 0.55f * rnd(i, 923)) * p * rise * (1 - melt) * (0.85f + 0.15f * sin(t * 0.8f + i)), 0.17f * p, 1.1f, i % 3 == 0 ? FROST : SLATE, 1); }
        pass = 0;
        PaintFigure.rest(); PaintFigure.bend(0, nod, 0.25f * shake, 0.25f * shake); PaintFigure.bend(1, -0.30f * jaw, 0, 0); PaintFigure.bend(2, 0.75f * jaw, 0, 0);
        MAW.draw(m, x, y, z, s * rise, yaw, 0, G - y + 0.02f, 99, 0.05f, 0xFFFFFFFF);
        if (go > 0.1f && q < 4) for (int i = 0, n = m.some(14, 7); i < n; i++) { float a = TAU * i / n + rnd(i, 931), R = p * (0.7f + 0.7f * rnd(i, 932)), l = (0.8f + 2.0f * rnd(i, 933)) * smooth(go * 3) * (1 - smooth(q / 4)), b = 1.0f - 1.4f * rnd(i, 934), X = x + fx * b + fz * cos(a) * R, Z = z + fz * b - fx * cos(a) * R, Y = y + 0.8f * p + sin(a) * R; if (Y < G + 0.1f) continue; dot(X, Y, Z, 0); dot(X - fx * l * 0.3f, Y, Z - fz * l * 0.3f, 0.06f); dot(X - fx * l, Y + 0.05f, Z - fz * l, 0); ink(m, 0.016f, i % 3 == 0 ? FROST : SLATE, 1); }      // the air it takes with it
        if (q > -0.5f && q < 9) { float w = q + 0.5f, X = x + fx * 1.3f * p, Y = y + 0.8f * p, Z0 = z + fz * 1.3f * p; for (int i = 0, n = m.some(18, 8); i < n; i++) { float a = TAU * rnd(i, 941), v = 0.35f + 0.26f * w * (0.4f + rnd(i, 942)), h = Y + (sin(a) * 0.3f + 0.26f * rnd(i, 943)) * w - 0.032f * w * w; if (h < G + 0.05f) continue; dot(X + 0.4f * v, h, Z0 + cos(a) * v, 0); dot(X + 0.3f * v, h + 0.06f, Z0 + cos(a) * (v - 0.12f), 0.075f); dot(X, h + 0.03f * w, Z0 + cos(a) * (v - 0.5f), 0); ink(m, 0.02f, i % 4 == 0 ? BONE : SLATE, 1 - w / 9.5f); } hop(m, w - 0.5f, X, G, Z0, 2.4f * p, 0.55f, 951); }
        for (int i = 0, n = m.some(12, 6); i < n; i++) { float f = rnd(i, 961); m.sprite(SMOKE, false, mix(bx, hx, f), G + 0.2f + 0.4f * rnd(i, 962), mix(bz, hz, f) + 1.2f * f * (1 - f) + (rnd(i, 963) - 0.5f) * 1.4f, (0.35f + 0.35f * rnd(i, 964)) * p, i + t * 0.05f, alpha(blend(INK, DEEP, rnd(i, 965)), 0.85f * rise * (1 - melt))); }
        if (melt > 0 && melt < 1) for (int i = 0, n = m.some(14, 7); i < n; i++) { float u = frac(t * 0.12f + rnd(i, 971)), b = (rnd(i, 972) * 2.6f - 1) * p, X = x + fx * b + fz * (rnd(i, 973) - 0.5f) * 1.6f * p, Z = z + fz * b, Y = y + (0.2f + rnd(i, 974)) * p, l = 0.7f * p * u * (1 - 0.6f * u), Y1 = Math.max(G, Y - 1.4f * u); dot(X, Y, Z, 0.10f * (1 - u)); dot(X, mix(Y, Y1, 0.6f), Z, 0.05f); dot(X, Y1, Z, 0.09f); dot(X, Y1 - 0.1f, Z, 0); if (Y > G + 0.2f) ink(m, 0.016f, SLATE, 1); else strokes = 0; }
    }

    // ------------------------------------------------------------------ Ultimate Dark
    static final float BREAKS = 40;
    /** Night is pulled up round the field like a wall, and something that has always stood behind it climbs in: antlers, a mask of bone, arms like towers. Both hands come down, claw the land back towards it, and it bows and drags the night down with it. */
    private static void night(MagicMesh m, float t, float dur, float r) {
        float q = t - BREAKS, end = clamp((t - 0.68f * dur) / (0.30f * dur)), up = ease((t - 12) / 22), dark = smooth(t / 12) * (1 - smooth((end - 0.45f) / 0.5f)), S = 0.118f * r / 18, tx = 0.98f * r, G = 0.02f;
        dusk(dark);
        // the night itself: the ball of the Sealing Barrier in black, shut upwards out of the ground; at the end it is pulled down again
        Dome.glass(m, 0.10f * r, r * 1.12f, smooth((t - 1) / 24) * (1 - smooth(end * 1.35f)), q > 0 ? 0.6f * Math.max(0, 1 - q / 8) : 0, 1, 0xFF4A3674, 0x90140E28, 0xFFCBC6DC);
        // the ground goes black from the wall inwards, the caster keeps an island
        float in = mix(1.18f, 0.24f, ease((t - 4) / 26)) * r, go = smooth((end - 0.30f) / 0.62f);
        if (go < 1) { for (int i = 0; i <= 52; i++) { int v = i % 52; float a = TAU * i / 52, k = in * (i % 2 == 0 ? 0.82f + 0.35f * rnd(v, 1011) : 1.12f) , out = r * 1.2f * (1 - go), c = cos(a), z = sin(a), I = Math.min(k, out) * (1 - go); m.node(mix(c * I, tx, go), G + 0.01f, z * I, 0.5f, 0.5f, 0xFF070A0D); m.node(mix(c * out, tx, go), G + 0.01f, z * out, 0.5f, 0.5f, INK); } m.net(SOFT, false, 2); }
        for (int i = 0, n = m.some(18, 8); i < n; i++) { float a = TAU * (i + rnd(i, 1021)) / n, D = r * (0.98f + 0.12f * rnd(i, 1022)); m.sprite(SMOKE, false, cos(a) * D, r * 0.01f, sin(a) * D, r * (0.05f + 0.05f * rnd(i, 1024)), i + t * 0.015f, alpha(blend(INK, SLATE, 0.7f * rnd(i, 1025)), 0.85f * smooth((t - 3) / 9) * (1 - smooth(end * 3)))); }
        titan(m, t, q, r, S, tx, up, end);
        for (pass = 1; pass <= 2; pass++) for (int i = 0, n = m.some(15, 8); i < n; i++) { float a = TAU * (i + 0.6f * rnd(i, 1031)) / n, c = cos(a), z = sin(a), D = r * 0.24f, l = r * (0.07f + 0.13f * rnd(i, 1032)) * smooth((t - 9) / 6) * (1 - smooth(end * 1.3f)) * (0.8f + 0.2f * sin(t * 0.25f + i)); hook(m, tx + c * D * 0.7f, 0, z * D * 1.25f, c * 0.2f, 0.95f, z * 0.2f, -z, 0.1f, c, l, 0.13f * l + 0.1f, 1.7f, FROST, 1); }      // it breaks the black open where it stands
        pass = 0;
        if (q > 0) {
            for (int side = -1; side <= 1; side += 2) { float X = tx - 58 * S, Z = side * 27 * S; if (q < 16) hop(m, q, X, 0, Z, r * 0.27f, 1.2f, 1041 + side); cracks(m, X, 0.05f, Z, r * 0.30f * ease(q / 3), 0.30f * (1 - smooth(end * 2)), 7, 1051 + side * 5); }
            if (q < 14) dirt(m, q, q / 14, r * 0.62f, ease(q / 8));
        }
        // everything loose is drawn to it, low over the black
        float drag = smooth((q - 4) / 6) * (1 - smooth(end * 1.6f));
        if (drag > 0) for (int i = 0, n = m.some(26, 10); i < n; i++) { float u = frac(t * (0.022f + 0.014f * rnd(i, 1061)) + rnd(i, 1062)), a = 1.5f + 3.3f * rnd(i, 1063), D = r * (0.35f + 0.7f * rnd(i, 1064)), x = mix(cos(a) * D, tx - 1, u * u), z = mix(sin(a) * D, 0, u * u); if (x * x + z * z < 5 || len(x - m.eye(0), 0, z - m.eye(2)) < 7) continue; bit(m, i % 4 == 0 ? ROCK : i % 4 == 1 ? DIRT : i % 4 == 2 ? CHIP : GRASS, x, 0.3f + 1.6f * sin(3.1416f * u) * rnd(i, 1065), z, (0.35f + 0.6f * rnd(i, 1066)) * drag * smooth(u * 8) * smooth((1 - u) * 8), t * 0.15f + i, t * 0.1f + i); }
        if (drag > 0) for (int i = 0, n = m.some(10, 5); i < n; i++) { float u = frac(t * 0.05f + rnd(i, 1071)), a = 1.3f + 3.7f * (i + rnd(i, 1072)) / n, D = r * (0.6f + 0.4f * rnd(i, 1073)); for (int k = 0; k <= 7; k++) { float f = k / 7f, v = clamp(1.3f * u - 0.3f * (1 - f)); dot(mix(cos(a) * D, tx, v * v), 0.10f + 0.5f * v * rnd(i, 1074), mix(sin(a) * D, 0, v * v) + 0.6f * sin(v * 6 + i) * (1 - v), k == 0 || k == 7 ? 0 : r * 0.016f * sin(3.1416f * f)); } ink(m, 0.03f, SLATE, drag * smooth(u * 5) * smooth((1 - u) * 5)); }
    }
    /** Its arms: over the head, down with all their weight, then the claws drag. */
    private static void titan(MagicMesh m, float t, float q, float r, float S, float tx, float up, float end) {
        if (up <= 0) return;
        float bow = smooth((q - 17) / 5) * 0.55f, y = mix(-62 * S, 4 * S, up) - 80 * S * end * end, heave = 0.03f * sin(t * 0.16f), lift = smooth((t - BREAKS + 13) / 8), hit = clamp((q + 3.2f) / 3.2f), slam = hit * hit * hit;
        PaintFigure.rest(); PaintFigure.bend(0, 0.10f + heave - 0.22f * lift * (1 - slam) + 0.30f * slam + 0.35f * bow, 0, 0.03f * sin(t * 0.11f)); PaintFigure.bend(1, -0.10f + 0.25f * slam - 0.3f * lift * (1 - slam) - 0.2f * bow, 0.10f * sin(t * 0.08f) * (1 - slam), 0.08f * sin(t * 0.06f));
        for (int side = 0; side < 2; side++) {
            int j = side == 0 ? 2 : 6; float s = side == 0 ? -1 : 1, late = side == 0 ? 0 : 0.8f, dragK = q < 6 ? 0 : 0.5f - 0.5f * cos(TAU * clamp((q - 6 - 3 * late) / 14));
            float climb = 1 - smooth((t - 20) / 9), idle = -0.45f - 0.10f * sin(t * 0.2f + side * 2);
            float a = mix(mix(idle, -2.55f, climb * 0.55f), -2.75f, lift), b = mix(-0.55f, -0.75f, lift);                                      // up
            a = mix(a, -1.22f, slam); b = mix(b, -0.10f, slam); a += 0.55f * dragK; b -= 1.05f * dragK;
            PaintFigure.bend(j, a, 0, s * (0.16f - 0.12f * slam)); PaintFigure.bend(j + 1, b, 0, 0); PaintFigure.bend(j + 2, mix(-0.3f, 0.30f, lift * (1 - slam)) - 0.25f * slam, 0, 0); PaintFigure.bend(j + 3, mix(0.55f, -0.25f, lift * (1 - slam)) + 0.35f * slam + 0.45f * dragK, 0, 0);
        }
        m.sprite(SOFT, true, tx + 14 * S, y + 46 * S, 0, 62 * S, 0, alpha(0xFF6E4FC0, 0.45f * up * (1 - end)));      // a last pale light behind it, so that it is seen against the night
        TITAN.draw(m, tx, y, 0, S, -1.5708f, 0, 0.02f - y, 99, 0.10f, 0xFFFFFFFF);
        for (int i = 0, n = m.some(12, 6); i < n; i++) { float u = frac(t * 0.03f + rnd(i, 1081)), z = (rnd(i, 1082) - 0.5f) * 60 * S, h = y + (12 + 26 * rnd(i, 1083)) * S; if (h < 0.5f) continue; m.sprite(SMOKE, false, tx + 9 * S + 8 * S * u, h + 7 * S * u, z, (7 + 7 * rnd(i, 1084)) * S, i + t * 0.02f, alpha(blend(INK, SLATE, 0.5f * rnd(i, 1085)), 0.85f * up * smooth(u * 4) * (1 - smooth((u - 0.6f) / 0.4f)))); }
    }

    // ------------------------------------------------------------------ Black Crescent Moon (Ichika)
    static final float CUT = 5.2f, FULL = 17, SHUT = 27;
    private static final int INDIGO = 0xFF1C2C5C, BLUE = 0xFF5470B8, SILVER = 0xFFD8DFEA;
    /** The middle of the belly, seen from behind the caster: the blade comes from low right and ends high left, so the belly looks up to the right. */
    private static final float BELLY = 0.87f;
    private static float MX, MY, MR, FLAT, LONG, PX, PY, PZ;
    /** A point of the moon; when it shuts it is pressed flat onto the line of the cut. */
    private static void on(float R, float a, float x) { float u = cos(a - BELLY) * R * FLAT, v = sin(a - BELLY) * R * LONG, c = cos(BELLY), s = sin(BELLY); PX = MX + x; PY = Math.max(-1.46f, MY + u * s + v * c); PZ = u * c - v * s; }
    /** The stroke of the sword stays in the air as a black crescent, wet brush with torn ends, and flies as it was cut. At the target the horns grow on until they meet: a new moon, a flat hole that draws everything in. Then the blade is turned, and it shuts along the line of the first cut. */
    private static void newMoon(MagicMesh m, float t, float dur, float len, float p) {
        float fly = clamp((t - CUT - 0.8f) / 6), X = mix(1.5f, len + 0.5f, fly * (0.55f + 0.45f * fly)), wax = smooth((t - 11.5f) / (FULL - 11.5f)), shut = clamp((t - SHUT) / 1.8f), q = t - SHUT - 1.4f, G = -1.47f, drawn = clamp((t - CUT) / 1.1f), aim = 0.9f * p / 3;
        dusk(0.9f * smooth((t - 2) / 4) * (1 - smooth((t - 0.80f * dur) / 8)));
        MX = X; MY = mix(0.10f, 1.35f, wax); MR = (mix(1.25f, 1.85f, smooth(fly * 1.4f)) + 0.95f * wax) * aim / 0.9f * (1 + 0.02f * sin(t * 1.7f) * wax); FLAT = 1 - 0.985f * shut * shut; LONG = 1 + 0.35f * shut;
        // the wind-up: ink runs over the ground to the feet, then the blade drags it round in one full turn
        if (t < 9.5f) {
            float in = clamp(t / 3.4f), go = clamp((t - 2.7f) / 2.5f), old = smooth((t - 5.2f) / 4), BX = -0.55f, BZ = -0.28f;
            if (in < 1) for (int i = 0, n = m.some(13, 7); i < n; i++) { float a = TAU * (i + rnd(i, 1231)) / n, R = 1.2f + 1.5f * rnd(i, 1232); for (int k = 0; k <= 6; k++) { float g = k / 6f, v = clamp(in * 1.5f - 0.5f * (1 - g)), r = R * (1 - v * v) + 0.3f, b = a + 0.9f * v; dot(BX + cos(b) * r, G + 0.03f + 0.01f * (i % 3), BZ + sin(b) * r, k == 0 || k == 6 ? 0 : (0.05f + 0.07f * rnd(i, 1233)) * sin(3.1416f * g)); } ink(m, 0.02f, i % 3 == 0 ? BLUE : INDIGO, smooth(in * 5)); }
            if (go > 0 && old < 1) for (int i = 0, n = m.some(13, 7); i < n; i++) { float lag = 0.55f * rnd(i, 1241), top = 2.775f - 7.33f * Math.max(0, go - 0.10f * lag), end = 2.775f - 7.33f * Math.max(0, go - (0.22f + 0.38f * rnd(i, 1242)) * (1 - 0.6f * old)), R = (i % 4 == 1 ? 2.0f : 1.25f) + 0.85f * rnd(i, 1243) + 0.35f * old, y = G + (i % 4 == 1 ? 0.55f + 0.45f * rnd(i, 1244) : 0.10f + 0.95f * rnd(i, 1244) * rnd(i, 1245)); for (int k = 0; k <= 8; k++) { float g = k / 8f, b = mix(end, top, g); dot(BX + cos(b) * R, y + 0.10f * sin(g * 5 + i), BZ + sin(b) * R, k == 0 || k == 8 ? 0 : (0.04f + 0.11f * rnd(i, 1246)) * (0.3f + 0.7f * g) * (1 - old)); } ink(m, 0.02f, i % 3 == 0 ? SILVER : i % 3 == 1 ? BLUE : INDIGO, 1); }
        }
        if (t > CUT && shut < 1) {
            float half = mix(1.95f, 3.1416f, wax), wide = mix(0.46f, 1.0f, wax * wax), left = 1;
            // torn behind it: long dry strokes that the flight pulls off the whole arc
            float speed = smooth((t - CUT - 0.8f) / 2) * (1 - wax);
            if (speed > 0.02f) for (pass = 1; pass <= 2; pass++) for (int i = 0, n = m.some(17, 8); i < n; i++) { float f = (i + rnd(i, 1101)) / n, a = BELLY - half + 2 * half * f, rr = MR * (0.70f + 0.30f * rnd(i, 1102)), l = (0.8f + 2.9f * rnd(i, 1103)) * speed; if (f > drawn) continue; for (int k = 0; k <= 5; k++) { float g = k / 5f; on(rr * (1 + 0.10f * g), a - 0.10f * g, -bow(a, wax) - 0.1f - l * g); dot(PX, PY + 0.05f * sin(g * 7 + i + t), PZ, k == 5 ? 0 : (0.05f + 0.13f * rnd(i, 1104)) * (1 - g * 0.8f)); } ink(m, 0.02f, i % 3 == 0 ? BLUE : INDIGO, 1); }
            pass = 0;
            for (int o = 0; o < 3; o++) {                                          // edge, black, and the blue that the brush leaves in it
                if (o == 2 && wax > 0.98f) break;
                for (int i = 0; i <= 40; i++) { float f = i / 40f, g = Math.min(f, drawn), a = BELLY - half + 2 * half * g, body = mix((float) Math.pow(sin(3.1416f * clamp(0.02f + 0.96f * g)), 0.75f), 1, wax * wax) * (drawn < 1 ? smooth((drawn - g) * 9 + 0.15f) : 1), rag = 0.80f + 0.36f * noise(i % 40, 1111, t * 0.35f), O = MR * (0.97f + (0.03f + 0.07f * wax) * noise(i % 40, 1112, t * 0.4f)), I = Math.max(0, O - MR * wide * body * mix(rag, 1.05f, wax * wax)), x = -bow(a, wax);
                    if (o == 0) { O += 0.035f + 0.03f * rnd(i % 40, 1115); I = Math.max(0, I - 0.03f * body * (1 - smooth(wax * 2.5f))); } if (o == 2) { float w = O - I; O -= w * (0.30f + 0.15f * noise(i, 1113, 0)); I += w * (0.34f + 0.22f * noise(i, 1114, 0)); if (O < I || i % 7 > 4) O = I; }
                    for (int j = 0; j < 3; j++) { on(mix(O, I, j / 2f), a, x - 0.22f * MR * (j == 1 ? 0 : 0.5f) * (1 - wax)); m.node(PX, PY, PZ, 0.5f, 0.5f, o == 0 ? (j == 0 || wax < 0.9f ? SILVER : INK) : o == 1 ? INK : j == 1 ? INDIGO : INK); } }
                m.net(SOFT, false, 3);
            }
            // the full moon is no lid: worn strokes turn slowly inwards on it
            float deep = smooth((wax - 0.75f) * 4) * (1 - shut); if (deep > 0) for (int i = 0, n = m.some(15, 8); i < n; i++) { float u = frac(t * 0.022f + rnd(i, 1251)), b = TAU * (i + rnd(i, 1252)) / n + t * 0.05f, r = MR * mix(0.90f, 0.18f, u), sweep = 0.5f + 0.8f * rnd(i, 1253); for (int k = 0; k <= 6; k++) { float g = k / 6f; on(r * (1 - 0.55f * g), b + sweep * g + 0.12f * noise(k, 1255 + i, 0), -0.05f); dot(PX, PY, PZ, k == 0 || k == 6 ? 0 : MR * (0.012f + 0.030f * rnd(i, 1254)) * sin(3.1416f * g) * deep * smooth(u * 6) * smooth((1 - u) * 5)); } stroke(m, 0, 1, INDIGO, i % 5 == 0 ? BLUE : INDIGO, 1); strokes = 0; }
            // both horns end in dry hairs of the brush
            float horn = 1 - smooth((wax - 0.75f) * 4); if (horn > 0) for (pass = 1; pass <= 2; pass++) for (int i = 0; i < 9; i++) { boolean tail = i > 4; if (tail && drawn < 1) continue; float a0 = tail ? BELLY + half - 0.25f : BELLY - half + 0.25f, d = tail ? 1 : -1, l = (0.35f + 0.75f * rnd(i, 1121)) * (tail ? 1.25f : 0.8f) * horn, rr = MR * (0.86f + 0.15f * rnd(i, 1122)); for (int k = 0; k <= 5; k++) { float g = k / 5f, a = a0 + d * l * g; on(rr * (1 - 0.12f * g * rnd(i, 1123)), a, -bow(a, wax) - 0.25f * g); dot(PX, PY, PZ, k == 5 ? 0 : MR * (0.030f + 0.035f * rnd(i, 1124)) * (1 - g)); } ink(m, 0.016f, i % 2 == 0 ? SILVER : BLUE, 1); }
            // ink that crawls over the inner edge; on the full moon it licks outwards
            for (pass = 1; pass <= 2; pass++) for (int i = 0, n = m.some(18, 9); i < n; i++) { boolean out = wax > 0.6f; float f = out ? (float) Math.floor(rnd(i, 1136) * 4) / 4 + 0.13f * rnd(i, 1131) : 0.12f + 0.76f * (i + rnd(i, 1131)) / n, a = BELLY - half + 2 * half * f + 0.035f * t * wax, thick = mix((float) Math.pow(sin(3.1416f * (0.02f + 0.96f * f)), 0.75f), 1, wax * wax); if (f > drawn - 0.05f) continue; if (!out && i % 2 == 0) continue; float grow = out ? smooth((wax - 0.6f) * 2.5f) : 1 - smooth(wax * 2), e = out ? 0.99f : 1 - wide * thick * 0.78f, l = MR * (0.10f + (out ? 0.62f * rnd(i, 1132) * rnd(i, 1132) : 0.20f * rnd(i, 1132))) * grow * (0.75f + 0.25f * sin(t * 0.6f + i)) * FLAT; on(MR * e, a, -bow(a, wax)); float s = out ? 1 : -1, cz = cos(a) * s, cy = sin(a) * s; hook(m, PX, PY, PZ, 0, cy * (out ? 0.35f : 1) + (out ? cz * 0.95f : 0), cz * (out ? 0.35f : 1) - (out ? cy * 0.95f : 0), 0, out ? cy : cz, out ? cz : -cy, l, 0.16f * l + 0.03f, 1.5f, i % 3 == 0 ? BLUE : INDIGO, left); }
            pass = 0;
        }
        // first it repels: the ground opens under the way of it and is thrown to both sides
        float road = Math.min(X, len) - 1.2f, mend = smooth((t - SHUT - 6) / 9);
        if (fly > 0 && mend < 1) rift(m, road, G, 1 - mend);
        for (int i = 0, n = m.some(24, 11); i < n; i++) { float x = 1.6f + (len - 2.2f) * (i + 0.5f * rnd(i, 1151)) / n, at = CUT + 0.8f + 6 * (float) Math.sqrt(clamp((x - 1.5f) / (len - 1))), o = t - at; if (o < 0 || o > 13) continue; float sd = i % 2 == 0 ? 1 : -1, y = 0.36f * o * (0.6f + 0.7f * rnd(i, 1152)) - 0.045f * o * o; if (y < -0.3f) continue; bit(m, i % 3 == 0 ? DIRT : i % 3 == 1 ? GRASS : ROCK, x + 0.03f * o, G + y, sd * (0.3f + 0.20f * o * (0.5f + rnd(i, 1153))), 0.18f + 0.26f * rnd(i, 1154), o * 0.4f, i + o * 0.2f); }
        // then it pulls: strokes and loose ground run into the hole from all sides
        float pull = smooth((t - 14) / 4) * (1 - smooth((t - SHUT) / 1.5f));
        if (pull > 0.02f) {
            for (int i = 0, n = m.some(20, 9); i < n; i++) { float u = frac(t * (0.055f + 0.03f * rnd(i, 1161)) + rnd(i, 1162)), a = TAU * (i + rnd(i, 1163)) / n, D = MR * (2.3f + 0.9f * rnd(i, 1164)); for (int k = 0; k <= 6; k++) { float g = k / 6f, v = clamp(u * 1.45f - 0.45f * (1 - g)), R = mix(D, 0.5f * MR, v * v), b = a + 0.5f * v; dot(X - 1.9f * (1 - v) * rnd(i, 1165) - 0.05f, Math.max(G + 0.05f, MY + sin(b) * R), cos(b) * R, k == 0 || k == 6 ? 0 : (0.025f + 0.05f * rnd(i, 1166)) * sin(3.1416f * g)); } ink(m, 0.014f, i % 3 == 0 ? BLUE : INDIGO, pull * smooth(u * 6)); }
            for (int i = 0, n = m.some(16, 8); i < n; i++) { float u = frac(t * 0.045f + rnd(i, 1171)), a = TAU * rnd(i, 1172), D = MR * (1.5f + rnd(i, 1173)), v = 1 - u * u; bit(m, i % 3, X - 0.2f - 2.0f * v * rnd(i, 1174), mix(MY, G + 0.1f, v), cos(a) * D * v, (0.16f + 0.24f * rnd(i, 1175)) * pull * smooth(u * 6) * smooth((1 - u) * 6), t * 0.3f + i, i); }
        }
        // it shuts: a line where the first cut was, everything flies off that line, and the line breaks into splinters
        if (q > 0 && q < 13) {
            float c = cos(BELLY), s = sin(BELLY), L = MR * 1.45f, thin = 1 - smooth((q - 0.5f) / 5), burst = ease(q / 5), end = 1 - smooth((q - 5) / 7);
            for (int o = 0; o < 2; o++) { for (int k = 0; k <= 12; k++) { float g = k / 6f - 1; dot(X, Math.max(G, MY + g * L * c), -g * L * s, k == 0 || k == 12 ? 0 : (o == 0 ? 0.24f : 0.05f) * (1 - g * g) * thin * (0.7f + 0.6f * rnd(k, 1181))); } if (o == 0) ink(m, 0.03f, SILVER, 1); else { stroke(m, 0, 1, WHITE, SILVER, 1 - smooth(q / 3)); strokes = 0; } }
            for (pass = 1; pass <= 2; pass++) for (int i = 0, n = m.some(26, 12); i < n; i++) { float g = ((i + rnd(i, 1191)) / n * 2 - 1) * 0.95f, sd = i % 2 == 0 ? 1 : -1, l = (0.25f + 3.6f * rnd(i, 1192) * rnd(i, 1196) * rnd(i, 1197)) * 1.3f * (1 - 0.6f * g * g) * burst * end, off = (0.15f + 1.7f * smooth(q / 9) * rnd(i, 1193)) * sd, y = MY + g * L * c + off * s - 0.02f * q * q * rnd(i, 1194), z = -g * L * s + off * c; if (y < G) continue; hook(m, X, y, z, -0.25f, s * sd + c * 1.4f * (rnd(i, 1195) - 0.5f), c * sd - s * 1.4f * (rnd(i, 1195) - 0.5f), 0, c * (rnd(i, 1198) - 0.4f), -s * (rnd(i, 1198) - 0.4f), l, 0.04f + 0.09f * l, 1.1f, i % 3 == 0 ? SILVER : i % 3 == 1 ? BLUE : INDIGO, 1); }
            pass = 0;
            hop(m, q - 1, X, G, 0, 3.4f * p / 3, 0.7f, 1201); if (q > 0.6f) dirt2(m, q - 0.6f, X, G, 2.6f * p / 3);
        }
        for (int i = 0, n = m.some(12, 6); i < n && t > 9 && t < SHUT + 9; i++) { float a = TAU * rnd(i, 1211) + t * 0.03f, R = MR * (0.4f + 0.9f * rnd(i, 1212)); m.sprite(SMOKE, false, X + 0.6f * cos(a), G + 0.25f + 0.4f * rnd(i, 1213), sin(a) * R, 0.5f + 0.5f * rnd(i, 1214), i + t * 0.05f, alpha(blend(INK, 0xFF10182C, rnd(i, 1215)), 0.8f * smooth((t - 9) / 4) * (1 - smooth((t - SHUT - 2) / 7)))); }
    }
    /** How far the horns hang back behind the belly while it flies. */
    private static float bow(float a, float wax) { return 0.42f * MR * (1 - cos(a - BELLY)) * 0.5f * 1.3f * (1 - wax); }
    /** Low torn earth thrown out in a ring round a spot. */
    private static void dirt2(MagicMesh m, float q, float x, float y, float z) { float o = ease(q / 7), left = 1 - smooth((q - 4) / 7); if (left > 0.03f) for (int i = 0, n = m.some(16, 8); i < n; i++) { float a = TAU * (i + rnd(i, 1221)) / n, D = z * (0.4f + 0.9f * o * (0.6f + 0.6f * rnd(i, 1222))); m.sprite(SMOKE, false, x + cos(a) * D, y + 0.2f, sin(a) * D, (0.3f + 0.4f * rnd(i, 1223)) * (0.6f + o), i + q * 0.05f, alpha(0xFF0E0B0A, 0.8f * left)); } }
    /** One corner of the torn ground: i along the gap, b from its middle over the wall and the lip down to the grass. */
    private static void lip(MagicMesh m, int i, int b, int side, float road, float G, float left, int c) {
        float end = i == 0 || i == 18 ? 0 : left, z = 0.15f * (rnd(i, 1141) - 0.5f) * 2, w = (0.12f + 0.17f * rnd(i, 1142)) * end, up = (0.10f + 0.32f * rnd(i * 2 + side, 1143)) * end, out = (0.10f + 0.12f * rnd(i * 2 + side, 1144)) * end, foot = (0.20f + 0.35f * rnd(i * 2 + side, 1145)) * end;
        m.node(1.2f + road * i / 18f, G + (b < 2 ? 0.012f + 0.004f * b : b == 2 ? up : b == 3 ? up * 0.85f : 0.005f), z + side * (b == 0 ? 0 : b == 1 ? w * 0.8f : b == 2 ? w + out : b == 3 ? w + out + 0.08f * end : w + out + foot), 0.5f, 0.5f, c);
    }
    /** The torn ground under the crescent: a black gap with the brown of the far wall in it, and the turf broken up into steep lips on both sides. */
    private static void rift(MagicMesh m, float road, float G, float left) {
        for (int side = -1; side <= 1; side += 2) for (int i = 0; i < 18; i++) for (int b = 0; b < 4; b++) {
            float k = rnd(i * 2 + side, 1140 + b); int c = b == 0 ? INK : b == 1 ? blend(side > 0 ? 0xFF33251B : 0xFF120C08, 0xFF1A120D, k) : b == 2 ? blend(0xFF4C3829, 0xFF382A1F, k) : blend(0xFF3C4E2C, 0xFF2C3B22, k);
            lip(m, i, b, side, road, G, left, c); lip(m, i, b + 1, side, road, G, left, c); lip(m, i + 1, b, side, road, G, left, c); lip(m, i + 1, b + 1, side, road, G, left, c); m.net(SOFT, false, 2); }
        for (int i = 0, n = m.some(14, 7); i < n; i++) { float f = (i + 0.4f * rnd(i, 1147)) / n, sd = i % 2 == 0 ? 1 : -1; bit(m, i % 3 == 0 ? DIRT : GRASS, 1.5f + (road - 0.5f) * f, G - 0.10f + 0.12f * left, sd * (0.38f + 0.22f * rnd(i, 1148)), (0.30f + 0.26f * rnd(i, 1149)) * left, sd * (0.45f + 0.5f * rnd(i, 1150)), i); }
    }

    // ------------------------------------------------------------------ Black Star, the swarm
    private static final float[] WAY = new float[3];
    private static final float[] GO = {14, 18.2f, 22.4f, 28.2f}, ARRIVE = {17.4f, 21.8f, 26, 31.6f}, WX = {0, 4.2f, 8.0f, 11.0f, -2.5f}, WY = {0, 1.5f, 2.3f, 2.9f, 0}, WZ = {0, -1.9f, 1.8f, -0.6f, 0};
    /** Where the feet of the caster are, in blocks from where the spell began: from star to star, each time in a bow, the last one straight down on the target. */
    static void way(float t, float len, float[] o) {
        int k = 0; while (k < 3 && t > ARRIVE[k]) k++;
        float f = clamp((t - GO[k]) / (ARRIVE[k] - GO[k])), g = k == 3 ? f * f : smooth(f), x1 = k == 3 ? len + WX[4] : WX[k + 1], hang = k > 0 && f <= 0 ? -0.12f * smooth((t - ARRIVE[k - 1]) / 0.8f) : 0;
        o[0] = mix(WX[k], x1, g); o[1] = mix(WY[k], WY[k + 1], k == 3 ? g : smooth(f * 1.2f)) + hang * (1 - f) + (k < 3 ? 0.55f : 0.35f) * sin(3.1416f * f); o[2] = mix(WZ[k], WZ[k + 1], g);
    }
    /** One star: a hard black ball, no light in it; a silver thread round it and one worn stroke of blue where the day is bent. */
    private static void orb(MagicMesh m, float x, float y, float z, float r, int seed) {
        if (r < 0.03f) return; m.facing(x, y, z, SEE); float w = 0.010f + 0.040f * r, near = m.eye(0) - x, ny = m.eye(1) - y, nz = m.eye(2) - z; r *= smooth((len(near, ny, nz) - 1.1f) / 1.6f); if (r < 0.03f) return;
        int parts = r > 0.6f ? 18 : r > 0.24f ? 10 : 7; float lean = 0.6f + 0.9f * rnd(seed, 1304), lx = cos(lean) * w * 0.9f, lh = sin(lean) * w * 0.9f;
        for (int o = 0; o < 2; o++) { for (int k = 0; k <= parts; k++) { float a = 3.1416f * k / parts; for (int e = 1; e >= -1; e -= 2) { float q = r * (1 + 0.07f * (rnd(seed * 23 + k * 2 + e, 1301) - 0.5f)), c = -cos(a) * q + (o == 0 ? lx : 0), h = sin(a) * q * e + (o == 0 ? lh : 0); m.node(x + SEE[3] * c + SEE[6] * h, y + SEE[7] * h, z + SEE[5] * c + SEE[8] * h, 0.5f, 0.5f, o == 0 ? SILVER : INK); } } m.net(SOFT, false, 2); }
        float a0 = TAU * rnd(seed, 1302); for (int k = 0; k <= 5; k++) { float g = k / 5f, a = a0 + 2.2f * g, c = cos(a), h = sin(a), th = 0.10f * r * sin(3.1416f * g) * (0.4f + 1.1f * rnd(seed * 5 + k, 1303)); for (int e = 0; e < 2; e++) { float q = r * (0.80f - 0.45f * g) - th * e; m.node(x + SEE[3] * c * q + SEE[6] * h * q, y + SEE[7] * h * q, z + SEE[5] * c * q + SEE[8] * h * q, 0.5f, 0.5f, INDIGO); } } m.net(SOFT, false, 2);
    }
    /** A cut with the sword throws ink into the air, every drop draws itself together into a small black star that hangs there dead still. Three of them pull the caster over the field on a crooked path; the rest hang on to the target and pull its guard open. One cut from above, then all of them fall into one and it breaks. */
    private static void swarm(MagicMesh m, float t, float dur, float len, float p) {
        float G = -1.47f, hit = t - 31.6f, fall = clamp((t - 33) / 3.6f), burst = t - 40, CX = len + 0.2f, CY = -0.10f, land = smooth(hit / 0.6f); dusk(0.85f * smooth((t - 2) / 4) * (1 - smooth((t - 44) / 7)));
        way(t, len, WAY); int n = m.some(24, 13);
        // the throw: the ink that the blade leaves in the air on its way up
        if (t > 4 && t < 10) for (int i = 0; i < 6; i++) { float in = clamp((t - 4) / 1.6f - 0.25f * rnd(i, 1312)), off = smooth((t - 5.6f + 1.2f * rnd(i, 1313)) / 3.4f), R = i == 0 ? 1.25f : 0.9f + 0.95f * rnd(i, 1314); for (int k = 0; k <= 8; k++) { float g = mix(0.75f * off, in, k / 8f), a = -1.0f + 2.5f * g; dot(0.55f + R * 0.75f * sin(3.1416f * (0.15f + 0.7f * g)), -0.1f + R * sin(a) * 0.9f, R * 0.8f * cos(a * 1.15f) - 0.3f * g, k == 0 || k == 8 ? 0 : (i == 0 ? 0.24f * sin(3.1416f * k / 8f) + 0.02f : 0.02f + 0.05f * rnd(i, 1311)) * (1 - off)); } ink(m, i == 0 ? 0.035f : 0.014f, i == 0 ? SILVER : i % 2 == 0 ? BLUE : INDIGO, 1); }
        for (int i = 0; i < n + 3; i++) {
            boolean step = i < 3; int j = i - 3; float f = step ? 0 : (j + 0.5f * rnd(j, 1321)) / n, sd = j % 2 == 0 ? 1 : -1;
            float x = step ? WX[i + 1] : 2.6f + (len - 2.2f) * f, y = step ? WY[i + 1] - 1.78f : -0.85f + 3.3f * rnd(j, 1322), z = step ? WZ[i + 1] : sd * (1.35f + 2.3f * rnd(j, 1323)), r = step ? 0.40f : 0.14f + 0.26f * rnd(j, 1324) * rnd(j, 1325) + 0.07f * (j % 4 == 0 ? 1 : 0), from = 4.8f + 0.28f * x + (step ? 0 : 1.6f * rnd(j, 1326)), q = (t - from) / 4.6f, e = ease(q); if (q <= 0) continue;
            if (step && t > ARRIVE[i] + 0.7f) { float u = (t - ARRIVE[i] - 0.7f) / 6; if (u < 1) for (pass = 1; pass <= 2; pass++) for (int k = 0; k < 7; k++) { float a = TAU * (k + rnd(k, 1331 + i)) / 7, c = cos(a), h = sin(a), d = 0.25f + 1.0f * ease(u); hook(m, x - 0.5f * u, y + h * d - 0.9f * u * u, z + c * d, -0.3f, h, c, 0, -c, h, (0.25f + 0.4f * rnd(k, 1332)) * (1 - u * u), 0.10f * (1 - u), 1.2f, k % 2 == 0 ? BLUE : INDIGO, 1); } pass = 0; continue; }
            float X = mix(0.9f, x, e), Y = mix(0.1f, y, e) + 0.5f * sin(3.1416f * clamp(q)), Z = mix(0, z, e), tail = clamp(q) < 1 ? 1 - e : 0;
            boolean cling = !step && j >= n - 9; float c0 = cling ? smooth((t - 20 - 0.45f * (n - 1 - j)) / 3) : 0, a = TAU * (j + 0.6f * rnd(j, 1341)) / 9;
            if (cling) { float tug = 0.10f * sin(t * 1.9f + j * 2) * c0; X = mix(X, CX + 0.35f * (rnd(j, 1342) - 0.5f), c0); Y = mix(Y, Math.max(G + 0.25f, CY + (1.15f + 0.35f * rnd(j, 1343) + tug) * sin(a)), c0); Z = mix(Z, (1.45f + 0.3f * rnd(j, 1344) + tug) * cos(a), c0); }
            float g0 = clamp(fall * 1.25f - 0.25f * (1 - f)), g = g0 * g0 * g0; float oX = X, oY = Y, oZ = Z; X = mix(X, CX, g); Y = mix(Y, CY, g); Z = mix(Z, 0, g); if (g > 0.985f) continue;
            if (g > 0.02f) { float b = Math.max(0, g - 0.22f); for (int k = 0; k <= 4; k++) { float w = k / 4f, v = mix(b, g, w); dot(mix(oX, CX, v), mix(oY, CY, v), mix(oZ, 0, v), r * 0.42f * w); } ink(m, 0.02f, BLUE, 1); }
            if (tail > 0.02f) { float b = ease(Math.max(0, q - 0.22f)); for (int k = 0; k <= 4; k++) { float w = k / 4f, v = mix(b, e, w); dot(mix(0.9f, x, v), mix(0.1f, y, v) + 0.5f * sin(3.1416f * clamp(mix(Math.max(0, q - 0.22f), q, w))), mix(0, z, v), r * 0.38f * w); } ink(m, 0.02f, i % 2 == 0 ? BLUE : INDIGO, 1); }
            if (c0 > 0.6f && fall < 0.3f) { for (int k = 0; k <= 5; k++) { float w = k / 5f; dot(mix(CX, X, w), mix(CY + 0.25f * sin(a), Y, w) + 0.05f * sin(w * 9 + t), mix(0.30f * cos(a), Z, w), k == 0 ? 0 : 0.02f + 0.07f * w * w); } ink(m, 0.014f, BLUE, 1); }
            float used = step ? smooth((t - ARRIVE[i] + 0.5f) / 0.8f) : 0; orb(m, X, Y - 0.10f * used, Z, r * (0.35f + 0.65f * smooth(q * 1.3f)) * (1 + 0.15f * used), i);
            if (r > 0.27f && q > 1 && c0 < 0.1f && g < 0.02f) { for (int k = 0; k < 3; k++) { float u = frac(t * 0.05f + rnd(i * 3 + k, 1351)), b = TAU * rnd(i * 3 + k, 1352) + 0.8f * u, D = r * (2.8f - 1.8f * u); for (int h = 0; h <= 4; h++) { float w = h / 4f, v = b + 0.7f * w; dot(X + 0.1f, Y + D * (1 - 0.18f * w) * sin(v), Z + D * (1 - 0.18f * w) * cos(v), h == 0 || h == 4 ? 0 : 0.03f * sin(3.1416f * u)); } ink(m, 0.010f, INDIGO, 1); } }
        }
        // what the stars do to the ground: loose turf rises under them and hangs, and drops when they go
        for (int i = 0, k = m.some(16, 7); i < k; i++) { float x = 2 + (len - 1) * (i + rnd(i, 1361)) / k, up = smooth((t - 7 - 0.3f * x) / 6) * (1 - fall * fall), z = (i % 2 == 0 ? 1 : -1) * (1.1f + 2.2f * rnd(i, 1362)); bit(m, i % 3, x, G - 0.25f + (0.4f + 1.5f * rnd(i, 1363)) * up, z, (0.14f + 0.24f * rnd(i, 1364)) * smooth(up * 4), t * 0.05f + i, i); }
        // taut ink from the hand to the star that pulls
        for (int k = 0; k < 4; k++) { float on = smooth((t - GO[k] + 1.6f) / 1.2f) * (1 - smooth((t - ARRIVE[k] + 0.7f) / 0.7f)); if (on < 0.03f) continue; float tx = k == 3 ? CX : WX[k + 1], ty = k == 3 ? CY : WY[k + 1] - 1.78f, tz = k == 3 ? 0 : WZ[k + 1], hx = WAY[0] + 0.7f, hy = WAY[1] - 0.25f, hz = WAY[2] - 0.25f; for (int i = 0; i < 4; i++) { for (int h = 0; h <= 7; h++) { float w = h / 7f, sw = 0.16f * sin(3.1416f * w); dot(mix(tx, hx, w * on), mix(ty, hy, w * on) + sw * (rnd(i, 1371) - 0.3f), mix(tz, hz, w * on) + sw * 2 * (rnd(i, 1372) - 0.5f), h == 7 ? 0 : (0.025f + 0.05f * rnd(i, 1373)) * (1 - 0.6f * w)); } ink(m, 0.014f, i == 0 ? SILVER : BLUE, 1); } }
        if (hit > -0.4f && hit < 6) {                                                 // the cut from above, high right to low left, as the sword goes
            float in = clamp((hit + 0.4f) / 0.8f), off = smooth((hit - 1) / 5); for (int o = 0; o < 5; o++) { float sh = o == 0 ? 0 : 0.10f + 0.30f * rnd(o, 1381); for (int k = 0; k <= 12; k++) { float g = mix(0.8f * off * (o == 0 ? 0.6f : 1), in, k / 12f), a = 2 * g - 1; dot(CX + 0.35f - 0.75f * (1 - a * a) * 0.4f - sh * 0.4f, CY + 0.35f - 1.55f * a + sh, -2.15f * a + sh * 0.7f, (k == 0 || k == 12 ? 0 : 1) * (o == 0 ? 0.26f : 0.08f) * (1 - a * a * 0.85f) * (1 - off)); } ink(m, o == 0 ? 0.045f : 0.02f, o == 0 ? SILVER : BLUE, 1); }
            hop(m, hit, CX - 1, G, 0, 2.8f, 0.55f, 1391); }
        float one = smooth((fall - 0.72f) / 0.28f) * (1 - smooth((t - 38.8f) / 1.1f) * 0.45f); if (one > 0 && burst < 0) { float R = 1.25f * one; for (pass = 1; pass <= 2; pass++) for (int i = 0; i < 11; i++) { float a = TAU * (i + rnd(i, 1395)) / 11 + t * 0.05f, c = cos(a), h = sin(a); hook(m, CX, CY + h * R * 0.93f, c * R * 0.93f, 0, h, c, 0, c, -h, R * (0.15f + 0.45f * rnd(i, 1396) * rnd(i, 1397)), 0.11f * R, 1.4f, i % 2 == 0 ? BLUE : INDIGO, 1); } pass = 0; orb(m, CX, CY, 0, R, 77); }
        if (burst >= 0 && burst < 12) { float out = ease(burst / 5), end = 1 - smooth((burst - 3) / 8); for (pass = 1; pass <= 2; pass++) for (int i = 0, k = m.some(24, 12); i < k; i++) { float a = TAU * (i + rnd(i, 1401)) / k, el = (rnd(i, 1402) - 0.35f) * 1.6f, c = cos(a) * cos(el), h = sin(el), v = sin(a) * cos(el), d = 0.3f + 2.6f * out * (0.4f + 0.7f * rnd(i, 1403)), y = CY + h * d - 0.035f * burst * burst * rnd(i, 1404); if (y < G) continue; hook(m, CX + c * d, y, v * d, c, h, v, -v, 0.4f, c, (0.2f + 0.9f * rnd(i, 1405) * rnd(i, 1406)) * end, 0.13f * end, 1.2f, i % 4 == 0 ? SILVER : i % 2 == 0 ? BLUE : INDIGO, 1); } pass = 0; hop(m, burst, CX, G, 0, 3.4f, 0.7f, 1411); dirt2(m, burst, CX, G, 2.4f); }
        for (int i = 0, k = m.some(8, 4); i < k && t > 30 && t < 50; i++) { float a = TAU * rnd(i, 1421); m.sprite(SMOKE, false, CX + 1.1f * cos(a), G + 0.25f, 1.1f * sin(a), 0.45f + 0.4f * rnd(i, 1422), i + t * 0.05f, alpha(INK, 0.75f * smooth((t - 32) / 3) * (1 - smooth((t - 42) / 8)))); }
    }

    // ------------------------------------------------------------------ Black Warrior
    /** When each piece of the armour closes: legs, body, right arm, left arm, helmet. The film and the game draw the pieces on the player, this draws the ink that brings them. */
    static final float[] SHUTS = {10, 13, 16, 18, 21};
    /** The sword goes into the ground and the shadow under the player rises as black ink and hardens into plates. First the armour throws everything away from it, then it pulls everything in; at the end it breaks off in pieces. */
    private static void warrior(MagicMesh m, float t, float dur) {
        float end = t - (dur - 18), wear = smooth((t - 22) / 4) * (1 - smooth(end / 2)), push = t - 28, pull = smooth((t - 46) / 4) * (1 - smooth((t - 59) / 3)); boolean own = len(m.eye(0), m.eye(1) - 1.6f, m.eye(2)) < 0.7f; dusk(0.75f * smooth((t - 4) / 5) * (1 - smooth((end - 6) / 9)));
        pool(m, t, 0, 0.02f, 0, 1.35f * smooth((t - 7) / 5) * (1 - smooth((end - 8) / 8)) * (1 - 0.35f * wear), 1, 1, 1501);
        if (t > 7.5f && t < 27) for (pass = 1; pass <= 2; pass++) {                    // ribbons of ink wind up the body, each ends where a plate shuts
            for (int i = 0, n = m.some(14, 8); i < n; i++) { float s = 7.5f + 11 * (i + rnd(i, 1511)) / n, u = (t - s) / 6.5f; if (u <= 0 || u >= 1) continue; float a0 = TAU * i * 0.38f, top = Math.min(own ? 0.9f : 2.15f, 0.5f + 1.7f * (s - 7.5f) / 10 + 0.3f); for (int k = 0; k <= 9; k++) { float g = clamp(u * 1.6f - 0.5f * (1 - k / 9f)), a = a0 + 3.6f * g, D = mix(1.1f, 0.36f, smooth(g * 1.8f)); dot(cos(a) * D * 0.85f, 0.03f + top * g, sin(a) * D * 1.15f, k == 0 || k == 9 ? 0 : (0.06f + 0.06f * rnd(i, 1512)) * smooth((1 - u) * 4)); } ink(m, 0.018f, i % 3 == 0 ? SILVER : i % 3 == 1 ? BLUE : INDIGO, 1); }
            for (int j = 0; j < 5; j++) { float q = t - SHUTS[j]; if (q < 0 || q > 5 || own && j > 0) continue; float y = j == 0 ? 0.35f : j == 1 ? 1.1f : j < 4 ? 1.3f : 1.85f, zz = j == 2 ? 0.5f : j == 3 ? -0.5f : 0; for (int i = 0; i < 7; i++) { float a = TAU * (i + rnd(i, 1521 + j)) / 7, c = cos(a), z = sin(a), d = 0.38f + 0.10f * q; hook(m, c * d, y + 0.2f * (rnd(i, 1522) - 0.5f), zz + z * d, c, 0.35f, z, 0, 1, 0, (0.25f + 0.40f * rnd(i, 1523)) * sin(3.1416f * clamp(q / 5)), 0.09f, 1.3f, i % 2 == 0 ? BLUE : SILVER, 1); } }
        }
        pass = 0;
        if (wear > 0.02f) for (pass = 1; pass <= 2; pass++) for (int i = 0, n = m.some(15, 7); i < n; i++) {     // ink lifts off the plates like slow flames, always upwards and back
            float live = frac(t * 0.045f + rnd(i, 1531)), sd = i % 2 == 0 ? 1 : -1, h = 0.55f + 1.05f * rnd(i, 1532), l = (0.22f + 0.50f * rnd(i, 1533)) * sin(3.1416f * live) * wear; hook(m, -0.22f - 0.10f * rnd(i, 1534), h + 0.25f * live, sd * (h > 1.1f ? 0.45f + 0.2f * rnd(i, 1535) : 0.28f), -0.55f, 0.75f, sd * 0.25f, -0.3f, 0.9f, 0, l, 0.085f * wear, 1.2f, i % 3 == 0 ? BLUE : INDIGO, 1); }
        pass = 0;
        for (int i = 0, n = m.some(12, 5); i < n && wear > 0.02f; i++) { float u = frac(t * 0.03f + rnd(i, 1541)), a = own ? 1.9f + 2.5f * rnd(i, 1542) : TAU * rnd(i, 1542), s = (0.025f + 0.045f * rnd(i, 1543)) * sin(3.1416f * u) * wear; dot(cos(a) * 0.65f - 0.4f * u, 0.3f + 2.3f * u, sin(a) * 0.75f, 0); dot(cos(a) * 0.65f - 0.4f * u, 0.3f + 2.3f * u + 1.3f * s, sin(a) * 0.75f, s); dot(cos(a) * 0.65f - 0.4f * u, 0.3f + 2.3f * u + 4 * s, sin(a) * 0.75f, 0); ink(m, 0.008f, INDIGO, 1); }     // loose drops that fall upwards
        if (push > 0 && push < 13) {                                                  // away: one ring of torn ink low over the ground, the turf goes with it
            float R = 0.8f + 4.6f * ease(push / 8), left = 1 - smooth((push - 3) / 8); for (pass = 1; pass <= 2; pass++) for (int i = 0, n = m.some(30, 14); i < n; i++) { float a = TAU * (i + 0.8f * rnd(i, 1551)) / n, c = cos(a), z = sin(a), D = R * (0.80f + 0.25f * rnd(i, 1552)); hook(m, c * D, 0.02f, z * D, c * 0.9f, 0.55f, z * 0.9f, c * 0.5f, 1, z * 0.5f, (0.35f + 0.75f * rnd(i, 1553)) * left * smooth(push), 0.17f * left, 1.3f, i % 4 == 0 ? SILVER : i % 2 == 0 ? BLUE : INDIGO, 1); }
            pass = 0; hop(m, push, 0, 0, 0, 3.9f, 0.7f, 1561); dirt2(m, push, 0, 0, 2.6f); }
        if (pull > 0.02f) {                                                           // and in: strokes over the ground and through the air run to the closed hand
            for (int i = 0, n = m.some(22, 10); i < n; i++) { float u = frac(t * 0.085f + rnd(i, 1571)), a = (rnd(i, 1572) - 0.5f) * 1.5f, D = 5.5f + 2 * rnd(i, 1573), h = i % 2 == 0 ? 0.06f : 0.3f + 1.9f * rnd(i, 1574); for (int k = 0; k <= 6; k++) { float g = k / 6f, v = clamp(u * 1.4f - 0.4f * (1 - g)), R = mix(D, 0.75f, v * v), b = a * (1 - 0.6f * v); dot(cos(b) * R, mix(h, h < 0.1f ? 0.08f : 1.25f, v * v), sin(b) * R - 0.15f * v, k == 0 || k == 6 ? 0 : (0.03f + 0.06f * rnd(i, 1575)) * sin(3.1416f * g)); } ink(m, 0.014f, i % 4 == 0 ? SILVER : i % 2 == 0 ? BLUE : INDIGO, pull * smooth(u * 6)); }
            for (int i = 0, n = m.some(12, 6); i < n; i++) { float u = frac(t * 0.06f + rnd(i, 1581)), a = (rnd(i, 1582) - 0.5f) * 1.4f, R = mix(6, 1.0f, u * u); bit(m, i % 3, cos(a) * R, 0.08f + 0.5f * u * rnd(i, 1583), sin(a) * R, (0.15f + 0.2f * rnd(i, 1584)) * pull * smooth(u * 6) * smooth((1 - u) * 5), t * 0.3f + i, i); } }
        if (end > 0 && end < 14) for (pass = 1; pass <= 2; pass++) for (int i = 0, n = m.some(26, 12); i < n; i++) { float a = TAU * (i + rnd(i, 1591)) / n, c = cos(a), z = sin(a), d = 0.35f + 1.3f * ease(end / 9) * rnd(i, 1592), y = 0.3f + 1.7f * rnd(i, 1593) + 0.12f * end - 0.022f * end * end; if (y < 0.02f || own && c > -0.2f && y > 0.7f) continue; hook(m, c * d, y, z * d, c, 0.3f, z, -z, 0.5f, c, (0.12f + 0.32f * rnd(i, 1594)) * (1 - smooth((end - 5) / 8)), 0.08f, 1.1f, i % 3 == 0 ? SILVER : i % 3 == 1 ? BLUE : INDIGO, 1); }
        pass = 0;
    }
}
