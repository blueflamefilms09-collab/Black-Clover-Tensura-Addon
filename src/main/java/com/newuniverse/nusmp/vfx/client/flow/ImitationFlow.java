package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowWet.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Copy (Imitation) Magic: whatever is done is done again. Pages on which the writing copies itself, and pale doubles of a person, see-through, that make the same move a moment later. {@code glow} is the magic that is being copied. */
final class ImitationFlow implements FlowTrio {
    private static final int SILD = 0xFF3C4A78, SIL = 0xFFF0F5FF, PAPERD = 0xFFA88A58, PAPER = 0xFFFFF6DC, INK = 0xFF35265C;
    private final int glow;
    ImitationFlow() { this(0xFF8FA8FF); }
    ImitationFlow(int glow) { this.glow = glow | 0xFF000000; }

    /** A page: its middle, the way it looks (n), its up (u), half its width and height, how far it curls and how much is written. */
    private void page(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float ux, float uy, float uz, float wide, float high, float curl, float written, int salt) {
        if (high < 0.03f) return; float sx = uy * nz - uz * ny, sy = uz * nx - ux * nz, sz = ux * ny - uy * nx, side = nx * (m.eye(0) - x) + ny * (m.eye(1) - y) + nz * (m.eye(2) - z) >= 0 ? 1 : -1; int rows = m.some(6, 2);
        for (int i = 0; i <= rows; i++) for (int k = 0; k < 3; k++) { float f = i * 2f / rows - 1, e = k - 1, b = curl * (f * f - 0.3f) * high + 0.10f * wide * e * e, tilt = -2 * curl * f; int c = blend(blend(PAPER, shade(PAPERD, PAPER, side * (nx + ux * tilt), side * (ny + uy * tilt), side * (nz + uz * tilt)), 0.62f), PAPERD, (k == 1 ? 0 : 0.25f) + (i == 0 || i == rows ? 0.2f : 0)); m.node(x + sx * e * wide - ux * f * high + nx * b, y + sy * e * wide - uy * f * high + ny * b, z + sz * e * wide - uz * f * high + nz * b, 0.4f, 0.4f, c); } m.net(MOON, false, 3);
        for (int i = 0, n = m.some(7, 2); i < n; i++) { float f = -0.72f + 1.45f * i / n, go = clamp(written * n - i); if (go < 0.05f) continue; float b = curl * (f * f - 0.3f) * high + 0.03f * high * side + 0.02f * side, from = -0.74f, to = mix(from, 0.74f - 0.5f * (i % 3 == 2 ? 1 : 0.3f * rnd(i, salt)), go), h = 0.036f * high; for (int k = 0; k < 4; k++) { float e = k % 2 == 0 ? from : to, g = f + (k < 2 ? -h : h) / high, q = b + 0.10f * wide * e * e; m.node(x + sx * e * wide - ux * g * high + nx * q, y + sy * e * wide - uy * g * high + ny * q, z + sz * e * wide - uz * g * high + nz * q, 0.4f, 0.4f, go < 1 && k % 2 == 1 ? glow : INK); } m.net(MOON, false, 2); }
    }

    private static final float[] SIZE = {4, 4, 4, 4, 6, 2, 2, 6, 2, 2, 6, 2, 2, 6, 2, 2, 6, 2}, PLACE = {0, 28, 0, 18, 6, 18, -6, 18, 2, 6, -2, 6};
    /** A see-through double of a person: feet at x, y, z, looks along (c, d); {@code tall} its height, {@code arm} and {@code step} how arms and legs swing. */
    private void twin(MagicMesh m, float x, float y, float z, float c, float d, float tall, float arm, float step, float left) {
        if (left < 0.04f || tall < 0.1f) return; float w = tall / 32;
        for (int b = 0; b < 6; b++) {
            float swing = b == 2 ? arm : b == 3 ? arm * 0.6f : b == 4 ? step : b == 5 ? -step : 0, cs = cos(swing), sn = sin(swing), side = b < 2 ? 0 : PLACE[b * 2] , mid = PLACE[b * 2 + 1], hinge = b < 2 ? mid : mid + 6;
            for (int f = 0; f < 6; f++) {
                int g = f / 2; float s = f % 2 == 0 ? 1 : -1, lx = g == 0 ? s : 0, ly = g == 1 ? s : 0, lz = g == 2 ? s : 0, py = ly * cs - lz * sn, pz = lz * cs + ly * sn, nx = -d * lx + c * pz, nz = c * lx + d * pz, oy = mid - hinge, cy = hinge + oy * cs, cz = oy * sn, mx = x + w * (-d * side + c * cz), my = y + w * cy, mz = z + w * (c * side + d * cz);
                if (nx * (m.eye(0) - mx) + py * (m.eye(1) - my) + nz * (m.eye(2) - mz) < 0) continue; int col = blend(shade(SILD, SIL, nx, py, nz), glow, 0.38f);
                for (int k = 0; k < 4; k++) { float u = k % 2 == 0 ? -1 : 1, v = k < 2 ? -1 : 1, ax = (g == 0 ? s : u) * SIZE[b * 3], ay = (g == 1 ? s : g == 0 ? u : v) * SIZE[b * 3 + 1], az = (g == 2 ? s : v) * SIZE[b * 3 + 2], ry = ay * cs - az * sn, rz = az * cs + ay * sn; m.node(mx + w * (-d * ax + c * rz), my + w * ry, mz + w * (c * ax + d * rz), 0.5f, 0.5f, alpha(ay > 0 ? blend(col, SIL, 0.35f) : col, left * 0.72f)); } m.net(SOFT, false, 2);
            }
        }
        m.halo(x, y + 0.55f * tall, z, 0.3f * tall, 0.62f * tall, alpha(glow, 0.30f * left));
    }
    /** What is thrown: a lance with flat sides. */
    private void lance(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float l, float left, boolean real) {
        if (l < 0.05f || left < 0.04f) return; if (real) { point3(m, x, y, z, dx * l, dy * l, dz * l, 0.13f * l, 0.03f * l, 0.62f, 1, 6, 0, SILD, SIL, 1); point3(m, x, y, z, -dx * 0.5f * l, -dy * 0.5f * l, -dz * 0.5f * l, 0.07f * l, 0.03f * l, 0.3f, 1, 5, 0, SILD, blend(glow, SIL, 0.4f), 1); } else crystal(m, x - dx * 0.4f * l, y - dy * 0.4f * l, z - dz * 0.4f * l, dx * 1.4f * l, dy * 1.4f * l, dz * 1.4f * l, 0.12f * l, 0, glow, SIL, left);
        m.streak(SOFT, false, x, y, z, -dx * 1.9f * l, -dy * 1.9f * l, -dz * 1.9f * l, 0.17f * l, alpha(glow, 0), alpha(glow, 0.7f * left)); m.streak(SOFT, false, x, y, z, -dx * 1.3f * l, -dy * 1.3f * l, -dz * 1.3f * l, 0.06f * l, alpha(SIL, 0), alpha(SIL, 0.9f * left));
    }

    /** Delayed Echo: a lance flies, and beside the caster two pale doubles throw the same lance again, one beat later each. */
    @Override public void cast(MagicMesh m, float t, float dur, float L, float p, int kind) {
        float arrive = 0.42f * dur, late = 0.13f * dur;
        if (L > 2) for (int k = 1; k <= 2; k++) { float side = k == 1 ? -1.15f : 1.15f, on = smooth((t - 0.6f * late * k) / 2.5f) * (1 - smooth((t - 0.62f * dur) / (0.2f * dur))), throwing = clamp((t - late * k) / (0.10f * dur)); twin(m, -0.15f, -1.45f, side, 1, 0, 1.85f, 2.9f - 1.7f * ease(throwing), 0.35f, on); }
        for (int k = 2; k >= 0; k--) {
            float at = t - late * k, go = clamp(at / arrive), h = clamp((at - arrive) / (dur - arrive)); if (go <= 0) continue; float z0 = k == 0 ? 0 : k == 1 ? -1.0f : 1.0f, y0 = k == 0 ? 0 : 0.35f, f = go * (0.6f + 0.4f * go); if (L <= 2) z0 *= 0.7f; float dx = L, dy = -y0, dz = -z0, l = len(dx, dy, dz), s = 0.95f * p * smooth(go * 6) * (1 - smooth((h - 0.06f) / 0.14f)); dx /= l; dy /= l; dz /= l; lance(m, L * f, y0 * (1 - f), z0 * (1 - f), dx, dy, dz, s, k == 0 ? 1 : 0.85f, k == 0);
            if (h > 0) { ripple(m, L - 0.2f * p, 0, 0, dx, dy, dz, (1.7f - 0.25f * k) * p, h * 2.3f, k == 0 ? glow : blend(glow, SIL, 0.5f)); m.light(L, 0, 0, 0.9f * p, glow, 0.9f * clamp(1 - h * 6)); sparks(m, L, 0, 0, 1.4f * p, h * 2.0f, 9, 3 + k, SIL, glow); }
        }
        float h = clamp((t - arrive) / (dur - arrive)); if (h > 0) for (int i = 0, n = m.some(9, 3); i < n; i++) { float g = clamp((h - 0.02f * i) * 1.15f), a = i * 2.4f, q = p * (0.35f + 1.15f * ease(g)), y = p * (0.2f + 1.1f * sin(PI * clamp(g * 1.1f)) * (0.5f + rnd(i, 2)) - 1.0f * g * g), b = a + 3.5f * g, c = cos(b), d = sin(b), tip = 0.9f * sin(g * 7 + i); page(m, L + cos(a) * q, y, sin(a) * q, c * cos(tip), sin(tip), d * cos(tip), -c * sin(tip), cos(tip), -d * sin(tip), 0.15f * p, 0.21f * p * smooth(g * 8) * (1 - smooth((g - 0.72f) / 0.28f)), 0.35f * sin(g * 9 + i), 1, i); }
    }

    /** Hall of Echoes: tall pages stand round in a ring and write themselves full, line by line, one after the other; between them doubles walk, all in the same step. */
    @Override public void zone(MagicMesh m, float t, float dur, float r) {
        float over = clamp((t - dur + 9) / 9), left = 1 - smooth(over), s = 0.42f + 0.15f * r; if (left < 0.03f) return; int n = Math.max(6, Math.min(m.some(12, 6), Math.round(2.6f * r)));
        hoop(m, 0, 0.05f * s, 0, 0, 1, 0, 0.99f * r * ease(t / 7), 0.05f * s, 0.05f * s * left, 0, m.some(44, 14), SILD, SIL, 1); hoop(m, 0, 0.04f * s, 0, 0, 1, 0, 0.86f * r * ease(t / 7), 0.025f * s, 0.04f * s * left, 0, m.some(44, 14), SILD, glow, 1);
        for (int i = 0; i < n; i++) { float a = i * TAU / n + 0.006f * t, c = cos(a), d = sin(a), g = ease((t - 0.8f * i) / 7) * left, write = frac(t / 46 - i / (float) n), y = s * (1.10f + 0.07f * sin(t * 0.13f + i * 1.3f)); page(m, c * 0.97f * r, y * g, d * 0.97f * r, -c, 0.10f, -d, 0.10f * -c, 1, 0.10f * -d, 0.50f * s * g, 0.76f * s * g, 0.10f * sin(t * 0.11f + i), write < 0.8f ? write / 0.8f * 1.05f : 1, i); }
        int k = m.some(r > 2.4f ? 5 : 3, 2); float w = r > 2.4f ? 0.62f : 0.70f; for (int i = 0; i < k; i++) { float a = i * TAU / k - 0.020f * t, c = cos(a), d = sin(a), g = smooth((t - 6 - 2 * i) / 6) * left; twin(m, c * w * r, 0.04f, d * w * r, d, -c, 1.75f * Math.min(1.25f, 0.55f + 0.45f * s) * (0.7f + 0.3f * g), 0.8f * sin(t * 0.22f), 0.6f * sin(t * 0.22f), g * 0.85f); }
        for (int i = 0; i < 3; i++) { float e = frac(t / 40 + i * 0.12f); ripple(m, 0, 0.10f * s, 0, 0, 1, 0, 0.9f * r, e * 1.3f, alpha(i == 0 ? glow : SIL, left * (0.8f - 0.2f * i) * smooth((t - 8) / 5))); }
    }

    /** Perfect Reproduction: out of the one step six, to all sides, all with the same move; the pages of the book go up round them, and the blow comes three times. */
    @Override public void burst(MagicMesh m, float t, float dur, float p) {
        float h = clamp(t / dur), foot = -0.95f * p, out = ease(h * 2.4f), gone = smooth((h - 0.52f) / 0.34f); m.light(0, 0, 0, 1.4f * p, glow, clamp(1 - h * 5));
        for (int i = 0; i < 3; i++) ripple(m, 0, foot + 0.06f * p, 0, 0, 1, 0, (2.9f - 0.3f * i) * p, (h - 0.11f * i) * 2.0f, i == 0 ? glow : blend(glow, SIL, 0.45f));
        for (int i = 0, n = m.some(6, 3); i < n; i++) { float a = i * TAU / n + 0.3f, c = cos(a), d = sin(a), q = p * (0.15f + 1.55f * out); twin(m, c * q, foot, d * q, c, d, 1.75f * p * (0.75f + 0.25f * out), 2.6f - 1.5f * ease((h - 0.16f) * 5), 0.7f * (1 - 0.4f * out), smooth(h * 10) * (1 - gone)); float l = clamp((h - 0.22f) * 3.5f); if (l > 0 && l < 1) lance(m, c * (q + 1.4f * p * l), foot + 1.25f * p, d * (q + 1.4f * p * l), c, 0, d, 0.55f * p * smooth(l * 6) * (1 - smooth((l - 0.7f) / 0.3f)), 0.9f, i % 2 == 0); }
        for (int i = 0, n = m.some(20, 7); i < n; i++) { float g = clamp(h * 1.25f - 0.25f * i / n), a = i * 2.4f + 5.0f * g, q = p * (0.35f + (0.7f + 0.5f * rnd(i, 1)) * ease(g * 1.3f)), y = foot + p * (0.3f + 2.7f * ease(g) * (0.55f + 0.5f * rnd(i, 2)) - 0.9f * g * g), b = a + 1.2f, c = cos(b), d = sin(b), tip = 0.7f * sin(g * 8 + i); page(m, cos(a) * q, y, sin(a) * q, c * cos(tip), sin(tip), d * cos(tip), -c * sin(tip), cos(tip), -d * sin(tip), 0.17f * p, 0.24f * p * smooth(g * 8) * (1 - smooth((g - 0.76f) / 0.24f)), 0.35f * sin(g * 10 + i), g * 2.2f, i); }
    }
}
