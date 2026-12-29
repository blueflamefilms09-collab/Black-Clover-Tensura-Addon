package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.CurseInk.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** The bandages of Curse Magic: worn linen, laid in short pieces that lie over each other, with dark hems and threads hanging out. The runes run along on it, towards the hand that holds it. */
final class CurseWrap {
    private CurseWrap() {}
    private static final int[] LINEN = {0xFFD9CBA6, 0xFFC7B78F, 0xFFB5A37B, 0xFFE4D9B8, 0xFFA8956E}; private static final int HEM = 0xFF5F4D36, SHADE = 0xFF86734F;
    private static final float[] X = new float[48], Y = new float[48], Z = new float[48], H = new float[48], S = new float[6]; private static int k;
    /** The next point of a strip, and half its width there. */
    static void at(float x, float y, float z, float half) { X[k] = x; Y[k] = Math.max(.04f, y); Z[k] = z; H[k++] = half; }
    private static void side(MagicMesh m, int i, boolean flat, int o) {
        int a = Math.max(0, i - 1), b = Math.min(k - 1, i + 1); float x = X[b] - X[a], y = Y[b] - Y[a], z = Z[b] - Z[a], p = flat ? 0 : ex(m) - X[i], q = flat ? 1 : ey(m) - Y[i], r = flat ? 0 : ez(m) - Z[i], u = y * r - z * q, v = z * p - x * r, w = x * q - y * p, l = Math.max(1e-4f, len(u, v, w)); S[o] = u / l; S[o + 1] = v / l; S[o + 2] = w / l;
    }
    /** Draws the strip through the points: every piece begins wide on top of the one before and ends narrower under the next. gone: how much of it has rotted away; flat: it lies on the ground. */
    static void strip(MagicMesh m, int seed, float gone, boolean flat) {
        for (int i = 0; i + 1 < k; i++) { if (rnd(i, seed + 5) < gone) continue; side(m, i, flat, 0); side(m, i + 1, flat, 3); int c = LINEN[(int) (rnd(i, seed) * 4.99f)]; float over = .22f, up = flat ? .006f * (1 + i % 3) : 0;
            for (int r = 0; r < 2; r++) { int e = i + r; float f = r == 0 ? 0 : 1 + over, h = H[e] * (r == 0 ? 1.06f : .86f) * (.88f + .24f * rnd(i * 2 + r, seed + 1)), x = mix(X[i], X[i + 1], f), y = mix(Y[i], Y[i + 1], f) + up, z = mix(Z[i], Z[i + 1], f), skew = .30f * H[e] * (rnd(i, seed + 2) - .5f);
                for (int j = 0; j < 4; j++) { float q = j == 0 ? -1 : j == 1 ? -.80f : j == 2 ? .80f : 1, t = q * skew / Math.max(.02f, len(X[i + 1] - X[i], Y[i + 1] - Y[i], Z[i + 1] - Z[i])); n(m, x + S[r * 3] * h * q + (X[i + 1] - X[i]) * t, Math.max(.02f, y + S[r * 3 + 1] * h * q + (Y[i + 1] - Y[i]) * t), z + S[r * 3 + 2] * h * q + (Z[i + 1] - Z[i]) * t, j == 0 || j == 3 ? HEM : r == 0 ? c : blend(c, SHADE, .55f)); } }
            m.net(SOFT, false, 4);
            if (rnd(i, seed + 3) < .55f) { float g = rnd(i, seed + 4) < .5f ? -1 : 1, h = H[i], l = h * (.5f + .7f * rnd(i, seed + 6)), x = mix(X[i], X[i + 1], .5f) + S[0] * h * g * .9f, y = mix(Y[i], Y[i + 1], .5f) + S[1] * h * g * .9f + up, z = mix(Z[i], Z[i + 1], .5f) + S[2] * h * g * .9f, dl = Math.max(.02f, len(X[i + 1] - X[i], Y[i + 1] - Y[i], Z[i + 1] - Z[i])), dx = (X[i + 1] - X[i]) / dl, dy = (Y[i + 1] - Y[i]) / dl, dz = (Z[i + 1] - Z[i]) / dl;      // a thread that has come loose
                for (int r = 0; r < 2; r++) for (int j = -1; j <= 1; j += 2) { float w = .10f * h * j, u = r * l; n(m, x + dx * (w + u * .8f) + S[0] * g * u * .7f, Math.max(.02f, y + dy * (w + u * .8f) + S[1] * g * u * .7f - (flat ? 0 : .3f * u)), z + dz * (w + u * .8f) + S[2] * g * u * .7f, r == 0 ? c : SHADE); } m.net(SOFT, false, 2); } }
        k = 0;
    }
    /** The page for a rune that lies on a strip: its middle, the way it runs, its height. */
    static void line(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float h, float lift) {
        float l = Math.max(1e-4f, len(dx, dy, dz)), a = ex(m) - x, b = ey(m) - y, c = ez(m) - z, e = Math.max(.01f, len(a, b, c)); dx /= l; dy /= l; dz /= l; float p = b * dz - c * dy, q = c * dx - a * dz, r = a * dy - b * dx, n = Math.max(1e-3f, len(p, q, r)), g = q < 0 ? -1 : 1; p *= g / n; q *= g / n; r *= g / n;
        page(x + a / e * lift - p * h * .45f, y + b / e * lift - q * h * .45f, z + c / e * lift - r * h * .45f, dx * g, dy * g, dz * g, p, q, r); if (nx * a + ny * b + nz * c < 0) { nx = -nx; ny = -ny; nz = -nz; }
    }
    /** Black in the middle, red round it, a gold lip: a rune on linen. */
    static void rune(MagicMesh m, int which, float s, float grow, float heat) { float[][] L = ABC[Math.floorMod(which, 9)]; for (int i = 0; i < L.length; i++) { float g = clamp(grow * L.length - i); if (g <= 0) continue; stroke(m, L[i], s, .155f, g, .004f, blend(OCHRE, YELLOW, heat), which * 5 + i, .02f); stroke(m, L[i], s, .115f, g, .010f, blend(WINE, 0xFFA01A2A, heat), which * 5 + i, 0); stroke(m, L[i], s, .05f, g, .016f, CHAR, which * 5 + i, 0); } }
    /** A bandage wound round one part of a body, edge by edge round the box. d0 where it begins (0 top, 1 bottom), step how far it climbs in one turn, high its width in blocks; grow 0..1. Only the sides that can be seen. */
    static void coil(MagicMesh m, CurseBody.Man b, int part, float d0, float step, float turns, float high, float grow, float lift, int seed, float gone) {
        float[] P = b.at[part], D = b.down[part], A = b.side[part], B = b.size[part]; float fx = A[1] * D[2] - A[2] * D[1], fy = A[2] * D[0] - A[0] * D[2], fz = A[0] * D[1] - A[1] * D[0]; int all = Math.round(turns * 4); float till = grow * all;
        for (int i = 0; i < all && i < till; i++) { if (rnd(i, seed + 5) < gone) continue; float end = Math.min(1, till - i); int a = Math.floorMod(i + seed, 4), c = (a + 1) % 4; float L = lift + .012f * (i % 3), U = B[0] * .5f + L, V = B[2] * .5f + L, mx = (sx(a) + sx(c)) * .5f * U, mz = (sz(a) + sz(c)) * .5f * V, d = d0 + step * (i + .5f) / 4;
            float nX = A[0] * mx + fx * mz, nY = A[1] * mx + fy * mz, nZ = A[2] * mx + fz * mz; if ((ex(m) - P[0] - D[0] * d * B[1] - nX) * nX + (ey(m) - P[1] - D[1] * d * B[1] - nY) * nY + (ez(m) - P[2] - D[2] * d * B[1] - nZ) * nZ < 0) continue;
            int col = LINEN[(int) (rnd(i, seed) * 4.99f)]; for (int r = 0; r < 2; r++) { float f = r * end, u = mix(sx(a), sx(c), f) * U, v = mix(sz(a), sz(c), f) * V, w = high * (.85f + .3f * rnd(i + r, seed + 1)) * .5f, e = (d0 + step * (i + f) / 4) * B[1];
                for (int j = 0; j < 4; j++) { float q = e + (j == 0 ? -1 : j == 1 ? -.78f : j == 2 ? .78f : 1) * w; n(m, P[0] + D[0] * q + A[0] * u + fx * v, P[1] + D[1] * q + A[1] * u + fy * v, P[2] + D[2] * q + A[2] * u + fz * v, j == 0 || j == 3 ? HEM : r == 0 ? col : blend(col, SHADE, .35f)); } }
            m.net(SOFT, false, 4); }
    }
    private static float sx(int c) { return c == 0 || c == 3 ? -1 : 1; } private static float sz(int c) { return c < 2 ? 1 : -1; }
    /** A foe wound in from the breast outwards, gaps left for the skin. in: ticks since the cloth took hold. */
    static void bind(MagicMesh m, CurseBody.Man f, float in, float gone, int seed) {
        if (in <= 0 || gone >= 1) return; coil(m, f, 1, .10f, .27f, 3, .17f, clamp(in / 9), .020f, seed, gone); coil(m, f, 1, .84f, -.42f, 1, .15f, clamp((in - 5) / 5), .055f, seed + 2, gone);
        for (int s = 0; s < 2; s++) { coil(m, f, 2 + s, .22f, .30f, 2.25f, .14f, clamp((in - 5 - 2 * s) / 9), .020f, seed + 11 + s * 5, gone); coil(m, f, 4 + s, .14f, .32f, 1.75f, .15f, clamp((in - 9 - 2 * s) / 9), .020f, seed + 31 + s * 5, gone); }
        coil(m, f, 0, .84f, -.10f, 1.25f, .13f, clamp((in - 10) / 6), .020f, seed + 51, gone); coil(m, f, 0, .16f, .10f, 1, .13f, clamp((in - 15) / 5), .020f, seed + 53, gone);
        for (int i = 0; i < 5; i++) { float g = clamp((in - 6 - 2 * i) / 4) * (rnd(i, seed + 60) < gone ? 0 : 1); if (g <= 0) continue; skin(f, 1, i % 3 == 0 ? 0 : i % 3 == 1 ? 3 : 2, .5f * (rnd(i, seed + 61) - .5f), .22f + .16f * i, .075f); rune(m, i * 4 + seed, .15f, g, .4f); }
        for (int e = 0; e < 2 && gone < .5f; e++) { int p = 2 + e; float g = clamp((in - 12) / 6), hx = f.at[p][0] + f.down[p][0] * f.size[p][1] * .85f, hy = f.at[p][1] + f.down[p][1] * f.size[p][1] * .85f, hz = f.at[p][2] + f.down[p][2] * f.size[p][1] * .85f; if (g <= 0) continue; for (int i = 0; i < 5; i++) { float q = i / 4f * g; at(hx + .12f * sin(in * .2f + i + e), hy - .75f * q, hz + (e == 0 ? 1 : -1) * .16f * q + .07f * sin(in * .27f + i * 1.3f), .055f); } strip(m, seed + 70 + e, 0, false); }      // loose ends hang down
    }
}
