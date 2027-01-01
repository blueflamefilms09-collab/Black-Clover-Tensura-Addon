package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowWet.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Gel Magic: clear lilac jelly that wobbles, stretches and sticks, a solid cube inside each lump, white light on it. */
final class GelSpells extends MagicArt {
    private static final String[] PAGES = {"gel_strike", "sticky_gel", "gel_burst", "bouncy_gel_pad", "gel_smother", "gel_antidote", "absorbing_gel", "gel_skin", "gel_mire",
        "sticky_salamander", "huge_sticky_salamander", "jelly_cocoon", "gel_whip", "gel_mortar", "gel_flood", "ultimate_gel"};
    private static final int KIT = picture("magic_kit_gel");
    private static final PaintFigure SAL = new PaintFigure("gel_salamander", KIT), FIST = new PaintFigure("gel_fist", KIT);
    private static final int LOW = 0xFF432A84, HIGH = 0xFFC4A8F8, WHITE = 0xFFFFFFFF, ROSE = 0xFFEAC0FF, DEEP = 0xFF2A1266, CORE = 0xFF8456E0, RIM = 0xFF3C2090, EDGE = 0xFF22095A;
    private static final int SICK = 0xFF2E5A18, SICKLIT = 0xFF9BE04A;
    private static final float[] E = new float[9];                                  // the way a lump is turned: ahead, up, side

    @Override String[] pages() { return PAGES; }
    @Override boolean turns(int spell) { return spell == 7; }
    @Override float blow(int spell, float dur) { return spell == 15 && dur > 150 + 20 ? 150 : -1; }
    static float dark(float t, float hit, float most) { float e = t - hit; return e < 0 || e > 8 ? 0 : most * smooth(e / 1.2f) * (1 - smooth((e - 2.5f) / 5.5f)); }

    // ------------------------------------------------------------------ the gel itself
    /** Turns the next lumps: {@code yaw} round y, {@code tip} rolls them forward. */
    private static void face(float yaw, float tip) {
        float c = cos(yaw), s = sin(yaw), ct = cos(tip), st = sin(tip);
        E[0] = c * ct; E[1] = -st; E[2] = s * ct; E[3] = c * st; E[4] = ct; E[5] = s * st; E[6] = -s; E[7] = 0; E[8] = c;
    }

    /** 0 beside your own eyes, 1 from two and a half blocks: the gel never fills the view. */
    private static float near(MagicMesh m, float x, float y, float z) { return smooth((len(m.eye(0) - x, m.eye(1) - y, m.eye(2) - z) - nearFrom) / 1.8f); }
    private static float nearFrom;

    /** A solid little cube, the crumbs of the gel. */
    private static void bit(MagicMesh m, float x, float y, float z, float s, float turn) {
        s *= near(m, x, y, z); if (s < 0.015f) return; float c = cos(turn) * s, d = sin(turn) * s, u = sin(turn * 0.7f) * 0.35f;
        box(m, x, y, z, c, u * s, d, -u * d, s, u * c, -d, 0, c, RIM, HIGH, 1);
    }

    /** Lumps the shot leaves hanging along its way from x0 to {@code far}, drifting out to the sides and sagging. */
    private static void trail(MagicMesh m, float t, float dur, float x0, float far, float wide, float size, float arc) {
        for (int i = 1, n = m.some(14, 8); i <= n; i++) {
            float f = i / (n + 1f), age = t - dur * f; if (age <= 0) continue;
            float z = (i % 2 == 0 ? 1 : -1) * (0.5f + wide * ease(age / 6)) * (0.7f + 0.6f * rnd(i, 7)), h = size * (0.7f + 0.6f * rnd(i, 9)) * (1 - clamp(age / 24));
            face(age * 0.2f + i, i); lump(m, mix(x0, far, f), arc * sin(PI * f) + (rnd(i, 8) - 0.35f) * 0.8f - 0.012f * age * age, z, h, h, h, 0.6f, 0.36f, t, i, 1);
        }
    }

    /** The twelve dark edges of a lump of gel, and a light line along the four upper ones. */
    private static void edges(MagicMesh m, float x, float y, float z, float a, float b, float c, float left) {
        float w = 0.018f + 0.040f * Math.min(1, Math.max(a, Math.max(b, c)));
        for (int g = 0; g < 3; g++) for (int k = 0; k < 4; k++) {
            float s1 = k % 2 == 0 ? 1 : -1, s2 = k < 2 ? 1 : -1;
            boolean top = g != 1 && (g == 0 ? s1 : s2) > 0;                              // g is the way the edge runs: 0 ahead, 1 up, 2 side
            for (int i = 0; i < 3; i++) {
                float u = i - 1, q = i == 1 ? 0.965f : 0.915f, qa = (g == 0 ? u : s1) * a * q, qb = (g == 1 ? u : g == 0 ? s1 : s2) * b * q, qc = (g == 2 ? u : s2) * c * q;
                m.point(x + E[0] * qa + E[3] * qb + E[6] * qc, y + E[1] * qa + E[4] * qb + E[7] * qc, z + E[2] * qa + E[5] * qb + E[8] * qc, top ? w * 0.8f : w, alpha(top ? 0xFFF2E6FF : EDGE, left * (top ? 0.95f : 0.8f)));
            }
            m.ribbon(MOON, false, 0, 0.5f);
        }
    }

    /** A clear lump of gel with half sizes a (ahead), b (up), c (side): a cube with soft corners, its rim thicker, a solid cube inside ({@code core} of its size) and square glints. {@code left} fades it. */
    private static void lump(MagicMesh m, float x, float y, float z, float a, float b, float c, float core, float thick, float t, int seed, float left) {
        float by = near(m, x, y, z); left *= by; a *= by; b *= by; c *= by;
        if (left < 0.04f || a < 0.02f || b < 0.02f) return;
        if (core > 0) {
            float k = Math.min(0.66f, core * 1.12f) * (0.95f + 0.05f * sin(t * 0.5f + seed)), r = 0.22f * sin(t * 0.21f + seed * 2.1f), cr = cos(r), sr = sin(r);
            box(m, x, y - 0.06f * b, z, (E[0] * cr + E[6] * sr) * a * k, (E[1] * cr + E[7] * sr) * a * k, (E[2] * cr + E[8] * sr) * a * k, E[3] * b * k, E[4] * b * k, E[5] * b * k,
                (E[6] * cr - E[0] * sr) * c * k, (E[7] * cr - E[1] * sr) * c * k, (E[8] * cr - E[2] * sr) * c * k, DEEP, CORE, left);
        }
        int n = m.some(3, 2); if (Math.max(a, Math.max(b, c)) < 0.3f) n = 2;
        for (int f = 0; f < 6; f++) {
            int g = f / 2; float s = f % 2 == 0 ? 1 : -1, half = g == 0 ? a : g == 1 ? b : c, nx = E[g * 3] * s, ny = E[g * 3 + 1] * s, nz = E[g * 3 + 2] * s;
            float see = nx * (m.eye(0) - x - nx * half) + ny * (m.eye(1) - y - ny * half) + nz * (m.eye(2) - z - nz * half);
            if (see <= 0) continue;
            for (int j = 0; j <= n; j++) for (int i = 0; i <= n; i++) {
                float u = -1 + 2f * i / n, v = -1 + 2f * j / n, p0 = g == 0 ? s : g == 1 ? v : u, p1 = g == 1 ? s : g == 2 ? v : u, p2 = g == 2 ? s : g == 0 ? v : u, l = len(p0, p1, p2),
                    k = 0.68f + 0.40f / l + 0.04f * sin(t * 0.55f + seed + p0 * 1.7f + p1 * 2.3f + p2 * 1.1f), qa = p0 * a * k, qb = p1 * b * k, qc = p2 * c * k,
                    px = x + E[0] * qa + E[3] * qb + E[6] * qc, py = y + E[1] * qa + E[4] * qb + E[7] * qc, pz = z + E[2] * qa + E[5] * qb + E[8] * qc,
                    mx = 0.55f * p0 / l + (g == 0 ? s * 0.45f : 0), my = 0.55f * p1 / l + (g == 1 ? s * 0.45f : 0), mz = 0.55f * p2 / l + (g == 2 ? s * 0.45f : 0),
                    wx = E[0] * mx + E[3] * my + E[6] * mz, wy = E[1] * mx + E[4] * my + E[7] * mz, wz = E[2] * mx + E[5] * my + E[8] * mz;
                boolean edge = i == 0 || j == 0 || i == n || j == n;
                int col = wet(m, px, py, pz, wx, wy, wz, 1);
                if (edge) col = blend(col, EDGE, 0.55f);
                m.node(px, py, pz, 0.5f, 0.5f, alpha(col, left * clamp(edge ? thick + 0.55f : thick * 0.82f)));
            }
            m.net(SOFT, false, n + 1);
            if (g == 1 && s > 0 || g != 1 && see > 0.6f * len(m.eye(0) - x, m.eye(1) - y, m.eye(2) - z)) {          // the square glint of a slime block
                for (int j = 0; j < 2; j++) for (int i = 0; i < 2; i++) {
                    float u = -0.72f + 0.50f * i, v = 0.22f + 0.50f * j, p0 = g == 0 ? s * 1.02f : g == 1 ? v : u, p1 = g == 1 ? s * 1.02f : g == 2 ? v : u, p2 = g == 2 ? s * 1.02f : g == 0 ? v : u, k = 0.68f + 0.40f / len(p0, p1, p2), qa = p0 * a * k, qb = p1 * b * k, qc = p2 * c * k;
                    m.node(x + E[0] * qa + E[3] * qb + E[6] * qc, y + E[1] * qa + E[4] * qb + E[7] * qc, z + E[2] * qa + E[5] * qb + E[8] * qc, 0.5f, 0.5f, alpha(WHITE, left));
                }
                m.net(SOFT, false, 2);
                for (int j = 0; j < 2; j++) for (int i = 0; i < 2; i++) {                // and the small one low in the far corner
                    float u = 0.40f + 0.24f * i, v = -0.62f + 0.24f * j, p0 = g == 0 ? s * 1.02f : g == 1 ? v : u, p1 = g == 1 ? s * 1.02f : g == 2 ? v : u, p2 = g == 2 ? s * 1.02f : g == 0 ? v : u, k = 0.68f + 0.40f / len(p0, p1, p2), qa = p0 * a * k, qb = p1 * b * k, qc = p2 * c * k;
                    m.node(x + E[0] * qa + E[3] * qb + E[6] * qc, y + E[1] * qa + E[4] * qb + E[7] * qc, z + E[2] * qa + E[5] * qb + E[8] * qc, 0.5f, 0.5f, alpha(WHITE, left * 0.8f));
                }
                m.net(SOFT, false, 2);
            }
        }
        if (Math.max(a, Math.max(b, c)) >= 0.3f && m.some(3, 1) > 1) edges(m, x, y, z, a, b, c, left);
    }

    /** A sticky string from one place to another: thick at both ends, thin and sagging in the middle. */
    private static void thread(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float sag, float r, float left) {
        r *= Math.min(near(m, (x0 + x1) * 0.5f, (y0 + y1) * 0.5f, (z0 + z1) * 0.5f), Math.min(near(m, x0, y0, z0), near(m, x1, y1, z1)));
        if (r < 0.015f || left < 0.04f) return;
        int n = m.some(7, 5);
        for (int i = 0; i < n; i++) { float f = i / (n - 1f), h = sin(PI * f); X[i] = mix(x0, x1, f); Y[i] = mix(y0, y1, f) - sag * h; Z[i] = mix(z0, z1, f); W[i] = r * (1 - 0.68f * h); }
        dye(LOW, HIGH, WHITE); rope(m, n, 5, left);
    }

    /** A drop that flies along v. */
    private static void drop2(MagicMesh m, float x, float y, float z, float vx, float vy, float vz, float r, float t, int seed) { dye(LOW, HIGH, WHITE); glob(m, x, y, z, vx, vy, vz, r, 0.9f, t, seed, 6, 1); }

    /** A ring of standing gel: a clear band with a fat solid lip on top. */
    private static void wall(MagicMesh m, float y, float r, float high, float lip, float t, int seed, float left) {
        if (r < 0.05f || left < 0.04f || high < 0.02f) return;
        int n = m.some(30, 16);
        for (int k = 0; k < 3; k++) for (int i = 0; i <= n; i++) {
            float a = TAU * (i % n) / n, wave = 1 + 0.16f * sin(a * 5 + t * 0.5f + seed) + 0.10f * sin(a * 9 - t * 0.35f), q = r * (k == 0 ? 1.06f : k == 1 ? 0.98f : 1.01f), h = k == 0 ? 0.01f : k == 1 ? high * 0.55f * wave : high * wave;
            m.node(cos(a) * q, y + h, sin(a) * q, 0.5f, 0.5f, alpha(k == 0 ? EDGE : k == 1 ? blend(LOW, HIGH, 0.45f) : ROSE, left * (k == 1 ? 0.62f : 0.95f) * near(m, cos(a) * q, y + h, sin(a) * q)));
        }
        m.net(SOFT, false, n + 1);
        if (lip > 0) {
            n = m.some(24, 14);
            for (int i = 0; i <= n; i++) { float a = TAU * (i % n) / n, wave = 1 + 0.16f * sin(a * 5 + t * 0.5f + seed) + 0.10f * sin(a * 9 - t * 0.35f); X[i] = cos(a) * r * 1.01f; Y[i] = y + high * wave; Z[i] = sin(a) * r * 1.01f; W[i] = lip * (0.7f + 0.5f * (0.5f + 0.5f * sin(a * 7 + seed))) * near(m, X[i], Y[i], Z[i]); }
            dye(LOW, HIGH, WHITE); rope(m, n + 1, 5, left);
        }
    }
    /** A skin of gel on the ground to radius r: {@code mid} high in the middle, {@code rim} high at the edge, waves running (out if {@code run} &gt; 0, in if below). */
    private static void pool(MagicMesh m, float r, float mid, float rim, float run, float t, float thick, float left) {
        if (r < 0.1f || left < 0.04f) return;
        int n = m.some(28, 16), rows = m.some(6, 4);
        for (int k = 0; k <= rows + 1; k++) for (int i = 0; i <= n; i++) {
            float a = TAU * (i % n) / n, f = Math.min(1, k / (float) rows), edge = 1 + 0.05f * sin(a * 5 + 1.3f) + 0.04f * sin(a * 9 + t * 0.05f), q = r * edge * (k > rows ? 1.03f : f), w = sin(f * r * 2.6f - t * run + 0.7f * sin(a * 3)),
                y = k > rows ? 0.012f : 0.03f + mix(mid, rim, f * f * f) * (1 + 0.45f * w), slope = k > rows ? 2 : -0.55f * cos(f * r * 2.6f - t * run), px = cos(a) * q, pz = sin(a) * q;
            int col = wet(m, px, y, pz, cos(a) * slope, 1, sin(a) * slope, 1);
            col = blend(blend(col, 0xFF6A44BC, 0.5f), w > 0.55f ? ROSE : w < -0.5f ? DEEP : 0xFF6A44BC, 0.55f);
            if (k >= rows) col = blend(col, EDGE, 0.6f);
            m.node(px, y, pz, 0.5f, 0.5f, alpha(col, left * (k >= rows ? clamp(thick + 0.35f) : thick)));
        }
        m.net(SOFT, false, n + 1);
        for (int i = 0, c = m.some(14, 7); i < c; i++) {                                  // square shines on the skin of it
            float a = i * 2.39996f + 0.7f, q = r * (0.2f + 0.65f * (float) Math.sqrt((i + 0.5f) / c)), s = Math.min(0.22f, r * 0.05f) * (0.6f + 0.7f * rnd(i, 3)), px = cos(a) * q, pz = sin(a) * q, y = 0.06f + mix(mid, rim, (q / r) * (q / r) * (q / r)) * 1.5f, on = left * (0.55f + 0.45f * sin(t * 0.17f + i * 2.1f));
            m.node(px - s, y, pz - s * 0.6f, 0.5f, 0.5f, alpha(WHITE, on)); m.node(px + s, y, pz - s * 0.6f, 0.5f, 0.5f, alpha(WHITE, on)); m.node(px - s, y, pz + s * 0.6f, 0.5f, 0.5f, alpha(WHITE, on)); m.node(px + s, y, pz + s * 0.6f, 0.5f, 0.5f, alpha(WHITE, on)); m.net(SOFT, false, 2);
        }
    }

    /** Lumps that fly out of one place and fall to the ground, where they lie flat. */
    private static void spray(MagicMesh m, float x, float y, float z, float reach, float size, float e, int many, int salt, float ground, float t) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, n = m.some(many, many / 2); i < n; i++) {
            float a = i * 2.4f + salt, d = reach * (0.45f + 0.55f * rnd(i, salt)) * ease(e * 1.5f), py = y + reach * ((1.3f + 1.4f * rnd(i, salt + 3)) * e - 2.6f * e * e), s = size * (0.6f + 0.7f * rnd(i, salt + 1)) * (1 - smooth((e - 0.75f) / 0.25f));
            if (py < ground + s) py = ground + s * 0.5f;
            bit(m, x + cos(a) * d, py, z + sin(a) * d, s, a + t * 0.3f);
        }
    }

    /** A small cross of light, what mends. */
    private static void mend(MagicMesh m, float x, float y, float z, float s) {
        if (s < 0.01f) return; float ax = m.eye(2) - z, az = x - m.eye(0), l = Math.max(1e-4f, len(ax, 0, az)); ax = ax / l * s; az = az / l * s;
        box(m, x, y, z, ax, 0, az, 0, s * 0.34f, 0, -az * 0.3f, 0, ax * 0.3f, 0xFFE0A8F0, WHITE, 1);
        box(m, x, y, z, ax * 0.34f, 0, az * 0.34f, 0, s, 0, -az * 0.3f, 0, ax * 0.3f, 0xFFE0A8F0, WHITE, 1);
    }

    /** An arrow that the gel holds: {@code x,y,z} the head, d the way it flew. */
    private static void arrow(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float s) {
        axes(dx, dy, dz); float fx = F[0], fy = F[1], fz = F[2], ax = F[3], ay = F[4], az = F[5], bx = F[6], by = F[7], bz = F[8];
        box(m, x - fx * 0.45f * s, y - fy * 0.45f * s, z - fz * 0.45f * s, fx * 0.45f * s, fy * 0.45f * s, fz * 0.45f * s, ax * 0.035f * s, ay * 0.035f * s, az * 0.035f * s, bx * 0.035f * s, by * 0.035f * s, bz * 0.035f * s, 0xFF4A2A18, 0xFFB08050, 1);
        box(m, x + fx * 0.06f * s, y + fy * 0.06f * s, z + fz * 0.06f * s, fx * 0.09f * s, fy * 0.09f * s, fz * 0.09f * s, ax * 0.08f * s, ay * 0.08f * s, az * 0.08f * s, bx * 0.03f * s, by * 0.03f * s, bz * 0.03f * s, 0xFF55596A, 0xFFDDE2F0, 1);
        for (int i = 0; i < 2; i++) box(m, x - fx * 0.82f * s, y - fy * 0.82f * s, z - fz * 0.82f * s, fx * 0.12f * s, fy * 0.12f * s, fz * 0.12f * s, (i == 0 ? ax : bx) * 0.12f * s, (i == 0 ? ay : by) * 0.12f * s, (i == 0 ? az : bz) * 0.12f * s, (i == 0 ? bx : ax) * 0.012f * s, (i == 0 ? by : ay) * 0.012f * s, (i == 0 ? bz : az) * 0.012f * s, 0xFFA8A8B8, WHITE, 1);
    }

    // ------------------------------------------------------------------ casts
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        dye(LOW, HIGH, WHITE); nearFrom = 0.8f;
        switch (spell) {
            case 0 -> fist(m, t, dur, len, p);
            case 1 -> glue(m, t, dur, len, p);
            case 4 -> pour(m, t, dur, len, p);
            case 9, 10 -> swim(m, t, len, spell == 10);
            case 12 -> whip(m, t, dur, len, p);
            case 13 -> mortar(m, t, dur, len, p);
            default -> { return false; }
        }
        return true;
    }

    /** Gel Strike: a great fist of gel punches down the line, a bow wave of crumbs peeling off to both sides. */
    private static void fist(MagicMesh m, float t, float dur, float len, float p) {
        nearFrom = 2.2f;
        float far = Math.max(2, len), x = 1.3f + (far - 1.3f) * clamp(t / dur), s = 1.3f * p * ease(0.45f + t / 4), gone = 1 - smooth((t - dur + 2) / 2);
        float ring = t / 6f;
        if (ring < 1) for (int i = 0, n = m.some(14, 8); i < n; i++) { float a = i * TAU / n, q = (0.6f + 1.5f * ease(ring)) * p; bit(m, 1.5f, sin(a) * q * 0.85f, cos(a) * q, 0.17f * p * (1 - ring * 0.7f), a + t); }
        for (int i = 0, n = m.some(20, 10); i < n; i++) {                              // the wave it shoves aside
            float born = i * dur / n, age = t - born; if (age <= 0 || age > 7) continue;
            float bx = 1.3f + (far - 1.3f) * born / dur, side = i % 2 == 0 ? 1 : -1, out = side * p * (0.6f + 0.30f * age), up = p * ((i % 4 < 2 ? 0.20f : -0.05f) * age - 0.016f * age * age);
            bit(m, bx + 0.25f * age, up, out, 0.20f * p * (1 - age / 7.5f), born + age * 0.5f);
        }
        if (x > 2.2f) for (int side = -1; side < 2; side += 2) {                        // the bow wave: a clear sheet thrown out to each side
            int n = m.some(10, 7); float back = Math.min(x - 1.6f, 6.5f * p);
            for (int j = 0; j <= 2; j++) for (int i = 0; i <= n; i++) {
                float f = i / (float) n, v = j / 2f, qx = x - 0.2f * s - back * f, spread = (0.55f * s + 2.1f * p * (float) Math.sqrt(f)) * (0.35f + 0.65f * v), qz = side * spread, qy = -0.25f * s + v * s * (0.55f + 0.5f * sin(f * 9 - t * 1.3f)) * (1 - f * 0.6f);
                m.node(qx, qy, qz, 0.5f, 0.5f, alpha(j == 2 ? ROSE : j == 1 ? HIGH : LOW, gone * (j == 2 ? 0.9f : 0.55f) * (1 - f * 0.8f) * near(m, qx, qy, qz)));
            }
            m.net(SOFT, false, n + 1);
        }
        trail(m, t, dur, 1.3f, far, 1.7f * p, 0.34f * p, 0);
        if (x > 2.5f) {
            int n = 9; float tail = Math.max(1.0f, x - 6 * p);
            for (int k = -1; k < 2; k++) {                                              // the stretched gel behind the knuckles
                for (int i = 0; i < n; i++) { float f = i / (n - 1f); X[i] = mix(tail, x - 0.7f * p, f); Y[i] = (k == 0 ? 0.32f : -0.22f) * s * f + 0.10f * p * sin(f * 7 - t * 1.4f + k * 2); Z[i] = k * s * (0.55f * f + 0.55f * (1 - f) * sin(PI * f) + 0.15f * sin(f * 5 - t)); W[i] = (k == 0 ? 0.24f : 0.17f) * s * f * f + 0.02f; }
                dye(LOW, HIGH, WHITE); rope(m, n, 6, gone);
            }
        }
        if (near(m, x, 0, 0) > 0.5f) FIST.draw(m, x, 0, 0, 0.102f * s, PI / 2, 0, -99, 99, 0.1f, 0xFFFFFFFF);
        face(0, 0); lump(m, x - 0.15f * s, 0, 0, 1.02f * s, 0.78f * s, 0.98f * s, 0, 0.14f, t, 1, gone);
        for (int i = 1; i < 4; i++) { float bx = x - (0.9f + 0.95f * i) * p; if (bx < 1.5f) break; face(0, t * 0.5f + i); float q = (0.42f - 0.09f * i) * p; lump(m, bx, 0.28f * p * sin(t + i * 2.2f), 0.5f * p * cos(t * 0.8f + i * 2), q * 1.3f, q, q, 0.5f, 0.3f, t, i, gone); }
    }

    /** Sticky Gel: a fat tumbling cube of glue, strings still hanging on to the hand's side and tearing. */
    private static void glue(MagicMesh m, float t, float dur, float len, float p) {
        float far = Math.max(2, len), x = 1.4f + (far - 1.4f) * clamp(t / dur), s = 0.95f * p * ease(0.5f + t / 5), y = 1.25f * sin(PI * clamp(t / dur)), tear = smooth((t - 4) / 4);
        for (int k = -1; k < 2; k += 2) for (int j = 0; j < 2; j++) {
            float z0 = k * (1.35f - 0.3f * j), y0 = -0.55f + 0.9f * j;
            if (tear < 0.5f) thread(m, 1.0f, y0, z0, x - 0.6f * s, y + (j - 0.5f) * s, k * 0.6f * s, 0.25f + 0.5f * tear, 0.14f * p * (1 - tear), 1);
            else { float q = 1 - smooth((t - 8) / 5); thread(m, 1.0f, y0, z0, 1.0f + 1.6f * q, y0 - 0.5f, z0 * 0.8f, 0.2f, 0.11f * p * q, 1); thread(m, x - 0.6f * s, y + (j - 0.5f) * s, k * 0.6f * s, x - 0.6f * s - 2.2f * q, y - 0.3f + (j - 0.5f) * s, k * (0.6f + 0.8f * q) * s, 0.25f, 0.13f * p * q, 1); }
        }
        trail(m, t, dur, 1.4f, far, 1.2f * p, 0.28f * p, 1.25f);
        face(0.5f * sin(t * 0.45f), t * 0.42f); float st = 1 + 0.16f * sin(t * 0.9f);
        lump(m, x, y, 0, s * st, s / st, s / st, 0.55f, 0.36f, t, 3, 1);
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float born = i * dur / n, age = t - born; if (age <= 0 || age > 6) continue; float bx = 1.4f + (far - 1.4f) * born / dur; drop2(m, bx, -0.2f - 0.05f * age * age, (rnd(i, 5) - 0.5f) * 1.8f * p, 0.3f, -1, 0, 0.13f * p * (1 - age / 6.5f), t, i); }
    }

    /** Gel Smother: a thick rope of gel heaves up out of the hand, arches high and comes down over the head of the one it wants. */
    private static void pour(MagicMesh m, float t, float dur, float len, float p) {
        float far = Math.max(2, len), head = ease(t / (0.8f * dur)), tail = smooth((t - 0.35f * dur) / (0.65f * dur)), high = 2.6f * p; int n = m.some(16, 10);
        if (head - tail > 0.02f) {
            for (int i = 0; i < n; i++) { float f = mix(tail, head, i / (n - 1f)), u = i / (n - 1f); X[i] = mix(0.9f, far, f); Y[i] = -0.2f * (1 - f) + 4 * high * f * (1 - f) + 1.25f * f; Z[i] = 1.1f * sin(PI * f) + 0.12f * sin(f * 14 - t); W[i] = p * (0.14f + 0.42f * u * u) * (0.85f + 0.15f * sin(u * 11 - t * 1.7f)); }
            dye(LOW, HIGH, WHITE); rope(m, n, 8, 1);
            face(0, t * 0.6f); float q = 0.92f * p * ease(0.4f + t / 4); lump(m, X[n - 1], Y[n - 1], Z[n - 1], q * 1.15f, q, q, 0.5f, 0.35f, t, 5, 1);
        }
        for (int i = 0, k = m.some(9, 5); i < k; i++) { float f = (i + 0.5f) / k, age = t - f * 0.6f * dur; if (age <= 0) continue; drop2(m, mix(0.9f, far, f), 4 * high * f * (1 - f) + 1.25f * f - 0.06f * age * age, 1.1f * sin(PI * f) + 0.6f * (rnd(i, 2) - 0.5f), 0, -1, 0, 0.14f * p * (1 - age / dur), t, i); }
    }

    /** The salamander, at most 5 ticks of it: the server sends it again every 4 ticks from where it has got to. */
    private static void swim(MagicMesh m, float t, float len, boolean huge) {
        if (t > 4.6f) return;
        boolean standing = Math.abs(len - 1.5f) < 0.002f;                               // nowhere to go: the line points straight up
        float s = (huge ? 0.029f : 0.040f) * (standing ? (huge ? 4.4f : 2.1f) : len);
        if (standing) {                                                                 // it draws itself together in a heap (local x is up here)
            E[0] = 0; E[1] = 1; E[2] = 0; E[3] = 1; E[4] = 0; E[5] = 0; E[6] = 0; E[7] = 0; E[8] = 1;
            lump(m, 4 * s, 0, 0, 14 * s, 8 * s, 11 * s, 0.55f, 0.3f, t, 2, 1); return;
        }
        float foot = -0.15f * len, step = huge ? 1.8f + 0.75f * t : 0.5f + 0.65f * t, wag = sin(t * PI / 2), bob = 0.6f * s * Math.abs(cos(t * PI / 4));
        PaintFigure.rest();
        PaintFigure.bend(0, 0, 0.07f * wag, 0); PaintFigure.bend(1, huge ? -0.14f : -0.06f, -0.14f * wag, 0); PaintFigure.bend(2, huge ? 0.50f : 0.30f + 0.10f * wag, 0, 0);
        PaintFigure.bend(3, 0, 0.18f * wag, 0.06f * wag); PaintFigure.bend(4, 0, -0.18f * wag, -0.06f * wag);
        float curl = huge ? 0.62f : 0.38f, b1 = curl + 0.22f * sin(t * PI / 2 - 1.2f), b2 = curl + 0.22f * sin(t * PI / 2 - 2.4f), b3 = curl + 0.22f * sin(t * PI / 2 - 3.6f);
        PaintFigure.bend(5, 0, b1, 0); PaintFigure.bend(6, 0, b2, 0); PaintFigure.bend(7, 0, b3, 0);
        for (int j = 8; j < 12; j++) PaintFigure.bend(j, 0, (j == 8 || j == 11 ? 0.45f : -0.45f) * wag, 0);
        SAL.draw(m, step, foot + bob, 0, s, PI / 2, 0, -99, 99, 0.1f, 0xFFFFFFFF);
        float y = foot + bob;                                                            // the clear gel round him, one soft square sheath from tail tip to snout
        float a1 = b1, a2 = a1 + b2, a3 = a2 + b3;
        float x1 = -6 - 3.8f * cos(a1), z1 = 3.8f * sin(a1), x2 = -6 - 7 * cos(a1) - 3.5f * cos(a2), z2 = 7 * sin(a1) + 3.5f * sin(a2), x3 = -6 - 7 * cos(a1) - 7 * cos(a2) - 3.8f * cos(a3), z3 = 7 * sin(a1) + 7 * sin(a2) + 3.8f * sin(a3);
        ring(0, x3 - 8, 3.8f, z3 * 1.2f, 0.8f, 0.8f); ring(1, x3, 4.0f, z3, 3.4f, 3.6f); ring(2, x2, 4.1f, z2, 4.6f, 4.0f); ring(3, x1, 4.3f, z1, 6.0f, 4.6f); ring(4, -4, 4.6f, 0, 7.6f, 5.6f);
        ring(5, 3, 4.6f, 0, 8.2f, 5.4f); ring(6, 8, 5.4f, 0, 9.0f, 5.6f); ring(7, 15, 5.4f, 0, 8.4f, 5.0f); ring(8, 18, 4.6f, 0, 2.0f, 1.6f);
        sheath(m, 9, step, y, s, 0.07f);
        for (int i = 0, n = m.some(huge ? 8 : 4, 4); i < n; i++) { float side = i % 2 == 0 ? 1 : -1, q = (i + frac(t / 4)) / n; bit(m, step - (4 + 26 * q) * s, foot + (0.6f + 2.4f * sin(PI * frac(t / 4 + i * 0.37f))) * s, side * (9 + 4 * rnd(i, 3)) * s, (1.2f - 0.7f * q) * s, i + q); }
        if (huge) {                                                                     // what it has swallowed floats in its belly, and its wake is a wave
            for (int i = 0; i < 4; i++) bit(m, step + (-3 + 3.0f * i) * s, y + (8.8f + 1.0f * sin(i * 2 + t * PI / 2)) * s, (i % 2 == 0 ? 2.4f : -2.4f) * s, 1.2f * s, i * 1.3f + t * 0.2f);
            for (int k = -1; k < 2; k += 2) for (int i = 0; i < 3; i++) { float f = frac(t / 4 + i / 3f); thread(m, step + (8 - 9 * i) * s, y + 2.5f * s, k * 7 * s, step + (6 - 9 * i - 4 * f) * s, foot, k * (11 + 6 * f) * s, -1.5f * s, 1.4f * s * (1 - f * 0.6f), 1); }      // strings of it that stretch from its flanks to the ground
        }
    }

    private static final float[] RX = new float[9], RY = new float[9], RZ = new float[9], RW = new float[9], RH = new float[9];
    private static void ring(int i, float x, float y, float z, float wide, float high) { RX[i] = x; RY[i] = y; RZ[i] = z; RW[i] = wide; RH[i] = high; }
    /** A clear sleeve with a squarish section through the rings (in the figure's pixels, ahead = x), square lights on its shoulders. */
    private static void sheath(MagicMesh m, int n, float x0, float y0, float s, float thick) {
        int c = m.some(16, 10);
        for (int i = 0; i < n; i++) for (int k = 0; k <= c; k++) {
            float g = TAU * (k % c) / c, u = cos(g), v = sin(g), q = 1 / (float) Math.pow(u * u * u * u + v * v * v * v, 0.25f), px = x0 + RX[i] * s, py = y0 + (RY[i] + v * q * RH[i]) * s, pz = (RZ[i] + u * q * RW[i]) * s;
            float ex = m.eye(0) - px, ey = m.eye(1) - py, ez = m.eye(2) - pz, rim = 1 - Math.abs(v * ey + u * ez) / Math.max(1e-4f, len(ex, ey, ez));
            m.node(px, py, pz, 0.5f, 0.5f, alpha(blend(wet(m, px, py, pz, 0, v, u, 1), ROSE, 0.6f * rim * rim), (thick + 0.40f * rim * rim) * near(m, px, py, pz)));
        }
        m.net(SOFT, false, c + 1);
        for (int e = -1; e < 2; e += 2) for (int i = 4; i <= 6; i += 2) {                    // square glints on the shoulder and the brow
            float gx = x0 + RX[i] * s, gy = y0 + (RY[i] + 0.93f * RH[i]) * s, gz = (RZ[i] + e * 0.62f * RW[i]) * s, w = 0.9f * s;
            m.node(gx - w, gy, gz - w * 0.6f, 0.5f, 0.5f, alpha(WHITE, 0.9f)); m.node(gx + w, gy, gz - w * 0.6f, 0.5f, 0.5f, alpha(WHITE, 0.9f)); m.node(gx - w, gy, gz + w * 0.6f, 0.5f, 0.5f, alpha(WHITE, 0.9f)); m.node(gx + w, gy, gz + w * 0.6f, 0.5f, 0.5f, alpha(WHITE, 0.9f)); m.net(SOFT, false, 2);
        }
    }

    /** Gel Whip: a long lash swings wide, winds round the foe and hauls him in. */
    private static void whip(MagicMesh m, float t, float dur, float len, float p) {
        float far = Math.max(2, len), out = ease(t / 5f), haul = smooth((t - 7) / (dur - 8)), end = mix(0.8f, far - Math.min(3.0f, far * 0.4f) * haul, out), swing = 3.4f * p * (1 - 0.85f * haul) * (1.15f - 0.45f * smooth((t - 3) / 4)), gone = 1 - smooth((t - dur + 2) / 2);
        int n = m.some(22, 14);
        for (int i = 0; i < n; i++) { float f = i / (n - 1f), h = sin(PI * f); X[i] = mix(0.7f, end, f); Y[i] = -0.25f * (1 - f) + p * h * (1.5f + 0.8f * sin(f * 5.5f - t * 0.9f)) * (1 - haul * 0.8f); Z[i] = 0.35f * (1 - f) + swing * h * (0.6f + 0.4f * sin(f * 4 + 1)) + 0.18f * sin(f * 17 - t * 2) * f; W[i] = p * (0.27f - 0.15f * f) * ease(0.3f + t / 3); }
        dye(LOW, HIGH, WHITE); rope(m, n, 8, gone);
        for (int i = 3; i < n - 2; i += 4) { face(0, i + t * 0.3f); float q = p * (0.30f - 0.006f * i); lump(m, X[i], Y[i], Z[i], q, q, q, 0, 0.3f, t, i, gone); }
        face(0, t * 0.8f); lump(m, end, 0, 0, 0.42f * p, 0.42f * p, 0.42f * p, 0.55f, 0.35f, t, 7, gone);
        float wind = smooth((t - 4.5f) / 2.5f);
        if (wind > 0) for (int k = 0; k < 2; k++) {                                     // the coils round his body
            int c = m.some(18, 12); float r = (1.25f - 0.55f * wind) * p;
            for (int i = 0; i < c; i++) { float f = i / (c - 1f) * wind, a = f * TAU * 1.05f + k * PI + t * 0.25f; X[i] = end + cos(a) * r; Y[i] = -0.55f + 0.75f * k + 0.35f * f; Z[i] = sin(a) * r; W[i] = 0.14f * p; }
            dye(LOW, HIGH, WHITE); rope(m, c, 6, gone);
        }
        if (t > 7) for (int i = 0; i < 8; i++) { float e = (t - 7) / (dur - 7); bit(m, end + 0.8f + 1.6f * e * rnd(i, 1), (rnd(i, 2) - 0.5f) * 1.8f, (rnd(i, 3) - 0.5f) * 2.4f, 0.16f * p * (1 - e), i + t); }
    }

    /** Gel Mortar: a great wet bomb lobbed high, crumbs circling it, drops raining off. */
    private static void mortar(MagicMesh m, float t, float dur, float len, float p) {
        float far = Math.max(2, len), x = 1.5f + (far - 1.5f) * clamp(t / dur), s = 1.55f * p * ease(0.5f + t / 5), y = 2.0f * sin(PI * clamp((x - 1) / 15));
        float go = t / 7f;
        if (go < 1) {                                                                   // the plop it leaves the hand with
            for (int i = 0, n = m.some(12, 8); i < n; i++) { float a = i * TAU / n + 0.2f, q = (0.5f + 1.7f * ease(go)) * p; drop2(m, 1.6f - 0.3f * go, sin(a) * q * 0.8f - 0.5f * go * go, cos(a) * q, -0.4f, sin(a), cos(a), 0.22f * p * (1 - go), t, i); }
        }
        for (int i = 0, n = m.some(14, 7); i < n; i++) { float born = i * dur / n, age = t - born; if (age <= 0 || age > 7) continue; float bx = 1.5f + (far - 1.5f) * born / dur, by = 2.0f * sin(PI * clamp((bx - 1) / 15)) - 0.05f * age * age - 0.3f; bit(m, bx, by, (rnd(i, 8) - 0.5f) * 2.2f * p, 0.17f * p * (1 - age / 7.5f), born + age * 0.4f); }
        face(t * 0.21f, t * 0.33f); float st = 1 + 0.14f * sin(t * 1.1f);
        lump(m, x, y, 0, s * st, s / st, s, 0.6f, 0.34f, t, 2, 1);
        for (int i = 0, n = m.some(5, 3); i < n; i++) { float a = i * TAU / n + t * 0.55f, q = 1.65f * s; face(a, t * 0.5f); lump(m, x + 0.35f * s * sin(a * 2), y + sin(a) * q, cos(a) * q, 0.28f * s, 0.28f * s, 0.28f * s, 0.6f, 0.35f, t, i, 1); }
    }

    // ------------------------------------------------------------------ on the ground
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        dye(LOW, HIGH, WHITE); nearFrom = 1.7f;
        switch (spell) {
            case 1 -> glueField(m, t, dur, r);
            case 2 -> erupt(m, t, dur, r);
            case 3 -> pad(m, t, dur, r);
            case 4 -> smotherHold(m, t, dur, r);
            case 5 -> cleanse(m, t, dur, r);
            case 6 -> shields(m, t, dur, r);
            case 7 -> skin(m, t, dur, r);
            case 8 -> mire(m, t, dur, r);
            case 9, 10 -> puddle(m, t, dur, r, spell == 10);
            case 11 -> { cocoon(m, t, dur, r); OwnEye.calm(m, t, dur); }
            case 14 -> flood(m, t, dur, r);
            case 15 -> ultimate(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }

    /** Sticky Gel's pool: glue that pulls up in long strings and lets go. */
    private static void glueField(MagicMesh m, float t, float dur, float r) {
        float up = ease(t / 6), left = 1 - smooth((t - dur + 10) / 10);
        pool(m, r * up, 0.13f, 0.20f, 0.10f, t, 0.66f, left);
        for (int i = 0, n = m.some(8, 5); i < n; i++) {
            float a = i * TAU / n + 0.4f, q = r * (0.45f + 0.45f * rnd(i, 1)) * up, f = frac(t / (24 + 8 * rnd(i, 2)) + rnd(i, 3)), h = (0.4f + 1.2f * sin(PI * smooth(f * 1.15f))) * up * left, x = cos(a) * q, z = sin(a) * q;
            thread(m, x, 0.06f, z, x + 0.25f * sin(t * 0.07f + i), h, z + 0.25f * cos(t * 0.06f + i), 0, 0.17f * left, left);
            face(a + t * 0.05f, 0.3f); lump(m, x + 0.25f * sin(t * 0.07f + i), h + 0.1f, z + 0.25f * cos(t * 0.06f + i), 0.22f, 0.20f, 0.22f, 0.6f, 0.35f, t, i, left);
        }
        for (int i = 0, n = m.some(6, 4); i < n; i++) { float a = i * TAU / n + 1.4f, q = r * 0.98f * up; face(a, 0); float w = 0.30f + 0.12f * rnd(i, 5); lump(m, cos(a) * q, w * 0.55f, sin(a) * q, w, w * 0.62f * (1 + 0.15f * sin(t * 0.2f + i)), w, 0.55f, 0.36f, t, i + 3, left); }
    }

    /** Gel Burst: lumps swell up in a wall round the mage, then all of it is thrown outward. */
    private static void erupt(MagicMesh m, float t, float dur, float r) {
        float swell = ease(t / 6f), go = clamp((t - 6) / (dur - 9)), out = ease(go), left = 1 - smooth((t - dur + 5) / 5);
        for (int i = 0, n = m.some(10, 7); i < n; i++) {
            float a = i * TAU / n + 0.3f * rnd(i, 1), q = mix(1.55f, r * (0.86f + 0.14f * rnd(i, 2)), out), s = (0.24f + 0.22f * swell + 0.08f * rnd(i, 3)) * (1 - 0.40f * go), y = s * swell + (0.5f + 0.35f * rnd(i, 4)) * sin(PI * go), squash = go > 0.85f ? 1 - 2.6f * (go - 0.85f) : 1;
            face(a, go * 5 * (i % 2 == 0 ? 1 : -1)); lump(m, cos(a) * q, y * squash + 0.05f, sin(a) * q, s * (go > 0 && go < 0.6f ? 1.35f : 1) / squash, s * squash, s / squash, 0.55f, 0.36f, t, i, left);
            if (go > 0.1f && go < 0.9f) { float b = mix(1.2f, q, 0.55f); thread(m, cos(a) * b, 0.3f, sin(a) * b, cos(a) * (q - s), y, sin(a) * (q - s), 0, 0.18f * (1 - go), left); }
        }
        if (t < 8) wall(m, 0, 1.5f + 0.2f * swell, 0.95f * swell, 0.13f, t, 1, 1);
        else { wall(m, 0, mix(1.7f, r, out), 1.0f * (1 - 0.6f * go), 0.17f * (1 - 0.5f * go), t, 1, left); wall(m, 0, mix(1.2f, r * 0.68f, out), 0.7f * (1 - go), 0.10f * (1 - go), t, 4, left); }
        spray(m, 0, 0.3f, 0, r, 0.2f, clamp((t - 6) / (dur - 6)), 22, 3, 0, t);
        if (go > 0) pool(m, r * out, 0.03f, 0.12f, 0.6f, t, 0.34f * (1 - go), left);
    }

    /** Bouncy Gel Pad: a fat springy cushion with a solid heart, rings and arrows that say up, and lumps bouncing high off it. */
    private static void pad(MagicMesh m, float t, float dur, float r) {
        float up = ease(t / 7), left = 1 - smooth((t - dur + 8) / 8), beat = frac(t / 18f), spring = 1 + 0.30f * sin(beat * TAU * 2) * (1 - beat) * (1 - beat), h = 0.62f * spring * up; int n = m.some(30, 18);
        for (int k = 0; k < 6; k++) for (int i = 0; i <= n; i++) {                      // the cushion: flat top, fat side
            float a = TAU * (i % n) / n, q = r * up * (k == 0 ? 0 : k == 1 ? 0.55f : k == 2 ? 0.86f : k == 3 ? 1.02f : k == 4 ? 1.06f : 0.96f), y = h * (k == 0 ? 0.90f : k == 1 ? 0.96f : k == 2 ? 1.0f : k == 3 ? 0.70f : k == 4 ? 0.30f : 0.02f), px = cos(a) * q, pz = sin(a) * q, o = k < 2 ? 0.15f : k == 2 ? 0.7f : k == 3 ? 1.6f : 2.5f;
            m.node(px, y, pz, 0.5f, 0.5f, alpha(blend(wet(m, px, y, pz, cos(a) * o, 1, sin(a) * o, 1), RIM, k >= 4 ? 0.5f : 0), left * (k < 2 ? 0.55f : k == 2 ? 0.9f : 0.82f)));
        }
        m.net(SOFT, false, n + 1);
        face(PI / 4, 0); box(m, 0, h * 0.5f, 0, r * 0.34f * up, 0, r * 0.34f * up, 0, h * 0.34f, 0, -r * 0.34f * up, 0, r * 0.34f * up, DEEP, CORE, left);
        for (int k = 0; k < 2; k++) hoop(m, 0, h * (k == 0 ? 1.03f : 1.0f), 0, 0, 1, 0, r * up * (k == 0 ? 0.86f : 0.56f), 0.09f, 0.055f, 0, 28, 0xFF9A50B8, 0xFFFFD0FF, left);
        for (int i = 0; i < 4; i++) {                                                   // the arrows that say up
            float a = i * PI / 2 + PI / 4, f = frac(t / 18f + i * 0.11f), y = h + 0.25f + 1.9f * ease(f), s = 0.36f * sin(PI * clamp(f * 1.1f)) * up * left, x = cos(a) * r * 0.66f, z = sin(a) * r * 0.66f, tx = -sin(a), tz = cos(a);
            if (s > 0.02f) for (int e = -1; e < 2; e += 2) box(m, x + tx * e * s * 0.55f, y, z + tz * e * s * 0.55f, tx * s * 0.62f, -e * s * 0.55f, tz * s * 0.62f, tx * e * 0.09f * s / 0.36f, 0.11f * s / 0.36f, tz * e * 0.09f * s / 0.36f, cos(a) * 0.06f, 0, sin(a) * 0.06f, 0xFFB060D0, 0xFFFFE0FF, left);
        }
        for (int i = 0, k = m.some(5, 3); i < k; i++) {                                 // lumps that go on bouncing
            float f = frac(t / (18f + 3 * i) + i * 0.27f), a = i * 2.4f + 0.8f, q = r * (0.15f + 0.35f * rnd(i, 1)), y = h + 0.2f + 3.2f * 4 * f * (1 - f) * up, s = 0.24f + 0.07f * rnd(i, 2), flat = f < 0.08f || f > 0.92f ? 0.6f : 1.2f;
            face(a + f * 3, 0); lump(m, cos(a) * q, y, sin(a) * q, s / flat, s * flat, s / flat, 0.55f, 0.36f, t, i, left * up);
        }
    }

    /** Gel Smother's hold: gel pours down over him until he stands inside a trembling block of it. */
    private static void smotherHold(MagicMesh m, float t, float dur, float r) {
        float fill = ease(t / 10f), end = smooth((t - dur + 9) / 9), w = 0.62f * r, h = 2.5f * fill * (1 - 0.82f * end), wide = w * (1 + 0.6f * end), shake = 0.035f * sin(t * 1.9f);
        pool(m, r * 1.45f * fill, 0.10f, 0.20f, 0.2f, t, 0.62f, 1 - smooth((t - dur + 4) / 4));
        if (t < 14) {                                                                   // still pouring from above
            float q = 1 - smooth((t - 9) / 5); int n = 9;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f); X[i] = 0.12f * sin(f * 9 - t * 1.6f); Y[i] = mix(Math.max(h, 0.6f), 4.4f, f); Z[i] = 0.12f * cos(f * 8 - t * 1.4f); W[i] = r * q * (0.34f - 0.22f * f + 0.05f * sin(f * 13 + t)); }
            dye(LOW, HIGH, WHITE); rope(m, n, 8, 1);
            face(t * 0.3f, 0.4f); lump(m, 0, 4.4f, 0, 0.45f * r * q, 0.4f * r * q, 0.45f * r * q, 0.55f, 0.35f, t, 4, 1);
        }
        face(0.5f, 0); lump(m, shake, h * 0.5f, -shake, wide * 1.1f, h * 0.54f, wide * 1.1f, 0, 0.20f, t, 1, 1 - end);
        for (int i = 0, n = m.some(10, 6); i < n; i++) { float f = frac(t / 22 + i * 0.217f), a = i * 2.4f, q = wide * (0.55f + 0.35f * rnd(i, 1)); bit(m, cos(a) * q, f * h, sin(a) * q, 0.09f * sin(PI * f) * r * (1 - end), a + t * 0.2f); }      // the air that gets out of him
        for (int i = 0, n = m.some(6, 4); i < n; i++) {                                 // strings running down the sides, and hands of it on the ground that hold his feet
            float a = i * TAU / n + 0.4f, f = frac(t / 26 + rnd(i, 4)), c = cos(a) * wide * 1.14f, d = sin(a) * wide * 1.14f, top = h * (1.0f - 0.55f * f);
            if (end < 0.5f) { thread(m, c * 0.9f, h * 0.98f, d * 0.9f, c, top, d, 0, 0.10f * r, 1); drop2(m, c, top, d, 0, -1, 0, 0.12f * r, t, i); }
            thread(m, c * 1.75f, 0.05f, d * 1.75f, c * 0.85f, 0.55f * fill * (1 - end), d * 0.85f, 0.18f, 0.20f * r * fill * (1 - end), 1);
        }
        if (end > 0) spray(m, 0, 0.6f, 0, 1.8f * r, 0.18f, end, 14, 7, 0, t);
    }

    /** Gel Antidote: a clear ripple goes out; cubes of gel hang over the field and drink the poison up out of the ground. */
    private static void cleanse(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 8) / 8);
        for (int k = 0; k < 2; k++) { float e = clamp((t - k * 8) / 22f); if (e > 0 && e < 1) wall(m, 0, r * ease(e), 0.55f * (1 - 0.7f * e), 0.10f * (1 - e * 0.6f), t, k * 3, 1 - smooth((e - 0.6f) / 0.4f)); }
        pool(m, r * ease(t / 14f), 0.02f, 0.05f, 0.45f, t, 0.24f, left);
        for (int i = 0, n = m.some(12, 7); i < n; i++) { float a = i * TAU / n, q = 1.6f + 0.5f * (i % 2), f = frac(t / 20f + rnd(i, 6)); mend(m, cos(a) * q, 0.2f + 2.4f * f, sin(a) * q, 0.24f * sin(PI * f) * left); }
        for (int i = 0, n = m.some(7, 5); i < n; i++) {
            float a = i * TAU / n + 0.6f, q = Math.min(r * 0.85f, 3.2f + 2.8f * rnd(i, 1)), born = 2 + 6 * rnd(i, 2), e = clamp((t - born) / 24f), s = 0.52f * ease((t - born) / 6f), x = cos(a) * q, z = sin(a) * q, y = 2.4f + 0.3f * sin(t * 0.15f + i);
            if (s < 0.02f) continue;
            thread(m, x, 0.05f, z, x, y - s, z, 0, 0.13f * (1 - e), left * (1 - smooth((e - 0.8f) / 0.2f)));
            face(a, 0.2f * sin(t * 0.1f + i)); lump(m, x, y, z, s, s, s, 0, 0.30f, t, i, left);
            float bad = s * 0.55f * (1 - smooth((e - 0.5f) / 0.5f)) * near(m, x, y, z);                       // what it has drunk goes clean inside it
            box(m, x, y, z, bad, 0, 0, 0, bad, 0, 0, 0, bad, blend(SICK, DEEP, e), blend(SICKLIT, CORE, smooth(e * 1.2f)), left);
            for (int j = 0; j < 4; j++) { float f = frac(t / 11f + j * 0.25f + i * 0.13f); dye(SICK, SICKLIT, WHITE); if (e < 0.7f) glob(m, x + 0.3f * sin(j * 3 + t * 0.3f) * (1 - f), 0.1f + (y - s - 0.1f) * f, z + 0.3f * cos(j * 3 + t * 0.3f) * (1 - f), 0, 1, 0, 0.21f * sin(PI * (0.1f + 0.85f * f)), 0.8f, t, j, 6, left); dye(LOW, HIGH, WHITE); }
            if (e > 0.6f) mend(m, x, y + s + 0.3f + (e - 0.6f) * 1.6f, z, 0.24f * sin(PI * clamp((e - 0.6f) / 0.4f)));
        }
    }

    /** Absorbing Gel: three thick curved walls of it circle the mage, the arrows they have caught still stuck in them. */
    private static void shields(MagicMesh m, float t, float dur, float r) {
        float up = ease(t / 9), left = 1 - smooth((t - dur + 10) / 10), q = r * 0.92f;
        for (int k = 0; k < 3; k++) {
            float at = k * TAU / 3 + t * 0.045f, span = 1.05f, h = (1.2f + 0.12f * sin(t * 0.2f + k * 2)) * up * (0.3f + 0.7f * left), lo = 0.12f; int n = m.some(10, 6);
            for (int side = 0; side < 2; side++) {
                for (int j = 0; j <= 3; j++) for (int i = 0; i <= n; i++) {
                    float a = at - span / 2 + span * i / n, v = j / 3f, bulge = (side == 0 ? -0.12f : 0.20f) * sin(PI * (0.08f + 0.84f * i / n)) * sin(PI * (0.08f + 0.84f * v)) + 0.03f * sin(a * 9 + v * 6 - t * 0.5f), o = q + bulge, y = lo + h * v, px = cos(a) * o, pz = sin(a) * o; boolean edge = i == 0 || i == n || j == 0 || j == 3;
                    float way = side == 0 ? -1 : 1;
                    m.node(px, y, pz, 0.5f, 0.5f, alpha(blend(wet(m, px, y, pz, way * cos(a), v - 0.4f, way * sin(a), 1), RIM, edge ? 0.3f : 0), left * (edge ? 0.78f : 0.34f) * near(m, px, y, pz)));
                }
                m.net(SOFT, false, n + 1);
            }
            int c = n + 1;                                                              // its solid frame: a fat lip above and below
            for (int e = 0; e < 2; e++) { for (int i = 0; i < c; i++) { float a = at - span / 2 + span * i / n; X[i] = cos(a) * q; Y[i] = lo + h * e; Z[i] = sin(a) * q; W[i] = 0.11f + 0.02f * sin(i * 2 + t * 0.3f); } dye(LOW, HIGH, WHITE); rope(m, c, 6, left); }
            for (int e = -1; e < 2; e += 2) { float a = at + e * span / 2; face(a, 0); lump(m, cos(a) * q, lo + h * 0.5f, sin(a) * q, 0.14f, h * 0.53f, 0.14f, 0.5f, 0.45f, t, k, left); }
            float g = at - 0.25f, y = lo + h * 0.62f; face(g, 0); if (up > 0.9f) arrow(m, cos(g) * (q - 0.05f), y, sin(g) * (q - 0.05f), -cos(g) + 0.2f, -0.10f, -sin(g), 1.0f * left);
            if (k != 1 && up > 0.9f) { g = at + 0.30f; y = lo + h * 0.36f; arrow(m, cos(g) * (q - 0.05f), y, sin(g) * (q - 0.05f), -cos(g) - 0.2f, 0.05f, -sin(g), 1.0f * left); }
        }
        pool(m, q * up, 0.05f, 0.16f, -0.25f, t, 0.45f, left);
    }

    /** Gel Skin: gobs hop up off the ground onto him and set into a second skin of jelly over legs, chest and head. */
    private static void skin(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 9) / 9), show = Math.max(1 - smooth((t - 40) / 20), smooth((t - dur + 24) / 10)) * left;   // worn, only the skin itself stays
        for (int i = 0; i < 3; i++) {
            float age = t - 5 - i * 4; if (age <= 0) continue;
            float wob = (1 - clamp(age / 18f)) * 0.45f * sin(age * 0.9f) + 0.03f * sin(t * 0.3f + i), w = (i == 1 ? 0.54f : 0.40f) * r / 1.2f, h = i == 0 ? 0.40f : i == 1 ? 0.38f : 0.34f;
            face(0.05f * sin(t * 0.12f + i), 0); lump(m, 0, i == 0 ? 0.40f : i == 1 ? 1.10f : 1.72f, 0, w * (1 + wob), h * (1 - 0.6f * wob), w * (1 + wob), 0, 0.42f, t, i, left);
        }
        for (int i = 0, n = m.some(12, 8); i < n; i++) {
            float f = clamp((t - i * 1.1f) / 11f); if (f <= 0 || f >= 1) continue;
            float a = i * 2.4f, q = mix(2.0f * r, 0.4f, f), y = 0.1f + 1.4f * rnd(i, 3) * f + 0.9f * sin(PI * f), z = 0.20f - 0.07f * f;
            face(a, f * 3); lump(m, cos(a) * q, y, sin(a) * q, z, z, z, 0.6f, 0.36f, t, i, 1);
            thread(m, cos(a) * 2.0f * r, 0.05f, sin(a) * 2.0f * r, cos(a) * q, y, sin(a) * q, -0.3f, 0.10f * (1 - f), 1);
        }
        if (show < 0.02f) return;
        for (int k = 0; k < 2; k++) { float f = frac(t / 14f + k * 0.5f); wall(m, 0, r * (0.9f + 1.3f * f), 0.22f * (1 - f), 0.07f * (1 - f), t, k, show * (1 - f)); }
        for (int i = 0, k = m.some(10, 6); i < k; i++) { float a = i * TAU / k + 0.3f, f = frac(t / 17f + rnd(i, 2)); bit(m, cos(a) * r * (1.1f + 0.5f * f), 0.15f + 1.5f * sin(PI * f), sin(a) * r * (1.1f + 0.5f * f), 0.11f * sin(PI * f) * show, a + t * 0.3f); }
    }

    /** Gel Mire: a vat of it with a swollen wall; everything on it is drawn round and down into the middle. */
    private static void mire(MagicMesh m, float t, float dur, float r) {
        float up = ease(t / 10), left = 1 - smooth((t - dur + 10) / 10), q = r * up;
        pool(m, q * 0.97f, 0.10f, 0.42f, -0.22f, t, 0.62f, left);
        wall(m, 0, q, 1.05f, 0, t * 0.3f, 2, left);
        for (int i = 0, n = m.some(14, 10); i < n; i++) {                              // slime blocks bobbing on the lip of the vat
            float a = i * TAU / n + t * 0.012f, z = 0.29f * up; face(-a, 0);
            lump(m, cos(a) * q * 1.01f, 1.05f + (i % 2) * 0.34f + 0.14f * sin(t * 0.2f + i * 2), sin(a) * q * 1.01f, z, z * (i % 2 == 0 ? 0.8f : 1), z, 0.6f, 0.5f, t, i, left);
        }
        for (int k = 0, arms = 4; k < arms; k++) {                                      // the spiral of the pull
            int n = m.some(12, 9);
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), a = k * TAU / arms + t * 0.07f + f * 2.8f, o = q * (0.96f - 0.86f * f); X[i] = cos(a) * o; Y[i] = 0.12f + 0.30f * (1 - f) + 0.06f * sin(f * 18 - t * 0.5f); Z[i] = sin(a) * o; W[i] = (0.42f - 0.34f * f) * up * (0.75f + 0.45f * Math.max(0, sin(f * 12 - t * 0.45f))) + 0.02f; Y[i] -= W[i] * 0.5f; }
            dye(LOW, HIGH, WHITE); rope(m, n, 6, left);
        }
        for (int k = 0; k < 2; k++) { float f = frac(t / 22f + k * 0.5f); hoop(m, 0, 0.2f, 0, 0, 1, 0, q * (0.85f - 0.62f * f), 0.14f * sin(PI * f) * up, 0.05f, -t * 0.05f, 30, EDGE, DEEP, left); }      // rings that are sucked inward
        float breathe = 0.5f + 0.5f * sin(t * 0.13f), big = 1.55f * up;                  // the great slime block in the throat of it, heaving up and sinking
        face(t * 0.045f, 0); lump(m, 0, 0.15f + big * (0.3f + 0.75f * breathe), 0, big, big * (1.05f - 0.2f * (1 - breathe)), big, 0.55f, 0.36f, t, 9, left);
        for (int i = 0; i < 4; i++) {                                                    // four more caught half under, circling in
            float a = i * PI / 2 + t * 0.022f + 0.6f, o = q * (0.62f + 0.07f * sin(t * 0.09f + i)), s = (0.60f + 0.14f * (i % 2)) * up, y = s * (0.62f + 0.4f * sin(t * 0.11f + i * 1.9f));
            face(-a + t * 0.02f, 0.18f * sin(t * 0.08f + i)); lump(m, cos(a) * o, y, sin(a) * o, s, s * 0.92f, s, 0.55f, 0.36f, t, i + 11, left);
            thread(m, cos(a) * o, y + s * 0.4f, sin(a) * o, cos(a + 0.5f) * q * 0.97f, 0.9f, sin(a + 0.5f) * q * 0.97f, 0.55f, 0.20f * up, left);
        }
        for (int i = 0, n = m.some(5, 3); i < n; i++) {                                  // lumps that slide in and go under
            float f = frac(t / (34 + 10 * rnd(i, 1)) + rnd(i, 2)), a = i * 2.4f + f * 2.6f + t * 0.02f, o = q * (0.90f - 0.82f * f), s = (0.36f + 0.28f * rnd(i, 3)) * smooth(f * 6) * (1 - smooth((f - 0.78f) / 0.22f));
            if (s < 0.03f) continue; face(-a, f * 3); lump(m, cos(a) * o, 0.25f + s * (0.8f - 1.3f * smooth((f - 0.7f) / 0.3f)), sin(a) * o, s, s * (1 - 0.3f * f), s, 0.6f, 0.34f, t, i, left);
        }
        for (int i = 0, n = m.some(6, 4); i < n; i++) {                                 // tongues that heave up out of it, lean to the middle and fall in
            float a = i * TAU / n + 0.25f, f = frac(t / 30f + i * 0.37f), h = 3.5f * sin(PI * f), o = q * 0.74f; int c = 8;
            for (int j = 0; j < c; j++) { float g = j / (c - 1f), in = o - g * g * q * 0.34f * f, v = a + g * 0.4f * f; X[j] = cos(v) * in; Y[j] = 0.1f + h * sin(g * PI * 0.62f); Z[j] = sin(v) * in; W[j] = (0.55f - 0.37f * g) * sin(PI * f) * near(m, X[j], Y[j], Z[j]); }
            dye(LOW, HIGH, WHITE); rope(m, c, 7, left);
            face(a, f * 2); float s = 0.46f * sin(PI * f); lump(m, X[c - 1], Y[c - 1], Z[c - 1], s, s, s, 0.6f, 0.36f, t, i, left);
        }
    }

    /** The salamander rising out of its puddle. */
    private static void puddle(MagicMesh m, float t, float dur, float r, boolean huge) {
        float up = ease(t / 6), left = 1 - smooth((t - dur + 8) / 8);
        pool(m, r * up, 0.14f, 0.24f, 0.45f, t, 0.76f, left);
        wall(m, 0, r * (0.5f + 0.5f * up), (huge ? 1.1f : 0.7f) * (1 - clamp(t / dur)), huge ? 0.18f : 0.14f, t, 5, left);
        for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = i * 2.4f, q = r * (0.35f + 0.55f * rnd(i, 1)) * up, f = frac(t / 14f + rnd(i, 2)), z = (huge ? 0.34f : 0.22f) * sin(PI * f) * left; face(a, f * 2); lump(m, cos(a) * q, 0.15f + (huge ? 2.0f : 1.3f) * f, sin(a) * q, z, z, z, 0.6f, 0.36f, t, i, left); }
    }

    /** Jelly Cocoon: she stands inside a great soft block of it, mending, while bubbles climb. */
    private static void cocoon(MagicMesh m, float t, float dur, float r) {
        float up = ease(t / 10), end = smooth((t - dur + 10) / 10), beat = 1 + 0.035f * sin(t * 0.25f), w = 0.48f * r * beat * (1 + 0.35f * end), h = 1.5f * up * (1 - 0.6f * end) / beat;
        pool(m, r * 0.95f * up, 0.10f, 0.22f, 0.12f, t, 0.6f, 1 - end);
        face(0.6f, 0); lump(m, 0, h, 0, w, h * 1.02f, w, 0, 0.17f, t * 0.6f, 1, 1 - end);
        for (int i = 0; i < 4; i++) {                                                   // four fat corner lumps it is moored with
            float a = i * PI / 2 + 0.6f, q = w * 1.25f, s = 0.36f * r / 2.6f * up; face(a, 0); lump(m, cos(a) * q, s * 0.7f, sin(a) * q, s, s * 0.8f, s, 0.6f, 0.36f, t, i, 1 - end);
            thread(m, cos(a) * q, s, sin(a) * q, cos(a) * w * 0.86f, h * (1.35f + 0.1f * sin(t * 0.1f + i)), sin(a) * w * 0.86f, 0.25f, 0.17f * up, 1 - end);
        }
        for (int i = 0, n = m.some(12, 7); i < n; i++) { float f = frac(t / 34 + i * 0.173f), a = i * 2.4f + t * 0.025f, q = w * 1.2f; if (i % 2 == 0) mend(m, cos(a) * q, 0.2f + 2.9f * f, sin(a) * q, 0.22f * sin(PI * f) * (1 - end)); else bit(m, cos(a) * w * 0.8f, 0.2f + 2.6f * f, sin(a) * w * 0.8f, 0.10f * sin(PI * f) * (1 - end), a); }
        for (int i = 0, n = m.some(6, 4); i < n; i++) { float a = i * TAU / n, f = frac(t / 30 + rnd(i, 4)); drop2(m, cos(a) * w * 1.04f, h * 1.9f * (1 - f * f), sin(a) * w * 1.04f, 0, -1, 0, 0.11f * (1 - end) * sin(PI * clamp(f * 1.1f)), t, i); }
        if (end > 0) spray(m, 0, 1.2f, 0, 1.3f * r, 0.22f, end, 18, 4, 0, t);
    }

    /** Gel Flood: it wells up in the middle and rolls outward wave after wave, curling over. */
    private static void flood(MagicMesh m, float t, float dur, float r) {
        nearFrom = 3.6f;                                                                // the wave starts at your feet: keep it out of your sight
        float up = ease(t / 10), left = 1 - smooth((t - dur + 10) / 10), q = r * up;
        pool(m, q, 0.14f, 0.10f, 0.35f, t, 0.66f, left);
        for (int k = 0; k < 3; k++) {
            float f = frac(t / 30f + k / 3f); if (t < 30 * (1 - k / 3f) && k > 0 && t < 10 * k) continue;
            float o = r * (0.12f + 0.88f * f) * up, high = 1.75f * sin(PI * clamp(f * 0.9f + 0.08f)) * up, gone = left * (1 - smooth((f - 0.85f) / 0.15f)); int n = m.some(32, 20);
            for (int j = 0; j < 5; j++) for (int i = 0; i <= n; i++) {                  // the curling breaker: back, shoulder, crest, lip thrown forward, and its hollow front
                float a = TAU * (i % n) / n, wild = 0.82f + 0.36f * sin(a * 5 + k * 2.1f + t * 0.12f) + 0.18f * sin(a * 11 - k * 1.7f), d = o + (j == 0 ? -1.1f : j == 1 ? -0.35f : j == 2 ? 0.15f : j == 3 ? 0.70f * wild : 0.20f) * Math.min(1, o * 0.6f), y = high * wild * (j == 0 ? 0.02f : j == 1 ? 0.70f : j == 2 ? 1.0f : j == 3 ? 0.66f : 0.05f), px = cos(a) * d, pz = sin(a) * d;
                int col = j == 3 ? blend(ROSE, WHITE, 0.6f) : j == 4 ? DEEP : j == 0 ? DEEP : j == 1 ? 0xFF6A4CB4 : 0xFFAE92E6;
                m.node(px, y, pz, 0.5f, 0.5f, alpha(col, gone * (j == 0 ? 0.45f : j == 3 ? 0.95f : j == 4 ? 0.75f : 0.72f) * near(m, px, y, pz)));
            }
            m.net(SOFT, false, n + 1);
            for (int i = 0, c = m.some(14, 8); i < c; i++) { float a = i * TAU / c + k * 0.7f, wild = 0.82f + 0.36f * sin(a * 5 + k * 2.1f + t * 0.12f) + 0.18f * sin(a * 11 - k * 1.7f), e = frac(t / 7f + rnd(i, k)); bit(m, cos(a) * (o + 0.6f + 0.6f * e), high * wild * (0.7f + 0.9f * e - 1.5f * e * e), sin(a) * (o + 0.6f + 0.6f * e), 0.17f * gone * (1 - e * 0.6f), a + t * 0.4f + i); }
        }
        for (int i = 0, n = m.some(6, 4); i < n; i++) { float a = i * 2.4f + t * 0.015f, o = q * (0.25f + 0.65f * rnd(i, 3)), s = 0.30f + 0.18f * rnd(i, 4); face(a + t * 0.05f, 0.25f * sin(t * 0.2f + i)); lump(m, cos(a) * o, 0.25f + s * 0.5f + 0.35f * sin(t * 0.22f + i * 2), sin(a) * o, s * up, s * up * 0.85f, s * up, 0.6f, 0.34f, t, i, left); }
        if (t < 18 && len(m.eye(0), 0, m.eye(2)) > 3.5f) {                              // the spring it comes from
            float e = t / 18f, h = 3.4f * sin(PI * clamp(e * 0.85f + 0.1f)); int n = 8;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f); X[i] = 0.2f * sin(f * 7 - t); Y[i] = h * f; Z[i] = 0.2f * cos(f * 6 - t); W[i] = (0.85f - 0.55f * f) * (1 - smooth((e - 0.7f) / 0.3f)); }
            dye(LOW, HIGH, WHITE); rope(m, n, 9, 1); face(t * 0.3f, 0.3f); float s = 0.85f * (1 - smooth((e - 0.7f) / 0.3f)); lump(m, 0, h, 0, s, s * 0.8f, s, 0.55f, 0.36f, t, 2, 1);
        }
    }

    // ------------------------------------------------------------------ on a body
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        dye(LOW, HIGH, WHITE); nearFrom = 1.5f;
        switch (spell) {
            case 0 -> splat(m, t, dur, p);
            case 1 -> web(m, t, dur, p);
            case 3 -> boing(m, t, dur, p);
            case 5 -> drink(m, t, dur, p);
            case 6 -> { if (dur > 20) surge(m, t, dur, p); else gulp(m, t, dur, p); }
            case 9, 10 -> { if (dur < 20) grab(m, t, dur, p, spell == 10); else if (dur < 26) birth(m, t, dur, p, spell == 10); else dissolve(m, t, dur, p, spell == 10); }
            case 11 -> shove(m, t, dur, p);
            case 13 -> bomb(m, t, dur, p);
            default -> { return false; }
        }
        return true;
    }

    /** Gel Strike's end: the fist bursts into blocky arms of gel, a lump bouncing up out of the splat. */
    private static void splat(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), R = 1.5f + 0.7f * p, out = ease(e * 2.2f), left = 1 - smooth((e - 0.7f) / 0.3f);
        for (int i = 0, n = m.some(8, 6); i < n; i++) {
            float a = i * TAU / n + 0.35f, lift = i % 2 == 0 ? 0.75f : 0.15f;
            for (int j = 1; j <= 4; j++) { float f = j / 4f, o = R * out * f * (i % 2 == 0 ? 0.8f : 1.05f), y = lift * o - (1.6f * lift + 0.5f) * e * e * R * f * f; face(a, f); float s = (0.34f - 0.055f * j) * (1 - smooth((e - 0.55f - 0.05f * j) / 0.3f)) * (1 + 0.3f * p); lump(m, cos(a) * o, Math.max(-0.95f + s * 0.5f, y), sin(a) * o, s * 1.35f, s, s, j % 2 == 0 ? 0.6f : 0, 0.42f, t, i + j, 1); }
        }
        float hop = sin(PI * clamp(e * 1.5f)), s = (0.75f + 0.25f * p) * (1 - smooth((e - 0.6f) / 0.3f)), sq = 1 + 0.5f * sin(e * 20) * (1 - e);
        face(t * 0.15f, 0); lump(m, 0, 3.4f * hop, 0, s / sq, s * sq, s / sq, 0.55f, 0.36f, t, 1, 1);
        thread(m, 0, -0.9f, 0, 0, 3.4f * hop, 0, 0, 0.55f * (1 - e), 1);
        hoop(m, 0, -0.85f, 0, 0, 1, 0, R * out, 0.16f * (1 - e), 0.09f * (1 - e), 0, 22, LOW, HIGH, left);
        face(0.7f, 0); lump(m, 0, -0.82f, 0, R * 0.62f * out, 0.14f * (1 - 0.6f * e), R * 0.62f * out, 0, 0.5f, t, 4, left);
    }

    /** Sticky Gel's hit: it wraps him and strings him to the ground on every side. */
    private static void web(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), on = ease(e * 3), left = 1 - smooth((e - 0.72f) / 0.28f);
        face(0.4f, 0); lump(m, 0, 0.12f * sin(e * 16) * (1 - e), 0, (0.95f - 0.25f * on) * p, (0.75f + 0.35f * on) * p, (0.95f - 0.25f * on) * p, 0, 0.3f, t, 2, left);
        face(0.2f, 0); lump(m, 0, -0.84f, 0, 1.6f * p * on, 0.15f * p, 1.6f * p * on, 0, 0.45f, t, 4, left);
        for (int i = 0, n = m.some(9, 7); i < n; i++) {
            float a = i * TAU / n + 0.2f, q = (1.55f + 0.5f * rnd(i, 1)) * p * on, y1 = i % 3 == 0 ? 3.3f * p * on : -0.93f;
            float x = cos(a) * q * (i % 3 == 0 ? 0.75f : 1), z = sin(a) * q * (i % 3 == 0 ? 0.75f : 1), y0 = (rnd(i, 2) - 0.35f) * p;
            thread(m, cos(a) * 0.45f * p, y0, sin(a) * 0.45f * p, x, y1, z, 0.18f, 0.19f * p * left, left);
            face(a, 0); float big = i % 3 == 0 ? 1.7f : 1; lump(m, x, y1, z, 0.28f * p * on * big, 0.13f * p * on * big * big, 0.28f * p * on * big, 0.55f, 0.45f, t, i, left);
        }
    }

    /** Bouncy Gel Pad's throw: rings spring up one after another and a stretched tongue of gel flings upward. */
    private static void boing(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), left = 1 - smooth((e - 0.65f) / 0.35f);
        for (int k = 0; k < 4; k++) { float f = clamp(e * 1.9f - 0.18f * k); if (f <= 0 || f >= 1) continue; hoop(m, 0, -0.9f + (3.4f - 0.5f * k) * ease(f) * p, 0, 0, 1, 0, (1.55f - 0.22f * k) * p * (0.7f + 0.5f * f), 0.14f * p * (1 - f * 0.6f), 0.09f * p * (1 - f * 0.6f), 0, 24, 0xFF8A54B8, 0xFFF0D0FF, 1); }
        float top = -0.9f + 3.6f * p * ease(e * 1.6f);
        thread(m, 0, -0.95f, 0, 0, top, 0, 0, 0.45f * p * (1 - e), left);
        face(t * 0.2f, 0); lump(m, 0, top, 0, 0.42f * p, 0.62f * p * (1.3f - 0.5f * e), 0.42f * p, 0.55f, 0.35f, t, 3, left);
        for (int i = 0, n = m.some(8, 5); i < n; i++) { float a = i * TAU / n; bit(m, cos(a) * (0.6f + 1.1f * e) * p, -0.8f + (3.0f * e - 1.6f * e * e) * p * (0.7f + 0.5f * rnd(i, 1)), sin(a) * (0.6f + 1.1f * e) * p, 0.15f * p * left, a + t * 0.4f); }
    }

    /** Gel Antidote on a friend: the poison is drawn up out of him into a cube of gel, and he is mended. */
    private static void drink(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), s = 0.52f * p * ease(e * 4) * (1 - smooth((e - 0.82f) / 0.18f)), y = 1.75f * p, clean = smooth((e - 0.45f) / 0.35f);
        face(t * 0.12f, 0.15f); lump(m, 0, y, 0, s, s, s, 0, 0.3f, t, 1, 1);
        float in = s * 0.55f * (0.35f + 0.65f * smooth(e * 2.2f)) * (1 - 0.5f * clean); box(m, 0, y, 0, in, 0, 0, 0, in, 0, 0, 0, in, blend(SICK, DEEP, clean), blend(SICKLIT, CORE, clean), 1);
        for (int i = 0, n = m.some(10, 6); i < n; i++) {
            float f = frac(e * 1.6f + i / (float) n); if (e > 0.6f) continue; float a = i * 2.4f + f * 4, q = (1.0f - 0.85f * f) * p, py = -0.6f + (y + 0.6f - s) * f * f;
            dye(SICK, SICKLIT, WHITE); glob(m, cos(a) * q, py, sin(a) * q, -cos(a) * 0.4f, 1, -sin(a) * 0.4f, 0.17f * p * sin(PI * (0.12f + 0.8f * f)), 1.1f, t, i, 6, 1);
        }
        dye(LOW, HIGH, WHITE);
        for (int k = 0; k < 2; k++) { float f = clamp((e - 0.3f - 0.2f * k) / 0.45f); if (f > 0 && f < 1) hoop(m, 0, -0.9f + 2.3f * f * p, 0, 0, 1, 0, 1.45f * p, 0.09f * p * (1 - f), 0.05f * p, 0, 22, 0xFF8A54B8, 0xFFF0D0FF, 1); }
        if (e > 0.4f) for (int i = 0; i < 5; i++) { float a = i * 1.26f, f = clamp((e - 0.4f) / 0.6f); mend(m, cos(a) * 1.35f * p, -0.3f + (1.3f + 0.5f * rnd(i, 1)) * f * p, sin(a) * 1.35f * p, 0.27f * p * sin(PI * f)); }
    }

    /** Absorbing Gel closes round the mage: a clear surge and a ring that snaps in. */
    private static void surge(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), left = 1 - e;
        wall(m, -0.95f, mix(3.0f, 1.3f, ease(e)) * p, 1.4f * sin(PI * e) * p, 0.16f * p * left, t, 1, 1 - smooth((e - 0.7f) / 0.3f));
        spray(m, 0, -0.5f, 0, 2.4f * p, 0.17f * p, e, 16, 2, -0.95f, t);
    }

    /** A shot swallowed: it sinks into a knot of gel that shudders round it and holds it. */
    private static void gulp(MagicMesh m, float t, float dur, float p) {
        p = Math.max(1, p);                                                             // the server sends a small power for one shot
        float e = clamp(t / dur), in = ease(e * 2.5f), wob = 0.35f * sin(e * 22) * (1 - e), left = 1 - smooth((e - 0.7f) / 0.3f), s = 0.82f * p * ease(e * 6 + 0.2f);
        face(0, 0); lump(m, 0, 0, 0, s * (1 - wob), s * (1 + wob), s * (1 + wob), 0, 0.3f, t, 3, left);
        arrow(m, mix(1.7f, 0.25f, in) * p, 0.1f * p, 0, -1, -0.05f, 0, 1.5f * p * left);
        for (int k = 0; k < 2; k++) { float f = clamp(e * 1.7f - 0.3f * k); if (f > 0 && f < 1) hoop(m, 0.1f, 0, 0, 1, 0, 0, (0.6f + 1.1f * ease(f)) * p, 0.10f * p * (1 - f), 0.05f * p, 0, 20, 0xFF8A54B8, 0xFFF0D0FF, 1); }
        for (int i = 0; i < 7; i++) { float a = i * 0.9f, f = clamp(e * 1.6f); if (f < 1) bit(m, 0.35f + 0.9f * f * p, cos(a) * (0.5f + f) * p, sin(a) * (0.5f + f) * p, 0.13f * p * (1 - f), a + t); }
    }

    /** The salamander takes hold: gel closes over him in crossing straps. */
    private static void grab(MagicMesh m, float t, float dur, float p, boolean huge) {
        float e = clamp(t / dur), on = ease(e * 2.4f), left = 1 - smooth((e - 0.65f) / 0.35f), s = 1.15f * Math.max(1, p * 1.4f);
        for (int k = 0; k < (huge ? 4 : 3); k++) {
            float tilt = (k - 1) * 0.65f, a0 = k * 2.1f; int n = m.some(18, 12);
            for (int i = 0; i < n; i++) { float f = i / (n - 1f) * on, a = a0 + f * TAU, q = s * (1.25f - 0.4f * on); X[i] = cos(a) * q; Y[i] = 0.5f * sin(a + k) * tilt + (k - 1) * 0.35f; Z[i] = sin(a) * q; W[i] = 0.16f * s * left; }
            dye(LOW, HIGH, WHITE); rope(m, n, 6, left);
            face(a0 + on * TAU, 0); lump(m, cos(a0 + on * TAU) * s * (1.25f - 0.4f * on), 0.5f * sin(a0 + on * TAU + k) * tilt + (k - 1) * 0.35f, sin(a0 + on * TAU) * s * (1.25f - 0.4f * on), 0.26f * s, 0.26f * s, 0.26f * s, 0.55f, 0.36f, t, k, left);
        }
        spray(m, 0, 0, 0, 1.8f * s, 0.15f * s, e, 10, 6, -0.95f, t);
    }

    /** The salamander heaves up out of nothing: a mound, a crown of gel, and for the great one a tower of it. */
    private static void birth(MagicMesh m, float t, float dur, float p, boolean huge) {
        float e = clamp(t / dur), R = (huge ? 1.9f : 1.6f) * p, left = 1 - smooth((e - 0.6f) / 0.4f), up = sin(PI * clamp(e * 0.9f + 0.05f));
        dye(LOW, HIGH, WHITE); crown(m, 0, -0.95f, 0, 0, 1, 0, R * 1.4f, R * 0.85f, clamp(e * 1.5f), 9, 3, 1 - smooth((e - 0.45f) / 0.2f));
        float h = (huge ? 3.6f : 1.6f) * p * up; face(t * 0.12f, 0);
        lump(m, 0, -0.95f + h * 0.55f, 0, R * 0.62f * (1 - 0.3f * up), h * 0.6f, R * 0.62f * (1 - 0.3f * up), 0.5f, 0.3f, t, 1, left);
        if (huge) for (int i = 0; i < 4; i++) { float a = i * PI / 2 + 0.7f, hh = h * 0.7f; face(a, 0); lump(m, cos(a) * R * 0.85f, -0.95f + hh * 0.5f, sin(a) * R * 0.85f, 0.35f * p, hh * 0.55f, 0.35f * p, 0.55f, 0.34f, t, i + 2, left); }
        spray(m, 0, -0.5f, 0, R * 1.7f, 0.2f * p, e, huge ? 20 : 12, 8, -0.95f, t);
    }

    /** The salamander falls apart: its head lump sags and slaps down flat, a wave goes out, crumbs rain. */
    private static void dissolve(MagicMesh m, float t, float dur, float p, boolean huge) {
        float e = clamp(t / dur), R = (huge ? 1.7f : 1.8f) * p, fall = smooth(e * 1.8f), left = 1 - smooth((e - 0.7f) / 0.3f);
        for (int i = 0, n = m.some(7, 5); i < n; i++) {
            float a = i * 2.4f, q = i == 0 ? 0 : R * (0.45f + 0.6f * fall), s = (i == 0 ? 0.85f : 0.42f) * p, sag = fall * (i == 0 ? 0.65f : 0.4f);
            face(a, 0); lump(m, cos(a) * q, -0.95f + s * (1 - sag) + (i == 0 ? 0.9f : 0.6f) * p * (1 - fall), sin(a) * q, s * (1 + sag), s * (1 - sag), s * (1 + sag), i == 0 ? 0.5f : 0.6f, 0.34f, t, i, left);
        }
        wall(m, -0.95f, R * 1.5f * ease(e), 0.9f * (1 - e) * p, 0.14f * p * (1 - e), t, 2, left);
        spray(m, 0, 0, 0, R * 1.6f, 0.19f * p, e, huge ? 20 : 13, 11, -0.95f, t);
    }

    /** Jelly Cocoon throws off whoever is near: a ring wall of gel rolls out four blocks and more. */
    private static void shove(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), o = ease(e * 1.35f), R = 2.85f * p, left = 1 - smooth((e - 0.65f) / 0.35f);
        wall(m, -0.95f, mix(1.2f, R, o), 1.1f * (1 - 0.6f * e), 0.17f * (1 - 0.5f * e), t, 3, left);
        for (int i = 0, n = m.some(9, 6); i < n; i++) { float a = i * TAU / n + 0.4f, q = mix(1.2f, R * 0.95f, o), s = 0.32f * (1 - 0.5f * e), h = -0.95f + s + 1.15f * sin(PI * clamp(e * 1.3f)); face(a, e * 6); lump(m, cos(a) * q, h, sin(a) * q, s * 1.2f, s, s, 0.55f, 0.36f, t, i, left); thread(m, cos(a) * q * 0.55f, -0.9f, sin(a) * q * 0.55f, cos(a) * q, h, sin(a) * q, 0.1f, 0.18f * (1 - e), left); }
        spray(m, 0, -0.4f, 0, R, 0.19f, e, 20, 5, -0.95f, t);
    }

    /** Gel Mortar lands: a crown leaps up, flat cakes of it slap the ground three blocks round, lumps rain. */
    private static void bomb(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), R = 2.9f * p, out = ease(e * 2.0f), left = 1 - smooth((e - 0.72f) / 0.28f);
        dye(LOW, HIGH, WHITE); crown(m, 0, -0.92f, 0, 0, 1, 0, R * 0.95f, 1.8f * p, clamp(e * 1.35f), 11, 5, 1 - smooth((e - 0.5f) / 0.25f));
        float up = sin(PI * clamp(e * 1.25f)), s = 0.85f * p * (1 - smooth((e - 0.5f) / 0.35f));
        face(t * 0.1f, 0); lump(m, 0, -0.5f + 2.4f * up * p, 0, s * 0.8f, s * (1 + 0.5f * up), s * 0.8f, 0.55f, 0.36f, t, 1, left);
        thread(m, 0, -0.9f, 0, 0, -0.5f + 2.4f * up * p, 0, 0, 0.55f * p * (1 - e), left);
        for (int i = 0, n = m.some(6, 5); i < n; i++) { float a = i * TAU / n + 0.5f, q = R * (0.62f + 0.3f * rnd(i, 2)) * out, w = (0.55f + 0.25f * rnd(i, 3)) * p * out; face(a, 0); lump(m, cos(a) * q, -0.86f, sin(a) * q, w, 0.17f * p * (1 - 0.5f * e), w, 0.55f, 0.55f, t, i, left); }
        spray(m, 0, -0.4f, 0, R, 0.22f * p, e, 22, 9, -0.95f, t);
    }
    // ------------------------------------------------------------------ Ultimate: Great Slime Engulf
    /** Gel wells up over the field and gathers into one great slime overhead (0..140); it drops, strikes at 150 and swallows the field in a dome that settles. */
    private static void ultimate(MagicMesh m, float t, float dur, float r) {
        dye(LOW, HIGH, WHITE); nearFrom = 3.6f;
        float age = t - 150, left = 1 - smooth((t - dur + 14) / 14), open = ease(t / 40), grow = ease((t - 16) / 100), fall = clamp((t - 150 + 10) / 10);
        pool(m, r * (0.9f * open + 0.15f * ease(age / 14)), 0.12f, 0.22f, age >= 0 ? 0.7f : -0.3f, t, 0.66f, left);
        if (age < 0) {
            float S = 4.2f * grow, y = mix(11 + 0.5f * sin(t * 0.09f), S * 0.7f, fall * fall), sq = 1 + 0.07f * sin(t * 0.23f);
            if (S > 0.1f) { face(PI / 4 + 0.1f * sin(t * 0.03f), 0.04f * sin(t * 0.11f)); lump(m, 0, y, 0, S * sq, S * 0.82f / sq, S * sq, 0.55f, 0.4f, t, 3, 1);
                for (int e = -1; e <= 1; e += 2) box(m, S * sq * 0.72f + e * S * 0.2f, y + S * 0.12f, S * sq * 0.72f - e * S * 0.2f, S * 0.09f, 0, S * 0.09f, 0, S * 0.13f, 0, -S * 0.09f, 0, S * 0.09f, EDGE, RIM, 1); }
            for (int i = 0; i < 8; i++) {                                   // strands and drops that climb to it
                float a = i * TAU / 8 + 0.4f, q = r * 0.7f, up = span(t, 10 + i * 4, 30 + i * 4, 150 - 22, 150 - 6), x = cos(a) * q, z = sin(a) * q;
                if (up > 0.05f && fall <= 0) thread(m, x, 0.15f, z, x * 0.12f, y - S * 0.6f, z * 0.12f, -1.5f, 0.34f * up, up);
                if (up > 0.02f) { face(a, 0); float s = 0.9f * up; lump(m, x, s * 0.6f, z, s, s * 0.7f, s, 0.55f, 0.4f, t, i, 1); }
                float f = frac(t / 36f + i / 8f); if (t > 30) bit(m, x * (1 - f), mix(0.3f, y - S, f) + 2.5f * sin(PI * f), z * (1 - f), 0.3f * sin(PI * f), t * 0.2f + i);
            }
            return;
        }
        float h = clamp(age / 24), up = ease(age / 9), R = r * 0.92f * up, H = r * 0.55f * up * (1 - 0.75f * smooth((age - 16) / 34)) * (1 + 0.09f * sin(age * 0.8f) * (1 - h));
        int n = m.some(32, 18);                                              // the dome that engulfs, settling
        for (int j = 0; j <= 7; j++) for (int i = 0; i <= n; i++) {
            float a = TAU * (i % n) / n, b = PI / 2 * j / 7, wave = 1 + 0.06f * sin(a * 5 + t * 0.4f + j) + 0.04f * sin(a * 9 - t * 0.3f), q = R * cos(b) * wave, px = cos(a) * q, pz = sin(a) * q, y = 0.05f + H * sin(b) * wave;
            m.node(px, y, pz, 0.5f, 0.5f, alpha(j == 0 ? EDGE : j % 3 == 0 ? ROSE : j % 3 == 1 ? 0xFF6A4CB4 : 0xFFAE92E6, left * (j == 0 ? 0.95f : 0.5f) * near(m, px, y, pz)));
        }
        m.net(SOFT, false, n + 1);
        for (int i = 0, c = m.some(14, 8); i < c; i++) {                     // lumps riding on its skin
            float a = i * 2.39996f, b = 0.15f + 1.1f * rnd(i, 3), s = (0.5f + 0.5f * rnd(i, 4)) * up;
            face(a, 0.3f * sin(t * 0.2f + i)); lump(m, cos(a) * R * cos(b), H * sin(b) + 0.2f, sin(a) * R * cos(b), s, s * 0.8f, s, 0.55f, 0.4f, t, i, left);
        }
        wall(m, 0.02f, r * ease(age / 13), 2.6f * (1 - h) + 0.15f, 0.3f * (1 - h), t, 5, left * (1 - smooth((age - 20) / 14)));
        spray(m, 0, 3, 0, r * 1.05f, 0.75f, clamp(age / 30), 30, 3, 0.1f, t);
    }
}
