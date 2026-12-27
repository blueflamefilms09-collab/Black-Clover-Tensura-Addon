package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Spatial Magic: gates with another sky behind them, a tear that runs through the air, blocks of space that slide out of their place. */
final class SpatialFlow implements FlowTrio {
    private static final int VOID = 0xFF120A2E, DEEP = 0xFF3B2A86, LAV = 0xFFB088FF, PALE = 0xFFE9DDFF, WHITE = 0xFFFFFFFF, ROSE = 0xFFFF9EE0;

    /** A gate that stands across n: a deep bowl of night with stars in it behind a bright ring that is never quite still. {@code w}, {@code h} its half width and height. */
    private static void gate(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float w, float h, float t, float left) {
        if (left < 0.03f || w < 0.02f) return;
        axes(nx, ny, nz); float sx = nz, sy = 0, sz = -nx, l = len(sx, sy, sz); if (l < 0.05f) { sx = 1; sz = 0; l = 1; } sx /= l; sz /= l; float ax = F[0], ay = F[1], az = F[2], bx = sy * az - sz * ay, by = sz * ax - sx * az, bz = sx * ay - sy * ax; if (by < 0) { bx = -bx; by = -by; bz = -bz; }
        int n = Math.max(12, m.some(22, 12)); float deep = 0.45f * w;
        for (int pass = 0; pass < 2; pass++) {                                                  // the night, then the stars in it: a bowl that goes back
            for (int k = 0; k < 4; k++) for (int i = 0; i <= n; i++) { float a = TAU * i / n, q = k == 0 ? 0.001f : k / 3f, in = -deep * (1 - q * q), c = cos(a) * q * w, d = sin(a) * q * h, g = a + t * 0.02f + (1 - q) * 1.4f; m.node(x + sx * c + bx * d + ax * in, y + sy * c + by * d + ay * in, z + sz * c + bz * d + az * in, pass == 0 ? 0.5f : 0.5f + 0.48f * q * cos(g), pass == 0 ? 0.5f : 0.5f + 0.48f * q * sin(g), alpha(pass == 0 ? blend(VOID, DEEP, q * q * 0.8f) : blend(WHITE, LAV, q * 0.6f), left * (pass == 0 ? 0.96f : 0.62f))); }
            m.net(pass == 0 ? SOFT : GALAXY, pass == 1, n + 1);
        }
        for (int o = 0; o < 3; o++) { for (int i = 0; i <= n; i++) { float a = TAU * i / n, q = 1 + 0.035f * sin(a * 5 + t * 0.5f) + (o == 2 ? 0.10f + 0.05f * sin(a * 3 - t * 0.4f) : 0), c = cos(a) * q * w, d = sin(a) * q * h; m.point(x + sx * c + bx * d, y + sy * c + by * d, z + sz * c + bz * d, w * (o == 0 ? 0.26f : o == 1 ? 0.055f : 0.022f), alpha(o == 0 ? LAV : o == 1 ? WHITE : ROSE, left * (o == 0 ? 0.5f : 0.95f))); } m.ribbon(o == 0 ? SOFT : RIBBON, true, 0, 0.5f); }
    }

    /** A tear: a spindle of night with bright lips through the first {@code n} points of X, Y, Z with the half widths W. */
    private static void tear(MagicMesh m, int n, float left) {
        for (int o = 0; o < 4; o++) { for (int i = 0; i < n; i++) m.point(X[i], Y[i], Z[i], W[i] * (o == 0 ? 2.1f : o == 1 ? 1.35f : 1), alpha(o == 0 ? LAV : o == 1 ? WHITE : o == 2 ? VOID : PALE, left * (o == 0 ? 0.4f : o == 3 ? 0.5f : 1))); m.ribbon(o == 3 ? GALAXY : SOFT, o == 0 || o == 3, o == 3 ? 1.5f : 0, o == 3 ? 0 : 0.5f); }
    }

    /** A broken-off piece of space: a pane with the night in it and lit edges. */
    private static void block(MagicMesh m, float x, float y, float z, float s, float turn, float tip, float left) {
        if (left < 0.04f || s < 0.01f) return;
        s *= 1.9f; float c = cos(turn), d = sin(turn), e = cos(tip + turn * 0.6f), f = sin(tip + turn * 0.6f);
        for (int pass = 0; pass < 2; pass++) { for (int k = 0; k < 4; k++) { int o = k == 2 ? 3 : k == 3 ? 2 : k; float u = PX[o] * s, v = PY[o] * s; m.node(x + c * u - d * f * v, y + e * v, z + d * u + c * f * v, pass == 0 ? 0.5f : 0.22f + 0.10f * PX[o] + 0.05f * c, pass == 0 ? 0.5f : 0.24f + 0.10f * PY[o] + 0.05f * d, alpha(pass == 0 ? k == 0 ? 0xFF8F74E8 : k == 3 ? VOID : DEEP : WHITE, left * (pass == 0 ? 0.90f : 0.8f))); } m.net(pass == 0 ? SOFT : GALAXY, pass == 1, 2); }
        for (int k = 0; k <= 4; k++) { float u = PX[k % 4] * s, v = PY[k % 4] * s; m.point(x + c * u - d * f * v, y + e * v, z + d * u + c * f * v, 0.035f * s, alpha(k % 2 == 0 ? WHITE : LAV, left)); } m.ribbon(RIBBON, true, 0, 0.5f);
    }
    private static final float[] PX = {-1.15f, 0.10f, 1.25f, -0.15f}, PY = {-0.20f, -0.42f, 0.16f, 0.36f};

    /** Spatial Cut: a small gate opens at the hand, a tear runs out of it to the target and closes again behind itself; blocks of space along it slip aside, and a gate opens where it ends. */
    @Override public void cast(MagicMesh m, float t, float dur, float L, float p, int kind) {
        float arrive = 0.42f * dur, go = ease(t / arrive), shut = clamp((t - 0.40f * dur) / (0.45f * dur)), h = t - arrive, a = L * smooth(shut), b = L * go; int n = 22;
        gate(m, 0.12f * p, 0, 0, -1, 0, 0, 0.52f * p * smooth(t / 2.5f), 0.52f * p * smooth(t / 2.5f), t, 1 - smooth((t - 0.45f * dur) / (0.2f * dur)));
        if (shut < 1) { for (int i = 0; i < n; i++) { float f = i / (n - 1f), x = mix(a, b, f), jag = (0.6f * sin(x * 2.3f / p) + 0.4f * sin(x * 5.1f / p + 1)) * 0.10f * p * sin(PI * f); X[i] = x; Y[i] = jag; Z[i] = 0.4f * jag; W[i] = 0.32f * p * (float) Math.pow(sin(PI * Math.min(0.999f, f)), 0.6f) + 0.002f; } tear(m, n, 1); m.sprite(SPARK, true, b, 0, 0, 0.8f * p, t, alpha(WHITE, 1 - shut)); }
        for (int i = 0, c = m.some(Math.min(16, Math.max(5, Math.round(L * 1.5f))), 5); i < c; i++) { float f = (i + 0.5f) / c, x = L * f, t0 = t - arrive * f, e = clamp(t0 / (0.55f * dur)); if (t0 <= 0 || e >= 1) continue; float g = i * 2.39996f, q = p * (0.16f + 0.62f * smooth(e * 1.6f)); block(m, x + 0.12f * p * sin(g * 3), cos(g) * q, sin(g) * q, p * (0.09f + 0.10f * rnd(i, 2)) * (1 - e * e), 0.5f * (rnd(i, 4) - 0.5f) * e * 4, 0.6f * e * (rnd(i, 6) - 0.5f) * 3, 1 - e * e * e); }
        if (h > 0) { float e = clamp(h / (0.55f * dur)), o = sin(PI * Math.min(1, 0.15f + 0.85f * e)); gate(m, L, 0, 0, -1, 0, 0, 0.95f * p * o, 0.95f * p * o, t, clamp((1 - e) * 4)); ripple(m, L - 0.05f * p, 0, 0, 1, 0, 0, 1.7f * p, e, PALE); sparks(m, L, 0, 0, 1.4f * p, e, 14, 6, WHITE, LAV); }
    }

    /** Crossing gates: gates open round the rim, face to face, and tears of light shoot from one to the other through everything between them. */
    @Override public void zone(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 8) / 8), s = 0.42f + 0.15f * r; if (left <= 0) return; int n = m.some(100, 20) < 45 ? 4 : 6;
        m.sign(SOFT, false, 0, 0.03f, 0, 0, 1, 0, r * 1.3f, 0, alpha(VOID, 0.65f * left * smooth(t / 9)));
        for (int i = 0; i < n; i++) { float a = i * TAU / n + 0.3f, o = ease((t - 1.5f * i) / 6) * left; gate(m, cos(a) * r, 1.10f * s, sin(a) * r, -cos(a), 0, -sin(a), 0.62f * s * o, 1.02f * s * (0.3f + 0.7f * o), t + i * 9, smooth(o * 2)); }
        for (int i = 0, c = m.some(5, 2); i < c; i++) {
            float beat = 15, at = t - 10 - i * beat / c * 1.0f; if (at < 0) continue; int turn = (int) (at / beat) * 7 + i; float f = at % beat / 9; if (f >= 1) continue;
            int from = (int) (rnd(turn, 1) * n) % n, to = (from + n / 2 + (rnd(turn, 2) < 0.4f ? 1 : 0)) % n; float a = from * TAU / n + 0.3f, b = to * TAU / n + 0.3f, y0 = s * (0.7f + 0.8f * rnd(turn, 3)), y1 = s * (0.7f + 0.8f * rnd(turn, 4)), x0 = cos(a) * r, z0 = sin(a) * r, x1 = cos(b) * r, z1 = sin(b) * r, h0 = smooth(f * 2 - 1), h1 = ease(f * 2.2f); int k = 12;
            for (int j = 0; j < k; j++) { float g = j / (k - 1f), e = mix(h0, h1, g), jag = sin(g * 11 + turn) * 0.06f * s * sin(PI * g); X[j] = mix(x0, x1, e); Y[j] = mix(y0, y1, e) + jag; Z[j] = mix(z0, z1, e); W[j] = 0.20f * s * sin(PI * Math.min(0.999f, g)) + 0.002f; }
            tear(m, k, left);
            if (f > 0.45f) { m.light(x1, y1, z1, 0.8f * s, LAV, (1 - f) * 1.6f * left); ripple(m, x1, y1, z1, cos(b), 0, sin(b), 0.9f * s, (f - 0.45f) / 0.55f, PALE); }
        }
        for (int i = 0, c = m.some(18, 7); i < c; i++) { float a = i * 2.39996f, q = r * (0.15f + 0.7f * (float) Math.sqrt(rnd(i, 2))), step = (float) Math.floor(t / 11 + rnd(i, 3)), f = smooth(frac(t / 11 + rnd(i, 3)) * 4), y = s * (0.25f + 2.1f * rnd(i, 4)), dx = 0.35f * s * mix(rnd((int) step + i, 5), rnd((int) step + 1 + i, 5), f), dz = 0.35f * s * mix(rnd((int) step + i, 6), rnd((int) step + 1 + i, 6), f); block(m, cos(a) * q + dx, y, sin(a) * q + dz, s * (0.07f + 0.09f * rnd(i, 7)), a, 0.3f, left * smooth((t - i * 0.4f) / 6)); }      // they do not drift, they jump from place to place
    }

    /** Dimension fold: three rings of space close round the middle, everything folds into a gate no larger than a hand, it shuts, and blocks of space spring back out. */
    @Override public void burst(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), in = smooth(e / 0.44f), out = clamp((e - 0.46f) / 0.54f); int n = m.some(26, 11);
        for (int i = 0; i < n; i++) {
            float x = way(i, n, 0), y = way(i, n, 1), z = way(i, n, 2), v = 0.7f + 0.5f * rnd(i, 1), a = 2.6f * in * in, c = cos(a), d = sin(a), q = out > 0 ? p * (0.15f + 2.4f * v * ease(out)) : p * mix(2.1f * v, 0.18f, in * in), s = p * (0.09f + 0.09f * rnd(i, 2)) * (out > 0 ? 1 - out * out : (0.4f + 0.6f * (1 - in)) * smooth(e * 14));
            block(m, (x * c - z * d) * q, y * q - (out > 0 ? 0.9f * p * out * out : 0), (x * d + z * c) * q, s, i + (out > 0 ? out * 3 : 0), 0.4f * i, out > 0 ? 1 - out * out : 1);
        }
        float o = out > 0 ? 1 - smooth(out * 5) : smooth(e * 5); m.halo(0, 0, 0, 0.5f * p, 1.9f * p, alpha(LAV, 0.5f * o));
        if (o > 0.02f) { float r = p * mix(0.35f, 0.62f, in) * (out > 0 ? 1 - smooth(out * 5) : 1); axes(m.eye(0), m.eye(1), m.eye(2)); gate(m, 0, 0, 0, F[0], F[1], F[2], r, r, t, o); }
        for (int k = 0; k < 3; k++) { float r = p * mix(2.1f - 0.25f * k, 0.55f, in), a = t * (0.16f + 0.05f * k) + k * 2.1f, show = o * smooth(e * 8); hoop(m, 0, 0, 0, sin(a) * 0.9f, cos(a * 0.7f + k), cos(a) * 0.9f, r, 0.028f * p, 0.055f * p, a, 28, DEEP, PALE, show); }
        if (out > 0) { m.light(0, 0, 0, 1.6f * p, PALE, clamp(1 - out * 3.5f)); ripple(m, 0, 0, 0, 0, 1, 0, 2.8f * p, out * 1.2f, WHITE); ripple(m, 0, 0, 0, 0.5f, 0.6f, 0.6f, 2.2f * p, out * 1.4f, LAV); sparks(m, 0, 0, 0, 2.2f * p, out, 18, 5, WHITE, LAV); }
    }
}
