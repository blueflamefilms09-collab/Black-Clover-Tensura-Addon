package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Barrier Magic, one drawing for every spell: violet honeycomb cells with bright edges; the voodoo spells are dark panes with magenta edges, pins, masks and blocky weapons. */
final class BarrierSpells extends MagicArt {
    private static final String[] PAGES = {"barrier_strike", "hex_shards", "barrier_step", "voodoo_regalia", "barrier_cannon", "hexagon_wall", "deflecting_pane", "barrier_armour", "spatial_lock",
            "voodoo_shangrila", "voodoo_kingdom", "barrier_reclaim", "barrier_shove", "barrier_stairs", "barrier_lattice"};
    private static final int DEEP = 0xFF4A1C9E, FACE = 0xFF9450F0, EDGE = 0xFFF2D4FF, PINK = 0xFFD870FF, WHITE = 0xFFFFFFFF, RIM = 0xFF7E30E0;
    private static final int DUSK = 0xFF200636, BLOOD = 0xFF60086A, HEX = 0xFFEA3CD0, HOT = 0xFFFFC8F4, INK = 0xFF12041E;
    private static final int KIT = NAMES.length - 1;
    private static final PaintFigure SWORD = new PaintFigure("barrier_sword", KIT), AXE = new PaintFigure("barrier_axe", KIT), ARROW = new PaintFigure("barrier_arrow", KIT), TRIDENT = new PaintFigure("barrier_trident", KIT),
            LOCK = new PaintFigure("barrier_lock", KIT), MASK = new PaintFigure("barrier_mask", KIT), PIN = new PaintFigure("barrier_pin", KIT), TOWER = new PaintFigure("barrier_tower", KIT), CROWNFIG = new PaintFigure("barrier_crown", KIT);
    private static final float[] SPEED = {1.7f, 1.3f, 2.4f, 1.7f};
    /** The cells of a sphere seen from its middle: x, y, z, cell radius. */
    private static final float[] BALL = sphere(3), BIG = sphere(2);

    @Override String[] pages() { return PAGES; }

    private static float[] sphere(int f) {
        float g = 1.618034f; float[][] v = {{-1, g, 0}, {1, g, 0}, {-1, -g, 0}, {1, -g, 0}, {0, -1, g}, {0, 1, g}, {0, -1, -g}, {0, 1, -g}, {g, 0, -1}, {g, 0, 1}, {-g, 0, -1}, {-g, 0, 1}};
        int[] s = {0, 11, 5, 0, 5, 1, 0, 1, 7, 0, 7, 10, 0, 10, 11, 1, 5, 9, 5, 11, 4, 11, 10, 2, 10, 7, 6, 7, 1, 8, 3, 9, 4, 3, 4, 2, 3, 2, 6, 3, 6, 8, 3, 8, 9, 4, 9, 5, 2, 4, 11, 6, 2, 10, 8, 6, 7, 9, 8, 1};
        java.util.List<float[]> p = new java.util.ArrayList<>();
        for (int i = 0; i < 60; i += 3) for (int a = 0; a <= f; a++) for (int b = 0; a + b <= f; b++) {
            float[] q = new float[3]; for (int k = 0; k < 3; k++) q[k] = v[s[i]][k] * a + v[s[i + 1]][k] * b + v[s[i + 2]][k] * (f - a - b); float l = len(q[0], q[1], q[2]); for (int k = 0; k < 3; k++) q[k] /= l;
            boolean old = false; for (float[] o : p) old |= len(o[0] - q[0], o[1] - q[1], o[2] - q[2]) < 0.01f; if (!old) p.add(q);
        }
        float[] out = new float[p.size() * 4];
        for (int i = 0; i < p.size(); i++) {
            float[] a = p.get(i); float best = 9; for (float[] b : p) { float d = len(a[0] - b[0], a[1] - b[1], a[2] - b[2]); if (d > 0.01f && d < best) best = d; }
            float[] c = {a[0], a[1], a[2], best * 0.60f}; System.arraycopy(c, 0, out, i * 4, 4);
        }
        return out;
    }

    // ------------------------------------------------------------------ pieces
    /** One pane with n corners that faces n: see-through, darker to the middle, in a firm bright frame; {@code glow} adds a soft rim. w and h its half sizes. 12 faces, 24 glowing. */
    private static void cell(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float turn, float w, float h, int n, int face, int edge, float left, float glow) {
        if (left < 0.04f || w < 0.02f) return;
        float l = Math.max(1e-5f, len(nx, ny, nz)); nx /= l; ny /= l; nz /= l;
        float ax, ay, az; if (Math.abs(ny) < 0.93f) { l = len(nz, 0, nx); ax = nz / l; ay = 0; az = -nx / l; } else { ax = 1 - nx * nx; ay = -nx * ny; az = -nx * nz; l = len(ax, ay, az); ax /= l; ay /= l; az /= l; }
        float bx = ny * az - nz * ay, by = nz * ax - nx * az, bz = nx * ay - ny * ax;
        for (int ring = 0; ring < (glow > 0 ? 3 : 2); ring++) {
            int rows = ring == 2 ? 3 : 2;
            for (int i = 0; i < rows; i++) for (int k = 0; k <= n; k++) {
                float a = turn + (k % n) * TAU / n, q = ring == 0 ? i * 0.90f : ring == 1 ? (i == 0 ? 0.84f : 1.02f) : 0.62f + 0.24f * i, c = cos(a) * q * w, d = sin(a) * q * h;
                int col = ring == 0 ? alpha(face, left * (i == 0 ? 0.42f : 0.80f)) : ring == 1 ? alpha(i == 0 ? blend(edge, WHITE, 0.35f) : blend(edge, edge == HEX ? BLOOD : RIM, 0.8f), left) : alpha(edge, i == 1 ? glow * left * 0.8f : 0);
                m.node(x + ax * c + bx * d, y + ay * c + by * d, z + az * c + bz * d, 0.5f, 0.5f, col);
            }
            m.net(ring == 1 ? MOON : SOFT, ring == 2, n + 1);
        }
    }
    private static void cell(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float turn, float r, int face, int edge, float left, float glow) { cell(m, x, y, z, nx, ny, nz, turn, r, r, 6, face, edge, left, glow); }

    /** Only the bright outline of a hexagon. 6 faces. */
    private static void frame(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float turn, float r, float thick, int col, boolean light) {
        if (col >>> 24 < 8 || r < 0.05f) return;
        float l = Math.max(1e-5f, len(nx, ny, nz)); nx /= l; ny /= l; nz /= l;
        float ax, ay, az; if (Math.abs(ny) < 0.93f) { l = len(nz, 0, nx); ax = nz / l; ay = 0; az = -nx / l; } else { ax = 1; ay = 0; az = 0; }
        float bx = ny * az - nz * ay, by = nz * ax - nx * az, bz = nx * ay - ny * ax;
        for (int i = 0; i < 2; i++) for (int k = 0; k <= 6; k++) { float a = turn + (k % 6) * TAU / 6, q = r - i * thick, c = cos(a) * q, d = sin(a) * q; m.node(x + ax * c + bx * d, y + ay * c + by * d, z + az * c + bz * d, 0.5f, 0.5f, col); }
        m.net(light ? SOFT : MOON, light, 7);
    }

    /** A bright outline edged dark on both sides, so it never reads as a thin white line. */
    private static void ringed(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float turn, float r, float thick, int col, float left) {
        if (left < 0.04f) return;
        frame(m, x, y, z, nx, ny, nz, turn, r + thick * 0.5f, thick * 0.5f, alpha(DEEP, left), false);      // the three bands do not overlap
        frame(m, x, y, z, nx, ny, nz, turn, r, thick, alpha(col, left), false);
        frame(m, x, y, z, nx, ny, nz, turn, r - thick, thick * 0.7f, alpha(FACE, left * 0.8f), false);
    }

    /** A thick six-sided slab standing on y: top, sides, bright rim. */
    private static void slab(MagicMesh m, float x, float y, float z, float r, float high, float turn, int face, int edge, float left) {
        if (left < 0.04f || r < 0.05f) return;
        for (int i = 0; i < 2; i++) for (int k = 0; k <= 6; k++) { float a = turn + (k % 6) * TAU / 6; m.node(x + cos(a) * r, y + i * high, z + sin(a) * r, 0.5f, 0.5f, alpha(face, left * (i == 0 ? 0.45f : 0.75f) * (k % 2 == 0 ? 1 : 0.75f))); } m.net(SOFT, false, 7);
        cell(m, x, y + high, z, 0, 1, 0, turn, r, face, edge, left, 0.5f); frame(m, x, y, z, 0, 1, 0, turn, r, r * 0.1f, alpha(edge, left), false);
    }

    /** A band of light from a to b, wide at b. */
    private static void trail(MagicMesh m, float ax, float ay, float az, float bx, float by, float bz, float half, int col) {
        m.point(ax, ay, az, 0.01f, alpha(col, 0)); m.point((ax + bx) / 2, (ay + by) / 2, (az + bz) / 2, half * 0.55f, alpha(col, 0.55f)); m.point(bx, by, bz, half, col); m.ribbon(SOFT, false, 1, 0);
    }

    /** A blocky figure turned so that its own +y looks along d (the pin). */
    private static void aim(MagicMesh m, PaintFigure f, float x, float y, float z, float dx, float dy, float dz, float size) {
        float l = Math.max(1e-5f, len(dx, dy, dz));
        f.draw(m, x, y, z, size, (float) Math.atan2(dx, dz), (float) Math.acos(dy / l), -99, 99, 0.1f, WHITE);
    }

    private static void fig(MagicMesh m, PaintFigure f, float x, float y, float z, float size, float yaw, float tip) { if (size > 0.003f) f.draw(m, x, y, z, size, yaw, tip, -99, 99, 0.1f, WHITE); }

    private static PaintFigure weapon(int k) { return k == 0 ? SWORD : k == 1 ? AXE : k == 2 ? ARROW : TRIDENT; }

    // ------------------------------------------------------------------ casts
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        switch (spell) {
            case 0 -> strike(m, t, dur, len, p);
            case 1 -> swallows(m, t, dur, len);
            case 2 -> track(m, t, dur, len);
            case 3 -> regalia(m, t, dur, len);
            case 4 -> cannon(m, t, dur, len);
            case 10 -> drop(m, t, dur, len);
            case 12 -> shove(m, t, dur, len);
            default -> { return false; }
        }
        return true;
    }

    /** Barrier Strike: one heavy hexagon, two panes thick, spins in from his shoulder; its corners drag blades of light and it punches a row of hexagons out of the air behind it. */
    private void strike(MagicMesh m, float t, float dur, float len, float p) {
        float x = Math.min(len, 1.6f + len * t / dur), left = 1 - smooth((t - dur + 3) / 3), r = 1.8f * p * (0.6f + 0.4f * ease(t / 3)), turn = t * 0.32f, off = 1 - smooth((x - 1.6f) / 14), y = 0.45f * off + 1.0f * sin(PI * clamp((x - 1.6f) / Math.max(1, len - 1.6f))), z = 1.3f * off;
        for (int k = 0; k < 6; k++) {
            float a = turn + k * TAU / 6, c = cos(a), s = sin(a), tail = Math.max(1.4f, x - 6f);
            trail(m, tail, y + s * r * 1.9f, z + c * r * 1.9f, x, y + s * r, z + c * r, 0.34f * p, alpha(k % 2 == 0 ? PINK : RIM, left));
            trail(m, tail, y + s * r * 1.9f, z + c * r * 1.9f, x, y + s * r, z + c * r, 0.09f * p, alpha(WHITE, left));
        }
        for (int k = 0; k <= 6; k++) { float a = turn + (k % 6) * TAU / 6; m.node(x - 0.45f, y + sin(a) * r, z + cos(a) * r, 0.5f, 0.5f, alpha(DEEP, 0.9f * left)); m.node(x, y + sin(a) * r, z + cos(a) * r, 0.5f, 0.5f, alpha(FACE, 0.9f * left)); } m.net(SOFT, false, 2);
        cell(m, x - 0.45f, y, z, 1, 0, 0, turn, r, DEEP, FACE, left, 0); cell(m, x, y, z, 1, 0, 0, turn, r, FACE, EDGE, left, 0.9f); cell(m, x + 0.05f, y, z, 1, 0, 0, -turn, r * 0.5f, PINK, EDGE, left, 0.6f);
        frame(m, x + 0.02f, y, z, 1, 0, 0, turn, r * 1.16f, r * 0.16f, alpha(DEEP, left), false);
        m.halo(x, y, z, 0.3f, r * 1.8f, alpha(PINK, 0.45f * left));
        for (int i = 0; i < 5; i++) {
            float at = 2.8f + i * len * 0.17f, e = (x - at) / (len * 0.55f);
            if (e > 0 && e < 1) { float o = 1 - smooth((at - 1.6f) / 14); float ay = 0.45f * o + 1.0f * sin(PI * clamp((at - 1.6f) / Math.max(1, len - 1.6f)));
                ringed(m, at, ay, 1.3f * o, 1, 0, 0, i * 0.5f + e * 2, r * (1.0f + 1.3f * ease(e)), 0.3f * (1 - e) + 0.05f, blend(EDGE, PINK, e * 1.6f), (1 - e * e) * left); }
        }
        if (t < 6) { float e = t / 6; ringed(m, 1.7f, 0, 0, 1, 0, 0, PI / 6, 1.3f + 1.3f * ease(e), 0.3f * (1 - e), EDGE, 1 - e * e); frame(m, 1.75f, 0, 0, 1, 0, 0, 0, 1.0f + 0.9f * ease(e), 0.45f * (1 - e), alpha(PINK, 1 - e), true); }
    }

    /** Hex Shards: three little hexagons with swept wings and forked tails swoop wide like swallows and close on the foe. */
    private void swallows(MagicMesh m, float t, float dur, float len) {
        float left = 1 - smooth((t - dur + 3) / 3);
        for (int k = 0; k < 3; k++) {
            float u = clamp((t - k * 0.6f) / (dur * 0.8f)), v = u * u * (1.6f - 0.6f * u), oz = (k - 1) * 3.4f, oy = k == 1 ? 2.5f : 0.4f;
            float x = 1.3f + (len - 1.3f) * v, y = oy * sin(PI * u), z = oz * sin(PI * u);
            float w = clamp(u - 0.04f), px = 1.3f + (len - 1.3f) * w * w * (1.6f - 0.6f * w), dx = x - px, dy = y - oy * sin(PI * w), dz = z - oz * sin(PI * w), l = Math.max(1e-4f, len(dx, dy, dz)); dx /= l; dy /= l; dz /= l;
            if (u >= 1) { dx = 1; dy = dz = 0; }
            float sx = -dz, sz = dx, sl = Math.max(1e-4f, len(sx, 0, sz)); sx /= sl; sz /= sl;
            for (int i = 0; i <= 7; i++) { float q = clamp(u - (7 - i) * 0.05f), qv = q * q * (1.6f - 0.6f * q); m.point(1.3f + (len - 1.3f) * qv, oy * sin(PI * q), oz * sin(PI * q), 0.04f + 0.3f * i / 7, alpha(PINK, left * i / 7f)); } m.ribbon(SOFT, false, 1, 0);
            float flap = sin(t * 1.3f + k * 2) * 0.6f;
            for (int side = -1; side <= 1; side += 2) {
                for (int i = 0; i < 5; i++) {
                    float f = i / 4f, out = side * (0.55f + 2.1f * f), back = 1.6f * f * f, up = flap * f;
                    m.point(x - dx * back + sx * out, y - dy * back + up, z - dz * back + sz * out, 0.62f * (1 - f) + 0.03f, alpha(blend(FACE, EDGE, f), left));
                }
                m.blade(MOON, false, 1, 0, dx, dy, dz);
                m.point(x - dx * 0.2f, y - dy * 0.2f, z - dz * 0.2f, 0.1f, alpha(EDGE, left)); m.point(x - dx * 1.3f + sx * side * 0.65f, y - dy * 1.8f, z - dz * 1.8f + sz * side * 0.65f, 0.01f, alpha(FACE, left)); m.ribbon(MOON, false, 1, 0);
            }
            cell(m, x, y, z, dx, dy, dz, PI / 2, 1.0f, FACE, EDGE, left, 1f); frame(m, x - dx * 0.05f, y - dy * 0.05f, z - dz * 0.05f, dx, dy, dz, PI / 2, 1.2f, 0.2f, alpha(DEEP, left), false); m.halo(x, y, z, 0.3f, 1.7f, alpha(PINK, 0.6f * left));
        }
        if (t < 6) { float e = t / 6; for (int k = 0; k < 3; k++) frame(m, 1.6f, k == 1 ? 1.1f : 0, (k - 1) * 1.4f, 1, 0, 0, t * 0.2f, 0.4f + 0.7f * ease(e), 0.2f * (1 - e), alpha(EDGE, 1 - e * e), false); }
    }

    /** Barrier Step: a road of hexagon tiles unrolls under him, rails of light along its sides and chips thrown up like a wake. */
    private void track(MagicMesh m, float t, float dur, float len) {
        float head = len * ease(t / 6), gone = smooth((t - dur * 0.45f) / (dur * 0.5f)), y = -0.96f;
        int cols = Math.min(14, (int) (len / 0.9f) + 1);
        for (int i = 0; i < cols; i++) for (int side = 0; side < 2; side++) {
            float x = 0.4f + i * len / cols + side * 0.45f, z = (side - 0.5f) * 1.25f;
            if (x > head + 0.5f) continue;
            float in = ease((head - x) / 1.5f + 0.4f), left = 1 - smooth(gone * 2.2f - x / len * 1.2f), hot = clamp(1 - (head - x) / 2.5f);
            slab(m, x, y + 0.5f * (1 - in), z, 0.72f * (0.6f + 0.4f * in), 0.12f + 0.1f * hot, 0, blend(FACE, WHITE, hot * 0.5f), blend(FACE, EDGE, 0.4f + 0.6f * hot), left);
        }
        for (int side = -1; side <= 1; side += 2) {
            for (int i = 0; i <= 8; i++) { float f = i / 8f; m.point(head * f, y + 0.12f, side * 1.45f, 0.08f + 0.22f * f, alpha(PINK, (1 - gone) * (0.3f + 0.7f * f))); } m.ribbon(SOFT, false, 1, 0);
            for (int i = 0, n = m.some(7, 4); i < n; i++) {
                float x = len * (i + 0.5f) / n, age = t - 6 * x / len; if (age < 0 || age > 12) continue; float e = age / 12;
                cell(m, x - e, y + 2.0f * e * (1 - 0.5f * e) + 0.2f, side * (1.4f + 1.3f * ease(e)), 1, 0.4f, side * 0.5f, t * 0.5f + i, 0.45f * (1 - e * 0.6f), FACE, EDGE, 1 - e, 0);
            }
        }
        if (gone < 1) cell(m, head, -0.45f, 0, 1, 0.55f, 0, PI / 2, 1.3f, 0.7f, 6, FACE, EDGE, 1 - smooth((t - 6) / 6), 0.9f);
    }

    /** Voodoo Regalia: sword, axe, arrow and trident leave four dark hexagon gates and sweep out in a fan; the axe turns over. */
    private void regalia(MagicMesh m, float t, float dur, float len) {
        float left = 1 - smooth((t - dur + 3) / 3), k0 = len / 34f;
        if (t < 9) { float e = t / 9; frame(m, 1.7f, 0, 0, 1, 0, 0, t * 0.12f, 1.5f + 1.2f * ease(e), 0.28f * (1 - e), alpha(HEX, 1 - e * e), false); frame(m, 1.72f, 0, 0, 1, 0, 0, -t * 0.12f, 1.3f + 0.9f * ease(e), 0.2f * (1 - e), alpha(INK, 1 - e), false); }
        for (int k = 0; k < 4; k++) {
            float run = Math.min(SPEED[k] * (t + 1.5f), SPEED[k] * 20) * k0, off = 1 - 0.7f * smooth(run / 30), a = 0.12f * k, side = (k - 1.5f) * 2.5f, high = k == 1 || k == 2 ? 2.2f : 0.4f;
            float x = 1.4f + run * cos(a), y = high * off, z = run * sin(a) + side * off, keep = left * (1 - smooth((t * SPEED[k] - SPEED[k] * 19) / 4));
            if (t < 13) { float g = smooth((t - 6) / 7); cell(m, 1.6f, high, side, 1, 0, 0, t * 0.2f + k, (0.75f + 0.4f * g) * ease(t / 3), DUSK, HEX, 1 - g, 0.6f * (1 - g)); frame(m, 1.62f, high, side, 1, 0, 0, -t * 0.2f - k, (1.0f + 0.9f * g) * ease(t / 3), 0.09f, alpha(HEX, 1 - g), false); }
            if (keep < 0.1f) continue;
            float back = Math.max(1.5f, x - 4.5f), bo = 1 - 0.7f * smooth((back - 1.4f) / 30);
            trail(m, back, high * bo, run * sin(a) * (back - 1.4f) / Math.max(1, x - 1.4f) + side * bo, x - 0.8f, y, z, 0.55f, alpha(k % 2 == 0 ? HEX : RIM, keep));
            trail(m, back, high * bo, run * sin(a) * (back - 1.4f) / Math.max(1, x - 1.4f) + side * bo, x - 0.8f, y, z, 0.24f, alpha(INK, keep));
            fig(m, weapon(k), x, y, z, (k == 2 ? 2.2f : 2.45f) / 16 * keep, PI / 2 - a, k == 1 ? t * 0.85f : 0);
            frame(m, x - 0.6f, y, z, 1, 0, 0, k + t * 0.4f * (k % 2 == 0 ? 1 : -1), 1.3f, 0.16f, alpha(HEX, 0.9f * keep), false);
            m.halo(x, y, z, 0.6f, 1.2f, alpha(BLOOD, 0.7f * keep));
        }
    }

    /** Barrier Cannon: six long plates slam together into a hexagonal barrel beside his shoulder, the muzzle charges and a thick beam rams across through rings of hexagons onto the mark. */
    private void cannon(MagicMesh m, float t, float dur, float len) {
        float set = ease(t / 4), fire = clamp((t - 4) / 2), end = smooth((t - dur + 9) / 9), kick = fire > 0 ? clamp(1 - (t - 5) / 7) * 0.45f : 0, x0 = 1.7f - kick, x1 = 4.4f - kick, rad = 1.05f + 2.0f * (1 - set) + 1.3f * end;
        float oy = 0.55f, oz = 2.0f;
        for (int k = 0; k < 6; k++) {
            float a = k * TAU / 6 + 1.2f * (1 - set), mid = a + TAU / 12, c = cos(a), s = sin(a), c2 = cos(a + TAU / 6), s2 = sin(a + TAU / 6);
            for (int i = 0; i < 3; i++) { float x = x0 + (x1 - x0) * i / 2; m.node(x, oy + s * rad * 0.97f, oz + c * rad * 0.97f, 0.5f, 0.5f, alpha(i == 1 ? FACE : DEEP, (1 - end) * 0.7f)); m.node(x, oy + s2 * rad * 0.97f, oz + c2 * rad * 0.97f, 0.5f, 0.5f, alpha(i == 1 ? FACE : DEEP, (1 - end) * 0.7f)); } m.net(SOFT, false, 2);
            m.point(x0, oy + s * rad, oz + c * rad, 0.055f, alpha(EDGE, 1 - end)); m.point(x1, oy + s * rad, oz + c * rad, 0.075f, alpha(WHITE, 1 - end)); m.ribbon(MOON, false, 1, 0);
            cell(m, (x0 + x1) / 2, oy + sin(mid) * rad * 1.16f, oz + cos(mid) * rad * 1.16f, 0, sin(mid), cos(mid), 0, 0.55f, FACE, EDGE, 1 - end, 0);
        }
        frame(m, x0, oy, oz, 1, 0, 0, 0, rad * 1.12f, 0.17f, alpha(EDGE, 1 - end), false); frame(m, x1, oy, oz, 1, 0, 0, 0, rad * 1.35f, 0.24f, alpha(PINK, 1 - end), false);
        float charge = smooth(t / 4) * (1 - end); m.light(x1, oy, oz, 0.9f * charge * (1 + 0.8f * clamp(1 - Math.abs(t - 5) / 3)), PINK, charge);
        if (fire <= 0) return;
        float dx = len - x1, dl = len(dx, oy, oz), thin = 1 - end, beat = 1 + 0.08f * sin(t * 2.3f), blast = clamp((t - 4) / 9), run = dl * fire;
        if (blast < 1) {
            frame(m, x1 + 0.1f, oy, oz, 1, 0, 0, PI / 6, 1.4f + 2.2f * ease(blast), 0.45f * (1 - blast), alpha(EDGE, 1 - blast * blast), false);
            for (int k = 0; k < 6; k++) { float a = k * TAU / 6 + TAU / 12, q = rad + 0.4f + 2.4f * ease(blast); trail(m, x0 + 0.2f, oy + sin(a) * rad, oz + cos(a) * rad, x0 - 0.5f, oy + sin(a) * q, oz + cos(a) * q, 0.28f * (1 - blast), alpha(k % 2 == 0 ? WHITE : PINK, 1 - blast)); }
        }
        for (int layer = 0; layer < 3; layer++) {
            float r = (layer == 0 ? 1.0f : layer == 1 ? 0.62f : 0.26f) * thin * beat;
            int c = layer == 0 ? DEEP : layer == 1 ? PINK : WHITE; float a = thin * (layer == 0 ? 0.6f : 0.95f);
            m.ring(0, r * 0.5f, alpha(c, a)); m.ring(run * 0.12f, r, alpha(c, a)); m.ring(run * 0.9f, r, alpha(c, a)); m.ring(run, r * 0.2f, alpha(PINK, thin));
            m.turned(layer == 2 ? SOFT : RIBBON, layer == 2, x1, oy, oz, dx, -oy, -oz, 6, 1, 3, -t * 0.18f, t * 0.09f, 0.3f, EVEN);
        }
        for (int i = 0, n = m.some(8, 4); i < n; i++) {
            float f = frac(i / (float) n + t * 0.07f), u = f * fire, x = x1 + dx * u;
            frame(m, x, oy * (1 - u), oz * (1 - u), dx, -oy, -oz, i + t * 0.25f, (1.9f - 0.6f * f) * thin, 0.2f, alpha(i % 2 == 0 ? EDGE : PINK, thin), false);
        }
        for (int k = 0; k < 6; k++) { float a = k * TAU / 6 + TAU / 12, f = frac(t * 0.17f + k * 0.5f), q = rad + 0.3f + 1.2f * f; trail(m, x0 + 0.4f, oy + sin(a) * rad, oz + cos(a) * rad, x0 - 0.2f * f, oy + sin(a) * q, oz + cos(a) * q, 0.16f * (1 - f) * thin, alpha(k % 2 == 0 ? WHITE : PINK, (1 - f) * thin)); }
        for (int k = 0; k < 3; k++) { float a = k * TAU / 3 + t * 0.5f; for (int i = 0; i <= 12; i++) { float u = i / 12f * fire, q = a + u * 9; m.point(x1 + dx * u, oy * (1 - u) + sin(q) * 1.25f * thin, oz * (1 - u) + cos(q) * 1.25f * thin, 0.12f, alpha(PINK, thin)); } m.ribbon(SOFT, false, 1, 0); }
    }

    /** Voodoo Kingdom's rain: a weapon drops point first out of a gate and stands in the foe. */
    private void drop(MagicMesh m, float t, float dur, float len) {
        float f = clamp(t / (dur * 0.55f)), x = 0.2f + (len - 1.4f) * f * f, left = 1 - smooth((t - dur + 4) / 4); int k = (int) (len * 7.3f) & 3;
        cell(m, 0, 0, 0, 1, 0, 0, t * 0.3f, 1.1f * ease(t / 3), DUSK, HEX, 1 - smooth((t - 6) / 6), 0.7f);
        trail(m, Math.max(0, x - 4), 0, 0, x, 0, 0, 0.45f, alpha(HEX, left)); trail(m, Math.max(0, x - 4), 0, 0, x, 0, 0, 0.18f, alpha(INK, left));
        fig(m, weapon(k), x, 0, 0, 1.6f / 16 * left, PI / 2, 0);
        if (f >= 1) { float e = clamp((t - dur * 0.55f) / (dur * 0.4f)); frame(m, len - 0.3f, 0, 0, 1, 0, 0, 0, 0.5f + 1.7f * ease(e), 0.3f * (1 - e), alpha(HOT, 1 - e), false); m.light(len - 0.5f, 0, 0, 1.2f, HEX, 1 - e); }
    }

    /** Barrier Shove: a wide wall-pane of cells is rammed forward, its echoes behind it, and cracks apart at the end of the push. */
    private void shove(MagicMesh m, float t, float dur, float len) {
        float e = ease(t / (dur * 0.55f)), x = 2.2f + (len + 0.9f - 2.2f) * e, crack = smooth((t - dur * 0.6f) / (dur * 0.4f)), left = 1 - crack, grow = 0.55f + 0.45f * ease(t / 3);
        for (int row = -1; row <= 2; row++) for (int col = -3; col <= 3; col++) {
            float z = col * 0.82f + ((row & 1) != 0 ? 0.41f : 0), y = row * 0.71f - 0.15f; if (z > 2.6f || row == 2 && Math.abs(col) > 2) continue;
            float bend = 0.07f * z * z, burst = 1 + 0.5f * crack;
            cell(m, x - bend + crack * (0.4f + rnd(col + 9, row + 3)), y * grow * burst, z * grow * burst, 1, 0, -0.14f * z, PI / 2 + crack * (rnd(col + 5, row) - 0.5f) * 3, 0.48f * grow * (1 - 0.45f * crack), 0xA89450F0, EDGE, left, col == 0 && row == 0 ? 1f : (1 - e) * 0.8f);
        }
        for (int g = 1; g <= 2; g++) { float gx = x - g * 0.6f * (1 - e * 0.5f); if (gx > 1.8f) cell(m, gx, -0.15f, 0, 1, 0, 0, 0, 2.6f * grow, 1.25f * grow, 6, 0x904A1C9E, FACE, left * (0.45f - 0.15f * g), 0); }
        for (int i = 0; i < 6; i++) { float side = i < 3 ? -1 : 1, y = (i % 3 - 1) * 0.85f - 0.15f; trail(m, Math.max(1.3f, x - 3), y * 0.7f, side * 2.1f, x - 0.2f, y, side * 2.75f, 0.13f, alpha(PINK, left)); }
        if (t > dur * 0.4f) { float k = clamp((t - dur * 0.4f) / (dur * 0.5f)); frame(m, len + 0.6f, -0.15f, 0, 1, 0, 0, 0, 1.2f + 2.2f * ease(k), 0.35f * (1 - k), alpha(HOT, 1 - k), false); ripple(m, len + 0.5f, -0.15f, 0, 1, 0, 0, 3.6f, k, PINK); }
    }

    // ------------------------------------------------------------------ zones
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        switch (spell) {
            case 5 -> wall(m, t, dur, r);
            case 6 -> mirrors(m, t, dur, r);
            case 8 -> spatialLock(m, t, dur, r);
            case 9 -> shangrila(m, t, dur, r);
            case 10 -> kingdom(m, t, dur, r);
            case 13 -> stairs(m, t, dur, r);
            case 14 -> lattice(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }

    /** Hexagon Wall: cell by cell the honeycomb flips in from his side and locks, from the foot in the middle outward; a light runs over it; it comes down from the top. */
    private void wall(MagicMesh m, float t, float dur, float r) {
        float k = r / 3.5f, out = clamp((t - dur + 24) / 22);
        for (int row = 0; row < 4; row++) for (int col = 0, n = row % 2 == 0 ? 6 : 7; col < n; col++) {
            float z = (col - (n - 1) / 2f) * 1.17f * k, y = (0.66f + row * 1.01f) * k, at = row * 2.6f + Math.abs(z) * 1.5f, in = ease((t - at) / 6), away = smooth(out * 2.2f - (3 - row) * 0.3f - rnd(col, row) * 0.3f);
            if (t < at) continue;
            float flash = clamp(1 - (t - at - 5) / 7) * (t > at + 4 ? 1 : 0), sweep = clamp(1 - Math.abs(frac(t * 0.018f) * 3 - 0.6f - y * 0.2f - z * 0.14f) * 4), lit = Math.max(flash, sweep * 0.7f);
            float tilt = (1 - in) * 2.4f;
            cell(m, -0.56f - 2.0f * (1 - in) - away * 0.8f, y + (1 - in) * 0.9f - away * away * 2, z * (1 + 0.25f * (1 - in)), -cos(tilt), 0, sin(tilt), PI / 2, 0.68f * k * (0.4f + 0.6f * in) * (1 - away), blend(FACE, WHITE, lit), blend(FACE, EDGE, 0.5f + 0.5f * lit), 1 - away, lit);
        }
        float up = ease(t / 12) * (1 - smooth(out));
        for (int side = -1; side <= 1; side += 2) { slab(m, -0.56f, 0.02f, side * 3.85f * k, 0.3f, 4.3f * k * up, 0, DEEP, EDGE, up); cell(m, -0.56f, 4.35f * k * up + 0.45f, side * 3.85f * k, 1, 0, 0, PI / 2 + t * 0.06f * side, 0.42f, PINK, EDGE, up, 0.8f); }
        frame(m, -0.6f, 0.05f, 0, 0, 1, 0, 0, 4.2f * k * ease(t / 8), 0.14f, alpha(FACE, up), false);
        if (t < 16) ripple(m, -0.6f, 0.06f, 0, 0, 1, 0, 5 * k, t / 16, PINK);
    }

    /** Deflecting Pane: seven tall mirrors circle him inside two bright hoops; a glint runs from mirror to mirror. */
    private void mirrors(MagicMesh m, float t, float dur, float r) {
        float in = ease(t / 8) * (1 - smooth((t - dur + 10) / 10)), rr = r * (0.45f + 0.55f * ease(t / 8));
        for (int i = 0; i < 7; i++) {
            float a = i * TAU / 7 + t * 0.055f, c = cos(a), s = sin(a), glint = clamp(1 - Math.abs(frac(t * 0.035f - i / 7f) - 0.5f) * 7), y = 1.25f + 0.12f * sin(t * 0.12f + i * 2);
            cell(m, c * rr, y, s * rr, c, 0, s, PI / 2, 0.95f * in, 1.45f * in, 6, blend(FACE, WHITE, glint), blend(PINK, WHITE, glint), in, 0.4f + 0.6f * glint);
            cell(m, c * rr * 1.02f, y, s * rr * 1.02f, c, 0, s, PI / 2, 0.55f * in, 0.9f * in, 6, DEEP, FACE, in, 0);
            if (glint > 0.05f) trail(m, c * rr * 0.97f - s * 0.6f, y - 1.0f, s * rr * 0.97f + c * 0.6f, c * rr * 0.97f + s * 0.6f, y + 1.0f, s * rr * 0.97f - c * 0.6f, 0.1f, alpha(WHITE, glint * in));
        }
        for (int i = 0; i < 2; i++) hoop(m, 0, i == 0 ? 0.06f : 2.9f, 0, 0, 1, 0, rr, 0.05f, 0.05f, t * 0.02f, 28, FACE, EDGE, in);
        if (t < 14) ripple(m, 0, 0.08f, 0, 0, 1, 0, r * 1.3f, t / 14, PINK);
    }

    /** Spatial Lock: stakes of barrier slam down round the ground, bars snap between them, the gates of space are struck out and a great padlock shuts above. */
    private void spatialLock(MagicMesh m, float t, float dur, float r) {
        float end = smooth((t - dur + 10) / 10), on = 1 - end;
        for (int i = 0; i < 8; i++) {
            float a = i * TAU / 8 + TAU / 16, x = cos(a) * r, z = sin(a) * r, at = i % 4 * 1.2f, fall = clamp((t - at) / 6), y = 7f * (1 - fall * fall);
            if (t < at) continue;
            slab(m, x, y, z, 0.42f, 3.6f, a, DUSK, EDGE, on); for (int q = -1; q <= 1; q += 2) { float ex = x - sin(a) * 0.4f * q, ez = z + cos(a) * 0.4f * q; m.point(ex, y, ez, 0.07f, alpha(HEX, on)); m.point(ex, y + 3.6f, ez, 0.07f, alpha(PINK, on)); m.ribbon(MOON, false, 1, 0); } cell(m, x, y + 4.1f, z, -cos(a), 0, -sin(a), PI / 2, 0.55f, DEEP, PINK, on, 0.6f);
            if (fall >= 1 && t - at - 6 < 10) ripple(m, x, 0.08f, z, 0, 1, 0, 2.2f, (t - at - 6) / 10, PINK);
            float tie = ease((t - 11 - i * 0.5f) / 5); if (tie <= 0) continue;
            float b = a + TAU * 3 / 8, x2 = cos(b) * r, z2 = sin(b) * r;
            m.point(x, 2.9f, z, 0.11f, alpha(EDGE, on)); m.point(x + (x2 - x) * tie, 2.9f, z + (z2 - z) * tie, 0.11f, alpha(EDGE, on)); m.ribbon(MOON, false, 1, 0);
            m.point(x, 2.9f, z, 0.3f, alpha(PINK, 0.6f * on)); m.point(x + (x2 - x) * tie, 2.9f, z + (z2 - z) * tie, 0.3f, alpha(PINK, 0.6f * on)); m.ribbon(SOFT, true, 1, 0);
            float n = a + TAU / 8; m.point(x, 0.12f, z, 0.1f, alpha(PINK, on)); m.point(x + (cos(n) * r - x) * tie, 0.12f, z + (sin(n) * r - z) * tie, 0.1f, alpha(PINK, on)); m.ribbon(MOON, false, 1, 0);
        }
        for (int i = 0; i < 4; i++) {          // the doors of Spatial Magic, crossed out and crushed
            float a = i * TAU / 4 + 0.35f, x = cos(a) * r * 0.62f, z = sin(a) * r * 0.62f, k = clamp((t - 6 - i * 2) / 22), s = 1.25f * ease((t - 4 - i * 2) / 5) * (1 - smooth((k - 0.6f) / 0.4f)), tx = -sin(a) * s, tz = cos(a) * s;
            if (s < 0.05f) continue;
            for (int q = 0; q <= 4; q++) { float u = q == 1 || q == 2 ? 1 : -1, v = q == 2 || q == 3 ? 1 : -1; m.point(x + tx * u, 1.6f + s * v, z + tz * u, 0.09f, alpha(0xFF8CF0FF, on)); } m.ribbon(MOON, false, 1, 0);
            cell(m, x, 1.6f, z, cos(a), 0, sin(a), PI / 4, s * 1.3f, s * 1.3f, 4, INK, INK, 0.9f * on, 0);
            float cross = ease((t - 14 - i * 2) / 3); if (cross > 0) for (int q = -1; q <= 1; q += 2) { m.point(x - tx, 1.6f - s * q, z - tz, 0.15f, alpha(HEX, on)); m.point(x - tx + 2 * tx * cross, 1.6f - s * q + 2 * s * q * cross, z - tz + 2 * tz * cross, 0.15f, alpha(HOT, on)); m.ribbon(MOON, false, 1, 0); }
        }
        float drop = ease(t / 14), shut = clamp((t - 16) / 3), ly = 4.2f + 3 * (1 - drop) - 0.3f * sin(shut * PI), size = 1.35f / 16 * (1 + 0.25f * sin(shut * PI)) * on;
        float lx = 3.2f; fig(m, LOCK, lx, ly - 1.4f, 0, size, -PI / 2 + 0.25f * sin(t * 0.1f), 0); m.halo(lx, ly, 0, 1.0f, 2.0f, alpha(FACE, 0.55f * on));
        if (shut > 0 && t < 34) { float e = (t - 16) / 18; frame(m, lx, ly, 0, 1, 0, 0, PI / 6, 1.0f + 2.6f * ease(e), 0.3f * (1 - e), alpha(HOT, 1 - e), false); ripple(m, 0, 0.1f, 0, 0, 1, 0, r, e, PINK); }
    }

    /** The ground under a voodoo realm sinks into shadow, deepest at the rim. */
    private static void gloom(MagicMesh m, float r, int argb) {
        for (int i = 0; i < 3; i++) for (int k = 0; k <= 24; k++) { float a = (k % 24) * TAU / 24, q = r * (i == 0 ? 0 : i == 1 ? 0.7f : 1f); m.node(cos(a) * q, 0.025f, sin(a) * q, 0.5f, 0.5f, alpha(argb, i == 0 ? 0.25f : i == 1 ? 0.55f : 1f)); }
        m.net(SOFT, false, 25);
    }

    /** The dome both voodoo realms share: cells that fly in spiralling and lock, from the foot to the crown. */
    private static void dome(MagicMesh m, float[] c, float t, float dur, float r, int face, int face2, int edge) {
        float out = clamp((t - dur + 16) / 16);
        for (int i = 0, n = c.length / 4; i < n; i++) {
            float x = c[i * 4], y = c[i * 4 + 1], z = c[i * 4 + 2]; if (y < 0.0f) continue;
            float away = smooth(out * 1.8f - 0.8f * (1 - y)), in = ease((t - 12 * y - 5 * rnd(i, 1)) / 7); if (in <= 0.02f || away >= 0.97f) continue;
            float tw = (1 - in) * 1.6f, q = r * (1 + 0.55f * (1 - in) + 0.25f * away), cx = x * cos(tw) - z * sin(tw), cz = x * sin(tw) + z * cos(tw), lit = clamp(1 - Math.abs(frac(t * 0.011f) * 3 - 0.8f - y) * 6) + (in < 1 ? 1 - in : 0);
            cell(m, cx * q, y * q + 0.25f, cz * q, cx, y, cz, PI / 2 + tw, c[i * 4 + 3] * r * in * (1 - away), i % 3 == 0 ? face2 : face, blend(edge, WHITE, lit), 1 - away, in < 1 ? 1 - in : 0);
        }
    }

    /** Voodoo Shangrila: the dark dome knits shut over a ritual floor; giant pins stand stuck round its rim, masks hang and watch, violet candles burn and the floor beats like a drum. */
    private void shangrila(MagicMesh m, float t, float dur, float r) {
        float on = smooth(t / 8) * (1 - smooth((t - dur + 14) / 14)), beat = 1 - frac(t / 20f); beat *= beat;
        gloom(m, r * ease(t / 10), alpha(INK, 0.75f * on));
        dome(m, BALL, t, dur, r, 0x60200636, 0x6860086A, HEX);
        frame(m, 0, 0.05f, 0, 0, 1, 0, 0, r * ease(t / 10), 0.4f, alpha(HEX, on), false);
        frame(m, 0, 0.04f, 0, 0, 1, 0, PI / 6, r * 0.72f * ease(t / 14), 0.22f, alpha(HOT, on * (0.4f + 0.6f * beat)), false);
        for (int i = 0; i < 2; i++) for (int k = 0; k <= 3; k++) { float a = i * PI / 3 + k * TAU / 3 + t * 0.008f, q = r * 0.93f * ease(t / 16); m.point(cos(a) * q, 0.09f, sin(a) * q, 0.11f, alpha(HEX, on)); if (k == 3) m.ribbon(MOON, false, 1, 0); }
        if (t > 20) ripple(m, 0, 0.12f, 0, 0, 1, 0, r, frac(t / 20f), BLOOD);
        for (int i = 0; i < 6; i++) {
            float a = i * TAU / 6 + TAU / 12, c = cos(a), s = sin(a), stab = clamp((t - 10 - i * 2) / 6), h = 6 * (1 - stab * stab);
            if (t < 10 + i * 2) continue;
            aim(m, PIN, c * r * 0.82f - c * h * 0.4f, h - 0.3f, s * r * 0.82f - s * h * 0.4f, -c * 0.35f, 1, -s * 0.35f, 2.0f / 16 * on);
            if (stab >= 1 && t < 24 + i * 2) ripple(m, c * r * 0.82f, 0.08f, s * r * 0.82f, 0, 1, 0, 2.4f, (t - 16 - i * 2) / 8, HEX);
        }
        for (int i = 0; i < 3; i++) {
            float a = i * TAU / 3 + t * 0.012f, c = cos(a), s = sin(a), in = ease((t - 18 - i * 3) / 10) * on, y = 2.3f + 0.35f * sin(t * 0.08f + i * 2) - 2 * (1 - in);
            fig(m, MASK, c * r * 0.68f, y, s * r * 0.68f, 2.1f / 16 * in, (float) Math.atan2(-c, -s), 0.1f * sin(t * 0.11f + i));
            m.halo(c * r * 0.68f, y + 2, s * r * 0.68f, 0.8f, 2.6f, alpha(BLOOD, 0.75f * in));
        }
        for (int i = 0, n = m.some(12, 6); i < n; i++) { float a = i * TAU / n, c = cos(a) * r * 0.93f, s = sin(a) * r * 0.93f; tongue(m, c, s, (0.9f + 0.3f * beat) * on * smooth((t - i) / 8), 0.3f, t, i, 0xFF8A1CA0, HOT); }
    }

    /** One block of the Kingdom's battlement. 18 faces. */
    private static void merlon(MagicMesh m, float x, float z, float w, float high, float turn, float left) {
        if (high < 0.05f) return;
        for (int i = 0; i < 2; i++) for (int k = 0; k <= 6; k++) { float a = turn + (k % 6) * TAU / 6; m.node(x + cos(a) * w, 0.02f + i * high, z + sin(a) * w, 0.5f, 0.5f, alpha(DEEP, left * (i == 0 ? 0.6f : 0.95f) * (k % 2 == 0 ? 1 : 0.7f))); } m.net(SOFT, false, 7);
        frame(m, x, high, z, 0, 1, 0, turn, w, w * 0.98f, alpha(RIM, left), false); frame(m, x, high + 0.01f, z, 0, 1, 0, turn, w, 0.14f, alpha(PINK, left), false);
    }

    /** Voodoo Kingdom: a greater dome with a battlement wall, four towers that rise out of the ground, an armoury of weapons hanging point down and the crown over all. */
    private void kingdom(MagicMesh m, float t, float dur, float r) {
        float on = smooth(t / 10) * (1 - smooth((t - dur + 16) / 16)), rise = ease((t - 4) / 22) * (1 - smooth((t - dur + 20) / 18));
        gloom(m, r * ease(t / 12), alpha(INK, 0.65f * on));
        dome(m, BIG, t, dur, r, 0x484A1C9E, 0x58200636, PINK);
        frame(m, 0, 0.05f, 0, 0, 1, 0, 0, r * ease(t / 12), 0.55f, alpha(PINK, on), false); frame(m, 0, 0.06f, 0, 0, 1, 0, PI / 6, r * 0.6f * ease(t / 16), 0.3f, alpha(HEX, on), false); frame(m, 0, 0.07f, 0, 0, 1, 0, 0, r * 0.3f * ease(t / 20), 0.2f, alpha(HOT, on), false);
        for (int i = 0, n = 20; i < n; i++) { float a = i * TAU / n + TAU / 40; merlon(m, cos(a) * r * 0.97f, sin(a) * r * 0.97f, 0.65f, (i % 2 == 0 ? 1.6f : 0.9f) * rise, a, on); }
        for (int i = 0; i < 4; i++) {
            float a = i * TAU / 4 + TAU / 8, x = cos(a) * r * 0.82f, z = sin(a) * r * 0.82f;
            TOWER.draw(m, x, -3.9f * (1 - rise) * 1.6f, z, 1.7f / 16, -a, 0, 0, 99, 0.3f, alpha(WHITE, on));
            m.halo(x, 6.2f * rise, z, 1.2f, 2.0f, alpha(HEX, 0.6f * on));
            if (t < 30) ripple(m, x, 0.1f, z, 0, 1, 0, 3, t / 30, PINK);
        }
        for (int i = 0; i < 6; i++) {
            float a = i * TAU / 6 + t * 0.014f, in = ease((t - 16 - i * 2) / 8) * on, x = cos(a) * r * 0.5f, z = sin(a) * r * 0.5f, y = 4.6f + 0.3f * sin(t * 0.1f + i * 1.7f) + 4 * (1 - in) - 0.8f * clamp(1 - Math.abs(frac(t / 20f - i / 6f) - 0.5f) * 6);
            fig(m, weapon(i % 4), x, y, z, 1.4f / 16 * in, 0, PI / 2);
            frame(m, x, y + 2.0f, z, 0, 1, 0, a, 0.75f * in, 0.09f, alpha(HEX, in), false);
        }
        float cy = 7.0f + 3 * (1 - ease((t - 10) / 20)) + 0.2f * sin(t * 0.06f);
        if (t > 10) { fig(m, CROWNFIG, 0, cy, 0, 2.6f / 16 * on, t * 0.02f, 0); m.halo(0, cy + 2, 0, 1.6f, 5, alpha(FACE, 0.55f * on));
            cell(m, 0, cy + 1.2f, 0, 0, 1, 0, t * -0.03f, 1.7f * on, DUSK, HEX, on, 0.8f);
            for (int i = 0; i < 4; i++) { float a = i * TAU / 4 + TAU / 8; m.point(0, cy, 0, 0.09f, alpha(HEX, 0.9f * on)); m.point(cos(a) * r * 0.82f, 6.4f * rise, sin(a) * r * 0.82f, 0.09f, alpha(BLOOD, on)); m.ribbon(SOFT, false, 1, 0); } }
    }

    /** Barrier Stairs: thick hexagon steps pop up one above the other in front of him, arrows of light running up them. */
    private void stairs(MagicMesh m, float t, float dur, float r) {
        for (int i = 0; i < 5; i++) {
            float at = i * 1.5f, in = ease((t - at) / 4), gone = smooth((t - dur * 0.55f - i * 2) / 6); if (t < at) continue;
            float x = (0.2f + 0.95f * i) * r, y = (0.05f + 0.58f * i) * r, pop = 1 + 0.25f * sin(clamp((t - at) / 6) * PI), flash = clamp(1 - (t - at) / 6);
            slab(m, x, y - 0.8f * (1 - in) - gone * 1.2f, 0, 1.3f * r * pop * (1 - 0.5f * gone), 0.3f * r, 0, blend(FACE, WHITE, flash), EDGE, 1 - gone);
            if (flash > 0) frame(m, x, y + 0.3f, 0, 0, 1, 0, 0, (1.4f + 1.4f * (1 - flash)) * r, 0.2f * flash, alpha(PINK, flash), false);
        }
        float fade = 1 - smooth((t - dur * 0.6f) / (dur * 0.35f));
        for (int i = 0; i < 3; i++) {
            float f = frac(t * 0.07f + i / 3f), x = (0.3f + 3.6f * f) * r, y = (0.75f + 2.2f * f) * r, a = fade * sin(f * PI);
            m.point(x - 0.35f, y - 0.2f, -1.5f, 0.11f, alpha(PINK, a)); m.point(x + 0.3f, y + 0.25f, 0, 0.14f, alpha(WHITE, a)); m.point(x - 0.35f, y - 0.2f, 1.5f, 0.11f, alpha(PINK, a)); m.ribbon(MOON, false, 1, 0);
        }
        if (t < 10) ripple(m, 0, 0.08f, 0, 0, 1, 0, 2.6f * r, t / 10, PINK);
    }

    /** Barrier Lattice: a honeycomb is laid over the ground from its middle; every half second a ring of cells heaves up from the middle to the rim and presses down. */
    private void lattice(MagicMesh m, float t, float dur, float r) {
        float cr = 0.82f, on = 1 - smooth((t - dur + 10) / 10);
        int span = (int) (r / (cr * 1.5f)) + 1;
        for (int i = -span; i <= span; i++) for (int j = -5; j <= 5; j++) {
            float x = i * cr * 1.5f, z = (j + (i & 1) * 0.5f) * cr * 1.732f, d = len(x, 0, z); if (d > r - cr * 0.4f) continue;
            float in = ease((t - d * 1.4f) / 5); if (in <= 0.03f) continue;
            float wave = clamp(1 - Math.abs(d - frac(t / 10f) * (r + 1.5f)) / 1.1f), y = 0.07f + 0.9f * wave * on;
            if (wave > 0.15f) slab(m, x, 0.04f, z, cr * 0.93f * in, y, 0, blend(FACE, WHITE, wave * 0.5f), blend(FACE, EDGE, wave), on);
            else cell(m, x, y, z, 0, 1, 0, 0, cr * 0.95f * in, DEEP, FACE, on * in, 0);
        }
        hoop(m, 0, 0.1f, 0, 0, 1, 0, r * ease(t / 8), 0.07f, 0.07f, t * 0.02f, 24, FACE, EDGE, on);
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6, x = cos(a) * r, z = sin(a) * r, h = (1.6f + 0.5f * clamp(1 - Math.abs(frac(t / 10f) - 0.85f) * 6)) * ease((t - 4 - i) / 8) * on; slab(m, x, 0.04f, z, 0.24f, h, a, FACE, EDGE, on); cell(m, x, h + 0.5f, z, x, 0, z, PI / 2, 0.36f * on * ease(t / 12), FACE, EDGE, on, 0.6f); }
        for (int i = 0, n = m.some(8, 4); i < n; i++) { float a = i * 2.4f, q = r * (0.25f + 0.65f * rnd(i, 2)), f = frac(t / 20f + rnd(i, 3)); cell(m, cos(a) * q, 0.3f + 2.2f * f, sin(a) * q, cos(a), 0, sin(a), t * 0.1f, 0.22f * on * smooth(f * 6) * (1 - f) * smooth(t / 15), FACE, EDGE, on, 0); }
    }

    // ------------------------------------------------------------------ bursts
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        float e = clamp(t / dur);
        switch (spell) {
            case 0 -> stamp(m, t, e, p);
            case 1 -> trefoil(m, t, e, p);
            case 2 -> plate(m, t, e, p);
            case 3 -> { if (dur > 60) kept(m, t, dur); else voodooPins(m, t, e, p); }
            case 4 -> shatter(m, t, e, p);
            case 6 -> rebound(m, t, e, p);
            case 7 -> bandage(m, t, dur, p);
            case 9 -> { if (p > 1.1f) ritual(m, t, e, p); else crack(m, t, e, p); }
            case 10 -> { if (p > 1.5f) royal(m, t, e, p); else seal(m, t, e, p); }
            case 11 -> reclaim(m, t, dur, p);
            default -> { return false; }
        }
        return true;
    }

    /** Barrier Strike lands: the hexagon stamps through, rings of its shape jump outward and six wedges break off. */
    private void stamp(MagicMesh m, float t, float e, float p) {
        float o = ease(e * 2.5f), fade = 1 - smooth((e - 0.45f) / 0.55f);
        float nx = m.eye(0), nz = m.eye(2), l = Math.max(1e-4f, len(nx, 0, nz)); nx /= l; nz /= l;
        cell(m, 0, 0.1f, 0, nx, 0, nz, PI / 2, 1.3f * p * (0.4f + 0.6f * o), FACE, EDGE, 1 - smooth((e - 0.3f) / 0.4f), 1f);
        ringed(m, 0, 0.1f, 0, nx, 0, nz, PI / 6 + t * 0.1f, 2.0f * p * ease(e * 1.8f), 0.45f * (1 - e), EDGE, fade);
        ringed(m, 0, 0.1f, 0, nx, 0, nz, -t * 0.08f, 2.6f * p * ease(e * 1.3f), 0.3f * (1 - e), PINK, fade);
        for (int k = 0; k < 6; k++) { float a = k * TAU / 6, h = p * (1.4f + 2.2f * ease(e * 2)); trail(m, -nz * cos(a) * p * 0.9f, 0.1f + sin(a) * p * 0.9f, nx * cos(a) * p * 0.9f, -nz * cos(a) * h, 0.1f + sin(a) * h, nx * cos(a) * h, 0.3f * p, alpha(k % 2 == 0 ? RIM : PINK, fade)); }
        for (int k = 0; k < 6; k++) {
            float a = k * TAU / 6 + PI / 6, q = p * (0.6f + 2.0f * o), x = -nz * cos(a) * q, z = nx * cos(a) * q, y = 0.1f + sin(a) * q - 1.2f * e * e;
            cell(m, x, y, z, nx + 0.5f * sin(t * 0.3f + k), 0.3f, nz, a + t * 0.25f, 0.55f * p * (1 - 0.5f * e), 0.55f * p * (1 - 0.5f * e), 3, FACE, EDGE, fade, 0);
        }
        m.light(0, 0.1f, 0, 2.0f * p, PINK, clamp(1 - e * 4)); if (e < 0.6f) ripple(m, 0, -0.9f, 0, 0, 1, 0, 2.8f * p, e / 0.6f, PINK);
    }

    /** A shard strikes: three hexagons clap together round the foe from three sides, then split apart. */
    private void trefoil(MagicMesh m, float t, float e, float p) {
        float clap = ease(e * 4), open = smooth((e - 0.5f) / 0.5f);
        for (int k = 0; k < 3; k++) {
            float a = k * TAU / 3 + 0.5f + open * 1.2f, q = p * (0.85f + 1.8f * (1 - clap) + 1.3f * open), c = cos(a), s = sin(a);
            cell(m, c * q, 0.15f + 0.5f * open * (k - 1), s * q, c, 0, s, PI / 2, 1.25f * p * (1 - 0.4f * open), FACE, EDGE, 1 - open * open, 0.3f + clamp(1 - Math.abs(e - 0.25f) * 6));
            float a2 = a + TAU / 6; trail(m, cos(a2) * p * 2.6f * ease(e * 2), 0.15f, sin(a2) * p * 2.6f * ease(e * 2), cos(a2) * p * 0.8f * ease(e * 2), 0.15f, sin(a2) * p * 0.8f * ease(e * 2), 0.14f * p, alpha(PINK, 1 - smooth(e * 1.8f - 0.4f)));
        }
        hoop(m, 0, 0.15f, 0, 0, 1, 0, 1.4f * p * clap, 0.07f * p, 0.07f * p, t * 0.2f, 6, FACE, EDGE, 1 - open);
        m.light(0, 0.15f, 0, 1.6f * p, WHITE, clamp(1 - Math.abs(e - 0.25f) * 5));
    }

    /** Barrier Step's stop: a plate flashes under his feet and hexagons stand up round its rim. */
    private void plate(MagicMesh m, float t, float e, float p) {
        float o = ease(e * 3), fade = 1 - smooth((e - 0.5f) / 0.5f);
        cell(m, 0, -0.93f, 0, 0, 1, 0, 0, 1.45f * p * o, FACE, EDGE, fade, 1 - e);
        frame(m, 0, -0.9f, 0, 0, 1, 0, PI / 6, 2.6f * p * ease(e * 1.6f), 0.3f * (1 - e), alpha(PINK, fade), false);
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6, q = 2.0f * p * ease(e * 2); cell(m, cos(a) * q, -0.65f + 0.7f * sin(clamp(e * 1.3f) * PI), sin(a) * q, cos(a), 0, sin(a), PI / 2, 0.4f * p, FACE, EDGE, fade, 0); }
    }

    /** What is left of the regalia stays with him: a short sword and an axe of barrier circle his waist. */
    private void kept(MagicMesh m, float t, float dur) {
        float on = smooth(t / 8) * (1 - smooth((t - dur + 12) / 12));
        for (int k = 0; k < 2; k++) {
            float a = t * 0.12f + k * PI, x = cos(a) * 1.15f, z = sin(a) * 1.15f;
            fig(m, k == 0 ? SWORD : AXE, x, -0.35f, z, 0.6f / 16 * on, 0, PI / 2);
            for (int i = 0; i <= 6; i++) { float b = a - (6 - i) * 0.13f; m.point(cos(b) * 1.15f, -0.35f, sin(b) * 1.15f, 0.015f * i, alpha(HEX, on * i / 6f)); } m.ribbon(SOFT, false, 1, 0);
            cell(m, -z * 0.9f, -0.1f, x * 0.9f, -z, 0, x, t * 0.15f, 0.2f * on, DUSK, HEX, on, 0.5f);
        }
    }

    /** A regalia hit: a dark hexagon shuts on the foe and voodoo pins stab into it from every side. */
    private void voodooPins(MagicMesh m, float t, float e, float p) {
        float o = ease(e * 3), fade = 1 - smooth((e - 0.7f) / 0.3f);
        float nx = m.eye(0), nz = m.eye(2), l = Math.max(1e-4f, len(nx, 0, nz)); nx /= l; nz /= l;
        cell(m, -nx * 0.5f, 0.2f, -nz * 0.5f, nx, 0, nz, PI / 2 + e, 1.7f * p * o, DUSK, HEX, fade, 0.7f);
        for (int i = 0; i < 8; i++) {
            float a = i * TAU / 7 + 0.3f, deep = i % 3 - 1, dx = -nz * cos(a) + nx * 0.8f * deep, dz = nx * cos(a) + nz * 0.8f * deep, dy = sin(a) * 0.7f + 0.35f + 0.25f * rnd(i, 3), k = len(dx, dy, dz); dx /= k; dy /= k; dz /= k;
            float stab = ease(t / 4 - i * 0.12f), q = p * (0.15f + 0.35f * rnd(i, 8) + 2.2f * (1 - stab) + 0.04f * sin(t * 2 + i) * (1 - e));
            aim(m, PIN, dx * q, 0.2f + dy * q, dz * q, dx, dy, dz, (0.7f + 0.4f * rnd(i, 5)) * p / 16 * fade * clamp(t - i * 0.4f));
        }
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6 - 0.2f, q = p * (0.6f + 2.0f * ease(e * 2)); trail(m, -nz * cos(a) * 0.3f, 0.2f + sin(a) * 0.3f, nx * cos(a) * 0.3f, -nz * cos(a) * q, 0.2f + sin(a) * q, nx * cos(a) * q, 0.12f * p, alpha(HEX, clamp(1 - e * 2.2f))); }
        m.light(0, 0.2f, 0, 1.6f * p, HEX, clamp(1 - e * 3));
    }

    /** The cannon's end: a whole shell of cells blows apart, as it breaks every barrier there. */
    private void shatter(MagicMesh m, float t, float e, float p) {
        float o = ease(e * 2), fade = 1 - smooth((e - 0.4f) / 0.6f);
        for (int i = 0, n = BIG.length / 4; i < n; i++) {
            float x = BIG[i * 4], y = BIG[i * 4 + 1], z = BIG[i * 4 + 2]; if (y < -0.5f) continue;
            float q = p * (0.5f + 2.2f * o * (0.8f + 0.4f * rnd(i, 2))), spin = t * 0.25f * (rnd(i, 3) - 0.5f) * 3;
            cell(m, x * q, y * q - 1.4f * e * e, z * q, x + sin(spin), y, z + cos(spin) - 1, spin, BIG[i * 4 + 3] * p * 1.3f * (1 - 0.5f * e), BIG[i * 4 + 3] * p * 1.3f * (1 - 0.5f * e), i % 3 == 0 ? 3 : 6, FACE, EDGE, fade, 0);
        }
        m.light(0, 0, 0, 2.6f * p, PINK, clamp(1 - e * 3));
        if (e < 0.5f) frame(m, 0, 0.2f, 0, m.eye(0), 0, m.eye(2), PI / 2, 3.0f * p * ease(e * 2), 0.7f * (1 - e * 2), alpha(EDGE, 1 - e * 2), false);
        frame(m, 0, -0.9f, 0, 0, 1, 0, 0, 3.0f * p * ease(e * 1.5f), 0.5f * (1 - e), alpha(EDGE, fade), false); if (e < 0.6f) ripple(m, 0, 0, 0, 1, 0, 0, 3.2f * p, e / 0.6f, PINK);
    }

    /** A thrown thing meets Deflecting Pane: one mirror flashes in its way and light is flung back off it. */
    private void rebound(MagicMesh m, float t, float e, float p) {
        float o = ease(e * 4), fade = 1 - smooth((e - 0.4f) / 0.6f);
        float nx = m.eye(0), ny = m.eye(1), nz = m.eye(2);
        cell(m, 0, 0, 0, nx, 0, nz, PI / 2, 1.2f * p * o, 1.6f * p * o, 6, blend(FACE, WHITE, 1 - e), EDGE, fade, 1 - e);
        frame(m, 0, 0, 0, nx, 0, nz, PI / 2, 2.0f * p * ease(e), 0.3f * (1 - e), alpha(HOT, fade), false);
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + 0.4f, q = p * (0.8f + 2.2f * o); trail(m, cos(a) * 0.4f * p, sin(a) * 0.4f * p, cos(a) * sin(i) * 0.4f * p, cos(a) * q, sin(a) * q, cos(a) * sin(i) * q, 0.14f * p, alpha(i % 2 == 0 ? WHITE : PINK, fade)); }
    }

    /** Barrier Armour: bands of barrier wind up round his body like a bandage, plates clamp over them, and a thin coat runs out to friends over the ground. */
    private void bandage(MagicMesh m, float t, float dur, float p) {
        float on = 1 - smooth((t - dur + 8) / 8), wind = ease(t / (dur * 0.55f));
        for (int k = 0; k < 2; k++) {
            for (int i = 0; i <= 40; i++) { float f = i / 40f * wind, a = f * TAU * 2.6f + k * PI + t * 0.04f, q = 0.64f + 0.05f * k + 0.5f * clamp((i / 40f - 0.85f) * 6) * (1 - wind); m.point(cos(a) * q, -0.95f + 1.2f * f + 0.1f * k, sin(a) * q, 0.095f, alpha(k == 0 ? FACE : PINK, on)); }
            m.blade(MOON, false, 1, 0, 0, 1, 0);
            for (int i = 0; i <= 40; i++) { float f = i / 40f * wind, a = f * TAU * 2.6f + k * PI + t * 0.04f, q = 0.66f + 0.05f * k; m.point(cos(a) * q, -0.86f + 1.2f * f + 0.1f * k, sin(a) * q, 0.018f, alpha(EDGE, on)); }
            m.blade(MOON, false, 1, 0, 0, 1, 0);
        }
        for (int i = 0; i < 6; i++) {
            float at = dur * 0.3f + i * 1.6f, in = ease((t - at) / 5); if (t < at) continue;
            float a = i * TAU / 3 + PI / 6, q = 0.72f + 1.6f * (1 - in), y = i < 3 ? 0.12f : -0.55f, flash = clamp(1 - (t - at - 4) / 6);
            cell(m, cos(a) * q, y, sin(a) * q, cos(a), 0, sin(a), PI / 2, 0.36f, blend(FACE, WHITE, flash), EDGE, on, flash);
        }
        for (int i = 0; i < 6; i++) {
            float a = i * TAU / 6 + t * 0.035f, up = ease((t - 2 - i) / 7), q = 2.2f - 0.9f * smooth((t - dur * 0.55f) / (dur * 0.4f)), h = 0.85f * up;
            if (up <= 0) continue;
            float c = cos(a), sn = sin(a);
            h *= 0.82f;
            cell(m, c * q, -0.98f + h, sn * q, c, 0, sn, PI / 2, 0.6f, h, 6, FACE, EDGE, on, 0.6f);
            frame(m, c * q * 0.99f, -0.93f, sn * q * 0.99f, 0, 1, 0, a, 0.55f, 0.12f, alpha(PINK, on), false);
        }
        float k = clamp((t - 4) / (dur * 0.6f));
        if (t > 4 && k < 1) { float q = 6 * ease(k); ripple(m, 0, -0.93f, 0, 0, 1, 0, 6, k, PINK); for (int i = 0; i < 6; i++) { float a = i * TAU / 6; cell(m, cos(a) * q, -0.93f, sin(a) * q, 0, 1, 0, 0, 0.55f, FACE, EDGE, 1 - k, 0); } }
        float top = clamp((t - dur * 0.5f) / (dur * 0.3f)); if (top > 0 && top < 1) { frame(m, 0, -0.9f + 1.2f * top, 0, 0, 1, 0, 0, 1.3f + 0.4f * top, 0.16f, alpha(HOT, 1 - top), false); }
    }

    /** Shangrila is raised: the hexagram burns out across the floor. */
    private void ritual(MagicMesh m, float t, float e, float p) {
        float o = ease(e * 2), fade = 1 - e;
        for (int i = 0; i < 2; i++) for (int k = 0; k <= 3; k++) { float a = i * PI / 3 + k * TAU / 3 - e, q = 2.6f * p * o; m.point(cos(a) * q, -0.88f, sin(a) * q, 0.16f * fade + 0.02f, alpha(HOT, fade)); if (k == 3) m.ribbon(MOON, false, 1, 0); }
        frame(m, 0, -0.9f, 0, 0, 1, 0, 0, 3.0f * p * o, 0.5f * fade, alpha(HEX, fade), false);
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6, q = 2.6f * p * o; trail(m, cos(a) * q, -0.9f, sin(a) * q, cos(a) * q, -0.9f + 2.6f * sin(clamp(e * 1.4f) * PI), sin(a) * q, 0.3f, alpha(HEX, fade)); }
        ripple(m, 0, -0.85f, 0, 0, 1, 0, 3.6f * p, e, BLOOD);
    }

    /** A shot breaks on the dark shell: a hexagon of it rings and splinters. */
    private void crack(MagicMesh m, float t, float e, float p) {
        float o = ease(e * 3), fade = 1 - smooth((e - 0.4f) / 0.6f), nx = m.eye(0), nz = m.eye(2);
        cell(m, 0, 0, 0, nx, 0, nz, PI / 2, 1.5f * o, DUSK, HEX, fade, 1 - e);
        for (int k = 0; k < 6; k++) { float a = k * TAU / 6, x1 = cos(a) * 2.0f * o, y1 = sin(a) * 2.0f * o; trail(m, 0, 0, 0, x1, y1, x1 * 0.2f, 0.09f, alpha(HOT, fade)); cell(m, x1, y1 - e * e, x1 * 0.2f, nx, 0.4f, nz, a + t * 0.3f, 0.32f * fade, 0.32f * fade, 3, BLOOD, HEX, fade, 0); }
    }

    /** The Kingdom is founded: a ring of battlement blocks jumps out from his feet. */
    private void royal(MagicMesh m, float t, float e, float p) {
        float o = ease(e * 1.8f), fade = 1 - smooth((e - 0.5f) / 0.5f);
        for (int i = 0; i < 12; i++) { float a = i * TAU / 12; slab(m, cos(a) * 1.7f * p * o, -1.0f, sin(a) * 1.7f * p * o, 0.45f, (i % 2 == 0 ? 2.0f : 1.1f) * sin(clamp(e * 1.2f) * PI) + 0.05f, a, DEEP, PINK, fade); }
        frame(m, 0, -0.9f, 0, 0, 1, 0, PI / 6, 2.4f * p * o, 0.5f * (1 - e), alpha(HOT, fade), false); ripple(m, 0, -0.85f, 0, 0, 1, 0, 3 * p, e, PINK);
    }

    /** A weapon of the Kingdom strikes home: a seal is stamped under the foe and four barrier fangs jut up round it. */
    private void seal(MagicMesh m, float t, float e, float p) {
        float o = ease(e * 4), fade = 1 - smooth((e - 0.55f) / 0.45f);
        cell(m, 0, -0.92f, 0, 0, 1, 0, t * 0.05f, 1.8f * o, DUSK, HEX, fade, 1 - e);
        frame(m, 0, -0.9f, 0, 0, 1, 0, PI / 6, 2.3f * ease(e * 2), 0.3f * (1 - e), alpha(HOT, fade), false);
        for (int i = 0; i < 4; i++) { float a = i * TAU / 4 + TAU / 8, c = cos(a) * 1.35f, s = sin(a) * 1.35f, h = 2.3f * ease(e * 3.5f) * fade; m.shard(c, -0.95f, s, -c * 0.3f, h, -s * 0.3f, 0.26f, a, alpha(FACE, fade)); trail(m, c, -0.95f, s, c * 0.7f, -0.95f + h, s * 0.7f, 0.05f, alpha(EDGE, fade)); }
        m.light(0, -0.3f, 0, 1.6f, HEX, clamp(1 - e * 3));
    }

    /** Barrier Reclaim: every barrier of the day comes flying home and sinks into him, the harm is thrown out, and he flares. */
    private void reclaim(MagicMesh m, float t, float dur, float p) {
        float home = dur * 0.6f;
        for (int i = 0, n = m.some(24, 12); i < n; i++) {
            float a = i * 2.4f, el = -0.15f + 0.85f * rnd(i, 4), at = rnd(i, 5) * home * 0.35f, u = clamp((t - at) / (home * 0.65f)); if (u >= 1) continue;
            float q = p * (3.3f + 1.0f * rnd(i, 6)) * (1 - u * u), c = cos(a + u * 1.6f) * cos(el), s = sin(a + u * 1.6f) * cos(el), y = sin(el), x = c * q, z = s * q, yy = -0.3f + y * q;
            float size = (0.24f + 0.2f * rnd(i, 7)) * (0.35f + 0.65f * (1 - u * u)) * smooth(u * 8 + 0.2f);
            trail(m, c * (q + 1.4f * u + 0.3f), -0.3f + y * (q + 1.4f * u + 0.3f), s * (q + 1.4f * u + 0.3f), x, yy, z, 0.2f, alpha(i % 2 == 0 ? PINK : RIM, smooth(u * 4)));
            cell(m, x, yy, z, c, y, s, t * 0.2f + i, size, FACE, EDGE, 1, u * 0.6f);
        }
        float k = clamp((t - home * 0.85f) / (dur - home * 0.85f));
        if (t < home) for (int i = 0; i < 7; i++) { float a = i * 0.9f + 0.4f, f = frac(t / home * 1.4f + rnd(i, 9)), q = 0.5f + 2.6f * f, c = cos(a), s = sin(a); trail(m, c * (q - 0.9f * f), -0.7f - 0.2f * f, s * (q - 0.9f * f), c * q, -0.5f - 0.3f * f + 0.3f * sin(f * 9), s * q, 0.2f * (1 - f), alpha(INK, 1 - f * f)); }
        if (k <= 0 || k >= 1) return;
        float fade = 1 - smooth((k - 0.4f) / 0.6f);
        frame(m, 0, -0.95f, 0, 0, 1, 0, 0, 3.0f * p * ease(k), 0.6f * (1 - k), alpha(EDGE, fade), false); ripple(m, 0, -0.9f, 0, 0, 1, 0, 3.4f * p, k, PINK);
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + t * 0.08f, x = cos(a) * 0.95f, z = sin(a) * 0.95f; trail(m, x, -1.0f, z, x, -1.0f + 4.4f * ease(k * 1.6f), z, 0.42f, alpha(i % 2 == 0 ? PINK : WHITE, fade)); }
        for (int i = 0; i < 2; i++) frame(m, 0, -0.8f + 2.8f * frac(k * 1.2f + i * 0.5f), 0, 0, 1, 0, t * 0.1f, 1.25f, 0.16f, alpha(PINK, fade), false);
        float nx = m.eye(0), nz = m.eye(2); frame(m, 0, 0, 0, nx, 0, nz, PI / 2, 1.0f + 2.6f * ease(k), 0.4f * (1 - k), alpha(EDGE, fade), false); frame(m, 0, 0, 0, nx, 0, nz, PI / 6, 0.8f + 1.8f * ease(k), 0.25f * (1 - k), alpha(PINK, fade), false);
    }
}
