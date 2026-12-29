package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * Nine attacks of the Crimson Sovereign (docs/owner/art/follower_rework/new_effects_4.md, section crimsona). Their solid things ({@link CrimsonAModels}) are modelled in Blender: docs/owner/art/follower_rework/crimson_sovereign/kit/crimsona_make.py.
 * {@link MagicMesh#SIGN_CRIMSONA} holds no sigil (none of the nine opens with one) but the heights of his flowing magic: ruby liquid, mist, light, ink. The poses are in crimson_sovereign/effects. Render thread only, nothing is allocated while drawing.
 */
final class CrimsonAMoves {
    private CrimsonAMoves() {}

    static final java.util.Set<String> MOVES = java.util.Set.of("sovereign_crimson_edge", "sovereign_blade_crown", "sovereign_bloody_decree", "sovereign_sanguine_stride", "sovereign_sword_stair", "sovereign_crimson_sky_cleave", "sovereign_throne_rift", "sovereign_execution_verdict", "sovereign_veil_of_crimson_mist");
    private static final int WHITE = 0xFFFFFFFF, RUBY = 0xFFD0142A, BLOOD = 0xFF8E0A1E, WINE = 0xFF4A0410, ROSE = 0xFFFF7A62, GOLD = 0xFFFFB83A, CREAM = 0xFFFFE7B0, DUST = 0xFF8A5A44;
    private static final float TAU = 6.2832f, PI = 3.1416f;
    private static final int KIT = KIT_CRIMSONA, FX = SIGN_CRIMSONA;

    static boolean draw(String move, MagicMesh m, float t) {
        if (t <= 0) return MOVES.contains(move);                                 // every one grows from nothing
        switch (move) {
            case "sovereign_crimson_edge" -> edge(m, t);
            case "sovereign_blade_crown" -> crown(m, t);
            case "sovereign_bloody_decree" -> decree(m, t);
            case "sovereign_sanguine_stride" -> stride(m, t);
            case "sovereign_sword_stair" -> stair(m, t);
            case "sovereign_crimson_sky_cleave" -> sky(m, t);
            case "sovereign_throne_rift" -> rift(m, t);
            case "sovereign_execution_verdict" -> verdict(m, t);
            case "sovereign_veil_of_crimson_mist" -> veil(m, t);
            default -> { return false; }
        }
        return true;
    }

    // ------------------------------------------------------------------ how a thing stands: its side, its up (the y of the model) and its front
    private static float sx, sy, sz, ux, uy, uz, fx, fy, fz;
    /** It looks along +z: first rolled, then its nose lifted, then turned to +x. */
    private static void look(float yaw, float pitch, float roll) {
        float c = cos(pitch), s = sin(pitch), a = cos(yaw), b = sin(yaw), p = cos(roll), q = sin(roll);
        fx = b * c; fy = s; fz = a * c;
        float vx = -b * s, vy = c, vz = -a * s;
        sx = a * p + vx * q; sy = vy * q; sz = -b * p + vz * q;
        ux = vx * p - a * q; uy = vy * p; uz = vz * p + b * q;
    }
    /** Its y runs along d, its front lies as near to n as it can. */
    private static void along(float dx, float dy, float dz, float nx, float ny, float nz) {
        float l = Math.max(1e-5f, len(dx, dy, dz)); ux = dx / l; uy = dy / l; uz = dz / l;
        sx = uy * nz - uz * ny; sy = uz * nx - ux * nz; sz = ux * ny - uy * nx; l = Math.max(1e-5f, len(sx, sy, sz)); sx /= l; sy /= l; sz /= l;
        fx = sy * uz - sz * uy; fy = sz * ux - sx * uz; fz = sx * uy - sy * ux;
    }
    /** Turns it round its own side: the up goes towards its front. */
    private static void tip(float a) {
        float c = cos(a), s = sin(a), x = ux, y = uy, z = uz;
        ux = x * c + fx * s; uy = y * c + fy * s; uz = z * c + fz * s; fx = fx * c - x * s; fy = fy * c - y * s; fz = fz * c - z * s;
    }
    /** ... round its own up: the front goes towards its side. */
    private static void swing(float a) {
        float c = cos(a), s = sin(a), x = fx, y = fy, z = fz;
        fx = x * c + sx * s; fy = y * c + sy * s; fz = z * c + sz * s; sx = sx * c - x * s; sy = sy * c - y * s; sz = sz * c - z * s;
    }
    /** ... and round its own front: the up goes towards its side. */
    private static void roll(float a) {
        float c = cos(a), s = sin(a), x = ux, y = uy, z = uz;
        ux = x * c + sx * s; uy = y * c + sy * s; uz = z * c + sz * s; sx = sx * c - x * s; sy = sy * c - y * s; sz = sz * c - z * s;
    }
    private static final float[] KEEP = new float[9], O = new float[10];
    private static void keep() { KEEP[0] = sx; KEEP[1] = sy; KEEP[2] = sz; KEEP[3] = ux; KEEP[4] = uy; KEEP[5] = uz; KEEP[6] = fx; KEEP[7] = fy; KEEP[8] = fz; }
    private static void back() { sx = KEEP[0]; sy = KEEP[1]; sz = KEEP[2]; ux = KEEP[3]; uy = KEEP[4]; uz = KEEP[5]; fx = KEEP[6]; fy = KEEP[7]; fz = KEEP[8]; }
    private static float len(float x, float y, float z) { return (float) Math.sqrt(x * x + y * y + z * z); }
    /** Past 1 and back again: something that arrives with weight. */
    private static float over(float x) { x = clamp(x) - 1; return 1 + 2.2f * x * x * x + 1.2f * x * x; }
    /** The width of a tongue of liquid along its length: thick low down, drawn out to a point. */
    private static float lick(float u) { u = clamp(u); return 2.6f * (float) Math.sqrt(u + 0.004f) * (1 - u); }
    private static float sq(float x) { x = clamp(x); return x * x; }
    /** The turn that shows a thing standing at x, z to whoever looks. */
    private static float toEye(MagicMesh m, float x, float z) { return (float) Math.atan2(m.eye(0) - x, m.eye(2) - z); }

    private static void put(MagicMesh m, Props.Model d, float x, float y, float z, float scale) { put(m, d, x, y, z, scale, -99, 99, 0, 0, 0); }
    private static void put(MagicMesh m, Props.Model d, float x, float y, float z, float scale, float from, float to, float hot, int light, float gone) { Props.thing(m, KIT, d, x, y, z, ux, uy, uz, sx, sy, sz, scale, from, to, 1, hot, light, gone); }
    /** Squeezed: {@code wide} along its side, {@code high} along its up; its depth is the product of both. */
    private static void squeeze(MagicMesh m, Props.Model d, float x, float y, float z, float wide, float high, float hot, int light, float gone) { Props.thing(m, KIT, d, x, y, z, ux * high, uy * high, uz * high, sx * wide, sy * wide, sz * wide, 1, -99, 99, 1, hot, light, gone); }
    /** The same out of his flowing magic instead of matter. */
    private static void flow(MagicMesh m, Props.Model d, float x, float y, float z, float scale, float hot, int light, float gone) { Props.thing(m, FX, d, x, y, z, ux, uy, uz, sx, sy, sz, scale, -99, 99, 0.3f, hot, light, gone); }

    // ------------------------------------------------------------------ bands and pictures painted with a cell of one of the two sheets (x, y, width, height in pixels)
    private static final int KNOTS = 200;
    private static final float[] X = new float[KNOTS], Y = new float[KNOTS], Z = new float[KNOTS], H = new float[KNOTS];
    private static final int[] C = new int[KNOTS];
    private static int n;
    private static void at(float x, float y, float z, float half, int argb) { if (n < KNOTS) { X[n] = x; Y[n] = y; Z[n] = z; H[n] = half; C[n++] = argb; } }
    /** The points given become a band turned to you, the cell's u along it from u0 to u1 and its height across it. */
    private static void band(MagicMesh m, int tex, boolean light, float cx, float cy, float cw, float ch, float u0, float u1) {
        int k = n; n = 0; if (k < 2) return;
        for (int i = 0; i < k; i++) {
            int a = Math.max(0, i - 1), b = Math.min(k - 1, i + 1);
            float dx = X[b] - X[a], dy = Y[b] - Y[a], dz = Z[b] - Z[a], vx = m.eye(0) - X[i], vy = m.eye(1) - Y[i], vz = m.eye(2) - Z[i], x = dy * vz - dz * vy, y = dz * vx - dx * vz, z = dx * vy - dy * vx, l = H[i] / Math.max(1e-5f, len(x, y, z)), u = (cx + mix(u0, u1, i / (k - 1f)) * cw) / 256f;
            m.node(X[i] - x * l, Y[i] - y * l, Z[i] - z * l, u, (cy + 0.3f) / 256f, C[i]); m.node(X[i] + x * l, Y[i] + y * l, Z[i] + z * l, u, (cy + ch - 0.3f) / 256f, C[i]);
        }
        m.net(tex, light, 2);
    }
    /** ... of ruby liquid that runs by {@code scroll}. */
    private static void pour(MagicMesh m, float u, float scroll) { band(m, FX, false, 0, 0, 256, 32, scroll, scroll + u); }
    /** The cell's height runs along the band instead (light rays, blades of light): v 0 at the first point. */
    private static void ray(MagicMesh m, boolean light, float cx, float cy, float cw, float ch) {
        int k = n; n = 0; if (k < 2) return;
        for (int i = 0; i < k; i++) {
            int a = Math.max(0, i - 1), b = Math.min(k - 1, i + 1);
            float dx = X[b] - X[a], dy = Y[b] - Y[a], dz = Z[b] - Z[a], vx = m.eye(0) - X[i], vy = m.eye(1) - Y[i], vz = m.eye(2) - Z[i], x = dy * vz - dz * vy, y = dz * vx - dx * vz, z = dx * vy - dy * vx, l = H[i] / Math.max(1e-5f, len(x, y, z)), v = (cy + 0.4f + (ch - 0.8f) * i / (k - 1f)) / 256f;
            m.node(X[i] - x * l, Y[i] - y * l, Z[i] - z * l, (cx + 0.4f) / 256f, v, C[i]); m.node(X[i] + x * l, Y[i] + y * l, Z[i] + z * l, (cx + cw - 0.4f) / 256f, v, C[i]);
        }
        m.net(FX, light, 2);
    }
    /** One cell as a picture that faces you, {@code half} wide and {@code high} tall (half sizes), turned by {@code turn}. */
    private static void pic(MagicMesh m, boolean light, float cx, float cy, float cw, float ch, float x, float y, float z, float half, float high, float turn, int argb) {
        if (half <= 0.01f || argb >>> 24 < 3) return;
        m.facing(x, y, z, O); float c = cos(turn), s = sin(turn);
        for (int i = 0; i < 4; i++) {
            float a = (i % 2 * 2 - 1) * half, b = (1 - i / 2 * 2) * high, p = a * c - b * s, q = a * s + b * c;
            m.node(x + O[3] * p + O[6] * q, y + O[7] * q, z + O[5] * p + O[8] * q, (cx + 0.4f + (cw - 0.8f) * (i % 2)) / 256f, (cy + 0.4f + (ch - 0.8f) * (i / 2)) / 256f, argb);
        }
        m.net(FX, light, 2);
    }
    private static void puff(MagicMesh m, float x, float y, float z, float half, float turn, int argb) { pic(m, false, 96, 32, 64, 64, x, y, z, half, half, turn, argb); }
    /** A round drop of ruby liquid with its own highlight, {@code tall} times as high as wide. */
    /** Drops thrown up in a short ring that fall back: r how far, high how high, h 0..1 its time. Each is drawn along its own flight, a fat head and a thin tail, so it is never a ball. */
    private static void drops(MagicMesh m, int many, float x, float y, float z, float r, float high, float h, float half, int seed) {
        if (h <= 0 || h >= 1) return;
        for (int i = 0; i < many; i++) {
            float own = rnd(i + seed, 5), a = h * (1.15f + 0.9f * rnd(i + seed, 9)); if (a >= 1) continue;      // each its own size, height and end
            float g = TAU * (i + 0.8f * rnd(i + seed, 3)) / many, far = r * (0.7f + 0.6f * own), top = high * (0.35f + 0.9f * own), w = half * (0.35f + 0.5f * rnd(i + seed, 7)) * Math.min(1, (1 - a) * 5); int c = blend(0xFFC81830, BLOOD, 0.5f * rnd(i + seed, 11));
            for (int k = 0; k < 5; k++) { float b = Math.max(0, a - 0.24f * (1 - k / 4f)), d = far * (0.35f + 0.65f * b); at(x + sin(g) * d, y + 0.08f + top * 4 * b * (1 - b), z + cos(g) * d, w * (k == 0 ? 0.03f : k == 1 ? 0.22f : k == 2 ? 0.50f : k == 3 ? 0.68f : 0.34f), c); }
            pour(m, 0.2f, 0.1f * i);
        }
    }

    // ------------------------------------------------------------------ thick ruby liquid that stands up as a wall: columns of a foot (X, Y, Z), a height (H) and a way to lean (DX, DZ); every column gets the same section
    private static final float[] DX = new float[KNOTS], DY = new float[KNOTS], DZ = new float[KNOTS], UP = {0, 1, 0}, P = new float[40 * 12 * 3];
    /** A thin wall that leans out and rolls its rim over; how far out and how high, foot first. */
    private static final float[] LIP = {0, 0, 0.08f, 0.36f, 0.24f, 0.72f, 0.50f, 1, 0.78f, 0.98f, 0.86f, 0.76f};
    /** A low spill pressed outwards from the middle: a shallow pool, one soft swell round it, a rim that droops to the ground. */
    private static final float[] SPILL = {0, 0.42f, 0.42f, 0.50f, 0.56f, 1, 0.70f, 0.90f, 0.86f, 0.64f, 0.97f, 0.38f, 1, 0};
    /** A breaker cut through: up its back, over the crest to the falling tip (8), then back under it and down its hollow face (7). */
    private static final float[] BREAKER = {-1.9f, 0, -1.10f, 0.26f, -0.52f, 0.62f, -0.02f, 0.91f, 0.50f, 1, 1.00f, 0.90f, 1.34f, 0.62f, 1.46f, 0.28f, 1.16f, 0.56f, 0.84f, 0.75f, 0.48f, 0.81f, 0.16f, 0.70f, -0.04f, 0.48f, -0.04f, 0.22f, 0.20f, 0}, CURL = new float[30];
    private static void wall(MagicMesh m, float[] cut, float out, float on, int hollow, int foot, int body, int crest) {
        int k = n, rows = cut.length / 2; n = 0; if (k < 2 || on <= 0.4f) return;
        for (int i = 0; i < k; i++) for (int r = 0; r < rows; r++) { float o = cut[r * 2] * out * (0.35f + 0.65f * H[i]), up = cut[r * 2 + 1] * H[i]; int a = (i * rows + r) * 3; P[a] = X[i] + DX[i] * o + UP[0] * up; P[a + 1] = Y[i] + DY[i] * o + UP[1] * up; P[a + 2] = Z[i] + DZ[i] * o + UP[2] * up; }
        for (int i = 0; i < k; i++) for (int r = 0; r < rows; r++) {             // shaded like molten glass: deep where you look into it, dark and thinner where it turns away, a soft light on what faces the sky
            int a = (i * rows + r) * 3, c0 = (Math.max(0, i - 1) * rows + r) * 3, c1 = (Math.min(k - 1, i + 1) * rows + r) * 3, r0 = (i * rows + Math.max(0, r - 1)) * 3, r1 = (i * rows + Math.min(rows - 1, r + 1)) * 3;
            float ax = P[c1] - P[c0], ay = P[c1 + 1] - P[c0 + 1], az = P[c1 + 2] - P[c0 + 2], bx = P[r1] - P[r0], by = P[r1 + 1] - P[r0 + 1], bz = P[r1 + 2] - P[r0 + 2], nx = ay * bz - az * by, ny = az * bx - ax * bz, nz = ax * by - ay * bx, l = 1 / Math.max(1e-5f, len(nx, ny, nz)), vx = m.eye(0) - P[a], vy = m.eye(1) - P[a + 1], vz = m.eye(2) - P[a + 2], v = 1 / Math.max(1e-3f, len(vx, vy, vz)), see = (nx * vx + ny * vy + nz * vz) * l * v;
            if (see < 0) { l = -l; see = -see; } nx *= l; ny *= l; nz *= l; float hx = vx * v + 0.36f, hy = vy * v + 0.90f, hz = vz * v - 0.45f, sun = Math.max(0, (nx * hx + ny * hy + nz * hz) / Math.max(0.01f, len(hx, hy, hz))), rim = 1 - see, h = cut[r * 2 + 1]; sun *= sun; sun *= sun; sun *= sun; sun *= sun;
            int deep = blend(blend(h < 0.7f ? blend(foot, body, h / 0.7f) : blend(body, crest, (h - 0.7f) / 0.3f), foot, 0.80f * rim * rim + 0.35f * Math.max(0, -ny)), 0xFFFF9A88, 0.60f * sun);
            if (r >= hollow) deep = blend(deep, foot, 0.60f);
            m.node(P[a], P[a + 1], P[a + 2], (128.4f + 63.2f * (1 - Math.abs(i / 4f % 2 - 1))) / 256f, (168.4f + 63.2f * (0.93f - 0.86f * Math.min(1, h))) / 256f, alpha(deep, on * (0.94f - 0.10f * rim * rim)));
        }
        m.net(FX, false, rows);
    }
    /** A low spill of it round a middle, r out to its rim, the far side first; uneven, its far rim now near, now far, all of it round. */
    private static void well(MagicMesh m, float x, float y, float z, float r, float high, int half, float on, float seed) {
        if (r <= 0.02f || high <= 0.02f) return;
        float far = (float) Math.atan2(x - m.eye(0), z - m.eye(2));
        for (int s = -1; s <= 1; s += 2) {
            for (int i = 0; i <= half; i++) { float g = far + s * PI * i / half; float tongue = 1 + 0.22f * sin(2 * g + seed) + 0.20f * sin(3 * g + seed * 2.3f) + 0.10f * sin(5 * g - seed); DX[n] = sin(g) * tongue; DY[n] = 0; DZ[n] = cos(g) * tongue; at(x, y, z, high * (1 + 0.20f * sin(3 * g + seed) + 0.12f * sin(5 * g + seed * 2.3f)), 0); }
            wall(m, SPILL, r / (0.35f + 0.65f * high), on, 99, 0xFF5A0614, 0xFFA80E22, 0xFFE0283A);
        }
    }

    /** Glass out of a ball round its own origin: shaded round instead of face by face, clear where you look through it, dark and thick where it turns away. {@code reveal}: how high it has grown; {@code clear}: how much the side towards you gives way. */
    private static void glass(MagicMesh m, Props.Model d, float x, float y, float z, float scale, float ball, float reveal, float clear, float hot, float gone) {
        for (int pass = 0; pass < 2; pass++) for (int i = 0; i < d.faces; i++) {
            float mx = 0, my = 0, mz = 0; for (int k = 0; k < 12; k += 3) { mx += d.at[i * 12 + k]; my += d.at[i * 12 + k + 1]; mz += d.at[i * 12 + k + 2]; }
            float wx = sx * mx + ux * my + fx * mz, wy = sy * mx + uy * my + fy * mz, wz = sz * mx + uz * my + fz * mz, ex = m.eye(0) - x - wx * scale / 4, ey = m.eye(1) - y - wy * scale / 4, ez = m.eye(2) - z - wz * scale / 4; boolean near = wx * ex + wy * ey + wz * ez > 0; if (near != (pass == 1)) continue;
            for (int c = 0; c < 4; c++) {
                int k = c == 2 ? 3 : c == 3 ? 2 : c, a = i * 12 + k * 3; float px = d.at[a], py = d.at[a + 1], pz = d.at[a + 2], l = 1 / ball, nx = (sx * px + ux * py + fx * pz), ny = (sy * px + uy * py + fy * pz), nz = (sz * px + uz * py + fz * pz), X = x + nx * scale, Y = y + ny * scale, Z = z + nz * scale; nx *= l; ny *= l; nz *= l;
                float vx = m.eye(0) - X, vy = m.eye(1) - Y, vz = m.eye(2) - Z, v = 1 / Math.max(1e-3f, len(vx, vy, vz)), face = Math.abs(nx * vx + ny * vy + nz * vz) * v, rim = 1 - Math.min(1, face), sun = Math.max(0, (near ? 1 : -1) * (nx * 0.36f + ny * 0.78f - nz * 0.51f)); sun *= sun * sun; sun *= sun;
                float on = (0.60f + 0.34f * rim * rim) * (near ? 1 - clear * (1 - 0.6f * rim) : 1) * clamp((reveal - py) * 1.2f) * (1 - gone);
                m.node(X, Y, Z, d.uv[i * 8 + k * 2], d.uv[i * 8 + k * 2 + 1], alpha(blend(blend(blend(d.col[i * 4 + k], 0xFF5A0616, 0.55f * rim * rim), 0xFFFFD8C0, 0.45f * sun), 0xFFFFA060, hot), on));
            }
            m.net(FX, false, 2);
        }
    }
    /** Light that keeps its colour by day: a body first, the light on top. */
    private static void lamp(MagicMesh m, float x, float y, float z, float r, int argb, float on) {
        if (on <= 0.02f || r <= 0.01f) return;
        m.sprite(SOFT, false, x, y, z, r * 1.5f, 0, alpha(argb, 0.55f * on)); m.sprite(SOFT, true, x, y, z, r * 1.5f, 0, alpha(argb, 0.5f * on)); m.sprite(SOFT, true, x, y, z, r * 0.55f, 0, alpha(blend(argb, WHITE, 0.7f), 0.8f * on));
    }

    // ================================================================== Crimson Edge: the blade drinks the red of the cape; three cuts leave three bent bands of ruby glass that cross to the mark of his house, crack and slide apart down the line
    private static final Props.Model[] CUT = {CrimsonAModels.CUT0, CrimsonAModels.CUT1, CrimsonAModels.CUT2, CrimsonAModels.CUT3, CrimsonAModels.CUT4, CrimsonAModels.CUT5, CrimsonAModels.CUT6, CrimsonAModels.CUT7, CrimsonAModels.CUT8, CrimsonAModels.CUT9};
    private static final float[] LEAN = {-1.02f, 1.02f, 0f}, LANDS = {10, 13, 17};
    private static void edge(MagicMesh m, float t) {
        // the hem of the cape runs up the steel as thick red, the steel keeps it
        float wet = smooth((t - 2) / 5) * (1 - smooth((t - 22) / 5));
        if (wet > 0.01f) {
            grip(EDGE, t); float l = (mix(1.3f, 2.1f, smooth((t - 5) / 3)) + 1.3f * span(t, 5, 7.5f, 8.8f, 10.5f)) * smooth((t - 2) / 5);
            for (int k = 0; k <= 8; k++) { float f = k / 8f; at(O[0] + O[3] * l * f, O[1] + O[4] * l * f, O[2] + O[5] * l * f, (0.05f + (0.16f + 0.10f * span(t, 5, 7.5f, 8.8f, 10.5f)) * sq(f * 5)) * (float) Math.sqrt(1 - f * f), alpha(blend(BLOOD, RUBY, f), wet)); } pour(m, 0.3f, -t * 0.02f);
            float sip = span(t, 1, 3, 6, 9);
            if (sip > 0.02f) for (int s = 0; s < 3; s++) {
                float g = 0.35f + 0.3f * s, hx = O[0] + O[3] * g, hy = O[1] + O[4] * g, hz = O[2] + O[5] * g;
                for (int k = 0; k <= 6; k++) { float f = k / 6f, u = 1 - f; at(mix(-0.25f + 0.28f * s, hx, f) + 0.12f * sin(f * 6 + s * 2 + t * 0.5f) * u, mix(0.30f + 0.1f * s, hy, f * f), mix(-0.62f, hz, f) - 0.30f * sin(PI * f), (0.11f + 0.15f * u) * sip, alpha(blend(RUBY, BLOOD, u), sip)); } pour(m, 0.35f, s * 0.3f - t * 0.05f);
            }
        }
        for (int c = 0; c < 3; c++) {
            float a = t - LANDS[c] + 1; if (a <= 0) continue;                    // it opens from one end to the other in a tick and a half, together with the arm
            float cy = c == 2 ? 2.35f : 1.95f, cz = 0.75f + 0.10f * c, breaks = t - 26 - (2 - c) * 0.8f, sizeUp = 1 + 0.10f * (1 - ease(a / 5)), beat = 0.42f * span(t, 18, 20, 21, 26), fresh = 0.75f * (1 - clamp(a / 4.5f));
            for (int k = 0; k < 10; k++) {
                int i = c == 1 ? k : k; if (c == 2 && i < 2) continue;
                float born = clamp((a - 1.5f * (9 - i) / 9f) * 1.6f); if (born <= 0) continue;
                float th = -1.31f + 0.262f * (i + 0.5f), out = clamp((breaks - Math.abs(i - 4.5f) * 0.35f) / 12); if (out >= 1) continue;
                look(0, 0, LEAN[c]); float ry = sin(th) * 3.2f, rz = cos(th) * 3.2f, px = ux * ry, py = uy * ry, w = ease(out), r1 = rnd(i + 10 * c, 3) - 0.5f, r2 = rnd(i + 10 * c, 5) - 0.5f;
                float gx = px * 0.32f * w + r1 * 0.6f * w, gy = py * 0.12f * w - 1.9f * out * out, gz = (1.3f + 2.2f * rnd(i + 10 * c, 7)) * w;
                // turned round its own middle, not round the middle of the band
                if (out > 0) { tip(r1 * 2.4f * w); roll(r2 * 2.6f * w); }
                float mx = ux * ry + fx * rz, my = uy * ry + fy * rz, mz = uz * ry + fz * rz, k2 = sizeUp * (0.35f + 0.65f * born);
                float bx = px, by = py, bz = rz;
                if (cy + by * sizeUp + gy < -0.6f) continue;
                put(m, CUT[i], bx * sizeUp + gx - mx * k2, cy + by * sizeUp + gy - my * k2, cz + bz * sizeUp + gz - mz * k2, k2, -99, 99, Math.max(fresh, Math.max(beat, 0.9f * sq((out - 0.45f) * 1.8f) * 0.5f)), fresh > beat ? 0xFFFFC890 : 0xFFFF8A60, sq(out * 1.15f - 0.2f));
            }
            // the cut itself: a rim of light runs along the gold, its middle bursts against the foe
            float hit = clamp(a / 8);
            if (hit < 1) {
                look(0, 0, LEAN[c]); float on = 1 - hit * hit;
                for (int k = 0; k <= 12; k++) { float th = (c == 2 ? -0.75f : -1.25f) + (c == 2 ? 2.0f : 2.5f) * k / 12f, r = 3.55f * sizeUp + 0.5f * hit, y = sin(th) * r, z = cos(th) * r; at(ux * y, cy + uy * y, cz + z, (0.05f + 0.36f * cos(th * 1.2f)) * on * clamp((a - 1.5f * (12 - k) / 12f) * 2), alpha(ROSE, on)); } pour(m, 0.4f, c * 0.3f - t * 0.03f);
                // where it strikes the glass is still soft: it swells back towards him in a thick ring and throws drops
                float bz = cz + 3.7f, by = cy - (c == 2 ? 0.9f : 0.2f), grow = ease(hit * 1.9f), r = (c == 2 ? 0.45f : 0.3f) + (c == 2 ? 1.15f : 0.7f) * grow;
                UP[1] = 0; UP[2] = -1; for (int k = 0; k <= 16; k++) { float g = TAU * k / 16; DX[n] = sin(g); DY[n] = cos(g); DZ[n] = 0; at(sin(g) * r, Math.max(0.05f, by + cos(g) * r), bz, (c == 2 ? 1.25f : 0.85f) * (1 + 0.2f * sin(3 * g + c)) * grow * (1 - 0.8f * hit * hit), 0); } wall(m, LIP, c == 2 ? 0.8f : 0.5f, on, 99, WINE, 0xFFA80E22, 0xFFE0283A); UP[1] = 1; UP[2] = 0;
                drops(m, c == 2 ? 7 : 4, 0, by - 0.3f, bz - 0.4f, c == 2 ? 2.3f : 1.5f, 1.4f, hit, 0.20f, c * 13);
                int chips = m.some(c == 2 ? 12 : 7, 4);
                for (int k = 0; k < chips; k++) { float g = TAU * rnd(k + 20 * c, 11), v = 1.2f + 2.4f * rnd(k + 20 * c, 13), f = ease(hit); look(g + t * 0.3f, g * 2 + t * 0.4f, g); put(m, k % 2 == 0 ? CrimsonAModels.CHIP0 : CrimsonAModels.CHIP1, cos(g) * v * f, Math.max(0.1f, cy - 0.3f + sin(g) * v * f * 0.8f - 1.6f * hit * hit), bz + (0.4f + 2.2f * rnd(k + 20 * c, 17)) * f, (0.30f + 0.35f * rnd(k, 19)) * (1 - hit * hit)); }
            }
        }
    }
    /** The fist (0-2) and the way the blade points (3-5) at the moment t, out of a table that ca.py printed. */
    private static void grip(float[] table, float t) {
        int last = table.length / 6 - 1, i = Math.min(last, (int) t), j = Math.min(last, i + 1); float k = clamp(t - i);
        for (int a = 0; a < 6; a++) O[a] = mix(table[i * 6 + a], table[j * 6 + a], k);
    }
    private static final float[] EDGE = {-0.35f, 0.86f, 0.19f, -0.01f, 0.15f, 0.99f, -0.29f, 0.87f, 0.23f, 0.37f, 0.15f, 0.92f, -0.17f, 0.94f, 0.30f, 0.94f, 0.08f, 0.33f, -0.05f, 1.03f, 0.34f, 0.87f, -0.05f, -0.49f, -0.00f, 1.07f, 0.34f, 0.62f, -0.10f, -0.78f, -0.14f, 0.98f, 0.34f, 0.55f, -0.05f, -0.83f, -0.29f, 0.92f, 0.30f, 0.48f, 0.01f, -0.88f, -0.45f, 0.90f, 0.24f, 0.40f, 0.06f, -0.92f, -0.50f, 1.37f, 0.52f, -0.03f, 0.48f, -0.88f, -0.55f, 1.81f, 0.23f, -0.45f, 0.72f, -0.52f, -0.18f, 1.28f, 0.53f, 0.42f, -0.12f, 0.90f, 0.01f, 1.09f, 0.34f, 0.86f, -0.42f, 0.30f, 0.07f, 1.53f, 0.36f, 0.81f, 0.57f, 0.10f, -0.35f, 1.30f, 0.54f, -0.36f, -0.10f, 0.93f, -0.60f, 1.10f, 0.38f, -0.84f, -0.44f, 0.30f, -0.44f, 1.59f, 0.49f, -0.82f, 0.06f, -0.56f, -0.26f, 1.92f, 0.06f, 0.02f, 0.50f, -0.86f, -0.22f, 1.16f, 0.53f, 0.00f, -0.10f, 1.00f, -0.20f, 0.99f, 0.46f, 0.00f, -0.34f, 0.94f, -0.20f, 0.99f, 0.46f, 0.00f, -0.34f, 0.94f, -0.20f, 0.99f, 0.45f, 0.00f, -0.34f, 0.94f, -0.20f, 0.98f, 0.45f, 0.00f, -0.33f, 0.94f, -0.20f, 0.98f, 0.45f, 0.00f, -0.33f, 0.94f, -0.20f, 0.98f, 0.45f, 0.00f, -0.33f, 0.94f, -0.20f, 0.98f, 0.45f, 0.00f, -0.32f, 0.95f, -0.20f, 0.97f, 0.45f, 0.00f, -0.32f, 0.95f, -0.20f, 0.97f, 0.44f, -0.00f, -0.31f, 0.95f};

    // ================================================================== Blade Crown: the crown is shaken out like a dice cup, its four blades (sun, lily, eagle, thorn) fly off and stand round the foe as the prongs of another crown
    private static final Props.Model[] DAG = {CrimsonAModels.DAGSUN, CrimsonAModels.DAGLILY, CrimsonAModels.DAGEAGLE, CrimsonAModels.DAGTHORN};
    private static final float[] GO = {10.6f, 13.9f, 17.2f, 20.5f}, IN = {16, 19.3f, 22.6f, 26}, EXAMPLE = {-2.4f, 0, 9.5f, 1.8f, 0, 11, 3.8f, 0, 8, -0.4f, 0, 6.5f}, W0 = new float[3], W1 = new float[3];
    private static void flight(int k, float f, float x, float y, float z, float[] to) {
        // over a high arc into its place, the point down at the end
        float sx = 0.35f - 0.10f * k, sy = 1.20f + 0.50f * k, sz = 2.25f - 0.10f * k, u = 1 - f, cx = mix(sx, x, 0.72f) + (k % 2 * 2 - 1) * 1.1f, cy = 6.2f + 0.4f * k, cz = mix(sz, z, 0.80f);
        to[0] = u * u * sx + 2 * u * f * cx + f * f * x; to[1] = u * u * sy + 2 * u * f * cy + f * f * y; to[2] = u * u * sz + 2 * u * f * cz + f * f * z;
    }
    private static void crown(MagicMesh m, float t) {
        // his crown, big enough to be seen: off the head, upside down, shaken, and back on
        float off = smooth((t - 2.4f) / 2.6f), home = smooth((t - 27) / 5), size = 0.34f + 0.70f * off * (1 - home);
        if (t > 2.2f && home < 1) {
            float shake = span(t, 5, 5.8f, 8.4f, 9.4f), o = off * (1 - home), sink = smooth((t - 9.5f) / 2) * (1 - home);
            look(0.5f * o, 0, 0); tip(-PI * 0.94f * o + 0.35f * shake * sin(t * 3.9f)); roll(0.30f * shake * sin(t * 3.9f + 1));
            put(m, CrimsonAModels.CROWN, 0.55f * o - 0.1f * sink, mix(1.98f, 3.0f, o) + 0.16f * shake * sin(t * 3.9f) + 0.45f * sink, mix(0, 0.80f, o) - 0.30f * sink, size, -99, 99, 0.35f * shake, 0xFFFFD080, 0);
            if (shake > 0) for (int k = 0; k < 4; k++) { float g = frac(t * 0.31f + k * 0.25f); lamp(m, 0.55f + 0.5f * (rnd(k, 3) - 0.5f), 2.3f - 0.9f * g, 0.80f + 0.5f * (rnd(k, 5) - 0.5f), 0.20f * (1 - g), RUBY, shake * (1 - g)); }
        }
        int own = m.foes(), all = own < 1 ? 4 : own; float lift = smooth((t - 37) / 8), gone = clamp((t - 37.5f) / 6.5f);
        for (int k = 0; k < 4; k++) {
            float a = t - 8.6f - 0.5f * k; if (a <= 0) continue;
            float px = own < 1 ? EXAMPLE[k * 3] : m.place[k * 3], py = own < 1 ? 0 : m.place[k * 3 + 1], pz = own < 1 ? EXAMPLE[k * 3 + 2] : m.place[k * 3 + 2], g = TAU / 8 + k * TAU / 4 + 0.35f, wide = all == 1 ? 1.85f : 0.87f, big = 2.45f;
            float ex = px + sin(g) * wide, ez = pz + cos(g) * wide, ey = py + 0.10f;
            float f = clamp((t - GO[k]) / (IN[k] - GO[k])), born = over(a / 2.4f);
            if (t < GO[k]) {                                                     // on the flat hand, one above the other, their points to the foe; the next to go draws back
                float line = smooth((a - 1) / 2), pull = sq((t - GO[k] + 1.6f) / 1.6f); flight(k, 0, ex, ey, ez, W0);
                float x = mix(0.5f, W0[0], line), y = mix(1.9f - 0.1f * k, W0[1] + 0.05f * sin(t * 0.7f + k), line), z = mix(0.85f, W0[2], line) - 0.55f * pull, tilt = mix(-1.4f, 0.10f + 0.35f * pull, line), l = 1.70f;
                look(0.2f * sin(t * 0.5f + k), tilt, 0); float dx = fx, dy = fy, dz = fz; along(-dx, -dy, -dz, 1, 0.2f, 0); put(m, DAG[k], x + dx * l * 0.9f, y + dy * l * 0.9f, z + dz * l * 0.9f, l * born, -99, 99, 0.9f * (1 - clamp(a / 3)) + 0.3f * pull, 0xFFFF9070, 0);
                lamp(m, x - dx * 0.8f, y - dy * 0.8f, z - dz * 0.8f, 0.16f, RUBY, 0.5f * line);
                continue;
            }
            if (f < 1) {
                float e = f * f * (1.6f - 0.6f * f); flight(k, e, ex, ey, ez, W0); flight(k, Math.min(1, e + 0.03f), ex, ey, ez, W1); if (e > 0.96f) { W1[1] -= 0.5f; } float l = mix(1.70f, big, f);
                along(W0[0] - W1[0], W0[1] - W1[1], W0[2] - W1[2], 1, 0.2f, 0); roll(0); swing(f * 9); put(m, DAG[k], W0[0], W0[1], W0[2], l, -99, 99, 0.25f, 0xFFFF9070, 0);
                float dx = ux, dy = uy, dz = uz;                                 // the velvet tail hangs from the pommel along the way it came
                for (int i = 0; i <= 7; i++) { float h = i / 7f, b = Math.max(0, e - 0.36f * h * smooth(f * 3)); flight(k, b, ex, ey, ez, W1); float q = 1 - smooth(h * 2); at(W1[0] + dx * l * 1.8f * (1 - 0.5f * h) , W1[1] + dy * l * 1.8f * (1 - 0.5f * h) + 0.16f * h * sin(h * 9 - t * 1.4f), W1[2] + dz * l * 1.8f * (1 - 0.5f * h), (0.10f + 0.26f * sin(PI * Math.min(1, h * 0.8f + 0.15f))) * smooth(f * 3), 0xFFFF9C9C); }
                band(m, KIT, false, 2, 6, 60, 50, 0, 1);
                for (int i = 0; i <= 7; i++) { float h = i / 7f, b = Math.max(0, e - 0.42f * h * smooth(f * 3)); flight(k, b, ex, ey, ez, W1); at(W1[0] + dx * l * h, W1[1] + dy * l * h, W1[2] + dz * l * h, 0.30f * (1 - h * h) * smooth(f * 3) + 0.02f, alpha(RUBY, 0.75f * (1 - h))); } pour(m, 0.4f, -t * 0.04f + k * 0.3f);
                continue;
            }
            // it stands: sinks in with a jolt, quivers, the last one closes the crown
            float s = t - IN[k], jolt = (1 - clamp(s / 7)) * 0.16f * sin(s * 2.6f), shut = over((t - 26) / 3), tight = all == 1 ? mix(1, 0.86f, shut) : 1, up = lift * 1.6f + ((1 - ease(s / 2)) * 0.5f);
            along(sin(g) * 0.16f + jolt * cos(g), 1, cos(g) * 0.16f - jolt * sin(g), sin(g), 0, cos(g)); put(m, DAG[k], px + sin(g) * wide * tight, ey + up, pz + cos(g) * wide * tight, big, -99, 99, 0.7f * (1 - clamp(s / 5)) + 0.35f * span(t, 26, 27, 28, 33), 0xFFFFA080, gone);
            if (s < 9) {
                drops(m, 2, ex, py, ez, 1.0f, 1.5f, s / 9, 0.30f, 7 * k); drops(m, 1, ex, py, ez, 1.75f, 0.9f, s / 8, 0.20f, 7 * k + 40);      // a short ring of heavy drops round the blade
            }
        }
        // the crown they make: a gold band round the waist, rising out of the ground with the blades
        float shut = t - 26 + 1.2f; if (shut <= 0) return;
        float grow = over(shut / 2.6f), flash = 1 - clamp((shut - 1.2f) / 9);
        if (all == 1) {
            float px = own < 1 ? 0 : m.place[0], py = own < 1 ? 0 : m.place[1], pz = own < 1 ? 6 : m.place[2]; look(0.35f, 0, 0); put(m, CrimsonAModels.CROWN, px, py + 0.15f + lift * 1.6f + 0.35f * grow, pz, 1.62f * (0.6f + 0.4f * grow), -99, 99, 0.8f * (1 - clamp(shut / 5)), 0xFFFFD890, gone);
            if (flash > 0) { float h = 1 - flash; well(m, px, py + 0.02f, pz, 2.2f + 1.0f * ease(h * 2), 0.5f * ease(h * 4) * (1 - 0.7f * smooth((h - 0.25f) / 0.7f)), 9, 1 - smooth((h - 0.4f) / 0.45f), 1); drops(m, 5, px, py + 0.4f, pz, 3.0f, 1.9f, h, 0.30f, 90); }
        } else for (int f = 0; f < all; f++) {
            float px = own < 1 ? EXAMPLE[f * 3] : m.place[f * 3], py = own < 1 ? 0 : m.place[f * 3 + 1], pz = own < 1 ? EXAMPLE[f * 3 + 2] : m.place[f * 3 + 2]; look(0.5f + f, 0, 0); put(m, CrimsonAModels.CROWN, px, py + 0.45f * grow + lift * 1.6f, pz, 1.12f * grow, -99, 99, 0.8f * (1 - clamp(shut / 5)), 0xFFFFD890, gone);
            if (flash > 0) drops(m, 2, px, py + 0.5f, pz, 1.9f, 1.7f, 1 - flash, 0.26f, 90 + 11 * f);
        }
    }


    // ================================================================== Bloody Decree: a scroll with gold rods, a name in ruby ink, the lion stamp on hot wax, and the seal that hangs over the foe
    private static void decree(MagicMesh m, float t) {
        final float fz = 8, cx = 0, cz = 5.15f;
        // the scroll, turned to you: it drops open, takes the name, and rolls itself up again
        float show = smooth(t / 3), open = over((t - 2.5f) / 4.5f) * (1 - smooth((t - 31) / 7)), close = clamp((t - 37.5f) / 5), k = 0.74f;
        if (t < 42.5f) {
            float yaw = toEye(m, cx, cz), top = 5.35f + 0.08f * sin(t * 0.3f), len = 0.25f + 2.75f * open, bot = top - len, half = 1.88f * k * show; look(yaw, 0, 0.03f * sin(t * 0.23f)); keep();
            squeeze(m, CrimsonAModels.ROD, cx, top, cz, k * show, k * show, 0.4f * (1 - show), 0xFFFFE0A0, close);
            float w = 0.10f * sin(t * 0.35f), hx = cx + sx * w, hy = bot + sy * w, hz = cz + sz * w; roll(0.05f * sin(t * 0.35f + 1)); squeeze(m, CrimsonAModels.ROD, hx, hy, hz, k * show, k * show, 0.4f * (1 - show), 0xFFFFE0A0, close); back();
            if (open > 0.03f && close <= 0) {
                int rows = 12; float shut = 1 - open;
                for (int side = 1; side >= -1; side -= 2) {
                    for (int i = 0; i <= rows; i++) { float v = i / (float) rows, y = top - len * v, bulge = side * 0.012f + 0.13f * sin(v * PI) + 0.10f * sin(v * 5 - t * 0.28f) * v, x0 = w * v; int c = blend(0xFFFFFFFF, 0xFFC9A67A, 0.5f * Math.abs(v - 0.5f) * 2 * (1 - open) + (side < 0 ? 0.5f : 0));
                        for (int j = 0; j < 2; j++) { float x = (j * 2 - 1) * half * side + x0; m.node(cx + sx * x + fx * bulge, y + sy * x, cz + sz * x + fz(bulge), (48.4f + 63.2f * (side > 0 ? j : 1 - j)) / 256f, (64.4f + 95.2f * v) / 256f, c); } }
                    m.net(KIT, false, 2);
                }
                float ink = clamp((t - 6) / 5.2f), dry = clamp((t - 12) / 5);          // the name writes itself, hot at the pen
                if (ink > 0) {
                    int cols = 10;
                    for (int j = 0; j < 2; j++) for (int i = 0; i <= cols; i++) { float u = ink * i / cols, x = (u - 0.5f) * 1.72f * half, v = 0.715f + 0.235f * j, y = top - len * v, bulge = 0.05f + 0.13f * sin(v * PI) + 0.10f * sin(v * 5 - t * 0.28f) * v; m.node(cx + sx * x + fx * bulge, y + sy * x, cz + sz * x + fz(bulge), (64.4f + 127.2f * u) / 256f, (128.4f + 39.2f * j) / 256f, blend(0xFFFF6A50, 0xFFA80E20, dry)); }
                    m.net(FX, false, cols + 1);
                    if (ink < 1) { float x = (ink - 0.5f) * 1.72f * half; lamp(m, cx + sx * x + fx * 0.2f, top - len * (0.83f + 0.06f * sin(t * 4)), cz + sz * x + fz(0.2f), 0.30f, 0xFFFF6A50, 0.9f); }
                }
            }
        }
        // wax: it drips from the foot of the scroll in a thick thread over to the foe and makes a pool
        float drip = smooth((t - 9) / 3.4f), dry = clamp((t - 14) / 2);
        if (drip > 0 && dry < 1) {
            for (int i = 0; i <= 10; i++) { float h = i / 10f, f = Math.max(h * drip, dry); at(0.10f * sin(h * 7 + t * 0.6f), 2.45f + 1.4f * f - 3.7f * f * f, mix(cz + 0.4f, fz, f), 0.09f + 0.13f * h + 0.05f * sin(h * 11 - t * 1.2f), blend(BLOOD, 0xFFE8303A, h)); } pour(m, 0.8f, -t * 0.05f);
        }
        float pool = smooth((t - 11) / 4) * (1 - smooth((t - 17.5f) / 2));
        if (pool > 0.01f) { look(t * 0.05f, 0, 0); squeeze(m, CrimsonAModels.DROP, 0, 0.12f, fz, 2.5f * pool, 0.45f * pool, 0.35f, 0xFFFF5040, 0); }
        // the stamp: comes together high up, draws back, falls, stays a breath and lifts off
        float fall = clamp((t - 14) / 2), up = smooth((t - 19.5f) / 6), born = over((t - 4) / 5), gone = clamp((t - 23.5f) / 6);
        if (t > 4 && gone < 1) {
            float y = mix(3.5f + 0.7f * smooth((t - 10) / 4), 0.24f, fall * fall * fall) + 4.4f * up; look(PI * 0.80f + 0.12f * sin(t * 0.2f), 0, 0); roll(0.10f * span(t, 8, 11, 13.5f, 14.6f)); float s = 0.92f * born, squash = t >= 16 && t < 20 ? 0.07f * sin((t - 16) * 2.4f) * (1 - (t - 16) / 4) : 0;
            squeeze(m, CrimsonAModels.STAMP, 0, y, fz, s * (1 + squash), s * (1 - squash), 0.8f * (1 - clamp((t - 4) / 5)) + 0.25f * span(t, 15.5f, 16, 17, 20), 0xFFFFD88A, gone);
            if (fall > 0 && t < 16.5f) for (int j = 0; j < 4; j++) { float g = PI / 4 + j * PI / 2; for (int i = 0; i <= 4; i++) { float h = i / 4f; at(cos(g) * 1.35f, y + 0.4f + 3.6f * h * fall, fz + sin(g) * 1.35f, 0.24f * (1 - h), alpha(RUBY, 0.8f * (1 - h))); } pour(m, 0.3f, j * 0.3f); }
        }
        // the wax under it
        float hit = (t - 15.8f) / 8.5f;
        if (hit > 0 && hit < 1) {
            float q = ease(hit * 3.2f), in = smooth((hit - 0.62f) / 0.36f), run = ease(hit * 1.5f);   // pressed out all round, low and uneven; at the end it is drawn in again under the stamp and becomes the seal
            for (int c = 0; c < 5 && in < 0.9f; c++) {                            // thick runs that go on over the ground
                float g = 0.5f + TAU * c / 5 + 0.7f * rnd(c, 71), far = (3.7f + 1.4f * rnd(c, 73)) * run * (1 - in);
                for (int i = 0; i <= 5; i++) { float h = i / 5f, d = mix(1.4f * (1 - in), far, h), b = g + 0.10f * sin(h * 4 + c); at(sin(b) * d, 0.16f, fz + cos(b) * d, (0.03f + 0.36f * (float) Math.sqrt(1 - h * h)) * q * (1 - in), blend(0xFFB01024, 0xFF6A0818, h)); } pour(m, 0.4f, c * 0.23f);
            }
            well(m, 0, 0.03f, fz, (1.5f + 1.7f * run) * (1 - 0.8f * in), 0.62f * q * (1 - 0.40f * smooth(hit * 1.6f)), 18, 1, 0.7f);
            drops(m, m.some(7, 4), 0, 0.4f, fz, 3.6f, 1.7f, hit * 1.15f, 0.26f, 21);
        }
        // the seal: it comes out from under the stamp, turns up and hangs above him; its light lies on him
        float s = t - 21.6f; if (s <= 0) return;
        float rise = over(s / 7), tilt = smooth((s - 1) / 6), end = clamp((t - 45) / 8.5f), beat = 0.5f + 0.5f * sin((t - 27) * 0.55f), y = mix(0.45f, 4.05f, rise) + 0.10f * sin(t * 0.25f) * tilt, big = 1.28f * (0.85f + 0.15f * rise);
        if (end >= 1) return;
        float yaw = toEye(m, 0, fz); look(yaw + 0.22f * sin(t * 0.16f), 0, 0); tip(-(1 - tilt) * PI / 2); keep();
        float on = tilt * (1 - end);
        if (on > 0.02f) {
            for (int j = 0; j < 3; j++) { float o = j - 1; for (int i = 0; i <= 6; i++) { float h = i / 6f; at(o * (0.35f + 0.55f * h) * cos(yaw), mix(y - 0.6f, 0.1f, h), fz - o * (0.35f + 0.55f * h) * sin(yaw), 0.30f + 0.50f * h, alpha(blend(0xFFFF5A50, RUBY, h), on * (0.40f - 0.26f * h) * (0.7f + 0.3f * beat))); } pour(m, 0.3f, j * 0.31f + t * 0.012f); }
            m.sprite(SOFT, true, 0, y, fz, 2.6f + 0.4f * beat, 0, alpha(0xFFFF4A40, 0.55f * on));
        }
        for (int j = 0; j < 2; j++) {                                            // two ribbon tails under the wax
            float o = j * 2 - 1, l = 2.0f * smooth((s - 2) / 5);
            for (int i = 0; i <= 8; i++) { float h = i / 8f, x = o * (0.42f + 0.30f * h) + 0.16f * h * sin(h * 5 - t * 0.35f + j * 2), d = -0.70f - l * h; at(KEEP[0] * x * big + KEEP[3] * d * big - KEEP[6] * 0.12f, y + KEEP[4] * d * big, fz + KEEP[2] * x * big + KEEP[5] * d * big - KEEP[8] * 0.12f, 0.27f * (1 - end), i == 8 ? 0xFFFFC0C0 : 0xFFFFA0A0); } band(m, KIT, false, 2, 2, 60, 60, 0, 1);
        }
        back(); put(m, CrimsonAModels.SEAL, 0, y, fz, big, -99, 99, Math.max(0.75f * (1 - clamp(s / 7)), 0.22f * beat * tilt), 0xFFFF7A50, end);
        if (tilt > 0.6f) pic(m, true, 0, 128, 64, 64, fx * 0.34f, y + fy * 0.34f, fz + fz(0.34f), 0.86f * big, 0.86f * big, 0, alpha(0xFFFF9A60, (0.45f + 0.45f * beat) * on));
    }
    private static float fz(float d) { return fz * d; }


    // ================================================================== Sanguine Stride: the hem of the cape runs out into a state carpet that unrolls before him; he glides over it between candelabra that shoot up as he passes
    private static float way(float t) { return 8.5f * smooth((t - 3) / 9); }              // how far he has come: what stands on the ground passes him by that much
    private static float pile(float z, float t, float front, float tail) {               // how high the carpet lies: it ripples, climbs into the roll and is pulled away in one long wave
        float a = 0.26f + 0.10f * sin(z * 1.9f - t * 0.8f) + 0.42f * sq(1 - (front - z) / 1.5f), pull = (t - 22) / 9, w = tail + 1.6f;
        if (pull > 0) a += 1.7f * (float) Math.exp(-(z - w) * (z - w) * 0.55f) * smooth(pull * 3) * (1 - smooth(pull * 1.4f - 0.4f));
        return a * smooth((z - tail) * 1.5f);
    }
    private static void stride(MagicMesh m, float t) {
        float here = way(t), run = clamp((t - 1.2f) / 7.4f), roll = 0.9f + 12.0f * (run * run * (1.7f - 0.7f * run)), front = Math.min(roll, 12.9f), tail = mix(-1.0f, 13.1f, sq((t - 22) / 9.5f)), left = 1 - 0.55f * run, big = 1.42f * left * over((t - 0.8f) / 2.4f), end = clamp((t - 9) / 5);
        // the hem of the cape becomes the carpet: thick red runs down behind him
        float melt = span(t, 0.2f, 2.5f, 8, 14);
        if (melt > 0.02f) for (int k = 0; k < 5; k++) { float x = (k - 2) * 0.17f; for (int i = 0; i <= 8; i++) { float h = i / 8f; at(x * (1 + 2.6f * h * h), Math.max(0.36f, mix(0.95f, 0.30f, h * h) + 0.06f * sin(h * 8 - t + k)), -0.30f - 1.0f * h - (2.2f * run) * h * h, (0.13f + 0.22f * h) * melt, alpha(blend(BLOOD, RUBY, 0.4f + 0.5f * sin(h * 4 + k)), melt)); } pour(m, 0.35f, k * 0.21f - t * 0.04f); }
        // the carpet, tile after tile, with its gold fringe down both sides
        if (front > tail + 0.05f) for (int tile = -1; tile < 5; tile++) {
            float a = Math.max(tail, tile * 3f), b = Math.min(front, tile * 3f + 3); if (b - a < 0.03f) continue;
            for (int i = 0; i <= 5; i++) { float z = mix(a, b, i / 5f), v = (z - tile * 3f) / 3f, y = pile(z, t, front, tail); int c = blend(WHITE, 0xFFB88080, clamp(0.5f - 0.5f * sin(z * 1.9f - t * 0.8f)) * 0.6f); for (int j = 0; j <= 2; j++) m.node((j - 1) * 1.5f, y + (j == 1 ? 0.07f : 0), z - here, (64.4f + 63.2f * j / 2f) / 256f, (0.4f + 63.2f * v) / 256f, c); }
            m.net(KIT, false, 3);
            for (int s = -1; s <= 1; s += 2) { for (int i = 0; i <= 5; i++) { float z = mix(a, b, i / 5f), v = (z - tile * 3f) / 3f, y = pile(z, t, front, tail); m.node(s * 1.5f, y + 0.03f, z - here, (48.4f + 63.2f * v) / 256f, 64.4f / 256f, WHITE); m.node(s * (1.58f + 0.05f * sin(z * 3 - t)), Math.max(0.02f, y - 0.34f), z - here, (48.4f + 63.2f * v) / 256f, 95.6f / 256f, 0xFFD8C8C0); } m.net(KIT, false, 2); }
        }
        // the roll goes before him like a wheel, thinner and thinner, and throws aside what stands there
        if (t > 0.8f && end < 1) {
            float r = 0.92f * big, y = r + 0.12f + 0.55f * span(t, 7.4f, 8.4f, 8.8f, 11); along(0, cos(roll / 0.95f), sin(roll / 0.95f), 0, sin(roll / 0.95f), -cos(roll / 0.95f)); if (sx > 0) { sx = -sx; sy = -sy; sz = -sz; }
            squeeze(m, CrimsonAModels.ROLL, 0, y, front - here + 0.3f * r, 1.04f, big, 0.6f * (1 - clamp((t - 0.8f) / 3)), 0xFFFF7A60, end);
            for (int s = -1; s <= 1; s += 2) for (int k = 0; k < 2; k++) { float on = span(t, 2, 4, 7, 11); for (int i = 0; i <= 7; i++) { float h = i / 7f, z = front - here - 0.2f - 2.8f * h; at(s * (1.5f + (0.5f + 0.5f * k) * h), Math.max(0.15f, y + (0.5f - k * 0.7f) * r + 0.9f * h * (1 - h)), z, (0.10f + 0.34f * sin(PI * Math.min(1, h * 0.85f + 0.15f))) * on, alpha(blend(RUBY, BLOOD, h), on * (1 - 0.6f * h))); } pour(m, 0.45f, t * 0.07f + k * 0.4f); }
        }
        // the blow
        float hit = (t - 7.6f) / 10;
        if (hit > 0 && hit < 1) {
            // the liquid hem of the carpet breaks over the roll like a sea wave: up its back, a thin crest that curls over a hollow, and down
            float bz = 12.4f - here + 1.6f * ease(hit * 1.3f), up = ease(hit * 4.5f), curl = smooth((hit - 0.02f) / 0.24f), down = smooth((hit - 0.30f) / 0.55f), on = 1 - sq((hit - 0.5f) / 0.5f), high = 3.3f * up * (1 - 0.86f * down), out = 0.72f + 1.1f * down, side = m.eye(0) > 0 ? 1 : -1;
            for (int r = 0; r < 15; r++) { float w = r < 4 ? 0 : r < 8 ? (r - 3) / 4f : clamp((12 - r) / 4f); CURL[r * 2] = mix(BREAKER[r * 2], 0.05f, w * (1 - curl)); CURL[r * 2 + 1] = Math.max(0, mix(BREAKER[r * 2 + 1], 0.96f, w * (1 - curl)) - 0.28f * w * down); }
            for (int i = 0; i <= 6; i++) { float u = (i / 3f - 1) * side; DX[n] = 0; DY[n] = 0; DZ[n] = 1; at(u * (2.3f + 0.4f * down), 0.03f, bz - 0.35f * u * u, high * (1 - 0.14f * u * u) * (1 + 0.05f * sin(u * 4 + t * 0.5f)), 0); }
            wall(m, CURL, out, on, 8, WINE, 0xFFA00C20, 0xFFF0404A);
            if (on > 0.4f) for (int e = -1; e <= 1; e += 2) {                    // its two ends: the body of the wave, streaked along the way it flows
                float x = e * side * (2.3f + 0.4f * down), h = high * 0.86f * (1 + 0.05f * sin(e * side * 4 + t * 0.5f)), wide = out * (0.35f + 0.65f * h);
                for (int r = 0; r < 8; r++) for (int k = 0; k < 4; k++) { int b = r == 7 ? 7 : 14 - r; float f = k / 3f, o = mix(CURL[r * 2], CURL[b * 2], f), y = mix(CURL[r * 2 + 1], CURL[b * 2 + 1], f); m.node(x, 0.03f + y * h, bz - 0.35f + o * wide, (128.4f + 63.2f * f) / 256f, (232 - 60 * r / 7f) / 256f, alpha(k == 0 ? blend(0xFFB01024, 0xFFFF7A68, clamp((r - 1) / 3f)) : blend(k == 1 ? 0xFFD0203A : k == 2 ? 0xFF98081C : 0xFF5A0614, WINE, 0.6f * clamp(1 - r / 3f)), on)); }
                m.net(FX, false, 4);
            }
            drops(m, m.some(3, 2), 0, 0.72f * high, bz + 1.2f, 2.8f, 1.1f, hit * 1.3f - 0.20f, 0.24f, 5);
        }
        // candelabra at both sides: up as he passes, lit, blown out one pair after the other
        for (int k = 0; k < 4; k++) {
            float wz = 1.3f + 2.5f * k, z = wz - here, came = 3.2f + 2.0f * k, a = t - came, out = 17.5f + 1.6f * k, gone = clamp((t - out - 2.5f) / 5); if (a <= 0 || gone >= 1) continue;
            float up = over(a / 3.2f), lit = smooth((a - 1.4f) / 1.5f) * (1 - smooth((t - out) / 1.2f));
            for (int s = -1; s <= 1; s += 2) {
                if (k == 3 && s > 0) continue;
                float x = s * 2.15f, y = -3.3f * (1 - Math.min(1, up)) + 0.12f * (up - 1) * 8, big2 = 1.18f; look(s * 1.05f + 0.5f, 0, 0); roll(s * 0.10f * (1 - clamp(a / 7)) * sin(a * 1.8f));
                put(m, k == 1 || k == 2 ? CrimsonAModels.CANDEL : CrimsonAModels.CANDELFAR, x, y, z, big2, y < 0 ? -y / big2 : -99, 99, 0.6f * (1 - clamp(a / 4)), 0xFFFFD890, gone);
                if (lit > 0.03f) for (int c = -1; c <= 1; c++) {
                    float cx = x + sx * c * 0.60f * big2, cy = y + (c == 0 ? 3.02f : 2.68f) * big2, cz = z + sz * c * 0.60f * big2, bend = 0.5f * clamp(1 - Math.abs(z + 0.4f) / 1.8f); keep(); along(0.05f * sin(t * 1.3f + c + k), 1, -bend + 0.08f * sin(t * 1.7f + c * 2 + k), 1, 0, 0);
                    put(m, CrimsonAModels.FLAME, cx, cy, cz, 0.85f * lit); if (c == 0) lamp(m, cx, cy + 0.10f, cz, 0.42f + 0.03f * sin(t * 2.1f + k), 0xFFFF9A28, 0.6f * lit); back();
                }
                float smoke = t - out; if (smoke > 0 && smoke < 7) { float h = smoke / 7; for (int i = 0; i <= 5; i++) { float q = i / 5f; at(x + 0.16f * sin(q * 5 - t * 0.5f) * q, y + 3.1f * big2 + 1.2f * q * ease(h), z + 0.1f * cos(q * 4), 0.05f + 0.10f * q, alpha(0xFF9A6A70, 0.6f * (1 - h) * (1 - 0.6f * q))); } pour(m, 0.3f, k * 0.2f); }
            }
        }
    }


    // ================================================================== Sword Stair: a palace stair pushed out of the ground, seven different blades up each side for a banister, and the great sword at its top that falls over the edge; at the end the blades fold together like a fan
    private static final Props.Model[] POST = {CrimsonAModels.STAIR0, CrimsonAModels.STAIR1, CrimsonAModels.STAIR2, CrimsonAModels.STAIR3, CrimsonAModels.STAIR4, CrimsonAModels.STAIR5, CrimsonAModels.STAIR6};
    private static final float[] TALL = {1.55f, 2.05f, 2.55f, 3.10f, 3.65f, 4.25f, 4.9f}, TX = new float[14], TY = new float[14], TZ = new float[14];
    private static void stair(MagicMesh m, float t) {
        float fold = smooth((t - 32) / 6), shut = smooth((t - 38) / 5), sink = sq((t - 40) / 8), thud = t >= 24 ? 0.12f * sin((t - 24) * 2.2f) * (1 - clamp((t - 24) / 6)) : 0;
        // the knock: it runs through the ground towards the foe, clods jump where the next step will come
        float knock = (t - 2.6f) / 6;
        if (knock > 0 && knock < 1) well(m, 0, 0.02f, 0.75f, 0.5f + 1.5f * ease(knock), 0.45f * ease(knock * 4) * (1 - knock), 8, 1 - sq(knock), 0);
        int posts = 0;
        for (int k = 0; k < 7; k++) {
            float a = t - (3.6f + 2.0f * k); if (a <= 0) break;
            float z = 1.25f + 0.98f * k, up = over(a / 3.6f), h = 0.45f + 0.55f * k, l0 = 2.0f + 0.13f * k, s = l0 / TALL[k], low = 1 - Math.min(1, up), drop = clamp((t - 31.5f - (6 - k) * 0.45f) / 3.5f), hot = 0.75f * (1 - clamp(a / 5)) + 0.35f * span(t, 23.8f, 24.2f + k * 0.2f, 25 + k * 0.2f, 28);
            float ty = h * up - (h + 0.5f) * drop * drop + thud * k / 6f;
            if (ty > -0.1f) {                                                     // the step: stone front and cheeks, a tread with a velvet runner
                look(0, 0, 0); put(m, CrimsonAModels.TREAD, 0, ty, z, 1, -99, 99, 0.5f * hot, 0xFFFF7050, 0);
                float b = ty - 0.14f;
                if (b > 0.03f) {
                    for (int s2 = -1; s2 <= 1; s2 += 2) { int c = s2 < 0 ? 0xFFFFFFFF : 0xFFB8B0B8; for (int i = 0; i < 2; i++) for (int j = 0; j < 2; j++) m.node(s2 * 0.96f, j == 0 ? b : 0, z + (i * 2 - 1) * 0.5f, (160.4f + 31.2f * i) / 256f, (224.4f + 31.2f * j * Math.min(1, b / 1.6f)) / 256f, blend(c, 0xFF6A5058, j * 0.6f)); m.net(KIT, false, 2); }
                    for (int f = 0; f < 2; f++) { if (f == 1 && k < 6) continue; for (int i = 0; i < 2; i++) for (int j = 0; j < 2; j++) m.node((i * 2 - 1) * 0.96f, j == 0 ? b : Math.max(0, f == 0 ? b - 0.7f : 0), z + (f * 2 - 1) * 0.5f, (160.4f + 31.2f * i) / 256f, (224.4f + 31.2f * j) / 256f, j == 0 ? WHITE : 0xFFA08890); m.net(KIT, false, 2); }
                }
            }
            for (int s2 = -1; s2 <= 1; s2 += 2) {                                // the blades: up with a jerk, later gathered to a fan that shuts and sinks
                float y = mix(h * up - 0.9f * l0 * low + thud * k / 6f, 0.1f, fold) - 6.2f * sink, lean = (k - 3) * 0.29f * fold * (1 - shut) + 0.05f * sin(a * 2.4f) * (1 - clamp(a / 6)), pz = mix(z, 4.2f + (k - 3) * 0.10f, fold), px = s2 * mix(1.0f, 0.35f + 0.10f * k, fold);
                along(0, cos(lean), sin(lean), 0, -sin(lean), cos(lean)); float l = s * mix(1, 1.7f, fold);
                put(m, POST[k], px, y, pz, l, y < 0 ? (0.02f - y) / l : -99, 99, hot, 0xFFFF8060, 0);
                int i = k * 2 + (s2 + 1) / 2; TX[i] = px; TY[i] = y + TALL[k] * l * cos(lean); TZ[i] = pz + TALL[k] * l * sin(lean);
            }
            posts = up > 0.6f ? k + 1 : posts;
            if (a < 5) {
                float q = a / 5; int bits = m.some(4, 2);
                for (int i = 0; i < bits; i++) { float g = TAU * rnd(i + 5 * k, 3), v = 0.6f + 1.2f * rnd(i + 5 * k, 5), x = (i % 2 * 2 - 1) * (1.1f + v * q); look(g + t * 0.2f, t * 0.3f + g, g); put(m, i % 2 == 0 ? CrimsonAModels.CLOD0 : CrimsonAModels.CLOD1, x, 0.1f + 5.5f * v * q * (1 - q), z + sin(g) * v * q, 0.42f * (1 - q * q)); }
                for (int i = 0; i < 3; i++) puff(m, (i - 1) * 1.3f, 0.35f + 0.5f * q, z, 0.55f + 0.7f * q, k + i * 2, alpha(DUST, 0.5f * (1 - q)));
            }
        }
        // red cord from point to point
        float slack = 1 - smooth((t - 31) / 3);
        if (slack > 0) for (int k = 0; k + 1 < posts; k++) for (int s = 0; s < 2; s++) { int a = k * 2 + s, b = a + 2; for (int i = 0; i <= 4; i++) { float h = i / 4f; at(mix(TX[a], TX[b], h), mix(TY[a], TY[b], h) - 0.28f - 0.95f * h * (1 - h) - 0.04f * sin(t * 0.5f + k), mix(TZ[a], TZ[b], h), 0.075f * slack, WHITE); } band(m, KIT, false, 192, 208, 64, 16, 0, 1); }
        // the great sword on the last step: it rises point up, leans back once and falls over the edge
        float g = t - 15.5f; if (g <= 0) return;
        float s = 0.78f, l = 7.02f * s, rise = over(g / 3.6f), fall = clamp((t - 20.8f) / 3.2f), ang = -0.16f * smooth((t - 19) / 2) + (2.32f + 0.16f) * fall * fall * fall, py = 3.75f - (l + 0.3f) * (1 - Math.min(1, rise)) - 6.5f * sq((t - 36) / 8), pz = 7.35f + 0.25f * fall, dy = cos(ang), dz = sin(ang), gone = clamp((t - 34) / 7);
        if (t > 24) ang = 2.32f - 0.10f * sin((t - 24) * 1.8f) * (1 - clamp((t - 24) / 5)); dy = cos(ang); dz = sin(ang);
        if (gone < 1) { along(0, -dy, -dz, 0, -dz, dy); put(m, CrimsonAModels.GREAT, 0, py + dy * l, pz + dz * l, s, -99, 99, 0.8f * (1 - clamp(g / 4)) + 0.5f * span(t, 21.5f, 24, 24.5f, 30), 0xFFFF7A50, gone); }
        // the red sheet it draws through the air
        float cut = t - 21.4f;
        if (cut > 0 && cut < 9) {
            float on = 1 - clamp((cut - 2.4f) / 1.5f), back = Math.max(-0.1f, ang - 1.9f * smooth(cut / 2.4f)); int n = 9;
            for (int j = 0; j < 3; j++) for (int i = 0; i <= n; i++) { float h = i / (float) n, q = mix(ang, back, h), r = l * 1.05f * mix(mix(0.42f, 0.96f, h), 1, j / 2f); m.node(0, Math.max(0.05f, py + cos(q) * r), pz + sin(q) * r, (161 + 31f * j / 2f) / 256f, (124 - 34f * h) / 256f, alpha(blend(0xFFFF5040, 0xFFB00C22, h), on * (1 - 0.35f * h))); }
            m.net(FX, false, n + 1);
        }
        // the blow: the blade splits the ground along its whole length, ruby light stands in the slit
        slit(m, t);
        float hit = (t - 23.7f) / 9;
        if (hit > 0 && hit < 1) {
            float on = 1 - sq(hit), v = ease(hit * 1.8f); int bits = m.some(5, 3);
            // the palace floor itself breaks: heavy slabs are prised up left and right of the blade and topple outwards
            for (int i = 0; i < 6; i++) { float sd = i % 2 * 2 - 1, q0 = (i / 2) / 2f, lift2 = ease(hit * 2.6f), fallen = sq((hit - 0.35f) / 0.65f), z = 8.9f + 1.55f * (i / 2); look(PI / 2 * sd, 0.55f + 0.75f * lift2 - 0.2f * rnd(i, 3), 0.25f * (rnd(i, 5) - 0.5f)); put(m, CrimsonAModels.TREAD, sd * (0.95f + 1.0f * lift2), -0.3f + (0.75f + 0.25f * sin(PI * q0) + 0.3f * rnd(i, 7)) * lift2 - 2.6f * fallen, z + 0.3f * (rnd(i, 9) - 0.5f), 0.82f, -99, 99, 0.7f * (1 - clamp(hit * 2.5f)), 0xFFFF6A50, 0); }
            for (int i = 0; i < bits; i++) { float b = TAU * rnd(i, 11), r = (0.8f + 2.4f * rnd(i, 13)) * v; look(b + t * 0.3f, t * 0.35f + b, b); put(m, i % 2 == 0 ? CrimsonAModels.CLOD1 : CrimsonAModels.CLOD0, cos(b) * r, Math.max(0.1f, (3.2f + 3 * rnd(i, 17)) * hit * (1 - hit) * 2.2f), 10.6f + sin(b) * r, (0.40f + 0.35f * rnd(i, 19)) * (1 - hit * hit)); }
            for (int i = 0; i < 6; i++) { float b = TAU * i / 6; puff(m, cos(b) * 2.2f * v, 0.7f + 0.8f * hit, 10.6f + sin(b) * 2.0f * v, 0.9f + 1.1f * hit, i, alpha(DUST, 0.6f * on)); }
        }
    }
    /** The cut in the ground from z 8.3 to 13.4: two low lips of molten stone, between them a standing sheet of light that breathes and sinks back. */
    private static void slit(MagicMesh m, float t) {
        float a = t - 23.6f; if (a <= 0 || a >= 15) return;
        float open = ease(a / 2.2f), on = 1 - smooth((a - 7) / 8), high = 6.2f * over(a / 3) * (1 - 0.75f * smooth((a - 4.5f) / 7));
        for (int s = -1; s <= 1; s += 2) { for (int i = 0; i <= 6; i++) { float q = i / 6f, w = sin(PI * q); DX[n] = s; DY[n] = 0; DZ[n] = 0; at(s * (0.06f + 0.34f * w * open), 0.02f, 8.3f + 5.1f * q, 0.10f + 0.42f * w * open, 0); } wall(m, LIP, 0.6f, on, 99, WINE, 0xFFB01024, 0xFFFF6A50); }
        for (int i = 0; i <= 6; i++) { float q = i / 6f, w = sin(PI * q); for (int k = 0; k < 3; k++) m.node((k - 1) * (0.05f + 0.42f * w * open), 0.05f, 8.2f + 5.3f * q, 192 / 256f, 110 / 256f, alpha(k == 1 ? 0xFFFFB878 : 0xFFB00C20, on)); } m.net(FX, false, 3);      // the gash itself, hot in its middle
        for (int i = 0; i < 6; i++) {                                            // blades of light stand upright in it: hard edges below, gone in the air above
            float q = (i + 0.5f) / 6, own = rnd(i, 61), late = clamp((a - 0.9f * Math.abs(q - 0.45f)) / 1.6f), tall = high * (0.50f + 0.50f * sin(PI * q)) * (0.75f + 0.65f * own) * ease(late) * (1 + 0.06f * sin(t * 0.7f + i * 2.1f)), half = (0.11f + 0.13f * rnd(i, 63)) * open * on, z = 8.5f + 4.7f * q, x = 0.10f * (i % 2 * 2 - 1);
            m.facing(x, tall * 0.5f, z, O);
            for (int j = 0; j < 4; j++) { float h = j / 3f, w = half * (j == 0 ? 1 : j == 1 ? 0.94f : j == 2 ? 0.80f : 0.50f); for (int k = -1; k <= 1; k++) m.node(x + O[3] * w * k, 0.05f + tall * h, z + O[5] * w * k, (160.4f + 63.2f * (k == 0 ? 0.5f : 0.38f)) / 256f, (124 - 30 * h) / 256f, alpha(k == 0 ? blend(0xFFFF9A60, 0xFFFF4038, h * 1.5f) : blend(0xFFD01830, 0xFFA00A1E, h), Math.min(1, on * 1.6f) * (1 - smooth(h * 1.3f - 0.3f)))); }
            m.net(FX, false, 3);
        }
    }


    // ================================================================== Crimson Sky Cleave: he leaps, the cape opens like a theatre curtain, the sky round him turns to red glass; one sweep cuts it and its lower half comes down on the ring in eight curved panes
    private static float rise(float t) { return t < 3.4f ? 0 : t < 9 ? 3.1f * (1 - (float) Math.pow(1 - (t - 3.4f) / 5.6f, 3)) : t < 18.6f ? mix(3.1f, 3.6f, smooth((t - 9) / 4)) - 0.7f * smooth((t - 15.4f) / 3.2f) : t < 20 ? 2.9f * (1 - sq((t - 18.6f) / 1.4f)) : 0; }
    private static void sky(MagicMesh m, float t) {
        float up = rise(t);
        // what lifts him: the ground's red is pulled up under his feet like glass on a blowpipe, and snaps back
        float leap = clamp((t - 2.6f) / 9);
        if (leap > 0 && leap < 1) {
            float far = (float) Math.atan2(-m.eye(0), -m.eye(2)), on = 1 - sq((leap - 0.5f) * 2), top = Math.max(0.1f, up * (1 - 0.75f * smooth((leap - 0.45f) / 0.5f)));
            for (int s = -1; s <= 1; s += 2) { for (int i = 0; i <= 7; i++) { float g = far + s * PI * i / 7; for (int j = 0; j <= 5; j++) { float h = j / 5f, q = 0.16f + (1.75f * smooth(leap * 4)) * (1 - h) * (1 - h) * (1 - h); m.node(sin(g) * q, 0.03f + top * h, cos(g) * q, (128.4f + 63.2f * (1 - Math.abs(i / 4f % 2 - 1))) / 256f, (229 - 58f * h) / 256f, alpha(blend(WINE, 0xFFE0283A, h * 1.3f), on)); } } m.net(FX, false, 6); }
        }
        // the cape as two halves of a curtain, drawn aside from his shoulders
        float drape = over((t - 4.5f) / 5) * (1 - smooth((t - 18.4f) / 1.8f));
        if (drape > 0.02f) for (int s = -1; s <= 1; s += 2) {
            for (int j = 0; j <= 6; j++) for (int i = 0; i <= 9; i++) {
                float u = i / 9f, v = j / 6f, fold = sin(u * 26 + v * 1.5f - t * 0.55f) * 0.16f * (0.3f + v), out = u * (2.1f + 0.9f * v) * drape, hang = 2.9f * v * (0.55f + 0.45f * drape) * (1.05f - 0.42f * u * u);
                m.node(s * (0.18f + out * 0.80f), up + 1.62f + 0.75f * sin(u * 1.9f) * drape * (1 - 0.6f * v) - hang + 0.35f * u * u * sin(t * 0.7f + v * 3), -0.20f - out * 0.62f + fold - 0.35f * v * clamp(up * 0.4f), (0.4f + 63.2f * u) / 256f, (0.4f + 63.2f * v) / 256f, blend(0xFFFFFFFF, 0xFF6A2028, clamp(0.5f - 2.6f * fold / (0.3f + v))));
            }
            m.net(KIT, false, 10);
            for (int i = 0; i <= 9; i++) { float u = i / 9f, fold = sin(u * 26 + 1.5f - t * 0.55f) * 0.208f, out = u * 3.0f * drape, y = up + 1.62f + 0.30f * sin(u * 1.9f) * drape - 2.9f * (0.55f + 0.45f * drape) * (1.05f - 0.42f * u * u) + 0.35f * u * u * sin(t * 0.7f + 3); for (int j = 0; j < 2; j++) m.node(s * (0.18f + out * 0.80f), y + 0.03f - 0.30f * j, -0.20f - out * 0.62f + fold - 0.35f * clamp(up * 0.4f), (48.4f + 63.2f * (u * 2 % 1.0001f)) / 256f, (64.4f + 31.2f * j) / 256f, WHITE); if (i % 5 == 4 && i < 9) { } }
            m.net(KIT, false, 2);
        }
        // the longer blade of red he sweeps with
        float edge = span(t, 11, 14, 20, 24);
        if (edge > 0.02f) { grip(SKY, t); float l = 1.3f + 2.4f * edge * (1 - smooth((t - 19) / 2)); for (int k = 0; k <= 8; k++) { float f = k / 8f; at(O[0] + O[3] * l * f, O[1] + O[4] * l * f, O[2] + O[5] * l * f, 0.24f * lick(f * 0.9f + 0.05f) * edge, blend(0xFFFF7A60, RUBY, f)); } pour(m, 0.4f, -t * 0.03f); }
        // the red sky: one bowl of thin ruby glass blown up round him, from the ring to the top, the gold sun low in its far side
        float yaw = toEye(m, 0, 0), cut = (t - 15.2f) / 3.2f, grown = mix(-1.9f, 5.4f, smooth((t - 6.2f) / 6.4f)), sun = smooth((t - 9) / 4) * (1 - smooth((t - 19) / 2.5f)), scale = 0.96f + 0.12f * smooth((t - 6.2f) / 7), flash = 0.55f * span(t, 18.2f, 18.6f, 19, 22), last = clamp((t - 34) / 11);
        if (sun > 0.02f) { float x = -sin(yaw) * 3.7f, z = -cos(yaw) * 3.7f, y = mix(1.4f, 2.3f, smooth((t - 9) / 8)); m.sprite(SOFT, false, x, y, z, 3.6f * sun, 0, alpha(0xFFFF7A20, 0.9f * sun)); m.sprite(SOFT, false, x * 0.98f, y, z * 0.98f, 2.0f * sun, 0, alpha(0xFFFFC23C, sun)); m.sprite(SOFT, false, x * 0.97f, y, z * 0.97f, 1.35f * sun, 0, alpha(0xFFFFE9A0, sun)); }
        if (t > 6.2f) for (int pass = 0; pass < 2; pass++) for (int k = 0; k < 5; k++) {              // the far shards first
            float mid = SKYMID[k], near = cos(mid - yaw); if (near > 0 != (pass == 1)) continue;
            float after = t - 20, drop = clamp((t - 18.6f) / 1.4f), foot = 4.27f * scale, y = 0.75f * (float) Math.pow(clamp((t - 18.3f) / 0.5f) * (1 - drop), 1), lean = after < -1.4f ? 0 : (0.10f * drop + (0.78f + 0.20f * rnd(k, 5)) * ease(after / 4.5f)) + 0.10f * sin(after * 0.9f + k) * (after > 0 ? 1 - clamp(after / 11) : 0), out = 0.9f * ease(after / 5), gone = clamp((last - 0.25f * rnd(k, 7)) / 0.75f); if (gone >= 1) continue;
            look(mid, 0, 0); float bx = fx * (foot + out), bz = fz * (foot + out); tip(lean); roll(0.22f * (rnd(k, 9) - 0.5f) * ease(after / 5));            // it falls outward over its foot, and its foot lies 1.7 under and 4.27 before the middle of the ball
            glass(m, SHARD[k], bx + ux * 1.7f * scale - fx * foot, y + 0.02f + uy * 1.7f * scale - fy * foot, bz + uz * 1.7f * scale - fz * foot, scale, 4.6f, grown, t < 19 ? 0.50f : 0.10f, Math.max(flash, 0.45f * span(t, 19.7f, 20, 20.8f, 26)), gone);
        }
        // the cap stays a breath, slides down the line of the cut and goes up in the evening
        float off = clamp((t - 20.5f) / 8);
        if (t > 9 && off < 1) { look(0, 0, 0); float gap = 0.16f * smooth((t - 18.2f) / 0.8f) + 1.5f * off * off; tip(0.05f * gap); glass(m, CrimsonAModels.SKYCAP, 0.25f * gap, 1.7f * scale + gap, 0.45f * gap, scale, 4.6f, grown, 0.42f, flash * 0.8f, off); }
        // the cut runs round the bowl once: one clean molten line
        if (cut > 0 && cut < 1.6f) { float on = 1 - clamp((cut - 1) / 0.6f), g1 = -2.4f + TAU * Math.min(1, cut), g0 = Math.max(-2.4f, g1 - 5.2f), l = 0; for (int i = 0; i <= 26; i++) { float h = i / 26f, g = mix(g0, g1, h); l = 2.05f + 0.38f * sin(g + 0.5f); float q = (float) Math.sqrt(4.6f * 4.6f - l * l) * scale + 0.04f; at(sin(g) * q, (1.7f + l) * scale, cos(g) * q, 0.24f * lick(1 - h * 0.93f) * on, blend(RUBY, 0xFFFFB070, h)); } pour(m, 0.8f, 0); }
        // the shards strike the ring: only glass and dust
        float hit = (t - 19.8f) / 10;
        if (hit > 0 && hit < 1) {
            float on = 1 - sq(hit), v = ease(hit * 1.9f); int bits = m.some(16, 8);
            for (int i = 0; i < bits; i++) { float g = TAU * rnd(i, 11), q = 4.2f + (0.3f + 2.2f * rnd(i, 13)) * v; look(g + t * 0.3f, t * 0.4f + g, g); put(m, i % 2 == 0 ? CrimsonAModels.CHIP0 : CrimsonAModels.CHIP1, sin(g) * q, Math.max(0.1f, 0.3f + (3 + 3 * rnd(i, 17)) * hit * (1 - hit) * 2), cos(g) * q, (0.5f + 0.6f * rnd(i, 19)) * (1 - hit * hit)); }
            for (int i = 0; i < 12; i++) { float g = TAU * i / 12 + 0.2f; puff(m, sin(g) * (4.3f + 1.6f * v), 0.5f + 0.6f * hit, cos(g) * (4.3f + 1.6f * v), 0.8f + 1.0f * hit, i, alpha(DUST, 0.6f * on)); }
        }
    }
    private static final Props.Model[] SHARD = {CrimsonAModels.SHARD0, CrimsonAModels.SHARD1, CrimsonAModels.SHARD2, CrimsonAModels.SHARD3, CrimsonAModels.SHARD4};
    private static final float[] SKYMID = {-2.009f, -0.797f, 0.356f, 1.675f, 3.037f};
    private static final float[] SKY = {-0.35f, 0.86f, 0.19f, -0.01f, 0.15f, 0.99f, -0.36f, 0.78f, 0.11f, -0.57f, 0.25f, 0.78f, -0.39f, 0.64f, -0.06f, -0.94f, 0.17f, -0.31f, -0.41f, 0.58f, -0.19f, -0.30f, -0.07f, -0.95f, -0.54f, 1.55f, 0.02f, -0.59f, 0.10f, -0.80f, -0.68f, 2.89f, 0.22f, -0.88f, 0.30f, -0.37f, -0.75f, 3.74f, 0.26f, -0.92f, 0.38f, -0.04f, -0.78f, 4.17f, 0.26f, -0.90f, 0.41f, 0.13f, -0.79f, 4.33f, 0.25f, -0.89f, 0.41f, 0.20f, -0.79f, 4.35f, 0.25f, -0.89f, 0.41f, 0.21f, -0.75f, 4.56f, 0.33f, -0.86f, 0.50f, 0.13f, -0.70f, 4.82f, 0.37f, -0.82f, 0.57f, 0.05f, -0.65f, 5.09f, 0.33f, -0.77f, 0.64f, -0.02f, -0.59f, 5.35f, 0.22f, -0.70f, 0.70f, -0.10f, -0.60f, 5.37f, 0.19f, -0.84f, 0.50f, -0.22f, -0.62f, 5.41f, 0.14f, -0.92f, 0.15f, -0.36f, -0.47f, 5.40f, 0.22f, -0.96f, 0.15f, 0.24f, -0.20f, 5.26f, 0.32f, -0.25f, 0.10f, 0.96f, 0.04f, 5.01f, 0.31f, 0.72f, -0.05f, 0.70f, -0.23f, 4.64f, 0.11f, 0.03f, 0.87f, -0.49f, -0.12f, 0.73f, 0.47f, 0.10f, -0.42f, 0.90f, -0.12f, 0.73f, 0.47f, 0.10f, -0.42f, 0.90f, -0.12f, 0.73f, 0.47f, 0.10f, -0.42f, 0.90f, -0.12f, 0.73f, 0.47f, 0.10f, -0.42f, 0.90f, -0.12f, 0.73f, 0.47f, 0.10f, -0.42f, 0.90f, -0.12f, 0.73f, 0.47f, 0.10f, -0.42f, 0.90f, -0.12f, 0.73f, 0.47f, 0.10f, -0.42f, 0.90f};

    // ================================================================== Throne Rift: a velvet wall sewn shut with gold thread is torn open stitch by stitch; behind it his armoury in candle light, and what stands on its racks tumbles out onto the spot
    private static final Props.Model[] ARMS = {CrimsonAModels.HALBERD, CrimsonAModels.MACE, CrimsonAModels.SCYTHE, CrimsonAModels.MORNING, CrimsonAModels.CLAYMORE};
    private static final float[] FALLS = {20.2f, 21.2f, 22f, 22.9f, 23.8f}, RACK = {-1.9f, -0.95f, 0.05f, 0.95f, 1.9f}, SPOT = {-1.9f, 0.9f, 1.5f, 1.7f, 0.1f, -0.5f, 2.2f, -0.9f, -0.9f, -2.0f}, LEANS = {0.42f, -0.34f, 0.30f, 0.46f, -0.40f}, TURN = {0.4f, 2.0f, -0.9f, 3.3f, 1.2f};
    private static void rift(MagicMesh m, float t) {
        final float cz = 8, base = 3.0f, k = 0.92f; float yaw = toEye(m, 0, cz), show = over(t / 4), end = clamp((t - 36) / 8);
        if (end < 1) {
            float torn = 0, open = smooth((t - 14.6f) / 2.2f) * (1 - smooth((t - 27) / 5)), sway = 0.03f * sin(t * 0.3f), top = base + 5.4f * k; look(yaw + sway, 0, 0); keep();
            float wall = Math.min(1, show), rail = top + 0.05f + 0.3f * (show - 1);
            put(m, CrimsonAModels.RAIL, 0, rail, cz, k, -99, 99, 0.7f * (1 - clamp(t / 5)), 0xFFFFE0A0, end);
            // the stitches: each jumps out with a flash, later they sew themselves in again
            for (int i = 0; i < 8; i++) {
                float at = 3.6f + 1.25f * i, y = top - 0.45f - 0.60f * i, loose = t - at, sewn = clamp((t - 31.5f - 0.45f * (7 - i)) / 1.5f); if (loose > 0) torn += clamp(loose);
                boolean again = t > 31; if (again && sewn <= 0 || !again && loose > 5) continue;
                float h = again ? 0 : clamp(loose / 5), px = again ? 0 : (i % 2 * 2 - 1) * 1.4f * h, o = 0.42f + 1.6f * h * (again ? 0 : 1); look(yaw, 0, 0); if (h > 0) { roll(h * 7); tip(h * 5); }
                put(m, CrimsonAModels.STITCH, KEEP[0] * px + KEEP[6] * o, y + 1.0f * h - 3.2f * h * h, cz + KEEP[2] * px + KEEP[8] * o, 1.7f * (again ? 0.4f + 0.6f * sewn : Math.min(1, show)), -99, 99, again ? 1 - sewn : span(loose, -0.6f, 0, 1, 5), 0xFFFFF0B0, again ? end : sq(h));
            }
            back();
            // the two halves: the slit gapes from the top, stitch after stitch, then they are torn aside
            float slit = Math.max(0.10f * torn / 8 * (1 - smooth((t - 29) / 3)), 0), w = 1 - slit - (0.68f - slit) * open, billow = 1 + 0.10f * sin(t * 0.8f) * open; back();
            for (int s = -1; s <= 1; s += 2) {
                float shift = s * 3.6f * k * (1 - w); Props.thing(m, KIT, s < 0 ? CrimsonAModels.CURTAIN : CrimsonAModels.CURTAINR, KEEP[0] * shift + KEEP[6] * 0.25f, rail - 5.4f * k * wall, cz + KEEP[2] * shift + KEEP[8] * 0.25f, 0, k * wall, 0, KEEP[0] * k * w * billow, 0, KEEP[2] * k * w * billow, 1, -99, 99, 1, 0.12f * open, 0xFFFFA050, end);
            }
            // the room behind, warm with candles
            if (slit > 0.01f || open > 0) {
                float room = clamp((slit * 10 + open * 2)); look(yaw, 0, 0); float wide = Math.min(1, 0.05f + 1.25f * (1 - w)); Props.thing(m, KIT, CrimsonAModels.ROOM, 0, base + 0.30f, cz, 0, 1.10f, 0, sx * k * wide, 0, sz * k * wide, 1, -99, 99, 1, 0.10f, 0xFFFFA050, end);
                for (int c = 0; c < 4; c++) { float x = (c < 2 ? -1 : 1) * (c % 2 == 0 ? 2.55f : 0.6f) * k * wide; lamp(m, KEEP[0] * x - KEEP[6] * 0.3f, base + 1.15f, cz + KEEP[2] * x - KEEP[8] * 0.3f, 0.34f + 0.03f * sin(t * 2 + c), 0xFFFF9A30, 0.8f * room * open); }
                m.sprite(SOFT, true, -KEEP[6] * 0.2f, base + 2.4f, cz - KEEP[8] * 0.2f, 2.8f * room, 0, alpha(0xFFFF8020, 0.35f * room));
                if (open < 0.5f && t < 20) { for (int i = 0; i <= 6; i++) { float h = i / 6f; at(KEEP[6] * 0.45f, mix(top - 0.3f, top - 0.6f - 4.0f * torn / 8, h), cz + KEEP[8] * 0.45f, 0.24f * lick(h * 0.8f + 0.1f) * room, alpha(0xFFFFB040, 1 - open)); } pour(m, 0.3f, t * 0.03f); }
            }
            // the gold thread in his hand
            float hold = span(t, 1, 3, 13, 14.5f); if (hold > 0.02f) { for (int i = 0; i <= 12; i++) { float h = i / 12f, pull = 0.5f + 0.5f * sin((t - 5) * 2.513f); at(mix(0.45f, KEEP[6] * 0.5f, h), mix(1.45f, top - 0.45f - 0.60f * torn, h) - (0.9f + 0.5f * pull) * h * (1 - h) * 2, mix(0.40f, cz + KEEP[8] * 0.5f, h), (0.022f + 0.05f * h) * hold, 0xFFFFD070); } band(m, KIT, false, 0, 64, 48, 12, 0, 1); }
        }
        // the arms: they lean out of the racks, tip over the sill and come down one after another, each its own way, and stay crooked where they struck
        for (int i = 0; i < 5; i++) {
            float a = t - 12.5f, f = clamp((t - (FALLS[i] - 4.6f)) / 4.6f), gone = clamp((t - 45 - i) / 7), s = 1.06f; if (a <= 0 || gone >= 1) continue;
            float rx = RACK[i] * k, lx = SPOT[i * 2], lz = cz + SPOT[i * 2 + 1], g = TURN[i], after = t - FALLS[i];
            float x0 = KEEP[0] * rx - KEEP[6] * 0.75f, z0 = cz + KEEP[2] * rx - KEEP[8] * 0.75f;
            if (f <= 0) { if (t < 14.4f) continue; look(yaw, 0.10f * sin(t * 2.5f + i) * clamp(a / 4), 0); put(m, ARMS[i], x0, base + 0.50f, z0, 0.80f, -99, 99, 0.10f, 0xFFFFA050, 0); continue; }
            float drop = f * f * (1.5f - 0.5f * f), out = ease(f * 1.2f), x = mix(x0 + KEEP[6] * 2.4f * out * (1 - f), lx, f * f), z = mix(z0 + KEEP[8] * 2.4f * out * (1 - f), lz, f * f), y = mix(base + 0.5f + 1.1f * sin(PI * Math.min(1, f * 1.4f)) * (f < 0.71f ? 1 : 0), -0.35f, drop), spin = (1 - f) * (i % 2 == 0 ? 6.28f : -6.28f) * smooth(f * 3), quake = after > 0 ? 0.10f * sin(after * 2.6f) * (1 - clamp(after / 7)) : 0;
            float nx = cos(g), nz = sin(g), l = LEANS[i] + quake; along(-nz * sin(l), cos(l), nx * sin(l), nx, 0, nz); tip(spin); float big = mix(0.80f, s, f), mid = 2.2f * big * (1 - f * f);                // it turns about its middle while it flies
            float upx = -nz * sin(l), upy = cos(l), upz = nx * sin(l);
            put(m, ARMS[i], x + (upx - ux) * mid, y + (upy - uy) * mid, z + (upz - uz) * mid, big, -99, 99, 0.5f * span(after, -0.4f, 0, 1, 6), 0xFFFF9060, gone);
            if (after > -0.2f && after < 9) {
                float hit = clamp((after + 0.2f) / 9), v = ease(hit * 2), on = 1 - sq(hit); int bits = m.some(i == 2 ? 8 : 4, 3);
                for (int j = 0; j < bits; j++) { float b = TAU * (j + rnd(j + i * 9, 3)) / bits, r = (0.5f + 1.7f * rnd(j + i * 9, 5)) * v; look(b + t * 0.3f, t * 0.35f + b, b); put(m, j % 2 == 0 ? CrimsonAModels.CLOD0 : CrimsonAModels.CLOD1, lx + sin(b) * r, Math.max(0.05f, (3.5f + 3.5f * rnd(j + i * 9, 7)) * hit * (1 - hit) * 2), lz + cos(b) * r, (i == 2 ? 1.05f : 0.85f) * (0.42f + 0.45f * rnd(j, 9)) * (1 - hit * hit)); }
                for (int j = 0; j < 3; j++) { float b = TAU * j / 3 + i; puff(m, lx + sin(b) * 1.0f * v, 0.5f + 0.8f * hit, lz + cos(b) * 1.0f * v, 0.8f + 1.0f * hit, j + i, alpha(DUST, 0.6f * on)); }
                float ring = clamp(after / 3.5f); if (after > 0 && ring < 1) for (int j = 0; j < 5; j++) { float b = TAU * j / 5 + i * 1.3f, r = 0.3f + 1.5f * ease(ring); m.sprite(SOFT, false, lx + sin(b) * r, 0.25f + 2.6f * ring * (1 - ring), lz + cos(b) * r, 0.13f * (1 - ring), 0, 0xFFFFC860); }      // sparks off the steel
                if (i == 2) for (int j = 0; j < 8; j++) { float b = TAU * j / 8, r = 1.4f + 2.0f * v; puff(m, sin(b) * r, 0.7f + 0.9f * hit, cz + cos(b) * r, 1.0f + 1.2f * hit, j * 2, alpha(DUST, 0.75f * on)); }
            }
        }
    }


    // ================================================================== Execution Verdict: two dull beats push a block of oak out of the ground; behind it a headsman unfolds out of his hood, lifts the axe, waits one breath, strikes once, bows and folds up again
    private static final float HX = 0, HZ = 8.15f, HS = 0.95f;
    private static final float[] B = new float[9], HAND = new float[3], ELBOW = new float[3], SHOULDER = new float[3];
    /** From the headsman's own space (he looks along +z of it) into the world. */
    private static void his(float x, float y, float z, float[] to) { to[0] = HX + (B[0] * x + B[3] * y + B[6] * z) * HS; to[1] = (B[1] * x + B[4] * y + B[7] * z) * HS; to[2] = HZ + (B[2] * x + B[5] * y + B[8] * z) * HS; }
    private static void body() { sx = B[0]; sy = B[1]; sz = B[2]; ux = B[3]; uy = B[4]; uz = B[5]; fx = B[6]; fy = B[7]; fz = B[8]; }
    private static void verdict(MagicMesh m, float t) {
        // the two beats of the drum: the ground jumps, the block comes up half and then whole
        float one = clamp((t - 2) / 2), two = clamp((t - 6) / 2), stand = 0.55f * over(one) + 0.60f * over(two), away = clamp((t - 40) / 9), jolt = t >= 22 ? 0.10f * sin((t - 22) * 3) * (1 - clamp((t - 22) / 5)) : 0;
        if (t > 2 && away < 1) { look(0.10f, 0, 0.5f * jolt); put(m, CrimsonAModels.BLOCK, 0, -1.12f + stand * 1.0f - 0.10f * span(t, 21.9f, 22.3f, 23, 26), 4.75f, 1.16f, -99, 99, 0.4f * (1 - clamp((t - 6) / 4)), 0xFFFF7050, away); }
        for (int d = 0; d < 2; d++) {
            float h = (t - (d == 0 ? 2 : 6)) / 6; if (h <= 0 || h >= 1) continue;
            for (int i = 0; i < 8; i++) { float g = TAU * i / 8 + d * 0.4f, r = 1.0f + 1.5f * ease(h); puff(m, sin(g) * r, 0.35f + 0.9f * ease(h), 4.75f + cos(g) * r, 0.55f + 0.7f * h, i, alpha(DUST, 0.75f * (1 - h))); look(g, t * 0.3f + g, g); put(m, i % 2 == 0 ? CrimsonAModels.CLOD0 : CrimsonAModels.CLOD1, sin(g) * r * 0.9f, 0.1f + (4 + 3 * rnd(i, d)) * h * (1 - h), 4.75f + cos(g) * r * 0.9f, 0.40f * (1 - h * h)); }
        }
        // the headsman
        float tall = over((t - 8) / 5) * (1 - smooth((t - 42) / 7)), there = smooth((t - 6.6f) / 1.6f), gone = clamp((t - 48.5f) / 5.5f), bow = 0.42f * span(t, 34.5f, 38.5f, 41, 45), lunge = 0.16f * span(t, 20.5f, 22, 27, 32) - 0.10f * span(t, 13, 16, 19.6f, 21);
        if (there <= 0 || gone >= 1) return;
        look(PI, -bow - lunge, 0); B[0] = sx; B[1] = sy; B[2] = sz; B[3] = ux; B[4] = uy; B[5] = uz; B[6] = fx; B[7] = fy; B[8] = fz;
        float h = Math.max(0.03f, tall), breath = 1 + 0.012f * sin(t * 0.5f), hot = 0.55f * (1 - clamp((t - 8) / 6)) + 0.3f * span(t, 42, 45, 50, 53), spread = 1 + 0.35f * (1 - Math.min(1, h));
        if (h > 0.05f) squeeze(m, CrimsonAModels.BODY, HX, 0, HZ, HS * spread, HS * h * breath, hot, 0xFFFF5040, gone);
        his(0, 3.0f * (h - 1), 0, W0); body(); if (h > 0.4f) tip(-0.16f * span(t, 16, 18, 20, 21.5f) + 0.10f * sin(t * 0.21f) * 0.3f); put(m, CrimsonAModels.HOOD, W0[0], W0[1], W0[2], HS * (0.55f + 0.45f * there) * (1 - 0.35f * smooth((t - 45) / 5)), -99, 99, hot, 0xFFFF5040, gone);
        // red cloth runs round him while he unfolds and when he folds up
        float cloak = Math.max(span(t, 7, 9, 11, 15), span(t, 41, 45, 48, 53));
        if (cloak > 0.02f) for (int i = 0; i < 6; i++) { float g = TAU * i / 6 + t * 0.05f; for (int j = 0; j <= 7; j++) { float q = j / 7f; at(HX + sin(g + q * 0.9f) * (1.25f - 0.75f * q), 0.05f + 3.9f * q * Math.max(0.3f, h), HZ + cos(g + q * 0.9f) * (1.15f - 0.75f * q), 0.52f * lick(q * 0.85f + 0.1f) * cloak, blend(WINE, 0xFFD02034, 0.3f + 0.6f * q)); } pour(m, 0.35f, i * 0.17f - t * 0.03f); }
        if (h < 0.55f) return;
        // the axe: upright before him, up and back over the hood, one breath, down, and back again
        float lift = smooth((t - 11.5f) / 4.5f), fall = clamp((t - 19.8f) / 2.2f), hit = fall * fall * fall, home = smooth((t - 29) / 5), kick = t > 22 ? 0.06f * sin((t - 22) * 2.8f) * (1 - clamp((t - 22) / 5)) : 0, held = 0.04f * sin(t * 1.9f) * span(t, 16, 17, 19, 20);
        float a = mix(mix(mix(0.06f, -2.0f, lift), 1.64f, hit), 0.06f, home) + kick + held, py = mix(mix(mix(0.75f, 3.75f, lift), 2.10f, hit), 0.75f, home), pz = mix(mix(mix(0.95f, 0.45f, lift), 0.30f, hit) + 0.9f * sin(PI * hit), 0.95f, home), ca = cos(a), sa = sin(a), grow = smooth((h - 0.55f) * 3);
        his(0, py, pz, W0); body(); tip(a); put(m, CrimsonAModels.AXE, W0[0], W0[1], W0[2], HS * grow, -99, 99, 0.45f * span(t, 15, 18, 22, 27), 0xFFFF6040, clamp((t - 41) / 4));
        for (int s = -1; s <= 1; s += 2) {
            float g = s < 0 ? 1.05f : 0.35f, hx = 0.06f * s, hy = py + ca * g, hz = pz + sa * g, ax = 0.76f * s, ay = 3.02f * h, az = 0.02f, dx = hx - ax, dy = hy - ay, dz = hz - az, d = Math.min(1.97f, len(dx, dy, dz)), k = d / Math.max(0.01f, len(dx, dy, dz)), out = (float) Math.sqrt(Math.max(0, 1 - d * d / 4));
            hx = ax + dx * k; hy = ay + dy * k; hz = az + dz * k; dx *= k; dy *= k; dz *= k;
            float ex = 0.85f * s, ey = -0.45f, ez = -0.30f, dot = (ex * dx + ey * dy + ez * dz) / (d * d); ex -= dx * dot; ey -= dy * dot; ez -= dz * dot; float l = Math.max(0.01f, len(ex, ey, ez)); ex = (ax + hx) / 2 + ex / l * out; ey = (ay + hy) / 2 + ey / l * out; ez = (az + hz) / 2 + ez / l * out;
            his(ax, ay, az, SHOULDER); his(ex, ey, ez, ELBOW); his(hx, hy, hz, HAND);
            along(ELBOW[0] - SHOULDER[0], ELBOW[1] - SHOULDER[1], ELBOW[2] - SHOULDER[2], B[6], B[7], B[8]); put(m, CrimsonAModels.UPPER, SHOULDER[0], SHOULDER[1], SHOULDER[2], HS * grow, -99, 99, hot, 0xFFFF5040, clamp((t - 41) / 4));
            along(HAND[0] - ELBOW[0], HAND[1] - ELBOW[1], HAND[2] - ELBOW[2], B[6], B[7], B[8]); put(m, CrimsonAModels.FORE, ELBOW[0], ELBOW[1], ELBOW[2], HS * grow, -99, 99, hot, 0xFFFF5040, clamp((t - 41) / 4));
        }
        // the red that gathers on the edge while he waits, and the way it goes down
        float wait = span(t, 14.5f, 18.5f, 22, 23);
        if (wait > 0.02f) { his(0, py + ca * 3.0f - sa * 1.35f, pz + sa * 3.0f + ca * 1.35f, W1); lamp(m, W1[0], W1[1], W1[2], 0.55f * wait, 0xFFFF3A2A, 0.8f * wait); }
        // the blow: the whole way of the edge stands in the air as one thick ruby sickle, from behind the hood down into the block; it runs dry from its tail
        float trail = clamp((t - 19.9f) / 0.4f) * (1 - smooth((t - 25) / 4)), tail = 0.96f * smooth((t - 22.5f) / 9.5f);
        if (trail > 0.01f && hit > tail + 0.02f) for (int c = 0; c < 2; c++) {
            for (int i = 0; i <= 20; i++) { float q = i / 20f, w = mix(tail, hit, q), b = mix(-2.0f, 1.64f, w), r = 3.05f + 0.10f * c; his(0, mix(3.75f, 2.10f, w) + cos(b) * r - sin(b) * 0.80f, mix(0.45f, 0.30f, w) + 0.9f * sin(PI * w) + sin(b) * r + cos(b) * 0.80f, W1); at(W1[0], W1[1], W1[2], (c == 0 ? 0.92f : 0.34f) * lick(1 - q * 0.80f) * trail, c == 0 ? alpha(blend(WINE, 0xFFF02C3C, q), trail) : alpha(blend(RUBY, 0xFFFF7A5C, q), 0.85f * trail)); } pour(m, 0.3f, c * 0.4f); }
        float s = (t - 21.6f) / 12;
        if (s > 0 && s < 1) {
            float on = 1 - sq(s * 1.08f - 0.08f), cz = 4.75f;
            float v = ease(s * 4.5f + 0.15f), high = 3.9f * v * (1 - 0.35f * sq(s)), wide = 2.9f * v;
            // one flat blade of light stands in the cut, right through block and ground: two hot edges, a hot ridge, deep ruby between them
            m.facing(0, 2, cz, O); float grown = high * 1.32f * (1 - smooth((s - 0.42f) / 0.38f));
            for (int i = 0; i <= 8; i++) { float e = i / 8f, half = 0.95f * v * (e < 0.62f ? 0.80f + 0.20f * sin(PI * e / 0.62f) : 0.80f * (float) Math.pow(1 - (e - 0.62f) / 0.38f, 0.75f)); for (int k = 0; k < 5; k++) { float side = (k - 2) / 2f; boolean lit = k % 2 == 0; m.node(O[3] * half * side, 0.02f + grown * e, cz + O[5] * half * side, (160.4f + 63.2f * (k == 2 ? 0.5f : lit ? 0.5f : 0.24f)) / 256f, (124 - 40f * e) / 256f, alpha(lit ? blend(0xFFFF8A6A, 0xFFFF4038, e) : blend(0xFFD0142A, 0xFF9A0C20, e), on * (lit ? 1 : 0.85f))); } }
            m.net(FX, false, 5);
            for (int j = 0; j < 2; j++) for (int i = 0; i <= 8; i++) { float q = i / 4f - 1; m.node((j * 2 - 1) * 0.34f * (1 - q * q), 0.05f, cz + q * wide * 1.15f, (0.4f + 255 * i / 8f) / 256f, (0.4f + 31.2f * j) / 256f, alpha(0xFFFF4A40, on)); } m.net(FX, false, 9);
            int bits = m.some(12, 6);
            for (int i = 0; i < bits; i++) { float g = TAU * rnd(i, 31), r = (0.9f + 2.3f * rnd(i, 33)) * v; look(g + t * 0.3f, t * 0.4f + g, g); put(m, i % 2 == 0 ? CrimsonAModels.CLOD0 : CrimsonAModels.CLOD1, sin(g) * r, Math.max(0.08f, 0.6f + (5 + 4 * rnd(i, 35)) * s * (1 - s) * 1.6f - s), cz + cos(g) * r, (0.38f + 0.35f * rnd(i, 37)) * (1 - s * s)); }
            for (int i = 0; i < 8; i++) { float g = TAU * i / 8; puff(m, sin(g) * 2.4f * v, 0.5f + 0.7f * s, cz + cos(g) * 2.4f * v, 0.8f + 1.1f * s, i, alpha(DUST, 0.6f * on)); }
        }
    }


    // ================================================================== Veil of Crimson Mist: one breath out of a gold perfume flask, round banks of red mist with a gold edge, and a masked ball that turns in it
    private static void veil(MagicMesh m, float t) {
        final float fz = 8;
        // the flask in his left hand, its stopper leaps off and comes back at the end
        float have = over((t - 1.2f) / 2.4f) * (1 - smooth((t - 53) / 4)), i0 = Math.min(59.99f, t), squeeze = span(t, 10.4f, 11.2f, 12, 15); int a0 = (int) i0; float w0 = i0 - a0;
        float hx = mix(LEFT[a0 * 3], LEFT[a0 * 3 + 3], w0), hy = mix(LEFT[a0 * 3 + 1], LEFT[a0 * 3 + 4], w0), hz = mix(LEFT[a0 * 3 + 2], LEFT[a0 * 3 + 5], w0), k = 0.60f * have;
        if (have > 0.02f) {
            look(-0.25f, 0.30f * span(t, 9, 10.4f, 10.6f, 11.6f) - 0.12f * span(t, 11, 12, 16, 20), 0); keep(); float y = hy + 0.02f;
            squeeze(m, CrimsonAModels.FLASK, hx, y, hz, k * (1 + 0.10f * squeeze), k * (1 - 0.10f * squeeze), 0.5f * (1 - clamp((t - 1.2f) / 3)) + 0.2f * squeeze, 0xFFFFE090, 0);
            float off = smooth((t - 4.8f) / 2.4f) * (1 - smooth((t - 46) / 4)), hop = sin(PI * clamp((t - 4.8f) / 3.4f)) * 0.35f; look(-0.25f + 5 * off, 0, 0); tip(0.7f * off + 2.5f * hop);
            put(m, CrimsonAModels.STOPPER, hx + KEEP[3] * 1.46f * k + 0.62f * off, y + KEEP[4] * 1.46f * k + hop + 0.10f * off + 0.05f * sin(t * 0.3f) * off, hz + KEEP[5] * 1.46f * k - 0.05f * off, k, -99, 99, 0.6f * span(t, 4.6f, 5.4f, 6, 9), 0xFFFF9080, 0);
            if (off > 0.1f && t < 12) for (int s = 0; s < 3; s++) { for (int i = 0; i <= 6; i++) { float h = i / 6f; at(hx + 0.22f * h * sin(h * 4 + s * 2.1f + t * 0.4f), y + 1.45f * k + 1.0f * h * off, hz + 0.18f * h * cos(h * 4 + s * 2.1f + t * 0.4f), 0.16f * lick(h * 0.9f + 0.08f) * off * (1 - smooth((t - 9.5f) / 2)), blend(RUBY, ROSE, h)); } pour(m, 0.3f, s * 0.3f - t * 0.03f); }
        }
        // the one spray: a thick breath that widens and sinks on its way to the spot
        float go = clamp((t - 10.8f) / 7), thin = clamp((t - 16.5f) / 6);
        if (go > 0 && thin < 1) for (int i = 0; i < 22; i++) {
            float lag = i / 22f, f = go * 1.25f - lag * 0.9f; if (f <= 0 || f > 1) continue; float e = ease(f * 0.9f), x = mix(hx, 0, e) + 0.4f * sin(i * 2.4f + t * 0.3f) * f, y = mix(hy + 1.0f, 1.0f, e * e) + 0.5f * f * sin(i * 1.7f), z = mix(hz + 0.35f, fz - 0.6f, e), half = 0.46f + 1.25f * f;
            bank(m, i, x, y, z, half * 1.25f, half * 0.75f, 0.12f * sin(i * 2.1f + t * 0.1f), alpha(blend(0xFFD82238, WINE, 0.6f * f), 1 - thin), alpha(blend(0xFFFF6A60, 0xFFF0505A, f), 1 - thin));
        }
        // it opens at the spot: long soft banks in layers, deep wine below, rose and gold on top, the outer ones flow round one way, the inner ones the other
        float bloom = over((t - 16.2f) / 6), fade = smooth((t - 50) / 11); if (t < 16.2f || fade >= 1) return;
        float jump = span(t, 16.6f, 18.8f, 19.5f, 29), yaw = toEye(m, 0, fz);
        for (int layer = 0; layer < 3; layer++) for (int i = 0; i < 16; i++) {   // from the far side to yours
            float slow = t * (layer == 1 ? -0.013f : 0.009f), slot = TAU * i / 16 + slow * 1.0f, turn = slot - TAU * (float) Math.floor(slot / TAU), d = 1 - turn / PI, side = i, g = yaw + PI + (turn > PI ? turn - TAU : turn);
            float r = (0.9f + 2.1f * layer + 0.5f * rnd(i + 20 * layer, 3)) * bloom, x = sin(g) * r, z = fz + cos(g) * r, wide = Math.min(Math.max(0.7f, z - 2.1f), (2.3f + 0.9f * rnd(i + 20 * layer, 5)) * (0.4f + 0.6f * Math.min(1, bloom))), tall = ((cos(g - yaw) < 0 ? 1.15f : 0.85f) + 0.35f * rnd(i + 20 * layer, 7) + 0.10f * sin(t * 0.12f + i)) * (1 + 0.9f * jump * (layer == 0 ? 1.3f : layer == 1 ? 0.8f : 0.4f)), back = cos(g - yaw);
            if (z < 3.1f || layer == 0 && i % 2 == 1 || back > 0 && i % 2 == layer % 2) continue;                      // the near side is thinner: you look over it at the ball
            float gold = clamp((fz - 1.5f - z) / 3), on = (1 - fade) * (back > 0.3f ? 0.86f : 1), y = tall * 0.80f - 0.12f + (back < 0 ? 0.55f * rnd(i + 20 * layer, 9) : 0);
            bank(m, i + layer, x, y, z, wide, tall, 0.05f * sin(t * 0.07f + i * 2), alpha(blend(0xFF6A0818, 0xFF8E0A1E, rnd(i, 13)), on), alpha(blend(blend(0xFFE83848, 0xFFFF8A6A, 0.35f + 0.65f * rnd(i + 20 * layer, 15)), 0xFFFFC860, gold), on));
        }
        // the ball: five courtiers of mist waltz round the middle, gold half masks on their faces; one sinks away while the next comes up
        for (int c = 0; c < 5; c++) {
            float wave = 0.5f + 0.5f * sin(t * 0.17f + c * 2.51f + 0.2f), up = over((t - 17.5f - 0.7f * c) / 6) * smooth((wave - 0.10f) / 0.30f) * (1 - smooth((t - 45.5f - c * 0.5f) / 5.5f)); if (t < 17.5f + 0.7f * c || up < 0.03f) continue;
            float g = TAU * c / 5 + 0.055f * (t - 18), r = 3.1f + 0.35f * sin(t * 0.12f + c * 2), x = sin(g) * r, z = fz + cos(g) * r, s = 1.12f, y = -2.6f * (1 - Math.min(1, up)) + 0.16f * Math.abs(sin(t * 0.26f + c)) + 0.15f, turn = toEye(m, x, z) + 0.75f * sin(t * 0.15f + c * 1.9f), sway = 0.16f * sin(t * 0.26f + c);
            look(turn, 0.05f, sway); float veil = clamp(0.75f - up) * 0.8f;
            flow(m, CrimsonAModels.COURT, x, y, z, s, 0.35f * (1 - clamp((t - 18 - c) / 6)), 0xFFFFA080, veil); put(m, c % 2 == 0 ? CrimsonAModels.MASKA : CrimsonAModels.MASKB, x, y, z, s * 1.12f, -99, 99, 0.25f + 0.25f * wave, 0xFFFFE090, Math.max(veil * 1.1f, smooth((t - 44.5f - c * 0.5f) / 4)));
        }
        // what the mist takes comes home to him, gold
        float heal = span(t, 25, 30, 40, 47);
        if (heal > 0.02f) for (int s = -1; s <= 1; s += 2) { for (int i = 0; i <= 14; i++) { float h = i / 14f, u = 1 - h; at(s * (2.2f * u * u + 0.9f * sin(PI * h)) , 1.15f + 1.1f * sin(PI * h) + 0.14f * sin(h * 9 - t * 0.5f), mix(0.25f, fz - 2.5f, u), 0.24f * lick(u * 0.85f + 0.06f) * heal, blend(0xFFFFC850, RUBY, sq(u))); } pour(m, 0.6f, t * 0.05f + s * 0.2f); }
    }
    /** From a place on the ground one block towards you: x (0) or z (2). */
    private static float toward(MagicMesh m, int axis, float x, float z) { float dx = m.eye(0) - x, dz = m.eye(2) - z; return (axis == 0 ? dx : dz) / Math.max(0.1f, len(dx, 0, dz)); }
    /** One long bank of mist that faces you: {@code low} is its colour at the foot, {@code top} on its torn back. */
    private static void bank(MagicMesh m, int which, float x, float y, float z, float half, float high, float turn, int low, int top) {
        m.facing(x, y, z, O); float c = cos(turn), s = sin(turn); boolean flip = (which & 2) != 0;
        for (int i = 0; i < 6; i++) { float a = (i % 2 * 2 - 1) * half, b = (1 - i / 2) * high, p = a * c - b * s, q = a * s + b * c; m.node(x + O[3] * p + O[6] * q, y + O[7] * q, z + O[5] * p + O[8] * q, (0.4f + 95.2f * (flip ? 1 - i % 2 : i % 2)) / 256f, (which % 2 * 48 + 32.4f + 47.2f * (i / 2) / 2f) / 256f, i < 2 ? top : i < 4 ? blend(top, low, 0.55f) : low); }
        m.net(FX, false, 2);
    }
    private static final float[] LEFT = {0.26f, 0.83f, -0.04f, 0.24f, 0.83f, 0.01f, 0.14f, 0.90f, 0.21f, 0.01f, 1.13f, 0.39f, -0.01f, 1.19f, 0.40f, -0.02f, 1.20f, 0.40f, -0.03f, 1.21f, 0.40f, -0.04f, 1.22f, 0.40f, -0.04f, 1.23f, 0.40f, -0.07f, 1.20f, 0.36f, -0.09f, 1.15f, 0.31f, 0.10f, 1.26f, 0.50f, 0.11f, 1.27f, 0.50f, 0.11f, 1.27f, 0.50f, 0.11f, 1.27f, 0.50f, 0.11f, 1.27f, 0.50f, 0.11f, 1.27f, 0.50f, 0.11f, 1.27f, 0.50f, 0.10f, 1.26f, 0.50f, 0.07f, 1.24f, 0.47f, 0.03f, 1.20f, 0.44f, -0.01f, 1.17f, 0.40f, -0.04f, 1.15f, 0.36f, -0.05f, 1.14f, 0.34f, -0.05f, 1.14f, 0.35f, -0.05f, 1.14f, 0.35f, -0.05f, 1.15f, 0.35f, -0.05f, 1.15f, 0.35f, -0.05f, 1.15f, 0.35f, -0.05f, 1.16f, 0.35f, -0.05f, 1.16f, 0.35f, -0.05f, 1.16f, 0.35f, -0.06f, 1.17f, 0.35f, -0.06f, 1.17f, 0.35f, -0.06f, 1.17f, 0.35f, -0.05f, 1.16f, 0.35f, -0.05f, 1.16f, 0.35f, -0.05f, 1.16f, 0.35f, -0.05f, 1.15f, 0.35f, -0.05f, 1.15f, 0.35f, -0.05f, 1.15f, 0.35f, -0.05f, 1.14f, 0.35f, -0.05f, 1.14f, 0.35f, -0.05f, 1.14f, 0.34f, -0.04f, 1.14f, 0.35f, -0.04f, 1.13f, 0.35f, -0.03f, 1.12f, 0.35f, -0.01f, 1.12f, 0.36f, -0.00f, 1.11f, 0.36f, 0.01f, 1.10f, 0.37f, 0.01f, 1.10f, 0.37f, 0.02f, 1.07f, 0.36f, 0.06f, 1.01f, 0.32f, 0.11f, 0.93f, 0.25f, 0.16f, 0.87f, 0.17f, 0.21f, 0.84f, 0.09f, 0.24f, 0.83f, 0.03f, 0.25f, 0.83f, -0.01f, 0.25f, 0.83f, -0.03f, 0.26f, 0.83f, -0.04f, 0.26f, 0.83f, -0.04f};
}
