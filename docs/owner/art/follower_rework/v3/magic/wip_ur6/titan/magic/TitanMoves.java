package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * The ten attacks of the Titan of Ash: carved stone, old bronze, oak and faded cloth built solid ({@link TitanModels}, from Blender), and ash: heavy grey heaps, falls and rolling banks with warm light underneath.
 * The poses are in docs/owner/art/follower_rework/titan_of_ash/effects; the moments here follow them. Render thread only, nothing is allocated while drawing.
 */
final class TitanMoves {
    private TitanMoves() {}

    static final java.util.Set<String> MOVES = java.util.Set.of("titan_the_walls_remember", "titan_the_aqueduct_comes_down", "titan_the_buried_head_speaks",
            "titan_the_hand_says_no", "titan_ram_for_the_gate", "titan_one_foot_of_the_colossus",
            "titan_hourglass_of_ash", "titan_drawbridge_up", "titan_a_statue_falls_over", "titan_masks_of_the_old_theatre");
    private static final int WHITE = 0xFFFFFFFF, ASH = 0xFFB4A89C, PALE = 0xFFD8CEC0, DUSK = 0xFF7A6E66, GOLD = 0xFFF6C050, WARM = 0xFFFFE2A0, AMBER = 0xFFE09428;
    private static final float TAU = 6.2832f, PI = 3.1416f;

    static boolean draw(String move, MagicMesh m, float t) {
        switch (move) {
            case "titan_the_walls_remember" -> walls(m, t);
            case "titan_the_aqueduct_comes_down" -> aqueduct(m, t);
            case "titan_the_buried_head_speaks" -> head(m, t);
            case "titan_the_hand_says_no" -> hand(m, t);
            case "titan_ram_for_the_gate" -> ram(m, t);
            case "titan_one_foot_of_the_colossus" -> foot(m, t);
            case "titan_hourglass_of_ash" -> hourglass(m, t);
            case "titan_drawbridge_up" -> gate(m, t);
            case "titan_a_statue_falls_over" -> statue(m, t);
            case "titan_masks_of_the_old_theatre" -> masks(m, t);
            default -> { return false; }
        }
        return true;
    }

    // ------------------------------------------------------------------ small parts all of them use
    /** The way a thing is turned: side, up and front, set by {@link #turn} or {@link #lean}. */
    private static float sx, sy, sz, ux, uy, uz, fx, fy, fz;
    /** Yaw to its left (+x), pitch = the nose goes up, roll round the way it looks. */
    private static void turn(float yaw, float pitch, float roll) {
        float c = cos(pitch), a = cos(yaw), b = sin(yaw); fx = b * c; fy = sin(pitch); fz = a * c;
        float x = a, z = -b, vx = fy * z, vy = fz * x - fx * z, vz = -fy * x, p = cos(roll), q = sin(roll);
        sx = x * p + vx * q; sy = vy * q; sz = z * p + vz * q; ux = vx * p - x * q; uy = vy * p; uz = vz * p - z * q;
    }
    /** What stands there leans over by {@code a} towards the direction dx, dz (length 1), after it was turned by yaw. */
    private static void lean(float yaw, float dx, float dz, float a) {
        float c = cos(a), s = sin(a), x = cos(yaw), z = -sin(yaw), d = x * dx + z * dz;
        ux = dx * s; uy = c; uz = dz * s; sx = x + dx * d * (c - 1); sy = -d * s; sz = z + dz * d * (c - 1);
        fx = sy * uz - sz * uy; fy = sz * ux - sx * uz; fz = sx * uy - sy * ux;
    }
    private static void put(MagicMesh m, Props.Model d, float x, float y, float z, float scale) { put(m, d, x, y, z, scale, 0, 0, 0); }
    /** A solid thing as {@link #turn} left it; what lies under the ground is cut off as far as it stands upright. {@code hot} 0..1 = turned to light, {@code gone} 0..1 = fallen to ash from the top down. */
    private static void put(MagicMesh m, Props.Model d, float x, float y, float z, float scale, float hot, int light, float gone) {
        if (scale <= 0.01f || y + d.high * scale < 0 && uy > 0.8f) return;
        Props.thing(m, KIT_TITAN, d, x, y, z, ux, uy, uz, sx, sy, sz, scale, uy > 0.8f ? -y / (scale * uy) : -99, 99, 1, hot, light, gone);
    }
    /** A place given in the frame of a thing at x y z that {@link #turn} turned. */
    private static float ax, ay, az;
    private static void on(float x, float y, float z, float a, float b, float c) { ax = x + sx * a + ux * b + fx * c; ay = y + sy * a + uy * b + fy * c; az = z + sz * a + uz * b + fz * c; }

    /** The follower's own ash, painted into the free corners of its sigil: two heaps, a fall, a drift. */
    private static final int HEAP = 0, HEAP2 = 1, FALL = 2, DRIFT = 3;
    private static final float[] see = new float[10];
    private static float cu(int c, float u) { return (c < 2 ? 0.6f + 34.8f * u : 220.6f + 34.8f * u) / 256f; }
    private static float cv(int c, float v) { return (c == HEAP || c == FALL ? 0.6f + 34.8f * v : 220.6f + 34.8f * v) / 256f; }
    /** One picture of ash that faces you: {@code top} is its colour above, {@code low} below (the warm light lies underneath). */
    private static void ash(MagicMesh m, int cell, float x, float y, float z, float wide, float high, float turn, int top, int low) {
        if ((top >>> 24) + (low >>> 24) < 8 || wide < 0.02f) return;
        m.facing(x, y, z, see); float near = clamp((see[9] / Math.max(wide, high) - 1.1f) / 2); if (near <= 0) return; if (near < 1) { top = alpha(top, near); low = alpha(low, near); }
        float c = cos(turn), s = sin(turn);
        for (int k = 0; k < 4; k++) {
            float a = (k % 2 == 0 ? -1 : 1) * wide, b = (k < 2 ? -1 : 1) * high, p = a * c - b * s, q = a * s + b * c;
            m.node(x + see[3] * p + see[6] * q, y + see[7] * q, z + see[5] * p + see[8] * q, cu(cell, k % 2), cv(cell, k < 2 ? 1 : 0), blend(low, top, 0.5f + 0.5f * q / Math.max(wide, high)));
        }
        m.net(SIGN_TITAN, false, 2);
    }
    /** A round heap of ash that swells and thins: first its dark underside, then the light body. {@code on} 0..1, {@code warm} 0..1 = light under it. */
    private static void heap(MagicMesh m, int k, float t, float x, float y, float z, float r, float on, float warm) {
        if (on <= 0.03f) return;
        float w = r * (1.05f + 0.2f * rnd(k, 71)), h = r * (0.85f + 0.15f * rnd(k, 72)), g = (k % 2 == 0 ? 1 : -1) * t * 0.012f + rnd(k, 73) * 0.8f - 0.4f; y = Math.max(y, h * 0.62f);
        ash(m, k % 2, x, y - 0.12f * r, z, w * 1.12f, h * 1.08f, g, alpha(0xFF988A7E, 0.80f * on), alpha(blend(0xFF8C8076, AMBER, 0.55f * warm), 0.85f * on));
        ash(m, (k + 1) % 2, x, y + 0.06f * r, z, w * 0.92f, h * 0.90f, -g, alpha(PALE, 0.74f * on), alpha(blend(ASH, GOLD, 0.6f * warm), 0.62f * on));
    }
    /** Ash that hangs down as a curtain or rises as one: a sheet from a to b, {@code y0} to {@code y1}. */
    private static void fall(MagicMesh m, float x0, float z0, float x1, float z1, float y0, float y1, float run, float on, int top, int low) {
        if (on <= 0.02f || y1 - y0 < 0.05f) return;
        for (int j = 0; j < 4; j++) for (int i = 0; i < 2; i++) { float f = j / 3f; m.node(mix(x0, x1, i), mix(y1, y0, f), mix(z0, z1, i), cu(FALL, i), cv(FALL, 0.03f + 0.94f * f), alpha(blend(top, low, f), on * (j == 0 ? 0.55f : 1) * (0.8f + 0.2f * sin(run + f * 5)))); }
        m.net(SIGN_TITAN, false, 2);
    }
    /** Pieces of stone thrown up from a place, turning over, that fall and lie. */
    private static void fling(MagicMesh m, int salt, float x, float y, float z, float wide, float far, float up, float size, int many, float e) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0; i < many; i++) {
            float a = i * 2.4f + salt, q = 0.3f + 0.7f * rnd(i, salt), d = wide * (0.4f + 0.6f * rnd(i, salt + 5)) + far * q * ease(e * 1.3f), g = Math.min(1, e * 1.5f), h = y * (1 - g * g) + up * (0.35f + 0.65f * rnd(i, salt + 1)) * 4 * g * (1 - g), s = size * (0.55f + 0.7f * rnd(i, salt + 2)) * clamp((1 - e) * 4) * clamp(e * 12);
            turn(a + 3 * g, 7 * g * (rnd(i, salt + 3) - 0.3f), i); put(m, STONES[i % 3], x + cos(a) * d, Math.max(0.12f * s, h), z + sin(a) * d, s);
        }
    }
    private static final Props.Model[] STONES = {TitanModels.STONE0, TitanModels.STONE1, TitanModels.STONE2};
    /** Warm light that stands behind or under something: a full body of its colour, a hot heart on it. */
    private static void glow(MagicMesh m, float x, float y, float z, float r, float on) {
        if (on <= 0.02f) return;
        m.sprite(SOFT, false, x, y, z, r, 0, alpha(GOLD, 0.62f * on)); m.sprite(SOFT, true, x, y, z, r * 0.7f, 0, alpha(WARM, 0.55f * on));
    }

    // ------------------------------------------------------------------ The Walls Remember
    /** The circle the walls stand on, and where the five carved people of a wall stand in it. */
    private static final float WR = 9.05f, STEP = 0.262f;
    private static final float[] friends = {3.4f, 1.6f, -3.0f, 3.2f, -2.4f, -3.0f};
    /** Who stands there: 0 soldier, 1 baker, 2 child, 3 the old dog. */
    private static final int[] PEOPLE = {0, 1, 2, 0, 0, 2, 0, 1, 0, 1, 0, 3, 1, 0, 2, 0};
    private static float risen(int k, float t) { float u = clamp((t - 23 - 2.6f * k) / 13); return 1 - (float) Math.pow(1 - u, 2.6); }

    /** The hand lies on the ground and the plan of a city draws itself round it in gold. The ash trickles upwards along the plan's wall, and out of it four curved pieces of city wall rise, a carved band of people on both sides. Light runs through the band and they wake: heads turn, one round shield after the other goes up, all round. At the last one the walls give their light to every friend, it stays on them as a thin coat of stone; the people wave, the ash falls. */
    private static void walls(MagicMesh m, float t) {
        if (t <= 0 || t >= 114) return;
        // the plan: a bed of ash that spreads under the pen, the drawing on it
        float bed = smooth((t - 5) / 9), over = smooth((t - 92) / 16), R = 8.1f;
        if (bed > 0 && over < 1) {
            int n = 14; float r = R * 1.04f * bed;
            for (int j = 0; j < 3; j++) for (int i = 0; i <= n; i++) { float a = TAU * i / n, q = r * (j == 0 ? 0.001f : j == 1 ? 0.72f : 1 + 0.035f * sin(i * 2.3f) * sin(i * 0.9f + 1)); m.node(sin(a) * q, j == 2 ? 0.02f : 0.07f, cos(a) * q, (2 + 60 * fold(sin(a) * q * 0.16f + 0.3f)) / 256f, (146 + 44 * fold(cos(a) * q * 0.2f)) / 256f, alpha(j == 2 ? 0xFF8C8078 : 0xFFA89C92, 1 - over)); }
            m.net(KIT_TITAN, false, n + 1);
            float drawn = clamp((t - 7) / 27), hold = 1 - smooth((t - 84) / 12);
            for (int j = 0; j < 3; j++) for (int i = 0; i <= n; i++) { float a = TAU * i / n, q = j == 0 ? 0 : j == 1 ? 0.60f : 1f, pen = clamp(drawn * 1.35f - (j == 2 ? 0 : 0.18f)) * 1.2f, w = clamp((pen - i / (float) n) * 5) * hold; m.node(sin(a) * q * R, 0.10f, cos(a) * q * R, 0.5f + 0.5f * sin(a) * q, 0.5f - 0.5f * cos(a) * q, alpha(blend(AMBER, GOLD, 0.5f + 0.5f * sin(t * 0.25f - q * 4)), w)); }
            m.net(SIGN_TITAN, false, n + 1);
            m.sigil(SIGN_TITAN, 0, 0.14f, 0, 0, 1, 0, R, 0, 0.02f, drawn, smooth((t - 84) / 14), alpha(WARM, 0.8f * hold), alpha(GOLD, 0.8f * hold));
        }
        glow(m, -0.45f, 0.35f, 0.75f, 0.9f, span(t, 7, 10, 26, 36));                                                   // under the great hand
        // ash that runs upwards where a wall is to stand, and lies in a bank at its foot
        for (int k = 0; k < 4; k++) {
            float A = TAU * (k + 0.5f) / 4, go = span(t, 15 + 2.6f * k, 21 + 2.6f * k, 31 + 2.6f * k, 39 + 2.6f * k), top = 7.5f * smooth((t - 15 - 2.6f * k) / 12), up = risen(k, t), sink = smooth((t - 97 - 1.2f * k) / 14);
            if (go > 0) for (int i = 0, n = m.some(6, 3); i < n; i++) { float a = A + (i + 0.5f - n / 2f) * 1.06f / n, d = 0.55f / n, r = WR + 0.75f * (i % 2 * 2 - 1), h = top * (0.7f + 0.3f * rnd(i + 7 * k, 3)); fall(m, sin(a - d) * r, cos(a - d) * r, sin(a + d) * r, cos(a + d) * r, 0.05f, h, t * 0.8f + i, go * 0.85f, PALE, blend(ASH, GOLD, 0.6f)); }
            float foot = Math.max(span(t, 18 + 2.6f * k, 25 + 2.6f * k, 36 + 2.6f * k, 46 + 2.6f * k), span(t, 94 + k, 100 + k, 105 + k, 113.5f));
            if (foot > 0) for (int i = 0, n = m.some(6, 3); i < n; i++) { float a = A + (i + 0.5f - n / 2f) * 1.2f / n, r = WR + (i % 2 == 0 ? 1.25f : -1.15f); heap(m, i + k, t, sin(a) * r, 0.5f, cos(a) * r, (1.25f + 0.4f * rnd(i + 5 * k, 6)) * (0.6f + 0.4f * foot), foot * 0.95f, 0.75f * (1 - sink)); }
            if (up <= 0 || sink >= 1) continue;
            float y = -7.4f * (1 - up) - 8.2f * sink * sink + (up < 1 ? 0.03f * sin(t * 2.6f + k) : 0);
            turn(A, 0, 0); put(m, TitanModels.WALL_TOP, 0, y, 0, 1); if (seen(m, A, 1, 9.35f)) put(m, TitanModels.WALL_OUT, 0, y, 0, 1); if (seen(m, A, -1, 8.75f)) put(m, TitanModels.WALL_IN, 0, y, 0, 1);
            people(m, t, k, A, y, up);
        }
        // the hour of the shields: light goes from the walls to every friend
        int n = m.places < 0 ? 3 : m.places;
        for (int i = -1; i < n; i++) {
            float x = i < 0 ? 0 : m.places < 0 ? friends[i * 2] : m.place[i * 3], y = i < 0 || m.places < 0 ? 0 : m.place[i * 3 + 1], z = i < 0 ? 0 : m.places < 0 ? friends[i * 2 + 1] : m.place[i * 3 + 2];
            if (i >= 0 && x * x + z * z < 0.5f) continue;
            coat(m, t, i + 1, x, y, z);
        }
        // at the end ash falls over all of it
        float rain = span(t, 88, 95, 102, 113);
        if (rain > 0) for (int i = 0, q = m.some(14, 6); i < q; i++) { float a = i * 2.4f, r = 2.5f + 7.5f * (float) Math.sqrt(rnd(i, 31)), d = 0.8f + 0.6f * rnd(i, 32), e = frac(t * 0.035f + rnd(i, 33)), top = 8.2f - 5 * e, x = sin(a) * r, z = cos(a) * r; fall(m, x - cos(a) * d, z + sin(a) * d, x + cos(a) * d, z - sin(a) * d, Math.max(0, top - 3.2f), top, t * 0.2f + i, rain * 0.65f * clamp(e * 5) * clamp((1 - e) * 4), PALE, DUSK); }
    }
    /** A blow: slow to start, fast where it lands. */
    private static float snap(float v) { v = clamp(v); return v * v * (0.4f + 0.6f * v); }
    private static float fold(float v) { v = Math.abs(v) % 2; return v > 1 ? 2 - v : v; }

    /** Whether any of that side of a wall can be seen from where the camera is. */
    private static boolean seen(MagicMesh m, float A, int side, float r) { for (int i = -1; i < 2; i++) if ((m.eye(0) * sin(A + 0.54f * i) + m.eye(2) * cos(A + 0.54f * i) - r) * side > 0) return true; return false; }
    /** The band of one wall, on both sides: who stands there steps out of the stone when the light has passed, turns the head, closes ranks and lifts the shield. */
    private static void people(MagicMesh m, float t, int k, float A, float y, float up) {
        for (int side = 1; side >= -1; side -= 2) {
            float r0 = side > 0 ? 9.35f : 8.75f; if (((m.eye(0) - sin(A) * r0) * sin(A) + (m.eye(2) - cos(A) * r0) * cos(A)) * side < -4.2f) continue;      // the side you cannot see
            // the light that runs through the band behind them
            float lit = smooth((t - 38 - 2 * k) / 5) * (1 - smooth((t - 86) / 10));
            if (lit > 0 && up > 0.6f) { for (int j = 0; j < 3; j++) for (int i = 0; i <= 4; i++) { float a = A + (i / 2f - 1) * 0.53f, r = r0 + 0.05f * side, on = lit * clamp((t - 38 - 2 * k) * 0.35f - i * 0.38f); m.node(sin(a) * r, y + 1.78f + 1.72f * j, cos(a) * r, 0.5f, 0.5f, alpha(j == 1 ? WARM : GOLD, on * (j == 1 ? 0.95f : 0.5f) * (0.8f + 0.2f * sin(t * 0.3f - i)))); } m.net(SOFT, false, 5); }
            for (int i = 0; i < 4; i++) {
                int who = PEOPLE[k * 4 + i], id = k * 4 + i; float wake = 40 + 0.78f * id, on = smooth((t - wake) / 4), raise = smooth((t - wake - 1.2f) / 3.2f), over = raise > 0 && raise < 1 ? 0.12f * sin(raise * PI) : 0, back = smooth((t - 84 - 0.3f * id) / 6);
                float a = A + (i - 1.5f) * STEP * (1 - 0.06f * on) * side, r = r0 + side * (-0.24f + 0.26f * on * (1 - back)), wave = on * back * (1 - smooth((t - 100) / 5)), yaw = side > 0 ? a : a + PI, px = sin(a) * r, pz = cos(a) * r, py = y + 1.75f, high = who == 2 ? 1.42f : who == 3 ? 0 : 2.12f, look = (rnd(id, 8) < 0.5f ? 0.55f : -0.55f) * on * (1 - raise * 0.6f) + 0.35f * wave * sin(t * 0.4f);
                if (((m.eye(0) - px) * sin(a) + (m.eye(2) - pz) * cos(a)) * side < -0.3f) continue;
                turn(yaw, 0, 0); float grey = 0.30f * (1 - on);
                put(m, who == 0 ? TitanModels.SOLDIER : who == 1 ? TitanModels.BAKER : who == 2 ? TitanModels.CHILD : TitanModels.DOG, px, py, pz, 1, grey, 0xFF9C9084, 0);
                if (who == 3) { on(px, py, pz, 0.38f, 1.02f, 0.24f); turn(yaw + 0.5f * look, 0, 0.55f * raise - 0.25f * (1 - on)); put(m, TitanModels.DOG_HEAD, ax, ay, az, 1.05f, grey, 0xFF9C9084, 0); continue; }
                on(px, py, pz, 0, high + 0.20f, 0.18f); float hx = ax, hy = ay, hz = az;
                float s = who == 2 ? 0.66f : 0.88f, lift = raise * (1 - 0.75f * back) + over; on(px, py, pz, mix(0.50f, 0.74f, lift), mix(who == 2 ? 0.75f : 1.10f, who == 2 ? 2.05f : 2.62f, lift) + 0.10f * wave * sin(t * 0.9f + id), mix(0.42f, 0.86f, lift)); float qx = ax, qy = ay, qz = az;
                turn(yaw + look, 0.10f * raise, 0); put(m, who == 0 ? TitanModels.HEAD_SOLDIER : who == 1 ? TitanModels.HEAD_BAKER : TitanModels.HEAD_CHILD, hx, hy, hz, 1.05f, grey, 0xFF9C9084, 0);
                turn(yaw, 0.22f * lift, 0.35f * wave * sin(t * 0.9f + id)); put(m, who == 1 ? TitanModels.TRAY : TitanModels.SHIELD, qx, qy, qz, s, grey, 0xFF9C9084, 0);
                float flash = span(t, wake + 3, wake + 4.4f, wake + 5, wake + 9) + (id % 2 == 0 ? 0.8f : 0) * span(t, 54.5f, 56.5f, 58, 66); if (flash > 0.02f) m.sprite(SOFT, false, qx + fx * 0.4f, qy, qz + fz * 0.4f, 1.15f * s, 0, alpha(GOLD, Math.min(1, flash) * 0.6f));
            }
        }
    }
    /** What a friend gets: broad bands of warm light from two walls, and plates of stone that close round the body and stay for a while. */
    private static void coat(MagicMesh m, float t, int k, float x, float y, float z) {
        float come = clamp((t - 54.5f - 0.6f * k) / 6), fade = 1 - smooth((t - 63) / 7);
        if (come > 0 && fade > 0) for (int i = 0; i < 2; i++) {
            float a = TAU * (k + 2 * i + 0.5f) / 4, wx = sin(a) * 8.3f, wz = cos(a) * 8.3f, ring = i * PI + k, f = ease(clamp(come - 0.12f * i)), size = 0.55f * clamp(come * 6) * fade;
            // two shields of light come from two walls and stand at the friend's sides
            for (int j = 1; j >= 0; j--) { float g = Math.max(0, f - 0.09f * j * (1 - f) * 4), b = PI * g, px = mix(wx, x + 0.95f * sin(ring), g) + 0.6f * sin(b) * cos(a), py = mix(4.0f, y + 1.15f, g) + 1.9f * sin(b), pz = mix(wz, z + 0.95f * cos(ring), g) - 0.6f * sin(b) * sin(a); if (j > 0) m.sprite(SOFT, false, px, py, pz, (0.95f - 0.15f * j) * size * 1.7f, 0, alpha(WARM, 0.75f * fade * (1 - 0.18f * j))); else { turn(mix(a + PI, ring, g), 0, t * 0.12f); put(m, TitanModels.SHIELD, px, py, pz, size * 1.15f, 0.6f, GOLD, 1 - fade); } }
        }
        float shut = clamp((t - 57.5f - 0.5f * k) / 4), hold = 1 - smooth((t - 100) / 10);
        if (shut > 0 && hold > 0) {
            float open = 1 - shut; turn(k * 0.7f * open, 0, 0); put(m, TitanModels.COAT, x, y + 0.02f + 0.5f * open * open, z, 1.06f + 1.1f * open * open, 0.85f * (1 - smooth((t - 60) / 9)), WARM, 1 - hold);
            m.sprite(SOFT, false, x, y + 1.0f, z, 1.5f + 0.8f * shut, 0, alpha(GOLD, span(t, 58, 61, 63, 74) * 0.45f));
        }
        float puff = (t - 60.5f - 0.5f * k) / 16; if (puff > 0 && puff < 1) for (int i = 0; i < 2; i++) { float a = PI * i + k + 0.7f, r = 0.7f + 1.4f * ease(puff); heap(m, i, t, x + sin(a) * r, y + 0.3f, z + cos(a) * r, 0.55f, (1 - puff) * clamp(puff * 8), 0.5f); }
    }

    // ------------------------------------------------------------------ The Aqueduct Comes Down
    private static final float BAY = 4.6f, Z0 = 2.3f;
    /** When a bay lets go; the lower arch of the last one stays standing for a while. */
    private static float breaks(int b) { return 31 + 4.8f * b; }
    /** One stone of the aqueduct: it stands at y, lets go at {@code when}, turns over as it falls, lies half in the ash and falls to ash itself. */
    private static void stone(MagicMesh m, Props.Model d, float t, int k, float y, float z, float yaw, float rise, float when, float half, float spin) {
        float e = t - when, x = 0, sway = e > -5 && e < 0 ? 0.03f * sin(t * 3 + k) * (1 + e / 5) : 0;
        if (e <= 0) { turn(yaw, 0, sway); put(m, d, x + sway, y + rise, z, 1); return; }
        float lie = half * (0.35f + 0.4f * rnd(k, 51)), tf = (float) Math.sqrt(Math.max(0, y - lie) / 0.16f), f = Math.min(e, tf), side = (rnd(k, 52) < 0.5f ? -1 : 1) * (0.5f + 1.3f * rnd(k, 53)), h = y - 0.16f * f * f, after = e - tf, hop = after > 0 && after < 5 ? 0.55f * sin(after / 5 * PI) : 0, end = smooth((t - 70 - 6 * rnd(k, 54)) / 10);
        if (end >= 1) return;
        float g = f / Math.max(1, tf), w = spin * g * g * (0.7f + 0.8f * rnd(k, 55)) + 0.05f * hop; turn(yaw + 0.7f * g * (rnd(k, 56) - 0.5f), w, 0.5f * side * g); put(m, d, side * g * g, h + hop - 1.3f * half * end, z + 1.1f * g * g * (rnd(k, 57) - 0.2f), 1 - 0.12f * end, 0, 0, end);
    }

    /** A pier: when its arch has gone it leans, a little late, falls to one side and lies there. */
    private static void pier(MagicMesh m, float t, int k, float z, float rise, float when) {
        float e = clamp((t - when) / 9), s = k % 2 * 2 - 1, end = smooth((t - 74 - k) / 8); if (end >= 1) return;
        lean(0, s * 0.94f, 0.34f, 1.42f * e * e * e); put(m, TitanModels.AQ_PIER, 0.9f * s * e * e, rise + 0.25f * e - 0.9f * end, z, 1, 0, 0, end);
        float d = (t - when - 8) / 14; if (d > 0 && d < 1) for (int i = 0; i < 4; i++) heap(m, i + k, t, s * (1.4f + 1.1f * i + 0.8f * d), 0.4f + 0.7f * d, z + 0.35f * i, 0.8f + 0.7f * d, clamp(d * 9) * (1 - d), 0.4f * (1 - d));
    }

    /** An aqueduct of two storeys grows out of the ground along the line, ash runs in its channel like water, grass on top. It stands for a breath. A crack of light runs up the first pier, and arch after arch gives way down the line: the upper storey folds over the lower, blocks as big as carts tumble, the grey flood pours out of the torn channel and runs along. The last arch thinks about it for a while. */
    private static void aqueduct(MagicMesh m, float t) {
        if (t <= 0 || t >= 88) return;
        for (int b = 0; b < 5; b++) {
            float u = clamp((t - 3 - 2.9f * b) / 11), rise = -10.6f * (1 - u) * (1 - u) * (1 + 0.6f * u), z = Z0 + BAY * (b + 0.5f), go = breaks(b), last = b == 4 ? 66 : go + 3; if (u <= 0) continue;
            if (u < 1) for (int i = 0; i < 4; i++) { float s = i % 2 * 2 - 1; heap(m, i + b, t, 1.9f * s, 0.5f, z + (i < 2 ? -1.5f : 1.5f), 1.15f + 0.3f * rnd(i + b, 5), clamp(u * 6) * clamp((1 - u) * 5) * 0.95f, 0.8f); }
            pier(m, t, b, z - BAY / 2, rise, b == 4 ? 67 : go + 7 + 2 * b);
            if (b == 4) pier(m, t, 5, z + BAY / 2, rise, 70);
            for (int i = 0; i < 2; i++) {
                float s = i * 2 - 1, q = z + s * BAY / 4; int k = b * 9 + i * 4;
                stone(m, TitanModels.AQ_ARCH, t, k + 1, 4.6f, z + s * 1.2f, s > 0 ? 0 : PI, rise, last + 1.4f * i, 1.1f, 1.6f * (i == 0 ? 1 : -1));
                stone(m, TitanModels.AQ_UPPER, t, k + 2, 7.2f, q, 0, rise, go + 1.0f + 1.6f * i, 1.2f, 2.4f);
                stone(m, TitanModels.AQ_CHANNEL, t, k + 3, 9.0f, q, 0, rise, go + 1.6f * i, 0.8f, 3.0f);
            }
        }
        float crack = clamp((t - 26.5f) / 4); if (crack > 0 && t < 38) { turn(0, 0, 0); Props.thing(m, KIT_TITAN, TitanModels.AQ_CRACK, 0, 0, Z0, 0, 1, 0, 1, 0, 0, 1, 0, 3.4f * crack, 1, 0.5f, WARM, clamp((t - 33) / 5)); glow(m, -1.5f, 3.3f * crack, Z0, 1.1f, span(t, 27, 29, 31, 34)); glow(m, 1.5f, 3.3f * crack, Z0, 1.1f, span(t, 27, 29, 31, 34)); }
        // the ash in the channel: a level stream that runs down the line, and the falls where it is torn off
        float from = Z0, to = Z0; for (int b = 0; b < 5; b++) { if (t > breaks(b)) from = Z0 + BAY * (b + clamp((t - breaks(b)) / 4.7f)); if (t > 3 + 2.9f * b + 9) to = Z0 + BAY * (b + clamp((t - 12 - 2.9f * b) / 4)); }
        float run = smooth((t - 14) / 6); if (to - from > 0.3f && run > 0) { int n = 7; for (int i = 0; i <= n; i++) for (int j = 0; j < 2; j++) { float z = mix(from, to, i / (float) n), a = 0.8f * run; m.node(j == 0 ? -0.72f : 0.72f, 9.50f + 0.05f * sin(t * 0.7f + z * 2), z, (2 + 58 * fold(z * 0.35f - t * 0.09f)) / 256f, (150 + 34 * j) / 256f, alpha(0xFFFFF6E8, a)); } m.net(KIT_TITAN, false, 2); }
        for (int b = 0; b < 5; b++) {
            float e = t - breaks(b) - 1, z = Z0 + BAY * (b + clamp(e / 4.7f)); if (e <= 0 || e > 9) continue; float on = clamp(e) * clamp((9 - e) / 3), low = Math.max(0.2f, 9.2f - 0.16f * e * e * 1.3f);
            for (int s = -1; s < 2; s += 2) fall(m, 0.95f * s, z - 1.7f, 0.95f * s, z + 1.5f, low, 9.5f, t + b, on * 0.95f, PALE, blend(ASH, GOLD, 0.35f));
        }
        // small falls out of the running channel while it stands
        for (int i = 0; i < 3; i++) { float z = Z0 + BAY * (i * 1.6f + 0.55f), on = span(t, 19 + 2 * i, 24 + 2 * i, breaks((int) (i * 1.6f)) - 1, breaks((int) (i * 1.6f)) + 2); fall(m, -1.45f, z - 0.35f, -1.45f, z + 0.35f, 9.4f - 5.5f * on, 9.5f, t * 0.9f + i, on * 0.8f, PALE, ASH); fall(m, 1.45f, z - 0.35f, 1.45f, z + 0.35f, 9.4f - 5.5f * on, 9.5f, t * 0.9f + i, on * 0.8f, PALE, ASH); }
        // where a bay comes down: dust that bursts to both sides with warm light under it
        for (int b = 0; b < 6; b++) {
            float hit = b < 5 ? breaks(b) + 4.2f : 71.5f, e = (t - hit) / 17; if (e <= 0 || e >= 1) continue; float z = Z0 + BAY * (Math.min(b, 4) + 0.5f), out = ease(e * 1.6f), on = clamp(e * 12) * clamp((1 - e) * 1.8f);
            glow(m, 0, 1.8f, z, 3.4f, clamp(e * 20) * clamp(1 - e * 3.2f));
            for (int i = 0, n = m.some(8, 4); i < n; i++) { float a = TAU * (i + 0.5f) / n, r = 1.0f + 2.2f * out * (0.7f + 0.5f * rnd(i + b, 61)), h = 0.9f + (i % 2 == 0 ? 2.4f : 0.7f) * out; heap(m, i + 2 * b, t, sin(a) * r, h, z + cos(a) * r * 0.8f, 1.0f + 1.2f * out, on, clamp(1 - e * 1.6f)); }
            fling(m, 20 + b, 0, 5, z, 1.4f, 3.2f, 1.5f, 0.75f, 5, e * 1.1f);
        }
        // the flood: one wave of ash that runs down the line
        float f = clamp((t - 34) / 22), front = Z0 + 23 * f + 1.2f, fade = 1 - smooth((t - 62) / 16);
        if (t > 34 && fade > 0) {
            int n = 9; float back = Math.max(Z0 - 0.5f, front - 13), sink = 0.3f + 0.7f * fade;
            for (int i = 0; i <= n; i++) for (int j = 0; j <= 4; j++) { float q = i / (float) n, z = mix(back, front, q), s = (j - 2) / 2f, crest = (0.55f + 1.75f * (float) Math.pow(q, 4)) * clamp((1 - q) * 14 + 0.05f) * clamp(q * 6) * sink, w = 1.9f + 0.35f * sin(z * 1.7f - t * 0.5f), y = crest * (1 - s * s) * (0.85f + 0.25f * sin(z * 2.1f - t * 0.6f + j)); m.node(s * w, Math.max(0.03f, y), z - 0.5f * s * s, (2 + 60 * fold(z * 0.22f - t * 0.10f)) / 256f, (146 + 44 * (j / 4f)) / 256f, alpha(j == 2 ? 0xFFF4E8D8 : 0xFFD0C2B2, clamp(fade * 2))); }
            m.net(KIT_TITAN, false, 5);
            float up = 1 - smooth((t - 57) / 8); for (int i = 0; i < 6; i++) { float s = (i - 2.5f) / 2.5f; heap(m, i, t, s * 1.7f, 1.2f + 0.8f * (1 - s * s), front - 0.6f * s * s, 1.05f + 0.35f * rnd(i, 63), up * clamp((t - 34) / 2), 0.9f); }
        }
    }

    // ------------------------------------------------------------------ The Buried Head Speaks
    private static final Props.Model[] WORD = {TitanModels.LETTER0, TitanModels.LETTER1, TitanModels.LETTER2, TitanModels.LETTER3};
    /** The hill behind them trembles, sand runs off it, and it is a forehead: a head as big as a house lifts itself out, blinks, opens pale gold eyes, breathes in so that all the ash flies to its mouth, and says one word. The word goes out as a rolling wall of ash and warm light with the letters standing in it. Then the chin drops, it nods, satisfied, and sinks back up to its nose, and under. */
    private static void head(MagicMesh m, float t) {
        if (t <= 0 || t >= 84) return;
        float u = clamp((t - 5) / 16), up = u * u * (3 - 2 * u), shake = span(t, 0.5f, 3, 14, 20) * 0.09f, hz = -4.7f;
        float nod = 0.16f * span(t, 50, 54, 55, 59) + 0.13f * span(t, 58, 61, 62, 65), breathe = span(t, 25, 33, 35.5f, 37.5f), say = clamp((t - 36.5f) / 1.6f) * (1 - smooth((t - 45) / 5)), down = 4.2f * smooth((t - 62) / 9) + 6.6f * smooth((t - 73) / 9);
        float y = 1.25f - 8.35f * (1 - up) - down + 0.05f * sin(t * 0.22f) * up + 0.25f * breathe, tip = 0.16f * breathe - 0.10f * say - nod + 0.05f * (1 - up);
        float side = shake * sin(t * 2.7f);
        // the hill: heaps that lie round the neck, and sand that runs off
        float hill = Math.min(clamp(t / 4), 1 - smooth((t - 76) / 7.5f));
        for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = TAU * (i + 0.5f) / n, r = 3.4f + 0.7f * up * rnd(i, 7), front = Math.max(0, cos(a)) * up; heap(m, i, t, sin(a) * r + side, 0.75f - 0.45f * front, hz - 0.6f + cos(a) * r * 0.85f, 1.35f + 0.35f * rnd(i, 8) - 0.55f * front, hill * 0.96f, 0.25f + 0.5f * say); }
        turn(0, tip, side * 0.3f); float bx = side, by = y, bz = hz;
        put(m, TitanModels.HEAD, bx, by, bz, 1);
        float open = 0.10f + 0.16f * breathe + 0.40f * say, lids = clamp((t - 19) / 4) * (1 - span(t, 26.5f, 27.5f, 28, 29.5f)) * (1 - 0.8f * smooth((t - 60) / 6)); lids = Math.max(0, lids - 0.35f * nod * 5 * (1 - say)); if (t > 36 && t < 47) lids = 1.25f;
        on(bx, by, bz, 0, 2.0f, -0.5f); float jx = ax, jy = ay, jz = az;
        for (int s = -1; s < 2; s += 2) {
            on(bx, by, bz, s * 1.0f, 4.38f, 1.98f); float ex = ax, ey = ay, ez = az; if (ey > 0.3f) { turn(s * 0.10f, tip, side * 0.3f); put(m, TitanModels.HEAD_EYE, ex, ey, ez, 1); turn(s * 0.10f, tip - 1.0f + 1.25f * lids, side * 0.3f); put(m, TitanModels.HEAD_LID, ex, ey + 0.05f, ez, 1); if (lids > 0.3f) glow(m, ex, ey, ez + 0.45f, 0.75f + 0.9f * say, 0.55f * lids + 0.4f * say); }
            turn(0, tip, side * 0.3f);
        }
        if (open > 0.12f) { on(bx, by, bz, 0, 1.75f, 2.35f); if (ay > 0.3f) glow(m, ax, ay - open, az + 0.2f, 0.7f + 3.4f * say, Math.max(0.55f * breathe, say)); }
        turn(0, tip - open, side * 0.3f); put(m, TitanModels.HEAD_JAW, jx, jy, jz, 1);
        // sand that runs off brow, hair and cheeks as it rises, and dust off the chin when it nods
        for (int i = 0; i < 7; i++) if (i != 2 && i != 4) { float a = (i - 3) * 0.52f, x = sin(a) * 2.95f, z = hz + cos(a) * 2.75f - 0.3f, top = y + 6.6f - 0.5f * Math.abs(i - 3), on = span(t, 6 + i % 3, 10, 21 + i % 4, 29 + i % 3); if (top > 0.6f) fall(m, x - cos(a) * 0.55f + side, z + sin(a) * 0.55f, x + cos(a) * 0.55f + side, z - sin(a) * 0.55f, Math.max(0.05f, top - 5.2f), top, t * 0.7f + i, on * 0.9f, PALE, ASH); }
        // it breathes in: ash from all round runs to the mouth in broad streams
        float in = span(t, 24, 28, 34, 38);
        if (in > 0) for (int i = 0; i < 7; i++) {
            float a = PI * (i - 3) / 3.6f, wx = sin(a) * 7.5f, wz = 2.5f + cos(a) * 5.0f, e = clamp((t - 23.5f - 0.5f * (i % 3)) / 9), tail = clamp((t - 31) / 6);
            for (int j = 0; j < 6; j++) { float g = frac(t * 0.075f + j / 6f + rnd(i, 80)), q = mix(tail, e, g), h = 0.5f + 2.4f * sin(q * PI) * (0.5f + 0.4f * rnd(i, 81)) + 2.9f * q * q, k = q * q * (3 - 2 * q); heap(m, i + j, t * 3, mix(wx, 0.12f * (i - 3), k), h, mix(wz, hz + 2.7f, q), 0.85f * (1 - 0.72f * q), in * clamp(g * 5) * clamp((1 - g) * 5) * 0.95f, 0.5f * q); }
        }
        // the word
        float e = clamp((t - 36.2f) / 16);
        if (e > 0 && e < 1) {
            float q = ease(e), r = 1.6f + 8.6f * q, on = clamp((1 - e) * 2.4f), high = 3.6f * clamp(e * 7) * (1 - 0.35f * e); int n = m.some(30, 18);
            for (int j = 0; j < 5; j++) for (int i = 0; i <= n; i++) { float a = TAU * i / n, w = 1 + 0.10f * sin(i * 2.4f + 1), o = j == 0 ? 0 : j == 1 ? 0.55f : j == 2 ? 0.70f : j == 3 ? 0.25f : -0.65f, h = j == 0 ? 0.03f : j == 1 ? 0.40f : j == 2 ? 0.78f : j == 3 ? 1 : 0.80f; m.node(sin(a) * (r + o), 0.78f * high * h * w, cos(a) * (r + o), (2 + 60 * fold(i * 4f / n * 2)) / 256f, (146 + 44 * fold(j / 4f + t * 0.04f)) / 256f, alpha(j < 2 ? blend(0xFFFFE0A8, WHITE, e) : WHITE, on)); }
            m.net(KIT_TITAN, false, n + 1);
            for (int i = 0, k = m.some(20, 12); i < k; i++) { float a = TAU * (i + 0.5f) / k; float b = a + PI / k, v = clamp(e * 9); heap(m, i, t, sin(a) * (r + 0.2f), high * 0.80f + 0.3f * rnd(i, 83), cos(a) * (r + 0.2f), (1.0f + 0.5f * rnd(i, 82)) * (0.6f + 0.4f * v), on, 0.7f * (1 - 0.6f * e)); heap(m, i + 1, t, sin(b) * (r + 0.7f), high * 0.30f, cos(b) * (r + 0.7f), (1.15f + 0.4f * rnd(i, 84)) * (0.6f + 0.4f * v), on, 1 - 0.4f * e); }
            for (int i = 0; i < 8; i++) { float a = TAU * (i + 0.5f) / 8, x = sin(a) * (r + 0.95f), z = cos(a) * (r + 0.95f), k = clamp((t - 36.6f) / 1.6f) * clamp((1 - e) * 5); turn(a, -0.12f + 0.3f * e, 0.12f * sin(t * 0.5f + i)); put(m, WORD[i % 4], x, high * 0.42f, z, (1.25f + 0.35f * q) * k, 0.25f, WARM, clamp((e - 0.6f) * 2.4f)); }
        }
        if (t > 36.8f && t < 46) { float q = (t - 36.8f) / 9; for (int i = 0; i < 5; i++) { float a = (i - 2) * 0.5f, r = 1.0f + 3.5f * ease(q); heap(m, i, t, sin(a) * r, y + 1.9f + 0.4f * (i % 2), hz + 2.8f + cos(a) * r * 0.6f, 0.8f + 1.0f * q, (1 - q) * 0.8f, 1); } }
        // it shuts the hill over itself
        float end = span(t, 62, 70, 76, 83.5f); if (end > 0) for (int i = 0, n = m.some(8, 5); i < n; i++) { float a = TAU * i / n + 0.3f, r = 2.4f; heap(m, i, t, sin(a) * r, 0.9f, hz + cos(a) * r, 1.5f, end * 0.9f, 0.2f); }
    }

    // ------------------------------------------------------------------ The Hand Says No
    private static final float[] FX = {-1.40f, -0.47f, 0.45f, 1.36f}, FY = {5.10f, 5.42f, 5.46f, 5.24f}, FS = {1, 0.97f, 1.03f, 0.96f};
    /** Light creeps along the cracks of the lifted palm. A stone hand as tall as a house stands up out of the ash before them, stretches its fingers, closes them, palm to the foes; the cracks fill with gold; it leans back a little and pushes, one step: the air before it bulges with dust in the shape of that same hand. Then one finger crumbles, and the rest. */
    private static void hand(MagicMesh m, float t) {
        if (t <= 0 || t >= 46) return;
        glow(m, -0.55f, 1.75f, 0.75f, 0.55f, span(t, 0.5f, 3, 9, 14));
        float u = clamp((t - 2) / 7), rise = -8.6f * (1 - u) * (1 - u) * (1 - 1.4f * u * 0.35f), back = span(t, 8, 11.5f, 11.8f, 13.6f), push = clamp((t - 11.8f) / 2.2f); push = push * push * (3 - 2 * push);
        float yaw = 0.66f, z = 3.0f - 1.1f * back + 1.9f * push, x = -0.35f + 0.35f * push, y = rise + 0.25f * back, tip = 0.16f * back - 0.15f * push * (1 - smooth((t - 17) / 8)), end = smooth((t - 31) / 11);
        float shake = t > 13.8f && t < 20 ? 0.10f * sin(t * 4) * (20 - t) / 6 : 0; x += shake;
        if (u > 0 && end < 1) {
            turn(yaw, tip, 0); put(m, TitanModels.HAND_PALM, x, y, z, 1, 0, 0, end);
            float lit = 1.2f + 5.6f * smooth((t - 6) / 6); if (end < 0.2f) Props.thing(m, KIT_TITAN, TitanModels.HAND_CRACK, x, y, z, ux, uy, uz, sx, sy, sz, 1, -y, lit, 1, 0.45f * push, WARM, end);
            float fan = span(t, 4, 7, 8.5f, 11);
            for (int i = 0; i < 4; i++) {
                float gone = smooth((t - (i == 1 ? 22 : 27 + 1.6f * i)) / 7); if (gone >= 1) continue; turn(yaw, tip, 0); on(x, y, z, FX[i], FY[i], 0); float px = ax, py = ay, pz = az;
                turn(yaw, tip - 0.10f - 0.20f * fan + 0.12f * push, (i - 1.4f) * -0.13f * fan); put(m, i == 0 ? TitanModels.HAND_FINGER1 : TitanModels.HAND_FINGER0, px, py, pz, FS[i], 0.12f * push, WARM, gone);
                if (gone > 0.02f) for (int k = 0; k < 2; k++) heap(m, i + k, t, px + 0.2f * k, py + 2.6f * (1 - gone) - 0.8f * k, pz + 0.1f, 0.55f + 0.5f * gone, clamp((1 - gone) * 3), 0.2f);
                if (gone > 0.02f) fall(m, px - 0.45f, pz, px + 0.45f, pz + 0.2f, Math.max(0, py - 3.5f * gone), py + 2.4f * (1 - gone), t + i, clamp((1 - gone) * 3) * 0.9f, PALE, ASH);
            }
            float gone = smooth((t - 29) / 8); turn(yaw, tip, 0); on(x, y, z, 1.72f, 3.62f, 0.2f); float px = ax, py = ay, pz = az; turn(yaw, tip, -0.62f - 0.35f * fan + 0.22f * push); put(m, TitanModels.HAND_THUMB, px, py, pz, 1, 0, 0, gone);
            if (end > 0.02f) for (int i = 0; i < 3; i++) { float a = (i - 1) * 1.2f; fall(m, x + a - 0.7f, z + 0.6f * i - 0.3f, x + a + 0.7f, z + 0.3f, 0.05f, 5.6f * (1 - end) + 0.6f, t + i, clamp((1 - end) * 4) * 0.8f, PALE, ASH); }
        }
        // ash it stands in
        float foot = Math.max(span(t, 1, 5, 12, 20), 0.95f * span(t, 28, 34, 38, 45.5f)); if (foot > 0) for (int i = 0; i < 6; i++) { float a = TAU * i / 6; heap(m, i, t, x + sin(a) * 1.9f, 0.55f, z + cos(a) * 1.5f, 1.05f + 0.4f * rnd(i, 91), foot * 0.95f, 0.5f * (1 - end)); }
        // the push: a hand of dust that flies on, growing
        float e = clamp((t - 12.7f) / 12); if (e > 0 && e < 1) {
            float q = ease(e), d = 1.5f + 5.6f * q, big = 0.80f + 0.70f * q, lag = 0.4f + 1.5f * q, on = clamp(e * 14) * clamp((1 - e) * 1.9f), bx = x * (1 - q) + 0.22f * d, bz = z + d, w = 1 - 0.7f * e;
            glow(m, bx * 0.6f, 3.4f, z + 0.9f + d * 0.3f, 3.6f, clamp(e * 14) * clamp(1 - e * 3));
            for (int i = 0; i < 5; i++) { float a = TAU * i / 5; heap(m, i, t, bx + 1.25f * big * cos(a), 3.0f + 1.2f * big * sin(a), bz + 0.9f * lag - 0.35f * lag * Math.abs(sin(a)), 1.02f * big, on, w); }
            for (int i = 0; i < 4; i++) for (int k = 0; k < 2; k++) { float s = (i - 1.5f) * (0.95f + 0.12f * k); heap(m, i + k, t, bx - s * big, 3.0f + (2.1f + 0.95f * k - 0.18f * Math.abs(i - 1.6f)) * big, bz - lag * (0.35f + 0.85f * k), (0.62f - 0.10f * k) * big, on, w); }
            for (int k = 0; k < 2; k++) heap(m, k + 3, t, bx + (1.9f + 0.55f * k) * big, 3.0f + (0.35f + 0.75f * k) * big, bz - 0.5f * lag * k, 0.60f * big, on, w);
            for (int i = 0, n = m.some(8, 5); i < n; i++) { float s = (i + 0.5f) / n * 2 - 1; heap(m, i, t, bx + s * (2.2f + 2.9f * q), 0.45f, bz - 1.6f * s * s - 0.6f - 1.8f * q * rnd(i, 92), (0.60f + 0.45f * rnd(i, 93)) * big, on * 0.95f, w); }
            fling(m, 31, bx, 0.6f, bz - 0.8f, 1.6f, 2.8f, 1.5f, 0.7f, 7, e * 1.05f);
        }
    }

    // ------------------------------------------------------------------ Ram for the Gate
    /** The engine as a whole at a place; {@code swing} = where the trunk hangs, before or behind. */
    private static void engine(MagicMesh m, float t, float x, float y, float z, float yaw, float roll, float bump, float swing, float way, int wheels, float gone) {
        turn(yaw, bump, roll); on(x, y, z, 0, 0, 0); put(m, TitanModels.RAM_SHED, x, y, z, 1, 0, 0, gone); float a = swing / 1.65f, dy = 0.45f * (1 - cos(a));
        on(x, y, z, 0, 1.42f + dy, 0.6f + swing); put(m, TitanModels.RAM_LOG, ax, ay, az, 1, 0, 0, gone);
        for (int i = 0; i < 4; i++) { float s = i % 2 * 2 - 1, q = i < 2 ? -2.2f : 2.2f; turn(yaw, bump, roll); on(x, y, z, s * 0.42f, 3.05f, q); float px = ax, py = ay, pz = az; on(x, y, z, s * 0.42f, 1.75f + dy, q + swing); float qx = ax - px, qy = ay - py, qz = az - pz, l = (float) Math.sqrt(qx * qx + qy * qy + qz * qz); Props.thing(m, KIT_TITAN, TitanModels.CHAIN, px, py, pz, qx / l, qy / l, qz / l, sx, sy, sz, l, 0, 1, 1, 0, 0, gone); }
        for (int i = 0; i < 4; i++) if ((wheels >> i & 1) != 0) { float s = i % 2 * 2 - 1, q = i < 2 ? -2.2f : 2.2f; turn(yaw, bump, roll); on(x, y, z, s * 1.74f, 0.86f, q); float px = ax, py = ay, pz = az; turn(yaw, -way / 0.86f, roll); put(m, TitanModels.RAM_WHEEL, px, py, pz, 1, 0, 0, gone); }
        turn(yaw, bump, roll);
    }
    /** Where the engine is along the line. */
    private static float rolls(float t) { if (t < 12) return -8.5f + 7.0f * smooth(t / 12); if (t < 16.5f) return -1.5f - 0.7f * smooth((t - 12) / 4.5f); float u = clamp((t - 16.5f) / 19); return -2.2f + 15.6f * (1 - (1 - u) * (1 - u)) * smooth(u * 5); }
    private static final float[] KNOCK = {20, 25.5f, 31};
    /** Wheels squeal in the ash: an old engine rolls up beside them, hides and bronze plates on its long roof, a trunk with a bronze fist on chains. The trunk is drawn back, swings, the whole engine lunges, and the fist knocks three times down the line, deep, ash jumping from the roof. Then a wheel comes off, and it thinks better of it. */
    private static void ram(MagicMesh m, float t) {
        if (t <= 0 || t >= 54) return;
        float z = rolls(t), x = -2.75f + 2.75f * smooth((t - 14) / 9), yaw = 0.16f * span(t, 14, 17, 19, 23), in = clamp(t / 3), swing = -1.55f * smooth((t - 9) / 7) * (t < 17 ? 1 : 0), hit = 0, bump = 0;
        if (t >= 17) swing = -1.55f + 3.0f * snap((t - 17) / 3);
        for (int i = 0; i < 3; i++) { float d = t - KNOCK[i]; if (d >= 0) { float next = i < 2 ? KNOCK[i + 1] : 99; swing = 1.45f * cos(d * 1.14f) * (i < 2 ? 1 : (float) Math.exp(-d * 0.12f)); if (d < 7) hit = (float) Math.exp(-d * 0.55f); } }
        bump = 0.05f * hit + 0.012f * sin(t * 2.3f) * clamp((36 - t) / 6);
        float off = clamp((t - 34) / 12), tipped = off <= 0 ? 0 : -0.30f * smooth(off * 2.6f) - 0.62f * smooth(off * 1.6f - 0.6f), end = smooth((t - 43) / 9.5f);
        if (end < 1) {
            float s = 0.35f + 0.65f * smooth(in); if (in < 1) { for (int i = 0; i < 6; i++) heap(m, i, t, x + 1.5f * sin(i * 1.05f), 0.9f + 0.5f * (i % 2), z + 3f * cos(i * 1.05f), 1.3f, clamp(t * 1.2f), 0.4f); }
            engine(m, t, x, 0.05f * hit + 0.55f * sin(-tipped) - 1.1f * end - 2.2f * (1 - smooth(in)), z, yaw, tipped, bump, swing, z, t < 34 ? 15 : 7, end);
            // ash that lies on the roof and jumps
            for (int i = 0; i < 5; i++) { float j = hit * (0.6f + 0.9f * rnd(i, 95)); if (end < 0.1f && tipped > -0.25f) heap(m, i, t, x + 0.5f * (i % 2 * 2 - 1), 4.0f + 1.3f * j, z - 2.4f + 1.2f * i, 0.55f + 0.5f * j, 0.92f * clamp((t - 3) / 4), 0.15f); }
        }
        // the wheel that has had enough
        float w = clamp((t - 34) / 15); if (w > 0 && w < 1) { float d = 5.5f * ease(w), fall = smooth((w - 0.62f) / 0.25f); turn(0.55f, 0, 0); float px = 1.74f + 0.52f * d, pz = z + 2.2f + 0.85f * d; lean(0.55f, 0.85f, -0.52f, 1.45f * fall); float k = 1 - smooth((w - 0.85f) / 0.15f); put(m, TitanModels.RAM_WHEEL, px, 0.86f * (1 - fall) + 0.2f * fall, pz, k); }
        // dust at the wheels
        float go = clamp(Math.abs(rolls(t + 0.5f) - rolls(t - 0.5f)) * 1.6f) * (1 - smooth((t - 33) / 4)); if (go > 0.05f) for (int i = 0; i < 6; i++) { float a = frac(t * 0.13f + i / 6f); heap(m, i, t, x + 1.8f * (i % 2 * 2 - 1), 0.35f + 0.6f * a, z - 2.0f - 2.6f * a + (i % 3) * 1.6f, 0.45f + 0.75f * a, go * clamp(a * 6) * (1 - a), 0.6f); }
        // three knocks
        for (int i = 0; i < 3; i++) {
            float e = (t - KNOCK[i] + 1.1f) / 12; if (e <= 0 || e >= 1) continue; float q = ease(e), hz = rolls(KNOCK[i]) + 6.6f, hx = -2.75f + 2.75f * smooth((KNOCK[i] - 14) / 9); hx *= 0.5f; float on = clamp(e * 14) * clamp((1 - e) * 1.8f);
            glow(m, hx, 1.9f, hz, 2.6f, clamp(e * 16) * clamp(1 - e * 3));
            for (int k = 0, n = m.some(11, 7); k < n; k++) { float a = TAU * k / n, r = 0.9f + 2.5f * q * (0.75f + 0.4f * rnd(k, 96)); float go2 = rnd(k, 97); heap(m, k, t, hx + cos(a) * r * 1.35f, Math.max(0.45f, 1.7f + sin(a) * r * 0.8f), hz + 0.4f + (0.8f + 3.4f * go2) * q, (0.80f + 0.75f * q) * (0.65f + 0.5f * go2), on, 1 - e); }
            fling(m, 40 + i, hx, 1.6f, hz, 0.6f, 3.0f, 1.8f, 0.62f, 6, e);
        }
        if (off > 0) { float d = clamp((t - 38) / 15); if (d > 0 && d < 1) for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = TAU * i / n; heap(m, i, t, x + sin(a) * (1.6f + 1.2f * d), 0.7f + 0.6f * d, z + cos(a) * (3.2f + 0.8f * d), 1.0f + 0.7f * d, clamp(d * 6) * clamp((1 - d) * 2.2f), 0.3f * (1 - d)); } }
    }

    // ------------------------------------------------------------------ One Foot of the Colossus
    /** The outline of a sole on the ground, filled: {@code k} 0..1 its size. */
    private static final float[] SOLE = {0, 4.5f, 1.35f, 4.3f, 1.95f, 3.4f, 1.9f, 2.2f, 1.45f, 0.6f, 1.35f, -0.8f, 1.4f, -2.2f, 0.9f, -3.0f, 0, -3.2f, -0.9f, -3.0f, -1.4f, -2.2f, -1.35f, -0.8f, -1.5f, 0.6f, -1.95f, 2.2f, -1.9f, 3.4f, -1.35f, 4.3f, 0, 4.5f};
    private static void sole(MagicMesh m, float z, float yaw, float k, float y, int in, int rim) {
        if (k <= 0.02f) return; float c = cos(yaw), s = sin(yaw);
        for (int j = 0; j < 3; j++) for (int i = 0; i < 17; i++) { float r = j == 0 ? 0.001f : j == 1 ? 0.86f : 1.06f, a = SOLE[i * 2] * r * k, b = (SOLE[i * 2 + 1] - 0.6f) * r * k; m.node(a * c + b * s, y, z + b * c - a * s, 0.5f, 0.5f, j == 2 ? rim : in); }
        m.net(SOFT, false, 17);
    }
    /** A shadow in the shape of a sole falls on the spot and grows. Out of the haze above comes a stone foot in a laced bronze sandal, broken off below the knee, a nest on its ankle; it stops, moves its toes, and treads down. A bank of ash rolls out, plates of the ground stand up at its edge; it turns on the heel once, as one does, lifts, and is gone. The print smokes. */
    private static void foot(MagicMesh m, float t) {
        if (t <= 0 || t >= 52) return; final float cz = 8; m.hold(cz); final float zz = cz - 0.7f;
        float y = t < 9 ? 15 - 10.6f * smooth(t / 9.5f) : 0; if (t >= 9) y = 15 - 10.6f * smooth(9 / 9.5f) + 0.9f * smooth((t - 12) / 4.5f); float drop = clamp((t - 16.6f) / 3.4f); y *= 1 - drop * drop * drop; if (t >= 20) y = 0; y += t > 20 && t < 25 ? 0.22f * sin((t - 20) / 5 * PI) : 0;
        float up = clamp((t - 34) / 9); y += 15 * up * up; float yaw = -0.18f + 0.62f * smooth((t - 25) / 5) - 0.75f * smooth((t - 30.5f) / 3.5f), tip = 0.10f * (1 - drop) * clamp(t / 6) - 0.05f * (t > 20 ? 0 : 1) + 0.28f * smooth((t - 33.5f) / 3) * (1 - up);
        // the shadow, then the print
        float print = smooth((t - 33) / 3) * (1 - smooth((t - 45) / 6)); sole(m, cz, yaw, smooth(t / 12) * (0.72f + 0.28f * drop), 0.05f, alpha(0xFF2E2622, 0.72f * clamp(t / 4) * (1 - smooth((t - 34) / 4))), 0x002E2622);
        sole(m, cz, yaw * 0.6f, 1, 0.07f, alpha(0xFF4A3A30, 0.85f * print), alpha(AMBER, 0.5f * print));
        if (up < 1) {
            float in = clamp(t / 5); turn(yaw, tip, 0); float cx = 0, gone = up > 0.75f ? (up - 0.75f) * 4 : 0; put(m, TitanModels.FOOT, cx, y, zz, 1.05f, 0.75f * (1 - in), 0xFFC8D4E8, gone); put(m, TitanModels.FOOT_SANDAL, cx, y, zz, 1.05f, 0.75f * (1 - in), 0xFFC8D4E8, gone);
            on(cx, y, zz, 0, 0.47f, 2.83f); float px = ax, py = ay, pz = az, toes = 0.42f * sin((t - 9.5f) * 1.25f) * span(t, 9, 10.5f, 14.5f, 16.5f) + 0.28f * smooth((t - 15.5f) / 2) * (1 - drop) - 0.0f; turn(yaw, tip + toes, 0); put(m, TitanModels.FOOT_TOES, px, py, pz, 1.05f, 0.75f * (1 - in), 0xFFC8D4E8, gone);
            // the haze it comes out of, and ash that runs off it
            float haze = span(t, 0.3f, 3, 8, 14) + 0.9f * span(t, 36, 39, 40, 44); if (haze > 0) for (int i = 0; i < 6; i++) { float a = TAU * i / 6 + t * 0.03f; heap(m, i, t, sin(a) * 1.9f, y + 8.4f + 0.5f * (i % 2), zz - 1.4f + cos(a) * 2.0f, 1.45f, haze * 0.9f, 0.1f); }
            for (int i = 0; i < 4; i++) { float on = span(t, 6 + i, 10, 16, 18) + 0.9f * span(t, 34, 36, 38, 42), a = (i - 1.5f) * 0.9f; if (on > 0 && y > 0.4f) fall(m, 1.2f * sin(a * 2), zz + a * 1.6f - 0.5f, 1.2f * sin(a * 2), zz + a * 1.6f + 0.5f, Math.max(0.05f, y - 3.2f), y + 0.4f, t * 0.8f + i, on * 0.85f, PALE, ASH); }
        }
        // the blow
        float e = clamp((t - 18.8f) / 17.5f); if (e > 0 && e < 1) {
            glow(m, 0, 0.9f, cz, 5.2f, clamp(e * 18) * clamp(1 - e * 3.4f));
            float q = ease(e), on = clamp(e * 16) * clamp((1 - e) * 1.9f);
            for (int r = 0; r < 2; r++) for (int i = 0, n = m.some(18 - 4 * r, 10); i < n; i++) { float a = TAU * (i + 0.5f * r) / n, d = (r == 0 ? 2.6f : 2.0f) + (r == 0 ? 3.3f : 2.0f) * q; heap(m, i + r, t, sin(a) * d * 0.95f, 0.8f + (r == 0 ? 0.35f : 1.5f * sin(Math.min(1, e * 1.8f) * PI * 0.6f)), cz + cos(a) * d * 1.1f, (1.15f + 0.45f * rnd(i, 97)) * (0.7f + 0.4f * q), on, 1 - 0.8f * e); }
            fling(m, 50, 0, 0.8f, cz, 2.4f, 3.4f, 2.0f, 0.8f, 9, e);
        }
        float g = clamp((t - 19.6f) / 3), sink = smooth((t - 38) / 10); if (g > 0 && sink < 1) for (int i = 0; i < 9; i++) { float a = TAU * (i + 0.3f * rnd(i, 98)) / 9, dx = sin(a), dz = cos(a), k = 1 - (1 - g) * (1 - g), r = 3.5f + 0.4f * rnd(i, 99) + 0.9f * Math.abs(dz); lean(a, dx, dz, 0.15f - 0.95f * k); put(m, TitanModels.GROUND, dx * r, -0.35f + 0.55f * k * (0.7f + 0.6f * rnd(i, 94)) - 1.6f * sink, cz + dz * r * 1.15f, 1.25f); }
        // the print smokes
        if (print > 0) for (int i = 0; i < 6; i++) { float a = frac(t * 0.045f + i / 6f), s = i % 2 * 2 - 1; heap(m, i, t, 0.8f * s, 0.4f + 3.4f * a, cz - 2.6f + 1.1f * i, 0.5f + 0.75f * a, print * clamp(a * 5) * (1 - a), 0.9f * (1 - a)); }
        m.hold(-1);
    }

    // ------------------------------------------------------------------ Hourglass of Ash
    private static final float[] BY = {0, 0.12f, 0.55f, 1.05f, 1.65f, 2.25f, 2.55f}, BR = {0.15f, 0.17f, 0.67f, 1.23f, 1.50f, 1.40f, 1.02f};
    /** How wide the glass is so far from its waist. */
    private static float bulb(float y) { y = Math.abs(y); for (int i = 1; i < 7; i++) if (y <= BY[i]) return mix(BR[i - 1], BR[i], (y - BY[i - 1]) / (BY[i] - BY[i - 1])); return 0; }
    /** Ash trickles out of the empty air. Where it falls a bronze hourglass stands up, as high as a house; it lifts, turns over with a groan and sets itself down. The ash runs in one thin shining thread, and as long as it runs everything round it hangs: grey falls, dust, broken stones, almost still in the air. The last grain; it all drops; the glass goes blind, it tips, and is dust. */
    private static void hourglass(MagicMesh m, float t) {
        if (t <= 0 || t >= 66) return; final float cz = 8; m.hold(cz);
        // the trickle, and the ash it makes
        float on = span(t, 0.3f, 2, 8, 12); if (on > 0) { float low = Math.max(0.1f, 8.6f - 1.1f * t * t); for (int i = 0; i < 2; i++) fall(m, -0.75f * (1 - i), cz - 0.75f * i, 0.75f * (1 - i), cz + 0.75f * i, low, 8.8f, t * 1.4f + i, on, PALE, ASH); heap(m, 0, t, 0, 8.7f, cz, 0.7f, on, 0.8f); }
        float pile = span(t, 2, 7, 13, 20); if (pile > 0) for (int i = 0; i < 7; i++) { float a = TAU * i / 7; heap(m, i, t, sin(a) * 2.0f, 0.5f, cz + cos(a) * 2.0f, 1.1f + 0.3f * rnd(i, 3), pile * 0.95f, 0.4f); }
        float u = clamp((t - 3) / 8), flip = clamp((t - 11.5f) / 7); flip = flip * flip * (3 - 2 * flip); float y = 3.34f - 7.2f * (1 - u) * (1 - u) + 1.15f * span(t, 10, 13, 17.2f, 20) , jolt = t > 20 && t < 25 ? 0.14f * sin((t - 20) / 5 * PI) : 0, tip = 1.5f * (float) Math.pow(clamp((t - 52) / 7.5f), 2.6), end = smooth((t - 57) / 5), dx = 0.42f, dz = 0.9075f;
        y += jolt - 1.7f * smooth((t - 53) / 7); float a = PI * flip + 0.05f * sin((t - 18.5f) * 1.5f) * span(t, 18, 19, 19.5f, 24) + tip, bx = -0.42f * 1.6f * sin(tip), bz = cz - 0.9f * 1.6f * sin(tip) + 1.4f * tip;
        float left = 1 - clamp((t - 20.5f) / 29), lv = 0.12f + 2.35f * (float) Math.pow(left, 0.62), filled = 1 - (float) Math.pow(left, 1.6), blind = smooth((t - 49.5f) / 5);
        if (u > 0 && end < 1) {
            lean(0.3f, dx, dz, a); float cut = uy > 0.8f ? -y : -99; Props.thing(m, KIT_TITAN, TitanModels.GLASS_FRAME, bx, y, bz, ux, uy, uz, sx, sy, sz, 1, cut, 99, 1, 0, 0, end);
            // the ash that is still to run: under the waist of the model, which after the turn is above
            if (left > 0.02f) { float from = t < 20.5f ? cut : -lv; Props.thing(m, KIT_TITAN, TitanModels.GLASS_ASH, bx, y, bz, ux, uy, uz, sx, sy, sz, 1, from, 99, 1, 0, 0, 0); if (t >= 20.5f && lv < 2.45f) { turn(0, 0, 0); float dip = 0; put(m, TitanModels.GLASS_LID, bx, y + lv - 0.01f - dip, bz, bulb(lv) * 0.93f); } }
            if (filled > 0.01f) { turn(0.4f, 0, 0); float q = 0.25f + 0.85f * filled; if (tip < 0.3f) put(m, TitanModels.GLASS_HEAP, bx, y - 2.56f, bz, q, 0, 0, end); }
            float flow = span(t, 20, 21, 48.5f, 50); if (flow > 0) { float top = y - 0.05f, low = y - 2.5f + 1.3f * filled; for (int p = 0; p < 2; p++) { for (int i = 0; i <= 5; i++) m.point(bx, mix(top, low, i / 5f), bz, p == 0 ? 0.15f : 0.07f, alpha(p == 0 ? AMBER : WARM, flow * (p == 0 ? 0.9f : 1))); m.ribbon(RIBBON, p == 1, 2, -t * 0.12f); } glow(m, bx, low, bz, 0.55f, flow * 0.9f); glow(m, bx, y + 0.1f, bz, 0.40f, flow * 0.7f); }
            // the glass
            float g = clamp((t - 5) / 5) * (1 - end); lean(0.3f, dx, dz, a);
            for (int i = -6; i <= 6; i++) {
                int k = Math.abs(i); float h = i < 0 ? -BY[k] : BY[k], r = BR[k]; if (uy > 0.8f && y + h < 0.02f) h = 0.02f - y;
                for (int q = 0; q <= 12; q++) {
                    float c = cos(TAU * q / 12), v = sin(TAU * q / 12), nx = sx * c + fx * v, ny = sy * c + fy * v, nz = sz * c + fz * v, px = bx + ux * h + nx * r, py = y + uy * h + ny * r, pz = bz + uz * h + nz * r, ex = m.eye(0) - px, ey = m.eye(1) - py, ez = m.eye(2) - pz, d = (nx * ex + ny * ey + nz * ez) / ((float) Math.sqrt(ex * ex + ey * ey + ez * ez) + 1e-4f), rim = 1 - Math.abs(d), glint = q == 3 || q == 9 ? 0.25f : 0;
                    m.node(px, py, pz, 0.5f, 0.5f, alpha(blend(blend(0xFFD8F4F0, 0xFF5E9C98, rim), 0xFFB8ACA0, blind), g * mix(0.16f + 0.62f * rim * rim + glint, 0.93f, blind)));
                }
            }
            m.net(SOFT, false, 13);
        }
        // it sets itself down
        float e = clamp((t - 19.3f) / 15); if (e > 0 && e < 1) { glow(m, 0, 1.0f, cz, 4.6f, clamp(e * 18) * clamp(1 - e * 3.4f)); float q = ease(e); for (int r = 0; r < 2; r++) for (int i = 0, n = m.some(14 - 3 * r, 8); i < n; i++) { float b = TAU * (i + 0.5f * r) / n, d = 2.1f + (r == 0 ? 3.9f : 1.9f) * q; heap(m, i + r, t, sin(b) * d, 0.7f + (r == 0 ? 0.2f : 1.5f * q), cz + cos(b) * d, 0.95f + 0.6f * q, clamp(e * 16) * clamp((1 - e) * 1.8f), 1 - 0.7f * e); } }
        // time: what was thrown up goes slower and slower, hangs, and drops with the last grain
        float s = clamp((t - 19.5f) / 9), rise = 1 - (1 - s) * (1 - s) * (1 - s), drop = clamp((t - 49.5f) / 5), show = clamp((t - 19.5f) / 2) * clamp((56.5f - t) / 3), slow = 0.6f * Math.min(t, 26) + 0.03f * t;
        if (show > 0) {
            for (int i = 0, n = m.some(11, 6); i < n; i++) { float b = TAU * (i + 0.4f * rnd(i, 21)) / n, d = 4.1f + 1.9f * rnd(i, 22), w = 0.50f + 0.25f * rnd(i, 23), top = (1.8f + 3.6f * rnd(i * 5, 24)) * rise * (1 - drop * drop) + 0.4f, x = sin(b) * d, z = cz + cos(b) * d; fall(m, x - cos(b) * w, z + sin(b) * w, x + cos(b) * w, z - sin(b) * w, Math.max(0.05f, top - 2.9f * rise), top, slow + i, show * 0.95f, PALE, blend(ASH, GOLD, 0.35f)); heap(m, i, slow, x, top + 0.1f, z, 0.6f + 0.15f * rnd(i, 25), show * 0.95f, 0.5f); }
            for (int i = 0; i < 9; i++) { float b = i * 2.4f + 1, d = 3.4f + 2.3f * rnd(i, 26), h = (0.8f + 3.4f * rnd(i, 27)) * rise * (1 - drop * drop) + 0.2f; turn(b + slow * 0.4f, slow * 0.5f * (rnd(i, 28) - 0.4f), i); put(m, STONES[i % 3], sin(b) * d, h, cz + cos(b) * d, (0.5f + 0.35f * rnd(i, 29)) * clamp(s * 6) * clamp((56 - t) / 2)); }
        }
        // dust at the end
        float d = clamp((t - 56.5f) / 9); if (d > 0 && d < 1) for (int i = 0, n = m.some(13, 8); i < n; i++) { float b = TAU * i / n, q = ease(d); heap(m, i, t, 0.6f + sin(b) * (1.2f + 1.7f * q), 0.7f + 1.4f * (i % 3) * (1 - 0.6f * d), cz + 1.4f + cos(b) * (1.4f + 1.9f * q), 1.1f + 0.5f * q, clamp(d * 7) * clamp((1 - d) * 2.2f), 0.2f); }
        m.hold(-1);
    }

    // ------------------------------------------------------------------ Drawbridge Up
    /** A chain from one place to another that hangs through by {@code sag}. */
    private static void chain(MagicMesh m, float x, float y0, float z0, float y1, float z1, float sag, float gone) {
        float l = (float) Math.sqrt((y1 - y0) * (y1 - y0) + (z1 - z0) * (z1 - z0)); int n = Math.max(1, Math.min(5, Math.round(l / 1.1f)));
        for (int i = 0; i < n; i++) { float a = i / (float) n, b = (i + 1) / (float) n, p = mix(y0, y1, a) - 4 * sag * a * (1 - a), q = mix(y0, y1, b) - 4 * sag * b * (1 - b), z = mix(z0, z1, a), dy = q - p, dz = mix(z0, z1, b) - z, k = (float) Math.sqrt(dy * dy + dz * dz) + 1e-4f; if (p < 0 && q < 0) continue; Props.thing(m, KIT_TITAN, TitanModels.CHAIN, x, p, z, 0, dy / k, dz / k, 1, 0, 0, k, 0, 1, 1, 0, 0, gone); }
    }
    /** The shield knocks twice on the ground and somewhere chains rattle. A piece of an old gatehouse grows before them, two squat round towers bound in bronze, an oak bridge flat on the ground towards the foes. The chains go tight, the bridge is hauled up, whoever stood on it slides off and is thrown back, and it slams shut. In the slits of the towers two eyes are lit, look, and blink. Then the chains let go. */
    private static void gate(MagicMesh m, float t) {
        if (t <= 0 || t >= 58) return;
        for (int i = 0; i < 2; i++) { float e = (t - 2.8f - 2.8f * i) / 7; if (e > 0 && e < 1) for (int k = 0; k < 5; k++) { float a = TAU * k / 5; heap(m, k, t, 0.75f + sin(a) * (0.35f + 0.9f * e), 0.25f + 0.2f * e, 0.55f + cos(a) * (0.35f + 0.9f * e), 0.4f + 0.3f * e, (1 - e) * clamp(e * 8), 0.7f); } }
        float u = clamp((t - 3) / 6.5f), rise = -6.6f * (1 - u) * (1 - u) + (u < 1 ? 0.03f * sin(t * 3) : 0), k = clamp((t - 9.8f) / 6.2f), pull = 0.10f * smooth(k * 3) + 0.90f * k * k * k, shut = t >= 16 ? 1 - 0.05f * (float) Math.exp(-(t - 16) * 0.5f) * Math.abs(sin((t - 16) * 1.3f)) : pull, sink = smooth((t - 46) / 11), open = clamp((t - 43) / 5); open *= open; if (t > 43) shut = 1 - open; if (t < 9.8f) { float d = clamp((t - 6) / 2.6f); shut = 1 - d * d; }
        float gz = 2.7f, y = rise - 6.9f * sink, shake = t >= 16 && t < 22 ? 0.07f * sin(t * 5) * (22 - t) / 6 : 0;
        float foot = Math.max(span(t, 2.5f, 5, 9, 14), span(t, 44, 48, 52, 57.8f)); if (foot > 0) for (int i = 0; i < 10; i++) { float s = i % 2 * 2 - 1, a = TAU * i / 10; heap(m, i, t, s * 2.85f + sin(a) * 1.7f, 0.55f, gz + cos(a) * 1.7f, 1.0f + 0.3f * rnd(i, 4), foot * 0.95f, 0.45f); }
        if (u <= 0 || sink >= 1) return;
        turn(0, 0, 0); put(m, TitanModels.GATE_TOWER, 2.85f + shake, y, gz, 1); turn(-1.885f, 0, 0); put(m, TitanModels.GATE_TOWER, -2.85f + shake, y, gz, 1); turn(0, 0, 0); put(m, TitanModels.GATE_WALL, shake, y, gz, 1);
        float a = shut * 1.5708f, c = cos(a), n = sin(a), hy = y + 0.16f, hz = gz + 1.62f; turn(0, a, 0); if (hy > -4.9f) { if (hy < 0 && n > 0.8f) Props.thing(m, KIT_TITAN, TitanModels.GATE_BRIDGE, shake, hy, hz, ux, uy, uz, sx, sy, sz, 1, -99, 99, 1, 0, 0, 0); else if (hy > -0.3f || n > 0.05f) put(m, TitanModels.GATE_BRIDGE, shake, Math.max(hy, 0.10f * (1 - n) + hy * n), hz, 1); }
        { float e = (t - 8.2f) / 8; if (e > 0 && e < 1) for (int i = 0; i < 5; i++) heap(m, i, t, (i - 2) * 0.9f, 0.35f + 0.3f * e, gz + 5.4f + 0.9f * e, 0.45f + 0.5f * e, (1 - e) * clamp(e * 8), 0.6f); }
        float loose = 0.7f * (1 - smooth((t - 8.8f) / 1.5f)) * clamp((t - 6) / 2) + 1.6f * open; for (int i = -1; i < 2; i += 2) chain(m, 1.46f * i + shake, y + 4.45f, gz + 0.6f, hy + 4.35f * n + 0.35f * c, hz + 4.35f * c - 0.35f * n, loose, 0);
        // two eyes in the slit, on each side
        float eyes = clamp((t - 18.5f) / 2) * (1 - smooth((t - 43) / 3)), wink = 1 - span(t, 27, 27.8f, 28.2f, 29) - span(t, 36, 36.8f, 37.2f, 38), look = 0.10f * sin((t - 20) * 0.22f);
        if (eyes > 0) for (int s = -1; s < 2; s += 2) for (int i = -1; i < 2; i += 2) { float ex = 0.81f * s, ez = 0.587f, v = 0.19f * i + look; float px = 2.85f * s + ex * 1.33f - ez * s * v + shake, pz = gz + ez * 1.33f + 0.81f * v; m.sprite(SOFT, false, px, y + 2.37f, pz, 0.20f, 0, alpha(AMBER, eyes * Math.max(0, wink))); m.sprite(SOFT, false, px, y + 2.37f, pz, 0.12f, 0, alpha(WARM, eyes * Math.max(0, wink))); m.sprite(SOFT, true, px, y + 2.37f, pz, 0.34f, 0, alpha(GOLD, 0.7f * eyes * Math.max(0, wink))); }
        // who stood on it slides off: dust that runs down the bridge and is thrown back
        float slide = span(t, 10.5f, 13, 16, 19); if (slide > 0) for (int i = 0; i < 7; i++) { float q = frac(t * 0.14f + i / 7f), r = 4.5f * (1 - q), yy = hy + r * n + 0.4f * c, zz = hz + r * c + 0.5f * n; heap(m, i, t, 1.3f * (rnd(i, 5) * 2 - 1), yy, zz, 0.7f + 0.3f * q, slide * clamp(q * 5) * clamp((1 - q) * 5), 0.5f); }
        // shut
        float e = clamp((t - 15.2f) / 15); if (e > 0 && e < 1) {
            float q = ease(e), on = clamp(e * 14) * clamp((1 - e) * 1.8f); glow(m, 0, 2.6f, hz + 0.6f, 3.4f, clamp(e * 16) * clamp(1 - e * 3.2f));
            for (int i = 0, w = m.some(12, 8); i < w; i++) { float b = TAU * (i + 0.5f) / w, r = 1.9f + 1.5f * q; heap(m, i, t, sin(b) * r * (1 + 0.5f * q), Math.max(0.5f, 2.4f + cos(b) * r * (1 - 0.55f * q)), hz + 0.7f + (1.0f + 3.2f * rnd(i, 7)) * q, (0.50f + 0.45f * q) * (0.7f + 0.6f * rnd(i, 8)), on, 1 - e); }
            for (int i = 0, w = m.some(11, 7); i < w; i++) { float b = ((i + 0.5f) / w - 0.5f) * 2.5f, r = 1.4f + 4.4f * q; heap(m, i, t, sin(b) * r * 1.2f, 0.45f + 0.5f * rnd(i, 6), hz + cos(b) * r * (0.75f + 0.5f * rnd(i, 9)), (0.70f + 0.55f * q) * (0.65f + 0.6f * rnd(i, 10)), on, 1 - 0.7f * e); }
            fling(m, 61, 0, 1.2f, hz + 1.6f, 1.2f, 3.2f, 1.7f, 0.6f, 7, e);
        }
        if (sink > 0) for (int i = 0; i < 6; i++) { float s = (i - 2.5f) * 1.1f; fall(m, s - 0.6f, gz + 1.5f, s + 0.6f, gz + 1.5f, 0.05f, Math.max(0.3f, y + 5.2f), t + i, clamp(sink * 6) * clamp((1 - sink) * 4) * 0.85f, PALE, ASH); }
    }

    // ------------------------------------------------------------------ A Statue Falls Over
    /** How far the follower has come along the path; what stands in the world stays behind by that much. */
    private static float ran(float t) { float u = 1 - clamp((t - 19.5f) / 9); return 10 * (1 - u * u); }
    /** A crack at the ankles, a little sand: over them stands a statue of themselves, four times as tall, the keep at its chest. It leans, slowly, slowly, then faster, and comes down its whole length along the path. The head breaks off and rolls on, arms and shield burst into blocks, ash shoots up in a long bank on both sides. */
    private static void statue(MagicMesh m, float t) {
        if (t <= 0 || t >= 50) return;
        float w = -ran(t), pz = -1.75f + w, u = clamp((t - 2) / 5), rise = -9.6f * (1 - u) * (1 - u) * (1 - u), f = clamp((t - 7) / 14), a = 1.5f * (0.10f * smooth(f * 2.2f) + 0.90f * (float) Math.pow(f, 3.4)), hop = t > 21 && t < 27 ? 0.40f * sin((t - 21) / 6 * PI) : 0, end = smooth((t - 31) / 11);
        float s = sin(a), y = rise + 1.75f * s + hop - 0.9f * end;
        // the ankles: ash, a crack of light, sand
        float foot = span(t, 0.5f, 3, 12, 20); if (foot > 0) for (int i = 0; i < 7; i++) { float b = TAU * i / 7; heap(m, i, t, sin(b) * 1.9f, 0.5f, pz + cos(b) * 1.5f, 0.95f + 0.3f * rnd(i, 12), foot * 0.95f, 0.4f); }
        if (u > 0 && end < 1) {
            float gx = 0; lean(0, 0, 1, a); put(m, TitanModels.STATUE_LEGS, gx, y, pz, 1, 0, 0, smooth((t - 29) / 10));
            for (int i = -1; i < 2; i += 2) { float on = span(t, 6, 8, 17, 19.5f); if (on > 0) { glow(m, 0.8f * i, y + 0.62f, pz + 0.75f, 0.7f, on * 0.9f); fall(m, 0.8f * i - 0.45f, pz + 1.05f, 0.8f * i + 0.45f, pz + 1.05f, 0.03f, 0.95f, t * 0.9f + i, on, WARM, PALE); } }
            on(gx, y, pz, 0, 3.7f, 0); put(m, TitanModels.STATUE_BODY, ax, ay, az, 1, 0, 0, end);
            if (t < 21.2f) { on(gx, y, pz, 0.55f, 4.9f, 1.35f); put(m, TitanModels.STATUE_SHIELD, ax, ay, az, 1); }
            if (t < 21) { on(gx, y, pz, 0, 6.5f, 0); float nod = 0.10f * sin(clamp((t - 6) / 3) * PI) - 0.22f * f * f; float hx = ax, hy = ay, hz = az; turn(0, -a + nod, 0); put(m, TitanModels.STATUE_HEAD, hx, hy, hz, 1); }
            // sand off its shoulders while it leans, wind of ash behind it when it falls
            for (int i = 0; i < 4; i++) { float on = span(t, 4 + i, 7 + i, 15, 18.5f), g = (i - 1.5f) * 1.25f; if (on <= 0) continue; lean(0, 0, 1, a); on(0, y, pz, g, 6.1f, -0.5f); fall(m, ax - 0.4f, az, ax + 0.4f, az, Math.max(0.05f, ay - 4.2f), ay, t * 0.8f + i, on * 0.85f, PALE, ASH); }
        }
        // the head rolls on
        float r = clamp((t - 21) / 14); if (t >= 21 && r < 1) { float q = 1 - (1 - r) * (1 - r), z = pz + 7.6f + 6.6f * q, bounce = Math.abs(sin(r * 9)) * (1 - r) * 1.1f, roll = 1.5f + 6.6f * q / 1.05f, gone = smooth((t - 31) / 4); turn(-0.35f * q, -roll, 0); on(-1.7f * q, 1.02f + bounce, z, 0, -0.95f, 0); put(m, TitanModels.STATUE_HEAD, ax, ay, az, 1, 0, 0, gone); if (gone > 0) for (int i = 0; i < 4; i++) heap(m, i, t, -1.6f + 0.8f * sin(i * 1.6f), 0.7f + 0.4f * (i % 2), z + 0.8f * cos(i * 1.6f), 0.95f, clamp(gone * 3) * clamp((1 - r) * 8), 0.2f); }
        // the whole length of it comes down
        float e = clamp((t - 19.0f) / 17); if (e > 0 && e < 1) {
            float q = ease(e), on = clamp(e * 15) * clamp((1 - e) * 1.9f), big = 0.55f + 0.45f * smooth((t - 20) / 4); glow(m, 0, 2.0f, pz + 5.2f, 5.0f, clamp(e * 16) * clamp(1 - e * 3.2f));
            for (int i = 0, n = m.some(18, 10); i < n; i++) { float g = i % 2 * 2 - 1, z = pz + 0.3f + 9.6f * (i / 2 + 0.5f) / (n / 2), x = g * (1.5f + 2.3f * q * (0.8f + 0.4f * rnd(i, 13))), h = 0.5f + (g > 0 ? 0.9f : 2.9f) * sin(clamp((t - 19.5f) / 6) * PI * 0.7f) * (0.6f + 0.5f * rnd(i, 14)); float own = 0.45f + 0.75f * rnd(i, 17); heap(m, i, t, x * (0.9f + 0.4f * rnd(i, 18)), Math.min(h, g > 0 ? 0.7f : 2.4f), z, (0.80f + 0.70f * q) * big * own * (g > 0 ? 0.8f : 1), on, 1 - 0.8f * e); if (i % 3 != 2) heap(m, i + 1, t, x * (1.0f + 0.5f * rnd(i, 19)), 0.35f, z + 0.7f * rnd(i, 20), (0.75f + 0.55f * q) * big * (1.45f - own), on, 1 - 0.6f * e); }
            for (int i = 0, n = m.some(9, 5); i < n; i++) { float b = TAU * i / n; heap(m, i, t, sin(b) * (1.8f + 2.0f * q), 0.4f + 0.5f * rnd(i, 16), pz + 7.9f + cos(b) * (1.7f + 1.8f * q), (0.55f + 0.5f * q) * (0.6f + 0.7f * rnd(i, 15)), on, 1 - e); }
            fling(m, 70, 0.5f, 1.2f, pz + 5.0f, 0.8f, 3.6f, 1.9f, 1.15f, 9, e); fling(m, 77, 0, 0.8f, pz + 2.2f, 0.8f, 2.6f, 1.2f, 0.8f, 5, e);
        }
        float d = clamp((t - 31) / 14); if (d > 0 && d < 1) for (int i = 0, n = m.some(9, 6); i < n; i++) heap(m, i, t, 0.9f * sin(i * 2.1f), 0.6f + 0.7f * d, pz + 0.6f + 6.6f * i / n, 0.9f + 0.5f * d, clamp(d * 5) * clamp((1 - d) * 2) * 0.9f, 0.1f);
        // and where they get up it runs off them
        float up = span(t, 29, 32, 40, 47); if (up > 0) for (int i = 0; i < 4; i++) { float b = TAU * i / 4 + 0.7f; fall(m, sin(b) * 0.45f - 0.25f, cos(b) * 0.4f, sin(b) * 0.45f + 0.25f, cos(b) * 0.4f, 0.05f, 1.35f, t * 0.7f + i, up * 0.7f, PALE, ASH); }
    }

    // ------------------------------------------------------------------ Masks of the Old Theatre
    private static final Props.Model[] MASK_A = {TitanModels.MASK_LAUGH_A, TitanModels.MASK_WEEP_A, TitanModels.MASK_RAGE_A, TitanModels.MASK_SLEEP_A}, MASK_B = {TitanModels.MASK_LAUGH_B, TitanModels.MASK_WEEP_B, TitanModels.MASK_RAGE_B, TitanModels.MASK_SLEEP_B};
    /** Where they wait for their cue: an arch over the stage. */
    private static final float[] STAGE = {-2.3f, 2.3f, -3.0f, 1.5f, 4.3f, -1.2f, -1.5f, 4.4f, 1.3f, 2.2f, 2.4f, 3.1f}, SEATS = {-2.6f, 0, 7.2f, 2.4f, 0, 6.4f, -0.6f, 0, 9.8f, 3.6f, 0, 9.6f}, EYE_Y = {0.52f, 0.42f, 0.42f, -9}, MOUTH_Y = {-0.88f, -0.72f, -0.86f, -0.80f};
    private static final int[] ORDER = {1, 3, 2, 0};
    /** They bow. Four bronze masks rise out of the ash, laughing, weeping, raging and asleep, red bands behind them; look about, find the foes, light comes up in their mouths; on its cue each flies off, turns once and claps itself over a head. Each gives its one note: warm light beats out of eyes and mouth. Then they crack down the middle and fall. A lone foe gets all four, one on every side. */
    private static void masks(MagicMesh m, float t) {
        if (t <= 0 || t >= 52) return; int many = m.places <= 0 ? 4 : m.places; boolean lone = m.places > 0 && m.foes() == 1;
        for (int i = 0; i < 4; i++) {
            float up = clamp((t - 2.5f - 1.1f * i) / 7), hit = 19 + 3 * i, go = clamp((t - hit + 7) / 7), fly = go * go * (1.6f - 0.6f * go); if (up <= 0) continue;
            int seat = i % many; boolean own = m.places > 0; float tx = own ? m.place[seat * 3] : SEATS[i * 3], ty = own ? m.place[seat * 3 + 1] : 0, tz = own ? m.place[seat * 3 + 2] : SEATS[i * 3 + 2];
            boolean round = lone || own && many < 4; float side = round ? TAU * ORDER[i] / 4 + 0.16f : i % 2 == 0 ? 2.25f : 1.85f, off = round ? 1.30f : 0.55f; tx += sin(side) * off; tz += cos(side) * off; ty += 2.35f;
            float rise = 1 - (1 - up) * (1 - up) * (1 - up), bob = 0.12f * sin(t * 0.30f + i * 1.7f) * rise, a = STAGE[i * 3], b = STAGE[i * 3 + 1], c = STAGE[i * 3 + 2], back = span(t, hit - 9.5f, hit - 7.2f, hit - 7, hit - 5) * 0.8f;
            float x = mix(a, tx, fly), y = mix(mix(-2.6f, b, rise) + bob, ty, fly) + 1.7f * sin(PI * fly) * (1 - 0.4f * fly), z = mix(c - back, tz, fly), out = a > 0 ? 1.45f : -1.45f, watch = smooth((t - 9 - 0.8f * i) / 3.5f), yaw = mix(out * (1 + 0.12f * sin(t * 0.5f + i)), 0, watch), spin = smooth((go - 0.35f) / 0.6f); float want = side > PI ? side - TAU : side; yaw = mix(yaw, want, spin);
            float after = t - hit, beat = after > -0.6f ? (float) Math.exp(-Math.max(0, after) * 0.20f) * (0.65f + 0.35f * cos(after * 1.6f)) : 0, split = clamp((t - Math.max(33, hit + 6) - 1.2f * i) / 9), jolt = after > 0 && after < 4 ? 0.12f * sin(after * 2.4f) * (4 - after) / 4 : 0, big = 1 + 0.16f * (after > -0.5f && after < 5 ? sin(clamp((after + 0.5f) / 5.5f) * PI) : 0), gone = smooth((t - 42 - 1.1f * i) / 5.5f); if (gone >= 1) continue;
            turn(yaw, 0.14f * sin(t * 0.21f + i) * (1 - go) - 0.5f * sin(PI * go) * (1 - spin), jolt); float qx = sx, qy = sy, qz = sz, wx = ux, wy = uy, wz = uz, vx = fx, vy = fy, vz = fz;
            float lit = Math.max(smooth((t - 9 - i) / 4) * (0.55f + 0.15f * sin(t * 0.7f + i)) * (1 - split * 2), Math.min(1.2f, beat * 1.4f)); lit = Math.max(0, lit);
            // two halves, one till they crack
            float s2 = split * split, fallen = y - 0.55f, dy = Math.min(fallen, 5.2f * s2 * 1.6f);
            for (int h = -1; h < 2; h += 2) { turn(yaw, -0.9f * s2, jolt - h * (0.10f * smooth(split * 5) + 1.05f * s2)); put(m, h > 0 ? MASK_A[i] : MASK_B[i], x + qx * h * (0.12f * smooth(split * 5) + 1.0f * s2), y - dy, z + qz * h * (0.12f * smooth(split * 5) + 1.0f * s2), big, 0.35f * Math.min(1, beat), GOLD, gone); }
            // the light behind the holes, solid and warm: mouth and eyes
            sx = qx; sy = qy; sz = qz; ux = wx; uy = wy; uz = wz; fx = vx; fy = vy; fz = vz;
            if (lit > 0.02f && split < 0.3f) {
                on(x, y, z, 0, MOUTH_Y[i] * big, 0.62f); m.sprite(SOFT, false, ax, ay, az, i == 3 ? 0.75f : 1.15f, 0, alpha(AMBER, Math.min(1, lit * 1.3f))); m.sprite(SOFT, false, ax, ay, az, i == 3 ? 0.45f : 0.75f, 0, alpha(WARM, Math.min(1, lit * 1.2f)));
                if (beat > 0.02f) for (int k = 1; k < 4; k++) { on(x, y, z, 0, MOUTH_Y[i] * big, 0.9f + 0.75f * k); float r = (0.45f + 0.42f * k) * (0.7f + 0.3f * beat); m.sprite(SOFT, false, ax, ay, az, r, 0, alpha(GOLD, Math.min(1, beat * 1.3f) * (0.95f - 0.17f * k))); m.sprite(SOFT, true, ax, ay, az, r, 0, alpha(WARM, beat * 0.5f)); }
                if (i < 3) for (int k = -1; k < 2; k += 2) { on(x, y, z, 0.56f * k * big, EYE_Y[i] * big, 0.66f); m.sprite(SOFT, false, ax, ay, az, 0.55f + 0.5f * beat, 0, alpha(GOLD, Math.min(1, lit * 1.2f))); if (beat > 0.05f) { on(x, y, z, 0.66f * k, EYE_Y[i], 1.5f); m.sprite(SOFT, false, ax, ay, az, 0.7f, 0, alpha(GOLD, beat * 0.6f)); } }
            }
            // red bands from its temples
            float hang = 1 - smooth(split * 1.6f); if (hang > 0.02f && rise > 0.2f) for (int k = -1; k < 2; k += 2) {
                int n = 6; for (int j = 0; j <= n; j++) { float f = j / (float) n, wave = 0.30f * f * sin(t * 0.45f - f * 4 + i + k), blow = 1.9f * fly * (1 - spin); on(x, y, z, k * (1.25f + 0.25f * f + 0.10f * wave), 0.95f, -0.10f - 0.65f * f - blow * f); float hy = 2.5f * f * f * (1 - 0.6f * Math.min(1, blow)) + 0.35f * f, px = ax + wave * vx, py = Math.max(0.05f, ay - dy - hy), pz = az + wave * vz, wide = 0.24f * (1 - 0.25f * f) * hang; for (int g = -1; g < 2; g += 2) m.node(px + g * wide * qx + g * 0.10f * vx, py + 0.10f * g, pz + g * wide * qz + g * 0.10f * vz, (193 + 30 * (0.5f + 0.5f * g)) / 256f, (97 + 62 * f) / 256f, alpha(blend(WHITE, 0xFF9C8878, 0.35f * f), 1 - gone)); }
                m.net(KIT_TITAN, false, 2);
            }
            // out of the ash, over the head, and down again
            float dust = span(t, 1.5f + 1.1f * i, 4 + 1.1f * i, 7 + 1.1f * i, 13 + 1.1f * i); if (dust > 0) for (int k = 0; k < 4; k++) { float g = TAU * k / 4 + i; heap(m, k, t, a + sin(g) * 0.95f, 0.45f + 0.3f * (k % 2), c + cos(g) * 0.95f, 0.75f, dust * 0.95f, 0.5f); }
            float e = clamp((after + 0.8f) / 11); if (e > 0 && e < 1) { float q = ease(e), hx = tx - sin(side) * off, hz = tz - cos(side) * off; int n = m.some(9, 6); for (int k = 0; k < n; k++) { float g = TAU * k / n + i, r = 2.1f + 1.7f * q; heap(m, k, t, hx + sin(g) * r, 0.35f + (ty - 2.35f) + 0.3f * (k % 3) * q, hz + cos(g) * r, 0.65f + 0.45f * q, clamp(e * 12) * clamp((1 - e) * 1.8f), 1 - 0.6f * e); } glow(m, hx, ty + 0.4f, hz, 3.3f, clamp(e * 14) * clamp(1 - e * 3)); }
            if (split > 0.55f) for (int k = 0; k < 3; k++) heap(m, k, t, x + 1.2f * (k - 1), 0.45f, z + 0.3f * k, 0.7f + 0.3f * split, smooth((split - 0.55f) * 4) * (1 - gone) * 0.9f, 0.2f);
        }
    }
}
