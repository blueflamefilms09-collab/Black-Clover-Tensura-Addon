package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * Nine attacks of the Veil-Dancer Empress (docs/owner/art/follower_rework/new_effects_4.md, section veilb): silk with folds and weight, pearls, gold and black lacquer; the things are modelled in Blender ({@link VeilBModels}).
 * Only Full Moon Draw opens with a sigil. The poses are in docs/owner/art/follower_rework/veil_empress/effects; the moments here follow them. Nothing is allocated while drawing. Render thread only.
 */
final class VeilBMoves {
    private VeilBMoves() {}
    static final java.util.Set<String> MOVES = java.util.Set.of("veil_full_moon_draw", "veil_petal_storm", "veil_moonlit_mending", "veil_empress_stun", "veil_veil_cage", "veil_rain_of_blossoms", "veil_dancing_arrow", "veil_silver_gale", "veil_crown_mirage");
    static boolean draw(String move, MagicMesh m, float t) {
        switch (move) {
            case "veil_full_moon_draw" -> moon(m, t);
            case "veil_petal_storm" -> peacock(m, t);
            case "veil_moonlit_mending" -> mending(m, t);
            case "veil_empress_stun" -> hall(m, t);
            case "veil_veil_cage" -> cage(m, t);
            case "veil_rain_of_blossoms" -> bough(m, t);
            case "veil_dancing_arrow" -> dance(m, t);
            case "veil_silver_gale" -> gale(m, t);
            case "veil_crown_mirage" -> mirage(m, t);
            default -> { return false; }
        }
        m.hold(-1);
        return true;
    }

    private static final int KIT = KIT_VEILB, SIGN = SIGN_VEILB, WHITE = 0xFFFFFFFF, ROSE = 0xFFD8406E, WINE = 0xFF7A123E, PLUM = 0xFF32103C, PEARL = 0xFFF6DCD6, SILVER = 0xFFB8C0D4, GOLD = 0xFFF0C05A, BLUSH = 0xFFF49AB4;
    private static final float TAU = 6.2832f, PI = 3.1416f;

    // ------------------------------------------------------------------ frames: the side (their left), up and front axis and the place; a small stack of them
    private static final float[] F = new float[12 * 12], w = new float[12], see = new float[10], P = new float[3];
    private static int o;
    private static void at(float x, float y, float z) { o = 0; java.util.Arrays.fill(F, 0, 12, 0); F[0] = F[4] = F[8] = 1; F[9] = x; F[10] = y; F[11] = z; gone = 0; bright = 1; tint = WHITE; low = -99; }
    private static void push() { System.arraycopy(F, o, F, o + 12, 12); o += 12; }
    private static void pop() { o -= 12; }
    private static void shift(float a, float b, float c) { for (int k = 0; k < 3; k++) F[o + 9 + k] += F[o + k] * a + F[o + 3 + k] * b + F[o + 6 + k] * c; }
    private static void size(float a, float b, float c) { for (int k = 0; k < 3; k++) { F[o + k] *= a; F[o + 3 + k] *= b; F[o + 6 + k] *= c; } }
    private static void size(float a) { size(a, a, a); }
    private static void spin(int i, int j, float a) { float c = cos(a), s = sin(a); for (int k = 0; k < 3; k++) { float x = F[o + i + k], y = F[o + j + k]; F[o + i + k] = x * c + y * s; F[o + j + k] = y * c - x * s; } }
    /** The front goes to their left. */
    private static void yaw(float a) { spin(6, 0, a); }
    /** The front goes up. */
    private static void pitch(float a) { spin(6, 3, a); }
    /** Their left side goes up. */
    private static void roll(float a) { spin(0, 3, a); }
    private static void spot(float a, float b, float c) { for (int k = 0; k < 3; k++) P[k] = F[o + 9 + k] + F[o + k] * a + F[o + 3 + k] * b + F[o + 6 + k] * c; }
    /** The up axis points along d, the front as near to f as it can. */
    private static void along(float dx, float dy, float dz, float fx, float fy, float fz) {
        float l = 1 / Math.max(1e-5f, len(dx, dy, dz)); dx *= l; dy *= l; dz *= l; float q = fx * dx + fy * dy + fz * dz; fx -= dx * q; fy -= dy * q; fz -= dz * q; l = len(fx, fy, fz); if (l < 1e-3f) { fx = 1 - dx * dx; fy = -dx * dy; fz = -dx * dz; l = Math.max(1e-3f, len(fx, fy, fz)); } fx /= l; fy /= l; fz /= l;
        F[o + 3] = dx; F[o + 4] = dy; F[o + 5] = dz; F[o + 6] = fx; F[o + 7] = fy; F[o + 8] = fz; F[o] = dy * fz - dz * fy; F[o + 1] = dz * fx - dx * fz; F[o + 2] = dx * fy - dy * fx;
    }

    // ------------------------------------------------------------------ solid things
    /** 0 = whole .. 1 = burnt away along the grain of its picture. */
    private static float gone;
    private static final float[] open = new float[4];
    private static float bright;
    private static int tint;
    /** Below this height of the model it fades out over {@link #soft} blocks. */
    private static float low, soft = 1;
    /** While set, great things open like a window round the line from the eye to her, so that they never hide her from behind. */
    private static boolean pane;
    /** Faces longer than this are cut finer where the window goes through them. */
    private static float fine;
    private static float window(MagicMesh m, float x, float y, float z) {
        float ex = m.eye(0), ey = m.eye(1), ez = m.eye(2), dx = -ex, dy = 1.05f - ey, dz = -ez, s = ((x - ex) * dx + (y - ey) * dy + (z - ez) * dz) / Math.max(0.01f, dx * dx + dy * dy + dz * dz);
        return s <= 0.02f || s >= 0.93f ? 1 : clamp((len(x - ex - dx * s, y - ey - dy * s, z - ez - dz * s) / s - 1.25f) / 0.8f);
    }
    /** Whether the line from the eye to her goes through the great face in {@link #w}. */
    private static boolean crossed(MagicMesh m) {
        for (int r = 0; r < 5; r++) for (int q = 0; q < 5; q++) { float u = q / 4f, v = r / 4f; if (window(m, over(w, 0, 3, 0, u, v), over(w, 0, 3, 1, u, v), over(w, 0, 3, 2, u, v)) < 0.6f) return true; }
        return false;
    }
    private static float over(float[] a, int from, int step, int j, float u, float v) { return mix(mix(a[from + j], a[from + step + j], u), mix(a[from + 3 * step + j], a[from + 2 * step + j], u), v); }
    private static int left(float on) { return on >= 0.999f ? 250 : (int) (255 * 0.215f * clamp(on)); }
    private static void show(MagicMesh m, Props.Model d) {
        if (gone >= 1) return;
        float ex = m.eye(0), ey = m.eye(1), ez = m.eye(2), hand = (F[o + 1] * F[o + 5] - F[o + 2] * F[o + 4]) * F[o + 6] + (F[o + 2] * F[o + 3] - F[o] * F[o + 5]) * F[o + 7] + (F[o] * F[o + 4] - F[o + 1] * F[o + 3]) * F[o + 8];
        if (Math.abs(hand) < 1e-9f) return;
        float heat = gone > 0 ? 0.55f * smooth(gone * 1.6f) : 0;
        for (int i = 0; i < d.faces; i++) {
            for (int k = 0; k < 4; k++) { float a = d.at[i * 12 + k * 3], b = d.at[i * 12 + k * 3 + 1], c = d.at[i * 12 + k * 3 + 2]; for (int j = 0; j < 3; j++) w[k * 3 + j] = F[o + 9 + j] + F[o + j] * a + F[o + 3 + j] * b + F[o + 6 + j] * c; }
            put(m, d, i, ex, ey, ez, hand < 0 ? -1 : 1, heat);
        }
    }
    /** The face i with its corners in {@link #w}. */
    private static void put(MagicMesh m, Props.Model d, int i, float ex, float ey, float ez, int hand, float heat) {
        int kind = d.kind[i] & 7;
        float ax = w[6] - w[0], ay = w[7] - w[1], az = w[8] - w[2], bx = w[9] - w[3], by = w[10] - w[4], bz = w[11] - w[5], nx = ay * bz - az * by, ny = az * bx - ax * bz, nz = ax * by - ay * bx, l = len(nx, ny, nz) * hand;
        if (Math.abs(l) < 1e-7f) return; nx /= l; ny /= l; nz /= l;
        if (nx * (ex - w[0]) + ny * (ey - w[1]) + nz * (ez - w[2]) <= 0) { if (kind != 4) return; nx = -nx; ny = -ny; nz = -nz; }
        float lit = (kind == 2 ? 0.97f + 0.05f * ny : 0.84f + 0.17f * ny + 0.17f * (nx * 0.55f - nz * 0.83f)) * bright;
        if (kind == 1) { float hx = ex - w[0], hy = ey - w[1], hz = ez - w[2], h = 1 / Math.max(1e-3f, len(hx, hy, hz)), s; hx = hx * h + 0.36f; hy = hy * h + 0.78f; hz = hz * h - 0.51f; s = Math.max(0, (nx * hx + ny * hy + nz * hz) / Math.max(1e-3f, len(hx, hy, hz))); s *= s; s *= s; lit += 0.26f * s * s; }
        if (pane && len(w[6] - w[0], w[7] - w[1], w[8] - w[2]) > fine && crossed(m)) {
            int a = i * 4, g = fine > 1.5f ? 5 : 3; float on = 1 - gone;
            for (int r = 0; r < g; r++) {
                for (int e = 0; e < 2; e++) for (int q = 0; q <= g; q++) {
                    float u = q / (float) g, v = (r + e) / (float) g; for (int j = 0; j < 3; j++) P[j] = over(w, 0, 3, j, u, v);
                    int c = blend(blend(d.col[a], d.col[a + 1], u), blend(d.col[a + 3], d.col[a + 2], u), v); if (heat > 0) c = blend(c, 0xFFFFE4E8, heat);
                    m.node(P[0], P[1], P[2], over(d.uv, i * 8, 2, 0, u, v), over(d.uv, i * 8, 2, 1, u, v), left(Math.min(on, window(m, P[0], P[1], P[2]))) << 24 | tone(c >> 16 & 255, lit * (tint >> 16 & 255)) << 16 | tone(c >> 8 & 255, lit * (tint >> 8 & 255)) << 8 | tone(c & 255, lit * (tint & 255)));
                }
                m.net(KIT, false, g + 1);
            }
            return;
        }
        if (pane) { float most = 0; for (int k = 0; k < 4; k++) most = Math.max(most, open[k] = window(m, w[k * 3], w[k * 3 + 1], w[k * 3 + 2])); if (most < 0.02f) return; }
        for (int q = 0; q < 4; q++) {
            int k = q < 2 ? q : 5 - q, c = d.col[i * 4 + k]; if (heat > 0) c = blend(c, 0xFFFFE4E8, heat);
            float on = 1 - gone; if (low > -90) on = Math.min(on, (d.at[i * 12 + k * 3 + 1] - low) / soft); if (pane) on = Math.min(on, open[k]);
            m.node(w[k * 3], w[k * 3 + 1], w[k * 3 + 2], d.uv[i * 8 + k * 2], d.uv[i * 8 + k * 2 + 1], left(on) << 24 | tone(c >> 16 & 255, lit * (tint >> 16 & 255)) << 16 | tone(c >> 8 & 255, lit * (tint >> 8 & 255)) << 8 | tone(c & 255, lit * (tint & 255)));
        }
        m.net(KIT, false, 2);
    }
    private static int tone(int c, float k) { return Math.max(0, Math.min(255, (int) (c * k / 255f))); }
    private static float len(float x, float y, float z) { return (float) Math.sqrt(x * x + y * y + z * z); }
    private static float back(float x) { x = clamp(x) - 1; return 1 + x * x * (2.4f * x + 1.4f); }

    // ------------------------------------------------------------------ silk: a free surface with folds, seen from both sides, shaded by the way it lies
    private static final int ROSES = 0, SILVERS = 32, NIGHTS = 192, LAMPS = 224, TIDE = 224 + 184 * 256;
    private static final int WIDE = 13, LONG = 28;
    private static final float[] sx = new float[WIDE * LONG], sy = new float[WIDE * LONG], sz = new float[WIDE * LONG], so = new float[LONG];
    /** The knot (i along, k across) of the next cloth. */
    private static void knot(int i, int k, float x, float y, float z) { int q = i * WIDE + k; sx[q] = x; sy[q] = y; sz[q] = z; }
    /** The cloth of {@code n} rows with {@code c} knots each: front and back have a band of the sheet each; one tile is {@code tile} blocks long. {@link #so} = how much of each row is there. */
    private static void cloth(MagicMesh m, int n, int c, int front, int behind, float tile, float scroll, int col) { cloth(m, n, c, front, behind, tile, scroll, col, WHITE); }
    private static void cloth(MagicMesh m, int n, int c, int front, int behind, float tile, float scroll, int col, int colBehind) {
        float go = 0, ex = m.eye(0), ey = m.eye(1), ez = m.eye(2);
        for (int i = 0; i + 1 < n; i++) {
            int mid = c / 2, a = i * WIDE + mid, b = a + WIDE; float l = Math.min(1, len(sx[b] - sx[a], sy[b] - sy[a], sz[b] - sz[a]) / tile), from = frac(go + scroll) * 32, to = Math.min(63.8f, from + l * 32); from = Math.max(0.2f, from); go += l;
            if (so[i] < 0.03f && so[i + 1] < 0.03f) continue;
            for (int k = 0; k + 1 < c; k++) {
                int p = i * WIDE + k, q = p + 1, r = q + WIDE, s = p + WIDE;
                float ax = sx[r] - sx[p], ay = sy[r] - sy[p], az = sz[r] - sz[p], bx = sx[s] - sx[q], by = sy[s] - sy[q], bz = sz[s] - sz[q], nx = ay * bz - az * by, ny = az * bx - ax * bz, nz = ax * by - ay * bx, d = len(nx, ny, nz); if (d < 1e-6f) continue;
                boolean face = nx * (ex - sx[p]) + ny * (ey - sy[p]) + nz * (ez - sz[p]) > 0; int band = face ? front : behind, cc = face ? col : colBehind;
                for (int e = 0; e < 4; e++) {
                    int at = e == 0 ? p : e == 1 ? q : e == 2 ? s : r, I = e < 2 ? i : i + 1, K = k + (e & 1); float g = light(I, K, n, c, face), u = (band & 255) + 0.3f + 31.4f * K / (c - 1);
                    m.node(sx[at], sy[at], sz[at], u / 256f, ((band >> 8) + (e < 2 ? from : to)) / 256f, left(pane ? Math.min(so[I], window(m, sx[at], sy[at], sz[at])) : so[I]) << 24 | tone(cc >> 16 & 255, 255 * g) << 16 | tone(cc >> 8 & 255, 255 * g) << 8 | tone(cc & 255, 255 * g));
                }
                m.net(KIT, false, 2);
            }
        }
    }
    /** The same free surface as see-through silk: the soft folds in a corner of the sign sheet, in one colour. */
    private static void gauze(MagicMesh m, int n, int c, int col, float thick) {
        for (int i = 0; i + 1 < n; i++) {
            for (int e = 0; e < 2; e++) for (int k = 0; k < c; k++) { int I = i + e, at = I * WIDE + k; float g = 1.05f * light(I, k, n, c, true); m.node(sx[at], sy[at], sz[at], (0.5f + 35f * k / (c - 1)) / 256f, (0.5f + 35f * I / (n - 1)) / 256f, (int) (255 * clamp(thick * so[I] * (pane ? window(m, sx[at], sy[at], sz[at]) : 1))) << 24 | tone(col >> 16 & 255, 255 * g) << 16 | tone(col >> 8 & 255, 255 * g) << 8 | tone(col & 255, 255 * g)); }
            m.net(SIGN, false, c);
        }
    }
    /** How bright the cloth is at a knot, from the way it lies there. */
    private static float light(int i, int k, int n, int c, boolean face) {
        int a = Math.max(0, i - 1) * WIDE + k, b = Math.min(n - 1, i + 1) * WIDE + k, d = i * WIDE + Math.max(0, k - 1), e = i * WIDE + Math.min(c - 1, k + 1);
        float ax = sx[b] - sx[a], ay = sy[b] - sy[a], az = sz[b] - sz[a], bx = sx[e] - sx[d], by = sy[e] - sy[d], bz = sz[e] - sz[d], nx = by * az - bz * ay, ny = bz * ax - bx * az, nz = bx * ay - by * ax, l = (face ? 1 : -1) / Math.max(1e-6f, len(nx, ny, nz));
        return 0.80f + (0.16f * ny + 0.26f * (nx * 0.75f - nz * 0.55f) + 0.10f * nz) * l;
    }

    // ------------------------------------------------------------------ pictures of the sheet that look at you, cords and soft mist
    private static final int[] PETAL0 = {72, 64, 32, 32}, PETAL1 = {104, 64, 32, 32}, PETAL2 = {136, 64, 32, 32}, RAY = {232, 96, 24, 24}, STEEL = {66, 122, 28, 28}, GILT = {34, 122, 28, 28}, PEONY = {96, 184, 32, 32}, FIGURE = {184, 96, 16, 24};
    private static float u(int[] p, float k) { return (p[0] + 0.3f + (p[2] - 0.6f) * k) / 256f; }
    private static float v(int[] p, float k) { return (p[1] + p[3] - 0.3f - (p[3] - 0.6f) * k) / 256f; }
    private static void card(MagicMesh m, int[] p, float x, float y, float z, float hw, float hh, float turn, int col, float on) {
        if (hw <= 0.01f || on <= 0.03f) return; col = left(on) << 24 | col & 0xFFFFFF;
        m.facing(x, y, z, see); float c = cos(turn), s = sin(turn);
        for (int k = 0; k < 4; k++) { float a = (k % 2 == 0 ? -1 : 1) * hw, b = (k < 2 ? -1 : 1) * hh, A = a * c - b * s, B = a * s + b * c; m.node(x + see[3] * A + see[6] * B, y + see[4] * A + see[7] * B, z + see[5] * A + see[8] * B, u(p, k % 2), v(p, k < 2 ? 0 : 1), col); }
        m.net(KIT, false, 2);
    }
    private static final int MOST = 28;
    private static final float[] cx = new float[MOST], cy = new float[MOST], cz = new float[MOST], cw = new float[MOST], co = new float[MOST];
    private static int count;
    private static void pt(float x, float y, float z, float half, float on) { if (count < MOST) { cx[count] = x; cy[count] = y; cz[count] = z; cw[count] = half; co[count++] = on; } }
    /** The cord is a glowing thread: bright, with an amber edge and a soft light round it. */
    private static boolean glowing;
    private static void thread(MagicMesh m) {
        for (int i = 1; i < count; i += 2) m.sprite(SOFT, false, cx[i], cy[i], cz[i], 0.60f, 0, alpha(0xFFFFB838, 0.55f * co[i]));
        glowing = true; cord(m, STEEL, 0xFFFFDC7A); glowing = false;
    }
    /** A round cord through the points: a stuff of the sheet, turned to you, dark along both edges. */
    private static void cord(MagicMesh m, int[] p, int col) {
        int n = count; count = 0; int rim = glowing ? blend(col, 0xFFB04A08, 0.55f) & 0xFFFFFF : blend(col, 0xFF3A1028, 0.62f) & 0xFFFFFF; col &= 0xFFFFFF;
        for (int i = 0; i + 1 < n; i++) {
            if (co[i] < 0.03f && co[i + 1] < 0.03f) continue;
            for (int e = 0; e < 2; e++) {
                int k = i + e, a = Math.max(0, k - 1), b = Math.min(n - 1, k + 1); float dx = cx[b] - cx[a], dy = cy[b] - cy[a], dz = cz[b] - cz[a], vx = m.eye(0) - cx[k], vy = m.eye(1) - cy[k], vz = m.eye(2) - cz[k], x = dy * vz - dz * vy, y = dz * vx - dx * vz, z = dx * vy - dy * vx, q = cw[k] / Math.max(1e-5f, len(x, y, z)), V = v(p, (i % 4 + e) / 4f); int on = left(co[k]) << 24;
                m.node(cx[k] - x * q, cy[k] - y * q, cz[k] - z * q, u(p, 0), V, on | rim); m.node(cx[k], cy[k], cz[k], u(p, 0.5f), V, on | col); m.node(cx[k] + x * q, cy[k] + y * q, cz[k] + z * q, u(p, 1), V, on | rim);
            }
            m.net(KIT, false, 3);
        }
    }
    /** Soft pearl mist: a corner of the sign sheet, an ordinary see-through picture. */
    private static void mist(MagicMesh m, int i, float x, float y, float z, float half, int col, float on) {
        if (half <= 0.02f || on <= 0.03f) return; m.facing(x, y, z, see); float near = clamp((see[9] / half - 1.3f) / 2f), g = i * 1.7f, c = cos(g) * half, s = sin(g) * half; col = alpha(col, clamp(on) * near); if (col >>> 24 < 6) return;
        for (int k = 0; k < 4; k++) { float a = k % 2 == 0 ? -1 : 1, b = k < 2 ? -1 : 1, A = a * c - b * s, B = a * s + b * c; m.node(x + see[3] * A + see[6] * B, y + see[4] * A + see[7] * B, z + see[5] * A + see[8] * B, (k % 2 == 0 ? 220.5f : 255.5f) / 256f, (k < 2 ? 255.5f : 220.5f) / 256f, col); }
        m.net(SIGN, false, 2);
    }

    // ================================================================== Full Moon Draw: the sigil, the full moon in it, drawn out to one great arrow over her head, the lane with its hanging bow wave, a thin new moon
    private static final float SKY = 6.1f, BACK = -3.4f, BIG = 3.3f, SHOT = 33;
    /** A sigil by day: the lines in a full colour over a dark shadow of themselves, written round the circle by {@code pen} 0..1. */
    private static void seal(MagicMesh m, float x, float y, float z, float nx, float nz, float half, float pen, float turn, float on) {
        if (pen <= 0 || on <= 0.02f) return; int n = 20; float ax = nz, az = -nx;
        for (int pass = 0; pass < 2; pass++) for (int i = 0; i < n; i++) {
            float a = TAU * i / n, b = TAU * (i + 1) / n; int c = pass == 0 ? alpha(PLUM, 0.62f * on) : alpha(0xFFE0336E, on); float h = half * (pass == 0 ? 1.012f : 1), off = pass == 0 ? -0.05f : 0;
            for (int r = 0; r < 3; r++) for (int e = 0; e < 2; e++) {
                float g = e == 0 ? a : b, R = r == 0 ? 1.012f : r == 1 ? 0.6f : 0, u = cos(g) * R, v = sin(g) * R, late = r == 0 ? 0 : r == 1 ? 0.12f : 0.3f, U = cos(g + turn) * R * h, V = sin(g + turn) * R * h;
                m.node(x + ax * U + nx * off, y + V, z + az * U + nz * off, 0.5f + 0.5f * u, 0.5f - 0.5f * v, alpha(c, clamp((pen * 1.35f - late - 0.75f * (g / TAU)) * 6)));
            }
            m.net(SIGN, false, 2);
        }
    }
    /** The outline of the great arrow: how thick it is at s = -1 (tail) .. 1 (point). */
    private static float shaft(float s) { return 0.62f * (float) Math.pow(clamp(1 - s * s * s * s), 0.4) + 0.42f * (float) Math.exp(-(s + 0.05f) * (s + 0.05f) * 5); }
    /** The moon with its pole axis along the present frame's front: {@code k} 0 = a ball of {@link #BIG}, 1 = drawn out from {@code tail} to {@code tip}. */
    private static void drawn(MagicMesh m, float big, float k, float tail, float tip, float hum) {
        Props.Model d = VeilBModels.MOON; float ex = m.eye(0), ey = m.eye(1), ez = m.eye(2), heat = gone > 0 ? 0.55f * smooth(gone * 1.6f) : 0;
        for (int i = 0; i < d.faces; i++) {
            for (int j = 0; j < 4; j++) {
                float x = d.at[i * 12 + j * 3], y = d.at[i * 12 + j * 3 + 1], s = d.at[i * 12 + j * 3 + 2], r = (float) Math.sqrt(x * x + y * y), q = r < 1e-4f ? 0 : 1 / r;
                float g = smooth(k * 1.75f - 0.75f * Math.abs(s) * 0 - 0.75f * (1 - Math.abs(s))), z = mix(s * big, mix(tail, tip, (s + 1) / 2), g), R = mix(r * big, shaft(s), g) * (1 + hum * sin(s * 9 + hum * 400));
                x *= q * R; y *= q * R;
                for (int e = 0; e < 3; e++) w[j * 3 + e] = F[o + 9 + e] + F[o + e] * x + F[o + 3 + e] * y + F[o + 6 + e] * z;
            }
            put(m, d, i, ex, ey, ez, 1, heat);
        }
    }
    private static void moon(MagicMesh m, float t) {
        if (t <= 0 || t >= 90) return;
        float pull = smooth((t - 17.5f) / 13), after = t - SHOT, hit = t - 36, fly = after <= 0 ? 0 : 3.7f * after + 0.15f * after * after, dusk = smooth(t / 12) * (1 - smooth((t - 36) / 10));
        m.sprite(SOFT, false, 0, SKY, BACK - 0.5f, 10.5f * (0.6f + 0.4f * dusk), 0, alpha(0xFF6A2C78, 0.55f * dusk));          // a piece of evening behind it, so that pearl and rose stand out by day
        // the sigil, turned a little to the side
        float open = clamp((t - 0.5f) / 15), off = smooth((t - 29) / 7), nx = 0.52f, nz = 0.854f;
        if (off < 1) { seal(m, 0, SKY, BACK, nx, nz, 4.4f + 0.8f * off, open, 0.10f * sin(t * 0.05f), 1 - off); m.sigil(SIGN, 0, SKY, BACK, nx, 0, nz, 4.4f + 0.8f * off, 0, 0, open, off, 0xB0FF6A9C, 0x70FF7AA6); }
        // the moon and the arrow it becomes
        if (t > 8 && t < 47) {
            float rise = back((t - 8) / 9), axis = mix(SKY, 3.95f, pull), dip = smooth((after - 0.2f) / 3), y = mix(axis, 1.9f, dip), tail = mix(-BIG, -4.3f, pull), tip = mix(BIG, 6.2f, pull), z = mix(BACK, -0.6f, pull) + fly;
            at(0, y, z); pitch(after > 0 ? -0.24f * span(after, 0, 1, 2, 4) : -0.03f * pull); gone = clamp((t - 40) / 6.5f); bright = 0.92f + 0.1f * pull;
            float hum = pull > 0.9f && after < 0 ? 0.018f * sin(t * 2.6f) : 0;
            m.halo(0, y, z, 2.5f, mix(5.4f, 3.2f, pull) * rise, alpha(0xFFFF6E9E, 0.42f * (1 - gone)));
            drawn(m, BIG * rise, pull, tail, tip, hum);
            float head = back((pull - 0.55f) / 0.42f);
            if (pull > 0.55f) {
                push(); shift(0, 0, tip - 0.9f); size(1.55f * head); roll(0.5f + t * (after > 0 ? 0.16f : 0.01f)); show(m, VeilBModels.ARROWHEAD); pop();
                for (int i = 0; i < 4; i++) { push(); shift(0, 0, tail + 4.1f); roll(0.785f + TAU * i / 4 + (after > 0 ? after * 0.16f : 0)); size(1.5f * back((pull - 0.62f - 0.04f * i) / 0.3f)); show(m, VeilBModels.VANE); pop(); }
            }
            // the string of light: from her hand to the pole of the moon, which it draws out
            if (t > 15 && after < 0.4f) { float hx = 0.39f, hy = 1.43f, hz = mix(0.31f, 0.10f, smooth((t - 17) / 13)); for (int s = 0; s < 2; s++) { for (int i = 0; i < 7; i++) { float q = i / 6f; pt(mix(hx, 0, q), mix(hy, y, q) - 0.25f * sin(PI * q) * (1 - pull), mix(hz, z + (s == 0 ? tail : tip), q), 0.05f, smooth((t - 15) / 2)); } cord(m, STEEL, 0xFFFFE2EC); } }
        }
        // the sea of silk parts behind the arrow: a high smooth wall of it on both sides of the lane, curling outward, that settles to a long low swell and stays till she lowers the bow
        if (after > 0.3f && t < 67) {
            float head = fly + 5, last = Math.min(25, head), calm = smooth((t - 41) / 11), life = mix(1, 0.55f, calm) * (1 - smooth((t - 59) / 7)), wide = 0.95f + 0.045f * Math.min(after, 22);
            for (int s = -1; s < 2; s += 2) {
                int n = 24, c = 8; float from = 1.5f; if (last - from < 1) continue;
                for (int i = 0; i < n; i++) {
                    float z = mix(from, last, i / (n - 1f)), rise = back((head - 2.5f - z) / 7.5f) * smooth((z - from + 0.5f) / 3.5f) * (last < head ? smooth((last - z + 0.6f) / 4) : 1), H = (0.10f + 4.4f * rise * (0.84f + 0.20f * sin(z * 0.50f - after * 0.20f + 1.2f * s))) * life, curl = rise * mix(1, 0.75f, calm), fold = 0.16f * sin(z * 0.95f + after * 0.10f + 2 * s);
                    so[i] = 1 - smooth((t - 61) / 5);
                    for (int k = 0; k < c; k++) { float q = k / (c - 1f), over = smooth((q - 0.55f) / 0.45f); knot(i, k, s * (wide + fold * (0.4f + 0.6f * q) + 0.35f * H * q * q + 0.42f * H * curl * over), 0.03f + H * (sin(Math.min(1, q * 1.22f) * PI / 2) - 0.30f * curl * over * over), z); }
                }
                cloth(m, n, c, TIDE, TIDE, 5.5f, -after * 0.02f, WHITE, 0xFFF4E2F0);
            }
        }
        if (after > 0.5f && t < 66) {
            // long veils trail from the head of the arrow
            if (gone < 1 && t < 47) for (int i = 0; i < 6; i++) {
                float g = TAU * i / 6 + 0.3f + t * 0.10f, z0 = 4.6f + fly, y0 = mix(3.95f, 1.9f, smooth(after / 3)); int n = 9; float l = Math.min(7.5f, 1 + 2.4f * after);
                for (int k = 0; k < n; k++) { float q = k / (n - 1f), r = 0.45f + 2.1f * (float) Math.pow(q, 0.75) + 0.16f * sin(q * 9 - t * 0.9f + i), G = g - q * 0.35f, hw = 0.16f + 0.42f * sin(PI * (0.12f + 0.8f * q)), x = sin(G) * r, Y = y0 + cos(G) * r * 0.82f; so[k] = (1 - smooth((t - 40) / 6)) * (q > 0.95f ? 0.5f : 1); for (int e = 0; e < 3; e++) { float b = (e - 1) * hw, c = e == 1 ? 0.12f : 0; knot(k, e, x + cos(G) * b + sin(G) * c, Math.max(0.05f, Y - sin(G) * b + cos(G) * c), z0 - q * l); } }
                cloth(m, n, 3, i % 2 == 0 ? SILVERS : ROSES, i % 2 == 0 ? ROSES : SILVERS, 1.6f, -t * 0.05f, WHITE);
            }
            for (int i = 0, n = m.some(16, 8); i < n; i++) { float z = 2.5f + 22 * i / (n - 1f), a = after - (z - 1.6f) / 1.5f, q = a / 10; if (q <= 0 || q >= 1) continue; mist(m, i, 1.6f * sin(i * 2.4f), 0.4f + 1.3f * q, z, 0.9f + 1.5f * q, i % 2 == 0 ? 0xFFF4B8C8 : 0xFFD0D0E6, 0.75f * (1 - q)); }
        }
        if (hit > -1.5f && hit < 9) { float k = 1 - clamp(hit / 9); m.halo(0, 2, 5, 1, 6f, alpha(0xFFFF6E9E, 0.7f * k)); }
        // the sky behind her stays empty; then a thin new moon
        if (t > 43) { float in = back((t - 43) / 9), out = clamp((t - 78) / 11); m.sprite(SOFT, false, 0, SKY, BACK, 5.6f, 0, alpha(0xFF6A2C78, 0.5f * smooth((t - 42) / 7) * (1 - out))); at(0, SKY - 0.5f + 0.5f * smooth((t - 43) / 14), BACK); yaw((float) Math.atan2(m.eye(0), m.eye(2) - BACK) + 0.25f); roll(-0.45f + 0.05f * sin(t * 0.1f)); size(3.0f * in); gone = out; show(m, VeilBModels.SICKLE); }
    }

    // ================================================================== Petal Storm: a peacock of rose petals as tall as a house opens its wheel, throws it forward, and the feathers strike a rolling wall of petals out of the ground on all sides
    private static final int[] TONES = {WHITE, 0xFFF0C8D4, 0xFFFFE6E8};
    private static void peacock(MagicMesh m, float t) {
        if (t <= 0 || t >= 88) return;
        float hit = 30, after = t - hit, rise = back((t - 7) / 10), open = smooth((t - 14) / 9.5f), rustle = span(t, 23, 24.5f, 27.5f, 29) * sin(t * 4.4f), strike = smooth((after + 2.6f) / 3.2f), bow = smooth((t - 52) / 10), end = clamp((t - 65) / 14);
        // the bird, turned a little so that the wheel is seen from the side as well
        if (t > 7 && t < 80) {
            pane = true; fine = 99; at(-0.3f, -0.4f + 0.12f * sin(t * 0.2f) - 5.2f * (1 - rise), -3.7f); yaw(0.72f); size(1.12f); float breath = 1 + 0.012f * sin(t * 0.33f), lean = -0.10f * open + 0.34f * strike * (1 - smooth((after - 9) / 10)) + 0.30f * bow;
            push(); shift(0, 1.6f, 0); pitch(-lean * 0.7f); shift(0, -1.6f, 0); gone = end; size(breath); show(m, VeilBModels.BIRD);
            for (int s = -1; s < 2; s += 2) { float flap = 0.10f + 1.05f * span(after, -5, -2, 1, 7) + 0.35f * open * (1 - strike); push(); shift(0.86f * s, 3.05f, 0.75f); if (s < 0) size(-1, 1, 1); roll(flap); yaw(-0.35f * flap); show(m, VeilBModels.BIRDWING); pop(); }
            push(); shift(0, 3.45f, 1.15f); float nod = 0.10f * sin(t * 0.21f) - 0.22f * open * (1 - strike) + 0.50f * strike * (1 - smooth((after - 8) / 9)) + 1.35f * bow; pitch(-nod); show(m, VeilBModels.BIRDNECK);
            shift(0, 2.35f, 0.15f); pitch(-0.35f * nod + 0.15f * open); size(1.25f); show(m, VeilBModels.BIRDHEAD); pop(); pop();
            // the wheel
            int n = 13; float shut = clamp((after - 13) / 10), fall = strike * (1 - smooth((after - 5) / 8)) ;
            for (int row = 0; row < 2; row++) for (int i = 0, c = row == 0 ? n : 12; i < c; i++) {
                float e = c == 1 ? 0 : 2f * i / (c - 1) - 1, late = clamp(open * 1.5f - 0.5f * Math.abs(e)), g = e * 1.72f * late * (1 - 0.86f * smooth((after - 14) / 10)), grow = smooth((t - 8 - 1.5f * Math.abs(e)) / 8);
                push(); shift(0, 3.05f, -1.05f - 0.12f * row); float back = mix(1.25f, 0.16f, late) - 1.30f * fall * (0.6f + 0.4f * cos(g)) + 1.0f * smooth((after - 14) / 10);
                pitch(back + 0.05f * rustle * ((i & 1) == 0 ? 1 : -1)); roll(-g + 0.018f * rustle * ((i & 1) == 0 ? 1 : -1)); shift(0, 0.35f, 0); size((row == 0 ? 1f - 0.05f * (i & 1) : 1f) * Math.max(0.02f, grow)); gone = clamp(end * 1.7f - 0.7f * rnd(i, 4));
                show(m, row == 0 ? VeilBModels.PLUME : VeilBModels.UNDERPLUME); pop();
            }
            gone = 0; pane = false;
        }
        // the wall of petals: it rolls outward, in three tones, thick, and breaks up at its edge
        if (after > -0.5f && after < 34) {
            float q = clamp((after + 0.5f) / 17), go = 1 - (1 - q) * (1 - q), on = 1 - smooth((after - 14) / 9);
            float r0 = 2.6f + 7.3f * go, h0 = 1.75f * ease((after + 0.5f) / 3f) * (1 - 0.35f * q), spun = after * 0.32f; roll(m, r0, h0, 1.1f * h0, after * 0.11f, 0.03f * after, on, 0xFFE0A8BC);
            for (int k = 0; k < 2; k++) for (int i = 0, n = m.some(27, 14); i < n; i++) {      // big petals ride on it, torn up at its back and thrown over its front
                float g = TAU * (i + k / 2f) / n + 0.03f * after, wild = rnd(i + 31 * k, 12), a = spun * (0.8f + 0.5f * rnd(i, 41 + k)) + TAU * rnd(i + 31 * k, 40), big = 0.9f + 0.5f * wild, x = r0 + 0.25f - cos(a) * h0 * (0.62f + 0.35f * wild), y = h0 * 0.55f + sin(a) * h0 * (0.66f + 0.55f * wild); if (y < 0.25f) continue;
                at(sin(g) * x, Math.max(0.12f, y), cos(g) * x); yaw(g + 1.8f * (rnd(i, 44 + k) - 0.5f)); pitch(1.57f - a + 0.5f); roll(2.4f * (rnd(i, 13 + k) - 0.5f)); shift(0, 0.2f, 0); size(1.75f * big * ease((after + 0.5f) / 2.5f), 1.55f * big, 1.5f); tint = TONES[(i + 2 * k) % 3]; gone = clamp(1.25f - on * 1.25f + 0.3f * wild * (1 - on)); show(m, VeilBModels.PETAL);
            }
            tint = WHITE; gone = 0;
            for (int i = 0, n = m.some(36, 18); i < n; i++) {                       // the storm over it: single petals whirl round as they go out
                float g = TAU * (i * 0.618f), s = after + 0.5f - 3 * rnd(i, 2), life = 14 + 9 * rnd(i, 3), f = s / life; if (f <= 0 || f >= 1) continue;
                float r = 2.2f + (6.0f + 3.6f * rnd(i, 5)) * (1 - (1 - f) * (1 - f)), y = 0.8f + (2.0f + 3.8f * rnd(i, 6)) * sin(PI * Math.min(1, f * 1.05f)) + 0.3f; g += 1.3f * f; at(sin(g) * r, y, cos(g) * r); yaw(g + 1.2f); pitch(s * (0.35f + 0.3f * rnd(i, 8)) + i); roll(s * 0.22f + i); size(0.85f + 0.55f * rnd(i, 9)); tint = TONES[i % 3]; gone = clamp((f - 0.75f) * 4); show(m, VeilBModels.PETAL);
            }
            gone = 0; tint = WHITE;
            for (int i = 0, n = m.some(14, 8); i < n; i++) { float g = TAU * (i + 0.4f) / n, r = 1.6f + 8.4f * go; mist(m, i, sin(g) * r, 0.6f + 0.8f * q, cos(g) * r, 1.1f + 1.2f * q, 0xFFF27CA0, 0.7f * (1 - q)); }
            if (after < 8) { float k = 1 - clamp(after / 8); m.halo(0, 1.8f, 0, 3, 7, alpha(0xFFFF6A98, 0.75f * k)); }
        }
    }
    /** A rolling wall round the caster: a thick ring of overlapping petals, {@code turned} by how far it has rolled. */
    private static void roll(MagicMesh m, float r, float h, float thick, float turned, float spin, float on, int col) {
        if (on <= 0.03f || h <= 0.05f) return; int n = 24, c = 7;
        for (int i = 0; i < n; i++) {
            for (int e = 0; e < 2; e++) {
                float g = TAU * (i + e) / n + spin, big = 1 + 0.20f * sin(g * 5 + 1) + 0.12f * sin(g * 8 + spin * 9);
                for (int k = 0; k < c; k++) {
                    float a = -0.5f + 3.9f * k / (c - 1), x = r - cos(a) * thick * 0.62f * big, y = Math.max(0.03f, h * 0.42f + sin(a) * h * 0.62f * big), lit = 0.62f + 0.38f * clamp(0.35f + 0.65f * sin(a)); x += 0.25f * thick * sin(a);
                    float U = 64.5f + 63f * ((i % 2 + e) / 2f), V = frac(turned) * 32 + 0.5f + 31f * k / (c - 1);
                    m.node(sin(g) * x, y, cos(g) * x, U / 256f, V / 256f, left(on) << 24 | tone(col >> 16 & 255, 255 * lit) << 16 | tone(col >> 8 & 255, 255 * lit) << 8 | tone(col & 255, 255 * lit));
                }
            }
            m.net(KIT, false, c);
        }
    }

    // ================================================================== Moonlit Mending: a moon hung like a lamp, under it the two hands of the moon seamstress; the needle goes in and out of the dark tears beside everyone, the thread pulls them shut, a moon button stays on each
    private static final float[] FRIENDS = {3.4f, 0.8f, -2.9f, 2.4f, 2.6f, -3.0f, -3.6f, -1.4f};
    /** How far behind her the great tear stands; how high the tear beside an ally is. */
    private static final float LAMP = -3.5f, SMALL = 1.5f;
    private static int friends(MagicMesh m) { return m.places < 0 ? 4 : Math.min(4, m.places); }
    private static void friend(MagicMesh m, int i) { boolean own = m.places >= 0; P[0] = own ? m.place[i * 3] : FRIENDS[i * 2]; P[1] = own ? m.place[i * 3 + 1] : 0; P[2] = own ? m.place[i * 3 + 2] : FRIENDS[i * 2 + 1]; }
    /** One hand of the seamstress in the present frame (wrist at the origin, fingers up, palm to the front, thumb to the left): {@code curl} bends the fingers, {@code pinch} brings thumb and forefinger together. */
    private static void hand(MagicMesh m, float curl, float pinch, float wave) {
        float g = gone; bright = 1.15f; tint = 0xFFFFF0E4; show(m, VeilBModels.PALM);
        for (int i = 0; i < 4; i++) {
            float c = i == 0 ? mix(curl, 0.95f, pinch) : curl * (1 + 0.10f * i) + wave * sin(i * 1.1f + wave * 30); push(); shift(0.42f - 0.28f * i, 1.30f - 0.05f * Math.abs(i - 1.3f), 0); roll(-0.05f + 0.05f * (1.5f - i)); size(1.02f - (i == 3 ? 0.18f : i == 1 ? -0.06f : 0));
            pitch(-0.75f * c); show(m, VeilBModels.FINGER); shift(0, 0.62f, 0); pitch(-0.85f * c); size(0.9f, 0.85f, 0.9f); show(m, VeilBModels.FINGER); shift(0, 0.62f, 0); pitch(-0.6f * c); show(m, VeilBModels.FINGERTIP); pop();
        }
        push(); shift(0.50f, 0.52f, 0.08f); roll(-0.95f + 0.35f * pinch); yaw(0.5f); pitch(-0.35f - 0.75f * pinch); size(1.12f, 1, 1.12f); show(m, VeilBModels.FINGER); shift(0, 0.62f, 0); pitch(-0.25f - 0.25f * pinch); size(0.95f); show(m, VeilBModels.FINGERTIP); pop();
        push(); shift(0, -0.42f, 0); bright = 1; tint = WHITE; show(m, VeilBModels.SLEEVE);
        for (int i = 0; i < 5; i++) { float q = i / 4f, a = 0.86f + 0.22f * q; so[i] = (1 - g) * (i == 0 ? 0 : 1.45f * (1 - q)); for (int k = 0; k < 9; k++) { float e = TAU * k / 8, b = sin(e); spot(cos(e) * a, -0.30f - 4.1f * q, b * a * (b < 0 ? 1.30f : 0.82f) + 0.05f * sin(e * 3 + q * 4)); knot(i, k, P[0], P[1], P[2]); } }      // the silk of the sleeve thins out softly to nothing
        gauze(m, 5, 9, 0xFFB02C5C, 0.95f); pop(); gone = g;
    }
    /** A tear standing in the air, {@code h} high; {@code sewn} 0..1 of it (from the top) is shut. */
    private static void tear(MagicMesh m, float x, float y, float z, float face, float h, float open, float sewn, float t, float out) {
        if (open <= 0.02f || out >= 1) return; int n = h > 3 ? 10 : 7; float s = sin(face), c = cos(face), wide = 0.27f * h * open;
        for (int side = -1; side < 2; side += 2) {
            for (int i = 0; i < n; i++) {
                float q = i / (n - 1f), rag = 0.035f * h * (rnd(i, 51 + side) - 0.5f), yy = y + h * (1 - q) , shut = smooth((sewn * 1.25f - q) * 5), W = wide * (float) Math.pow(Math.max(0, sin(PI * q)), 0.7) * (1 - shut), bend = 0.09f * h * sin(q * 5 + 0.6f), a = bend + side * W, b = bend + side * (W + (0.10f + 0.11f * sin(PI * q)) * (1 - 0.5f * shut) * h * (0.75f + 0.12f * rnd(i, 53 + side)) * open) + rag * side, lift = 0.10f * h * open * (1 - 0.7f * shut);
                so[i] = 1 - out; if (side < 0) { for (int k = 0; k < 3; k++) { float e = bend + (k - 1) * W * 1.02f; knot(i, k, x + c * e, yy, z - s * e); } } sidesA[i] = a; sidesB[i] = b; sidesL[i] = lift;
            }
            if (side < 0) cloth(m, n, 3, NIGHTS, NIGHTS, 1.6f, t * 0.01f, WHITE);
            for (int i = 0; i < n; i++) { float q = i / (n - 1f), yy = y + h * (1 - q), a = sidesA[i], b = sidesB[i], l = sidesL[i]; knot(i, 0, x + c * a, yy, z - s * a); knot(i, 1, x + c * mix(a, b, 0.5f) + s * l, yy, z - s * mix(a, b, 0.5f) + c * l); knot(i, 2, x + c * b + s * l * 0.4f, yy - 0.03f * h, z - s * b + c * l * 0.4f); }
            cloth(m, n, 3, side < 0 ? SILVERS : ROSES, side < 0 ? ROSES : SILVERS, 1.8f, 0, WHITE);
        }
        // the seam: one smooth glowing line of gold where it is shut
        float shutTo = clamp(sewn * 1.25f - 0.08f); int S = h > 3 ? 11 : 7;
        if (shutTo > 0.03f) { for (int i = 0; i < S; i++) { float q = shutTo * i / (S - 1f), b = 0.09f * h * sin(q * 5 + 0.6f), d = 0.13f * h, px = x + c * b + s * d, py = y + h * (1 - q), pz = z - s * b + c * d; pt(px, py, pz, 0.026f * h, 1 - out); } thread(m); }
        int stitches = h > 3 ? 5 : 3;                                                        // a few even stitches across it, one after the other
        for (int i = 0; i < stitches; i++) {
            float q = (i + 0.8f) / (stitches + 0.6f), on = clamp((sewn * 1.25f - q + 0.12f) * 9); if (on <= 0) continue; float yy = y + h * (1 - q), b = 0.09f * h * sin(q * 5 + 0.6f), e = 0.15f * h, d = 0.10f * h;
            for (int j = 0; j < 4; j++) { float k = (j / 3f - 0.5f) * 2 * on; pt(x + c * (b + k * e) + s * d * (1.1f - k * k * 0.6f), yy - k * 0.045f * h, z - s * (b + k * e) + c * d * (1.1f - k * k * 0.6f), 0.030f * h, 1 - out); } glowing = true; cord(m, STEEL, 0xFFFFE690); glowing = false;
        }
    }
    private static final float[] sidesA = new float[16], sidesB = new float[16], sidesL = new float[16];
    private static void mending(MagicMesh m, float t) {
        if (t <= 0 || t >= 92) return;
        float hit = 30, down = back((t - 7) / 13), end = smooth((t - 68) / 11), lift = 5.5f * end * end, sew = clamp((t - 24) / 26);
        // the silver box on her palm
        if (t < 26) { float on = back((t - 0.5f) / 4), off = clamp((t - 19) / 6); at(0.42f, 1.42f, 0.82f); yaw(0.5f); size(0.95f * on); gone = off; show(m, VeilBModels.SEWBOX); push(); shift(0, 0.2f, -0.21f); pitch(2.0f * back((t - 4) / 5)); show(m, VeilBModels.BOXLID); pop(); if (t > 5) m.light(0.42f, 1.7f, 0.82f, 0.8f, 0xFFFFC2D2, 0.8f * smooth((t - 5) / 3) * (1 - off)); }
        // the lamp
        float swing = 0.10f * sin(t * 0.13f) * down, ly = 9.3f + 5 * (1 - down) + lift;
        if (t > 7 && t < 82) {
            m.sprite(SOFT, false, 0, ly - 0.2f, LAMP - 0.3f, 4.6f, 0, alpha(0xFF7A3070, 0.50f * smooth((t - 9) / 8) * (1 - end)));
            at(0, ly + 2.8f, LAMP - 0.3f); roll(swing); shift(0, -2.8f, 0); size(1.15f); gone = smooth((t - 72) / 9); show(m, VeilBModels.LAMPHOLDER); push(); yaw(0.4f + t * 0.01f); bright = 1.12f; tint = 0xFFFFDFA0; show(m, VeilBModels.MOON); pop(); bright = 1; tint = WHITE; gone = 0;
            m.halo(0, ly, LAMP - 0.3f, 2, 3.4f, alpha(0xFFFFC890, 0.55f * smooth((t - 12) / 6) * (1 - end)));
        }
        // the tears: a great one behind her, one beside every ally
        float bx = 0, by = 0.5f, bz = LAMP, turn = 0.95f, H = 5.2f, out = smooth((t - 70) / 10); int n = friends(m);
        pane = true; fine = 99;
        tear(m, bx, by, bz, turn, H, back((t - 9) / 9), sew, t, out);
        pane = false;
        for (int i = 0; i < n; i++) { friend(m, i); float x = P[0], y = P[1], z = P[2], a = turn; tear(m, x + 0.85f * cos(a), y + 0.25f, z - 0.85f * sin(a), a, SMALL, back((t - 11 - i) / 8), clamp((t - 25 - 2.5f * i) / 17), t, out); }
        // the hands: the right one with the needle goes in and out, the left one holds the cloth
        if (t > 8 && t < 82) {
            pane = true;
            float s = sew * 5.5f, k = frac(s), q = clamp((sew * 1.25f - 0.10f) * 0.92f), sx = cos(turn), sz = -sin(turn), fx = sin(turn), fz = cos(turn), yy = by + H * (1 - 0.95f * clamp(sew * 1.05f)), in = sew >= 1 || t < 24 ? 0 : sin(k * TAU), across = sew >= 1 ? 1.2f : -1.0f * cos(k * TAU), away = 0.95f + 0.85f * (sew >= 1 ? 1 : 0.5f - 0.5f * cos(k * TAU * 2)) + 1.5f * smooth((t - 50) / 6);
            float px = bx + sx * (across * 0.6f + 0.15f) + fx * (away - 0.55f), py = yy + 0.2f + 0.5f * Math.max(0, in) + 5.5f * (1 - down) + lift + 2.4f * smooth((t - 50) / 8), pz = bz + sz * (across * 0.6f + 0.15f) + fz * (away - 0.55f);      // the point of the needle
            float nx = sx * 0.90f + fx * 0.35f, ny = 0.30f + 0.20f * in, nz = sz * 0.90f + fz * 0.35f;
            at(px, py, pz); along(nx, ny, nz, 0, 1, 0); size(0.95f); gone = smooth((t - 70) / 9); show(m, VeilBModels.NEEDLE); spot(0, 3.3f, 0); float ex = P[0], ey = P[1], ez = P[2]; spot(0, 2.75f, 0); float gx = P[0], gy = P[1], gz = P[2];
            // right hand: thumb and forefinger on the needle, wrist up and outward, the sleeve hangs from the lamp's side
            at(gx, gy, gz); float ux = -sx * 0.86f - fx * 0.15f, uy = -0.45f, uz = -sz * 0.86f - fz * 0.15f; along(ux, uy, uz, -fx * 0.8f - sx * 0.3f, -0.5f, -fz * 0.8f - sz * 0.3f); size(1.12f); shift(-0.62f, -1.75f, -0.62f); gone = smooth((t - 68) / 10); hand(m, 0.75f, 1, 0);
            // left hand: flat behind the edge of the tear, it smooths the cloth
            float ly2 = by + H * (0.62f - 0.30f * sew) + 6 * (1 - back((t - 9) / 12)) + lift + 0.10f * sin(t * 0.4f), lx = bx - sx * 4.1f + fx * 0.3f, lz = bz - sz * 4.1f + fz * 0.3f;
            at(lx, ly2 + 1.6f, lz); along(sx * 0.88f, -0.42f, sz * 0.88f, fx, 0.1f, fz); size(-1.12f, 1.12f, 1.12f); gone = smooth((t - 68) / 10); hand(m, 0.22f, 0, 0.05f); gone = 0; pane = false;
            // the thread: from the eye of the needle in a loose loop to the last stitch, and on to every ally's tear
            float on = smooth((t - 14) / 5) * (1 - smooth((t - 54) / 4)); if (on > 0) { float ay = by + H * (1 - Math.min(0.92f, q)), sl = 0.09f * H * sin(q * 5 + 0.6f); for (int i = 0; i < 9; i++) { float e = i / 8f, sag = sin(PI * e); pt(mix(ex, bx + sx * sl + fx * 0.35f, e) + 0.9f * sag * sx, mix(ey, ay, e) - 0.9f * sag + 0.25f * sin(e * 7 + t * 0.2f) * sag, mix(ez, bz + sz * sl + fz * 0.35f, e) + 0.9f * sag * sz, 0.10f, on); } thread(m); }
        }
        for (int i = 0; i < n; i++) {
            friend(m, i); float x = P[0] + 0.85f * cos(turn), y = P[1], z = P[2] - 0.85f * sin(turn), on = smooth((t - 22 - 2 * i) / 4) * (1 - smooth((t - 50 - 2 * i) / 4)); if (on <= 0) continue; float q = clamp((t - 25 - 2.5f * i) / 17);
            for (int j = 0; j < 7; j++) { float e = j / 6f, sag = sin(PI * e); pt(mix(bx + fx(turn), x + 0.2f * sin(turn), e), mix(by + H * 0.9f, y + 0.25f + SMALL * (1 - q), e) + 1.1f * sag, mix(bz + fz(turn), z + 0.2f * cos(turn), e), 0.085f, on); } thread(m);
        }
        // moon buttons that stay, and the warm light when a tear is shut
        for (int i = -1; i < n; i++) {
            float x = bx, y = by + 0.2f, z = bz, h = H, when = 50; if (i >= 0) { friend(m, i); x = P[0] + 0.85f * cos(turn); y = P[1] + 0.25f; z = P[2] - 0.85f * sin(turn); h = SMALL; when = 43 + 2.5f * i; } float a = t - when; if (a <= 0) continue; float e = smooth((t - 78 - i) / 9);
            m.halo(x, y + h * 0.5f, z, 0.6f, 0.5f * h * (0.8f + 0.4f * clamp(a / 8)), alpha(0xFFFF9CB4, 0.7f * span(a, 0, 3, 5, 16)));
            at(x + 0.16f * h * sin(turn), y + h * 0.47f, z + 0.16f * h * cos(turn)); yaw(turn); roll(0.3f * sin(t * 0.1f)); size(0.62f * h * back(a / 6)); gone = e; show(m, VeilBModels.BUTTON); gone = 0;
        }
        if (t > hit - 1 && t < hit + 12) { float k = 1 - clamp((t - hit) / 12); m.halo(bx, by + 2.3f, bz, 1.5f, 5, alpha(0xFFFF8CB0, 0.7f * k * smooth(t - hit + 1))); }
    }
    private static float fx(float turn) { return 0.35f * sin(turn); }
    private static float fz(float turn) { return 0.35f * cos(turn); }

    // ================================================================== Empress Stun: one pearl falls; where it lands the colour drains out of the ground, behind her stands the hall of the sleeping empress; she lifts her veil, opens her eyes, and shells of mother-of-pearl shut round everything
    private static final float[] SHUT = { 0, 5, 3.9f, 2.6f, -4.1f, 2.9f, 6.6f, -0.6f, -6.8f, -0.9f, 2.6f, 8.2f, -2.9f, 8.6f };
    private static final int[] GLANCE = {4, 2, 6, 0, 5, 1, 3};                               // the shells from her right to her left
    private static final float[] gaze = new float[6];                                        // her two eyes
    /** A soft ray that widens from {@code half0} to {@code half1} and thins out at its end. */
    private static void ray(MagicMesh m, float ax, float ay, float az, float bx, float by, float bz, float half0, float half1, int col, float on) {
        float dx = bx - ax, dy = by - ay, dz = bz - az, vx = m.eye(0) - (ax + bx) / 2, vy = m.eye(1) - (ay + by) / 2, vz = m.eye(2) - (az + bz) / 2, x = dy * vz - dz * vy, y = dz * vx - dx * vz, z = dx * vy - dy * vx, l = 1 / Math.max(1e-5f, len(x, y, z));
        for (int i = 0; i < 2; i++) { for (int e = 0; e < 2; e++) { float q = (i + e) / 2f, h = mix(half0, half1, q) * l; int c = alpha(col, on * (i + e == 0 ? 1 : i + e == 1 ? 0.8f : 0.25f)); m.node(ax + dx * q - x * h, ay + dy * q - y * h, az + dz * q - z * h, 0.5f / 256f, (221 + 34 * q) / 256f, c); m.node(ax + dx * q + x * h, ay + dy * q + y * h, az + dz * q + z * h, 35.5f / 256f, (221 + 34 * q) / 256f, c); } m.net(SIGN, false, 2); }
    }
    private static void hall(MagicMesh m, float t) {
        if (t <= 0 || t >= 86) return;
        float hit = 28, after = t - hit, land = 13, grey = ease((t - land) / 13) * (1 - smooth((t - 60) / 13)), end = clamp((t - 64) / 13), rise = back((t - land - 1) / 9), lift = smooth((t - 20.5f) / 7) * (1 - smooth((t - 55) / 6)), awake = smooth((t - 26.2f) / 1.6f) * (1 - smooth((t - 56) / 3));
        // the pearl
        if (t < 24) { float y = t < land ? mix(2.6f, 0.2f, (float) Math.pow(clamp((t - 1.5f) / (land - 1.5f)), 1.5)) : 0.2f + 0.9f * (t < land + 5 ? sin(PI * (t - land) / 5f) : 0) * 0.6f, z = 1.35f; m.halo(0.2f, y, z, 0.3f, 0.7f, alpha(0xFFFF9CBC, 0.7f)); at(0.2f, y, z); gone = smooth((t - 18) / 5); size(0.21f * back(t / 3)); show(m, VeilBModels.PEARL); gone = 0;
            if (t < land) { for (int i = 0; i < 6; i++) pt(0.2f, Math.min(2.7f, y + 0.18f + i * 0.17f), z, 0.07f * (1 - i / 5f) + 0.005f, clamp(t / 4) * (1 - i / 6f)); cord(m, STEEL, 0xFFFFC4D6); } }
        // the ground loses its colour: silver grey, a rim of pearl runs ahead
        if (grey > 0) {
            float R = 12 * grey; m.sign(SOFT, false, 0, 0.03f, 0, 0, 1, 0, 1.45f * R, 0, alpha(0xFF8E88A4, 0.85f)); m.sign(SOFT, false, 0, 0.04f, 0, 0, 1, 0, 0.95f * R, 0, alpha(0xFFB9B4CC, 0.75f));
float run = clamp((t - land) / 13); if (run < 1) {                          // the colour runs out under one low swell of silver silk
                int n = 27, c = 5; float a = 0.6f + 11.2f * ease(run), h = 1.05f * sin(PI * clamp(run * 1.04f));
                for (int k = 0; k < n; k++) { float g = TAU * k / (n - 1), w = h * (0.85f + 0.20f * sin(g * 5 + 1) + 0.12f * sin(g * 9)); so[k] = clamp((1 - run) * 5); for (int q = 0; q < c; q++) { float R0 = a + (q - 2) * 0.52f + (q == 3 ? 0.15f : 0); knot(k, q, sin(g) * R0, 0.03f + w * (q == 0 ? 0 : q == 1 ? 0.42f : q == 2 ? 0.92f : q == 3 ? 1f : 0.02f), cos(g) * R0); } }
                cloth(m, n, c, TIDE, TIDE, 5f, t * 0.03f, 0xFFF4EAF2);
            }
        }
        // the hall behind her
        if (t > land && t < 78) {
            m.sprite(SOFT, false, 0, 5.2f, -8.2f, 8.5f, 0, alpha(0xFF6A3A78, 0.55f * smooth((t - land) / 8) * (1 - end)));
            pane = true; fine = 99; gone = smooth(end * 1.2f); at(0, -7.5f * (1 - rise), -2.1f); shift(0, 0, 0); size(1.05f); show(m, VeilBModels.STAIR);
            at(0, 1.4f - 11.5f * (1 - back((t - land - 2.5f) / 9)), -8.4f); size(1.08f); show(m, VeilBModels.GATE);
            for (int s = -1; s < 2; s += 2) { at(5.7f * s, -5 * (1 - back((t - land - 3 - s) / 8)), -2.6f); yaw(-0.35f * s); if (s < 0) size(-1, 1, 1); size(1.1f); show(m, VeilBModels.CRANE); }
            // the empress, head and shoulders above the stair; her head turns slowly over the ring
            float up = back((t - land - 3.5f) / 9), look = awake * 0.26f * sin((t - 31) * 0.10f), breath = 0.03f * sin(t * 0.15f), nod = 0.15f * (1 - awake); at(0, 4.95f - 11 * (1 - up) + breath, -5.9f); size(1.25f); push(); low = -4.3f; soft = 1.2f; fine = 1; show(m, VeilBModels.EMPRESSROBE); fine = 99; low = -99; pop();
            yaw(look); shift(0, -0.4f, 0); pitch(-nod); shift(0, 0.4f, 0); bright = 1.08f; show(m, VeilBModels.EMPRESS); show(m, awake > 0.5f ? VeilBModels.EYEOPEN : VeilBModels.EYESHUT); bright = 1; fine = 1.4f; show(m, VeilBModels.EMPRESSHAIR); fine = 99; show(m, VeilBModels.EMPRESSCROWN);
            for (int s = 0; s < 2; s++) { spot(0.92f * s - 0.46f, 1.08f, 0.86f); System.arraycopy(P, 0, gaze, 3 * s, 3); }
            if (awake > 0) for (int s = -1; s < 2; s += 2) { spot(0.46f * s, 1.12f, 0.80f); m.halo(P[0], P[1], P[2], -0.35f, 0.55f * awake * (1 + 0.8f * span(after, -1.5f, 0, 2, 8)), alpha(0xFFFF8CBC, 0.55f * awake)); }
            // the veil hangs from the crown in two halves; they part before her face and are drawn up to the sides like curtains
            int n = 7, c = 6;
            for (int s = -1; s < 2; s += 2) {
                for (int i = 0; i < n; i++) { float q = i / (n - 1f); so[i] = 1 - gone; for (int k = 0; k < c; k++) {
                    float e = k / (c - 1f), a = 1.42f * e - 0.04f, wave = (0.03f + 0.12f * q) * sin(k * 2.1f + 0.5f) + 0.05f * sin(k + t * 0.16f + q * 3) * q, r = 1.17f + 0.42f * q * q + wave, X = sin(a) * r, Y = 2.72f - (2.95f + 0.5f * e) * q, Z = cos(a) * r;
                    float g = 0.75f + 0.75f * e, sag = sin(PI * q), hx = sin(g) * 1.20f + (1.55f + 0.35f * e) * q + 0.25f * sag, hy = 2.74f - (0.25f + 1.35f * e) * q - (0.75f + 0.55f * e) * sag + 0.10f * sin(t * 0.13f + 2 * q + s) * q, hz = cos(g) * 1.20f - 0.15f * q + 0.30f * sag;
                    float lag = smooth(lift * 1.5f - 0.5f * (1 - e)); spot(s * mix(X, hx, lag), mix(Y, hy, lag), mix(Z, hz, lag)); knot(i, k, P[0], P[1], P[2]);
                } }
                gauze(m, n, c, 0xFFE88FB2, 0.80f);
                for (int k = 0; k < c; k++) { int q = (n - 1) * WIDE + k; pt(sx[q], sy[q], sz[q], 0.07f, 1 - gone); } cord(m, GILT, 0xFFFFE6A8);
            }
            gone = 0; pane = false;
        }
        // the shells
        if (after > -2) for (int i = 0; i < SHUT.length / 2; i++) {
            float x = SHUT[i * 2], z = SHUT[i * 2 + 1], late = 0.35f * len(x, 0, z) - 1.7f, in = back((after + 0.8f - late * 0.55f) / 3.5f), crack = clamp((t - 57 - 0.35f * i) / 12); if (after + 0.8f - late * 0.55f <= 0 || crack >= 1) continue;
            float shiver = 0.03f * sin(t * 2.2f + i) * (1 - clamp((after - 3) / 6));
            for (int k = 0; k < 4; k++) { float g = TAU * k / 4 + i * 0.7f + shiver; if (crack <= 0 && in > 0.97f && sin(g) * (m.eye(0) - x) + cos(g) * (m.eye(2) - z) < -0.3f * len(m.eye(0) - x, 0, m.eye(2) - z)) continue; at(x, 0, z); yaw(g); float fall = crack * crack; shift(0, -0.1f, 0.05f + 0.6f * fall); pitch(-0.85f * (1 - in) - 1.45f * fall); size(0.88f + 0.10f * rnd(i, 72)); size(1, Math.max(0.05f, in), 1); gone = clamp((crack - 0.45f) / 0.55f); show(m, VeilBModels.SHELLPLATE); } gone = 0;
            if (after < 10) m.halo(x, 1.3f, z, 0.8f, 1.9f, alpha(0xFFFF9CC4, 0.6f * (1 - clamp((after - late * 0.5f) / 9))));
        }
        // the glance: a soft fan of light from her eyes, a ray to every shell
        float glance = smooth((after + 1.8f) / 1.8f) * (1 - smooth((after - 9) / 9));
        if (glance > 0.02f) {
            float reach = ease((after + 1.8f) / 2.2f); int n = GLANCE.length;
            for (int r = 0; r < 3; r++) for (int e = 0; e < 2; e++) for (int k = 0; k < n; k++) { float q = (r + e) / 3f * reach, x = SHUT[GLANCE[k] * 2], z = SHUT[GLANCE[k] * 2 + 1]; float u = k / (n - 1f); m.node(mix(mix(gaze[0], gaze[3], u), x, q), mix(mix(gaze[1], gaze[4], u), 1.1f, q), mix(mix(gaze[2], gaze[5], u), z, q), (0.5f + 35 * k / (n - 1f)) / 256f, 0.05f, alpha(0xFFFF86B4, glance * mix(0.42f, 0.20f, (r + e) / 3f))); if (k == n - 1 && e == 1) m.net(SIGN, false, n); }
            for (int k = 0; k < n; k++) { int g = k < n / 2 ? 0 : 3; ray(m, gaze[g], gaze[g + 1], gaze[g + 2], mix(gaze[g], SHUT[GLANCE[k] * 2], reach), mix(gaze[g + 1], 1.3f, reach), mix(gaze[g + 2], SHUT[GLANCE[k] * 2 + 1], reach), 0.10f, 1.45f, 0xFFFF7CAE, 0.52f * glance); }
        }
        if (after > -0.6f && after < 9) { float q = clamp((after + 0.6f) / 9.6f), k = 1 - q; m.halo(0, 6.2f, -4.8f, 1, 7.5f, alpha(0xFFFF8CC0, 0.38f * k)); for (int i = 0; i < 7; i++) { float g = TAU * i / 7, r = 1.5f + 10.5f * ease(q); mist(m, i, sin(g) * r, 0.5f, cos(g) * r, 1.5f + 1.3f * q, 0xFFD9A8C8, 0.45f * k); } }
    }

    // ================================================================== Veil Cage: a tailor's measure, then four wide ribbons fall from a gold birdcage top and are tied to a silk lampion with the foe as a shadow in it; the bow is pulled and all falls open
    private static float tape(float s, boolean y) { return y ? s < 1 ? mix(1.35f, 1.15f, s) + 1.3f * sin(PI * s) : 1.15f + 0.10f * (s - 1) : 0; }
    private static void cage(MagicMesh m, float t) {
        if (t <= 0 || t >= 56) return;
        float cz = 8, hit = 16, after = t - hit, size = 1.62f, pull = clamp((t - 43.5f) / 9), tie = back((t - 11.5f) / 4.5f), drop = smooth((t - 6.5f) / 6), hang = smooth((after - 1) / 5) * (1 - smooth((t - 42) / 4)), sway = 0.09f * sin(after * 0.24f) * hang, lift = 0.55f * hang + 0.05f * sin(t * 0.2f) * hang, turn = 0.35f + 0.045f * Math.max(0, after);
        // the measure: flies from her hand, lies round the foe, pulls tight
        if (t < 17) {
            float head = 0.2f + 1.95f * smooth((t - 2) / 7), tail = Math.max(0, 1.95f * smooth((t - 7) / 6) - 0.1f), out = smooth((t - 12.5f) / 3.5f); int n = 24;
            for (int i = 0; i < n; i++) { float q = mix(tail, head, i / (n - 1f)), g = PI + TAU * (q - 1), R = 1.25f - 0.35f * clamp((t - 9) / 4), x = q < 1 ? mix(0.5f, 0, q) + 0.5f * sin(q * 5 + t * 0.2f) * sin(PI * q) : sin(g) * R, z = q < 1 ? mix(0.6f, cz - R, q) : cz + cos(g) * R, y = tape(q, true); so[i] = (i == 0 || i == n - 1 ? 0.5f : 1) * (1 - out) * clamp(t - 1.5f); for (int k = 0; k < 3; k++) knot(i, k, x + (q < 1 ? 0.10f * sin(q * 6) * (k - 1) : 0), y + (k - 1) * 0.19f, z); }
            cloth(m, n, 3, LAMPS, SILVERS, 0.9f, 0, WHITE);
        }
        // the cage top: comes down swinging, goes up again
        float top = 3.05f + 6 * (1 - back((t - 4) / 8)) + 1.6f * pull * pull, fade = smooth((t - 48) / 6);
        if (t > 4) {
            at(0, top + lift + 1.3f * size, cz); roll(sway + 0.20f * sin(t * 0.6f) * (1 - smooth((t - 6) / 9))); shift(0, -1.3f * size, 0); yaw(turn); size(size); push(); gone = fade; show(m, VeilBModels.CAGETOP); gone = 0;
            // the ribbons hang in the frame of the top, so that they swing and turn with it
            int n = 11, c = 5; float down = (top - 0.12f + lift * (1 - 0.0f)) / size, foot = mix(down, 2.05f, hang > 0 ? hang : 0);
            if (drop > 0.02f) {
                if (tie > 0.3f && pull < 0.6f) { spot(0, -1.1f, 0); float lx = P[0], ly = P[1], lz = P[2], on = tie * (1 - pull * 1.6f); m.sprite(SOFT, false, lx, ly, lz, 1.5f * size, 0, alpha(0xFFFF9A6A, 0.85f * on)); m.halo(lx, ly, lz, 0, 1.9f * size, alpha(0xFFFFB070, 0.40f * on)); card(m, FIGURE, lx, ly - 0.05f, lz, 0.62f, 1.10f + 0.03f * sin(t * 0.5f), 0.05f * sin(t * 0.9f) * (1 - clamp(after / 20)), 0xFF2A0C22, on); }
                for (int s = 0; s < 4; s++) {
                    float g0 = TAU * s / 4, open = pull <= 0 ? 0 : smooth(pull * 1.35f - 0.1f * s);
                    for (int i = 0; i < n; i++) {
                        float q = i / (n - 1f), len = q * drop, bulge = (float) Math.pow(Math.max(0, sin(PI * (0.20f + 0.76f * q))), 0.75), shut = tie * (1 - open), wave = 0.10f * sin(q * 7 - t * 0.5f + s) * (1 - shut), R = mix(1.02f + wave + 1.9f * open * q * q, 0.16f + 1.18f * bulge, shut), y = 0.03f - foot * len * (1 - 0.30f * open * q) - (open > 0 ? 0.0f : 0), half = mix(0.62f, 0.47f, shut) * (1 - 0.35f * shut * q * q);
                        so[i] = (1 - fade) * (i / (n - 1f) <= 1 ? 1 : 0);
                        for (int k = 0; k < c; k++) { float e = 2f * k / (c - 1) - 1, g = g0 + e * half, r = R * (1 + 0.05f * (1 - e * e)) + 0.05f * sin(k * 2.6f + i * 0.4f) * (0.4f + q); spot(sin(g) * r, y - 0.07f * Math.abs(e) * q, cos(g) * r); knot(i, k, P[0], Math.max(0.05f, P[1]), P[2]); }
                    }
                    cloth(m, n, c, (s & 1) == 0 ? NIGHTS : ROSES, (s & 1) == 0 ? ROSES : SILVERS, 2.2f, 0, WHITE);
                }
                // ribs of the lampion
                if (tie > 0.75f && open(pull)) for (int r = 1; r < 5; r++) { float q = r / 5f, R = (0.16f + 1.18f * (float) Math.pow(sin(PI * (0.20f + 0.76f * q)), 0.75)) * 1.07f; for (int i = 0; i <= 16; i++) { float g = TAU * i / 16; spot(sin(g) * R, 0.03f - foot * q, cos(g) * R); pt(P[0], P[1], P[2], 0.045f, (1 - pull * 2) * clamp((tie - 0.75f) * 6)); } cord(m, GILT, 0xFFFFE0A0); }
                // the bow under the feet
                if (tie > 0.25f) { push(); shift(0, -foot * mix(1, 1.05f, tie) + 0.02f - 0.9f * pull * pull, 0.0f); yaw(-turn + 1.05f); size(1.05f * back((t - 12.5f) / 4) * (1 + 0.25f * span(after, -1, 0.5f, 1, 5))); gone = clamp(pull * 1.4f); if (after > 0) spot(0, 0, 0); show(m, VeilBModels.SILKBOW); gone = 0; pop(); }
            }
            pop();
        }
        if (after > -0.5f && after < 10) { float q = clamp((after + 0.5f) / 10), k = 1 - q; m.halo(0, 1.8f, cz, 1, 3.6f, alpha(0xFFFF6E9C, 0.8f * k)); for (int i = 0, n = m.some(10, 6); i < n; i++) { float g = TAU * i / n; at(sin(g) * (0.8f + 2.0f * ease(q)), 0.5f + 1.6f * ease(q) * (0.6f + rnd(i, 81)), cz + cos(g) * (0.8f + 2.0f * ease(q))); yaw(g); pitch(0.9f + q); roll(i); size(1.15f); gone = smooth(q * 1.3f - 0.2f); show(m, VeilBModels.PETAL); } gone = 0; for (int i = 0; i < 12; i++) { float g = TAU * i / 12 + 0.2f, u = 0.75f * rnd(i, 82) - 0.15f, a = 1.3f + 1.2f * ease(q), b = 2.2f + 1.9f * ease(q); slash(m, sin(g) * a, 1.9f + u * a, cz + cos(g) * a, sin(g) * b, 1.9f + u * b, cz + cos(g) * b, 0.20f * k, (i & 1) == 0 ? 0xFFF04884 : 0xFFFFD68A, 1); }
            for (int i = 0; i < 6; i++) { float g = TAU * i / 6; mist(m, i, sin(g) * (0.8f + 1.8f * q), 0.4f, cz + cos(g) * (0.8f + 1.8f * q), 1.0f + q, 0xFFE58AA8, 0.6f * k); } }
        // she pulls the bow: a cord from her hand
        if (t > 40 && t < 49) { float on = smooth((t - 40) / 2) * (1 - smooth((t - 45) / 3)); for (int i = 0; i < 12; i++) { float q = i / 11f; pt(mix(0.70f, 0, q), mix(1.05f, 0.5f, q) + 0.4f * sin(PI * q) * smooth((44 - t) / 4), mix(0.3f, cz - 0.3f, q), 0.05f, on); } cord(m, GILT, 0xFFFFB0C4); }
    }
    private static boolean open(float pull) { return pull < 0.5f; }

    // ================================================================== Rain of Blossoms: one stroke on the gong, an old black plum bough comes out of a cloud high above, three times it is shaken: blossoms as big as plates sail down, cut and lie as a thick cover that one gust takes away
    private static final float[] WAVE = {20, 32, 44};
    /** The cloud: soft puffs (place, size, layer): plum shadow below, rose, cream light on top. */
    private static final float[] PUFF = {-2.0f, -0.55f, 0, 1.1f, 0, -0.6f, -0.65f, 0, 1.35f, 0, 0.9f, -0.70f, 0, 1.45f, 0, 2.4f, -0.60f, 0, 1.3f, 0, 3.6f, -0.45f, 0, 0.95f, 0,
        -2.5f, 0, 0.1f, 0.95f, 1, -1.3f, 0.15f, 0.1f, 1.35f, 1, 0.1f, 0.30f, 0.1f, 1.55f, 1, 1.5f, 0.30f, 0.1f, 1.5f, 1, 2.9f, 0.10f, 0.1f, 1.2f, 1, 4.0f, -0.05f, 0.1f, 0.8f, 1,
        -1.1f, 0.75f, 0.2f, 0.85f, 2, 0.1f, 1.15f, 0.2f, 1.15f, 2, 1.4f, 1.10f, 0.2f, 1.05f, 2, 2.5f, 0.70f, 0.2f, 0.85f, 2, -1.7f, -0.05f, 1.2f, 0.85f, 1, -0.6f, 0, 1.3f, 1.0f, 1, 0.5f, 0.1f, 1.2f, 1.0f, 1, -1.7f, -0.05f, -1.2f, 0.85f, 1, -0.6f, 0, -1.3f, 1.0f, 1, 0.5f, 0.1f, -1.2f, 1.0f, 1};
    private static void bough(MagicMesh m, float t) {
        if (t <= 0 || t >= 62) return;
        float cz = 8;
        // the gong and the mallet in her hand
        if (t < 21) {
            float up = back(t / 4), off = smooth((t - 9.5f) / 3.5f), swing = 0.55f * (float) Math.exp(-Math.max(0, t - 7) * 0.16f) * (t > 7 ? sin((t - 7) * 0.9f) : 0);
            at(1.75f, -2.6f * (1 - up), 0.75f); yaw(-0.95f); size(1.12f); gone = off; show(m, VeilBModels.GONGSTAND); shift(0, 2.12f, 0); pitch(swing); shift(0, -1.12f, 0); show(m, VeilBModels.GONGDISC);
            float hx = t < 5 ? mix(0.05f, 0.20f, clamp(t - 4)) : t < 7 ? mix(0.20f, 0.70f, (t - 5) / 2) : mix(0.70f, 0.52f, clamp((t - 7) / 3)), hy = t < 7 ? 1.34f : 1.29f + 0.04f * clamp(t - 8), hz = t < 7 ? 0.53f - 0.14f * clamp((t - 5) / 2) : 0.39f + 0.13f * clamp((t - 7) / 3);
            if (t > 2) { float k = smooth((t - 4.5f) / 2.5f) - 0.5f * smooth((t - 7.5f) / 3); at(hx, hy, hz); along(mix(-0.1f, 0.85f, k), mix(0.95f, 0.42f, k), 0.15f, 0, 0, 1); shift(0, -0.12f, 0); size(0.9f * back((t - 2) / 2)); gone = smooth((t - 10) / 3); show(m, VeilBModels.MALLET); }
            gone = 0;
            if (t > 7) for (int r = 0; r < 2; r++) { float q = clamp((t - 7 - 2.5f * r) / 7); if (q > 0 && q < 1) m.sign(SOFT, true, 1.75f - 0.35f * q, 1.25f, 0.75f + 0.25f * q, -0.81f, 0, 0.58f, 0.9f + 1.6f * q, 0, alpha(0xFFFF9A7A, 0.7f * (1 - q))); }
        }
        // cloud and bough
        float in = back((t - 7.5f) / 7), out = smooth((t - 49) / 9), shake = 0; for (float a : WAVE) { float e = t - a + 6; if (e > 0) shake += sin(e * 2.3f) * (float) Math.exp(-e * 0.42f); }
        if (t > 7.5f && t < 60) {
            float back = 7 * (1 - in) + 5 * out * out;
            at(1.9f + 0.45f * back, 6.7f + 0.06f * sin(t * 0.17f), 13.6f + 0.9f * back); yaw(-1.107f); roll(0.05f + 0.10f * shake); pitch(0.05f * shake); size(1.38f); gone = clamp(out * 1.1f); show(m, VeilBModels.BOUGH);
            float thick = smooth((t - 7.5f) / 5) * (1 - smooth(out * 1.15f)); at(2.2f + 0.45f * back, 6.9f, 14.2f + 0.9f * back); yaw(-1.107f); size(1.15f);
            for (int i = 0; i < PUFF.length / 5; i++) { int k = i * 5, L = (int) PUFF[k + 4]; float r = PUFF[k + 3] * (1 + 0.04f * sin(t * 0.15f + i)) * 1.45f; spot(PUFF[k] + 0.10f * sin(t * 0.06f + 2 * i), PUFF[k + 1], PUFF[k + 2]); m.sprite(CLOUD, false, P[0], P[1], P[2], r, 0.9f * i, alpha(L == 0 ? 0xFFB57AA2 : L == 1 ? 0xFFF2B4C8 : 0xFFFFE4E4, (L == 2 ? 0.75f : 0.95f) * thick)); }
        }
        // the blossoms, wave after wave
        float gust = clamp((t - 50) / 10); int n = m.some(13, 7);
        for (int a = 0; a < 3; a++) for (int i = 0; i < n; i++) {
            int id = a * 16 + i; float land = WAVE[a] + 3.6f * (rnd(id, 92) - 0.30f), go = land - 9.5f, q = (t - go) / 9.5f; if (q <= 0) continue;
            float g = TAU * (i * 0.618f + 0.21f * a), r = 6.4f * (float) Math.sqrt((i + 0.6f) / n) * (0.80f + 0.2f * a), tx = sin(g) * r * 0.92f, tz = cz + cos(g) * r * 0.95f, big = 1.25f + 0.55f * rnd(id, 93), fx = mix(mix(1.6f, -2.2f, rnd(id, 94)), tx, 0.45f), fz = mix(mix(12.5f, 4.5f, rnd(id, 94)), tz, 0.45f), y, x, z, spin, tilt;
            if (q < 1) { float e = q * (0.55f + 0.45f * q); x = mix(fx, tx, ease(q)) + 0.5f * sin(q * 6 + i) * (1 - q); z = mix(fz, tz, ease(q)) + 0.5f * cos(q * 6 + i) * (1 - q); y = mix(6.1f, 0.22f, e); spin = t * 0.75f + i; tilt = (0.75f * (1 - q) + 0.30f) * ((i & 1) == 0 ? 1 : -1); }
            else { float h = clamp((t - land) / 5); x = tx; z = tz; y = 0.20f + 0.45f * sin(PI * h) * (1 - h); spin = land * 0.75f + i + 1.2f * ease(h); tilt = 0.30f * ((i & 1) == 0 ? 1 : -1) * (1 - 0.6f * h); }
            float blown = clamp(gust * 2.0f - 0.9f * rnd(id, 95)); if (blown >= 1) continue; if (blown > 0) { x -= 6 * blown * blown + blown; y += 2.6f * blown * sin(PI * 0.6f * blown) + 0.3f * blown; z += 2.5f * blown * blown; tilt += 2.5f * blown; spin += 3 * blown; }
            at(x, y, z); roll(tilt); pitch(tilt * 0.6f); yaw(spin); size(big * back(q * 4)); gone = clamp(blown * 1.6f - 0.6f); show(m, VeilBModels.BLOSSOM); gone = 0;
            if (q < 1 && q > 0.12f && i % 2 == 0) ray(m, x, y + 0.1f, z, x + 0.25f * (fx - tx), y + 1.9f, z + 0.25f * (fz - tz), 0.38f, 0.10f, 0xFFF0709C, 0.65f * (1 - q * 0.5f));
            float e = t - land; if (e > -0.4f && e < 3.5f && (i % 3 == 0 || i % 3 == 1 && m.places < 2)) { float k = 1 - clamp((e + 0.4f) / 3.9f); for (int s = 0; s < 1; s++) { float dx = cos(g + 1) * (1.3f + 1.1f * (1 - k)), dz = sin(g + 1) * (1.3f + 1.1f * (1 - k)); slash(m, x - dx, y + 0.25f, z - dz, x + dx, y + 0.55f, z + dz, 0.17f * k, 0xFFFFD27A, 0.8f); } }
        }
        for (int a = 0; a < 3; a++) { float e = t - WAVE[a]; if (e > -0.5f && e < 9) { float q = (e + 0.5f) / 9.5f; m.halo(0, 1.2f, cz, 1, 6.5f, alpha(0xFFFF6A98, 0.55f * (1 - q))); for (int i = 0; i < 7; i++) { float g = TAU * (i + 0.3f * a) / 7, r = 2.2f + 3.6f * ease(q); mist(m, i, sin(g) * r, 0.5f + 0.5f * q, cz + cos(g) * r, 1.3f + 1.1f * q, 0xFFE9709A, 0.40f * (1 - q)); } } }
        // the cover: a low mound of petals that grows with every wave
        float cover = 0.45f * smooth((t - 20) / 4) + 0.30f * smooth((t - 32) / 4) + 0.25f * smooth((t - 44) / 4), gone_ = smooth((t - 51) / 6);
        if (cover > 0.02f && gone_ < 1) {
            int k = 18, c = 4; float R = 6.9f * (float) Math.sqrt(cover);
            for (int i = 0; i < k; i++) {
                for (int e = 0; e < 2; e++) for (int j = 0; j < c; j++) { float g = TAU * (i + e) / k, q = j / (c - 1f), r = R * q * (1 + (0.10f * sin(g * 5 + 1) + 0.06f * sin(g * 9)) * q), y = 0.03f + 0.34f * cover * (1 - q * q) * (1 + 0.35f * sin(g * 3 + q * 7)), sx0 = sin(g) * r - 3 * gone_ * gone_, sz0 = cz + cos(g) * r, l = 0.80f + 0.20f * q + 0.08f * sin(g * 4 + q * 9); m.node(sx0, y, sz0, (64.5f + 63f * frac01(0.5f + sin(g) * r / 14.5f)) / 256f, (0.5f + 63f * frac01(0.5f + cos(g) * r / 14.5f)) / 256f, left(1 - gone_) << 24 | tone(255, 255 * l) << 16 | tone(238, 255 * l) << 8 | tone(242, 255 * l)); }
                m.net(KIT, false, c);
            }
        }
    }
    private static float frac01(float a) { return clamp(a); }
    /** A thin leaf of light from a to b, dark-edged so that it is seen by day. */
    private static void slash(MagicMesh m, float ax, float ay, float az, float bx, float by, float bz, float half, int col, float on) {
        if (half <= 0.01f) return; for (int i = 0; i < 4; i++) { float q = i / 3f; pt(mix(ax, bx, q), mix(ay, by, q), mix(az, bz, q), half * (float) Math.sqrt(Math.max(0.0f, sin(PI * q))) + 0.004f, on); } cord(m, (col & 0xFF) > 0x7E && (col >> 8 & 255) < 0x90 || (col & 0xFF) > 0xD0 ? STEEL : GILT, col);
    }

    // ================================================================== Dancing Arrow: a slim wooden court dancer with an arrow head for a foot; she leaps from foe to foe in high pirouettes, stings with the toe, curtsies, and is an arrow again that falls over
    private static final float[] STING = {14, 21, 28, 34}, PARTNER = {0, 8, 3, 10, -2.6f, 11, 1.2f, 5.5f};
    private static final float[] stage = new float[12];
    /** Where her toe is, into {@link #P}. */
    private static void toe(float t) {
        if (t <= 14) { float q = clamp((t - 10) / 4); P[0] = mix(0.387f, stage[0], q); P[1] = mix(1.43f, stage[1], q) + 0.5f * sin(PI * q); P[2] = mix(1.35f, stage[2], q); return; }
        for (int i = 0; i < 3; i++) if (t < STING[i + 1]) { float q = clamp((t - STING[i] - 1.2f) / (STING[i + 1] - STING[i] - 1.2f)), e = smooth(q) * 0.4f + 0.6f * q; for (int k = 0; k < 3; k++) P[k] = mix(stage[i * 3 + k], stage[i * 3 + 3 + k], e); P[1] += 2.7f * (float) Math.pow(Math.max(0, sin(PI * q)), 0.8); return; }
        float q = clamp((t - 35.2f) / 5); P[0] = stage[9] - 1.5f * smooth(q); P[1] = mix(stage[10], 0.05f, q * q) + 1.3f * sin(PI * q); P[2] = stage[11] - 1.2f * smooth(q);
    }
    /** The dancer: the frame stands at her hips. {@code flare} = skirt, {@code pose} 0 = straight as an arrow .. 1 = pirouette, {@code bow} = curtsy. */
    private static void dancer(MagicMesh m, float t, float flare, float pose, float bow) {
        push(); pitch(-0.75f * bow); show(m, VeilBModels.DANCER);
        for (int s = -1; s < 2; s += 2) {
            push(); shift(0.17f * s, 0.56f, 0); float up = mix(mix(0.05f, s > 0 ? 2.65f : 1.75f, pose), 1.15f, bow); roll(s * up); pitch(0.25f * pose + 0.3f * bow); show(m, VeilBModels.DANCERARM); shift(0, -0.27f, 0); roll(s * (pose * 0.65f - 0.3f * bow)); show(m, VeilBModels.DANCERHAND); pop();
        }
        pop();
        for (int s = -1; s < 2; s += 2) {                                                   // the standing leg ends in the arrow head, the other is drawn up to its knee
            push(); shift(0.075f * s, -0.04f, 0); if (s > 0) { roll(1.05f * pose); pitch(0.35f * pose - 0.9f * bow); } else pitch(0.55f * bow); show(m, VeilBModels.DANCERTHIGH); shift(0, -0.43f, 0); if (s > 0) { roll(-2.05f * pose); pitch(-0.5f * bow); } else pitch(-1.25f * bow); show(m, VeilBModels.DANCERSHIN); pop();
        }
        int n = 13, c = 4;                                                                     // the skirt
        for (int i = 0; i < n; i++) { float g = TAU * i / (n - 1); so[i] = 1 - gone; for (int k = 0; k < c; k++) { float q = k / (c - 1f), wave = (0.15f * sin(g * 4 + t * 0.8f) + 0.05f * sin(g * 7)) * q * flare, r = 0.15f + (0.13f + 1.02f * flare) * q, y = 0.12f - (0.82f * (1 - 0.50f * flare)) * q * (0.45f + 0.55f * q) + wave; spot(sin(g) * r, y, cos(g) * r); knot(i, k, P[0], P[1], P[2]); } }
        cloth(m, n, c, ROSES, SILVERS, 1.6f, 0, WHITE);
        push(); shift(0.22f + 0.3f * flare, -0.12f - 0.2f * (1 - flare), 0.2f); show(m, VeilBModels.BELL); pop();
    }
    private static void dance(MagicMesh m, float t) {
        if (t <= 0 || t >= 56) return;
        int f = m.foes();
        for (int i = 0; i < 4; i++) {                                                          // four stings: one foe each, or all round the one there is
            float x, y, z; if (f <= 0) { x = PARTNER[i * 2]; y = 0; z = PARTNER[i * 2 + 1]; } else { int k = i % f; x = m.place[k * 3]; y = m.place[k * 3 + 1]; z = m.place[k * 3 + 2]; if (f < 4) { float g = 2.1f * i + 0.6f; x += 0.75f * sin(g) * (i >= f ? 1 : 0.2f); z += 0.75f * cos(g) * (i >= f ? 1 : 0.2f); } }
            stage[i * 3] = x; stage[i * 3 + 1] = y + 1.75f; stage[i * 3 + 2] = z;
        }
        float end = smooth((t - 50) / 5), S = 2.2f;
        if (t < 10) {                                                                          // in her hand: an arrow that gets a skirt; then on the string
            float nock = smooth((t - 5) / 2.2f), draw = smooth((t - 7) / 2), s = 0.52f * back(t / 2.5f);
            at(mix(0.10f, 0.387f, nock), mix(1.50f, 1.43f, nock), mix(0.52f, mix(0.98f, 0.80f, draw), nock)); along(mix(0.55f, 0, nock), mix(0.84f, 0, nock), mix(0.1f, -1, nock), mix(0, 0.2f, nock), mix(0, 1, nock), mix(1, 0, nock)); size(s); dancer(m, t, 0.75f * back((t - 2.5f) / 2) * (1 - 0.75f * smooth((t - 7) / 2)), 0, 0);
            // silk winds itself round the arrow while she lays it on the string, three small bells ride on it and settle
            int n = 28; float in = clamp(t / 1.5f) * (1 - smooth((t - 9.2f) / 0.8f));
            for (int i = 0; i < n; i++) { float q = i / (n - 1f), wound = smooth((t - 1 - 4.5f * q) / 3.2f), g = q * TAU * 2.4f + t * 0.75f, r = mix(1.1f + 1.5f * q, 0.24f, wound), y = mix(0.2f + 2.4f * q, -0.45f + 2.2f * q, wound) + 0.25f * sin(q * 6 + t * 0.5f) * (1 - wound); so[i] = in * (i == n - 1 ? 0.4f : 1); for (int k = 0; k < 3; k++) { spot(sin(g) * r, y + (k - 1) * mix(0.26f, 0.13f, wound), cos(g) * r); knot(i, k, P[0], P[1], P[2]); } }
            cloth(m, n, 3, SILVERS, ROSES, 0.9f, -t * 0.05f, WHITE);
            for (int i = 0; i < 3; i++) { float q = (i + 0.5f) / 3, wound = smooth((t - 1.5f - 4.5f * q) / 3.2f), g = q * TAU * 2.4f + t * 0.75f + 0.4f, r = mix(1.9f, 0.36f, wound); push(); shift(sin(g) * r, mix(0.8f + 1.4f * q, -0.2f + 1.9f * q, wound), cos(g) * r); roll(0.6f * sin(t * 1.7f + 2 * i)); size(2.4f * back((t - 0.8f * i) / 2)); show(m, VeilBModels.BELL); pop(); }
            if (t > 3.5f) m.light(0.12f, 1.62f, 0.62f, 0.5f, 0xFFFF7AA6, 0.9f * span(t, 3.5f, 4.5f, 5, 7));
        } else {
            // the way she danced, a silk band behind her
            int n = 14; float age = Math.min(5.2f, t - 10); for (int i = 0; i < n; i++) { float q = i / (n - 1f), at = Math.min(t, 40) - age * q; toe(at); float px = P[0], py = P[1] + 0.55f * S * smooth((at - 12) / 3), pz = P[2], b = (0.05f + 0.34f * (float) Math.pow(Math.max(0, sin(PI * Math.min(1, q * 0.9f + 0.1f))), 0.7)); so[i] = clamp((41 - t) / 4) * (q > 0.95f ? 0.4f : 1); for (int k = 0; k < 3; k++) knot(i, k, px + (k - 1) * b * 0.75f * sin(at * 1.1f), py + (k - 1) * b * (0.65f + 0.35f * cos(at * 1.1f)), pz + (k - 1) * b * 0.55f * cos(at * 0.9f)); }
            if (t < 41) cloth(m, n, 3, ROSES, SILVERS, 1.8f, -t * 0.12f, WHITE);
            float fly = 1 - smooth((t - 12.6f) / 1.6f), near = 9; int last = 0; for (int i = 0; i < 4; i++) if (Math.abs(t - STING[i]) < near) { near = Math.abs(t - STING[i]); last = i; }
            float curtsy = smooth((t - 40) / 2.5f) * (1 - smooth((t - 45) / 2)), stiff = smooth((t - 44.5f) / 2.5f), topple = clamp((t - 47) / 4.5f), nod = t > 14 && t < 36 ? 0.5f * span(t - STING[last], 0.6f, 1.6f, 1.8f, 3) : 0, flare = t < 14 ? 0.15f : (0.62f + 0.38f * span(t - STING[last], -1.5f, 0, 1, 4)) * (1 - 0.92f * stiff) * (1 - 0.25f * curtsy), pose = (1 - fly) * (1 - stiff) * (1 - curtsy * 0.7f);
            toe(t); float x = P[0], y = P[1], z = P[2]; toe(t - 0.5f); float dx = P[0] - x, dy = P[1] - y, dz = P[2] - z;
            at(x, y, z); if (fly > 0.02f) along(mix(0, dx, fly), mix(1, dy, fly), mix(0, dz, fly), 0, 0.2f, 1); else { roll(topple * topple * 1.52f); pitch(0.10f * sin(t * 0.7f) * pose); }
            if (topple > 0) shift(0, 0.12f * topple, 0);
            size(S * (1 + 0.10f * span(t - STING[last], -0.6f, 0.4f, 0.8f, 3) * (t < 36 ? 1 : 0))); shift(0, 1.24f - 0.42f * curtsy, 0); yaw(t < 40 ? (t - 13) * 1.05f * (1 - fly) + 0.3f : 27 * 1.05f + 0.3f + 0.10f * (t - 40)); gone = end; dancer(m, t, flare, pose, Math.max(curtsy, nod)); gone = 0;
        }
        for (int i = 0; i < 4; i++) {                                                          // the sting: a dark rose star of blades round the toe, petals thrown up
            float e = t - STING[i]; if (e < -0.4f || e > 7) continue; float x = stage[i * 3], y = stage[i * 3 + 1] - 0.35f, z = stage[i * 3 + 2], q = (e + 0.4f) / 7.4f, k = 1 - q;
            m.halo(x, y, z, 0.8f, 2.6f, alpha(0xFFFF5C90, 0.85f * k)); m.light(x, y, z, 1.0f, 0xFFFFC890, k);
            for (int j = 0, n = 9; j < n; j++) { float g = TAU * j / n + i, u = 0.9f * rnd(j + 9 * i, 96) - 0.25f, a = 0.3f + 1.7f * ease(q * 1.5f), b = 1.5f + 2.3f * ease(q * 1.3f + 0.1f); slash(m, x + sin(g) * a, y + u * a, z + cos(g) * a, x + sin(g) * b, y + u * b, z + cos(g) * b, 0.15f * k, (j & 1) == 0 ? 0xFFF04884 : 0xFFFFD68A, 1); }
            for (int j = 0, n = m.some(7, 4); j < n; j++) { float g = TAU * j / n + 0.5f + i, r = 0.4f + 1.9f * ease(q); at(x + sin(g) * r, y + 1.5f * sin(PI * 0.8f * q) * (0.5f + rnd(j, 97)) - 0.5f * q, z + cos(g) * r); yaw(g); pitch(e * 0.6f + j); size(0.95f); gone = smooth(q * 1.4f - 0.4f); show(m, VeilBModels.PETAL); } gone = 0;
        }
    }

    // ================================================================== Silver Gale: a heavy silver curtain on a carved rail runs open; out of the window behind it five very long veils storm over the cone; the curtain runs shut
    private static void gale(MagicMesh m, float t) {
        if (t <= 0 || t >= 48) return;
        float hit = 15, after = t - hit, up = back((t - 0.3f) / 4.5f), open = smooth((t - 6.5f) / 5.5f) * (1 - smooth((t - 34) / 6)), end = smooth((t - 41.5f) / 5), turn = 0.62f, wind = smooth((t - 11) / 3) * (1 - smooth((t - 31) / 6));
        at(-0.5f, 0, -1.5f); yaw(turn); push(); shift(0, 0, -0.55f); if (t > 5) { size(1.06f, 0.92f, 1); gone = Math.max(1 - smooth((t - 5) / 2), end); show(m, VeilBModels.WINDOW); if (open > 0.05f) { spot(0, 2.5f, -0.25f); m.sprite(SOFT, false, P[0], P[1], P[2], 3.6f, 0, alpha(0xFF3A2A66, 0.95f * open * (1 - end))); m.halo(P[0], P[1], P[2], 0, 3.2f, alpha(0xFFC8D4FF, 0.55f * wind)); } } pop();
        push(); shift(0, 5.75f + 3.5f * (1 - up), 0); size(clamp(t / 4), 1, 1); gone = end; show(m, VeilBModels.RAIL); pop(); gone = 0;
        // the curtain, two halves in deep folds
        float fall = smooth((t - 1.5f) / 4.5f); int n = 7, c = 13;
        if (fall > 0.02f) for (int s = -1; s < 2; s += 2) {
            float in = mix(0.02f, 2.75f, open), out = 3.55f, deep = mix(0.13f, 0.30f, open);
            for (int i = 0; i < n; i++) { float q = i / (n - 1f), y = 5.55f + 3.5f * (1 - up) - 5.4f * fall * q; so[i] = 1 - end; for (int k = 0; k < c; k++) { float e = k / (c - 1f), pin = (float) Math.exp(-(q - 0.62f) * (q - 0.62f) * 14) * open * 0.35f, x = mix(mix(in, out, pin), out, e), blow = wind * (0.55f * q * q * (1 - e) + 0.10f * sin(q * 6 - t * 1.1f + e * 4) * q); spot(s * x, y + 0.10f * Math.abs(sin(k * 1.57f)) * (i == 0 ? 1 : 0), deep * (0.55f + 0.45f * q) * ((k & 1) == 0 ? 1 : -1) + blow + 0.05f * sin(t * 0.4f + k)); knot(i, k, P[0], P[1], P[2]); } }
            cloth(m, n, c, s < 0 ? SILVERS : NIGHTS, s < 0 ? NIGHTS : SILVERS, 2.7f, 0, WHITE);
            for (int k = 0; k < 4; k++) { float x = mix(in + 0.1f, out - 0.05f, k / 3f); push(); shift(s * x, 5.72f + 3.5f * (1 - up), 0); yaw(1.35f + 0.2f * sin(k + t * 0.8f)); gone = end; show(m, VeilBModels.RING); pop(); }
        }
        gone = 0;
        // five long veils
        float fly = t - 11.5f;
        if (fly > 0 && t < 45) for (int v = 0; v < 5; v++) {
            float e = (v - 2) / 2f, head = 12.5f * ease((fly - 0.4f * ((v * 3) % 5) / 2f) / 4.2f), leave = smooth((t - 31 - 0.7f * ((v * 2) % 5)) / 9), tail = 14 * leave * leave, h = v % 2 == 0 ? 2.9f : 1.7f; int k0 = 18; if (head - tail < 0.6f) continue; head += 5 * leave;
            for (int i = 0; i < k0; i++) {
                float d = mix(tail, head, i / (k0 - 1f)), q = clamp(d / 12), a = d * 0.95f - t * 1.15f + v * 1.9f, snap = 0.14f + 0.62f * q, x = -0.9f + 1.1f * e * (1 - q) + 5.2f * e * q + 0.55f * snap * sin(a * 0.8f), y = mix(3.75f + 0.5f * (v % 2), h + 0.9f * (1 - Math.abs(e)), smooth((q - 0.24f) / 0.45f)) + snap * sin(a) * clamp(q * 2), z = -1.7f + 1.02f * d - 1.2f * q * Math.abs(e), wide = 0.62f + 0.55f * q; y = Math.max(y, 0.75f);
                so[i] = clamp((42.5f - t) / 5) * (i == k0 - 1 ? 0.45f : 1) * (i == 0 && tail > 0.3f ? 0.3f : 1);
                for (int k = 0; k < 5; k++) { float b = (k - 2) / 2f * wide, r = 0.9f * sin(a * 0.7f + 0.6f); knot(i, k, x + b * sin(r) * 0.8f + 0.10f * ((k & 1) == 0 ? 1 : -1) * wide, y + b * cos(r), z + 0.28f * sin(k * 1.4f + a)); }
            }
            cloth(m, k0, 5, v % 2 == 0 ? SILVERS : ROSES, v % 2 == 0 ? ROSES : SILVERS, 2.6f, -t * 0.05f, WHITE);
        }
        // the blow: the front of the wind goes over the cone
        if (after > -1 && after < 20) { float q = clamp((after + 1) / 12), k = 1 - q; if (k > 0) m.halo(0, 1.9f, 3 + 5 * q, 1, 4.5f, alpha(0xFFD8DCFF, 0.55f * k)); for (int i = 0, a = m.some(22, 10); i < a; i++) { float l = clamp((after + 1 - 9 * rnd(i, 98)) / 8), d = 1 + 10 * l, e = 2 * rnd(i, 99) - 1; if (l <= 0 || l >= 1) continue; mist(m, i, e * d * 0.5f, 0.7f + 2.2f * rnd(i, 100), d, 0.7f + 1.3f * l, (i & 1) == 0 ? 0xFFB9BEDC : 0xFFE79AB6, 0.40f * sin(PI * l)); } }
        for (int i = 0, a = m.some(5, 3); i < a && t < 36; i++) { float l = frac(t / 9 + rnd(i, 101)), d = 1.5f + 9 * l, e = 2 * rnd(i, 102) - 1, y = 0.6f + 3 * rnd(i, 103); if (after > 0) slash(m, e * d * 0.48f, y, d, e * (d + 2.2f) * 0.48f, y + 0.1f, d + 2.2f, 0.045f * sin(PI * l), 0xFFE6E4F4, 1); }
    }

    // ================================================================== Crown Mirage: three sparks on her nails, a folding screen of three lacquer panels; the three painted ladies step out, run round the group once, touch every shoulder and step back into the picture
    private static final Props.Model[] LADY = {VeilBModels.LADY0, VeilBModels.LADY1, VeilBModels.LADY2}, PICTURE = {VeilBModels.PAINTED0, VeilBModels.PAINTED1, VeilBModels.PAINTED2};
    private static final int[] GLOW = {0xFFFF6A98, 0xFFB8C4FF, 0xFFFFC8A0};
    private static final float SCREEN = 0.62f;
    /** Where the lady i is at the moment t, into {@link #P}: out of her panel, once round the group, back again. */
    private static void run(int i, float t) {
        float a = clamp((t - 17 - 4 * i) / 3.5f), b = clamp((t - 38.5f - 4.3f * i) / 4), g0 = PI + SCREEN + (1 - i) * 0.32f, g = g0 + (TAU - 0.0f) * (0.35f * smooth((t - 17.5f - 4 * i) / 23.5f) + 0.65f * clamp((t - 17.5f - 4 * i) / 23.5f)), R = 3.7f, x = sin(g) * R, z = cos(g) * R * 0.95f; panel(i); float px = P[0], pz = P[2], k = smooth(a) * (1 - smooth(b)); P[0] = mix(px, x, k); P[2] = mix(pz, z, k); P[1] = 0.12f * Math.abs(sin(t * 0.55f + i)) * k + 0.35f * (1 - k);
    }
    /** The middle of panel i (0 = her right). */
    private static void panel(int i) { float x = (i - 1) * 2.0f, z = i == 1 ? 0.15f : 0.6f; P[0] = x * cos(SCREEN) + z * sin(SCREEN) - 0.3f; P[1] = 0; P[2] = -x * sin(SCREEN) + z * cos(SCREEN) - 3.2f; }
    private static void mirage(MagicMesh m, float t) {
        if (t <= 0 || t >= 60) return;
        float end = smooth((t - 53) / 6), unfold = back((t - 6) / 8), up = back((t - 4.5f) / 5), S = 1.55f;
        if (t < 12) for (int i = 0; i < 3; i++) { float e = t - 2 - 1.3f * i; if (e > 0 && e < 7) { float k = sin(PI * e / 7); m.light(-0.06f + 0.07f * i, 1.58f - 0.02f * i, 0.55f, 0.55f, GLOW[i], 1.3f * k); float sx0 = -0.06f + 0.07f * i, sy0 = 1.58f - 0.02f * i; slash(m, sx0 - 0.42f * k, sy0, 0.56f, sx0 + 0.42f * k, sy0, 0.56f, 0.05f * k, 0xFFFFF0D8, 1); slash(m, sx0, sy0 - 0.5f * k, 0.56f, sx0, sy0 + 0.5f * k, 0.56f, 0.05f * k, 0xFFFFF0D8, 1); } }
        // the screen
        if (t > 4.5f) {
            pane = true; fine = 1.8f; float cx0 = -0.3f, cz0 = -3.2f; m.sprite(SOFT, false, cx0, 2.6f, cz0 - 0.6f, 3.8f, 0, alpha(0xFF6A2C60, 0.42f * up * (1 - end)));
            for (int i = 0; i < 3; i++) {
                at(cx0, 0.02f - 6f * (1 - up), cz0); yaw(SCREEN); size(S); float fold = mix(3.05f, 0.42f, unfold); gone = end;
                if (i == 1) shift(-0.75f, 0, 0); else if (i == 2) { shift(0.75f, 0, 0); yaw(-fold); } else { shift(-0.75f, 0, 0); yaw(fold); shift(-1.5f, 0, 0); }
                show(m, VeilBModels.SCREENLEAF); float away = smooth((t - 16.5f - 4 * i) / 2.5f) * (1 - smooth((t - 41 - 4.3f * i) / 2.5f)); gone = Math.max(end, away); show(m, PICTURE[i]);
                float flash = span(t, 15 + 4 * i, 17.5f + 4 * i, 18.5f + 4 * i, 23 + 4 * i) + span(t, 40 + 4.3f * i, 42 + 4.3f * i, 42.5f + 4.3f * i, 47 + 4.3f * i); spot(0.75f, 1.9f, 0.25f); if (flash > 0) m.halo(P[0], P[1], P[2], 0.3f, 1.9f, alpha(GLOW[i], 0.75f * flash));
            }
            gone = 0; pane = false;
        }
        // the ladies
        if (t > 16 && t < 55) for (int i = 0; i < 3; i++) {
            float in = smooth((t - 16.5f - 4 * i) / 2.5f) * (1 - smooth((t - 41 - 4.3f * i) / 2.5f)); if (in <= 0.02f) continue;
            int n = 10; float age = 4.6f; run(i, t); float x = P[0], y = P[1], z = P[2]; run(i, t - 0.7f); float dx = x - P[0], dz = z - P[2], sp = len(dx, 0, dz), face = sp > 0.01f ? 1 : 0, go = clamp(sp / 0.35f);
            for (int k = 0; k < n; k++) { float q = k / (n - 1f), when = t - age * q; run(i, when); float ax = P[0], az = P[2]; run(i, when - 0.4f); float vx = ax - P[0], vz = az - P[2], l = Math.max(0.02f, len(vx, 0, vz)); vx /= l; vz /= l; float w0 = 0.26f + 0.52f * q, rise = 1.35f * (1 - q) + 0.45f + 0.42f * sin(q * 5 - t * 0.5f + i) * q; so[k] = in * go * (k == n - 1 ? 0.4f : 1); for (int j = 0; j < 4; j++) { float b = (j - 1.5f) / 1.5f * w0; knot(k, j, ax + vz * b * 0.55f - vx * 0.25f, y + rise + b * 0.9f + 0.06f * ((j & 1) == 0 ? 1 : -1), az - vx * b * 0.55f - vz * 0.25f); } }
            if (go > 0.1f) cloth(m, n, 4, i == 1 ? SILVERS : i == 0 ? ROSES : LAMPS, i == 1 ? NIGHTS : i == 0 ? SILVERS : ROSES, 1.8f, -t * 0.06f, WHITE);
            m.halo(x, y + 1.4f, z, 0.7f, 1.7f, alpha(GLOW[i], 0.42f * in));
            at(x, y, z); float s = 1.42f; if (face > 0) along(dx * 0.35f * go / Math.max(0.05f, sp) * 0.6f, 1, dz * 0.35f * go / Math.max(0.05f, sp) * 0.6f, mix(sin(SCREEN), dx, go), 0, mix(cos(SCREEN), dz, go)); else yaw(SCREEN); yaw(0.55f * sin(t * 0.3f + 2 * i) * go); roll(0.10f * sin(t * 0.55f + i) * go); size(s); gone = 1 - in; low = -0.1f; soft = 0.75f; show(m, LADY[i]); low = -99; gone = 0;
        }
        // whoever is passed gets a touch on the shoulder: a small crown of light that sinks into them; she herself first
        int n = Math.min(4, Math.max(0, m.places));
        for (int i = -1; i < n; i++) {
            float x = 0, y = 0, z = 0, when = 18; if (i >= 0) { x = m.place[i * 3]; y = m.place[i * 3 + 1]; z = m.place[i * 3 + 2]; float g = (float) Math.atan2(x, z) - PI - SCREEN - 0.32f; while (g < 0) g += TAU; when = 20 + 20 * g / TAU; }
            for (int r = 0; r < 3; r++) { float e = t - when - 4 * r; if (e <= 0 || e >= 11) continue; float k = sin(PI * e / 11); m.halo(x, y + 1.3f, z, 0.6f, 1.1f, alpha(GLOW[r], 0.7f * k)); for (int j = 0; j < 4; j++) { float g = TAU * j / 4 + e * 0.35f + r, h = 0.55f - 0.12f * e / 11; at(x + sin(g) * h, y + 2.15f - 1.5f * smooth(e / 11), z + cos(g) * h); yaw(g + 1.57f); pitch(1.2f); size(0.6f * k); tint = GLOW[r]; show(m, VeilBModels.PETAL); } tint = WHITE; }
        }
        if (t > 16.5f && t < 27) { float q = clamp((t - 16.5f) / 10.5f), k = 1 - q; for (int i = 0; i < 12; i++) { float g = TAU * i / 12, r = 0.8f + 3.6f * ease(q); mist(m, i, sin(g) * r, 0.5f + 0.4f * q, cos(g) * r, 0.9f + q, i % 3 == 1 ? 0xFFB4BCE4 : 0xFFEE88AC, 0.32f * k); } }
    }
}
