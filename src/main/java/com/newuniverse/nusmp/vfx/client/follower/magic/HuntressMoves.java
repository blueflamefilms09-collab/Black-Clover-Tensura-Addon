package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * The ten attacks of the Nightfall Huntress (docs/owner/art/follower_rework/kits_ur6.md). Their solid things ({@link HuntressModels}) are modelled in Blender: docs/owner/art/follower_rework/nightfall_huntress/kit/make_kit.py.
 * Night is heavy cloth with gold stitches here ({@link #cloth}), never smoke. {@link MagicMesh#SIGN_HUNTRESS} is their one sigil. The poses are in nightfall_huntress/effects. Render thread only, nothing is allocated while drawing.
 */
final class HuntressMoves {
    private HuntressMoves() {}

    static final java.util.Set<String> MOVES = java.util.Set.of("huntress_put_out_the_lanterns", "huntress_a_bat_for_every_hat", "huntress_snare_with_silver_bells", "huntress_a_black_cat_crosses", "huntress_hunters_blind", "huntress_moon_in_the_well", "huntress_twelve_arrows_at_midnight",
            "huntress_night_without_moon", "huntress_pull_down_the_sky", "huntress_the_moon_swings_low");
    private static final int WHITE = 0xFFFFFFFF, PALE = 0xFFFFF3C8, GOLD = 0xFFFFC94A, AMBER = 0xFFE89A20, BRONZE = 0xFF8A5414, VIOLET = 0xFF6B4FC0, DEEP = 0xFF2E1F78, INK = 0xFF120B34, LILAC = 0xFFB79BFF, SILVER = 0xFFDCE6FA;
    private static final float TAU = 6.2832f, PI = 3.1416f;
    private static final int KIT = KIT_HUNTRESS, SOLID = SOFT;

    static boolean draw(String move, MagicMesh m, float t) {
        if (t <= 0) return MOVES.contains(move);                                 // every one grows from nothing
        switch (move) {
            case "huntress_night_without_moon" -> moonless(m, t);
            case "huntress_pull_down_the_sky" -> sky(m, t);
            case "huntress_the_moon_swings_low" -> swing(m, t);
            case "huntress_put_out_the_lanterns" -> lanterns(m, t);
            case "huntress_a_bat_for_every_hat" -> bats(m, t);
            case "huntress_snare_with_silver_bells" -> snare(m, t);
            case "huntress_a_black_cat_crosses" -> panther(m, t);
            case "huntress_hunters_blind" -> blind(m, t);
            case "huntress_moon_in_the_well" -> well(m, t);
            case "huntress_twelve_arrows_at_midnight" -> twelve(m, t);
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

    // ------------------------------------------------------------------ the night: cloth with a weight
    private static final int KNOTS = 640;
    private static final float[] CX = new float[KNOTS], CY = new float[KNOTS], CZ = new float[KNOTS], CU = new float[KNOTS], CV = new float[KNOTS], CA = new float[KNOTS];
    private static int knots;
    /** A light near the cloth: where it is, how far it reaches, how strong it is. */
    private static float gx, gy, gz, far = 1, near;
    private static void knot(float x, float y, float z, float u, float v, float a) { if (knots < KNOTS) { CX[knots] = x; CY[knots] = y; CZ[knots] = z; CU[knots] = u; CV[knots] = v; CA[knots++] = a; } }
    /** The knots given, {@code across} in every row, become heavy cloth: folds that look up or to you are violet, the others nearly black. {@code cell}: x, y, w, h on the sheet in pixels, u runs on past its end only for the two bands that go right across it. */
    private static void cloth(MagicMesh m, int across, float cx, float cy, float cw, float ch) {
        int n = knots, rows = n / across; knots = 0;
        for (int i = 0; i < n; i++) {
            int r = i / across, k = i % across, a = k == 0 ? i : i - 1, b = k == across - 1 ? i : i + 1, c = r == 0 ? i : i - across, d = r == rows - 1 ? i : i + across;
            float ax = CX[b] - CX[a], ay = CY[b] - CY[a], az = CZ[b] - CZ[a], bx = CX[d] - CX[c], by = CY[d] - CY[c], bz = CZ[d] - CZ[c], nx = ay * bz - az * by, ny = az * bx - ax * bz, nz = ax * by - ay * bx, l = Math.max(1e-5f, len(nx, ny, nz)); nx /= l; ny /= l; nz /= l;
            float vx = m.eye(0) - CX[i], vy = m.eye(1) - CY[i], vz = m.eye(2) - CZ[i]; l = Math.max(1e-3f, len(vx, vy, vz)); float see = (nx * vx + ny * vy + nz * vz) / l; if (see < 0) { nx = -nx; ny = -ny; nz = -nz; see = -see; }
            float lit = clamp(0.30f + 0.12f * (1 - ny) + 0.42f * ny + 0.34f * (nx * 0.62f - nz * 0.55f) + 0.30f * see * see); int col = blend(0xFF383058, WHITE, lit);
            if (near > 0) { vx = gx - CX[i]; vy = gy - CY[i]; vz = gz - CZ[i]; l = len(vx, vy, vz); float g = clamp(1 - l / far); col = blend(col, 0xFFFFE9A0, near * g * g); }
            m.node(CX[i], CY[i], CZ[i], (cx + CU[i] * cw) / 256f, (cy + 0.3f + CV[i] * (ch - 0.6f)) / 256f, alpha(col, clamp(CA[i])));
        }
        m.net(KIT, false, across);
    }
    private static void night(MagicMesh m, int across) { cloth(m, across, 0, 0, 256, 56); }
    private static void hem(MagicMesh m, int across) { cloth(m, across, 0, 56, 256, 16); }

    // ------------------------------------------------------------------ light and small things
    /** A round golden light that keeps its colour by day: a warm body behind, the light on top. */
    private static void lamp(MagicMesh m, float x, float y, float z, float r, float on) {
        if (on <= 0.02f) return;
        m.sprite(SOFT, false, x, y, z, r * 1.5f, 0, alpha(AMBER, 0.55f * on)); m.sprite(SOFT, true, x, y, z, r * 1.7f, 0, alpha(GOLD, 0.55f * on)); m.sprite(SOFT, true, x, y, z, r * 0.7f, 0, alpha(PALE, 0.8f * on));
    }
    /** A four-pointed gold glint with a dark back, as big as it is bright. */
    private static void glint(MagicMesh m, float x, float y, float z, float half, float turn, float on) {
        half *= smooth(on * 1.2f); on = clamp(on * 3); if (on <= 0.02f || half < 0.01f) return;
        m.sprite(SPARK, false, x, y, z, half * 1.15f, turn, alpha(AMBER, on)); m.sprite(SPARK, true, x, y, z, half, turn, alpha(PALE, on));
    }
    /** A dash of light that flies: a solid coloured body with a pale heart, pointed at both ends. */
    private static void dash(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float half, int argb, float on) {
        if (on <= 0.02f) return;
        for (int k = 0; k < 2; k++) { for (int i = 0; i <= 3; i++) { float f = i / 3f - 0.5f; m.point(x + dx * f, y + dy * f, z + dz * f, half * (k == 0 ? 1 : 0.4f) * (i == 0 || i == 3 ? 0.05f : i == 1 ? 0.7f : 1), alpha(k == 0 ? argb : PALE, on * (i == 0 ? 0.2f : 1))); } m.ribbon(SOLID, false, 0, 0.5f); }
    }
    /** A heavy streak: a wide dark violet body, a gold edge, a pale heart. From the tail to the head. */
    private static void trail(MagicMesh m, float x, float y, float z, float X, float Y, float Z, float half, float scroll, float on) {
        if (on <= 0.02f) return;
        for (int k = 0; k < 3; k++) {
            for (int i = 0; i <= 4; i++) { float f = i / 4f, w = half * (k == 0 ? 1.5f : k == 1 ? 0.9f : 0.35f) * (0.15f + 0.85f * smooth(f * 1.15f)) * (i == 4 ? 0.12f : 1); m.point(mix(x, X, f), mix(y, Y, f), mix(z, Z, f), w, alpha(k == 0 ? blend(DEEP, VIOLET, f) : k == 1 ? blend(BRONZE, GOLD, f) : PALE, on * smooth(f * 1.4f))); }
            m.ribbon(k == 0 ? RIBBON : STREAK, k == 2, 1.2f, scroll);
        }
    }

    // ================================================================== Night Without Moon
    private static final float LANE = 25f, WIDE = 4.1f, HIGH = 7.6f;
    private static void moonless(MagicMesh m, float t) {
        final float shot = 59f, speed = 2.15f, end = 24.2f; float lz = 2.9f + (t - shot) * speed, over = shot + (end - 2.9f) / speed;
        // the sigil under them, written slowly on a dark round of cloth-like shade so that the gold reads on grass
        float drawn = clamp((t - 3) / 30), broken = clamp((t - 60) / 10);
        if (broken < 1) {
            m.sprite(SOFT, false, 0, 0, 0, 0.001f, 0, 0);
            m.sign(SOFT, false, 0, 0.03f, 0, 0, 1, 0, 4.6f, 0, alpha(INK, 0.95f * smooth(drawn * 3) * (1 - broken))); m.sign(SOFT, false, 0, 0.04f, 0, 0, 1, 0, 3.6f, 0, alpha(DEEP, 0.95f * smooth(drawn * 3) * (1 - broken)));
            float pulse = 0.85f + 0.15f * sin(t * 0.35f); m.sigil(SIGN_HUNTRESS, 0, 0.07f, 0, 0, 1, 0, 3.1f, PI * 0.5f + 0.10f * (1 - drawn), 0.10f, drawn, broken, alpha(GOLD, pulse), alpha(0xFFFFE08A, pulse));
        }
        // the night over the lane
        float down = smooth((t - 24) / 24), book = clamp((t - 80) / 11), leave = clamp((t - 91) / 9), shut = book * book * book;
        gx = 0; gy = 1.5f; gz = lz; far = 6.5f; near = span(t, shot - 1, shot, over + 2, over + 9); if (t > over) { gz = end; far = 9f; }
        if (down > 0.02f && leave < 1) for (int s = -1; s <= 1; s += 2) wall(m, t, s, down, shut, leave);
        if (down > 0.3f && leave < 1) {                                          // the ground of the lane goes dark
            float a = smooth((down - 0.3f) * 1.6f) * (1 - leave); int n = m.some(26, 13); float run = t < shot ? 0 : clamp((over + 6 - t) / 6);
            for (int i = 0; i <= n; i++) for (int k = 0; k < 5; k++) {              // and is thrown up on both sides of the moon like water at a bow
                float f = i / (float) n, z = 0.4f + LANE * f, c = k / 2f - 1, x = c * (WIDE + 0.5f), on = a * smooth(f * 14) * smooth((1 - f) * 14), d = z - lz + 1.2f, wake = run * (float) Math.exp(-(d > 0 ? d * d * 0.8f : d * d * 0.05f)) * (Math.abs(c) == 0.5f ? 1.45f : c == 0 ? 0.0f : 0.6f);
                knot(x * (1 + 0.12f * wake), 0.05f + 0.05f * sin(f * 31 + k * 2) + wake * (0.9f + 0.1f * sin(z * 2.3f + c * 3)), z, f * 0.75f + 0.1f, k / 4f, on);
            }
            night(m, 5);
        }
        // the moon: it hangs, comes down, is the head of the arrow, flies, bursts
        float come = smooth((t - 5) / 16), fall = smooth((t - 30) / 21), nz = -0.02f, ax = 0.44f, ay = 1.43f, headZ = nz + 3.02f * 1.05f, shake = t > 51 && t < shot ? 0.012f * sin(t * 3.1f) : 0;
        if (come > 0 && t < shot) {
            float r = mix(2.75f, 0.50f, (float) Math.pow(fall, 0.8)), x = mix(0f, ax, fall), y = mix(8.6f + 0.12f * sin(t * 0.12f), ay, fall * fall * 0.6f + 0.4f * fall), z = mix(5.4f, headZ, smooth(fall)) ;
            back(m, x, y, z, 1.5f * r, r * 2.3f, alpha(INK, 0.85f * come * (1 - 0.6f * fall))); back(m, x, y, z, 1.2f * r, r * 1.7f, alpha(blend(VIOLET, AMBER, fall), 0.8f * come));
            turn((float) Math.atan2(m.eye(0) - x, m.eye(2) - z) + 2.7f + t * 0.008f, 0, 0.12f); put(m, HuntressModels.MOON, x, y + shake, z, r, -99, 99, 0.55f * fall, PALE, 1 - come);
            m.halo(x, y, z, r, r * mix(1.7f, 3.2f, fall), alpha(GOLD, 0.6f * come)); if (fall > 0.75f) glint(m, x, y, z, 1.7f * (fall - 0.75f) * 4 * (0.9f + 0.1f * sin(t * 2)), t * 0.03f, fall);
            if (fall > 0 && fall < 1) for (int k = 0; k < 2; k++) { for (int i = 0; i <= 5; i++) { float f = i / 5f; m.point(x + (k * 2 - 1) * r * 0.6f * (1 - f) , mix(y + 3.4f * (1 - fall), y, f) + 0.2f * sin(f * 5 + t * 0.4f + k * 3), z, r * 0.5f * f + 0.05f, alpha(k == 0 ? GOLD : LILAC, 0.7f * f * span(fall, 0.02f, 0.2f, 0.7f, 1))); } m.ribbon(RIBBON, false, 1.3f, -t * 0.12f); }
        }
        // the long arrow on the string, and in flight
        float lay = smooth((t - 33) / 4);
        if (lay > 0 && t < over) {
            float z = t < shot ? mix(0.28f, nz, smooth((t - 41) / 10)) : nz + (t - shot) * speed, x = t < shot ? mix(0.29f, ax, smooth((t - 41) / 10)) : mix(ax, 0, clamp((t - shot) / 5)); bone(0, 0, 1, 0, 1, 0); put(m, HuntressModels.MOONSHAFT, x, ay + shake, z, 1.05f, -99, 99, 0, 0, 1 - lay);
            if (t >= shot) {
                float tail = Math.max(0.6f, z - 7.5f), hz = z + 3.1f, r = 1.25f; turn(t * 0.5f, 0, t * 0.3f); put(m, HuntressModels.MOON, x, ay + 0.1f, hz, r, -99, 99, 0.45f, PALE, 0);
                trail(m, x, ay, tail, x, ay + 0.1f, hz + 0.4f, 1.5f, -t * 0.4f, 1); m.halo(x, ay, hz, 1f, 4.6f, alpha(GOLD, 0.9f)); back(m, x, ay, hz, 0.8f, 2.6f, alpha(AMBER, 0.9f)); glint(m, x, ay + 0.1f, hz, 3.4f, 0.2f, 1);
                for (int i = 0; i <= 4; i++) { float f = i / 4f; m.ring(1.5f - 3.6f * f, 0.25f + 2.1f * (float) Math.sqrt(f), alpha(i < 2 ? PALE : GOLD, 0.85f * (1 - f))); } m.turned(STREAK, false, x, ay + 0.1f, hz, 0, 0, 1, 14, 4, 1, -t * 0.5f, 0, 0.1f, EVEN);
            }
        }
        float hit = (t - 61.5f) / 9; if (hit > 0 && hit < 0.94f) { float o = ease(hit), a = (1 - hit) * (1 - hit), z = 8.4f; lamp(m, 0, 1.8f, z, 2.6f + 2f * o, a); glint(m, 0, 1.8f, z, 5.5f * o, 0.5f, a); for (int i = 0; i < 9; i++) { float g = i * TAU / 9 + 0.2f, d = 3.6f * o * (0.7f + 0.3f * rnd(i, 7)); dash(m, sin(g) * d, 1.8f + cos(g) * d, z, sin(g) * 2.6f * (1 - hit), cos(g) * 2.6f * (1 - hit), 0.5f, 0.24f, GOLD, a); } }
        if (t >= shot) for (int i = 0; i < 7; i++) {                              // where it has passed, light stands up out of the ground on both sides like a torn seam
            float z = 4.6f + 3.1f * i, u = (t - shot - (z - 2.9f) / speed) / 14; if (u <= 0 || u >= 1) continue;
            float h = 4.4f * ease(u * 2.6f) * (1 - 0.35f * u), a = (1 - u) * (1 - u) * 1.15f; for (int s = -1; s <= 1; s += 2) seam(m, i * 2 + s, z, s, h, ease(u), a, t);
        }
        // the far end: it bursts
        float b = (t - over) / 16;
        if (b > 0 && b < 1) {
            float o = ease(b), a = 1 - b; lamp(m, 0, 2f, end, 3.4f * (0.4f + 0.6f * o), a * a * 1.2f); glint(m, 0, 2f, end, 6.5f * o, 0.2f, a * a);
            for (int i = 0; i <= 5; i++) { float g = i / 5f * PI * 0.5f; m.ring(sin(g) * 4.2f * o, cos(g) * 4.6f * o + 0.02f, alpha(i % 2 == 0 ? GOLD : PALE, 0.8f * a * (0.4f + 0.6f * cos(g)))); } m.turned(FLAME, false, 0, 0.05f, end, 0, 1, 0, 16, 3, 1, -b, b * 0.3f, 0.1f, RIM);
            for (int i = 0; i < 10; i++) { float g = i * 2.4f, e = 0.35f + 0.65f * rnd(i, 3), d = (1.2f + 4.2f * e) * o, y = 2f + (3.6f * rnd(i, 5) + 0.6f) * o * 1.4f - 6.5f * b * b; if (y < 0.1f) y = 0.1f; turn(g + b * 5 * e, b * 7 * e, g); put(m, i % 2 == 0 ? HuntressModels.SHARD0 : HuntressModels.SHARD1, cos(g) * d, y, end + sin(g) * d * 0.8f, 1.25f - 0.4f * e, -99, 99, 0.25f * a, PALE, smooth((b - 0.6f) / 0.4f)); }
        }
        if (t > 88 && t < 99) { float u = (t - 88.5f) / 10; if (u > 0 && u < 1) for (int i = 0; i < 12; i++) { float z = 1.5f + 2.05f * i, w = WIDE * (0.4f + 0.9f * ease(u)) * (i % 2 == 0 ? 1 : -1); puff(m, w, 0.35f + 0.5f * u, z, 0.95f + 0.5f * u, i, (1 - u) * 0.8f); } }
        // somewhere up there it hangs again, with a hole in it
        float again = span(t, 88, 95, 101, 107.5f);
        if (again > 0.02f) { float x = 0, y = 8.4f, z = 11; back(m, x, y, z, 1.4f, 3.4f, alpha(INK, 0.8f * again)); float dx = m.eye(0) - x, dz = m.eye(2) - z; turn((float) Math.atan2(dx, dz), 0, 0.15f); put(m, HuntressModels.MOONHOLE, x, y, z, 1.7f, -99, 99, 0, 0, 1 - again); m.halo(x, y, z, 1.2f, 2.8f, alpha(GOLD, 0.35f * again)); }
    }
    /** A dark or coloured breath of light behind a thing. */
    private static void back(MagicMesh m, float x, float y, float z, float away, float half, int argb) {
        float dx = x - m.eye(0), dy = y - m.eye(1), dz = z - m.eye(2), k = away / Math.max(0.01f, len(dx, dy, dz)); m.sprite(SOFT, false, x + dx * k, y + dy * k, z + dz * k, half * (1 + k), 0, argb);
    }
    /** Dust that is thrown up by cloth: warm grey violet, soft. */
    private static void puff(MagicMesh m, float x, float y, float z, float half, int k, float on) { m.sprite(SOFT, false, x, y, z, half * 1.2f, 0, alpha(0xFFA79ABB, 0.45f * on)); m.sprite(SMOKE, false, x, y + 0.1f, z, half * 1.25f, k * 1.7f, alpha(k % 3 == 0 ? 0xFFE6DCEF : 0xFFB6A8CC, on)); }
    /** One long side of the night: it comes down fold by fold, and at the end it tips over the lane like the cover of a book. The side next to an eye outside of the lane hangs low, so that you can look in. */
    private static void wall(MagicMesh m, float t, int s, float down, float shut, float leave) {
        float out = clamp((m.eye(0) * s - WIDE - 1) / 2.5f), top = mix(HIGH, 1.15f, out * (1 - shut)), foot = mix(HIGH + 0.5f, 0.02f, down); if (out > 0) foot = mix(foot, 0.02f + 1.1f * (1 - down), out * (1 - shut));
        int n = m.some(28, 14), rows = 6; float ang = shut * 1.55f, ca = cos(ang), sa = sin(ang);
        for (int part = 0; part < 2; part++) {
            int from = part == 0 ? 0 : rows, to = part == 0 ? rows : rows + 1;
            for (int r = from; r <= to; r++) {
                float q = r / (float) rows;
                for (int i = 0; i <= n; i++) {
                    float f = i / (float) n, z = LANE * f, swag = Math.abs(sin(z * PI / 6.25f)), sag = Math.min(1.5f, 0.2f * top) * swag;      // it is pinned up every six blocks and hangs through between the pins
                    float y = part == 0 || r == rows ? mix(top - sag, foot + 0.32f, Math.min(1, q)) : Math.max(0.02f, foot), fold = z * 1.42f + 0.5f * sin(z * 0.5f), deep = (0.16f + 0.84f * Math.min(1, q)) * (1 - 0.75f * shut);
                    float dx = (0.62f * sin(fold) + 0.20f * sin(z * 0.6f + t * 0.11f + q * 2.2f) + 0.45f * Math.min(1, q)) * deep, x = WIDE + dx, on = smooth(f * 26) * smooth((1 - f) * 26) * (part == 1 ? 1 : 0.55f + 0.45f * smooth(q * 4)) * (1 - leave * (0.75f + 0.5f * rnd(i + r * 31, 9))) * smooth(down * 3);
                    float X = WIDE + dx * ca - y * sa, Y = y * ca + dx * sa * 0.4f + 0.10f * shut * (1 + sin(f * 34 + q * 5));
                    knot(s * X, Math.max(0.04f, Y), 0.4f + z + 0.30f * cos(fold) * deep, f * 0.78f + (s > 0 ? 0 : 0.4f), part == 0 ? Math.min(1, q) : r == rows ? 0 : 1, on);
                }
            }
            if (part == 0) night(m, n + 1); else hem(m, n + 1);
        }
        if (shut < 0.02f && top > 4) for (int i = 1; i < 4; i++) glint(m, s * WIDE, top + 0.05f, 0.4f + 6.25f * i, 0.75f * smooth(down * 3) * (0.85f + 0.15f * sin(t * 0.5f + i * 2)), 0, smooth(down * 3));
    }
    /** A sheet of light that stands up along the way of the moon, ragged on top. */
    private static void seam(MagicMesh m, int k, float z, int s, float h, float o, float on, float t) {
        for (int j = 0; j < 2; j++) {
            for (int i = 0; i <= 5; i++) { float f = i / 5f, x = s * (1.1f + 1.3f * o + 1.5f * f * f); m.point(x, 0.1f + h * f * (j == 0 ? 1 : 0.8f), z + (0.5f * sin(f * 3.5f + k + t * 0.2f) - 0.9f) * f, (1.05f - 0.75f * f) * (0.6f + 0.4f * o) * (j == 0 ? 1 : 0.55f), alpha(j == 0 ? blend(GOLD, LILAC, 0.25f + 0.75f * f) : PALE, on * (j == 0 ? 0.9f : 0.9f) * smooth(f * 3.2f) * (1 - f * f))); }
            m.ribbon(j == 0 ? RIBBON : RIBBON, j == 1, 0.5f, -t * 0.08f + k * 0.3f);
        }
    }

    // ------------------------------------------------------------------ rope, wire and foes
    private static final float[] SX = new float[33], SY = new float[33], SZ = new float[33];
    private static int spots;
    private static void spot(float x, float y, float z) { if (spots < 33) { SX[spots] = x; SY[spots] = y; SZ[spots++] = z; } }
    /** A strap of the sheet along the spots: always turned to you, half as wide as {@code half}, the picture (x, y, w, h in pixels) once every {@code each} blocks. */
    private static void strap(MagicMesh m, float half, float cx, float cy, float cw, float ch, float each, float on, float from) {
        int n = spots; spots = 0; if (n < 2 || on <= 0.02f) return;
        for (int i = 0; i < n - 1; i++) {
            float dx = SX[i + 1] - SX[i], dy = SY[i + 1] - SY[i], dz = SZ[i + 1] - SZ[i], l = Math.max(1e-4f, len(dx, dy, dz)), run = (from + i * l) / each, u0 = frac(run), u1 = Math.min(1, u0 + l / each); if (u1 - u0 < 0.05f) { u0 = 0.5f; u1 = 0.6f; }
            for (int k = 0; k < 2; k++) {
                int j = i + k, a = Math.max(0, j - 1), b = Math.min(n - 1, j + 1); float tx = SX[b] - SX[a], ty = SY[b] - SY[a], tz = SZ[b] - SZ[a], vx = m.eye(0) - SX[j], vy = m.eye(1) - SY[j], vz = m.eye(2) - SZ[j], wx = ty * vz - tz * vy, wy = tz * vx - tx * vz, wz = tx * vy - ty * vx, q = half / Math.max(1e-4f, len(wx, wy, wz)), u = (cx + (k == 0 ? u0 : u1) * cw) / 256f;
                m.node(SX[j] - wx * q, SY[j] - wy * q, SZ[j] - wz * q, u, (cy + ch - 0.4f) / 256f, alpha(WHITE, on)); m.node(SX[j] + wx * q, SY[j] + wy * q, SZ[j] + wz * q, u, (cy + 0.4f) / 256f, alpha(WHITE, on));
            }
            m.net(KIT, false, 2);
        }
    }
    private static void rope(MagicMesh m, float x, float y, float z, float X, float Y, float Z, float sag, int n, float half, float on, float run) { for (int i = 0; i <= n; i++) { float f = i / (float) n; spot(mix(x, X, f), mix(y, Y, f) - sag * 4 * f * (1 - f), mix(z, Z, f)); } strap(m, half, 0, 224, 64, 16, 1.6f, on, run); }

    // ================================================================== Pull Down the Sky
    private static void sky(MagicMesh m, float t) {
        final float cz = 8f, high = 10.2f; float hx = 0.30f, hy = 1.75f, hz = 0.55f;
        float fly = clamp((t - 14) / 6), caught = (t - 20) / 14, tug = 0.42f * smooth((t - 25) / 3.5f) + 0.10f * smooth((t - 29) / 3) - 0.10f * smooth((t - 31) / 3) + 0.58f * smooth((t - 34.5f) / 4), fall = clamp((t - 35.5f) / 6.5f), land = (t - 41.6f) / 15;
        float tip = mix(high, high - 3.4f, tug); tip = mix(tip, 2.4f, fall * fall);
        // the hook arrow and its rope of gold
        if (t < 14 && t > 5) { float on = smooth((t - 5) / 3); bone(0, 0.77f, 0.64f, 1, 0, 0); put(m, HuntressModels.HOOK, 0.30f, 1.25f, -0.05f, 0.95f, -99, 99, 0, 0, 1 - on); glint(m, 0.30f, 2.75f, 1.2f, 0.8f * span(t, 8, 11, 12, 14), t * 0.1f, 1); }
        float gone = smooth((t - 44) / 5);
        if (t >= 14 && gone < 1) {
            float f = ease(fly), ax = mix(hx, 0, f), ay = t < 20 ? mix(hy, high - 0.2f, f) : tip, az = mix(hz + 0.6f, cz, f); if (t < 20) bone(0, high - hy, cz - hz, 1, 0, 0); else bone(0, 1, 0.35f * (1 - fall), 1, 0, 0);
            put(m, HuntressModels.HOOK, ax, ay - uy * 1.5f, az - uz * 1.5f, 1.25f, -99, 99, 0, 0, gone); rope(m, hx, hy - 0.25f * smooth((t - 25) / 3) * (1 - fall) - 0.45f * smooth((t - 33) / 6), hz - 0.2f * smooth((t - 25) / 3), ax, ay - uy * 1.7f, az - uz * 1.7f, t < 25 ? 0.7f * f * (1 - smooth((t - 22) / 3)) : 1.6f * fall, 12, 0.13f, 1 - gone, 0);
            if (t < 21) trail(m, mix(hx, ax, 0.55f), mix(hy, ay, 0.55f), mix(hz, az, 0.55f), ax, ay, az, 0.45f, -t * 0.3f, 1 - smooth((t - 19) / 2));
        }
        if (caught > 0 && caught < 1) { glint(m, 0, tip + 0.1f, cz, 3.2f * ease(caught * 2) * (1 - caught), 0.2f, 1); }
        // the sheet of sky: hooked in its middle, it hangs over the place, is hauled, comes down full of air, lies over them, and is drawn off through a ring
        float open = ease((t - 19.5f) / 13), pull = smooth((t - 61) / 6), away = clamp((t - 64) / 15), L = mix(-3.0f, 15.5f, away * away * (3 - 2 * away)), ringY = 5.4f, ringOn = span(t, 55, 61, 79, 84);
        if (t > 19.5f && t < 80) {
            int n = m.some(20, 12); float R = 6.9f, bell = sin(PI * clamp(fall * 1.02f)) * (fall > 0 && fall < 1 ? 1 : 0), thud = (float) Math.exp(-Math.max(0, t - 42) * 0.22f) * (t >= 42 ? 1 : 0), dusk = 1;
            for (int part = 0; part < 2; part++) {
                int rows = part == 0 ? n : 1, cols = part == 0 ? n : 4 * n;
                for (int r = 0; r <= rows; r++) for (int i = 0; i <= cols; i++) {
                    float a, b; if (part == 0) { a = i * 2f / n - 1; b = r * 2f / n - 1; } else { int side = Math.min(3, i / n); float e = (i - side * n) * 2f / n - 1; a = side == 0 ? e : side == 1 ? 1 : side == 2 ? -e : -1; b = side == 0 ? -1 : side == 1 ? e : side == 2 ? 1 : -e; }
                    float round = 1 - 0.10f * a * a * b * b, x = a * R * round, z = b * R * round, d = len(x, 0, z), ang = d < 1e-3f ? 0 : (float) Math.atan2(x, z), rad = sin(ang * 5 + 0.7f) + 0.5f * sin(ang * 11 + 2), wave = sin(x * 0.75f + t * 0.10f) * 0.22f + sin(z * 0.9f - t * 0.08f + 1) * 0.22f;
                    float up = high + 0.5f * wave - 3.4f * tug * (float) Math.exp(-d * 0.42f) - tug * 0.055f * d * 1.2f + tug * 0.32f * rad * (float) Math.exp(-(d - 3) * (d - 3) * 0.12f);      // hangs in the air, drawn to a point by the hook
                    float air = high * (1 - fall * fall) + 2.9f * bell * (1 - d * d / 90) - 1.4f * bell * smooth((d - 4) / 5) + 0.45f * rad * bell * clamp(d / 5);
                    float lie = drape(x, z, t) + (0.30f + 0.5f * thud) * Math.max(0, rad) * clamp(d / 3) * smooth((9.5f - d) / 4) * 0.6f + 1.3f * thud * smooth((d - 3.5f) / 3) * (0.55f + 0.45f * rad * 0.6f) * smooth((t - 41.5f) / 1.5f) + 0.10f * wave + 0.06f, k = smooth(fall * 1.6f - 0.6f), y = fall <= 0 ? up : mix(mix(up, air, smooth(fall * 4)), Math.max(lie, 0.05f), smooth((fall - 0.55f) / 0.45f)); if (t >= 42) y = lie;
                    float shrink = 1 - 0.10f * fall - 0.05f * tug, X = x * shrink, Z = z * shrink, on = smooth((open * 13 - d) / 1.8f), hem = part == 1 ? r * -0.55f : 0;
                    if (part == 1 && r == 1) { if (t < 42) y -= 0.55f; else { X *= 1.07f; Z *= 1.07f; y = 0.05f; } }
                    if (pull > 0) {
                        float e = d + (part == 1 && r == 1 ? 0.5f : 0) - L, rr, yy, neck = 0.62f + 0.16f * sin(ang * 7); if (e < 0) { rr = neck * (1 + 0.6f * clamp(-e / 2)); yy = ringY - e; on *= 1 - smooth((-e - 0.5f) / 1.3f); } else if (e < ringY) { rr = neck + e * e * 0.055f * (1 + 0.16f * rad); yy = ringY - e; } else { rr = neck + ringY * ringY * 0.055f + (e - ringY) * 0.9f; yy = 0.06f + 0.2f * Math.max(0, rad); }
                        X = mix(X, sin(ang) * rr, pull); Z = mix(Z, cos(ang) * rr, pull); y = mix(y, yy, pull);
                    }
                    knot(X, Math.max(0.03f, y), cz + Z, part == 0 ? (a + 1) * 0.40f + 0.1f : (i / (float) n) * 0.249f, part == 0 ? (b + 1) * 0.5f : r, on);
                }
                near = span(t, 19, 22, 26, 38) * 0.8f; gx = 0; gy = tip; gz = cz; far = 5;
                if (part == 0) night(m, n + 1); else hem(m, cols + 1);
            }
            near = 0;
            if (pull < 0.5f && open > 0.8f) for (int i = 0; i < 8; i++) {                 // tassels on its corners and sides
                float g = i * TAU / 8 + PI / 4, c = i % 2 == 0 ? R * 1.27f : R, x = sin(g) * c * (1 - 0.10f * fall - 0.05f * tug), z = cos(g) * c * (1 - 0.10f * fall - 0.05f * tug), d = c, y = high - tug * 0.066f * d - 0.2f; if (fall > 0) y = mix(y, Math.max(0.12f, high * (1 - fall * fall) - 1.6f * bell), smooth(fall * 4)); if (t >= 42) y = 0.12f;
                float lay = smooth((fall - 0.85f) / 0.15f), sw = 0.25f * sin(t * 0.3f + i); bone(mix(sw, -sin(g), lay), mix(1, 0.05f, lay), mix(0.2f * sw, -cos(g), lay), cos(g), 0, -sin(g)); put(m, HuntressModels.TASSEL, x, y, cz + z, 1.15f, -99, 99, 0, 0, 1 - smooth((open - 0.8f) * 6) + smooth(pull * 2.2f));
            }
            // stars on it that glow, and go out one after the other
            for (int i = 0; i < 12; i++) {
                float g = i * 2.4f, d = 1.2f + 5.4f * (float) Math.sqrt((i + 0.5f) / 12), x = sin(g) * d, z = cos(g) * d, off = 1 - smooth((t - 45 - 1.35f * i) / 2.2f), on = smooth((t - 22 - d * 0.7f) / 3) * off, y = t >= 42 ? drape(x, z, t) + 0.5f : fall > 0 ? Math.max(1, high * (1 - fall * fall) + 2.9f * bell) : high - 0.3f - 3.4f * tug * (float) Math.exp(-d * 0.42f); if (fall > 0 && t < 42) on = 0; float pop = off > 0 && off < 1 ? 1 + 1.5f * (1 - off) : 1;
                glint(m, x * 0.9f, y, cz + z * 0.9f, 0.62f * pop * (0.85f + 0.15f * sin(t * 0.5f + i)), 0, on);
            }
        }
        // the thud: dust out at all sides, and a breath of it from under the hem
        if (land > 0 && land < 1) {
            float o = ease(land), a = 1 - land; int n = m.some(20, 10); for (int i = 0; i < n; i++) { float g = i * TAU / n + 0.3f * rnd(i, 2), d = 5.8f + (3.0f + 1.4f * rnd(i, 4)) * o; if (cos(g) > -0.72f) puff(m, sin(g) * d, 0.5f + (1.0f + 1.6f * rnd(i, 6)) * o, cz + cos(g) * d, 1.0f + 1.3f * o, i, a * 1.1f); }
            for (int j = 0; j < 2; j++) { for (int i = 0; i <= 3; i++) { float f = i / 3f; m.ring(f * (2.6f - j) * o, 5.6f + 2.4f * o + f * 1.1f, alpha(j == 0 ? VIOLET : GOLD, a * (1 - f) * 0.8f)); } m.turned(RIBBON, false, 0, 0.05f, cz, 0, 1, 0, 24, 8, 1, -land, 0, 0.05f, EVEN); }
        }
        if (ringOn > 0) { float y = ringY + 0.2f * sin(t * 0.2f); bone(0.12f * sin(t * 0.15f), 1, -0.18f, 0, 0, 1); put(m, HuntressModels.HOOP, 0, y, cz, 1.6f * (0.3f + 0.7f * ringOn), -99, 99, 0, 0, 1 - ringOn); glint(m, 1.3f, y + 0.2f, cz - 0.5f, 1.1f * span(t, 57, 60, 62, 65) + 1.8f * span(t, 78, 80, 80.5f, 84), 0.3f, 1); }
    }
    /** How the sheet lies: a big lump in the middle, three that stir under it. */
    private static float drape(float x, float z, float t) {
        float calm = 1 - smooth((t - 58) / 5), h = 2.7f * (float) Math.exp(-(x * x + z * z) * 0.26f);
        for (int i = 0; i < 4; i++) { float g = i * 1.7f + 0.6f + 0.22f * sin(t * 0.21f + i * 2) * calm, d = 2.7f + 0.7f * (i % 2), a = x - sin(g) * d, b = z - cos(g) * d; h = Math.max(h, (2.1f + 0.35f * sin(t * 0.7f + i * 1.9f) * calm) * (float) Math.exp(-(a * a + b * b) * 0.62f)); }
        return h;
    }

    // ================================================================== The Moon Swings Low
    private static void swing(MagicMesh m, float t) {
        float cx = 0, cz = 8; if (m.places > 0) { cx = cz = 0; for (int i = 0; i < m.places; i++) { cx += m.place[i * 3]; cz += m.place[i * 3 + 2]; } cx /= m.places; cz /= m.places; }
        final float px = 0.72f, pz = 0.694f, high = 15.6f, arm = 10.2f, wide = 1.12f;           // the way it swings, how high its nail is, how long the chain
        float down = ease((t - 1) / 11), up = clamp((t - 57) / 17), y0 = high + 11 * (1 - down) + 17 * up * up, ang = t < 16.5f ? -1.08f * smooth((t - 6) / 10.5f) : t < 56.5f ? -1.08f * cos((t - 16.5f) * PI / 20) : -1.08f * (float) Math.exp(-(t - 56.5f) * 0.10f) * cos((t - 56.5f) * PI / 20), on = smooth(t / 5) * (1 - smooth((t - 68) / 6)), creak = 0.03f * sin(t * 1.7f) * (1 - smooth((t - 14) / 4));
        float s = sin(ang + creak), c = cos(ang + creak), speed = t < 16.5f || t > 56.5f ? 0 : sin((t - 16.5f) * PI / 20);
        // the air it has cut: a sheet of violet with an edge of gold that hangs in its way for a moment
        if (t > 17 && t < 66) for (int j = 0; j < 2; j++) {
            int n = m.some(16, 9); float lag = 7.5f;
            for (int i = 0; i <= n; i++) { float f = i / (float) n, q = Math.max(16.5f, t - lag * f - 0.4f), g = -1.08f * cos((q - 16.5f) * PI / 20), sp = Math.abs(sin((q - 16.5f) * PI / 20)), a = (1 - f) * smooth(f * 9) * sp * (1 - smooth((t - 57) / 5)); float gs = sin(g), gc = cos(g);
                for (int k = 0; k < 4; k++) { float r = j == 0 ? arm + wide * (0.4f + 1.45f * k * (1 - 0.25f * f)) : arm + wide * (4.45f + 0.16f * k) - wide * 0.9f * f, x = cx + px * r * gs, y = high - r * gc, z = cz + pz * r * gs; m.node(x, Math.max(0.05f, y), z, 0.5f, 0.5f, alpha(j == 0 ? k == 0 ? alpha(DEEP, 0.0f) : k == 1 ? alpha(VIOLET, 0.7f) : k == 2 ? VIOLET : LILAC : k == 0 || k == 3 ? alpha(AMBER, 0f) : 0xFFFFD766, a * (j == 0 ? 1.0f : 1.3f))); } }
            m.net(SOFT, false, 4);
        }
        // the chain, link by link, each a quarter turn from the last
        ux = -px * s; uy = c; uz = -pz * s; int links = Math.min(m.some(13, 13), 13);
        for (int i = 0; i < links; i++) { float r = arm - 0.55f - i * 0.86f, x = cx + px * r * s, y = y0 - r * c, z = cz + pz * r * s, seen = on * (1 - smooth((i - links + 4) / 4f)); if (y > 30 || seen <= 0.02f) continue; bone(-px * s, c, -pz * s, i % 2 == 0 ? pz : px, 0, i % 2 == 0 ? -px : pz); put(m, HuntressModels.LINK, x, y, z, 1.02f, -99, 99, 0, 0, 1 - seen); }
        float x = cx + px * arm * s, y = y0 - arm * c, z = cz + pz * arm * s; bone(-px * s, c, -pz * s, pz, 0, -px);
        back(m, x + 2.4f * px * s, y - 2.4f * c, z + 2.4f * pz * s, 1.5f, 5.2f, alpha(DEEP, 0.40f * on)); put(m, HuntressModels.BLADE, x, y, z, wide, -99, 99, 0.10f, PALE, 1 - on);
        glint(m, x + 4.6f * px * s, y - 4.6f * c, z + 4.6f * pz * s, 2.0f * span(t, 14, 16.5f, 17.5f, 20) + 2.0f * span(t, 34, 36.5f, 37.5f, 40), 0.3f, 1);
        // twice it goes through them
        for (int k = 0; k < 2; k++) {
            float u = (t - (k == 0 ? 24.2f : 44.2f)) / 13; if (u <= 0 || u >= 1) continue;
            float o = ease(u), a = 1 - u, way = k == 0 ? 1 : -1; lamp(m, cx, 1.4f, cz, 2.6f * o + 0.8f, a * a); glint(m, cx, 1.5f, cz, 5.2f * o, 0.25f * way, a * a);
            for (int i = 0; i < 16; i++) { float e = rnd(i, 11 + k), g = (rnd(i, 3) - 0.5f) * 2.2f, d = (1.2f + 5.4f * e) * o, dx = way * (px * cos(g) - pz * sin(g)), dz = way * (pz * cos(g) + px * sin(g)), v = 0.6f + 3.4f * rnd(i, 8), h = 0.4f + v * o - 3f * u * u; dash(m, cx + dx * d, Math.max(0.15f, h), cz + dz * d, dx * 2.4f * a, (v * 0.6f - 4 * u) * a, dz * 2.4f * a, 0.17f + 0.10f * e, i % 3 == 0 ? VIOLET : i % 3 == 1 ? GOLD : AMBER, smooth(a * 2.5f)); }
            for (int j = 0; j < 2; j++) { for (int i = 0; i <= 8; i++) { float f = i / 8f, g = (f - 0.5f) * 2.4f, r = 4.6f * o + 0.6f; m.point(cx + way * (px * cos(g) - pz * sin(g)) * r, 0.5f + (1.1f - j * 0.4f) * o + 0.8f * cos(g), cz + way * (pz * cos(g) + px * sin(g)) * r, (0.55f - 0.30f * j) * a * (0.02f + sin(f * PI)), alpha(j == 0 ? VIOLET : GOLD, a * 0.8f)); } m.ribbon(SOLID, false, 0, 0.5f); }
            for (int i = 0; i < 9; i++) { float f = i / 8f - 0.35f, w = (i % 2 == 0 ? 1 : -1) * (0.5f + 1.3f * o); puff(m, cx + way * px * f * 7 + pz * w, 0.4f + 0.9f * o, cz + way * pz * f * 7 - px * w, 0.7f + 0.8f * o, i, a * 0.9f); }
        }
    }

    // ------------------------------------------------------------------ things that bend, wings, leaves
    private static final int BONES = 16;
    private static final float[] BX = new float[BONES + 1], BY = new float[BONES + 1], BA = new float[BONES + 1], Q = new float[20];
    private static final int[] C = new int[4];
    /** The bent spine of the thing drawn last: how far along (dx, dz) and how high the point is that lay at {@code y} of {@code high}. */
    private static float backAt(float y, float high) { float f = clamp(y / high) * BONES; int i = Math.min(BONES - 1, (int) f); return mix(BX[i], BX[i + 1], f - i); }
    private static float upAt(float y, float high) { float f = clamp(y / high) * BONES; int i = Math.min(BONES - 1, (int) f); return mix(BY[i], BY[i + 1], f - i); }
    /** A thing that stands on (x, y, z) and is bent towards (dx, dz): its foot by {@code first} radians, its tip by {@code first + amount} in all, most of it far up ({@code late}). */
    private static void spine(float high, float first, float amount, float late) {
        float px = 0, py = 0, step = high / BONES; for (int i = 0; i <= BONES; i++) { float a = first + amount * (float) Math.pow(i / (float) BONES, late); BX[i] = px; BY[i] = py; BA[i] = a; px += sin(a) * step; py += cos(a) * step; }
    }
    private static void bent(MagicMesh m, Props.Model d, float x, float y, float z, float dx, float dz, float high, float scale, float gone) {
        if (gone >= 1 || scale <= 0.01f) return; float ex = m.eye(0), ey = m.eye(1), ez = m.eye(2);
        for (int i = 0; i < d.faces; i++) {
            for (int k = 0; k < 4; k++) {
                float X = d.at[i * 12 + k * 3], Y = d.at[i * 12 + k * 3 + 1], Z = d.at[i * 12 + k * 3 + 2], f = clamp(Y / high) * BONES; int b = Math.min(BONES - 1, (int) f); f -= b; float a = mix(BA[b], BA[b + 1], f), o = mix(BX[b], BX[b + 1], f) + Z * cos(a), h = mix(BY[b], BY[b + 1], f) - Z * sin(a) + Math.min(0, Y);
                Q[k * 5] = x + scale * (dx * o + dz * X); Q[k * 5 + 1] = y + scale * h; Q[k * 5 + 2] = z + scale * (dz * o - dx * X); Q[k * 5 + 3] = d.uv[i * 8 + k * 2]; Q[k * 5 + 4] = d.uv[i * 8 + k * 2 + 1];
            }
            float ax = Q[10] - Q[0], ay = Q[11] - Q[1], az = Q[12] - Q[2], bx = Q[15] - Q[5], by = Q[16] - Q[6], bz = Q[17] - Q[7], nx = ay * bz - az * by, ny = az * bx - ax * bz, nz = ax * by - ay * bx, l = len(nx, ny, nz); if (l < 1e-7f) continue; nx /= l; ny /= l; nz /= l;
            if (nx * (ex - Q[0]) + ny * (ey - Q[1]) + nz * (ez - Q[2]) <= 0) { if ((d.kind[i] & 7) != 4) continue; nx = -nx; ny = -ny; nz = -nz; }
            float lit = clamp(0.82f + 0.15f * ny + 0.17f * (nx * 0.55f - nz * 0.83f)); for (int k = 0; k < 4; k++) C[k] = alpha(blend(0xFF000000 | 0, d.col[i * 4 + k], lit) | 0xFF000000, Math.min((d.kind[i] & 7) == 4 ? 0.985f : 1, clamp((1 - gone) * 2.2f - gone * d.at[i * 12 + k * 3 + 1] / high)));
            m.face(KIT, false, Q, C);
        }
    }
    /** One leaf of the sheet, a pair of quads folded at its rib. */
    private static void leaf(MagicMesh m, float x, float y, float z, float half, float a, float b, float on) {
        if (on <= 0.02f) return; on = Math.min(on, 0.985f); float ca = cos(a), sa = sin(a), cb = cos(b) * half, sb = sin(b) * half; float w = 0.55f * half; m.node(x - ca * w, y - sb, z - sa * w, 113.2f / 256f, 254.8f / 256f, alpha(WHITE, on)); m.node(x + ca * w, y - sb, z + sa * w, 126.8f / 256f, 254.8f / 256f, alpha(WHITE, on)); m.node(x - ca * w - sa * cb, y + sb, z - sa * w + ca * cb, 113.2f / 256f, 225.2f / 256f, alpha(WHITE, on)); m.node(x + ca * w - sa * cb, y + sb, z + sa * w + ca * cb, 126.8f / 256f, 225.2f / 256f, alpha(WHITE, on)); m.net(KIT, false, 2);
    }

    // ================================================================== Put Out the Lanterns
    private static void lanterns(MagicMesh m, float t) {
        final float shot = 10.4f, speed = 2.45f; float az = 1f + (t - shot) * speed, sink = smooth((t - 36) / 9);
        for (int i = 0; i < 8 && sink < 1; i++) {
            boolean last = i == 7; float z = last ? 24 : 3.6f + 2.85f * i, x = last ? 0 : i % 2 == 0 ? -2.35f : 2.35f, size = last ? 1.35f : 1f, come = smooth((t - 0.45f * i) / 5), pass = shot + (z - 2) / speed, u = (t - pass) / 11, y = -4.4f * size * sink; if (come <= 0) continue;
            turn(0.35f * (rnd(i, 3) - 0.5f) + (last ? 0 : 0.2f), 0, 0); put(m, HuntressModels.POST, x, y - 3.6f * size * (1 - ease(come)), z, size, -99, 99, 0, 0, 0); float top = y + 2.98f * size - 3.6f * size * (1 - ease(come));
            float lit = clamp((t - 3 - 0.35f * i) / 2) * (u < 0 ? 1 : 0) * (i == 3 ? 0.55f + 0.45f * (sin(t * 2.3f) > -0.2f ? 1 : 0) : 0.92f + 0.08f * sin(t * 0.7f + i));
            if (u < 0) { put(m, HuntressModels.PANES, x, top - 2.98f * size, z, size, -99, 99, 0.35f * lit, PALE, 0); back(m, x, top, z, 0.4f, 1.35f * size, alpha(AMBER, 0.75f * lit)); m.halo(x, top, z, 0.3f, 2.3f * size, alpha(GOLD, 0.35f * lit)); m.sign(SOFT, false, x, 0.04f, z, 0, 1, 0, 1.9f * size, 0, alpha(GOLD, 0.40f * lit)); }
            else {
                put(m, HuntressModels.BROKEN, x, top - 2.98f * size, z, size, -99, 99, 0, 0, 0);
                if (u < 1) {                                                       // it goes out: glass, one last flash, and a gulp of dark
                    float o = ease(u), a = 1 - u, r = last ? 1.7f : 1f; glint(m, x, top, z, 2.9f * r * (1 - u * 1.6f), 0.4f, 1); back(m, x, top, z, 0.2f, (0.8f + 1.5f * o) * r, alpha(DEEP, 0.95f * a)); back(m, x, top, z, 0.1f, (0.5f + 0.9f * o) * r, alpha(VIOLET, 0.8f * a));
                    for (int k = 0; k < 5; k++) { float g = k * 2.4f + i, e = 0.5f + 0.5f * rnd(k, i), d = 2.1f * e * o * r, h = top + (1.2f * rnd(k, 5) - 0.1f) * o - 4.2f * u * u; turn(g + u * 6, u * 9 * e, g); if (h > 0.05f) put(m, HuntressModels.GLINT, x + sin(g) * d, h, z + cos(g) * d, (1.5f + 0.8f * e) * r, -99, 99, 0.25f, PALE, 0); if (k < 2) dash(m, x + sin(g) * d * 0.9f, top + cos(k * 1.9f) * 0.9f * o, z + cos(g) * d * 0.9f, sin(g) * 1.1f * a, cos(k * 1.9f) * a, cos(g) * 1.1f * a, 0.13f * r, k % 2 == 0 ? AMBER : GOLD, smooth(a * 2)); }
                }
            }
        }
        if (t > 4 && t < shot) { bone(0, 0, 1, 1, 0, 0); put(m, HuntressModels.ARROW, 0.40f, 1.43f, 0.0f, 0.62f, -99, 99, 0, 0, 1 - smooth((t - 4) / 3)); }
        if (t >= shot && az < 27) { bone(0, 0, 1, 1, 0, 0); float x = mix(0.42f, 0, clamp((t - shot) / 4)), y = 1.45f + 2.4f * smooth((az - 14) / 10); put(m, HuntressModels.ARROW, x, y, az, 1.05f, -99, 99, 0, 0, 0); trail(m, x, y, Math.max(0.8f, az - 6), x, y, az + 3, 0.62f, -t * 0.4f, 1); }
        // behind the arrow the dark falls together over the street like the two halves of a coat
        float off = smooth((t - 33) / 9); if (t > shot + 1 && off < 1) {
            int n = m.some(15, 9);
            for (int s = -1; s <= 1; s += 2) {
                for (int i = 0; i <= n; i++) {
                    float f = i / (float) n, z = 1.6f + 22.4f * f, u = clamp((t - shot - 1.2f - (z - 2) / speed) / 8.5f), a = -0.15f + 1.62f * smooth(u) + 0.10f * sin(z * 0.8f + t * 0.2f), fold = sin(z * 1.9f + s);
                    for (int k = 0; k < 5; k++) { float r = k * 0.78f, bow = 0.55f * sin(k * PI / 4) * (1 - 0.6f * u), g = a + 0.25f * (k / 4f) * sin(u * PI), X = 2.95f + 0.22f * fold * k / 4f - sin(g) * r - cos(g) * bow, Y = 0.05f + Math.abs(cos(g)) * r * smooth(u * 5) * (1 - 0.72f * smooth((t - 26 - 6 * f) / 9)) + sin(g) * bow + 0.14f * fold * k / 4f; knot(s * X, Math.max(0.03f, Y), z + 0.18f * cos(z * 1.9f) * k / 4f, frac(f * 4.999f * 0.2f) , 1 - k / 4f, smooth(u * 6) * smooth(f * 12) * smooth((1 - f) * 12) * (1 - off * (0.7f + 0.6f * rnd(i + k * 20, 4)))); }
                }
                cloth(m, 5, 128, 208, 64, 48);
            }
        }
    }

    // ================================================================== A Bat for Every Hat
    private static final float[] HATS = {-2.6f, 6.4f, 0.6f, 8.6f, 3.1f, 6.0f, -0.6f, 11f};
    /** A bat: where it is, how it looks (the axes set by {@link #turn}), how far its wings are up, how far they are folded. */
    private static void bat(MagicMesh m, float x, float y, float z, float size, float beat, float fold, float dark, float gone) {
        float sX = sx, sY = sy, sZ = sz, uX = ux, uY = uy, uZ = uz, fX = fx, fY = fy, fZ = fz; put(m, HuntressModels.BAT, x, y, z, size * 0.92f, -99, 99, dark, INK, gone);
        for (int s = 1; s >= -1; s -= 2) {
            float a = 0.72f * beat - 0.5f * fold, ca = cos(a), sa = sin(a) * s, X = sX * ca + uX * sa, Y = sY * ca + uY * sa, Z = sZ * ca + uZ * sa, UX = uX * ca - sX * sa, UY = uY * ca - sY * sa, UZ = uZ * ca - sZ * sa;      // the arm turns round the body
            float w = 0.95f * fold, cw = cos(w), sw = sin(w) * s, AX = X * cw - fX * sw, AY = Y * cw - fY * sw, AZ = Z * cw - fZ * sw; sx = AX; sy = AY; sz = AZ; ux = UX; uy = UY; uz = UZ; float FX = sy * uz - sz * uy, FY = sz * ux - sx * uz, FZ = sx * uy - sy * ux;
            put(m, s > 0 ? HuntressModels.WING1 : HuntressModels.WING1R, x, y, z, size, -99, 99, dark, INK, gone);
            float jx = x + size * (0.78f * s * AX + 0.12f * UX + 0.22f * FX), jy = y + size * (0.78f * s * AY + 0.12f * UY + 0.22f * FY), jz = z + size * (0.78f * s * AZ + 0.12f * UZ + 0.22f * FZ), b = 0.55f * beat - 0.25f - 0.3f * fold, cb = cos(b), sb = sin(b) * s, v = 1.1f * fold, cv = cos(v), sv = sin(v) * s;
            float ox = AX * cb + UX * sb, oy = AY * cb + UY * sb, oz = AZ * cb + UZ * sb; ux = UX * cb - AX * sb; uy = UY * cb - AY * sb; uz = UZ * cb - AZ * sb; sx = ox * cv - FX * sv; sy = oy * cv - FY * sv; sz = oz * cv - FZ * sv;
            put(m, s > 0 ? HuntressModels.WING2 : HuntressModels.WING2R, jx, jy, jz, size, -99, 99, dark, INK, gone);
        }
        sx = sX; sy = sY; sz = sZ; ux = uX; uy = uY; uz = uZ; fx = fX; fy = fY; fz = fZ;
    }
    private static float hx, hy, hz; private static final float[] LOOK = new float[12];
    /** Where bat k of n is at the tick: out of the cloak, once round over the head, down on it, away and up to the others, and home. */
    private static void way(MagicMesh m, int k, float t, float bite) {
        int foes = m.foes(); float X = m.places > 0 ? m.place[k % m.places * 3] : HATS[k * 2], Y = m.places > 0 ? m.place[k % m.places * 3 + 1] : 0, Z = m.places > 0 ? m.place[k % m.places * 3 + 2] : HATS[k * 2 + 1], side = k % 2 == 0 ? 1 : -1, g0 = k * TAU / 4 + 0.6f, out = smooth((t - 5 - 0.5f * k) / (bite - 8)), ring = clamp((t - bite + 6.5f) / 6.5f), g = g0 + side * ring * TAU * 0.8f, r = (foes == 1 ? 1.5f : 1.9f) * (1 - smooth((t - bite + 2.4f) / 2.2f)) + (foes == 1 ? 1.45f : 0.25f), dip = smooth((t - bite + 2.4f) / 2.3f);
        float ax = X + sin(g) * r, ay = Y + mix(3.9f + 0.25f * (k % 3), 2.05f, dip), az = Z + cos(g) * r, sx0 = side * (0.6f + 0.3f * (k / 2)), hump = 1.6f * sin(out * PI);
        ax = mix(sx0, ax, out); ay = mix(1.6f, ay, out) + hump * (1 - ring); az = mix(-0.5f, az, out);
        float rise = smooth((t - bite - 1.5f) / Math.max(4, 32 - bite - 1.5f)), sg = g0 + side * (t - bite) * 0.16f, home = smooth((t - 33 - 0.6f * k) / 8.5f); ax = mix(ax, sin(sg) * 2.3f, rise); ay = mix(ay, 8.0f + 0.8f * sin(k * 2f), rise); az = mix(az, 5 + cos(sg) * 2.3f, rise);
        hx = mix(ax, sx0 * 0.6f, home); hy = mix(ay, 1.5f, home * home); hz = mix(az, -0.45f, home);
    }
    private static void bats(MagicMesh m, float t) {
        // the cloak stands open behind them, black folded things in it with gold eyes
        float open = smooth((t - 0.5f) / 4.5f) * (1 - smooth((t - 41) / 4.5f));
        if (open > 0.02f) for (int s = -1; s <= 1; s += 2) {
            for (int r = 0; r <= 3; r++) for (int i = 0; i <= 5; i++) { float q = r / 3f, f = i / 5f, a = 0.35f + 1.05f * open, w = (0.25f + 1.55f * f) * (0.35f + 0.65f * open) * (0.62f + 0.38f * sin(0.5f + q * 2.2f)), fold = 0.10f * sin(f * 15 + q * 2 + t * 0.12f); knot(s * (0.10f + sin(a) * w), 2.35f - 2.2f * q + 0.35f * f * f * (1 - q) + 0.12f * f, -0.34f - cos(a) * w * 0.7f + fold - 0.22f * q, 0.05f + 0.9f * f, 0.03f + 0.94f * q, smooth(open * 3)); }
            cloth(m, 6, 128, 208, 64, 48);
        }
        for (int k = 0; k < 6; k++) { float s = k % 2 == 0 ? 1 : -1, gone = k < 4 ? smooth((t - 5 - 0.5f * k) / 0.8f) * (1 - smooth((t - 41.9f) / 0.8f)) : 0, x = s * (0.62f + 0.42f * (k / 2)), wake = span(t, 2, 5, 6, 7), on = smooth((open - 0.45f) * 2.5f); if (on <= 0.02f || gone > 0.9f) continue; bone(0.12f * sin(t * 0.8f + k * 2) * wake * s, 1, 0.05f, s * 0.2f, 0, 1); bone(ux, uy, uz, 0, 0, 1); put(m, HuntressModels.SLEEPER, x, 2.05f - 0.05f * (k / 2), -0.42f - 0.12f * (k / 2), 0.92f, -99, 99, 0, 0, 1 - on); if (t < 14 || k > 3) for (int e = -1; e <= 1; e += 2) glint(m, x + e * 0.06f, 2.05f - 0.60f, -0.28f - 0.12f * (k / 2), 0.17f, 0, on * smooth((t - 1.5f - k * 0.3f) / 1.5f)); }
        int n = m.places < 0 ? 4 : Math.min(4, m.places);
        for (int k = 0; k < n; k++) {
            float bite = 14 + 2.6f * k, s = t - 5 - 0.5f * k; if (s <= 0 || t > 42 + 0.4f * k) { continue; }
            way(m, k, t - 0.5f, bite); float ox = hx, oy = hy, oz = hz; way(m, k, t + 0.5f, bite); float dx = hx - ox, dy = hy - oy, dz = hz - oz; way(m, k, t, bite);
            float dive = span(t, bite - 2.6f, bite - 1, bite, bite + 2.5f), fold = Math.max(0.85f * dive, smooth((t - 34.5f - 0.6f * k) / 3)), grow = smooth(s / 4) * (1 - 0.6f * smooth((t - 36) / 6)), dark = smooth((t - bite - 5) / 6) * 0.75f * (1 - smooth((t - 34) / 4));
            turn((float) Math.atan2(dx, dz), (float) Math.atan2(dy, len(dx, 0, dz) + 0.12f) * 0.75f - 0.1f, clamp(Math.abs(dx) * 0.6f) * 0.5f * (dx * dz > 0 ? 1 : -1)); bat(m, hx, hy, hz, 1.30f * (0.35f + 0.65f * grow), sin(t * 1.25f + k * 1.7f), fold, dark, smooth((t - 40.5f - 0.4f * k) / 1.4f));
            float hit = (t - bite + 0.8f) / 9; if (hit > 0 && hit < 0.94f) {                  // the bite: two crescents of teeth clap together, dark and gold fly
                float X = m.places > 0 ? m.place[k * 3] : HATS[k * 2], Y = (m.places > 0 ? m.place[k * 3 + 1] : 0) + 1.7f, Z = m.places > 0 ? m.place[k * 3 + 2] : HATS[k * 2 + 1], o = ease(hit), a = 1 - hit, turn = k * TAU / 4; if (m.foes() == 1) { float g = k * TAU / 4 + 0.6f + (k % 2 == 0 ? 1 : -1) * TAU * 0.8f; X += sin(g) * 1.25f; Z += cos(g) * 1.25f; Y += 0.45f * (k % 2) - 0.2f; } m.facing(X, Y, Z, LOOK);
                glint(m, X, Y, Z, 1.5f * (1 - hit), 0.3f + k, 1); back(m, X, Y, Z, 0.4f, 0.8f + 1.6f * o, alpha(DEEP, 0.9f * a));
                for (int j = 0; j < 4; j++) { float w = j % 2 == 0 ? 0.62f : -0.62f, v = j < 2 ? 1 : -1, shut = 1.0f * (1 - ease(hit * 5)); for (int i = 0; i <= 4; i++) { float f = i / 4f, q = w * (1 + 0.55f * sin(f * PI)) * (1 - 0.35f * f); m.point(X + q * LOOK[3], Y + v * (1.45f - 1.75f * f + shut), Z + q * LOOK[5], 0.34f * (1 - f) * smooth(a * 2.2f) + 0.01f, i < 1 ? AMBER : i < 3 ? GOLD : PALE); } m.ribbon(SOLID, false, 0, 0.5f); }      // four long teeth
                for (int i = 0; i < (k < 2 ? 3 : 2); i++) { float g = i * TAU / 3 + k, d = (0.8f + 1.7f * rnd(i, k)) * o, h = Y + cos(i * 2.1f) * 1.3f * o - 1.2f * hit * hit; dash(m, X + sin(g) * d, h, Z + cos(g) * d, sin(g) * 1.3f * a, cos(i * 2.1f) * a, cos(g) * 1.3f * a, 0.15f, i % 2 == 0 ? VIOLET : AMBER, smooth(a * 2)); }
            }
        }
    }

    // ================================================================== Snare with Silver Bells
    private static void snare(MagicMesh m, float t) {
        final float cz = 8; float grow = ease((t - 2) / 9), u = t - 14, sink = smooth((t - 49) / 8), late = smooth((t - 40) / 8), bend = u <= 0 ? 2.75f + 0.05f * sin(t * 2.2f) * smooth((t - 9) / 3) : 0.22f + 2.53f * cos(Math.min(u, 26) * 0.72f) * (float) Math.exp(-u * 0.115f) + 0.16f * sin(u * 0.33f) * (1 - late);
        // the thread runs out over the ground, a small bell on it
        float run = ease((t - 0.5f) / 7), cut = 1 - smooth((t - 13.5f) / 2);
        if (run > 0 && cut > 0) { for (int i = 0; i <= 14; i++) { float f = run * i / 14f; spot(0.35f * sin(f * 7) * (1 - f), 0.12f + 0.9f * (1 - f) * (1 - f) + 0.05f * sin(f * 30 + t), 0.6f + (cz - 0.6f) * f); } strap(m, 0.04f, 112, 136, 16, 24, 1, cut, 0); float f = run * 0.98f; bone(0.3f * sin(t * 1.9f), 1, 0, 0, 0, 1); put(m, HuntressModels.BELL, 0.35f * sin(f * 7) * (1 - f), 0.75f + 0.9f * (1 - f) * (1 - f), 0.6f + (cz - 0.6f) * f, 1.2f, -99, 99, 0, 0, 1 - cut); glint(m, 0.35f * sin(f * 7) * (1 - f), 0.6f, 0.6f + (cz - 0.6f) * f, 0.55f * (0.6f + 0.4f * sin(t * 1.9f)), t * 0.1f, cut); }
        float ring = u < 0 ? 0 : (float) Math.exp(-u * 0.05f);
        for (int k = 0; k < 4; k++) {
            float g = k * TAU / 4 + PI / 4 + 0.12f, bx = sin(g) * 3.5f, bz = cz + cos(g) * 3.5f, dx = -sin(g + 0.65f), dz = -cos(g + 0.65f), size = (0.25f + 0.80f * grow) * (1 - 0.25f * sink), y0 = -2.6f * sink; if (grow <= 0 || sink >= 1) continue;
            spine(8, 0.10f * bend, bend * (1 + 0.04f * k), u < 0 ? 1.15f : 1.5f); bent(m, HuntressModels.TREE, bx, y0, bz, dx, dz, 8, size, Math.max(1 - smooth(t / 5), sink));
            float to = backAt(7.9f, 8) * size, ty = y0 + upAt(7.9f, 8) * size, tx = bx + dx * to, tz = bz + dz * to, wire = 1 - Math.max(1 - smooth((t - 5) / 3), smooth((t - 45) / 5));
            float lift = u < 0 ? 0 : smooth(u / 2.6f), lx = mix(-dx * 0.45f, tx * 0.55f, 0.55f * lift), lz = cz + mix(-dz * 0.45f, (tz - cz) * 0.55f, 0.55f * lift), ly = mix(0.12f, Math.max(1.2f, ty - 4.3f), lift), rr = 0.62f * (1 - 0.25f * lift) + 0.9f * smooth((t - 45) / 4);
            if (wire > 0.02f) { rope2(m, tx, ty, tz, lx, ly + rr * lift, lz, u < 0 ? 0.25f : 0, 0.04f, wire); for (int i = 0; i <= 10; i++) { float a = i * TAU / 10; spot(lx + sin(a) * rr * (1 - 0.3f * lift), ly + cos(a) * rr * lift * 0.9f, lz + cos(a) * rr * (1 - 0.7f * lift)); } strap(m, 0.055f, 112, 136, 16, 24, 1, wire, 0); }
            for (int i = 0; i < 3; i++) {                                          // the bells under its branches
                float h = 4.7f + 1.35f * i, o = backAt(h, 8) * size, x = bx + dx * o + dz * 0.35f * (i % 2 * 2 - 1), y = y0 + upAt(h, 8) * size - 0.25f, z = bz + dz * o - dx * 0.35f * (i % 2 * 2 - 1), sw = 0.9f * ring * sin(t * (1.0f + 0.13f * i) + k * 2 + i) + (u < 0 ? 0.12f * sin(t * 1.7f + k + i) : 0), on = smooth((t - 6 - i) / 3) * (1 - sink); if (on <= 0) continue;
                bone(sw * dx, 1, sw * dz + 0.2f * sw, dz, 0, -dx); put(m, HuntressModels.BELL, x, y, z, 1.75f, -99, 99, 0, 0, 1 - on); if (u > 1.5f) glint(m, x - ux * 0.6f, y - uy * 0.6f, z - uz * 0.6f, 1.15f * Math.max(0, sin(t * 0.9f + k * 1.7f + i * 2.3f)) * ring, 0.2f, 1 - sink);
            }
        }
        float b = (t - 14.6f) / 11; if (b > 0 && b < 1) {
            float o = ease(b), a = 1 - b; glint(m, 0, 1.9f, cz, 3.0f * a * smooth(b * 9), 0.4f, 1); for (int i = 0; i < 16; i++) { float g = i * 2.4f, d = 0.5f + 1.9f * rnd(i, 4) * (0.4f + 0.6f * o), h = 0.6f + (1.5f + 6.2f * rnd(i, 6)) * o - 1.2f * b * b; dash(m, sin(g) * d, h, cz + cos(g) * d, sin(g) * 0.5f * a, (3.4f - 2 * b) * a, cos(g) * 0.5f * a, 0.24f, i % 3 == 0 ? VIOLET : i % 3 == 1 ? 0xFF9FB2DC : GOLD, smooth(a * 2)); } for (int i = 0; i < 9; i++) { float g = i * TAU / 9; puff(m, sin(g) * (0.8f + 2.8f * o), 0.3f + 0.7f * o, cz + cos(g) * (0.8f + 2.8f * o), 0.6f + 0.9f * o, i, a * 0.8f); }
        }
    }
    private static void rope2(MagicMesh m, float x, float y, float z, float X, float Y, float Z, float sag, float half, float on) { for (int i = 0; i <= 5; i++) { float f = i / 5f; spot(mix(x, X, f), mix(y, Y, f) - sag * 4 * f * (1 - f), mix(z, Z, f)); } strap(m, half, 112, 136, 16, 24, 1, on, 0); }

    // ================================================================== A Black Cat Crosses
    private static float px, py, pz, pa;
    /** A point of the cat (x to its left, y up, z on) in the world: it stands at (0, py, pz) and its nose is up by pa. */
    private static void cat(float x, float y, float z) { float c = cos(pa), s = sin(pa), h = y - 1.35f; hx = px + x; hy = py + 1.35f + h * c + z * s; hz = pz + z * c - h * s; }
    private static void limb(MagicMesh m, Props.Model up, Props.Model low, float x, float y, float z, float one, float two, float a, float b, float gone) {
        cat(x, y, z); a += pa; bone(0, cos(a), -sin(a), 0, sin(a), cos(a)); put(m, up, hx, hy, hz, 1, -99, 99, 0, 0, gone);
        float kx = hx, ky = hy - cos(a) * one, kz = hz + sin(a) * one; b += a; bone(0, cos(b), -sin(b), 0, sin(b), cos(b)); put(m, low, kx, ky, kz, 1, -99, 99, 0, 0, gone);
    }
    private static void panther(MagicMesh m, float t) {
        // low in the dark two gold eyes
        float dark = span(t, 0, 2.5f, 4, 6.5f); if (dark > 0.02f) { back(m, 0, 0.75f, 0.25f, 0.5f, 1.8f, alpha(INK, 0.95f * dark)); back(m, 0, 0.8f, 0.3f, 0.3f, 1.2f, alpha(DEEP, 0.9f * dark)); for (int s = -1; s <= 1; s += 2) { glint(m, s * 0.17f, 0.95f, 0.75f, 0.42f, 0, dark * smooth((4.2f - t) * 0.8f)); } }
        float come = smooth((t - 3) / 2.2f), go = smooth((t - 32.5f) / 3); if (come <= 0 || go >= 1) { claws(m, t); return; }
        float gone = Math.max(1 - come, go), run = 1 - smooth((t - 21) / 3), leap = Math.max(0, t - 3.6f) / 5.8f, ph = frac(leap), air = sin(ph * PI), str = span(t, 23, 26, 27.5f, 30), yawn = span(t, 27, 29.5f, 31, 33), breath = 0.02f * sin(t * 0.5f);
        px = 0; pz = 0.15f; py = run * (1.15f * air - 0.10f) - 0.30f * str + breath; pa = run * 0.42f * cos(ph * PI) - 0.24f * str;
        cat(0, 1.35f, 0); bone(0, cos(pa), -sin(pa), 0, sin(pa), cos(pa)); float X = hx, Y = hy, Z = hz; put(m, HuntressModels.TRUNK, X - ux * 1.35f, Y - uy * 1.35f, Z - uz * 1.35f, 1, -99, 99, 0, 0, gone);
        float ha = 0.25f * pa - 0.15f * run + 0.45f * yawn - 0.10f * str; cat(0, 1.90f, 1.32f); float nx = hx, ny = hy, nz = hz; bone(0, cos(ha), -sin(ha), 0, sin(ha), cos(ha)); put(m, HuntressModels.HEAD, nx, ny, nz, 1.12f, -99, 99, 0, 0, gone);
        for (int s = -1; s <= 1; s += 2) glint(m, s * 0.15f, ny + uy * 0.09f + fy * 0.46f, nz + uz * 0.09f + fz * 0.46f, 0.13f + 0.06f * run, 0, 1 - gone);
        float open = 0.10f + 0.20f * run * air + 0.75f * yawn, jy = ny - uy * 0.12f + fy * 0.22f, jz = nz - uz * 0.12f + fz * 0.22f; ha -= open; bone(0, cos(ha), -sin(ha), 0, sin(ha), cos(ha)); put(m, HuntressModels.JAW, nx, jy, jz, 1.12f, -99, 99, 0, 0, gone);
        for (int s = -1; s <= 1; s += 2) {                                        // reach out together at the top of the leap, gather under the belly on the ground
            float lag = 0.06f * s, r = cos((ph + lag) * TAU * 0.5f + 0.1f), front = run * (0.95f * r + 0.25f) + 0.85f * str, bend = -run * (0.35f + 0.95f * clamp(-r)) - 0.05f, hind = run * (-0.95f * cos((ph + lag) * PI - 0.5f) + 0.1f) - 0.12f * str, knee = -run * 0.55f * clamp(cos((ph + lag) * PI + 0.6f)) + 0.03f;
            limb(m, HuntressModels.ARM, HuntressModels.PAW, s * 0.29f, 1.36f, 0.58f, 0.62f, 0, front - pa * (1 - run), bend * (1 - str), gone); limb(m, HuntressModels.THIGH, HuntressModels.SHANK, s * 0.24f, 1.38f, -1.02f, 0.58f, 0, hind - pa * (1 - run), knee, gone);
        }
        cat(0, 1.55f, -1.25f); spine(2, 1.15f + 0.4f * sin(t * 0.5f) * run - pa, 0.9f * sin(t * 0.55f + 1) - 0.7f * (1 - run) - 0.5f, 1.3f); bent(m, HuntressModels.TAIL, 0, hy, hz, 0.18f * sin(t * 0.4f), -0.98f, 2, 1.05f, gone);
        if (run > 0.05f) {                                                         // the dark it tears along with it
            for (int s = -1; s <= 1; s += 2) for (int j = 0; j < 2; j++) { for (int i = 0; i <= 6; i++) { float f = i / 6f; m.point(s * (0.30f + 0.10f * j + 0.12f * f), py + 1.7f - 0.75f * j + 0.22f * sin(f * 5 - t * 0.8f + j * 2) * f, pz - 0.7f - 4.2f * f, (0.50f - 0.42f * f) * (j == 0 ? 1 : 0.55f), alpha(j == 0 ? blend(INK, VIOLET, f) : blend(GOLD, AMBER, f), run * come * (1 - f) * smooth(f * 5) * 1.1f)); } m.ribbon(RIBBON, false, 1.2f, t * 0.12f); }
            if (ph < 0.45f && t > 5) for (int i = 0; i < 5; i++) { float o = ease(ph / 0.45f), g = i * 1.3f; puff(m, sin(g) * (0.4f + 1.1f * o), 0.2f + 0.5f * o, -1.0f - 1.6f * o + 0.5f * cos(g), 0.45f + 0.6f * o, i, (1 - ph / 0.45f) * run * 0.9f); }
        }
        if (go > 0) for (int i = 0; i < 9; i++) { float g = i * 2.4f; dash(m, sin(g) * 0.7f, 0.5f + 1.7f * rnd(i, 2) + go, -1.2f + 2.6f * rnd(i, 5), 0.1f, 0.8f, 0, 0.13f * (1 - go), i % 3 == 0 ? GOLD : VIOLET, 1); }
        claws(m, t);
    }
    /** Three curved cuts of gold hang in the air where a paw has gone through: one set at every landing. */
    private static void claws(MagicMesh m, float t) {
        for (int k = 0; k < 3; k++) {
            float u = (t - 6.6f - 5.8f * k) / 8.5f; if (u <= 0 || u >= 1) continue; float a = 1 - u, s = k % 2 == 0 ? 1 : -1, back = -u * 2.2f; if (k == 0) { lamp(m, 0, 1.4f, 2.7f + back, 1.3f * a, 0.7f * a); glint(m, 0, 1.5f, 2.7f + back, 1.4f * a, 0.5f, 1); }
            for (int j = 0; j < 3; j++) for (int q = 0; q < 2; q++) { for (int i = 0; i <= 7; i++) { float f = i / 7f, g = mix(-1.15f, 1.15f, Math.min(f, ease(u * 5))), r = 2.3f - 0.15f * j; m.point(s * (sin(g) * r * 0.75f), 1.6f - g * 1.4f + 0.1f * j, 2.0f + back + cos(g) * 1.15f + (j - 1) * 0.55f, (q == 0 ? 0.55f : 0.22f) * sin((i + 0.05f) / 7.1f * PI) * smooth(a * 2), q == 0 ? j == 1 ? GOLD : AMBER : PALE); } m.ribbon(SOLID, false, 0, 0.5f); }
        }
    }

    // ================================================================== Hunter's Blind
    private static void blind(MagicMesh m, float t) {
        // posts and wattle rise out of the ground, the roof of leaves is laid from the eaves to the ridge, at last the gold crescent is hung on it
        float fall = smooth((t - 45) / 8), up = ease((t - 1.0f) / 9), roof = ease((t - 5) / 8.5f), thud = t > 13 ? 0.05f * (float) Math.exp(-(t - 13) * 0.35f) * sin((t - 13) * 1.9f) : 0; turn(0, 0, thud);
        if (fall < 1) { put(m, HuntressModels.HIDE, 0, -0.5f * fall, 0, 1, -99, 0.02f + 4.7f * up, 0, 0, fall); put(m, HuntressModels.THATCH, 0, 0.7f * (1 - roof) - 0.9f * fall, 0, 1, -99, 0.4f + 4.2f * roof * (t < 5 ? 0 : 1), 0, 0, t < 5 ? 1 : fall); }
        if (fall < 0.9f && t > 5) put(m, HuntressModels.FOLIAGE, 0, 0.7f * (1 - roof) - 0.9f * fall, 0, 1 + 0.008f * sin(t * 0.3f) * (1 - fall), -99, 0.4f + 4.2f * roof, 0, 0, Math.max(0.015f, smooth(fall * 1.4f)))        /* never quite whole: rounding would let the empty parts of a cut-out through */;
        float hook = smooth((t - 10) / 3) * (1 - smooth((t - 44) / 4)); turn((float) Math.atan2(m.eye(0), m.eye(2)), 0, PI + 0.10f * sin(t * 0.4f) * hook); put(m, HuntressModels.CROOK, 0, 4.88f, -0.35f, 2.5f * hook, -99, 99, 0, 0, 1 - hook); glint(m, 0.2f, 5.3f, -0.2f, 1.5f * span(t, 12, 14, 16, 22), t * 0.05f, 1);
        // six twigs were held back; at 14 they spring out all round, and creep back when their work is done
        float u = t - 13, whip = u <= 0 ? -1.0f * smooth((t - 5) / 7) : 1.20f * (1 - cos(Math.min(u, 30) * 0.85f) * (float) Math.exp(-u * 0.16f)) * 0.72f - 1.0f * (float) Math.exp(-u * 0.9f);
        for (int k = 0; k < 6; k++) { float g = (k + 0.5f) * TAU / 6, s = smooth((t - 4 - 0.4f * k) / 5) * (1 - smooth((t - 24 - 0.6f * k) / 6)); if (s <= 0) continue; spine(1.8f, 0.35f * whip + 0.3f, whip, 1.1f); bent(m, HuntressModels.TWIG, sin(g) * 2.25f, 0.15f, cos(g) * 2.25f, sin(g), cos(g), 1.8f, 1.6f * s, 0); }
        float b = u / 12; if (b > 0 && b < 1) {
            float o = ease(b), a = 1 - b; for (int i = 0; i < 16; i++) { float g = i * TAU / 16 + 0.2f, d = 2.6f + 3.2f * o * (0.7f + 0.3f * rnd(i, 3)), h = 0.4f + 2.0f * rnd(i, 9) + 0.7f * o; dash(m, sin(g) * d, h, cos(g) * d, sin(g) * 2.4f * a, (h - 1) * 0.8f * a, cos(g) * 2.4f * a, 0.30f, i % 3 == 0 ? GOLD : i % 3 == 1 ? VIOLET : LILAC, smooth(a * 2)); leaf(m, sin(g + 0.2f) * (d + 0.4f), h + 0.4f * o - 1.2f * b * b, cos(g + 0.2f) * (d + 0.4f), 0.42f, g + b * 7, i + b * 9, smooth(a * 3)); }
        }
        // leaves blow off the roof all the while, and at the end it is nothing but leaves
        for (int i = 0; i < 52; i++) { float at = i < 8 ? 16 + 3.6f * i : 44.5f + 0.04f * (i - 8), q = (t - at) / 9.5f; if (q <= 0 || q >= 1) continue; float g = i * 2.4f, r = 1.9f + 1.2f * q, h = ((i < 8 ? 3 : 0.6f) + (i < 8 ? 1 : 3.4f) * rnd(i, 6)) * (1 - q * q) + 0.05f; leaf(m, sin(g) * r + 0.3f * sin(q * 8 + i), h, cos(g) * r, 0.44f, g + 0.8f * sin(q * 7), 0.8f + 0.9f * sin(q * 9 + i), smooth((1 - q) * 4) * smooth((55.9f - t) * 0.8f)); }
    }

    // ================================================================== Moon in the Well
    private static void well(MagicMesh m, float t) {
        final float cz = 8; float come = ease((t - 0.5f) / 9), sink = smooth((t - 53) / 8), y0 = -3.9f * (1 - come) - 4.0f * sink;
        turn(0.32f, 0, 0); if (come > 0 && sink < 1) put(m, HuntressModels.WELL, 0, y0, cz, 1.08f, -y0 / 1.08f, 99, 0, 0, 0);
        float wind = t < 13 ? -t * 0.55f : t < 24 ? -7.15f : t < 34 ? -7.15f + (t - 24) * 0.72f : t < 43 ? 0.05f : (t - 43) * -1.7f, ax = y0 + 2.27f; turn(0.32f, 0, 0); float SXx = sx, SZz = sz, FXx = fx, FZz = fz, cw = cos(wind), sw = sin(wind); if (come > 0 && sink < 1 && ax > 0.1f) { ux = FXx * sw; uy = cw; uz = FZz * sw; sx = SXx; sy = 0; sz = SZz; put(m, HuntressModels.CRANK, 0, ax, cz, 1.08f, -99, 99, 0, 0, 0); }
        float deep = t < 13 ? smooth((t - 4) / 8) : t < 24 ? 1 : t < 34 ? 1 - smooth((t - 24) / 10) : t < 43 ? 0 : smooth((t - 43) / 5), by = y0 + mix(1.02f, -0.6f, deep);
        if (come > 0.6f && sink < 0.9f && by > 0.05f) { turn(0.32f, 0, 0.05f * sin(t * 0.6f)); put(m, HuntressModels.BUCKET, 0, by, cz, 1.05f, Math.max(-99, (0.95f + y0 - by) / 1.05f - 0.25f), 99, 0, 0, 0); }
        if (come > 0.6f && sink < 1) rope(m, 0, ax - 0.1f, cz, 0, Math.max(y0 + 0.9f, by + 0.78f), cz, 0, 2, 0.05f, 1 - sink, t * 0.2f);
        // moonlight climbs out of it and lights the roof from below
        float beam = smooth((t - 9) / 8) * (1 - smooth((t - 44) / 5)), h = 6.8f * ease((t - 9) / 10), flash = span(t, 21, 22.5f, 24, 31);
        if (beam > 0.02f) {
            for (int i = 0; i < 9; i++) { float g = i * TAU / 9 + 0.2f + 0.05f * sin(t * 0.2f + i), sway = 0.85f + 0.15f * sin(t * 0.35f + i * 2), len = Math.min(h, 2.4f) * sway * (1 + 0.5f * flash); for (int j = 0; j < 2; j++) { for (int k = 0; k <= 3; k++) { float f = k / 3f, d = 0.75f + 0.62f * len * f; m.point(sin(g) * d, y0 + 1.05f + len * f, cz + cos(g) * d, (0.16f + 0.34f * f) * (j == 0 ? 1 : 0.4f), alpha(j == 0 ? blend(GOLD, AMBER, f) : PALE, beam * (j == 0 ? 0.62f : 0.8f) * (1 - f))); } m.ribbon(SOLID, false, 0, 0.5f); } }
            back(m, 0, y0 + 2.0f, cz, 1.0f, 2.4f + 1.6f * flash, alpha(GOLD, 0.7f * beam)); for (int i = 0; i < 6; i++) { float q = frac(t * 0.045f + i / 6f), g = i * 2.4f + t * 0.08f; glint(m, sin(g) * 0.7f, y0 + 1.1f + 3.4f * q, cz + cos(g) * 0.7f, 0.42f * sin(q * PI), t * 0.1f + i, beam); }
        }
        // from all sides the dark is poured into it like cloth, over the rim and down
        for (int k = 0; k < 6; k++) {
            float g = (k + 0.5f) * TAU / 6 + 0.2f, head = clamp((t - 9 - 0.3f * k) / 10.5f), tail = smooth((t - 21 - 0.6f * k) / 9); if (head <= 0 || tail >= 1) continue; int n = m.some(11, 7);
            for (int i = 0; i <= n; i++) {
                float f = mix(tail, head, i / (float) n), r = mix(6.9f - 2.4f * clamp(-cos(g)), 0.75f, f * (0.75f + 0.25f * f)), over = (float) Math.exp(-(r - 1.45f) * (r - 1.45f) * 0.55f), y = 0.12f + 1.45f * over - (r < 1.35f ? (1.35f - r) * 1.3f : 0) + 0.45f * sin(f * 9 - t * 0.5f + k) * (1 - over) * clamp(r / 4), G = g + 0.55f * (1 - f) * (1 - f), wide = mix(1.35f, 0.42f, smooth(f * 1.1f)) * smooth(i / 1.6f);
                for (int j = 0; j < 4; j++) { float c = j / 1.5f - 1, lift = 0.30f * Math.abs(c) * wide + 0.12f * sin(c * 5 + f * 14 + k); knot(sin(G) * r + cos(G) * c * wide, Math.max(0.05f, y + lift), cz + cos(G) * r - sin(G) * c * wide, 0.03f + 0.94f * j / 3f, frac(f * 1.6f) * 0.94f, smooth((1 - tail) * 4)); }
            }
            near = 0.75f * beam; gx = 0; gy = 1.7f; gz = cz; far = 4; cloth(m, 4, 128, 208, 64, 48); near = 0;
        }
        float b = (t - 21.4f) / 12; if (b > 0 && b < 1) {
            float o = ease(b), a = 1 - b; glint(m, 0, 2.2f, cz, 4.2f * a * smooth(b * 8), 0.4f, 1); lamp(m, 0, 2.2f, cz, 2.0f + 1.4f * o, 0.7f * a); for (int i = 0; i < 16; i++) { float g = i * 2.4f, d = 1.2f + 2.9f * rnd(i, 3) * o, y = 1.2f + (1.2f + 3.8f * rnd(i, 7)) * o - 2.6f * b * b; dash(m, sin(g) * d, y, cz + cos(g) * d, sin(g) * 1.5f * a, (1.8f - 3 * b) * a, cos(g) * 1.5f * a, 0.2f, i % 3 == 0 ? VIOLET : GOLD, smooth(a * 2)); }
        }
        // the bucket brings up a small full moon
        float r = 0.76f * smooth((t - 25) / 7), my = by + 0.82f, pop = (t - 43.5f) / 11; if (r > 0.02f && pop < 0) { float glow = smooth((t - 28) / 8); back(m, 0, my, cz, 0.8f, 1.6f + 1.3f * glow, alpha(AMBER, 0.8f * glow)); turn((float) Math.atan2(m.eye(0), m.eye(2) - cz) + 2.7f, 0, 0.1f); put(m, HuntressModels.MOON, 0, my, cz, r, -99, 99, 0.30f + 0.25f * glow, PALE, 0); m.halo(0, my, cz, r, 2.6f + 0.5f * sin(t * 0.7f), alpha(GOLD, glow)); glint(m, 0, my, cz, 2.6f * smooth((t - 39) / 4.5f), t * 0.02f, 1); }
        if (pop > 0 && pop < 1) {
            float o = ease(pop), a = 1 - pop; glint(m, 0, y0 + 1.9f, cz, 5.0f * a, 0.2f, 1); lamp(m, 0, y0 + 1.9f, cz, 2.2f + 2.2f * o, a);
            for (int i = 0; i < 10; i++) { float g = i * 2.4f, d = 0.5f + 3.8f * (0.4f + 0.6f * rnd(i, 3)) * o, y = Math.max(0.15f, 1.9f + (0.4f + 1.9f * rnd(i, 5)) * o - 4.4f * pop * pop); turn(g + pop * 6, pop * 8, g); put(m, i % 2 == 0 ? HuntressModels.SHARD0 : HuntressModels.SHARD1, sin(g) * d, y, cz + cos(g) * d, 0.55f, -99, 99, 0.3f, PALE, smooth((pop - 0.7f) / 0.3f)); dash(m, sin(g + 1) * d, y + 0.5f, cz + cos(g + 1) * d, sin(g + 1) * a, 0.4f * a, cos(g + 1) * a, 0.13f, GOLD, smooth(a * 2)); }
        }
        float drop = (t - 48.5f) / 7; if (drop > 0 && drop < 1) for (int i = 0; i < 8; i++) { float g = i * TAU / 8, o = ease(drop); dash(m, sin(g) * 0.75f * o, y0 + 1.2f + 1.7f * o - 2.6f * drop * drop, cz + cos(g) * 0.75f * o, sin(g) * 0.3f, 0.7f * (1 - 2 * drop), cos(g) * 0.3f, 0.12f, i % 2 == 0 ? 0xFF7C86D8 : LILAC, smooth((1 - drop) * 2)); }
        float dirt = t / 11; if (dirt < 1) for (int i = 0; i < 9; i++) { float g = i * TAU / 9, o = ease(dirt); puff(m, sin(g) * (1.3f + 0.9f * o), 0.25f + 0.4f * o, cz + cos(g) * (1.3f + 0.9f * o), 0.5f + 0.5f * o, i, (1 - dirt) * smooth(dirt * 6)); }
    }

    // ================================================================== Twelve Arrows at Midnight
    private static void twelve(MagicMesh m, float t) {
        // the quiver comes off their back and turns over by itself
        float q = span(t, 0.5f, 3, 11.5f, 14), flip = smooth((t - 3) / 4) * PI * 0.94f; if (q > 0.02f) { ux = sin(flip); uy = cos(flip); uz = 0; sx = uy; sy = -ux; sz = 0; float shake = 0.06f * sin(t * 2.4f) * smooth((t - 6) / 2); put(m, HuntressModels.QUIVER, 0.0f, 3.0f + shake + 0.35f * q, 0.0f, 1.75f * q, -99, 99, 0, 0, 1 - q); }
        float beat = t < 11 ? -1 : t < 20 ? 12 * (float) Math.pow((t - 11) / 9, 1.7) : -1;
        for (int i = 0; i < 12; i++) {
            float g = i * TAU / 12, dx = sin(g), dz = cos(g), in = smooth((t - 4.5f - 0.38f * i) / 3), u = (t - 20) / 6.2f; if (in <= 0) continue;
            float r = mix(0.1f, 1.15f, in) + 0.10f * smooth((t - 15) / 5) * -1, y = mix(3.0f, 1.55f, in) + 0.05f * sin(t * 0.35f + i), up = mix(-1.5f, 0.52f, in);
            if (u <= 0) {
                bone(dx * cos(up), sin(up), dz * cos(up), dz, 0, -dx); put(m, HuntressModels.ARROW, dx * r, y, dz * r, 0.98f, -99, 99, 0, 0, 1 - smooth(in * 3)); float lit = beat < 0 ? 0 : clamp(1 - Math.abs(beat - i - 0.5f) * 0.55f) + (beat > i ? 0.45f : 0), ex = dx * (r + 2.75f * cos(up)), ey = y + 2.75f * sin(up), ez = dz * (r + 2.75f * cos(up)); glint(m, ex, ey, ez, 0.85f * lit, 0.2f, 1);
                continue;
            }
            // loose: up and out in a heavy streak of night, down again on the ring
            float f = Math.min(1, u), R = 1.15f + 1.4f + 5.4f * f, H = 2.7f + 5.4f * f - 7.8f * f * f, vy = 5.4f - 15.6f * f, vr = 5.4f, l = len(vy, vr, 0); vy /= l; vr /= l;
            if (u < 1) { bone(dx * vr, vy, dz * vr, dz, 0, -dx); put(m, HuntressModels.ARROW, dx * (R - vr * 1.5f), H - vy * 1.5f, dz * (R - vr * 1.5f), 1.05f, -99, 99, 0, 0, 0); }
            float fade = 1 - smooth((u - 1.0f) / 1.0f); if (fade > 0) for (int j = 0; j < 2; j++) { float from = Math.max(0, f - 0.75f) + 0.4f * clamp(u - 1); for (int k = 0; k <= 6; k++) { float c = k / 6f, F = mix(from, f, c); m.point(dx * (2.55f + 5.4f * F), Math.max(0.1f, 2.7f + 5.4f * F - 7.8f * F * F), dz * (2.55f + 5.4f * F), (j == 0 ? 0.62f : 0.42f) * (0.03f + c) * (k == 6 ? 0.1f : 1) * fade, j == 0 ? blend(AMBER, GOLD, c) : blend(DEEP, VIOLET, c * 0.8f)); } m.ribbon(SOLID, false, 0, 0.5f); }
            float b = (t - 25.7f - 0.22f * (i % 4)) / 25; if (b <= 0 || b >= 1) continue; float o = ease(b), a = 1 - b, X = dx * 7.95f, Z = dz * 7.95f;      // a splash of night: a crown of it stands up and falls back
            for (int k = 0; k < 6; k++) { float w = k * TAU / 6 + i, up2 = (2.1f + 1.5f * rnd(k, i)) * sin((float) Math.pow(b, 0.6) * PI); for (int j = 0; j <= 3; j++) { float c = j / 3f, wide = 0.22f + (0.55f + 1.0f * o) * (0.30f + c * c); m.point(X + sin(w) * wide, 0.02f + up2 * c * (1 - 0.18f * c * c), Z + cos(w) * wide, (0.55f - 0.12f * c) * (j == 3 ? 0.12f : 1) * smooth(a * 3), j == 0 ? DEEP : j == 1 ? VIOLET : j == 2 ? LILAC : GOLD); } m.ribbon(SOLID, false, 0, 0.5f); }
            float in2 = smooth((b - 0.55f) / 0.35f); if (in2 < 1) { bone(dx * 0.42f, -1, dz * 0.42f, dz, 0, -dx); put(m, HuntressModels.ARROW, X - dx * 0.55f, 1.35f - 0.05f * sin(b * 60) * a * a, Z - dz * 0.55f, 1.05f, -99, 99, 0, 0, in2); }      // it stays in the ground, still trembling
            glint(m, X, 0.35f, Z, 0.8f * a * a * a, i, 1); for (int k = 0; k < 1; k++) { float w = k * 2.1f + i; dash(m, X + sin(w) * 1.1f * o, 0.4f + 2.6f * o - 3.0f * b * b + 0.4f * k * o, Z + cos(w) * 1.1f * o, sin(w) * 0.5f * a, (1.3f - 2.6f * b) * a, cos(w) * 0.5f * a, 0.13f, k == 0 ? GOLD : VIOLET, smooth(a * 2)); }
        }
        float s = (t - 19.8f) / 9; if (s > 0 && s < 1) { float o = ease(s), a = 1 - s; for (int j = 0; j < 12; j++) { float g = (j + 0.5f) * TAU / 12, r = 1.4f + 3.6f * o; dash(m, sin(g) * r, 2.4f + 1.2f * o, cos(g) * r, sin(g) * 2.4f * a, 0.9f * a, cos(g) * 2.4f * a, 0.20f * a, j % 2 == 0 ? GOLD : LILAC, smooth(a * 2)); } }
    }
}
