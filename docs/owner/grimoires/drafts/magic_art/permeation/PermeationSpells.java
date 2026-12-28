package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Permeation Magic, spell by spell: things that pass through things. See-through block copies with hard rims, square ripples opening in the air and the ground, a violet twin out of step. */
final class PermeationSpells extends MagicArt {
    private static final String[] PAGES = {"attribute_bolt", "attribute_cut", "attribute_field", "attribute_domain", "attribute_guard", "phase_step", "phase_through", "permeating_strike",
        "ghost_zone", "magic_slip", "seeping_touch", "vanish_from_sight", "unseen_creation", "seepage_trap", "permeation_hollow_beam"};
    private static final int INK = 0xFF0A2744, DEEP = 0xFF12789F, CYAN = 0xFF3FD6F2, PALE = 0xFFC6F8FF, WHITE = 0xFFFFFFFF, VIO = 0xFF7C5CF0, LILAC = 0xFFC9B8FF, ABYSS = 0xFF04101F;
    private static final float TAU = 6.2831853f, PI = 3.1415927f;
    private static final int KIT = NAMES.length - 1;
    private static final PaintFigure HAND = new PaintFigure("permeation_hand", KIT), KNIGHT = new PaintFigure("permeation_knight", KIT);
    private static final float[] Q = new float[20], G = new float[10], V = new float[24];
    private static final int[] C = new int[4];
    private static final float[][] AX = {{0, 0, 1, 0, 1, 0}, {1, 0, 0, 0, 0, 1}, {1, 0, 0, 0, 1, 0}};     // planes: 0 across x, 1 the floor, 2 along x
    private static final int ACROSS = 0, FLOOR = 1, SIDE = 2;

    @Override String[] pages() { return PAGES; }

    // ------------------------------------------------------------------ pieces
    /** A flat see-through face. */
    private static void quad(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float x2, float y2, float z2, float x3, float y3, float z3, int col) {
        if (col >>> 24 < 3) return;
        Q[0] = x0; Q[1] = y0; Q[2] = z0; Q[5] = x1; Q[6] = y1; Q[7] = z1; Q[10] = x2; Q[11] = y2; Q[12] = z2; Q[15] = x3; Q[16] = y3; Q[17] = z3;
        for (int i = 0; i < 4; i++) { Q[i * 5 + 3] = 0.5f; Q[i * 5 + 4] = 0.5f; C[i] = col; }
        m.face(SOFT, false, Q, C);
    }

    /** A hard straight bar turned to the eye. */
    private static void line(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float half, int col) {
        float dx = x1 - x0, dy = y1 - y0, dz = z1 - z0, vx = m.eye(0) - (x0 + x1) / 2, vy = m.eye(1) - (y0 + y1) / 2, vz = m.eye(2) - (z0 + z1) / 2;
        float sx = dy * vz - dz * vy, sy = dz * vx - dx * vz, sz = dx * vy - dy * vx, l = (float) Math.sqrt(sx * sx + sy * sy + sz * sz);
        if (l < 1e-5f) return;
        float k = half / l; sx *= k; sy *= k; sz *= k;
        quad(m, x0 - sx, y0 - sy, z0 - sz, x0 + sx, y0 + sy, z0 + sz, x1 + sx, y1 + sy, z1 + sz, x1 - sx, y1 - sy, z1 - sz, col);
    }

    /** A bright bar with a dark hem, so it reads on sky and on grass. */
    private static void beam2(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float half, int col, float left) {
        line(m, x0, y0, z0, x1, y1, z1, half * 2.7f, alpha(INK, 0.8f * left));
        line(m, x0, y0, z0, x1, y1, z1, half * 1.6f, alpha(col, left));
    }

    /** A flat ring of {@code n} sides between two radii, in the plane of u and v. */
    private static void ngon(MagicMesh m, float x, float y, float z, float ux, float uy, float uz, float vx, float vy, float vz, int n, float turn, float r0, float r1, int col) {
        if (col >>> 24 < 3 || r1 <= 0.01f) return;
        float pc = 1, ps = 0;
        for (int i = 0; i <= n; i++) {
            float a = turn + TAU * i / n, c = cos(a), s = sin(a);
            if (i > 0) {
                float ax = ux * pc + vx * ps, ay = uy * pc + vy * ps, az = uz * pc + vz * ps, bx = ux * c + vx * s, by = uy * c + vy * s, bz = uz * c + vz * s;
                quad(m, x + ax * r0, y + ay * r0, z + az * r0, x + ax * r1, y + ay * r1, z + az * r1, x + bx * r1, y + by * r1, z + bz * r1, x + bx * r0, y + by * r0, z + bz * r0, col);
            }
            pc = c; ps = s;
        }
    }

    /** One ring of the magic: a filled skin, a broad coloured band, dark outside and a white hair. Squares are given by their half side. */
    private static void frame(MagicMesh m, float x, float y, float z, int plane, int n, float turn, float half, float bar, int col, float left) {
        if (left < 0.03f || half < 0.02f) return;
        float[] a = AX[plane];
        float k = n == 4 ? 1.4142f : 1, r = half * k, w = bar * k;
        if (n == 4) turn += PI / 4;
        float skin = plane == FLOOR ? 1 : clamp(len3(m.eye(0) - x, m.eye(1) - y, m.eye(2) - z) / half - 1.3f);      // an upright pane near the eye stays open
        ngon(m, x, y, z, a[0], a[1], a[2], a[3], a[4], a[5], n, turn, 0, Math.max(0, r - w * 3.2f), alpha(col, 0.13f * left * skin));
        ngon(m, x, y, z, a[0], a[1], a[2], a[3], a[4], a[5], n, turn, Math.max(0, r - w * 3.2f), Math.max(0, r - w), alpha(blend(col, INK, 0.25f), 0.5f * left * (0.4f + 0.6f * skin)));
        ngon(m, x, y, z, a[0], a[1], a[2], a[3], a[4], a[5], n, turn, Math.max(0, r - w * 0.2f), r + w * 0.85f, alpha(INK, 0.85f * left));
        ngon(m, x, y, z, a[0], a[1], a[2], a[3], a[4], a[5], n, turn, Math.max(0, r - w), r + w * 0.15f, alpha(col, left));
        ngon(m, x, y, z, a[0], a[1], a[2], a[3], a[4], a[5], n, turn, Math.max(0, r - w * 0.55f), Math.max(0, r - w * 0.2f), alpha(WHITE, 0.9f * left));
    }

    /** The mark of passing through: a skin that opens, three rings running out from one place. */
    private static void ripple(MagicMesh m, float x, float y, float z, int plane, int n, float half, float p, int col, float left) {
        if (p <= 0 || p >= 1) return;
        float[] a = AX[plane];
        float open = ease(p * 1.7f);
        ngon(m, x, y, z, a[0], a[1], a[2], a[3], a[4], a[5], n, n == 4 ? PI / 4 : 0, 0, half * open * (n == 4 ? 1.0f : 0.75f), alpha(col, 0.28f * left * (1 - p) * clamp(len3(m.eye(0) - x, m.eye(1) - y, m.eye(2) - z) / half - 1.6f)));
        for (int i = 0; i < 3; i++) {
            float q = clamp(p * 1.5f - i * 0.22f);
            if (q > 0) frame(m, x, y, z, plane, n, 0, half * (0.2f + 0.8f * ease(q)), Math.min(0.2f, half * 0.12f) * (1 - q * 0.4f), i == 1 ? VIO : col, left * (1 - q * q * q));
        }
    }

    /** A see-through block, turned by {@code yaw}: shaded faces in a pixel checker and hard edges. */
    private static void gbox(MagicMesh m, float x, float y, float z, float yaw, float hx, float hy, float hz, int fill, int edge, float left) {
        if (left < 0.03f || hx < 0.01f) return;
        float c = cos(yaw), s = sin(yaw);
        for (int i = 0; i < 8; i++) {
            float lx = (i & 1) == 0 ? -hx : hx, ly = (i & 2) == 0 ? -hy : hy, lz = (i & 4) == 0 ? -hz : hz;
            V[i * 3] = x + lx * c - lz * s; V[i * 3 + 1] = y + ly; V[i * 3 + 2] = z + lx * s + lz * c;
        }
        int seen = 0;
        for (int f = 0; f < 6; f++) {
            int axis = f / 2, bit = 1 << axis, b1 = axis == 0 ? 2 : 1, b2 = axis == 2 ? 2 : 4, base = (f & 1) == 0 ? 0 : bit;
            float sign = (f & 1) == 0 ? -1 : 1, nx = axis == 0 ? sign * c : axis == 2 ? -sign * s : 0, ny = axis == 1 ? sign : 0, nz = axis == 0 ? sign * s : axis == 2 ? sign * c : 0;
            int a0 = base * 3, a1 = (base | b1) * 3, a2 = (base | b1 | b2) * 3, a3 = (base | b2) * 3;
            float mx = (V[a0] + V[a2]) / 2, my = (V[a0 + 1] + V[a2 + 1]) / 2, mz = (V[a0 + 2] + V[a2 + 2]) / 2;
            if (nx * (m.eye(0) - mx) + ny * (m.eye(1) - my) + nz * (m.eye(2) - mz) <= 0) continue;
            seen |= 1 << f;
            int col = ny > 0 ? blend(fill, WHITE, 0.5f) : axis == 0 ? blend(fill, INK, 0.1f) : ny < 0 ? blend(fill, INK, 0.6f) : blend(fill, INK, 0.42f);
            float k = Math.min(0.94f, (fill >>> 24) / 255f * 1.9f) * left;
            if (fill >>> 24 == 0) continue;
            col = col & 0xFFFFFF | 0xFF000000;
            float ux = (V[a1] - V[a0]) / 2, uy = (V[a1 + 1] - V[a0 + 1]) / 2, uz = (V[a1 + 2] - V[a0 + 2]) / 2, vx = (V[a3] - V[a0]) / 2, vy = (V[a3 + 1] - V[a0 + 1]) / 2, vz = (V[a3 + 2] - V[a0 + 2]) / 2;
            for (int i = 0; i < 4; i++) {
                float u = i & 1, v = i >> 1;
                float px = V[a0] + ux * u + vx * v, py = V[a0 + 1] + uy * u + vy * v, pz = V[a0 + 2] + uz * u + vz * v;
                quad(m, px, py, pz, px + ux, py + uy, pz + uz, px + ux + vx, py + uy + vy, pz + uz + vz, px + vx, py + vy, pz + vz, alpha(i == 1 || i == 2 ? blend(col, WHITE, 0.22f) : col, k));
            }
        }
        if (edge >>> 24 < 3) return;
        float t = Math.max(0.014f, Math.min(0.045f, (hx + hy + hz) * 0.04f));
        for (int i = 0; i < 8; i++) for (int bit = 1; bit < 8; bit <<= 1) {
            if ((i & bit) != 0) continue;
            int j = i | bit, sides = 0;
            for (int axis = 0; axis < 3; axis++) if ((1 << axis) != bit && (seen & 1 << axis * 2 + ((i >> axis) & 1)) != 0) sides++;
            if (sides == 1) beam2(m, V[i * 3], V[i * 3 + 1], V[i * 3 + 2], V[j * 3], V[j * 3 + 1], V[j * 3 + 2], t * 0.85f, edge & 0xFFFFFF | 0xFF000000, left * (edge >>> 24) / 255f);
            else if (sides == 2) line(m, V[i * 3], V[i * 3 + 1], V[i * 3 + 2], V[j * 3], V[j * 3 + 1], V[j * 3 + 2], t * 0.5f, alpha(edge, left * 0.6f));
        }
    }

    /** A ghost copy of a player, feet at x, y, z, looking along +x turned by {@code yaw}: six blocks. {@code s} 1 = 1.8 blocks tall. */
    private static void ghost(MagicMesh m, float x, float y, float z, float s, float yaw, float stride, int fill, int edge, float left) {
        if (left < 0.04f) return;
        float c = cos(yaw), n = sin(yaw), st = stride * 0.22f * s;
        for (int side = -1; side <= 1; side += 2) {
            float lz = side * 0.13f * s, lx = side * st;
            gbox(m, x + lx * c - lz * n, y + 0.37f * s, z + lx * n + lz * c, yaw, 0.12f * s, 0.37f * s, 0.12f * s, fill, edge, left);
            lz = side * 0.37f * s; lx = -side * st;
            gbox(m, x + lx * c - lz * n, y + 1.1f * s, z + lx * n + lz * c, yaw, 0.11f * s, 0.36f * s, 0.11f * s, fill, edge, left);
        }
        gbox(m, x, y + 1.11f * s, z, yaw, 0.13f * s, 0.36f * s, 0.25f * s, fill, edge, left);
        gbox(m, x, y + 1.72f * s, z, yaw, 0.24f * s, 0.24f * s, 0.24f * s, fill, edge, left);
        for (int side = -1; side <= 1; side += 2) {                              // two bright eyes
            float lz = side * 0.1f * s, lx = 0.245f * s;
            pix(m, x + lx * c - lz * n, y + 1.74f * s, z + lx * n + lz * c, 0.035f * s, alpha(WHITE, left));
        }
    }

    /** A square spark turned to the eye. */
    private static void pix(MagicMesh m, float x, float y, float z, float r, int col) {
        if (r < 0.008f || col >>> 24 < 3) return;
        m.facing(x, y, z, G);
        float ax = G[3] * r, az = G[5] * r, bx = G[6] * r, by = G[7] * r, bz = G[8] * r;
        quad(m, x - ax - bx, y - by, z - az - bz, x + ax - bx, y - by, z + az - bz, x + ax + bx, y + by, z + az + bz, x - ax + bx, y + by, z - az + bz, col);
    }

    /** A square spark with its dark hem. */
    private static void mote(MagicMesh m, float x, float y, float z, float r, int col, float left) {
        pix(m, x, y, z, r * 1.6f, alpha(INK, 0.85f * left));
        pix(m, x, y, z, r, alpha(col, left));
    }

    /** Pixels thrown from a point; {@code e} 0..1. */
    private static void scatter(MagicMesh m, float x, float y, float z, float reach, float e, int many, float size, int salt) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, n = m.some(many, many / 3); i < n; i++) {
            float dy = rnd(i, salt) * 2 - 1, a = rnd(i, salt + 1) * TAU, h = (float) Math.sqrt(1 - dy * dy), q = reach * (0.45f + 0.55f * rnd(i, salt + 2)) * ease(e);
            mote(m, x + cos(a) * h * q, Math.max(-0.95f, y + dy * q), z + sin(a) * h * q, size * (1 - e * 0.6f) * (0.6f + 0.8f * rnd(i, salt + 3)), i % 3 == 0 ? VIO : i % 3 == 1 ? PALE : CYAN, 1 - e * e);
        }
    }

    private static float fade(float t, float dur, float out) { return clamp((dur - t) / out); }

    // ------------------------------------------------------------------ casts
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        switch (spell) {
            case 0 -> bolt(m, t, dur, len);
            case 1 -> cut(m, t, dur, len);
            case 7 -> strike(m, t, dur, len);
            case 10 -> touch(m, t, dur, len);
            case 12 -> soldier(m, t, dur, len);
            case 13 -> trap(m, t, dur, len);
            case 14 -> hollow(m, t, dur, len);
            default -> { return false; }
        }
        return true;
    }

    /** Permeation Bolt: a hollow cube with a hard white heart, tumbling; its wake is two strands of small see-through cubes wound round each other. */
    private void bolt(MagicMesh m, float t, float dur, float len) {
        float x = Math.min(len, 0.7f + 1.8f * t), out = fade(t, dur, 4), spin = t * 0.55f;
        for (int s = 0; s < 2; s++) {
            int col = s == 0 ? CYAN : VIO, rim = s == 0 ? PALE : LILAC;
            float px = 0, py = 0, pz = 0, pl = 0;
            for (int i = 0, n = m.some(18, 9); i < n; i++) {                                     // left where it passed, so the road can be read from behind
                float wx = 1.6f + i * 1.7f, age = t - (wx - 0.7f) / 1.8f;
                if (wx > x - 0.6f) break;
                float a = i * 0.95f + s * PI + age * 0.12f, r = 1.3f + 0.6f * ease(age / 10), y = sin(a) * r * 0.85f, z = cos(a) * r, l = out * clamp((17 - age) / 8);
                if (i > 0) beam2(m, px, py, pz, wx, y, z, 0.045f, col, Math.min(l, pl));
                float h = 0.46f * clamp(age / 2 + 0.4f);
                gbox(m, wx, y, z, a * 2, h, h, h, alpha(col, 0.65f), rim, l);
                px = wx; py = y; pz = z; pl = l;
            }
        }
        gbox(m, x, 0, 0, spin, 1.15f, 1.15f, 1.15f, alpha(CYAN, 0.45f), WHITE, out);
        box(m, x, 0, 0, cos(-spin) * 0.5f, 0, sin(-spin) * 0.5f, 0, 0.5f, 0, -sin(-spin) * 0.5f, 0, cos(-spin) * 0.5f, DEEP, WHITE, out);
        ripple(m, 1.6f, 0, 0, ACROSS, 4, 2.2f, t / 9, VIO, 1);
        if (t < 9) scatter(m, 1.5f, 0, 0, 2.2f, t / 9, 18, 0.14f, 3);
    }

    /** Permeation Manifestation: a wide crescent of the magic, tilted, that slides straight through and leaves a seam standing open behind it. */
    private void cut(MagicMesh m, float t, float dur, float len) {
        float head = Math.min(len, 2.0f + len * ease(t / 12)), out = fade(t, dur, 7), tilt = 0.5f;
        for (int i = 3; i >= 0; i--) {                                                         // the blade and three of its afterimages
            float x = head - i * len * 0.2f;
            if (x < 2) continue;
            blade(m, x, tilt, 3.2f * (1 - i * 0.08f) * clamp(0.3f + t / 7), i == 0 ? CYAN : i % 2 == 0 ? VIO : DEEP, out * (i == 0 ? 1 : 0.7f - i * 0.13f), i == 0);
        }
        float gap = 0.08f + 0.34f * span(t, 4, 9, dur - 9, dur), cy = sin(tilt), cz = cos(tilt);
        if (head > 1.6f) {                                                                     // the seam it cut: two hard edges parting, as long as the line
            quad(m, 1.4f, -gap * cz, gap * cy, head, -gap * cz, gap * cy, head, gap * cz, -gap * cy, 1.4f, gap * cz, -gap * cy, alpha(ABYSS, 0.7f * out));
            beam2(m, 1.4f, gap * cz, -gap * cy, head, gap * cz, -gap * cy, 0.05f, WHITE, out);
            beam2(m, 1.4f, -gap * cz, gap * cy, head, -gap * cz, gap * cy, 0.05f, VIO, out);
        }
        for (float x = 2.2f; x < head; x += 1.8f) {                                             // splinters of it standing off both sides of the line
            float age = t - x * 0.7f, side = ((int) (x / 1.8f) % 2 == 0) ? 1 : -1, q = ease(age / 6);
            if (age <= 0) continue;
            float d = side * (0.5f + 1.3f * q);
            quad(m, x - 0.4f, cy * d * 0.3f, cz * d * 0.3f, x + 0.1f, cy * d, cz * d, x + 0.45f, cy * d * 0.3f, cz * d * 0.3f, x, 0, 0, alpha(side > 0 ? CYAN : VIO, 0.75f * out * clamp(1.6f - age / 10)));
            line(m, x - 0.4f, cy * d * 0.3f, cz * d * 0.3f, x + 0.1f, cy * d, cz * d, 0.03f, alpha(WHITE, out * clamp(1.6f - age / 10)));
        }
        if (t > 8) scatter(m, len, 0, 0, 2.0f, (t - 8) / (dur - 8), 22, 0.13f, 5);
    }

    /** A crescent standing across x, rolled by {@code tilt}: its points trail back, dark behind, a white edge in front. */
    private static void blade(MagicMesh m, float x, float tilt, float half, int col, float left, boolean lead) {
        float ay = sin(tilt), az = cos(tilt), by = cos(tilt), bz = -sin(tilt);
        float px = 0, po = 0, pi = 0, pa = 0;
        for (int i = 0; i <= 12; i++) {
            float s = (i - 6) / 6f, round = 1 - s * s, along = s * half, o = round * half * 0.72f, in = round * half * 0.08f - 0.02f * half, qx = x - s * s * half * 0.6f;
            if (i > 0) {
                quad(m, px, ay * pa + by * pi, az * pa + bz * pi, qx, ay * along + by * in, az * along + bz * in, qx, ay * along + by * o, az * along + bz * o, px, ay * pa + by * po, az * pa + bz * po, alpha(col, left * 0.92f));
                quad(m, px, ay * pa + by * (pi - (po - pi) * 0.5f), az * pa + bz * (pi - (po - pi) * 0.5f), qx, ay * along + by * (in - (o - in) * 0.5f), az * along + bz * (in - (o - in) * 0.5f), qx, ay * along + by * in, az * along + bz * in, px, ay * pa + by * pi, az * pa + bz * pi, alpha(INK, left * 0.55f));
                beam2(m, px, ay * pa + by * po, az * pa + bz * po, qx, ay * along + by * o, az * along + bz * o, 0.05f, lead ? WHITE : PALE, left);
                line(m, px, ay * pa + by * pi, az * pa + bz * pi, qx, ay * along + by * in, az * along + bz * in, 0.035f, alpha(lead ? PALE : col, left));
            }
            px = qx; po = o; pi = in; pa = along;
        }
    }

    /** Permeating Strike: a great block fist goes in through the guard; the guard stays whole, the hand is already behind it. */
    private void strike(MagicMesh m, float t, float dur, float len) {
        float foe = Math.max(2, len - 1.5f), go = clamp(t / 8), x = 1.0f + (len + 0.2f - 1.0f) * go, out = fade(t, dur, 3);
        ripple(m, 1.2f, -0.2f, 0, ACROSS, 6, 1.1f, t / 7, CYAN, 1);
        ripple(m, foe - 0.7f, 0, 0, ACROSS, 6, 1.9f, (t - 2) / 10, PALE, 1);
        PaintFigure.rest(); PaintFigure.bend(2, 1.75f, 0, 0); PaintFigure.bend(3, 0, -0.9f, 0);              // the fingers curl shut
        float size = 0.11f;
        float z = 0.4f + 1.4f * (1 - go) + 1.5f * sin(go * PI);                                     // a hook: out wide, then in
        HAND.draw(m, x - 0.6f, -0.1f, z, size, PI / 2 + 0.4f * cos(go * PI) * (1 - go * go), 0, -99, 99, 0.1f, out < 1 ? alpha(WHITE, 0.075f * out) : WHITE);
        for (int i = 1; i <= 3; i++) {                                                          // the fist a moment ago, and before that
            float past = go - i * 0.17f, gx = 0.5f + (len + 0.2f - 1.0f) * past, gz = 0.4f + 1.4f * (1 - past) + 1.5f * sin(past * PI);
            if (past < 0) break;
            gbox(m, gx + 0.2f, -0.1f, gz, 0, 0.55f - i * 0.05f, 0.34f, 0.5f - i * 0.05f, alpha(i % 2 == 0 ? VIO : CYAN, 0.5f), i % 2 == 0 ? LILAC : PALE, out * (1 - i * 0.2f));
        }
        for (int k = 0; k < 6; k++) {
            float a = k * TAU / 6 + 0.3f, cz = cos(a), cy = sin(a);
            line(m, Math.max(0.9f, x - 3.6f), cy * 1.3f - 0.1f, z + cz * 1.3f, x - 0.8f, cy * 0.8f - 0.1f, z + cz * 0.8f, 0.045f, alpha(k % 2 == 0 ? PALE : VIO, 0.85f * out));
        }
    }

    /** Seeping Touch: your own hand, grown and half there, reaches out and sinks into the foe; its strength runs out of it in square drops. */
    private void touch(MagicMesh m, float t, float dur, float len) {
        float reach = ease(t / (dur * 0.4f)), out = fade(t, dur, 5);
        float x = mix(0.6f, len - 0.95f, reach), z = mix(1.7f, 0.2f, reach), y = -0.3f + 0.3f * reach;
        PaintFigure.rest(); PaintFigure.bend(2, 0.3f + 0.5f * smooth((t / dur - 0.45f) * 4), 0, 0);
        HAND.draw(m, x, y, z, 0.108f, PI / 2 + 0.45f * (1 - reach), 0, -99, 99, 0.1f, out < 1 ? alpha(WHITE, 0.075f * out) : WHITE);
        for (int i = 1; i <= 2; i++) gbox(m, x - 1.0f * i - 0.5f, y - 0.02f * i, z + 0.5f * i, -0.35f, 0.56f, 0.34f, 0.42f, alpha(i == 1 ? CYAN : VIO, 0.35f), i == 1 ? PALE : LILAC, out * (1.1f - i * 0.4f));
        float in = t - dur * 0.3f;
        if (in > 0) {
            ripple(m, len - 0.35f, -0.05f, 0, ACROSS, 4, 2.3f, in / 13, CYAN, 1);
            ripple(m, len - 0.35f, -0.05f, 0, ACROSS, 4, 1.6f, (in - 4) / 13, VIO, 1);
            frame(m, len - 0.35f, -0.05f, 0, ACROSS, 4, 0, 1.0f, 0.1f, PALE, out * clamp(in / 3));       // the hole the hand is in
            for (int i = 0; i < 3; i++) {                                                      // bands that slide down the foe: its strength leaving
                float q = frac(in / 12 + i / 3f);
                frame(m, len, 0.75f - 1.6f * q, 0, FLOOR, 4, 0, 0.55f + 0.1f * q, 0.05f, VIO, out * sin(q * PI));
            }
            for (int i = 0, n = m.some(16, 6); i < n; i++) {                                   // drops
                float q = frac(in / 10 + rnd(i, 3)), dz = (rnd(i, 4) - 0.5f) * 1.2f;
                mote(m, len - 0.3f + (rnd(i, 6) - 0.5f) * 0.5f, 0.15f - 1.5f * q * q, dz, 0.05f + 0.04f * rnd(i, 7), i % 2 == 0 ? CYAN : VIO, out * (1 - q * 0.6f));
            }
        }
    }

    /** Unseen Creation: a heavy block soldier with a long sword, all but invisible, shows itself only as it lunges. */
    private void soldier(MagicMesh m, float t, float dur, float len) {
        float x = Math.min(len, 1.2f + 1.8f * t), out = fade(t, dur, 3), lane = (rnd((int) (len * 7), 2) - 0.5f) * 1.6f;
        float way = clamp(x / Math.max(1, len)), z = (lane < 0 ? -1 : 1) * (1.7f + 0.4f * Math.abs(lane) - 0.9f * way + 0.6f * sin(PI * way));
        ripple(m, 1.4f, 0, (lane < 0 ? -1 : 1) * 1.6f, ACROSS, 4, 1.8f, t / 7, VIO, 1);
        float seen = 0.066f + 0.03f * smooth((x - len + 4) / 3);                                     // pixels missing until the blow
        PaintFigure.rest(); PaintFigure.bend(2, -1.25f, 0, 0); PaintFigure.bend(3, -0.5f, 0, -0.5f); PaintFigure.bend(4, 0.7f, 0, 0); PaintFigure.bend(5, -0.35f, 0, 0); PaintFigure.bend(1, -0.3f, 0, 0);
        KNIGHT.draw(m, x - 0.3f, -1.4f, z, 0.096f, PI / 2, 0.3f, -99, 99, 0.1f, alpha(0xFFFFFFFF, seen * out));
        for (int i = 1; i <= 2; i++) {
            float gx = x - 0.3f - i * 1.3f;
            if (gx < 1.0f) break;
            ghost(m, gx, -1.25f, z, 1.35f - i * 0.12f, 0, 0.8f, alpha(i == 1 ? CYAN : VIO, 0.28f), i == 1 ? PALE : LILAC, out * (1.1f - i * 0.4f));
        }
        gbox(m, x - 0.25f, -0.1f, z, 0, 0.4f, 0.65f, 0.55f, 0, PALE, out * 0.9f);                     // the only hard lines of it
        gbox(m, x, 0.85f, z, 0, 0.38f, 0.38f, 0.38f, 0, PALE, out * 0.9f);
        for (int i = 0; i < 5; i++) {                                                                // its steps: skins opening under it
            float wx = 2 + i * 3.4f, age = t - (wx - 1.2f) / 1.8f;
            if (wx < x) ripple(m, wx, -1.35f, (lane < 0 ? -1 : 1) * 1.9f, FLOOR, 4, 1.2f, age / 12, i % 2 == 0 ? CYAN : VIO, out);
        }
    }

    /** Seepage Trap: the ground gives way in square steps to the foe, then opens under it and takes it down. */
    private void trap(MagicMesh m, float t, float dur, float len) {
        float out = fade(t, dur, 8), open = ease((t - 4) / 8f), floor = -0.93f;
        for (int side = -1; side <= 1; side += 2) for (int i = 1; i < 14; i++) {                  // the seep running over the ground to it, from both sides
            float way = i / 14f, x = 0.6f + way * (len - 2.2f), born = i * 0.35f;
            if (born > t) break;
            float y = mix(-1.45f, floor, x / Math.max(1, len)), age = t - born, z = side * (0.3f + 1.9f * sin(way * PI));
            frame(m, x, y, z, FLOOR, 4, 0, 0.2f + 0.4f * ease(age / 6), 0.1f, side < 0 ? CYAN : VIO, out * clamp(1.5f - age / 16));
            if (age < 7) gbox(m, x, y + 0.35f * sin(age / 7 * PI), z, age * 0.3f, 0.14f, 0.14f, 0.14f, alpha(side < 0 ? CYAN : VIO, 0.6f), PALE, out * (1 - age / 7));
        }
        if (open <= 0) return;
        float r = 1.75f * open;
        ngon(m, len, floor, 0, 1, 0, 0, 0, 0, 1, 4, PI / 4, 0, r * 1.414f, alpha(ABYSS, 0.9f * out));
        for (int i = 0; i < 5; i++) {                                                             // square rings falling inward: it goes down
            float q = frac(i / 5f + t * 0.035f), h = r * (1 - q);
            frame(m, len, floor + 0.01f + 0.004f * i, 0, FLOOR, 4, 0, h, 0.04f + 0.05f * (1 - q), q < 0.5f ? CYAN : VIO, out * (1 - q * 0.75f));
        }
        frame(m, len, floor + 0.04f, 0, FLOOR, 4, 0, r, 0.16f, PALE, out);
        for (int k = 0; k < 4; k++) {                                                             // the broken lip stands up round it
            float a = k * TAU / 4, cx = cos(a), cz = sin(a);
            for (int j = -1; j <= 1; j++) {
                float h = (0.3f + 0.42f * rnd(k * 3 + j + 1, 9)) * open + 0.06f * sin(t * 0.3f + k + j);
                gbox(m, len + cx * (r + 0.12f) - cz * j * r * 0.66f, floor + h, cz * (r + 0.12f) + cx * j * r * 0.66f, a, 0.14f, h, 0.24f, alpha(DEEP, 0.75f), PALE, out);
            }
        }
        for (int i = 0; i < 4; i++) {                                                             // bands pulling the held one down from high over its head
            float q = frac(t / 18 + i / 4f);
            frame(m, len, floor + 4.0f * (1 - q), 0, FLOOR, 4, t * 0.04f, 0.8f + 0.6f * (1 - q), 0.14f, i % 2 == 0 ? PALE : VIO, out * open * clamp(sin(q * PI) * 1.6f));
        }
        for (int k = 0; k < 4; k++) {                                                             // and four tall slabs of the other side at the corners
            float a = k * TAU / 4 + PI / 4, h = (1.3f + 0.25f * sin(t * 0.14f + k * 2)) * ease((t - 8 - k) / 8f);
            gbox(m, len + cos(a) * r * 1.3f, floor + h, sin(a) * r * 1.3f, a + t * 0.03f, 0.2f, h, 0.2f, alpha(k % 2 == 0 ? CYAN : VIO, 0.55f), k % 2 == 0 ? PALE : LILAC, out);
        }
        for (int k = 0; k < 4; k++) {                                                             // strings from the corners of the pit to the foe
            float a = k * TAU / 4 + PI / 4;
            beam2(m, len + cos(a) * r * 1.3f, floor + 1.2f * open, sin(a) * r * 1.3f, len + cos(a) * 0.3f, floor + 0.55f + 0.5f * (k % 2), sin(a) * 0.3f, 0.05f, k % 2 == 0 ? CYAN : VIO, out * open);
        }
        for (int i = 0, n = m.some(10, 5); i < n; i++) {                                           // clods of the floor sliding in
            float q = frac(t / 18 + rnd(i, 1)), a = rnd(i, 2) * TAU, d = r * 1.5f * (1 - q * 0.85f), s = 0.14f * (1 - q * 0.6f);
            gbox(m, len + cos(a) * d, floor + s + 0.35f * sin(q * PI), sin(a) * d, a + t * 0.1f, s, s, s, alpha(i % 2 == 0 ? CYAN : VIO, 0.45f), i % 2 == 0 ? PALE : LILAC, out * sin(q * PI));
        }
    }

    /** Hollow Beam: a square tube of nothing driven straight through everything, empty inside, with hard walls. */
    private void hollow(MagicMesh m, float t, float dur, float len) {
        float head = 1.4f + (len - 1.4f) * ease(t / 6), out = fade(t, dur, 7), w = 1.3f * ease(t / 4) * (0.35f + 0.65f * out), turn = t * 0.06f;
        ripple(m, 1.7f, 0, 0, ACROSS, 4, 2.3f, t / 10, CYAN, 1);
        float flare = Math.min(head, 4.5f);
        float lx = 2.0f, lw = w * 0.3f;
        for (int seg = 0; seg < 2; seg++) {
            float x1 = seg == 0 ? flare : head, w1 = w;
            for (int k = 0; k < 4; k++) {
                float a = turn + k * TAU / 4 + PI / 4, b = a + TAU / 4, ay = sin(a) * 1.414f, az = cos(a) * 1.414f, by = sin(b) * 1.414f, bz = cos(b) * 1.414f;
                quad(m, lx, ay * lw, az * lw, x1, ay * w1, az * w1, x1, by * w1, bz * w1, lx, by * lw, bz * lw, alpha(k % 2 == 0 ? CYAN : DEEP, 0.38f * out));
                beam2(m, lx, ay * lw, az * lw, x1, ay * w1, az * w1, 0.05f, k % 2 == 0 ? WHITE : PALE, out);
                line(m, lx, ay * lw * 0.62f, az * lw * 0.62f, x1, ay * w1 * 0.62f, az * w1 * 0.62f, 0.028f, alpha(VIO, 0.9f * out));
            }
            lx = x1; lw = w1;
        }
        for (int i = 0; i < 8; i++) {                                                              // square collars marching down it
            float x = 2.6f + frac(i / 8f + t * 0.055f) * (len - 2.6f);
            if (x > head) continue;
            frame(m, x, 0, 0, ACROSS, 4, turn, w * (x < 4.5f ? 1.0f : i % 3 == 0 ? 1.45f : 1.14f), i % 3 == 0 ? 0.16f : 0.1f, i % 2 == 0 ? CYAN : VIO, out);
        }
        for (int i = 0; i < 3; i++) ripple(m, len * (0.35f + 0.3f * i), 0, 0, ACROSS, 4, 2.4f, (t - 3 - i * 2) / 11, i == 1 ? VIO : PALE, out);      // where it goes through, the air opens
        frame(m, head, 0, 0, ACROSS, 4, turn, w * 1.3f, 0.16f, PALE, out);
        for (int i = 0, n = m.some(24, 8); i < n; i++) {
            float x = 1.8f + frac(rnd(i, 1) + t * 0.09f) * Math.max(0.1f, head - 1.8f), a = rnd(i, 2) * TAU, r = w * (1.45f + 0.35f * rnd(i, 3));
            mote(m, x, sin(a) * r, cos(a) * r, 0.05f + 0.05f * rnd(i, 4), i % 2 == 0 ? PALE : VIO, out);
        }
    }

    // ------------------------------------------------------------------ zones
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        switch (spell) {
            case 2 -> field(m, t, dur, r);
            case 3 -> domain(m, t, dur, r);
            case 4 -> guard(m, t, dur, r);
            case 5 -> step(m, t, dur, r);
            case 8 -> ghostZone(m, t, dur, r);
            case 11 -> vanish(m, t, dur);
            default -> { return false; }
        }
        return true;
    }

    /** Permeation Field: the floor loses its hold in square tiles that swell like water; blocks come up through it and sink again. */
    private void field(MagicMesh m, float t, float dur, float r) {
        float out = fade(t, dur, 10), grow = ease(t / 9), cell = r / 3.6f;
        for (int i = -4; i <= 4; i++) for (int j = -4; j <= 4; j++) {
            float x = i * cell, z = j * cell, d = (float) Math.sqrt(x * x + z * z);
            if (d > r * grow) continue;
            float wave = sin(d * 2.1f - t * 0.42f), y = 0.07f + 0.13f * Math.max(0, wave), h = cell * 0.44f;
            boolean hole = rnd(i * 13 + j, 4) < 0.22f;
            quad(m, x - h, y, z - h, x + h, y, z - h, x + h, y, z + h, x - h, y, z + h, alpha(hole ? ABYSS : wave > 0.4f ? CYAN : DEEP, (hole ? 0.85f : 0.55f) * out));
            frame(m, x, y + 0.012f, z, FLOOR, 4, 0, h, cell * 0.05f, hole ? VIO : wave > 0.4f ? PALE : CYAN, out * (0.55f + 0.45f * Math.max(0, wave)));
            if (hole) frame(m, x, y + 0.02f, z, FLOOR, 4, 0, h * (1 - frac(t * 0.05f + d)), cell * 0.04f, VIO, out);
            if (wave > 0 && y > 0.1f) quad(m, x - h, 0, z - h, x + h, 0, z - h, x + h, y, z - h, x - h, y, z - h, alpha(INK, 0.5f * out));
        }
        frame(m, 0, 0.1f, 0, FLOOR, 20, 0, r * grow, 0.14f, CYAN, out);
        float pulse = frac(t / 16);                                                                // it hurts every 16 ticks
        frame(m, 0, 0.28f + 0.5f * pulse, 0, FLOOR, 20, 0, r * ease(pulse), 0.2f * (1 - pulse) + 0.03f, PALE, out * (1 - pulse));
        for (int i = 0, n = m.some(10, 6); i < n; i++) {
            float q = frac(t / 30 + i * 0.173f), a = i * 2.399f, d = r * (0.3f + 0.65f * rnd(i, 8)) * grow, s = 0.32f + 0.18f * rnd(i, 9);
            float y = -s + 3.4f * sin(q * PI) * (0.55f + 0.45f * rnd(i, 10));
            gbox(m, cos(a) * d, y, sin(a) * d, a + t * 0.05f, s, s, s, alpha(i % 3 == 0 ? VIO : CYAN, 0.4f), i % 3 == 0 ? LILAC : PALE, out);
            frame(m, cos(a) * d, 0.24f, sin(a) * d, FLOOR, 4, a, s * (1.2f + q), 0.04f, PALE, out * (1 - q));
        }
    }

    /** Permeation Domain: a great cube of the other side bursts outward through everything, a second one turning inside it, and throws blocks away. */
    private void domain(MagicMesh m, float t, float dur, float r) {
        float out = fade(t, dur, 12), e = ease(t / 14), half = 0.7f + (r * 0.74f - 0.7f) * e, high = 0.6f + r * 0.6f * e, turn = 0.3f + t * 0.025f;
        for (int i = 0; i < 3; i++) frame(m, 0, 0.06f + 0.02f * i, 0, FLOOR, 4, turn * (i == 1 ? -1 : 1), r * ease((t - i * 4) / 16f), 0.22f, i == 1 ? VIO : CYAN, out);
        ngon(m, 0, 0.04f, 0, 1, 0, 0, 0, 0, 1, 24, 0, 0, r * e, alpha(DEEP, 0.3f * out));
        gbox(m, 0, high / 2, 0, turn, half, high / 2, half, alpha(CYAN, 0.1f), 0, out);                       // the walls
        cage(m, 0, high / 2, 0, turn, half, high / 2, 0.09f, PALE, out);
        cage(m, 0, high / 2, 0, -turn * 1.8f, half * 0.55f, high * 0.36f, 0.07f, VIO, out);
        for (int k = 0; k < 4; k++) {                                                                        // corner to corner, the inner cube held in the outer
            float a = turn + k * TAU / 4 + PI / 4, b = -turn * 1.8f + k * TAU / 4 + PI / 4;
            for (int top = 0; top < 2; top++) line(m, cos(a) * half * 1.414f, high * top, sin(a) * half * 1.414f, cos(b) * half * 0.778f, high * (top == 0 ? 0.14f : 0.86f), sin(b) * half * 0.778f, 0.035f, alpha(CYAN, 0.8f * out));
        }
        for (int i = 0, n = m.some(14, 8); i < n; i++) {                                                      // blocks thrown back through the walls
            float q = clamp((t - 2 - rnd(i, 1) * 6) / (dur - 10)), a = i * 2.399f, d = r * 1.05f * ease(q), s = 0.24f + 0.2f * rnd(i, 2);
            if (q <= 0) continue;
            float y = s + 3.4f * sin(q * PI) * (0.4f + 0.6f * rnd(i, 3));
            gbox(m, cos(a) * d, y, sin(a) * d, a + t * 0.2f, s, s, s, alpha(i % 2 == 0 ? CYAN : VIO, 0.55f), i % 2 == 0 ? PALE : LILAC, out);
        }
        float w = t / 8;
        if (w < 1) gbox(m, 0, 1.2f, 0, turn * 3, 1.4f * ease(w), 1.4f * ease(w), 1.4f * ease(w), alpha(WHITE, 0.5f), WHITE, 1 - w);
    }

    /** The twelve edges of a block as hemmed bars. */
    private static void cage(MagicMesh m, float x, float y, float z, float yaw, float half, float hy, float bar, int col, float left) {
        for (int k = 0; k < 4; k++) {
            float a = yaw + k * TAU / 4 + PI / 4, b = a + TAU / 4, ax = x + cos(a) * half * 1.414f, az = z + sin(a) * half * 1.414f, bx = x + cos(b) * half * 1.414f, bz = z + sin(b) * half * 1.414f;
            beam2(m, ax, y - hy, az, ax, y + hy, az, bar, col, left);
            beam2(m, ax, y + hy, az, bx, y + hy, bz, bar, col, left);
            beam2(m, ax, y - hy, az, bx, y - hy, bz, bar, col, left);
        }
    }

    /** Permeation Guard: two ghosts of yourself slide in and into you, then four little skins keep turning round you (the worn shroud is drawn by the armour). */
    private void guard(MagicMesh m, float t, float dur, float r) {
        float out = fade(t, dur, 14), in = t / 18;
        if (in < 1) for (int s = -1; s <= 1; s += 2) {
            float d = 0.35f + 2.1f * (1 - ease(in));
            ghost(m, -0.1f * s, 0, s * d, 1, 0, 0.4f * (1 - in), alpha(s < 0 ? CYAN : VIO, 0.45f), s < 0 ? PALE : LILAC, sin(PI * clamp(in)) );
        }
        ripple(m, 0, 0.08f, 0, FLOOR, 4, r * 1.7f, (t - 12) / 16, CYAN, 1);
        float show = smooth((t - 8) / 10) * out;
        frame(m, 0, 0.05f, 0, FLOOR, 4, t * 0.03f, r * 0.75f, 0.055f, CYAN, show * 0.85f);
        for (int k = 0; k < 4; k++) {                                                                // the skins: tall panes turning at the waist
            float a = t * 0.07f + k * TAU / 4, x = cos(a) * r * 0.9f, z = sin(a) * r * 0.9f, y = 0.75f + 0.14f * sin(t * 0.12f + k * 1.9f), tx = -sin(a) * 0.45f, tz = cos(a) * 0.45f, hh = 0.62f;
            int col = k % 2 == 0 ? CYAN : VIO;
            float show2 = show * clamp(len3(m.eye(0) - x, m.eye(1) - y, m.eye(2) - z) - 0.9f);
            quad(m, x - tx, y - hh, z - tz, x + tx, y - hh, z + tz, x + tx, y + hh, z + tz, x - tx, y + hh, z - tz, alpha(col, 0.4f * show2));
            float f = frac(t / 22 + k * 0.25f);
            for (int ring = 0; ring < 2; ring++) {
                float s = ring == 0 ? 1 : 0.2f + 0.65f * f, l = show2 * (ring == 0 ? 1 : 1 - f);
                beam2(m, x - tx * s, y - hh * s, z - tz * s, x + tx * s, y - hh * s, z + tz * s, 0.035f, PALE, l);
                beam2(m, x - tx * s, y + hh * s, z - tz * s, x + tx * s, y + hh * s, z + tz * s, 0.035f, PALE, l);
                beam2(m, x - tx * s, y - hh * s, z - tz * s, x - tx * s, y + hh * s, z - tz * s, 0.035f, col, l);
                beam2(m, x + tx * s, y - hh * s, z + tz * s, x + tx * s, y + hh * s, z + tz * s, 0.035f, col, l);
            }
        }
    }

    /** Phase Step: you are out of step with the world: a violet you and a cyan you stutter at either side and never stand where you stand. */
    private void step(MagicMesh m, float t, float dur, float r) {
        float out = fade(t, dur, 8), in = clamp(t / 4);
        int beat = (int) (t / 3);
        for (int s = -1; s <= 1; s += 2) {
            float jz = s * (1.05f + 0.35f * rnd(beat, s + 2)), jx = (rnd(beat, s + 5) - 0.6f) * 0.7f;
            ghost(m, jx, 0, jz, 1, 0, (beat % 2 == 0 ? 0.9f : -0.9f) * s, alpha(s < 0 ? CYAN : VIO, 0.42f), s < 0 ? PALE : LILAC, out * in);
            float ox = (rnd(beat - 1, s + 5) - 0.6f) * 0.7f - 0.55f, oz = s * (1.4f + 0.3f * rnd(beat - 1, s + 2));
            ghost(m, ox, 0, oz, 0.92f, 0, 0, alpha(s < 0 ? CYAN : VIO, 0.14f), alpha(s < 0 ? PALE : LILAC, 0.5f), out * in);
        }
        for (int i = 0; i < 6; i++) {                                                                 // footprints that open and close behind
            float q = frac(t / 14 + i / 6f);
            frame(m, 0.5f - q * 2.4f, 0.05f + 0.005f * i, (i % 2 == 0 ? 0.35f : -0.35f), FLOOR, 4, 0, 0.14f + 0.24f * q, 0.05f, i % 2 == 0 ? CYAN : VIO, out * (1 - q));
        }
        frame(m, 0, 0.04f, 0, FLOOR, 4, t * 0.12f, 0.95f * r, 0.05f, PALE, out * 0.75f);
        for (int i = 0; i < 6; i++) {
            float z = (i % 2 == 0 ? 1 : -1) * (0.7f + 0.9f * rnd(i + beat, 12)), y = 0.2f + 1.5f * rnd(i + beat, 13);
            beam2(m, -0.3f - rnd(i, 14), y, z, -1.3f - rnd(i, 14), y, z, 0.02f, i % 2 == 0 ? PALE : LILAC, out * 0.85f);      // the streaks of running
        }
    }

    /** Ghost Zone: a place outside the world's rules: see-through blocks stack up round its edge and others float where no block could. */
    private void ghostZone(MagicMesh m, float t, float dur, float r) {
        float out = fade(t, dur, 14), grow = ease(t / 14), rr = r * (0.3f + 0.7f * grow);
        frame(m, 0, 0.05f, 0, FLOOR, 24, 0, rr, 0.16f, CYAN, out);
        frame(m, 0, 0.04f, 0, FLOOR, 4, t * 0.012f, rr * 0.707f, 0.07f, VIO, out * 0.8f);
        frame(m, 0, 0.045f, 0, FLOOR, 4, -t * 0.012f, rr * 0.707f, 0.07f, CYAN, out * 0.8f);
        ripple(m, 0, 0.09f, 0, FLOOR, 24, rr, frac(t / 34), PALE, out * 0.55f);
        for (int i = 0; i < 24; i++) {                                                                 // a thin skin for a wall
            float a = i * TAU / 24, b = (i + 1) * TAU / 24, y0 = 0.85f + 0.25f * sin(t * 0.09f + i * 0.8f), y1 = 0.85f + 0.25f * sin(t * 0.09f + (i + 1) * 0.8f);
            float ax = cos(a) * rr, az = sin(a) * rr, bx = cos(b) * rr, bz = sin(b) * rr;
            quad(m, ax, 0, az, bx, 0, bz, bx, y1 * grow, bz, ax, y0 * grow, az, alpha(i % 2 == 0 ? CYAN : DEEP, 0.24f * out));
            beam2(m, ax, y0 * grow, az, bx, y1 * grow, bz, 0.035f, PALE, out);
        }
        for (int i = 0; i < 8; i++) {                                                                  // stacks of ghost blocks round the rim
            float a = i * TAU / 8 + 0.39f, x = cos(a) * rr, z = sin(a) * rr, up = ease((t - i * 1.2f) / 12f);
            for (int k = 0, n = 2 + i % 2 * 2; k < n; k++) {
                float s = 0.36f - 0.035f * k, y = (0.36f + k * 0.74f) * up + 0.08f * sin(t * 0.1f + i + k) * k;
                gbox(m, x + (k > 1 ? 0.15f * sin(t * 0.07f + i) : 0), y, z, a + (k > 1 ? t * 0.04f : 0), s, s, s, alpha((i + k) % 3 == 0 ? VIO : CYAN, 0.45f), (i + k) % 3 == 0 ? LILAC : PALE, out);
            }
        }
        for (int i = 0, n = m.some(9, 5); i < n; i++) {                                                // blocks adrift inside, above the heads
            float a = i * 2.399f + t * 0.012f, d = r * (0.66f + 0.3f * rnd(i, 3)), s = 0.2f + 0.14f * rnd(i, 4), y = 2.7f + 0.9f * rnd(i, 5) + 0.18f * sin(t * 0.08f + i);
            gbox(m, cos(a) * d, y, sin(a) * d, t * 0.035f + i, s, s, s, alpha(i % 3 == 0 ? VIO : CYAN, 0.42f), i % 3 == 0 ? LILAC : PALE, out * grow);
            line(m, cos(a) * d, y - s - 0.15f, sin(a) * d, cos(a) * d, y - s - 0.7f, sin(a) * d, 0.022f, alpha(PALE, 0.6f * out * grow));
        }
        for (int i = 0, n = m.some(30, 10); i < n; i++) {
            float q = frac(t / 36 + rnd(i, 6)), a = rnd(i, 7) * TAU, d = r * (float) Math.sqrt(rnd(i, 8)) * 0.95f;
            mote(m, cos(a) * d, 0.1f + q * 2.8f, sin(a) * d, 0.035f + 0.03f * rnd(i, 9), i % 3 == 0 ? LILAC : PALE, out * grow * sin(q * PI) * clamp(d - 1.4f));
        }
    }

    /** Vanish from Sight: a square scan runs up you and takes you with it; two of you walk off both ways and break into pixels; an eye shuts overhead. */
    private void vanish(MagicMesh m, float t, float dur) {
        float out = fade(t, dur, 6), up = ease(t / (dur * 0.45f)), y = 0.05f + 2.35f * up;
        ripple(m, 0, 0.05f, 0, FLOOR, 4, 2.2f, t / 16, CYAN, 1);
        frame(m, 0, y, 0, FLOOR, 4, 0, 0.82f, 0.08f, PALE, out * (1 - smooth((t - dur * 0.45f) / 6)));
        for (int k = 0; k < 4; k++) {
            float a = k * TAU / 4 + PI / 4, x = cos(a) * 1.16f, z = sin(a) * 1.16f;
            beam2(m, x, 0.05f, z, x, y, z, 0.022f, k % 2 == 0 ? CYAN : VIO, out * (1 - smooth((t - dur * 0.45f) / 8)));
        }
        float go = t / (dur * 0.7f);
        if (go < 1) for (int s = -1; s <= 1; s += 2) {
            float z = s * (0.8f + 1.5f * ease(go));
            ghost(m, -0.2f, 0, z, 1, s * PI / 2, sin(t * 0.7f), alpha(s < 0 ? CYAN : VIO, 0.5f * (1 - go)), s < 0 ? PALE : LILAC, 1 - smooth((go - 0.45f) / 0.55f));
        }
        for (int i = 0, n = m.some(40, 14); i < n; i++) {                                              // what is left of you, coming apart
            float born = rnd(i, 1) * dur * 0.4f, age = (t - born) / (dur * 0.5f);
            if (age <= 0 || age >= 1) continue;
            float a = rnd(i, 2) * TAU, d = 0.75f + 1.2f * ease(age), h = 0.1f + 2.0f * born / (dur * 0.4f) + 0.6f * age;
            mote(m, cos(a) * d, h, sin(a) * d, 0.085f * (1 - age), i % 3 == 0 ? VIO : i % 3 == 1 ? PALE : CYAN, 1 - age * age);
        }
        float shut = smooth((t - dur * 0.35f) / (dur * 0.3f)), show = span(t, 2, 6, dur - 8, dur);       // the eye that loses you
        float ey = 3.0f, lid = 0.38f * (1 - shut) + 0.02f;
        for (int i = 0; i < 8; i++) {
            float a = -1 + i / 4f, b = a + 0.25f;
            float ya = lid * (1 - a * a), yb = lid * (1 - b * b);
            quad(m, 0, ey - ya, a * 0.75f, 0, ey - yb, b * 0.75f, 0, ey + yb, b * 0.75f, 0, ey + ya, a * 0.75f, alpha(ABYSS, 0.8f * show));
            beam2(m, 0, ey + ya, a * 0.75f, 0, ey + yb, b * 0.75f, 0.04f, PALE, show);
            beam2(m, 0, ey - ya * (1 - 2 * shut), a * 0.75f, 0, ey - yb * (1 - 2 * shut), b * 0.75f, 0.04f, CYAN, show);
        }
        if (shut < 0.7f) box(m, 0, ey, 0, 0.04f, 0, 0, 0, lid * 0.6f, 0, 0, 0, 0.11f, DEEP, WHITE, show);
        else for (int i = -2; i <= 2; i++) beam2(m, 0, ey - 0.38f * (1 - i * i / 7f), i * 0.24f, 0, ey - 0.38f * (1 - i * i / 7f) - 0.2f, i * 0.29f, 0.025f, PALE, show);
    }

    // ------------------------------------------------------------------ bursts
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        switch (spell) {
            case 0 -> boltHit(m, t, dur, p);
            case 5 -> stepBurst(m, t, dur, p);
            case 6 -> through(m, t, dur, p);
            case 7 -> pierced(m, t, dur, p);
            case 9 -> slip(m, t, dur, p);
            case 12 -> slashes(m, t, dur, p);
            default -> { return false; }
        }
        return true;
    }

    /** The bolt's hit: three square skins open across one another and a hollow cube bursts out of the middle. */
    private void boltHit(MagicMesh m, float t, float dur, float p) {
        float r = 1.9f * p, k = t / dur, out = fade(t, dur, 7), e = ease(t / 6);
        ripple(m, 0, 0, 0, ACROSS, 4, r * 1.3f, k * 1.25f, CYAN, 1);
        ripple(m, 0, 0, 0, SIDE, 4, r * 1.15f, k * 1.25f - 0.08f, PALE, 1);
        ripple(m, 0, -0.9f, 0, FLOOR, 4, r * 1.5f, k, CYAN, 1);
        cage(m, 0, 0, 0, t * 0.12f, r * 0.6f * e, r * 0.6f * e, 0.055f * p, WHITE, out * (1 - k * 0.4f));
        gbox(m, 0, 0, 0, t * 0.12f, r * 0.6f * e, r * 0.6f * e, r * 0.6f * e, alpha(CYAN, 0.28f), 0, out * (1 - k));
        cage(m, 0, 0, 0, -t * 0.2f, r * 0.34f * e, r * 0.34f * e, 0.04f * p, VIO, out);
        for (int i = 0; i < 8; i++) {                                                                  // small blocks through and away
            float a = i * TAU / 8 + 0.4f, d = r * 1.25f * ease(k * 1.3f), s = 0.22f * p * (1 - k * 0.6f);
            gbox(m, cos(a) * d * 0.7f, sin(a * 2.3f) * d * 0.55f, sin(a) * d, a + t * 0.3f, s, s, s, alpha(i % 2 == 0 ? CYAN : VIO, 0.6f), i % 2 == 0 ? PALE : LILAC, out);
        }
        if (t < 5) box(m, 0, 0, 0, 0.3f * p * (1 - t / 5), 0, 0, 0, 0.3f * p * (1 - t / 5), 0, 0, 0, 0.3f * p * (1 - t / 5), PALE, WHITE, 1);
        scatter(m, 0, 0, 0, r * 1.7f, k, 30, 0.11f * p, 21);
    }

    /** Phase Step begins: you split in two, to each side. A blow that goes through you leaves only two skins at your waist (the smaller send). */
    private void stepBurst(MagicMesh m, float t, float dur, float p) {
        float k = t / dur, out = fade(t, dur, 6);
        if (p < 0.75f) {
            for (int i = 0; i < 2; i++) { float q = clamp(k * 1.5f - i * 0.3f); frame(m, 0, -0.15f - 0.5f * i, 0, FLOOR, 4, i * 0.4f, 1.0f + 1.4f * ease(q), 0.2f * (1 - q) + 0.05f, i == 0 ? PALE : VIO, q > 0 ? 1 - q * q : 0); }
            for (int s = -1; s <= 1; s += 2) ripple(m, 0, 0.1f, s * 1.4f, ACROSS, 4, 1.4f, k * 1.2f, s < 0 ? CYAN : VIO, 1);
            scatter(m, 0, -0.1f, 0, 1.5f, k, 14, 0.09f, 31);
            return;
        }
        ripple(m, 0, -0.92f, 0, FLOOR, 4, 2.4f * p, k * 1.2f, CYAN, 1);
        for (int s = -1; s <= 1; s += 2) {
            ghost(m, -0.15f, -1, s * (0.75f + 1.15f * ease(k * 1.4f)), 1, 0, 0.6f * s, alpha(s < 0 ? CYAN : VIO, 0.55f), s < 0 ? PALE : LILAC, out);
            ripple(m, -0.15f, 0, s * 1.3f, ACROSS, 4, 1.0f, k * 1.5f, s < 0 ? CYAN : VIO, 1);
            for (int i = 0; i < 3; i++) beam2(m, 0.1f, -0.6f + i * 0.55f, s * 0.6f, 0.1f, -0.6f + i * 0.55f, s * (0.7f + ease(k * 1.6f)), 0.022f, PALE, out * (1 - k));
        }
        scatter(m, 0, 0, 0, 2.2f, k, 24, 0.09f, 41);
    }

    /** Phase Through, at both doors: the wall's face ripples wide, and a ghost of you walks through it the way you look (+x). */
    private void through(MagicMesh m, float t, float dur, float p) {
        float k = t / dur, out = fade(t, dur, 7);
        for (int i = 0; i < 4; i++) {                                                                   // the face of the wall running like water
            float q = frac(t / 14 + i / 4f), h = 0.55f + 1.5f * q;
            frame(m, -0.02f * i, 0.05f, 0, ACROSS, 4, 0, h * p, 0.13f * (1 - q) + 0.02f, i % 2 == 0 ? CYAN : VIO, out * sin(q * PI) * clamp(t / 4 + 0.4f));
        }
        ripple(m, 0, 0.1f, 0, ACROSS, 4, 2.3f * p, k * 1.3f, PALE, 1);
        float x = -1.7f + 3.0f * ease(k * 1.15f), clear = clamp(len3(m.eye(0) - x, m.eye(1) - 0.72f, m.eye(2)) - 0.8f);
        ghost(m, x, -1, 0, 1, 0, sin(t * 0.8f), alpha(CYAN, (0.55f - 0.3f * clamp(x)) * clear), alpha(PALE, clear), out * (1 - smooth((x - 0.5f) / 0.8f)));
        ghost(m, x - 0.7f, -1, 0, 0.95f, 0, 0.5f, alpha(VIO, 0.25f * clear), alpha(LILAC, clear), out * 0.8f * (1 - smooth((x - 1.0f) / 0.8f)));
        for (int i = 0; i < 3; i++) {                                                                   // arrows of light on the floor: this way
            float q = frac(t / 11 + i / 3f), ax = -1.6f + 3.4f * q, l = out * sin(q * PI);
            beam2(m, ax - 0.35f, -0.9f, -0.55f, ax, -0.9f, 0, 0.06f, PALE, l);
            beam2(m, ax - 0.35f, -0.9f, 0.55f, ax, -0.9f, 0, 0.06f, PALE, l);
        }
        for (int i = 0, n = m.some(26, 10); i < n; i++) {
            float q = frac(t / 13 + rnd(i, 1)), z = (rnd(i, 2) - 0.5f) * 3.2f * p, y = -0.9f + 2.2f * rnd(i, 3);
            float l = out * sin(q * PI) * clamp(Math.abs(z) + Math.abs(y - 0.6f) - 0.5f);
            line(m, -0.6f + 2.2f * q, y, z, 0.0f + 2.2f * q, y, z, 0.02f, alpha(i % 3 == 0 ? VIO : PALE, l));
            mote(m, 0.05f + 2.2f * q, y, z, 0.05f, i % 3 == 0 ? LILAC : PALE, l);
        }
    }

    /** The strike lands: the armour in front stays whole, the blow is already out of the back; the barriers round it break into shards. */
    private void pierced(MagicMesh m, float t, float dur, float p) {
        float k = t / dur, out = fade(t, dur, 7), e = ease(t / 5);
        ripple(m, -0.5f, 0, 0, ACROSS, 6, 2.6f * p, k * 1.2f + 0.08f, PALE, 1);
        ripple(m, 0.6f, 0, 0, ACROSS, 6, 3.3f * p, k * 1.2f - 0.05f, CYAN, 1);
        for (int i = 0; i < 4; i++) {                                                                   // a star of force standing across the blow
            float a = i * TAU / 4 + PI / 4, far = 3.0f * p * e, fat = 0.95f * p * (1 - k);
            quad(m, 0.2f, sin(a) * 0.4f - cos(a) * fat, cos(a) * 0.4f + sin(a) * fat, 0.2f, sin(a) * far, cos(a) * far, 0.2f, sin(a) * far, cos(a) * far, 0.2f, sin(a) * 0.4f + cos(a) * fat, cos(a) * 0.4f - sin(a) * fat, alpha(PALE, 0.95f * out));
            beam2(m, 0.2f, sin(a) * 0.5f, cos(a) * 0.5f, 0.2f, sin(a) * far, cos(a) * far, 0.04f, WHITE, out * (1 - k * 0.7f));
        }
        plate(m, -0.55f, 0, p * 1.25f, out);
        float tip = 0.4f + 2.6f * e * p, fat = 0.42f * p * (1 - smooth((k - 0.35f) / 0.6f));
        for (int i = 0; i < 4; i++) {                                                                   // the blow coming out behind: a square lance
            float a = i * TAU / 4 + PI / 4, b = a + TAU / 4;
            quad(m, 0.35f, sin(a) * fat, cos(a) * fat, tip, 0, 0, tip, 0, 0, 0.35f, sin(b) * fat, cos(b) * fat, alpha(i % 2 == 0 ? PALE : CYAN, 0.85f * out));
            beam2(m, 0.35f, sin(a) * fat, cos(a) * fat, tip, 0, 0, 0.03f, WHITE, out * clamp(fat * 6));
        }
        for (int i = 0; i < 9; i++) {
            float a = i * TAU / 9, spread = 1.3f * p * ease(k * 1.5f);
            beam2(m, 0.5f, sin(a) * 0.3f, cos(a) * 0.3f, 0.7f + 1.1f * e, sin(a) * (0.35f + spread), cos(a) * (0.35f + spread), 0.055f, i % 2 == 0 ? PALE : VIO, out * (1 - k));
        }
        for (int i = 0, n = m.some(14, 8); i < n; i++) {                                                // the broken barrier
            float a = i * 2.399f, d = (1.0f + 2.3f * ease(k * 1.2f)) * p, y = sin(a) * d * 0.8f - 1.4f * k * k, z = cos(a) * d, s = 0.24f + 0.18f * rnd(i, 2), spin = t * 0.4f + i;
            float cx = -0.2f + (rnd(i, 3) - 0.5f) * 0.8f, ay = sin(spin) * s, az = cos(spin) * s;
            y = Math.max(-0.95f, y);
            quad(m, cx, y + ay, z + az, cx + s * 0.6f, y - az, z + ay, cx, y - ay * 0.7f, z - az * 0.7f, cx, y - ay * 0.7f, z - az * 0.7f, alpha(i % 2 == 0 ? CYAN : LILAC, 0.75f * out));
            line(m, cx, y + ay, z + az, cx + s * 0.6f, y - az, z + ay, 0.02f, alpha(WHITE, out));
        }
        ripple(m, 0, -0.92f, 0, FLOOR, 4, 1.8f * p, k * 1.2f, VIO, 1);
    }

    /** The guard that stays whole: a breastplate of light with two shoulders, see-through. */
    private static void plate(MagicMesh m, float x, float y, float p, float left) {
        float s = p * 0.85f;
        gbox(m, x, y + 0.02f * s, 0, 0, 0.09f, 0.48f * s, 0.46f * s, alpha(DEEP, 0.5f), PALE, left);
        gbox(m, x, y + 0.45f * s, -0.64f * s, 0, 0.11f, 0.17f * s, 0.22f * s, alpha(CYAN, 0.55f), PALE, left);
        gbox(m, x, y + 0.45f * s, 0.64f * s, 0, 0.11f, 0.17f * s, 0.22f * s, alpha(CYAN, 0.55f), PALE, left);
        gbox(m, x, y - 0.6f * s, 0, 0, 0.1f, 0.1f * s, 0.4f * s, alpha(CYAN, 0.55f), PALE, left);
    }

    /** Magic Slip: arrows and a ball of magic come at you, go thin at one skin, cross you as ghosts and leave by the other. */
    private void slip(MagicMesh m, float t, float dur, float p) {
        float out = fade(t, dur, 9);
        for (int s = -1; s <= 1; s += 2) {                                                              // the two skins, front and back
            float x = s * 1.15f, breathe = 1 + 0.05f * sin(t * 0.4f);
            frame(m, x, -0.05f, 0, ACROSS, 6, 0, 1.25f * p * breathe * ease(t / 6), 0.07f, s > 0 ? CYAN : VIO, out);
            frame(m, x, -0.05f, 0, ACROSS, 6, 0, 0.8f * p * ease(t / 8), 0.03f, PALE, out * 0.7f);
        }
        for (int i = 0; i < 6; i++) {
            float a = i * TAU / 6, y = -0.05f + sin(a) * 1.25f * p * ease(t / 6), z = cos(a) * 1.25f * p * ease(t / 6);
            line(m, -1.15f, y, z, 1.15f, y, z, 0.018f, alpha(PALE, 0.6f * out));
        }
        for (int i = 0; i < 6; i++) {
            float born = i * 2.6f, x = 4.6f - (t - born) * 0.62f, z = (i % 2 == 0 ? 1 : -1) * (0.55f + 0.55f * rnd(i, 3)), y = -0.75f + 1.05f * rnd(i, 4);
            if (t < born || x < -4) continue;
            boolean inside = x < 1.15f;
            if (i == 2 || i == 5) orb(m, x, y, z, t, inside, out * clamp((x + 4) / 2.5f));
            else arrow(m, x, y, z, inside, out * clamp((x + 4) / 2.5f));

            ripple(m, 1.15f, y, z, ACROSS, 6, 0.75f, (t - born - 5.6f) / 9, CYAN, 1);
            ripple(m, -1.15f, y, z, ACROSS, 6, 0.75f, (t - born - 9.3f) / 9, VIO, 1);
        }
    }

    /** A vanilla arrow flying toward -x, x the point: solid before the skin, a ghost past it. */
    private static void arrow(MagicMesh m, float x, float y, float z, boolean ghost, float left) {
        if (ghost) {
            gbox(m, x + 0.75f, y, z, 0, 0.75f, 0.06f, 0.06f, alpha(CYAN, 0.45f), PALE, left);
            gbox(m, x, y, z, 0, 0.14f, 0.13f, 0.13f, alpha(CYAN, 0.45f), PALE, left);
            gbox(m, x + 1.45f, y, z, 0, 0.18f, 0.21f, 0.018f, alpha(VIO, 0.45f), LILAC, left);
            line(m, x + 1.6f, y, z, x + 2.7f, y, z, 0.025f, alpha(LILAC, 0.6f * left));
            return;
        }
        box(m, x + 0.75f, y, z, 0.72f, 0, 0, 0, 0.055f, 0, 0, 0, 0.055f, 0xFF4A2F16, 0xFFB98C52, left);
        box(m, x, y, z, 0.15f, 0, 0, 0, 0.13f, 0, 0, 0, 0.13f, 0xFF3A3E48, 0xFFC9CED8, left);
        box(m, x + 1.38f, y, z, 0.2f, 0, 0, 0, 0.21f, 0, 0, 0, 0.02f, 0xFF8A8F9A, 0xFFF4F6FA, left);
        box(m, x + 1.38f, y, z, 0.2f, 0, 0, 0, 0.02f, 0, 0, 0, 0.21f, 0xFF8A8F9A, 0xFFF4F6FA, left);
    }

    /** A blocky ball of a foe's magic (orange, so it reads as hostile), turned ghost past the skin. */
    private static void orb(MagicMesh m, float x, float y, float z, float t, boolean ghost, float left) {
        float a = t * 0.4f, c = cos(a) * 0.2f, s = sin(a) * 0.2f;
        if (ghost) gbox(m, x, y, z, a, 0.22f, 0.22f, 0.22f, alpha(CYAN, 0.45f), PALE, left);
        else box(m, x, y, z, c, 0, s, 0, 0.2f, 0, -s, 0, c, 0xFFB02E0A, 0xFFFFC24A, left);
        for (int i = 1; i <= 4; i++) mote(m, x + i * 0.3f, y + 0.09f * sin(t + i * 2), z + 0.09f * cos(t + i * 3), 0.11f - i * 0.018f, ghost ? PALE : 0xFFFF7A1E, left);
    }

    /** Unseen Creation's blows: three cuts out of nothing, one after another, with the dim shape of who made them. */
    private void slashes(MagicMesh m, float t, float dur, float p) {
        float out = fade(t, dur, 6), r = 2.8f * p;
        ripple(m, -0.4f, 0, 0, ACROSS, 4, r * 0.75f, t / 12, VIO, 1);
        for (int i = 0; i < 3; i++) {
            float q = clamp((t - i * 2.2f) / 4f), gone = clamp((t - i * 2.2f - 7) / 7f);
            if (q <= 0 || gone >= 1) continue;
            float roll = i == 0 ? 0.75f : i == 1 ? -0.7f : 0.08f, cr = cos(roll), sr = sin(roll), x = -0.15f + i * 0.12f;
            float py = 0, pz = 0, px = 0, pw = 0;
            for (int j = 0; j <= 9; j++) {
                float s = -1 + 2f * j / 9 * q, bow = (1 - s * s) * 0.5f * r, w = 0.4f * r * (1 - s * s) * (1 - gone) + 0.012f;
                float z = s * r * cr - bow * sr * 0.5f, y = s * r * sr + bow * cr * 0.5f, bx = x + bow * 0.4f;
                if (j > 0) {
                    quad(m, px, py - pw * cr, pz + pw * sr, bx, y - w * cr, z + w * sr, bx, y + w * cr, z - w * sr, px, py + pw * cr, pz - pw * sr, alpha(i == 1 ? LILAC : PALE, 0.95f * out * (1 - gone)));
                    beam2(m, px, py + pw * cr, pz - pw * sr, bx, y + w * cr, z - w * sr, 0.06f, WHITE, out * (1 - gone));
                    beam2(m, px, py - pw * cr, pz + pw * sr, bx, y - w * cr, z + w * sr, 0.07f, i == 1 ? VIO : CYAN, out * (1 - gone));
                }
                px = bx; py = y; pz = z; pw = w;
            }
        }
        ghost(m, -1.15f, -1, -0.5f, 1.1f, 0.35f, 1, alpha(CYAN, 0.3f), PALE, span(t, 0, 2, 6, 12));
        scatter(m, 0, 0, 0, r * 1.5f, (t - 3) / (dur - 3), 22, 0.1f, 51);
    }

    private static float len3(float x, float y, float z) { return (float) Math.sqrt(x * x + y * y + z * z); }
}
