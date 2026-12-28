package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSoft.puff;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Shadow Magic, after Nacht: black that has no light in it, with a violet edge, and hands that reach out of it. Hands of the shadow, Dark Garden Invitation, Dark Prison Hunting Ground. */
final class ShadowFlow implements FlowTrio {
    private static final int BLACK = 0xFF0B0812, DEEP = 0xFF1B1428, EDGE = 0xFFA886FF, PALE = 0xFFE2D2FF, HAZE0 = 0xFF120C1E, HAZE1 = 0xFF4A3872;

    /** A hand at the end of an arm: palm at x y z, fingers along d, the palm looking along g. {@code shut} 0 spread .. 1 closed. */
    private static void hand(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float gx, float gy, float gz, float s, float shut, int sides, float left) {
        float l = Math.max(1e-4f, len(dx, dy, dz)); dx /= l; dy /= l; dz /= l; l = gx * dx + gy * dy + gz * dz; gx -= l * dx; gy -= l * dy; gz -= l * dz; l = len(gx, gy, gz); if (l < 1e-3f) { gx = -dy; gy = dx; gz = 0; l = Math.max(1e-3f, len(gx, gy, gz)); } gx /= l; gy /= l; gz /= l; float sx = dy * gz - dz * gy, sy = dz * gx - dx * gz, sz = dx * gy - dy * gx;
        for (int j = 0; j < 4; j++) { float f = j / 3f; X[j] = x + dx * (f - 0.35f) * s * 0.9f; Y[j] = y + dy * (f - 0.35f) * s * 0.9f; Z[j] = z + dz * (f - 0.35f) * s * 0.9f; W[j] = s * (j == 0 ? 0.20f : j == 3 ? 0.24f : 0.33f); } rimmed(m, 4, sides, BLACK, EDGE, left);
        for (int i = 0; i < 5; i++) {
            boolean thumb = i == 4; float u = thumb ? 0.55f : (i - 1.5f) * 0.36f, sp = thumb ? 1.0f : (i - 1.5f) * 0.24f * (1 - 0.6f * shut), lg = s * (thumb ? 0.75f : i == 0 || i == 3 ? 0.98f : 1.15f), px = x + (dx * (thumb ? 0.0f : 0.5f) + sx * u * 0.62f) * s, py = y + (dy * (thumb ? 0.0f : 0.5f) + sy * u * 0.62f) * s, pz = z + (dz * (thumb ? 0.0f : 0.5f) + sz * u * 0.62f) * s;
            for (int j = 0; j < 4; j++) { X[j] = px; Y[j] = py; Z[j] = pz; W[j] = s * (j == 0 ? 0.13f : j == 1 ? 0.12f : j == 2 ? 0.10f : 0.012f); float a = (0.25f + 1.25f * shut) * (0.35f + 0.62f * j) - 0.15f, c = cos(a), d = sin(a), cs = cos(sp), ss = sin(sp); px += ((dx * cs + sx * ss) * c + gx * d) * lg * 0.36f; py += ((dy * cs + sy * ss) * c + gy * d) * lg * 0.36f; pz += ((dz * cs + sz * ss) * c + gz * d) * lg * 0.36f; }
            rimmed(m, 4, Math.max(4, sides - 3), BLACK, EDGE, left);
        }
    }
    /** A tongue of dark flame with a violet edge that burns off something black. */
    private static void wisp(MagicMesh m, float x, float y, float z, float vx, float vy, float vz, float half, float left) { if (left > 0.04f) point3(m, x, y, z, vx, vy, vz, half, 0.3f * half, 0.35f, 1, 4, x + z, BLACK, 0xFF55407F, left); }

    /** The shadow's hands: two long black arms come out of a mouth of shadow in front of the caster, wind round each other, and grab the target from both sides. */
    @Override public void cast(MagicMesh m, float t, float dur, float L, float p, int kind) {
        float arrive = 0.42f * dur, go = clamp(t / arrive), h = clamp((t - arrive) / (dur - arrive)), open = ease(t / (0.4f * arrive)), pull = smooth((h - 0.55f) / 0.45f), shut = smooth(h * 7), left = 1; int seg = Math.min(20, m.some(18, 9)), sides = m.some(9, 5);
        float mouth = 0.75f * p * open * (1 - smooth((h - 0.75f) / 0.25f)); gate(m, 0.12f * p, 0, 0, mouth, t);
        for (int k = -1; k < 2; k += 2) {
            float reach = (L - 0.15f * p) * ease(go) * (1 - 0.97f * pull), grip = 0.52f * p * k, s = 0.40f * p * (0.5f + 0.5f * go) * (1 - 0.7f * pull); if (reach < 0.2f) continue;
            for (int i = 0; i < seg; i++) { float f = i / (seg - 1f), a = f * 5.2f * (1 - 0.4f * pull) - t * 0.10f + (k > 0 ? 0 : PI), w = 0.42f * p * sin(PI * clamp(f * 1.05f)) * (1 - 0.35f * go), o = smooth((f - 0.68f) / 0.32f); X[i] = 0.12f * p + (reach - 0.12f * p) * f; Y[i] = cos(a) * w * (1 - o) + 0.10f * p * o; Z[i] = sin(a) * w * (1 - o) + grip * o * (1 + 0.7f * (1 - shut)); W[i] = p * (0.17f - 0.055f * f) * (1 + 0.10f * sin(f * 14 - t * 0.8f)); }
            float hx = X[seg - 1], hy = Y[seg - 1], hz = Z[seg - 1]; rimmed(m, seg, sides, BLACK, EDGE, left);
            for (int i = 0, n = m.some(8, 3); i < n; i++) { float f = frac(i / (float) n + t * 0.03f), a = f * 5.2f - t * 0.10f + (k > 0 ? 0 : PI), w = 0.42f * p * sin(PI * f) * (1 - 0.35f * go) * (1 - smooth((f - 0.68f) / 0.32f)); wisp(m, reach * f, cos(a) * w + 0.10f * p, sin(a) * w + grip * smooth((f - 0.68f) / 0.32f), -0.32f * p, 0.28f * p * (0.6f + rnd(i, 2)), 0.05f * p * k, 0.055f * p, 1); }
            hand(m, hx, hy, hz, 1, 0.05f, -0.15f * k, 0.15f, 0, -k, s, 0.10f + 0.85f * shut, sides, left);
        }
        if (h <= 0) return;
        ripple(m, L, 0, 0, 1, 0, 0, 1.7f * p, h * 2.6f, EDGE); sparks(m, L, 0, 0, 1.5f * p, h * 2.2f, 14, 5, PALE, EDGE); float e = clamp(h * 2.2f);
        for (int i = 0, n = m.some(14, 6); i < n && e < 1; i++) { float q = p * (0.35f + 0.9f * ease(e)), l = 0.75f * p * (1 - e); wisp(m, L + way(i, n, 0) * q, way(i, n, 1) * q, way(i, n, 2) * q, way(i, n, 0) * l, way(i, n, 1) * l, way(i, n, 2) * l, 0.10f * p * (1 - e), 1); }
        for (int i = 0, n = m.some(8, 4); i < n; i++) { float a = i * TAU / n + t * 0.05f; puff(m, L + 0.1f * p, cos(a) * 0.6f * p, sin(a) * 0.6f * p, 0.55f * p, HAZE0, HAZE1, 0.6f * smooth(h * 7) * (1 - smooth((h - 0.4f) / 0.5f)), i, t); }
    }
    /** A hole of shadow that stands in the air: a black lens with a burning violet edge. */
    private static void gate(MagicMesh m, float x, float y, float z, float r, float t) {
        if (r < 0.04f) return; int n = m.some(28, 14); m.orb(MOON, false, x, y, z, 0.35f * r, 0, BLACK, EVEN, 10);
        for (int side = 0; side < 2; side++) { for (int k = 0; k < 3; k++) for (int i = 0; i <= n; i++) { float a = TAU * (i % n) / n, q = k == 0 ? 0 : k == 1 ? 0.8f : 1, w = r * q * (k == 2 ? 1 + 0.08f * sin(a * 6 + t * 0.4f) + 0.05f * sin(a * 11 - t * 0.6f) : 1); m.node(x + (side == 0 ? 1 : -1) * 0.10f * r * (1 - q * q), y + cos(a) * w, z + sin(a) * w, 0.4f, 0.4f, k == 2 ? EDGE : BLACK); } m.net(MOON, false, n + 1); }
        for (int i = 0, k = m.some(16, 7); i < k; i++) { float a = i * TAU / k + t * 0.05f, c = cos(a), s = sin(a), l = r * (0.28f + 0.16f * sin(t * 0.5f + i * 2.4f)); wisp(m, x, y + c * r * 0.92f, z + s * r * 0.92f, 0, c * l - s * l * 0.7f, s * l + c * l * 0.7f, 0.075f * r, 1); }
    }

    /** Dark Garden Invitation: a garden of black grass with violet edges grows along the rim, leans inwards and sways; between the blades arms reach up and feel about. */
    @Override public void zone(MagicMesh m, float t, float dur, float r) {
        float s = 0.42f + 0.15f * r, end = smooth((t - dur + 9) / 9); int n = m.some(Math.max(26, Math.min(48, Math.round(12 + 9 * r))), 14), arms = m.some(Math.max(4, Math.min(6, Math.round(2 + r))), 3), sides = m.some(7, 5);
        for (int row = 0; row < 2; row++) for (int i = 0; i < n; i++) {
            float a = (i + 0.5f * row) * TAU / n, g = ease((t - 6 * frac(i * 0.382f)) / 7) * (1 - end), q = r * (row == 0 ? 0.95f : 1.07f) + 0.05f * r * (rnd(i, row) - 0.5f), hi = s * (row == 0 ? 0.80f : 1.30f) * (0.75f + 0.6f * rnd(i, row + 3)) * g, c = cos(a), d = sin(a), bend = 0.45f * hi + 0.10f * hi * sin(t * 0.12f + i * 0.9f), side = 0.20f * hi * sin(t * 0.09f + i * 2.1f) + 0.25f * hi * (rnd(i, 7) - 0.5f); if (hi < 0.03f) continue;
            int last = 4; for (int pass = 0; pass < 2; pass++) { for (int j = 0; j < last; j++) { float f = j / (last - 1f), in = bend * f * f, w = 0.080f * s * (pass == 0 ? 1.55f : 1) * (j == 0 ? 0.75f : j == 1 ? 1 : j == 2 ? 0.75f : 0.03f), o = pass == 0 ? 0 : 0.05f * s; float vx = m.eye(0) - c * q, vy = m.eye(1) - hi * f, vz = m.eye(2) - d * q, vl = Math.max(0.1f, len(vx, vy, vz)); m.point(c * (q - in) - d * side * f * f + vx / vl * o, hi * f * (pass == 0 && j == last - 1 ? 1.10f : 1) + vy / vl * o, d * (q - in) + c * side * f * f + vz / vl * o, w, pass == 0 ? blend(0xFF6B4FC0, EDGE, f) : BLACK); } m.ribbon(MOON, false, 0, 0.5f); }
        }
        for (int i = 0; i < arms; i++) {
            float a = i * TAU / arms + PI / 2 + 0.35f, c = cos(a), d = sin(a), g = smooth((t - 6 - 2 * i) / 10) * (1 - end), hi = s * 2.5f * g * (0.85f + 0.3f * rnd(i, 9)), sway = 0.32f * s * sin(t * 0.10f + i * 2.2f); if (g < 0.04f) continue;
            for (int j = 0; j < 8; j++) { float f = j / 7f, in = -0.55f * s * g * f * f * f, sw = sway * f * f; X[j] = c * (r * 1.01f + in) - d * sw; Y[j] = hi * (float) Math.sin(f * 1.45f) - 0.05f * s; Z[j] = d * (r * 1.01f + in) + c * sw; W[j] = s * (0.17f - 0.07f * f) * (0.5f + 0.5f * g); } float hx = X[7], hy = Y[7], hz = Z[7]; rimmed(m, 8, sides, BLACK, EDGE, 1);
            hand(m, hx, hy + 0.10f * s, hz, -c * 0.55f, 1, -d * 0.55f, -c, -0.4f, -d, 0.33f * s * g, 0.35f + 0.25f * sin(t * 0.17f + i * 3), sides - 1, 1);
        }
        for (int i = 0, k = m.some(Math.min(14, Math.round(6 + 1.4f * r)), 5); i < k; i++) { float a = i * 2.4f + t * 0.01f; puff(m, cos(a) * r, 0.30f * s, sin(a) * r, 0.60f * s, HAZE0, HAZE1, 0.55f * smooth(t / 9) * (1 - end), i, t); }
        for (int i = 0, k = m.some(9, 4); i < k; i++) { float f = frac(t / 30 + i / (float) k), a = i * 2.4f + 1; m.light(cos(a) * r, s * (0.3f + 2 * f), sin(a) * r, 0.13f * s, EDGE, 0.8f * sin(PI * f) * (1 - end)); }
    }

    /** Dark Prison Hunting Ground: arms shoot up out of the ground on every side, bend over, seize the target and pack him in; the cage squeezes, and the shadow bursts out of it. */
    @Override public void burst(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), grow = ease(e / 0.22f), shut = smooth((e - 0.16f) / 0.16f), h = clamp((e - 0.48f) / 0.52f), foot = -0.95f * p, squeeze = 1 - 0.12f * smooth((e - 0.36f) / 0.10f) + 0.05f * sin(t * 1.9f) * smooth((e - 0.34f) * 9) * (1 - smooth(h * 8)), back = smooth((h - 0.10f) / 0.45f); int n = m.some(11, 6), sides = m.some(7, 5);
        if (back < 0.97f) for (int i = 0; i < n; i++) {
            float a = i * TAU / n + 0.3f, c = cos(a), d = sin(a), out = p * (i % 2 == 0 ? 1.75f : 2.15f), top = p * (i % 3 == 0 ? 2.2f : i % 3 == 1 ? 1.65f : 1.25f), aim = p * (i % 3 == 0 ? 0.78f : i % 3 == 1 ? 0.15f : -0.42f), g = grow * (1 - back), wild = 0.35f * p * (1 - shut) * sin(t * 0.5f + i * 2.1f);
            float ex = mix(c * out * 1.15f - d * wild, c * 0.52f * p * squeeze, shut), ey = mix(foot + top * 1.35f, aim, shut), ez = mix(d * out * 1.15f + c * wild, d * 0.52f * p * squeeze, shut), bx = mix(c * out * 1.1f, c * out * 0.95f, shut), by = foot + top * 1.55f, bz = mix(d * out * 1.1f, d * out * 0.95f, shut);
            for (int j = 0; j < 9; j++) { float f = j / 8f * g, u = 1 - f, w0 = u * u, w1 = 2 * u * f, w2 = f * f; X[j] = c * out * w0 + bx * w1 + ex * w2; Y[j] = (foot - 0.05f * p) * w0 + by * w1 + ey * w2; Z[j] = d * out * w0 + bz * w1 + ez * w2; W[j] = p * (0.17f - 0.07f * j / 8f) * (1 + 0.08f * sin(j * 1.9f - t * 0.6f)) * (0.35f + 0.65f * g); }
            float hx = X[8], hy = Y[8], hz = Z[8], ux = X[8] - X[7], uy = Y[8] - Y[7], uz = Z[8] - Z[7]; rimmed(m, 9, sides, BLACK, EDGE, 1); hand(m, hx, hy, hz, ux, uy, uz, -hx, -hy * 0.3f - 0.1f * p, -hz, 0.34f * p * (0.4f + 0.6f * g), 0.10f + 0.75f * shut, sides - 2, 1);
            for (int j = 0, k = m.some(3, 1); j < k; j++) wisp(m, c * out + (rnd(i, j) - 0.5f) * 0.6f * p, foot, d * out + (rnd(i, j + 4) - 0.5f) * 0.6f * p, 0.1f * p * sin(t * 0.4f + j), 0.55f * p * g * (0.6f + 0.6f * rnd(i, j + 8)), 0.1f * p * cos(t * 0.3f + i), 0.09f * p, 1);
        }
        for (int i = 0, k = m.some(12, 5); i < k; i++) { float a = i * TAU / k + t * 0.02f; puff(m, cos(a) * 1.8f * p, foot + 0.28f * p, sin(a) * 1.8f * p, 0.62f * p, HAZE0, HAZE1, 0.65f * smooth(e * 6) * (1 - smooth(h * 1.4f)), i, t); }
        if (h <= 0) return; float o = ease(h * 2.2f), k0 = 1 - smooth((h - 0.05f) / 0.55f);
        for (int i = 0, k = m.some(34, 14); i < k && k0 > 0.03f; i++) { float x = way(i, k, 0), y = way(i, k, 1), z = way(i, k, 2), q = p * (0.3f + 1.6f * o), l = p * (1.0f + 0.8f * rnd(i, 2)) * k0; if (y * (q + l) < foot) continue; point3(m, x * q, y * q, z * q, x * l, y * l, z * l, 0.15f * p * k0, 0.03f * p, 0.3f, 1, 5, i, i % 4 == 0 ? 0xFF6A4AC8 : BLACK, i % 4 == 0 ? PALE : 0xFF4E3B78, 1); }
        m.light(0, 0, 0, 1.7f * p, EDGE, clamp(1 - h * 4)); ripple(m, 0, 0, 0, 0, 1, 0, 3.2f * p, h * 2.0f, EDGE); sparks(m, 0, 0, 0, 2.3f * p, h * 1.8f, 20, 6, PALE, EDGE);
        for (int i = 0, k = m.some(14, 6); i < k; i++) { float q = p * (0.4f + 1.2f * o); puff(m, way(i, k, 0) * q, Math.max(foot + 0.3f * p, way(i, k, 1) * q), way(i, k, 2) * q, p * (0.5f + 0.4f * h), HAZE0, HAZE1, 0.75f * smooth(h * 9) * (1 - smooth((h - 0.25f) / 0.6f)), i, t); }
    }

    /** The garden, small. */
    @Override public void armour(MagicMesh m, float t, float dur, float r) { zone(m, t, dur, r); }
}
