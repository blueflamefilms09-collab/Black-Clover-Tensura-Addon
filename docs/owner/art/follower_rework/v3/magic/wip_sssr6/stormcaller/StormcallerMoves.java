package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * The ten attacks of the Stormcaller Regent. Their solid things ({@link StormcallerModels}) and the bodies of their clouds are modelled in Blender: docs/owner/art/follower_rework/stormcaller_regent/kit/make_kit.py; lightning, rain and light are drawn here.
 * {@link MagicMesh#SIGN_STORMCALLER} is the royal seal, a square. The poses are in stormcaller_regent/effects. Render thread only, nothing is allocated while drawing.
 */
final class StormcallerMoves {
    private StormcallerMoves() {}

    static final java.util.Set<String> MOVES = java.util.Set.of("stormcaller_first_strike", "stormcaller_a_cloud_each", "stormcaller_kettledrum_march", "stormcaller_gilded_cage", "stormcaller_cloud_carriage", "stormcaller_the_weathercock_turns", "stormcaller_kite_and_key",
            "stormcaller_coronation_storm", "stormcaller_thrown_by_hand", "stormcaller_throne_of_weather");
    private static final int WHITE = 0xFFFFFFFF, ICE = 0xFFCFE2FF, BLUE = 0xFF4F7DF5, DEEP = 0xFF2B3CC4, VIOLET = 0xFF6A4BE0, INK = 0xFF1B2140, SLATE = 0xFF4A5C8C, WATER = 0xFF4A74B8, GOLD = 0xFFFFC94A, RED = 0xFFB01E34, DUST = 0xFFCDBE9C, SAND = 0xFF8F7E5E;
    private static final float TAU = 6.2832f, PI = 3.1416f;
    private static final int KIT = KIT_STORMCALLER;

    static boolean draw(String move, MagicMesh m, float t) {
        if (t <= 0) return MOVES.contains(move);                                 // every one grows from nothing
        switch (move) {
            case "stormcaller_coronation_storm" -> coronation(m, t);
            case "stormcaller_thrown_by_hand" -> thrown(m, t);
            case "stormcaller_throne_of_weather" -> throne(m, t);
            case "stormcaller_first_strike" -> strike(m, t);
            case "stormcaller_a_cloud_each" -> clouds(m, t);
            case "stormcaller_kettledrum_march" -> drums(m, t);
            case "stormcaller_gilded_cage" -> cage(m, t);
            case "stormcaller_cloud_carriage" -> carriage(m, t);
            case "stormcaller_the_weathercock_turns" -> weathercock(m, t);
            case "stormcaller_kite_and_key" -> kite(m, t);
            default -> { return MOVES.contains(move); }
        }
        return true;
    }

    // ------------------------------------------------------------------ how a thing is turned
    private static float sx, sy, sz, ux, uy, uz, fx, fy, fz;
    /** Yaw to its left (+x), pitch = the nose goes up, roll round the way it looks. */
    private static void turn(float yaw, float pitch, float roll) {
        float c = cos(pitch), a = cos(yaw), b = sin(yaw); fx = b * c; fy = sin(pitch); fz = a * c;
        float x = a, z = -b, vx = fy * z, vy = fz * x - fx * z, vz = -fy * x, p = cos(roll), q = sin(roll);
        sx = x * p + vx * q; sy = vy * q; sz = z * p + vz * q; ux = vx * p - x * q; uy = vy * p; uz = vz * p - z * q;
    }
    /** Its y axis along d, its front as near as can be to n. */
    private static void bone(float dx, float dy, float dz, float nx, float ny, float nz) {
        float l = Math.max(1e-5f, len(dx, dy, dz)); ux = dx / l; uy = dy / l; uz = dz / l;
        sx = uy * nz - uz * ny; sy = uz * nx - ux * nz; sz = ux * ny - uy * nx; l = Math.max(1e-5f, len(sx, sy, sz)); sx /= l; sy /= l; sz /= l;
        fx = sy * uz - sz * uy; fy = sz * ux - sx * uz; fz = sx * uy - sy * ux;
    }
    private static float len(float x, float y, float z) { return (float) Math.sqrt(x * x + y * y + z * z); }
    private static void put(MagicMesh m, Props.Model d, float x, float y, float z, float scale) { put(m, d, x, y, z, scale, -99, 99, 0, 0, 0); }
    private static void put(MagicMesh m, Props.Model d, float x, float y, float z, float scale, float lo, float hi, float hot, int light, float gone) { Props.thing(m, KIT, d, x, y, z, ux, uy, uz, sx, sy, sz, scale, lo, hi, 1, hot, light, gone); }

    // ------------------------------------------------------------------ cloud
    /** A body of cloud: the model and the soft normal of every corner of it. */
    private static final class Cloud {
        final Props.Model d; final float[] n, dark;
        Cloud(Props.Model d) {
            this.d = d; int k = d.faces * 4; n = new float[k * 3]; dark = new float[k]; float[] own = new float[d.faces * 3];
            for (int i = 0; i < d.faces; i++) { int o = i * 12; float ax = d.at[o + 6] - d.at[o], ay = d.at[o + 7] - d.at[o + 1], az = d.at[o + 8] - d.at[o + 2], bx = d.at[o + 9] - d.at[o + 3], by = d.at[o + 10] - d.at[o + 4], bz = d.at[o + 11] - d.at[o + 5]; own[i * 3] = ay * bz - az * by; own[i * 3 + 1] = az * bx - ax * bz; own[i * 3 + 2] = ax * by - ay * bx; }
            for (int a = 0; a < k; a++) {
                int many = 0;
                for (int b = 0; b < k; b++) if (Math.abs(d.at[a * 3] - d.at[b * 3]) + Math.abs(d.at[a * 3 + 1] - d.at[b * 3 + 1]) + Math.abs(d.at[a * 3 + 2] - d.at[b * 3 + 2]) < 0.004f) { for (int j = 0; j < 3; j++) n[a * 3 + j] += own[b / 4 * 3 + j]; dark[a] += (d.col[b] >> 8 & 255) / 255f; many++; }
                dark[a] /= many; float l = Math.max(1e-9f, len(n[a * 3], n[a * 3 + 1], n[a * 3 + 2])); for (int j = 0; j < 3; j++) n[a * 3 + j] /= l;
            }
        }
    }
    private static final Cloud FOREARM = new Cloud(StormcallerModels.FOREARM), PALM = new Cloud(StormcallerModels.PALM), FINGER = new Cloud(StormcallerModels.FINGER), TIP = new Cloud(StormcallerModels.TIP), PUFF = new Cloud(StormcallerModels.CLOUDLET), THUNDER = new Cloud(StormcallerModels.THUNDER), PAD = new Cloud(StormcallerModels.PAD), TOWER = new Cloud(StormcallerModels.TOWER),
            HORSE = new Cloud(StormcallerModels.HORSE), THIGH = new Cloud(StormcallerModels.THIGH), SHIN = new Cloud(StormcallerModels.SHIN);
    private static final Cloud[] STEPS = {new Cloud(StormcallerModels.STEP0), new Cloud(StormcallerModels.STEP1), new Cloud(StormcallerModels.STEP2), new Cloud(StormcallerModels.STEP3), new Cloud(StormcallerModels.STEP4)};
    /** The colours of a cloud from its belly to its crown, how far the lightning in it lights it up (0..1), how it breathes, and how much of it is still there. */
    private static int belly = 0xFF161B38, middle = 0xFF48588F, crown = 0xFFF6F9FF; private static float flash, breath = 0.035f, there = 1;
    private static final float[] W = new float[12]; private static final int[] C = new int[4];
    private static void cloud(MagicMesh m, Cloud c, float x, float y, float z, float scale, float t) { cloud(m, c, x, y, z, scale, scale, scale, t); }
    private static void cloud(MagicMesh m, Cloud c, float x, float y, float z, float wide, float high, float deep, float t) {
        if (there <= 0.02f || wide < 0.01f) return;
        Props.Model d = c.d; float ex = m.eye(0), ey = m.eye(1), ez = m.eye(2);
        for (int i = 0; i < d.faces; i++) {
            for (int k = 0; k < 4; k++) {
                int o = i * 12 + k * 3; float a = d.at[o], b = d.at[o + 1], e = d.at[o + 2], w = breath * sin(t * 0.22f + a * 2.7f + b * 2.1f + e * 3.3f); a = (a + c.n[o] * w) * wide; b = (b + c.n[o + 1] * w) * high; e = (e + c.n[o + 2] * w) * deep;
                W[k * 3] = x + sx * a + ux * b + fx * e; W[k * 3 + 1] = y + sy * a + uy * b + fy * e; W[k * 3 + 2] = z + sz * a + uz * b + fz * e;
            }
            float ax = W[6] - W[0], ay = W[7] - W[1], az = W[8] - W[2], bx = W[9] - W[3], by = W[10] - W[4], bz = W[11] - W[5];
            if ((ay * bz - az * by) * (ex - W[0]) + (az * bx - ax * bz) * (ey - W[1]) + (ax * by - ay * bx) * (ez - W[2]) <= 0) continue;
            for (int k = 0; k < 4; k++) {
                int o = i * 12 + k * 3; float a = c.n[o], b = c.n[o + 1], e = c.n[o + 2], nx = sx * a + ux * b + fx * e, ny = sy * a + uy * b + fy * e, nz = sz * a + uz * b + fz * e, shade = c.dark[i * 4 + k];
                float vx = ex - W[k * 3], vy = ey - W[k * 3 + 1], vz = ez - W[k * 3 + 2], rim = 1 - Math.abs(nx * vx + ny * vy + nz * vz) / Math.max(1e-3f, len(vx, vy, vz));
                float g = clamp(0.46f + 0.46f * ny + 0.14f * nx - 0.12f * nz) * (1.35f * shade - 0.35f) + 0.20f * rim * rim * rim;
                int col = g < 0.36f ? blend(belly, middle, g / 0.36f) : blend(middle, crown, (g - 0.36f) / 0.44f);
                if (flash > 0) col = blend(col, 0xFFDDE4FF, flash * clamp(0.35f + 0.9f * sin(d.at[o] * 2.9f + d.at[o + 1] * 2.2f - d.at[o + 2] * 2.6f + t * 1.3f)));
                C[k] = Math.round(255 * clamp(there)) << 24 | col & 0xFFFFFF;
            }
            m.node(W[0], W[1], W[2], d.uv[i * 8], d.uv[i * 8 + 1], C[0]); m.node(W[3], W[4], W[5], d.uv[i * 8 + 2], d.uv[i * 8 + 3], C[1]); m.node(W[9], W[10], W[11], d.uv[i * 8 + 6], d.uv[i * 8 + 7], C[3]); m.node(W[6], W[7], W[8], d.uv[i * 8 + 4], d.uv[i * 8 + 5], C[2]);
            m.net(KIT, false, 2);
        }
    }
    /** A soft wisp of the same cloud, to melt an outline into the air. */
    private static void wisp(MagicMesh m, float x, float y, float z, float half, float turn, float bright, float on) {
        if (on <= 0.02f) return;
        m.sprite(CLOUD, false, x, y, z, half * 1.25f, turn, alpha(blend(blend(belly, middle, 0.5f), crown, bright), on));
    }

    /** One wisp of spray or dust that lives from f 0 to 1. */
    private static void spray(MagicMesh m, int k, float f, float x, float y, float z, float half, int argb, int shade, float on) {
        if (f <= 0 || f >= 1 || on <= 0.02f) return;
        float a = on * smooth(f * 6) * (1 - f * f), h = half * (0.5f + 0.7f * ease(f)); y = Math.max(y, h * 0.5f);
        m.sprite(SOFT, false, x, y, z, h * 1.6f, 0, alpha(blend(argb, shade, 0.6f), 0.8f * a)); m.sprite(k % 2 == 0 ? SMOKE : CLOUD, false, x, y + 0.1f * h, z, h, k * 1.9f + f, alpha(blend(argb, shade, 0.15f), 0.8f * a));
    }
    /** Dust and spray that roll out along the ground from a circle of radius r. */
    private static void burst(MagicMesh m, int n, int salt, float f, float x, float z, float r, float far, float half, int argb, int shade, float on) {
        if (f <= 0 || f >= 1) return;
        n = m.some(n, n / 2); float o = ease(f);
        for (int i = 0; i < n; i++) { float a = TAU * (i + 0.6f * rnd(i, salt)) / n, q = r + far * (0.6f + 0.4f * rnd(i, salt + 1)) * o; spray(m, i + salt, clamp(f * (0.85f + 0.3f * rnd(i, salt + 2))), x + cos(a) * q, 0.2f + 0.9f * o * rnd(i, salt + 3), z + sin(a) * q, half * (0.7f + 0.6f * rnd(i, salt + 4)), argb, shade, on); }
    }

    // ------------------------------------------------------------------ rain
    /** Threads of rain in a round column; {@code up} below 0 = it falls, above 0 = it goes back up. */
    private static void rain(MagicMesh m, int n, int salt, float t, float x, float z, float r, float top, float foot, float drift, float half, float on, float way) {
        if (on <= 0.02f) return;
        n = m.some(n, n / 2);
        for (int i = 0; i < n; i++) {
            float f = frac(t * (0.075f + 0.03f * rnd(i, salt)) + rnd(i, salt + 1)), a = i * 2.4f, q = r * (float) Math.sqrt(rnd(i, salt + 2)), l = 1.7f + 0.9f * rnd(i, salt + 3), y = way < 0 ? top - (top - foot) * f : foot + (top - foot) * f, e = on * clamp(f * 6) * clamp((1 - f) * 6), X = x + cos(a) * q, Z = z + sin(a) * q + drift * (top - y);
            m.point(X, Math.min(top, y + l), Z - drift * l, half * 0.4f, alpha(WATER, 0)); m.point(X, y + 0.25f * l, Z - drift * 0.2f * l, half, alpha(blend(WATER, DEEP, 0.3f), 0.95f * e)); m.point(X, Math.max(foot, y), Z, half * 0.6f, alpha(ICE, e)); m.ribbon(SOFT, false, 1, 0);
        }
    }

    // ------------------------------------------------------------------ lightning
    private static final float[] BX = new float[24], BY = new float[24], BZ = new float[24];
    private static float forks = 1;
    /**
     * A stroke of lightning from one place to the other: a thin white channel in a blue and violet body, with fine bent branches. {@code grown} 0..1 = how far it has felt its way, {@code jag} how crooked it is, {@code half} its width. {@code seed} is its shape.
     */
    private static void bolt(MagicMesh m, int seed, float x, float y, float z, float X, float Y, float Z, float jag, float half, int branches, float grown, float on) {
        if (on <= 0.02f || grown <= 0.02f) return;
        float dx = X - x, dy = Y - y, dz = Z - z, l = Math.max(0.01f, len(dx, dy, dz)); int n = kinks(m, l); float ax = dy, ay = -dx, az = 0; if (Math.abs(dy) + Math.abs(dx) < 0.3f * l) { ax = -dz; ay = 0; az = dx; }
        float q = Math.max(1e-4f, len(ax, ay, az)); ax /= q; ay /= q; az /= q; float bx = (dy * az - dz * ay) / l, by = (dz * ax - dx * az) / l, bz = (dx * ay - dy * ax) / l;
        for (int i = 0; i <= n; i++) {
            float f = i / (float) n, e = jag * clamp(f * 5) * clamp((1 - f) * 5), c = f * 5, u = smooth(c - (float) Math.floor(c)); int b = (int) c; float g = e * (mix(rnd(b, seed), rnd(b + 1, seed), u) * 2 - 1 + 0.42f * (rnd(i, seed + 5) - 0.5f)), h = e * (mix(rnd(b, seed + 7), rnd(b + 1, seed + 7), u) * 2 - 1 + 0.42f * (rnd(i, seed + 9) - 0.5f));
            BX[i] = x + dx * f + ax * g + bx * h; BY[i] = y + dy * f + ay * g + by * h; BZ[i] = z + dz * f + az * g + bz * h;
        }
        int end = Math.max(1, Math.round(n * clamp(grown)));
        for (int k = 0; k < 3; k++) {
            for (int i = 0; i <= end; i++) { if (k == 1 && i % 3 != 0 && i != end) continue; float f = i / (float) n, w = half * (0.75f + 0.5f * rnd(i, seed + 3)) * (i == end && end < n ? 0.4f : 0.3f + 0.7f * clamp(Math.min(f, 1 - f) * 6)); m.point(BX[i], BY[i], BZ[i], w * (k == 0 ? 2.7f : k == 1 ? 7f : 1.0f), k == 0 ? alpha(blend(DEEP, VIOLET, 0.5f + 0.5f * sin(f * 9 + seed)), 0.95f * on) : k == 1 ? alpha(BLUE, 0.42f * on) : alpha(WHITE, on)); }
            m.ribbon(RIBBON, k == 1, 2 + l * 0.12f, seed * 0.37f);
        }
        branches = m.some(branches, 0);
        for (int b = 0; b < branches; b++) {
            float at = 0.12f + 0.74f * (b + rnd(b, seed + 11)) / branches; if (at > grown) continue;
            int i = Math.min(n, Math.round(at * n)); float a = TAU * rnd(b, seed + 13), c = cos(a), d = sin(a), r = l * forks * (0.12f + 0.16f * rnd(b, seed + 17)), px = (ax * c + bx * d) * r, py = (ay * c + by * d) * r, pz = (az * c + bz * d) * r;
            for (int k = 0; k < 2; k++) {
                for (int j = 0; j <= 4; j++) { float f = j / 4f, s = 0.10f * r * (rnd(j + b * 7, seed + 19) - 0.5f) * 2 * clamp(f * 3), o = r * 0.9f / l * f; m.point(BX[i] + px * (f - 0.35f * f * f) + dx * o + ax * s, BY[i] + py * (f - 0.35f * f * f) + dy * o + ay * s, BZ[i] + pz * (f - 0.35f * f * f) + dz * o + az * s, half * (k == 0 ? 1.7f : 0.55f) * (1 - 0.8f * f), k == 0 ? alpha(blend(DEEP, VIOLET, f), 0.85f * on * (1 - 0.6f * f)) : alpha(WHITE, on * (1 - 0.7f * f))); }
                m.ribbon(RIBBON, false, 1, seed * 0.2f + b);
            }
        }
    }
    private static int kinks(MagicMesh m, float l) { return l < 3.2f ? m.some(8, 6) : m.some(18, 9); }
    /** Where the last stroke, one of more than three blocks, was at a part of its way: 0 x, 1 y, 2 z. */
    private static float along(MagicMesh m, float f, int axis) { int n = kinks(m, 9); return (axis == 0 ? BX : axis == 1 ? BY : BZ)[Math.min(n, Math.max(0, Math.round(f * n)))]; }
    /** The flash where it hits: a violet body for the day, light on top. */
    private static void spot(MagicMesh m, float x, float y, float z, float r, float on) {
        if (on <= 0.02f) return;
        y = Math.max(y, 0.62f * r); m.sprite(SOFT, false, x, y, z, r * 1.25f, 0, alpha(DEEP, 0.75f * on)); m.sprite(SOFT, false, x, y, z, r * 0.62f, 0, alpha(ICE, on)); m.sprite(SPARK, true, x, y, z, r * 1.35f, 0.4f, alpha(ICE, on)); m.light(x, y, z, r * 1.5f, BLUE, 0.8f * on);
    }

    // ------------------------------------------------------------------ Coronation Storm (96 / 40)
    /** The royal seal, a square of light written row by row; {@code pen} 0..1. It lies in the plane of sx.. and fx... */
    private static void seal(MagicMesh m, float x, float y, float z, float half, float pen, float on, boolean light, int argb) {
        if (on <= 0.02f || pen <= 0) return;
        boolean behind = (m.eye(0) - x) * ux + (m.eye(1) - y) * uy + (m.eye(2) - z) * uz > 0;                  // it can be read from both sides
        for (int j = 0; j <= 8; j++) for (int i = 0; i <= 8; i++) {
            float u = i / 8f, v = j / 8f, a = (u * 2 - 1) * half, b = (1 - v * 2) * half, order = (j + (j % 2 == 0 ? u : 1 - u)) / 9f;
            m.node(x + sx * a + fx * b, y + sy * a + fy * b, z + sz * a + fz * b, behind ? 1 - u : u, v, alpha(argb, on * clamp((pen * 1.12f - order) * 9)));
        }
        m.net(SIGN_STORMCALLER, light, 9);
    }
    private static void coronation(MagicMesh m, float t) {
        final float Z = 8, S = 1.22f, R = 5.15f * S, TOP = 10.2f;
        float in = ease(t / 14), out = smooth((t - 74) / 20), hit = t - 40, turning = t * 0.010f + 0.9f * ease(t / 30), strike = hit >= 0 ? 1 - clamp((hit - 2) / 4) : 0, y = hit >= 0 ? 0.16f * Math.abs(sin(hit * 0.7f)) * clamp(1 - hit / 6) : t < 34 ? mix(7.0f, 4.9f, smooth((t - 23) / 11)) : 4.9f * (1 - (float) Math.pow((t - 34) / 6, 2.4));
        // the clouds close over the place and turn round the seal
        there = clamp(t / 4) * (1 - out * out * out); flash = Math.max(strike * 0.85f, 0.35f * clamp(sin(t * 1.9f) * sin(t * 0.7f) * 2 - 0.9f)); breath = 0.05f;
        for (int i = 0; i < 7; i++) { float a = TAU * i / 7 + turning, r = 5.8f + 4.5f * (1 - in), g = in * (1.0f + 0.22f * (i * 5 % 8) / 8f) * (1 - 0.8f * out); turn(-a + 1.57f, 0, 0); cloud(m, PUFF, cos(a) * r, TOP + 0.5f * (i % 2), Z + sin(a) * r, 3.3f * g, 3.0f * g, 3.3f * g, t + i * 9); }
        turn(turning * 0.6f, 0, 0); cloud(m, PUFF, 0, TOP + 1.3f, Z, 4.6f * in * (1 - 0.8f * out), 2.3f * in * (1 - 0.8f * out), 4.6f * in * (1 - 0.8f * out), t);
        flash = 0;
        // the seal, written by a small stroke that jumps along it
        float pen = clamp((t - 4) / 16), seal = smooth((t - 4) / 2) * (1 - smooth((t - 25) / 8));
        if (seal > 0) {
            bone(0.60f, -0.40f, -0.69f, 0, 1, 0); float h = 4.2f, sy0 = TOP - 3.6f - 0.6f * smooth((t - 21) / 10); float qx = ux, qy = uy, qz = uz;
            m.sign(SOFT, false, -qx * 0.5f, sy0 - qy * 0.5f, Z - qz * 0.5f, qx, qy, qz, h * 1.75f, 0, alpha(INK, 0.95f * seal * clamp(pen * 3))); bone(qx, qy, qz, 0, 1, 0); seal(m, -qx * 0.22f, sy0 - qy * 0.22f, Z - qz * 0.22f, h, pen, seal, false, BLUE); seal(m, 0, sy0, Z, h, pen, seal, false, WHITE); seal(m, qx * 0.35f, sy0 + qy * 0.35f, Z + qz * 0.35f, h * 1.02f, pen, 0.55f * seal, true, BLUE);
            if (pen > 0 && pen < 1) { float v = pen * 9 % 1, row = (float) Math.floor(pen * 9), u = row % 2 == 0 ? v : 1 - v, a = (u * 2 - 1) * h, b = (1 - (row + 0.5f) / 9 * 2) * h, X = sx * a + fx * b, Y = sy0 + sy * a + fy * b, Q = Z + sz * a + fz * b; bolt(m, (int) (t * 0.8f), X * 0.6f, TOP + 0.4f, Z + (Q - Z) * 0.6f, X, Y, Q, 0.35f, 0.05f, 1, 1, 1); spot(m, X, Y, Q, 0.6f, 0.9f); }
        }
        // the shadow it throws, then the crown: a glowing band grows, cools to gold, sinks, stands
        float low = clamp((t - 22) / 18) * (1 - out); m.sign(SOFT, false, 0, 0.05f, Z, 0, 1, 0, R * (1.75f - 0.35f * low), 0, alpha(INK, 0.62f * low));
        float forged = clamp((t - 17) / 9);
        if (forged > 0 && out < 1) {
            turn(0.39f + t * 0.004f, 0, 0);
            put(m, StormcallerModels.CROWN, 0, y, Z, S, -0.2f, -0.2f + 3.4f * smooth(forged), (1 - smooth((t - 22) / 9)) * 0.9f + 0.55f * strike, 0xFFFFE9A8, smooth((t - 78) / 15));
        }
        // eight spikes of living lightning on its lilies, a ruby light between them
        float grow = smooth((t - 24) / 9) * (1 - smooth((t - 74) / 9)), tall = (4.3f + 0.4f * sin(t * 0.8f)) * grow * (1 - 0.75f * strike);
        if (grow > 0.02f) for (int i = 0; i < 8; i++) {
            float a = 0.39f + t * 0.004f + TAU * i / 8, c = sin(a), d = cos(a), foot = y + 2.35f * S, lean = 0.10f * sin(t * 0.33f + i * 2.1f), r = R + 0.12f; int n = m.some(6, 4), beat = (int) (t * 0.5f);
            for (int k = 0; k < 2; k++) {
                for (int j = 0; j <= n; j++) { float f = j / (float) n, e = f * tall, w = (k == 0 ? 0.62f : 0.20f) * (1 - f) * (0.65f + 0.7f * f * (1 - f) * 2) + 0.01f, s = (k == 0 ? 0.10f : 0.17f) * (rnd(i * 9 + j, beat + k) - 0.5f) * 2 * clamp(f * 4) + lean * e * 0.5f; m.point(c * (r + 0.05f * e) + d * s, foot + e, Z + d * (r + 0.05f * e) - c * s, w, k == 0 ? alpha(blend(DEEP, BLUE, 0.4f + 0.6f * f), 0.96f) : WHITE); }
                m.ribbon(k == 0 ? FLAME : RIBBON, false, 1.2f, -t * 0.09f - i * 0.3f);
            }
            m.sprite(SOFT, true, c * r, foot + tall * 0.4f, Z + d * r, 1.5f * grow, 0, alpha(BLUE, 0.5f));
            a += TAU / 16; m.sprite(SOFT, true, sin(a) * (R + 0.35f), y + 0.9f * S, Z + cos(a) * (R + 0.35f), 0.75f * (1 + 0.25f * sin(t * 0.4f + i)), 0, alpha(0xFFFF4A50, 0.8f * grow));
        }
        if (hit >= -0.01f && strike > 0) for (int i = 0; i < 8; i++) {                    // all of them strike at once
            float a = 0.55f + TAU * i / 8, r = i % 2 == 0 ? 4.0f : 2.2f, c = sin(a), d = cos(a); int s = i * 5 + (int) (hit * 0.5f) * 3; bolt(m, s, c * R, 7.2f, Z + d * R, c * r, 0.05f, Z + d * r, 1.1f, 0.075f, i == 3 || i == 6 ? 1 : 0, 1, strike); spot(m, c * r, 0.3f, Z + d * r, 1.1f, strike);
        }
        // a red mantle of light falls out of the ring and lies down round it in folds
        float fall = ease((t - 40) / 11), cloth = t < 80 ? clamp((t - 40) * 2) : 0;
        if (cloth > 0) {
            int n = 34; float pull = fall * (1 - smooth((t - 68) / 12));
            for (int part = 0; part < 2; part++) {
                for (int j = 0; j <= 2 - part; j++) for (int i = 0; i <= n; i++) {
                    float f = part == 1 ? 0.88f + 0.12f * j : j * 0.44f, a = TAU * i / n, fold = sin(a * 10 + 0.5f * sin(t * 0.12f + a * 3)), r = R + 0.20f + (3.5f + 0.30f * fold) * f * pull, h = 1.0f * (1 - f) * (1 - f) + (0.42f + 0.36f * fold) * f * (1.3f - f) * 1.3f * (1 + 0.2f * sin(t * 0.2f - f * 5)) + 0.05f; int tone = Math.min(255, Math.round(255 * (0.66f + 0.34f * fold + 0.25f * cloth * clamp(1 - (t - 40) / 14))));
                    m.node(sin(a) * r, h, Z + cos(a) * r, part == 0 ? 0.504f + 0.242f * Math.abs(i * 0.35f % 2 - 1) : 0.254f + 0.242f * Math.abs(i * 0.35f % 2 - 1), part == 0 ? 0.004f + 0.24f * f : 0.128f + 0.058f * j, 0xFF000000 | tone << 16 | tone << 8 | tone);
                }
                m.net(KIT, false, n + 1);
            }
        }
        burst(m, 3, 5, hit / 16f, 0, Z, R + 0.4f, 4.0f, 1.1f, DUST, SAND, 0.9f);
        // it stands and crackles; rain falls, and at the end it goes back up
        if (hit > 8 && t < 78) for (int i = 0; i < 2; i++) { int s = (int) (t / 3) * 3 + i; float f = frac(t / 3), a = 0.39f + TAU * (s * 3 % 8) / 8, b = a + TAU / 8 * (i == 1 ? 1 : 2), h = 2.6f * S + 2.0f * rnd(s, 3); bolt(m, s, sin(a) * R, h + 1, Z + cos(a) * R, sin(b) * R, h, Z + cos(b) * R, 0.7f, 0.05f, 1, 1, 1 - f * f); }
        rain(m, 26, 40, t, 0, Z, 6.8f, TOP, 0, 0, 0.07f, smooth((t - 46) / 10) * (1 - smooth((t - 74) / 8)) * 0.85f, -1); rain(m, 46, 50, t, 0, Z, R + 0.6f, 8.5f, 0, 0, 0.09f, smooth((t - 76) / 5) * (1 - smooth((t - 89) / 6.5f)), 1);
        there = 1;
    }

    // ------------------------------------------------------------------ Thrown by Hand (74 / 26)
    /** Between moments {tick, a, b, c ...}: slides from row to row. */
    private static float key(float[][] rows, float t, int k) {
        for (int i = 1; i < rows.length; i++) if (t < rows[i][0]) return mix(rows[i - 1][k], rows[i][k], smooth((t - rows[i - 1][0]) / (rows[i][0] - rows[i - 1][0])));
        return rows[rows.length - 1][k];
    }
    // tick, elbow x y z, how far the forearm leans forward, how far the hand is bent on, how the palm is turned (0 = forward, 1 = to the body), how closed the fingers are
    private static final float[][] ARM = {{0, 2.6f, -9.5f, -4.0f, 0.10f, -0.2f, 0, 0.25f}, {9, 2.6f, 0.7f, -4.0f, -0.05f, -0.75f, 0, 0.06f}, {12, 2.6f, 0.7f, -4.0f, -0.05f, -0.70f, 0.2f, 0.12f}, {16, 2.6f, 0.7f, -4.0f, 0.02f, 0, 1, 1}, {21.5f, 2.7f, 0.9f, -4.6f, -0.62f, -0.30f, 1, 1}, {22.5f, 2.7f, 1.0f, -4.5f, -0.62f, -0.30f, 1, 1},
            {25.4f, 2.3f, 2.6f, -2.6f, 1.30f, 0.15f, 1, 0.8f}, {28, 2.2f, 2.3f, -2.2f, 1.62f, 0.30f, 0.9f, 0.10f}, {33, 2.2f, 2.0f, -2.4f, 1.55f, 0.20f, 0.6f, 0.15f}, {45, 2.6f, 0.9f, -3.8f, 0.55f, -0.55f, 0, 0.05f}, {58, 2.6f, 0.5f, -3.9f, 0.42f, -0.75f, 0, 0.12f}, {74, 2.6f, 0.2f, -3.9f, 0.36f, -0.80f, 0, 0.16f}};
    private static float hx, hy, hz;
    private static void giant(MagicMesh m, float t, float scale) {
        float ex = key(ARM, t, 1), ey = key(ARM, t, 2), ez = key(ARM, t, 3), a = key(ARM, t, 4), b = a + key(ARM, t, 5), p = key(ARM, t, 6) * 1.57f, c = key(ARM, t, 7), in = -0.10f - 0.14f * clamp(a);
        float dx = in, dy = cos(a), dz = sin(a), l = len(dx, dy, dz); dx /= l; dy /= l; dz /= l;
        float wx = ex + dx * 5.6f * scale, wy = ey + dy * 5.6f * scale, wz = ez + dz * 5.6f * scale, nx = -sin(p), ny = -sin(a) * cos(p), nz = cos(a) * cos(p);
        bone(dx, dy, dz, nx, ny, nz); cloud(m, FOREARM, wx, wy, wz, scale, t); put(m, StormcallerModels.CUFF, wx, wy, wz, scale, -99, 99, flash * 0.5f, 0xFFFFE9B0, 1 - there);
        bone(in, cos(b), sin(b), -sin(p), -sin(b) * cos(p), cos(b) * cos(p)); cloud(m, PALM, wx, wy, wz, scale, t);
        float Sx = sx, Sy = sy, Sz = sz, Ux = ux, Uy = uy, Uz = uz, Fx = fx, Fy = fy, Fz = fz;
        for (int i = 0; i < 5; i++) {
            float x = i == 4 ? -0.78f : i == 0 ? -0.55f : i == 1 ? -0.18f : i == 2 ? 0.20f : 0.56f, y = i == 4 ? 0.55f : i == 3 ? 1.32f : 1.50f, f0 = i == 4 ? 0.22f : 0.04f, q = c * 1.45f + 0.05f * sin(t * 0.4f + i), size = scale * (i == 1 ? 1.12f : i == 3 ? 0.9f : i == 4 ? 1.05f : 1);
            float px = wx + (Sx * x + Ux * y + Fx * f0) * scale, py = wy + (Sy * x + Uy * y + Fy * f0) * scale, pz = wz + (Sz * x + Uz * y + Fz * f0) * scale, side = i == 4 ? mix(-0.85f, 0.35f, c) : (i - 1.5f) * 0.16f * (1 - c), bend = i == 4 ? 0.35f + 0.75f * c : q;
            for (int j = 0; j < 2; j++) {
                float u = cos(bend), f = sin(bend), vx = Ux * u + Fx * f + Sx * side, vy = Uy * u + Fy * f + Sy * side, vz = Uz * u + Fz * f + Sz * side; bone(vx, vy, vz, Fx * u - Ux * f, Fy * u - Uy * f, Fz * u - Uz * f);
                cloud(m, j == 0 ? FINGER : TIP, px, py, pz, size, t); px += ux * 0.76f * size; py += uy * 0.76f * size; pz += uz * 0.76f * size; bend += i == 4 ? 0.75f * c : q * 1.0f; side *= 0.4f;
            }
        }
        sx = Sx; sy = Sy; sz = Sz; hx = wx + (Ux * 1.62f + Fx * 0.62f) * scale; hy = wy + (Uy * 1.62f + Fy * 0.62f) * scale; hz = wz + (Uz * 1.62f + Fz * 0.62f) * scale;
    }
    /** A spear of lightning: a long body that runs out to both ends, a crooked white heart, short hairs of light. */
    private static void spear(MagicMesh m, int seed, float x, float y, float z, float X, float Y, float Z, float half, float on) {
        if (on <= 0.02f) return;
        for (int k = 0; k < 2; k++) { for (int i = 0; i <= 8; i++) { float f = i / 8f, w = half * (k == 0 ? 3.0f : 1.7f) * (float) Math.pow(Math.max(0, f * (1 - f) * 4), 0.6) * (0.8f + 0.4f * rnd(i, seed)); m.point(mix(x, X, f), mix(y, Y, f), mix(z, Z, f), w + 0.02f, k == 0 ? alpha(blend(DEEP, VIOLET, f), 0.92f * on) : alpha(blend(BLUE, ICE, 0.55f), on)); } m.ribbon(k == 0 ? FLAME : RIBBON, false, 2, -seed * 0.21f); }
        bolt(m, seed, x, y, z, X, Y, Z, half * 1.5f, half * 0.55f, 3, 1, on);
    }
    private static void thrown(MagicMesh m, float t) {
        final float END = 23.4f; float out = clamp((t - 46) / 27), S = 1.35f * (1 - 0.45f * out * out), grow = smooth((t - 14) / 6), hit = t - 25.2f;
        // the great arm rises out of a bank of cloud behind them and does what they do
        there = 1 - out * out; breath = 0.05f; flash = t < 26 ? 0.55f * grow * (0.7f + 0.3f * sin(t * 2.3f)) : 0.5f * clamp(1 - hit / 6);
        if (t > 0) { float g = smooth(t / 6) * (1 - 0.5f * out); for (int i = 0; i < 3; i++) { turn(i * 2.2f, 0, 0); cloud(m, PUFF, 2.7f + (i == 0 ? 0 : i == 1 ? 1.5f : -1.2f), 0.55f, -4.1f + (i == 0 ? 0.5f : -0.7f), (i == 0 ? 2.0f : 1.6f) * g, (i == 0 ? 1.8f : 1.5f) * g, 1.6f * g, t + i * 7); } }
        giant(m, t, S);
        // in the closed fist the bolt grows out of both ends
        int beat = (int) (t * 0.6f);
        if (grow > 0 && t < 25.2f) { float l = 7.0f * grow, k = 5.4f * grow, w = 0.02f * sin(t * 5); spear(m, beat, hx - sx * k, hy - sy * k, hz - sz * k, hx + sx * l, hy + sy * l + w, hz + sz * l, 0.15f + 0.06f * grow, 1); m.sprite(SOFT, true, hx, hy, hz, 2.6f * grow, 0, alpha(BLUE, 0.7f)); m.light(hx, hy, hz, 4, BLUE, grow); }
        // it goes through the whole line, low over the ground, and stays in the ground at the end
        if (hit >= 0) {
            float head = Math.min(1, hit / 1.6f + 0.25f), tail = smooth((hit - 2.5f) / 6), z0 = mix(4.0f, END - 5, tail), z1 = mix(4, END, head), y0 = mix(1.7f, 3.9f, tail), y1 = mix(1.5f, 0.1f, smooth((head - 0.6f) / 0.4f)), on = 1 - smooth((hit - 12) / 14);
            float x0 = 0.35f * (1 - tail);
            if (tail < 1) for (int k = 0; k < 2; k++) { int n = m.some(18, 9); for (int i = 0; i <= n; i++) { float f = i / (float) n, z = mix(z0, z1, f), e = (k == 0 ? 1.35f : 0.75f) * (1 - tail * 0.8f) * clamp(f * 6 + 0.1f) * clamp((1 - f) * 7) * (0.75f + 0.45f * sin(f * 21 - t * 2.4f + k)); m.point(x0 * (1 - f) + 0.16f * sin(f * 13 + t), 1.35f + 0.18f * sin(f * 9 - t * 1.3f), z, e, alpha(k == 0 ? blend(DEEP, VIOLET, f) : BLUE, (k == 0 ? 0.85f : 0.95f) * (1 - tail))); } m.ribbon(FLAME, false, 5, -t * 0.35f); }
            spear(m, 40 + beat, x0, y0, z0, 0, y1, z1, 0.22f, on);
            if (hit > 1) {
                float f = clamp((hit - 1) / 2.5f), g = 1 - smooth((hit - 9) / 14); forks = 1.2f;
                for (int i = 0; i < 6; i++) { float a = 0.4f + TAU * i / 6, up = i % 2 == 0 ? 3.6f : 0.5f, r = 3.4f + 1.1f * (i * 5 % 3); bolt(m, 60 + i * 4 + (int) (hit * 0.4f), 0, 0.3f + 0.3f * i, END, cos(a) * r, 0.1f + up, END + sin(a) * r, 0.9f, 0.075f, 1, f, g); }
                forks = 1; spot(m, 0, 0.7f, END, 2.6f, clamp(1 - (hit - 1) / 9)); burst(m, 14, 21, (hit - 1) / 17f, 0, END, 0.6f, 4.6f, 1.25f, DUST, SAND, 0.95f);
            }
            for (int i = 0; i < 9; i++) { float f = clamp((hit - i * 0.13f) / 17f); spray(m, i, f, (i % 2 == 0 ? 1 : -1) * (0.5f + 1.7f * ease(f)), 0.35f + 0.7f * f, 3.5f + i * 2.1f, 0.85f, DUST, SAND, 0.9f); }
        }
        float ex = key(ARM, t, 1), ey = key(ARM, t, 2), ez = key(ARM, t, 3);
        for (int i = 0; i < 9; i++) { float f = i < 5 ? 0.12f + 0.17f * i : 0.2f + 0.2f * (i - 5), a = i * 2.4f + t * 0.03f, r = 1.25f * S * (1 - 0.45f * f); wisp(m, mix(ex, hx, f) + cos(a) * r, mix(ey, hy, f) + 0.4f * sin(a * 1.7f), mix(ez, hz, f) + sin(a) * r, 1.5f - 0.6f * f, i * 1.3f + t * 0.01f, 0.25f + 0.6f * rnd(i, 3), 0.3f * there * clamp(t / 6)); }
        if (t > 3 && t < 48) for (int i = 0; i < 2; i++) { int q = (int) (t / 4 + i * 0.5f) * 2 + i; float f = frac(t / 4 + i * 0.5f), a = q * 2.1f, r = 1.45f * S; bolt(m, q, mix(ex, hx, 0.08f) + cos(a) * r, mix(ey, hy, 0.08f), mix(ez, hz, 0.08f) + sin(a) * r, mix(ex, hx, 0.62f) + cos(a + 1.3f) * r * 0.62f, mix(ey, hy, 0.62f), mix(ez, hz, 0.62f) + sin(a + 1.3f) * r * 0.62f, 0.5f, 0.05f, 2, clamp(f * 4), 1 - f * f); }
        // the open hand rains away
        rain(m, 60, 70, t, 2.2f, -1.4f, 3.6f, mix(9.4f, 4, out), 0, 0, 0.11f, smooth((t - 44) / 8) * (1 - smooth((t - 66) / 7.5f)), -1);
        there = 1; flash = 0; breath = 0.035f;
    }

    // ------------------------------------------------------------------ Throne of Weather (80 / 28)
    private static final float[] OUT = {3.70f, 3.18f, 2.68f, 2.22f, 1.78f};
    private static float step(float t, int i) { return smooth((t - 1.5f - i * 3) / 5) * (1 - smooth((t - 58) / 17)); }
    private static void throne(MagicMesh m, float t) {
        final float S = 1.3f, H = 0.43f * S; float hit = t - 28, down = smooth((t - 58) / 17), top = 0; int n;
        breath = 0.03f; there = 1 - down * down * down; flash = hit >= 0 ? 0.8f * clamp(1 - hit / 9) : 0.25f * clamp(sin(t * 1.7f) * 2 - 1);
        // cloud swells under the boots: five steps, one out of the other
        for (int i = 0; i < 5; i++) { float g = step(t, i), w = S * (0.45f + 0.55f * smooth((t - 1.5f - i * 3) / 5)) * (1 + 0.10f * sin(PI * smooth((t - 1.5f - i * 3) / 5))); if (g > 0.01f) { turn(0, 0, 0); cloud(m, STEPS[i], 0, top, 0, w, S * g, w, t); } top += H * g; }
        // the high back of cloud, then gold, cushions, canopy
        float back = smooth((t - 13) / 7) * (1 - down), gold = clamp((t - 15) / 8), z = 0.22f; turn(0, 0, 0);
        if (t > 9) put(m, StormcallerModels.RUNNER, 0, top - 5 * H, 0, S, -99, 0.1f + 2.2f * clamp((t - 9) / 8), 0, 0, clamp((t - 56) / 8));
        if (back > 0.01f) { cloud(m, TOWER, 0, top - 0.1f, z, S * (0.6f + 0.4f * back), S * back, S * (0.6f + 0.4f * back), t); if (gold > 0) put(m, StormcallerModels.THRONE, 0, top - 0.02f, z, S, -99, -0.1f + 5.2f * gold, 0.9f * (1 - gold) + 0.25f * flash, 0xFFFFE9A8, clamp((t - 55) / 9)); }
        // the knock: light runs up the gold and out of the throne
        if (hit > -0.01f && hit < 16) { float f = clamp(1 - hit / 9); spot(m, -0.72f, top + 0.15f, 0.75f, 1.3f, f); for (int i = 0; i < 3; i++) { int q = (int) (hit * 0.5f) * 3 + i; float s = i % 2 == 0 ? 1 : -1; bolt(m, q, s * 1.05f * S, top + 0.6f, z + 0.3f, s * (0.55f + 0.5f * rnd(q, 2)) * S, top + (3.2f + 1.5f * rnd(q, 3)) * S, z - 0.4f, 0.5f, 0.055f, 2, clamp(hit * 0.8f), clamp(1 - hit / 15)); } }
        // a carpet of sheet light rolls down the steps on all sides and out over the ground
        if (hit > 0 && hit < 30) {
            float front = 0.9f + 9.4f * (float) Math.pow(clamp(hit / 13), 0.8), foot = 0.4f + 9.0f * smooth((hit - 9) / 19), on = 1 - smooth((hit - 15) / 13); int rings = 6; n = m.some(21, 14);
            for (int layer = 0; layer < 2; layer++) {
                for (int j = 0; j <= rings; j++) for (int i = 0; i <= n; i++) {
                    float f = j / (float) rings, a = TAU * i / n, lap = 0.35f * sin(a * 5 + t * 0.21f) + 0.22f * sin(a * 9 - t * 0.33f), r = mix(foot, front + lap * clamp(hit / 4), f), wave = 0.10f + 0.10f * sin(r * 2.2f - t * 0.9f + a * 3) + (0.75f * layer + 0.15f) * (float) Math.pow(f, 5) * clamp(hit / 3) * (1.05f + 0.4f * sin(a * 7 + t * 0.5f));
                    m.node(sin(a) * r, stairs(r / S, top) + wave, cos(a) * r, layer == 0 ? 0.5f : i * 6f / n, layer == 0 ? 0.5f : r * 0.30f - t * 0.11f, layer == 0 ? alpha(blend(0xFF22309E, 0xFF3C63EA, f), 0.93f * on * clamp(j * 0.8f)) : alpha(blend(0xFF7FA6F8, ICE, f), 0.9f * on * clamp(j * 0.6f)));
                }
                m.net(layer == 0 ? SOFT : FLAME, false, n + 1);
            }
            for (int i = 0; i <= 26; i++) { float a = TAU * i / 26, lap = 0.35f * sin(a * 5 + t * 0.21f) + 0.22f * sin(a * 9 - t * 0.33f), r = front + 0.1f + lap * clamp(hit / 4), h = 1.0f * clamp(hit / 4) * (1 + 0.35f * sin(a * 7 + t * 0.5f)); m.point(sin(a) * r, stairs(r / S, top) + h * 0.75f, cos(a) * r, h, alpha(blend(BLUE, VIOLET, 0.5f + 0.5f * sin(a * 3)), on)); }
            m.blade(FLAME, false, 9, -t * 0.05f, 0, 1, 0);
            for (int i = 0; i < 3; i++) { int q = (int) (t * 0.4f) * 7 + i; float a = TAU * rnd(q, 5), b = a + 0.7f, r0 = Math.max(foot, front * 0.5f), r1 = front; if (r1 > 2.4f) bolt(m, q, sin(a) * r0, stairs(r0 / S, top) + 0.35f, cos(a) * r0, sin(b) * r1, stairs(r1 / S, top) + 0.5f, cos(b) * r1, 0.35f, 0.045f, 1, 1, on); }
            burst(m, 3, 33, (hit - 7) / 16f, 0, 0, 6.2f, 3.6f, 1.0f, ICE, SLATE, 0.8f);
        }
        // they stand up, the throne pours away as rain
        rain(m, 60, 90, t, 0, 0, 3.6f, 7.5f - 4.5f * down, 0, 0, 0.11f, smooth((t - 55) / 6) * (1 - smooth((t - 74) / 5.5f)), -1);
        for (int i = 0; i < 10; i++) { float a = TAU * i / 10, f = clamp((t - 58 - 6 * rnd(i, 8)) / 15f), r = 3.8f + 2.2f * ease(f); spray(m, i, f, cos(a) * r, 0.3f, sin(a) * r, 1.1f, ICE, SLATE, 0.7f); }
        there = 1; flash = 0; breath = 0.035f;
    }
    /** How high the stairs are at this distance from the middle, with the edges rounded as something that flows would. */
    private static float stairs(float r, float top) { float h = 0; for (int i = 0; i < 5; i++) h += 1 - smooth((r - OUT[i] + 0.10f) / 0.22f); return top * h / 5; }

    // ------------------------------------------------------------------ First Strike (42 / 15)
    private static void strike(MagicMesh m, float t) {
        final float Z = 8, S = 2.05f; float hit = t - 14.6f;
        if (hit < 0) {                                                                       // a hair-thin thread feels its way down in steps, a short one rises to meet it
            float down = 0; for (int i = 0; i < 5; i++) down += 0.2f * smooth((t - 0.5f - i * 2.6f) / 1.3f); float on = 0.75f + 0.25f * sin(t * 2.7f); int s = 7;
            forks = 0.8f; bolt(m, s, -1.6f, 16, Z - 1.2f, 0, 2.4f, Z, 1.5f, 0.055f, 5, down, on); forks = 1;
            float X = along(m, down, 0), Y = along(m, down, 1), Q = along(m, down, 2); spot(m, X, Y, Q, 0.75f + 0.25f * sin(t * 1.9f), 0.9f);
            float up = smooth((t - 7) / 6); bolt(m, 12, 0, 0, Z, 0.1f, 2.5f * up, Z, 0.25f, 0.05f, 2, 1, up); m.sprite(SOFT, false, 0, 0.35f, Z, 0.9f * up, 0, alpha(BLUE, 0.8f * up));
            for (int i = 0; i < 7; i++) { float a = i * 2.4f, f = frac(t * 0.13f + i * 0.19f), r = 2.2f * (1 - f); m.point(cos(a) * r, 0.06f, Z + sin(a) * r, 0.05f, alpha(BLUE, 0)); r *= 0.6f; m.point(cos(a + 0.4f) * r, 0.08f, Z + sin(a + 0.4f) * r, 0.09f, alpha(VIOLET, up * f)); r *= 0.4f; m.point(cos(a + 0.9f) * r, 0.1f + 0.5f * f, Z + sin(a + 0.9f) * r, 0.03f, alpha(WHITE, up * f)); m.ribbon(RIBBON, false, 1, 0); }
            return;
        }
        // they touch: one stroke as wide as an arm, its branches fine and bent
        float on = 1 - smooth((hit - 2.2f) / 6), cool = smooth((hit - 3) / 13), out = clamp((t - 30) / 9); int s = hit < 1.2f ? 7 : hit < 2.6f ? 21 : 35;
        if (on > 0) { forks = 1.5f; bolt(m, s, -1.6f, 16, Z - 1.2f, 0, 0.1f, Z, 1.5f, 0.26f * (1 - 0.6f * clamp(hit / 7)), 8, 1, on); forks = 1; spot(m, 0, 0.8f, Z, 3.0f, on); }
        // the sand has melted: a little pool, and a tree of glass that glows, clouds over and breaks
        m.sign(SOFT, false, 0, 0.05f, Z, 0, 1, 0, 3.6f, 0, alpha(INK, 0.6f * (1 - out))); m.sign(SOFT, false, 0, 0.07f, Z, 0, 1, 0, 2.5f * ease(hit / 4), 0, alpha(blend(0xFFFFB648, 0xFF9A3A18, cool), (1 - out) * (1 - 0.6f * cool)));
        float grow = ease(hit / 3.5f), hot = 1 - cool; turn(0.5f, 0, 0);
        put(m, StormcallerModels.CRUST, 0, 0, Z, S * 0.9f * grow, -99, 99, hot * 0.85f, 0xFFFFA23C, out);
        float shake = t > 26 && t < 31 ? 0.03f * sin(t * 9) : 0;
        if (t < 31.5f) { float line = 2.6f * Math.min(grow, 1 - smooth((hit - 4) / 11)); if (hit > 3.5f) put(m, StormcallerModels.GLASS, shake, 0.1f, Z, S, line, 99, 0.3f * hot, 0xFFFFD9A0, 0); put(m, StormcallerModels.MOLTEN, shake, 0.1f, Z, S, -99, line, 0.9f, blend(blend(0xFFC23410, 0xFFFF7A1E, clamp(hot * 1.6f)), 0xFFFFE9A0, clamp(1 - hit / 5)), 0); }       // it cools from the tips down
        m.sprite(SOFT, true, 0, 2.2f, Z, 3.4f, 0, alpha(0xFFFF9A3A, 0.6f * hot * grow));
        for (int i = 0; i < 5; i++) { float f = frac(t * 0.21f + i * 0.37f), a = i * 2.4f + (int) (t * 0.21f + i * 0.37f); if (t > 20 && t < 31) m.sprite(SPARK, false, cos(a) * 0.9f, 1 + 3 * rnd(i + (int) (t * 0.21f), 4), Z + sin(a) * 0.9f, 0.55f * sin(PI * f), a, WHITE); }
        burst(m, 12, 61, hit / 15f, 0, Z, 0.5f, 3.2f, 0.95f, DUST, SAND, 0.9f);
        for (int i = 0; i < 6; i++) spray(m, i, frac(hit / 17f + i * 0.17f) * (hit > i * 2.8f ? 1 : 0), 0.5f * cos(i * 2.4f), 0.6f + 4.2f * frac(hit / 17f + i * 0.17f), Z + 0.5f * sin(i * 2.4f), 0.75f, 0xFFE9F2FF, SLATE, 0.6f * (1 - out));
        float fall = t - 31;
        if (fall > 0) for (int i = 0; i < m.some(34, 14); i++) { float a = i * 2.4f, h = 0.4f + 3.9f * rnd(i, 71), v = 0.03f + 0.10f * rnd(i, 72), r = 0.25f + 0.9f * rnd(i, 73) * h / 3 + v * fall, y = h + 0.05f * fall - 0.055f * fall * fall; float up = Math.max(0.12f, y); turn(a, fall * 0.4f * (y > 0.12f ? 1 : 0) + i, i * 1.7f); put(m, StormcallerModels.SPLINTER, cos(a) * r, up, Z + sin(a) * r, 1.9f + 1.3f * rnd(i, 74), -99, 99, 0.25f, ICE, clamp((fall - 5) / 5)); }
    }

    // ------------------------------------------------------------------ A Cloud Each (50 / 18)
    private static final float[] FOES = {-2.6f, 7.2f, 2.4f, 6.4f, -0.6f, 9.8f, 3.6f, 9.6f};
    private static void clouds(MagicMesh m, float t) {
        int n = m.places < 0 ? 4 : Math.min(4, m.places); float sx0 = 0.80f, sy0 = 1.34f, sz0 = 0.52f;
        breath = 0.07f;
        for (int i = 0; i < n; i++) {
            float x = m.places < 0 ? FOES[i * 2] : m.place[i * 3], y = m.places < 0 ? 0 : m.place[i * 3 + 1], z = m.places < 0 ? FOES[i * 2 + 1] : m.place[i * 3 + 2];
            float leave = smooth((t - 6.5f - i * 0.6f) / 8.5f), when = 17.6f + i * 0.9f, hit = t - when, out = smooth((t - 37 - i) / 9), swell = 1 + 0.28f * smooth((t - 14) / 4) * (1 - clamp(hit / 8)) - 0.15f * clamp(hit / 14);
            float spin = i * 1.57f + t * 0.55f, stir = 0.24f * smooth(t / 5) * (1 - leave), top = 3.95f + 0.14f * sin(t * 0.25f + i * 1.9f);
            float X = mix(sx0 + cos(spin) * stir, x + 0.18f * sin(t * 0.2f + i * 2), leave), Y = mix(sy0 + 0.3f * smooth(t / 5), y + top, leave) + 0.9f * sin(PI * leave), Z = mix(sz0 + sin(spin) * stir, z, leave), size = mix(0.14f + 0.06f * smooth(t / 6), 1.28f * swell, leave) * (1 - 0.75f * out) * smooth((t - 1) / 3);
            if (t < 48.5f && size > 0.02f) {
                flash = hit > -4 && hit < 0 ? 0.55f + 0.45f * sin(t * 4 + i) : hit >= 0 ? 0.9f * clamp(1 - hit / 5) : 0; there = 1 - out * out * out; belly = blend(0xFF161B38, 0xFF0C1024, 0.6f); middle = 0xFF3E4C7E; turn(i * 1.9f, 0, 0);
                cloud(m, leave > 0.5f ? THUNDER : PUFF, X, Y, Z, size, size * 1.02f, size, t + i * 11);
                float w = 0.30f * smooth(t / 4) * (1 - leave); if (w > 0.02f) wisp(m, X, Y - 0.08f, Z, 0.20f, spin, 0.7f, w * 2);
            }
            // thin threads of water, a wet place under them
            float wet = smooth((t - 12.5f - i * 0.6f) / 3) * (1 - smooth((t - 41 - i) / 5));
            if (leave > 0.8f) { rain(m, 12, 100 + i * 9, t * 1.25f, x, z, 1.02f * (1 - 0.4f * out), Y - 0.1f, y, 0, 0.062f, wet, -1); m.sign(SOFT, false, x, y + 0.05f, z, 0, 1, 0, 1.9f, 0, alpha(INK, 0.5f * wet)); }
            // it blinks inside and gives one short stroke
            if (hit >= 0 && hit < 8) { float on = 1 - smooth((hit - 2) / 5); bolt(m, 80 + i * 6 + (hit < 1.4f ? 0 : 1), x + 0.3f, Y + 0.1f, z, x, y + 0.1f, z, 0.62f, 0.095f, 2, 1, on); spot(m, x, y + 0.35f, z, 1.25f, on); }
            if (hit > 0 && hit < 13) for (int k = 0; k < 3; k++) { float a = k * 2.09f + i, f = hit / 13f; spray(m, k + i, f, x + cos(a) * (0.3f + 1.3f * ease(f)), y + 0.3f, z + sin(a) * (0.3f + 1.3f * ease(f)), 0.6f, ICE, SLATE, 0.85f); }
        }
        belly = 0xFF161B38; middle = 0xFF48588F; there = 1; flash = 0; breath = 0.035f;
        if (n == 0) { turn(t * 0.1f, 0, 0); float k = smooth(t / 4) * (1 - smooth((t - 38) / 10)); if (k > 0) cloud(m, PUFF, sx0, sy0 + 0.3f, sz0, 0.24f * k, t); }
    }

    // ------------------------------------------------------------------ Kettledrum March (50 / 8, 15, 22)
    private static final float[] BEAT = {8, 15, 22}, REACH = {3.3f, 5.1f, 6.9f};
    private static void drums(MagicMesh m, float t) {
        final float S = 1.62f; float last = -99, loud = 0; for (int k = 0; k < 3; k++) if (t >= BEAT[k] - 0.1f) { last = BEAT[k]; loud = k; }
        float hit = t - last, give = hit < 9 ? (float) Math.exp(-hit * 0.42f) * cos(hit * 1.5f) : 0;
        for (int i = 0; i < 6; i++) {
            float side = i - 2.5f, late = 0.75f * Math.abs(side), come = smooth((t - 0.8f - late) / 4.5f), go = smooth((t - 32 - 1.6f * i) / 7), on = come * (1 - go), a = PI + side * 0.50f, X = sin(a) * 4.5f, Z = cos(a) * 4.5f + 0.1f, up = 0.55f + 1.05f * cos(side * 0.60f) * cos(side * 0.6f);
            float puff = smooth((t - late) / 3.5f) * (1 - smooth((t - 40 - i) / 5));
            there = 1; flash = hit < 6 ? 0.6f * clamp(1 - hit / 6) : 0; turn(a, 0, 0); cloud(m, PAD, X, up - 0.35f, Z, 1.35f * puff * (1 + 0.25f * sin(PI * come)), 0.95f * puff * (1 + 0.4f * sin(PI * come) + 0.4f * sin(PI * go)), 1.25f * puff, t + i * 13);
            if (on < 0.03f) continue;
            float y = up + 0.25f * (on - 1) * 4 - 0.16f * give * (1 + 0.4f * loud), size = S * (0.55f + 0.45f * on); turn(a + PI, -0.30f, 0.05f * give * (i % 2 == 0 ? 1 : -1));
            put(m, StormcallerModels.DRUM, X, y, Z, size, -99, 99, 0.25f * clamp(give), 0xFFBFD6FF, 0);
            if (hit < 7) {                                                                       // the skin gives and throws; blue light runs round the rim
                float o = 1 - hit / 7, h = 0.93f * size, cx = X + ux * h, cy = y + uy * h, cz = Z + uz * h, w = size * 0.15f * o * (1 + 0.3f * loud);
                m.sign(SOFT, false, cx + ux * 0.05f, cy + uy * 0.05f, cz + uz * 0.05f, ux, uy, uz, size * 0.72f, 0, alpha(BLUE, 0.8f * o));
                for (int j = 0; j <= 8; j++) { float b = TAU * j / 8 + t * 0.5f, r = size * 0.72f; m.point(cx + (sx * cos(b) + fx * sin(b)) * r, cy + (sy * cos(b) + fy * sin(b)) * r + 0.45f * w, cz + (sz * cos(b) + fz * sin(b)) * r, w * (0.6f + 0.6f * rnd(j % 8, (int) t + i)), alpha(blend(DEEP, BLUE, rnd(j % 8, (int) t)), o)); }
                m.ribbon(FLAME, false, 3, -t * 0.4f - i);
                if ((i + (int) loud) % 2 == 0) bolt(m, i * 7 + (int) t, cx, cy, cz, cx + ux * 1.7f * o, cy + uy * 1.7f + 0.2f, cz + uz * 1.7f * o, 0.4f, 0.05f, 1, 1, o);
            }
        }
        flash = 0; there = 1;
        // walls of pressed air: each rolls further out than the one before
        for (int k = 0; k < 3; k++) {
            float f = (t - BEAT[k] + 0.2f) / (12 + 2 * k); if (f <= 0 || f >= 1) continue;
            float r = 0.9f + REACH[k] * ease(f * 1.25f), h = (1.15f + 0.35f * k) * smooth(f * 5) * (1 - 0.5f * f), o = smooth(f * 7) * (1 - smooth((f - 0.45f) / 0.55f)); int n = m.some(20, 14);
            for (int layer = 0; layer < 2; layer++) {                                          // a low wave of air full of dust: a dull body, a torn bright skin that rolls over it
                for (int j = 0; j <= 3; j++) for (int i = 0; i <= n; i++) {
                    float a = TAU * i / n, v = j / 3f, gust = 0.72f + 0.30f * sin(a * 5 + k * 2 + t * 0.12f) + 0.22f * sin(a * 8 - t * 0.23f + k), bulge = r + layer * 0.06f + 0.95f * h * sin(v * 2.5f) - 0.15f * h * v, y = h * v * (1.0f + 0.25f * layer) * gust + 0.03f;
                    m.node(sin(a) * bulge, y, cos(a) * bulge, layer == 0 ? 0.5f : i * 6f / n, layer == 0 ? 0.5f : v * 0.75f + t * 0.10f, layer == 0 ? alpha(j == 0 ? SAND : j == 1 ? 0xFF9A9486 : 0xFF9DB4E0, (j == 0 ? 0.75f : j == 1 ? 0.8f : j == 2 ? 0.5f : 0) * o) : alpha(j == 0 ? SAND : j == 1 ? 0xFFD8CBAE : 0xFFE6EEFF, (j == 3 ? 0.12f : j == 0 ? 0.55f : 0.72f) * o));
                }
                m.net(layer == 0 ? SOFT : FLAME, false, n + 1);
            }
            burst(m, 5 + k, 15 + k * 5, f, 0, 0, 0.9f, REACH[k] - 0.1f, 0.75f + 0.12f * k, DUST, SAND, 0.95f * o);
        }
    }

    // ------------------------------------------------------------------ Gilded Cage (54 / 14)
    private static final float[] BY0 = {4.02f, 3.92f, 3.62f, 3.12f, 2.45f, 1.2f, 0.14f}, BR = {0.16f, 0.52f, 1.02f, 1.44f, 1.62f, 1.64f, 1.60f};
    private static void cage(MagicMesh m, float t) {
        final float S = 1.36f; float hit = t - 13.8f, fold = smooth((t - 43) / 7), off = smooth((t - 48) / 5.5f), y = 6.5f * (1 - ease(t / 5.5f)) + 4.5f * off * off, sway = 0.05f * sin(t * 0.35f) * clamp(1 - t / 9), top = y + 5.05f * S, high = 5.05f * S + 2.1f;
        // the cloud it comes out of, the cord
        float in = smooth(t / 4) * (1 - smooth((t - 49) / 4.5f)); flash = hit > -2 && hit < 0 ? 0.9f : 0.8f * clamp(1 - hit / 8) * (hit >= 0 ? 1 : 0); turn(0.6f, 0, 0); cloud(m, THUNDER, 0, high, 0, 1.75f * in, 1.45f * in, 1.6f * in, t);
        if (top < high + 0.4f) { for (int j = 0; j <= 4; j++) { float f = j / 4f; m.point(sway * 3 * (1 - f), mix(top - 0.05f, high + 0.4f, f), 0, 0.075f, 0xFF7A4A12); } m.ribbon(SOFT, false, 1, 0); for (int j = 0; j <= 4; j++) { float f = j / 4f; m.point(sway * 3 * (1 - f), mix(top - 0.05f, high + 0.4f, f), 0, 0.05f, GOLD); } m.ribbon(RIBBON, false, 1, 0); }
        float hot = hit >= 0 ? 0.55f * clamp(1 - hit / 9) : 0; int glow = 0xFFDDE8FF;
        turn(0, 0, sway); if (off < 0.98f) put(m, StormcallerModels.ROOF, 0, y, 0, S, -99, 99, hot, glow, 0);
        // the bars run down one after another and bend out, then the rings close round them
        for (int i = 1; i < 12; i++) { float run = smooth((t - 4.5f - 0.42f * ((i * 5) % 12)) / 4.2f) * (1 - fold), a = TAU * i / 12; if (run < 0.02f) continue; turn(a, 0, 0); put(m, StormcallerModels.BAR, 0, y, 0, S, 4.05f * (1 - run), 99, hot, glow, 0); }
        float rings = smooth((t - 9.5f) / 3) * (1 - smooth((t - 42) / 4)); turn(0, 0, 0);
        if (rings > 0.02f) { put(m, StormcallerModels.BELT, 0, (1 - rings) * 1.5f * S, 0, S, -99, 99, hot, glow, 1 - rings); put(m, StormcallerModels.FOOT, 0, 0, 0, S * (0.8f + 0.2f * rings), -99, 0.6f * rings, hot, glow, 0); }
        float door = smooth((t - 10.5f) / 3) * (1 - smooth((t - 45) / 4)), open = 1.9f * smooth((t - 39.5f) / 4); if (door > 0.02f) { turn(open, 0, 0); put(m, StormcallerModels.DOOR, -0.42f * S + sx * 0.42f * S, 0, 1.62f * S + sz * 0.42f * S, S, 2.1f * (1 - door), 99, hot, glow, 0); }
        float bird = smooth((t - 9) / 4) * (1 - fold); if (bird > 0.05f) { float w = 0.32f * sin(t * 0.32f); turn(0, w, 0); put(m, StormcallerModels.SWING, -ux * 1.3f * S * 0.8f, y + 3.86f * S - uy * 1.3f * S * 0.8f, -uz * 1.3f * S * 0.8f, S * 0.8f, 1.3f * (1 - bird), 99, 0, 0, 0); }
        // the stroke goes into the top and runs down the bars in thin veins, into the ground; inside it stays calm
        if (hit >= 0 && t < 42) {
            float on = 1 - smooth((hit - 2) / 5); bolt(m, 11 + (int) (hit * 0.7f), 0.2f, high + 0.2f, 0, 0, 5.0f * S, 0, 0.45f, 0.13f, 4, 1, on); spot(m, 0, 4.8f * S, 0, 1.5f, on);
            for (int i = 0; i < 12; i++) {
                float again = hit < 10 ? hit : (hit * 1.0f + i * 5 % 12) % 13, head = again / 5f, a = TAU * i / 12, c = sin(a), d = cos(a), o = hit < 10 ? 1 : 0.8f; if (i == 0 || head > 1.7f) continue;
                for (int k = 0; k < 2; k++) { for (int j = 0; j < 7; j++) { float f = j / 6f, e = o * clamp((head - f) * 5) * clamp(1 - (head - f - 0.25f) * 1.8f), r = (BR[j] + 0.09f) * S, w = 0.05f * (rnd(j + i, (int) t) - 0.5f) * 2; m.point(c * r + d * w, BY0[j] * S, d * r - c * w, (k == 0 ? 0.15f : 0.05f) * (0.7f + 0.6f * rnd(j, i + (int) t)), k == 0 ? alpha(BLUE, e) : alpha(WHITE, e)); } m.ribbon(RIBBON, false, 2, 0); }
                float g = clamp((head - 0.95f) * 2) * clamp((1.7f - head) * 3) * o; if (g > 0 && hit < 10 && i % 2 == 0) { float q = 1.75f * S; bolt(m, i * 3 + (int) (hit * 0.5f), c * q, 0.12f, d * q, c * (q + 1.5f), 0.08f, d * (q + 1.5f), 0.35f, 0.04f, 0, 1, g); }
            }
            burst(m, 10, 88, (hit - 3) / 14f, 0, 0, 1.8f * S, 1.3f, 0.75f, DUST, SAND, 0.85f);
        }
        flash = 0;
    }

    // ------------------------------------------------------------------ Cloud Carriage (36 / 8)
    private static void horse(MagicMesh m, float x, float y, float z, float S, float t, float beat, float on) {
        if (on <= 0.02f) return;
        float gallop = clamp((t - 6) / 2) * 0.55f + 0.45f, bob = 0.10f * sin(beat) * gallop; y += bob * S; turn(0, 0.07f * sin(beat + 0.9f) * gallop, 0);
        float Sx = sx, Sy = sy, Sz = sz, Ux = ux, Uy = uy, Uz = uz, Fx = fx, Fy = fy, Fz = fz;
        cloud(m, HORSE, x, y, z, S, t); if (on > 0.5f) put(m, StormcallerModels.HARNESS, x, y, z, S, -99, 99, 0, 0, clamp(2 - on * 2));
        // a mane and a tail of light stream back
        for (int k = 0; k < 2; k++) {
            for (int j = 0; j <= 3; j++) for (int i = 0; i <= 3; i++) { float f = i / 3f, b = j / 3f, h = mix(1.36f, 0.34f, f), d = mix(1.06f, 0.42f, f), l = b * (0.62f + 0.35f * sin(f * 3)) * (0.7f + 0.3f * gallop), w = 0.16f * b * sin(b * 4 - t * 1.1f + f * 3 + x) , q = (k == 0 ? 0.07f : -0.07f) + w, v = h + 0.05f + 0.28f * b - 0.16f * b * b * 2 + 0.10f * b * sin(b * 5 - t * 1.3f + f * 5), e = d - 0.05f - l; m.node(x + (Sx * q + Ux * v + Fx * e) * S, y + (Sy * q + Uy * v + Fy * e) * S, z + (Sz * q + Uz * v + Fz * e) * S, 0.08f + 0.84f * f, 0.5f * b - t * 0.10f, alpha(j == 0 ? ICE : j < 2 ? blend(0xFF6F97FF, BLUE, b) : VIOLET, on * (1 - 0.75f * b * b))); }
            m.net(k == 0 ? STREAK : FLAME, false, 4);
        }
        for (int k = 0; k < 1; k++) { for (int i = 0; i <= 5; i++) { float f = i / 5f, e = -0.95f - 1.15f * f * gallop - 0.2f * f, v = 0.24f + 0.16f * sin(f * 3) - (1 - gallop) * f * 0.6f + 0.09f * f * sin(t * 1.1f - f * 5), q = 0.14f * f * sin(t * 0.8f - f * 4); m.point(x + (Sx * q + Ux * v + Fx * e) * S, y + (Sy * q + Uy * v + Fy * e) * S, z + (Sz * q + Uz * v + Fz * e) * S, (k == 0 ? 0.27f : 0.13f) * (0.45f + 1.1f * sin(PI * Math.min(1, f * 0.8f + 0.1f))) * S, alpha(k == 0 ? blend(BLUE, VIOLET, f) : ICE, on * (1 - 0.6f * f * f))); } m.ribbon(FLAME, false, 1, -t * 0.12f); }
        for (int i = 0; i < 2; i++) wisp(m, x + 0.1f * sin(t + i), 0.45f, z + (i == 0 ? 0.5f : -1.0f) * S - 0.3f * frac(t * 0.3f), 0.75f + 0.15f * sin(t * 0.9f + i * 2), t * 0.1f + i, 0.75f, 0.5f * on);
        // four legs, front and back pairs one after the other
        for (int i = 0; i < 4; i++) {
            float side = i % 2 == 0 ? 1 : -1, front = i < 2 ? 1 : -1, ph = beat + (front > 0 ? 0 : 2.3f) + (side > 0 ? 0 : 0.7f), swing = 0.85f * sin(ph) * gallop, knee = (0.25f + 0.85f * Math.max(0, cos(ph))) * gallop * (front > 0 ? -1 : 1);
            float jx = x + (Sx * side * 0.19f + Ux * -0.16f + Fx * front * 0.64f) * S, jy = y + (Sy * side * 0.19f + Uy * -0.16f + Fy * front * 0.64f) * S, jz = z + (Sz * side * 0.19f + Uz * -0.16f + Fz * front * 0.64f) * S;
            turn(0, swing, 0); cloud(m, THIGH, jx, jy, jz, S, t); jx -= ux * 0.50f * S; jy -= uy * 0.50f * S; jz -= uz * 0.50f * S; turn(0, swing + knee * (front > 0 ? 1 : 0.8f), 0); cloud(m, SHIN, jx, jy, jz, S, t);
        }
    }
    private static void carriage(MagicMesh m, float t) {
        final float S = 1.25f, H = 1.32f; float run = Math.max(0, t - 23), away = 0.05f * run * run + 0.12f * run, out = smooth((t - 25) / 9), come = ease(t / 7.5f), built = clamp((t - 2) / 5.5f), fast = smooth((t - 6.5f) / 2);
        belly = 0xFF0B0F24; middle = 0xFF29346A; crown = 0xFFD6E2FF; breath = 0.045f; there = clamp(t / 2.5f) * (1 - out);
        float beat = t * 1.25f;
        for (int i = -1; i < 2; i += 2) horse(m, i * mix(1.9f, 0.74f, come), 1.15f * H, mix(-7.5f, 3.75f, come) + away, H, t, beat + (i > 0 ? 0.9f : 0), there);
        float y = 0.14f + 0.05f * sin(t * 1.7f) * fast, z = 0.05f + away;
        turn(0, 0.02f * sin(t * 1.3f) * fast, 0); if (out < 0.98f && built > 0) put(m, StormcallerModels.CARRIAGE, 0, y, z, S, -99, 2.6f * built, 0.7f * (1 - built), 0xFFFFE6A0, out);
        for (int i = -1; i < 2; i += 2) { turn(0, 0, 0); float a = t * 0.9f, c = cos(a), d = sin(a); uy = c; uz = d; ux = 0; fy = -d; fz = c; sx = 1; sy = sz = 0; if (built > 0.2f && out < 0.98f) put(m, StormcallerModels.WHEEL, i * 0.93f * S, 0.70f * S + 0.02f, z - 0.15f * S, S, -99, 99, 0, 0, out); }
        // cloud wells up round the knees, then stays behind them as a bank that thins out
        for (int i = 0; i < 4; i++) { float f = i < 4 && t < 9 ? clamp((t - i * 0.4f) / 9) : frac((t - 8) * 0.085f + i * 0.25f) * (t > 8 + i ? 1 : 0), side = i % 2 == 0 ? 1 : -1; float Z = t < 9 ? -0.6f + i * 0.5f : z - 0.4f - 6.5f * f; spray(m, i, f, side * (0.45f + 1.2f * f), 0.45f + 0.8f * f, Z, 1.05f + 0.5f * f, 0xFFB9C8F0, SLATE, 0.9f * (1 - out)); }
        // sparks and two burning tracks under the wheels
        float trail = fast * (1 - smooth((t - 27) / 7));
        if (trail > 0.02f) for (int i = -1; i < 2; i += 2) {
            float X = i * 0.93f * S, Z = z - 0.15f * S;
            for (int k = 0; k < 2; k++) { for (int j = 0; j <= 5; j++) { float f = j / 5f; m.point(X + 0.10f * sin(j * 2.3f + (int) (t * 0.7f) * 1.7f) * f * 3, 0.14f + 0.22f * (k == 0 ? 1 : 0.5f) * (0.5f + 0.5f * sin(j * 1.9f - t)), Z - 7.5f * f, (k == 0 ? 0.42f : 0.11f) * (1 - 0.7f * f), alpha(k == 0 ? blend(BLUE, VIOLET, f) : ICE, trail * (1 - f * f))); } m.ribbon(k == 0 ? FLAME : RIBBON, false, 3, -t * 0.3f); }
            for (int j = 0; j < 3; j++) { float f = frac(t * 0.24f + j * 0.2f), a = rnd(j + (int) (t * 0.24f + j * 0.2f) * 5, 3); m.sprite(SPARK, false, X + i * 0.6f * f * a, 0.12f + 1.5f * f * (1 - f) * (0.5f + a), Z - 0.3f - 2.4f * f, 0.34f * (1 - f), a * 6, alpha(a > 0.5f ? GOLD : ICE, trail)); }
        }
        // the reins
        float hold = smooth((t - 6) / 2) * (1 - smooth((t - 22) / 1.5f)); if (hold > 0.05f) for (int i = -1; i < 2; i += 2) { float ex = i * 0.74f + 0.16f * H * -i, ey = (1.15f + 0.92f) * H + 0.13f * sin(beat + (i > 0 ? 0.9f : 0)), ez = 3.75f + away + 1.34f * H; for (int j = 0; j <= 6; j++) { float f = j / 6f; m.point(mix(0.45f, ex, f), mix(2.16f, ey, f) - 0.35f * sin(PI * f) * (1 + 0.3f * sin(t)), mix(0.55f, ez, f), 0.045f, alpha(0xFF6A1420, hold)); } m.ribbon(SOFT, false, 1, 0); }
        rain(m, 9, 120, t, 0, z + 2.5f, 2.6f, 2.8f, 0, 0, 0.08f, smooth((t - 25) / 3) * (1 - smooth((t - 32) / 3.5f)), -1);
        belly = 0xFF161B38; middle = 0xFF48588F; crown = 0xFFF6F9FF; there = 1; breath = 0.035f;
    }

    // ------------------------------------------------------------------ The Weathercock Turns (60 / 17)
    private static final float[][] VANE = {{0, 0.4f}, {11, 0.4f}, {13.5f, -0.1f}, {18, 1.75f}, {25, 1.65f}, {27, 1.45f}, {32, 10.9f}, {38, 10.7f}, {39.5f, 11.0f}, {43.5f, 6.5f}, {49, 6.45f}};
    private static final float[] FROM = {1.7f, 4.45f, 0.2f}, BLOW = {14.5f, 28, 40.5f};
    private static void weathercock(MagicMesh m, float t) {
        final float Z = 8, S = 1.55f; float rise = ease(t / 6.5f), fall = clamp((t - 51.5f) / 6.5f), tip = 1.35f * fall * fall, sink = 1.9f * (1 - rise) + 2.6f * smooth((t - 54.5f) / 5), shake = 0.05f * sin(t * 4) * clamp(1 - Math.abs(t - 3) / 3.5f), gone = clamp((t - 55) / 4.5f);
        // the ridge breaks the ground, the rod with the four winds stands up on it
        turn(0.35f, 0, tip * 0.5f); put(m, StormcallerModels.RIDGE, shake, -sink * 0.85f * S, Z, S, -99, 99, 0, 0, gone);
        for (int i = 0; i < 10; i++) { float a = TAU * i / 10 + 0.3f, f = clamp((t - 0.3f * (i % 3)) / 13f); spray(m, i, f, cos(a) * (2.4f + 1.5f * ease(f)), 0.35f + 0.4f * f, Z + sin(a) * (1.9f + 1.4f * ease(f)), 0.95f, DUST, SAND, 0.95f); }
        float up = ease((t - 4.5f) / 5), base = -sink * 0.85f * S + 0.92f * S; turn(0.25f, 0, tip); float Ux = ux, Uy = uy, Uz = uz;
        if (up > 0 && gone < 1) put(m, StormcallerModels.ROD, 0, base - 2.4f * S * (1 - up), Z, S, 2.4f * (1 - up), 99, 0, 0, gone);
        float cock = smooth((t - 8) / 3.5f), size = S * 1.18f, h = 2.33f * S * up, cx = Ux * h, cy = base - 2.4f * S * (1 - up) + 2.33f * S, cz = Z + Uz * h; if (up >= 1) cy = base + Uy * h;
        float yaw = key(VANE, t, 1) + 0.05f * sin(t * 1.1f), speed = Math.abs(key(VANE, t + 0.5f, 1) - key(VANE, t - 0.5f, 1)), crow = smooth((t - 45) / 2.5f) * (1 - smooth((t - 50) / 2));
        if (cock > 0.02f && gone < 1) { bone(Ux, Uy, Uz, sin(yaw), 0, cos(yaw)); float n = -0.30f * crow, c = cos(n), d = sin(n), ax = ux * c - fx * -d, ay = uy * c - fy * -d, az = uz * c - fz * -d; bone(ax, ay, az, fx, fy, fz); put(m, StormcallerModels.COCK, cx, cy, cz, size * (0.3f + 0.7f * cock) * (1 + 0.05f * crow * sin(t * 5)), -99, 99, 0.8f * (1 - cock) + 0.35f * crow, 0xFFFFF0B0, gone); }
        if (speed > 0.25f) for (int k = 0; k < 3; k++) { float r = 1.5f + 0.35f * k, a0 = yaw + 1.57f * k; for (int j = 0; j <= 8; j++) { float f = j / 8f, a = a0 - f * 2.3f; m.point(cx + sin(a) * r, cy + 0.7f + 0.75f * k, cz + cos(a) * r, 0.13f * (1 - f) + 0.01f, alpha(blend(GOLD, 0xFFB87818, f), 0.9f * (1 - f) * clamp(speed))); } m.ribbon(RIBBON, false, 1, 0); }       // how fast it goes round
        if (crow > 0.02f) for (int k = 0; k < 3; k++) { float f = frac(t * 0.28f + k * 0.33f), r = 0.4f + 1.9f * f, bx = cx + sin(yaw) * (1.1f + r * 0.6f), by = cy + 2.6f + r * 0.5f, bz = cz + cos(yaw) * (1.1f + r * 0.6f); for (int j = 0; j <= 6; j++) { float a = (j / 6f - 0.5f) * 1.9f; m.point(bx + cos(yaw) * r * sin(a), by + r * 0.55f * cos(a) - 0.4f, bz - sin(yaw) * r * sin(a), 0.11f * (1 - f) + 0.02f, alpha(GOLD, crow * (1 - f))); } m.ribbon(RIBBON, false, 1, 0); }
        // with every turn rain sheets and leaves sweep over the place from another side
        for (int k = 0; k < 3; k++) {
            float f = (t - BLOW[k]) / 12f; if (f <= 0 || f >= 1) continue;
            float wx = -sin(FROM[k]), wz = -cos(FROM[k]), px = -wz, pz = wx, on = smooth(f * 6) * (1 - smooth((f - 0.72f) / 0.28f)); int n = 9;
            for (int c = 0; c < 3; c++) {
                float d = mix(-6.6f, 6.4f, clamp(ease(f * 0.9f) * 1.15f - c * 0.13f)), wide = 5.6f - 0.4f * c;
                for (int j = 0; j <= 4; j++) for (int i = 0; i <= n; i++) { float v = j / 4f, u = i / (float) n * 2 - 1, fold = 0.5f * sin(u * 5 + t * 0.35f + c * 2), q = d + fold - 1.1f * u * u - 3.0f * v + 0.6f * v * v, e = on * clamp((1 - Math.abs(u)) * 4) * (j == 4 ? 0 : j == 3 ? 0.55f : j == 0 ? 0.25f : 0.85f); m.node(wx * q + px * u * wide, 0.05f + (5.4f + 1.1f * sin(u * 4 + c * 2.1f)) * v, Z + wz * q + pz * u * wide, 0.5f + u * 3.6f + c * 0.3f, v * 0.8f + t * 0.2f, alpha(blend(c == 1 ? BLUE : WATER, ICE, 0.10f + 0.30f * (0.5f + 0.5f * sin(u * 9 + c))), e)); }
                m.net(STREAK, false, n + 1);
            }
            int leaves = m.some(15, 7);
            for (int i = 0; i < leaves; i++) { float g = clamp(f * 1.25f - 0.25f * rnd(i, 9 + k)), q = mix(-6.5f, 7.0f, g), u = (rnd(i, 19 + k) * 2 - 1) * 4.6f, y = 0.5f + 4.2f * rnd(i, 29 + k) + 0.8f * sin(g * 9 + i), e = clamp(g * 8) * clamp((1 - g) * 5), a = t * (0.3f + 0.3f * rnd(i, 39)) + i, half = 0.62f * e; int col = i % 3 == 0 ? 0xFFC8501E : i % 3 == 1 ? 0xFFE0A52C : 0xFF7C8E2E; float X = wx * q + px * u, Q = Z + wz * q + pz * u; float ca = cos(a), sa = sin(a), dx = wx * ca, dy = sa, dz = wz * ca, tilt = 0.45f + 0.55f * Math.abs(cos(a * 1.7f)); m.point(X - dx * half, y - dy * half, Q - dz * half, 0.02f, col); m.point(X, y + 0.06f, Q, half * 0.70f * tilt, col); m.point(X + dx * half, y + dy * half, Q + dz * half, 0.02f, blend(col, INK, 0.4f)); m.ribbon(LICK, false, 1, 0); }
            for (int i = 0; i < 6; i++) { float g = frac(f * 2.3f + i * 0.17f), q = mix(-6.0f, 5.6f, clamp(ease(f * 0.9f) * 1.1f)) - 1.5f + 1.2f * g, u = (i / 5f * 2 - 1) * 4.4f; spray(m, i, g, wx * q + px * u, 0.3f, Z + wz * q + pz * u, 0.75f, ICE, SLATE, 0.8f * on); }
        }
    }

    // ------------------------------------------------------------------ Kite and Key (46 / 18)
    private static void kite(MagicMesh m, float t) {
        final float S = 2.1f; float climb = ease((t - 0.5f) / 11), hit = t - 15.6f, burn = clamp((t - 24) / 17), jerk = hit >= 0 && hit < 7 ? 0.35f * sin(hit * 2.6f) * (1 - hit / 7) : 0;
        float hx0 = 0.62f, hy0 = 1.72f, hz0 = 0.5f, kx = mix(0.6f, 0.9f + 0.7f * sin(t * 0.16f), climb), ky = mix(1.7f, 7.4f, climb) + 0.35f * sin(t * 0.23f) + jerk - 3.2f * burn * burn, kz = mix(0.8f, 16.2f, climb), big = S * (0.25f + 0.75f * smooth((t - 0.5f) / 7)), sag = 1.5f * climb * (1 + 0.15f * sin(t * 0.3f)) + 0.9f * burn;
        // the light hops along the whole line in soft arcs, from one to the next
        for (int i = 0; i < 5; i++) {
            float f = clamp((hit - 1.9f - i * 0.42f) / 0.8f), z0 = 1.9f + i * 4.05f, e = 1 - smooth((hit - 7 - i * 0.7f) / 9), side = i % 2 == 0 ? 0.8f : -0.8f, tall = 2.3f + 0.35f * sin(t * 0.8f + i * 2); if (f <= 0.25f || e <= 0.02f) continue;
            for (int k = 0; k < 3; k++) { for (int j = 0; j <= 9; j++) { float g = j / 9f; if (g > f) break; float w = (k == 0 ? 0.62f : k == 1 ? 0.36f : 0.13f) * (0.45f + 0.75f * sin(PI * g)) * (0.85f + 0.25f * sin(g * 14 - t * 2)); m.point(side * sin(PI * g) + 0.10f * sin(g * 11 + t * 1.6f + k), 0.12f + tall * (4 * g * (1 - g)) * (0.9f + 0.1f * k), z0 + 4.05f * g, w, alpha(k == 0 ? blend(DEEP, VIOLET, g) : k == 1 ? 0xFF6D98FF : WHITE, e * (k == 0 ? 0.8f : 1))); } m.ribbon(k == 0 ? FLAME : RIBBON, false, 2, -t * 0.3f + i); }
            if (f >= 1) { spot(m, 0, 0.3f, z0 + 4.05f, 1.15f, clamp(1 - (hit - 2.7f - i * 0.42f) / 7)); for (int j = 0; j < 2; j++) spray(m, i * 2 + j, (hit - 2.7f - i * 0.42f) / 14f, (j == 0 ? 1 : -1) * (0.4f + 0.09f * hit), 0.35f, z0 + 4.05f, 0.75f, DUST, SAND, 0.85f); }
        }
        // red silk with a gold sun; it leans on the wind and looks back at them
        float yaw = PI - 0.62f + 0.16f * sin(t * 0.21f); turn(yaw, -0.42f + 0.08f * sin(t * 0.3f), 0.14f * sin(t * 0.26f) + jerk); float Ux = ux, Uy = uy, Uz = uz, bx = kx - ux * 1.25f * big, by = ky - uy * 1.25f * big, bz = kz - uz * 1.25f * big;
        float edge = -1.35f + 2.5f * clamp((t - 30) / 11);
        if (t > 0.5f && edge < 1.1f) put(m, StormcallerModels.KITE, kx, ky, kz, big, burn > 0 ? edge : -99, 99, hit >= 0 ? 0.85f * clamp(1 - hit / 6) : 0, 0xFFE8F0FF, 0);
        // the tail, seven bows on a cord, burns first
        float lost = 8 * clamp((t - 23) / 8); int cord = 14; float ox = bx, oy = by, oz = bz;
        for (int j = 0; j <= cord; j++) { float f = j / (float) cord, l = 4.6f * f * (big / S), w = 0.55f * f * sin(f * 6 - t * 0.42f), X = bx + w, Y = by - l * 0.80f + 0.35f * f * sin(f * 5 - t * 0.3f), Q = bz + l * 0.55f; m.point(X, Y, Q, 0.05f, (1 - f) * 8 < lost - 0.2f ? 0 : 0xFF5A1018); }
        if (lost < 7.9f) m.ribbon(SOFT, false, 1, 0);
        for (int i = 0; i < 7; i++) { float f = (i + 1) / 7f, l = 4.6f * f * (big / S), w = 0.55f * f * sin(f * 6 - t * 0.42f), X = bx + w, Y = by - l * 0.80f + 0.35f * f * sin(f * 5 - t * 0.3f), Q = bz + l * 0.55f, dead = lost - (6 - i); if (dead < 1) { turn(yaw + 0.5f * sin(t * 0.4f + i), 0, 0.5f * sin(t * 0.33f + i * 1.3f)); put(m, StormcallerModels.BOW, X, Y, Q, big * 0.78f * (1 - 0.6f * clamp(dead)), -99, 99, (lost > 0 ? clamp(dead + 0.6f) : 0) * 0.9f, 0xFFFFA030, 0); } if (lost > 0 && dead > -0.8f && dead < 1.6f) flame(m, X, Y, Q, 0.62f * (1 - Math.abs(dead - 0.4f) / 1.2f), t + i); }
        if (burn > 0 && edge < 1.15f && t > 29) for (int i = 0; i < 5; i++) { float w = (i / 4f - 0.5f) * 1.7f * (edge < 0.3f ? clamp((edge + 1.35f) / 1.6f) : clamp((1.1f - edge) / 0.8f)); turn(yaw, 0, 0); flame(m, kx + Ux * edge * big + sx * w * big, ky + Uy * edge * big, kz + Uz * edge * big + sz * w * big, 0.85f + 0.2f * sin(t * 1.7f + i), t + i * 3); }
        for (int i = 0; i < 6; i++) { float f = frac(t * 0.09f + i * 0.17f); if (burn > 0.05f && t < 43) m.sprite(SPARK, false, kx + 1.2f * sin(i * 2.4f + f * 3), ky - 2.5f * f, kz + 1.2f * cos(i * 2.4f), 0.22f * (1 - f), i, alpha(0xFFFF9A2E, 1 - f)); }
        // the string sags from the hand to the kite; the key swings on it
        float slack = 1 - smooth((t - 33) / 5); int n = 16;
        if (slack > 0.02f) for (int k = 0; k < 2; k++) { for (int j = 0; j <= n; j++) { float f = j / (float) n; m.point(mix(hx0, kx, f), mix(hy0, ky, f) - sag * sin(PI * f), mix(hz0, kz, f), k == 0 ? 0.085f : 0.045f, alpha(k == 0 ? 0xFF2A1C10 : 0xFFF2E2B8, slack)); } m.ribbon(RIBBON, false, 1, 0); }
        float kf = 0.40f, px = mix(hx0, kx, kf), py = mix(hy0, ky, kf) - sag * sin(PI * kf), pz = mix(hz0, kz, kf), show = smooth((t - 3) / 5) * slack, swing = 0.32f * sin(t * 0.38f) + (hit > 0 ? 0.6f * sin(hit * 0.9f) * clamp(1 - hit / 14) : 0.05f * sin(t * 6)), charge = hit > 0.5f ? clamp(1 - (hit - 0.5f) / 12) : 0.35f * smooth((t - 9) / 5) * (0.6f + 0.4f * sin(t * 3)), kb = 2.0f;
        if (show > 0.02f) { turn(1.2f, 0, swing); put(m, StormcallerModels.KEY, px - ux * 0.15f, py - uy * 0.10f, pz - uz * 0.15f, kb * show, -99, 99, 0.8f * charge, 0xFFFFF3C0, 0); m.sprite(SOFT, true, px - ux * 0.9f, py - uy * 0.9f, pz - uz * 0.9f, 1.5f * (0.4f + charge), 0, alpha(GOLD, 0.8f * charge * show)); }
        if (t > 8 && hit < 0) for (int i = 0; i < 2; i++) { int q = (int) (t * 0.7f) * 2 + i; float a = q * 2.1f; bolt(m, q, px - ux * 0.9f, py - uy * 0.9f, pz - uz * 0.9f, px + cos(a) * 0.9f, py - 0.9f + sin(a) * 0.9f, pz + 0.3f, 0.2f, 0.03f, 0, 1, 0.8f); }
        if (hit < 0) return;
        // a stroke into the kite; the light runs down the string, through the key, and hops along the whole line
        float on = 1 - smooth((hit - 2) / 5); bolt(m, 9 + (int) (hit * 0.6f) * 5, kx - 1.8f, 16.5f, kz + 1.0f, kx + Ux * big, ky + Uy * big, kz + Uz * big, 1.2f, 0.17f, 6, 1, on); spot(m, kx + Ux * big * 0.6f, ky + Uy * big * 0.6f, kz + Uz * big * 0.6f, 1.8f, on);
        float head = 1 - clamp(hit / 1.6f) * (1 - 0.0f), run = 1 - smooth((hit - 5) / 7);
        if (run > 0.02f) for (int k = 0; k < 2; k++) { for (int j = 0; j <= n; j++) { float f = j / (float) n, e = run * clamp((f - head) * 12 + 1); m.point(mix(hx0, kx, f) + 0.12f * (rnd(j, (int) t) - 0.5f), mix(hy0, ky, f) - sag * sin(PI * f) + 0.16f * (rnd(j, (int) t + 5) - 0.5f), mix(hz0, kz, f), k == 0 ? 0.30f : 0.09f, k == 0 ? alpha(blend(BLUE, VIOLET, f), e) : alpha(WHITE, e)); } m.ribbon(RIBBON, false, 5, -t * 0.5f); }
        float down = clamp((hit - 1.2f) / 0.9f); if (down > 0) bolt(m, 31 + (int) (hit * 0.5f), px - ux * 1.6f, py - uy * 1.6f, pz - uz * 1.6f, 0, 0.15f, 1.9f, 0.6f, 0.11f, 2, down, run);
    }
    /** A small flame of burning silk: three soft tongues. */
    private static void flame(MagicMesh m, float x, float y, float z, float half, float t) {
        if (half <= 0.03f) return;
        for (int k = 0; k < 2; k++) { for (int j = 0; j <= 4; j++) { float f = j / 4f; m.point(x + 0.35f * half * f * sin(f * 4 - t * 0.9f + k), y + (f * 2.1f - 0.3f) * half, z + 0.3f * half * f * cos(f * 3 - t * 0.7f), half * (k == 0 ? 0.62f : 0.33f) * (1 - f) * (0.7f + 1.3f * f) * 1.3f, k == 0 ? alpha(blend(0xFFE8501A, 0xFF9A1E14, f), 0.95f) : alpha(blend(0xFFFFE08A, 0xFFFF9A2E, f), 1)); } m.ribbon(k == 0 ? SOFT : RIBBON, false, 1, 0); }
    }
}
