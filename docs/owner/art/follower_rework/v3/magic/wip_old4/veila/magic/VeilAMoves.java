package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;
import static com.newuniverse.nusmp.vfx.client.follower.magic.VeilAModels.*;

/**
 * Nine attacks of the Veil-Dancer Empress (docs/owner/art/follower_rework/new_effects_4.md, section veila): one method each, all with their own solid things from Blender ({@link VeilAModels}, made by veil_empress/kit/veila_kit.py).
 * The poses and the tables of where nock, fist and free hand are come from veil_empress/effects/va.py. Nothing is allocated while drawing. Render thread only.
 */
final class VeilAMoves {
    private VeilAMoves() {}
    static final java.util.Set<String> MOVES = java.util.Set.of("veil_petal_shot", "veil_pearl_mirror", "veil_rosebloom_heal", "veil_light_woven_volley", "veil_rose_thorn_snare", "veil_silver_veil_dance", "veil_moonbeam_arrow", "veil_pearl_rain", "veil_mirror_lake");
    private static final float PI = 3.14159f, TAU = 6.28319f;
    private static final int KIT = KIT_VEILA, WHITE = 0xFFFFFFFF;

    static boolean draw(String move, MagicMesh m, float t) {
        if (t <= 0) return MOVES.contains(move);
        switch (move) {
            case "veil_petal_shot" -> petals(m, t);
            case "veil_pearl_mirror" -> mirror(m, t);
            case "veil_rosebloom_heal" -> roses(m, t);
            case "veil_light_woven_volley" -> loom(m, t);
            case "veil_rose_thorn_snare" -> snare(m, t);
            case "veil_silver_veil_dance" -> dance(m, t);
            case "veil_moonbeam_arrow" -> moonbeam(m, t);
            case "veil_pearl_rain" -> pearls(m, t);
            case "veil_mirror_lake" -> lake(m, t);
            default -> { return false; }
        }
        return true;
    }

    // ------------------------------------------------------------------ hands and tools
    /** A place, a direction, and the way a thing lies: scratch, filled anew before every use. */
    private static final float[] p = new float[3], q = new float[3], d = new float[3], s = new float[3], f = new float[10];

    /** Where a hand is at a moment, from its table (one row a tick). */
    private static void at(float[] table, float t, float[] out) {
        float x = Math.max(0, Math.min(table.length / 3 - 1.001f, t)); int i = (int) x;
        for (int k = 0; k < 3; k++) out[k] = mix(table[i * 3 + k], table[i * 3 + 3 + k], x - i);
    }
    /** A thing on its foot, its front turned by yaw, leaning over to its front by pitch; {@code wide} squeezes it across. */
    private static void put(MagicMesh m, Props.Model o, float x, float y, float z, float yaw, float pitch, float scale, float wide, float from, float to, float hot, int light, float gone) {
        float sy = sin(yaw), cy = cos(yaw), sp = sin(pitch), cp = cos(pitch);
        Props.thing(m, KIT, o, x, y, z, sy * sp, cp, cy * sp, cy * wide, 0, -sy * wide, scale, from, to, 1, hot, light, gone);
    }
    private static void put(MagicMesh m, Props.Model o, float x, float y, float z, float yaw, float pitch, float scale) { put(m, o, x, y, z, yaw, pitch, scale, 1, -99, 99, 0, 0, 0); }
    /** A thing whose own y axis lies along a direction (arrows, flowers). */
    private static void along(MagicMesh m, Props.Model o, float x, float y, float z, float dx, float dy, float dz, float roll, float scale, float wide, float from, float to, float hot, int light, float gone) {
        float l = len(dx, dy, dz); if (l < 1e-4f) { dy = 1; l = 1; }
        dx /= l; dy /= l; dz /= l;
        float ax = dz, ay = 0, az = -dx, h = (float) Math.sqrt(ax * ax + az * az);
        if (h < 0.02f) { ax = 1; az = 0; h = 1; }
        ax /= h; az /= h;
        float bx = ay * dz - az * dy, by = az * dx - ax * dz, bz = ax * dy - ay * dx, c = cos(roll) * wide, e = sin(roll) * wide;
        Props.thing(m, KIT, o, x, y, z, dx, dy, dz, ax * c + bx * e, ay * c + by * e, az * c + bz * e, scale, from, to, 1, hot, light, gone);
    }
    private static float len(float x, float y, float z) { return (float) Math.sqrt(x * x + y * y + z * z); }
    /** Light that is seen by day too: a coloured body, light on top of it, a white heart. */
    private static void puff(MagicMesh m, float x, float y, float z, float r, int body, int lit, float k) {
        if (k <= 0.01f) return;
        m.sprite(SOFT, false, x, y, z, r, 0, alpha(body, 0.85f * k)); m.sprite(SOFT, true, x, y, z, r * 0.72f, 0, alpha(lit, 0.8f * k)); m.sprite(SOFT, true, x, y, z, r * 0.3f, 0, alpha(WHITE, 0.75f * k));
    }
    /** A firm round disc that faces you. */
    private static void disc(MagicMesh m, float x, float y, float z, float r, int argb) {
        if (r <= 0.004f) return;
        m.ring(0, 0.001f, argb); m.ring(0, r, argb); m.turned(MOON, false, x, y, z, m.eye(0) - x, m.eye(1) - y, m.eye(2) - z, r > 0.2f ? 14 : 6, 1, 1, 0, 0, 0, EVEN);
    }
    /** One knot of a firm net, its picture taken from a cell of the sheet. */
    private static void knot(MagicMesh m, float x, float y, float z, int cx, int cy, int w, int h, float u, float v, int argb) { m.node(x, y, z, (cx + 0.3f + (w - 0.6f) * u) / 256f, (cy + 0.3f + (h - 0.6f) * v) / 256f, argb); }
    private static int grey(float k) { int v = Math.max(0, Math.min(255, (int) (255 * k))); return 0xFF000000 | v << 16 | v << 8 | v; }
    private static int tint(int argb, float k) { return argb & 0xFF000000 | Math.min(255, (int) ((argb >> 16 & 255) * k)) << 16 | Math.min(255, (int) ((argb >> 8 & 255) * k)) << 8 | Math.min(255, (int) ((argb & 255) * k)); }
    /** Which way you stand from a place, as a yaw. */
    private static float seen(MagicMesh m, float x, float z) { return (float) Math.atan2(m.eye(0) - x, m.eye(2) - z); }
    private static float turnTo(float yaw, float most) { yaw = (float) Math.atan2(sin(yaw), cos(yaw)); return Math.max(-most, Math.min(most, yaw)); }
    /** The spot a volley goes to: the middle of the foes. */
    private static void spot(MagicMesh m, float z) {
        int n = m.foes(); p[0] = p[1] = 0; p[2] = z;
        if (n <= 0) return;
        p[2] = 0; for (int i = 0; i < n; i++) for (int k = 0; k < 3; k++) p[k] += m.place[i * 3 + k] / n;
    }
    private static void foe(MagicMesh m, int i, float z) {
        int n = m.foes(); if (n > 0) { i %= n; q[0] = m.place[i * 3]; q[1] = m.place[i * 3 + 1]; q[2] = m.place[i * 3 + 2]; }
        else { q[0] = n == 0 ? 0 : -1.6f + 1.6f * (i % 3); q[1] = 0; q[2] = z + (n == 0 ? 0 : (i % 2) * 1.4f); }
    }

    // ================================================================== Petal Shot
    private static final float[] PS_NOCK = {-0.524f, 0.888f, 0.027f, -0.349f, 0.956f, 0.283f, 0.100f, 1.246f, 0.428f, 0.273f, 1.431f, 0.313f, 0.275f, 1.431f, 0.298f, 0.275f, 1.431f, 0.266f, 0.292f, 1.430f, 0.215f, 0.373f, 1.429f, 0.116f, 0.387f, 1.429f, 0.096f, 0.393f, 1.447f, 0.491f};
    private static final float[] PS_HIT = {14, 15.5f, 17, 18.5f, 20};
    private static void petals(MagicMesh m, float t) {
        if (t > 1.5f && t < 10.2f) {                                             // five arrows, each one rolled petal, lie on the string in one bundle
            float fly = clamp((t - 8) / 2.2f), grow = smooth((t - 1.5f) / 2.5f), open = 0.03f + 0.09f * fly, sc = 0.54f * grow + 0.18f * fly;
            at(PS_NOCK, Math.min(t, 8), p); float z = p[2] + 2.4f * fly;
            for (int i = 0; i < 5; i++) { float a = TAU * i / 5 + 0.3f + fly, c = cos(a), e = sin(a); along(m, ROLLED, p[0] + c * open, p[1] + e * open, z, c * (0.05f + 0.5f * fly), e * (0.05f + 0.5f * fly), 1, a, sc, 1.05f, -99, 99, 0, 0, 0); }
            if (t > 4) puff(m, p[0], p[1], z + 0.75f, 0.34f + 0.7f * fly, 0xFF8E1245, 0xFFFF8FB8, 0.55f * smooth((t - 4) / 3));
        }
        int n = Math.max(1, m.places < 0 ? 3 : m.foes());
        for (int i = 0; i < 5; i++) {                                            // the ribs of the umbrella
            float hit = PS_HIT[i], u = clamp((t - 9.6f) / (hit - 9.6f)), tail = clamp((t - hit) / 3);
            if (t < 9.6f || tail >= 1) continue;
            foe(m, i, 8); float a = TAU * i / 5 + 1.5708f, rx = cos(a) * 3.4f, ry = sin(a) * 2.6f + 1.0f;
            for (int j = 0; j < 7; j++) {                                        // its trail: a broad rose band that thins out backwards
                float v = Math.max(0, u - 0.34f * (1 - tail) * (6 - j) / 6f); curve(v, rx, ry); m.point(d[0], d[1], d[2], 0.03f + 0.17f * j / 6f * (1 - tail), alpha(blend(0xFF6E0E38, 0xFFE0487E, j / 6f), (0.2f + 0.8f * j / 6f) * (1 - tail)));
            }
            m.ribbon(RIBBON, false, 1, -t * 0.1f);
            if (u >= 1) continue;
            curve(u, rx, ry); float x = d[0], y = d[1], z = d[2]; curve(Math.min(1, u + 0.03f), rx, ry); s[0] = d[0] - x; s[1] = d[1] - y; s[2] = d[2] - z;
            if (u > 0.97f) { curve(u - 0.05f, rx, ry); s[0] = x - d[0]; s[1] = y - d[1]; s[2] = z - d[2]; }
            float l = Math.max(1e-3f, len(s[0], s[1], s[2])), sc = 0.72f + 0.38f * smooth(u * 3);
            along(m, ROLLED, x - s[0] / l * 2.2f * sc, y - s[1] / l * 2.2f * sc, z - s[2] / l * 2.2f * sc, s[0], s[1], s[2], t * 0.5f, sc * 1.05f, 0.95f, -99, 99, 0, 0, 0);
        }
        for (int k = 0; k < Math.min(n, 5); k++) {                               // where they hit each unrolls to a thick petal; they fold round the foe like a rose, one over the edge of the next, burst a hand wide open and stay
            float first = PS_HIT[k], last = first; for (int i = k; i < 5; i += n) last = PS_HIT[i];
            if (n > 1) last = Math.max(last, first + 3.5f);
            if (t < first) continue;
            foe(m, k, 8); float x = q[0], y = q[1], z = q[2], open = ease((t - last - 0.8f) / 2.2f), old = clamp((t - 31 - k * 0.5f) / 9.5f);
            for (int i = 0; i < 5; i++) {
                float born = n == 1 ? PS_HIT[i] : first + i * 0.35f, g = clamp((t - born) / 2.2f);
                if (g <= 0) continue;
                float a = TAU * i / 5 + 0.5f, lean = mix(mix(0.75f, -0.30f, smooth(g)), 0.10f + 0.06f * (i % 2) + 0.03f * sin(t * 0.3f + i), open) + 0.30f * span(t, last + 0.8f, last + 2, last + 2.6f, last + 7) + 0.35f * smooth(old), big = n == 1 ? 1.02f : 0.88f;
                put(m, PETAL, x + sin(a) * 0.28f, y + 0.03f - 0.25f * old, z + cos(a) * 0.28f, a + 0.38f, lean, big * (0.35f + 0.65f * ease(g)) * (1 + 0.12f * span(t, last + 0.8f, last + 2, last + 3, last + 6)), 0.18f + 0.82f * smooth(g * 1.3f), -99, 99, 0.45f * (1 - g) + 0.35f * span(t, last + 0.4f, last + 1.2f, last + 1.8f, last + 4), 0xFFFFB4CC, smooth((old - 0.35f) / 0.65f));
            }
            if (n == 1 && open > 0 && old < 1) for (int i = 0; i < 5; i++) {      // a second fold stays shut round the foe
                float a = TAU * (i + 0.5f) / 5 + 0.5f; put(m, PETAL, x + sin(a) * 0.2f, y + 0.06f - 0.25f * old, z + cos(a) * 0.2f, a + 0.5f, -0.34f * open + 0.45f * smooth(old) + 0.03f * sin(t * 0.33f + i * 2), 0.76f * open, 0.92f, -99, 99, 0.30f * (1 - open) + 0.06f, 0xFFFFB4CC, smooth((old - 0.35f) / 0.65f));
            }
            for (int i = 0; i < 5; i++) if (i % n == k) { float b = t - PS_HIT[i], a = TAU * i / 5 + 0.5f; if (b >= 0 && b < 4) puff(m, x + sin(a) * 0.9f, y + 1.3f, z + cos(a) * 0.9f, 0.6f + 0.35f * b, 0xFFA3164E, 0xFFFF7FA8, 1 - b / 4); }
            float b = t - last - 0.8f;
            if (b > 0 && b < 9) {
                float on = 1 - smooth(b / 9); puff(m, x, y + 1.5f, z, 1.4f + 2.2f * ease(b / 3), 0xFFC01C58, 0xFFFF9C7A, on * 0.6f);
            }
        }
    }
    /** The way of one petal arrow: out along its rib, round, and in to the foe at q from its own side. */
    private static void curve(float u, float rx, float ry) {
        float v = 1 - u, a = v * v * v, b = 3 * v * v * u, c = 3 * v * u * u, e = u * u * u;
        d[0] = 0.39f * a + (0.39f + rx * 0.75f) * b + (q[0] + rx * 1.15f) * c + (q[0] + rx * 0.10f) * e;
        d[1] = 1.45f * a + (1.45f + ry * 0.65f) * b + Math.max(0.6f, q[1] + 1.3f + ry * 0.95f) * c + (q[1] + 1.2f) * e;
        d[2] = 2.9f * a + (2.9f + 0.32f * (q[2] - 2.9f)) * b + (q[2] - 0.8f) * c + q[2] * e;
    }

    // ================================================================== Pearl Mirror
    private static void mirror(MagicMesh m, float t) {
        float eye = seen(m, 0, 0), by = -1.05f * Math.max(-1, Math.min(1, eye / 0.25f)) * (1 - smooth((Math.abs(eye) - 0.5f) / 1.1f)), mx = 2.3f * sin(by), mz = 2.3f * cos(by);       // it follows you a little: you look into it, and it does not stand between you and her
        float yaw = turnTo(seen(m, mx, mz), 0.87f), rise = clamp((t - 5) / 8), lie = 1.5f * (1 - ease(rise)) - 0.09f * sin(PI * clamp((t - 11) / 5)), back = PI * smooth((t - 33) / 7), end = clamp((t - 47) / 8.5f), sc = 0.98f;
        if (t < 11) {                                                            // her breath hangs on the air, the sleeve wipes it away
            float wipe = smooth((t - 5.5f) / 4);
            for (int i = 0; i < 9; i++) {
                float a = i * 2.4f, r = 0.17f * (float) Math.sqrt(i) * 1.5f, born = smooth((t - 0.8f - i * 0.28f) / 2), X = 0.1f + cos(a) * r * 1.15f, on = born * (1 - smooth(wipe * 2.2f - 0.6f + X * 0.9f));
                m.sprite(CLOUD, false, X, 1.75f + sin(a) * r * 1.5f, 0.85f + 0.02f * t, 0.42f * (0.5f + 0.5f * born), a, alpha(i % 2 == 0 ? 0xFFB9A3CC : 0xFFE6D8EE, 0.62f * on));
            }
        }
        if (rise > 0 && end < 1) {
            float w = yaw + back, hot = 0.5f * (1 - smooth(rise * 1.6f)) + 0.6f * smooth(end * 1.4f);
            put(m, MIRROR, mx, 0, mz, w, -lie, sc, 1, -99, 99, hot, 0xFFFFC4DA, smooth(end));
            float glass = span(t, 8.5f, 11.5f, 14, 16.5f);
            if (glass > 0.02f) for (int i = 0; i < 3; i++) {                     // the foes in the glass: small and dark first, then near
                float grow = mix(0.32f, 0.72f, smooth((t - 9) / 5)), a = (i - 1) * 0.62f, cy = cos(w), sy = sin(w), cp = cos(lie), sp = -sin(lie), Y = 1.12f - 0.25f * smooth((t - 9) / 5), Z = 0.075f + 0.008f * i;
                Props.thing(m, KIT, FIGURE, mx + cy * a + sy * (Y * sp + Z), Y * cp, mz - sy * a + cy * (Y * sp + Z), sy * sp, cp, cy * sp, cy * 0.9f, 0, -sy * 0.9f, grow * (i == 1 ? 1.1f : 0.9f) * smooth(glass * 1.4f), -99, 99, 1, 0.82f, 0xFF2A1238, 0);
            }
            if (t > 14 && back < PI * 0.5f && end <= 0) for (int i = 0; i < 12; i++) {       // the pearls light up one after the other
                float a = TAU * (i + 0.5f) / 12, on = span(t, 14 + i * 0.5f, 15.5f + i * 0.5f, 26 + i * 0.4f, 34) * (0.8f + 0.2f * sin(t * 0.5f + i)), X = cos(a) * 1.11f * sc, Y = (2.02f + sin(a) * 1.61f) * sc;
                m.halo(mx + cos(w) * X + sin(w) * 0.12f, Y, mz - sin(w) * X + cos(w) * 0.12f, -0.15f, 0.34f, alpha(0xFFFF9CC4, 0.75f * on));
            }
        }
        float hers = seen(m, mx, mz), sg = -mx * cos(hers) + mz * sin(hers) > 0 ? -1 : 1;          // the side of the glass she does not stand on
        if (t > 12.5f && t < 27) for (int i = 0; i < 3; i++) {                   // their own picture steps out and pushes them off
            float a = hers + sg * (i == 0 ? 1.5f : i == 1 ? 0.5f : -0.5f), run = ease((t - 12.5f) / 4), r = mix(0.1f, 2.15f, run), away = smooth((t - 20 - i * 0.6f) / 4.5f), X = mx + sin(a) * r, Z = mz + cos(a) * r, step = 0.10f * Math.abs(sin((t - 12.5f) * 1.3f)) * (1 - run);
            put(m, FIGURE, X, step, Z, a, 0.10f + 0.16f * span(t, 13.5f, 15, 17, 22), (1 + 0.25f * away) * smooth((t - 12.5f) / 1.6f), 1 - 0.97f * away, -99, 99, 0.25f + 0.55f * span(t, 13, 14, 15, 19) + 0.6f * away, 0xFFFFC6DE, away >= 0.99f ? 1 : 0);      // at the end they fold up into a line of light
            float b = t - 14, on = 1 - smooth(b / 6);
            if (b > 0 && b < 6) {                                                // the push: three broad crescents of air before the hands, one behind the other
                puff(m, X + sin(a) * 0.9f, 1.3f, Z + cos(a) * 0.9f, 0.7f + 0.2f * b, 0xFF9A2A66, 0xFFFFA6CC, 0.8f * on);
                for (int j = 0; j < 3; j++) {
                    float g = clamp((b - j * 0.7f) / 4), R = 0.9f + 2.1f * ease(g), o = (1 - g) * (g > 0 ? 1 : 0);
                    for (int l = 0; l < 2; l++) {
                        for (int h = 0; h <= 6; h++) { float c = (h / 3f - 1) * 1.1f; m.point(X + sin(a) * R * cos(c), 1.25f + 1.15f * sin(c) * (0.7f + 0.5f * g), Z + cos(a) * R * cos(c), (l == 0 ? 0.34f : 0.20f) * cos(c * 1.35f), alpha(l == 0 ? 0xFFA82C70 : 0xFFFF9CC6, l == 0 ? o : o * 0.4f)); }
                        m.ribbon(RIBBON, l == 1, 1, 0);
                    }
                }
            }
        }
        float b = t - 13.2f; if (b > 0 && b < 7) { float X = mx + sin(yaw) * 0.4f, Z = mz + cos(yaw) * 0.4f, on = 1 - smooth(b / 7); puff(m, X, 1.9f, Z, 1.2f + 0.9f * ease(b / 4), 0xFF9C2A70, 0xFFFFC2DC, 0.62f * on); }
    }

    // ================================================================== Rosebloom Heal
    private static final float[] RH_HAND = {0.393f, 0.771f, 0.060f, 0.559f, 0.818f, -0.034f, 0.760f, 1.027f, -0.248f, 0.799f, 1.185f, -0.347f, 0.801f, 1.191f, -0.348f, 0.803f, 1.205f, -0.351f, 0.806f, 1.224f, -0.356f, 0.808f, 1.242f, -0.361f, 0.809f, 1.257f, -0.365f, 0.809f, 1.263f, -0.366f, 0.814f, 1.211f, -0.331f, 0.817f, 1.125f, -0.233f, 0.814f, 1.087f, -0.166f, 0.826f, 1.100f, -0.106f, 0.845f, 1.170f, 0.029f, 0.845f, 1.314f, 0.144f, 0.825f, 1.461f, 0.177f};
    /** Where the five roses sit on the bush; the same as ROSES in veila_kit.py. */
    private static final float[] ROSE = {0, 3.30f, 0.05f, 0.92f, 2.72f, 0.34f, -0.95f, 2.62f, -0.10f, 0.44f, 2.22f, -0.86f, -0.42f, 2.02f, 0.88f};
    private static void roses(MagicMesh m, float t) {
        final float px = 1.35f, pz = -1.80f, sc = 0.92f; float end = clamp((t - 49) / 8.2f), pot = ease((t - 0.3f) / 3.2f), grow = ease((t - 7) / 9), wind = 0.02f * sin(t * 0.17f);
        if (t < 15) {                                                            // the watering can
            at(RH_HAND, t, p); float tip = 0.95f * span(t, 3, 5.5f, 9, 11.5f), yaw = 2.75f, size = 0.95f * smooth(t / 1.6f), go = smooth((t - 11.5f) / 3), sy = sin(yaw), cy = cos(yaw);
            float ux = sy * sin(tip), uy = cos(tip), uz = cy * sin(tip), fx = sy * cos(tip), fy = -sin(tip), fz = cy * cos(tip), X = p[0] - (ux * 0.40f - fx * 0.24f) * size, Y = p[1] - (uy * 0.40f - fy * 0.24f) * size, Z = p[2] - (uz * 0.40f - fz * 0.24f) * size;
            put(m, CAN, X, Y, Z, yaw, tip, size, 1, -99, 99, go, 0xFFFFD6A0, go);
            float pour = span(t, 4.6f, 5.6f, 9, 10.4f);
            if (pour > 0.02f) {
                float sx = X + (ux * 0.53f + fx * 0.64f) * size, y0 = Y + (uy * 0.53f + fy * 0.64f) * size, sz = Z + (uz * 0.53f + fz * 0.64f) * size;
                for (int j = 0; j < 3; j++) {
                    for (int i = 0; i < 6; i++) { float g = i / 5f; m.point(mix(sx, px + (j - 1) * 0.16f, g * (1.3f - 0.3f * g)), mix(y0, 0.85f, g * g * 0.6f + 0.4f * g), mix(sz, pz + (j - 1) * 0.1f, g), 0.035f + 0.03f * g, alpha(j == 1 ? 0xFFE8F6FF : 0xFF3E8FC8, pour)); }
                    m.ribbon(STREAK, false, 1.5f, -t * 0.6f + j * 0.3f);
                }
            }
        }
        float X = px + wind; int gold = 0xFFFFBCB4;
        put(m, BUSH, px, -0.3f * (1 - pot), pz, 1.2f, wind, sc * (0.4f + 0.6f * pot), 1, -99, mix(0.96f, 3.4f, grow), 0.5f * (1 - smooth((t - 1) / 3)) + 0.5f * end, gold, smooth(end * 1.5f - 0.5f));
        for (int i = 0; i < 5; i++) {                                            // one after the other they open
            float born = 10.5f + i * 1.6f, bud = smooth((t - born + 2.2f) / 2.2f), open = ease((t - born) / 3.6f) * (1 - 0.8f * smooth((t - 41 - i * 0.7f) / 6)), c = cos(1.2f), e = sin(1.2f), ox = ROSE[i * 3], oy = ROSE[i * 3 + 1], oz = ROSE[i * 3 + 2];
            if (bud <= 0) continue;
            float rx = X + (ox * c + oz * e) * sc, ry = oy * sc - 0.18f, rz = pz + (oz * c - ox * e) * sc, dx = (ox * c + oz * e) * 0.9f, dz = (oz * c - ox * e) * 0.9f + 0.45f, pop = 1 + 0.18f * span(t, born + 1.5f, born + 3, born + 3.5f, born + 6);
            m.facing(rx, ry, rz, f); dx += f[0] * 0.55f; dz += f[2] * 0.55f;    // a flower turns its face a little to who looks at it
            along(m, BLOOM, rx, ry, rz, dx, 0.95f, dz, i * 1.3f, (0.55f + 0.72f * open) * bud * pop, 0.34f + 0.66f * open, -99, 99, 0.35f * span(t, born + 1, born + 2.5f, born + 3, born + 7) + 0.6f * end, 0xFFFFC8BC, smooth(end * 2.4f));
            float l = len(dx, 0.95f, dz), hx = rx + dx / l * 0.55f, hy = ry + 0.52f / l, hz = rz + dz / l * 0.55f, glow = span(t, born + 1, born + 3, 34, 44);
            puff(m, hx, hy, hz, 0.42f + 0.10f * sin(t * 0.4f + i), 0xFFD23E6C, 0xFFFFB49C, 0.5f * glow);
            if (i > 0 && m.places >= 0 && i > m.foes()) continue;                // the light of its heart: to herself (0) and one friend each
            float fx = 0, fy = 0, fz = 0; if (i > 0 && m.places > 0) { fx = m.place[i * 3 - 3]; fy = m.place[i * 3 - 2]; fz = m.place[i * 3 - 1]; } else if (i > 0) { fx = i % 2 == 0 ? 2.7f : -2.4f; fz = i < 3 ? 2.4f : -1.8f; }
            shawl(m, t, i, hx, hy, hz, fx, fy, fz);
        }
        float b = t - 17.5f; if (b > 0 && b < 9) { float on = 1 - smooth(b / 9); puff(m, px, 2.7f, pz, 1.5f + 1.2f * ease(b / 4), 0xFFCC3E70, 0xFFFFB4A4, 0.55f * on); }
    }
    /** One wide veil of light with fine threads in it: out of the rose all the while, over in a bow, round the friend's shoulders, and there it melts. */
    private static void shawl(MagicMesh m, float t, int i, float hx, float hy, float hz, float x, float y, float z) {
        float go = 14.5f + 0.5f * i, head = smooth((t - go) / 5.5f), tail = 0.55f * smooth((t - 35 - 0.7f * i) / 9), on = 1 - smooth((t - 41 - i * 0.6f) / 8), way = 0.55f, a0 = (float) Math.atan2(hx - x, hz - z), dist = len(hx - x, 0, hz - z), turn = i % 2 == 0 ? 1 : -1;
        if (head <= 0 || on <= 0) return;
        final int n = m.some(20, 12);
        for (int l = 0; l < 2; l++) {
            for (int k = 0; k <= n; k++) {
                float u = mix(tail, head, k / (float) n), o = Math.max(0, (u - way) / (1 - way)), wide = u < way ? 0.18f + 0.62f * smooth(u / way * 2.2f) - 0.42f * smooth(u / way * 2 - 1) : 0.38f - 0.12f * o;
                drape(u + 0.01f, way, a0, turn, dist, hx, hy, hz, x, y, z, i, t); s[0] = d[0]; s[1] = d[1]; s[2] = d[2]; drape(u, way, a0, turn, dist, hx, hy, hz, x, y, z, i, t);
                float tx = s[0] - d[0], ty = s[1] - d[1], tz = s[2] - d[2], h = Math.max(1e-4f, len(tx, 0, tz)), T = Math.max(1e-4f, len(tx, ty, tz)), sx = tz / h, sz = -tx / h, ux = -tx / h * ty / T, uy = h / T, uz = -tz / h * ty / T, lie = 0.45f * (1 - smooth((u / way - 0.5f) * 2)) * turn, c = cos(lie), e = sin(lie);
                float X = (ux * c + sx * e) * wide, Y = uy * c * wide, Z = (uz * c + sz * e) * wide, soft = Math.min(1, k / 2.5f + (tail < 0.01f ? 0.35f : 0)) * Math.min(1, (n - k) / 5f) * (1 - 0.6f * o); int col = alpha(l == 0 ? 0xFFE87A92 : 0xFFFFC08C, on * soft * (l == 0 ? 0.80f : 0.24f)); float U = u * 1.1f - t * 0.028f + i * 0.21f + l * 0.37f;
                m.node(d[0] - X, d[1] - Y, d[2] - Z, U, 0.502f, col); m.node(d[0] + X, d[1] + Y, d[2] + Z, U, 0.748f, col);
            }
            m.net(SIGN_VEILA, l == 1, 2);
        }
        float b = t - go - 5; if (b > 0 && b < 12) puff(m, x, y + 1.3f, z, 0.7f + 0.5f * ease(b / 4), 0xFFD2487A, 0xFFFFB8B0, 0.42f * (1 - smooth(b / 12)));
    }
    /** The middle of the veil at u: a bow over to the friend up to {@code way}, then once round the shoulders, falling a little. */
    private static void drape(float u, float way, float a0, float turn, float dist, float hx, float hy, float hz, float x, float y, float z, int i, float t) {
        float g = Math.min(1, u / way), o = Math.max(0, (u - way) / (1 - way)), a = a0 + turn * (1.5f * g * g * g + 5.2f * o), r = mix(dist, 0.58f, smooth(g)) + 0.10f * o, lift = sin(PI * (float) Math.pow(g, 0.8f));
        d[0] = x + sin(a) * r; d[2] = z + cos(a) * r; d[1] = mix(hy, y + 1.36f, smooth(g)) + (0.9f + 0.16f * dist) * lift + 0.09f * sin(g * 8 - t * 0.3f + i) * lift - 0.22f * o;
    }

    // ================================================================== Light-Woven Volley
    private static final float[] LW_NOCK = {-0.524f, 0.888f, 0.027f, -0.315f, 1.048f, 0.372f, 0.110f, 1.597f, 0.376f, 0.098f, 1.800f, 0.127f, 0.090f, 1.671f, 0.174f, 0.288f, 1.562f, 0.101f, 0.399f, 1.425f, -0.023f, 0.417f, 1.358f, -0.084f, 0.418f, 1.348f, -0.094f, 0.399f, 1.673f, 0.159f};
    private static final int COLS = 7, ROWS = 4;
    private static final float[] LW_HIT = {22, 26, 30, 34};
    private static void loom(MagicMesh m, float t) {
        spot(m, 9); float X = p[0], G = p[1], Z = p[2], Y = G + 4.25f, sc = 0.80f, yaw = seen(m, X, Z), cy = cos(yaw), sy = sin(yaw), up = 0.766f, fw = 0.643f, end = clamp((t - 43) / 13);
        int gold = 0xFFFFE2A0;
        at(LW_NOCK, Math.min(t, 8), p); float nx = p[0], ny = p[1], nz = p[2];
        if (t > 2 && t < 12.6f) {                                                // the arrow with the thread on it
            float fly = clamp((t - 8) / 4.4f), g = smooth((t - 2) / 2), x = mix(nx, X, fly), y = mix(ny, Y + 1.2f, 1 - (1 - fly) * (1 - fly)), z = mix(nz, Z, fly * fly * 0.4f + 0.6f * fly), size = mix(0.55f, 0.95f, clamp(fly * 4)) * g, dx = (X - nx) * fly * 0.1f, a = mix(0.8727f, 0.35f, fly), cd = cos(a), sd = sin(a);
            if (t < 8) { cd = cos(0.8727f * smooth((t - 1) / 2)); sd = sin(0.8727f * smooth((t - 1) / 2)); }
            along(m, LIGHT, x, y, z, dx, sd, cd, 0, size, 1, -99, 99, 0.25f, gold, 0);
            thread(m, 0.42f, 1.32f, 0.10f, x, y, z, 0.18f * (1 - 0.6f * fly), t, (t < 8 ? 0.35f : 0.35f + 0.65f * smooth(fly * 4)) * smooth((t - 3) / 2) * (1 - smooth((t - 11.8f) / 0.8f)));
        }
        if (t < 9.5f || end >= 1) return;
        float show = ease((t - 9.5f) / 3.5f), hot = 0.85f * (1 - smooth((t - 10.5f) / 3)) + 0.7f * end;
        put(m, LOOM, X, Y, Z, yaw, 0, sc, 1, -2.7f * show, 3.6f * show, hot, gold, smooth(end));
        if (t > 9.5f && t < 16) puff(m, X, Y, Z, 1.2f + 2.4f * ease((t - 9.5f) / 3), 0xFFB05A1E, 0xFFFFB050, 0.32f * span(t, 9.5f, 11.5f, 12, 14));
        float top = 1.46f * sc, low = -1.60f * sc, wide = 2.30f * sc, warp = smooth((t - 11.5f) / 1.5f) * (1 - smooth(end * 2)), woven = 0;
        for (int b = 0; b < 3; b++) woven += (float) ROWS / 3 * ease((t - 12.5f - 3 * b) / 1.9f);
        if (warp > 0.02f) {
            for (int i = 0; i <= COLS; i++) {                                     // the warp
                float x = mix(-wide, wide, i / (float) COLS); m.point(X + cy * x, Y + top, Z - sy * x, 0.028f, 0xFFA8264E); m.point(X + cy * x, Y + mix(top, low, warp), Z - sy * x, 0.028f, 0xFFA8264E); m.ribbon(MOON, false, 1, 0);
            }
            for (int r = 0; r < ROWS; r++) {                                      // the cloth: every cell is an arrow, or the hole it has left
                float full = clamp(woven - r); if (full <= 0) continue;
                boolean out = t > drop(ROWS - 1 - r);
                for (int c = 0; c < COLS; c++) {
                    for (int k = 0; k < 4; k++) {
                        float u = k % 2, v = k / 2, x = mix(-wide, wide, (c + u) / COLS), g = (r + v * full) / ROWS, y = mix(top, low, g), z = 0.10f * sin(x * 1.6f + g * 4 - t * 0.22f) * sin(PI * g) + 0.03f; int col = alpha(blend(grey(0.94f + 0.6f * z), gold, 0.5f * (1 - smooth((t - 12.5f - 3 * r * 0.75f) / 5))), 1 - smooth(end * 1.6f - 0.2f * r));
                        knot(m, X + cy * x + sy * z, Y + y, Z - sy * x + cy * z, out ? 40 : 0, 40, 40, 64, u, v * full, col);
                    }
                    m.net(KIT, false, 2);
                }
            }
        }
        if (t > 12 && t < 20.5f) {                                               // the shuttle runs to and fro and beats the row on
            float g = (t - 12.5f) / 1.5f, x = wide * 1.12f * cos(PI * clamp(g / 6) * 6), y = mix(top, low, clamp(woven / ROWS)) - 0.05f, dir = sin(PI * g) > 0 ? -1 : 1;
            Props.thing(m, KIT, SHUTTLE, X + cy * x + sy * 0.20f, Y + y, Z - sy * x + cy * 0.20f, 0, 1, 0, cy, 0, -sy, 0.82f, -99, 99, 1, 0.15f, gold, smooth((t - 19.5f)));
            for (int l = 0; l < 2; l++) {
                for (int i = 0; i < 6; i++) { float k = i / 5f, a = x - dir * k * 2.4f * Math.abs(sin(PI * g)); a = Math.max(-wide * 1.12f, Math.min(wide * 1.12f, a)); m.point(X + cy * a + sy * 0.19f, Y + y + 0.05f * sin(k * 6), Z - sy * a + cy * 0.19f, (l == 0 ? 0.13f : 0.06f) * (1 - k), alpha(l == 0 ? 0xFFC4452C : 0xFFFFE6A8, 1 - k)); }
                m.ribbon(STREAK, l == 1, 1, 0);
            }
        }
        for (int r = 0; r < ROWS; r++) {                                          // row by row the arrows come loose and fall
            float from = drop(r), hit = LW_HIT[r], u = (t - from) / (hit - from); if (u <= 0 || t > 53) continue;
            float y0 = Y + mix(top, low, (ROWS - 0.5f - r) / ROWS);
            for (int c = 0; c < COLS; c++) {
                if (m.detail() < 0.6f && c % 2 == 1) continue;
                float late = 0.7f * rnd(c, r + 3), g = clamp(u * 1.0f - late * 0.12f * (1 - clamp(u))), x0 = mix(-wide, wide, (c + 0.5f) / COLS), ax = X + cy * x0, az = Z - sy * x0; int n = Math.max(1, m.foes()); foe(m, c, Z); if (m.foes() <= 0) { q[0] = X; q[1] = G; q[2] = Z; }
                float A = (c / n - ((COLS - 1 - c % n) / n) * 0.5f) * (n == 1 ? 0.56f : 0.62f) + 0.14f * (r % 2) - 0.07f, B = (1.5f - r) * 0.52f, tx = q[0] + cy * A + sy * B, ty = q[1], tz = q[2] - sy * A + cy * B,      /* they stand in rows, as they were woven */ fall = g * g * (1.6f - 0.6f * g), x = mix(ax, tx, smooth(g)), z = mix(az, tz, smooth(g)), y = mix(y0 + 0.2f, ty + 1.38f, fall), old = clamp((t - 45 - 0.5f * c - 0.8f * r) / 3);
                if (old >= 1) continue;
                float ring = g < 1 ? 0 : 0.10f * sin((t - hit) * 2.6f + c) * (1 - clamp((t - hit) / 4)), flash = g < 1 ? 0 : 1 - smooth((t - hit) / 5);        // it quivers in the ground
                along(m, g < 1 ? LIGHT : STUCK, x, y, z, (tx - ax) * 0.22f * sin(PI * g) + cy * ring, -1, (tz - az) * 0.22f * sin(PI * g) - sy * ring, c, 0.86f, 1.15f, -99, 99, 0.12f + 0.5f * flash + 0.8f * old, gold, old);
                if (flash > 0.01f) for (int l = 0; l < 2; l++) { float h = 2.9f * ease((t - hit + 0.6f) / 2); m.point(tx, ty, tz, l == 0 ? 0.26f : 0.10f, alpha(l == 0 ? 0xFFCE3A66 : 0xFFFFD890, flash)); m.point(tx, ty + h * 0.55f, tz, l == 0 ? 0.20f : 0.07f, alpha(l == 0 ? 0xFFD8743C : 0xFFFFD890, 0.8f * flash)); m.point(tx, ty + h, tz, 0.03f, 0x00D8743C); m.ribbon(SOFT, l == 1, 1, 0); }       // its thread of light springs back up
                if (g > 0.1f && g < 1) for (int l = 0; l < 2; l++) { m.point(x, y + 0.1f, z, l == 0 ? 0.17f : 0.07f, alpha(l == 0 ? 0xFFC2571C : 0xFFFFE9A6, 0.85f)); m.point(x, y + 1.0f, z, l == 0 ? 0.12f : 0.05f, alpha(l == 0 ? 0xFF9E3A2A : 0xFFFFD488, 0.6f)); m.point(x, y + 2.3f * g + 0.4f, z, 0.02f, 0x00FFFFFF & 0xFF9E3A2A); m.ribbon(STREAK, l == 1, 1, 0); }
            }
            float b = t - hit; if (b >= 0 && b < 6) for (int k = 0; k < Math.max(1, Math.min(4, m.foes())); k++) {
                foe(m, k, Z); if (m.places < 0) q[0] = X;
                float on = 1 - smooth(b / 6), one = m.foes() > 1 ? 0.75f : 1; puff(m, q[0], q[1] + 0.9f, q[2], (1.4f + 1.1f * ease(b / 3)) * one, 0xFFC03864, 0xFFFFC08A, 0.7f * on);
            }
        }
    }
    private static float drop(int row) { return LW_HIT[row] - 3.1f; }
    /** The silk thread, firm so that it is seen on the sky, with a slack in it. */
    private static void thread(MagicMesh m, float x0, float y0, float z0, float x, float y, float z, float slack, float t, float k) {
        if (k <= 0.01f) return;
        for (int i = 0; i <= 12; i++) { float g = i / 12f; m.point(mix(x0, x, g), mix(y0, y, g) - slack * sin(PI * g) + 0.05f * sin(g * 14 - t) * sin(PI * g), mix(z0, z, g), 0.035f * k, 0xFFB42452); }
        m.ribbon(MOON, false, 1, 0);
    }

    // ================================================================== Rose Thorn Snare
    private static final float[] RS_NOCK = {-0.524f, 0.888f, 0.027f, -0.349f, 0.956f, 0.283f, 0.100f, 1.246f, 0.428f, 0.273f, 1.431f, 0.313f, 0.275f, 1.431f, 0.302f, 0.276f, 1.431f, 0.278f, 0.276f, 1.431f, 0.245f, 0.318f, 1.429f, 0.184f, 0.381f, 1.429f, 0.105f, 0.387f, 1.429f, 0.096f, 0.393f, 1.447f, 0.491f};
    private static void snare(MagicMesh m, float t) {
        float X = 0, G = 0, Z = 8; if (m.places > 0) { X = m.place[0]; G = m.place[1]; Z = m.place[2]; }
        if (t > 1.8f && t < 16) {
            float fly = clamp((t - 9) / 4.6f), g = smooth((t - 1.8f) / 2.4f), size = 0.56f * g + 0.75f * smooth(fly * 3); at(RS_NOCK, Math.min(t, 9), p);
            float x = mix(p[0], X, fly), y = mix(p[1], G - 0.2f, fly * fly) + 0.9f * sin(PI * fly) * (1 - 0.5f * fly), z = mix(p[2], Z - 0.55f, fly), a = fly <= 0 ? 0 : 0.35f - 1.25f * fly, sink = smooth((t - 14) / 2);
            float cl = cos(a) * size * 1.7f * smooth(fly * 6 - 5);              // at the end it is the tip that is in the earth
            along(m, CANESHOT, x, y - sin(a) * size * 1.7f * smooth(fly * 6 - 5) - 0.9f * sink, z - cl, (X - p[0]) * 0.12f * fly, sin(a), cos(a), t * 0.2f, size, 1.25f, -99, 99, 0, 0, 0);
            if (t > 4 && fly < 1) for (int i = 0; i < 4; i++) { float k = frac(t * 0.13f + i * 0.25f); disc(m, x + 0.03f, y + sin(a) * size * (0.9f + 0.25f * i) - 0.05f - 0.35f * k * k, z + size * cos(a) * (0.9f + 0.25f * i), 0.034f * (1 - k), 0xFFBFE4F4); }        // dew drips from it
            if (fly > 0) for (int l = 0; l < 2; l++) { for (int i = 0; i < 6; i++) { float k = Math.max(0, fly - 0.07f * i); m.point(mix(p[0], X, k), mix(p[1], G - 0.2f, k * k) + 0.9f * sin(PI * k) * (1 - 0.5f * k), mix(p[2], Z - 0.55f, k), (l == 0 ? 0.11f : 0.04f) * (1 - i / 6f), alpha(l == 0 ? 0xFF3E6A1E : 0x66B8E07A, (1 - i / 5f) * (1 - smooth((t - 13) / 2)))); } m.ribbon(RIBBON, l == 1, 1, t * 0.1f); }
        }
        if (t < 13.2f) return;
        float grow = ease((t - 13.2f) / 3.6f), pull = smooth((t - 15) / 2.2f), creak = 0.035f * sin(t * 1.9f) * span(t, 16, 18, 30, 36), wide = mix(1.45f, 0.86f, pull) + creak, grey = smooth((t - 33) / 7), fall = clamp((t - 39) / 11);
        int ash = 0xFFD898E8; float lace = seen(m, X, Z) - 0.56f;                     // the crossing shows to you
        if (fall <= 0) put(m, CANES, X, G, Z, lace, 0, 1.0f, wide, -99, 3.2f * grow, 0.9f * grey, ash, 0);
        else for (int i = 0; i < 4; i++) {                                       // grey now, it breaks into pieces
            float g = clamp((fall * 1.5f - 0.13f * (3 - i))), a = 1.3f + i * 1.9f, lo = 0.8f * i - 0.1f, tilt = 1.1f * g * g; if (g >= 1) continue;
            float ux = sin(lace) * sin(tilt) * (i % 2 == 0 ? 1 : -1), uz = cos(lace) * sin(tilt) * (i % 2 == 0 ? 1 : -1); put(m, CANES, X + sin(a) * 0.7f * g - ux * lo * 0.6f, G - (lo + 0.35f) * g * g * 0.95f, Z + cos(a) * 0.7f * g - uz * lo * 0.6f, lace, tilt * (i % 2 == 0 ? 1 : -1), 1, wide, lo, lo + 0.8f, 0.9f, ash, smooth((g - 0.45f) / 0.55f));
        }
        float bloom = ease((t - 15.6f) / 3.4f), wilt = smooth((t - 36) / 10); m.facing(X, G + 1.3f, Z, f);
        if (t > 15 && wilt < 1) {                                                // the one great rose on its chest
            float a = turnTo((float) Math.atan2(f[0], f[2]) - PI, 1.05f) + PI, pop = 1 + 0.25f * span(t, 16.5f, 18, 18.6f, 22), dx = sin(a), dz = cos(a);
            along(m, WINE, X + dx * 0.34f, G + 1.32f - 0.5f * wilt * wilt, Z + dz * 0.34f, dx, 0.30f - 1.2f * wilt, dz, 0.3f, 0.66f * (0.35f + 0.65f * bloom) * pop, 0.25f + 0.75f * bloom * (1 - 0.35f * wilt), -99, 99, 0.6f * grey * wilt, 0xFF5A4A48, smooth((wilt - 0.5f) * 2));
        }
        float b = t - 14.6f;
        if (b > 0 && b < 8) {
            float on = 1 - smooth(b / 8); puff(m, X, G + 1.3f, Z, 0.9f + 1.3f * ease(b / 3), 0xFF7A0C26, 0xFFFF5A6E, 0.6f * on);
            for (int i = 0; i < m.some(9, 5); i++) { float a = TAU * i / 9f + 0.3f, r = 0.7f + 1.5f * ease(b / 5) * (0.8f + 0.4f * rnd(i, 9)); m.sprite(SMOKE, false, X + sin(a) * r, G + 0.25f + 0.10f * b, Z + cos(a) * r, 0.62f + 0.12f * b, a, alpha(i % 2 == 0 ? 0xFF8A6A48 : 0xFFA58862, 0.75f * on)); }
        }
    }

    // ================================================================== Silver Veil Dance
    private static float spin(float t) { return (-20 * smooth((t - 3) / 1.5f) + 1100 * smooth((t - 4.2f) / 16.5f)) * PI / 180; }
    private static void dance(MagicMesh m, float t) {
        float out = ease((t - 2) / 5), fall = clamp((t - 21) / 17), y = spin(Math.min(t, 21)), hold = 1 - smooth((t - 20) / 6); final int n = 26; float len = 4.9f * smooth((t - 3.6f) / 6), phase = 0.6f + TAU * 1.5f * smooth((t - 4) / 17.5f) + 0.012f * t;
        for (int h = 0; h < 2; h++) {
            float sg = h == 0 ? 1 : -1, arm = mix(0.42f, 0.84f, smooth(t / 3)) * hold + 0.45f * (1 - hold), hx = sg * arm * cos(y) + 0.10f * sin(y), hz = -sg * arm * sin(y) + 0.10f * cos(y), hy = mix(0.80f, 1.22f, smooth((t - 2) / 3)) * hold + 0.8f * (1 - hold), bx = 0, by = 0, bz = 0;
            if (hold > 0.02f) { float a = smooth(t / 2.5f) * hold; along(m, CUFF, hx - sg * 0.25f * cos(y), hy - 0.02f, hz + sg * 0.25f * sin(y), sg * cos(y), -0.12f, -sg * sin(y), 0, 0.62f * a, 1, -99, 99, 0, 0, 0); }
            for (int i = 0; i <= n; i++) {
                float g = i / (float) n, u = phase + h * PI - g * len, k = smooth(g * 2.6f) * out, Y, X, Z, drift = fall * fall;
                X = 1.55f * cos(u) + sg * 0.35f; Z = 3.5f * sin(u); Y = 3.10f + 1.25f * sin(2 * u);                                         // the eight, seen from the side as from the front
                X = mix(hx * (1 + 0.6f * g), X, k); Z = mix(hz * (1 + 0.6f * g) - 0.2f * g, Z, k); Y = mix(hy - 0.65f * g, Y, k);
                float land = smooth((fall * 1.7f - 0.45f * rnd(h, 3) - 0.35f * (1 - Math.abs(2 * g - 1)))); Z -= 1.9f * drift; X += 0.25f * sin(g * 9 + t * 0.25f) * land * (1 - land) * 4; Y = mix(Y, 0.09f + 0.05f * sin(g * 23 + h), land);
                float w = mix(0.24f, 0.62f, smooth(g * 2.4f)) * smooth((t - 1.5f) / 3), fold = sin(g * 21 - t * 0.55f + h), e = 0.16f * fold * (1 - land), dx = -sin(u) * 1.55f, dz = cos(u) * 3.5f, l = Math.max(0.3f, (float) Math.sqrt(dx * dx + dz * dz)), sx = dz / l, sz = -dx / l;
                for (int c = 0; c < 4; c++) {                                    // across: hem, two folds, hem
                    float v = c / 3f, a = (v - 0.5f) * 2, bend = (c == 1 ? 1 : c == 2 ? -1 : 0) * 0.17f * (1 - 0.6f * land) + e; float flat = land * a * w;
                    float kx = X + sx * (bend + flat), ky = Y - a * w * (1 - 0.92f * land), kz = Z + sz * (bend + flat);
                    m.node(kx, Math.max(0.05f + 0.01f * c, ky), kz, g * 2.1f - t * 0.01f, (0.4f + 39.2f * v) / 256f, alpha(grey(0.90f + (c == 1 ? 0.10f : c == 2 ? -0.22f : 0) + 0.10f * fold), 1 - smooth((t - 33 - 3 * g) / 5)));
                    if (i == n && c == 1) { bx = kx; by = ky; bz = kz; }
                }
            }
            m.net(KIT, false, 4);
            float edge = span(t, 6, 8, 18, 22);                                   // the hems are bright as a razor while they cut
            if (edge > 0.02f) for (int c = -1; c <= 1; c += 2) {
                for (int i = 6; i <= n; i++) { float g = i / (float) n, u = phase + h * PI - g * len, k = smooth(g * 2.6f) * out; m.point(mix(hx, 1.55f * cos(u) + sg * 0.35f, k), mix(hy, 3.10f + 1.25f * sin(2 * u), k) - c * (0.02f + 0.65f * smooth(g * 2.4f)), mix(hz, 3.5f * sin(u), k), 0.055f * edge, 0xFFF4F8FF); }
                m.blade(MOON, false, 1, 0, 0, 1, 0);
            }
            if (t > 3.5f && t < 38) for (int c = 0; c < 2; c++) put(m, BELL, bx, Math.max(0.2f, by + 0.15f - c * 0.75f * (1 - fall)), bz + 0.1f * c, t * 0.7f, 0.5f * sin(t * 0.9f + c) * (1 - fall), 0.62f * smooth((t - 3.5f) / 2), 1, -99, 99, 0, 0, smooth((t - 32) / 5));
        }
        for (int i = 0; i < 4; i++) {                                            // every cut: one bow of silver beside her way
            float b = t - (i == 0 ? 8 : i == 1 ? 12 : i == 2 ? 15 : 18), on = 1 - smooth(b / 5); if (b < 0 || b > 5) continue;
            float sg = i % 2 == 0 ? 1 : -1, r = 1.7f + 0.5f * ease(b / 3);
            for (int l = 0; l < 3; l++) {
                for (int j = 0; j <= 10; j++) { float g = j / 10f, a = (g - 0.5f) * 2.5f * ease((b + 0.8f) / 1.8f); m.point(sg * (1.25f + 0.55f * cos(a)), 1.5f + r * sin(a) * 0.62f * sg, 1.0f + r * cos(a) - 0.6f + sin(a) * 1.0f, (l == 0 ? 0.36f : l == 1 ? 0.22f : 0.08f) * sin(PI * g), alpha(l == 0 ? 0xFF541E5A : l == 1 ? 0xFFC9B4E0 : WHITE, on)); }
                m.ribbon(l == 1 ? RIBBON : STREAK, l == 2, 1, 0);
            }
            puff(m, sg * 1.7f, 1.3f, 1.6f, 0.8f + 0.25f * b, 0xFF7A3478, 0xFFE8D0FF, 0.6f * on);
        }
    }

    // ================================================================== Moonbeam Arrow
    private static final float[] MB_NOCK = {-0.524f, 0.888f, 0.027f, -0.507f, 0.888f, 0.071f, -0.473f, 0.888f, 0.136f, -0.457f, 0.888f, 0.161f, -0.432f, 0.888f, 0.195f, -0.148f, 0.998f, 0.396f, 0.235f, 1.359f, 0.364f, 0.275f, 1.431f, 0.305f, 0.275f, 1.431f, 0.259f, 0.346f, 1.429f, 0.152f, 0.387f, 1.429f, 0.096f, 0.393f, 1.447f, 0.491f}, MB_HAND = {0.393f, 0.771f, 0.060f, 0.465f, 0.853f, 0.244f, 0.613f, 1.130f, 0.377f, 0.643f, 1.218f, 0.369f, 0.650f, 1.286f, 0.348f, 0.537f, 1.347f, 0.357f, 0.321f, 1.427f, 0.338f, 0.277f, 1.434f, 0.323f, 0.280f, 1.434f, 0.277f, 0.357f, 1.432f, 0.169f, 0.401f, 1.432f, 0.112f, 0.287f, 1.198f, -0.804f};
    /** The rows of the curtain from its foot to its upper rim: how high, how strong the light, and the thin dark blue hem. */
    private static final float[] HEM_AT = {0, 0.022f, 0.05f, 0.5f, 0.93f, 1}, HEM_ON = {1, 1, 0.56f, 0.50f, 0.40f, 0};
    private static void moonbeam(MagicMesh m, float t) {
        float X = 0, G = 0, Z = 8; if (m.places > 0) { X = m.place[0]; G = m.place[1]; Z = m.place[2]; }
        at(MB_HAND, Math.min(t, 4), q); at(MB_NOCK, Math.min(t, 10), p);
        if (t < 10) {                                                            // the moon in the cup, and the thread of it that she draws out onto the string
            float g = smooth(t / 1.6f), pour = smooth((t - 4.2f) / 4), go = smooth((t - 7.5f) / 2.2f), x = q[0], y = q[1] + 0.04f, z = q[2] + 0.02f, r = 0.24f * g * (1 - 0.93f * pour), tip = 0.55f * pour;
            put(m, CUP, x, y, z, -2.4f, tip, 0.95f * g, 1, -99, 99, go, 0xFFCFDCFF, go);
            float my = y + 0.19f + r * 0.75f + 0.05f * sin(t * 0.7f) * (1 - pour);
            if (r > 0.02f) { m.sprite(SOFT, false, x, my, z, r * 2.6f, 0, alpha(0xFF24336E, 0.8f)); m.orb(MOON, false, x, my, z, r, 0, 0xFFF3F0DA, EVEN, 14); m.lamp(m.eye(0) - x + 3, 2, m.eye(2) - z, 0.35f, 0xFFB9BFD8); m.sprite(SOFT, true, x, my, z, r * 1.7f, 0, 0x8095B4FF); for (int i = 0; i < 3; i++) m.sprite(MOON, false, x + (m.eye(0) - x) * 0.012f + r * 0.4f * cos(i * 2.2f), my + r * 0.4f * sin(i * 2.2f + 0.4f), z + r * 0.8f * (m.eye(2) > z ? 0.3f : -0.3f), r * (0.18f - 0.03f * i), 0, 0xFFC4C8D6); }
            float k = span(t, 4, 5.2f, 8, 9.6f);
            if (k > 0.02f) for (int l = 0; l < 2; l++) { for (int i = 0; i <= 10; i++) { float a = i / 10f; m.point(mix(x, p[0], smooth(a)), mix(my, p[1], a) - 0.24f * sin(PI * a) * (1.2f - pour), mix(z, p[2] + 0.35f, a), (l == 0 ? 0.075f : 0.032f) * (1 - 0.55f * sin(PI * a)) * k, l == 0 ? 0xFF3C58A8 : 0xFFFFF6D8); } m.ribbon(MOON, false, 1, 0); }
        }
        float fly = Math.max(0, t - 10), speed = (Z - 0.9f) / 2, head = 1.6f + fly * speed, far = Z + 9, made = smooth((t - 5.6f) / 3.6f), end = clamp((t - 21) / 16);
        if (made > 0 && t < 12) {
            float size = mix(0.42f, 0.98f, smooth(fly / 1.4f)), k = clamp(fly * speed / Math.max(1, Z)), z = p[2] + 0.12f + fly * speed; float dx = (X - p[0]) / Z, dy = (G + 1.35f - p[1]) / Z;
            along(m, NEEDLE, p[0] + dx * fly * speed, p[1] + dy * fly * speed, z, dx, dy, 1, 0.785f + fly * 0.12f, size, 1.25f, -99, mix(-0.4f, 4, made), 0.7f * (1 - made), 0xFFE8F0FF, 0);
            puff(m, p[0] + dx * fly * speed, p[1] + dy * fly * speed, z + 3.4f * size, 0.30f + 0.5f * smooth(fly), 0xFF2A3C8E, 0xFFAFC4FF, 0.7f * made);
        }
        if (fly <= 0) return;
        if (end >= 1) return;
        float to = Math.min(head + 0.6f, far); final int n = 26;                 // the curtain it leaves on its line: a straight hem where the arrow went, folds of light that drift, a rim you see through
        if (to > 1.6f) for (int l = 0; l < 2; l++) {
            for (int i = 0; i <= n; i++) {
                float g = i / (float) n, z = mix(1.25f, to, g), k = Math.min(1, z / Z), age = clamp(fly - (z - 2.2f) / speed), high = 2.9f * ease(age / 3.2f) * smooth((z - 0.6f) / 2.2f), on = smooth((z - 1.0f) / 1.2f) * smooth((n - i) / 3f) * (1 - smooth(end * 1.4f - 0.35f * g)), x = mix(0.39f, X, k), y = mix(1.45f, G + 1.35f, k), U = z * 0.085f - t * (l == 0 ? 0.0022f : -0.0035f);
                for (int r = 0; r < HEM_AT.length; r++) {
                    float v = HEM_AT[r], fold = smooth(v * 3) * (0.17f * sin(z * 2.3f - t * 0.10f) + 0.09f * sin(z * 5.1f + t * 0.07f + v));
                    int col = r < 2 ? 0xFF18246E : blend(0xFF7C8CDC, 0xFFE9E6FA, 0.5f + 0.5f * sin(z * 2.3f - t * 0.10f + 0.9f)); if (l == 1) col = 0xFFD4DCFF;
                    m.node(x + fold, y + high * v, z, U, r < 2 && l == 0 ? 0.80f : 0.78f + 0.19f * v, alpha(col, on * HEM_ON[r] * (l == 0 ? 1 : r < 2 ? 0 : 0.22f)));
                }
            }
            m.net(SIGN_VEILA, l == 1, HEM_AT.length);
        }
        for (int i = 0; i < m.some(11, 6); i++) {                                // moths flutter up in it
            float z = 1.9f + (far - 3) * (i + 0.5f * rnd(i, 2)) / 11, born = 10.5f + (z - 1.6f) / speed + 2.2f * rnd(i, 3), a = t - born, life = clamp(a / 20); if (a <= 0 || life >= 1 || t > 38.5f) continue;
            float x = mix(0.39f, X, Math.min(1, z / Z)) + (0.35f + 0.55f * life) * sin(a * 0.33f + i * 2.1f), y = 0.9f + 1.0f * rnd(i, 4) + 2.6f * ease(life) + 0.12f * sin(a * 0.9f + i), beat = 0.25f + 0.85f * (0.5f + 0.5f * sin(a * 2.1f + i)), yaw = seen(m, x, z) + 0.5f * sin(a * 0.21f + i), sc = (0.62f + 0.25f * rnd(i, 5)) * smooth(a / 2) * (1 - smooth((life - 0.8f) * 5)) * (1 - smooth((t - 36) / 2.5f));
            for (int h = -1; h <= 1; h += 2) { float cy = cos(yaw + h * beat * 0.9f) * h, sy = sin(yaw + h * beat * 0.9f) * h; Props.thing(m, KIT, MOTH, x, y, z + 0.0f, 0.10f, 0.995f, 0, cy, 0, -sy, sc * 1.35f, -99, 99, 1, 0, 0, 0); }
        }
        float b = t - 12;
        if (b >= 0 && b < 21) {                                                  // the hit: the needle rears up and stands in the foe's shadow, in one slim shaft of moon
            float up = ease(b / 2.2f), lean = PI * 0.5f * (1 - up), on = smooth(b * 2) * (1 - smooth((b - 13) / 8)), a = seen(m, X, Z), big = 1.08f, bx = X - sin(a) * 0.42f, bz = Z - cos(a) * 0.42f, tip = 3.75f * big;
            along(m, NEEDLE, bx, G + mix(1.35f, tip, up), bz - 2.0f * (1 - up), 0, -cos(lean), sin(lean), 0.785f, big, 1.25f, -99, 99, 0.6f * (1 - smooth(b / 4)) + 0.6f * smooth((b - 14) / 6), 0xFFE8F0FF, smooth((b - 14) / 6.5f));
            float h = 5.6f * ease(b / 3), wide = 0.62f + 0.75f * (1 - smooth(b / 5));
            for (int l = 0; l < 2; l++) {
                for (int j = 0; j < 7; j++) for (int k = -2; k <= 2; k++) { float g = j / 6f, w = k * 0.5f * wide * (1 - 0.25f * g); m.node(bx + cos(a) * w, G + 0.03f + h * g, bz - sin(a) * w, 0.13f * k + 0.3f + t * 0.004f * (l == 0 ? 1 : -1), 0.78f + 0.19f * g, alpha(l == 0 ? blend(0xFFF0EEFC, 0xFF5468C8, Math.abs(k) * 0.5f) : 0xFFC8D4FF, on * (k == -2 || k == 2 ? 0 : 1) * (1 - g * g * g) * (l == 0 ? 0.62f : 0.45f))); }
                m.net(SIGN_VEILA, l == 1, 5);
            }
            if (b < 7) { float o = 1 - smooth(b / 7); puff(m, X, G + 1.3f, Z, 0.9f + 1.5f * ease(b / 3), 0xFF3A4EB0, 0xFFC4D2FF, 0.62f * o); for (int l = 0; l < 2; l++) { m.ring(0, 0.5f + 1.9f * ease(b / 4), alpha(l == 0 ? 0xFF24348C : 0xFFC8D6FF, o * (l == 0 ? 0.9f : 0.5f))); m.ring(0.7f * sin(PI * clamp(b / 7)), 0.8f + 2.3f * ease(b / 4), 0x0024348C); m.turned(SOFT, l == 1, X, G + 0.06f, Z, 0, 1, 0, 18, 0, 0, 0.5f, 0.5f, 0, EVEN); } }
        }
    }

    // ================================================================== Pearl Rain
    private static final float[] PR_HAND = {0.393f, 0.771f, 0.060f, 0.279f, 0.979f, 0.451f, 0.107f, 1.621f, 0.468f, 0.201f, 1.511f, 0.545f, 0.567f, 0.891f, 0.261f, 0.535f, 1.250f, 0.529f, 0.483f, 1.856f, 0.215f, 0.474f, 1.897f, 0.080f, 0.480f, 1.893f, 0.091f, 0.489f, 1.886f, 0.110f, 0.500f, 1.879f, 0.129f, 0.508f, 1.872f, 0.144f, 0.511f, 1.869f, 0.151f};
    private static final float[] PR_HIT = {18, 21, 24, 27, 30, 32};
    private static void pearls(MagicMesh m, float t) {
        spot(m, 8.6f); float X = p[0], G = p[1], Z = p[2], yaw = seen(m, X, Z) + 0.72f, sy = sin(yaw), cy = cos(yaw), sc = 0.90f, Y = G + 5.0f + 0.08f * sin(t * 0.15f), HX = X - sy * 2.7f, HZ = Z - cy * 2.7f;
        if (t > 2 && t < 11.5f) {                                                // the string: taken from the neck, swung, thrown
            float g = smooth((t - 2) / 1.2f), fly = clamp((t - 6.4f) / 4.6f); at(PR_HAND, Math.min(t, 6.4f), q); float x = mix(q[0], X, smooth(fly)), y = mix(q[1], Y + 0.4f, ease(fly)), z = mix(q[2], Z, fly * (0.6f + 0.4f * fly)), size = 0.26f + 1.0f * smooth(fly * 1.3f);
            for (int i = 0; i < 14; i++) {
                float a = TAU * i / 14, u = (i - 6.5f) / 6.5f, off = smooth(fly * 3), X0 = mix(cos(a) * size * 0.75f, u * size * 1.45f, off), Y0 = mix(sin(a) * size - size, size * 0.42f * sin(u * 4.2f - t * 0.75f), off), r =   /* the clasp opens as it leaves the hand: a loose string, no hoop */ (0.055f + 0.10f * smooth(fly * 1.3f)) * g; m.facing(x, y, z, f);
                float bx = x + f[3] * X0 + f[6] * Y0, by = y + f[7] * Y0 + X0 * 0.2f, bz = z + f[5] * X0 + f[8] * Y0; disc(m, bx, by, bz, r * 1.28f, 0xFF8A3A64); disc(m, bx + f[0] * 0.03f, by + f[1] * 0.03f, bz + f[2] * 0.03f, r, 0xFFF4DCE4); m.sprite(SOFT, true, bx + f[0] * 0.04f - f[3] * r * 0.3f, by + r * 0.35f + f[1] * 0.04f, bz + f[2] * 0.04f - f[5] * r * 0.3f, r * 0.5f, 0, 0xD0FFFFFF);
            }
        }
        float born = ease((t - 9.6f) / 3), open = 1.22f * ease((t - 11.5f) / 4.5f) * (1 - (float) Math.pow(clamp((t - 40) / 3), 3)), end = clamp((t - 45) / 7), pant = 0.035f * sin(t * 0.45f) * (open > 0.2f ? 1 : 0), jolt = 0.12f * span(t, 42.8f, 43.2f, 43.4f, 45.5f);
        if (born > 0 && end < 1) {
            float size = sc * (0.15f + 0.85f * born), hot = 0.8f * (1 - smooth((t - 10.5f) / 3)) + 0.7f * end, y = Y - jolt + 0.7f * end * end; int rose = 0xFFFFD0DE;
            if (t < 16) puff(m, X, Y, Z, 1.1f + 2.2f * born, 0xFF8E3066, 0xFFFFC0D8, 0.55f * (1 - smooth((t - 11) / 5)));
            put(m, OYSTERLOW, HX, y, HZ, yaw, 0.20f * born, size, 1, -99, 99, hot, rose, smooth(end)); put(m, OYSTER, HX, y + 0.03f, HZ, yaw, -open - pant + 0.16f * born, size, 1, -99, 99, hot, rose, smooth(end));
            if (open > 0.1f) puff(m, HX + sy * 2.2f, y + 0.6f, HZ + cy * 2.2f, 1.3f, 0xFFC24C80, 0xFFFFC4D8, 0.35f * open);
        }
        float snap = t - 42.8f; if (snap > 0 && snap < 4) for (int i = 0; i < 9; i++) {       // clack: air is pressed out along the rim
            float a = yaw + (i - 4) * 0.33f, r = 3.7f + 1.1f * ease(snap / 3); m.sprite(SMOKE, false, HX + sin(a) * r, Y - 0.3f, HZ + cos(a) * r, 0.30f + 0.12f * snap, a, alpha(0xFFD0A6C0, 0.8f * (1 - snap / 4)));
        }
        for (int i = 0; i < 6; i++) {                                            // the six pearls
            float hit = PR_HIT[i], t0 = hit - 7.4f, t1 = hit - 4.6f, t2 = hit - 1.7f; if (t < Math.max(t0, 12) || t > 48) continue;
            foe(m, i, 8.6f); if (m.places < 0) q[0] = -1.6f + 1.6f * (i % 3); float side = (i % 3 - 1) * 1.15f, lx = HX + sy * 3.95f + cy * side, lz = HZ + cy * 3.95f - sy * side, ly = Y + 0.05f, a = i * 2.1f + 0.6f, gx = q[0] + sin(a) * 0.85f, gz = q[2] + cos(a) * 0.85f, r = 1.38f, x, y, z, dark = 1;
            if (t < t1) { float g = smooth((t - t0) / (t1 - t0)); x = mix(HX + sy * 1.7f + cy * side * 0.6f, lx, g); z = mix(HZ + cy * 1.7f - sy * side * 0.6f, lz, g); y = Y + 0.12f + 0.33f * g * g; r *= smooth((t - t0) / 1.4f); }
            else if (t < t2) { float g = (t - t1) / (t2 - t1); x = mix(lx, gx, g); z = mix(lz, gz, g); y = mix(ly + 0.4f, q[1] + 0.62f, g * g); }
            else if (t < hit) { float g = (t - t2) / (hit - t2); x = mix(gx, q[0] + sin(a) * 0.3f, g); z = mix(gz, q[2] + cos(a) * 0.3f, g); y = mix(q[1] + 0.62f, q[1] + 1.5f, g) + 0.55f * sin(PI * g); }
            else { float g = clamp((t - hit) / 7); x = q[0] + sin(a) * (0.3f + 2.1f * ease(g)); z = q[2] + cos(a) * (0.3f + 2.1f * ease(g)); y = q[1] + 0.68f + 0.9f * (1 - g) * Math.abs(cos(g * 5)); dark = 1 - smooth((t - 41 - 0.7f * i) / 3.2f); }
            float squash = t > t2 - 0.3f && t < t2 + 0.4f ? 0.78f : 1, dist = Math.max(0.5f, len(m.eye(0) - x, m.eye(1) - y, m.eye(2) - z)), bk = 0.45f / dist;
            if (r > 0.02f) { disc(m, x - (m.eye(0) - x) * bk, y - (m.eye(1) - y) * bk, z - (m.eye(2) - z) * bk, r * 0.522f * dark, 0xFFD48CA8); Props.thing(m, KIT, PEARL, x, y, z, sin(t * 0.5f) * sy * squash, cos(t * 0.5f) * squash, sin(t * 0.5f) * cy * squash, cy, 0, -sy, r * dark, -99, 99, 1, 0, 0, 0); }
            if (t > t1 && t < t2) for (int l = 0; l < 2; l++) { float v = Math.min(2.4f, (t - t1) * 1.1f); m.point(x, y + 0.2f, z, l == 0 ? 0.55f : 0.22f, alpha(l == 0 ? 0xFFA83266 : 0xFFFFD6E4, 0.85f)); m.point(x, y + 0.2f + v * 0.5f, z, l == 0 ? 0.42f : 0.15f, alpha(l == 0 ? 0xFF8E2A66 : 0xFFFFD6E4, 0.5f)); m.point(x, y + 0.3f + v, z, 0.05f, 0x008E2A66); m.ribbon(RIBBON, l == 1, 1, 0); }
            float b = t - t2; if (b > 0 && b < 3) puff(m, gx, q[1] + 0.35f, gz, 0.8f + 0.5f * b, 0xFFA82C62, 0xFFFFB0C8, 0.6f * (1 - b / 3));
            b = t - hit; float gone = i == 5 ? smooth((t - 46) / 4.5f) : smooth((b - 3.2f) / 2); if (b < 0 || gone >= 1) continue;
            float wide = 2.45f * (m.foes() > 1 ? 0.85f : 1) * ease((b + 0.5f) / 2.4f), flat = 1.44f * ease(b / 2.6f) * (1 - (i == 5 ? 0.95f * smooth((t - 42) / 4) : 0)), glint = 0.5f + 0.5f * sin(t * 0.55f + i); int sea = blend(0xFFFF9CC0, 0xFF7CE4DC, glint);
            for (int h = 0; h < 2; h++) put(m, PLATE, q[0], q[1] + 0.05f, q[2], yaw + i * 0.4f + h * PI, flat, wide, 1, -99, 99, 0.7f * (1 - smooth(b / 4)) + 0.16f, sea, gone);        // the ground answers with a shell of mother-of-pearl that claps open under the foe
            if (b < 7) {
                float on = 1 - smooth(b / 7); puff(m, q[0], q[1] + 1.2f, q[2], 1.3f + 1.2f * ease(b / 3), 0xFFB02C64, 0xFFFFB6CC, 0.7f * on);
                { int l = 0; m.ring(0, 0.7f * wide, alpha(l == 0 ? 0xFFC43C78 : 0xFFFFB4D0, on * (l == 0 ? 0.9f : 0.5f))); m.ring(0.30f * sin(PI * clamp(b / 7)), wide * 1.08f + 0.08f * b, alpha(l == 0 ? 0xFF2C9C9C : 0xFF9CF4E8, 0.55f * on)); m.ring(0.15f, wide * 1.34f + 0.12f * b, 0x002C9C9C); m.turned(SOFT, false, q[0], q[1] + 0.05f, q[2], 0, 1, 0, 16, 0, 0, 0.5f, 0.5f, 0, EVEN); }
            }
        }
    }

    // ================================================================== Mirror Lake
    private static final int[] BIG_PAVILION = big(PAVILION, 82), BIG_SWAN = big(SWAN, 34);
    /** The largest faces of a model: enough for its picture in the water. */
    private static int[] big(Props.Model o, int n) {
        Integer[] all = new Integer[o.faces]; float[] a = new float[o.faces];
        for (int i = 0; i < o.faces; i++) { all[i] = i; int k = i * 12; float x = o.at[k + 6] - o.at[k], y = o.at[k + 7] - o.at[k + 1], z = o.at[k + 8] - o.at[k + 2], u = o.at[k + 9] - o.at[k + 3], v = o.at[k + 10] - o.at[k + 4], w = o.at[k + 11] - o.at[k + 5]; a[i] = len(y * w - z * v, z * u - x * w, x * v - y * u); }
        java.util.Arrays.sort(all, (i, j) -> Float.compare(a[j], a[i]));
        int[] out = new int[Math.min(n, all.length)]; for (int i = 0; i < out.length; i++) out[i] = all[i];
        return out;
    }
    private static final float LAKE = 0.075f;
    private static float cz, cr;                                                 // the lake now: its middle and how far it reaches; set at the start of lake()
    private static float shore(float a) { return 1 + 0.055f * sin(3 * a + 0.8f) + 0.04f * sin(5 * a + 2.1f) + 0.025f * sin(8 * a); }
    private static final float[] w = new float[12];

    /** The picture of a thing in the water: what you see of it, upside down, laid over the surface towards you. */
    private static void picture(MagicMesh m, Props.Model o, int[] faces, float x, float y, float z, float yaw, float sc, float t, float shake, float k) {
        float ex = m.eye(0), ey = m.eye(1), ez = m.eye(2), sy = sin(yaw), cy = cos(yaw), v = seen(m, x, z), vx = sin(v) * 0.64f, vz = cos(v) * 0.64f;
        if (k <= 0.02f) return;
        int n = m.some(faces.length, faces.length / 2);
        next: for (int j = 0; j < n; j++) {
            int i = faces[j]; float far = 0;
            for (int c = 0; c < 4; c++) {
                float ax = o.at[i * 12 + c * 3] * sc, ay = o.at[i * 12 + c * 3 + 1] * sc + y, az = o.at[i * 12 + c * 3 + 2] * sc; w[c * 3] = x + cy * ax + sy * az; w[c * 3 + 1] = Math.max(0, ay); w[c * 3 + 2] = z - sy * ax + cy * az;
                far += len(w[c * 3] - ex, w[c * 3 + 1] - ey, w[c * 3 + 2] - ez) * 0.25f;
            }
            float ax = w[6] - w[0], ay = w[7] - w[1], az = w[8] - w[2], bx = w[9] - w[3], by = w[10] - w[4], bz = w[11] - w[5], nx = ay * bz - az * by, ny = az * bx - ax * bz, nz = ax * by - ay * bx;
            if ((o.kind[i] & 7) != 4 && nx * (ex - w[0]) + ny * (ey - w[1]) + nz * (ez - w[2]) <= 0) continue;
            float h = LAKE + 0.012f + 0.10f / (1 + 0.10f * far);
            for (int c = 0; c < 4; c++) {
                float up = w[c * 3 + 1], X = w[c * 3] + vx * up + shake * 0.06f * sin(up * 4 + t * 0.4f) * vz, Z = w[c * 3 + 2] + vz * up - shake * 0.06f * sin(up * 4 + t * 0.4f) * vx, r = len(X, 0, Z - cz); if (r > cr * 0.95f * shore((float) Math.atan2(X, Z - cz))) continue next;
                w[c * 3] = X; w[c * 3 + 2] = Z;
            }
            for (int c = 0; c < 4; c++) { int e = c == 2 ? 3 : c == 3 ? 2 : c, col = o.col[i * 4 + e]; m.node(w[e * 3], h, w[e * 3 + 2], o.uv[i * 8 + e * 2], o.uv[i * 8 + e * 2 + 1], alpha(tint(blend(col, 0xFF7C8CD0, 0.35f), 0.80f), k)); }
            m.net(KIT, false, 2);
        }
    }

    private static void lake(MagicMesh m, float t) {
        m.hold(8);
        float k = smooth((t - 3.6f) / 9), dry = smooth((t - 61) / 11.5f); cz = mix(0.75f, 8, k) * (1 - dry) + 8 * dry; cr = 7.3f * Math.max(0.02f, k) * (1 - dry);
        final int n = 26; float yaw = seen(m, 0, 8), PX = 0, PZ = 10.6f;
        if (t > 3.5f && dry < 1) {
            float dim = 1 - 0.0f * dry;
            for (int r = 0; r <= 2; r++) for (int i = 0; i <= n; i++) {           // the water: shallow at the bank, dark and deep blue in the middle
                float a = TAU * i / n, R = cr * shore(a) * (r == 0 ? 0.02f : r == 1 ? 0.62f : 1), x = sin(a) * R, z = cz + cos(a) * R, u = 0.5f + 0.5f * sin(x * 0.55f + 0.03f * t), v = 0.5f + 0.5f * sin((z - 8) * 0.45f - 0.02f * t); knot(m, x, LAKE - (r == 2 ? 0.055f : 0), z, 192, 40, 64, 64, u, v, alpha(r == 2 ? 0xFFC9DCEA : r == 1 ? 0xFF8FA6D0 : 0xFF6F7FB4, dim));
            }
            m.net(KIT, false, n + 1);
            for (int i = 0; i <= n; i++) for (int r = 0; r < 2; r++) { float a = TAU * i / n, R = cr * shore(a) * (r == 0 ? 1.0f : 0.90f) ; m.node(sin(a) * R, LAKE + 0.02f - (r == 0 ? 0.05f : 0), cz + cos(a) * R, r, i * 0.5f + t * 0.01f, alpha(0xFFEAF4FF, r == 0 ? 0.85f : 0)); }
            m.net(RIBBON, false, 2);                                              // a line of light along the bank
            for (int i = 0; i < 4; i++) { float a = yaw + PI * 0.25f + PI * 0.5f * (i == 2 ? 3 : i == 3 ? 2 : i); m.node(sin(a) * cr * 1.02f, LAKE + 0.07f, cz + cos(a) * cr * 1.02f, i % 2 * 0.499f, i / 2 * 0.499f, alpha(0xFFB8C8FF, 0.45f * k)); } m.net(SIGN_VEILA, true, 2);
        }
        float toe = span(t, 2.6f, 4, 9, 14); if (toe > 0) {                       // the ground answers her toe
            for (int l = 0; l < 2; l++) { m.ring(0, 0.06f, alpha(l == 0 ? 0xFF2C4C96 : 0xFFD8E8FF, toe)); m.ring(0.05f, 0.30f + 0.09f * (t - 2.6f), alpha(l == 0 ? 0xFF3A62B4 : 0xFFA8C4FF, 0.7f * toe)); m.ring(0, 0.5f + 0.16f * (t - 2.6f), 0x003A62B4); m.turned(SOFT, l == 1, 0.02f, 0.12f, 0.55f, 0, 1, 0, 16, 0, 0, 0.5f, 0.5f, 0, EVEN); }
            for (int i = 0; i < 5; i++) { float a = TAU * i / 5 + 0.4f, g = clamp((t - 3) / 6), r = 0.15f + 0.7f * g; disc(m, sin(a) * r, 0.15f + 1.7f * g * (1 - g) * (1 + 0.4f * rnd(i, 1)), 0.5f + cos(a) * r, 0.07f * (1 - g), i % 2 == 0 ? 0xFF6E94D8 : 0xFFDDEBFF); }
        }
        for (int i = 0; i < 8; i++) {                                             // stones of the bank rise one by one
            float a = TAU * (i + 0.5f + 0.4f * rnd(i, 21)) / 8 + 0.15f, up = ease((t - 9.5f - 0.9f * i) / 4) * (1 - smooth((t - 56 - 0.4f * i) / 5)), R = 7.3f * shore(a) * 1.02f; if (up <= 0.01f || cos(a) < -0.93f) continue;
            put(m, i % 2 == 0 ? ROCK0 : ROCK1, sin(a) * R, -0.75f * (1 - up), 8 + cos(a) * R, a + i, 0, 1.0f + 0.55f * rnd(i, 22));
        }
        float turn = PI * (1 - ease((t - 13.5f) / 6.8f)) - 0.05f * sin((t - 20) * 0.9f) * span(t, 19, 20.5f, 21, 28), away = clamp((t - 58) / 12), sc = 1.0f, py = LAKE - 5.6f * smooth(away) * smooth(away), look = turnTo(yaw, 0.6f);
        if (t > 6 && away < 1) picture(m, PAVILION, BIG_PAVILION, PX, py, PZ, look, sc, t, 1 + 2 * span(t, 13, 15, 22, 34), smooth((t - 8) / 2.5f) * (1 - smooth(away * 2)));
        if (t > 13.5f && away < 1) {                                              // it turns up out of the water
            put(m, PAVILION, PX, py, PZ, look, turn, sc, 1, -99, 99, 0.35f * span(t, 14, 15, 17, 22), 0xFFB8CCF4, 0);
            float drip = span(t, 16, 19, 24, 34); if (drip > 0.02f) for (int i = 0; i < 12; i++) {
                float a = TAU * i / 12 + look, c = Math.max(Math.abs(sin(a - look)), Math.abs(cos(a - look))), r = 2.3f / c, g = frac(t * 0.12f + rnd(i, 31)), x = PX + sin(a) * r, z = PZ + cos(a) * r, y = 2.7f * (1 - g * g); m.point(x, y + 0.45f * g, z, 0.03f, alpha(0xFF5E8AD0, drip)); m.point(x, y, z, 0.06f, alpha(0xFFE2EEFF, drip)); m.ribbon(MOON, false, 1, 0);
            }
        }
        float b = t - 18; if (b > 0 && b < 11) {                                  // the splash as it comes to stand
            float on = 1 - smooth(b / 11), high = 2.5f * sin(PI * clamp(b / 10)), R = 2.6f + 0.16f * b;
            for (int l = 0; l < 2; l++) { float c = l == 0 ? 1 : 0.72f; m.ring(0, R, alpha(l == 0 ? 0xFF2F55A8 : 0xFFBCD4FF, on * (l == 0 ? 1 : 0.5f))); m.ring(high * 0.62f * c, R + 0.45f, alpha(l == 0 ? 0xFF5E8CD8 : 0xFFE4F0FF, on * (l == 0 ? 0.85f : 0.5f))); m.ring(high * c, R + 1.25f, 0x005E8CD8); m.turned(RIBBON, l == 1, PX, LAKE, PZ, 0, 1, 0, 20, 10, 1, 0, 0.05f * l, 0, EVEN); }
            puff(m, PX, 1.4f, PZ, 2.8f, 0xFF3E5CB0, 0xFFC4D6FF, 0.35f * on);
        }
        float glide = (t - 29) / 35; if (glide > 0 && glide < 1) {                // the black swan passes by
            float g = glide, side = sin(yaw) * 1.0f, along = mix(-6.0f, 6.0f, smooth(g * 0.5f + 0.25f) * 2 - 0.5f), X, Z, up = smooth(g * 7), gone = smooth((g - 0.84f) * 6.5f), cy = cos(yaw), sy = sin(yaw); X = cy * along * 0.72f + sy * 3.5f; Z = 8 - sy * along * 0.72f + cy * 3.5f;
            float head = (float) Math.atan2(cy, -sy), y = LAKE - 0.10f - 2.9f * (1 - up) - 2.2f * gone + 0.03f * sin(t * 0.3f), size = 1.0f;
            picture(m, SWAN, BIG_SWAN, X, y + 0.05f, Z, head, size, t, 1, up * (1 - gone)); put(m, SWAN, X, y, Z, head, 0.03f * sin(t * 0.21f), size, 1, -99, 99, 0.5f * gone, 0xFF9FB4F0, gone);
            for (int l = -1; l <= 1; l += 2) { for (int j = 0; j < 6; j++) { float r = j * 0.75f, o = l * (0.35f + 0.28f * r); m.point(X - sin(head) * (r - 1.3f) + cos(head) * o, LAKE + 0.09f, Z - cos(head) * (r - 1.3f) - sin(head) * o, 0.10f * (1 - j / 6f) + 0.02f, alpha(0xFFE6F0FF, up * (1 - gone) * (1 - j / 5f))); } m.blade(STREAK, false, 1, 0, cos(head), 0, -sin(head)); }
        }
        if (t > 14 && dry < 0.9f) for (int i = 0; i < Math.min(4, Math.max(0, m.foes())); i++) {       // who wades in it: slow water round the knees
            float x = m.place[i * 3], z = m.place[i * 3 + 2], g = frac(t * 0.045f + i * 0.3f), on = smooth((t - 14) / 4) * (1 - dry);
            m.ring(0.10f * (1 - g), 0.5f + 0.75f * g, alpha(0xFF4468B8, 0.9f * on * (1 - g))); m.ring(0, 0.65f + 1.0f * g, 0x004468B8); m.turned(RIBBON, false, x, m.place[i * 3 + 1] + LAKE + 0.05f, z, 0, 1, 0, 8, 2, 1, 0, t * 0.02f, 0, EVEN);
        }
        m.hold(-1);
    }
}
