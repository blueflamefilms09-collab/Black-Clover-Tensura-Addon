package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Things the trios are built from: a chain of real links, pointed solids, liquid metal, see-through crystal, jagged lightning, drops, rings. No allocation per frame. Render thread only. */
public final class FlowSolids {
    private FlowSolids() {}

    // ------------------------------------------------------------------ chains
    private static final float[] LU = {1, 1, 0.62f, -0.62f, -1, -1, -0.62f, 0.62f}, LV = {-0.42f, 0.42f, 1, 1, 0.42f, -0.42f, -1, -1}, NU = {0.92f, 0.92f, 0.38f, -0.38f, -0.92f, -0.92f, -0.38f, 0.38f}, NV = {-0.38f, 0.38f, 0.92f, 0.92f, 0.38f, -0.38f, -0.92f, -0.92f}, E = new float[9];

    /** One link bent from a square bar, flat or on its edge. Only the sides that face you: at most 16 faces. {@code s} 1 = a link of 0.27 blocks. */
    static void link(MagicMesh m, float x, float y, float z, float tx, float ty, float tz, boolean edge, float s, int dark, int light, int shine, float hot, float left) {
        s *= smooth((len(m.eye(0) - x, m.eye(1) - y, m.eye(2) - z) - 0.40f) / 0.55f); if (s < 0.05f) return;       // never a bar of iron across your own eyes
        float half = 0.137f * s, wide = 0.074f * s, bar = 0.021f * s, ax = tz, ay = 0, az = -tx, l = len(ax, ay, az);
        if (l < 0.05f) { ax = 1; az = 0; l = 1; }
        ax /= l; az /= l;
        float bx = ty * az - tz * ay, by = tz * ax - tx * az, bz = tx * ay - ty * ax;
        E[0] = tx; E[1] = ty; E[2] = tz; E[3] = edge ? bx : ax; E[4] = edge ? by : ay; E[5] = edge ? bz : az; E[6] = edge ? -ax : bx; E[7] = edge ? -ay : by; E[8] = edge ? -az : bz;
        for (int i = 0; i < 8; i++) {
            int j = (i + 1) % 8; float ou = NU[i] + NU[j], ov = NV[i] + NV[j], o = (float) Math.sqrt(ou * ou + ov * ov); ou /= o; ov /= o;
            float cu = (LU[i] + LU[j]) * 0.5f * half, cv = (LV[i] + LV[j]) * 0.5f * wide, ex = m.eye(0) - x - E[0] * cu - E[3] * cv, ey = m.eye(1) - y - E[1] * cu - E[4] * cv, ez = m.eye(2) - z - E[2] * cu - E[5] * cv;
            float so = (E[0] * ou + E[3] * ov) * ex + (E[1] * ou + E[4] * ov) * ey + (E[2] * ou + E[5] * ov) * ez >= 0 ? 1 : -1, sz = E[6] * ex + E[7] * ey + E[8] * ez >= 0 ? 1 : -1;
            for (int f = 0; f < 2; f++) {
                float nx = f == 0 ? (E[0] * ou + E[3] * ov) * so : E[6] * sz, ny = f == 0 ? (E[1] * ou + E[4] * ov) * so : E[7] * sz, nz = f == 0 ? (E[2] * ou + E[5] * ov) * so : E[8] * sz;
                int c = alpha(blend(shade(dark, light, nx, ny, nz), shine, clamp(hot + (f == 0 && so > 0 ? 0.22f : 0))), left);
                for (int k = 0; k < 4; k++) {
                    int g = k < 2 ? i : j; float d = k % 2 == 0 ? -bar : bar, n = f == 0 ? so * bar : d, w = f == 0 ? d : sz * bar, u = LU[g] * half + NU[g] * n, v = LV[g] * wide + NV[g] * n;
                    m.node(x + E[0] * u + E[3] * v + E[6] * w, y + E[1] * u + E[4] * v + E[7] * w, z + E[2] * u + E[5] * v + E[8] * w, 0.4f, 0.4f, c);
                }
                m.net(MOON, false, 2);
            }
        }
    }

    /** A chain through the first {@code n} points of X, Y, Z: links of the size {@code s}, larger ones when more than {@code most} would be needed; {@code run} 0..1 is a glint that wanders along it. Far away it is a flat band. */
    static void chain(MagicMesh m, int n, float s, int most, int dark, int light, int shine, float run, float hot, float left) {
        float all = 0; for (int i = 1; i < n; i++) all += len(X[i] - X[i - 1], Y[i] - Y[i - 1], Z[i] - Z[i - 1]);
        if (all < 0.05f || left < 0.03f) return;
        if (m.some(100, 20) < 45) { for (int i = 0; i < n; i++) m.point(X[i], Y[i], Z[i], 0.075f * s, alpha(light, left)); m.ribbon(CHAIN, false, Math.round(all / (0.225f * s)), 0); return; }
        s = Math.max(s, all / (0.215f * most));
        float pitch = 0.215f * s, need = pitch * 0.5f, walked = 0; int k = 0;
        for (int i = 1; i < n; i++) {
            float dx = X[i] - X[i - 1], dy = Y[i] - Y[i - 1], dz = Z[i] - Z[i - 1], l = len(dx, dy, dz); if (l < 1e-5f) continue;
            for (; walked + l >= need && k < most; need += pitch, k++) { float f = (need - walked) / l; link(m, X[i - 1] + dx * f, Y[i - 1] + dy * f, Z[i - 1] + dz * f, dx / l, dy / l, dz / l, k % 2 == 1, s, dark, light, shine, hot + 0.42f * clamp(1 - Math.abs(need / all - run) * 7), left); }
            walked += l;
        }
    }

    // ------------------------------------------------------------------ pointed solids
    /** A firm pointed body with flat faces along dx, dy, dz: thin at its foot, widest at {@code belly} 0..1 of the way, then to a point. {@code flat} 1 = round, less = a blade. 2 faces a side. */
    public static void point3(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float half, float foot, float belly, float flat, int sides, float turn, int dark, int light, float left) {
        axes(dx, dy, dz);
        for (int s = 0; s < sides; s++) {
            float a = turn + TAU * s / sides, b = turn + TAU * (s + 1) / sides, c = (a + b) / 2, nu = cos(c) * flat, nv = sin(c), l = (float) Math.sqrt(nu * nu + nv * nv); nu /= l; nv /= l;
            float nx = F[3] * nu + F[6] * nv, ny = F[4] * nu + F[7] * nv, nz = F[5] * nu + F[8] * nv;
            if (nx * (m.eye(0) - x - dx * 0.5f) + ny * (m.eye(1) - y - dy * 0.5f) + nz * (m.eye(2) - z - dz * 0.5f) < -half * 1.5f) continue;     // turned away
            int col = alpha(shade(dark, light, nx, ny, nz), left), top = alpha(blend(shade(dark, light, nx + F[0] * 0.4f, ny + F[1] * 0.4f, nz + F[2] * 0.4f), light, 0.35f), left);
            for (int k = 0; k < 3; k++) for (int e = 0; e < 2; e++) {
                float g = e == 0 ? a : b, r = k == 0 ? foot : k == 1 ? half : 0, f = k == 0 ? 0 : k == 1 ? belly : 1, u = cos(g) * r, v = sin(g) * r * flat;
                m.node(x + dx * f + F[3] * u + F[6] * v, y + dy * f + F[4] * u + F[7] * v, z + dz * f + F[5] * u + F[8] * v, 0.4f, 0.4f, k == 2 ? top : col);
            }
            m.net(MOON, false, 2);
        }
    }

    /** A see-through crystal with six flat sides and a point: the far sides first, then the near ones, then its bright edges and a light inside. At most 27 faces. */
    static void crystal(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float half, float turn, int deep, int pale, float left) {
        if (left < 0.03f || len(dx, dy, dz) < 0.02f) return;
        axes(dx, dy, dz);
        int sides = m.some(6, 4); float belly = 0.74f;
        for (int pass = 0; pass < 2; pass++) for (int s = 0; s < sides; s++) {
            float a = turn + TAU * s / sides, b = turn + TAU * (s + 1) / sides, c = (a + b) / 2, nx = F[3] * cos(c) + F[6] * sin(c), ny = F[4] * cos(c) + F[7] * sin(c), nz = F[5] * cos(c) + F[8] * sin(c);
            boolean near = nx * (m.eye(0) - x - nx * half) + ny * (m.eye(1) - y - ny * half) + nz * (m.eye(2) - z - nz * half) > 0;
            if (near != (pass == 1)) continue;
            int col = blend(deep, pale, clamp(0.35f + 0.65f * (nx * 0.36f + ny * 0.6f + nz * 0.36f) + (s % 2 == 0 ? 0.18f : 0)));
            for (int k = 0; k < 3; k++) for (int e = 0; e < 2; e++) {
                float g = e == 0 ? a : b, r = k == 0 ? half * 0.82f : k == 1 ? half : 0, f = k == 0 ? 0 : k == 1 ? belly : 1;
                m.node(x + dx * f + (F[3] * cos(g) + F[6] * sin(g)) * r, y + dy * f + (F[4] * cos(g) + F[7] * sin(g)) * r, z + dz * f + (F[5] * cos(g) + F[8] * sin(g)) * r, 0.5f, 0.5f, alpha(k == 2 ? blend(col, 0xFFFFFFFF, 0.6f) : k == 1 ? blend(col, 0xFFFFFFFF, 0.25f) : col, left * (near ? 0.58f : 0.42f)));
            }
            m.net(SOFT, false, 2);
        }
        for (int s = 0; s < sides; s++) {
            float a = turn + TAU * s / sides, ux = F[3] * cos(a) + F[6] * sin(a), uy = F[4] * cos(a) + F[7] * sin(a), uz = F[5] * cos(a) + F[8] * sin(a);
            if (ux * (m.eye(0) - x) + uy * (m.eye(1) - y) + uz * (m.eye(2) - z) < 0) continue;
            for (int k = 0; k < 3; k++) { float r = k == 0 ? half * 0.82f : k == 1 ? half : 0, f = k == 0 ? 0 : k == 1 ? belly : 1; m.point(x + dx * f + ux * r, y + dy * f + uy * r, z + dz * f + uz * r, 0.01f + half * 0.07f, alpha(blend(pale, 0xFFFFFFFF, 0.7f), left * (k == 0 ? 0.45f : 0.95f))); }
            m.ribbon(RIBBON, false, 0, 0.5f);
        }
        m.streak(SOFT, true, x + dx * 0.1f, y + dy * 0.1f, z + dz * 0.1f, dx * 0.7f, dy * 0.7f, dz * 0.7f, half * 0.9f, alpha(pale, 0.05f * left), alpha(pale, 0.35f * left));
    }

    // ------------------------------------------------------------------ liquid metal
    /** What polished silver shows at a place: bright sky above, a hard dark horizon, the ground below. {@code n} is the way its surface looks. */
    public static int silver(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float left) {
        float l = Math.max(1e-5f, len(nx, ny, nz)); nx /= l; ny /= l; nz /= l;
        float vx = m.eye(0) - x, vy = m.eye(1) - y, vz = m.eye(2) - z; l = Math.max(1e-5f, len(vx, vy, vz)); vx /= l; vy /= l; vz /= l;
        float d = 2 * (nx * vx + ny * vy + nz * vz), ry = d * ny - vy, rx = d * nx - vx;
        int c = ry > 0 ? blend(0xFFF4F7FF, 0xFF6F7F9E, smooth(ry * 1.2f)) : ry > -0.4f ? blend(0xFF1A1F2C, 0xFF555D70, smooth(-ry / 0.4f)) : blend(0xFF555D70, 0xFFA8B0C2, smooth((-ry - 0.4f) / 0.6f));
        if (ry > 0.35f && rx > 0.45f) c = blend(c, 0xFFFFFFFF, 0.8f * smooth((rx - 0.45f) * 5));       // the sun in it
        return alpha(c, left);
    }

    /** A body of liquid metal through the first {@code n} points of X, Y, Z with the half widths W. */
    public static void metal(MagicMesh m, int n, int sides, float left) {
        float px = 0.31f, py = 0.2f, pz = 0.93f;
        sides = m.some(sides, 5);
        for (int i = 0; i < n; i++) {
            int a = Math.max(0, i - 1), b = Math.min(n - 1, i + 1);
            float dx = X[b] - X[a], dy = Y[b] - Y[a], dz = Z[b] - Z[a], l = Math.max(1e-5f, len(dx, dy, dz)), slope = (W[b] - W[a]) / l; dx /= l; dy /= l; dz /= l;
            float k = px * dx + py * dy + pz * dz; px -= k * dx; py -= k * dy; pz -= k * dz; l = Math.max(1e-5f, len(px, py, pz)); px /= l; py /= l; pz /= l;
            float qx = dy * pz - dz * py, qy = dz * px - dx * pz, qz = dx * py - dy * px;
            for (int s = 0; s <= sides; s++) {
                float g = TAU * s / sides, c = cos(g), e = sin(g), nx = px * c + qx * e, ny = py * c + qy * e, nz = pz * c + qz * e, x = X[i] + nx * W[i], y = Y[i] + ny * W[i], z = Z[i] + nz * W[i];
                m.node(x, y, z, 0.4f, 0.4f, silver(m, x, y, z, nx - slope * dx, ny - slope * dy, nz - slope * dz, left));
            }
        }
        m.net(MOON, false, sides + 1);
    }

    /** A drop of it that flies along vx, vy, vz: round in front, drawn out behind. */
    public static void drop(MagicMesh m, float x, float y, float z, float vx, float vy, float vz, float r, float left) {
        if (r < 0.012f) return;
        float l = Math.max(1e-4f, len(vx, vy, vz)), tail = r * (1 + Math.min(2.2f, l * 5)); vx /= l; vy /= l; vz /= l;
        int k0 = m.some(100, 0) < 30 ? 5 : 6;
        for (int i = 0; i < k0; i++) { float g = PI * i / (k0 - 1), c = -cos(g), k = c < 0 ? tail : r; X[i] = x + vx * c * k; Y[i] = y + vy * c * k; Z[i] = z + vz * c * k; W[i] = Math.max(0.001f, r * sin(g)); }
        metal(m, k0, k0 == 5 ? 5 : 8, left);
        if (k0 > 5) m.sprite(SPARK, true, x + 0.25f * r, y + 0.75f * r, z + 0.25f * r, r * 1.1f, 0, alpha(0xFFFFFFFF, 0.8f * left));      // the sun in it
    }

    // ------------------------------------------------------------------ lightning
    /** A jagged arc between two points; {@code seed} picks its bends, {@code upTo} 0..1 how far it has come. A dark blue sleeve keeps it blue before a bright sky. About 3 faces a bend. */
    public static void arc(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, int n, float wild, float half, int seed, float upTo, float on, int deep, int glow, int core) {
        if (on < 0.03f || upTo < 0.04f) return;
        n = Math.max(m.some(100, 0) < 30 ? 3 : Math.min(n, 9), Math.min(38, m.some(n, 4)));
        float dx = x1 - x0, dy = y1 - y0, dz = z1 - z0; axes(dx, dy, dz);
        for (int i = 0; i <= n; i++) {
            float f = upTo * i / n, k = wild * (float) Math.sqrt(Math.max(0, 4 * f * (1 - f))) * (upTo < 1 && i == n ? 0.4f : 1) * (0.2f + 0.8f * smooth(len(x0 + dx * f - m.eye(0), y0 + dy * f - m.eye(1), z0 + dz * f - m.eye(2)) / 5)), u = (rnd(i, seed) - 0.5f) * 2 * k, v = (rnd(i, seed + 7) - 0.5f) * 2 * k;
            X[i] = x0 + dx * f + F[3] * u + F[6] * v; Y[i] = y0 + dy * f + F[4] * u + F[7] * v; Z[i] = z0 + dz * f + F[5] * u + F[8] * v;
        }
        float ex = x0 + dx * 0.5f - m.eye(0), ey = y0 + dy * 0.5f - m.eye(1), ez = z0 + dz * 0.5f - m.eye(2), end = Math.abs(ex * dx + ey * dy + ez * dz) / Math.max(1e-4f, len(ex, ey, ez) * len(dx, dy, dz)), side = 1 - 0.75f * smooth((end - 0.7f) / 0.28f);       // seen along its length every glow would lie on the next
        for (int o = 0; o < 4; o++) {
            for (int i = 0; i <= n; i++) { float near = smooth(len(X[i] - m.eye(0), Y[i] - m.eye(1), Z[i] - m.eye(2)) / 3f); m.point(X[i], Y[i], Z[i], near * half * (0.8f + 0.2f * side) * (o == 0 ? 2.5f : o == 1 ? 8 * side : o == 2 ? 1.5f : 0.75f) * (0.75f + 0.5f * rnd(i, seed + 3)), alpha(o == 0 ? deep : o == 3 ? core : glow, on * smooth(near * 6) * (o == 0 ? 0.75f : o == 1 ? 0.32f * side : 0.85f + 0.15f * side))); }       // thin beside your own eyes, never a bar of light
            m.ribbon(o < 2 ? SOFT : RIBBON, o != 0, o < 2 ? 0 : 1.5f, 0.5f);
        }
    }

    /** A torn piece of rock: two uneven points back to back, turning. About 12 faces. */
    public static void rock(MagicMesh m, float x, float y, float z, float s, float turn, int dark, int light) {
        if (s < 0.01f) return;
        float a = cos(turn) * 0.75f, b = 0.45f + 0.35f * sin(turn * 1.7f), c = sin(turn) * 0.75f, l = s / len(a, b, c); a *= l; b *= l; c *= l;
        point3(m, x, y, z, a, b, c, s * 0.80f, s * 0.86f, 0.42f, 0.72f, 5, turn * 2.3f, dark, light, 1); point3(m, x, y, z, -a * 0.8f, -b * 0.8f, -c * 0.8f, s * 0.62f, s * 0.86f, 0.5f, 0.72f, 5, -turn * 2.3f, dark, light, 1);
    }

    /** A box from its middle and three half sides; only what faces you. */
    static void box(MagicMesh m, float x, float y, float z, float ax, float ay, float az, float bx, float by, float bz, float cx, float cy, float cz, int dark, int light, float left) {
        for (int f = 0; f < 6; f++) {
            int g = f / 2; float s = f % 2 == 0 ? 1 : -1, nx = s * (g == 0 ? ax : g == 1 ? bx : cx), ny = s * (g == 0 ? ay : g == 1 ? by : cy), nz = s * (g == 0 ? az : g == 1 ? bz : cz), ux = g == 0 ? bx : ax, uy = g == 0 ? by : ay, uz = g == 0 ? bz : az, vx = g == 2 ? bx : cx, vy = g == 2 ? by : cy, vz = g == 2 ? bz : cz;
            if (nx * (m.eye(0) - x - nx) + ny * (m.eye(1) - y - ny) + nz * (m.eye(2) - z - nz) <= 0) continue;
            float l = len(nx, ny, nz); int c = alpha(shade(dark, light, nx / l, ny / l, nz / l), left);
            for (int i = 0; i < 4; i++) { float u = i % 2 == 0 ? -1 : 1, v = i < 2 ? -1 : 1; m.node(x + nx + ux * u + vx * v, y + ny + uy * u + vy * v, z + nz + uz * u + vz * v, 0.4f, 0.4f, c); }
            m.net(MOON, false, 2);
        }
    }

    /** A ring bent from a square bar round the direction n: firm, with light and shade. 4 faces a step. */
    static void hoop(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float r, float bar, float high, float turn, int n, int dark, int light, float left) {
        if (r < 0.02f || left < 0.04f) return;
        axes(nx, ny, nz); n = Math.max(8, m.some(n, 10));
        for (int f = 0; f < 4; f++) {
            for (int i = 0; i <= n; i++) {
                float a = turn + TAU * i / n, c = cos(a), d = sin(a), ox = F[3] * c + F[6] * d, oy = F[4] * c + F[7] * d, oz = F[5] * c + F[8] * d, up = f == 2 ? 1 : f == 3 ? -1 : 0, o = f == 0 ? 1 : f == 1 ? -1 : 0;
                int col = alpha(shade(dark, light, ox * o + F[0] * up, oy * o + F[1] * up, oz * o + F[2] * up), left);
                for (int e = -1; e < 2; e += 2) { float q = r + (f < 2 ? o : e) * bar, h = (f < 2 ? e : up) * high; m.node(x + ox * q + F[0] * h, y + oy * q + F[1] * h, z + oz * q + F[2] * h, 0.4f, 0.4f, col); }
            }
            m.net(MOON, false, 2);
        }
    }

    /** What {@link #lathe} turns: height and radius of each point, and its two colours. */
    private static final float[] TH = new float[24], TR = new float[24];
    private static final int[] TD = new int[24], TL = new int[24];
    private static int turned, gloss;
    static void profile() { turned = 0; gloss = 0; }
    /** The same for polished things: with this glint where the light meets the eye. */
    static void profile(int shine) { turned = 0; gloss = shine; }
    static void turn(float high, float r, int dark, int light) { TH[turned] = high; TR[turned] = r; TD[turned] = dark; TL[turned++] = light; }

    /** A body turned on a lathe, its foot at x y z, its axis along a; first {@link #profile}, then a {@link #turn} for each point from the foot up. */
    static void lathe(MagicMesh m, float x, float y, float z, float ax, float ay, float az, int sides, float spin, float left) {
        if (left < 0.04f) return; axes(ax, ay, az); sides = m.some(sides, 5); int n = turned;
        for (int i = 0; i < n; i++) {
            int a = Math.max(0, i - 1), b = Math.min(n - 1, i + 1); float dh = TH[b] - TH[a], dr = TR[b] - TR[a], l = Math.max(1e-5f, len(dh, dr, 0)); dh /= l; dr /= l;
            for (int s = 0; s <= sides; s++) { float g = spin + TAU * (s % sides) / sides, c = cos(g), d = sin(g), ox = F[3] * c + F[6] * d, oy = F[4] * c + F[7] * d, oz = F[5] * c + F[8] * d; float px = x + F[0] * TH[i] + ox * TR[i], py = y + F[1] * TH[i] + oy * TR[i], pz = z + F[2] * TH[i] + oz * TR[i], nx = ox * dh - F[0] * dr, ny = oy * dh - F[1] * dr, nz = oz * dh - F[2] * dr; int k; if (gloss == 0) k = alpha(shade(TD[i], TL[i], nx, ny, nz), left); else { FlowWet.dye(TD[i], TL[i], gloss); k = FlowWet.wet(m, px, py, pz, nx, ny, nz, left); } m.node(px, py, pz, 0.4f, 0.4f, k); }
        }
        m.net(MOON, false, sides + 1);
    }

    /** A firm rope through the first {@code n} points of X, Y, Z with the half widths W that is {@code core} where it faces you and turns to {@code edge} at its outline: a beam of light, an arm of shadow. */
    static void rimmed(MagicMesh m, int n, int sides, int core, int edge, float left) {
        if (left < 0.04f) return; float px = 0.31f, py = 0.2f, pz = 0.93f; sides = m.some(sides, 4);
        for (int i = 0; i < n; i++) {
            int a = Math.max(0, i - 1), b = Math.min(n - 1, i + 1); float dx = X[b] - X[a], dy = Y[b] - Y[a], dz = Z[b] - Z[a], l = Math.max(1e-5f, len(dx, dy, dz)); dx /= l; dy /= l; dz /= l;
            float k = px * dx + py * dy + pz * dz; px -= k * dx; py -= k * dy; pz -= k * dz; l = Math.max(1e-5f, len(px, py, pz)); px /= l; py /= l; pz /= l; float qx = dy * pz - dz * py, qy = dz * px - dx * pz, qz = dx * py - dy * px;
            for (int s = 0; s <= sides; s++) { float g = TAU * s / sides, c = cos(g), e = sin(g), nx = px * c + qx * e, ny = py * c + qy * e, nz = pz * c + qz * e, x = X[i] + nx * W[i], y = Y[i] + ny * W[i], z = Z[i] + nz * W[i]; m.node(x, y, z, 0.4f, 0.4f, alpha(rim(m, x, y, z, nx, ny, nz, core, edge), left)); }
        }
        m.net(MOON, false, sides + 1);
    }
    /** {@code core} where a surface looks at you, {@code edge} where it turns away. */
    static int rim(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, int core, int edge) {
        float ex = m.eye(0) - x, ey = m.eye(1) - y, ez = m.eye(2) - z, k = 1 - Math.abs(nx * ex + ny * ey + nz * ez) / Math.max(1e-5f, len(ex, ey, ez) * len(nx, ny, nz)); return blend(core, edge, clamp(1.25f * k * k));
    }

    // ------------------------------------------------------------------ small things
    /** A clean thin ring that runs out along the plane across n. */
    static void ripple(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float r, float open, int argb) {
        if (open <= 0 || open >= 1) return;
        float o = ease(open) * r, w = 0.12f * r * (1 - 0.5f * open);
        m.ring(0, Math.max(0.01f, o - w), alpha(argb, 0)); m.ring(0, o, alpha(argb, 0.9f * (1 - open))); m.ring(0, o + 0.35f * w, alpha(argb, 0));
        m.turned(SOFT, false, x, y, z, nx, ny, nz, 30, 0, 0, 0.5f, 0.5f, 0, EVEN);
    }

    /** Sparks that spring from a point and fall; {@code e} 0..1. */
    static void sparks(MagicMesh m, float x, float y, float z, float reach, float e, int many, int salt, int from, int to) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, n = m.some(many, many / 3); i < n; i++) {
            float u = 1 - 2 * (i + 0.5f) / n, a = i * 2.39996f, s = (float) Math.sqrt(1 - u * u), d = reach * (0.4f + 0.8f * rnd(i, salt)) * ease(e), dx = cos(a) * s, dz = sin(a) * s, l = 0.28f * reach * (1 - e);
            m.streak(SPARK, true, x + dx * d, y + u * d - 0.8f * reach * e * e, z + dz * d, dx * l, u * l - 0.5f * l * e, dz * l, 0.05f * reach, alpha(to, 0.5f * (1 - e)), alpha(from, 1 - e * e));
        }
    }
    /** The i-th of n directions spread evenly over a ball: 0 x, 1 y, 2 z. */
    static float way(int i, int n, int axis) { float u = 1 - 2 * (i + 0.5f) / n, s = (float) Math.sqrt(1 - u * u), a = i * 2.39996f; return axis == 1 ? u : axis == 0 ? cos(a) * s : sin(a) * s; }

    /** Lines of light that climb round the middle, wide at one end and thin at the other: the magic between the solid pieces. {@code r0} and {@code r1} the radius below and above. */
    static void swirl(MagicMesh m, float y, float high, float r0, float r1, int strands, float turn, float wide, int glow, int core, float left) {
        if (left < 0.04f || high < 0.02f) return;
        int n = Math.max(8, m.some(18, 8));
        for (int k = 0; k < strands; k++) for (int o = 0; o < 2; o++) {
            for (int i = 0; i <= n; i++) { float f = i / (float) n, a = turn + k * TAU / strands + f * 4.2f, q = mix(r0, r1, smooth(f)); m.point(cos(a) * q, y + high * f, sin(a) * q, wide * (o == 0 ? 1 : 0.32f) * sin(PI * Math.min(1, 0.06f + f)), alpha(o == 0 ? glow : core, left * (o == 0 ? 0.55f : 0.95f) * smooth((1 - f) * 3) * smooth(f * 6))); }
            m.ribbon(RIBBON, true, 0, 0.5f);
        }
    }
}
