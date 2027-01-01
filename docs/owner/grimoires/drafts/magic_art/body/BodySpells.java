package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Body Magic: the body as a weapon. Giant fists and limbs of blocks, rings of pushed air, muscle cords, heartbeats and steam. */
final class BodySpells extends MagicArt {
    private static final String[] PAGES = {"body_strike", "bullet_fist", "rapid_barrage", "body_compression", "tendon_sever", "hardened_frame", "tissue_mend", "leg_spring", "quake_stomp",
            "titan_form", "flesh_regrowth", "shoulder_tackle", "pressure_point_jab", "adrenaline_surge", "second_wind", "titan_shockwave"};
    private static final int KIT = NAMES.length - 1;
    private static final PaintFigure FIST = new PaintFigure("body_fist", KIT), ARMS = new PaintFigure("body_arms", KIT), POINT = new PaintFigure("body_point", KIT), LEG = new PaintFigure("body_leg", KIT),
            RUBBLE = new PaintFigure("body_rubble", KIT), HEART = new PaintFigure("body_heart", KIT), BARREL = new PaintFigure("body_barrel", KIT), PLATE = new PaintFigure("body_plate", KIT), RAM = new PaintFigure("body_ram", KIT);
    private static final int WHITE = 0xFFFFFFFF, ORANGE = 0xFFFF8A2A, HOT = 0xFFFFD27A, DEEP = 0xFF8A2A0C, DARK = 0xFF2A0C04, RED = 0xFFD23A28, BLOOD = 0xFF5A0E10, PINK = 0xFFFF8A78,
            TENDON = 0xFFC9A678, PALE = 0xFFFFF0D8, STEAM = 0xFFFFFFFF, SHADE = 0xFFB9A89A, DUST = 0xFFC2A884, DUSK = 0xFF6E563C, CLOTH = 0xFFF4EAD0, HEAL = 0xFF3FD870, LEAF = 0xFF0E6A34;

    @Override String[] pages() { return PAGES; }

    // ------------------------------------------------------------------ shared pieces
    /** 0..1..0 twice in a row, like a heart: lub, dub. */
    private static float heart(float t) { float b = t % 16; return Math.max(clamp(1 - Math.abs(b - 3) / 2.5f), 0.7f * clamp(1 - Math.abs(b - 8) / 2.5f)); }

    /** A ring of pushed air: a firm band with a thin bright edge, running out as {@code e} goes 0..1. */
    private static void force(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float r, float e, int dark, int light, float thick) {
        if (e <= 0 || e >= 1) return;
        float o = r * ease(e), left = 1 - smooth((e - 0.6f) / 0.4f), w = thick * (1 - 0.75f * e);
        hoop(m, x, y, z, nx, ny, nz, o, w, w * 0.45f, e, 20, dark, light, left);
        ripple(m, x, y, z, nx, ny, nz, o * 1.18f + 0.1f, clamp(e * 0.7f + 0.02f), alpha(WHITE, left));
    }

    /** A blunt star of force: thick spikes all round, a hot middle. */
    private static void bang(MagicMesh m, float x, float y, float z, float r, float e, int many, int salt, int dark, int light) {
        if (e <= 0 || e >= 1) return;
        float left = 1 - smooth((e - 0.45f) / 0.55f), go = ease(e);
        for (int i = 0, n = m.some(many, many / 2); i < n; i++) {
            float dx = way(i, n, 0), dy = way(i, n, 1), dz = way(i, n, 2), from = r * 0.55f * go, len = r * (0.45f + 0.55f * rnd(i, salt)) * go;
            point3(m, x + dx * from, y + dy * from, z + dz * from, dx * len, dy * len, dz * len, r * 0.085f * left, 0.001f, 0.25f, 1, 4, i, dark, light, 1);
        }
        m.light(x, y, z, r * 0.7f * (1 - e), ORANGE, 1 - e);
    }

    /** Ground blocks thrown out of a point. */
    private static void chips(MagicMesh m, float x, float y, float z, float reach, float high, float e, int many, float size, int salt) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, n = m.some(many, many / 2); i < n; i++) {
            float a = i * 2.39996f + salt, d = reach * (0.35f + 0.65f * rnd(i, salt)) * ease(e), up = high * (0.4f + 0.6f * rnd(i, salt + 1)) * (4 * e * (1 - e * 0.8f));
            PaintFigure.rest(); PaintFigure.bend(i % 2, e * 6 + i, e * 4, i);
            RUBBLE.part(m, i % 2, x + cos(a) * d, y + up, z + sin(a) * d, size * (0.6f + 0.6f * rnd(i, salt + 2)) * (1 - smooth((e - 0.7f) / 0.3f)));
        }
    }

    private static void dust(MagicMesh m, float x, float y, float z, float reach, float e, int many, float r, int salt, float t) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, n = m.some(many, many / 2); i < n; i++) {
            float a = i * TAU / n + salt, d = reach * (0.4f + 0.6f * ease(e));
            FlowSoft.puff(m, x + cos(a) * d, y + r * 0.4f + e * 0.3f, z + sin(a) * d, r * (0.5f + 0.7f * e) * (0.8f + 0.4f * rnd(i, salt)), DUSK, DUST, 0.95f * (1 - e * e), i + salt, t);
        }
    }

    private static void steam(MagicMesh m, float x, float y, float z, float rise, float e, float r, int seed, float t) {
        if (e <= 0 || e >= 1) return;
        FlowSoft.puff(m, x + 0.12f * sin(e * 7 + seed), y + rise * e, z + 0.12f * cos(e * 5 + seed), r * (0.45f + 0.75f * e), SHADE, STEAM, 0.95f * (1 - e * e), seed, t);
    }

    /** A crack on the ground from x0,z0 to x1,z1: a dark jagged band with a glowing middle. */
    private static void crack(MagicMesh m, float x0, float z0, float x1, float z1, float half, int seed, float left) {
        if (left < 0.04f) return;
        float dx = x1 - x0, dz = z1 - z0, l = Math.max(0.01f, len(dx, 0, dz)), sx = -dz / l, sz = dx / l;
        for (int o = 0; o < 2; o++) {
            for (int i = 0; i <= 5; i++) { float f = i / 5f, j = (rnd(i, seed) - 0.5f) * 0.45f * sin(PI * f); m.point(x0 + dx * f + sx * j, 0.03f + 0.02f * o, z0 + dz * f + sz * j, half * (1 - 0.8f * f) * (o == 0 ? 1 : 0.38f), alpha(o == 0 ? DARK : ORANGE, left)); }
            m.blade(RIBBON, false, 1, 0.2f, sx, 0, sz);
        }
    }

    /** The first n points of X, Y, Z as a cord of muscle: it swells between pale ends; {@code run} = where a swelling travels. */
    private static void cord(MagicMesh m, int n, float half, boolean tendon, float run) {
        if (n < 3 || half < 0.006f) return;
        for (int i = 0; i < n; i++) { float f = i / (n - 1f), end = clamp(Math.min(f, 1 - f) * 5); W[i] = half * (0.7f + 0.3f * sin(f * 11 + 1)) * (0.2f + 0.8f * end) * (1 + 0.6f * clamp(1 - Math.abs(f - run) * 6)); }
        if (tendon) stem(m, n, 5, 0xFF8A6A48, PALE, PALE, 0, 0); else stem(m, n, 6, BLOOD, PINK, PINK, 0, 0);
    }

    /** A plus sign of blocks that faces the viewer. */
    private static void plus(MagicMesh m, float x, float y, float z, float s, int dark, int light, float left) {
        if (s < 0.02f || left < 0.04f) return;
        float ex = m.eye(0) - x, ez = m.eye(2) - z, l = Math.max(0.01f, len(ex, 0, ez)), ax = ez / l * s, az = -ex / l * s, bx = ex / l * s * 0.3f, bz = ez / l * s * 0.3f;
        box(m, x, y, z, ax, 0, az, 0, s * 0.34f, 0, bx, 0, bz, dark, light, left);
        box(m, x, y, z, ax * 0.34f, 0, az * 0.34f, 0, s, 0, bx * 1.1f, 0, bz * 1.1f, dark, light, left);
    }

    private static void beat(MagicMesh m, float x, float y, float z, float size, float left) {
        float ex = m.eye(0) - x, ez = m.eye(2) - z;
        PaintFigure.rest();
        HEART.draw(m, x, y, z, size, (float) Math.atan2(ex, ez), 0, -99, 99, 0.1f, alpha(WHITE, left));
    }

    // ------------------------------------------------------------------ casts
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        switch (spell) {
            case 0 -> strike(m, t, dur, len, p);
            case 1 -> bullet(m, t, dur, len, p);
            case 2 -> barrage(m, t, dur, len, p);
            case 3 -> gun(m, t, dur, len, p);
            case 4 -> sever(m, t, dur, len, p);
            case 11 -> tackle(m, t, dur, len, p);
            case 12 -> jab(m, t, dur, len, p);
            default -> { return false; }
        }
        return true;
    }

    /** Titan Strike: a fist as big as a man leaves beside the shoulder on the arm's own cords and punches through the air, leaving rings. */
    private void strike(MagicMesh m, float t, float dur, float len, float p) {
        float x = Math.min(len, 2.4f + 1.6f * t), in = ease(t / 2.5f), left = 1 - smooth((t - dur + 3) / 3), side = 1.9f * (1 - 0.65f * smooth(x / 14)), s = 0.215f * p * in * left;
        PaintFigure.rest();
        FIST.draw(m, x, 0.15f, side, s, PI / 2 + 0.06f, 0, -99, 99, 0.1f, WHITE);
        for (int k = -1; k <= 1; k += 2) {                                             // the wake: two broad sheets of pushed air from its flanks
            float from = Math.max(1.0f, x - 8);
            for (int i = 0; i <= 8; i++) { float f = i / 8f; m.point(mix(from, x - 0.6f, f), 0.15f + k * 1.0f * p * f, side + 0.2f * k, 0.55f * p * f * left, alpha(f > 0.7f ? HOT : ORANGE, f * left)); }
            m.blade(FLAME, false, 1.4f, -t * 0.35f, 0, 0, 1);
        }
        int n = m.some(14, 8);
        for (int k = 0; k < 2; k++) {                                                   // the arm stretched out after it
            float from = Math.max(0.9f, x - 10), to = x - 17 * s;
            if (to <= from + 0.3f) continue;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), a = f * 4 + k * PI - t * 0.7f, r = 0.34f * sin(PI * clamp(f * 0.9f)); X[i] = mix(from, to, f); Y[i] = -0.1f + cos(a) * r; Z[i] = mix(0.9f, side, f) + sin(a) * r; }
            cord(m, n, 0.3f * p * left, k == 1, (t * 0.12f) % 1.2f);
        }
        for (int k = 0; k < 5; k++) { float at = 1.4f + 4.4f * k, born = (at - 2.4f) / 1.6f; if (at < len) force(m, at, 0.1f, 1.9f * (1 - 0.65f * smooth(at / 14)), 1, 0, 0, 2.5f * p * (1 - 0.06f * k), (t - born) / 10, DEEP, HOT, 0.22f); }
        force(m, 1.2f, 0.1f, 1.6f, 1, 0, 0, 3.0f * p, (t - 2) / 12, DEEP, PALE, 0.26f);
        for (int i = 0, q = m.some(12, 6); i < q; i++) { float a = i * TAU / q, r = 1.5f + 0.4f * rnd(i, 4), b = x - 0.5f - 1.5f * rnd(i, 5) - 2 * frac(t * 0.2f + rnd(i, 6)); if (b > 1) m.streak(SPARK, true, b, sin(a) * r * p, side + cos(a) * r * p, -1.8f, 0, 0, 0.12f * left, alpha(ORANGE, 0), alpha(HOT, left)); }
        m.light(x + 9 * s, 0.15f, side, 1.5f * p * left, ORANGE, 0.55f * left);
    }

    /** Bullet Fist: the body is the bullet. A cone of broken air closes round the runner, a fist at its point, rings and torn ground behind. */
    private void bullet(MagicMesh m, float t, float dur, float len, float p) {
        float x = len * clamp(t / 7), in = ease(t / 1.5f), left = 1 - smooth((t - dur + 2.5f) / 2.5f), nose = x + 2.6f;
        for (int k = 0, n = m.some(8, 6); k < n; k++) {                                 // the bow of air: ribs from the point back round the body
            float a = k * TAU / n + 0.4f + t * 0.25f;
            for (int i = 0; i <= 6; i++) { float f = i / 6f, r = 2.3f * p * (float) Math.sqrt(f) * in; X[i] = nose - 3.6f * f; Y[i] = cos(a) * r; Z[i] = sin(a) * r; m.point(X[i], Y[i], Z[i], 0.42f * sin(PI * clamp(f * 0.85f + 0.08f)) * left, alpha(i < 2 ? WHITE : PALE, (1 - f * f) * left)); }
            m.ribbon(STREAK, false, 1.2f, -t * 0.3f);
        }
        PaintFigure.rest();
        FIST.draw(m, nose - 0.3f, -0.15f, 0, 0.1f * p * in * left, PI / 2, 0, -99, 99, 0.1f, WHITE);
        force(m, 0.3f, 0, 0, 1, 0, 0, 3.0f, t / 6, DEEP, HOT, 0.22f);
        for (int k = 1; k < 4; k++) force(m, len * k / 4, 0, 0, 1, 0, 0, 2.6f - 0.15f * k, (t - 1.7f * k) / 5, DEEP, ORANGE, 0.22f);
        chips(m, 0, -1, 0, 2.0f, 0.9f, clamp((t + 1) / (dur + 1)), 8, 0.032f, 3);
        dust(m, 0, -1, 0, 1.6f, t / dur, 6, 0.55f, 4, t);
        for (int i = 0, q = m.some(10, 5); i < q; i++) { float a = i * 2.4f, r = 0.7f + 0.8f * rnd(i, 2), b = x - 2.6f * rnd(i, 3); if (b > 0.5f) m.streak(SPARK, true, b, cos(a) * r, sin(a) * r, -2.0f, 0, 0, 0.1f * left, alpha(ORANGE, 0), alpha(PALE, left)); }
    }

    /** Rapid Barrage: a flurry of fists from both shoulders, three with every jab, all into the same spot. */
    private void barrage(MagicMesh m, float t, float dur, float len, float p) {
        for (int k = 0; k < 3; k++) {
            float e = clamp((t - k * 1.2f) / (dur * 0.62f)), gone = smooth((t - k * 1.2f - dur * 0.62f) / (dur * 0.2f));
            if (e <= 0 || gone >= 1) continue;
            float side = k == 1 ? -1 : 1, up = k == 2 ? 1.25f : k == 1 ? -0.1f : 0.2f, sz = side * (k == 2 ? 1.1f : 2.3f), x = mix(1.6f, len - 0.4f, e), y = up * (1 - e * e * 0.8f), z = sz * (1 - e * e * 0.75f);
            float s = 0.078f * (0.6f + p) * (1 - gone);
            PaintFigure.rest(); PaintFigure.bend(0, 0, PI / 2 + side * 0.7f, 0);          // the fist alone, thrown inward
            FIST.part(m, 0, x, y, z, s);
            for (int w = -1; w <= 1; w++) {                                             // the arm is only a blur behind it
                for (int i = 0; i <= 5; i++) { float f = i / 5f; m.point(mix(0.7f, x - 0.4f, f), mix(up, y, f) + w * 0.22f * f, mix(sz * 1.1f, z, f), (w == 0 ? 0.45f : 0.14f) * f * (1 - gone), alpha(w == 0 ? (k == 1 ? ORANGE : RED) : HOT, f * (1 - gone))); }
                m.ribbon(STREAK, false, 1, -t * 0.4f + w);
            }
            force(m, mix(1.5f, len, 0.3f), y, z, 1, 0, 0, 1.6f, e, DEEP, HOT, 0.18f);
        }
    }

    /** Body Compression: the forearm has become a gun beside you; it kicks, and a slug of packed force leaves with rings round it. */
    private void gun(MagicMesh m, float t, float dur, float len, float p) {
        float kick = 0.5f * (1 - smooth(t / 5)), gone = smooth((t - dur + 2.5f) / 2.5f), s = 0.082f * (1 - gone * 0.6f), z = 1.9f, y = -0.3f, out = 0.36f;
        PaintFigure.rest(); PaintFigure.bend(1, 0, 0, t * 0.55f); PaintFigure.bend(2, 0, 0, -t * 0.7f);
        if (gone < 1) BARREL.draw(m, 0.25f - kick, y, z, s * (1 - gone), PI / 2 + out, -0.05f * kick, -99, 99, 0.1f, WHITE);
        float mouth = 2.45f - kick, f = clamp(t / (dur - 1)), mz = z - 0.9f;
        for (int k = 0; k < 1; k++) { float g = 0.55f + 0.35f * k; force(m, mix(0.25f - kick, mouth, g), y, mix(z, mz, g), cos(out), 0, -sin(out), 1.3f - 0.2f * k, (t - k) / 7, DEEP, PALE, 0.2f); }
        if (t < 4) { bang(m, mouth, y, mz, 1.6f * p, t / 4, 11, 5, DEEP, HOT); force(m, mouth, y, mz, 1, 0, 0, 2.2f, t / 4, DEEP, HOT, 0.22f); }
        float x = mix(mouth, len, f), k = clamp(f * 4), yy = y * (1 - k), zz = mz * (1 - k), big = 1.3f * p * (1 - smooth((t - dur + 1.5f) / 1.5f));
        point3(m, x, yy, zz, 1.25f * big, 0, 0, 0.46f * big, 0.42f * big, 0.35f, 1, 6, t, BLOOD, ORANGE, 1);
        point3(m, x, yy, zz, -0.8f * big, 0, 0, 0.34f * big, 0.42f * big, 0.3f, 1, 6, -t, DARK, RED, 1);
        float tail = Math.max(mouth, x - 8);                                              // the broad wake of the round
        if (x - tail > 0.4f) for (int o = 0; o < 2; o++) {
            for (int i = 0; i <= 6; i++) { float g = i / 6f; m.point(mix(tail, x - 0.3f, g), yy, zz, (o == 0 ? 0.75f : 0.25f) * p * g * (1 - smooth((t - dur + 1.5f) / 1.5f)), alpha(o == 0 ? ORANGE : PALE, g)); }
            m.ribbon(o == 0 ? FLAME : STREAK, false, 1.5f, -t * 0.35f);
        }
        force(m, x + 0.35f, yy, zz, 1, 0, 0, 1.5f * p, 0.35f + 0.3f * frac(t * 0.35f), DEEP, ORANGE, 0.22f);
        for (int q = 0; q < 2; q++) {                                                   // two strands wound behind it, like rifling
            float from = Math.max(mouth, x - 9);
            if (x - from < 0.3f) break;
            for (int i = 0; i <= 16; i++) { float g = i / 16f, xx = mix(from, x, g), a = xx * 1.7f + q * PI - t, r = 0.5f * p * (1.3f - g); m.point(xx, yy + cos(a) * r, zz + sin(a) * r, 0.14f * p * g * big, alpha(q == 0 ? HOT : RED, g)); }
            m.ribbon(FLAME, false, 2, -t * 0.3f);
        }
        for (int i = 1; i < 5; i++) { float at = 4.5f * i, born = (at - mouth) / (len - mouth) * (dur - 1); if (at < len) force(m, at, 0, 0, 1, 0, 0, 2.3f * p, (t - born) / 4.5f, DEEP, PALE, 0.18f); }
        steam(m, mouth, y + 0.2f, mz + 0.2f, 0.7f, clamp((t - 2) / (dur - 2)), 0.35f, 3, t);
    }

    /** Tendon Sever: one broad crescent blade flies from beside the shoulder to the backs of the knees, two loose tendons trailing from its tips. */
    private void sever(MagicMesh m, float t, float dur, float len, float p) {
        float e = ease(t / (dur * 0.65f)), left = 1 - smooth((t - dur * 0.7f) / (dur * 0.3f)), x = mix(1.6f, len, e), grow = smooth((t + 1) / 2.5f) * left;
        float tilt = 0.5f, st = sin(tilt), ct = cos(tilt), cz = 1.5f * (1 - e), cy = mix(0.25f, -0.55f, e);
        for (int o = 0; o < 3; o++) {                                                   // the blade stands across the way: dark back, red body, white edge
            for (int i = 0; i <= 16; i++) {
                float f = i / 8f - 1, q = f * 2.8f * p, bow = 1.0f * p * (1 - f * f) - 0.5f * p - o * 0.17f, w = (float) Math.sqrt(Math.max(0, 1 - f * f));
                m.point(x - 1.3f * f * f - o * 0.05f, cy + q * st + bow * ct, cz + q * ct - bow * st, (o == 0 ? 0.8f : o == 1 ? 0.52f : 0.19f) * (0.06f + 0.94f * w) * grow, alpha(o == 0 ? BLOOD : o == 1 ? RED : WHITE, left));
            }
            m.ribbon(RIBBON, false, 1, 0.3f);
        }
        int n = m.some(14, 8);
        for (int k = -1; k <= 1; k += 2) {
            float ty = cy + k * 2.8f * p * st - 0.5f * p * ct, tz = cz + k * 2.8f * p * ct + 0.5f * p * st;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f); X[i] = mix(Math.max(0.9f, x - 5), x - 1.3f, f); Y[i] = mix(-0.2f, ty, f) + 0.25f * sin(f * 8 - t * 1.4f + k) * (1 - f); Z[i] = mix(0.5f, tz, f); }
            cord(m, n, 0.17f * p * left, true, (t * 0.2f) % 1.2f);
            for (int i = 0; i < 3; i++) m.streak(SPARK, true, x - 1.6f - 0.7f * i, mix(ty, cy, 0.3f * i), mix(tz, cz, 0.3f * i), -1.6f, 0, 0, 0.11f * left, alpha(RED, 0), alpha(PALE, left));
        }
        if (e > 0.95f) bang(m, len, -0.55f, 0, 1.8f, (t - dur * 0.6f) / (dur * 0.4f), 9, 9, BLOOD, PALE);
    }

    /** Shoulder Tackle: a giant shoulder drives forward behind a wedge of air, shadows of itself and torn ground behind. */
    private void tackle(MagicMesh m, float t, float dur, float len, float p) {
        float go = ease(t / 6), x = mix(0.8f, len + 1.6f, go), left = 1 - smooth((t - 8) / (dur - 8));
        for (int k = 2; k >= 0; k--) {
            float b = mix(0.8f, len + 1.6f, ease((t - k * 1.6f) / 6)), a = left * (k == 0 ? 1 : 0.5f / k);
            if (t - k * 1.6f <= 0 || k > 0 && x - b < 0.5f) continue;
            PaintFigure.rest();
            RAM.draw(m, b, 0.55f, 1.6f, (0.122f - 0.014f * k) * p * ease(t / 2), PI / 2, 0, -99, 99, 0.1f, alpha(WHITE, a));
        }
        for (int s = -1; s <= 1; s += 2) for (int o = 0; o < 2; o++) {                    // the wedge it pushes before it
            for (int i = 0; i <= 6; i++) { float f = i / 6f; m.point(x + 2.2f - 3.8f * f - o * 0.45f, 0.1f, 0.9f + s * (3.0f - o * 0.3f) * p * f, (o == 0 ? 1.4f : 0.5f) * (1 - f * 0.7f) * left, alpha(o == 0 ? ORANGE : PALE, (1 - f) * left)); }
            m.blade(FLAME, false, 1, -t * 0.3f, 0, 1, 0);
        }
        for (int k = 0; k < 5; k++) { float at = len * k / 4, born = 1.2f * k; dust(m, at, -1, 0.3f, 0.8f, (t - born) / 9, 3, 0.45f, k, t); }
        chips(m, len * 0.45f, -1, 0.3f, 2.4f, 1.3f, t / dur, 8, 0.05f, 7);
        force(m, 0.7f, 0.2f, 1.4f, 1, 0, 0, 3.0f * p, t / 8, DEEP, PALE, 0.26f);
        force(m, x + 1.2f, 0.3f, 1.1f, 1, 0, 0, 3.0f * p, (t - 4.5f) / 7, DEEP, HOT, 0.22f);
    }

    /** Pressure Point Jab: a great hand with one finger out goes in and taps the one exact spot. */
    private void jab(MagicMesh m, float t, float dur, float len, float p) {
        float go = ease(t / (dur * 0.4f)), back = smooth((t - dur * 0.7f) / (dur * 0.3f)), s = 0.11f * p * ease(t / 2) * (1 - back), tip = mix(1.9f, len - 0.2f, go) - 0.8f * back, side = 1.7f * (1 - 0.65f * go);
        float yaw = PI / 2 + (float) Math.atan2(side, 3.0f);
        PaintFigure.rest();
        POINT.draw(m, tip - 20 * s * sin(yaw) + 3.2f * s * cos(yaw), -0.1f, side - 20 * s * cos(yaw) - 3.2f * s * sin(yaw), s, yaw, 0, -99, 99, 0.1f, WHITE);
        for (int k = 0; k < 4; k++) force(m, mix(1.4f, len, k / 4f), -0.05f * (3 - k), side * (1 - k / 4f), 1, 0, 0, 1.45f - 0.18f * k, (t - 0.8f * k) / 5, DEEP, PALE, 0.17f);
        float hit = (t - dur * 0.38f) / (dur * 0.5f);
        force(m, len - 0.15f, 0, 0, 1, 0, 0, 2.6f * p, hit, BLOOD, PINK, 0.2f);
        bang(m, len - 0.2f, 0, 0, 1.3f, hit, 8, 14, BLOOD, PINK);
        m.light(tip, -0.1f, 0, 0.5f * (1 - back), PALE, 0.9f * (1 - back));
    }

    // ------------------------------------------------------------------ on the ground
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        switch (spell) {
            case 5 -> frame(m, t, dur, r);
            case 6 -> mend(m, t, dur, r);
            case 7 -> crater(m, t, dur, r);
            case 8 -> quake(m, t, dur, r);
            case 9 -> titan(m, t, dur, r);
            case 10 -> regrow(m, t, dur, r);
            case 13 -> surge(m, t, dur, r);
            case 14 -> wind(m, t, dur, r);
            case 15 -> shockwave(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }

    /** Hardened Frame: slabs of packed bone slam in from all sides and lock round the body, and the blow rings off them. */
    private void frame(MagicMesh m, float t, float dur, float r) {
        float in = ease(t / 7), lock = clamp((t - 6) / 8), sink = smooth((t - dur + 8) / 8);
        for (int k = 0; k < 6; k++) {
            float a = k * TAU / 6 + 0.5f + 0.35f * (1 - in), d = mix(mix(3.4f, 1.12f, in), 0.55f, sink), y = 0.55f + (k % 2) * 0.28f;
            PaintFigure.rest();
            PLATE.draw(m, cos(a) * d, y, sin(a) * d, 0.074f * r * (1 - sink) * ease(t / 3), PI / 2 - a, 0, -99, 99, 0.1f, WHITE);
            for (int i = 0; i <= 3; i++) { float f = i / 3f; m.point(cos(a) * (d + (1 - in) * 2 * f + 0.15f), y, sin(a) * (d + (1 - in) * 2 * f + 0.15f), 0.35f * (1 - f) * (1 - in), alpha(ORANGE, 1 - f)); }
            m.ribbon(FLAME, false, 1, -t * 0.3f);
        }
        for (int k = 0, n = m.some(30, 16); k < 2; k++) {                                // muscle drawn like cable round the slabs
            for (int i = 0; i < n; i++) { float a = i * TAU / (n - 1) + k * 0.5f, q = mix(mix(3.4f, 1.3f, in), 0.55f, sink); X[i] = cos(a) * q; Y[i] = 0.4f + 0.55f * k + 0.18f * sin(a * 6 + k * PI); Z[i] = sin(a) * q; }
            cord(m, n, 0.09f * (1 - sink) * ease(t / 3), false, (t * 0.08f) % 1.2f);
        }
        hoop(m, 0, 0.08f, 0, 0, 1, 0, 1.9f * in, 0.14f * (1 - sink), 0.08f, PI / 6 + 0.5f, 6, DEEP, ORANGE, 1 - sink);
        hoop(m, 0, 0.05f, 0, 0, 1, 0, 1.35f * in, 0.07f * (1 - sink), 0.05f, 0.5f, 6, DARK, HOT, 1 - sink);
        if (lock > 0 && lock < 1) {                                                     // the ring of metal on bone
            force(m, 0, 0.75f, 0, 0, 1, 0, 3.0f, lock, DEEP, PALE, 0.1f);
            for (int k = 0; k < 6; k++) { float a = k * TAU / 6 + 0.5f + PI / 6, d = 1.25f; bang(m, cos(a) * d, 0.9f, sin(a) * d, 0.7f, lock, 7, k, DEEP, PALE); }
        }
    }

    /** Tissue Mend: a wound-wide seam opens on the ground and is stitched shut, the stitches running out to the edge. */
    private void mend(MagicMesh m, float t, float dur, float r) {
        float out = ease(t / (dur * 0.5f)), left = 1 - smooth((t - dur + 9) / 9);
        for (int ring = 0; ring < 2; ring++) {
            float rr = r * (ring == 0 ? 0.92f : 0.52f) * (0.35f + 0.65f * out), shut = smooth((t - 6 - ring * 3) / (dur * 0.45f)), gap = 0.42f * (1 - shut) + 0.07f;
            int n = m.some(ring == 0 ? 30 : 18, 12);
            hoop(m, 0, 0.07f, 0, 0, 1, 0, rr - gap, 0.07f, 0.05f, 0, n, BLOOD, PINK, left);
            hoop(m, 0, 0.07f, 0, 0, 1, 0, rr + gap, 0.07f, 0.05f, 0, n, BLOOD, PINK, left);
            for (int i = 0; i < n; i++) {                                               // cross stitches, sewn one after another round it
                float a = (i + 0.5f) * TAU / n, born = clamp((t - 2 - i * dur * 0.4f / n) / 4), c = cos(a), s = sin(a), w = 0.3f, h = gap + 0.2f;
                if (born <= 0) continue;
                for (int x = -1; x <= 1; x += 2) {
                    float ax = c * h - s * w * x, az = s * h + c * w * x, l = len(ax, 0, az);
                    box(m, c * rr, 0.16f, s * rr, ax * born, 0, az * born, 0, 0.05f, 0, -az / l * 0.055f, 0, ax / l * 0.055f, 0xFFB49C70, CLOTH, left);
                }
            }
        }
        for (int i = 0, n = m.some(10, 6); i < n; i++) {
            float a = i * 2.39996f, d = 1.6f + (r * 0.8f - 1.6f) * rnd(i, 3) * out, e = frac(t / 22 + rnd(i, 4));
            plus(m, cos(a) * d, 0.3f + 2.2f * e, sin(a) * d, 0.22f * sin(PI * e), LEAF, HEAL, left);
        }
        force(m, 0, 0.15f, 0, 0, 1, 0, r * 1.05f, t / (dur * 0.55f), LEAF, HEAL, 0.14f);
    }

    /** Leg Spring, the landing: the ground takes the whole weight: a crater with a lifted lip, cracks and a wall of dust. */
    private void crater(MagicMesh m, float t, float dur, float r) {
        float hit = ease(t / 4), left = 1 - smooth((t - dur + 8) / 8);
        int n = m.some(14, 9);
        for (int i = 0; i < n; i++) {                                                   // the lip: slabs heaved up, their inner side lifted
            float a = i * TAU / n + 0.2f, d = r * 0.58f + 0.3f * rnd(i, 2), up = sin(PI * clamp(t / dur * 1.1f));
            PaintFigure.rest(); PaintFigure.bend(2, -0.75f * hit * (1 - 0.4f * rnd(i, 4)), PI / 2 - a, 0);
            RUBBLE.part(m, 2, cos(a) * d, 0.2f + 1.0f * up, sin(a) * d, 0.16f * hit * left * (0.85f + 0.3f * rnd(i, 3)));
        }
        for (int i = 0, k = m.some(9, 6); i < k; i++) { float a = i * TAU / k + 0.1f; crack(m, cos(a) * 0.3f, sin(a) * 0.3f, cos(a) * r * hit, sin(a) * r * hit, 0.3f, i + 3, left); }
        force(m, 0, 0.2f, 0, 0, 1, 0, r * 1.08f, t / 10, DEEP, HOT, 0.3f);
        dust(m, 0, 0, 0, r * 0.9f, t / dur, 12, 0.85f, 11, t);
        chips(m, 0, 0.2f, 0, r, 3.6f, t / dur, 10, 0.085f, 5);
        swirl(m, 0, 3.2f * ease(t / 8), 1.7f, 1.0f, 4, t * 0.3f, 0.16f, ORANGE, PALE, left);
    }

    /** Quake Stomp: one great leg comes down beside you and five rings of ground heave up one after another. */
    private void quake(MagicMesh m, float t, float dur, float r) {
        float down = clamp(t / 3.5f), lift = smooth((t - 12) / 7), s = 0.13f * (1 - lift);
        if (s > 0.002f) { PaintFigure.rest(); LEG.draw(m, 2.4f + 0.5f * lift, 3.4f * (1 - down * down) + 1.6f * lift, 2.3f, s, PI / 2, 0, -99, 99, 0.1f, WHITE); }
        force(m, 2.4f, 0.15f, 2.3f, 0, 1, 0, 3.0f, (t - 3.5f) / 8, DEEP, HOT, 0.25f);
        for (int k = 0; k < 5; k++) {
            float e = (t - 3 * k) / 11, d = r * (k + 0.75f) / 5;
            if (e <= 0 || e >= 1) continue;
            float up = sin(PI * clamp(e * 1.25f)), sh = 1 - smooth((e - 0.75f) / 0.25f);
            int n = m.some(5 + 4 * k / 3, 5);
            for (int i = 0; i < n; i++) {                                               // the ground breaks into blocks: turf slabs tipped up, stones and clods between
                float a = i * TAU / n + k * 0.6f, high = (0.4f + 0.4f * rnd(i, k + 7)) * up;
                PaintFigure.rest(); PaintFigure.bend(2, 0.85f * up, PI / 2 - a, 0.3f * (rnd(i, k) - 0.5f));
                RUBBLE.part(m, 2, cos(a) * d, -0.1f + high, sin(a) * d, (0.044f + 0.007f * k) * sh);
                float b = a + PI / n;
                PaintFigure.bend(i % 2, up * 2 + i, i, k);
                RUBBLE.part(m, i % 2, cos(b) * (d - 0.2f), high * 1.25f, sin(b) * (d - 0.2f), (0.032f + 0.004f * k) * sh);
            }
            hoop(m, 0, 0.07f, 0, 0, 1, 0, d + 0.45f, 0.11f * sh, 0.05f, k, 16 + 2 * k, DARK, ORANGE, sh);
            if (k % 2 == 0) dust(m, 0, 0, 0, d, e, 7, 0.45f, k * 3, t);
        }
        for (int i = 0, k = m.some(7, 5); i < k; i++) { float a = i * TAU / k + 0.6f; crack(m, 2.4f, 2.3f, cos(a) * r * ease(t / 14), sin(a) * r * ease(t / 14), 0.22f, i, 1 - smooth((t - dur + 9) / 9)); }
    }

    /** Titan Form. The wide one: the body condenses and bursts out. The middle one: two giant arms flex beside you. The small one: steam off the shoulders. */
    private void titan(MagicMesh m, float t, float dur, float r) {
        if (r >= 3) {
            float e = clamp((t - 6) / (dur - 6)), pull = clamp(t / 6), left = 1 - smooth((t - dur + 10) / 10);
            if (pull < 1) hoop(m, 0, 0.9f, 0, 0, 1, 0, 1.2f + 2.6f * (1 - ease(pull)), 0.3f, 0.12f, t * 0.2f, 20, DEEP, HOT, 1);
            if (pull < 1) for (int i = 0, n = m.some(14, 8); i < n; i++) { float a = i * TAU / n, d = r * (1 - pull) + 0.8f, y = 0.2f + 1.0f * rnd(i, 1); m.streak(STREAK, false, cos(a) * d, y, sin(a) * d, cos(a) * 1.4f * (1 - pull), 0, sin(a) * 1.4f * (1 - pull), 0.4f, HOT, alpha(HOT, 0)); }
            force(m, 0, 0.25f, 0, 0, 1, 0, r * 1.15f, e * 1.6f, DEEP, HOT, 0.45f);
            force(m, 0, 0.9f, 0, 0, 1, 0, r, e * 1.6f - 0.3f, DEEP, ORANGE, 0.22f);
            for (int i = 0, k = m.some(11, 7); i < k; i++) { float a = i * TAU / k + 0.3f, d = r * ease(e * 2); if (e > 0) crack(m, cos(a) * 0.8f, sin(a) * 0.8f, cos(a) * (0.9f + d * 0.9f), sin(a) * (0.9f + d * 0.9f), 0.26f, i + 20, left); }
            dust(m, 0, 0, 0, r, e, 10, 0.7f, 21, t);
            chips(m, 0, 0.1f, 0, r, 1.4f, e, 10, 0.045f, 23);
        } else if (r >= 1.2f) {
            float grow = ease(t / 7), flex = sin(PI * clamp((t - 7) / 10)), left = 1 - smooth((t - dur + 7) / 7), s = 0.082f * grow * (1 + 0.08f * flex) * (0.75f + 0.25f * left);
            PaintFigure.rest();
            PaintFigure.bend(1, 0, 0, 0.14f * flex - 0.04f); PaintFigure.bend(2, 0, 0, 0.3f * flex + 0.2f - 0.7f * (1 - grow)); PaintFigure.bend(3, 0, 0, -0.14f * flex + 0.04f); PaintFigure.bend(4, 0, 0, -0.3f * flex - 0.2f + 0.7f * (1 - grow));
            if (left > 0.05f) ARMS.draw(m, -0.15f, 1.3f, 0, s, PI / 2, 0, -99, 99, 0.1f, alpha(WHITE, left));
            for (int i = 0, n = m.some(10, 6); i < n; i++) { int side = i % 2 == 0 ? 1 : -1; steam(m, -0.2f, 1.5f, side * (0.7f + 0.25f * (i % 4)), 2.0f, frac(t / 14 + rnd(i, 8)), 0.42f, i + 30, t); }
            force(m, 0, 0.1f, 0, 0, 1, 0, 2.4f, t / 12, DEEP, HOT, 0.2f);
            swirl(m, 0.05f, 2.0f * grow, 1.3f, 0.9f, 4, t * 0.2f, 0.1f, ORANGE, HOT, left);
        } else {
            for (int i = 0, n = m.some(8, 5); i < n; i++) { int side = i % 2 == 0 ? 1 : -1; float e = clamp((t - i * 1.3f) / (dur - 10)); steam(m, 0.35f * (rnd(i, 2) - 0.5f), 1.3f, side * (0.5f + 0.15f * (i % 3)), 1.5f, e, 0.34f, i + 40, t); }
        }
    }

    /** Flesh Regrowth: a great heart beats over the caster, veins of force run out over the ground and carry every beat to the edge. */
    private void regrow(MagicMesh m, float t, float dur, float r) {
        float in = ease(t / 10), left = 1 - smooth((t - dur + 10) / 10), b = heart(t);
        beat(m, 0, 3.0f + 0.1f * sin(t * 0.2f), 0, 0.072f * in * left * (1 + 0.16f * b), 1);
        m.light(0, 3.0f, 0, 2.6f * in * (1 + 0.3f * b), RED, 0.5f * left);
        int arms = m.some(8, 6), n = m.some(16, 10);
        for (int k = 0; k < arms; k++) {
            float a = k * TAU / arms + 0.3f, len = r * ease(t / (dur * 0.4f));
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), q = 0.7f + (len - 0.7f) * f, c = a + 0.22f * sin(f * 8 + k) * f; X[i] = cos(c) * q; Z[i] = sin(c) * q; Y[i] = 0.12f + 0.1f * sin(f * 12 + k) * (1 - f); }
            cord(m, n, 0.17f * left, false, (t % 16) / 13f);
            float c = a + 0.22f * sin(0.55f * 8 + k) * 0.55f, q = 0.7f + (len - 0.7f) * 0.55f, side = k % 2 == 0 ? 0.55f : -0.55f;       // one branch each
            for (int i = 0; i < 7; i++) { float f = i / 6f; X[i] = cos(c + side * f * 0.6f) * (q + f * len * 0.28f); Z[i] = sin(c + side * f * 0.6f) * (q + f * len * 0.28f); Y[i] = 0.1f; }
            cord(m, 7, 0.09f * left, false, -1);
        }
        for (int i = 0; i < 4; i++) force(m, 0, 0.2f, 0, 0, 1, 0, r, (t - 3 - 16 * i) / 16, BLOOD, PINK, 0.16f);
        for (int i = 0, q = m.some(14, 7); i < q; i++) { float a = i * 2.39996f, d = r * 0.85f * rnd(i, 3) + 1.2f, e = frac(t / 26 + rnd(i, 4)); float s = 0.09f * sin(PI * e) * left; box(m, cos(a) * d, 0.2f + 2.6f * e, sin(a) * d, s, 0, 0, 0, s, 0, 0, 0, s, BLOOD, PINK, 1); }
    }

    /** Adrenaline Surge: the pulse itself races round you as a jagged line, the blood jumps in the legs, arrows of speed climb. */
    private void surge(MagicMesh m, float t, float dur, float r) {
        float in = ease(t / 6), left = 1 - smooth((t - dur + 10) / 10), b = heart(t * 1.7f);
        for (int ring = 0; ring < 2; ring++) {
            float rr = r * (ring == 0 ? 1.0f : 0.72f) * in, y = ring == 0 ? 0.75f : 0.35f, run = t * (ring == 0 ? 0.22f : -0.3f);
            for (int o = 0; o < 2; o++) {
                for (int i = 0; i <= 40; i++) {
                    float f = i / 40f, a = run + f * TAU * 0.92f, q = frac(f * 3);
                    float spike = q > 0.4f && q < 0.46f ? -0.25f : q >= 0.46f && q < 0.56f ? 0.8f : q >= 0.56f && q < 0.64f ? -0.4f : q > 0.8f && q < 0.9f ? 0.16f : 0;
                    m.point(cos(a) * rr, y + spike * (0.75f + 0.5f * b) * (ring == 0 ? 1 : 0.6f), sin(a) * rr, (o == 0 ? 0.13f : 0.05f) * left * (0.3f + 0.7f * f), alpha(o == 0 ? RED : HOT, left));
                }
                m.ribbon(RIBBON, false, 3, -t * 0.1f);
            }
        }
        for (int k = 0; k < 4; k++) arc(m, cos(k * TAU / 4 + 0.6f) * 0.55f, 0.05f, sin(k * TAU / 4 + 0.6f) * 0.55f, cos(k * TAU / 4 + 1.1f) * 0.75f, 1.3f, sin(k * TAU / 4 + 1.1f) * 0.75f, 7, 0.45f, 0.035f, (int) (t / 2) + k * 9, in, left * (0.5f + 0.5f * b), BLOOD, ORANGE, PALE);
        for (int i = 0, n = m.some(9, 6); i < n; i++) {
            float a = i * TAU / n + 0.3f, e = frac(t / 13 + rnd(i, 6)), y = 0.1f + 2.3f * e, d = r * 1.05f, s = 0.28f * sin(PI * e) * left, ex = -sin(a), ez = cos(a);
            for (int g = -1; g <= 1; g += 2) box(m, cos(a) * d + ex * g * s * 0.6f, y, sin(a) * d + ez * g * s * 0.6f, ex * s * 0.6f, -g * g * s * 0.6f * g, ez * s * 0.6f, 0, s * 0.22f, 0, cos(a) * 0.04f, 0, sin(a) * 0.04f, DEEP, HOT, left);
        }
        force(m, 0, 0.08f, 0, 0, 1, 0, r * 1.5f, (t % 16) / 12, BLOOD, ORANGE, 0.14f);
    }

    /** Second Wind: a deep breath is drawn in and let out: bands of wind wheel out to the party and climb, light green. */
    private void wind(MagicMesh m, float t, float dur, float r) {
        float in = clamp(t / 7), e = clamp((t - 6) / (dur - 10)), left = 1 - smooth((t - dur + 8) / 8);
        for (int k = 0, n = m.some(7, 5); k < n; k++) {
            float a = k * TAU / n, reach = in < 1 ? r * (1 - ease(in)) + 0.8f : mix(0.8f, r, ease(e));
            for (int o = 0; o < 2; o++) {
                for (int i = 0; i <= 14; i++) {
                    float f = i / 14f, b = a + f * 1.5f + t * 0.16f, q = reach * (0.55f + 0.45f * f), y = 0.15f + (k % 3) * 0.35f + 0.55f * f * f;
                    m.point(cos(b) * q, y, sin(b) * q, (o == 0 ? 0.34f : 0.11f) * sin(PI * clamp(f * 0.93f + 0.03f)) * left, alpha(o == 0 ? HEAL : WHITE, (0.3f + 0.7f * f) * left));
                }
                if (o == 0) m.blade(FLAME, false, 1.5f, -t * 0.2f, 0, 1, 0); else m.ribbon(RIBBON, false, 1, -t * 0.2f);
            }
        }
        swirl(m, 0.05f, 2.4f * ease(e), 1.0f, 0.55f, 3, t * 0.3f, 0.13f, HEAL, WHITE, left);
        force(m, 0, 0.1f, 0, 0, 1, 0, r * 1.1f, e, LEAF, HEAL, 0.14f);
        for (int i = 0, n = m.some(8, 5); i < n; i++) { float a = i * 2.39996f, q = 0.9f + (r - 0.9f) * rnd(i, 2) * ease(e), g = frac(t / 20 + rnd(i, 5)); plus(m, cos(a) * q, 0.3f + 2.0f * g, sin(a) * q, 0.24f * sin(PI * g) * ease(e), LEAF, HEAL, left); }
    }

    /** Titan Shockwave: two giant fists come down together before you, and the ground runs out in one great wave. */
    private void shockwave(MagicMesh m, float t, float dur, float r) {
        float down = clamp(t / 4.5f), e = clamp((t - 4.5f) / (dur - 4.5f)), gone = smooth((t - 13) / 7), s = 0.15f * ease(t / 2) * (1 - gone);
        float y = 3.4f * (1 - down * down) + 9 * s;
        if (s > 0.002f) for (int k = -1; k <= 1; k += 2) {
            PaintFigure.rest(); FIST.draw(m, 2.8f - 0.4f * (1 - down), y, k * 1.7f, s, PI / 2 - k * 0.5f, 0.95f, -99, 99, 0.1f, WHITE);
            for (int o = 0; o < 2; o++) { for (int i = 0; i <= 4; i++) { float f = i / 4f; m.point(2.6f - f * 1.4f, y + 0.4f + f * 2.6f, k * (1.7f - 0.7f + o * 1.4f), 0.2f * (1 - f) * (1 - e * 3), alpha(HOT, (1 - f) * (1 - clamp(e * 3)))); } m.ribbon(FLAME, false, 1, -t * 0.3f); }
        }
        if (e <= 0) return;
        bang(m, 2.6f, 0.3f, 0, 2.2f, e * 2, 12, 2, DEEP, PALE);
        force(m, 1.2f, 0.25f, 0, 0, 1, 0, r, e * 1.35f, DEEP, HOT, 0.55f);
        force(m, 1.2f, 0.25f, 0, 0, 1, 0, r * 0.7f, e * 1.35f - 0.15f, DEEP, ORANGE, 0.3f);
        float out = 1.2f + (r - 1.2f) * ease(e * 1.35f), up = sin(PI * clamp(e * 1.2f)), sh = 1 - smooth((e - 0.6f) / 0.4f);
        for (int i = 0, n = m.some(24, 14); i < n; i++) {
            float a = i * TAU / n;
            int kind = i % 3 == 0 ? 2 : i % 3 - 1;
            PaintFigure.rest(); PaintFigure.bend(kind, 0.9f * up, PI / 2 - a, 0.2f * (rnd(i, 1) - 0.5f) + (kind < 2 ? i : 0));
            RUBBLE.part(m, kind, 1.2f + cos(a) * out, (0.45f + 0.55f * rnd(i, 3)) * up, sin(a) * out, (kind == 2 ? 0.062f : 0.066f) * sh);
        }
        for (int i = 0, k = m.some(10, 6); i < k; i++) { float a = i * TAU / k + 0.3f, d = r * 0.9f * ease(e * 2); crack(m, 2.4f, 0, 2.4f + cos(a) * d * 0.8f, sin(a) * d, 0.35f, i + 40, 1 - smooth((e - 0.6f) / 0.4f)); }
        dust(m, 1.2f, 0, 0, out, e, 12, 0.8f, 31, t);
        chips(m, 2.4f, 0.2f, 0, 3.6f, 2.6f, e, 10, 0.05f, 13);
    }

    // ------------------------------------------------------------------ hits
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        float e = clamp(t / dur);
        switch (spell) {
            case 0 -> {                                                                 // Titan Strike: the punch goes through: rings stacked across, spikes, blocks
                float r = 2.6f * p;
                bang(m, 0, 0, 0, r, e * 1.2f, 16, 3, DEEP, HOT);
                force(m, 0, 0, 0, 1, 0.2f, 0, r, e * 1.3f, DEEP, HOT, 0.3f * p);
                force(m, 0, 0, 0, 0, 0.2f, 1, r * 0.85f, e * 1.3f - 0.12f, DEEP, ORANGE, 0.22f * p);
                force(m, 0, -0.85f, 0, 0, 1, 0, r * 1.1f, e * 1.2f, DEEP, ORANGE, 0.18f * p);
                chips(m, 0, -0.5f, 0, r, 3.0f, e, 10, 0.085f * p, 2);
            }
            case 1 -> {                                                                 // Bullet Fist: struck off the feet: an upward swing and a ring under them
                for (int k = 0; k < 4; k++) force(m, 0, -0.8f + 1.15f * k * p, 0, 0.12f, 1, 0, (2.5f - 0.35f * k) * p, (e - 0.1f * k) * 1.7f, DEEP, k % 2 == 0 ? PALE : HOT, 0.28f * p);
                for (int k = 0; k < 3; k++) {
                    float a = k * TAU / 3 + 0.4f, go = ease(t / (dur * 0.3f)), left = 1 - smooth((e - 0.45f) / 0.45f);
                    point3(m, cos(a) * 0.9f * p, -0.9f + 1.4f * go, sin(a) * 0.9f * p, cos(a) * 0.5f, 2.4f * p * go, sin(a) * 0.5f, 0.32f * p * left, 0.001f, 0.6f, 1, 4, k, DEEP, HOT, 1);
                }
                bang(m, 0, 0.1f, 0, 1.6f * p, e * 1.6f, 10, 7, DEEP, PALE);
                force(m, 0, -0.85f, 0, 0, 1, 0, 2.2f * p, e, DEEP, HOT, 0.2f);
                chips(m, 0, -0.9f, 0, 1.8f * p, 2.6f, e, 6, 0.06f, 8);
            }
            case 2 -> {                                                                 // Rapid Barrage: pressure marks; the last one is the heavy fist
                boolean last = p > 1.8f; float r = last ? 2.8f : 2.5f * p, left = 1 - smooth((e - 0.55f) / 0.45f), ex = m.eye(0), ey = m.eye(1), ez = m.eye(2), l = Math.max(0.01f, len(ex, ey, ez)), nx = ex / l, ny = ey / l, nz = ez / l;
                for (int k = 0; k < 3; k++) {                                           // three knuckle prints, side by side
                    float a = k * TAU / 3 + p * 3, q = 0.3f * r, x = cos(a) * q, y = sin(a) * q, born = e * 1.5f - 0.15f * k;
                    if (born <= 0) continue;
                    hoop(m, x, y, 0, nx, ny, nz, r * 0.4f * ease(born), 0.18f * left, 0.05f, k, 8, BLOOD, k == 0 ? HOT : RED, left);
                }
                bang(m, 0, 0, 0, r, e * 1.4f, last ? 16 : 9, (int) (p * 10), BLOOD, HOT);
                if (last) {
                    force(m, 0, 0, 0, nx, ny, nz, 3.0f, e * 1.2f, DEEP, HOT, 0.35f);
                    force(m, 0, -0.85f, 0, 0, 1, 0, 2.8f, e, DEEP, ORANGE, 0.22f);
                    PaintFigure.rest(); FIST.draw(m, 0, 2.9f - 1.9f * ease(e * 2.5f), 0, 0.165f * (1 - smooth((e - 0.6f) / 0.4f)), (float) Math.atan2(ex, ez) + PI, 1.3f, -99, 99, 0.1f, WHITE);
                }
            }
            case 3 -> { if (Math.abs(p - 0.8f) < 0.03f) condense(m, t, dur); else slug(m, t, dur, p); }
            case 4 -> snap(m, t, dur, p);
            case 6 -> {                                                                 // Tissue Mend: clean bands wind up round the body and a plus stands over it
                float left = 1 - smooth((e - 0.7f) / 0.3f), up = ease(e / 0.55f);
                for (int k = 0; k < 2; k++) {
                    for (int i = 0; i <= 28; i++) { float f = i / 28f * up, a = f * TAU * 2.1f + k * PI + t * 0.1f, q = (1.25f - 0.25f * e) * p; X[i] = cos(a) * q; Y[i] = -0.95f + f * 2.3f * p; Z[i] = sin(a) * q; m.point(X[i], Y[i], Z[i], 0.19f * p * clamp(i / 4f) * left, alpha(k == 0 ? CLOTH : HEAL, left)); }
                    m.blade(RIBBON, false, 3, 0, 0, 1, 0);
                }
                plus(m, 0, 1.85f * p + 0.2f * e, 0, 0.75f * p * ease(e * 2.2f), LEAF, HEAL, left);
                for (int i = 0, n = m.some(8, 4); i < n; i++) { float a = i * 2.39996f, g = frac(e * 1.5f + rnd(i, 2)); plus(m, cos(a) * 1.7f * p, -0.8f + 2.4f * g, sin(a) * 1.7f * p, 0.26f * sin(PI * g), LEAF, HEAL, left); }
                force(m, 0, -0.9f, 0, 0, 1, 0, 2.4f * p, e * 1.4f, LEAF, HEAL, 0.2f);
            }
            case 7 -> {
                if (p < 1) coil(m, t, dur, p);
                else {                                                                  // the landing: two hard rings off the ground and a wall of dust and blocks
                    force(m, 0, -0.7f, 0, 0, 1, 0, 3.6f, e * 1.25f, DEEP, HOT, 0.5f);
                    force(m, 0, 0.4f, 0, 0, 1, 0, 2.6f, e * 1.5f - 0.2f, DEEP, PALE, 0.3f);
                    for (int i = 0, n = m.some(14, 8); i < n; i++) { float a = i * TAU / n, g = clamp(e * 1.4f - 0.2f * rnd(i, 1)), q = 1.1f + 1.3f * ease(g); if (g > 0) FlowSoft.puff(m, cos(a) * q, -0.6f + 2.4f * ease(g) * rnd(i, 2), sin(a) * q, 0.6f + 0.6f * g, DUSK, DUST, 1 - g * g, i, t); }
                    chips(m, 0, -0.8f, 0, 2.6f, 3.0f, e, 10, 0.075f, 27);
                }
            }
            case 8 -> {
                if (p > 1.8f) { force(m, 0, -0.8f, 0, 0, 1, 0, 3.2f, e, DEEP, PALE, 0.3f); dust(m, 0, -0.95f, 0, 2.2f, e, 8, 0.55f, 50, t); for (int i = 0, n = m.some(8, 5); i < n; i++) { float a = i * TAU / n; point3(m, cos(a) * 1.5f, -0.95f, sin(a) * 1.5f, cos(a) * 0.35f, 1.5f * sin(PI * clamp(e * 1.4f)), sin(a) * 0.35f, 0.22f * (1 - e), 0.001f, 0.3f, 1, 4, i, DEEP, HOT, 1); } }
                else {                                                                  // the foe it reaches: thrown up with its head spinning
                    float left = 1 - smooth((e - 0.6f) / 0.4f);
                    bang(m, 0, -0.7f, 0, 1.6f, e * 2, 8, 4, DARK, ORANGE);
                    chips(m, 0, -0.9f, 0, 1.6f, 2.0f, e, 6, 0.065f, 17);
                    force(m, 0, -0.9f, 0, 0, 1, 0, 2.2f, e * 1.5f, DEEP, HOT, 0.22f);
                    hoop(m, 0, 1.55f, 0, 0.2f, 1, 0, 1.2f, 0.11f, 0.05f, t * 0.5f, 14, DEEP, HOT, left);
                    for (int k = 0; k < 4; k++) { float a = t * 0.55f + k * TAU / 4; star(m, cos(a) * 1.2f, 1.55f + 0.12f * sin(a * 2), sin(a) * 1.2f, m.eye(0), m.eye(1), m.eye(2), 0.5f * left, t * 0.2f, 0xFFB26A10, 0xFFFFD24A, 0xFFFFF2B0); }
                }
            }
            case 10 -> {                                                                // Flesh Regrowth, on each mended one: the body is built again, cube by cube, from the ground up
                float left = 1 - smooth((e - 0.72f) / 0.28f);
                for (int i = 0, n = m.some(30, 16); i < n; i++) {
                    float f = i / (float) n, born = clamp((e - f * 0.45f) / 0.2f), a = i * 2.39996f, far = (1 - ease(born)) * 1.6f * p, q = 0.85f * p + far, s = 0.17f * p * born * left;
                    if (born <= 0) continue;
                    box(m, cos(a + far) * q, -0.9f + f * 2.0f * p, sin(a + far) * q, s, 0, 0, 0, s, 0, 0, 0, s, i % 3 == 0 ? BLOOD : 0xFF7A3A20, i % 3 == 0 ? PINK : 0xFFF2C090, 1);
                }
                beat(m, 0, 1.85f * p + 0.1f, 0, 0.06f * p * ease(e * 2.5f) * (1 + 0.2f * heart(t)) * left, 1);
                swirl(m, -0.9f, 2.4f * p * ease(e * 1.4f), 1.1f * p, 0.7f * p, 3, t * 0.25f, 0.1f, RED, PINK, left);
                force(m, 0, -0.9f, 0, 0, 1, 0, 2.0f * p, e * 1.3f, BLOOD, PINK, 0.14f);
            }
            case 12 -> {                                                                // Pressure Point Jab: the points of the body light one after another and the lines between them
                float left = 1 - smooth((e - 0.65f) / 0.35f), ex = m.eye(0), ez = m.eye(2), l = Math.max(0.01f, len(ex, 0, ez)), ax = ez / l, az = -ex / l, fx = ex / l * 0.55f, fz = ez / l * 0.55f;
                for (int i = 0; i < 7; i++) {
                    float a = i * TAU / 7 + 0.4f, q = (i % 2 == 0 ? 1.7f : 1.1f) * p, born = clamp((t - i * 0.7f) / 3), x = cos(a) * q, y = sin(a) * q;
                    if (born <= 0) continue;
                    for (int k = 0; k <= 5; k++) { float f = k / 5f * born, j = (rnd(k, i) - 0.5f) * 0.3f * sin(PI * f); m.point(fx + ax * (x * f + j), y * f + j, fz + az * (x * f + j), 0.13f * left, alpha(RED, left)); }
                    m.ribbon(RIBBON, false, 1, -t * 0.1f);
                    point3(m, fx + ax * x, y, fz + az * x, 0, 0.26f * born * left, 0, 0.17f * born * left, 0.001f, 0.5f, 1, 4, t * 0.2f, DEEP, PALE, 1);
                    point3(m, fx + ax * x, y, fz + az * x, 0, -0.26f * born * left, 0, 0.17f * born * left, 0.001f, 0.5f, 1, 4, t * 0.2f, BLOOD, HOT, 1);
                }
                for (int k = 0; k < 2; k++) force(m, fx, 0, fz, fx, 0, fz, (1.7f - 0.3f * k) * p, e * 1.7f - 0.3f * k, BLOOD, PINK, 0.24f);
                force(m, 0, -0.9f, 0, 0, 1, 0, 1.8f * p, e * 1.5f, BLOOD, RED, 0.1f);
                for (int i = 0, n = m.some(8, 4); i < n; i++) { float a = i * 2.39996f, g = frac(e * 1.6f + rnd(i, 7)); m.streak(STREAK, false, cos(a) * 0.8f, 1.1f - 1.6f * g, sin(a) * 0.8f, 0, 0.6f, 0, 0.09f * sin(PI * g) * e, alpha(BLOOD, 0), BLOOD); }
            }
            default -> { return false; }
        }
        return true;
    }

    /** Body Compression, the barrel forming: blocks of the body's force are squeezed from all round into one dense block at the arm. */
    private void condense(MagicMesh m, float t, float dur) {
        float e = clamp(t / dur), out = 1 - smooth((e - 0.82f) / 0.18f);
        for (int i = 0, n = m.some(22, 12); i < n; i++) {
            float dy = 1 - 2 * (i + 0.5f) / n, w = (float) Math.sqrt(1 - dy * dy), a = i * 2.39996f + e * 2.2f, g = ease(e * 1.45f - 0.4f * rnd(i, 3)), q = mix(2.6f, 0.3f, g);
            float x = cos(a) * w * q, y = dy * q * 0.7f, z = sin(a) * w * q, sz = (0.24f - 0.1f * g) * out * smooth((len(m.eye(0) - x, m.eye(1) - y, m.eye(2) - z) - 0.8f) / 1.6f), c = cos(a) * sz, d = sin(a) * sz;
            if (sz < 0.01f) continue;
            box(m, x, y, z, c, 0, d, 0, sz, 0, -d, 0, c, i % 3 == 0 ? BLOOD : DEEP, i % 3 == 0 ? PINK : i % 3 == 1 ? ORANGE : HOT, 1);
            m.streak(STREAK, false, x, y, z, x * 0.45f * (1 - g), y * 0.45f * (1 - g), z * 0.45f * (1 - g), 0.12f * out, RED, alpha(RED, 0));
        }
        float core = 0.42f * ease(e * 1.3f) * (1 + 0.18f * sin(t * 2.2f)) * out, c = cos(t * 0.3f) * core, d = sin(t * 0.3f) * core;
        if (core > 0.02f) { box(m, 0, 0, 0, c, 0, d, 0, core, 0, -d, 0, c, DEEP, HOT, 1); m.light(0, 0, 0, core * 2.6f, ORANGE, 0.8f); }
        for (int k = 0; k < 3; k++) {
            float g = clamp(e * 1.6f - 0.22f * k), q = mix(2.5f, 0.7f, ease(g)), left = sin(PI * g);
            if (left > 0.03f) hoop(m, 0, 0, 0, k == 0 ? 0 : 1, k == 0 ? 1 : 0.15f, k == 2 ? 1.2f : 0, q, 0.15f * left, 0.08f, k - t * 0.1f, 20, DEEP, k == 1 ? HOT : ORANGE, left);
        }
    }

    /** Body Compression, a round that lands: the packed force bursts as an eight-beamed star, then breaks into its blocks. */
    private void slug(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), r = 1.7f + 1.1f * p, go = ease(e * 1.7f), left = 1 - smooth((e - 0.65f) / 0.35f), shoot = ease((t + 1) / 4);
        float ex = m.eye(0), ez = m.eye(2), l = Math.max(0.01f, len(ex, 0, ez)), fx = ex / l, fz = ez / l;
        for (int k = 0; k < 8; k++) {
            float a = k * TAU / 8 + 0.2f, c = cos(a), dx = fz * c, dy = sin(a), dz = -fx * c, from = r * (0.15f + 0.55f * go), length = r * (k % 2 == 0 ? 1.05f : 0.65f) * shoot, w = (0.34f + 0.14f * p) * left;
            point3(m, dx * from, dy * from, dz * from, dx * length, dy * length, dz * length, w, 0.001f, 0.25f, 1, 4, k, k % 2 == 0 ? DEEP : BLOOD, k % 2 == 0 ? HOT : ORANGE, 1);
        }
        for (int i = 0, n = m.some(18, 10); i < n; i++) {
            float dy = 1 - 2 * (i + 0.5f) / n, w = (float) Math.sqrt(1 - dy * dy), a = i * 2.39996f, far = 0.3f + r * go * (0.7f + 0.4f * rnd(i, 5)), s = (0.2f + 0.07f * p) * left, q = a + e * 5 * (rnd(i, 2) - 0.5f), c = cos(q) * s, d = sin(q) * s;
            box(m, cos(a) * w * far, dy * far * 0.75f + 0.3f - 0.9f * e * e, sin(a) * w * far, c, 0, d, 0, s, 0, -d, 0, c, i % 4 == 0 ? BLOOD : DEEP, i % 4 == 0 ? PALE : ORANGE, 1);
        }
        if (e < 0.4f) { float c = 0.75f * p * (1 - e / 0.4f) + 0.2f; box(m, 0, 0, 0, c, 0, c * 0.4f, 0, c, 0, -c * 0.4f, 0, c, HOT, PALE, 1); }
        force(m, 0, 0, 0, fx, 0, fz, r * 1.15f, e * 1.4f, DARK, HOT, 0.45f);
        force(m, 0, -0.8f, 0, 0, 1, 0, r, e * 1.5f - 0.1f, DEEP, PALE, 0.34f);
        m.light(0, 0, 0, r * 0.7f * (1 - e), ORANGE, 1 - e);
        for (int i = 0, n = m.some(7, 4); i < n; i++) { float a = i * 2.39996f, q = r * 0.6f * ease(e); steam(m, cos(a) * q, sin(a * 1.7f) * q * 0.5f, sin(a) * q, 0.8f, e, 0.34f + 0.25f * p, i + 3, t); }
    }

    /** Tendon Sever, on the legs: two great tendons drawn taut beside the foe to over its head, one red stroke parts them and the halves spring away. */
    private void snap(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), cut = clamp((t - 4) / 4), left = 1 - smooth((e - 0.75f) / 0.25f), grow = ease(t / 3), curl = ease((t - 5) / 7);
        float ex = m.eye(0), ez = m.eye(2), l = Math.max(0.01f, len(ex, 0, ez)), fx = ex / l, fz = ez / l, ax = fz, az = -fx;
        int n = m.some(16, 9);
        for (int k = -1; k <= 1; k += 2) for (int half = 0; half < 2; half++) {
            float end = half == 0 ? 3.0f * p : -0.95f, mid = 0.3f, away = half == 0 ? 1 : -0.3f;
            float tx = 0, ty = 0, tz = 0;
            for (int i = 0; i < n; i++) {
                float f = i / (n - 1f), f2 = f * f, q = k * (1.6f * p + curl * f2 * (half == 0 ? 0.75f : 0.6f) + 0.14f * curl * f * sin(f * 9));
                tx = X[i] = ax * q + fx * 0.2f; ty = Y[i] = mix(end, mid, f * (1 - 0.22f * curl)) + away * curl * f2 * 0.35f; tz = Z[i] = az * q + fz * 0.2f;
                W[i] = 0.2f * p * grow * left * (i == 0 || i == n - 1 ? 0.7f : 1 + 0.45f * f2 * f2 * f2);
            }
            if (left > 0.05f) stem(m, n, 6, 0xFF8A6A48, PALE, PALE, 0, 0);
            for (int q = -1; q <= 1; q += 2) { for (int i = 0; i < n; i++) m.point(X[i] + ax * q * W[i] * 0.45f + fx * W[i] * 1.05f, Y[i], Z[i] + az * q * W[i] * 0.45f + fz * W[i] * 1.05f, W[i] * 0.16f, alpha(0xFF9A6E44, left)); m.ribbon(RIBBON, false, 1, 0.3f); }    // the fibres in it
            if (cut > 0.2f) for (int j = -1; j <= 1; j++) point3(m, tx, ty, tz, ax * (j * 0.25f + k * 0.1f), (half == 0 ? -0.55f : 0.45f), az * (j * 0.25f + k * 0.1f), 0.14f * p * left, 0.001f, 0.2f, 1, 4, j, BLOOD, j == 0 ? PALE : RED, 1);
        }
        if (cut > 0) {                                                                  // the stroke: one level red cut across both, wider than the foe
            float left2 = 1 - smooth((t - 11) / 6), reach = clamp(cut * 2.2f);
            for (int o = 0; o < 2; o++) {
                for (int i = 0; i <= 12; i++) { float g = i / 12f, q = (g * reach - 0.5f) * 5.8f * p; m.point(ax * q + fx * 0.75f, -0.05f + 0.16f * (g * reach - 0.5f), az * q + fz * 0.75f, (o == 0 ? 0.46f : 0.15f) * sin(PI * clamp(g * 0.94f + 0.03f)) * left2, alpha(o == 0 ? RED : WHITE, left2)); }
                m.ribbon(RIBBON, false, 1, 0.3f);
            }
        }
        bang(m, fx * 0.5f, -0.05f, fz * 0.5f, 1.3f * p, (t - 5) / 8, 8, 6, BLOOD, PALE);
        force(m, 0, -0.9f, 0, 0, 1, 0, 2.8f * p, (t - 4) / 9, BLOOD, PINK, 0.24f);
        hoop(m, 0, -0.9f, 0, 0, 1, 0, 1.7f * p * ease(t / 5), 0.11f * left, 0.05f, 0, 18, DARK, RED, left);
        sparks(m, 0, 0.1f, 0, 2.4f * p, cut, 14, 3, PALE, RED);
    }

    /** Leg Spring, the take-off: the legs wound like a spring and let go: two coils of muscle round them shoot upward. */
    private void coil(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), press = smooth(t / 3), go = ease((t - 3) / 6), left = 1 - smooth((e - 0.62f) / 0.38f);
        float high = mix(1.5f, 0.55f, press) + 3.6f * go;
        int n = m.some(32, 18);
        for (int k = 0; k < 2; k++) {
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), a = f * TAU * 2.4f + k * PI, q = (1.15f - 0.35f * go * f) * (1 + 0.25f * press * (1 - go)); X[i] = cos(a) * q; Y[i] = -0.92f + f * high; Z[i] = sin(a) * q; }
            cord(m, n, 0.17f * left * ease(t / 2), k == 1, (t * 0.12f) % 1.2f);
        }
        for (int i = 0, q = m.some(9, 5); i < q; i++) { float a = i * TAU / q, g = frac(t / 7 + rnd(i, 1)); if (go > 0) m.streak(SPARK, true, cos(a) * 0.95f, -0.9f + high * g, sin(a) * 0.95f, 0, 1.3f, 0, 0.11f * left, alpha(ORANGE, 0), alpha(HOT, left)); }
        force(m, 0, -0.85f, 0, 0, 1, 0, 2.6f, (t - 2) / 9, DEEP, HOT, 0.22f);
        dust(m, 0, -0.95f, 0, 1.4f, (t - 2) / (dur - 2), 7, 0.45f, 60, t);
        for (int i = 0, q = m.some(7, 5); i < q; i++) { float a = i * TAU / q; crack(m, cos(a) * 0.3f, sin(a) * 0.3f, cos(a) * 1.8f * press, sin(a) * 1.8f * press, 0.18f, i + 70, 0); }
    }
}
