package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * The attacks of the Celestial Lancer: the fair of the sky. Real built things (LancerModels, modelled in Blender) and rose, blue and gold light that flows round them.
 * Blocks, the caster stands at 0 0 0 and looks along +z, its right hand at -x. Nothing is kept between two pictures, nothing is made anew per picture.
 */
final class LancerMoves {
    private LancerMoves() {}
    static final java.util.Set<String> MOVES = java.util.Set.of("lancer_comet_charge", "lancer_the_chandelier_comes_down", "lancer_last_ride_of_the_carousel", "lancer_twelve_paces_of_crystal", "lancer_swan_in_a_paper_crown",
            "lancer_handful_of_sugar_stars", "lancer_the_music_box_opens", "lancer_kaleidoscope", "lancer_firework_with_a_heart", "lancer_first_prize_for_everyone");
    static boolean draw(String move, MagicMesh m, float t) {
        if (t <= 0) return MOVES.contains(move);
        switch (move) {
            case "lancer_comet_charge" -> comet(m, t);
            case "lancer_the_chandelier_comes_down" -> chandelier(m, t);
            case "lancer_last_ride_of_the_carousel" -> carousel(m, t);
            case "lancer_twelve_paces_of_crystal" -> paces(m, t);
            case "lancer_swan_in_a_paper_crown" -> swan(m, t);
            case "lancer_handful_of_sugar_stars" -> sweets(m, t);
            case "lancer_the_music_box_opens" -> musicbox(m, t);
            case "lancer_kaleidoscope" -> kaleidoscope(m, t);
            case "lancer_firework_with_a_heart" -> firework(m, t);
            case "lancer_first_prize_for_everyone" -> prize(m, t);
            default -> { return false; }
        }
        return true;
    }

    private static final float PI = (float) Math.PI, TAU = PI * 2;
    private static final int KIT = KIT_LANCER, SIGN = SIGN_LANCER, WHITE = 0xFFFFFFFF, ROSE = 0xFFF0448A, WINE = 0xFFB01C62, PINK = 0xFFFF9CC4, PALE = 0xFFFFE4EF, BLUE = 0xFF3458F0, NIGHT = 0xFF1C2A9C, SKY = 0xFF8FB4FF, GOLD = 0xFFFFB92E, AMBER = 0xFFE07A10, CREAM = 0xFFFFF0B4;

    // ------------------------------------------------------------------ tools
    /** The way the next thing is turned: its side, up and front, set by {@link #turn} or {@link #basis}. */
    private static float sx, sy, sz, ux, uy, uz, fx, fy, fz;
    /** For the next things until the next turn: size along their own axes, how far they glow in {@link #tone}, how much of them is there as clear glass (0 = painted), the dye of the faces that take one, one part only (-1 = all), a hinge (height, depth, angle) that part swings on. */
    private static float wide, tall, deep, hot, glass, hingeY, hingeZ, hinge;
    /** How far a wing is swung up (radians at its tip); {@link #bent}: its length (z 0 to 1) lies on the line {@link #knot} made. */
    private static float flap;
    private static boolean bent;
    private static final int KNOTS = 10;
    private static final float[] line = new float[(KNOTS + 1) * 9];
    private static int tone, dye, only;
    private static final float[] w = new float[12], at = new float[8], see = new float[10], p = new float[3];
    private static final int[] q = new int[4];

    /** Yaw to its left (+x), pitch = the nose goes up, roll round the way it looks. */
    private static void turn(float yaw, float pitch, float roll) {
        float c = cos(pitch), a = cos(yaw), b = sin(yaw); fx = b * c; fy = sin(pitch); fz = a * c;
        float vx = -fy * b, vy = c, vz = -fy * a, k = cos(roll), s = sin(roll);
        sx = a * k + vx * s; sy = vy * s; sz = -b * k + vz * s; ux = vx * k - a * s; uy = vy * k; uz = vz * k + b * s; plain();
    }
    private static void plain() { wide = tall = deep = 1; hot = glass = hinge = flap = 0; bent = false; tone = PALE; dye = WHITE; only = -1; }
    private static void along(float dx, float dy, float dz, float roll) { turn((float) Math.atan2(dx, dz), (float) Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)), roll); }
    /** Stands on a stalk: its own up runs along the direction given, turned round it by {@code spin}. */
    private static void stand(float dx, float dy, float dz, float spin) {
        float l = Math.max(1e-5f, len(dx, dy, dz)); dx /= l; dy /= l; dz /= l; float ax = cos(spin), az = -sin(spin), k = ax * dx + az * dz; ax -= k * dx; float ay = -k * dy; az -= k * dz; l = Math.max(1e-5f, len(ax, ay, az)); sx = ax / l; sy = ay / l; sz = az / l;
        ux = dx; uy = dy; uz = dz; fx = sy * uz - sz * uy; fy = sz * ux - sx * uz; fz = sx * uy - sy * ux; plain();
    }
    /** Looks along the first direction, its up as near as can be to the second. */
    private static void basis(float dx, float dy, float dz, float vx, float vy, float vz) {
        float l = Math.max(1e-5f, len(dx, dy, dz)); fx = dx / l; fy = dy / l; fz = dz / l; sx = vy * fz - vz * fy; sy = vz * fx - vx * fz; sz = vx * fy - vy * fx; l = len(sx, sy, sz);
        if (l < 1e-4f) { sx = 1; sy = sz = 0; } else { sx /= l; sy /= l; sz /= l; } ux = fy * sz - fz * sy; uy = fz * sx - fx * sz; uz = fx * sy - fy * sx; plain();
    }
    /** Where a thing's own point is in the world, into {@link #p}. */
    private static void spot(float x, float y, float z, float size, float a, float b, float c) { a *= size * wide; b *= size * tall; c *= size * deep; p[0] = x + sx * a + ux * b + fx * c; p[1] = y + sy * a + uy * b + fy * c; p[2] = z + sz * a + uz * b + fz * c; }

    /** Draws a thing with its own zero at x y z, turned as {@link #turn} left it. */
    private static void show(MagicMesh m, Props.Model d, float x, float y, float z, float size) {
        if (size <= 0.01f || glass < 0) return;
        float ex = m.eye(0), ey = m.eye(1), ez = m.eye(2), hc = cos(hinge), hs = sin(hinge), W = wide * size, H = tall * size, D = deep * size; boolean fine = len(ex - x, ey - y, ez - z) < 26 + m.detail() * 8;
        boolean flip = W * H * D < 0;
        for (int i = 0; i < d.faces; i++) {
            int kind = d.kind[i] & 7; if (only >= 0 && d.part[i] != only || !fine && (d.kind[i] & 8) != 0) continue;
            for (int k = 0; k < 4; k++) {
                int o = i * 12 + k * 3; float a = d.at[o], b = d.at[o + 1], c = d.at[o + 2];
                if (hinge != 0) { float Y = b - hingeY, Z = c - hingeZ; b = hingeY + Y * hc + Z * hs; c = hingeZ - Y * hs + Z * hc; }
                if (flap != 0) { float g = flap * (0.55f + 0.10f * a), co = cos(g), si = sin(g), A = a * co - b * si; b = a * si + b * co; a = A; }
                a *= W; b *= H;
                if (bent) { float g = clamp(c) * KNOTS; int n = Math.min(KNOTS - 1, (int) g) * 9, r = n + 9; g -= n / 9; for (int j = 0; j < 3; j++) w[k * 3 + j] = mix(line[n + j], line[r + j], g) + mix(line[n + 3 + j], line[r + 3 + j], g) * a + mix(line[n + 6 + j], line[r + 6 + j], g) * b; continue; }
                c *= D; w[k * 3] = x + sx * a + ux * b + fx * c; w[k * 3 + 1] = y + sy * a + uy * b + fy * c; w[k * 3 + 2] = z + sz * a + uz * b + fz * c;
            }
            float ax = w[6] - w[0], ay = w[7] - w[1], az = w[8] - w[2], bx = w[9] - w[3], by = w[10] - w[4], bz = w[11] - w[5], nx = ay * bz - az * by, ny = az * bx - ax * bz, nz = ax * by - ay * bx, l = len(nx, ny, nz);
            if (l < 1e-7f || w[1] < -0.3f && w[4] < -0.3f && w[7] < -0.3f && w[10] < -0.3f) continue;
            if (flip) l = -l; nx /= l; ny /= l; nz /= l;
            float vx = ex - (w[0] + w[6]) * 0.5f, vy = ey - (w[1] + w[7]) * 0.5f, vz = ez - (w[2] + w[8]) * 0.5f, v = 1 / Math.max(1e-3f, len(vx, vy, vz)); vx *= v; vy *= v; vz *= v; float face = nx * vx + ny * vy + nz * vz;
            if (face <= 0) { if (kind != 4) continue; nx = -nx; ny = -ny; nz = -nz; }
            float lit = kind == 3 ? 1.05f : kind == 2 ? 0.94f + 0.10f * ny + 0.08f * (nx - nz) : 0.84f + 0.17f * ny + 0.13f * (nx * 0.6f - nz * 0.8f), shine = 0;
            if (kind == 1 || kind == 2) { float hx = vx + 0.36f, hy = vy + 0.78f, hz = vz - 0.51f; shine = Math.max(0, (nx * hx + ny * hy + nz * hz) / len(hx, hy, hz)); shine *= shine; shine *= shine; shine *= shine; }
            boolean dyed = (d.kind[i] & 32) != 0;
            for (int k = 0; k < 4; k++) {
                int c = d.col[i * 4 + k]; if (dyed) c = tint(c, dye); c = shade(blend(blend(c, WHITE, 0.5f * shine * shine), tone, hot), mix(lit + 0.14f * shine, 1, 0.8f * hot));
                if (glass > 0) { float edge = 1 - Math.abs(face); c = alpha(blend(tint(c, tone), WHITE, 0.55f * shine), glass * (0.55f + 0.45f * edge)); } else if (kind == 4) c = c & 0xFFFFFF | 0x96000000;
                q[k] = c; at[k * 2] = glass > 0 ? 0.5f : d.uv[i * 8 + k * 2]; at[k * 2 + 1] = glass > 0 ? 0.5f : d.uv[i * 8 + k * 2 + 1];
            }
            m.node(w[0], w[1], w[2], at[0], at[1], q[0]); m.node(w[3], w[4], w[5], at[2], at[3], q[1]); m.node(w[9], w[10], w[11], at[6], at[7], q[3]); m.node(w[6], w[7], w[8], at[4], at[5], q[2]); m.net(glass > 0 ? SOFT : KIT, false, 2);
        }
    }
    /** One knot of the line the next bent thing lies on: its place, the way it runs, and its up. */
    private static void knot(int i, float x, float y, float z, float tx, float ty, float tz, float vx, float vy, float vz) { basis(tx, ty, tz, vx, vy, vz); int o = i * 9; line[o] = x; line[o + 1] = y; line[o + 2] = z; line[o + 3] = sx; line[o + 4] = sy; line[o + 5] = sz; line[o + 6] = ux; line[o + 7] = uy; line[o + 8] = uz; }
    private static float len(float x, float y, float z) { return (float) Math.sqrt(x * x + y * y + z * z); }
    private static int shade(int c, float k) { return c & 0xFF000000 | Math.min(255, Math.max(0, (int) ((c >> 16 & 255) * k))) << 16 | Math.min(255, Math.max(0, (int) ((c >> 8 & 255) * k))) << 8 | Math.min(255, Math.max(0, (int) ((c & 255) * k))); }
    private static int tint(int c, int d) { return c & 0xFF000000 | (c >> 16 & 255) * (d >> 16 & 255) / 255 << 16 | (c >> 8 & 255) * (d >> 8 & 255) / 255 << 8 | (c & 255) * (d & 255) / 255; }
    /** Up with a little too much and back: something that comes to stand. */
    private static float spring(float x) { x = clamp(x); float y = x - 1; return 1 + 2.6f * y * y * y + 1.6f * y * y; }
    private static float fell(float x) { x = clamp(x); return x * x; }
    /** One small picture out of a sheet, facing you: its corner and size in pixels, half width and height, turn. */
    private static void card(MagicMesh m, int sheet, boolean light, int px, int py, int pw, int ph, float x, float y, float z, float hw, float hh, float turn, int col) {
        if (hw < 0.01f || hh < 0.01f || col >>> 24 < 6) return; if (sheet == KIT) col = col & 0xFFFFFF | 0x96000000;
        m.facing(x, y, z, see); float c = cos(turn), s = sin(turn), ax = (see[3] * c + see[6] * s) * hw, ay = (see[4] * c + see[7] * s) * hw, az = (see[5] * c + see[8] * s) * hw, bx = (see[6] * c - see[3] * s) * hh, by = (see[7] * c - see[4] * s) * hh, bz = (see[8] * c - see[5] * s) * hh, u0 = (px + 0.3f) / 256, u1 = (px + pw - 0.3f) / 256, v0 = (py + 0.3f) / 256, v1 = (py + ph - 0.3f) / 256;
        m.node(x - ax - bx, y - ay - by, z - az - bz, u0, v1, col); m.node(x + ax - bx, y + ay - by, z + az - bz, u1, v1, col); m.node(x - ax + bx, y - ay + by, z - az + bz, u0, v0, col); m.node(x + ax + bx, y + ay + by, z + az + bz, u1, v0, col); m.net(sheet, light, 2);
    }
    /** A stretch of a painted strip of the sheet between two places (rope, garland, ribbon): cell corner and size, the picture runs down it, {@code tile} blocks for one of it; {@code cross} = a second band across the first. */
    private static void strip(MagicMesh m, int px, int py, int pw, int ph, float x0, float y0, float z0, float x1, float y1, float z1, float half, float tile, boolean cross, int col) {
        float dx = x1 - x0, dy = y1 - y0, dz = z1 - z0, l = len(dx, dy, dz); if (l < 0.02f || half < 0.005f) return; dx /= l; dy /= l; dz /= l; m.facing((x0 + x1) / 2, (y0 + y1) / 2, (z0 + z1) / 2, see);
        float ax = dy * see[2] - dz * see[1], ay = dz * see[0] - dx * see[2], az = dx * see[1] - dy * see[0], k = half / Math.max(1e-4f, len(ax, ay, az)); ax *= k; ay *= k; az *= k; int n = Math.max(1, Math.min(24, Math.round(l / tile))); float u0 = (px + 0.2f) / 256, u1 = (px + pw - 0.2f) / 256, v0 = (py + 0.2f) / 256, v1 = (py + ph - 0.2f) / 256;
        for (int b = 0; b < (cross ? 2 : 1); b++) {
            if (b == 1) { float cx = dy * az - dz * ay, cy = dz * ax - dx * az, cz = dx * ay - dy * ax; ax = cx; ay = cy; az = cz; }
            for (int i = 0; i < n; i++) { float f = i * l / n, g = (i + 1) * l / n; m.node(x0 + dx * f - ax, y0 + dy * f - ay, z0 + dz * f - az, u0, v0, col); m.node(x0 + dx * f + ax, y0 + dy * f + ay, z0 + dz * f + az, u1, v0, col); m.node(x0 + dx * g - ax, y0 + dy * g - ay, z0 + dz * g - az, u0, v1, col); m.node(x0 + dx * g + ax, y0 + dy * g + ay, z0 + dz * g + az, u1, v1, col); m.net(KIT, false, 2); }
        }
    }
    private static void star(MagicMesh m, float x, float y, float z, float half, float turn, int col) { card(m, SIGN, false, 220, 0, 36, 36, x, y, z, half, half, turn, alpha(col, 0.76f)); }
    private static void sugar(MagicMesh m, float x, float y, float z, float half, float turn, int col) { card(m, SIGN, false, 0, 220, 36, 36, x, Math.max(y, 0.7f * half), z, half, half, turn, alpha(col, 0.60f)); }
    /** Stars thrown off a place: over the time e 0..1, {@code out} wide, {@code up} high. */
    private static void stars(MagicMesh m, int n, int salt, float x, float y, float z, float out, float up, float size, float e) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0; i < n; i++) { float a = TAU * (i + rnd(i, salt)) / n, f = 0.4f + 0.7f * rnd(i, salt + 1), r = out * f * ease(e), h = up * (0.35f + 0.8f * rnd(i, salt + 2)); star(m, x + cos(a) * r, Math.max(0.1f, y + 3.4f * h * e * (1 - e) - 0.5f * e * e), z + sin(a) * r, size * (0.5f + 0.8f * rnd(i, salt + 3)) * (1 - e * e), a + e * 3, i % 3 == 0 ? BLUE : i % 3 == 1 ? ROSE : GOLD); }
    }
    /** A soft heap of dust with a dark foot. */
    private static void dust(MagicMesh m, int i, float x, float y, float z, float half, int col, int dark, float on) { on = clamp(on); if (on < 0.03f) return; y = Math.max(y, 0.72f * half); m.sprite(SMOKE, false, x, y - 0.12f * half, z, half * 1.12f, i * 1.7f, alpha(dark, 0.75f * on)); m.sprite(SMOKE, false, x, y + 0.10f * half, z, half * 0.92f, i * 2.3f + 1, alpha(col, 0.95f * on)); }

    // ------------------------------------------------------------------ The Chandelier Comes Down: 86 ticks, the rope is cut at 35, it lands at 44
    /** One flame on its candle; it stands up against the way it falls. */
    private static void flame(MagicMesh m, float x, float y, float z, float size, float rush, float t, int i) {
        if (size < 0.03f) return; float k = 1 + 0.14f * sin(t * 1.3f + i * 2.4f), h = 0.40f * size * k * (1 + 1.6f * rush); m.sprite(SOFT, false, x, y + h * 0.5f, z, 0.62f * size, 0, 0x90FF9A4A); card(m, KIT, false, 0, 128, 16, 32, x, y + h * 0.86f, z, 0.21f * size * (1 - 0.25f * rush), h, 0.10f * sin(t * 0.9f + i), WHITE);
    }
    private static void chandelier(MagicMesh m, float t) {
        final float cz = 8; m.hold(cz);
        float down = smooth(t / 15), f = clamp((t - 36) / 8), e = t - 44, crash = smooth(e / 3.5f), gone = smooth((t - 69) / 13), sway = (t < 36 ? 0.075f : 0.075f * (1 - f)) * sin(t * 0.30f) * down, jolt = e > 0 ? (float) Math.exp(-e * 0.30f) * sin(e * 1.7f) : 0;
        float y = mix(13.5f, 4.8f, down) + 0.18f * span(t, 35, 36.4f, 36.4f, 38) , land = 0.95f; y = mix(y, land, f * f * 1.0f) - 0.22f * jolt * (e > 0 ? 1 : 0); if (e > 0) y -= 0.35f * crash;
        float vx = sway * 0.4f + 0.20f * crash, vz = sway + 0.05f * jolt + 0.16f * crash, vy = (float) Math.sqrt(Math.max(0.2f, 1 - vx * vx - vz * vz)), px = -(1 - f) * 6 * sway * 0.4f, pz = cz - (1 - f) * 6 * sway, spin = 0.02f * t + 0.3f * (1 - down), size = 1.08f, clear = gone > 0 ? 0.95f * (1 - gone) : 0;
        if (t < 82) {
            // the golden rope, and the cut through it
            if (t < 48) { float tx = px + vx * 4.5f, ty = y + vy * 4.5f, tz = pz + vz * 4.5f; if (t < 35.5f) strip(m, 240, 128, 16, 32, tx, ty, tz, 0, 24, cz, 0.17f, 1.3f, false, WHITE); else { float u = t - 35.5f; strip(m, 240, 128, 16, 32, tx, ty, tz, tx + 0.7f * sin(u * 0.8f), ty + 1.5f, tz + 0.4f * u * 0.2f, 0.17f * (1 - clamp((t - 44) / 4)), 1.3f, false, WHITE); float h0 = 10.1f + u * u * 0.4f; if (h0 < 22) strip(m, 240, 128, 16, 32, 0.5f * sin(u), h0, cz, 0, 24, cz, 0.17f, 1.3f, false, WHITE); } }
            if (t > 34 && t < 41) { float k = clamp((t - 34) / 2), g = 1 - smooth((t - 37) / 4); for (int i = 0; i <= 10; i++) { float a = i / 10f, d = (a - 0.5f) * 7.5f; m.point(d * 0.5f, 9.1f + 1.3f * a + 0.7f * sin(PI * a), cz + d, a > k ? 0 : 0.26f * sin(PI * a) * g, alpha(i < 5 ? 0xFFFF6CA8 : WHITE, g)); } m.ribbon(STREAK, false, 1, 0); }
            stand(vx, vy, vz, spin); glass = clear; tone = 0xFFFFC860; if (gone < 1) show(m, LancerModels.STEM, px, y, pz, size);
            float ax = sx, ay = sy, az = sz, bx = fx, by = fy, bz = fz, Ux = ux, Uy = uy, Uz = uz; int lit = 0;
            for (int tier = 0; tier < 3; tier++) for (int i = 0, n = tier == 2 ? 4 : 6; i < n; i++) {
                float a = TAU * (i + 0.5f * tier) / n, c = cos(a), s = sin(a), dx = bx * c + ax * s, dy = by * c + ay * s, dz = bz * c + az * s, grow = spring((t - 5 - 2.5f * tier - 0.5f * i) / 9) * (tier == 0 ? 1.06f : tier == 1 ? 1.04f : 0.74f) * size;
                float lift = (tier == 0 ? 0.03f : tier == 1 ? 1.62f : 3.25f) * mix(1, tier == 0 ? 1 : 0.62f, crash) * size, pitch = 0.04f * sin(t * 0.7f + i * 1.7f) * (1 - f) - 0.16f * f + (tier == 0 ? 0.30f + 0.22f * rnd(i, 61) : -0.24f - 0.42f * rnd(i, 62 + tier)) * crash + 0.18f * jolt * (i % 2 * 2 - 1), cp = cos(pitch), sp = sin(pitch);
                float ox = px + Ux * lift, oy = y + Uy * lift, oz = pz + Uz * lift; basis(dx * cp + Ux * sp, dy * cp + Uy * sp, dz * cp + Uz * sp, Ux, Uy, Uz); glass = clear; tone = 0xFFFFC860; if (grow > 0.05f) show(m, tier == 0 ? LancerModels.ARM3 : LancerModels.ARM1, ox, oy, oz, grow);
                int candles = tier == 0 ? 3 : 1; for (int k = 0; k < candles; k++) { float on = smooth((t - 11 - 0.52f * lit) / 2.2f) * (1 - smooth((e - 1 - 14 * rnd(lit, 66)) / 4)); if (tier == 0) spot(ox, oy, oz, grow, (k - 1) * 0.62f, 1.02f, k == 1 ? 3.98f : 3.86f); else spot(ox, oy, oz, grow, 0, 1.12f, 2.5f); flame(m, p[0], p[1], p[2], on * (tier == 2 ? 0.95f : 1.25f), span(t, 37, 42, 44, 47), t, lit); lit++; }
                if (tier < 2 && e < 0 && grow > 0.3f) {                         // crystal: a drop under every arm, a string of beads up to the stem
                    spot(ox, oy, oz, grow, 0, tier == 0 ? -0.62f : -0.45f, tier == 0 ? 3.0f : 1.7f); float qx = p[0], qy = p[1], qz = p[2]; stand(-0.3f * sway * 3, -1 + 2 * 1, -sway * 2, t * 0.06f + i); show(m, LancerModels.DROP, qx, qy, qz, (tier == 0 ? 1.7f : 1.3f) * smooth((t - 14 - i * 0.5f) / 4));
                    if (tier == 0) { basis(dx, dy, dz, Ux, Uy, Uz); spot(ox, oy, oz, grow, 0, 0.45f, 3.7f); float ex = p[0], ey = p[1], ez = p[2], g0 = px + Ux * 3 * size, g1 = y + Uy * 3 * size, g2 = pz + Uz * 3 * size; for (int k = 1; k < 8; k++) { float g = k / 8f, dip = 1.5f * 4 * g * (1 - g) * (1 - f * 1.6f); card(m, KIT, false, 2 + 8 * (k % 4), 8, 6, 6, mix(ex, g0, g), mix(ey, g1, g) - dip, mix(ez, g2, g), 0.115f * smooth((t - 16 - k) / 3), 0.115f, PI / 4, k % 3 == 0 ? 0xFF9DB4FF : k % 3 == 1 ? 0xFFFFB0D0 : WHITE); } }
                }
            }
            if (e < 6) { m.halo(px, y + 1.6f, pz, 1.5f, 5.4f, alpha(0xFFFF8A5C, 0.55f * smooth((t - 12) / 14) * (1 - clamp(e / 6)))); }
            for (int i = 0, n = m.some(12, 7); i < n && e < 1; i++) { float a = i * 2.4f + 0.02f * t, r = 1.5f + 5.6f * rnd(i, 71), k = smooth((t - 14 - i) / 6) * (1 - 0.3f * f); m.sign(SOFT, false, cos(a) * r + sway * 6, 0.05f + 0.004f * i, cz + sin(a) * r + sway * 9, 0, 1, 0, (0.55f + 0.5f * rnd(i, 72)) * (1 - 0.3f * f), i, alpha(i % 4 == 0 ? BLUE : i % 4 == 1 ? ROSE : i % 4 == 2 ? GOLD : 0xFFFFFFFF, 0.85f * k)); }
        }
        if (e > 0) {
            // the fire of all the candles runs out over the ground, low and uneven: what lies there stays to be seen
            for (int i = 0, n = m.some(26, 14); i < n; i++) { float q = (e - 1.5f * rnd(i, 85)) / (11 + 7 * rnd(i, 86)); if (q <= 0 || q >= 1) continue; float a = TAU * (i + 0.7f * rnd(i, 87)) / n, R = 1.8f + (3.6f + 3.2f * rnd(i, 88)) * ease(q * 1.3f); flame(m, cos(a) * R, 0.02f, cz + sin(a) * R, (2.0f + 1.5f * rnd(i, 89)) * smooth(q * 7) * (1 - q * q), 0.15f, t, i); }
            for (int i = 0, n = m.some(20, 12); i < n; i++) { float a = TAU * i / n + rnd(i, 80), q = e / (17 + 12 * rnd(i, 81)), R = 1.2f + (3 + 3.4f * rnd(i, 82)) * ease(e / 14); if (q < 1) dust(m, i, cos(a) * R, 0.3f + 0.8f * rnd(i, 83) * ease(q * 1.5f), cz + sin(a) * R, (0.55f + 0.75f * rnd(i, 84)) * smooth(e / 2), i % 3 == 0 ? 0xFFFFD9A6 : 0xFFFFB6D0, WINE, 1 - smooth((q - 0.45f) / 0.55f)); }
            if (e < 8) { float o = ease(e / 3), g = 1 - fell(e / 8); m.sprite(SPARK, false, 0, 2.4f, cz, 6.2f * o * g, 0.2f, alpha(GOLD, 0.9f)); m.halo(0, 2.2f, cz, 0.6f, 6 * o, alpha(0xFFFF7A7A, 0.8f * g)); }
            for (int i = 0, n = m.some(16, 10); i < n; i++) {                   // cut crystal and candle ends, thrown out, they hop once
                float a = TAU * (i + 0.6f * rnd(i, 90)) / n, T = 13 + 7 * rnd(i, 91), q = e / T, R = 1.4f + (3.6f + 3.4f * rnd(i, 92)) * Math.min(1.12f, q), H = 2.4f + 2.6f * rnd(i, 93), Y = q < 1 ? 1.2f * (1 - q) + 4 * H * q * (1 - q) * 0.6f : q < 1.35f ? 1.6f * (q - 1) * (1.35f - q) * 8 : 0, s = (i % 2 == 0 ? 1.9f : 1.25f) * (1 - smooth((e - 22 - 8 * rnd(i, 94)) / 6)); if (s < 0.05f) continue;
                float tumble = q < 1.35f ? e * (0.5f + 0.4f * rnd(i, 95)) : T * 1.35f * (0.5f + 0.4f * rnd(i, 95)), flat = smooth((q - 1) * 3); stand(mix(sin(tumble) * cos(a), cos(a), flat), mix(cos(tumble), 0.05f, flat), mix(sin(tumble) * sin(a), sin(a), flat), i); show(m, i % 2 == 0 ? LancerModels.DROP : LancerModels.STUB, cos(a) * R, Y + (i % 2 == 0 ? 0.16f : 0.14f), cz + sin(a) * R, s);
            }
            {                                                                    // one drop rolls away to the caster, spins on its tip, falls over
                float u = clamp(e / 16), roll = ease(u), x = -0.6f - 1.4f * roll, z = cz - 1.5f - 3.6f * roll, top = smooth((e - 14) / 4), fall = fell((e - 27) / 4), k = (1 - gone) * smooth(e / 1.5f); float tilt = mix(1.45f, 0.10f + 0.10f * sin(e), top) + 1.35f * fall, dir = e * mix(0.5f, 1.3f, top) * (1 - 0.0f); if (fall >= 1) dir = 31 * 1.3f; stand(sin(tilt) * cos(dir), cos(tilt), sin(tilt) * sin(dir), e * 1.4f * (1 - fall)); show(m, LancerModels.DROP, x, 1.35f * mix(0.45f, 1, top) * (1 - 0.65f * fall) + 0.1f, z, 2.2f * k); if (e > 14 && e < 30) star(m, x, 0.9f, z, 0.7f * (0.5f + 0.5f * sin(e * 1.7f)), 0, WHITE);
            }
            stars(m, m.some(16, 9), 101, 0, 1, cz, 7.5f, 3.2f, 0.45f, e / 24);
            if (gone > 0 && gone < 1) for (int i = 0, n = m.some(14, 8); i < n; i++) { float a = i * 2.4f, r1 = 4 * rnd(i, 111); star(m, cos(a) * r1, 0.3f + 2.4f * gone * (0.4f + rnd(i, 112)), cz + sin(a) * r1, 0.4f * sin(PI * gone), a, i % 2 == 0 ? GOLD : ROSE); }
        }
        m.hold(-1);
    }

    // ------------------------------------------------------------------ Last Ride of the Carousel: 88 ticks, the horses run from 34 to 64
    private static final int[] COAT = {WHITE, 0xFFFFA2C6, 0xFF98B6FF};
    /** A porcelain horse on its pole; {@code run} 0 = still, 1 = full gallop, {@code beat} = where in its stride. */
    private static void horse(MagicMesh m, float x, float y, float z, float yaw, float roll, float size, int coat, float run, float beat, float clear) {
        float rock = 0.16f * run * sin(beat); turn(yaw, rock, roll); dye = COAT[coat]; if (clear > 0) { glass = clear; tone = 0xFFFFC4DC; }
        only = 0; show(m, LancerModels.HORSE, x, y, z, size); only = 4; hingeY = 0.2f; hingeZ = 0.6f; hinge = 0.14f * run * sin(beat + 0.8f); show(m, LancerModels.HORSE, x, y, z, size); only = 5; hinge = 0; show(m, LancerModels.HORSE, x, y, z, size);
        only = 1; hingeY = -0.18f; hingeZ = 0.55f; hinge = -0.55f * run * sin(beat); show(m, LancerModels.HORSE, x, y, z, size); only = 2; hingeY = -0.10f; hingeZ = -0.62f; hinge = 0.60f * run * sin(beat + 0.5f); show(m, LancerModels.HORSE, x, y, z, size);
        only = 3; hingeY = 0.22f; hingeZ = -0.95f; hinge = -0.45f * run + 0.2f * run * sin(beat * 1.3f); show(m, LancerModels.HORSE, x, y, z, size);
    }
    private static void carousel(MagicMesh m, float t) {
        float gone = smooth((t - 77) / 9), clear = gone > 0 ? 0.95f * (1 - gone) : 0, build = smooth(t / 9), go = smooth((t - 32) / 8) * (1 - smooth((t - 62) / 11));
        if (t >= 87.5f) return;
        // how far it has turned: two halts while the tune is sought, then faster and faster, three rounds in the great ride, slower again
        float ride = clamp((t - 33) / 32), ang = 0.10f * Math.min(t, 5) + 0.07f * Math.max(0, t - 9) + 3 * TAU * mix(ride, smooth(ride), 0.6f), th = 0.35f * ang;
        turn(th, 0, 0); wide = deep = spring(t / 10); tall = build; glass = clear; tone = GOLD; show(m, LancerModels.PLATFORM, 0, 0.01f - 0.35f * (1 - build), 0, 1);
        float cy = mix(8.6f, 4.95f, ease((t - 4) / 13)), open = mix(0.10f, 1, spring((t - 7) / 12));
        if (t > 4) { turn(th, 0, 0); wide = deep = open; tall = mix(1.7f, 1, open) * smooth((t - 4) / 4); glass = clear; tone = PINK; show(m, LancerModels.CANOPY, 0, cy, 0, 1); }
        if (t > 9) { turn(-th * 0.6f, 0, 0); glass = clear; tone = SKY; float k = spring((t - 9) / 8); show(m, LancerModels.CROWN, 0, cy + 0.45f + 1.2f * (1 - k), 0, 0.9f * Math.max(0, k)); }
        for (int i = 0; i < 6; i++) { float up = spring((t - 6 - i * 0.7f) / 8); if (up <= 0.02f) continue; float a = th + TAU * (i + 0.5f) / 6; turn(a, 0, 0); tall = up * 1.12f; glass = clear; tone = GOLD; show(m, LancerModels.COLUMN, sin(a) * 3.62f, 0.40f, cos(a) * 3.62f, 1.03f); }
        // the lamps on the rim: one after the other on, drawn out to bands of light, one after the other off
        for (int i = 0; i < 12; i++) { float on = smooth((t - 15 - i * 0.6f) / 2) * (1 - smooth((t - 70 - i * 0.8f) / 2)), a = th + TAU * i / 12; if (on > 0.03f) { if (i % 2 == 0) m.sprite(SOFT, false, sin(a) * 4.55f * open, cy + 0.10f, cos(a) * 4.55f * open, 0.52f * on, 0, 0xB0FFB040); card(m, KIT, false, 16, 128, 16, 16, sin(a) * 4.52f * open, cy + 0.10f, cos(a) * 4.52f * open, 0.17f * on, 0.17f * on, 0, WHITE); } }
        if (go > 0.03f) for (int k = 0; k < 3; k++) { int n = m.some(6, 6); float a0 = th * 1.0f + k * TAU / 3, lng = 1.7f * go; for (int i = 0; i <= n; i++) { float f = i / (float) n, a = a0 - lng * f; m.point(sin(a) * (4.6f + 0.5f * f), cy + 0.1f - 0.25f * f, cos(a) * (4.6f + 0.5f * f), 0.34f * (1 - f) * go + 0.02f, alpha(k == 0 ? GOLD : k == 1 ? ROSE : BLUE, go * (1 - f))); } m.ribbon(STREAK, false, 1, 0); }
        // six horses: up and down on the platform, then out over everybody, three on a small round, three on a wide one
        for (int i = 0; i < 6; i++) {
            float in = spring((t - 13 - i * 1.5f) / 7); if (in <= 0.02f) continue; float out = smooth((t - 32 - (i % 2) * 1.2f) / 8) * (1 - smooth((t - 63.5f - (i % 2)) / 10)), r = mix(2.65f, i % 2 == 0 ? 5.7f : 9.3f, out), a = TAU * i / 6 + th + 0.65f * (ang - th) * smooth((t - 32) / 8); float beat = t * 0.95f + i * 2.1f, bob = 0.30f * sin(t * 0.28f + i * PI) * (1 - out), y = 2.02f + bob + out * (0.10f + 0.30f * sin(beat + 1)), size = mix(1, 1.42f, out) * in, x = sin(a) * r, z = cos(a) * r;
            float hop = sin(PI * clamp((t - 31.5f) / 7)) * 1.5f + sin(PI * clamp((t - 64) / 9)) * 1.3f; y += hop + 0.12f * out;
            horse(m, x, y, z, a + PI / 2, -0.20f * out, size, i % 3, mix(0.25f, 1, out), beat, clear);
            if (out > 0.05f) {
                int n = m.some(4, 4); float lng = 5.6f / r * out; for (int k = 0; k <= n; k++) { float f = k / (float) n, b = a - 0.10f - lng * f; m.point(sin(b) * r, y + 0.15f - 0.35f * f + 0.22f * sin(f * 7 - t * 0.7f + i) * f, cos(b) * r, (0.62f + 0.5f * f) * (1 - f * f) + 0.03f, alpha(SATIN[i % 3], out * Math.min(1, 1.6f * (1 - f)))); } m.blade(RIBBON, false, 1, -t * 0.02f, 0.25f, 1, 0);
                for (int k = 0; k < 2; k++) { float q = frac(t / 7 + k * 0.5f + i * 0.3f), b = a - (0.4f + 2.2f * q) / r; dust(m, i + k * 3, sin(b) * (r + 0.4f * (k * 2 - 1)), 0.35f + 0.7f * q, cos(b) * (r + 0.4f * (k * 2 - 1)), 0.45f + 0.75f * q, i % 2 == 0 ? 0xFFFFC2D8 : 0xFFFFE3B8, WINE, out * (1 - q) * smooth(q * 6)); }
            }
        }
        // where they break out, and where they come together again
        float e = t - 34.5f; if (e > 0 && e < 16) { float g = 1 - smooth((e - 6) / 10); for (int i = 0, n = m.some(7, 6); i < n; i++) { float a = TAU * i / n, r = 3.8f + 4.2f * ease(e / 11) * (0.75f + 0.4f * rnd(i, 121)); dust(m, i, sin(a) * r, 0.5f + 1.1f * rnd(i, 122) * ease(e / 9), cos(a) * r, (0.9f + 0.6f * rnd(i, 123)) * smooth(e / 2), i % 3 == 0 ? 0xFFAFC2FF : i % 3 == 1 ? 0xFFFFB4D2 : 0xFFFFE0A8, WINE, g); } }
        stars(m, m.some(6, 5), 131, 0, 1.6f, 0, 9.5f, 2.6f, 0.55f, e / 22); stars(m, m.some(16, 9), 135, 0, 3.4f, 0, 6, 2.4f, 0.5f, (t - 64) / 20);
        if (gone > 0) for (int i = 0, n = m.some(12, 7); i < n; i++) { float a = i * 2.4f, r = 1 + 3.2f * rnd(i, 141); star(m, sin(a) * r, 1 + 4 * rnd(i, 142) + 1.4f * gone, cos(a) * r, 0.42f * sin(PI * gone), a, SATIN[i % 3]); }
    }

    // ------------------------------------------------------------------ Comet Charge: 104 ticks, they go at 55, the star breaks at 64
    /** How far they have run: the effect goes with them, so the lane is drawn that much further back. */
    private static float ran(float t) { float u = 1 - clamp((t - 55) / 9); return 9.4f * (1 - u * u); }
    private static final int[] SATIN = {ROSE, BLUE, GOLD}, FOLD = {WINE, NIGHT, AMBER};
    /** A pennant on its post: which way and how hard the wind blows (+1 = to the goal). */
    private static void pennant(MagicMesh m, float x, float y, float z, float size, float blow, float side, float t, boolean blue) {
        float l = 2.1f * size, h = 0.92f * size, k = clamp(Math.abs(blow)), sag = (1 - k) * 0.9f, s = Math.signum(blow);
        for (int i = 0; i <= 5; i++) { float f = i / 5f, wave = sin(t * 0.75f - f * 4.2f + x + z) * 0.24f * f * size, Z = z + s * f * l * (0.35f + 0.65f * k), X = x + side * 0.05f + wave, Y = y - sag * f * f * l * 0.8f + 0.5f * wave;
            for (int j = 0; j < 2; j++) m.node(X, Y - j * h, Z, (blue ? 112.3f : 64.3f) / 256 + f * 47.4f / 256, (128.3f + j * 31.4f) / 256, shade(0x96FFFFFF, 0.94f + 0.22f * cos(t * 0.75f - f * 4.2f + x + z))); }
        m.net(KIT, false, 2);
    }
    /** One satin tail from the head back to the start of the lane: an arched sheet, the picture's folds run along it. */
    private static void satin(MagicMesh m, int k, float head, float foot, float y, float t, float wideness, float settle, float on, boolean light) {
        if (on < 0.02f || head - foot < 0.5f) return; int n = 11; float side = k == 0 ? 0 : k == 1 ? 0.7f : -0.7f;
        for (int i = 0; i <= n; i++) {
            float f = i / (float) n, z = mix(head, foot, f), sway = t * 0.42f - f * 6.5f + k * 2.1f, W = wideness * (0.45f + 0.75f * f) * (1 - 0.35f * f * f), X = side * (0.55f + 1.75f * f) + 0.45f * f * sin(sway), Y = y + (k == 1 ? 1.60f : k == 0 ? 0.35f : -0.95f) * (0.35f + 0.65f * f) + 0.50f * f * sin(sway * 0.8f + 1) - settle * (y - 0.35f + (k == 1 ? 1.45f : k == 0 ? 0.3f : -0.8f));
            float lean = (k == 0 ? 1.35f : 0.95f) + (k == 0 ? 0.35f : 0.75f) * sin(sway * 0.7f + 2) * f + side * 0.4f, cx = cos(lean) * W, cy = sin(lean) * W * (1 - 0.75f * settle), end = Math.min(1, (1 - f) * 5) * on;
            for (int j = 0; j < 4; j++) { float g = j / 1.5f - 1, arch = (1 - g * g) * W * 0.55f; m.node(X + cx * g + sin(lean) * arch * (side == 0 ? 1 : side), Math.max(0.12f + 0.05f * k, Y + cy * g + cos(lean) * arch * 0.6f), z + 0.35f * g * W, (1 + 33.5f * j / 3) / 256, (1 + 33 * frac(0)) / 256 + f * 33 / 256, alpha(light ? blend(SATIN[k], WHITE, 0.45f) : j == 0 || j == 3 ? FOLD[k] : SATIN[k], end * (light ? 0.35f : 1))); }
        }
        m.net(SIGN, light, 4);
    }
    private static void comet(MagicMesh m, float t) {
        if (t >= 104) return;
        float off = -ran(t), rise = smooth((t - 30) / 24), go = clamp((t - 55) / 9), headW = mix(3.0f, 19.0f, go * (0.45f + 0.55f * go)), hz = headW + off, hy = mix(1.15f, 2.15f, smooth((t - 30) / 25));
        m.sigil(SIGN, 0, 0.07f, off, 0, 1, 0, 3.7f, PI, 0.02f, (t - 2) / 27, smooth((t - 55) / 14), 0xFFE83C86, 0xFFFFB52A);
        // the lane: five pairs of posts, one after the other
        for (int i = 0; i < 5; i++) for (int s = -1; s <= 1; s += 2) {
            float w0 = 1.4f + 4.6f * i, t0 = 11 + 4.4f * i + (s > 0 ? 1.6f : 0), up = spring((t - t0) / 8), pass = 55 + 9 * clamp((w0 + 1) / 21), gone = smooth((t - 70 - i * 2.2f) / 8); if (t < t0 || gone >= 1) continue;
            float hit = t - pass, bend = hit > 0 ? 0.42f * (float) Math.exp(-hit * 0.16f) * cos(hit * 0.55f) : 0, z = w0 + off, x = s * 3.1f; turn(0, 0, 0); stand(s * (0.02f + 0.5f * bend), 1, bend, 0.4f); tall = Math.max(0.01f, 1.36f * up * (1 - gone)); wide = deep = clamp((t - t0) / 3) * (1 - 0.6f * gone);
            show(m, LancerModels.POST, x, 0, z, 1.12f); spot(x, 0, z, 1.12f, 0, 3.18f, 0); float unroll = smooth((t - t0 - 4) / 7) * (1 - gone), face = smooth((t - 42 - i * 0.9f) / 6);      // first the ribbons stream back, then they all turn to the goal
            pennant(m, p[0], p[1], p[2], unroll * 1.05f, mix(-0.85f, 1.0f, face), s, t, (i + (s > 0 ? 1 : 0)) % 2 == 0);
            if (hit > 0 && hit < 6) star(m, p[0], p[1], p[2], 0.9f * (1 - hit / 6), hit, GOLD);
        }
        // light runs along the lane to the point of the lance
        if (t > 26 && t < 57) for (int i = 0, n = m.some(10, 6); i < n; i++) {
            float a = frac((t - 26) / 13 + i * 0.37f), s = i % 2 * 2 - 1, fade = sin(PI * a) * smooth((t - 26) / 6) * (1 - smooth((t - 54) / 3)), z0 = 4 + 12 * rnd(i, 1), h0 = 1 + 3 * rnd(i, 2);
            for (int k = 0; k <= 8; k++) { float f = clamp(a * 1.25f - 0.030f * k), g = f * f; m.point(mix(s * (2.3f + 1.2f * rnd(i, 4)), 0, g) , mix(h0, hy, g) + 1.1f * sin(PI * f) * (0.4f + rnd(i, 3)), mix(z0, hz + 0.6f, g), 0.24f * (1 - k / 8f) + 0.03f, alpha(SATIN[i % 3], fade * (1 - k / 8f))); }
            m.ribbon(STREAK, false, 1, 0);
        }
        if (t > 28 && t < 66) head(m, t, hz, hy, rise, go);
        // three satin tails over the whole lane
        if (t > 55) { float set = smooth((t - 65) / 22), foot = off + 0.4f, end = t < 64 ? hz - 0.6f : hz - 0.8f, on = 1 - smooth((t - 80) / 20); for (int k = 0; k < 3; k++) { satin(m, k, end, foot, 1.95f, t, 1.35f, set, on, false); satin(m, k, end + 0.1f, foot, 2.1f, t + 0.6f, 1.0f, set, on * (1 - set), true); } 
            for (int i = 0, n = m.some(16, 9); i < n; i++) { float f = rnd(i, 21), T = 55 + 9 * f, e = (t - T) / (12 + 20 * rnd(i, 22)); if (e > 0 && e < 1) star(m, 3.2f * (rnd(i, 23) - 0.5f) * (1 + e), 0.4f + 2.6f * rnd(i, 24) * (1 - e * e), 21 * f + off - 0.6f * e, 0.34f * sin(PI * Math.min(1, e * 1.4f + 0.1f)), i + e * 2, i % 3 == 0 ? SKY : i % 3 == 1 ? PINK : GOLD); } }
        // the end of the lane: one great star
        float e = t - 63.5f; if (e > 0) burst(m, t, e, hz, 2.8f);
    }
    /** The head: a crystal heart in rose-gold fire, a blue bow wave in front of it. */
    private static void head(MagicMesh m, float t, float z, float y, float rise, float go) {
        float on = 1 - smooth((t - 63) / 2.5f), s = (0.18f + 0.82f * rise) * (1 + 0.03f * sin(t * 1.3f)), rush = smooth(go * 3), back = mix(1.0f, 2.2f, rush);
        turn(0, 0, t * 0.12f + 4 * go * go); hot = 0.10f * rise + 0.25f * go; tone = 0xFFFFC8DC; show(m, LancerModels.CORE, 0, y, z, 1.65f * s * on);
        m.sprite(SOFT, false, 0, y, z - 0.6f * s - 1.2f * rush, 3.3f * s, 0, alpha(0xFFFF3C86, 0.95f * on * rise)); m.sprite(SOFT, false, 0, y, z + 0.4f * s, 2.0f * s, 0, alpha(0xFFFFB84A, 0.9f * on * rise));
        float R = 2.45f * s;                                                        // the ball of fire, drawn out to a drop when it goes
        m.ring(R * 1.15f, 0.05f, alpha(GOLD, 0.9f * on)); m.ring(R * 0.85f, R * 0.62f, alpha(GOLD, 0.85f * on)); m.ring(R * 0.20f, R * 0.98f, alpha(0xFFFF6A5A, 0.80f * on)); m.ring(-R * 0.5f * back, R * 0.90f, alpha(ROSE, 0.75f * on)); m.ring(-R * 1.0f * back, R * 0.55f, alpha(ROSE, 0.55f * on)); m.ring(-R * 1.7f * back, R * 0.15f, alpha(WINE, 0.05f));
        m.turned(FLAME, false, 0, y, z, 0, 0, 1, m.some(13, 9), 3, 0.32f, -t * 0.05f - go, t * 0.05f, 0, RIM);
        if (rush > 0.02f) {                                                        // the bow wave: two blue skins, open to the back
            float b = rush * on; for (int k = 0; k < 2; k++) { float g = 1 + 0.22f * k, L = 1 + 0.35f * k; int c = k == 0 ? BLUE : SKY; m.ring(4.5f, 0.04f, alpha(k == 0 ? SKY : WHITE, b)); m.ring(4.1f, 1.10f * g, alpha(c, b)); m.ring(2.9f, 2.05f * g, alpha(c, b)); m.ring(0.8f, 2.75f * g, alpha(c, b * 0.95f)); m.ring(-1.9f * L, 3.2f * g, alpha(k == 0 ? NIGHT : BLUE, b * 0.8f)); m.ring(-4.6f * L, 3.35f * g, alpha(NIGHT, 0.02f)); m.turned(k == 0 ? RIBBON : STREAK, false, 0, y, z, 0, 0, 1, m.some(14, 10), 5, 0.22f, -t * 0.09f, k, 0, RIM); }
            m.ring(4.45f, 0.05f, alpha(SKY, b)); m.ring(4.05f, 1.05f, alpha(BLUE, 0.9f * b)); m.ring(2.85f, 2.0f, alpha(BLUE, 0.75f * b)); m.ring(0.7f, 2.7f, alpha(BLUE, 0.45f * b)); m.ring(-2.2f, 3.1f, alpha(NIGHT, 0)); m.turned(SOFT, false, 0, y, z, 0, 0, 1, m.some(10, 8), 0, 0, 0.5f, 0.5f, 0, RIM);
        }
        for (int i = 0, n = m.some(9, 6); i < n; i++) {                            // tongues of fire that lick back
            float a = TAU * i / n + t * 0.10f, r = R * 0.86f, l = (1.2f + 0.9f * sin(t * 0.6f + i * 2)) * back; for (int k = 0; k <= 5; k++) { float f = k / 5f; m.point(cos(a + f * 0.5f) * r * (1 - 0.35f * f), y + sin(a + f * 0.5f) * r * (1 - 0.35f * f), z + 0.5f * s - f * l * s * 1.5f, 0.42f * s * sin(PI * Math.min(1, 0.25f + f * 0.75f)), alpha(blend(i % 3 == 0 ? GOLD : ROSE, WINE, f * 0.6f), on * rise * (1 - 0.6f * f))); } m.ribbon(LICK, false, 1, 0);
        }
    }
    private static void burst(MagicMesh m, float t, float e, float z, float y) {
        float open = ease(e / 7), out = smooth((e - 10) / 15), s = 4.6f * open * (1 + 0.06f * e / 20);
        for (int i = 0, n = m.some(20, 12); i < n; i++) { float a = TAU * i / n, r = 1.2f + 4.6f * ease(e / 14) * (0.7f + 0.5f * rnd(i, 41)), h = 0.8f + 2.6f * rnd(i, 42) * ease(e / 16); if (e < 34) dust(m, i, cos(a) * r, h, z + sin(a) * r * 0.9f, (1.2f + 0.8f * rnd(i, 43)) * open, i % 3 == 0 ? 0xFF9FB6FF : i % 3 == 1 ? 0xFFFFA9CB : 0xFFFFE2A0, i % 3 == 0 ? NIGHT : WINE, 1 - smooth((e - 8 - 8 * rnd(i, 44)) / 16)); }
        if (e < 26) { m.halo(0, y, z, 0.5f, 6.4f * open, alpha(0xFFFF5C9A, 0.8f * (1 - out))); turn(0.5f + e * 0.02f, 0.15f, e * 0.03f); if (e < 11) { hot = 0.25f * (1 - clamp(e / 8)); tone = WHITE; show(m, LancerModels.NOVA, 0, y, z, s); } else { glass = 0.95f * (1 - out); tone = 0xFFFF86B4; show(m, LancerModels.NOVA, 0, y, z, s * (1 + 0.12f * out)); } }
        if (e < 14) { star(m, 0, y, z, 6.2f * open * (1 - fell(e / 14)), 0.12f, GOLD); star(m, 0, y, z, 4.4f * open * (1 - fell(e / 14)), 0.12f + PI / 4, ROSE); }
        stars(m, m.some(20, 12), 51, 0, y, z, 8, 3.4f, 0.55f, e / 26);
    }

    // ------------------------------------------------------------------ Twelve Paces of Crystal: 42 ticks, the thrust lands at 13
    private static final float[] CUT = {0, 1.5f, 3.0f, 4.5f, 6.0f, 7.4f, 8.7f, 10};
    private static void paces(MagicMesh m, float t) {
        float charge = smooth((t - 1) / 9), shot = ease((t - 10.6f) / 2.6f), e = t - 13, wide_ = 1.30f * smooth((t - 10.4f) / 2.4f) * (1 + 0.05f * (float) Math.exp(-Math.max(0, e) * 0.3f) * sin(Math.max(0, e) * 2.2f)), size = mix(0.12f, 1.78f, shot), y = 1.62f, x = -0.18f, z = 1.7f;
        // the light climbs from the pommel to the point
        if (t < 13) { float back = -1.05f * smooth(t / 6), hx = -0.62f, hy = 1.0f, hz = 0.35f + back; for (int k = 0; k < 3; k++) { float c = clamp(charge * 1.25f - 0.12f * k), Z = hz - 0.65f + 3.15f * c; m.sprite(SOFT, false, hx, hy, Z, 0.75f * charge, 0, alpha(k == 0 ? ROSE : k == 1 ? PINK : GOLD, 0.8f * (1 - shot))); star(m, hx, hy, Z, (1.0f - 0.25f * k) * charge * (1 - shot), t * 0.2f + k, k == 0 ? ROSE : GOLD); } star(m, hx, hy, hz - 0.67f, 0.75f * sin(PI * clamp(t / 7)), 0, BLUE);
            for (int i = 0, n = m.some(14, 9); i < n; i++) { float f = frac(t / 8 + i * 0.29f), a = i * 2.4f, r = 2.9f * (1 - f) * (1 - f); m.streak(SPARK, false, hx + cos(a) * r, hy + sin(a) * r * 0.8f, hz + 2.5f * charge + 0.8f * (1 - f), -cos(a) * 0.95f, -sin(a) * 0.76f, 0.2f, 0.20f, alpha(ROSE, 0), alpha(i % 2 == 0 ? ROSE : BLUE, sin(PI * f) * (1 - shot))); } }
        if (t > 10.4f) {
            float pitch = 0.035f; turn(0.012f, pitch, 0.10f * shot); hot = 0.45f * (1 - clamp(e / 3)); tone = PALE; wide = tall = wide_;
            only = 7; deep = 1.05f; float all = 1 - smooth((t - 31) / 6); if (all > 0) { if (all < 1) { glass = all; tone = GOLD; } show(m, LancerModels.GREAT, x, y, z, 1); }
            for (int g = 0; g < 7; g++) {
                float T = 20.5f + (6 - g) * 1.35f, b = t - T; if (b < 0) { turn(0.012f, pitch, 0.10f * shot); hot = 0.45f * (1 - clamp(e / 3)) + 0.5f * smooth((b + 1.6f) / 1.6f); tone = PALE; wide = tall = wide_; deep = size; only = g; show(m, LancerModels.GREAT, x, y, z, 1); continue; }
                float q = b / 11; if (q >= 1) continue; float mid = (CUT[g] + CUT[g + 1]) * 0.5f, R = (0.10f + 0.80f * (float) Math.pow(1 - mid / 10, 0.85)) * wide_; int n = m.some(g < 2 ? 7 : 6, 4);
                for (int i = 0; i < n; i++) { float a = TAU * i / n + g, o = R * 0.75f + 1.9f * ease(q) * (0.5f + 0.7f * rnd(i + g * 9, 151)), Z = z + mix(CUT[g], CUT[g + 1], rnd(i + g * 9, 152)) * size + 0.8f * q; along(cos(a) * (0.35f + q), sin(a) * (0.35f + q) - 0.6f * q, 1, a + b * 0.12f); glass = 0.92f * (1 - smooth((q - 0.35f) / 0.65f)); tone = i % 3 == 0 ? 0xFF6E8CFF : i % 3 == 1 ? 0xFFFF5E9E : 0xFFFFA8CC; show(m, LancerModels.SPLINTER, x + cos(a) * o, y + sin(a) * o - 1.5f * q * q + 0.035f * (Z - z), Z, 1.25f + 0.9f * rnd(i + g * 9, 153)); }
                if (b < 5) star(m, x, y + 0.035f * mid * size, z + mid * size, (0.8f * R + 0.35f) * (1 - b / 5), b * 0.3f, ROSE);
            }
            // the wind of the thrust: two sheets of satin torn along the shaft
            float w0 = 1 - smooth((e - 1) / 9); if (w0 > 0.02f) for (int k = 0; k < 2; k++) for (int L = 0; L < 1; L++) { int n = 12; float s = k * 2 - 1, len = 17.0f * shot; for (int i = 0; i <= n; i++) { float f = i / (float) n, Z = z - 0.6f + len * f, r = 1.75f + 1.1f * smooth(e / 8) + 0.25f * sin(f * 9 + t); for (int j = 0; j < 3; j++) { float a = s * (0.35f + 1.45f * j / 2f) + (s > 0 ? 0 : PI) + 0.8f * f; m.node(x + cos(a) * r * (1 - 0.6f * f), y + sin(a) * r * (1 - 0.6f * f), Z, (1 + 33 * j / 2f) / 256, (1 + 33 * f) / 256, alpha(k == 0 ? ROSE : BLUE, w0 * smooth(t - 11.6f) * sin(PI * clamp(f * 1.05f + 0.03f)))); } } m.net(SIGN, false, 3); }
            if (e > -0.6f && e < 12) { float g = 1 - smooth((e - 3) / 9); star(m, x, y + 0.6f, z + 17.4f * shot, 2.6f * (1 - fell(e / 12)), 0.2f, GOLD); m.sprite(SPARK, false, 0, 1.6f, 5.4f, 3.4f * ease((e + 0.6f) / 2.5f) * (1 - fell(e / 9)), 0.5f, alpha(ROSE, 1));      // dust to both sides, all along the line
                for (int i = 0, n = m.some(18, 10); i < n; i++) { float s = i % 2 * 2 - 1, Z = 2.5f + 16.5f * (i + rnd(i, 161)) / n, late = Math.max(0, e + 1 - Z * 0.05f), X = s * (0.8f + 2.1f * ease(late / 8) * (0.7f + 0.5f * rnd(i, 162))); dust(m, i, X, 0.30f + 0.6f * ease(late / 9) * rnd(i, 163), Z, (0.62f + 0.45f * rnd(i, 164)) * smooth(late / 1.2f), i % 3 == 0 ? 0xFFB4C6FF : 0xFFFFB8D4, WINE, g); }
                for (int i = 0, n = m.some(12, 8); i < n; i++) { float a = TAU * i / n, r = 1.3f + 1.9f * ease((e + 0.5f) / 6) * (0.7f + 0.5f * rnd(i, 166)); dust(m, i + 3, cos(a) * r, 1.7f + sin(a) * r * 0.9f, 5.3f + 3.6f * ease((e + 1) / 7) * (rnd(i, 167) - 0.5f), (0.85f + 0.5f * rnd(i, 168)) * smooth((e + 0.6f) / 1.5f), i % 3 == 0 ? 0xFFFFE0A6 : i % 3 == 1 ? 0xFFFF9CC4 : 0xFFA6BAFF, WINE, g); } }
            stars(m, m.some(16, 9), 171, 0, 1.8f, 5.3f, 4.6f, 2.6f, 0.60f, (e + 0.4f) / 16);
        }
    }

    // ------------------------------------------------------------------ Swan in a Paper Crown: 40 ticks, it goes at 8, brakes at 24
    private static float glide(float t) { float u = 1 - clamp((t - 7) / 9); return 9.2f * (1 - u * u); }
    private static void swan(MagicMesh m, float t) {
        float up = smooth(t / 5), go = smooth((t - 5.5f) / 3), brake = smooth((t - 22) / 5), fold = smooth((t - 31) / 6), e = t - 8, S = 1.42f, clear = fold > 0 ? 0.95f * (1 - smooth((t - 33) / 6)) : 0; if (t > 39.5f) return;
        float y = 1.02f * smooth((t - 1) / 6) + 0.10f * sin(t * 0.8f) * go + 0.30f * brake, pitch = 0.55f * brake - 0.10f * go * (1 - brake), z = -0.15f, thin = Math.max(0.04f, spring((t - 1.5f) / 6) * (1 - 0.96f * fold)), roll = 0.10f * sin(t * 0.45f) * go * (1 - brake);
        // the body: it swells out of the ground light, at the end it is folded flat like paper
        turn(0, pitch, roll); wide = thin; tall = spring((t - 1) / 6) * (1 + 0.25f * fold); glass = clear; tone = 0xFFFFC4DE; show(m, LancerModels.SWAN, 0, y, z, S); spot(0, y, z, S, 0, 0.42f, 1.15f); float nx = p[0], ny = p[1], nz = p[2];
        // the neck: first a question mark, then stretched out over the ground, then thrown back
        float reach = go * (1 - brake), px = nx, py = ny, pz = nz, step = 0.262f * S * mix(0.35f, 1, up);
        for (int i = 0; i <= KNOTS; i++) { float f = i / (float) KNOTS, q0 = mix(-0.9f, 3.0f, smooth(f * 1.02f)), a = f < 0.5f ? mix(0.55f, -0.65f, f * 2) : mix(-0.65f, 1.9f, (f - 0.5f) * 2), b = mix(0.95f, 1.42f, f) + 0.12f * sin(t * 0.8f - f * 3), g = mix(a, b, reach), sw = 0.10f * sin(t * 0.5f + f * 3) * (1 - fold), ty = cos(g), tz = sin(g); knot(i, px, py, pz, sw, ty, tz, 0, tz, -ty); px += sw * step; py += ty * step; pz += tz * step; }
        float hx = line[KNOTS * 9], hy = line[KNOTS * 9 + 1], hz = line[KNOTS * 9 + 2]; plain(); bent = true; wide = S * Math.max(0.05f, thin); tall = S; glass = clear; tone = 0xFFFFC4DE; show(m, LancerModels.NECK, 0, 0, 0, 1);
        float look = mix(-0.10f, 0.02f, reach) - 0.25f * brake; turn(0.05f * sin(t * 0.6f), look, 0); wide = Math.max(0.05f, thin); glass = clear; tone = 0xFFFFC4DE; only = 0; show(m, LancerModels.SWANHEAD, hx, hy + 0.05f, hz + 0.10f, 1.50f * up); only = 1; hingeY = -0.02f; hingeZ = 0.25f; hinge = 0.42f * reach * (0.8f + 0.2f * sin(t * 1.4f)) + 0.3f * brake * (1 - fold); show(m, LancerModels.SWANHEAD, hx, hy + 0.05f, hz + 0.10f, 1.50f * up);
        turn(0.4f, look - 0.08f, 0.20f + 0.05f * sin(t * 0.9f)); wide = Math.max(0.05f, thin); glass = clear; tone = GOLD; show(m, LancerModels.CROWN_, hx, hy + 0.36f, hz + 0.02f, 1.50f * spring((t - 3) / 4));
        // the wings: two strokes, a long glide, both set against the air
        float open = spring((t - 3.5f) / 5) * (1 - 0.92f * fold), beat = 0.55f * sin((t - 6) * 0.80f) * go * (1 - brake) + 0.18f, sweep = 0.10f + 0.65f * (1 - go) - 0.55f * brake; turn(0, pitch, roll); spot(0, y, z, S, 0.62f, 0.42f, 0.45f); float ax = p[0], ay = p[1], az = p[2];
        for (int s = 1; s >= -1; s -= 2) { turn(s * sweep, pitch + 0.15f, roll * 0.5f); wide = s * Math.max(0.03f, open); flap = beat + 0.95f * (1 - go) + 0.75f * brake; glass = clear; tone = s > 0 ? 0xFFFFC4DE : 0xFFD0DCFF; show(m, LancerModels.WING, ax * s, ay, az, S * 0.98f); }
        // two high sheets of satin light from the breast outwards, like the wave at a bow
        float sheet = smooth((t - 6.5f) / 3) * (1 - smooth((t - 23) / 8)); if (sheet > 0.02f) for (int s = 1; s >= -1; s -= 2) for (int k = 0; k < 2; k++) {
            int n = 11; for (int i = 0; i <= n; i++) { float f = i / (float) n, out = 0.7f + 3.7f * (float) Math.pow(f, 0.7) + 0.35f * k, high = (0.45f + 2.7f * sin(PI * Math.min(1, 0.02f + 0.80f * f * f + 0.14f * f))) * sheet * (k == 0 ? 1 : 0.72f), Z = 4.2f - 10.5f * f; for (int j = 0; j < 4; j++) { float g = j / 3f, curl = 1.25f * g * g; m.node(s * (out + curl + 0.16f * sin(f * 8 - t * 0.9f + j)), 0.05f + high * (float) Math.sin(g * 1.35f) / 0.976f, Z - 0.5f * g, (1.5f + 32 * g) / 256, (1 + 33 * f) / 256, alpha(j == 0 ? (k == 0 ? NIGHT : WINE) : j == 3 ? (k == 0 ? SKY : PINK) : k == 0 ? BLUE : ROSE, sheet * Math.min(1, f * 5) * Math.min(1, (1 - f) * 3))); } } m.net(SIGN, false, 4);
        }
        // the hit: a spray of feathers of light in front of the breast
        if (e > 0 && e < 16) { float g = 1 - fell(e / 10); if (e < 10) { m.sprite(SPARK, false, 0, 1.5f, 5.2f, 3.6f * ease(e / 2.5f) * g, 0.2f, alpha(ROSE, 1)); star(m, 0, 1.6f, 5.0f, 2.6f * ease(e / 3) * g, 0.5f, GOLD); }
            for (int i = 0, n = m.some(14, 8); i < n; i++) { float a = TAU * i / n, q = e / 16, r = 0.8f + 2.9f * ease(q * 1.3f) * (0.7f + 0.5f * rnd(i, 181)), Y = 0.7f + 2.6f * rnd(i, 182) * ease(q * 2) - 1.2f * q * q; card(m, KIT, false, 128 + 8 * (i % 6), 107, 8, 21, cos(a) * r, Math.max(0.25f, Y), 5 + sin(a) * r, 0.13f, 0.56f * (1 - fell(q)), a + e * 0.2f, i % 2 == 0 ? 0xFFFFB0D2 : 0xFFA9BEFF); if (i % 2 == 0) dust(m, i, cos(a) * r * 0.9f, 0.5f + 0.7f * q, 5 + sin(a) * r * 0.9f, 1.0f * smooth(e / 2), 0xFFFFC2DA, WINE, 1 - smooth((q - 0.3f) / 0.7f)); } }
        for (int i = 0, n = m.some(9, 6); i < n; i++) { float q = frac(t / 9 + i * 0.37f), s = i % 2 * 2 - 1; star(m, s * (1.2f + 2.6f * q), 0.4f + 1.8f * sin(PI * q), 2 - 8 * q, 0.38f * sin(PI * q) * sheet, i + t * 0.2f, i % 3 == 0 ? GOLD : i % 3 == 1 ? PINK : SKY); }
        if (fold > 0) for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = i * 2.4f; star(m, sin(a) * 0.5f, 0.6f + 2.4f * rnd(i, 191) + fold, cos(a) * 1.8f, 0.42f * sin(PI * clamp((t - 31) / 8.5f)), a, SATIN[i % 3]); }
    }

    // ------------------------------------------------------------------ Handful of Sugar Stars: 44 ticks, six candies, they burst from 14 to 23
    private static final float[] SPOT = {-3.4f, 9.0f, 1.2f, 11.0f, 3.8f, 8.0f, -0.8f, 7.0f, 2.0f, 13.5f, -4.4f, 12.5f}, ROUND = {0, -0.6f, 2.6f, 2.6f, -2.8f, 2.4f, 2.7f, -2.2f, -2.7f, -1.9f, 0.1f, 4.4f};
    private static final int[] CANDY = {0xFFFF5C9E, 0xFF4C7DFF, 0xFFFFC41E, 0xFFF4EEFF, 0xFFFF8FBE, 0xFF7FB0FF}, SHADE = {0xFFB01C62, 0xFF1C2A9C, 0xFFC06A00, 0xFF7C6BC0, 0xFFC0306E, 0xFF2A48C0};
    private static void sweets(MagicMesh m, float t) {
        // the bag: shaken beside the ear, tipped out, it falls to the ground
        float in = spring(t / 2.5f), tip = smooth((t - 5.5f) / 1.8f), drop = clamp((t - 10) / 5), rattle = (t < 5.6f ? 1 : 0) * sin(t * 3.1f), bx = mix(0.92f, 0.62f, tip) + 0.5f * drop, by = mix(2.05f + 0.10f * rattle, 1.75f, tip) - 1.35f * drop * drop, bz = mix(0.20f, 0.95f, tip) + 0.3f * drop, bagOut = 1 - smooth((t - 25) / 7);
        if (bagOut > 0) { turn(0.5f + 0.3f * drop, -0.35f * tip - 1.4f * tip + 0.2f * drop, 0.22f * rattle); if (bagOut < 1) { glass = bagOut; tone = 0xFFFFE0D0; } show(m, LancerModels.BAG, bx, by, bz, 0.92f * in); }
        if (t < 6) for (int i = 0; i < 3; i++) { float a = 0.6f + i * 0.8f, f = frac(t * 0.55f + i * 0.33f); star(m, bx + cos(a) * (0.6f + 0.5f * f), by + 0.3f + sin(a) * (0.6f + 0.5f * f), bz, 0.30f * sin(PI * f), a, CANDY[i]); }
        int foes = m.places > 0 ? Math.min(6, m.foes()) : m.places < 0 ? 6 : 1;
        for (int i = 0; i < 6; i++) {
            int f = i % foes, again = i / foes; float gx = m.places > 0 ? m.place[f * 3] : m.places < 0 ? SPOT[f * 2] : 0, gy = m.places > 0 ? m.place[f * 3 + 1] : 0, gz = m.places > 0 ? m.place[f * 3 + 2] : m.places < 0 ? SPOT[f * 2 + 1] : 7;
            if (foes < 6) { gx += ROUND[again * 2]; gz += ROUND[again * 2 + 1]; }      // fewer foes than candies: the others come down round them
            float T = 14 + i * 1.8f, hit = T - 6.2f, born = 5.6f + i * 0.35f, side = (i - 2.5f), hx = side * 0.85f, hy = 2.15f + 1.05f * sin(PI * (i + 0.5f) / 6) + 0.10f * sin(t * 0.7f + i), hz = 3.9f - 0.62f * i, size, x, y, z, q = (t - hit) / (T - hit); int col = CANDY[i], dark = SHADE[i];
            if (t < born) continue;
            if (t < T) {
                if (q <= 0) { float k = ease((t - born) / 2.6f); size = mix(0.12f, 0.72f, k); x = mix(bx, hx, k); y = mix(by - 0.2f, hy, k) + 0.5f * sin(PI * k); z = mix(bz + 0.5f, hz, k); }
                else { size = 0.72f + 0.20f * q; if (q < 0.70f) { float k = q / 0.70f; x = mix(hx, gx, 0.82f * k); y = mix(hy, gy + 0.6f, k * k) + 0.9f * sin(PI * k) * 0.6f; z = mix(hz, gz, 0.82f * k); } else { float k = (q - 0.70f) / 0.30f; x = mix(hx, gx, 0.82f + 0.18f * k); y = gy + 0.6f + 1.9f * k * (1.45f - k); z = mix(hz, gz, 0.82f + 0.18f * k); } }      // one hop on the ground, then into the foe
                float squash = q > 0.62f && q < 0.80f ? 0.25f * sin(PI * (q - 0.62f) / 0.18f) : 0; turn(i + t * 0.10f, (q > 0 ? 1.4f : 0.12f) * t * 0.35f + i, 0.4f * i); wide = deep = 1 + squash; tall = 1 - squash; dye = col; hot = q > 0 && q < 0.15f ? 0.5f : 0; tone = WHITE;
                m.sprite(SOFT, false, x, y, z, size * 1.5f, 0, alpha(dark, 0.55f)); show(m, LancerModels.SWEET, x, y, z, size);
                if (q > 0) { for (int k = 0; k <= 6; k++) { float b = q - 0.055f * k; if (b < 0) b = 0; float X, Y, Z; if (b < 0.70f) { float g = b / 0.70f; X = mix(hx, gx, 0.82f * g); Y = mix(hy, gy + 0.6f, g * g) + 0.54f * sin(PI * g); Z = mix(hz, gz, 0.82f * g); } else { float g = (b - 0.70f) / 0.30f; X = mix(hx, gx, 0.82f + 0.18f * g); Y = gy + 0.6f + 1.9f * g * (1.45f - g); Z = mix(hz, gz, 0.82f + 0.18f * g); } m.point(X, Y, Z, 0.50f * size * (1 - k / 6.5f) + 0.03f, alpha(k == 0 ? dark : col, 1 - k / 7f)); } m.ribbon(RIBBON, false, 1, 0);
                    if (q < 0.25f) star(m, hx, hy, hz, 1.1f * (1 - q * 4), 0.4f, col); if (q > 0.70f) sugar(m, mix(hx, gx, 0.82f), gy + 0.35f, mix(hz, gz, 0.82f), 0.5f + 1.6f * (q - 0.70f), i, alpha(col, 1 - (q - 0.70f) * 3)); }
            } else {
                float e = t - T, g = e / 15; if (g >= 1) continue; float o = ease(e / 5), on = 1 - smooth((g - 0.30f) / 0.70f), Y = gy + 1.6f + 0.5f * g, big = foes < 6 ? 1.15f : 1.35f;      // the burst: a heap of thick coloured sugar, crumbs hop off it
                if (e < 5) { star(m, gx, Y, gz, 1.45f * big * ease(e / 2) * (1 - e / 5), i, col); }
                // the sugar flies out in five thick points: a star as tall as the foe that stands to you, then sinks
                Y = gy + mix(1.7f, 1.2f, g * g); m.sprite(SMOKE, false, gx, Y, gz, 0.95f * big * o, i, alpha(dark, 0.9f * on)); m.sprite(SMOKE, false, gx, Y + 0.1f, gz, 0.72f * big * o, i * 2, alpha(col, 0.95f * on)); m.facing(gx, Y, gz, see);
                for (int k = 0; k < 5; k++) {
                    float a = PI / 2 + TAU * k / 5 + 0.25f * sin(i * 2.1f), ca = cos(a), sa = sin(a), far = big * (1.9f + 0.35f * g);
                    for (int j = 1; j <= 3; j++) { float w = (j + 0.2f) / 3.2f, r = far * w * o, half = big * (0.80f - 0.20f * j) * o * (1 + 0.4f * g);
                        m.sprite(SMOKE, false, gx + (see[3] * ca + see[6] * sa) * r, Math.max(0.5f * half, Y + (see[4] * ca + see[7] * sa) * r - 0.5f * g * g * w), gz + (see[5] * ca + see[8] * sa) * r, half, a + j, alpha(j == 1 ? dark : j == 2 ? col : blend(col, WHITE, 0.35f), 0.95f * on)); }
                }
                sugar(m, gx, Y, gz, 0.55f * big * o, i * 2, alpha(blend(col, WHITE, 0.3f), 0.8f * on));
                for (int k = 0, c = m.some(5, 3); k < c; k++) { float a = TAU * k / c + i * 1.3f, h = Math.min(1.25f, e / 9), r = 0.6f + 2.4f * h * (0.7f + 0.6f * rnd(k + i * 5, 203)), y1 = h < 1 ? Y * (1 - h) + 7.5f * h * (1 - h) * (0.6f + 0.5f * rnd(k + i * 5, 204)) : 0; turn(a + e * 0.5f, e * 0.7f * (h < 1.2f ? 1 : 0), 0); dye = col; show(m, LancerModels.CRUMB, gx + cos(a) * r, gy + Math.max(0.14f, y1), gz + sin(a) * r, 0.36f * (1 - smooth((g - 0.7f) / 0.3f))); }
            }
        }
    }

    // ------------------------------------------------------------------ The Music Box Opens: 62 ticks, seven clicks, the lid stands at 16
    /** A note out of the sheet (0 rose, 1 blue, 2 gold pair, 3 rose pair). */
    private static void note(MagicMesh m, int which, float x, float y, float z, float size, float turn) { card(m, KIT, false, 32 * which, 224, 32, 32, x, y, z, size, size, turn, WHITE); }
    private static void musicbox(MagicMesh m, float t) {
        if (t >= 61.5f) return;
        float grow = spring((t - 0.5f) / 7), walls = smooth((t - 4) / 7), shut = smooth((t - 47) / 8), gone = smooth((t - 54) / 7), clear = gone > 0 ? 0.95f * (1 - gone) : 0, S = 1.22f, e = t - 16, play = smooth((t - 13) / 4) * (1 - smooth((t - 42) / 12)), slow = t < 40 ? t : 40 + 14 * (1 - (float) Math.exp(-(t - 40) / 14)), base = -0.05f;
        turn(0, 0, 0); wide = deep = grow; tall = Math.max(0.05f, walls) * (1 - 0.35f * shut); glass = clear; tone = 0xFFFFA8C8; only = 0; show(m, LancerModels.BOX, 0, base, 0, S);
        float lid = mix(-1.62f, 0, spring((t - 8) / 8)) - 1.50f * shut * shut; only = 1; tall = grow; wide = deep = grow; hingeY = 1.0f; hingeZ = -2.62f; hinge = -lid; if (t > 6) show(m, LancerModels.BOX, 0, base - S * (1 - tallOf(walls, shut)) * 0.98f, 0, S);
        // the works: a studded drum turns against its comb, at the side the key with its seven clicks
        float in = spring((t - 6) / 6) * (1 - 0.6f * shut), click = Math.min(7, t), key = (float) Math.floor(click) + smooth((click - (float) Math.floor(click)) * 2.2f); if (t > 6) { turn(0, 0, slow * 0.20f); glass = clear; tone = GOLD; show(m, LancerModels.DRUM, 2.35f, 0.95f - 0.5f * shut, -0.2f, 1.05f * in); turn(0, 0, 0); glass = clear; tone = SKY; show(m, LancerModels.COMB, 3.55f - 0.12f, 1.05f - 0.5f * shut, -0.2f, 1.0f * in); }
        turn(PI / 2, 0, key * PI / 3.5f - (t > 16 ? (slow - 16) * 0.05f : 0)); glass = clear; tone = GOLD; show(m, LancerModels.KEY, 3.70f * grow, 0.70f, 1.6f, 1.45f * spring(t / 2.5f)); if (t < 8) star(m, 4.9f, 0.8f, 1.6f, 0.8f * (1 - clamp((click - (float) Math.floor(click)) * 2.5f)), t, GOLD);
        turn(slow * 0.11f, 0, 0); glass = clear; tone = PINK; show(m, LancerModels.TURNTABLE, 0, 0.18f, 0, 1.15f * spring((t - 5) / 6));
        // light out of the mirror, and loops of satin that carry the notes up and round
        if (e > -1) { float g = 1 - fell((e + 1) / 11); if (e < 10) { m.halo(0, 3.6f, -2.8f, 0, 4.6f * ease((e + 1) / 4), alpha(0xFFFF86B4, 0.9f * g)); star(m, 0, 3.7f, -2.5f, 1.7f * ease((e + 1) / 3) * g, 0, GOLD); } }
        for (int i = 0, n = 5; i < n; i++) {
            float T = 13.5f + 5.4f * i, q = (t - T) / 25; if (q <= 0 || q >= 1) continue; float a0 = 0.9f + i * 2.5f, on = smooth(q * 6) * (1 - smooth((q - 0.65f) / 0.35f)); int k0 = 14;
            for (int k = 0; k <= k0; k++) { float f = k / (float) k0, u = Math.max(0, q * 1.55f - 0.55f * f), a = a0 + 2.1f * u, r = 1.5f + 3.3f * smooth(u * 1.2f), loop = 0.55f * smooth(u * 3), ph = f * 9.5f + i; m.point(sin(a) * r + loop * cos(ph) * sin(a) * 0.9f, 1.15f + 2.9f * u + loop * sin(ph), cos(a) * r + loop * cos(ph) * cos(a) * 0.9f, 0.26f * sin(PI * clamp(0.08f + f * 0.92f)), alpha(SATIN[i % 3], on)); }
            m.ribbon(RIBBON, false, 1, -t * 0.02f);
        }
        for (int i = 0, n = m.some(11, 8); i < n; i++) { float T = 13 + 2.6f * i, q = (t - T) / 20; if (q <= 0 || q >= 1) continue; float a = i * 2.4f + 1.9f * q, r = 1.7f + 3.4f * ease(q); note(m, i % 4, sin(a) * r, 1.2f + 2.9f * q + 0.25f * sin(q * 9 + i), cos(a) * r, 0.62f * spring(q * 5) * (1 - smooth((q - 0.8f) / 0.2f)), 0.28f * sin(t * 0.35f + i)); }
        // whoever comes near is turned round and sent away: skirts of satin sweep round the box, close to the ground
        for (int w0 = 0; w0 < 3; w0++) { float q = (t - 15.5f - 9.5f * w0) / 11; if (q <= 0 || q >= 1) continue; float on = smooth(q * 5) * (1 - smooth((q - 0.5f) / 0.5f)) * (w0 == 0 ? 1 : 0.8f), r = 3.9f + 1.5f * ease(q); for (int b = 0; b < 3; b++) { int n = 9; for (int i = 0; i <= n; i++) { float f = i / (float) n, a = b * TAU / 3 + 2.6f * q + w0 + 1.75f * f, h = (w0 == 0 ? 1.9f : 1.35f) * sin(PI * clamp(0.04f + 0.92f * f)); for (int j = 0; j < 3; j++) { float g = j / 2f, R = r + 0.9f * g * g + 0.2f * sin(f * 9); m.node(sin(a) * R, 0.06f + h * g, cos(a) * R, (1.5f + 32 * g) / 256, (1 + 33 * f) / 256, alpha(j == 0 ? FOLD[b] : j == 1 ? SATIN[b] : blend(SATIN[b], WHITE, 0.4f), on)); } } m.net(SIGN, false, 3); } }
        stars(m, m.some(14, 8), 211, 0, 1.2f, 0, 5.2f, 2.6f, 0.45f, e / 20);
        if (gone > 0) for (int i = 0, n = m.some(8, 5); i < n; i++) { float a = i * 2.4f; star(m, sin(a) * 2.6f, 0.4f + 1.6f * rnd(i, 221) + gone, cos(a) * 2.4f, 0.40f * sin(PI * gone), a, SATIN[i % 3]); }
    }
    private static float tallOf(float walls, float shut) { return Math.max(0.05f, walls) * (1 - 0.35f * shut); }

    // ------------------------------------------------------------------ Kaleidoscope: 60 ticks, it clicks at 18, 32 and 46
    /** The seven pieces of one sixth in four pictures: how far out, angle inside the sixth (-1..1), turn, size, depth. */
    private static final float[][] FLOWER = {
        {0.55f, 0, 0, 0.60f, 0.35f, 1.30f, 0.62f, 0.5f, 0.70f, 0.05f, 1.75f, 0, 0, 0.85f, -0.20f, 2.55f, 0.50f, 0.8f, 0.80f, 0.10f, 2.60f, -0.55f, -0.6f, 0.60f, 0.40f, 1.05f, -0.6f, 0.2f, 0.45f, 0.45f, 2.95f, 0, 3.1f, 0.55f, -0.35f},
        {0.95f, 0, 1.57f, 0.72f, 0.20f, 1.75f, 0.85f, -0.3f, 0.62f, 0.45f, 1.55f, 0, 0, 1.00f, 0.00f, 2.35f, 0.95f, 0.0f, 0.95f, -0.25f, 2.70f, 0.05f, 0.0f, 0.95f, 0.30f, 0.60f, 0.9f, 0.6f, 0.42f, 0.55f, 2.20f, -0.45f, 0.9f, 0.50f, 0.50f},
        {0.70f, 0.3f, 0.6f, 0.75f, 0.50f, 1.25f, 0, 3.1f, 0.90f, 0.10f, 2.05f, 0.95f, 0, 0.90f, 0.25f, 2.05f, 0, 0.0f, 0.95f, -0.20f, 2.85f, 0.45f, 0.4f, 0.65f, 0.05f, 1.65f, -0.5f, 0.0f, 0.50f, 0.50f, 2.85f, -0.4f, -0.4f, 0.62f, 0.10f},
        {0.62f, 0, 0, 0.80f, 0.20f, 1.55f, 0.45f, 0.9f, 0.80f, 0.40f, 2.40f, 0, 0, 1.15f, 0.05f, 1.55f, -0.45f, -0.9f, 0.80f, 0.40f, 2.75f, 0.92f, 0.0f, 0.80f, -0.10f, 1.00f, 0.95f, 0.3f, 0.45f, 0.60f, 3.05f, 0.35f, 0.7f, 0.42f, 0.25f}};
    private static final int[] PANE = {0xFFFF4F92, 0xFF3F6BFF, 0xFFFF86B6, 0xFFFFC02E, 0xFFFFFFFF, 0xFF7FA2FF, 0xFFFF6A7E};
    private static final Props.Model[] CUTS = {LancerModels.GLASS0, LancerModels.GLASS1, LancerModels.GLASS0, LancerModels.GLASS2, LancerModels.GLASS1, LancerModels.GLASS2, LancerModels.GLASS0};
    private static void kaleidoscope(MagicMesh m, float t) {
        final float cz = 8; m.hold(cz); if (t >= 59.5f) { m.hold(-1); return; }
        float in = spring((t - 3) / 9), gone = smooth((t - 53) / 6), clear = gone > 0 ? 0.95f * (1 - gone) : 0, fall = smooth((t - 47.5f) / 7), yaw = PI - 0.84f * smooth(0.5f + m.eye(0) / 16) * 2 + 0.84f, pitch = -0.30f, y = 4.0f;
        // its three clicks: before each it winds up a little, then slips round with a jerk
        float c1 = spring((t - 14.5f) / 4), c2 = spring((t - 28.5f) / 4), c3 = spring((t - 42.5f) / 4), step = c1 + c2 + c3, wind = 0.10f * (span(t, 10, 14, 14, 15) + span(t, 24, 28, 28, 29) + span(t, 38, 42, 42, 43)), spin = step * PI / 3 - wind; int from = Math.min(2, (int) clamp((t - 14.5f) / 1f) + (int) clamp((t - 28.5f) / 1f) + (int) clamp((t - 42.5f) / 1f)); if (t >= 42.5f) from = 2; else if (t >= 28.5f) from = 1; else from = 0;
        float k = from == 2 ? smooth((t - 42.5f) / 4) : from == 1 ? smooth((t - 28.5f) / 4) : smooth((t - 14.5f) / 4), e = t < 28 ? t - 18 : t < 42 ? t - 32 : t - 46, flash = e > -1 ? 1 - fell((e + 1) / 9) : 0;
        turn(yaw, pitch, spin * 0.5f); float a0 = sx, a1 = sy, a2 = sz, b0 = ux, b1 = uy, b2 = uz, n0 = fx, n1 = fy, n2 = fz;
        turn(yaw, pitch, spin); wide = tall = 1.52f; deep = 1.02f * Math.max(0.05f, smooth((t - 1) / 8)); glass = clear; tone = GOLD; show(m, LancerModels.TUBE, -n0 * 0.9f, y - n1 * 0.9f, cz - n2 * 0.9f, spring(t / 7));
        // coloured light on the ground and through the air under it
        float seen = in * (1 - fall), R = 1.0f + 0.05f * sin(t * 0.3f) + 0.16f * flash * (e >= 0 ? 1 : 0);
        for (int i = 0; i < 12; i++) { float a = TAU * i / 12 + spin * 0.5f, r = (i % 2 == 0 ? 4.4f : 2.5f) * seen; m.sign(SOFT, false, sin(a) * r, 0.05f + 0.003f * i, cz + cos(a) * r, 0, 1, 0, 1.5f, a, alpha(PANE[i % 4 == 3 ? 3 : i % 3], (0.75f + 0.25f * flash) * seen)); }
        if (seen > 0.03f) { m.sprite(SOFT, false, n0 * -0.6f, y - n1 * 0.6f, cz - n2 * 0.6f, 4.3f * seen, 0, alpha(0xFF3A1458, 0.90f * seen)); if (flash > 0.02f) { m.halo(0, y, cz, 0.8f, 4.8f * R, alpha(PINK, 0.75f * flash * seen)); } }
        for (int s = 0; s < 6; s++) for (int i = 0; i < 7; i++) {
            float[] A = FLOWER[from], B = FLOWER[from + 1]; int o = i * 5; float late = clamp(k * 1.35f - 0.35f * rnd(i, 231)), slip = sin(PI * late), r = mix(A[o], B[o], late), an = mix(A[o + 1], B[o + 1], late), rot = mix(A[o + 2], B[o + 2], late) + slip * 1.9f, size = mix(A[o + 3], B[o + 3], late), d = mix(A[o + 4], B[o + 4], late) + 0.55f * slip * (i % 2 * 2 - 1);
            float mir = s % 2 == 0 ? 1 : -1, a = TAU * s / 6 + an * mir * PI / 6, f0 = smooth((t - 4 - 0.7f * i) / 5), go = clamp(fall * 1.5f - 0.07f * i); r = r * 1.02f * R * mix(0.15f, 1, f0) * (1 - go * go); d = d * 1.5f + 0.7f * (r / 3) * (r / 3) - 5.5f * go * go - 2 * (1 - f0); size *= 1.50f * f0 * (1 - 0.6f * go); if (size < 0.03f || go >= 1) continue;
            float u = sin(a) * r, v = cos(a) * r, X = a0 * u + b0 * v + n0 * d, Y = a1 * u + b1 * v + n1 * d, Z = a2 * u + b2 * v + n2 * d, g = a + rot * mir, U = sin(g), V = cos(g), tx = a0 * U + b0 * V, ty = a1 * U + b1 * V, tz = a2 * U + b2 * V, tilt = 0.16f * sin(t * 0.25f + i * 1.9f) + slip * 0.8f;
            basis(n0 + tx * tilt, n1 + ty * tilt, n2 + tz * tilt, tx, ty, tz); dye = PANE[i]; hot = 0.30f * flash; tone = WHITE; show(m, CUTS[i], X, y + Y, cz + Z, size);
        }
        if (t > 14 && flash > 0.02f && e >= -1) { for (int i = 0; i < 6; i++) { float a = TAU * i / 6 + spin * 0.5f, r = 2.2f + 2.0f * ease((e + 1) / 8), u = sin(a) * r, v = cos(a) * r; star(m, a0 * u + b0 * v + n0, y + a1 * u + b1 * v + n1, cz + a2 * u + b2 * v + n2, 0.95f * flash, a, i % 3 == 0 ? GOLD : i % 3 == 1 ? ROSE : BLUE); }
            for (int i = 0, n = m.some(9, 6); i < n; i++) { float a = TAU * i / n, r = 1.4f + 3.4f * ease((e + 1) / 8); dust(m, i, sin(a) * r, 0.5f, cz + cos(a) * r, 0.95f * smooth((e + 1) / 2), i % 3 == 0 ? 0xFFB4C6FF : i % 3 == 1 ? 0xFFFFB0D0 : 0xFFFFE0A0, i % 3 == 0 ? NIGHT : WINE, flash * 0.9f); } }
        if (gone > 0) stars(m, m.some(10, 6), 241, -n0 * 3, y - n1 * 3, cz - n2 * 3, 2.4f, 1.6f, 0.45f, gone);
        m.hold(-1);
    }

    // ------------------------------------------------------------------ Firework With a Heart: 54 ticks, it bursts at 24
    /** The rocket's way: from the lance up in a wobbling curve, a stop over the spot, straight down. Into {@link #p}. */
    private static void flight(float t) {
        float a = clamp((t - 7.5f) / 9.5f), up = 1 - (1 - a) * (1 - a), dive = fell((t - 20.2f) / 3.8f), wob = sin(PI * a); p[0] = mix(-1.05f, 0, up) + 0.95f * wob * sin(a * 9.5f); p[1] = mix(1.55f, 6.3f, up) + 0.35f * wob * sin(a * 13) - 1.6f * dive; p[2] = mix(0.85f, 8, up) + 0.6f * wob * cos(a * 9.5f);
    }
    private static float heartX(float a) { float s = sin(a); return s * s * s; }
    private static float heartY(float a) { return (13 * cos(a) - 5 * cos(2 * a) - 2 * cos(3 * a) - cos(4 * a)) / 16; }
    private static void heart(MagicMesh m, float cx, float cy, float cz, float half, float grow, float t, float e, int col, int dark, int hem, float on, float depth, float nx, float nz, int trails) {
        // trails of thick light from the middle to the edge, they hang and drip; round them the edge itself, a full band
        for (int i = 0; i < trails; i++) { float a = TAU * (i + 0.5f) / trails, X = heartX(a), Y = heartY(a), hang = 0.0045f * e * e, bulge = depth * (i % 3 - 1); for (int k = 0; k <= 6; k++) { float f = 0.30f + 0.70f * k / 6f, g = f * grow, lag = (1 - f) * hang * 0.4f; m.point(cx + nz * X * half * g + nx * bulge * sin(PI * f), cy + Y * half * g - hang * f * f * 0.5f - lag, cz - nx * X * half * g + nz * bulge * sin(PI * f), (0.10f + 0.34f * f) * half / 4 * 1.25f, alpha(k < 2 ? dark : col, on * smooth(f * 2.2f - 0.5f))); } m.ribbon(RIBBON, false, 1, 0); }
        for (int b = 0; b < 2; b++) { int n = 40; for (int i = 0; i <= n; i++) { float a = TAU * i / n, X = heartX(a), Y = heartY(a), s = half * grow * (b == 0 ? 1 : 0.985f), sag = 0.0013f * e * e * (1 - 0.5f * cos(a)); m.point(cx + nz * X * s + nx * (b == 0 ? -0.12f : 0.12f), cy + Y * s - sag, cz - nx * X * s + nz * (b == 0 ? -0.12f : 0.12f), (b == 0 ? 0.62f : 0.36f) * half / 4 * (1 + 0.10f * sin(a * 5 + t * 0.7f)), alpha(b == 0 ? dark : col, on)); } m.ribbon(RIBBON, false, 1, 0); }
        for (int i = 0, n = m.some(trails, trails / 2); i < n; i++) { float a = TAU * (i + 0.5f) / n, q = frac(e / 13 + i * 0.37f), X = heartX(a), Y = heartY(a); if (e > 2) m.streak(SPARK, false, cx + nz * X * half * grow, cy + Y * half * grow - 3.0f * q * q - 0.2f, cz - nx * X * half * grow, 0, 0.55f + 0.8f * q, 0, 0.17f, alpha(hem, 0), alpha(hem, on * (1 - q))); }
    }
    private static void firework(MagicMesh m, float t) {
        final float cz = 8; float look = PI - 0.86f * (2 * smooth(0.5f + m.eye(0) / 16) - 1), nx = sin(look), nz = cos(look);      // the way the heart looks: to the caster, and to the side you stand on
        if (t < 24.4f) {
            boolean lean = t < 7.5f; flight(t + 0.5f); float qx = p[0], qy = p[1], qz = p[2]; flight(t); float x = p[0], y = p[1], z = p[2], in = spring(t / 3.5f), turnOver = smooth((t - 17) / 3.0f), dx = qx - x, dy = qy - y, dz = qz - z; if (t > 15.5f) { float k = smooth((t - 15.5f) / 1.5f); dx = mix(dx, 0.35f * sin(turnOver * PI), k); dy = mix(dy, cos(turnOver * PI), k); dz = mix(dz, 0.25f * sin(turnOver * PI), k); }
            if (lean) { dx = -0.10f; dy = 1; dz = -0.16f + 0.03f * sin(t * 2.5f); y += -0.25f + 0.04f * sin(t * 3); }
            float S = (lean ? 0.62f : mix(0.62f, 1.15f, smooth((t - 7.5f) / 5))) * in, fat = 1 + 0.10f * span(t, 17, 18.5f, 18.5f, 20) * sin(t * 2.4f); stand(dx, dy, dz, t < 7.5f ? 0.8f : t * 0.25f); wide = deep = 1.15f * fat; show(m, LancerModels.ROCKET, x, y, z, S); wide = deep = 1; show(m, LancerModels.STICK, x, y, z, S); spot(x, y, z, S, 0, -1.15f, 0); float bx = p[0], by = p[1], bz = p[2];
            // the fuse spits, then the golden tail
            if (t > 2) for (int i = 0, n = lean ? 6 : 3; i < n; i++) { float a = i * 2.4f + t * 1.7f, f = frac(t * 0.7f + i * 0.31f); star(m, bx + cos(a) * 0.45f * f, by - 0.1f - 0.35f * f + 0.2f * sin(a), bz + sin(a) * 0.45f * f, (lean ? 0.34f : 0.6f) * (1 - f * 0.7f), a, i % 2 == 0 ? GOLD : PALE); }
            if (!lean) { for (int L = 0; L < 2; L++) { int n = 16; for (int k = 0; k <= n; k++) { float T = Math.max(7.5f, t - k * 0.62f); flight(T); float g = k / (float) n; m.point(k == 0 ? bx : p[0], (k == 0 ? by : p[1] - 0.9f) - 0.9f * g * g, k == 0 ? bz : p[2], (L == 0 ? 0.52f : 0.24f) * (0.5f + g) * (1 - g * g) + 0.02f, alpha(L == 0 ? blend(AMBER, ROSE, g) : CREAM, (1 - g))); } m.ribbon(L == 0 ? FLAME : STREAK, false, 3, t * 0.12f); }
                for (int i = 0, n = m.some(14, 8); i < n; i++) { float age = frac(t / 7 + i * 0.41f) * 7, T = t - age; if (T < 7.6f) continue; flight(T); star(m, p[0] + 0.5f * (rnd(i, 251) - 0.5f) * age * 0.4f, p[1] - 0.8f - 0.10f * age * age * 0.5f, p[2] + 0.5f * (rnd(i, 252) - 0.5f) * age * 0.4f, 0.34f * (1 - age / 7), i + age, GOLD); } }
            if (t > 7 && t < 14) { float q = (t - 7) / 7; for (int i = 0; i < 5; i++) dust(m, i, -1.05f + 0.8f * cos(i * 1.3f) * q, 0.5f + 0.4f * rnd(i, 255), 0.85f + 0.8f * sin(i * 1.3f) * q, 0.4f + 0.6f * q, 0xFFFFD9B0, WINE, 0.9f * (1 - q)); }
        }
        m.hold(cz); float e = t - 24;
        if (e > 0) {
            float grow = 0.10f + 0.90f * ease(e / 6) + 0.05f * smooth(e / 24), on = 1 - smooth((e - 13) / 14), cy = 4.95f - 0.012f * e * e * 0.3f;
            if (on > 0.02f) { m.sprite(SOFT, false, nx * -0.5f, cy, cz - nz * 0.5f, 4.6f * grow, 0, alpha(0xFFFF3C86, 0.55f * on)); heart(m, 0, cy, cz, 3.95f, grow, t, e, ROSE, WINE, GOLD, on, 0.7f, nx, nz, m.some(22, 14)); heart(m, nx * 0.55f, cy + 0.15f, cz + nz * 0.55f, 1.85f, (0.10f + 0.90f * ease((e - 1.5f) / 6)) * (e > 1.5f ? 1 : 0), t + 9, e, BLUE, NIGHT, SKY, on, 0.35f, nx, nz, m.some(12, 8)); }
            if (e < 7) { m.sprite(SPARK, false, 0, cy, cz, 5.0f * ease(e / 2) * (1 - fell(e / 7)), 0.3f, alpha(GOLD, 1)); m.halo(0, cy, cz, 0.5f, 5.5f, alpha(PINK, 0.8f * (1 - e / 7))); }
            for (int i = 0, n = m.some(26, 15); i < n; i++) { float a = i * 2.4f, q = (e - 6 * rnd(i, 261)) / (15 + 7 * rnd(i, 262)); if (q <= 0 || q >= 1) continue; float r = 4.6f * (float) Math.sqrt(rnd(i, 263)); star(m, cos(a) * r, Math.max(0.12f, 5.6f * (1 - q * q) * (0.6f + 0.5f * rnd(i, 264))), cz + sin(a) * r, 0.40f * (1 - 0.6f * q), a + e * 0.3f, i % 3 == 0 ? BLUE : i % 3 == 1 ? GOLD : ROSE); }
            for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = TAU * i / n, q = (e - 3) / 14; if (q > 0 && q < 1) dust(m, i, cos(a) * (1.2f + 3.2f * ease(q)), 0.5f, cz + sin(a) * (1.2f + 3.2f * ease(q)), 0.95f * smooth(q * 5), i % 2 == 0 ? 0xFFFFB6D2 : 0xFFFFE0A4, WINE, 1 - smooth((q - 0.4f) / 0.6f)); }
            // the stick comes down last, turning over, and stays lying
            float s = clamp((e - 2) / 17), spinS = Math.min(e, 19) * 0.52f, lie = smooth((e - 17) / 3), out = 1 - smooth((t - 48) / 5); if (out > 0) { stand(mix(sin(spinS), 0.9f, lie), mix(cos(spinS), 0.02f, lie), mix(0.4f * sin(spinS), 0.5f, lie), 0.8f); if (out < 1) { glass = out; tone = 0xFFFFD8B0; } show(m, LancerModels.STICK, 1.2f * s, Math.max(0.12f, mix(cy + 1.6f, 0.12f, s * s)), cz - 1.6f * s, 0.95f); }
        }
        m.hold(-1);
    }

    // ------------------------------------------------------------------ First Prize for Everyone: 54 ticks, the prizes are pinned on at 20
    private static final float[] FRIENDS = {3.2f, 3.4f, -3.4f, 2.6f, 0.6f, 6.0f, -4.6f, -2.0f, 4.4f, -1.6f};
    /** {@code tail}: how long its two ribbons are, 1 = as they were cut; shorter = the great one, they hang from its lower edge over the front of the cushion. */
    private static void rosette(MagicMesh m, float x, float y, float z, float size, float open, float spin, float t, int i, float clear, float tail) {
        turn(0, 0, 0); m.facing(x, y, z, see); float yaw = (float) Math.atan2(see[0], see[2]), pitch = 0.35f * (float) Math.asin(Math.max(-1, Math.min(1, see[1]))); 
        turn(yaw, pitch, spin); if (clear > 0) { glass = clear; tone = PINK; } wide = tall = open; only = 0; show(m, LancerModels.ROSETTE, x, y, z, size); turn(yaw, pitch, -spin * 0.7f); if (clear > 0) { glass = clear; tone = SKY; } wide = tall = open; only = 1; show(m, LancerModels.ROSETTE, x, y, z, size); turn(yaw, pitch, 0.06f * sin(t * 0.3f + i)); if (clear > 0) { glass = clear; tone = GOLD; } only = 2; show(m, LancerModels.ROSETTE, x, y, z, size);
        turn(yaw, pitch, 0.16f * sin(t * 0.45f + i * 1.4f)); if (clear > 0) { glass = clear; tone = PINK; } deep = 1 + 1.6f * sin(t * 0.55f + i); tall = (0.35f + 0.65f * clamp(open)) * tail; only = 3; if (tail < 1) { m.facing(x, y, z, see); x += see[0] * 1.45f; z += see[2] * 1.45f; y -= 0.72f * size * open; } show(m, LancerModels.ROSETTE, x, y, z, size);
    }
    /** How far the cushion has risen from the hand to its place over the group. */
    private static float risen(float t) { return smooth((t - 7.5f) / 8.5f); }
    private static void prize(MagicMesh m, float t) {
        if (t >= 53.5f) return; float up = spring((t - 1.5f) / 6), end = smooth((t - 44) / 8), clear = end > 0 ? 0.95f * (1 - end) : 0, high = risen(t), bob = 0.10f * sin(t * 0.3f), cy = mix(1.15f, 3.75f, high) + bob, cz = mix(0.95f, 1.0f, high);
        // the short fanfare: three rays of gold and a flourish of notes
        if (t < 13) for (int i = 0; i < 3; i++) { float q = (t - 0.5f - i * 1.4f) / 7; if (q > 0 && q < 1) { float a = -0.7f + 0.7f * i; for (int k = 0; k <= 5; k++) { float f = k / 5f; m.point(sin(a) * (0.6f + 2.6f * f * ease(q)), 1.9f + 2.3f * f * ease(q) + 0.25f * sin(f * 5), 0.4f, 0.10f + 0.34f * f, alpha(i == 1 ? GOLD : i == 0 ? ROSE : BLUE, (1 - q) * (1 - 0.7f * f))); } m.ribbon(RIBBON, false, 1, 0); note(m, i == 1 ? 2 : i, sin(a) * (1.2f + 2.2f * ease(q)), 2.4f + 2.0f * ease(q), 0.4f, 0.42f * sin(PI * q), a * 0.4f); } }
        // the cushion carries the one great prize up over all of them; at 20 it opens like a sun
        turn(0.25f * sin(t * 0.12f), 0.08f, 0.05f * sin(t * 0.4f)); if (clear > 0) { glass = clear; tone = SKY; } show(m, LancerModels.CUSHION, mix(0.12f, 0, high), cy, cz, mix(1.35f, 3.1f, high) * up);
        float E = t - 20, big = mix(0.45f, 1.60f, smooth((t - 9) / 8)) * smooth((t - 7) / 3) + 0.40f * spring((E + 1) / 5) * (E > -1 ? 1 : 0), wide0 = E < -1 ? 0.62f + 0.05f * sin(t * 0.8f) : 0.62f + 0.50f * spring((E + 1) / 4) + 0.03f * sin(E * 0.5f), gy = cy + 0.42f + 1.02f * big * wide0;
        if (big > 0.02f) {
            float sun = smooth((E + 1.5f) / 3) * (1 - smooth((t - 42) / 9)), beat = 1 + 0.10f * (float) Math.exp(-Math.max(0, E) * 0.2f) * sin(E * 1.3f);
            if (sun > 0.02f) {
                m.facing(0, gy, cz, see); float bx = -see[0] * 0.5f, by = -see[1] * 0.5f, bz = cz - see[2] * 0.5f; int rays = m.some(14, 10);
                for (int j = 0; j < rays; j++) { float a = TAU * j / rays + t * 0.02f, r0 = big * 0.9f, r1 = big * (j % 2 == 0 ? 2.15f : 1.75f) * sun * beat, c = cos(a), s = sin(a); for (int k = 0; k <= 2; k++) { float r = mix(r0, r1, k / 2f); m.point(bx + (see[3] * c + see[6] * s) * r, gy + by + (see[4] * c + see[7] * s) * r, bz + (see[5] * c + see[8] * s) * r, big * (k == 0 ? 0.30f : k == 1 ? 0.24f : 0.01f), alpha(j % 2 == 0 ? (k == 2 ? CREAM : GOLD) : k == 2 ? PINK : ROSE, k == 2 ? 0.8f * sun : sun)); } m.ribbon(SOFT, false, 0, 0.5f); }
            }
            if (E > -1 && E < 20) stars(m, 9, 611, 0, gy, cz, 5.2f, 1.6f, 0.62f, (E + 6) / 26);
            m.facing(0, gy, cz, see); rosette(m, see[0] * 0.5f, gy, cz + see[2] * 0.5f, big, wide0, E < 0 ? 2.2f * smooth((t - 9) / 11) : 2.2f + 0.22f * sin(E * 0.5f) * (float) Math.exp(-E * 0.06f), t, 3, clear, 0.50f);
        }
        int n = m.places > 0 ? Math.min(8, m.places) : m.places < 0 ? 5 : 0;
        for (int i = 0; i <= n; i++) {                                          // the last one is for themselves
            boolean own = i == n; float gx = own ? 0 : m.places > 0 ? m.place[i * 3] : FRIENDS[i * 2], fy0 = own ? 0 : m.places > 0 ? m.place[i * 3 + 1] : 0, gz = own ? 0 : m.places > 0 ? m.place[i * 3 + 2] : FRIENDS[i * 2 + 1], go = 11 + 0.40f * i, T = 20, q = clamp((t - go) / (T - go)), k = q * q * (3 - 2 * q), e = t - T, from = risen(Math.min(t, go)); if (t < 5) continue;
            m.facing(gx, fy0 + 1.25f, gz, see); float px = gx + see[0] * 0.62f, py = fy0 + 1.38f, pz = gz + see[2] * 0.62f, sit = i - n * 0.5f, x0 = 0.12f + 0.24f * sit * (n > 0 ? 3f / Math.max(3, n) : 1), y0 = mix(1.15f, 3.75f, from) + bob + 0.42f + 0.05f * (i % 2), z0 = 1.2f + 0.1f * (i % 2), x = mix(x0, px, k), y = mix(y0, py, k) + 0.9f * sin(PI * k), z = mix(z0, pz, k);
            float open = e < 0 ? mix(0.55f, 0.75f, q) : 0.75f + 0.45f * span(e, 0, 2.5f, 7, 13) * (1 + 0.08f * sin(e * 1.6f)), size = e < 0 ? mix(0.34f * spring((t - 5) / 4), 0.62f, k) : 0.62f + 0.45f * span(e, -0.5f, 2.5f, 8, 15) * (own ? 0.35f : 1); y += 0.95f * Math.max(0, size - 0.62f); if (size < 0.02f) continue;
            if (q > 0 && q < 1) { for (int j = 0; j <= 5; j++) { float b = Math.max(0, q - 0.063f * j), g = b * b * (3 - 2 * b); m.point(mix(x0, px, g), mix(y0, py, g) + 0.9f * sin(PI * g), mix(z0, pz, g), 0.24f * (1 - j / 5.8f) + 0.02f, alpha(i % 2 == 0 ? ROSE : BLUE, 1 - j / 5.8f)); } m.ribbon(RIBBON, false, 1, 0); }
            if (e > -1) {                                                       // warm light through its owner
                float sun = span(e, -1, 2, 8, 16) * (own ? 0.6f : 1); if (sun > 0.02f) m.sprite(SOFT, false, gx, fy0 + 1.1f, gz, 2.2f * sun, 0, alpha(0xFFFF5C9A, 0.75f * sun));
                if (e < 14 && !own) for (int j = 0, c = m.some(4, 3); j < c; j++) { float a = TAU * j / c + i, u = e / 14; star(m, gx + cos(a) * (0.6f + 0.9f * u), fy0 + 0.3f + 2.4f * u * (0.6f + 0.4f * rnd(j + i * 5, 271)), gz + sin(a) * (0.6f + 0.9f * u), 0.34f * sin(PI * clamp(u + 0.05f)), a, j % 2 == 0 ? GOLD : ROSE); }
            }
            rosette(m, x, y, z, size, open, e < 0 ? q * 5 : 5 + 0.30f * sin(e * 0.5f) * (float) Math.exp(-Math.max(0, e) * 0.08f), t, i, clear, 1);
        }
    }
}
