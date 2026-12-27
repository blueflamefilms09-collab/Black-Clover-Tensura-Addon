package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Shakudo Magic: the black-violet alloy of copper and gold that sword guards are made of, inlaid with gold lines that run like something still molten. */
final class ShakudoFlow implements FlowTrio {
    private static final int BLACK = 0xFF100A16, VIOLET = 0xFF4A345C, SHEEN = 0xFF86689F, DEEP = 0xFF9A5E12, GOLD = 0xFFFFD766, WHITE = 0xFFFFF8DC;

    /** A line of gold laid into a surface that looks along n: a flat firm band. {@code hot} 0..1 brightens it. */
    private static void inlay(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float nx, float ny, float nz, float half, float hot, float left) {
        float dx = x1 - x0, dy = y1 - y0, dz = z1 - z0, sx = dy * nz - dz * ny, sy = dz * nx - dx * nz, sz = dx * ny - dy * nx, l = Math.max(1e-5f, len(sx, sy, sz)); sx *= half / l; sy *= half / l; sz *= half / l;
        int c = alpha(blend(blend(DEEP, GOLD, 0.55f + 0.45f * clamp(0.4f + 0.6f * (ny + 0.3f * nx))), WHITE, 0.9f * clamp(hot)), left);
        m.node(x0 - sx, y0 - sy, z0 - sz, 0.4f, 0.4f, c); m.node(x0 + sx, y0 + sy, z0 + sz, 0.4f, 0.4f, c); m.node(x1 - sx, y1 - sy, z1 - sz, 0.4f, 0.4f, c); m.node(x1 + sx, y1 + sy, z1 + sz, 0.4f, 0.4f, c); m.net(MOON, false, 2);
    }

    /** A plate of the alloy: half sides u (up), v (across) and n (thin), with a frame and a lozenge of gold on the side you see. {@code run} moves a glint along the gold. About 14 faces. */
    private static void plate(MagicMesh m, float x, float y, float z, float ux, float uy, float uz, float vx, float vy, float vz, float nx, float ny, float nz, float run, float left) {
        if (left < 0.04f || len(ux, uy, uz) < 0.02f) return;
        box(m, x, y, z, ux, uy, uz, vx, vy, vz, nx, ny, nz, BLACK, VIOLET, left);
        float side = nx * (m.eye(0) - x) + ny * (m.eye(1) - y) + nz * (m.eye(2) - z) > 0 ? 1.06f : -1.06f, l = Math.max(1e-5f, len(nx, ny, nz)) * Math.signum(side), ox = x + nx * side, oy = y + ny * side, oz = z + nz * side, w = 0.075f * Math.min(len(vx, vy, vz), len(ux, uy, uz)) + 0.004f;
        for (int k = 0; k < 8; k++) { float a = k < 4 ? 0.82f : 0.52f, u0, v0, u1, v1; int q = k % 4;
            if (k < 4) { u0 = q == 0 || q == 3 ? a : -a; v0 = q < 2 ? a : -a; u1 = q == 0 ? -a : q == 1 ? -a : a; v1 = q == 0 ? a : q == 1 ? -a : q == 2 ? -a : a; if (q == 2) { u0 = -a; v0 = -a; } if (q == 3) { u0 = a; v0 = -a; } }
            else { u0 = q == 0 ? a : q == 2 ? -a : 0; v0 = q == 1 ? a : q == 3 ? -a : 0; u1 = q == 3 ? a : q == 1 ? -a : 0; v1 = q == 0 ? a : q == 2 ? -a : 0; }
            inlay(m, ox + ux * u0 + vx * v0, oy + uy * u0 + vy * v0, oz + uz * u0 + vz * v0, ox + ux * u1 + vx * v1, oy + uy * u1 + vy * v1, oz + uz * u1 + vz * v1, nx / l, ny / l, nz / l, w, 1 - 5 * Math.abs(frac(run + (k < 4 ? k : k - 3.5f) * 0.25f) - 0.5f), left); }
    }

    /** Leaf of gold that turns as it drifts. */
    private static void leaf(MagicMesh m, float x, float y, float z, float s, float spin, float left) {
        if (left < 0.04f) return;
        float a = cos(spin) * s, b = sin(spin) * s, c = 0.7f * s * sin(spin * 1.3f), g = Math.abs(sin(spin * 1.7f)); int col = alpha(blend(blend(DEEP, GOLD, 0.6f), WHITE, g), left);
        m.node(x - a, y - c, z - b, 0.4f, 0.4f, col); m.node(x - b * 0.7f, y + s * 0.5f, z + a * 0.7f, 0.4f, 0.4f, col); m.node(x + b * 0.7f, y - s * 0.5f, z - a * 0.7f, 0.4f, 0.4f, col); m.node(x + a, y + c, z + b, 0.4f, 0.4f, col); m.net(MOON, false, 2);
    }

    /** Broken ground mended with gold: jagged seams that run out from the middle. {@code open} 0..1. */
    private static void seams(MagicMesh m, float y, float r, float open, int many, float t, float half, float left) {
        if (open <= 0 || left < 0.04f) return;
        for (int i = 0, n = m.some(many, many / 2); i < n; i++) for (int o = 0; o < 3; o++) {
            for (int j = 0; j <= 7; j++) { float f = j / 7f * open, a = i * TAU / n + 0.75f * (rnd(j + 9 * i, 3) - 0.5f) * (j == 0 ? 0 : 1) * 0.8f, q = r * f * (0.8f + 0.25f * rnd(i, 4)); m.point(cos(a) * q, y + 0.004f * o, sin(a) * q, half * (o == 0 ? 3f : o == 1 ? 1.25f : 0.7f) * (1.15f - 0.85f * f), alpha(o == 0 ? BLACK : o == 1 ? DEEP : blend(GOLD, WHITE, clamp(1 - 4 * Math.abs(frac(t * 0.03f + i * 0.21f - f) - 0.5f))), left * (o == 0 ? 0.8f : 1))); }
            m.blade(o == 0 ? SOFT : RIBBON, false, 0, 0.5f, 0, 1, 0);
        }
    }

    /** Gilded Inlay Lance: a black lance with a gold line wound round it; three plates turn behind its head and slam shut on what it strikes. */
    @Override public void cast(MagicMesh m, float t, float dur, float L, float p, int kind) {
        float arrive = 0.55f * dur, go = clamp(t / arrive), h = clamp((t - arrive) / (dur - arrive)), left = 1 - smooth((h - 0.68f) / 0.32f), grow = ease(t / 3), l = Math.min(2.5f * p, 0.7f * L) * grow, x = L * go * (0.7f + 0.3f * go) + (h > 0 ? 0.3f * p * ease(h * 5) : 0); if (left <= 0) return;
        if (h < 0.5f) {
            float k = 1 - smooth((h - 0.3f) / 0.2f), turn = t * 0.35f, w = 0.135f * p; point3(m, x - l, 0, 0, l, 0, 0, w * k, 0.05f * p * k, 0.66f, 1, 6, turn, BLACK, SHEEN, 1);
            for (int o = 0; o < 2; o++) for (int c = 0; c < 2; c++) { for (int i = 0; i <= 20; i++) { float f = i / 20f, q = (f < 0.66f ? mix(0.05f * p, w, f / 0.66f) : w * (1 - (f - 0.66f) / 0.34f)) * 1.09f * k, a = turn + f * 9 + c * PI; m.point(x - l + l * f, cos(a) * q, sin(a) * q, p * (o == 0 ? 0.030f : 0.015f) * k, alpha(o == 0 ? DEEP : blend(GOLD, WHITE, clamp(1 - 4 * Math.abs(frac(f - t * 0.12f) - 0.5f))), 1)); } m.ribbon(RIBBON, false, 0, 0.5f); }
            hoop(m, x - l * 0.34f, 0, 0, 1, 0, 0, w * 1.25f * k, 0.018f * p, 0.05f * p, 0, 12, DEEP, 0xFFFFDC78, 1); hoop(m, x - l * 0.95f, 0, 0, 1, 0, 0, 0.09f * p * k, 0.02f * p, 0.04f * p, 0, 10, DEEP, 0xFFFFDC78, 1);
            if (h <= 0) m.halo(x, 0, 0, 0.35f, 0.6f * p, alpha(GOLD, 0.5f));
        }
        for (int i = 0; i < 3; i++) {
            float shut = ease(h * 4), a = i * TAU / 3 + t * 0.25f * (1 - shut) , q = p * mix(0.46f, h > 0 ? 0.70f : 0.46f, shut), cx = mix(x - l * (0.62f + 0.13f * i), L, h > 0 ? shut : 0), c = cos(a), d = sin(a), hi = p * mix(0.40f, 0.62f, shut) * grow, wi = p * mix(0.17f, 0.40f, shut) * grow;
            plate(m, cx, c * q, d * q, hi * (1 - 0.9f * shut), hi * 0.9f * shut * -d, hi * 0.9f * shut * c, wi * shut, wi * (1 - shut) * -d, wi * (1 - shut) * c, 0, c * 0.035f * p, d * 0.035f * p, t * 0.09f + i * 0.3f, left);
        }
        for (int i = 0, n = m.some(16, 6); i < n; i++) { float f = (i + 0.5f) / n, a = (t - arrive * f - 1) / 9; if (a <= 0 || a >= 1) continue; leaf(m, L * f, (rnd(i, 1) - 0.5f) * 0.9f * p - 0.5f * a * a, (rnd(i, 2) - 0.5f) * 0.9f * p, 0.055f * p, i + a * 7, sin(PI * a)); }
        if (h > 0) { m.light(L, 0, 0, 0.9f * p, GOLD, clamp(1 - h * 2.6f)); ripple(m, L, 0, 0, 1, 0, 0, 1.5f * p, h * 1.6f, GOLD); sparks(m, L, 0, 0, 1.4f * p, h * 1.4f, 18, 3, WHITE, GOLD); for (int i = 0, n = m.some(14, 6); i < n; i++) { float d = p * (0.5f + rnd(i, 7)) * ease(h); leaf(m, L + way(i, n, 0) * d, way(i, n, 1) * d - 0.9f * p * h * h, way(i, n, 2) * d, 0.065f * p, i + h * 9, left); } }
    }

    /** The alloy hall: slabs with gold in them stand up round the rim, the broken floor between them is mended with gold, a golden hoop turns overhead. */
    @Override public void zone(MagicMesh m, float t, float dur, float r) {
        float in = ease(t / 8), left = 1 - smooth((t - dur + 11) / 10), s = 0.5f + 0.14f * r; int n = m.some(8, 6); if (left <= 0) return;
        m.sign(SOFT, false, 0, 0.03f, 0, 0, 1, 0, r * 1.35f, 0, alpha(BLACK, 0.85f * in * left));
        for (int i = 0, k = m.some(9, 5); i < k; i++) { float a = i * TAU / k + 0.2f, g = ease((t - i * 0.5f) / 6) * left, q = r * 0.52f, c = cos(a), d = sin(a), tip = 0.10f + 0.06f * sin(t * 0.1f + i * 2), w = 0.27f * r * g; box(m, c * q, 0.05f * s + 0.03f * s * (i % 3), d * q, c * w, tip * w, d * w, -d * w * 0.95f, 0, c * w * 0.95f, 0, 0.045f * s, 0, BLACK, blend(VIOLET, SHEEN, 0.3f * (i % 2)), 1); }
        seams(m, 0.17f * s + 0.035f * r, r * 1.05f, clamp((t - 3) / 9), 11, t, 0.022f * s + 0.006f * r, left);
        for (int i = 0; i < n; i++) {
            float a = i * TAU / n, g = ease((t - 2 - 1.1f * i) / 7) * left, c = cos(a), d = sin(a), hi = s * (i % 2 == 0 ? 1.15f : 0.86f), wi = s * 0.50f, y = hi * (2 * g - 1), lean = 0.10f; if (g < 0.04f) continue;
            plate(m, c * r * 1.02f, y, d * r * 1.02f, c * lean * hi, hi, d * lean * hi, -d * wi, 0, c * wi, c * 0.085f * s, -lean * 0.085f * s, d * 0.085f * s, t * 0.045f + i * 0.31f, 1);
            box(m, c * (r * 1.02f + lean * hi), y + hi, d * (r * 1.02f + lean * hi), -d * wi * 1.08f, 0, c * wi * 1.08f, 0, 0.05f * s, 0, c * 0.12f * s, 0, d * 0.12f * s, DEEP, 0xFFFFDC78, 1);
        }
        swirl(m, 0.1f, 2.6f * s * in, r * 0.45f, r * 0.62f, 3, t * 0.05f, 0.13f * s, DEEP, GOLD, 0.75f * in * left);
        float over = 2.75f * s, w = 0.09f * sin(t * 0.07f); hoop(m, 0, over, 0, w, 1, 0.09f * cos(t * 0.07f), r * 0.66f * in, 0.035f * s, 0.055f * s, t * 0.03f, 32, DEEP, 0xFFFFDC78, left);
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + t * 0.03f, q = r * 0.66f * in, x = cos(a) * q, z = sin(a) * q, y = over - w * x - 0.30f * s; plate(m, x, y, z, 0, 0.22f * s * in, 0, -sin(a) * 0.13f * s, 0, cos(a) * 0.13f * s, cos(a) * 0.02f * s, 0, sin(a) * 0.02f * s, t * 0.06f + i * 0.2f, left); }
        for (int i = 0, k = m.some(24, 8); i < k; i++) { float f = frac(t * 0.012f + rnd(i, 6)), a = i * 2.4f + f * 1.5f, q = r * (0.2f + 0.85f * rnd(i, 7)); leaf(m, cos(a) * q, 0.1f + 2.6f * s * f, sin(a) * q, 0.055f * s, i + t * 0.13f, sin(PI * f) * left); }
    }

    /** Shakudo Plate Armor: plates with gold in them close round chest and hips under a golden collar and turn slowly; at the end they swing open and are gone. The middle of the wearer is at 0. */
    @Override public void armour(MagicMesh m, float t, float dur, float p) {
        float over = clamp((t - dur + 9) / 9), left = 1 - smooth((over - 0.4f) / 0.6f), s = Math.min(1.15f, 0.8f + 0.25f * p);
        for (int row = 0; row < 2; row++) for (int i = 0; i < 6; i++) {
            float g = ease((t - 1 - 4 * row - 0.7f * i) / 7), a = (i + 0.5f * row) * TAU / 6 + (row == 0 ? 1 : -1) * t * 0.012f, c = cos(a), d = sin(a), far = 0.56f + 1.0f * (1 - g) + 0.5f * smooth(over), hi = 0.26f * s, wi = 0.21f * s, lean = row == 0 ? 0.06f : -0.22f; if (g < 0.03f) continue;
            plate(m, c * far, row == 0 ? 0.13f : -0.45f, d * far, c * lean * hi, hi, d * lean * hi, -d * wi, 0, c * wi, c * 0.028f, -lean * 0.028f, d * 0.028f, t * 0.05f + i * 0.17f + row * 0.5f, left * smooth(g * 3));
        }
        float ring = ease((t - 6) / 6) * (1 + 0.6f * over); hoop(m, 0, 0.44f, 0, 0, 1, 0, 0.58f * ring, 0.022f, 0.035f, t * 0.03f, 24, DEEP, 0xFFFFDC78, left);
        if (t < 16) m.light(0, 0, 0, 0.8f, GOLD, 0.7f * (1 - t / 16));
        for (int i = 0, k = m.some(10, 5); i < k; i++) { float f = frac(t * 0.02f + rnd(i, 6)), a = i * 2.4f + f; leaf(m, cos(a) * 0.75f, -0.9f + 1.6f * f, sin(a) * 0.75f, 0.045f, i + t * 0.13f, sin(PI * f) * left); }
    }

    /** The golem's fist: a slab as heavy as a gate falls on the place, the ground tips up in plates round it and gold runs into every crack. */
    @Override public void burst(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), fall = (float) Math.pow(clamp(e / 0.24f), 2.4f), h = clamp((e - 0.24f) / 0.76f), left = 1 - smooth((e - 0.78f) / 0.22f), foot = -0.95f * p, y = foot + 1.0f * p + 3.4f * p * (1 - fall) + (h > 0 ? 0.10f * p * sin(PI * clamp(h * 5)) : 0), turn = 0.35f, c = cos(turn), d = sin(turn), k = smooth(e * 14);
        for (int f = 0; f < 2; f++) plate(m, 0, y, 0, 0, 0.98f * p * k, 0, f == 0 ? c * 0.52f * p * k : -d * 0.36f * p * k, 0, f == 0 ? d * 0.52f * p * k : c * 0.36f * p * k, f == 0 ? -d * 0.36f * p * k : c * 0.52f * p * k, 0, f == 0 ? c * 0.36f * p * k : d * 0.52f * p * k, t * 0.07f + f * 0.4f, left);
        for (int q = -1; q < 2; q += 2) box(m, 0, y + q * 0.90f * p * k, 0, c * 0.58f * p * k, 0, d * 0.58f * p * k, 0, 0.09f * p * k, 0, -d * 0.42f * p * k, 0, c * 0.42f * p * k, DEEP, 0xFFFFDC78, left);
        if (h <= 0) { m.sign(SOFT, false, 0, foot + 0.04f * p, 0, 0, 1, 0, 1.9f * p * (0.4f + 0.6f * fall), 0, alpha(BLACK, 0.8f * smooth(e * 10))); for (int i = 0; i < 6; i++) { float a = i * TAU / 6; m.streak(STREAK, true, cos(a) * 0.5f * p, y + 2.6f * p, sin(a) * 0.5f * p, 0, -1.7f * p, 0, 0.10f * p, alpha(GOLD, 0), alpha(GOLD, 0.8f * fall)); } return; }
        for (int i = 0, n = m.some(9, 5); i < n; i++) { float a = i * TAU / n, g = ease(h * 5) * (1 - 0.35f * smooth((h - 0.5f) * 2)), b = cos(a), f = sin(a), tip = 0.75f * g, w = p * (0.34f + 0.08f * (i % 2)), q = p * (0.95f + 0.25f * g), u = cos(tip), v = sin(tip); plate(m, b * q, foot + 0.05f * p + w * v * 0.8f, f * q, b * w * u, w * v, f * w * u, -f * w * 0.95f, 0, b * w * 0.95f, -b * v * 0.06f * p, u * 0.06f * p, -f * v * 0.06f * p, t * 0.08f + i * 0.3f, left * smooth(h * 12)); }
        seams(m, foot + 0.06f * p, 2.5f * p, ease(h * 2.6f), 13, t, 0.032f * p, left);
        m.light(0, foot + 0.3f * p, 0, 1.9f * p, GOLD, clamp(1 - h * 3)); swirl(m, foot, 2.9f * p * ease(h * 2.5f), 1.9f * p, 0.8f * p, 3, t * 0.2f, 0.17f * p, DEEP, GOLD, left * (1 - smooth((h - 0.5f) * 2))); ripple(m, 0, foot + 0.08f * p, 0, 0, 1, 0, 2.7f * p, h * 1.5f, GOLD); ripple(m, 0, foot + 0.5f * p, 0, 0, 1, 0, 2.0f * p, h * 2.1f, WHITE); sparks(m, 0, foot + 0.2f * p, 0, 2.3f * p, h * 1.4f, 24, 5, WHITE, GOLD);
        for (int i = 0, n = m.some(26, 9); i < n; i++) { float a = i * 2.4f, v = 0.5f + rnd(i, 8), q = p * (0.6f + 1.7f * v * ease(h)); leaf(m, cos(a) * q, foot + p * (2.9f * v * h * (1 - 0.62f * h)), sin(a) * q, 0.075f * p, i + t * 0.3f, left); }
    }
}
