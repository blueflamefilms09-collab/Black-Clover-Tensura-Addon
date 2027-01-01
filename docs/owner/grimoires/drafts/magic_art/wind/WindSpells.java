package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * Wind Magic: pale green-white wind with a dark teal body, solid crescent blades, funnels, and blocky wind creations (bow, hawk, ark, swords, halberd, spirits).
 * Casts look along +x from the hand (ground 1.5 below), areas lie on y 0 round the middle.
 */
final class WindSpells extends MagicArt {
    private static final String[] PAGES = {"kamaitachi", "spirit_storm", "towering_tornado", "slicing_wind_emperor", "spirit_of_zephyr", "slicing_wind_emperor_wintry_wind", "tornado_fang", "sylphs_breath",
        "spirits_hushed_dance", "liable_tempest", "gale_white_bow", "swift_white_hawk", "heavenly_wind_ark", "wind_blades_shower", "spirit_of_boreas", "spirit_of_euros", "spirit_of_notos", "saint_spirit_of_zephyr"};
    private static final float PI = (float) Math.PI, TAU = PI * 2;
    private static final int EDGE = 0xFFF6FFF9, PALE = 0xFFC4F6DC, MINT = 0xFF74E2AE, GREEN = 0xFF2FB07E, DEEP = 0xFF146650, DARK = 0xFF0A3C32;
    private static final int IEDGE = 0xFFF6FDFF, IPALE = 0xFFBCE4F8, ICE = 0xFF66AEE0, IDEEP = 0xFF27609A;
    private static final int YEDGE = 0xFFFDFFE0, YPALE = 0xFFE2F57C, YMID = 0xFF92C22E, YDEEP = 0xFF47701A;
    private static final int KIT = NAMES.length - 1;
    private static final PaintFigure BOW = new PaintFigure("wind_bow", KIT), HAWK = new PaintFigure("wind_hawk", KIT), ARK = new PaintFigure("wind_ark", KIT), SWORD = new PaintFigure("wind_sword", KIT),
        ZEPHYR = new PaintFigure("wind_zephyr", KIT), HALBERD = new PaintFigure("wind_halberd", KIT), SYLPH = new PaintFigure("wind_sylph", KIT), SISTER = new PaintFigure("wind_sister", KIT);
    /** The points of the next strip: place, half width, how much is left. */
    private static final float[] SX = new float[48], SY = new float[48], SZ = new float[48], SW = new float[48], SA = new float[48];
    private static final float[] G = new float[10];

    @Override String[] pages() { return PAGES; }

    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        switch (spell) {
            case 0 -> kamaitachi(m, t, dur, len, p);
            case 3 -> emperor(m, t, dur, len, p);
            case 5 -> wintry(m, t, dur, len, p);
            case 6 -> fang(m, t, dur, len, p);
            case 7 -> breath(m, t, dur, len, p);
            case 10 -> bow(m, t, dur, len, p);
            case 11 -> hawk(m, t, dur, len, p);
            case 12 -> ark(m, t, dur, len, p);
            case 15 -> euros(m, t, dur, len, p);
            default -> { return false; }
        }
        return true;
    }

    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        switch (spell) {
            case 1 -> storm(m, t, dur, r);
            case 2 -> tower(m, t, dur, r);
            case 4 -> zephyr(m, t, dur, r);
            case 8 -> dance(m, t, dur, r);
            case 9 -> tempest(m, t, dur, r);
            case 13 -> shower(m, t, dur, r);
            case 14 -> boreas(m, t, dur, r);
            case 16 -> notos(m, t, dur, r);
            case 17 -> saint(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }

    // ------------------------------------------------------------------ the wind itself
    private static float env(float t, float in, float dur, float out) { return smooth(t / in) * (1 - smooth((t - dur + out) / out)); }

    private static void set(int i, float x, float y, float z, float w, float a) { SX[i] = x; SY[i] = y; SZ[i] = z; SW[i] = w; SA[i] = a; }

    /**
     * A band of wind through the first n points: a clear edge, a body, a lit edge. {@code mode} 0 its width stands upright (walls of a funnel),
     * 1 turned to the eye, 2 flat on the ground away from the middle.
     */
    private static void strip(MagicMesh m, int n, int mode, int dark, int body, int lit, float left) {
        if (left < 0.03f) return;
        for (int i = 0; i < n; i++) {
            float wx = 0, wy = 1, wz = 0;
            if (mode == 1) {
                int a = Math.max(0, i - 1), b = Math.min(n - 1, i + 1); float dx = SX[b] - SX[a], dy = SY[b] - SY[a], dz = SZ[b] - SZ[a];
                m.facing(SX[i], SY[i], SZ[i], G);
                wx = dy * G[2] - dz * G[1]; wy = dz * G[0] - dx * G[2]; wz = dx * G[1] - dy * G[0];
                float l = Math.max(1e-5f, len(wx, wy, wz)); wx /= l; wy /= l; wz /= l;
            } else if (mode == 2) { float l = Math.max(1e-4f, len(SX[i], 0, SZ[i])); wx = SX[i] / l; wy = 0; wz = SZ[i] / l; }
            float w = SW[i], a = left * SA[i];
            m.node(SX[i] - wx * w, SY[i] - wy * w, SZ[i] - wz * w, .5f, .5f, alpha(dark, a * 0.05f));
            m.node(SX[i] - wx * w * 0.2f, SY[i] - wy * w * 0.2f, SZ[i] - wz * w * 0.2f, .5f, .5f, alpha(dark, a * 0.9f));
            m.node(SX[i] + wx * w * 0.55f, SY[i] + wy * w * 0.55f, SZ[i] + wz * w * 0.55f, .5f, .5f, alpha(body, a));
            m.node(SX[i] + wx * w, SY[i] + wy * w, SZ[i] + wz * w, .5f, .5f, alpha(lit, a));
        }
        m.net(SOFT, false, 4);
    }

    /** A thin bright thread through the same points, on the lit edge of the last band. */
    private static void thread(MagicMesh m, int n, float lift, float half, int argb, float left) {
        for (int i = 0; i < n; i++) m.point(SX[i], SY[i] + SW[i] * lift, SZ[i], half * SA[i], alpha(argb, left * SA[i]));
        m.ribbon(RIBBON, true, 1, 0.1f);
    }

    /**
     * A solid crescent blade: its foremost point at c, bulging along f, spread along s. The white edge is in front, the body darkens to the back and the tips are sharp.
     */
    private static void crescent(MagicMesh m, float cx, float cy, float cz, float fx, float fy, float fz, float sx, float sy, float sz, float r, float sweep, float thick, float left, int edge, int pale, int body, int deep, int n) {
        if (left < 0.03f || r < 0.05f) return;
        float ox = cx - fx * r, oy = cy - fy * r, oz = cz - fz * r;
        for (int i = 0; i <= n; i++) {
            float u = i / (float) n, th = sweep * (u - 0.5f), c = cos(th), s = sin(th), w = thick * (float) Math.pow(Math.max(0, sin(PI * u)), 0.75f), dx = fx * c + sx * s, dy = fy * c + sy * s, dz = fz * c + sz * s;
            for (int k = 0; k < 4; k++) {
                float q = r - w * (k == 0 ? 0 : k == 1 ? 0.2f : k == 2 ? 0.55f : 1);
                m.node(ox + dx * q, oy + dy * q, oz + dz * q, .5f, .5f, alpha(k == 0 ? edge : k == 1 ? pale : k == 2 ? body : deep, left * (k == 3 ? 0.8f : 1)));
            }
        }
        m.net(SOFT, false, 4);
        for (int i = 0; i <= n; i++) {
            float u = i / (float) n, th = sweep * 1.08f * (u - 0.5f), c = cos(th), s = sin(th), q = r * 1.015f;
            m.point(ox + (fx * c + sx * s) * q, oy + (fy * c + sy * s) * q, oz + (fz * c + sz * s) * q, thick * 0.16f * sin(PI * u) + 0.005f, alpha(edge, left * 0.9f));
        }
        m.ribbon(RIBBON, true, 1, 0.3f);
    }

    /** The body of a funnel: a see-through cone from radius r0 to r1 with stripes winding up it. */
    private static void cone(MagicMesh m, float x, float z, float foot, float high, float r0, float r1, float bend, float spin, float leanX, float leanZ, float left, int dark, int body, int high_, int round) {
        if (left < 0.03f || high < 0.05f) return;
        int rows = m.some(high_, 5), cols = m.some(round, 12);
        for (int j = 0; j <= rows; j++) {
            float h = j / (float) rows, q = r0 + (r1 - r0) * (float) Math.pow(h, bend), a0 = left * 0.82f * smooth(h * 8 + 0.3f) * (1 - 0.85f * smooth((h - 0.75f) * 4));
            for (int i = 0; i <= cols; i++) {
                float a = TAU * i / cols, k = smooth(0.5f + 0.9f * sin(a * 3 + h * 9 + spin));
                m.node(x + leanX * h * h + cos(a) * q, foot + high * h, z + leanZ * h * h + sin(a) * q, .5f, .5f, alpha(blend(dark, body, k), a0));
            }
        }
        m.net(SOFT, false, cols + 1);
    }

    /** A funnel of wind: short bands lying round it one above the other, between the radius r0 at its foot and r1 at its mouth. */
    private static void funnel(MagicMesh m, float x, float z, float foot, float high, float r0, float r1, float bend, int bands, int points, float turns, float spin, float wide, float leanX, float leanZ, float left, int dark, int body, int lit) {
        for (int k = 0, nb = m.some(bands, 4); k < nb; k++) {
            float at = (k + 0.5f) / nb, start = k * 2.4f - spin * (1.3f - 0.4f * at), span = PI * turns * (0.45f + 0.25f * rnd(k, 3));
            for (int i = 0; i < points; i++) {
                float f = i / (points - 1f), h = clamp(at - 0.09f + 0.18f * f), a = start + f * span, q = (r0 + (r1 - r0) * (float) Math.pow(h, bend)) * (1.02f + 0.1f * rnd(k, 7));
                set(i, x + leanX * h * h + cos(a) * q, foot + high * h, z + leanZ * h * h + sin(a) * q, wide * (0.4f + 0.6f * at) * sin(PI * clamp(0.04f + 0.92f * f)), smooth(f * 4) * smooth((1 - f) * 6));
            }
            strip(m, points, 0, dark, body, lit, left);
            if (k % 3 == 0) thread(m, points, 1.0f, wide * 0.1f, EDGE, left * 0.8f);
        }
    }

    /** A ring of wind lying on the ground or hanging level: n arcs that chase each other. */
    private static void ring(MagicMesh m, float y, float r, float wide, int arcs, float turn, float part, float left, int dark, int body, int lit) {
        int n = m.some(14, 7);
        for (int k = 0; k < arcs; k++) {
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), a = turn + TAU * (k + f * part) / arcs, q = r * (0.93f + 0.07f * f); set(i, cos(a) * q, y, sin(a) * q, wide * (0.15f + 0.85f * f) * (i == n - 1 ? 0.2f : 1), smooth(f * 2)); }
            strip(m, n, 2, dark, body, lit, left);
        }
    }

    private static void leaves(MagicMesh m, int count, float x, float z, float r0, float r1, float high, float t, float spin, float size, float left) {
        for (int i = 0, n = m.some(count, count / 3); i < n; i++) {
            float f = frac(t * (0.018f + 0.02f * rnd(i, 5)) + rnd(i, 1)), a = i * 2.4f - spin * (1.2f - 0.4f * f), q = (r0 + (r1 - r0) * f) * (0.85f + 0.35f * rnd(i, 2)), y = 0.1f + high * f;
            int c = alpha(i % 3 == 0 ? 0xFFB9E84A : i % 3 == 1 ? 0xFF4FA23A : 0xFFE6F8D0, left * sin(PI * f));
            m.streak(LEAF, false, x + cos(a) * q, y, z + sin(a) * q, -sin(a) * size, 0.3f * size * sin(t * 0.7f + i), cos(a) * size, size * 0.5f, c, c);
        }
    }

    /** A solid white spike (arrow heads, shafts, teeth). */
    private static void spike(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float half, float belly, float flat, int dark, int light, float left) {
        point3(m, x, y, z, dx, dy, dz, half, half * 0.6f, belly, flat, 4, PI / 4, dark, light, left);
    }

    // ------------------------------------------------------------------ Crescent Kamaitachi: one tall sickle of wind that cuts a line and lifts what it passes
    private static void kamaitachi(MagicMesh m, float t, float dur, float len, float p) {
        float born = ease(t / 3), left = env(t, 1.5f, dur, 3), x = Math.min(len, 1.6f + 2.0f * t), R = 3.4f * p * born;
        float roll = 0.78f + 2.6f * (1 - ease(t / 3.5f)), sy = sin(roll), sz = cos(roll), fx = 0.45f, fy = 0.89f * sz, fz = -0.89f * sy;      // it spins into place, then flies on a slant
        crescent(m, x, 0.15f + 1.55f * born, 0, fx, fy, fz, 0, sy, sz, R, 2.8f, 2.2f * p * born, left, EDGE, PALE, GREEN, DARK, m.some(18, 8));
        float part = clamp((t - 1) / Math.max(1, dur - 3));      // the air it parted curls away on both sides of the caster
        if (t > 1 && part < 1) for (int w = -1; w <= 1; w += 2) crescent(m, 3.6f + 1.5f * part, 1.2f, w * (1.9f + 1.5f * part), 0.25f, 0, 0.968f * w, 0, 1, 0, 2.2f * p, 2.4f, 0.6f * p, 1 - part * part, EDGE, PALE, MINT, DEEP, m.some(12, 7));
        for (int k = 1; k <= 3; k++) { float back = x - 1.7f * k; if (back < 1.8f) break; crescent(m, back, 1.7f, 0, fx, fy, fz, 0, sy, sz, R * (1 - 0.13f * k), 2.7f, 0.85f * p, left * (0.55f - 0.14f * k), PALE, MINT, GREEN, DEEP, m.some(10, 6)); }
        for (int s = -1; s <= 1; s += 2) {      // the two cuts its tips leave in the air
            float th = 1.4f * s, q = R, ox = x - fx * q, oy = 1.7f - fy * q, oz = -fz * q, tx = ox + fx * cos(th) * q, ty = oy + (fy * cos(th) + sy * sin(th)) * q, tz = oz + (fz * cos(th) + sz * sin(th)) * q, l = Math.min(7, x - 1);
            if (l > 0.4f) { m.streak(STREAK, false, tx - l, ty, tz, l, 0, 0, 0.11f * p, alpha(DEEP, 0), alpha(GREEN, left)); m.streak(RIBBON, true, tx - l * 0.7f, ty, tz, l * 0.7f, 0, 0, 0.05f * p, alpha(MINT, 0), alpha(EDGE, left)); }
        }
        for (int i = 0, n = m.some(8, 4); i < n; i++) { float f = frac(t * 0.14f + rnd(i, 1)), a = i * 2.4f + t * 0.6f, q = (0.5f + 0.9f * f) * p; if (x > 2.5f) m.streak(RIBBON, true, x - 0.6f - 2.4f * f, 0.3f + sin(a) * q, cos(a) * q, -1.0f, 0.3f * cos(a), -0.3f * sin(a), 0.05f, alpha(PALE, left * (1 - f)), alpha(MINT, 0)); }
        float hit = t - (dur - 5); if (hit > 0) { float o = ease(hit / 4); for (int s = -1; s <= 1; s += 2) crescent(m, x + 0.4f + o, 0.9f, 0, 0.3f, 0.2f * s, -0.93f * s, 0, 0.93f * s, 0.35f, 1.4f * p * o, 2.6f, 0.25f * p, 1 - hit / 5, EDGE, PALE, MINT, GREEN, 8); }
    }

    // ------------------------------------------------------------------ Slicing Wind Emperor: a vast crescent made of countless blades, 28 blocks
    private static void emperor(MagicMesh m, float t, float dur, float len, float p) {
        float k = p / 1.8f, go = ease(t / 15), x = Math.max(2.4f, len * go), born = ease((t + 0.6f) / 4), end = smooth((t - dur + 5) / 5), left = 1 - end, R = 4.8f * k * born * (0.8f + 0.2f * go);
        float sy = 0.66f, sz = 0.751f, fx = 0.42f, fy = 0.908f * sz;
        // the great blade and the two that follow it
        for (int j = 2; j >= 0; j--) { float back = x - 1.5f * k * j - 0.6f * j; if (back < 2) continue; crescent(m, back, 2.5f - 0.3f * j, 0, fx, fy, -0.908f * sy, 0, sy, sz, R * (1 - 0.12f * j), 2.5f, (j == 0 ? 2.9f : 1.6f) * k * born, left * (j == 0 ? 1 : 0.7f - 0.2f * j), j == 0 ? EDGE : PALE, j == 0 ? PALE : MINT, j == 0 ? GREEN : DEEP, DARK, m.some(j == 0 ? 22 : 14, 8)); }
        // the wake that still hangs where it passed
        for (int i = 1; i <= 4; i++) { float at = len * i / 5.2f, o = clamp((t - 15 * (1 - (float) Math.cbrt(1 - i / 5.2f))) / 13); if (at < 3 || o <= 0 || o >= 1) continue; float e = (1 - o) * (1 - 0.6f * end), lean = (i % 2 == 0 ? 0.75f : -0.75f) * (1 + 0.25f * o);
            crescent(m, at, 0.9f, 0, 0.8f, 0.6f * cos(lean), -0.6f * sin(lean), 0, sin(lean), cos(lean), (2.4f + 0.25f * i) * k, 2.5f, 0.75f * k, e, EDGE, PALE, MINT, DEEP, m.some(12, 7)); }
        // the countless small blades it is made of: they ride its edge and tumble behind
        for (int i = 0, n = m.some(34, 12); i < n; i++) {
            float th = 2.6f * (rnd(i, 1) - 0.5f), f = frac(t * 0.07f + rnd(i, 2)), lag = 0.2f + 4.2f * f * go, q = R * (0.86f + 0.3f * rnd(i, 3)), wild = end * (1.5f + 2 * rnd(i, 7));
            float cx = x - fx * R * (1 - cos(th)) - lag + wild * fx, cy = 2.1f - fy * R * (1 - cos(th)) + q * sy * sin(th) + (rnd(i, 4) - 0.45f) * 1.8f * k + wild * (rnd(i, 5) - 0.3f), cz = sin(th) * q * sz * (1 + wild * 0.12f);
            if (cx < 1.8f || Math.abs(cz) < 0.7f && cx < 3) continue;
            float a = t * 0.9f + i * 2.4f, bs = sin(a) * 0.6f;
            crescent(m, cx, cy, cz, cos(bs), 0.5f * sin(a), sin(bs), 0, cos(a * 0.5f), sin(a * 0.5f), 0.55f * k * born + 0.1f, 2.6f, 0.26f * k, (1 - 0.6f * f) * left, EDGE, PALE, i % 3 == 0 ? MINT : GREEN, DEEP, 5);
        }
        // a wheel of its blades that rises round the caster and streams after it
        float wheel = 1 - smooth((t - 9) / 6);
        if (wheel > 0.03f) for (int i = 0, n = m.some(16, 8); i < n; i++) {
            float a = i * TAU / n + t * 0.3f, q = (1.8f + 1.8f * ease(t / 7)) * k, cy = 0.5f + sin(a) * q * 0.8f;
            if (cy > -1.2f) crescent(m, 2.0f + 0.5f * t + 0.6f * rnd(i, 31), cy, cos(a) * q, 0.3f, cos(a), -sin(a) * 0.9f, 0, sin(a), cos(a), 0.95f * k * born, 2.5f, 0.42f * k, wheel, EDGE, PALE, i % 2 == 0 ? MINT : GREEN, DEEP, 6);
        }
        // what it cuts: two furrows along the ground under its tips, and the grass thrown up
        for (int s = -1; s <= 1; s += 2) { float z = s * R * 0.86f; if (x > 4) { m.streak(STREAK, false, 2, -1.44f, z * 0.55f, x - 4.5f, 0, z * 0.45f, 0.2f * k, alpha(DARK, 0), alpha(DARK, 0.75f * left)); m.streak(RIBBON, true, x * 0.45f, -1.35f, z * 0.8f, x * 0.5f - 1.5f, 0, z * 0.2f, 0.1f * k, alpha(MINT, 0), alpha(EDGE, 0.8f * left)); } }
        for (int i = 0, n = m.some(18, 8); i < n; i++) { float f = frac(t * 0.09f + rnd(i, 11)), at = x - 2.5f - 6 * f; if (at < 2) continue; float z = (rnd(i, 12) - 0.5f) * R * 1.8f; m.sprite(SMOKE, false, at, -1.3f + 1.1f * f, z, (0.3f + 0.7f * f) * k, i + f, alpha(0xFFDCEFE2, 0.55f * (1 - f) * left)); }
        for (int i = 0, n = m.some(16, 6); i < n; i++) { float z = (rnd(i, 21) - 0.5f) * R * 2.1f, y = (rnd(i, 22) - 0.4f) * 2.6f * k + 0.4f, f = frac(t * 0.16f + rnd(i, 23)); float at = x - 1 - 7 * f; if (at > 2 && Math.abs(z) > 0.8f) m.streak(RIBBON, true, at, y, z, -2.2f * k, 0, 0, 0.07f * k, alpha(PALE, left * (1 - f)), alpha(MINT, 0)); }
    }

    // ------------------------------------------------------------------ Wintry Wind: four swords of cold wind that spread out and close on the foe
    private static void wintry(MagicMesh m, float t, float dur, float len, float p) {
        for (int i = 0; i < 4; i++) wintrySword(m, t, dur, len, p, i);
    }

    private static void wintrySword(MagicMesh m, float t, float dur, float len, float p, int which) {
        float k = 1.45f * p / 0.7f, x = Math.min(len - 0.7f, 2.0f + 1.7f * t), f = clamp((x - 2) / Math.max(1, len - 2)), h = frac(len * 7.31f + which * 0.37f), arc = sin(PI * f), side = which - 1.5f, z = side * 2.0f * (1 - f * f * f * f), y = 0.7f * smooth(t / 3) + (Math.abs(side) < 1 ? 1.2f : 0) * (1 - f * f * f * f) + (0.5f + 0.7f * h) * arc, left = env(t, 1.5f, dur, 3), born = ease(t / 2.5f);
        float tip = -(float) Math.atan2(0.8f * PI * cos(PI * f), Math.max(1, len - 2)) * 0.8f;
        PaintFigure.rest();
        SWORD.draw(m, x, y, z, 0.092f * k * born, PI / 2 + 0.55f, tip + 0.22f, -99, 99, 0.1f, alpha(0xFFCDE8FF, left));
        crescent(m, x + 2.3f * k, y, z, 0.8f, 0.6f, 0, 0, 0, 1, 1.25f * k * born, 2.9f, 0.45f * k, left, IEDGE, IPALE, ICE, IDEEP, m.some(10, 6));
        m.streak(STREAK, false, x - 3.4f * f * k - 0.3f, y, z, 3.4f * f * k, 0, 0, 0.36f * k, alpha(IDEEP, 0), alpha(ICE, 0.65f * left));
        for (int s = 0; s < 2; s++) {      // two threads of frost wound round its way
            int n = m.some(12, 7);
            for (int i = 0; i < n; i++) { float g = i / (n - 1f), back = (1 - g) * Math.min(5, x - 1.6f), a = s * PI + (x - back) * 1.9f - t * 0.6f, q = (0.35f + 0.6f * (1 - g)) * k; set(i, x + 0.6f - back, y + sin(a) * q, z + cos(a) * q, 0.22f * k * g, g); }
            strip(m, n, 1, IDEEP, ICE, IEDGE, left);
        }
        for (int i = 0, n = m.some(5, 3); i < n; i++) { float g = frac(t * 0.09f + rnd(i, 1)), a = i * 2.4f, at = x - 4 * g; if (at > 1.8f) m.sprite(SPARK, true, at, y + sin(a) * (0.3f + g) * k, z + cos(a) * (0.3f + g) * k, 0.14f * k * (1 - g), a + t * 0.2f, alpha(IPALE, left)); }
        float hit = t - (len - 2.7f) / 1.7f;
        if (hit > 0 && hit < 8) { float o = ease(hit / 5), e = (1 - smooth((hit - 3) / 5)) * (1 - smooth((t - dur + 4) / 4)); if (which == 0) m.wave(len - 0.4f, y, 0, 1, 0, 0, 2.6f * k, clamp(hit / 7), alpha(IPALE, e)); for (int i = 0; i < 7; i++) { float a = i * TAU / 7 + which * 0.22f, q = (which == 0 ? 2.6f : 1.6f) * o * k; spike(m, len - 0.2f, y + sin(a) * 0.2f, cos(a) * 0.2f, -0.3f, sin(a) * q, cos(a) * q, 0.22f * k, 0.3f, 0.5f, IDEEP, IEDGE, e); } }
    }

    // ------------------------------------------------------------------ Tornado Fang: the tornado laid on its side, a drill with teeth, 16 blocks
    private static void fang(MagicMesh m, float t, float dur, float len, float p) {
        float k = p / 1.4f, head = mix(3.0f, len, ease(t / 10)), born = ease(t / 3), left = env(t, 1.5f, dur, 6), long_ = Math.min(head - 2.2f, 8.5f), spin = t * 1.25f, big = 2.1f * k * born;
        for (int b = 0, nb = m.some(6, 4); b < nb; b++) {      // the walls: wide and ragged behind, a point in front
            int n = m.some(22, 11);
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), a = b * TAU / nb + f * 7.5f + spin, q = big * (0.04f + 0.96f * (float) Math.pow(f, 0.8f)) * (0.93f + 0.09f * (b % 2)); set(i, head - long_ * f, cos(a) * q * 0.8f, sin(a) * q, (0.12f + 0.55f * f) * k * sin(PI * clamp(0.06f + 0.9f * f)), smooth((1 - f) * 2.5f)); }
            strip(m, n, 1, DARK, b % 2 == 0 ? GREEN : MINT, b % 2 == 0 ? PALE : EDGE, left * 0.95f);
        }
        // the fangs: white teeth that stand on the drill and point ahead
        for (int i = 0, n = m.some(15, 8); i < n; i++) {
            float f = 0.06f + 0.66f * i / n, a = i * 2.2f + spin * 1.0f + f * 3, q = big * (float) Math.pow(f, 0.8f), l = (0.55f + 0.9f * f) * k * born, bx = head - long_ * f, by = cos(a) * q * 0.8f, bz = sin(a) * q;
            spike(m, bx, by, bz, l * 1.25f, cos(a) * l * 0.55f - sin(a) * l * 0.35f, sin(a) * l * 0.55f + cos(a) * l * 0.35f, 0.17f * k * (0.6f + f), 0.25f, 0.55f, GREEN, EDGE, left);
        }
        spike(m, head - 0.4f, 0, 0, 2.0f * k * born, 0, 0, 0.3f * k, 0.3f, 1, GREEN, EDGE, left);
        m.streak(STREAK, true, head - long_, 0, 0, long_, 0, 0, 0.18f * k, alpha(MINT, 0), alpha(EDGE, left * 0.8f));
        float jaw = 1 - smooth((t - 8) / 6);      // the jaws that open round the caster as it leaves
        if (jaw > 0.03f) {
            float q = 3.0f * k * ease((t + 1) / 5), jx = 2.0f + 0.35f * t;
            for (int i = 0, n = m.some(12, 8); i < n; i++) { float a = i * TAU / n + spin * 0.35f, cy = sin(a) * q; if (cy > -1.3f) spike(m, jx, cy, cos(a) * q, 1.7f * k, -sin(a) * 0.55f * k, -cos(a) * 0.55f * k, 0.24f * k, 0.3f, 0.5f, DARK, PALE, jaw); }
            for (int h = 0; h < 3; h++) { int n = m.some(14, 8); for (int i = 0; i < n; i++) { float g = i / (n - 1f), a = h * TAU / 3 + g * 1.7f + spin * 0.35f; set(i, jx - 0.5f * g, Math.max(-1.3f, sin(a) * q), cos(a) * q, 0.34f * k * sin(PI * clamp(0.05f + 0.9f * g)), g); } strip(m, n, 1, DARK, GREEN, PALE, jaw); }
        }
        // it drags the ground with it
        for (int i = 0, n = m.some(16, 8); i < n; i++) { float f = frac(t * 0.07f + rnd(i, 1)), at = mix(2.5f, head, rnd(i, 2)), a = i * 2.4f + spin, q = big * (0.3f + 0.7f * clamp((head - at) / long_)) + 0.4f * f; if (i % 2 == 0) rock(m, at - f, -1.3f + f * (1.6f + rnd(i, 3)), sin(a) * q * (1 - 0.5f * f), 0.14f * (1 - f) * k * left, a, 0xFF4A2F1A, 0xFF9A7048); else m.sprite(SMOKE, false, at, -1.2f + 0.7f * f, sin(a) * q, (0.3f + 0.6f * f) * k, a, alpha(0xFFDCEFE2, 0.6f * (1 - f) * left)); }
        for (int j = 0; j < 3; j++) { float o = clamp((t - 2 - j * 2.5f) / 8); if (o > 0 && o < 1) m.wave(3 + (len - 3) * (j + 1) / 4f, 0, 0, 1, 0, 0, (2.4f + 0.3f * j) * k, o, PALE); }
    }

    // ------------------------------------------------------------------ Sylph's Breath: the little spirit fills her lungs and blows a wall of air 14 blocks
    private static void breath(MagicMesh m, float t, float dur, float len, float p) {
        float k = p / 2, born = back(t / 3.5f), left = env(t, 1.5f, dur, 6), blow = smooth((t - 1) / 2);
        float gx = 1.7f, gy = -0.35f, gz = 1.25f;      // at the shoulder, to the right of the hand
        PaintFigure.rest(); PaintFigure.bend(0, 0.22f * blow - 0.2f * (1 - blow), 0, 0); PaintFigure.bend(1, 0.05f - 0.25f * (1 - blow), -0.18f * blow, 0); PaintFigure.bend(2, -0.35f * blow - 0.1f * sin(t * 0.8f), 0, 0);
        PaintFigure.bend(3, -0.5f, 0, 0.5f); PaintFigure.bend(4, -0.5f, 0, -0.5f); PaintFigure.bend(5, 0.5f, 0, 0); PaintFigure.bend(6, 0.8f, 0, 0);
        float flap = 0.45f * sin(t * 1.6f); PaintFigure.bend(7, 0, -flap, 0); PaintFigure.bend(8, 0, flap, 0);
        SYLPH.draw(m, gx, gy + 0.06f * sin(t * 0.5f), gz, 0.062f * born, PI / 2 - 0.12f, 0, -99, 99, 0.1f, alpha(0xFFFFFFFF, left));
        m.halo(gx, gy + 0.9f, gz, 0.6f, 1.2f * born, alpha(MINT, 0.3f * left));
        float mx = gx + 0.45f, my = gy + 0.98f, mz = gz - 0.15f, head = len * ease((t - 1) / 9), tail = len * 0.85f * smooth((t - dur * 0.55f) / (dur * 0.45f));
        if (head <= 0.5f) return;
        for (int b = 0, nb = m.some(9, 5); b < nb; b++) {      // the breath: bands that spread from her mouth into a wide cone
            int n = m.some(18, 9);
            for (int i = 0; i < n; i++) {
                float f = mix(tail, head, i / (n - 1f)) / len, a = b * TAU / nb + f * 3.2f - t * 0.45f, q = (0.08f + 5.0f * (float) Math.sqrt(Math.max(0, f))) * k, o = smooth(f * 4);      // it opens fast: a wall from the first blocks
                set(i, mix(mx, mx + len, f), mix(my, 0.3f, o) + sin(a) * q * 0.45f, mix(mz, 0, o) + cos(a) * q, (0.2f + 0.8f * f) * k * sin(PI * clamp(0.05f + 0.9f * i / (n - 1f))), smooth(i * 3f / n) * (1 - 0.4f * smooth((f - 0.55f) * 2.2f)));
            }
            strip(m, n, 1, DEEP, b % 3 == 0 ? GREEN : MINT, b % 2 == 0 ? EDGE : PALE, left);
        }
        for (int j = 0; j < 2; j++) {      // two tall arches of it roll forward over the caster
            float a = (t - 1 - j * 4) / 10;
            if (a > 0 && a < 1) crescent(m, mx + 0.8f + 6 * a, 1.5f + 1.3f * a, 0, 0.3f, 0.954f, 0, 0, 0, 1, (2.6f + 1.6f * a) * k, 2.9f, (1.1f - 0.4f * a) * k, 1 - a * a, EDGE, PALE, MINT, GREEN, m.some(18, 9));
        }
        for (int j = 0; j < 4; j++) {      // gusts of it, one after another, each a wider curl
            float f = frac((t - 1) * 0.085f - j * 0.25f), at = f * len; if (at < 0.6f || at > head || at < tail) continue;
            float o = smooth(f * 4), y = mix(my, 0.3f, o), z = mix(mz, 0, o), R = (0.3f + 4.4f * (float) Math.sqrt(f)) * k;
            crescent(m, mx + at, y, z, 0.55f, 0.83f, 0, 0, 0, 1, R, 2.7f, 0.42f * R, left * (1 - f * f), EDGE, EDGE, PALE, MINT, m.some(16, 8));
            m.wave(mx + at - 0.4f, y, z, 1, 0, 0, R * 1.1f, 0.35f + 0.5f * f, alpha(PALE, 0.8f * left));
        }
        for (int i = 0, n = m.some(24, 10); i < n; i++) { float f = frac(t * 0.075f + rnd(i, 1)), at = f * head, a = i * 2.4f, q = (0.1f + 4.6f * f) * k * rnd(i, 2), o = smooth(f * 4); if (at < tail) continue; if (i % 3 == 0) m.sprite(CLOUD, false, mx + at, mix(my, 0.2f, o) + sin(a) * q * 0.4f, mix(mz, 0, o) + cos(a) * q, (0.2f + 1.3f * f) * k, a + t * 0.1f, alpha(EDGE, 0.45f * left * (1 - f))); else m.streak(RIBBON, true, mx + at, mix(my, 0.2f, o) + sin(a) * q * 0.4f, mix(mz, 0, o) + cos(a) * q, 1.4f * f + 0.3f, 0, cos(a) * q * 0.1f, 0.06f, alpha(MINT, 0), alpha(EDGE, left * (1 - f))); }
        m.sprite(SPARK, true, mx + 0.15f, my, mz, 0.4f * blow, t * 0.5f, alpha(EDGE, left));
    }
    private static float back(float x) { x = clamp(x) - 1; return 1 + 2.4f * x * x * x + 1.4f * x * x; }

    // ------------------------------------------------------------------ Gale White Bow: a great white bow of wind and its arrow, 40 blocks
    private static void bow(MagicMesh m, float t, float dur, float len, float p) {
        float born = back(t / 2.2f), off = 2.2f, shot = clamp((t - off) / 10.3f), fade = 1 - smooth((t - 10) / 6), size = 0.07f * p;
        float bx = 3.0f, by = 0.5f, bz = 0.9f, yaw = PI / 2 + 0.85f, c = cos(yaw), s = sin(yaw);
        PaintFigure.rest(); float flex = 0.16f * (1 - smooth((t - off) / 2)) - 0.06f * sin(clamp((t - off) / 5) * PI * 3) * (t > off ? 1 : 0); PaintFigure.bend(1, -flex, 0, 0); PaintFigure.bend(2, flex, 0, 0);
        BOW.draw(m, bx, by, bz, size * born, yaw, 0, -99, 99, 0.1f, alpha(0xFFFFFFFF, fade));
        m.halo(bx, by, bz, 0.9f, 2.6f * born, alpha(MINT, 0.3f * fade));
        // the string, drawn back to the hand and let go
        float pull = t < off ? 1.0f * ease(t / off) : 0.12f * sin((t - off) * 3) * (1 - clamp((t - off) / 5)), tipY = 39 * size * born, tipZ = -10 * size * born, tx = bx + tipZ * s, tz = bz + tipZ * c;
        float nx = t < off ? tx - pull * 1.2f : tx, nz = t < off ? mix(tz, bz, pull) : tz;
        if (fade > 0.05f) for (int e = -1; e <= 1; e += 2) m.streak(SOFT, true, tx, by + tipY * e * (1 - flex * 0.2f), tz, nx - tx, -tipY * e * (1 - flex * 0.2f), nz - tz, 0.045f, alpha(EDGE, fade), alpha(EDGE, fade));
        // the arrow
        float ax = t < off ? bx - pull * 0.6f - 0.4f : mix(bx, len, shot), left = 1 - smooth((t - dur + 4) / 4), az = t < off ? bz : mix(bz, 0, smooth(shot * 4)), ay = t < off ? by : mix(by, 0, smooth(shot * 4));
        if (born > 0.3f) {
            float l = 2.8f * p;
            spike(m, ax, ay, az, l, 0, 0, 0.32f * p, 0.1f, 1, MINT, EDGE, left);
            spike(m, ax + l, ay, az, 2.4f * p, 0, 0, 1.25f * p, 0.18f, 0.3f, GREEN, EDGE, left);
            for (int i = 0; i < 4; i++) { float a = i * PI / 2 + t * 0.9f; spike(m, ax + 0.7f, ay + cos(a) * 0.12f, az + sin(a) * 0.12f, -1.1f, cos(a) * 0.95f * p, sin(a) * 0.95f * p, 0.24f * p, 0.5f, 0.2f, GREEN, PALE, left); }
            m.halo(ax + l + 0.6f, ay, az, 0, 1.0f * p, alpha(PALE, 0.7f * left));
        }
        if (t > off) {
            float from = Math.max(bx, ax - 16), l = ax - from;
            if (l > 1) {
                float e = 1 - smooth((t - 11) / 6);
                m.streak(STREAK, false, from, ay, 0, l, 0, 0, 1.15f * p, alpha(DEEP, 0), alpha(GREEN, 0.9f * e));
                m.streak(SOFT, true, from, ay, 0, l, 0, 0, 0.14f * p, alpha(PALE, 0), alpha(EDGE, e));
                for (int h = 0; h < 2; h++) { int n = m.some(24, 12); for (int i = 0; i < n; i++) { float g = i / (n - 1f), x = from + l * g, a = h * PI + x * 0.9f - t * 0.8f, q = (0.55f + 1.6f * (1 - g)) * p; set(i, x, ay + sin(a) * q, cos(a) * q, 0.55f * p * sin(PI * clamp(0.1f + 0.85f * g)), smooth(g * 3)); } strip(m, n, 1, DEEP, GREEN, EDGE, e); }
            }
            // the air it breaks leaves rings standing behind it
            for (int i = 0; i < 4; i++) { float at = i == 0 ? bx + 1.2f : i * len * 0.24f, born_ = off + (at - bx) / Math.max(1, len - bx) * 10.3f, o = clamp((t - born_) / 9); if (o > 0 && o < 1) m.wave(at, ay, 0, 1, 0, 0, (i == 0 ? 3.2f : 2.4f) * p, o, i % 2 == 0 ? EDGE : MINT); }
        }
        float hit = t - off - 10.3f;
        if (hit > 0) { float o = ease(hit / 4), e = 1 - smooth(hit / 5.5f); m.wave(len, 0, 0, 1, 0, 0, 3.4f * p, clamp(hit / 6), EDGE); for (int i = 0; i < 4; i++) { float a = i * PI / 2 + PI / 4; crescent(m, len, cos(a) * 2.0f * o * p, sin(a) * 2.0f * o * p, 0.2f, cos(a), sin(a), 0, -sin(a), cos(a), 1.3f * p, 2.4f, 0.5f * p, e, EDGE, PALE, MINT, GREEN, 8); } }
        for (int i = 0, n = m.some(12, 6); i < n; i++) { float f = clamp((t - off - 1) / 12), a = i * 2.4f, h = (rnd(i, 1) - 0.5f) * 3.6f * p; if (f > 0 && f < 1) m.streak(LEAF, false, bx + (rnd(i, 2) - 0.6f) * 1.4f - f, by + h - 1.2f * f * f, cos(a) * f * 1.6f, 0.22f * cos(a + t * 0.3f), 0.1f, 0.22f * sin(a + t * 0.3f), 0.1f, alpha(EDGE, 1 - f), alpha(PALE, 1 - f)); }
    }

    // ------------------------------------------------------------------ Swift White Hawk: a hawk of wind that bears its maker up to 16 blocks
    private static void hawk(MagicMesh m, float t, float dur, float len, float p) {
        float k = p / 1.3f, go = smooth(t / (dur * 0.72f)) * 0.75f + 0.25f * ease(t / (dur * 0.72f)), x = mix(2.6f, Math.max(3, len), go), y = 2.4f - 1.2f * sin(PI * go) + 0.6f * go * go, born = back(t / 3), gone = smooth((t - dur + 5) / 5), left = 1 - gone;
        float flap = t < 3 ? 0.9f - t * 0.2f : 0.55f * sin(t * 0.95f) + 0.1f + 0.8f * gone;
        PaintFigure.rest(); PaintFigure.bend(3, 0, 0, flap); PaintFigure.bend(4, 0, 0, flap * 0.7f - 0.15f); PaintFigure.bend(5, 0, 0, -flap); PaintFigure.bend(6, 0, 0, -flap * 0.7f + 0.15f); PaintFigure.bend(1, -0.15f, 0, 0); PaintFigure.bend(2, 0.15f * sin(t * 0.6f), 0, 0);
        float tip = -(float) Math.atan2((-1.2f * PI * cos(PI * go) + 1.2f * go), Math.max(4, len)) * 0.9f;
        HAWK.draw(m, x, y, 0, 0.076f * k * born, PI / 2 + 0.12f, tip, -99, 99, 0.1f, alpha(0xFFFFFFFF, left));
        m.halo(x, y, 0, 1.0f, 2.6f * k * born, alpha(MINT, 0.28f * left));
        for (int s = -1; s <= 1; s += 2) {      // the wind off its wing tips
            int n = m.some(16, 9); float tipY = sin(flap * 1.4f) * 2.6f * k, tipZ = s * (0.7f + 2.7f * cos(flap)) * k;
            for (int i = 0; i < n; i++) { float g = i / (n - 1f), xx = x - 0.8f - (1 - g) * Math.min(6, x - 1.6f); set(i, xx, y + tipY * born * (0.35f + 0.65f * g), tipZ * born * (0.65f + 0.35f * g), 0.2f * k * g, smooth(g * 2.5f) * (i == n - 1 ? 0.3f : 1)); }
            strip(m, n, 1, DEEP, MINT, EDGE, left * 0.85f);
        }
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float f = frac(t * 0.11f + rnd(i, 1)), at = x - 1.2f - 5 * f; if (at > 1.8f) m.streak(RIBBON, true, at, y + (rnd(i, 2) - 0.5f) * 1.6f, (rnd(i, 3) - 0.5f) * 2.4f, -2.0f, 0, 0, 0.06f, alpha(PALE, left * (1 - f)), alpha(MINT, 0)); }
        for (int i = 0, n = m.some(16, 7); i < n; i++) { float f = frac(t * 0.05f + rnd(i, 5)), born_ = rnd(i, 6), at = mix(2.0f, x, born_) - f, fy = y + (rnd(i, 7) - 0.5f) - 1.4f * f; if (born_ < go && at > 1.8f) m.streak(LEAF, false, at, fy, (rnd(i, 8) - 0.5f) * 2.6f, 0.28f * cos(i + t * 0.25f), 0.08f, 0.28f * sin(i + t * 0.25f), 0.11f, alpha(EDGE, (1 - f) * left), alpha(PALE, (1 - f) * left)); }
        float e = (t - dur * 0.72f) / (dur * 0.28f);      // it arrives and breaks into a gust
        if (e > 0) { m.wave(x, y - 0.3f, 0, 0, 1, 0, 3.6f * k, clamp(e), PALE); for (int i = 0, n = m.some(14, 7); i < n; i++) { float a = i * 2.4f, q = 2.8f * ease(e) * k; m.streak(LEAF, false, x + cos(a) * q * 0.7f, y + (rnd(i, 9) - 0.3f) * q, sin(a) * q, 0.3f * cos(a), 0.1f, 0.3f * sin(a), 0.12f, alpha(EDGE, 1 - e * e), alpha(PALE, 1 - e * e)); } }
    }

    // ------------------------------------------------------------------ Heavenly Wind Ark: a ship of wind that lifts its company and sails on
    private static void ark(MagicMesh m, float t, float dur, float len, float p) {
        float born = ease(t / 9), go = smooth((t - 6) / (dur - 10)), x = len * go, y = -1.62f + 1.15f * smooth((t - 3) / 16) + 0.14f * sin(t * 0.22f), gone = smooth((t - dur + 12) / 12), left = smooth(t / 6) * (1 - gone), size = 0.105f * (0.55f + 0.45f * born);
        PaintFigure.rest(); float beat = 0.22f * sin(t * 0.3f); PaintFigure.bend(2, 0, 0, beat + 0.12f); PaintFigure.bend(3, 0, 0, -beat - 0.12f);
        ARK.draw(m, x, y, 0, size, PI / 2, 0.03f * sin(t * 0.17f) - 0.05f, -99, 99, 0.1f, alpha(0xFFFFFFFF, left));
        // the wind under its keel: two long swells and a swirl at the stern
        for (int s = -1; s <= 1; s += 2) for (int j = 0; j < 2; j++) {
            int n = m.some(20, 10);
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), xx = x + 6.0f - 13.5f * f, a = f * 9 - t * 0.55f + j * 2; set(i, xx, y - 0.9f - 0.55f * j + 0.28f * sin(a), s * (1.3f + 1.6f * f + 0.35f * j) + 0.25f * cos(a), (0.45f - 0.08f * j) * sin(PI * clamp(0.05f + 0.9f * f)), 1); }
            strip(m, n, 1, DEEP, j == 0 ? MINT : GREEN, EDGE, left * (0.85f - 0.2f * j));
        }
        funnel(m, x - 2.6f, 0, -1.6f, Math.max(0.3f, y + 1.3f), 0.5f, 2.2f, 1, 4, m.some(14, 8), 1.4f, t * 0.6f, 0.28f, 0, 0, left * 0.8f, DEEP, MINT, EDGE);
        for (int i = 0, n = m.some(14, 7); i < n; i++) { float f = frac(t * 0.05f + rnd(i, 1)); m.sprite(CLOUD, false, x + 3 - 10 * f, y - 1.1f - 0.3f * rnd(i, 2), (rnd(i, 3) - 0.5f) * 5.5f, 0.5f + 0.8f * f, i + t * 0.05f, alpha(0xFFE6FFF2, 0.55f * sin(PI * f) * left)); }
        for (int i = 0, n = m.some(14, 7); i < n; i++) { float f = frac(t * 0.085f + rnd(i, 4)), z = (rnd(i, 5) - 0.5f) * 10, yy = y + 0.6f + 4 * rnd(i, 6); if (Math.abs(z) > 1.6f) m.streak(RIBBON, true, x + 7 - 12 * f, yy, z, -2.6f, 0, 0, 0.06f, alpha(PALE, left * sin(PI * f)), alpha(MINT, 0)); }
        if (t < 14) { m.wave(0, -1.42f, 0, 0, 1, 0, 8, t / 14, PALE); ring(m, -1.2f, 2 + t * 0.35f, 0.8f, 5, -t * 0.3f, 0.75f, 1 - t / 14, DEEP, MINT, EDGE); }
    }

    // ------------------------------------------------------------------ Spirit of Euros: the sister spirit herself runs 16 blocks down the line
    private static void euros(MagicMesh m, float t, float dur, float len, float p) {
        float k = p / 1.2f, go = ease(t / (dur * 0.62f)), x = mix(2.6f, len, go), born = back(t / 3), gone = smooth((t - dur + 6) / 6), left = 1 - gone, y = 0.15f + 0.95f * smooth(t / 3) + 0.2f * sin(t * 0.7f);
        PaintFigure.rest(); PaintFigure.bend(1, -1.15f, 0, 0.12f * sin(t * 0.6f)); PaintFigure.bend(2, -0.3f + 0.12f * sin(t * 1.1f), 0, 0); PaintFigure.bend(3, -2.85f, 0, 0.12f); PaintFigure.bend(4, -2.85f, 0, -0.12f); PaintFigure.bend(5, 0.15f + 0.2f * sin(t * 0.9f), 0, 0); PaintFigure.bend(6, 0.15f - 0.2f * sin(t * 0.9f), 0, 0);
        float flap = 0.35f + 0.4f * sin(t * 1.4f); PaintFigure.bend(7, 0, -flap, 0); PaintFigure.bend(8, 0, flap, 0);
        // she lies along the way, head first: turned a little so that her side shows
        SISTER.draw(m, x - 0.9f, y, 0, 0.12f * k * born, PI / 2 + 0.3f, 1.3f, -99, 99, 0.1f, alpha(0xFFFFFFFF, left));
        m.halo(x + 0.8f, y, 0, 0.9f, 2.2f * k * born, alpha(YPALE, 0.35f * left));
        float from = Math.max(2.0f, x - 12), upto = x - 1.6f * k;
        if (upto - from > 0.5f) {
            for (int h = 0; h < 3; h++) { int n = m.some(24, 12); for (int i = 0; i < n; i++) { float g = i / (n - 1f), xx = mix(from, upto, g), a = h * TAU / 3 + xx * 0.75f - t * 0.9f, q = (1.5f - 0.6f * g * g) * k; set(i, xx, y + sin(a) * q * 0.8f, cos(a) * q, 0.36f * k * sin(PI * clamp(0.05f + 0.9f * g)), smooth(g * 2.5f)); } strip(m, n, 1, YDEEP, h == 0 ? GREEN : YMID, h == 0 ? PALE : YEDGE, left); }
            m.streak(SOFT, true, from, y, 0, upto - from, 0, 0, 0.25f * k, alpha(YMID, 0), alpha(YEDGE, 0.7f * left));
        }
        float sweep = 1 - smooth((t - dur * 0.55f) / 6);      // two streams of her wind sweep in from either side of the caster
        if (sweep > 0.03f) for (int w = -1; w <= 1; w += 2) {
            int n = m.some(18, 10); float end = Math.max(4.5f, x - 2.5f);
            for (int i = 0; i < n; i++) { float g = i / (n - 1f), lift = sin(PI * g); set(i, mix(1.8f, end, g), y - 0.4f + 1.1f * lift, w * (3.0f * k * (1 - g * g) + 0.3f) * ease((t + 1) / 4), 0.55f * k * sin(PI * clamp(0.04f + 0.92f * g)), smooth(g * 3 + 0.3f)); }
            strip(m, n, 1, YDEEP, GREEN, YEDGE, sweep); thread(m, n, 0, 0.07f * k, YEDGE, sweep);
        }
        // the bow of air she pushes ahead of her
        crescent(m, x + 4.4f * k, y - 0.2f, 0, 0.75f, 0.66f, 0, 0, 0, 1, 2.0f * k * born, 2.6f, 0.65f * k, left, YEDGE, YPALE, YMID, YDEEP, m.some(14, 8));
        for (int i = 0, n = m.some(18, 9); i < n; i++) { float f = frac(t * 0.06f + rnd(i, 1)), at = mix(2.2f, x, rnd(i, 2)), a = i * 2.4f + t * 0.4f, q = (0.6f + 1.3f * f) * k; m.streak(LEAF, false, at, y + sin(a) * q * 0.7f - f, cos(a) * q, 0.26f * cos(a), 0.12f, 0.26f * sin(a), 0.11f, alpha(i % 2 == 0 ? YPALE : 0xFF6FB83A, left * sin(PI * f)), alpha(YMID, left * sin(PI * f))); }
        for (int j = 0; j < 3; j++) { float o = clamp((t - 1 - j * 3) / 8); if (o > 0 && o < 1) m.wave(mix(3, len, j / 3f), y, 0, 1, 0, 0, 2.2f * k, o, YPALE); }
    }

    // ------------------------------------------------------------------ Spirit Storm: four twisters that circle the caster and will not let go
    private static void storm(MagicMesh m, float t, float dur, float r) {
        float left = env(t, 4, dur, 12), grow = ease(t / 14), turn = t * 0.13f;
        for (int i = 0; i < 4; i++) {
            float a = turn + i * PI / 2, q = r * (0.2f + 0.2f * grow), x = cos(a) * q, z = sin(a) * q, k = r / 5;
            float hh = (2.1f + 0.3f * sin(t * 0.2f + i * 2)) * k * grow, lx = -sin(a) * 0.6f * k, lz = cos(a) * 0.6f * k;
            cone(m, x, z, 0, hh, 0.1f * k, 0.6f * k, 1.3f, -t * 0.9f - i, lx, lz, left * 0.65f, DARK, MINT, 7, 16);
            funnel(m, x, z, 0, hh, 0.14f * k, 0.68f * k, 1.3f, 6, m.some(11, 8), 1.5f, t * 0.75f + i, 0.18f * k, lx, lz, left, DARK, GREEN, PALE);
            m.sprite(SMOKE, false, x, 0.3f * k, z, 0.8f * k * grow, t * 0.2f + i, alpha(0xFFD6EBDD, 0.6f * left));
        }
        ring(m, 0.12f, r * grow, 0.55f, 5, turn * 1.7f, 0.8f, left, DARK, GREEN, PALE);
        for (int i = 0, n = m.some(14, 7); i < n; i++) { float a = i * 2.4f + t * 0.3f, q = r * (0.3f + 0.3f * rnd(i, 1)) * grow, y = 0.3f + 1.0f * rnd(i, 2) + 0.2f * sin(t * 0.3f + i); m.streak(RIBBON, true, cos(a) * q, y, sin(a) * q, -sin(a) * -1.5f, 0.2f, cos(a) * -1.5f, 0.07f, alpha(EDGE, left), alpha(MINT, 0)); }
        leaves(m, 24, 0, 0, r * 0.2f, r * 0.55f, 2.6f, t, -t * 0.22f, 0.16f, left);
        if (t < 12) m.wave(0, 0.2f, 0, 0, 1, 0, r * 1.2f, t / 12, PALE);
    }

    // ------------------------------------------------------------------ Towering Tornado: one giant tornado, as high as a tower, where you aim
    private static void tower(MagicMesh m, float t, float dur, float r) {
        float left = env(t, 3, dur, 15), grow = ease(t / 16), high = 2.9f * r * (0.12f + 0.88f * grow), spin = t * 0.42f, sway = 0.12f * r;
        float lx = sway * sin(t * 0.09f), lz = sway * cos(t * 0.07f);
        // the dust at its foot
        for (int i = 0, n = m.some(16, 8); i < n; i++) { float a = i * TAU / n + spin * 0.7f, q = r * (0.5f + 0.35f * rnd(i, 1)); m.sprite(SMOKE, false, cos(a) * q, 0.35f + 0.25f * sin(t * 0.4f + i), sin(a) * q, r * (0.28f + 0.1f * rnd(i, 2)), a, alpha(i % 2 == 0 ? 0xFFB9C9A8 : 0xFF8E9C7E, 0.75f * left)); }
        ring(m, 0.15f, r * 1.45f * grow, 0.9f, 4, -spin * 0.5f, 0.85f, left, DARK, GREEN, PALE);
        // the dark inner column, then the outer walls
        cone(m, 0, 0, 0, high, r * 0.16f, r * 1.05f, 1.6f, -spin * 1.3f, lx, lz, left, DARK, GREEN, 10, 24);
        funnel(m, 0, 0, 0, high, r * 0.24f, r * 1.15f, 1.6f, 15, m.some(18, 11), 2.0f, spin, r * 0.2f, lx, lz, left * 0.95f, DEEP, MINT, EDGE);
        // the crown it drags round at the top
        for (int k = 0; k < 2; k++) { int n = m.some(16, 9); float R = r * (1.5f - 0.35f * k); for (int j = 0; j < 3; j++) { for (int i = 0; i < n; i++) { float f = i / (n - 1f), a = -spin * (0.7f + 0.2f * k) + j * TAU / 3 + f * 2.4f + k; set(i, lx + cos(a) * R * (0.6f + 0.4f * f), high * (0.97f + 0.05f * k) + 0.3f * sin(f * 5 + t * 0.2f), lz + sin(a) * R * (0.6f + 0.4f * f), r * 0.28f * sin(PI * clamp(0.06f + 0.9f * f)), smooth(f * 3)); } strip(m, n, 2, DEEP, k == 0 ? MINT : GREEN, EDGE, left * grow); } }
        // what it has torn up
        for (int i = 0, n = m.some(14, 7); i < n; i++) { float f = frac(t * (0.012f + 0.008f * rnd(i, 3)) + rnd(i, 4)), a = -spin * (1.1f - 0.4f * f) + i * 2.4f, q = r * (0.4f + 1.1f * f * f) + 0.3f; rock(m, cos(a) * q + lx * f * f, high * f * 0.9f + 0.3f, sin(a) * q + lz * f * f, r * (0.07f + 0.05f * rnd(i, 5)) * left, a * 2, i % 3 == 0 ? 0xFF2F5A22 : 0xFF4A2F1A, i % 3 == 0 ? 0xFF7CC04A : 0xFFA87A4C); }
        leaves(m, 26, 0, 0, r * 0.4f, r * 1.5f, high, t, spin * 0.8f, 0.3f, left);
        if (t < 14) m.wave(0, 0.3f, 0, 0, 1, 0, r * 2.2f, t / 14, PALE);
    }

    // ------------------------------------------------------------------ Spirit of Zephyr: the great green sword of the west wind and its mantle, 30 seconds
    private static void zephyr(MagicMesh m, float t, float dur, float r) {
        float left = env(t, 3, dur, 20), in = ease(t / 14), a = 2.2f + t * 0.045f + 3 * (1 - in), q = 2.15f * r, x = cos(a) * q, z = sin(a) * q, y = 1.15f + 0.1f * sin(t * 0.13f) + 5 * (1 - in);
        PaintFigure.rest();
        ZEPHYR.draw(m, x, y - 0.6f, z, 0.052f * r, (float) Math.atan2(-cos(a), -sin(a)), -PI / 2, -99, 99, 0.1f, alpha(0xFFFFFFFF, left));
        m.halo(x, y + 0.6f, z, 0.6f, 1.5f * r, alpha(MINT, 0.3f * left));
        for (int s = 0; s < 2; s++) { int n = m.some(14, 8); for (int i = 0; i < n; i++) { float f = i / (n - 1f), g = a - 0.16f - 1.7f * (1 - f); set(i, cos(g) * q, y - 0.25f + 1.2f * s + 0.12f * sin(f * 6 + t * 0.3f), sin(g) * q, (0.17f - 0.07f * s) * f, smooth(f * 1.6f)); } strip(m, n, 1, DEEP, MINT, EDGE, left * 0.85f); }
        // the mantle: the wind that turns about the feet and waist
        float burst = 1 - smooth((t - 4) / 14);
        ring(m, 0.1f, (1.15f + 2.6f * ease(t / 9) * burst) * r, 0.34f + 0.5f * burst, 3, t * 0.2f, 0.7f, left, DARK, GREEN, PALE);
        ring(m, 0.55f, 0.95f * r, 0.13f, 3, -t * 0.27f, 0.55f, left * 0.85f, DEEP, MINT, EDGE);
        if (t < 30) funnel(m, 0, 0, 0, 3.4f * ease(t / 8), 0.9f, 2.0f, 1, 6, m.some(16, 9), 1.8f, t * 0.6f, 0.45f, 0, 0, burst, DEEP, MINT, EDGE);
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float f = frac(t * 0.025f + rnd(i, 1)), g = i * 2.4f + t * 0.1f, d = (0.8f + 0.8f * rnd(i, 2)) * r; m.sprite(SPARK, true, cos(g) * d, 0.1f + 2.6f * f, sin(g) * d, 0.09f * sin(PI * f), g, alpha(PALE, left)); }
        leaves(m, 9, 0, 0, 1.1f, 1.9f, 2.4f, t, -t * 0.16f, 0.16f, left);
    }

    // ------------------------------------------------------------------ Spirit's Hushed Dance: light as a feather; feathers and two quiet currents
    private static void dance(MagicMesh m, float t, float dur, float r) {
        float k = r / 0.8f, left = env(t, 3, dur, 20), in = ease(t / 12);
        for (int i = 0, n = m.some(10, 6); i < n; i++) {      // white feathers that rise and fall round you, never near the eyes
            float f = frac(t * 0.011f + i / (float) n), a = i * TAU / n * 3 + t * 0.055f, q = (1.55f + 0.55f * sin(f * PI) + 2 * (1 - in)) * k, y = 0.15f + 2.6f * f, lean = sin(t * 0.09f + i * 1.7f);
            feather(m, cos(a) * q, y, sin(a) * q, -sin(a) * 1.2f * k, 0.45f * lean * k, cos(a) * 1.2f * k, 0.15f * k, left * sin(PI * clamp(f * 0.96f + 0.02f)));
        }
        for (int s = 0; s < 2; s++) {      // the flow of mana she reads: two threads that weave past each other
            int n = m.some(30, 16);
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), a = (s == 0 ? 1 : -1) * (t * 0.11f + f * 4.2f) + s * PI, q = (1.1f + 0.35f * sin(a * 2 + s * PI)) * k; set(i, cos(a) * q, 0.45f + 0.35f * sin(a * 2) * (s == 0 ? 1 : -1) + 0.7f * s, sin(a) * q, 0.09f * k * f, smooth(f * 2) * (i == n - 1 ? 0.2f : 1)); }
            strip(m, n, 1, DEEP, s == 0 ? MINT : 0xFF8AD8F0, EDGE, left);
        }
        for (int j = 0; j < 2; j++) { float f = frac(t / 24f + j * 0.5f); m.wave(0, 0.06f, 0, 0, 1, 0, 1.9f * k, f, alpha(PALE, 0.7f * left)); }      // soundless steps
        if (t < 16) for (int i = 0, n = m.some(14, 8); i < n; i++) { float a = i * TAU / n, q = (0.5f + 2.4f * ease(t / 14)) * k; feather(m, cos(a) * q, 0.5f + 1.4f * rnd(i, 1), sin(a) * q, cos(a) * 1.0f, 0.3f, sin(a) * 1.0f, 0.14f * k, 1 - t / 16); }
    }

    /** One white feather along its quill from (x, y, z) - d/2: a bare shaft, two notched rows of barbs, a point. */
    private static void feather(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float half, float left) {
        for (int i = 0; i < 7; i++) { float f = i / 6f; set(i, x + dx * (f - 0.5f), y + dy * (f - 0.5f) + half * 0.8f * sin(PI * f), z + dz * (f - 0.5f), half * (i == 0 ? 0.05f : i == 1 ? 0.55f : i == 2 ? 1 : i == 3 ? 0.72f : i == 4 ? 0.82f : i == 5 ? 0.5f : 0.02f), 1); }
        for (int i = 0; i < 7; i++) {
            m.facing(SX[i], SY[i], SZ[i], G);
            float wx = dy * G[2] - dz * G[1], wy = dz * G[0] - dx * G[2], wz = dx * G[1] - dy * G[0], w = SW[i] / Math.max(1e-5f, len(wx, wy, wz)); wx *= w; wy *= w; wz *= w;
            m.node(SX[i] - wx, SY[i] - wy, SZ[i] - wz, .5f, .5f, alpha(PALE, left)); m.node(SX[i], SY[i], SZ[i], .5f, .5f, alpha(EDGE, left)); m.node(SX[i] + wx, SY[i] + wy, SZ[i] + wz, .5f, .5f, alpha(GREEN, left * 0.9f));
        }
        m.net(SOFT, false, 3);
        m.point(SX[0] - dx * 0.14f, SY[0] - dy * 0.14f, SZ[0] - dz * 0.14f, half * 0.16f, alpha(DEEP, left));
        for (int i = 0; i < 7; i++) m.point(SX[i], SY[i], SZ[i], half * 0.17f * (1 - i / 7f), alpha(DEEP, left));
        m.ribbon(SOFT, false, 1, 0);
    }

    // ------------------------------------------------------------------ Liable Tempest: a prison of wind, three great wheels round one eye, 5 seconds
    private static void tempest(MagicMesh m, float t, float dur, float r) {
        float left = env(t, 3, dur, 12), grow = back(t / 14), R = r * (0.3f + 0.7f * grow), cy = r * 0.42f;
        // the arms on the ground that haul everything to the middle
        for (int k = 0; k < 6; k++) {
            int n = m.some(18, 10);
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), q = R * 1.08f * (1 - f * 0.88f), a = k * TAU / 6 + f * 3.4f + t * 0.16f; set(i, cos(a) * q, 0.12f + 0.5f * f * f, sin(a) * q, r * 0.13f * sin(PI * clamp(0.08f + 0.85f * f)), smooth(f * 4)); }
            strip(m, n, 2, DARK, k % 2 == 0 ? GREEN : DEEP, k % 2 == 0 ? PALE : MINT, left);
        }
        ring(m, 0.1f, R, 0.4f, 8, -t * 0.09f, 0.8f, left, DARK, GREEN, EDGE);
        // the wheels: three great circles of wind that turn across one another
        for (int w = 0; w < 3; w++) {
            float roll = w * TAU / 3 + t * 0.045f, tilt = 0.95f + 0.12f * sin(t * 0.1f + w), spin = t * (0.33f + 0.05f * w) * (w == 1 ? -1 : 1);
            float ux = cos(roll), uz = sin(roll), vx = -sin(roll) * cos(tilt), vy = sin(tilt), vz = cos(roll) * cos(tilt);
            for (int arc = 0; arc < 3; arc++) {
                int n = m.some(18, 10);
                for (int i = 0; i < n; i++) { float f = i / (n - 1f), a = spin + (arc + f * 0.82f) * TAU / 3, c = cos(a) * R * 0.95f, s = sin(a) * R * 0.95f; set(i, ux * c + vx * s, Math.max(0.1f, cy + vy * s * 0.72f), uz * c + vz * s, r * 0.12f * (0.2f + 0.8f * f) * (i == n - 1 ? 0.2f : 1), smooth(f * 2)); }
                strip(m, n, 1, DARK, GREEN, EDGE, left * grow);
            }
        }
        // the eye of it: a tight knot of blades
        for (int i = 0; i < 6; i++) { float a = t * 0.55f + i * TAU / 6, b = t * 0.31f + i * 1.1f, fx = cos(a) * cos(b), fy = sin(b), fz = sin(a) * cos(b); crescent(m, fx * 0.9f, cy + fy * 0.9f, fz * 0.9f, fx, fy, fz, -sin(a), 0, cos(a), r * 0.19f * grow, 2.7f, r * 0.08f, left, EDGE, PALE, GREEN, DARK, 7); }
        m.halo(0, cy, 0, 0, r * 0.35f * (1 + 0.15f * sin(t * 1.3f)), alpha(MINT, 0.55f * left));
        for (int i = 0, n = m.some(20, 10); i < n; i++) { float f = frac(t * 0.05f + rnd(i, 1)), a = i * 2.4f + f * 4 + t * 0.1f, q = R * (1 - f); m.streak(RIBBON, true, cos(a) * q, 0.3f + (cy - 0.3f) * f + (rnd(i, 2) - 0.5f) * r * 0.5f * (1 - f), sin(a) * q, cos(a) * 1.3f, 0, sin(a) * 1.3f, 0.07f, alpha(EDGE, left * sin(PI * f)), alpha(MINT, 0)); }
        leaves(m, 18, 0, 0, r * 0.3f, r * 0.85f, r * 0.7f, t, -t * 0.3f, 0.24f, left);
        if (t < 12) m.wave(0, cy, 0, 0, 1, 0, r * 1.3f, t / 12, PALE);
    }

    // ------------------------------------------------------------------ Wind Blades Shower: four waves of swords out of a wheel of wind, 5 blocks round
    private static void shower(MagicMesh m, float t, float dur, float r) {
        float left = env(t, 2, dur, 7), k = r / 5;
        // the wheel in the sky they fall from
        float wheel = ease(t / 4) * (1 - smooth((t - 28) / 8));
        ring(m, 9.5f, r * 0.95f * wheel, 0.9f * k, 5, t * 0.35f, 0.85f, wheel, DARK, GREEN, PALE);
        ring(m, 9.7f, r * 0.5f * wheel, 0.55f * k, 4, -t * 0.5f, 0.8f, wheel, DEEP, MINT, EDGE);
        ring(m, 0.08f, r * ease(t / 6), 0.3f, 8, -t * 0.1f, 0.7f, left, DARK, GREEN, PALE);
        int each = m.some(7, 4);
        for (int w = 0; w < 4; w++) for (int i = 0; i < each; i++) {
            int id = w * 7 + i; float land = w * 8 + 3 + rnd(id, 1) * 1.5f, fall = 4.5f, time = (t - land + fall) / fall;
            if (time <= 0) continue;
            float a = id * 2.39996f, q = r * 0.95f * (float) Math.sqrt(rnd(id, 2)) + (rnd(id, 2) < 0.08f ? 0.8f : 0), x = cos(a) * q, z = sin(a) * q, f = Math.min(1, time), y = mix(9.2f, 1.5f * k, f * f * 0.6f + f * 0.4f), lx = (rnd(id, 3) - 0.5f) * 0.34f;
            float since = t - land, gone = smooth((since - 9) / 7); if (gone >= 1) continue;
            PaintFigure.rest();
            SWORD.draw(m, x, y, z, 0.085f * k, a * 3, PI / 2 + lx, Math.max(-y, -99), 99, 0.25f, alpha(0xFFFFFFFF, (1 - gone) * left));
            if (time < 1) { m.streak(STREAK, false, x, y + 0.6f, z, 0, 3.2f, 0, 0.2f, alpha(MINT, 0.9f), alpha(DEEP, 0)); m.streak(SOFT, true, x, y + 0.6f, z, 0, 2.6f, 0, 0.07f, alpha(EDGE, 0.9f), alpha(MINT, 0)); }
            else if (since < 6) {
                float o = since / 6; m.wave(x, 0.12f, z, 0, 1, 0, 1.7f * k, o, PALE);
                crescent(m, x + cos(a * 3) * 0.6f * ease(o * 2), 0.5f, z + sin(a * 3) * 0.6f * ease(o * 2), cos(a * 3), 0.25f, sin(a * 3), 0, 1, 0, 0.9f * k, 2.5f, 0.28f * k, 1 - o, EDGE, PALE, MINT, GREEN, 6);
            }
        }
        for (int i = 0, n = m.some(14, 7); i < n; i++) { float f = frac(t * 0.11f + rnd(i, 7)), a = i * 2.4f, q = r * (float) Math.sqrt(rnd(i, 8)); m.streak(RIBBON, true, cos(a) * q, 9 - 8 * f, sin(a) * q, 0, 1.8f, 0, 0.06f, alpha(PALE, wheel * sin(PI * f)), alpha(MINT, 0)); }
    }

    // ------------------------------------------------------------------ Spirit of Boreas: the halberd of the north wind, swung once right round, all turns to frost
    private static void boreas(MagicMesh m, float t, float dur, float r) {
        float k = r / 6, left = env(t, 1.5f, dur, 8), sw = smooth((t - 1) / 11), a = 2.6f - sw * TAU * 1.12f - 0.012f * t, x = cos(a) * 1.4f * k, z = sin(a) * 1.4f * k, born = back(t / 2.5f);
        PaintFigure.rest();
        HALBERD.draw(m, x, 2.35f, z, 0.08f * k * born, (float) Math.atan2(cos(a), sin(a)), PI / 2 + 0.24f, -99, 99, 0.1f, alpha(0xFFFFFFFF, left));
        // the arc of cold the blade cuts
        float swept = Math.min(TAU * 0.98f, sw * TAU * 1.12f), trail = left * (1 - smooth((t - 14) / 10));
        if (swept > 0.1f && trail > 0.03f) {
            int n = m.some(30, 16);
            for (int i = 0; i <= n; i++) { float f = i / (float) n, g = a + 0.04f + swept * (1 - f), w = smooth(f * 1.3f); for (int j = 0; j < 4; j++) { float q = (j == 0 ? 3.0f + 2.0f * (1 - f) : j == 1 ? 4.3f + 0.9f * (1 - f) : j == 2 ? 5.7f : 6.0f) * k; m.node(cos(g) * q, 0.8f + (j == 0 ? -0.25f : 0), sin(g) * q, .5f, .5f, alpha(j == 0 ? IDEEP : j == 1 ? ICE : j == 2 ? IPALE : IEDGE, trail * w * (j == 0 ? 0.35f : 0.95f))); } }
            m.net(SOFT, false, 4);
        }
        // the frost that breaks out of the ground behind it
        for (int i = 0, n = m.some(18, 10); i < n; i++) {
            float at = i / (float) n, g = 2.6f - at * TAU, born_ = 1 + 11 * at / 1.12f, up = back((t - born_) / 4), q = (4.3f + 1.6f * rnd(i, 1)) * k, gone = smooth((t - dur + 7) / 7);
            if (up <= 0) continue;
            for (int j = 0; j < 3; j++) { float h = (1.7f - 0.45f * j) * (0.7f + 0.6f * rnd(i, 2)) * up * k * (1 - gone), ga = g + (j - 1) * 0.11f, lean = 0.45f + 0.25f * j; spike(m, cos(ga) * (q - 0.2f * j), 0, sin(ga) * (q - 0.2f * j), cos(ga) * h * lean, h, sin(ga) * h * lean, 0.24f * k * (1 - 0.2f * j), 0.28f, 1, IDEEP, IEDGE, left); }
        }
        ring(m, 0.12f, r * ease(t / 9), 1.1f * k, 6, -t * 0.2f, 0.9f, left, IDEEP, ICE, IEDGE);
        ring(m, 0.7f, r * 0.55f * ease(t / 9), 0.25f * k, 5, -t * 0.34f, 0.7f, left * 0.9f, IDEEP, ICE, IEDGE);
        for (int i = 0, n = m.some(30, 14); i < n; i++) { float f = frac(t * 0.035f + rnd(i, 3)), g = i * 2.4f - t * 0.17f, q = r * (0.3f + 0.75f * rnd(i, 4)) * ease(t / 10); m.sprite(i % 3 == 0 ? SPARK : SOFT, true, cos(g) * q, 0.2f + 3 * f, sin(g) * q, (i % 3 == 0 ? 0.18f : 0.09f) * k, g, alpha(IEDGE, left * sin(PI * f))); }
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float g = i * TAU / n + 0.3f, q = r * 0.95f * ease(t / 10); m.sprite(SMOKE, false, cos(g) * q, 0.55f, sin(g) * q, 1.2f * k, g + t * 0.1f, alpha(0xFFDDF2FF, 0.55f * left * ease(t / 6))); }
        if (t < 10) m.wave(0, 0.5f, 0, 0, 1, 0, r * 1.25f, t / 10, IPALE);
    }

    // ------------------------------------------------------------------ Spirit of Notos: the south wind stands as a shield: four great round wards and a low dome
    private static void notos(MagicMesh m, float t, float dur, float r) {
        float left = env(t, 3, dur, 10), grow = back(t / 10), R = r * (0.4f + 0.6f * grow);
        for (int i = 0; i < 4; i++) {
            float a = i * PI / 2 + t * 0.055f, cx = cos(a) * R * 0.92f, cz = sin(a) * R * 0.92f, tx = -sin(a), tz = cos(a), S = 1.55f * r / 5 * grow;
            for (int arm = 0; arm < 3; arm++) {      // each ward: three arms wound into a disc, turning
                int n = m.some(18, 10);
                for (int j = 0; j < n; j++) { float f = j / (n - 1f), g = arm * TAU / 3 + f * 4.4f - t * 0.5f, q = S * (0.1f + 0.9f * f), u = cos(g) * q, v = sin(g) * q; set(j, cx + tx * u, 1.55f * r / 5 + v, cz + tz * u, S * 0.2f * sin(PI * clamp(0.1f + 0.82f * f)), 1); }
                strip(m, n, 1, YDEEP, arm == 0 ? YMID : GREEN, arm == 0 ? YEDGE : PALE, left);
            }
            int n = m.some(20, 12);
            for (int j = 0; j < n; j++) { float g = j * TAU / (n - 1) + t * 0.2f, u = cos(g) * S * 1.05f, v = sin(g) * S * 1.05f; set(j, cx + tx * u, 1.55f * r / 5 + v, cz + tz * u, S * 0.09f, 1); }
            strip(m, n, 1, DARK, YMID, YEDGE, left);
            m.halo(cx, 1.55f * r / 5, cz, 0.3f, S, alpha(YPALE, 0.35f * left));
        }
        ring(m, 0.1f, R, 0.5f, 4, t * 0.14f, 0.92f, left, YDEEP, YMID, YEDGE);
        ring(m, 1.6f * r / 5, R * 0.93f, 0.13f, 4, -t * 0.2f, 0.8f, left * 0.9f, DEEP, MINT, EDGE);
        ring(m, 3.3f * r / 5, R * 0.68f, 0.18f, 3, t * 0.24f, 0.75f, left * 0.8f, DEEP, MINT, EDGE);
        for (int i = 0; i < 4; i++) {      // ribs of the dome, up from the ground between the wards
            float a = i * PI / 2 + PI / 4 + t * 0.055f; int n = m.some(12, 7);
            for (int j = 0; j < n; j++) { float f = j / (n - 1f), g = f * 1.25f, q = R * cos(g); set(j, cos(a) * q, 0.1f + 4.4f * r / 5 * sin(g) * grow, sin(a) * q, 0.14f * (1 - 0.7f * f), 1); }
            strip(m, n, 1, DEEP, MINT, EDGE, left * 0.75f);
        }
        for (int i = 0, n = m.some(16, 8); i < n; i++) { float f = frac(t * 0.045f + rnd(i, 1)), a = i * 2.4f, q = R * (0.45f + 0.75f * f); m.streak(RIBBON, true, cos(a) * q, 0.3f + 2.6f * rnd(i, 2), sin(a) * q, cos(a) * 1.0f, 0, sin(a) * 1.0f, 0.06f, alpha(PALE, 0), alpha(YEDGE, left * sin(PI * f))); }
        leaves(m, 10, 0, 0, r * 0.8f, r * 1.1f, 2.6f, t, -t * 0.12f, 0.2f, left);
        if (t < 12) m.wave(0, 0.5f, 0, 0, 1, 0, r * 1.2f, t / 12, YPALE);
    }

    // ------------------------------------------------------------------ Saint Spirit of Zephyr: the saint's wings of wind open round you, a crown of crosses, a storm thrown outward
    private static void saint(MagicMesh m, float t, float dur, float r) {
        float k = r / 6, left = env(t, 1.5f, dur, 9), open = back(t / 9);
        // the storm thrown out: a wall of wind that runs to the edge
        float run = ease(t / 12), wall = left * (1 - smooth((t - 9) / 9));
        if (wall > 0.03f) funnel(m, 0, 0, 0, 1.6f * k * ease(t / 5), 1.0f + r * 0.8f * run, 1.4f + r * 0.95f * run, 1, 14, m.some(12, 8), 1.0f, t * 0.45f, 0.55f * k, 0, 0, wall, DARK, GREEN, PALE);
        // the eight wings of the saint's wind: great feathered blades that unfold round you
        for (int i = 0; i < 8; i++) {
            float a = i * TAU / 8 + PI / 8 + t * 0.02f, c = cos(a), s = sin(a), big = (i % 2 == 0 ? 1 : 0.7f) * k;
            for (int q = 0; q < 4; q++) {      // four pinions, the upper the longest
                int n = m.some(9, 6); float lift = 1.45f - q * 0.27f, long_ = (4.0f - q * 0.6f) * big * open;
                for (int j = 0; j < n; j++) { float f = j / (n - 1f), out = 1.25f + long_ * f * cos(lift * (1 - 0.3f * f)) * 0.7f, y = 0.9f - q * 0.17f + long_ * f * sin(lift * (1 - 0.3f * f)) - 0.6f * f * f * big; set(j, c * out, Math.max(0.05f, y), s * out, (0.08f + 0.26f * sin(PI * clamp(f * 0.85f + 0.08f))) * big * (j == n - 1 ? 0.1f : 1), 1); }
                strip(m, n, 0, DEEP, q == 0 ? PALE : q % 2 == 1 ? MINT : GREEN, EDGE, left);
                if (q == 0) thread(m, n, 1, 0.04f, EDGE, left * 0.8f);
            }
        }
        // the crown: linked crosses over the head
        float cy = 2.75f + 0.08f * sin(t * 0.3f), cr = 0.75f * open, spin = t * 0.07f;
        for (int i = 0; i < 8; i++) {
            float a = spin + i * TAU / 8, c = cos(a), s = sin(a), x = c * cr, z = s * cr, h = i % 2 == 0 ? 0.34f : 0.22f;
            box(m, x, cy, z, 0.035f * c, 0, 0.035f * s, 0, h, 0, -0.035f * s, 0, 0.035f * c, GREEN, EDGE, left);
            box(m, x, cy + h * 0.35f, z, 0.035f * c, 0, 0.035f * s, 0, 0.035f, 0, -0.13f * s, 0, 0.13f * c, GREEN, EDGE, left);
            float a2 = a + TAU / 16, x2 = cos(a2) * cr, z2 = sin(a2) * cr;
            box(m, x2, cy - h * 0.0f, z2, 0.025f * cos(a2), 0, 0.025f * sin(a2), 0, 0.03f, 0, -0.29f * sin(a2) * cr / 0.75f, 0, 0.29f * cos(a2) * cr / 0.75f, DEEP, MINT, left);
        }
        m.halo(0, cy, 0, 0, 1.0f, alpha(PALE, 0.35f * left));
        ring(m, 0.1f, r * run, 1.2f * k, 6, t * 0.22f, 0.9f, left, DARK, GREEN, EDGE);
        m.wave(0, 0.25f, 0, 0, 1, 0, r * 1.2f, clamp(t / 12), EDGE); m.wave(0, 1.0f, 0, 0, 1, 0, r, clamp((t - 4) / 12), MINT);
        for (int i = 0, n = m.some(14, 8); i < n; i++) { float a = i * TAU / n, o = clamp(t / 16), q = 1.4f + (r - 1.4f) * ease(o); if (o < 1) crescent(m, cos(a) * q, 0.6f + 0.8f * (i % 2), sin(a) * q, cos(a), 0.45f, sin(a), -sin(a), 0, cos(a), 1.1f * k, 2.5f, 0.42f * k, (1 - o * o) * left, EDGE, PALE, MINT, DEEP, 7); }
        leaves(m, 18, 0, 0, 1.0f, r * 0.45f, 3.6f, t, -t * 0.25f, 0.14f, left);
    }
}
