package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSoft.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Ice Magic, after Heath Graice: hard white ice that shoots up in jagged fangs. A row of them bursts all the way to the target, hail hangs over a place and falls into it, a ball of needles closes round somebody. */
final class IceFlow implements FlowTrio {
    private static final int DEEP = 0xFF4E93CC, PALE = 0xFFF2FCFF, EDGE = 0xFFFFFFFF, COLD = 0xFFA8DCFA, FOG0 = 0xFF9FC2DC, FOG1 = 0xFFF4FBFF;

    /** One fang from its foot along d: five hard faces, a bright ridge. */
    private static void fang(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float half, int i, float left) {
        if (left < 0.03f || len(dx, dy, dz) < 0.03f) return;
        point3(m, x, y, z, dx, dy, dz, half, half * 0.62f, 0.30f, 0.72f, 5, i * 1.3f, DEEP, PALE, left);
        axes(dx, dy, dz); float ex = m.eye(0) - x, ey = m.eye(1) - y, ez = m.eye(2) - z, u = ex * F[3] + ey * F[4] + ez * F[5], v = ex * F[6] + ey * F[7] + ez * F[8], l = Math.max(0.01f, (float) Math.sqrt(u * u + v * v)); u = u / l * half * 0.95f; v = v / l * half * 0.72f;
        for (int k = 0; k < 3; k++) { float f = k == 0 ? 0.05f : k == 1 ? 0.30f : 1, r = k == 0 ? 0.70f : k == 1 ? 1.03f : 0; m.point(x + dx * f + (F[3] * u + F[6] * v) * r, y + dy * f + (F[4] * u + F[7] * v) * r, z + dz * f + (F[5] * u + F[8] * v) * r, 0.006f + half * 0.10f, alpha(EDGE, left * (k == 0 ? 0 : 0.9f))); }
        m.ribbon(RIBBON, false, 0, 0.5f);
    }
    /** Splinters that fly off and fall. */
    private static void splinters(MagicMesh m, float x, float y, float z, float r, float e, int many, int salt) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, n = m.some(many, many / 3); i < n; i++) { float d = r * (0.4f + 0.8f * rnd(i, salt)) * ease(e * 1.3f), a = i * 2.1f + e * 9 * (rnd(i, salt + 1) - 0.3f), l = r * (0.10f + 0.16f * rnd(i, salt + 2)) * (1 - e * e); point3(m, x + way(i, n, 0) * d, y + way(i, n, 1) * d + 0.3f * r * e - 1.3f * r * e * e, z + way(i, n, 2) * d, cos(a) * l, sin(a * 0.8f) * l, sin(a) * l, l * 0.30f, l * 0.12f, 0.4f, 0.6f, 4, i, DEEP, PALE, 1); }
    }

    /** Heavenly Ice Fang: fangs burst out one behind the other along the way, each longer than the last, and the greatest strikes the target; then they all break. */
    @Override public void cast(MagicMesh m, float t, float dur, float L, float p, int kind) {
        float arrive = 0.42f * dur, go = clamp(t / arrive), h = clamp((t - arrive) / (dur - arrive)), from = Math.min(0.9f, 0.25f * L), left = 1 - smooth((h - 0.42f) / 0.25f), head = mix(from, L, go);
        int n = m.some(26, 9);
        for (int i = 0; i < n; i++) {
            float f = (i + 0.5f) / n, at = mix(from, L, f), g = ease((head - at + 0.3f) / (1.3f * p)), a = i * 2.39996f, size = p * (0.50f + 0.95f * f) * (0.75f + 0.5f * rnd(i, 1)), open = 0.42f + 0.50f * rnd(i, 2); if (g < 0.03f) continue;
            fang(m, at - 0.3f * size, cos(a) * 0.06f * p, sin(a) * 0.06f * p, size * 1.25f * g, cos(a) * open * size * g, sin(a) * open * size * g, 0.21f * size * (0.5f + 0.5f * g), i, left);
        }
        if (go < 1 || left > 0) { float l = Math.min(2.4f * p, head) * smooth(t / 2.5f); fang(m, head - l, 0, 0, l + 0.25f * p * h, 0, 0, 0.30f * p, 3, left); if (go < 1) m.light(head, 0, 0, 0.7f * p, COLD, 0.7f); }
        for (int i = 0, k = m.some(9, 4); i < k; i++) { float f = (i + 0.5f) / k, a = (t - arrive * f - 1) / 13; if (a > 0 && a < 1) puff(m, mix(from, L, f), -0.15f * p - 0.2f * a, (rnd(i, 2) - 0.5f) * p, p * (0.20f + 0.34f * a), FOG0, FOG1, 0.42f * sin(PI * a), i, t); }
        if (h <= 0) return;
        for (int i = 0; i < 9; i++) { float g = ease(h * 5 - 0.08f * i), a = i * TAU / 9 + 0.3f, b = p * (0.85f + 0.55f * rnd(i, 5)); fang(m, L - 0.1f * p, 0, 0, (0.25f - 0.7f * rnd(i, 6)) * b * g, cos(a) * b * g, sin(a) * b * g, 0.16f * p, i + 40, left); }
        float e = clamp((h - 0.44f) / 0.56f); splinters(m, L, 0, 0, 1.5f * p, e, 26, 7); for (int i = 1; i < 5; i++) splinters(m, mix(from, L, i / 5f), 0, 0, 0.9f * p, e, 9, 20 + i);
        m.light(L, 0, 0, 1.3f * p, COLD, clamp(1 - h * 4)); ripple(m, L, 0, 0, 1, 0, 0, 1.5f * p, h * 2, PALE);
    }

    /** Cage of Infinite Hail: jagged pieces of ice hang all round and above, turn their points inward, and shoot down into the place one after the other; low teeth of ice stand along the rim. */
    @Override public void zone(MagicMesh m, float t, float dur, float r) {
        float in = ease(t / 10), left = 1 - smooth((t - dur + 9) / 8), s = 0.42f + 0.15f * r, high = 1.9f + 0.42f * r; if (left < 0.03f) return;
        for (int i = 0, n = m.some(33, 15); i < n; i++) {                                                               // the rim: teeth that lean outward in small groups
            int c = i / 3, w = i % 3; float a = (c + 0.35f * rnd(c, 1)) * 3 * TAU / n + (w - 1) * 0.42f * s / r, g = ease((t - 6 * rnd(i, 2)) / 7) * left, q = r * (0.94f + 0.08f * rnd(i, 3)), hi = s * (w == 1 ? 1.15f + 0.9f * rnd(c, 4) : 0.55f + 0.45f * rnd(i, 5)) * g, o = 0.40f * rnd(c, 6), d = (w - 1) * 0.55f + 0.2f * (rnd(i, 7) - 0.5f);
            fang(m, cos(a) * q, -0.05f, sin(a) * q, (cos(a) * o - sin(a) * d) * hi, hi, (sin(a) * o + cos(a) * d) * hi, s * (w == 1 ? 0.24f : 0.17f), i, 1);
        }
        for (int i = 0, n = m.some(26, 10); i < n; i++) {                                                               // the hail
            float cyc = 26 + 14 * rnd(i, 11), now = t - 8 - 26 * rnd(i, 12), turn = Math.max(0, now / cyc); int o = (int) turn * 31 + i; float f = now < 0 ? 0 : frac(turn), a = o * 2.39996f, up = 0.30f + 0.70f * rnd(o, 13), q = r * (float) Math.sqrt(1 - up * up * 0.86f);
            float hx = cos(a) * q, hy = 0.5f + high * up, hz = sin(a) * q, aim = i * 1.9f, tx = cos(aim + o) * r * 0.78f * rnd(o, 14), tz = sin(aim + o) * r * 0.78f * rnd(o, 14), fall = clamp((f - 0.62f) / 0.16f), dead = clamp((f - 0.78f) / 0.22f), grow = now < 0 ? in * ease((t - 4 * rnd(i, 3)) / 8) : f < 0.2f && turn >= 1 ? ease(f * 5) : 1, size = s * (0.55f + 0.55f * rnd(o, 15)) * grow * left;
            float dx = tx - hx, dy = -hy, dz = tz - hz, l = len(dx, dy, dz); dx /= l; dy /= l; dz /= l; float bob = 0.05f * sin(t * 0.09f + i), k = fall * fall;
            if (dead <= 0) { float x = mix(hx, tx, k), y = mix(hy, 0.05f, k) + bob * (1 - fall), z = mix(hz, tz, k); fang(m, x - dx * size, y - dy * size, z - dz * size, dx * size, dy * size, dz * size, 0.24f * size, o, 1); point3(m, x - dx * size * 0.72f, y - dy * size * 0.72f, z - dz * size * 0.72f, -dx * 0.42f * size, -dy * 0.42f * size, -dz * 0.42f * size, 0.17f * size, 0.21f * size, 0.2f, 0.8f, 5, o, DEEP, PALE, 1); if (fall > 0) m.streak(SOFT, false, x - dx * size, y - dy * size, z - dz * size, -dx * 1.3f * s, -dy * 1.3f * s, -dz * 1.3f * s, 0.10f * s, alpha(PALE, 0.7f), 0); }
            else splinters(m, tx, 0.15f, tz, 0.55f * s, dead, 6, o);
        }
        for (int i = 0, n = m.some(12, 5); i < n; i++) { float a = i * TAU / n + t * 0.010f, q = r * (0.75f + 0.2f * rnd(i, 21)); puff(m, cos(a) * q, 0.10f * s, sin(a) * q, s * (0.42f + 0.25f * rnd(i, 22)), FOG0, FOG1, 0.34f * in * left, i, t); }
    }

    /** Ice Funeral: needles close round the target from every side into one great ball of ice, it stands and glitters, then bursts. */
    @Override public void burst(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), hold = smooth((e - 0.52f) / 0.10f), left = 1 - smooth((e - 0.60f) / 0.06f), foot = -0.95f * p; int n = m.some(74, 30);
        if (left > 0.03f) for (int i = 0; i < n; i++) {
            float x = way(i, n, 0), y = way(i, n, 1), z = way(i, n, 2), g = ease((e - 0.10f * rnd(i, 1)) / 0.16f), l = p * (0.85f + 0.75f * rnd(i, 2) + (i % 7 == 0 ? 0.5f : 0)) * g * (1 + 0.10f * hold); if (y < -0.55f) l *= 0.6f; fang(m, x * 0.32f * p, y * 0.42f * p, z * 0.32f * p, x * l, y * l * 1.05f, z * l, p * (0.10f + 0.05f * rnd(i, 3)), i, left);
        }
        for (int i = 0, k = m.some(12, 6); i < k; i++) { float g = ease((e - 0.05f) / 0.2f) * left, a = i * TAU / k + 0.4f * rnd(i, 5), q = p * (0.9f + 0.4f * rnd(i, 6)), hi = p * (0.35f + 0.45f * rnd(i, 7)) * g; fang(m, cos(a) * q, foot, sin(a) * q, cos(a) * 0.5f * hi, hi, sin(a) * 0.5f * hi, 0.12f * p, i + 80, 1); }
        for (int i = 0; i < 5; i++) { float f = frac(t * 0.05f + i * 0.2f); int o = (int) (t * 0.05f + i * 0.2f) * 5 + i; m.sprite(SPARK, true, way(o % 20, 20, 0) * 1.2f * p, way(o % 20, 20, 1) * 1.2f * p, way(o % 20, 20, 2) * 1.2f * p, 0.35f * p * sin(PI * f) * left, f, EDGE); }
        float b = clamp((e - 0.60f) / 0.40f); splinters(m, 0, 0, 0, 2.1f * p, b, 60, 9);
        for (int i = 0, k = m.some(9, 5); i < k; i++) { float a = i * TAU / k; puff(m, cos(a) * p * (0.7f + 1.1f * ease(b)), foot + 0.25f * p, sin(a) * p * (0.7f + 1.1f * ease(b)), p * (0.35f + 0.25f * b), FOG0, FOG1, 0.45f * smooth(e * 6) * (1 - b), i, t); }
        if (b > 0) { ripple(m, 0, 0, 0, 0, 1, 0, 2.3f * p, b * 1.7f, PALE); m.light(0, 0, 0, 1.8f * p, COLD, clamp(1 - b * 4)); }
    }
    /** Crystal Ice Shield: clear blades of ice stand in a ring round the one who wears it and turn slowly. */
    @Override public void armour(MagicMesh m, float t, float dur, float r) {
        float on = ease(t / 8) * (1 - smooth((t - dur + 9) / 8)); if (on < 0.03f) return;
        for (int i = 0, n = m.some(11, 6); i < n; i++) { float a = i * TAU / n + t * 0.03f, q = 0.35f + 0.80f * r, hi = (0.75f + 0.45f * r) * (i % 2 == 0 ? 1 : 0.68f) * on; fang(m, cos(a) * q, 0.10f + 0.05f * sin(t * 0.1f + i), sin(a) * q, cos(a) * 0.16f * hi, hi, sin(a) * 0.16f * hi, 0.13f + 0.04f * r, i, 1); }
    }
}
