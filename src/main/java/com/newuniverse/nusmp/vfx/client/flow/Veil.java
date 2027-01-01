package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * What Permeation, Switching, Body and Kotodama are drawn with: see-through bodies and hands, a tear in space, runs of light and mist, soft waves without an outline.
 * Everything of it fades out within 1.8 blocks of the camera, so nothing stands before the caster's own eyes. No allocation per frame. Render thread only.
 */
final class Veil {
    private Veil() {}
    static final float TAU = 6.2831853f, PI = 3.1415927f;
    /** The path that is drawn next. */
    static final float[] X = new float[48], Y = new float[48], Z = new float[48], R = new float[48];
    static int n;

    static float far(float x, float y, float z) { return (float) Math.sqrt(x * x + y * y + z * z); }
    static float near(MagicMesh m, float x, float y, float z) { return smooth((far(m.eye(0) - x, m.eye(1) - y, m.eye(2) - z) - 1.75f) / 1.1f); }
    /** Is the camera in the middle of a drawing that is worn: does the caster look out of it? */
    static boolean own(MagicMesh m) { return far(m.eye(0), 0, m.eye(2)) < 0.9f && Math.abs(m.eye(1)) < 2.6f; }
    static void to(float x, float y, float z, float r) { if (n < 48) { X[n] = x; Y[n] = y; Z[n] = z; R[n++] = r; } }
    private static void node(MagicMesh m, float x, float y, float z, int c) { m.node(x, y, z, 0.5f, 0.5f, alpha(c, near(m, x, y, z))); }

    /** Soft light with a coloured body, so that it is seen by day as well. */
    static void glow(MagicMesh m, float x, float y, float z, float r, int c, float k) {
        k *= near(m, x, y, z); if (k < 0.02f) return; m.sprite(SOFT, false, x, y, z, r, 0, alpha(c, 0.45f * k)); m.sprite(SOFT, true, x, y, z, r * 0.62f, 0, alpha(c, 0.8f * k)); m.sprite(SOFT, true, x, y, z, r * 0.24f, 0, alpha(0xFFFFFFFF, k));
    }
    /** A billow of mist that turns slowly. */
    static void mist(MagicMesh m, float x, float y, float z, float r, int c, float k, int seed, float t) { FlowSoft.floor = FlowSoft.AIR; FlowSoft.puff(m, x, y, z, r, blend(c, 0xFF141A50, 0.45f), blend(c, 0xFFFFFFFF, 0.45f), k, seed, t); }

    /** The path as magic that runs: a dark body, the colour in it, a bright heart. {@code k0} .. {@code k1}: how strong its tail and its head are. */
    static void flow(MagicMesh m, int deep, int main, int core, float k0, float k1, float scroll) {
        int c = n; if (c < 2) { n = 0; return; }
        for (int l = 0; l < 3; l++) { for (int i = 0; i < c; i++) { float f = i / (c - 1f); m.point(X[i], Y[i], Z[i], R[i] * (l == 0 ? 1.55f : l == 1 ? 1 : 0.36f), alpha(l == 0 ? deep : l == 1 ? main : core, near(m, X[i], Y[i], Z[i]) * mix(k0, k1, f) * (l == 0 ? 0.75f : 1))); } m.ribbon(l == 1 ? STREAK : SOFT, l == 2, l == 1 ? 1 + c / 10f : 0, l == 1 ? scroll : 0.5f); }
        n = 0;
    }
    /** One soft band through the path, light at its middle line. */
    static void band(MagicMesh m, int col, boolean light, float k0, float k1) { for (int i = 0; i < n; i++) m.point(X[i], Y[i], Z[i], R[i], alpha(col, near(m, X[i], Y[i], Z[i]) * mix(k0, k1, i / Math.max(1f, n - 1f)))); m.ribbon(SOFT, light, 0, 0.5f); n = 0; }
    /** A splinter of light. */
    static void spark(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float w, int c, float k) { k *= near(m, x + dx, y + dy, z + dz) * near(m, x, y, z); if (k < 0.02f) return; m.point(x, y, z, w * 0.4f, alpha(c, 0)); m.point(x + dx * 0.7f, y + dy * 0.7f, z + dz * 0.7f, w, alpha(c, k)); m.point(x + dx, y + dy, z + dz, w * 0.2f, alpha(0xFFFFFFFF, k)); m.ribbon(SOFT, false, 0, 0.5f); }
    /** Splinters thrown out of a point, mostly along d. */
    static void sparks(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float e, float life, int many, float reach, float w, int a, int b, int salt) {
        if (e <= 0 || e >= life) return;
        for (int i = 0, c = m.some(many, many / 2); i < c; i++) { float q = e / (life * (0.55f + 0.45f * rnd(i, salt))); if (q >= 1) continue; float g = TAU * rnd(i, salt + 1), h = rnd(i, salt + 2) * 2 - 1, o = (float) Math.sqrt(1 - h * h), v = reach * (0.45f + 0.55f * rnd(i, salt + 3)), vx = (cos(g) * o + dx * 1.3f) * v, vy = (h + dy * 1.3f) * v, vz = (sin(g) * o + dz * 1.3f) * v, k = ease(q), l = 0.30f * (1 - q);
            spark(m, x + vx * k, y + vy * k - 0.3f * q * q, z + vz * k, vx * l, vy * l, vz * l, w, i % 2 == 0 ? a : b, 1 - q * q); }
    }

    /** A soft wave over the ground: {@code r} its crest, {@code w} how wide it is, {@code h} how high it stands. No line, no outline. */
    static void swell(MagicMesh m, float x, float y, float z, float r, float w, float h, int c, int top, float k, int seed) {
        if (k < 0.02f || r < 0.05f) return; int s = m.some(36, 18);
        for (int j = 0; j < 4; j++) for (int i = 0; i <= s; i++) { float a = TAU * (i % s) / s, b = 1 + 0.07f * sin(a * 5 + seed) + 0.05f * sin(a * 11 - seed), d = Math.max(0.02f, r * b + (j - 2) * w * (j < 2 ? 0.8f : 0.45f)); node(m, x + cos(a) * d, y + (j == 2 ? h * b : j == 1 ? h * 0.35f : 0.02f), z + sin(a) * d, alpha(j == 2 ? top : c, j == 0 || j == 3 ? 0 : k * (j == 2 ? 0.95f : 0.55f))); }
        m.net(SOFT, false, s + 1);
    }
    /** A pool of it lying on the ground, dark in its middle, light at its wandering shore. */
    static void pool(MagicMesh m, float x, float y, float z, float r, int deep, int shore, float k, float t, int seed) {
        if (k < 0.02f || r < 0.05f) return; int s = m.some(30, 16);
        for (int j = 0; j < 4; j++) for (int i = 0; i <= s; i++) { float a = TAU * (i % s) / s, b = 1 + 0.10f * sin(a * 3 + seed + t * 0.05f) + 0.06f * sin(a * 7 - seed - t * 0.08f), d = r * b * (j == 0 ? 0.02f : j == 1 ? 0.70f : j == 2 ? 0.92f : 1.06f); node(m, x + cos(a) * d, y + 0.03f, z + sin(a) * d, alpha(j == 2 ? shore : deep, j == 3 ? 0 : k * (j == 2 ? 1 : 0.72f))); }
        m.net(SOFT, false, s + 1);
    }
    /** A thin ripple across d where something is passed through; it only lights up and opens. */
    static void ripple(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float r, float w, int c, float k) {
        if (k < 0.02f || r < 0.03f) return; axes(dx, dy, dz); int s = m.some(26, 14);
        for (int j = 0; j < 3; j++) for (int i = 0; i <= s; i++) { float a = TAU * i / s, d = Math.max(0.01f, r + (j - 1) * w), u = cos(a) * d, v = sin(a) * d; node(m, x + UX * u + VX * v, y + UY * u + VY * v, z + UZ * u + VZ * v, alpha(c, j == 1 ? k : 0)); }
        m.net(SOFT, false, s + 1);
    }
    /** Two sides of a direction. */
    static float UX, UY, UZ, VX, VY, VZ;
    static void axes(float x, float y, float z) { float l = 1 / Math.max(1e-4f, far(x, y, z)); x *= l; y *= l; z *= l; boolean up = Math.abs(y) > 0.95f; float a = up ? 1 : 0, b = up ? 0 : 1; UX = b * z; UY = -a * z; UZ = a * y - b * x; l = 1 / Math.max(1e-4f, far(UX, UY, UZ)); UX *= l; UY *= l; UZ *= l; VX = y * UZ - z * UY; VY = z * UX - x * UZ; VZ = x * UY - y * UX; }

    /** How a see-through body is coloured: shade, light, how thick, and between which heights it comes out of the mist. */
    static int dark, light; static float thick, foot, top;
    static void body(int shade, int lit, float k, float from, float full) { dark = shade; light = lit; thick = k; foot = from; top = full; }
    /** One limb: a box from a joint along d, {@code l} long, half widths a (sideways) and b, turned with {@code yaw}. Only what faces you; its edges are lighter. */
    static void limb(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float l, float a, float b, float yaw) {
        float q = 1 / Math.max(1e-4f, far(dx, dy, dz)); dx *= q; dy *= q; dz *= q; float sx = -sin(yaw), sz = cos(yaw), k = sx * dx + sz * dz; sx -= dx * k; float sy = -dy * k; sz -= dz * k; q = 1 / Math.max(1e-4f, far(sx, sy, sz)); sx *= q; sy *= q; sz *= q;
        float fx = dy * sz - dz * sy, fy = dz * sx - dx * sz, fz = dx * sy - dy * sx, cx = x + dx * l / 2, cy = y + dy * l / 2, cz = z + dz * l / 2;
        for (int i = 0; i < 6; i++) {
            int g = i / 2; float s = i % 2 * 2 - 1, nx = (g == 0 ? sx : g == 1 ? dx : fx) * s, ny = (g == 0 ? sy : g == 1 ? dy : fy) * s, nz = (g == 0 ? sz : g == 1 ? dz : fz) * s, h = g == 0 ? a : g == 1 ? l / 2 : b;
            if (nx * (m.eye(0) - cx) + ny * (m.eye(1) - cy) + nz * (m.eye(2) - cz) <= h) continue;
            int col = blend(dark, light, clamp(0.42f + 0.5f * ny + 0.30f * nx + 0.16f * nz));
            for (int e = 0; e < 4; e++) { float u = e % 2 * 2 - 1, v = e / 2 * 2 - 1, A = (g == 0 ? s : u) * a, B = (g == 1 ? s : v) * l / 2, D = (g == 2 ? s : g == 0 ? u : v) * b, px = cx + sx * A + dx * B + fx * D, py = cy + sy * A + dy * B + fy * D, pz = cz + sz * A + dz * B + fz * D; node(m, px, py, pz, alpha(blend(col, light, e == 2 ? 0.55f : 0), thick * smooth((py - foot) / Math.max(0.01f, top - foot)))); }
            m.net(SOFT, false, 2);
        }
    }
    /** A see-through person, feet at y, looking along yaw (0 = +x). {@code walk} swings the legs, {@code reach} lifts the arms forward (1 = level), {@code size} 1 = a player. */
    static void person(MagicMesh m, float x, float y, float z, float yaw, float size, float walk, float reach) {
        float c = cos(yaw), s = sin(yaw), u = size * 0.0586f, lean = 0.10f * Math.min(1, Math.abs(walk));
        for (int i = -1; i < 2; i += 2) { float w = sin(walk) * 0.7f * i; limb(m, x - s * 2 * u * i, y + 12 * u, z + c * 2 * u * i, c * w, -1, s * w, 12 * u, 2 * u, 2 * u, yaw); }
        limb(m, x, y + 12 * u, z, c * lean, 1, s * lean, 12 * u, 4 * u, 2 * u, yaw); limb(m, x + c * lean * 13 * u, y + 24.2f * u, z + s * lean * 13 * u, 0, 1, 0, 7.6f * u, 3.8f * u, 3.8f * u, yaw);
        for (int i = -1; i < 2; i += 2) { float w = reach > 0 ? 0 : -sin(walk) * 0.7f * i, g = reach * 1.5f, dx = sin(g) + w, dy = -cos(g); limb(m, x - s * 6.1f * u * i + c * lean * 11 * u, y + 23 * u, z + c * 6.1f * u * i + s * lean * 11 * u, c * dx, dy, s * dx, 11.5f * u, 2 * u, 2 * u, yaw); }
    }
    /** A see-through open hand with its forearm: the wrist at x y z, the fingers along d. {@code curl} 0 open .. 1 a fist. */
    static void hand(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float size, float curl, float arm) {
        float q = 1 / Math.max(1e-4f, far(dx, dy, dz)); dx *= q; dy *= q; dz *= q; axes(dx, dy, dz); float ux = UX, uy = UY, uz = UZ, vx = VX, vy = VY, vz = VZ, yaw = (float) Math.atan2(dz, dx), u = size;
        if (arm > 0) limb(m, x - dx * arm, y - dy * arm, z - dz * arm, dx, dy, dz, arm, 0.17f * u, 0.17f * u, yaw);
        limb(m, x, y, z, dx, dy, dz, 0.52f * u, 0.28f * u, 0.12f * u, yaw); float bend = curl * 1.5f, a = cos(bend), b = -sin(bend), sg = vy > 0 ? 1 : -1;
        for (int i = 0; i < 4; i++) { float o = (i - 1.5f) * 0.145f * u, l = (i == 0 || i == 3 ? 0.36f : 0.46f) * u, X0 = x + dx * 0.52f * u + ux * o, Y0 = y + dy * 0.52f * u + uy * o, Z0 = z + dz * 0.52f * u + uz * o, ex = dx * a + vx * sg * b, ey = dy * a + vy * sg * b, ez = dz * a + vz * sg * b; limb(m, X0, Y0, Z0, ex, ey, ez, l, 0.060f * u, 0.065f * u, yaw); }
        limb(m, x + dx * 0.14f * u + ux * 0.26f * u, y + dy * 0.14f * u + uy * 0.26f * u, z + dz * 0.14f * u + uz * 0.26f * u, dx + ux * (1 - curl), dy + uy * (1 - curl), dz + uz * (1 - curl), 0.36f * u, 0.07f * u, 0.07f * u, yaw);
    }

    /**
     * The path as a tear in space: it gapes along (sx, sy, sz) by R at every point, {@code open} 0..1. Inside lies the other place, {@code void0} at its middle and {@code void1} at its shore, with lights far behind it;
     * its lips burn in the two colours, the left {@code lipA} and the right {@code lipB}. {@code jag}: how ragged.
     */
    static void tear(MagicMesh m, float sx, float sy, float sz, float open, float jag, int void0, int void1, int lipA, int lipB, float t, int seed) {
        int c = n; n = 0; if (c < 3 || open < 0.02f) return; float k = clamp(open * 2.5f);
        for (int i = 0; i < c; i++) m.point(X[i], Y[i], Z[i], R[i] * open * 1.9f + 0.12f, alpha(i * 2 < c ? lipA : lipB, 0.34f * k * near(m, X[i], Y[i], Z[i]) * smooth(i * 5f / c) * smooth((c - 1 - i) * 5f / c))); m.blade(SOFT, false, 0, 0.5f, sx, sy, sz);
        for (int i = 0; i < c; i++) for (int j = -2; j < 3; j++) { float w = lip(i, j < 0 ? -1 : 1, seed, jag) * R[i] * open * (j == 0 ? 0 : Math.abs(j) == 1 ? 0.62f : 1) * (j < 0 ? -1 : 1); node(m, X[i] + sx * w, Y[i] + sy * w, Z[i] + sz * w, alpha(Math.abs(j) == 2 ? void1 : blend(void0, 0xFF06040A, 0.55f * smooth((0.38f - i / (c - 1f)) * 9)), 0.96f * k)); }
        m.net(SOFT, false, 5);
        for (int i = 0, e = m.some(9, 4); i < e; i++) { float f = 1 + rnd(i, seed + 31) * (c - 3), w = (rnd(i, seed + 32) * 1.3f - 0.65f) * open; int a = (int) f; m.sprite(SOFT, true, X[a] + sx * w * R[a], Y[a] + sy * w * R[a], Z[a] + sz * w * R[a], (0.05f + 0.09f * rnd(i, seed + 33)) * (0.7f + 0.3f * sin(t * 0.5f + i)), 0, alpha(i % 2 == 0 ? lipA : 0xFFFFFFFF, k * near(m, X[a], Y[a], Z[a]))); }
        for (int side = -1; side < 2; side += 2) for (int l = 0; l < 2; l++) { for (int i = 0; i < c; i++) { float w = lip(i, side, seed, jag) * R[i] * open * side; m.point(X[i] + sx * w, Y[i] + sy * w, Z[i] + sz * w, (l == 0 ? 0.11f : 0.035f) * (0.35f + 0.65f * sin(PI * i / (c - 1f))) * (0.6f + 0.4f * Math.min(1.6f, R[i] * 2)), alpha(l == 0 ? side < 0 ? lipA : lipB : 0xFFFFFFFF, k * near(m, X[i], Y[i], Z[i]))); } m.ribbon(SOFT, l == 1, 0, 0.5f); }
    }
    private static float lip(int i, int side, int seed, float jag) { return 1 + jag * (rnd(i * 2 + (side > 0 ? 1 : 0), seed) * 1.5f - 0.6f) * (i % 2 == 0 ? 1 : -0.7f); }
    /** A standing tear: {@code h} high from y up, {@code w} wide to each side, seen across (sx, sz); leaning by {@code lean}. */
    static void gate(MagicMesh m, float x, float y, float z, float h, float w, float lean, float sx, float sz, float open, int void0, int void1, int lipA, int lipB, float t, int seed) {
        n = 0; int c = 13; for (int i = 0; i < c; i++) { float f = i / (c - 1f), o = 2 * f - 1, b = 0.05f * h * (rnd(i, seed + 7) - 0.5f) * (1 - o * o); to(x + sx * (lean * o * h * 0.5f + b), y + h * f, z + sz * (lean * o * h * 0.5f + b), w * (float) Math.pow(Math.max(0, 1 - o * o), 0.75)); }
        tear(m, sx, 0, sz, open, 0.26f, void0, void1, lipA, lipB, t, seed);
    }

    /** What the caster sees of something that surrounds them: runs of magic at both edges of the view, the middle stays free. {@code k} how strong, colours for the left and the right. */
    /** The same with billows of mist: they close in from both sides. */
    static void haze(MagicMesh m, float y, float t, int a, int b, float k, int seed) {
        for (int i = 0, c = m.some(14, 8); i < c; i++) { int s = i % 2 * 2 - 1; float g = s * (0.80f + 0.22f * rnd(i, seed) + 0.05f * sin(t * 0.08f + i)), d = 3.0f + 0.8f * rnd(i, seed + 1), h = -1.3f + 2.7f * frac(rnd(i, seed + 2) + t * 0.006f); mist(m, cos(g) * d, y + h, sin(g) * d, 0.60f + 0.35f * rnd(i, seed + 3), i % 4 < 2 ? a : b, 0.8f * k * smooth((1.4f - Math.abs(h)) * 3), i, t); }
    }
    static void edges(MagicMesh m, float y, float t, int deepA, int mainA, int deepB, int mainB, int core, float k, int seed) {
        if (k < 0.02f) return;
        for (int s = -1; s < 2; s += 2) for (int i = 0; i < 3; i++) { float a = s * (0.74f + 0.13f * i + 0.03f * sin(t * 0.07f + i * 2 + s)), d = 2.7f + 0.25f * i, q = 0.55f + 0.45f * sin(t * 0.11f + i * 2.1f + s); n = 0;
            for (int j = 0; j <= 10; j++) { float f = j / 10f, w = a + s * 0.10f * sin(f * 5 + t * 0.13f + i * 1.9f + seed); to(cos(w) * d, y - 1.35f + 2.8f * f, sin(w) * d, (0.10f + 0.10f * q) * sin(PI * clamp(0.06f + 0.9f * f))); }
            flow(m, s < 0 ? deepA : deepB, s < 0 ? mainA : mainB, core, k * (0.55f + 0.45f * q), k * (0.35f + 0.5f * q), -t * 0.05f); }
    }

    /** The painted tiles every sheet of these magics has at the same place. */
    static final int STONE = 0, SOD = 1, EARTH = 2, OWN = 3;
    private static final float[] Q = new float[20]; private static final int[] C = new int[4];
    /** A firm block of the ground, turned by yaw and tipped by tip; it shrinks away before the camera. */
    static void block(MagicMesh m, int kit, float x, float y, float z, float half, float yaw, float tip, int tile, int lid) {
        half *= MagicArt.debris(m, x, y, z); if (half < 0.02f) return; float c = cos(yaw), s = sin(yaw), a = cos(tip), b = sin(tip), Yx = -c * b, Yy = a, Yz = -s * b, Xx = c * a, Xy = b, Xz = s * a, Zx = Xy * Yz - Xz * Yy, Zy = Xz * Yx - Xx * Yz, Zz = Xx * Yy - Xy * Yx;
        for (int i = 0; i < 6; i++) { int g = i / 2; float e = i % 2 * 2 - 1, nx = (g == 0 ? Xx : g == 1 ? Yx : Zx) * e, ny = (g == 0 ? Xy : g == 1 ? Yy : Zy) * e, nz = (g == 0 ? Xz : g == 1 ? Yz : Zz) * e; if (nx * (m.eye(0) - x) + ny * (m.eye(1) - y) + nz * (m.eye(2) - z) <= half) continue;
            int t = i == 3 ? lid : tile, l = (int) (255 * (0.60f + 0.40f * clamp(0.45f + 0.5f * ny + 0.25f * nx + 0.12f * nz))), col = 0xFF000000 | l << 16 | l << 8 | l;
            for (int k = 0; k < 4; k++) { float p = k == 1 || k == 2 ? 1 : -1, q = k > 1 ? 1 : -1, A = g == 0 ? e : p, B = g == 1 ? e : q, D = g == 2 ? e : g == 0 ? p : q; Q[k * 5] = x + (Xx * A + Yx * B + Zx * D) * half; Q[k * 5 + 1] = y + (Xy * A + Yy * B + Zy * D) * half; Q[k * 5 + 2] = z + (Xz * A + Yz * B + Zz * D) * half; Q[k * 5 + 3] = (64.5f + 32 * (t % 2) + 31 * (p + 1) / 2) / 512; Q[k * 5 + 4] = (256.5f + 32 * (t / 2) + 31 * (1 - q) / 2) / 512; C[k] = col; } m.face(kit, false, Q, C); }
    }
    /** A run of magic on an arc from one place to another, {@code high} over the straight line, from {@code q0} to {@code q1} of the way; it winds a little. */
    static void arc(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float high, float q0, float q1, float w, float wind, int deep, int main, int core, float k, float t) {
        q0 = clamp(q0); q1 = clamp(q1); if (q1 - q0 < 0.01f) return; n = 0; for (int i = 0; i <= 14; i++) { float g = i / 14f, f = mix(q0, q1, g), b = sin(PI * f), a = f * 9 + t * 0.2f; to(mix(x0, x1, f) + wind * cos(a) * b * 0.4f, mix(y0, y1, f) + high * 4 * f * (1 - f) + wind * sin(a) * b, mix(z0, z1, f) + wind * cos(a) * b, w * (0.25f + 0.75f * g)); } flow(m, deep, main, core, 0, k, -t * 0.1f);
    }
}
