package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Bronze Magic, Sekke's: he makes things of bronze and hides behind them. Old green-grey bronze with worn golden edges and turquoise light in its engravings: shields, a cannon, the great defence ball with its peaks, little lizards. */
final class BronzeFlow implements FlowTrio {
    private static final int DARK = 0xFF1E1512, BRONZE = 0xFFA87C42, WORN = 0xFFFFD484, GREEN = 0xFF2F8478, AQUA = 0xFF48F0EA, SKY = 0xFFB8FFFB, WHITE = 0xFFF4FFFC;

    /** Bronze where its surface looks along n: brown, a hard gleam, and green in the shade below. {@code edge} 0..1 worn bright. */
    private static int bronze(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float edge) {
        float l = Math.max(1e-5f, len(nx, ny, nz)); nx /= l; ny /= l; nz /= l; float vx = m.eye(0) - x, vy = m.eye(1) - y, vz = m.eye(2) - z; l = Math.max(1e-5f, len(vx, vy, vz)); vx = vx / l + 0.36f; vy = vy / l + 0.86f; vz = vz / l + 0.36f; l = Math.max(1e-5f, len(vx, vy, vz)); float g = Math.max(0, (nx * vx + ny * vy + nz * vz) / l); g *= g; g *= g; g *= g; g *= g;
        return blend(blend(blend(shade(DARK, BRONZE, nx, ny, nz), GREEN, clamp(0.42f - 0.45f * ny + 0.22f * sin(5 * x + 3 * y) * sin(4 * z - 5 * y))), WORN, edge), blend(WORN, WHITE, 0.6f), 0.62f * g) | 0xFF000000;
    }

    /** A turned body along the way d (its length): rows of (along 0..1, radius); firm, with bright rims where it is widest. */
    private static void turned(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float size, float[] rows, int sides) {
        axes(dx, dy, dz); float ax = F[3], ay = F[4], az = F[5], bx = F[6], by = F[7], bz = F[8]; int n = m.some(sides, 6);
        for (int k = 0; k < rows.length; k += 2) for (int i = 0; i <= n; i++) { float a = TAU * (i % n) / n, c = cos(a), s = sin(a), nx = ax * c + bx * s, ny = ay * c + by * s, nz = az * c + bz * s, q = rows[k + 1] * size, px = x + dx * rows[k] + nx * q, py = y + dy * rows[k] + ny * q, pz = z + dz * rows[k] + nz * q; boolean rim = k > 0 && k + 3 < rows.length && rows[k + 1] >= rows[k - 1] && rows[k + 1] >= rows[k + 3]; m.node(px, py, pz, 0.4f, 0.4f, bronze(m, px, py, pz, nx, ny, nz, rim ? 0.55f : 0)); }
        m.net(MOON, false, n + 1);
    }

    /** A tall shield with a point at its foot, bent round its middle: raised rim, a boss, and an engraved ring and cross that burn turquoise by {@code lit}. It looks along nx, nz (flat); u is its lean outwards. */
    private static void shield(MagicMesh m, float x, float y, float z, float nx, float nz, float lean, float half, float high, float lit) {
        if (half < 0.03f) return; float wx = -nz, wz = nx, up = (float) Math.sqrt(1 - lean * lean); boolean near = m.some(100, 20) > 45; int rows = near ? 6 : 3, cols = 4;
        for (int face = 1; face >= -1; face -= 2) { for (int k = 0; k <= rows; k++) for (int i = 0; i <= cols; i++) {
            float v = k / (float) rows, u = i / (cols / 2f) - 1, wide = half * (v < 0.45f ? (float) Math.sqrt(v / 0.45f) * 0.98f + 0.02f : 1 - 0.10f * smooth((v - 0.8f) * 5)), h = high * (v - 0.45f + (k == rows ? 0.07f * (1 - u * u) : 0)), out = half * 0.30f * (1 - u * u) + face * half * 0.06f, px = x + wx * u * wide + nx * (out * up + h * lean), pz = z + wz * u * wide + nz * (out * up + h * lean), py = y + h * up - out * lean; boolean edge = i == 0 || i == cols || k == rows || k == 0;
            m.node(px, py, pz, 0.4f, 0.4f, bronze(m, px, py, pz, face * nx + wx * u * 0.6f, 0.15f - lean, face * nz + wz * u * 0.6f, edge ? 0.45f : i == 2 ? 0.10f : 0)); } m.net(MOON, false, cols + 1); }
        float side = (m.eye(0) - x) * nx + (m.eye(2) - z) * nz > 0 ? 1 : -1, off = half * (0.30f + 0.10f * side), cx = x + nx * off * up, cy = y - off * lean + 0.05f * high, cz = z + nz * off * up; if (lit < 0.03f) return;
        for (int i = 0; i < 3; i++) for (int k = 0, n = near ? 14 : 8; k <= n; k++) { float a = TAU * k / n, q = half * (i == 0 ? 0.38f : i == 1 ? 0.47f : 0.60f), u = cos(a) * q, h = sin(a) * q, dip = -0.28f * u * u / half * side; m.node(cx + wx * u + nx * (h * lean + dip), cy + h * up, cz + wz * u + nz * (h * lean + dip), 0.5f, 0.5f, i == 1 ? alpha(blend(AQUA, WHITE, 0.35f), lit) : alpha(AQUA, i == 0 ? 0.15f * lit : 0)); if (i == 2 && k == n) m.net(SOFT, true, n + 1); }
        for (int k = 0; k < 4; k++) { float a = k * PI / 2, u0 = cos(a) * half * 0.12f, h0 = sin(a) * half * 0.12f, f = k % 2 == 0 ? 0.80f : k == 1 ? 0.95f : 1.05f, u1 = cos(a) * half * f, h1 = sin(a) * half * f, d1 = k % 2 == 0 ? -0.26f * half * side * f * f : 0; m.point(cx + wx * u0 + nx * h0 * lean, cy + h0 * up, cz + wz * u0 + nz * h0 * lean, half * 0.075f, alpha(SKY, lit)); m.point(cx + wx * u1 + nx * (h1 * lean + d1), cy + h1 * up, cz + wz * u1 + nz * (h1 * lean + d1), half * 0.02f, alpha(AQUA, 0.6f * lit)); m.ribbon(SOFT, true, 1, 0); }
        m.light(cx, cy, cz, half * 0.30f, AQUA, 0.9f * lit);
    }

    /** The magic that holds it: a turquoise ball you see through, with engraved curls running over it. */
    private static void dome(MagicMesh m, float x, float y, float z, float r, float t, float left, boolean half) {
        if (r < 0.05f || left < 0.03f) return; int n = m.some(26, 12), rows = m.some(half ? 7 : 11, half ? 4 : 6); float ex = m.eye(0) - x, ey = m.eye(1) - y, ez = m.eye(2) - z;
        for (int k = 0; k <= rows; k++) for (int i = 0; i <= n; i++) { float a = (half ? PI / 2 : PI) * k / rows, b = TAU * (i % n) / n, c = half ? sin(a) : -cos(a), s = half ? cos(a) : sin(a), u = cos(b) * s, w = sin(b) * s, l = Math.max(1e-4f, len(ex - u * r, ey - c * r, ez - w * r)), f = 1 - Math.abs(u * (ex - u * r) + c * (ey - c * r) + w * (ez - w * r)) / l, wave = 0.5f + 0.5f * sin(4 * b + 5 * c + t * 0.13f) * sin(3 * b - 6 * c - t * 0.09f); m.node(x + u * r, y + c * r, z + w * r, 0.5f, 0.5f, alpha(blend(AQUA, SKY, 0.6f * f + 0.4f * wave), left * clamp(0.14f + 0.42f * f * f + 0.26f * wave * wave * wave))); } m.net(SOFT, false, n + 1);
        for (int k = 0, c = m.some(7, 3); k < c; k++) { float b0 = k * TAU / c + t * 0.015f, c0 = half ? 0.45f + 0.25f * (k % 2) : -0.35f + 0.35f * (k % 3); for (int i = 0; i < 11; i++) { float f = i / 10f, a = f * 7.5f, q = 0.34f * (1 - 0.88f * f), v = clamp(c0 + sin(a) * q + 0.0f), s = (float) Math.sqrt(Math.max(0, 1 - v * v)), b = b0 + cos(a) * q / Math.max(0.35f, s); if (!half) { v = c0 + sin(a) * q; s = (float) Math.sqrt(Math.max(0, 1 - v * v)); } m.point(x + cos(b) * s * r * 1.005f, y + v * r * 1.005f, z + sin(b) * s * r * 1.005f, r * 0.020f * (1.1f - 0.5f * f), alpha(SKY, 0.85f * left)); } m.ribbon(SOFT, true, 1, 0); }
    }

    /** Peaks of bronze that stand out of the ball, each in a collar. */
    private static void peak(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float half) { if (len(dx, dy, dz) > 0.03f) turned(m, x, y, z, dx, dy, dz, half, PEAK, 7); }
    private static final float[] PEAK = {0, 1.15f, 0.12f, 1.45f, 0.20f, 1.0f, 0.62f, 0.55f, 1, 0.02f}, BARREL = {0, 0.02f, 0.02f, 0.85f, 0.16f, 1.15f, 0.24f, 0.92f, 0.55f, 0.84f, 0.62f, 1.02f, 0.70f, 0.84f, 0.88f, 0.86f, 0.94f, 1.18f, 1, 1.12f, 0.99f, 0.66f, 0.60f, 0.58f};

    private static void chips(MagicMesh m, float x, float y, float z, float reach, float e, int many, int salt) {
        if (e <= 0 || e >= 1) return; for (int i = 0, n = m.some(many, many / 3); i < n; i++) { float d = reach * ease(e * 1.3f) * (0.45f + 0.6f * rnd(i, salt)), s = reach * 0.075f * (0.6f + rnd(i, salt + 1)) * (1 - e * e), a = i * 1.9f + e * 10, c = cos(a) * s, b = sin(a) * s; box(m, x + way(i, n, 0) * d, y + way(i, n, 1) * d + 0.5f * reach * e - 1.2f * reach * e * e, z + way(i, n, 2) * d, c, b, 0, -b * 0.7f, c * 0.7f, 0, 0, 0, s * 0.25f, i % 3 == 0 ? 0xFF245048 : DARK, i % 3 == 0 ? GREEN : BRONZE, 1); }
    }

    /** A lizard of bronze that runs a round: long body that swings, four legs, turquoise spots on its back. */
    private static void lizard(MagicMesh m, float r, float a, float s, float t, float g) {
        if (g < 0.06f) return; s *= g; int n = 12; float step = 0.21f * s / r;
        for (int i = 0; i < n; i++) { float b = a - i * step, w = 0.10f * s * sin(t * 0.7f - i * 0.75f) * (0.3f + i / 9f), q = r + w; X[i] = cos(b) * q; Z[i] = sin(b) * q; Y[i] = s * (0.20f - 0.10f * i / 11f); W[i] = s * (i == 0 ? 0.045f : i == 1 ? 0.115f : i == 2 ? 0.145f : i == 3 ? 0.10f : i < 7 ? 0.155f - 0.012f * (i - 4) : 0.115f * (1 - (i - 6) / 5.4f) + 0.006f); }
        for (int k = 0; k < 4; k++) { int j = k < 2 ? 4 : 7; float b = a - j * step, e = k % 2 == 0 ? 1 : -1, sw = 0.10f * s * sin(t * 0.7f + (k == 0 || k == 3 ? 0 : PI)), lx = cos(b) * e, lz = sin(b) * e; thorn(m, X[j] + lx * 0.08f * s, 0.17f * s, Z[j] + lz * 0.08f * s, lx * 0.30f * s - sin(b) * sw, -0.15f * s, lz * 0.30f * s + cos(b) * sw, 0.055f * s, DARK, BRONZE); }
        for (int k = 2; k < 9; k += 2) m.light(X[k], Y[k] + W[k] * 0.8f, Z[k], 0.10f * s, AQUA, 0.9f);
        stem(m, n, 7, DARK, BRONZE, GREEN, 0, 0);
    }

    /** Sekke Magnum Cannonball: a bronze cannon is put together before the hand, the turquoise light gathers in its mouth and it fires a ball full of peaks; the ball hits, its peaks shoot out, and it falls to pieces. */
    @Override public void cast(MagicMesh m, float t, float dur, float L, float p, int kind) {
        float arrive = 0.42f * dur, made = ease(t / (0.10f * dur)), go = clamp((t - 0.13f * dur) / (0.29f * dur)), h = clamp((t - arrive) / (dur - arrive)), gone = smooth((h - 0.45f) / 0.45f), kick = go > 0 ? clamp(1 - go * 2.2f) : 0, x0 = -0.15f * p - 0.30f * p * kick;
        if (gone < 1) { float s = made * (1 - gone); turned(m, x0, -0.12f * p, 0, 1.35f * p * s, 0, 0, 0.37f * p * s, BARREL, 16); for (int e = -1; e < 2; e += 2) { shieldless(m, x0 + 0.35f * p, -0.12f * p, 0.42f * p * e * s, 0.23f * p * s, t); } for (int i = 0; i < 2; i++) hoop(m, x0 + p * (0.35f + 0.42f * i) * s, -0.12f * p, 0, 1, 0, 0, 0.375f * p * s, 0.03f * p, 0.02f * p, 0, 14, GREEN, AQUA, s); m.light(x0 + 1.35f * p * s, -0.12f * p, 0, 0.5f * p, AQUA, go <= 0 ? smooth(t / (0.13f * dur)) : kick); }
        if (made < 1) chips(m, 0.3f * p, 0, 0, 1.2f * p, 1 - made * 0.9f, 10, 2);
        float from = x0 + 1.3f * p, x = from + (L - from) * go * (0.55f + 0.45f * go), r = 0.37f * p;
        if (go > 0 && h < 0.62f) {
            float out = h > 0 ? ease(h * 7) : 0, k = 1 - smooth((h - 0.42f) / 0.2f), roll = t * 0.55f * (h > 0 ? 0 : 1), y = -0.12f * p * (1 - go); r *= (h > 0 ? 1.25f : 1) * k; m.orb(MOON, false, x, y, 0, r * 0.95f, roll, blend(BRONZE, GREEN, 0.45f), RIM, 14); dome(m, x, y, 0, r * 1.14f, t * 5, 1, false);
            for (int i = 0, n = m.some(14, 7); i < n; i++) { float a = way(i, n, 0), b = way(i, n, 1), l = r * (0.55f + 2.3f * out * (0.7f + 0.5f * rnd(i, 1))), dx = a * cos(roll) - b * sin(roll), dy = a * sin(roll) + b * cos(roll), dz = way(i, n, 2); peak(m, x + dx * r * 0.85f, y + dy * r * 0.85f, dz * r * 0.85f, dx * l, dy * l, dz * l, r * 0.16f); }
            if (h <= 0) { m.point(Math.max(from, x - 2.2f * p), y, 0, 0.02f, alpha(AQUA, 0)); m.point(x - 0.5f * r, y, 0, r * 1.1f, alpha(AQUA, 0.75f)); m.ribbon(SOFT, true, 1, 0); }
        }
        if (h > 0) { m.light(L, 0, 0, 1.5f * p, AQUA, clamp(1 - h * 4)); if (h < 0.4f) ripple(m, L, 0, 0, 1, 0, 0, 1.9f * p, h / 0.4f, AQUA); chips(m, L, 0, 0, 1.7f * p, (h - 0.12f) / 0.88f, 20, 5); }
    }
    /** A small wheel of the cannon. */
    private static void shieldless(MagicMesh m, float x, float y, float z, float r, float t) { if (r < 0.03f) return; hoop(m, x, y - r * 0.5f, z, 0, 0, 1, r, r * 0.22f, r * 0.20f, t * 0.05f, 12, DARK, BRONZE, 1); for (int i = 0; i < 3; i++) { float a = i * PI / 3 + t * 0.05f, c = cos(a) * r, s = sin(a) * r; box(m, x, y - r * 0.5f, z, c, s, 0, -s * 0.09f, c * 0.09f, 0, 0, 0, r * 0.09f, DARK, BRONZE, 1); } }

    /** The great defence: shields rise out of the ground all round and look outwards, the turquoise ball closes over them, peaks and small cannons stand out of it, lizards run their rounds. */
    @Override public void zone(MagicMesh m, float t, float dur, float r) {
        float over = clamp((t - dur + 10) / 10), left = 1 - smooth(over), s = 0.42f + 0.15f * r; int n = Math.max(7, Math.min(11, Math.round(r * 2.4f))); float half = PI * r / n * 0.86f, high = Math.min(1.75f * half, 1.5f * s + 0.3f);
        for (int i = 0; i < n; i++) { float a = i * TAU / n, g = ease((t - 0.5f * (i * 3 % n)) / 5) * left, c = cos(a), d = sin(a), lit = clamp(1 - Math.abs(frac(t * 0.018f - i / (float) n) - 0.5f) * 5); shield(m, c * r * 0.97f, high * 0.45f - high * (1 - g) * 1.05f, d * r * 0.97f, c, d, -0.16f, half, high, (0.45f + 0.55f * lit) * smooth((g - 0.6f) / 0.4f)); }
        float up = ease((t - 5) / 8) * left; dome(m, 0, 0.02f, 0, r * 0.93f * (0.55f + 0.45f * up), t, up, true);
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + 0.3f, v = i % 2 == 0 ? 0.80f : 0.62f, f = (float) Math.sqrt(1 - v * v), g = ease((t - 9 - i) / 5) * left, c = cos(a) * f, d = sin(a) * f, l = s * 0.62f * g, q = r * 0.92f; if (g < 0.06f) continue; if (i % 2 == 0) peak(m, c * q, v * q, d * q, c * l, v * l, d * l, 0.13f * s); else { turned(m, c * (q - 0.2f * s), v * (q - 0.2f * s), d * (q - 0.2f * s), c * l, v * l, d * l, 0.17f * s, BARREL, 9); m.light(c * (q + 0.35f * s), v * (q + 0.35f * s), d * (q + 0.35f * s), 0.16f * s, AQUA, g); } }
        for (int i = 0, k = m.some(3, 1); i < k; i++) lizard(m, r * 1.12f, t * 0.045f + i * TAU / k, 0.85f * s, t, ease((t - 4 - 2 * i) / 5) * left);
    }

    /** Shields fly together round the body and lock into one closed shell; what hits it makes the engravings flare; then they swing out and push everything away. */
    @Override public void burst(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), in = ease(e * 6), out = smooth((e - 0.52f) / 0.40f), flare = clamp(1 - Math.abs(e - 0.30f) * 7); int n = 6;
        for (int row = 0; row < 2; row++) for (int i = 0; i < n; i++) { float a = (i + 0.5f * row) * TAU / n + 1.2f * (1 - in) + 0.6f * out, q = p * (0.95f + 1.5f * (1 - in) + 1.35f * out), g = Math.min(smooth(e * 14), 1 - smooth((out - 0.55f) / 0.45f)), c = cos(a), d = sin(a); shield(m, c * q, p * (row == 0 ? -0.35f : 0.55f) - 0.6f * p * out * out, d * q, c, d, row == 0 ? 0.10f : -0.32f - 0.3f * out, 0.52f * p * g, 1.05f * p * g, clamp(0.45f * in + flare)); }
        dome(m, 0, 0.05f * p, 0, p * (0.90f + 0.06f * flare), t, in * (1 - smooth((e - 0.5f) / 0.2f)), false); m.light(0, 0, 0, 1.4f * p, AQUA, 0.8f * flare); if (out > 0 && out < 1) ripple(m, 0, -0.3f * p, 0, 0, 1, 0, 2.8f * p, out, AQUA);
        chips(m, 0, 0, 0, 1.9f * p, (e - 0.55f) / 0.45f, 14, 3);
    }
}
