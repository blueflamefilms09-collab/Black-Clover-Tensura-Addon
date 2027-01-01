package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSoft.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Mist Magic, after Nebra Silva: soft white mist that rolls and hides, hands of it that reach out and hold, copies of a body that stand in it, and bullets of water pressed out of it. */
final class MistFlow implements FlowTrio {
    private static final int LOW = 0xFF8E9DB8, WHITE = 0xFFF8FBFF, GREY = 0xFFB9C6DA, DEEP = 0xFF4F7FB4, WATER = 0xFFCBE8FF;

    /** A hand of mist at the end of an arm, reaching along f with its palm to n (both of length 1); {@code curl} 0 open .. 1 shut. */
    private static void hand(MagicMesh m, float x, float y, float z, float fx, float fy, float fz, float nx, float ny, float nz, float s, float curl, float thick) {
        float sx = ny * fz - nz * fy, sy = nz * fx - nx * fz, sz = nx * fy - ny * fx; if (thick < 0.03f) return;
        for (int j = 0; j < 4; j++) { float f = j / 3f; X[j] = x + fx * s * (f * 1.25f - 0.35f); Y[j] = y + fy * s * (f * 1.25f - 0.35f); Z[j] = z + fz * s * (f * 1.25f - 0.35f); W[j] = s * (0.34f + 0.30f * sin(PI * 0.75f * f)); A[j] = j == 0 ? 0 : 1; } tube(m, 4, LOW, WHITE, thick);
        for (int i = 0; i < 5; i++) {
            float o = i < 4 ? (-0.42f + 0.28f * i) * s : 0.30f * s, lon = s * (i == 4 ? 0.95f : i == 0 || i == 3 ? 1.02f : 1.20f), in = i < 4 ? 0.52f * s : -0.02f * s, out = i < 4 ? (i - 1.5f) * 0.16f * (1 - curl) : 0.9f - 0.8f * curl;
            float bx = x + fx * in + sx * o, by = y + fy * in + sy * o, bz = z + fz * in + sz * o;
            for (int j = 0; j < 6; j++) { float a = curl * 0.55f * j + 0.07f * j, c = cos(a), d = sin(a), q = j == 4 ? 0.10f * s : lon / 4; X[j] = bx; Y[j] = by; Z[j] = bz; W[j] = s * (j == 5 ? 0.05f : 0.205f - 0.014f * j); A[j] = j == 0 ? 0 : 1; bx += (fx * c + nx * d + sx * out) * q; by += (fy * c + ny * d + sy * out) * q; bz += (fz * c + nz * d + sz * out) * q; }
            tube(m, 6, LOW, WHITE, thick);
        }
    }

    /** A drop of pressed water with a point behind it. */
    private static void bullet(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float s, float left) {
        point3(m, x, y, z, -dx * 2.6f * s, -dy * 2.6f * s, -dz * 2.6f * s, s * 0.5f, s * 0.2f, 0.25f, 1, 6, 0.3f, DEEP, WATER, left); m.light(x, y, z, s * 1.1f, WATER, 0.35f * left);
    }

    /** A copy of a person made of mist: head, body, arms, legs; below the knee it is only fog. */
    private static void copy(MagicMesh m, float x, float z, float s, float turn, float thick) {
        float c = cos(turn), d = sin(turn), u = 0.9f * s / 16f * 1.05f;
        for (int part = 0; part < 6; part++) {
            float px = part == 2 ? -6 : part == 3 ? 6 : part == 4 ? -2 : part == 5 ? 2 : 0, py = part == 0 ? 28 : part < 4 ? 18 : 6, hx = part == 0 ? 4 : part == 1 ? 4 : 1.95f, hy = part == 0 ? 4 : 6, hz = part == 0 ? 4 : 2;
            ghost(m, x + px * u * c, py * u, z + px * u * d, hx * u, hy * u, hz * u, c, d, LOW, WHITE, thick, 3 * u, 16 * u, part == 0 ? 0 : part == 1 ? 3 : (part % 2 == 0 ? 1 : 2) | (part > 3 ? 16 : 0));
        }
    }

    /** Mist Bullets: a bank of mist rolls at the target, bullets of water pressed out of it run ahead; at the end a hand of mist closes on it. */
    @Override public void cast(MagicMesh m, float t, float dur, float L, float p, int kind) {
        float arrive = 0.45f * dur, go = clamp(t / arrive), h = clamp((t - arrive) / (dur - arrive)), x = L * go;
        for (int i = 0, n = m.some(5, 3); i < n; i++) {                                                                       // the bullets, one after the other
            float f = go * 1.25f - 0.06f * i, a = i * 2.4f + t * 0.12f, q = p * 0.42f * (i == 0 ? 0.2f : 1) * (1 - 0.55f * f); if (f <= 0.03f) continue; if (f < 1) bullet(m, L * f, cos(a) * q, sin(a) * q, 1, 0, 0, p * 0.17f * smooth(f * 8), 1);
        }
        float fade = 1 - smooth((h - 0.25f) / 0.75f), back = Math.min(x, 4.2f * p); int n = 12;                               // the bank of mist
        if (back > 0.2f) for (int c = 0, k = m.some(3, 2); c < k; c++) { for (int i = 0; i < n; i++) { float f = i / (n - 1f), a = c * 2.1f + f * 3.5f + t * 0.16f, q = p * 0.24f * (0.3f + f); X[i] = x - back * (1 - f); Y[i] = cos(a) * q; Z[i] = sin(a) * q; W[i] = p * (0.16f + 0.26f * f); A[i] = smooth(f * 2.5f) * (i == n - 1 ? 0.4f : 1); } tube(m, n, LOW, WHITE, 0.60f * fade); }
        for (int i = 0, k = m.some(10, 5); i < k; i++) { float f = (i + 0.5f) / k, a = (t - arrive * f) / 13; if (a <= 0 || a >= 1) continue; puff(m, L * f, 0.25f * p * (rnd(i, 1) - 0.5f) - 0.15f * a, 0.7f * p * (rnd(i, 2) - 0.5f), p * (0.30f + 0.35f * a), LOW, WHITE, 0.62f * (1 - a) * smooth(a * 6), i, t); }
        float g = smooth((go - 0.35f) / 0.4f) * fade; if (g > 0.05f) hand(m, Math.min(x, L - 1.15f * p), -0.05f * p, 0, 1, 0, 0, 0, 0, 1, p * 1.0f, h > 0 ? smooth(h * 4) * 0.65f : 0.05f, 0.92f * g);
        if (h <= 0) return;
        for (int i = 0, k = m.some(12, 6); i < k; i++) { float a = i * TAU / k, d = p * (0.25f + 0.85f * ease(h * 1.6f)); puff(m, L - 0.1f * p, cos(a) * d, sin(a) * d, p * (0.34f + 0.42f * ease(h)), LOW, WHITE, 0.70f * (1 - smooth((h - 0.1f) / 0.9f)), i + 30, t); }
        for (int i = 0, k = m.some(14, 6); i < k; i++) { float v = 0.6f + rnd(i, 7), d = p * v * ease(h * 1.7f), dx = way(i, k, 0), dy = way(i, k, 1), dz = way(i, k, 2); if (h < 0.7f) point3(m, L + dx * d * 0.7f, dy * d - 1.6f * p * h * h, dz * d, dx * 0.16f * p, dy * 0.16f * p - 0.25f * p * h, dz * 0.16f * p, 0.045f * p * (1 - h), 0.01f, 0.4f, 1, 4, 0, DEEP, WATER, 1); }
    }

    /** Illusion Vortex: a low dome of mist that turns, a bank of fog round its foot, and pale copies of a person who stand in it and look in. */
    @Override public void zone(MagicMesh m, float t, float dur, float r) {
        float in = smooth(t / 11), left = 1 - smooth((t - dur + 10) / 9), on = in * left, s = 0.42f + 0.15f * r, high = Math.max(2.35f, 0.52f * r + 0.9f) * (0.4f + 0.6f * in); if (on <= 0.01f) return;
        int n = m.some(24, 12); for (int j = 0; j <= 5; j++) for (int i = 0; i <= n; i++) {                                   // the dome itself, thickest where you look along it
            float e = j / 5f * PI / 2, a = i * TAU / n + 0.3f * j + t * 0.02f, cx = cos(e) * cos(a), cy = sin(e), cz = cos(e) * sin(a), ex = m.eye(0) - cx * r, ey = m.eye(1) - cy * high, ez = m.eye(2) - cz * r, l = Math.max(1e-4f, len(ex, ey, ez)), look = 1 - Math.abs((ex * cx + ey * cy + ez * cz) / l);
            m.node(cx * r, cy * high, cz * r, 0.5f, 0.5f, alpha(blend(LOW, WHITE, 0.35f + 0.65f * cy), on * (0.10f + 0.40f * look * look) * (1 - 0.5f * cy)));
        }
        m.net(SOFT, false, n + 1);
        for (int c = 0, k = m.some(9, 5); c < k; c++) {                                                                       // streaks that wind up over it
            for (int i = 0; i < 14; i++) { float f = i / 13f, e = (0.10f + 0.75f * rnd(c, 1) + 0.45f * f) * 0.95f, a = c * TAU / k + f * 2.0f + t * (0.035f + 0.02f * rnd(c, 2)); X[i] = cos(e) * cos(a) * r * 1.01f; Y[i] = sin(e) * high * 1.01f; Z[i] = cos(e) * sin(a) * r * 1.01f; W[i] = s * (0.16f + 0.20f * rnd(c, 3)) * sin(PI * clamp(0.05f + 0.9f * f)); A[i] = sin(PI * f); } tube(m, 14, GREY, WHITE, 0.62f * on);
        }
        for (int i = 0, k = Math.max(3, Math.min(6, Math.round(r * 0.9f))); i < k && r > 1.4f; i++) {                          // the copies
            float a = i * TAU / k + 0.5f + 0.10f * sin(t * 0.03f + i), g = smooth((t - 5 - 2 * i) / 9) * left, sway = 0.10f + 0.10f * sin(t * 0.09f + i * 2); copy(m, cos(a) * r * 0.80f, sin(a) * r * 0.80f, 1, a + PI / 2, g * (0.80f + sway));
        }
        for (int i = 0, k = m.some(18, 8); i < k; i++) { float a = i * TAU / k - t * 0.012f, g = rnd(i, 6), q = r * (0.90f + 0.16f * rnd(i, 5)); puff(m, cos(a) * q, s * (0.20f + 0.25f * g), sin(a) * q, s * (0.75f + 0.45f * g) * (0.5f + 0.5f * in), LOW, WHITE, 0.72f * on, i, t); }
        for (int i = 0, k = m.some(9, 4); i < k; i++) { float a = i * 2.4f + t * 0.02f, q = r * (0.25f + 0.45f * rnd(i, 8)); puff(m, cos(a) * q, 0.12f * s, sin(a) * q, s * 0.62f, LOW, WHITE, 0.42f * on, i + 40, t); }
    }

    /** Sealing Spectral Hands: fog wells up all round, long arms of mist rise out of it, bend inwards and take hold; then arms and fog drift apart. */
    @Override public void burst(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), foot = -0.95f * p, reach = ease(e / 0.32f), hold = smooth((e - 0.22f) / 0.14f), left = 1 - smooth((e - 0.62f) / 0.34f); int arms = m.some(5, 4);
        for (int i = 0; i < arms && left > 0.03f; i++) {
            float a = i * TAU / arms + 0.4f + 0.10f * sin(i * 3), c = cos(a), d = sin(a), top = p * (0.05f + 0.75f * rnd(i, 2)), far = p * (2.05f + 0.35f * rnd(i, 3)), near = 1.05f * p, drift = p * 0.7f * smooth((e - 0.62f) / 0.38f);
            for (int j = 0; j < 10; j++) { float f = j / 9f * reach, q = mix(far, near, f), up = foot + (top - foot) * f + 0.95f * p * sin(PI * f) * (0.7f + 0.5f * rnd(i, 4)); X[j] = c * q - d * 0.12f * p * sin(f * 5 + t * 0.12f + i); Y[j] = up + drift * f; Z[j] = d * q + c * 0.12f * p * sin(f * 5 + t * 0.12f + i); W[j] = p * (0.34f - 0.13f * f); A[j] = smooth(f * 6 + 0.1f) * (j == 9 ? 0.5f : 1); }
            float hx = X[9], hy = Y[9], hz = Z[9], fx = hx - X[8], fy = hy - Y[8], fz = hz - Z[8], l = Math.max(1e-4f, len(fx, fy, fz)); fx /= l; fy /= l; fz /= l; tube(m, 10, LOW, WHITE, 0.88f * left);
            float nx = -d, nz = c, side = i % 2 * 2 - 1; hand(m, hx, hy, hz, fx, fy, fz, nx * side, 0, nz * side, p * 0.62f, 0.05f + 0.60f * hold, 0.95f * left * smooth(e * 8));
        }
        for (int i = 0, k = m.some(16, 8); i < k; i++) { float a = i * TAU / k + 0.1f, g = rnd(i, 6), q = p * (0.6f + 1.5f * ease(e * 2.6f) + 0.5f * e) * (0.85f + 0.3f * g); puff(m, cos(a) * q, foot + p * (0.22f + 0.22f * g + 0.25f * e), sin(a) * q, p * (0.42f + 0.40f * ease(e * 2)), LOW, WHITE, 0.74f * smooth(e * 9) * (1 - smooth((e - 0.45f) / 0.55f)), i, t); }
        for (int i = 0, k = m.some(6, 3); i < k; i++) { float a = i * 2.4f, q = p * 0.55f * rnd(i, 7); puff(m, cos(a) * q, foot + p * 0.18f, sin(a) * q, p * 0.5f, LOW, WHITE, 0.55f * smooth(e * 6) * (1 - smooth((e - 0.5f) / 0.5f)), i + 40, t); }
    }
}
