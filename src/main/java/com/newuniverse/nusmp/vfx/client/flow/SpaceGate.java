package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** The one builder of all gates. As Finral opens them (episodes 80, 109): the air is slit and pulled open, inside grey-white cloud turns in shells one behind the other, far in the middle lies the other place, the rim is torn and burns white and blue. */
final class SpaceGate {
    static final int KIT = picture("magic_kit_spatial"), OWN = picture("magic_own_spatial");
    static final int WHITE = 0xFFFFFFFF;
    static final float TAU = 6.2832f, PI = 3.1416f, PX = 1f / 1024, KX = 1f / 512;
    /** The colours of a gate: its burning rim, the light round it, the deep glow behind both; the cloud from the front shell to the last. */
    static final int[] FINRAL = {0xFFFFFFFF, 0xFFEAF2FA, 0xFF8FA8CC, 0xFFAEB3BD, 0xFF626874, 0xFF2C3039, 0xFF12141A};
    /** Black matter (Valtos): the same gate, its cloud and smoke black, a dull violet light in the cut. */
    static final int[] VALTOS = {0xFF5E4A8A, 0xFF1C1226, 0xFF24143A, 0xFF4B3D5E, 0xFF2A2036, 0xFF120C1A, 0xFF040206};
    private static int night = 0xFF2A3A60;
    private static final int DARK = 0xFF10182A;
    private static final int MOST = 48;
    private static int SEG = 24, RINGS = 4;
    /** The two colours of the other place. */
    private static final int sky = 0xFFABC9FF, ground = 0xFF5C8A38;
    private static final float[] Q = new float[20], F = new float[10], O = new float[MOST + 1];
    private static final int[] C = new int[4];
    private static float ry, rz, ex, ey, ez, face;                             // half height and half width now, the eye as the gate sees it, the side it is on

    private static float ox, oz, ca = 1, sa, vx, vy, vz; private static boolean lies;
    /** Everything after this stands at (x, z), its face turned by {@code a}; {@code flat} lays it down: then "off its face" is upwards. */
    static void stand(MagicMesh m, float x, float z, float a, boolean flat) { ox = x; oz = z; ca = cos(a); sa = sin(a); lies = flat; float dx = m.eye(0) - x, dz = m.eye(2) - z; vx = flat ? m.eye(1) : dx * ca + dz * sa; vy = flat ? dx : m.eye(1); vz = flat ? dz : dz * ca - dx * sa; }
    private static void nod(MagicMesh m, float x, float y, float z, float u, float v, int c) { if (lies) m.node(ox + y, x, oz + z, u, v, c); else m.node(ox + x * ca - z * sa, y, oz + x * sa + z * ca, u, v, c); }
    private static void look(float x, float y, float z) { float dx = vx - x, dy = vy - y, dz = vz - z, l = Math.max(1e-3f, len(dx, dy, dz)), h = len(dx, 0, dz); dx /= l; dy /= l; dz /= l; float ax = h < 1e-3f ? 1 : dz * l / h, az = h < 1e-3f ? 0 : -dx * l / h; F[3] = ax; F[4] = 0; F[5] = az; F[6] = dy * az; F[7] = dz * ax - dx * az; F[8] = -dy * ax; }
    static float len(float x, float y, float z) { return (float) Math.sqrt(x * x + y * y + z * z); }
    private static void pane(MagicMesh m, int tex, boolean light, float x, float y, float z, float ax, float ay, float az, float bx, float by, float bz, float u, float v, float w, float h, int col, float left) {
        if (left < 0.02f) return; float k = tex == KIT ? KX : PX; for (int i = 0; i < 4; i++) { float a = i == 0 || i == 3 ? -1 : 1, b = i < 2 ? -1 : 1; float X = x + ax * a + bx * b, Y = y + ay * a + by * b, Z = z + az * a + bz * b; Q[i * 5] = lies ? ox + Y : ox + X * ca - Z * sa; Q[i * 5 + 1] = lies ? X : Y; Q[i * 5 + 2] = lies ? oz + Z : oz + X * sa + Z * ca; Q[i * 5 + 3] = (a < 0 ? u + 0.3f : u + w - 0.3f) * k; Q[i * 5 + 4] = (b < 0 ? v + h - 0.3f : v + 0.3f) * k; C[i] = alpha(col, left); } m.face(tex, light, Q, C);
    }
    /** A line that turns to the eye: deep glow, on it the bright core, pointed at both ends. */
    private static void wire(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float w, int glow, int col, float left) {
        float dx = (x1 - x0) / 2, dy = (y1 - y0) / 2, dz = (z1 - z0) / 2, x = x0 + dx, y = y0 + dy, z = z0 + dz, px = vx - x, py = vy - y, pz = vz - z, d = len(px, py, pz), sx = dy * pz - dz * py, sy = dz * px - dx * pz, sz = dx * py - dy * px, l = len(sx, sy, sz); if (l < 1e-4f || left < 0.02f) return; w = Math.max(w, d * 0.0030f) / l; float g = w * 4.5f;
        pane(m, OWN, false, x, y, z, dx, dy, dz, sx * g, sy * g, sz * g, 768, 320, 256, 32, glow, 0.7f * left); w *= 2.4f; pane(m, OWN, false, x, y, z, dx, dy, dz, sx * w, sy * w, sz * w, 768, 320, 256, 32, col, left);
    }
    private static void glint(MagicMesh m, float x, float y, float z, float half, float turn, int u, int v, int size, boolean light, int col, float left) { if (half < 0.004f || left < 0.02f) return; look(x, y, z); float c = cos(turn) * half, s = sin(turn) * half; pane(m, OWN, light, x, y, z, F[3] * c + F[6] * s, F[7] * s, F[5] * c + F[8] * s, F[6] * c - F[3] * s, F[7] * c, F[8] * c - F[5] * s, u, v, size, size, col, left); }

    /** How far the hole reaches at a turn round its rim: uneven, and alive. */
    static float edge(float a, float t) { return 0.98f + 0.06f * sin(3 * a + 0.11f * t) + 0.055f * sin(5 * a - 0.13f * t + 1) + 0.05f * Math.abs(sin(5.5f * a + 0.06f * t)) + 0.03f * sin(11 * a + 0.31f * t); }
    /** A shell of cloud `deep` blocks behind the opening, whichever side one looks from. It is worked out where it stands and drawn in the opening where the eye sees it, so it has true depth. `big` = its size against the opening. */
    private static void shell(MagicMesh m, float x, float y, float z, float t, float deep, float big, float turn, int near, int far, float left, int step) {
        float q = 1 + Math.min(deep / ex, 0.8f / Math.max(0.05f, Math.abs(ez))), off = face * (0.004f + 0.004f * step), c = cos(turn), s = sin(turn);
        for (int i = 0; i <= SEG; i++) { float a = TAU * i / SEG, e = O[(i % SEG) * MOST / SEG]; for (int j = 0; j <= RINGS; j++) { float f = j / (float) RINGS, Y = sin(a) * ry * e * f, Z = cos(a) * rz * e * f, u = (ez + (Z - ez) * q) / (Math.max(rz, 0.2f) * big), v = (ey + (Y - ey) * q) / (ry * big), l = len(u, v, 0); if (l > 0.98f) { float k = Math.max(0.35f, 1.96f - l) / l; u *= k; v *= k; l = 0.98f; } nod(m, x + off, y + Y, z + Z, (256 + 255 * (u * c - v * s)) * PX, (256 - 255 * (u * s + v * c)) * PX, alpha(blend(far, near, clamp(l * 1.1f - 0.1f)), left)); } }
        m.net(OWN, false, RINGS + 1);
    }
    /** The other place, far behind the opening; towards the rim it is drawn long and turned, as light is that has to go round a bend. */
    private static void beyond(MagicMesh m, float x, float y, float z, float t, float clear) {
        for (int i = 0; i <= SEG; i++) { float a = TAU * i / SEG, e = O[(i % SEG) * MOST / SEG]; for (int j = 0; j <= RINGS; j++) { float f = j / (float) RINGS, w = 0.9f * f * f * f, b = a + w, h = f * (1 + 0.5f * f * f), Y = sin(b) * ry * e * h, Z = cos(b) * rz * e * h, d = ex + 1.2f, u = (Z - ez) / d * face, v = (Y - ey) / d; nod(m, x + face * 0.002f, y + sin(a) * ry * e * f, z + cos(a) * rz * e * f, clamp(0.5f + u * 0.78f + 0.01f * sin(t * 0.10f + 5 * f)) * 0.996f + 0.002f, Math.max(0.003f, Math.min(0.497f, 0.262f - v * 0.42f)) + 0.25f, blend(blend(night, WHITE, clear), 0xFF33466E, 0.35f * f * f)); } }
        m.net(KIT, false, RINGS + 1);
    }
    /** The burning rim: once in the plane of the gate, once standing off it to both sides, so that it is a wreath from every side. */
    private static void rim(MagicMesh m, float x, float y, float z, float t, float in, float out, float lean, int turns, float slide, int col, float left) { rim(m, x, y, z, t, in, out, lean, turns, slide, col, left, 513, 639, false); }
    private static void rim(MagicMesh m, float x, float y, float z, float t, float in, float out, float lean, int turns, float slide, int col, float left, float v0, float v1, boolean light) {
        int n = SEG * 2; for (int i = 0; i <= n; i++) { float a = TAU * i / n, e = O[(i % n) * MOST / n], w = ry / (ry + 0.6f), cy = sin(a), cz = cos(a), nz = rz < 0.12f ? cz * (0.25f + 6 * rz) : cz, ny = cy; for (int j = 0; j < 2; j++) { float o = j == 0 ? in : out * (rz < 0.3f ? 0.35f + 2.1f * rz : 1); nod(m, x + lean * (j == 0 ? 0 : out), y + cy * ry * e + ny * o * (lean == 0 ? 1 : 0.45f), z + cz * rz * e + nz * o * (lean == 0 ? 1 : 0.45f), (turns * i / (float) n + slide), (j == 0 ? v1 : v0) * PX, alpha(col, left)); } }
        m.net(OWN, light, 2);
    }
    /** How high and wide the hole is now; the bend of the picture round it (a client step in the game) asks the same. */
    static void size(float t, float dur, float H, float W) {
        float cut = smooth(t / 2.2f), u = t - 3, open = u <= 0 ? 0 : 1 - (float) Math.exp(-u * 0.38f) * cos(u * 0.62f), rest = dur - t, shut = clamp((rest - 9) / 4.5f); shut = shut * shut; open *= shut; ry = H * cut * (0.90f + 0.10f * open) * (shut < 0.02f ? clamp((rest - 6) / 3) : 1); rz = W * open;
    }
    static float half(boolean up) { return up ? ry : rz; }
    /** The whole gate: slit, pulled open, standing, shut again. Lasts as long as it is told; opening takes 14 ticks, the end 16. */
    static void gate(MagicMesh m, float gx, float g, float gz, float t, float dur, float H, float W, int[] ink) {
        size(t, dur, H, W); body(m, gx, g, gz, t, dur - t, H, W, ink, 1, true);
    }
    /** A small or short gate: the same one with fewer faces, all of it in {@code dur} ticks. */
    static void quick(MagicMesh m, float g, float t, float dur, float H, float W, int[] ink, boolean pulls) { float k = Math.max(1, 34 / dur); SEG = H < 0.7f ? 10 : 14; RINGS = H < 0.7f ? 2 : 3; size(t * k, dur * k, H, W); body(m, 0, g, 0, t * k, (dur - t) * k, H, W, ink, 0.6f, pulls); SEG = 24; RINGS = 4; }
    static void wide(float high, float broad) { ry = high; rz = broad; }
    /** Only the smoking white rim, for eyes that are just coming out of a gate: {@code high} and {@code broad} are half its size, {@code left} its strength. */
    static void wreath(MagicMesh m, float y, float t, float high, float broad, float left, int[] ink) {
        if (left < 0.03f) return; ry = high; rz = broad; for (int i = 0; i < O.length; i++) O[i] = edge(TAU * i / MOST, t); float s = t * 0.006f; rim(m, -0.02f, y, 0, t, 0.30f, 1.4f, 0, 1, s, DARK, 0.5f * left, 705, 767, false); rim(m, -0.04f, y, 0, t, 0.02f, 1.3f, 0, 1, -s, ink[1], 0.6f * left, 769, 895, false); rim(m, -0.06f, y, 0, t, 0.02f, 0.6f, 0, 2, s, ink[0], left, 769, 895, false); rim(m, -0.08f, y, 0, t, 0.04f, -0.3f, 0, 2, s, ink[0], 0.8f * left, 769, 895, false);
    }
    /** The smallest gate, for swarms: a ragged hole that looks along (dx, dy, dz), one shell of cloud deep in it, smoke round it. */
    static void peep(MagicMesh m, float x, float y, float z, float r, float open, int seed, float t, float dx, float dy, float dz, int[] ink) {
        if (open < 0.03f) return; float l = Math.max(1e-3f, len(dx, dy, dz)), h = Math.max(1e-3f, len(dx, 0, dz)); dx /= l; dy /= l; dz /= l; h /= l; float ax = -dz / h, az = dx / h, bx = -dy * dx / h, by = h, bz = -dy * dz / h, k = r * (0.75f + 0.25f * open), w = r * 0.78f * open; int n = 14;
        for (int o = 0; o < 5; o++) { float side = dx * (m.eye(0) - x) + dy * (m.eye(1) - y) + dz * (m.eye(2) - z) < 0 ? -1 : 1, off = side * 0.004f * o; for (int i = 0; i <= n; i++) { float a = TAU * i / n, e = edge(TAU * (i % n) / n, 3 * seed + 0.3f * t); for (int j = 0; j < 2; j++) { float f = o < 2 ? j : 1 + (j == 0 ? 0 : o == 2 ? 0.85f : o == 3 ? 0.34f : -0.30f), u = cos(a) * e * f * w + (f > 1 ? cos(a) * (f - 1) * (k - w) : 0), v = sin(a) * e * f * k, s = o == 0 ? 0.5f : o == 1 ? (256 + 250 * f * cos(a + 0.12f * t + seed)) * PX : (o < 4 ? 1 : 2) * i / (float) n + 0.02f * t * (o == 3 ? -1 : 1), q = o == 0 ? 0.5f : o == 1 ? (256 + 250 * f * sin(a + 0.12f * t + seed)) * PX : (j == 0 ? 895 : 769) * PX;
            m.node(x + dx * off + ax * u + bx * v, y + dy * off + by * v, z + dz * off + az * u + bz * v, s, q, o == 0 ? ink[6] : o == 1 ? alpha(j == 0 ? ink[5] : ink[3], 0.9f) : alpha(o == 2 ? ink[1] : ink[0], o == 2 ? 0.8f : 0.75f)); } } m.net(o == 0 ? SOFT : OWN, false, 2); }
    }
    /** Air that is bent into a ball, seen without any glass: only where one looks along the bend is it darker. */
    static void bent(MagicMesh m, float x, float y, float z, float r, float left, int c) { if (left < 0.03f) return; m.facing(x, y, z, F); floor = 0.02f; hoop(m, x, y, z, 0, m.some(30, 18), 0.80f * r, r, alpha(c, 0), alpha(c, left)); hoop(m, x, y, z, 0, m.some(30, 18), r, 1.06f * r, alpha(c, left), alpha(c, 0)); floor = -99; }
    /** A gate laid flat on the ground at height {@code g}, round, {@code r} wide. */
    static void lie(MagicMesh m, float g, float t, float dur, float r, int[] ink) { SEG = 16; RINGS = 3; ry = rz = r; body(m, g, -r * 1.02f, 0, t, dur - t, r, r, ink, 0.12f, false); SEG = 24; RINGS = 4; }
    /** The gate as wide open as {@link #ry} and {@link #rz} say. */
    static void body(MagicMesh m, float gx, float g, float gz, float t, float rest, float H, float W, int[] ink, float clear, boolean pulls) {
        night = ink == VALTOS ? 0xFF0C0714 : 0xFF2A3A60; float cut = smooth(t / 2.2f), shut = clamp((rest - 9) / 4.5f); shut = shut * shut; float gone = clamp((rest - 6) / 3), scar = smooth(rest / 6), y = g + H * 1.02f, x = gx, z = gz;
        float ax = vx - x; face = ax < 0 ? -1 : 1; ex = Math.max(0.12f, Math.abs(ax)); ey = vy - y; ez = vz - z;
        for (int i = 0; i < O.length; i++) O[i] = edge(TAU * i / MOST, t); float hot = Math.max(clamp(1 - Math.abs(t - 3.5f) / 3.5f), clamp(1 - Math.abs(rest - 10) / 3)), stand = smooth((t - 4) / 5) * shut;
        if (pulls) ground(m, x, g, z, t, H, W, stand);
        if (rz > 0.03f) { float calm = smooth((t - 9) / 10); beyond(m, x, y, z, t, clear * (0.45f + 0.55f * calm));
            shell(m, x, y, z, t, 4.2f, 2.2f, t * 0.010f + 2, ink[6], ink[5], 0.96f, 1); shell(m, x, y, z, t, 2.0f, 1.7f, t * 0.018f + 4, ink[4], ink[5], 0.85f, 2); shell(m, x, y, z, t, 0.7f, 1.28f, t * 0.028f, ink[3], ink[4], 0.80f, 3); }
        float wide = (0.85f + 0.5f * hot) * Math.min(1.1f, 0.30f + 0.5f * H), flat = clamp((0.42f - Math.abs(ax) / Math.max(0.3f, len(ax, 0, ez))) / 0.26f);
        // a shadow where the picture bends away, on it smoke, on that the soft white light, outwards and inwards
        if (ry > 0.05f) { float on = Math.max(cut * gone, 0.01f), s = t * 0.0035f, q = on * (1 - 0.75f * flat);
            rim(m, x - face * 0.03f, y, z, t, -0.02f, 0.95f * wide, 0, 1, s, DARK, 0.60f * q, 705, 767, false);
            rim(m, x + face * 0.026f, y, z, t, 0.00f, 1.50f * wide, 0, 1, -s, ink[1], 0.42f * q, 769, 895, false); rim(m, x + face * 0.030f, y, z, t, 0.00f, 0.62f * wide, 0, 2, s * 1.7f, ink[0], 0.55f * q, 769, 895, false); rim(m, x + face * 0.032f, y, z, t, 0.03f, -0.28f * Math.min(1, wide), 0, 2, s * 1.3f, ink[0], 0.75f * q, 769, 895, false);
            rim(m, x + face * 0.034f, y, z, t, 0.00f, 0.22f * wide, 0, 3, -s * 2.1f, ink[0], q, 769, 895, false);
            lens(m, x, y, z, t, flat * on, ink); if (rz < 0.25f) wire(m, x, y - ry * 1.15f, z, x, y + ry * 1.15f, z, 0.035f * on, ink[2], ink[0], (1 - rz * 4) * on); }
        crack(m, x, y, z, t, rest, H, W, ink); if (pulls) pulled(m, x, y, g, z, t, H, W, stand, ink);
        // the scar: a thin dark seam that heals from its ends
        if (rest < 9) { float h = H * 0.95f * scar; for (int i = 0; i < 4; i++) { float a = -h + h * i / 2, b = a + h / 2, p = 0.05f * (rnd(i, 7) - 0.5f), q = i == 3 ? 0 : 0.05f * (rnd(i + 1, 7) - 0.5f); wire(m, x, y + a, z + (i == 0 ? 0 : p), x, y + b, z + q, 0.014f, 0xFF0A1330, ink[1], scar); } }
        float ping = clamp(1 - Math.abs(rest - 9) / 2); if (ping > 0) { glint(m, x, y, z, 1.05f * H * ping, 0, 640, 256, 128, true, ink[0], ping); glint(m, x, y, z, 0.63f * H * ping, 0, 512, 256, 128, false, ink[0], ping); }
    }
    /** Seen on its edge the gate is a thin lens in the air: a dark line where the hole is, soft light on both sides of it, thin at both ends. */
    private static void lens(MagicMesh m, float x, float y, float z, float t, float on, int[] ink) {
        if (on < 0.03f) return; float px = vx - x, pz = vz - z, l = Math.max(0.01f, len(px, 0, pz)), sx = -pz / l, sz = px / l, cx = px / l * (rz + 0.1f), cz = pz / l * (rz + 0.1f); int n = 14;
        for (int k = 0; k < 4; k++) { boolean smoke = k == 1 || k == 2; for (int i = 0; i <= n; i++) { float f = 2f * i / n - 1, bow = (float) Math.sqrt(Math.max(0, 1 - f * f)), w = (k == 0 ? 0.55f : smoke ? 0.46f : 0.05f) * bow; for (int j = 0; j < 2; j++) { float d = smoke ? (j == 0 ? 0 : k == 1 ? -w : w) : j == 0 ? -w : w, tall = f * ry * (k == 3 ? 0.93f : 1.10f), v = smoke ? (j == 0 ? 895 : 769) : j == 0 ? 289 : 319;
            nod(m, x + cx * (1 + 0.02f * k) + sx * d, y + tall, z + cz * (1 + 0.02f * k) + sz * d, smoke ? 0.55f * f + 0.37f * k + t * 0.004f : (770 + 252f * i / n) * PX, v * PX, alpha(k == 0 ? DARK : smoke ? ink[0] : ink[6], on * (k == 0 ? 0.42f : 1))); } } m.net(OWN, false, 2); }
    }
    /** The air round the slit breaks like glass while it opens, and once more when it claps shut. */
    private static void crack(MagicMesh m, float x, float y, float z, float t, float rest, float H, float W, int[] ink) {
        float go = t < 20 ? ease((t - 0.6f) / 3.5f) : ease((10 - rest) / 2.5f), left = t < 20 ? 1 - smooth((t - 7) / 7) : smooth(rest / 5) * clamp((10.5f - rest) * 2); if (go <= 0 || left < 0.03f) return;
        int n = SEG == 24 ? 12 : t < 20 ? 8 : H > 1.2f ? 5 : 0; for (int i = 0; i < n; i++) { float a = TAU * (i + 0.7f * rnd(i, 41)) / n, r = 0.9f, py = sin(a) * ry * 1.02f, pz = cos(a) * (rz * 1.02f + 0.03f), px = 0, d = a; for (int j = 0; j < 3; j++) { float l = (0.30f + 0.34f * rnd(i * 3 + j, 42)) * go * (t < 20 ? 1 : 0.62f) * H / 1.42f; d += (rnd(i * 3 + j, 43) - 0.5f) * 1.5f; float qy = py + sin(d) * l, qz = pz + cos(d) * l, qx = px + (rnd(i * 3 + j, 44) - 0.5f) * 0.45f; if (y + qy > -0.05f + y - H) wire(m, x + px, y + py, z + pz, x + qx, y + qy, z + qz, 0.014f * H * (1 - 0.28f * j), ink[2], ink[0], left); px = qx; py = qy; pz = qz; } }
    }
    /** The ground is cloth too: at the foot of the gate it is drawn up to the rim on both sides. */
    private static void ground(MagicMesh m, float x, float g, float z, float t, float H, float W, float on) {
        if (on < 0.03f) return; for (int k = -1; k <= 1; k += 2) { int A = 9, R = 5; for (int i = 0; i <= A; i++) for (int j = 0; j <= R; j++) { float a = PI * i / A, f = j / (float) R, r = mix(1.9f, 0.05f, f) * W, up = f * f * (3 - 2 * f) * f * 0.30f * on * (0.6f + 0.4f * sin(a)), X = sin(a) * r * 0.9f * (1 - 0.7f * f), Z = cos(a) * (r * 0.8f + W * mix(0.35f, 0.50f, f)) + 0.05f * sin(5 * a + t * 0.1f) * f; nod(m, x + k * (X + 0.02f), g + 0.012f + up, z + Z, (64 + 14 * X) * KX, (64 + 14 * Z) * KX, blend(blend(ground, WHITE, 0.07f), 0xFF1E3A24, 0.50f * f * f)); } m.net(KIT, false, R + 1); }
    }
    private static void bit(MagicMesh m, float x, float y, float z, float s, float a, float b, int col) {
        float c = cos(a) * s, d = sin(a) * s, e = cos(b), f = sin(b); for (int i = 0; i < 3; i++) { float ax = i == 0 ? c : i == 1 ? -d * e : d * f, ay = i == 0 ? 0 : i == 1 ? s * f : s * e, az = i == 0 ? d : i == 1 ? c * e : -c * f, bx = i == 0 ? -d * e : i == 1 ? d * f : c, by = i == 0 ? s * f : i == 1 ? s * e : 0, bz = i == 0 ? c * e : i == 1 ? -c * f : d, nx = i == 0 ? d * f : i == 1 ? c : -d * e, ny = i == 0 ? s * e : i == 1 ? 0 : s * f, nz = i == 0 ? -c * f : i == 1 ? d : c * e; float w = nx * (vx - x) + ny * (vy - y) + nz * (vz - z) < 0 ? -1 : 1;
            pane(m, KIT, false, x + nx * w, y + ny * w, z + nz * w, ax, ay, az, bx, by, bz, 4, 4, 24, 24, blend(col, 0xFF101828, i == 0 ? 0 : 0.18f * i), 1); }
    }
    /** What the gate draws to itself: grass that leans and tears loose, lumps of earth, flakes of space off the rim, rags of cloud; all of it goes in a turn into the hole. */
    private static void pulled(MagicMesh m, float x, float y, float g, float z, float t, float H, float W, float on, int[] ink) {
        if (on < 0.05f) return;
        for (int i = 0, n = m.some(22, 10); i < n; i++) { float a = i * 2.4f, r = W * (1.0f + 1.5f * rnd(i, 51)), px = cos(a) * r, pz = sin(a) * r, h = 0.16f + 0.16f * rnd(i, 52), l = on * (0.9f - 0.45f * rnd(i, 51)) + 0.10f * sin(t * 0.8f + i), dx = -cos(a) * l * h, dz = -sin(a) * l * h, w = 0.028f; int c = blend(ground, rnd(i, 53) > 0.5f ? 0xFF8CC24E : 0xFF35601F, 0.45f); pane(m, KIT, false, x + px + dx / 2, g + h * 0.42f, z + pz + dz / 2, -sin(a) * w, 0, cos(a) * w, dx / 2, h * 0.42f, dz / 2, 4, 4, 8, 8, c, 1); }
        for (int i = 0, n = m.some(14, 8); i < n; i++) { float per = 26 + 14 * rnd(i, 61), k = (t * 1f / per + rnd(i, 62)) % 1, side = (i & 1) == 0 ? 1 : -1, a0 = TAU * rnd(i, 63); if (t - k * per < 3) continue; float q = k * k, a = a0 + 2.6f * q, r = mix(1.75f, 0.10f, q), X = side * mix(0.9f + 0.5f * rnd(i, 64), -0.02f, q), Y = i % 3 == 0 ? mix(-H * 0.95f, sin(a) * r * H, smooth(k * 2.2f)) : sin(a) * r * H, s = (i % 3 == 0 ? 0.085f : 0.055f) * (0.7f + 0.7f * rnd(i, 65)) * smooth(k * 8) * (1 - 0.75f * q) * on; bit(m, x + X, Math.max(g + s, y + Y), z + cos(a) * r * W, s, t * 0.23f + i, t * 0.17f + 2 * i, i % 3 == 0 ? (i % 2 == 0 ? 0xFF7A5A3A : ground) : i % 3 == 1 ? sky : 0xFFE4EEF8); }
        for (int i = 0, n = m.some(9, 5); i < n; i++) { float per = 34, k = (t / per + i / 9f) % 1, a = TAU * rnd(i, 71) + 1.8f * k, side = (i & 1) == 0 ? 1 : -1, r = mix(1.22f, 0.72f, k); glint(m, x + side * (0.10f + 0.30f * sin(k * PI)), y + sin(a) * r * ry, z + cos(a) * r * rz, 0.42f * (0.6f + 0.6f * rnd(i, 72)) * (0.4f + 0.6f * k), a + t * 0.02f, 512, 0, 256, false, blend(ink[4], ink[3], rnd(i, 73)), 0.60f * sin(k * PI) * on); }
    }

    // ------------------------------------------------------------------ Langris: no door. A round piece of the world is gone, cut clean; what is left there is grey static in a thin burning violet edge (episode 109)
    static final int INDIGO = 0xFF4618F2, HAIR = 0xFFC9B8FF, HAZE = 0xFF2C0CC0, HOLE = 0xFF5A5270, GRIT = 0xFFECE8F6;
    /** Nothing of a bite is drawn lower than this. */
    static float floor = -99;
    private static void disc(MagicMesh m, float x, float y, float z, float near, float a, float r, float u, float v, int c) { float p = cos(a) * r, q = sin(a) * r, X = x + F[3] * p + F[6] * q, Y = Math.max(floor, y + F[7] * q), Z = z + F[5] * p + F[8] * q; m.node(mix(X, m.eye(0), near), mix(Y, m.eye(1), near), mix(Z, m.eye(2), near), u, v, c); }
    private static void hoop(MagicMesh m, float x, float y, float z, float near, int n, float r0, float r1, int c0, int c1) { for (int i = 0; i <= n; i++) { float a = TAU * i / n; disc(m, x, y, z, near, a, r0, 0.5f, 0.5f, c0); disc(m, x, y, z, near, a, r1, 0.5f, 0.5f, c1); } m.net(SOFT, false, 2); }
    /** A drop of the edge: a small round spot. */
    static void drop(MagicMesh m, float x, float y, float z, float r) { if (r < 0.012f) return; m.facing(x, y, z, F); hoop(m, x, y, z, 0, 8, 0, r, INDIGO, INDIGO); }
    /** One round bite. {@code hot} 1 = just cut. {@code pass} 0 = its light and edge, 1 = the static inside, below 0 = all of it; bites that touch are drawn pass by pass and become one hole. */
    static void bite(MagicMesh m, float x, float y, float z, float r, float t, int seed, float hot, int pass) {
        if (r < 0.03f) return; m.facing(x, y, z, F); int n = r < 0.42f ? 12 : m.some(26, 16); float e = Math.max(0.014f + 0.022f * r, F[9] * 0.0032f);
        if (pass <= 0) { hoop(m, x, y, z, 0.000f, n, r + 0.4f * e, r + e + (0.07f + 0.15f * r) * (1 + 0.8f * hot), alpha(HAZE, 0.80f), alpha(HAZE, 0)); hoop(m, x, y, z, 0.001f, n, 0.96f * r, r + e, INDIGO, INDIGO); hoop(m, x, y, z, 0.002f, n, r - 0.2f * e, r + (0.25f + 0.4f * hot) * e, HAIR, HAIR); }
        if (pass != 0) { int f0 = (int) (t / 1.6f) + seed, q = f0 / 4 & 3; float cell = (f0 & 3) * 128 + 64;
            for (int i = 0; i <= n; i++) { float a = TAU * i / n; disc(m, x, y, z, 0.003f, a, 0, 0.5f, 0.5f, HOLE); disc(m, x, y, z, 0.003f, a, 0.985f * r, 0.5f, 0.5f, blend(HOLE, sin(a) > 0 ? 0xFF2A2440 : 0xFF8A82A0, Math.abs(sin(a)) * 0.8f)); } m.net(SOFT, false, 2);
            for (int i = 0; i <= n; i++) { float a = TAU * i / n, b = a + q * PI / 2; for (int j = 0; j < 3; j++) { float f = j == 0 ? 0 : j == 1 ? 0.66f : 0.985f, h = sin(a) * f; disc(m, x, y, z, 0.004f, a, f * r, (cell + cos(b) * f * 62) * PX, (576 + sin(b) * f * 62) * PX, alpha(blend(GRIT, h > 0 ? 0xFF9A90B8 : WHITE, Math.abs(h) * 0.75f), 0.86f - 0.30f * Math.max(0, h))); } } m.net(OWN, false, 3);
            if (pass < 0) hoop(m, x, y, z, 0.005f, n, 0.80f * r, 0.99f * r, alpha(INDIGO, 0), alpha(INDIGO, 0.75f)); }
    }
    /** What a bite leaves in the ground: a smooth round bowl, earth in clean layers. {@code full} 1 = grown over again. */
    static void scoop(MagicMesh m, float x, float g, float z, float r, float deep, float full, float hot) {
        if (r < 0.06f || full > 0.98f) return; float h = Math.max(0.4f, m.eye(1) - g), X = m.eye(0) - x, Z = m.eye(2) - z, D = deep * r * (1 - full), dim = (SpaceGate.ground >> 8 & 255) / 138f; int n = m.some(24, 14), R = 6;
        for (int i = 0; i <= n; i++) { float a = TAU * i / n, c = cos(a), s = sin(a); for (int j = 0; j <= R; j++) { float b = PI / 2 * j / R, w = r * cos(b), d = D * sin(b), q = h / (h + d), px = X * (1 - q) + c * w * q, pz = Z * (1 - q) + s * w * q, k = Math.max(1, len(px, pz, 0) / (0.985f * r)); float lit = (0.72f - 0.34f * c * cos(b) + 0.12f * s) * (1 - 0.30f * sin(b)) * dim;
            m.node(x + px / k, g + 0.004f + 0.0025f * j, z + pz / k, (2 + 124 * Math.abs((i * 0.5f) % 2 - 1)) * KX, (443 + 60 * clamp(d / 1.3f + 0.03f)) * KX, 0xFF000000 | Math.min(255, (int) (330 * lit)) << 16 | Math.min(255, (int) (325 * lit)) << 8 | Math.min(255, (int) (335 * lit))); } } m.net(KIT, false, R + 1);
        for (int k = 0; k < 2; k++) { for (int i = 0; i <= n; i++) { float a = TAU * i / n, w = k == 0 ? 0.05f + 0.16f * hot : 0.025f; m.node(x + cos(a) * r * 0.985f, g + 0.026f + 0.003f * k, z + sin(a) * r * 0.985f, 0.5f, 0.5f, alpha(k == 0 ? INDIGO : HAIR, k == 0 ? 0.35f + 0.6f * hot : hot)); m.node(x + cos(a) * (r + w), g + 0.026f + 0.003f * k, z + sin(a) * (r + w), 0.5f, 0.5f, alpha(k == 0 ? HAZE : INDIGO, k == 0 ? 0 : hot)); } m.net(SOFT, false, 2); }
    }
    /** Langris before the elf (episode 80): a small rose ball in a dark violet shell, deep violet light round it, black threads that rise off it. */
    static void rose(MagicMesh m, float x, float y, float z, float r, float t, int seed, float dx, float dy, float dz) {
        if (r < 0.03f) return; m.facing(x, y, z, F); int n = 20; hoop(m, x, y, z, 0, n, 0.9f * r, 2.0f * r, alpha(0xFF3408E0, 0.85f), alpha(0xFF3408E0, 0)); hoop(m, x, y, z, 0.001f, n, 0.8f * r, 1.10f * r, 0xFF16052E, 0xFF16052E); hoop(m, x, y, z, 0.002f, n, 0.55f * r, 0.97f * r, 0xFFFF9CF6, 0xFFC02CE8); hoop(m, x, y, z, 0.002f, n, 0, 0.56f * r, 0xFFFFE2FF, 0xFFFF9CF6);
        for (int k = 0; k < 4; k++) { float a = TAU * (k + 0.5f * rnd(k, seed)) / 4 + 0.05f * t, l = r * (2.6f + 1.6f * rnd(k, seed + 1)); m.facing(x, y, z, F); float ox = F[3] * cos(a) + F[6] * sin(a), oy = F[7] * sin(a), oz = F[5] * cos(a) + F[8] * sin(a); for (int o = 0; o < 2; o++) { for (int i = 0; i <= 5; i++) { float f = i / 5f, w = 0.35f * r * sin(5 * f + t * 0.9f + k) * f; m.point(x + ox * r * (1 + 0.25f * f) + dx * l * f + oy * w, y + oy * r * (1 + 0.25f * f) + dy * l * f + ox * w, z + oz * r * (1 + 0.25f * f) + dz * l * f, r * (o == 0 ? 0.20f : 0.10f) * (1 - f), o == 0 ? 0xFF3A0CD8 : 0xFF08030F); } m.ribbon(SOFT, false, 1, 0); } }
    }
    /** One of Finral's green balls: a burning heart, white in the middle and yellow outwards, that fills most of it; round it thin soft rays, no two alike, new ones every two ticks; a wide green glow. */
    static void blaze(MagicMesh m, float x, float y, float z, float r, float t, int seed, boolean big) {
        if (r < 0.02f) return; stand(m, 0, 0, 0, false); int beat = (int) (t / 2) * 97 + 211 * seed, n = big ? 32 : 14; float puff = r * (1 + 0.05f * sin(2.6f * t + seed));
        look(x, y, z);
        for (int i = 0; i <= 12; i++) { float a = TAU * i / 12, c = cos(a), s = sin(a); for (int j = 0; j < 4; j++) { float R = puff * (j == 0 ? 0.85f : j == 1 ? 1.35f : j == 2 ? 1.95f : 2.9f); m.node(x + (F[3] * c + F[6] * s) * R, y + F[7] * s * R, z + (F[5] * c + F[8] * s) * R, 0.5f, 0.5f, j == 0 ? 0xE82BE86A : j == 1 ? 0xA814CC55 : j == 2 ? 0x480CB048 : 0x000AA040); } } m.net(SOFT, false, 4);
        for (int o = 0; o < 2; o++) { for (int i = 0; i <= n; i++) { int k = i % n; float a = TAU * (i + (i == n ? 0 : 0.7f * rnd(k + beat, 311)) + (i == n ? 0.7f * rnd(beat, 311) : 0)) / n + o * 0.07f, thorn = (k & 1) == 0 ? 0.10f : 0.25f + 0.60f * rnd(k + beat, 312) * rnd(k + beat + 5, 313), c = cos(a), s = sin(a); for (int j = 0; j < 4; j++) { float R = puff * (o == 0 ? (j == 0 ? 0.75f : j == 1 ? 0.98f : j == 2 ? 1.04f + 0.6f * thorn : 1.08f + thorn) : (j == 0 ? 0 : j == 1 ? 0.62f : j == 2 ? 0.84f : 0.90f + 0.35f * thorn)), up = o * 0.02f + 0.30f * puff * (float) Math.sqrt(Math.max(0, 1 - R * R / (puff * puff)));
            int col = o == 0 ? (j == 0 ? 0xFFC8FF7A : j == 1 ? 0xFF7DFF78 : j == 2 ? 0xC02FE46E : 0x0014C858) : (j == 0 ? 0xFFFFFFFF : j == 1 ? 0xFFFFFFE0 : j == 2 ? 0xF0F0FFA0 : 0x00A8FF70); m.node(x + (F[3] * c + F[6] * s) * R + F[0] * up, y + F[7] * s * R + F[1] * up, z + (F[5] * c + F[8] * s) * R + F[2] * up, 0.5f, 0.5f, col); } } m.net(SOFT, false, 4); }
    }
}
