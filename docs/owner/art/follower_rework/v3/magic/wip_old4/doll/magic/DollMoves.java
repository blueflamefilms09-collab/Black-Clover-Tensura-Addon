package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * The attacks of the War-Doll Seraph: a machine that was built to pray. Real built things (DollModels, modelled in Blender) of porcelain, gold and ice glass, and gold and blue light that flows out of them.
 * Blocks, the caster stands at 0 0 0 and looks along +z, its right hand at -x. Nothing is kept between two pictures, nothing is made anew per picture.
 */
final class DollMoves {
    private DollMoves() {}
    static final java.util.Set<String> MOVES = java.util.Set.of("halo_convergence", "resurrection_core", "halo_blade_orbit", "glaive_sweep", "halo_ring_throw", "cathedral_light", "six_wing_tempest");
    static boolean draw(String move, MagicMesh m, float t) {
        if (t <= 0) return MOVES.contains(move);
        switch (move) {
            case "halo_convergence" -> convergence(m, t);
            case "resurrection_core" -> core(m, t);
            case "halo_blade_orbit" -> orbit(m, t);
            case "glaive_sweep" -> organ(m, t);
            case "halo_ring_throw" -> rings(m, t);
            case "cathedral_light" -> cathedral(m, t);
            case "six_wing_tempest" -> tempest(m, t);
            default -> { return false; }
        }
        return true;
    }

    private static final float PI = (float) Math.PI, TAU = PI * 2;
    private static final int KIT = KIT_DOLL, SIGN = SIGN_DOLL, WHITE = 0xFFFFFFFF, IVORY = 0xFFFFF3D2, GOLD = 0xFFFFB92A, AMBER = 0xFFE88A10, PALE = 0xFFFFE48A, NAVY = 0xFF1C2C86, BLUE = 0xFF1F7BE8, ICE = 0xFF4CC2FF, FROST = 0xFFC4F0FF;

    // ------------------------------------------------------------------ tools
    /** The way the next thing is turned: its side, up and front. */
    private static float sx, sy, sz, ux, uy, uz, fx, fy, fz;
    /** For the next things until the next turn: size along their own axes, how far they glow in {@link #tone}, how much of them is there as clear light (0 = painted), one part only (-1 = all), and a joint at depth {@link #joint} that this part folds on. */
    private static float wide, tall, deep, hot, ghost, joint, fold;
    private static int tone, only;
    private static final float[] w = new float[12], at = new float[8], see = new float[10], p = new float[3];
    private static final int[] q = new int[4];

    private static void plain() { wide = tall = deep = 1; hot = ghost = fold = 0; tone = PALE; only = -1; }
    /** Looks along the first direction, its up as near as can be to the second. */
    private static void look(float dx, float dy, float dz, float vx, float vy, float vz) {
        float l = Math.max(1e-5f, len(dx, dy, dz)); fx = dx / l; fy = dy / l; fz = dz / l; sx = vy * fz - vz * fy; sy = vz * fx - vx * fz; sz = vx * fy - vy * fx; l = len(sx, sy, sz);
        if (l < 1e-4f) { sx = fz == 0 && fx == 0 ? 1 : fz; sy = 0; sz = fz == 0 && fx == 0 ? 0 : -fx; l = len(sx, sy, sz); } sx /= l; sy /= l; sz /= l; ux = fy * sz - fz * sy; uy = fz * sx - fx * sz; uz = fx * sy - fy * sx; plain();
    }
    /** Stands on a stalk: its up runs along the direction given, turned round it by {@code spin}. */
    private static void stand(float dx, float dy, float dz, float spin) {
        float l = Math.max(1e-5f, len(dx, dy, dz)); dx /= l; dy /= l; dz /= l; float bx = 1, by = 0, bz = 0; if (Math.abs(dx) > 0.9f) { bx = 0; bz = 1; } float k = bx * dx + bz * dz; bx -= k * dx; by = -k * dy; bz -= k * dz; l = len(bx, by, bz); bx /= l; by /= l; bz /= l;
        float cx = by * dz - bz * dy, cy = bz * dx - bx * dz, cz = bx * dy - by * dx, c = cos(spin), s = sin(spin); sx = bx * c + cx * s; sy = by * c + cy * s; sz = bz * c + cz * s; ux = dx; uy = dy; uz = dz; fx = sy * uz - sz * uy; fy = sz * ux - sx * uz; fz = sx * uy - sy * ux; plain();
    }
    /** Where a thing's own point is in the world, into {@link #p}. */
    private static void spot(float x, float y, float z, float size, float a, float b, float c) { a *= size * wide; b *= size * tall; c *= size * deep; p[0] = x + sx * a + ux * b + fx * c; p[1] = y + sy * a + uy * b + fy * c; p[2] = z + sz * a + uz * b + fz * c; }

    /** Draws a thing with its own zero at x y z, turned as {@link #look} or {@link #stand} left it. Kinds: 1 metal, 2 glass, 3 lit from inside. */
    private static void show(MagicMesh m, Props.Model d, float x, float y, float z, float size) {
        if (size <= 0.01f || ghost < 0) return;
        float ex = m.eye(0), ey = m.eye(1), ez = m.eye(2), W = wide * size, H = tall * size, D = deep * size, fc = cos(fold), fs = sin(fold); boolean flip = W * H * D < 0;
        for (int i = 0; i < d.faces; i++) {
            if (only >= 0 && d.part[i] != only) continue;
            int kind = d.kind[i] & 7;
            for (int k = 0; k < 4; k++) {
                int o = i * 12 + k * 3; float a = d.at[o], b = d.at[o + 1], c = d.at[o + 2];
                if (fold != 0) { float C = c - joint, A = a * fc + C * fs; c = joint + C * fc - a * fs; a = A; }
                a *= W; b *= H; c *= D; w[k * 3] = x + sx * a + ux * b + fx * c; w[k * 3 + 1] = y + sy * a + uy * b + fy * c; w[k * 3 + 2] = z + sz * a + uz * b + fz * c;
            }
            float ax = w[6] - w[0], ay = w[7] - w[1], az = w[8] - w[2], bx = w[9] - w[3], by = w[10] - w[4], bz = w[11] - w[5], nx = ay * bz - az * by, ny = az * bx - ax * bz, nz = ax * by - ay * bx, l = len(nx, ny, nz);
            if (l < 1e-7f || w[1] < -0.2f && w[4] < -0.2f && w[7] < -0.2f && w[10] < -0.2f) continue;
            if (flip) l = -l; nx /= l; ny /= l; nz /= l;
            float vx = ex - (w[0] + w[6]) * 0.5f, vy = ey - (w[1] + w[7]) * 0.5f, vz = ez - (w[2] + w[8]) * 0.5f, v = 1 / Math.max(1e-3f, len(vx, vy, vz)); vx *= v; vy *= v; vz *= v; float face = nx * vx + ny * vy + nz * vz;
            if (face <= 0) continue;
            float lit = kind == 3 ? 1.08f : kind == 2 ? 0.92f + 0.14f * ny + 0.10f * (nx - nz) : 0.80f + 0.20f * ny + 0.13f * (nx * 0.6f - nz * 0.8f), hx = vx + 0.36f, hy = vy + 0.78f, hz = vz - 0.51f, shine = kind == 1 || kind == 2 ? Math.max(0, (nx * hx + ny * hy + nz * hz) / len(hx, hy, hz)) : 0; shine *= shine; shine *= shine; shine *= shine;
            for (int k = 0; k < 4; k++) {
                int c = shade(blend(blend(d.col[i * 4 + k], WHITE, 0.45f * shine * shine), tone, hot), mix(lit + 0.16f * shine, 1.05f, 0.8f * hot));
                if (ghost > 0) c = alpha(blend(tint(c, tone), WHITE, 0.5f * shine), ghost * (1f - 0.55f * face));
                q[k] = c; at[k * 2] = ghost > 0 ? 0.5f : d.uv[i * 8 + k * 2]; at[k * 2 + 1] = ghost > 0 ? 0.5f : d.uv[i * 8 + k * 2 + 1];
            }
            m.node(w[0], w[1], w[2], at[0], at[1], q[0]); m.node(w[3], w[4], w[5], at[2], at[3], q[1]); m.node(w[9], w[10], w[11], at[6], at[7], q[3]); m.node(w[6], w[7], w[8], at[4], at[5], q[2]); m.net(ghost > 0 ? SOFT : KIT, false, 2);
        }
    }
    private static float len(float x, float y, float z) { return (float) Math.sqrt(x * x + y * y + z * z); }
    private static int shade(int c, float k) { return c & 0xFF000000 | Math.min(255, Math.max(0, (int) ((c >> 16 & 255) * k))) << 16 | Math.min(255, Math.max(0, (int) ((c >> 8 & 255) * k))) << 8 | Math.min(255, Math.max(0, (int) ((c & 255) * k))); }
    private static int tint(int c, int d) { return c & 0xFF000000 | (c >> 16 & 255) * (d >> 16 & 255) / 255 << 16 | (c >> 8 & 255) * (d >> 8 & 255) / 255 << 8 | (c & 255) * (d & 255) / 255; }
    /** A machine's way to move: fast, a little too far, and still. */
    private static float click(float x) { x = clamp(x); float y = x - 1; return 1 + 2.6f * y * y * y + 1.6f * y * y; }
    private static float heavy(float x) { x = clamp(x); return x * x; }
    /** One corner drawing of the sigil's sheet, facing you: 0 bead, 1 star, 2 dust, 3 flow. */
    private static void mark(MagicMesh m, int which, boolean light, float x, float y, float z, float hw, float hh, float turn, int col) {
        if (hw < 0.01f || hh < 0.01f || col >>> 24 < 6) return;
        m.facing(x, y, z, see); float c = cos(turn), s = sin(turn), ax = (see[3] * c + see[6] * s) * hw, ay = (see[4] * c + see[7] * s) * hw, az = (see[5] * c + see[8] * s) * hw, bx = (see[6] * c - see[3] * s) * hh, by = (see[7] * c - see[4] * s) * hh, bz = (see[8] * c - see[5] * s) * hh, u0 = which % 2 == 0 ? 0.002f : 0.861f, v0 = which < 2 ? 0.002f : 0.861f, u1 = u0 + 0.137f, v1 = v0 + 0.137f;
        m.node(x - ax - bx, y - ay - by, z - az - bz, u0, v1, col); m.node(x + ax - bx, y + ay - by, z + az - bz, u1, v1, col); m.node(x - ax + bx, y - ay + by, z - az + bz, u0, v0, col); m.node(x + ax + bx, y + ay + by, z + az + bz, u1, v0, col); m.net(SIGN, light, 2);
    }
    /** Sparks of gold and ice thrown off a place over the time e 0..1. */
    private static void sparks(MagicMesh m, int n, int salt, float x, float y, float z, float out, float up, float size, float e) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0; i < n; i++) { float a = TAU * (i + rnd(i, salt)) / n, r = out * (0.4f + 0.7f * rnd(i, salt + 1)) * ease(e), h = up * (0.35f + 0.8f * rnd(i, salt + 2)), s = size * (0.6f + 0.8f * rnd(i, salt + 3)) * (1 - e * e); mark(m, 1, false, x + cos(a) * r, Math.max(0.1f, y + 3.4f * h * e * (1 - e) - 0.4f * e * e), z + sin(a) * r, s, s, a + e * 2, i % 3 == 0 ? BLUE : i % 3 == 1 ? GOLD : IVORY); }
    }
    /** A soft heap of shining dust with a darker foot. */
    private static void dust(MagicMesh m, int i, float x, float y, float z, float half, int col, int dark, float on) { on = clamp(on); if (on < 0.03f) return; y = Math.max(y, 0.7f * half); m.sprite(SMOKE, false, x, y - 0.14f * half, z, half * 1.1f, i * 1.7f, alpha(dark, 0.7f * on)); m.sprite(SMOKE, false, x, y + 0.10f * half, z, half * 0.9f, i * 2.3f + 1, alpha(col, 0.95f * on)); }
    /** A gold chain between two places: two bands across each other. */
    private static void chain(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float half) {
        float dx = x1 - x0, dy = y1 - y0, dz = z1 - z0, l = len(dx, dy, dz); if (l < 0.05f) return; dx /= l; dy /= l; dz /= l; m.facing((x0 + x1) / 2, (y0 + y1) / 2, (z0 + z1) / 2, see);
        float ax = dy * see[2] - dz * see[1], ay = dz * see[0] - dx * see[2], az = dx * see[1] - dy * see[0], k = half / Math.max(1e-4f, len(ax, ay, az)); ax *= k; ay *= k; az *= k; int n = Math.max(1, Math.min(6, Math.round(l / (half * 4.2f))));
        for (int i = 0; i < n; i++) { float f = i * l / n, g = (i + 1) * l / n; m.node(x0 + dx * f - ax, y0 + dy * f - ay, z0 + dz * f - az, 0.3765f, 0.501f, WHITE); m.node(x0 + dx * f + ax, y0 + dy * f + ay, z0 + dz * f + az, 0.4365f, 0.501f, WHITE); m.node(x0 + dx * g - ax, y0 + dy * g - ay, z0 + dz * g - az, 0.3765f, 0.624f, WHITE); m.node(x0 + dx * g + ax, y0 + dy * g + ay, z0 + dz * g + az, 0.4365f, 0.624f, WHITE); m.net(KIT, false, 2); }
    }

    /** The body of the sigil, which light alone would not show on a bright sky: the same drawing in firm gold, blue inside, written round the circle by the same pen. */
    private static void drawing(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float half, float turn, float drawn, float broken) {
        look(dx, dy, dz, 0, 1, 0); float X = sx, Y = sy, Z = sz, a = ux, b = uy, c = uz; final int N = 20;
        for (int k = 0; k < 2; k++) {
            float pen = clamp(drawn * 1.5f - 0.35f * k) * 1.2f, r0 = k == 0 ? 0.62f : 0, r1 = k == 0 ? 1.0f : 0.62f, spin = turn * (k == 0 ? 1 : 1.6f), swell = half * (1 + broken * (k == 0 ? 0.35f : 0.1f));
            for (int i = 0; i <= N; i++) { float g = TAU * i / N, on = clamp((pen - i / (float) N) * 5) * (1 - broken); for (int j = 0; j < 2; j++) { float r = j == 0 ? r0 : r1, C = cos(g + spin) * r * swell, S = sin(g + spin) * r * swell; m.node(x + X * C + a * S, y + Y * C + b * S, z + Z * C + c * S, 0.5f + 0.5f * cos(g) * r, 0.5f - 0.5f * sin(g) * r, alpha(k == 0 ? AMBER : 0xFF1546C8, 0.78f * on)); } }
            m.net(SIGN, false, 2);
        }
    }
    /** A band of light lying on a circle, {@code lean} = how its width stands (0 upright, 1 level, below 0 leaning in); the flow runs round the circle. */
    private static void hoop(MagicMesh m, int tex, float y, float r, float half, float lean, float repeat, float scroll, int col) {
        if (col >>> 24 < 4) return; final int N = 26; float c = (float) Math.sqrt(Math.max(0, 1 - lean * lean));
        for (int i = 0; i < N; i++) { float a = TAU * i / N, b = TAU * (i + 1) / N, u0 = scroll + repeat * i / N, u1 = scroll + repeat * (i + 1) / N; for (int j = 0; j < 2; j++) { float s = j == 0 ? -half : half, v0 = tex == SOFT ? 0.5f : u0, v1 = tex == SOFT ? 0.5f : u1; m.node(cos(a) * (r + s * lean), y + s * c + half * 0.30f * sin(a * 5 + scroll * 20), sin(a) * (r + s * lean), j, v0, col); m.node(cos(b) * (r + s * lean), y + s * c + half * 0.30f * sin(b * 5 + scroll * 20), sin(b) * (r + s * lean), j, v1, col); } m.net(tex, false, 2); }
    }

    /** A clear body of coloured light standing upright, from one ring to another, thicker at its outline. */
    private static void glass(MagicMesh m, float x, float z, float y0, float r0, int c0, float y1, float r1, int c1) {
        final int N = 12; float ex = m.eye(0) - x, ez = m.eye(2) - z, l = Math.max(0.01f, len(ex, 0, ez)); ex /= l; ez /= l;
        for (int i = 0; i <= N; i++) { float g = TAU * i / N, c = cos(g), s = sin(g), f = 1 - 0.55f * Math.abs(c * ex + s * ez); m.node(x + c * r0, y0, z + s * r0, 0.5f, 0.5f, alpha(c0, f)); m.node(x + c * r1, y1, z + s * r1, 0.5f, 0.5f, alpha(c1, f)); }
        m.net(SOFT, false, 2);
    }

    /** A clear jet of coloured light along a direction, three rings: at its mouth, on its way, at its end. */
    private static void jet(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float l0, float r0, int c0, float l1, float r1, int c1, float l2, float r2, int c2) {
        final int N = 6; stand(dx, dy, dz, 0); m.facing(x + dx * l1, y + dy * l1, z + dz * l1, see);
        for (int i = 0; i <= N; i++) { float g = TAU * i / N, c = cos(g), s = sin(g), nx = sx * c + fx * s, ny = sy * c + fy * s, nz = sz * c + fz * s, f = 1 - 0.45f * Math.abs(nx * see[0] + ny * see[1] + nz * see[2]); for (int j = 0; j < 3; j++) { float l = j == 0 ? l0 : j == 1 ? l1 : l2, r = j == 0 ? r0 : j == 1 ? r1 : r2; m.node(x + dx * l + nx * r, Math.max(0.05f, y + dy * l + ny * r), z + dz * l + nz * r, 0.5f, 0.5f, alpha(j == 0 ? c0 : j == 1 ? c1 : c2, f)); } }
        m.net(SOFT, false, 3);
    }

    // ------------------------------------------------------------------ Halo Convergence: 92 ticks, the blades meet at 36
    private static final int BLADES = 12;
    private static void convergence(MagicMesh m, float t) {
        // 1 the drawing over her head: it leans to you, so it is a circle from every side; the halo grows out of it
        float home = smooth((t - 70) / 17), grow = smooth((t - 9) / 13) * (1 - home), high = mix(2.15f, 6.3f, smooth((t - 5) / 14) * (1 - smooth((t - 72) / 15))), sway = 0.06f * sin(t * 0.13f) * grow, flat = smooth((t - 6) / 9) * (1 - smooth((t - 78) / 9));
        float born = clamp((t - 0.5f) / 15), broke = smooth((t - 19) / 10);
        if (broke < 1) { m.facing(0, 5.2f, 0, see); float r = 2.9f + 1.6f * broke; float X = see[0], Y = 0.55f + see[1], Z = see[2]; drawing(m, 0, 5.0f, 0, X, Y, Z, r, t * 0.02f, born, broke); m.sigil(SIGN, 0, 5.0f, 0, X, Y, Z, r, t * 0.02f, 0.16f, born, broke, 0x50FFB92A, 0x504CC2FF); }
        // 2 the halo as a crown wheel
        if (t > 5 && t < 87) {
            float s = mix(0.095f, 1.8f, grow), z = -0.42f * (1 - flat), jolt = t > 36 ? (float) Math.exp(-(t - 36) * 0.22f) * sin((t - 36) * 1.5f) * 0.25f : 0;
            for (int i = 0; i < 8; i++) { stand(sway, flat, (1 - flat) + 0.05f * sin(t * 0.11f) * grow, TAU * i / 8 + t * 0.012f + 0.6f * grow); hot = 0.5f * span(t, 34, 36.5f, 37, 46) + 0.4f * clamp(1 - (t - 5) / 6) + 0.5f * smooth((t - 82) / 5); show(m, DollModels.WHEEL, 0, high + jolt, z, s); }
        }
        // 3 its blades: let down on chains with their points to the ground, turned inward, still, together; afterwards they stand in the ground at the edge of the field and are drawn up again
        float e = t - 36;
        for (int i = 0; i < BLADES; i++) {
            float late = i * 0.35f, a = TAU * i / BLADES + 0.13f, ca = cos(a), sa = sin(a), d = smooth((t - 15 - late) / 7), in = smooth((t - 22 - late * 0.7f) / 7), rush = heavy((t - 32.6f) / 3.4f), go = ease(e / 11), up = smooth((t - 64 - late) / 9);
            if (d <= 0.01f || up >= 1) continue;
            float r, y, dr, dy, size = 1.08f * smooth(d * 2.4f) * (1 - 0.5f * up);
            if (e < 0) { r = mix(mix(8.3f, 7.6f, in), 3.55f, rush); y = mix(mix(5.8f, 4.6f, d), 3.6f, in) + 0.05f * sin(t * 0.5f + i) * in * (1 - rush); y = mix(y, 4.9f, rush); dr = -in; dy = -(1 - in) - mix(0.24f, 0.60f, rush) * in; }
            else { r = mix(3.55f, 8.55f, go); float k = smooth(e / 8); y = mix(4.9f, 3.45f, k) + 1.4f * 4 * clamp(e / 11) * (1 - clamp(e / 11)) + 2.6f * up; dr = -(1 - k) + 0.12f * k; dy = -0.60f * (1 - k) - k; }
            look(ca * dr, dy, sa * dr, -sa, 0, ca); hot = 0.85f * span(t, 34.5f, 36, 37, 43) + 0.35f * rush * (e < 0 ? 1 : 0); tone = i % 2 == 0 ? PALE : FROST; if (up > 0) ghost = 0; show(m, DollModels.SWORD, ca * r, y, sa * r, size);
            spot(ca * r, y, sa * r, size, 0, 0, -0.3f); float cr = 4.8f * mix(0.095f, 1.8f, grow);
            if (e < -3 || up > 0) chain(m, p[0], p[1], p[2], ca * cr, high - 0.5f * grow, sa * cr, 0.13f * (1 - 0.4f * up)); else if (e < 6) { float loose = 1 - clamp((e + 3) / 9); chain(m, ca * cr, high - 0.5f, sa * cr, mix(ca * cr, p[0], loose * 0.5f), mix(high - 1.2f, p[1], loose * 0.5f), mix(sa * cr, p[2], loose * 0.5f), 0.13f * loose); }
            if (rush > 0.05f && e < 3) { float k = rush * (1 - clamp(e / 3)), dl = 1 / len(dr, dy, 0); for (int j = 0; j < 3; j++) { float b = -0.4f - 2.3f * j; m.point(ca * (r + dr * dl * b), y + dy * dl * b, sa * (r + dr * dl * b), j == 1 ? 0.42f : 0.2f, alpha(i % 2 == 0 ? GOLD : BLUE, (0.62f - 0.31f * j) * k)); } m.ribbon(RIBBON, false, 1, -t * 0.3f); }
        }
        if (e < -2 || e > 46) return;
        // 4 the blow: where the points meet a great bell of light swings out over her
        float bell = clamp((e + 0.6f) / 13);
        if (bell > 0 && bell < 1) {
            float s = 0.9f + 1.5f * ease(bell), on = smooth(bell * 9) * (1 - smooth((bell - 0.35f) / 0.65f)), y = 2.6f + 0.5f * bell;
            for (int k = 0; k < 2; k++) { int c = k == 0 ? AMBER : GOLD; float a = (k == 0 ? 0.52f : 0.58f) * on, g = k == 0 ? 1 : 0.95f; m.ring(1.55f * s, 0.05f, alpha(c, a)); m.ring(1.42f * s, 0.55f * s * g, alpha(c, a)); m.ring(0.9f * s, 0.82f * s * g, alpha(c, a)); m.ring(0.1f * s, 1.0f * s * g, alpha(c, a)); m.ring(-0.6f * s, 1.36f * s * g, alpha(PALE, a)); m.ring(-0.95f * s, 1.95f * s * g, alpha(k == 0 ? PALE : FROST, a)); m.turned(k == 0 ? RIBBON : STREAK, false, 0, y, 0, 0, 1, 0, 16, 4, 0.8f, 0, t * 0.02f, 0, EVEN); }
        }
        float star = clamp((e + 1.2f) / 9); if (star > 0 && star < 1) { float k = (1 - star * star) * smooth(star * 9), g = 0.65f + 0.6f * ease(star); m.halo(0, 2.9f, 0, 1.5f, 5.5f * g, alpha(GOLD, 0.45f * k)); mark(m, 1, false, 0, 2.9f, 0, 4.6f * g, 3.4f * g, 0, alpha(GOLD, 0.70f * k)); mark(m, 1, false, 0, 2.9f, 0, 2.6f * g, 2.2f * g, 0.78f, alpha(ICE, 0.75f * k)); mark(m, 1, true, 0, 2.9f, 0, 2.4f * g, 2.0f * g, 0, alpha(WHITE, 0.7f * k)); }
        // 5 the great wave: a thick rolling crest of gold with ice blue in its hollow, out to nine blocks; the flow runs round in it
        float o = clamp((e + 0.6f) / 17);
        if (o > 0 && o < 1) {
            float r = 1.0f + 8.3f * ease(o * 1.15f), h = 1.5f * smooth(o * 7) * (1 - 0.45f * o), on = smooth(o * 9) * (1 - o * o * o), roll = t * 0.02f;
            hoop(m, SOFT, 0.6f * h, r - 1.3f, 1.2f * h, 0.45f, 7, roll, alpha(BLUE, 0.85f * on)); hoop(m, SOFT, 0.75f * h, r + 0.1f, 1.45f * h, -0.35f, 7, -roll, alpha(0xFFFF9A10, 0.95f * on)); hoop(m, SOFT, 1.5f * h, r - 0.35f, 0.9f * h, -0.55f, 7, roll, alpha(GOLD, 0.95f * on)); hoop(m, STREAK, 0.95f * h, r - 0.75f, 1.0f * h, 0.45f, 6, roll * 2, alpha(ICE, 0.62f * on));
            hoop(m, RIBBON, 0.72f * h, r + 0.25f, 0.95f * h, -0.35f, 7, -roll, alpha(PALE, 0.55f * on)); hoop(m, STREAK, 1.35f * h, r - 0.2f, 0.75f * h, -0.55f, 5, roll * 3, alpha(GOLD, 0.70f * on)); hoop(m, RIBBON, 1.78f * h, r - 0.72f, 0.36f * h, -0.85f, 9, roll * 2, alpha(PALE, 0.8f * on));
            int n = m.some(16, 8); for (int i = 0; i < n; i++) { float a = TAU * i / n + 0.2f; dust(m, i, cos(a) * (r + 0.35f), 0.6f + 0.5f * rnd(i, 5), sin(a) * (r + 0.35f), 0.95f * (0.7f + 0.5f * rnd(i, 3)), PALE, AMBER, on * 0.62f); }
        }
        // 6 where a blade went into the ground the light runs back to her
        if (e > 11) for (int i = 0; i < BLADES; i++) {
            float a = TAU * i / BLADES + 0.13f, ca = cos(a), sa = sin(a), k = span(e, 11 + i * 0.35f, 14 + i * 0.35f, 26, 32), f = frac(t * 0.05f + i * 0.37f); if (k <= 0.02f) continue;
            for (int j = 0; j < 2; j++) { m.point(ca * 8.5f, 0.15f, sa * 8.5f, 0.45f, alpha(j == 0 ? AMBER : FROST, 0)); m.point(ca * 8.5f, 1.0f, sa * 8.5f, j == 0 ? 0.42f : 0.2f, alpha(j == 0 ? GOLD : ICE, 0.8f * k)); m.point(ca * 8.5f, 3.2f + 0.5f * f, sa * 8.5f, 0.15f, alpha(j == 0 ? PALE : ICE, 0)); m.ribbon(FLAME, false, 0.7f, -t * 0.05f - i * 0.2f); }
        }
        sparks(m, m.some(22, 8), 11, 0, 3, 0, 8, 1.6f, 0.34f, e / 26);
    }

    // ------------------------------------------------------------------ Resurrection Core: 88 ticks, the heart gives at 30
    private static final float[] FRIENDS = {3.4f, 0, 1.6f, -3.2f, 0, 2.6f, -0.4f, 0, -3.6f};
    private static final float[] bx = new float[14], by = new float[14], bz = new float[14];
    /** One double beat every twelve ticks, the first at 18: 0..1. */
    private static float beat(float t) { float f = frac((t - 6) / 12) * 12; return (float) (Math.exp(-(f - 1) * (f - 1) * 0.9f) + 0.55 * Math.exp(-(f - 4) * (f - 4) * 0.8f)); }
    private static void core(MagicMesh m, float t) {
        float open = smooth((t - 2) / 7) * (1 - smooth((t - 80) / 6)), up = smooth((t - 6) / 15) * (1 - smooth((t - 68) / 13)), on = smooth((t - 5) / 4) * (1 - smooth((t - 83) / 4)), pump = beat(t) * up, y = mix(1.22f, 4.9f, up), z = mix(0.24f, 0.0f, up) + 0.5f * sin(up * PI), size = mix(0.10f, 1.30f, up);
        // 1 the armour over her chest unfolds plate by plate
        for (int i = 0; i < 4; i++) { float k = click((t - 1 - i * 1.4f) / 4) * (1 - click((t - 78 - i * 1.3f) / 4)), a = TAU * (i + 0.5f) / 4, ca = cos(a), sa = sin(a); if (k <= 0.03f) continue; look(ca * k, sa * k, 1.05f - 0.75f * k, ca, sa, 0.4f); hot = 0.25f * open; show(m, DollModels.SHELL, ca * (0.10f + 0.22f * k) - fx * 0.28f, 1.22f + sa * (0.10f + 0.22f * k) - fy * 0.28f, 0.17f + 0.06f * k - fz * 0.28f, 0.20f); }
        if (open > 0.05f && t < 84) { mark(m, 0, false, 0, 1.22f, 0.24f, 0.42f * open, 0.42f * open, 0, alpha(BLUE, 0.9f)); mark(m, 0, true, 0, 1.22f, 0.26f, 0.7f * open, 0.7f * open, 0, alpha(ICE, 0.6f)); if (up > 0.02f && up < 0.98f) { for (int j = 0; j < 2; j++) { for (int i = 0; i <= 8; i++) { float f = i / 8f; m.point(0.14f * sin(f * 6 - t * 0.5f + j * 3) * sin(f * PI), mix(1.22f, y - 1.6f * size, f), mix(0.24f, z, f), (j == 0 ? 0.24f : 0.12f) * (1 - 0.4f * f), alpha(j == 0 ? BLUE : FROST, 0.9f * open)); } m.ribbon(RIBBON, false, 1.2f, -t * 0.12f); } } }
        // 2 the heart in its cage
        if (on > 0) {
            float s = size * on, puff = 1 + 0.17f * pump, turn = 0.30f * sin(t * 0.09f); m.halo(0, y, z, 1.2f, 3.4f * s * (1 + 0.25f * pump), alpha(ICE, 0.55f)); mark(m, 0, false, 0, y, z, 2.7f * s * (1 + 0.2f * pump), 2.7f * s * (1 + 0.2f * pump), 0, alpha(BLUE, 0.28f + 0.3f * pump));
            face(m, y, z, turn); hot = 0.35f * pump; tone = FROST; show(m, DollModels.HEART, 0, y, z, s * puff); face(m, y, z, turn); hot = 0.2f * pump; show(m, DollModels.CAGE, 0, y, z, s * (1 + 0.15f * pump));
        }
        // 3 glass pipes grow out of its valves in clean arcs, one to each ally, and the light is pumped through them
        int n = m.places < 0 || m.places == 0 ? 3 : Math.min(4, m.places); float give = smooth((t - 29) / 3) * (1 - smooth((t - 62) / 6)), grow = ease((t - 15) / 13) * (1 - smooth((t - 60) / 9));
        for (int i = 0; i < n; i++) {
            float X = m.places <= 0 ? FRIENDS[i * 3] : m.place[i * 3], Y = m.places <= 0 ? 0 : m.place[i * 3 + 1], Z = m.places <= 0 ? FRIENDS[i * 3 + 2] : m.place[i * 3 + 2], d = len(X, 0, Z), a = d < 0.6f ? TAU * i / n + 0.6f : (float) Math.atan2(Z, X), ca = cos(a), sa = sin(a), far = Math.max(d, 1.3f); if (d < 0.6f) { X = ca * 1.5f; Z = sa * 1.5f; }
            if (grow > 0.02f) {
                face(m, y, z, 0.30f * sin(t * 0.09f)); float side = ca * sx + sa * sz, front = ca * fx + sa * fz; if (Math.abs(side) > Math.abs(front)) spot(0, y, z, size, side > 0 ? 1.18f : -1.18f, 1.60f, 0); else spot(0, y, z, size, 0, 1.58f, front > 0 ? 0.88f : -0.88f);
                pipe(m, t, i, p[0], p[1], p[2], X, Y + 3.05f, Z, y + 2.1f * size + 0.12f * far, grow, give); }
            float lit = give * (0.75f + 0.25f * pump);
            if (give > 0.02f) {                                               // the ally stands in the light that falls out of the bell, blue inside gold
                glass(m, X, Z, Y + 2.5f, 0.55f, alpha(GOLD, 0.75f * lit), Y + 0.03f, 1.35f, alpha(0xFFFFA516, 0.10f * lit)); glass(m, X, Z, Y + 2.5f, 0.34f, alpha(ICE, 0.95f * lit), Y + 0.03f, 0.85f, alpha(BLUE, 0.35f * lit)); m.ring(2.45f, 0.36f, alpha(WHITE, 0.6f * lit)); m.ring(1.2f, 0.62f, alpha(FROST, 0.55f * lit)); m.ring(0.05f, 0.95f, alpha(ICE, 0)); m.turned(FLAME, false, X, Y, Z, 0, 1, 0, 8, 2, 0.8f, t * 0.07f, 0, 0.1f, EVEN);
                for (int k = 0; k < 4; k++) { float f = frac(t * 0.035f + k * 0.25f + i * 0.1f), b = k * 1.7f + t * 0.05f; mark(m, 1, false, X + cos(b) * 0.75f, Y + 0.2f + 2.2f * f, Z + sin(b) * 0.75f, 0.26f, 0.26f, 0, alpha(k % 2 == 0 ? GOLD : FROST, give * sin(f * PI))); }
            }
        }
        // 4 plates of porcelain close round her like a shell, ring once and open to a flower
        for (int i = 0; i < 6; i++) {
            float k = smooth((t - 22 - i * 0.7f) / 8), shut = smooth((t - 30 - i * 0.3f) / 3) * (1 - smooth((t - 41) / 9)), off = smooth((t - 60 - i) / 9), a = TAU * i / 6 + 0.02f * t * (1 - shut) + 0.5236f, ca = cos(a), sa = sin(a); if (k <= 0.02f || off >= 1) continue;
            float r = mix(1.15f, 0.42f, shut) + 1.2f * (1 - k) + 0.5f * off, lean = mix(0.42f, 0.0f, shut); look(ca, -lean, sa, lean * ca, 1, lean * sa); hot = 0.75f * span(t, 31, 33, 34, 42) + 0.15f * pump; tone = i % 2 == 0 ? PALE : FROST; if (off > 0) ghost = 0.9f * (1 - off); show(m, DollModels.SHELL, ca * r, 0.05f + 0.35f * (1 - shut) + 0.5f * off + 0.06f * sin(t * 0.2f + i), sa * r, k * 1.02f);
        }
        // 5 the great beat: a ring wave of blue and gold from the heart, and the ground answers
        float e = clamp((t - 30) / 13);
        if (e > 0 && e < 1) {
            float r = 1.3f + 6.7f * ease(e), a = smooth(e * 6) * (1 - e * e);
            float Y = mix(y, 0.9f, smooth(e)); hoop(m, SOFT, Y - 0.25f, r - 0.3f, 1.0f, 0.5f, 6, t * 0.02f, alpha(BLUE, 0.9f * a)); hoop(m, SOFT, Y + 0.2f, r, 0.95f, -0.4f, 6, t * 0.02f, alpha(GOLD, 0.95f * a)); hoop(m, STREAK, Y, r, 0.6f, 0, 6, t * 0.04f, alpha(PALE, 0.65f * a)); hoop(m, RIBBON, Y - 0.4f, r - 0.3f, 0.4f, 0.4f, 6, -t * 0.03f, alpha(ICE, 0.7f * a));
        }
        sparks(m, m.some(12, 6), 7, 0, y, z, 5, 1.2f, 0.3f, (t - 30) / 22);
        if (t > 78 && t < 88) { float k = clamp((t - 81) / 6); if (k > 0) { mark(m, 1, false, 0, 1.22f, 0.3f, 1.5f * (1 - k), 1.5f * (1 - k), 0, ICE); mark(m, 1, true, 0, 1.22f, 0.3f, 1.0f * (1 - k), 1.0f * (1 - k), 0.4f, WHITE); } }
    }
    /** The heart turns its broad side to you, so that it is a heart from everywhere; {@code turn} lets it sway. */
    private static void face(MagicMesh m, float y, float z, float turn) { m.facing(0, y, z, see); float l = Math.max(0.01f, len(see[0], 0, see[2])), a = see[0] / l, b = see[2] / l, c = cos(turn), s = sin(turn); if (l < 0.02f) { a = 0; b = 1; } look(a * c + b * s, 0, b * c - a * s, 0, 1, 0); }
    /** A pipe of clear glass from a valve in one clean arc down to the bell over an ally: it grows, and what the heart pumps runs through it in thick beads. */
    private static void pipe(MagicMesh m, float t, int i, float x0, float y0, float z0, float x1, float y1, float z1, float top, float grow, float give) {
        final int N = 12, SIDES = 6; int n = Math.max(2, (int) Math.ceil(N * grow));
        for (int k = 0; k <= n; k++) { float f = Math.min(grow, k / (float) N), g = 1 - f, a = g * g * g, b = 3 * g * g * f, c = 3 * g * f * f, d = f * f * f, qx = mix(x0, x1, 0.30f), qz = mix(z0, z1, 0.30f); bx[k] = a * x0 + b * qx + c * x1 + d * x1; by[k] = a * y0 + b * top + c * top + d * y1; bz[k] = a * z0 + b * qz + c * z1 + d * z1; }
        for (int k = 0; k <= n; k++) {
            int u = Math.max(0, k - 1), v = Math.min(n, k + 1); stand(bx[v] - bx[u] + 1e-4f, by[v] - by[u], bz[v] - bz[u], 0); float bead = give * Math.max(0, sin(k * 1.05f - t * 0.55f + i)), r = 0.17f + 0.07f * bead;
            m.facing(bx[k], by[k], bz[k], see);
            for (int j = 0; j <= SIDES; j++) { float g = TAU * j / SIDES, c = cos(g), s = sin(g), nx = sx * c + fx * s, ny = sy * c + fy * s, nz = sz * c + fz * s, f = Math.abs(nx * see[0] + ny * see[1] + nz * see[2]); m.node(bx[k] + nx * r, by[k] + ny * r, bz[k] + nz * r, 0.5f, 0.5f, alpha(blend(0xFF2F8CE8, WHITE, 0.35f * f), 0.62f - 0.42f * f)); }
        }
        m.net(SOFT, false, SIDES + 1);
        for (int j = 0; j < 2; j++) { float fill = smooth((t - 21) / 8) * (1 - smooth((t - 56) / 6)); for (int k = 0; k <= n; k++) m.point(bx[k], by[k], bz[k], (j == 0 ? 0.20f : 0.11f) * (0.75f + 0.6f * Math.max(0, sin(k * 1.05f - t * 0.55f + i))), alpha(j == 0 ? k % 6 < 3 ? BLUE : AMBER : k % 6 < 3 ? FROST : PALE, fill)); m.ribbon(RIBBON, false, 3, -t * 0.09f); }
        look(1, 0, 0, 0, 1, 0); stand(0, 1, 0, 0.3f * i); hot = 0.3f * give; show(m, DollModels.MOUTH, bx[n], by[n], bz[n], 1.0f * smooth(grow * 3));
    }

    // ------------------------------------------------------------------ Halo Blade Orbit: 46 ticks, the shear at 13
    private static void orbit(MagicMesh m, float t) {
        if (t > 44.5f) return;
        float down = smooth((t - 1.5f) / 5) * (1 - smooth((t - 36) / 7)), y0 = mix(2.12f, 1.35f, down), hub = mix(0.095f, 0.27f, down), e = t - 13;
        for (int i = 0; i < 8; i++) {
            boolean low = i % 2 == 0; float side = low ? 1 : -1, late = i * 0.35f, arm = click((t - 5 - late) / 4) * (1 - click((t - 30 - i * 0.6f) / 4)), knife = click((t - 7.5f - late) / 3.5f) * (1 - click((t - 28 - i * 0.6f) / 3.5f));
            float wind = -0.55f * smooth((t - 7) / 5), cut = 4.1f * ease(clamp((t - 11.6f) / 11)) + 0.02f * t, a = TAU * i / 8 + 0.39f + side * (wind + cut) * down, ca = cos(a), sa = sin(a), y = y0 + (low ? -0.42f : 0.42f) * down;
            stand((1 - down) * 0.05f, down, (1 - down), PI / 2 - a); hot = 0.5f * span(t, 12, 13, 14, 20) + 0.6f * clamp(1 - (t - 1) / 4) * smooth(t) + 0.8f * smooth((t - 41) / 4); show(m, DollModels.WHEEL, 0, y, -0.42f * (1 - down), hub * (1 - 0.6f * smooth((t - 42) / 3.5f)));
            if (arm <= 0.02f) continue;
            float dip = low ? -0.16f : 0.20f; look(ca, dip, sa, -sa * side * 0.88f, 0.48f, ca * side * 0.88f); float r = 5 * hub - 0.05f, L = 0.58f; deep = arm; show(m, DollModels.ARM, ca * r, y, sa * r, L); spot(ca * r, y, sa * r, L, 0, 0, 1.45f); float jx = p[0], jy = p[1], jz = p[2], K = 0.96f;
            look(ca, dip, sa, -sa * side * 0.88f, 0.48f, ca * side * 0.88f); joint = 0.95f; only = 0; show(m, DollModels.KNIFE, jx, jy, jz, K * arm); only = 1; fold = PI * 0.985f * (1 - knife) * side; hot = 0.7f * span(t, 11.5f, 13, 14, 21); tone = low ? PALE : FROST; show(m, DollModels.KNIFE, jx, jy, jz, K * arm);
            // the cut it leaves in the air: a broad bent sheet, thick gold or blue at the edge
            float on = smooth((t - 11.8f) / 1.2f) * (1 - smooth((t - 17) / 8)), len = Math.min(1.5f, (t - 11.4f) * 0.55f) * (1 - 0.6f * smooth((t - 18) / 7)); if (on <= 0.02f || len <= 0.05f) continue;
            for (int k = 0; k < 2; k++) { for (int j = 0; j <= 7; j++) { float f = j / 7f, b = a - side * len * f, g = (1 - f) * on; for (int h = 0; h < 2; h++) { float R = h == 0 ? 2.1f + 0.9f * f : 4.15f + 0.25f * f * k, Y = y + dip * (R - r) + (low ? -0.30f : 0.45f) * (h == 0 ? -0.6f : 1) * (0.3f + f); m.node(cos(b) * R, Math.max(0.06f, Y), sin(b) * R, k == 0 ? 0.5f : h, k == 0 ? 0.5f : f * 1.6f - t * 0.05f, alpha(k == 0 ? low ? 0xFFFFA516 : BLUE : low ? PALE : FROST, g * (h == 0 ? 0.05f : k == 0 ? 0.92f : 0.85f))); } } m.net(k == 0 ? SOFT : STREAK, false, 2); }
        }
        // the shear: where the upper and the lower knives pass each other four stars of steel jump out
        float f = clamp((e + 0.4f) / 7); if (f > 0 && f < 1) { for (int i = 0; i < 4; i++) { float a = PI / 2 * i + 0.62f, k = (1 - f * f) * smooth(f * 7), x = cos(a) * 3.3f, z = sin(a) * 3.3f, g = 0.7f + 0.5f * ease(f); m.halo(x, 1.4f, z, 0.5f, 1.8f * g, alpha(GOLD, 0.4f * k)); mark(m, 1, false, x, 1.4f, z, 1.7f * g, 1.7f * g, 0.1f, alpha(i % 2 == 0 ? GOLD : ICE, 0.9f * k)); mark(m, 1, false, x, 1.4f, z, 0.8f * g, 0.8f * g, 0.5f, alpha(WHITE, 0.8f * k)); }
            float r = 1.2f + 3.6f * ease(f), a = smooth(f * 6) * (1 - f * f); hoop(m, SOFT, 0.55f, r, 0.75f, 0.5f, 5, t * 0.03f, alpha(BLUE, 0.8f * a)); hoop(m, RIBBON, 0.8f, r + 0.1f, 0.5f, -0.3f, 5, t * 0.05f, alpha(PALE, 0.7f * a)); }
        sparks(m, m.some(12, 6), 3, 0, 1.4f, 0, 5, 1.1f, 0.26f, e / 16);
    }

    // ------------------------------------------------------------------ Glaive Sweep: 44 ticks, the organ speaks at 14
    /** Where the halberd is: tick, its point, the way it looks. Printed by glaive_sweep.py's pose. */
    private static final float[] GLAIVE = {3, -0.99f, 1.96f, 0.03f, -0.32f, 0.92f, -0.24f, 5, -1.32f, 1.77f, -0.13f, -0.64f, 0.64f, -0.43f, 7, -1.46f, 1.65f, -0.11f, -0.78f, 0.46f, -0.42f, 10, -1.46f, 1.65f, -0.11f, -0.78f, 0.46f, -0.42f, 11, -1.53f, 1.59f, 0.33f, -0.92f, 0.4f, -0.04f,
        12, -0.46f, 1.4f, 1.46f, -0.1f, 0.1f, 0.99f, 13, 0.56f, 1.44f, 1.13f, 0.68f, 0.19f, 0.71f, 14, 0.83f, 1.46f, 0.84f, 0.86f, 0.22f, 0.46f, 15, 0.86f, 1.46f, 0.79f, 0.88f, 0.22f, 0.42f, 24, 0.86f, 1.46f, 0.79f, 0.88f, 0.22f, 0.42f, 26, 0.83f, 1.54f, 0.71f, 0.89f, 0.32f, 0.32f, 28, 0.65f, 1.77f, 0.58f, 0.8f, 0.58f, 0.13f,
        30, 0.25f, 2.0f, 0.55f, 0.52f, 0.85f, 0.06f, 32, -0.14f, 2.08f, 0.65f, 0.22f, 0.96f, 0.17f, 34, -0.29f, 2.07f, 0.72f, 0.1f, 0.96f, 0.25f, 38, -0.5f, 2.02f, 0.5f, 0, 1, 0.15f};
    private static final int PIPES = 9;
    private static void organ(MagicMesh m, float t) {
        // 1 the blade of the halberd opens as a mechanical wing of five
        float open = click((t - 4) / 5) * (1 - click((t - 30) / 5)), e = t - 14;
        if (open > 0.02f) {
            int k = 0; while (k < GLAIVE.length / 7 - 2 && GLAIVE[(k + 1) * 7] < t) k++; float g = clamp((t - GLAIVE[k * 7]) / (GLAIVE[k * 7 + 7] - GLAIVE[k * 7])); for (int j = 0; j < 6; j++) at[j] = mix(GLAIVE[k * 7 + 1 + j], GLAIVE[k * 7 + 8 + j], g);
            float x = at[0], y = at[1], z = at[2], dx = at[3], dy = at[4], dz = at[5]; look(dx, dy, dz, 0, 1, 0); float X = sx, Z = sz, Y = sy;
            for (int i = 0; i < 5; i++) { float a = (i - 2) * 0.46f * open, c = cos(a), s = sin(a), b = 0.25f; look(dx * c + X * s, dy * c + Y * s, dz * c + Z * s, ux, uy, uz); hot = 0.6f * span(t, 10.5f, 12, 14, 20); tone = PALE; show(m, DollModels.FIN, x - dx * b, y - dy * b, z - dz * b, (0.95f + 0.25f * (2 - Math.abs(i - 2))) * (0.35f + 0.65f * open)); }
        }
        // 2 the sweep itself: a broad sheet of gold bent round her, blue underneath
        float cut = span(t, 10.4f, 12, 14, 20); if (cut > 0.02f) { float to = mix(-1.9f, 1.45f, ease((t - 10.2f) / 4)), from = mix(-1.9f, 1.2f, smooth((t - 12.5f) / 6)); for (int k = 0; k < 2; k++) { for (int j = 0; j <= 14; j++) { float f = j / 14f, a = mix(from, to, f), g = cut * f; for (int h = 0; h < 2; h++) { float r = h == 0 ? 1.3f : 2.75f + 0.2f * k; m.node(sin(a) * r, 1.42f + (h == 0 ? -0.10f : 0.42f - 0.5f * k) + 0.15f * sin(a * 2), cos(a) * r, k == 0 ? h : 0.5f, k == 0 ? f * 2 - t * 0.06f : 0.5f, alpha(k == 0 ? PALE : 0xFFFFA516, g * (h == 0 ? 0.08f : 0.9f))); } } m.net(k == 0 ? STREAK : SOFT, false, 2); } }
        // 3 an organ stands where the blade passed: taller to the middle, white and gold
        for (int i = 0; i < PIPES; i++) {
            float f = (i - 4) / 4f, a = f * 1.12f, ca = cos(a), sa = sin(a), r = 3.45f, x = sa * r, z = ca * r, late = 11.2f + i * 0.28f, up = click((t - late) / 3) * (1 - smooth((t - 25 - (4 - Math.abs(i - 4)) * 0.6f) / 8)); if (up <= 0.02f) continue;
            float high = 1.38f - 0.115f * Math.abs(i - 4) * (1 + 0.12f * Math.abs(i - 4)), blow = span(t, 13.2f + 0.12f * Math.abs(i - 4), 14.2f + 0.12f * Math.abs(i - 4), 17, 24), y = -0.8f + 0.8f * up;
            look(sa, 0, ca, 0, 1, 0); show(m, DollModels.CHEST, x, y, z, 0.98f); look(sa, 0, ca, 0, 1, 0); wide = deep = 1.62f; tall = high * up; hot = 0.35f * blow; show(m, i % 2 == 0 ? DollModels.PIPEW : DollModels.PIPEG, x, y + 0.72f, z, 1);
            // 4 its breath: a short broad burst of light forward out of the mouth, and one up out of the pipe
            if (blow > 0.02f) {
                float go = ease((e + 0.8f) / 4), far = 4.0f * go, my = 0.72f + 0.92f * high, m0 = r + 0.35f, away = smooth((t - 17) / 7); int c = i % 2 == 0 ? 0xFFFFA516 : BLUE, d = i % 2 == 0 ? PALE : FROST;
                float a0 = blow * (1 - away); jet(m, sa * m0, my, ca * m0, sa, 0.05f, ca, far * 0.8f * away, 0.26f + 0.4f * away, alpha(d, a0), mix(far * 0.5f, far * 0.92f, away), 0.50f, alpha(c, 0.74f * blow), far * 1.25f, 0.86f, alpha(c, 0));
                m.point(sa * (m0 - 0.1f), my, ca * (m0 - 0.1f), 0.16f, alpha(WHITE, a0)); m.point(sa * (m0 + far * 0.5f), my + 0.03f * far, ca * (m0 + far * 0.5f), 0.26f, alpha(d, 0.9f * blow)); m.point(sa * (m0 + far * 1.1f), my + 0.05f * far, ca * (m0 + far * 1.1f), 0.34f, alpha(d, 0)); m.ribbon(RIBBON, false, 0.8f, -t * 0.12f);
                float top = y + 0.72f + 3.2f * high * up; jet(m, x, top - 0.08f, z, 0, 1, 0, 0, 0.30f, alpha(d, 0.95f * blow), 0.7f * go, 0.42f, alpha(c, 0.75f * blow), 1.9f * go, 0.72f, alpha(c, 0));
            }
        }
        // 5 all bursts together are one front of sound that rolls over the cone
        float o = clamp((e + 0.3f) / 9); if (o > 0 && o < 1) { float r = 3.9f + 3.6f * ease(o), on = smooth(o * 6) * (1 - o * o); for (int k = 0; k < 2; k++) { float R = r - 0.55f * k, H = (k == 0 ? 3.4f : 2.4f) * (0.7f + 0.3f * o); for (int j = 0; j <= 12; j++) { float f = j / 6f - 1, a = f * 1.2f, g = on * (1 - f * f * f * f); for (int h = 0; h < 3; h++) { float R2 = R + (h == 1 ? 0.45f : h == 2 ? -0.1f : 0); m.node(sin(a) * R2, 0.05f + (k == 0 ? 0 : 0.35f + 0.3f * k) + H * h * 0.5f * (1 - 0.35f * f * f), cos(a) * R2, 0.5f, 0.5f, alpha(k == 0 ? GOLD : BLUE, g * (h == 1 ? 0.60f : 0.02f))); } } m.net(SOFT, false, 3); } }
        for (int i = 0; i < 6; i++) { float a = (i - 2.5f) * 0.42f; dust(m, i, sin(a) * 3.5f, 0.35f, cos(a) * 3.5f, 0.7f, IVORY, 0xFFB9A27A, span(t, 11 + i * 0.4f, 13 + i * 0.4f, 15, 22) * 0.8f); }
    }

    // ------------------------------------------------------------------ Halo Ring Throw: 50 ticks, a ring closes at 16 19 22 26
    private static final float[] FOUR = {-2.4f, 0, 8.4f, 0.4f, 0, 10.4f, 2.6f, 0, 8.0f, -0.6f, 0, 6.4f};
    private static final float[] SHUT = {16, 19, 22, 26}, CAST = {8, 11, 14, 18};
    private static void collar(MagicMesh m, float x, float y, float z, float size, float gape) {
        // two halves on one hinge at the back
        float X = sx, Y = sy, Z = sz, A = ux, B = uy, C = uz, F = fx, G = fy, H = fz, g = gape * 1.25f, c = cos(g), s = sin(g), back = 0.9f * size, keep = hot, h = ghost; int d = tone;
        for (int k = -1; k <= 1; k += 2) { sx = X * c - F * s * k; sy = Y * c - G * s * k; sz = Z * c - H * s * k; fx = F * c + X * s * k; fy = G * c + Y * s * k; fz = H * c + Z * s * k; ux = A; uy = B; uz = C; plain(); hot = keep; tone = d; ghost = h; wide = k; show(m, DollModels.COLLAR, x - F * back + fx * back, y - G * back + fy * back, z - H * back + fz * back, size); }
        sx = X; sy = Y; sz = Z; ux = A; uy = B; uz = C; fx = F; fy = G; fz = H; plain();
    }
    private static void rings(MagicMesh m, float t) {
        float hx = t < 7 ? mix(0.42f, 0.54f, smooth((t - 3) / 4)) : t < 9 ? mix(0.54f, 0.26f, (t - 7) / 2) : mix(0.26f, 0.40f, smooth((t - 25) / 8)), hy = t < 7 ? mix(1.0f, 1.76f, smooth(t / 7)) : t < 9 ? mix(1.76f, 1.29f, (t - 7) / 2) : mix(1.29f, 1.42f, smooth((t - 25) / 8)), hz = t < 7 ? 0.45f - 0.2f * smooth((t - 3) / 4) : 0.51f; boolean lone = m.places > 0 && m.foes() == 1; int n = m.places > 0 ? Math.min(4, m.places) : 4;
        for (int i = 0; i < 4; i++) {
            int k = i % n; float X = m.places > 0 ? m.place[k * 3] : FOUR[i * 3], Y = m.places > 0 ? m.place[k * 3 + 1] : 0, Z = m.places > 0 ? m.place[k * 3 + 2] : FOUR[i * 3 + 2], d = Math.max(0.5f, len(X, 0, Z)), nx = X / d, nz = Z / d, a = CAST[i], b = SHUT[i], off = 35 + i * 1.6f, home = off + 7, seat = 0.12f + 0.15f * (3 - i), big = lone ? 1.42f - 0.17f * i : 1.30f, high = lone ? 0.38f + 0.50f * i : 1.05f;
            float ax = hx + (0.3125f - hx) * seat * 1.5f, ay = hy + (1.32f - hy) * seat * 1.5f, az = hz * (1 - seat * 1.5f);     // its seat on the forearm
            float born = click((t - 0.5f - i * 0.6f) / 3), gone = smooth((t - 47) / 2.5f);
            if (t < a || t > home) {
                if (gone >= 1 || t > home && t > 49.5f) continue; look(hx - 0.3125f, hy - 1.32f, hz, 0, 1, 0.1f); float c = sx, s = sy, q = sz; float A = fx, B = fy, C = fz; stand(A, B, C, t * 0.35f + i); hot = 0.7f * (1 - born) + 0.8f * clamp(1 - Math.abs(t - home) / 2.5f) + 0.8f * gone; collar(m, ax, ay, az, 0.27f * born * (1 - gone), 0);
                if (t > 3 && t < a) mark(m, 1, false, ax, ay, az, 0.45f * clamp((t - a + 3) / 3), 0.45f * clamp((t - a + 3) / 3), t * 0.2f, GOLD); continue;
            }
            float f = clamp((t - a) / (b - 1.2f - a)), g = clamp((t - off) / 7), arc = 0.9f + 0.10f * d, bend = (i % 2 == 0 ? -1 : 1) * 0.13f * d;
            if (t < b - 1.2f || g > 0) {                                      // it flies flat like a wheel, spinning, a thick band of gold behind it
                float u = g > 0 ? 1 - smooth(g) : f * (0.35f + 0.65f * f); for (int j = 9; j >= 0; j--) { float v = clamp(u + (g > 0 ? 1 : -1) * j * 0.045f * clamp(Math.min(u, 1 - u) * 6)), w = sin(v * PI); at[0] = mix(ax, X, v) + nz * bend * w; at[1] = mix(ay, Y + high, v) + arc * w * (g > 0 ? 1.8f : 1); at[2] = mix(az, Z, v) - nx * bend * w; m.point(at[0], at[1], at[2], 0.30f * (1 - j / 12f) * smooth(u * 4 + 0.2f), alpha(j < 3 ? PALE : j < 6 ? GOLD : BLUE, 0.9f * (1 - j / 9f))); } m.ribbon(RIBBON, false, 0.8f, -t * 0.12f);
                float s = mix(0.24f, big, smooth(u * 1.6f)); look(nx, 0.0f, nz, 0.35f * nz * (i % 2 == 0 ? 1 : -1), 1, -0.35f * nx * (i % 2 == 0 ? 1 : -1)); float A = ux, B = uy, C = uz; stand(A, B, C, t * 1.1f); hot = 0.25f; collar(m, at[0], at[1], at[2], s, g > 0 ? 0.4f * (1 - smooth(g * 5)) : 0.8f * smooth((u - 0.72f) / 0.28f)); continue;
            }
            // it snaps shut round the foe, the lock falls, the key turns, and it presses down
            float e = t - b, gape = 0.8f * (1 - heavy((e + 1.2f) / 1.2f)) + 0.8f * click((t - off + 2.5f) / 2.5f), turn = click((e - 2) / 2.5f), press = 0.16f * smooth((e - 3.4f) / 1.5f) * (1 - smooth((t - off + 3) / 2)), bob = 0.03f * sin(t * 0.8f + i), y = Y + high + bob - 0.10f * press / 0.16f; m.facing(X, y, Z, see); float vx = see[0], vz = see[2], v = Math.max(0.01f, len(vx, 0, vz)); vx = vx / v - 0.5f * nx; vz = vz / v - 0.5f * nz;
            look(vx, 0, vz, 0, 1, 0); float A = fx, C = fz, sX = sx, sZ = sz, S = big * (1 - press); hot = 0.75f * clamp(1 - Math.abs(e) / 4) + 0.35f * span(e, 3, 4.5f, 5, 8); tone = PALE; collar(m, X, y, Z, S, gape);
            if (e > -0.5f && t < off - 1) {
                float r = S * 1.03f; look(A, 0, C, 0, 1, 0); hot = 0.3f; show(m, DollModels.LOCK, X + A * r, y - 0.08f, Z + C * r, 1.7f * smooth((e + 0.5f) / 1.2f)); float in = click((e - 0.6f) / 1.6f) * (1 - smooth((t - off + 4) / 3)); if (in > 0.05f) { look(-A, 0.10f, -C, sin(-turn * PI / 2 * 1.02f) * sX, cos(turn * PI / 2 * 1.02f), sin(-turn * PI / 2 * 1.02f) * sZ); float o = r + 1.45f + 0.8f * (1 - in); show(m, DollModels.KEY, X + A * o, y - 0.08f, Z + C * o, 2.0f * in); }
                float w = span(e, 2.4f, 4, 7, 13); if (w > 0.02f) { glass(m, X, Z, y, S * 0.98f, alpha(GOLD, 0.62f * w), Y + 0.04f, S * 1.35f, alpha(0xFFFFA516, 0.10f * w)); m.ring(y - Y, S * 0.9f, alpha(IVORY, 0.7f * w)); m.ring(0.05f, S * 1.2f, alpha(BLUE, 0.1f * w)); m.turned(STREAK, false, X, Y, Z, 0, 1, 0, 10, 2, 0.7f, t * 0.12f, 0, 0.1f, EVEN); }
            }
            float o = clamp((e + 0.3f) / 8); if (o > 0 && o < 1) { float q = (1 - o * o) * smooth(o * 8), s = 0.75f + 0.5f * ease(o); m.halo(X, y, Z, 0.8f, 2.6f * s, alpha(GOLD, 0.45f * q)); for (int j = 0; j < 2; j++) mark(m, 1, false, X, y, Z, (j == 0 ? 2.5f : 1.5f) * s, (j == 0 ? 1.7f : 1.5f) * s, j * 0.78f, alpha(j == 0 ? GOLD : ICE, 0.85f * q)); mark(m, 1, true, X, y, Z, 1.2f * s, 1.0f * s, 0, alpha(WHITE, 0.6f * q)); sparks(m, 6, 21 + i, X, y, Z, 2.6f, 0.8f, 0.24f, o); }
        }
    }

    // ------------------------------------------------------------------ Cathedral Light: 58 ticks, the light falls at 20 on the place 8 ahead
    private static final float WX = -2.6f, WZ = 10.4f, WF = 0.7071f;
    /** A point of the window (its own right, height) into {@link #p}; {@code out} = in front of it. */
    private static void pane(float x, float y, float out, float drop) { p[0] = WX - WF * x + WF * out; p[1] = y + drop; p[2] = WZ - WF * x - WF * out; }
    private static final int[] GLASS = {0xFF1C5CE6, 0xFFFFA81C, 0xFFE8407A};
    private static void cathedral(MagicMesh m, float t) {
        m.hold(8); float e = t - 20, rise = 1 - (1 - clamp((t - 3) / 11)) * (1 - clamp((t - 3) / 11)), end = smooth((t - 47) / 10), drop = -8.2f * (1 - rise) - 1.2f * end, shake = (t < 14 ? 0.05f : 0) * sin(t * 3.1f) * rise, dark = smooth((t - 1) / 8) * (1 - smooth((t - 44) / 12)), fall = smooth((t - 15) / 5) * (1 - smooth((t - 42) / 9)), flare = span(t, 19, 20.5f, 22, 32);
        // 1 the place grows dim
        m.sign(SOFT, false, 0, 0.05f, 8, 0, 1, 0, 6.4f, 0, alpha(0xFF0A1030, 0.72f * dark)); m.sprite(SOFT, false, WX - 1.4f, 3.6f, WZ + 1.4f, 5.6f, 0, alpha(0xFF141C48, 0.62f * dark * rise * rise));
        // 2 the ruin comes up out of stone dust
        if (rise > 0.02f && end < 1) { look(WF, 0, -WF, 0, 1, 0); if (end > 0) ghost = 0; hot = 0.10f * flare; only = 0; float back = end; if (back > 0) ghost = Math.max(0.01f, 1 - back); tone = 0xFFC2B8A6; show(m, DollModels.WINDOW, WX + shake, drop, WZ, 1); only = 1; if (back <= 0) { hot = 0.30f * flare; tone = WHITE; ghost = 0; } show(m, DollModels.WINDOW, WX + shake, drop, WZ, 1); }
        for (int i = 0; i < 7; i++) { float x = (i - 3) * 1.05f; pane(x, 0.5f, 0.5f, 0); dust(m, i, p[0], 0.55f + 0.4f * rnd(i, 9), p[2], 1.05f, 0xFFD9CDB4, 0xFF7D7364, span(t, 2 + i * 0.4f, 6, 13, 24) * 0.9f + span(t, 46, 50, 51, 57.5f) * 0.8f); }
        // 3 the light: three thick slanted shafts out of the panes, each in its own glass's colour, and the picture they throw
        if (fall > 0.02f) {
            float open = 0.35f + 0.65f * ease((t - 17) / 4);
            for (int k = 0; k < 3; k++) {
                float cx = (k - 1) * 1.12f, w0 = 0.52f, y0 = 1.3f, y1 = k == 1 ? 6.3f : 4.2f, gx = cx * 1.75f, long0 = 1.6f, long1 = k == 1 ? 7.4f : 6.3f, reach = clamp((t - 15 - 0.7f * k) / 4); int c = GLASS[k];
                for (int j = 0; j <= 4; j++) { boolean right = j == 1 || j == 2, top = j == 2 || j == 3; float sx0 = cx + (right ? w0 : -w0), sy0 = top ? y1 : y0, tx = gx + (right ? 0.98f : -0.98f), out = top ? long1 : long0; for (int h = 0; h <= 2; h++) { float f = h * 0.5f * reach; pane(mix(sx0, tx, f), mix(sy0, 0.07f, f), mix(0.25f, out, f), 0); m.node(p[0], p[1], p[2], 0.5f, 0.5f, alpha(blend(c, WHITE, 0.25f * flare), fall * open * (0.62f - 0.18f * f + 0.18f * flare))); } }
                m.net(SOFT, false, 3);
                for (int j = 0; j < 2; j++) { for (int h = 0; h <= 3; h++) { float f = h / 3f * reach; pane(mix(cx, gx, f) + (j - 0.5f) * 0.5f, mix(mix(y0, y1, 0.35f + 0.35f * j), 0.1f, f), mix(0.3f, mix(long0, long1, 0.35f + 0.35f * j), f), 0); m.point(p[0], p[1], p[2], 0.42f + 0.3f * f, alpha(blend(c, WHITE, 0.6f), fall * (0.55f + 0.3f * flare) * (h == 0 ? 0.5f : 1))); } m.ribbon(RIBBON, k == 1 && j == 0, 0.8f, -t * 0.045f - k * 0.3f); }
                // the pane's picture on the ground
                float lie = smooth((t - 18 - 0.4f * k) / 3) * fall; for (int j = 0; j < 4; j++) { boolean right = j % 2 == 1, top = j > 1; pane(gx + (right ? 1.0f : -1.0f), 0.09f + 0.01f * k, top ? long1 : long0, 0); m.node(p[0], p[1], p[2], 0.254f + (k + (right ? 1 : 0)) * 0.0807f, top ? 0.754f : 0.996f, alpha(WHITE, lie > 0.05f ? 1 : 0)); } m.net(KIT, false, 2);
                // where it lands light wells up
                pane(gx, 0, mix(long0, long1, 0.5f), 0); float x = p[0], z = p[2]; float h = 3.6f * ease((e + 1) / 6); jet(m, x, 0.05f, z, 0, 1, 0, 0, 1.05f, alpha(c, 0.72f * flare), 0.45f * h, 0.95f, alpha(blend(c, WHITE, 0.3f), 0.45f * flare), h, 0.75f, alpha(c, 0));
            }
            float f = clamp((e + 0.5f) / 9); if (f > 0 && f < 1) { float q = (1 - f * f) * smooth(f * 8), s = 0.7f + 0.5f * ease(f); mark(m, 1, false, 0, 1.6f, 8, 4.4f * s, 2.8f * s, 0, alpha(GOLD, 0.7f * q)); mark(m, 1, false, 0, 1.6f, 8, 2.6f * s, 2.6f * s, 0.78f, alpha(0xFFE8407A, 0.6f * q)); mark(m, 1, true, 0, 1.6f, 8, 1.7f * s, 1.3f * s, 0, alpha(WHITE, 0.55f * q)); float r = 1 + 4.4f * ease(f); for (int j = 0; j < 14; j++) { float a = TAU * j / 14; dust(m, j, cos(a) * r, 0.4f, 8 + sin(a) * r, 0.75f, IVORY, j % 3 == 0 ? 0xFF6C86D8 : j % 3 == 1 ? 0xFFD9A24A : 0xFFD07A98, 0.7f * q); } }
        }
        // 4 two stones break off its shoulder
        for (int i = 0; i < 4; i++) { float a = i < 2 ? 6 + i * 3 : 27 + (i - 2) * 3.5f, k = (t - a) / 7; if (k <= 0 || k > 2.6f || end >= 1) continue; float d = clamp(k), hop = k > 1 ? 0.35f * Math.max(0, sin((k - 1) * PI * 1.4f)) : 0, x = 2.2f - i * 0.5f + 0.7f * d; pane(x, 0, 0.7f + 1.1f * Math.min(1.5f, k), 0); float y = 5.6f * (1 - d * d) + 0.28f + hop; look(cos(k * 3 + i), 0.5f * sin(k * 4), sin(k * 3 + i), 0.3f, 1, 0); float s = (i % 2 == 0 ? 1.35f : 0.9f) * (1 - smooth((k - 1.9f) / 0.7f)); float x0 = p[0], z0 = p[2]; show(m, DollModels.BLOCK, x0, y, z0, s); dust(m, i, x0, 0.4f, z0, 0.8f, 0xFFD9CDB4, 0xFF7D7364, span(k, 0.95f, 1.15f, 1.3f, 2.2f)); }
        m.hold(-1);
    }

    // ------------------------------------------------------------------ Six-Wing Tempest: 56 ticks, the wings are thrown open at 18
    private static void tempest(MagicMesh m, float t) {
        float big = smooth((t - 1) / 7) * (1 - smooth((t - 44) / 9)), shut = smooth((t - 3) / 8) * (1 - click((t - 16) / 3.2f)), thrown = click((t - 16) / 3.2f) * (1 - smooth((t - 40) / 10)), e = t - 18, beat = 0.10f * (float) Math.exp(-Math.max(0, e) * 0.09f) * sin(Math.max(0, e) * 0.75f), quake = shut * 0.02f * sin(t * 4) * smooth((t - 11) / 4);
        int n = m.some(6, 4);
        if (big > 0.02f) for (int i = 0; i < 6; i++) {
            float s = i % 2 == 0 ? 1 : -1; int row = i / 2; float up = row == 0 ? 1.02f : row == 1 ? 0.26f : -0.34f, S = big * (row == 2 ? 0.82f : 1) * (0.55f + 0.45f * Math.max(shut, thrown));
            // rest: folded down the back; shut: from her shoulders forward, points together; open: one great star
            float ox = s * cos(up + beat), oy = sin(up + beat), oz = -0.28f + 0.5f * beat, qx = -s * 0.40f, qy = 0.42f - 0.30f * row, qz = 0.95f, rx = s * 0.55f, ry = 0.5f - 0.7f * row, rz = -0.6f, rest = 1 - Math.max(shut, thrown);
            float dx = rx * rest + qx * shut + ox * thrown, dy = ry * rest + qy * shut + oy * thrown, dz = rz * rest + qz * shut + oz * thrown, x = s * (0.22f + 0.78f * shut), y = 1.52f - 0.16f * row + quake, z = -0.28f + 0.30f * shut;
            look(dx, dy, dz, 0, shut > 0.5f ? 1 : 0.15f, shut > 0.5f ? 0 : 1); float dX = fx, dY = fy, dZ = fz; hot = 0.45f * span(t, 16.5f, 18, 19, 25); show(m, DollModels.LIMB, x, y, z, S);
            // the side its feathers hang to: down and out
            float hx = s * 0.10f * thrown - s * 0.12f * shut, hy = row == 0 ? -1 : row == 1 ? -1 : -1, hz = -0.25f * thrown - 0.1f; if (row == 0) hx += s * 0.75f * thrown; float k = hx * dX + hy * dY + hz * dZ; hx -= k * dX; hy -= k * dY; hz -= k * dZ; k = 1 / Math.max(0.01f, len(hx, hy, hz)); hx *= k; hy *= k; hz *= k;
            for (int j = 0; j < n; j++) {
                float f = j / (n - 1f), spread = mix(0.16f, 1.35f, thrown) * (1 - f) + 0.05f, c = cos(spread), v = sin(spread), b = 0.45f + 2.05f * f, L = (0.62f + 0.42f * f) * S; look(dX * c + hx * v, dY * c + hy * v, dZ * c + hz * v, dY * hz - dZ * hy, dZ * hx - dX * hz, dX * hy - dY * hx); if (uz > 0) { sx = -sx; sy = -sy; sz = -sz; ux = -ux; uy = -uy; uz = -uz; } hot = 0.5f * span(t, 16.5f, 18, 19, 27); tone = j % 2 == 0 ? PALE : FROST; wide = 1.25f; show(m, DollModels.PLUME, x + dX * b * S + hx * 0.05f * j, y + dY * b * S + hy * 0.05f * j, z + dZ * b * S - 0.03f * j, L);
            }
        }
        // the locks click before it
        for (int i = 0; i < 3; i++) { float k = clamp((t - 10.5f - i * 1.3f) / 3.5f); if (k > 0 && k < 1) { mark(m, 1, false, 0, 2.0f - 0.45f * i, 1.7f, 1.0f * (1 - k), 1.0f * (1 - k), k, i == 1 ? ICE : GOLD); mark(m, 1, true, 0, 2.0f - 0.45f * i, 1.7f, 0.6f * (1 - k), 0.6f * (1 - k), k, WHITE); } }
        if (e < -1) return;
        // the storm: six broad bent streams of white gold, sword feathers ride in them point first
        float o = clamp((e + 0.6f) / 17), go = ease(o), on = smooth(o * 8) * (1 - smooth((o - 0.45f) / 0.55f));
        if (o > 0 && o < 1) {
            for (int i = 0; i < 6; i++) {
                float a0 = TAU * i / 6 + 0.26f + 0.9f * go;
                for (int k = 0; k < 3; k++) { for (int j = 0; j <= 10; j++) { float f = j / 10f, r = 0.9f + (6.4f * go) * (0.35f + 0.65f * f), a = a0 - 1.25f * (1 - f) * go - 0.06f * k, h = (0.75f + 0.55f * sin(f * PI)) * (1 - 0.25f * k), g = on * smooth(f * 3) * (1 - smooth((f - 0.8f) / 0.2f)), Y = 1.25f + 0.55f * sin(f * 3 + i) - 0.2f * k; for (int q = 0; q < 2; q++) m.node(cos(a) * r, Math.max(0.05f, Y + (q == 0 ? -h : h)), sin(a) * r, k == 0 ? 0.5f + (q - 0.5f) * 0.9f : q, k == 0 ? 0.5f : f * 1.5f - t * 0.09f, alpha(k == 0 ? i % 2 == 0 ? 0xFFFFA820 : 0xFF3E8EF0 : k == 1 ? i % 2 == 0 ? PALE : FROST : WHITE, g * (k == 0 ? 0.92f : k == 1 ? 0.8f : 0.55f))); } m.net(k == 0 ? SOFT : k == 1 ? STREAK : RIBBON, false, 2); }
                { int j = 0; float f = 0.92f, r = 0.9f + 6.4f * go * (0.35f + 0.65f * f), a = a0 - 1.25f * (1 - f) * go + 0.05f; look(cos(a) * 0.85f - sin(a) * 0.5f, 0.05f, sin(a) * 0.85f + cos(a) * 0.5f, -sin(a) * 0.4f, 1, cos(a) * 0.4f); hot = 0.2f; show(m, DollModels.PLUME, cos(a) * r, 1.3f + 0.55f * sin(f * 3 + i) + 0.3f * j, sin(a) * r, 0.85f * smooth(o * 6) * (1 - smooth((o - 0.75f) / 0.25f))); }
            }
            float r = 0.8f + 5.9f * go; hoop(m, SOFT, 0.9f, r, 1.2f, -0.3f, 6, t * 0.03f, alpha(GOLD, 0.62f * on)); hoop(m, RIBBON, 1.0f, r + 0.1f, 1.0f, -0.35f, 6, t * 0.05f, alpha(PALE, 0.45f * on)); int d = m.some(10, 6); for (int i = 0; i < d; i++) { float a = TAU * i / d; dust(m, i, cos(a) * r, 0.4f, sin(a) * r, 0.8f, IVORY, AMBER, 0.7f * on); }
        }
        float f = clamp((e + 0.8f) / 8); if (f > 0 && f < 1) { float q = (1 - f * f) * smooth(f * 8), s = 0.7f + 0.5f * ease(f); m.halo(0, 1.5f, -0.4f, 1.2f, 4.2f * s, alpha(GOLD, 0.5f * q)); mark(m, 1, false, 0, 1.6f, -0.4f, 4.6f * s, 3.4f * s, 0, alpha(GOLD, 0.8f * q)); mark(m, 1, false, 0, 1.6f, -0.4f, 2.6f * s, 2.6f * s, 0.78f, alpha(ICE, 0.8f * q)); }
        sparks(m, m.some(14, 7), 31, 0, 1.6f, 0, 6.5f, 1.4f, 0.28f, e / 22);
    }
}
