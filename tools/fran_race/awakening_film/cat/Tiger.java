package cat;

import static cat.ThunderMesh.*;

/**
 * The beast of the Black Thunder, sculpted: a tiger's head as one smooth surface (worked out once from a sum of round bodies, then only turned and lit), a jaw that opens, ears, fangs, eyes, whiskers and a mane of black fire.
 * Lightning runs through its stripes. Its own frame: x right, y up, z out of the face, about 2.6 long; {@link #pose} says where it hangs. Only the faces turned to you are drawn.
 */
final class Tiger {
    static final int RINGS = 26, SIDES = 32, JR = 9, JS = 14;
    static final int DEEP = 0xFF07040E, FUR_C = 0xFF3B2470, RIMC = 0xFFB777FF, VIOLET = 0xFF9148FF, HOT = 0xFFEBD8FF, GOLD = 0xFFFFC21E, BONE = 0xFFF4ECFF, THROAT = 0xFF5A0F6E;
    static final float PI = 3.14159265f, TAU = 2 * PI, HY = -0.30f, HZ = 0.12f;
    static final float[] P = new float[(RINGS + 1) * (SIDES + 1) * 3], N = new float[P.length], JP = new float[(JR + 1) * (JS + 1) * 3], JN = new float[JP.length];
    static {
        float[] o = new float[3];
        for (int i = 0; i <= RINGS; i++) for (int k = 0; k <= SIDES; k++) { at(i / (float) RINGS, k / (float) SIDES, false, o); keep(o, P, N, (i * (SIDES + 1) + k) * 3, false); }
        for (int i = 0; i <= JR; i++) for (int k = 0; k <= JS; k++) { at(i / (float) JR, k / (float) JS, true, o); keep(o, JP, JN, (i * (JS + 1) + k) * 3, true); }
    }

    // ------------------------------------------------------------------ the sculpture
    static float hy(float a, float b, float c) { return (float) Math.sqrt(a * a + b * b + c * c); }
    static float min(float a, float b, float k) { float h = clamp(0.5f + 0.5f * (b - a) / k); return mix(b, a, h) - k * h * (1 - h); }
    static float ball(float x, float y, float z, float cx, float cy, float cz, float rx, float ry, float rz) { x -= cx; y -= cy; z -= cz; float a = hy(x / rx, y / ry, z / rz), b = hy(x / rx / rx, y / ry / ry, z / rz / rz); return b < 1e-5f ? -Math.min(rx, Math.min(ry, rz)) : a * (a - 1) / b; }
    static float rod(float x, float y, float z, float ax, float ay, float az, float bx, float by, float bz, float r0, float r1) { float dx = bx - ax, dy = by - ay, dz = bz - az, h = clamp(((x - ax) * dx + (y - ay) * dy + (z - az) * dz) / (dx * dx + dy * dy + dz * dz)); return hy(x - ax - dx * h, y - ay - dy * h, z - az - dz * h) - mix(r0, r1, h); }
    static float upper(float x, float y, float z) {
        x = Math.abs(x);
        float d = ball(x, y, z, 0, 0.12f, -0.12f, 0.86f, 0.74f, 0.92f);                            // skull
        d = min(d, ball(x, y, z, 0.66f, -0.26f, -0.02f, 0.40f, 0.50f, 0.46f), 0.22f);              // the ruff of the cheeks
        d = min(d, ball(x, y, z, 0.50f, -0.06f, 0.52f, 0.30f, 0.24f, 0.34f), 0.18f);               // cheekbones
        d = min(d, rod(x, y, z, 0, 0.30f, 0.52f, 0, 0.08f, 1.22f, 0.27f, 0.20f), 0.16f);           // bridge of the nose
        d = min(d, ball(x, y, z, 0.21f, -0.17f, 1.10f, 0.27f, 0.23f, 0.33f), 0.10f);               // the two pads of the muzzle
        d = min(d, ball(x, y, z, 0, 0.09f, 1.37f, 0.17f, 0.10f, 0.10f), 0.05f);                    // nose
        d = min(d, rod(x, y, z, 0.16f, 0.40f, 0.80f, 0.58f, 0.56f, 0.50f, 0.10f, 0.10f), 0.11f);   // brows, drawn down to the nose: angry
        float eye = ball(x, y, z, 0.41f, 0.245f, 0.90f, 0.21f, 0.12f, 0.20f);
        return -min(-d, eye, 0.07f);
    }
    static float lower(float x, float y, float z) {
        x = Math.abs(x);
        float d = rod(x, y, z, 0.34f, -0.42f, 0.10f, 0.13f, -0.55f, 1.02f, 0.17f, 0.15f);
        d = min(d, ball(x, y, z, 0, -0.58f, 1.03f, 0.25f, 0.17f, 0.20f), 0.10f);
        return min(d, ball(x, y, z, 0, -0.52f, 0.5f, 0.30f, 0.12f, 0.5f), 0.12f);
    }
    /** The surface seen from the axis inside: {@code s} from the back of the head to the nose, {@code u} once round, 0 on top. */
    static void at(float s, float u, boolean jaw, float[] o) {
        float a = TAU * u, tilt = s < 0.14f ? -1.25f * (1 - s / 0.14f) : s < 0.55f ? 0 : 1.5f * (float) Math.pow((s - 0.55f) / 0.45f, 1.15), z = jaw ? mix(0.02f, 0.98f, s) : mix(-0.80f, 1.12f, (float) Math.pow(s, 0.95)), y = jaw ? mix(-0.42f, -0.56f, s) : mix(0.08f, -0.05f, smooth(s * 1.2f));
        if (jaw) tilt = s < 0.2f ? -1.3f * (1 - s / 0.2f) : s < 0.6f ? 0 : 1.5f * (s - 0.6f) / 0.4f;
        if (s <= 0) tilt = -PI / 2; else if (s >= 1) tilt = PI / 2;
        float r = cos(tilt), dx = sin(a) * r, dy = cos(a) * r, dz = sin(tilt), t = 0;
        for (int i = 0; i < 90; i++) { float d = jaw ? lower(dx * t, y + dy * t, z + dz * t) : upper(dx * t, y + dy * t, z + dz * t); if (d > -0.001f && t > 0.02f) break; t += Math.max(0.004f, -d * 0.7f); }
        o[0] = dx * t; o[1] = y + dy * t; o[2] = z + dz * t;
    }
    private static void keep(float[] o, float[] p, float[] n, int i, boolean jaw) {
        float e = 0.012f, x = o[0], y = o[1], z = o[2];
        float a = jaw ? lower(x + e, y, z) - lower(x - e, y, z) : upper(x + e, y, z) - upper(x - e, y, z), b = jaw ? lower(x, y + e, z) - lower(x, y - e, z) : upper(x, y + e, z) - upper(x, y - e, z), c = jaw ? lower(x, y, z + e) - lower(x, y, z - e) : upper(x, y, z + e) - upper(x, y, z - e), l = Math.max(1e-6f, hy(a, b, c));
        p[i] = x; p[i + 1] = y; p[i + 2] = z; n[i] = a / l; n[i + 1] = b / l; n[i + 2] = c / l;
    }
    static float grain(float x, float y, float z) { int a = (int) Math.floor(x), b = (int) Math.floor(y), c = (int) Math.floor(z); float s = 0; for (int i = 0; i < 8; i++) { int p = a + (i & 1), q = b + (i >> 1 & 1), r = c + (i >> 2); s += rnd(p * 57 + q * 131 + r * 311, 5) * wt(1 - Math.abs(x - p)) * wt(1 - Math.abs(y - q)) * wt(1 - Math.abs(z - r)); } return s; }
    private static float wt(float x) { return x * x * (3 - 2 * x); }
    /** Where a stripe runs (0..1), painted once into a picture. */
    static float stripe(float x, float y, float z) {
        float ax = Math.abs(x), w = 0.10f * (grain(x * 3 + 9, y * 3, z * 3) - 0.5f), top = smooth((y - 0.30f) / 0.18f) * smooth((0.95f - z) / 0.25f), side = smooth((ax - 0.34f) / 0.2f) * smooth((0.75f - z) / 0.3f) * (1 - top);
        float f = Math.abs(frac((z - 0.75f * ax * ax + w * 1.5f) * 3.6f) - 0.5f) * 2, g = Math.abs(frac((z * 0.8f + 0.55f * (y + 0.2f) + w * 1.5f) * 3.3f) - 0.5f) * 2;
        float a = clamp((f - 0.60f) * 5) * clamp((ax - 0.05f) * 14) * (1 - 0.5f * smooth((ax - 0.55f) / 0.2f)), b = clamp((g - 0.60f) * 5) * clamp(1.6f - 1.4f * grain(x * 5, y * 5, z * 5));
        float mid = clamp((0.045f - ax) * 40) * smooth((y - 0.45f) / 0.1f) * smooth((0.6f - z) / 0.2f);
        float cheek = clamp(1 - Math.abs(hy(ax - 0.41f, (y - 0.24f) * 1.2f, z - 0.82f) - 0.31f) * 28) * smooth((0.20f - y) / 0.15f) * smooth((ax - 0.35f) / 0.1f);
        return Math.max(Math.max(a * top, b * side), Math.max(mid, cheek * 0.9f));
    }
    static java.awt.image.BufferedImage paint(boolean fur) {
        int n = 256; var im = new java.awt.image.BufferedImage(n, n, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        java.util.stream.IntStream.range(0, n).parallel().forEach(j -> { float[] o = new float[3]; for (int i = 0; i < n; i++) { at((j + .5f) / n, (i + .5f) / n, false, o); float x = o[0], y = o[1], z = o[2], h;
            if (fur) { float s = grain(x * 26, y * 26, z * 5), q = grain(x * 9, y * 9, z * 2.5f + 40); h = 0.42f + 0.38f * s + 0.30f * q; if (z > 1.29f && y > 0.02f) h = 0.30f; } else h = Math.min(1, stripe(x, y, z)) * (0.8f + 0.2f * grain(x * 20, y * 20, z * 20));
            im.setRGB(i, j, (int) (clamp(h) * 63 + .5f) * 255 / 63 << 24 | 0xFFFFFF); } });
        return im;
    }

    // ------------------------------------------------------------------ where it hangs
    static float ox, oy, oz, sc, cp, sp, cw, sw, cj, sj, open01;
    static final float[] W = new float[3], D = new float[3], Q = new float[20], PA = new float[P.length], NA = new float[P.length];
    static final float[] MO = new float[3];
    static final int[] C = new int[4], FC = new int[(RINGS + 1) * (SIDES + 1)], GC = new int[FC.length];
    static void pose(float x, float y, float z, float scale, float pitch, float yaw, float jaw) { ox = x; oy = y; oz = z; sc = scale; cp = cos(pitch); sp = sin(pitch); cw = cos(yaw); sw = sin(yaw); cj = cos(jaw); sj = sin(jaw); }
    static void dir(float x, float y, float z, boolean jaw, float[] o) { if (jaw) { float b = y * cj - z * sj, c = z * cj + y * sj; y = b; z = c; } float b = y * cp + z * sp, c = z * cp - y * sp; o[0] = x * cw + c * sw; o[1] = b; o[2] = c * cw - x * sw; }
    static void put(float x, float y, float z, boolean jaw, float[] o) { if (jaw) { y -= HY; z -= HZ; float b = y * cj - z * sj, c = z * cj + y * sj; y = b + HY; z = c + HZ; } dir(x, y, z, false, o); o[0] = ox + o[0] * sc; o[1] = oy + o[1] * sc; o[2] = oz + o[2] * sc; }

    /** {@code left}: how much of it is there (it burns from the back of the head to the nose), {@code fire}: how strongly the stripes run, {@code open} 0..1: the jaw, already set in {@link #pose}. */
    static void draw(ThunderMesh m, float t, float left, float fire, float open, float eyes) {
        if (left <= 0.01f || sc < 0.02f) return;
        open01 = open;
        skin(m, t, P, N, RINGS, SIDES, false, left, fire); skin(m, t, JP, JN, JR, JS, true, left, fire);
        for (int k = -1; k <= 1; k += 2) { ear(m, k, t, left, fire); eye(m, k, t, eyes * smooth(left * 2 - 0.6f)); whiskers(m, k, t, left, fire); teeth(m, k, left); }
        nose(m, left); if (open > 0.02f) tongue(m, t, open, left);
        mane(m, t, left, fire);
        put(0, -0.36f, 0.62f, false, W); float x = W[0], y = W[1], z = W[2]; dir(0, -0.4f, 1, false, D);
        if (open > 0.05f) {                                                     // the throat: dark, with the thunder glowing out of it
            m.orb(MOON, false, x - D[0] * 0.30f * sc, y - D[1] * 0.30f * sc, z - D[2] * 0.30f * sc, 0.32f * sc, 0, THROAT, EVEN, 12);
            m.sprite(SOFT, true, x, y, z, 1.0f * sc, 0, alpha(VIOLET, 0.75f * open * left)); m.sprite(SOFT, true, x, y, z, 0.42f * sc, 0, alpha(HOT, 0.85f * open * open * left));
        }
    }

    private static void skin(ThunderMesh m, float t, float[] p, float[] n, int rings, int sides, boolean jaw, float left, float fire) {
        for (int i = 0; i <= rings; i++) for (int k = 0; k <= sides; k++) {
            int j = i * (sides + 1) + k, a = j * 3; put(p[a], p[a + 1], p[a + 2], jaw, W); dir(n[a], n[a + 1], n[a + 2], jaw, D);
            PA[a] = W[0]; PA[a + 1] = W[1]; PA[a + 2] = W[2]; NA[a] = D[0]; NA[a + 1] = D[1]; NA[a + 2] = D[2];
            float vx = m.eye(0) - W[0], vy = m.eye(1) - W[1], vz = m.eye(2) - W[2], l = hy(vx, vy, vz), f = 1 - Math.max(0, (D[0] * vx + D[1] * vy + D[2] * vz) / l), rim = f * f * f, lamp = clamp(0.16f + 0.10f * open01 + 0.30f * Math.max(0, -D[2]) + 0.84f * (D[0] * 0.28f + D[1] * 0.62f + D[2] * 0.62f)), s = jaw ? 0.6f + 0.4f * i / rings : i / (float) rings;
            float here = clamp(left * 2.1f - 1.1f + 0.9f * s + 0.12f * sin(k * 1.7f)); if (left >= 1) here = 1;
            float px = Math.abs(p[a]), py = p[a + 1], pz = p[a + 2], ny = n[a + 1], pale, wet;
            if (jaw) { pale = smooth((pz - 0.75f) / 0.25f) * smooth((0.35f - ny) / 0.4f); wet = smooth((ny - 0.45f) / 0.3f) * smooth((pz + 0.05f) / 0.2f); }
            else { pale = smooth((pz - 0.92f) / 0.22f) * smooth((0.03f - py) / 0.12f) + 0.8f * clamp(1 - hy(px - 0.36f, (py - 0.47f) * 1.5f, pz - 0.78f) / 0.20f); wet = smooth((-0.55f - ny) / 0.25f) * smooth((0.42f - px) / 0.2f) * smooth(pz / 0.2f); }
            int base = blend(blend(DEEP, FUR_C, lamp * lamp * 0.95f + 0.05f), blend(0xFF4A3A78, 0xFFC4B2F2, lamp), 0.72f * clamp(pale));
            FC[j] = alpha(blend(blend(base, RIMC, rim * 0.95f), blend(0xFF3A0A40, 0xFFA03A8C, 0.5f + 0.5f * open01), wet), here);
            float run = 0.55f + 0.45f * sin(s * 9 + Math.abs(k / (float) sides - 0.5f) * 14 - t * 0.55f), spark = rnd(i * 5 + k / 3 + (int) (t / 2) * 17, 3) > 0.93f ? 1 : 0;
            GC[j] = alpha(blend(VIOLET, HOT, clamp(run * run * fire * 0.8f + spark)), clamp(0.55f + 0.45f * fire * (run + spark)) * Math.min(1, fire * 1.6f) * here);
        }
        for (int i = 0; i < rings; i++) for (int k = 0; k < sides; k++) {
            int a = i * (sides + 1) + k, b = a + 1, c = b + sides + 1, d = a + sides + 1, A = a * 3, E = c * 3;
            float nx = NA[A] + NA[b * 3] + NA[E] + NA[d * 3], ny = NA[A + 1] + NA[b * 3 + 1] + NA[E + 1] + NA[d * 3 + 1], nz = NA[A + 2] + NA[b * 3 + 2] + NA[E + 2] + NA[d * 3 + 2];
            if (nx * (m.eye(0) - PA[A]) + ny * (m.eye(1) - PA[A + 1]) + nz * (m.eye(2) - PA[A + 2]) < -0.25f) continue;       // the far side
            corner(0, a, k, i, sides, rings, 0); corner(1, b, k + 1, i, sides, rings, 0); corner(2, c, k + 1, i + 1, sides, rings, 0); corner(3, d, k, i + 1, sides, rings, 0);
            C[0] = FC[a]; C[1] = FC[b]; C[2] = FC[c]; C[3] = FC[d]; m.face(FUR, false, Q, C);
            if (jaw || fire <= 0.02f || i > rings * 0.72f) continue;                                                     // no stripes on jaw and muzzle
            corner(0, a, k, i, sides, rings, 0.012f); corner(1, b, k + 1, i, sides, rings, 0.012f); corner(2, c, k + 1, i + 1, sides, rings, 0.012f); corner(3, d, k, i + 1, sides, rings, 0.012f);
            C[0] = GC[a]; C[1] = GC[b]; C[2] = GC[c]; C[3] = GC[d]; m.face(STRIPE, true, Q, C);
        }
    }
    private static void corner(int c, int j, int k, int i, int sides, int rings, float off) { int q = c * 5, a = j * 3; for (int x = 0; x < 3; x++) Q[q + x] = PA[a + x] + NA[a + x] * off * sc; Q[q + 3] = k / (float) sides; Q[q + 4] = i / (float) rings; }

    private static void ear(ThunderMesh m, int k, float t, float left, float fire) {
        for (int pass = 0; pass < 3; pass++) {                                    // the ear, its lit hollow, its burning edge
            if (pass == 2) { for (int i = 0; i <= 10; i++) { float g = PI * i / 10, u = -cos(g), v = sin(g); lobe(k, u * (0.35f + 0.65f * (1 - v)) , v, 0.01f); m.point(W[0], W[1], W[2], 0.05f * sc, alpha(blend(VIOLET, HOT, 0.3f), left * (0.5f + 0.5f * fire))); } m.ribbon(BOLT, true, 2, t * 0.05f); continue; }
            for (int i = 0; i <= 5; i++) for (int j = 0; j <= 4; j++) {
                float v = i / 5f, u = (j / 2f - 1) * (pass == 1 ? 0.62f : 1), h = pass == 1 ? 0.12f + 0.62f * v : v, wide = (float) Math.sqrt(Math.max(0, 1 - Math.pow(h, 2.2))); lobe(k, u * wide, h, pass == 1 ? 0.035f : 0);
                int c = pass == 1 ? blend(0xFF7A35D8, 0xFF1A0C34, v) : blend(DEEP, RIMC, 0.12f + 0.75f * (float) Math.pow(Math.max(Math.abs(u) * 0.9f, h * 0.9f), 6)); m.node(W[0], W[1], W[2], j / 4f, v, alpha(c, left));
            }
            m.net(FUR, false, 5);
        }
    }
    /** A point of an ear: across -1..1, up 0..1, {@code out} in front of it. */
    private static void lobe(int k, float u, float v, float out) { put(k * (0.53f + 0.13f * v) + u * 0.27f * (0.95f), 0.60f + 0.60f * v - 0.10f * k * u, -0.12f + 0.10f * u * u - 0.10f * v + out + 0.05f * (1 - Math.abs(u)) * -1, false, W); }

    private static void eye(ThunderMesh m, int k, float t, float on) {
        if (on <= 0) return;
        for (int pass = 0; pass < 2; pass++) for (int i = 0; i <= 6; i++) {
            float q = i / 3f - 1, half = pass == 0 ? 0.070f * (1 - q * q * 0.96f) * on : 0.066f * (1 - q * q) * on, u = pass == 0 ? q * 0.155f : q * 0.022f;
            if (pass == 0) { for (int s = -1; s <= 1; s += 2) { eyeAt(k, u, s * half * (s > 0 ? 0.72f : 1.0f), 0); m.node(W[0], W[1], W[2], 0.5f, 0.5f + s * 0.1f, blend(0xFFFF8A00, 0xFFFFE27A, 0.5f + 0.5f * s * -1)); } if (i == 6) m.net(MOON, false, 2); }
            else { for (int s = -1; s <= 1; s += 2) { eyeAt(k, s * 0.022f * (1 - q * q), q * 0.060f * on, 0.012f); m.node(W[0], W[1], W[2], 0.5f, 0.5f, 0xFF120308); } if (i == 6) m.net(MOON, false, 2); }
        }
        eyeAt(k, 0, 0, 0.05f); float x = W[0], y = W[1], z = W[2]; dir(k * 0.35f, 0.15f, 1, false, D);
        if (D[0] * (m.eye(0) - x) + D[1] * (m.eye(1) - y) + D[2] * (m.eye(2) - z) < 0) return;
        m.sprite(SOFT, true, x, y, z, 0.36f * sc, 0, alpha(GOLD, 0.50f * on)); m.sprite(SPARK, true, x, y, z, 0.34f * sc, 0.25f * k, alpha(GOLD, 0.40f * on));
        for (int i = 0; i <= 7; i++) { float f = i / 7f; eyeAt(k, 0.10f + 0.62f * f, 0.02f + 0.16f * f + 0.05f * f * sin(t * 0.5f + f * 5), 0.06f - 0.62f * f * f); m.point(W[0], W[1], W[2], 0.055f * (1 - f) * sc, alpha(GOLD, 0.8f * (1 - f) * on)); }      // the light of the eyes trails behind
        m.ribbon(RIBBON, true, 1, -t * 0.08f);
    }
    private static void eyeAt(int k, float u, float v, float out) { put(k * (0.405f + u * 0.93f), 0.243f + v + u * 0.42f, 0.835f - u * 0.62f + out, false, W); }

    private static void whiskers(ThunderMesh m, int k, float t, float left, float fire) {
        for (int j = 0; j < 4; j++) { for (int i = 0; i <= 6; i++) { float f = i / 6f; put(k * (0.36f + 0.95f * f), -0.14f - 0.06f * j + (0.20f - 0.14f * j) * f - 0.12f * f * f + 0.03f * f * sin(t * 0.9f + j + f * 4), 1.12f - 0.05f * j - 0.45f * f * f, false, W); m.point(W[0], W[1], W[2], 0.030f * (1 - f * 0.8f) * sc, alpha(HOT, left * (0.55f + 0.45f * fire) * (1 - f * f))); } m.ribbon(BOLT, true, 2, 0); }
    }

    private static void teeth(ThunderMesh m, int k, float left) {
        if (left < 0.35f) return;
        tooth(m, k * 0.235f, -0.30f, 1.22f, k * -0.10f, -1, 0.02f, 0.40f, 0.072f, false); tooth(m, k * 0.205f, -0.52f, 1.09f, k * 0.12f, 1, 0.06f, 0.31f, 0.060f, true);
        for (int i = 0; i < 2; i++) { tooth(m, k * (0.05f + 0.085f * i), -0.33f, 1.33f - 0.02f * i, 0, -1, 0, 0.09f, 0.036f, false); tooth(m, k * (0.045f + 0.075f * i), -0.50f, 1.17f, 0, 1, 0, 0.08f, 0.032f, true); }
        for (int i = 0; i < 2; i++) { tooth(m, k * (0.29f + 0.03f * i), -0.34f, 0.98f - 0.19f * i, 0, -1, 0, 0.15f, 0.055f, false); tooth(m, k * (0.22f + 0.05f * i), -0.46f, 0.88f - 0.19f * i, 0, 1, 0, 0.13f, 0.05f, true); }
    }
    private static void tooth(ThunderMesh m, float x, float y, float z, float dx, float dy, float dz, float len, float r, boolean jaw) {
        put(x, y, z, jaw, W); dir(dx, dy, dz, jaw, D); len *= sc; r *= sc;
        m.lamp(0.3f, 0.8f, 0.5f, -0.4f, 0xFFA58CC8); m.ring(0, r, 0xFFD6C6EC); m.ring(len * 0.5f, r * 0.72f, BONE); m.ring(len, 0.002f, 0xFFFFFFFF); m.turned(MOON, false, W[0], W[1], W[2], D[0], D[1], D[2], 5, 1, 1, 0, 0, 0, LAMP);
    }

    private static void nose(ThunderMesh m, float left) {
        if (left < 0.5f) return;
        for (int i = 0; i <= 3; i++) for (int k = 0; k <= 4; k++) { float v = i / 3f, u = k / 2f - 1, w = 0.165f * (1 - 0.72f * v * v), x = u * w, y = 0.165f - 0.17f * v, z = 1.375f + 0.155f * sin(PI * (0.22f + 0.62f * v)) - 0.10f * u * u; put(x, y, z, false, W); m.node(W[0], W[1], W[2], k / 4f, v, blend(blend(0xFFD98BE0, 0xFF5A2470, v), 0xFF170A20, i == 2 && (k == 1 || k == 3) ? 0.9f : 0)); }
        m.net(MOON, false, 5);
    }
    private static void tongue(ThunderMesh m, float t, float open, float left) {
        if (left < 0.4f) return;
        for (int i = 0; i <= 6; i++) for (int k = 0; k <= 4; k++) { float f = i / 6f, u = k / 2f - 1, w = 0.17f * (float) Math.sqrt(Math.max(0, 1 - Math.pow(f, 5))) + 0.004f; put(u * w, -0.43f + 0.16f * open * sin(PI * f * 0.9f) - 0.07f * f + 0.05f * u * u + 0.012f * sin(t * 1.9f + f * 5), 0.10f + 1.02f * f, true, W); m.node(W[0], W[1], W[2], k / 4f, f, blend(blend(0xFF6A1550, 0xFFF07BC8, 0.25f + 0.75f * f), 0xFF7A1C5E, k == 2 ? 0.55f : 0)); }
        m.net(MOON, false, 5);
    }

    /** Black fire with violet edges round the back of the head; it blows backward and never stands still. */
    private static void mane(ThunderMesh m, float t, float left, float fire) {
        for (int row = 0; row < 4; row++) for (int k = 0, n = row == 3 ? 6 : m.some(row == 0 ? 13 : 12, 8); k < n; k++) {      // three crowns of it and a tuft that closes the back of the head
            float u = (k + 0.5f * (row & 1)) / n, a = TAU * u; float wide = row == 3 ? 0.35f : row == 2 ? 0.7f : 1, deep = row == 3 ? 1.5f : row == 2 ? 1.35f : 1, thick = row >= 2 ? 1.5f : 1;
            float[] o = MO; int i = row == 3 ? 1 : 8 - 3 * row, s = Math.min(SIDES, Math.round(u * SIDES)), j = (i * (SIDES + 1) + s) * 3; o[0] = P[j]; o[1] = P[j + 1]; o[2] = P[j + 2];
            float len = (0.55f + 0.38f * rnd(k, 11 + row) + 0.16f * row) * (0.85f + 0.2f * sin(t * 0.33f + k * 2.1f)) * (0.6f + 0.4f * left) * (0.75f + 0.25f * cos(a)), wave = t * 0.42f + k * 1.3f;
            for (int pass = 0; pass < 2; pass++) {
                for (int q = 0; q <= 4; q++) { float f = q / 4f, w = 0.10f * f * sin(wave - f * 3.2f); put(o[0] * 0.96f + sin(a) * len * wide * (0.62f * f - 0.12f * f * f) + cos(a) * w, o[1] * 0.96f + cos(a) * len * wide * (0.62f * f) + 0.12f * f * f - sin(a) * w, o[2] - len * deep * (0.35f * f + 0.75f * f * f), false, W);
                    m.point(W[0], W[1], W[2], (pass == 0 ? 0.17f : 0.20f) * thick * sc, pass == 0 ? alpha(blend(0xFF0B0616, 0xFF2A1652, f), left) : alpha(blend(VIOLET, RIMC, f), left * (0.22f + 0.30f * fire) * (0.35f + 0.65f * f))); }
                m.ribbon(TUFT, pass == 1, 1, 0);
            }
        }
    }
}
