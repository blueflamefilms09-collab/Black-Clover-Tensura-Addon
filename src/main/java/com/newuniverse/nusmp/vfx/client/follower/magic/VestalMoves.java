package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * The ten attacks of the Phoenix Vestal: one phoenix and the things of a temple (bowl, paper, censer, silk, egg, lanterns, nest), really built ({@link VestalModels}, from Blender: docs/owner/art/follower_rework/phoenix_vestal/kit/make_kit.py),
 * and a quiet fire of tall soft tongues, gold inside and dark red at the edge. The poses are in phoenix_vestal/effects/*.py. Render thread only, nothing is allocated while drawing.
 */
final class VestalMoves {
    private VestalMoves() {}

    static final java.util.Set<String> MOVES = java.util.Set.of("vestal_house_call", "vestal_burnt_offerings", "vestal_temple_censer", "vestal_burning_sleeves", "vestal_lifted_by_the_shoulders", "vestal_eggshell", "vestal_sky_lanterns", "vestal_nest_of_a_thousand_years", "vestal_seven_tail_feathers", "vestal_ashes_sing_again");
    private static final int KIT = KIT_VESTAL, SIGN = SIGN_VESTAL;
    private static final int WHITE = 0xFFFFFAEC, PALE = 0xFFFFE9A8, GOLD = 0xFFFFC23C, AMBER = 0xFFFF9A20, VERMILION = 0xFFEE4A1C, RED = 0xFFB81E18, DARK = 0xFF6A1010, SOOT = 0xFF2A1818, ASH = 0xFF9A9290;
    private static final float TAU = 6.2832f, PI = 3.1416f;

    static boolean draw(String move, MagicMesh m, float t) {
        switch (move) {
            case "vestal_ashes_sing_again" -> ashes(m, t);
            case "vestal_house_call" -> houseCall(m, t);
            case "vestal_burnt_offerings" -> offerings(m, t);
            case "vestal_temple_censer" -> censer(m, t);
            case "vestal_burning_sleeves" -> sleeves(m, t);
            case "vestal_lifted_by_the_shoulders" -> lifted(m, t);
            case "vestal_eggshell" -> eggshell(m, t);
            case "vestal_sky_lanterns" -> lanterns(m, t);
            case "vestal_nest_of_a_thousand_years" -> nest(m, t);
            case "vestal_seven_tail_feathers" -> seven(m, t);
            default -> { return false; }
        }
        return true;
    }

    // ------------------------------------------------------------------ frames: a place (9-11) with its side, up and front (0-8, of length 1) and its size (12)
    private static final float[] A = new float[13], B = new float[13], T = new float[13], N = new float[13], H = new float[13];
    private static final float[] ROT = new float[9];
    /** Yaw to its left (+x), pitch = the nose goes up, roll = the left side goes up. */
    private static void rot(float yaw, float pitch, float roll) {
        float c = cos(pitch), a = cos(yaw), b = sin(yaw), fx = b * c, fy = sin(pitch), fz = a * c, x = a, z = -b, vx = fy * z, vy = fz * x - fx * z, vz = -fy * x, p = cos(roll), q = sin(roll);
        ROT[0] = x * p + vx * q; ROT[1] = vy * q; ROT[2] = z * p + vz * q; ROT[3] = vx * p - x * q; ROT[4] = vy * p; ROT[5] = vz * p - z * q; ROT[6] = fx; ROT[7] = fy; ROT[8] = fz;
    }
    private static void frame(float[] o, float x, float y, float z, float yaw, float pitch, float roll, float size) { rot(yaw, pitch, roll); System.arraycopy(ROT, 0, o, 0, 9); o[9] = x; o[10] = y; o[11] = z; o[12] = size; }
    /** A frame that hangs on another one, at a place of it. */
    private static void on(float[] o, float[] p, float x, float y, float z, float yaw, float pitch, float roll) {
        rot(yaw, pitch, roll); float s = p[12];
        float X = p[9] + (p[0] * x + p[3] * y + p[6] * z) * s, Y = p[10] + (p[1] * x + p[4] * y + p[7] * z) * s, Z = p[11] + (p[2] * x + p[5] * y + p[8] * z) * s;
        for (int k = 0; k < 3; k++) { float a = ROT[k * 3], b = ROT[k * 3 + 1], c = ROT[k * 3 + 2]; TMP[k * 3] = p[0] * a + p[3] * b + p[6] * c; TMP[k * 3 + 1] = p[1] * a + p[4] * b + p[7] * c; TMP[k * 3 + 2] = p[2] * a + p[5] * b + p[8] * c; }
        System.arraycopy(TMP, 0, o, 0, 9); o[9] = X; o[10] = Y; o[11] = Z; o[12] = s;
    }
    private static final float[] TMP = new float[9];
    /** A frame whose up is the direction given, rolled round it. */
    private static void aim(float[] o, float x, float y, float z, float dx, float dy, float dz, float roll, float size) {
        float l = Math.max(1e-5f, len(dx, dy, dz)); dx /= l; dy /= l; dz /= l;
        float ax = dz, ay = 0, az = -dx; if (Math.abs(dy) > 0.97f) { ax = 1; ay = -dx / dy; az = 0; }
        l = len(ax, ay, az); ax /= l; ay /= l; az /= l;
        float bx = dy * az - dz * ay, by = dz * ax - dx * az, bz = dx * ay - dy * ax, c = cos(roll), s = sin(roll); o[0] = ax * c + bx * s; o[1] = ay * c + by * s; o[2] = az * c + bz * s; o[3] = dx; o[4] = dy; o[5] = dz;
        o[6] = o[1] * dz - o[2] * dy; o[7] = o[2] * dx - o[0] * dz; o[8] = o[0] * dy - o[1] * dx; o[9] = x; o[10] = y; o[11] = z; o[12] = size;
    }
    private static float len(float x, float y, float z) { return (float) Math.sqrt(x * x + y * y + z * z); }
    /** How far the next thing has turned to {@link #tone}, and how far it has burnt away. */
    private static float hot, gone; private static int tone = PALE;
    private static void put(MagicMesh m, Props.Model d, float[] f) { put(m, d, f, -99, 99); }
    private static void put(MagicMesh m, Props.Model d, float[] f, float from, float to) { Props.thing(m, KIT, d, f[9], f[10], f[11], f[3], f[4], f[5], f[0], f[1], f[2], f[12], from, to, 1, hot, tone, gone); }

    // ------------------------------------------------------------------ things that bend: a strip from Blender (it stands along +y) laid along a line
    private static final int MAX = 25;
    private static final float[] PX = new float[MAX], PY = new float[MAX], PZ = new float[MAX], SX = new float[MAX], SY = new float[MAX], SZ = new float[MAX], UX = new float[MAX], UY = new float[MAX], UZ = new float[MAX], WIDE = new float[MAX];
    private static int line;
    /** The next point of the line, with the direction its width lies in and how wide it is there. */
    private static void way(float x, float y, float z, float sx, float sy, float sz, float wide) { if (line >= MAX) return; PX[line] = x; PY[line] = y; PZ[line] = z; SX[line] = sx; SY[line] = sy; SZ[line] = sz; WIDE[line++] = wide; }
    /** Makes the width stand square on the line and finds its front. */
    private static void straighten() {
        for (int i = 0; i < line; i++) {
            int a = Math.max(0, i - 1), b = Math.min(line - 1, i + 1); float tx = PX[b] - PX[a], ty = PY[b] - PY[a], tz = PZ[b] - PZ[a], l = Math.max(1e-5f, len(tx, ty, tz)); tx /= l; ty /= l; tz /= l;
            float d = SX[i] * tx + SY[i] * ty + SZ[i] * tz, x = SX[i] - tx * d, y = SY[i] - ty * d, z = SZ[i] - tz * d; l = Math.max(1e-5f, len(x, y, z)); SX[i] = x /= l; SY[i] = y /= l; SZ[i] = z /= l;
            UX[i] = y * tz - z * ty; UY[i] = z * tx - x * tz; UZ[i] = x * ty - y * tx;
        }
    }
    /** What the strip shows: from and to = the part of its length that is there (0..1), the edge between is burning; warm = how far it glows at its start and end; bright = its light on the dark side. */
    private static float from = 0, to = 1, warmA = 0, warmB = 0, bright = 0.86f, seen = 1; private static int glow = PALE;
    private static void fresh() { from = 0; to = 1; warmA = warmB = 0; bright = 0.86f; seen = 1; glow = PALE; }
    private static final float[] c = new float[12]; private static final float[] at = new float[4]; private static final int[] q = new int[4];
    private static void bend(MagicMesh m, Props.Model d, float length) {
        straighten(); float ex = m.eye(0), ey = m.eye(1), ez = m.eye(2); int n = line - 1; line = 0;
        if (n < 1 || to <= from || seen <= 0) return;
        for (int i = 0; i < d.faces; i++) {
            float s0 = 9, s1 = -9;
            for (int k = 0; k < 4; k++) {
                int p = i * 12 + k * 3; float s = clamp(d.at[p + 1] / length), f = s * n; int j = Math.min(n - 1, (int) f); f -= j; at[k] = s; s0 = Math.min(s0, s); s1 = Math.max(s1, s);
                float w = mix(WIDE[j], WIDE[j + 1], f), x = d.at[p] * w, z = d.at[p + 2] * w;
                c[k * 3] = mix(PX[j], PX[j + 1], f) + mix(SX[j], SX[j + 1], f) * x + mix(UX[j], UX[j + 1], f) * z; c[k * 3 + 1] = mix(PY[j], PY[j + 1], f) + mix(SY[j], SY[j + 1], f) * x + mix(UY[j], UY[j + 1], f) * z; c[k * 3 + 2] = mix(PZ[j], PZ[j + 1], f) + mix(SZ[j], SZ[j + 1], f) * x + mix(UZ[j], UZ[j + 1], f) * z;
            }
            if (s1 <= from || s0 >= to) continue;
            float ax = c[6] - c[0], ay = c[7] - c[1], az = c[8] - c[2], bx = c[9] - c[3], by = c[10] - c[4], bz = c[11] - c[5], nx = ay * bz - az * by, ny = az * bx - ax * bz, nz = ax * by - ay * bx, l = len(nx, ny, nz); if (l < 1e-8f) continue; nx /= l; ny /= l; nz /= l;
            int kind = d.kind[i] & 7;
            if (nx * (ex - c[0]) + ny * (ey - c[1]) + nz * (ez - c[2]) <= 0) { if (kind != 4) continue; nx = -nx; ny = -ny; nz = -nz; }
            float lit = bright + 0.12f * ny + 0.13f * (nx * 0.55f - nz * 0.83f);
            for (int k = 0; k < 4; k++) {
                float s = at[k], rest = Math.min(from <= 0 ? 9 : (s - from) * 7, to >= 1 ? 9 : (to - s) * 7), w = mix(warmA, warmB, s), dim = lit; int col = d.col[i * 4 + k];
                if (rest < 1) { w = Math.max(w, 1 - rest); dim = mix(dim, 1, 1 - clamp(rest)); }
                if (w > 0) { col = blend(col, glow, w); dim = mix(dim, 1, clamp(w)); }
                q[k] = (int) (250 * clamp(rest * 2.2f) * seen) << 24 | Math.min(255, (int) ((col >> 16 & 255) * dim)) << 16 | Math.min(255, (int) ((col >> 8 & 255) * dim)) << 8 | Math.min(255, (int) ((col & 255) * dim));
            }
            int o = i * 8;
            m.node(c[0], c[1], c[2], d.uv[o], d.uv[o + 1], q[0]); m.node(c[3], c[4], c[5], d.uv[o + 2], d.uv[o + 3], q[1]); m.node(c[9], c[10], c[11], d.uv[o + 6], d.uv[o + 7], q[3]); m.node(c[6], c[7], c[8], d.uv[o + 4], d.uv[o + 5], q[2]); m.net(KIT, false, 2);
        }
    }

    // ------------------------------------------------------------------ the phoenix
    /** Everything that says how the bird holds itself. */
    private static final class Bird {
        float x, y, z, yaw, pitch, roll, size;
        /** The neck and the head: angles of their own above the way the body looks (neck 0 = straight on, 1.5 = upright on a level body). */
        float neck, head, look;
        /** The wings: beat up and down, forward (tips to the head), the same again for the outer half; open 0..1 = their size. */
        float flap, open, tip, tipOpen, wings;
        /** The tail: how many plumes, their length, how wide they fan, which way they stream. */
        int plumes; float tail, fan, fx, fy, fz, sway, curl;
        float legs, apart, time;
        void rest() { neck = 1.2f; head = 0; look = 0; flap = 0.1f; open = 0; tip = 0.1f; tipOpen = 0; wings = 1; plumes = 7; tail = 1; fan = 1; fx = 0; fy = -0.6f; fz = -0.8f; sway = 1; curl = 0.35f; legs = 0; apart = 0; time = 0; }
        void place(float x, float y, float z, float yaw, float pitch, float roll, float size) { this.x = x; this.y = y; this.z = z; this.yaw = yaw; this.pitch = pitch; this.roll = roll; this.size = size; }
    }
    private static final Bird BIRD = new Bird();
    private static void phoenix(MagicMesh m, float t) {
        Bird b = BIRD; if (b.size < 0.02f) return;
        float was = hot; int own = tone; if (hot < 0.17f) { hot = 0.17f; tone = 0xFFFFD27A; }
        frame(T, b.x, b.y, b.z, b.yaw, b.pitch, b.roll, b.size); put(m, VestalModels.TORSO, T);
        on(N, T, 0, 0.055f, 0.36f, 0, b.neck - 1.5708f, 0); put(m, VestalModels.NECK, N);                                      // the neck model stands along its own y
        on(H, N, 0, 0.755f, 0.03f, b.look, -(b.neck - 1.5708f) - b.pitch + b.head, 0); put(m, VestalModels.HEAD, H);              // the head looks level by itself
        if (b.legs > 0) for (int s = -1; s < 2; s += 2) { on(A, T, s * 0.10f, -0.16f, -0.02f, 0, -b.pitch, s * b.apart * 0.5f); A[12] *= b.legs; put(m, VestalModels.LEG, A); }
        for (int s = -1; s < 2; s += 2) {
            on(A, T, s * 0.13f, 0.07f, 0.20f, -s * b.open, 0, s * b.flap); A[12] *= b.wings; put(m, s > 0 ? VestalModels.WING_IN_L : VestalModels.WING_IN_R, A);
            on(B, A, s * 0.62f, 0.01f, 0.05f, -s * b.tipOpen, 0, s * b.tip); put(m, s > 0 ? VestalModels.WING_OUT_L : VestalModels.WING_OUT_R, B);
        }
        for (int i = 0; i < b.plumes; i++) plume(m, i, t);
        hot = was; tone = own;
    }
    /** One tail plume: out of the tail along the body, then it follows the stream, in slow waves that run down it. */
    private static void plume(MagicMesh m, int i, float t) {
        Bird b = BIRD; float o = (i - (b.plumes - 1) * 0.5f) / Math.max(1, b.plumes - 1) * 2, len = b.size * b.tail * (3.0f + 0.9f * (1 - o * o) + 0.25f * (i % 2)), step = len / 9;
        float bx = -T[6] + T[0] * o * 0.75f * b.fan + T[3] * 0.25f * (1 - o * o), by = -T[7] + T[1] * o * 0.75f * b.fan + T[4] * 0.25f * (1 - o * o), bz = -T[8] + T[2] * o * 0.75f * b.fan + T[5] * 0.25f * (1 - o * o);
        float x = T[9] - T[6] * 0.44f * b.size + T[0] * 0.04f * o * b.size, y = T[10] - T[7] * 0.44f * b.size + T[1] * 0.04f * o * b.size, z = T[11] - T[8] * 0.44f * b.size + T[2] * 0.04f * o * b.size;
        for (int k = 0; k <= 9; k++) {
            float f = k / 9f, w = b.sway * f * 0.55f * sin(t * 0.20f + b.time + i * 0.9f - f * 4.2f), g = smooth(f * 1.25f), dx = mix(bx, b.fx + T[0] * o * 0.9f * b.fan, g) + T[0] * w, dy = mix(by, b.fy + T[1] * o * 0.9f * b.fan, g) + T[1] * w + b.curl * f * f, dz = mix(bz, b.fz + T[2] * o * 0.9f * b.fan, g) + T[2] * w, l = Math.max(1e-4f, len(dx, dy, dz));
            way(x, y, z, T[0] - T[3] * o * 0.7f, T[1] - T[4] * o * 0.7f, T[2] - T[5] * o * 0.7f, b.size * b.wings);
            x += dx / l * step; y = Math.max(0.12f + 0.05f * b.size, y + dy / l * step); z += dz / l * step;
        }
        warmA = Math.max(0.1f, hot); warmB = Math.max(0.2f, hot); bright = 0.92f; seen = 1 - gone; glow = 0xFFFFD27A; bend(m, VestalModels.PLUME, 4); fresh();
    }

    // ------------------------------------------------------------------ the temple fire: tall soft tongues that lean and fold like silk, drawn all dark edges first
    private static final int FIRES = 90;
    private static final float[] fire = new float[FIRES * 9]; private static int fires;
    /** One more tongue: its foot, where it reaches to, its half width, its number (each sways its own way) and how much of it is there. */
    private static void tongue(float x, float y, float z, float dx, float dy, float dz, float half, float salt, float on) {
        if (fires >= FIRES || on <= 0.03f || half < 0.01f || len(dx, dy, dz) < 0.03f) return;
        int o = fires++ * 9; fire[o] = x; fire[o + 1] = y; fire[o + 2] = z; fire[o + 3] = dx; fire[o + 4] = dy; fire[o + 5] = dz; fire[o + 6] = half; fire[o + 7] = salt; fire[o + 8] = on;
    }
    private static final float[] WIDTH = {1.22f, 0.92f, 0.52f}, HIGH = {1.06f, 0.94f, 0.66f};
    private static final int[] LOW = {RED, VERMILION, AMBER}, TOP = {DARK, AMBER, PALE};
    private static void burn(MagicMesh m, float t) {
        int rows = m.some(4, 2);
        for (int k = 0; k < 3; k++) for (int i = 0; i < fires; i++) {
            int o = i * 9; float dx = fire[o + 3] * HIGH[k], dy = fire[o + 4] * HIGH[k], dz = fire[o + 5] * HIGH[k], salt = fire[o + 7], l = len(dx, dy, dz), half = fire[o + 6] * WIDTH[k], flip = (int) (salt * 7) % 2 == 0 ? 1 : -1;
            for (int j = 0; j <= rows; j++) {
                float f = j / (float) rows, x = fire[o] + dx * f, y = fire[o + 1] + dy * f, z = fire[o + 2] + dz * f, ex = m.eye(0) - x, ey = m.eye(1) - y, ez = m.eye(2) - z, nx = dy * ez - dz * ey, ny = dz * ex - dx * ez, nz = dx * ey - dy * ex, d = 1 / Math.max(1e-4f, len(nx, ny, nz)); nx *= d; ny *= d; nz *= d;
                float w = l * 0.16f * f * sin(t * 0.17f + salt * 2.3f - f * 3.1f), h = half * (1 + 0.12f * sin(t * 0.23f + salt - f * 4)); x += nx * w; y += ny * w; z += nz * w; int col = alpha(blend(LOW[k], TOP[k], f), fire[o + 8] * (k == 0 ? 0.80f : k == 1 ? 0.86f : 0.84f));
                m.node(x - nx * h, y - ny * h, z - nz * h, 0.5f - 0.49f * flip, 0.99f - 0.98f * f, col); m.node(x + nx * h, y + ny * h, z + nz * h, 0.5f + 0.49f * flip, 0.99f - 0.98f * f, col);
            }
            m.net(LICK, false, 2);
        }
        fires = 0;
    }
    /** A soft even spot of colour that lies on the ground. */
    private static void pool(MagicMesh m, boolean light, float x, float z, float r, int argb) { m.sign(SOFT, light, x, 0.03f, z, 0, 1, 0, r, 0, argb); }
    /** A value that slides softly through moments: tick, value, tick, value ... (the pose files use the same curve). */
    private static float key(float t, float[] k) {
        if (t <= k[0]) return k[1];
        for (int i = 2; i < k.length; i += 2) if (t < k[i]) return mix(k[i - 1], k[i + 1], smooth((t - k[i - 2]) / (k[i] - k[i - 2])));
        return k[k.length - 1];
    }
    /** The middle of the bowl's foot in the two hands when both arms are lifted {@code arm} degrees; it stays level. */
    private static float bowlY, bowlZ;
    private static void bowlAt(float arm) { float a = (arm - 13.1f) * 0.017453f; bowlY = 1.344f - 0.719f * cos(a); bowlZ = 0.719f * sin(a); }
    /** The bowl in the hands, with ash in it 0..1. */
    private static void bowl(MagicMesh m, float ash) {
        frame(A, 0, bowlY, bowlZ, 0, 0, 0, 1); put(m, VestalModels.BOWL, A); if (ash > 0.02f) { A[10] -= 0.09f * (1 - ash); put(m, VestalModels.ASH, A); }
    }
    /** How many friends or foes the move goes to, and where the i-th stands; without a game the examples given. */
    private static int count(MagicMesh m, float[] own, int most) { return m.places < 0 ? Math.min(most, own.length / 3) : Math.min(most, m.places); }
    private static final float[] FRIENDS = {3.6f, 0, 3.4f, -3.8f, 0, 3.0f, 3.2f, 0, -3.8f};
    private static float spot(MagicMesh m, float[] own, int i, int axis) { return m.places < 0 ? own[i * 3 + axis] : m.place[i * 3 + axis]; }
    /** The feather of light: it rocks down in wide slow swings. */
    private static void feather(MagicMesh m, float x, float y, float z, float size, float t, int salt, float light, float away) {
        float s = t * 0.16f + salt * 2.1f; frame(A, x + sin(s) * 0.45f * size, y, z + cos(s * 0.8f) * 0.3f * size, salt * 1.7f + s * 0.35f, 0, 0, size); on(B, A, 0, 0, 0, 0, 1.15f + 0.35f * cos(s), 0.55f * cos(s));
        hot = light; gone = away; put(m, VestalModels.FEATHER, B); hot = gone = 0;
    }

    // ------------------------------------------------------------------ Ashes Sing Again
    private static final float[] ASH_ARM = {0, 46, 8, 58, 16, 62, 26, 54, 34, 56, 44, 84, 74, 82, 88, 60, 100, 46};
    /** The bird bows and burns down to a handful of ash; the ash hums, and a sigil of a sun over a nest writes itself round them; then it rises behind them as high as a tower, opens its wings over all friends, rains light, folds them, and sits in the bowl again. */
    private static void ashes(MagicMesh m, float t) {
        if (t < 1 || t > 99) return;
        bowlAt(key(t, ASH_ARM)); float still = span(t, 6, 24, 70, 90), rise = smooth((t - 26) / 18), back = smooth((t - 74) / 15), up = rise * (1 - back), by = bowlY + 0.42f, bz = bowlZ;
        pool(m, false, 0, -0.4f, 9.5f, alpha(SOOT, 0.62f * still));
        if (t > 14 && t < 66) { float on = smooth((t - 14) / 14) * (1 - clamp((t - 52) / 12)); pool(m, false, 0, 0, 8.6f, alpha(DARK, 0.75f * on)); }
        if (t > 14 && t < 66) m.sigil(SIGN, 0, 0.09f, 0, 0, 1, 0, 6.6f, t * 0.006f, 0.10f, smooth((t - 14) / 28) , clamp((t - 52) / 14), 0xE0FF8A1E, 0xD8FFAA38);
        bowl(m, span(t, 13, 18, 84, 90));
        // the small bird: it looks up at them, bows, burns down
        if (t < 18) {
            float bow = smooth((t - 5) / 5); BIRD.rest(); BIRD.place(0, by - 0.28f * smooth((t - 10) / 7), bz, 0, 0.75f - 0.55f * bow, 0, 0.62f * (1 - 0.7f * smooth((t - 11) / 7))); BIRD.neck = 1.25f - 0.9f * bow; BIRD.head = -0.6f * bow; BIRD.look = 2.4f * span(t, 1, 3, 4, 6); BIRD.flap = 0.45f - 0.5f * bow; BIRD.tip = 0.35f; BIRD.open = 0.35f; BIRD.plumes = 3; BIRD.tail = 0.30f; hot = 0.75f * smooth((t - 9) / 5); gone = clamp((t - 12) / 6); phoenix(m, t); hot = gone = 0;
            float f = span(t, 8, 12, 14, 19); for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + 0.3f; tongue(cos(a) * 0.13f, bowlY + 0.22f, bz + sin(a) * 0.13f, cos(a) * 0.05f, (0.65f + 0.25f * (i % 2)) * f, sin(a) * 0.05f, 0.15f, i, f); }
        }
        // the ash hums: threads of glowing ash climb out of the bowl over their shoulders and gather behind them
        float hum = span(t, 17, 24, 35, 45);
        if (hum > 0.02f) for (int i = 0; i < 5; i++) {
            float s = i % 2 == 0 ? 1 : -1, g = smooth((t - 17 - i * 1.5f) / 16);
            for (int k = 0; k <= 10; k++) { float f = k / 10f * g, w = 0.18f * sin(t * 0.32f + i * 1.3f - f * 9) * f; m.point(s * (0.16f + 2.0f * sin(f * PI) * (0.6f + 0.15f * i)) + w, bowlY + 0.30f + 2.2f * f * f + (0.5f + 0.2f * i) * sin(f * PI) + w, bz - f * (bz + 2.6f), 0.05f + 0.09f * sin(f * PI), alpha(k % 3 == 0 ? PALE : AMBER, hum * clamp(12 - k) * clamp(k * 0.5f + 0.2f) * 0.9f)); }
            m.ribbon(RIBBON, false, 1.2f, -t * 0.03f);
        }
        // it rises
        if (up > 0.02f && t < 92) {
            float open = smooth((t - 33) / 11), fold = smooth((t - 60) / 12) * (1 - back), size = mix(0.5f, 5.2f, rise) * (1 - back) + 0.62f * back, beat = sin(t * 0.13f);
            BIRD.rest(); BIRD.place(0.4f * up, mix(by, mix(1.0f, 6.0f, rise) - 0.7f * fold, 1 - back), mix(bz, -2.9f, 1 - back), 0.62f * (1 - back), 1.12f - 0.42f * fold, 0, size); BIRD.neck = 0.30f + 0.35f * fold + 0.5f * (1 - open); BIRD.head = -0.25f - 0.30f * fold; BIRD.look = 0.35f * sin(t * 0.07f);
            BIRD.flap = mix(1.25f, 0.30f + 0.10f * beat, open) - 0.95f * fold; BIRD.tip = mix(0.9f, 0.10f + 0.12f * sin(t * 0.13f - 0.8f), open) - 0.55f * fold; BIRD.open = mix(-0.5f, 0.42f, open) - 0.3f * fold; BIRD.tipOpen = mix(-0.2f, 0.42f, open) - 0.5f * fold; BIRD.fy = -0.42f; BIRD.fz = -0.25f; BIRD.fan = 1.45f; BIRD.curl = 1.25f; BIRD.tail = 0.66f * smooth((t - 27) / 16); hot = 0.55f * (1 - rise) + 0.10f; tone = PALE; phoenix(m, t); hot = 0;
            for (int s = -1; s < 2; s += 2) wingFire(s, open * (1 - fold) * up);
            for (int i = 0; i < 6; i++) { float a = i * TAU / 6, r = 1.0f + 0.5f * (i % 2), h = (2.6f + 1.4f * rnd(i, 3)) * span(t, 25 + i * 0.4f, 34, 48, 64); tongue(cos(a) * r, 0, -2.9f + sin(a) * r * 0.8f, -cos(a) * 0.4f, h, -sin(a) * 0.4f, 0.55f, i * 1.3f, span(t, 25, 31, 50, 64)); }
        }
        burn(m, t);
        // light for everyone
        for (int i = 0; i < 7; i++) { float f = (t - 41 - (i * 5 % 7) * 1.6f) / 20; if (f <= 0 || f >= 1) continue; float a = i * 2.4f, r = 2.2f + 5.2f * rnd(i, 5); feather(m, cos(a) * r, 7.5f * (1 - f) + 0.4f, sin(a) * r, 1.15f, t, i, 0.2f, clamp((f - 0.75f) * 4)); }
        int n = count(m, FRIENDS, 5);
        for (int i = -1; i < n; i++) {
            float x = i < 0 ? 0 : spot(m, FRIENDS, i, 0), y = i < 0 ? 0 : spot(m, FRIENDS, i, 1), z = i < 0 ? 0.1f : spot(m, FRIENDS, i, 2), late = i < 0 ? 4 : i * 1.2f, f = (t - 36 - late) / 11, lit = span(t, 44 + late * 0.5f, 48 + late, 66, 82);
            if (i >= 0 && f > 0 && f < 1.25f) feather(m, x, y + 1.2f + 6.0f * (1 - smooth(f)), z + 0.3f, 1.5f, t, i, 0.30f + 0.5f * clamp((f - 0.85f) * 4), clamp((f - 0.9f) * 2.9f));
            if (lit > 0) { m.halo(x, y + 1.1f, z, 0.5f, 2.3f, alpha(AMBER, 0.55f * lit)); pool(m, true, x, z, 1.7f, alpha(GOLD, 0.6f * lit)); for (int k = 0; k < 3; k++) { float g = frac(t * 0.035f + k * 0.33f + i * 0.1f), a = k * 1.57f + i; m.streak(RIBBON, false, x + cos(a) * 0.55f, y + 0.2f + 2.2f * g, z + sin(a) * 0.55f, 0, 0.7f, 0, 0.09f, alpha(AMBER, 0), alpha(GOLD, lit * sin(g * PI))); } }
        }
        if (t >= 90) smallBird(m, t, smooth((t - 89) / 3));
    }
    /** Fire that streams off a wing's edge; the wing's outer half is still in B, so it is asked for right after the bird: side -1 or 1. */
    private static void wingFire(int s, float on) {
        if (on <= 0.02f) return;
        Bird b = BIRD; on(A, T, s * 0.13f, 0.07f, 0.20f, -s * b.open, 0, s * b.flap); on(B, A, s * 0.62f, 0.01f, 0.05f, -s * b.tipOpen, 0, s * b.tip); float z = b.size;
        for (int i = 0; i < 5; i++) { float a = 0.14f + i * 0.31f, r = 0.62f, lx = s * cos(a) * r, lz = -sin(a) * r, X = B[9] + (B[0] * lx + B[6] * lz) * z, Y = B[10] + (B[1] * lx + B[7] * lz) * z, Z = B[11] + (B[2] * lx + B[8] * lz) * z, d = 1.0f * z; tongue(X, Y, Z, (B[0] * lx + B[6] * lz) * d, (B[1] * lx + B[7] * lz) * d + 0.30f * z, (B[2] * lx + B[8] * lz) * d, 0.17f * z, i * 1.7f + s, on); }
    }

    // ------------------------------------------------------------------ Nest of a Thousand Years
    private static final int[] BRANCH = {0xFF6A4432, 0xFFFF7A1E, 0xFFFFC04A};
    /** Twigs come flying from everywhere and weave themselves, over and under, to a round nest with ribbons and bells round the foes; one ember rolls out of the bowl and falls into it; it burns from inside, a tall gentle column of gold fire; the ring glows to its end and falls apart. */
    private static void nest(MagicMesh m, float t) {
        if (t <= 0 || t >= 84) return;
        final float Z = 8; m.hold(Z);
        float burnt = smooth((t - 33) / 24), fall = smooth((t - 64) / 16), heat = span(t, 35, 50, 66, 82);
        pool(m, false, 0, Z, 6.6f, alpha(SOOT, 0.60f * span(t, 4, 24, 70, 84)));
        // the ring, sixth by sixth
        for (int i = 0; i < 6; i++) {
            float up = smooth((t - 6 - i * 2.4f) / 13), a = i * TAU / 6 + 0.3f, out = fall * 0.55f, mid = a + TAU / 12; if (up <= 0.01f) continue;
            float shake = up < 1 ? 0.05f * sin(t * 1.7f + i * 2) : 0; frame(A, sin(mid) * out * 1.2f, -1.1f * fall * fall * (0.8f + 0.4f * rnd(i, 8)), Z + cos(mid) * out * 1.2f, a + shake, 0, 0, 1);
            hot = 0.30f * burnt; tone = blend(BRANCH[1], BRANCH[2], 0.5f + 0.5f * sin(t * 0.23f + i * 1.9f)); gone = clamp((t - 64 - 2 * rnd(i, 4)) / 16); put(m, VestalModels.NEST, A, -1, 3.6f * up); float f = clamp(burnt * 2.6f - 0.9f - 0.7f * rnd(i, 21)) * (1 - gone) * (0.9f + 0.1f * sin(t * 0.4f + i)); if (f > 0.02f) { hot = 0.45f; tone = 0xFFFF7820; gone = 1 - f; put(m, VestalModels.NEST_FIRE, A); } hot = gone = 0;
        }
        // the twigs on their way
        for (int i = 0; i < 20; i++) {
            float f = (t - 0.5f - i * 1.02f) / 9.5f; if (f <= 0 || f >= 1) continue;
            float a = i * 2.4f, to = a + 0.9f, r0 = 9.5f + 3 * rnd(i, 1), g = smooth(f), r = mix(r0, 4.8f, g), b = mix(a, to, g), y = mix(1.5f + 3 * rnd(i, 2), 0.4f + 2.0f * i / 20f, g) + 2.6f * sin(f * PI), z = Z + cos(b) * r; if (z < 1.6f && Math.abs(sin(b) * r) < 1.6f) continue;
            aim(A, sin(b) * r, y, z, cos(b) * (0.4f + g), 0.5f * cos(f * PI) * (1 - g) + 0.05f, -sin(b) * (0.4f + g), t * 0.45f * (1 - g) + i, 1.15f * clamp(f * 5)); put(m, VestalModels.TWIG, A);
            m.streak(RIBBON, false, sin(b) * r, y, z, -cos(b) * 1.6f, 0.3f * (1 - g), sin(b) * 1.6f, 0.16f, alpha(GOLD, 0.75f * sin(f * PI)), alpha(AMBER, 0));
        }
        // one ember: out of the bowl, high, down into the nest
        float e = (t - 22) / 8.5f;
        if (e > 0 && e < 1) {
            for (int k = 7; k >= 0; k--) { float f = Math.max(0, e - k * 0.035f), y = 1.55f + 26 * f * (1 - f) - 1.0f * f; m.point(0, y, 0.8f + (Z - 0.8f) * f, 0.05f + 0.17f * (1 - k / 8f), alpha(k > 3 ? VERMILION : AMBER, 1 - k / 7.5f)); }
            m.ribbon(RIBBON, false, 1, -t * 0.1f); float y = 1.55f + 26 * e * (1 - e) - e, z = 0.8f + (Z - 0.8f) * e; m.light(0, y, z, 0.9f, AMBER, 0.9f); m.sprite(SPARK, false, 0, y, z, 0.42f, t * 0.4f, PALE);
        }
        // the fire: a small one in the middle, then as wide as the nest, then the column
        float low = span(t, 29.5f, 34.5f, 62, 74), tall = span(t, 35, 47, 60, 74);
        if (low > 0) m.halo(0, 2.5f + 3 * tall, Z, 3, 6.5f * low, alpha(AMBER, 0.50f * low));
        for (int i = 0; i < 9; i++) { float a = i * TAU / 9 + 0.2f, r = 0.5f + 2.7f * smooth((t - 30) / 8) * (0.75f + 0.25f * (i % 2)), h = (2.6f + 1.4f * rnd(i, 7)) * low + 2.2f * tall; tongue(sin(a) * r, 0.1f, Z + cos(a) * r, -sin(a) * r * 0.35f, h, -cos(a) * r * 0.35f, 0.62f + 0.45f * low, i * 1.3f, low); }
        for (int i = 0; i < 7; i++) { float a = i * TAU / 6, r = i == 6 ? 0 : 1.15f, h = (i == 6 ? 11.0f : 8.2f + 1.6f * rnd(i, 9)) * tall; tongue(sin(a) * r, 0.2f, Z + cos(a) * r, -sin(a) * 0.4f, h, -cos(a) * 0.4f, 1.15f, i * 2.1f + 0.5f, tall); }
        burn(m, t);
        // what flies up: glowing flakes of bark, then ash
        for (int i = 0; i < m.some(16, 8); i++) { float f = frac(t * 0.022f + rnd(i, 11)), a = i * 2.4f + f * 1.2f, r = 2.4f + 2.8f * rnd(i, 12), on = heat * sin(f * PI); m.sprite(SPARK, false, sin(a) * r, 0.6f + 8 * f, Z + cos(a) * r, 0.17f, a + t * 0.1f, alpha(i % 3 == 0 ? PALE : AMBER, on)); }
        for (int i = 0; i < 6; i++) { float f = clamp((t - 65 - i * 0.7f) / 15), a = i * TAU / 6 + 0.8f; if (f <= 0 || f >= 1) continue; m.sprite(CLOUD, false, sin(a) * (4.6f + f), 0.6f + 1.2f * f, Z + cos(a) * (4.6f + f), 0.7f + 1.2f * f, a + f, alpha(0xFF8A7468, 0.55f * sin(f * PI))); }
        m.hold(-1);
    }

    // ------------------------------------------------------------------ Seven Tail Feathers
    private static final float[] SEVEN_ARM = {0, 46, 6, 56, 13, 50, 20, 76, 38, 84, 52, 78, 66, 54, 78, 46};
    /** A shadow with wide wings glides over them from behind; the great phoenix passes low over the line, and its seven tail plumes sink down behind it one after another, lie down on the line, and burn there as strokes of gold fire, from the near end to the far one. */
    private static void seven(MagicMesh m, float t) {
        if (t < 1 || t > 77) return;
        bowlAt(key(t, SEVEN_ARM)); bowl(m, 0); smallBird(m, t, 1 - smooth((t - 1) / 4) + smooth((t - 64) / 8));
        float z = -15 + 0.98f * t + 0.012f * Math.max(0, t - 30) * Math.max(0, t - 30), low = smooth((t - 12) / 9), y = mix(7.2f, 4.1f, low) + 0.030f * Math.max(0, t - 32) * Math.max(0, t - 32), in = smooth((t - 5) / 5), off = smooth((t - 44) / 9), beat = sin(t * 0.26f);
        if (off < 1) {                                                             // its shadow, then itself
            float d = 0.55f * in * (1 - off) * clamp(1.4f - y * 0.07f); int c = alpha(SOOT, d), o = alpha(SOOT, 0);
            for (int s = -1; s < 2; s += 2) for (int k = 0; k <= 6; k++) { float f = k / 6f, x = s * f * 4.6f, w = 2.6f * (1 - f * f * 0.7f), a = z - 1.1f * f * f + 0.3f; m.node(x, 0.035f, a + w * 0.5f, 0.5f, 0.02f, k == 6 ? o : c); m.node(x, 0.035f, a - w * 0.35f, 0.5f, 0.5f, k == 6 ? o : c); m.node(x, 0.035f, a - w, 0.5f, 0.98f, k == 6 ? o : c); if (k == 6) m.net(SOFT, false, 3); }
            for (int k = 0; k <= 4; k++) { float f = k / 4f, w = 1.1f * sin(0.25f + f * 2.6f); m.node(-w, 0.04f, z + 2.4f - 8 * f, 0.02f, 0.5f, o); m.node(0, 0.04f, z + 2.4f - 8 * f, 0.5f, 0.5f, c); m.node(w, 0.04f, z + 2.4f - 8 * f, 0.98f, 0.5f, o); } m.net(SOFT, false, 3);
            BIRD.rest(); BIRD.place(0, y, z, 0, mix(-0.10f, 0.03f, low) + 0.35f * smooth((t - 34) / 12), 0.06f * sin(t * 0.15f), 3.7f); BIRD.neck = 0.42f; BIRD.head = 0.1f; BIRD.flap = 0.18f + 0.30f * beat; BIRD.tip = 0.10f + 0.34f * sin(t * 0.26f - 0.9f); BIRD.open = 0.15f; BIRD.tipOpen = 0.05f; BIRD.plumes = 7 - Math.max(0, Math.min(7, (int) ((t - 15.5f) / 2.9f))); BIRD.fy = 0.02f; BIRD.fz = -1; BIRD.curl = 0; BIRD.fan = 0.55f; BIRD.tail = 0.62f; BIRD.legs = 0; hot = 0.15f + 0.7f * off; gone = Math.max(off, 1 - in); phoenix(m, t); hot = gone = 0;
        }
        // the seven strokes
        for (int i = 0; i < 7; i++) {
            float s = t - 16.5f - i * 2.9f; if (s <= 0) continue;
            float sink = smooth(s / 9), eaten = smooth((t - 42 - i * 3.0f) / 13), side = (i % 2 == 0 ? 1 : -1) * (0.35f + 0.25f * (i % 3)), turn = i % 2 == 0 ? 0.72f : -0.72f; if (eaten >= 1) continue;
            float x = side, y0 = mix(4.0f, 0.02f, sink), z0 = 4.0f + i * 2.75f, step = 4.7f / 9, x0 = x, z1 = z0;
            for (int k = 0; k <= 9; k++) {                                          // quill down, eye up: it stands like a flag on its pole and leans in the wind it came with
                float f = k / 9f, a = mix(0.05f, 1.66f - 0.85f * f * f, sink) + 0.16f * sin(t * 0.16f + i - f * 3.4f) * f; if (eaten > 0.02f && k == Math.round(9 * (1 - eaten))) for (int j = -1; j < 2; j++) tongue(x + turn * j * 0.35f, y0 - 0.25f, z0 + j * 0.35f, 0.1f * j, 1.5f - 0.4f * j * j, -0.4f, 0.32f, i + j * 2.3f, 1); way(x, y0, z0, turn, 0, 0.70f, 1.45f * smooth(s / 3)); x += 0.10f * sin(t * 0.13f + i * 1.7f - f * 3) * step; y0 += sin(a) * step; z0 -= cos(a) * step;
            }
            warmA = 0.15f + 0.45f * sink; warmB = 0.12f; glow = 0xFFFFC24A; bright = 0.95f; to = 1 - eaten; bend(m, VestalModels.STREAMER, 7); fresh();
            float on = smooth((s - 5) / 6) * (1 - eaten); for (int k = 0; k < 3; k++) { float r = 0.62f * (k - 1); tongue(x0 + turn * r * 0.7f, 0, z1 + r * 0.9f, 0.1f * r, (1.5f + 0.8f * rnd(i * 5 + k, 2)) * on, -0.7f, 0.42f, i * 5 + k, on); }
        }
        burn(m, t);
    }
    /** The small phoenix in the bowl, as it sits there at rest; {@code on} 0..1. */
    private static void smallBird(MagicMesh m, float t, float on) {
        if (on <= 0.02f) return;
        BIRD.rest(); BIRD.place(0, bowlY + 0.42f, bowlZ, 0, 0.75f, 0, 0.60f); BIRD.plumes = 3; BIRD.tail = 0.30f; BIRD.flap = 0.45f; BIRD.tip = 0.35f; BIRD.open = 0.35f; BIRD.neck = 1.25f; hot = 0.25f + 0.6f * (1 - on); gone = 1 - on; phoenix(m, t); hot = gone = 0;
    }

    // ------------------------------------------------------------------ House Call
    private static final float[] CALL_ARM = {0, 46, 5, 66, 9, 58, 36, 56, 44, 68, 50, 52, 56, 46}, CALLED = {3.4f, 0, 3.2f, -3.6f, 0, 2.8f, 2.8f, 0, -3.6f};
    private static final float ROUND = 1.35f;
    private static float wx, wy, wz;
    /** Where the bird is on its round: out of the bowl, to each friend in turn, once round the head, home again. */
    private static void round(MagicMesh m, int n, float t) {
        float px = 0, py = bowlY + 0.42f, pz = bowlZ, each = 32f / Math.max(1, n);
        for (int i = 0; i < n; i++) {
            float x = spot(m, CALLED, i, 0), y = spot(m, CALLED, i, 1) + 2.75f, z = spot(m, CALLED, i, 2), dx = x - px, dz = z - pz, l = Math.max(1e-3f, len(dx, 0, dz)), a = (float) Math.atan2(-dx / l, dz / l), ex = x + ROUND * cos(a), ez = z + ROUND * sin(a), u = (t - 5 - i * each) / each;
            if (u < 1) { u = clamp(u); if (u < 0.45f) { float f = u / 0.45f; wx = mix(px, ex, f); wy = mix(py, y, smooth(f)) + 0.4f * sin(f * PI); wz = mix(pz, ez, f); } else { a += TAU * (u - 0.45f) / 0.55f; wx = x + ROUND * cos(a); wy = y; wz = z + ROUND * sin(a); } return; }
            px = ex; py = y; pz = ez;
        }
        float f = smooth((t - 37) / 10); wx = mix(px, 0, f); wy = mix(py, bowlY + 0.42f, f) + 0.9f * sin(f * PI); wz = mix(pz, bowlZ, f);
    }
    private static void flown(MagicMesh m, int n, float t) { float x = 0, y = 0, z = 0; for (int k = -2; k < 3; k++) { round(m, n, t + k * 0.7f); x += wx; y += wy; z += wz; } wx = x / 5; wy = y / 5; wz = z / 5; }
    /** The small bird shakes itself, flies one calm line from friend to friend, once round each head, and lets a long golden feather sink to each; then it is back in the bowl, its head under its wing. */
    private static void houseCall(MagicMesh m, float t) {
        if (t < 1 || t > 55) return;
        bowlAt(key(t, CALL_ARM)); bowl(m, 0); int n = Math.max(1, count(m, CALLED, 4)); boolean self = m.places == 0; float each = 32f / n, away = span(t, 5, 9, 41, 48), end = span(t, 37, 40, 50, 55);
        if (t > 5) {
            for (int k = 0; k <= 34; k++) { float u = t - k * 0.62f; if (u < 5) break; flown(m, n, u); float f = 1 - k / 34f; m.point(wx, wy - 0.05f, wz, 0.02f + 0.16f * f * clamp(k * 0.4f), alpha(blend(VERMILION, GOLD, f), clamp((55 - t) / 9) * Math.min(1, 2.2f * f))); }
            m.ribbon(RIBBON, false, 0.7f, -t * 0.04f);
        }
        flown(m, n, t); float x = wx, y = wy, z = wz; flown(m, n, t + 0.4f); float dx = wx - x, dy = wy - y, dz = wz - z, turned = (float) Math.atan2(dx, dz) * away, shake = span(t, 1, 2, 3.5f, 5) * sin(t * 5.5f);
        BIRD.rest(); BIRD.plumes = 3; float fly = smooth((t - 4) / 3) * (1 - smooth((t - 44) / 4)), sleep = smooth((t - 48) / 4);
        BIRD.place(x, y, z, turned + 0.10f * shake, mix(0.75f, 0.10f + 2.0f * dy, fly), 0.30f * shake + 0.35f * away * (n > 0 ? 1 : 0), mix(0.60f, 1.55f, away)); BIRD.neck = mix(1.25f, 0.75f, fly) - 0.75f * sleep; BIRD.look = 2.5f * sleep; BIRD.head = -0.3f * sleep;
        BIRD.flap = mix(0.45f + 0.25f * shake, 0.30f + 0.55f * sin(t * 0.75f), fly) - 0.5f * sleep; BIRD.tip = mix(0.35f, 0.10f + 0.45f * sin(t * 0.75f - 0.9f), fly); BIRD.open = mix(0.35f, 0.10f, fly); BIRD.tail = mix(0.30f, 0.42f, away); BIRD.fy = -0.2f; BIRD.fx = -dx * 2 * away; BIRD.fz = mix(-0.8f, -dz * 2, away); BIRD.fan = 0.6f; phoenix(m, t);
        for (int i = 0; i < n; i++) {
            float s = t - 5 - (i + 0.42f) * each, f = s / 8.5f, fx = self ? 0 : spot(m, CALLED, i, 0), fy = self ? 0 : spot(m, CALLED, i, 1), fz = self ? 0 : spot(m, CALLED, i, 2); if (f <= 0) continue;
            if (f < 1.5f) feather(m, fx + 0.35f, fy + mix(3.0f, 1.25f, Math.min(1, f)), fz + 0.45f, 1.9f, t, i, 0.1f + 0.8f * clamp((f - 1) * 3), clamp((f - 1.05f) * 2.4f));
            float lit = span(f, 1, 1.35f, 1.9f, 2.9f) * clamp((55 - t) / 5); if (lit > 0.02f) { m.halo(fx, fy + 1.1f, fz, 0.5f, 1.9f, alpha(AMBER, 0.55f * lit)); pool(m, true, fx, fz, 1.4f, alpha(GOLD, 0.6f * lit)); for (int k = 0; k < 4; k++) { float g = frac(t * 0.05f + k * 0.25f), a = k * 1.57f + i; m.streak(RIBBON, false, fx + cos(a) * 0.55f, fy + 0.2f + 1.9f * g, fz + sin(a) * 0.55f, 0, 0.6f, 0, 0.09f, alpha(AMBER, 0), alpha(GOLD, lit * sin(g * PI))); } }
        }
    }

    // ------------------------------------------------------------------ Burnt Offerings
    private static final float[] OFFERED = {-2.4f, 0, 7, 0, 0, 8.5f, 2.6f, 0, 7.4f, 4.4f, 0, 9.6f}, PULL_ARM = {0, 46, 3, 58, 8, 150, 13, 88, 28, 84, 38, 60, 46, 46};
    private static final float PAPER_LONG = 6.4f, WRAP = 0.66f;
    private static float handY, handZ, tx, ty, tz;
    /** The left hand when its arm is lifted {@code arm} degrees. */
    private static void handAt(float arm) { float a = arm * 0.017453f; handY = 1.36f - 0.62f * cos(a); handZ = 0.62f * sin(a); }
    /** A place {@code s} blocks along the way of a strip: out of the hand, in a high soft bow to the foe, once round it, then up. Sets the place and the way its width lies. */
    private static void strip(float s, float fx, float fy, float fz, float far, int i, float t) {
        if (s <= 0) { wx = 0.36f; wy = handY; wz = handZ; tx = 0; ty = 1; tz = 0; return; }
        float l = Math.max(1e-3f, len(fx, 0, fz)), a = (float) Math.atan2(-fx / l, fz / l), ex = fx + WRAP * cos(a), ez = fz + WRAP * sin(a);
        if (s < far) {
            float u = s / far, v = 1 - u, b0 = v * v * v, b1 = 3 * u * v * v, b2 = 3 * u * u * v, b3 = u * u * u, w = 0.38f * sin(u * PI) * sin(s * 1.5f - t * 0.5f + i);
            wx = b0 * 0.36f + b1 * (1.3f + 0.35f * i) + b2 * (ex * 0.8f - fx / l * 1.2f) + b3 * ex + w * 0.5f; wy = b0 * handY + b1 * (3.6f + 0.2f * i) + b2 * (fy + 2.1f) + b3 * (fy + 0.55f) + w; wz = b0 * handZ + b1 * 0.2f + b2 * ez * 0.75f + b3 * ez; tx = 0.5f + 0.5f * sin(s * 0.7f + i); ty = 0.75f * smooth(u) + 0.35f; tz = 0.2f; return;
        }
        s -= far; float th = s / 0.80f; if (th < 5.9f) { wx = fx + WRAP * cos(a + th); wy = fy + 0.55f + 0.17f * th; wz = fz + WRAP * sin(a + th); tx = 0; ty = 1; tz = 0; return; }
        float up = (th - 5.9f) * 0.80f, k = smooth(up * 1.3f); a += 5.9f; th = up * 0.5f; wx = fx + WRAP * cos(a + th) - sin(a) * up * 0.15f + 0.22f * up * sin(t * 0.25f + i - up * 2); wy = fy + 1.55f + up * 0.96f; wz = fz + WRAP * sin(a + th) + cos(a) * up * 0.15f; tx = -sin(a) * k; ty = 1 - k; tz = cos(a) * k;
    }
    /** A strip of red paper is drawn out of the sleeve; as gold writing runs over it, it becomes four, they glide to the foes, wrap once round each, the letters light up one by one, and they burn from below with a clean gold edge. */
    private static void offerings(MagicMesh m, float t) {
        if (t < 1 || t > 45) return;
        handAt(key(t, PULL_ARM)); int n = Math.max(1, count(m, OFFERED, 4)); final int P = 23;
        for (int i = 0; i < n; i++) {
            float fx = m.places == 0 ? 0 : spot(m, OFFERED, i, 0), fy = m.places == 0 ? 0 : spot(m, OFFERED, i, 1), fz = m.places == 0 ? 7 : spot(m, OFFERED, i, 2), far = 1.22f * len(fx, 0, fz) + 1.2f, late = i * 0.5f, whole = far + PAPER_LONG;
            float head = 3.4f * smooth((t - 1) / 6) + (whole - 3.4f) * smooth((t - 6.5f - late) / 10.5f), tail = Math.max(0, head - PAPER_LONG), eaten = clamp((t - 19 - late * 2) / 19); if (eaten >= 1) continue;
            float lit = smooth((t - 15 - late) / 8), grow = Math.min(1, head / PAPER_LONG); eaten = eaten * eaten * 0.4f + eaten * 0.6f;
            for (int pass = 0; pass < 2; pass++) {
                for (int k = 0; k <= P; k++) {
                    float f = k / (float) P; strip(head - PAPER_LONG * (1 - f), fx, fy, fz, far, i, t); way(wx, wy, wz, tx, ty, tz, 1.75f * Math.min(1, 0.45f + grow));
                    if (pass == 1 && eaten > 0.01f && k == Math.round(P * eaten)) for (int j = 0; j < 3; j++) tongue(wx, wy - 0.15f, wz, 0.30f * (j - 1), 1.75f - 0.4f * Math.abs(j - 1), 0.12f * (j - 1), 0.36f - 0.06f * j, i * 3 + j, 1);
                }
                from = eaten; glow = pass == 0 ? AMBER : 0xFFFFF0B0; if (pass == 0) { bright = 0.92f; warmA = warmB = 0.10f * lit; } else { bright = 1; to = Math.max(0.001f, smooth((t - 2) / 7)); warmA = lit * 1.6f; warmB = lit * 1.6f - 0.6f; }
                bend(m, pass == 0 ? VestalModels.PAPER : VestalModels.SCRIPT, 3); fresh();
            }
            if (lit > 0) m.halo(fx, fy + 1.4f, fz, 0.4f, 2.0f, alpha(AMBER, 0.45f * lit * (1 - eaten)));
            if (t > 23) for (int k = 0; k < 6; k++) { float g = frac(t * 0.045f + k * 0.167f), a = k * 2.1f + i + g * 2, on = sin(g * PI) * clamp((45 - t) / 5); m.sprite(k % 2 == 0 ? SPARK : SOFT, false, fx + cos(a) * (0.5f + g), fy + 0.8f + 2.8f * g, fz + sin(a) * (0.5f + g), k % 2 == 0 ? 0.13f : 0.07f, a, alpha(k % 2 == 0 ? AMBER : SOOT, on)); }
        }
        burn(m, t);
    }

    // ------------------------------------------------------------------ Temple Censer
    private static final float[] STICK_ARM = {0, 46, 7, 128, 10, 130, 16, 74, 46, 78, 55, 56, 62, 46};
    /** Incense is lit between the fingers; a bronze censer taller than a man comes down with a clang, lifts its lid, and heavy red smoke pours out, falls, and rolls low round the foes' legs with curling ends, now and then with a bird in it; then the lid closes. */
    private static void censer(MagicMesh m, float t) {
        if (t < 1 || t > 61) return;
        final float Z = 8, C = Z + 1.7f, S = 1.55f; handAt(key(t, STICK_ARM)); float held = span(t, 1, 4, 52, 59);
        for (int i = 0; i < 3; i++) {
            aim(A, 0.34f, handY + 0.02f, handZ + 0.05f, 0.34f * (i - 1), 1, 0.15f, 0, 0.72f * held); if (held > 0.05f) put(m, VestalModels.STICK, A);
            float x = A[9] + A[3] * A[12], y = A[10] + A[4] * A[12], z = A[11] + A[5] * A[12]; for (int k = 0; k <= 7; k++) { float f = k / 7f; m.point(x + 0.10f * sin(t * 0.2f + i - f * 5) * f, y + 1.1f * f, z + 0.12f * cos(t * 0.17f + i - f * 4) * f, 0.02f + 0.05f * f, alpha(0xFFE9DCD0, 0.75f * held * (1 - f))); } m.ribbon(SOFT, false, 1, 0);
        }
        m.hold(Z); float drop = clamp((t - 8) / 7), y = 7.5f * (1 - drop * drop), away = clamp((t - 55) / 6), jolt = span(t, 15, 15.6f, 15.6f, 20) * sin(t * 3.1f), open = span(t, 16, 21, 46, 52);
        if (t > 8) {
            pool(m, false, 0, C, 2.6f, alpha(SOOT, 0.7f * drop * (1 - away)));
            frame(A, 0, y, C, PI + 0.35f, 0, 0.02f * jolt, S); hot = 0.5f * (1 - smooth((t - 8) / 6)) + 0.4f * away; tone = GOLD; gone = Math.max(1 - smooth((t - 8) / 4), away); put(m, VestalModels.CENSER, A); on(B, A, 0, 1.84f + 0.24f * open + 0.05f * Math.abs(jolt), -0.12f * open, 0, 0.16f * open, 0.03f * jolt); put(m, VestalModels.LID, B); hot = gone = 0;
            if (t > 15 && t < 23) for (int i = 0; i < 8; i++) { float a = i * TAU / 8 + 0.2f, f = (t - 15) / 8; m.sprite(CLOUD, false, sin(a) * (1.5f + 1.9f * f), 0.3f + 0.4f * f, C + cos(a) * (1.5f + 1.9f * f), 0.55f + 0.5f * f, a, alpha(0xFFB49A84, 0.7f * (1 - f))); }
        }
        if (t > 16) {
            float ember = open * (0.8f + 0.2f * sin(t * 0.5f)); if (ember > 0.02f) for (int i = 0; i < 5; i++) { float a = i * TAU / 5; tongue(sin(a) * 0.55f, 2.35f, C + cos(a) * 0.55f, sin(a) * 0.65f, 1.35f * ember, cos(a) * 0.65f, 0.42f, i, ember); } burn(m, t);
            for (int i = 0; i < 9; i++) {                                                           // the smoke falls over the rim like heavy cloth
                float a = i * TAU / 9 + 0.2f, reach = smooth((t - 16 - (i * 4 % 9) * 0.4f) / 6), left = smooth((t - 45 - (i % 3)) / 7); if (reach < 0.03f || left > 0.97f) continue;
                for (int k = 0; k <= 7; k++) { float f = mix(left * 0.9f, reach, k / 7f), r = 1.20f + 0.85f * sin(f * 1.57f), h = mix(3.05f, 0.45f, f * f) + 0.30f * sin(f * PI), b = a + 0.1f * sin(t * 0.13f + i); m.point(sin(b) * r, h, C + cos(b) * r, 0.40f + 0.45f * f, alpha(blend(0xFFF0A860, 0xFF9A3428, f), 0.85f * clamp(k * 0.8f + 0.3f) * (1 - left))); }
                m.ribbon(SMOKE, false, 0.6f, -t * 0.03f);
            }
            int puffs = m.some(46, 26); for (int layer = 0; layer < 3; layer++) for (int i = 0; i < puffs; i++) {      // and rolls away low over the ground in one mass: dark red below, lighter where the coals shine on it
                if (layer == 2 && i % 2 == 1) continue; float s = t - 17 - i * 20f / puffs, f = s / 24; if (f <= 0 || f >= 1) continue;
                float a = i * 2.4f + 0.35f * f, r = 1.5f + 4.0f * ease(f * 0.85f) * (0.62f + 0.38f * rnd(i, 32)), q = (0.60f + 0.85f * ease(f * 1.5f) + 1.1f * f * f) * (0.85f + 0.3f * rnd(i, 33)), big = q * (layer == 0 ? 1.25f : layer == 1 ? 0.95f : 0.60f), h = Math.max(big * 0.86f, q * (0.70f + 0.26f * layer) + 0.10f * sin(t * 0.2f + i));
                m.sprite(layer == 1 ? CLOUD : layer == 0 ? SMOKE : SOFT, false, sin(a) * r, h, C + cos(a) * r, big, -s * 0.04f * (i % 2 == 0 ? 1 : -1) + i, alpha(layer == 0 ? blend(0xFF74302A, 0xFF6A4A46, f) : layer == 1 ? blend(0xFFC8603A, 0xFFA07A6C, f) : 0xFFFFC070, (layer == 0 ? 0.80f : layer == 1 ? 0.55f : 0.45f) * span(f, 0, 0.12f, layer == 2 ? 0.25f : 0.38f, 1)));
            }
            for (int i = 0; i < 2; i++) { float f = (t - 24 - i * 11) / 17; if (f <= 0 || f >= 1) continue; float a = 2.2f + i * 2.4f + f * 0.9f, r = 2.9f; EYE[0] = m.eye(0); EYE[2] = m.eye(2); face(A, sin(a) * r, 1.3f + 1.9f * f, C + cos(a) * r, 1.5f + 0.3f * f, 0.2f * sin(f * 6)); hot = 0.60f; tone = 0xFFD8743E; gone = 1 - 0.95f * sin(f * PI); put(m, VestalModels.PICTURE, A); hot = gone = 0; }
        }
        m.hold(-1);
    }
    /** A frame that looks at the eye and stands upright. */
    private static void face(float[] o, float x, float y, float z, float size, float roll) { frame(o, x, y, z, (float) Math.atan2(EYE[0] - x, EYE[2] - z), 0, roll, size); }
    private static final float[] EYE = new float[3];

    // ------------------------------------------------------------------ Burning Sleeves
    /** The hems glow; a swing to the left, one to the right, and each throws a broad white band of silk in slow folds; half way it turns to gold fire from its far end; the two cross before the foes, sink, and burn out. */
    private static void sleeves(MagicMesh m, float t) {
        if (t <= 0 || t >= 42) return;
        float hem = span(t, 2, 5, 16, 22); if (hem > 0) for (int s = -1; s < 2; s += 2) for (int k = 0; k < 2; k++) tongue(s * (0.42f + 0.10f * k), 0.72f, 0.30f + 0.12f * k, s * 0.05f, 0.50f * hem, 0.05f, 0.12f, k + s, hem);
        for (int b = 0; b < 2; b++) {
            float s = t - 6.5f - b * 8, side = b == 0 ? 1 : -1; if (s <= 0) continue;
            float out = ease(s / 6.5f), loose = smooth((s - 5) / 9), sink = smooth((s - 9) / 15), fire = smooth((s - 3) / 8), eaten = smooth((s - 14) / 11.5f); if (eaten >= 0.99f) continue;
            for (int k = 0; k <= 12; k++) {
                float f = k / 12f, g = f * out, fold = 0.62f * sin(f * 8.2f - s * 0.30f + b * 2) * (0.25f + 0.75f * f) * out, x = side * mix(0.55f, -2.5f, g) + side * 0.5f * loose, z = 0.55f + 6.1f * g + 0.9f * loose, l = 0.90f;
                way(x + fold * l, 1.15f + (0.75f + 1.1f * sin(g * PI) ) * out - 0.85f * sink + 0.42f * sin(f * 7 - s * 0.24f + b) * out, z + fold * 0.45f * side, 0.75f * sin(f * 7 - s * 0.25f), 1, 0.45f * cos(f * 5 + b), mix(0.35f, 1.55f, smooth(s / 5) * (0.35f + 0.65f * smooth(f * 2.5f))));
                if (fire > 0.05f && k % 2 == 1 && f > eaten && f > 1.15f - fire * 1.2f) tongue(x + fold * l, 1.35f + (0.75f + 1.1f * sin(g * PI)) * out - 0.85f * sink, z + fold * 0.45f * side, 0.12f * side, 1.75f * fire, -0.35f, 0.40f, k * 1.3f + b, fire * clamp((f - eaten) * 6));
            }
            from = eaten; warmB = fire * 1.1f; warmA = fire * 1.5f - 0.55f; glow = blend(0xFFFFC44A, 0xFFF07A20, sink); bright = 0.97f; bend(m, VestalModels.SILK, 6); fresh();
        }
        burn(m, t);
    }

    // ------------------------------------------------------------------ Lifted by the Shoulders
    private static final float[] LIFT_ARM = {0, 46, 3, 56, 9, 38, 24, 36, 31, 54, 36, 46}, LIFT = {0, 0, 3, 0, 8, 0.95f, 24, 1.05f, 31, 0, 36, 0};
    /** The bird looks up from the bowl, spreads its wings and is as large as an eagle; it holds them by the shoulders, one deep beat, and they fly low over the ground with its plumes behind; it sets them down softly and is small again. */
    private static void lifted(MagicMesh m, float t) {
        if (t < 1 || t > 35) return;
        float lift = key(t, LIFT), big = smooth((t - 2) / 5) * (1 - smooth((t - 28) / 5)); bowlAt(key(t, LIFT_ARM)); bowlY += lift; bowl(m, 0);
        float beat = key(t, BEAT); BIRD.rest(); BIRD.place(0, mix(bowlY + 0.42f, lift + 3.28f, big), mix(bowlZ, -0.22f, big), 0, mix(0.75f, 0.16f, big), 0, mix(0.60f, 2.65f, big)); BIRD.neck = mix(1.45f, 0.72f, big); BIRD.head = 0.25f * span(t, 0, 2, 4, 8);
        BIRD.flap = mix(0.45f, beat, big); BIRD.tip = mix(0.35f, 0.55f * key(t - 1.5f, BEAT), big); BIRD.open = mix(0.35f, -0.05f, big); BIRD.legs = 1.34f * smooth(big * 2 - 0.8f); BIRD.apart = 0.40f * big; BIRD.plumes = 3; BIRD.tail = mix(0.30f, 0.62f, big); BIRD.fy = -0.10f; BIRD.fz = -1; BIRD.curl = 0.1f; BIRD.fan = 0.7f; hot = 0.5f * span(t, 1, 4, 5, 9); tone = PALE; phoenix(m, t); hot = 0;
        float glow = span(t, 1, 3, 6, 9); if (glow > 0) m.halo(0, 1.7f + lift, 0.5f, 0.2f, 1.3f, alpha(GOLD, 0.6f * glow));
        float fast = span(t, 6, 10, 22, 30); pool(m, false, 0, -0.2f, 2.4f, alpha(SOOT, 0.55f * big));
        if (fast > 0.02f) for (int i = 0; i < 6; i++) {
            float s = i % 2 == 0 ? 1 : -1, x = s * (0.9f + 0.75f * (i / 2)), y = lift + 3.45f + 0.4f * beat * (i / 2) - 0.35f * (i / 2 == 0 ? 1 : 0); for (int k = 0; k <= 9; k++) { float f = k / 9f; m.point(x + s * 0.25f * f + 0.14f * sin(t * 0.4f + i - f * 5) * f, y + 0.2f * sin(t * 0.33f + i * 2 - f * 6) * f, -0.5f - 4.6f * f * fast, (0.20f + 0.14f * (i % 3)) * (1 - 0.8f * f), alpha(blend(i / 2 == 1 ? VERMILION : AMBER, RED, f), 0.85f * fast * (1 - f) * clamp(k * 0.7f))); } m.ribbon(RIBBON, false, 1, -t * 0.06f);
        }
    }
    private static final float[] BEAT = {0, 0.5f, 5, 1.05f, 7, 1.05f, 12, -0.45f, 18, 0.30f, 24, 0.22f, 27, 0.8f, 31, -0.1f};

    // ------------------------------------------------------------------ Eggshell
    /** Thin painted lines grow from the ground up in the shape of an egg, and a painted shell closes along them piece by piece; light glows through it with the shadow of a bird; a tap, its top is lifted off like a hat, and the shell falls outwards. */
    private static void eggshell(MagicMesh m, float t) {
        if (t <= 0 || t >= 56) return;
        final float S = 1.2f, D = 0.30f; float line = smooth((t - 0.5f) / 7), hat = smooth((t - 29) / 8), fall = clamp((t - 38) / 14), breath = span(t, 14, 18, 26, 30) * (0.75f + 0.25f * sin(t * 0.55f)), tap = span(t, 27, 27.5f, 28, 30) * sin(t * 6);
        pool(m, false, 0, 0, 2.6f, alpha(SOOT, 0.55f * span(t, 4, 14, 42, 54)));
        float on = 1 - smooth((t - 12) / 5); if (on > 0.02f) for (int i = 0; i < 6; i++) {            // the lines, a brush runs up each of them
            float a = i * TAU / 6 + 0.26f; for (int k = 0; k <= 12; k++) { float f = k / 12f * line, h = 3.5f * f, r = egg(f) + 0.03f; m.point(sin(a) * r * S, Math.max(0.03f, h * S - D), cos(a) * r * S, 0.19f + 0.06f * (k == 12 ? 1 : 0), alpha(k > 10 ? AMBER : RED, on)); } m.ribbon(SOFT, false, 1, 0);
        }
        for (int i = 0; i < 6; i++) {
            float in = smooth((t - 4 - (i * 5 % 6) * 1.0f) / 4), a = (i + 0.5f) * TAU / 6, out = 0.65f * (1 - in), lean = 1.45f * fall * fall * (0.85f + 0.3f * rnd(i, 41)); if (in <= 0.02f) continue;
            piece(A, S, a, out + 0.5f * fall, 0.25f * (1 - in) - D, lean + 0.02f * tap, 0.95f); hot = 0.75f * (1 - in) + 0.55f * breath; tone = in < 1 ? GOLD : 0xFFFFC050; gone = Math.max(0.9f * (1 - in), clamp((t - 48 - rnd(i, 42) * 2) / 6)); put(m, SHELLS[i], A);
        }
        float cap = smooth((t - 9.5f) / 4); if (cap > 0.02f && t < 54) { frame(A, 0, 1.1f * (1 - cap) - D + 0.03f * tap + (1.35f * hat - 3.2f * fall * fall) , -1.5f * hat - 1.2f * fall, 0, 0.55f * hat + 1.1f * fall, 0.10f * tap, S); hot = 0.75f * (1 - cap) + 0.55f * breath; tone = cap < 1 ? GOLD : 0xFFFFC050; gone = Math.max(0.9f * (1 - cap), clamp((t - 47) / 6)); put(m, VestalModels.SHELL_CAP, A); }
        hot = gone = 0;
        if (breath > 0.02f) {                                                                                      // the shadow of the bird on the lit shell, on the side one looks at
            float a = (float) Math.atan2(m.eye(0), m.eye(2)), beat = 0.10f * sin(t * 0.5f); int c = alpha(0xFF2C0C03, 0.90f * breath);
            for (int w = -1; w < 2; w += 2) for (int k = 0; k < 4; k++) shade(m, a, w * 0.05f, 1.65f, 0.20f, w * (0.46f + 0.05f * k), 1.98f - 0.20f * k + beat, 0.20f, w * (0.84f + 0.05f * k), 2.50f - 0.36f * k + 2 * beat, 0.05f, c);
            shade(m, a, 0, 1.10f, 0.12f, 0, 1.50f, 0.32f, 0.03f, 2.00f, 0.13f, c); shade(m, a, 0.03f, 1.90f, 0.14f, 0.05f, 2.25f, 0.11f, -0.26f, 2.38f, 0.03f, c);
            for (int k = -1; k < 2; k++) shade(m, a, k * 0.04f, 1.25f, 0.10f, k * 0.20f, 0.90f, 0.10f, k * 0.44f, 0.52f, 0.17f, c);
        }
        if (t > 29) { float f = span(t, 29, 35, 42, 54); m.halo(0, 2.2f, 0, 0.6f, 2.8f, alpha(AMBER, 0.6f * f)); for (int i = 0; i < 10; i++) { float g = clamp((t - 29 - i * 0.7f) / 15), a = i * 2.4f; if (g <= 0 || g >= 1) continue; m.streak(RIBBON, false, sin(a) * (0.5f + 1.7f * g), 2.3f + 2.4f * g - 0.7f * g * g, cos(a) * (0.5f + 1.7f * g), sin(a) * 0.35f, 0.75f * (1 - g), cos(a) * 0.35f, 0.09f, alpha(VERMILION, 0), alpha(GOLD, sin(g * PI))); } }
    }
    /** One stroke of the shadow on the shell, through three places with a width each; x is to the side as one looks at the shell from the angle {@code a}. */
    private static void shade(MagicMesh m, float a, float x0, float y0, float w0, float x1, float y1, float w1, float x2, float y2, float w2, int argb) {
        for (int i = 0; i < 3; i++) {
            float x = i == 0 ? x0 : i == 1 ? x1 : x2, y = i == 0 ? y0 : i == 1 ? y1 : y2, w = i == 0 ? w0 : i == 1 ? w1 : w2, dx = i == 0 ? x1 - x0 : i == 1 ? x2 - x0 : x2 - x1, dy = i == 0 ? y1 - y0 : i == 1 ? y2 - y0 : y2 - y1, l = Math.max(1e-3f, len(dx, dy, 0));
            for (int e = -1; e < 2; e += 2) { float X = x + e * dy / l * w, Y = y - e * dx / l * w, r = egg((Y + 0.3f) / 4.2f) * 1.2f + 0.08f, z = (float) Math.sqrt(Math.max(0.05f, r * r - X * X)); m.node(sin(a) * z + cos(a) * X, Y, cos(a) * z - sin(a) * X, 0.5f + 0.17f * e, 0.5f, argb); }
        }
        m.net(SOFT, false, 2);
    }
    private static final Props.Model[] SHELLS = {VestalModels.SHELL0, VestalModels.SHELL1, VestalModels.SHELL2, VestalModels.SHELL3, VestalModels.SHELL4, VestalModels.SHELL5};
    /** How wide the egg is at a part of its height. */
    private static float egg(float f) { return 1.28f * (float) Math.sqrt(Math.max(0, 1 - (f < 0.414f ? (0.414f - f) * (0.414f - f) / 0.1714f : (f - 0.414f) * (f - 0.414f) / 0.3434f))); }
    /** A piece of the shell that stands at the angle {@code a}: moved out, up, and leaned outwards round its foot at the radius {@code foot}. */
    private static void piece(float[] o, float size, float a, float out, float up, float lean, float foot) {
        float sx = cos(a), sz = -sin(a), fx = sin(a), fz = cos(a), c = cos(lean), s = sin(lean);        // turned round the tangent (sx, 0, sz) so that its top goes out along (fx, 0, fz)
        o[0] = c * fx * fx + sx * sx; o[1] = -s * fx; o[2] = c * fx * fz + sx * sz; o[3] = s * fx; o[4] = c; o[5] = s * fz; o[6] = c * fz * fx + sz * sx; o[7] = -s * fz; o[8] = c * fz * fz + sz * sz;
        float px = fx * foot * size, pz = fz * foot * size; o[9] = px - (o[0] * px + o[6] * pz) + fx * out; o[10] = up - (o[1] * px + o[7] * pz); o[11] = pz - (o[2] * px + o[8] * pz) + fz * out; o[12] = size;
    }

    // ------------------------------------------------------------------ Sky Lanterns
    private static final float[] BLOW_ARM = {0, 46, 3, 66, 7, 66, 12, 52, 18, 82, 36, 86, 47, 62, 56, 46};
    /** A breath on the coals, a small flame jumps onto a wick, more of them go to the friends; paper lanterns fill with light, rise slowly from the hands and beside each friend, sway, and go out one by one high above. */
    private static void lanterns(MagicMesh m, float t) {
        if (t <= 0 || t >= 56) return;
        bowlAt(key(t, BLOW_ARM)); int n = count(m, CALLED, 4), each = n == 0 ? 0 : Math.max(1, Math.min(2, 6 / n)), all = 3 + (n == 0 ? 4 : each * n);
        float breath = span(t, 3, 4, 6, 9); if (breath > 0) for (int i = 0; i < 4; i++) { float f = frac(t * 0.2f + i * 0.25f); m.streak(SOFT, false, (i - 1.5f) * 0.05f, 1.62f - 0.22f * f, 0.32f + 0.25f * f, 0, -0.12f, 0.16f, 0.05f, alpha(WHITE, 0), alpha(WHITE, breath * sin(f * PI) * 0.8f)); }
        for (int i = 0; i < all; i++) {
            boolean own = i < 3; int j = own ? 0 : (i - 3) / Math.max(1, each), side = own ? i - 1 : (i - 3) % 2 == 0 ? 1 : -1; float x, z, y0, late = own ? i * 1.6f : 0.6f + (i - 3) * 0.5f;
            if (own || n == 0) { float a = own ? i * 0.95f - 0.95f : i * TAU / 4 + 0.5f, r = own ? 1.05f : 2.4f; x = sin(a) * r; z = own ? 0.55f + cos(a) * 0.75f : cos(a) * r; y0 = own ? 0.95f : 0.15f; } else { x = spot(m, CALLED, j, 0) + side * 0.95f; z = spot(m, CALLED, j, 2) + 0.35f * side; y0 = spot(m, CALLED, j, 1) + 0.15f; }
            float s = t - 6 - late, jump = clamp(s / 5), fill = smooth((s - 3.5f) / 5.5f), up = Math.max(0, s - 8), out = clamp((t - 41 - (i * 5 % all) * 1.5f) / 3.2f); if (s <= 0 || out >= 1) continue;
            float h = y0 + 0.0085f * up * up * (up < 12 ? 1 : 0) + (up >= 12 ? 1.224f + 0.204f * (up - 12) : 0) * (0.85f + 0.3f * rnd(i, 51)), sway = 0.28f * sin(t * 0.12f + i * 1.9f) * clamp(up / 8), size = (own ? 1.05f : 1.0f) * fill * mix(1, 0.55f, clamp((up - 8) / 26));
            if (jump < 1) { float f = jump, px = mix(0, x, f), py = mix(bowlY + 0.45f, y0 + 0.3f, f) + 1.3f * sin(f * PI), pz = mix(bowlZ, z, f); tongue(px, py - 0.12f, pz, -x * 0.10f, 0.50f, 0.05f, 0.14f, i, 1); }
            if (fill > 0.03f) {
                frame(A, x + sway, h, z + 0.6f * sway, i * 1.3f + t * 0.012f, 0.10f * sin(t * 0.11f + i), 0.12f * cos(t * 0.12f + i * 1.9f) * clamp(up / 8), size); float lit = fill * (1 - out); hot = 0.40f * lit * (0.9f + 0.1f * sin(t * 0.6f + i * 3)); tone = 0xFFFFC860; gone = clamp(out * 1.6f - 0.6f); bright = 1; put(m, VestalModels.LANTERN, A); hot = gone = 0;
                m.halo(A[9], h + 0.75f * size, A[11], 0.5f * size, 1.5f * size, alpha(AMBER, 0.55f * lit)); if (out <= 0 && own) tongue(A[9], h - 0.06f * size, A[11], 0, 0.42f * size, 0, 0.13f * size, i * 1.7f, lit); else if (out > 0) m.sprite(SOFT, false, A[9], h + 1.5f * size + out, A[11], 0.18f + 0.2f * out, 0, alpha(0xFFB8A89C, 0.6f * (1 - out)));
            }
        }
        burn(m, t);
    }
}
