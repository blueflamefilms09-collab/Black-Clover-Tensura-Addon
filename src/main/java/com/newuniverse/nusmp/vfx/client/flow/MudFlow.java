package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Mud Magic: heavy, wet, slow. Globs that wobble and drip, a pit that heaves and blows bubbles, a spout that stands up and falls down again. */
final class MudFlow implements FlowTrio {
    private static final int DEEP = 0xFF24150B, BROWN = 0xFF8A5C32, WET = 0xFFF3DDBE, DUST = 0xFFB58E62, STONE = 0xFF3B332C, GREY = 0xFF9A8C7C;

    /** Wet mud at a place whose surface looks along n: brown, darker below, with the sky in it where it turns to you. */
    private static int wet(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float left) {
        float l = Math.max(1e-5f, len(nx, ny, nz)); nx /= l; ny /= l; nz /= l;
        float vx = m.eye(0) - x, vy = m.eye(1) - y, vz = m.eye(2) - z; l = Math.max(1e-5f, len(vx, vy, vz)); vx = vx / l + 0.36f; vy = vy / l + 0.86f; vz = vz / l + 0.36f; l = Math.max(1e-5f, len(vx, vy, vz));
        float s = Math.max(0, (nx * vx + ny * vy + nz * vz) / l); s *= s; s *= s; s *= s; s *= s;
        return alpha(blend(shade(DEEP, BROWN, nx, ny, nz), WET, 0.85f * s), left);
    }

    /** A lump of mud that wobbles, drawn out along v. */
    private static void glob(MagicMesh m, float x, float y, float z, float vx, float vy, float vz, float r, float out, float t, int seed, int sides, float left) {
        if (r < 0.015f || left < 0.04f) return;
        axes(vx, vy, vz); int n = m.some(sides, 5), rows = Math.max(4, n * 2 / 3);
        for (int k = 0; k <= rows; k++) for (int i = 0; i <= n; i++) {
            float a = PI * k / rows, b = TAU * (i % n) / n, c = -cos(a), s = sin(a), wob = 1 + 0.10f * sin(b * 2 + t * 0.7f + seed) * s + 0.09f * sin(a * 3 - t * 0.5f + b + seed * 2), u = cos(b) * s, w = sin(b) * s, f = c * (c < 0 ? 1 + out : 1 - 0.12f * out);
            float ox = F[0] * f + (F[3] * u + F[6] * w), oy = F[1] * f + (F[4] * u + F[7] * w), oz = F[2] * f + (F[5] * u + F[8] * w), px = x + ox * r * wob, py = y + oy * r * wob, pz = z + oz * r * wob;
            m.node(px, py, pz, 0.4f, 0.4f, wet(m, px, py, pz, ox, oy, oz, left));
        }
        m.net(MOON, false, n + 1);
    }

    /** A rope of mud through the first n points of X, Y, Z with the half widths W. */
    private static void rope(MagicMesh m, int n, int sides, float left) {
        float px = 0.31f, py = 0.2f, pz = 0.93f; sides = m.some(sides, 4);
        for (int i = 0; i < n; i++) {
            int a = Math.max(0, i - 1), b = Math.min(n - 1, i + 1); float dx = X[b] - X[a], dy = Y[b] - Y[a], dz = Z[b] - Z[a], l = Math.max(1e-5f, len(dx, dy, dz)); dx /= l; dy /= l; dz /= l;
            float k = px * dx + py * dy + pz * dz; px -= k * dx; py -= k * dy; pz -= k * dz; l = Math.max(1e-5f, len(px, py, pz)); px /= l; py /= l; pz /= l; float qx = dy * pz - dz * py, qy = dz * px - dx * pz, qz = dx * py - dy * px;
            for (int s = 0; s <= sides; s++) { float g = TAU * s / sides, c = cos(g), e = sin(g), nx = px * c + qx * e, ny = py * c + qy * e, nz = pz * c + qz * e, x = X[i] + nx * W[i], y = Y[i] + ny * W[i], z = Z[i] + nz * W[i]; m.node(x, y, z, 0.4f, 0.4f, wet(m, x, y, z, nx, ny, nz, left)); }
        }
        m.net(MOON, false, sides + 1);
    }

    /** A crown of mud: one torn sheet that leaps out in a ring round n, thick at its foot, with drops that come loose from its teeth. {@code e} 0..1. */
    private static void crown(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float reach, float high, float e, int teeth, int salt, float left) {
        if (e <= 0 || e >= 1 || left < 0.04f) return;
        axes(nx, ny, nz); float ax = F[0], ay = F[1], az = F[2], bx = F[3], by = F[4], bz = F[5], cx = F[6], cy = F[7], cz = F[8], g = ease(e * 1.5f), up = high * sin(PI * clamp(e * 1.05f + 0.04f)) * 1.5f, open = 0.35f + 0.65f * g; int cols = m.some(teeth * 4, teeth * 2), rows = 5;
        for (int side = 0; side < 2; side++) {
            for (int i = 0; i <= rows; i++) for (int k = 0; k <= cols; k++) {
                float f = i / (float) rows, a = TAU * (k % cols) / cols, tooth = 0.5f + 0.5f * cos(a * teeth), wild = 0.75f + 0.25f * sin(a * 3 + salt), h = up * wild * (0.45f + 0.75f * tooth * tooth) * (f - 0.22f * f * f), o = reach * open * (0.42f + 0.58f * (float) Math.pow(f, 1.4f)) * (0.9f + 0.1f * wild) * (1 - (side == 0 ? 0 : 0.10f * (1 - f))), c = cos(a), d = sin(a), s = side == 0 ? 1 : -1, tilt = 0.9f * f - 0.3f, wave = -0.6f * sin(a * teeth) * f;
                float ox = bx * c + cx * d, oy = by * c + cy * d, oz = bz * c + cz * d, qx = cx * c - bx * d, qy = cy * c - by * d, qz = cz * c - bz * d, px = x + ox * o + ax * h, py = y + oy * o + ay * h, pz = z + oz * o + az * h;
                m.node(px, py, pz, 0.4f, 0.4f, wet(m, px, py, pz, s * (ox - ax * tilt - qx * wave), s * (oy - ay * tilt - qy * wave) + 0.25f, s * (oz - az * tilt - qz * wave), left));
            }
            m.net(MOON, false, cols + 1);
        }
        for (int i = 0, n = m.some(teeth, teeth / 2); i < n; i++) { float a = i * TAU / n, c = cos(a), d = sin(a), k = clamp((e - 0.15f - 0.12f * rnd(i, salt)) / 0.8f), o = reach * (0.85f + 0.9f * k * (0.6f + rnd(i, salt + 1))), h = high * (0.75f + 2.0f * k - 3.1f * k * k); if (k <= 0 || k >= 1) continue; glob(m, x + (bx * c + cx * d) * o + ax * h, y + (by * c + cy * d) * o + ay * h, z + (bz * c + cz * d) * o + az * h, bx * c + cx * d + ax * (2 - 6 * k), by * c + cy * d + ay * (2 - 6 * k), bz * c + cz * d + az * (2 - 6 * k), reach * (0.05f + 0.05f * rnd(i, salt + 2)) * (1 - 0.5f * k), 0.9f, i, i, 6, left); }
    }

    /** Mud Ball: a heavy glob on a low arc that drips all the way, and a splash that covers what it hits. */
    @Override public void cast(MagicMesh m, float t, float dur, float L, float p, int kind) {
        float arrive = 0.6f * dur, go = clamp(t / arrive), h = clamp((t - arrive) / (dur - arrive)), left = 1 - smooth((h - 0.65f) / 0.35f), rise = 0.07f * L, x = L * go, y = 4 * rise * go * (1 - go), vy = 4 * rise * (1 - 2 * go) / L; if (left <= 0) return;
        for (int i = 0, n = m.some(13, 6); i < n; i++) { float f = (i + 0.5f) / n, born = arrive * f, a = t - born; if (a < 0 || f > go) continue; float dy = 4 * rise * f * (1 - f) - 0.028f * a * a, s = p * (0.05f + 0.06f * rnd(i, 1)); if (a < 12) glob(m, L * f + 0.12f * a * p * 0.3f, dy, (rnd(i, 2) - 0.5f) * 0.35f * p, 0.4f, -0.05f - 0.056f * a, 0, s * (1 - a / 14), 0.9f, t, i, 6, 1); }
        if (h <= 0) {
            float s = 0.36f * p * smooth(t / 3); glob(m, x, y, 0, 1, vy, 0, s, 0.55f, t, 1, 18, 1);
            for (int k = 0; k < 3; k++) { for (int i = 0; i < 7; i++) { float f = i / 6f, b = go - (0.5f + 2.2f * f) * p / L; b = Math.max(0, b); X[i] = L * b; Y[i] = 4 * rise * b * (1 - b) + (cos(k * 2.1f + t * 0.3f) * 0.18f - 0.10f * f) * p; Z[i] = sin(k * 2.1f + t * 0.3f) * 0.18f * p; W[i] = 0.075f * p * (1 - f) * (1 + 0.5f * sin(f * 9 + t + k)) + 0.004f; } if (go > 0.12f) rope(m, 7, 6, 1); }
        } else {
            float g = ease(h * 3); glob(m, L - 0.05f * p, -0.5f * p * h * h, 0, 1, 0, 0, 0.52f * p * g * (1 - 0.5f * smooth(h)), -0.55f, t, 1, 16, left);
            crown(m, L, 0, 0, -1, 0.25f, 0, 1.15f * p, 0.65f * p, h, 11, 3, left);
            for (int i = 0, n = m.some(12, 5); i < n; i++) { float a = i * 2.4f, d = p * (0.6f + 1.1f * rnd(i, 4)) * ease(h); glob(m, L - 0.7f * d * rnd(i, 5), sin(a) * d - 1.3f * p * h * h, cos(a) * d, cos(a), sin(a) - h * 2, 0.3f, p * 0.07f * (1 - h), 0.8f, t, i, 6, left); }
            for (int i = 0; i < 5; i++) m.sprite(CLOUD, false, L, (i - 2) * 0.25f * p, (rnd(i, 1) - 0.5f) * p, p * (0.4f + 0.5f * h), i, alpha(DUST, 0.35f * (1 - h)));
        }
    }

    /** Mud Pit: the ground gives way. A bowl of mud that turns slowly, swells, blows bubbles, and pulls stones and clods under. */
    @Override public void zone(MagicMesh m, float t, float dur, float r) {
        float in = ease(t / 10), left = 1 - smooth((t - dur + 11) / 10), s = 0.45f + 0.13f * r, live = in * left; if (left <= 0) return;
        int n = Math.max(14, m.some(40, 16)), rows = m.some(100, 20) < 45 ? 7 : 13;
        for (int k = 0; k <= rows; k++) for (int i = 0; i <= n; i++) {
            float f = k / (float) rows, a = TAU * (i % n) / n, edge = 1 + 0.07f * sin(a * 3 + 1) + 0.05f * sin(a * 7), q = r * 1.05f * f * edge * in, x = cos(a) * q, z = sin(a) * q; m.node(x, Math.max(0.02f, height(f, a, t, s) * left + 0.03f), z, 0.4f, 0.4f, ground(m, x, z, f, a, t, r, s));
        }
        m.net(MOON, false, n + 1);
        for (int i = 0, b = m.some(6, 4); i < b; i++) {        // bubbles: swell, hang, burst
            float life = 26 + 14 * rnd(i, 1), at = t + life * rnd(i, 2), f = at % life / life; int turn = (int) (at / life) * 9 + i; float a = rnd(turn, 3) * TAU, q = r * 0.82f * (float) Math.sqrt(rnd(turn, 4)), x = cos(a) * q, z = sin(a) * q, big = s * (0.20f + 0.22f * rnd(turn, 5));
            if (f < 0.72f) glob(m, x, 0.05f - big * 0.35f * (1 - f), z, 0, 1, 0, big * smooth(f / 0.6f) * live * 1.05f, -0.2f, t * 0.5f, i, 11, 1);
            else { float g = (f - 0.72f) / 0.28f; crown(m, x, 0.05f, z, 0, 1, 0, big * 1.3f, big * 1.5f, g, 5, turn, live); }
        }
        for (int i = 0, b = m.some(10, 5); i < b; i++) { float f = frac(t * 0.008f + i * 0.618f), a = i * 2.4f - t * 0.012f - f * 1.5f, q = r * (0.95f - 0.7f * f), g = smooth(f * 6) * (1 - smooth((f - 0.75f) / 0.25f)) * live; stone(m, cos(a) * q, s * (0.12f - 0.28f * f), sin(a) * q, s * (0.13f + 0.09f * rnd(i, 7)) * g, i + 0.4f * f, 0.5f + f, STONE, GREY); }
        for (int i = 0, b = m.some(8, 4); i < b; i++) { float a = i * TAU / b + 0.3f, g = 0.5f + 0.5f * sin(t * 0.15f + i * 1.9f), q = r * 0.98f; for (int j = 0; j < 6; j++) { float f = j / 5f; X[j] = cos(a) * (q - 0.55f * s * f * g); Y[j] = s * (0.05f + (1.0f + 0.5f * rnd(i, 8)) * g * (f - 0.45f * f * f) * 1.6f) * live; Z[j] = sin(a) * (q - 0.55f * s * f * g); W[j] = s * (0.17f - 0.12f * f) * live; } rope(m, 6, 7, 1); }
    }
    private static float height(float f, float a, float t, float s) { float b = a + 2.2f * (1 - f) + t * 0.03f; return s * ((f > 0.8f ? 0.30f * sin(PI * (f - 0.8f) / 0.2f) * (0.8f + 0.3f * sin(a * 5 + 2)) : 0) + 0.10f * (1 - f * f) * (1 + sin(b * 3 + f * 9 - t * 0.12f)) + 0.05f * f * sin(a * 6 - t * 0.09f + f * 7)) * (f > 0.99f ? 0 : 1); }

    /** The colour of the pit at a place, from the slope of its surface. */
    private static int ground(MagicMesh m, float x, float z, float f, float a, float t, float r, float s) {
        float d = 0.03f, g = 0.06f, q = Math.max(0.05f, r * 1.05f * f), out = -(height(Math.min(1, f + d), a, t, s) - height(Math.max(0, f - d), a, t, s)) / (2 * d * r * 1.05f) * 1.4f, round = -(height(f, a + g, t, s) - height(f, a - g, t, s)) / (2 * g * q) * 1.4f, c = cos(a), e = sin(a);
        return wet(m, x, 0.1f, z, c * out - e * round, 1, e * out + c * round, 1);
    }

    /** Mud Eruption: a thick spout breaks out of the ground, stands, opens at the top like a flower and comes down as clods. */
    @Override public void burst(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), up = ease(e * 3), sink = smooth((e - 0.5f) / 0.5f), left = 1 - smooth((e - 0.78f) / 0.22f), foot = -0.95f * p, high = 2.7f * p * up * (1 - 0.85f * sink);
        for (int i = 0, n = m.some(12, 5); i < n; i++) { float a = i * 2.4f, q = p * (0.4f + 1.5f * ease(e)) * (0.7f + 0.4f * rnd(i, 1)); m.sprite(CLOUD, false, cos(a) * q, foot + 0.35f * p, sin(a) * q, p * (0.4f + 0.45f * e), a, alpha(DUST, 0.42f * smooth(e * 8) * left)); }
        for (int j = 0; j < 9; j++) { float f = j / 8f, w = 0.10f * p * sin(f * 5 + t * 0.35f) * f; X[j] = w; Y[j] = foot + high * f; Z[j] = 0.10f * p * cos(f * 4 + t * 0.3f) * f; W[j] = p * (0.55f - 0.36f * smooth(f * 1.5f) + 0.10f * smooth((f - 0.7f) / 0.3f)) * (0.35f + 0.65f * up) * (1 - 0.35f * sink) * (1 + 0.09f * sin(j * 2 - t * 0.6f)); } W[8] = 0.02f; float tx = X[7], ty = Y[7], tz = Z[7]; if (high > 0.1f * p) rope(m, 9, 12, left);
        crown(m, tx, ty, tz, 0, 1, 0, 1.05f * p, 0.62f * p, (e - 0.14f) / 0.66f, 9, 7, left); crown(m, 0, foot, 0, 0, 1, 0, 1.35f * p, 0.85f * p, e * 1.35f, 12, 11, left);
        for (int i = 0, n = m.some(18, 8); i < n; i++) { float a = i * 2.4f, v = 0.6f + 0.8f * rnd(i, 2), d = 1.6f * p * v * e, y = foot + p * (3.9f * v * e - 4.6f * e * e); if (y < foot) continue; if (i % 3 == 0) stone(m, cos(a) * d, y, sin(a) * d, p * 0.10f * left, t * 0.2f + i, i, STONE, GREY); else glob(m, cos(a) * d, y, sin(a) * d, cos(a), 2.4f * v - 5.6f * e, sin(a), p * (0.07f + 0.05f * rnd(i, 3)) * left, 0.5f, t, i, 7, 1); }
        ripple(m, 0, foot + 0.05f * p, 0, 0, 1, 0, 2.5f * p, e * 1.8f, DUST);
    }
}
