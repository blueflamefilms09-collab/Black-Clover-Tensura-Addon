package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Beast Magic: the spirit of a beast in burning orange, yellow where it is hottest and dark red at its edges: a head with jaws, fangs and a mane that streams, and a paw that tears. */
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
            for (int k = 0; k < 5; k++) { float c = k == 0 || k == 4 ? 1 : k == 2 ? -1 : 0, d = k == 1 ? 0.75f * w : k == 3 ? -0.75f * w : 0; m.node(cx + bx * q * c + ax * d, cy + by * q * c + ay * d, cz + bz * q * c + az * d, 0.4f, 0.4f, c != 0 ? EDGE : blend(HOT, CORE, 0.4f + 0.6f * e)); }
        }
        m.net(MOON, false, 5);
    }

    /** Beast Rush: the beast tears itself loose from the hand and charges with its mane streaming, jaws opening; they snap shut on the target and it bursts into fire. */
    @Override public void cast(MagicMesh m, float t, float dur, float L, float p, int kind) {
        float arrive = 0.42f * dur, go = clamp(t / arrive), h = clamp((t - arrive) / (dur - arrive)), run = go * (0.55f + 0.45f * go), grow = 0.35f + 0.65f * ease(t / (0.22f * dur)), left = 1 - smooth((h - 0.30f) / 0.35f), s = 1.15f * p * grow;
        float x = Math.max(0.1f, L * run - (h > 0 ? 0.10f * p : 0.40f * p * go)), open = h <= 0 ? smooth(go * 1.5f - 0.15f) : 1 - ease(h * 9), y = 0.10f * p * sin(go * 9) * (1 - go);
        stand(x, y, 0, s * (1 + 0.10f * smooth(h * 6)) * left, 1, 0.12f * cos(go * 9) * (1 - go), 0, 0.10f * sin(t * 0.6f)); if (left > 0.04f) head(m, open, 0.55f + 0.75f * go, 26, t, 1);
        if (h <= 0) for (int i = 0, n = m.some(9, 4); i < n; i++) { float a = i * 2.4f + t * 0.25f, d = 0.30f + 0.2f * rnd(i, 3), f = -0.75f - 0.9f * rnd(i, 4); if (x + f * s < 0.05f) continue; lick(m, f, 0.05f + cos(a) * d * 0.7f, sin(a) * d * 0.7f, -0.9f * go, 0.1f * cos(a), 0.1f * sin(a), 0.12f, t, i + 40, 1); }
        for (int i = 0, n = m.some(14, 5); i < n; i++) { float f = (i + 0.5f) / n, age = (t - arrive * f) / (0.40f * dur); if (f > go || age <= 0 || age >= 1) continue; stand(L * f, p * ((rnd(i, 5) - 0.5f) * 0.6f + 0.35f * age), p * (rnd(i, 6) - 0.5f) * 0.6f, p, 1, 0, 0, 0); lick(m, 0, 0, 0, -0.35f * (1 - age), 0.30f, 0, 0.06f * (1 - age), t, i, 1); }
        if (h > 0) {
            m.light(L, 0, 0, 1.4f * p, HOT, clamp(1 - h * 4)); float g = ease((h - 0.05f) * 4), fade = 1 - smooth((h - 0.45f) / 0.45f);
            for (int i = 0; i < 3; i++) { float o = (i - 1) * 0.36f * p; gash(m, L - 0.50f * p, 0.95f * p + 0.2f * o, 0.55f * p + o, 0.1f * p, -1.75f * p, -1.05f * p, -0.35f * p, 0, 0, 0.11f * p, g - 0.1f * i, fade); }
            for (int i = 0, n = m.some(16, 7); i < n; i++) { float d = p * (0.25f + 1.0f * ease(h * 1.3f) * (0.7f + 0.5f * rnd(i, 7))), k = 1 - smooth((h - 0.25f) / 0.65f); stand(L + FlowSolids.way(i, n, 0) * d, FlowSolids.way(i, n, 1) * d + 0.3f * p * h, FlowSolids.way(i, n, 2) * d, p, FlowSolids.way(i, n, 0), FlowSolids.way(i, n, 1) + 0.5f, FlowSolids.way(i, n, 2), 0); lick(m, 0, 0, 0, 0.75f * k, 0, 0, 0.13f * k, t, i, 1); }
        }
    }

    /** Hunting Ground: fangs as long as a leg break out of the ground round the rim and lean in like a jaw, beast-fire burns between them, and three beasts run their rounds inside it. */
    @Override public void zone(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 9) / 9), s = 0.42f + 0.15f * r; if (left <= 0) return;
        for (int i = 0, n = m.some(16, 8); i < n; i++) { float a = i * TAU / n, g = ease((t - 0.35f * ((i * 5) % n)) / 6) * left, c = cos(a), d = sin(a), big = i % 2 == 0 ? 1 : 0.62f, l = s * 1.35f * big * g; if (g < 0.03f) continue; point3(m, c * r, -0.05f, d * r, -c * 0.38f * l, l, -d * 0.38f * l, 0.17f * s * big, 0.15f * s * big, 0.15f, 1, 7, a, HORN, FANG, 1); }
        for (int i = 0, n = m.some(20, 7); i < n; i++) { float a = i * TAU / n + 0.1f, g = smooth(t / 8 - 0.3f * rnd(i, 1)) * left, puls = 0.75f + 0.35f * sin(t * 0.3f + i * 2.1f); m.sprite(SOFT, true, cos(a) * r * 1.02f, 0.28f * s, sin(a) * r * 1.02f, 0.55f * s, 0, alpha(BODY, 0.55f * g)); stand(cos(a) * r * 1.02f, 0, sin(a) * r * 1.02f, s, 0, 1, 0, a); lick(m, 0, 0, 0, 1.15f * g * puls * (0.7f + 0.6f * rnd(i, 2)), 0, 0, 0.17f * g, t, i, 1); }
        for (int b = 0; b < 3; b++) {                                                           // the hunters: a head, and a body of fire that runs after it
            float a = b * TAU / 3 + t * 0.075f, g = smooth((t - 4 - 2 * b) / 6) * left, leap = Math.abs(sin(t * 0.21f + b)), q = r * 0.80f, big = 0.98f * s * (0.3f + 0.7f * g); if (g < 0.04f) continue;
            for (int j = 0, n = m.some(7, 2); j < n; j++) { float f = (j + 0.5f) / n, e = a - (0.25f + 0.85f * f) * Math.min(1, 1.6f * s / q), hop = Math.abs(sin(t * 0.21f + b - 0.6f * f)); stand(cos(e) * q, s * (0.55f + 0.30f * hop - 0.12f * f), sin(e) * q, big, -sin(e), 0.1f, cos(e), 0); lick(m, 0, 0.14f * sin(j * 2.4f), 0.14f * cos(j * 2.4f), -0.85f, 0, 0, 0.26f * (1 - 0.6f * f), t, j + b * 9, clamp(g * 2)); }
            stand(cos(a) * q, s * (0.68f + 0.30f * leap), sin(a) * q, big, -sin(a), 0.25f * cos(t * 0.21f + b), cos(a), -0.2f); head(m, 0.35f + 0.45f * leap, 0.75f, 12, t + b * 7, clamp(g * 2));
        }
    }

    /** Mauling: a great paw comes down with its claws out and tears four burning gashes; the beast rises out of the fire and roars. */
    @Override public void burst(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), hit = clamp(e / 0.22f), h = clamp((e - 0.22f) / 0.78f), left = 1 - smooth((h - 0.62f) / 0.38f);
        if (h < 0.35f) {
            float down = hit * hit, y = p * mix(1.9f, -0.55f, h > 0 ? 1 : down), z = p * mix(0.75f, -0.35f, down), k = 1 - smooth(h / 0.35f), s = 1.25f * p * k * smooth(e * 14); stand(0.10f * p, y, z, s, 0.12f, -0.93f, -0.35f, 0); paw(m, t);
        }
        for (int i = 0; i < 4; i++) { float o = (i - 1.5f) * 0.42f * p, g = clamp((e - 0.08f) / 0.16f - 0.10f * i), k = 1 - smooth((h - 0.30f) / 0.40f); gash(m, 0.75f * p + 0.55f * o, 1.30f * p + 0.50f * o, 0.55f * o + 0.35f * p, 0.05f * p, -2.15f * p, -0.55f * p, 0.45f * p, 0, 0, 0.12f * p, g, k); }
        if (h > 0) {
            m.light(0, 0.3f * p, 0, 1.6f * p, HOT, clamp(1 - h * 4)); m.sprite(SOFT, true, 0, 0.35f * p, 0, 1.5f * p, 0, alpha(BODY, 0.8f * left));
            for (int i = 0, n = m.some(24, 9); i < n; i++) { float a = i * 2.39996f, q = p * (0.35f + 0.85f * ease(h * 1.5f) * (0.7f + 0.5f * rnd(i, 1))), g = smooth(h * 6) * left; stand(cos(a) * q, -0.92f * p, sin(a) * q, p, 0.35f * cos(a), 1, 0.35f * sin(a), a); lick(m, 0, 0, 0, (0.7f + 0.8f * rnd(i, 2)) * g, 0, 0, 0.17f * g, t, i, 1); }
            float up = ease((h - 0.06f) * 3.4f), roar = smooth((h - 0.16f) / 0.12f) * (1 - smooth((h - 0.62f) / 0.2f)); stand(0, p * (-0.70f + 1.15f * up), 0, 1.65f * p * up * left, 0.55f, 0.30f + 0.12f * roar, 0.84f, 0.04f * roar * sin(t * 2.2f)); if (up > 0.05f) head(m, roar, 0.65f + 0.35f * roar, 26, t, 1);
            if (roar > 0.05f) for (int i = 0; i < 2; i++) { float o = frac(h * 3.2f + 0.5f * i); at(0.65f + 0.7f * o, -0.05f, 0); ripple(m, px, py, pz, fx, fy, fz, p * 1.25f, o, alpha(HOT, roar)); }
        }
    }

    /** A paw seen from its back, pads down along f: a broad hand, four toes and four hooked claws. */
    private static void paw(MagicMesh m, float t) {
        if (size < 0.05f) return;
        for (int i = 0, n = m.some(14, 6); i < n; i++) { float a = i * 2.4f; lick(m, -0.25f - 0.2f * rnd(i, 1), 0.16f * cos(a), 0.26f * sin(a), -0.95f - 0.4f * rnd(i, 2), 0.18f * cos(a), 0.2f * sin(a), 0.16f, t, i, 1); }
        ball(m, -0.10f, 0, 0, 0.36f, 0.22f, 0.40f);
        for (int i = 0; i < 4; i++) { float w = (i - 1.5f) * 0.215f, f = 0.24f + (i == 1 || i == 2 ? 0.08f : 0); ball(m, f, 0.02f, w, 0.17f, 0.14f, 0.115f); at(f + 0.12f, 0.02f, w); float x = px, y = py, z = pz; for (int j = 0; j < 6; j++) { float g = j / 5f; at(f + 0.10f + 0.36f * g, 0.03f + 0.10f * sin(PI * g) - 0.16f * g * g, w * (1 + 0.15f * g)); X[j] = px; Y[j] = py; Z[j] = pz; W[j] = 0.062f * size * (1 - 0.96f * g); } stem(m, 6, 6, HORN, FANG, FANG, 0, 0); }
    }
    private static void ball(MagicMesh m, float f, float u, float w, float rf, float ru, float rw) {
        int n = m.some(10, 6), rows = Math.max(4, n * 2 / 3); for (int k = 0; k <= rows; k++) for (int i = 0; i <= n; i++) { float a = PI * k / rows, b = TAU * (i % n) / n, c = -cos(a), s = sin(a), g = cos(b) * s, h = sin(b) * s; at(f + c * rf, u + g * ru, w + h * rw); way(c / rf, g / ru, h / rw); m.node(px, py, pz, 0.4f, 0.4f, tone(qx, qy, qz, 0)); }
        m.net(MOON, false, n + 1);
    }
}
