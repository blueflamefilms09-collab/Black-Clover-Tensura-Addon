package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Mirror Magic, after Gauche: mirrors of many shapes in worked golden frames, and the thick white and violet light they throw. Reflect Ray, Mirror Array with its bouncing light, Large Reflect Refrain. */
final class MirrorFlow implements FlowTrio {
    private static final int WHITE = 0xFFFFFFFF, RAY = 0xFFFBF7FF, VIOLET = 0xFFA583FF, FRAME0 = 0xFF6A431B, FRAME1 = 0xFFFFD98A, GLASS0 = 0xFF6E8CB6, GLASS1 = 0xFFE9F5FF, SHARD0 = 0xFF86A4CC;
    private static float ou, ov;

    /** The outline of a mirror at the angle a: oval, round, diamond, tall with cut corners, drop. */
    private static void outline(int kind, float a) {
        float c = cos(a), s = sin(a);
        switch (kind) { case 1 -> { ou = 0.80f * c; ov = 0.80f * s; } case 2 -> { float q = 1 / (Math.abs(c) / 0.68f + Math.abs(s) / 1.02f); ou = c * q; ov = s * q; } case 3 -> { float q = 1 / Math.max(Math.max(Math.abs(c) / 0.56f, Math.abs(s) / 0.92f), (Math.abs(c) / 0.56f + Math.abs(s) / 0.92f) / 1.55f); ou = c * q; ov = s * q; } case 4 -> { ou = 0.66f * c * (1 - 0.55f * s); ov = 0.95f * s; } default -> { ou = 0.70f * c; ov = s; } }
    }
    /** A mirror at x y z that looks along n (not straight up): {@code s} its half height. */
    private static void mirror(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float s, int kind, boolean rich, float left) {
        if (s < 0.03f || left < 0.04f) return; float l = Math.max(1e-4f, len(nx, ny, nz)); nx /= l; ny /= l; nz /= l; l = Math.max(1e-4f, len(nx, 0, nz)); float sx = nz / l, sz = -nx / l, ux = ny * sz, uy = nz * sx - nx * sz, uz = -ny * sx; int n = Math.max(8, m.some(rich ? 24 : 16, 8)); if (uy < 0) { ux = -ux; uy = -uy; uz = -uz; }
        float side = nx * (m.eye(0) - x) + ny * (m.eye(1) - y) + nz * (m.eye(2) - z) < 0 ? -1 : 1;
        for (int k = 0; k < 3; k++) for (int i = 0; i <= n; i++) { outline(kind, i % n * TAU / n); float q = k == 0 ? 0 : k == 1 ? 0.55f : 0.97f, u = ou * q, v = ov * q; m.node(x + (sx * u + ux * v) * s, y + (uy * v) * s, z + (sz * u + uz * v) * s, 0.4f, 0.4f, alpha(blend(GLASS0, GLASS1, clamp(0.42f + 0.50f * v + 0.32f * u * side)), left)); }
        m.net(MOON, false, n + 1);
        for (int k = 0; k < (rich ? 2 : 1); k++) { float o = 0.02f * s * side; for (int i = 0; i < 4; i++) { float f = i / 3f, v = -0.34f + 0.86f * f - 0.24f * k, u = (-0.30f + 0.42f * f + 0.24f * k) * side; m.point(x + (sx * u + ux * v) * s + nx * o, y + uy * v * s + ny * o, z + (sz * u + uz * v) * s + nz * o, (k == 0 ? 0.085f : 0.03f) * s * (i % 3 == 0 ? 0.3f : 1), alpha(WHITE, 0.95f * left)); } m.blade(MOON, false, 0, 0.5f, sx, 0, sz); }      // the light that slides over the glass
        for (int i = 0; i <= n; i++) {
            float a = i % n * TAU / n; outline(kind, a); float u = ou, v = ov, q = Math.max(1e-3f, (float) Math.sqrt(u * u + v * v)), b = (rich ? 0.085f + 0.018f * cos(a * 8) : 0.085f) * s; u /= q; v /= q;
            for (int j = 0; j <= 4; j++) { float g = j % 4 * TAU / 4, c = cos(g), d = sin(g) * 0.8f, ox = (sx * u + ux * v) * c + nx * d, oy = uy * v * c + ny * d, oz = (sz * u + uz * v) * c + nz * d, px = x + (sx * ou + ux * ov) * s + ox * b, py = y + uy * ov * s + oy * b, pz = z + (sz * ou + uz * ov) * s + oz * b; FlowWet.dye(FRAME0, FRAME1, WHITE); m.node(px, py, pz, 0.4f, 0.4f, FlowWet.wet(m, px, py, pz, ox, oy, oz, left)); }
        }
        m.net(MOON, false, 5);
        if (!rich) return;
        for (int i = 0; i < 8; i++) { outline(kind, i * TAU / 8 + PI / 2); boolean top = i == 0 || i == 4; float u = ou * 1.03f, v = ov * 1.03f, d = (top ? 0.34f : 0.17f) * s; point3(m, x + (sx * u + ux * v) * s, y + uy * v * s, z + (sz * u + uz * v) * s, (sx * ou + ux * ov) * d, uy * ov * d, (sz * ou + uz * ov) * d, 0.075f * s * (top ? 1.4f : 1), 0.05f * s, 0.35f, 0.7f, 4, 0, FRAME0, FRAME1, left); }
        for (int k = -1; k < 2; k += 2) { outline(kind, PI / 2 + 0.34f * k); point3(m, x + (sx * ou + ux * ov) * s, y + uy * ov * s, z + (sz * ou + uz * ov) * s, (sx * -k * 0.6f + ux) * 0.24f * s, uy * 0.24f * s, (sz * -k * 0.6f + uz) * 0.24f * s, 0.07f * s, 0.05f * s, 0.35f, 0.7f, 4, 0, FRAME0, FRAME1, left); }
    }

    /** A ray of light between two points: white with a violet rim and a violet glow. */
    private static void ray(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float r, float t, float left) {
        if (r < 0.01f || left < 0.04f) return; int n = 6; for (int i = 0; i < n; i++) { float f = i / (n - 1f); m.point(mix(x0, x1, f), mix(y0, y1, f), mix(z0, z1, f), r * 2.1f, alpha(VIOLET, 0.55f * left)); } m.ribbon(SOFT, false, 0, 0.5f);
        for (int i = 0; i < n; i++) { float f = i / (n - 1f); X[i] = mix(x0, x1, f); Y[i] = mix(y0, y1, f); Z[i] = mix(z0, z1, f); W[i] = r * (1 + 0.07f * sin(t * 1.9f + i * 2)); } rimmed(m, n, r > 0.2f ? 12 : 6, RAY, VIOLET, left);
    }
    /** Broken glass that flies, turns, flashes and falls. */
    private static void shards(MagicMesh m, float x, float y, float z, float reach, float size, float e, int many, int salt, float ground) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, n = m.some(many, many / 3); i < n; i++) { float d = reach * (0.3f + 0.9f * rnd(i, salt)) * ease(e * 1.3f), py = Math.max(ground + 0.03f, y + way(i, n, 1) * d * 0.8f + reach * (0.8f * e - 2.3f * e * e)), a = i * 1.7f + e * 11, l = size * (0.7f + 1.1f * rnd(i, salt + 1)) * (1 - smooth((e - 0.75f) / 0.25f)); point3(m, x + way(i, n, 0) * d, py, z + way(i, n, 2) * d, cos(a) * l, sin(a * 1.3f) * l, sin(a) * l, 0.36f * l, 0.12f * l, 0.35f, 0.10f, 4, a, i % 5 == 0 ? FRAME0 : SHARD0, i % 5 == 0 ? FRAME1 : WHITE, 1); }
    }
    /** Light that is thrown back from a place in thin rays. */
    private static void splash(MagicMesh m, float x, float y, float z, float bx, float by, float bz, float reach, float e, int many) { float k = 1 - smooth((e - 0.35f) / 0.65f); if (e <= 0 || k < 0.03f) return; for (int i = 0, n = m.some(many, many / 2); i < n; i++) { float l = reach * ease(e * 2.4f) * (0.6f + 0.6f * rnd(i, 3)); point3(m, x, y, z, (way(i, n, 0) + bx) * l, (way(i, n, 1) + by) * l, (way(i, n, 2) + bz) * l, 0.055f * reach * k, 0.09f * reach * k, 0.2f, 1, 4, i, VIOLET, WHITE, 1); } }

    /** Reflect Ray: a mirror as high as a man opens over the caster's shoulder, fills with light and throws a thick ray that breaks on the target in all directions. */
    @Override public void cast(MagicMesh m, float t, float dur, float L, float p, int kind) {
        float arrive = 0.42f * dur, h = clamp((t - arrive) / (dur - arrive)), open = ease(t / (0.45f * arrive)), fire = clamp((t - 0.45f * arrive) / (0.55f * arrive)), out = 1 - smooth((h - 0.55f) / 0.35f), x = 0.25f * p, y = 0.62f * p, z = 0.62f * p, l = Math.max(0.1f, len(L - x, y, z)), dx = (L - x) / l, dy = -y / l, dz = -z / l, thin = 1 - smooth((h - 0.22f) / 0.40f), r = 0.30f * p * smooth(fire * 4) * thin;
        mirror(m, x, y, z, dx, dy, dz, 0.80f * p * open * out, 0, true, 1);
        if (t > 0.2f * arrive && thin > 0.05f) { m.light(x + dx * 0.12f * p, y + dy * 0.12f * p, z + dz * 0.12f * p, 0.9f * p * smooth((t / arrive - 0.2f) * 4), 0xFFD6C4FF, thin); }
        if (fire <= 0 || thin < 0.04f) { shards(m, x, y, z, 0.8f * p, 0.18f * p, clamp((h - 0.55f) / 0.45f), 14, 4, -1.6f * p); return; }
        float f = 0.05f * p, g = f + (l - f) * smooth(fire); ray(m, x + dx * f, y + dy * f, z + dz * f, x + dx * g, y + dy * g, z + dz * g, r, t, 1);
        for (int i = 0, n = m.some(3, 1); i < n; i++) { float k = frac(t * 0.13f + i / (float) n) * g, q = 1.75f * r; hoop(m, x + dx * k, y + dy * k, z + dz * k, dx, dy, dz, q, 0.10f * r, 0.10f * r, 0, 16, VIOLET, WHITE, 1); }
        if (h <= 0) return; float e = clamp(h * 1.9f);
        splash(m, L, 0, 0, -0.35f, 0.1f, 0, 1.7f * p, e, 15); m.light(L - 0.2f * p, 0, 0, 1.5f * p, 0xFFD6C4FF, thin); ripple(m, L, 0, 0, dx, dy, dz, 2.0f * p, h * 2.2f, VIOLET); sparks(m, L, 0, 0, 1.6f * p, e, 16, 6, WHITE, VIOLET);
        shards(m, x, y, z, 0.8f * p, 0.18f * p, clamp((h - 0.55f) / 0.45f), 14, 4, -1.6f * p);
    }

    /** Mirror Array: mirrors of all shapes hang in a ring and look inwards, and a ray jumps from one to the next, faster than it can be followed. */
    @Override public void zone(MagicMesh m, float t, float dur, float r) {
        float s = 0.42f + 0.15f * r, end = smooth((t - dur + 9) / 9), broke = clamp((t - dur + 9) / 9); int n = Math.max(6, Math.min(8, Math.round(4 + 1.0f * r))), step = n / 2 - 1; boolean rich = m.some(4, 1) > 2;
        for (int i = 0; i < n; i++) {
            float g = ease((t - 1.0f * i) / 7), a = i * TAU / n + PI / 2 + PI / n, c = cos(a), d = sin(a), y = s * (1.45f + 0.62f * (i % 2 == 0 ? -0.5f : 0.75f)) + 0.07f * s * sin(t * 0.09f + i * 2); if (g <= 0) continue;
            if (broke < 0.25f) mirror(m, c * r, y, d * r, -c, -0.12f, -d, 0.72f * s * g, i * 2 % 5 == 1 ? 1 : (i * 2) % 5, rich, 1); shards(m, c * r, y, d * r, 1.2f * s, 0.24f * s, clamp((broke - 0.25f) / 0.75f), 9, i, 0);
        }
        if (t < 10 || broke > 0) return; float run = (t - 10) / 1.6f; int at = (int) run;
        for (int k = 0, w = m.some(5, 2); k < w; k++) {                                                                  // the last few jumps still glow
            int j = at - k; if (j < 0) break; float age = (run - at + k) / w, a0 = (j * step % n) * TAU / n + PI / 2 + PI / n, a1 = ((j + 1) * step % n) * TAU / n + PI / 2 + PI / n, f = k == 0 ? smooth((run - at) * 1.4f) : 1; int i0 = j * step % n, i1 = (j + 1) * step % n;
            float y0 = s * (1.45f + 0.62f * (i0 % 2 == 0 ? -0.5f : 0.75f)), y1 = s * (1.45f + 0.62f * (i1 % 2 == 0 ? -0.5f : 0.75f)), x0 = cos(a0) * r * 0.97f, z0 = sin(a0) * r * 0.97f, x1 = cos(a1) * r * 0.97f, z1 = sin(a1) * r * 0.97f, thick = 0.085f * s * (1 - age) + 0.01f;
            ray(m, x0, y0, z0, mix(x0, x1, f), mix(y0, y1, f), mix(z0, z1, f), thick, t, 1); if (k == 0) { m.light(x0, y0, z0, 0.6f * s, 0xFFD6C4FF, 1 - f); if (f > 0.8f) splash(m, x1, y1, z1, -cos(a1) * 0.6f, 0, -sin(a1) * 0.6f, 0.6f * s, 0.3f, 6); }
        }
    }

    /** Large Reflect Refrain: mirrors open on every side of the target and look at him; each throws its ray at once, then all the glass breaks. */
    @Override public void burst(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), shoot = clamp((e - 0.20f) / 0.10f), thin = 1 - smooth((e - 0.40f) / 0.14f), broke = clamp((e - 0.50f) / 0.50f), foot = -0.95f * p; int n = Math.max(5, m.some(9, 5)); boolean rich = m.some(4, 1) > 2;
        for (int i = 0; i < n; i++) {
            float a = i * TAU / n + 0.3f, up = i % 3 == 0 ? 0.95f : i % 3 == 1 ? 0.30f : -0.18f, c = cos(a) * (float) Math.sqrt(1 - up * up * 0.8f), d = sin(a) * (float) Math.sqrt(1 - up * up * 0.8f), q = 2.15f * p, g = ease((e - 0.012f * i) / 0.13f), x = c * q, y = up * q + 0.25f * p, z = d * q, s = (0.62f + 0.12f * (i % 2)) * p * g;
            if (broke <= 0) mirror(m, x, y, z, -x, -y, -z, s, i % 5, rich && i % 3 == 1, 1); else shards(m, x, y, z, 1.3f * p, 0.28f * p, broke, 9, i, foot);
            if (shoot > 0 && thin > 0.04f) { float f = smooth(shoot); ray(m, x * 0.98f, y * 0.98f, z * 0.98f, x * (1 - f), y * (1 - f), z * (1 - f), 0.13f * p * thin, t + i, 1); }
            else if (e < 0.2f) m.light(x * 0.95f, y * 0.95f, z * 0.95f, 0.5f * p, 0xFFD6C4FF, smooth((e - 0.10f) * 10));
        }
        if (shoot >= 1) { float k = clamp((e - 0.30f) / 0.40f); splash(m, 0, 0, 0, 0, 0.15f, 0, 2.0f * p, k, 18); if (thin > 0.05f) m.light(0, 0, 0, 2.0f * p, 0xFFD6C4FF, thin); ripple(m, 0, 0, 0, 0, 1, 0, 3.0f * p, k * 1.3f, VIOLET); sparks(m, 0, 0, 0, 2.2f * p, k, 18, 8, WHITE, VIOLET); }
    }

    /** Small mirrors that hang round the body, look outwards and flash. */
    @Override public void armour(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 7) / 7), s = 0.24f + 0.08f * r;
        for (int i = 0, n = m.some(6, 4); i < n; i++) { float a = i * TAU / n + t * 0.02f, g = ease((t - i) / 7) * left, c = cos(a), d = sin(a), y = 0.95f + 0.35f * (i % 2) + 0.06f * sin(t * 0.09f + i * 2); mirror(m, c * r, y, d * r, c, 0.05f, d, 1.15f * s * g, i % 5, m.some(4, 1) > 2 && i % 2 == 0, 1); m.light(c * r * 1.03f, y, d * r * 1.03f, 0.9f * s, VIOLET, 0.6f * g * clamp(1 - 4 * frac(t / 24 + i * 0.37f))); }
    }
}
