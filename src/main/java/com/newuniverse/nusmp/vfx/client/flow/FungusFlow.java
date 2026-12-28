package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSoft.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Fungus Magic, after En Ringard: Mr. Mushroom in all his forms, fat cream stems with a face, spotted caps with gills under them, and clouds of golden spores. */
final class FungusFlow implements FlowTrio {
    private static final int STEM0 = 0xFFA58A58, STEM1 = 0xFFFFF0CC, GILL0 = 0xFF6E5836, GILL1 = 0xFFC9AF80, INK = 0xFF1E1612, SPOT0 = 0xFFC4B8A4, SPOT1 = 0xFFFFFFFF, DUST0 = 0xFFB08A3E, DUST1 = 0xFFFFEDB0, GOLD = 0xFFFFD860;
    /** The caps: red like the talking one, brown like the running one, black like the heavy one, tan like the towering one. */
    private static final int[] CAP0 = {0xFF6E1414, 0xFF4A2A14, 0xFF1E1A1C, 0xFF9A7A50}, CAP1 = {0xFFE8402C, 0xFFB07840, 0xFF6A6066, 0xFFF4DDB0};

    /** One mushroom from its foot up along u, {@code s} high; {@code wide} how far its cap is open (0..1), its face to fx fz ({@code mood}: 0 none, 1 glad, 2 stern). */
    private static void mushroom(MagicMesh m, float x, float y, float z, float ux, float uy, float uz, float s, float fat, float wide, int cap, float fx, float fz, int mood, boolean rich) {
        boolean flat = cap == 1 && mood > 0;                                                                             // the running one: a cap like a dish, open to the sky
        if (s < 0.05f) return; float l = Math.max(1e-4f, len(ux, uy, uz)); ux /= l; uy /= l; uz /= l; float w = 0.21f * s * fat, top = 0.66f * s, c = s * (0.24f + 0.26f * wide) * (0.75f + 0.25f * fat), hi = s * 0.36f; int sides = rich ? 12 : 6;
        profile(); turn(0, w * 0.70f, STEM0, STEM0); turn(0.10f * s, w * 1.10f, STEM0, STEM1); turn(0.26f * s, w * 1.12f, STEM0, STEM1); turn(0.48f * s, w * 0.90f, STEM0, STEM1); turn(top, w * 0.80f, STEM0, STEM1); lathe(m, x, y, z, ux, uy, uz, sides, 0, 1);
        if (flat) { profile(); turn(top - 0.10f * s, w * 0.80f, GILL0, GILL1); turn(top + 0.04f * s, w * 1.05f, GILL0, GILL1); turn(top + 0.18f * s, c * 1.02f, GILL0, GILL1); turn(top + 0.24f * s, c * 1.08f, CAP0[cap], CAP1[cap]); turn(top + 0.23f * s, c * 0.90f, CAP0[cap], CAP1[cap]); turn(top + 0.19f * s, 0, CAP0[cap], CAP1[cap]); lathe(m, x, y, z, ux, uy, uz, sides, 0, 1); }
        else { profile(); turn(top + 0.02f * s, w * 0.75f, GILL0, GILL1); turn(top - 0.03f * s, c * 0.93f, GILL0, GILL1); turn(top - 0.05f * s, c, CAP0[cap], CAP0[cap]); turn(top + 0.02f * s, c * 1.03f, CAP0[cap], CAP1[cap]); turn(top + hi * 0.42f, c * 0.90f, CAP0[cap], CAP1[cap]); if (rich) turn(top + hi * 0.76f, c * 0.58f, CAP0[cap], CAP1[cap]); turn(top + hi * 0.93f, c * 0.27f, CAP0[cap], CAP1[cap]); turn(top + hi, 0, CAP0[cap], CAP1[cap]); lathe(m, x, y, z, ux, uy, uz, sides, 0, 1); }
        axes(ux, uy, uz); float bx = F[3], by = F[4], bz = F[5], cx = F[6], cy = F[7], cz = F[8];
        if (rich && (flat || (m.eye(0) - x) * ux + (m.eye(1) - y) * uy + (m.eye(2) - z) * uz < top)) for (int i = 0; i < 26; i++) { float a = i * TAU / 26, lo = flat ? 0.05f * s : 0.005f * s, up = flat ? 0.17f * s : -0.045f * s, wi = flat ? w * 1.08f : w * 0.85f, wo = flat ? c * 1.02f : c * 0.94f, o = cos(a), d = sin(a), ex = bx * o + cx * d, ey = by * o + cy * d, ez = bz * o + cz * d; if (ex * (m.eye(0) - x) + ez * (m.eye(2) - z) < -0.2f * s) continue; m.point(x + ux * (top + lo) + ex * wi, y + uy * (top + lo) + ey * wi, z + uz * (top + lo) + ez * wi, 0.005f * s, GILL0); m.point(x + ux * (top + up) + ex * wo, y + uy * (top + up) + ey * wo, z + uz * (top + up) + ez * wo, 0.008f * s, GILL0); m.ribbon(MOON, false, 0, 0.5f); }
        if (cap != 3 && !flat) for (int i = 0, n = m.some(rich ? 12 : 4, 3); i < n; i++) {                                         // white spots that lie on the dome
            float g = i * 2.39996f, f = 0.12f + 0.74f * (i + 0.5f) / n, q = (float) Math.sqrt(f), up = (float) Math.sqrt(Math.max(0, 1 - f)), o = cos(g), d = sin(g), rr = c * 0.97f * q, hh = top + hi * 0.96f * up, ex = bx * o + cx * d, ey = by * o + cy * d, ez = bz * o + cz * d, nx = ex * q * hi / c + ux * up, ny = ey * q * hi / c + uy * up, nz = ez * q * hi / c + uz * up, px = x + ux * hh + ex * rr, py = y + uy * hh + ey * rr, pz = z + uz * hh + ez * rr;
            if (nx * (m.eye(0) - px) + ny * (m.eye(1) - py) + nz * (m.eye(2) - pz) < 0) continue; disc(m, px, py, pz, nx, ny, nz, c * (0.10f + 0.09f * rnd(i, 7)), 0.03f * s, SPOT0, SPOT1);
        }
        if (mood > 0) {                                                                                                  // the face on the stem
            l = Math.max(1e-4f, len(fx, 0, fz)); fx /= l; fz /= l; float sx = -fz, sz = fx, q = w * 0.98f, e = mood == 1 ? 0.052f : mood == 2 ? 0.045f : 0.020f;
            for (int k = -1; k < 2; k += 2) { float gx = fx * 0.90f + sx * k * 0.42f, gz = fz * 0.90f + sz * k * 0.42f; px(m, x + ux * 0.46f * s + gx * q, y + uy * 0.46f * s, z + uz * 0.46f * s + gz * q, gx, 0.05f, gz, e * s * fat * 0.62f, e * s * 1.25f); if (mood == 2) for (int i = 0; i < 2; i++) { m.point(x + ux * s * (0.545f - 0.035f * (1 - i)) + (gx + sx * k * (i * 0.34f - 0.22f)) * q * 1.06f, y + uy * s * (0.525f + 0.045f * i), z + uz * s * 0.53f + (gz + sz * k * (i * 0.34f - 0.22f)) * q * 1.06f, 0.014f * s, INK); if (i == 1) m.ribbon(MOON, false, 0, 0.5f); } }
            if (mood == 3) { px(m, x + ux * 0.38f * s + fx * w * 1.10f, y + uy * 0.38f * s, z + uz * 0.38f * s + fz * w * 1.10f, fx, 0, fz, 0.022f * s, 0.028f * s); return; }                      // the giant: two dots and a small round mouth
            for (int i = 0; i < 9; i++) { float f = i / 8f * 2 - 1, gx = fx * (1 - 0.16f * f * f) + sx * f * 0.40f, gz = fz * (1 - 0.16f * f * f) + sz * f * 0.40f, hh = s * (mood == 1 ? 0.315f + 0.045f * f * f : 0.335f - 0.030f * f * f); m.point(x + ux * hh + gx * w * 1.09f, y + uy * hh, z + uz * hh + gz * w * 1.09f, s * (mood == 1 ? 0.028f * (1.04f - f * f) : 0.012f), INK); } m.ribbon(MOON, false, 0, 0.5f);
        }
    }
    /** A flat round spot across n. */
    private static void disc(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float r, float thick, int dark, int light) { axes(nx, ny, nz); int n = m.some(8, 5), c = shade(dark, light, F[0], F[1], F[2]); for (int k = 0; k < 2; k++) for (int i = 0; i <= n; i++) { float a = i * TAU / n, q = k == 0 ? 0 : r, h = k == 0 ? thick : -0.3f * thick; m.node(x + F[0] * h + (F[3] * cos(a) + F[6] * sin(a)) * q, y + F[1] * h + (F[4] * cos(a) + F[7] * sin(a)) * q, z + F[2] * h + (F[5] * cos(a) + F[8] * sin(a)) * q, 0.4f, 0.4f, c); } m.net(MOON, false, n + 1); }
    /** An eye: a dark oval with a spark of light in it. */
    private static void px(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float w, float h) { float l = Math.max(1e-4f, len(nx, 0, nz)), sx = -nz / l, sz = nx / l; for (int k = 0; k < 2; k++) { for (int i = 0; i <= 8; i++) { float a = i * TAU / 8, q = k; m.node(x + nx * 0.02f * h + sx * cos(a) * w * q, y + sin(a) * h * q, z + nz * 0.02f * h + sz * cos(a) * w * q, 0.4f, 0.4f, INK); } } m.net(MOON, false, 9); m.sprite(SOFT, false, x + nx * 0.6f * h + sx * 0.25f * w, y + 0.40f * h, z + nz * 0.6f * h + sz * 0.25f * w, 0.42f * w, 0, SPOT1); }
    /** An arm or a leg: a cream limb with one bend. */
    private static void limb(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float x2, float y2, float z2, float half) { FlowWet.dye(STEM0, STEM1, STEM1); for (int i = 0; i < 6; i++) { float f = i / 5f, a = (1 - f) * (1 - f), b = 2 * f * (1 - f), c = f * f; X[i] = a * x0 + b * x1 + c * x2; Y[i] = a * y0 + b * y1 + c * y2; Z[i] = a * z0 + b * z1 + c * z2; W[i] = half * (i == 5 ? 1.35f : 1); } FlowWet.rope(m, 6, 7, 1); heap(m, x2, y2, z2, half * 1.5f, 1, STEM0, STEM1, 1); }
    /** Spores: a golden cloud with bright grains that rise in it. */
    private static void spores(MagicMesh m, float x, float y, float z, float r, float high, float e, int many, int salt, float t, float thick) {
        if (thick < 0.03f) return; for (int i = 0, n = m.some(many, many / 3); i < n; i++) { float a = i * 2.4f + salt, q = r * (0.35f + 0.65f * rnd(i, salt)); puff(m, x + cos(a) * q, y + high * (0.15f + 0.75f * rnd(i, salt + 1)) * (0.5f + 0.5f * e), z + sin(a) * q, r * (0.36f + 0.24f * rnd(i, salt + 2)), DUST0, DUST1, 0.60f * thick, i, t); }
        for (int i = 0, n = m.some(many, many / 3); i < n; i++) { float f = frac(rnd(i, salt + 3) + e * 0.9f), a = i * 1.7f + salt + e, q = r * (0.3f + 0.95f * rnd(i, salt + 4)); m.light(x + cos(a) * q, y + high * 1.2f * f, z + sin(a) * q, 0.09f * r * sin(PI * f), GOLD, thick); }
    }

    /** Running Mr. Mushroom: he jumps out of a puff of dust, runs at the target with his arms swinging and throws himself into it; he goes up in a cloud of spores. */
    @Override public void cast(MagicMesh m, float t, float dur, float L, float p, int kind) {
        float arrive = 0.42f * dur, go = clamp(t / arrive), h = clamp((t - arrive) / (dur - arrive)), s = 1.55f * p * ease(t / 3), x = 0.3f * p + (L - 0.75f * p) * go, step = x * 2.6f / p, foot = -0.85f * p + 0.10f * p * Math.abs(sin(step)), gone = clamp((h - 0.12f) / 0.88f);
        for (int i = 0, n = m.some(9, 4); i < n; i++) { float q = x - (0.25f + i * 0.36f) * p; if (q > 0.2f && h < 0.6f) puff(m, q, -0.75f * p + 0.05f * p * i, 0.22f * p * sin(i * 2.4f), p * (0.26f + 0.05f * i), 0xFF86664A, 0xFFE6CFB0, 0.85f * (1 - i / (float) n) * (1 - h * 1.6f), i, t); }
        if (gone <= 0) {
            float lean = 0.24f + 1.0f * smooth(h * 8), ux = sin(lean), uy = cos(lean), y = foot + 0.28f * s, hop = 0.3f * p * smooth(h * 8), hx = x + hop, sw = sin(step);
            for (int k = -1; k < 2; k += 2) { float a = sw * k; limb(m, hx, y + 0.04f * s, k * 0.10f * s, hx + 0.16f * s * (a + 0.5f), y - 0.10f * s, k * 0.12f * s, hx + 0.26f * s * a, y - 0.27f * s + 0.10f * s * Math.max(0, -a), k * 0.11f * s, 0.045f * s); float sx = hx + ux * 0.34f * s, sy = y + uy * 0.34f * s; limb(m, sx, sy, k * 0.18f * s, sx - 0.10f * s * a - 0.04f * s, sy - 0.10f * s, k * 0.32f * s, sx - 0.22f * s * a + 0.05f * s, sy + 0.02f * s, k * 0.29f * s, 0.036f * s); }
            mushroom(m, hx, y, 0, ux, uy, 0, s, 1.05f, 0.62f, 1, 1, 0.75f, 1, true);
        } else { spores(m, L, -0.85f * p, 0, 1.15f * p * (0.45f + 0.75f * ease(gone * 1.6f)), 1.7f * p, gone, 15, 4, t, smooth(gone * 8) * (1 - smooth((gone - 0.45f) / 0.55f))); for (int i = 0, n = m.some(6, 3); i < n; i++) { float a = i * TAU / n + 0.5f, g = clamp(gone * 4 - 0.25f * (i % 3)), d = p * (0.62f + 0.25f * (i % 2)); mushroom(m, L + cos(a) * d, -0.95f * p, sin(a) * d, 0.25f * cos(a), 1, 0.25f * sin(a), p * (0.42f + 0.26f * rnd(i, 1)) * ease(g) * (1 - smooth((gone - 0.72f) / 0.28f)), 1, g, i % 3, 0, 1, 0, false); } }
        if (h > 0) ripple(m, L, 0, 0, 1, 0, 0, 1.3f * p, h * 2.4f, DUST1);
    }

    /** A ring of mushrooms: they pop out of the ground one after another, big ones with a face that looks in and small ones between them; they breathe, and at each breath golden spores rise. */
    @Override public void zone(MagicMesh m, float t, float dur, float r) {
        float s = 0.42f + 0.15f * r, left = 1 - smooth((t - dur + 9) / 8); int n = Math.max(5, Math.min(7, Math.round(3.4f + 0.7f * r))); boolean rich = m.some(4, 1) > 2;
        for (int i = 0; i < n; i++) {
            float a = i * TAU / n + 0.3f, g = (t - 1.1f * i) / 8, up = g <= 0 ? 0 : (1 + 0.28f * sin(clamp(g) * PI) * (1 - clamp(g))) * ease(g) * left, br = 1 + 0.035f * sin(t * 0.13f + i * 1.9f), c = cos(a), d = sin(a), q = r * 0.96f, hi = s * (1.75f + 0.45f * rnd(i, 1)) * up; mushroom(m, c * q, -0.03f, d * q, 0.10f * c, 1, 0.10f * d, hi * (2 - br), 1.15f * br, clamp(g * 1.4f - 0.4f), i % 4, -c, -d, i % 2 + 1, rich && n < 7 || rich && i % 2 == 0);
            float f = frac(t / 26f + i * 0.37f), on = smooth(f * 6) * (1 - smooth(f * 1.2f)) * left * smooth((t - 10) / 6); if (on > 0.03f) for (int k = 0; k < m.some(n < 6 ? 2 : 1, 1); k++) puff(m, c * q + 0.3f * s * sin(i + k * 3), hi * (0.98f + 0.35f * f) + 0.2f * s * k, d * q + 0.3f * s * cos(i + k * 3), s * (0.26f + 0.30f * f), DUST0, DUST1, 0.55f * on, i + k, t);
        }
        for (int i = 0, k = m.some(n + 2, 3); i < k; i++) { float a = (i + 0.5f) * TAU / k + 0.16f, g = ease((t - 5 - 0.5f * i) / 7) * left, q = r * (0.80f + 0.24f * rnd(i, 3)); mushroom(m, cos(a) * q, 0, sin(a) * q, 0.3f * (rnd(i, 4) - 0.5f), 1, 0.3f * (rnd(i, 5) - 0.5f), s * (0.40f + 0.35f * rnd(i, 6)) * g, 0.85f, g, (i + 1) % 3, 0, 1, 0, false); }
        for (int i = 0, k = m.some(26, 9); i < k; i++) { float f = frac(t * 0.011f * (0.7f + 0.6f * rnd(i, 8)) + rnd(i, 9)), a = i * 2.4f + 0.5f * sin(t * 0.03f + i), q = r * (0.35f + 0.65f * (float) Math.sqrt(rnd(i, 10))); m.light(cos(a) * q, 2.6f * s * f, sin(a) * q, 0.10f * s * sin(PI * f), GOLD, left * smooth(t / 12)); }
    }

    /** Towering Mr. Mushroom: the ground heaves and he shoots up out of it, the target between his legs; he throws his arms wide, swells and bursts into a great cloud of spores. */
    @Override public void burst(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), foot = -0.95f * p, g = clamp(e / 0.20f), up = ease(g) * (1 + 0.16f * sin(g * PI)), swell = smooth((e - 0.44f) / 0.10f), gone = clamp((e - 0.54f) / 0.46f);
        for (int i = 0, n = m.some(12, 6); i < n; i++) { float a = i * TAU / n, k = clamp(e * 2.2f), d = p * (0.9f + 0.9f * ease(k)); rock(m, cos(a) * d, foot + p * (1.5f * k - 1.9f * k * k), sin(a) * d, p * 0.13f * (1 - k * k), i + k * 5, 0xFF3E2A18, 0xFF9A7448); }
        if (gone <= 0) {
            float vx = m.eye(0), vz = m.eye(2), l = Math.max(1e-3f, len(vx, 0, vz)); vx /= l; vz /= l; float sx = -vz, sz = vx, s = 3.1f * p * up, hip = foot + 1.55f * p * up, fat = 1.15f + 0.25f * swell, wave = 0.18f * sin(t * 0.5f) * up, w = 0.21f * s * fat;
            for (int k = -1; k < 2; k += 2) {
                limb(m, sx * k * 0.45f * w, hip + 0.12f * s, sz * k * 0.45f * w, sx * k * 1.05f * p, hip - 0.3f * p, sz * k * 1.05f * p, sx * k * 1.12f * p, foot + 0.10f * p, sz * k * 1.12f * p, 0.26f * p * up);
                for (int i = -1; i < 2; i++) heap(m, sx * k * 1.12f * p + vx * 0.38f * p + sx * i * 0.17f * p, foot + 0.07f * p, sz * k * 1.12f * p + vz * 0.38f * p + sz * i * 0.17f * p, 0.13f * p * up, 1, STEM0, STEM1, 1);
                float ay = hip + 0.40f * s; limb(m, sx * k * 0.8f * w, ay, sz * k * 0.8f * w, sx * k * 1.7f * w, ay - 0.05f * s, sz * k * 1.7f * w, sx * k * (2.35f * w), ay + s * (0.13f + wave * k), sz * k * 2.35f * w, 0.115f * p * up);
            }
            mushroom(m, 0, hip, 0, 0, 1, 0, s, fat, 0.25f + clamp(e * 5 - 0.3f), 3, vx, vz, 3, true);
            for (int i = 0, n = m.some(7, 4); i < n; i++) { float a = i * TAU / n + 0.2f, k = ease((e - 0.10f - 0.012f * i) / 0.14f), d = p * (1.55f + 0.35f * (i % 2)); mushroom(m, cos(a) * d, foot, sin(a) * d, 0.22f * cos(a), 1, 0.22f * sin(a), p * (0.5f + 0.4f * rnd(i, 1)) * k, 1, k, i % 3, 0, 1, 0, false); }
        } else { float th = smooth(gone * 9) * (1 - smooth((gone - 0.35f) / 0.65f)); spores(m, 0, foot, 0, p * (1.0f + 1.0f * ease(gone * 1.5f)), 3.4f * p, gone, 24, 9, t, th); for (int i = 0, n = m.some(12, 5); i < n; i++) { float a = i * 2.4f, d = p * (0.4f + 2.2f * ease(gone) * (0.5f + 0.6f * rnd(i, 2))), y = Math.max(foot + 0.05f * p, p * (1.4f + 1.4f * rnd(i, 3)) + p * (1.6f * gone - 6.0f * gone * gone)); disc(m, cos(a) * d, y, sin(a) * d, cos(a + gone * 8), 0.6f, sin(a + gone * 8), p * 0.24f * (0.6f + 0.6f * rnd(i, 4)) * (1 - gone), 0.05f * p, i % 2 == 0 ? CAP0[3] : STEM0, i % 2 == 0 ? CAP1[3] : STEM1); } }
    }

    /** Small mushrooms that pop up round the feet, spores rising between them. */
    @Override public void armour(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 7) / 7), s = 0.24f + 0.08f * r;
        for (int i = 0, n = m.some(9, 5); i < n; i++) { float a = (i + 0.4f * rnd(i, 1)) * TAU / n, g = (t - 3 * rnd(i, 2)) / 6, up = g <= 0 ? 0 : (1 + 0.3f * sin(clamp(g) * PI) * (1 - clamp(g))) * ease(g) * left; mushroom(m, cos(a) * r, -0.02f, sin(a) * r, 0.18f * cos(a), 1, 0.18f * sin(a), s * (1.0f + 1.0f * rnd(i, 3)) * up, 1, clamp(g), i % 4, 0, 1, 0, false); }
        for (int i = 0, n = m.some(12, 5); i < n; i++) { float f = frac(t * 0.018f * (0.7f + 0.6f * rnd(i, 5)) + rnd(i, 6)), a = i * 2.4f + 0.02f * t; m.light(cos(a) * r, 1.9f * f, sin(a) * r, 0.09f * sin(PI * f), GOLD, left * smooth(t / 6)); }
    }
}
