package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowWet.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Gel Magic, after Sally: thick lilac gel, glossy as glass with white light on it, and the Sticky Salamander that lives in it: a wide mouth, small eyes, frilled gills. */
final class GelFlow implements FlowTrio {
    private static final int LOW = 0xFF5E4699, HIGH = 0xFFC9B2F2, WHITE = 0xFFFFFFFF, ROSE = 0xFFE6B8FF, MOUTH = 0xFF3A2468, EYE = 0xFF1C1034;

    /** Clear gel: an egg with half sizes a (along u), b (up), c (across), thicker to the rim, with a bent window of light on it. {@code body} how thick the middle is. */
    private static void jelly(MagicMesh m, float x, float y, float z, float ux, float uz, float a, float b, float c, float body, float t, int seed, int sides, float left) {
        if (a < 0.02f || left < 0.04f) return; int n = m.some(sides, 6), rows = Math.max(4, n * 2 / 3); float sx = -uz, sz = ux; dye(LOW, HIGH, WHITE);
        for (int k = 0; k <= rows; k++) for (int i = 0; i <= n; i++) {
            float g = PI * k / rows, h = TAU * (i % n) / n, v = -cos(g), s = sin(g), wob = 1 + 0.035f * sin(h * 2 + t * 0.4f + seed) * s + 0.03f * sin(g * 3 - t * 0.35f + seed), u = cos(h) * s, w = sin(h) * s, ox = ux * u * a + sx * w * c, oz = uz * u * a + sz * w * c, px = x + ox * wob, py = y + v * b * wob, pz = z + oz * wob, nx = ux * u / a + sx * w / c, ny = v / b, nz = uz * u / a + sz * w / c, l = Math.max(1e-4f, len(nx, ny, nz)), ex = m.eye(0) - px, ey = m.eye(1) - py, ez = m.eye(2) - pz, q = Math.max(1e-4f, len(ex, ey, ez)), rim = 1 - Math.abs(nx * ex + ny * ey + nz * ez) / l / q;
            m.node(px, py, pz, 0.5f, 0.5f, alpha(blend(wet(m, px, py, pz, nx, ny, nz, 1), ROSE, 0.55f * rim * rim), left * clamp(body + 0.55f * rim)));
        }
        m.net(SOFT, false, n + 1);
        for (int k = 0; k < (sides > 9 ? 2 : 1); k++) { float base = (float) Math.atan2(m.eye(2) - z, m.eye(0) - x) + (k == 0 ? 0.5f : -0.75f); for (int i = 0; i <= 6; i++) { float f = i / 6f, v = (k == 0 ? 0.45f : -0.25f) + 0.38f * f, h = base + 0.3f * (1 - f), s = (float) Math.sqrt(1 - v * v), wx = cos(h) * s, wz = sin(h) * s, u = wx * ux + wz * uz, w = wx * sx + wz * sz; m.point(x + (ux * u * a + sx * w * c) * 1.01f, y + v * b * 1.01f, z + (uz * u * a + sz * w * c) * 1.01f, (k == 0 ? 0.075f : 0.035f) * Math.min(b, c) * sin(PI * (0.08f + 0.84f * f)), alpha(WHITE, left * 0.95f)); } m.ribbon(SOFT, false, 0, 0.5f); }
    }

    /** The salamander along the middle line in X, Y, Z (n points, its tail first), looking to d at the end; {@code r} how thick; {@code gape} 0..1 opens the mouth. */
    private static void salamander(MagicMesh m, int n, float r, float dx, float dy, float dz, float gape, float t, float foot, boolean rich, float left) {
        float hx = X[n - 1], hy = Y[n - 1], hz = Z[n - 1], l = Math.max(1e-4f, len(dx, dy, dz)); dx /= l; dy /= l; dz /= l;
        for (int i = 0; i < n; i++) { float f = i / (n - 1f); W[i] = r * (foot + (1.05f - foot) * smooth(f * 1.35f)) * (f > 0.86f ? 1 - 1.2f * (f - 0.86f) : 1); }
        dye(LOW, HIGH, WHITE); rope(m, n, rich ? 10 : 7, left);
        l = Math.max(1e-4f, len(dx, 0, dz)); float fx = l < 0.05f ? 1 : dx / l, fz = l < 0.05f ? 0 : dz / l, sx = -fz, sz = fx, ux = -dy * fx, uy = Math.max(0.05f, l), uz = -dy * fz;      // the head's own up
        for (int half = rich ? 0 : 1; half < 2; half++) {                                                                // lower and upper jaw, wide and flat
            float up = half == 0 ? -0.20f - 0.30f * gape : 0.10f + 0.16f * gape, tilt = half == 0 ? -0.45f * gape : 0.30f * gape, ax = dx + ux * tilt, ay = dy + uy * tilt, az = dz + uz * tilt, high = half == 0 ? 0.42f : rich ? 0.62f : 0.72f; int sd = m.some(rich ? 12 : 8, 6), rows = Math.max(4, sd / 2);
            for (int k = 0; k <= rows; k++) for (int i = 0; i <= sd; i++) { float g = PI * k / rows, h = TAU * (i % sd) / sd, v = -cos(g), s = sin(g), u = cos(h) * s, w = sin(h) * s, wide = 1.45f * r * (1 - 0.16f * u), px = hx + ax * r * (0.55f + 0.95f * u) + sx * w * wide + ux * r * (up + v * high), py = hy + ay * r * (0.55f + 0.95f * u) + uy * r * (up + v * high), pz = hz + az * r * (0.55f + 0.95f * u) + sz * w * wide + uz * r * (up + v * high); m.node(px, py, pz, 0.4f, 0.4f, wet(m, px, py, pz, ax * u + sx * w * 0.7f + ux * v * 1.5f, ay * u + uy * v * 1.5f, az * u + sz * w * 0.7f + uz * v * 1.5f, left)); }
            m.net(MOON, false, sd + 1);
        }
        if (gape > 0.1f && rich) glob(mouth(m), hx + dx * r * 0.62f - ux * r * 0.08f, hy + dy * r * 0.62f - uy * r * 0.08f, hz + dz * r * 0.62f - uz * r * 0.08f, dx, dy, dz, 0.80f * r, 0, 0, 1, 8, left);
        for (int i = 0; i <= 8; i++) { float a = (i / 8f - 0.5f) * 2.5f, u = cos(a), w = sin(a), q = -0.09f + 0.10f * w * w; m.point(hx + dx * r * (0.57f + 0.97f * u) + sx * w * 1.46f * r + ux * r * q, hy + dy * r * (0.57f + 0.97f * u) + uy * r * q, hz + dz * r * (0.57f + 0.97f * u) + sz * w * 1.46f * r + uz * r * q, 0.045f * r * (1 - gape), alpha(MOUTH, left)); } if (gape < 0.9f) m.ribbon(MOON, false, 0, 0.5f);
        for (int e = -1; e < 2; e += 2) {
            float ex = hx + dx * r * 0.95f + sx * e * 0.88f * r + ux * r * (0.52f + 0.2f * gape), ey = hy + dy * r * 0.95f + uy * r * (0.52f + 0.2f * gape), ez = hz + dz * r * 0.95f + sz * e * 0.88f * r + uz * r * (0.52f + 0.2f * gape); dye(LOW, HIGH, WHITE); if (rich) glob(m, ex, ey, ez, dx, dy, dz, 0.20f * r, 0, 0, 2, 7, left); dye(EYE, EYE, WHITE); glob(m, ex + (dx * 0.6f + sx * e * 0.55f + ux * 0.4f) * 0.12f * r, ey + (dy * 0.6f + uy * 0.4f) * 0.12f * r, ez + (dz * 0.6f + sz * e * 0.55f + uz * 0.4f) * 0.12f * r, dx, dy, dz, 0.135f * r, 0, 0, 3, 6, left); dye(LOW, HIGH, WHITE);
            for (int k = 0, q = rich ? 3 : 2; k < q; k++) {                                                              // three frilled gills on each side
                float up = 0.75f - 0.55f * k, sw = 0.14f * sin(t * 0.35f + k + e), gx = sx * e * 0.9f + ux * up - dx * (0.35f + sw), gy = uy * up - dy * (0.35f + sw), gz = sz * e * 0.9f + uz * up - dz * (0.35f + sw), bx = hx + sx * e * 1.12f * r + ux * r * (0.42f - 0.30f * k) + dx * 0.1f * r, by = hy + uy * r * (0.42f - 0.30f * k) + dy * 0.1f * r, bz = hz + sz * e * 1.12f * r + uz * r * (0.42f - 0.30f * k) + dz * 0.1f * r, gl = r * (1.15f - 0.12f * k);
                point3(m, bx, by, bz, gx * gl, gy * gl, gz * gl, 0.13f * r, 0.12f * r, 0.3f, 1, 6, 0, LOW, HIGH, left);
                if (rich) for (int j = 1; j < (n < 8 ? 3 : 4); j++) for (int o = -1; o < 2; o += 2) { float f = j * 0.25f, s = r * 0.34f * (1.1f - f); point3(m, bx + gx * gl * f, by + gy * gl * f, bz + gz * gl * f, gx * s * 0.8f + (ux * 0.9f - dx * 0.3f) * s * o, gy * s * 0.8f + (uy * 0.9f - dy * 0.3f) * s * o, gz * s * 0.8f + (uz * 0.9f - dz * 0.3f) * s * o, 0.075f * r, 0.06f * r, 0.35f, 1, 3, 0, HIGH, ROSE, left); }
            }
        }
        for (int k = 0; k < (rich ? 2 : 1); k++) for (int i = 0; i <= 5; i++) { float f = i / 5f, w = (f - 0.5f) * (k == 0 ? 0.9f : 0.5f) + (k == 0 ? 0 : 0.55f); m.point(hx + dx * r * (0.5f + 0.35f * k) + sx * w * r + ux * r * (0.76f - 0.10f * k + 0.26f * gape), hy + dy * r * (0.5f + 0.35f * k) + uy * r * (0.76f - 0.10f * k + 0.26f * gape), hz + dz * r * (0.5f + 0.35f * k) + sz * w * r + uz * r * (0.76f - 0.10f * k + 0.26f * gape), 0.06f * r * sin(PI * (0.1f + 0.8f * f)), alpha(WHITE, 0.9f * left)); if (i == 5) m.ribbon(SOFT, false, 0, 0.5f); }
    }
    private static MagicMesh mouth(MagicMesh m) { dye(MOUTH, 0xFF8A5AB8, ROSE); return m; }
    /** A short arm or leg with three fingers that spread. */
    private static void arm(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float bx, float by, float bz, float r, float left) { for (int i = 0; i < 5; i++) { float f = i / 4f; X[i] = x + dx * f + bx * 4 * f * (1 - f); Y[i] = y + dy * f + by * 4 * f * (1 - f); Z[i] = z + dz * f + bz * 4 * f * (1 - f); W[i] = r * (1 - 0.45f * f); } dye(LOW, HIGH, WHITE); rope(m, 5, 6, left); float l = Math.max(1e-4f, len(dx, dy, dz)); axes(dx, dy, dz); float ax = F[3], ay = F[4], az = F[5]; for (int i = -1; i < 2; i++) glob(m, x + dx + (dx / l * 0.8f + ax * i * 0.9f) * r, y + dy + (dy / l * 0.8f + ay * i * 0.9f) * r, z + dz + (dz / l * 0.8f + az * i * 0.9f) * r, -dx / l - ax * i * 0.8f, -dy / l - ay * i * 0.8f, -dz / l - az * i * 0.8f, 0.42f * r, 1.1f, 0, i, 5, left); }
    /** Lumps of gel that fly, stretch and fall. */
    private static void blobs(MagicMesh m, float x, float y, float z, float reach, float size, float e, int many, int salt, float ground, float t) {
        if (e <= 0 || e >= 1) return; for (int i = 0, n = m.some(many, many / 3); i < n; i++) { float d = reach * (0.35f + 0.8f * rnd(i, salt)) * ease(e * 1.4f), py = y + way(i, n, 1) * d * 0.8f + reach * (1.0f * e - 2.5f * e * e), r = size * (0.5f + 0.8f * rnd(i, salt + 1)) * (1 - smooth((e - 0.7f) / 0.3f)); boolean lies = py < ground + 0.4f * r; if (lies) py = ground + 0.35f * r; dye(LOW, HIGH, WHITE); glob(m, x + way(i, n, 0) * d, py, z + way(i, n, 2) * d, lies ? 1 : way(i, n, 0), lies ? 0 : way(i, n, 1) + 1 - 5 * e, lies ? 0.2f : way(i, n, 2), r, lies ? 0.1f : 0.8f, t, i, i % 3 == 0 ? 8 : 6, 1); }
    }
    /** Strings of gel that run down and hang. */
    private static void drips(MagicMesh m, float x, float y, float z, float r, float e, int many, float t, float left) { for (int i = 0, n = m.some(many, many / 2); i < n; i++) { float a = i * TAU / n + 0.3f, l = r * (0.5f + 0.8f * rnd(i, 3)) * smooth(e * 1.6f), c = cos(a) * r, d = sin(a) * r, up = y + 0.35f * r * sin(i * 2.3f); for (int k = 0; k < 5; k++) { float f = k / 4f; X[k] = x + c * (1 + 0.05f * f); Y[k] = up - l * f; Z[k] = z + d * (1 + 0.05f * f); W[k] = r * (k == 4 ? 0.10f : 0.11f - 0.07f * f); } dye(LOW, HIGH, WHITE); rope(m, 5, 5, left); glob(m, X[4], Y[4], Z[4], 0, -1, 0, 0.10f * r, 0.6f, t, i, 5, left); } }

    /** Sticky Salamander: he leaps out of the hand, swims through the air with his gills streaming, opens his mouth and swallows the target; what stays is a lump of gel on him that drips off. */
    @Override public void cast(MagicMesh m, float t, float dur, float L, float p, int kind) {
        float arrive = 0.42f * dur, go = clamp(t / arrive), h = clamp((t - arrive) / (dur - arrive)), at = L - 0.55f * p, head = at * go * (0.55f + 0.45f * go), body = clamp(1 - h * 5), r = 0.40f * p * ease(t / 3), len = 2.7f * p * smooth(go * 3 + 0.2f) * body; int n = 13;
        if (body > 0.03f) {
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), b = (1 - f) * len, k = (1 - f) * (1 - 0.3f * f); X[i] = head - b; Y[i] = 0.20f * p * k * sin(t * 0.5f - b / p * 2.0f) + 0.10f * p; Z[i] = 0.34f * p * k * cos(t * 0.5f - b / p * 2.2f); }
            float bx = X[9], by = Y[9], bz = Z[9]; salamander(m, n, r, 1, 0.06f * sin(t * 0.4f), 0, smooth((go - 0.55f) / 0.35f), t, 0.10f, m.some(4, 1) > 2, 1);
            for (int k = -1; k < 2; k += 2) { float sw = 0.5f * sin(t * 0.6f + k); arm(m, bx, by - 0.25f * r, bz + k * 0.8f * r, (-0.5f + 0.5f * sw) * p * 0.6f, -0.45f * r, k * 1.0f * r, 0, 0.2f * r, k * 0.3f * r, 0.24f * r, 1); }
        }
        for (int i = 0, k = m.some(9, 4); i < k && h < 0.5f; i++) { float f = (i + 0.5f) / k, age = (t - arrive * f) / (0.6f * dur); if (age <= 0 || age >= 1) continue; dye(LOW, HIGH, WHITE); glob(m, L * f, 0.3f * p * sin(i * 2.4f) - 1.4f * p * age * age, 0.35f * p * cos(i * 2.4f), 0, -1, 0, p * (0.05f + 0.05f * rnd(i, 1)) * (1 - age), 0.8f, t, i, 6, 1); }
        if (h <= 0) return;
        float cling = smooth(h * 8) * (1 - smooth((h - 0.62f) / 0.38f)), sq = 1 + 0.12f * sin(h * 22) * (1 - h); jelly(m, L, -0.10f * p, 0, 1, 0, 0.92f * p * cling * sq, 1.08f * p * cling / sq, 0.92f * p * cling * sq, 0.34f, t, 2, 18, 1); if (body <= 0.03f) drips(m, L, -0.25f * p, 0, 0.86f * p * cling, h, 7, t, 1);
        crown(m, L - 0.3f * p, 0, 0, -1, 0, 0, 1.5f * p, 0.7f * p, h * 2.6f, 9, 3, 1 - smooth((h * 2.6f - 0.5f) / 0.4f)); blobs(m, L - 0.2f * p, 0, 0, 1.6f * p, 0.19f * p, h * 1.4f, 10, 5, -0.95f * p, t);
    }

    /** Gel Mire: a lake of thick gel wells up and heaves, with a swollen lip along the rim; bubbles rise in it, and salamanders push their heads out, look about and sink again. */
    @Override public void zone(MagicMesh m, float t, float dur, float r) {
        float s = 0.42f + 0.15f * r, up = ease(t / 9) * (1 - smooth((t - dur + 8) / 8)), high = 0.30f * s; int n = m.some(30, 14), rows = m.some(7, 4); boolean rich = m.some(4, 1) > 2; if (up < 0.03f) return;
        dye(LOW, HIGH, WHITE);
        for (int k = 0; k <= rows + 2; k++) for (int i = 0; i <= n; i++) {                                               // one skin: a heaving surface, the lip, and down to the ground
            float a = TAU * (i % n) / n, f = Math.min(1, k / (float) rows), rim = 1 + 0.045f * sin(a * 5 + t * 0.06f) + 0.03f * sin(a * 9 - t * 0.08f), q = r * up * rim * (k <= rows ? 0.94f * f : k == rows + 1 ? 1.0f : 1.02f), lip = smooth((f - 0.55f) / 0.35f), w1 = sin(q * 2.1f / s - t * 0.16f), w2 = sin(a * 3 + q * 1.3f / s + t * 0.10f), y = k <= rows ? up * high * (0.42f + 0.65f * lip + 0.13f * w1 + 0.14f * w2 * f) : k == rows + 1 ? 0.55f * high * up : 0.01f, c = cos(a), d = sin(a), slope = k <= rows ? -0.30f * cos(q * 2.1f / s - t * 0.16f) - 0.65f * lip * (f < 0.95f ? 1 : -1) : k == rows + 1 ? 1.6f : 2.5f, nx = c * slope - d * 0.25f * cos(a * 3 + q * 1.3f / s + t * 0.10f), nz = d * slope + c * 0.25f * cos(a * 3 + q * 1.3f / s + t * 0.10f), px = c * q, pz = d * q;
            int col = wet(m, px, y, pz, nx * 1.7f, 1, nz * 1.7f, 1); m.node(px, y, pz, 0.5f, 0.5f, alpha(blend(0xFF6A4CB0, col, k > rows ? 1 : clamp(0.42f + 0.40f * lip + 0.28f * w1 + 0.18f * w2)), k > rows ? 0.96f : 0.80f + 0.14f * lip));
        }
        m.net(MOON, false, n + 1);
        for (int i = 0, k = m.some(9, 4); i < k; i++) { float a = i * TAU / k + 0.2f * sin(t * 0.05f + i), wide = 0.16f + 0.16f * rnd(i, 7); for (int j = 0; j <= 6; j++) { float f = j / 6f, b = a + wide * (f - 0.5f) * 2, rim = 1 + 0.045f * sin(b * 5 + t * 0.06f) + 0.03f * sin(b * 9 - t * 0.08f); m.point(cos(b) * r * up * rim * 0.95f, high * up * 1.12f, sin(b) * r * up * rim * 0.95f, 0.055f * s * sin(PI * (0.06f + 0.88f * f)), alpha(WHITE, 0.9f)); } m.ribbon(SOFT, false, 0, 0.5f); }      // the light on the lip
        for (int i = 0, k = m.some(5, 3); i < k; i++) { float f = frac(t / (26 + 9 * rnd(i, 1)) + rnd(i, 2)), a = i * 2.4f + (int) (t / 30 + i) * 0.7f, q = r * (0.25f + 0.58f * rnd(i, 3)), b = s * (0.16f + 0.16f * rnd(i, 4)) * smooth(f * 2.2f) * up; if (f < 0.88f) jelly(m, cos(a) * q, high * 0.55f + 0.35f * b, sin(a) * q, 1, 0, b, b, b, 0.22f, t, i, 8, 1); else blobs(m, cos(a) * q, high * 0.7f, sin(a) * q, 0.55f * s, 0.07f * s, (f - 0.88f) / 0.12f, 6, i, high * 0.5f, t); }
        for (int i = 0, k = r > 3.4f ? 3 : 2; i < k; i++) {
            float f = frac((t - 6) / 52f + i / (float) k), out = t < 6 ? 0 : smooth(f / 0.14f) * (1 - smooth((f - 0.62f) / 0.14f)) * up, a = i * TAU / k + 0.7f, q = r * 0.76f, look = a + PI + 0.7f * sin(t * 0.06f + i), lift = s * 1.25f * out, c = cos(a), d = sin(a), hr = 0.36f * s; if (out < 0.05f) continue;
            for (int j = 0; j < 7; j++) { float g = j / 6f; X[j] = c * q + cos(look) * 0.30f * s * g * g; Y[j] = high * 0.3f - 0.7f * s * (1 - out) * (1 - g) + lift * g; Z[j] = d * q + sin(look) * 0.30f * s * g * g; }
            float bx = X[3], by = Y[3], bz = Z[3]; salamander(m, 7, hr, cos(look), 0.12f, sin(look), 0.5f * smooth((f - 0.30f) / 0.08f) * (1 - smooth((f - 0.48f) / 0.08f)), t, 0.8f, rich && i < (r > 3.4f ? 1 : 2), 1);
            if (out > 0.6f && rich) for (int e = -1; e < 2; e += 2) arm(m, bx - sin(look) * e * 0.8f * hr, by, bz + cos(look) * e * 0.8f * hr, cos(look) * 0.6f * s - sin(look) * e * 0.5f * s, high * 0.8f - by, sin(look) * 0.6f * s + cos(look) * e * 0.5f * s, 0, 0.12f * s, 0, 0.26f * hr, 1);
            { float g = frac(t / 16f); ripple(m, c * q, high * 0.75f, d * q, 0, 1, 0, 1.0f * s, g, alpha(ROSE, out)); }
        }
    }

    /** Huge Sticky Salamander: the gel bursts up round the target and becomes a salamander as tall as a house with him inside; he throws his arms out, roars, and falls apart in a great splash. */
    @Override public void burst(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), foot = -0.95f * p, up = ease(e / 0.22f) * (1 + 0.10f * sin(PI * clamp(e / 0.22f))), sink = smooth((e - 0.52f) / 0.16f), h = clamp((e - 0.54f) / 0.46f), vx = m.eye(0) + 0.4f * m.eye(2), vz = m.eye(2) - 0.4f * m.eye(0), l = Math.max(1e-3f, len(vx, 0, vz)); vx /= l; vz /= l; float sx = -vz, sz = vx, tall = 3.0f * p * up * (1 - 0.85f * sink), r = 0.62f * p * smooth(e * 8) * (1 + 0.5f * sink), left = 1 - smooth((sink - 0.6f) / 0.4f), sway = 0.12f * p * sin(t * 0.35f);
        dye(LOW, HIGH, WHITE); crown(m, 0, foot, 0, 0, 1, 0, 2.0f * p, 1.0f * p, e * 2.4f, 9, 5, 1 - smooth((e * 2.4f - 0.5f) / 0.35f));
        if (left > 0.04f) {
            jelly(m, 0, foot + 0.95f * p * Math.min(1, up) * (1 - 0.6f * sink), 0, vx, vz, 1.10f * p * smooth(e * 8) * (1 + 0.4f * sink), 1.15f * p * Math.min(1, up) * (1 - 0.6f * sink), 1.15f * p * smooth(e * 8) * (1 + 0.4f * sink), 0.52f, t, 1, 18, left);
            float bx = sx * sway, bz = sz * sway, by = foot + 0.55f * tall; for (int i = 0; i < 9; i++) { float f = i / 8f; X[i] = bx * f - vx * 0.15f * p * sin(PI * f); Y[i] = foot + tall * (0.60f + 0.26f * f); Z[i] = bz * f - vz * 0.15f * p * sin(PI * f); }
            salamander(m, 9, r, vx, 0.15f + 0.2f * sin(e * 9), vz, smooth((e - 0.24f) / 0.06f) * (1 - smooth((e - 0.44f) / 0.08f)), t, 1.25f, m.some(4, 1) > 2, left);
            for (int k = -1; k < 2; k += 2) { float w = 0.35f * sin(t * 0.4f + k); arm(m, bx * 0.5f + sx * k * 0.6f * p, by, bz * 0.5f + sz * k * 0.6f * p, sx * k * 1.05f * p * up + vx * 0.35f * p, (0.25f + w) * p * up, sz * k * 1.05f * p * up + vz * 0.35f * p, 0, -0.18f * p, 0, 0.21f * p * up, left); }
            for (int i = 0; i < 9; i++) { float f = i / 8f, a = 1.7f * f; X[i] = -vx * p * (0.95f + 1.4f * f) + sx * p * 0.8f * sin(a * 1.4f) * f; Y[i] = foot + 0.35f * p * up * (1 - f) + 0.7f * p * f * f * up; Z[i] = -vz * p * (0.95f + 1.4f * f) + sz * p * 0.8f * sin(a * 1.4f) * f; W[i] = 0.42f * p * smooth(e * 8) * (1.02f - f); } dye(LOW, HIGH, WHITE); rope(m, 9, 9, left);
        }
        blobs(m, 0, foot + 0.4f * p, 0, 1.5f * p, 0.15f * p, e * 2.6f, 8, 3, foot, t); if (h > 0) { crown(m, 0, foot, 0, 0, 1, 0, 2.2f * p, 0.9f * p, h * 1.7f, 9, 8, 1 - smooth((h * 1.7f - 0.5f) / 0.4f)); blobs(m, 0, foot + 1.3f * p, 0, 2.3f * p, 0.27f * p, h, 18, 11, foot, t); }
    }

    /** Lumps of gel that well up round the feet and wobble, strings of it running down the body. */
    @Override public void armour(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 7) / 7), s = 0.24f + 0.08f * r;
        for (int i = 0, n = m.some(8, 5); i < n; i++) { float a = (i + 0.4f * rnd(i, 1)) * TAU / n + 0.01f * t, g = ease((t - 3 * rnd(i, 2)) / 6) * left, b = s * (0.7f + 0.6f * rnd(i, 3)) * g; jelly(m, cos(a) * r, 0.45f * b, sin(a) * r, cos(a), sin(a), 1.1f * b, 0.75f * b, 1.2f * b, 0.35f, t, i, 9, 1); }
        for (int i = 0, n = m.some(5, 3); i < n; i++) { float f = frac(t / 30 + i / (float) n), a = i * 2.4f + 0.5f; jelly(m, cos(a) * r * 0.95f, 0.2f + 1.7f * f, sin(a) * r * 0.95f, 1, 0, 0.35f * s, 0.35f * s, 0.35f * s, 0.25f, t, i + 9, 7, left * sin(PI * f)); }
    }
}
