package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * The attacks of the Aurora Maid: a service that heals. Real things of silver, crystal, porcelain and brass (MaidModels, modelled in Blender), and the light of the aurora, teal over blue to pink, poured, floating or standing as soft tall curtains.
 * Blocks, the caster stands at 0 0 0 and looks along +z, its right hand at -x. Nothing is kept between two pictures, nothing is made anew per picture.
 */
final class MaidMoves {
    private MaidMoves() {}
    static final java.util.Set<String> MOVES = java.util.Set.of("silver_tray_draught", "healing_draught", "lantern_flash", "cleansing_tea");
    static boolean draw(String move, MagicMesh m, float t) {
        if (t <= 0) return MOVES.contains(move);
        switch (move) {
            case "silver_tray_draught" -> served(m, t);
            case "healing_draught" -> bottle(m, t);
            case "lantern_flash" -> lighthouse(m, t);
            case "cleansing_tea" -> tea(m, t);
            default -> { return false; }
        }
        return true;
    }

    private static final float PI = (float) Math.PI, TAU = PI * 2;
    private static final int KIT = KIT_MAID, SIGN = SIGN_MAID, WHITE = 0xFFFFFFFF, IVORY = 0xFFFFF6DC, GOLD = 0xFFFFC03A, PALE = 0xFFFFE9A8, TEAL = 0xFF10B8A8, MINT = 0xFF7CF4DC, BLUE = 0xFF3868E8, ROSE = 0xFFF0489C, BLUSH = 0xFFFFA8D2, NIGHT = 0xFF101848;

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
    /** A thing that is set down: fast, a little too far, and still. */
    private static float click(float x) { x = clamp(x); float y = x - 1; return 1 + 2.6f * y * y * y + 1.6f * y * y; }
    private static float heavy(float x) { x = clamp(x); return x * x; }
    /** One corner drawing of the lace's sheet, facing you: 0 bead, 1 star, 2 bubble, 3 heart. */
    private static void mark(MagicMesh m, int which, boolean light, float x, float y, float z, float hw, float hh, float turn, int col) {
        if (hw < 0.01f || hh < 0.01f || col >>> 24 < 6) return;
        m.facing(x, y, z, see); float c = cos(turn), s = sin(turn), ax = (see[3] * c + see[6] * s) * hw, ay = (see[4] * c + see[7] * s) * hw, az = (see[5] * c + see[8] * s) * hw, bx = (see[6] * c - see[3] * s) * hh, by = (see[7] * c - see[4] * s) * hh, bz = (see[8] * c - see[5] * s) * hh, u0 = which % 2 == 0 ? 0.002f : 0.861f, v0 = which < 2 ? 0.002f : 0.861f, u1 = u0 + 0.137f, v1 = v0 + 0.137f;
        m.node(x - ax - bx, y - ay - by, z - az - bz, u0, v1, col); m.node(x + ax - bx, y + ay - by, z + az - bz, u1, v1, col); m.node(x - ax + bx, y - ay + by, z - az + bz, u0, v0, col); m.node(x + ax + bx, y + ay + by, z + az + bz, u1, v0, col); m.net(SIGN, light, 2);
    }
    /** Stars and bubbles thrown off a place over the time e 0..1. */
    private static void sparks(MagicMesh m, int n, int salt, float x, float y, float z, float out, float up, float size, float e) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0; i < n; i++) { float a = TAU * (i + rnd(i, salt)) / n, r = out * (0.4f + 0.7f * rnd(i, salt + 1)) * ease(e), h = up * (0.35f + 0.8f * rnd(i, salt + 2)), s = size * (0.6f + 0.8f * rnd(i, salt + 3)) * (1 - e * e); mark(m, i % 2 == 0 || up < 0.7f ? 1 : 2, false, x + cos(a) * r, Math.max(0.1f, y + 3.4f * h * e * (1 - e) - 0.4f * e * e), z + sin(a) * r, s, s, a + e * 2, i % 3 == 0 ? TEAL : i % 3 == 1 ? ROSE : IVORY); }
    }
    /** A soft heap of shining dust with a darker foot. */
    private static void dust(MagicMesh m, int i, float x, float y, float z, float half, int col, int dark, float on) { on = clamp(on); if (on < 0.03f) return; y = Math.max(y, 0.7f * half); m.sprite(SMOKE, false, x, y - 0.14f * half, z, half * 1.1f, i * 1.7f, alpha(dark, 0.7f * on)); m.sprite(SMOKE, false, x, y + 0.10f * half, z, half * 0.9f, i * 2.3f + 1, alpha(col, 0.95f * on)); }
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

    /** The next thing turns its broad side to you; {@code turn} lets it sway. */
    private static void face(MagicMesh m, float x, float y, float z, float turn) { m.facing(x, y, z, see); float l = Math.max(0.01f, len(see[0], 0, see[2])), a = see[0] / l, b = see[2] / l, c = cos(turn), s = sin(turn); if (l < 0.02f) { a = 0; b = 1; } look(a * c + b * s, 0, b * c - a * s, 0, 1, 0); }
    /** The lace of light lying on the ground, only its round middle. */
    private static void lace(MagicMesh m, float x, float y, float z, float half, float turn, int col) {
        if (half < 0.05f || col >>> 24 < 4) return; final int N = 24;
        for (int i = 0; i <= N; i++) { float a = TAU * i / N; for (int j = 0; j < 2; j++) { float r = j == 0 ? 0.24f : 1; m.node(x + cos(a + turn) * r * half, y, z + sin(a + turn) * r * half, 0.5f + 0.5f * cos(a) * r, 0.5f + 0.5f * sin(a) * r, col); } }
        m.net(SIGN, false, 2);
    }
    /** A curtain of aurora with thickness: soft standing folds, bright at the foot, fading to its top; it hangs across your view. */
    private static void curtain(MagicMesh m, float t, float x, float y, float z, float half, float high, int foot, int mid, int top, float on, float salt) {
        if (on <= 0.02f) return; final int N = 9; m.facing(x, y + high * 0.4f, z, see); float l = Math.max(0.01f, len(see[3], 0, see[5])), rx = see[3] / l, rz = see[5] / l, bx = -rz, bz = rx;
        for (int k = m.detail() < 0.6f || m.places > 3 ? 1 : 0; k < 2; k++) {
            float back = k == 0 ? -0.24f : 0.10f, w = half * (k == 0 ? 1.12f : 0.92f), H = high * (k == 0 ? 1.0f : 0.80f);
            for (int r = 0; r < 4; r++) {
                for (int i = 0; i <= N; i++) {
                    float f = i / (float) N * 2 - 1, wave = 0.24f * sin(f * 4.2f + t * 0.10f + salt + k) + 0.10f * sin(f * 9 - t * 0.13f + salt), lift = 0.20f * sin(f * 3.1f + t * 0.08f + salt * 2 + k * 2), rim = 1 - f * f * f * f, ray = 0.62f + 0.38f * sin(f * 11 + salt + t * 0.16f + k * 1.7f);
                    for (int h = 0; h < 2; h++) { int row = r + h; float v = row == 0 ? 0 : row == 1 ? 0.09f : row == 2 ? 0.42f : row == 3 ? 0.76f : 1; m.node(x + rx * f * w + bx * (wave + back), Math.max(0.04f, y + lift + H * v * (0.84f + 0.16f * ray)), z + rz * f * w + bz * (wave + back), k == 0 ? 0.5f : 0.03f + 0.92f * v, k == 0 ? 0.5f : f * 0.55f + salt * 0.31f + t * 0.006f, alpha(row == 0 ? foot : row == 1 ? blend(foot, WHITE, 0.30f * ray) : row == 2 ? blend(foot, mid, 0.75f) : row == 3 ? top : top, on * rim * (row == 0 || row == 4 ? 0 : row == 1 ? 0.98f : row == 2 ? 0.94f * (0.6f + 0.4f * ray) : 0.80f * ray))); }
                }
                m.net(k == 0 ? SOFT : AURORA, false, 2);
            }
        }
    }
    /** What a friend feels: clear light that comes down over them, teal round pink, with hearts and bubbles going up. */
    private static void bless(MagicMesh m, float t, int i, float x, float y, float z, float on, int outer, int inner) {
        if (on <= 0.02f) return; glass(m, x, z, y + 2.5f, 0.80f, alpha(outer, 0.10f * on), y + 0.04f, 1.10f, alpha(outer, 0.72f * on)); if (inner != 0) glass(m, x, z, y + 1.9f, 0.62f, alpha(inner, 0), y + 0.04f, 0.78f, alpha(inner, 0.62f * on));
        for (int k = 0; k < 4; k++) { float f = frac(t * 0.036f + k * 0.25f + i * 0.13f), b = k * 1.65f + t * 0.04f + i; mark(m, k % 2 == 0 ? 3 : 2, false, x + cos(b) * 0.72f, y + 0.35f + 2.3f * f, z + sin(b) * 0.72f, k % 2 == 0 ? 0.34f : 0.22f, k % 2 == 0 ? 0.34f : 0.22f, 0.15f * sin(t * 0.2f + k), alpha(k % 2 == 0 ? ROSE : MINT, on * sin(f * PI))); }
    }
    private static final float[] SERVED = {3.2f, 0, 1.8f, -3.2f, 0, 2.2f, 0.4f, 0, -3.6f}, DOSED = {3.0f, 0, 2.4f, -3.4f, 0, 1.2f, 0.8f, 0, 4.4f}, SEATED = {3.2f, 0, 2.0f, -3.2f, 0, 2.4f, 0.4f, 0, -3.4f};
    private static int guests(MagicMesh m) { return m.places <= 0 ? 3 : Math.min(4, m.places); }
    /** The place of a friend into {@link #p}: the game's, or the examples when there is none. */
    private static void guest(MagicMesh m, float[] own, int i) { boolean g = m.places > 0; for (int k = 0; k < 3; k++) p[k] = g ? m.place[i * 3 + k] : own[i * 3 + k]; }

    // ------------------------------------------------------------------ Silver Tray Draught: 62 ticks, the draught reaches the ground at 22
    private static float round(float t) { return 0.35f + TAU * 1.04f * smooth((t - 14.5f) / 23); }
    private static void served(MagicMesh m, float t) {
        float up = smooth((t - 7) / 4.5f) * (1 - smooth((t - 51) / 6)), born = smooth((t - 0.5f) / 1.5f), late = clamp((t - 51) / 6);
        // 1 the tray on one finger, spinning; it goes up and grows to the platter
        float hx = mix(0.72f, 0.52f, smooth(t / 5)), hy = mix(1.52f, 2.0f, smooth(t / 5)), hz = mix(0.35f, 0.16f, smooth(t / 5)), tx = mix(hx, 0, up), ty = mix(hy, 2.55f, up), tz = mix(hz, 0, up), ts = mix(0.42f, 1.75f, up), whirl = t * 1.1f * (1 - up) + 3 * up, wob = 0.16f * (1 - up) * smooth(t / 3);
        if (t < 59.5f) { stand(wob * cos(t * 0.9f), 1, wob * sin(t * 0.9f), whirl); hot = 0.25f * (1 - born); show(m, MaidModels.TRAY, tx, ty, tz, ts * born * (1 - smooth((t - 57.5f) / 2))); }
        // 2 the dome comes down on it like the roof of a tent; the hand of light lifts it off and holds it, hollow side to the guests
        float in = smooth((t - 2.5f) / 6), off = smooth((t - 10) / 5) * (1 - smooth((t - 43) / 6)), gone = smooth((t - 50) / 5), ds = 2.0f * smooth((t - 2) / 4) * (1 - gone), dy = mix(mix(7.4f, 2.62f, in), 4.7f, off) + 0.08f * sin(t * 0.17f) * off, dz = -2.5f * off, lean = 0.78f * off;
        if (ds > 0.03f) {
            m.facing(0, dy, dz, see); float side = 0.35f * off; stand(-see[0] * side * 0.8f, 1 - 0.15f * lean, -lean, 0.4f); float ax = ux, ay = uy, az = uz; hot = 0.5f * span(t, 7.5f, 8.5f, 9, 13); tone = PALE; show(m, MaidModels.DOME, 0, dy, dz, ds);
            float hold = smooth((t - 3) / 4) * (1 - smooth((t - 49) / 4)), hs = 0.92f * hold, kx = ax * 1.25f * ds, ky = dy + ay * 1.25f * ds, kz = dz + az * 1.25f * ds; if (hs > 0.03f) { stand(ax, ay, az, 0); m.facing(kx, ky, kz, see); if (fx * see[0] + fz * see[2] < 0) { fx = -fx; fy = -fy; fz = -fz; sx = -sx; sy = -sy; sz = -sz; } show(m, MaidModels.HAND, kx, ky, kz, hs);
                m.point(kx + ax * 2.2f * hs, ky + ay * 2.2f * hs, kz + az * 2.2f * hs, 0.62f * hs, alpha(TEAL, 0.95f * hold)); m.point(kx + ax * 3.4f, ky + ay * 3.4f, kz + az * 3.4f + 0.3f * sin(t * 0.15f), 0.75f, alpha(BLUE, 0.65f * hold)); m.point(kx + ax * 4.8f + 0.5f * sin(t * 0.12f), ky + ay * 4.8f, kz + az * 4.8f, 0.55f, alpha(ROSE, 0)); m.ribbon(AURORA, false, 0.8f, -t * 0.03f); }
        }
        float ring = clamp((t - 8.2f) / 7); if (ring > 0 && ring < 1) { mark(m, 1, false, 0, 3.0f, 0, 3.2f * (0.5f + 0.6f * ring), 1.5f * (0.5f + 0.6f * ring), 0, alpha(PALE, 0.9f * (1 - ring))); }
        // 3 the decanter, tall as a man; it tips over and pours in a circle
        float full = click((t - 9.5f) / 3) * (1 - smooth((t - 50) / 5)), L = 1.78f * smooth((t - 12.8f) / 3) * (1 - smooth((t - 38) / 5)), th = round(t), S = 1.12f, by = 3.85f + 0.15f * L;
        if (full > 0.03f) {
            float c = cos(th), s = sin(th), X = c * sin(L), Y = cos(L), Z = s * sin(L), k = 0.9f * S; stand(X, Y, Z, -th + 0.6f); float bxx = -X * k * full, byy = mix(2.62f + k * full, by, smooth(L)) - Y * k * full, bzz = -Z * k * full; only = 0; show(m, MaidModels.DECANTER, bxx, byy, bzz, S * full); only = 1; hot = 0.10f + 0.12f * sin(t * 0.3f); show(m, MaidModels.DECANTER, bxx, byy, bzz, S * full);
            float cork = click((t - 12.2f) / 3) * (1 - smooth((t - 42) / 4)); only = 2; hot = 0; show(m, MaidModels.DECANTER, bxx - c * 0.2f * cork, byy + 0.9f * cork + 0.1f * sin(t * 0.2f) * cork, bzz - s * 0.2f * cork, S * full); plain();
        }
        // 4 the draught: one thick bent rope of it, blue to teal and pink, falling as the mouth goes round
        float from = Math.max(0, t - 38.5f), to = Math.min(7.2f, t - 14.8f);
        if (to > from) {
            final int N = 9, K = 6;
            for (int i = 0; i <= N; i++) { drop(t, mix(from, to, i / (float) N)); float x = p[0], y = p[1], z = p[2]; drop(t, mix(from, to, i / (float) N) + 0.25f); stand(p[0] - x, p[1] - y, p[2] - z, 0); m.facing(x, y, z, see); float g = i / (float) N, r = (0.17f + 0.20f * smooth(g * 2.5f) + 0.05f * sin(i * 1.7f - t * 0.8f)) * (i == 0 ? 0.75f : 1); int col = g < 0.45f ? blend(ROSE, BLUE, g / 0.45f) : blend(BLUE, TEAL, (g - 0.45f) / 0.55f);
                for (int j = 0; j <= K; j++) { float a = TAU * j / K, nx = sx * cos(a) + fx * sin(a), ny = sy * cos(a) + fy * sin(a), nz = sz * cos(a) + fz * sin(a), lit = Math.max(0, nx * see[0] + ny * see[1] + nz * see[2]); m.node(x + nx * r, Math.max(0.05f, y + ny * r), z + nz * r, 0.5f, 0.5f, alpha(blend(col, WHITE, 0.42f * lit * lit + 0.12f * Math.max(0, ny)), 0.97f)); } }
            m.net(SOFT, false, K + 1);
            for (int i = 0; i <= N; i++) { drop(t, mix(from, to, i / (float) N)); m.facing(p[0], p[1], p[2], see); m.point(p[0] + see[0] * 0.4f + see[6] * 0.10f, p[1] + see[1] * 0.4f + see[7] * 0.10f, p[2] + see[2] * 0.4f, 0.17f, alpha(i < 4 ? BLUSH : MINT, 0.85f)); } m.ribbon(STREAK, false, 1.4f, t * 0.12f);
        }
        // 5 where it lands it splashes up in a low crown that goes round with it
        if (t > 21.5f && t < 47) { drop(Math.min(t, 45.6f), 7.1f); float on = span(t, 21.5f, 23, 40, 46.5f), x = p[0], z = p[2]; jet(m, x, 0.04f, z, 0, 1, 0, 0, 0.55f, alpha(TEAL, 0.85f * on), 0.7f, 0.95f, alpha(MINT, 0.75f * on), 1.5f, 1.45f, alpha(MINT, 0)); for (int i = 0; i < 6; i++) { float f = frac(t * 0.11f + i / 6f), a = i * 2.4f; mark(m, i % 2 == 0 ? 2 : 0, false, x + cos(a) * 1.5f * f, 0.2f + 5.2f * f * (1 - f), z + sin(a) * 1.5f * f, 0.24f * (1 - f) + 0.06f, 0.24f * (1 - f) + 0.06f, 0, alpha(i % 3 == 0 ? BLUSH : i % 3 == 1 ? TEAL : BLUE, on)); } }
        // 6 the lace of light it leaves on the ground, and one soft wave through everybody
        float e = t - 22, lace = smooth(e / 5) * (1 - smooth((t - 46) / 11)), o = clamp((e + 0.5f) / 14);
        if (lace > 0.02f) { lace(m, 0, 0.07f, 0, 5.9f * (0.75f + 0.25f * ease(e / 9)), t * 0.006f, alpha(TEAL, 0.95f * lace)); lace(m, 0, 0.09f, 0, 3.6f, -t * 0.008f, alpha(ROSE, 0.8f * lace)); }
        if (o > 0 && o < 1) { float r = 1.0f + 5.4f * ease(o), on = smooth(o * 6) * (1 - o * o), h = 1.35f * (1 - 0.4f * o); hoop(m, SOFT, 0.55f * h, r - 0.5f, 0.9f * h, 0.4f, 6, 0, alpha(BLUE, 0.85f * on)); hoop(m, SOFT, 0.8f * h, r + 0.1f, 1.15f * h, -0.4f, 6, 0, alpha(TEAL, 0.95f * on)); hoop(m, STREAK, 1.1f * h, r, 0.7f * h, -0.5f, 6, t * 0.03f, alpha(MINT, 0.75f * on)); hoop(m, RIBBON, 1.75f * h, r - 0.35f, 0.3f * h, -0.8f, 7, -t * 0.03f, alpha(BLUSH, 0.85f * on)); }
        int n = guests(m); float on = span(t, 22, 25, 42, 52); if (on > 0.02f) for (int i = 0; i < n; i++) { guest(m, SERVED, i); bless(m, t, i, p[0], p[1], p[2], on, i % 2 == 0 ? TEAL : BLUE, ROSE); }
        sparks(m, m.some(12, 6), 5, 0, 0.8f, 0, 5.5f, 1.2f, 0.3f, e / 20);
        if (late > 0 && late < 1) mark(m, 1, false, tx, ty + 0.3f, tz, 1.4f * (1 - late), 1.4f * (1 - late), late, alpha(PALE, 0.9f));
    }
    /** The rope of draught: where that part of it is that left the mouth {@code s} ticks ago, into {@link #p}. */
    private static void drop(float t, float s) { float a = round(t - s), r = 1.78f + 0.22f * s; p[0] = cos(a) * r; p[1] = 3.62f + 0.10f * s - 0.083f * s * s; p[2] = sin(a) * r; }

    // ------------------------------------------------------------------ Healing Draught: 48 ticks, the drops break at 16
    private static void bottle(MagicMesh m, float t) {
        // 1 it hops off the tray and is as big as a barrel, its label to you
        float up = smooth((t - 2) / 6) * (1 - smooth((t - 39.5f) / 6)), hop = sin(clamp((t - 2) / 6) * PI) * 0.9f * (t < 9 ? 1 : 0) + sin(clamp((t - 39.5f) / 6) * PI) * 0.6f, S = mix(0.13f, 1.42f, up) * smooth((t - 0.5f) / 1.5f) * (1 - smooth((t - 45.5f) / 1.5f)), x = mix(0.72f, 0, up), y = mix(1.55f, 2.42f, up) + hop + 0.06f * sin(t * 0.18f) * up, z = mix(0.35f, 0, up);
        float squash = 0.16f * span(t, 7.8f, 9.6f, 9.8f, 10.6f) - 0.14f * span(t, 10, 10.8f, 11, 14) + 0.10f * span(t, 37.6f, 38.2f, 38.5f, 41), shake = 0.05f * sin(t * 4.6f) * span(t, 6.5f, 8, 9.5f, 10.2f), tip = 0.10f * sin(t * 0.21f) * up + shake;
        if (S > 0.02f) {
            m.halo(x, y + 0.9f * S, z, 1.0f, 2.2f * S, alpha(MINT, 0.35f * up)); face(m, x, y, z, 0.22f * sin(t * 0.11f)); float A = fx, C = fz; ux = sx * tip; uy = 1; uz = sz * tip; tall = 1 - squash; wide = deep = 1 + 0.5f * squash; only = 0; show(m, MaidModels.BOTTLE, x, y, z, S);
            // 2 the cork: shut, shot high, and home again
            float k = clamp((t - 10) / 28), cy = 13.5f * k * (1 - k); float topY = y + 1.62f * S * (1 - squash); if (k <= 0 || k >= 1) { only = 1; show(m, MaidModels.BOTTLE, x, y, z, S); } else { look(sin(t * 0.5f), cos(t * 0.5f) * 0.9f, 0.3f, 0, 0.4f, 1); only = 1; spot(0, 0, 0, S, 0, 1.82f, 0); show(m, MaidModels.BOTTLE, x + 0.25f * sin(k * PI) - p[0], topY + 0.2f * S + cy - p[1], z - p[2], S); }
        }
        float mouth = 4.72f, pop = clamp((t - 9.8f) / 7), plop = clamp((t - 38) / 5);
        if (pop > 0 && pop < 1) { float on = (1 - pop * pop) * smooth(pop * 8); mark(m, 1, false, 0, mouth + 0.2f, 0, 2.6f * (0.6f + 0.5f * pop), 2.2f * (0.6f + 0.5f * pop), 0, alpha(GOLD, 0.9f * on)); mark(m, 1, false, 0, mouth + 0.2f, 0, 1.4f, 1.4f, 0.78f, alpha(WHITE, 0.9f * on)); jet(m, 0, mouth - 0.1f, 0, 0, 1, 0, 0, 0.36f, alpha(ROSE, 0.95f * on), 1.1f * ease(pop * 2), 0.62f, alpha(BLUSH, 0.75f * on), 2.6f * ease(pop * 2), 1.1f, alpha(MINT, 0)); }
        if (plop > 0 && plop < 1) mark(m, 1, false, 0, mouth, 0, 1.7f * (1 - plop), 1.7f * (1 - plop), plop, alpha(PALE, 0.95f));
        if (t > 11 && t < 38) for (int i = 0; i < 5; i++) { float f = frac(t * 0.045f + i * 0.2f), a = i * 2.4f; mark(m, 2, false, sin(a + f * 3) * 0.55f * f, mouth + 2.1f * f, cos(a + f * 3) * 0.55f * f, 0.12f + 0.16f * f, 0.12f + 0.16f * f, 0, alpha(i % 2 == 0 ? MINT : BLUSH, span(t, 11, 14, 32, 38) * sin(f * PI))); }
        // 3 a round drop with a small aurora in it for every friend: rolls out, floats over, breaks on the head like an egg of light
        int n = guests(m); boolean lone = m.places > 1 && m.foes() == 1; float B = lone || n == 1 ? 1.65f : n == 2 ? 1.25f : 1, C = 1.88f + 0.67f * B;
        for (int i = 0; i < n; i++) {
            if (lone && i > 0) break; guest(m, DOSED, i); float X = p[0], Y = p[1], Z = p[2], a = 10.4f + 0.5f * i, f = clamp((t - a) / (16 - a)), e = t - 16; if (t < a) continue;
            float g = f * f * (3 - 2 * f), ox = mix(0, X, g), oy = mix(mouth, Y + C, g) + 1.5f * sin(f * PI), oz = mix(0, Z, g), s = mix(0.24f, 0.82f * B, smooth(f * 1.5f)) * (1 + 0.05f * sin(t * 0.9f + i));
            if (e < 0) { mark(m, 0, false, ox, oy, oz, s * 1.9f, s * 1.9f, 0, alpha(i % 2 == 0 ? BLUE : ROSE, 0.45f)); face(m, ox, oy, oz, t * 0.14f + i); ux = sx * 0.3f * sin(t * 0.3f); uz = sz * 0.3f * sin(t * 0.3f); hot = 0.05f; show(m, MaidModels.ORB, ox, oy, oz, s); m.point(ox, oy, oz, 0.55f * s, alpha(BLUSH, 0.8f)); m.point(mix(ox, 0, 0.18f), oy + 0.25f, mix(oz, 0, 0.18f), 0.35f * s, alpha(MINT, 0.6f)); m.point(mix(ox, 0, 0.36f), oy + 0.35f, mix(oz, 0, 0.36f), 0.1f, alpha(MINT, 0)); m.ribbon(RIBBON, false, 1, -t * 0.1f); continue; }
            float open = ease(e / 6), out = smooth((e - 4) / 7);
            if (out < 1) for (int h = 0; h < 2; h++) { float q = h == 0 ? -1 : 1; face(m, X, Y + C, Z, 0.3f); float rx = sx, rz = sz, A = fx, F = fz, turn = q * 1.15f * open; look(A, 0, F, rx * sin(turn), cos(turn), rz * sin(turn)); only = h; ghost = out > 0 ? 1 - out : 0; tone = h == 0 ? 0xFF7CC8F4 : 0xFFF09CD0; hot = 0.35f * (1 - clamp(e / 4)) * (out > 0 ? 0 : 1); show(m, MaidModels.ORB, X + rx * q * 0.85f * B * open, Y + C + (h == 0 ? -0.15f : 0.35f) * open - 0.05f * e * e * 0.35f, Z + rz * q * 0.85f * B * open, 0.82f * B); }
            float o = clamp((e + 0.3f) / 9); if (o < 1) { float on = (1 - o * o) * smooth(o * 7), k = (0.65f + 0.5f * ease(o)) * (0.5f + 0.5f * B); m.halo(X, Y + C - 0.25f, Z, 0.8f, 2.6f * k, alpha(MINT, 0.45f * on)); mark(m, 1, false, X, Y + C - 0.25f, Z, 2.3f * k, 1.9f * k, 0, alpha(TEAL, 0.9f * on)); mark(m, 1, false, X, Y + C - 0.25f, Z, 1.5f * k, 1.5f * k, 0.78f, alpha(ROSE, 0.9f * on)); mark(m, 0, false, X, Y + C - 0.25f, Z, 0.8f * k, 0.8f * k, 0, alpha(WHITE, 0.9f * on)); sparks(m, B > 1.5f ? 14 : 7, 41 + i, X, Y + C - 0.3f, Z, 2.4f * B, 0.9f, 0.26f * B, o); }
            // what was in it runs down over them like the white of an egg, thick, with a soft hem, and spreads at their feet
            float run = smooth(e / 5), on = 1 - smooth((t - 32) / 9); if (on > 0.02f) { int c = i % 2 == 0 ? TEAL : BLUE, d = i % 2 == 0 ? ROSE : MINT; float low = mix(2.35f, 0.04f, run); float w = 0.6f + 0.4f * B, egg = 1 - smooth((t - 22) / 9); glass(m, X, Z, Y + C + 0.1f, 0.20f * B, alpha(d, 0.85f * egg), Y + mix(C - 0.15f, 1.75f, run), 0.78f * w, alpha(d, 0.72f * egg)); glass(m, X, Z, Y + mix(C - 0.15f, 1.75f, run), 0.78f * w, alpha(d, 0.72f * egg), Y + low, 1.05f * w * w, alpha(c, 0.78f * egg)); float pool = smooth((e - 3) / 7); float R = 1.55f * pool * w; if (R > 0.05f) { glass(m, X, Z, Y + 0.05f, 0.02f, alpha(d, 0.55f * on), Y + 0.05f, R * 0.82f, alpha(c, 0.80f * on)); glass(m, X, Z, Y + 0.07f, R * 0.80f, alpha(blend(c, WHITE, 0.55f), 0.98f * on), Y + 0.05f, R, alpha(c, 0.92f * on)); } bless(m, t, i, X, Y, Z, on * smooth((e - 4) / 4) * 0.95f, c, d); }
        }
    }

    // ------------------------------------------------------------------ Lantern Flash: 50 ticks, it flares at 15
    /** Where the fist of her raised arm is, from the film of the move: tick, x, y, z. */
    private static final float[] FIST = {0, -0.66f, 0.96f, 0.26f, 2, -0.58f, 1.16f, 0.46f, 3, -0.51f, 1.42f, 0.49f, 5, -0.43f, 1.70f, 0.35f, 12, -0.41f, 1.73f, 0.32f, 16, -0.43f, 1.75f, 0.29f, 30, -0.43f, 1.75f, 0.29f, 34, -0.45f, 1.71f, 0.33f, 38, -0.48f, 1.62f, 0.40f, 42, -0.50f, 1.57f, 0.43f, 46, -0.58f, 1.22f, 0.46f, 50, -0.66f, 0.96f, 0.26f};
    private static float held(float t, int k) { int i = 0; while (i < FIST.length - 8 && FIST[i + 4] <= t) i += 4; return mix(FIST[i + k], FIST[i + 4 + k], clamp((t - FIST[i]) / (FIST[i + 4] - FIST[i]))); }
    private static void lighthouse(MagicMesh m, float t) {
        float up = smooth((t - 3) / 7) * (1 - smooth((t - 41) / 5.5f)), e = t - 15, S = mix(0.17f, 1.42f, up) * smooth((t - 1.5f) / 1.5f) * (1 - smooth((t - 46) / 1.5f)), hx = held(t, 1), hy = held(t, 2), hz = held(t, 3), x = hx, y = hy + mix(-0.45f, 1.42f, up), z = hz, rattle = 0.05f * sin(t * 5.1f) * span(t, 8, 9.5f, 12, 13.5f), open = click((t - 14.2f) / 1.8f) * (1 - smooth((t - 38) / 3)), sweep = 0.35f + 2.4f * smooth((t - 14) / 26), glow = span(t, 14.4f, 15.4f, 34, 40), blink = span(t, 10.5f, 12.5f, 13.8f, 15);
        // 1 for one blink everything is dark
        float dark = Math.max(blink, 0.55f * glow); if (dark > 0.02f) { m.sign(SOFT, false, 0, 0.05f, 0, 0, 1, 0, 9.5f, 0, alpha(0xFF080C2C, 0.85f * dark)); if (blink > 0.02f) m.sprite(SOFT, false, 0, 3.6f, 0, 6.8f, 0, alpha(0xFF0C1240, 0.62f * blink)); }
        // 2 the lantern room of a lighthouse round her raised hand: brass, teal roof, shutters that drop, eight lenses, the vane
        float cy = y + 0.92f * S;
        if (S > 0.02f) {
            float turn = t < 14 ? 0.2f + rattle * 2 : sweep; stand(rattle, 1, rattle * 0.7f, turn); only = 0; hot = 0.18f * span(t, 15, 15.6f, 16, 22); tone = PALE; show(m, MaidModels.LANTERN, x, y, z, S);
            only = 1; hot = 0.75f * glow; tone = 0xFFFFF8E0; show(m, MaidModels.LANTERN, x, y, z, S);
            if (open < 0.97f) { only = 2; hot = 0; tall = 1 - open; show(m, MaidModels.LANTERN, x, y + 0.20f * S * open, z, S); tall = 1; }
            stand(0, 1, 0, t < 14 ? 0.8f + 0.5f * sin(t * 0.3f) : 0.8f + 0.5f * sin(4.2f) + 7 * ease(e / 16)); only = 3; show(m, MaidModels.LANTERN, x, y, z, S);
            // the grip: a bar in her fist, its two arms carry the lantern's foot; it stands across your view
            if (up > 0.05f) { face(m, x, y, z, 0.35f); wide = deep = 1.15f; tall = Math.max(0.05f, (y - 0.30f * S - hy) / 1.02f / Math.min(1, up * 1.6f)); show(m, MaidModels.GRIP, hx, hy, hz, Math.min(1, up * 1.6f)); }
            // the key at its foot, turned by her: three quarter turns with a stop
            float key = smooth((t - 4) / 2.5f) * (1 - smooth((t - 40) / 3)), wind = 0; for (int i = 0; i < 3; i++) wind += click((t - 5.5f - i * 1.7f) / 1.4f); if (key > 0.02f) { m.facing(x, y, z, see); float l = Math.max(0.05f, len(see[0], 0, see[2])), a = see[0] / l, b = see[2] / l, r = 1.10f * S + 0.5f * (1 - key), g = wind * PI / 2 - 0.5f * smooth((t - 16) / 20); a = a * 0.82f - b * 0.57f; b = b * 0.82f + see[0] / l * 0.57f; look(a, 0, b, b * sin(g), cos(g), -a * sin(g)); show(m, MaidModels.KEY, x + a * r, y + 0.06f * S, z + b * r, 1.75f * key); }
        }
        if (glow > 0.02f) {
            // 3 four broad solid beams, teal and pink, that go round over the field; dark shadows jump back between them
            float far = 9.2f * ease((e + 0.6f) / 3.5f);
            for (int i = 0; i < 4; i++) {
                float a = sweep + PI / 4 * 2 * i + PI / 8, ca = sin(a), sa = cos(a), dn = -0.27f, r = 0.9f * S; int c = i % 2 == 0 ? TEAL : ROSE, d = i % 2 == 0 ? MINT : BLUSH;
                jet(m, x + ca * r, cy, z + sa * r, ca, dn, sa, 0, 0.52f, alpha(blend(c, WHITE, 0.4f), 0.98f * glow), far * 0.45f, 1.05f, alpha(c, 0.86f * glow), far, 1.95f, alpha(c, 0.05f * glow));
                jet(m, x + ca * r, cy, z + sa * r, ca, dn, sa, 0, 0.32f, alpha(WHITE, 0.95f * glow), far * 0.36f, 0.42f, alpha(d, 0.9f * glow), far * 0.86f, 0.62f, alpha(d, 0));
                float R = far * 0.93f; m.sign(SOFT, false, ca * (R * 0.8f), 0.09f, sa * (R * 0.8f), 0, 1, 0, 2.6f, 0, alpha(c, 0.75f * glow * smooth(e / 3)));
                float b = a + PI / 4, cb = sin(b), sb = cos(b), len = 7.8f * ease((e - 0.5f) / 5), w = 0.34f; m.node(cb * 2.0f - sb * 0.22f, 0.07f, sb * 2.0f + cb * 0.22f, 0.5f, 0.5f, alpha(NIGHT, 0.85f * glow)); m.node(cb * 2.0f + sb * 0.22f, 0.07f, sb * 2.0f - cb * 0.22f, 0.5f, 0.5f, alpha(NIGHT, 0.85f * glow)); m.node(cb * (2 + len) - sb * w * 3.4f, 0.07f, sb * (2 + len) + cb * w * 3.4f, 0.5f, 0.5f, alpha(NIGHT, 0)); m.node(cb * (2 + len) + sb * w * 3.4f, 0.07f, sb * (2 + len) - cb * w * 3.4f, 0.5f, 0.5f, alpha(NIGHT, 0)); m.net(SOFT, false, 2);
            }
            m.halo(x, cy, z, 1.7f * S, 4.6f, alpha(PALE, 0.55f * glow));
        }
        float o = clamp((e + 0.5f) / 9); if (o > 0 && o < 1) { float on = (1 - o * o) * smooth(o * 8), k = 0.7f + 0.5f * ease(o), r = 1.5f + 6.2f * ease(o); mark(m, 1, false, x, cy, z, 6.2f * k, 4.2f * k, 0, alpha(GOLD, 0.8f * on)); mark(m, 1, false, x, cy, z, 3.6f * k, 3.6f * k, 0.78f, alpha(BLUSH, 0.8f * on)); mark(m, 1, false, x, cy, z, 2.6f * k, 2.0f * k, 0, alpha(WHITE, 0.9f * on)); hoop(m, SOFT, 0.9f, r, 1.0f, -0.3f, 6, 0, alpha(TEAL, 0.95f * on)); hoop(m, SOFT, 1.6f, r - 0.5f, 0.9f, -0.5f, 6, 0, alpha(ROSE, 0.92f * on)); }
        sparks(m, m.some(12, 6), 9, x, cy, z, 7, 0.6f, 0.3f, e / 18);
    }

    // ------------------------------------------------------------------ Cleansing Tea: 66 ticks, the cups land at 18
    private static void tea(MagicMesh m, float t) {
        float lay = smooth((t - 3.5f) / 5) * (1 - smooth((t - 55) / 6)), S = 2.15f * mix(0.10f, 1, lay) * smooth((t - 2) / 2) * (1 - smooth((t - 61) / 3)), hx = t < 30 ? mix(-0.2f, -0.67f, smooth((t - 3) / 3)) : -0.5f, hy = t < 30 ? mix(1.05f, 1.8f, smooth((t - 3) / 3)) : mix(1.7f, 1.05f, smooth((t - 56) / 5)), x = mix(hx, 0, lay), y = mix(hy, 2.72f, lay) + 0.5f * sin(lay * PI) + 0.04f * sin(t * 0.15f), z = mix(0.3f, 0, lay), tilt = 1.3f * (1 - lay), top = y + 0.03f, set = 1 - smooth((t - 52) / 4);
        // 1 the white cloth, thrown out, turns flat in the air and is a table
        if (S > 0.02f) { stand(sin(tilt) * 0.8f, cos(tilt), sin(tilt) * 0.6f, t < 20 ? 2.2f * ease((t - 3) / 10) : 2.2f + (t > 54 ? (t - 54) * 0.25f : 0)); tall = 0.52f + 0.9f * sin(lay * PI) * 0.4f; show(m, MaidModels.CLOTH, x, y, z, S); }
        int n = guests(m); float landed = t - 18;
        // 2 the service sits down on it, and the fat pot walks round on its little feet and pours
        for (int i = 0; i < 2; i++) { float k = click((t - 8 - i * 1.0f) / 2.2f) * set, a = i == 0 ? 0.9f : 3.7f; if (k > 0.02f) { look(cos(a), 0, sin(a), 0, 1, 0); show(m, i == 0 ? MaidModels.JUG : MaidModels.SUGAR, cos(a) * 0.62f * 0.6f, top + 1.4f * (1 - k), sin(a) * 0.62f * 0.6f, 0.80f * smooth(k * 2)); } }
        float walk = smooth((t - 9.5f) / 6.5f), k = click((t - 7) / 2.4f) * set, stop = smooth((t - 16) / 3), th = 0.5f + TAU * 0.98f * walk, ca = cos(th), sa = sin(th), step = span(t, 9, 10, 15.5f, 17), foot = sin(t * 2.6f) * step, pour = span(t, 9.8f, 10.8f, 15, 16.8f), lean = 0.42f * pour, P = 1.12f, px = ca * 0.62f * (1 - 0.55f * stop), pz = sa * 0.62f * (1 - 0.55f * stop), py = top + 1.6f * (1 - k) + 0.08f * Math.abs(foot);
        if (k > 0.02f) {
            float s = P * smooth(k * 2); for (int j = 0; j < 4; j++) { look(-sa, 0, ca, ca * lean + 0.10f * foot * -sa, 1, sa * lean + 0.10f * foot * ca); only = j; float lift = j == 2 ? 0.14f * Math.max(0, foot) : j == 3 ? 0.14f * Math.max(0, -foot) : j == 1 ? 0.10f * Math.max(0, sin(t * 0.9f)) * smooth(landed / 3) * (1 - smooth((t - 46) / 4)) : 0; show(m, MaidModels.POT, px, py + lift, pz, s); }
            if (pour > 0.03f) { look(-sa, 0, ca, ca * lean, 1, sa * lean); spot(px, py, pz, s, 1.30f, 1.40f, 0); float mx = p[0], my = p[1], mz = p[2]; for (int q = 0; q < 2; q++) { for (int j = 0; j <= 5; j++) { float f = j / 5f, a = th - 0.35f * f; m.point(mix(mx, cos(a) * 1.72f, f), my - (my - top - 0.35f) * f * f + 0.10f * sin(f * PI), mix(mz, sin(a) * 1.72f, f), q == 0 ? 0.17f : 0.08f, alpha(q == 0 ? 0xFFFF7A5C : 0xFFFFE6B0, 0.97f * pour)); } m.ribbon(q == 0 ? RIBBON : STREAK, false, 1, -t * 0.2f); } }
        }
        // 3 a cup on its saucer for everyone: filled, it hops off the table and lands before them
        for (int i = 0; i < Math.max(n, 3); i++) {
            boolean stays = i >= n; float X = 0, Y = 0, Z = 0; if (!stays) { guest(m, SEATED, i); X = p[0]; Y = p[1]; Z = p[2]; } float d = len(X, 0, Z), a = d < 0.5f ? TAU * i / Math.max(n, 3) + 0.4f : (float) Math.atan2(Z, X), c = cos(a), s = sin(a), b = click((t - 8.6f - 0.5f * i) / 2), go = stays ? 0 : clamp((t - 13.2f - 0.2f * i) / (4.6f - 0.2f * i)), away = smooth((t - 52 - i * 0.6f) / 4), R = Math.max(1.2f, d - 0.95f); if (b <= 0.02f || away >= 1) continue;
            float g = go * go * (3 - 2 * go), cr = mix(1.62f, R, g), cy = mix(top, Y + 1.0f, g) + 1.1f * sin(go * PI) + 1.0f * (1 - b) + (go >= 1 ? 0.05f * sin(t * 0.17f + i) : 0), cs = mix(0.72f, 1.05f, g) * smooth(b * 2) * (1 - away), sway = 0.22f * sin(go * TAU), fill = clamp((t - 10.5f - i) / 2); m.facing(c * cr, cy, s * cr, see);
            look(-s, 0, c, c * sway, 1, s * sway); only = 0; show(m, MaidModels.CUP, c * cr, cy, s * cr, cs); if (fill > 0.05f) { only = 1; hot = 0.15f; show(m, MaidModels.CUP, c * cr, cy - 0.12f * (1 - fill), s * cr, cs); }
            float o = clamp((landed + 0.3f) / 7); if (!stays && o > 0 && o < 1) { float on = (1 - o * o) * smooth(o * 7), q = 0.65f + 0.5f * ease(o); mark(m, 1, false, c * cr, cy + 0.6f, s * cr, 1.9f * q, 1.6f * q, 0, alpha(GOLD, 0.85f * on)); mark(m, 1, false, c * cr, cy + 0.6f, s * cr, 1.2f * q, 1.2f * q, 0.78f, alpha(BLUSH, 0.9f * on)); sparks(m, 5, 61 + i, c * cr, cy + 0.6f, s * cr, 1.8f, 0.9f, 0.24f, o); }
            // 4 its steam rises as a tall soft curtain of aurora round the one who drinks it
            if (!stays) { float rise = ease((landed + 0.5f) / 9), on = smooth((landed + 0.5f) / 3) * (1 - smooth((t - 44) / 11)); curtain(m, t, mix(c * cr, X, 0.55f), cy - 0.35f + 0.5f * (1 - rise), mix(s * cr, Z, 0.55f), 1.35f * (0.35f + 0.65f * rise), 3.9f * rise, TEAL, BLUE, ROSE, on, i * 2.1f); bless(m, t, i, X, Y, Z, on * 0.6f, TEAL, 0); }
        }
        // the pot steams too: the greatest curtain stands over the table
        float big = smooth((landed + 1) / 4) * (1 - smooth((t - 42) / 10)); curtain(m, t, 0, top + 1.5f, 0, 2.5f * (0.4f + 0.6f * ease(landed / 10)), 3.8f * ease((landed + 1) / 10), MINT, BLUE, ROSE, big, 5);
        // the whole ground is a cup that somebody has touched: rings run out over it, one after the other
        for (int i = 0; i < 5; i++) { float o = clamp((landed + 0.4f - 5.5f * i) / 15); if (o <= 0 || o >= 1) continue; float r = 1.0f + 6.2f * (i == 0 ? ease(o) : o), on = smooth(o * 6) * (1 - o * o) * (1 - 0.10f * i); hoop(m, SOFT, 0.16f + 0.30f * (1 - o), r, 0.62f - 0.04f * i, 0.72f, 6, 0, alpha(i % 2 == 0 ? TEAL : ROSE, 0.95f * on)); }
    }
}
