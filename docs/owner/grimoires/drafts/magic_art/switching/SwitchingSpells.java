package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * Switching Magic: two things trade places. Gold is one side, blue the other; after a swap the colours have changed ends.
 * Two-sided cards and tiles that flip, solid crates, player ghosts that leave for the other spot, chunky arrows that say which way each thing went.
 */
final class SwitchingSpells extends MagicArt {
    private static final String[] PAGES = {"attribute_bolt", "attribute_cut", "attribute_field", "attribute_domain", "attribute_guard", "switching_place_swap", "blink_switch",
        "switching_inversion_pulse", "ailment_swap", "aggro_switch", "foe_swap", "up_down_switch", "switching_tangle_field", "shuffling_barrage", "grand_reversal"};
    private static final int KIT = NAMES.length - 1;
    private static final PaintFigure CARD = new PaintFigure("switching_card", KIT), TILE = new PaintFigure("switching_tile", KIT), CRATE = new PaintFigure("switching_cube", KIT),
        DUO = new PaintFigure("switching_duo", KIT), GHOST_GOLD = new PaintFigure("switching_ghost_gold", KIT), GHOST_BLUE = new PaintFigure("switching_ghost_blue", KIT),
        BLOCK = new PaintFigure("switching_block", KIT), ANGER = new PaintFigure("switching_anger", KIT);
    private static final int GOLD = 0xFFFFC826, GOLDD = 0xFF7A4A04, SUN = 0xFFFFF4C0, BLUE = 0xFF2E6CF4, BLUED = 0xFF08185E, SKY = 0xFFAAD4FF, WHITE = 0xFFFFFFFF,
        RED = 0xFFE8342A, REDD = 0xFF5A080C, VENOM = 0xFF7CD628, VENOMD = 0xFF1E4A08, SLATE = 0xFF8496AA, SLATED = 0xFF28323E, PLUM = 0xFFA244D8, PLUMD = 0xFF300A52;
    private static final float[] E = new float[10], A = new float[12], Q = new float[20];
    private static final int[] C = new int[4];
    private static final int GILT = 0xFFFFE27A;
    private static float T;                                                                              // the tick of the drawing being made, for the swirling mana

    @Override String[] pages() { return PAGES; }

    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        T = t;
        boolean own = spell == 0 || spell == 1 || spell == 6 || spell == 8 || spell == 13;
        if (!own || len < 2 && spell != 8) { chant(m, t, dur); return true; }      // the chant circle is sent as the same shape, feet to eye
        switch (spell) {
            case 0 -> bolt(m, t, dur, len);
            case 1 -> cut(m, t, dur, len);
            case 6 -> blink(m, t, dur, len);
            case 8 -> ailment(m, t, dur, len);
            case 13 -> barrage(m, t, dur, len);
            default -> { return false; }
        }
        return true;
    }

    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        T = t;
        switch (spell) {
            case 2 -> field(m, t, dur, r);
            case 3 -> domain(m, t, dur, r);
            case 4 -> guard(m, t, dur, r);
            case 7 -> inversion(m, t, dur, r);
            case 9 -> turnAll(m, t, dur, r);
            case 10 -> exchange(m, t, dur, r);
            case 11 -> upDown(m, t, dur, r);
            case 12 -> tangle(m, t, dur, r);
            case 14 -> reversal(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }

    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        T = t;
        switch (spell) {
            case 0 -> boltHit(m, t, dur, p);
            case 5 -> placeSwap(m, t, dur, p);
            case 9 -> angry(m, t, dur, p);
            case 10 -> foeSpot(m, t, dur, p);
            case 13 -> dragged(m, t, dur, p);
            case 14 -> shuffled(m, t, dur, p);
            default -> { return false; }
        }
        return true;
    }

    // ------------------------------------------------------------------ the shared pieces
    /** A one-joint figure (or one joint of several) with its middle at x, y, z, {@code wide} blocks across, turned round x, y and z. */
    private static void fig(MagicMesh m, PaintFigure f, int joint, float x, float y, float z, float wide, float units, float rx, float ry, float rz) {
        if (wide < 0.02f) return;
        PaintFigure.rest(); PaintFigure.bend(joint, rx, ry, rz); f.part(m, joint, x, y, z, wide / units);
    }
    private static void card(MagicMesh m, float x, float y, float z, float high, float yaw, float roll) { fig(m, CARD, 0, x, y, z, high, 22, 0, yaw, roll); }
    /** A floor tile: {@code flip} 0 = gold up, PI = blue up. */
    private static void tile(MagicMesh m, float x, float y, float z, float wide, float flip) { fig(m, TILE, 0, x, y, z, wide, 16, flip, 0, 0); }
    /** A spear of mana, {@code long_} blocks, along dx, dz (level) or tipped by {@code pitch}: barbed faceted head, engraved gold edge, a rune, threads of mana winding behind; {@code side} 0 gold, 1 blue. */
    private static void arrow(MagicMesh m, int side, float x, float y, float z, float long_, float dx, float dz, float pitch) {
        if (long_ < 0.08f) return;
        float flat = (float) Math.sqrt(dx * dx + dz * dz), cp = cos(pitch), ax = dx / flat * cp, ay = sin(pitch), az = dz / flat * cp;
        float ex = m.eye(0) - x, ey = m.eye(1) - y, ez = m.eye(2) - z, k = ex * ax + ey * ay + ez * az, nx = ex - ax * k, ny = ey - ay * k, nz = ez - az * k;
        float q = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
        if (q < 1e-3f) { nx = 0; ny = 1; nz = 0; q = 1; }
        nx /= q; ny /= q; nz /= q;
        A[0] = x; A[1] = y; A[2] = z; A[3] = ax * long_; A[4] = ay * long_; A[5] = az * long_;
        A[6] = (ny * az - nz * ay) * long_; A[7] = (nz * ax - nx * az) * long_; A[8] = (nx * ay - ny * ax) * long_;
        A[9] = nx * long_; A[10] = ny * long_; A[11] = nz * long_;
        int light = side == 0 ? GOLD : BLUE, dark = side == 0 ? GOLDD : BLUED, lit = side == 0 ? SUN : SKY, shade = blend(dark, light, 0.55f);
        m.sprite(SOFT, true, x + ax * long_ * 0.15f, y + ay * long_ * 0.15f, z + az * long_ * 0.15f, long_ * 0.55f, 0, alpha(light, 0.32f));
        for (int i = -1; i < 2; i += 2) {                                                                    // the two halves of the blade, one lit and one in shade
            int face = i > 0 ? light : shade;
            slab(m, 0.62f, 0, -0.08f, i * 0.45f, 0.12f, i * 0.13f, 0.12f, 0, -0.06f, -0.06f, dark);
            slab(m, 0.57f, 0, 0.02f, i * 0.37f, 0.15f, i * 0.09f, 0.15f, 0, 0.07f, 0.07f, face);
            slab(m, -0.52f, 0, -0.5f, i * 0.05f, 0.15f, i * 0.1f, 0.15f, 0, 0.066f, 0.066f, face);
            slab(m, 0.62f, 0, -0.08f, i * 0.45f, -0.02f, i * 0.37f, 0.55f, 0, 0.082f, 0.082f, GILT);         // engraved gold along the edge
            slab(m, -0.08f, i * 0.45f, 0.12f, i * 0.13f, 0.14f, i * 0.08f, -0.02f, i * 0.37f, 0.082f, 0.082f, GILT);
            slab(m, -0.62f, i * 0.01f, -0.5f, i * 0.15f, -0.38f, i * 0.02f, -0.5f, 0, 0.08f, 0.08f, GILT);    // the tail stone
        }
        slab(m, 0.14f, 0, 0.24f, 0.09f, 0.36f, 0, 0.24f, -0.09f, 0.09f, 0.09f, lit);                          // the rune in the head
        for (int i = 0; i < 3; i++) slab(m, -0.34f + i * 0.15f, -0.05f, -0.29f + i * 0.15f, -0.05f, -0.24f + i * 0.15f, 0.05f, -0.29f + i * 0.15f, 0.05f, 0.08f, 0.08f, GILT);
        for (int w = 0; w < 2; w++) {                                                                          // mana winding off it
            for (int i = 0; i <= 7; i++) {
                float u = 0.3f - 1.4f * i / 7f, turn = i * 1.0f - T * 0.8f + w * PI, rr = 0.16f + 0.2f * i / 7f, v = cos(turn) * rr, o = sin(turn) * rr;
                m.point(x + A[3] * u + A[6] * v + A[9] * o, y + A[4] * u + A[7] * v + A[10] * o, z + A[5] * u + A[8] * v + A[11] * o, long_ * 0.06f * (1 - i / 9f), alpha(w == 0 ? lit : light, 1 - i / 9f));
            }
            m.ribbon(STREAK, true, 1, 0);
        }
    }
    /** Four corners in the arrow's own measures (along, across), the first two at height {@code w0}, the last two at {@code w1}. */
    private static void slab(MagicMesh m, float u0, float v0, float u1, float v1, float u2, float v2, float u3, float v3, float w0, float w1, int col) {
        spot(0, u0, v0, w0, col); spot(1, u1, v1, w0, col); spot(2, u2, v2, w1, col); spot(3, u3, v3, w1, col);
        m.face(MOON, false, Q, C);
    }
    private static void spot(int k, float u, float v, float w, int col) {
        for (int i = 0; i < 3; i++) Q[k * 5 + i] = A[i] + A[3 + i] * u + A[6 + i] * v + A[9 + i] * w;
        Q[k * 5 + 3] = 0.5f; Q[k * 5 + 4] = 0.5f; C[k] = col;
    }
    /** A figure that is {@code high} blocks tall, facing {@code yaw}, faded to {@code left}. */
    private static void ghost(MagicMesh m, PaintFigure f, float x, float y, float z, float high, float yaw, float left) {
        if (left < 0.04f || high < 0.05f) return;
        PaintFigure.rest(); f.draw(m, x, y, z, high / 32, yaw, 0, -99, 99, 0.1f, alpha(WHITE, left));
    }
    private static void band(MagicMesh m, float x, float y, float z, float r0, float r1, float from, float arc, int n, int col) {
        for (int i = 0; i <= n; i++) {
            float a = from + arc * i / n, c = cos(a), d = sin(a), ox = F[3] * c + F[6] * d, oy = F[4] * c + F[7] * d, oz = F[5] * c + F[8] * d;
            m.node(x + ox * r0, y + oy * r0, z + oz * r0, 0.5f, 0.5f, col); m.node(x + ox * r1, y + oy * r1, z + oz * r1, 0.5f, 0.5f, col);
        }
        m.net(MOON, false, 2);
    }
    /** A three-cornered face in the ring's plane, by angle and distance of each corner. */
    private static void head(MagicMesh m, float x, float y, float z, float a0, float r0, float a1, float r1, float a2, float r2, int col) {
        corner(m, x, y, z, a0, r0, col); corner(m, x, y, z, a1, r1, col); corner(m, x, y, z, a2, r2, col); corner(m, x, y, z, a2, r2, col);
        m.net(MOON, false, 2);
    }
    private static void corner(MagicMesh m, float x, float y, float z, float a, float r, int col) {
        float c = cos(a), d = sin(a);
        m.node(x + (F[3] * c + F[6] * d) * r, y + (F[4] * c + F[7] * d) * r, z + (F[5] * c + F[8] * d) * r, 0.5f, 0.5f, col);
    }
    /** The switch mark: a gold arc and a blue arc chasing each other round n, gold-rimmed, with swept barbs, a star at each tip and a turning ring of runes inside. */
    private static void chase(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float r, float wide, float spin, float left) {
        if (r < 0.1f || left < 0.04f) return;
        axes(nx, ny, nz);
        int n = Math.max(5, m.some(10, 5));
        float w = Math.min(wide, r * 0.5f) * 0.5f;
        for (int k = 0; k < 2; k++) {
            float from = spin + k * PI, arc = PI * 0.74f, end = from + arc, step = w / r, tip = end + Math.min(0.7f, step * 4.5f), back = end - Math.min(0.35f, step * 1.8f);
            int col = alpha(k == 0 ? GOLD : BLUE, left), dark = alpha(k == 0 ? GOLDD : BLUED, left), lit = alpha(k == 0 ? SUN : SKY, left);
            band(m, x, y, z, r - w, r - w * 0.6f, from, arc, n, dark);
            band(m, x, y, z, r - w * 0.6f, r + w * 0.1f, from, arc, n, col);
            band(m, x, y, z, r + w * 0.1f, r + w * 0.45f, from, arc, n, lit);
            band(m, x, y, z, r + w * 0.45f, r + w * 0.8f, from, arc, n, dark);
            band(m, x, y, z, r + w * 0.8f, r + w * 1.1f, from, arc, n, alpha(GILT, left));
            head(m, x, y, z, back, r + w * 2.6f, end, r, tip, r, col);
            head(m, x, y, z, back, r - w * 2.6f, end, r, tip, r, dark);
            head(m, x, y, z, end, r, end - step, r + w * 0.4f, tip - step, r, lit);
            float c = cos(tip), d = sin(tip);
            m.sprite(SPARK, true, x + (F[3] * c + F[6] * d) * r, y + (F[4] * c + F[7] * d) * r, z + (F[5] * c + F[8] * d) * r, w * 3.2f, T * 0.2f, lit);
        }
        if (r < 0.6f) return;
        float high = Math.max(0.16f, w * 1.7f), out = r - w * 1.5f, in = out - high;
        if (in < 0.15f) return;
        int seg = m.some(20, 10);
        float reps = Math.max(1, Math.round(TAU * out / (high * 8)));
        for (int i = 0; i <= seg; i++) {
            float a = -spin * 0.6f + TAU * i / seg, c = cos(a), d = sin(a), ox = F[3] * c + F[6] * d, oy = F[4] * c + F[7] * d, oz = F[5] * c + F[8] * d;
            m.node(x + ox * out, y + oy * out, z + oz * out, reps * i / seg, 0, alpha(GILT, left)); m.node(x + ox * in, y + oy * in, z + oz * in, reps * i / seg, 1, alpha(GILT, left));
        }
        m.net(RUNES_SEAL, true, 2);
    }
    /** A great seal of turning squares on the floor, gold over blue. */
    private static void seal(MagicMesh m, float y, float r, float left) {
        if (r < 0.3f || left < 0.04f) return;
        m.sign(SIGIL_VOID, true, 0, y, 0, 0, 1, 0, r, T * 0.035f, alpha(GOLD, left));
        m.sign(SIGIL_VOID, true, 0, y + 0.02f, 0, 0, 1, 0, r * 0.62f, -T * 0.06f, alpha(BLUE, left));
    }
    /** Two streams of mana winding up round the upright, gold and blue. */
    private static void swirl(MagicMesh m, float g, float high, float r, float half, float left) {
        if (left < 0.04f || high < 0.2f) return;
        int n = m.some(16, 8);
        for (int k = 0; k < 2; k++) {
            for (int i = 0; i <= n; i++) {
                float u = i / (float) n, a = u * PI * 2.6f + T * 0.3f + k * PI;
                m.point(cos(a) * r * (1 - 0.25f * u), g + high * u, sin(a) * r * (1 - 0.25f * u), half * sin(PI * (0.08f + 0.86f * u)), alpha(k == 0 ? GOLD : BLUE, left));
            }
            m.ribbon(STREAK, true, 2, -T * 0.08f);
        }
    }
    /** A flat ribbon behind a thing that flies along the points given by the caller, fading to its tail. */
    private static void trail(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float bow, float half, int col) {
        for (int i = 0; i <= 8; i++) {
            float s = i / 8f, k = sin(PI * s) * bow;
            m.point(x0 + (x1 - x0) * s, y0 + (y1 - y0) * s + k, z0 + (z1 - z0) * s, half * (0.15f + 0.85f * s), alpha(col, 0.25f + 0.75f * s));
        }
        m.ribbon(MOON, false, 1, 0);
    }
    /** Little solid cubes thrown out from a point, gold and blue, falling to the floor {@code g}. */
    private static void bits(MagicMesh m, float x, float y, float z, float g, float reach, float f, int n, int salt, float s) {
        if (f <= 0 || f >= 1) return;
        for (int i = 0, k = m.some(n, 6); i < k; i++) {
            float a = TAU * (i + rnd(i, salt)) / k, q = reach * (0.45f + 0.55f * rnd(i, salt + 1)) * ease(f), up = (1.6f + 2.4f * rnd(i, salt + 2)) * f - 2.8f * f * f, h = s * (0.6f + 0.6f * rnd(i, salt + 3)) * (1 - smooth((f - 0.65f) / 0.35f));
            cube(m, x + cos(a) * q, Math.max(g + h, y + up), z + sin(a) * q, h, a + f * 6, i % 2 == 0 ? GOLDD : BLUED, i % 2 == 0 ? GOLD : BLUE);
        }
    }
    private static void cube(MagicMesh m, float x, float y, float z, float h, float yaw, int dark, int light) {
        if (h < 0.01f) return;
        float c = cos(yaw) * h, s = sin(yaw) * h;
        box(m, x, y, z, c, 0, s, 0, h, 0, -s, 0, c, dark, light, 1);
    }
    /** An upright bar from y0 to y1. */
    private static void post(MagicMesh m, float x, float y0, float y1, float z, float half, int dark, int light) {
        if (y1 - y0 < 0.02f) return;
        box(m, x, (y0 + y1) / 2, z, half, 0, 0, 0, (y1 - y0) / 2, 0, 0, 0, half, dark, light, 1);
    }
    /** The twelve edges of a box, turned by {@code yaw} round the upright. */
    private static void cage(MagicMesh m, float x, float y, float z, float hx, float hy, float yaw, float bar, int dark, int light) {
        if (hx < 0.05f) return;
        float c = cos(yaw), s = sin(yaw);
        for (int i = -1; i < 2; i += 2) for (int j = -1; j < 2; j += 2) {
            box(m, x + c * i * hx - s * j * hx, y, z + s * i * hx + c * j * hx, c * bar, 0, s * bar, 0, hy, 0, -s * bar, 0, c * bar, dark, light, 1);      // upright
            box(m, x - s * i * hx, y + j * hy, z + c * i * hx, c * (hx + bar), 0, s * (hx + bar), 0, bar, 0, -s * bar, 0, c * bar, dark, light, 1);
            box(m, x + c * i * hx, y + j * hy, z + s * i * hx, -s * (hx - bar), 0, c * (hx - bar), 0, bar, 0, c * bar, 0, s * bar, dark, light, 1);
            cube(m, x + c * i * hx - s * j * hx, y + hy, z + s * i * hx + c * j * hx, bar * 1.9f, yaw + 0.8f, GOLDD, GILT);                    // gems at the corners
            cube(m, x + c * i * hx - s * j * hx, y - hy, z + s * i * hx + c * j * hx, bar * 1.9f, yaw + 0.8f, GOLDD, GILT);
            m.sprite(SPARK, true, x + c * i * hx - s * j * hx, y + hy, z + s * i * hx + c * j * hx, bar * 5, T * 0.15f, SUN);
        }
    }
    /** Before an attack that is sent as a cast from the feet upward: the switch mark on the ground. */
    private static void chant(MagicMesh m, float t, float dur) {
        chase(m, 0.06f, 0, 0, 1, 0, 0, 1.25f * ease(t / 5), 0.3f, t * 0.28f, 1 - smooth((t - dur * 0.6f) / (dur * 0.4f)));
    }

    // ------------------------------------------------------------------ 0: Switching Bolt, two crates that keep trading the lead
    private static void bolt(MagicMesh m, float t, float dur, float len) {
        float x = 0.8f + (len - 0.8f) * clamp(t / dur), grow = ease(t / 3), left = 1 - smooth((t - dur * 0.86f) / (dur * 0.14f));
        float o = t / 7;
        if (o < 1) chase(m, 1.6f, 0, 0, 1, 0, 0, 0.4f + 1.5f * ease(o), 0.42f * (1 - o * 0.6f), t * 0.5f, 1 - o * o * o);      // the flick at the hand
        for (int k = 0; k < 2; k++) {
            float a = t * 0.8f + k * PI, R = 1.05f * grow;
            float bx = x + cos(a) * 0.55f, by = sin(a) * R, bz = cos(a) * R;
            fig(m, DUO, k, bx, by, bz, 0.95f * grow * left, 16, a * 1.3f, a, 0.3f);
            int n = 10;
            for (int i = 0; i <= n; i++) {                                                          // the helix it has flown
                float s = i / (float) n, back = s * Math.min(6, x - 0.8f), a2 = a - back * 0.5f;
                m.point(x - back - 0.2f, sin(a2) * R, cos(a2) * R, 0.42f * (1 - s) * left, alpha(k == 0 ? GOLD : BLUE, 1 - s * 0.8f));
            }
            m.ribbon(MOON, false, 1, 0);
            m.sprite(SOFT, true, bx, by, bz, 1.1f * left, 0, alpha(k == 0 ? GOLD : BLUE, 0.35f));
        }
    }
    /** The hit: the two crates cross over the spot and end on each other's side. */
    private static void boltHit(MagicMesh m, float t, float dur, float p) {
        float R = 1.15f * p, g = -1, u = smooth(t / 9), left = 1 - smooth((t - dur * 0.65f) / (dur * 0.35f));
        if (t < 5) m.light(0, 0, 0, R * 0.9f * (1 - t / 5), SUN, 1);
        for (int k = 0; k < 2; k++) {
            float side = k == 0 ? 1 : -1, z = side * R * (1 - 2 * u), y = 0.2f + side * sin(PI * u) * R * 0.75f;
            y = Math.max(g + 0.45f, y);
            fig(m, DUO, k, side * 0.2f, y, z, 1.35f * left * ease(t / 2), 16, t * 0.35f * side, t * 0.3f, 0);
            for (int i = 0; i <= 10; i++) {
                float v = u * i / 10f;
                m.point(side * 0.2f, Math.max(g + 0.2f, 0.2f + side * sin(PI * v) * R * 0.75f), side * R * (1 - 2 * v), 0.45f * (i / 10f) * left, alpha(k == 0 ? GOLD : BLUE, 0.3f + i * 0.07f));
            }
            m.ribbon(MOON, false, 1, 0);
        }
        m.facing(0, 0, 0, E);
        chase(m, 0, 0.1f, 0, E[0], E[1], E[2], R * (0.45f + 0.75f * ease(t / 8)), 0.4f, t * 0.3f, left);
        chase(m, 0, g + 0.07f, 0, 0, 1, 0, R * 1.15f * ease(t / 6), 0.3f, -t * 0.2f, left);
        bits(m, 0, 0, 0, g, R * 1.5f, t / dur, 16, 3, 0.22f);
    }

    // ------------------------------------------------------------------ 1: Manifestation, a corridor of cards turned over by the cut
    private static void cut(MagicMesh m, float t, float dur, float len) {
        float left = 1 - smooth((t - dur * 0.75f) / (dur * 0.25f));
        int n = 6;
        for (int i = 0; i < n; i++) {
            float x = 2 + (len - 2) * i / (n - 1f), up = ease((t - i * 0.5f) / 3) * left, turn = smooth((t - 4 - i * 1.1f) / 5);
            float z = i % 2 == 0 ? 1.3f : -1.3f, side = i % 2 == 0 ? 1 : -1;
            card(m, x, -0.4f + (1 - up) * -0.8f, z, 2.0f * up, PI / 2 + side * 0.45f + PI * turn, sin(PI * turn) * 0.25f * side);
            if (up > 0.3f) chase(m, x, -1.42f, z, 0, 1, 0, 0.55f * up, 0.16f, t * 0.4f * side, left);
        }
        float reach = len * ease(t / 6);
        for (int k = 0; k < 2; k++) {                                                                // the two blades of the cut, changing sides
            float side = k == 0 ? 1 : -1;
            for (int i = 0; i <= 16; i++) {
                float x = 1.6f + Math.max(0, reach - 1.6f) * i / 16f;
                m.point(x, -0.35f + 0.28f * sin(x * 1.9f) * side, side * 1.2f * cos(x * 1.25f - 1.6f), 0.28f * left * sin(PI * (0.06f + 0.9f * i / 16f)), k == 0 ? GOLD : BLUE);
            }
            m.ribbon(MOON, false, 1, 0);
        }
        if (t > 4) {
            float o = (t - 4) / 9;
            if (o < 1) chase(m, len, -0.4f, 0, 1, 0, 0, 0.4f + 1.3f * ease(o), 0.36f, t * 0.4f, 1 - o * o);
            bits(m, len, -0.4f, 0, -1.5f, 1.8f, (t - 4) / (dur - 4), 12, 5, 0.15f);
        }
    }

    // ------------------------------------------------------------------ 2: Switching Field, a board whose squares turn over at every pulse
    private static void field(MagicMesh m, float t, float dur, float r) {
        float open = ease(t / 8), shut = smooth((t - dur + 9) / 9), step = 1.2f;
        int half = Math.min(5, (int) (r / step)), beat = (int) (t / 16);
        float since = t - beat * 16;
        for (int i = -half; i <= half; i++) for (int j = -half; j <= half; j++) {
            float x = i * step, z = j * step, d = (float) Math.sqrt(x * x + z * z);
            if (d > r - 0.3f) continue;
            float u = smooth((since - d * 0.9f) / 6), flip = PI * (((i + j) & 1) + Math.max(0, beat - 1) + (beat > 0 ? u : 0));
            float hop = beat > 0 ? sin(PI * u) * 1.4f : 0;
            tile(m, x * open, 0.14f + hop, z * open, 1.08f * (1 - shut) * ease((t - d * 0.6f) / 5), flip);
        }
        seal(m, 0.05f, r * open, 1 - shut);
        swirl(m, 0.1f, 3.2f * open, 1.3f, 0.2f, 1 - shut);
        chase(m, 0, 0.08f, 0, 0, 1, 0, r * open, 0.45f, t * 0.09f, 1 - shut);
        fig(m, CRATE, 0, 0, 3.6f + 0.25f * sin(t * 0.2f), 0, 1.6f * open * (1 - shut), 16, 0.6f, t * 0.16f, 0.6f);      // the sign of the field, seen from far off
        chase(m, 0, 3.6f, 0, 0, 1, 0, 2.0f * open, 0.3f, -t * 0.22f, 1 - shut);
        if (beat > 0 && since < 8) for (int i = 0, n = m.some(12, 6); i < n; i++) {
            float a = TAU * i / n + beat, q = r * (0.3f + 0.6f * rnd(i, 9));
            cube(m, cos(a) * q, 0.3f + since * 0.3f, sin(a) * q, 0.13f * (1 - since / 8), since * 0.5f, i % 2 == 0 ? GOLDD : BLUED, i % 2 == 0 ? GOLD : BLUE);
        }
    }

    // ------------------------------------------------------------------ 3: Switching Domain, two great cages turning through each other, then everything is thrown out
    private static void domain(MagicMesh m, float t, float dur, float r) {
        float open = ease(t / 6), gone = smooth((t - dur + 14) / 14), h = r * 0.46f * open * (1 - gone);
        if (t < 6) m.light(0, 2, 0, r * 0.6f * (1 - t / 6), SUN, 1);
        float high = h + 0.4f;
        seal(m, 0.05f, r * ease(t / 9), 1 - gone);
        swirl(m, 0.1f, h * 2.4f, h * 1.45f, 0.3f, 1 - gone);
        cage(m, 0, high, 0, h, h, t * 0.09f, 0.24f * (1 - gone), GOLDD, GOLD);
        cage(m, 0, high, 0, h * 0.72f, h * 0.72f, -t * 0.13f + PI / 4, 0.24f * (1 - gone), BLUED, BLUE);
        for (int k = 0; k < 2; k++) {                                                                // the two that trade inside
            float a = t * 0.24f + k * PI;
            fig(m, DUO, k, cos(a) * h * 0.55f, high + sin(a * 1.4f) * h * 0.35f, sin(a) * h * 0.55f, 2.1f * open * (1 - gone), 16, a, a, 0);
        }
        float out = ease((t - 4) / 16);
        chase(m, 0, 0.1f, 0, 0, 1, 0, r * ease(t / 9), 0.9f * (1 - 0.6f * gone), t * 0.14f, 1 - gone);
        chase(m, 0, 0.09f, 0, 0, 1, 0, r * 0.6f * ease(t / 9), 0.5f, -t * 0.2f, 1 - gone);
        for (int i = 0, n = m.some(16, 8); i < n; i++) {                                              // cards flung out to the edge, turning over as they go
            float a = TAU * i / n, q = 1.5f + (r - 1.5f) * out, y = 0.8f + sin(PI * out) * (2.2f + rnd(i, 3) * 1.6f) - out * 0.5f;
            if (t > 4) card(m, cos(a) * q, y, sin(a) * q, 1.5f * (1 - gone), -a + PI / 2 + out * 6, out * 4 * (i % 2 == 0 ? 1 : -1));
        }
        for (int i = 0; i < 8; i++) {
            float a = TAU * (i + 0.5f) / 8, q = 2 + (r - 2.6f) * out;
            arrow(m, i & 1, cos(a) * q, 0.45f, sin(a) * q, 2.0f * open * (1 - gone), cos(a), sin(a), 0);
        }
        bits(m, 0, high, 0, 0, r * 0.9f, (t - 5) / (dur - 5), 20, 11, 0.24f);
    }

    // ------------------------------------------------------------------ 4: Switching Guard, two shield walls of cards that trade sides round you
    private static void guard(MagicMesh m, float t, float dur, float r) {
        float open = ease(t / 8), shut = smooth((t - dur + 9) / 9), size = open * (1 - shut);
        int beat = (int) (t / 36);
        float u = smooth((t - beat * 36) / 12), turned = beat == 0 ? 0 : PI * (beat - 1 + u), lift = beat == 0 ? 0 : sin(PI * u) * 0.22f;
        for (int i = 0; i < 6; i++) {
            int side = i / 3;
            float a = t * 0.045f + turned + side * PI + (i % 3 - 1) * 0.62f, y = 0.66f + (side == 0 ? lift : -lift) + (i % 3 == 1 ? 0.1f : 0);
            fig(m, CARD, 0, cos(a) * r, y, sin(a) * r, (i % 3 == 1 ? 0.95f : 0.75f) * size, 22, 0, -a + PI / 2 + side * PI, 0);      // gold face out on one half, blue on the other
        }
        chase(m, 0, 0.07f, 0, 0, 1, 0, r * 1.05f * open, 0.3f, -t * 0.07f, 1 - shut);
        if (beat > 0 && u < 1) chase(m, 0, 0.6f, 0, 0, 1, 0, r * (1 + 0.35f * u), 0.22f, turned, 1 - u);
    }

    // ------------------------------------------------------------------ 5: Place Swap. Turned: +x runs from where you stood to where the foe stood. p below 1.5 = your old spot, else you
    private static void placeSwap(MagicMesh m, float t, float dur, float p) {
        boolean old = p < 1.5f;
        float g = old ? -1.62f : -1, left = 1 - smooth((t - dur * 0.72f) / (dur * 0.28f)), up = ease(t / 4), u = smooth((t - 1) / 15);
        int here = old ? BLUE : GOLD, hereD = old ? BLUED : GOLDD;                                         // here: the colour of who stands on this spot now
        chase(m, 0, g + 0.07f, 0, 0, 1, 0, 2.1f * up, 0.5f, t * 0.45f, left);
        m.sign(SIGIL_VOID, true, 0, g + 0.05f, 0, 0, 1, 0, 1.9f * up, t * 0.1f, alpha(here, left));
        swirl(m, g, (old ? 3.6f : 2.6f) * up, 1.55f, 0.22f, left);
        for (int k = 0; k < 2; k++) {                                                                      // the two ends of the trade cross over the spot
            float side = k == 0 ? 1 : -1, peak = k == 0 ? 3.4f : 2.3f, z = side * 2.7f * cos(PI * u), x = side * 0.4f;
            float y = g + 0.8f + peak * sin(PI * u);
            for (int i = 0; i <= 12; i++) {
                float v = u * i / 12f;
                m.point(x, g + 0.8f + peak * sin(PI * v), side * 2.7f * cos(PI * v), 0.34f * (i / 12f) * left, alpha(k == 0 ? GOLD : BLUE, 0.3f + 0.058f * i));
            }
            m.ribbon(MOON, false, 1, 0);
            fig(m, CRATE, 0, x, y, z, 1.25f * up * left, 16, t * 0.3f * side, t * 0.25f, 0.3f);
            m.sprite(SOFT, true, x, y, z, 1.3f * up * left, 0, alpha(k == 0 ? GOLD : BLUE, 0.4f));
            m.sign(SIGIL_VOID, true, 0, g + 0.9f, side * 2.7f, 0, 0, side, 1.1f * up * left, t * 0.2f * side, alpha((k == 0) == (u > 0.5f) ? BLUE : GOLD, left));      // the gate at each end changes colour
        }
        if (old) {                                                                                         // the spot you left: a tall pillar marks it for a moment
            for (int k = 0; k < 2; k++) {
                m.point(0, g, 0, 0.7f * up * left, alpha(k == 0 ? here : SKY, 0.8f)); m.point(0, g + 5.5f * up, 0, 0.05f, alpha(here, 0));
                m.ribbon(STREAK, true, 2, -t * 0.15f - k * 0.5f);
            }
            card(m, 0, g + 4.3f, 0, 1.8f * up * left, PI / 2 + PI * smooth((t - 4) / 10), 0);
        }
        if (t < 7) m.light(0, g + 1.2f, 0, 1.8f * (1 - t / 7), old ? SKY : SUN, 0.8f);
        for (int i = 0, n = m.some(12, 6); i < n; i++) {                                                    // motes of the two colours spiralling up
            float s = frac(t * 0.04f + rnd(i, 4)), a = rnd(i, 5) * TAU + t * 0.2f, h = 0.12f * sin(PI * s) * left * up;
            cube(m, cos(a) * 1.9f, g + s * 3.0f, sin(a) * 1.9f, h, a, i % 2 == 0 ? GOLDD : hereD, i % 2 == 0 ? GOLD : here);
        }
    }

    // ------------------------------------------------------------------ 6: Blink Switch, you and an empty spot pass each other
    private static void blink(MagicMesh m, float t, float dur, float len) {
        float u = smooth(t / (dur * 0.6f)), left = 1 - smooth((t - dur * 0.7f) / (dur * 0.3f));
        float gx = len * u, gz = -1.1f * sin(PI * u), bx = len * (1 - u), bz = 1.1f * sin(PI * u), gy = sin(PI * u) * 0.9f;
        ghost(m, GHOST_GOLD, gx, gy, gz, 2.0f, PI / 2, (1 - smooth((u - 0.6f) / 0.35f)));
        for (int k = -1; k < 2; k += 2) trail(m, 0.2f, k * 0.45f, 0, Math.max(0.2f, gx - 0.3f), gy + k * 0.45f, gz, 0, 0.17f * left, GOLD);
        float grow = smooth(u / 0.35f) * (t < dur * 0.8f ? 1 : left);
        if (bx < len - 0.8f) {                                                                                    // the empty spot, a hollow block of air
            cage(m, bx, 0, bz, 0.62f * grow, 1.0f * grow, t * 0.02f, 0.1f, BLUED, BLUE);
            for (int k = -1; k < 2; k += 2) trail(m, len - 0.9f, k * 0.45f, 0.1f, Math.min(len - 0.9f, bx + 0.65f), k * 0.45f, bz, 0, 0.12f * left, BLUE);
        }
        chase(m, 0, -0.92f, 0, 0, 1, 0, 1.15f * ease(t / 5), 0.3f, t * 0.4f, 1 - smooth((t - dur * 0.75f) / (dur * 0.25f)));
        chase(m, len, -0.93f, 0, 0, 1, 0, 1.15f * ease((t - 3) / 6), 0.3f, -t * 0.4f, left);
        tile(m, 0, -0.86f, 0, 1.3f * left, PI * smooth((t - 3) / 8));
        arrow(m, 0, len * 0.5f - 0.9f + u * 1.8f, 1.15f, -1.0f, 1.7f * left * ease(t / 3), 1, 0, 0);
        arrow(m, 1, len * 0.5f + 0.9f - u * 1.8f, 1.2f, 1.0f, 1.7f * left * ease(t / 3), -1, 0, 0);
    }

    // ------------------------------------------------------------------ 7: Inversion Pulse, the push turned round: everything rushes inward
    private static void inversion(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur * 0.7f) / (dur * 0.3f));
        seal(m, 0.04f, r * (1 - 0.6f * ease(t / dur)), left);
        for (int w = 0; w < 2; w++) {
            float u = smooth((t - w * 8) / 14f), q = r + (1.3f - r) * u;
            if (t < w * 8 || u >= 1 && t > w * 8 + 17) continue;
            float fade = (1 - smooth((t - w * 8 - 12) / 6)) * ease((t - w * 8) / 2);
            chase(m, 0, 0.07f + w * 0.01f, 0, 0, 1, 0, q + 0.55f, 0.55f, -t * 0.25f + w, fade);
            for (int i = 0; i < 8; i++) {
                float a = TAU * (i + w * 0.5f) / 8, c = cos(a), s = sin(a);
                arrow(m, w, c * q, 0.55f, s * q, 1.35f * fade, -c, -s, 0);
                trail(m, c * (r + 0.6f), 0.55f, s * (r + 0.6f), c * (q + 0.5f), 0.55f, s * (q + 0.5f), 0, 0.13f * fade, w == 0 ? GOLD : BLUE);
            }
        }
        for (int i = 0, n = m.some(20, 10); i < n; i++) {                                                  // the floor is torn up at the rim and dragged in
            float a = TAU * (i + 0.5f) / n, u = smooth((t - 2 - rnd(i, 2) * 4) / 18), q = r - (r - 1.2f) * u;
            tile(m, cos(a) * q, 0.12f + sin(PI * u) * 0.8f, sin(a) * q, 0.75f * ease(t / 3) * (1 - smooth((u - 0.8f) / 0.2f)), PI * u * 3);
        }
        if (t > 14) {
            float o = (t - 14) / 10;
            if (o < 1) { m.light(0, 0.3f, 0, 2.2f * (1 - o), SUN, 0.8f); chase(m, 0, 0.3f, 0, 0, 1, 0, 0.5f + 1.6f * ease(o), 0.35f, t * 0.5f, 1 - o); }
            bits(m, 0, 0.3f, 0, 0, 2.2f, (t - 14) / (dur - 14), 12, 31, 0.15f);
        }
        chase(m, 0, 0.06f, 0, 0, 1, 0, r, 0.22f, t * 0.04f, left);
    }

    // ------------------------------------------------------------------ 8: Ailment Swap, the sickness goes over to the foe and clean mana comes back
    private static void sick(MagicMesh m, int kind, float x, float y, float z, float s, float spin) {
        int dark = kind == 0 ? VENOMD : kind == 1 ? SLATED : PLUMD, light = kind == 0 ? VENOM : kind == 1 ? SLATE : PLUM;
        cube(m, x, y, z, s, spin, dark, light);
        for (int i = 0; i < 3; i++) {                                                                  // knobs, so it reads as a clot and not a box
            float a = spin * 1.3f + i * 2.1f;
            cube(m, x + cos(a) * s * 1.1f, y + sin(a * 1.7f) * s, z + sin(a) * s * 1.1f, s * 0.45f, a, dark, light);
        }
    }
    private static void ailment(MagicMesh m, float t, float dur, float len) {
        float left = 1 - smooth((t - dur * 0.8f) / (dur * 0.2f));
        for (int k = 0; k < 3; k++) {
            float oz = k == 0 ? 2.1f : k == 1 ? -2.1f : 0, oy = k == 2 ? 1.5f : -0.2f;
            int col = k == 0 ? VENOM : k == 1 ? SLATE : PLUM;
            float lead = smooth((t - k) / 13f);
            for (int j = 0; j < 3; j++) {
                float u = smooth((t - k - j * 2) / 13f);
                if (u <= 0.02f || u >= 0.98f) continue;
                float b = sin(PI * u);
                sick(m, k, len * u, -0.25f + oy * b, oz * b, (0.38f - j * 0.06f) * ease(u * 5), t * 0.35f + k * 2 + j);
            }
            for (int i = 0; i <= 10; i++) {
                float u = lead * i / 10f, b = sin(PI * u);
                m.point(len * u, -0.25f + oy * b, oz * b, 0.34f * (i / 10f) * (1 - smooth((t - 14) / 7)), alpha(col, 0.3f + 0.07f * i));
            }
            m.ribbon(MOON, false, 1, 0);
        }
        float hit = ease((t - 9) / 6), g = -1.3f;
        if (t > 9) {
            chase(m, len, g + 0.08f, 0, 0, 1, 0, 1.7f * hit, 0.34f, t * 0.3f, left);
            for (int i = 0; i < 6; i++) {
                float a = t * 0.22f + i * TAU / 6;
                sick(m, i % 3, len + cos(a) * 1.4f, -0.1f + 0.7f * sin(a * 2 + i), sin(a) * 1.4f, 0.32f * hit * left, a * 2);
            }
            for (int i = 0, n = m.some(12, 6); i < n; i++) {                                              // bubbles rising over its head
                float s = frac(t * 0.05f + rnd(i, 4)), a = rnd(i, 5) * TAU;
                cube(m, len + cos(a) * 0.8f * rnd(i, 6), g + s * 3.2f, sin(a) * 0.8f * rnd(i, 7), 0.19f * sin(PI * s) * hit * left, 0.6f, i % 2 == 0 ? VENOMD : PLUMD, i % 2 == 0 ? VENOM : PLUM);
            }
        }
        float back = smooth((t - 8) / 13f);                                                               // the clean half of the trade comes home
        if (back > 0.02f && back < 0.99f) {
            for (int i = 0; i <= 10; i++) {
                float u = 1 - back * (0.45f + 0.055f * i);
                m.point(len * u, -0.5f + 0.9f * sin(PI * u), 0.5f * sin(TAU * u), 0.26f * (i / 10f), alpha(i > 7 ? SUN : GOLD, 0.3f + 0.07f * i));
            }
            m.ribbon(MOON, false, 1, 0);
        }
        chase(m, 1.1f, -1.45f, 0, 0, 1, 0, 1.5f * ease(t / 5), 0.3f, -t * 0.35f, left);
        if (t < 10) for (int i = 0; i < 9; i++) {                                                          // the sickness torn off your body
            float a = i * TAU / 9 + t * 0.3f, q = 0.9f + 1.0f * ease(t / 8);
            sick(m, i % 3, 1.1f + cos(a) * q * 0.7f, -1.2f + (i % 3) * 0.4f + t * 0.04f, sin(a) * q, 0.2f * (1 - smooth((t - 5) / 5)), a * 3);
        }
        for (int i = 0; i < 6; i++) {                                                                      // little plus signs of health by your feet
            float s = frac((t - 14) * 0.06f + i / 6f), a = i * TAU / 6 + 0.5f, x = 1.1f + cos(a) * 1.35f, z = sin(a) * 1.35f, y = -1.45f + s * 1.2f, h = 0.17f * sin(PI * s) * left * ease((t - 14) / 4);
            if (h < 0.02f) continue;
            post(m, x, y - h, y + h, z, h * 0.34f, GOLDD, SUN);
            box(m, x, y, z, h * 0.34f, 0, 0, 0, h * 0.34f, 0, 0, 0, h, GOLDD, SUN, 1);
        }
    }

    // ------------------------------------------------------------------ 9: Aggro Switch: the anger of each creature is turned round to the next
    private static void angry(MagicMesh m, float t, float dur, float p) {
        float left = 1 - smooth((t - dur * 0.8f) / (dur * 0.2f)), up = ease(t / 4), flip = smooth((t - 10) / 9);
        m.facing(0, 1.75f, 0, E);
        float yaw = (float) Math.atan2(E[0], E[2]) + PI * 2 * flip;
        fig(m, ANGER, 0, 0, 2.05f + 0.1f * sin(t * 0.4f), 0, 1.6f * p * up * left, 18, 0, yaw, 0.12f * sin(t * 1.1f) * (1 - flip));
        chase(m, 0, 0.85f, 0, 0, 1, 0, 1.45f * p * up, 0.42f, ease(t / 22) * PI * 3, left);
        for (int i = 0; i < 2; i++) {                                                                      // the hatred, swinging round and away
            float a = smooth((t - 6) / 16) * PI + i * PI;
            arrow(m, 0, cos(a) * 1.5f * p, 0.25f, sin(a) * 1.5f * p, 1.45f * p * up * left, -sin(a), cos(a), 0);
        }
        if (t < 10) for (int i = 0; i < 4; i++) {
            float a = i * PI / 2 + PI / 4, q = 0.5f + ease(t / 8), h = 0.22f * (1 - t / 10);
            m.facing(0, 1.75f, 0, E);
            cube(m, E[3] * cos(a) * q, 1.75f + sin(a) * q, E[5] * cos(a) * q, h, a, REDD, RED);
        }
        chase(m, 0, -0.92f, 0, 0, 1, 0, 1.0f * up, 0.2f, -t * 0.2f, left);
    }
    /** Round you: the whole ring of anger moves one place on. */
    private static void turnAll(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur * 0.7f) / (dur * 0.3f)), up = ease(t / 5), go = smooth(t / (dur * 0.75f)) * TAU / 6;
        for (int i = 0; i < 6; i++) {
            float a = i * TAU / 6 + go, c = cos(a), s = sin(a), q = r * 1.15f * up;
            arrow(m, i & 1, c * q, 0.4f, s * q, 1.2f * up * left, -s, c, 0);
            float b = a - 0.55f;
            fig(m, ANGER, 0, cos(b) * q, 0.45f, sin(b) * q, 0.9f * up * left, 18, 0, -b + PI / 2 + PI, 0);
            for (int k = 0; k <= 6; k++) { float v = a - go * k / 6f - 0.1f; m.point(cos(v) * q, 0.4f, sin(v) * q, 0.14f * (1 - k / 7f) * left, alpha(i % 2 == 0 ? GOLD : BLUE, 1 - k / 8f)); }
            m.ribbon(MOON, false, 1, 0);
        }
        chase(m, 0, 0.06f, 0, 0, 1, 0, r * 1.1f * up, 0.3f, go * 3, left);
    }

    // ------------------------------------------------------------------ 10: Foe Swap: two crates sail over each other, and both spots spin over
    private static void exchange(MagicMesh m, float t, float dur, float r) {
        float u = smooth(t / 15f), left = 1 - smooth((t - dur * 0.72f) / (dur * 0.28f));
        for (int k = 0; k < 2; k++) {
            float side = k == 0 ? -1 : 1, z = side * r * (1 - 2 * u), high = k == 0 ? 4.0f : 2.2f, x = (k == 0 ? -0.3f : 0.3f);
            float y = 0.8f + sin(PI * u) * high;
            fig(m, DUO, k, x, y, z, 1.7f * ease(t / 3) * left, 16, t * 0.25f * side, t * 0.2f, 0);
            for (int i = 0; i <= 12; i++) {
                float v = u * i / 12f;
                m.point(x, 0.8f + sin(PI * v) * high, side * r * (1 - 2 * v), 0.55f * (i / 12f) * left, alpha(k == 0 ? GOLD : BLUE, 0.25f + 0.06f * i));
            }
            m.ribbon(MOON, false, 1, 0);
            arrow(m, k, x, 0.8f + high + 0.55f, 0, 1.3f * ease((t - 4) / 4) * left, 0, -side, 0);
            tile(m, 0, 0.13f, side * r, 1.6f * ease(t / 4) * left, k == 0 ? PI * smooth((t - 6) / 10) : PI * (1 - smooth((t - 6) / 10)));
        }
        seal(m, 0.04f, r * ease(t / 7), left);
        chase(m, 0, 0.07f, 0, 0, 1, 0, r * ease(t / 7), 0.45f, t * 0.24f, left);
    }
    private static void foeSpot(MagicMesh m, float t, float dur, float p) {
        float g = -1.2f, up = ease(t / 5), left = 1 - smooth((t - dur * 0.75f) / (dur * 0.25f)), R = 1.05f * p;
        for (int i = 0; i < 6; i++) {                                                                      // a whirl of cards turns the newcomer round
            float a = i * TAU / 6 + ease(t / 20) * PI * 2.2f, y = g + 0.6f + i * 0.52f * up;
            card(m, cos(a) * R, y, sin(a) * R, 1.35f * up * left, -a + PI / 2 + (i % 2) * PI, 0.2f);
        }
        swirl(m, g, 3.6f * up, 1.6f, 0.24f, left);
        chase(m, 0, g + 0.07f, 0, 0, 1, 0, 2.0f * up, 0.45f, t * 0.35f, left);
        for (int i = 0; i < 4; i++) {                                                                      // dizzy: blocks circling over the head
            float a = i * TAU / 4 - t * 0.4f;
            cube(m, cos(a) * 1.1f, 2.6f + 0.1f * sin(t * 0.5f + i), sin(a) * 1.1f, 0.26f * ease((t - 5) / 4) * left, a, i % 2 == 0 ? GOLDD : BLUED, i % 2 == 0 ? GOLD : BLUE);
        }
        chase(m, 0, 2.6f, 0, 0, 1, 0, 1.5f * ease((t - 5) / 4), 0.26f, -t * 0.4f, left);
        if (t < 6) m.light(0, 0, 0, 1.8f * (1 - t / 6), SUN, 0.8f);
        bits(m, 0, 0, 0, g, 2.3f, t / dur, 10, 41, 0.14f);
    }

    // ------------------------------------------------------------------ 11: Up-Down Switch: the ground goes up and the sky comes down
    private static void upDown(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur * 0.78f) / (dur * 0.22f)), rise = ease(t / 24);
        for (int i = 0; i < 8; i++) {
            float a = i * TAU / 8, q = r * (i % 2 == 0 ? 0.82f : 0.52f), u = ease((t - rnd(i, 8) * 4) / 22);
            fig(m, BLOCK, 0, cos(a) * q, 0.5f + u * (2.3f + rnd(i, 9) * 0.8f), sin(a) * q, 1.05f * left, 16, PI * smooth(u * 1.2f), a * 0.3f, 0);
        }
        for (int i = 0; i < 6; i++) {
            float a = (i + 0.5f) * TAU / 6, q = r * (i % 2 == 0 ? 0.66f : 0.95f), u = ease((t - rnd(i, 10) * 3) / 20);
            fig(m, BLOCK, 1, cos(a) * q, 4.8f - u * (4.3f - rnd(i, 11) * 0.6f), sin(a) * q, 0.95f * left * ease(t / 3), 16, PI * smooth(u), a, 0);
        }
        for (int k = 0; k < 2; k++) {                                                                      // one arrow up, one down, in the middle of it
            float z = k == 0 ? -1.0f : 1.0f, y = k == 0 ? 0.9f + 2.4f * rise : 3.6f - 2.4f * rise;
            arrow(m, k, 0, y, z, 2.2f * ease(t / 3) * left, 1e-4f, 0, k == 0 ? PI / 2 : -PI / 2);
            trail(m, 0, k == 0 ? 0.1f : 4.6f, z, 0, k == 0 ? y - 0.9f : y + 0.9f, z, 0, 0.2f * left, k == 0 ? GOLD : BLUE);
        }
        seal(m, 0.05f, r * ease(t / 6), left);
        swirl(m, 0.1f, 4.5f * rise, r * 0.45f, 0.22f, left);
        chase(m, 0, 0.08f, 0, 0, 1, 0, r * ease(t / 6), 0.5f, t * 0.18f, left);
        chase(m, 0, 4.6f, 0, 0, 1, 0, r * 0.62f * ease(t / 6), 0.35f, -t * 0.18f, left);
        if (t < 6) m.light(0, 0.6f, 0, r * 0.6f * (1 - t / 6), SUN, 0.8f);
    }

    // ------------------------------------------------------------------ 12: Tangle Field (turned: z is left and right): the two halves of the floor keep changing sides
    private static void tangle(MagicMesh m, float t, float dur, float r) {
        float open = ease(t / 8), left = 1 - smooth((t - dur + 9) / 9), size = open * left;
        int beat = (int) (t / 16);
        float u = smooth((t - beat * 16) / 10f), turn = PI * (beat + u);
        chase(m, 0, 0.07f, 0, 0, 1, 0, r * open, 0.55f, turn, left);                                       // gold half and blue half swing across at each pulse
        chase(m, 0, 0.06f, 0, 0, 1, 0, r * 0.5f * open, 0.3f, -turn, left);
        seal(m, 0.04f, r * 0.82f * open, left);
        for (int k = 0; k < 4; k++) {                                                                      // tall knots of mana that cross over the middle
            float a = turn + k * PI / 2, rise = 1.3f + 0.5f * (k % 2);
            for (int i = 0; i <= 12; i++) {
                float v = i / 12f, q = r * 0.86f * open * (1 - 2 * v), side = a + 0.7f * sin(PI * v);
                m.point(cos(side) * q, 0.2f + rise * sin(PI * v) * size, sin(side) * q, 0.17f * size * sin(PI * (0.05f + 0.9f * v)), k % 2 == 0 ? GOLD : BLUE);
            }
            if (k < 2) m.ribbon(MOON, false, 1, 0); else m.ribbon(STREAK, true, 2, -t * 0.1f);
        }
        for (int k = 0; k < 2; k++) {                                                                      // the sign that left is right: two lances trade places overhead
            float side = k == 0 ? -1 : 1, z = side * r * 0.45f * cos(turn);
            arrow(m, k, k == 0 ? -0.7f : 0.7f, 2.6f + side * 0.7f * sin(PI * u), z, 1.9f * size, 0, (beat & 1) == 0 ? -side : side, 0);
        }
    }

    // ------------------------------------------------------------------ 13: Shuffling Barrage: a switch card that bows out sideways and drags what it hits toward you
    private static void barrage(MagicMesh m, float t, float dur, float len) {
        float u = clamp(t * 1.8f / Math.max(2, len)), side = frac(len * 3.713f) * 2 - 1, bow = side < 0 ? -2.6f + side : 2.6f + side;
        float left = 1 - smooth((t - dur * 0.6f) / (dur * 0.4f));
        float x = 0.9f + (len - 0.9f) * u, y = sin(PI * u) * 0.7f, z = sin(PI * (float) Math.sqrt(u)) * bow;      // swings out early, so it is seen past you
        card(m, x, y, z, 2.6f * ease(t / 2) * left, PI / 2 + t * 1.2f, 0.25f);
        for (int k = 0; k < 2; k++) {
            float a = t * 0.9f + k * PI;
            arrow(m, k, x, y + sin(a) * 1.7f, z + cos(a) * 1.7f, 1.5f * left, 1, 0, 0);
            for (int i = 0; i <= 10; i++) {
                float v = u * (0.1f + 0.09f * i), xx = 0.9f + (len - 0.9f) * v;
                m.point(xx, sin(PI * v) * 0.7f + (k == 0 ? 0.6f : -0.6f), sin(PI * (float) Math.sqrt(v)) * bow, 0.6f * (0.3f + 0.07f * i) * (1 - smooth((t - dur * 0.55f) / (dur * 0.45f))), alpha(k == 0 ? GOLD : BLUE, 0.3f + 0.07f * i));
            }
            m.ribbon(MOON, false, 1, 0);
        }
        if (t < 8) for (int i = 0; i < 5; i++) {                                                           // the deck fanned at the hand
            float a = PI * (i / 4f), q = 2.0f * ease(t / 4);
            card(m, 1.8f, sin(a) * q * 0.8f - 0.1f, cos(a) * q, 0.95f * (1 - smooth((t - 5) / 3)), PI / 2 + t * 0.6f, (PI / 2 - a) * 0.6f);
        }
    }
    /** Turned: +x is where you look, so what is hit is dragged toward -x. */
    private static void dragged(MagicMesh m, float t, float dur, float p) {
        float g = -1, left = 1 - smooth((t - dur * 0.65f) / (dur * 0.35f)), R = 1.7f * p;
        if (t < 5) { m.light(0, 0, 0, R * (1 - t / 5), SUN, 0.9f); card(m, 0.55f, 0.6f, 0, 3.0f * ease(t / 2), PI / 2, t * 0.3f); }
        if (t >= 4) for (int i = 0; i < 4; i++) {
            float a = i * PI / 2 + PI / 4, q = R * 1.2f * ease((t - 3) / 5);
            card(m, 0.4f, 0.4f + sin(a) * q * 0.75f, cos(a) * q, 1.35f * left, PI / 2 + t * 0.7f, t * 0.4f);
        }
        for (int i = 0; i < 3; i++) {
            float s = ease((t - i * 2) / 10f), x = 1.4f - s * 4.2f, z = (i - 1) * 1.5f, y = (i == 1 ? 1.9f : 0.7f) - 0.6f * s;
            if (t < i * 2) continue;
            arrow(m, i & 1, x, y, z, 2.4f * left, -1, 0, 0);
            trail(m, 1.6f, y + 0.3f, z, x + 1.0f, y, z, 0, 0.22f * left, i % 2 == 0 ? GOLD : BLUE);
        }
        float seal = R * ease(t / 4);                                                                  // a gate stands up behind the hit, seen over the target
        m.sign(SIGIL_VOID, true, 0.9f, 1.1f, 0, 1, 0, 0, seal, t * 0.14f, alpha(GOLD, left));
        chase(m, 0.8f, 1.1f, 0, 1, 0, 0, seal * 1.05f, 0.5f, -t * 0.35f, left);
        swirl(m, g, 3.8f * ease(t / 5), 1.2f, 0.24f, left);
        chase(m, 0, g + 0.07f, 0, 0, 1, 0, 1.8f * ease(t / 4), 0.4f, -t * 0.4f, left);
        bits(m, 0, 0, 0, g, 1.9f, t / dur, 8, 51, 0.13f);
    }

    // ------------------------------------------------------------------ 14: Grand Reversal: the whole board moves one place on
    private static void reversal(MagicMesh m, float t, float dur, float r) {
        float open = ease(t / 6), left = 1 - smooth((t - dur * 0.8f) / (dur * 0.2f)), step = TAU / 10, size = open * left;
        float go = smooth((t - 6) / 18f) + smooth((t - 30) / 18f);                                          // two full places
        float hop = sin(PI * frac(Math.min(go, 1.999f)));
        for (int i = 0; i < 10; i++) {
            float a = (i + go) * step, c = cos(a), s = sin(a);
            tile(m, c * r * 0.66f, 0.15f + hop * 0.7f, s * r * 0.66f, 2.2f * size, PI * (i + go));
            float q = r * 0.93f, high = 2.4f * size;                                                        // the standing places at the rim
            fig(m, CARD, 0, c * q, 0.2f + high / 2 + hop * 1.5f * (i % 2 == 0 ? 1 : 0.4f), s * q, high, 22, 0, -a + PI / 2 + PI * (i & 1) + PI * go, 0);
            arrow(m, i & 1, cos(a + step * 0.5f) * r * 0.93f, 0.9f + hop, sin(a + step * 0.5f) * r * 0.93f, 1.8f * size, -sin(a + step * 0.5f), cos(a + step * 0.5f), 0);
        }
        seal(m, 0.05f, r * 0.5f * open, left);
        chase(m, 0, 0.08f, 0, 0, 1, 0, r * open, 0.8f, go * step * 4 + t * 0.03f, left);
        chase(m, 0, 5.2f, 0, 0, 1, 0, r * 0.5f * open, 0.65f, t * 0.14f, left);                            // the same mark hung over the field
        for (int k = 0; k < 2; k++) {
            float a = t * 0.11f + k * PI;
            fig(m, DUO, k, cos(a) * r * 0.3f, 4.6f + sin(a * 2) * 0.6f, sin(a) * r * 0.3f, 1.4f * size, 16, a, a, 0);
        }
        if (t < 7) m.light(0, 2, 0, r * 0.5f * (1 - t / 7), SUN, 0.8f);
    }
    /** Where a foe was lifted away: the frame of its place spins, and its shape leaves it upward. */
    private static void shuffled(MagicMesh m, float t, float dur, float p) {
        float g = -1.2f, up = ease(t / 4), left = 1 - smooth((t - dur * 0.72f) / (dur * 0.28f)), h = 1.0f * p;
        for (int i = 0; i < 3; i++) {
            float q = h * (1.35f - i * 0.18f) * up, y = g + 0.15f + i * 1.6f * up, a = t * (i == 1 ? -0.22f : 0.22f) + i * 0.6f;
            for (int k = 0; k < 4; k++) {
                float b = a + k * PI / 2, c = cos(b), s = sin(b);
                box(m, c * q, y, s * q, c * 0.15f * left, 0, s * 0.15f * left, 0, 0.15f * left, 0, -s * q, 0, c * q, i == 1 ? BLUED : GOLDD, i == 1 ? BLUE : GOLD, 1);
            }
        }
        float u = ease(t / 18);
        ghost(m, GHOST_BLUE, 0, g + 1.2f + u * 3.4f, 0, 2.2f * (1 - 0.4f * u), t * 0.5f, 1 - smooth((t - 12) / 12));
        for (int i = 0; i < 4; i++) {                                                                      // the cards of its place spiral up after it
            float a = i * PI / 2 + t * 0.3f;
            card(m, cos(a) * h * 1.25f, g + 0.9f + u * (1.0f + i * 0.8f), sin(a) * h * 1.25f, 1.25f * up * left, -a + PI / 2 + t * 0.4f, 0.15f);
        }
        for (int i = 0; i < 2; i++) {
            float a = t * 0.25f + i * PI;
            arrow(m, i, cos(a) * h * 1.7f, g + 1.3f, sin(a) * h * 1.7f, 1.7f * up * left, -sin(a), cos(a), 0);
        }
        bits(m, 0, 0.2f, 0, g, 2.0f, t / dur, 10, 61, 0.14f);
    }
}
