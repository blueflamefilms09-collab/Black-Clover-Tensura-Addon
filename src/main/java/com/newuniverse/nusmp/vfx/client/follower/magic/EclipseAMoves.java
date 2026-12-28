package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * The first ten newer attacks of the Eclipse Queen: a moon that fills and falls, a sundial, a sickle of beaten gold, two gates, a lash of solar fire, the black noon, a rosary, an ebb tide, a great bracelet, a burning flower. Every one has its own things, modelled in Blender
 * ({@link EclipseAModels}) and painted on one sheet; light, fire and water flow round them. None opens with a sigil. The poses are in docs/owner/art/follower_rework/eclipse_queen/effects; the moments here follow them.
 * Nothing is allocated while drawing. Render thread only.
 */
final class EclipseAMoves {
    private EclipseAMoves() {}

    static final java.util.Set<String> MOVES = java.util.Set.of("totality_falling_phase", "totality_shadow_dial", "totality_sliver_shield", "totality_between_two_lights", "totality_corona_lash",
            "totality_black_noon", "totality_shard_rosary", "totality_tide_tug", "totality_bracelet_of_dusk", "totality_sunspot_bloom");
    private static final int WHITE = 0xFFFFFFFF, PALE = 0xFFE6ECFA, SILVER = 0xFFB4C4E2, SLATE = 0xFF52648E, NIGHT = 0xFF141830, INK = 0xFF08070E, CREAM = 0xFFFFF0C4, GOLD = 0xFFFFC44E, OLD = 0xFFB87A1E, FIRE = 0xFFFF8A1C, EMBER = 0xFFE24A10, BLOOD = 0xFF6E1808, SOOT = 0xFF1A0E0C, DUST = 0xFFB9BAC6;
    private static final int KIT = KIT_ECLIPSEA;
    private static final float TAU = 6.2832f, PI = 3.1416f;

    static boolean draw(String move, MagicMesh m, float t) {
        switch (move) {
            case "totality_falling_phase" -> { m.hold(8); phase(m, t); m.hold(-1); }
            case "totality_shadow_dial" -> { m.hold(8); dial(m, t); m.hold(-1); }
            case "totality_sliver_shield" -> sliver(m, t);
            case "totality_between_two_lights" -> gates(m, t);
            case "totality_corona_lash" -> lash(m, t);
            case "totality_black_noon" -> noon(m, t);
            case "totality_shard_rosary" -> rosary(m, t);
            case "totality_tide_tug" -> { m.hold(8); tide(m, t); m.hold(-1); }
            case "totality_bracelet_of_dusk" -> { m.hold(8); bracelet(m, t); m.hold(-1); }
            case "totality_sunspot_bloom" -> { m.hold(8); bloom(m, t); m.hold(-1); }
            default -> { return false; }
        }
        return true;
    }

    // ------------------------------------------------------------------ the solid things
    /** The way the next thing is turned: side, up and front, set by {@link #turn}. */
    private static float sx, sy, sz, ux, uy, uz, fx, fy, fz;
    /** What is done to the next thing only: its size along its own axes, how far it bends over to its back (radians), how far it has turned to {@link #light}, how much of it is there, and the level under which nothing of it is drawn. */
    private static float wide, tall, deep, bend, hot, seen, floor;
    private static int light;
    /** The shape of the moon model: 1 full, 0 half, below 0 a crescent; 9 = not a moon. */
    private static float moon;
    private static final float[] w = new float[12], p = new float[3], at = new float[10];
    private static final int[] q = new int[4];

    /** Yaw to its left (+x), pitch = the nose goes up, roll round the way it looks. */
    private static void turn(float yaw, float pitch, float roll) {
        float c = cos(pitch), a = cos(yaw), b = sin(yaw); fx = b * c; fy = sin(pitch); fz = a * c;
        float x = a, z = -b, vx = fy * z, vy = fz * x - fx * z, vz = -fy * x, k = cos(roll), s = sin(roll);
        sx = x * k + vx * s; sy = vy * s; sz = z * k + vz * s; ux = vx * k - x * s; uy = vy * k; uz = vz * k - z * s;
        wide = tall = deep = seen = 1; bend = hot = 0; floor = -99; moon = 9; light = CREAM;
    }
    /** Lets the next thing look at you from where it stands, level, rolled a little. */
    private static void look(MagicMesh m, float x, float z, float roll) { turn((float) Math.atan2(m.eye(0) - x, m.eye(2) - z), 0, roll); }

    private static void show(MagicMesh m, Props.Model d, float x, float y, float z, float size) { show(m, d, x, y, z, size, -1); }
    /** Draws a thing with its own middle or foot at x y z, turned as {@link #turn} left it. {@code only} = one of its parts, or -1. */
    private static void show(MagicMesh m, Props.Model d, float x, float y, float z, float size, int only) {
        if (seen <= 0.01f || size <= 0.01f) return;
        float ex = m.eye(0), ey = m.eye(1), ez = m.eye(2);
        for (int i = 0; i < d.faces; i++) {
            if (only >= 0 && d.part[i] != only) continue;
            for (int k = 0; k < 4; k++) {
                float a = d.at[i * 12 + k * 3], b = d.at[i * 12 + k * 3 + 1], c = d.at[i * 12 + k * 3 + 2];
                if (moon < 9) { float half = (float) Math.sqrt(Math.max(0, 1 - b * b)); if (half > 1e-3f) a = mix(-moon, 1, (a / half + 1) / 2) * half; c *= 0.42f + 0.32f * moon; p[0] = a; }
                else if (bend != 0) { float g = bend * b / d.high, r = d.high / bend; b = r * sin(g) + c * sin(g); c = -r * (1 - cos(g)) + c * cos(g); }
                a *= wide * size; b *= tall * size; c *= deep * size;
                w[k * 3] = x + sx * a + ux * b + fx * c; w[k * 3 + 1] = Math.max(floor, y + sy * a + uy * b + fy * c); w[k * 3 + 2] = z + sz * a + uz * b + fz * c;
                at[k * 2] = d.uv[i * 8 + k * 2]; at[k * 2 + 1] = d.uv[i * 8 + k * 2 + 1];
                if (moon < 9 && d.part[i] == 1) at[k * 2] = (128 + 31.5f * p[0]) / 256;                       // the seas stay where they are while the shadow slides off
            }
            float ax = w[6] - w[0], ay = w[7] - w[1], az = w[8] - w[2], bx = w[9] - w[3], by = w[10] - w[4], bz = w[11] - w[5], nx = ay * bz - az * by, ny = az * bx - ax * bz, nz = ax * by - ay * bx, l = len(nx, ny, nz);
            if (l < 1e-7f) continue;
            nx /= l; ny /= l; nz /= l;
            float vx = ex - w[0], vy = ey - w[1], vz = ez - w[2], v = 1 / Math.max(1e-3f, len(vx, vy, vz)); vx *= v; vy *= v; vz *= v;
            if (nx * vx + ny * vy + nz * vz <= 0) continue;
            int kind = d.kind[i] & 7;
            float lit = kind == 2 ? 0.97f + 0.05f * ny : 0.82f + 0.17f * ny + 0.17f * (nx * 0.55f - nz * 0.83f), shine = 0;
            if (kind == 1) { float hx = vx + 0.36f, hy = vy + 0.78f, hz = vz - 0.51f; shine = Math.max(0, (nx * hx + ny * hy + nz * hz) / len(hx, hy, hz)); shine *= shine; shine *= shine; shine *= shine; }
            for (int k = 0; k < 4; k++) q[k] = shade(blend(blend(d.col[i * 4 + k], WHITE, 0.55f * shine * shine), light, hot), mix(lit + 0.16f * shine, 1, 0.8f * hot) * (1 - 0.6f * dark), seen);
            m.node(w[0], w[1], w[2], at[0], at[1], q[0]); m.node(w[3], w[4], w[5], at[2], at[3], q[1]); m.node(w[9], w[10], w[11], at[6], at[7], q[3]); m.node(w[6], w[7], w[8], at[4], at[5], q[2]);
            m.net(KIT, false, 2);
        }
    }
    private static float len(float x, float y, float z) { return (float) Math.sqrt(x * x + y * y + z * z); }
    private static int shade(int c, float k, float on) { return (int) ((c >>> 24) * clamp(on)) << 24 | Math.min(255, (int) ((c >> 16 & 255) * k)) << 16 | Math.min(255, (int) ((c >> 8 & 255) * k)) << 8 | Math.min(255, (int) ((c & 255) * k)); }

    // ------------------------------------------------------------------ light, dust and sparks all of them use
    /** Sparks that fly off a point, mostly along a direction, and fall. */
    private static void sparks(MagicMesh m, int n, int salt, float x, float y, float z, float dx, float dy, float dz, float far, float e, int tail, int head) {
        if (e <= 0 || e >= 1) return;
        float left = 1 - e, o = ease(e);
        for (int i = 0; i < n; i++) {
            float a = i * 2.4f + salt, r0 = 0.35f + 0.65f * rnd(i, salt), h = rnd(i, salt + 1) * 2 - 1, r = (float) Math.sqrt(1 - h * h) * 0.75f, vx = (dx + cos(a) * r) * far * r0, vy = (dy + h * 0.6f + 0.35f) * far * r0, vz = (dz + sin(a) * r) * far * r0, Y = Math.max(0.03f, y + vy * o - far * 0.9f * e * e), s = 0.17f * left + 0.03f;
            m.streak(SPARK, true, x + vx * o, Y, z + vz * o, vx * s, (vy * (1 - e) - far * 1.1f * e) * s, vz * s, 0.06f + 0.11f * left, alpha(tail, 0.75f * left), alpha(head, left));
        }
    }
    /** A low bank of dust that runs out from a place. */
    private static void dust(MagicMesh m, int n, int salt, float x, float z, float from, float far, float half, float e, int argb) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0; i < n; i++) {
            float a = TAU * (i + rnd(i, salt)) / n, r = from + far * ease(e) * (0.6f + 0.5f * rnd(i, salt + 1)), s = half * (0.5f + 0.7f * ease(e)) * (0.7f + 0.6f * rnd(i, salt + 2)), on = smooth(e * 6) * (1 - smooth((e - 0.35f) / 0.65f));
            m.sprite(CLOUD, false, x + cos(a) * r, s * (0.55f + 0.5f * e), z + sin(a) * r, s * 1.15f, i * 1.9f + e, alpha(blend(argb, SLATE, 0.5f), 0.6f * on)); m.sprite(CLOUD, false, x + cos(a) * r, s * (0.75f + 0.5f * e), z + sin(a) * r, s * 0.85f, i * 2.7f - e, alpha(argb, 0.9f * on));
        }
    }

    /** A flat piece of the moon without a body: what the light has left in the air. {@code c} is its shape as in {@link #moon}; it stands as {@link #turn} left it. */
    private static void ghost(MagicMesh m, float x, float y, float z, float r, float c, float on) {
        if (on <= 0.02f) return;
        for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i <= 8; i++) {
                float b = -cos(PI * i / 8), half = (float) Math.sqrt(Math.max(0, 1 - b * b)); int col = alpha(pass == 0 ? SLATE : PALE, on * (pass == 0 ? 0.75f : 0.60f)); float o = pass == 0 ? 1.08f : 0.95f;
                for (int k = 0; k < 2; k++) { float a = (k == 0 ? -c * half - (pass == 0 ? 0.07f : 0) : half * o) * r; m.node(x + sx * a + ux * b * r * o, y + sy * a + uy * b * r * o, z + sz * a + uz * b * r * o, 0.5f, 0.5f, alpha(col, k == 0 ? 0.45f : 1)); }
            }
            m.net(SOFT, pass == 1, 2);
        }
    }
    /** A line of light on the ground or in the air through points a caller has given: a dark body, a coloured one and a bright core. Call it three times with pass 0, 1, 2. */
    private static int coat(int pass, int dark, int body, int core) { return pass == 0 ? dark : pass == 1 ? body : core; }

    // ------------------------------------------------------------------ Falling Phase
    /** A thin moon with a gold edge hangs over the spot like a scythe. Its shadow slides off, half, then nearly full; it drops point first through what is left of its own phases and breaks into great shells. */
    private static void phase(MagicMesh m, float t) {
        if (t <= 0 || t >= 48) return;
        final float Z = 8, R = 1.75f, TOP = 6.0f; float grow = ease(t / 4.5f), c = -0.68f + 0.68f * smooth((t - 4) / 5) + 0.62f * smooth((t - 9.5f) / 5) + 0.38f * smooth((t - 16) / 4), fall = (float) Math.pow(clamp((t - 14.5f) / 5.5f), 2.1f), y = mix(TOP + 0.35f * smooth((t - 9) / 5) - 0.3f * (1 - grow), 1.05f, fall), roll = mix(-0.95f + 0.55f * smooth(t / 12), 0.12f, fall);
        if (t < 20) {
            look(m, 0, Z, roll); float off = (c + 0.68f) / 1.68f, dx = -R * (0.25f + 1.9f * off), dark = grow * (1 - smooth((t - 12) / 5));
            // the shadow that slides off its face, soft and ragged at its edge
            for (int i = 0; i < 5; i++) { float h = (i - 2) * 0.42f * R, a = dx + R * 0.35f * (i % 2); m.sprite(SMOKE, false, sx * a + ux * h, y + sy * a + uy * h, Z + sz * a + uz * h, R * 0.72f, i * 1.7f + t * 0.03f, alpha(NIGHT, 0.75f * dark)); }
            m.halo(0, y, Z, 1.2f, R * 2.3f, alpha(SILVER, 0.40f * grow));
            moon = c; light = PALE; hot = 0.10f + 0.35f * smooth((t - 18) / 2); show(m, EclipseAModels.MOON, 0, y, Z, R * grow);
        }
        // the phases it fell through stay in the air for a while
        for (int i = 0; i < 3; i++) { float at = 5.9f - 1.55f * i, on = smooth((t - 16.2f - 1.2f * i) / 1.5f) * (1 - smooth((t - 22 - 2.5f * i) / 9)); look(m, 0, Z, -0.4f + 0.2f * i); ghost(m, 0, at + 0.6f, Z, R * (0.72f + 0.09f * i), i == 0 ? -0.62f : i == 1 ? 0 : 0.55f, on); }
        float wind = span(t, 16, 18, 20, 23);
        for (int i = 0, n = m.some(7, 4); i < n && wind > 0; i++) { float a = TAU * i / n + 0.4f, r = R * (0.75f + 0.3f * rnd(i, 3)); m.streak(STREAK, true, cos(a) * r, y + 0.6f, Z + sin(a) * r, 0, 3.4f * wind, 0, 0.16f, alpha(i % 3 == 0 ? GOLD : PALE, 0.8f * wind), 0); }
        float e = t - 20; if (e < 0) return;
        // eight shells of moon, thick and hollow, with rock and gold on the inside
        for (int i = 0; i < 8; i++) {
            float a = (i % 4) * TAU / 4, u = clamp(e / 25), o = ease(e / 17), far = 3.0f + 1.3f * rnd(i, 4), hop = (i < 4 ? 2.5f : 1.1f) + 0.9f * rnd(i, 5), mid = a - PI / 4, gone = 1 - smooth((e - 18) / 8), h = (i < 4 ? 1.35f : 0.75f) + hop * 4 * Math.min(1, e / 15) * (1 - Math.min(1, e / 15));
            h = mix(h, 0.18f, smooth((e - 7) / 8)); turn(-a + e * 0.05f * (rnd(i, 6) - 0.5f), (i < 4 ? 0 : 1) * PI - 0.10f * Math.min(e, 15) * (0.5f + rnd(i, 7)), 0.5f * o * (rnd(i, 8) - 0.5f)); light = CREAM; hot = 0.7f * (1 - smooth(e / 5));
            show(m, EclipseAModels.SHELL8, cos(mid) * far * o - sx * 0.2f, h, Z - sin(mid) * far * o, R * gone * 0.95f);
        }
        float crack = smooth(e / 2) * (1 - smooth((e - 12) / 13)); m.sign(CRACK, false, 0, 0.04f, Z, 0, 1, 0, 3.6f * ease(e / 4), 0.4f, alpha(NIGHT, crack)); m.sign(CRACK, true, 0, 0.06f, Z, 0, 1, 0, 3.4f * ease(e / 4), 0.4f, alpha(SILVER, 0.8f * crack * (1 - smooth(e / 14))));
        float flash = 1 - smooth(e / 6); m.sprite(SOFT, true, 0, 1.3f, Z, 3.4f, 0, alpha(PALE, 0.55f * flash)); m.sprite(SPARK, true, 0, 1.4f, Z, 3.4f * flash, 0.4f, alpha(CREAM, flash));
        dust(m, m.some(13, 7), 3, 0, Z, 0.9f, 3.1f, 1.15f, e / 25, DUST); sparks(m, m.some(18, 9), 5, 0, 1.0f, Z, 0, 0.9f, 0, 4.4f, e / 17, OLD, CREAM);
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float a = i * 2.4f, u = clamp(e / 15), r = (1 + 3.4f * rnd(i, 9)) * ease(u); turn(a + e * 0.3f, e * 0.35f, i); show(m, EclipseAModels.SHELL8, cos(a) * r, 0.1f + (1.2f + 2.4f * rnd(i, 10)) * 4 * u * (1 - u), Z + sin(a) * r, 0.30f * (1 - smooth((e - 12) / 5))); }
    }

    // ------------------------------------------------------------------ Shadow Dial
    /** A sundial as wide as the spot lies down and lifts its blade. The shadow turns over the hours faster and faster until it is noon; then it stands still, thick and heavy, and lies across everyone on the plate. */
    private static void dial(MagicMesh m, float t) {
        if (t <= 0 || t >= 62) return;
        final float Z = 8; float in = ease(t / 6), out = smooth((t - 50) / 11), up = ease((t - 3) / 7), f = clamp((t - 6) / 14), a = -TAU * 2.25f * (1 - (float) Math.pow(f, 2.3f)), strike = t < 20 ? 0 : (1 - smooth((t - 20) / 8)), jolt = strike * 0.05f * sin(t * 5);
        turn(0, 0, 0); hot = 0.35f * strike; light = CREAM; seen = 1; float size = mix(0.55f, 1, in) * (1 - 0.12f * out);
        floor = 0.01f; show(m, EclipseAModels.DIALPLATE, 0, -0.42f * (1 - in) - 0.5f * out + jolt, Z, size);
        if (up > 0.02f && out < 1) { turn(0, 0, 0); hot = 0.35f * strike; floor = 0.30f - 0.5f * out; show(m, EclipseAModels.GNOMON, 0, -4.4f * (1 - up) - 4.6f * out + jolt, Z, 1); }
        // the shadow on the plate, and the dark air between it and the blade: it is seen from the side too
        float on = smooth((t - 5) / 3) * (1 - smooth((t - 44) / 9)), press = smooth((t - 18.5f) / 2), wa = 0.13f + 0.16f * press, wb = 0.16f + 0.26f * press, r = 4.25f, y = 0.335f, top = 0.3f + 4.0f * up - 4.6f * out;
        int ghosts = t < 20 ? 3 : 1;
        for (int g = 0; g < ghosts; g++) {
            float lag = a - g * 0.55f * clamp(f * f * 1.3f), d = on * (g == 0 ? 1 : 0.34f / g), c = cos(lag), s = sin(lag), cl = cos(lag - wb), sl = sin(lag - wb), cr = cos(lag + wb), sr = sin(lag + wb);
            // angle 0 = the XII, towards her
            m.node(c * wa * 1.6f, y, Z + s * wa * 1.6f + 1.0f, 0.5f, 0.5f, alpha(INK, 0.94f * d)); m.node(-c * wa * 1.6f, y, Z - s * wa * 1.6f + 1.0f, 0.5f, 0.5f, alpha(INK, 0.94f * d)); m.node(-sl * r, y, Z - cl * r, 0.5f, 0.5f, alpha(INK, 0.94f * d)); m.node(-sr * r, y, Z - cr * r, 0.5f, 0.5f, alpha(INK, 0.94f * d)); 
            m.net(SOFT, false, 2);
            if (g == 0) for (int k = -1; k <= 1; k += 2) {
                float cs = k < 0 ? cl : cr, sn = k < 0 ? sl : sr;
                m.node(0, 0.35f, Z + 1.7f, 0.5f, 0.5f, alpha(NIGHT, 0.5f * d)); m.node(-sn * r, 0.35f, Z - cs * r, 0.5f, 0.5f, alpha(INK, (0.55f + 0.3f * press) * d)); m.node(0, top, Z + 1.66f, 0.5f, 0.5f, alpha(NIGHT, (0.22f + 0.25f * press) * d)); m.node(-sn * r, 0.36f + 1.9f * press, Z - cs * r, 0.5f, 0.5f, alpha(NIGHT, 0.55f * d)); m.net(SOFT, false, 2);
            }
        }
        // the sun that throws it, small and low, goes round on the other side
        float sun = on * (1 - smooth((t - 40) / 8)), X = sin(a) * 6.2f, H = 5.0f, V = Z + cos(a) * 6.2f; m.light(X, H, V, 1.5f, FIRE, 0.9f * sun); m.sprite(SPARK, true, X, H, V, 1.5f + 0.7f * strike, t * 0.03f, alpha(GOLD, sun));
        for (int i = 0, n = m.some(6, 3); i < n && t < 20; i++) { float b = a + 0.10f * (i + 1) * f; m.point(sin(b) * 6.2f, H, Z + cos(b) * 6.2f, 0.22f * (1 - i / (float) n), alpha(FIRE, 0.6f * sun * f * (1 - i / (float) n))); }
        m.ribbon(RIBBON, true, 1, 0);
        if (t < 20) return;
        float e = t - 20;
        // noon: it weighs on them. Dark sinks down over the plate in heavy folds, gold runs out from under the twelve
        for (int i = 0, n = m.some(11, 6); i < n; i++) { float g = frac(e * 0.035f + rnd(i, 2)), b = i * 2.4f, q0 = 0.8f + 3.1f * rnd(i, 3), h = 2.3f * (1 - g) + 0.35f; m.sprite(SMOKE, false, cos(b) * q0, h, Z + sin(b) * q0, 0.85f + 0.4f * g, b, alpha(NIGHT, 0.55f * on * sin(PI * g) * smooth(e / 4))); }
        sparks(m, m.some(16, 8), 9, 0, 0.7f, Z - 4.1f, 0, 0.8f, -0.3f, 2.6f, e / 14, OLD, CREAM); m.sprite(SPARK, true, 0, 1.1f, Z - 4.2f, 2.0f * strike, 0, alpha(CREAM, strike));
        dust(m, m.some(12, 6), 21, 0, Z, 4.4f, 1.3f, 0.6f, e / 18, 0xFFD8C08C);
    }

    // ------------------------------------------------------------------ Sliver Shield
    /** A sickle moon of beaten gold as high as herself, a face in profile on its hollow side, slides in front of her, stops and rings like a gong; pale moonlight fills the part that is missing. */
    private static void sliver(MagicMesh m, float t) {
        if (t <= 0 || t >= 50) return;
        float in = ease(t / 9), ring = t < 12 ? 0 : (float) Math.exp(-(t - 12) * 0.16f), out = smooth((t - 40) / 9), x = 2.9f * (1 - in) + 0.10f - 1.6f * out, y = 1.62f + 0.05f * sin(t * 0.2f) + 0.4f * (1 - in), z = 1.45f - 0.5f * (1 - in), R = 1.12f;
        float yaw = 0.42f + 1.4f * (1 - in) + ring * 0.10f * sin(t * 2.6f), roll = 0.14f - 0.7f * (1 - in);
        turn(yaw, 0, roll); hot = 0.55f * ring + 0.6f * out; seen = 1; light = CREAM; float size = R * smooth(t / 4) * (1 - smooth((t - 43) / 6)); show(m, EclipseAModels.SICKLE, x, y, z, size);
        // the missing part: a pale disc that fills from the hollow side outward, brightest along its round edge
        float fill = smooth((t - 7) / 7) * (1 - smooth((t - 37) / 8)), wide = 1.40f * R;
        if (fill > 0.02f) for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i <= 10; i++) {
                float b = -cos(PI * (0.07f + 0.86f * i / 10)), half = (float) Math.sqrt(1 - b * b), inner = -0.12f + 0.62f * b * b * b * b;
                for (int k = 0; k <= 3; k++) { float f = k / 3f, a = mix(inner, half, f * fill) * wide, q0 = 1 + 0.6f * ring; int col = k == 3 ? alpha(pass == 0 ? SILVER : WHITE, (pass == 0 ? 0.95f : 0.65f) * fill * q0) : alpha(pass == 0 ? SLATE : SILVER, (pass == 0 ? 0.42f : 0.26f + 0.10f * f) * fill * q0); m.node(x + sx * a + ux * b * wide, y + sy * a + uy * b * wide, z + sz * a + uz * b * wide, 0.5f, 0.5f, col); }
            }
            m.net(SOFT, pass == 1, 4);
        }
        // seas of light that drift over the disc
        for (int i = 0; i < 4; i++) { float a = (0.35f + 0.3f * (i % 2) + 0.06f * sin(t * 0.08f + i)) * wide, b = (-0.55f + 0.37f * i) * wide; m.sprite(SMOKE, false, x + sx * a + ux * b - fx * 0.02f, y + uy * b, z + sz * a + uz * b, (0.36f + 0.08f * (i % 3)) * fill, i * 1.3f, alpha(SLATE, 0.45f * fill)); }
        m.halo(x + sx * 0.4f, y, z + sz * 0.4f, 0.8f, 2.6f, alpha(SILVER, 0.30f * fill));
        // it rings once: a curved blow of moonlight runs out from the hollow side and pushes them off
        float e = (t - 12) / 12; if (e > 0 && e < 1) {
            for (int pass = 0; pass < 2; pass++) {                                     // a leaning wall of moonlight, dark blue behind, pale at its lip
                float d = 3.0f * ease(e), left = 1 - smooth((e - 0.35f) / 0.65f), r = 1.0f + d, tallest = 1.9f - 0.7f * e;
                for (int i = 0; i <= 12; i++) { float g = -1.2f + 2.4f * i / 12, end = smooth((1.2f - Math.abs(g)) * 1.6f), c = cos(g), s = sin(g); for (int j = 0; j < 4; j++) { float b = j / 3f, rr = r + 0.45f * b * b - (1 - end) * 0.5f, H = 0.10f + b * tallest * (0.35f + 0.65f * end) * (1 + 0.08f * sin(i * 1.9f)); m.node(s * rr, H, c * rr + 0.3f, pass == 0 ? 0.5f : i * 0.4f, pass == 0 ? 0.5f : j * 0.3f - e, alpha(pass == 0 ? j == 3 ? SILVER : SLATE : PALE, left * end * (j == 0 ? 0.25f : j == 1 ? 0.75f : j == 2 ? 1 : 0.55f))); } }
                m.net(pass == 0 ? SOFT : MILKY, pass == 1, 4);
            }
            sparks(m, m.some(14, 7), 31, x, y, z, 0, 0.1f, 0.9f, 2.8f, e, OLD, CREAM);
        }
        dust(m, m.some(9, 5), 33, 0, 1.4f, 0.6f, 2.0f, 0.55f, (t - 11.5f) / 15, DUST);
        // gold dust runs off the metal while it slides, and when it goes
        float slip = Math.max(span(t, 1, 3, 9, 13), smooth((t - 40) / 3) * (1 - out));
        for (int i = 0, n = m.some(10, 5); i < n && slip > 0; i++) { float g = frac(t * 0.09f + rnd(i, 1)), b = -1.1f + 2.2f * rnd(i, 2); m.sprite(SPARK, true, x + 0.3f + 1.5f * g, y + b * (1 - 0.3f * g) - 0.5f * g * g, z - 0.2f, 0.17f * (1 - g) + 0.04f, i, alpha(i % 2 == 0 ? GOLD : CREAM, slip * sin(PI * g))); }
    }

    // ------------------------------------------------------------------ Between Two Lights
    /** How far she has come: the picture is drawn in her own moving frame. */
    private static float gone(float t) { float f = 1 - clamp((t - 7.5f) / 9); return 12 * (1 - f * f); }

    private static final float[] pane = new float[90], ROWS = {0, 0.38f, 0.72f, 0.88f, 0.965f, 1};
    /** A gold gate with the sun on it, a silver gate with the moon on it, one behind the other. She goes through both; day runs behind her on one side, night on the other, and the gates clap together. */
    private static void gates(MagicMesh m, float t) {
        if (t <= 0 || t >= 36) return;
        float run = gone(t), clap = (float) Math.pow(clamp((t - 16.5f) / 4.5f), 2.4f), out = smooth((t - 25) / 9), hit = t < 21 ? 0 : 1 - smooth((t - 21) / 7);
        for (int i = 0; i < 2; i++) {
            float up = ease((t - 1.6f * i) / 4.5f), home = i == 0 ? 2.6f : 9.6f, z = mix(home, i == 0 ? 6.0f : 6.42f, clap) - run, pass = clamp(1 - Math.abs(run - home) / 2.2f) * (t < 20 ? 1 : 0); if (up <= 0.02f) continue;
            turn(0, 0, 0); hot = 0.30f * pass + 0.55f * hit + 0.5f * out; light = i == 0 ? CREAM : PALE; floor = 0.01f; seen = 1; wide = 1.12f; show(m, i == 0 ? EclipseAModels.SUNGATE : EclipseAModels.MOONGATE, 0, -5.9f * (1 - up) - 6.2f * out, z, 1.02f);
            // the sheet of light that hangs in it: noon in one, midnight in the other; it bulges where she goes through
            float on = smooth((t - 3 - 1.6f * i) / 3) * (1 - out) * (1 - 0.3f * clap), h = i == 0 ? 3.95f : 4.2f;
            for (int j = 0; j <= 5; j++) for (int k = 0; k <= 4; k++) {
                float a = -1 + k / 2f, b = ROWS[j], arch = b > 0.7f ? (float) Math.sqrt(Math.max(0, 1 - Math.pow((b - 0.7f) / 0.3f, 2))) : 1, swell = pass * 0.9f * (float) Math.exp(-3 * a * a - 8 * (b - 0.3f) * (b - 0.3f));
                pane[(j * 5 + k) * 3] = a * 1.16f * Math.max(0.03f, arch); pane[(j * 5 + k) * 3 + 1] = 0.05f + b * h * Math.min(1, up); pane[(j * 5 + k) * 3 + 2] = z + swell + 0.05f * sin(t * 0.3f + a * 3 + b * 6);
            }
            for (int coat = 0; coat < 2; coat++) {
                for (int j = 0; j <= 5; j++) for (int k = 0; k <= 4; k++) {
                    int o = (j * 5 + k) * 3, col = i == 1 ? coat == 0 ? blend(0xFF2C3F8C, 0xFF0B1030, j / 5f) : SILVER : coat == 0 ? blend(EMBER, 0xFFFFD27A, smooth(j / 3.5f)) : CREAM; float rise = i == 0 ? 1 - Math.abs(j / 5f - 0.45f) : 1;
                    m.node(pane[o], pane[o + 1], pane[o + 2], coat == 0 ? 0.5f : k * 0.25f, coat == 0 ? 0.5f : j * 0.30f - t * 0.02f, alpha(col, on * (coat == 0 ? 0.90f : i == 0 ? 0.40f * rise : 0.30f)));
                }
                m.net(coat == 0 ? SOFT : MILKY, coat == 1, 5);
            }
            if (i == 1) for (int k = 0, n = m.some(9, 5); k < n; k++) m.sprite(SPARK, true, (rnd(k, 1) - 0.5f) * 1.8f, 0.5f + 3.1f * rnd(k, 2), z - 0.08f, 0.10f + 0.12f * rnd(k, 3), k, alpha(WHITE, on * (0.55f + 0.45f * sin(t * 0.5f + k * 2)))); 
            else { m.light(0, 1.9f, z - 0.06f, 0.55f, CREAM, 0.8f * on); }
            if (i == 0) { m.halo(0, 4.92f - 6.2f * out, z, 0.4f, 1.6f, alpha(FIRE, 0.7f * up * (1 - out))); } else m.halo(0, 5.2f - 6.2f * out, z, 0.4f, 1.4f, alpha(SILVER, 0.55f * up * (1 - out)));
        }
        // day on her left, night on her right: two broad scarves of light that lie in the air where she went
        float on = smooth((t - 7.5f) / 2) * (1 - smooth((t - 20) / 9)), back = 12.2f * smooth((t - 18) / 11);
        if (on > 0.02f && run > 0.3f) for (int side = -1; side <= 1; side += 2) for (int pass = 0; pass < 2; pass++) for (int lane = 0; lane < 2; lane++) {
            final int n = 12;
            for (int i = 0; i <= n; i++) { float f = i / (float) n, z = mix(Math.min(back, run), run, f), x = side * (0.55f + 0.32f * lane + 0.22f * sin(z * 0.8f + lane * 2 + t * 0.05f)), y = 0.75f + 0.85f * lane + 0.20f * sin(z * 1.1f - t * 0.12f + side + lane); m.point(x, y, z - run, (pass == 0 ? 0.60f : 0.36f) * (0.35f + 0.65f * sin(PI * Math.min(1, f * 1.0f + 0.06f))), alpha(side > 0 ? pass == 0 ? EMBER : lane == 0 ? GOLD : CREAM : pass == 0 ? 0xFF1A2460 : lane == 0 ? 0xFF6E86D8 : SILVER, on * smooth(f * 5) * (pass == 0 ? 0.72f : 0.9f))); }
            m.ribbon(pass == 0 ? RIBBON : MILKY, pass == 1, 2.2f, -t * 0.06f);
        }
        for (int i = 0, n = m.some(16, 8); i < n && on > 0; i++) { float z = run * rnd(i, 4), side = i % 2 == 0 ? 1 : -1; m.sprite(SPARK, true, side * (0.5f + 0.8f * rnd(i, 5)), 0.4f + 1.9f * rnd(i, 6) + 0.02f * t, z - run, 0.10f + 0.16f * rnd(i, 7), i, alpha(side > 0 ? GOLD : PALE, on * (0.5f + 0.5f * sin(t * 0.7f + i)))); }
        // they clap: a seam of dawn between the two lights
        float e = t - 21; if (e < 0) return;
        float z = 6.2f - run; m.sprite(SOFT, true, 0, 2.2f, z, 3.6f, 0, alpha(FIRE, 0.6f * hit)); 
        for (int i = 0; i < 9; i++) { float a = TAU * i / 9 + 0.2f, far = (1.6f + 1.6f * rnd(i, 8)) * ease(e / 6); m.streak(STREAK, true, cos(a) * 1.0f, 2.2f + sin(a) * 1.7f, z, cos(a) * far, sin(a) * far, 0, 0.30f * hit, alpha(i % 2 == 0 ? FIRE : 0xFF6E86D8, hit), alpha(i % 2 == 0 ? CREAM : PALE, hit)); }
        sparks(m, m.some(18, 9), 41, 0, 2.2f, z, 0, 0.3f, 0, 3.6f, e / 14, EMBER, CREAM); dust(m, m.some(8, 4), 43, 0, z, 1.0f, 1.8f, 0.6f, e / 14, DUST);
    }

    // ------------------------------------------------------------------ Corona Lash
    /** Where the head of the sceptre is while she draws back, strikes and sweeps: tick, x, y, z, and the way it points (yaw, pitch). */
    private static final float[] HEAD = {0, -0.65f, 1.95f, 0.62f, 0, 1.2f, 8, -0.66f, 2.12f, 0.58f, -0.2f, 1.1f, 10, -0.62f, 2.15f, 0.55f, -0.2f, 1.1f, 14, -0.78f, 2.0f, 1.12f, 0, 0.65f, 21, 0, 1.95f, 1.22f, 0.3f, 0.6f, 29, 0, 1.92f, 1.2f, 0.3f, 0.6f, 39, -0.65f, 1.95f, 0.62f, 0, 1.2f, 60, -0.65f, 1.95f, 0.62f, 0, 1.2f};
    private static final float[] h = new float[5];
    private static void head(float t) { int i = 0; while (i < HEAD.length - 12 && t >= HEAD[i + 6]) i += 6; float f = clamp((t - HEAD[i]) / (HEAD[i + 6] - HEAD[i])); f = i == 12 ? (float) Math.pow(f, 2.4) : smooth(f); for (int k = 0; k < 5; k++) h[k] = mix(HEAD[i + 1 + k], HEAD[i + 7 + k], f); }

    /** A point of the lash, {@code s} 0 at the sceptre and 1 at its tip: a prominence, an arch that leaves the ground, leans over and comes down; the tip lags behind the hand and cracks round. */
    private static void whip(float t, float s, float side) {
        float cast = clamp((t - 9.5f) / 4.5f), lag = clamp((t - 10 - 2.6f * s) / 3.2f), sweep = mix(-0.60f, 0.62f, smooth((t - 14.5f - 2.0f * s) / 8)), far = 9.6f * smooth(cast) * (1 - 0.10f * smooth((t - 24) / 10)), a = mix(-0.9f, sweep, smooth(lag)) * (0.25f + 0.75f * s), r = far * (s - 0.10f * sin(PI * s)), arch = (1 + 2.9f * smooth(cast)) * sin(PI * (float) Math.pow(s, 0.85f)) + 1.1f * smooth((t - 22) / 14) * sin(PI * s), curl = (1 - smooth(cast)) * 2.4f * s;
        float wave = 0.32f * sin(s * 9 - t * 0.55f) * sin(PI * s);
        p[0] = h[0] + sin(a) * r + wave * 0.8f + side * cos(a); p[1] = Math.max(0.12f, h[1] * (1 - s) + arch + curl + wave * 0.5f + 0.12f * s); p[2] = h[2] * (1 - s) + cos(a) * r - curl * 0.7f + s * 0.5f + side * sin(a);
    }
    /** The head of the sceptre opens like a flower of gold blades. A long loop of solar fire whips out of it, arches high over the ground, cracks down and is dragged across the cone; where its tip went the ground glows. */
    private static void lash(MagicMesh m, float t) {
        if (t <= 0 || t >= 42) return;
        head(t); float open = ease((t - 1) / 8) * (1 - smooth((t - 32) / 7)), size = smooth(t / 4) * (1 - smooth((t - 35) / 6)), dx = sin(h[3]) * cos(h[4]), dy = sin(h[4]), dz = cos(h[3]) * cos(h[4]), glow = smooth((t - 3) / 6) * (1 - smooth((t - 30) / 8));
        // eight blades round a molten heart
        for (int i = 0; i < 8; i++) {
            float g = TAU * i / 8 + 0.03f * t, tilt = 0.16f + (0.78f + 0.12f * (i % 2)) * open; turn(h[3], h[4], g); float rx = ux, ry = uy, rz = uz, c = cos(tilt), s = sin(tilt);
            // the blade's own up lies between the way the sceptre points and the way out; its inside looks to the axis
            float ax = fx, ay = fy, az = fz; ux = ax * c + rx * s; uy = ay * c + ry * s; uz = az * c + rz * s; fx = ax * s - rx * c; fy = ay * s - ry * c; fz = az * s - rz * c; sx = uy * fz - uz * fy; sy = uz * fx - ux * fz; sz = ux * fy - uy * fx;
            bend = 0.75f * open; hot = 0.25f * glow; light = GOLD; show(m, EclipseAModels.BLADE, h[0] + rx * 0.10f, h[1] + ry * 0.10f, h[2] + rz * 0.10f, size * 0.66f);
        }
        turn(h[3], h[4], t * 0.1f); hot = 0.3f * glow; light = CREAM; show(m, EclipseAModels.EMBER, h[0] + dx * 0.25f, h[1] + dy * 0.25f, h[2] + dz * 0.25f, size * (0.52f + 0.26f * glow));
        m.halo(h[0] + dx * 0.3f, h[1] + dy * 0.3f, h[2] + dz * 0.3f, 0.3f, 1.5f, alpha(FIRE, 0.8f * glow * size));
        for (int i = 0, n = m.some(7, 4); i < n && t < 14; i++) { float g = frac(t * 0.11f + rnd(i, 1)), a = i * 2.4f, r = 1.6f * (1 - g); m.streak(LICK, true, h[0] + cos(a) * r, h[1] + sin(a) * r * 0.8f, h[2] + sin(a * 1.7f) * r, -cos(a) * 0.45f, -sin(a) * 0.36f, -sin(a * 1.7f) * 0.45f, 0.13f, 0, alpha(FIRE, 0.9f * glow * sin(PI * g))); }
        // the lash itself: a dark red body, fire, a bright core, two loose threads of plasma beside it
        float on = smooth((t - 9) / 2) * (1 - smooth((t - 32) / 9)), eaten = smooth((t - 28) / 12);
        if (on > 0.02f) for (int k = 0; k < 6; k++) {
            boolean thread = k >= 4; final int n = 22; float w0 = k == 0 ? 0.95f : k == 1 ? 0.78f : k == 2 ? 0.52f : k == 3 ? 0.15f : 0.10f;
            for (int i = 0; i <= n; i++) {
                float s = i / (float) n, off = thread ? (k == 4 ? 1 : -1) * (0.38f + 0.14f * sin(s * 11 + t * 0.3f + k)) * sin(PI * s) : 0; whip(t, s, off);
                float torn = 1 - smooth((eaten * 1.7f - 0.35f - 0.5f * Math.abs(s - 0.5f) + 0.22f * sin(s * 17 + k)) * 2.6f), fat = (0.45f + 0.75f * sin(PI * Math.min(1, s * 1.05f))) * (1 + 0.20f * sin(s * 14 - t * 0.9f)) * (s > 0.93f ? 0.7f : 1);
                if (thread) p[1] += 0.45f * sin(PI * s) * (k == 4 ? 1 : -0.4f);
                m.point(p[0], p[1], p[2], w0 * fat, alpha(k == 0 ? BLOOD : k == 1 ? EMBER : k == 2 ? FIRE : k == 3 ? CREAM : GOLD, on * torn * (k == 0 ? 0.80f : k == 1 ? 0.95f : k == 2 ? 0.62f : 0.8f)));
            }
            m.ribbon(k < 2 ? SMOKE : k == 2 ? FLAME : k == 3 ? RIBBON : STREAK, k > 1, k < 2 ? 3 : 4, -t * (0.10f + 0.03f * k));
        }
        // tongues that lick off the top of the arch and fall back
        for (int i = 0, n = m.some(16, 8); i < n && on > 0.02f; i++) { float g = frac(t * 0.08f + rnd(i, 7)), s = 0.12f + 0.8f * rnd(i, 8); whip(t, s, 0); float a = i * 2.4f, o = 0.3f + 1.0f * g; m.streak(LICK, true, p[0] + cos(a) * 0.35f * g, p[1] + 0.25f, p[2] + sin(a) * 0.35f * g, cos(a) * o * 0.7f, o * (1.1f - g), sin(a) * o * 0.7f, 0.24f * (1 - 0.6f * g), alpha(EMBER, on * sin(PI * g)), alpha(GOLD, on * sin(PI * g))); }
        // the scorched line: burnt earth, a molten seam in it, small flames
        float e = t - 14; if (e < 0) return;
        float left = 1 - smooth((t - 31) / 10), done = clamp((t - 16.2f) / 8.2f); 
        for (int pass = 0; pass < 3; pass++) { for (int i = 0; i <= 14; i++) { float f = i / 14f, a = mix(-0.60f, 0.62f, smooth(f * done)), r = 9.9f; float lit = 1 - smooth((t - 20 - 6 * f) / 13); m.point(sin(a) * r, 0.05f + 0.01f * pass, cos(a) * r, (pass == 0 ? 0.85f : pass == 1 ? 0.50f : 0.22f) * (0.65f + 0.35f * sin(i * 2.1f)) * smooth((1.02f - f) * 9 + 0.2f), alpha(coat(pass, SOOT, EMBER, CREAM), left * (pass == 0 ? 0.9f : lit))); } m.blade(pass == 0 ? SMOKE : FLAME, pass > 0, 5, 0, 0, 0, 1); }
        for (int i = 0, n = m.some(13, 7); i < n; i++) { float f = (i + 0.5f) / n, born = 16.2f + 8.2f * f * 0.8f, g = clamp((t - born) / 3) * (1 - smooth((t - born - 8) / 9)); if (g <= 0) continue; float a = mix(-0.60f, 0.62f, smooth(f)), tall = (0.7f + 0.8f * rnd(i, 3)) * g * (0.85f + 0.15f * sin(t * 0.9f + i * 2)); m.streak(LICK, false, sin(a) * 9.9f, 0, cos(a) * 9.9f, 0.12f * sin(t * 0.3f + i), tall * 1.15f, 0, 0.34f, alpha(EMBER, g), alpha(BLOOD, 0.8f * g)); m.streak(LICK, true, sin(a) * 9.9f, 0, cos(a) * 9.9f, 0.12f * sin(t * 0.3f + i), tall, 0, 0.26f, alpha(GOLD, g), alpha(FIRE, g)); }
        whip(t, 1, 0); float snap = 1 - smooth(e / 5); m.sprite(SPARK, true, p[0], p[1] + 0.4f, p[2], 2.6f * snap, 0.3f, alpha(CREAM, snap)); m.sprite(SOFT, true, p[0], p[1] + 0.4f, p[2], 2.4f, 0, alpha(FIRE, 0.6f * snap)); sparks(m, m.some(20, 10), 51, sin(-0.55f) * 9.6f, 0.4f, cos(0.55f) * 9.6f, 0.4f, 0.9f, 0.2f, 3.6f, e / 18, EMBER, CREAM);
    }

    // ------------------------------------------------------------------ Black Noon
    /** The burning black sun comes up over her, the light sinks, for a moment all is grey. Then its crown flares, a low bank of darkness with a gold edge rolls outward, and the sun itself shuts like an eye. */
    private static void noon(MagicMesh m, float t) {
        if (t <= 0 || t >= 56) return;
        float up = smooth((t - 1) / 14), shut = smooth((t - 41) / 9), y = mix(2.3f, 5.3f, up), z = mix(-0.9f, 0, up), flare = t < 22 ? 0 : (float) Math.exp(-(t - 22) * 0.13f), grey = span(t, 12, 20, 24, 40), R = mix(0.45f, 1.55f, up) * smooth(t / 4), dim = 1 - 0.55f * span(t, 14, 19, 21, 22.5f);
        // the light sinks: soft grey veils, so big that no edge of them is seen
        m.sprite(SOFT, false, 0, 5.4f, 0, 5.3f, 0, alpha(0xFF1C1C24, 0.62f * grey));      // it ends above the ground, so no cut line shows
        m.sign(SOFT, false, 0, 0.03f, 0, 0, 1, 0, 14, 0, alpha(0xFF0C0C14, 0.72f * grey));
        if (shut < 1) {
            m.halo(0, y, z, 1.5f, R * 4.4f, alpha(EMBER, 0.55f * dim * (1 - shut))); m.halo(0, y, z, 1.0f, R * 2.7f, alpha(GOLD, (0.55f + 0.4f * flare) * dim * (1 - shut)));
            float dx = m.eye(0), dy = m.eye(1) - y, dz = m.eye(2) - z, flat = (float) Math.sqrt(dx * dx + dz * dz), yaw = (float) Math.atan2(dx, dz), pitch = (float) Math.atan2(dy, flat), lid = 1 - 0.97f * shut;
            for (int part = 0; part < 4; part++) {                                                       // the ball, then three crowns of rays that breathe one after the other and turn slowly
                turn(yaw, pitch, 0); tall = lid; float beat = part == 0 ? 1 : 1 + 0.06f * sin(t * 0.45f + part * 2.1f) + (part == 1 ? 0.16f : 0.08f) * flare; float spin = part == 0 ? 0 : (part == 2 ? -0.010f : 0.007f) * t;
                float c = cos(spin), s = sin(spin), X = sx, Y = sy, Q = sz; sx = X * c + ux * s; sy = Y * c + uy * s; sz = Q * c + uz * s; ux = ux * c - X * s; uy = uy * c - Y * s; uz = uz * c - Q * s;
                if (part > 0) { light = CREAM; hot = 0.45f * flare; dark = 1 - dim; } show(m, EclipseAModels.BLACKSUN, 0, y, z, R * beat * (part == 0 ? 1 : 0.99f), part); dark = 0;
            }
            // fire that streams off the edge between the rays
            m.facing(0, y, z, at2);
            for (int i = 0, n = m.some(16, 8); i < n; i++) { float a = TAU * i / n + 0.012f * t, g = frac(t * 0.05f + rnd(i, 2)), r = R * (0.98f + 0.55f * g), c = cos(a), s = sin(a) * lid, l = R * (0.55f + 0.5f * rnd(i, 3)) * (1 + flare); float X = at2[3] * c + at2[6] * s, Y = at2[4] * c + at2[7] * s, Q = at2[5] * c + at2[8] * s; m.streak(LICK, true, X * r, y + Y * r, z + Q * r, X * l, Y * l, Q * l, R * 0.20f, alpha(GOLD, 0.9f * dim * sin(PI * g) * (1 - shut)), alpha(EMBER, 0.7f * dim * sin(PI * g) * (1 - shut))); }
        }
        // thin dark threads are drawn up out of the ground into the sun while it rises
        float draw = span(t, 4, 9, 17, 22);
        for (int i = 0, n = m.some(8, 4); i < n && draw > 0; i++) { float a = TAU * i / n + 0.5f, g = frac(t * 0.045f + rnd(i, 5)), r0 = 4.2f + 2 * rnd(i, 6); for (int j = 0; j <= 6; j++) { float f = clamp(g * 1.4f - 0.4f + 0.4f * j / 6f), r = r0 * (1 - f) * (1 - f) + 0.4f; m.point(cos(a + 0.7f * f) * r, 0.1f + (y - 1) * f * f, sin(a + 0.7f * f) * r, 0.20f * sin(PI * j / 6f) + 0.02f, alpha(i % 3 == 0 ? OLD : INK, 0.85f * draw * sin(PI * g))); } m.ribbon(RIBBON, false, 1, 0); }
        float e = t - 21.5f; if (e <= 0) return;
        // the bank: a rolling wall of dark whose crest curls over like a lid, gold along the crest
        float run = ease(e / 15), r = 1.9f + 6.2f * run, left = smooth(e / 3) * (1 - smooth((t - 34) / 11)), high = (1.55f - 0.45f * run) * (1 - 0.5f * smooth((t - 33) / 12)); int n = 2 * m.some(17, 9);
        for (int i = 0; i <= n; i++) {
            float a = TAU * i / n, k = 1 + 0.09f * sin(a * 4 + e * 0.12f) + 0.05f * sin(a * 7 - 1), c = cos(a), s = sin(a), H = high * k;
            for (int j = 0; j <= 5; j++) { float rr = r + (j == 0 ? -1.9f : j == 1 ? -0.95f : j == 2 ? -0.15f : j == 3 ? 0.32f : j == 4 ? 0.40f : 0.12f) * (0.8f + 0.2f * k), yy = (j == 0 ? 0.04f : j == 1 ? 0.40f : j == 2 ? 0.92f : j == 3 ? 0.95f : j == 4 ? 0.62f : 0.05f) * H; m.node(c * rr, yy, s * rr, 0.5f, 0.5f, alpha(j == 0 ? NIGHT : INK, left * (j == 0 ? 0 : j == 1 ? 0.75f : 1))); }
        }
        m.net(SOFT, false, 6);
        for (int i = 0; i <= n; i++) { float a = TAU * i / n, k = 1 + 0.09f * sin(a * 4 + e * 0.12f) + 0.05f * sin(a * 7 - 1); for (int j = 0; j <= 3; j++) { float g = 0.25f + 0.85f * j, rr = r - 0.35f + 0.85f * cos(g), yy = (0.42f + 0.62f * sin(g)) * high * k; m.node(cos(a) * rr, Math.max(0.05f, yy), sin(a) * rr, 7f * i / n, j * 0.30f + e * 0.05f, alpha(j == 1 ? 0xFF7A3C1A : j == 2 ? 0xFF4A3A78 : SOOT, left * (j == 0 || j == 3 ? 0.25f : 0.80f))); } }
        m.net(SMOKE, true, 4);                                                                        // it rolls: dull fire and violet turn over in the dark
        for (int pass = 0; pass < 2; pass++) { for (int i = 0; i <= n; i++) { float a = TAU * i / n, k = 1 + 0.09f * sin(a * 4 + e * 0.12f) + 0.05f * sin(a * 7 - 1), rr = r + 0.34f * (0.8f + 0.2f * k); m.point(cos(a) * rr, 0.97f * high * k, sin(a) * rr, (pass == 0 ? 0.20f : 0.085f) * (0.55f + 0.45f * sin(i * 1.1f + e * 0.3f)), alpha(pass == 0 ? OLD : GOLD, left * (0.35f + 0.65f * smooth(0.5f + sin(a * 4 + e * 0.1f))))); } m.ribbon(RIBBON, true, 12, -e * 0.05f); }
        for (int i = 0, k = m.some(20, 10); i < k; i++) { float a = TAU * (i + 0.4f * rnd(i, 7)) / k, rr = r + (i % 2 == 0 ? 0.75f : -0.7f - 1.1f * rnd(i, 8)), s = (0.65f + 0.5f * rnd(i, 9)) * (0.6f + 0.6f * run); m.sprite(SOFT, false, cos(a) * rr, s * 0.7f + 0.1f, sin(a) * rr, s * 2.1f, 0, alpha(INK, 0.55f * left)); if (i % 2 == 0) m.sprite(SPARK, true, cos(a) * (r + 0.4f), high * 0.9f + 0.9f * frac(e * 0.06f + rnd(i, 11)), sin(a) * (r + 0.4f), 0.22f, i, alpha(GOLD, left * (1 - frac(e * 0.06f + rnd(i, 11))))); }
        float flash = 1 - smooth(e / 4); m.sprite(SPARK, true, 0, y, z, 4.6f * flash, 0, alpha(CREAM, 0.7f * flash));
    }
    private static final float[] at2 = new float[10];
    /** How far the next thing has lost its light, 0 to 1. */
    private static float dark;

    // ------------------------------------------------------------------ Shard Rosary
    private static final float[] FOES = {-3.2f, 0, 10.5f, 0.4f, 0, 13, 3.6f, 0, 10, 0.9f, 0, 8};
    private static final int BEADS = 12;
    /** Where the rosary hangs from her raised left hand. */
    private static final float HX = 1.28f, HY = 2.68f, HZ = 0.62f;
    /** A place on the loop, {@code u} 0..1 from the hand round and back, while {@code n} beads are still on it. */
    private static void loop(float t, float u, float size) { float a = TAU * u, swing = 0.10f * sin(t * 0.22f); p[0] = HX + sin(a) * 0.86f * size * (1 - 0.18f * cos(a)) + swing * (1 - cos(a)); p[1] = HY - 0.84f * size * (1 - cos(a)); p[2] = HZ + 0.22f * sin(a * 2) * size + 0.05f * sin(a + t * 0.1f); }
    /** A long rosary of cut dark crystals on a gold cord hangs from her left hand, a moon at its end. One bead after another slips off, lines up before her, grows and darts to its foe, where it splinters in gold. */
    private static void rosary(MagicMesh m, float t) {
        if (t <= 0 || t >= 50) return;
        float out = smooth((t - 36) / 11), in = smooth(t / 3) * (1 - out), size = 1 - 0.30f * smooth((t - 9) / 18); int spent = 0; for (int i = 0; i < 8; i++) if (t > 8.5f + 2 * i) spent++;
        // the cord, and the beads that are still on it
        for (int pass = 0; pass < 2; pass++) { for (int i = 0; i <= 20; i++) { loop(t, i / 20f, size); float drawn = smooth(t * 5 - i); m.point(p[0], p[1], p[2], pass == 0 ? 0.050f : 0.024f, alpha(pass == 0 ? OLD : CREAM, in * drawn)); } m.ribbon(RIBBON, pass == 1, 6, t * 0.02f); }
        for (int i = 0; i < BEADS; i++) {
            if (i >= BEADS - spent) continue;
            float u = (i + 1) / (BEADS + 1f), grow = ease((t - 0.35f * i) / 3); loop(t, u + 0.012f, size); float x = p[0], y = p[1], z = p[2]; loop(t, u - 0.012f, size); float dx = x - p[0], dy = y - p[1], dz = z - p[2];
            lay(dx, dy, dz, t * 0.05f + i); hot = 0.35f * (float) Math.pow(0.5f + 0.5f * sin(t * 0.35f - i * 0.9f), 8); light = GOLD; loop(t, u, size); show(m, EclipseAModels.BEAD, p[0], p[1], p[2], 0.70f * grow * (1 - out));
        }
        loop(t, 0.5f, size); turn(0.35f + 0.25f * sin(t * 0.13f), 0, 0.10f * sin(t * 0.22f)); show(m, EclipseAModels.PENDANT, p[0], p[1] - 0.10f, p[2], 0.62f * ease((t - 2) / 4) * (1 - out)); m.halo(p[0], p[1] - 0.55f, p[2], 0.3f, 0.8f, alpha(SILVER, 0.5f * in));
        int foes = m.places > 0 ? m.places : 4; float[] foe = m.places > 0 ? m.place : FOES;
        for (int i = 0; i < 8; i++) {
            int shot = i / 2; boolean small = i % 2 == 1; int f = (shot % foes) * 3; float land = 16 + 4 * shot + (small ? 1.3f : 0), off = 8.5f + 2 * i - (small ? 1.6f : 0), wait = Math.min(off + 3.2f, land - 3.4f), s = small ? 0.62f : 1.25f;
            float X = foe[f] + (small ? 0.25f : 0), Y = foe[f + 1] + (small ? 1.5f : 1.15f), Z = foe[f + 2], lx = 0.1f + (shot - 1.5f) * 0.62f + (small ? 0.25f : 0), ly = small ? 2.95f : 2.55f, lz = 1.7f; loop(off, 0.92f, size); float px = p[0], py = p[1], pz = p[2];
            if (t < off) continue;
            if (t < land) {
                float go = clamp((t - wait) / (land - wait)); go = go * go * (1.6f - 0.6f * go); float slip = smooth((t - off) / Math.max(1, wait - off)), bx = mix(mix(px, lx, slip), X, go), by = mix(mix(py, ly, slip) + 0.35f * sin(PI * slip), Y, go) + 0.5f * sin(PI * go), bz = mix(mix(pz, lz, slip), Z, go), dx = X - lx, dy = Y - ly, dz = Z - lz, l = len(dx, dy, dz);
                lay(mix(0, dx / l, slip), mix(1, dy / l, slip), mix(0, dz / l, slip), t * (0.1f + 0.7f * go) + i); hot = 0.30f * smooth((t - wait + 2) / 2); light = GOLD; show(m, EclipseAModels.BEAD, bx, by, bz, mix(0.6f, s, slip));
                float ready = smooth((t - wait + 2.2f) / 2); m.halo(bx, by, bz, 0.2f, 0.75f * s, alpha(FIRE, 0.55f * ready)); m.sprite(SPARK, true, bx, by, bz, 0.8f * s * ready * (1 - go), t * 0.1f, alpha(CREAM, ready * (1 - go)));
                if (go > 0.02f) for (int pass = 0; pass < 3; pass++) { float len = Math.min(3.6f, l * go); for (int j = 0; j <= 4; j++) { float b = len * (1 - j / 4f), k = j / 4f; m.point(bx - dx / l * b, by - dy / l * b, bz - dz / l * b, s * (pass == 0 ? 0.36f : pass == 1 ? 0.22f : 0.08f) * (0.1f + 0.9f * k), alpha(coat(pass, 0xFF1A1440, FIRE, CREAM), k * (pass == 0 ? 0.85f : 0.95f))); } m.ribbon(pass == 0 ? RIBBON : pass == 1 ? FLAME : STREAK, pass > 0, 1, -t * 0.2f); }
                continue;
            }
            float e = (t - land) / (small ? 9 : 13); if (e >= 1) continue;
            float left = 1 - e; m.sprite(SPARK, true, X, Y, Z, (small ? 1.2f : 2.2f) * (float) Math.pow(left, 2.5), i, alpha(CREAM, left)); m.sprite(SOFT, true, X, Y, Z, small ? 0.8f : 1.5f, 0, alpha(FIRE, 0.7f * left * left));
            for (int j = 0, n = small ? 3 : 8; j < n; j++) { float a = j * 2.4f + i, k = 0.5f + 0.5f * rnd(j, i), r = 1.7f * k * ease(e); turn(a + e * 6, e * 9 * k, j); light = GOLD; hot = 0.6f * left * left; show(m, EclipseAModels.SPLINTER, X + cos(a) * r, Math.max(0.08f, Y + (1.6f * rnd(j, i + 9) - 0.4f) * ease(e) - 2.2f * e * e), Z + sin(a) * r, (small ? 0.6f : 1.05f) * k * (1 - smooth((e - 0.6f) / 0.4f)) + 0.02f); }
            sparks(m, m.some(small ? 4 : 9, 3), 61 + i, X, Y, Z, 0, 0.2f, 0.2f, 2.2f, e, OLD, CREAM);
        }
    }
    /** Lays the next thing with its own y axis along a direction, turned round it. */
    private static void lay(float dx, float dy, float dz, float roll) {
        float l = Math.max(1e-5f, len(dx, dy, dz)); dx /= l; dy /= l; dz /= l; turn(0, 0, 0); ux = dx; uy = dy; uz = dz; float ax = dz, ay = 0, az = -dx; l = len(ax, 0, az); if (l < 1e-3f) { ax = 1; az = 0; l = 1; } ax /= l; az /= l;
        float bx = ay * dz - az * dy, by = az * dx - ax * dz, bz = ax * dy - ay * dx, c = cos(roll), s = sin(roll); sx = ax * c + bx * s; sy = by * s; sz = az * c + bz * s; fx = sy * uz - sz * uy; fy = sz * ux - sx * uz; fz = sx * uy - sy * ux;
    }

    // ------------------------------------------------------------------ Tide Tug
    /** How high the sea stands at a distance from the middle. */
    private static float sea(float t, float a, float r, float heap) { return 0.10f + 0.13f * sin(r * 2.2f + t * 0.42f + 0.6f * sin(a * 3)) * smooth(r) + 2.0f * heap * (float) Math.exp(-r * r / (2.2f + 1.2f * heap)); }
    /** Ebb: a low silver night sea lies round the spot, a pale moon mask on a gold staff rises out of its middle and draws the water. It runs inward in long folds with shells and driftwood, and heaps up round the staff. */
    private static void tide(MagicMesh m, float t) {
        if (t <= 0 || t >= 56) return;
        final float Z = 8; float on = smooth(t / 5) * (1 - smooth((t - 45) / 10)), heap = smooth((t - 13) / 9) * (1 - smooth((t - 33) / 14)), ebb = smooth((t - 12) / 20), edge = 7.0f * ease(t / 7) - 2.9f * ebb, sink = smooth((t - 44) / 11);
        int n = 2 * m.some(12, 8);
        for (int k = 0; k < 6; k++) { for (int side = 0; side < 2; side++) {
            for (int i = 0; i <= n; i++) {
                int row = k + side; float a = TAU * i / n, f = row / 6f, ragged = 1 + (row == 6 ? 0.035f * sin(a * 3 + t * 0.1f) + 0.03f * sin(a * 5 + 1) : 0), r = edge * (float) Math.pow(f, 0.85f) * ragged, lit = 0.80f + 0.5f * clamp(sea(t, a, r, heap) * 0.45f);
                float u = 0.005f + 0.24f * Math.abs(2 * frac(i / 12f + 0.31f * f * f + 0.004f * t) - 1), v = 0.628f + 0.125f * frac(t * 0.03f) + 0.115f * f;
                m.node(cos(a) * r, row == 6 ? 0.03f : Math.max(0.05f, sea(t, a, r, heap)) * (1 - 0.8f * sink), Z + sin(a) * r, u, Math.min(0.873f, v), shade(WHITE, lit, on * (row == 6 ? 0.0f : 1)));
            }
            }
            m.net(KIT, false, n + 1);
        }
        // long folds that run in to the staff, each with a silver lip
        for (int k = 0; k < 4; k++) {
            float g = frac((t - 3) * 0.052f + k * 0.25f), r = 0.7f + (edge - 0.9f) * (1 - g), up = on * sin(PI * Math.min(1, g * 1.15f)) * smooth((t - 6) / 5) * (1 - smooth((t - 36) / 8)), H = (0.34f + 0.75f * g * smooth((t - 10) / 8)) * up; if (up < 0.03f) continue;
            int l = m.some(12, 7); float a0 = k * 2.1f + 0.15f * g, span = 3.9f;
            for (int i = 0; i <= l; i++) { float f = i / (float) l, a = a0 + span * f, end = sin(PI * f), h0 = sea(t, a, r, heap), c = cos(a), s = sin(a), hh = H * smooth(end * 1.6f); for (int j = 0; j < 4; j++) { float rr = r + (j == 0 ? 0.95f : j == 1 ? 0.25f : j == 2 ? -0.16f : -0.02f) * smooth(end * 2); m.node(c * rr, h0 + hh * (j == 0 ? 0 : j == 1 ? 0.75f : j == 2 ? 1 : 0.15f), Z + s * rr, 0.5f, 0.5f, alpha(j == 0 ? 0xFF1D2F58 : j == 1 ? 0xFF35507E : j == 2 ? 0xFFA9C2DA : 0xFF111C3A, up * (j == 0 ? 0 : 0.92f))); } }
            m.net(SOFT, false, 4);
            for (int i = 0; i <= l; i++) { float f = i / (float) l, a = a0 + span * f, end = sin(PI * f); m.point(cos(a) * (r - 0.12f), sea(t, a, r, heap) + H * smooth(end * 1.6f) + 0.03f, Z + sin(a) * (r - 0.12f), 0.13f * smooth(end * 2), alpha(SILVER, 0.8f * up)); }
            m.ribbon(MILKY, true, 3, -t * 0.03f);
        }
        // the mask on its staff
        float rise = ease((t - 2.5f) / 9), pull = span(t, 13, 19, 30, 40), y = -5.6f * (1 - rise) + 0.35f * heap - 6 * sink; look(m, 0, Z, 0.05f * sin(t * 0.3f) + 0.03f * pull * sin(t * 2)); hot = 0.22f * pull; light = PALE; floor = 0.06f; show(m, EclipseAModels.MASK, 0, y, Z, 1.12f);
        m.halo(0, y + 4.65f, Z, 1.0f, 2.8f, alpha(SILVER, (0.35f + 0.35f * pull) * rise * (1 - sink))); 
        // moonlight that draws: soft bands from the rim of the sea up to the mask
        for (int i = 0, k = m.some(9, 5); i < k && pull > 0; i++) { float a = TAU * i / k + 0.02f * t; for (int pass = 0; pass < 2; pass++) { for (int j = 0; j <= 6; j++) { float f = j / 6f, r = (edge * 0.85f) * (1 - f) * (1 - f) + 0.5f * f; m.point(cos(a + f * 0.9f) * r, 0.3f + (y + 4.2f) * f * f, Z + sin(a + f * 0.9f) * r, (pass == 0 ? 0.42f : 0.24f) * (1 - 0.6f * f), alpha(pass == 0 ? SLATE : PALE, pull * sin(PI * f) * (pass == 0 ? 0.65f : 0.7f))); } m.ribbon(pass == 0 ? RIBBON : MILKY, pass == 1, 1.5f, -t * 0.09f); } }
        // what the sea carries
        for (int i = 0; i < 9; i++) {
            float in = smooth((t - 6 - i * 0.5f) / 20), a = i * 2.4f + 1.1f * in, r = mix(5.8f - 1.6f * rnd(i, 3), 1.25f + 0.5f * (i % 3), in), s = on * smooth((t - 2 - 0.4f * i) / 4), h0 = sea(t, a, r, heap) * (1 - sink) - 0.5f * sink; if (s < 0.03f) continue;
            turn(-a + 0.6f * sin(t * 0.1f + i), 0.25f * sin(t * 0.3f + i) + 0.35f * heap, 0.3f * sin(t * 0.23f + i * 2)); Props.Model d = i < 3 ? EclipseAModels.DRIFT : i % 2 == 0 ? EclipseAModels.SCALLOP : EclipseAModels.HORN; show(m, d, cos(a) * r, h0 + (i < 3 ? 0.08f : 0.24f), Z + sin(a) * r, (i < 3 ? 1.15f : i % 2 == 0 ? 1.3f : 0.75f) * s);
        }
        float e = t - 20; if (e < 0) return;
        for (int i = 0, k = m.some(14, 7); i < k; i++) { float a = i * 2.4f, u = clamp(e / 16), r = (0.4f + 1.9f * rnd(i, 5)) * ease(u); if (u >= 1) break; float up = 1.2f + 2.4f * rnd(i, 6); m.streak(STREAK, true, cos(a) * r, 1.3f + up * 4 * u * (1 - u) * 0.6f - 0.9f * u, Z + sin(a) * r, cos(a) * 0.25f, 0.55f * (1 - 2 * u), sin(a) * 0.25f, 0.13f, alpha(SILVER, 1 - u), alpha(WHITE, 1 - u)); }
        dust(m, m.some(9, 5), 71, 0, Z, 0.8f, 1.1f, 0.62f, e / 20, 0xFFD6E2F0);
    }

    // ------------------------------------------------------------------ Bracelet of Dusk
    /** A massive open bracelet of dark gold with a hinge, a lock and sunset stones lies on the ground round the spot. It rises, snaps shut at waist height, sinks a little with its weight, and the lock turns. */
    private static void bracelet(MagicMesh m, float t) {
        if (t <= 0 || t >= 60) return;
        final float Z = 8, SIZE = 1.22f; float in = ease(t / 5), snap = (float) Math.pow(clamp((t - 11.5f) / 4.5f), 2.6f), out = smooth((t - 49) / 10), open = 1.02f * (1 - snap) + 0.8f * out, lift = smooth((t - 5) / 7), jolt = t < 16 ? 0 : (float) Math.exp(-(t - 16) * 0.3f), y = 0.64f + 0.70f * lift - 0.42f * smooth((t - 17) / 7) + 0.10f * jolt * sin(t * 3.1f) - 1.6f * out, key = smooth((t - 18) / 6), strike = t < 16 ? 0 : 1 - smooth((t - 16) / 7);
        float hz = Z + 2.5f * SIZE, burn = span(t, 5, 16, 40, 52); floor = 0.02f;
        for (int side = 0; side < 2; side++) {                                     // both halves turn on the pin at the far side; the second one is the first turned over
            float yaw = PI + (side == 0 ? open : -open); turn(yaw, 0, side == 0 ? 0 : PI); hot = 0.45f * strike + 0.4f * out; light = GOLD; floor = 0.02f; seen = 1; show(m, side == 0 ? EclipseAModels.CUFF : EclipseAModels.CUFF2, 0, y, hz, SIZE * in * (1 - smooth((t - 54) / 5)));
        }
        turn(PI, 0, 0); hot = 0.3f * strike; light = GOLD; floor = 0.02f; float gone = in * (1 - smooth((t - 54) / 5)); show(m, EclipseAModels.HINGE, 0, y, hz, SIZE * gone);
        // the bolt rides on the lock of the first half and turns when it is shut
        float a = PI + open, lx = sin(a) * 5 * SIZE * gone, lz = hz + cos(a) * 5 * SIZE * gone; turn(a, 0, -1.5708f * key); hot = 0.4f * strike + 0.5f * span(t, 20, 24, 26, 32); show(m, EclipseAModels.BOLT, lx + fx * 0.36f * SIZE, y, lz + fz * 0.36f * SIZE, SIZE * gone);
        float click = span(t, 22, 24, 25, 33); m.sprite(SPARK, true, lx + fx * 0.8f, y, lz + fz * 0.8f, 1.7f * click + 2.6f * strike, 0.2f, alpha(CREAM, Math.max(click, strike))); m.sprite(SOFT, true, lx + fx * 0.6f, y - 0.6f, lz + fz * 0.6f, 1.1f, 0, alpha(FIRE, 0.7f * burn));
        // the dusk inside it: evening light that stands in the ring and sinks, heavy as sand
        float full = smooth((t - 14) / 4) * (1 - out);
        for (int pass = 0; pass < 2; pass++) { m.ring(0, 2.86f * SIZE * 0.86f, alpha(pass == 0 ? 0xFF5E2470 : EMBER, 0.52f * full)); m.ring(0.55f, 2.42f * SIZE, alpha(pass == 0 ? 0xFFA83268 : FIRE, 0.40f * full)); m.ring(1.5f + 0.2f * strike, 2.36f * SIZE, alpha(pass == 0 ? 0xFFE8543C : GOLD, 0)); m.turned(pass == 0 ? SOFT : MILKY, pass == 1, 0, 0.05f, Z, 0, 1, 0, 18, pass == 0 ? 0 : 6, 0.8f, t * 0.03f, 0, 0, EVEN); }
        for (int i = 0, n = m.some(18, 9); i < n && full > 0; i++) { float g = frac(t * 0.032f + rnd(i, 1)), b = i * 2.4f, r = 2.5f * (float) Math.sqrt(rnd(i, 2)), top = 2.5f * (1 - g); m.streak(STREAK, true, cos(b) * r, top + 0.55f, Z + sin(b) * r, 0, -0.55f, 0, 0.09f, 0, alpha(i % 3 == 0 ? CREAM : i % 3 == 1 ? FIRE : 0xFFE05A88, full * sin(PI * g))); }
        // while it lifts, gold dust runs off its lower edge
        float slip = span(t, 5, 8, 13, 17);
        for (int i = 0, n = m.some(16, 8); i < n && slip > 0; i++) { float g = frac(t * 0.10f + rnd(i, 3)), b = TAU * i / n, r = 3.0f; m.streak(SPARK, true, cos(b) * r * (1 + 0.4f * open * clamp(-sin(b))), Math.max(0.05f, y - 0.6f - 1.0f * g), Z + sin(b) * r, 0, -0.25f, 0, 0.07f, alpha(OLD, slip * (1 - g)), alpha(GOLD, slip * (1 - g))); }
        if (t < 16) return;
        float e = t - 16; sparks(m, m.some(22, 11), 81, lx, y, lz, 0, 0.35f, -0.5f, 3.4f, e / 14, EMBER, CREAM); dust(m, m.some(12, 6), 83, 0, Z, 2.7f, 1.6f, 0.72f, e / 22, 0xFFC9A98A);
    }

    // ------------------------------------------------------------------ Sunspot Bloom
    /** A dark spot with a burning, ragged edge eats into the ground. Out of it grows a black flower; its thick petals bend open one by one round a molten heart, and at full bloom it throws a fountain of fire straight up. */
    private static void bloom(MagicMesh m, float t) {
        if (t <= 0 || t >= 54) return;
        final float Z = 8; float spread = ease(t / 11), out = smooth((t - 41) / 12), burst = span(t, 20.5f, 24, 34, 45), hit = t < 22 ? 0 : (float) Math.exp(-(t - 22) * 0.16f);
        int n = 2 * m.some(20, 10); float R = 4.9f * spread * (1 - 0.25f * out);
        for (int i = 0; i <= n; i++) { float a = TAU * i / n, rag = 1 + 0.10f * sin(a * 3 + 1) + 0.08f * sin(a * 7 + t * 0.03f) + 0.05f * (i % 2); for (int j = 0; j < 4; j++) { float r = R * (j == 0 ? 0 : j == 1 ? 0.55f : j == 2 ? 0.88f : 1.12f) * (j == 0 ? 1 : rag); m.node(cos(a) * r, 0.05f - 0.003f * j, Z + sin(a) * r, 0.5f, 0.5f, alpha(j < 2 ? INK : SOOT, (j == 3 ? 0 : 0.96f) * (1 - out))); } }
        m.net(SOFT, false, 4);
        for (int pass = 0; pass < 3; pass++) for (int band = 0; band < 1; band++) { for (int i = 0; i <= n; i++) { float a = TAU * i / n, rag = 1 + 0.10f * sin(a * 3 + 1) + 0.08f * sin(a * 7 + t * 0.03f) + 0.05f * (i % 2), r = R * 0.93f * rag; m.node(cos(a) * (r - (pass == 0 ? 0.7f : 0.36f)), 0.07f + 0.01f * pass, Z + sin(a) * (r - (pass == 0 ? 0.7f : 0.36f)), i * 0.6f, 0, 0); m.node(cos(a) * r, 0.07f + 0.01f * pass, Z + sin(a) * r, i * 0.6f, 0.5f, alpha(coat(pass, EMBER, FIRE, CREAM), (1 - out) * (0.75f + 0.25f * sin(t * 0.4f + i * 1.3f)))); m.node(cos(a) * (r + (pass == 0 ? 0.6f : 0.2f)), 0.06f, Z + sin(a) * (r + (pass == 0 ? 0.6f : 0.2f)), i * 0.6f, 1, 0); } m.net(pass == 0 ? SMOKE : FLAME, pass > 0, 3); }
        // cracks of light in the dark run to the middle while it grows
        float suck = span(t, 4, 9, 19, 22); m.sign(CRACK, true, 0, 0.09f, Z, 0, 1, 0, R * 0.8f, 0.7f, alpha(FIRE, 0.85f * Math.max(suck, hit)));
        // the flower: five great petals below, five smaller above, one after the other
        float grow = ease((t - 5) / 9), wilt = smooth((t - 36) / 12);
        for (int ring = 0; ring < 2; ring++) for (int i = 0; i < 5; i++) {
            int k = i * 2 % 5; float when = 9.5f + (ring == 0 ? 0 : 3.5f) + 1.6f * k, o = ease((t - when) / 5.5f), a = TAU * (i + 0.5f * ring) / 5 + 0.3f, tilt = mix(0.10f, ring == 0 ? 0.98f : 0.55f, o) + 0.05f * sin(t * 0.25f + i) * o + 0.10f * hit + 0.25f * wilt, s = (ring == 0 ? 1.30f : 1.02f) * grow * (1 - 0.35f * wilt), c = cos(tilt), d = sin(tilt), ox = cos(a), oz = sin(a);
            turn(0, 0, 0); ux = ox * d; uy = c; uz = oz * d; fx = -ox * c; fy = d; fz = -oz * c; sx = uy * fz - uz * fy; sy = uz * fx - ux * fz; sz = ux * fy - uy * fx;
            bend = mix(-0.55f, ring == 0 ? 0.75f : 0.55f, o) + 0.5f * wilt; wide = mix(0.72f, 1, o); light = GOLD; hot = 0.20f * hit + 0.10f * suck; seen = 1 - smooth((t - 44 - i * 0.6f) / 6); floor = 0.04f; show(m, EclipseAModels.PETAL, ox * 0.42f, 0.05f, Z + oz * 0.42f, s);
        }
        turn(t * 0.02f, 0, 0); light = CREAM; hot = 0.25f * smooth((t - 14) / 8) * (1 - wilt); show(m, EclipseAModels.HEART, 0, 0.05f, Z, 1.25f * ease((t - 8) / 9) * (1 - out)); m.halo(0, 1.2f, Z, 0.8f, 2.6f, alpha(FIRE, 0.65f * smooth((t - 10) / 8) * (1 - wilt)));
        for (int i = 0, k = m.some(10, 5); i < k && suck > 0; i++) { float g = frac(t * 0.06f + rnd(i, 5)), a = i * 2.4f, r = 4.2f * (1 - g) + 0.4f; m.sprite(SPARK, true, cos(a) * r, 0.25f + 1.6f * g * g, Z + sin(a) * r, 0.22f, i, alpha(GOLD, suck * sin(PI * g))); }
        if (burst <= 0.01f) return;
        // the fountain: a dark red body, two winding coats of fire and a bright core that shoot up and fall apart at the top
        float H = 9.6f * ease((t - 20.5f) / 5) * (1 - 0.25f * smooth((t - 34) / 10));
        for (int pass = 0; pass < 4; pass++) {
            float fat = pass == 0 ? 1.45f : pass == 1 ? 1.15f : pass == 2 ? 0.66f : 0.22f;
            for (int j = 0; j <= 7; j++) { float f = j / 7f, r = fat * (0.50f + 0.35f * f + 0.75f * f * f * f) * (1 + 0.12f * sin(f * 9 - t * 0.8f + pass)) * (0.55f + 0.45f * burst); m.ring(H * f * (pass == 3 ? 0.82f : pass == 2 ? 0.94f : 1), r, alpha(pass == 0 ? BLOOD : pass == 1 ? EMBER : pass == 2 ? FIRE : CREAM, burst * (1 - smooth((f - 0.45f) / 0.55f)) * (pass == 0 ? 0.80f : pass == 1 ? 0.55f : pass == 2 ? 0.38f : 0.42f))); }
            m.turned(pass == 0 ? SMOKE : FLAME, pass > 0, 0, 0.7f, Z, 0, 1, 0, pass == 3 ? 7 : 10, pass == 0 ? 2 : 3, 2.2f, -t * (0.12f + 0.03f * pass), t * 0.02f * (pass - 1), 0.10f * pass, pass == 0 ? CORE : CORE);
        }
        for (int i = 0, k = m.some(16, 8); i < k; i++) {                               // great tongues that leave the column, bend over and fall like water
            float g = frac((t - 21) * 0.055f + rnd(i, 6)), a = i * 2.4f + 0.3f, far = 2.0f + 2.3f * rnd(i, 7), top = H * (0.55f + 0.42f * rnd(i, 8)); if ((t - 21) * 0.055f < 1 - rnd(i, 6) && g > (t - 21) * 0.055f) continue;
            for (int j = 0; j < 3; j++) {                                              // a flame that flies point last, and two drops that tear off behind it
                float u = g - 0.075f * j; if (u <= 0.01f) break; float r = 0.3f + far * u, y = 0.9f + top * 3.8f * u * (1 - u), dx = far * 0.30f, dy = top * 3.8f * (1 - 2 * u) * 0.17f, live = (1 - 0.30f * j) * burst * smooth((1 - g) * 4) * smooth(u * 12);
                m.streak(LICK, false, cos(a) * r, y, Z + sin(a) * r, -cos(a) * dx * 1.15f, -dy * 1.15f, -sin(a) * dx * 1.15f, 0.52f * live, alpha(BLOOD, 0.75f * live), alpha(EMBER, 0.6f * live)); m.streak(LICK, true, cos(a) * r, y, Z + sin(a) * r, -cos(a) * dx, -dy, -sin(a) * dx, 0.40f * live, alpha(j == 0 ? GOLD : FIRE, 0.9f * live), alpha(EMBER, 0.8f * live));
            }
        }
        m.sprite(SOFT, true, 0, 1.4f, Z, 4.6f, 0, alpha(FIRE, 0.65f * hit)); m.sprite(SPARK, true, 0, 1.6f, Z, 4.2f * hit, 0.5f, alpha(CREAM, hit)); sparks(m, m.some(24, 12), 91, 0, 1.4f, Z, 0, 1.5f, 0, 5.2f, (t - 22) / 22, EMBER, CREAM);
        for (int i = 0, k = m.some(9, 5); i < k; i++) { float g = clamp((t - 26 - i) / 20); if (g <= 0 || g >= 1) continue; float a = i * 2.4f; m.sprite(SMOKE, false, cos(a) * (0.5f + 1.2f * g), H * 0.8f + 2.4f * g, Z + sin(a) * (0.5f + 1.2f * g), 0.8f + 1.1f * g, i + g, alpha(SOOT, 0.55f * sin(PI * g))); }
    }
}
