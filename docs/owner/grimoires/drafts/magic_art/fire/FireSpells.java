package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Flame Magic: the fire of the Vermillion family. Thick painted flames (deep red rim, orange body, gold heart) and blocky lions of fire. */
final class FireSpells extends MagicArt {
    private static final String[] PAGES = {"exploding_fireball", "sol_linea", "calderos", "leo_rugiens", "spiral_flame", "wild_bursting_flame", "ignis_columna", "calidos_brachium",
        "crimson_lion_king", "phoenix_flare", "shining_flame_cross", "combo_eruption", "leo_parma", "salamanders_breath", "exploding_buckshot"};
    private static final int KIT = NAMES.length - 1;
    private static final PaintFigure LION = new PaintFigure("fire_lion", KIT), KING = new PaintFigure("fire_king", KIT), PHOENIX = new PaintFigure("fire_phoenix", KIT),
        PAW = new PaintFigure("fire_paw", KIT), ARM = new PaintFigure("fire_arm", KIT), SALAMANDER = new PaintFigure("fire_salamander", KIT), CAULDRON = new PaintFigure("fire_cauldron", KIT);
    private static final int DEEP = 0xFF8A0D05, RED = 0xFFD8240A, ORANGE = 0xFFFF6A0A, GOLD = 0xFFFFB424, PALE = 0xFFFFF2B8, CHAR = 0xFF2C0B08, ASH = 0xFF3A2A28, WHITE = 0xFFFFFFFF;
    private static final float[] G = new float[10];

    @Override String[] pages() { return PAGES; }
    /** A figure's colour while it goes: the sheet's alpha is 0.92 .. 1, so only the last twelfth of alpha eats it away grain by grain. */
    private static int ink(float left) { return alpha(WHITE, left >= 1 ? 1 : 0.085f * clamp(left)); }
    /** Past the mark, then home. */
    private static float back(float x) { x = clamp(x) - 1; return 1 + 2.7f * x * x * x + 1.7f * x * x; }

    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        switch (spell) {
            case 0 -> fireball(m, t, dur, len, p);
            case 1 -> solLinea(m, t, dur, len, p);
            case 3 -> leoRugiens(m, t, dur, len, p);
            case 4 -> spiral(m, t, dur, len, p);
            case 7 -> brachium(m, t, dur, len, p);
            case 8 -> lionKing(m, t, dur, len, p);
            case 9 -> phoenix(m, t, dur, len, p);
            case 11 -> combo(m, t, dur, len, p);
            case 12 -> pawThrow(m, t, dur, len, p);
            case 13 -> breath(m, t, dur, len, p);
            case 14 -> buckshot(m, t, dur, len, p);
            default -> { return false; }
        }
        return true;
    }

    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        switch (spell) {
            case 2 -> calderos(m, t, dur, r);
            case 5 -> wild(m, t, dur, r);
            case 6 -> columna(m, t, dur, r);
            case 8 -> kingGround(m, t, dur, r);
            case 10 -> cross(m, t, dur, r);
            case 12 -> pawGrip(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }

    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        switch (spell) {
            case 0 -> bloom(m, t, dur, p);
            case 1 -> glint(m, t, dur, p);
            case 3 -> roar(m, t, dur, p);
            case 4 -> unwind(m, t, dur, p);
            case 7 -> punch(m, t, dur, p);
            case 8 -> crownBurst(m, t, dur, p);
            case 9 -> sunburst(m, t, dur, p);
            case 11 -> erupt(m, t, dur, p);
            default -> { return false; }
        }
        return true;
    }

    // ------------------------------------------------------------------ the family's fire
    /** One painted tongue of fire from x y z towards u: a deep red shape, an orange one in it and a gold heart, each with its own licking edge. 21 faces. */
    private static void flame(MagicMesh m, float x, float y, float z, float ux, float uy, float uz, float high, float wide, float seed, float t) {
        if (high < 0.06f || wide < 0.02f) return;
        float l = Math.max(1e-4f, len(ux, uy, uz)); ux /= l; uy /= l; uz /= l;
        float ex = m.eye(0) - x, ey = m.eye(1) - y, ez = m.eye(2) - z, el = Math.max(1e-4f, len(ex, ey, ez)); ex /= el; ey /= el; ez /= el;
        float sx = uy * ez - uz * ey, sy = uz * ex - ux * ez, sz = ux * ey - uy * ex, sl = len(sx, sy, sz);
        if (sl < 0.25f) { m.facing(x, y, z, G); float k = clamp((0.25f - sl) * 4); sx = mix(sx, G[3] * 0.25f, k); sy = mix(sy, G[4] * 0.25f, k); sz = mix(sz, G[5] * 0.25f, k); sl = Math.max(1e-4f, len(sx, sy, sz)); }
        sx /= sl; sy /= sl; sz /= sl;
        int rows = m.detail() > 0.6f ? 7 : 4;
        for (int k = 0; k < 3; k++) {
            float h = high * (k == 0 ? 1 : k == 1 ? 0.72f : 0.44f), w = wide * (k == 0 ? 0.5f : k == 1 ? 0.33f : 0.18f), lift = wide * 0.07f * k;
            for (int i = 0; i <= rows; i++) {
                float f = i / (float) rows, pr = f < 0.26f ? 0.55f + 0.45f * sin(f / 0.26f * PI / 2) : (float) Math.pow(Math.max(0, (1 - f) / 0.74f), 0.85);
                float bend = wide * 0.42f * f * sin(t * 0.62f - f * 4.6f + seed + k * 0.9f), a = 1 + 0.34f * sin(t * 0.9f - f * 11 + seed * 2 + k), b = 1 + 0.34f * sin(t * 0.8f - f * 13 + seed * 3 + k * 2);
                float along = h * (f - 0.06f), cx = x + ux * along + sx * bend + ex * lift, cy = y + uy * along + sy * bend + ey * lift, cz = z + uz * along + sz * bend + ez * lift;
                int c = k == 0 ? blend(DEEP, RED, f * 1.5f) : k == 1 ? blend(0xFFFF8A10, 0xFFE83A08, f) : blend(PALE, GOLD, f * 1.4f);
                m.node(cx - sx * w * pr * a, cy - sy * w * pr * a, cz - sz * w * pr * a, 0.1f + 0.2f * k, f * 0.9f, c);
                m.node(cx + sx * w * pr * b, cy + sy * w * pr * b, cz + sz * w * pr * b, 0.9f - 0.2f * k, f * 0.9f, c);
            }
            m.net(MOON, false, 2);
        }
    }

    /** A flame standing on the ground (or anywhere), upright. */
    private static void fire(MagicMesh m, float x, float y, float z, float high, float wide, float seed, float t) { flame(m, x, y, z, 0.05f * sin(seed * 3), 1, 0.05f * cos(seed * 5), high, wide, seed, t); }

    /** A ball of fire flying along d: a boiling heart with tongues torn off behind it. */
    private static void comet(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float r, float tail, float seed, float t) {
        if (r < 0.02f) return;
        float l = Math.max(1e-4f, len(dx, dy, dz)); dx /= l; dy /= l; dz /= l;
        axes(dx, dy, dz);
        float ax = F[3], ay = F[4], az = F[5], bx = F[6], by = F[7], bz = F[8];
        for (int i = 0, n = m.some(4, 2); i < n; i++) {
            float a = seed + t * 0.35f + i * TAU / n, ox = (ax * cos(a) + bx * sin(a)), oy = (ay * cos(a) + by * sin(a)), oz = (az * cos(a) + bz * sin(a));
            flame(m, x + ox * r * 0.45f, y + oy * r * 0.45f, z + oz * r * 0.45f, -dx + ox * 0.22f, -dy + oy * 0.22f, -dz + oz * 0.22f, tail * (0.75f + 0.25f * sin(t * 0.7f + i * 2)), r * 1.5f, seed + i, t);
        }
        FlowSoft.lump(m, x, y, z, r, 0.66f, ASH, (int) (seed * 3), t);
        m.halo(x, y, z, r, r * 2.6f, alpha(ORANGE, 0.45f));
        m.sprite(SPARK, true, x - dx * 0.1f, y, z - dz * 0.1f, r * 1.3f, t * 0.2f, alpha(PALE, 0.55f));
    }

    /** Sparks that drift up from a patch and die. */
    private static void embers(MagicMesh m, float x, float y, float z, float r, float high, int count, float t, float left) {
        if (left < 0.05f) return;
        for (int i = 0, n = m.some(count, count / 3); i < n; i++) {
            float f = frac(t * 0.045f + rnd(i, 71)), a = i * 2.4f + f * 2, q = r * (float) Math.sqrt(rnd(i, 72));
            m.streak(SPARK, true, x + cos(a) * q, y + high * f * (0.4f + rnd(i, 73)), z + sin(a) * q, 0.05f * sin(a), 0.22f, 0.05f * cos(a), 0.06f, alpha(ORANGE, 0), alpha(i % 3 == 0 ? PALE : GOLD, left * (1 - f)));
        }
    }

    private static void smoke(MagicMesh m, float x, float y, float z, float r, float seed, float left) { m.sprite(SMOKE, false, x, y, z, r, seed, alpha(ASH, 0.6f * left)); }

    /** A wall of painted fire turned round the upright axis: rings of the storm picture's flame band, ragged at the top. */
    private static void column(MagicMesh m, float x, float y, float z, float r0, float r1, float high, float twist, float t, int sides, int rows, int tint, float left) {
        if (high < 0.1f || r0 < 0.03f || left < 0.04f) return;
        sides = m.some(sides, 6); rows = m.some(rows, 3);
        for (int i = 0; i <= rows; i++) {
            float f = i / (float) rows;
            for (int k = 0; k <= sides; k++) {
                float a = k % sides * TAU / sides + twist * f - t * 0.11f, w = mix(r0, r1, f) * (1 + 0.20f * sin(a * 3 + f * 9 - t * 0.9f)) * (f > 0.99f ? 0.6f : 1), up = i == rows ? high * 0.14f * sin((k % sides) * 2.6f + t * 0.8f) : 0;
                m.node(x + cos(a) * w, y + high * f + up, z + sin(a) * w, f * high * 0.11f - t * 0.085f, (0.04f + 0.92f * (k % (sides + 1)) / sides) / 4f, alpha(tint, left * (i == rows ? 0.55f : 1)));
            }
        }
        m.net(STORM_PAINTING, false, sides + 1);
    }

    /** A band of fire that climbs a helix round the upright axis: thick, pointed at both ends. */
    private static void band(MagicMesh m, float x, float y, float z, float r, float high, float from, float turns, float wide, float t, int low, int top) {
        int n = m.some(18, 9);
        for (int i = 0; i <= n; i++) {
            float f = i / (float) n, a = from + turns * TAU * f, w = wide * sin(PI * clamp(f * 0.86f + 0.08f)) * (i % 2 == 0 ? 0.95f : 0.45f), q = r * (1 + 0.10f * sin(f * 11 - t * 0.8f));
            int c = blend(low, top, f);
            m.node(x + cos(a) * q, y + high * f - w * 1.3f, z + sin(a) * q, f * 2.4f - t * 0.09f, 0.01f, c);
            m.node(x + cos(a + 0.12f) * q * 1.06f, y + high * f + w * 1.3f, z + sin(a + 0.12f) * q * 1.06f, f * 2.4f - t * 0.09f, 0.24f, c);
        }
        m.net(STORM_PAINTING, false, 2);
    }

    // ------------------------------------------------------------------ Exploding Fireball: a pitched ball with a burning seam; it blooms like a flower
    private static void fireball(MagicMesh m, float t, float dur, float len, float p) {
        float x = Math.min(len, 1.7f + 1.6f * Math.max(0, t - 2)), r = 0.92f * p * ease(t / 3) * (x >= len ? 1 - smooth((t - dur + 2) / 2) : 1), y = 0.05f * sin(t);
        float tail = Math.min(x - 1.2f, 4.0f * p) + 0.3f;
        comet(m, x, y, 0, 1, 0, 0, r, tail, 1.3f, t);
        for (int s = 0; s < 2; s++) {      // the seam of a pitched ball: two bright curves that tumble
            for (int i = 0; i <= 24; i++) {
                float u = i * TAU / 24 + s * PI, a = 0.62f, b = 0.38f, sx = a * cos(u) + b * cos(3 * u), sy = a * sin(u) - b * sin(3 * u), sz = 0.97f * sin(2 * u), c = cos(t * 0.8f), d = sin(t * 0.8f), q = r * 1.12f;
                m.point(x + (sx * c - sy * d) * q, y + (sx * d + sy * c) * q, sz * q, r * 0.11f, s == 0 ? PALE : GOLD);
            }
            m.ribbon(RIBBON, true, 0, 0.5f);
        }
        if (t < 7) {      // the throw kicks a ring of fire out round the hand
            float e = ease(t / 5), live = 1 - smooth((t - 3) / 4), q = (0.5f + 1.1f * e) * p;
            for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = i * TAU / n, c = cos(a), s = sin(a); flame(m, 1.9f, c * q, s * q, 0.25f, c, s, (0.9f + 0.4f * (i % 2)) * p * live, 0.75f * p * live, i, t); }
            m.wave(1.9f, 0, 0, 1, 0, 0, 2.4f * p, t / 7, GOLD);
        }
    }

    private static void bloom(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), open = back(t / 6), die = 1 - smooth((t - 0.55f * dur) / (0.45f * dur)), size = 3.0f * p;
        for (int ring = 0; ring < 2; ring++) {
            int n = m.some(ring == 0 ? 9 : 6, 5);
            for (int i = 0; i < n; i++) {
                float a = i * TAU / n + ring * 0.5f + t * 0.025f, lean = mix(0.15f, ring == 0 ? 1.45f : 0.75f, open), h = size * (ring == 0 ? 1.25f : 0.9f) * ease(t / 5) * die;
                flame(m, cos(a) * 0.15f, -0.45f, sin(a) * 0.15f, cos(a) * sin(lean), cos(lean), sin(a) * sin(lean), h, h * (ring == 0 ? 0.75f : 0.68f), i + ring * 9, t);
            }
        }
        fire(m, 0, -0.45f, 0, size * 1.45f * open * die, size * 0.7f * die, 17, t);
        FlowSoft.lump(m, 0, 0, 0, size * 0.36f * ease(t / 3) * die, 0.95f - 0.5f * e, ASH, 5, t);
        m.halo(0, 0, 0, 0.6f, size * 1.4f * (1 - clamp(t / 10)), alpha(GOLD, 0.85f));
        m.sprite(SPARK, true, 0, 0.2f, 0, size * 1.3f * (1 - clamp(t / 8)), 0.3f, PALE);
        m.wave(0, -0.8f, 0, 0, 1, 0, size * 1.5f, clamp(t / 11), ORANGE);
        sparks(m, 0, 0.2f, 0, size * 1.4f, e, 26, 2, PALE, RED);
        for (int i = 0, n = m.some(6, 3); i < n && t > 6; i++) { float a = i * 2.4f, f = clamp((t - 6) / (dur - 6)); smoke(m, cos(a) * size * 0.6f * f, 0.3f + 1.4f * f + 0.2f * i % 2, sin(a) * size * 0.6f * f, 0.4f + 0.7f * f, i, (1 - f)); }
    }

    // ------------------------------------------------------------------ Sol Linea: a small sun at the hand, and a spear of sunfire dead straight with two threads wound round it
    private static void solLinea(MagicMesh m, float t, float dur, float len, float p) {
        float head = Math.min(len, 1.8f + 2.4f * Math.max(0, t - 2)), thin = 1 - smooth((t - 0.62f * dur) / (0.38f * dur)), in = ease(t / 3), sun = 1 - smooth((t - 6) / 7), tail = mix(1.6f, Math.max(1.6f, head - 4), smooth((t - 0.55f * dur) / (0.45f * dur)));
        // the sun: a gold disc with twelve pointed rays
        if (sun > 0.02f) {
            float r = 0.34f * p * in * sun;
            m.orb(MOON, false, 1.7f, 0, 0, r, 0, PALE, EVEN, 12);
            for (int i = 0; i < 12; i++) { float a = i * TAU / 12 + t * 0.14f, l = r * (i % 2 == 0 ? 5.2f : 3.3f); point3(m, 1.68f, sin(a) * r * 1.15f, cos(a) * r * 1.15f, 0, sin(a) * l, cos(a) * l, r * 0.42f, 0, 0.25f, 0.6f, 4, 0, ORANGE, GOLD, 1); }
            m.halo(1.7f, 0, 0, 0.4f, r * 5, alpha(ORANGE, 0.55f * sun));
        }
        if (t < 2 || head - tail < 0.3f) return;
        float w = 0.40f * p * thin;
        // shaft: a gold rod in a red skin of speed
        profile(); turn(0, w * 0.25f, ORANGE, GOLD); turn((head - tail) * 0.55f, w * 0.85f, GOLD, PALE); turn(head - tail - 1.2f * p, w, GOLD, PALE); turn(head - tail - 0.3f, w * 0.7f, PALE, WHITE); lathe(m, tail, 0, 0, 1, 0, 0, 8, t * 0.4f, 1);
        point3(m, head - 0.5f, 0, 0, 2.3f * p * thin, 0, 0, 0.88f * p * thin, 0.45f, 0.28f, 1, 4, t * 0.9f, 0xFFFF8210, PALE, 1);      // the blade of it
        for (int i = 0; i < 4; i++) { float a = i * PI / 2 + t * 0.9f + PI / 4; flame(m, head - 0.6f, cos(a) * w * 1.4f, sin(a) * w * 1.4f, -1, cos(a) * 0.34f, sin(a) * 0.34f, 3.2f * p * thin, 1.1f * p * thin, i, t * 1.5f); }
        for (int s = 0; s < 2; s++) {      // two threads wound round it
            int n = m.some(44, 24);
            for (int i = 0; i <= n; i++) { float f = i / (float) n, x = mix(tail, head - 0.6f, f), a = x * 1.9f - t * 1.3f + s * PI, q = (0.85f + 0.65f * sin(PI * f)) * p * (0.4f + 0.6f * thin); m.point(x, cos(a) * q, sin(a) * q, 0.36f * p * thin * (0.3f + f), s == 0 ? blend(RED, ORANGE, f) : blend(ORANGE, GOLD, f)); }
            m.ribbon(RIBBON, false, 3, -t * 0.2f);
            for (int i = 0; i <= n; i++) { float f = i / (float) n, x = mix(tail, head - 0.6f, f), a = x * 1.9f - t * 1.3f + s * PI, q = (0.85f + 0.65f * sin(PI * f)) * p * (0.4f + 0.6f * thin); m.point(x, cos(a) * q, sin(a) * q, 0.13f * p * thin, alpha(PALE, f)); }
            m.ribbon(RIBBON, true, 2, -t * 0.2f);
        }
        for (int i = 0; i < 3; i++) {      // where it has passed, small suns hang in the air
            float x = 3.6f + i * 3.4f, age = t - 2 - (x - 1.8f) / 2.4f; if (age < 0 || x > head) continue;
            sunRing(m, x, (1.1f + 0.8f * ease(age / 6)) * p, (i % 2 == 0 ? 0.08f : -0.08f) * t, 1 - smooth((age - 6) / 5));
        }
        m.halo(head, 0, 0, 0.3f, 1.3f * p * thin, alpha(GOLD, 0.75f));
        m.sprite(SPARK, true, head + 0.6f * p, 0, 0, 1.2f * p * thin, t * 0.25f, alpha(PALE, 0.9f));
    }

    /** A gold hoop with eight pointed rays, standing across the line of flight. */
    private static void sunRing(MagicMesh m, float x, float r, float turn, float left) {
        if (left < 0.04f) return;
        float w = r * 0.17f;
        for (int i = 0; i <= 16; i++) { float a = i * TAU / 16 + turn; m.node(x, cos(a) * r, sin(a) * r, 0.2f, 0.3f, alpha(ORANGE, left)); m.node(x, cos(a) * (r + w), sin(a) * (r + w), 0.8f, 0.3f, alpha(GOLD, left)); }
        m.net(MOON, false, 2);
        for (int i = 0; i < 8; i++) { float a = i * TAU / 8 + turn, c = cos(a), s = sin(a), l = r * (i % 2 == 0 ? 0.75f : 0.45f) * left; point3(m, x, c * (r + w * 0.6f), s * (r + w * 0.6f), 0, c * l, s * l, w * 1.1f * left, 0.1f, 0.2f, 0.6f, 4, 0, ORANGE, PALE, 1); }
    }

    private static void glint(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), r = 6.2f * p, k = back(t / 4) * (1 - smooth((t - 0.6f * dur) / (0.4f * dur)));
        m.facing(0, 0, 0, G);
        for (int i = 0; i < 8; i++) {      // a red star under a gold one; its upright points stand far over the head
            float a = i * TAU / 8 + PI / 2, l = r * (i == 0 ? 1.35f : i % 2 == 0 ? 1 : 0.55f) * k, c = cos(a), s = sin(a), x = G[3] * c + G[6] * s, y = G[4] * c + G[7] * s, z = G[5] * c + G[8] * s;
            point3(m, 0, 0, 0, x * l, y * l, z * l, r * 0.20f * k, 0.2f, 0.16f, 0.6f, 4, 0, DEEP, ORANGE, 1);
            point3(m, G[0] * 0.25f, G[1] * 0.25f, G[2] * 0.25f, x * l * 0.82f, y * l * 0.82f, z * l * 0.82f, r * 0.11f * k, 0.2f, 0.16f, 0.6f, 4, 0, GOLD, PALE, 1);
        }
        sunRing(m, 0, r * 0.45f * ease(t / 6), t * 0.1f, k);
        m.wave(0, 0, 0, 1, 0, 0, r, clamp(t / 9), GOLD);
        m.halo(0, 0, 0, 0.5f, r * 1.1f * (1 - e), alpha(GOLD, 0.8f));
        sparks(m, 0.2f, 0, 0, r, e, 14, 5, PALE, ORANGE);
        for (int i = 0; i < 3; i++) flame(m, 0, 0, 0, 1, 0.45f * cos(i * 2.1f), 0.45f * sin(i * 2.1f), r * k, r * 0.34f * k, i, t);      // the blade comes out behind
    }

    // ------------------------------------------------------------------ Calderos: five black cauldrons break out of the ground, boil, and throw up pillars of fire
    private static void calderos(MagicMesh m, float t, float dur, float r) {
        float rise = back(t / 5), up = back((t - 10) / 5), gone = smooth((t - dur + 9) / 9), mouth = 0.40f * r;
        for (int s = 0; s < 5; s++) {
            float x = s == 1 ? r : s == 2 ? -r : 0, z = s == 3 ? r : s == 4 ? -r : 0, size = mouth / 13f * rise;
            float y = -0.5f * (1 - rise) - 0.6f * gone;
            PaintFigure.rest(); CAULDRON.draw(m, x, y, z, size, s * 1.3f, 0, 0, 9, 0.1f, WHITE);
            // the boiling mouth
            float boil = clamp(t / 9);
            for (int i = 0; i <= 2; i++) for (int k = 0; k <= 10; k++) { float a = k % 10 * TAU / 10, q = i / 2f * mouth * 0.82f * rise; m.node(x + cos(a) * q, 0.14f + 0.05f * sin(a * 3 + t * 0.7f + s) * (i == 1 ? 1 : 0), z + sin(a) * q, 0.3f + 0.2f * i, 0.3f, alpha(i == 0 ? blend(ORANGE, PALE, boil * (0.6f + 0.4f * sin(t * 0.9f + s))) : i == 1 ? blend(RED, ORANGE, boil) : DEEP, 1 - gone)); }
            m.net(MOON, false, 11);
            if (t < 10) {      // it spits before it bursts
                for (int i = 0; i < 2; i++) { float f = frac(t * 0.21f + rnd(s * 4 + i, 3)), a = i * 3.1f + s; FlowSoft.lump(m, x + cos(a) * mouth * 0.3f, 0.2f + 0.9f * sin(PI * f), z + sin(a) * mouth * 0.3f, 0.13f * boil * (1 - f * 0.5f), 0.8f, ASH, i, t); }
                fire(m, x, 0.15f, z, mouth * (0.7f + 0.9f * boil) * rise, mouth * 1.3f * rise, s * 3.1f, t);
                m.halo(x, 0.3f, z, 0.3f, mouth * 1.6f * boil, alpha(ORANGE, 0.5f));
                continue;
            }
            float h = 4.6f * mouth * up * (1 - 0.7f * gone), w = mouth * (0.80f - 0.55f * gone);
            column(m, x, 0.1f, z, w, w * 0.62f, h, 1.6f, t + s * 7, 8, 5, 0xFFFFFFFF, 1);
            for (int i = 0, n = m.some(3, 2); i < n; i++) { float a = i * TAU / n + s + t * 0.05f; flame(m, x + cos(a) * w * 0.9f, 0.15f, z + sin(a) * w * 0.9f, cos(a) * 0.35f, 1, sin(a) * 0.35f, h * 0.56f, mouth * 1.05f * (1 - gone), i + s, t); }
            fire(m, x, 0.1f + h * 0.80f, z, mouth * 2.1f * up * (1 - gone), mouth * 1.7f * (1 - gone), s * 2.2f, t);
            for (int i = 0; i < 2; i++) { float f = clamp((t - 10 - i * 3) / 14), a = i * PI + s * 2.1f; if (f > 0 && f < 1) FlowSoft.lump(m, x + cos(a) * f * mouth * 1.9f, 0.3f + 3.2f * mouth * f * (1 - f) * 2.6f, z + sin(a) * f * mouth * 1.9f, mouth * 0.19f * (1 - 0.5f * f), 0.75f - 0.2f * f, ASH, i + s, t); }
            m.wave(x, 0.12f, z, 0, 1, 0, mouth * 2.2f, clamp((t - 10) / 9), GOLD);
        }
        embers(m, 0, 0.3f, 0, r, 4, 30, t, clamp((t - 8) / 4) * (1 - gone));
    }

    // ------------------------------------------------------------------ a lion of flame: it bounds, its mane and back stream fire behind it
    /** x y z: where its feet are; u blocks a model unit; run 1 bounding .. 0 standing; roar 0..1. It faces +x. */
    private static void lion(MagicMesh m, PaintFigure fig, float x, float y, float z, float u, float t, float run, float roar, float shown) {
        float g = t * 0.82f, s = sin(g) * run, hop = Math.abs(sin(g * 0.5f + 0.4f)) * 7 * u * run, pitch = -0.16f * cos(g) * run;
        PaintFigure.rest();
        PaintFigure.bend(0, -0.10f * roar, 0, 0);
        PaintFigure.bend(1, 0.10f * s - 0.34f * roar + 0.05f * sin(t * 2.3f) * roar, 0, 0);
        PaintFigure.bend(2, 0.22f + 0.16f * run + 0.55f * roar, 0, 0);
        PaintFigure.bend(3, -0.95f * s - 0.1f * roar, 0, 0); PaintFigure.bend(4, -0.95f * sin(g - 0.45f) * run, 0, 0);
        PaintFigure.bend(5, 0.95f * s + 0.12f * roar, 0, 0); PaintFigure.bend(6, 0.95f * sin(g - 0.45f) * run + 0.12f * roar, 0, 0);
        PaintFigure.bend(7, 0.25f * sin(g - 1) + 0.3f, 0.25f * sin(t * 0.3f), 0); PaintFigure.bend(8, 0.45f + 0.3f * sin(g - 2), 0, 0);
        fig.draw(m, x, y + hop, z, u, PI / 2, pitch, -99, 99, 0.1f, ink(shown));
        float back = -1;
        for (int i = 0, n = m.some(11, 6); i < n; i++) {      // living fire off the mane, the spine and the tail
            float ax = i < 6 ? 11 - i * 0.6f : 6 - (i - 6) * 5.5f, ay = i < 6 ? 19 + 8 * cos(i * 1.15f) : 19.5f, az = i < 6 ? 7.6f * sin(i * 1.15f + 0.3f) : sin(i * 2.7f) * 3;
            flame(m, x + ax * u, y + hop + ay * u - pitch * ax * u, z + az * u, back, 0.42f + (i < 6 ? 0.3f * cos(i * 1.15f) : 0.25f) + (1 - run) * 0.9f, az * 0.03f, (11 + 6 * run + (i % 3) * 3) * u * shown, 7.5f * u * shown, i * 1.7f, t);
        }
        flame(m, x - 26 * u, y + hop + 17 * u, z, -1, 0.5f, 0, 16 * u * shown, 9 * u * shown, 4, t);
    }

    private static void leoRugiens(MagicMesh m, float t, float dur, float len, float p) {
        float charge = dur * 0.65f, f = clamp(t / charge), along = 1 - (1 - f) * (1 - f) * (1 - f), from = 3.4f, x = mix(from, Math.max(from, len - 1.2f), along), u = 0.104f * p * mix(0.55f, 1, smooth(t / 5));
        float run = 1 - smooth((t - charge + 4) / 5), roar = smooth((t - charge + 1) / 4), gone = smooth((t - dur + 6) / 6), ground = -1.5f;
        lion(m, LION, x, ground, 0, u * (1 - 0.15f * gone), t, run, roar, 1 - gone);
        for (int i = 0, n = m.some(10, 5); i < n; i++) {      // the paws leave fire behind
            float q = mix(from - 1, x - 2.2f * p, i / (n - 1f)); if (q > x - 1.5f * p) continue;
            float age = (x - q) / Math.max(1, len) + gone * 0.8f, on = clamp(1.15f - 1.5f * age) * smooth(t / 3), side = (i % 2 == 0 ? 0.75f : -0.75f) * p;
            flame(m, q, ground, side, -0.45f, 1, 0, 1.5f * p * on, 1.1f * p * on, i, t);
        }
        m.halo(x, ground + 16 * u, 0, 1.5f, 24 * u, alpha(ORANGE, 0.30f * (1 - gone)));
        embers(m, x - 2.5f, ground, 0, 2.2f, 3.5f, 24, t, 1 - gone);
        if (roar > 0.05f) for (int k = 0; k < 3; k++) { float e = clamp((t - charge - k * 2.5f) / 8); if (e > 0 && e < 1) m.wave(x + 27 * u + e * 2.2f, ground + 18 * u, 0, 1, -0.1f, 0, (1.0f + 0.5f * k + 1.6f * e) * p, e, k == 1 ? GOLD : ORANGE); }
    }

    /** The roar where it lands: jaws of fire snap shut and break open into a ring. */
    private static void roar(MagicMesh m, float t, float dur, float p) {
        float r = 2.4f * p, shut = smooth((t - 1) / 4), out = ease((t - 5) / 9), die = 1 - smooth((t - 0.6f * dur) / (0.4f * dur)), in = back(t / 3);
        m.facing(0, 0, 0, G);
        float rx = G[3], rz = G[5], ux = G[6], uy = G[7], uz = G[8];
        for (int jaw = -1; jaw <= 1; jaw += 2) {      // two rows of fangs, above and below
            float off = jaw * r * (mix(1.05f, 0.30f, shut) + 0.75f * out);
            for (int i = 0, n = m.some(7, 5); i < n; i++) {
                float k = (i / (n - 1f) - 0.5f) * 2, bow = (1 - k * k) * 0.35f * r, a = k * r * 0.95f, h = r * (0.55f + (i % 2 == 0 ? 0.35f : 0) + (Math.abs(i - n / 2) == 2 ? 0.3f : 0)) * in * die;
                float x = rx * a + ux * (off + jaw * bow), y = uy * (off + jaw * bow) + 0.1f, z = rz * a + uz * (off + jaw * bow);
                flame(m, x, y, z, ux * jaw + rx * k * 0.45f, uy * jaw + 0.15f, uz * jaw + rz * k * 0.45f, h, h * 0.62f, i + jaw * 4, t);
            }
            int c = m.some(10, 6);
            for (int i = 0; i <= c; i++) { float k = (i / (float) c - 0.5f) * 2, bow = (1 - k * k) * 0.35f * r, a = k * r * 1.1f; m.point(rx * a + ux * (off + jaw * bow), uy * (off + jaw * bow) + 0.1f, rz * a + uz * (off + jaw * bow), r * 0.15f * (1 - 0.7f * k * k) * die * in, jaw > 0 ? ORANGE : RED); }
            m.ribbon(RIBBON, false, 1.5f, t * 0.1f);
            for (int i = 0; i < 6; i++) {      // white fangs on the inner edge
                float k = (i / 5f - 0.5f) * 2, bow = (1 - k * k) * 0.35f * r, a = k * r * 1.0f, o = off + jaw * bow, l = -jaw * r * (i == 1 || i == 4 ? 0.85f : 0.45f) * in * die;
                point3(m, rx * a + ux * o + G[0] * 0.3f, uy * o + 0.1f + G[1] * 0.3f, rz * a + uz * o + G[2] * 0.3f, ux * l, uy * l, uz * l, r * 0.14f * die, 0.6f, 0.12f, 0.7f, 4, 0.4f, GOLD, WHITE, 1);
            }
        }
        if (t >= 5) {
            float e = clamp((t - 5) / (dur - 5));
            for (int i = 0, n = m.some(14, 8); i < n; i++) { float a = i * TAU / n; fire(m, cos(a) * r * (0.4f + 0.9f * out), -0.95f, sin(a) * r * (0.4f + 0.9f * out), r * 0.75f * die, r * 0.5f, i, t); }
            FlowSoft.lump(m, 0, 0.1f, 0, r * 0.45f * (1 - clamp((t - 5) / 9)), 0.92f, ASH, 3, t);
            sparks(m, 0, 0.2f, 0, r * 1.7f, e, 28, 7, PALE, RED);
            for (int i = 0, n = m.some(8, 4); i < n; i++) { float a = i * 2.4f; smoke(m, cos(a) * r * out, -0.3f + 1.8f * e, sin(a) * r * out, r * (0.18f + 0.3f * e), i, die * (1 - e)); }
        }
        m.halo(0, 0.1f, 0, 0.8f, r * 1.5f * span(t, 3, 5, 6, 12), alpha(GOLD, 0.9f));
        m.wave(0, -0.9f, 0, 0, 1, 0, r * 2, clamp((t - 4) / 10), GOLD);
    }

    // ------------------------------------------------------------------ Spiral Flame: a drill of fire, three blades turning round a cone, its wake wound behind it
    private static void spiral(MagicMesh m, float t, float dur, float len, float p) {
        float head = Math.min(len, 2.2f + 1.7f * Math.max(0, t - 2)), die = 1 - smooth((t - 0.68f * dur) / (0.32f * dur)), grow = ease(t / 4), R = 1.6f * p * grow * (0.3f + 0.7f * die), spin = t * 1.15f;
        if (die < 0.02f) return;
        float nose = head + 1.6f * p, back = Math.max(1.2f, head - 2.6f * p);
        // the cone: painted flame wound tight
        int sides = m.some(12, 7), rows = m.some(6, 4);
        for (int i = 0; i <= rows; i++) { float f = i / (float) rows; for (int k = 0; k <= sides; k++) { float a = k * TAU / sides + spin + f * 2.6f, w = R * 0.80f * (1 - f) * (1 + 0.12f * sin(a * 3)) + 0.02f; m.node(mix(back, nose, f), cos(a) * w, sin(a) * w, f * 0.6f - t * 0.1f, (0.04f + 0.92f * k / sides) / 4f, blend(0xFFD8583C, WHITE, f * 1.4f)); } }
        m.net(STORM_PAINTING, false, sides + 1);
        for (int b = 0; b < 3; b++) {      // the blades: thick fins that screw forward
            int n = m.some(10, 6);
            for (int i = 0; i <= n; i++) {
                float f = i / (float) n, a = spin + b * TAU / 3 + f * 3.6f, in = R * 0.72f * (1 - f), out = in + R * 0.62f * sin(PI * clamp(f * 0.82f + 0.12f)), x = mix(back - 0.8f, nose, f);
                m.node(x, cos(a) * in, sin(a) * in, 0.2f, f, blend(RED, GOLD, f));
                m.node(x - 0.55f * p * (1 - f), cos(a - 0.45f) * out, sin(a - 0.45f) * out, 0.8f, f, blend(DEEP, ORANGE, f));
            }
            m.net(MOON, false, 2);
            float a = spin + b * TAU / 3 - 0.45f;
            flame(m, back, cos(a) * R * 1.05f, sin(a) * R * 1.05f, -1, cos(a) * 0.3f, sin(a) * 0.3f, 2.8f * p * die, 1.3f * p * die, b, t);
        }
        // the wake: three ropes wound from the hand, wider the nearer the head
        for (int b = 0; b < 3; b++) {
            int n = m.some(30, 16);
            for (int i = 0; i <= n; i++) { float f = i / (float) n, x = mix(1.6f, back, f), a = x * 1.25f - t * 1.15f + b * TAU / 3, q = R * (0.15f + 0.8f * f); m.point(x, cos(a) * q, sin(a) * q, 0.40f * p * die * (0.25f + f), alpha(blend(DEEP, b == 0 ? GOLD : ORANGE, f), smooth(f * 4))); }
            m.ribbon(FLAME, false, 2.5f, -t * 0.15f);
        }
        for (int i = 0; i < 3; i++) { float x = back - 1.6f - 2.8f * i; if (x > 2.5f) m.wave(x, 0, 0, 1, 0, 0, R * (1.15f - 0.15f * i), frac(t * 0.13f + i * 0.33f), ORANGE); }
        m.sprite(SPARK, true, nose, 0, 0, 0.9f * p * die, spin, PALE);
        m.halo(head, 0, 0, 0.5f, 2.2f * p * die, alpha(ORANGE, 0.45f));
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float f = frac(t * 0.14f + rnd(i, 8)), a = i * 2.4f + f * 4; m.streak(SPARK, true, head - 4 * f, cos(a) * R * (1 + f), sin(a) * R * (1 + f), -0.6f, 0, 0, 0.07f, alpha(PALE, 1 - f), alpha(RED, 0)); }
    }

    /** Where the drill ends: the screw flies apart into a great pinwheel of fire. */
    private static void unwind(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), out = ease(t / 8), die = 1 - smooth((t - 0.5f * dur) / (0.5f * dur)), r = 3.0f * p;
        m.facing(0, 0, 0, G);
        for (int b = 0; b < 5; b++) {
            int n = m.some(12, 7); float base = b * TAU / 5 + t * 0.36f;
            for (int i = 0; i <= n; i++) {
                float f = i / (float) n, a = base - f * 2.5f, q = 0.15f + r * out * f, w = r * 0.20f * sin(PI * clamp(f * 0.8f + 0.12f)) * die, c = cos(a), s = sin(a), x = G[3] * c + G[6] * s, y = G[4] * c + G[7] * s, z = G[5] * c + G[8] * s;
                float tx = -G[3] * s + G[6] * c, ty = -G[4] * s + G[7] * c, tz = -G[5] * s + G[8] * c;
                m.node(x * q - tx * w, y * q - ty * w, z * q - tz * w, 0.2f, f, blend(PALE, DEEP, f * 1.3f));
                m.node(x * q + tx * w, y * q + ty * w, z * q + tz * w, 0.8f, f, blend(GOLD, DEEP, f * 1.1f));
            }
            m.net(MOON, false, 2);
            float a = base - 2.5f, q = r * out, c = cos(a), s = sin(a), tx = -G[3] * s + G[6] * c, ty = -G[4] * s + G[7] * c, tz = -G[5] * s + G[8] * c;
            flame(m, (G[3] * c + G[6] * s) * q, (G[4] * c + G[7] * s) * q, (G[5] * c + G[8] * s) * q, -tx, -ty, -tz, r * 0.65f * die, r * 0.34f * die, b, t);
        }
        FlowSoft.lump(m, G[0] * 0.3f, G[1] * 0.3f, G[2] * 0.3f, r * 0.24f * die * ease(t / 3), 0.9f - 0.4f * e, ASH, 2, t);
        m.halo(0, 0, 0, 0.8f, r * (1 - clamp(t / 10)), alpha(GOLD, 0.8f));
        m.wave(0, 0, 0, 1, 0, 0, r * 1.3f, clamp(t / 10), ORANGE);
        sparks(m, 0, 0, 0, r * 1.4f, e, 22, 9, PALE, RED);
    }

    // ------------------------------------------------------------------ Wild Bursting Flame: three walls of flame break out of the caster, one after another, each farther
    private static void wild(MagicMesh m, float t, float dur, float r) {
        float die = 1 - smooth((t - dur + 9) / 9);
        for (int w = 0; w < 3; w++) {
            float age = t - w * 6; if (age < 0) continue;
            float reach = r * (0.55f + 0.225f * w), out = ease(age / 8), q = mix(1.3f, reach, out), live = (1 - smooth((age - 9) / 8)) * die;
            if (w == 2) live = die;
            if (live < 0.04f) continue;
            int n = m.some(11 + w * 3, 8);
            for (int i = 0; i < n; i++) {
                float a = i * TAU / n + w * 0.29f, c = cos(a), s = sin(a), h = (i % 2 == 0 ? 2.4f : 1.6f) * (0.25f + 0.75f * out) * (1 + 0.18f * w) * live, qq = q * (i % 2 == 0 ? 1 : 0.9f);
                flame(m, c * qq, 0, s * qq, c * 0.85f * (1.1f - 0.5f * out), 1, s * 0.85f * (1.1f - 0.5f * out), h, h * 0.62f, i + w * 13, t);
            }
            m.wave(0, 0.08f + 0.02f * w, 0, 0, 1, 0, reach * 1.12f, clamp(age / 10), w == 1 ? ORANGE : GOLD);
            int c = m.some(30, 16);
            for (int i = 0; i <= c; i++) { float a = i * TAU / c; m.point(cos(a) * q * 0.9f, 0.1f, sin(a) * q * 0.9f, 0.32f * live, i % 2 == 0 ? RED : ORANGE); }
            m.ribbon(FLAME, false, 8, t * 0.1f);
        }
        m.sign(PAINT_SPLASH, false, 0, 0.03f, 0, 0, 1, 0, r * 0.55f * ease(t / 6), 0.4f, alpha(CHAR, 0.85f * die));
        m.sign(CRACK, true, 0, 0.06f, 0, 0, 1, 0, r * 0.75f * ease(t / 5), 1.1f, alpha(ORANGE, die));
        embers(m, 0, 0.2f, 0, r, 3.5f, 30, t, die);
        for (int i = 0, n = m.some(8, 4); i < n; i++) { float f = clamp((t - 14) / (dur - 14)), a = i * 2.4f; if (f > 0) smoke(m, cos(a) * r * (0.7f + 0.3f * f), 0.7f + 1.2f * f, sin(a) * r * (0.7f + 0.3f * f), 0.6f + 0.8f * f, i, 1 - f); }
    }

    // ------------------------------------------------------------------ Ignis Columna: one tower of fire, a gold heart, bands of red wound up it, stones carried into the sky
    private static void columna(MagicMesh m, float t, float dur, float r) {
        float up = back((t - 1) / 8), die = smooth((t - dur + 9) / 9), high = 10.5f * clamp(up * 1.0f) * (1 + 0.04f * sin(t * 0.7f)), R = r * 0.66f * (1 - 0.75f * die) * ease(t / 4), spin = t * 0.34f;
        m.sign(PAINT_SPLASH, false, 0, 0.02f, 0, 0, 1, 0, r * 1.35f * ease(t / 4), 1, alpha(CHAR, 0.9f * (1 - die)));
        m.sign(CRACK, true, 0, 0.06f, 0, 0, 1, 0, r * 1.6f * ease(t / 3), t * 0.02f, alpha(GOLD, 1 - die));
        if (t > 1) {
            column(m, 0, 0.05f, 0, R * 0.74f, R * 0.60f, high, 2.2f, t * 1.3f, 11, 9, WHITE, 1);
            for (int i = 0; i < 4; i++) band(m, 0, 0.1f, 0, R * (1.02f + 0.06f * i), high * (0.96f - 0.05f * i), spin * (1 + 0.08f * i) + i * TAU / 4, 1.15f, 0.62f * (1 - 0.6f * die), t + i * 3, i % 2 == 0 ? 0xFFFF8060 : 0xFFFFC0A0, WHITE);
            for (int i = 0, n = m.some(9, 6); i < n; i++) { float a = i * TAU / n + 0.3f, c = cos(a), s = sin(a), h = (i % 2 == 0 ? 3.0f : 2.1f) * ease((t - 1) / 5) * (1 - die); flame(m, c * R * 0.95f, 0, s * R * 0.95f, c * 0.55f, 1, s * 0.55f, h, h * 0.62f, i, t); }
            for (int i = 0, n = m.some(12, 7); i < n; i++) { float f = frac(t * 0.035f + rnd(i, 4)), a = i * 2.4f + t * 0.09f; flame(m, cos(a) * R * 0.8f, high * f, sin(a) * R * 0.8f, cos(a) * 0.7f, 1, sin(a) * 0.7f, 2.4f * sin(PI * f) * (1 - die), 1.1f * sin(PI * f), i, t); }
            for (int i = 0, n = m.some(8, 5); i < n; i++) { float a = i * TAU / n + spin * 0.3f; flame(m, cos(a) * R * 0.45f, high * 0.93f, sin(a) * R * 0.45f, cos(a) * 1.3f, 0.8f, sin(a) * 1.3f, 2.8f * clamp(up) * (1 - die), 1.5f * clamp(up) * (1 - die), i + 20, t); }
            fire(m, 0, high * 0.9f, 0, 3.2f * clamp(up) * (1 - die), 2.0f * (1 - die), 7, t);
            for (int i = 0, n = m.some(14, 7); i < n; i++) { float f = frac(t * 0.030f + rnd(i, 9)), a = i * 2.4f + t * 0.16f, q = r * (0.85f + 0.30f * rnd(i, 10)); rock(m, cos(a) * q, f * 8.5f, sin(a) * q, (0.16f + 0.14f * rnd(i, 11)) * sin(PI * clamp(f * 1.15f)) * (1 - die) * clamp(t / 6), t * 0.2f + i, 0xFF1C0806, 0xFF8A2A10); }
        }
        m.wave(0, 0.15f, 0, 0, 1, 0, r * 2.4f, clamp((t - 1) / 11), GOLD);
        for (int k = 0; k < 3; k++) { float f = frac((t + k * 6) / 18f); m.wave(0, high * f, 0, 0, 1, 0, R * 2.1f, f, alpha(ORANGE, 1 - die)); }
        m.halo(0, high * 0.45f, 0, 2.5f, 6, alpha(ORANGE, 0.28f * (1 - die)));
        embers(m, 0, 0.3f, 0, r * 1.5f, 11, 34, t, 1 - die);
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float f = frac(t * 0.028f + rnd(i, 15)), a = i * 2.4f; smoke(m, cos(a) * (R + 1.2f * f), high * (0.55f + 0.6f * f), sin(a) * (R + 1.2f * f), 0.5f + 0.9f * f, a, sin(PI * f) * clamp(t / 12)); }
    }

    // ------------------------------------------------------------------ Calidos Brachium: two burning arms as long as a house swing in from the shoulders and meet
    private static void brachium(MagicMesh m, float t, float dur, float len, float p) {
        float wind = smooth(t / 3), swing = smooth((t - 3) / 3.4f), die = smooth((t - 0.6f * dur) / (0.4f * dur)), size = 0.095f * p * (0.6f + 0.4f * wind), reach = Math.max(5, len - 1);
        float hit = swing * swing;
        for (int s = -1; s <= 1; s += 2) {
            float z = s * mix(2.9f + 0.7f * wind, 1.05f, hit), x = mix(1.9f - 0.8f * wind, reach - 1.6f, hit) + die * 0.5f, y = -0.35f + 0.9f * wind * (1 - hit), yaw = PI / 2 + s * (0.05f + 0.42f * swing);
            float dx = sin(yaw), dz = cos(yaw);
            PaintFigure.rest(); PaintFigure.bend(0, 0, 0, s * 0.3f * (1 - hit)); PaintFigure.bend(1, -0.15f * (1 - hit), 0, 0);
            ARM.draw(m, x, y, z, size, yaw, 0, -99, 99, 0.1f, ink(1 - die));
            for (int i = 0, n = m.some(4, 3); i < n; i++) flame(m, x - dx * (12 + i * 3.4f) * size, y + (4.5f - i) * size, z - dz * (12 + i * 3.4f) * size + s * (i - 1.5f) * 2.6f * size, -dx, 0.55f - 0.1f * i, -dz + s * 0.3f, (19 + 5 * (i % 2)) * size * wind * (1 - die), 9 * size * (1 - die), i + s * 3, t);
            flame(m, x - dx * 21 * size, y, z - dz * 21 * size, -dx, 0.1f, -dz + s * 0.35f, 26 * size * (1 - die), 14 * size * (1 - die), s + 8, t);
            // the path the fist has taken
            if (swing > 0.1f && t < 13) {
                for (int i = 0; i <= 10; i++) { float f = i / 10f, h = hit * f, zz = s * mix(3.6f, 1.05f, h), xx = mix(1.1f, reach - 1.6f, h); m.point(xx, -0.35f + 0.9f * (1 - h), zz, 0.55f * p * f * (1 - smooth((t - 7) / 6)), alpha(blend(DEEP, ORANGE, f), f)); }
                m.ribbon(FLAME, false, 1.5f, -t * 0.2f);
            }
        }
        float since = t - 6.2f;
        if (since < 0) return;
        float e = clamp(since / (dur - 6.2f)), hx = reach - 0.2f, out = ease(since / 6), live = 1 - smooth((since - 5) / 7);
        for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = i * TAU / n + 0.2f; flame(m, hx, -0.3f, 0, 0.55f, sin(a), cos(a), (2.2f + (i % 2)) * p * out * live, 1.5f * p * live, i, t); }
        m.wave(hx, -0.3f, 0, 1, 0, 0, 3.4f * p, clamp(since / 8), GOLD);
        m.wave(hx, -1.35f, 0, 0, 1, 0, 4.5f * p, clamp(since / 11), ORANGE);
        m.sign(CRACK, true, hx - 1, -1.43f, 0, 0, 1, 0, 3.2f * p * out, 0.6f, alpha(ORANGE, 1 - e));
        m.sprite(SPARK, true, hx, -0.3f, 0, 3.0f * p * (1 - clamp(since / 7)), 0.5f, PALE);
        m.halo(hx, -0.3f, 0, 0.6f, 3.2f * p * (1 - clamp(since / 9)), alpha(GOLD, 0.8f));
        sparks(m, hx, -0.3f, 0, 4 * p, e, 24, 3, PALE, RED);
    }

    /** What a fist of Calidos Brachium does to the one it lands on: a hard star, a crack and thrown stones. */
    private static void punch(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), r = 2.6f * p, k = back(t / 3), die = 1 - smooth((t - 0.45f * dur) / (0.55f * dur));
        m.facing(0, 0, 0, G);
        for (int i = 0; i < 9; i++) {
            float a = i * TAU / 9 + 0.3f, c = cos(a), s = sin(a), x = G[3] * c + G[6] * s, y = G[4] * c + G[7] * s, z = G[5] * c + G[8] * s, l = r * (i % 3 == 0 ? 1.15f : 0.75f) * k, q = r * 0.3f * ease(t / 5);
            point3(m, x * q, y * q, z * q, x * l, y * l, z * l, r * 0.17f * die, 0.2f, 0.25f, 0.6f, 4, 0, DEEP, ORANGE, die);
            point3(m, x * q + G[0] * 0.15f, y * q + G[1] * 0.15f, z * q + G[2] * 0.15f, x * l * 0.6f, y * l * 0.6f, z * l * 0.6f, r * 0.09f * die, 0.2f, 0.25f, 0.6f, 4, 0, GOLD, PALE, die);
        }
        FlowSoft.lump(m, G[0] * 0.25f, G[1] * 0.25f, G[2] * 0.25f, r * 0.36f * k * (1 - clamp(t / 10)), 0.95f, ASH, 1, t);
        for (int i = 0, n = m.some(5, 3); i < n; i++) { float a = i * TAU / n; fire(m, cos(a) * r * 0.45f, -0.95f, sin(a) * r * 0.45f, r * 0.8f * die * ease(t / 4), r * 0.5f, i, t); }
        m.wave(0, -0.9f, 0, 0, 1, 0, r * 1.4f, clamp(t / 10), GOLD);
        m.halo(0, 0, 0, 0.7f, r * (1 - clamp(t / 8)), alpha(GOLD, 0.85f));
        for (int i = 0, n = m.some(8, 4); i < n; i++) { float a = i * 2.4f, q = r * 1.1f * ease(e); rock(m, cos(a) * q, -0.8f + 3.2f * e * (1 - e) * (0.6f + rnd(i, 2)), sin(a) * q, 0.14f * (1 - e * e), t * 0.4f + i, 0xFF1C0806, 0xFF6A2410); }
        sparks(m, 0, 0, 0, r * 1.2f, e, 16, 4, PALE, RED);
    }

    // ------------------------------------------------------------------ Crimson Lion King: the crowned lion, two and a half times as large, ploughs a road of fire
    private static void lionKing(MagicMesh m, float t, float dur, float len, float p) {
        float run = Math.min(26, dur * 0.65f), f = clamp(t / run), along = 1 - (1 - f) * (1 - f) * (1 - f), from = 6.5f, x = mix(from, Math.max(from, len - 3), along), u = 0.165f * (p / 1.2f) * mix(0.4f, 1, smooth(t / 6));
        float still = smooth((t - run + 4) / 5), roar = smooth((t - run + 1) / 4), gone = smooth((t - dur + 7) / 7), ground = -1.5f;
        lion(m, KING, x, ground, 0, u * (1 - 0.1f * gone), t * 0.82f, 1 - still, roar, 1 - gone);
        for (int s = -1; s <= 1; s += 2) for (int i = 0, n = m.some(10, 5); i < n; i++) {      // walls of fire on both sides of his road
            float q = mix(3.5f, x - 2, i / (n - 1f)); if (q > x - 1.5f) continue;
            float on = smooth(t / 4) * (1 - gone) * clamp((x - q) * 0.4f);
            flame(m, q, ground, s * (2.6f + 0.25f * sin(i * 2.1f)) * p / 1.2f, -0.3f, 1, s * 0.18f, (2.6f + 1.2f * (i % 2)) * on, 2.1f * on, i + s * 7, t);
        }
        for (int s = -1; s <= 1; s += 2) { for (int i = 0; i <= 10; i++) { float g = i / 10f; m.point(mix(3, x - 1.5f, g), ground + 0.06f, s * 2.6f * p / 1.2f, 0.7f * sin(PI * clamp(g * 0.9f + 0.05f)) * (1 - gone), alpha(blend(DEEP, ORANGE, g), 1)); } m.ribbon(FLAME, false, 4, -t * 0.12f); }
        m.halo(x + 2 * u * 10, ground + 26 * u, 0, 2.5f, 26 * u, alpha(RED, 0.32f * (1 - gone)));
        m.sprite(SPARK, true, x + 19 * u, ground + 33.5f * u, 0, 7 * u * (0.7f + 0.3f * sin(t * 0.8f)) * (1 - gone), 0, alpha(PALE, 0.8f));
        embers(m, x - 4, ground, 0, 4, 6, 30, t, 1 - gone);
        for (int i = 0, n = m.some(6, 3); i < n; i++) { float q = x - 4 - i * 2.6f; if (q > 4) smoke(m, q, ground + 2.5f + sin(i * 2) * 0.5f, sin(i * 3.1f) * 2.4f, 1.0f + 0.18f * i, i, 0.8f * (1 - gone)); }
        if (roar > 0.05f) for (int k = 0; k < 3; k++) { float e = clamp((t - run - k * 2.5f) / 9); if (e > 0 && e < 1) m.wave(x + 27 * u + e * 3, ground + 19 * u, 0, 1, -0.1f, 0, 2.2f + 1.0f * k + 3 * e, e, k == 1 ? GOLD : RED); }
    }

    /** Where the King stops: a crown of fire as high as a tower. */
    private static void crownBurst(MagicMesh m, float t, float dur, float p) {
        float r = 1.7f * p, e = clamp(t / dur), up = back(t / 7), die = smooth((t - 0.55f * dur) / (0.45f * dur)), q = r * (0.35f + 0.75f * ease(t / 10)), low = -0.95f;
        int n = m.some(14, 10);
        for (int i = 0; i < n; i++) {      // the points of the crown: tall and short in turn
            float a = i * TAU / n, c = cos(a), s = sin(a), h = r * (i % 2 == 0 ? 2.1f : 1.25f) * up * (1 - die);
            flame(m, c * q, low, s * q, c * (0.18f + 0.6f * die), 1, s * (0.18f + 0.6f * die), h, r * 0.72f * (1 - die), i, t);
            if (i % 2 == 0 && t > 4) m.sprite(SPARK, true, c * (q + h * 0.18f), low + h * 0.99f, s * (q + h * 0.18f), r * 0.28f * (1 - die), i, PALE);
        }
        column(m, 0, low, 0, q * 1.02f, q * 1.12f, r * 0.55f * up * (1 - die), 0.8f, t, 16, 3, WHITE, 1 - die);
        column(m, 0, low, 0, r * 0.34f * (1 - die), r * 0.22f * (1 - die), r * 2.6f * up, 2, t * 1.4f, 10, 6, WHITE, 1 - die);
        for (int i = 0, k = m.some(7, 5); i < k; i++) { float a = i * TAU / k + t * 0.03f; flame(m, cos(a) * r * 0.2f, low + r * 2.4f * up, sin(a) * r * 0.2f, cos(a) * 0.9f, 0.9f, sin(a) * 0.9f, r * 1.1f * ease(t / 6) * (1 - die), r * 0.55f * (1 - die), i + 30, t); }
        fire(m, 0, low + r * 2.4f * up, 0, r * 1.6f * ease(t / 6) * (1 - die), r * 0.9f * (1 - die), 12, t);
        m.halo(0, low + r, 0, 1.5f, r * 2.2f * (1 - clamp(t / 12)), alpha(GOLD, 0.85f));
        m.wave(0, low + 0.1f, 0, 0, 1, 0, r * 2.1f, clamp(t / 12), GOLD);
        m.wave(0, low + 0.2f, 0, 0, 1, 0, r * 1.7f, clamp((t - 4) / 12), RED);
        sparks(m, 0, low + r, 0, r * 2, e, 34, 12, PALE, RED);
        for (int i = 0, k = m.some(12, 6); i < k; i++) { float a = i * 2.4f, f = clamp((t - 8) / (dur - 8)); if (f > 0) smoke(m, cos(a) * r * (0.6f + f), low + r * (0.8f + 1.8f * rnd(i, 1)) + f, sin(a) * r * (0.6f + f), r * (0.2f + 0.3f * f), i, 1 - f); }
    }

    /** The ground he leaves burning: black earth split with light, a rim of fire and pools of it. */
    private static void kingGround(MagicMesh m, float t, float dur, float r) {
        float in = ease(t / 6), die = smooth((t - dur + 10) / 10), on = in * (1 - die);
        m.sign(PAINT_SPLASH, false, 0, 0.02f, 0, 0, 1, 0, r * 1.15f * in, 0.7f, alpha(CHAR, 0.95f * (1 - die)));
        m.sign(PAINT_SPLASH, false, 0, 0.04f, 0, 0, 1, 0, r * 0.62f * in, 2.3f, alpha(DEEP, 1 - die));
        m.sign(CRACK, true, 0, 0.07f, 0, 0, 1, 0, r * 1.2f * in, 0, alpha(GOLD, (1 - die) * (0.75f + 0.25f * sin(t * 0.5f))));
        m.sign(CRACK, true, 0, 0.08f, 0, 0, 1, 0, r * 0.8f * in, 2.1f, alpha(ORANGE, 1 - die));
        for (int i = 0, n = m.some(16, 10); i < n; i++) { float a = i * TAU / n, c = cos(a), s = sin(a); flame(m, c * r, 0, s * r, -c * 0.2f, 1, -s * 0.2f, (i % 2 == 0 ? 2.1f : 1.3f) * on * (0.85f + 0.15f * sin(t * 0.4f + i * 2)), 1.25f * on, i, t); }
        for (int i = 0, n = m.some(9, 5); i < n; i++) { float a = i * 2.4f, q = r * (0.2f + 0.55f * rnd(i, 3)); fire(m, cos(a) * q, 0, sin(a) * q, (0.6f + 0.9f * rnd(i, 4)) * on * (0.75f + 0.25f * sin(t * 0.5f + i)), 0.85f * on, i + 3, t); }
        m.wave(0, 0.1f, 0, 0, 1, 0, r * 1.4f, clamp(t / 12), GOLD);
        embers(m, 0, 0.1f, 0, r, 3.5f, 26, t, 1 - die);
        for (int i = 0, n = m.some(7, 3); i < n; i++) { float f = frac(t * 0.025f + rnd(i, 6)), a = i * 2.4f; smoke(m, cos(a) * r * 0.7f, 0.8f + 2.6f * f, sin(a) * r * 0.7f, 0.5f + 0.8f * f, a, sin(PI * f) * on); }
    }

    // ------------------------------------------------------------------ Phoenix Flare: a great bird of fire beats its wings along the line, shedding feathers; a gold sun where it ends
    private static void phoenix(MagicMesh m, float t, float dur, float len, float p) {
        float x = Math.min(len, 3.0f + 1.1f * t), in = back(t / 5), gone = smooth((t - dur + 3) / 3), u = 0.096f * p * (0.3f + 0.7f * in), y = 0.45f + 0.2f * sin(t * 0.55f), flap = sin(t * 0.72f), late = sin(t * 0.72f - 1.1f);
        PaintFigure.rest();
        PaintFigure.bend(1, 0.10f - 0.08f * flap, 0, 0);
        PaintFigure.bend(2, -0.22f, -0.10f, 0.50f * flap + 0.34f); PaintFigure.bend(3, -0.10f, -0.12f, 0.50f * late + 0.10f);
        PaintFigure.bend(4, -0.22f, 0.10f, -0.50f * flap - 0.34f); PaintFigure.bend(5, -0.10f, 0.12f, -0.50f * late - 0.10f);
        PaintFigure.bend(6, 0.10f * flap, 0, 0); PaintFigure.bend(7, 0.16f * late, 0, 0);
        PHOENIX.draw(m, x, y - 0.25f * flap, 0, u, PI / 2, -0.22f, -99, 99, 0.1f, ink(1 - gone));
        for (int s = -1; s <= 1; s += 2) {
            for (int i = 0; i < 4; i++) { float wz = s * (8 + i * 6.3f) * u, wy = y + (flap * 0.5f + 0.34f) * (6 + i * 6.3f) * u + (late - flap) * i * 2 * u; flame(m, x - (7 + i * 1.5f) * u, wy, wz, -1, 0.15f, s * 0.12f, (20 + i * 4) * u * in * (1 - gone), 11 * u * in, i + s * 5, t); }
        }
        for (int i = -1; i <= 1; i++) flame(m, x - 24 * u, y - 1.5f * u, i * 6 * u, -1, 0.05f * i, i * 0.30f, Math.min(x - 1.5f, 34 * u) * (1 - gone), 11 * u * in, i + 2, t);
        flame(m, x + 6 * u, y + 11 * u, 0, -1, 0.55f, 0, 16 * u * in * (1 - gone), 7 * u, 9, t);
        for (int i = 0, n = m.some(16, 8); i < n; i++) { float f = frac(t * 0.07f + rnd(i, 21)), q = x - 1 - 6 * f; if (q < 2) continue; m.streak(LEAF, false, q, y - 1.8f * f * f + (rnd(i, 22) - 0.3f) * 1.5f, (rnd(i, 23) - 0.5f) * 4.5f * p, 0.34f, 0.12f * sin(i + t * 0.4f), 0.14f * cos(i), 0.11f, alpha(i % 2 == 0 ? GOLD : ORANGE, 1 - f), alpha(PALE, 1 - f)); }
        m.halo(x, y, 0, 1.5f, 34 * u, alpha(ORANGE, 0.33f * (1 - gone)));
        // warmth left round the caster: the flare heals
        float heal = 1 - smooth((t - 7) / 7);
        if (heal > 0) { m.wave(0, -1.42f, 0, 0, 1, 0, 3.2f, clamp(t / 13), GOLD); for (int i = 0, n = m.some(12, 6); i < n; i++) { float a = i * TAU / n, f = clamp(t / 12); m.sprite(SPARK, true, cos(a) * 2.4f, -1.3f + 2.2f * f * (0.5f + rnd(i, 1)), sin(a) * 2.4f, 0.16f * heal, i, PALE); } }
    }

    /** A sun opening where the phoenix ends: long and short rays round a gold disc, feathers coming down. */
    private static void sunburst(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), k = back(t / 6), die = smooth((t - 0.55f * dur) / (0.45f * dur)), r = 2.4f * p;
        m.facing(0, 0, 0, G);
        for (int i = 0; i < 16; i++) {
            float a = i * TAU / 16 + t * 0.035f, c = cos(a), s = sin(a), x = G[3] * c + G[6] * s, y = G[4] * c + G[7] * s, z = G[5] * c + G[8] * s, in = r * 0.42f * k, l = r * (i % 2 == 0 ? 1.15f : 0.6f) * k * (1 - 0.3f * die);
            if (i % 2 == 0) flame(m, x * in, y * in, z * in, x, y, z, l * (1 - die), r * 0.30f * (1 - die), i, t);
            else point3(m, x * in, y * in, z * in, x * l, y * l, z * l, r * 0.09f * (1 - die), 0.2f, 0.2f, 0.5f, 4, 0, ORANGE, PALE, 1);
        }
        float q = r * 0.40f * k * (1 - die);
        for (int ring = 0; ring <= 2; ring++) for (int i = 0; i <= 14; i++) { float a = i * TAU / 14, c = cos(a), s = sin(a), w = q * ring / 2f, push = 0.1f + 0.05f * (2 - ring); m.node((G[3] * c + G[6] * s) * w + G[0] * push, (G[4] * c + G[7] * s) * w + G[1] * push, (G[5] * c + G[8] * s) * w + G[2] * push, 0.5f, 0.5f, ring == 0 ? WHITE : ring == 1 ? PALE : ORANGE); }
        m.net(MOON, false, 15);
        m.halo(0, 0, 0, 0.8f, r * 1.7f * (1 - clamp(t / 14)), alpha(GOLD, 0.85f));
        m.wave(0, 0, 0, G[0], G[1], G[2], r * 1.7f, clamp((t - 2) / 12), GOLD);
        m.wave(0, -0.9f, 0, 0, 1, 0, r * 2, clamp(t / 13), ORANGE);
        sparks(m, 0, 0, 0, r * 1.6f, e, 24, 14, PALE, ORANGE);
        for (int i = 0, n = m.some(16, 8); i < n; i++) { float a = i * 2.4f, f = clamp((t - 4) / (dur - 4)), w = r * (0.5f + 0.9f * rnd(i, 2)) * ease(e); if (f > 0) m.streak(LEAF, false, cos(a) * w + 0.3f * sin(t * 0.4f + i), 1.6f * rnd(i, 3) - 1.9f * f + 0.4f, sin(a) * w, 0.3f * cos(t * 0.3f + i), 0.14f, 0.3f * sin(t * 0.3f + i), 0.12f, alpha(GOLD, 1 - f * f), alpha(i % 2 == 0 ? PALE : ORANGE, 1 - f * f)); }
    }

    // ------------------------------------------------------------------ Shining Flame Cross: a row of small blasts runs out four ways and leaves a shining cross
    private static void pop(MagicMesh m, float x, float z, float age, float size, int seed, float t) {
        if (age < 0 || age > 13) return;
        float k = back(age / 3), die = 1 - smooth((age - 5) / 8), h = size * k * die;
        if (h < 0.05f) return;
        for (int i = 0; i < 4; i++) { float a = i * PI / 2 + PI / 4; flame(m, x, 0.15f, z, cos(a) * 0.75f, 1, sin(a) * 0.75f, h * 1.35f, h * 0.85f, seed + i, t); }
        FlowSoft.lump(m, x, 0.35f, z, size * 0.42f * k * (1 - smooth((age - 3) / 7)), 0.96f - age * 0.04f, ASH, seed, t);
        m.sprite(SPARK, true, x, 0.6f, z, size * 1.2f * (1 - clamp(age / 8)), 0, PALE);
    }

    private static void cross(MagicMesh m, float t, float dur, float r) {
        float die = smooth((t - 0.65f * dur) / (0.35f * dur)), step = r / 3;
        pop(m, 0, 0, t, 1.5f, 1, t);
        for (int i = 1; i <= 3; i++) for (int s = 0; s < 4; s++) { float q = step * i; pop(m, s == 0 ? q : s == 1 ? -q : 0, s == 2 ? q : s == 3 ? -q : 0, t - i * 1.4f, 1.15f, i * 4 + s, t); }
        for (int i = -5; i <= 5; i++) {      // the arms keep burning: tongue beside tongue along both lines
            if (i == 0) continue;
            float q = i * r / 5.0f, on = clamp((t - Math.abs(i) * 0.9f) / 3) * (1 - die), h = (1.25f - 0.11f * Math.abs(i)) * on * (0.85f + 0.15f * sin(t * 0.7f + i * 2));
            fire(m, q, 0, 0, h, h * 0.95f, i + 9, t); fire(m, 0, 0, q, h, h * 0.95f, i + 23, t);
        }
        for (int arm = 0; arm < 2; arm++) {      // and the line of light under them
            float out = r * 1.12f * ease(t / 6);
            for (int o = 0; o < 2; o++) {
                for (int i = 0; i <= 8; i++) { float f = i / 8f * 2 - 1, q = f * out, w = (o == 0 ? 0.42f : 0.16f) * (1 - 0.6f * f * f) * (1 - die) * (i % 2 == 0 ? 1.3f : 0.75f); int c = o == 0 ? ORANGE : PALE; m.node(arm == 0 ? q : -w, 0.05f + 0.02f * o + 0.005f * arm, arm == 0 ? -w : q, 0.2f, f, c); m.node(arm == 0 ? q : w, 0.05f + 0.02f * o + 0.005f * arm, arm == 0 ? w : q, 0.8f, f, c); }
                m.net(MOON, false, 2);
            }
        }
        // the great shine over the middle, upright and turned to you
        float on = back((t - 3) / 4) * (1 - die);
        if (on > 0.03f) {
            m.facing(0, 2.3f, 0, G);
            for (int i = 0; i < 4; i++) {
                float x = i == 0 ? 0 : i == 1 ? 0 : i == 2 ? G[3] : -G[3], y = i == 0 ? 1 : i == 1 ? -1 : 0, z = i < 2 ? 0 : i == 2 ? G[5] : -G[5], l = (i == 1 ? 2.2f : i == 0 ? 2.6f : 1.9f) * on;
                point3(m, 0, 2.3f, 0, x * l, y * l, z * l, 0.34f * on, 0.3f, 0.12f, 0.45f, 4, 0, ORANGE, GOLD, 1);
                point3(m, G[0] * 0.2f, 2.3f + G[1] * 0.2f, G[2] * 0.2f, x * l * 0.75f, y * l * 0.75f, z * l * 0.75f, 0.15f * on, 0.3f, 0.12f, 0.45f, 4, 0, PALE, WHITE, 1);
            }
            m.sprite(SPARK, true, G[0] * 0.4f, 2.3f, G[2] * 0.4f, 2.4f * on, 0, PALE);
            m.halo(0, 2.3f, 0, 0.6f, 2.6f * on, alpha(GOLD, 0.6f));
        }
        m.wave(0, 0.12f, 0, 0, 1, 0, r * 1.4f, clamp(t / 11), GOLD);
        embers(m, 0, 0.3f, 0, r, 3, 20, t, 1 - die);
    }

    // ------------------------------------------------------------------ Combo Eruption: arms thrown wide, then four fireballs one after another that swell as they fly
    private static void combo(MagicMesh m, float t, float dur, float len, float p) {
        float wide = back(t / 4), arms = 1 - smooth((t - 9) / 6);
        for (int s = -1; s <= 1; s += 2) {      // the arms spread: an arc of fire to each side of the hand
            if (arms < 0.03f) break;
            for (int i = 0; i <= 10; i++) { float f = i / 10f, a = f * 1.35f * wide; m.point(1.9f - 1.1f * (1 - cos(a)), 0.1f + 0.45f * sin(a * 1.3f), s * sin(a) * 2.6f, 0.30f * p * arms * (1 - 0.6f * f), blend(GOLD, RED, f)); }
            m.ribbon(FLAME, false, 1, -t * 0.2f);
            for (int i = 1; i <= 3; i++) { float a = i / 3f * 1.35f * wide; flame(m, 1.9f - 1.1f * (1 - cos(a)), 0.1f + 0.45f * sin(a * 1.3f), s * sin(a) * 2.6f, -0.2f, 1, s * 0.5f, 1.1f * arms, 0.7f * arms, i + s, t); }
        }
        for (int k = 0; k < 4; k++) {
            float age = t - 1 - k * 3; if (age < 0) continue;
            float go = 1.8f + 1.4f * age, x = Math.min(len, go), over = (go - len) / 1.4f; if (over > 1.5f) continue;
            float z = (k - 1.5f) * 0.14f * (x - 1.2f), y = (k % 2 == 0 ? 0.25f : -0.15f) * sin(PI * clamp(x / len)), f = clamp(x / len), r = (0.30f + 0.66f * f * f) * p * ease(age / 2) * (1 + 0.10f * sin(t * 2.2f + k)) * (over > 0 ? 1 - over / 1.5f : 1);
            comet(m, x, y, z, 1, 0, (k - 1.5f) * 0.14f, r, Math.min(x - 1, 2.2f + r * 2.4f), k * 2.3f, t);
            if (age < 4) m.wave(1.9f, 0, (k - 1.5f) * 0.1f, 1, 0, (k - 1.5f) * 0.14f, 1.1f * p, age / 4, k % 2 == 0 ? GOLD : ORANGE);
        }
    }

    /** One of the four lands: it swells, then goes up like a small volcano. */
    private static void erupt(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), r = 3.2f * p, swell = back(t / 4), pop = smooth((t - 3) / 3), die = smooth((t - 0.55f * dur) / (0.45f * dur));
        FlowSoft.lump(m, 0, -0.2f, 0, r * 0.45f * swell * (1 - pop * 0.9f), 0.72f + 0.25f * clamp(t / 4), ASH, 4, t * 2);
        for (int i = 0, n = m.some(6, 4); i < n; i++) { float a = i * TAU / n; flame(m, cos(a) * r * 0.22f, -0.9f, sin(a) * r * 0.22f, cos(a) * 0.30f, 1, sin(a) * 0.30f, r * (1.0f + 0.35f * (i % 2)) * pop * (1 - die), r * 0.55f * (1 - die), i, t); }
        fire(m, 0, -0.9f, 0, r * 1.75f * pop * (1 - die), r * 0.75f * (1 - die), 8, t);
        for (int i = 0, n = m.some(8, 5); i < n; i++) {
            float f = clamp((t - 3) / (dur - 3)), a = i * 2.4f, q = r * (0.35f + 0.65f * rnd(i, 1)) * f, y = -0.5f + 6.0f * f * (1 - f * 0.85f) * (0.55f + 0.5f * rnd(i, 2));
            if (f > 0) FlowSoft.lump(m, cos(a) * q, y, sin(a) * q, r * 0.11f * (1 - f * f), 0.85f - 0.4f * f, ASH, i, t);
        }
        for (int i = 0, n = m.some(5, 3); i < n; i++) { float f = clamp((t - 4) / (dur - 4)); if (f > 0) smoke(m, 0.35f * sin(i * 2.4f) * r * f, -0.2f + r * (0.5f + 0.25f * i) * ease(f), 0.35f * cos(i * 2.4f) * r * f, r * (0.18f + 0.22f * f), i * 1.7f, 1 - f); }
        m.wave(0, -0.9f, 0, 0, 1, 0, r, clamp(t / 9), GOLD);
        m.halo(0, 0, 0, 0.6f, r * (1 - clamp((t - 2) / 8)) * swell, alpha(ORANGE, 0.8f));
        sparks(m, 0, 0.2f, 0, r * 1.1f, clamp((t - 3) / (dur - 3)), 16, 6, PALE, RED);
    }

    // ------------------------------------------------------------------ Leo Palma: a lion's paw of fire flies out and closes over the foe like a cage
    private static void pawCurl(float shut, float squeeze) {
        PaintFigure.rest();
        for (int i = 0; i < 4; i++) { float fan = (i - 1.5f) * (0.30f - 0.18f * shut); PaintFigure.bend(2 + 2 * i, -0.30f + 1.05f * shut + 0.14f * squeeze, fan, 0); PaintFigure.bend(3 + 2 * i, -0.15f + 1.25f * shut + 0.12f * squeeze, 0, 0); }
        PaintFigure.bend(10, 0.30f - 1.05f * shut - 0.14f * squeeze, 0, 0); PaintFigure.bend(11, 0.15f - 1.25f * shut - 0.12f * squeeze, 0, 0);
    }

    private static void pawThrow(MagicMesh m, float t, float dur, float len, float p) {
        float f = clamp(t / (dur * 0.75f)), go = f * f * (3 - 2 * f), x = mix(2.6f, len + 0.4f, go), z = 1.6f * (1 - go), y = 0.3f + 1.3f * sin(PI * go * 0.5f), gone = smooth((t - dur + 2) / 2), u = 0.11f * p * mix(0.45f, 1, go);
        if (gone >= 1) return;
        pawCurl(0.05f, 0);
        PAW.draw(m, x, y, z, u, PI / 2, -1.45f, -99, 99, 0.1f, ink(1 - gone));
        for (int i = 0; i < 5; i++) { float a = i * TAU / 5; flame(m, x - 0.6f, y + cos(a) * 6 * u, z + sin(a) * 7 * u, -1, 0.3f * cos(a), 0.3f * sin(a), Math.min(x - 1.2f, 3.5f) * (1 - gone), 10 * u, i, t); }
        for (int i = 0; i <= 12; i++) { float g = i / 12f * go, qx = mix(1.8f, len - 0.2f, g); m.point(qx, 0.3f + 1.3f * sin(PI * g * 0.5f) - 0.5f, 1.6f * (1 - g), 0.55f * p * i / 12f * (1 - gone), alpha(blend(DEEP, GOLD, i / 12f), i / 12f)); }
        m.ribbon(FLAME, false, 1.5f, -t * 0.2f);
        m.halo(x, y, z, 0.8f, 18 * u, alpha(ORANGE, 0.45f));
    }

    private static void pawGrip(MagicMesh m, float t, float dur, float r) {
        float rise = back(t / 4), shut = back((t - 2) / 5), die = smooth((t - dur + 7) / 7), u = 0.108f * r;
        float squeeze = 0; for (int k = 0; k < 3; k++) { float d = t - 7 - k * 20 + (k == 0 ? 0 : 7); squeeze += d >= 0 && d < 8 ? sin(PI * d / 8) : 0; }
        float y = 2.25f * r * mix(0.3f, 1, clamp(rise)) + 0.04f * sin(t * 0.5f) - 0.5f * die, x = r * (1.25f - 0.22f * squeeze + 0.9f * die);
        pawCurl(clamp(shut) * 0.62f * (1 - die), squeeze);
        PAW.draw(m, x, y, 0, u * (0.7f + 0.3f * rise) * (1 + 0.04f * squeeze), -PI / 2, -PI / 2, 0.03f - y, 99, 0.1f, ink(1 - die));
        // the mane of the wrist burns behind it
        for (int i = 0, n = m.some(7, 5); i < n; i++) { float a = (i / (n - 1f) - 0.5f) * 2.6f; flame(m, x + 8 * u, y + cos(a) * 9 * u, sin(a) * 11 * u, 0.35f, cos(a), sin(a), (1.7f + 0.5f * (i % 2) + 0.5f * squeeze) * r * (1 - die) * clamp(rise), 0.95f * r * (1 - die), i, t); }
        // two bands of fire bind the legs
        for (int k = 0; k < 2; k++) {
            float on = clamp((t - 4 - k * 2) / 4) * (1 - die);
            if (on < 0.03f) continue;
            float yy = 0.3f + 0.45f * k, q = r * (1.0f - 0.3f * on - 0.10f * squeeze), turn = t * (k == 0 ? 0.3f : -0.25f);
            int n = m.some(16, 9);
            for (int i = 0; i <= n; i++) { float a = i * TAU / n + turn; m.node(cos(a) * q, yy - 0.09f * on + 0.08f * sin(a * 2 + t * 0.3f), sin(a) * q, 0.2f, i / 4f, RED); m.node(cos(a) * q * 1.04f, yy + 0.09f * on + 0.08f * sin(a * 2 + t * 0.3f), sin(a) * q * 1.04f, 0.8f, i / 4f, GOLD); }
            m.net(MOON, false, 2);
        }
        for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = i * TAU / n; fire(m, cos(a) * r * 1.6f, 0, sin(a) * r * 1.6f, (0.55f + 0.35f * (i % 2) + 0.6f * squeeze) * ease(t / 5) * (1 - die), 0.55f, i, t); }
        m.sign(PAINT_SPLASH, false, 0, 0.02f, 0, 0, 1, 0, r * 1.9f * clamp(rise), 0.3f, alpha(CHAR, 0.85f * (1 - die)));
        m.wave(0, 0.1f, 0, 0, 1, 0, r * 3, clamp((t - 4) / 9), GOLD);
        for (int k = 1; k < 3; k++) m.wave(0, 0.12f, 0, 0, 1, 0, r * 2.6f, clamp((t - k * 20) / 9), ORANGE);
        m.halo(0, 2, 0, 1.2f, 2.6f * r * (1 - die), alpha(ORANGE, 0.28f + 0.3f * squeeze));
        embers(m, 0, 0.1f, 0, r * 1.5f, 3, 18, t, 1 - die);
    }

    // ------------------------------------------------------------------ Salamander's Breath: the spirit's head looms at your shoulder and pours a sea of fire out in a wide cone
    private static void breath(MagicMesh m, float t, float dur, float len, float p) {
        float in = back(t / 4), die = smooth((t - 0.66f * dur) / (0.34f * dur)), out = ease((t - 1) / 6), u = 0.125f * (p / 1.8f) * (0.5f + 0.5f * in), L = Math.max(8, len);
        float hx = 2.6f, hy = 1.35f, hz = 2.3f, yaw = PI / 2 + 0.14f, gape = smooth((t - 1) / 3) * (1 - 0.6f * die);
        PaintFigure.rest(); PaintFigure.bend(1, 0.10f - 0.20f * gape + 0.03f * sin(t * 2.5f), 0, 0); PaintFigure.bend(2, 0.10f + 0.55f * gape, 0, 0);
        SALAMANDER.draw(m, hx, hy, hz, u, yaw, 0.08f, -99, 99, 0.1f, ink(1 - die));
        if (t < 1.5f) return;
        float mx = hx + 17 * u, my = hy - 3 * u, mz = hz - 2.2f * u;
        m.halo(mx, my, mz, -0.2f, 1.6f * (1 - die), alpha(PALE, 0.9f)); m.sprite(SPARK, true, mx, my, mz, 1.3f * (1 - die), t * 0.3f, PALE);
        float ax = L - mx, ay = -0.6f - my, az = -mz;
        // the heart of the breath: a widening roll of painted flame
        int sides = m.some(12, 7), rows = m.some(9, 5);
        float left = 1 - smooth((t - 0.7f * dur) / (0.3f * dur));
        for (int i = 0; i <= rows; i++) {
            float f = i / (float) rows * out * 0.82f, w = (0.12f + 3.3f * f) * (1 - 0.35f * die);
            for (int k = 0; k <= sides; k++) { float a = k % sides * TAU / sides, q = w * (1 + 0.24f * sin(a * 3 + f * 17 - t * 1.3f)); m.node(mx + ax * f, Math.max(-1.45f, my + ay * f + sin(a) * q * 0.55f), mz + az * f + cos(a) * q, f * 1.8f - t * 0.13f, (0.04f + 0.92f * k / sides) / 4f, alpha(blend(WHITE, 0xFFE06048, f * 1.2f - 0.3f), left)); }
        }
        m.net(STORM_PAINTING, false, sides + 1);
        for (int i = 0, n = m.some(24, 12); i < n; i++) {      // rolling billows, hot at the mouth, dark at the end
            float f = frac(t * 0.065f + rnd(i, 41)) * out, a = i * 2.4f + t * 0.1f, w = (0.2f + 4.6f * f);
            FlowSoft.lump(m, mx + ax * f * 1.04f, Math.max(-1.1f, my + ay * f + sin(a) * w * 0.5f), mz + az * f + cos(a) * w * (0.55f + 0.45f * rnd(i, 42)), (0.18f + 1.05f * f) * sin(PI * clamp(f * 0.9f + 0.08f)) * (1 - die), 0.99f - 0.34f * f - 0.3f * die, ASH, i, t);
        }
        for (int i = 0, n = m.some(16, 9); i < n; i++) {      // tongues torn forward off its sides
            float f = (0.18f + 0.72f * frac(t * 0.04f + i / (float) n)) * out, side = i % 2 == 0 ? 1 : -1, w = 0.2f + 4.4f * f, up = (rnd(i, 43) - 0.4f) * w * 0.7f;
            float x = mx + ax * f, y = Math.max(-1.2f, my + ay * f + up), z = mz + az * f + side * w * (0.7f + 0.4f * rnd(i, 44));
            flame(m, x, y, z, 1, up * 0.18f + 0.15f, side * 0.55f, (0.6f + 3.6f * f) * (1 - die), (0.4f + 2.0f * f) * (1 - die), i, t);
        }
        for (int i = 0, n = m.some(12, 6); i < n; i++) { float f = 0.35f + 0.65f * rnd(i, 45), z = mz + az * f + (rnd(i, 46) - 0.5f) * 9 * f; if (f > out) continue; fire(m, mx + ax * f, -1.5f, z, (0.9f + rnd(i, 47)) * (1 - die) * smooth((out - f) * 4), 0.9f, i, t); }
        for (int i = 0, n = m.some(9, 5); i < n; i++) { float f = clamp((t - 8) / (dur - 8)), a = i * 2.4f; if (f > 0) smoke(m, L - 1 + cos(a) * 2 + f, -0.4f + 1.8f * f * (0.5f + rnd(i, 48)), sin(a) * 4.2f, 0.7f + 1.1f * f, a, 1 - f); }
        for (int i = 0, n = m.some(24, 10); i < n; i++) { float f = frac(t * 0.09f + rnd(i, 49)) * out, a = i * 2.4f, w = 0.4f + 5.5f * f; m.streak(SPARK, true, mx + ax * f, my + ay * f + sin(a) * w * 0.6f, mz + az * f + cos(a) * w, 0.55f, 0.06f * sin(a), 0.1f * cos(a), 0.07f, alpha(ORANGE, 0), alpha(PALE, 1 - die)); }
    }

    // ------------------------------------------------------------------ Exploding Buckshot: one throw, a crack, and a swarm of little balls that each go off
    private static void buckshot(MagicMesh m, float t, float dur, float len, float p) {
        float split = 2.2f, sx = 2.6f;
        if (t < split) { comet(m, mix(1.7f, sx, t / split), 0, 0, 1, 0, 0, 0.42f * p * ease(t / 1.5f), 1.0f, 3, t); return; }
        float since = t - split;
        m.wave(sx, 0, 0, 1, 0, 0, 1.6f * p, clamp(since / 6), PALE);
        m.sprite(SPARK, true, sx, 0, 0, 2.0f * p * (1 - clamp(since / 5)), 0.4f, PALE);
        m.halo(sx, 0, 0, 0.3f, 1.8f * p * (1 - clamp(since / 6)), alpha(GOLD, 0.8f));
        for (int i = 0, n = m.some(17, 9); i < n; i++) {
            float q = (float) Math.sqrt((i + 0.5f) / n), a = i * 2.39996f, dz = cos(a) * q * 0.72f, dy = sin(a) * q * 0.26f, far = (len - sx) * (0.55f + 0.45f * rnd(i, 61)), time = 4 + 4.5f * rnd(i, 62);
            float go = since / time, d = far * Math.min(1, go * (1.25f - 0.25f * go));
            float x = sx + d, y = Math.max(-1.35f, dy * d - 0.012f * d * d), z = dz * d;
            if (go < 1) {
                float r = 0.25f * p;
                m.streak(FLAME, false, x, y, z, -Math.min(d, 1.8f), -dy * Math.min(d, 1.8f), -dz * Math.min(d, 1.8f), r * 1.5f, ORANGE, alpha(DEEP, 0.5f));
                FlowSoft.heap(m, x, y, z, r, 1, 0xFFC02A06, 0xFFFFD040, i);
                m.sprite(SPARK, true, x, y, z, r * 2.6f, i + t, alpha(GOLD, 0.8f));
            } else {
                float age = since - time, k = back(age / 3), die = 1 - smooth((age - 3) / 6);
                if (die < 0.03f) continue;
                for (int s = 0; s < 3; s++) { float g = s * TAU / 3 + i; flame(m, x, y, z, 0.2f * cos(g * 2), cos(g), sin(g), 1.45f * p * k * die, 0.90f * p * die, i + s, t); }
                FlowSoft.lump(m, x, y, z, 0.38f * p * k * (1 - smooth((age - 2) / 5)), 0.95f - 0.07f * age, ASH, i, t);
                if (i % 3 == 0) smoke(m, x, y + 0.2f + age * 0.07f, z, 0.35f + age * 0.06f, i, die);
                if (i % 4 == 0) m.wave(x, y, z, 1, 0, 0, 1.0f * p, clamp(age / 7), GOLD);
            }
        }
    }
}
