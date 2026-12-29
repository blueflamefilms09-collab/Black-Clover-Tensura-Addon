package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * Nine attacks of the Sovereign of Hollow Stars: dead stars, night cloth and silver instruments really built ({@link HollowAModels}, from Blender: docs/owner/art/follower_rework/hollow_star/kit/hollowa_kit.py), set in violet light.
 * Her light brushes are the four fields of {@link MagicMesh#SIGN_HOLLOWA}: threads, a flare, a lens, a corona. The poses are in hollow_star/effects/hollow_*.py. Render thread only, nothing is allocated while drawing.
 */
final class HollowAMoves {
    private HollowAMoves() {}

    static final java.util.Set<String> MOVES = java.util.Set.of("hollow_dead_star_bolt", "hollow_constellation_snare", "hollow_void_step", "hollow_black_hole", "hollow_meteor_swarm", "hollow_singularity_lance", "hollow_star_tether", "hollow_eclipse", "hollow_nova_collapse");
    private static final int WHITE = 0xFFFBF4FF, PALE = 0xFFE2CCFF, LILAC = 0xFFBE90FF, VIOLET = 0xFF8A3CF4, DEEP = 0xFF4A1CA0, INK = 0xFF1C0C3C, NIGHT = 0xFF08040F, SILVER = 0xFFD8E0F0, DUST = 0xFF8C8098, SHADE = 0xFF3A3048, EARTH = 0xFF6E5A4C;
    private static final float TAU = 6.2832f, PI = 3.1416f;

    static boolean draw(String move, MagicMesh m, float t) {
        if (t <= 0) return MOVES.contains(move);                                                                        // every one grows from nothing
        switch (move) {
            case "hollow_dead_star_bolt" -> bolt(m, t);
            case "hollow_constellation_snare" -> snare(m, t);
            case "hollow_void_step" -> step(m, t);
            case "hollow_black_hole" -> hole(m, t);
            case "hollow_meteor_swarm" -> swarm(m, t);
            case "hollow_singularity_lance" -> lance(m, t);
            case "hollow_star_tether" -> tether(m, t);
            case "hollow_eclipse" -> eclipse(m, t);
            case "hollow_nova_collapse" -> nova(m, t);
            default -> { return false; }
        }
        return true;
    }

    // ------------------------------------------------------------------ small parts all of them use
    private static final int KIT = KIT_HOLLOWA, BRUSH = SIGN_HOLLOWA;
    private static final Props.Model[] CRUST = {HollowAModels.CRUST0, HollowAModels.CRUST1, HollowAModels.CRUST2, HollowAModels.CRUST3, HollowAModels.CRUST4, HollowAModels.CRUST5};
    /** The way a thing is turned: side, up and front, set by {@link #turn} or {@link #aim}. */
    private static float sx, sy, sz, ux, uy, uz, fx, fy, fz;
    /** Yaw to its left (+x), pitch = the nose goes up, roll round the way it looks. */
    private static void turn(float yaw, float pitch, float roll) {
        float c = cos(pitch), a = cos(yaw), b = sin(yaw); fx = b * c; fy = sin(pitch); fz = a * c;
        float x = a, z = -b, vx = fy * z, vy = fz * x - fx * z, vz = -fy * x, p = cos(roll), q = sin(roll);
        sx = x * p + vx * q; sy = vy * q; sz = z * p + vz * q; ux = vx * p - x * q; uy = vy * p; uz = vz * p - z * q;
    }
    /** Its y axis along the direction given, rolled round it. */
    private static void aim(float dx, float dy, float dz, float roll) {
        float l = Math.max(1e-5f, len(dx, dy, dz)); ux = dx / l; uy = dy / l; uz = dz / l;
        float ax = uz, ay = 0, az = -ux; if (Math.abs(uy) > 0.97f) { ax = 1; ay = -ux / uy; az = 0; }
        l = len(ax, ay, az); ax /= l; ay /= l; az /= l;
        float bx = uy * az - uz * ay, by = uz * ax - ux * az, bz = ux * ay - uy * ax, c = cos(roll), s = sin(roll); sx = ax * c + bx * s; sy = ay * c + by * s; sz = az * c + bz * s;
        fx = sy * uz - sz * uy; fy = sz * ux - sx * uz; fz = sx * uy - sy * ux;
    }
    private static float len(float x, float y, float z) { return (float) Math.sqrt(x * x + y * y + z * z); }
    private static void put(MagicMesh m, Props.Model d, float x, float y, float z, float scale, float hot, int light) { put(m, d, x, y, z, scale, hot, light, 0); }
    private static void put(MagicMesh m, Props.Model d, float x, float y, float z, float scale, float hot, int light, float gone) { Props.thing(m, KIT, d, x, y, z, ux, uy, uz, sx, sy, sz, scale, -99, 99, 1, hot, light, gone); }
    /** A thing drawn out along its own x axis (kept as thick as it was, or thinner): what a black hole does to stones. */
    private static void drawn(MagicMesh m, Props.Model d, float x, float y, float z, float dx, float dy, float dz, float roll, float scale, float pull) {
        aim(dx, dy, dz, roll); float w = scale / (float) Math.sqrt(pull), l = scale * pull, k = w / l;
        Props.thing(m, KIT, d, x, y, z, sx * k, sy * k, sz * k, ux, uy, uz, l, -99, 99, 1, 0, 0, 0);
    }

    private static final float[] V = new float[3], Q = new float[20], FACE = new float[10];
    private static final int[] C = new int[4];
    /** One corner of a free face. */
    private static void corner(int k, float x, float y, float z, float u, float v, int argb) { Q[k * 5] = x; Q[k * 5 + 1] = y; Q[k * 5 + 2] = z; Q[k * 5 + 3] = u; Q[k * 5 + 4] = v; C[k] = argb; }
    /** Her brushes: the corner of the field in the picture. */
    private static final int THREADS = 0, FLARE = 1, LENS = 2, CORONA = 3;
    /** One field of the brushes, always facing you, pushed {@code back} from the eye. */
    private static void brush(MagicMesh m, int field, boolean light, float x, float y, float z, float back, float half, float turn, int argb) {
        if (half < 0.01f || argb >>> 24 < 4) return;
        m.facing(x, y, z, FACE); half *= 1 + back / FACE[9]; x -= FACE[0] * back; y -= FACE[1] * back; z -= FACE[2] * back;
        disc(m, field, light, x, y, z, FACE[3], FACE[4], FACE[5], FACE[6], FACE[7], FACE[8], half, turn, argb);
    }
    /** One field of the brushes in the plane of two directions. */
    private static void disc(MagicMesh m, int field, boolean light, float x, float y, float z, float ax, float ay, float az, float bx, float by, float bz, float half, float turn, int argb) {
        float c = cos(turn) * half, s = sin(turn) * half, u = field % 2 * 0.5f, v = field / 2 * 0.5f;
        for (int k = 0; k < 4; k++) { float p = k == 0 || k == 3 ? -1 : 1, q = k < 2 ? -1 : 1, a = p * c - q * s, b = p * s + q * c; corner(k, x + ax * a + bx * b, y + ay * a + by * b, z + az * a + bz * b, u + 0.25f + p * 0.247f, v + 0.25f - q * 0.247f, argb); }
        m.face(BRUSH, light, Q, C);
    }
    /** A tongue of light from its root along d, bent by b, turned to the eye. */
    private static void flare(MagicMesh m, boolean light, float x, float y, float z, float dx, float dy, float dz, float bx, float by, float bz, float half, int low, int top, float on, int rows) {
        if (on <= 0.02f || half < 0.01f || len(dx, dy, dz) < 0.02f) return;
        rows = m.some(rows, 2);
        for (int i = 0; i <= rows; i++) {
            float f = i / (float) rows, px = x + dx * f + bx * f * f, py = y + dy * f + by * f * f, pz = z + dz * f + bz * f * f, tx = dx + 2 * bx * f, ty = dy + 2 * by * f, tz = dz + 2 * bz * f, ex = m.eye(0) - px, ey = m.eye(1) - py, ez = m.eye(2) - pz;
            float nx = ty * ez - tz * ey, ny = tz * ex - tx * ez, nz = tx * ey - ty * ex, k = half / Math.max(1e-4f, len(nx, ny, nz)), v = 0.496f - 0.492f * f; int c = alpha(blend(low, top, f), on);
            m.node(px - nx * k, py - ny * k, pz - nz * k, 0.504f, v, c); m.node(px + nx * k, py + ny * k, pz + nz * k, 0.996f, v, c);
        }
        m.net(BRUSH, light, 2);
    }
    /** Weightless dust: a slow puff with a dark foot, so it is seen against a pale sky too. {@code f} 0..1 is its life. */
    private static void dust(MagicMesh m, int k, float f, float x, float y, float z, float half, int argb, float on) {
        if (f <= 0 || f >= 1 || on <= 0.02f) return;
        float a = on * smooth(f * 7) * (1 - f * f), h = half * (0.45f + 0.75f * ease(f)), g = k * 1.9f + f * (k % 2 == 0 ? 0.6f : -0.6f); y = Math.max(y, h * 0.7f);
        m.sprite(k % 3 == 0 ? SMOKE : CLOUD, false, x, y - h * 0.12f, z, h * 1.15f, g, alpha(blend(argb, SHADE, 0.55f), 0.8f * a)); m.sprite(CLOUD, false, x, y + h * 0.10f, z, h * 0.92f, g + 1.4f, alpha(argb, 0.8f * a));
    }
    /** Small stars that fly off a point and sink; {@code e} 0..1. */
    private static void sparks(MagicMesh m, int n, int salt, float x, float y, float z, float far, float e) {
        if (e <= 0 || e >= 1) return;
        n = m.some(n, n / 2); float o = ease(e), left = 1 - e;
        for (int i = 0; i < n; i++) { float a = i * 2.4f + salt, h = rnd(i, salt) * 1.7f - 0.6f, r = far * (0.45f + 0.55f * rnd(i, salt + 1)) * o, q = (float) Math.sqrt(Math.max(0.1f, 1 - h * h * 0.6f)); m.sprite(SPARK, true, x + cos(a) * r * q, Math.max(0.08f, y + h * r - 0.9f * far * e * e), z + sin(a) * r * q, (0.10f + 0.16f * rnd(i, salt + 2)) * (0.4f + 0.6f * left), a, alpha(i % 3 == 0 ? WHITE : LILAC, left)); }
    }
    /** A cord of light with a dark sheath: seen on bright grass and at night. The points are set by {@link MagicMesh#point} twice, through {@link #cord}. */
    private static void cord(MagicMesh m, float x, float y, float z, float X, float Y, float Z, float sag, float wave, float half, float on) {
        if (on <= 0.02f) return;
        int n = Math.max(2, m.some(7, 4));
        for (int k = 0; k < 3; k++) {
            for (int i = 0; i <= n; i++) { float f = i / (float) n, b = 4 * f * (1 - f); m.point(mix(x, X, f) + wave * b, mix(y, Y, f) - sag * b + wave * b, mix(z, Z, f), half * (k == 0 ? 1.9f : k == 1 ? 1.25f : 0.55f), alpha(k == 0 ? INK : k == 1 ? VIOLET : PALE, on * (k == 0 ? 0.8f : k == 1 ? 0.72f : 0.85f))); }
            m.ribbon(k == 0 ? SOFT : RIBBON, k == 2, 1.4f, wave);
        }
    }
    /** A straight bar of soft light, even along its whole length, turned to the eye; it opens to its full width over the first part. */
    private static void bar(MagicMesh m, boolean light, float x, float y, float z, float X, float Y, float Z, float half, int argb) {
        float dx = X - x, dy = Y - y, dz = Z - z; int n = 8;
        for (int i = 0; i <= n; i++) { float f = i / (float) n; f = f * f; float px = x + dx * f, py = y + dy * f, pz = z + dz * f, ex = m.eye(0) - px, ey = m.eye(1) - py, ez = m.eye(2) - pz, nx = dy * ez - dz * ey, ny = dz * ex - dx * ez, nz = dx * ey - dy * ex, k = half * (0.3f + 0.7f * smooth(f * 7)) / Math.max(1e-4f, len(nx, ny, nz)); m.node(px - nx * k, py - ny * k, pz - nz * k, 0.5f, 0, argb); m.node(px + nx * k, py + ny * k, pz + nz * k, 0.5f, 1, argb); }
        m.net(SOFT, light, 2);
    }
    /** A value that slides through moments: rows of tick, 0 = softly or 1 = like a blow, value. */
    private static float key(float t, float[] k) {
        if (t <= k[0]) return k[2];
        for (int i = 3; i < k.length; i += 3) if (t < k[i]) { float f = (t - k[i - 3]) / (k[i] - k[i - 3]); return mix(k[i - 1], k[i + 2], k[i + 1] > 0 ? f * f : smooth(f)); }
        return k[k.length - 1];
    }

    // ------------------------------------------------------------------ Dead Star Bolt
    /** Which way each piece of the crust flies (the directions hollowa_kit.py split it by). */
    private static final float[] WAY = {0.88f, 0.44f, 0.18f, -0.80f, 0.53f, 0.27f, 0.09f, 0.92f, -0.37f, -0.67f, -0.48f, -0.57f, 0.68f, -0.26f, -0.68f, 0.09f, -0.92f, 0.37f};
    private static final float[] FOES = {-1.6f, 0, 8, 2.0f, 0, 9.5f};
    /** The dead star, turned as {@link #turn} left it; {@code open} moves the pieces of crust apart. */
    private static void star(MagicMesh m, float x, float y, float z, float r, float open, float heart, float gone) {
        if (r < 0.02f) return;
        for (int i = 0; i < 6; i++) { float a = WAY[i * 3] * open, b = WAY[i * 3 + 1] * open, c = WAY[i * 3 + 2] * open; put(m, CRUST[i], x + (sx * a + ux * b + fx * c) * r, y + (sy * a + uy * b + fy * c) * r, z + (sz * a + uz * b + fz * c) * r, r * 0.96f, 0, 0, gone); }
        put(m, HollowAModels.HEART, x, y, z, r * heart, 0, 0);
    }
    /** Where star {@code i} of {@code n} is at the way {@code f} to its foe. */
    private static void flight(int i, int n, float f, float tx, float ty, float tz) {
        float o = i - (n - 1) * 0.5f, x0 = 0.12f + 0.95f * o, y0 = 1.55f + 0.30f * (i % 2), z0 = 1.35f, side = (o >= 0 ? 1 : -1) * (2.2f + 0.5f * i), g = 1 - f;
        V[0] = g * g * x0 + 2 * g * f * (tx * 0.5f + side) + f * f * tx; V[1] = g * g * y0 + 2 * g * f * (2.7f + 0.4f * (i % 2)) + f * f * ty; V[2] = g * g * z0 + 2 * g * f * (tz * 0.45f) + f * f * tz;
    }
    /** Dead stars as big as a head are drawn out of the hollow in her chest, turn heavily before her hand and fly a curved way to each foe; there the crust breaks off in shells and the last light goes out. */
    private static void bolt(MagicMesh m, float t) {
        if (t >= 38) return;
        int n = m.places > 0 ? Math.min(4, m.places) : 2; boolean own = m.places <= 0;
        for (int i = 0; i < n; i++) {
            float tx = own ? FOES[i * 3] : m.place[i * 3], ty = (own ? 0 : m.place[i * 3 + 1]) + 1.15f, tz = own ? FOES[i * 3 + 2] : m.place[i * 3 + 2], late = i * 0.5f, go = clamp((t - 7.5f - late) / (6.5f - late)), f = go * (0.45f + 0.55f * go), r = 0.46f * (n > 2 ? 0.85f : 1);
            if (t < 14) {
                flight(i, n, f, tx, ty, tz); float x = V[0], y = V[1], z = V[2], out = ease((t - 0.8f - late) / 5.5f), size = r * (0.10f + 0.90f * out) * smooth(t * 1.5f);
                if (go <= 0) { x = mix(0, x, out); y = mix(1.02f, y, out); z = mix(0.22f, z, out); }
                turn(0.35f + (1 - out) * 2.2f - 0.9f * go * 3 + i, 0.25f + go * 4.5f, 0.2f * sin(t * 0.3f + i)); star(m, x, y, z, size, 0.03f + 0.05f * out + 0.03f * sin(t * 0.9f), 1, 0);
                m.halo(x, y, z, size, size * 2.6f, alpha(VIOLET, 0.75f * out));
                if (go <= 0) for (int k = 0; k < 4; k++) {                                              // threads of dark pull after it out of the hollow, and tear
                    float a = k * 1.57f + 0.6f + i, on = (1 - smooth((t - 4.5f) / 3)) * smooth(t);
                    for (int j = 0; j <= 5; j++) { float q = j / 5f, b = sin(PI * q) * (0.20f + 0.10f * out); m.point(mix(0, x, q) + cos(a + t * 0.12f) * b, mix(1.02f, y, q) + sin(a + t * 0.12f) * b, mix(0.24f, z, q), (0.13f + 0.13f * q) * (1 - 0.6f * sin(PI * q) * out), alpha(k % 2 == 0 ? NIGHT : VIOLET, on)); }
                    m.ribbon(k % 2 == 0 ? SMOKE : RIBBON, k % 2 != 0, 1, -t * 0.12f);
                } else for (int k = 0; k < 3; k++) {                                                    // a slow heavy tail: dark smoke, violet in it, a thin bright thread
                    for (int j = 0; j <= 10; j++) { float q = j / 10f, back = Math.max(0, f - (0.42f + 0.10f * k) * (1 - q)); flight(i, n, back, tx, ty, tz); float s = (1 - q) * 0.10f * sin(q * 8 + t * 0.5f + k * 2); m.point(V[0] + s, V[1] + s * 0.6f, V[2], size * (k == 0 ? 1.25f : k == 1 ? 1.0f : 0.40f) * (0.12f + 0.88f * q), alpha(k == 0 ? INK : k == 1 ? VIOLET : LILAC, (k == 0 ? 0.9f : k == 1 ? 0.66f : 0.6f) * smooth(q * 1.3f))); }
                    m.ribbon(k == 0 ? SOFT : k == 1 ? FLAME : RIBBON, k == 2, 1.6f, -t * 0.10f);
                }
            } else {
                float e = clamp((t - 14) / 14), o = ease(e * 1.15f), dim = 1 - smooth((t - 15.5f) / 7);
                turn(0.35f - 2.7f + i, 0.25f + 4.5f, 0);
                float ax = sx, ay = sy, az = sz, bx = ux, by = uy, bz = uz, cx = fx, cy = fy, cz = fz;
                for (int k = 0; k < 6; k++) {                                                            // the shells go their own ways, turn over and lie down
                    float a = WAY[k * 3], b = WAY[k * 3 + 1], c = WAY[k * 3 + 2], dx = ax * a + bx * b + cx * c, dy = ay * a + by * b + cy * c, dz = az * a + bz * b + cz * c, far = 0.10f + 1.55f * o, y = ty + dy * far * 0.8f + 1.1f * e - 3.4f * e * e;
                    turn(0.35f - 2.7f + i + e * (k % 2 == 0 ? 2.2f : -1.8f), 4.75f + e * (k % 3 - 1) * 2.4f, e * (k % 2 == 0 ? 1.5f : -1.2f)); put(m, CRUST[k], tx + dx * far, Math.max(ty - 1.05f, y), tz + dz * far, r * 1.05f, 0, 0, smooth((t - 25 - k * 0.6f) / 9));
                }
                turn(t * 0.1f, 0, 0); put(m, HollowAModels.HEART, tx, ty, tz, r * (0.9f - 0.45f * smooth((t - 14) / 8)) * (1 - smooth((t - 21) / 3)), 0, 0);
                m.halo(tx, ty, tz, 0.3f, 1.7f, alpha(VIOLET, 0.8f * dim)); m.sprite(SPARK, true, tx, ty, tz, 1.5f * dim * smooth((t - 13.6f) * 2), 0.4f, alpha(PALE, 0.8f * dim)); sparks(m, 12, 5 + i, tx, ty, tz, 1.7f, (t - 14) / 12);
                for (int k = 0, d = m.some(5, 3); k < d; k++) {
                    float a = k * 1.257f + i + t * 0.05f, on = span(t, 15 + k * 0.4f, 20, 27, 36), low = ty - 1.0f, rr = 0.85f;
                    for (int j = 0; j <= 7; j++) { float q = j / 7f, w = a + q * 1.9f, h = 0.14f + 0.55f * (1 - q) * (1 - q) * on; m.point(tx + cos(w) * rr * (1.05f - 0.35f * q), low + h, tz + sin(w) * rr * (1.05f - 0.35f * q), 0.32f * sin(PI * clamp(q * 0.9f + 0.05f)), alpha(k % 2 == 0 ? INK : DEEP, 0.9f * on)); }
                    m.ribbon(SMOKE, false, 1.0f, -t * 0.02f);
                }      // what is left of the dark hangs round its legs: it is slowed
            }
        }
    }

    // ------------------------------------------------------------------ Constellation Snare
    /** Seven uneven places, once round: a constellation in the shape of a heart with one star low in its notch. */
    private static final float[] NAILS = {-4.4f, 0.9f, -2.3f, 3.7f, 0.3f, 2.3f, 3.4f, 3.4f, 4.3f, -1.2f, 0.9f, -3.6f, -2.9f, -3.0f};
    private static final float[] TALL = {1.15f, 1.65f, 1.0f, 1.45f, 1.05f, 1.75f, 1.2f};
    /** The example foes, seen from the middle of the spot. */
    private static final float[] HELD = {0, 0, 0, 1.8f, 0, -1.4f};
    /** One link of silver, long along the way given; every second one lies across. */
    private static void link(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, int k, float scale, float hot, float gone) { aim(dx, dy, dz, (k % 2) * PI * 0.5f + 0.35f); put(m, HollowAModels2.CHAIN, x, y, z, scale, hot, PALE, gone); }
    /** Silver nails with eight-pointed heads fall and drive into the ground; a silver chain runs from head to head once round, the figure of a constellation, sags, and is pulled taut; at the same moment a loop of the same chain drops round every foe and closes on its ankles. */
    private static void snare(MagicMesh m, float t) {
        if (t >= 56) return;
        m.hold(-1); float farX = m.eye(2), farY = m.eye(1); m.hold(8); farX -= m.eye(2); farY -= m.eye(1);                 // how far the picture is moved to the real spot
        float all = 1 - smooth((t - 46) / 9), tight = smooth((t - 15.5f) / 2.5f), snap = span(t, 16.5f, 18, 18.5f, 25), night = smooth((t - 5) / 9) * all, hum = snap * 0.05f * sin(t * 3.1f);
        m.sign(SOFT, false, 0, 0.04f, 8, 0, 1, 0, 6.6f, 0.3f, alpha(INK, 0.80f * night));
        for (int i = 0; i < 7; i++) {
            float x = NAILS[i * 2], z = 8 + NAILS[i * 2 + 1], land = 7 + i * 0.7f, f = clamp((t - land + 6.5f) / 6.5f), y = 13 * (1 - f * f), size = TALL[i], hit = t - land, lean = 0.12f * (rnd(i, 5) - 0.5f);
            if (f <= 0) { float g = smooth((t - 1 - i * 0.3f) / 3); m.sprite(SPARK, true, x, 13, z, 1.0f * g, i, alpha(PALE, g)); continue; }                  // first only stars that wake over the field
            float wob = hit > 0 ? 0.10f * (float) Math.exp(-hit * 0.45f) * sin(hit * 2.6f) : 0, sink = hit > 0 ? -0.18f : 0, up = smooth((t - 47 - i * 0.5f) / 6);
            aim(lean + wob - 0.05f * NAILS[i * 2] / 4 * tight, 1, lean * 0.6f - wob * 0.4f - 0.05f * NAILS[i * 2 + 1] / 4 * tight, 0.5f * rnd(i, 7) - 0.25f + PI * (i % 2)); Props.thing(m, KIT, HollowAModels.NAIL, x, y + sink, z, ux, uy, uz, sx, sy, sz, size, hit > 0 ? 0.14f : -9, 9, 1, 0.35f * snap + 0.7f * up, PALE, up);
            float hy = y + sink + 2.18f * size, gleam = f * all * (0.8f + 0.2f * sin(t * 0.5f + i * 2) + 0.6f * snap);
            if (hit < 0) { m.point(x, y + 7 * f, z, 0.03f, alpha(VIOLET, 0)); m.point(x, y + 2.5f, z, 0.30f, alpha(VIOLET, 0.9f)); m.point(x, y + 0.2f, z, 0.10f, alpha(PALE, 0.9f)); m.ribbon(RIBBON, true, 1, -t * 0.1f); }
            else {
                sparks(m, 2, i * 3, x, 0.3f, z, 1.2f, hit / 9); if (i % 3 == 0) dust(m, i, hit / 13, x, 0.25f, z, 0.8f, DUST, 0.7f);
                m.sign(CRACK, true, x, 0.07f, z, 0, 1, 0, 0.9f * ease(hit / 4), i, alpha(VIOLET, 0.8f * all));
            }
            m.halo(x, hy, z, 0.3f, 1.05f * size, alpha(VIOLET, 0.7f * gleam)); m.sprite(SPARK, true, x, hy, z, 0.80f * size * gleam, 0, alpha(LILAC, 0.75f));
        }
        // the chain: it leaves the first nail, passes under every head and closes the figure again
        final float S = 1.22f, STEP = 0.86f; int count = 0;
        for (int i = 0; i < 7; i++) {
            int j = (i + 1) % 7; float x = NAILS[i * 2], z = 8 + NAILS[i * 2 + 1], X = NAILS[j * 2], Z = 8 + NAILS[j * 2 + 1], y = 1.62f * TALL[i], Y = 1.62f * TALL[j], run = clamp((t - 8.6f - i * 0.95f) / 1.7f), off = smooth((t - 44.5f - i * 0.8f) / 4);
            if (run <= 0 || off >= 1) { count += 3; continue; }
            float dx = X - x, dy = Y - y, dz = Z - z, sag = (0.95f - 0.80f * tight) * run + hum, drop = 2.2f * off * off; int n = Math.round(len(dx, dy, dz) / STEP);
            for (int k = 0; k < n; k++, count++) { float f = (k + 0.5f) / n; if (f > run) continue; link(m, x + dx * f, Math.max(0.12f, y + dy * f - 4 * sag * f * (1 - f) - drop), z + dz * f, dx, dy - 4 * sag * (1 - 2 * f), dz, count, S, 0.30f * snap + 0.8f * off, off); }
            if (run < 1) m.sprite(SPARK, true, x + dx * run, y + dy * run - 4 * sag * run * (1 - run), z + dz * run, 0.9f, t, WHITE);
        }
        // a loop for every foe: it falls from over the head, closes and holds
        int foes = m.places < 0 ? 2 : Math.min(4, m.places);
        for (int i = 0; i < foes; i++) {
            float x = m.places < 0 ? HELD[i * 3] : m.place[i * 3], y = m.places < 0 ? 0 : m.place[i * 3 + 1] - farY, z = m.places < 0 ? 8 + HELD[i * 3 + 2] : m.place[i * 3 + 2] - farX, in = smooth((t - 11.5f) / 2), fall = clamp((t - 12.5f) / 5), close = smooth((t - 15.2f) / 2.8f), off = smooth((t - 46 - i) / 6);
            if (in <= 0 || off >= 1) continue;
            float r = mix(1.15f, 0.46f, close) * in, h = y + mix(2.5f, 0.24f, fall * fall) + 0.10f * snap * sin(t * 2.4f + i);
            for (int k = 0, n = foes > 3 ? 4 : foes > 2 ? 5 : 8; k < n; k++) { float a = TAU * k / n + 0.5f * (1 - close) * (t - 18) * 0.3f + i, w = 0.10f * sin(2 * a + i); link(m, x + cos(a) * r, h + w, z + sin(a) * r, -sin(a), 0.15f * cos(2 * a + i), cos(a), k, (foes > 3 ? 0.80f : foes > 2 ? 0.68f : 0.50f) + 0.42f * (1 - close), 0.45f * snap + 0.8f * off, off); }
            m.sprite(SPARK, true, x, h, z, 1.5f * snap, 0.4f, alpha(PALE, 0.8f * snap)); m.sign(SOFT, false, x, y + 0.06f, z, 0, 1, 0, 1.15f, 0, alpha(INK, 0.75f * close * all));
        }
        for (int k = 0, n = m.some(5, 4); k < n; k++) { float a = k * 2.4f, r = 4.6f * (float) Math.sqrt((k + 0.5f) / n), b = 0.5f + 0.5f * sin(t * 0.35f + k * 2); m.sprite(SPARK, true, cos(a) * r, 0.5f + 2.4f * rnd(k, 8), 8 + sin(a) * r, 0.22f * (0.5f + 0.5f * b), k, alpha(k % 3 == 0 ? WHITE : LILAC, night * (0.35f + 0.65f * b))); }
        m.hold(-1);
    }
    // ------------------------------------------------------------------ Void Step
    /** How far she is on her way: everything is drawn in her own moving frame. */
    private static float went(float t) { float f = 1 - clamp((t - 7.5f) / 8); return 11.5f * (1 - f * f); }
    /** One tear of night, {@code open} 0..1, its foot at 0, {@code z}. {@code out} = the cloth blows forward out of it, else it is drawn in. */
    private static void tear(MagicMesh m, float t, float z, float open, float out, float glow, int salt) {
        if (open <= 0.02f) return;
        float wide = open * 1.05f, high = 0.35f + 0.65f * smooth(open * 1.6f), H = 3.1f * high, foot = 0.06f + 1.45f * (1 - high), tilt = 0.10f * sin(t * 0.2f + salt) * open;
        m.halo(0, foot + H * 0.5f, z, 0.9f, 2.9f * open, alpha(VIOLET, 0.75f * glow));
        final int n = 10; float ez = m.eye(2) - z, side = ez < 0 ? -1 : 1;
        for (int i = 0; i <= n; i++) {                                                                  // the night inside: it sinks away from you, so it is deep from both sides
            float f = i / (float) n, w = (0.56f * (float) Math.pow(Math.max(0, sin(PI * f)), 0.72) + 0.03f) * wide * 1.12f, y = foot + H * f;
            for (int k = 0; k <= 4; k++) { float q = k / 2f - 1, deep = -0.75f * (1 - q * q) * open * side * sin(PI * f); m.node(q * w, y, z + deep, 0.77f + 0.09f * q + 0.012f * sin(t * 0.1f), 0.24f - 0.23f * f, 0xFFFFFFFF); }
        }
        m.net(KIT, false, 5);
        for (int k = 0; k < 2; k++) {                                                                  // the milky way far down in it
            for (int i = 0; i <= 5; i++) { float f = 0.06f + 0.88f * i / 5f, w = 0.50f * (float) Math.pow(sin(PI * f), 0.8) * wide; for (int j = 0; j <= 2; j++) { float q = j - 1; m.node(q * w, foot + H * f, z - 0.35f * open * side * (1 - q * q), 0.5f + q * 0.22f + 0.02f * t * (k * 2 - 1) * 0.3f, f * 0.9f + k * 0.4f, alpha(k == 0 ? VIOLET : LILAC, (k == 0 ? 0.75f : 0.5f) * open * (j == 1 ? 1 : 0.35f))); } }
            m.net(MILKY, true, 3);
        }
        for (int k = 0, s = m.some(9, 5); k < s; k++) { float f = 0.12f + 0.76f * rnd(k, 3 + salt), w = 0.42f * sin(PI * f) * wide, q = rnd(k, 5) * 2 - 1, b = 0.6f + 0.4f * sin(t * 0.5f + k * 2); m.sprite(SPARK, true, q * w, foot + H * f, z - 0.2f * side * open, (0.10f + 0.16f * rnd(k, 6)) * b * open, 0, WHITE); }
        for (int e = -1; e <= 1; e += 2) {                                                              // the two lips, rolled back
            float c = cos(tilt), s = sin(tilt); Props.thing(m, KIT, HollowAModels.LIP, 0, foot, z, 0, high, 0, e * (0.25f + 0.75f * open) * c, 0, e * (0.25f + 0.75f * open) * s, 1, -99, 99, 1, 0, 0, 0);
            for (int i = 0; i <= 9; i++) { float f = i / 9f, w = (0.56f * (float) Math.pow(Math.max(0, sin(PI * f)), 0.72) + 0.02f) * wide; m.point(e * w, foot + H * f, z + 0.03f * side, 0.10f * open * (0.35f + sin(PI * f)), alpha(LILAC, 0.85f * glow)); }
            m.ribbon(RIBBON, true, 1.5f, -t * 0.08f);
            for (int i = 0; i <= 6; i++) {                                                              // the cloth of the night itself: one sheet on each side that streams in the draught, torn at its end
                float q = i / 6f;
                for (int k = 0; k <= 8; k++) {
                    float f = 0.07f + 0.86f * k / 8f, h = sin(PI * f), l = (0.55f + 0.45f * rnd(k, 8 + salt) + 0.25f * h) * open, sway = q * (0.20f * sin(t * 0.5f - q * 5 + f * 5 + e) + 0.10f * sin(t * 0.8f - q * 9 + f * 11));
                    m.node(e * (0.80f * (float) Math.pow(h, 0.72) * wide + (0.25f * q + 0.75f * q * q) * open) + sway, foot + H * f + (0.10f - 0.35f * q) * q * open, z + out * l * q - 0.05f * side, 0.755f + 0.235f * f, 0.01f + 0.22f * q, blend(0xFFFFFFFF, 0xFF9A78D8, q * q));
                }
            }
            m.net(KIT, false, 9);
            for (int i = 0; i <= 8; i++) { float f = 0.07f + 0.86f * i / 8f, h = sin(PI * f), l = (0.55f + 0.45f * rnd(i, 8 + salt) + 0.25f * h) * open, sway = 0.20f * sin(t * 0.5f - 5 + f * 5 + e) + 0.10f * sin(t * 0.8f - 9 + f * 11); m.point(e * (0.80f * (float) Math.pow(h, 0.72) * wide + 1.00f * open) + sway, foot + H * f - 0.25f * open, z + out * l - 0.05f * side, 0.03f * open, alpha(VIOLET, 0.9f * open)); }
            m.ribbon(RIBBON, false, 1, 0);
        }
    }
    /** She parts the air like a curtain of night cloth, steps into the tear, and a second one lets her out ahead and slams shut behind her. */
    private static void step(MagicMesh m, float t) {
        if (t >= 32) return;
        float run = went(t), a = ease((t - 0.3f) / 5.5f) * (1 - smooth((t - 12) / 5)), b = ease((t - 6) / 5) * (1 - (float) Math.pow(clamp((t - 19.5f) / 2.5f), 2)), z2 = 11.0f - run, shut = clamp((t - 21.6f) / 9);
        tear(m, t, 1.15f - run, a, 1.0f - 1.8f * smooth((t - 6) / 3), a, 0);
        tear(m, t + 30, z2, b, 1.25f, b, 3);
        float way = clamp((t - 7.5f) / 8), wake = way * (1 - smooth((t - 15) / 6));
        if (wake > 0) for (int k = 0; k < 5; k++) {                                                      // what is seen of her between the two: folds of night that fly after her
            float back = Math.min(run, 5.5f), o = (k - 2) * 0.24f;
            for (int j = 0; j <= 9; j++) { float q = j / 9f; m.point(o * (0.5f + q) + 0.22f * sin(q * 6 + t * 0.7f + k), 1.15f + 0.42f * sin(k * 2.1f) + 0.20f * cos(q * 5 + t * 0.6f + k * 1.7f), 0.1f - back * q, 0.36f * (1 - q) * (0.35f + 0.65f * sin(PI * clamp(q + 0.25f))), alpha(k % 2 == 0 ? INK : VIOLET, wake * (0.9f - 0.6f * q))); }
            m.ribbon(k % 2 == 0 ? SMOKE : RIBBON, false, 1.6f, -t * 0.12f);
        }
        if (shut > 0 && shut < 1) {                                                                       // it slams: one bright seam, scraps of night
            float g = 1 - shut; m.point(0, 0.1f, z2, 0.02f, alpha(VIOLET, g)); m.point(0, 1.6f, z2, 0.34f * g, alpha(PALE, g)); m.point(0, 3.1f, z2, 0.02f, alpha(VIOLET, g)); m.ribbon(RIBBON, true, 1, 0); m.halo(0, 1.6f, z2, 0.3f, 2.4f * g, alpha(VIOLET, 0.8f * g));
            sparks(m, 14, 4, 0, 1.5f, z2, 2.4f, shut);
            for (int k = 0; k < 8; k++) {
                float s = k % 2 == 0 ? 1 : -1, o = ease(shut), x = s * (0.3f + 2.0f * o * (0.5f + 0.5f * rnd(k, 2))), y = 0.5f + 2.2f * rnd(k, 3) + 0.4f * o - 1.9f * shut * shut, r = (0.34f + 0.16f * rnd(k, 5)) * smooth(g * 3), w = t * 0.35f * s + k, zz = z2 + (rnd(k, 6) - 0.5f) * 2.6f * o;
                for (int i = 0; i <= 2; i++) { float q = i - 1, cx = cos(w) * r, cy = sin(w) * r, w0 = i == 0 ? 0.04f : i == 1 ? 0.42f : 0.10f;                    // torn to points, not cut square
                    m.node(x + cx * q - cy * w0, Math.max(0.05f, y + cy * q + cx * w0), zz + 0.18f * q * q, 0.76f + 0.06f * i, 0.02f, 0xFFFFFFFF); m.node(x + cx * q + cy * w0, Math.max(0.05f, y + cy * q - cx * w0), zz + 0.18f * q * q, 0.76f + 0.06f * i, 0.10f, 0xFFC0A0F0); }
                m.net(KIT, false, 2);
            }
        }
        float low = span(t, 11, 14, 19, 31);                                                             // the dark that runs out along the ground and holds the foes at the exit
        for (int k = 0, n = m.some(7, 4); k < n && low > 0; k++) { float a0 = TAU * k / n + 0.3f, r = 2.5f * ease((t - 11) / 8); for (int j = 0; j <= 5; j++) { float q = j / 5f, w = a0 + 0.9f * q; m.point(cos(w) * r * q, 0.16f + 0.16f * sin(q * 6 + t * 0.3f + k) * q, z2 + sin(w) * r * q, 0.42f * sin(PI * clamp(q * 0.85f + 0.12f)), alpha(k % 2 == 0 ? INK : DEEP, 0.9f * low * (1 - 0.6f * q))); } m.ribbon(SMOKE, false, 1.2f, -t * 0.04f); }
    }

    // ------------------------------------------------------------------ Black Hole
    private static final Props.Model[] CLODS = {HollowAModels.CLOD0, HollowAModels.CLOD1, HollowAModels.CLOD2};
    /** The disc as you see it bent round the ball by its gravity: an arch of light in the plane that faces you, from angle {@code from} to {@code to} (0 = your right). */
    private static void arch(MagicMesh m, float t, float x, float y, float z, float r0, float r1, float from, float to, int n, float on, float bright) {
        m.facing(x, y, z, FACE); n = m.some(n, 8);
        for (int k = 0; k < 3; k++) for (int i = 0; i < n; i++) {
            float f0 = i / (float) n, f1 = (i + 1f) / n, u = frac(i * 4f / n - t * 0.035f) * 0.36f + 0.005f, w = 2f / n;
            for (int j = 0; j < 4; j++) {
                float f = j == 0 || j == 3 ? f0 : f1, g = mix(from, to, f), thin = (float) Math.sqrt(Math.max(0, sin(PI * f))), R = j < 2 ? r0 : mix(r0, r1, k < 2 ? thin : 0.62f * thin), c = cos(g) * R, s = sin(g) * R, side = 0.72f + 0.28f * cos(g);
                if (k == 0) R = j < 2 ? r0 : mix(r0, r1 * 1.06f, thin); corner(j, x + FACE[3] * c + FACE[6] * s, y + FACE[4] * c + FACE[7] * s, z + FACE[5] * c + FACE[8] * s, k == 0 ? 0.5f : u + (f == f0 ? 0 : w * 0.36f), k == 0 ? j < 2 ? 0.5f : 0.8f : j < 2 ? 0.03f : 0.47f, alpha(j < 2 ? k == 0 ? DEEP : k == 1 ? LILAC : PALE : k == 0 ? INK : VIOLET, on * side * (k == 0 ? thin : k == 1 ? 1 : bright)));
            }
            m.face(k == 0 ? SOFT : BRUSH, k == 2, Q, C);
        }
    }
    /** A hole as black as nothing, a leaning disc of light round it that bends up over it and under it. Ground, grass and stones are torn loose, drawn long and spiral in; at the end it swallows itself. */
    private static void hole(MagicMesh m, float t) {
        if (t >= 64) return;
        final float X = 0, Z = 8, R = 1.35f; float Y = 3.3f, grow = ease((t - 1) / 17), end = smooth((t - 51) / 8), r = R * (0.06f + 0.94f * grow) * (1 - end) + 0.10f * end * (1 - smooth((t - 59) / 2)), spin = smooth((t - 8) / 10) * (1 - end), pull = smooth((t - 6) / 12) * (1 - smooth((t - 50) / 7));
        m.hold(Z);
        m.sign(SOFT, false, X, 0.04f, Z, 0, 1, 0, 9.0f * pull, 0, alpha(INK, 0.9f * pull)); m.sign(SOFT, false, X, 0.05f, Z, 0, 1, 0, 5.5f * pull, 0.5f, alpha(NIGHT, 0.85f * pull));
        if (t < 61) {
            m.orb(MOON, false, X, Y, Z, r, 0, 0xFF000000, EVEN, 24);
            float lx = 0.26f, lz = -0.55f, l = len(lx, 1, lz), size = r * (0.25f + 0.75f * smooth((t - 6) / 11)) * (1 - 0.45f * end);
            m.halo(X, Y, Z, r * 1.2f, r * 3.6f, alpha(VIOLET, 0.75f * grow * (1 - end)));
            // from far below or above the disc is seen as it is; from the side its far half is lifted over the ball
            m.facing(X, Y, Z, FACE); float flat = 1 - 0.75f * Math.abs(FACE[0] * lx / l + FACE[1] / l + FACE[2] * lz / l), on = smooth((t - 7) / 8) * (1 - end);
            if (size > 0.05f) for (int i = 0; i < 3; i++) { aim(lx, 1, lz, -t * (0.16f - 0.045f * i)); put(m, i == 0 ? HollowAModels.BAND0 : i == 1 ? HollowAModels.BAND1 : HollowAModels.BAND2, X, Y, Z, size, 0, 0); }
            arch(m, t, X, Y, Z, r * 1.04f, r * (1.42f + 0.62f * flat), -0.25f, PI + 0.25f, 22, on, 0.9f); arch(m, t + 9, X, Y, Z, r * 1.04f, r * (1.26f + 0.26f * flat), PI - 0.12f, TAU + 0.12f, 16, on, 0.6f);
            for (int k = 0; k < 2; k++) {                                                                // light that skims the edge
                m.facing(X, Y, Z, FACE); for (int i = 0; i <= 24; i++) { float g = TAU * i / 24, c = cos(g) * r * 1.045f, s = sin(g) * r * 1.045f; m.point(X + FACE[3] * c + FACE[6] * s, Y + FACE[4] * c + FACE[7] * s, Z + FACE[5] * c + FACE[8] * s, (k == 0 ? 0.10f : 0.035f) * grow, alpha(k == 0 ? VIOLET : WHITE, (k == 0 ? 0.8f : 0.9f) * grow)); }
                m.ribbon(RIBBON, k == 1, 5, t * 0.05f);
            }
        }
        for (int k = 0, n = m.some(6, 4); k < n && pull > 0.02f; k++) {                                   // dust is drawn off the ground in long bent streams
            float a = TAU * k / n + t * 0.055f;
            for (int j = 0; j <= 10; j++) { float q = j / 10f, w = a + 2.5f * q * q, d = 8.6f * (1 - q) + 1.7f * r * q, h = 0.18f + (Y - 0.2f) * (float) Math.pow(q, 2.4); m.point(X + cos(w) * d, h, Z + sin(w) * d, (0.08f + 0.30f * sin(PI * q)) * pull, alpha(blend(k % 2 == 0 ? EARTH : SHADE, VIOLET, q * q), pull * 0.7f * smooth(q * 4) * (1 - 0.4f * q))); }
            m.ribbon(SMOKE, false, 2, -t * 0.09f);
        }
        for (int k = 0, n = m.some(17, 9); k < n; k++) {                                                  // what was ground, grass and stone
            float life = 19 + 6 * rnd(k, 3), born = 5 + 27 * frac(k * 0.618f), round = (float) Math.floor((t - born) / life), f = (t - born) / life - round; if (t < born || round > 1 || born + (round + 1) * life > 58) continue;
            float a = k * 2.4f + round * 1.3f, q = f * f, w = a + 3.4f * f * f, d = (4.2f + 4.4f * rnd(k, 4)) * (1 - (float) Math.pow(f, 2.6)) + 0.9f * r * f, h = 0.12f + (Y - 0.1f) * (float) Math.pow(clamp((f - 0.12f) / 0.88f), 1.8), x = X + cos(w) * d, z = Z + sin(w) * d, s = (0.62f + 0.55f * rnd(k, 5)) * smooth(f * 9) * (1 - smooth((f - 0.86f) / 0.14f)), stretch = 1 + 2.3f * smooth((f - 0.45f) / 0.5f);
            float tx = -sin(w) * 3.4f * 2 * f * d - cos(w) * 6 * f, tz = cos(w) * 3.4f * 2 * f * d - sin(w) * 6 * f, ty = 5 * f;
            if (f < 0.4f) { turn(a + f * 3, 0.5f * f, f * 1.4f); put(m, CLODS[k % 3], x, h, z, s, 0, 0); } else drawn(m, CLODS[k % 3], x, h, z, tx, ty, tz, a + f * 4, s, stretch);
            if (f > 0.3f) { float g = (f - 0.3f) / 0.7f; m.streak(RIBBON, false, x - tx * 0.13f * g, h - ty * 0.13f * g, z - tz * 0.13f * g, tx * 0.13f * g, ty * 0.13f * g, tz * 0.13f * g, 0.22f * s, alpha(DEEP, 0), alpha(VIOLET, 0.75f * g)); }
        }
        float pop = clamp((t - 58.6f) / 5); if (pop > 0 && pop < 1) { float g = 1 - pop; m.sprite(SPARK, true, X, Y, Z, 3.2f * g * smooth(pop * 6), 0, alpha(PALE, g)); m.halo(X, Y, Z, 0, 2.6f * g, alpha(VIOLET, 0.8f * g)); sparks(m, 12, 3, X, Y, Z, 2.4f, pop); }
        m.hold(-1);
    }

    // ------------------------------------------------------------------ Meteor Swarm
    private static final Props.Model[] WORLDS = {HollowAModels.WORLD0, HollowAModels.WORLD1, HollowAModels.WORLD2, HollowAModels.WORLD3, HollowAModels.WORLD4, HollowAModels.WORLD5, HollowAModels.WORLD6, HollowAModels.WORLD7, HollowAModels.WORLD8};
    /** Where each comes down round the middle, and how big it is. */
    private static final float[] FALLS = {0.4f, 0.6f, 1.55f, -4.6f, -2.2f, 1.15f, 3.9f, -3.4f, 1.10f, -2.7f, 4.6f, 1.05f, 5.6f, 2.6f, 1.45f, -6.6f, 2.2f, 1.25f, 0.6f, -5.6f, 1.15f, 2.4f, 6.1f, 1.10f, -1.6f, -2.4f, 0.95f};
    /** Nine small dead worlds gather high up, no two alike, and fall straight down one after the other: no fire, no sound. Each punches a round pit, and the dust rises as if it weighed nothing. */
    private static void swarm(MagicMesh m, float t) {
        if (t >= 66) return;
        m.hold(8);
        for (int i = 0; i < 9; i++) {
            float x = FALLS[i * 3], z = 8 + FALLS[i * 3 + 1], r = FALLS[i * 3 + 2], land = 22 + 3 * i, hit = t - land, high = 10.5f + 3.2f * rnd(i, 3), in = ease((t - 1 - i * 0.8f) / 9), f = clamp((t - land + 7) / 7), rest = -0.12f * r, y = mix(high + 5 * (1 - in), rest, f * f), off = smooth((t - 54 - i * 0.6f) / 6.5f);
            if (in <= 0 || off >= 1) continue;
            float near = hit < 0 ? smooth((t - land + 12) / 12) : 1 - smooth(hit / 12); m.sign(SOFT, false, x, 0.05f, z, 0, 1, 0, r * 2.1f, 0, alpha(NIGHT, 0.95f * near));                  // its shadow says where
            float w = Math.min(t, land); turn(0.05f * w + i * 1.3f, 0.35f * (rnd(i, 5) - 0.5f) + 0.03f * w * (i % 2 == 0 ? 1 : -1), 0.3f * (rnd(i, 6) - 0.5f)); if (i == 2) turn(0.05f * w, 0.35f, 0.25f);
            put(m, WORLDS[i], x, y + 0.10f * sin(t * 0.15f + i) * (1 - f), z, r * in, 0, 0, off);
            m.halo(x, y, z, r, r * 1.9f * in, alpha(VIOLET, 0.42f * (1 - 0.7f * smooth(hit / 10)) * (1 - off)));
            if (hit < 0 && f > 0) for (int k = 0; k < 2; k++) {                                          // the air is pressed aside: a dark wake, not a flame
                for (int j = 0; j <= 4; j++) { float q = j / 4f; m.point(x, y + r * 0.3f + (high - y) * 0.9f * q, z, r * (k == 0 ? 1.05f : 0.5f) * (1 - q), alpha(k == 0 ? INK : VIOLET, f * (k == 0 ? 0.75f : 0.55f) * (1 - q))); }
                m.ribbon(k == 0 ? SOFT : STREAK, false, 1, t * 0.05f);
            }
            if (hit < 0) continue;
            float up = clamp(hit / 1.6f), jolt = 1 + 0.18f * (float) Math.exp(-hit * 0.6f); aim(0, 1, 0, i * 1.1f);
            Props.thing(m, KIT, HollowAModels.PIT, x, 0.02f, z, 0, (0.3f + 0.9f * up) * jolt, 0, sx, sy, sz, r * 1.12f * (0.7f + 0.3f * up), -99, 99, 1, 0, 0, off);
            for (int k = 0, n = m.some(3, 2); k < n; k++) { float a = k * 2.09f + i * 0.8f + 0.4f, q = clamp((hit - 0.2f * k) / (22 + 6 * rnd(k, i))), d = r * (1.15f + 1.0f * ease(q * 1.4f)); dust(m, k + i, q, x + cos(a) * d, 0.3f + 1.2f * q * (0.5f + rnd(k, i + 9)), z + sin(a) * d, r * 1.55f, k % 2 == 0 ? 0xFFA89CB4 : 0xFF8E7F9C, 0.6f); }
            for (int k = 0, n = m.some(3, 2); k < n; k++) {                                              // clods hop up and hang far too long
                float q = hit / 24, a = k * 2.09f + i * 2, d = r * (1.2f + 1.2f * ease(q * 1.6f)); if (q >= 1) break;
                turn(a + q * 2, q * 3 + k, 0); put(m, CLODS[(k + i) % 3], x + cos(a) * d, Math.max(0.1f, (2.2f + 1.4f * rnd(k, i + 4)) * 4 * q * (1 - q) * 0.75f), z + sin(a) * d, 0.42f + 0.25f * rnd(k, i), 0, 0, smooth((q - 0.8f) / 0.2f));
            }
        }
        m.hold(-1);
    }

    // ------------------------------------------------------------------ Singularity Lance
    /** The three lenses: how far ahead, how big. */
    private static final float[] GLASS = {1.50f, 0.88f, 2.50f, 0.60f, 3.40f, 0.38f};
    /** Three lenses in silver rings unfold before her hand, each smaller than the last, and click into line; through them goes a core as thin as a hair in a broad violet sheath, and the air bends round it. */
    private static void lance(MagicMesh m, float t) {
        if (t >= 42) return;
        final float Y = 1.42f, END = 24, fall = 1.36f / (END - 1.1f), l = len(0, fall, 1); float shut = smooth((t - 31) / 8), charge = smooth((t - 9) / 6) * (1 - smooth((t - 16) / 2)), shot = clamp((t - 15.4f) / 0.8f) * (1 - smooth((t - 25) / 7)), kick = -0.28f * span(t, 15.6f, 17, 17.5f, 25);
        for (int i = 0; i < 3; i++) {
            float in = ease((t - 0.5f - i * 1.9f) / 5) * (1 - clamp(shut * 1.5f - (2 - i) * 0.25f)), lock = ease((t - 5 - i * 1.7f) / 4), z = mix(0.75f, GLASS[i * 2], ease((t - 1.5f - i * 1.7f) / 5.5f) * (1 - shut)) + kick * (1 - 0.2f * i), y = Y - (z - 1.1f) * fall, r = GLASS[i * 2 + 1] * in, blink = (float) Math.exp(-Math.max(0, t - 9 - i * 1.7f) * 0.7f) * (t > 9 + i * 1.7f ? 1 : 0);
            if (in <= 0.02f) continue;
            turn((1 - lock) * (i % 2 == 0 ? 2.6f : -2.6f), -fall, t * 0.03f * (i % 2 == 0 ? 1 : -1) + (1 - lock) * 2); put(m, HollowAModels.LENS, 0, y, z, r, 0.35f * blink + 0.25f * shot, PALE);
            disc(m, LENS, false, 0, y, z, sx, sy, sz, ux, uy, uz, r * 0.92f, 0, alpha(DEEP, 0.55f * in)); disc(m, LENS, true, 0, y, z + 0.02f, sx, sy, sz, ux, uy, uz, r * 0.92f, t * 0.05f, alpha(blend(VIOLET, PALE, shot), (0.55f + 0.4f * Math.max(charge, shot)) * in));
            if (i < 2 && lock > 0.4f) {                                                                   // two silver rods to the next ring
                float zn = mix(0.75f, GLASS[i * 2 + 2], ease((t - 3.2f - i * 1.7f) / 5.5f) * (1 - shut)) + kick * (0.8f - 0.2f * i), d = zn - z, w = 0.62f * (GLASS[i * 2 + 1] + GLASS[i * 2 + 3]) * in; if (d < 0.05f) continue;
                turn(0, -fall, 0.4f + i * 1.2f); float k = d / w, s = w / k; Props.thing(m, KIT, HollowAModels.STRUT, 0, y, z, ux * k, uy * k, uz * k, sx * k, sy * k, sz * k, s, -99, 99, 1, 0, 0, 0);
            }
        }
        if (charge > 0.02f) {                                                                              // the light narrows from lens to lens, down to a point
            for (int k = 0; k < 2; k++) { for (int i = 0; i <= 3; i++) { float z = i == 3 ? 4.05f : GLASS[i * 2], w = i == 3 ? 0.02f : GLASS[i * 2 + 1] * 0.8f; m.point(0, Y - (z - 1.1f) * fall, z, w * (k == 0 ? 1 : 0.45f), alpha(k == 0 ? VIOLET : LILAC, 0.6f * charge)); } m.ribbon(SOFT, k == 1, 1, 0); }
            m.sprite(SPARK, true, 0, Y - 2.95f * fall, 4.05f, 0.75f * charge, t * 0.1f, WHITE); m.halo(0, Y - 2.95f * fall, 4.05f, 0.1f, 0.8f * charge, alpha(VIOLET, 0.9f));
            for (int k = 0, n = m.some(10, 5); k < n; k++) { float q = frac(k * 0.37f + t * 0.11f), a = k * 2.4f, d = 1.5f * (1 - q); m.streak(STREAK, true, cos(a) * d, Y + sin(a) * d, 0.9f - 0.6f * d, -cos(a) * 0.35f, -sin(a) * 0.35f, 0.12f, 0.05f, alpha(VIOLET, 0), alpha(PALE, charge * q)); }
        }
        if (shot > 0.02f) {
            float out = clamp((t - 15.4f) / 0.7f), far = mix(3, END, out), z0 = 3.45f + kick, flick = 1 + 0.10f * sin(t * 2.9f), thin = 0.35f + 0.65f * shot;
            float ya = Y - (z0 - 1.1f) * fall, yb = Y - (far - 1.1f) * fall; bar(m, false, 0, ya, z0, 0, yb, far, 1.25f * thin * flick, alpha(DEEP, shot)); bar(m, false, 0, ya, z0, 0, yb, far, 0.85f * thin * flick, alpha(DEEP, shot));             // a dark rim, a broad violet sheath, the hair of white in it
            for (int j = 0; j <= 12; j++) { float q = j / 12f, z = mix(z0, far, q); m.point(0, Y - (z - 1.1f) * fall, z, 0.62f * thin * flick * (0.25f + 0.75f * smooth(q * 7)), alpha(VIOLET, shot)); } m.ribbon(FLAME, false, 6, -t * 0.35f);
            bar(m, true, 0, ya, z0, 0, yb, far, 0.50f * thin * flick, alpha(VIOLET, shot)); bar(m, true, 0, ya, z0, 0, yb, far, 0.17f * thin, alpha(WHITE, shot)); bar(m, true, 0, ya, z0, 0, yb, far, 0.10f * thin, alpha(WHITE, shot));
            m.ring(0, 0.42f * thin, alpha(VIOLET, 0.75f * shot)); m.ring((far - z0) * 0.5f, 0.50f * thin, alpha(VIOLET, 0.8f * shot)); m.ring(far - z0, 0.42f * thin, alpha(VIOLET, 0.75f * shot)); m.turned(FLAME, true, 0, Y - (z0 - 1.1f) * fall, z0, 0, -fall / l, 1 / l, 10, 2, 4, -t * 0.3f, t * 0.12f, 0, RIM);                 // round, so it is there for her own eyes too
            for (int k = 0, n = m.some(7, 4); k < n; k++) {                                                // the air bends round it: arcs that swell away and close again
                float c = 4.5f + 2.8f * k, a = k * 2.4f + t * 0.05f, b = 1.0f + 0.25f * sin(t * 0.7f + k), on = shot * clamp((far - c) / 2); if (on <= 0.02f) continue;
                for (int p = 0; p < 2; p++) { for (int j = 0; j <= 6; j++) { float q = j / 6f, s = sin(PI * q) * b * (0.75f + 0.25f * shot), z = c + 3.4f * (q - 0.5f); m.point(cos(a) * s, Math.max(0.1f, Y - (z - 1.1f) * fall + sin(a) * s), z, (p == 0 ? 0.34f : 0.20f) * sin(PI * clamp(q * 0.9f + 0.05f)), alpha(p == 0 ? INK : VIOLET, on * 0.7f)); } m.ribbon(SMOKE, p == 1, 1, -t * 0.05f); }
            }
            m.sprite(SPARK, true, 0, Y - (z0 - 1.1f) * fall, z0 + 0.1f, 1.3f * shot * flick, 0.3f, alpha(PALE, shot));
        }
        float hole = ease((t - 16) / 4) * (1 - smooth((t - 33) / 8));
        if (hole > 0.02f) {                                                                                // where it ends a round hole glows in the ground
            m.sign(SOFT, false, 0, 0.05f, END, 0, 1, 0, 2.5f * hole, 0, alpha(NIGHT, 0.95f)); aim(0, 1, 0, 0.7f); Props.thing(m, KIT, HollowAModels.PIT, 0, 0.02f, END, 0, 0.75f * hole, 0, sx, sy, sz, 1.0f * hole, -99, 99, 1, 0, 0, 0);
            m.sign(MOON, false, 0, 0.09f, END, 0, 1, 0, 0.98f * hole, 0, NIGHT); m.sign(SOFT, true, 0, 0.13f, END, 0, 1, 0, 1.05f * hole, 0, alpha(VIOLET, hole)); m.sprite(CLOUD, false, 0, 0.9f, END, 0.9f * hole, t * 0.03f, alpha(DEEP, 0.35f * hole)); m.sign(SOFT, true, 0, 0.14f, END, 0, 1, 0, 0.45f * hole, 0, alpha(PALE, hole)); m.halo(0, 0.4f, END, 0, 1.8f * hole, alpha(VIOLET, 0.75f * hole));
            sparks(m, 12, 2, 0, 0.3f, END, 2.2f, (t - 16) / 12);
            for (int k = 0; k < 4; k++) { float q = clamp((t - 17 - k * 2) / 18); dust(m, k, q, 0.5f * cos(k * 1.7f), 0.4f + 2.2f * q, END + 0.5f * sin(k * 1.7f), 0.7f, 0xFF6E5C90, 0.7f); }
        }
    }

    // ------------------------------------------------------------------ Star Tether
    /** How her throwing arm is lifted (the same moments as in hollow_star_tether.py). */
    private static final float[] ARM = {0, 0, 14, 4, 0, -52, 8, 1, 112, 16, 0, 92, 20, 0, 86, 30, 0, -34, 36, 0, -10, 46, 0, 14};
    /** A silver anchor with a star in it, on a chain of silver links. She swings it back, throws; it bites behind the foe, the chain goes taut link by link, and she hauls it in to her side. */
    private static void tether(MagicMesh m, float t) {
        if (t >= 46) return;
        float ex = m.eye(2), ey = m.eye(1); m.hold(8); float D = Math.max(3, 8 + ex - m.eye(2)), rise = ey - m.eye(1); m.hold(0);                      // the chain must reach from her hand to the real foe: drawn true to scale, not stretched
        float arm = key(t, ARM) * 0.01745f, hx = 0.46f, hy = 1.36f - 0.72f * cos(arm), hz = 0.72f * sin(arm), grow = ease(t / 4), gone = smooth((t - 35) / 9), fly = clamp((t - 7) / 7), taut = clamp((t - 15.5f) / 3), haul = smooth((t - 19) / 11), bite = span(t, 14, 16, 16.5f, 22);
        float f = 1 - (1 - fly) * (1 - fly * 0.6f), size = mix(0.42f, 0.95f, smooth((t - 6) / 5)) * grow;
        // the ring of the anchor: hanging and swinging, thrown over the foe, pulled back into it, hauled home
        float home = 1.35f, far = D - 0.55f * size + 1.1f * span(t, 9, 13.5f, 14, 16), az = mix(far, home, haul), ax = mix(0.1f, 0.55f, haul), ay = 1.05f + rise * (1 - haul) + 0.25f * (1 - taut), swing = arm - 0.5f * sin(t * 0.8f) * (1 - fly), dx, dy, dz;
        if (t < 7) { dx = 0.05f; dy = -cos(swing * 0.6f); dz = 0.9f * sin(swing * 0.6f); ax = hx; ay = hy - 0.16f; az = hz; }
        else { float px = hx, py = 1.36f + 0.05f, pz = 0.72f, up = 1.7f * 4 * f * (1 - f); ax = mix(px, ax, f); ay = mix(py, ay, f) + up; az = mix(pz, az, f); dx = 0; dy = mix(0.9f, -0.35f, smooth(f * 1.1f)) * (1 - taut); dz = 1; }
        aim(dx, dy, dz, t < 7 ? 1.57f : 1.57f + 0.5f * (1 - fly)); if (ay + uy * 1.9f * size < 0.12f) ay = 0.12f - uy * 1.9f * size;
        Props.thing(m, KIT, HollowAModels.ANCHOR, ax, ay, az, ux, uy, uz, sx, sy, sz, size, -99, 99, 1, 0.18f * bite, PALE, gone);
        float cx = ax + ux * 1.98f * size, cy = ay + uy * 1.98f * size, cz = az + uz * 1.98f * size, on = grow * (1 - gone);
        m.halo(cx, cy, cz, 0.3f, (0.75f + 0.35f * bite) * (0.5f + size), alpha(VIOLET, 0.9f * on)); m.sprite(SPARK, true, cx, cy, cz, (0.45f + 0.35f * bite) * (0.4f + size), t * 0.05f, alpha(PALE, on));
        if (t >= 6) {
            float lx = ax - hx, ly = ay - hy, lz = az - hz, l = len(lx, ly, lz); int n = Math.max(1, Math.min(m.some(28, 16), Math.round(l / 0.46f))); float sag = Math.min(1.1f, 0.10f * l) * (1 - ease(taut)) * fly + 0.10f * haul, pitch = l / n, front = taut * 1.25f;
            for (int i = 0; i < n; i++) {
                float a = (i + 0.02f) / n, b = (i + 0.98f) / n, c = (a + b) / 2, loose = clamp((c - front + 0.25f) * 4) * (taut < 1 ? 1 : 0), wave = 0.32f * loose * fly * (1 - taut * 0.4f), x0 = hx + lx * a + wave * sin(a * 11 - t * 0.9f) * 4 * a * (1 - a), y0 = hy + ly * a - sag * 4 * a * (1 - a), x1 = hx + lx * b + wave * sin(b * 11 - t * 0.9f) * 4 * b * (1 - b), y1 = hy + ly * b - sag * 4 * b * (1 - b), z0 = hz + lz * a, z1 = hz + lz * b, snap = taut > 0 && taut < 1 ? clamp(1 - Math.abs(c - front) * 6) : 0;
                aim(x1 - x0, y1 - y0, z1 - z0, (i & 1) * 1.5708f + 0.2f); put(m, HollowAModels.LINK, (x0 + x1) / 2, Math.max(0.1f, (y0 + y1) / 2), (z0 + z1) / 2, pitch * 1.42f, 0.9f * snap, PALE, clamp(gone * 1.6f - 0.6f * c));
                if (snap > 0.3f) m.sprite(SPARK, true, (x0 + x1) / 2, (y0 + y1) / 2, (z0 + z1) / 2, 0.8f * snap, i, alpha(LILAC, snap));
            }
            for (int k = 0; k < 2; k++) { for (int j = 0; j <= 6; j++) { float q = j / 6f; m.point(hx + lx * q, hy + ly * q - sag * 4 * q * (1 - q), hz + lz * q, k == 0 ? 0.34f : 0.07f, alpha(k == 0 ? DEEP : LILAC, on * (0.45f + 0.5f * taut))); } m.ribbon(k == 0 ? SOFT : RIBBON, k == 1, 2, -t * 0.1f); }
        }
        if (fly > 0 && fly < 1) for (int k = 0; k < 2; k++) m.streak(k == 0 ? SMOKE : FLAME, k == 1, cx - ux * 2.6f, cy - uy * 2.6f, cz - uz * 2.6f, ux * 2.6f, uy * 2.6f, uz * 2.6f, k == 0 ? 0.55f : 0.32f, alpha(DEEP, 0), alpha(VIOLET, 0.8f * sin(PI * fly)));
        if (t > 15) { sparks(m, 14, 6, mix(0.1f, cx, haul), 1.0f + rise * (1 - haul), D, 1.8f, (t - 15) / 10); }
        if (haul > 0 && haul < 1) for (int k = 0; k < 5; k++) { float q = frac(k * 0.2f + t * 0.09f); dust(m, k, q, ax + (k % 2 == 0 ? 0.6f : -0.6f) * (0.5f + q), 0.3f + 0.5f * q, az + 1.4f + 2.0f * q, 0.6f, 0xFF9A8E86, 0.7f * sin(PI * haul)); }                 // heels drag over the ground
        m.hold(-1);
    }

    // ------------------------------------------------------------------ Eclipse
    /** The way of the planet over the field: tick, how, sideways. */
    private static final float[] WAY_X = {0, 0, -36, 22, 0, -1.2f, 50, 0, 1.8f, 74, 1, 40};
    /** A dark dead planet as wide as the field slides in without a sound, high above. Its round shadow crawls over the ground until all is dusk and stars show in it; then it moves on. */
    private static void eclipse(MagicMesh m, float t) {
        if (t >= 74) return;
        m.hold(8); float x = key(t, WAY_X), in = smooth(t / 5) * (1 - smooth((t - 69) / 5)), full = smooth((t - 12) / 11) * (1 - smooth((t - 51) / 11)), y = 14.5f + 5 * (1 - smooth(t / 20)) + 4 * smooth((t - 54) / 18), R = 8.2f * in, z = 8.5f;
        turn(0.5f + t * 0.006f, 0.12f, 0.10f + t * 0.004f); put(m, HollowAModels.PLANET, x, y, z, R, 0, 0);
        // the hidden sun: a lit edge and its rays, behind the ball for whoever looks
        brush(m, CORONA, false, x, y, z, R * 0.9f, R * 2.22f, t * 0.004f, alpha(DEEP, 0.62f * in)); brush(m, CORONA, true, x, y, z, R * 0.8f, R * 2.12f, -t * 0.006f, alpha(VIOLET, (0.30f + 0.22f * full) * in));
        m.facing(x, y, z, FACE);
        for (int k = 0; k < 2; k++) {                                                                       // the thin bright limb, strongest on the side it came from
            for (int i = 0; i <= 32; i++) { float a = TAU * i / 32, c = cos(a) * R * 1.045f, s = sin(a) * R * 1.045f, b = 0.35f + 0.65f * smooth(0.5f - 0.5f * cos(a - 2.6f - t * 0.01f)); m.point(x + FACE[3] * c + FACE[6] * s, y + FACE[4] * c + FACE[7] * s, z + FACE[5] * c + FACE[8] * s, (k == 0 ? 0.55f : 0.15f) * b * in, alpha(k == 0 ? VIOLET : WHITE, b * in)); }
            m.ribbon(k == 0 ? SOFT : RIBBON, k == 1, 3, 0);
        }
        // its shadow: a soft disc that crawls in with it, and the dusk that stands in it
        float sx0 = x * 1.05f, dark = smooth(t / 8) * (1 - smooth((t - 60) / 11));
        for (int k = 0; k < 3; k++) m.sign(SOFT, false, sx0, 0.04f + 0.012f * k, z - 0.5f, 0, 1, 0, 17.5f - 2.5f * k, k, alpha(NIGHT, (0.95f - 0.1f * k) * dark));
        for (int k = 0; k < 4; k++) { float a = k * 1.57f + 0.5f; m.sprite(SOFT, false, sx0 + cos(a) * 4, 2.6f, z - 0.5f + sin(a) * 4, 8.5f, 0, alpha(0xFF120830, 0.55f * full)); }
        m.sprite(SOFT, false, sx0, 7.0f, z, 10.5f, 0, alpha(0xFF120830, 0.62f * full));
        for (int k = 0, n = m.some(46, 22); k < n; k++) {                                                  // stars come out where it is dark, and drift with the shadow
            float a = k * 2.4f, r = 11.5f * (float) Math.sqrt((k + 0.5f) / n), px = sx0 * 0.6f + cos(a) * r, h = 0.4f + 7.5f * rnd(k, 3) * rnd(k, 4) + 0.012f * t, b = 0.65f + 0.35f * sin(t * 0.35f + k * 2.3f), on = full * b * clamp((t - 13 - 7 * rnd(k, 6)) / 4), big = k % 6 == 0 ? 0.62f : 0.20f + 0.16f * rnd(k, 5);
            m.sprite(SPARK, true, px, h, 8 + sin(a) * r, big * on, 0, alpha(k % 3 == 0 ? WHITE : k % 3 == 1 ? PALE : LILAC, on));
        }
        m.hold(-1);
    }

    // ------------------------------------------------------------------ Nova Collapse
    private static final float[] SIDES = new float[36];                                                  // the twelve ways the plates of the ball look
    static { for (int i = 0; i < 12; i++) { float a = i % 4 < 2 ? 0.5257f : -0.5257f, b = i % 2 == 0 ? 0.8507f : -0.8507f; int k = i / 4; SIDES[i * 3 + k] = 0; SIDES[i * 3 + (k + 1) % 3] = a; SIDES[i * 3 + (k + 2) % 3] = b; } }
    /** A white and violet star stands over her with real flares and breathes in: the plates of its crust are sucked down to a point, for one tick there is nothing, then they burst out over the ground with a low violet front. */
    private static void nova(MagicMesh m, float t) {
        if (t >= 56) return;
        if (t < 24.6f) {
            float up = ease(t / 8), sink = clamp((t - 14) / 10.6f), in = sink * sink * sink, breathe = 1 + 0.07f * sin(t * 0.8f) * (1 - sink), y = mix(1.5f, 3.75f, up), r = 1.0f * up * breathe * (1 - in) * (1 + 0.18f * sin(PI * clamp((t - 12) / 7))), hot = smooth((t - 15) / 9), out = mix(1.55f + 0.10f * sin(t * 0.5f), 1.03f, smooth((t - 14) / 7)); y = mix(y, 1.45f, sink * sink); float z = mix(0.1f, 0.55f, sink * sink);
            turn(t * 0.07f, 0.2f, t * 0.03f); put(m, HollowAModels.SUN, 0, y, z, r, 0.45f * hot, WHITE); m.halo(0, y, z, r, r * 2.9f + 0.4f * up, alpha(VIOLET, 0.95f * up)); m.halo(0, y, z, r * 1.1f, r * 1.7f, alpha(PALE, 0.55f * up));
            for (int i = 0, n = m.some(9, 6); i < n; i++) {                                               // flares that rise, bend and fall back
                float a = i * 2.4f + t * 0.02f, h = 1 - 1.45f * (i + 0.5f) / n, q = (float) Math.sqrt(1 - h * h), nx = cos(a) * q, ny = h, nz = sin(a) * q, life = 0.55f + 0.45f * sin(t * 0.32f + i * 2.1f), l = r * (0.7f + 1.5f * life) * (1 - 0.7f * hot);
                flare(m, false, nx * r * 0.85f, y + ny * r * 0.85f, z + nz * r * 0.85f, nx * l, ny * l, nz * l, -nz * l * 0.5f, 0.1f * l, nx * l * 0.5f, 0.62f * r, VIOLET, DEEP, 0.95f * up, 4); flare(m, true, nx * r * 0.85f, y + ny * r * 0.85f, z + nz * r * 0.85f, nx * l * 0.85f, ny * l * 0.85f, nz * l * 0.85f, -nz * l * 0.42f, 0.1f * l, nx * l * 0.42f, 0.40f * r, WHITE, LILAC, 0.8f * up, 4);
            }
            for (int i = 0; i < 12; i++) {                                                                  // the crust: first it stands off like a burst shell, then it is drawn in, faster and faster
                float dx = SIDES[i * 3], dy = SIDES[i * 3 + 1], dz = SIDES[i * 3 + 2], c = cos(t * 0.05f), s = sin(t * 0.05f), x = dx * c + dz * s, w = dz * c - dx * s, show = ease((t - 3 - i * 0.35f) / 5), d = r * out * (0.55f + 0.45f * show) - 0.92f * r * 0.95f;
                float yaw = (float) Math.atan2(x, w), pitch = (float) Math.asin(clamp(dy * 0.5f + 0.5f) * 2 - 1); turn(yaw, pitch, hot * 2.2f + i); put(m, HollowAModels.PLATE, x * d, y + dy * d, z + w * d, r * 0.95f * show, 0.5f * hot * hot, PALE);
            }
            if (sink > 0) for (int i = 0, n = m.some(14, 7); i < n; i++) { float q = frac(i * 0.31f + t * 0.10f), a = i * 2.4f, h = 0.8f - 1.6f * rnd(i, 3), d = 4.2f * (1 - q * q) + r; m.streak(RIBBON, i % 2 == 0, cos(a) * d, Math.max(0.2f, y + h * d), z + sin(a) * d, -cos(a) * 2.0f, -h * 2.0f, -sin(a) * 2.0f, 0.15f, alpha(DEEP, 0), alpha(i % 2 == 0 ? PALE : VIOLET, smooth(sink * 3) * q)); }          // even the light is pulled in
            float point = smooth((t - 20.5f) / 3); m.sprite(SPARK, true, 0, y, z, 1.7f * point * (1 - smooth((t - 23.6f) / 1)), t * 0.2f, WHITE);
            return;
        }
        if (t < 25.6f) return;                                                                               // one tick of nothing
        float e = t - 25.6f, run = ease(e / 13), rr = 0.6f + 7.4f * run, on = clamp(e * 3) * (1 - smooth((e - 8) / 9)), flash = clamp(e * 2) * (1 - smooth(e / 5));
        m.sign(SOFT, false, 0, 0.04f, 0, 0, 1, 0, rr * 1.35f, 0, alpha(INK, 0.9f * (1 - smooth((e - 10) / 18)))); m.sprite(SPARK, true, 0, 1.3f, 0.3f, 3.6f * flash, 0.3f, alpha(PALE, flash)); m.halo(0, 1.0f, 0, 0, 4.0f * flash, alpha(VIOLET, 0.8f * flash));
        if (on > 0.02f) for (int k = 0; k < 3; k++) {                                                      // the front: low, leaning outward, dark at its foot
            int n = m.detail() < 0.6f ? 20 : 32;
            for (int i = 0; i <= n; i++) { float a = TAU * i / n, b = 1 + 0.05f * sin(a * 5 + k) + 0.03f * sin(a * 9 - t * 0.4f), h = (k == 0 ? 1.45f : k == 1 ? 1.05f : 0.55f) * (0.75f + 0.25f * sin(a * 7 + t * 0.5f + k)) * (1 - 0.45f * run), c = cos(a), s = sin(a); for (int j = 0; j < 3; j++) { float q = j / 2f, d = rr * b - 0.5f + 0.9f * q * q + 0.12f * k; m.node(c * d, 0.05f + h * q, s * d, i * 12f / n + k * 0.3f, 0.98f - 0.95f * q, alpha(k == 0 ? DEEP : k == 1 ? VIOLET : LILAC, on * (j == 2 ? 0.15f : k == 2 ? 0.55f : 1))); } }
            m.net(FLAME, k == 2, 3);
        }
        for (int i = 0; i < 12; i++) {                                                                       // the shells skid out over the ground, each its own way
            float a = i * TAU / 12 + 0.35f * (rnd(i, 4) - 0.5f), far = (6.2f + 1.9f * rnd(i, 2)) * ease(e / (12 + 4 * rnd(i, 3))) + 0.5f, spin = 5.5f * ease(e / 16) + i, hop = (float) Math.abs(sin(clamp(e / 14) * PI * 2)) * 1.1f * (1 - clamp(e / 14)), size = (0.85f + 0.55f * rnd(i, 5)) * clamp(e * 2), off = smooth((t - 44 - 0.4f * i) / 7);
            turn(a + spin * 0.4f, 1.15f + spin * (i % 2 == 0 ? 1 : -1) * (1 - ease(e / 16)) * 2, spin * 0.3f); float x = sin(a) * far, z = cos(a) * far, y = 0.10f + hop; put(m, HollowAModels.PLATE, x - fx * size * 0.9f, y - fy * size * 0.9f + 0.25f * size, z - fz * size * 0.9f, size, 0.55f * (1 - smooth(e / 8)), PALE, off);
            float tail = (1 - smooth((e - 4) / 9)); if (tail > 0) m.streak(FLAME, false, sin(a) * far * 0.35f, 0.35f + hop * 0.5f, cos(a) * far * 0.35f, sin(a) * far * 0.6f, hop * 0.5f, cos(a) * far * 0.6f, 0.5f * size, alpha(DEEP, 0), alpha(VIOLET, 0.8f * tail));
            if (i % 2 == 0) dust(m, i, clamp((e - 2 - 0.3f * i) / 22), sin(a + 0.25f) * far * 0.85f, 0.4f + 0.05f * e, cos(a + 0.25f) * far * 0.85f, 0.95f, 0xFF7C6A9C, 0.75f);
        }
        sparks(m, 22, 11, 0, 0.8f, 0, 7, e / 16);
    }

}
