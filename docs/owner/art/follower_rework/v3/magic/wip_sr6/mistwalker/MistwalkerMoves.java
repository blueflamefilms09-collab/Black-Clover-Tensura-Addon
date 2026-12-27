package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** The magic of the Mistwalker Ranger: fog, rain and one silver light. Everything flows but the reeds and the heron ({@link MistwalkerModels}, made in Blender). */
final class MistwalkerMoves {
    private MistwalkerMoves() {}

    static final java.util.Set<String> MOVES = java.util.Set.of("mistwalker_fogline_shot", "mistwalker_rain_bolt", "mistwalker_fog_bank", "mistwalker_curtain_of_rain", "mistwalker_reed_step", "mistwalker_three_drops", "mistwalker_heron_strike");

    static boolean draw(String move, MagicMesh m, float t) {
        switch (move) {
            case "mistwalker_fogline_shot" -> fogline(m, t);
            case "mistwalker_rain_bolt" -> rainBolt(m, t);
            case "mistwalker_fog_bank" -> fogBank(m, t);
            case "mistwalker_curtain_of_rain" -> curtain(m, t);
            case "mistwalker_reed_step" -> reedStep(m, t);
            case "mistwalker_three_drops" -> threeDrops(m, t);
            case "mistwalker_heron_strike" -> heron(m, t);
            default -> { return false; }
        }
        return true;
    }

    private static final int SILVER = 0xFFF0F6FF, PALE = 0xFFB9D6EE, BLUE = 0xFF5F98CC, DEEP = 0xFF2F5478, FOG = 0xFFA9B8C6, DIM = 0xFF75879A, REED = 0xFF9CC48A;
    private static final float TAU = 6.2832f, PI = 3.1416f;
    private static final float[] f = new float[10];

    // ------------------------------------------------------------------ small parts
    /** The rings on water from the corner of the sign, on a face: its middle, its half width and its half height as directions. */
    private static void pic(MagicMesh m, boolean light, float x, float y, float z, float ax, float ay, float az, float bx, float by, float bz, int argb) {
        if (argb >>> 24 < 3) return;
        float u0 = 0.5f / 256, u1 = u0 + 33f / 256, v0 = 0.5f / 256, v1 = 33.5f / 256;
        m.node(x - ax + bx, y - ay + by, z - az + bz, u0, v0, argb); m.node(x + ax + bx, y + ay + by, z + az + bz, u1, v0, argb);
        m.node(x - ax - bx, y - ay - by, z - az - bz, u0, v1, argb); m.node(x + ax - bx, y + ay - by, z + az - bz, u1, v1, argb);
        m.net(SIGN_MISTWALKER, light, 2);
    }

    /** Rings on the ground where a drop fell, {@code u} 0..1 from birth to gone. */
    private static void ripple(MagicMesh m, float x, float z, float r, float u, int argb) {
        if (u <= 0 || u >= 1) return;
        float w = r * (0.25f + 0.75f * ease(u));
        pic(m, true, x, 0.05f, z, w, 0, 0, 0, 0, w, alpha(argb, (1 - u) * 0.95f));
    }

    /** A round drop of water in the air. */
    private static void blob(MagicMesh m, float x, float y, float z, float r) {
        for (int i = 4; i >= 0; i--) { float g = 0.3927f * i; m.ring(cos(g) * r, Math.max(0.001f, sin(g) * r), i == 4 ? SILVER : i == 3 ? PALE : i == 2 ? BLUE : blend(DEEP, BLUE, 0.5f)); }
        m.turned(MOON, false, x, y, z, m.eye(0) - x, m.eye(1) - y, m.eye(2) - z, 12, 2, 1, 0, 0, 0, EVEN);
        m.facing(x, y, z, f); m.sprite(SOFT, true, x + f[0] * r - f[3] * r * 0.3f, y + f[1] * r + r * 0.35f, z + f[2] * r - f[5] * r * 0.3f, r * 0.5f, 0, SILVER);
    }

    /** A line of rain. */
    private static void rain(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float half, float on, boolean light) {
        m.streak(SOFT, light, x - dx * 1.3f, y - dy * 1.3f, z - dz * 1.3f, dx * 1.6f, dy * 1.6f, dz * 1.6f, half * 1.9f, alpha(light ? PALE : DIM, on), alpha(light ? SILVER : PALE, on));
    }

    private static void fog(MagicMesh m, float x, float y, float z, float r, int argb, float on) { m.sprite(SOFT, false, x, y, z, r, 0, alpha(argb, on)); }

    /** A line round a circle that stands across +z, from {@code a} on, {@code part} of the way round. */
    private static void hoop(MagicMesh m, int tex, float x, float y, float z, float r, float half, float a, float part, int n, int argb) {
        if (part <= 0.01f || r <= 0.01f) return;
        for (int i = 0; i <= n; i++) { float g = a + TAU * part * i / n; m.point(x + cos(g) * r, y + sin(g) * r, z, half, argb); }
        m.ribbon(tex, true, 5 * part, a * 0.3f);
    }

    /** A line round a circle on the water. */
    private static void pond(MagicMesh m, float x, float y, float z, float r, float half, int n, int argb) {
        if (r <= 0.02f || argb >>> 24 < 4) return;
        for (int i = 0; i <= n; i++) { float g = TAU * i / n; m.point(x + cos(g) * r, y, z + sin(g) * r, half, argb); }
        m.blade(RIBBON, true, 4, r * 0.3f, 0.001f, 0, 0);
    }

    /** Water thrown up in a ring: a thin wall that leans out and falls. */
    private static void crown(MagicMesh m, float x, float z, float r, float high, float u, int sides) {
        if (u <= 0 || u >= 1) return;
        float up = 4 * u * (1 - u) * high, out = r * (0.35f + 0.65f * ease(u)), on = 1 - u * u;
        for (int k = 0; k < 2; k++) {                                            // a clear sheet, and the light in it
            m.ring(0, out * 0.86f, alpha(BLUE, 0.10f * on)); m.ring(up * 0.45f, out * 0.96f, alpha(k == 0 ? BLUE : PALE, 0.42f * on)); m.ring(up * 0.85f, out * 1.15f, alpha(PALE, 0.50f * on)); m.ring(up, out * 1.30f, alpha(SILVER, 0));
            m.turned(FLAME, k == 1, x, 0.03f, z, 0, 1, 0, sides, 3, 0.55f, -u * 0.5f, 0.17f * k, 0, EVEN);
        }
        for (int i = 0; i < sides; i++) {                                        // its rim breaks up into beads
            float a = TAU * (i + 0.6f * rnd(i, 51)) / sides, h = up * (0.80f + 0.35f * rnd(i, 52)), w = out * (1.16f + 0.10f * rnd(i, 53)), s = Math.min(0.10f, 0.12f * high);
            m.streak(LICK, i % 2 == 0, x + cos(a) * w, 0.03f + h, z + sin(a) * w, cos(a) * s * 0.7f, s * 1.6f * (1 - 1.6f * u), sin(a) * s * 0.7f, s * 0.7f, alpha(PALE, 0.7f * on), alpha(SILVER, on));
        }
    }

    /** Drops flung out of a place and falling again, {@code u} ticks after the splash. */
    private static void spray(MagicMesh m, float x, float y, float z, int n, float wide, float high, float u, int salt) {
        if (u <= 0) return;
        for (int i = 0; i < n; i++) {
            float a = i * 2.4f + salt, v = wide * (0.5f + 0.5f * rnd(i, salt)), w = high * (0.55f + 0.45f * rnd(i, salt + 1)), g = 0.075f, h = y + w * u - 0.5f * g * u * u;
            if (h < 0.03f) { float hit = (w + (float) Math.sqrt(w * w + 2 * g * y)) / g; ripple(m, x + cos(a) * v * hit, z + sin(a) * v * hit, 0.34f, (u - hit) / 7, PALE); continue; }
            float vy = w - g * u;
            m.streak(LICK, i % 2 == 0, x + cos(a) * v * u, h, z + sin(a) * v * u, cos(a) * v * 1.6f, vy * 1.6f, sin(a) * v * 1.6f, 0.075f, alpha(BLUE, 0.8f), alpha(i % 2 == 0 ? SILVER : PALE, 1));
        }
    }

    // ------------------------------------------------------------------ Fogline Shot
    private static final float FX = -0.054f, FY = 1.207f, FZ = 1.21f, FAR = 24.6f;

    /** All the fog there is lies down in one line at the height of the eye. One bolt, and the weather opens along it like a cut; for a moment it rains out of it. */
    private static void fogline(MagicMesh m, float t) {
        if (t >= 70) return;
        gather(m, t);
        sight(m, t);
        cut(m, t);
        float u = (t - 25) / 1.8f;                                               // the bolt
        if (u > 0 && u < 2.2f) {
            float z = mix(FZ, FAR, clamp(u)), z0 = mix(FZ, FAR, clamp(u - 0.95f)), on = 1 - smooth((u - 1.1f) / 1.1f);
m.streak(SOFT, true, FX, FY, z0, 0, 0, z - z0 + 0.5f, 0.75f, alpha(BLUE, 0.8f * on), alpha(PALE, 0.9f * on));
            for (int q = 0; q <= 14; q++) { float s = q / 14f; m.point(FX, FY, mix(z0, z, s), 0.02f + 0.15f * sin(PI * (float) Math.pow(s, 2.2f)), alpha(SILVER, on * smooth(s * 1.6f))); }      // the bolt: a lance of light, thin at both ends
            m.ribbon(SOFT, true, 0, 0.5f);
            m.sprite(SPARK, true, FX, FY, z, 1.5f * on, 0, alpha(SILVER, on)); m.light(FX, FY, z, 0.9f, PALE, on);
        }
        float hit = clamp((t - 25) / 7);                                          // the string: a ring of mist blown off the muzzle
        if (hit > 0 && hit < 1) { m.light(FX, FY, FZ + 0.2f, 0.9f * (1 - hit), PALE, 1 - hit); m.wave(FX, FY, FZ + 0.6f, 0, 0, 1, 2.1f, hit, PALE); }
    }

    /** Long strands of fog over the whole field sink into the one line. */
    private static void gather(MagicMesh m, float t) {
        float leave = 1 - smooth((t - 25) / 3);
        if (leave <= 0) return;
        for (int i = 0, n = m.some(44, 18); i < n; i++) {                        // the heaps
            float s = (i + 0.5f) / n, g = smooth((t - 3 - 6 * rnd(i, 1)) / 14), w = 1 - g, a = i * 2.4f + 0.05f * t, r = (1.6f + 2.7f * rnd(i, 2)) * w, z = 1.8f + 22 * frac(s * 7.03f) + 0.03f * t;
            float on = smooth((t - 1.5f * rnd(i, 3)) / 5) * smooth(w * 2.6f), big = 0.3f + (1.6f + 1.2f * rnd(i, 4)) * w;
            fog(m, FX + cos(a) * r, Math.max(0.62f * big, FY + sin(a) * r * 0.55f), z, big, i % 3 == 0 ? DIM : FOG, 0.60f * on);
        }
        for (int i = 0, n = m.some(20, 10); i < n; i++) {
            float g = smooth((t - 2 - 7 * rnd(i, 5)) / (13 + 3 * rnd(i, 6))), w = 1 - g, a = i * 2.4f + 0.07f * t + 2.2f * g, r = (1.1f + 2.9f * rnd(i, 7)) * w, z0 = 1.6f + 13 * rnd(i, 8), l = mix(7, FAR - z0, g * 0.6f), on = smooth((t - 2 * rnd(i, 9)) / 6) * leave * (0.35f + 0.65f * w) * smooth((26 - t) / 6);
            float lx = 0, ly = 0, lz = 0;
            for (int q = 0; q <= 16; q++) {
                float k = q / 16f, z = z0 + l * k, b = a + 0.55f * sin(k * 5 + i) * w, wave = 0.35f * sin(z * 0.9f - t * 0.16f + i * 2) * w;
                float px = FX + cos(b) * r, py = Math.max(0.12f, FY + (sin(b) * r + wave) * 0.6f), ex = m.eye(0) - px, ey = m.eye(1) - py, ez = m.eye(2) - z, gx = px - lx, gy = py - ly, gz = z - lz, cx = gy * ez - gz * ey, cy = gz * ex - gx * ez, cz = gx * ey - gy * ex, seen = smooth((float) Math.sqrt((cx * cx + cy * cy + cz * cz) / ((ex * ex + ey * ey + ez * ez) * (gx * gx + gy * gy + gz * gz) + 1e-4f)) * 3.2f - (i % 3 == 0 ? 0.6f : 1.5f)); lx = px; ly = py; lz = z;      // a band seen along its length is only a hook: it goes
                m.point(px, py, z, (i % 3 == 0 ? 0.02f + 0.08f * w : 0.05f + (0.55f + 0.45f * rnd(i, 10)) * w) * sin(PI * clamp(0.08f + 0.84f * k)), alpha(i % 3 == 0 ? PALE : i % 3 == 1 ? 0xFFD3DEE8 : FOG, on * seen * sin(PI * k) * (i % 3 == 0 ? 0.7f : 0.62f)));
            }
            m.ribbon(i % 3 == 0 ? RIBBON : SOFT, i % 3 == 0, i % 3 == 0 ? 2 : 0, i % 3 == 0 ? -t * 0.03f : 0.5f);
        }
        float line = smooth((t - 9) / 12), hush = smooth((t - 19) / 3);               // the line itself: it writes itself from both ends, trembles, and is still
        if (line <= 0) return;
        for (int k = 0; k < 2; k++) {
            for (int q = 0; q <= 40; q++) {
                float s = q / 40f, z = mix(FZ + 0.15f, FAR, s), on = clamp((line * 0.62f - Math.min(s, 1 - s)) * 7) * leave;
                m.point(FX, FY + 0.05f * (1 - hush) * sin(z * 2.1f + t * 1.3f), z, k == 0 ? 0.13f - 0.06f * hush : 0.028f + 0.012f * hush, alpha(k == 0 ? BLUE : SILVER, on * (k == 0 ? 0.55f : 1)));
            }
            m.ribbon(k == 0 ? SOFT : RIBBON, true, k == 0 ? 0 : 8, k == 0 ? 0.5f : t * 0.05f);
        }
        for (int i = 0, n = m.some(16, 6); i < n; i++) {                         // pearls run down it into the bow
            float v = frac(rnd(i, 11) + t * 0.035f), z = mix(FAR, FZ, v);
            m.streak(SPARK, true, FX, FY, z, 0, 0, -0.9f, 0.10f, 0, alpha(SILVER, line * leave * sin(PI * v)));
        }
        m.light(FX, FY, FZ + 0.1f, 0.15f + 0.35f * line, PALE, line * leave);
    }

    /** The rain sign round the muzzle and the ring they aim through: it closes until it is as small as an eye. */
    private static void sight(MagicMesh m, float t) {
        float blown = clamp((t - 25.5f) / 11), on = 1 - blown;
        if (blown >= 1) return;
        m.sigil(SIGN_MISTWALKER, FX, FY, FZ + 0.35f, 0, 0, 1, 1.12f + 0.5f * blown, 0.028f * t, 0.20f, clamp((t - 1) / 17), blown, BLUE, SILVER);
        float close = smooth((t - 12) / 11), r = mix(1.75f, 0.42f, close) + 2.2f * ease(blown), draw = clamp((t - 7) / 8), a = -0.05f * t, z = FZ + 1.15f + 0.9f * close;
        hoop(m, RIBBON, FX, FY, z, r, 0.036f, a, draw, 36, alpha(SILVER, on)); hoop(m, SOFT, FX, FY, z, r, 0.15f, a, draw, 24, alpha(BLUE, 0.45f * on));
        for (int k = 0; k < 4; k++) {                                            // its four hairs point inward
            float g = a + TAU * k / 4, w = clamp(draw * 4 - k) * (0.30f + 0.25f * (1 - close)) ;
            m.streak(RIBBON, true, FX + cos(g) * r, FY + sin(g) * r, z, -cos(g) * w, -sin(g) * w, 0, 0.035f, alpha(PALE, on * draw), alpha(SILVER, on * draw));
        }
        for (int k = 0; k < 3; k++) {                                            // three drops hang from it and go round the other way
            float g = 0.09f * t + TAU * k / 3, w = r + 0.30f; m.streak(LICK, true, FX + cos(g) * (w + 0.13f), FY + sin(g) * (w + 0.13f), z, -cos(g) * 0.26f, -sin(g) * 0.26f, 0, 0.09f, alpha(BLUE, draw * on), alpha(SILVER, draw * on));
        }
    }

    private static final float CX = 0.74f, CY = 0.67f, LIFT = 0.62f;
    /** How far the cut is open at a place of it (0..1 along the line). */
    private static float open(float s, float t) {
        float o = ease((t - 26 - 1.4f * s) / 9) * (1 - smooth((t - 50 - 3 * s) / 12));
        return o * (float) Math.pow(Math.max(0, sin(PI * (float) Math.pow(clamp(s), 0.8f))), 0.85f) * (1.28f + 0.09f * sin(s * 13 + 0.10f * t) + 0.05f * sin(s * 23 - 0.07f * t));
    }

    /** The weather split lengthwise: two lips of fog roll back, behind them hangs another, darker sky, and its rain falls out. The cut leans over, so that it is an open thing from every side. */
    private static void cut(MagicMesh m, float t) {
        if (t <= 26) return;
        float end = 1 - smooth((t - 56) / 12), z0 = 2.4f, l = FAR - z0;
        int n = m.some(30, 16);
        for (int k = 0; k < 2; k++) {                                            // the sky behind it
            for (int i = 0; i <= n; i++) {
                float s = i / (float) n, o = open(s, t), z = z0 + l * s, on = clamp(o * 2.2f) * end, mid = FY + LIFT * o;
                for (int j = 0; j < 5; j++) { float h = (j - 2) / 2f, deep = 0.17f * o * (1 - h * h); m.node(FX + CX * o * h - CY * deep, mid + CY * o * h + CX * deep, z, k == 0 ? z / 7 - t * 0.006f : z * 1.15f, k == 0 ? 0.5f + 0.40f * h : 0.4f * h * o + t * 0.09f, alpha(k == 0 ? blend(DEEP, BLUE, 0.35f + 0.3f * h) : PALE, on * (k == 0 ? 0.94f - 0.30f * h * h : 0.20f * (1 - 0.8f * h * h)))); }
            }
            m.net(k == 0 ? MILKY : STREAK, k == 1, 5);
        }
        for (int side = -1; side <= 1; side += 2) for (int k = 0; k < 3; k++) {  // the lips: rolled fog, a fringe that curls away, a silver edge
            for (int i = 0; i <= 36; i++) {
                float s = i / 36f, o = open(s, t), z = z0 + l * s, out = o + (k == 1 ? 0.20f + 0.12f * sin(z * 0.75f - t * 0.12f * side) + 0.25f * smooth((t - 48) / 10) : 0), roll = k == 1 ? 0.10f * sin(z * 0.95f + t * 0.14f) : 0, on = clamp(o * 3) * end * clamp(Math.min(s, 1 - s) * 14);
                m.point(FX + CX * out * side - CY * roll, FY + LIFT * o + CY * out * side + CX * roll, z, k == 0 ? 0.10f + 0.24f * o : k == 1 ? 0.07f + 0.13f * o : 0.030f, alpha(k == 0 ? FOG : k == 1 ? PALE : SILVER, on * (k == 0 ? 0.52f : k == 1 ? 0.30f * (1 - smooth((t - 48) / 7)) : 0.85f)));
            }
            m.ribbon(RIBBON, k == 2, k == 2 ? 9 : 7, side * t * (0.02f + 0.02f * k));
        }
        for (int i = 0, d = m.some(34, 14); i < d; i++) {                        // the fog heaped up on both lips drifts along them
            float s = 0.05f + 0.90f * frac((i + 0.5f) / d + 0.0011f * t), o = open(s, t), side = i % 2 == 0 ? 1 : -1, out = o + 0.10f + 0.05f * sin(t * 0.09f + i * 2);
            if (o > 0.15f) fog(m, FX + CX * out * side, FY + LIFT * o + CY * out * side, z0 + l * s, (0.45f + 0.40f * rnd(i, 34)) * (0.4f + 0.6f * o), i % 3 == 0 ? DIM : FOG, 0.62f * end * smooth(o * 1.6f - 0.2f));
        }
        for (int i = 0, d = m.some(110, 36); i < d; i++) {                        // its rain
            float s = 0.04f + 0.92f * rnd(i, 21), o = open(s, t), v = t * (0.085f + 0.03f * rnd(i, 22)) + rnd(i, 23), p = frac(v), turn = (float) Math.floor(v), h = 2 * rnd(i, 24 + (int) turn % 7) - 1, z = z0 + l * s;
            float x = FX + CX * h * o * 0.85f, top = FY + LIFT * o + CY * h * o * 0.85f, on = clamp(o * 2 - 0.35f) * end;
            if (on <= 0) continue;
            float fall = p / 0.62f;
            if (fall < 1) { float y = top * (1 - fall * fall); rain(m, x, y, z, 0, -0.24f - 0.70f * fall * Math.min(1, top), 0, 0.026f, on * clamp(fall * 5), i % 4 != 0); }
            else ripple(m, x, z, 0.34f + 0.22f * rnd(i, 25), (p - 0.62f) / 0.38f, i % 3 == 0 ? SILVER : PALE);
        }
        for (int i = 0, d = m.some(14, 6); i < d; i++) {                         // when it closes the fog goes up
            float q = clamp((t - 46 - 6 * rnd(i, 31)) / 15); if (q <= 0 || q >= 1) continue;
            fog(m, FX + (rnd(i, 32) - 0.5f) * 2.6f, FY + 0.2f + 2.1f * q, z0 + l * (i + rnd(i, 33)) / d, 0.8f + 0.7f * rnd(i, 35) + 1.5f * q, i % 3 == 0 ? DIM : FOG, 0.34f * sin(PI * q));
        }
    }

    // ------------------------------------------------------------------ Rain-Soaked Bolt
    private static final float BY = 1.517f, WAVE = 1.8f;

    /** A quick shot; the bolt drags a long twisted skin of water that goes on turning, ties itself off into a row of drops, and they fall. */
    private static void rainBolt(MagicMesh m, float t) {
        if (t >= 32) return;
        float load = clamp(t / 5), blown = clamp((t - 5) / 6);
        if (t < 5) for (int i = 0; i < 14; i++) {                                // drops run together on the point of the bolt
            float q = clamp((load * 1.5f - 0.5f * rnd(i, 1))), a = i * 2.4f + q * 3, r = 0.95f * (1 - q) * (1 - q);
            if (q > 0 && q < 1) m.streak(LICK, true, FX + cos(a) * r, BY + sin(a) * r, FZ + 0.5f * (1 - q), -cos(a) * 0.16f, -sin(a) * 0.16f, 0, 0.06f, alpha(BLUE, q), alpha(SILVER, q));
        }
        m.sigil(SIGN_MISTWALKER, FX, BY, FZ + 0.22f, 0, 0, 1, 0.55f + 0.35f * blown, 0.12f * t, 0.09f, clamp(t / 4.4f), blown, BLUE, SILVER);
        if (t < 8) m.light(FX, BY, FZ + 0.05f, 0.5f * load, PALE, load * (1 - clamp((t - 5) / 3)));
        if (t <= 5) return;
        float front = 18 * clamp((t - 5) / 2.1f), melt = smooth((t - 11) / 6), broke = t - 17.4f;
        if (broke < 0) {
            float on = clamp((t - 5) * 2);
            for (int part = 0; part < 2; part++) {
                for (int i = 0; i <= 40; i++) {                                  // the skin, in two lengths: eight rings to a bead, so it is round and its necks close exactly
                    float z = 9 * part + 9f * i / 40, tail = 0.12f + 0.88f * smooth(z / 1.5f), age = t - 5 - 2.1f * z / 18, swell = 0.10f + 0.20f * ease(age / 5), r = age <= 0 ? 0.004f : swell * mix(clamp((18.2f - z) * 1.5f), 1.25f * Math.abs(sin(PI * z / WAVE)), melt);
                    m.ring(Math.min(z, front), Math.max(0.004f, r * tail), alpha(blend(BLUE, PALE, 0.35f + 0.35f * sin(z * 1.1f - t * 0.5f)), age <= 0 ? 0 : on * (0.92f - 0.10f * melt)));
                }
                m.turned(FLAME, false, FX, BY, FZ + 0.3f, 0, 0, 1, 6, 2, 3.5f, -t * 0.02f + 3.5f * part, t * 0.05f + 1.3f * part, 1.3f, EVEN);
            }
            for (int k = 0; k < 3; k++) {                                        // three cords of light wound round it, still turning
                for (int i = 0; i <= 44; i++) {
                    float z = 18f * i / 44, age = t - 5 - 2.1f * z / 18, r = (0.12f + 0.32f * ease(age / 6)) * (1 - 0.75f * melt) * (0.12f + 0.88f * smooth(z / 1.8f)), a = TAU * k / 3 + z * 0.75f - t * 0.42f;
                    m.point(FX + cos(a) * r, BY + sin(a) * r, FZ + 0.3f + Math.min(z, front), 0.05f + 0.03f * sin(z + k), alpha(k == 0 ? SILVER : PALE, age <= 0 ? 0 : (1 - melt) * clamp(age * 2) * (0.9f - 0.3f * k * 0.5f)));
                }
                m.ribbon(RIBBON, true, 6, t * 0.05f);
            }
        }
        if (t < 9) { float on = 1 - clamp((t - 7) / 2); m.streak(RIBBON, true, FX, BY, FZ + front * 0.62f, 0, 0, front * 0.38f, 0.10f, alpha(BLUE, 0), alpha(SILVER, on)); m.sprite(SPARK, true, FX, BY, FZ + 0.3f + front, 0.9f * on, 0, alpha(SILVER, on)); }
        for (int i = 0; i < 10; i++) {                                           // the row of drops falls, the first ones first
            float z = FZ + 0.3f + WAVE * (i + 0.5f), wait = 0.18f * i, u = broke - wait, r = 0.19f + 0.10f * rnd(i, 9);
            if (broke < 0) { if (melt > 0.7f) m.sprite(SPARK, true, FX - 0.05f, BY + 0.12f, z, 0.22f * (melt - 0.7f) * 3, 0, alpha(SILVER, 0.8f)); continue; }
            float y = BY - 0.055f * Math.max(0, u) * Math.max(0, u);
            if (y > 0.1f) { blob(m, FX, y, z, r * (1 + 0.10f * sin(u * 1.6f + i) * clamp(1 - u * 0.12f))); }
            else { float late = u - (float) Math.sqrt((BY - 0.1f) / 0.055f); ripple(m, FX, z, 0.72f, late / 6.5f, SILVER); if (late < 4) crown(m, FX, z, 0.22f, 0.30f, late / 4, 6); }
        }
    }

    // ------------------------------------------------------------------ Fog Bank
    private static final int PUFFS = 58;
    private static final float[] puff = new float[PUFFS * 6];
    private static final int[] order = new int[PUFFS];

    /** Real fog: it rolls in from both sides, lies in layers and turns slowly round itself; a few dim lights are lost in it. */
    private static void fogBank(MagicMesh m, float t) {
        if (t >= 62) return;
        final float Z = 8;
        float go = smooth((t - 44) / 17);
        m.hold(Z);
        float sign = 1 - smooth((t - 9) / 9);
        m.sigil(SIGN_MISTWALKER, 0, 0.07f, Z, 0, 1, 0, 3.4f, 0.02f * t, 0.05f, clamp(t / 11), 0, alpha(BLUE, 0.9f * sign), alpha(PALE, sign));
        int n = m.some(PUFFS, 24);
        for (int i = 0; i < n; i++) {
            float q = (i + 0.5f) / n, d = 4.6f * (float) Math.sqrt(q), a = i * 2.4f + t * (0.010f + 0.012f * (1 - q)), x = cos(a) * d, z = sin(a) * d, side = cos(i * 2.4f) >= 0 ? 1 : -1, in = ease((t - 1 - 5.5f * rnd(i, 1)) / 13), big = 1.45f + 0.75f * rnd(i, 3), high = 0.66f * big + 1.25f * rnd(i, 2) * (1 - 0.75f * q);
            x += side * (1 - in) * (6.5f - 0.3f * d); high = mix(0.66f * big, high, in) + 0.10f * sin(t * 0.09f + i);      // it comes low over the ground and heaps up
            x *= 1 + 0.25f * go; z *= 1 + 0.25f * go;
            puff[i * 6] = x; puff[i * 6 + 1] = mix(high, 0.6f * big, 0.6f * go); puff[i * 6 + 2] = Z + z; puff[i * 6 + 3] = big; puff[i * 6 + 4] = smooth((t - 0.5f - 5.5f * rnd(i, 1)) / 8) * (1 - smooth((go * 1.7f - 0.7f * rnd(i, 4))));
            float ex = m.eye(0) - x, ey = m.eye(1) - high, ez = m.eye(2) - Z - z; puff[i * 6 + 5] = ex * ex + ey * ey + ez * ez;
            int k = i; while (k > 0 && puff[order[k - 1] * 6 + 5] < puff[i * 6 + 5]) { order[k] = order[k - 1]; k--; } order[k] = i;                   // far to near
        }
        for (int i = 0; i < 16; i++) {                                           // the layer that lies on the ground
            float a = i * 2.4f - 0.012f * t, d = 4.3f * (float) Math.sqrt((i + 0.5f) / 16), in = ease((t - 0.5f - 5 * rnd(i, 6)) / 13), side = cos(i * 2.4f) >= 0 ? 1 : -1;
            m.sign(SOFT, false, cos(a) * d + side * 6 * (1 - in), 0.10f + 0.045f * i, Z + sin(a) * d, 0, 1, 0, 2.9f, i, alpha(i % 2 == 0 ? DIM : FOG, 0.62f * smooth((t - 0.5f - 5 * rnd(i, 6)) / 7) * (1 - go)));
        }
        for (int j = 0; j < n; j++) {
            int i = order[j], p = i * 6; float y = puff[p + 1], on = puff[p + 4];
            fog(m, puff[p], y, puff[p + 2], puff[p + 3], blend(blend(DIM, FOG, clamp(y / 1.5f)), 0xFFDCE6EE, clamp((y - 1.0f) / 1.4f) * (0.35f + 0.5f * rnd(i, 8))), 0.62f * on);
        }
        for (int k = 0; k < 7; k++) {                                            // slow bands turn in it
            float r = 1.4f + 0.55f * k, y = 0.45f + 0.24f * ((k * 3) % 7), a = k * 2.1f + t * (0.034f - 0.003f * k), on = smooth((t - 9 - k) / 9) * (1 - go);
            for (int q = 0; q <= 12; q++) { float s = q / 12f, g = a + 2.3f * s, w = r + 0.25f * sin(s * 5 + k); float ex = m.eye(0) - cos(g) * w, ez = m.eye(2) - Z - sin(g) * w, flat = Math.abs(ex * cos(g) + ez * sin(g)) / (float) Math.sqrt(ex * ex + ez * ez + 0.01f); m.point(cos(g) * w, y + 0.16f * sin(s * 6 + t * 0.07f + k), Z + sin(g) * w, 0.30f + 0.55f * sin(PI * s), alpha(k % 2 == 0 ? 0xFFD3DEE8 : DIM, 0.38f * on * smooth(flat * 2.2f - 0.3f) * sin(PI * s))); }
            m.blade(SOFT, false, 0, 0.5f, 0, 1, 0);
        }
        for (int k = 0; k < 5; k++) {                                            // lanterns nobody carries
            float a = k * 1.257f + t * 0.022f * (k % 2 == 0 ? 1 : -1), r = 1.2f + 0.65f * k + 0.7f * sin(t * 0.05f + k * 2), y = 0.85f + 0.35f * sin(t * 0.07f + k * 1.7f) + 0.15f * k, on = smooth((t - 15 - 2.5f * k) / 9) * (1 - smooth((t - 45 - k) / 9)) * (0.72f + 0.28f * sin(t * 0.21f + k * 2.3f));
            m.sprite(SOFT, true, cos(a) * r, y, Z + sin(a) * r, 1.0f, 0, alpha(k % 2 == 0 ? BLUE : 0xFF8FB7A0, 0.30f * on)); m.sprite(SOFT, true, cos(a) * r, y, Z + sin(a) * r, 0.20f, 0, alpha(PALE, 0.30f * on));
        }
        m.hold(-1);
    }

    // ------------------------------------------------------------------ Curtain of Rain
    /** Rain that falls round one person alone, out of a small sign and a few clouds over the hat; at the end it is drawn aside like a curtain. */
    private static void curtain(MagicMesh m, float t) {
        if (t >= 50) return;
        final float TOP = 3.05f, R = 1.34f;
        float part = smooth((t - 33) / 10), gone = smooth((t - 39) / 10), front = clamp((t - 4) / 7), end = 1 - gone;
        m.sigil(SIGN_MISTWALKER, 0, TOP + 0.06f, 0, 0, 1, 0, R * 1.02f, 0.03f * t, 0.10f, clamp(t / 9), clamp((t - 38) / 11), BLUE, PALE);
        for (int i = 0; i < 12; i++) { float a = i * TAU / 12 + 0.018f * t, on = smooth((t - 1 - 0.3f * i) / 7) * end; fog(m, cos(a) * R * 0.94f, TOP + 0.10f + 0.06f * sin(t * 0.1f + i), sin(a) * R * 0.94f, 0.62f + 0.18f * rnd(i, 1), i % 3 == 0 ? DIM : FOG, 0.55f * on); }
        if (front > 0) for (int k = 0; k < 2; k++) {                             // the sheet of rain: two halves, their folds close up when it parts
            int n = m.some(36, 24) / 2 * 2;
            for (int j = 0; j <= 5; j++) for (int i = 0; i <= n; i++) {
                float c = i / (float) n, q = c <= 0.5f ? c * 2 : 2 - c * 2, side = c <= 0.5f ? 1 : -1, g = PI * mix(q, 0.36f + 0.24f * q, part), h = j < 2 ? j * 0.12f : 0.12f + 0.22f * (j - 1), y = TOP * (1 - h), r = R * (1 + 0.05f * h + (0.018f + 0.075f * part) * sin(c * 88) + 0.02f * sin(c * 25 + t * 0.12f)) + 0.06f * k;
                float on = clamp((front * 1.15f - h) * 6) * end * (1 - 0.72f * part) * (k == 0 ? 0.46f : 0.40f) * smooth(h * 5) * (0.75f + 0.25f * sin(PI * h)) * (0.85f + 0.15f * sin(c * 63 + 2 * k));
                m.node(sin(g) * r * side, y, cos(g) * r, c * 15 + 0.37f * k, y * 0.35f + t * (0.13f + 0.05f * k), alpha(k == 0 ? blend(BLUE, FOG, 0.45f) : PALE, on));
            }
            m.net(STREAK, k == 1, n + 1);
        }
        for (int i = 0, n = m.some(46, 20); i < n; i++) {                        // drops in it, and rings on the ground
            float v = t * 0.105f + rnd(i, 2), p = frac(v), g = PI * mix(rnd(i, 3), 0.36f + 0.24f * rnd(i, 3), part) * (i % 2 == 0 ? 1 : -1), r = R * (0.95f + 0.13f * rnd(i, 4)), on = smooth((t - 5 - 5 * rnd(i, 5)) / 2) * end;
            if (p < 0.7f) rain(m, sin(g) * r, TOP * (1 - p / 0.7f), cos(g) * r, 0, -0.42f, 0, 0.022f, on * clamp((p - 0.13f) * 12), i % 5 != 0); else if (t > 9) ripple(m, sin(g) * r, cos(g) * r, 0.36f, (p - 0.7f) / 0.3f, alpha(PALE, on));
        }
        float wet = smooth((t - 8) / 5) * end;                                    // the ground is wet, and rings run over it
        for (int k = 0; k < 2; k++) { float u = frac((t - 9) / 13 + 0.5f * k); if (t > 9) pond(m, 0, 0.045f, 0, R * (0.75f + 0.95f * u), 0.055f, 28, alpha(k == 0 ? PALE : BLUE, wet * (1 - u))); }
        for (int i = 0; i <= 5; i++) { float h = i / 5f; m.ring(0.05f + 1.75f * h, 0.42f + 0.14f * sin(PI * h) + 0.30f * smooth((h - 0.72f) / 0.2f) * (1 - smooth((h - 0.93f) / 0.07f)), alpha(PALE, 0.62f * smooth((t - 9) / 5) * end * sin(PI * clamp(0.1f + 0.8f * h)))); }
        m.turned(FLAME, true, 0, 0, 0, 0, 1, 0, 14, 2, 1.2f, t * 0.03f, t * 0.01f, 0.2f, RIM);                                                     // their outline swims
        for (int i = 0; i < 20; i++) {                                           // the brim: drops run off it all the time, and one whole ring of them when it is pulled down
            float a = TAU * i / 20, u = t - 11 - 0.4f * rnd(i, 7);
            if (u > 0 && u < 16) { float v = 0.085f, y = 1.74f + 0.06f * u - 0.0165f * u * u, r = 0.76f + v * u; if (y > 0.05f) m.streak(LICK, true, cos(a) * r, y, sin(a) * r, cos(a) * 0.13f, 0.12f - 0.07f * u, sin(a) * 0.13f, 0.042f, alpha(BLUE, 0.9f), alpha(SILVER, 1)); else ripple(m, cos(a) * r, sin(a) * r, 0.32f, (u - 12.2f) / 4, PALE); }
            float p = frac(t * 0.06f + rnd(i, 8)) * 1.5f;
            if (i % 2 == 0 && p < 1 && t > 6) m.streak(LICK, true, cos(a + 0.15f) * 0.75f, 1.74f * (1 - p * p), sin(a + 0.15f) * 0.75f, 0, -0.06f - 0.22f * p, 0, 0.038f, alpha(BLUE, 0.7f * end), alpha(SILVER, 0.9f * end * smooth((t - 6) / 4)));
        }
    }

    // ------------------------------------------------------------------ Reed Step
    /** How far they have run after t ticks: the picture runs with them, so what stands on the ground goes back. */
    private static float ran(float t) { float u = clamp((t - 11) / 5); return 0.62f * Math.min(t, 11) + 1.55f * (1 - (1 - u) * (1 - u)); }

    /** Three steps on water that is not there; beside each of them reeds and cattails shoot up and bow in the wind of the run. */
    private static void reedStep(MagicMesh m, float t) {
        if (t >= 30) return;
        for (int k = 0; k < 3; k++) {
            float at = 2 + 3.2f * k, z = 0.3f + ran(at) - ran(t), u = t - at, x = k % 2 == 0 ? 0.12f : -0.12f, end = 1 - smooth((t - 19 - k) / 8);
            if (u > 0) {                                                         // the water opens
                for (int j = 0; j < 3; j++) { float q = clamp((u - 1.7f * j) / 13); if (q > 0 && q < 1) pond(m, x, 0.05f + 0.004f * j, z, 0.15f + 1.55f * ease(q), 0.075f * (1 - 0.5f * q), 21, alpha(j == 0 ? SILVER : j == 1 ? PALE : BLUE, 1 - q * q)); }
                float q = clamp(u / 15); m.ring(0, 0.02f, alpha(BLUE, 0.85f * (1 - q))); m.ring(0, 1.35f * ease(q), alpha(BLUE, 0)); m.turned(FLAME, false, x, 0.03f, z, 0, 1, 0, 14, 3, 0.9f, -q, 0, 0.3f, EVEN);
                crown(m, x, z, 0.5f, 0.42f, u / 5, 6); spray(m, x, 0.05f, z, 7, 0.10f, 0.40f, u, 40 + k);
            }
            for (int s = -1; s <= 1; s += 2) {
                boolean tall = (s > 0) == (k % 2 == 0); float up = u + 1.8f - (tall ? 0 : 0.7f), rise = ease(up / 4.5f), side = tall ? 0.98f : 0.86f, h = tall ? 2.55f : 1.95f, big = tall ? 0.94f : 0.98f, px = s * side + x, pz = z + (tall ? 0.25f : -0.3f) + 0.1f * k;
                if (up <= 0 || end <= 0) continue;
                float pass = up - 3.4f, wind = pass <= 0 ? -0.16f * smooth(up / 3) : 0.62f * (float) Math.exp(-pass * 0.13f) * sin(clamp(pass / 2.2f) * 1.571f + Math.max(0, pass - 2.2f) * 0.62f), out = 0.16f * s * (0.4f + 0.6f * (float) Math.exp(-Math.max(0, pass) * 0.15f));
                float a = sin(out), c = sin(wind), b = (float) Math.sqrt(Math.max(0.1f, 1 - a * a - c * c)), g = k * 2.1f + s, sx = cos(g), sz = sin(g), dot = sx * a + sz * c, qx = sx - dot * a, qy = -dot * b, qz = sz - dot * c, l = (float) Math.sqrt(qx * qx + qy * qy + qz * qz), low = (1 - rise) * h + (1 - end) * h * 0.35f;
                Props.thing(m, KIT_MISTWALKER, tall ? MistwalkerModels.REEDS : MistwalkerModels.REEDS_LOW, px - a * low * big, -b * low * big, pz - c * low * big, a, b, c, qx / l, qy / l, qz / l, big, low, 9, 1, 0.55f * (1 - end), REED, 1 - end);
                float dip = clamp(up / 7); if (dip < 1) pond(m, px, 0.055f, pz, 0.12f + 0.55f * ease(dip), 0.05f, 12, alpha(PALE, 1 - dip));
            }
        }
        float blow = smooth(t / 3) * (1 - smooth((t - 10) / 6));                  // the slipstream
        if (blow > 0) for (int i = 0; i < 9; i++) {
            float v = frac(t * 0.075f + rnd(i, 5)), side = i % 2 == 0 ? 1 : -1, x = side * (0.42f + 0.55f * rnd(i, 6)), y = 0.25f + 1.6f * rnd(i, 7);
            for (int q = 0; q <= 9; q++) { float s = q / 9f, z = 2.6f - 7.2f * v - 2.6f * s; m.point(x + side * 0.16f * sin(z * 1.2f + i), y + 0.12f * sin(z * 1.6f + 2 * i), z, (i % 3 == 0 ? 0.045f : 0.22f) * sin(PI * s), alpha(i % 3 == 0 ? SILVER : i % 3 == 1 ? FOG : PALE, (i % 3 == 0 ? 0.8f : 0.45f) * blow * sin(PI * s) * sin(PI * v))); }
            m.ribbon(i % 3 == 0 ? RIBBON : SOFT, i % 3 != 1, i % 3 == 0 ? 1.2f : 0, i % 3 == 0 ? -t * 0.05f : 0.5f);
        }
    }

    // ------------------------------------------------------------------ Three Drops
    /** Where they fall in a picture without a game: x, z. */
    private static final float[] FOES = {-4, 10.5f, 0, 12, 4, 10};

    /** Three drops as big as a head hang over them and mirror the sky; they tremble, stretch and are bolts, and a ring stays standing in the air where each one was. */
    private static void threeDrops(MagicMesh m, float t) {
        if (t >= 40) return;
        for (int i = 0; i < 3; i++) {
            float hx = (1 - i) * 1.22f, hy = i == 1 ? 2.95f : 2.42f, hz = i == 1 ? 1.0f : 1.25f, tx, ty, tz;
            if (m.places > 0) { int p = i % m.places * 3; tx = m.place[p]; ty = m.place[p + 1] + 1.1f; tz = m.place[p + 2]; } else { tx = FOES[(2 - i) * 2]; ty = 1.1f; tz = FOES[(2 - i) * 2 + 1]; }
            float dx = tx - hx, dy = ty - hy, dz = tz - hz, l = Math.max(0.5f, (float) Math.sqrt(dx * dx + dy * dy + dz * dz)), go = 10.4f + 0.4f * i;
            dx /= l; dy /= l; dz /= l;
            float born = ease((t - 0.8f * i) / 7.5f), pull = smooth((t - go + 2.2f) / 2.6f), fly = clamp((t - go) / (13 - go));
            fly *= 0.35f + 0.65f * fly;
            if (t < 9) for (int q = 0; q < 9; q++) {                             // mist runs together
                float v = clamp((t - 0.8f * i - 3 * rnd(q + 9 * i, 1)) / 5), y = 1 - 2 * (q + 0.5f) / 9, w = (float) Math.sqrt(1 - y * y), g = q * 2.4f + 2 * v, r = 1.25f * (1 - v) * (1 - v) + 0.2f;
                if (v > 0 && v < 1) m.streak(LICK, q % 2 == 0, hx + cos(g) * w * r, hy + y * r, hz + sin(g) * w * r, -cos(g) * w * 0.22f, -y * 0.22f, -sin(g) * w * 0.22f, 0.07f, alpha(BLUE, 0.7f), alpha(PALE, sin(PI * v)));
            }
            if (t > 0.8f * i && t < 13) {
                float shake = smooth((t - 6) / 3) * (1 - pull), wob = 0.11f * shake * sin(t * 2.4f + i * 2) + 0.04f * sin(t * 0.8f + i), x = hx + dx * l * fly, y = hy + 0.05f * sin(t * 0.35f + i) + dy * l * fly, z = hz + dz * l * fly;
                bead(m, x, y, z, dx, dy, dz, 0.36f * born, pull, wob, born);
            }
            float left = clamp((t - go) / 15);
            if (t > go && left < 1) {                                             // what stays: a ring in the air, and the way it went
                float r = 0.30f + 0.38f * ease(left), on = 1 - left * left; frame(dx, dy, dz);
                pic(m, true, hx, hy, hz, f[0] * r, f[1] * r, f[2] * r, f[3] * r, f[4] * r, f[5] * r, alpha(BLUE, 0.7f * on));
                for (int j = 0; j < 2; j++) { float w = r * (j == 0 ? 0.92f : 1.32f) * (j == 0 ? 1 : ease(left * 1.4f)); for (int q = 0; q <= 22; q++) { float g = TAU * q / 22, c = cos(g) * w, s = sin(g) * w; m.point(hx + f[0] * c + f[3] * s, hy + f[1] * c + f[4] * s, hz + f[2] * c + f[5] * s, 0.036f * (1 - 0.6f * left), alpha(j == 0 ? SILVER : BLUE, on * (j == 0 ? 1 : 0.7f))); } m.ribbon(RIBBON, true, 4, 0.02f * t); }
                float thin = 1 - clamp((t - go - 2) / 9);
                if (thin > 0) for (int k = 0; k < 2; k++) {
                    for (int q = 0; q <= 12; q++) { float s = q / 12f * fly, w = 0.10f * sin(s * 14 - t * 0.5f + 3 * k) * (1.2f - thin); m.point(hx + dx * l * s + f[0] * w, hy + dy * l * s + f[1] * w - 0.5f * (1 - thin) * (1 - thin), hz + dz * l * s + f[2] * w, (k == 0 ? 0.15f : 0.05f) * (0.35f + 0.65f * thin), alpha(k == 0 ? BLUE : SILVER, thin * (0.25f + 0.75f * q / 12f))); }
                    m.ribbon(RIBBON, k == 1, 5, -t * 0.12f);
                }
            }
            float u = t - 13;
            if (u > 0 && u < 20) {                                               // it bursts on the foe
                float o = clamp(u / 7), gy = Math.max(0, ty - 1.1f);
                if (o < 1) { m.light(tx, ty, tz, 1.1f * (1 - o), PALE, 1 - o); m.wave(tx - dx * 0.3f, ty, tz - dz * 0.3f, dx, dy, dz, 1.5f, o, PALE); m.sprite(SPARK, true, tx, ty, tz, 1.2f * (1 - o), 0, alpha(SILVER, 1 - o)); }
                if (gy < 0.6f) { crown(m, tx, tz, 0.95f, 0.8f, u / 9, 12); if (u < 12) pond(m, tx, 0.05f, tz, 0.3f + 1.3f * ease(u / 12), 0.06f, 20, alpha(PALE, 1 - u / 12)); }
                spray(m, tx, ty, tz, 9, 0.12f, 0.30f, u, 60 + i);
            }
        }
        float click = clamp((t - 11) / 4); if (click > 0 && click < 1) { m.light(FX, 1.567f, 1.25f, 0.55f * (1 - click), PALE, 1 - click); }
    }

    /** Two directions across a third, into {@link #f} 0-5. */
    private static void frame(float dx, float dy, float dz) {
        float h = Math.max(1e-3f, (float) Math.sqrt(dx * dx + dz * dz));
        f[0] = dz / h; f[1] = 0; f[2] = -dx / h; f[3] = dy * f[2]; f[4] = dz * f[0] - dx * f[2]; f[5] = -dy * f[0];
    }

    private static final int[] MIRROR = {0xFF1B2C38, 0xFF2A4450, 0xFF4B6A78, 0xFFE9F3FA, 0xFFB4D2EA, 0xFF7FAEDB, 0xFF5688C2, 0xFF3D6CA8, 0xFF325C96};

    /** The drop: a firm mirror (the ground below, a white rim of sky, blue above) that is drawn out along its way, with a bright skin. */
    private static void bead(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float r, float pull, float wob, float on) {
        if (r < 0.02f) return;
        float ax = dx * pull, ay = mix(1, dy, pull), az = dz * pull, l = Math.max(0.05f, (float) Math.sqrt(ax * ax + ay * ay + az * az)), thin = (1 - 0.52f * pull) * (1 - wob * 0.6f), tail = (1 + 2.6f * pull) * (1 + wob), head = (1 + 0.7f * pull) * (1 + wob);
        ax /= l; ay /= l; az /= l;
        for (int k = 0; k < 2; k++) {
            float more = k == 0 ? 1 : 1.07f;
            for (int i = 0; i <= 8; i++) {
                float g = PI * i / 8, c = -cos(g), w = sin(g), tip = pull < 0.02f ? w * (1 - 0.20f * clamp(c) * clamp(c)) : w * mix(1, c < 0 ? 1 - 0.55f * c * c : 1, pull);      // hanging it is a little pointed on top; flying it has a tail
                m.ring(c * r * (c < 0 ? tail : head) * more, Math.max(0.002f, tip * r * thin * more), k == 0 ? alpha(blend(MIRROR[i], i > 4 ? PALE : BLUE, 0.45f * pull), 1) : alpha(blend(PALE, SILVER, i / 8f), 0.75f * on));
            }
            m.turned(k == 0 ? MOON : FLAME, k == 1, x, y, z, ax, ay, az, 12, 2, 1, 0, 0.3f, 0, k == 0 ? EVEN : RIM);
        }
        float ex = m.eye(0) - x, ey = m.eye(1) - y, ez = m.eye(2) - z, d = Math.max(0.1f, (float) Math.sqrt(ex * ex + ey * ey + ez * ez)); m.facing(x, y, z, f);
        float gx = x + ex / d * r * 1.08f + (f[3] * -0.40f + f[6] * 0.42f) * r, gy = y + ey / d * r * 1.08f + f[7] * 0.42f * r, gz = z + ez / d * r * 1.08f + (f[5] * -0.40f + f[8] * 0.42f) * r;
        m.sprite(SOFT, true, gx, gy, gz, r * 0.55f, 0, alpha(SILVER, on * (1 - 0.4f * pull))); m.halo(x, y, z, r * 1.2f, r * 2.3f, alpha(BLUE, 0.32f * on));
    }

    // ------------------------------------------------------------------ Heron Strike
    private static final float HZ = 8, HS = 1.12f, AX = 1.30f, AZ = 2.20f, HIP = 1.55f;
    /** The bird's own forward and side in the caster's frame, where it stands, how high it has risen, how far its body leans over. */
    private static float hfx, hfz, hy, lean;

    /** From the bird's own frame (forward, up) to the caster's: y and z of the body when it leans round its hips. */
    private static float by(float y, float z) { return hy + HS * (HIP + (y - HIP) * cos(lean) - z * sin(lean)); }
    private static float bz(float y, float z) { return HS * (z * cos(lean) + (y - HIP) * sin(lean)); }

    /** A pool opens; a grey heron of mist, twice as tall as a man, stands up out of it, looks round, and stabs down once. Then it opens its wings and goes up as mist. */
    private static void heron(MagicMesh m, float t) {
        if (t >= 52) return;
        m.hold(HZ);
        float open = ease(t / 9), dry = smooth((t - 38) / 12), wet = 1 - dry;
        for (int k = 0; k < 3; k++) m.sign(SOFT, false, 0, 0.02f + 0.008f * k, HZ, 0, 1, 0, (5.2f - 0.9f * k) * open, k, alpha(k == 0 ? DEEP : 0xFF16293C, 0.80f * wet));      // the pool: dark and still
        m.ring(0, 0.05f * open, alpha(BLUE, 0.12f * wet * open)); m.ring(0, 1.8f * open, alpha(BLUE, 0.32f * wet * open)); m.ring(0, 2.7f * open, alpha(BLUE, 0.24f * wet * open)); m.ring(0, 3.05f * open, alpha(PALE, 0));
        m.turned(FLAME, true, 0, 0.045f, HZ, 0, 1, 0, 26, 5, 1.2f, t * 0.012f, t * 0.005f, 0.3f, EVEN);
        m.sigil(SIGN_MISTWALKER, 0, 0.08f, HZ, 0, 1, 0, 2.75f * (0.6f + 0.4f * open), -0.022f * t, 0.03f, clamp(t / 12), clamp((t - 21) / 9), alpha(PALE, 0.85f), alpha(SILVER, 0.7f));
        for (int k = 0; k < 4; k++) { float u = frac(t / 15 + k * 0.25f), z0 = k % 2 == 0 ? 0 : AZ, x0 = k % 2 == 0 ? 0 : AX; pond(m, x0, 0.06f, HZ + z0, 0.2f + (k % 2 == 0 ? 2.6f : 1.0f) * u, 0.045f, k % 2 == 0 ? 26 : 16, alpha(PALE, 0.8f * open * wet * (1 - u))); }

        float d = (float) Math.sqrt(AX * AX + AZ * AZ); hfx = -AX / d; hfz = -AZ / d;
        float rise = ease((t - 4) / 10), back = smooth((t - 15.5f) / 2.6f), stab = clamp((t - 18.2f) / 1.8f), heave = smooth((t - 23) / 6), wing = smooth((t - 26) / 7), gone = smooth((t - 33.5f) / 4.5f);
        stab = stab * stab * (1 - heave); back *= 1 - clamp((t - 18.2f) / 1.4f);
        hy = -4.9f * (1 - rise) + 1.5f * smooth((t - 29) / 18); lean = -0.10f * back + 0.42f * stab - 0.16f * wing;
        if (rise > 0 && gone < 1) bird(m, t, rise, back, stab, wing, gone);

        float u = t - 20;                                                        // the stab
        if (u > 0) {
            crown(m, 0, HZ, 1.7f, 1.7f, u / 11, 20); crown(m, 0, HZ, 0.8f, 2.4f, (u - 1) / 8, 12); spray(m, 0, 0.1f, HZ, m.some(26, 12), 0.17f, 0.62f, u, 80);
            float o = clamp(u / 9); if (o < 1) { m.light(0, 0.35f, HZ, 1.9f * (1 - o), PALE, 1 - o); m.wave(0, 0.1f, HZ, 0, 1, 0, 3.3f, o, SILVER); }
        }
        for (int i = 0, n = m.some(16, 8); i < n; i++) {                         // mist: round its legs first, later all of it goes up
            float a = i * 2.4f + 0.03f * t, up = smooth((t - 30 - 5 * rnd(i, 1)) / 16), on = smooth((t - 2 - 4 * rnd(i, 2)) / 6) * (1 - smooth((t - 38 - 8 * rnd(i, 3)) / 6)), r = 0.5f + 1.7f * rnd(i, 4);
            fog(m, AX * 0.75f + cos(a) * r, 0.25f + 0.35f * rnd(i, 5) + 4.6f * up * (0.5f + 0.5f * rnd(i, 6)), HZ + AZ * 0.75f + sin(a) * r, 0.75f + 0.5f * rnd(i, 7) + 0.7f * up, i % 3 == 0 ? DIM : FOG, 0.38f * on);
        }
        float veil = smooth((t - 29.5f) / 5), rising = clamp((t - 35) / 16), sx = hfz, sz = -hfx;
        if (veil > 0) for (int i = 0, n = m.some(46, 20); i < n; i++) {          // it turns to mist where it stands: neck, body and both wings; then the mist goes up, the head first
            float k = rnd(i, 11), q = i % 3 == 0 ? 0 : (i % 3 == 1 ? 1 : -1) * (0.35f + 2.35f * k), high = i % 3 == 0 ? 1.0f + 3.3f * k : 2.75f - 0.10f * q * q, ahead = i % 3 == 0 ? mix(-0.55f, 0.80f, smooth(k * 2.2f)) : 0.15f;
            float go = smooth(rising * 1.5f - 0.5f * (1 - high / 4.3f) * rnd(i, 12)), turn = 0.9f * go * (1 + 0.4f * rnd(i, 13)), c = cos(turn), s = sin(turn), wx = sx * q + hfx * ahead, wz = sz * q + hfz * ahead, near = 1 - 0.45f * go, px = AX + (wx * c - wz * s) * near, py = hy + HS * high + 2.4f * go, pz = HZ + AZ + (wx * s + wz * c) * near; m.facing(px, py, pz, f);
            fog(m, px + f[0] * 0.45f, py + f[1] * 0.45f, pz + f[2] * 0.45f, (i % 3 == 0 ? 0.70f : 0.62f) + 0.25f * rnd(i, 14) + 0.75f * go, i % 4 == 0 ? DIM : i % 4 == 1 ? 0xFFDCE6EE : FOG, 0.55f * veil * (1 - smooth(rising * 1.35f - 0.35f * rnd(i, 15))));
        }
        m.hold(-1);
    }

    private static void bird(MagicMesh m, float t, float rise, float back, float stab, float wing, float gone) {
        float sx = hfz, sz = -hfx, clip = Math.max(-9, -hy / HS), pale = 0.27f + 0.5f * gone, uy = cos(lean), uz = sin(lean);
        float ox = AX + hfx * (bz(0, 0)), oy = by(0, 0), oz = HZ + AZ + hfz * bz(0, 0);
        Props.thing(m, KIT_MISTWALKER, MistwalkerModels.LEGS, AX, hy, HZ + AZ, 0, 1, 0, sx, 0, sz, HS, clip, 9, 1, pale, PALE, clamp(gone * 2));
        Props.thing(m, KIT_MISTWALKER, MistwalkerModels.BODY, ox, oy, oz, hfx * uz, uy, hfz * uz, sx, 0, sz, HS, rise < 1 ? clip : -9, 9, 1, pale, PALE, clamp(gone * 1.5f));
        // the neck: an S at rest, drawn back before the stab, one long line down in it
        float b0y = by(2.46f, 0.52f), b0z = bz(2.46f, 0.52f), wait = t * 0.10f, nod = 0.03f * sin(wait);
        float c1y = hy + HS * mix(mix(2.72f, 2.62f, back), 2.30f, stab), c1z = HS * mix(mix(1.62f, 1.70f, back), 1.75f, stab), c2y = hy + HS * mix(mix(3.02f, 3.30f, back), 1.95f, stab), c2z = HS * mix(mix(-0.25f, -0.95f, back), 2.10f, stab), ey = hy + HS * mix(mix(3.78f + nod, 3.62f, back), 1.18f, stab), ez = HS * mix(mix(0.66f, 0.10f, back), 1.92f, stab);
        int rows = 11, round = 7; float gn = clamp(gone * 1.35f);
        for (int i = 0; i <= rows; i++) {
            float k = i / (float) rows, q = 1 - k, y = q * q * q * b0y + 3 * q * q * k * c1y + 3 * q * k * k * c2y + k * k * k * ey, z = q * q * q * b0z + 3 * q * q * k * c1z + 3 * q * k * k * c2z + k * k * k * ez;
            float ty = 3 * (q * q * (c1y - b0y) + 2 * q * k * (c2y - c1y) + k * k * (ey - c2y)), tz = 3 * (q * q * (c1z - b0z) + 2 * q * k * (c2z - c1z) + k * k * (ez - c2z)), l = Math.max(1e-3f, (float) Math.sqrt(ty * ty + tz * tz)), ny = -tz / l, nz = ty / l, r = HS * (0.165f - 0.115f * smooth(k * 1.7f) + 0.045f * smooth((k - 0.72f) / 0.28f));
            for (int j = 0; j <= round; j++) {
                float g = TAU * j / round, c = -cos(g), s = sin(g), n1 = c * nz, wx = sx * s + hfx * n1, wy = c * ny, wz = sz * s + hfz * n1, lit = 0.80f + 0.15f * wy + 0.17f * (wx * 0.55f - wz * 0.83f);
                int col = blend(blend(0xFF000000, 0xFFFFFFFF, lit), PALE, pale);
                m.node(AX + hfx * z + wx * r, Math.max(0.02f, y + wy * r), HZ + AZ + hfz * z + wz * r, 0.5f + 0.5f * (j / (float) round) * 0.99f + 0.002f, 0.004f + 0.24f * k, alpha(col, clamp(2.3f * (1 - gn) - 1.2f * k)));
            }
        }
        m.net(KIT_MISTWALKER, false, round + 1);
        // the head looks to one side, then to the other, then straight down its beak
        float look = 0.75f * sin(clamp((t - 11) / 5.5f) * TAU) * (1 - back) * (1 - stab), down = mix(mix(0.10f, 0.32f, back), 1.22f, stab), cd = cos(down), sd = sin(down), c = cos(look), s = sin(look), fx = hfx * c + sx * s, fz = hfz * c + sz * s, qx = fz, qz = -fx;
        Props.thing(m, KIT_MISTWALKER, MistwalkerModels.HEAD, AX + hfx * ez, ey, HZ + AZ + hfz * ez, fx * sd, cd, fz * sd, qx, 0, qz, HS, rise < 1 ? -ey / HS : -9, 9, 1, pale, PALE, clamp(gone * 1.5f));
        if (wing <= 0) return;
        float beat = 0.55f * sin((t - 27) * 0.30f) * wing, spread = mix(1.25f, 0.10f, wing), size = HS * (0.45f + 0.55f * wing);
        for (int k = 1; k >= -1; k -= 2) {                                       // the wings come round from behind and beat once, slowly
            float sw = sin(spread), cw = cos(spread), rb = 0.45f * (1 - wing) + 0.30f - beat, cr = cos(rb), sr = sin(rb), wx = (sx * k * cw - hfx * sw), wz = (sz * k * cw - hfz * sw);
            float px = wx * cr, py = sr, pz = wz * cr, vx = -wx * sr, vy = cr, vz = -wz * sr, bY = by(2.40f, 0.12f), bZ = bz(2.40f, 0.12f);
            Props.thing(m, KIT_MISTWALKER, k > 0 ? MistwalkerModels.WING_L : MistwalkerModels.WING_R, AX + hfx * bZ + sx * 0.22f * k, bY, HZ + AZ + hfz * bZ + sz * 0.22f * k, vx, vy, vz, px * k, py * k, pz * k, size, -9, 9, 1, pale, PALE, clamp(gone * 1.8f));
        }
    }
}
