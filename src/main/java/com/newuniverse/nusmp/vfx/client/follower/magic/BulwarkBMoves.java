package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * Nine attacks of the Last Bulwark: real masonry ({@link BulwarkBModels}, from Blender: docs/owner/art/follower_rework/last_bulwark/kit/bulwarkb_kit.py) with gold light in its seams, and the tide of shadow it stands against.
 * {@link MagicMesh#SIGN_BULWARKB} is the seal of his gate. The poses are in last_bulwark/effects/bulwark_*.py. Render thread only, nothing is allocated while drawing.
 */
final class BulwarkBMoves {
    private BulwarkBMoves() {}

    static final java.util.Set<String> MOVES = java.util.Set.of("bulwark_barricade_line", "bulwark_guardians_vow", "bulwark_shatter_ground", "bulwark_siege_horn", "bulwark_gate_sigil", "bulwark_walls_challenge", "bulwark_tide_pushback", "bulwark_kneel_and_hold", "bulwark_shadow_breaker");
    private static final int WHITE = 0xFFFFF6DC, PALE = 0xFFFFE08A, GOLD = 0xFFFFB52E, AMBER = 0xFFE07A10, RUST = 0xFF7A3408, DUST = 0xFFCDBEA0, SAND = 0xFF9C8A6E, SHADE = 0xFF5A4E40, INK = 0xFF07050F, NIGHT = 0xFF1A1440, VIOLET = 0xFF5A44C8, LILAC = 0xFFA898FF;
    private static final float TAU = 6.2832f, PI = 3.1416f;

    static boolean draw(String move, MagicMesh m, float t) {
        if (t <= 0) return MOVES.contains(move);                                                                        // every one grows from nothing
        switch (move) {
            case "bulwark_barricade_line" -> barricade(m, t);
            case "bulwark_guardians_vow" -> vow(m, t);
            case "bulwark_shatter_ground" -> shatter(m, t);
            case "bulwark_siege_horn" -> horn(m, t);
            case "bulwark_gate_sigil" -> gate(m, t);
            case "bulwark_walls_challenge" -> challenge(m, t);
            case "bulwark_tide_pushback" -> tide(m, t);
            case "bulwark_kneel_and_hold" -> bastion(m, t);
            case "bulwark_shadow_breaker" -> beacon(m, t);
            default -> { return false; }
        }
        return true;
    }

    // ------------------------------------------------------------------ small parts all of them use
    private static final int KIT = KIT_BULWARKB, SEAL = SIGN_BULWARKB;
    private static final Props.Model[] STONES = {BulwarkBModels.STONE0, BulwarkBModels.STONE1, BulwarkBModels.STONE2}, SLABS = {BulwarkBModels.SLAB0, BulwarkBModels.SLAB1, BulwarkBModels.SLAB2}, RAGS = {BulwarkBModels.RAG0, BulwarkBModels.RAG1, BulwarkBModels.RAG2};
    /** The way a thing is turned: side, up and front, set by {@link #turn} or {@link #bone}. */
    private static float sx, sy, sz, ux, uy, uz, fx, fy, fz;
    /** Yaw to its left (+x), pitch = the nose goes up, roll round the way it looks. */
    private static void turn(float yaw, float pitch, float roll) {
        float c = cos(pitch), a = cos(yaw), b = sin(yaw); fx = b * c; fy = sin(pitch); fz = a * c;
        float x = a, z = -b, vx = fy * z, vy = fz * x - fx * z, vz = -fy * x, p = cos(roll), q = sin(roll);
        sx = x * p + vx * q; sy = vy * q; sz = z * p + vz * q; ux = vx * p - x * q; uy = vy * p; uz = vz * p - z * q;
    }
    /** Its y axis along d, its front as near as can be to n. Gives back how long d is. */
    private static float bone(float dx, float dy, float dz, float nx, float ny, float nz) {
        float l = Math.max(1e-5f, len(dx, dy, dz)); ux = dx / l; uy = dy / l; uz = dz / l;
        sx = uy * nz - uz * ny; sy = uz * nx - ux * nz; sz = ux * ny - uy * nx; float k = Math.max(1e-5f, len(sx, sy, sz)); sx /= k; sy /= k; sz /= k;
        fx = sy * uz - sz * uy; fy = sz * ux - sx * uz; fz = sx * uy - sy * ux; return l;
    }
    private static float len(float x, float y, float z) { return (float) Math.sqrt(x * x + y * y + z * z); }
    private static void put(MagicMesh m, Props.Model d, float x, float y, float z, float scale) { put(m, d, x, y, z, scale, 1, 0, 0, 0); }
    private static void put(MagicMesh m, Props.Model d, float x, float y, float z, float scale, float shine, float hot, int light, float gone) { Props.thing(m, KIT, d, x, y, z, ux, uy, uz, sx, sy, sz, scale, -99, 99, shine, hot, light, gone); }
    /** Up out of the ground with a small overshoot. */
    private static float rise(float x) { x = clamp(x) - 1; return 1 + 2.2f * x * x * x + 1.2f * x * x; }

    /** Stone dust: a slow puff with a dark foot, so it is seen against a pale sky too. {@code f} 0..1 is its life. */
    private static void dust(MagicMesh m, int k, float f, float x, float y, float z, float half, int argb, float on) {
        if (f <= 0 || f >= 1 || on <= 0.02f) return;
        float a = on * smooth(f * 7) * (1 - f * f), h = half * (0.45f + 0.75f * ease(f)), g = k * 1.9f + f * (k % 2 == 0 ? 0.6f : -0.6f); y = Math.max(y, h * 0.55f);
        m.sprite(SOFT, false, x, y, z, h * 1.75f, 0, alpha(blend(argb, SHADE, 0.45f), 0.90f * a)); m.sprite(k % 3 == 0 ? SMOKE : CLOUD, false, x, y + h * 0.10f, z, h * 0.85f, g + 1.4f, alpha(blend(argb, SHADE, 0.20f), 0.78f * a));
    }
    /** A burst of dust that rolls outward along the ground from a box of half sizes w and d; {@code f} 0..1. */
    private static void burst(MagicMesh m, int n, int salt, float f, float x, float z, float w, float d, float far, float half, float on) {
        if (f <= 0 || f >= 1) return;
        n = m.some(n, n / 2); float o = ease(f);
        for (int i = 0; i < n; i++) { float a = TAU * (i + 0.6f * rnd(i, salt)) / n, c = cos(a), s = sin(a), r = far * (0.6f + 0.4f * rnd(i, salt + 1)) * o; dust(m, i + salt, clamp(f * (0.85f + 0.3f * rnd(i, salt + 2))), x + c * (w + r), 0.25f + 0.5f * f * rnd(i, salt + 3), z + s * (d + r), half * (0.7f + 0.6f * rnd(i, salt + 4)), i % 2 == 0 ? DUST : SAND, on); }
    }
    /** A thick rolling front: billows side by side on a bow that opens along (dx, dz), {@code arc} to each side, {@code rows} high. {@code f} 0..1 is its life. */
    private static void front(MagicMesh m, int k, float f, float x, float y, float z, float dx, float dz, float arc, float r, int rows, float rise, float half, float on) {
        if (f <= 0 || f >= 1) return;
        int n = Math.max(7, Math.min(22, Math.round(2 * arc * r / (half * 1.05f)))); n = m.some(n, 7);
        for (int j = rows - 1; j >= 0; j--) for (int i = 0; i < n; i++) {
            float q = i / (n - 1f) * 2 - 1 + (j % 2) * 0.09f, v = rows == 1 ? 0 : j / (rows - 1f), a = q * arc, c = cos(a), s = sin(a), rr = r * (1 - 0.30f * v * v) * (1 + 0.06f * sin(i * 2.3f + k)), g = (1 - 0.35f * q * q) * (1 - 0.25f * v), h = half * g * (0.85f + 0.3f * rnd(i + j * 11, k)); int hue = (i + j) % 3 == 0 ? 0xFFF1E4C6 : (i + j) % 3 == 1 ? DUST : SAND;
            float px = x + (dx * c + dz * s) * rr, pz = z + (dz * c - dx * s) * rr, py = Math.max(h * 0.7f, y + rise * (v + 0.35f * rnd(i * 3 + j, k + 2))), al = on * smooth(f * 6) * (1 - f * f), turn = i * 1.7f + j - k * 0.7f + f * 5;
            float push = 0.55f * h * (rnd(i * 5 + j, k + 7) - 0.5f) * 2; px += (dx * c + dz * s) * push; pz += (dz * c - dx * s) * push; m.sprite(SOFT, false, px, py + 0.05f * h, pz, h * 2.1f, 0, alpha(blend(SHADE, hue, 0.55f), 0.95f * al)); m.sprite(i % 2 == 0 ? SMOKE : CLOUD, false, px, py - 0.10f * h, pz, h * (0.70f + 0.35f * rnd(i, k + 9)), turn + 1, alpha(blend(hue, SHADE, 0.30f), 0.80f * al));
        }
    }
    /** Stones thrown up from a place: {@code e} 0..1 of their flight. */
    private static void rubble(MagicMesh m, int n, int salt, float e, float x, float z, float w, float d, float far, float high, float size) {
        if (e <= 0 || e >= 1) return;
        n = m.some(n, n / 2);
        for (int i = 0; i < n; i++) { float a = i * 2.4f + salt, r = far * (0.35f + 0.65f * rnd(i, salt)) * e, h = high * (0.45f + 0.55f * rnd(i, salt + 1)), s = size * (0.5f + 0.8f * rnd(i, salt + 2)) * (1 - smooth((e - 0.8f) * 5)); turn(a + e * 5, e * (6 + i), i); put(m, STONES[(i + salt) % 3], x + cos(a) * (w + r), Math.max(0.08f, 4 * h * e * (1 - e)), z + sin(a) * (d + r), s); }
    }
    /** Small lights that rise from a place, sway and go out. */
    private static void motes(MagicMesh m, int n, int salt, float t, float x, float y, float z, float r, float high, float on) {
        if (on <= 0.02f) return;
        n = m.some(n, n / 2);
        for (int i = 0; i < n; i++) { float f = frac(t * (0.030f + 0.02f * rnd(i, salt)) + rnd(i, salt + 1)), a = i * 2.4f + 0.05f * t; m.sprite(SPARK, true, x + cos(a) * r * (0.4f + 0.6f * rnd(i, salt + 2)), y + high * f, z + sin(a) * r * (0.4f + 0.6f * rnd(i, salt + 2)), (0.07f + 0.09f * rnd(i, salt + 3)) * sin(PI * f), a, alpha(i % 3 == 0 ? WHITE : GOLD, on)); }
    }
    /** A tongue of gold light with a dark amber body, from its root along d, bent by b. */
    private static void tongue(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float bx, float bz, float half, float scroll, float on) {
        if (on <= 0.02f || half < 0.01f) return;
        int n = m.some(5, 3);
        for (int k = 0; k < 2; k++) {
            for (int i = 0; i <= n; i++) { float f = i / (float) n; m.point(x + dx * f + bx * f * f, y + dy * f * (k == 0 ? 1 : 0.8f), z + dz * f + bz * f * f, half * (k == 0 ? 1.25f : 0.62f) * (1 - 0.75f * f * f) * (0.55f + 0.45f * smooth(f * 4)), alpha(k == 0 ? blend(AMBER, RUST, f * 0.6f) : blend(WHITE, GOLD, f), on * (1 - f * f * f) * (k == 0 ? 0.92f : 1))); }
            m.ribbon(FLAME, k == 1, 0.9f, -scroll - k * 0.3f);
        }
    }
    /** A band of light between two places that hangs through or arches up by {@code bow}; it is drawn from its start (0..1 = {@code from} .. {@code to}). */
    private static void band(MagicMesh m, float x, float y, float z, float X, float Y, float Z, float bow, float side, float from, float to, float half, float scroll, float on) {
        if (on <= 0.02f || to <= from) return;
        int n = m.some(9, 5); float ax = Z - z, az = x - X, l = Math.max(0.01f, len(ax, 0, az));
        for (int k = 0; k < 2; k++) {
            for (int i = 0; i <= n; i++) { float q = i / (float) n, f = mix(from, to, q), b = 4 * f * (1 - f), w = half * (0.25f + 0.75f * sin(PI * clamp(q * 0.9f + 0.05f))); m.point(mix(x, X, f) + ax / l * side * b, mix(y, Y, f) + bow * b, mix(z, Z, f) + az / l * side * b, w * (k == 0 ? 1.5f : 0.7f), alpha(k == 0 ? AMBER : PALE, on * (k == 0 ? 0.85f : 1))); }
            m.ribbon(k == 0 ? STREAK : RIBBON, k == 1, 1.4f, -scroll);
        }
    }
    private static final float[] V = new float[3], Q = new float[20], FACE = new float[10];
    private static final int[] C = new int[4];
    /** The cracks full of light from the sheet, on something at a place, always facing you. */
    private static void wound(MagicMesh m, float x, float y, float z, float half, float left, float on) {
        if (on <= 0.02f) return;
        m.facing(x, y, z, FACE); float u = 64 / 256f, v = 192 / 256f, s = 63f / 256f; x += FACE[0] * 0.32f; y += FACE[1] * 0.32f; z += FACE[2] * 0.32f;
        for (int k = 0; k < 4; k++) { float p = k == 0 || k == 3 ? -1 : 1, q = k < 2 ? -1 : 1; Q[k * 5] = x + (FACE[3] * p + FACE[6] * q) * half; Q[k * 5 + 1] = y + (FACE[4] * p + FACE[7] * q) * half; Q[k * 5 + 2] = z + (FACE[5] * p + FACE[8] * q) * half; Q[k * 5 + 3] = u + s * (p * 0.5f + 0.5f); Q[k * 5 + 4] = v + s * (0.5f - q * 0.5f); C[k] = alpha(blend(AMBER, PALE, left), on * (0.35f + 0.65f * left)); }
        m.face(KIT, true, Q, C);
    }

    // ------------------------------------------------------------------ Barricade Line
    /** Five spiked pillars punch out of the ground from left to right, chains run after them from ring to ring, hang slack and are pulled tight; the seal of the gate lights up on each. */
    private static void barricade(MagicMesh m, float t) {
        if (t >= 58) return;
        final float z = 8, step = 2.05f; float down = smooth((t - 46) / 11), tight = t < 16 ? 0 : 1 - (float) Math.exp(-(t - 16) * 0.7f) * cos((t - 16) * 2.2f), run = ease(t / 13);
        for (int k = 0; k < 2; k++) {                                                                                  // the ground splits along the row before them
            for (int i = 0; i <= 12; i++) { float f = i / 12f, x = mix(-5.0f, 5.0f, f * run); m.point(x, 0.05f + 0.02f * k, z + 0.10f * sin(x * 3.1f), (k == 0 ? 0.62f : 0.24f) * (0.4f + 0.6f * sin(PI * f)), alpha(k == 0 ? INK : GOLD, (1 - down) * (k == 0 ? 0.9f : 1 - 0.7f * smooth((t - 18) / 12)))); }
            m.blade(k == 0 ? SMOKE : FLAME, k == 1, 3, k * -t * 0.05f, 0, 0, 1);
        }
        for (int i = 0; i < 5; i++) {
            float born = 2.6f + i * 2.55f, x = (i - 2) * step, up = rise((t - born) / 2.8f), wait = clamp((t - born + 3.5f) / 3.5f);
            if (t < born) { rubble(m, 4, i * 7, 0.12f + 0.10f * wait * (0.5f + 0.5f * sin(t * 3 + i)), x, z, 0.35f, 0.35f, 0.3f, 0.4f * wait, 0.55f * wait); continue; }
            float y = -4.8f * (1 - up) - 5.0f * down, lean = 0.05f * sin(i * 2.1f), shake = t < born + 6 ? 0.03f * sin(t * 5) * (1 - (t - born) / 6) : 0;
            turn(0, 0, lean + shake); put(m, BulwarkBModels.PILLAR, x, y, z, 1);
            float lit = smooth((t - born - 2) / 3) * (0.62f + 0.38f * (float) Math.exp(-Math.max(0, t - 16) * 0.18f)) * (1 - smooth((t - 42) / 6));
            for (int s = -1; s <= 1; s += 2) { m.sprite(SOFT, true, x, y + 2.42f, z + 0.60f * s, 0.62f, 0, alpha(AMBER, 0.5f * lit)); m.sign(SEAL, false, x, y + 2.42f, z + 0.605f * s, 0, 0, s, 0.45f, 0, alpha(RUST, 0.9f * lit)); m.sign(SEAL, true, x, y + 2.42f, z + 0.625f * s, 0, 0, s, 0.44f, 0, alpha(PALE, lit)); }
            float f = (t - born) / 15; burst(m, 5, i * 5, f, x, z, 0.6f, 0.6f, 1.1f, 0.62f, 0.95f); rubble(m, 4, i * 9 + 2, (t - born) / 12, x, z, 0.5f, 0.5f, 1.5f, 1.7f, 0.6f);
            if (i == 0) continue;
            float go = clamp((t - born - 1.2f) / 2.4f), off = smooth((t - 45) / 3);
            if (go > 0 && off < 1) for (int row = 0; row < 2; row++) {
                float yy = row == 0 ? 1.75f : 0.85f, x0 = x - step + 0.50f, x1 = x - 0.50f, sag = (row == 0 ? 0.34f : 0.26f) * (1 - tight) + 0.03f;
                for (int j = 0; j < 3; j++) {
                    float q = (j + 0.5f) / 3; if (q > go) break; float b = 4 * q * (1 - q), gx = mix(x0, x1, q), gy = yy - sag * b + y - 1.2f * off * off, slope = -sag * 4 * (1 - 2 * q) / (x1 - x0);
                    bone(1, slope, 0, 0, j % 2 == 0 ? 0 : 1, j % 2 == 0 ? 1 : 0); put(m, BulwarkBModels.LINK, gx, gy, z, 1.45f, 1, 0.35f * clamp(1 - Math.abs(t - 17) / 3), PALE, 0);
                }
                if (t > 15 && t < 23) { float g = clamp((t - 15.5f) / 6); m.sprite(SPARK, true, mix(-2 * step, 2 * step, clamp(g + (i - 2.5f) * 0.02f)), yy, z + 0.2f, 0.30f * sin(PI * g), t, alpha(WHITE, 0.8f)); }
            }
        }
        burst(m, 14, 90, (t - 16) / 18, 0, z, 4.6f, 0.5f, 1.6f, 0.75f, 0.85f);
        burst(m, 10, 70, (t - 46) / 12, 0, z, 4.4f, 0.4f, 0.9f, 0.7f, 0.8f);
    }

    // ------------------------------------------------------------------ Guardian's Vow
    /** Behind the weakest ally a stone knight comes up on one knee, full of cracks; its hand moves over and comes to rest on the ally's shoulder, and with one gold light its cracks and their wounds close. */
    private static void vow(MagicMesh m, float t) {
        if (t >= 60) return;
        float ax = m.places < 0 ? 2.4f : 0, ay = 0, az = m.places < 0 ? 3.2f : 0; if (m.places > 0) { ax = m.place[0]; ay = m.place[1]; az = m.place[2]; }
        float l = len(ax, 0, az), dx = l < 0.4f ? 0 : ax / l, dz = l < 0.4f ? -1 : az / l, up = rise((t - 1) / 11), gone = clamp((t - 46) / 13), heal = smooth((t - 20) / 20), hot = 0.75f * smooth((t - 43) / 8), y = ay - 3.6f * (1 - up);
        float bx = ax + dx * 1.78f, bz = az + dz * 1.78f, yaw = (float) Math.atan2(-dx, -dz), on = 1 - gone;
        turn(yaw, 0, 0); float shine = smooth((t - 4) / 8) * (1 - heal) * (0.8f + 0.2f * sin(t * 0.5f)) + 0.6f * clamp(1 - Math.abs(t - 21) / 3); float X = sx, Z = sz, F = fx, G = fz;
        put(m, BulwarkBModels.KNIGHT, bx, y, bz, 1, shine, hot, PALE, gone);
        float px = bx - X * 0.72f + F * 0.05f, py = y + 2.26f, pz = bz - Z * 0.72f + G * 0.05f, k = smooth((t - 10) / 6), q = clamp((t - 15.5f) / 4.5f); q = q * q * (3 - 2 * q);
        float hx = bx - X * mix(1.10f, 0.62f, k) + F * mix(0.35f, 1.25f, k), hy = y + mix(1.15f, 2.75f, k), hz = bz - Z * mix(1.10f, 0.62f, k) + G * mix(0.35f, 1.25f, k), wx = ax - X * 0.34f + dx * 0.42f, wy = ay + 1.66f, wz = az - Z * 0.34f + dz * 0.42f;      // where its wrist is: at its knee, lifted, on the shoulder
        hx = mix(hx, wx, q); hy = mix(hy, wy, q); hz = mix(hz, wz, q);
        final float A = 0.90f, B = 0.72f; float vx = hx - px, vy = hy - py, vz = hz - pz, d = len(vx, vy, vz), D = Math.min(d, A + B - 0.01f), c = (A * A + D * D - B * B) / (2 * D), h = (float) Math.sqrt(Math.max(0, A * A - c * c)); vx /= d; vy /= d; vz /= d;
        float ox = -X * 0.75f, oy = 0.65f, oz = -Z * 0.75f, dot = ox * vx + oy * vy + oz * vz; ox -= vx * dot; oy -= vy * dot; oz -= vz * dot; d = Math.max(0.01f, len(ox, oy, oz)); float ex = px + vx * c + ox / d * h, ey = py + vy * c + oy / d * h, ez = pz + vz * c + oz / d * h;
        bone(ex - px, ey - py, ez - pz, 0, 1, 0.01f); put(m, BulwarkBModels.UPPER, px, py, pz, 1, 1, hot, PALE, smooth(gone * 1.2f)); bone(px + vx * D - ex, py + vy * D - ey, pz + vz * D - ez, 0, 1, 0.01f); put(m, BulwarkBModels.FORE, ex, ey, ez, 1, 1, hot, PALE, smooth(gone * 1.2f));
        burst(m, 10, 3, (t - 1) / 18, bx, bz, 1.1f, 1.1f, 0.9f, 0.62f, 0.9f); rubble(m, 7, 4, (t - 2) / 13, bx, bz, 1.0f, 1.0f, 0.9f, 1.3f, 0.6f);
        float warm = smooth((t - 17) / 4) * (1 - smooth((t - 44) / 10)), sx0 = ax - X * 0.34f, sz0 = az - Z * 0.34f;
        m.halo(bx, y + 1.9f, bz, 1.2f, 2.6f, alpha(AMBER, 0.55f * warm)); m.light(sx0, ay + 1.55f, sz0, 0.75f + 0.5f * clamp(1 - Math.abs(t - 21) / 4), GOLD, 0.9f * warm);
        for (int i = 0; i < 4; i++) {                                                                                   // the light goes from its breast along the arm into them
            float go = (t - 17 - i * 1.5f) / 11, s = i - 1.5f; if (go <= 0 || go >= 1.6f) continue;
            float cx = bx + F * 0.42f, cz = bz + G * 0.42f; band(m, cx, y + 1.85f, cz, ax - X * 0.05f * s, ay + 1.0f, az - Z * 0.05f * s, 0.55f + 0.12f * i, 0.45f * s, clamp(go * 1.25f - 0.55f), clamp(go * 1.25f), 0.12f, t * 0.10f + i, 1 - smooth((go - 1.1f) * 2));
        }
        float open = smooth((t - 3) / 6) * (1 - heal); wound(m, ax, ay + 1.15f, az, 0.46f, 0.4f + 0.6f * warm, open); wound(m, ax + X * 0.1f, ay + 0.52f, az + Z * 0.1f, 0.36f, 0.4f + 0.6f * warm, open * 0.9f);
        for (int i = 0; i < 2; i++) { float s = 1 - 0.3f * i; m.sign(SOFT, true, ax, ay + 0.05f + 0.02f * i, az, 0, 1, 0, 1.9f * s, 0, alpha(i == 0 ? AMBER : GOLD, 0.6f * warm)); }
        motes(m, 16, 5, t, ax, ay + 0.1f, az, 0.85f, 2.1f, warm); motes(m, 14, 9, t, bx, 0.4f + 2.2f * (1 - gone), bz, 1.0f, 1.7f, sin(PI * clamp((t - 44) / 15)));
    }

    // ------------------------------------------------------------------ Shatter Ground
    /** The blow runs forward under the ground: paving comes up like drawbridges on both sides of a crack, pair after pair, earth and roots hanging from it, gold light standing in the gap; then it falls back. */
    private static void shatter(MagicMesh m, float t) {
        if (t >= 46) return;
        float down = smooth((t - 36) / 9), run = clamp((t - 5.5f) / 10.5f) * 11.4f;
        float hit = clamp((t - 5) / 14); burst(m, 9, 1, hit, -0.2f, 1.1f, 0.3f, 0.3f, 1.5f, 0.55f, 0.9f);
        if (t < 8) { float f = clamp(t / 5); motes(m, 8, 3, t * 1.5f, -0.35f, 0.6f, 0.75f, 0.45f, 1.2f, f); m.light(-0.35f, 1.15f - 0.7f * clamp((t - 3.5f) / 2), 0.85f, 0.65f * f, GOLD, 0.8f * (1 - smooth((t - 5) / 3))); }
        if (t > 5) for (int k = 0; k < 2; k++) {                                                                       // the open crack: black, with light deep in it
            for (int i = 0; i <= 14; i++) { float f = i / 14f, z = 0.7f + f * run; m.point(0.10f * sin(z * 2.3f), 0.04f + 0.03f * k, z, (k == 0 ? 1.25f : 0.60f) * (0.45f + 0.55f * smooth((1 - f) * 6)) * smooth(f * 8 + 0.15f), alpha(k == 0 ? INK : GOLD, (1 - down) * (k == 0 ? 1 : 1 - 0.6f * smooth((t - 24) / 10)))); }
            m.blade(k == 0 ? SOFT : FLAME, k == 1, 3, -t * 0.04f * k, 1, 0, 0);
        }
        for (int i = 0; i < 9; i++) {
            float z = 1.75f + 1.27f * i, born = 5.6f + 1.17f * i, e = (t - born) / 3, big = 0.92f + 0.03f * i;
            if (e <= -0.8f) continue;
            float open = e <= 0 ? 0 : (0.92f + 0.22f * rnd(i, 8)) * rise(e) + 0.55f * sin(PI * clamp((e - 0.2f) / 2.2f)) - 0.45f * smooth((t - born - 5) / 9), back = clamp((t - 27 - i * 0.7f) / 5), a = (open + 0.03f * sin(t * 1.7f + i * 2) * (1 - back)) * (1 - 0.86f * back * back), lift = -0.26f * (1 - clamp(e + 0.8f)) + 0.05f - 0.75f * down, ca = cos(a), sa = sin(a);
            for (int s = -1; s <= 1; s += 2) {
                sx = -s * ca; sy = sa; sz = 0; ux = s * sa; uy = ca; uz = 0; float w = big * (1 + 0.10f * rnd(i, 5 + s)); put(m, SLABS[(i * 2 + (s > 0 ? 1 : 0)) % 3], s * 1.50f * big, lift + 0.12f * e * clamp(1 - e), z + 0.08f * s, w);
            }
            if (e > 0) {
                float on = clamp(e * 2) * (1 - smooth((t - born - 9) / 13)); int n = m.some(2, 1);
                for (int j = 0; j < n * 2; j++) { float px = 0.55f * (j / (n * 2 - 1f) - 0.5f), hh = (1.7f + 1.3f * rnd(i, j)) * (0.4f + 0.6f * on), pz = z + 0.9f * (rnd(i, j + 4) - 0.5f); m.point(px, 0, pz, 0.62f, alpha(AMBER, on)); m.point(px * 1.6f, hh * 0.4f, pz, 0.52f, alpha(GOLD, 0.8f * on)); m.point(px * 2.4f, hh, pz, 0.30f, 0); m.ribbon(SOFT, true, 0, 0.5f); }
                rubble(m, 4, i * 5, (t - born) / 14, 0, z, 0.2f, 0.4f, 1.9f, 3.2f, 0.85f); if (i % 2 == 0) burst(m, 5, i * 3, (t - born) / 17, 0, z, 1.4f, 0.3f, 0.9f, 0.62f, 0.8f);
            }
        }
        burst(m, 12, 40, (t - 33) / 13, 0, 6.5f, 1.6f, 5.0f, 0.5f, 0.6f, 0.75f);
    }

    // ------------------------------------------------------------------ Siege Horn
    /** Where the middle of the horn's mouth is, and the way it blows (a little up and to the middle of the cone). */
    private static final float HX = 2.1f, HZ = -0.35f, YAW = -0.19f;
    /** A war horn as long as a cart comes up beside him, draws in air at its thin end until its mouth glows, and blows: thick rolling shells of air and dust, one after another, each wider than the last. */
    private static void horn(MagicMesh m, float t) {
        if (t >= 52) return;
        float up = rise(t / 6), down = smooth((t - 42) / 9), fill = smooth((t - 5) / 12), blow = smooth((t - 17) / 1.5f) * (1 - smooth((t - 32) / 6)), kick = t > 17 ? 0.32f * (float) Math.exp(-(t - 17) * 0.22f) : -0.10f * fill, y = -3.4f * (1 - up) - 3.6f * down + 0.02f * sin(t * 4) * (fill * (1 - blow) + 1.5f * blow), sway = 0.012f * sin(t * 5.3f) * blow;
        turn(YAW + sway, 0.05f * kick, 0); float X = fx, Z = fz, Sx = sx, Sz = sz, bx = HX - X * kick, bz = HZ - Z * kick; put(m, BulwarkBModels.HORN, bx, y, bz, 1.06f * (1 + 0.03f * fill * (1 - blow) + 0.03f * blow * sin(t * 2.6f)), 1, 0, 0, 0);
        burst(m, 9, 2, t / 15, HX, HZ, 0.8f, 1.6f, 0.8f, 0.58f, 0.9f); burst(m, 7, 8, (t - 42) / 10, HX, HZ, 0.8f, 1.6f, 0.5f, 0.55f, 0.8f);
        float mx = bx + X * 1.95f, my = y + 2.12f, mz = bz + Z * 1.95f, ex = bx - X * 2.68f, ey = y + 1.58f, ez = bz - Z * 2.68f;
        if (t > 4 && t < 19) for (int i = 0; i < 7; i++) {                                                              // the breath it takes
            float f = frac(t * 0.085f + i / 7f), a = i * 2.4f, on = sin(PI * clamp((t - 4) / 15)); 
            for (int j = 0; j <= 6; j++) { float q = clamp(f * 1.35f - 0.35f * (1 - j / 6f)), r = 1.5f * (1 - q) * (1 - q), s = a + 0.8f * (1 - q); m.point(ex - X * 2.4f * (1 - q) * (1 - q * 0.4f) + Sx * cos(s) * r, Math.max(0.1f, ey + sin(s) * r * 0.8f), ez - Z * 2.4f * (1 - q) * (1 - q * 0.4f) + Sz * cos(s) * r, 0.17f * (0.25f + 0.75f * (1 - q)), alpha(i % 3 == 0 ? SAND : DUST, on * sin(PI * clamp(f * 0.9f + 0.05f)) * j / 6f)); }
            m.ribbon(SMOKE, false, 1, -t * 0.05f);
        }
        m.light(mx - X * 0.35f, my, mz - Z * 0.35f, 0.55f + 0.95f * fill + 0.4f * blow, AMBER, (0.75f * fill + 0.3f * blow) * (1 - smooth((t - 30) / 8)));
        for (int k = 0; k < 3; k++) {                                                                                   // the waves: thick bows of dust, each rolls wider than the last
            float f = (t - 17 - k * 5.5f) / 15; if (f <= 0 || f >= 1) continue;
            float far = 0.6f + 9.4f * (0.4f * f + 0.6f * ease(f)), r = 1.05f + 0.43f * far, on = smooth(f * 7) * (1 - f * f * f), cx = mix(mx, 0, clamp(far / 9)), cy = mix(my, 0.2f, smooth(far / 6)), cz = mz + Z * far, th = 0.55f + 0.16f * far; 
            for (int p = 0; p < 2; p++) {                                                                               // the blow of sound: a round shell of bent air, clear in the middle, bright and gold at its edge
                for (int j = 0; j <= 5; j++) { float g = PI / 2 * j / 5; m.ring(th * 2.4f * sin(g) - 0.35f * th - 0.2f * p, Math.max(0.02f, r * 1.04f * cos(g)), alpha(p == 0 ? AMBER : j < 2 ? WHITE : PALE, on * (p == 0 ? 0.34f : 0.85f) * (1 - 0.12f * j))); }
                m.turned(SOFT, p == 1, cx, cy, cz, 0, 0, 1, m.some(24, 14), 0, 0, 0.5f, 0.5f, 0, p == 0 ? EVEN : RIM);
            }
            for (int h = 0; h < 3; h++) for (int p = 0; p < 2; p++) {                                                   // and the hoops that ride on it, each one a little behind
                float rr = r * (1.04f - 0.27f * h), dz = th * (h == 0 ? -0.35f : h == 1 ? 0.35f : 0.95f), w = (p == 0 ? 0.30f : 0.10f) * (0.6f + 0.05f * far) * (1 - 0.25f * h);
                for (int i = 0; i <= 28; i++) { float a = TAU * i / 28, q = rr * (1 + 0.018f * sin(a * 7 + t * 1.6f + h * 2)); m.point(cx + cos(a) * q, cy + sin(a) * q, cz + dz, w, alpha(p == 0 ? AMBER : WHITE, on * (p == 0 ? 0.7f : 0.95f) * (1 - 0.25f * h))); } m.ribbon(SOFT, p == 1, 0, 0.5f);
            }
            for (int i = 0; i < 9; i++) { float a = i * 2.4f + k, q = r * (0.45f + 0.5f * rnd(i + k * 9, 61)); m.streak(STREAK, true, cx + cos(a) * q, Math.max(0.15f, cy + sin(a) * q * 0.9f), cz - 0.4f, -cos(a) * 0.12f * far, -sin(a) * 0.10f * far, -(0.8f + 0.35f * far), 0.11f, alpha(PALE, 0.8f * on), alpha(AMBER, 0)); }
            front(m, k, f, cx, 0.35f, cz - far * 0.55f, X * 0.5f, 1, 0.80f, far * 0.55f + 0.6f, 1, 0.2f, 0.42f + 0.055f * far, 0.9f);
        }
        if (blow > 0.02f) for (int i = 0; i < 6; i++) {                                                                 // the breath itself, thick, right out of the mouth
            float a = i * TAU / 6 + t * 0.10f, r = 0.50f; m.point(mx - X * 0.5f, my, mz - Z * 0.5f, 0.42f, alpha(PALE, blow)); m.point(mx + X * 1.2f + Sx * cos(a) * r, my + sin(a) * r, mz + Z * 1.2f, 0.62f, alpha(DUST, 0.95f * blow)); m.point(mix(mx, 0, 0.35f) + cos(a) * r * 2.2f, my - 0.2f + sin(a) * r * 1.8f, mz + 2.8f, 0.80f, alpha(DUST, 0.7f * blow)); m.point(mix(mx, 0, 0.5f) + cos(a) * r * 3.6f, my - 0.3f + sin(a) * r * 2.6f, mz + 4.6f, 0.7f, 0); m.ribbon(SMOKE, false, 1.2f, -t * 0.12f - i * 0.2f);
        }
    }

    // ------------------------------------------------------------------ Gate Sigil
    /** The seal of his gate draws itself in the air; two towers and the wall between them come down on it, the portcullis slams, the seal burns on both sides of it, and its light goes to every ally and closes round them as plate armour. */
    private static final float[] KIN = {2.6f, 1.6f, -2.8f, 1.2f, 0.6f, -2.6f};                                           // where the allies of the picture stand
    private static void gate(MagicMesh m, float t) {
        if (t >= 72) return;
        final float z = 6.2f; float gone = clamp((t - 58) / 13), hot = 0.7f * smooth((t - 54) / 9), out = 1 - gone;
        float ink = smooth((t - 3) / 8) * (1 - smooth((t - 15) / 3.5f)); m.sign(SEAL, false, 0, 3.5f, z - 1.46f, 0, 0, -1, 3.32f, 0, alpha(AMBER, ink)); m.sign(SEAL, false, 0, 3.5f, z - 1.46f, 0, 0, 1, 3.32f, 0, alpha(AMBER, ink));
        if (t < 21) m.sigil(SEAL, 0, 3.5f, z - 1.5f, 0, 0, -1, 3.3f, 0.35f * (1 - ease(t / 16)), 0.16f, clamp(t / 11.5f), clamp((t - 15.5f) / 5), AMBER, GOLD);
        m.halo(0, 3.5f, z - 1.4f, 0.6f, 4.2f * smooth(t / 11), alpha(AMBER, 0.20f * smooth(t / 9) * (1 - smooth((t - 17) / 6))));
        turn(0, 0, 0);
        for (int s = -1; s <= 1; s += 2) { float f = clamp((t - 9.5f - (s > 0 ? 1.2f : 0)) / 6.3f); if (f > 0) put(m, BulwarkBModels.TOWER, s * 4.15f, 19 * (1 - f * f) * (f < 1 ? 1 : 0), z, 1, 1, hot, PALE, gone); }
        float w = clamp((t - 13) / 5.5f); if (w > 0) put(m, BulwarkBModels.GATEWALL, 0, 19 * (1 - w * w), z, 1, 1, hot, PALE, gone);
        float p = clamp((t - 18.6f) / 3.4f), jolt = t > 22 ? 0.10f * (float) Math.exp(-(t - 22) * 0.5f) * Math.abs(sin(t * 3)) : 0; if (w >= 1) Props.thing(m, KIT, BulwarkBModels.PORTCULLIS, 0, 4.6f * (1 - p * p) + jolt, z, 0, 1, 0, 1, 0, 0, 1, -99, 6.3f - 4.6f * (1 - p * p), 1, hot, PALE, gone);
        for (int s = -1; s <= 1; s += 2) { burst(m, 9, 6 + s, (t - (s > 0 ? 17 : 15.8f)) / 19, s * 4.15f, z, 1.8f, 1.8f, 2.0f, 0.95f, 0.95f); rubble(m, 6, 12 + s, (t - (s > 0 ? 17 : 15.8f)) / 14, s * 4.15f, z, 1.7f, 1.7f, 2.0f, 2.2f, 0.9f); }
        burst(m, 11, 30, (t - 22) / 18, 0, z, 1.7f, 0.9f, 2.0f, 0.85f, 0.9f);
        float lit = smooth((t - 21) / 2.5f), hold = lit * (0.80f + 0.20f * (float) Math.exp(-Math.max(0, t - 22) * 0.2f)) * (1 - smooth((t - 56) / 9));
        for (int s = -1; s <= 1; s += 2) {                                                                              // the great seal, before and behind
            float zz = z + 1.22f * s, r = 2.15f * (0.80f + 0.20f * lit); m.sprite(SOFT, true, 0, 3.0f, zz, r * 1.7f, 0, alpha(AMBER, 0.42f * hold)); m.sign(SEAL, false, 0, 3.0f, zz - 0.05f * s, 0, 0, s, r * 1.03f, 0, alpha(RUST, 0.95f * hold)); m.sign(SEAL, true, 0, 3.0f, zz, 0, 0, s, r, 0, alpha(PALE, hold)); m.sign(SEAL, true, 0, 3.0f, zz + 0.10f * s, 0, 0, s, r, 0, alpha(GOLD, 0.6f * hold));
        }
        int n = m.places < 0 ? 3 : Math.min(5, m.places); motes(m, 20, 4, t, 0, 1.0f, z - 1.6f, 3.4f, 4.5f, hold);
        for (int i = -1; i < n; i++) {
            float ax = i < 0 ? 0 : m.places < 0 ? KIN[i * 2] : m.place[i * 3], ay = i < 0 || m.places < 0 ? 0 : m.place[i * 3 + 1], az = i < 0 ? 0 : m.places < 0 ? KIN[i * 2 + 1] : m.place[i * 3 + 2], late = 22.5f + 0.8f * (i + 1), go = (t - late) / 7, on = smooth((t - late - 4) / 3), end = clamp((t - 60 - i) / 9);
            for (int j = 0; j < 2; j++) if (go > 0 && go < 1.7f) band(m, (j * 2 - 1) * 1.0f, 3.2f, z - 1.4f, ax, ay + 1.2f, az, 1.5f + 0.5f * j, (j * 2 - 1) * 1.2f, clamp(go - 0.55f), clamp(go), 0.17f, t * 0.12f + j, 0.8f);
            if (on <= 0 || end >= 1) continue;
            float s = i < 0 ? 1.28f : 1.10f, flash = clamp(1 - (t - late - 6) / 5); turn((float) Math.atan2(-ax, z - az), 0, 0); put(m, BulwarkBModels.ARMOUR, ax, ay - 0.04f, az, s * (1.55f - 0.55f * on), 1, 0.04f + 0.55f * flash + 0.10f * sin(t * 0.25f + i) * sin(t * 0.25f + i), WHITE, end);
            for (int q = -1; q <= 1; q += 2) { float px = ax + fx * 0.40f * s * q, pz = az + fz * 0.40f * s * q; m.sign(SEAL, false, px, ay + 1.20f * s, pz, fx * q, 0, fz * q, 0.21f * s, 0, alpha(RUST, on * (1 - end))); }
            m.halo(ax, ay + 1.15f, az, 0.35f, 1.35f, alpha(GOLD, 0.55f * on * (1 - end))); motes(m, 6, 20 + i, t, ax, ay + 0.3f, az, 0.6f, 1.7f, on * (1 - end));
        }
        motes(m, 26, 50, t, 0, 7.5f * out, z, 5.2f, 3.0f, sin(PI * clamp((t - 56) / 15)));
    }

    // ------------------------------------------------------------------ Wall's Challenge
    /** A wall with a bearded face grows out of the ground behind him, stone dust runs off it; the lids slide up over burning eyes, the brows come down, the jaw falls open and it roars. Then dust is drawn from every foe's head toward its eyes. */
    private static void challenge(MagicMesh m, float t) {
        if (t >= 74) return;
        final float z = -3.6f; float up = rise((t - 1) / 13), down = smooth((t - 61) / 12), wake = smooth((t - 14) / 5), jaw = clamp((t - 20.5f) / 3.5f), roar = smooth((t - 22.5f) / 2) * (1 - smooth((t - 48) / 6)); jaw = jaw * jaw * (1 - smooth((t - 48) / 6));
        float grind = t < 14 ? 0.05f * sin(t * 5.1f) : 0.035f * roar * sin(t * 6.3f), y = -8.6f * (1 - up) - 9.0f * down, x = grind;
        turn(0, 0, 0); put(m, BulwarkBModels.FACE, x, y, z, 1, 0.25f + 0.75f * wake, 0, 0, 0); put(m, BulwarkBModels.BROWS, x, y + 0.22f - 0.36f * wake, z, 1); 
        float shut = 1 - wake; Props.thing(m, KIT, BulwarkBModels.LIDS, x, y + 0.92f * wake, z + 0.14f - 0.36f * wake, 0, 1, 0, 1, 0, 0, 1, -99, 99, 1, 0, 0, 0);
        put(m, BulwarkBModels.JAW, x, y - (1.05f + 0.06f * sin(t * 3.7f)) * jaw, z + 0.10f * jaw, 1);
        for (int s = -1; s <= 1; s += 2) { m.sprite(SOFT, true, x + 1.16f * s, y + 3.95f, z + 1.1f, 1.15f + 0.35f * roar, 0, alpha(AMBER, 0.75f * wake * (1 - down))); for (int j = 0; j < 2; j++) tongue(m, x + (1.35f + 0.35f * j) * s, y + 4.05f, z + 0.85f, 0.35f * s, 0.9f + 0.25f * j, 0.15f, 0.35f * s, 0, 0.20f, t * 0.10f + j, 0.9f * wake * roar); }
        m.light(x, y + 1.9f, z + 0.95f, 1.3f, AMBER, 0.85f * jaw);
        burst(m, 16, 5, (t - 1) / 22, 0, z, 4.8f, 1.0f, 1.3f, 1.0f, 0.95f); rubble(m, 12, 6, (t - 2) / 15, 0, z, 4.6f, 1.0f, 1.3f, 2.6f, 1.0f); burst(m, 14, 25, (t - 61) / 13, 0, z, 4.8f, 1.0f, 0.8f, 0.95f, 0.85f);
        for (int i = 0; i < 9; i++) {                                                                                   // dust that runs down over the stones
            float px = -4.2f + 1.05f * i + 0.3f * rnd(i, 3), on = (t < 22 ? smooth((t - 4) / 5) : 0.35f + 0.65f * roar) * (1 - smooth((t - 58) / 8)), top = 6.5f - 1.4f * rnd(i, 4), l = 1.8f + 1.6f * rnd(i, 5); if (on < 0.03f) continue;
            for (int j = 0; j <= 5; j++) { float f = j / 5f; m.point(px + 0.10f * sin(f * 5 + t * 0.2f + i), y + top - l * f, z + 0.75f + 0.55f * f, 0.10f + 0.24f * f, alpha(i % 2 == 0 ? DUST : SAND, on * (1 - f) * (0.4f + 0.6f * smooth(f * 5)))); } m.ribbon(SMOKE, false, 1.2f, -t * 0.11f - i * 0.37f);
        }
        for (int k = 0; k < 3; k++) {                                                                                   // the roar: thick waves of dust roll from its mouth to all sides, over the ground
            float f = (t - 23 - k * 5) / 18; float r = 3.2f + 9.0f * (0.3f * f + 0.7f * ease(f)); front(m, k, f, 0, 0.35f, -0.9f, 0, 1, 1.45f, r, 1, 0.35f, 0.55f + 0.075f * r, 1);
        }
        if (roar > 0.02f) for (int i = 0; i < 5; i++) { float a = (i - 2) * 0.5f; for (int j = 0; j <= 5; j++) { float f = j / 5f, w = f * f; m.point(x + a * (0.4f + 6 * f * 0.6f), y * (1 - f) + 1.8f + 1.1f * f + 0.3f * sin(f * 6 - t * 0.5f + i) * f, z + 0.9f + 7.5f * f, 0.34f + 0.75f * sin(PI * 0.8f * f), alpha(f < 0.3f ? blend(GOLD, SAND, f * 3) : DUST, roar * (1 - w) * 0.85f)); } m.ribbon(SMOKE, false, 1.4f, -t * 0.13f - i * 0.21f); }
        float pull = smooth((t - 31) / 6) * (1 - smooth((t - 56) / 6));
        if (pull > 0.02f) for (int i = 0; i < 8; i++) {                                                                 // nobody looks away: the air at every head streams toward its eyes
            float a = PI * (-0.12f + 1.24f * (i + 0.5f) / 8), r = 8.2f + 2.2f * rnd(i, 8), hx = cos(a) * r, hz = z + 2 + sin(a) * r, ex = i < 4 ? 1.16f : -1.16f; 
            for (int j = 0; j < 7; j++) { float f = frac(j / 7f + rnd(i, 9) + t * 0.035f), b = 4 * f * (1 - f), g = pull * smooth(f * 6) * smooth((1 - f) * 4), dx = (x + ex - hx), dy = y + 2.3f, dz = z + 1.2f - hz; float px = hx + dx * f + 0.9f * b * sin(i * 2.1f + f * 3), py = 1.65f + dy * f - 0.8f * b + 0.25f * sin(j * 2.4f + t * 0.2f), pz = hz + dz * f; m.halo(px, py, pz, 0.12f, 0.45f, alpha(AMBER, 0.55f * g)); m.streak(LICK, false, px, py, pz, dx * 0.05f, dy * 0.05f, dz * 0.05f, 0.20f * (0.7f + 0.6f * rnd(j, i)), alpha(AMBER, 0.9f * g), alpha(PALE, g)); }
        }
    }

    // ------------------------------------------------------------------ Tide Pushback
    private static final int ACROSS = 13, ROUND = 10;
    /** A point of the wave: {@code u} -1..1 from its foot on his side over the crest to its far foot, {@code q} -1..1 across the lane, {@code c} which way it curls (-1 toward him, 1 away). Into {@link #V}. */
    private static void swell(float u, float q, float z, float high, float c, float t) {
        float a = Math.abs(u), s = u < 0 ? -1 : 1, wide = 6.4f, edge = 1 - 0.88f * q * q * q * q, h = high * edge * (1 + 0.10f * sin(q * 5 + t * 0.21f) + 0.05f * sin(q * 11 - t * 0.33f)), y = 1 - (float) Math.pow(a, 1.35), f = s * (float) Math.pow(a, 0.85) * (1.15f + 0.22f * h), lip = clamp(s * c) * sin(PI * clamp(a / 0.62f));
        V[0] = q * wide; V[1] = Math.max(0, h * (y - 0.16f * lip)) - 0.03f; V[2] = z + f + c * (0.34f * h * y * y + 0.34f * h * lip) + 0.35f * sin(q * 4 + t * 0.12f) - c * 0.9f * q * q;
    }
    private static final float[] HANDS = {-0.80f, 1.25f, 0.2f, -0.50f, 1.6f, 0.9f, -0.17f, 1.35f, 0.4f, 0.12f, 1.85f, 1.2f, 0.42f, 1.4f, 0.6f, 0.72f, 1.6f, 0.0f, 0.90f, 1.15f, 1.0f}, HELMS = {-0.66f, 0.46f, -0.30f, 0.60f, 0.02f, 0.40f, 0.30f, 0.62f, 0.60f, 0.44f};
    /** A wave of shadow with hands and drowned helmets in it runs at him, breaks on a line of border stones and gold light, is stopped there, and is rolled back down the lane, higher and higher, until it breaks far away. */
    private static void tide(MagicMesh m, float t) {
        if (t >= 76) return;
        final float line = 3.6f; float come = clamp(t / 19), push = clamp((t - 26) / 30), roll = push * (0.55f + 0.45f * push), z = t < 26 ? mix(17, line + 3.4f, come * (2 - come)) + 0.12f * sin(t * 1.4f) * smooth((t - 19) / 2) : mix(line + 3.4f, 23.5f, roll), curl = mix(-1, 1, smooth((t - 24.5f) / 6)), fall = smooth((t - 56) / 14), high = (0.4f + 2.9f * smooth(t / 17) + 0.5f * clamp((t - 19) / 6) + 2.6f * smooth(push * 1.2f)) * (1 - 0.94f * fall), on = 1 - smooth((t - 64) / 11);
        // the border stones, and the light that stands on them and then drives the wave
        float wall = smooth((t - 13) / 7), gone = smooth((t - 58) / 13), stay = smooth((t - 4) / 3);
        for (int i = 0; i < 6; i++) { float f = rise((t - 3 - Math.abs(i - 2.5f) * 1.6f) / 4); if (f <= 0 || gone >= 1) continue; turn(0, 0, 0.03f * sin(i * 3)); put(m, BulwarkBModels.BORDER, (i - 2.5f) * 2.06f, -1.9f * (1 - f) - 2.0f * gone, line, 1.02f); if (t > 3) m.light((i - 2.5f) * 2.06f, 1.28f - 2.0f * gone, line, 0.55f, AMBER, 0.7f * stay * f * (1 - gone)); }
        float lz = t < 26 ? line + 0.5f : z - 2.0f - 0.25f * high, tall = (1.9f + 0.9f * smooth((t - 24) / 3)) * wall * (1 + 0.5f * push), strong = wall * (1 - smooth((t - 50) / 10));
        if (strong > 0.02f) for (int k = 0; k < 3; k++) {
            int n = m.some(16, 9); for (int j = 0; j < 4; j++) for (int i = 0; i <= n; i++) { float q = i / (float) n * 2 - 1, h = tall * (1 + 0.18f * sin(q * 9 + t * 0.4f + k)) * (k == 1 ? 0.8f : 1); m.node(q * 6.1f, h * j / 3f, lz + (k - 1) * 0.30f + (t >= 26 ? (0.35f * j - 0.9f * q * q) * smooth((t - 26) / 6) : 0.05f * j * sin(q * 6 + t * 0.3f)), q * 1.1f + 0.5f * k, 0.95f - j * 0.16f + t * 0.05f, alpha(k == 0 ? AMBER : k == 1 ? PALE : GOLD, strong * smooth((1 - Math.abs(q)) * 9) * (j == 3 ? 0 : 1 - 0.22f * j) * (k == 0 ? 0.9f : 0.8f))); }
            m.net(k == 0 ? SOFT : FLAME, k > 0, n + 1);
        }
        // from his shield to the line
        float beam = smooth((t - 14) / 4) * (1 - smooth((t - 44) / 8)); m.light(-0.15f, 1.25f, 0.95f, 0.8f + 0.7f * clamp(1 - Math.abs(t - 26) / 4), GOLD, beam);
        for (int i = 0; i < 5; i++) { float q = (i - 2) * 0.5f; for (int j = 0; j <= 6; j++) { float f = j / 6f; m.point(mix(-0.15f, q * 5.2f, f * f), mix(1.25f, 0.9f, f), mix(0.95f, line - 0.2f, (float) Math.sqrt(f) * 0.4f + 0.6f * f), 0.14f + 0.30f * f, alpha(i % 2 == 0 ? GOLD : AMBER, 0.75f * beam * (1 - f * f))); } m.ribbon(FLAME, true, 1, -t * 0.1f - i * 0.3f); }
        if (on <= 0.01f || high < 0.05f) return;
        // the wave: a firm dark body, light veins that slide over it, torn foam along the crest
        for (int i = 0; i < 5; i++) m.sign(SOFT, false, (i - 2) * 2.7f, 0.04f, z, 0, 1, 0, 3.0f + 0.35f * high, 0, alpha(INK, 0.95f * on * clamp(high)));
        for (int k = 0; k < 2; k++) {
            for (int i = 0; i < ROUND; i++) for (int j = 0; j < ACROSS; j++) {
                float u = i / (ROUND - 1f) * 2 - 1, q = j / (ACROSS - 1f) * 2 - 1; swell(u, q, z, high * (k == 0 ? 1 : 1.015f), curl, t);
                if (k == 0) { float w = Math.abs(frac((u * 0.9f + t * 0.035f) * 0.5f) * 2 - 1), v = Math.abs(frac(q * 1.5f + 0.25f) * 2 - 1); int s = (int) (255 * (0.55f + 0.45f * V[1] / Math.max(0.5f, high))); m.node(V[0], V[1] - 0.6f * smooth((t - 66) / 9), V[2], (64.6f + 62.8f * v) / 256, (128.6f + 62.8f * w) / 256, 0xFF000000 | s << 16 | s << 8 | Math.min(255, s + 40)); }
                else m.node(V[0], V[1], V[2], q * 2.2f, u * 1.1f - curl * t * 0.045f, alpha(blend(VIOLET, LILAC, clamp(V[1] / Math.max(0.5f, high))), on * (0.25f + 0.5f * clamp(V[1] / Math.max(0.5f, high))) * smooth((1 - Math.abs(u)) * 5)));
            }
            m.net(k == 0 ? KIT : RIBBON, k == 1, ACROSS);
        }
        int n = m.some(18, 10);
        for (int i = 0; i < n; i++) {                                                                                   // spray that is torn off the lip
            float q = (i + 0.5f) / n * 2 - 1, f = frac(t * 0.075f + rnd(i, 2)), a = sin(PI * f) * on; swell(0.12f * curl, q, z, high, curl, t); float X = V[0], Y = V[1], Z = V[2], l = 0.6f + 0.28f * high;
            for (int j = 0; j <= 3; j++) { float g = j / 3f; m.point(X + 0.2f * sin(i + g * 3), Y - 0.15f + l * (0.75f * g - 0.95f * g * g * f), Z + curl * l * (0.3f + g) * (0.4f + 0.6f * f), (0.34f + 0.05f * high) * (1 - 0.7f * g), alpha(i % 3 == 0 ? VIOLET : i % 3 == 1 ? NIGHT : INK, a * (1 - 0.4f * g))); } m.ribbon(i % 3 == 0 ? FLAME : SMOKE, false, 0.9f, -t * 0.08f - i * 0.3f);
        }
        float body = clamp(high / 2.2f) * (1 - fall);
        if (body > 0.15f) for (int i = 0; i < 7; i++) {
            float q = HANDS[i * 3], s = HANDS[i * 3 + 1] * (0.62f + 0.12f * high) * smooth(body), g = 0.5f + 0.5f * sin(t * 0.22f + i * 2.1f); swell(0.10f * curl + 0.18f * Math.abs(curl) * curl * (i % 2), q, z, high, curl, t); bone(0.35f * sin(i * 1.7f + t * 0.1f), 0.85f + 0.25f * g, curl * (0.95f - 0.45f * g), 0, -0.6f, curl == 0 ? 0.01f : curl); put(m, BulwarkBModels.HAND, V[0], V[1] - 0.10f + 0.25f * g - 1.5f * fall, V[2] + 0.2f * curl, s);
        }
        if (body > 0.15f) for (int i = 0; i < 5; i++) { swell(curl * HELMS[i * 2 + 1], HELMS[i * 2], z, high, curl, t); turn((curl > 0 ? 0 : PI) + 0.4f * sin(i * 2 + t * 0.08f), 0.3f * sin(t * 0.17f + i), 0.35f * sin(t * 0.13f + i * 1.7f)); put(m, BulwarkBModels.HELM, V[0], V[1] + 0.20f + 0.12f * sin(t * 0.3f + i) - 1.5f * fall, V[2] + 0.25f * curl, 1.45f * smooth(body), 1, 0.28f, LILAC, 0); }
        if (t > 55) for (int i = 0; i < 14; i++) {                                                                      // where it breaks it is thrown up once more, forward and high
            float q = (i + 0.5f) / 7 - 1, f = (t - 55.5f - rnd(i, 7) * 4) / 15; if (f <= 0 || f >= 1) continue; float l = 3.4f + 2.6f * rnd(i, 8), up = sin(PI * Math.min(1, f * 1.05f));
            for (int j = 0; j <= 4; j++) { float g = j / 4f; m.point(q * 5.8f + q * 1.4f * g * f, l * up * g * (1.25f - 0.35f * g), z + 1.2f + (1.6f + 3.2f * f) * g * g, 0.75f * (1 - 0.65f * g) * (1 - 0.4f * f), alpha(i % 3 == 0 ? VIOLET : i % 3 == 1 ? NIGHT : INK, 1 - f * f)); } m.ribbon(FLAME, false, 0.9f, -t * 0.05f - i * 0.3f);
        }
        for (int i = 0; i < 10; i++) { float q = i / 9f * 2 - 1, f = (t - 55 - rnd(i, 6) * 3) / 18; if (f <= 0 || f >= 1) continue; m.sprite(CLOUD, false, q * 6.4f, 0.6f + 2.6f * f * (1 - f), z + 1.5f + 3 * ease(f), 1.0f + 1.2f * f, i + f, alpha(i % 2 == 0 ? NIGHT : INK, 0.9f * (1 - f))); }
    }

    // ------------------------------------------------------------------ Kneel and Hold
    /** On one knee: stone after stone flies out of his shield, turns over and locks, course on course, until a pointed bastion with buttresses, slits and merlons stands round him. The shadow runs against its edge and parts to both sides like a sea on a rock. */
    private static void bastion(MagicMesh m, float t) {
        if (t >= 76) return;
        int n = BulwarkBModels.BASTION.length; final float hx = -0.15f, hy = 0.85f, hz = 0.75f;
        for (int i = 0; i < n; i++) {
            float in = clamp((t - 0.6f - i * 0.29f) / 4.4f), back = clamp((t - 61 - (n - 1 - i) * 0.22f) / 5.5f), f = in * in * (3 - 2 * in) * (1 - back * back); if (f <= 0.02f) continue;
            Props.Model d = BulwarkBModels.BASTION[i]; float x = d.mid[0], y = d.mid[1], z = d.mid[2], s = 0.12f + 0.88f * smooth(f * 1.15f), b = 4 * f * (1 - f), snap = in >= 1 && back <= 0 ? 0.03f * clamp(1 - (t - 5 - i * 0.29f) / 2) : 0;
            turn((1 - f) * (i % 2 == 0 ? 2.6f : -2.6f), (1 - f) * 1.8f, (1 - f) * (i % 3 - 1)); float px = mix(hx, x, f) + x * 0.22f * b, py = mix(hy, y, f) + 0.75f * b + snap, pz = mix(hz, z, f) + 0.5f * b;
            put(m, d, px - (sx * x + ux * y + fx * z) * s, py - (sy * x + uy * y + fy * z) * s, pz - (sz * x + uz * y + fz * z) * s, s, 1, 0.75f * (1 - smooth(f * 1.3f - 0.3f)) + 0.5f * clamp(1 - Math.abs(t - 5.2f - i * 0.29f) / 1.6f), PALE, 0);
        }
        float work = smooth(t / 3) * (1 - smooth((t - 14) / 4)) + smooth((t - 61) / 3) * (1 - smooth((t - 72) / 4)); m.light(hx, hy, hz, 0.95f, GOLD, work); motes(m, 10, 2, t * 2, hx, hy - 0.3f, hz, 0.9f, 1.6f, work);
        burst(m, 9, 3, (t - 3) / 15, 0, 0.6f, 2.5f, 1.8f, 0.7f, 0.55f, 0.85f);
        float seal = smooth((t - 15) / 2) * (0.72f + 0.28f * (float) Math.exp(-Math.max(0, t - 16) * 0.15f)) * (1 - smooth((t - 57) / 5));
        for (int s = -1; s <= 1; s += 2) { float a = 0.95f, nx = s * 0.575f * a, nz = 0.805f * a, ny = 0.20f, x = s * 1.27f, y = 2.42f, z = 1.62f; m.sprite(SOFT, true, x + nx * 0.2f, y, z + nz * 0.2f, 1.0f, 0, alpha(AMBER, 0.45f * seal)); m.sign(SEAL, false, x, y, z, nx, ny, nz, 0.70f, 0, alpha(RUST, 0.9f * seal)); m.sign(SEAL, true, x + nx * 0.05f, y, z + nz * 0.05f, nx, ny, nz, 0.68f, 0, alpha(PALE, seal)); }
        // his word holds: a dome of golden light stands round the wall, arrows of shadow break on it, and it throws back whoever is close
        float dome = rise((t - 13) / 5) * (t > 13 ? 1 : 0) * (1 - smooth((t - 56) / 6)); if (dome <= 0.02f) return;
        final float R = 4.3f, H = 0.86f; float beat = (float) Math.exp(-Math.max(0, t - 15) * 0.16f); int sides = m.some(24, 14);
        for (int p = 0; p < 2; p++) { for (int i = 0; i <= 6; i++) { float g = i / 6f * PI / 2; m.ring(sin(g) * R * H * dome, Math.max(0.02f, cos(g) * R * dome), alpha(p == 0 ? AMBER : i == 0 ? WHITE : GOLD, (p == 0 ? 0.30f : 0.62f + 0.38f * beat) * Math.min(1, dome) * (1 - 0.10f * i))); } m.turned(SOFT, p == 1, 0, 0.03f, 0.2f, 0, 1, 0, sides, 0, 0, 0.5f, 0.5f, 0, p == 0 ? EVEN : RIM); }
        for (int i = 0; i < 8; i++) { float a = PI * i / 8 + 0.2f; for (int j = 0; j <= 14; j++) { float g = PI * j / 14, run = frac(t * 0.035f + i * 0.13f), near = clamp(1 - Math.abs(j / 14f - run) * 6); m.point(cos(a) * cos(g) * R * dome, 0.05f + sin(g) * R * H * dome, 0.2f + sin(a) * cos(g) * R * dome, 0.055f + 0.05f * near, alpha(blend(GOLD, WHITE, near), dome * (0.38f + 0.62f * near))); } m.ribbon(SOFT, true, 0, 0.5f); }
        for (int p = 0; p < 2; p++) { for (int i = 0; i <= 32; i++) { float a = TAU * i / 32; m.point(cos(a) * R * dome, 0.07f, 0.2f + sin(a) * R * dome, p == 0 ? 0.34f : 0.10f, alpha(p == 0 ? AMBER : WHITE, dome * (p == 0 ? 0.7f : 0.9f))); } m.blade(SOFT, p == 1, 0, 0.5f, 0, 1, 0); }
        for (int k = 0; k < 2; k++) { float f = (t - 15 - 20 * k) / 11; if (f <= 0 || f >= 1) continue; float r = R + 4.2f * ease(f), on = (1 - f) * (1 - f); m.wave(0, 0.15f, 0.2f, 0, 1, 0, r, 0.25f, alpha(GOLD, 0.9f * on)); m.wave(0, 0.10f, 0.2f, 0, 1, 0, r * 0.93f, 0.10f, alpha(WHITE, 0.7f * on)); for (int i = 0; i < 9; i++) { float a = i * TAU / 9 + k; dust(m, i, f, cos(a) * r, 0.1f, sin(a) * r, 0.55f + 0.5f * f, DUST, 0.8f * (1 - f)); } }
        for (int i = 0; i < 12; i++) {                                                                                  // the arrows: they come in from in front and above, and burst where they touch the light
            float at = 19 + 3.1f * i, f = (t - at) / 5, a = PI / 2 + 1.35f * (rnd(i, 71) - 0.5f) * 2, g = 0.35f + 0.65f * rnd(i, 72), hx1 = cos(a) * cos(g) * R, hy1 = sin(g) * R * H, hz1 = 0.2f + sin(a) * cos(g) * R; if (f <= 0 || f >= 2.6f || at > 53) continue;
            float dx = cos(a) * 7.5f, dy = 3.6f, dz = sin(a) * 7.5f;
            if (f < 1) { float q = 1 - f; m.streak(FLAME, false, hx1 + dx * q, hy1 + dy * q, hz1 + dz * q, dx * 0.24f, dy * 0.24f, dz * 0.24f, 0.26f, INK, alpha(VIOLET, 0)); m.streak(SPARK, true, hx1 + dx * q, hy1 + dy * q, hz1 + dz * q, dx * 0.16f, dy * 0.16f, dz * 0.16f, 0.11f, LILAC, alpha(VIOLET, 0)); }
            else { float q = (f - 1) / 1.6f, nx = cos(a) * cos(g), ny = sin(g), nz = sin(a) * cos(g); m.light(hx1, hy1, hz1, 0.75f, PALE, (1 - q) * (1 - q)); m.wave(hx1, hy1, hz1, nx, ny, nz, 0.25f + 1.3f * ease(q), 0.10f, alpha(WHITE, 0.9f * (1 - q))); for (int j = 0; j < 4; j++) { float b = j * 1.57f + i, u = cos(b), v = sin(b); m.streak(SPARK, true, hx1 + (nx + u * nz - v * nx * ny) * 1.3f * q, hy1 + (ny + v * cos(g)) * 1.3f * q - 0.8f * q * q, hz1 + (nz - u * nx - v * nz * ny) * 1.3f * q, nx * 0.2f, ny * 0.2f - 0.2f * q, nz * 0.2f, 0.10f * (1 - q), alpha(LILAC, 1 - q), alpha(VIOLET, 0)); } }
        }
        if (t > 15 && t < 24) { float f = (t - 15) / 9; for (int i = 0; i < 8; i++) { float a = PI * (i + 0.5f) / 8; m.sprite(SPARK, true, cos(a) * (1.2f + 3 * f), 1.0f + 1.6f * f * (1 - f) * 2, 2.6f + sin(a) * 2.2f * f, 0.35f * (1 - f), a, alpha(PALE, 1 - f)); } }
    }

    // ------------------------------------------------------------------ Shadow Breaker
    /** A pool of crawling shadow gathers at the spot; a stone beacon forces its way up through it while the shadow climbs after it; the basket catches fire, and its light tears the shadow off the ground in flying rags. */
    private static void beacon(MagicMesh m, float t) {
        if (t >= 70) return;
        final float z = 8; float up = rise((t - 5) / 15), down = smooth((t - 58) / 11), y = -10.6f * (1 - up) - 10.8f * down, lit = smooth((t - 25) / 3) * (1 - smooth((t - 56) / 6)), flash = t < 27 ? 0 : (float) Math.exp(-(t - 27) * 0.22f), fire = y + 7.95f, tear = clamp((t - 27) / 11), wide = 7.4f * ease(t / 14);
        // the pool: its middle is burnt open once the light is there
        float in = 8.4f * (0.4f * tear + 0.6f * ease(tear)); int n = m.some(32, 20);
        if (tear < 1) for (int k = 0; k < 2; k++) {
            for (int j = 0; j < 4; j++) for (int i = 0; i <= n; i++) {
                float a = TAU * i / n, f = j / 3f, arm = 1 + 0.10f * sin(a * 3 + 1.3f + t * 0.05f) + 0.07f * sin(a * 7 - t * 0.09f), r0 = Math.min(in * (1 + 0.13f * sin(a * 7 + 2)), wide * arm), r = mix(r0, wide * arm, f), h = (0.10f + 0.30f * (0.5f + 0.5f * sin(a * 6 + r * 1.5f - t * 0.25f))) * sin(PI * clamp(f * 0.9f + 0.05f)) * (1 + 1.4f * tear);
                if (k == 0) { float g = Math.abs(frac(r * 0.16f - t * 0.01f) * 2 - 1), v = Math.abs(frac(a * 1.2732f) * 2 - 1); m.node(cos(a) * r, 0.04f + h, z + sin(a) * r, (64.6f + 62.8f * v) / 256, (128.6f + 62.8f * g) / 256, 0xFFC8C8F0); }
                else m.node(cos(a) * r, 0.08f + h, z + sin(a) * r, a * 1.9f, r * 0.35f + t * 0.03f, alpha(j == 0 && tear > 0 ? GOLD : VIOLET, j == 0 ? (tear > 0 ? 1 : 0.2f) : j == 3 ? 0 : 0.55f));
            }
            m.net(k == 0 ? KIT : RIBBON, k == 1, n + 1);
        }
        for (int i = 0; i < 12; i++) {                                                                                  // arms of shadow creep in and climb the stones; the light burns them off from the top
            float a = i * TAU / 12 + 0.3f * sin(i * 2.7f), grow = clamp((t - 3 - rnd(i, 1) * 5) / 13) * (1 - smooth((t - 26.5f - rnd(i, 2) * 2) / 4)), high = (3.0f + 3.4f * rnd(i, 3)) * smooth((t - 9) / 11); if (grow <= 0.03f) continue;
            for (int j = 0; j <= 8; j++) { float f = j / 8f * grow, climb = clamp((f - 0.45f) / 0.55f), r = mix(6.8f * (0.75f + 0.25f * rnd(i, 4)), 2.02f - 0.13f * high * climb, smooth(f / 0.5f)), g = a + 0.55f * sin(f * 9 + i + t * 0.08f); m.point(cos(g) * r, 0.22f + high * climb + 0.2f * sin(f * 9 + t * 0.3f), z + sin(g) * r, (0.85f - 0.50f * f) * (0.8f + 0.2f * sin(j * 2.1f + i)) * smooth(j * 0.6f + 0.2f), alpha(i % 3 == 0 ? 0xFF2C2268 : INK, 0.98f)); } m.ribbon(FLAME, false, 1, -t * 0.05f - i * 0.3f);
        }
        turn(0.12f + 0.02f * sin(t * 4) * (t < 20 ? 1 : 0), 0, 0); put(m, BulwarkBModels.BEACON, 0, y, z, 1); put(m, BulwarkBModels.BASKET, 0, y + 7.25f, z, 1.12f, 1, 0.25f * lit, GOLD, 0);
        burst(m, 12, 5, (t - 5) / 18, 0, z, 1.9f, 1.9f, 1.4f, 0.85f, 0.9f); rubble(m, 9, 6, (t - 5) / 14, 0, z, 1.8f, 1.8f, 1.7f, 2.6f, 0.9f); burst(m, 10, 15, (t - 58) / 12, 0, z, 1.9f, 1.9f, 0.7f, 0.8f, 0.85f);
        if (t > 20 && t < 27) { float f = (t - 20) / 7; m.light(0, fire + 0.3f, z, 0.3f + 1.2f * f * f, AMBER, f); motes(m, 8, 7, t * 2, 0, fire, z, 0.7f, 1.4f, f); }
        if (lit > 0.02f) {                                                                                              // the fire
            for (int i = 0; i < 9; i++) { float a = i * 2.4f, r = i == 0 ? 0 : 0.62f, s = 0.8f + 0.2f * sin(t * 0.6f + i * 1.9f); tongue(m, cos(a) * r, fire + 0.05f, z + sin(a) * r, cos(a) * 0.25f, (i == 0 ? 4.0f : 2.0f + 1.1f * rnd(i, 7)) * s * (0.8f + 0.5f * flash), sin(a) * 0.25f, 0.5f * sin(t * 0.21f + i), 0.4f * cos(t * 0.17f + i), i == 0 ? 0.85f : 0.55f, t * 0.10f + i * 0.31f, lit); }
            m.halo(0, fire + 0.9f, z, 1.5f, 3.6f + 3.2f * flash, alpha(AMBER, 0.75f * lit)); m.light(0, fire + 0.5f, z, 1.7f + 1.4f * flash, GOLD, 0.7f * lit); motes(m, 16, 11, t * 1.4f, 0, fire + 0.8f, z, 1.1f, 4.2f, lit);
            int k = m.some(7, 5); for (int i = 0; i < k; i++) {                                                          // broad soft beams that sweep slowly over the ground
                float a = TAU * i / k + 0.035f * (t - 27), w = 0.36f, far = (3 + 7.5f * ease((t - 27) / 7)), on = lit * (0.18f + 0.34f * flash); if (t < 27) break;
                for (int j = 0; j <= 4; j++) { float f = j / 4f, r = 0.5f + far * f, yy = mix(fire + 0.3f, 0.12f, f); for (int s = -1; s <= 1; s++) m.node(cos(a + w * s * f) * r, yy, z + sin(a + w * s * f) * r, 0.5f + 0.5f * s, 0.5f, alpha(blend(GOLD, AMBER, f), on * (1 - 0.75f * f))); } m.net(SOFT, true, 3);
            }
            m.sign(SOFT, true, 0, 0.06f, z, 0, 1, 0, 9.5f * ease((t - 26) / 8), 0, alpha(AMBER, 0.55f * lit)); m.sign(SOFT, true, 0, 0.08f, z, 0, 1, 0, 6.0f * ease((t - 26) / 8), 0, alpha(GOLD, 0.5f * lit));
        }
        int rags = m.some(30, 18);
        for (int i = 0; i < rags; i++) {                                                                                // the rags: torn up where the light arrives, whirled outward, burning at last
            float r0 = 1.6f + 5.6f * rnd(i, 21), start = 27 + r0 * 0.55f, f = (t - start) / (17 + 6 * rnd(i, 22)); if (f <= 0 || f >= 1) continue;
            float a = i * 2.39996f, o = ease(f), r = r0 + (4.2f + 3.6f * rnd(i, 23)) * o, h = 0.5f + (2.4f + 3.8f * rnd(i, 24)) * sin(PI * 0.62f * o) + 0.3f * sin(t * 0.5f + i), sway = 0.7f * sin(f * 9 + i); turn(-a + PI / 2 + sway + f * 3 * (i % 2 == 0 ? 1 : -1), 0.5f + 0.6f * sin(f * 7 + i), 0.9f * sin(f * 5 + i * 2)); put(m, RAGS[i % 3], cos(a) * r, h, z + sin(a) * r, (0.75f + 0.75f * rnd(i, 25)) * smooth(f * 8), 1, 0.85f * smooth((f - 0.62f) * 3), GOLD, clamp((f - 0.62f) / 0.38f));
        }
    }
}
