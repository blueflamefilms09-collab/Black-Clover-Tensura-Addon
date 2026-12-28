package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Barrier Magic, the way the devil's captain Jester casts it: a honeycomb of see-through violet cells with bright edges that is folded into whatever is needed, a cannon, a dome, a shell, and drawn back into the body. */
final class BarrierFlow implements FlowTrio {
    private static final int DEEP = 0xFF6A3FC0, FACE = 0xFFB68AF0, EDGE = 0xFFFBE8FF, PINK = 0xFFE9A0FF, WHITE = 0xFFFFFFFF;
    /** The cells of a sphere, seen from its middle: where x, y, z, one corner x, y, z, radius, corners. */
    private static final float[] FINE = honeycomb(3), WIDE = honeycomb(2);
    /** The cell being drawn: towards its first corner, across, out. */
    private static float ax, ay, az, bx, by, bz, nx, ny, nz;

    private static float[] honeycomb(int f) {
        float g = 1.618034f; float[][] v = {{-1, g, 0}, {1, g, 0}, {-1, -g, 0}, {1, -g, 0}, {0, -1, g}, {0, 1, g}, {0, -1, -g}, {0, 1, -g}, {g, 0, -1}, {g, 0, 1}, {-g, 0, -1}, {-g, 0, 1}};
        int[] s = {0, 11, 5, 0, 5, 1, 0, 1, 7, 0, 7, 10, 0, 10, 11, 1, 5, 9, 5, 11, 4, 11, 10, 2, 10, 7, 6, 7, 1, 8, 3, 9, 4, 3, 4, 2, 3, 2, 6, 3, 6, 8, 3, 8, 9, 4, 9, 5, 2, 4, 11, 6, 2, 10, 8, 6, 7, 9, 8, 1};
        java.util.List<float[]> p = new java.util.ArrayList<>();
        for (int i = 0; i < 60; i += 3) for (int a = 0; a <= f; a++) for (int b = 0; a + b <= f; b++) {
            float[] q = new float[3]; for (int k = 0; k < 3; k++) q[k] = (v[s[i]][k] * a + v[s[i + 1]][k] * b + v[s[i + 2]][k] * (f - a - b)); float l = len(q[0], q[1], q[2]); boolean old = false; for (int k = 0; k < 3; k++) q[k] /= l;
            for (float[] o : p) old |= len(o[0] - q[0], o[1] - q[1], o[2] - q[2]) < 0.01f; if (!old) p.add(q);
        }
        p.sort((a, b) -> Float.compare(a[1], b[1])); float[] out = new float[p.size() * 8];
        for (int i = 0; i < p.size(); i++) {
            float[] a = p.get(i), near = null; float best = 9; int many = 0; for (float[] b : p) { float d = len(a[0] - b[0], a[1] - b[1], a[2] - b[2]); if (d > 0.01f && d < best) { best = d; near = b; } }
            for (float[] b : p) { float d = len(a[0] - b[0], a[1] - b[1], a[2] - b[2]); if (d > 0.01f && d < best * 1.45f) many++; }
            many = many <= 5 ? 5 : 6; float ux = near[0] - a[0], uy = near[1] - a[1], uz = near[2] - a[2], k = ux * a[0] + uy * a[1] + uz * a[2]; ux -= k * a[0]; uy -= k * a[1]; uz -= k * a[2]; float l = len(ux, uy, uz), h = PI / many, wx = a[1] * uz - a[2] * uy, wy = a[2] * ux - a[0] * uz, wz = a[0] * uy - a[1] * ux;
            float[] c = {a[0], a[1], a[2], (ux * cos(h) + wx * sin(h)) / l, (uy * cos(h) + wy * sin(h)) / l, (uz * cos(h) + wz * sin(h)) / l, best / 2 / cos(h) * 1.04f, many}; System.arraycopy(c, 0, out, i * 8, 8);
        }
        return out;
    }

    private static void look(float x, float y, float z, float cx, float cy, float cz) { nx = x; ny = y; nz = z; ax = cx; ay = cy; az = cz; bx = ny * az - nz * ay; by = nz * ax - nx * az; bz = nx * ay - ny * ax; }

    /** One cell: a thin violet pane you see through, darker towards its rim, in a firm bright frame with a soft glow. {@code lit} 0..1 lights it up. 24 faces, 12 from afar. */
    private static void cell(MagicMesh m, float x, float y, float z, float r, int n, float lit, float left) {
        if (r < 0.02f || left < 0.03f) return; boolean near = m.some(100, 20) > 45; lit = clamp(lit);
        float ex = m.eye(0) - x, ey = m.eye(1) - y, ez = m.eye(2) - z, slant = 1 - Math.abs(ex * nx + ey * ny + ez * nz) / Math.max(1e-4f, len(ex, ey, ez)); int in = alpha(blend(FACE, WHITE, 0.7f * lit), left * clamp(0.20f + 0.22f * slant + 0.45f * lit)), rim = alpha(blend(DEEP, FACE, 0.45f + 0.5f * lit), left * clamp(0.48f + 0.25f * slant + 0.3f * lit));
        for (int i = 0; i < 2; i++) for (int k = 0; k <= n; k++) { float a = (k % n) * TAU / n, q = i * r * 0.90f, c = cos(a) * q, d = sin(a) * q; m.node(x + ax * c + bx * d, y + ay * c + by * d, z + az * c + bz * d, 0.5f, 0.5f, i == 0 ? in : rim); } m.net(SOFT, false, n + 1);
        for (int i = 0; i < 2; i++) for (int k = 0; k <= n; k++) { float a = (k % n) * TAU / n, q = r * (i == 0 ? 0.865f : 0.955f), c = cos(a) * q, d = sin(a) * q; m.node(x + ax * c + bx * d, y + ay * c + by * d, z + az * c + bz * d, 0.4f, 0.4f, alpha(blend(EDGE, WHITE, i == 0 ? 0.6f : lit), left)); } m.net(MOON, false, n + 1);
        if (near) for (int i = 0; i < 3; i++) for (int k = 0; k <= n; k++) { float a = (k % n) * TAU / n, q = r * (i == 0 ? 0.66f : i == 1 ? 0.91f : 1.06f), c = cos(a) * q, d = sin(a) * q; m.node(x + ax * c + bx * d, y + ay * c + by * d, z + az * c + bz * d, 0.5f, 0.5f, alpha(PINK, i == 1 ? (0.55f + 0.45f * lit) * left : 0)); if (i == 2 && k == n) m.net(SOFT, true, n + 1); }
    }

    /** A flat honeycomb of 7 or 19 cells that looks along x; {@code apart} how far its cells stand from each other, {@code bend} how much its rim leans back. */
    private static void comb(MagicMesh m, float x, float y, float z, float r, float grow, float apart, float bend, float turn, float lit, float left, int cells) {
        for (int i = 0; i < cells; i++) {
            int ring = i == 0 ? 0 : i < 7 ? 1 : 2, k = i == 0 ? 0 : i < 7 ? i - 1 : i - 7; float a = ring == 2 ? k * TAU / 12 : k * TAU / 6 + TAU / 12, far = ring == 0 ? 0 : ring == 1 ? 1.732f : k % 2 == 0 ? 3.0f : 3.464f; if (ring == 2) a = k * TAU / 12 + (0);
            float g = ease(grow * 1.6f - 0.3f * ring); if (g < 0.04f) continue; a += turn; float q = r * far * (1 + apart), c = cos(a), d = sin(a), lean = bend * far; float l = (float) Math.sqrt(1 + lean * lean); look(1 / l, c * lean / l, d * lean / l, 0, cos(turn), sin(turn));
            float k2 = nx * ax + ny * ay + nz * az; ax -= k2 * nx; ay -= k2 * ny; az -= k2 * nz; k2 = len(ax, ay, az); ax /= k2; ay /= k2; az /= k2; look(nx, ny, nz, ax, ay, az); cell(m, x - bend * far * far * r * 0.5f, y + c * q, z + d * q, r * g, 6, lit * (1 - 0.25f * ring), left);
        }
    }

    /** A six-sided bar of barrier along x with bright edges, from x0 to x1. */
    private static void bar(MagicMesh m, float x0, float x1, float r, float turn, float left) {
        if (x1 - x0 < 0.05f || r < 0.01f) return;
        for (int i = 0; i < 3; i++) for (int k = 0; k <= 6; k++) { float a = turn + (k % 6) * TAU / 6, q = i == 2 ? 0 : r; m.node(i == 0 ? x0 : i == 1 ? x1 - Math.min(1.8f * r, 0.4f * (x1 - x0)) : x1, cos(a) * q, sin(a) * q, 0.5f, 0.5f, alpha(blend(FACE, DEEP, k % 2 * 0.35f), 0.62f * left)); } m.net(SOFT, false, 7);
        for (int k = 0; k < 6; k++) { float a = turn + k * TAU / 6, c = cos(a) * r, d = sin(a) * r, e = x1 - Math.min(1.8f * r, 0.4f * (x1 - x0)); axes(1, 0, 0); m.point(x0, c, d, 0.045f * r + 0.012f, alpha(EDGE, left)); m.point(e, c, d, 0.06f * r + 0.012f, alpha(WHITE, left)); m.point(x1, 0, 0, 0.01f, alpha(WHITE, left)); m.ribbon(MOON, false, 1, 0); }
        m.point(x0, 0, 0, 0.55f * r, alpha(PINK, 0.8f * left)); m.point(x1, 0, 0, 0.55f * r, alpha(WHITE, 0.9f * left)); m.ribbon(SOFT, true, 1, 0); m.halo(x1 - r, 0, 0, 0.4f, 2.4f * r, alpha(PINK, 0.7f * left));
    }

    /** Barrier cannon: the honeycomb stands up before the hand, its middle lights, and it shoots a bar of barrier that rams the target; there it opens into a wall of cells that pushes on, and everything is drawn back. */
    @Override public void cast(MagicMesh m, float t, float dur, float L, float p, int kind) {
        float arrive = 0.42f * dur, go = clamp((t - 0.12f * dur) / (0.30f * dur)), h = clamp((t - arrive) / (dur - arrive)), up = ease(t / (0.11f * dur)), back = 1 - smooth((h - 0.45f) / 0.5f), x0 = Math.min(0.55f * p, 0.2f * L), kick = go > 0 ? clamp(1 - go * 2.5f) : 0;
        comb(m, x0 - 0.12f * p * kick, 0, 0, 0.36f * p, up * back, 0.10f + 0.35f * (1 - up) + 0.12f * kick, 0.10f, t * 0.05f, 0.35f * smooth(t / (0.12f * dur)) + 0.6f * kick, 1, 19); m.light(x0, 0, 0, 0.7f * p, PINK, 0.7f * smooth(t / (0.12f * dur)) * back);
        float x = x0 + (L - 0.35f * p - x0) * go * (0.45f + 0.55f * go), tail = h > 0 ? x0 + (x - x0) * smooth(h * 2.6f) : Math.max(x0, x - 3.4f * p); bar(m, tail, x, 0.21f * p, t * 0.2f, 1);
        for (int i = 0; i < 3; i++) { float at = x0 + (L - x0) * (0.28f + 0.24f * i), e = clamp((x - at) / (1.5f * p) + h * 3); if (x > at && e < 1) { look(1, 0, 0, 0, cos(t * 0.1f + i), sin(t * 0.1f + i)); cell(m, at, 0, 0, p * (0.30f + 0.42f * ease(e)), 6, 1 - e, 1 - smooth((e - 0.6f) / 0.4f)); } }
        if (h > 0) { float g = ease(h * 6); comb(m, L - 0.30f * p + 0.25f * p * g, 0, 0, 0.40f * p, g * back, 0.03f + 0.35f * smooth((h - 0.5f) * 2), -0.13f, 0.3f, clamp(1.1f - h * 4), 1, 19); m.light(L - 0.2f * p, 0, 0, 1.3f * p, WHITE, clamp(1 - h * 5)); if (h < 0.35f) ripple(m, L - 0.2f * p, 0, 0, 1, 0, 0, 2.0f * p, h / 0.35f, PINK); }
    }

    /** Cell after cell flies out of the one in the middle and locks into a dome of honeycomb; light runs over it; at the end it opens from the top and every cell goes back into him. */
    @Override public void zone(MagicMesh m, float t, float dur, float r) {
        float over = clamp((t - dur + 12) / 12), s = 0.42f + 0.15f * r; float[] c = r < 2.2f || m.some(100, 20) < 60 ? WIDE : FINE; int n = c.length / 8;
        for (int i = 0; i < n; i++) {
            float x = c[i * 8], y = c[i * 8 + 1], z = c[i * 8 + 2]; if (y < 0.02f) continue; float away = smooth(clamp(over * 1.7f - 0.7f * (1 - y) * 0.9f)), in = ease((t - 6.5f * y - 1.2f * rnd(i, 1)) / 6) * (1 - away); if (in <= 0.02f) continue;
            float lit = clamp(1 - Math.abs(frac(t * 0.016f) * 3.4f - 1.2f - y + 0.25f * x) * 5) * 0.55f + (in < 1 ? 0.6f * (1 - in) : 0), q = r * (0.12f + 0.88f * in); look(x, y, z, c[i * 8 + 3], c[i * 8 + 4], c[i * 8 + 5]); cell(m, x * q, y * q + (1 - in) * 1.0f, z * q, c[i * 8 + 6] * r * (0.18f + 0.82f * in), (int) c[i * 8 + 7], lit, 1);
        }
        hoop(m, 0, 0.03f * s, 0, 0, 1, 0, r, 0.022f * s, 0.022f * s, 0, 40, FACE, EDGE, smooth(t / 8) * (1 - smooth(over)));
        for (int i = 0, k = m.some(12, 5); i < k; i++) { float f = frac(t * 0.016f + rnd(i, 5)), a = i * 2.4f, q = r * (0.3f + 0.5f * rnd(i, 6)), g = smooth(f * 5) * (1 - f) * (1 - over); if (g < 0.1f) continue; look(cos(a), 0, sin(a), 0, 1, 0); cell(m, cos(a) * q, r * 0.7f * f, sin(a) * q, 0.13f * s * g, 6, 0.6f, 1); }
    }

    /** A shell of cells jumps out of the body, stops what hits it, rings with light, and is drawn back in. */
    @Override public void burst(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), out = ease(e * 6), back = smooth((e - 0.62f) / 0.36f), r = 1.45f * p * out * (1 - 0.94f * back) * (1 + 0.05f * sin(clamp((e - 0.17f) * 5) * PI)); int n = WIDE.length / 8;
        for (int i = 0; i < n; i++) { float x = WIDE[i * 8], y = WIDE[i * 8 + 1], z = WIDE[i * 8 + 2], ring = clamp(1 - Math.abs((e - 0.12f) * 6 - (1 - x * 0.8f - z * 0.5f)) * 1.8f); look(x, y, z, WIDE[i * 8 + 3], WIDE[i * 8 + 4], WIDE[i * 8 + 5]); cell(m, x * r, y * r, z * r, WIDE[i * 8 + 6] * r * (1 - 0.10f * ring), (int) WIDE[i * 8 + 7], clamp(1 - e * 7) + ring, 1); }
        m.light(0, 0, 0, 1.3f * p, PINK, clamp(1 - e * 6) + 0.6f * clamp(1 - Math.abs(e - 0.92f) * 10)); if (e < 0.4f) ripple(m, 0, -0.2f * p, 0, 0, 1, 0, 2.5f * p, e / 0.4f, PINK);
    }
}
