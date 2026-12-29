package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.SolidSpells;
import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Chain Magic after the anime (docs/owner/grimoires/CHAIN_STUDY.md): metal first, light second. Slack chain hangs and curls, a caught one snaps straight, and its end says which spell it is. */
final class ChainFlow implements FlowTrio {
    private static final int DARK = 0xFF1B1E27, STEEL = 0xFF8A93A6, SHINE = 0xFFFFFFFF, GLOW = 0xFFB4C8FF, IRON = 0xFF14161D, GREY = 0xFF5A6070, SMOKY = 0xFF8D93A3;
    /** What hangs at the end. */
    static final int BLADE = 0, VIPER = SolidSpells.CHAIN_VIPER, BALL = SolidSpells.CHAIN_BALL, DART = SolidSpells.CHAIN_DART;

    @Override public void cast(MagicMesh m, float t, float dur, float L, float p, int kind) {
        int many = kind == VIPER ? 2 : kind == BLADE && p > 0.95f ? 3 : 1;                 // the viper strikes from five sides, a volley of kunai is five chains
        float arrive = 0.6f * dur, go = clamp(t / arrive); go = go * (1.6f - 0.6f * go);
        float left = 1 - smooth((t - dur * 0.84f) / (dur * 0.16f)), h = t - arrive, taut = smooth(h / (0.12f * dur)), size = (kind == BALL ? 1.25f : kind == DART ? 1.7f : kind == VIPER ? 1.35f : many == 3 ? 1.3f : 1.5f) * p;
        if (left <= 0) return;
        float reach = Math.max(0.4f, L - (kind == BALL ? 1.1f : kind == DART ? 0.7f : 0.35f) * p);                  // what hangs at the end stops at the target, not behind it
        m.light(0, 0, 0, 0.5f * p * clamp(1 - t / 6), GLOW, 0.8f);
        for (int c = 0; c < many; c++) {
            float a = TAU * c / many + 0.6f, late = clamp(go * 1.12f - 0.05f * c), wide = (kind == VIPER ? 1.15f : kind == BALL ? 0.25f : kind == DART ? 0.75f : 0.38f) * p * (1 - (kind == VIPER ? 0.35f : 0.85f) * taut), n = 30;
            if (late <= 0.03f) continue;
            for (int i = 0; i <= n; i++) {
                float f = late * i / n, env = sin(PI * clamp(f * (kind == VIPER ? 0.94f : 1))), w = kind == DART ? 7f : kind == VIPER ? 6.2f : 5f, s = f * w - t * 0.35f + a, u, v;
                if (kind == VIPER || kind == DART) { u = sin(s) * wide * env; v = cos(s * 0.8f + a) * wide * 0.55f * env + (kind == DART ? 0.25f * p * env : 0); }
                else { float g = a + f * 7 - t * 0.12f; u = cos(g) * wide * env; v = sin(g) * wide * env - (kind == BALL ? 0.55f * p * env * (1 - taut) : 0); }
                float ring = h > 0 ? 0.05f * p * sin(i * 1.9f + t * 3.3f) * clamp(1 - h / 7) * env : 0;
                X[i] = reach * f; Y[i] = v + ring; Z[i] = u;
            }
            float ex = X[(int) n], ey = Y[(int) n], ez = Z[(int) n], dx = ex - X[(int) n - 2], dy = ey - Y[(int) n - 2], dz = ez - Z[(int) n - 2], l = Math.max(1e-4f, len(dx, dy, dz)); dx /= l; dy /= l; dz /= l;
            chain(m, (int) n + 1, size, many > 2 ? 28 : 34, kind == BALL ? IRON : DARK, kind == DART ? 0xFFC9D0DE : kind == BALL ? GREY : STEEL, SHINE, frac(t * 0.07f + c * 0.3f), h > 0 ? 0.35f * clamp(1 - h / 5) : 0, left);
            switch (kind) {
                case VIPER -> snake(m, ex, ey, ez, dx, dy, dz, 0.42f * p, 0.25f + 0.75f * (h < 0 ? smooth(late * 1.4f - 0.4f) : 1 - smooth(h / 2.5f)), left, t);
                case BALL -> ball(m, ex + dx * 0.55f * p, ey + dy * 0.55f * p, ez, 0.62f * p, t * 0.12f, left);
                case DART -> { point3(m, ex, ey, ez, dx * 0.95f * p, dy * 0.95f * p, dz * 0.95f * p, 0.17f * p, 0.10f * p, 0.38f, 1, 6, t * 0.3f, DARK, 0xFFE8EDF6, left); link(m, ex, ey, ez, dx, dy, dz, true, size, DARK, STEEL, SHINE, 0, left); }
                default -> point3(m, ex - dx * 0.05f * p, ey, ez, dx * 0.72f * p, dy * 0.72f * p, dz * 0.72f * p, 0.13f * p, 0.035f * p, 0.30f, 0.32f, 4, 0, DARK, 0xFFE4EAF5, left);
            }
            if (h < 0) m.streak(SOFT, true, ex - dx * 1.5f * p, ey - dy * 1.5f * p, ez - dz * 1.5f * p, dx * 1.5f * p, dy * 1.5f * p, dz * 1.5f * p, 0.10f * p, alpha(GLOW, 0), alpha(GLOW, 0.25f));
        }
        if (h > 0) {
            float e = clamp(h / (0.4f * dur)), big = kind == BALL ? 2.1f : 1;
            sparks(m, L, 0, 0, 1.15f * p * big, e, kind == BALL ? 26 : 16, 5, 0xFFFFF1C8, 0xFFFFA040);
            m.light(L, 0, 0, 0.9f * p * big * (1 - e), 0xFFFFE2B0, 1 - e);
            dust(m, L, 0, 0, 0.8f * p * big, e, kind == BALL ? 12 : 6, 9);
        }
    }

    /** Grey dust thrown up. */
    private static void dust(MagicMesh m, float x, float y, float z, float r, float e, int many, int salt) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, n = m.some(many, 3); i < n; i++) { float a = i * 2.4f + rnd(i, salt), d = r * (0.3f + 0.9f * rnd(i, salt + 1)) * ease(e); m.sprite(CLOUD, false, x + cos(a) * d, y + (rnd(i, salt + 2) - 0.3f) * r * ease(e), z + sin(a) * d, r * (0.25f + 0.4f * e), a + e, alpha(i % 2 == 0 ? SMOKY : GREY, 0.55f * (1 - e) * smooth(e * 6))); }
    }

    /** A snake's head forged of steel: skull, jaw that opens, fangs, eyes that glow. */
    private static void snake(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float s, float open, float left, float t) {
        axes(dx, dy, dz);
        float ux = F[6], uy = F[7], uz = F[8]; if (uy < 0) { ux = -ux; uy = -uy; uz = -uz; }
        float sx = dy * uz - dz * uy, sy = dz * ux - dx * uz, sz = dx * uy - dy * ux;
        for (int j = 0; j < 2; j++) {                                               // 0 skull, 1 jaw
            float g = (j == 0 ? 0.30f : -0.62f) * open, c = cos(g), e = sin(g), fx = dx * c + ux * e, fy = dy * c + uy * e, fz = dz * c + uz * e, wx = ux * c - dx * e, wy = uy * c - dy * e, wz = uz * c - dz * e;
            wedge(m, x, y, z, fx, fy, fz, sx, sy, sz, wx, wy, wz, s, j == 0 ? 0.46f : 0.36f, j == 0 ? 0.02f : -0.20f, j == 0 ? 0.36f : -0.02f, left);
            for (int k = -1; k <= 1; k += 2) {
                float b = 0.13f * k, f = 0.86f, q = j == 0 ? -0.30f : 0.20f;
                thorn(m, x + (fx * f + sx * b) * s, y + (fy * f + sy * b) * s, z + (fz * f + sz * b) * s, wx * q * s, wy * q * s, wz * q * s, 0.045f * s, 0xFFB8B0A0, 0xFFFFFFFF);
                if (j == 0) { float a = 0.42f, v = 0.30f, w = 0.27f * k, X0 = x + (fx * a + sx * w + wx * v) * s, Y0 = y + (fy * a + sy * w + wy * v) * s, Z0 = z + (fz * a + sz * w + wz * v) * s; m.sprite(SOFT, true, X0, Y0, Z0, 0.22f * s, 0, alpha(0xFFFF3020, 0.8f * left)); m.sprite(SPARK, true, X0, Y0, Z0, 0.16f * s, 0.8f, alpha(0xFFFFD0A0, left)); }
            }
        }
    }

    /** A jaw: a block that narrows to the front. */
    private static void wedge(MagicMesh m, float x, float y, float z, float fx, float fy, float fz, float sx, float sy, float sz, float ux, float uy, float uz, float s, float wide, float low, float high, float left) {
        for (int f = 0; f < 6; f++) {
            float nx, ny, nz; if (f < 2) { float g = f == 0 ? 1 : -1; nx = ux * g + fx * 0.3f; ny = uy * g + fy * 0.3f; nz = uz * g + fz * 0.3f; } else if (f < 4) { float g = f == 2 ? 1 : -1; nx = sx * g + fx * 0.3f; ny = sy * g; nz = sz * g + fz * 0.3f; } else { float g = f == 4 ? 1 : -1; nx = fx * g; ny = fy * g; nz = fz * g; }
            int col = alpha(shade(DARK, STEEL, nx, ny, nz), left);
            for (int k = 0; k < 4; k++) {
                int a = k & 1, b = k >> 1, along = f < 4 ? a : f == 4 ? 1 : 0, side = f < 2 ? b * 2 - 1 : f == 2 ? 1 : f == 3 ? -1 : a * 2 - 1, up = f == 0 ? 1 : f == 1 ? 0 : b;
                float q = along == 0 ? -0.05f : 1, w = side * wide * (along == 0 ? 0.9f : 0.42f), v = mix(low, high, up) * (along == 0 ? 1 : 0.62f);
                m.node(x + (fx * q + sx * w + ux * v) * s, y + (fy * q + sy * w + uy * v) * s, z + (fz * q + sz * w + uz * v) * s, 0.4f, 0.4f, col);
            }
            m.net(MOON, false, 2);
        }
    }

    /** The iron ball: round, dark, studded. */
    private static void ball(MagicMesh m, float x, float y, float z, float r, float spin, float left) {
        m.lamp(0.36f, 0.86f, 0.36f, 0.1f, alpha(IRON, left));
        m.orb(MOON, false, x, y, z, r, 0, alpha(GREY, left), LAMP, 18);
        for (int i = 0; i < 12; i++) { float a = way(i, 12, 0), b = way(i, 12, 1), c = way(i, 12, 2), e = cos(spin), d = sin(spin), nx = a * e + c * d, nz = -a * d + c * e; if (nx * (m.eye(0) - x) + b * (m.eye(1) - y) + nz * (m.eye(2) - z) < -0.3f * r) continue; point3(m, x + nx * r * 0.9f, y + b * r * 0.9f, z + nz * r * 0.9f, nx * r * 0.36f, b * r * 0.36f, nz * r * 0.36f, 0.16f * r, 0.17f * r, 0.1f, 1, 4, 0, IRON, STEEL, left); }
    }

    /** A cage: chains shoot out of the ground along the rim, arch over and hook into an iron ring over the middle; a heavy chain crawls round the foot. */
    @Override public void zone(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 9) / 9), top = Math.min(1.05f * r + 0.6f, 5.5f), s = r / 2.1f; if (left <= 0) return;
        m.sign(SOFT, false, 0, 0.03f, 0, 0, 1, 0, r * 1.35f, 0, alpha(0xFF10121A, 0.55f * smooth(t / 8) * left));
        int feet = 6;
        for (int c = 0; c < feet; c++) {
            float a = TAU * c / feet + 0.3f, go = ease((t - 1 - c * 0.7f) / 8), lock = t - 9.5f - c * 0.7f, slack = lock < 0 ? 0.4f : 0.08f * sin(t * 0.2f + c); if (go < 0.04f) continue;
            for (int i = 0; i <= 18; i++) { float f = go * i / 18f, q = r * cos(f * PI * 0.47f), y = top * sin(f * PI * 0.5f), w = a + slack * sin(f * PI) + (lock < 0 ? 0.2f * sin(f * 9 - t) * (1 - f) : 0); X[i] = cos(w) * q; Y[i] = y; Z[i] = sin(w) * q; }
            float hx = X[18], hy = Y[18], hz = Z[18], dx = hx - X[16], dy = hy - Y[16], dz = hz - Z[16], l = Math.max(1e-4f, len(dx, dy, dz));
            chain(m, 19, 1.35f * s, 15, DARK, STEEL, SHINE, frac(t * 0.03f + c * 0.17f) * 1.4f, lock > 0 ? 0.6f * clamp(1 - lock / 6) : 0, left);
            if (lock < 1) point3(m, hx, hy, hz, dx / l * 0.7f * s, dy / l * 0.7f * s, dz / l * 0.7f * s, 0.14f * s, 0.03f * s, 0.3f, 0.35f, 4, 0, DARK, 0xFFE4EAF5, left);
            float e = clamp((t - 1 - c * 0.7f) / 12); dust(m, cos(a) * r, 0.1f, sin(a) * r, 0.45f * s, e, 4, 20 + c);
            for (int k = 0; k < 3; k++) { float b = a + (k - 1) * 0.10f; stone(m, cos(b) * r * 1.02f, 0.06f, sin(b) * r * 1.02f, 0.10f * s * smooth(t - 1 - c) * left, b * 3, 0.5f, 0xFF3A3630, 0xFF9A9080); }
        }
        float on = smooth((t - 7) / 4) * left;
        for (int k = 0; k < 10 && on > 0.03f; k++) { float a = TAU * k / 10 + t * 0.02f, q = 0.34f * s; link(m, cos(a) * q, top, sin(a) * q, -sin(a), 0, cos(a), k % 2 == 0, 0.95f * s, DARK, STEEL, SHINE, 0.2f, on); }
        int n = 30; for (int k = 0; k < n * ease(t / 10); k++) { float a = TAU * k / n - t * 0.008f, q = r * 1.06f; link(m, cos(a) * q, 0.12f * s, sin(a) * q, -sin(a), 0, cos(a), k % 2 == 0, TAU * q / n / 0.215f, DARK, GREY, STEEL, 0.6f * clamp(1 - Math.abs(frac(k / (float) n - t * 0.02f) - 0.5f) * 9), left); }
        for (int i = 0, k = m.some(14, 5); i < k; i++) { float f = frac(t * 0.02f + rnd(i, 1)), a = i * 2.4f, q = r * (0.2f + 0.75f * rnd(i, 2)); m.sprite(SPARK, true, cos(a) * q, 0.1f + top * 0.7f * f, sin(a) * q, 0.07f, a, alpha(GLOW, 0.8f * left * sin(PI * f))); }
    }

    /** Chains tear out of the target in all directions, snap straight, then whip back round it. */
    @Override public void burst(MagicMesh m, float t, float dur, float p) {
        float out = ease(t / (0.28f * dur)) * (1 - 0.8f * smooth((t - 0.55f * dur) / (0.25f * dur))), left = 1 - smooth((t - 0.82f * dur) / (0.18f * dur)); if (left <= 0) return;
        float e = clamp(t / (0.5f * dur)); int arms = 7;
        m.light(0, 0, 0, 1.4f * p * (1 - e), GLOW, 1 - e);
        sparks(m, 0, 0, 0, 2.1f * p, e, 24, 41, 0xFFFFFFFF, GLOW); dust(m, 0, -0.1f * p, 0, 1.2f * p, clamp(t / (0.7f * dur)), 9, 60);
        for (int c = 0; c < arms; c++) {
            float a = TAU * c / arms + 0.4f, lift = 0.15f + 0.65f * rnd(c, 3) - (c % 3 == 0 ? 0.25f : 0), q = (2.1f + 0.7f * rnd(c, 4)) * p * out, slack = smooth((t - 0.5f * dur) / (0.2f * dur)); if (q < 0.1f) continue;
            for (int i = 0; i <= 12; i++) { float f = i / 12f, w = a + (0.25f * sin(f * 5 + t * 0.5f + c) * (1 - out) + 1.6f * slack * f); X[i] = cos(w) * q * f; Y[i] = lift * q * f + 0.12f * p * sin(f * 6 - t * 0.7f + c) * f * (1.1f - out) - 0.5f * p * slack * f * f; Z[i] = sin(w) * q * f; }
            float ex = X[12], ey = Y[12], ez = Z[12], dx = ex - X[11], dy = ey - Y[11], dz = ez - Z[11], l = Math.max(1e-4f, len(dx, dy, dz));
            chain(m, 13, 1.25f * p, 11, DARK, STEEL, SHINE, frac(t * 0.09f + c * 0.2f), 0.4f * (1 - e), left);
            point3(m, ex, ey, ez, dx / l * 0.62f * p, dy / l * 0.62f * p, dz / l * 0.62f * p, 0.12f * p, 0.03f * p, 0.3f, 0.32f, 4, 0, DARK, 0xFFE4EAF5, left);
        }
        float bind = smooth((t - 0.45f * dur) / (0.2f * dur)) * left;                     // two loops snap shut round it
        for (int o = 0; o < 2 && bind > 0.03f; o++) for (int k = 0; k < 12; k++) { float a = TAU * k / 12 + t * 0.03f * (o == 0 ? 1 : -1), q = p * mix(1.1f, 0.52f, bind); link(m, cos(a) * q, (o == 0 ? 0.25f : -0.25f) * p + 0.08f * p * sin(a), sin(a) * q, -sin(a), 0, cos(a), k % 2 == 0, TAU * q / 12 / 0.215f, DARK, STEEL, SHINE, 0.5f * (1 - bind), bind); }
    }
}
