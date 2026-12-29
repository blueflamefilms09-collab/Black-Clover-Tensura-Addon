package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * The ten attacks of the Tempest Archon (docs/owner/art/follower_rework/kits_ur6.md). The things of the old sky temple, the clouds and the two living winds ({@link ArchonModels}) are modelled in Blender: docs/owner/art/follower_rework/tempest_archon/kit;
 * wind, rain, waves and light are drawn here with pieces of the same painted sheet. {@link MagicMesh#SIGN_ARCHON} is the sigil of the four winds. The poses are in tempest_archon/effects. Render thread only, nothing is allocated while drawing.
 */
final class ArchonMoves {
    private ArchonMoves() {}

    static final java.util.Set<String> MOVES = java.util.Set.of("archon_eye_of_the_tempest", "archon_serpent_made_of_weather", "archon_old_north_wind", "archon_one_column_then_the_next", "archon_it_rains_upwards", "archon_storm_kept_in_jars", "archon_rainbow_out_of_turn",
            "archon_wool_of_the_golden_ram", "archon_a_windmill_no_hill", "archon_the_lyre_plays_itself");
    private static final int WHITE = 0xFFFFFFFF, ROYAL = 0xFF2352C4, DEEP = 0xFF14297A, SKY = 0xFF6FA8FF, PALE = 0xFFDDE8FF, SLATE = 0xFF5A6C9E, GOLD = 0xFFFFC94A, SUN = 0xFFFFE9A8, DUST = 0xFFD9D4E6, SHADE = 0xFF8A86AC;
    private static final float TAU = 6.2832f, PI = 3.1416f;
    private static final int KIT = KIT_ARCHON;

    static boolean draw(String move, MagicMesh m, float t) {
        if (t <= 0) return MOVES.contains(move);                                 // every one grows from nothing
        switch (move) {
            case "archon_eye_of_the_tempest" -> tempest(m, t);
            case "archon_serpent_made_of_weather" -> serpent(m, t);
            case "archon_old_north_wind" -> northWind(m, t);
            case "archon_one_column_then_the_next" -> columns(m, t);
            case "archon_it_rains_upwards" -> upwards(m, t);
            case "archon_storm_kept_in_jars" -> jars(m, t);
            case "archon_rainbow_out_of_turn" -> rainbow(m, t);
            case "archon_wool_of_the_golden_ram" -> fleece(m, t);
            case "archon_a_windmill_no_hill" -> windmill(m, t);
            case "archon_the_lyre_plays_itself" -> lyre(m, t);
            default -> { return MOVES.contains(move); }
        }
        return true;
    }

    // ------------------------------------------------------------------ how a thing is turned
    private static float sx, sy, sz, ux, uy, uz, fx, fy, fz;
    /** Yaw to the left (+x), pitch = the nose goes up, roll round the way it looks. */
    private static void turn(float yaw, float pitch, float roll) {
        float c = cos(pitch); aim(sin(yaw) * c, sin(pitch), cos(yaw) * c, -sin(pitch) * sin(yaw), c, -sin(pitch) * cos(yaw));
        if (roll == 0) return;
        float p = cos(roll), q = sin(roll), x = sx, y = sy, z = sz; sx = x * p + ux * q; sy = y * p + uy * q; sz = z * p + uz * q; ux = ux * p - x * q; uy = uy * p - y * q; uz = uz * p - z * q;
    }
    /** Its front along d, its top as near as can be to n. */
    private static void aim(float dx, float dy, float dz, float nx, float ny, float nz) {
        float l = Math.max(1e-5f, len(dx, dy, dz)); fx = dx / l; fy = dy / l; fz = dz / l; sx = ny * fz - nz * fy; sy = nz * fx - nx * fz; sz = nx * fy - ny * fx; l = len(sx, sy, sz);
        if (l < 1e-4f) { sx = 1; sy = 0; sz = 0; l = 1; }
        sx /= l; sy /= l; sz /= l; ux = fy * sz - fz * sy; uy = fz * sx - fx * sz; uz = fx * sy - fy * sx;
    }
    /** Its y axis along d, its front as near as can be to n. */
    private static void stem(float dx, float dy, float dz, float nx, float ny, float nz) {
        float l = Math.max(1e-5f, len(dx, dy, dz)); ux = dx / l; uy = dy / l; uz = dz / l; sx = uy * nz - uz * ny; sy = uz * nx - ux * nz; sz = ux * ny - uy * nx; l = len(sx, sy, sz);
        if (l < 1e-4f) { sx = 1; sy = 0; sz = 0; l = 1; }
        sx /= l; sy /= l; sz /= l; fx = sy * uz - sz * uy; fy = sz * ux - sx * uz; fz = sx * uy - sy * ux;
    }
    private static float len(float x, float y, float z) { return (float) Math.sqrt(x * x + y * y + z * z); }
    private static void put(MagicMesh m, Props.Model d, float x, float y, float z, float scale) { put(m, d, x, y, z, scale, -99, 99, 0, 0, 0); }
    private static void put(MagicMesh m, Props.Model d, float x, float y, float z, float scale, float lo, float hi, float hot, int light, float gone) { Props.thing(m, KIT, d, x, y, z, ux, uy, uz, sx, sy, sz, scale, lo, hi, 1, hot, light, gone); }

    // ------------------------------------------------------------------ clouds and bodies of weather: their light is baked into the corners, so they stay round
    private static final float[] W = new float[12]; private static final int[] C = new int[4];
    /** Every soft body breathes by {@link #breath}; {@link #wayS} at or above 0 = its y axis is laid along the way of the serpent, from there backwards. */
    private static float breath = 0.03f, wayS = -1;
    private static int tint = WHITE; private static float dye;
    /** {@code on} 1 = whole, less = its low places have gone already; {@code fade} = how much more is gone one block higher (or further back) in the model. */
    private static void soft(MagicMesh m, Props.Model d, float x, float y, float z, float wide, float high, float deep, float t, float on, float fade) {
        if (on <= 0.02f && fade >= 0 || wide < 0.01f || high < 0.01f || deep < 0.01f) return;
        float ex = m.eye(0), ey = m.eye(1), ez = m.eye(2);
        for (int i = 0; i < d.faces; i++) {
            float most = 0;
            for (int k = 0; k < 4; k++) {
                int o = i * 12 + k * 3; float a = d.at[o], b = d.at[o + 1], e = d.at[o + 2], w = 1 + breath * sin(t * 0.21f + a * 2.3f + b * 1.9f + e * 2.7f), g = clamp(on - fade * b) * (wayS < 0 || wayBow ? 1 : clamp((wayS - b * high) * 0.9f)); most = Math.max(most, g);
                if (wayBow) archBent(wayS - b * high, a * wide, e, k); else if (wayS >= 0) { bent(wayS - b * high, a * w * wide, e * w * deep, k); }
                else { a *= w * wide; b *= (1 + (w - 1) * 0.6f) * high; e *= w * deep; W[k * 3] = x + sx * a + ux * b + fx * e; W[k * 3 + 1] = y + sy * a + uy * b + fy * e; W[k * 3 + 2] = z + sz * a + uz * b + fz * e; }
                int c = d.col[i * 4 + k]; float to = dye + (glow > 0 ? glow * clamp(1 - Math.abs(d.at[o + 1] - glint) * 2.6f) : 0);
                C[k] = Math.round(255 * g) << 24 | (paint != WHITE ? times(c, paint) : to > 0 ? blend(c, tint, to) : c) & 0xFFFFFF;
            }
            if (most <= 0.02f) continue;
            float ax = W[6] - W[0], ay = W[7] - W[1], az = W[8] - W[2], bx = W[9] - W[3], by = W[10] - W[4], bz = W[11] - W[5];
            if ((ay * bz - az * by) * (ex - W[0]) + (az * bx - ax * bz) * (ey - W[1]) + (ax * by - ay * bx) * (ez - W[2]) <= 0) continue;
            for (int k = 0; k < 4; k++) { int c = k < 2 ? k : 5 - k; m.node(W[c * 3], W[c * 3 + 1], W[c * 3 + 2], d.uv[i * 8 + c * 2], d.uv[i * 8 + c * 2 + 1], C[c]); }
            m.net(KIT, false, 2);
        }
    }
    /** The way of the serpent, a point every quarter of a block: out of the bank behind them, over the left shoulder, in three great curves down the line and away into the sky. */
    private static final float[][] ROAD = {{-4.2f, 0.5f, -5.8f}, {-1.6f, 0.9f, -6.6f}, {1.2f, 2.0f, -5.6f}, {2.5f, 3.6f, -3.2f}, {2.3f, 4.3f, -0.4f}, {1.4f, 3.2f, 2.3f}, {0.2f, 1.55f, 4.8f}, {-0.7f, 2.5f, 7.3f}, {-0.9f, 4.9f, 9.2f}, {-0.3f, 3.6f, 11.5f}, {0.4f, 1.55f, 13.6f}, {0.8f, 2.6f, 16.0f}, {0.6f, 5.0f, 17.9f}, {0, 3.7f, 20.2f}, {-0.3f, 2.2f, 22.6f}, {-0.2f, 3.6f, 25.4f}, {0.2f, 6.6f, 27.8f}, {0.8f, 10.0f, 29.6f}, {1.6f, 14.0f, 31.0f}};
    private static final float[] TRACK = track();
    private static float[] track() {
        float[] o = new float[3 * 260]; float s = 0, x = ROAD[0][0], y = ROAD[0][1], z = ROAD[0][2]; int n = 0; o[0] = x; o[1] = y; o[2] = z;
        for (int i = 0; i + 1 < ROAD.length; i++) for (int j = 1; j <= 400; j++) {
            float f = j / 400f, q = f * f, c = q * f, X = 0, Y = 0, Z = 0; for (int k = 0; k < 4; k++) { float w = 0.5f * (k == 0 ? -f + 2 * q - c : k == 1 ? 2 - 5 * q + 3 * c : k == 2 ? f + 4 * q - 3 * c : -q + c); float[] p = ROAD[Math.max(0, Math.min(ROAD.length - 1, i - 1 + k))]; X += w * p[0]; Y += w * p[1]; Z += w * p[2]; }
            s += len(X - x, Y - y, Z - z); x = X; y = Y; z = Z;
            while (s >= 0.25f * (n + 1) && n < 259) { n++; o[n * 3] = x; o[n * 3 + 1] = y; o[n * 3 + 2] = z; }
        }
        while (++n < 260) for (int k = 0; k < 3; k++) o[n * 3 + k] = 2 * o[n * 3 - 3 + k] - o[n * 3 - 6 + k];      // straight on
        return o;
    }
    private static float px, py, pz;
    /** Where the serpent is at s blocks of its way (px..), and how it lies there: f forward, u its back, s its left side. {@code wind} = its own slow swimming on top. */
    private static float swim;
    private static void road(float s) {
        float q = Math.max(0, Math.min(257.9f, s * 4)); int i = (int) q * 3; float f = q - (int) q; px = mix(TRACK[i], TRACK[i + 3], f); py = mix(TRACK[i + 1], TRACK[i + 4], f); pz = mix(TRACK[i + 2], TRACK[i + 5], f);
        int a = Math.max(0, i - 3), b = i + 6; aim(TRACK[b] - TRACK[a], TRACK[b + 1] - TRACK[a + 1], TRACK[b + 2] - TRACK[a + 2], 0, 1, 0); float w = 0.16f * sin(s * 0.8f - swim * 0.35f); px += sx * w; py += sy * w; pz += sz * w;
    }
    private static float bentS = -99;
    private static int times(int a, int b) { return (a >> 16 & 255) * (b >> 16 & 255) / 255 << 16 | (a >> 8 & 255) * (b >> 8 & 255) / 255 << 8 | (a & 255) * (b & 255) / 255; }
    private static void bent(float s, float a, float e, int k) {
        if (s != bentS) { road(s); bentS = s; }
        W[k * 3] = px + sx * a + ux * e; W[k * 3 + 1] = Math.max(0.05f, py + sy * a + uy * e); W[k * 3 + 2] = pz + sz * a + uz * e;
    }

    // ------------------------------------------------------------------ wind: broad painted bands
    private static final int LONG = 40;
    private static final float[] X = new float[LONG], Y = new float[LONG], Z = new float[LONG];
    /** The pieces of the sheet that run along a band: {x, y, wide, high} of 256. */
    private static final float[][] CELL = {{0, 64, 128, 24}, {0, 184, 64, 48}, {0, 88, 128, 16}, {0, 232, 128, 24}};
    private static final int WIND = 0, WISP = 1, WAVE = 2, GALE = 3;
    /** Between back and there: a picture on the sheet cannot run on, so it turns round at its end. */
    private static float bounce(float u) { u = Math.abs(u) % 2; return u > 1 ? 2 - u : u; }
    /** A band of wind through the {@code n} + 1 places in X, Y, Z, turned to you, widest behind its head; {@code slide} moves the picture along it, {@code on} burns it away from its edges. */
    private static void band(MagicMesh m, int cell, int n, float half, float repeat, float slide, float on, int argb) {
        if (on <= 0.03f || half < 0.01f) return;
        float[] c = CELL[cell]; float ex = m.eye(0), ey = m.eye(1), ez = m.eye(2);
        for (int i = 0; i <= n; i++) {
            int a = Math.max(0, i - 1), b = Math.min(n, i + 1); float dx = X[b] - X[a], dy = Y[b] - Y[a], dz = Z[b] - Z[a], vx = ex - X[i], vy = ey - Y[i], vz = ez - Z[i], x = dy * vz - dz * vy, y = dz * vx - dx * vz, z = dx * vy - dy * vx, f = i / (float) n, k = half * (float) Math.sqrt(clamp(f * 2.2f)) * clamp((1 - f) * 3.2f) / Math.max(1e-4f, len(x, y, z)) + 0.001f;
            float u = (c[0] + 0.5f + (c[2] - 1) * bounce(repeat * f - slide)) / 256; int col = alpha(argb, clamp(on * (0.35f + 0.65f * clamp(Math.min(f * 5, (1 - f) * 5)))));
            m.node(X[i] - x * k, Y[i] - y * k, Z[i] - z * k, u, (c[1] + 0.4f) / 256, col); m.node(X[i] + x * k, Y[i] + y * k, Z[i] + z * k, u, (c[1] + c[3] - 0.4f) / 256, col);
        }
        m.net(KIT, false, 2);
    }
    /**
     * A gust as on an old map: it runs from one place along a direction in a slow swing and rolls up at its head. {@code out} 0..1 how far it has run, up to {@code l} blocks; {@code up} is where its roll turns to, {@code roll} the size of it.
     */
    private static void gust(MagicMesh m, int cell, float x, float y, float z, float dx, float dy, float dz, float nx, float ny, float nz, float l, float roll, float swing, float half, float out, float slide, float on) {
        if (on <= 0.03f || out <= 0.02f) return;
        int n = m.some(14, 9), k = n * 9 / 16; l *= out; roll *= clamp(out * 1.4f);
        for (int i = 0; i <= n; i++) {
            float a, b;
            if (i <= k) { float f = i / (float) k; a = l * f; b = swing * sin(f * 4.2f) * f; }
            else { float f = (i - k) / (float) (n - k), g = f * 5.0f, r = roll * (1 - 0.72f * f); a = l + sin(g) * r; b = swing * sin(4.2f) + roll * (1 - 0.36f * f) - cos(g) * r - 0.36f * roll * f * 0; }
            X[i] = x + dx * a + nx * b; Y[i] = Math.max(0.12f, y + dy * a + ny * b); Z[i] = z + dz * a + nz * b;
        }
        band(m, cell, n, half, 1.2f, slide, on, WHITE);
    }
    /** One ball of dust or spray that lives from f 0 to 1: a shaded body, never a hole of light. */
    private static void fluff(MagicMesh m, int k, float f, float x, float y, float z, float half, int argb, int shade, float on) {
        if (f <= 0 || f >= 1 || on <= 0.02f) return;
        float a = on * smooth(f * 7) * (1 - f * f), h = half * (0.45f + 0.75f * ease(f)); y = Math.max(y, h * 0.95f);
        m.sprite(CLOUD, false, x, y - 0.10f * h, z, h, k * 1.7f, alpha(shade, 0.85f * a)); m.sprite(CLOUD, false, x, y + 0.06f * h, z, h * 0.88f, k * 2.3f + f * 0.6f, alpha(blend(argb, shade, 0.34f), a)); m.sprite(CLOUD, false, x, y + 0.26f * h, z, h * 0.60f, k * 1.1f - f * 0.5f, alpha(argb, a));
    }
    /** Dust that rolls out along the ground from a circle of radius r. */
    private static void burst(MagicMesh m, int n, int salt, float f, float x, float z, float r, float far, float high, float half, int argb, int shade, float on) {
        if (f <= 0 || f >= 1) return;
        n = m.some(n, n / 2); float o = ease(f);
        for (int i = 0; i < n; i++) { float a = TAU * (i + 0.7f * rnd(i, salt)) / n, q = r + far * (0.55f + 0.45f * rnd(i, salt + 1)) * o; fluff(m, i + salt, clamp(f * (0.85f + 0.3f * rnd(i, salt + 2))), x + sin(a) * q, 0.25f + high * o * rnd(i, salt + 3), z + cos(a) * q, half * (0.7f + 0.6f * rnd(i, salt + 4)), argb, shade, on); }
    }
    /** Between moments {tick, a, b, c ...}: slides from row to row. */
    private static float key(float[][] rows, float t, int k) {
        for (int i = 1; i < rows.length; i++) if (t < rows[i][0]) return mix(rows[i - 1][k], rows[i][k], smooth((t - rows[i - 1][0]) / (rows[i][0] - rows[i - 1][0])));
        return rows[rows.length - 1][k];
    }

    // ------------------------------------------------------------------ Eye of the Tempest (112 / 50 to 86)
    private static final Props.Model[] BANK = {ArchonModels.BANK0, ArchonModels.BANK1, ArchonModels.BANK2}, RUIN = {ArchonModels.DRUM, ArchonModels.RAG, ArchonModels.GABLE, ArchonModels.DRUM, ArchonModels.RAG};
    private static final float[][] EYE = {{0, 10.4f}, {43, 10.0f}, {49, 11.2f}, {58, 5.6f}, {68, 5.2f}, {72, 5.9f}, {86, 13.5f}, {112, 15.5f}};
    private static void tempest(MagicMesh m, float t) {
        // the sigil under them: a dark body for the day, light written on it
        float pen = clamp((t - 2) / 26), torn = smooth((t - 52) / 14), half = 4.6f;
        if (torn < 1) {
            m.sign(SOFT, false, 0, 0.03f, 0, 0, 1, 0, half * 1.5f, 0, alpha(DEEP, 0.75f * pen * (1 - torn)));
            for (int i = 0; i < 24; i++) {
                float on = clamp((pen * 1.1f - i / 24f) * 7) * (1 - torn); if (on <= 0.02f) break;
                float a = TAU * i / 24 + t * 0.01f, b = a + TAU / 24, r = half * 1.02f, p = TAU * i / 24, q = p + TAU / 24;
                m.node(0, 0.06f, 0, 0.5f, 0.5f, alpha(ROYAL, on)); m.node(0, 0.06f, 0, 0.5f, 0.5f, alpha(ROYAL, on)); m.node(cos(a) * r, 0.06f, sin(a) * r, 0.5f + 0.5f * cos(p), 0.5f + 0.5f * sin(p), alpha(ROYAL, on)); m.node(cos(b) * r, 0.06f, sin(b) * r, 0.5f + 0.5f * cos(q), 0.5f + 0.5f * sin(q), alpha(ROYAL, on)); m.net(SIGN_ARCHON, false, 2);
            }
            m.sigil(SIGN_ARCHON, 0, 0.12f, 0, 0, 1, 0, half, t * 0.01f, 0.10f, pen, torn, alpha(PALE, 0.95f), alpha(GOLD, 0.95f));
        }
        // the wall: three banks over each other, each with its own speed; what would stand between you and them stays low
        float r = key(EYE, t, 1), k = r / 10, e = len(m.eye(0), 0, m.eye(2)), outside = smooth((e - r) / 4), nx = m.eye(0) / Math.max(0.1f, e), nz = m.eye(2) / Math.max(0.1f, e), rush = t < 44 ? t : 44 + (t - 44) * 1.9f - (t > 86 ? (t - 86) * 1.2f : 0);
        for (int j = 0; j < 3; j++) {
            float in = ease((t - 12 - 7 * j) / (15 + 2 * j)), out = smooth((t - 98 + 8 * j) / 13), pace = 0.016f + 0.007f * j; if (in <= 0 || out >= 1) continue;
            for (int i = 0; i < 8; i++) {
                float a = TAU * (i + 0.5f * (j % 2)) / 8 + rush * pace, c = sin(a), d = cos(a), late = clamp((t - 12 - 7 * j - 2.2f * rnd(i, 3 + j)) / (13 + 2 * j)), low = outside * smooth((c * nx + d * nz - 0.02f) / 0.45f), grow = ease(late) * (j == 0 ? 1 - 0.72f * low : 1 - low); if (grow <= 0.03f) continue;
                float size = 0.92f + 0.22f * rnd(i, 9 + j), beat = sin(t * 0.13f + i * 1.7f + j), thick = 0.72f + 0.45f * k; aim(c, 0, d, 0, 1, 0);
                float bolt = clamp(3.2f * sin(t * 0.83f + i * 2.4f + j) - 2.1f) * clamp((t - 30) / 6) * (1 - out); tint = SUN; dye = 0.75f * bolt;
                soft(m, BANK[j], c * r, (j == 0 ? 0 : 2.25f * j - 0.2f + 0.16f * beat) * in * (0.86f + 0.14f * k) + 0.3f * out * j, d * r, 1.31f * k * (1 + 0.5f * out), 1.10f * size * grow, thick * size, t + i * 7, 1 - out, 0);
                if (bolt > 0.1f && low < 0.5f) m.sprite(SOFT, true, c * (r - 1), 1.4f + 2.2f * j, d * (r - 1), 2.4f, 0, alpha(GOLD, 0.6f * bolt));
            }
        }
        dye = 0;
        // blue wind runs round inside it
        float blow = smooth((t - 18) / 12) * (1 - smooth((t - 84) / 12)); int many = 5;
        if (blow > 0) for (int i = 0; i < many; i++) {
            int n = m.some(13, 8); float a = i * 2.51f + rush * (0.05f + 0.012f * (i % 3)), y = 0.9f + 6.4f * frac(i * 0.381f + 0.1f), rr = r - 1.55f - 0.3f * (i % 2), mid = a + 0.75f, low = outside * smooth((sin(mid) * nx + cos(mid) * nz + 0.1f) / 0.4f);
            if (low > 0.9f) continue;
            for (int q = 0; q <= n; q++) { float g = a + 1.5f * q / n; X[q] = sin(g) * rr; Y[q] = y + 0.45f * sin(q * 0.55f + i) - 0.5f * q / n; Z[q] = cos(g) * rr; }
            band(m, WIND, n, 0.42f + 0.12f * (i % 3), 1.5f, -t * 0.05f, blow * (1 - low), WHITE);
        }
        // the old temple goes round in it
        float carried = smooth((t - 26) / 12) * (1 - smooth((t - 88) / 10));
        if (carried > 0) for (int i = 0; i < 5; i++) {
            float a = TAU * i / 5 + 0.4f + rush * 0.030f, y = (1.8f + 4.2f * frac(i * 0.43f)) * smooth((t - 26 - i) / 14) + 0.3f * sin(t * 0.1f + i), q = r - 1.9f; if (outside * (sin(a) * nx + cos(a) * nz) > 0.35f) continue;
            turn(a + t * 0.05f, 0.4f * sin(t * 0.07f + i * 2), t * 0.06f * (i % 2 == 0 ? 1 : -1) * (RUIN[i] == ArchonModels.DRUM ? 1 : 0.14f)); put(m, RUIN[i], sin(a) * q, y, cos(a) * q, (0.85f + 0.2f * (i % 3)) * carried, -99, 99, 0, 0, 0);
        }
        // the middle stays still: one beam of the sun on them
        float beam = smooth((t - 24) / 14) * (1 - smooth((t - 90) / 14)), near = clamp((len(m.eye(0), 0, m.eye(2)) - 1.2f) / 2), hit = t >= 50 ? clamp(1 - (t - 50) / 10) : 0;
        if (beam > 0) {
            for (int j = 0; j < 3; j++) {                                       // seen from every side it is a soft shaft, never a tube
                float w = (j == 0 ? 2.1f : j == 1 ? 1.25f : 0.55f) * (1 + 0.5f * hit), on = beam * near * (j == 0 ? 0.55f : j == 1 ? 0.62f : 0.8f); int col = j == 0 ? GOLD : j == 1 ? SUN : 0xFFFFFBEA;
                m.point(0, 0, 0, w * 0.8f, alpha(col, 0.1f * on)); m.point(0.1f, 1.4f, 0.05f, w, alpha(col, on)); m.point(0.8f, 7, 0.35f, w * 0.85f, alpha(col, on)); m.point(1.4f, 12.5f, 0.6f, w * 0.6f, alpha(col, 0)); m.ribbon(SOFT, j == 2, 0.02f, 0.49f);
            }
            for (int i = 0; i < 7; i++) { float f = frac(t * 0.012f + i * 0.31f), a = i * 2.4f + t * 0.03f; m.sprite(SPARK, false, sin(a) * 0.9f + 0.9f * f, 8 * (1 - f), cos(a) * 0.9f, 0.13f, a, alpha(GOLD, beam * near * clamp(f * 5) * clamp((1 - f) * 5))); }
            m.sign(SOFT, true, 0, 0.09f, 0, 0, 1, 0, 2.6f, 0, alpha(SUN, 0.7f * beam)); m.sprite(SOFT, true, 1.4f, 11, 0.6f, 4.2f, 0, alpha(SKY, 0.7f * beam));
        }
        // the staff comes down: gusts leave its foot on every side
        float g = (t - 50) / 15;
        if (g > 0 && g < 1) { int n = m.some(7, 5); for (int i = 0; i < n; i++) { float a = TAU * i / n + 0.3f, c = sin(a), d = cos(a); gust(m, WIND, c * 0.8f, 0.45f, d * 0.8f, c, 0.03f, d, 0, 1, 0, 4.4f + 1.1f * (i % 3), 0.75f, 0.22f, 0.36f, ease(g * 1.5f), t * 0.06f, 1 - g * g * g); } }
        burst(m, 9, 11, (t - 50) / 20, 0, 0, 0.8f, 5.2f, 1.0f, 1.0f, WHITE, SLATE, 0.95f); burst(m, 8, 23, (t - 55) / 24, 0, 0, 4.2f, 2.6f, 2.0f, 1.25f, WHITE, SLATE, 0.9f); burst(m, 11, 31, (t - 72) / 15, 0, 0, 6.0f, 7.0f, 1.2f, 1.15f, WHITE, SLATE, 0.9f);
        // it unwinds from the top into long mare's tails
        for (int i = 0; i < 10; i++) {
            float f = (t - 84 - 0.9f * i) / 19; if (f <= 0 || f >= 1) continue;
            int n = m.some(12, 7); float a = i * 2.4f + rush * 0.028f, q = r + 0.5f, y = 7.6f - 0.55f * i, l = 1.0f * ease(f * 1.4f);
            for (int j = 0; j <= n; j++) { float s = j / (float) n, b = a - l * s * 1.1f, w = q + 3.6f * s * s * l; X[j] = sin(b) * w; Y[j] = Math.max(0.3f, y + 1.8f * s * s * l + 0.5f * f); Z[j] = cos(b) * w; }
            band(m, WISP, n, 0.6f, 1, t * 0.03f, 1.15f * (1 - f), i % 3 == 0 ? 0xFFC4D6FF : WHITE);
        }
    }

    // ------------------------------------------------------------------ Serpent Made of Weather (86 / 30 to 46)
    /** Tick, how far its head has come, how wide its mouth is. */
    private static final float[][] SNAKE = {{0, 0.5f, 0}, {9, 1.0f, 0}, {17, 8.6f, 0.06f}, {22, 9.6f, 0.02f}, {25, 9.2f, 0.25f}};
    private static float snake(float t) { return t < 25 ? key(SNAKE, t, 1) : t < 30 ? mix(9.2f, 19.6f, (t - 25) * (t - 25) / 25f * 0.35f + (t - 25) / 5f * 0.65f) : 19.6f + (t - 30) * 1.52f - Math.max(0, t - 48) * 0.35f; }
    private static void serpent(MagicMesh m, float t) {
        final float S = 1.32f, LONG = 1.22f; float head = snake(t), gone = clamp((t - 55) / 27), on = 1 + 0.16f * 15.5f * (1 - gone) - gone, thin = 0.16f; swim = t; breath = 0.05f;
        // the bank behind them: it breathes, then it is empty
        float in = ease(t / 9), out = smooth((t - 48) / 16), wake = 1 + 0.12f * sin(t * 0.5f) * clamp(1 - t / 14);
        if (out < 1) for (int i = 0; i < 6; i++) { float g = in * (1 - 0.6f * out); turn(0.4f * i, 0, 0); tint = SLATE; dye = 0.25f; soft(m, ArchonModels.PUFF, -5.4f + 2.0f * i, -0.15f, -6.2f + 0.7f * (i % 2), (1.75f + 0.35f * (i % 3)) * g * wake, (1.3f + 0.4f * (i * 2 % 3)) * g * wake, 1.6f * g, t + i * 5, 1 - out, 0); }
        dye = 0;
        // its body along the way, then the head
        if (t > 8) {
            wayS = head - 0.5f; bentS = -99; soft(m, ArchonModels.SERPENT_BODY, 0, 0, 0, S, LONG, S, t, t < 55 ? 1 : on, t < 55 ? 0 : thin); wayS = -1;
            float jaw = t < 25 ? key(SNAKE, t, 2) : 0.62f * smooth((t - 25) / 4) * (1 - 0.55f * smooth((t - 50) / 8)) + 0.05f * sin(t * 0.9f), h = clamp(on), up = t < 25 ? 0.10f * sin(t * 0.3f) : 0.22f * jaw; road(head);
            float Fx = fx * cos(up) + ux * sin(up), Fy = fy * cos(up) + uy * sin(up), Fz = fz * cos(up) + uz * sin(up); aim(Fx, Fy, Fz, 0, 1, 0);
            if (h > 0.02f && head > 1.2f) {
                float hx = px, hy = py, hz = pz, size = S * smooth((head - 1.2f) / 3); soft(m, ArchonModels.SERPENT_HEAD, hx, hy, hz, size, size, size, t, h, 0);
                float ax = sx, ay = sy, az = sz, bx = ux, by = uy, bz = uz, cx = fx, cy = fy, cz = fz; float ox = hx + (bx * -0.30f + cx * 0.05f) * size, oy = hy + (by * -0.30f + cy * 0.05f) * size, oz = hz + (bz * -0.30f + cz * 0.05f) * size;
                aim(cx * cos(jaw) - bx * sin(jaw), cy * cos(jaw) - by * sin(jaw), cz * cos(jaw) - bz * sin(jaw), bx, by, bz); soft(m, ArchonModels.SERPENT_JAW, ox, oy, oz, size, size, size, t, h, 0);
                // eyes and tongue are golden lightning
                for (int k = -1; k <= 1; k += 2) { float X = hx + (ax * 0.74f * k + bx * 0.42f + cx * 0.98f) * size, Y = hy + (ay * 0.74f * k + by * 0.42f + cy * 0.98f) * size, Z = hz + (az * 0.74f * k + bz * 0.42f + cz * 0.98f) * size; m.sprite(SOFT, false, X, Y, Z, 0.42f, 0, alpha(GOLD, 0.55f * h)); m.sprite(SOFT, true, X, Y, Z, 0.75f, 0, alpha(GOLD, 0.8f * h)); }
                if (jaw > 0.2f) for (int k = -1; k <= 1; k++) {
                    int beat = (int) (t * 0.8f); for (int j = 0; j <= 5; j++) { float f = j / 5f, w = 0.28f * (rnd(j + 7 * k, beat) - 0.5f) * clamp(f * 3), l = (0.6f + 2.5f * f) * size, e = -0.22f - 0.35f * f * f; m.point(hx + cx * l + bx * (e + w) + ax * k * f * f * 0.55f, hy + cy * l + by * (e + w) + ay * k * f * f * 0.55f, hz + cz * l + bz * (e + w) + az * k * f * f * 0.55f, 0.13f * (1 - 0.8f * f), alpha(j < 4 ? GOLD : SUN, h)); }
                    m.ribbon(SOFT, false, 0.02f, 0.49f);
                }
                // a beard of rain
                int n = m.some(9, 5); for (int i = 0; i < n; i++) { float f = frac(t * 0.11f + i * 0.37f), l = (0.4f + 1.9f * rnd(i, 4)) * size, w = (rnd(i, 5) - 0.5f) * 0.8f, X = ox + fx * l + sx * w, Y = oy + fy * l - 0.2f, Z = oz + fz * l + sz * w; drop(m, X, Y - 2.2f * f, Z, 0.9f, 0.08f, h * clamp(f * 6) * (1 - f)); }
            }
        }
        // rain out of its belly wherever it lies over the line, and splashes under it
        float wet = smooth((t - 27) / 5) * (1 - smooth((t - 70) / 12)); int n = m.some(34, 16);
        if (wet > 0) for (int i = 0; i < n; i++) {
            float s = 15.5f + 23 * rnd(i, 8), back = head - s; if (back < 0.5f || s > 38) continue;
            float over = clamp(back * 0.8f) * (1 - smooth((back - 17) / 7)), f = frac(t * (0.09f + 0.03f * rnd(i, 9)) + rnd(i, 10)); if (over <= 0) continue;
            road(s); float top = py - 0.9f, x = px + (rnd(i, 11) - 0.5f) * 2.2f, y = top * (1 - f); if (top < 0.6f) continue;
            drop(m, x, y, pz, 1.3f, 0.10f, wet * over * clamp(f * 5)); if (f > 0.8f) { float q = (f - 0.8f) * 5; m.sprite(SPARK, false, x, 0.12f, pz, 0.35f * q, 0.4f, alpha(PALE, wet * over * (1 - q))); }
        }
        // where it dives through them: cloud and wind burst out on both sides
        for (int i = 0; i < 3; i++) {
            float at = i == 0 ? 29.2f : i == 1 ? 36.2f : 42.6f, z = i == 0 ? 4.9f : i == 1 ? 13.6f : 22.4f, f = (t - at) / 17; if (f <= 0 || f >= 1) continue;
            burst(m, i == 0 ? 9 : 6, 40 + 7 * i, f, 0, z, 0.9f, 2.9f, 1.8f, 1.05f, WHITE, SLATE, 0.95f);
            for (int k = 0; k < (i == 0 ? 4 : 2); k++) { float a = 0.75f + (i == 0 ? 1.57f : PI) * k, c = sin(a), d = cos(a); gust(m, WIND, c * 0.7f, 0.5f, z + d * 0.7f, c * 0.8f, 0.42f, d * 0.8f, 0, 1, 0, 2.6f, 0.75f, 0.25f, 0.36f, ease(f * 1.8f), t * 0.05f, 1 - f * f * f); }
        }
        // the tail thins out to wind that runs after it
        for (int i = 0; i < 6; i++) {
            float f = (t - 50 - 2.6f * i) / 20; if (f <= 0 || f >= 1) continue;
            int k = m.some(12, 7); float s0 = 14 + 4.2f * i + 5 * f; for (int j = 0; j <= k; j++) { float q = j / (float) k; road(s0 + 6.5f * q); X[j] = px + sx * (0.9f * sin(i * 2 + q * 2)); Y[j] = py + 0.8f * cos(i * 2.2f + q * 2.6f) + 0.6f * f; Z[j] = pz; }
            band(m, i % 2 == 0 ? WISP : WIND, k, 0.40f, 1, t * 0.04f, 1.1f * sin(PI * f), WHITE);
        }
        breath = 0.03f;
    }
    /** A falling thread of water: dark body, bright head. */
    private static void drop(MagicMesh m, float x, float y, float z, float l, float half, float on) {
        if (on <= 0.03f) return;
        m.point(x, y + l, z, half * 0.3f, alpha(ROYAL, 0)); m.point(x, y + 0.3f * l, z, half, alpha(ROYAL, on)); m.point(x, Math.max(0.03f, y), z, half * 0.7f, alpha(SKY, on)); m.ribbon(SOFT, false, 0.02f, 0.49f);
    }

    // ------------------------------------------------------------------ things put together from parts: H = where the whole stands and how it is turned
    private static final float[] H = new float[13];
    private static void base(float x, float y, float z, float scale) { H[0] = x; H[1] = y; H[2] = z; H[3] = sx; H[4] = sy; H[5] = sz; H[6] = ux; H[7] = uy; H[8] = uz; H[9] = fx; H[10] = fy; H[11] = fz; H[12] = scale; }
    /** px.. = a place of the whole, in its own blocks. */
    private static void on(float a, float b, float c) { a *= H[12]; b *= H[12]; c *= H[12]; px = H[0] + H[3] * a + H[6] * b + H[9] * c; py = H[1] + H[4] * a + H[7] * b + H[10] * c; pz = H[2] + H[5] * a + H[8] * b + H[11] * c; }
    /** Turned against the whole. */
    private static void tilt(float yaw, float pitch, float roll) {
        turn(yaw, pitch, roll); float a = sx, b = sy, c = sz; sx = H[3] * a + H[6] * b + H[9] * c; sy = H[4] * a + H[7] * b + H[10] * c; sz = H[5] * a + H[8] * b + H[11] * c;
        a = ux; b = uy; c = uz; ux = H[3] * a + H[6] * b + H[9] * c; uy = H[4] * a + H[7] * b + H[10] * c; uz = H[5] * a + H[8] * b + H[11] * c; a = fx; b = fy; c = fz; fx = H[3] * a + H[6] * b + H[9] * c; fy = H[4] * a + H[7] * b + H[10] * c; fz = H[5] * a + H[8] * b + H[11] * c;
    }

    // ------------------------------------------------------------------ Old North Wind (80 / 34 to 56)
    /** Tick, cheeks, lids (1 = shut), brows (+ up), mouth open, how far he leans to you, how far back the head goes. */
    private static final float[][] OLD = {{0, 0, 0.9f, 0, 0.4f, 0, 0}, {14, 0, 0.85f, 0, 0.4f, 0, 0}, {18, 0, 0.12f, 0.30f, 0.4f, 0.1f, -0.05f}, {22, 0.1f, 0.15f, 0.36f, 0.95f, 0, 0.02f}, {31, 1, 0.5f, -0.02f, 0.28f, -0.5f, 0.17f}, {33, 1.06f, 0.6f, -0.12f, 0.22f, -0.55f, 0.18f}, {36, 0.72f, 0.42f, -0.22f, 1.15f, 0.95f, -0.17f}, {53, 0.35f, 0.5f, -0.20f, 1.05f, 0.8f, -0.14f},
            {58, 0, 0.35f, 0.05f, 0.45f, 0.2f, 0}, {60, 0.35f, 0.95f, -0.1f, 0.8f, 0.7f, -0.12f}, {62, 0, 0.5f, 0.2f, 0.4f, 0.1f, 0.05f}, {64.5f, 0.3f, 0.95f, -0.1f, 0.75f, 0.5f, -0.08f}, {68, 0.12f, 0.55f, 0.34f, 0.5f, 0, 0.06f}, {80, 0.12f, 0.6f, 0.36f, 0.5f, 0, 0.08f}};
    private static void northWind(MagicMesh m, float t) {
        final float S = 1.22f; float come = ease((t - 3) / 14), gone = smooth((t - 67) / 12), h = 1.02f - gone * 1.02f, blow = smooth((t - 32) / 2) * (1 - smooth((t - 53) / 6)), shake = blow * 0.05f * sin(t * 2.7f);
        float cheek = key(OLD, t, 1), lid = key(OLD, t, 2), brow = key(OLD, t, 3), mouth = key(OLD, t, 4), lean = key(OLD, t, 5), back = key(OLD, t, 6), y = 5.7f + 0.35f * come + 0.10f * sin(t * 0.12f) - 0.3f * Math.max(0, lean);
        // the cold comes first: their breath stands white in the air, frost on the grass
        for (int i = 0; i < 3; i++) { float f = (t - 2 - 5 * i) / 12; if (f > 0 && f < 1 && t < 32) fluff(m, i, f, 0.05f * i, 1.72f + 0.25f * f, 0.55f + 0.8f * f, 0.24f, WHITE, 0xFFB9C8EA, 0.85f); }
        float frost = smooth((t - 34) / 10) * (1 - smooth((t - 66) / 13));
        if (frost > 0) for (int i = 0; i < 7; i++) { float z = 1.6f + 1.9f * i, on = clamp((t - 33) * 0.55f - i) * frost; m.sign(SOFT, false, 0.5f * sin(i * 2.4f), 0.03f + 0.004f * i, z, 0, 1, 0, 1.5f + 0.42f * i, i, alpha(0xFFE6EEFF, 0.62f * on)); }
        // the clouds he comes out of, and falls back to
        float part = smooth((t - 64) / 14); for (int i = 0; i < 6; i++) {
            float a = (i - 2.5f) / 2.5f, g = ease((t - 1 - i % 3) / 11) * (1 - smooth((t - 70 - i % 3) / 8)); if (g <= 0.02f) continue; tint = SLATE; dye = 0.18f; turn(i * 1.1f, 0, 0);
            soft(m, ArchonModels.PUFF, a * (2.7f + 1.6f * part), 3.1f + 0.7f * a * a + 0.12f * sin(t * 0.15f + i) + (0.5f + 0.3f * (i % 2)) * part, -4.6f + 0.8f * (i % 2) - part, 1.9f * g, 1.7f * g, 1.7f * g, t + 6 * i, 1 - part * part, 0);
        }
        dye = 0;
        if (come > 0.02f && h > 0.02f) {
            turn(0, back - 0.10f, 0.035f * sin(t * 0.09f) + shake); float Z = -5.2f + 1.7f * come + 0.75f * lean; base(shake, y, Z, S * (0.35f + 0.65f * come) * (1 + 0.05f * gone)); breath = 0.012f; float k = H[12], fade = 0.32f * gone * (1 - gone) * 4 * 0.3f;
            part(m, ArchonModels.OLD_FACE, 0, 0, 0, 0, 0, 0, 1, 1, 1, t, h, fade); breath = 0.035f; part(m, ArchonModels.OLD_HAIR, 0, 0.02f * sin(t * 0.3f), -0.15f, 0.05f * sin(t * 0.17f), 0.14f * blow, 0, 1, 1, 1 + 0.12f * blow, t, h, fade);
            float puff = 0.60f + 0.62f * cheek; for (int s = -1; s <= 1; s += 2) {
                part(m, ArchonModels.OLD_CHEEK, s * (1.28f + 0.34f * cheek), -0.36f + 0.05f * cheek, 1.02f + 0.16f * cheek, s * 0.42f, 0, 0, puff * 1.02f, puff, puff, t, h, 0);
                float blink = clamp(lid + (t > 24 && t < 26 || t > 71 && t < 73 ? 1 : 0)); part(m, ArchonModels.OLD_EYE, s * 0.80f, 0.74f, 1.10f, s * 0.12f, -0.10f - 0.12f * lean, 0, 1, 1, 1, t, h, 0); part(m, ArchonModels.OLD_LID, s * 0.80f, 0.74f, 1.10f, s * 0.12f, 1.05f - 1.45f * blink, 0, 1.06f, 1.06f, 1.06f, t, h, 0);
                part(m, s > 0 ? ArchonModels.OLD_BROW_L : ArchonModels.OLD_BROW_R, s * 0.22f, 1.20f + 0.8f * brow, 1.74f, s * 0.12f, 0, s * (0.75f * brow + 0.08f), 1, 1, 1, t, h, 0);
                part(m, s > 0 ? ArchonModels.OLD_STACHE_L : ArchonModels.OLD_STACHE_R, s * 0.12f, -0.60f + 0.14f * mouth, 2.0f, s * (0.10f + 0.4f * blow), 0.10f * blow, s * (0.22f * mouth - 0.12f + 0.06f * sin(t * 0.5f) * (1 + 3 * blow)), 1, 1, 1, t, h, 0);
            }
            part(m, ArchonModels.OLD_LIPS, 0, -1.12f - 0.12f * mouth, 1.88f + 0.12f * clamp(1.2f - mouth), 0, -0.05f, 0, 0.55f + 0.75f * mouth, 0.35f + 1.05f * mouth, 1.1f, t, h, 0);
            for (int i = 0; i < 7; i++) { float a = (i - 3) / 3f, b = Math.abs(a), w = 0.10f * sin(t * 0.22f + i * 1.3f) * (1 + 2 * blow); part(m, ArchonModels.OLD_LOCK, a * 1.42f, -1.72f + 0.72f * b * b - 0.18f * mouth, 1.12f - 0.55f * b, a * 0.7f, w + 0.24f * blow + 0.04f * lean, -a * 0.28f, 1.05f - 0.12f * b, 1.05f - 0.25f * b, 1.05f, t, h, 0); }
            breath = 0.03f; on(0, -1.25f, 2.2f);
        } else { px = 0; py = y - 1.4f; pz = -1; }
        float X0 = px, Y0 = py, Z0 = pz;
        // he draws in air from everywhere before him
        float in = smooth((t - 21) / 3) * (1 - smooth((t - 31) / 2)); if (in > 0) for (int i = 0; i < 6; i++) {
            float f = frac(t * 0.10f + i * 0.17f), a = i * 1.05f + 0.3f; int n = 7; for (int j = 0; j <= n; j++) { float q = clamp(1 - f * 1.25f + 0.30f * j / n), c = q * q; X[j] = X0 + sin(a) * 4.2f * c; Y[j] = Y0 + cos(a) * 2.4f * c; Z[j] = Z0 + 6.5f * q; }
            band(m, WISP, n, 0.22f, 1, 0, in * smooth(f * 5), WHITE);
        }
        // the blast: white and blue bands that open out over eight blocks, one after the other
        if (blow > 0) {
            for (int i = 0; i < 7; i++) {
                float a = ((i * 3) % 7 - 3f) / 3f, own = t - 32.0f - 0.5f * i, dx = 3.6f * a, dy = 0.7f + 2.9f * frac(i * 0.618f + 0.2f) - Y0, dz = 11.0f + 1.6f * (i % 3) - Z0, l = len(dx, dy, dz), s = i % 2 == 0 ? 1 : -1, w = t * 0.16f + i; dx /= l; dy /= l; dz /= l;
                if (own > 0) gust(m, i % 3 == 1 ? WIND : GALE, X0, Y0, Z0, dx + 0.02f * sin(w), dy, dz, i % 4 == 3 ? s : 0, i % 4 == 3 ? 0 : s, 0, l, 1.0f + 0.25f * (i % 3), 0.45f * sin(w * 0.9f), 0.42f + 0.10f * (i % 3), ease(own / 6), -t * 0.10f, blow * 1.1f);
            }
            for (int i = 0; i < 4; i++) {
                int n = m.some(9, 6); float own = t - 33.5f - i * 1.5f, f = own < 0 ? -1 : own / 9 - (int) (own / 9); if (f < 0 || own > 23) continue;
                float a = ((i * 3) % 4 - 1.5f) / 1.5f, ey = 0.5f + 2.6f * frac(i * 0.618f), run = 1.3f * f;
                for (int j = 0; j <= n; j++) { float q = Math.max(0.02f * j / n, run - 0.38f + 0.38f * j / n), w = 0.3f * q * sin(q * 9 + i * 1.9f - t * 0.25f); X[j] = X0 + 3.6f * a * q + w; Y[j] = Math.max(0.3f, mix(Y0, ey, Math.min(1, q * 1.3f)) + 0.6f * w); Z[j] = Z0 + (14.4f - Z0) * q; }
                band(m, i % 2 == 0 ? GALE : WIND, n, 0.36f * (0.5f + 0.9f * run), 1, -t * 0.09f, 1.15f * smooth(f * 8) * (1 - smooth((f - 0.65f) / 0.35f)), WHITE);
            }
            // hail and snow in it
            int n = m.some(9, 5); for (int i = 0; i < n; i++) {
                float f = frac(t * 0.085f + rnd(i, 60)), a = 2 * rnd(i, 61) - 1, x = X0 + 4.1f * a * f, z = Z0 + (14.5f - Z0) * f, yy = Math.max(0.16f, mix(Y0, 0.2f + 2.6f * rnd(i, 62), clamp(f * 1.6f)) - 1.1f * f * f); turn(i + t * 0.6f, t * 0.5f, 0); put(m, ArchonModels.HAIL, x, yy, z, (0.10f + 0.10f * rnd(i, 63)) * blow * clamp((1 - f) * 7));
            }
            n = m.some(18, 10); for (int i = 0; i < n; i++) { float f = frac(t * (0.05f + 0.03f * rnd(i, 64)) + rnd(i, 65)), a = 2 * rnd(i, 66) - 1, w = 0.3f * sin(t * 0.4f + i); m.sprite(SPARK, false, X0 + 4.6f * a * f + w, Math.max(0.1f, mix(Y0, 3.8f * rnd(i, 67), clamp(f * 1.8f))), Z0 + (15 - Z0) * f, 0.13f + 0.08f * rnd(i, 68), i, alpha(WHITE, blow * clamp(f * 6) * clamp((1 - f) * 5))); }
        }
        // it strikes, rolls snow before it and leaves it lying
        burst(m, 8, 71, (t - 34) / 16, 0, 5.2f, 0.8f, 2.8f, 2.0f, 1.25f, WHITE, 0xFF7F92C6, 0.95f);
        for (int i = 0; i < 9; i++) { float f = (t - 35 - i % 3 * 3) / 17, a = (i - 4) / 4f; fluff(m, i + 90, f, a * (2.4f + 2.6f * ease(f)), 0.4f, 5.5f + 8 * ease(f) + 0.8f * (i % 2), 1.15f, WHITE, 0xFF7F92C6, 0.95f); }
        // two coughs
        for (int i = 0; i < 8; i++) { float f = (t - (i < 4 ? 59.2f : 63.8f) - 0.3f * (i % 4)) / 11; fluff(m, i + 120, f, X0 + 0.35f * sin(i * 2.1f) * (1 + 2 * f), Y0 + 0.3f * f + 0.2f * cos(i * 1.7f), Z0 + 0.4f + 2.4f * ease(f) + 0.3f * (i % 4), 0.5f, WHITE, 0xFF9FB0DA, 0.95f); }
        // small clouds are what is left of him
        for (int i = 0; i < 10; i++) { float f = (t - 67 - 0.5f * i) / (12.5f - 0.5f * i); fluff(m, i + 140, f, 2.4f * sin(i * 2.4f) * (1 + 0.5f * f), y - 1.6f + 0.42f * i + 0.8f * f, Z0 - 2.2f + 0.6f * cos(i * 2.4f), 1.1f, WHITE, 0xFF9FB0DA, 0.95f); }
    }
    /** A part of the whole at H: its place, how it is turned against it, its size along its own axes. */
    private static void part(MagicMesh m, Props.Model d, float a, float b, float c, float yaw, float pitch, float roll, float wide, float high, float deep, float t, float h, float fade) { on(a, b, c); tilt(yaw, pitch, roll); float k = H[12]; soft(m, d, px, py, pz, wide * k, high * k, deep * k, t, h, fade); }

    // ------------------------------------------------------------------ One Column, Then the Next (56 / 16 to 30)
    private static void columns(MagicMesh m, float t) {
        final int N = 7; final float FIRST = 2.95f, STEP = 2.6f, FALL = 4.6f;
        float front = 21 * clamp((t - 0.5f) / 10), shore = smooth((t - 42) / 13);
        for (int i = 0; i < 9; i++) { float z = 2.4f + 2.3f * i, f = (t - 0.6f - z * 0.42f) / 17, a = 0.9f * (i % 2 == 0 ? 1 : -1); fluff(m, i + 200, f, a * (0.7f + 0.8f * ease(f)), 0.25f, z, 0.95f, WHITE, SHADE, 0.95f); }      // the cloud that runs along the line
        for (int i = 0; i < N; i++) {
            float s = 0.86f + 0.075f * i, z = FIRST + STEP * i, g = clamp((t - 1.5f - 1.35f * i) / 7), up = g < 1 ? 1.07f * smooth(g * 1.02f) - 0.07f * g * g : 1; if (g <= 0) continue;
            float hit = 15.6f + 2.35f * i, q = clamp((t - hit) / FALL), lean = 1.5708f * (0.10f * q + 0.90f * (float) Math.pow(q, 2.5)), l = Math.max(0, t - hit - FALL), jump = l > 0 ? 0.16f * s * Math.abs(sin(l * 0.9f)) * (float) Math.exp(-l * 0.35f) : 0, gone = smooth((t - 41 - 0.7f * i) / 9.5f), H = 4.42f * s;
            float low = -H * (1 - up) - 0.1f * (1 - g), c = cos(lean), d = sin(lean), melt = gone >= 0.99f ? 1 : gone;
            turn(0.35f * i, 0, 0); if (melt < 1) put(m, ArchonModels.COL_FOOT, 0, low, z, s, -99, 99, 0, 0, melt);
            for (int k = 0; k < 4 && melt < 1; k++) {
                float h = (k < 3 ? 0.5f + k : 3) * s, y0 = 0.46f * s * (1 - smooth(q)), py = y0 + h * c + 0.60f * s * d, pz = z + 0.60f * s + h * d - 0.60f * s * c, side = (i + k) % 2 == 0 ? 1 : -1, r = l > 0 ? (k == 3 ? 0.45f : 0.55f + 1.7f * rnd(k, i)) * ease(l / (9 + 4 * rnd(i, k))) : 0, a = side * r / (0.6f * s), yaw = 0.35f * side * rnd(k + 3, i) * clamp(r);
                float dx = sin(yaw) * d, dz = cos(yaw) * d; stem(dx, c, dz, sin(a) * c * 0 + cos(a) * cos(yaw), sin(a) * d, -sin(a) * c - cos(a) * sin(yaw) * d);
                put(m, k == 3 ? ArchonModels.COL_HEAD : k == 1 && i % 3 == 1 || k == 2 && i % 3 == 2 ? ArchonModels.COL_CHIP : ArchonModels.COL_DRUM, side * r, low + py + (k == 1 ? jump : jump * 0.5f), pz + (k == 3 ? 0.35f * clamp(l * 0.3f) : 0.07f * k * clamp(l * 0.2f)), s, -99, 99, 0, 0, melt);
            }
            // a ribbon blows from the third one
            if (i == 2 && g > 0.6f && gone < 1) {
                float hy = low + (0.46f * s) * (1 - smooth(q)) + 3.05f * s * c + 0.6f * s * d, hz = z + 0.6f * s + 3.05f * s * d - 0.6f * s * c; int n = m.some(10, 6);
                for (int j = 0; j <= n; j++) { float f = j / (float) n; X[j] = 0.5f + 1.6f * f; Y[j] = Math.max(0.2f, hy - 0.5f * f * f + 0.22f * f * sin(f * 6 - t * 0.45f)); Z[j] = hz - 2.6f * f + 0.4f * f * sin(f * 5 - t * 0.38f + 1); }
                X[0] = 0.3f; band(m, WIND, n, 0.32f, 1, 0, smooth((g - 0.6f) * 3) * (1 - gone), WHITE);
            }
            // where it comes down: white dust and wind to both sides
            for (int k = 0; k < 4; k++) { float f = (t - hit - FALL + 0.4f) / (12 + i * 0.4f), side = k % 2 == 0 ? 1 : -1; fluff(m, i * 5 + k, f, side * (0.8f + (1.5f + 0.16f * i) * ease(f)), 0.2f + 0.5f * f, z + (k < 2 ? 1.3f : 3.1f) * s, 1.0f + 0.10f * i, WHITE, SHADE, 0.95f); }
            if (i % 3 == 0) for (int side = -1; side <= 1; side += 2) { float f = (t - hit - FALL) / 12; if (f > 0 && f < 1) gust(m, GALE, side * 0.8f, 0.4f, z + 2.2f * s, side, 0.10f, 0.25f, 0, 1, 0, 2.6f + 0.22f * i, 0.60f, 0.2f, 0.30f, ease(f * 1.6f), t * 0.05f, 1 - f * f * f); }
            // the pieces are cloud in the end
            for (int k = 0; k < 2; k++) { float f = (t - 42.5f - 0.5f * i - 1.5f * k) / 9.5f; fluff(m, i * 3 + k + 60, f * 1.08f, (k == 0 ? -0.7f : 0.8f), 0.4f + 0.9f * f, z + (1.2f + 1.7f * k) * s, 0.9f, WHITE, SHADE, 0.9f); }
        }
        float tap = clamp(1 - Math.abs(t - 16.2f) / 2.2f); if (tap > 0) m.sprite(SPARK, true, -0.42f, 1.75f, 2.1f, 0.9f * tap, 0, alpha(GOLD, tap));
    }

    // ------------------------------------------------------------------ It Rains Upwards (62 / 18), round 0, 0, 8
    private static void upwards(MagicMesh m, float t) {
        final float CZ = 8; float full = smooth((t - 30) / 8), drop = clamp((t - 44.5f) / 4), poured = smooth((t - 46) / 5), out = smooth((t - 52) / 9), quiver = full * (1 - drop) * 0.05f * sin(t * 2.3f);
        // the cloud: it grows with what it gets, flat side down, and hangs there full
        float g = ease((t - 11) / 17); if (g > 0 && out < 1) {
            float w = 1.28f * (0.35f + 0.65f * g) * (1 + 0.10f * full - 0.22f * poured) * (1 + quiver), h = 1.15f * (0.30f + 0.70f * g) * (1 + 0.25f * full - 0.45f * poured); turn(0.15f, 0, 0); tint = 0xFF2E3C6E; dye = 0.42f * g * (1 - 0.8f * poured); breath = 0.03f; soft(m, ArchonModels.RAIN_CLOUD, 0, 6.0f - 0.25f * full + 0.25f * poured, CZ, w, h, w, t, 1.05f - 1.05f * out, 0); dye = 0;
        }
        // small ones first: they lift off the grass and hang at the knee
        float hang = smooth((t - 1) / 7) * (1 - smooth((t - 17) / 4)); int n = m.some(26, 14); breath = 0.05f;
        if (hang > 0) for (int i = 0; i < n; i++) { float a = i * 2.4f, r = 5.2f * (float) Math.sqrt((i + 0.5f) / n), late = clamp((t - 1 - 4 * rnd(i, 80)) / 6), y = 0.1f + (0.55f + 0.25f * rnd(i, 81)) * ease(late) + 0.06f * sin(t * 0.3f + i) + 3 * smooth((t - 16) / 5) * rnd(i, 82); if (late > 0) { float w = hang * late, x = sin(a) * r, z = CZ + cos(a) * r, k = 0.11f + 0.05f * rnd(i, 83); m.point(x, y - 0.45f, z, 0.01f, alpha(ROYAL, 0)); m.point(x, y - 0.12f, z, k * 0.75f, alpha(ROYAL, w)); m.point(x, y + 0.04f, z, k, alpha(0xFF4A8CF4, w)); m.point(x, y + 0.16f, z, k * 0.4f, alpha(PALE, w)); m.ribbon(SOFT, false, 0.02f, 0.49f); m.sprite(SOFT, false, x, y + 0.06f, z, k * 0.45f, 0, alpha(WHITE, w)); } }
        // then it rains the wrong way: heavy drops with their tails below, and long blue strings between them
        float rain = smooth((t - 16.5f) / 2) * (1 - smooth((t - 38) / 4)); n = m.some(8, 5); breath = 0.09f;
        if (rain > 0) for (int i = 0; i < n; i++) {
            float own = t - 17 - 9 * rnd(i, 84), life = 11 - 3.5f * clamp((t - 17) / 16), f = own <= 0 ? 0 : own / life - (int) (own / life); if (f <= 0 || own <= 0) continue;
            float a = i * 2.4f + 0.7f, r = 4.6f * (float) Math.sqrt((i + 0.6f) / n), y = 0.3f + 5.6f * (0.35f * f + 0.65f * f * f), k = (0.62f + 0.42f * rnd(i, 85)) * smooth(f * 5) * (1 - 0.6f * smooth((f - 0.85f) / 0.15f)); turn(i, 0, 0); soft(m, ArchonModels.BEAD, sin(a) * r * (1 - 0.35f * f), y, CZ + cos(a) * r * (1 - 0.35f * f), k, k * (1 + 0.5f * f), k, t * 1.6f + i * 3, rain * 1.3f, 0);
        }
        n = m.some(15, 8); if (rain > 0) for (int i = 0; i < n; i++) { float f = frac(t * (0.085f + 0.04f * rnd(i, 86)) + rnd(i, 87)), a = i * 2.4f, r = 5.0f * (float) Math.sqrt((i + 0.5f) / n) * (1 - 0.3f * f), y = 5.6f * f; string(m, sin(a) * r, y, CZ + cos(a) * r, -1.7f, 0.09f + 0.05f * rnd(i, 88), rain * clamp(f * 6) * clamp((1 - f) * 7)); }
        // it breaks out of the ground: that is the blow
        n = m.some(8, 5); breath = 0.09f; for (int i = 0; i < n; i++) {         // whole columns of water that leap out of the grass, a heavy head and a long tail below
            float f = (t - 15.8f - (i == 0 ? 0 : 0.2f + 4.2f * rnd(i, 94))) / 9; if (f <= 0 || f >= 1) continue; float a = i * 2.4f, r = i == 0 ? 0 : 1.2f + 3.0f * rnd(i, 95), k = (i == 0 ? 1.5f : 0.75f + 0.4f * rnd(i, 96)) * smooth(f * 6) * (1 - 0.5f * smooth((f - 0.8f) / 0.2f)), h = k * (1.5f + 1.7f * sin(PI * f)); turn(i * 1.3f, 0.10f * sin(i * 2.1f), 0.10f * cos(i * 1.7f));
            soft(m, ArchonModels.BEAD, sin(a) * r * (1 - 0.3f * f), 0.2f + 5.6f * f * (0.55f + 0.45f * f), CZ + cos(a) * r * (1 - 0.3f * f), k, h, k, t * 1.5f + i * 2, 1.3f, 0); }
        burst(m, 6, 235, (t - 16.8f) / 10, 0, CZ, 1.2f, 3.0f, 0.7f, 0.7f, 0xFFEAF4FF, 0xFF4A82E0, 0.9f);
        // those who stand there hang in big wobbling drops
        float bub = smooth((t - 18) / 4) * (1 - smooth((t - 45) / 2)); if (bub > 0) for (int i = 0; i < 3; i++) {
            float a = 2.1f * i + 0.3f, r = i == 0 ? 0 : 3.0f, x = sin(a) * r, z = CZ + cos(a) * r, y = 1.15f + (0.7f + 0.3f * i) * smooth((t - 20) / 16) + 0.10f * sin(t * 0.25f + i * 2), w = 0.10f * sin(t * 0.55f + i), k = (1.35f - 0.12f * i) * bub;
            for (int j = 0; j <= 6; j++) { float b = PI * j / 6; m.ring(-cos(b) * k * (1 + w), sin(b) * k * (1 - 0.6f * w) + 0.02f, j < 3 ? ROYAL : 0xFF4A8CF4); } m.turned(SOFT, false, x, y, z, 0.12f * sin(t * 0.2f), 1, 0, 11, 0.01f, 0.01f, 0.5f, 0.5f, 0, RIM);
            m.sprite(SOFT, false, x - 0.35f * k, y + 0.5f * k, z + 0.35f * k, 0.26f * k, 0, alpha(WHITE, 0.9f * bub)); m.sprite(SOFT, false, x + 0.35f * k, y + 0.5f * k, z - 0.35f * k, 0.26f * k, 0, alpha(WHITE, 0.9f * bub));
        }
        // it thinks about it, and lets go of everything at once
        float pour = smooth((t - 44.6f) / 1) * (1 - smooth((t - 50.5f) / 3)); n = m.some(12, 8); breath = 0.05f;
        if (pour > 0) for (int i = 0; i < n; i++) { float f = clamp((t - 44.6f - 1.6f * rnd(i, 90)) / 3.4f), a = i * 2.4f, r = 4.1f * (float) Math.sqrt((i + 0.5f) / n), k = 0.95f + 0.4f * rnd(i, 91); if (f <= 0 || f >= 1) continue; turn(i, PI, 0); soft(m, ArchonModels.BEAD, sin(a) * r, 5.7f * (1 - f * f) + 0.4f, CZ + cos(a) * r, k, k * 1.5f, k, t + i, 1, 0); }
        n = m.some(30, 14); if (pour > 0) for (int i = 0; i < n; i++) { float f = frac(t * 0.27f + rnd(i, 92)), a = i * 2.4f + 1, r = 4.8f * (float) Math.sqrt((i + 0.5f) / n); string(m, sin(a) * r, Math.max(0.1f, 5.8f * (1 - f)), CZ + cos(a) * r, 2.6f, 0.13f, pour * clamp(f * 6)); }
        crown(m, 0, CZ, (t - 48) / 12, 1.7f, 4.0f, 1.0f, t); burst(m, 9, 230, (t - 48) / 12.5f, 0, CZ, 1.6f, 3.6f, 1.6f, 1.0f, WHITE, 0xFF5C86DA, 0.95f);
    }
    /** A splash that stands up like a crown and falls back; f 0..1. */
    private static void crown(MagicMesh m, float x, float z, float f, float from, float to, float high, float t) { if (f <= 0 || f >= 1) return; turn(x + 0.3f, 0, 0); float w = mix(from, to, ease(f)); breath = 0.04f; soft(m, ArchonModels.SPLASH, x, -0.05f, z, w, high * sin(PI * (float) Math.pow(f, 0.62f)) + 0.05f, w, t, 1.25f * (1 - f * f * f), 0.25f * f); }
    /** A string of water of length l along y (below nought = it hangs under its head). */
    private static void string(MagicMesh m, float x, float y, float z, float l, float half, float on) {
        if (on <= 0.03f) return;
        m.point(x, Math.max(0.03f, y + l), z, half * 0.2f, alpha(ROYAL, 0)); m.point(x, Math.max(0.03f, y + 0.35f * l), z, half * 0.9f, alpha(ROYAL, on)); m.point(x, y, z, half, alpha(0xFF4A8CF4, on)); m.point(x, Math.max(0.02f, y - 0.10f * l), z, half * 0.3f, alpha(PALE, on)); m.ribbon(SOFT, false, 0.02f, 0.49f);
    }

    // ------------------------------------------------------------------ Storm Kept in Jars (48 / 17 to 27)
    private static final float[] SPOT = {-3.2f, 8.0f, -0.9f, 10.0f, 1.6f, 9.0f, 3.8f, 7.4f, 0.4f, 6.0f};
    private static void jars(MagicMesh m, float t) {
        float in = ease(t / 6), away = smooth((t - 24) / 9), many = m.places < 0 ? 5 : m.foes();
        breath = 0.04f; if (away < 1) for (int i = 0; i < 2; i++) { turn(2.45f, 0, 0.05f * sin(t * 0.2f + i)); soft(m, ArchonModels.PUFF, 1.35f + 1.35f * i, 0.30f + 0.05f * sin(t * 0.23f + 2 * i), -0.95f - 1.35f * i, 0.95f * in, 1.0f * in, 1.35f * in, t + 9 * i, 1 - away, 0); }
        for (int i = 0; i < 5; i++) {
            float x0 = 0.98f + 0.62f * i, y0 = 1.62f + 0.06f * (i % 2), z0 = -0.62f - 0.62f * i, go = 11.2f + 2.4f * i, land = 17 + 2.5f * i, f = (t - go) / (land - go), k = 0.80f * ease((t - 1.0f - 0.7f * i) / 4.5f), x1, y1, z1;
            if (m.places < 0) { x1 = SPOT[i * 2]; y1 = 0; z1 = SPOT[i * 2 + 1]; } else if (m.places == 0) { x1 = (i - 2) * 1.7f; y1 = 0; z1 = 8 + (i % 2) * 1.6f; }
            else { int j = i % (int) many, twin = i / (int) many; x1 = m.place[j * 3]; y1 = m.place[j * 3 + 1]; z1 = m.place[j * 3 + 2]; if (many < 5) { float a = 2.399f * i + 0.6f, r = many == 1 ? (i == 0 ? 0.2f : 2.0f) : twin == 0 ? 0.2f : 1.7f; x1 += sin(a) * r; z1 += cos(a) * r; } }
            y1 += 1.05f;
            if (f < 1) {                                                         // it stands and trembles, then it sails off, turning over
                if (k <= 0.02f) continue; float e = clamp(f), wait = t - go > 0 ? 0 : clamp((t - 6) / 4), jig = 0.07f * wait * sin(t * 2.9f + i * 1.7f), x = mix(x0, x1, e), y = mix(y0, y1, e) + (2.1f + 0.3f * i) * 4 * e * (1 - e) * 0.62f + 0.07f * wait * Math.abs(sin(t * 1.7f + i)), z = mix(z0, z1, e), heading = (float) Math.atan2(x1 - x0, z1 - z0);
                turn(mix(2.45f, heading, clamp(e * 6)), -6.6f * e, jig); put(m, ArchonModels.JAR, x, y, z, k); float X0 = x + ux * 0.63f * k, Y0 = y + uy * 0.63f * k, Z0 = z + uz * 0.63f * k; if (wait > 0) { Y0 += 0.05f + 0.06f * Math.abs(sin(t * 3.3f + i)); }
                put(m, ArchonModels.LID, X0, Y0, Z0, k); if (wait > 0) m.sprite(SOFT, true, X0, Y0, Z0, 0.5f, 0, alpha(SKY, 0.8f * wait));
                if (f > 0) { int n = m.some(6, 4); for (int j = 0; j <= n; j++) { float b = Math.max(0, e - 0.42f * (n - j) / n); X[n - j] = mix(x0, x1, b); Y[n - j] = mix(y0, y1, b) + (2.1f + 0.3f * i) * 4 * b * (1 - b) * 0.62f; Z[n - j] = mix(z0, z1, b); } band(m, GALE, n, 0.24f, 1, 0, 1, WHITE); }
                continue;
            }
            float l = t - land; if (l > 20.5f) continue;
            // it breaks: shards, a white puff, and a whole small storm jumps out
            for (int j = 0; j < 7; j++) { float a = j * 0.9f + i, r = (0.5f + 1.6f * rnd(j, i)) * ease(l / 8), y = Math.max(0.05f, y1 + (0.45f + 0.25f * rnd(j, i + 5)) * l * 0.9f - 0.085f * l * l), s = 0.95f * (1 - smooth((l - 9) / 5)); if (s < 0.03f) continue; float still = y <= 0.051f ? 0 : 1; turn(a + l * 0.3f * still, l * 0.8f * still + (1 - still) * 1.5f, a); put(m, ArchonModels.SHARD, x1 + sin(a) * r, y, z1 + cos(a) * r, s); }
            for (int j = 0; j < 4; j++) { float a = TAU * j / 4 + i, fl = l / 9; fluff(m, i * 5 + j + 300, fl, x1 + sin(a) * (0.3f + 1.4f * ease(fl)), y1 - 0.4f, z1 + cos(a) * (0.3f + 1.4f * ease(fl)), 0.7f, WHITE, SLATE, 0.9f); }
            float pop = l < 5 ? 1.25f * ease(l / 3.2f) - 0.25f * smooth((l - 2.5f) / 2.5f) : 1, end = smooth((l - 14) / 6), S = 1.18f * pop * (1 + 0.35f * end), look = 0.95f * sin((l - 5) * 0.42f) * smooth((l - 5) / 2) * (1 - smooth((l - 13) / 2)), hy = y1 + 0.55f + 0.10f * sin(t * 0.4f + i) + 0.4f * end;
            float ey = (float) Math.atan2(m.eye(0) - x1, m.eye(2) - z1), bolt = l < 11 && (l % 3.6f) < 1.1f ? 1 : 0; turn(ey + look * 0.8f + 1.4f * end, 0, 0.10f * sin(t * 0.5f + i)); base(x1, hy, z1, S); tint = 0xFFBBD6FF; dye = 0.7f * bolt; soft(m, ArchonModels.CURL, x1, hy, z1, S, S, S * 0.9f, t * 1.5f + i, 1.05f * (1 - end), 0); dye = 0;
            on(0.04f, 0.62f, 0.36f); float a1 = (1 - end) * clamp(pop); m.sprite(SOFT, false, px, py, pz, 0.40f * S, 0, alpha(0xFF2E7BFF, a1)); m.sprite(SOFT, true, px, py, pz, 0.62f * S, 0, alpha(SKY, a1));
            for (int s = -1; s <= 1; s += 2) { float shut = l > 9 && l < 10 ? 0.2f : 1; on(-0.30f + 0.17f * s, -0.02f, 0.36f); m.sprite(SOFT, false, px, py, pz, 0.12f * S * shut, 0, alpha(WHITE, a1 * 1.0f)); }
            if (bolt > 0) { int beat = (int) (l / 3.6f) + 7 * i; for (int j = 0; j <= 5; j++) { float q = j / 5f, w = 0.8f * (rnd(j, beat) - 0.5f) * sin(PI * clamp(q + 0.1f)); on(-0.1f + w, -0.55f, 0); m.point(px, mix(hy - 0.3f, 0.06f, q), pz + 0.4f * (rnd(j, beat + 3) - 0.5f), 0.12f * (1 - 0.6f * q), 0xFFFFF0B0); } m.ribbon(SOFT, false, 0.02f, 0.49f); m.sprite(SOFT, true, x1, hy, z1, 2.4f, 0, alpha(SKY, 0.7f)); }
        }
        breath = 0.03f;
    }

    // ------------------------------------------------------------------ Rainbow Out of Turn (38 / 7): the arch lies along z through the caster, who rides on it
    private static final int[] SEVEN = {0xFFF0413C, 0xFFFF8E2B, 0xFFFFD63C, 0xFF46C45E, 0xFF35BDF2, 0xFF2D5FE6, 0xFF9147DC};
    private static final float ARCH = 7.5f, TALL = 2.05f, THICK = 0.17f;
    private static float bowK, bowC, bowUp; private static int paint = WHITE;
    /** q 0..1 along the arch from its back foot to its front foot. */
    private static void archBent(float q, float a, float e, int k) { float phi = PI * (1 - q), down = (1 - e) * THICK + bowK * THICK, c = cos(phi), s = sin(phi); W[k * 3] = a; W[k * 3 + 1] = Math.max(0.03f, (TALL * bowUp - down * (0.25f + 0.75f * bowUp)) * s); W[k * 3 + 2] = bowC + (ARCH - down) * c; }
    private static void rainbow(MagicMesh m, float t) {
        final float STAND = -0.75f; float C = STAND - 6.4f * smooth((t - 15) / 11), here = 0.5f + 0.5f * 0.066f, s1 = mix(here, 1, smooth((t - 1.2f) / 5.6f)), s0 = mix(here, 0, smooth((t - 1.8f) / 6)), grown = smooth((t - 1) / 4.5f);
        if (t < 5) { float w = sin(PI * clamp(t / 5)); m.sprite(SPARK, false, 0.1f, 0.25f, 0.55f, 0.75f * w, 0.3f, alpha(WHITE, w)); m.sprite(SOFT, true, 0.1f, 0.25f, 0.55f, 0.9f * w, 0, alpha(SKY, w)); }
        bowC = C; bowUp = smooth((t - 1.5f) / 4.5f); breath = 0;
        for (int k = 0; k < 7; k++) {                                            // its bands roll up from behind, one colour after the other
            float roll = clamp((t - 20.5f - 1.75f * k) / 6.5f), from = roll <= 0 ? s0 : mix(s0, 1, roll * roll * (3 - 2 * roll)); if (from >= 0.995f || s1 - from < 0.01f) continue; bowK = k; paint = SEVEN[k]; wayBow = true; float half = 0.44f + 0.165f * k;
            wayS = s1; soft(m, ArchonModels.BOW, 0, 0, 0, half * (0.6f + 0.4f * grown), s1 - from, 1, t, 1, 0); wayS = -1; wayBow = false; paint = WHITE;
            if (roll > 0) { archBent(from, 0, 0.5f, 0); float y = W[1], z = W[2]; for (int j = 0; j < 9; j++) { float g = j * 0.9f, r = 0.34f * (1 - 0.09f * j); X[j] = 0; Y[j] = Math.max(0.1f, y + 0.30f - cos(g) * r); Z[j] = z - sin(g) * r; } for (int j = 0; j < 8; j++) { int c0 = j % 2 == 0 ? SEVEN[k] : blend(SEVEN[k], WHITE, 0.25f); m.node(-half, Y[j], Z[j], 0.47f, 0.56f, c0); m.node(half, Y[j], Z[j], 0.49f, 0.56f, c0); } m.net(KIT, false, 2); }
        }
        // clouds at both feet
        float feet = grown * (1 - smooth((t - 29) / 8)); breath = 0.05f; if (feet > 0.02f) for (int i = 0; i < 2; i++) { archBent(i == 0 ? mix(s0, 1, smooth((t - 21) / 7) * 0.9f) : s1, 0, 0, 0); float z = W[2] + (i == 0 ? -0.9f : 0.9f), k = i == 0 ? feet * (1 - smooth((t - 21) / 6)) : feet; turn(1.57f, 0, 0); soft(m, ArchonModels.PUFF, 0, Math.max(-0.1f, W[1] - 0.9f), z, 1.35f * k, 1.35f * k, 1.9f * k, t + 20 * i, 1, 0); }
        // spray in all colours to both sides
        float run = smooth((t - 4) / 3) * (1 - smooth((t - 25) / 6)); int n = m.some(34, 16); if (run > 0) for (int i = 0; i < n; i++) {
            float f = frac(t * (0.07f + 0.03f * rnd(i, 110)) + rnd(i, 111)), side = i % 2 == 0 ? 1 : -1, x = side * (1.0f + 2.3f * f), z = 4.5f - 9.5f * rnd(i, 112) - 3 * f, y = Math.max(0.08f, 1.0f + 2.4f * f - 3.4f * f * f + 0.6f * rnd(i, 113)), a = run * clamp(f * 6) * clamp((1 - f) * 4); int c = SEVEN[i % 7];
            m.point(x - side * 0.36f, y - 0.10f, z + 0.42f, 0.03f, alpha(c, 0)); m.point(x, y, z, 0.13f, alpha(c, a)); m.point(x + side * 0.05f, y + 0.01f, z - 0.05f, 0.05f, alpha(WHITE, a)); m.ribbon(SOFT, false, 0.02f, 0.49f);
        }
        // the front foot comes down on them
        float f = (t - 6.6f) / 13; if (f > 0 && f < 1) { burst(m, 9, 320, f, 0, C + ARCH - 0.2f, 0.9f, 2.5f, 1.8f, 1.05f, WHITE, 0xFF8FA6DC, 0.95f); for (int i = 0; i < 14; i++) { float a = TAU * i / 14, r = 0.6f + 3.2f * ease(f), y = 0.4f + 5.2f * f - 5.6f * f * f; m.sprite(SOFT, false, sin(a) * r, Math.max(0.1f, y * (0.6f + 0.5f * rnd(i, 330))), C + ARCH + cos(a) * r, 0.26f * (1 - f), 0, alpha(SEVEN[i % 7], 1 - f * f)); } }
        breath = 0.03f;
    }
    private static boolean wayBow;

    // ------------------------------------------------------------------ Wool of the Golden Ram (60 / 15)
    private static void fleece(MagicMesh m, float t) {
        final int LIGHT = 0xFFFFE9A6, LOW = 0xFFC98A2A;
        // a warm curl turns in the hand and does not stop growing; thrown up it unrolls
        float f = clamp((t - 6.5f) / 4), r0 = 0.10f + 0.34f * ease(t / 7) + 0.75f * smooth((t - 6) / 5), gone = smooth((t - 10.5f) / 2.5f), hx = t < 6 ? mix(0.75f, -0.04f, smooth(t / 6)) : -0.04f, hy = t < 6 ? mix(0.9f, 1.75f, smooth(t / 6)) : 1.75f + 0.1f * smooth((t - 5) / 2), hz = 0.5f;
        breath = 0.06f; if (gone < 1) { turn(1.571f, 0, 0); float c = cos(t * 0.55f), d = sin(t * 0.55f); ux = 1; uy = uz = 0; sx = 0; sy = c; sz = d; fx = 0; fy = -d; fz = c; float x = mix(hx, 0, f), y = mix(hy + r0 * 0.5f, 3.35f, ease(f)), z = mix(hz, -0.1f, f); soft(m, ArchonModels.ROLL, x, y, z, r0 * 1.7f, r0 * (1.5f + 1.6f * smooth((t - 6) / 4)), r0 * 1.7f, t, 1 - gone, 0); m.sprite(SOFT, true, x, y, z, r0 * 3, 0, alpha(GOLD, 0.8f * (1 - gone))); }
        // the great fleece comes down round the shoulders like a tent; what runs into it is pushed out again
        float lay = clamp((t - 9.6f) / 4.6f), end = clamp((t - 49) / 9.5f), on = 1.05f - 1.55f * end * end; if (lay <= 0) return;
        float over = 1 + 0.16f * sin(PI * clamp((t - 13.6f) / 4)) + 0.035f * sin(t * 0.17f), shake = smooth((t - 44) / 2) * smooth((52 - t) / 3) * sin((t - 44) * 2.3f), wide = mix(0.28f, 1, ease(lay)) * over * (1 + 0.06f * Math.abs(shake)), y = 1.9f * (1 - lay * lay), high = mix(0.45f, 1, lay);
        if (on > 0.02f) {
            glint = 0.1f + 2.9f * frac((t - 18) / 13); glow = t > 17 && t < 47 ? 0.75f : 0; tint = LIGHT; breath = 0.03f; turn(0.26f * shake, 0, 0.05f * shake); base(0, y, 0, 1); soft(m, ArchonModels.FLEECE, 0, y, 0, wide, high, wide, t, on, -0.22f * end); glow = 0;
            float grow = ease((t - 10f) / 4.6f), nod = 0.05f * sin(t * 0.21f) + 0.24f * sin(PI * clamp((t - 13) / 5)), hs = 1.42f * (0.2f + 0.8f * grow); if (end < 0.98f) {      // over their crown the ram looks out, its horns curl round its ears
                on(0, 2.92f * high + 0.03f * sin(t * 0.2f), 0.12f); tilt(0.22f * sin(t * 0.13f) * smooth((t - 20) / 5), -0.10f - nod, 0.10f * shake); base(px, py, pz, hs); put(m, ArchonModels.RAM, px, py, pz, hs, -99, 99, 0, 0, end);
                for (int s = -1; s <= 1; s += 2) { on(s * 0.34f, 0.52f, 0.06f); tilt(s * 0.24f, 0, -s * 0.10f); put(m, s > 0 ? ArchonModels.HORN_L : ArchonModels.HORN_R, px, py, pz, hs * 1.12f, -99, 99, 0, 0, end); }
            }
        }
        // the push: golden wool flies on all sides
        burst(m, 13, 340, (t - 14.4f) / 16, 0, 0, 2.2f, 2.9f, 2.2f, 1.25f, LIGHT, LOW, 0.95f);
        // fluff
        for (int i = 0; i < 6; i++) { float g = (t - 45.5f - 0.7f * i) / 9; fluff(m, i + 350, g, sin(i * 2.4f) * (2.0f + 1.2f * ease(g)), 0.9f + 0.7f * g + 0.2f * (i % 3), cos(i * 2.4f) * (2.0f + 1.2f * ease(g)), 0.55f, LIGHT, LOW, 0.95f); }
        for (int i = 0; i < 13; i++) { float g = (t - 49 - 0.35f * i) / (10.6f - 0.35f * i), a = i * 2.4f, r = 0.8f + 1.3f * rnd(i, 360) + 1.3f * ease(g); fluff(m, i + 360, g, sin(a) * r, 0.4f + 1.4f * rnd(i, 361) + 1.1f * g, cos(a) * r, 0.75f, LIGHT, LOW, 0.95f); }
        breath = 0.03f;
    }
    private static float glint, glow;

    // ------------------------------------------------------------------ A Windmill, No Hill (64 / 22), at 0, 0, 8
    private static final float[][] MILL = {{0, 0}, {5, 0}, {16, 0.5f}, {22, 3.2f}, {44, 14.2f}, {54, 16.9f}, {64, 17.2f}};
    private static void windmill(MagicMesh m, float t) {
        final float CZ = 8, S = 1.08f; float g = clamp((t - 1) / 9), out = clamp((t - 51.5f) / 11), on = 3.0f * (g < 1 ? smooth(g) : 1 - smooth(out)), pull = smooth((t - 15) / 6) * (1 - smooth((t - 43) / 7)), creak = (1 - smooth((t - 14) / 5) + smooth((t - 46) / 4)) * (1 - out) * 0.012f * sin(t * 1.9f);
        float side = (float) Math.atan2(m.eye(0), m.eye(2) - CZ) - PI, yaw = PI + 1.05f * sin(side), roll = key(MILL, t, 1); breath = 0;
        turn(yaw, 0.02f * sin(t * 0.8f) * pull, creak + 0.012f * sin(t * 1.3f) * pull); base(0, 0, CZ, S);
        if (on > 0.03f) {
            part(m, ArchonModels.MILL, 0, 0, 0, 0, 0, 0, 1, 1, 1, t, on, 0.32f);
            float open = 1.75f * smooth((t - 18) / 3) * (1 - (float) Math.pow(clamp((t - 48) / 4), 2.2)) + 0.14f * pull * sin(t * 1.4f); part(m, ArchonModels.MILL_DOOR, -0.45f, 0.10f, 1.93f, -open, -0.10f, 0, 1, 1, 1, t, on, 0.32f);
            part(m, ArchonModels.MILL_CAP, 0, 4.5f, 0, 0.04f * sin(t * 0.6f) * pull, 0, 0, 1, 1, 1, t, on - 0.32f * 4.5f, 0.32f);
            for (int i = 0; i < 8; i++) { on(0, 4.92f, 2.02f); tilt(0, 0, -roll - TAU * i / 8); float k = S * smooth((t - 3 - 0.5f * i) / 6); soft(m, ArchonModels.MILL_ARM, px, py, pz, k, k, k * (1 + 0.6f * pull), t, on - 0.32f * 4.9f, 0); }
        }
        // it comes out of the haze, and goes back into it
        for (int i = 0; i < 6; i++) { float a = TAU * i / 6, f = (t - 0.4f * i) / 14; fluff(m, i + 400, f, sin(a) * (2.0f + 0.7f * f), 0.6f + 0.95f * i * 0.9f, CZ + cos(a) * (1.9f + 0.7f * f), 1.35f, WHITE, 0xFFAEBCE0, 0.9f); f = (t - 51 - 0.5f * i) / (12.6f - 0.5f * i); fluff(m, i + 410, f, sin(a) * (1.5f + 0.9f * f), 6.4f - 1.05f * i, CZ + cos(a) * (1.5f + 0.9f * f), 1.25f, WHITE, 0xFFAEBCE0, 0.9f); }
        // the wind goes in, not out: broad bands that wind themselves to its foot, dust and grass with them
        if (pull > 0) {
            for (int i = 0; i < 9; i++) {
                int n = m.some(12, 7); float life = 10.5f, own = t - 14 - 1.15f * i, f = own <= 0 ? -1 : own / life - (int) (own / life); if (f < 0) continue; float a0 = i * 2.4f, y0 = 0.5f + 1.5f * (i % 3);
                for (int j = 0; j <= n; j++) { float q = f - 0.62f * j / n, r = 7.4f - 5.3f * q * (0.55f + 0.45f * q), a = a0 + 2.2f * q; X[j] = sin(a) * r; Y[j] = Math.max(0.25f, y0 * (1 - 0.55f * q) + 0.25f * sin(q * 7 + i)); Z[j] = CZ + cos(a) * r; }
                band(m, i % 3 == 2 ? GALE : WIND, n, 0.36f, 1.4f, t * 0.05f, 1.2f * pull * smooth(f * 4) * (1 - smooth((f - 0.78f) / 0.22f)), WHITE);
            }
            int n = m.some(30, 14); for (int i = 0; i < n; i++) { float f = frac(t * (0.05f + 0.03f * rnd(i, 120)) + rnd(i, 121)), q = f * f, r = 7.3f - 5.2f * q, a = i * 2.4f + 1.5f * q, y = 0.12f + (0.3f + 1.4f * rnd(i, 122)) * sin(PI * f); boolean grass = i % 3 == 0; float x = sin(a) * r, z = CZ + cos(a) * r, w = pull * clamp(f * 6) * clamp((1 - f) * 6); m.point(x, y, z, 0.02f, alpha(grass ? 0xFF4C8A2E : DUST, w)); m.point(x - 0.14f * sin(a) + 0.1f * cos(a), y + 0.05f * sin(t + i), z - 0.14f * cos(a) - 0.1f * sin(a), grass ? 0.07f : 0.10f, alpha(grass ? 0xFF76B548 : 0xFFC9B78E, w)); m.point(x - 0.34f * sin(a) + 0.2f * cos(a), y, z - 0.34f * cos(a) - 0.2f * sin(a), 0.02f, alpha(grass ? 0xFF4C8A2E : DUST, w)); m.ribbon(SOFT, false, 0.02f, 0.49f); }
        }
        // the sails strike, one after the other
        for (int i = 0; i < 4; i++) { float f = (t - 21.6f - 5.2f * i) / 11; if (f <= 0 || f >= 1) continue; on((i % 2 == 0 ? -1 : 1) * 1.0f, 0.5f, 2.5f); float x = px, z = pz; burst(m, i == 0 ? 9 : 6, 420 + 9 * i, f, x, z, 0.5f, 2.2f, 1.9f, 1.05f, WHITE, 0xFF8A97C4, 0.95f); }
        breath = 0.03f;
    }

    // ------------------------------------------------------------------ The Lyre Plays Itself (56 / 16, 24, 32)
    private static void lyre(MagicMesh m, float t) {
        final float S = 1.75f; float grow = ease((t - 3.5f) / 8.5f), out = smooth((t - 45) / 9), beat = 0;
        for (int i = 0; i < 3; i++) { float l = t - 13 - 8 * i; if (l > 0) beat = Math.max(beat, (float) Math.exp(-l * 0.22f)); }
        float yaw = 0.95f * sin((float) Math.atan2(m.eye(0), m.eye(2) + 3.1f)); turn(yaw, 0.02f * beat * sin(t * 2.2f), 0.012f * sin(t * 0.2f)); float behind = smooth((-m.eye(2) / Math.max(1e-3f, (float) Math.sqrt(m.eye(0) * m.eye(0) + m.eye(2) * m.eye(2))) - 0.72f) / 0.2f);      // seen from behind it hangs over the player instead of standing in front of them
        base(0, 3.4f * behind + 0.02f + 0.06f * sin(t * 0.15f) * grow, -3.1f, S * (1 + 0.03f * beat));
        if (grow > 0.02f && out < 0.99f) { float hot = 0.5f * (1 - grow) + 0.22f * beat; put(m, ArchonModels.LYRE, H[0], H[1], H[2], H[12], -1, 5.2f * grow, hot, 0xFFFFE6A0, out); }
        // four strings of light: first there is nothing but them
        for (int i = 0; i < 4; i++) {
            float in = ease((t - 0.4f - 0.9f * i) / 4.5f), end = i == 3 ? smooth((t - 50) / 5) : smooth((t - 43 - i) / 5), a = 0.012f + 0.02f * clamp(1 - t / 14) + 0.13f * beat * (i % 2 == 0 ? 1 : -0.8f) + (i == 3 && t > 43 ? 0.10f * (1 - end) * (0.6f + 0.4f * sin(t * 0.7f)) : 0), x = -0.45f + 0.30f * i, top = 3.3f * in; if (in <= 0.02f || end >= 1) continue;
            for (int k = 0; k < 2; k++) { for (int j = 0; j <= 8; j++) { float q = j / 8f, w = a * sin(PI * q) * sin(t * 2.6f + i * 1.9f); on(x + w, mix(grow > 0.4f ? 1.05f : 0.05f, top, q), 0.36f * (1 - 0.7f * q) * grow); m.point(px, py, pz, k == 0 ? 0.12f : 0.32f, alpha(k == 0 ? (beat > 0.3f ? WHITE : 0xFFBFE0FF) : SKY, (k == 0 ? 1 : 0.75f) * (1 - end))); } m.ribbon(SOFT, k == 1, 0.02f, 0.49f); }
        }
        // three chords: every time the strings leave the lyre twice, bowed like a sail in the wind, a tall body of blue and gold sound between them; each is bigger than the last and goes another way
        on(0, 2.2f, 0.4f); float ox = px, oy = py, oz = pz;
        for (int i = 0; i < 3; i++) {
            float l = t - 12.6f - 8 * i, f = l / (14.5f + i); if (f <= 0 || f >= 1) continue;
            float e = ease(f * 1.12f), far = 6.0f + 0.7f * i, wide = mix(0.6f, 2.0f + 0.5f * i, e), T = mix(1.5f, 2.45f + 0.35f * i, e), on = 1.25f * (1 - f * f * f * f), pop = 1 - clamp(l / 5); int n = m.some(5, 4), v0 = m.some(7, 5); float[] c = CELL[WAVE];
            for (int s = 0; s < 2; s++) {
                float A = (i == 0 ? 0 : i == 1 ? 0.58f : -0.58f) + s * PI, dx = sin(A), dz = cos(A), over = smooth(((dx * m.eye(0) + dz * m.eye(2)) / Math.max(1e-3f, (float) Math.sqrt(m.eye(0) * m.eye(0) + m.eye(2) * m.eye(2))) - 0.83f) / 0.1f) * e /* the one that comes towards your eye goes over the player's head, so that it never hides them; slimmer, a sail and not a ball */, W = wide * (1 - 0.42f * over), X0 = mix(ox, dx * far, e), Y0 = mix(oy, T + 0.12f, e) + 3.0f * over, Z0 = mix(oz, dz * far, e);
                for (int side = 0; side < 2; side++) {
                    for (int j = 0; j <= v0; j++) for (int k = 0; k <= n; k++) {
                        float v = 2f * j / v0 - 1, u = 2f * k / n - 1; bow(u, v, W, T, side == 0 ? 1 : -1, t + 2 * i, dx, dz);
                        float lit = clamp(0.55f + 0.45f * (1 - u * u) + (side == 0 ? 0 : -0.12f) + 0.14f * v); int col = blend(blend(0xFF6C82D8, WHITE, lit), 0xFFFFF0C0, 0.55f * pop + (i == 1 ? 0.2f : 0));
                        m.node(X0 + px, Math.max(0.06f, Y0 + py), Z0 + pz, (c[0] + 1 + (c[2] - 2) * bounce(j * 0.10f - t * 0.05f)) / 256, (c[1] + 0.5f + (c[3] - 1) * k / (float) n) / 256, alpha(col, on));
                    }
                    m.net(KIT, false, n + 1);
                }
                float late = smooth((l - 2.5f) / 4); if (late > 0.02f) {      // its echo runs after it, smaller
                    for (int j = 0; j <= v0; j++) for (int k = 0; k <= 2; k++) { float v = 2f * j / v0 - 1, u = k - 1; bow(u, v, W * 0.62f, T * 0.66f, 0, t + 2 * i, dx, dz); float back = (1.1f + 0.5f * e) * late; m.node(X0 + px - dx * back, Math.max(0.06f, Y0 + py), Z0 + pz - dz * back, (c[0] + 1 + (c[2] - 2) * bounce(j * 0.10f - t * 0.05f)) / 256, (c[1] + 0.5f + (c[3] - 1) * k / 2f) / 256, alpha(blend(0xFFB8CCFF, 0xFFFFF0C0, 0.4f * (k % 2)), on * late * 0.9f)); }
                    m.net(KIT, false, 3);
                }
                for (int k = 0; k < 4; k++) { float u = -1 + 2 * k / 3f; for (int j = 0; j <= v0; j++) { bow(u, 2f * j / v0 - 1, W, T, 1.25f, t + 2 * i, dx, dz); m.point(X0 + px, Math.max(0.06f, Y0 + py), Z0 + pz, k == 0 || k == 3 ? 0.17f : 0.10f, alpha(pop > 0.4f ? 0xFFFFF3C0 : 0xFFFFCB3A, clamp(on))); } m.ribbon(SOFT, false, 0.02f, 0.49f); }
            }
        }
    }
    /** A place on a chord (px..): u across it, v up it, both -1..1; its middle runs ahead, its edges and both ends hang back, {@code side} = the front or the back of its thickness. */
    private static void bow(float u, float v, float W, float T, float side, float t, float dx, float dz) {
        float a = u * W * (0.16f + 0.84f * (1 - v * v)), b = -0.42f * W * u * u - 0.52f * T * v * v + 0.10f * W * side * (1 - u * u) * (1 - v * v) + 0.05f * W * sin(v * 5 - t * 0.7f) + 0.03f * side; px = dz * a + dx * b; py = v * T; pz = -dx * a + dz * b;
    }
}
