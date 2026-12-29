package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * Ten attacks of the Dawnbreaker (docs/owner/art/follower_rework/new_effects_4.md, section dawnknight): knightly things of beaten gold, white plate and red enamel, modelled in Blender ({@link DawnKnightModels}), and sunlight as solid warm bands
 * with an orange edge; deep blue morning shadow is its counterpart. Only Sunrise Reckoning opens with a sigil. The poses are in docs/owner/art/follower_rework/dawnbreaker/effects; the moments here follow them. Nothing is allocated while drawing. Render thread only.
 */
final class DawnKnightMoves {
    private DawnKnightMoves() {}
    static final java.util.Set<String> MOVES = java.util.Set.of("dawn_sunrise_reckoning", "dawn_solar_crown", "dawn_daybreak_cleave", "dawn_wingbeat_charge", "dawn_sunlance_volley", "dawn_radiant_smite", "dawn_solar_flare", "dawn_rally_of_dawn", "dawn_lightbringers_verdict", "dawn_morning_star_dive");
    static boolean draw(String move, MagicMesh m, float t) {
        switch (move) {
            case "dawn_sunrise_reckoning" -> reckoning(m, t);
            case "dawn_solar_crown" -> crown(m, t);
            case "dawn_daybreak_cleave" -> cleave(m, t);
            case "dawn_wingbeat_charge" -> charge(m, t);
            case "dawn_sunlance_volley" -> lances(m, t);
            case "dawn_radiant_smite" -> smite(m, t);
            case "dawn_solar_flare" -> flare(m, t);
            case "dawn_rally_of_dawn" -> rally(m, t);
            case "dawn_lightbringers_verdict" -> verdict(m, t);
            case "dawn_morning_star_dive" -> dive(m, t);
            default -> { return false; }
        }
        m.hold(-1);
        return true;
    }

    private static final int KIT = KIT_DAWNKNIGHT, WHITE = 0xFFFFFFFF, SUN = 0xFFFFC23C, AMBER = 0xFFFF9A22, SAND = 0xFFE2BE82, SHADOW = 0xFF16266E;
    private static final float TAU = 6.2832f, PI = 3.1416f;

    // ------------------------------------------------------------------ frames: twelve numbers each, the side (their left), up and front axis and the place; a small stack of them
    private static final float[] F = new float[12 * 10], w = new float[12], see = new float[10], P = new float[3];
    private static int o;
    private static void at(float x, float y, float z) { o = 0; stand(x, y, z); gone = 0; bright = 1; tint = WHITE; }
    /** The present frame stands straight at a place. */
    private static void stand(float x, float y, float z) { java.util.Arrays.fill(F, o, o + 12, 0); F[o] = F[o + 4] = F[o + 8] = 1; F[o + 9] = x; F[o + 10] = y; F[o + 11] = z; }
    private static void push() { System.arraycopy(F, o, F, o + 12, 12); o += 12; }
    private static void pop() { o -= 12; }
    private static void shift(float a, float b, float c) { for (int k = 0; k < 3; k++) F[o + 9 + k] += F[o + k] * a + F[o + 3 + k] * b + F[o + 6 + k] * c; }
    private static void size(float a, float b, float c) { for (int k = 0; k < 3; k++) { F[o + k] *= a; F[o + 3 + k] *= b; F[o + 6 + k] *= c; } }
    private static void size(float a) { size(a, a, a); }
    private static void spin(int i, int j, float a) { float c = cos(a), s = sin(a); for (int k = 0; k < 3; k++) { float x = F[o + i + k], y = F[o + j + k]; F[o + i + k] = x * c + y * s; F[o + j + k] = y * c - x * s; } }
    /** The front goes to their left. */
    private static void yaw(float a) { spin(6, 0, a); }
    /** The front goes up; what hangs down swings forward. */
    private static void pitch(float a) { spin(6, 3, a); }
    /** Their left side goes up. */
    private static void roll(float a) { spin(0, 3, a); }
    /** A place of the present frame in the world, into {@link #P}. */
    private static void spot(float a, float b, float c) { for (int k = 0; k < 3; k++) P[k] = F[o + 9 + k] + F[o + k] * a + F[o + 3 + k] * b + F[o + 6 + k] * c; }

    // ------------------------------------------------------------------ solid things
    /** 0 = whole .. 1 = gone: its faces turn to pieces of light one after the other and shrink away pixel by pixel. */
    private static float gone;
    /** Its own brightness and colour, for things in the blue shadow. */
    private static float bright;
    private static int tint;
    private static void show(MagicMesh m, Props.Model d, short[] from, int part) {
        if (gone >= 1) return;
        float ex = m.eye(0), ey = m.eye(1), ez = m.eye(2), hand = (F[o + 1] * F[o + 5] - F[o + 2] * F[o + 4]) * F[o + 6] + (F[o + 2] * F[o + 3] - F[o] * F[o + 5]) * F[o + 7] + (F[o] * F[o + 4] - F[o + 1] * F[o + 3]) * F[o + 8];
        if (Math.abs(hand) < 1e-9f) return;
        float tr = (tint >> 16 & 255) / 255f * bright, tg = (tint >> 8 & 255) / 255f * bright, tb = (tint & 255) / 255f * bright;
        boolean fine = Math.abs(ex - F[o + 9]) + Math.abs(ey - F[o + 10]) + Math.abs(ez - F[o + 11]) < 34 + 20 * m.detail();
        for (int i = from[part], n = from[part + 1]; i < n; i++) {
            int kind = d.kind[i] & 7; if (!fine && (d.kind[i] & 8) != 0) continue;
            for (int k = 0; k < 4; k++) { float a = d.at[i * 12 + k * 3], b = d.at[i * 12 + k * 3 + 1], c = d.at[i * 12 + k * 3 + 2]; for (int j = 0; j < 3; j++) w[k * 3 + j] = F[o + 9 + j] + F[o + j] * a + F[o + 3 + j] * b + F[o + 6 + j] * c; }
            float ax = w[6] - w[0], ay = w[7] - w[1], az = w[8] - w[2], bx = w[9] - w[3], by = w[10] - w[4], bz = w[11] - w[5], nx = ay * bz - az * by, ny = az * bx - ax * bz, nz = ax * by - ay * bx, l = (float) Math.sqrt(nx * nx + ny * ny + nz * nz) * (hand < 0 ? -1 : 1);
            if (Math.abs(l) < 1e-7f) continue; nx /= l; ny /= l; nz /= l;
            if (nx * (ex - w[0]) + ny * (ey - w[1]) + nz * (ez - w[2]) <= 0) { if (kind != 4) continue; nx = -nx; ny = -ny; nz = -nz; }
            float lit = kind == 2 ? 1.06f : 0.86f + 0.15f * ny + 0.17f * (nx * 0.55f - nz * 0.83f), on = 0.62f; boolean ember = false;
            if (gone > 0) { float g = gone * 1.7f - 0.7f * rnd(i + part * 57, 3); ember = g > 0; on = ember ? 0.56f - 0.54f * clamp(g * 1.25f - 0.25f) : 0.62f; if (g >= 1) continue; }
            if (kind == 1) { float hx = ex - w[0], hy = ey - w[1], hz = ez - w[2], h = 1 / Math.max(1e-3f, len(hx, hy, hz)), s; hx = hx * h + 0.36f; hy = hy * h + 0.78f; hz = hz * h - 0.51f; s = Math.max(0, (nx * hx + ny * hy + nz * hz) / Math.max(1e-3f, len(hx, hy, hz))); s *= s; s *= s; lit += 0.30f * s * s; }
            for (int q = 0; q < 4; q++) {
                int k = q < 2 ? q : 5 - q, c = d.col[i * 4 + k];
                if (ember) m.node(w[k * 3], w[k * 3 + 1], w[k * 3 + 2], u(CINDER, k == 1 || k == 2 ? 1 : 0), v(CINDER, k > 1 ? 1 : 0), alpha(WHITE, on));
                else m.node(w[k * 3], w[k * 3 + 1], w[k * 3 + 2], d.uv[i * 8 + k * 2], d.uv[i * 8 + k * 2 + 1], (int) (250 * on) << 24 | part(c >> 16 & 255, lit * tr) << 16 | part(c >> 8 & 255, lit * tg) << 8 | part(c & 255, lit * tb));
            }
            m.net(KIT, false, 2);
        }
    }
    private static int part(int c, float k) { return Math.min(255, (int) (c * k)); }
    private static float len(float x, float y, float z) { return (float) Math.sqrt(x * x + y * y + z * z); }

    // ------------------------------------------------------------------ painted pictures of the sheet: x, y, wide, high in pixels
    private static final int[] TONGUE0 = {64, 0, 32, 64}, TONGUE1 = {96, 0, 32, 64}, DUST = {176, 32, 32, 32}, SPLINTER = {240, 0, 16, 32}, SHINE = {240, 32, 16, 16}, RIM = {0, 64, 64, 48}, RAY = {64, 64, 16, 48}, CINDER = {80, 64, 32, 32}, PETAL = {112, 64, 32, 48}, MARK = {176, 0, 32, 32}, CORE_SUN = {144, 64, 32, 32}, DARK = {208, 0, 32, 32};
    private static final int LIGHT = 0, NIGHT = 32, TRACK = 208;
    private static float u(int[] p, float k) { return (p[0] + 0.5f + (p[2] - 1) * k) / 256f; }
    private static float v(int[] p, float k) { return (p[1] + p[3] - 0.5f - (p[3] - 1) * k) / 256f; }
    /** A picture that always looks at you, {@code hw} and {@code hh} half as wide and high; {@code on} = how much of it is still there. */
    private static void card(MagicMesh m, int[] p, float x, float y, float z, float hw, float hh, float turn, int col, float on) {
        if (hw <= 0.01f || on <= 0.03f) return; col = (int) (248 * clamp(on)) << 24 | col & 0xFFFFFF;
        m.facing(x, y, z, see); float c = cos(turn), s = sin(turn);
        for (int k = 0; k < 4; k++) { float a = (k % 2 == 0 ? -1 : 1) * hw, b = (k < 2 ? -1 : 1) * hh, A = a * c - b * s, B = a * s + b * c; m.node(x + see[3] * A + see[6] * B, y + see[4] * A + see[7] * B, z + see[5] * A + see[8] * B, u(p, k % 2), v(p, k < 2 ? 0 : 1), col); }
        m.net(KIT, false, 2);
    }
    /** A tongue of sunlight that stands on its foot (x y z) and leans to its tip; it turns round its own line to you. */
    private static void tongue(MagicMesh m, int i, float x, float y, float z, float dx, float dy, float dz, float half, float on) { tongue(m, i % 2 == 0 ? TONGUE0 : TONGUE1, x, y, z, dx, dy, dz, half, on); }
    private static void tongue(MagicMesh m, int[] p, float x, float y, float z, float dx, float dy, float dz, float half, float on) {
        if (half <= 0.02f || on <= 0.03f) return; int col = (int) (248 * clamp(on)) << 24 | 0xFFFFFF;
        float vx = m.eye(0) - x, vy = m.eye(1) - y, vz = m.eye(2) - z, sx = dy * vz - dz * vy, sy = dz * vx - dx * vz, sz = dx * vy - dy * vx, l = half / Math.max(1e-4f, len(sx, sy, sz)); sx *= l; sy *= l; sz *= l;
        m.node(x - sx, y - sy, z - sz, u(p, 0), v(p, 0), col); m.node(x + sx, y + sy, z + sz, u(p, 1), v(p, 0), col); m.node(x + dx - sx, y + dy - sy, z + dz - sz, u(p, 0), v(p, 1), col); m.node(x + dx + sx, y + dy + sy, z + dz + sz, u(p, 1), v(p, 1), col);
        m.net(KIT, false, 2);
    }
    /** A round wall of sunlight: {@code n} pieces of the rim (four tongues each) side by side on the circle {@code r}, {@code lean} further out at the top. */
    private static void wall(MagicMesh m, float x, float y, float z, int n, float r, float h, float lean, float turn, int col, float on) {
        if (r <= 0.05f || Math.abs(h) <= 0.05f || on <= 0.03f) return; on = clamp(on); h *= (float) Math.sqrt(on); on = 0.6f + 0.4f * on; col = (int) (248 * clamp(on)) << 24 | col & 0xFFFFFF;
        float R = r + lean;
        for (int i = 0; i < n * 2; i++) {
            float a = turn + PI * i / n, b = turn + PI * (i + 1) / n, ya = h * (0.86f + 0.28f * rnd(i, 7)), yb = h * (0.86f + 0.28f * rnd((i + 1) % (n * 2), 7)), e = i % 2 == 0 ? 0 : 0.5f;
            m.node(x + sin(a) * r, y, z + cos(a) * r, u(RIM, e), v(RIM, 0), col); m.node(x + sin(b) * r, y, z + cos(b) * r, u(RIM, e + 0.5f), v(RIM, 0), col); m.node(x + sin(a) * R, y + ya, z + cos(a) * R, u(RIM, e), v(RIM, 1), col); m.node(x + sin(b) * R, y + yb, z + cos(b) * R, u(RIM, e + 0.5f), v(RIM, 1), col);
            m.net(KIT, false, 2);
        }
    }

    // ------------------------------------------------------------------ bands: sunlight, night or the wheel track along points
    private static final int MOST = 26;
    private static final float[] bx = new float[MOST], by = new float[MOST], bz = new float[MOST], bw = new float[MOST], bo = new float[MOST];
    private static int count;
    private static void pt(float x, float y, float z, float half, float on) { if (count < MOST) { bx[count] = x; by[count] = y; bz[count] = z; bw[count] = half; bo[count++] = clamp(on); } }
    /** The band {@code pic} (its left edge on the sheet) through the points; one tile is {@code tile} blocks long. It turns to you, or its width lies along s if that is given. */
    private static void band(MagicMesh m, int pic, float tile, float scroll, int col, float sx, float sy, float sz) {
        int n = count; count = 0; if (n < 2) return; boolean fixed = sx != 0 || sy != 0 || sz != 0; float go = 0; col &= 0xFFFFFF; int row = pic == TRACK ? 32 : 0, most = pic == TRACK ? 32 : 64;
        for (int i = 0; i + 1 < n; i++) {
            float l = len(bx[i + 1] - bx[i], by[i + 1] - by[i], bz[i + 1] - bz[i]) / tile, from = pic == TRACK ? 0 : frac(go + scroll) * 32, to = Math.min(from + l * 32, most - 0.5f); go += l; if (pic == TRACK) to = 31.5f;
            if (bo[i] < 0.03f && bo[i + 1] < 0.03f) continue;
            for (int e = 0; e < 2; e++) {
                int k = i + e, a = Math.max(0, k - 1), b = Math.min(n - 1, k + 1); float dx = bx[b] - bx[a], dy = by[b] - by[a], dz = bz[b] - bz[a], x = sx, y = sy, z = sz;
                if (!fixed) { float vx = m.eye(0) - bx[k], vy = m.eye(1) - by[k], vz = m.eye(2) - bz[k]; x = dy * vz - dz * vy; y = dz * vx - dx * vz; z = dx * vy - dy * vx; }
                float q = bw[k] / Math.max(1e-5f, len(x, y, z)), V = (row + 0.25f + (e == 0 ? from : to)) / 256f; int c = (int) (248 * bo[k]) << 24 | col;
                m.node(bx[k] - x * q, by[k] - y * q, bz[k] - z * q, (pic + 0.5f) / 256f, V, c); m.node(bx[k] + x * q, by[k] + y * q, bz[k] + z * q, (pic + 31.5f) / 256f, V, c);
            }
            m.net(KIT, false, 2);
        }
    }
    /** One great flame, foot at the first point and tip at the last: the picture lies once along the points. */
    private static void flame(MagicMesh m, int[] p, int col) {
        int n = count; count = 0; if (n < 2) return; col &= 0xFFFFFF;
        for (int i = 0; i + 1 < n; i++) {
            for (int e = 0; e < 2; e++) {
                int k = i + e, a = Math.max(0, k - 1), b = Math.min(n - 1, k + 1); float dx = bx[b] - bx[a], dy = by[b] - by[a], dz = bz[b] - bz[a], vx = m.eye(0) - bx[k], vy = m.eye(1) - by[k], vz = m.eye(2) - bz[k], x = dy * vz - dz * vy, y = dz * vx - dx * vz, z = dx * vy - dy * vx, q = bw[k] / Math.max(1e-5f, len(x, y, z)), V = v(p, k / (n - 1f));
                int c = (int) (248 * bo[k]) << 24 | col; m.node(bx[k] - x * q, by[k] - y * q, bz[k] - z * q, u(p, 0), V, c); m.node(bx[k] + x * q, by[k] + y * q, bz[k] + z * q, u(p, 1), V, c);
            }
            m.net(KIT, false, 2);
        }
    }
    /** Warm dust from the ground. */
    private static void puff(MagicMesh m, int i, float x, float y, float z, float half, int col, float on) { m.sprite(CLOUD, false, x, y, z, half * (0.85f + 0.4f * rnd(i, 21)), i * 1.7f, alpha(col, 0.75f * on)); }
    private static float back(float x) { x = clamp(x) - 1; return 1 + x * x * (2.4f * x + 1.4f); }

    // ================================================================== Sunrise Reckoning: the sigil, the disc of beaten gold with twelve sleeping knights, blue shadow, and the charge in all directions
    private static void knight(MagicMesh m, float run, float swing, float sword, float shield) {
        show(m, DawnKnightModels.KNIGHT, DawnKnightModels.KNIGHT_AT, 0);
        push(); shift(-0.42f, 1.44f, 0); roll(0.10f); pitch(sword); show(m, DawnKnightModels.KNIGHT, DawnKnightModels.KNIGHT_AT, 1); pop();
        push(); shift(0.42f, 1.44f, 0); pitch(shield); show(m, DawnKnightModels.KNIGHT, DawnKnightModels.KNIGHT_AT, 2); pop();
        for (int s = -1; s < 2; s += 2) { push(); shift(0.17f * s, 0.80f, 0); pitch(swing * s * sin(run)); show(m, DawnKnightModels.KNIGHT, DawnKnightModels.KNIGHT_AT, 3); pop(); }
    }
    static float discY(float t) { return -0.85f + 1.35f * smooth((t - 11) / 12.5f) + 0.03f * sin(t * 2.3f) * span(t, 11, 14, 20, 24); }
    private static void reckoning(MagicMesh m, float t) {
        if (t <= 0 || t >= 92) return;
        float hit = 34, shade = smooth((t - 21) / 8) * (1 - smooth((t - 32.2f) / 1.8f)), y = discY(t), after = t - hit;
        float dark = smooth(t / 9) * (1 - smooth((t - 33) / 5));
        m.sign(SOFT, false, 0, 0.03f, 0, 0, 1, 0, 6 + 9 * shade, 0, alpha(SHADOW, 0.55f * dark + 0.30f * shade));      // morning shadow on the grass: the sigil and the disc stand out on it
        if (t < 27) m.sigil(SIGN_DAWNKNIGHT, 0, 0.07f, 0, 0, 1, 0, 6.6f, t * 0.012f, 0.05f, clamp((t - 0.5f) / 13), clamp((t - 21) / 6), 0xFFFFC04A, 0xFFFFE08A);
        // the disc
        if (t > 11 && t < 46) {
            at(0, y, 0); bright = 1 - 0.42f * shade; tint = blend(WHITE, 0xFF8FA4FF, shade); float open = clamp(after / 11);
            for (int i = 0; i < 12; i++) {
                push(); yaw(TAU * i / 12); if (after > 0) { shift(0, 0.9f * sin(PI * clamp(open * 1.1f)) - 0.6f * open, 7.5f * ease(open)); pitch(0.9f * open * (0.6f + rnd(i, 5))); size(1 - 0.98f * open * open); if (open >= 1) { pop(); continue; } }
                show(m, DawnKnightModels.SUNDISC, DawnKnightModels.SUNDISC_AT, 0); pop();
            }
            gone = 0; if (after > 0) { shift(0, -1.1f * smooth(after / 8), 0); gone = clamp((after - 3) / 8); }
            show(m, DawnKnightModels.SUNDISC, DawnKnightModels.SUNDISC_AT, 1); gone = 0;
            for (int i = 0, n = m.some(12, 6); i < n; i++) { float g = TAU * (i + 0.4f) / n, q = frac(t * 0.09f + rnd(i, 3)), on = span(t, 11, 14, 22, 25) * (1 - q); puff(m, i, sin(g) * (6.0f + q), 0.25f + 0.7f * q, cos(g) * (6.0f + q), 0.45f + 0.7f * q, SAND, on); }
        }
        // the twelve
        if (t > 11 && t < 84) {
            float ride = clamp(after / 13), go = ride * ride * (3 - 2 * ride) * 0.6f + 0.4f * ease(ride), r = 4.55f + 6.0f * go, down = after > 0 ? y + 0.40f + 0.5f * sin(PI * clamp(after / 5)) : y + 0.40f, foot = after > 0 ? mix(down, 0, smooth(after / 5)) : down;
            for (int i = 0; i < 12; i++) {
                float a = TAU * (i + 0.5f) / 12, up = back((t - 24.5f - 0.25f * (i % 4)) / 6), nod = smooth((t - 62) / 5) * (1 - smooth((t - 74) / 4));
                at(sin(a) * r, foot, cos(a) * r); yaw(a); pitch((1 - up) * 1.50f); size(1.18f + 0.22f * go);
                bright = 1 - 0.36f * shade; tint = blend(WHITE, 0xFF8FA4FF, shade); if (up < 0.5f) tint = blend(tint, 0xFFFFD27A, 1 - up * 2);
                gone = clamp((t - 68 - 5 * rnd(i, 9)) / 10); float lift = gone > 0 ? 1.2f * gone * gone : 0; if (lift > 0) shift(0, lift, 0);
                float run = after > 0 ? go * 17 + i : 0, wide = after > 0 ? 0.85f * span(t, hit, hit + 2, hit + 9, hit + 13) : 0, sword = 2.95f * up - 1.15f * span(t, hit + 1, hit + 6, hit + 13, hit + 17) + 0.12f * nod;
                pitch(-0.26f * span(t, hit, hit + 3, hit + 10, hit + 14)); knight(m, run, wide, sword, 0.35f + 0.5f * wide);
            }
            gone = 0;
        }
        // the ring of sunrise
        if (after > -1.5f && after < 36) {
            float ride = clamp(after / 13), go = ride * ride * (3 - 2 * ride) * 0.6f + 0.4f * ease(ride), q = clamp((after + 1.5f) / 14), r = mix(1.7f, 3.5f + 6.0f * go, smooth((after + 1.5f) / 4)), h = mix(5.0f, 1.45f, smooth((after - 3) / 7)) * smooth((after + 1.5f) / 1.8f) * (1 - 0.35f * smooth((after - 13) / 8) - 0.65f * smooth((after - 20) / 16)), on = 1 - 0.4f * smooth((after - 14) / 20);
            int n = m.some(11, 8); wall(m, 0, -0.05f, 0, n, r, h, 0.9f, t * 0.02f, WHITE, on); wall(m, 0, -0.05f, 0, n, Math.max(0.1f, r - 0.8f), h * 1.25f, 0.5f, 0.14f - t * 0.03f, 0xFFFFE6BC, on * 0.94f);
            float f = clamp(after / 10); if (f < 1) for (int i = 0, k = m.some(14, 8); i < k; i++) { float g = TAU * (i + 0.3f) / k, rr = r + 0.4f; puff(m, i, sin(g) * rr, 0.4f, cos(g) * rr, 0.8f + 0.9f * f, SAND, 1 - f); }
            if (after < 9) { float k = clamp(1 - after / 9), out = ease(clamp((after + 1.5f) / 4)); m.light(0, 1.6f, 0, 4.5f, SUN, 0.8f * k); m.halo(0, 2.6f, 0, 3, 7.5f, alpha(SUN, 0.7f * k)); for (int i = 0; i < 16; i++) { float g = TAU * i / 16, e = i % 2 == 0 ? 0.95f : 0.45f, l = (i % 2 == 0 ? 6.2f : 5.0f) * out * (0.6f + 0.4f * k), c = cos(e); tongue(m, RAY, sin(g) * 2.2f, 0.9f, cos(g) * 2.2f, sin(g) * c * l, sin(e) * l, cos(g) * c * l, 0.75f, smooth(k * 2.2f)); } }
        }
        if (after > 0) for (int i = 0, n = m.some(18, 6); i < n; i++) { float q = (t - 36 - 34 * rnd(i, 31)) / 18; if (q <= 0 || q >= 1) continue; float g = TAU * rnd(i, 32), r = 2 + 8 * rnd(i, 33); card(m, SHINE, sin(g) * r, 0.4f + 3.2f * q, cos(g) * r, 0.24f * sin(PI * q), 0.24f * sin(PI * q), t * 0.05f + i, WHITE, 1); }
    }

    // ================================================================== Solar Crown: two sun horses draw a chariot over the sky and let the crown down; under it every ally gets a small one
    private static final float[] FRIENDS = {2.9f, 1.0f, -2.7f, 1.7f, 1.5f, -2.8f, -2.9f, -1.7f};
    /** How many allies there are, and where the i-th stands (into {@link #P}); in a picture without a game the four of the pose file. */
    private static int friends(MagicMesh m) { return m.places < 0 ? 4 : Math.min(4, m.places); }
    private static void friend(MagicMesh m, int i) { boolean own = m.places >= 0; P[0] = own ? m.place[i * 3] : FRIENDS[i * 2]; P[1] = own ? m.place[i * 3 + 1] : 0; P[2] = own ? m.place[i * 3 + 2] : FRIENDS[i * 2 + 1]; }
    private static final float ARCH = 9.5f, PEAK = 8.0f, CX = 0.72f, CZ = 0.69f;
    /** The present frame stands on the road over the sky at the angle g (0 = above him), looking along it. */
    private static void road(float g) {
        float s = sin(g), c = cos(g), dx = c * ARCH, dy = -s * PEAK, l = (float) Math.sqrt(dx * dx + dy * dy); dx /= l; dy /= l;
        F[o] = CZ; F[o + 1] = 0; F[o + 2] = -CX; F[o + 3] = -dy * CX; F[o + 4] = dx; F[o + 5] = -dy * CZ; F[o + 6] = dx * CX; F[o + 7] = dy; F[o + 8] = dx * CZ; F[o + 9] = s * ARCH * CX; F[o + 10] = c * PEAK; F[o + 11] = s * ARCH * CZ;
    }
    private static void horse(MagicMesh m, float g) {
        Props.Model d = DawnKnightModels.HORSE; short[] a = DawnKnightModels.HORSE_AT; float beat = sin(g);
        push(); shift(0, 0.13f * beat, 0); pitch(0.09f * cos(g)); show(m, d, a, 0);
        push(); shift(0, 1.62f, 0.60f); pitch(-0.16f + 0.14f * cos(g + 0.5f)); show(m, d, a, 1); show(m, d, a, 2); pop();
        push(); shift(0, 1.66f, -0.86f); pitch(-0.25f + 0.2f * sin(g + 1)); yaw(0.2f * sin(g * 0.7f)); show(m, d, a, 7); pop();
        for (int k = 0; k < 4; k++) {                                            // a gallop: the hind legs together, then the forelegs one after the other
            boolean fore = k < 2; int s = k % 2 == 0 ? 1 : -1; float p = g + (fore ? 2.2f + 0.7f * (k % 2) : 0.5f * (k % 2)), swing = 0.85f * sin(p), fold = Math.max(0, cos(p));
            push(); shift((fore ? 0.17f : 0.18f) * s, fore ? 1.22f : 1.24f, fore ? 0.58f : -0.62f); pitch(swing + (fore ? 0.15f : -0.10f)); show(m, d, a, fore ? 3 : 5);
            shift(0, -0.60f, fore ? 0 : -0.10f); pitch(fore ? -0.25f - 1.35f * fold : -0.20f - 0.95f * fold); show(m, d, a, fore ? 4 : 6); pop();
        }
        pop();
    }
    private static void crown(MagicMesh m, float t) {
        if (t <= 0 || t >= 88) return;
        float hit = 28, g = Math.min(0.98f, -1.62f + 0.085f * (t - 1) + 0.10f * sin((t - 1) * 0.19f)), after = t - hit;
        // the road: a golden wheel track that lays itself ahead of the horses and dies behind them
        if (t < 46) {
            float lead = Math.min(0.92f, g + 0.62f), tail = Math.max(-1.40f, g - 1.9f);
            if (lead > tail) { for (int i = 0; i < 18; i++) { float k = i / 17f, a = mix(tail, lead, k), on = smooth(k * 4) * smooth((1 - k) * 6) * (1 - smooth((t - 29) / 9)); o = 0; road(a); spot(0, -0.06f, 0); pt(P[0], P[1], P[2], 1.18f, on); } band(m, TRACK, 2.3f, 0, WHITE, CZ, 0, -CX); }
        }
        if (t < 42) {
            at(0, 0, 0); road(g); size(1.18f * smooth((t - 0.5f) / 4)); gone = clamp((t - 28) / 7); float run = t * 0.92f;
            if (F[4] * F[4] + F[7] * F[7] + F[3] * F[3] > 1e-3f) {
                push(); shift(0, 0.05f * sin(run * 1.7f), -1.35f); show(m, DawnKnightModels.CHARIOT, DawnKnightModels.CHARIOT_AT, 0);
                for (int s = -1; s < 2; s += 2) { push(); shift(0.66f * s, 0.62f, 0); if (s < 0) size(-1, 1, 1); pitch(-t * 0.42f); show(m, DawnKnightModels.CHARIOT, DawnKnightModels.CHARIOT_AT, 1); pop(); }
                spot(0, 0.75f, -0.5f); pop(); float rx = P[0], ry = P[1], rz = P[2];
                for (int s = -1; s < 2; s += 2) { push(); shift(0.52f * s, 0, 1.55f + 0.08f * s); horse(m, run + 0.8f * s); pop(); }
                gone = 0;
                float low = smooth((t - 16) / 3) * (1 - smooth((t - 26) / 2.5f));      // two broad ribbons of light let the crown down
                if (low > 0) for (int s = -1; s < 2; s += 2) { float cy = crownY(t) + 1.1f; for (int i = 0; i < 7; i++) { float k = i / 6f; pt(mix(rx, 1.9f * s * CZ, k), mix(ry, cy, k) - 0.7f * sin(PI * k), mix(rz, -1.9f * s * CX, k), 0.16f + 0.05f * sin(k * 9 + t * 0.4f), low); } band(m, LIGHT, 1.6f, t * 0.06f, WHITE, 0, 0, 0); }
            }
            gone = 0;
        }
        // the crown
        if (t > 15) {
            float big = 2.35f * back((t - 15) / 7), y = crownY(t), end = clamp((t - 74) / 13), turn = 0.25f + t * 0.021f; at(0, y + 1.6f * end * end, 0); yaw(turn); roll(0.05f * sin(t * 0.13f)); size(big); gone = end;
            show(m, DawnKnightModels.CROWN, DawnKnightModels.CROWN_AT, 0); gone = 0;
            if (after > -1) {
                float open = smooth((after + 1) / 3), burn = 1 - smooth((after - 6) / 9);
                if (burn > 0) for (int i = 0, n = m.some(18, 10); i < n; i++) { float a = TAU * i / n + 0.1f, e = i % 3 == 0 ? 0.62f : i % 3 == 1 ? 0.10f : -0.34f, l = (3.6f + 1.2f * rnd(i, 5)) * open * (0.7f + 0.3f * burn), c = cos(e) * l; float r = 2.5f; tongue(m, RAY, sin(a) * r, y + 0.7f, cos(a) * r, sin(a) * c, sin(e) * l, cos(a) * c, (i % 3 == 0 ? 0.62f : 0.42f) * open, burn); }
                if (after < 14) m.halo(0, y + 1.2f, 0, 3, 6.5f, alpha(SUN, 0.75f * smooth(after + 1) * (1 - after / 14)));
            }
        }
        // the small ones, each let down on its own ray
        for (int i = 0, n = friends(m); i < n && after > -2; i++) {
            friend(m, i); float fx = P[0], fy = P[1], fz = P[2], q = clamp((after + 2 - 1.4f * i) / 9), fall = q * q * (3 - 2 * q), end = clamp((t - 70 - 2 * i) / 11), y = fy + mix(4.6f, 2.12f, fall) + 0.05f * sin(t * 0.16f + i) + 0.8f * end * end; if (q <= 0) continue;
            at(fx, y, fz); yaw(-t * 0.045f + i); size(0.44f * back(q * 2.2f)); gone = end; show(m, DawnKnightModels.CROWN, DawnKnightModels.CROWN_AT, 1); gone = 0;
        }
        // the mantle: a fringe of warm light slips from the rim of the crown; the light stays under it, on everybody and on the ground
        if (after > 0) {
            float q = clamp((after - 1) / 11), down = q * q * (3 - 2 * q), stay = smooth((after - 1) / 7) * (1 - smooth((t - 70) / 14)), y = crownY(t);
            if (q > 0 && q < 1) wall(m, 0, mix(y + 0.1f, 2.7f, down), 0, m.some(6, 5), 2.45f + 1.9f * down, -1.5f, 0.35f, t * 0.02f, WHITE, smooth(q * 6) * (1 - smooth((q - 0.6f) / 0.4f)));
            m.sign(SOFT, false, 0, 0.04f, 0, 0, 1, 0, 7.5f, 0, alpha(0xFFFFC24A, 0.72f * stay));
            for (int i = 0, n = m.some(12, 6); i < n; i++) { float k = (i + 0.5f) / n, a = i * 2.4f + t * 0.03f; m.sprite(SOFT, false, sin(a) * 1.7f * k, y * (1 - k), cos(a) * 1.7f * k, 1.7f + 1.7f * k, 0, alpha(0xFFFFCB5C, 0.17f * stay)); }
        }
        if (after > 4) for (int i = 0, n = m.some(16, 6); i < n; i++) { float q = frac(t * 0.022f + rnd(i, 41)), a = TAU * rnd(i, 42), r = 0.8f + 4.4f * rnd(i, 43), on = smooth((after - 4) / 6) * (1 - smooth((t - 72) / 10)), b = 0.20f * sin(PI * q) * on; card(m, SHINE, sin(a) * r, 4.2f * (1 - q), cos(a) * r, b, b, i, WHITE, 1); }
    }
    private static float crownY(float t) { float q = clamp((t - 17) / 11), y = mix(6.9f, 4.25f, q * q * (0.3f + 0.7f * q)); return y + 0.35f * sin(PI * clamp((t - 28) / 6)) * (1 - clamp((t - 28) / 9)) + 0.07f * sin(t * 0.12f) * smooth((t - 34) / 6); }

    /** Where the foe of an attack on one spot stands, into {@link #P}. */
    private static void foe(MagicMesh m, float z) { boolean own = m.places > 0; P[0] = own ? m.place[0] : 0; P[1] = own ? m.place[1] : 0; P[2] = own ? m.place[2] : z; }
    /** Big splinters of light that fly from a place and fall. */
    private static void splinters(MagicMesh m, int seed, float x, float y, float z, float t, float life, int n, float speed, float size) {
        if (t <= 0 || t >= life) return; n = m.some(n, n / 2);
        for (int i = 0; i < n; i++) {
            float a = TAU * (i + rnd(i, seed)) / n, e = 0.15f + 0.85f * rnd(i, seed + 1), v = speed * (0.6f + 0.7f * rnd(i, seed + 2)) * (1 - 0.35f * t / life) * t, d = v * cos(e), px = x + sin(a) * d, py = y + v * sin(e) * 1.1f - 0.022f * t * t, pz = z + cos(a) * d, k = 1 - smooth((t / life - 0.55f) / 0.45f), l = size * (0.7f + 0.6f * rnd(i, seed + 3)) * k;
            if (py < 0.1f) py = 0.1f; float up = sin(e) * 1.1f - 0.044f * t / speed; tongue(m, SPLINTER, px, py, pz, sin(a) * cos(e) * l, up * l, cos(a) * cos(e) * l, 0.26f * l, k > 0 ? 1 : 0);
        }
    }
    /** A crown of petals of light that opens round a place; k = 0 shut .. 1 wide open. */
    private static void petals(MagicMesh m, float x, float y, float z, int n, float r, float h, float half, float k, float turn, float on) {
        if (on <= 0.03f || k <= 0.02f) return;
        for (int i = 0; i < n; i++) { float a = turn + TAU * i / n, l = h * (0.82f + 0.36f * rnd(i, 13)), lean = (0.25f + 0.95f * k) * l * 0.8f; tongue(m, PETAL, x + sin(a) * r, y, z + cos(a) * r, sin(a) * lean, l * (1.12f - 0.42f * k), cos(a) * lean, half, on); }
    }

    // ================================================================== Daybreak Cleave: the light waits low, the grass throws long shadows down the line; a crescent as high as a house tears the night open
    private static void cleave(MagicMesh m, float t) {
        if (t <= 0 || t >= 44) return;
        float hit = 13, after = t - hit;
        if (t < 18) {                                                             // long morning shadows of the grass
            float grow = smooth(t / 10), on = smooth(t / 5) * (1 - smooth((t - 14) / 4));
            m.sign(SOFT, false, -0.9f, 0.05f, -0.8f, 0, 1, 0, 1.0f + 1.9f * grow, 0, alpha(0xFFFFB437, 0.85f * on));
            for (int i = 0, n = m.some(15, 9); i < n; i++) { float x = (rnd(i, 3) - 0.5f) * 4.6f, z = 0.6f + 6 * rnd(i, 4), l = (1.6f + 2.6f * rnd(i, 5)) * grow, dx = 0.22f * (x + 0.9f) * l * 0.35f; for (int k = 0; k < 4; k++) { float q = k / 3f; pt(x + dx * q, 0.05f + 0.002f * i, z + l * q, (0.27f - 0.20f * q) * (0.4f + 0.6f * grow), on * 0.9f); } band(m, NIGHT, 3, 0, WHITE, 1, 0, 0); }
            for (int i = 0; i < 5; i++) { float q = frac(t * 0.09f + i * 0.2f), a = i * 2.4f; tongue(m, i, -0.95f + sin(a) * 0.35f, 0.02f, -0.95f + cos(a) * 0.35f, sin(a) * 0.35f, 0.35f + 0.95f * grow * (0.6f + 0.4f * sin(q * TAU)), cos(a) * 0.35f, 0.20f + 0.12f * grow, on * grow); }
        }
        if (t < 10.5f) return;
        float go = clamp((t - 11) / 13), z = 1.0f + 9.6f * (0.55f * go + 0.45f * ease(go)), rise = back((t - 10.5f) / 4), end = clamp((t - 25) / 11);
        // the night peels off to both sides: it is thrown up beside the furrow, bends over outward and rolls itself in like a thick shaving
        for (int s = -1; s < 2; s += 2) for (int c = 0, n = m.some(9, 6); c < n; c++) {
            float z0 = 1.0f + 9.2f * c / n, open = clamp((z - z0 + 0.5f) / 3.0f), fade = clamp((t - 21 - 1.1f * c) / 9); if (open <= 0 || fade >= 1) continue;
            float o = smooth(open), size = (0.62f + 0.30f * rnd(c, 8 + s)) * (0.35f + 0.65f * o) * (1 - 0.45f * fade) * (1.25f - 0.75f * smooth((z - z0 - 1) / 8)), g = 0.12f, x = 0.42f + 0.35f * o + 0.8f * fade, y = -0.35f - 0.8f * fade * fade, len = 0.46f * size;
            for (int k = 0; k < 15; k++) { float q = k / 14f; pt(s * x, y, z0 + 0.35f * q * s * (rnd(c, 4) - 0.5f) + 0.25f * q, (1.22f + 0.12f * sin(k * 0.9f + c)) * (1 - 0.18f * q * q), 1 - fade); g += (0.10f + 0.46f * q) * o; x += sin(g) * len * (1 - 0.42f * q); y += cos(g) * len * (1 - 0.42f * q); }
            band(m, NIGHT, 2.2f, 0.17f * c, blend(0xFFFFFFFF, 0xFFC8D0FF, 0.5f * rnd(c, 2)), 0.10f * s, 0, 1);
        }
        // the furrow of day behind it
        float dawn = 1 - smooth((t - 27) / 13); if (dawn > 0) { for (int k = 0; k < 9; k++) { float q = k / 8f; pt(0.10f * sin(k * 1.9f), 0.07f, mix(0.6f, z, q), (0.55f - 0.25f * q) * dawn, dawn); } band(m, LIGHT, 2.2f, -t * 0.04f, WHITE, 1, 0, 0); }
        // the crescent
        if (end < 1) {
            at(0, -0.35f + 0.10f * sin(t * 1.1f), z); pitch(-0.20f + 0.34f * smooth((t - 11) / 4) - 0.10f * go); size(1.35f * rise, 1.06f * rise, 1.12f * rise); gone = end; show(m, DawnKnightModels.CRESCENT, DawnKnightModels.CRESCENT_AT, 0); gone = 0;
            float bow = smooth((t - 11) / 2) * (1 - smooth((t - 25) / 5));         // light and earth thrown aside like water from a bow
            for (int i = 0; i < 10; i++) { int s = i % 2 == 0 ? 1 : -1; float q = frac(t * 0.16f + i * 0.2f), l = (1.5f + 1.3f * rnd(i, 6)) * sin(PI * clamp(0.18f + 0.8f * q)); tongue(m, i, s * (0.15f + 0.9f * q), 0, z + 0.5f - 1.9f * q, s * 1.0f * l * 0.7f, l * 0.85f, -0.35f * l, 0.42f * (1 - 0.4f * q), bow); }
            for (int i = 0, n = m.some(8, 4); i < n; i++) { float q = frac(t * 0.10f + rnd(i, 9)); int s = i % 2 == 0 ? 1 : -1; puff(m, i, s * (0.4f + 1.5f * q), 0.3f + 0.8f * q, z - 0.3f - 2.4f * q, 0.45f + 0.8f * q, SAND, bow * (1 - q)); }
            if (after > -1 && after < 8) m.light(0, 2.6f, z, 4.2f, SUN, 0.55f * (1 - after / 8));
        }
        if (t > 22) for (int i = 0, n = m.some(14, 6); i < n; i++) { float q = (t - 22 - 8 * rnd(i, 31)) / 13; if (q <= 0 || q >= 1) continue; float b = 0.20f * sin(PI * q); card(m, SHINE, (rnd(i, 33) - 0.5f) * 2.4f, 0.4f + 2.6f * q + rnd(i, 35), 1 + 9 * rnd(i, 34), b, b, i, WHITE, 1); }
    }

    // ================================================================== Wingbeat Charge: a sun lion of beaten gold rams the way; two furrows of light behind the wing tips
    private static void charge(MagicMesh m, float t) {
        if (t <= 0 || t >= 36) return;
        float way = 9 * ease(clamp((t - 6) / 9)), end = clamp((t - 22) / 11);
        if (t < 9) for (int i = 0, n = m.some(22, 10); i < n; i++) {              // golden dust gathers under the wings and runs forward into the lion
            int s = i % 2 == 0 ? 1 : -1; float q = clamp((t - 3.2f * rnd(i, 2)) / 5.2f), k = q * q, a = i * 2.4f, x = mix(s * (0.7f + 1.1f * rnd(i, 3)), 0.2f + 0.7f * sin(a), k), y = mix(0.4f + 1.3f * rnd(i, 4), 1.9f + 0.7f * cos(a), k), z = mix(-0.7f - 0.9f * rnd(i, 5), 2.1f, k), b = 0.34f * sin(PI * clamp(q * 0.9f + 0.05f));
            if (i % 3 == 0) card(m, SHINE, x, y, z, b, b, t * 0.2f + i, WHITE, 1); else puff(m, i, x, y, z, b * 1.5f, 0xFFFFC95A, 1.15f * smooth(q * 4) * (1 - 0.4f * k));
        }
        if (way > 0.05f) for (int s = -1; s < 2; s += 2) {                        // the furrows
            float on = 1 - smooth((t - 21) / 13); for (int k = 0; k < 11; k++) { float q = k / 10f; pt(s * (1.55f + 0.12f * sin(q * 5 + s)), 0.08f + 0.55f * sin(PI * q) * (1 - smooth((t - 14) / 10)), -way * (1 - q) - 0.3f, (0.34f + 0.42f * q) * smooth(q * 5) * (0.35f + 0.65f * on), on); } band(m, LIGHT, 2.4f, t * 0.06f, WHITE, 0.80f, -0.6f * s, 0);
for (int i = 0, n = m.some(6, 3); i < n; i++) { float q = (i + 0.5f) / n, p = clamp((t - 7 - 8 * (1 - q) * 0 - 6 * q) / 8); puff(m, i, s * (1.6f + 0.4f * p), 0.2f + 0.8f * p, -way * (1 - q), 0.4f + 0.7f * p, SAND, sin(PI * p)); }
        }
        if (t > 3.5f && end < 1) {
            float form = back((t - 3.5f) / 5), snap = 0.62f * smooth((t - 5) / 3) * (1 - 0.75f * span(t, 10, 11.2f, 13, 15)), hop = 0.12f * sin(t * 1.25f) * (1 - end), z = 2.05f + 0.25f * smooth((t - 7) / 2) + 2.2f * end * end;
            at(0.18f, 2.0f + hop, z); size(1.28f * form); pitch(-0.10f + 0.10f * sin(t * 1.25f + 0.8f)); yaw(0.05f * sin(t * 0.6f)); gone = Math.max(end, 1 - clamp((t - 3.5f) / 4)) * 0.999f; if (gone > 0.985f) gone = 1;
            Props.Model d = DawnKnightModels.LION; short[] a = DawnKnightModels.LION_AT; show(m, d, a, 0);
            push(); shift(0, -0.24f, 0.20f); pitch(-snap); show(m, d, a, 1); pop();
            float blow = smooth((t - 6) / 3); push(); shift(0, 0, -0.06f * blow); roll(0.07f * sin(t * 0.9f)); size(1 + 0.05f * sin(t * 1.3f)); show(m, d, a, 2); pop();
            push(); shift(0, 0, -0.16f * blow); roll(-0.09f * sin(t * 0.8f + 1)); size(1 + 0.08f * sin(t * 1.1f + 2), 1 + 0.08f * sin(t * 1.1f + 2), 1 + 0.6f * blow); show(m, d, a, 3); pop(); gone = 0;
            float on = blow * (1 - smooth((t - 17) / 6));                         // flames of the mane trail past him, light parts before the mouth
            for (int i = 0; i < 9; i++) { float g = TAU * i / 9 + 0.2f, q = frac(t * 0.13f + rnd(i, 14)), l = 2.0f * (1 - 0.4f * q), r = 1.75f + 0.35f * q; if (cos(g) < -0.75f) continue; tongue(m, i, 0.18f + sin(g) * r, 2.05f + cos(g) * r, z - 0.4f - 1.3f * q, sin(g) * 0.35f, cos(g) * 0.35f, -l, 0.36f * sin(PI * clamp(0.2f + 0.75f * q)), on); }
            float ram = (t - 8) / 9; if (ram > 0 && ram < 1) { for (int i = 0; i < 8; i++) { float g = TAU * i / 8 + 0.3f, l = (1.9f + 0.9f * (i % 2)) * ease(ram * 2.5f) * (1 - 0.4f * ram), r = 1.7f + 0.7f * ram; tongue(m, RAY, 0.18f + sin(g) * r, 1.9f + cos(g) * r, z + 1.0f - 0.8f * ram, sin(g) * l, cos(g) * l, -0.75f * l, 0.38f, 1 - smooth((ram - 0.15f) / 0.45f)); } m.light(0.2f, 1.9f, z + 1, 2.6f, SUN, 0.6f * (1 - ram)); }
            for (int i = 0, n = m.some(8, 4); i < n; i++) { float q = frac(t * 0.12f + rnd(i, 15)); if (i == 0) splinters(m, 151, 0.18f, 1.2f, z + 2.2f, t - 8, 14, 12, 0.34f, 0.9f); puff(m, i, (rnd(i, 16) - 0.5f) * 2.6f, 0.25f + 0.6f * q, z - 0.6f - 3 * q, 0.4f + 0.7f * q, SAND, on * (1 - q)); }
        }
    }

    // ================================================================== Sunlance Volley: three jousting lances slide out from behind the halo and ride at the foes
    private static final float[] AIM = {-4.5f, 8.0f, 0, 9.0f, 4.2f, 7.4f};
    private static void lances(MagicMesh m, float t) {
        if (t <= 0 || t >= 48) return;
        int own = m.places > 0 ? m.foes() : 0;
        for (int i = 0; i < 3; i++) {
            float born = 2.0f + 3 * i, hit = 16 + 4 * i, side = i == 0 ? -1 : i == 1 ? 0 : 1, tx, ty, tz;
            if (own > 0) { int k = i % own; tx = m.place[k * 3]; ty = m.place[k * 3 + 1] + 1.2f; tz = m.place[k * 3 + 2]; } else { tx = AIM[i * 2]; ty = 1.2f; tz = AIM[i * 2 + 1]; }
            float bend = own > 0 && own < 3 ? 1.9f * side : 0.5f * side;           // a lone foe is met from three sides
            if (t > born && t < hit + 1.2f) {
                float out = smooth((t - born) / 5), q = clamp((t - hit + 7) / 7), k = q * q * (0.45f + 0.55f * q), hx = side * 1.75f, hy = 3.0f + (side == 0 ? 0.75f : 0), hz = -0.55f, sx = hx * out, sy = mix(2.05f, hy, out), sz = hz + 0.55f * out - 0.5f * span(t, hit - 9.5f, hit - 7, hit - 7, hit - 5);
                float beat = Math.abs(sin((t - hit) * 1.15f)) * 0.22f * smooth(q * 4) * (1 - smooth((q - 0.8f) * 5)), x = mix(sx, tx, k) + bend * 1.5f * sin(PI * k), y = mix(sy, ty, smooth(k * 1.25f)) + beat, z = mix(sz, tz, k);
                float x2 = tx - x + bend * 2.6f * cos(PI * k) * (1 - k), y2 = ty - y - 0.2f, z2 = tz - z, l = Math.max(0.6f, len(x2, y2, z2)), yaw = (float) Math.atan2(x2, z2), lift = y2 / l; if (l <= 0.61f) { yaw = side * 0.2f; lift = 0; }
                float level = smooth((t - hit + 10) / 4);
                at(x, y, z); yaw(mix(side * 1.15f, yaw, level)); pitch(mix(0.75f, lift, level)); shift(0, 0, -2.4f * smooth(q * 1.6f) + 0.5f * (1 - out)); size(1.12f * smooth((t - born) / 3)); gone = clamp((t - hit) / 1.2f); roll(t * 0.05f * side);
                show(m, DawnKnightModels.LANCE, DawnKnightModels.LANCE_AT, 0); push(); shift(0, -0.08f, 2.35f); yaw(0.35f * sin(t * 0.9f + i)); show(m, DawnKnightModels.LANCE, DawnKnightModels.LANCE_AT, 1); pop();
                if (q > 0.02f && q < 1) {                                          // the invisible horse: light that streams back and dust from its hooves
                    float vx = F[o + 6], vy = F[o + 7], vz = F[o + 8]; for (int s = -1; s < 2; s += 2) { for (int p = 0; p < 6; p++) { float b = p / 5f; pt(x + vx * (-1.4f - 3.4f * b * smooth(q * 2)) + vz * 0.30f * s * (1 - b), y - 0.05f + 0.10f * sin(p + t) - vy * 3 * b, z + vz * (-1.4f - 3.4f * b * smooth(q * 2)) - vx * 0.30f * s * (1 - b), 0.26f * (1 - b), 1 - b * 0.6f); } band(m, LIGHT, 1.8f, t * 0.1f, WHITE, 0, 0, 0); }
                }
                gone = 0;
            }
            float ride = t - hit + 6; if (ride > 0 && ride < 17) for (int p = 0, n = m.some(6, 4); p < n; p++) { float a = ride - p * 1.0f; if (a <= 0 || a > 10) continue; float k = clamp((p + 1f) / 7), kk = k * k * (0.45f + 0.55f * k), q = a / 10; puff(m, p, mix(side * 1.75f, tx, kk) + bend * 1.5f * sin(PI * kk) + (p % 2 - 0.5f) * 0.7f, 0.2f + 0.7f * q, mix(0, tz, kk) - 1.4f, 0.35f + 0.85f * q, SAND, 1.1f * (1 - q)); }
            float after = t - hit;
            if (after > 0 && after < 20) {
                float q = after / 9; if (q < 1) { for (int p = 0; p < 9; p++) { float a = TAU * p / 9 + i, e = p % 2 == 0 ? 0.25f : 0.95f, l = (1.7f + 0.7f * rnd(p, i)) * ease(q * 1.8f), c = cos(e) * l; tongue(m, RAY, tx + sin(a) * 0.25f, ty, tz + cos(a) * 0.25f, sin(a) * c, sin(e) * l, cos(a) * c, 0.36f * (1 - 0.6f * q), 1 - smooth((q - 0.4f) / 0.6f)); } m.light(tx, ty, tz, 2.4f, SUN, 0.7f * (1 - q)); }
                splinters(m, 40 + i * 7, tx, ty, tz, after, 19, 11, 0.36f, 1.15f);
            }
        }
    }

    // ================================================================== Radiant Smite: the cloud with the gold lining opens, a column of the sun comes down and stamps the spot
    private static void smite(MagicMesh m, float t) {
        if (t <= 0 || t >= 50) return;
        m.hold(8); float hit = 19, after = t - hit, z = 8, open = smooth((t - 9) / 6), cloud = smooth(t / 7) * (1 - smooth((t - 27) / 13)), top = 9.2f;
        if (t < hit + 1) m.sign(SOFT, false, 0, 0.04f, z, 0, 1, 0, 1.5f + 2.6f * smooth(t / 14), 0, alpha(0xFFFFB63C, 0.75f * smooth((t - 6) / 10)));
        for (int i = 0, n = m.some(17, 10); i < n && cloud > 0; i++) {             // white heaps, blue below, gold where the light comes through
            float a = TAU * i / n + 0.4f * rnd(i, 2), r = (i % 3 == 0 ? 1.0f : 2.1f) + 1.5f * open + 0.25f * sin(t * 0.08f + i), x = sin(a) * r, zz = z + cos(a) * r * 0.9f, y = top + 0.55f * rnd(i, 3), h = (1.15f + 0.6f * rnd(i, 4)) * (0.4f + 0.6f * cloud);
            m.sprite(CLOUD, false, x * 0.94f, y - 0.42f, z + (zz - z) * 0.94f, h * 0.98f, i, alpha(0xFFF4A52A, 0.95f * cloud * smooth((t - 5) / 5))); m.sprite(CLOUD, false, x * 1.05f, y + 0.12f, z + (zz - z) * 1.05f, h, i * 1.3f, alpha(i % 2 == 0 ? 0xFFFDFBF4 : 0xFFC9D2EA, 0.95f * cloud));
        }
if (open > 0 && after < 4) for (int i = 0, n = m.some(16, 10); i < n; i++) { float q = (i + 0.5f) / n, on = clamp(open * 1.6f - 0.6f * q) * (1 - smooth(after / 4)), w = 1.0f + 1.1f * q; m.sprite(SOFT, false, 0, top * (1 - q), z, w * 1.45f, 0, alpha(0xFFFFB02E, 0.36f * on)); m.sprite(SOFT, false, 0, top * (1 - q), z, w * 0.80f, 0, alpha(0xFFFFE9A8, 0.36f * on)); }
        if (t > 11.5f && t < 47) {
            float f = clamp((t - 12) / 7), y = after < 0 ? mix(top + 0.4f, 0, f * f * f * 0.75f + 0.25f * f * f) : 0.12f * sin(after * 2.2f) * (1 - clamp(after / 4)), pop = smooth((t - 11.5f) / 2);
            Props.Model d = DawnKnightModels.COLUMN; short[] a = DawnKnightModels.COLUMN_AT;
            for (int k = 0; k < 4; k++) { float down = clamp((t - 27 - 3.6f * (3 - k)) / 7); if (down >= 1) continue; at(0, y - (after > 0 ? 0.10f : 0), z); yaw(0.26f); size(1.04f * pop, 0.96f * pop, 1.04f * pop); gone = down; show(m, d, a, k); float cy = y + (k == 3 ? 6.4f : k == 2 ? 4.3f : k == 1 ? 2.2f : 0.7f); gone = 0;
                if (down > 0) for (int i = 0; i < 4; i++) { float g = i * 1.6f + k, q = clamp(down * 1.2f - 0.1f * i); puff(m, i + k * 5, sin(g) * (1 + 1.1f * q), cy - 1.6f * q, z + cos(g) * (1 + 1.1f * q), 0.6f + 0.8f * q, 0xFFF6C65A, 1.1f * sin(PI * q)); } }
            if (after < 0) for (int i = 0; i < 9; i++) { float g = TAU * i / 9, l = 2.6f * f; tongue(m, i, sin(g) * 1.55f, y + 0.4f, z + cos(g) * 1.55f, sin(g) * 0.35f, l, cos(g) * 0.35f, 0.40f, f); }
        }
        if (after > -0.3f && after < 20) {
            float q = clamp((after + 0.3f) / 5), on = 1 - smooth((after - 6) / 10); petals(m, 0, -0.05f, z, 11, 1.5f + 0.9f * ease(q), 3.9f * ease(q) * (1 - 0.45f * smooth((after - 6) / 10)), 0.95f, 0.25f + 0.75f * smooth(after / 11), 0.1f, on);
            petals(m, 0, -0.05f, z, 9, 1.3f + 0.5f * q, 2.9f * ease(q * 1.2f) * (1 - 0.4f * smooth((after - 5) / 9)), 0.70f, 0.1f + 0.6f * smooth(after / 11), 0.45f, on);
            float f = clamp(after / 13); for (int i = 0, n = m.some(13, 7); i < n; i++) { float g = TAU * i / n, r = 1.8f + 3.0f * ease(f); puff(m, i, sin(g) * r, 0.35f + 0.4f * f, z + cos(g) * r, 0.7f + 0.9f * f, SAND, 1.1f * (1 - f)); }
            m.sign(SOFT, false, 0, 0.05f, z, 0, 1, 0, 4.6f, 0, alpha(0xFFFFB437, 0.8f * (1 - smooth((after - 8) / 12)))); if (after < 7) m.light(0, 1.6f, z, 4.4f, SUN, 0.6f * (1 - after / 7));
            splinters(m, 71, 0, 0.6f, z, after, 17, 12, 0.42f, 0.9f);
        }
    }

    // ================================================================== Solar Flare: the halo folds shut to a dark disc, silence; it opens like the iris of a camera and eight arms of the sun leap out
    private static final float[] SHADES = {0.5f, 5.2f, 4.4f, -1.4f, -3.9f, 2.8f, -1.8f, -4.6f};
    private static void flare(MagicMesh m, float t) {
        if (t <= 0 || t >= 46) return;
        float hit = 14, after = t - hit, dark = smooth(t / 8) * (1 - smooth((t - 13.4f) / 1.6f)), shut = smooth((t - 1) / 7), open = back((t - 12.6f) / 3.4f), end = clamp((t - 30) / 11), cy = 4.05f + 0.06f * sin(t * 0.2f) - 1.1f * (1 - smooth(t / 5));
        m.sign(SOFT, false, 0, 0.03f, 0, 0, 1, 0, 5 + 8 * dark, 0, alpha(0xFF101C58, 0.86f * dark));
        if (dark > 0.02f) for (int i = 0; i < 9; i++) { float a = TAU * i / 9 + 0.2f, l = (3.5f + 3.8f * rnd(i, 3)) * dark; for (int k = 0; k < 4; k++) { float q = k / 3f; pt(sin(a) * (0.8f + l * q), 0.06f, cos(a) * (0.8f + l * q), 0.62f * (1 - 0.8f * q), dark); } band(m, NIGHT, 3, 0, WHITE, cos(a), 0, -sin(a)); }
        if (end < 1) {
            float ex = m.eye(0), ez = m.eye(2), face = (float) Math.atan2(ex, ez), s = 1.62f * back((t - 0.5f) / 6);  // it always looks at you, on purpose: an eye
            at(0, cy, -0.35f); yaw(face); size(s); gone = end; bright = 1 - 0.45f * smooth(t / 8) * (1 - smooth((t - 12.4f) / 1.4f)); show(m, DawnKnightModels.IRIS, DawnKnightModels.IRIS_AT, 1);
            if (after > -1.4f) { float lit = smooth((after + 1.4f) / 2) * (1 - end); float r = 0.96f * lit * (1 + 0.04f * sin(t * 1.4f)); int c = (int) (248 * lit) << 24 | 0xFFFFFF; for (int k = 0; k < 4; k++) { float A = k % 2 == 0 ? -r : r, B = k < 2 ? -r : r, g = t * 0.03f; spot(A * cos(g) - B * sin(g), A * sin(g) + B * cos(g), 0.012f); m.node(P[0], P[1], P[2], u(CORE_SUN, k % 2), v(CORE_SUN, k / 2), c); } m.net(KIT, false, 2); }
            for (int i = 0; i < 8; i++) { push(); roll(-TAU * i / 8 + 0.5f * (1 - shut) + 0.35f * open); shift(0, 1, 0.03f + 0.012f * (i % 2)); roll(-1.9f * (1 - shut) - 2.05f * open); shift(0, -1, 0); tint = blend(WHITE, 0xFF303A78, smooth(t / 8) * (1 - smooth((t - 12.4f) / 1.4f))); show(m, DawnKnightModels.IRIS, DawnKnightModels.IRIS_AT, 0); pop(); }
            gone = 0; bright = 1; tint = WHITE;
            if (after > -1.2f && after < 12) { float q = (after + 1.2f) / 13; for (int i = 0; i < 12; i++) { float a = TAU * i / 12, l = (1.6f + 1.0f * (i % 2)) * ease(q * 2) * (1 - 0.3f * q); at(0, cy, -0.35f); yaw(face); spot(sin(a) * 1.75f, cos(a) * 1.75f, -0.05f); float x = P[0], y = P[1], z = P[2]; spot(sin(a) * (1.75f + l), cos(a) * (1.75f + l), -0.05f); tongue(m, RAY, x, y, z, P[0] - x, P[1] - y, P[2] - z, 0.42f, 1 - smooth((q - 0.45f) / 0.55f)); } m.halo(0, cy, -0.35f, 2, 5, alpha(SUN, 0.6f * (1 - q))); }
        }
        // the eight arms of the sun: great flames that leap out of the light round him, bend over like a real flare and fall back into it
        if (after > -1.7f && after < 25) for (int i = 0; i < 8; i++) for (int two = 0; two < 2; two++) {
            float d = 0.19f * (i * 3 % 8) + 1.2f * two, q = clamp((after + 1.7f - d) / 6), back = smooth((after - 4 - d) / 11), k1 = ease(q) * (1 - 0.85f * back); if (q <= 0 || back >= 1) continue;
            float a = TAU * (i + 0.35f * rnd(i, 5) + 0.42f * two) / 8 + 0.15f, reach = (two == 0 ? 6.4f + 2.4f * rnd(i, 6) : 3.2f) * k1, high = (two == 0 ? 3.0f + 2.6f * rnd(i, 7) : 1.9f) * k1, twist = (i % 2 == 0 ? 0.55f : -0.55f) * (1 + 1.1f * back) + 0.10f * sin(t * 0.3f + i), wide = (two == 0 ? 1.42f : 0.85f) * (0.55f + 0.45f * k1), droop = 1.05f + 0.35f * smooth((after - 1 - d) / 9);
            for (int k = 0; k < 11; k++) { float u = k / 10f, g = a + twist * u * u, r = (two == 0 ? 1.7f : 2.3f) + reach * (u * 0.65f + 0.35f * u * u); pt(sin(g) * r, Math.max(0.05f, -0.1f + high * (2.6f * u - droop * u * u * 1.25f) + 0.22f * u * sin(u * 8 - t * 0.7f + i)), cos(g) * r, wide * (0.86f + 0.24f * sin(u * 11 - t * 0.8f + i * 2)), 1 - 0.75f * back); }
            flame(m, i % 2 == 0 ? TONGUE0 : TONGUE1, two == 0 ? WHITE : 0xFFFFE6BC);
        }
        if (after > 0 && after < 13) { float q = after / 13; wall(m, 0, -0.05f, 0, m.some(9, 7), 1.6f + 8.2f * ease(q), 1.7f * smooth(after) * (1 - 0.6f * q), 0.6f, 0.3f, WHITE, 1 - smooth((q - 0.45f) / 0.55f)); }
        if (after > 0 && after < 24) { int n = m.places >= 0 ? m.places : 4; float on = smooth(after / 2) * (1 - smooth((after - 12) / 12)); for (int i = 0; i < n; i++) { float x = m.places >= 0 ? m.place[i * 3] : SHADES[i * 2], y = m.places >= 0 ? m.place[i * 3 + 1] : 0, z = m.places >= 0 ? m.place[i * 3 + 2] : SHADES[i * 2 + 1], l = Math.max(0.3f, len(x, 0, z)); for (int k = 0; k < 5; k++) { float q = k / 4f, r = 5.2f * q * on; pt(x + x / l * r, y + 0.07f, z + z / l * r, 0.40f + 0.35f * q, on * (1 - 0.35f * q)); } band(m, NIGHT, 3, 0, WHITE, z / l, 0, -x / l); } }
    }

    // ================================================================== Rally of Dawn: the herald rooster on its standard crows and the long banner unrolls over the allies
    private static void rally(MagicMesh m, float t) {
        if (t <= 0 || t >= 66) return;
        float hit = 20, after = t - hit, px = 0.15f, pz = -1.05f, end = clamp((t - 53) / 12), y = 4.75f * back(clamp((t - 5) / 12)) - 0.35f * span(t, hit - 4, hit - 1.5f, hit - 1, hit + 1), stay = smooth(after / 6) * (1 - smooth((t - 50) / 14));
        if (t > 4 && t < 20) for (int i = 0; i < 7; i++) { float q = clamp((t - 4.5f - i * 0.5f) / 9); puff(m, i, px + sin(i * 0.9f) * (0.3f + q), 0.15f + 0.5f * q, pz + cos(i * 0.9f) * (0.3f + q), 0.35f + 0.5f * q, SAND, sin(PI * q)); }
        m.sign(SOFT, false, 0, 0.04f, 0, 0, 1, 0, 7.0f, 0, alpha(0xFFFFB942, 0.62f * stay));
        if (t > 5) {
            Props.Model d = DawnKnightModels.ROOSTER; short[] a = DawnKnightModels.ROOSTER_AT; gone = 0;
            at(px, y - 5.6f, pz); size(1.25f, 5.6f, 1.25f); gone = end; show(m, d, a, 6);
            at(px, y, pz); yaw(0.62f); size(1.45f); gone = end; push(); size(0.72f); show(m, d, a, 5); pop();
            float crow = span(t, hit - 2, hit + 0.5f, hit + 13, hit + 18), draw = span(t, hit - 7, hit - 4, hit - 3, hit), breath = 0.02f * sin(t * 0.35f), flap = t < hit + 5 ? 0.75f * sin(t * 1.25f) * (1 - smooth((t - hit - 1) / 4)) : 0.22f * sin(t * 0.5f) * crow, spread = 0.55f + 0.45f * crow;
            size(1, 1 + breath, 1); push(); pitch(0.24f * crow - 0.12f * draw); show(m, d, a, 0);
            push(); shift(0, 1.18f, 0.30f); pitch(0.34f * crow - 0.45f * draw + 0.05f * sin(t * 0.8f) * crow); size(1, 1 + 0.12f * crow, 1); show(m, d, a, 1); shift(0, 0.80f, 0.34f); pitch(-0.62f * crow * (0.75f + 0.25f * sin(t * 1.7f))); show(m, d, a, 2); pop();
            for (int s = -1; s < 2; s += 2) { push(); if (s < 0) size(-1, 1, 1); shift(0.30f, 1.18f, 0.12f); yaw(-1.15f * (1 - spread)); roll(0.20f + flap + 0.40f * crow); show(m, d, a, 3); pop(); }
            push(); shift(0, 1.12f, -0.42f); pitch(-0.16f * crow + 0.06f * sin(t * 0.4f)); yaw(0.05f * sin(t * 0.33f)); show(m, d, a, 4); pop(); pop(); gone = 0;
            float burn = span(after, -1, 2, 8, 17); if (burn > 0.15f) for (int i = 0; i < 11; i++) { float g = -1.75f + 3.5f * i / 10, l = (2.6f + 0.9f * (i % 2)) * burn; m.facing(px, y + 1.5f, pz, see); float sx = see[3] * sin(g) + see[6] * cos(g), sy = see[4] * sin(g) + see[7] * cos(g), sz = see[5] * sin(g) + see[8] * cos(g), bx = px - see[0] * 0.9f, bz = pz - see[2] * 0.9f; tongue(m, RAY, bx + sx * 1.1f, y + 1.5f + sy * 1.1f, bz + sz * 1.1f, sx * l, sy * l, sz * l, 0.42f, smooth(burn * 2)); }
        }
        // the banner: hangs by its hem from the standard and runs out over the heads
        float roll = ease(clamp((t - 16) / 11)) * (1 - smooth((t - 51) / 10)); if (roll > 0.02f) {
            float long_ = 7.2f * roll, dx = 0.42f, dz = 0.91f, g = 0; int n = 20;
            for (int k = 0; k < n; k++) {
                float a = k / (float) n, b = (k + 1f) / n; for (int e = 0; e < 2; e++) { float q = e == 0 ? a : b, s = long_ * q, wv = 0.50f * smooth(q * 2) * sin(s * 1.25f - t * 0.34f), w2 = 0.34f * q * sin(s * 0.9f - t * 0.30f + 1), sag = -0.9f * q * q * (1 - roll) - 0.25f * q; float x = px + dx * s + dz * wv, z = pz - 0.1f + dz * s - dx * wv, top = y - 0.28f + sag + w2; int c = 248 << 24 | shadeOf(0.90f + 0.22f * cos(s * 1.25f - t * 0.34f)); m.node(x, top, z, (128 + 0.5f) / 256f, (0.5f + cloth(q)) / 256f, c); m.node(x + 0.10f * dz * wv, top - 2.15f, z, (128 + 47.5f) / 256f, (0.5f + cloth(q)) / 256f, c); }
                m.net(KIT, false, 2);
            }
        }
        for (int i = 0, n = friends(m); i < n && after > 0; i++) {               // courage: a small sun flares up over every head, sparks climb
            friend(m, i); float x = P[0], yy = P[1], z = P[2], q = (after - 1.5f * i) / 26; if (q <= 0 || q >= 1) continue; float b = 0.52f * back(q * 5) * (1 - smooth((q - 0.75f) / 0.25f)); card(m, MARK, x, yy + 2.55f + 0.5f * q, z, b, b, t * 0.04f, WHITE, 1);
        }
        if (after > 2) for (int i = 0, n = m.some(14, 6); i < n; i++) { float q = frac(t * 0.025f + rnd(i, 41)), a = TAU * rnd(i, 42), r = 0.8f + 4.4f * rnd(i, 43), b = 0.19f * sin(PI * q) * stay; card(m, SHINE, sin(a) * r, 0.2f + 3.6f * q, cos(a) * r, b, b, i, WHITE, 1); }
    }
    /** The row of the banner picture at a share of its length: the sun stays round however long the cloth is. */
    private static float cloth(float q) { return q < 0.35f ? q / 0.35f * 8 : q < 0.65f ? 8 + (q - 0.35f) / 0.30f * 40 : q < 0.95f ? 48 + (q - 0.65f) / 0.30f * 7 : 55 + (q - 0.95f) / 0.05f * 8; }
    private static int shadeOf(float k) { int c = Math.min(255, (int) (232 * k)); return c << 16 | c << 8 | c; }

    // ================================================================== Lightbringer's Verdict: the scales tip, the gavel falls once, the mark burns
    private static void verdict(MagicMesh m, float t) {
        if (t <= 0 || t >= 48) return;
        foe(m, 8); float x = P[0], y = P[1], z = P[2], hit = 17, after = t - hit, come = back(t / 8), leave = clamp((t - 25) / 11);
        Props.Model d = DawnKnightModels.VERDICT; short[] a = DawnKnightModels.VERDICT_AT;
        if (leave < 1) {                                                          // the scales, held by a hand out of a cloud
            float tip = 0.10f * sin(t * 0.9f) * (1 - smooth((t - 9) / 3)) + 0.42f * smooth((t - 9.5f) / 4) + 0.10f * sin((t - 13.5f) * 1.5f) * span(t, 13, 14, 15, 21), sy = y + 7.6f + 3.2f * (1 - come) + 1.6f * leave * leave;
            at(x, sy, z); yaw(0.95f + PI); size(1.12f); gone = leave; show(m, d, a, 6); push(); roll(-tip); show(m, d, a, 0); spot(1.70f, 0.02f, 0); float ax = P[0], ay = P[1], az = P[2]; spot(-1.70f, 0.02f, 0); pop();
            float bx = P[0], by = P[1], bz = P[2], sway = 0.10f * sin(t * 0.8f + 1);
            at(ax, ay, az); yaw(0.95f + PI); roll(sway); size(1.12f); gone = leave; show(m, d, a, 1); push(); shift(0, -0.32f, 0); size(1.25f); shift(0, 0.10f, 0); show(m, d, a, 3); pop();
            at(bx, by, bz); yaw(0.95f + PI); roll(-sway); size(1.12f); gone = leave; show(m, d, a, 1); push(); shift(0, 0.62f, 0); size(1.35f); show(m, d, a, 2); pop(); gone = 0;
            for (int i = 0; i < 9; i++) { float g = TAU * i / 9, on = smooth(t / 5) * (1 - leave); m.sprite(CLOUD, false, x + sin(g) * 0.75f, sy + 3.25f + 0.25f * (i % 2), z + cos(g) * 0.75f, 0.85f + 0.2f * (i % 3), i, alpha(i % 3 == 0 ? 0xFFFFD98A : 0xFFF6F3EC, 0.95f * on)); }
        }
        float grow = back((t - 3) / 6), out = clamp((t - 31) / 11);
        if (grow > 0 && out < 1) { at(x, y - 0.05f - 0.06f * span(after, 0, 0.5f, 1, 3), z); size(1.05f * grow); gone = out; show(m, d, a, 5); gone = 0; }
        float put = back((t - 4) / 6), away = clamp((t - 21.5f) / 8);               // the gavel, swung from his side by the other hand
        if (put > 0 && away < 1) {
            float up = 1.45f * smooth((t - 4) / 7) + 0.18f * smooth((t - 11) / 2.5f), f = clamp((t - 14) / 3), fall = after < 0 ? up * (1 - f * f * f) : 0.16f * sin(PI * clamp(after / 4)); fall += 1.0f * away * away;
            at(x, y + 1.55f, z - 3.35f); size(1.10f * put); push(); pitch(fall); gone = away; show(m, d, a, 4); shift(0, 0, 0.12f); pitch(-1.571f); size(0.86f); shift(0, -0.84f, 0); size(1, -1, 1); pop();
            push(); pitch(fall); shift(0, 0, 1.0f); pitch(PI / 2); shift(0, -0.86f, 0); show(m, d, a, 6); pop(); gone = 0;
            if (t > 14 && after < 1) { for (int k = 0; k < 9; k++) { float q = k / 8f, g = fall + 0.95f * q * smooth((t - 14) / 2) * (1 - smooth(after + 1)); pt(x, y + 1.55f + sin(g) * 3.4f, z - 3.35f + cos(g) * 3.4f, 0.75f * (1 - q), 1 - q * 0.6f); } band(m, LIGHT, 2, 0, WHITE, 1, 0, 0); }
        }
        if (after > -0.6f && after < 18) {
            float q = clamp((after + 0.6f) / 3), on = 1 - smooth((after - 5) / 9); for (int i = 0; i < 12; i++) { float g = TAU * i / 12 + 0.13f, l = (i % 2 == 0 ? 4.0f : 2.7f) * ease(q) * (1 - 0.35f * smooth((after - 5) / 9)), e = i % 2 == 0 ? 0.22f : 0.75f; tongue(m, RAY, x + sin(g) * 1.2f, y + 0.35f, z + cos(g) * 1.2f, sin(g) * cos(e) * l, sin(e) * l, cos(g) * cos(e) * l, 0.62f, on); } float f = clamp(after / 12);
            for (int i = 0, n = m.some(11, 6); i < n; i++) { float g = TAU * i / n, r = 1.6f + 2.2f * ease(f); puff(m, i, x + sin(g) * r, y + 0.3f + 0.4f * f, z + cos(g) * r, 0.55f + 0.7f * f, SAND, 1.1f * (1 - f)); } if (after < 6) m.light(x, y + 1, z, 3.4f, SUN, 0.6f * (1 - after / 6)); splinters(m, 91, x, y + 0.8f, z, after, 15, 9, 0.34f, 0.8f);
        }
        if (after > 3) {                                                          // the mark burns on over its head
            float on = back((after - 3) / 5), q = smooth((t - 41) / 6.5f), b = 0.88f * on * (1 - 0.6f * q) * (1 + 0.04f * sin(t * 0.9f)), my = y + 3.15f + 0.08f * sin(t * 0.2f); for (int i = 0; i < 7; i++) { float g = -1.35f + 2.7f * i / 6, l = (0.75f + 0.35f * sin(t * 0.7f + i * 2.1f)) * on * (1 - q); m.facing(x, my, z, see); float s = sin(g) * b * 0.72f, c = cos(g) * b * 0.72f; tongue(m, i, x + see[3] * s - see[0] * 0.1f, my + c, z + see[5] * s - see[2] * 0.1f, see[3] * s * 0.6f, l + 0.35f * c, see[5] * s * 0.6f, 0.30f * on, 1 - q); }
            card(m, MARK, x, my, z, b, b, 0.10f * sin(t * 0.12f), WHITE, 1 - q);
        }
    }

    // ================================================================== Morning Star Dive: a rope of gold into the sky, and down with a spiked star as big as a hut
    static float rise(float t) {
        if (t < 4) return -0.18f * smooth(t / 4); if (t < 13) { float q = 1 - (t - 4) / 9; return -0.18f + 10.2f * (1 - q * q * q); } if (t < 15) return 10.02f;
        if (t < 22) return 10.02f - 7.2f * (float) Math.pow((t - 15) / 7, 2.2); if (t < 31) return 2.82f; return 2.82f * (1 - smooth((t - 31) / 6));
    }
    private static void dive(MagicMesh m, float t) {
        if (t <= 0 || t >= 54) return;
        float hit = 22, after = t - hit, y = rise(t), way = 14 * smooth((t - 6) / 16);
        if (t < 7) for (int i = 0, n = m.some(12, 6); i < n; i++) { float a = TAU * i / n, q = clamp((t - 0.25f * (i % 4)) / 6), r = 2.1f * (1 - q * 0.75f); card(m, SHINE, sin(a) * r, 0.25f + 0.5f * q, cos(a) * r, 0.26f * sin(PI * q), 0.26f * sin(PI * q), i, WHITE, 1); }
        if (t > 4 && t < 20) {                                                    // the trail stands like a rope: three strands that wind once round each other
            float on = 1 - smooth((t - 15) / 6), top = t < 15 ? y : 10; for (int s = 0; s < 3; s++) { for (int k = 0; k < 12; k++) { float q = k / 11f, g = q * 5.2f + TAU * s / 3 + t * 0.03f, r = 0.24f * sin(PI * clamp(0.1f + q)) * (1 + 1.2f * (1 - on)); pt(sin(g) * r, 0.05f + (top - 0.1f) * q, -way * (1 - q * 0.62f) * (t < 13 ? 1 - q : 1 - 0.62f * q) + cos(g) * r, 0.24f * (1 - 0.35f * q) * (0.35f + 0.65f * on), on); } band(m, LIGHT, 2.4f, -t * 0.07f, s == 1 ? 0xFFFFE0A0 : WHITE, 0, 0, 0); }
            float f = clamp((t - 4) / 11); if (f < 1) for (int i = 0; i < 9; i++) { float g = TAU * i / 9, r = 0.6f + 2.2f * ease(f); puff(m, i, sin(g) * r, 0.25f + 0.4f * f, cos(g) * r - way, 0.5f + 0.7f * f, SAND, 1.1f * (1 - f)); }
        }
        if (t > 10 && t < 17) { float q = span(t, 10, 13, 14, 17), h = y + 1.1f; for (int i = 0; i < 8; i++) { m.facing(0, h, 0, see); float g = TAU * i / 8 + t * 0.05f, l = (i % 2 == 0 ? 2.7f : 1.5f) * q, sx = see[3] * sin(g) + see[6] * cos(g), sy = see[4] * sin(g) + see[7] * cos(g), sz = see[5] * sin(g) + see[8] * cos(g); tongue(m, RAY, sx * 0.7f - see[0], h + sy * 0.7f - see[1], sz * 0.7f - see[2], sx * l, sy * l, sz * l, 0.30f, q); } }
        float end = clamp((t - 30) / 9);
        if (t > 13 && end < 1) {
            float big = 1.85f * back((t - 13) / 5), by = Math.max(1.25f, y - 1.55f) + (after > 0 ? 0.10f * sin(after * 2) * (1 - clamp(after / 4)) : 0) - 0.35f * end, turn = t < hit ? t * 0.42f : hit * 0.42f + 0.05f * clamp(after);
            at(0, by, 0.1f); pitch(-0.35f); yaw(turn); size(big); gone = end; tint = after > 0 ? WHITE : WHITE; show(m, DawnKnightModels.STAR, DawnKnightModels.STAR_AT, 0); gone = 0;
            float fall = span(t, 15, 17, 21.5f, 24);                              // it burns through the air, its chain whips behind
            if (fall > 0) for (int i = 0; i < 14; i++) { float g = TAU * i / 14 + t * 0.1f, r = 1.75f + 0.25f * (i % 2), l = (2.6f + 1.6f * rnd(i, 4)) * fall * (0.8f + 0.2f * sin(t * 1.4f + i)); tongue(m, i, sin(g) * r, by - 0.75f + 0.5f * (i % 2), cos(g) * r, sin(g) * 0.7f, l, cos(g) * 0.7f - 0.4f * l, 0.60f, 1); }
            float slack = smooth(after / 7), show = smooth((t - 14) / 3) * (1 - end); if (show > 0.02f) { float x = 0, cy = by + 0.2f, z = -1.75f; for (int i = 0; i < 9; i++) { float q = i / 8f, g = mix(1.0f + 0.35f * sin(q * 5 + t * 0.6f), -0.55f + 1.5f * q * q, slack), side = 0.28f * sin(q * 6 + t * 0.35f * (1 - slack)); at(x, cy, z); yaw(side); pitch(-g); yaw(0); if (i % 2 == 1) spinY(); size(0.92f, 1.0f, 0.92f); push(); pitch(PI / 2); gone = end; show(m, DawnKnightModels.STAR, DawnKnightModels.STAR_AT, 1); pop(); cy += 0.66f * sin(g) * show; if (cy < 0.22f) cy = 0.22f; z -= 0.66f * cos(g) * show; x += side * 0.5f; } gone = 0; }
        }
        if (after > -0.4f && t < 53) {                                            // the ground stands up round it: slabs of earth in two rows, light between them
            float up = back((after + 0.4f) / 3.5f), sink = smooth((t - 36) / 14);
            for (int row = 0; row < 2; row++) for (int i = 0, n = row == 0 ? 11 : 14; i < n; i++) { float g = TAU * (i + 0.5f * row + 0.25f * rnd(i, 3 + row)) / n, r = (row == 0 ? 2.75f : 3.85f) + 0.35f * ease(after / 6), k = 0.85f + 0.4f * rnd(i, 5 + row); at(sin(g) * r, -0.15f - 2.3f * sink - 1.6f * (1 - up), cos(g) * r); yaw(g + 0.3f * (rnd(i, 9) - 0.5f)); pitch(-(row == 0 ? 0.30f : 0.62f) - 0.10f * rnd(i, 6)); size(1.62f * k, (row == 0 ? 1.25f : 0.95f) * k, 1.35f); show(m, DawnKnightModels.STAR, DawnKnightModels.STAR_AT, 2 + (i + row) % 2); }
            float on = 1 - smooth((after - 5) / 11); if (after < 16) { float w0 = ease((after + 0.4f) / 4); wall(m, 0, -0.1f, 0, m.some(7, 5), 2.1f + 0.9f * ease(after / 6), 4.6f * w0 * (1 - 0.6f * smooth((after - 3) / 12)), 1.5f, 0.2f, WHITE, on); wall(m, 0, -0.1f, 0, m.some(7, 5), 2.6f + 2.6f * ease(after / 9), 2.6f * w0 * (1 - 0.6f * smooth((after - 4) / 11)), 1.3f, 0.7f, 0xFFFFE6BC, on); m.light(0, 1.5f, 0, 5, SUN, 0.6f * (1 - clamp(after / 7))); splinters(m, 121, 0, 1, 0, after, 16, 14, 0.48f, 1.0f); }
            float f = clamp(after / 14); if (f < 1) for (int i = 0, n = m.some(16, 8); i < n; i++) { float g = TAU * i / n, r = 3.4f + 3.0f * ease(f); puff(m, i, sin(g) * r, 0.5f + 0.7f * f, cos(g) * r, 0.9f + 1.0f * f, i % 3 == 0 ? 0xFFB08A5A : SAND, 1.1f * (1 - f)); }
        }
    }
    private static void spinY() { spin(0, 6, 1.571f); }
}
