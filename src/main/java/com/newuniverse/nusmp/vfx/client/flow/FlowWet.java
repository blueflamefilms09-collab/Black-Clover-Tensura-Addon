package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Thick wet things, for Mud and Blood Magic: globs, ropes and crowns with a shine on them. {@link #dye} first. Render thread only. */
public final class FlowWet {
    private FlowWet() {}

    private static int low, high, shine;
    public static void dye(int dark, int light, int gloss) { low = dark; high = light; shine = gloss; }

    /** The colour of the liquid at a place whose surface looks along n: darker below, with the sky in it where it turns to you. */
    public static int wet(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float left) {
        float l = Math.max(1e-5f, len(nx, ny, nz)); nx /= l; ny /= l; nz /= l;
        float vx = m.eye(0) - x, vy = m.eye(1) - y, vz = m.eye(2) - z; l = Math.max(1e-5f, len(vx, vy, vz)); vx = vx / l + 0.36f; vy = vy / l + 0.86f; vz = vz / l + 0.36f; l = Math.max(1e-5f, len(vx, vy, vz));
        float s = Math.max(0, (nx * vx + ny * vy + nz * vz) / l); s *= s; s *= s; s *= s; s *= s;
        return alpha(blend(shade(low, high, nx, ny, nz), shine, 0.85f * s), left);
    }

    /** A lump of it that wobbles, drawn out along v. */
    public static void glob(MagicMesh m, float x, float y, float z, float vx, float vy, float vz, float r, float out, float t, int seed, int sides, float left) {
        if (r < 0.015f || left < 0.04f) return;
        axes(vx, vy, vz); int n = m.some(sides, 5), rows = Math.max(4, n * 2 / 3);
        for (int k = 0; k <= rows; k++) for (int i = 0; i <= n; i++) {
            float a = PI * k / rows, b = TAU * (i % n) / n, c = -cos(a), s = sin(a), wob = 1 + 0.10f * sin(b * 2 + t * 0.7f + seed) * s + 0.09f * sin(a * 3 - t * 0.5f + b + seed * 2), u = cos(b) * s, w = sin(b) * s, f = c * (c < 0 ? 1 + out : 1 - 0.12f * out);
            float ox = F[0] * f + (F[3] * u + F[6] * w), oy = F[1] * f + (F[4] * u + F[7] * w), oz = F[2] * f + (F[5] * u + F[8] * w), px = x + ox * r * wob, py = y + oy * r * wob, pz = z + oz * r * wob;
            m.node(px, py, pz, 0.4f, 0.4f, wet(m, px, py, pz, ox, oy, oz, left));
        }
        m.net(MOON, false, n + 1);
    }

    /** A rope of it through the first n points of X, Y, Z with the half widths W. */
    public static void rope(MagicMesh m, int n, int sides, float left) {
        float px = 0.31f, py = 0.2f, pz = 0.93f; sides = m.some(sides, 4);
        for (int i = 0; i < n; i++) {
            int a = Math.max(0, i - 1), b = Math.min(n - 1, i + 1); float dx = X[b] - X[a], dy = Y[b] - Y[a], dz = Z[b] - Z[a], l = Math.max(1e-5f, len(dx, dy, dz)); dx /= l; dy /= l; dz /= l;
            float k = px * dx + py * dy + pz * dz; px -= k * dx; py -= k * dy; pz -= k * dz; l = Math.max(1e-5f, len(px, py, pz)); px /= l; py /= l; pz /= l; float qx = dy * pz - dz * py, qy = dz * px - dx * pz, qz = dx * py - dy * px;
            for (int s = 0; s <= sides; s++) { float g = TAU * s / sides, c = cos(g), e = sin(g), nx = px * c + qx * e, ny = py * c + qy * e, nz = pz * c + qz * e, x = X[i] + nx * W[i], y = Y[i] + ny * W[i], z = Z[i] + nz * W[i]; m.node(x, y, z, 0.4f, 0.4f, wet(m, x, y, z, nx, ny, nz, left)); }
        }
        m.net(MOON, false, sides + 1);
    }

    /** A crown of it: one torn sheet that leaps out in a ring round n, thick at its foot, with drops that come loose from its teeth. {@code e} 0..1. */
    public static void crown(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float reach, float high, float e, int teeth, int salt, float left) {
        if (e <= 0 || e >= 1 || left < 0.04f) return;
        x += 0.04f * reach * nx; y += 0.04f * reach * ny; z += 0.04f * reach * nz;           // when it lies down again it lies on the ground, not in it
        axes(nx, ny, nz); float ax = F[0], ay = F[1], az = F[2], bx = F[3], by = F[4], bz = F[5], cx = F[6], cy = F[7], cz = F[8], g = ease(e * 1.5f), up = high * sin(PI * clamp(e * 1.05f + 0.04f)) * 1.5f, open = 0.35f + 0.65f * g, flat = 0.05f * reach * (1 - clamp(up / high)); int cols = m.some(teeth * 4, teeth * 2), rows = 5;
        for (int side = 0; side < 2; side++) {                                                 // lying flat, the two skins keep a gap ({@code flat}) or they tear each other
            for (int i = 0; i <= rows; i++) for (int k = 0; k <= cols; k++) {
                float f = i / (float) rows, a = TAU * (k % cols) / cols, tooth = 0.5f + 0.5f * cos(a * teeth), wild = 0.75f + 0.25f * sin(a * 3 + salt), h = up * wild * (0.45f + 0.75f * tooth * tooth) * (f - 0.22f * f * f) + side * flat, o = reach * open * (0.42f + 0.58f * (float) Math.pow(f, 1.4f)) * (0.9f + 0.1f * wild) * (1 - (side == 0 ? 0 : 0.10f * (1 - f))), c = cos(a), d = sin(a), s = side == 0 ? 1 : -1, tilt = 0.9f * f - 0.3f, wave = -0.6f * sin(a * teeth) * f;
                float ox = bx * c + cx * d, oy = by * c + cy * d, oz = bz * c + cz * d, qx = cx * c - bx * d, qy = cy * c - by * d, qz = cz * c - bz * d, px = x + ox * o + ax * h, py = y + oy * o + ay * h, pz = z + oz * o + az * h;
                m.node(px, py, pz, 0.4f, 0.4f, wet(m, px, py, pz, s * (ox - ax * tilt - qx * wave), s * (oy - ay * tilt - qy * wave) + 0.25f, s * (oz - az * tilt - qz * wave), left));
            }
            m.net(MOON, false, cols + 1);
        }
        for (int i = 0, n = m.some(teeth, teeth / 2); i < n; i++) { float a = i * TAU / n, c = cos(a), d = sin(a), k = clamp((e - 0.15f - 0.12f * rnd(i, salt)) / 0.8f), o = reach * (0.85f + 0.9f * k * (0.6f + rnd(i, salt + 1))), h = high * (0.75f + 2.0f * k - 3.1f * k * k); if (k <= 0 || k >= 1) continue; glob(m, x + (bx * c + cx * d) * o + ax * h, y + (by * c + cy * d) * o + ay * h, z + (bz * c + cz * d) * o + az * h, bx * c + cx * d + ax * (2 - 6 * k), by * c + cy * d + ay * (2 - 6 * k), bz * c + cz * d + az * (2 - 6 * k), reach * (0.05f + 0.05f * rnd(i, salt + 2)) * (1 - 0.5f * k), 0.9f, i, i, 6, left); }
    }
}
