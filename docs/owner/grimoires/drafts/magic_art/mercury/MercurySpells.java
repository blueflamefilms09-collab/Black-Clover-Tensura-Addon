package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Mercury Magic: wet mirror silver that pours, hangs, hardens and flows apart again. One drawing for every page of the book. */
final class MercurySpells extends MagicArt {
    private static final String[] PAGES = {"silver_blade", "mercury_shield", "mercury_rain", "silver_eagle", "silver_bullet", "silver_spear", "silver_shining_regal_spear", "silver_star_of_execution",
        "quicksilver_pool", "silver_needles", "mercury_whip", "silver_skate", "silver_dome", "silver_shackles", "silver_wave", "toxic_quicksilver", "liquid_metal_tide", "mercury_vortex", "silver_wing_barrage"};
    private static final int KIT = NAMES.length - 1;
    private static final PaintFigure BLADE = new PaintFigure("mercury_blade", KIT), SPEAR = new PaintFigure("mercury_spear", KIT), QUILL = new PaintFigure("mercury_quill", KIT),
        EAGLE = new PaintFigure("mercury_eagle", KIT), WINGS = new PaintFigure("mercury_wings", KIT), PLATE = new PaintFigure("mercury_plate", KIT), CUFF = new PaintFigure("mercury_cuff", KIT);
    private static final int GLINT = 0xFFFFFFFF, COOL = 0xFFB8C8E4, DEEP = 0xFF1C2334, PALE = 0xFFE8F0FF, VENOM = 0xFF8CF25A, BRUISE = 0xFF6B2A8C, WHITE = 0xFFFFFFFF;

    @Override String[] pages() { return PAGES; }

    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float L, float p) {
        switch (spell) {
            case 0 -> blades(m, t, dur, L);
            case 1 -> returnSpear(m, t, dur, L);
            case 2 -> rainNeedle(m, t, dur, L);
            case 3 -> eagle(m, t, dur, L);
            case 4 -> bullets(m, t, dur, L);
            case 5 -> spearShot(m, t, dur, L);
            case 6 -> regal(m, t, dur, L);
            case 7 -> cageSpear(m, t, dur, L);
            case 9 -> needles(m, t, dur, L);
            case 10 -> whip(m, t, dur, L);
            case 11 -> skate(m, t, dur, L);
            case 13 -> shackles(m, t, dur, L);
            case 14 -> wave(m, t, dur, L);
            case 15 -> venomDrop(m, t, dur, L);
            case 16 -> tide(m, t, dur, L);
            case 18 -> barrage(m, t, dur, L);
            default -> { return false; }
        }
        return true;
    }

    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        switch (spell) {
            case 1 -> guardian(m, t, dur, r);
            case 2 -> rainCloud(m, t, dur, r);
            case 7 -> starCage(m, t, dur, r);
            case 8 -> quickPool(m, t, dur, r);
            case 12 -> dome(m, t, dur, r);
            case 17 -> vortex(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }

    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        float e = clamp(t / dur);
        switch (spell) {
            case 0 -> slashHit(m, t, e, p);
            case 1 -> { if (p >= 0.9f) coatPour(m, t, e, p); else sinkIn(m, t, e, p); }
            case 2 -> rainHit(m, t, e, p * 1.45f);
            case 3 -> featherStorm(m, t, e, p);
            case 4 -> pelletSplat(m, t, e, p * 1.7f);
            case 5 -> urchin(m, t, e, p * 1.2f);
            case 9 -> pinCushion(m, t, e, p * 1.3f);
            case 6 -> { if (p >= 2) charging(m, t, dur); else cutFlash(m, t, e, p); }
            case 7 -> { if (p >= 1) gathering(m, t, e, p); else sinkIn(m, t, e, p); }
            case 15 -> lodged(m, t, e, p * 1.3f);
            case 18 -> wingClap(m, t, e, p * 1.3f);
            default -> { return false; }
        }
        return true;
    }

    // ================================================================== shared mercury
    /** Liquid mirror: hard bands of white sky and near-black horizon, a sun spot and a dark edge, so it never reads as grey paint. */
    private static int silver(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float left) {
        float l = Math.max(1e-5f, len(nx, ny, nz)); nx /= l; ny /= l; nz /= l;
        float vx = m.eye(0) - x, vy = m.eye(1) - y, vz = m.eye(2) - z; l = Math.max(1e-5f, len(vx, vy, vz)); vx /= l; vy /= l; vz /= l;
        float nv = nx * vx + ny * vy + nz * vz, rx = 2 * nv * nx - vx, ry = 2 * nv * ny - vy, rz = 2 * nv * nz - vz, v = ry + 0.16f * sin(rx * 4.3f + rz * 3.1f);
        int c = v > 0.84f ? 0xFF9DB1D8 : v > 0.55f ? 0xFFF4F8FF : v > 0.36f ? 0xFF7F8FB2 : v > 0.14f ? 0xFFFFFFFF : v > -0.08f ? 0xFFAEBBD6 : v > -0.3f ? 0xFF131829 : v > -0.52f ? 0xFF404B6A : v > -0.76f ? 0xFFC9D0E0 : 0xFF6A738A;
        if (rx * 0.55f + ry * 0.62f + rz * 0.56f > 0.88f) c = 0xFFFFFFFF;
        else if (nv < 0.24f && nv > -0.24f) c = 0xFF1B2236;
        return alpha(c, left);
    }

    /** The liquid body through the first n points of X, Y, Z with the half widths W, in flat facets so the bands stay sharp. */
    private static void metal(MagicMesh m, int n, int sides, float left) {
        float px = 0.31f, py = 0.2f, pz = 0.93f, ax = 0, ay = 0, az = 0, bx = 0, by = 0, bz = 0;
        sides = m.some(sides, 5);
        for (int i = 0; i < n; i++) {
            int a = Math.max(0, i - 1), b = Math.min(n - 1, i + 1);
            float dx = X[b] - X[a], dy = Y[b] - Y[a], dz = Z[b] - Z[a], l = Math.max(1e-5f, len(dx, dy, dz)); dx /= l; dy /= l; dz /= l;
            float k = px * dx + py * dy + pz * dz; px -= k * dx; py -= k * dy; pz -= k * dz; l = Math.max(1e-5f, len(px, py, pz)); px /= l; py /= l; pz /= l;
            float qx = dy * pz - dz * py, qy = dz * px - dx * pz, qz = dx * py - dy * px;
            if (i > 0) for (int s = 0; s < sides; s++) {
                float g0 = TAU * s / sides, g1 = TAU * (s + 1) / sides, c0 = cos(g0), e0 = sin(g0), c1 = cos(g1), e1 = sin(g1), cm = cos((g0 + g1) / 2), em = sin((g0 + g1) / 2);
                float nx = (ax + px) * cm + (bx + qx) * em, ny = (ay + py) * cm + (by + qy) * em, nz = (az + pz) * cm + (bz + qz) * em, x = (X[i] + X[i - 1]) / 2, y = (Y[i] + Y[i - 1]) / 2, z = (Z[i] + Z[i - 1]) / 2, w = (W[i] + W[i - 1]) / 2;
                int c = silver(m, x + nx / 2 * w, y + ny / 2 * w, z + nz / 2 * w, nx, ny, nz, left), hi = blend(c, alpha(WHITE, left), 0.16f);
                float u = W[i - 1], v = W[i];
                m.node(X[i - 1] + (ax * c0 + bx * e0) * u, Y[i - 1] + (ay * c0 + by * e0) * u, Z[i - 1] + (az * c0 + bz * e0) * u, 0.4f, 0.4f, c);
                m.node(X[i - 1] + (ax * c1 + bx * e1) * u, Y[i - 1] + (ay * c1 + by * e1) * u, Z[i - 1] + (az * c1 + bz * e1) * u, 0.4f, 0.4f, hi);
                m.node(X[i] + (px * c0 + qx * e0) * v, Y[i] + (py * c0 + qy * e0) * v, Z[i] + (pz * c0 + qz * e0) * v, 0.4f, 0.4f, c);
                m.node(X[i] + (px * c1 + qx * e1) * v, Y[i] + (py * c1 + qy * e1) * v, Z[i] + (pz * c1 + qz * e1) * v, 0.4f, 0.4f, c);
                m.net(MOON, false, 2);
            }
            ax = px; ay = py; az = pz; bx = qx; by = qy; bz = qz;
        }
    }

    /** A drop of it that flies along vx, vy, vz: round in front, drawn out behind. */
    private static void drop(MagicMesh m, float x, float y, float z, float vx, float vy, float vz, float r, float left) {
        if (r < 0.012f) return;
        float l = Math.max(1e-4f, len(vx, vy, vz)), tail = r * (1 + Math.min(2.2f, l * 5)); vx /= l; vy /= l; vz /= l;
        int k0 = m.some(100, 0) < 30 ? 5 : 6;
        for (int i = 0; i < k0; i++) { float g = PI * i / (k0 - 1), c = -cos(g), k = c < 0 ? tail : r; X[i] = x + vx * c * k; Y[i] = y + vy * c * k; Z[i] = z + vz * c * k; W[i] = Math.max(0.001f, r * sin(g)); }
        metal(m, k0, k0 == 5 ? 5 : 8, left);
        if (k0 > 5) m.sprite(SPARK, true, x + 0.25f * r, y + 0.75f * r, z + 0.25f * r, r * 1.1f, 0, alpha(WHITE, 0.8f * left));
    }

    /** A figure whose long axis (its +y) points along d, turned by roll about that axis. */
    private static void aim(MagicMesh m, PaintFigure f, float x, float y, float z, float dx, float dy, float dz, float size, float roll) {
        if (size < 0.004f) return;
        float l = Math.max(1e-4f, len(dx, dy, dz));
        PaintFigure.rest(); PaintFigure.bend(0, 0, roll, 0);
        f.draw(m, x, y, z, size, (float) Math.atan2(dx, dz), (float) Math.acos(Math.max(-1, Math.min(1, dy / l))), -99, 99, 0.1f, WHITE);
    }

    /** A closed ring of liquid in the plane across n: it beads and wobbles. */
    private static void ring(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float r, float thick, float wob, float t, int n, int sides) {
        if (r < 0.05f || thick < 0.008f) return;
        axes(nx, ny, nz); float ax = F[3], ay = F[4], az = F[5], bx = F[6], by = F[7], bz = F[8];
        n = Math.min(38, m.some(n, 10));
        for (int i = 0; i <= n; i++) {
            float a = TAU * i / n, k = r * (1 + wob * sin(a * 5 + t * 0.6f)), c = cos(a) * k, s = sin(a) * k;
            X[i] = x + ax * c + bx * s; Y[i] = y + ay * c + by * s; Z[i] = z + az * c + bz * s; W[i] = thick * (1 + 0.45f * sin(a * 7 - t * 0.9f));
        }
        metal(m, n + 1, sides, 1);
    }

    /** A thick flat puddle with a raised lip and ripples that run outward; spin turns its ripples into a swirl. */
    private static void pool(MagicMesh m, float cx, float y, float cz, float R, float thick, float t, int rows, int cols) {
        if (R < 0.1f) return;
        rows = m.some(rows, 4); cols = m.some(cols, 18);
        for (int i = 0; i <= rows; i++) for (int k = 0; k <= cols; k++) {
            float f = i / (float) rows, a = TAU * (k % cols) / cols, edge = 1 + 0.07f * sin(a * 5 + t * 0.07f) + 0.05f * sin(a * 8 - t * 0.11f), q = R * f * edge, w = i * 1.35f - t * 0.42f;
            float lip = f > 0.84f ? (float) Math.sqrt(Math.max(0, 1 - sq((f - 0.92f) / 0.08f))) : 0, h = 0.03f + thick * (0.35f * (1 - f) + lip + 0.28f * sin(w) * (1 - f * 0.6f)), x = cx + cos(a) * q, z = cz + sin(a) * q;
            float s = 0.3f * cos(w) + 0.1f * sin(a * 3 + f * 5 - t * 0.12f) + (f > 0.92f ? -0.9f : f > 0.84f ? 0.7f : 0.25f);
            m.node(x, y + Math.max(0.02f, h), z, 0.4f, 0.4f, blend(silver(m, x, y + h, z, -cos(a) * s, 1, -sin(a) * s, 1), 0xFF8E9AB6, f > 0.84f ? 0.15f : 0.5f));
        }
        m.net(MOON, false, cols + 1);
    }
    private static float sq(float x) { return x * x; }

    /** A swelling wet body: an ellipsoid whose skin heaves. Only the side you can see is built. */
    private static void blob(MagicMesh m, float x, float y, float z, float rx, float ry, float rz, int rows, int cols, float wob, float t) {
        if (rx < 0.04f || ry < 0.02f) return;
        rows = m.some(rows, 4); cols = m.some(cols, 8);
        for (int i = 0; i < rows; i++) for (int k = 0; k < cols; k++) {
            float am = PI * (i + 0.5f) / rows, bm = TAU * (k + 0.5f) / cols, mx = sin(am) * cos(bm), my = -cos(am), mz = sin(am) * sin(bm);
            if (mx / rx * (m.eye(0) - x - rx * mx) + my / ry * (m.eye(1) - y - ry * my) + mz / rz * (m.eye(2) - z - rz * mz) < -0.15f / Math.max(rx, ry)) continue;
            for (int c = 0; c < 4; c++) {
                float a = PI * (i + c / 2) / rows, b = TAU * ((k + c % 2) % cols) / cols, sa = sin(a), nx = sa * cos(b), ny = -cos(a), nz = sa * sin(b);
                float h = 1 + wob * sa * (sin(b * 3 + a * 2 + t * 0.6f) + sin(a * 5 - t * 0.8f + b)), px = x + nx * rx * h, py = y + ny * ry * h, pz = z + nz * rz * h, s = 2.2f * wob * cos(a * 5 - t * 0.8f + b);
                m.node(px, py, pz, 0.4f, 0.4f, silver(m, px, py, pz, nx / rx + s / rx * sa, ny / ry, nz / rz, 1));
            }
            m.net(MOON, false, 2);
        }
    }

    /** Drops thrown out from a point, up first and then down. */
    private static void splash(MagicMesh m, float x, float y, float z, float reach, float up, float e, int many, float size, int salt) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, n = m.some(many, many / 3 + 1); i < n; i++) {
            float a = i * 2.39996f + salt, o = reach * (0.45f + 0.75f * rnd(i, salt)) * ease(e), v = up * (0.5f + rnd(i, salt + 1)), h = v * (2.4f * e - 2.6f * e * e), ha = v * (2.4f - 5.2f * e);
            float out = reach * 0.8f * (1 - e);
            drop(m, x + cos(a) * o, y + h, z + sin(a) * o, cos(a) * out * 0.2f, ha * 0.25f, sin(a) * out * 0.2f, size * (0.6f + 0.8f * rnd(i, salt + 2)) * (1 - 0.6f * e), 1);
        }
    }

    /** What stays behind where something left: a few beads falling and stretching, so the place stays wet. */
    private static void drip(MagicMesh m, float x, float y, float z, float age, int salt, float size) {
        float a = age / 11f;
        if (a <= 0 || a >= 1) return;
        for (int i = 0; i < 2; i++) drop(m, x + (rnd(i, salt) - 0.5f) * 0.6f, y - (1.2f + rnd(i, salt + 1)) * a * a - 0.15f * i, z + (rnd(i, salt + 2) - 0.5f) * 0.6f, 0, -0.3f - 0.3f * a, 0, size * (1 - a * a), 1);
    }

    /** A torn crown of silver standing on the ground at y. */
    private static void crown(MagicMesh m, float x, float y, float z, float R, float H, float e, int teeth, int salt) {
        float up = sin(PI * clamp(e * 1.05f + 0.03f)), open = 0.3f + 0.7f * ease(e * 1.4f), left = 1 - smooth((e - 0.72f) / 0.28f);
        if (up < 0.05f || left < 0.03f) return;
        int cols = m.some(teeth * 5, teeth * 3), rows = 4;
        for (int i = 0; i <= rows; i++) for (int k = 0; k <= cols; k++) {
            float f = i / (float) rows, a = TAU * (k % cols) / cols, tooth = 0.5f + 0.5f * cos(a * teeth + salt), h = H * up * f * (0.45f + 0.75f * tooth * tooth * tooth), q = R * open * (0.5f + 0.5f * f * f + 0.12f * f * tooth);
            float px = x + cos(a) * q, pz = z + sin(a) * q, bend = 0.8f * f + 0.6f * sin(a * teeth + salt) * f;
            m.node(px, y + h, pz, 0.4f, 0.4f, silver(m, px, y + h, pz, cos(a) - sin(a) * bend * 0.6f, 0.3f - 0.75f * f, sin(a) + cos(a) * bend * 0.6f, left));
        }
        m.net(MOON, false, cols + 1);
    }

    /** One flat mirror feather from its root along d, half width along w. */
    private static void feather(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float wx, float wy, float wz, float left) {
        float nx = dy * wz - dz * wy, ny = dz * wx - dx * wz, nz = dx * wy - dy * wx;
        if (nx * (m.eye(0) - x) + ny * (m.eye(1) - y) + nz * (m.eye(2) - z) < 0) { nx = -nx; ny = -ny; nz = -nz; }
        for (int i = 0; i < 4; i++) {
            float f = i == 0 ? 0 : i == 1 ? 0.3f : i == 2 ? 0.75f : 1, k = i == 0 ? 0.15f : i == 1 ? 0.85f : i == 2 ? 1 : 0.02f;
            for (int s = -1; s <= 1; s++) {
                float px = x + dx * f + wx * k * s, py = y + dy * f + wy * k * s, pz = z + dz * f + wz * k * s;
                m.node(px, py, pz, 0.4f, 0.4f, s == 0 ? silver(m, px, py, pz, nx, ny + 0.6f * len(nx, ny, nz), nz, left) : silver(m, px, py, pz, nx * 0.6f + wx * s, ny * 0.6f + wy * s - len(wx, wy, wz) * 0.2f, nz * 0.6f + wz * s, left));
            }
        }
        m.net(MOON, false, 3);
    }

    /** A faceted bead of condensed mercury: eight by four flat mirrors, each catching its own light. */
    private static void bead(MagicMesh m, float x, float y, float z, float r, float turn) {
        if (r < 0.02f) return;
        for (int i = 0; i < 4; i++) for (int k = 0; k < 7; k++) {
            float a0 = PI * i / 4, a1 = PI * (i + 1) / 4, b0 = turn + TAU * k / 7, b1 = turn + TAU * (k + 1) / 7, am = (a0 + a1) / 2, bm = (b0 + b1) / 2;
            float nx = sin(am) * cos(bm), ny = -cos(am), nz = sin(am) * sin(bm);
            if (nx * (m.eye(0) - x - nx * r) + ny * (m.eye(1) - y - ny * r) + nz * (m.eye(2) - z - nz * r) < 0) continue;
            int c = silver(m, x, y, z, nx, ny, nz, 1);
            m.node(x + sin(a0) * cos(b0) * r, y - cos(a0) * r, z + sin(a0) * sin(b0) * r, 0.4f, 0.4f, c); m.node(x + sin(a0) * cos(b1) * r, y - cos(a0) * r, z + sin(a0) * sin(b1) * r, 0.4f, 0.4f, blend(c, WHITE, 0.18f));
            m.node(x + sin(a1) * cos(b0) * r, y - cos(a1) * r, z + sin(a1) * sin(b0) * r, 0.4f, 0.4f, blend(c, DEEP, 0.2f)); m.node(x + sin(a1) * cos(b1) * r, y - cos(a1) * r, z + sin(a1) * sin(b1) * r, 0.4f, 0.4f, c);
            m.net(MOON, false, 2);
        }
    }

    /** A flash: a tight light and a glint cross. */
    private static void flash(MagicMesh m, float x, float y, float z, float r, float k) {
        if (k <= 0.02f) return;
        m.light(x, y, z, r, COOL, k);
        m.sprite(SPARK, true, x, y, z, r * 1.1f * k, 0.4f, alpha(WHITE, k));
    }

    // ================================================================== Silver Blade: three swords pour out, hang, fly one after another
    private void blades(MagicMesh m, float t, float dur, float L) {
        for (int k = 0; k < 3; k++) {
            float side = k - 1, ox = k == 1 ? 1.4f : 0.6f, oy = k == 1 ? 1.45f : 0.3f, oz = side * 2.1f;              // the middle of the sword where it hangs
            float go = 3.5f + 2 * k, land = 3 + 2 * k + L / 2.2f, form = smooth(t / (2.2f + k)), s = 0.072f, half = 1.75f;
            float f = clamp((t - go) / Math.max(1, land - go)), turn = smooth((t - go + 1.5f) / 4);
            float ax = L - ox, ay = -0.25f - oy, az = -oz, al = len(ax, ay, az); ax /= al; ay /= al; az /= al;
            float dx = mix(k == 1 ? 0.15f : 0.2f, ax, turn), dy = mix(k == 1 ? 0.05f : 0.92f, ay, turn), dz = mix(k == 1 ? 0.99f : side * 0.34f, az, turn), l = len(dx, dy, dz); dx /= l; dy /= l; dz /= l;
            float run = f * f * 0.55f + f * 0.45f, bob = t < go ? 0.09f * sin(t * 0.9f + k * 2) : 0;
            float cx = mix(ox, L - ax * half, run), cy = mix(oy + bob, -0.25f - ay * half, run), cz = mix(oz, -az * half, run);
            float gone = smooth((t - land - 3) / 5);
            if (t < 2 + k) {                                                                  // still liquid: a wobbling sword poured out of a thread from the hand
                for (int i = 0; i < 9; i++) { float g = i / 8f, u = (g * 2 - 1) * half * form; X[i] = cx + dx * u + 0.12f * sin(g * 9 - t * 1.4f + k) * (1 - form); Y[i] = cy + dy * u; Z[i] = cz + dz * u + 0.12f * cos(g * 8 - t * 1.2f) * (1 - form); W[i] = (i == 8 ? 0.005f : i == 0 ? 0.08f : 0.24f - 0.09f * g + 0.08f * sin(g * 11 + t)) * (0.4f + 0.6f * form); }
                metal(m, 9, 7, 1);
            } else if (gone < 1) aim(m, BLADE, cx - dx * 14 * s, cy - dy * 14 * s, cz - dz * 14 * s, dx, dy, dz, s * (1 - gone), f > 0 && f < 1 ? (t - go) * 0.7f : 0);
            if (t < go) {                                                                     // the thread that still ties it to the hand
                for (int i = 0; i < 9; i++) { float g = i / 8f; X[i] = mix(0.5f, cx - dx * half, g); Y[i] = mix(-0.6f, cy - dy * half, g) - 0.45f * sin(PI * g); Z[i] = mix(0.3f * side, cz - dz * half, g); W[i] = 0.07f * (1 - smooth((t - 2) / 4)) * (1 + 0.5f * sin(g * 14 - t * 2)) + 0.004f; }
                if (t < 6) metal(m, 9, 5, 1);
                if (t > 2) m.sprite(SPARK, true, cx + dx * half, cy + dy * half, cz + dz * half, 0.55f * sin(PI * clamp((t - 2) / 4)), 0.3f, GLINT);
            } else if (f < 1 && gone < 1) {                                                   // the liquid tail it hardens out of
                float tail = Math.min(al * run, 3.0f);
                for (int i = 0; i < 8; i++) { float g = i / 7f, back = half * 0.9f + tail * (1 - g); X[i] = cx - dx * back; Y[i] = cy - dy * back + 0.08f * sin(g * 12 - t * 2) * (1 - g); Z[i] = cz - dz * back + 0.08f * cos(g * 10 - t * 2) * (1 - g); W[i] = 0.17f * g * g * (1 + 0.6f * sin(g * 20 - t * 3)) + 0.004f; }
                metal(m, 8, 5, 1);
                m.streak(SPARK, true, cx - dx * half, cy - dy * half, cz - dz * half, dx * 2 * half, dy * 2 * half, dz * 2 * half, 0.13f, alpha(COOL, 0), alpha(WHITE, 0.95f));
            }
            if (t > go - 1) { float h = (t - go + 1) / 4; if (h < 1) ripple(m, ox, oy, oz, ax, ay, az, 1.1f, h, PALE); }
            drip(m, ox, oy, oz, t - go - 1, k, 0.13f);
            if (f >= 1) splash(m, L, -0.25f, oz * 0.03f, 1.6f, 1.0f, clamp((t - land) / 8), 7, 0.11f, k);
        }
        if (t < 6) { ripple(m, 0.9f, 0.1f, 0, 1, 0, 0, 2.6f, t / 6, COOL); }
    }

    /** Two sword cuts cross on the struck one: broad flat crescents of silver with a white edge, turned to the watcher. */
    private void slashHit(MagicMesh m, float t, float e, float p) {
        axes(m.eye(0), 0, m.eye(2)); float ax = F[3], az = F[5], fx = F[0], fz = F[2];
        for (int k = 0; k < 2; k++) {
            float run = ease((t - k * 2) / 3.5f), left = 1 - smooth((e - 0.6f) / 0.4f);
            if (run <= 0.02f || left < 0.03f) continue;
            float tilt = k == 0 ? 0.7f : PI - 0.7f, R = 2.6f * p, ux = ax * cos(tilt), uy = sin(tilt), uz = az * cos(tilt), vx = -ax * sin(tilt), vy = cos(tilt), vz = -az * sin(tilt);
            if (k == 1) { vx = -vx; vy = -vy; vz = -vz; }
            int n = 14;
            for (int row = 0; row < 3; row++) for (int i = 0; i <= n; i++) {
                float g = i / (float) n, s = (g * run * 2 - 1), thick = R * 0.30f * (1 - s * s) * left, bow = R * 0.26f * (1 - s * s), off = bow - thick * row / 2f, z = 0.25f * k;
                float x = ux * s * R + vx * off + fx * z, y = 0.35f * p + uy * s * R + vy * off, q = uz * s * R + vz * off + fz * z;
                m.node(x, y, q, 0.4f, 0.4f, row == 0 ? WHITE : row == 1 ? silver(m, x, y, q, fx + vx, 0.9f, fz + vz, 1) : blend(DEEP, COOL, 0.15f));
            }
            m.net(MOON, false, n + 1);
        }
        flash(m, 0, 0.35f * p, 0, 2.0f * p, 1 - clamp(e * 2.5f));
        splash(m, 0, 0.2f, 0, 2.4f * p, 1.3f * p, e, 14, 0.14f * p, 3);
        ripple(m, 0, -0.9f, 0, 0, 1, 0, 2.6f * p, e * 1.2f, COOL);
    }

    // ================================================================== Silver Guardian
    /** The dome: six mirror plates with the eagle on them come up out of a ring of mercury and walk round; at the end they run into spears pointing out. */
    private void guardian(MagicMesh m, float t, float dur, float r) {
        float come = ease(t / 14), end = smooth((t - dur + 14) / 10), gone = smooth((t - dur + 4) / 4);
        float R = r * (0.3f + 0.7f * come);
        ring(m, 0, 0.09f, 0, 0, 1, 0, R * 1.04f, 0.11f * (1 - gone), 0.02f, t, 36, 6);
        ring(m, 0, 0.05f, 0, 0, 1, 0, R * 0.62f * (1 - end), 0.05f * (1 - gone), 0.05f, -t, 24, 5);
        float turn = t * 0.045f, size = 0.056f * (r / 3);
        for (int i = 0; i < 6; i++) {
            float a = turn + TAU * i / 6, c = cos(a), s = sin(a), up = clamp((t - i * 0.8f) / 10), x = c * R, z = s * R;
            float y = mix(-0.2f, 0.82f, ease(up)) + 0.09f * sin(t * 0.14f + i * 1.7f);
            if (up < 1) {                                                                // a column of mercury that lifts the plate
                for (int q = 0; q < 6; q++) { float g = q / 5f; X[q] = x + 0.1f * sin(g * 7 - t) * (1 - up); Y[q] = y * g; Z[q] = z + 0.1f * cos(g * 6 - t) * (1 - up); W[q] = (0.3f - 0.2f * sin(PI * g)) * (1 - up) + 0.02f; }
                metal(m, 6, 6, 1);
            }
            if (end < 0.55f) {
                PaintFigure.rest();
                PLATE.draw(m, x, y, z, size * (0.3f + 0.7f * ease(up)) * (1 - end), (float) Math.atan2(c, s), -0.12f, -99, 99, 0.1f, WHITE);
            }
            if (end > 0.15f && gone < 1) {                                                  // the plate flows into a spear that leans out and leaves
                float out = R + 3.2f * sq(clamp((t - dur + 9) / 9));
                aim(m, SPEAR, c * (out - 0.9f), y, s * (out - 0.9f), c, 0.02f, s, 0.052f * smooth((end - 0.15f) / 0.5f) * (1 - gone), t * 0.4f);
            }
            float bridge = come * (1 - end) * ease((t - 9) / 9);
            if (bridge > 0.05f) {                                                            // a rib of liquid from each plate to the knot overhead, and a tie to the next plate
                for (int q = 0; q < 9; q++) { float g = q / 8f, el = g * PI / 2 * bridge, o = R * cos(el); X[q] = cos(a) * o; Y[q] = 1.55f + (r * 0.95f - 1.55f) * sin(el); Z[q] = sin(a) * o; W[q] = 0.055f * (1 - 0.6f * g) * (1 + 0.5f * sin(g * 15 - t * 0.8f + i)) + 0.008f; }
                metal(m, 9, 5, 1);
                float b = turn + TAU * (i + 1) / 6;
                for (int q = 0; q < 7; q++) { float g = q / 6f, an = mix(a + 0.22f, b - 0.22f, g), sag = sin(PI * g); X[q] = cos(an) * R; Y[q] = 0.75f - 0.4f * sag + 0.05f * sin(t * 0.3f + i + g * 6); Z[q] = sin(an) * R; W[q] = bridge * (0.035f + 0.035f * (1 - sag)); }
                metal(m, 7, 5, 1);
            }
            float glint = frac(t * 0.03f + i * 0.37f);
            if (glint < 0.2f && up >= 1 && end < 0.2f) m.sprite(SPARK, true, c * (R + 0.15f), y + 0.6f - glint * 4, s * (R + 0.15f), 0.35f * sin(PI * glint * 5), 0.3f, GLINT);
        }
        bead(m, 0, r * 0.95f + 0.1f * sin(t * 0.2f), 0, 0.36f * come * (1 - end), t * 0.08f);
        // the unseen skin that drinks the shots: a faint rim of light
        float k = come * (1 - end);
        if (k > 0.05f) {
            for (int i = 0; i <= 6; i++) { float a = PI / 2 * i / 6; m.ring(sin(a) * R * 0.88f, Math.max(0.02f, cos(a) * R * 1.02f), alpha(COOL, 0.22f * k)); }
            m.turned(SOFT, true, 0, 0, 0, 0, 1, 0, 24, 1, 1, 0, 0, 0, RIM);
        }
    }

    /** The coat: three thick streams climb from the feet, close over the head and run down into the armour. */
    private void coatPour(MagicMesh m, float t, float e, float p) {
        float rise = ease(t / 12), fall = smooth((e - 0.55f) / 0.45f), R = 1.05f * p;
        for (int k = 0; k < 3; k++) {
            int n = 16;
            for (int i = 0; i < n; i++) {
                float g = i / (float) (n - 1), h = mix(fall, rise, g), a = TAU * k / 3 + h * 5.2f + t * 0.14f, q = R * (1.05f - 0.35f * h * h);
                X[i] = cos(a) * q; Y[i] = -0.95f + 2.9f * h; Z[i] = sin(a) * q; W[i] = p * 0.17f * sin(PI * Math.min(0.97f, 0.05f + g * 0.92f)) * (1 - 0.6f * fall) + 0.004f;
            }
            metal(m, n, 6, 1);
            float a = TAU * k / 3 + rise * 5.2f + t * 0.14f, q = R * (1.05f - 0.35f * rise * rise);
            if (fall < 0.3f) drop(m, cos(a) * q, -0.95f + 2.9f * rise, sin(a) * q, -sin(a) * 0.2f, 0.15f, cos(a) * 0.2f, 0.2f * p, 1);
        }
        pool(m, 0, -0.98f, 0, 1.7f * p * ease(t / 6) * (1 - 0.6f * fall), 0.10f * p, t, 5, 30);
        float c = span(t, 9, 13, 15, 22);
        ring(m, 0, -0.9f + 2.2f * smooth((t - 9) / 12), 0, 0, 1, 0, 1.15f * p * c, 0.07f * c, 0.03f, t, 30, 5);
        if (c > 0.02f) m.light(0, 0.8f, 0, 1.6f * p, COOL, 0.6f * c);
        splash(m, 0, -0.9f, 0, 1.9f * p, 1.0f * p, clamp((e - 0.5f) / 0.5f), 10, 0.09f * p, 8);
    }

    /** A shot drinks into the silver: rings close on the dent and a few drops spit back. */
    private void sinkIn(MagicMesh m, float t, float e, float p) {
        float s = Math.max(0.8f, p * 3.6f);
        axes(m.eye(0), m.eye(1), m.eye(2)); float nx = F[0], ny = F[1], nz = F[2];
        for (int k = 0; k < 3; k++) { float u = e * 1.5f - k * 0.22f; if (u > 0 && u < 1) ring(m, 0, 0, 0, nx, ny, nz, 1.15f * s * (1 - u) + 0.1f, 0.075f * s * sin(PI * u), 0.04f, t, 22, 5); }
        bead(m, 0, 0, 0, 0.3f * s * sin(PI * clamp(e * 1.3f)), t * 0.2f);
        splash(m, 0, 0, 0, 1.2f * s, 0.5f * s, e, 6, 0.07f * s, 5);
        flash(m, 0, 0, 0, s, 1 - clamp(e * 3));
    }

    /** One of the spears the dome throws when it ends. */
    private void returnSpear(MagicMesh m, float t, float dur, float L) {
        float x = Math.min(L + 0.2f, 2.6f + 2.2f * t), gone = smooth((t - dur + 4) / 4), s = 0.052f * (1 - gone);
        aim(m, SPEAR, x - 46 * s, 0, 0, 1, 0, 0, s, t * 0.6f);
        ring(m, x - 1.5f, 0, 0, 1, 0, 0, 0.55f, 0.07f * (1 - gone), 0.08f, t, 18, 5);
        if (t < 7) ripple(m, 0.4f, 0, 0, 1, 0, 0, 1.8f, t / 7, PALE);
        tail(m, x - 2.3f, Math.max(0, x - 6), 0.2f * (1 - gone), t);
        splash(m, L, 0, 0, 1.1f, 0.6f, clamp((t - (L - 0.8f) / 2.2f) / 8), 7, 0.08f, 2);
    }

    /** A liquid tail along x from a to the thinner end b. */
    private static void tail(MagicMesh m, float a, float b, float half, float t) {
        if (a - b < 0.2f || half < 0.01f) return;
        for (int i = 0; i < 10; i++) { float g = i / 9f; X[i] = mix(b, a, g); Y[i] = 0.10f * sin(g * 9 - t * 1.3f) * (1 - g); Z[i] = 0.10f * cos(g * 7 - t * 1.1f) * (1 - g); W[i] = half * g * (1 + 0.6f * sin(g * 22 - t * 2.4f)) + 0.004f; }
        metal(m, 10, 5, 1);
    }

    // ================================================================== Silver Rain
    /** A heavy low cloud of mercury with drips hanging off it, needles coming down and a pool that spreads under them. */
    private void rainCloud(MagicMesh m, float t, float dur, float r) {
        float come = ease(t / 9), end = smooth((t - dur + 12) / 12), high = 6.2f, R = r * 0.8f * come * (1 - 0.7f * end);
        if (R > 0.2f) {
            blob(m, 0, high + 0.15f, 0, R * 0.52f, R * 0.25f, R * 0.52f, 8, 18, 0.07f, t * 0.5f);
            for (int i = 0; i < 9; i++) {                                                        // the bulging drops that have run together
                float a = TAU * i / 9 + t * 0.012f, q = R * (0.62f + 0.08f * sin(i * 2.7f)), size = R * (0.23f + 0.07f * sin(i * 4.1f + t * 0.11f));
                blob(m, cos(a) * q, high - 0.12f + 0.3f * sin(i * 1.9f + t * 0.07f), sin(a) * q, size * 1.15f, size * 0.85f, size * 1.15f, 6, 11, 0.08f, t * 0.5f + i);
            }
            for (int i = 0, n = m.some(10, 5); i < n; i++) {                                   // teardrops stretching off the underside
                float a = i * 2.39996f, q = R * 0.85f * (float) Math.sqrt((i + 0.5f) / 10f), g = frac(t * 0.055f + i * 0.31f), x = cos(a) * q, z = sin(a) * q, y = high - 1.0f;
                drop(m, x, y - 1.0f * g * g, z, 0, -0.4f * g, 0, 0.26f * sin(PI * Math.min(0.95f, g + 0.05f)), 1);
            }
        }
        float rain = span(t, 4, 9, dur - 14, dur - 4);
        for (int i = 0, n = m.some(38, 16); i < n; i++) {                                    // the needles
            float g = frac(t * 0.105f + rnd(i, 4)), a = i * 2.39996f, q = r * (float) Math.sqrt((i + 0.5f) / 34f) * 0.97f, x = cos(a) * q, z = sin(a) * q, y = 0.1f + (high - 1) * (1 - g);
            if (rain < 0.5f && g > rain * 2) continue;
            float l = 1.3f + 0.7f * rnd(i, 9);
            for (int j = 0; j < 3; j++) { X[j] = x; Z[j] = z; Y[j] = Math.max(0.05f, y - 0.2f) + (j == 0 ? 0 : j == 1 ? l * 0.22f : l); W[j] = j == 1 ? 0.13f : 0.004f; }
            metal(m, 3, 5, 1);
            if (g > 0.86f) { float h = (g - 0.86f) / 0.14f; ring(m, x, 0.12f, z, 0, 1, 0, 0.15f + 0.45f * h, 0.035f * (1 - h), 0, t, 10, 5); }
        }
        pool(m, 0, 0, 0, r * ease((t - 4) / 24) * (1 - 0.5f * end), 0.09f * (1 - end), t, 9, 36);
        ripple(m, 0, 0.14f, 0, 0, 1, 0, r * 1.08f, frac(t / 16) * (1 - end), COOL);
    }

    /** One needle spear that falls from the cloud (x is down here). */
    private void rainNeedle(MagicMesh m, float t, float dur, float L) {
        float g = clamp(t / (dur * 0.85f)), x = mix(1.2f, L, g * g * 0.6f + g * 0.4f), gone = smooth((t - dur * 0.85f) / (dur * 0.15f)), s = 0.06f * (1 - gone);
        aim(m, SPEAR, x - 46 * s, 0, 0, 1, 0, 0, s, t);
        tail(m, x - 46 * s + 0.2f, Math.max(0, x - 6.5f), 0.14f * (1 - gone), t);
        m.streak(SPARK, true, Math.max(0, x - 4), 0, 0, Math.min(4, x), 0, 0, 0.10f, alpha(COOL, 0), alpha(WHITE, 0.8f * (1 - gone)));
    }

    /** Each needle throws up a small crown. */
    private void rainHit(MagicMesh m, float t, float e, float p) {
        crown(m, 0, 0.02f, 0, 1.05f * p, 1.35f * p, e, 6, (int) (p * 10));
        splash(m, 0, 0.1f, 0, 1.4f * p, 1.4f * p, e, 5, 0.085f * p, 4);
        ripple(m, 0, 0.08f, 0, 0, 1, 0, 1.8f * p, e, COOL);
        flash(m, 0, 0.35f, 0, 0.8f * p, 1 - clamp(e * 3));
    }

    // ================================================================== Silver Eagle
    /** A great eagle of mercury wells up under your feet and beats away along your eye line, shedding silver from its wing tips. */
    private void eagle(MagicMesh m, float t, float dur, float L) {
        float fly = 26, x = L * clamp(t / fly), born = ease(t / 5), away = smooth((t - fly - 1) / Math.max(1, dur - fly - 1)), s = 0.19f * (0.35f + 0.65f * born) * (1 - away);
        float y = -2.7f + 0.14f * sin(t * 0.55f) - 0.9f * (1 - born);
        float beat = sin(t * 0.55f), late = sin(t * 0.55f - 0.9f);
        if (s > 0.01f) {
            PaintFigure.rest();
            PaintFigure.bend(2, 0, 0, 0.12f + 0.55f * beat); PaintFigure.bend(3, 0, 0, 0.42f * late);
            PaintFigure.bend(4, 0, 0, -0.12f - 0.55f * beat); PaintFigure.bend(5, 0, 0, -0.42f * late);
            PaintFigure.bend(1, 0.06f * beat, 0, 0); PaintFigure.bend(6, -0.1f * beat, 0, 0);
            EAGLE.draw(m, x, y, 0, s, PI / 2, -0.05f, -99, 99, 0.1f, WHITE);
        }
        if (born < 1) {                                                                  // the mercury it wells up from
            for (int k = 0; k < 6; k++) { float a = TAU * k / 6 + t * 0.3f; for (int i = 0; i < 5; i++) { float g = i / 4f, q = 2.6f * (1 - g) * (1 - born) + 0.5f; X[i] = x + cos(a) * q; Y[i] = -1.62f + (y + 1.62f) * g; Z[i] = sin(a) * q; W[i] = 0.05f + 0.16f * g * (1 - born); } metal(m, 5, 5, 1); }
        }
        if (t < 8) { ripple(m, 0, -1.55f, 0, 0, 1, 0, 6.5f, t / 8, COOL); ripple(m, 0, -1.3f, 0, 0, 1, 0, 4.0f, clamp(t / 6), PALE); pool(m, 0, -1.62f, 0, 3.4f * sin(PI * clamp(t / 8)), 0.2f, t, 5, 30); splash(m, 0, -1.6f, 0, 3.4f, 1.6f, t / 8, 16, 0.18f, 9); }
        float tip = s * 30, rise = s * 30 * sin(0.12f + 0.55f * beat) + s * 12 * sin(0.42f * late);
        for (int side = -1; side <= 1; side += 2) {                                       // silver streaming from the wing tips
            float len = Math.min(x, 7.5f);
            if (len < 0.3f || tip < 0.4f) continue;
            for (int i = 0; i < 12; i++) { float g = i / 11f; X[i] = x - 0.6f - len * (1 - g); Y[i] = y + rise * g + (-s * 4) * g + 0.3f * sin(g * 7 - t * 0.9f) * (1 - g); Z[i] = side * tip * (0.62f + 0.38f * g); W[i] = 0.27f * g * g * (1 + 0.6f * sin(g * 19 - t * 2)) * (1 - away) + 0.004f; }
            metal(m, 12, 5, 1);
            for (int i = 0; i < 4; i++) { float g = frac(t * 0.11f + i * 0.25f + side * 0.1f), bx = x - 1 - len * g; drop(m, bx, y + rise * (1 - g) - 1.5f * g * g, side * tip * (1 - 0.3f * g), 0.3f, -0.15f, 0, 0.12f * (1 - g), 1); }
        }
        for (int k = 1; k <= 3; k++) {                                                        // the air it pushes down
            float born2 = k * 7, a = (t - born2) / 10; if (a <= 0 || a >= 1) continue; float at = L * clamp(born2 / fly);
            ripple(m, at, y - 0.8f - 1.2f * a, 0, 0, 1, 0, 3.4f, a, PALE);
        }
        if (away > 0) for (int i = 0, n = m.some(26, 10); i < n; i++) {                        // it comes apart into rain
            float a = i * 2.39996f, q = 2.8f * (float) Math.sqrt((i + 0.5f) / 26f), u = away, px = x + cos(a) * q * 0.7f, pz = sin(a) * q;
            drop(m, px, y + 0.3f - 2.4f * u * u * (0.5f + rnd(i, 2)), pz, 0.05f, -0.5f * u, 0, 0.17f * sin(PI * clamp(u * 1.05f)), 1);
        }
    }

    /** Silver feathers fly up in a wheel and come spinning down. */
    private void featherStorm(MagicMesh m, float t, float e, float p) {
        float s = Math.max(1.15f, p), left = 1 - smooth((e - 0.75f) / 0.25f), body = 0.98f;                 // sent at the feet: 0 is the ground here
        for (int i = 0, n = m.some(p >= 1 ? 26 : 12, 8); i < n; i++) {
            float a = i * 2.39996f, o = s * (0.4f + 2.2f * ease(e) * (0.5f + 0.6f * rnd(i, 1))), up = s * ((1.6f + 2.2f * rnd(i, 2)) * ease(e * 1.8f) - 2.2f * sq(clamp(e - 0.35f)) * 2);
            float spin = a + t * (0.25f + 0.2f * rnd(i, 3)), tip = 0.9f - 2.0f * e * rnd(i, 4), c = cos(spin), d = sin(spin), l = s * (1.0f + 0.6f * rnd(i, 5)) * left, w = 0.19f * l;
            float px = cos(a) * o, pz = sin(a) * o, py = body - 0.6f + up;
            feather(m, px, Math.max(0.08f, py), pz, c * l * cos(tip), sin(tip) * l, d * l * cos(tip), -d * w, w * 0.5f * sin(spin * 2), c * w, 1);
        }
        ripple(m, 0, 0.08f, 0, 0, 1, 0, 3.6f * s, e * 1.3f, COOL);
        crown(m, 0, 0.02f, 0, 1.5f * s, 2.3f * s, clamp(e * 1.4f), 7, 2);
        flash(m, 0, body + 0.2f, 0, 1.8f * s, 1 - clamp(e * 3));
    }

    // ================================================================== Silver Bullet
    /** Beads of mercury condense in an arc about your head and shoulders and are flicked off one after another. */
    private void bullets(MagicMesh m, float t, float dur, float L) {
        for (int k = 0; k < 7; k++) {
            float a = -0.35f + 3.84f * ((k * 3) % 7) / 6f, ox = 0.7f, oy = -0.25f + 1.55f * sin(a), oz = 1.85f * cos(a);
            float form = clamp(t / 3.2f), go = 3.2f + k * 0.55f, f = (t - go) * 2.6f;
            float tx = L, ty = -0.2f + (rnd(k, 5) - 0.5f) * 1.0f, tz = (rnd(k, 6) - 0.5f) * 1.6f, dx = tx - ox, dy = ty - oy, dz = tz - oz, l = len(dx, dy, dz); dx /= l; dy /= l; dz /= l;
            if (t < go) {
                bead(m, ox, oy, oz, 0.42f * ease(form), t * 0.3f + k);
                if (form < 1) for (int i = 0; i < 3; i++) { float b = i * 2.1f + k, q = 0.9f * (1 - form) + 0.2f; drop(m, ox + cos(b) * q * 0.4f, oy + sin(b) * q, oz + cos(b * 1.7f) * q, -cos(b) * 0.1f, -sin(b) * 0.25f, -cos(b * 1.7f) * 0.25f, 0.07f, 1); }
                continue;
            }
            if (f < l) {
                float px = ox + dx * f, py = oy + dy * f, pz = oz + dz * f, back = Math.min(f, 3.0f);
                for (int i = 0; i < 6; i++) { float g = i / 5f; X[i] = px - dx * back * (1 - g); Y[i] = py - dy * back * (1 - g); Z[i] = pz - dz * back * (1 - g); W[i] = 0.3f * g * g + 0.004f; }
                metal(m, 6, 5, 1);
                bead(m, px, py, pz, 0.45f, t * 0.8f + k);
                m.sprite(SPARK, true, px + dx * 0.4f, py + dy * 0.4f, pz + dz * 0.4f, 0.55f, t * 0.5f, alpha(WHITE, 0.85f));
            } else splash(m, tx, ty, tz, 0.9f, 0.5f, clamp((f - l) / 14), 4, 0.09f, k);
            float h = (t - go) / 3.5f; if (h < 1) ripple(m, ox, oy, oz, dx, dy, dz, 0.75f, h, PALE);
            drip(m, ox, oy, oz, t - go - 1, k, 0.09f);
        }
    }

    /** A bead splats flat on what it hits: a star of liquid turned to you. */
    private void pelletSplat(MagicMesh m, float t, float e, float p) {
        axes(m.eye(0), m.eye(1), m.eye(2)); float ax = F[3], ay = F[4], az = F[5], bx = F[6], by = F[7], bz = F[8];
        float open = ease(e * 2.2f), left = 1 - smooth((e - 0.55f) / 0.45f);
        for (int k = 0; k < 7; k++) {
            float a = TAU * k / 7 + rnd(k, 3) * 0.5f + p * 5, l = p * (0.9f + 0.7f * rnd(k, 1)) * open, c = cos(a), s = sin(a), dx = ax * c + bx * s, dy = ay * c + by * s, dz = az * c + bz * s;
            for (int i = 0; i < 6; i++) { float g = i / 5f; float o = l * g * (i == 0 ? 0 : 1); X[i] = dx * o; Y[i] = dy * o - 0.9f * p * e * e * g; Z[i] = dz * o; W[i] = p * (i == 4 ? 0.22f : i == 5 ? 0.01f : 0.25f * (1 - g) + 0.06f) * left + 0.004f; }
            metal(m, 6, 5, 1);
        }
        bead(m, 0, 0, 0, 0.36f * p * left * (1 - 0.4f * e), t * 0.1f);
        ripple(m, 0, 0, 0, m.eye(0), m.eye(1), m.eye(2), 1.8f * p, e * 1.4f, PALE);
        splash(m, 0, 0.2f, 0, 1.3f * p, 2.0f * p, e, 7, 0.17f * p, 1);
        flash(m, 0, 0, 0, 0.9f * p, 1 - clamp(e * 3.5f));
    }

    // ================================================================== Silver Spear
    /** A ring of mercury closes into a long lance that drives out with two streams twisting round it. */
    private void spearShot(MagicMesh m, float t, float dur, float L) {
        float gone = smooth((t - dur + 4) / 4), form = ease(t / 2.5f), grown = 0.145f * (0.35f + 0.65f * form), s = grown * (1 - gone), x = Math.min(L + 0.5f, 46 * grown + 0.3f + 2.2f * Math.max(0, t - 2));
        if (t < 4) { float c = t / 4; ring(m, 1.1f, 0, 0, 1, 0, 0, 1.6f * (1 - c) + 0.15f, 0.10f * sin(PI * Math.min(0.95f, c + 0.1f)), 0.07f, t, 30, 6); for (int i = 0; i < 6; i++) { float a = i * PI / 3 + t; drop(m, 1.1f, sin(a) * 1.6f * (1 - c), cos(a) * 1.6f * (1 - c), 0, -sin(a) * 0.3f, -cos(a) * 0.3f, 0.11f * (1 - c), 1); } }
        float dz = -2.0f / L, dy = -0.8f / L, butt = x - 46 * s;          // thrown from over the shoulder, so you see it from behind
        aim(m, SPEAR, butt, 0.8f * beside(butt, L), 2.0f * beside(butt, L), 1, dy, dz, s, t * 0.45f);
        float from = Math.max(0.5f, x - 8.5f);
        for (int k = 0; k < 3; k++) { float a = k * TAU / 3 + 0.4f; drip(m, 1.1f, sin(a) * 1.5f, cos(a) * 1.5f, t - 2.5f, k, 0.14f); }
        for (int k = 0; k < 2 && x - from > 1; k++) {
            int n = 15;
            for (int i = 0; i < n; i++) { float g = i / (float) (n - 1), px = mix(from, x - 0.7f, g), a = px * 1.55f - t * 1.2f + k * PI, q = 1.5f * (1 - 0.6f * g * g); X[i] = px; Y[i] = 0.8f * beside(px, L) + sin(a) * q; Z[i] = 2.0f * beside(px, L) + cos(a) * q; W[i] = 0.34f * g * (1 - gone) * sin(PI * Math.min(0.96f, g + 0.03f)) + 0.004f; }
            metal(m, n, 5, 1);
        }
        for (int k = 1; k <= 3; k++) { float at = 5.5f * k - 1, a = (t - 2 - at / 2.2f) / 6; if (a > 0 && a < 1 && at < L) ring(m, at, 0, 0, 1, 0, 0, 0.9f + 1.7f * ease(a), 0.13f * (1 - a), 0.08f, t, 16, 5); }
        if (x > 3 && gone < 0.5f) m.streak(SPARK, true, x - 3.5f, 0.8f * beside(x - 3.5f, L), 2.0f * beside(x - 3.5f, L), 3.8f, 3.8f * dy, 3.8f * dz, 0.26f, alpha(COOL, 0), alpha(WHITE, 0.95f * (1 - gone)));
    }

    /** How much of the sideways start is left at x: all of it at the hand, none at the target. */
    private static float beside(float x, float L) { return 1 - clamp(x / L); }

    /** The lance runs through and bursts: long spikes stand out of the struck one, then sag and drip. */
    private void urchin(MagicMesh m, float t, float e, float p) {
        float out = ease(t / 3), sag = smooth((e - 0.55f) / 0.45f);
        for (int k = 0; k < 11; k++) {
            float dx = way(k, 11, 0), dy = way(k, 11, 1) * 0.8f + 0.35f, dz = way(k, 11, 2), l = p * (1.7f + 1.3f * rnd(k, 2)) * out * (1 - 0.4f * sag);
            for (int i = 0; i < 6; i++) { float g = i / 5f; X[i] = dx * l * g; Y[i] = Math.max(-0.95f, 0.1f + dy * l * g - 2.2f * sag * g * g * p); Z[i] = dz * l * g; W[i] = p * 0.32f * (1 - g) * (1 - 0.6f * sag) * (1 + 0.25f * sin(g * 9 + k)) + 0.004f; }
            metal(m, 6, 5, 1);
            if (sag > 0) drop(m, X[5], Math.max(-0.9f, Y[5] - sag * sag * 1.2f), Z[5], 0, -0.3f, 0, 0.1f * p * sin(PI * clamp(sag * 1.1f)), 1);
        }
        bead(m, 0, 0.1f, 0, 0.75f * p * (1 - smooth((e - 0.6f) / 0.4f)), t * 0.1f);
        splash(m, 0, 0.3f, 0, 2.4f * p, 2.4f * p, e, 10, 0.17f * p, 6);
        ripple(m, 0, -0.9f, 0, 0, 1, 0, 3.0f * p, e * 1.2f, COOL);
        flash(m, 0, 0.2f, 0, 1.7f * p, 1 - clamp(e * 4));
    }

    // ================================================================== Silver Shining Regal Spear
    /** A long shining beam out of the palm: a thick stem of mercury with a white heart, a double edge winding round it and a spear head at its end. It is sent again every other tick. */
    private void regal(MagicMesh m, float t, float dur, float L) {
        float k = Math.min(1, (t + 1.2f) / 2.5f) * Math.min(1, (dur - t) / 2.5f);
        if (k <= 0.02f) return;
        float end = L - 1.6f;
        for (int i = 0; i < 6; i++) {                                                     // the silver that sprays back from the palm
            float a = i * PI / 3 + 0.52f, grow = 1.5f + 0.5f * frac(t * 0.19f + i * 0.37f);
            for (int q = 0; q < 4; q++) { float g = q / 3f; X[q] = 1.9f - 1.3f * g * g; Y[q] = sin(a) * grow * g; Z[q] = cos(a) * grow * g; W[q] = k * (q == 3 ? 0.012f : 0.2f - 0.11f * g); }
            metal(m, 4, 5, 1);
        }
        int n = 16;
        for (int i = 0; i < n; i++) { float g = i / (float) (n - 1), x = mix(0.35f, end, g * g * 0.45f + g * 0.55f); X[i] = x; Y[i] = -0.08f * (1 - clamp(x / 3)); Z[i] = 0; W[i] = k * (0.04f + 0.36f * smooth(x / 3.5f)) * (1 + 0.16f * sin(x * 2.3f - t * 2.4f)); }
        metal(m, n, 7, 1);
        for (int i = 0; i < n; i++) { float wide = W[i]; m.point(X[i], Y[i] + wide * 1.25f, Z[i], wide * 0.8f, alpha(WHITE, 0.85f * k)); }
        m.ribbon(RIBBON, true, 3, -t * 0.3f);
        for (int i = 1; i < n; i++) m.point(X[i], Y[i], Z[i], W[i] * 3.6f, alpha(COOL, 0.30f * k));
        m.ribbon(SOFT, true, 0, 0.5f);
        for (int s = 0; s < 2; s++) {
            for (int i = 0; i < 20; i++) { float g = i / 19f, x = mix(1.6f, end, g), a = x * 0.85f - t * 1.1f + s * PI, q = (0.85f - 0.3f * g) * smooth((x - 1.5f) / 3); X[i] = x; Y[i] = sin(a) * q; Z[i] = cos(a) * q; W[i] = k * 0.075f * sin(PI * Math.min(0.97f, g + 0.02f)) + 0.004f; }
            metal(m, 20, 4, 1);
        }
        for (int i = 0; i < 2; i++) { float x = 3.5f + (end - 4) * frac(i / 2f + t * 0.06f); ring(m, x, 0, 0, 1, 0, 0, 1.15f, 0.1f * k, 0.03f, t + i, 12, 4); }
        point3(m, end - 0.4f, 0, 0, 3.0f, 0, 0, 0.75f * k, 0.3f * k, 0.3f, 0.45f, 8, t * 0.1f, 0xFF39425A, 0xFFF2F7FF, 1);
        flash(m, L + 1.2f, 0, 0, 1.3f, 0.7f * k);
    }

    /** While the beam runs: two wheels of mercury turn round the caster's middle and drops climb to the hand. */
    private void charging(MagicMesh m, float t, float dur) {
        float k = span(t, 0, 7, dur - 8, dur);
        if (k <= 0.02f) return;
        for (int i = 0; i < 2; i++) {
            float a = t * (i == 0 ? 0.16f : -0.21f), tilt = 0.28f;
            ring(m, 0, -0.25f + i * 0.18f, 0, sin(a) * tilt, 1, cos(a) * tilt, (1.75f - 0.3f * i) * k, 0.085f * k, 0.04f, t * 2, 34, 5);
        }
        for (int i = 0; i < 8; i++) { float g = frac(t * 0.07f + i / 8f), a = i * TAU / 8 + t * 0.12f, q = 1.75f * (1 - 0.35f * g); drop(m, cos(a) * q, -0.95f + 1.1f * g, sin(a) * q, -sin(a) * 0.15f, 0.2f, cos(a) * 0.15f, 0.11f * k * sin(PI * g), 1); }
        pool(m, 0, -0.98f, 0, 1.4f * k, 0.07f, t, 4, 30);
        if (t < 9) { ripple(m, 0, -0.6f, 0, 0, 1, 0, 3.2f, t / 9, COOL); flash(m, 0, 1.3f, 0, 0.7f, 1 - t / 9); }
    }

    /** Where the beam bites: one long flat shear goes through, and its two halves slide apart over and under the cut. */
    private void cutFlash(MagicMesh m, float t, float e, float p) {
        float s = Math.max(1.1f, p * 2.8f), k = 1 - e;
        axes(m.eye(0), 0, m.eye(2)); float ax = F[3], az = F[5];
        for (int q = -1; q <= 1; q++) {
            float l = s * (q == 0 ? 3.0f : 1.7f) * ease(t / 2.5f), up = q * s * 1.5f * ease(e), slide = q * s * 1.1f * ease(e), thick = (q == 0 ? 0.34f : 0.2f) * s * k * (q == 0 ? k : 1);
            for (int i = 0; i < 9; i++) { float g = i / 4f - 1; X[i] = ax * (l * g + slide); Y[i] = 1.15f + up + 0.12f * s * g; Z[i] = az * (l * g + slide); W[i] = thick * (1 - g * g) + 0.004f; }
            metal(m, 9, 5, 1);
            for (int i = 0; i < 9; i++) m.point(X[i], Y[i], Z[i], W[i] * (q == 0 ? 2.4f : 1.4f), alpha(WHITE, k));
            m.ribbon(SOFT, true, 0, 0.5f);
        }
        splash(m, 0, 1.15f, 0, 1.6f * s, 0.9f * s, e, 8, 0.1f * s, 6);
        ripple(m, 0, 1.15f, 0, m.eye(0), m.eye(1), m.eye(2), 1.7f * s, e * 1.6f, PALE);
        flash(m, 0, 1.15f, 0, 1.3f * s, 1 - clamp(e * 2.5f));
    }

    // ================================================================== Silver Star of Execution
    /** Strands fly up from all round and shape a great cage: bars, spear points that look in, shield plates that walk round, and a star at the crown. */
    private void starCage(MagicMesh m, float t, float dur, float r) {
        float shut = ease(t / 16), open = smooth((t - dur + 8) / 8), H = r * 0.92f;
        int bars = 8;
        for (int k = 0; k < bars; k++) {                                                  // the bars rise from the rim and bend to the middle
            float a = TAU * (k + 0.5f) / bars, c = cos(a), s = sin(a);
            int n = m.some(11, 7);
            for (int i = 0; i < n; i++) {
                float g = i / (float) (n - 1) * shut, el = g * PI / 2, q = r * (float) Math.pow(Math.max(0, cos(el)), 0.55f) * (1 + 0.35f * open), y = H * (float) Math.pow(sin(el), 0.8f) * (1 - open);
                float wig = (1 - shut) * 0.5f * sin(g * 9 - t * 0.8f + k);
                X[i] = c * q - s * wig; Y[i] = y + 0.05f; Z[i] = s * q + c * wig; W[i] = (0.15f - 0.05f * g + 0.025f * sin(g * 16 - t * 0.5f)) * (1 - open) + 0.006f;
            }
            metal(m, n, 4, 1);
        }
        for (int q = 0; q < 2; q++) {                                                      // two hoops bind them
            float g = q == 0 ? 0.04f : 0.52f, el = g * PI / 2, y = H * (float) Math.pow(sin(el), 0.8f), R = r * (float) Math.pow(cos(el), 0.55f);
            float come = ease((t - 6 - q * 5) / 9) * (1 - open);
            if (come > 0.02f) ring(m, 0, y + 0.08f, 0, 0, 1, 0, R * (1 + 0.3f * (1 - come)), 0.13f * come, 0.015f, t + q * 9, 28, 4);
        }
        float come = ease((t - 9) / 10) * (1 - open);
        for (int k = 0; k < bars / 2 && come > 0.02f; k++) {                                // spear points that turn inward
            float a = TAU * (k * 2 + 0.5f) / bars, c = cos(a), s = sin(a), draw = 0.35f * sin(t * 0.314f + k * 1.3f), y = 1.25f + 0.1f * sin(t * 0.2f + k);
            float q = r - 0.1f - draw, sz = 0.042f * come;
            aim(m, SPEAR, c * q, y, s * q, -c, -0.08f, -s, sz, 0.8f);
        }
        float walk = t * 0.035f;
        for (int k = 0; k < 3 && come > 0.02f; k++) {                                       // shield plates that block
            float a = walk + TAU * k / 3, c = cos(a), s = sin(a), q = r * 0.93f;
            PaintFigure.rest();
            PLATE.draw(m, c * q, H * 0.55f, s * q, 0.078f * come * Math.min(1.25f, r / 5), (float) Math.atan2(c, s), -0.45f, -99, 99, 0.1f, WHITE);
        }
        float star = ease((t - 12) / 8) * (1 - open);
        if (star > 0.02f) {                                                                // the Silver Star at the crown
            float y = H + 0.9f, sp = t * 0.03f;
            for (int i = 0; i < 8; i++) {
                float a = TAU * i / 8 + sp, l = (i % 2 == 0 ? 2.1f : 1.05f) * star * (1 + 0.06f * sin(t * 0.4f + i));
                axes(m.eye(0), 0, m.eye(2)); float ax = F[3], az = F[5];                          // it turns its face to you
                point3(m, 0, y, 0, ax * cos(a) * l, sin(a) * l, az * cos(a) * l, 0.30f * star, 0.16f * star, 0.22f, 0.6f, 4, 0.4f, 0xFF2A3248, 0xFFF0F6FF, 1);
            }
            bead(m, 0, y, 0, 0.42f * star, t * 0.1f);
            m.light(0, y, 0, 2.2f, COOL, 0.45f * star);
            m.sprite(SPARK, true, 0, y, 0, 1.6f * star * (0.6f + 0.4f * sin(t * 0.3f)), sp * 2, alpha(WHITE, 0.7f));
        }
        ring(m, 0, 0.1f, 0, 0, 1, 0, r * 1.04f * ease(t / 10) * (1 - open), 0.2f, 0.03f, t, 36, 5);
        if (t < 10) for (int i = 0, n = m.some(14, 6); i < n; i++) {                        // the strands and drops that gather
            float a = i * 2.39996f, g = clamp((t - rnd(i, 1) * 3) / 7), q = r * (1.5f - 0.5f * ease(g)) * (0.6f + 0.5f * rnd(i, 2));
            if (g > 0 && g < 1) drop(m, cos(a + g) * q, H * rnd(i, 3) * ease(g) + 0.1f, sin(a + g) * q, -cos(a + g) * 0.3f, 0.2f, -sin(a + g) * 0.3f, 0.16f * sin(PI * g), 1);
        }
        if (open > 0) splash(m, 0, 0.5f, 0, r * 1.2f, r * 0.3f, open, 14, 0.2f, 9);
    }

    /** The scattered mercury rushes in along the ground in spiral strands and leaps up. */
    private void gathering(MagicMesh m, float t, float e, float p) {
        for (int k = 0; k < 6; k++) {
            float head = ease(clamp(e * 1.7f)), foot = ease(clamp(e * 1.7f - 0.45f));
            if (head - foot < 0.02f) continue;
            for (int i = 0; i < 14; i++) { float g = mix(foot, head, i / 13f), a = TAU * k / 6 + g * 3.4f, q = 4.2f * p * (1 - g) + 0.15f; X[i] = cos(a) * q; Y[i] = 0.15f + 2.6f * p * g * g * g; Z[i] = sin(a) * q; W[i] = 0.14f * p * sin(PI * Math.min(0.97f, 0.03f + i / 14f)) + 0.004f; }
            metal(m, 14, 5, 1);
        }
        float h = clamp((e - 0.5f) / 0.5f);
        splash(m, 0, 2.6f * p, 0, 2.5f * p, 1.0f * p, h, 14, 0.14f * p, 7);
        if (h > 0 && h < 1) m.light(0, 2.4f * p, 0, 2.0f * p, COOL, 1 - h);
        ripple(m, 0, 0.1f, 0, 0, 1, 0, 4.0f * p, e, COOL);
    }

    /** A spear the bars launch: small, straight and quick, with a ring where it left the bar. */
    private void cageSpear(MagicMesh m, float t, float dur, float L) {
        float x = Math.min(L + 0.2f, 3.4f + 2.2f * t), gone = smooth((t - dur + 4) / 4), s = 0.068f * (1 - gone);
        aim(m, SPEAR, x - 46 * s, 0, 0, 1, 0, 0, s, t * 0.5f);
        tail(m, x - 2.1f, Math.max(0, x - 5), 0.14f * (1 - gone), t);
        if (t < 6) ring(m, 0.3f, 0, 0, 1, 0, 0, 0.3f + 0.7f * ease(t / 6), 0.06f * (1 - t / 6), 0.06f, t, 18, 5);
        m.streak(SPARK, true, Math.max(0, x - 2.5f), 0, 0, Math.min(2.7f, x), 0, 0, 0.10f, alpha(COOL, 0), alpha(WHITE, 0.9f * (1 - gone)));
    }

    // ================================================================== Quicksilver Pool
    /** A heavy puddle that heaves once a second: a ring runs out, fat arms of mercury rise to the knee and drag down, bubbles swell and pop. */
    private void quickPool(MagicMesh m, float t, float dur, float r) {
        float come = ease(t / 9), end = smooth((t - dur + 10) / 10), R = r * come * (1 - 0.6f * end);
        pool(m, 0, 0, 0, R, 0.17f * (1 - end), t, 9, 40);
        float beat = (t % 20) / 20f;
        if (beat < 0.6f && t < dur - 6) { float u = beat / 0.6f; ring(m, 0, 0.17f + 0.28f * sin(PI * u), 0, 0, 1, 0, R * ease(u), 0.22f * (1 - u), 0.03f, t, 34, 5); }
        float heave = sin(PI * clamp(beat * 1.6f));
        for (int k = 0; k < 7; k++) {                                                        // the arms that hold the legs
            float a = TAU * k / 7 + 0.5f * sin(k * 3f), q = R * (0.45f + 0.4f * rnd(k, 2)), h = (0.9f + 1.5f * heave) * come * (1 - end), curl = 0.55f + 0.5f * heave;
            for (int i = 0; i < 9; i++) {
                float g = i / 8f, in = q - R * 0.28f * curl * g * g, sw = 0.22f * sin(g * 4 + t * 0.25f + k) * g;
                X[i] = cos(a) * in - sin(a) * sw; Y[i] = 0.05f + h * sin(g * 2.3f); Z[i] = sin(a) * in + cos(a) * sw; W[i] = (0.3f - 0.21f * g + (i == 7 ? 0.09f : 0)) * (1 - end) * come + 0.004f;
            }
            metal(m, 9, 6, 1);
        }
        for (int k = 0; k < 6; k++) {                                                        // bubbles
            float g = frac(t * 0.045f + k * 0.29f), a = k * 2.39996f + (int) (t * 0.045f + k * 0.29f), q = R * 0.75f * rnd(k, 7), x = cos(a) * q, z = sin(a) * q;
            if (g < 0.75f) bead(m, x, 0.12f, z, 0.34f * ease(g / 0.75f) * (1 - end), k);
            else { float h = (g - 0.75f) / 0.25f; ring(m, x, 0.18f, z, 0, 1, 0, 0.34f + 0.3f * h, 0.05f * (1 - h) * (1 - end), 0, t, 12, 5); }
        }
        if (t < 8) { splash(m, 0, 0.1f, 0, r, 1.5f, t / 8, 14, 0.14f, 2); ripple(m, 0, 0.15f, 0, 0, 1, 0, r * 1.2f, t / 8, COOL); }
    }

    // ================================================================== Silver Needles
    /** Four long needles fanned from the page as the four bolts fly, thrown from beside the shoulders, each point wet with green poison and drawing a thread of silver. */
    private void needles(MagicMesh m, float t, float dur, float L) {
        float x = 1.8f + 1.45f * Math.max(0, t - 1.5f), gone = smooth((t - dur + 4) / 4), form = 0.45f + 0.55f * ease(t / 2);
        for (int k = 0; k < 4; k++) {
            float off = (k - 1.5f) * 0.12f, nx = Math.min(L, x - 0.5f * (k % 2)), open = 1 - clamp(nx / 18);
            float y = 1.7f * open * (k == 1 || k == 2 ? 1 : 0.1f) + Math.abs(off) * 0.5f * nx - 0.15f, z = (k - 1.5f) * 1.4f * open + off * nx;
            float dy = Math.abs(off) * 0.5f, dz = off, l = len(1, dy, dz), dx = 1 / l; dy /= l; dz /= l;
            float nl = Math.min(nx - 0.2f, 4.2f * form) * (1 - gone), half = 0.3f * (1 - gone);
            if (nl < 0.3f) continue;
            point3(m, nx - dx * nl, y - dy * nl, z - dz * nl, dx * nl, dy * nl, dz * nl, half, 0.015f, 0.66f, 1, 5, t * 0.3f + k, 0xFF151B2C, 0xFFF4F8FF, 1);
            float back = Math.min(nx - nl - 0.2f, 4.5f);
            if (back > 0.4f) {
                for (int i = 0; i < 8; i++) { float g = i / 7f, d = nl * 0.9f + back * (1 - g); X[i] = nx - dx * d; Y[i] = y - dy * d + 0.12f * sin(g * 11 - t * 2 + k) * (1 - g); Z[i] = z - dz * d; W[i] = 0.14f * g * g * (1 - gone) * (1 + 0.5f * sin(g * 19 - t * 3)) + 0.004f; }
                metal(m, 8, 5, 1);
            }
            m.streak(SPARK, true, nx - dx * nl * 0.7f, y - dy * nl * 0.7f, z - dz * nl * 0.7f, dx * nl * 0.75f, dy * nl * 0.75f, dz * nl * 0.75f, half * 1.4f, alpha(VENOM, 0), alpha(VENOM, 0.8f * (1 - gone)));
            m.sprite(SPARK, true, nx, y, z, 0.85f * (1 - gone), t * 0.4f + k, alpha(blend(VENOM, WHITE, 0.3f), 0.95f));
            m.light(nx, y, z, 0.5f, VENOM, 0.6f * (1 - gone));
            drip(m, 1.8f, 1.2f * (k % 2), (k - 1.5f) * 1.2f, t - 2.5f, k, 0.12f);
        }
        if (t < 7) { float c = t / 7; ripple(m, 1.3f, 0, 0, 1, 0, 0, 2.5f, c, PALE); ripple(m, 2.0f, 0, 0, 1, 0, 0, 1.7f, clamp(c * 1.3f), VENOM); }
    }

    /** Needles come in from all round and stand in the struck one; green-violet fume and drips follow. */
    private void pinCushion(MagicMesh m, float t, float e, float p) {
        float in = ease(t / 3), left = 1 - smooth((e - 0.7f) / 0.3f);
        for (int k = 0; k < 14; k++) {
            float dx = way(k, 14, 0), dy = way(k, 14, 1) * 0.75f + 0.25f, dz = way(k, 14, 2), o = mix(3.0f, 0.2f, in) * p, l = 1.8f * p * (0.75f + 0.5f * rnd(k, 1)) * left;
            if (dy * l + 0.1f < -0.9f) dy = -dy;
            point3(m, dx * (o + l), 0.2f + dy * (o + l), dz * (o + l), -dx * l, -dy * l, -dz * l, 0.13f * p * left, 0.012f * p, 0.3f, 1, 4, k, 0xFF151B2C, 0xFFF4F8FF, 1);
            bead(m, dx * (o + l), 0.2f + dy * (o + l), dz * (o + l), 0.13f * p * left, k);
        }
        float v = clamp((e - 0.15f) / 0.85f);
        if (v > 0 && v < 1) for (int i = 0; i < 5; i++) { float a = i * 2.39996f, q = p * (0.3f + 0.7f * v); FlowSoft.puff(m, cos(a) * q, -0.2f + p * (0.4f * i / 2 + 1.1f * v), sin(a) * q, p * (0.3f + 0.45f * v), 0xFF2A1240, i % 2 == 0 ? 0xFF6FC24A : 0xFF8A4AB0, 0.75f * sin(PI * v), i, t); }
        for (int i = 0; i < 6; i++) { float g = clamp(e * 1.4f - i * 0.07f), a = i * 1.9f; if (g > 0 && g < 1) drop(m, cos(a) * 0.45f * p, 0.3f - 1.2f * g * g, sin(a) * 0.45f * p, 0, -0.4f * g, 0, 0.09f * p * (1 - g * 0.5f), 1); }
        flash(m, 0, 0.2f, 0, 1.0f * p, span(t, 2, 3, 4, 8));
        ripple(m, 0, -0.9f, 0, 0, 1, 0, 2.2f * p, e, VENOM);
    }

    // ================================================================== Mercury Whip
    /** A long lash: it swings wide out to one side, the bend runs down it and cracks at the far end. */
    private void whip(MagicMesh m, float t, float dur, float L) {
        float out = ease(t / 3.2f), swing = 1 - smooth((t - 1) / 4.5f), gone = smooth((t - dur + 6) / 6);
        int n = 34;
        for (int s = 0; s < 2; s++) {
            for (int i = 0; i < n; i++) {
                float g = i / (float) (n - 1), loop = span(g, t / 5f - 0.25f, t / 5f, t / 5f, t / 5f + 0.25f), x = 0.6f + (L - 0.6f) * g * (0.3f + 0.7f * out);
                float z = 0.45f * (1 - g) + 3.6f * swing * sin(PI * Math.min(1, g * 1.15f)) - 1.1f * smooth((t - 3) / 4) * sin(TAU * g) * (1 - gone);
                float y = -0.45f * (1 - g) + 1.7f * swing * sin(PI * g) + 1.15f * loop * (1 - gone) - gone * gone * 1.3f * g;
                if (s == 1) { float a = g * 26 - t * 1.6f, q = 0.2f * (1 - g * 0.7f) * smooth(g * 6); y += sin(a) * q; z += cos(a) * q; }
                X[i] = x; Y[i] = y; Z[i] = z; W[i] = (s == 0 ? 0.25f * (1 - g) + 0.085f + 0.03f * sin(g * 40 - t * 2) : 0.055f * (1 - g) + 0.025f) * (1 - gone) * smooth(g * 14 + 0.3f) + 0.004f;
            }
            metal(m, n, s == 0 ? 7 : 5, 1);
            if (s == 0) {
                float ex = X[n - 1], ey = Y[n - 1], ez = Z[n - 1];
                for (int i = 0; i < n; i++) m.point(X[i], Y[i] + W[i] * 1.15f, Z[i], W[i] * 0.45f, alpha(WHITE, (1 - gone) * i / n));
                m.ribbon(RIBBON, true, 2, -t * 0.2f);
                drop(m, ex, ey, ez, 0.3f, 0, 0, 0.26f * (1 - gone), 1);
            }
        }
        float crack = (t - 3.2f) / 7;
        if (crack > 0 && crack < 1) {
            ripple(m, L, 0, 0, 1, 0, 0, 2.6f, crack, PALE); flash(m, L, 0, 0, 1.8f, 1 - clamp(crack * 1.6f));
            for (int i = 0; i < 9; i++) { float a = i * TAU / 9, q = 0.4f + 1.9f * ease(crack); m.streak(SPARK, true, L, cos(a) * q * 0.6f, sin(a) * q * 0.6f, 0, cos(a) * q * 0.5f, sin(a) * q * 0.5f, 0.08f * (1 - crack), alpha(WHITE, 1 - crack), alpha(COOL, 0)); }
            splash(m, L, 0, 0, 1.6f, 0.9f, crack, 9, 0.09f, 3);
        }
        if (t < 4) ripple(m, 0.8f, -0.3f, 0.45f, 1, 0, 0, 1.2f, t / 4, COOL);
    }

    // ================================================================== Silver Skate
    /** A film of mercury runs out under your feet, a bow wave stands up on each side of the glide and it all snaps after you. */
    private void skate(MagicMesh m, float t, float dur, float L) {
        float head = 0.8f + (L - 0.8f) * ease(t / (dur * 0.6f)), tailX = L * smooth((t - dur * 0.45f) / (dur * 0.55f)), gone = smooth((t - dur + 4) / 4), ground = -0.98f;                // the dash is sent one block above the feet
        if (head - tailX < 0.2f) tailX = head - 0.2f;
        int rows = m.some(20, 10);
        for (int i = 0; i <= rows; i++) for (int k = 0; k <= 6; k++) {                        // the film
            float g = i / (float) rows, x = mix(tailX, head, g), side = k / 3f - 1, w = (0.45f + 0.55f * g) * (1 - gone) * (g > 0.9f ? 1 - (g - 0.9f) * 6 : 1);
            float ry = ground + 0.05f + 0.10f * (1 - side * side) + 0.05f * sin(x * 4 - t * 2 + k) * (1 - Math.abs(side)), z = side * w * (1 + 0.1f * sin(x * 3 + t));
            m.node(x, ry, z, 0.4f, 0.4f, silver(m, x, ry, z, 0.6f * cos(x * 4 - t * 2), 1, side * 0.9f, 1));
        }
        m.net(MOON, false, 7);
        for (int side = -1; side <= 1; side += 2) {                                             // the two bow waves, swept back like wings
            int c = m.some(14, 8);
            float nose = head + 0.5f, back = Math.max(tailX, head - 4.5f);
            for (int i = 0; i <= 3; i++) for (int k = 0; k <= c; k++) {
                float f = i / 3f, g = k / (float) c, x = mix(nose, back, g), arch = sin(PI * Math.min(1, 0.12f + g * 0.88f)), teeth = 0.8f + 0.35f * Math.abs(sin(g * 13 - t * 1.5f)) * (i == 3 ? 1 : 0);
                float z = side * (0.35f + 1.25f * g + 0.75f * f * f * arch), y = ground + 1.55f * f * arch * teeth * (1 - gone);
                m.node(x - 0.5f * f * f, y, z, 0.4f, 0.4f, silver(m, x, y, z, 0.35f + 0.3f * f, 0.55f - f, side * (1 - 0.4f * f), 1));
            }
            m.net(MOON, false, c + 1);
            for (int i = 0; i < 6; i++) { float g = frac(t * 0.13f + i / 6f + side * 0.08f), x = head - 4.2f * g; if (x > tailX - 0.5f) drop(m, x, ground + 0.6f + 1.3f * sin(PI * g), side * (1.0f + 1.6f * g), -0.3f, 0.2f - 0.4f * g, side * 0.2f, 0.13f * (1 - g) * (1 - gone), 1); }
        }
        for (int k = 0; k < 3; k++) {                                                         // speed lines at the knees
            float z = (k - 1) * 0.55f, y = ground + 0.45f + (k == 1 ? 0.5f : 0);
            m.streak(SPARK, true, Math.max(tailX, head - 3.5f), y, z, Math.min(3.8f, head - tailX), 0, 0, 0.07f, alpha(COOL, 0), alpha(WHITE, 0.9f * (1 - gone)));
        }
        if (t < 7) ripple(m, 0.4f, ground + 0.1f, 0, 0, 1, 0, 2.4f, t / 7, COOL);
        float stop = (t - dur * 0.55f) / (dur * 0.45f);
        if (stop > 0 && stop < 1) { crown(m, L, ground, 0, 1.3f, 1.2f, stop, 7, 3); splash(m, L, ground + 0.1f, 0, 2.0f, 1.2f, stop, 9, 0.11f, 5); }
    }

    // ================================================================== Silver Dome
    /** A water bell of mercury: it wells up to a knot over your head and pours down in wide sheets to a ring round your feet. */
    private void dome(MagicMesh m, float t, float dur, float r) {
        float shut = ease(t / 10), end = smooth((t - dur + 12) / 12), H = r * 1.3f;
        int sheets = 8, rows = m.some(14, 8);
        for (int s = 0; s < sheets; s++) {
            float a0 = TAU * s / sheets + t * 0.012f;
            for (int i = 0; i <= rows; i++) for (int k = 0; k <= 4; k++) {
                float g = mix(end, shut, i / (float) rows), side = k / 2f - 1, el = (1 - g) * PI / 2;                 // g 0 = the crown, 1 = the ground
                float wide = TAU / sheets * (0.07f + 0.22f * g * g * g + 0.035f * sin(g * 14 - t * 0.55f + s * 2)), a = a0 + side * wide;
                float q = r * (float) Math.pow(Math.max(0, cos(el)), 0.8f) * (1 + 0.035f * sin(g * 17 - t * 0.7f + s) + 0.03f * (1 - side * side)), y = H * sin(el) + 0.05f;
                float ripple = 0.55f * cos(g * 17 - t * 0.7f + s);
                float x = cos(a) * q, z = sin(a) * q;
                m.node(x, y, z, 0.4f, 0.4f, silver(m, x, y, z, cos(a + side * 0.55f) * cos(el), sin(el) + ripple * 0.7f, sin(a + side * 0.55f) * cos(el), 1));
            }
            m.net(MOON, false, 5);
            float a = a0 + TAU / sheets / 2;
            if (shut > 0.9f && end < 0.1f) {
                float g = frac(t * 0.05f + s * 0.37f), el = (1 - g) * PI / 2, q = r * (float) Math.pow(cos(el), 0.8f);
                drop(m, cos(a) * q, H * sin(el) + 0.05f, sin(a) * q, cos(a) * 0.2f, -0.35f, sin(a) * 0.2f, 0.11f * sin(PI * g), 1);
            }
        }
        float k = 1 - end;
        ring(m, 0, 0.1f, 0, 0, 1, 0, r * 1.04f * shut, 0.14f * k, 0.03f, t, 38, 6);
        bead(m, 0, H + 0.15f + 0.08f * sin(t * 0.3f), 0, 0.34f * k, t * 0.08f);
        ring(m, 0, H + 0.02f, 0, 0, 1, 0, 0.55f * k, 0.07f * k, 0.1f, t, 16, 5);
        if (t < 14) { ripple(m, 0, 0.12f, 0, 0, 1, 0, r * 1.7f, t / 14, COOL); splash(m, 0, 0.1f, 0, r * 1.4f, 1.0f, t / 14, 13, 0.11f, 3); }
        if (end > 0) splash(m, 0, 0.3f, 0, r * 1.5f, 0.8f, end, 14, 0.13f, 6);
        float g = frac(t * 0.025f);
        if (g < 0.3f && end < 0.1f) { float el = (1 - g / 0.3f) * PI / 2; m.sprite(SPARK, true, -r * cos(el) * 0.9f, H * sin(el), -r * cos(el) * 0.45f, 0.5f * sin(PI * g / 0.3f), 0.3f, GLINT); }
    }

    // ================================================================== Silver Shackles
    /** Two ropes of mercury snake to the target, close into three thick cuffs and set hard, staked to the ground with four chains. */
    private void shackles(MagicMesh m, float t, float dur, float L) {
        float reach = ease(t / 4.5f), back = smooth((t - 8) / 7), end = smooth((t - dur + 7) / 7);
        if (back < 1) for (int s = 0; s < 2; s++) {
            int n = 18;
            for (int i = 0; i < n; i++) {
                float g = mix(back, reach, i / (float) (n - 1)), side = s == 0 ? 1 : -1, x = 0.7f + (L - 0.7f) * g;
                X[i] = x; Z[i] = side * (1.9f * sin(PI * g) + 0.22f * sin(g * 17 - t * 1.6f)); Y[i] = -0.35f * (1 - g) + 0.25f * sin(g * 14 - t * 1.4f + s * 2) * (1 - g * 0.5f); W[i] = 0.13f * (0.6f + 0.4f * sin(g * 23 - t * 2)) * sin(PI * Math.min(0.95f, 0.08f + i / (float) n * 0.9f)) + 0.004f;
            }
            metal(m, n, 5, 1);
            drop(m, X[n - 1], Y[n - 1], Z[n - 1], 0.3f, 0, 0, 0.2f * (1 - back), 1);
        }
        for (int k = 0; k < 3; k++) {                                                           // the cuffs: wide and liquid first, then small and hard
            float born = 3.5f + k * 1.6f, a = clamp((t - born) / 4), y = k == 0 ? 0.7f : k == 1 ? -0.1f : -0.85f;
            if (t < born || end >= 1) continue;
            float tight = ease(a), R = mix(1.7f, k == 0 ? 0.7f : k == 1 ? 0.64f : 0.56f, tight) * (1 + 0.5f * end);
            if (a < 0.75f) ring(m, L, y, 0, 0.12f * sin(k * 3f), 1, 0.12f * cos(k * 3f), R, 0.14f * (1 - a * 0.6f), 0.1f * (1 - a), t * 2 + k, 30, 6);
            else { PaintFigure.rest(); CUFF.draw(m, L, y - end * end * 0.5f, 0, R / 9.2f * (1 - end), k * 0.5f + 0.2f, k == 1 ? -0.24f : 0.22f, -99, 99, 0.1f, WHITE); }
            if (a >= 0.75f && t < born + 8) { float h = (t - born - 3) / 5; ripple(m, L, y, 0, 0, 1, 0, 1.8f, h, GLINT); flash(m, L, y, 0, 1.0f, 1 - clamp(h)); }
        }
        float over = ease((t - 4) / 7) * (1 - end);
        if (over > 0.02f) {
            for (int k = 0; k < 4; k++) {
                float a = TAU * k / 4 + 0.2f, c = cos(a), s = sin(a);
                for (int i = 0; i < 9; i++) { float g = over * i / 8f, q = 1.55f * (1 - g * g) + 0.7f * sin(PI * g) + 0.1f, tw = a + g * 1.4f; X[i] = L + cos(tw) * q; Z[i] = sin(tw) * q; Y[i] = -0.95f + 3.6f * (float) Math.pow(g, 0.8f); W[i] = (0.2f - 0.1f * g) * (1 + 0.35f * sin(g * 17 - t * 1.2f + k)) * (1 - end); }
                metal(m, 9, 5, 1);
            }
            float knot = ease((t - 11) / 4) * (1 - end);
            bead(m, L, 2.75f, 0, 0.42f * knot, t * 0.1f);
            if (t > 11 && t < 20) flash(m, L, 2.75f, 0, 1.6f, 1 - clamp((t - 11) / 9));
        }
        float stake = ease((t - 7) / 5) * (1 - end);
        if (stake > 0.02f) for (int k = 0; k < 4; k++) {
            float a = TAU * k / 4 + 0.7f, c = cos(a), s = sin(a), y0 = k % 2 == 0 ? 0.42f : -0.12f;
            float px = L + c * 2.0f, pz = s * 2.0f;
            for (int i = 0; i < 2; i++) { float g = i; X[i] = L + c * mix(0.6f, 2.0f * stake, g); Y[i] = mix(y0, mix(y0, -0.95f, stake), g); Z[i] = s * mix(0.6f, 2.0f * stake, g); }
            X[2] = X[1]; Y[2] = Y[1]; Z[2] = Z[1];
            chain(m, 2, 0.85f * stake, 8, 0xFF2A3248, 0xFFC4D0EA, 0xFFFFFFFF, frac(t * 0.03f + k * 0.25f), 0, 1);
            point3(m, px, -0.3f, pz, c * 0.12f, -0.75f, s * 0.12f, 0.16f * stake, 0.1f * stake, 0.25f, 1, 5, 0.3f, 0xFF2A3248, 0xFFF0F6FF, 1);
            if (stake < 0.99f || t < 16) splash(m, px, -0.95f, pz, 0.6f, 0.4f, clamp((t - 11) / 7), 4, 0.07f, k);
        }
        pool(m, L, -0.99f, 0, 1.5f * ease((t - 4) / 8) * (1 - end), 0.05f, t, 3, 24);
        if (end > 0) splash(m, L, 0, 0, 1.6f, 0.9f, end, 8, 0.12f, 4);
    }

    // ================================================================== Silver Wave
    /** A breaking wave: a tall curling fan of mercury rolls out over the cone and falls on its face. */
    private void wave(MagicMesh m, float t, float dur, float L) {
        float run = ease(t / (dur * 0.62f)), end = smooth((t - dur * 0.6f) / (dur * 0.4f)), R = 1.6f + (L - 1.6f) * run, ground = -1.62f;
        float H = 2.5f * sin(PI * clamp(0.14f + run * 0.56f)) * (1 - end) * smooth(t / 2 + 0.3f);
        int cols = m.some(34, 16), rows = 9;
        for (int i = 0; i <= rows; i++) for (int k = 0; k <= cols; k++) {
            float f = i / (float) rows, side = k / (float) cols * 2 - 1, a = side * 0.92f, fade = 1 - side * side * side * side * 0.75f, ragged = 1 + 0.16f * sin(side * 13 + t * 0.7f) + 0.1f * sin(side * 23 - t);
            // back foot -> up the back -> over the crest -> the lip hanging in front
            float q, h, nx, ny;
            if (f < 0.6f) { float u = f / 0.6f; q = R - 2.2f * (1 - u) * (1 - u) - 0.1f; h = H * u * u * (3 - 2 * u) * fade; nx = -0.8f * sin(PI * u); ny = 1; }
            else { float u = (f - 0.6f) / 0.4f, c = u * 3.3f; q = R - 0.1f + 0.95f * sin(c) * fade * (0.4f + 0.6f * run); h = H * fade * ragged * (1 - 0.3f * (1 - cos(c))); nx = sin(c); ny = cos(c); }
            float x = cos(a) * q, z = sin(a) * q, y = ground + 0.04f + Math.max(0, h), rib = 0.8f * sin(side * 19 + f * 3 - t * 0.6f);
            m.node(x, y, z, 0.4f, 0.4f, f > 0.93f ? blend(silver(m, x, y, z, cos(a) * nx, ny, sin(a) * nx, 1), WHITE, 0.55f) : silver(m, x, y, z, cos(a) * nx - sin(a) * rib, ny, sin(a) * nx + cos(a) * rib, 1));
        }
        m.net(MOON, false, cols + 1);
        if (H > 0.2f) {                                                                         // the rolled edge along the top
            for (int k = 0; k <= 24; k++) {
                float side = k / 12f - 1, a = side * 0.92f, fade = 1 - side * side * side * side * 0.75f, ragged = 1 + 0.16f * sin(side * 13 + t * 0.7f) + 0.1f * sin(side * 23 - t), q = R - 0.12f;
                X[k] = cos(a) * q; Y[k] = ground + 0.1f + H * fade * ragged; Z[k] = sin(a) * q; W[k] = (0.08f + 0.17f * fade * (1 + 0.5f * sin(k * 2.1f - t))) * (1 - end);
            }
            metal(m, 25, 6, 1);
        }
        for (int i = 0, n = m.some(18, 8); i < n; i++) {                                         // the lip breaks into drops
            float side = i / 17f * 2 - 1, a = side * 0.92f, g = frac(t * 0.12f + rnd(i, 3)), q = R + 0.5f + 1.3f * g, x = cos(a) * q, z = sin(a) * q;
            if (run > 0.25f) drop(m, x, Math.max(ground + 0.1f, ground + H * (0.8f + 0.5f * rnd(i, 4)) * (1 - g * g)), z, cos(a) * 0.3f, -0.3f * g, sin(a) * 0.3f, 0.16f * (1 - 0.5f * g) * (1 - end), 1);
        }
        int c2 = m.some(24, 12);
        for (int i = 0; i <= 3; i++) for (int k = 0; k <= c2; k++) {                            // the film it leaves behind
            float f = i / 3f, side = k / (float) c2 * 2 - 1, a = side * 0.9f, q = mix(1.0f + (R - 1) * end * 0.8f, R - 2.1f, f) , x = cos(a) * Math.max(0.8f, q), z = sin(a) * Math.max(0.8f, q), y = ground + 0.05f + 0.06f * sin(q * 4 - t + k);
            m.node(x, y, z, 0.4f, 0.4f, silver(m, x, y, z, 0.6f * cos(q * 4 - t + k), 1, 0.3f * sin(k * 2f), 1 - end));
        }
        m.net(MOON, false, c2 + 1);
    }

    // ================================================================== Toxic Quicksilver
    /** One fat heavy drop, swollen with poison, sagging as it flies and leaving a sick trail. */
    private void venomDrop(MagicMesh m, float t, float dur, float L) {
        float form = ease(t / 3), x = 1.5f + 1.6f * Math.max(0, t - 2), gone = smooth((t - dur + 4) / 4), R = 0.98f * form * (1 - gone), oz = -1.35f * beside(x, L), oy = 0.35f * beside(x, L);
        if (R > 0.03f) {
            int rows = 9, cols = m.some(14, 8);
            for (int i = 0; i <= rows; i++) for (int k = 0; k <= cols; k++) {
                float a = PI * i / rows, b = TAU * (k % cols) / cols, c = cos(a), s = sin(a), wob = 1 + 0.13f * sin(b * 3 + t * 0.9f) * s + 0.1f * sin(a * 4 - t * 0.8f + b);
                float along = c * (c < 0 ? 1.9f : 1.0f), ny = s * sin(b), nz = s * cos(b), px = x + along * R * wob, py = ny * R * wob, pz = nz * R * wob;
                py += oy; pz += oz;
                int col = silver(m, px, py, pz, c, ny, nz, 1);
                float vein = sin(b * 2 + a * 3 - t * 0.6f) * sin(a * 2 + b + t * 0.3f);                  // poison swirling inside
                if (vein > 0.25f) col = blend(col, vein > 0.6f ? VENOM : BRUISE, 0.75f);
                m.node(px, py, pz, 0.4f, 0.4f, col);
            }
            m.net(MOON, false, cols + 1);
            m.sprite(SPARK, true, x + 0.5f * R, oy + R * 0.7f, oz - 0.3f * R, R * 0.9f, 0.2f, alpha(WHITE, 0.8f));
            m.halo(x, oy, oz, 0.8f, 1.5f * R, alpha(VENOM, 0.35f));
        }
        float coil = Math.min(x - 1.5f, 7);
        if (coil > 1 && gone < 1) for (int k = 0; k < 2; k++) {                               // two fat threads that coil after it
            for (int i = 0; i < 18; i++) { float g = i / 17f, px = x - 0.8f - coil * (1 - g), a = px * 1.1f - t * 0.9f + k * PI, q = 1.15f - 0.6f * g; X[i] = Math.max(0.6f, px); Y[i] = 0.35f * beside(px, L) + sin(a) * q; Z[i] = -1.35f * beside(px, L) + cos(a) * q; W[i] = (0.02f + 0.17f * g * g) * (1 - gone) + 0.004f; }
            metal(m, 18, 5, 1);
        }
        for (int k = 0; k < 4; k++) {                                                        // what it leaves at your shoulders
            float a = (t - 2 - k) / (dur - 4 - k), side = k % 2 == 0 ? 1 : -1;
            if (a > 0 && a < 1 && k < 2) FlowSoft.puff(m, 1.0f + k * 0.4f, 0.1f + 0.7f * a, side * (1.5f + 0.5f * a), 0.2f + 0.25f * a, 0xFF2A1240, 0xFF6FC24A, 0.55f * sin(PI * a), k + 4, t);
            drip(m, 1.4f, 0.3f * (k / 2), side * 1.6f, t - 3 - k, k, 0.16f);
        }
        for (int k = 0; k < 9; k++) {                                                        // drips it sheds
            float born = 3 + k * 2.1f, a = (t - born) / 9; if (a <= 0 || a >= 1) continue;
            float bx = 1.5f + 1.6f * (born - 2) - 0.8f; if (bx > L) continue;
            drop(m, bx + a, (rnd(k, 1) - 0.5f) * 0.8f - 2.0f * a * a, (rnd(k, 2) - 0.5f) * 1.2f, 0.1f, -0.35f * a, 0, 0.17f * (1 - a), 1);
            if (k % 2 == 0) FlowSoft.puff(m, bx, 0.2f + a * 0.6f, (rnd(k, 3) - 0.5f) * 0.8f, 0.3f + 0.6f * a, 0xFF2A1240, k % 4 == 0 ? 0xFF6FC24A : 0xFF8A4AB0, 0.6f * (1 - a), k, t);
        }
        if (t < 8) { float c = t / 8; ring(m, 1.5f, 0, 0, 1, 0, 0, 0.5f + 1.2f * ease(c), 0.10f * (1 - c), 0.1f, t, 26, 5); ripple(m, 1.5f, 0, 0, 1, 0, 0, 2.0f, c, VENOM); }
        for (int k = 1; k <= 3; k++) { float at = 6.5f * k, a = (t - 2 - at / 1.6f) / 9; if (a > 0 && a < 1 && at < L) ripple(m, at, 0, 0, 1, 0, 0, 3.0f, a, k % 2 == 0 ? 0xFFB070D8 : VENOM); }
    }

    /** The drop sinks into the wound: it clings in fat lumps, bubbles of venom swell off it and run down. */
    private void lodged(MagicMesh m, float t, float e, float p) {
        float hit = ease(t / 3), left = 1 - smooth((e - 0.7f) / 0.3f);
        FlowWet.dye(0xFF2A1745, 0xFF7FCB55, 0xFFF0FFD8);
        for (int k = 0; k < 7; k++) {                                                        // clinging lumps that slide down
            float a = k * 2.39996f, y = 0.55f - 0.22f * k + 0.3f * rnd(k, 1) - 0.8f * e * e, q = 0.55f * p * hit;
            float x = cos(a) * q, z = sin(a) * q;
            drop(m, x, Math.max(-0.85f, y), z, 0, 0.3f, 0, (0.22f + 0.14f * rnd(k, 2)) * p * left * hit, 1);
            if (k % 2 == 0) FlowWet.glob(m, x * 1.25f, Math.max(-0.85f, y - 0.25f - 0.5f * e), z * 1.25f, 0, -1, 0, 0.14f * p * left, 0.8f, t, k, 8, 1);
        }
        for (int k = 0; k < 9; k++) {                                                        // bubbles of venom rising off the wound
            float g = frac(e * 1.6f + k / 9f), a = k * 1.7f, q = p * (0.5f + 0.9f * g);
            if (e * 1.6f + k / 9f < 1.7f && e > 0.05f) FlowWet.glob(m, cos(a) * q, -0.2f + 2.6f * p * g, sin(a) * q, 0, 1, 0, 0.17f * p * sin(PI * Math.min(0.95f, g + 0.05f)), 0.1f, t, k, 8, 1);
        }
        crown(m, 0, -0.98f, 0, 1.4f * p, 0.7f * p, clamp(e * 1.4f), 6, 5);
        pool(m, 0, -0.99f, 0, 1.6f * p * hit * left, 0.06f, t, 3, 24);
        float v = clamp(e * 1.2f);
        for (int i = 0; i < 4; i++) { float a = i * 1.6f + 1; FlowSoft.puff(m, cos(a) * p * v, 0.2f + 1.4f * p * v + 0.15f * i, sin(a) * p * v, p * (0.4f + 0.5f * v), 0xFF21103A, i % 2 == 0 ? 0xFF6FC24A : 0xFF7A3AA0, 0.7f * sin(PI * v), i + 2, t); }
        ripple(m, 0, 0, 0, m.eye(0), m.eye(1), m.eye(2), 2.4f * p, e * 2, VENOM);
        flash(m, 0, 0, 0, 1.2f * p, 1 - clamp(e * 4));
    }

    // ================================================================== Liquid Metal Tide
    /** The height of the tide at x (the front at f) and across. */
    private static float swell(float x, float z, float f, float t) {
        float d = f - x + 0.35f * sin(z * 1.9f + t * 0.3f) + 0.2f * sin(z * 4.1f - t * 0.5f);
        if (d < 0) return 0;
        float bore = 2.25f * (float) Math.exp(-sq((d - 0.8f) / 0.75f)), second = 1.0f * (float) Math.exp(-sq((d - 3.4f) / 0.9f)), third = 0.6f * (float) Math.exp(-sq((d - 6.0f) / 1.0f));
        return bore * (0.85f + 0.25f * sin(z * 2.7f - t * 0.6f)) + second * (0.8f + 0.3f * cos(z * 2.1f + t * 0.4f)) + third + 0.12f * smooth(d);
    }

    /** A flood six blocks wide shoves forward in three fat rollers and drains away behind them. */
    private void tide(MagicMesh m, float t, float dur, float L) {
        float f = 1.4f + (L - 0.4f) * ease(t / (dur * 0.42f)), end = smooth((t - dur * 0.55f) / (dur * 0.45f)), ground = -1.62f;
        float from = mix(0.6f, f - 1.5f, end), up = (1 - end) * smooth(t / 2.5f + 0.25f);
        int rows = m.some(26, 14), cols = m.some(18, 10);
        for (int i = 0; i <= rows; i++) for (int k = 0; k <= cols; k++) {
            float g = i / (float) rows, x = mix(from, f + 0.25f, g), side = k / (float) cols * 2 - 1, z = side * 3.0f * (0.75f + 0.25f * smooth(x / 4f)), edge = 1 - side * side * side * side * side * side;
            float h = swell(x, z, f, t) * edge * up, hx = swell(x + 0.2f, z, f, t) * edge * up, hz = swell(x, z + 0.2f, f, t) * edge * up, y = ground + 0.04f + h;
            float nx = -(hx - h) * 2.6f + 0.12f * sin(x * 2 - t * 0.7f + z), nz = -(hz - h) * 2.6f + side * side * side * 1.2f + 0.1f * cos(z * 3 + x);
            m.node(x, y, z, 0.4f, 0.4f, blend(silver(m, x, y, z, nx, 1, nz, 1), 0xFF76829F, 0.45f * (1 - clamp(h))));
        }
        m.net(MOON, false, cols + 1);
        for (int i = 0, n = m.some(12, 6); i < n; i++) {                                        // what the front throws up
            float z = (rnd(i, 1) - 0.5f) * 6, g = frac(t * 0.1f + rnd(i, 2)), x = f - 0.8f + 1.8f * g;
            drop(m, x, ground + 1.5f + 1.5f * sin(PI * g) * rnd(i, 3) - 1.2f * g * g, z, 0.35f, 0.3f - 0.7f * g, z * 0.02f, (0.09f + 0.13f * rnd(i, 4)) * up, 1);
        }
        for (int s = -1; s <= 1; s += 2) {                                                     // the flood breaks up and over on both sides of you
            float h = span(t, 0, 4, 8, 17);
            if (h < 0.05f) continue;
            int c = m.some(14, 8);
            for (int i = 0; i <= 4; i++) for (int k = 0; k <= c; k++) {
                float u = i / 4f, g = k / (float) c, x = 0.3f + 5.2f * g, arch = sin(PI * (0.08f + 0.84f * g)), ragged = i == 4 ? 0.75f + 0.45f * Math.abs(sin(g * 11 - t * 1.3f)) : 1;
                float z = s * (1.6f + 0.6f * g + 1.3f * u * u * arch), y = ground + 0.1f + 2.7f * h * u * arch * ragged;
                m.node(x, y, z, 0.4f, 0.4f, i == 4 ? blend(silver(m, x, y, z, 0, 1, s, 1), WHITE, 0.5f) : silver(m, x, y, z, 0.4f * sin(g * 14 - t), 0.7f - u, s * (0.8f + 0.3f * cos(g * 14 - t)), 1));
            }
            m.net(MOON, false, c + 1);
            for (int i = 0; i < 3; i++) { float g = frac(t * 0.09f + i * 0.33f + s * 0.1f); drop(m, 0.8f + 4 * g, ground + 1 + 2.4f * h * sin(PI * g), s * (2.6f + g), 0.3f, 0.3f - 0.6f * g, s * 0.1f, 0.15f * h, 1); }
        }
        if (t < 8) ripple(m, 1.0f, ground + 0.1f, 0, 0, 1, 0, 3.5f, t / 8, COOL);
        float stop = (t - dur * 0.4f) / (dur * 0.35f);
        if (stop > 0 && stop < 1) splash(m, L, ground + 1.0f, 0, 3.2f, 1.6f, stop, 10, 0.2f, 8);
    }

    // ================================================================== Mercury Vortex
    /** A whirlpool: a ridged dish of mercury that turns, three arms winding into its eye and everything sliding down them; it ends in a spout. */
    private void vortex(MagicMesh m, float t, float dur, float r) {
        float come = ease(t / 6), end = smooth((t - dur + 8) / 8), R = r * come * (1 - 0.8f * end), turn = t * 0.34f;
        if (R > 0.2f) {
            int rows = m.some(10, 6), cols = m.some(45, 24);
            for (int i = 0; i <= rows; i++) for (int k = 0; k <= cols; k++) {
                float f = i / (float) rows, a = TAU * (k % cols) / cols, w = a * 3 + f * 9 + turn * 3, ridge = sin(w), q = R * (0.07f + 0.93f * f);
                float y = 0.04f + (1 - end) * (1.7f * f * f * (f > 0.94f ? 1 - (f - 0.94f) * 9 : 1) + 0.24f * ridge * sin(PI * Math.min(1, f * 1.05f))), x = cos(a) * q, z = sin(a) * q, s = cos(w) * 1.1f;
                int c = silver(m, x, y, z, -cos(a) * (1.1f * f) - sin(a) * s, 1, -sin(a) * (1.1f * f) + cos(a) * s, 1);
                m.node(x, y, z, 0.4f, 0.4f, f < 0.12f ? blend(c, DEEP, 0.9f) : ridge < -0.55f ? blend(c, DEEP, 0.55f) : c);
            }
            m.net(MOON, false, cols + 1);
        }
        for (int k = 0; k < 3; k++) {                                                        // the arms that drag inward
            for (int i = 0; i < 18; i++) {
                float g = i / 17f, a = TAU * k / 3 - turn + g * 4.3f, q = R * (1.04f - 0.95f * g);
                X[i] = cos(a) * q; Z[i] = sin(a) * q; Y[i] = 0.2f + (1 - end) * 1.6f * sq(q / Math.max(0.1f, R)) + 0.5f * sin(PI * g); W[i] = (0.03f + 0.2f * sin(PI * Math.min(0.97f, 0.05f + g * 0.9f))) * (1 - end) + 0.004f;
            }
            metal(m, 18, 6, 1);
        }
        for (int i = 0, n = m.some(16, 8); i < n; i++) {
            float g = frac(t * 0.065f + rnd(i, 1)), a = i * 2.39996f - turn * (0.6f + g), q = R * 1.25f * (1 - g);
            drop(m, cos(a) * q, 0.5f + 1.0f * sin(PI * g) * rnd(i, 2), sin(a) * q, sin(a) * 0.3f + cos(a) * 0.15f, -0.1f, -cos(a) * 0.3f + sin(a) * 0.15f, 0.14f * sin(PI * g) * (1 - end), 1);
        }
        float spout = span(t, dur - 10, dur - 5, dur - 3, dur);
        float idle = 0.45f * come * (1 - end);
        for (int i = 0; i < 10; i++) { float g = i / 9f; X[i] = 0.18f * sin(g * 7 + turn * 3) * g; Z[i] = 0.18f * cos(g * 7 + turn * 3) * g; Y[i] = 0.02f + (idle + 3.4f * spout) * g; W[i] = (0.42f * sq(1 - g) + (i == 8 ? 0.16f : 0.07f)) * Math.min(1, come * (i == 9 ? 0.1f : 1)) * (1 - smooth((t - dur + 3) / 3)) + 0.004f; }
        metal(m, 10, 7, 1);
        if (spout > 0.3f) splash(m, 0, 3.3f * spout, 0, 2.0f, 0.8f, clamp((t - dur + 7) / 7), 10, 0.16f, 4);
        ripple(m, 0, 0.2f, 0, 0, 1, 0, r * 1.3f, 1 - frac(t / 11) * 0.98f - 0.01f, alpha(COOL, 0.7f * (1 - end)));
    }

    // ================================================================== Silver Wing Barrage
    /** The eagle's wings spread behind you, beat once, and five feathered javelins arc in from their tips. */
    private void barrage(MagicMesh m, float t, float dur, float L) {
        float open = ease(t / 4), shut = smooth((t - dur + 5) / 5), beat = t < 4 ? 0.85f : mix(0.85f, -0.5f, ease((t - 4) / 4)) + 0.5f * smooth((t - 9) / 8);
        float s = 0.105f * (0.3f + 0.7f * open) * (1 - shut);
        if (s > 0.008f) {
            PaintFigure.rest();
            PaintFigure.bend(1, 0, -0.1f, beat); PaintFigure.bend(2, 0, 0.3f * Math.max(0, -beat), 0.35f * beat);
            PaintFigure.bend(3, 0, 0.1f, -beat); PaintFigure.bend(4, 0, -0.3f * Math.max(0, -beat), -0.35f * beat);
            WINGS.draw(m, -0.6f, 0.15f, 0, s, PI / 2, -0.5f, -99, 99, 0.1f, WHITE);
        }
        if (open < 1) for (int side = -1; side <= 1; side += 2) for (int i = 0; i < 4; i++) drop(m, -0.2f, 0.2f + 0.3f * i * open, side * (0.5f + i * 0.75f) * open + side * 0.4f, 0, 0.2f, side * 0.3f, 0.13f * (1 - open), 1);
        for (int k = 0; k < 5; k++) {
            float side = k == 0 ? 0 : (k % 2 == 0 ? 1 : -1), wide = k == 0 ? 0 : k < 3 ? 2.1f : 3.3f, ox = 0.2f, oy = k == 0 ? 2.1f : k < 3 ? 1.35f : 0.7f, oz = side * wide;
            float go = 4 + k * 0.7f, land = go + Math.max(3, L / 1.8f), f = clamp((t - go) / (land - go)), born = ease((t - 1 - k * 0.5f) / 3);
            if (born <= 0.02f) continue;
            float g = f * f * 0.45f + f * 0.55f, x = mix(ox, L, g), y = oy * (1 - g) * (1 + 0.5f * g), z = oz * (1 - g) * (1 + 0.8f * g);
            float g2 = Math.max(0, g - 0.04f), dx = (L - ox) * 0.04f, dy = y - oy * (1 - g2) * (1 + 0.5f * g2), dz = z - oz * (1 - g2) * (1 + 0.8f * g2);
            if (f <= 0) { dx = 1; dy = -0.05f; dz = -side * 0.12f; }
            float l = len(dx, dy, dz); dx /= l; dy /= l; dz /= l;
            float sz = 0.058f * born * (1 - smooth((t - land - 1) / 4));
            aim(m, QUILL, x - dx * 20 * sz, y - dy * 20 * sz, z - dz * 20 * sz, dx, dy, dz, sz, 0.7f * side + t * 0.15f);
            if (f > 0 && f < 1) {
                for (int i = 0; i < 9; i++) { float u = Math.max(0, g - 0.3f * (1 - i / 8f)); X[i] = mix(ox, L, u) - dx * 1.1f; Y[i] = oy * (1 - u) * (1 + 0.5f * u) - dy * 1.1f; Z[i] = oz * (1 - u) * (1 + 0.8f * u) - dz * 1.1f; W[i] = 0.10f * sq(i / 8f) + 0.004f; }
                metal(m, 9, 5, 1);
                m.sprite(SPARK, true, x + dx * 0.6f, y + dy * 0.6f, z + dz * 0.6f, 0.26f, t + k, alpha(blend(WHITE, VENOM, 0.25f), 0.9f));
            }
        }
        float h = (t - 4) / 7;
        if (h > 0 && h < 1) { ripple(m, -0.2f, 0.3f, 0, 1, 0, 0, 4.2f, h, PALE); flash(m, 0.4f, 1.8f, 0, 1.2f, 1 - clamp(h * 2)); }
    }

    /** Where a javelin strikes, two wings of silver feathers spring open and poison spits. */
    private void wingClap(MagicMesh m, float t, float e, float p) {
        axes(m.eye(0), 0, m.eye(2)); float ax = F[3], az = F[5], fx = F[0], fz = F[2];
        float open = ease(t / 4), left = 1 - smooth((e - 0.65f) / 0.35f);
        for (int side = -1; side <= 1; side += 2) for (int i = 0; i < 6; i++) {
            float a = mix(1.45f, -0.35f + i * 0.33f, open), l = p * (1.2f + 0.33f * i) * (0.4f + 0.6f * open) * left;
            float ux = ax * side * cos(a), uy = sin(a), uz = az * side * cos(a), w = 0.17f * p * left;
            float wx = -ax * side * sin(a) * w, wy = cos(a) * w, wz = -az * side * sin(a) * w;
            float ox = ax * side * 0.25f * p + fx * 0.04f * i, oz = az * side * 0.25f * p + fz * 0.04f * i;
            feather(m, ox, 0.1f - 0.5f * e * e, oz, ux * l, uy * l - 0.6f * e * e, uz * l, wx, wy, wz, 1);
        }
        bead(m, 0, 0.1f, 0, 0.35f * p * left, t * 0.2f);
        splash(m, 0, 0.1f, 0, 1.6f * p, 1.0f * p, e, 8, 0.09f * p, 2);
        for (int i = 0; i < 6; i++) { float a = i * PI / 3, q = 1.6f * p * ease(e); m.sprite(SPARK, true, cos(a) * q, 0.1f + sin(a * 2) * 0.5f * p, sin(a) * q, 0.24f * p * (1 - e), t, alpha(VENOM, 0.9f)); }
        ripple(m, 0, -0.9f, 0, 0, 1, 0, 2.6f * p, e, COOL);
        flash(m, 0, 0.1f, 0, 1.3f * p, 1 - clamp(e * 3));
    }
}
