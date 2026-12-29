package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowWet.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Copy (Imitation) Magic, one drawing for every spell: paper, ink and pale blue light, and nothing happens only once; every thing has a slightly shifted repeat of itself. */
final class CopySpells extends MagicArt {
    private static final String[] PAGES = {"echo_bolt", "copy", "mimic_volley", "reflection_double", "borrowed_strike", "echo_step", "touch_and_learn", "returned_blow",
            "delayed_echo", "mimic_fan", "imitated_fetters", "copycat_pounce", "hall_of_echoes", "chorus_of_copies", "perfect_reproduction"};
    private static final int INK = 0xFF1E1850, DEEP = 0xFF34429A, BLUE = 0xFF4C78F0, GLOW = 0xFF8FA8FF, SIL = 0xFFF0F5FF, PAPER = 0xFFFFF6DC, PAPERD = 0xFFA88A58,
            RED = 0xFFE83C54, DRED = 0xFF5A0A1E, LIFE = 0xFF8CF070, DLIFE = 0xFF1C6A28, OWN = 0xFF6B4A34, WHITE = 0xFFFFFFFF, ECHO = 0xFF7C9CFF, ECHO2 = 0xFF4A5CC8;
    private static final int KIT = NAMES.length - 1;
    private static final PaintFigure DOUBLE = new PaintFigure("copy_double", KIT), SWORD = new PaintFigure("copy_sword", KIT), ARROW = new PaintFigure("copy_arrow", KIT),
            FIST = new PaintFigure("copy_fist", KIT), HAND = new PaintFigure("copy_hand", KIT);
    private static final int HEAD = 1, ARMR = 2, ARML = 3, LEGR = 4, LEGL = 5;

    @Override String[] pages() { return PAGES; }

    @Override boolean cast(MagicMesh m, int s, float t, float dur, float len, float p) {
        switch (s) {
            case 0 -> echoBolt(m, t, dur, len, p);
            case 2 -> volley(m, t, dur, len, p);
            case 4 -> strike(m, t, dur, len, p);
            case 5 -> step(m, t, dur, len);
            case 8 -> punch(m, t, dur, len, p);
            case 9 -> fan(m, t, dur, len);
            case 10 -> fetters(m, t, dur, len);
            case 11 -> pounce(m, t, dur, len);
            default -> { return false; }
        }
        return true;
    }
    @Override boolean zone(MagicMesh m, int s, float t, float dur, float r) {
        switch (s) {
            case 6 -> touch(m, t, dur, r);
            case 8 -> again(m, t, dur, r);
            case 12 -> hall(m, t, dur, r);
            case 13 -> chorus(m, t, dur, r);
            case 14 -> reproduce(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }
    @Override boolean burst(MagicMesh m, int s, float t, float dur, float p) {
        switch (s) {
            case 1 -> copyBooks(m, t, dur, p);
            case 2 -> volleyHit(m, t, dur, p);
            case 3 -> decoy(m, t, dur);
            case 7 -> returned(m, t, dur);
            default -> { return false; }
        }
        return true;
    }

    // ------------------------------------------------------------------ shared pieces
    /** A straight line with a width, dark or bright. */
    private static void line(MagicMesh m, float ax, float ay, float az, float bx, float by, float bz, float w, int c, boolean light) {
        m.point(ax, ay, az, w, c); m.point(bx, by, bz, w, c); m.ribbon(RIBBON, light, 0, 0.3f);
    }
    /** A line that reads by day and by night: a saturated band with a pale heart. */
    private static void edge(MagicMesh m, float ax, float ay, float az, float bx, float by, float bz, float w, int c, float a) {
        line(m, ax, ay, az, bx, by, bz, w, alpha(c, a), false); line(m, ax, ay, az, bx, by, bz, w * 0.4f, alpha(SIL, a), true);
    }
    /** A square frame (the shape of a page), middle at x, y, z, spanned by two half sides u and v: the copy's mark instead of a round ring. */
    private static void frame(MagicMesh m, float x, float y, float z, float ux, float uy, float uz, float vx, float vy, float vz, float w, int c, float a) {
        if (a < 0.03f) return;
        float ax = x + ux + vx, ay = y + uy + vy, az = z + uz + vz, bx = x - ux + vx, by = y - uy + vy, bz = z - uz + vz, cx = x - ux - vx, cy = y - uy - vy, cz = z - uz - vz, dx = x + ux - vx, dy = y + uy - vy, dz = z + uz - vz;
        edge(m, ax, ay, az, bx, by, bz, w, c, a); edge(m, bx, by, bz, cx, cy, cz, w, c, a); edge(m, cx, cy, cz, dx, dy, dz, w, c, a); edge(m, dx, dy, dz, ax, ay, az, w, c, a);
    }
    /** A frame that stands across the way (faces along x). */
    private static void gate(MagicMesh m, float x, float y, float z, float half, float turn, float w, int c, float a) {
        frame(m, x, y, z, 0, sin(turn) * half, cos(turn) * half, 0, cos(turn) * half, -sin(turn) * half, w, c, a);
    }
    /** A frame on the ground. */
    private static void floor(MagicMesh m, float x, float y, float z, float half, float turn, float w, int c, float a) {
        frame(m, x, y, z, cos(turn) * half, 0, sin(turn) * half, -sin(turn) * half, 0, cos(turn) * half, w, c, a);
    }
    /** Three square frames that jump outwards one after the other, each turned a little: a hit and its echoes. */
    private static void snap(MagicMesh m, float x, float y, float z, float r, float e) {
        if (e < 0 || e >= 1) return;
        for (int k = 0; k < 3; k++) { float f = clamp(e * 1.5f - 0.2f * k); if (f <= 0 || f >= 1) continue; gate(m, x + 0.12f * k, y, z, r * (0.55f + 0.7f * ease(f)) * (1 - 0.1f * k), 0.35f * k + 0.3f * f, 0.15f * r * (1 - f * f) + 0.02f, k == 0 ? BLUE : k == 1 ? ECHO : ECHO2, 1 - f * f * f); }
        for (int i = -2; i <= 2; i++) { float up = r * (1.5f - 0.22f * Math.abs(i)) * ease(e * 2), from = up * e * e; if (up - from > 0.1f) { m.point(x, y + from * 0.9f, z + i * r * 0.2f, 0.02f, alpha(BLUE, 1 - e)); m.point(x, y + mix(from, up, 0.6f), z + i * r * 0.36f, 0.09f * r * (1 - e) + 0.01f, alpha(i % 2 == 0 ? BLUE : DEEP, 1 - e * e)); m.point(x, y + up, z + i * r * 0.48f, 0.01f, alpha(SIL, 1 - e)); m.ribbon(RIBBON, false, 1, 0.5f); } }
        m.light(x, y, z, r * 0.8f, GLOW, 0.8f * (1 - e)); scraps(m, x, y, z, r * 1.2f, e, 12, 5);
    }
    /** Eight long points of force round a blow, and a second turned star of them a moment later. */
    private static void star(MagicMesh m, float x, float y, float z, float r, float e) {
        if (e < 0 || e >= 1) return;
        for (int k = 0; k < 2; k++) {
            float f = clamp(e * 1.4f - 0.3f * k); if (f <= 0 || f >= 1) continue;
            for (int i = 0; i < 8; i++) {
                float a = i * PI / 4 + 0.39f * k, far = r * (i % 2 == 0 ? 1 : 0.65f) * (0.45f + 0.65f * ease(f)), near = far * f * 0.85f, c = cos(a), d = sin(a), px = x + 0.2f * k;
                m.point(px, y + d * near, z + c * near, 0.02f, alpha(k == 0 ? BLUE : ECHO2, 1 - f)); m.point(px, y + d * mix(near, far, 0.4f), z + c * mix(near, far, 0.4f), 0.17f * r * (1 - f * f) + 0.01f, alpha(k == 0 ? (i % 2 == 0 ? BLUE : SIL) : ECHO2, 1 - f * f * f)); m.point(px, y + d * far, z + c * far, 0.01f, alpha(k == 0 ? BLUE : ECHO2, 1 - f)); m.ribbon(RIBBON, false, 1, 0);
            }
        }
        m.light(x, y, z, r * 0.6f, GLOW, 1 - e);
    }
    /** A copy that breaks: splinters of blue crystal thrown out from a point. */
    private static void shatter(MagicMesh m, float x, float y, float z, float r, float e) {
        if (e < 0 || e >= 1) return;
        float left = 1 - e * e;
        for (int i = 0, n = m.some(11, 6); i < n; i++) {
            float a = way(i, n, 0), b = way(i, n, 1), c = way(i, n, 2), d = r * (0.15f + 0.6f * ease(e) * (0.6f + 0.4f * rnd(i, 17))), q = r * (0.3f + 0.25f * rnd(i, 19)) * left;
            crystal(m, x + a * d, y + b * d, z + c * d, a * q, b * q, c * q, 0.13f * r * left, i, INK, i % 3 == 0 ? SIL : 0xFF4C84FF, 1);
        }
        m.light(x, y, z, r * 0.8f, BLUE, 1 - e);
    }
    /** Torn scraps of written paper thrown from a point. */
    private static void scraps(MagicMesh m, float x, float y, float z, float reach, float e, int many, int salt) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, n = m.some(many, many / 3); i < n; i++) {
            float d = reach * ease(e) * (0.35f + 0.65f * rnd(i, salt)), q = (0.10f + 0.09f * rnd(i, salt + 1)) * Math.min(reach, 2.2f) * (1 - e * e), a = i * 1.7f + e * 9;
            float px = x + way(i, n, 0) * d, py = y + way(i, n, 1) * d - 0.4f * reach * e * e, pz = z + way(i, n, 2) * d;
            box(m, px, py, pz, q * cos(a), q * sin(a), 0, -q * 0.7f * sin(a), q * 0.7f * cos(a), 0, 0, 0, q * 0.06f, i % 3 == 0 ? INK : PAPERD, i % 3 == 0 ? BLUE : PAPER, 1);
        }
    }
    /** One written card: middle, half width side (sx,sz), half height; a sheet of paper with three lines of ink. */
    private static void card(MagicMesh m, float x, float y, float z, float sx, float sz, float high, int paper, float a) {
        if (high < 0.04f || a < 0.05f) return;
        float l = Math.max(0.001f, len(sx, 0, sz)), nx = -sz / l, nz = sx / l, side = nx * (m.eye(0) - x) + nz * (m.eye(2) - z) >= 0 ? 1 : -1;
        box(m, x, y, z, sx, 0, sz, 0, high, 0, nx * 0.03f, 0, nz * 0.03f, blend(paper, PAPERD, 0.55f), paper, a);
        frame(m, x + nx * side * 0.05f, y, z + nz * side * 0.05f, sx, 0, sz, 0, high, 0, 0.045f, DEEP, a);
        for (int i = 0; i < 3; i++) { float h = y + high * (0.45f - 0.4f * i), k = i == 2 ? 0.2f : 0.72f; line(m, x - sx * 0.72f + nx * side * 0.06f, h, z - sz * 0.72f + nz * side * 0.06f, x + sx * k + nx * side * 0.06f, h, z + sz * k + nz * side * 0.06f, high * 0.055f, alpha(INK, a), false); }
    }
    /** The outline of a box turned by yaw round y: middle, half sizes. */
    private static void wire(MagicMesh m, float x, float y, float z, float hx, float hy, float hz, float yaw, float w, int c, float a) {
        float co = cos(yaw), si = sin(yaw);
        for (int i = 0; i < 4; i++) {
            float ax = (i == 0 || i == 3 ? -hx : hx), az = i < 2 ? -hz : hz, bx = (i == 0 || i == 1 ? hx : -hx), bz = i == 1 || i == 2 ? hz : -hz;
            if (i == 0) { bx = hx; bz = -hz; } else if (i == 1) { ax = hx; az = -hz; bx = hx; bz = hz; } else if (i == 2) { ax = hx; az = hz; bx = -hx; bz = hz; } else { ax = -hx; az = hz; bx = -hx; bz = -hz; }
            float px = x + ax * co + az * si, pz = z - ax * si + az * co, qx = x + bx * co + bz * si, qz = z - bx * si + bz * co;
            line(m, px, y - hy, pz, qx, y - hy, qz, w, alpha(c, a), false); line(m, px, y + hy, pz, qx, y + hy, qz, w, alpha(c, a), false); line(m, px, y - hy, pz, px, y + hy, pz, w, alpha(c, a), false);
        }
    }
    /** The outline of a person, feet at x, y, z, {@code h} blocks tall, looking along (sin yaw, cos yaw): the echo that is left of somebody. */
    private static void ghost(MagicMesh m, float x, float y, float z, float h, float yaw, int c, float a) {
        if (a < 0.03f) return;
        float u = h / 32, co = cos(yaw), si = sin(yaw), w = 0.014f * h + 0.008f;
        wire(m, x, y + 28 * u, z, 4 * u, 4 * u, 4 * u, yaw, w, c, a); wire(m, x, y + 18 * u, z, 4 * u, 6 * u, 2 * u, yaw, w, c, a);
        for (int e = -1; e < 2; e += 2) { wire(m, x + 6 * u * e * co, y + 18 * u, z - 6 * u * e * si, 2 * u, 6 * u, 2 * u, yaw, w, c, a); wire(m, x + 2 * u * e * co, y + 6 * u, z - 2 * u * e * si, 2 * u, 6 * u, 2 * u, yaw, w, c, a); }
    }
    /** The double: feet at x, y, z, h blocks tall; arms and legs turned; painted only above {@code from} (it peels away from the feet up). */
    private static void person(MagicMesh m, float x, float y, float z, float h, float yaw, float arr, float arl, float legs, float spread, float from, int tone) {
        if (h < 0.1f || from > h) return;
        PaintFigure.rest(); PaintFigure.bend(ARMR, arr, 0, -spread); PaintFigure.bend(ARML, arl, 0, spread); PaintFigure.bend(LEGR, legs, 0, 0); PaintFigure.bend(LEGL, -legs, 0, 0);
        DOUBLE.draw(m, x, y, z, h / 32, yaw, 0, from - 0.001f, 99, 0.12f, tone);
    }
    /** A thing of the kit with its own roll, at a point, nose along yaw and tipped. */
    private static void thing(MagicMesh m, PaintFigure f, float x, float y, float z, float size, float yaw, float tip, float roll, int tone) {
        PaintFigure.rest(); PaintFigure.bend(0, 0, 0, roll); f.draw(m, x, y, z, size, yaw, tip, -99, 99, 0.1f, tone);
    }

    // ------------------------------------------------------------------ the book and its writing, as Copy Magic's approved look has them
    private static void page(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float ux, float uy, float uz, float wide, float high, float written, int salt) {
        if (high < 0.03f) return; float sx = uy * nz - uz * ny, sy = uz * nx - ux * nz, sz = ux * ny - uy * nx, side = nx * (m.eye(0) - x) + ny * (m.eye(1) - y) + nz * (m.eye(2) - z) >= 0 ? 1 : -1; int rows = m.some(5, 2);
        for (int i = 0; i <= rows; i++) for (int k = 0; k < 3; k++) { float f = i * 2f / rows - 1, e = k - 1, b = 0.05f * (f * f - 0.3f) * high + 0.10f * wide * e * e; int c = blend(PAPER, PAPERD, (k == 1 ? 0 : 0.3f) + (i == 0 || i == rows ? 0.2f : 0)); m.node(x + sx * e * wide - ux * f * high + nx * b, y + sy * e * wide - uy * f * high + ny * b, z + sz * e * wide - uz * f * high + nz * b, 0.4f, 0.4f, c); } m.net(MOON, false, 3);
        for (int i = 0, n = m.some(6, 2); i < n; i++) { float f = -0.72f + 1.45f * i / n, go = clamp(written * n - i); if (go < 0.05f) continue; float b = 0.05f * (f * f - 0.3f) * high + 0.03f * high * side + 0.02f * side, from = -0.74f, to = mix(from, 0.74f - 0.5f * (i % 3 == 2 ? 1 : 0.3f * rnd(i, salt)), go), h = 0.045f * high; for (int k = 0; k < 4; k++) { float e = k % 2 == 0 ? from : to, g = f + (k < 2 ? -h : h) / high, q = b + 0.10f * wide * e * e; m.node(x + sx * e * wide - ux * g * high + nx * q, y + sy * e * wide - uy * g * high + ny * q, z + sz * e * wide - uz * g * high + nz * q, 0.4f, 0.4f, INK); } m.net(MOON, false, 2); }
    }
    private static void book(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float ux, float uy, float uz, float s, float open, float left, float right, int cover) {
        if (s < 0.04f) return; float sx = uy * nz - uz * ny, sy = uz * nx - ux * nz, sz = ux * ny - uy * nx, a = mix(1.45f, 0.30f, open), c = cos(a), d = sin(a);
        for (int e = -1; e < 2; e += 2) {
            float px = sx * e * c + nx * d, py = sy * e * c + ny * d, pz = sz * e * c + nz * d, qx = nx * c - sx * e * d, qy = ny * c - sy * e * d, qz = nz * c - sz * e * d, w = 0.40f * s, hx = x + px * w, hy = y + py * w, hz = z + pz * w;
            box(m, hx - qx * 0.05f * s, hy - qy * 0.05f * s, hz - qz * 0.05f * s, px * 0.44f * s, py * 0.44f * s, pz * 0.44f * s, ux * 0.60f * s, uy * 0.60f * s, uz * 0.60f * s, qx * 0.035f * s, qy * 0.035f * s, qz * 0.035f * s, blend(cover, 0xFF000000, 0.55f), cover, 1);
            box(m, hx - qx * 0.005f * s, hy - qy * 0.005f * s, hz - qz * 0.005f * s, px * 0.39f * s, py * 0.39f * s, pz * 0.39f * s, ux * 0.54f * s, uy * 0.54f * s, uz * 0.54f * s, qx * 0.025f * s, qy * 0.025f * s, qz * 0.025f * s, PAPERD, PAPER, 1);
            page(m, hx + qx * 0.04f * s, hy + qy * 0.04f * s, hz + qz * 0.04f * s, qx, qy, qz, ux, uy, uz, 0.38f * s, 0.53f * s, e < 0 ? left : right, 3 + e);
        }
    }
    /** Lines of writing that fly from a to b in an arc, letter after letter; g 0..1. */
    private static void script(MagicMesh m, float ax, float ay, float az, float bx, float by, float bz, float high, float s, float g, int many, int ink, int glow) {
        for (int i = 0, n = m.some(many, many / 3); i < n; i++) { float f = clamp(g * 1.9f - 0.9f * i / n), in = smooth(Math.min(f, 1 - f) * 7); if (f <= 0 || f >= 1) continue; float o = (rnd(i, 4) - 0.5f) * 0.6f * s * in, x = mix(ax, bx, f) + 0.4f * s * (rnd(i, 6) - 0.5f) * in, y = mix(ay, by, f) + high * 4 * f * (1 - f) * (0.75f + 0.5f * rnd(i, 5)) + o, z = mix(az, bz, f), h = s * 0.03f * in, l = s * (0.05f + 0.09f * rnd(i, 2)) * in, a = 0.5f * sin(i * 2.4f + g * 9); box(m, x, y, z, 0, l * sin(a), l * cos(a), 0, h * cos(a), -h * sin(a), h, 0, 0, ink, i % 3 == 0 ? glow : ink, 1); if (i % 4 == 0) m.light(x, y, z, 0.22f * s, glow, 0.8f * in); }
    }

    // ------------------------------------------------------------------ the spells
    /** Echo Bolt: a great copied arrow leaves a square gate of ink; two paler echoes of it come from wide on either side and strike a moment after the first. */
    private static void echoBolt(MagicMesh m, float t, float dur, float len, float p) {
        float fly = Math.max(5, len / 2), end = smooth((t - dur + 4) / 4), near = Math.max(0.3f, Math.min(1, len / 9));
        for (int k = 0; k < 3; k++) { float e = (t - k * 1.2f) / 10; if (e > 0 && e < 1) gate(m, 1.7f + 0.9f * k, 0, 0.3f * k, (2.1f + 0.9f * e - 0.2f * k) * ease(e * 3), 0.25f * k, 0.17f * (1 - e) + 0.02f, k == 0 ? BLUE : ECHO2, 1 - e * e); }
        for (int k = 2; k >= 0; k--) {
            float g = clamp((t - 2.4f * k) / fly); if (t < 2.4f * k) continue;
            float z = k == 0 ? 0 : (k == 1 ? -1 : 1) * mix(3.4f, 1.9f, g), y = k == 0 ? 0.1f : 0.9f - 0.5f * k * g, size = p * (k == 0 ? 0.23f : 0.19f) * (1 - end) * near, x = mix(2.4f - 0.5f * k, Math.max(2.6f, len - 2.2f - 0.3f * k), g);
            thing(m, ARROW, x, y, z, size, PI / 2, 0, 0.785f + t * 0.25f, k == 0 ? WHITE : k == 1 ? ECHO : ECHO2);
            if (g < 1) {
                for (int i = -1; i < 2; i += 2) { m.point(Math.max(1.4f, x - 7), y, z + i * 0.7f, 0.01f, alpha(BLUE, 0)); m.point(x - 1.6f, y, z + i * 0.6f, 0.2f - 0.04f * k, alpha(k == 0 ? BLUE : ECHO2, 0.95f)); m.ribbon(RIBBON, false, 1, 1); }
                if (k == 0) for (int i = 0; i < 3; i++) { float q = x - 0.6f - 2.4f * i; if (q > 1.8f) gate(m, q, y, z, (2.1f - 0.3f * i) * p, 0.785f * (i % 2) + t * 0.06f, 0.2f - 0.045f * i, i == 0 ? BLUE : ECHO2, 1 - 0.22f * i); }
                else wire(m, x - 2.6f, y, z, 0.7f, 0.4f, 0.4f, 0, 0.05f, ECHO2, 0.8f);
            } else {
                float a = t - 2.4f * k - fly, jolt = 0.35f * (1 - ease(a / 4)), side = k == 0 ? 0 : k == 1 ? -1 : 1;
                float ax = k == 0 ? -1.9f : -1.3f, ay = k == 0 ? 0.1f : 1.7f, az = side * 1.9f, l = len(ax, ay, az);
                thing(m, ARROW, len + ax * (1 + jolt) * near, ay * (1 + jolt) * near, az * (1 + jolt) * near, 0.16f * p * (1 - end) * near, (float) Math.atan2(-ax, -az), (float) Math.atan2(ay, len(ax, 0, az)), 0.785f, k == 0 ? WHITE : k == 1 ? ECHO : ECHO2);
                snap(m, len - 0.3f, ay * 0.25f, az * 0.25f, (2.4f - 0.4f * k) * p, a / Math.max(8, dur - fly - 2.4f * k));
                for (int q = 0; q < 2; q++) { float e = clamp(a / 9 - 0.2f * q), h = 2.9f * p * ease(e) * (k == 0 ? 1 : 0.8f); if (e > 0 && e < 1) { m.point(len - 0.2f, -h * 0.5f, side * h * 0.8f - (q * 0.3f), 0.02f, alpha(k == 0 ? BLUE : ECHO2, 1 - e)); m.point(len - 0.2f, q * 0.2f, -(q * 0.3f), 0.28f * (1 - e * e) * p + 0.01f, alpha(k == 0 ? BLUE : ECHO2, 1 - e * e)); m.point(len - 0.2f, h * 0.9f, -side * h * 0.8f - (q * 0.3f), 0.02f, alpha(SIL, 1 - e)); m.ribbon(RIBBON, false, 1, 0.5f); } }
            }
        }
    }

    /** Copy: the other mage's book (red) opens at one side, an empty one at the other; the writing crosses in a high arc, both pages flash, and the copy stands full. */
    private static void copyBooks(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), open = ease(e * 7) * (1 - smooth((e - 0.82f) / 0.14f)), s = 1.75f * p * smooth(e * 11) * (1 - smooth((e - 0.9f) / 0.1f)), run = clamp((e - 0.14f) / 0.56f), done = clamp(1 - Math.abs(e - 0.72f) * 8);
        float x = 2.6f, y = -0.45f + 0.05f * sin(t * 0.3f), z = 1.75f, nx = -0.78f, ny = 0.62f, nz = 0, ux = 0.62f, uy = 0.78f, uz = 0;
        book(m, x, y, -z, nx, ny, nz, ux, uy, uz, s, open, 1 - 0.6f * run, 1 - 0.6f * run, 0xFF8A1C2C);
        book(m, x, y, z, nx, ny, nz, ux, uy, uz, s, open, clamp(run * 2.2f - 0.2f), clamp(run * 2.2f - 1.1f), 0xFF34429A);
        script(m, x, y + 0.3f, -z, x, y + 0.3f, z, 1.6f, 1.9f * p, run, 36, DRED, RED);
        script(m, x + 0.4f, y + 0.1f, -z, x + 0.4f, y + 0.1f, z, 0.9f, 1.6f * p, clamp(run * 1.3f - 0.3f), 24, INK, BLUE);
        for (int k = 0; k < 2; k++) { float side = k == 0 ? -z : z; frame(m, x + 0.55f, y + 0.15f, side + 0.16f, 0, 0, 0.82f * s / 1.75f, 0, 0.66f * s / 1.75f, 0, 0.04f, k == 0 ? RED : BLUE, 0.85f * open); }
        if (done > 0) { m.light(x, y + 0.2f, z, 1.5f, GLOW, done); gate(m, x + 0.2f, y + 0.2f, z, 0.9f + 1.0f * (1 - done), 0, 0.08f * done, BLUE, done); gate(m, x + 0.6f, y + 0.35f, z + 0.25f, 0.7f + 0.9f * (1 - done), 0.3f, 0.05f * done, ECHO2, done); }
        for (int k = 0; k < 3; k++) { float f = clamp((t - 2 - 4 * k) / 14); if (f > 0 && f < 1) gate(m, x + 1.0f + 0.3f * k, 0.2f, 0.2f * k, mix(1.4f, 2.6f - 0.25f * k, ease(f)), 0.16f * k, 0.11f * (1 - f) + 0.015f, k == 0 ? BLUE : ECHO2, 1 - f); }
        scraps(m, x, y, z, 1.6f, (e - 0.72f) / 0.28f, 10, 9);
    }

    /** Mimic Volley: four identical copied missiles, a blue crystal in front of its written card, leave from round the shoulders in wide arcs and close on the foe. */
    private static void volley(MagicMesh m, float t, float dur, float len, float p) {
        float fly = 0.72f * dur;
        for (int k = 0; k < 4; k++) {
            float z0 = k < 2 ? (k == 0 ? -2.4f : 2.4f) : (k == 2 ? -1.3f : 1.3f), y0 = k < 2 ? 0.2f : 1.5f, g = clamp((t - 0.5f * k) / fly), appear = ease(t / 3f);
            if (g >= 1) continue;
            float x = mix(1.2f, len, g * g * 0.45f + 0.55f * g), bow = (1 - g * g), y = y0 * bow + 0.9f * sin(PI * g) * (k < 2 ? 0.4f : 1), z = z0 * (bow + 0.5f * sin(PI * g));
            float dx = len - 1.2f, dy = -y0 * 2 * g + 2.6f * cos(PI * g) * (k < 2 ? 0.4f : 1), dz = z0 * (-2 * g + 1.5f * cos(PI * g)), l = Math.max(0.01f, len(dx, dy, dz)); dx /= l; dy /= l; dz /= l;
            crystal(m, x, y, z, dx * 1.6f * appear, dy * 1.6f * appear, dz * 1.6f * appear, 0.5f * appear, t * 0.5f + k, INK, 0xFF5C94FF, 1);
            m.light(x + dx * 0.6f, y + dy * 0.6f, z + dz * 0.6f, 0.8f * appear, BLUE, 0.9f);
            for (int i = 0; i < 2; i++) { float q = 0.6f + 0.9f * i, h = (0.95f - 0.25f * i) * appear, tw = 0.785f + 0.3f * i; frame(m, x - dx * q, y - dy * q, z - dz * q, -dz * h * cos(tw), sin(tw) * h, dx * h * cos(tw), dz * h * sin(tw), cos(tw) * h, -dx * h * sin(tw), 0.11f - 0.03f * i, i == 0 ? BLUE : ECHO2, 1 - 0.3f * i); }
            m.point(mix(1.2f, x, 0.45f), y - dy * 2.4f, z - dz * 2.4f, 0.01f, alpha(BLUE, 0)); m.point(x - dx * 0.4f, y - dy * 0.4f, z - dz * 0.4f, 0.28f, alpha(BLUE, 0.9f)); m.ribbon(RIBBON, false, 1, 1);
        }
        if (t < 8) for (int k = 0; k < 4; k++) card(m, 1.2f, k < 2 ? 0.2f : 1.5f, k < 2 ? (k == 0 ? -2.4f : 2.4f) : (k == 2 ? -1.3f : 1.3f), 0, 0.42f * (1 - t / 8), 0.58f * (1 - t / 8), PAPER, 1);
        shatter(m, len - 0.3f, 0, 0, 2.6f * p * 1.4f, (t - fly) / (dur - fly));
    }

    /** Where the volley lands: four long copies stab in from above and the sides, a square frame closes each way, then all break. */
    private static void volleyHit(MagicMesh m, float t, float dur, float p) {
        float e = t / dur, in = ease(t / 3), left = 1 - smooth((e - 0.45f) / 0.25f);
        if (left > 0.03f) for (int k = 0; k < 4; k++) {
            float side = k % 2 == 0 ? 1 : -1, up = k < 2 ? 1 : 0.15f, dy = -up, dz = -side, dx = 0, l = len(dx, dy, dz); dy /= l; dz /= l; float back = 0.45f + 2.2f * (1 - in), x = k < 2 ? -0.15f : 0.15f, y = -dy * (back + 2.0f * p), z = -dz * (back + 2.0f * p);
            crystal(m, x, y, z, 0, dy * 2.0f * p, dz * 2.0f * p, 0.42f * p * left, t * 0.4f + k, INK, k % 3 == 0 ? 0xFF8FB4FF : 0xFF4C84FF, 1);
            frame(m, x, y * 0.95f, z * 0.95f, 0.6f * p, 0, 0, 0, -dz * 0.6f * p, dy * 0.6f * p, 0.11f, k < 2 ? BLUE : ECHO2, left);
        }
        for (int k = 0; k < 2; k++) { float f = clamp((e - 0.12f - 0.14f * k) * 1.8f); if (f > 0 && f < 1) floor(m, 0, -0.2f + 2.0f * k * f, 0, p * (1.2f + 1.3f * ease(f)), 0.785f * k + f, 0.2f * (1 - f) + 0.02f, k == 0 ? BLUE : ECHO2, 1 - f * f); }
        if (t > 1) { m.light(0, 0.4f, 0, 2.2f * p, GLOW, 1 - clamp(e * 2.2f)); shatter(m, 0, 0.5f, 0, 3.8f * p, (e - 0.35f) / 0.65f); scraps(m, 0, 0.4f, 0, 2.4f * p, e, 14, 33); }
    }

    /** Reflection Double: a tall pane of ink opens ahead, and out of the caster steps a second one who waves for attention, while outline copies of him peel off to both sides. */
    private static void decoy(MagicMesh m, float t, float dur) {
        float out = ease(t / 8), gone = clamp((t - dur + 14) / 14), from = gone * 2.6f, x = 2.4f * out, z = 1.5f * out, y = -1, yaw = mix(PI / 2, -PI / 2 + 0.55f, smooth((t - 6) / 8));
        float wave = smooth((t - 12) / 6), arm = 2.7f * wave;
        person(m, x, y, z, 2.15f, yaw, arm + 0.35f * sin(t * 0.8f) * wave, -0.15f * sin(t * 0.3f), 0.45f * sin(out * PI), 0.25f * wave, from, WHITE);
        for (int k = 0; k < 3; k++) { float f = clamp((t - 3 - 3 * k) / 10); if (f > 0) ghost(m, x - 0.25f * f * k, y, z + (k == 1 ? -1 : 1) * (0.9f + 0.8f * k) * ease(f), 2.15f, yaw, k == 0 ? BLUE : ECHO2, (1 - gone) * (k == 2 ? 0.75f : 1)); }
        float pane = span(t, 0, 4, 14, 22);
        for (int k = 0; k < 2; k++) frame(m, x * 0.75f + 0.3f * k, 0.15f + 0.1f * k, z * 0.75f - 0.2f * k, 0, 0, 0.8f + 0.12f * k, 0, 1.3f + 0.12f * k, 0, 0.09f - 0.03f * k, k == 0 ? BLUE : ECHO2, pane);
        for (int k = 0; k < 2; k++) floor(m, x, y + 0.04f, z, 0.95f + 0.35f * k, 0.5f * k + t * (k == 0 ? 0.04f : -0.03f), 0.07f - 0.02f * k, k == 0 ? BLUE : ECHO2, (1 - gone) * out);
        scraps(m, x, 0, z, 2.0f, t / 16, 14, 11); scraps(m, x, -0.2f, z, 1.8f, (t - dur + 14) / 14, 18, 21);
        if (gone > 0 && gone < 1) m.light(x, y + from * 0.8f, z, 1.1f, GLOW, 0.8f);
    }

    /** Borrowed Strike: a copied sword as long as a man twice over cuts from high on one side to low on the other, a thick crescent behind it, and two outline repeats of the same cut follow. */
    private static void strike(MagicMesh m, float t, float dur, float len, float p) {
        float r = len, swing = 0.5f * dur, gone = smooth((t - dur + 6) / 6);
        for (int k = 2; k >= 0; k--) {
            float g = clamp((t - 2.4f * k) / swing); if (g <= 0) continue;
            float e = g * g * (3 - 2 * g), a = mix(-1.15f, 1.15f, e), lift = 0.5f * k, fade = (1 - smooth((t - 2.4f * k - swing) / 6)) * (1 - gone), px = 0.7f + 0.35f * k, y = cut(a) + lift;
            int n = m.some(16, 8); float back = Math.min(e * 2.3f, 1.7f);
            for (int o = 0; o < 2; o++) {
                for (int i = 0; i <= n; i++) { float f = i / (float) n, q = a - back * (1 - f), rr = r * (o == 0 ? 0.82f : 0.96f) - 0.2f * k; m.point(px + cos(q) * rr * 0.92f, cut(q) + lift, sin(q) * rr * 0.92f, (o == 0 ? 0.85f : 0.2f) * f * (1 - 0.3f * k) + 0.01f, alpha(o == 0 ? (k == 0 ? BLUE : ECHO2) : SIL, fade * (0.2f + 0.8f * f))); }
                m.ribbon(RIBBON, o == 1, 1, 0.5f);
            }
            if (k == 0) { if (gone < 1) thing(m, SWORD, px + cos(a) * 0.9f, y, sin(a) * 0.9f, 0.14f * (1 - gone), PI / 2 - a, 0.15f, 1.0f, WHITE); }
            else {
                float co = cos(a), si = sin(a), L = r - 0.6f;
                edge(m, px + co * 1.2f, y, si * 1.2f, px + co * L, y, si * L, 0.09f, k == 1 ? BLUE : ECHO2, fade);
                edge(m, px + co * 1.4f - si * 0.7f, y, si * 1.4f + co * 0.7f, px + co * 1.4f + si * 0.7f, y, si * 1.4f - co * 0.7f, 0.09f, k == 1 ? BLUE : ECHO2, fade);
                line(m, px + co * (L - 0.9f) - si * 0.34f, y, si * (L - 0.9f) + co * 0.34f, px + co * L, y, si * L, 0.07f, alpha(k == 1 ? BLUE : ECHO2, fade), false); line(m, px + co * (L - 0.9f) + si * 0.34f, y, si * (L - 0.9f) - co * 0.34f, px + co * L, y, si * L, 0.07f, alpha(k == 1 ? BLUE : ECHO2, fade), false);
            }
        }
        for (int i = -1; i < 2; i++) { float a = i * 0.65f, e = (t - swing * (0.5f + 0.3f * i)) / 9; if (e > 0 && e < 1) { float x = 0.7f + cos(a) * r * 0.85f, z = sin(a) * r * 0.85f, y = cut(a), g = ease(e * 2); edge(m, x, y + 1.3f, z + 0.7f * i, x, mix(y + 1.3f, y - 1.3f, g), z + mix(0.7f * i, -0.7f * i - 0.01f, g), 0.14f * (1 - e), BLUE, 1 - e * e); scraps(m, x, y, z, 1.6f, e, 8, 7 + i); } }
    }
    /** How high the cut is at an angle of its swing: from over the head on one side down to the knee on the other. */
    private static float cut(float a) { return 0.15f - 0.95f * clamp((a + 1.15f) / 2.3f) * 2 + 0.95f; }

    /** Echo Step: the one who stepped stays behind three times over, a printed double where he stood and two outlines on the way, each peeling into scraps from the feet up. */
    private static void step(MagicMesh m, float t, float dur, float len) {
        for (int k = 0; k < 3; k++) {
            float x = len * (k == 0 ? 0 : k == 1 ? 0.3f : 0.58f), born = k * 2.5f, a = t - born; if (a < 0) continue;
            float go = clamp((t - (dur - 14) - k * 2) / 10), z = k == 0 ? -1.15f : (k == 1 ? 1.25f : -1.0f);
            if (k == 0) person(m, x, -1, z, 2.05f, PI / 2, -0.6f, 0.6f, 0.55f, 0, go * 2.3f, WHITE);
            else ghost(m, x, -1, z, 2.05f, PI / 2, k == 1 ? BLUE : ECHO2, ease(a / 3) * (1 - go));
            ghost(m, x - 0.3f, -0.9f, z + 0.18f, 2.05f, PI / 2, ECHO2, (k == 0 ? 0.85f : 0.45f) * (1 - go) * ease(a / 4));
            floor(m, x, -0.97f, z, 0.65f + 0.3f * clamp(a / 10), 0.3f * k + a * 0.03f, 0.07f, k == 0 ? BLUE : ECHO2, 1 - go);
            scraps(m, x, -0.2f, z, 1.7f, (a - 1) / 13, 9, 31 + k); scraps(m, x, -0.3f, z, 1.5f, go, 10, 41 + k);
        }
        for (int i = -1; i < 2; i++) { float z = i * 0.55f, y = -0.2f + (i == 0 ? 0.55f : -0.15f), head = len * ease((t - 1 - Math.abs(i)) / 7), tail = len * ease((t - 4 - Math.abs(i)) / 11); if (head - tail > 0.3f) { m.point(tail, y, z, 0.01f, alpha(BLUE, 0)); m.point(head - 0.4f, y, z, i == 0 ? 0.2f : 0.11f, alpha(BLUE, 0.95f)); m.ribbon(RIBBON, false, 1, 1); } }
    }

    /** Touch and Learn: printed hands reach out from all round the caster, touch, and draw green vigour back in; behind each hand lags its outline. */
    private static void touch(MagicMesh m, float t, float dur, float r) {
        float gone = smooth((t - dur + 7) / 7), reach = ease(t / (0.3f * dur)) - 0.35f * smooth((t - 0.55f * dur) / (0.3f * dur));
        int n = 6;
        for (int i = 0; i < n; i++) {
            float a = i * TAU / n + 0.5f, co = cos(a), si = sin(a), d = 0.8f + (r - 1.45f) * reach, y = 0.95f + 0.2f * (i % 2);
            PaintFigure.rest(); PaintFigure.bend(1, 0.55f * smooth((t - 0.3f * dur) / 5), 0, 0);
            HAND.draw(m, co * d, y, si * d, 0.07f * (1 - gone), PI / 2 - a, -0.2f, -99, 99, 0.1f, WHITE);
            float lag = Math.max(0.3f, d - 0.55f);
            frame(m, co * (lag - 0.25f), y, si * (lag - 0.25f), -si * 0.34f, 0, co * 0.34f, 0, 0.34f, 0, 0.04f, ECHO2, (1 - gone) * reach);
            float touch = (t - 0.3f * dur) / (0.45f * dur);
            if (touch > 0 && touch < 1) { for (int q = 0; q < 2; q++) { float f = clamp(touch * 1.4f - 0.3f * q), h = 0.2f + 0.3f * ease(f); if (f > 0 && f < 1) frame(m, co * (r * 0.96f + 0.12f * q), y, si * (r * 0.96f + 0.12f * q), -si * h, 0, co * h, 0, h, 0, 0.07f * (1 - f) + 0.01f, q == 0 ? LIFE : ECHO2, 1 - f * f); } m.light(co * r * 0.95f, y, si * r * 0.95f, 0.6f, LIFE, 1 - touch); }
            for (int k = 0, q = m.some(5, 2); k < q; k++) {
                float f = clamp((t - 0.32f * dur - k * 1.3f) / (0.5f * dur)); if (f <= 0 || f >= 1) continue;
                float rr = mix(r, 0.45f, f * f), aa = a + 1.1f * f, h = y + 0.8f * sin(PI * f) - 0.3f * f, back = Math.max(0, f - 0.2f), br = mix(r, 0.45f, back * back), ba = a + 1.1f * back;
                crystal(m, cos(aa) * rr, h - 0.11f, sin(aa) * rr, 0, 0.22f, 0, 0.08f, t * 0.4f + k, DLIFE, LIFE, 1);
                m.point(cos(ba) * br, y + 0.8f * sin(PI * back) - 0.3f * back, sin(ba) * br, 0.01f, alpha(LIFE, 0)); m.point(cos(aa) * rr, h, sin(aa) * rr, 0.07f, alpha(LIFE, 0.95f)); m.ribbon(RIBBON, false, 1, 1);
                m.light(cos(aa) * rr, h, sin(aa) * rr, 0.25f, LIFE, 0.8f);
            }
        }
        for (int k = 0; k < 2; k++) floor(m, 0, 0.04f, 0, r * ease(t / 7) * (0.72f - 0.14f * k), t * (k == 0 ? 0.03f : -0.045f) + k * 0.785f, 0.1f - 0.03f * k, k == 0 ? BLUE : ECHO2, 1 - gone);
    }

    /** Returned Blow: four written pages circle the caster like shields; red blows fly at them, are stamped on the page, and pale blue copies fly back the way they came. */
    private static void returned(MagicMesh m, float t, float dur) {
        float in = ease(t / 8), gone = smooth((t - dur + 10) / 10), left = 1 - gone, spin = t * 0.045f;
        for (int i = 0; i < 4; i++) {
            float a = spin + i * PI / 2 + 0.6f, co = cos(a), si = sin(a), r = 1.75f * in;
            card(m, co * r, -0.3f, si * r, -si * 0.42f * in, co * 0.42f * in, 0.55f * in, PAPER, left);
            frame(m, cos(a - 0.3f) * (r + 0.1f), -0.3f, sin(a - 0.3f) * (r + 0.1f), -sin(a - 0.3f) * 0.42f, 0, cos(a - 0.3f) * 0.42f, 0, 0.55f, 0, 0.035f, ECHO2, 0.75f * left * in);
        }
        for (int k = 0; k < 2; k++) floor(m, 0, -0.95f, 0, (1.5f + 0.3f * k) * in, spin * (k == 0 ? 1 : -1.3f) + k * 0.785f, 0.08f - 0.02f * k, k == 0 ? BLUE : ECHO2, left);
        float cycle = 24;
        for (int k = 0; k < 2; k++) {
            float tt = t + k * cycle / 2 - 4; if (tt < 0 || t > dur - 12) continue;
            int n = (int) (tt / cycle) * 2 + k; float f = frac(tt / cycle), hit = spin - (f - 0.42f) * cycle * 0.045f + (n % 4) * PI / 2 + 0.6f, at = hit + (0.42f - f) * 0, co = cos(at), si = sin(at), y = -0.3f;
            float yaw = (float) Math.atan2(co, si);
            if (f < 0.42f) { float d = mix(4.6f, 2.0f, f / 0.42f); thing(m, ARROW, co * d, y, si * d, 0.06f, yaw + PI, 0, 0.785f, 0xFFFF4A58); line(m, co * (d + 0.8f), y, si * (d + 0.8f), co * Math.min(5.6f, d + 2.2f), y, si * Math.min(5.6f, d + 2.2f), 0.09f, alpha(RED, 0.9f), false); }
            else if (f < 0.9f) {
                float g = (f - 0.42f) / 0.48f, d = mix(2.0f, 5.0f, g); thing(m, ARROW, co * d, y, si * d, 0.07f * (1 - smooth((g - 0.8f) * 5)), yaw, 0, 0.785f, 0xFF9CC0FF);
                line(m, co * Math.max(1.9f, d - 2.2f), y, si * Math.max(1.9f, d - 2.2f), co * (d - 0.8f), y, si * (d - 0.8f), 0.11f, alpha(BLUE, 1 - g), false);
                if (g < 0.5f) { float r = 0.55f + 1.2f * g; frame(m, co * 1.85f, y, si * 1.85f, -si * r, 0, co * r, 0, r, 0, 0.07f, BLUE, 1 - g * 2); m.light(co * 1.85f, y, si * 1.85f, 0.8f, GLOW, 1 - g * 2); }
            }
        }
        scraps(m, 0, -0.2f, 0, 3, t / 14, 12, 51);
    }

    /** Delayed Echo, the first blow: a printed fist as big as a chest swings in from the shoulder side into the foe, its outlines lagging behind it. */
    private static void punch(MagicMesh m, float t, float dur, float len, float p) {
        float fly = 0.42f * dur, g = clamp(t / fly), end = smooth((t - 0.75f * dur) / (0.25f * dur)), near = Math.max(0.4f, Math.min(1, len / 6)), size = 0.3f * (1 - end) * ease(t / 2) * near, stop = Math.max(len - 1.3f * near, 1.4f + 3.4f * near);
        for (int k = 3; k >= 0; k--) {
            float q = k == 0 ? g : clamp((t - 1.6f * k) / fly); if (k > 0 && t < 1.6f * k) continue;
            float e = q * q * (3 - 2 * q), x = mix(Math.min(2.0f + 2 * near, stop), stop, e), z = 2.3f * cos(e * PI / 2), y = 0.2f * cos(e * PI / 2), yaw = PI / 2 + 0.75f * (1 - e) * (e > 0.05f ? 1 : 0.6f), fade = (1 - end) * (1 - 0.22f * k);
            if (k == 0) thing(m, FIST, x, y, z, size, yaw, 0, 0.3f, WHITE);
            else if (near < 0.8f) continue;
            else { wire(m, x, y + 0.14f * k, z, 0.7f, 0.75f, 0.85f, yaw, 0.07f, k == 1 ? BLUE : ECHO2, fade); wire(m, x - cos(yaw - PI / 2) * 1.5f, y + 0.14f * k, z + sin(yaw - PI / 2) * 1.5f, 0.55f, 0.52f, 0.8f, yaw, 0.05f, ECHO2, fade * 0.7f); }
        }
        for (int o = 0; o < 2; o++) { int n = m.some(10, 5); for (int i = 0; i <= n; i++) { float e = clamp(g - 0.5f + 0.45f * i / n); m.point(mix(1.2f, len - 2.2f, e), (o == 0 ? 0.8f : -0.7f), 2.5f * cos(e * PI / 2), (o == 0 ? 0.22f : 0.12f) * i / n + 0.01f, alpha(o == 0 ? BLUE : ECHO2, (i / (float) n) * (1 - end))); } m.ribbon(RIBBON, false, 1, 1); }
        for (int k = 0; k < 2; k++) { float e = (t - 2 * k) / 8; if (e > 0 && e < 1) gate(m, 2.0f + k, 0, 2.2f, 1.0f + 0.8f * ease(e), 0.3f * k, 0.12f * (1 - e), k == 0 ? BLUE : ECHO2, 1 - e); }
        for (int i = 0; i < 4; i++) { float at = mix(2.6f, len - 2.0f, i / 3f), a = (t - fly * i / 4f) / 10f; if (a > 0 && a < 1 && len > 5) gate(m, at, 0.2f, 0, (1.7f + 0.2f * i) * (0.5f + 0.5f * ease(a * 3)), 0.3f * i + 0.4f * a, 0.2f * (1 - a) + 0.02f, i % 2 == 0 ? BLUE : DEEP, 1 - a * a); }
        star(m, len - 0.3f, 0.4f, 0, 3.8f * p, (t - fly) / (dur - fly));
    }

    /** Delayed Echo, the copy: a second later the same fist, pale and a little askew, comes down on the foe from above, and the ground takes the print twice. */
    private static void again(MagicMesh m, float t, float dur, float r) {
        float fly = 0.3f * dur, g = clamp(t / fly), end = smooth((t - 0.65f * dur) / (0.35f * dur)), y = mix(5.8f, 2.1f, g * g);
        thing(m, FIST, 0.25f * (1 - g), y + 0.6f, -0.2f * (1 - g), 0.27f * (1 - end) * ease(t / 2), PI / 2, PI / 2, 0.6f, ECHO);
        for (int k = 1; k < 3; k++) wire(m, 0.35f * k, y + 0.6f + 1.4f * k, (k == 1 ? 1.3f : -1.3f) * g, 1.15f, 1.0f, 1.1f, 0.4f * k, 0.07f, k == 1 ? BLUE : ECHO2, (1 - end) * (1 - 0.3f * k));
        for (int i = 0; i < 4; i++) { float a = i * PI / 2 + 0.3f; line(m, cos(a) * 0.8f, y + 1.0f, sin(a) * 0.8f, cos(a) * 0.95f, y + 3.2f, sin(a) * 0.95f, 0.07f, alpha(BLUE, (1 - g) * 0.9f), false); }
        float e = (t - fly) / (dur - fly);
        if (e > 0) {
            for (int k = 0; k < 2; k++) { float f = clamp(e * 1.4f - 0.3f * k); if (f > 0 && f < 1) floor(m, 0.3f * k, 0.05f + 0.02f * k, -0.25f * k, r * (0.7f + 1.1f * ease(f)), 0.45f * k, 0.36f * (1 - f) + 0.02f, k == 0 ? BLUE : ECHO2, 1 - f * f); }
            for (int i = 0; i < 4; i++) { float a = i * PI / 2 + 0.785f, d = r * ease(e); card(m, cos(a) * d, 0.55f * (1 - e) + 0.1f, sin(a) * d, -sin(a) * 0.3f, cos(a) * 0.3f, 0.5f * (1 - e), PAPER, 1 - e); }
            scraps(m, 0, 1.0f, 0, r * 1.5f, e, 20, 61); for (int k = 0; k < 2; k++) { float f = clamp(e * 1.5f - 0.25f * k); if (f > 0 && f < 1) gate(m, 0.2f * k, 1.0f, 0, r * (0.5f + 0.8f * ease(f)), 0.35f * k, 0.18f * (1 - f) + 0.02f, k == 0 ? BLUE : ECHO2, 1 - f * f); } m.light(0, 1.2f, 0, r, GLOW, 1 - clamp(e * 2));
        }
    }

    /** One long pointed blade of written paper from its foot along d (unit), its flat side spread along s. */
    private static void leaf(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float sx, float sy, float sz, float length, float wide, float a) {
        for (int i = 0; i < 4; i++) {
            float f = i == 0 ? 0 : i == 1 ? 0.35f : i == 2 ? 0.75f : 1, w = wide * (i == 0 ? 0.18f : i == 1 ? 0.8f : i == 2 ? 1 : 0.02f);
            for (int k = -1; k < 2; k++) m.node(x + dx * length * f + sx * w * k, y + dy * length * f + sy * w * k, z + dz * length * f + sz * w * k, 0.4f, 0.4f, alpha(k == 0 ? PAPER : i == 3 ? DEEP : blend(PAPER, PAPERD, 0.6f), a));
        }
        m.net(MOON, false, 3);
        for (int k = -1; k < 2; k += 2) { float w = wide * k; line(m, x + sx * w * 0.18f, y + sy * w * 0.18f, z + sz * w * 0.18f, x + dx * length * 0.75f + sx * w, y + dy * length * 0.75f + sy * w, z + dz * length * 0.75f + sz * w, 0.05f, alpha(DEEP, a), false);
            line(m, x + dx * length * 0.75f + sx * w, y + dy * length * 0.75f + sy * w, z + dz * length * 0.75f + sz * w, x + dx * length, y + dy * length, z + dz * length, 0.05f, alpha(DEEP, a), false); }
        line(m, x + dx * length * 0.06f, y + dy * length * 0.06f + 0.02f, z + dz * length * 0.06f, x + dx * length * 0.82f, y + dy * length * 0.82f + 0.02f, z + dz * length * 0.82f, 0.055f, alpha(INK, a), false);
    }
    /** Mimic Fan: a great folding fan of written blades snaps open before the caster, then flings every blade out across the cone, outlines of the blades repeating behind them. */
    private static void fan(MagicMesh m, float t, float dur, float len) {
        float open = ease(t / (0.22f * dur)), gone = smooth((t - 0.74f * dur) / (0.26f * dur));
        for (int k = 2; k >= 0; k--) {
            float g = smooth((t - 0.24f * dur - 2.0f * k) / (0.45f * dur));
            if (k > 0 && g <= 0) continue;
            for (int i = -4; i <= 4; i++) {
                float a = i * 0.3f * open, phi = i * 0.235f, up = (1 - g);
                // standing in the open fan, then lying along its own way out
                float dx = mix(0.45f * cos(a), cos(phi), g), dy = mix(0.89f * cos(a), 0.06f, g), dz = mix(sin(a), sin(phi), g), l = len(dx, dy, dz); dx /= l; dy /= l; dz /= l;
                float x = mix(2.3f, 0.4f + cos(phi) * (len - 2.6f), g), y = mix(-1.15f, -0.45f + 0.3f * k + 0.09f * Math.abs(i), g), z = mix(0, sin(phi) * (len - 2.6f), g);
                float sx = mix(-0.45f * sin(a), -sin(phi), g), sy = mix(-0.89f * sin(a), 1.7f, g), sz = mix(cos(a), cos(phi), g), sl = len(sx, sy, sz); sx /= sl; sy /= sl; sz /= sl;
                float length = 2.5f * open * (1 - 0.3f * gone), wide = (0.34f + 0.5f * g) * (1 - gone);
                if (k == 0) { leaf(m, x, y, z, dx, dy, dz, sx, sy, sz, length, wide, 1 - gone);
                    if (g > 0.05f && g < 0.98f) line(m, 0.4f + cos(phi) * Math.max(1.0f, (len - 2.6f) * g - 3), y, sin(phi) * Math.max(0.6f, (len - 2.6f) * g - 3), x, y, z, 0.07f, alpha(BLUE, 0.8f), false); }
                else if (i % 2 == 0) { int col = k == 1 ? BLUE : ECHO2; float al = (1 - gone) * (1 - 0.25f * k), mx = x + dx * length * 0.7f, my = y + dy * length * 0.7f, mz = z + dz * length * 0.7f;
                    line(m, x, y, z, mx + sx * wide, my + sy * wide, mz + sz * wide, 0.045f, alpha(col, al), false); line(m, mx + sx * wide, my + sy * wide, mz + sz * wide, x + dx * length, y + dy * length, z + dz * length, 0.045f, alpha(col, al), false);
                    line(m, x + dx * length, y + dy * length, z + dz * length, mx - sx * wide, my - sy * wide, mz - sz * wide, 0.045f, alpha(col, al), false); line(m, mx - sx * wide, my - sy * wide, mz - sz * wide, x, y, z, 0.045f, alpha(col, al), false); }
            }
        }
        gate(m, 2.3f, -1.1f, 0, 0.35f * open * (1 - smooth((t - 0.3f * dur) / 4)), t * 0.2f, 0.09f, BLUE, 1);
        for (int i = -2; i <= 2; i++) scraps(m, 0.4f + cos(i * 0.45f) * (len - 0.6f), 0.3f, sin(i * 0.45f) * (len - 0.6f), 1.7f, (t - 0.64f * dur) / (0.36f * dur), 9, 71 + i);
    }

    /** One ring of binding round the foe: fills the shared points with a circle. */
    private static int round(float x, float y, float r, float tip, float spin, float half) {
        for (int i = 0; i <= 18; i++) { float a = spin + TAU * i / 18; X[i] = x + cos(a) * r; Y[i] = y + sin(a) * r * tip; Z[i] = sin(a) * r; W[i] = half; }
        return 19;
    }
    /** Imitated Fetters: three other mages' bindings at once, an iron chain, a thorned vine and a rope of water, stream out to one foe and close on it, each with a pale outline twin. */
    private static void fetters(MagicMesh m, float t, float dur, float len) {
        float come = ease(t / 10), shut = ease((t - 8) / 6), gone = smooth((t - dur + 8) / 8), left = 1 - gone, x = mix(2.0f, len, come), r = Math.min(mix(3.0f, 1.4f, shut) + 1.2f * gone, Math.max(0.8f, len - 1.2f));
        chain(m, round(x, -0.55f, r, 0.3f, t * 0.05f, 0), 0.85f, m.some(24, 12), 0xFF23232E, 0xFF8A8FA8, 0xFFE6ECFF, frac(t * 0.05f), 0, left);
        int n = round(x, 0.25f, r * 1.05f, -0.3f, -t * 0.04f, 0.23f * left + 0.01f); for (int i = 0; i < n; i++) Y[i] += 0.14f * sin(i * 1.4f);
        stem(m, n, 5, 0xFF12300E, 0xFF52A032, 0xFF9CE060, 0.2f, t);
        for (int i = 0; i < 9; i++) { float a = -t * 0.04f + TAU * i / 9, q = r * 1.05f, y = 0.25f - 0.3f * sin(a); thorn(m, x + cos(a) * q, y, sin(a) * q, cos(a) * 0.45f * left, (i % 2 == 0 ? 0.36f : -0.3f) * left, sin(a) * 0.45f * left, 0.11f * left, 0xFF1C3A10, 0xFFA8E070); }
        dye(0xFF0E3C8C, 0xFF50B0FF, 0xFFE8FCFF);
        n = round(x, 1.35f, r * 0.8f, 0.18f, t * 0.09f, 0.1f); for (int i = 0; i < n; i++) W[i] = (0.23f + 0.07f * sin(i * 1.9f + t * 0.6f)) * left + 0.01f;
        rope(m, n, 6, left);
        for (int i = 0; i < 6; i++) { float a = t * 0.09f + i * 1.05f; glob(m, x + cos(a) * r * 1.1f, 1.0f + 0.3f * sin(a * 2), sin(a) * r * 1.1f, -sin(a), 0, cos(a), 0.17f * left, 0.6f, t, i, 7, 1); }
        for (int k = 0; k < 3; k++) {
            float y = k == 0 ? -0.55f : k == 1 ? 0.25f : 1.35f, side = k == 0 ? -1 : k == 1 ? 1 : -0.35f;
            int c = k == 0 ? 0xFF6A6F88 : k == 1 ? 0xFF3C8A22 : 0xFF2C80E0;
            floor(m, x + 0.2f, y + 0.25f, 0.2f, r * (1.05f + 0.04f * sin(t * 0.2f + k)), k * 0.5f + t * 0.02f, 0.05f, k == 1 ? ECHO2 : BLUE, 0.85f * left * shut);
            float held = left * (1 - 0.65f * shut);
            for (int o = 0; o < 2; o++) {
                for (int i = 0; i <= 8; i++) { float f = i / 8f * come, wave = 0.3f * sin(f * 9 - t * 0.7f + k * 2) * (1 - f); m.point(mix(1.0f, x, f), mix(-0.6f + 0.2f * k, y, f) + 0.9f * sin(PI * f) * (k == 2 ? 1 : 0.2f) + wave, mix(side * 2.0f, side * r, f) + side * 0.8f * sin(PI * f), (o == 0 ? 0.3f : 0.09f) * (0.4f + 0.6f * f), alpha(o == 0 ? c : SIL, held)); }
                m.ribbon(RIBBON, o == 1, 1.5f, -t * 0.08f);
            }
        }
                for (int e = -1; e < 2; e += 2) for (int k = 0; k < 2; k++) { float z = e * (r + 0.9f + 0.9f * k), h = (2.5f - 0.5f * k) * shut; frame(m, x + 0.3f * k, -1 + h, z, -0.5f, 0, 0.45f * e, 0, h, 0, 0.2f - 0.06f * k, k == 0 ? BLUE : ECHO2, left * shut);
            for (int q = 0; q < 3; q++) line(m, x + 0.3f * k + 0.22f, -1 + h * (0.6f + 0.35f * q), z - 0.19f * e, x + 0.3f * k - (q == 2 ? 0 : 0.22f), -1 + h * (0.6f + 0.35f * q), z + (q == 2 ? 0 : 0.19f * e), 0.07f, alpha(k == 0 ? INK : DEEP, left * shut), false); }
        for (int k = 0; k < 2; k++) floor(m, len, -0.97f, 0, (1.7f + 0.5f * k) * shut, k * 0.785f + t * (k == 0 ? 0.02f : -0.02f), 0.18f, k == 0 ? BLUE : ECHO2, left * shut);
        if (t < 10) for (int k = 0; k < 3; k++) card(m, 1.4f, -0.3f + 0.45f * k, (k - 1) * 2.0f, 0, 0.45f * (1 - t / 10), 0.62f * (1 - t / 10), PAPER, 1);
        scraps(m, len, 0.2f, 0, 2.4f, gone, 12, 81);
    }

    /** A cat's paw of ink on the ground: the pad and four toes. */
    private static void paw(MagicMesh m, float x, float y, float z, float s, int tone, float a) {
        if (a < 0.03f || s < 0.05f) return;
        box(m, x - 0.16f * s, y, z, 0.34f * s, 0, 0, 0, 0.09f, 0, 0, 0, 0.42f * s, INK, tone, a);
        for (int i = 0; i < 4; i++) { float g = (i - 1.5f) * 0.66f, tx = x + (0.20f + 0.66f * cos(g)) * s, tz = z + 0.74f * sin(g) * s; box(m, tx, y + 0.02f, tz, 0.17f * s, 0, 0, 0, 0.09f, 0, 0, 0, 0.16f * s, INK, tone, a); }
    }
    /** Copycat Pounce: square frames flash open round the caster, the double leaps like a cat with his outlines strung out behind, paw prints mark the way, and two sets of three claws rake across the foe. */
    private static void pounce(MagicMesh m, float t, float dur, float len) {
        float fly = 0.4f * dur, hit = Math.max(2, len - 1.5f), end = smooth((t - 0.72f * dur) / (0.28f * dur));
        for (int k = 0; k < 3; k++) { float f = (t - 1.2f * k) / 9; if (f > 0 && f < 1) gate(m, 1.6f + 0.6f * k, 0.1f, 0, 1.2f + 1.3f * ease(f), 0.785f + 0.3f * k, 0.22f * (1 - f) + 0.02f, k == 0 ? BLUE : ECHO2, 1 - f * f); }
        for (int i = 0; i < 6; i++) { float at = mix(1.8f, hit - 0.6f, i / 5f), born = fly * i / 6f, a = smooth((t - born) * 0.7f) * (1 - end); paw(m, at, -1.4f, (i % 2 == 0 ? 1 : -1) * 1.8f, 1.35f * ease((t - born) / 3), i % 2 == 0 ? BLUE : ECHO, a); }
        for (int k = 4; k >= 0; k--) {
            float g = clamp((t - 0.9f * k) / fly); if (g <= 0 || (k > 0 && t > fly + 4)) continue;
            float x = mix(0.8f, hit, g), y = -1 + 1.7f * 4 * g * (1 - g) + 0.5f * g, z = -2.8f * sin(PI * g);
            if (k == 0) {
                person(m, x, y, z, 2.7f, PI / 2, -2.6f + 2.0f * smooth((g - 0.7f) / 0.3f), -2.6f + 2.0f * smooth((g - 0.7f) / 0.3f), 0.9f, 0.45f, end * 3.0f, WHITE);
                if (end < 1) thing(m, SWORD, x + 0.3f, y + 2.7f - 1.7f * smooth((g - 0.7f) / 0.3f), z - 0.6f, 0.095f * (1 - end), PI / 2, mix(-0.9f, 0.7f, smooth((g - 0.7f) / 0.3f)), 1.3f, WHITE);
            } else ghost(m, x, y, z, 2.7f, PI / 2, k < 3 ? BLUE : ECHO2, (1 - 0.18f * k) * (1 - smooth((t - fly) / 4)));
        }
        for (int o = 0; o < 2; o++) { int n = m.some(16, 8); float g = clamp(t / fly), tail = clamp((t - 5) / fly);
            if (g - tail > 0.05f) { for (int i = 0; i <= n; i++) { float f = mix(tail, g, i / (float) n); m.point(mix(0.8f, hit, f), 0.3f + 1.7f * 4 * f * (1 - f) + 0.5f * f - 1 + (o == 0 ? 0 : 0.8f), -2.8f * sin(PI * f) - (o == 0 ? 0 : 0.4f), (o == 0 ? 0.42f : 0.16f) * i / n + 0.01f, alpha(o == 0 ? BLUE : ECHO2, 0.9f * i / n)); } m.ribbon(RIBBON, false, 1, 1); } }
        for (int k = 0; k < 2; k++) {
            float c = (t - fly - 2.5f * k) / 12; if (c <= 0 || c >= 1) continue;
            float g = ease(c * 2.4f), side = k == 0 ? 1 : -1, fade = 1 - c * c * c;
            for (int claw = -1; claw <= 1; claw++) for (int o = 0; o < 3; o++) {
                int n = m.some(10, 6); float fat = claw == 0 ? 1 : 0.8f;
                for (int q = 0; q <= n; q++) { float f = q / (float) n * g, bow = sin(PI * q / n);
                    m.point(hit + 0.4f - 0.5f * k - 0.06f * o - 0.9f * bow + 0.35f * claw, mix(3.7f, -1.0f, f) + 0.8f * claw + 0.4f * bow, (mix(-1.9f, 1.9f, f) + 0.95f * claw) * side, fat * bow * (o == 0 ? 0.36f : o == 1 ? 0.22f : 0.07f) * (1 - c * c) + 0.02f, alpha(o == 0 ? INK : o == 1 ? (k == 0 ? BLUE : ECHO) : SIL, fade)); }
                m.ribbon(RIBBON, false, 1, 0.5f);
            }
        }
        m.light(hit, 0.6f, 0, 2.6f, GLOW, t > fly ? 1 - clamp((t - fly) / 7) : 0);
        scraps(m, hit, 0.3f, 0, 2.2f, (t - 0.72f * dur) / (0.28f * dur), 12, 91);
    }

    /** One arch of the hall: two paper posts and a lintel, turned to face the middle. */
    private static void arch(MagicMesh m, float x, float z, float a, float wide, float high, float grow) {
        float sx = -sin(a), sz = cos(a), nx = cos(a), nz = sin(a), h = high * grow;
        if (h < 0.1f) return;
        for (int e = -1; e < 2; e += 2) { box(m, x + sx * e * wide, h / 2, z + sz * e * wide, sx * 0.17f, 0, sz * 0.17f, 0, h / 2, 0, nx * 0.17f, 0, nz * 0.17f, PAPERD, PAPER, 1); box(m, x + sx * e * wide, 0.18f, z + sz * e * wide, sx * 0.27f, 0, sz * 0.27f, 0, 0.18f, 0, nx * 0.27f, 0, nz * 0.27f, INK, DEEP, 1);
            line(m, x + sx * e * wide - nx * 0.19f, 0.5f, z + sz * e * wide - nz * 0.19f, x + sx * e * wide - nx * 0.19f, h - 0.3f, z + sz * e * wide - nz * 0.19f, 0.045f, BLUE, false); }
        box(m, x, h + 0.2f, z, sx * (wide + 0.34f), 0, sz * (wide + 0.34f), 0, 0.22f, 0, nx * 0.24f, 0, nz * 0.24f, INK, DEEP, 1);
        box(m, x, h + 0.52f, z, sx * wide * 0.55f, 0, sz * wide * 0.55f, 0, 0.12f, 0, nx * 0.2f, 0, nz * 0.2f, PAPERD, PAPER, 1);
    }
    /** Hall of Echoes: a ring of paper arches rises, each with its outline twin behind it; every half second a cut lands somewhere inside and then lands twice more, fainter, beside itself. */
    private static void hall(MagicMesh m, float t, float dur, float r) {
        float grow = ease(t / 9) * (1 - smooth((t - dur + 9) / 9)), wide = r * 0.2f;
        for (int i = 0; i < 6; i++) {
            float a = i * TAU / 6 + PI / 6, x = cos(a) * r, z = sin(a) * r;
            arch(m, x, z, a, wide, 3.0f, ease((t - 0.7f * i) / 8) * (1 - smooth((t - dur + 9) / 9)));
            float shift = 0.45f + 0.15f * sin(t * 0.2f + i);
            frame(m, cos(a) * (r + shift), 1.8f * grow + 0.3f, sin(a) * (r + shift), -sin(a) * (wide + 0.1f), 0, cos(a) * (wide + 0.1f), 0, 1.8f * grow, 0, 0.05f, ECHO2, 0.85f * grow);
        }
        for (int k = 0; k < 2; k++) floor(m, 0, 0.05f + 0.01f * k, 0, r * (0.98f - 0.2f * k) * ease(t / 10), 0.2f + k * 0.785f, 0.1f - 0.03f * k, k == 0 ? BLUE : ECHO2, grow);
        for (int n = Math.max(0, (int) (t / 10) - 2); n <= (int) (t / 10); n++) {
            float x0 = (rnd(n, 3) - 0.5f) * r * 1.1f, z0 = (rnd(n, 7) - 0.5f) * r * 1.1f, ang = rnd(n, 9) * TAU;
            for (int k = 0; k < 3; k++) {
                float c = (t - n * 10 - 3.5f * k) / 15; if (c <= 0 || c >= 1 || t > dur - 5) continue;
                float x = x0 + cos(ang) * 1.2f * k, z = z0 + sin(ang) * 1.2f * k, y = 2.4f + 0.4f * k, s = (2.3f - 0.45f * k), g = ease(c * 2.5f), ux = -sin(ang) * s, uz = cos(ang) * s;
                int col = k == 0 ? BLUE : k == 1 ? ECHO : ECHO2;
                m.point(x - ux, y + s, z - uz, 0.01f, alpha(col, 1 - c)); m.point(mix(x - ux, x + ux, g * 0.5f), mix(y + s, y - s, g * 0.5f), mix(z - uz, z + uz, g * 0.5f), (0.65f - 0.13f * k) * (1 - c * c) + 0.02f, alpha(col, 1 - c * c * c)); m.point(mix(x - ux, x + ux, g), mix(y + s, y - s, g), mix(z - uz, z + uz, g), 0.01f, alpha(col, 1 - c)); m.ribbon(RIBBON, false, 1, 0);
                line(m, x - ux * 0.8f, y + s * 0.8f, z - uz * 0.8f, mix(x - ux, x + ux, g * 0.9f), mix(y + s, y - s, g * 0.9f), mix(z - uz, z + uz, g * 0.9f), 0.16f * (1 - c * c), alpha(SIL, 1 - c * c), true);
                floor(m, x, 0.1f, z, 0.5f + 1.1f * ease(c), ang + 0.3f * k, 0.09f * (1 - c) + 0.01f, col, 1 - c * c);
                if (k == 0) { m.light(x, y, z, 1.3f, GLOW, 1 - c * 2); scraps(m, x, y, z, 1.6f, c, 8, n); }
            }
        }
        for (int i = 0, n = m.some(10, 4); i < n; i++) { float f = frac(t * 0.022f + i / (float) n), a = i * 2.4f + t * 0.012f, d = r * (0.3f + 0.6f * rnd(i, 13)); card(m, cos(a) * d, 0.3f + 3.3f * f, sin(a) * d, cos(a + t * 0.1f + i) * 0.2f, sin(a + t * 0.1f + i) * 0.2f, 0.26f, PAPER, grow * smooth(Math.min(f, 1 - f) * 5)); }
    }

    /** A music note of ink: a head, a stem and a flag, turned to the eye. */
    private static void note(MagicMesh m, float x, float y, float z, float s, boolean two, float a) {
        float dx = x - m.eye(0), dz = z - m.eye(2), l = Math.max(0.01f, len(dx, 0, dz)), sx = -dz / l, sz = dx / l;
        for (int k = 0; k < (two ? 2 : 1); k++) {
            float ox = x + sx * 0.75f * s * k, oz = z + sz * 0.75f * s * k, oy = y + 0.15f * s * k;
            box(m, ox, oy, oz, sx * 0.22f * s, 0.06f * s, sz * 0.22f * s, 0, 0.15f * s, 0, 0, 0, 0.001f + 0.08f * s, DEEP, 0xFF6C9CFF, a);
            line(m, ox + sx * 0.2f * s, oy, oz + sz * 0.2f * s, ox + sx * 0.2f * s, oy + 0.95f * s, oz + sz * 0.2f * s, 0.07f * s, alpha(BLUE, a), false);
        }
        line(m, x + sx * 0.2f * s, y + 0.95f * s, z + sz * 0.2f * s, x + sx * (two ? 0.95f : 0.55f) * s, y + (two ? 1.1f : 0.6f) * s, z + sz * (two ? 0.95f : 0.55f) * s, 0.12f * s, alpha(BLUE, a), false);
    }
    /** Chorus of Copies: a ring of printed doubles rises with mouths to the sky and arms flung wide; a staff of five lines and its notes blasts outwards from them, then again. */
    private static void chorus(MagicMesh m, float t, float dur, float r) {
        float gone = smooth((t - dur + 10) / 10), left = 1 - gone, sing = smooth((t - 4) / 6);
        int n = 7;
        for (int i = 0; i < n; i++) {
            float a = i * TAU / n + 0.25f, up = ease((t - 0.5f * i) / 7), x = cos(a) * r * 0.44f, z = sin(a) * r * 0.44f, bob = 0.08f * sin(t * 0.5f + i * 2);
            if (up <= 0) continue;
            PaintFigure.rest(); PaintFigure.bend(HEAD, -0.35f * sing, 0, 0.12f * sin(t * 0.25f + i)); PaintFigure.bend(ARMR, -0.5f * sing, 0, -2.0f * sing); PaintFigure.bend(ARML, -0.5f * sing, 0, 2.0f * sing);
            DOUBLE.draw(m, x, bob * sing, z, 3.0f / 32, PI / 2 - a, 0, gone * 3.3f - 0.001f, 3.8f * up, 0.12f, i % 2 == 0 ? WHITE : 0xFFC4D4FF);
            ghost(m, cos(a) * (r * 0.44f + 0.6f * sing), bob, sin(a) * (r * 0.44f + 0.6f * sing), 3.0f, PI / 2 - a, ECHO2, 0.55f * sing * left);
        }
        for (int w = 0; w < 3; w++) {
            float e = (t - 7 - 7 * w) / (dur - 24); if (e <= 0 || e >= 1) continue;
            float R = r * (0.4f + 0.62f * ease(e)), fade = 1 - e * e;
            for (int l = 0; l < 5; l++) {
                int q = m.some(36, 14);
                for (int i = 0; i <= q; i++) { float a = TAU * i / q; m.point(cos(a) * (R - 0.22f * l), 1.15f - 0.2f * w + 0.3f * sin(a * 4 + t * 0.35f) * (1 - e), sin(a) * (R - 0.22f * l), 0.065f, alpha(w == 0 ? DEEP : BLUE, fade)); }
                m.ribbon(RIBBON, false, 0, 0.5f);
            }
            floor(m, 0, 0.06f, 0, R * 0.78f, w * 0.5f + e, 0.16f * (1 - e) + 0.02f, w == 0 ? BLUE : ECHO2, fade);
        }
        for (int i = 0, q = m.some(16, 7); i < q; i++) {
            float e = clamp((t - 6 - (i % 8) * 2.2f) / 17); if (e <= 0 || e >= 1) continue;
            float a = i * 2.39996f, d = mix(r * 0.3f, r, ease(e));
            note(m, cos(a) * d, 2.8f + 1.4f * sin(PI * e) - 0.7f * e + 0.3f * rnd(i, 2), sin(a) * d, 1.2f, i % 3 == 0, 1 - smooth((e - 0.7f) / 0.3f));
        }
        float boom = (t - 8) / 9; if (boom > 0 && boom < 1) m.light(0, 1.2f, 0, r * 0.5f, GLOW, 1 - boom);
    }

    /** Perfect Reproduction: a great grimoire opens high over the middle, a ring of pages sweeps out from under it and repeats twice as outlines, and a buff torn from each side is drawn up into the book. */
    private static void reproduce(MagicMesh m, float t, float dur, float r) {
        float gone = smooth((t - dur + 10) / 10), left = 1 - gone, open = ease(t / 10), y = 5.0f + 0.12f * sin(t * 0.2f);
        float hx = m.eye(0), hz = m.eye(2), hl = Math.max(0.1f, len(hx, 0, hz)), norm = 1 / len(1, 0.45f, 0); hx /= hl; hz /= hl;
        book(m, 0, y, 0, hx * norm, -0.45f * norm, hz * norm, hx * 0.45f * norm, norm, hz * 0.45f * norm, 3.6f * open * left, open, clamp(t / 14), clamp((t - 8) / 14), 0xFF34429A);
        for (int k = 0; k < 2; k++) floor(m, 0.2f * k, y - 1.4f - 0.3f * k, -0.2f * k, (1.8f - 0.3f * k) * open, t * (k == 0 ? 0.05f : -0.07f), 0.09f, k == 0 ? BLUE : ECHO2, left);
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + t * 0.05f, f = frac(t * 0.06f + i * 0.17f); m.point(cos(a) * 2.6f, 0.1f, sin(a) * 2.6f, 0.02f, alpha(BLUE, 0)); m.point(cos(a + 0.5f) * 1.7f, y * f, sin(a + 0.5f) * 1.7f, 0.11f, alpha(BLUE, left * open)); m.point(cos(a + 1) * 0.3f, Math.min(y - 0.4f, y * f + 1.3f), sin(a + 1) * 0.3f, 0.02f, alpha(SIL, 0)); m.ribbon(RIBBON, false, 1, 1); }
        for (int w = 0; w < 3; w++) {
            float e = (t - 8 - 5 * w) / (0.5f * dur); if (e <= 0) continue;
            float R = mix(1.6f - 0.2f * w, r - 0.55f * w, ease(e)), fade = left * (w == 0 ? 1 : 1 - smooth((e - 0.9f) * 2));
            int n = w == 0 ? 16 : 12; float tall = (1.25f - 0.2f * w) * (0.25f + 0.75f * clamp((R - 1.6f) / (r * 0.5f)));
            for (int i = 0; i < n; i++) {
                float a = i * TAU / n + w * 0.2f + 0.3f * ease(e), co = cos(a), si = sin(a), half = 0.13f * R + 0.05f, high = tall;
                if (w == 0) card(m, co * R, high + 0.05f, si * R, -si * half, co * half, high, PAPER, fade);
                else frame(m, co * R, high + 0.05f, si * R, -si * half, 0, co * half, 0, high, 0, 0.055f, w == 1 ? BLUE : ECHO2, fade);
            }
            floor(m, 0, 0.05f + 0.01f * w, 0, R * 1.05f * 0.8f, 0.4f * w + e * 0.3f, 0.2f * (1 - clamp(e)) + 0.05f, w == 0 ? BLUE : ECHO2, fade);
        }
        for (int i = 0; i < 6; i++) {
            float f = clamp((t - 17 - i) / 16); if (f <= 0 || f >= 1) continue;
            float a = i * TAU / 6 + 0.4f, d = r * 0.82f * (1 - f * f), px = cos(a + f) * d, pz = sin(a + f) * d, py = mix(1.3f, y - 0.3f, f * f) + sin(PI * f);
            int c = i % 3 == 0 ? RED : i % 3 == 1 ? 0xFFFFC030 : LIFE;
            crystal(m, px, py - 0.35f, pz, 0, 0.7f, 0, 0.3f, t * 0.3f + i, blend(c, 0xFF000000, 0.55f), c, 1); m.light(px, py, pz, 0.8f, c, 0.8f);
            frame(m, px, py, pz, 0.5f * cos(t * 0.2f), 0, 0.5f * sin(t * 0.2f), 0, 0.5f, 0, 0.04f, c, 0.9f);
        }
        float boom = (t - 8) / 10; if (boom > 0 && boom < 1) { m.light(0, 1.4f, 0, 3, GLOW, 1 - boom); }
        scraps(m, 0, y, 0, 4, (t - dur + 10) / 10, 20, 101); scraps(m, 0, y, 0, 3, (t - 6) / 14, 16, 103);
    }
}
