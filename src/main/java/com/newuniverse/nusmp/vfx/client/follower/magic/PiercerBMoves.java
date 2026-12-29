package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * The second eleven newer attacks of the Heavenpiercer: a mountain top with a nest, a harp of a bow, two living eagle heads, a framed piece of sky that tears, a banner, a needle on a red thread, the window of heaven, a hole in the blue, two great wings, the golden eagle with the sun,
 * the eagle of the dawn. Every one has its own things, modelled in Blender ({@link PiercerBModels}) and painted on one sheet; light, wind, cloud and fire flow round them. Only Hail of Panes opens with a sigil.
 * The poses are in docs/owner/art/follower_rework/heavenpiercer/effects; the moments here follow them. Nothing is allocated while drawing. Render thread only.
 */
final class PiercerBMoves {
    private PiercerBMoves() {}

    static final java.util.Set<String> MOVES = java.util.Set.of("heavenpiercer_highest_perch", "heavenpiercer_plucked_note", "heavenpiercer_two_headed_shot", "heavenpiercer_ground_the_sky", "heavenpiercer_red_banner", "heavenpiercer_threaded_needle",
            "heavenpiercer_hail_of_panes", "heavenpiercer_hole_in_the_blue", "heavenpiercer_mantling_wings", "heavenpiercer_sun_in_the_claws", "heavenpiercer_thousand_quill_dawn");
    private static final int WHITE = 0xFFFFFFFF, CREAM = 0xFFFFF2CC, GOLD = 0xFFFFC44E, OLD = 0xFFB4741A, BRONZE = 0xFF6E420E, PALE = 0xFFD4EAFF, SKYB = 0xFF3C8CEC, DEEP = 0xFF123C94, NIGHT = 0xFF0C1036, RED = 0xFFD8283A, WINE = 0xFF6A0E1E, FIRE = 0xFFFF8A1C, EMBER = 0xFFD8400C, CHAR = 0xFF3A120A, ROSE = 0xFFFF6A50, DUST = 0xFFC9C2AE, EARTH = 0xFF8A7448, MIST = 0xFFF2F7FF, SHADE = 0xFF8FA6CC;
    private static final int KIT = KIT_PIERCERB;
    /** Where the far things hang, before the picture is stretched to the real target. */
    private static final float D = 8;
    private static final float TAU = 6.2832f, PI = 3.1416f;

    static boolean draw(String move, MagicMesh m, float t) {
        switch (move) {
            case "heavenpiercer_highest_perch" -> perch(m, t);
            case "heavenpiercer_plucked_note" -> note(m, t);
            case "heavenpiercer_two_headed_shot" -> heads(m, t);
            case "heavenpiercer_ground_the_sky" -> { upward(m, t, 10, 0.40f, 1.5f, -0.05f, 0.309f, 0.951f, 15); m.hold(8); ground(m, t); m.hold(-1); }
            case "heavenpiercer_red_banner" -> banner(m, t);
            case "heavenpiercer_threaded_needle" -> needle(m, t);
            case "heavenpiercer_hail_of_panes" -> { m.hold(8); panes(m, t); m.hold(-1); }
            case "heavenpiercer_hole_in_the_blue" -> { m.hold(8); hole(m, t); m.hold(-1); }
            case "heavenpiercer_mantling_wings" -> mantle(m, t);
            case "heavenpiercer_sun_in_the_claws" -> sunfall(m, t);
            case "heavenpiercer_thousand_quill_dawn" -> dawn(m, t);
            default -> { return false; }
        }
        return true;
    }

    // ------------------------------------------------------------------ the solid things
    /** The way the next thing is turned: side, up and front, set by {@link #turn}. */
    private static float sx, sy, sz, ux, uy, uz, fx, fy, fz;
    /** What is done to the next thing only: its size along its own axes, how far it has turned to {@link #light}, the level under which nothing of it is drawn, 1 or -1 = its mirror image, how far its lower beak hangs open (at {@link #jawY}, {@link #jawZ}), how far a slab sags, how far
     * its flaps have torn open, how far it has lost its feathers part by part. */
    private static float wide, tall, deep, hot, floor, mirror, jaw, jawY, jawZ, sag, torn, moult;
    private static int light, glass;
    /** It is laid on the line of {@link #curve}. */
    private static boolean bent;
    private static final int N = 20;
    private static final float[] w = new float[12], p = new float[3], at = new float[10], line = new float[(N + 1) * 9], head = new float[3];
    private static float span;
    private static final int[] q = new int[4];

    /** Yaw to its left (+x), pitch = the nose goes up, roll round the way it looks. */
    private static void turn(float yaw, float pitch, float roll) {
        float c = cos(pitch), a = cos(yaw), b = sin(yaw); fx = b * c; fy = sin(pitch); fz = a * c;
        float x = a, z = -b, vx = fy * z, vy = fz * x - fx * z, vz = -fy * x, k = cos(roll), s = sin(roll);
        sx = x * k + vx * s; sy = vy * s; sz = z * k + vz * s; ux = vx * k - x * s; uy = vy * k; uz = vz * k - z * s;
        wide = tall = deep = mirror = 1; hot = jaw = sag = torn = moult = 0; floor = -99; light = CREAM; glass = 0; bent = false; jawY = -0.10f; jawZ = 0.34f;
    }
    /** Its front along a direction. */
    private static void along(float dx, float dy, float dz, float roll) { turn((float) Math.atan2(dx, dz), (float) Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)), roll); }

    /**
     * The line a wing, a neck or a flap lies on, {@code len} long, from its root: a = the way it goes round (0 = out to the side, quarter turn = ahead) and b = how high it lifts, each at the root, in the middle and at the tip;
     * where its front edge looks at the root and at the tip. Call it after {@link #turn}.
     */
    private static void curve(float len, float a0, float a1, float a2, float b0, float b1, float b2, float lx0, float ly0, float lz0, float lx1, float ly1, float lz1) {
        float x = 0, y = 0, z = 0; bent = true; span = len;
        for (int i = 0; i <= N; i++) {
            float s = (float) i / N, k = s < 0.5f ? s * 2 : s * 2 - 1, a = s < 0.5f ? mix(a0, a1, k) : mix(a1, a2, k), b = s < 0.5f ? mix(b0, b1, k) : mix(b1, b2, k), c = cos(b);
            lay(i, x, y, z, c * cos(a), sin(b), c * sin(a), mix(lx0, lx1, s), mix(ly0, ly1, s), mix(lz0, lz1, s));
            x += c * cos(a) * len / N; y += sin(b) * len / N; z += c * sin(a) * len / N;
        }
    }
    /** One knot of the line: its place, the way it runs and where the front edge looks. */
    private static void lay(int i, float x, float y, float z, float tx, float ty, float tz, float lx, float ly, float lz) {
        float d = lx * tx + ly * ty + lz * tz; lx -= tx * d; ly -= ty * d; lz -= tz * d; float l = Math.max(1e-4f, len(lx, ly, lz)); lx /= l; ly /= l; lz /= l; int o = i * 9;
        line[o] = x; line[o + 1] = y; line[o + 2] = z; line[o + 3] = ly * tz - lz * ty; line[o + 4] = lz * tx - lx * tz; line[o + 5] = lx * ty - ly * tx; line[o + 6] = lx; line[o + 7] = ly; line[o + 8] = lz;
    }
    /** The place a thing's own point has in the world, into {@link #p}. */
    private static void spot(float x, float y, float z, float size, float a, float b, float c) { a *= mirror * size; b *= size; c *= size; p[0] = x + sx * a + ux * b + fx * c; p[1] = y + sy * a + uy * b + fy * c; p[2] = z + sz * a + uz * b + fz * c; }
    /** Where the line of the last {@link #curve} ends, in the world. */
    private static void tip(float x, float y, float z, float size) { int o = N * 9; spot(x, y, z, size, line[o], line[o + 1], line[o + 2]); }

    private static void show(MagicMesh m, Props.Model d, float x, float y, float z, float size) { show(m, d, x, y, z, size, -1); }
    /** Draws a thing with its own middle or foot at x y z, turned as {@link #turn} left it. {@code only} = one of its parts, or -1. */
    private static void show(MagicMesh m, Props.Model d, float x, float y, float z, float size, int only) {
        if (size <= 0.01f) return;
        float ex = m.eye(0), ey = m.eye(1), ez = m.eye(2), jc = cos(jaw), js = sin(jaw);
        for (int i = 0; i < d.faces; i++) {
            int part = d.part[i]; if (only >= 0 && part != only) continue;
            float lost = moult <= 0 ? 0 : clamp(moult * 1.7f - 0.7f * rnd(part, 5)); if (lost >= 1) continue;
            for (int k = 0; k < 4; k++) {
                float a = d.at[i * 12 + k * 3], b = d.at[i * 12 + k * 3 + 1], c = d.at[i * 12 + k * 3 + 2];
                if (lost > 0) { int o = part * 4; a = mix(a, d.mid[o], lost); b = mix(b, d.mid[o + 1], lost); c = mix(c, d.mid[o + 2], lost); }
                if (jaw != 0 && part == 1) { float Y = b - jawY, Z = c - jawZ; b = jawY + Y * jc - Z * js; c = jawZ + Y * js + Z * jc; }
                if (torn > 0 && part >= 2) {                                      // a flap of the torn sky hangs down from its edge
                    int e = part - 2; float C = e == 0 ? 1 : e == 2 ? -1 : 0, S = e == 1 ? 1 : e == 3 ? -1 : 0, X = a * C - c * S, Z = a * S + c * C, g = torn * (0.85f + 0.3f * rnd(e, 3)), out = 1.5f - Z; float yy = b * cos(g) - out * sin(g), zz = 1.5f - out * cos(g) - b * sin(g);
                    a = X * C + zz * S; b = yy; c = -X * S + zz * C;
                }
                if (sag != 0) b -= sag * Math.max(0, 1 - (a * a + c * c) / 14f);
                if (bent) {
                    float f = clamp(a / span) * N; int n = Math.min(N - 1, (int) f), o = n * 9, r = o + 9; f -= n; float P0 = mix(line[o], line[r], f), P1 = mix(line[o + 1], line[r + 1], f), P2 = mix(line[o + 2], line[r + 2], f), over = a < 0 ? a : Math.max(0, a - span);
                    float g0 = P0 + mix(line[o + 3], line[r + 3], f) * b + mix(line[o + 6], line[r + 6], f) * c + over * (line[r] - line[o]) * N / span, g1 = P1 + mix(line[o + 4], line[r + 4], f) * b + mix(line[o + 7], line[r + 7], f) * c + over * (line[r + 1] - line[o + 1]) * N / span, g2 = P2 + mix(line[o + 5], line[r + 5], f) * b + mix(line[o + 8], line[r + 8], f) * c + over * (line[r + 2] - line[o + 2]) * N / span;
                    a = g0; b = g1; c = g2;
                }
                a *= wide * size * mirror; b *= tall * size; c *= deep * size;
                w[k * 3] = x + sx * a + ux * b + fx * c; w[k * 3 + 1] = Math.max(floor, y + sy * a + uy * b + fy * c); w[k * 3 + 2] = z + sz * a + uz * b + fz * c;
                at[k * 2] = d.uv[i * 8 + k * 2]; at[k * 2 + 1] = d.uv[i * 8 + k * 2 + 1];
            }
            if (w[1] <= floor && w[4] <= floor && w[7] <= floor && w[10] <= floor) continue;
            float ax = w[6] - w[0], ay = w[7] - w[1], az = w[8] - w[2], bx = w[9] - w[3], by = w[10] - w[4], bz = w[11] - w[5], nx = ay * bz - az * by, ny = az * bx - ax * bz, nz = ax * by - ay * bx, l = len(nx, ny, nz) * mirror;
            if (Math.abs(l) < 1e-7f) continue;
            nx /= l; ny /= l; nz /= l;
            float vx = ex - w[0], vy = ey - w[1], vz = ez - w[2], v = 1 / Math.max(1e-3f, len(vx, vy, vz)); vx *= v; vy *= v; vz *= v; int kind = d.kind[i] & 7;
            if (nx * vx + ny * vy + nz * vz <= 0) { if (kind != 4) continue; nx = -nx; ny = -ny; nz = -nz; }
            float lit = kind == 2 ? 0.97f + 0.05f * ny : 0.84f + 0.16f * ny + 0.16f * (nx * 0.55f - nz * 0.83f), shine = 0;
            if (kind == 1 || kind == 2) { float hx = vx + 0.36f, hy = vy + 0.78f, hz = vz - 0.51f; shine = Math.max(0, (nx * hx + ny * hy + nz * hz) / len(hx, hy, hz)); shine *= shine; shine *= shine; shine *= shine; }
            for (int k = 0; k < 4; k++) q[k] = shade(blend(blend(d.col[i * 4 + k], WHITE, 0.55f * shine * shine), light, hot), mix(lit + 0.16f * shine, 1, 0.8f * hot));
            if (kind == 4) for (int k = 0; k < 4; k++) q[k] = q[k] & 0xFFFFFF | 0x96000000;      // cut out of its picture
            if (glass != 0) for (int k = 0; k < 4; k++) q[k] = glass & 0xFF000000 | shade(blend(q[k], glass, 0.62f), 0.35f + 0.75f * lit * lit) & 0xFFFFFF;
            m.node(w[0], w[1], w[2], at[0], at[1], q[0]); m.node(w[3], w[4], w[5], at[2], at[3], q[1]); m.node(w[9], w[10], w[11], at[6], at[7], q[3]); m.node(w[6], w[7], w[8], at[4], at[5], q[2]);
            m.net(KIT, glass != 0, 2);
        }
    }
    private static float len(float x, float y, float z) { return (float) Math.sqrt(x * x + y * y + z * z); }
    private static int shade(int c, float k) { return c & 0xFF000000 | Math.min(255, (int) ((c >> 16 & 255) * k)) << 16 | Math.min(255, (int) ((c >> 8 & 255) * k)) << 8 | Math.min(255, (int) ((c & 255) * k)); }
    /** Up with a little too much and back: something heavy that comes to stand. */
    private static float spring(float x) { x = clamp(x); float y = x - 1; return 1 + 2.4f * y * y * y + 1.4f * y * y; }

    // ------------------------------------------------------------------ light, cloud, dust and fire
    /** A soft heap of cloud or dust: a shaded foot and a lit top. */
    private static void puff(MagicMesh m, float x, float y, float z, float half, float turn, int top, int foot, float on) {
        if (on <= 0.02f) return;
        m.sprite(CLOUD, false, x, y - half * 0.15f, z, half * 1.25f, turn, alpha(foot, 0.55f * on)); m.sprite(SMOKE, false, x, y + half * 0.12f, z, half * 1.15f, turn * 1.7f + 1, alpha(top, on));
    }
    /** A bank of dust that runs out from a place, low. */
    private static void dust(MagicMesh m, int n, int salt, float x, float z, float from, float far, float half, float e, int top, int foot) {
        if (e <= 0 || e >= 1) return;
        float o = ease(e), on = smooth(e * 7) * (1 - smooth((e - 0.35f) / 0.65f));
        for (int i = 0; i < n; i++) { float a = TAU * (i + rnd(i, salt)) / n, r = from + far * o * (0.62f + 0.45f * rnd(i, salt + 1)), s = half * (0.45f + 0.75f * o) * (0.7f + 0.6f * rnd(i, salt + 2)); puff(m, x + cos(a) * r, s * (1.0f + 0.2f * e), z + sin(a) * r, s, i * 1.9f + e, top, foot, on); }
    }
    /** Sparks that fly off a point, mostly along a direction, and fall. */
    private static void sparks(MagicMesh m, int n, int salt, float x, float y, float z, float dx, float dy, float dz, float far, float e, int tail, int front) {
        if (e <= 0 || e >= 1) return;
        float left = 1 - e, o = ease(e);
        for (int i = 0; i < n; i++) {
            float a = i * 2.4f + salt, r0 = 0.4f + 0.6f * rnd(i, salt), h = rnd(i, salt + 1) * 2 - 1, r = (float) Math.sqrt(1 - h * h) * 0.75f, vx = (dx + cos(a) * r) * far * r0, vy = (dy + h * 0.6f + 0.35f) * far * r0, vz = (dz + sin(a) * r) * far * r0, Y = Math.max(0.05f, y + vy * o - far * 0.9f * e * e), s = 0.18f * left + 0.03f;
            m.streak(SPARK, true, x + vx * o, Y, z + vz * o, vx * s, (vy * (1 - e) - far * 1.1f * e) * s, vz * s, 0.07f + 0.13f * left, alpha(tail, 0.8f * left), alpha(front, left));
        }
    }
    /** A flash that is over at once: a star with a coloured body, small enough to leave the thing it lights visible. */
    private static void flash(MagicMesh m, float x, float y, float z, float half, float e, int body, int core) {
        float k = 1 - smooth(e); if (e < 0 || k <= 0.02f) return;
        m.sprite(SOFT, false, x, y, z, half * 0.9f, 0, alpha(body, 0.35f * k)); m.sprite(SOFT, true, x, y, z, half * 0.8f, 0, alpha(body, 0.55f * k)); m.sprite(SPARK, true, x, y, z, half * 1.2f * (0.6f + 0.4f * k), 0.3f, alpha(core, k));
    }
    /** One tongue of fire: dark red body, orange, a yellow heart; it bends with the wind given. */
    private static void tongue(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float half, float on, int salt, float t) { tongue(m, x, y, z, dx, dy, dz, half, on, salt, t, 0); }
    private static void tongue(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float half, float on, int salt, float t, int coat) {
        if (on <= 0.03f || half <= 0.02f) return;
        float l = 0.85f + 0.25f * sin(t * 0.9f + salt * 2.1f), bx = 0.18f * sin(t * 0.7f + salt) * half, bz = 0.18f * cos(t * 0.6f + salt * 1.3f) * half;
        for (int k = coat; k < 3; k++) {
            float s = k == 0 ? 1.25f : k == 1 ? 0.95f : 0.52f, h = l * (k == 0 ? 1.12f : k == 1 ? 0.95f : 0.62f); int c = k == 0 ? EMBER : k == 1 ? FIRE : 0xFFFFE07A;
            m.point(x, y, z, half * s, alpha(c, on * (k == 0 ? 0.8f : 0.95f))); m.point(x + dx * h * 0.5f + bx, y + dy * h * 0.5f, z + dz * h * 0.5f + bz, half * s * 0.95f, alpha(c, on)); m.point(x + dx * h + bx * 3, y + dy * h, z + dz * h + bz * 3, half * s * 0.7f, alpha(c, on * 0.8f));
            m.ribbon(LICK, k > 0, -1f, 1f);
        }
    }
    /** A line of light in three coats (dark body, colour, bright core) from place to place. */
    private static void beam(MagicMesh m, float x, float y, float z, float X, float Y, float Z, float half, int dark, int body, int core, float on) {
        if (on <= 0.02f) return;
        for (int k = 0; k < 3; k++) { float h = half * (k == 0 ? 1.5f : k == 1 ? 1f : 0.42f); int c = alpha(k == 0 ? dark : k == 1 ? body : core, on * (k == 0 ? 0.55f : 0.95f)); m.point(x, y, z, h * 0.3f, alpha(c, 0)); m.point(mix(x, X, 0.55f), mix(y, Y, 0.55f), mix(z, Z, 0.55f), h * 0.8f, alpha(c, 0.85f)); m.point(X, Y, Z, h, c); m.ribbon(k == 2 ? SOFT : STREAK, k > 0, 1, 0); }
    }
    /** An arrow that leaves the bow into the sky at {@code from} and is gone. */
    private static void upward(MagicMesh m, float t, float from, float x, float y, float z, float dz, float dy, float far) {
        float e = (t - from) / 7; if (e <= 0 || e >= 1.6f) return;
        float a = 1.2f + far * Math.min(1.1f, e * 1.15f), b = Math.max(0.6f, a - 5.5f * smooth(e * 3)), on = 1 - smooth((e - 0.95f) / 0.6f);
        beam(m, x, y + dy * b, z + dz * b, x, y + dy * a, z + dz * a, 0.24f, OLD, GOLD, WHITE, on); flash(m, x, y + dy * 1.1f, z + dz * 1.1f, 1.0f, e * 1.4f, GOLD, CREAM);
    }

    // ------------------------------------------------------------------ The Highest Perch
    /** Rock breaks out of the field: a snowed-in summit, a ring of jagged teeth, behind them a huge nest with an egg that holds the sun. Outside the edge a sea of clouds rolls; when the egg breaks open, a long wind goes over the peak. */
    private static final float[] TOOTH = {0.30f, 0.95f, 1.55f, 2.20f, 2.80f, 3.42f, 5.98f, 5.30f};
    private static void perch(MagicMesh m, float t) {
        if (t <= 0 || t >= 90) return;
        float up = spring((t - 3) / 20), out = smooth((t - 75) / 14), grow = ease((t - 2) / 17) * (1 - out), hit = t - 28;
        if (grow > 0.03f && out < 1) { turn(0.3f, 0, 0); floor = 0.03f; tall = 1; show(m, PiercerBModels.SUMMIT, 0, 0.02f, 0, grow); }
        for (int i = 0; i < 8; i++) {                                         // one half tooth taller than the next, a gap in front so the peak can be looked into
            float a = TOOTH[i], b = 1 + 0.18f * sin(i * 2.7f), h = spring((t - 5 - 1.3f * ((i * 5) % 9)) / 12), r = 10.9f + 0.9f * sin(i * 1.9f), x = cos(a) * r, z = -sin(a) * r;
            if (h <= 0.01f || t < 5) continue;
            Props.Model d = i % 3 == 0 ? PiercerBModels.TOOTH1 : i % 3 == 1 ? PiercerBModels.TOOTH2 : PiercerBModels.TOOTH3; turn(i * 1.7f, 0, 0); ux = cos(a) * 0.10f; uz = -sin(a) * 0.10f;
            show(m, d, x, -6.6f * b * (1 - h) - 6.8f * out * (0.8f + 0.3f * rnd(i, 2)), z, b);
            float e = (t - 5 - 1.3f * ((i * 5) % 9)) / 14; if (e > 0 && e < 1) for (int k = 0; k < 2; k++) puff(m, x + (k - 0.5f) * 2.4f * e, 0.5f + 0.7f * e, z + 0.6f * k, 0.9f + 0.9f * e, i + k, MIST, SHADE, smooth(e * 5) * (1 - e));
        }
        // the nest on its crag, and the egg
        float nest = spring((t - 7) / 14), ny = -4.2f * (1 - nest) - 4.6f * out; final float NZ = -6.9f;
        if (t > 7 && out < 1) {
            turn(0.5f, 0, 0); wide = 1.3f; deep = 1.25f; show(m, PiercerBModels.STONE, 0.1f, ny + 0.35f, NZ, 7.2f); turn(0.4f, 0, 0); show(m, PiercerBModels.NEST, 0, ny + 1.75f, NZ, 1.12f);
            float shake = t > 20 && t < 28 ? 0.05f * sin(t * 4) * (t - 20) / 8 : 0, open = ease(hit / 9), ey = ny + 2.05f; turn(0.4f + shake, 0, shake * 1.5f); show(m, PiercerBModels.EGG, 0, ey, NZ, 1.45f, 0); show(m, PiercerBModels.EGG, 0, ey + 0.45f * open, NZ, 1.45f, 1);
            float cy = ey + 2.0f + 2.6f * open - 4.4f * Math.max(0, hit / 16) * Math.max(0, hit / 16); if (cy > -1.5f) { turn(0.4f + hit * 0.02f * (hit > 0 ? 1 : 0), 0, 0); if (hit > 0) turn(0.4f, 0.12f * hit, 0.05f * hit); show(m, PiercerBModels.EGG, 1.7f * open + Math.max(0, hit) * 0.06f, cy, NZ + 1.3f * open, 1.45f, 2); }
            float glow = (0.35f * smooth((t - 14) / 10) + 0.65f * smooth(hit / 3)) * (1 - out); m.halo(0, ey + 2.2f, NZ, 1.5f, 4.6f * (0.7f + 0.3f * glow), alpha(GOLD, 0.55f * glow));
            for (int i = 0, n = m.some(7, 5); i < n && hit > -1; i++) { float a = PI * (i + 0.5f) / n, l = (4.2f + 1.6f * sin(i * 2.3f + t * 0.12f)) * smooth((hit + 1) / 5), on = glow * 0.75f; m.streak(STREAK, true, cos(a) * 1.2f, ey + 1.9f + sin(a) * 0.7f, NZ, cos(a) * l, sin(a) * l, 0.10f * l, 0.55f, alpha(GOLD, on), alpha(CREAM, 0.05f)); }
        }
        // the sea of clouds under the edge, in two banks that roll round it
        float sea = smooth((t - 6) / 14) * (1 - smooth((t - 74) / 14));
        if (sea > 0) {                                                        // it lies flat and low, blue in its hollows and white on its swells, and thins out to the outside
            int n = m.some(30, 18); for (int i = 0; i <= n; i++) for (int j = 0; j < 6; j++) {
                float a = TAU * i / n, r = mix(12.6f, 19.5f + 1.6f * sin(5 * a + 1) + 1.1f * sin(11 * a), j / 5f), w = 0.55f * sin(3 * a + t * 0.035f + j * 1.3f) + 0.45f * sin(7 * a - t * 0.05f + j * 2.1f), rim = j == 0 ? 0 : j == 5 ? 0 : j == 4 ? 0.6f : 1;
                m.node(cos(a) * r, 0.10f + (0.55f + 0.40f * w) * rim * sea, sin(a) * r, 0.5f, 0.5f, alpha(blend(0xFF7E9CD0, 0xFFF6FAFF, 0.55f + 0.5f * w), sea * (j == 0 ? 0.55f : j == 5 ? 0 : j == 4 ? 0.65f : 0.96f)));
            }
            m.net(SOFT, false, 6);
            for (int i = 0, c = m.some(30, 15); i < c; i++) { float a = i * 2.39996f + 0.007f * t, r = 13.6f + 6.2f * (float) Math.sqrt(rnd(i, 17)), h = 1.0f + 0.95f * rnd(i, 7); float w = 1.45f * h * (0.4f + 0.6f * sea); m.sprite(CLOUD, false, cos(a) * r, 0.62f * w + 0.08f * sin(t * 0.09f + i), sin(a) * r, w, 0.10f * sin(i * 2.3f), alpha(i % 3 == 0 ? 0xFFD6E4FA : MIST, sea)); }
        }
        // the long wind, with snow in it
        float wind = span(t, 26, 31, 62, 76);
        for (int i = 0, n = m.some(4, 4); i < n && wind > 0; i++) {
            float u = frac(rnd(i, 11) + t * 0.021f), x = (i - (n - 1) / 2f) * 3.0f + rnd(i, 12), y = 0.9f + 2.6f * rnd(i, 13), z = -9.5f + 21 * u, on = wind * smooth(u * 5) * (1 - smooth((u - 0.75f) * 4));
            for (int k = 0; k < 2; k++) { for (int j = 0; j < 7; j++) { float s = j / 6f, zz = z - 5.2f * (1 - s), yy = y + 0.5f * sin(zz * 0.55f + i) , xx = x + 0.6f * sin(zz * 0.38f + i * 2); m.point(xx, yy, zz, (k == 0 ? 0.42f : 0.26f) * (0.35f + 0.65f * sin(PI * s)), alpha(k == 0 ? SHADE : WHITE, on * sin(PI * s) * (k == 0 ? 0.65f : 0.85f))); } m.ribbon(RIBBON, k == 1, 1.2f, t * 0.05f + i); }
        }
        for (int i = 0, n = m.some(10, 7); i < n && wind > 0; i++) { float u = frac(rnd(i, 14) + t * 0.030f), on = wind * sin(PI * u); m.streak(SPARK, true, -9 + 18 * rnd(i, 15), 0.4f + 3.4f * rnd(i, 16) + 0.4f * sin(u * 9 + i), -10 + 21 * u, 0.1f, 0.05f, 0.7f, 0.13f, alpha(PALE, 0.5f * on), alpha(WHITE, on)); }
        float e = hit / 18; flash(m, 0, 4.4f + ny, NZ, 4.2f, hit / 7, GOLD, CREAM); if (e < 0.6f) dust(m, m.some(5, 4), 21, 0, 0, 2.0f, 8.0f, 1.2f, e, MIST, SHADE);
    }
    /** The bow grows round the archer like a great harp of light. Its one string is drawn back, slowly; let go, it swings as a blurred double line, and three bells of sound go out and press the grass flat. */
    private static void note(MagicMesh m, float t) {
        if (t <= 0 || t >= 46) return;
        final float S = 1.32f, Y = 3.36f, Z = 0.55f; float grow = ease(t / 7), out = smooth((t - 32) / 11), hit = t - 16, hum = hit < 0 ? 0 : (float) Math.exp(-hit * 0.10f), pull = hit < 0 ? 1.75f * smooth((t - 4) / 9) + 0.05f * sin(t * 2.6f) * smooth((t - 12) / 3) : 0;
        float size = S * (0.35f + 0.65f * grow) * (1 + 0.10f * out), on = grow * (1 - out), jolt = hum * 0.10f * sin(hit * 3.3f);
        if (on > 0.02f) {
            m.halo(0, Y, Z, 0.8f, 3.6f, alpha(OLD, 0.30f * on)); turn(0, 0, 0.10f * sin(hit * 2.1f) * hum); if (t < 6 || out > 0.12f) glass = alpha(0xFFD88A1C, 0.62f * on); else { hot = 0.55f * (1 - smooth((t - 6) / 3)) + 0.40f * hum; light = 0xFFFFD880; } show(m, PiercerBModels.HARP, 0, Y, Z + jolt, size);
        }
        // the string, from nock to nock: a dark line, a coloured one, a core
        float ny = 2.45f * size, nz = Z - 0.62f * size, amp = hit < 0 ? 0 : 0.85f * hum;
        for (int side = 0; side < (hit < 0 ? 1 : 2); side++) for (int k = 0; k < 3; k++) {
            for (int i = 0; i <= 16; i++) { float s = i / 16f, bow = hit < 0 ? 1 - Math.abs(2 * s - 1) : sin(PI * s) + 0.25f * hum * sin(3 * PI * s + hit), z = nz - (hit < 0 ? pull * bow : (side == 0 ? 1 : -1) * amp * bow * (0.8f + 0.2f * sin(hit * 5))); m.point((side == 0 ? 1 : -1) * amp * 0.35f * bow, Y - ny + 2 * ny * s, z, k == 0 ? 0.15f : k == 1 ? 0.095f : 0.04f, alpha(k == 0 ? BRONZE : k == 1 ? GOLD : WHITE, on * (k == 0 ? 0.75f : 1))); }
            m.ribbon(SOFT, k > 0, 0, 0.5f);
        }
        if (hit >= 0 && amp > 0.05f) { for (int i = 0; i <= 10; i++) { float s = i / 10f, b = amp * sin(PI * s); for (int k = -1; k < 2; k += 2) m.node(0, Y - ny + 2 * ny * s, nz + k * b, 0.5f + 0.35f * k, s * 2, alpha(CREAM, 0.42f * on * hum)); } m.net(STREAK, true, 2); }
        float charge = smooth((t - 6) / 9) * (hit < 0 ? 1 : 1 - smooth(hit / 4)); m.light(0, Y - 0.15f, nz - pull, 0.9f * charge, GOLD, charge);
        for (int i = 0, n = m.some(10, 5); i < n && hit < 0; i++) { float u = frac(t * 0.09f + rnd(i, 3)), a = i * 2.4f, r = 2.6f * (1 - u); m.streak(SPARK, true, cos(a) * r, Y + sin(a) * r, nz - pull, -cos(a) * 0.5f, -sin(a) * 0.5f, 0, 0.13f, 0, alpha(CREAM, charge * sin(PI * u))); }
        if (hit < 0) return;
        for (int b = 0; b < 4; b++) {                                            // the sound itself: thin round shells of air, one after another, and on each the note stands as rings that tremble
            float e = (hit - 0.1f - 3.1f * b) / 14; if (e <= 0 || e >= 1) continue;
            float o = ease(e), r = 0.9f + 6.0f * o, a = smooth(e * 7) * (1 - smooth((e - 0.40f) / 0.60f)), h = 0.62f; int c = b % 2 == 0 ? GOLD : 0xFF7FC0FF;
            for (int i = 0; i <= 5; i++) { float g = i / 5f * 1.45f; m.ring(sin(g) * r * h, Math.max(0.01f, cos(g) * r), alpha(c, 0.42f * a * (1 - 0.8f * i / 5f))); }
            m.turned(SOFT, true, 0, 0.1f, 0, 0, 1, 0, 26, 0, 0, 0.5f, 0.5f, 0, RIM);
            for (int l = 0; l < 3; l++) {
                float g = 0.06f + 0.36f * l, R = cos(g) * r * 1.005f, y = 0.12f + sin(g) * r * h, tremble = (0.10f + 0.16f * hum) * (1 - 0.3f * l) * (l % 2 == 0 ? 1 : -1);
                for (int k = 0; k < 2; k++) { for (int i = 0; i <= 64; i++) { float q = TAU * i / 64, w = tremble * sin(5 * q) * cos(hit * 1.9f + b); m.point(cos(q) * R, y + w, sin(q) * R, (k == 0 ? 0.20f : 0.055f) * (1 - 0.2f * l), alpha(k == 0 ? c : WHITE, a * (k == 0 ? 0.55f : 0.95f))); } m.ribbon(SOFT, true, 0, 0.5f); }
            }
        }
        float front = 1.2f + 6.2f * ease(hit / 14), lay = smooth(hit / 2) * (1 - smooth((hit - 14) / 14));      // the grass lies down away from the bow
        for (int i = 0, n = m.some(64, 30); i < n; i++) { float a = i * 2.39996f, r = 0.9f + 5.9f * (float) Math.sqrt((i + 0.5f) / n); if (r > front) continue; float l = 0.95f + 0.4f * rnd(i, 6), q = 0.10f + 0.08f * sin(t * 1.2f + i) * hum; m.point(cos(a) * r, 0.05f, sin(a) * r, 0.12f, alpha(0xFF1E4A10, lay)); m.point(cos(a) * (r + l * 0.6f), 0.16f + q, sin(a) * (r + l * 0.6f), 0.10f, alpha(0xFF3F7F1C, lay)); m.point(cos(a) * (r + l), 0.10f + q, sin(a) * (r + l), 0.03f, alpha(0xFFB8E070, lay)); m.ribbon(SOFT, false, 0, 0.5f); }
        dust(m, m.some(7, 5), 31, 0, 0, 1.2f, 5.6f, 0.75f, hit / 20, DUST, EARTH); flash(m, 0, Y, nz, 2.0f, hit / 5, GOLD, CREAM);
    }
    /** The two eagle heads on the limbs of the bow wake: they grow out of it on long feathered necks, look round for their foe, open their beaks and spit a golden spear each, on two different ways; then they shake their feathers and draw back into the bow. */
    private static final float[] TWO = {-1.6f, 0, 11, 1.7f, 0, 9};
    private static void heads(MagicMesh m, float t) {
        if (t <= 0 || t >= 46) return;
        float in = ease((t - 0.5f) / 7), back = smooth((t - 32) / 10), size = 1.02f * in * (1 - back);
        for (int h = 0; h < 2; h++) {
            float spit = h == 0 ? 11 : 15, side = h == 0 ? 1 : -1, land = spit + 5, e = t - spit, kick = e < 0 ? -0.35f * smooth((e + 4) / 4) : (float) Math.exp(-e * 0.35f), sway = 0.10f * sin(t * 0.25f + h * 2);
            float bx = h == 0 ? 0.74f : 0.10f, by = h == 0 ? 2.12f : 0.80f, bz = 0.58f; boolean real = m.places > 0; int k = real ? h % m.places : h; float X = real ? m.place[k * 3] : m.places == 0 ? 0.8f * side : TWO[h * 3], Y = (real ? m.place[k * 3 + 1] : 0) + 1.25f, Z = real ? m.place[k * 3 + 2] : m.places == 0 ? 12 : TWO[h * 3 + 2];
            turn(0, 0, 0); mirror = side; float shake = t > 22 && t < 32 ? 0.35f * sin(t * 2.4f + h) * (1 - Math.abs(t - 27) / 5) : 0; bent = false;
            if (h == 0) curve(2.05f, 0.2f + sway, 0.6f, 1.57f, 1.35f, 1.05f - 0.25f * kick, -0.35f * kick, 0, 0, -1, 0, 1, 0.1f); else curve(2.05f, -0.10f + sway, 0.15f, 1.57f, 0.05f, 0.75f - 0.25f * kick, -0.3f * kick, 0, 1, 0, 0, 1, 0);
            if (size > 0.03f) show(m, PiercerBModels.NECK, bx, by, bz, size);
            tip(bx, by, bz, size); float hx = p[0], hy = p[1], hz = p[2];
            along(X - hx, (Y - hy) * 0.6f, Z - hz, shake + 0.06f * side); float mx = hx + fx * 1.05f * size, my = hy + fy * 1.05f * size - 0.05f, mz = hz + fz * 1.05f * size;
            jaw = -0.62f * (smooth((e + 4) / 3.5f) * (1 - smooth((e - 1.5f) / 4)) + 0.35f * (t > 22 && t < 32 ? Math.abs(sin(t * 1.3f + h)) : 0)); jaw = -jaw; if (size > 0.03f) show(m, PiercerBModels.WHITEHEAD, hx + fx * 0.42f * size, hy + fy * 0.42f * size, hz + fz * 0.42f * size, size * 1.08f);
            float charge = smooth((e + 6) / 6) * (1 - smooth(e / 2)); m.light(mx, my, mz, 0.75f * charge, GOLD, charge); flash(m, mx, my, mz, 1.3f, e / 5, GOLD, CREAM);
            if (e < 0) continue;
            // the spear on its bent way: the upper one climbs, the lower one swings wide
            float u = Math.min(1, e / 5), cx = mix(mx, X, 0.45f) + (h == 0 ? 0.6f : -3.2f), cy = mix(my, Y, 0.45f) + (h == 0 ? 3.6f : 0.7f), cz = mix(mz, Z, 0.45f), fade = 1 - smooth((t - land - 1) / 9), x = way(mx, cx, X, u), y = way(my, cy, Y, u), z = way(mz, cz, Z, u);
            for (int c = 0; c < 3; c++) { float from = Math.max(0, u - 0.75f - 0.1f * fade) + 0.7f * smooth((t - land) / 8); for (int i = 0; i <= 10; i++) { float s = mix(Math.min(from, u - 0.02f), u, i / 10f), v = i / 10f; m.point(way(mx, cx, X, s), way(my, cy, Y, s), way(mz, cz, Z, s), (c == 0 ? 0.30f : c == 1 ? 0.21f : 0.08f) * (0.15f + 0.85f * v), alpha(c == 0 ? OLD : c == 1 ? GOLD : WHITE, fade * v * (c == 0 ? 0.7f : 1))); } m.ribbon(c == 2 ? SOFT : STREAK, c > 0, 1.2f, -t * 0.1f); }
            float dx = way(mx, cx, X, u) - way(mx, cx, X, u - 0.06f), dy = way(my, cy, Y, u) - way(my, cy, Y, u - 0.06f), dz = way(mz, cz, Z, u) - way(mz, cz, Z, u - 0.06f), stay = 1 - smooth((t - land - 9) / 5), quiver = u >= 1 ? 0.10f * sin(t * 3) * (float) Math.exp(-(t - land) * 0.4f) : 0;
            along(dx, dy, dz, t * (u < 1 ? 0.5f : 0)); if (u >= 1) turn((float) Math.atan2(dx, dz) + quiver, (float) Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)), 0); light = CREAM; hot = u < 1 ? 0.35f : 0.35f * (1 - smooth((t - land) / 6)); show(m, PiercerBModels.SPEAR, x - fx * 0.6f, y - fy * 0.6f, z - fz * 0.6f, 1.15f * stay);
            float b = t - land; if (b < 0) continue; flash(m, X, Y, Z, 1.7f, b / 6, GOLD, CREAM); sparks(m, m.some(12, 6), 3 + h, X, Y, Z, 0, 0.3f, 0.4f, 2.4f, b / 13, OLD, CREAM);
        }
        for (int i = 0, n = m.some(12, 6); i < n; i++) { float e = (t - 22 - 0.7f * i) / 17; if (e <= 0 || e >= 1) continue; float s = i % 2 == 0 ? 1.45f : -1.35f, y = (i % 2 == 0 ? 3.4f : 2.0f) * (1 - e * 0.85f); down(m, s + 0.9f * sin(i * 2.3f) + 0.35f * sin(e * 8 + i), y, 1.4f + 0.7f * cos(i * 1.9f), 0.30f, i + 0.8f * sin(e * 7 + i), sin(PI * Math.min(1, e * 1.4f + 0.1f))); }
    }
    private static float way(float a, float b, float c, float u) { return (1 - u) * (1 - u) * a + 2 * u * (1 - u) * b + u * u * c; }
    /** A small feather that sails down: a real one, the breast feather of the sheet. */
    private static void down(MagicMesh m, float x, float y, float z, float half, float turned, float on) {
        if (on <= 0.05f) return;
        float c = cos(turned) * half * on, s = sin(turned) * half * on, h = half * 1.9f * on; int o = 0x96FFFFFF;
        m.node(x - c, y - s * 0.4f - h, z - s, 80.2f / 256, 127.8f / 256, o); m.node(x + c, y + s * 0.4f - h, z + s, 95.8f / 256, 127.8f / 256, o); m.node(x - c, y - s * 0.4f + h, z - s + h * 0.3f, 80.2f / 256, 96.2f / 256, o); m.node(x + c, y + s * 0.4f + h, z + s + h * 0.3f, 95.8f / 256, 96.2f / 256, o); m.net(KIT, false, 2);
    }
    /** Straight after the arrow a slab of blue sky in a gold frame hangs over the spot. It sags, its middle tears open in four flaps, and a broad shaft of day stands on the ground, with drops of blue sky-glass falling round it. */
    private static void ground(MagicMesh m, float t) {
        float in = spring((t - 11) / 9), hit = t - 30, out = smooth((t - 50) / 9), high = 7.4f + 2.2f * out + 5 * (1 - smooth((t - 11) / 8)), size = 1.18f * in * (1 - out); if (t <= 11) return;
        turn(0.35f, 0.40f, 0); float strain = t > 24 && t < 30 ? 0.05f * sin(t * 4.1f) : 0; sag = (1.5f * smooth((t - 18) / 9) - 0.8f * smooth(hit / 5)) + strain; torn = 1.45f * ease((t - 27) / 5) + 0.06f * sin(t * 0.3f) * smooth(hit / 5); hot = 0.12f * smooth(hit / 3) * (1 - out); light = CREAM; show(m, PiercerBModels.SKYSLAB, 0, high, D, size);
        float on = smooth((t - 28) / 2.5f) * (1 - smooth((t - 45) / 11)), top = high - 0.9f; if (t < 27) { m.halo(0, high - sag * 1.2f, D, -0.4f, 2.6f, alpha(GOLD, 0.45f * smooth((t - 20) / 6))); return; }
        for (int k = 0; k < 3; k++) {                                            // the shaft: amber skin, golden body, bright heart
            turn(0.25f * k + t * 0.012f * (k - 1), 0, 0); tall = top; wide = deep = (k == 0 ? 5.0f : k == 1 ? 3.9f : 2.5f) * (0.55f + 0.45f * ease(hit / 4 + 0.4f)); glass = alpha(k == 0 ? 0xFFE8A030 : k == 1 ? 0xFFFFC850 : 0xFFFFEFB8, on * (k == 0 ? 0.15f : k == 1 ? 0.27f : 0.42f)); show(m, PiercerBModels.SHAFT, 0, 0.05f, D, 1);
        }
        float pool = 7.6f * ease(hit / 6); m.sign(SOFT, true, 0, 0.09f, D, 0, 1, 0, pool, 0, alpha(GOLD, 0.95f * on)); m.sign(SOFT, true, 0, 0.12f, D, 0, 1, 0, pool * 0.6f, 0, alpha(CREAM, 0.8f * on));
        for (int i = 0, n = m.some(18, 9); i < n; i++) { float u = frac(t * 0.03f + rnd(i, 45)), a = i * 2.4f, r = 3.6f * (float) Math.sqrt(rnd(i, 46)) * (1 - 0.45f * u); m.sprite(SPARK, true, cos(a) * r, 0.3f + (top - 0.5f) * (1 - u), D + (sin(a) * r), 0.26f, i, alpha(CREAM, on * sin(PI * u))); }
        flash(m, 0, 1.4f, D, 3.4f, hit / 7, GOLD, CREAM); dust(m, m.some(13, 7), 41, 0, D, 2.2f, 4.8f, 0.95f, hit / 22, 0xFFFFE9B8, 0xFFB08A48);
        for (int i = 0, n = m.some(16, 8); i < n; i++) {                        // the drops of sky
            float from = 28 + 0.92f * i, e = (t - from) / 8.5f, a = i * 2.39996f, r = 1.0f + 5.2f * rnd(i, 44), x = cos(a) * r, z = sin(a) * r; if (e <= 0) continue;
            if (e < 1) { float y = mix(high - 0.6f, 0.35f, e * e); turn(a, 0.15f * sin(t * 0.6f + i), 0); tall = 1.15f; show(m, PiercerBModels.DROP, mix(cos(a) * Math.min(r, 1.8f), x, e), y, D + mix(sin(a) * Math.min(r, 1.8f), z, e), 1.35f * (1 - out)); }
            else { float f = (t - from - 8.5f) / 9; sparks(m, 5, 60 + i, x, 0.2f, D + z, 0, 0.6f, 0, 1.3f, f, DEEP, 0xFF9AD0FF); flash(m, x, 0.3f, D + z, 0.7f, f * 1.8f, SKYB, PALE); }
        }
    }
    /** A tall lance with an eagle on top is caught out of the light and driven into the ground; its long red and white banner opens with a crack and streams, and red bands of the same cloth lay themselves round the arms of everyone on their side. */
    private static final float[] ALLIES = {-2.4f, 0, 1.6f, 2.9f, 0, 1.2f, -1.7f, 0, -2.2f, 2.0f, 0, -2.4f};
    private static void banner(MagicMesh m, float t) {
        if (t <= 0 || t >= 62) return;
        float in = ease((t - 2) / 8), drop = smooth((t - 14) / 4), hit = t - 18, out = smooth((t - 50) / 11), x = 0.52f, z = mix(0.26f, 0.80f, drop), y = 1.25f * (1 - drop * drop) + 0.45f * smooth((t - 5) / 6) * (1 - drop) - 0.2f * drop, ring = hit > 0 ? 0.05f * sin(hit * 2.6f) * (float) Math.exp(-hit * 0.25f) : 0;
        if (t < 2) return;
        turn(0, -ring, ring); light = CREAM; hot = Math.max(1 - in, 0.9f * out); tall = in; show(m, PiercerBModels.STANDARD, x, y, z, 1 - 0.85f * out * out); float top = y + 4.25f * in * (1 - 0.85f * out * out);
        m.halo(x, y + 6.4f * in, z, 1, 1.8f, alpha(GOLD, 0.5f * in * (1 - out)));
        if (t < 11) for (int i = 0, n = m.some(12, 6); i < n; i++) { float u = frac(t * 0.11f + rnd(i, 3)), a = i * 2.4f; m.streak(SPARK, true, x + cos(a) * 1.4f * (1 - u), y + 7 * rnd(i, 4), z + sin(a) * 1.4f * (1 - u), -cos(a) * 0.4f, 0, -sin(a) * 0.4f, 0.12f, alpha(GOLD, 0), alpha(CREAM, sin(PI * u))); }
        // the cloth on its waving line: rolled up at the shaft, then open
        float open = 0.05f + 0.95f * spring((t - 17) / 7), whip = hit > 0 ? 1.1f * (float) Math.exp(-hit * 0.16f) : 0; turn(0, 0, 0); bent = true; span = 4.6f;
        if (in > 0.5f && out < 0.97f) {
            float L = 4.6f * open, px = 0, pz = 0;
            for (int i = 0; i <= N; i++) { float s = (float) i / N, g = s * s * 0.3f + s * 0.7f, a = (0.75f + 0.5f * whip) * g * cos(7.0f * s - t * 0.42f) + (1 - Math.min(1, open)) * 9 * s, k = 1 - 0.14f * g; lay(i, px, -0.55f * s * s * open + 0.10f * sin(6 * s - t * 0.4f) * s, pz, cos(a), 0, sin(a), -sin(a), 0, cos(a)); px += cos(a) * L / N * k; pz += sin(a) * L / N * k; }
            hot = 0.9f * out; light = CREAM; show(m, PiercerBModels.BANNERCLOTH, x + 0.06f, top, z, 1.2f * (1 - 0.85f * out * out));
        }
        if (hit > 0) { dust(m, m.some(12, 7), 51, x, z, 0.4f, 3.6f, 0.65f, hit / 18, DUST, EARTH); flash(m, x, 0.3f, z, 1.6f, hit / 6, GOLD, CREAM); sparks(m, m.some(12, 6), 5, x, 0.2f, z, 0, 0.7f, 0, 2.4f, hit / 14, OLD, CREAM); flash(m, x + 3.6f, top, z, 1.4f, (hit - 3) / 4, RED, CREAM); }
        // one band for every ally, and one for the archer: out of the banner, down, round the arm
        int n = m.places < 0 ? 4 : Math.min(4, m.places); float[] who = m.places < 0 ? ALLIES : m.place;
        for (int i = 0; i <= n; i++) {
            float X = i == n ? 0 : who[i * 3], Y = i == n || m.places < 0 ? 0 : who[i * 3 + 1], Z = i == n ? 0 : who[i * 3 + 2], e = (hit - 1.5f - 0.7f * i) / 9, wrap = smooth((e - 0.55f) / 0.45f), fade = 1 - smooth((t - 51 - i) / 7); if (e <= 0 || fade <= 0.02f) continue;
            float ax = X + 0.38f, az = Z, sx0 = x + 3.0f, sz0 = z + 0.2f, u1 = Math.min(1, e * 1.35f);
            if (e < 1.15f) { for (int k = 0; k <= 12; k++) { float s = clamp(mix(Math.max(0, u1 - 0.45f + 0.5f * wrap), u1, k / 12f)), h = 0.13f; float wx = way(sx0, (sx0 + ax) / 2, ax, s) + 0.25f * sin(s * 9 - t * 0.5f) * (1 - s), wy = way(top, top + 1.2f, Y + 1.35f, s), wz = way(sz0, (sz0 + az) / 2 + 0.8f, az, s); band(m, wx, wy, wz, 0, h, 0, k * 0.5f, fade); } m.net(KIT, false, 2); }
            if (wrap > 0) {
                int c = 26; for (int k = 0; k <= c; k++) { float s = k / (float) c * wrap, a = s * 2.6f * TAU + 0.8f, R = 0.215f + 0.010f * sin(a * 3); band(m, ax + cos(a) * R, Y + 1.42f - 0.50f * s, az + sin(a) * R, 0, 0.085f, 0, k * 0.32f, fade); } m.net(KIT, false, 2);
                for (int q = 0; q < 2; q++) { for (int k = 0; k <= 6; k++) { float s = k / 6f, l = 0.75f * wrap; band(m, ax + 0.20f + 0.35f * s * l + 0.10f * sin(s * 5 - t * 0.5f + q) * s, Y + 1.40f - s * l * (0.55f + 0.35f * q), az - 0.10f - 0.55f * s * l + 0.12f * cos(s * 6 - t * 0.45f + q * 2) * s, 0.05f, 0.075f * (1 - 0.25f * s), 0, k * 0.4f, fade); } m.net(KIT, false, 2); }
                float glow = span(t, 26, 30, 38, 50); m.halo(X, Y + 1.0f, Z, 0.5f, 1.5f, alpha(RED, 0.42f * glow)); flash(m, ax, Y + 1.2f, az, 0.9f, (e - 0.95f) * 2.2f, RED, CREAM);
                for (int k = 0; k < 4; k++) { float u = frac(t * 0.05f + rnd(k, i + 7)); m.streak(SPARK, true, X + 0.6f * cos(k * 1.7f + i), Y + 0.2f + 2.1f * u, Z + 0.6f * sin(k * 1.7f + i), 0, 0.35f, 0, 0.10f, alpha(RED, 0), alpha(GOLD, glow * sin(PI * u))); }
            }
        }
    }
    /** A knot of a cloth band: the red of the banner with its gold edge. */
    private static void band(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float v, float on) {
        float u0 = BAND[0], u1 = BAND[0] + BAND[2], w0 = BAND[1] + BAND[3] * (0.1f + 0.8f * Math.abs(frac(v * 0.5f) * 2 - 1)); int a = Math.max(3, (int) (255 * on)) << 24;
        m.node(x - dx, y - dy, z - dz, u0, w0, a | 0xE8D8D8); m.node(x + dx, y + dy, z + dz, u1, w0, a | 0xFFFFFF);
    }
    private static final float[] BAND = {0.0375f, 0.50469f, 0.20625f, 0.04875f};
    /** The first arrow tears a round hole in the air and leaves its curled gold edges hanging. The needle, as long as two men, goes exactly through it and through everyone behind; the red thread in its eye follows in loops and is pulled tight into a row of stitches. */
    private static void needle(MagicMesh m, float t) {
        if (t <= 0 || t >= 48) return;
        final float X = 0.41f, Y = 1.47f, RZ = 7.5f, END = 23.5f; float e1 = (t - 13) / 5, e2 = (t - 19) / 3, out = smooth((t - 36) / 11);
        if (e1 > 0 && e1 < 1.8f) { float z = mix(1.2f, END, Math.min(1, e1)); beam(m, X, Y, Math.max(1, z - 9 * (1 - Math.max(0, e1 - 1))), X, Y, z, 0.17f, OLD, GOLD, CREAM, 1 - smooth((e1 - 0.9f) / 0.8f)); if (e1 < 1) { along(0, 0, 1, t); show(m, PiercerBModels.SPEAR, X, Y, z - 1, 0.8f); } }
        flash(m, X, Y, 1.4f, 1.0f, (t - 13) / 5, GOLD, CREAM); flash(m, X, Y, END, 1.6f, (t - 18) / 6, GOLD, CREAM);
        // the torn air
        float torn1 = t - 14.2f, open = spring(torn1 / 4) * (1 - out), jump = t > 20 ? 0.35f * (float) Math.exp(-(t - 20) * 0.35f) : 0;
        if (torn1 > 0 && open > 0.02f) {
            float R = (1.15f + jump) * open; m.sprite(SOFT, false, X, Y, RZ, R * 1.15f, 0, alpha(0xFF0C1C48, 0.85f * open)); m.sprite(SPARK, true, X, Y, RZ, R * 0.55f * (1 - 0.6f * smooth((t - 20) / 3)), t * 0.05f, alpha(PALE, 0.8f * open));
            for (int k = 0; k < 2; k++) { m.ring(0.55f, R * 0.35f, alpha(DEEP, 0)); m.ring(0.16f, R * 0.80f, alpha(k == 0 ? DEEP : SKYB, 0.85f * open)); m.ring(0, R, alpha(k == 0 ? 0xFF2F6CC0 : CREAM, 0.95f * open)); m.ring(-0.10f, R * 1.22f, alpha(k == 0 ? SKYB : GOLD, 0.55f * open)); m.ring(-0.30f, R * 1.75f, alpha(SKYB, 0)); m.turned(k == 0 ? SOFT : FLAME, k == 1, X, Y, RZ, 0, 0, 1, 26, k == 0 ? 0 : 4, k == 0 ? 0 : 0.7f, k == 0 ? 0.5f : -t * 0.05f, k == 0 ? 0.5f : t * 0.03f, k == 0 ? 0 : 0.35f, EVEN); }
            for (int k = 0; k < 3; k++) { for (int i = 0; i <= 32; i++) { float a = TAU * i / 32, r = R * (1 + 0.045f * sin(5 * a + t * 0.4f) + 0.03f * sin(9 * a - t * 0.6f)); m.point(X + cos(a) * r, Y + sin(a) * r, RZ - 0.03f * k, k == 0 ? 0.24f : k == 1 ? 0.12f : 0.045f, alpha(k == 0 ? OLD : k == 1 ? GOLD : WHITE, open * (k == 0 ? 0.6f : 1))); } m.ribbon(SOFT, k > 0, 0, 0.5f); }      // its edge: one burning line
            for (int i = 0, n = m.some(12, 7); i < n; i++) { float u = frac(t * 0.05f + rnd(i, 4)), a0 = i * 2.4f, on = sin(PI * u) * open; for (int j = 0; j < 5; j++) { float q = u - 0.05f * j, a = a0 + 2.2f * q, r = R * (2.3f - 1.4f * q); m.point(X + cos(a) * r, Y + sin(a) * r, RZ - 0.45f * (1 - q), 0.07f * (1 - j / 5f), alpha(i % 3 == 0 ? CREAM : 0xFFBFE2FF, on * (1 - j / 4f))); } m.ribbon(SOFT, true, 0, 0.5f); }      // the air runs into it
            flash(m, X, Y, RZ, 1.7f, torn1 / 5, GOLD, CREAM); flash(m, X, Y, RZ, 2.0f, (t - 19.8f) / 5, RED, CREAM); sparks(m, m.some(14, 7), 9, X, Y, RZ, 0, 0.1f, 0.9f, 2.6f, (t - 20) / 14, OLD, CREAM);
        }
        // the needle: laid on the string, flown, standing still at the end of the line
        float nz = t < 19 ? 0.95f : mix(1.4f, END, clamp(e2)), size = 1.35f * smooth((t - 15) / 3) * (1 - out); if (t > 15) { if (t < 19) size *= 0.62f; along(0, 0, 1, e2 > 0 && e2 < 1 ? t : 0); hot = e2 > 0 ? 0.45f * (float) Math.exp(-Math.max(0, e2 - 1) * 0.8f) : 0; float q = e2 > 1 ? 0.05f * sin(t * 3) * (float) Math.exp(-(e2 - 1) * 0.8f) : 0; ux += q; show(m, PiercerBModels2.NEEDLE, X, Y, nz, size); }
        if (e2 > 0 && e2 < 3) { float on = 1 - smooth((e2 - 1) / 2); for (int k = 0; k < 2; k++) { m.ring(0, 0.03f, alpha(PALE, 0)); m.ring(3.5f, 0.55f, alpha(k == 0 ? SHADE : WHITE, 0.35f * on)); m.ring(6.5f, 0.20f, alpha(WHITE, 0.8f * on)); m.turned(k == 0 ? SMOKE : RIBBON, k == 1, X, Y, nz - 4.6f, 0, 0, 1, 10, 3, 1, -t * 0.2f, t * 0.4f, 0.2f, EVEN); } }
        // the thread: in slack loops behind the needle, then tight, in stitches
        float eye = nz - 1.0f * size, tight = smooth((t - 22) / 6), amp = t < 19 ? 0.10f : 0.75f * (1 - tight) + 0.03f; if (t < 16) return;
        float on = 1 - out, back = 0.95f;
        for (int k = 0; k < 3; k++) { int n = 44; for (int i = 0; i <= n; i++) { float s = i / (float) n, z = mix(back, eye, s), h = amp * sin(PI * Math.min(1, s * 1.02f)); m.point(X + h * cos(z * 1.15f + t * 0.35f), Y + h * 0.8f * sin(z * 1.15f + t * 0.35f), z, k == 0 ? 0.21f : k == 1 ? 0.14f : 0.045f, alpha(k == 0 ? WINE : k == 1 ? RED : 0xFFFFB0A0, on * (k == 0 ? 0.95f : 1))); } m.ribbon(SOFT, k == 2, 0, 0.5f); }
        for (int i = 0; i < 11; i++) {                                         // the stitches: short loops that close round the line
            float z = 3.2f + 1.75f * i, e = (t - 22.5f - 0.35f * i) / 5; if (e <= 0) continue; float shut = 1.5f - 1.0f * ease(e), r = 0.62f * shut;
            for (int k = 0; k < 2; k++) { for (int j = 0; j <= 12; j++) { float a = TAU * j / 12; m.point(X + cos(a) * r * 0.9f, Y + sin(a) * r, z + 0.42f * cos(a) * shut, k == 0 ? 0.17f : 0.10f, alpha(k == 0 ? WINE : 0xFFF0485A, on * smooth(e * 4))); } m.ribbon(SOFT, k == 2, 0, 0.5f); }
        }
        float pull = (t - 27) / 6; if (pull > 0 && pull < 1) { float z = mix(eye, back, pull); m.light(X, Y, z, 0.8f, RED, 1 - pull); }
    }
    /** A sigil writes itself high over the place; out of it stands the round window of heaven. The arrow strikes its middle: it cracks from the sun outwards, light by light, and thick slabs of blue and golden glass with clouds in them turn slowly down, stand in the ground and burst. */
    private static void panes(MagicMesh m, float t) {
        if (t <= 0 || t >= 70) return;
        final float H = 9.6f, S = 5.0f, NY = -0.62f, NZ = -0.785f; float out = smooth((t - 58) / 11);
        float drawn = smooth((t - 1) / 13), gone = smooth((t - 16) / 8); if (gone < 1) { m.sigil(SIGN_PIERCERB, 0, H, D, 0, NY, NZ, S * 1.25f, t * 0.03f, 0.35f, drawn, gone, 0xFFE8A028, 0xFFFFE8A8); m.halo(0, H, D, 0.8f, S * 1.1f, alpha(SKYB, 0.28f * drawn * (1 - gone))); }
        float in = smooth((t - 10) / 8);
        if (t > 9) for (int i = 0; i < 18; i++) {                               // the window, one light after the other
            float from = i == 17 ? 19 : i >= 9 ? 20.5f + 0.5f * ((i * 3) % 8) : i > 0 ? 25 + 0.9f * ((i * 5) % 8) : 33, f = Math.max(0, t - from), a = i == 0 || i == 17 ? 0 : (45 * (i - 1) % 360 + 22.5f) * PI / 180, r = i == 0 || i == 17 ? 0 : i >= 9 ? 0.46f : 0.8f; if (f > 16) continue;
            float k = i == 0 ? 1 - smooth(f / 12) : 1 - smooth((f - 4) / 11), jig = t > 19 && f == 0 ? 0.05f * sin(t * 5 + i * 2) : 0, g = 0.030f * f * f, push = 0.12f * f; if (in * k < 0.02f) continue;
            along(0, NY, NZ, 0); float dx = sx * cos(a) + ux * sin(a), dy = sy * cos(a) + uy * sin(a), dz = sz * cos(a) + uz * sin(a); hot = (1 - in) + (t > 19 && t < 22 ? 0.4f : 0); light = CREAM;
            if (i > 0 && f > 0) { float c = S * k, mx = d3(PiercerBModels.WINDOW, i, 0) * c, my = d3(PiercerBModels.WINDOW, i, 1) * c, wob = 0.05f * f * (i % 2 == 0 ? 1 : -1), ox = sx * mx + ux * my, oy = sy * mx + uy * my, oz = sz * mx + uz * my; float hx = dx * r * S, hy = dy * r * S, hz = dz * r * S; along(0, NY + 0.02f * f, NZ, wob); hot = 0; float X = sx * mx + ux * my, Yy = sy * mx + uy * my, Zz = sz * mx + uz * my; show(m, PiercerBModels.WINDOW, hx + dx * push - X, H + hy - g - Yy, D + (hz + dz * push - Zz), c, i); }
            else show(m, PiercerBModels.WINDOW, dx * jig, H + dy * jig - (i == 0 ? 0 : g), D + dz * jig, S * (0.8f + 0.2f * in) * k, i);
        }
        float hit = t - 19; if (hit > 0 && hit < 15) { along(0, NY, NZ, 0); for (int i = 0; i < 9; i++) { float a = TAU * (i + 0.4f * rnd(i, 3)) / 9, l = S * Math.min(1, hit / 6), on = 1 - smooth((hit - 6) / 8); for (int k = 0; k < 2; k++) { for (int j = 0; j <= 5; j++) { float s = j / 5f * l, b = a + 0.10f * sin(j * 2.3f + i * 1.7f); m.point((sx * cos(b) + ux * sin(b)) * s + fx * 0.45f, H + (sy * cos(b) + uy * sin(b)) * s + fy * 0.45f, D + ((sz * cos(b) + uz * sin(b)) * s + fz * 0.45f), (k == 0 ? 0.20f : 0.09f) * (1 - 0.7f * j / 5f), alpha(k == 0 ? DEEP : WHITE, on * (k == 0 ? 0.8f : 1))); } m.ribbon(SOFT, k == 1, 0, 0.5f); } } }
        flash(m, 0, H + NY * 0.5f, D + NZ * 0.5f, 3.2f, hit / 6, GOLD, CREAM); sparks(m, m.some(16, 8), 13, 0, H - 0.5f, D + (-0.5f), 0, -0.6f, -0.3f, 4.2f, hit / 18, SKYB, WHITE);
        for (int i = 0, n = m.some(15, 9); i < n; i++) {                        // the panes
            float land = 30 + 18f * i / (n - 1), from = land - 11.5f, e = (t - from) / 11.5f, a = i * 2.39996f + 0.6f, r = 9.2f * (float) Math.sqrt((((i * 7) % n) + 0.5f) / n), x = cos(a) * r, z = Math.max(-5.2f, sin(a) * r), k = 0.95f + 0.45f * rnd(i, 21); if (e <= 0) continue;
            float yaw = PI + 0.9f * (rnd(i, 22) - 0.5f) * 2, lean = 0.32f * (rnd(i, 23) - 0.5f) * 2, dwell = t - land, burst = dwell - 7 - 2 * rnd(i, 24);
            if (e < 1) { float y = mix(H - 0.8f, 1.15f * k, e * e * 0.75f + e * 0.25f), q = Math.min(1, e * 1.0f); turn(yaw + 2.4f * (1 - e), 1.9f * (1 - e) * (i % 2 == 0 ? 1 : -1), lean + 1.6f * (1 - e)); show(m, pane(i), mix(x * 0.38f, x, q), y, D + mix(z * 0.38f, z, q), k * smooth(e * 5)); if (e > 0.45f) for (int c = 0; c < 2; c++) { m.point(x * (0.38f + 0.62f * (e - 0.28f)), y + 4.4f * e, D + (z * (0.38f + 0.62f * (e - 0.28f))), 0.15f, alpha(PALE, 0)); m.point(x * (0.38f + 0.62f * e), y + 0.8f, D + (z * (0.38f + 0.62f * e)), c == 0 ? 0.75f : 0.4f, alpha(c == 0 ? SKYB : WHITE, 0.5f * e)); m.ribbon(STREAK, true, 1, 0); } }
            else if (burst < 0) { float q = 0.10f * sin(dwell * 2.6f) * (float) Math.exp(-dwell * 0.5f); turn(yaw, 0.06f, lean + q); hot = 0.35f * smooth((burst + 2.5f) / 2.5f); light = WHITE; show(m, pane(i), x, 1.15f * k, D + z, k); }
            else if (burst < 11) { for (int j = 0; j < 6; j++) { float b = j * 1.05f + i, o = ease(burst / 11), v = 1.6f + 1.2f * rnd(j, i), y = 0.7f + 0.55f * j * k * 0.7f + (1.4f * rnd(j, i + 3)) * o - 0.034f * burst * burst; turn(b + burst * 0.35f, burst * 0.4f + j, burst * 0.3f); show(m, PiercerBModels.SPLINTER, x + cos(b) * v * o, Math.max(0.08f, y), D + (z + sin(b) * v * o), 1.35f * k * (1 - smooth((burst - 5) / 6))); } sparks(m, 6, i + 30, x, 1.4f, D + z, 0, 0.4f, 0, 2.1f, burst / 11, i % 3 == 1 ? OLD : SKYB, WHITE); flash(m, x, 1.4f * k, D + z, 1.7f, burst / 5, i % 3 == 1 ? GOLD : SKYB, WHITE); }
            if (dwell > 0 && dwell < 11) for (int j = 0; j < 3; j++) { float b = j * 2.1f + i, o = ease(dwell / 11); puff(m, x + cos(b) * 1.5f * o, 0.3f + 0.35f * o, D + (z + sin(b) * 1.5f * o), 0.4f + 0.5f * o, b, DUST, EARTH, 1 - smooth(dwell / 11)); }
        }
    }
    /** The middle of a part, in the thing's own measure. */
    private static float d3(Props.Model d, int part, int axis) { return d.mid[part * 4 + axis]; }
    /** The arrow tears the sky open: its edges, thick and gold where they broke, roll back and hang down, and behind them is deep night with one star. Everything loose is drawn up into it in long bands, until the edges snap shut. */
    private static void hole(MagicMesh m, float t) {
        if (t <= 12 || t >= 74) return;
        final float H = 9.2f, R = 4.35f; float in = ease((t - 13) / 5), curl = spring((t - 15) / 11) * (1 - smooth((t - 57) / 3.5f)), gone = smooth((t - 62) / 9), size = 0.95f * in * (1 - gone), pull = smooth((t - 24) / 6) * (1 - smooth((t - 56) / 5)), hit = t - 28; if (size < 0.01f) return;
        float rim = R * in * (1 - gone); final float NY = -0.80f, NZ = -0.60f;                      // it looks down at the field and a little back to the archer
        along(0, NY, NZ, 0); float ax = sx, ay = sy, az = sz, bx = ux, by = uy, bz = uz, nx = fx, ny = fy, nz = fz;
        if (curl > 0.02f) {
            for (int k = -1; k < 2; k += 2) { turn(0, 0, 0); tall = 0.30f; sx = ax; sy = ay; sz = az; ux = -k * nx; uy = -k * ny; uz = -k * nz; fx = k * bx; fy = k * by; fz = k * bz; show(m, PiercerBModels.NIGHTBOWL, 0, H, D, rim * 1.02f * smooth(curl * 5)); }
            float s = smooth(curl * 1.6f - 0.5f); m.sprite(SOFT, true, nx * 0.3f, H + ny * 0.3f, D + nz * 0.3f, 1.5f * s, 0, alpha(0xFF9AB8FF, 0.75f * s)); for (int k = 0; k < 2; k++) m.sign(SPARK, true, nx * 0.25f, H + ny * 0.25f, D + nz * 0.25f, nx, ny, nz, (k == 0 ? 3.1f : 1.9f) * (1 + 0.12f * sin(t * 0.7f)) * s, 0.3f + 0.78f * k, alpha(k == 0 ? 0xFFBFD4FF : WHITE, s));
        }
        for (int i = 0; i < 10; i++) {                                         // the edges: shut they meet in the middle, open they are rolled back over the rim, each a little differently
            float a = TAU * i / 10, w0 = 0.85f + 0.3f * rnd(i, 3), k = curl, c = cos(a), q = sin(a), ox = ax * c + bx * q, oy = ay * c + by * q, oz = az * c + bz * q, live = 0.10f * sin(t * 0.35f + i * 1.7f) * curl; turn(0, 0, 0);
            curve(3.5f, 0, 0, 0, -1.7f * k, -(2.9f * w0 + live) * k, -(4.2f * w0 + live) * k, 0, 0, 1, 0, 0, 1); sx = -ox; sy = -oy; sz = -oz; ux = -nx; uy = -ny; uz = -nz; fx = sy * uz - sz * uy; fy = sz * ux - sx * uz; fz = sx * uy - sy * ux; show(m, PiercerBModels.FLAP, ox * rim, H + oy * rim, D + oz * rim, size * (0.8f + 0.35f * rnd(i, 4)));
        }
        flash(m, 0, H - 0.4f, D, 3.4f, (t - 13) / 7, GOLD, CREAM); flash(m, 0, H - 0.4f, D, 4.2f, (t - 60) / 7, GOLD, WHITE); sparks(m, m.some(16, 8), 71, 0, H - 0.5f, D, 0, -0.7f, 0, 4.4f, (t - 60) / 13, OLD, CREAM);
        for (int i = 0, n = m.some(15, 8); i < n && pull > 0; i++) {            // the bands of wind, from the ground at the edge up into the night
            float a = TAU * (i + 0.5f * rnd(i, 31)) / n + 0.1f, out = 7.4f + 2.6f * rnd(i, 32), run = frac(t * 0.036f + rnd(i, 33)) * 1.5f, l = 0.58f + 0.2f * rnd(i, 34); int body = i % 3 == 0 ? EARTH : i % 3 == 1 ? 0xFF7F9FCC : 0xFFB8AE94;
            for (int k = 0; k < 2; k++) { for (int j = 0; j <= 10; j++) { float s = clamp(run - l * (1 - j / 10f)), u = 1 - s, r = out * u * u + 0.5f, b = a + 1.25f * s, on = pull * smooth(j / 3.5f) * smooth((10 - j) / 3f) * smooth(s * 8) * (1 - smooth((s - 0.9f) * 10)); m.point(cos(b) * r, 0.45f + (H - 0.6f) * s * s, D + (sin(b) * r), (k == 0 ? 1.0f : 0.42f) * (0.5f + 0.5f * u + 0.3f * sin(PI * j / 10f)), alpha(k == 0 ? body : 0xFFEDEFF4, on * (k == 0 ? 0.95f : 0.42f))); } m.ribbon(RIBBON, k == 1, 1.4f, -t * 0.09f + i); }
        }
        for (int i = 0, n = m.some(26, 12); i < n; i++) {                       // turf and stones, one after another
            float from = 22 + 1.0f * i, e = (t - from) / 15; if (e <= 0 || e >= 1 || from > 47) continue; float a = i * 2.39996f, out = 3.5f + 6 * rnd(i, 41), lift = e * e, r = out * (1 - smooth(e * 1.15f)) + 0.5f, b = a + 0.9f * e, s = (0.75f + 0.8f * rnd(i, 42)) * (1 - smooth((e - 0.78f) / 0.22f)); turn(a + t * 0.22f, t * 0.17f + i, t * 0.13f); if (t > 58) s *= 1 - smooth((t - 58) / 3);
            show(m, i % 5 < 3 ? PiercerBModels.CLOD : PiercerBModels.STONE, cos(b) * r, 0.25f + (H + 1.0f) * lift, D + sin(b) * r, s * 1.5f); if (e < 0.35f) puff(m, cos(a) * out, 0.3f, D + sin(a) * out, 0.6f + e, i, DUST, EARTH, 1 - e / 0.35f);
        }
        for (int i = 0, n = m.some(26, 12); i < n && pull > 0; i++) { float u = frac(t * 0.05f + rnd(i, 51)), a = i * 2.4f + 1.1f * u, r = (4 + 5.5f * rnd(i, 52)) * (1 - u) * (1 - u) + 0.6f, y = 0.2f + H * u * u, on = pull * smooth(u * 6) * (1 - smooth((u - 0.8f) * 5)); m.streak(LEAF, false, cos(a) * r, y, D + sin(a) * r, -cos(a) * 0.30f * (1 - u) - 0.15f * sin(a), 0.15f + 0.45f * u, -sin(a) * 0.30f * (1 - u) + 0.15f * cos(a), 0.09f, alpha(0xFF2F6A18, on), alpha(0xFF9CD048, on)); }
        if (hit > 0) for (int i = 0, n = m.some(12, 6); i < n; i++) { float u = frac(hit * 0.06f + rnd(i, 61)), a = i * 2.4f, r = 10 * (1 - u) + 0.8f; puff(m, cos(a) * r, 0.4f + 1.2f * u * u, D + sin(a) * r, 0.6f + 0.6f * u, i + t * 0.05f, DUST, EARTH, 0.85f * pull * sin(PI * u)); }
    }
    /** Two barred eagle wings, each longer than a house is wide, rise behind the group, bend forward over it and set their tips on the ground, like a tent with the sun inside. At the end they open once, hard, and the wind of it throws the foes; then they fall apart into feathers. */
    private static void mantle(MagicMesh m, float t) {
        if (t <= 0 || t >= 76) return;
        float in = ease((t - 0.5f) / 9), fold = smooth((t - 10) / 8), beat = smooth((t - 52) / 4.5f), out = clamp((t - 59) / 14), breath = 0.03f * sin(t * 0.22f) * fold * (1 - beat), f = fold * (1 - beat), wind = smooth((t - 47) / 5) * (1 - beat), hit = t - 18, S = 1.5f * in; if (out >= 1) return;
        for (int s = -1; s < 2; s += 2) {
            turn(0, 0, 0); mirror = s; moult = out; light = CREAM; hot = 0.35f * (1 - in) + 0.25f * out; floor = 0.04f;
            float over = 0.12f * wind;
            curve(7.2f, mix(-0.35f, -0.30f, f) - 0.3f * beat, mix(0.0f, 1.25f, f) - 0.35f * beat, mix(0.15f, 2.75f, f) - 0.5f * beat, mix(0.85f, 0.30f, f) + breath + over, mix(0.45f, -0.22f, f) + breath + over, mix(0.1f, -0.85f, f) - 0.2f * beat, 0.1f * f, 1, 0.25f - 0.6f * f, 0, 1, 0.3f - 0.2f * f);
            show(m, PiercerBModels.BARWING, s * 0.55f, mix(3.2f, 4.15f, in) - 0.75f * f, -2.2f, S);
        }
        float sun = f * smooth((t - 14) / 6);                                   // the sunlight they keep in
        m.halo(0, 3.1f, -0.6f, 0.4f, 3.4f, alpha(GOLD, 0.42f * sun)); m.sign(SOFT, true, 0, 0.07f, 0, 0, 1, 0, 5.2f * sun, 0, alpha(GOLD, 0.95f * sun)); m.sign(SOFT, true, 0, 0.10f, 0, 0, 1, 0, 3.0f * sun, 0, alpha(CREAM, 0.7f * sun));
        for (int i = 0, n = m.some(18, 9); i < n && sun > 0; i++) { float u = frac(t * 0.018f + rnd(i, 3)), a = i * 2.4f, r = 0.8f + 2.2f * rnd(i, 4); m.sprite(SPARK, true, cos(a) * r, 0.3f + 3.4f * u, sin(a) * r, 0.16f, 0, alpha(CREAM, sun * sin(PI * u))); }
        if (hit > 0) { dust(m, m.some(14, 8), 81, 0, 0.6f, 3.0f, 2.8f, 0.7f, hit / 17, DUST, EARTH); flash(m, 0, 3.4f, -1.0f, 2.0f, hit / 6, GOLD, CREAM); }
        float b = t - 54; if (b > 0) {                                          // the beat: long gusts straight out, low
            dust(m, m.some(16, 9), 83, 0, 0, 1.6f, 6.2f, 1.0f, b / 18, DUST, EARTH);
            float e = b / 13; if (e < 1) for (int i = 0, n = m.some(20, 10); i < n; i++) { float a = TAU * (i + 0.5f * rnd(i, 85)) / n, o = ease(e), r1 = 1.6f + 6.2f * o, r0 = Math.max(1.2f, r1 - 3.4f * sin(PI * Math.min(1, e + 0.15f))), y = 0.5f + 1.6f * rnd(i, 86), on = 1 - smooth((e - 0.4f) / 0.6f); for (int k = 0; k < 2; k++) { for (int j = 0; j <= 5; j++) { float s = j / 5f, r = mix(r0, r1, s), c = a + 0.10f * sin(s * 3 + i); m.point(cos(c) * r, y + 0.25f * s * s, sin(c) * r, (k == 0 ? 0.42f : 0.24f) * sin(PI * (0.1f + 0.85f * s)), alpha(k == 0 ? EARTH : 0xFFE8E2D0, on * sin(PI * (0.05f + 0.9f * s)) * (k == 0 ? 0.7f : 0.45f))); } m.ribbon(k == 0 ? SMOKE : RIBBON, k == 1, 1, t * 0.05f); } }
        }
        for (int i = 0, n = m.some(22, 10); i < n; i++) { float e = (t - 56 - 0.45f * i) / 17; if (e <= 0 || e >= 1) continue; float a = i * 2.4f, r = 1.8f + 4.2f * rnd(i, 87) + e; down(m, cos(a) * r + 0.4f * sin(e * 7 + i), (1.5f + 4.2f * rnd(i, 88)) * (1 - 0.8f * e), sin(a) * r, 0.24f, i + 0.8f * sin(e * 6 + i), sin(PI * Math.min(1, e * 1.3f + 0.1f))); }
    }
    /** The golden eagle comes in from behind, high, a burning sun in its feet; it stalls over the archer with beating wings and lets go. The sun falls, bursts, and its fire rolls out low and wide; the eagle flies on into the light. */
    private static void sunfall(MagicMesh m, float t) {
        if (t <= 0 || t >= 82) return;
        final float S = 1.55f; float come = smooth(t / 23), stall = span(t, 17, 23, 32, 39), leave = Math.max(0, t - 33), hit = t - 34, out = smooth((t - 58) / 16);
        float ex = 1.5f * (1 - come), ey = mix(13.5f, 8.6f, come) + 0.25f * sin(t * 0.8f) * stall + 0.0042f * leave * leave, ez = mix(-19, 0.6f, come) + 0.013f * leave * leave, nose = 0.45f * stall - 0.22f * (1 - come) + 0.18f * smooth(leave / 14), size = S * smooth(t / 5) * (1 - out);
        if (size > 0.02f) {
            float flap = sin(t * (0.42f + 0.5f * stall)) * (0.22f + 0.50f * stall + 0.25f * smooth(leave / 6));
            for (int s = -1; s < 2; s += 2) { turn(0.08f * (1 - come), nose, 0.12f * (1 - come)); spot(ex, ey, ez, size, s * 0.42f, 0.22f, 0.35f); float px = p[0], py = p[1], pz = p[2]; mirror = s; hot = 0.75f * out + 0.5f * (1 - smooth(t / 6)); light = CREAM; curve(6, 0.10f, -0.05f - 0.10f * stall, -0.30f, 0.22f + flap, 0.05f + flap * 0.75f, 0.12f + flap * 0.15f, 0, 0.25f * stall, 1, 0, 0.35f * stall, 1); show(m, PiercerBModels.GOLDWING, px, py, pz, size); }
            turn(0.08f * (1 - come), nose, 0.12f * (1 - come)); hot = 0.75f * out + 0.5f * (1 - smooth(t / 6)); light = CREAM; jawY = 0.41f; jawZ = 2.05f; jaw = 0.4f * span(t, 24, 27, 32, 37); show(m, PiercerBModels.GOLDEAGLE, ex, ey, ez, size); spot(ex, ey, ez, size, 0, -1.3f, -0.14f);
        }
        float fall = clamp((t - 27.5f) / 6.5f), hx = p[0], hy = p[1] - 0.80f * S, hz = p[2]; if (hit < 0) {          // the sun: carried, let go, falling
            float x = mix(hx, 0, fall), y = mix(hy, 0.9f, fall * fall), z = mix(hz, 1.6f, fall), r = 1.32f * smooth(t / 6) * (1 + 0.12f * fall); burning(m, x, y, z, r, t, 1, fall);
        } else if (hit < 5) { float g = 1 - smooth(hit / 5); turn(t * 0.2f, 0.4f, 0); hot = 0.55f; light = 0xFFFFE07A; show(m, PiercerBModels.SUNBALL, 0, 0.7f * g, 1.6f, 1.5f + 1.1f * ease(hit / 4) * g); }
        if (hit < 0) return;
        flash(m, 0, 1.4f, 1.6f, 5.4f, hit / 9, FIRE, 0xFFFFE9A8); float e = hit / 24, o = ease(e), front = 1.4f + 10.6f * o, on = smooth(hit / 2) * (1 - smooth((e - 0.45f) / 0.42f));
        if (e < 1) {
            for (int i = 0; i < RAYS; i++) ray(m, i, t, front * (i % 2 == 0 ? 1 : 0.70f), 1.6f * (1 - o), on);
            for (int i = 0, n = m.some(22, 15); i < n; i++) { int k = i % RAYS; float far = front * (k % 2 == 0 ? 1 : 0.70f), q = 1 - 0.30f * (i / RAYS) - 0.10f * rnd(i, 92), a = bend(k, q, t), r = 1.0f + (far - 1.0f) * q; tongue(m, cos(a) * r, 0.25f + 0.8f * (1 - q), sin(a) * r + 1.6f * (1 - o), cos(a) * 1.2f, 1.1f + 1.7f * rnd(i, 93), sin(a) * 1.2f, 0.66f * (0.8f + 0.9f * rnd(i, 94)), on, i, t, 1); }
        }
        float burn = smooth((hit - 3) / 5) * (1 - smooth((t - 62) / 17));       // what stays burning behind the wave
        for (int i = 0, n = m.some(11, 8); i < n; i++) { float a = i * 2.39996f, r = 2.4f + 9.0f * (float) Math.sqrt((i + 0.5f) / n); if (r > front - 0.6f) continue; tongue(m, cos(a) * r, 0.04f, sin(a) * r, 0.2f * sin(i), 1.1f + 0.7f * rnd(i, 96), 0.1f, 0.62f * (0.4f + 0.6f * burn), smooth(burn * 3) * (0.9f + 0.1f * sin(t * 0.7f + i)), i + 40, t, 1); }
        for (int i = 0, n = m.some(9, 5); i < n; i++) { float q = (hit - 5 - i * 0.8f) / 26; if (q <= 0 || q >= 1) continue; float a = i * 2.4f, r = 3 + 6.5f * rnd(i, 97); m.sprite(CLOUD, false, cos(a) * r, 1 + 3.2f * q, sin(a) * r, 0.8f + 1.2f * q, i + q, alpha(0xFF5A4238, 0.55f * smooth(q * 5) * (1 - q))); }
        sparks(m, m.some(12, 9), 98, 0, 1, 1.6f, 0, 0.6f, 0, 6.5f, hit / 24, EMBER, 0xFFFFE07A);
    }
    /** The fire runs out as the rays of a sun, long and short in turn, each a rolling ridge that sways. */
    private static final int RAYS = 11;
    private static float bend(int k, float q, float t) { return TAU * (k + 0.25f) / RAYS + 0.09f * sin(q * 5.5f - t * 0.32f + k * 1.7f) * q; }
    private static void ray(MagicMesh m, int k, float t, float far, float z0, float on) {
        for (int coat = 0; coat < 2; coat++) {
            for (int i = 0; i <= (coat == 0 ? 2 : 5); i++) {
                float q = i / (coat == 0 ? 2f : 5f), r = 0.5f + (far - 0.5f) * q, a = bend(k, q, t), c = cos(a), s = sin(a), w = (coat == 0 ? 1.25f : 1) * (0.40f * r * (float) Math.pow(1 - q, 0.60) + 0.06f), h = (coat == 0 ? 0.35f : 0.80f) * sin(PI * (0.12f + 0.80f * q)), v = q * 1.4f - t * 0.05f + k * 0.3f, x = c * r, z = s * r + z0, seen = on * smooth(q * 5) * (coat == 0 ? 0.85f : 0.95f);
                int edge = alpha(coat == 0 ? 0xFF8A1E08 : FIRE, 0.75f * seen), body = alpha(coat == 0 ? EMBER : FIRE, seen), top = alpha(coat == 0 ? EMBER : 0xFFFFBE40, seen);
                m.node(x - s * w, 0.05f, z + c * w, 0.02f, v, edge); m.node(x - s * w * 0.55f, h * 0.55f, z + c * w * 0.55f, 0.25f, v, body); m.node(x, Math.max(0.08f, h), z, 0.5f, v, top); m.node(x + s * w * 0.55f, h * 0.55f, z - c * w * 0.55f, 0.75f, v, body); m.node(x + s * w, 0.05f, z - c * w, 0.98f, v, edge);
            }
            m.net(coat == 0 ? SOFT : FLAME, coat == 1, 5);
        }
    }
    /** The burning sun: a firm ball, a coat of fire that blows back from its way, an even glow. */
    private static void burning(MagicMesh m, float x, float y, float z, float r, float t, float on, float fall) {
        m.halo(x, y, z, 1.2f, r * 2.5f, alpha(FIRE, 0.55f * on)); turn(t * 0.12f, t * 0.05f, 0); hot = 0.10f + 0.06f * sin(t); light = 0xFFFFE07A; show(m, PiercerBModels.SUNBALL, x, y, z, r);
        for (int i = 0; i < 9; i++) { float a = i * 2.4f + t * 0.05f, h = rnd(i, 95) * 1.6f - 0.8f, c = (float) Math.sqrt(1 - h * h), dx = cos(a) * c, dy = h, dz = sin(a) * c, l = r * (0.55f + 1.5f * fall); tongue(m, x + dx * r * 0.85f, y + dy * r * 0.85f, z + dz * r * 0.85f, dx * r * 0.45f, dy * r * 0.3f + l * (0.4f + 0.6f * fall), dz * r * 0.45f - 0.25f * (1 - fall), r * 0.36f, on * 0.9f, i, t); }
    }
    /** Out of the ground behind the archer the eagle of the dawn lifts its breast, head and wings, the first light behind it. It draws the wings far back and beats once: a high wave of burning quills goes over everything in front. */
    private static void dawn(MagicMesh m, float t) {
        if (t <= 0 || t >= 72) return;
        final float S = 1.32f, Z = -2.9f; float up = spring((t - 1) / 12), sink = clamp((t - 48) / 21), y = -6.6f * S * (1 - up) - 10.5f * sink * sink, back = smooth((t - 12) / 9), beat = smooth((t - 22.5f) / 4), rest = smooth((t - 34) / 14), hit = t - 26, out = clamp((t - 48) / 17), lean = 0.16f * beat * (1 - rest) - 0.10f * back * (1 - beat);
        float day = smooth((t - 2) / 12) * (1 - smooth((t - 50) / 16)), cy = 4.4f * smooth(t / 14);                  // the light behind it: a sun that comes up over the edge of the field
        m.halo(0, cy, Z, 3.0f, 8.5f, alpha(0xFFFF7A3A, 0.62f * day)); m.halo(0, cy + 0.6f, Z, 2.8f, 5.6f, alpha(0xFFFFA850, 0.75f * day)); m.halo(0, cy + 0.6f, Z, 2.6f, 3.4f, alpha(0xFFFFE0A0, 0.80f * day));
        for (int i = 0, n = m.some(14, 7); i < n && day > 0; i++) { float u = frac(t * 0.035f + rnd(i, 100)), a = i * 2.4f, r = 1.5f + 3.2f * rnd(i, 99); m.sprite(SPARK, true, cos(a) * r, 0.4f + 7.5f * u, Z - 0.8f + 0.5f * sin(a), 0.30f, i, alpha(0xFFFFD890, day * sin(PI * u))); }
        if (sink < 1) {
            turn(0, -lean, 0); floor = 0.02f; light = 0xFFFFD890; hot = 0.12f + 0.4f * out; show(m, PiercerBModels.DAWNBREAST, 0, y, Z, S); spot(0, y, Z, S, 0, 5.02f, 0.72f); float hx = p[0], hy = p[1], hz = p[2];
            turn(0.10f * sin(t * 0.12f) * (1 - beat), 0.18f * back * (1 - beat) - 0.12f * beat - 0.05f, 0); floor = 0.02f; light = 0xFFFFD890; hot = 0.10f + 0.4f * out; jaw = 0.55f * span(t, 21, 25, 32, 40); show(m, PiercerBModels.DAWNHEAD, hx, hy, hz, S * 1.42f);
            for (int s = -1; s < 2; s += 2) {
                turn(0, -lean, 0); spot(0, y, Z, S, s * 0.95f, 3.15f, -0.15f); float px = p[0], py = p[1], pz = p[2]; mirror = s; moult = clamp(out * 1.15f); light = 0xFFFFD890; hot = 0.10f + 0.5f * out; floor = 0.02f; float b = back * (1 - beat), f = beat * (1 - rest);
                curve(7.9f, -0.20f - 0.45f * b + 0.55f * f, -0.05f - 0.75f * b + 1.15f * f, 0.15f - 0.9f * b + 1.5f * f, 0.62f + 0.30f * b - 0.25f * f, 0.32f + 0.30f * b - 0.25f * f, 0.10f + 0.1f * b - 0.2f * f, 0, 1, 0.20f + 0.2f * b - 0.5f * f, 0, 1, 0.20f + 0.2f * b - 0.7f * f); show(m, PiercerBModels.DAWNWING, px, py, pz, S * 0.98f * smooth((t - 3) / 9));
            }
        }
        if (t < 16) dust(m, m.some(11, 6), 101, 0, Z, 1.2f, 2.6f, 0.9f, t / 16, 0xFFE8C8A0, EARTH);
        if (hit < -2) return;
        // the wave: rows of quills on a rolling front, fire under and behind them
        float e = (hit + 1) / 20, z0 = 0.8f + 17.4f * clamp(e), on = smooth(e * 8) * (1 - smooth((e - 0.88f) / 0.32f));
        if (on > 0.02f) {
            for (int i = 0, n = m.some(36, 20); i < n; i++) { int row = i % 3; float u = ((i / 3) + 0.5f * (row & 1) + 0.25f) / (n / 3f) * 2 - 1, roll = t * 0.38f + row * 2.1f + 1.4f * rnd(i, 105), wd = 1.3f + 6.4f * z0 / 18, h = 1.7f + 1.35f * sin(roll) + 1.5f * (1 - u * u), z = z0 * (1 - 0.13f * u * u) - 0.5f + 1.45f * cos(roll) - 0.5f * row, x = u * wd; along(u * 0.35f + 0.1f * sin(i), 0.75f * cos(roll) * 0.6f - 0.05f, 1, t * 0.3f + i); hot = 0.08f; light = 0xFFFFE07A; float k = (1.5f + 0.6f * rnd(i, 106)) * (1 - 0.35f * u * u) * on; show(m, PiercerBModels.FIREQUILL, x, Math.max(0.35f, h), z, k); if (i % 2 == 0) m.streak(STREAK, true, x, Math.max(0.35f, h), z, fx * 1.5f, fy * 1.5f, fz * 1.5f, 0.30f, alpha(EMBER, 0), alpha(FIRE, 0.8f * on)); }
            for (int i = 0, n = m.some(14, 9); i < n; i++) { float u = (i + 0.5f) / n * 2 - 1, wd = 1.3f + 6.4f * z0 / 18; tongue(m, u * wd, 0.1f, z0 * (1 - 0.13f * u * u) - 0.9f, u * 0.3f, 1.5f + 2.0f * (1 - u * u) + 0.8f * rnd(i, 107), 1.2f, 0.95f, on, i, t); }
            flash(m, 0, 2.6f, z0 * 0.9f, 2.6f, (hit + 1) / 9, FIRE, 0xFFFFE9A8);
        }
        for (int i = 0, n = m.some(10, 6); i < n; i++) { float z = 1.5f + 16 * (i + 0.5f) / n, q = (z0 - z) / 9, born = 26 - 1 + (z - 0.8f) / 17.4f * 20, f = (t - born) / 22; if (f <= 0.05f || f >= 1) continue; float wd = 1.0f + 6.2f * z / 18; tongue(m, (rnd(i, 108) * 2 - 1) * wd, 0.03f, z, 0.1f, 0.7f + 0.4f * rnd(i, 109), 0.15f, 0.34f, smooth(f * 6) * (1 - f), i + 60, t); }
        sparks(m, m.some(20, 10), 110, 0, 1.5f, z0 * 0.8f, 0, 0.5f, 0.8f, 6, (hit + 1) / 24, EMBER, 0xFFFFE07A);
    }
    private static Props.Model pane(int i) { return switch (i % 5) { case 0 -> PiercerBModels.PANE1; case 1 -> PiercerBModels.PANE2; case 2 -> PiercerBModels.PANE3; case 3 -> PiercerBModels.PANE4; default -> PiercerBModels.PANE5; }; }
}
