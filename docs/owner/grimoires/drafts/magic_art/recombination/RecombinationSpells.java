package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Recombination Magic (Henry Legolant): the Black Bulls' house taken apart and put together again. Blocky pieces of it, the orange light that joins them, dust. */
final class RecombinationSpells extends MagicArt {
    private static final String[] PAGES = {"mana_corkscrew", "bulwark", "room_swap", "raging_black_bull", "house_armour", "room_rebuild", "ultra_giant_bull", "plank_snare", "mana_rocket_punch", "mini_bull",
            "house_door_slam", "house_plank_volley", "house_stair_leap", "house_chimney_cannon", "house_trapdoor", "house_scaffold_span", "house_roof_slam", "house_hallway_maze", "house_collapse"};
    private static final int KIT = NAMES.length - 1;
    private static PaintFigure fig(String n) { return new PaintFigure("recombination_" + n, KIT); }
    private static final PaintFigure PLANKS = fig("planks"), COBBLE = fig("cobble"), BRICKS = fig("brickblock"), SHINGLE = fig("shingle"), LOG = fig("log"), PANE = fig("pane"), BOARD = fig("board"),
            DOOR = fig("door"), FRAME = fig("frame"), ROOF = fig("roof"), HOUSE = fig("house"), CHIMNEY = fig("chimney"), WALL = fig("wall"), FIST = fig("fist"), BULL = fig("bull"),
            SCAFFOLD = fig("scaffold"), STAIR = fig("stair"), LEAF = fig("leaf"), PANEL = fig("panel"), HORN = fig("horn"), HEART = fig("heart");
    private static final PaintFigure[] BITS = {PLANKS, COBBLE, BRICKS, SHINGLE, LOG, PANE};
    private static final float P = 1 / 16f;                                                   // one texture pixel in blocks at block size
    private static final int ORANGE = 0xFFFF8A20, GOLD = 0xFFFFC24A, HOT = 0xFFFFF0C8, DEEP = 0xFF8A2E06, DUST = 0xFF8C7458, PALE = 0xFFCDB894, NIGHT = 0xFF1C0E08;

    @Override String[] pages() { return PAGES; }

    // ------------------------------------------------------------------ parts of them all
    private static void put(MagicMesh m, PaintFigure f, float x, float y, float z, float s, float yaw, float tip) { PaintFigure.rest(); f.draw(m, x, y, z, s, yaw, tip, -999, 999, .1f, 0xFFFFFFFF); }
    /** A piece turned every way round its own middle (bend order: x, then y, then z). */
    private static void turned(MagicMesh m, PaintFigure f, float x, float y, float z, float s, float rx, float ry, float rz) { if (s <= .001f) return; PaintFigure.rest(); PaintFigure.bend(0, rx, ry, rz); f.part(m, 0, x, y, z, s); }
    /** A piece leant over in its own face ({@code roll}), then turned to {@code yaw}. */
    private static void lean(MagicMesh m, PaintFigure f, float x, float y, float z, float s, float yaw, float roll) { if (s <= .001f) return; PaintFigure.rest(); PaintFigure.bend(0, 0, 0, roll); f.draw(m, x, y, z, s, yaw, 0, -999, 999, .1f, 0xFFFFFFFF); }
    /** A loose block of the house, i picks which; {@code s} 8 = a block's edge is one block. */
    private static void bit(MagicMesh m, int i, float x, float y, float z, float s, float spin) { turned(m, BITS[Math.floorMod(i, BITS.length)], x, y, z, s * P * .25f, spin + i, spin * .7f + i * 2.4f, spin * .45f); }

    /** Blocks thrown out from a point that fall and lie on the ground; {@code t} ticks since, gone after {@code last}. */
    private static void debris(MagicMesh m, float x, float y, float z, float ground, float speed, float up, float t, float last, int n, int salt, float s) {
        if (t <= 0 || t >= last) return;
        float left = clamp((last - t) / 5);
        for (int i = 0, k = m.some(n, n / 3 + 1); i < k; i++) {
            float a = i * 2.39996f + salt, v = speed * (.4f + .7f * rnd(i, salt)), vy = up * (.35f + .8f * rnd(i, salt + 1)), Y = y + vy * t - .035f * t * t, d = v * t, sp = t * (.25f + .3f * rnd(i, 3));
            if (Y < ground) { float land = (vy + (float) Math.sqrt(vy * vy + .14f * Math.max(0, y - ground))) / .07f; Y = ground; d = v * land; sp = land * (.25f + .3f * rnd(i, 3)); }
            bit(m, i + salt, x + cos(a) * d, Y + s * .2f, z + sin(a) * d, s * (.6f + .6f * rnd(i, salt + 2)) * left, sp);
        }
    }
    /** A ring of dust rolling out over the ground at height y. */
    private static void dust(MagicMesh m, float x, float y, float z, float r, float t, float last, float size, int n, int salt) {
        float e = t / last; if (e <= 0 || e >= 1) return;
        for (int i = 0, k = m.some(n, n / 2 + 1); i < k; i++) { float a = i * PI * 2 / k + salt, d = r * ease(e) * (.75f + .35f * rnd(i, salt)); FlowSoft.puff(m, x + cos(a) * d, y + size * .35f, z + sin(a) * d, size * (.5f + .8f * e), DUST, PALE, .85f * (1 - e), i + salt, t); }
    }
    /** The moment two pieces lock: a square frame of orange light that shrinks onto them, and a white spark. */
    private static void snap(MagicMesh m, float x, float y, float z, float r, float k) {
        if (k <= 0 || k >= 1) return;
        float q = r * (1.9f - .9f * ease(k)), a = 1 - k * k, fx = m.eye(0) - x, fy = m.eye(1) - y, fz = m.eye(2) - z, h = Math.max(.01f, len(fx, 0, fz)), l = Math.max(.01f, len(fx, fy, fz));
        float rx = fz / h, rz = -fx / h, ux = fy * rz / l, uy = (fz * rx - fx * rz) / l, uz = -fy * rx / l;    // the frame is turned to whoever looks
        for (int i = 0; i < 4; i++) {
            float g = PI / 4 + i * PI / 2 + k * .8f, c = cos(g) * q, sn = sin(g) * q, c1 = cos(g + PI / 2) * q, s1 = sin(g + PI / 2) * q;
            m.point(x + rx * c + ux * sn, y + uy * sn, z + rz * c + uz * sn, r * .1f, alpha(ORANGE, a)); m.point(x + rx * c1 + ux * s1, y + uy * s1, z + rz * c1 + uz * s1, r * .1f, alpha(ORANGE, a)); m.ribbon(RIBBON, false, 0, .5f);
        }
        m.sprite(SPARK, true, x, y, z, r * 1.2f * (1 - k), k * 2, alpha(HOT, a));
    }
    /** A line of the builder's plan, lying on the ground. */
    private static void line(MagicMesh m, float x0, float z0, float x1, float z1, float y, float wide, float left) {
        float dx = x1 - x0, dz = z1 - z0, l = Math.max(.001f, len(dx, 0, dz)), sx = -dz / l, sz = dx / l;
        m.point(x0, y, z0, wide, alpha(ORANGE, left)); m.point(x1, y, z1, wide, alpha(ORANGE, left)); m.blade(RIBBON, false, 0, .5f, sx, 0, sz);
        m.point(x0, y + .01f, z0, wide * .35f, alpha(HOT, left)); m.point(x1, y + .01f, z1, wide * .35f, alpha(HOT, left)); m.blade(RIBBON, true, 0, .5f, sx, 0, sz);
    }
    /** A square of the plan round x, z, turned by a. */
    private static void square(MagicMesh m, float x, float z, float half, float a, float y, float wide, float left) {
        if (left < .03f || half < .05f) return;
        float c = cos(a) * half, s = sin(a) * half;
        line(m, x + c - s, z + s + c, x - c - s, z - s + c, y, wide, left); line(m, x - c - s, z - s + c, x - c + s, z - s - c, y, wide, left);
        line(m, x - c + s, z - s - c, x + c + s, z + s - c, y, wide, left); line(m, x + c + s, z + s - c, x + c - s, z + s + c, y, wide, left);
    }
    /** A thick bar of magic from one place to another: orange skin, gold, a white heart. */
    private static void beam(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float r, float t, float left) {
        if (left < .03f || r < .01f) return;
        float dx = x1 - x0, dy = y1 - y0, dz = z1 - z0, l = len(dx, dy, dz);
        for (int k = 0; k < 3; k++) {
            float w = r * (k == 0 ? 1 : k == 1 ? .66f : .3f); int c = alpha(k == 0 ? ORANGE : k == 1 ? GOLD : HOT, left);
            m.ring(0, w * .35f, c); m.ring(l * .08f, w * (1 + .12f * sin(t * 1.7f)), c); m.ring(l * .5f, w * (.9f + .1f * sin(t * 2.3f + 2)), c); m.ring(l * .94f, w, c); m.ring(l, w * .2f, c);
            m.turned(k == 2 ? SOFT : STREAK, k != 0, x0, y0, z0, dx, dy, dz, 10, 3, l * .16f, -t * .22f, t * .11f * (k + 1), 0, k == 2 ? CORE : EVEN);
        }
    }

    // ------------------------------------------------------------------ casts
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        float fade = clamp((dur - t) / 5);
        if (spell == 0) return corkscrew(m, t, dur, len, fade);
        if (spell == 8) { if (len < 2.5f) impact(m, t, dur, p); else fist(m, t, dur, len, fade); return true; }
        if (spell == 9) return miniBull(m, t, dur, len);
        if (spell == 10) return door(m, t, dur, len);
        if (spell == 11) return plank(m, t, dur, len, fade);
        if (spell == 13) return chimney(m, t, dur, len, fade);
        return false;
    }

    /** A drill of compressed mana: a fat spinning cone with bright flutes, house blocks wound round its wake. */
    private boolean corkscrew(MagicMesh m, float t, float dur, float len, float fade) {
        float head = Math.min(len, 2.6f + 1.7f * t), grow = ease(t / 3), R = 1.15f * grow * (.4f + .6f * fade), back = Math.max(.8f, head - 3.4f), spin = t * 1.3f, side = 1.25f * (1 - smooth((head - 4) / 10));
        profile(); turn(0, R * .25f, DEEP, ORANGE); turn(.5f, R, DEEP, 0xFFFFA030); turn(1.6f, R * .62f, 0xFFB04A08, GOLD); turn(3.6f, 0, ORANGE, HOT);
        lathe(m, back, 0, side, 1, 0, 0, 10, spin, fade);
        for (int k = 0; k < 4; k++) {                                                       // the dark blades at the foot of the bit
            float a = spin + k * PI / 2;
            for (int i = 0; i <= 6; i++) { float f = i / 6f, g = a - f * 1.3f, r = R * (.15f + 1.25f * f); m.point(back - .05f - f * .3f, sin(g) * r, side + cos(g) * r, .34f * (1 - f) + .03f, alpha(f > .6f ? ORANGE : DEEP, fade)); }
            m.ribbon(RIBBON, false, 0, .5f);
        }
        for (int k = 0; k < 3; k++) {                                                       // the flutes wound round the point
            for (int i = 0; i <= 14; i++) { float f = i / 14f, a = -spin * 1.2f + k * PI * 2 / 3 + f * 6, r = R * 1.18f * (1 - f) + .04f; m.point(back + .2f + f * 3.5f, sin(a) * r, side + cos(a) * r, .2f * (1 - f * .7f), alpha(k == 0 ? HOT : GOLD, fade)); }
            m.ribbon(RIBBON, true, 0, .5f);
        }
        for (int k = 0; k < 2; k++) {                                                       // the screw it leaves behind, the whole lane
            for (int i = 0; i <= 48; i++) { float x = mix(.9f, Math.max(1, back + .6f), i / 48f), a = x * 1.5f - spin + k * PI, r = (.45f + .75f * clamp((x - 1) / 3)) * (.6f + .4f * fade); m.point(x, sin(a) * r, side + cos(a) * r, .22f * fade * clamp((x - .6f) / 1.5f), alpha(k == 0 ? ORANGE : GOLD, .9f * fade)); }
            m.ribbon(RIBBON, false, 0, .5f);
        }
        for (int i = 0, n = m.some(26, 10); i < n; i++) {                                    // blocks caught in the screw
            float x = 1.8f + i * (len - 2) / n; if (x > back) continue;
            float a = x * 1.5f - spin + i % 2 * PI + .7f, out = 1.15f + .5f * clamp((t - x / 1.7f) / 8);
            bit(m, i, x, sin(a) * out, side + cos(a) * out, 3.4f * fade, t * .6f);
        }
        float arms = clamp(t / 2) * (1 - smooth((t - 7) / 6));
        for (int k = 0; k < 3 && arms > 0; k++) {                                             // the screw's thread thrown wide at the hand
            for (int i = 0; i <= 14; i++) { float f = i / 14f, a = spin + k * PI * 2 / 3 - f * 3.4f, q = .5f + 2.1f * f; m.point(2.4f + f * .8f, sin(a) * q, side + cos(a) * q, .3f * (1 - f) + .02f, alpha(i < 6 ? GOLD : ORANGE, arms * (1 - f * .6f))); }
            m.ribbon(RIBBON, false, 0, .5f);
        }
        m.wave(2.2f, 0, side, 1, 0, 0, 2.6f, t / 8, GOLD);
        m.wave(head, 0, side, 1, 0, 0, 1.6f, frac(t / 4), alpha(ORANGE, fade));
        m.light(head, 0, side, 1.2f, GOLD, .7f * fade);
        return true;
    }

    /** The fist of the hideout: a great brick fist on a wrist of house, flying on a tail of mana. */
    private void fist(MagicMesh m, float t, float dur, float len, float fade) {
        float x = Math.min(len, 3 + 2.2f * t), k = ease(t / 2), side = 1.9f - .7f * smooth((x - 3) / 18), s = .175f * (.6f + .4f * k);
        float bob = .45f + .08f * sin(t * 2);
        put(m, FIST, x, bob, side, s * (.5f + .5f * fade), PI / 2 - .7f, .08f * sin(t * 1.3f));
        float tail = x - 2.4f, far = Math.max(.6f, tail - 7);
        for (int i = 0; i < 9; i++) {                                                        // the jets
            float a = i * PI * 2 / 9 + t * .35f, r = 1.45f + .45f * rnd(i, 4), l = (i % 3 == 0 ? 5 : 2 + 2.5f * rnd(i, (int) t)) * (.4f + .6f * k), e = Math.max(.6f, tail - l);
            m.point(tail, bob + sin(a) * r, side + cos(a) * r, .04f, alpha(i % 3 == 0 ? GOLD : ORANGE, fade)); m.point(mix(tail, e, .5f), bob + sin(a) * r * 1.3f, side + cos(a) * r * 1.3f, i % 3 == 0 ? .32f : .18f, alpha(ORANGE, fade * .9f)); m.point(e, bob + sin(a) * r * 1.6f, side + cos(a) * r * 1.6f, .02f, alpha(DEEP, 0));
            m.ribbon(FLAME, false, 1.4f, -t * .2f);
        }
        m.light(tail - .4f, bob, side, .7f, ORANGE, .7f * fade);
        snap(m, x - .4f, bob, side, 1.5f, frac(t / 5) * .6f);
        for (int w = -1; w <= 1; w += 2) {                                                   // the two streams it leaves, the whole way
            for (int i = 0; i <= 24; i++) { float f = i / 24f, X = mix(1.6f, Math.max(1.8f, tail), f), a = w * (X * .55f - t * .8f); m.point(X, bob + sin(a) * .7f * (1 - f * .3f), side * clamp(.45f + f) + cos(a) * .9f, .24f * fade * clamp(f * 3), alpha(w < 0 ? ORANGE : GOLD, fade * (.35f + .65f * f))); }
            m.ribbon(RIBBON, false, 0, .5f);
        }
        for (int i = 0; i < 3; i++) { float w = tail - 1.2f - i * 2.2f; if (w > 1) m.wave(w, bob, side * (1 - i * .2f), 1, 0, 0, 1.5f + i * .45f, frac(t / 5 + i * .3f), alpha(GOLD, fade)); }
        m.wave(1.8f, 0, 1.2f, 1, 0, 0, 2.4f, t / 9, HOT);
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float at = frac(rnd(i, 7) + t * .07f); float X = mix(far + .5f, tail, at); if (X > 1.6f) bit(m, i, X, bob + (rnd(i, 8) - .5f) * 2.4f - (1 - at), side + (rnd(i, 9) - .5f) * 2.6f, 3 * fade * at, t); }
    }
    /** Where the fist ends: it breaks apart in a square burst of bricks. */
    private void impact(MagicMesh m, float t, float dur, float p) {
        float e = t / dur, q = Math.max(1, p);
        m.light(0, 0, 0, 2.4f * q * (1 - e), ORANGE, 1 - e);
        m.wave(0, 0, 0, 1, 0, 0, 2.4f * q, e * 1.4f, HOT);
        m.wave(0, 0, 0, 0, 0, 1, 1.8f * q, e * 1.8f, ORANGE);
        for (int i = 0, n = m.some(12, 6); i < n; i++) {
            float wx = way(i, 12, 0), wy = way(i, 12, 1), wz = way(i, 12, 2), a = .3f, b = a + 2.9f * q * ease(t / 6);
            m.streak(SPARK, false, wx * a, wy * a, wz * a, wx * b, wy * b, wz * b, .3f * (1 - e), alpha(ORANGE, 1 - e), alpha(HOT, 1 - e));
        }
        for (int i = 0, n = m.some(22, 9); i < n; i++) {
            float d = (.4f + 1.5f * rnd(i, 2)) * q * ease(t / 9);
            bit(m, i % 3 == 0 ? 1 : 2, way(i, 22, 0) * d, way(i, 22, 1) * d, way(i, 22, 2) * d, 3.6f * (1 - smooth((e - .6f) / .4f)), t * .5f);
        }
    }

    /** A little bull built of the house, charging with its head down; it breaks into its boards at the end of the run. */
    private boolean miniBull(MagicMesh m, float t, float dur, float len) {
        float run = clamp((t - 1) / 10), x = mix(3f, Math.max(3.5f, len), run), y = -.6f, z = 1.6f - .9f * run, s = .11f * (.45f + .55f * ease(t / 2.5f)), gait = sin(t * 2.1f), gone = dur - 5;
        if (t < gone) {
            PaintFigure.rest();
            PaintFigure.bend(1, .28f + .08f * gait, 0, 0);
            for (int j = 0; j < 4; j++) PaintFigure.bend(2 + j, (j < 2 ? 1 : -1) * (j % 2 == 0 ? .75f : -.45f) * gait, 0, 0);
            PaintFigure.bend(6, -.5f - .4f * gait, 0, 0);
            BULL.draw(m, x, y + Math.abs(gait) * .18f, z, s, PI / 2, .07f * gait, -999, 999, .1f, 0xFFFFFFFF);
            for (int k = -1; k <= 1; k += 2) {                                              // the wind of the charge off its horns
                for (int i = 0; i <= 8; i++) { float f = i / 8f, X = Math.max(1.2f, x + 1 - f * 5.5f); m.point(X, y + 3.1f - f * .5f, z + k * (1.8f + f * .9f), .26f * (1 - f) * clamp(t / 2), alpha(i < 3 ? HOT : ORANGE, 1 - f)); }
                m.ribbon(RIBBON, false, 1, t * .2f);
            }
        }
        debris(m, x + .5f, y + 1.2f, z, y, .32f, .35f, t - gone + 1, 7, 22, 3, 6);
        ripple(m, x + 1.4f, y + 1.2f, z, 1, 0, 0, 2.8f, (t - gone + 1) / 6, GOLD);
        for (int i = 0, n = m.some(10, 5); i < n; i++) {                                      // the dust under its hooves
            float born = 1 + i, age = t - born; if (age < 0 || age > 9) continue;
            float X = mix(3f, Math.max(3.5f, len), clamp((born - 1) / 10)) - 1;
            FlowSoft.puff(m, X, y + .35f + age * .05f, (i % 2 * 2 - 1) * (.9f + age * .09f), .35f + age * .09f, DUST, PALE, .9f * (1 - age / 9), i, t);
        }
        m.wave(2.6f, y + 1, 0, 1, 0, 0, 2.2f, t / 7, GOLD);
        return true;
    }

    /** A door of the house out of nowhere: it swings shut hard and the air it moves hits the cone. */
    private boolean door(MagicMesh m, float t, float dur, float len) {
        float s = .1f * (.5f + .5f * ease(t / 1.5f)), x = 2.7f, ground = -1.6f, half = 8 * s, shut = smooth((t - 1) / 2.5f), open = 1.9f * (1 - shut), fade = clamp((dur - t) / 3);
        float yaw = PI / 2 + open, grow = .4f + .6f * fade;
        put(m, FRAME, x, ground - 1.6f * (1 - fade), half, s, PI / 2, 0);
        put(m, DOOR, x, ground - 1.6f * (1 - fade), half, s, yaw, 0);
        if (open > .05f) for (int i = 0; i < 3; i++) {                                          // the arc the door sweeps
            float h = ground + .6f + i * 1.2f;
            for (int k = 0; k <= 8; k++) { float a = PI / 2 + mix(open, 1.9f, k / 8f * .9f); m.point(x + cos(a) * 16 * s, h, half - sin(a) * 16 * s, .2f * (1 - k / 9f), alpha(GOLD, shut * (1 - k / 9f))); }
            m.ribbon(RIBBON, false, 1, 0);
        }
        float e = t - 3.5f;
        if (e > 0) {
            float f = e / (dur - 3.5f), far = x + .3f + (Math.max(4, len) - x) * ease(f * 1.3f);
            m.light(x + .2f, 0, 0, 2.2f * (1 - f), ORANGE, 1 - f);
            for (int w = 0; w < 3; w++) {                                                    // walls of pushed air, shaped like the door
                float X = x + .3f + (far - x - .3f) * (1 - w * .28f), wide = 1.7f + (X - x) * .9f, high = 3.4f + (X - x) * .2f, a = (1 - f) * (1 - w * .25f);
                m.point(X - .5f, ground + .1f, -wide, .05f, alpha(GOLD, a)); m.point(X - .1f, high * .8f, -wide * .75f, .28f * a, alpha(HOT, a)); m.point(X, high, 0, .34f * a, alpha(HOT, a)); m.point(X - .1f, high * .8f, wide * .75f, .28f * a, alpha(HOT, a)); m.point(X - .5f, ground + .1f, wide, .05f, alpha(GOLD, a));
                m.ribbon(RIBBON, false, 1, -t * .2f);
            }
            for (int i = 0, n = m.some(20, 8); i < n; i++) {                                   // splinters flung through the cone
                float a = (rnd(i, 1) - .5f) * 2.1f, d = (far - x) * (.45f + .6f * rnd(i, 2)), y = (rnd(i, 3) - .45f) * 2.2f - .06f * e * e * rnd(i, 4);
                turned(m, i % 3 == 0 ? BOARD : BITS[i % 2 == 0 ? 0 : 4], x + cos(a) * d, Math.max(ground + .2f, y), sin(a) * d, (i % 3 == 0 ? 1.1f : 1.2f) * P * fade, t * .8f + i, t * .6f + i * 2, i);
            }
            dust(m, x + .6f, ground, 0, 2.6f, e, dur - 3.5f, .7f, 8, 3);
        }
        return true;
    }

    /** One of three: a long board torn from the wall, spinning flat like a thrown axe. */
    private boolean plank(MagicMesh m, float t, float dur, float len, float fade) {
        float run = clamp(t / 9), x = mix(2.2f, len, run), y = .55f + .3f * sin(PI * run), spin = t * 1.3f, sz = .17f * fade, half = 15 * sz;
        for (int j = -1; j <= 1; j++) {                                                       // the three of the fan, the middle one ahead
            float X = x - Math.abs(j) * .8f, z = j * (.5f + .2f * X), turn = spin + j * 2.1f;
            turned(m, BOARD, X, y, z, sz * (j == 0 ? 1 : .85f), 0, 1f, turn);
            turned(m, SHINGLE, X - 1.6f, y + .35f * sin(t + j), z + .4f * cos(t * 1.3f), 1.3f * P * fade, t, t * 1.4f, j);
            float back = Math.max(1.4f, X - 6);                                               // its lane
            m.point(back, y - .1f, j * (.5f + .2f * back), .04f, alpha(DEEP, 0)); m.point(mix(back, X, .6f), y - .1f, mix(j * (.5f + .2f * back), z, .6f), .3f * fade, alpha(ORANGE, fade * .85f)); m.point(X, y - .1f, z, .55f * fade, alpha(GOLD, fade * .9f)); m.ribbon(RIBBON, false, 0, .5f);
            for (int k = -1; k <= 1; k += 2) {                                                // the ends of each board draw two screws of light
                for (int i = 0; i <= 10; i++) { float f = i / 10f, a = turn - f * 3.6f, rr = half * (j == 0 ? 1 : .85f) * (1 - f * .4f); m.point(X - f * Math.min(3f, X - 1.4f) + k * cos(a) * cos(1f) * rr, y + k * sin(a) * rr, z - k * cos(a) * sin(1f) * rr, .3f * (1 - f) * fade, alpha(i < 3 ? HOT : ORANGE, fade * (1 - f * .8f))); }
                m.ribbon(RIBBON, false, 0, .5f);
            }
        }
        m.wave(1.9f, 0, 0, 1, 0, 0, 1.3f, t / 6, GOLD);
        debris(m, 2.2f, -.2f, 0, -1.6f, .16f, .2f, t, 11, 6, 5, 3);
        float hit = t - 9;
        if (hit > 0) for (int j = -1; j <= 1; j++) { float X = x - Math.abs(j) * .8f, z = j * (.5f + .2f * X); snap(m, X, y, z, 1.5f, hit / 5); debris(m, X, y, z, -1.6f, .22f, .25f, hit, dur - 9, 5, 9 + j, 4.5f); }
        return true;
    }

    /** A chimney of the house tipped on its side over the shoulder, firing a beam of mana. */
    private boolean chimney(MagicMesh m, float t, float dur, float len, float fade) {
        float s = .09f * (.4f + .6f * ease(t / 2)) * (.4f + .6f * fade), kick = .5f * (float) Math.exp(-Math.max(0, t - 2) * .5f) * clamp(t - 1), x = .7f - kick, y = .2f, z = 1.7f, mouth = x + 36 * s;
        turned(m, CHIMNEY, x, y, z, s, 0, 0, -PI / 2);
        float on = smooth((t - 1) / 2) * clamp((dur - t) / 5);
        beam(m, mouth - .2f, y, z, len, 0, 0, .95f * on, t, on);
        for (int k = 0; k < 2; k++) {                                                         // smoke wound round the beam
            for (int i = 0; i <= 30; i++) { float f = i / 30f, a = f * 17 - t * .9f + k * PI, r = (1.1f + .3f * f) * on; m.point(mix(mouth, len, f), mix(y, 0, f) + sin(a) * r, mix(z, 0, f) + cos(a) * r, .13f * on, alpha(PALE, on * .85f)); }
            m.ribbon(SMOKE, false, 4, -t * .1f);
        }
        for (int i = 0; i < 4; i++) { float f = frac(i * .25f + t * .09f); m.wave(mix(mouth, len, f), mix(y, 0, f), mix(z, 0, f), len, 0, -z, 1.7f, .35f + f * .3f, alpha(GOLD, on)); }
        m.light(mouth, y, z, 1.5f, GOLD, on);
        for (int i = 0, n = m.some(8, 4); i < n; i++) { float age = t - 1 - i * .8f; if (age < 0 || age > 9) continue; FlowSoft.puff(m, x - .1f - age * .1f, y + .4f + age * .2f, z + (rnd(i, 2) - .5f) * 1.2f, .3f + age * .08f, 0xFF4A423C, 0xFFB8ACA0, .9f * (1 - age / 9), i, t); }
        float hit = t - 2;
        if (hit > 0) { snap(m, len, 0, 0, 1.6f, hit / 6); debris(m, len, 0, 0, -1.6f, .3f, .4f, hit, dur - 2, 16, 4, 5.5f); m.wave(len, 0, 0, 1, 0, 0, 2.6f, hit / 9, ORANGE); }
        return true;
    }

    // ------------------------------------------------------------------ on the ground
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        float fade = clamp((dur - t) / 8);
        switch (spell) {
            case 1 -> bulwark(m, t, dur, r);
            case 2 -> roomSwap(m, t, dur, r);
            case 3 -> bullRises(m, t, dur, r);
            case 4 -> armourFloor(m, t, dur, r, fade);
            case 5 -> rebuildFloor(m, t, dur, r, fade);
            case 6 -> ultra(m, t, dur, r, fade);
            case 7 -> snare(m, t, dur, r);
            case 12 -> stairs(m, t, dur);
            case 14 -> trapdoor(m, t, dur, r);
            case 15 -> scaffold(m, t, dur, r, fade);
            case 16 -> roof(m, t, dur, r, fade);
            case 17 -> maze(m, t, dur, r, fade);
            case 18 -> collapse(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }

    /** Walls of the house fold up out of the ground, one after the other, into a ring. */
    private void bulwark(MagicMesh m, float t, float dur, float r) {
        float out = r + .1f, sink = smooth((t - dur + 10) / 10);
        int n = 18; float s = 2 * PI * out / n / 30 * 1.02f;
        float ex = m.eye(0), ez = m.eye(2), el = Math.max(.01f, len(ex, 0, ez)), outside = clamp((el - out * .6f) / (out * .4f));
        for (int i = 0, k = n; i < k; i++) {
            float a = i * PI * 2 / n, born = i * .55f, up = ease((t - born) / 6), x = cos(a) * out, z = sin(a) * out;
            if (t < born) continue;
            float low = .72f * outside * smooth(((x * ex + z * ez) / (out * el) - .25f) / .55f);
            put(m, WALL, x, -Math.max(sink, low * up) * 34 * s + .02f, z, s, PI / 2 - a, PI / 2 * (1 - up) - (up >= 1 ? .06f * (float) Math.exp(-(t - born - 6) * .5f) * sin((t - born - 6) * 1.5f) : 0));
            float land = t - born - 5;
            if (land > 0) dust(m, x, 0, z, .8f, land, 9, .45f, 3, i);
        }
        float glow = (1 - smooth((t - 24) / 14)) * clamp(t / 3);
        square(m, 0, 0, out * .72f, PI / 4 + t * .03f, .04f, .09f, glow);
        for (int i = 0; i < 8; i++) { float a = i * PI / 4; line(m, cos(a) * r * .35f, sin(a) * r * .35f, cos(a) * r * .9f, sin(a) * r * .9f, .05f, .06f, glow); }
        ripple(m, 0, .1f, 0, 0, 1, 0, r * 1.5f, (t - 10) / 14, GOLD);
    }

    /** A room changes places: four walls and a roof clap round the spot, the whole room turns, then flies apart. */
    private void roomSwap(MagicMesh m, float t, float dur, float r) {
        float in = ease(t / 6), away = smooth((t - dur + 9) / 9), turn = t * .05f + 1.6f * smooth((t - 7) / 10), s = r * .026f, d = r * .76f + (1 - in) * 1.6f + away * 2.4f;
        for (int i = 0; i < 4; i++) {
            float a = turn + i * PI / 2, x = cos(a) * d, z = sin(a) * d;
            put(m, PANEL, x, away * 1.2f, z, s, PI / 2 - a, away * .9f + (1 - in) * .6f);
        }
        float high = mix(5.2f, 2.35f, ease(t / 7)) + away * 3.5f;
        put(m, ROOF, 0, high + .15f, 0, r * 1.8f / 50 * (1 - .4f * away), turn, 0);
        square(m, 0, 0, r * .95f, turn, .05f, .1f, 1 - away);
        for (int k = 0; k < 2; k++) {                                                             // the two arrows of the swap, chasing each other
            float a0 = t * .42f + k * PI;
            for (int i = 0; i <= 12; i++) { float a = a0 - 2.3f * (1 - i / 12f); m.point(cos(a) * r * 1.35f, 1.15f, sin(a) * r * 1.35f, .03f + .2f * i / 12f, alpha(i > 9 ? HOT : ORANGE, (1 - away) * i / 12f)); }
            m.ribbon(RIBBON, false, 0, .5f);
            float c = cos(a0), sn = sin(a0), x = c * r * 1.35f, z = sn * r * 1.35f;
            m.point(x + c * .38f, 1.15f, z + sn * .38f, .02f, alpha(GOLD, 1 - away)); m.point(x - sn * .65f, 1.15f, z + c * .65f, .05f, alpha(HOT, 1 - away)); m.ribbon(RIBBON, false, 0, .5f);
            m.point(x - c * .38f, 1.15f, z - sn * .38f, .02f, alpha(GOLD, 1 - away)); m.point(x - sn * .65f, 1.15f, z + c * .65f, .05f, alpha(HOT, 1 - away)); m.ribbon(RIBBON, false, 0, .5f);
        }
        snap(m, 0, 1.2f, 0, r * .7f, (t - 7) / 7);
        dust(m, 0, 0, 0, r * 1.4f, t - 6, 16, .6f, 8, 1);
        debris(m, 0, 1.4f, 0, 0, .2f, .25f, t - dur + 9, 9, 10, 6, 4.5f);
    }

    /** The house rises into a giant: two great horns break out of the ground, rooms and roofs stream up into the middle, the ground shakes. */
    private void bullRises(MagicMesh m, float t, float dur, float r) {
        float up = ease(t / 14), sink = smooth((t - dur + 14) / 14), s = r / 40;
        for (int k = -1; k <= 1; k += 2) {
            float z = k * (r + .6f), y = -(1 - up + sink) * 62 * s;
            put(m, HORN, 0, y, z, s, k < 0 ? -PI / 2 : PI / 2, 0);             // the tips bend toward each other
            dust(m, 0, 0, z, 2, t, 18, .9f, 7, k + 2);
            dust(m, 0, 0, z, 1.6f, t - dur + 14, 14, .7f, 5, k + 7);
        }
        for (int i = 0, n = m.some(30, 12); i < n; i++) {                                        // the pieces of the house flying home
            float born = i * .55f, e = (t - born) / 17; if (e <= 0 || e >= 1) continue;
            float a = i * 2.39996f + e * 3.2f, d = mix(r * 1.55f, .4f, smooth(e)), y = mix(.2f, 2 + 5 * rnd(i, 2), e) + 1.4f * sin(PI * e), x = cos(a) * d, z = sin(a) * d, q = sin(PI * clamp(e * .9f + .1f));
            if (i % 6 == 0) turned(m, HOUSE, x, y, z, 1.3f * P * q, e * 2, a, e);
            else if (i % 6 == 2) turned(m, DOOR, x, y, z, 1.3f * P * q, e * 5, a, .3f);
            else if (i % 6 == 4) turned(m, CHIMNEY, x, y, z, 1.2f * P * q, e * 4, a, e * 3);
            else bit(m, i, x, y, z, 8 * q, e * 9);
            if (i % 2 == 0) { float a2 = a - .55f; m.point(x, y, z, .14f, alpha(GOLD, q)); m.point(cos(a2) * (d + .5f), y - .8f, sin(a2) * (d + .5f), .02f, alpha(DEEP, 0)); m.ribbon(RIBBON, false, 0, .5f); }
        }
        float glow = clamp(t / 4) * (1 - smooth((t - 28) / 16));
        square(m, 0, 0, r * .8f, t * .05f, .05f, .13f, glow); square(m, 0, 0, r * .8f, PI / 4 - t * .04f, .06f, .1f, glow);
        for (int i = 0; i < 9; i++) {                                                             // cracks
            float a = i * PI * 2 / 9 + .2f, a2 = a + (rnd(i, 4) - .5f) * .5f, d = r * 1.5f * ease(t / 12);
            line(m, cos(a) * .8f, sin(a) * .8f, cos(a2) * d * .6f, sin(a2) * d * .6f, .03f, .09f, glow);
            line(m, cos(a2) * d * .6f, sin(a2) * d * .6f, cos(a) * d, sin(a) * d, .03f, .05f, glow);
        }
        float stomp = t - 24;
        m.wave(0, .15f, 0, 0, 1, 0, r * 2.2f, stomp / 14, ORANGE);
        dust(m, 0, 0, 0, r * 1.9f, stomp, 22, 1.3f, 14, 5);
        debris(m, 0, .5f, 0, 0, .34f, .5f, stomp, 26, 22, 2, 7);
    }

    /** The floor of the house lays itself out under your feet, then lifts to you piece by piece. */
    private void armourFloor(MagicMesh m, float t, float dur, float r, float fade) {
        for (int i = 0, n = 12; i < n; i++) {
            float a = i * PI * 2 / n, born = (i * 5 % 12) * .6f, lay = ease((t - born) / 7), lift = smooth((t - 16 - born) / 14), d = mix(r * 1.9f, r * .72f, lay) * (1 - .75f * lift);
            if (t < born || lift >= .98f) continue;
            float y = .15f + lift * 1.3f + (1 - lay) * 1.5f;
            turned(m, i % 3 == 0 ? SHINGLE : i % 3 == 1 ? BOARD : PLANKS, cos(a) * d, y, sin(a) * d, (i % 3 == 1 ? .75f : i % 3 == 0 ? 1.4f : 1.3f) * P * (1 - lift), (1 - lay) * 4 + lift * 3, -a - PI / 2 + lift * 2, 0);
        }
        float glow = clamp(t / 3) * fade;
        square(m, 0, 0, r * .9f, t * .04f, .04f, .1f, glow);
        square(m, 0, 0, r * .45f, -t * .07f, .05f, .07f, glow);
        for (int i = 0; i < 4; i++) { float a = i * PI / 2 + t * .04f; line(m, cos(a) * r * .45f, sin(a) * r * .45f, cos(a) * r * 1.25f, sin(a) * r * 1.25f, .04f, .05f, glow); }
    }

    /** The house mends: broken floor boards fly back into place all over the ring, pixel hearts climb out of it. */
    private void rebuildFloor(MagicMesh m, float t, float dur, float r, float fade) {
        for (int i = 0; i < 28; i++) {                                                        // two rings of floor, every board back to its place
            boolean in = i < 11; int n = in ? 11 : 17; float d = r * (in ? .53f : .84f), a = (in ? i : i - 11) * PI * 2 / n + (in ? 0 : .2f);
            float born = 1 + rnd(i, 1) * 13, e = ease((t - born) / 12), off = 1 - e;
            if (t < born) continue;
            float x = cos(a) * d, z = sin(a) * d;
            turned(m, BOARD, x + (rnd(i, 2) - .5f) * 3 * off, .08f + 1.1f * off * rnd(i, 3) + .4f * sin(PI * e), z + (rnd(i, 4) - .5f) * 3 * off, 1.15f * P * fade, off * 5, -a - PI / 2 + off * 4, off * 2.5f);
            if (i % 4 == 0 && e >= 1) snap(m, x, .5f, z, .5f, (t - born - 12) / 7);
        }
        float wave = clamp(t / 26) * r;
        ripple(m, 0, .12f, 0, 0, 1, 0, r, t / 24, GOLD); ripple(m, 0, .12f, 0, 0, 1, 0, r, (t - 14) / 24, 0xFF58D838);
        for (int i = 0; i < 24; i++) { float a = i * PI / 12, a2 = a + PI / 12; line(m, cos(a) * wave, sin(a) * wave, cos(a2) * wave, sin(a2) * wave, .05f, .1f, fade * .8f); }
        for (int i = 0, n = m.some(14, 7); i < n; i++) {
            float born = 10 + i * 2.4f, e = (t - born) / 22; if (e <= 0 || e >= 1) continue;
            float a = i * 2.39996f, d = 2.2f + (r - 2.6f) * rnd(i, 7), x = cos(a) * d, z = sin(a) * d;
            turned(m, HEART, x, .5f + e * 2.6f, z, (.044f + .016f * rnd(i, 8)) * (1 - smooth((e - .7f) / .3f)), 0, -a + PI / 2, .2f * sin(t * .4f + i));
            m.sprite(SOFT, true, x, .5f + e * 2.6f, z, .7f, 0, alpha(0xFFFFB060, .35f * (1 - e)));
        }
    }

    /** The compound spell: houses near by are turned to the same stuff and pour into the Bull, bound by three magics of three colours. */
    private void ultra(MagicMesh m, float t, float dur, float r, float fade) {
        float glow = clamp(t / 5) * fade;
        for (int i = 0; i < 6; i++) {
            float a = i * PI / 3 + .5f, x = cos(a) * r, z = sin(a) * r, up = ease((t - i) / 6), eaten = smooth((t - 16 - i * 4) / 30);
            put(m, HOUSE, x, -(1 - up) * 3, z, 1.6f * P * (1 - eaten), -a - PI / 2, 0);
            if (t > i && t < 24) dust(m, x, 0, z, 2.2f, t - i, 18, .8f, 4, i);
            square(m, x, z, 2f * (1 - eaten * .6f), a, .05f, .09f, glow * (1 - eaten));
            for (int k = 0, n = m.some(8, 4); k < n; k++) {                                        // its blocks on the way to the middle
                float e = (t - 16 - i * 4 - k * 3.2f) / 24; if (e <= 0 || e >= 1) continue;
                float d = r * (1 - smooth(e)), sw = a + e * 1.3f;
                bit(m, i + k, cos(sw) * d, 1 + 5 * e + 3.5f * sin(PI * e), sin(sw) * d, 13 * (1 - .6f * e), e * 8);
            }
        }
        for (int k = 0; k < 3; k++) {                                                              // Mirror, Transmutation and Poison
            int c = k == 0 ? 0xFF8CD8FF : k == 1 ? 0xFF38E0A0 : 0xFFA040E0;
            for (int i = 0; i <= 30; i++) { float f = i / 30f, a = k * PI * 2 / 3 + f * 5 - t * .09f, d = r * .72f * (1 - f) + .5f; m.point(cos(a) * d, .1f + 7.5f * f * ease(t / 20), sin(a) * d, .3f * sin(PI * clamp(f * .85f + .1f)), alpha(c, glow)); }
            m.ribbon(RIBBON, false, 3, -t * .06f);
        }
        m.light(0, 7, 0, 2.6f, GOLD, glow * smooth((t - 20) / 20));
        for (int i = 0; i < 4; i++) ripple(m, 0, .15f + i * .05f, 0, 0, 1, 0, r * 1.2f, (t - 12 - i * 16) / 18, ORANGE);
        dust(m, 0, 0, 0, r * .8f, t - 40, 36, 1.4f, 10, 9);
    }

    /** Boards slam in from all sides and nail themselves into a crate round the foe, then burst. */
    private void snare(MagicMesh m, float t, float dur, float r) {
        float away = smooth((t - dur + 9) / 9), d0 = Math.max(.7f, r * .52f);
        for (int i = 0; i < 8; i++) {                                                              // the standing boards
            float a = i * PI / 4 + PI / 8, born = (i * 3 % 8) * .45f, in = ease((t - born) / 4), d = mix(r * 2.6f, d0, in) + away * 2.2f;
            turned(m, BOARD, cos(a) * d, 1.1f + (i % 3) * .2f + away * .6f * rnd(i, 1), sin(a) * d, 1.2f * P, PI - a + away * 3 * rnd(i, 2), 0, PI / 2 + .14f * (rnd(i, 9) - .5f) + away * 2 * (rnd(i, 3) - .5f));
        }
        for (int i = 0; i < 4; i++) {                                                                // boards nailed across them, crosswise
            float a = i * PI / 2, in = ease((t - 4 - i * .5f) / 3), d = mix(r * 2.4f, d0 + .2f, in) + away * 2.2f, x = cos(a) * d, z = sin(a) * d, yaw = -a - PI / 2;
            if (t < 4 + i * .5f) continue;
            lean(m, BOARD, x, 1.25f + away * .5f, z, 1.15f * P, yaw, .62f + away * 3);
            lean(m, BOARD, x * 1.07f, 1.05f + away * .9f, z * 1.07f, 1.05f * P, yaw, i % 2 == 0 ? -.55f - away * 2 : -.1f + away * 2);
        }
        for (int i = 0; i < 4; i++) { float a = i * PI / 2 + PI / 4, k = (t - 7) / 7; snap(m, cos(a) * (d0 + .4f), 1.3f, sin(a) * (d0 + .4f), .5f, k); }
        float cap = ease((t - 8) / 4);
        if (t > 8) put(m, ROOF, 0, mix(6f, 2.15f, cap * cap) + away * 2.5f, 0, (d0 * 2 + .9f) / 50 * (1 - away), .4f + away * 2, away * .6f);
        snap(m, 0, 2.6f, 0, d0, (t - 12) / 7);
        float lock = clamp(t / 3) * (1 - away);
        square(m, 0, 0, d0 + .55f, PI / 4, .04f, .1f, lock); square(m, 0, 0, d0 + .55f, 0, .05f, .07f, lock);
        float press = .75f + .25f * sin(t * .5f);
        for (int i = 0; i < 4; i++) { float a = i * PI / 2 + t * .05f, c = cos(a), s = sin(a); line(m, c * (d0 + .3f), s * (d0 + .3f), c * (r + .9f), s * (r + .9f), .05f, .06f, lock * press); }
        m.wave(0, .15f, 0, 0, 1, 0, r * 1.7f, (t - 4) / 10, GOLD);
        dust(m, 0, 0, 0, r * 1.5f, t - 4, 14, .5f, 7, 2);
    }

    /** Stairs built under your feet, up and ahead: each flight snaps into place, throws you, and tumbles down. */
    private void stairs(MagicMesh m, float t, float dur) {
        float s = .085f;
        for (int i = 0; i < 4; i++) {
            float born = i * .8f, in = ease((t - born) / 3), fall = Math.max(0, t - 17 - i * 1.4f), x = -.4f + i * 16 * s, y = i * 14 * s - fall * fall * .03f - (1 - in) * 1.2f;
            if (t < born || y < -2) continue;
            put(m, STAIR, x, Math.max(y, 0), (i % 2 - .5f) * fall * .15f, s, PI / 2, fall * .08f * (i % 2 == 0 ? 1 : -1));
            if (t - born < 7) snap(m, x, y + .6f, .9f, .5f, (t - born - 2) / 5);
            for (int k = -1; k <= 1; k += 2) if (y > .3f) { m.point(x, y, k * .5f, .14f, alpha(GOLD, in * clamp((dur - t) / 8))); m.point(x, 0, k * .5f, .02f, alpha(DEEP, 0)); m.ribbon(RIBBON, false, 0, .5f); }
        }
        for (int i = 0; i < 6; i++) {                                                                // the throw: chevrons up the flight
            float f = frac(i / 6f + t * .09f), x = -.2f + f * 5.2f, y = .9f + f * 4.4f, a = clamp(t / 2) * clamp((dur - t) / 8) * sin(PI * f);
            m.point(x - .5f, y - .25f, -.95f, .03f, alpha(ORANGE, a)); m.point(x, y + .25f, 0, .16f, alpha(HOT, a)); m.point(x - .5f, y - .25f, .95f, .03f, alpha(ORANGE, a)); m.ribbon(RIBBON, false, 0, .5f);
        }
        ripple(m, 0, .12f, 0, 0, 1, 0, 2.6f, t / 10, GOLD);
        dust(m, 0, 0, 0, 2.2f, t, 16, .6f, 8, 4);
        debris(m, 1.6f, 1.6f, 0, 0, .12f, .1f, t - 20, dur - 20, 8, 1, 3.5f);
    }

    /** The floor turns into a great trapdoor: its two leaves fly open over a black drop, then bang shut. */
    private void trapdoor(MagicMesh m, float t, float dur, float r) {
        float half = r * .84f, s = half / 32, open = 1.75f * (ease(t / 3) - smooth((t - 14) / 3)), fade = clamp((dur - t) / 5), y = .09f - (1 - fade) * .4f;
        float hole = clamp(t / 2) * clamp((17 - t) / 3);
        if (hole > 0) {
            m.node(-half, .03f, -half, .5f, .5f, alpha(NIGHT, hole)); m.node(half, .03f, -half, .5f, .5f, alpha(NIGHT, hole)); m.node(-half, .03f, half, .5f, .5f, alpha(NIGHT, hole)); m.node(half, .03f, half, .5f, .5f, alpha(NIGHT, hole));
            m.net(MOON, false, 2);
            for (int i = 0, n = m.some(16, 8); i < n; i++) {                                       // the pull of the drop: lines falling in
                float x = (rnd(i, 1) - .5f) * half * 1.8f, z = (rnd(i, 2) - .5f) * half * 1.8f, f = frac(rnd(i, 3) + t * .16f), top = 3.4f * (1 - f);
                m.point(x, top + .9f, z, .02f, alpha(GOLD, 0)); m.point(x, top, z, .11f, alpha(ORANGE, hole)); m.ribbon(RIBBON, false, 0, .5f);
            }
        }
        for (int k = -1; k <= 1; k += 2) turned(m, LEAF, k * half, y, 0, s, 0, k < 0 ? 0 : PI, k < 0 ? open : -open);
        for (int k = -1; k <= 1; k += 2) {                                                         // the frame of logs
            for (int i = 0; i < 4; i++) { float u = -half + (i + .5f) * half / 2; turned(m, LOG, u, .12f - (1 - fade) * .4f, k * (half + .2f), half / 2 / 18, 0, PI / 2, 0); }
        }
        square(m, 0, 0, half + .45f, 0, .05f, .1f, clamp(t / 2) * fade);
        float shut = t - 17;
        m.wave(0, .2f, 0, 0, 1, 0, r * 1.5f, shut / 7, HOT);
        dust(m, 0, 0, 0, r * 1.2f, shut, dur - 17, .9f, 12, 7);
        debris(m, 0, .4f, 0, 0, .25f, .3f, shut, dur - 17, 12, 8, 4);
        dust(m, 0, 0, 0, r, t, 10, .6f, 8, 3);
    }

    /** Scaffolding climbs round you block by block; arrows of light say up and on. */
    private void scaffold(MagicMesh m, float t, float dur, float r, float fade) {
        float d = r > 4 ? 4.6f : r * .7f, s = P * (r > 4 ? .72f : .8f), block = 16 * s, ex = m.eye(0), ez = m.eye(2), el = Math.max(.01f, len(ex, 0, ez));
        for (int c = 0; c < 4; c++) {
            float a = c * PI / 2 + PI / 4, x = cos(a) * d, z = sin(a) * d;
            boolean front = r > 4 && el > d * .5f && (x * ex + z * ez) / (d * el) > .2f;
            for (int k = 0, high = front ? 1 : 3; k < high; k++) {
                float born = c * .7f + k * 3, in = ease((t - born) / 4), sink = smooth((t - dur + 12 - (2 - k) * 2) / 8);
                if (t < born || sink >= 1) continue;
                put(m, SCAFFOLD, x, k * block + (1 - in) * 1.6f - sink * (k + 1) * block, z, s * (1 - sink), PI / 4, 0);
                if (k == 2) snap(m, x, 2.5f * block, z, .5f, (t - born - 3) / 6);
            }
        }
        for (int i = 0; i < 4; i++) {                                                                // the planks laid between them
            float a = i * PI / 2, born = 9 + i, in = ease((t - born) / 5), sink = smooth((t - dur + 12) / 8), q = d * .707f;
            if (t < born || r > 4 && el > d * .5f && (cos(a) * ex + sin(a) * ez) / el > -.3f) continue;
            for (int k = -1; k <= 1; k += 2) turned(m, BOARD, cos(a) * q - sin(a) * k * q * .5f, 2 * block + .1f - sink * 2 * block, sin(a) * q + cos(a) * k * q * .5f, q / 30 * fade, 0, -a - PI / 2 + (1 - in) * 3, 0);
        }
        float glow = clamp(t / 4) * fade;
        square(m, 0, 0, d, PI / 4, .05f, .1f, glow);
        for (int i = 0; i < 24; i++) { float a = i * PI / 12, a2 = a + PI / 24, q = r * ease(t / 14); line(m, cos(a) * q, sin(a) * q, cos(a2) * q, sin(a2) * q, .05f, .09f, glow); }
        for (int i = 0, n = m.some(10, 6); i < n; i++) {
            float a = i * PI * 2 / n + .3f, f = frac(i * .37f + t * .055f), q = i % 2 == 0 ? d * .6f : r > 4 ? r * .7f : d + .5f, x = cos(a) * q, z = sin(a) * q, y = .2f + f * 3.2f, al = glow * sin(PI * f), sx = -sin(a) * .42f, sz = cos(a) * .42f;
            m.point(x - sx, y, z - sz, .03f, alpha(0xFF8CE860, al)); m.point(x, y + .45f, z, .14f, alpha(HOT, al)); m.point(x + sx, y, z + sz, .03f, alpha(0xFF8CE860, al)); m.ribbon(RIBBON, false, 0, .5f);
        }
    }

    /** A whole roof torn off the house comes down on the spot and breaks. */
    private void roof(MagicMesh m, float t, float dur, float r, float fade) {
        float fall = clamp(t / 4.5f), y = 8.5f * (1 - fall * fall), s = r * 2 / 50, hit = t - 4.5f, whole = 1 - smooth((t - 9) / 3), squash = hit > 0 ? .12f * (float) Math.exp(-hit * .5f) * cos(hit * 1.6f) : 0;
        if (t < 12) {
            put(m, ROOF, 0, y - squash - (1 - whole) * .8f, 0, s * (.55f + .45f * whole), .5f, .16f * (1 - fall));
            if (hit < 0) for (int i = 0; i < 8; i++) { float a = i * PI / 4, q = r * .8f; m.point(cos(a) * q, y + .5f, sin(a) * q, .16f, alpha(GOLD, fall)); m.point(cos(a) * q, y + 4.5f, sin(a) * q, .02f, alpha(DEEP, 0)); m.ribbon(RIBBON, false, 0, .5f); }
        }
        if (hit < 0) square(m, 0, 0, r * .9f, .5f, .05f, .14f, fall);
        else {
            m.wave(0, .2f, 0, 0, 1, 0, r * 1.45f, hit / 8, HOT);
            m.wave(0, .6f, 0, 0, 1, 0, r * 1.2f, hit / 11, ORANGE);
            for (int i = 0; i < 12; i++) {
                float a = i * PI / 6 + .2f, a2 = a + (rnd(i, 4) - .5f) * .4f, d = r * 1.15f * ease(hit / 4);
                line(m, cos(a) * r * .2f, sin(a) * r * .2f, cos(a2) * d * .65f, sin(a2) * d * .65f, .04f, .11f, fade); line(m, cos(a2) * d * .65f, sin(a2) * d * .65f, cos(a) * d, sin(a) * d, .04f, .06f, fade);
            }
            dust(m, 0, 0, 0, r * 1.25f, hit, dur - 4.5f, 1.4f, 16, 8);
            debris(m, 0, 1.4f, 0, 0, .33f, .4f, t - 8, dur - 8, 40, 3, 8);
            for (int i = 0, n = m.some(14, 6); i < n; i++) { float a = i * 2.39996f, d = r * .3f + r * .85f * ease((t - 8) / 9); if (t > 8) turned(m, SHINGLE, cos(a) * d, Math.max(.15f, 2.2f + 2 * rnd(i, 5) * sin(PI * clamp((t - 8) / 12)) - clamp((t - 14) / 6) * 3), sin(a) * d, 2.6f * P * fade, t * .5f + i, i, t * .3f); }
        }
    }

    /** The rooms shuffle: partitions of the house jump from place to place round the foes, dizzy signs spin over them. */
    private void maze(MagicMesh m, float t, float dur, float r, float fade) {
        float cell = r * .4f, step = t / 10, move = smooth(frac(step) * 2.2f), rise = ease(t / 6) * fade;
        int ph = (int) step;
        for (int i = 0, n = m.some(26, 16); i < n; i++) {
            float x0 = 0, z0 = 0, y0 = 0, x1 = 0, z1 = 0, y1 = 0;
            for (int k = 0; k < 2; k++) {                                                          // where it stood, where it goes
                int q = Math.max(0, ph - 1 + k), gx = (int) (rnd(i, q * 3 + 1) * 5) - 2, gz = (int) (rnd(i, q * 3 + 2) * 5) - 2; boolean across = rnd(i, q * 3 + 3) < .5f;
                float x = (gx + (across ? 0 : .5f)) * cell, z = (gz + (across ? .5f : 0)) * cell, l = len(x, 0, z), in = l > r * .93f ? r * .93f / l : 1, yaw = across ? 0 : PI / 2;
                if (k == 0) { x0 = x * in; z0 = z * in; y0 = yaw; } else { x1 = x * in; z1 = z * in; y1 = yaw; }
            }
            float x = mix(x0, x1, move), z = mix(z0, z1, move);
            put(m, PANEL, x, -(1 - rise) * 2.6f, z, cell / 32, mix(y0, y1, move), 0);
        }
        float glow = clamp(t / 4) * fade;
        for (int i = -2; i <= 2; i++) { float u = i * cell, w = (float) Math.sqrt(Math.max(0, r * r - u * u)); line(m, u, -w, u, w, .04f, .05f, glow * .8f); line(m, -w, u, w, u, .04f, .05f, glow * .8f); }
        for (int i = 0; i < 4; i++) {                                                             // dizzy swirls
            float a = i * PI / 2 + t * .06f, x = cos(a) * r * .55f, z = sin(a) * r * .55f;
            for (int k = 0; k <= 22; k++) { float f = k / 22f, g = f * 11 - t * .55f, q = .1f + .95f * f; m.point(x + cos(g) * q, 3.1f + i % 2 * .4f - f * .25f, z + sin(g) * q, .19f, alpha(i % 2 == 0 ? GOLD : 0xFFFF70B0, glow * (1 - f * .6f))); }
            m.ribbon(RIBBON, false, 0, .5f);
        }
        m.wave(0, .15f, 0, 0, 1, 0, r, frac(step) * 1.3f, alpha(ORANGE, fade));
    }

    /** The whole house is pulled apart high over the spot; its shadow grows; it drops at the sixteenth tick. */
    private void collapse(MagicMesh m, float t, float dur, float r) {
        float warn = clamp(t / 14), drop = clamp((t - 7) / 9), high = 5.5f * (1 - drop * drop), apart = ease(t / 8) * (1 - .4f * drop), gone = smooth((t - 16) / 2);
        if (gone < 1) {
            float s = r * 1.05f / 37;
            put(m, ROOF, 0, high + 5 + apart * 1.7f - gone * 4, 0, r * 1.1f / 50 * (1 - gone), .4f + apart * .2f, .12f * sin(t * .5f));
            turned(m, HOUSE, -apart * 1.3f, high + 2.6f * (1 - gone), apart * .5f, s * (1 - gone) * 1.05f, .1f * apart, .4f, .14f * apart);
            for (int i = 0; i < 6; i++) {                                                            // walls and chimneys come loose
                float a = i * PI / 3 + .3f, d = r * (.35f + .4f * apart), y = high + 1 + 3.5f * rnd(i, 1);
                if (i % 2 == 0) turned(m, WALL, cos(a) * d, y * (1 - gone), sin(a) * d, r / 90 * (1 - gone), .3f * sin(t * .3f + i), PI / 2 - a, .5f * (rnd(i, 2) - .5f) * apart);
                else turned(m, i == 1 ? DOOR : CHIMNEY, cos(a) * d, y * (1 - gone), sin(a) * d, r / 60 * (1 - gone), t * .12f + i, a, .7f * apart);
            }
            for (int i = 0, n = m.some(18, 8); i < n; i++) { float a = i * 2.39996f, d = r * .85f * (float) Math.sqrt(rnd(i, 3)), y = Math.max(.3f, high + 6 * rnd(i, 4) - t * .25f * rnd(i, 5)); bit(m, i, cos(a) * d, y * (1 - gone * .8f), sin(a) * d, 10 * (1 - gone), t * .3f); }
        }
        float shade = warn * clamp((dur - t) / 10);
        for (int i = 0; i <= 2; i++) for (int k = 0; k <= 24; k++) { float a = k * PI / 12, q = i == 0 ? 0 : r * (i == 1 ? .75f : 1) * ease(warn); m.node(cos(a) * q, .03f, sin(a) * q, .5f, .5f, alpha(NIGHT, i == 2 ? 0 : .62f * shade * (1 - gone * .6f))); }
        m.net(SOFT, false, 25);
        float blink = .65f + .35f * sin(t * 1.4f);
        square(m, 0, 0, r * .7f, t * .06f, .06f, .16f, warn * (1 - gone) * blink); square(m, 0, 0, r * .7f, PI / 4 - t * .06f, .07f, .12f, warn * (1 - gone) * blink);
        for (int i = 0; i < 28; i++) { float a = i * PI / 14, a2 = a + PI / 22; line(m, cos(a) * r, sin(a) * r, cos(a2) * r, sin(a2) * r, .06f, .13f, warn * clamp((dur - t) / 8) * blink); }
        for (int i = 0, n = m.some(16, 8); i < n; i++) {                                              // dust sifting down before it lands
            float a = i * 2.39996f, d = r * (.3f + .65f * rnd(i, 8)), f = frac(rnd(i, 9) + t * .07f);
            if (t < 16) { m.point(cos(a) * d, 7 * (1 - f) + 1.2f, sin(a) * d, .02f, alpha(PALE, 0)); m.point(cos(a) * d, 7 * (1 - f), sin(a) * d, .07f, alpha(PALE, warn)); m.ribbon(RIBBON, false, 0, .5f); }
        }
    }

    // ------------------------------------------------------------------ at a body
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        float fade = clamp((dur - t) / 7);
        switch (spell) {
            case 3 -> bullBlast(m, t, dur, p);
            case 4 -> armourOn(m, t, dur, fade);
            case 5 -> mended(m, t, dur, fade);
            case 6 -> cannons(m, t, dur, p, fade);
            case 7 -> crush(m, t, dur, fade);
            case 18 -> fallen(m, t, dur, p, fade);
            default -> { return false; }
        }
        return true;
    }

    /** Where the giant takes form: the ground throws up its blocks in a column. The origin is on the ground. */
    private void bullBlast(MagicMesh m, float t, float dur, float p) {
        float e = t / dur, q = Math.max(1, p);
        ripple(m, 0, .15f, 0, 0, 1, 0, 4.2f * q, e * 1.8f, ORANGE);
        ripple(m, 0, 2.4f, 0, 0, 1, 0, 2.4f * q, (t - 4) / 16, GOLD);
        swirl(m, .1f, 8 * ease(t / 14), 2.6f * q * .7f, 1.2f, 5, t * .2f, .55f, ORANGE, GOLD, 1 - smooth((e - .5f) / .5f));
        for (int i = 0, n = m.some(26, 10); i < n; i++) {
            float a = i * 2.39996f + t * .12f, f = frac(rnd(i, 1) + t * .03f), d = q * (1 + 1.4f * rnd(i, 2)) * (1 - .5f * f);
            bit(m, i, cos(a) * d, f * 7.5f * ease(t / 10), sin(a) * d, 12 * sin(PI * f) * (1 - smooth((e - .7f) / .3f)), t * .3f);
        }
        dust(m, 0, 0, 0, 3 * q, t, dur, 1, 10, 6);
    }

    /** Pieces of the house fly to the body and lock on; a little house settles on the back (+x is where you look). The origin is the middle of the body. */
    private void armourOn(MagicMesh m, float t, float dur, float fade) {
        float leave = 1 - smooth((t - dur + 6) / 6);
        for (int i = 0; i < 11; i++) {
            float born = i * 1.3f, e = ease((t - born) / 9); if (t < born) continue;
            float a = i * 2.39996f, y = -.75f + (i % 6) * .24f, d = mix(3.2f, .75f, e), x = cos(a) * d, z = sin(a) * d * 1.15f;
            turned(m, i % 3 == 0 ? SHINGLE : i % 3 == 1 ? PANE : PLANKS, x, y + (1 - e) * 1.3f, z, (i % 3 == 0 ? 1.05f : i % 3 == 1 ? .95f : 1.15f) * P * leave, (1 - e) * 6, -a + PI / 2 + (1 - e) * 4, (1 - e) * 2);
            if (t - born > 8 && t - born < 14) snap(m, x * 1.15f, y, z * 1.15f, .25f, (t - born - 8) / 6);
        }
        float on = ease((t - 9) / 8), off = (1 - on) * 2.2f, k = .5f + .5f * leave;
        if (t > 9) {                                                                          // roofs for shoulder plates, a chimney and a window on the back, a door on the chest
            for (int i = -1; i <= 1; i += 2) put(m, ROOF, 0, .34f + off, i * (.9f + off), .027f * k * leave, PI / 2, 0);
            put(m, CHIMNEY, -.42f - off, .3f + off, .2f, .019f * leave, PI / 2, 0);
            put(m, PANE, -.34f - off, .02f, -.08f, .036f * leave, PI / 2, 0);
            put(m, DOOR, .3f + off, -.55f, .2f, .025f * leave, PI / 2, 0);
        }
        snap(m, -.6f, .3f, 0, .7f, (t - 17) / 8);
        swirl(m, -1, 2.4f, 1.7f, 1f, 4, t * .3f, .2f, ORANGE, GOLD, clamp(t / 4) * fade);
        snap(m, 0, .2f, 0, 1.7f, (t - 9) / 10);
        ripple(m, 0, -.9f, 0, 0, 1, 0, 2.6f, (t - 17) / 12, GOLD);
    }

    /** An ally mends: boards wind up round them and pixel hearts rise. The origin is at their feet. */
    private void mended(MagicMesh m, float t, float dur, float fade) {
        float e = t / dur;
        for (int i = 0, n = m.some(8, 5); i < n; i++) {
            float a = i * PI * 2 / n + t * .24f, y = .15f + i % 4 * .38f + e * .7f, d = mix(2.4f, 1.3f, ease(t / 9));
            turned(m, BOARD, cos(a) * d, y, sin(a) * d, 1.45f * P * fade, .2f, -a - PI / 2, .16f);
        }
        swirl(m, 0, 3.4f * ease(t / 8), 1.5f, 1f, 4, t * .35f, .28f, 0xFF4CC830, HOT, fade);
        m.light(0, 1.2f, 0, 1.8f, 0xFF78D850, .7f * fade);
        for (int i = 0; i < 3; i++) { float a = i * PI * 2 / 3 + 1 + t * .08f; turned(m, HEART, cos(a) * 1.2f, 2.1f + e * 1.2f + i * .25f, sin(a) * 1.2f, .075f * fade * ease(t / 6), 0, -a + PI / 2, 0); }
        ripple(m, 0, .1f, 0, 0, 1, 0, 2.6f, e * 1.3f, GOLD);
    }

    /** The grown Bull's four cannons: chimneys thrust out high on every side and fire. The origin is on the ground at the Bull. */
    private void cannons(MagicMesh m, float t, float dur, float p, float fade) {
        float e = t / dur, out = ease(t / 10), fire = smooth((t - 12) / 3) * clamp((dur - t - 3) / 9), s = .125f;
        for (int i = 0; i < 4; i++) {
            float a = i * PI / 2 + PI / 4 + t * .012f, c = cos(a), sn = sin(a), d = 1 + 2.2f * out - .4f * fire, y = i % 2 == 0 ? 6 : 4.4f;
            turned(m, CHIMNEY, c * d, y, sn * d, s * fade, 0, -a, -PI / 2);
            float mouth = d + 36 * s, far = mouth + 9;
            beam(m, c * mouth, y, sn * mouth, c * far, y - 2.6f, sn * far, .8f * fire, t + i, fire);
            m.light(c * mouth, y, sn * mouth, 1.7f, GOLD, fire);
            m.wave(c * mouth, y, sn * mouth, c, 0, sn, 2.2f, (t - 12) / 10, HOT);
        }
        for (int i = 0; i < 3; i++) ripple(m, 0, .2f, 0, 0, 1, 0, 6.5f, (t - i * 7) / 18, ORANGE);
        dust(m, 0, 0, 0, 5, t - 12, dur - 12, 1.2f, 12, 2);
        debris(m, 0, 4, 0, 0, .28f, .3f, t - 12, dur - 12, 18, 7, 7);
    }

    /** The crate is driven shut: two beams cross through the foe and splinter. The origin is at its feet. */
    private void crush(MagicMesh m, float t, float dur, float fade) {
        float in = ease(t / 3), e = t / dur;
        for (int k = -1; k <= 1; k += 2) turned(m, BOARD, k * mix(2.6f, 0, in), 1.35f, 0, 3.1f * P * (1 - smooth((t - 8) / 5)), PI / 2, PI / 2, k * .8f);
        snap(m, 0, 1.35f, 0, 2f, (t - 2) / 10);
        m.light(0, 1.15f, 0, 1.8f * (1 - e), ORANGE, 1 - e);
        for (int i = 0, n = m.some(10, 6); i < n; i++) {
            float wx = way(i, 10, 0), wy = way(i, 10, 1), wz = way(i, 10, 2), b = 3.1f * ease((t - 2) / 6);
            if (t > 2) m.streak(SPARK, false, wx * .3f, 1.15f + wy * .3f, wz * .3f, wx * b, wy * b, wz * b, .16f * (1 - e), alpha(ORANGE, 1 - e), alpha(HOT, 1 - e));
        }
        debris(m, 0, 1.3f, 0, 0, .22f, .42f, t - 3, dur - 3, 18, 12, 4.4f);
        m.wave(0, .1f, 0, 0, 1, 0, 2.2f, (t - 3) / 12, GOLD);
    }

    /** The house has landed: its pieces burst out over the whole ring. The origin is on the ground. */
    private void fallen(MagicMesh m, float t, float dur, float p, float fade) {
        float q = Math.max(1, p) / 2.4f, e = t / dur;
        m.light(0, 1.5f, 0, 5 * q * (1 - e), ORANGE, 1 - smooth(e * 2));
        m.wave(0, .2f, 0, 0, 1, 0, 9 * q, e * 2.1f, HOT);
        m.wave(0, 1.2f, 0, 0, 1, 0, 7 * q, e * 1.7f, ORANGE);
        for (int i = 0, n = m.some(16, 8); i < n; i++) {                                            // timbers and doors left jutting out of the heap
            float a = i * 2.39996f, d = q * (1 + 5 * rnd(i, 1)) * ease(t / 5), y = .5f + .9f * rnd(i, 2) - smooth((e - .7f) / .3f) * 2;
            turned(m, i % 5 == 0 ? DOOR : i % 5 == 1 ? PANE : BOARD, cos(a) * d, y, sin(a) * d, (i % 5 == 0 ? 2.4f : i % 5 == 1 ? 2.6f : 2.2f) * P * q, rnd(i, 3) * 2 - 1, a, .5f + rnd(i, 4));
        }
        debris(m, 0, 1.4f, 0, 0, .42f * q, .62f, t, dur, 54, 1, 9);
        dust(m, 0, 0, 0, 7 * q, t, dur, 2.1f * q, 18, 4);
        dust(m, 0, 0, 0, 3.2f * q, t - 2, dur - 2, 1.7f * q, 8, 11);
        for (int i = 0; i < 10; i++) { float a = i * PI / 5 + .15f, d = 7.5f * q * ease(t / 5); line(m, cos(a) * q, sin(a) * q, cos(a + .12f) * d, sin(a + .12f) * d, .05f, .14f, fade); }
    }
}
