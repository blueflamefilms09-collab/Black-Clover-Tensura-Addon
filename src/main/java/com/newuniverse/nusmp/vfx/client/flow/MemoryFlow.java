package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Memory Magic: a moment kept on film. Strips of film that unroll, photographs that fly up and fade, and everything happens a second time, paler: the echo. */
final class MemoryFlow implements FlowTrio {
    private static final int INK = 0xFF2A2148, FILM = 0xFF463A78, LAV = 0xFFBCA8FF, PALE = 0xFFF1EBFF, WHITE = 0xFFFFFFFF, WARM = 0xFFFFD9A8;
    private static final int[] SKY = {0xFF6C5BC8, 0xFF2C2A66, 0xFF7C9BE0, 0xFFB06AB8}, DAWN = {0xFFFFC890, 0xFF8E7AE0, 0xFFF6F0D8, 0xFFFFE0B0};
    private static final float[] SX = new float[40], SY = new float[40], SZ = new float[40];

    private static void at(MagicMesh m, float x, float y, float z, float u, float v, float n, int c) { m.node(x + F[3] * u + F[6] * v + F[0] * n, y + F[4] * u + F[7] * v + F[1] * n, z + F[5] * u + F[8] * v + F[2] * n, 0.4f, 0.4f, c); }
    private static void tile(MagicMesh m, float x, float y, float z, float u0, float v0, float u1, float v1, float n, int low, int top) { at(m, x, y, z, u0, v0, n, low); at(m, x, y, z, u1, v0, n, low); at(m, x, y, z, u0, v1, n, top); at(m, x, y, z, u1, v1, n, top); m.net(MOON, false, 2); }

    /** A photograph with a thick white frame: a sky, a hill and somebody standing on it. {@code fade} 0..1 bleaches the picture: it is being forgotten. About 9 faces. */
    private static void photo(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float h, int id, float fade, float left) {
        if (h < 0.02f || left < 0.04f) return;
        axes(nx, ny, nz); float to = F[0] * (m.eye(0) - x) + F[1] * (m.eye(1) - y) + F[2] * (m.eye(2) - z) > 0 ? 1 : -1, w = h * 0.86f, d = h * 0.05f, e = to * (d + 0.006f); int k = id & 3;
        int side = alpha(blend(LAV, INK, 0.35f), left), page = alpha(shade(blend(PALE, LAV, 0.45f), WHITE, F[0] * to, F[1] * to, F[2] * to), left);
        for (int s = 0; s < 4; s++) { float a = s == 0 || s == 3 ? -1 : 1, b = s < 2 ? -1 : 1, c = s < 2 ? 1 : -1, g = s == 1 || s == 0 ? -1 : 1; if (s % 2 == 0) { at(m, x, y, z, -w, g * h, -d, side); at(m, x, y, z, w, g * h, -d, side); at(m, x, y, z, -w, g * h, d, side); at(m, x, y, z, w, g * h, d, side); } else { float q = s == 1 ? w : -w; at(m, x, y, z, q, -h, -d, side); at(m, x, y, z, q, h, -d, side); at(m, x, y, z, q, -h, d, side); at(m, x, y, z, q, h, d, side); } m.net(MOON, false, 2); }
        tile(m, x, y, z, -w, -h, w, h, to * d, page, page);
        float l = -0.76f * w, r = 0.76f * w, lo = -0.62f * h, hi = 0.84f * h, mid = lo + (hi - lo) * 0.36f; int white = alpha(WHITE, left), dark = alpha(blend(INK, WHITE, fade), left);
        tile(m, x, y, z, l, lo, r, hi, e, alpha(blend(DAWN[k], WHITE, fade), left), alpha(blend(SKY[k], WHITE, fade), left));
        at(m, x, y, z, l, lo, e * 1.5f, dark); at(m, x, y, z, r, lo, e * 1.5f, dark); at(m, x, y, z, l, mid, e * 1.5f, dark); at(m, x, y, z, r, lo + 0.2f * h, e * 1.5f, dark); m.net(MOON, false, 2);
        float mx = -0.18f * w; tile(m, x, y, z, mx - 0.09f * w, mid - 0.12f * h, mx + 0.09f * w, mid + 0.3f * h, e * 2, dark, dark);
        if (k != 0) tile(m, x, y, z, 0.28f * w, hi - 0.5f * h, 0.5f * w, hi - 0.3f * h, e * 1.6f, white, white);
    }

    /** A strip of film through the first {@code n} points of X, Y, Z, its width along SX, SY, SZ: dark film, lit pictures, two rows of holes. 4 faces a picture. */
    private static void film(MagicMesh m, int n, float half, float run, float left) {
        for (int i = 0; i + 1 < n; i++) {
            float k = left * W[i]; if (k < 0.04f) continue;
            float dx = X[i + 1] - X[i], dy = Y[i + 1] - Y[i], dz = Z[i + 1] - Z[i], nx = dy * SZ[i] - dz * SY[i], ny = dz * SX[i] - dx * SZ[i], nz = dx * SY[i] - dy * SX[i], l = Math.max(1e-4f, len(nx, ny, nz)), s = (nx * (m.eye(0) - X[i]) + ny * (m.eye(1) - Y[i]) + nz * (m.eye(2) - Z[i]) > 0 ? 0.016f : -0.016f) / l;
            nx *= s; ny *= s; nz *= s; int c = Math.floorMod(Math.round(i + run), 4);
            for (int o = 0; o < 4; o++) {
                float a = o == 0 ? 0 : o == 1 ? 0.1f : 0.3f, b = o == 0 ? 1 : o == 1 ? 0.9f : 0.7f, v0 = o == 0 ? -1 : o == 1 ? -0.66f : o == 2 ? -0.92f : 0.78f, v1 = o == 0 ? 1 : o == 1 ? 0.66f : o == 2 ? -0.78f : 0.92f, up = o == 0 ? 0 : 1;
                for (int e = 0; e < 2; e++) for (int j = 0; j < 2; j++) {
                    float f = e == 0 ? a : b, v = (j == 0 ? v0 : v1) * half, x = SX[i] + (SX[i + 1] - SX[i]) * f, y = SY[i] + (SY[i + 1] - SY[i]) * f, z = SZ[i] + (SZ[i + 1] - SZ[i]) * f;
                    m.node(X[i] + dx * f + x * v + nx * up, Y[i] + dy * f + y * v + ny * up, Z[i] + dz * f + z * v + nz * up, 0.4f, 0.4f, alpha(o == 0 ? (j == 0 ? INK : FILM) : o == 1 ? (j == 0 ? DAWN[c] : SKY[c]) : PALE, k));
                }
                m.net(MOON, false, 2);
            }
        }
    }

    /** The bolt itself: a glass ball with a moment in it. */
    private static void bead(MagicMesh m, float x, float r, float t, float left) {
        m.halo(x, 0, 0, 0.5f, 3.2f * r, alpha(LAV, 0.8f * left)); m.orb(MOON, false, x, 0, 0, r * 0.6f, 0, alpha(PALE, left), EVEN, 10);
        m.orb(SOFT, false, x, 0, 0, r, 0, alpha(LAV, 0.75f * left), RIM, 16); m.sprite(SPARK, true, x + 0.3f * r, 0.4f * r, 0, r * 0.9f, t * 0.1f, alpha(WHITE, left));
    }

    /** A glass bead with a moment in it pulls a strip of film out of the hand; a pale second one follows it: the echo. */
    @Override public void cast(MagicMesh m, float t, float dur, float L, float p, int kind) {
        float arrive = 0.6f * dur, left = 1 - smooth((t - 0.8f * dur) / (0.2f * dur));
        for (int echo = 1; echo >= 0; echo--) {
            float q = t - echo * 0.16f * dur, go = clamp(q / arrive), head = L * go * (1.4f - 0.4f * go), tail = L * smooth((q - 0.38f * dur) / (0.5f * dur)), on = echo == 0 ? 1 : 0.38f; if (q <= 0 || left <= 0) continue;
            int n = Math.min(39, m.some(26, 10));
            for (int i = 0; i <= n; i++) {
                float f = i / (float) n, x = tail + (head - tail) * f, a = x * 1.05f / p - q * 0.32f + echo * 2.1f, o = p * 0.36f * sin(PI * Math.min(1, f * 1.12f)) * (1 - 0.35f * f), w = a * 0.55f;
                X[i] = x; Y[i] = cos(a) * o; Z[i] = sin(a) * o; SX[i] = 0; SY[i] = cos(w); SZ[i] = sin(w); W[i] = clamp(f * 5) * clamp((1 - f) * 9);
            }
            film(m, n + 1, 0.21f * p, q * 0.35f, left * on);
            if (go < 1) bead(m, head, 0.26f * p, q, on);
            for (int i = 0, k = m.some(7, 3); i < k && echo == 0; i++) { float f = (i + 0.7f) / k, b = (t - arrive * f) / (0.55f * dur); if (b <= 0 || b >= 1) continue; float a = i * 2.4f; photo(m, L * f, 0.45f * p * cos(a) + 0.7f * p * b, 0.6f * p * sin(a), sin(a + b * 2), 0.25f, cos(a + b * 2), 0.17f * p, i, b, sin(PI * Math.min(1, b * 1.6f + 0.1f)) * (1 - b * b)); }
            float h = clamp((q - arrive) / (0.34f * dur));
            if (h > 0 && h < 1) {
                m.light(L, 0, 0, 1.3f * p * (1 - h), LAV, on * (1 - h)); ripple(m, L, 0, 0, 1, 0, 0, 1.7f * p, h, alpha(LAV, on));
                for (int i = 0; i < 7; i++) { float a = i * TAU / 7 + echo * 0.4f, d = p * (0.35f + 1.0f * ease(h)); photo(m, L - 0.35f * p * h, cos(a) * d, sin(a) * d, -1, cos(a + h * 4) * 0.8f, sin(a + h * 4) * 0.8f, 0.22f * p, i, 0.7f * h, on * (1 - h * h)); }
            }
        }
    }

    /** Film runs round the edge and a second loop turns above it; photographs come loose, rise, bleach white and are gone. */
    @Override public void zone(MagicMesh m, float t, float dur, float r) {
        float in = smooth(t / 9), left = 1 - smooth((t - dur + 11) / 10), s = 0.55f + 0.13f * r; if (left <= 0) return;
        m.sign(SOFT, false, 0, 0.03f, 0, 0, 1, 0, r * 1.35f, 0, alpha(INK, 0.5f * in * left));
        for (int i = 0, n = m.some(16, 7); i < n; i++) { float a = i * 2.4f + t * 0.012f, q = r * (0.25f + 0.75f * rnd(i, 1)); m.sprite(CLOUD, false, cos(a) * q, 0.28f * s, sin(a) * q, s * (0.75f + 0.4f * rnd(i, 2)), a, alpha(LAV, 0.20f * in * left)); }
        for (int loop = 0; loop < 2; loop++) {
            int n = 39; float turn = t * (loop == 0 ? 0.022f : -0.035f), R = loop == 0 ? r : 0.62f * r, drawn = in * 1.15f;
            for (int i = 0; i <= n; i++) {
                float f = i / (float) n, a = TAU * f + turn, c = cos(a), z = sin(a), tip = loop == 0 ? 0.12f : 0.5f;
                X[i] = c * R; Z[i] = z * R; Y[i] = loop == 0 ? 0.62f * s + 0.16f * s * sin(a * 3 + t * 0.08f) : 2.55f * s + 0.38f * r * 0.62f * cos(a - turn * 2 + 1);
                SX[i] = c * tip; SY[i] = 1 - 0.3f * tip * tip; SZ[i] = z * tip; W[i] = clamp((drawn - f) * 8);
            }
            film(m, n + 1, (loop == 0 ? 0.36f : 0.22f) * s, 0, left);
        }
        for (int i = 0, n = m.some(13, 5); i < n; i++) { float b = frac(t * 0.014f + rnd(i, 7)), a = i * 2.4f + 0.5f * b, q = r * (0.2f + 0.65f * rnd(i, 5)), up = 0.3f + 2.7f * s * b, w = a + t * 0.03f; photo(m, cos(a) * q, up, sin(a) * q, sin(w), 0.3f * sin(t * 0.05f + i), cos(w), s * (0.17f + 0.13f * rnd(i, 6)), i, smooth(b * 1.7f - 0.4f), in * left * smooth(b * 7) * (1 - smooth((b - 0.7f) / 0.3f)));
            if (b > 0.6f) for (int k = 0; k < 3; k++) { float e = (b - 0.6f) / 0.4f; m.sprite(SPARK, true, cos(a) * q + (rnd(k, i) - 0.5f) * 1.2f * e, up + 0.6f * e * rnd(k, i + 3), sin(a) * q + (rnd(k, i + 5) - 0.5f) * 1.2f * e, 0.11f * s * sin(PI * e), k + e, alpha(PALE, left)); } }
    }

    /** Flashback: the photographs fly out, are wound back to the middle, and it all goes off a second time. */
    @Override public void burst(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), one = ease(e / 0.38f), back = smooth((e - 0.38f) / 0.2f), two = ease((e - 0.58f) / 0.42f), d = e < 0.38f ? one : e < 0.58f ? 1 - 0.72f * back : 0.28f + 1.05f * two, left = 1 - smooth((e - 0.76f) / 0.24f), spin = e < 0.38f ? one : e < 0.58f ? 1 - back : 1.6f * two; int n = m.some(20, 9);
        float flash = Math.max(1 - clamp(e * 6), e > 0.56f ? 1 - clamp((e - 0.58f) * 5) : 0);
        m.light(0, 0, 0, 1.9f * p, LAV, flash);
        if (left > 0) for (int i = 0; i < n; i++) { float x = way(i, n, 0), y = way(i, n, 1), z = way(i, n, 2), q = 2.0f * p * d * (0.7f + 0.45f * rnd(i, 1)), a = i + spin * 3; photo(m, x * q, y * q * 0.85f + 0.15f * p, z * q, x + 0.7f * sin(a), y, z + 0.7f * cos(a), p * (0.20f + 0.12f * rnd(i, 2)) * clamp(e * 9), i, 0.8f * two, left); }
        int k = 39; float turns = 1.5f, R = p * (0.4f + 1.35f * d);
        for (int i = 0; i <= k; i++) { float f = i / (float) k, a = TAU * turns * f + spin * 2.4f, c = cos(a), z = sin(a); X[i] = c * R * (0.75f + 0.35f * f); Z[i] = z * R * (0.75f + 0.35f * f); Y[i] = p * (-0.75f + 1.5f * f) * (0.4f + 0.6f * d); SX[i] = 0.25f * c; SY[i] = 0.97f; SZ[i] = 0.25f * z; W[i] = clamp(f * 6) * clamp((1 - f) * 6); }
        film(m, k + 1, 0.19f * p, 0, left * clamp(e * 9));
        ripple(m, 0, 0, 0, 0, 1, 0, 2.6f * p, e / 0.4f, LAV); ripple(m, 0, 0, 0, 0, 1, 0, 2.9f * p, (e - 0.58f) / 0.4f, PALE);
        sparks(m, 0, 0, 0, 2.3f * p, (e - 0.57f) / 0.43f, 22, 4, WHITE, LAV);
    }
}
