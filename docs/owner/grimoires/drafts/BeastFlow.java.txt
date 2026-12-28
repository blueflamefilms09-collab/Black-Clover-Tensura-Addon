package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Beast Magic: he becomes the beast. Its spirit, burning orange and half see-through with drawn lines, grows over his own body: a head over his head, a bear's paws over his arms; and every blow is a slash as large as a house. */
final class BeastFlow implements FlowTrio {
    private static final int EDGE = 0xFF8E1E08, BODY = 0xFFF2701A, HOT = 0xFFFFD24A, CORE = 0xFFFFF6C4, DARK = 0xFF3A0B04, FANG = 0xFFFFF7E2, HORN = 0xFFB9875A;
    /** The skull from the nose to the nape: along, half width, top, bottom, in heads. */
    private static final float[] SKULL = {0.64f, 0.05f, 0.03f, -0.05f, 0.60f, 0.12f, 0.08f, -0.08f, 0.44f, 0.14f, 0.11f, -0.09f, 0.26f, 0.16f, 0.17f, -0.08f, 0.13f, 0.25f, 0.30f, -0.08f, -0.06f, 0.33f, 0.39f, -0.13f, -0.28f, 0.31f, 0.37f, -0.22f, -0.52f, 0.20f, 0.25f, -0.18f};
    /** The lower jaw from its hinge to the chin: along, half width, top, bottom. */
    private static final float[] JAW = {-0.10f, 0.22f, 0.02f, -0.14f, 0.10f, 0.19f, 0.02f, -0.12f, 0.32f, 0.13f, 0.01f, -0.09f, 0.50f, 0.11f, 0.02f, -0.08f, 0.58f, 0.04f, 0.00f, -0.05f};

    /** Where the beast stands, how large it is and which way it looks: forward f, up u, to its left w. */
    private static float ox, oy, oz, size, fx, fy, fz, ux, uy, uz, wx, wy, wz;
    private static float px, py, pz, qx, qy, qz;

    private static void stand(float x, float y, float z, float s, float dx, float dy, float dz, float roll) {
        float l = Math.max(1e-5f, len(dx, dy, dz)); ox = x; oy = y; oz = z; size = s; fx = dx / l; fy = dy / l; fz = dz / l;
        float ax = Math.abs(fy) > 0.95f ? 1 : 0, ay = Math.abs(fy) > 0.95f ? 0 : 1, k = ax * fx + ay * fy; float hx = ax - k * fx, hy = ay - k * fy, hz = -k * fz; l = Math.max(1e-5f, len(hx, hy, hz)); hx /= l; hy /= l; hz /= l;
        float vx = fy * hz - fz * hy, vy = fz * hx - fx * hz, vz = fx * hy - fy * hx, c = cos(roll), n = sin(roll); ux = hx * c + vx * n; uy = hy * c + vy * n; uz = hz * c + vz * n; wx = vx * c - hx * n; wy = vy * c - hy * n; wz = vz * c - hz * n;
    }
    private static void at(float f, float u, float w) { px = ox + (fx * f + ux * u + wx * w) * size; py = oy + (fy * f + uy * u + wy * w) * size; pz = oz + (fz * f + uz * u + wz * w) * size; }
    private static void way(float f, float u, float w) { qx = (fx * f + ux * u + wx * w) * size; qy = (fy * f + uy * u + wy * w) * size; qz = (fz * f + uz * u + wz * w) * size; }

    /** Three clear tones, as the anime draws it: dark red away from the light, orange, yellow where it is lit. */
    private static int tone(float nx, float ny, float nz, float heat) { float l = clamp(0.42f + 0.50f * (nx * 0.36f + ny * 0.86f + nz * 0.36f) / Math.max(1e-4f, len(nx, ny, nz)) + heat); return blend(blend(EDGE, BODY, smooth((l - 0.12f) / 0.22f)), blend(HOT, CORE, clamp(heat)), smooth((l - 0.58f) / 0.24f)) | 0xFF000000; }

    /** A closed body through rows of (along, half width, top, bottom), turned down by {@code open} round its first row. */
    private static void loft(MagicMesh m, float[] r, float lift, float open, int sides, float left) {
        int rows = r.length / 4; float c = cos(open), s = sin(open), x0 = r[0];
        for (int i = 0; i < rows; i++) for (int k = 0; k <= sides; k++) {
            float a = (k % sides) * TAU / sides, w = sin(a), h = cos(a), x = r[i * 4], half = r[i * 4 + 1], mid = (r[i * 4 + 2] + r[i * 4 + 3]) / 2, high = (r[i * 4 + 2] - r[i * 4 + 3]) / 2, y = mid + high * h;
            int j = Math.min(rows - 1, i + 1), g = Math.max(0, i - 1); float lean = -(r[j * 4 + 1] - r[g * 4 + 1] + (h > 0 ? r[j * 4 + 2] - r[g * 4 + 2] : r[g * 4 + 3] - r[j * 4 + 3])) / Math.max(0.05f, 2 * Math.abs(r[j * 4] - r[g * 4]));
            if (r[0] > r[4]) lean = -lean; float q = x - x0, f = open == 0 ? x : x0 + q * c + y * s, u = open == 0 ? y : y * c - q * s; at(f, u + lift, w * half); way(lean * 0.8f * (r[0] > r[4] ? -1 : 1), h, w);
            m.node(px, py, pz, 0.4f, 0.4f, alpha(tone(qx, qy, qz, h < -0.4f ? -0.08f : 0), left));
        }
        m.net(MOON, false, sides + 1);
    }

    /** A lick of beast-fire from a place in the head's own measure, streaming along d and curling; a flat firm body, hot at its root, dark red at its tip. 12 faces. */
    private static void lick(MagicMesh m, float f, float u, float w, float df, float du, float dw, float half, float t, int seed, float left) {
        at(f, u, w); float x = px, y = py, z = pz; way(df, du, dw); float dx = qx, dy = qy, dz = qz; if (left < 0.04f || half * size < 0.006f) return;
        axes(dx, dy, dz); float ax = F[3], ay = F[4], az = F[5], bx = F[6], by = F[7], bz = F[8], l = len(dx, dy, dz), b = half * size;
        for (int i = 0; i < 5; i++) {
            float g = i / 4f, wave = l * 0.16f * g * sin(g * 4.5f - t * 0.55f + seed * 1.9f), side = l * 0.12f * g * cos(g * 3.7f - t * 0.45f + seed), r = b * (i == 0 ? 0.8f : i == 1 ? 1.15f : i == 2 ? 0.85f : i == 3 ? 0.42f : 0.02f);
            float cx = x + dx * g + ax * wave + bx * side, cy = y + dy * g + ay * wave + by * side + 0.12f * l * g * g, cz = z + dz * g + az * wave + bz * side;
            for (int k = 0; k < 4; k++) { float c = k == 0 ? 1 : k == 2 ? -1 : 0, d = k == 1 ? 0.55f : k == 3 ? -0.55f : 0; int col = blend(tone(ax * c + bx * d, ay * c + by * d, az * c + bz * d, 0.38f * (1 - g)), EDGE, 0.75f * g * g); m.node(cx + (ax * c + bx * d) * r, cy + (ay * c + by * d) * r, cz + (az * c + bz * d) * r, 0.4f, 0.4f, alpha(col, left)); if (k == 3) m.node(cx + ax * r, cy + ay * r, cz + az * r, 0.4f, 0.4f, alpha(blend(tone(ax, ay, az, 0.38f * (1 - g)), EDGE, 0.75f * g * g), left)); }
        }
        m.net(MOON, false, 5);
    }

    private static void fang(MagicMesh m, float f, float u, float w, float df, float du, float dw, float half) { at(f, u, w); way(df, du, dw); point3(m, px, py, pz, qx, qy, qz, half * size, half * size * 0.9f, 0.12f, 0.85f, 5, 0, HORN, FANG, 1); }

    /** The head of the beast; {@code open} 0..1 opens its jaws, {@code mane} is how far the mane streams back. {@code licks} is how many tongues of fire it has. About 480 faces with 26. */
    private static void head(MagicMesh m, float open, float mane, int licks, float t, float left) {
        if (left < 0.04f || size < 0.03f) return;
        at(-0.30f - 0.25f * mane, 0.10f, 0); m.halo(px, py, pz, 0.55f * size, 1.35f * size, alpha(BODY, 0.75f * left)); m.light(px, py, pz, 0.75f * size, HOT, 0.45f * left);
        for (int i = 0, k = m.some(9, 3); i < k; i++) { float a = i * 2.4f, f = frac(t * 0.09f + rnd(i, 12)); at(-0.35f - 1.1f * mane * f, 0.10f + 0.34f * cos(a) * (1 + 0.5f * f) + 0.15f * f, 0.34f * sin(a) * (1 + 0.5f * f)); float x = px, y = py, z = pz; way(-0.30f, 0.06f, 0); m.streak(STREAK, true, x, y, z, qx, qy, qz, 0.05f * size, 0, alpha(HOT, (1 - f) * left)); }
        boolean near = m.some(100, 20) >= 45; int n = m.some(licks, licks > 20 ? 7 : 5);
        for (int i = 0; i < n; i++) { float a = i * 2.39996f, back = 0.10f + 0.42f * rnd(i, 1), c = cos(a), d = sin(a), k = 0.75f + 0.5f * rnd(i, 2); if (c < -0.75f) k *= 0.6f; lick(m, -back, 0.10f + 0.27f * c, 0.28f * d, -0.95f * mane * k, 0.42f * c * k + 0.05f, 0.42f * d * k, 0.115f, t, i, left); }
        loft(m, SKULL, 0, 0, near && licks > 20 ? 10 : near ? 7 : 6, left);
        float o = 0.10f + 0.62f * open, c = cos(o), s = sin(o); loft(m, JAW, -0.13f, o, near && licks > 20 ? 8 : 5, left);
        at(0.10f, -0.13f - 0.12f * open, 0); m.light(px, py, pz, 0.42f * size, HOT, 0.8f * open * left);
        if (left > 0.5f) for (int e = -1; e < 2; e += 2) {
            fang(m, 0.52f, -0.05f, 0.095f * e, 0.02f, -0.22f, 0, 0.040f); if (near) fang(m, 0.30f, -0.05f, 0.125f * e, 0, -0.11f, 0, 0.032f); if (near) fang(m, 0.18f, -0.05f, 0.14f * e, 0, -0.09f, 0, 0.030f);
            float g = 0.56f; fang(m, -0.10f + g * c, -0.13f - g * s, 0.080f * e, 0.16f * s, 0.17f * c, 0, 0.036f); if (near) { g = 0.36f; fang(m, -0.10f + g * c, -0.13f - g * s, 0.11f * e, 0.09f * s, 0.10f * c, 0, 0.030f); }
            at(-0.10f, 0.30f, 0.22f * e); way(-0.16f, 0.30f, 0.12f * e); point3(m, px, py, pz, qx, qy, qz, 0.12f * size, 0.10f * size, 0.2f, 0.45f, 6, 0.4f * e, EDGE, HOT, left);
            at(0.235f, 0.185f, 0.150f * e); way(-0.17f, 0.075f, 0.085f * e); point3(m, px, py, pz, qx, qy, qz, 0.040f * size, 0.005f, 0.45f, 0.8f, 5, 0, CORE, 0xFFFFFFFF, 1); at(0.16f, 0.22f, 0.21f * e); m.light(px, py, pz, 0.12f * size, CORE, 0.7f * left);
        }
        at(0.635f, 0.035f, 0); m.orb(MOON, false, px, py, pz, 0.050f * size, 0, alpha(DARK, left), EVEN, 8);
    }

    /** The track of one claw, still burning in the air: a curved blade of fire, dark red at its two edges with a white-hot ridge. {@code g} 0..1 how far it has come. 40 faces. */
    private static void gash(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float sx, float sy, float sz, float half, float g, float left) {
        g = clamp(g); if (g <= 0.03f || left < 0.04f) return;
        int n = m.some(10, 6); float l = Math.max(1e-5f, len(sx, sy, sz)), ax = sx / l, ay = sy / l, az = sz / l;
        for (int i = 0; i <= n; i++) {
            float e = i / (float) n, f = e * g, b = 4 * f * (1 - f), tx = dx + sx * 4 * (1 - 2 * f), ty = dy + sy * 4 * (1 - 2 * f), tz = dz + sz * 4 * (1 - 2 * f), bx = ty * az - tz * ay, by = tz * ax - tx * az, bz = tx * ay - ty * ax, w = half * smooth(e * 5) * smooth((1 - e) * 2.6f) * left + 0.001f, q = w / Math.max(1e-5f, len(bx, by, bz));
            float cx = x + dx * f + sx * b, cy = y + dy * f + sy * b, cz = z + dz * f + sz * b;
            for (int k = 0; k < 5; k++) { float c = k == 0 || k == 4 ? 1 : k == 2 ? -1 : 0, d = k == 1 ? 0.75f * w : k == 3 ? -0.75f * w : 0; m.node(cx + bx * q * c + ax * d, cy + by * q * c + ay * d, cz + bz * q * c + az * d, 0.4f, 0.4f, c != 0 ? 0xFFE0480C : blend(HOT, CORE, 0.4f + 0.6f * e)); }
        }
        m.net(MOON, false, 5);
    }

    /** The arm of the beast that he wears over his own: from the shoulder a to the wrist, then the paw that lies along d with its back to b; {@code s} its size. */
    private static void arm(MagicMesh m, float ax, float ay, float az, float x, float y, float z, float dx, float dy, float dz, float roll, float s, float t) {
        if (s < 0.05f) return; int n = 7; for (int i = 0; i < n; i++) { float f = i / (n - 1f), b = 4 * f * (1 - f); X[i] = mix(ax, x, f); Y[i] = mix(ay, y, f) - 0.16f * s * b; Z[i] = mix(az, z, f); W[i] = s * (0.16f + 0.20f * f + 0.10f * b); }
        int sides = m.some(10, 5); float ex = m.eye(0), ey = m.eye(1), ez = m.eye(2);
        for (int i = 0; i < n; i++) { int p0 = Math.max(0, i - 1), p1 = Math.min(n - 1, i + 1); axes(X[p1] - X[p0], Y[p1] - Y[p0], Z[p1] - Z[p0]); for (int k = 0; k <= sides; k++) { float a = TAU * (k % sides) / sides, c = cos(a), e = sin(a), nx = F[3] * c + F[6] * e, ny = F[4] * c + F[7] * e, nz = F[5] * c + F[8] * e, qx0 = X[i] + nx * W[i], qy0 = Y[i] + ny * W[i], qz0 = Z[i] + nz * W[i]; m.node(qx0, qy0, qz0, 0.5f, 0.5f, ghost(nx, ny, nz, ex - qx0, ey - qy0, ez - qz0, k % 3 == 0 ? 0.25f : 0, Math.min(1, i * 0.4f))); } }
        m.net(SOFT, false, sides + 1);
        for (int k = 0, c0 = m.some(4, 0); k < c0; k++) { float a = k * TAU / 4 + 0.6f; for (int i = 0; i < n; i++) { axes(X[Math.min(n - 1, i + 1)] - X[Math.max(0, i - 1)], Y[Math.min(n - 1, i + 1)] - Y[Math.max(0, i - 1)], Z[Math.min(n - 1, i + 1)] - Z[Math.max(0, i - 1)]); float b = a + 0.35f * sin(i * 1.8f + k), c = cos(b) * 1.02f, e = sin(b) * 1.02f; m.point(X[i] + (F[3] * c + F[6] * e) * W[i], Y[i] + (F[4] * c + F[7] * e) * W[i], Z[i] + (F[5] * c + F[8] * e) * W[i], 0.028f * s, alpha(HOT, Math.min(1, i * 0.4f))); } m.ribbon(SOFT, true, 1, 0); }
        stand(x, y, z, s, dx, dy, dz, roll); paw(m, t);
    }

    /** The colour of the spirit seen from the eye: you look through its middle, its outline burns. */
    private static int ghost(float nx, float ny, float nz, float ex, float ey, float ez, float line, float left) {
        float l = Math.max(1e-4f, len(ex, ey, ez) * len(nx, ny, nz)), f = 1 - Math.abs(nx * ex + ny * ey + nz * ez) / l; return alpha(blend(blend(BODY, EDGE, 0.35f * (1 - f)), HOT, clamp(0.85f * f * f + line)), left * clamp(0.36f + 0.60f * f + 0.4f * line));
    }

    /** A slash as large as a house front that flies along x: four hooked crescents side by side, red at the back, white-hot at the front. */
    private static void crescents(MagicMesh m, float x, float y, float z, float high, float lean, float grow, float left) {
        for (int k = 0; k < 3; k++) { int n = m.some(16, 8); float o = (k - 1) * 0.42f * high, big = high * (k == 1 ? 1 : 0.78f) * grow, c = cos(lean), d = sin(lean); if (left < 0.04f) return;
            for (int i = 0; i <= n; i++) { float f = i / (float) n * 2 - 1, w = 0.30f * high * (1 - f * f) * left, u = big * f, back = 0.62f * high * f * f, sy = u * c - o * d, sz = u * d + o * c; for (int j = 0; j < 4; j++) { float q = j == 0 ? 0.30f : j == 1 ? -0.10f : j == 2 ? -0.62f : -1.0f; m.node(x - back + w * q - 0.30f * Math.abs(o) , y + sy, z + sz + (j == 1 ? 0.05f * high * (1 - f * f) : 0), 0.4f, 0.4f, j == 0 ? CORE : j == 1 ? HOT : j == 2 ? BODY : EDGE); } }
            m.net(MOON, false, 4); for (int i = 0; i <= n; i++) { float f = i / (float) n * 2 - 1, u = big * f; m.point(x - 0.62f * high * f * f - 0.30f * Math.abs(o), y + u * c - o * d, z + u * d + o * c, 0.30f * high * (1 - f * f) + 0.01f, alpha(BODY, 0.55f * left)); } m.ribbon(SOFT, true, 1, 0); }
    }

    /** Bear Claw: the arm of a great bear grows round his own, strikes down, and what flies is the slash itself, three hooks of fire as high as a house; it goes through the target and leaves four gashes burning in the air. */
    @Override public void cast(MagicMesh m, float t, float dur, float L, float p, int kind) {
        float arrive = 0.42f * dur, wind = ease(t / (0.12f * dur)), sw = smooth((t - 0.10f * dur) / (0.12f * dur)), go = clamp((t - 0.17f * dur) / (0.25f * dur)), h = clamp((t - arrive) / (dur - arrive)), gone = smooth((h - 0.15f) / 0.45f), s = 1.15f * p * wind * (1 - gone);
        float a = mix(1.15f, -0.75f, sw), rx = cos(a), ry = sin(a), side = mix(0.55f, -0.35f, sw); arm(m, -0.25f * p, 0.05f * p, 0.10f * p, p * 0.95f * rx, p * 1.05f * ry, p * side * 0.6f, rx + 0.45f * sw, ry - 0.9f * sw, -0.35f * sw, 0.2f, s, t); if (gone < 1) m.halo(p * 0.8f * rx, p * 0.9f * ry, 0, 0.5f * p, 1.5f * p, alpha(BODY, 0.5f * (1 - gone)));
        if (go > 0 && h < 0.35f) { float x = 0.8f * p + (L + 1.6f * p * h * 3 - 0.8f * p) * (h > 0 ? 1 : go * (0.6f + 0.4f * go)) + (h > 0 ? 2.5f * p * h : 0); crescents(m, x, 0.05f * p, 0, 1.30f * p, 0.42f, 0.5f + 0.5f * ease(go * 2.5f), 1 - smooth((h - 0.08f) / 0.27f)); }
        if (h > 0) {
            m.light(L, 0, 0, 1.4f * p, HOT, clamp(1 - h * 4)); float g = ease(h * 6), fade = 1 - smooth((h - 0.45f) / 0.45f);
            for (int i = 0; i < 4; i++) { float o = (i - 1.5f) * 0.40f * p; gash(m, L - 0.35f * p, 1.15f * p + 0.18f * o, 0.62f * p + o, 0.1f * p, -2.10f * p, -1.15f * p, -0.35f * p, 0, 0, 0.12f * p, g - 0.08f * i, fade); }
            for (int i = 0, n = m.some(16, 7); i < n; i++) { float d = p * (0.25f + 1.0f * ease(h * 1.3f) * (0.7f + 0.5f * rnd(i, 7))), k = 1 - smooth((h - 0.2f) / 0.6f); stand(L + FlowSolids.way(i, n, 0) * d, FlowSolids.way(i, n, 1) * d + 0.3f * p * h, FlowSolids.way(i, n, 2) * d, p, FlowSolids.way(i, n, 0), FlowSolids.way(i, n, 1) + 0.5f, FlowSolids.way(i, n, 2), 0); lick(m, 0, 0, 0, 0.65f * k, 0, 0, 0.11f * k, t, i, 1); }
        }
    }

    /** Holy Hunting: the spirit of the beast stands over the middle, head and both forepaws, and turns as it hunts; its paws come down in turn, and round it claw after claw tears the ground open. */
    @Override public void zone(MagicMesh m, float t, float dur, float r) {
        float over = clamp((t - dur + 9) / 9), g = ease(t / 8) * (1 - smooth(over)), s = 0.42f + 0.15f * r, turn = t * 0.022f + 0.9f, c = cos(turn), d = sin(turn); if (g < 0.05f) return;
        float roar = 0.35f + 0.35f * sin(t * 0.12f), y = 2.05f * s * g + 0.15f; stand(c * 0.30f * s, y, d * 0.30f * s, 1.55f * s * g, c, -0.10f + 0.06f * sin(t * 0.1f), d, 0.04f * sin(t * 0.17f)); head(m, clamp(roar), 0.75f, m.some(12, 7), t, 1);
        for (int e = -1; e < 2; e += 2) { float beat = frac(t * 0.028f + (e > 0 ? 0.5f : 0)), lift = beat < 0.35f ? sin(beat / 0.35f * PI) : 0, out = 0.62f * r, a = turn + e * (0.62f - 0.2f * lift), cx = cos(a), cz = sin(a); arm(m, c * -0.2f * s + -d * e * 0.55f * s, 1.55f * s * g, d * -0.2f * s + c * e * 0.55f * s, cx * out, s * (0.42f + 1.15f * lift), cz * out, cx, -0.55f + 0.9f * lift, cz, 0, 1.20f * s * g, t); if (beat > 0.35f && beat < 0.55f && over <= 0) ripple(m, cx * (out + 0.5f * s), 0.05f, cz * (out + 0.5f * s), 0, 1, 0, 1.3f * s, (beat - 0.35f) * 5, HOT); }
        for (int k = 0, gs = m.some(5, 3); k < gs; k++) {                                                           // the gashes in the ground, three claws at a time
            float f = frac(t * 0.020f + k / 6f), a = k * 2.4f + (float) Math.floor(t * 0.020f + k / 6f) * 1.3f, q = r * 0.86f, in = ease(f * 7), k1 = (1 - smooth((f - 0.55f) * 2.4f)) * (1 - over); if (k1 < 0.05f) continue; for (int j = 0; j < 3; j++) { float o = q - j * 0.26f * s, b0 = a, b1 = a + 0.75f; gash(m, cos(b0) * o, 0.07f, sin(b0) * o, (cos(b1) - cos(b0)) * o, 0, (sin(b1) - sin(b0)) * o, cos(a + 0.375f) * o * 0.07f, 0.02f, sin(a + 0.375f) * o * 0.07f, 0.11f * s, in, k1); }
        }
    }

    /** He becomes the beast: its spirit stands up out of him, a head over his head and a paw over each arm; it roars, and both paws rip the air open crosswise. */
    @Override public void burst(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), up = ease(e * 5), left = 1 - smooth((e - 0.66f) / 0.30f), roar = smooth((e - 0.10f) / 0.10f) * (1 - smooth((e - 0.45f) / 0.2f)), sw = smooth((e - 0.30f) / 0.13f), h = clamp((e - 0.40f) / 0.60f);
        spirit(m, t, p * up * left, roar, sw); m.light(0, 0.3f * p, 0, 1.3f * p, HOT, clamp(1 - e * 5));
        if (roar > 0.05f) for (int i = 0; i < 2; i++) { float o = frac(e * 4 + 0.5f * i); ripple(m, 0.55f * p, 0.95f * p, 0.55f * p, 0.7f, 0.15f, 0.7f, p * 1.3f * (0.5f + o), o, alpha(HOT, roar)); }
        for (int k = 0; k < 2; k++) for (int i = 0; i < 3; i++) { float o = (i - 1) * 0.36f * p, q = k == 0 ? 1 : -1, g = clamp((e - 0.33f - 0.03f * k) / 0.12f - 0.10f * i), f = 1 - smooth((h - 0.40f) / 0.45f); gash(m, 0.70f * p + 0.85f * p * q + o * 0.7f, 1.25f * p, 0.70f * p - 0.85f * p * q + 0.7f * o, -1.7f * p * q, -2.0f * p, 1.7f * p * q, 0.30f * p, 0, 0.30f * p, 0.12f * p, g, f); }
        for (int i = 0, n = m.some(11, 5); i < n; i++) { float a = i * 2.39996f, q = p * (0.55f + 0.55f * ease(e * 2) * rnd(i, 1)), g = smooth(e * 9) * left; stand(cos(a) * q, -0.92f * p, sin(a) * q, p, 0.25f * cos(a), 1, 0.25f * sin(a), a); lick(m, 0, 0, 0, (0.6f + 0.7f * rnd(i, 2)) * g, 0, 0, 0.14f * g, t, i, 1); }
    }

    /** The beast he wears: torso, head and two paws, seen through. {@code sw} 0..1 the paws strike from the sides across the front. */
    private static void spirit(MagicMesh m, float t, float s, float roar, float sw) {
        if (s < 0.06f) return; float q = 0.7071f; stand(-0.05f * s, 0.10f * s, -0.05f * s, s, q, 0, q, 0); shell(m, 0, 0, 0, 0.72f, 1.02f, 0.80f);
        stand(0.10f * s, 1.30f * s, 0.10f * s, 1.25f * s, q, -0.05f + 0.12f * roar, q, 0.04f * roar * sin(t * 2.2f)); head(m, 0.15f + 0.85f * roar, 0.60f + 0.25f * roar, 11, t, 1);
        for (int e = -1; e < 2; e += 2) { float f = mix(0.35f, 1.15f, sw), w = e * mix(1.05f, -0.15f, sw), y = mix(0.15f + 0.05f * sin(t * 0.3f + e), -0.35f, sw) + 0.9f * sin(PI * sw) * 0.6f, x = q * (f - w), z = q * (f + w); arm(m, -e * 0.55f * q * s, 0.55f * s, e * 0.55f * q * s, x * s, y * s, z * s, q * (0.75f - 0.4f * e * (1 - sw)), -0.35f - 0.35f * sw, q * (0.75f + 0.4f * e * (1 - sw)), 0, 0.95f * s, t); }
    }
    /** A see-through swell of the spirit with lines drawn over it like plates of hide. */
    private static void shell(MagicMesh m, float f, float u, float w, float rf, float ru, float rw) {
        int n = m.some(13, 7), rows = Math.max(5, n * 2 / 3); for (int k = 0; k <= rows; k++) for (int i = 0; i <= n; i++) { float a = PI * k / rows, b = TAU * (i % n) / n, c = -cos(a), s = sin(a), g = cos(b) * s, h = sin(b) * s; at(f + g * rf, u + c * ru, w + h * rw); float x = px, y = py, z = pz; way(g / rf, c / ru, h / rw); m.node(x, y, z, 0.5f, 0.5f, ghost(qx, qy, qz, m.eye(0) - x, m.eye(1) - y, m.eye(2) - z, 0, 0.9f)); } m.net(SOFT, false, n + 1);
        for (int k = 0, c = m.some(6, 3); k < c; k++) { float v = -0.6f + 1.25f * k / (c - 1f); for (int i = 0; i <= 16; i++) { float b = TAU * i / 16, y = v + 0.10f * (i % 4 == 0 ? 1 : i % 4 == 2 ? -1 : 0), s = (float) Math.sqrt(Math.max(0, 1 - y * y)); at(f + cos(b) * s * rf * 1.01f, u + y * ru * 1.01f, w + sin(b) * s * rw * 1.01f); m.point(px, py, pz, 0.020f * size, alpha(HOT, 0.8f)); } m.ribbon(SOFT, true, 1, 0); }
    }

    /** Worn: the spirit stays on him; paws at his sides, the head like a hood, licks of its fire along his back. */
    @Override public void armour(MagicMesh m, float t, float dur, float p) { spirit(m, t, Math.min(1.12f, 0.8f + 0.22f * p) * 0.62f * ease(t / 7) * (1 - smooth(clamp((t - dur + 9) / 9))), 0.25f + 0.25f * sin(t * 0.13f), 0); }

    /** A paw seen from its back, pads down along f: a broad hand, four toes and four hooked claws. */
    private static void paw(MagicMesh m, float t) {
        if (size < 0.05f) return;
        for (int i = 0, n = m.some(8, 2); i < n; i++) { float a = i * 2.4f; lick(m, -0.25f - 0.2f * rnd(i, 1), 0.16f * cos(a), 0.26f * sin(a), -0.95f - 0.4f * rnd(i, 2), 0.18f * cos(a), 0.2f * sin(a), 0.16f, t, i, 1); }
        ball(m, -0.10f, 0, 0, 0.36f, 0.22f, 0.40f);
        for (int i = 0; i < 4; i++) { float w = (i - 1.5f) * 0.215f, f = 0.24f + (i == 1 || i == 2 ? 0.08f : 0); if (m.some(100, 20) > 40) ball(m, f, 0.02f, w, 0.17f, 0.14f, 0.115f); at(f + 0.12f, 0.02f, w); float x = px, y = py, z = pz; for (int j = 0; j < 6; j++) { float g = j / 5f; at(f + 0.10f + 0.36f * g, 0.03f + 0.10f * sin(PI * g) - 0.16f * g * g, w * (1 + 0.15f * g)); X[j] = px; Y[j] = py; Z[j] = pz; W[j] = 0.062f * size * (1 - 0.96f * g); } stem(m, 6, 5, HORN, FANG, FANG, 0, 0); }
    }
    private static void ball(MagicMesh m, float f, float u, float w, float rf, float ru, float rw) {
        int n = m.some(9, 6), rows = Math.max(4, n * 2 / 3); for (int k = 0; k <= rows; k++) for (int i = 0; i <= n; i++) { float a = PI * k / rows, b = TAU * (i % n) / n, c = -cos(a), s = sin(a), g = cos(b) * s, h = sin(b) * s; at(f + c * rf, u + g * ru, w + h * rw); way(c / rf, g / ru, h / rw); m.node(px, py, pz, 0.4f, 0.4f, tone(qx, qy, qz, 0)); }
        m.net(MOON, false, n + 1);
    }
}
