package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowWet.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Compass Magic, Letoile's: brass compasses with cream faces and a raised rose of eight points, whose needles tremble, find what they look for and fly there; thin lines of force bend round them. */
final class CompassFlow implements FlowTrio {
    private static final int DARK = 0xFF6E430C, BRASS = 0xFFFFD676, SUN = 0xFFFFFBE4, CREAMD = 0xFFB99C62, CREAM = 0xFFFFF3D0, REDD = 0xFF8E1420, RED = 0xFFFF5A4C, BLUED = 0xFF16386E, BLUE = 0xFF5C9CEC, FORCE = 0xFFFFC84A;
    private static final float[] D = new float[9];

    /** A needle that turns on its middle along d: one half red, the other steel blue, a ridge along it. {@code l} from the middle to the tip. */
    private static void needle(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float l, float left) {
        if (l < 0.04f || left < 0.04f) return; float k = 1 / Math.max(1e-4f, len(dx, dy, dz)); dx *= k * l; dy *= k * l; dz *= k * l;
        point3(m, x, y, z, dx, dy, dz, 0.135f * l, 0.135f * l, 0.02f, 0.45f, 4, 0, REDD, RED, left); point3(m, x, y, z, -dx * 0.82f, -dy * 0.82f, -dz * 0.82f, 0.135f * l, 0.135f * l, 0.02f, 0.45f, 4, 0, BLUED, BLUE, left);
        stone(m, x, y, z, 0.085f * l * left, 0.785f, 0, DARK, BRASS);
    }
    /** Keeps the frame of a dial that looks along n: D 0-2 its face, 3-5 north, 6-8 east. */
    private static void frame(float nx, float ny, float nz) { axes(nx, ny, nz); System.arraycopy(F, 0, D, 0, 9); }

    /** The rose: eight points, the four quarters long, each with a light and a dark side; {@code grow} 0..1. */
    private static void rose(MagicMesh m, float x, float y, float z, float r, float turn, float grow, float left) {
        if (grow < 0.04f || left < 0.04f) return; for (int i = 7; i >= 0; i--) { boolean big = i % 2 == 0; float a = turn + (big ? i : i) * TAU / 8, l = r * (big ? 0.94f : 0.60f) * grow, v = r * 0.19f * grow, up = r * (big ? 0.065f : 0.045f);
            for (int s = -1; s <= 1; s += 2) { for (int k = 0; k < 4; k++) { float g = k == 1 ? a + s * TAU / 16 : a, q = k == 0 ? 0 : k == 1 ? v * (big ? 1.15f : 1.6f) : k == 2 ? l * 0.35f : l, h = k == 0 ? up * 1.5f : k == 1 ? 0.012f * r : k == 2 ? up : 0.012f * r, c = cos(g) * q, d = sin(g) * q; int col = i == 0 ? s > 0 ? RED : REDD : big ? s > 0 ? BRASS : DARK : s > 0 ? BLUE : BLUED; m.node(x + D[3] * c + D[6] * d + D[0] * h, y + D[4] * c + D[7] * d + D[1] * h, z + D[5] * c + D[8] * d + D[2] * h, 0.4f, 0.4f, alpha(k == 0 || k == 2 ? blend(col, SUN, s > 0 ? 0.35f : 0.1f) : col, left)); } m.net(MOON, false, 2); } }
    }
    /** The cream band the marks stand on; needs {@link #frame}. */
    private static void band(MagicMesh m, float x, float y, float z, float r0, float r1, int n, float left) { m.ring(0, r0, alpha(CREAMD, left)); m.ring(0, r1, alpha(CREAM, left)); m.turned(MOON, false, x, y, z, D[0], D[1], D[2], n, 0, 0, 0.4f, 0.4f, 0, EVEN); }
    /** Marks along the rim: long ones at the quarters. */
    private static void ticks(MagicMesh m, float x, float y, float z, float r, float turn, int n, float high, float left) {
        for (int i = 0; i < n; i++) { float a = turn + i * TAU / n, c = cos(a), d = sin(a), l = r * (i % (n / 4) == 0 ? 0.15f : i % 2 == 0 ? 0.09f : 0.055f), w = r * (i % (n / 4) == 0 ? 0.018f : 0.010f); for (int k = 0; k < 4; k++) { float q = r - (k < 2 ? 0 : l), e = k % 2 == 0 ? -w : w, u = c * q - d * e, v = d * q + c * e; m.node(x + D[3] * u + D[6] * v + D[0] * high, y + D[4] * u + D[7] * v + D[1] * high, z + D[5] * u + D[8] * v + D[2] * high, 0.4f, 0.4f, alpha(i % (n / 4) == 0 ? REDD : DARK, left)); } m.net(MOON, false, 2); }
    }
    /** A whole compass that looks along n: case, cream face, marks, rose, needle at the angle {@code point}, and a shine on its glass. */
    private static void compass(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float r, float turn, float point, float grow, float left) {
        if (r < 0.05f || left < 0.04f) return; frame(nx, ny, nz); boolean small = r < 0.40f; int n = m.some(small ? 14 : 28, 10); nx = D[0]; ny = D[1]; nz = D[2];
        hoop(m, x, y, z, nx, ny, nz, r, 0.075f * r, 0.12f * r, 0, n, DARK, BRASS, left); if (!small) hoop(m, x, y, z, nx, ny, nz, r * 0.86f, 0.025f * r, 0.05f * r, 0, n, DARK, SUN, left);
        for (int e = 0; e < 2; e++) { m.ring((e == 0 ? 0.004f : -0.07f) * r, 0.001f, alpha(e == 0 ? CREAM : BRASS, left)); m.ring((e == 0 ? 0.004f : -0.07f) * r, 0.55f * r, alpha(e == 0 ? CREAM : BRASS, left)); m.ring((e == 0 ? 0.004f : -0.07f) * r, 0.95f * r, alpha(e == 0 ? CREAMD : DARK, left)); m.turned(MOON, false, x, y, z, nx, ny, nz, n, 0, 0, 0.4f, 0.4f, 0, EVEN); }
        ticks(m, x, y, z, 0.83f * r, turn, m.some(small ? 8 : 24, 8) / 8 * 8, 0.018f * r, left); rose(m, x, y, z, 0.66f * r, turn, grow, left);
        float c = cos(point), d = sin(point); needle(m, x + nx * 0.13f * r, y + ny * 0.13f * r, z + nz * 0.13f * r, D[3] * c + D[6] * d, D[4] * c + D[7] * d, D[5] * c + D[8] * d, 0.74f * r, left);
    }
    /** A line of force from one place to another that bows out sideways. */
    private static void force(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float bx, float by, float bz, float half, float run, float left) {
        if (left < 0.04f) return; int n = m.some(14, 8); for (int o = 0; o < 2; o++) { for (int i = 0; i <= n; i++) { float f = i / (float) n, k = 4 * f * (1 - f), lit = clamp(1 - Math.abs(f - run) * 4); m.point(mix(x0, x1, f) + bx * k, mix(y0, y1, f) + by * k, mix(z0, z1, f) + bz * k, half * (o == 0 ? 2.8f : 1.25f) * (0.5f + 0.5f * k + 0.8f * lit), alpha(o == 0 ? DARK : blend(FORCE, SUN, lit), left * (o == 0 ? 0.30f : 0.55f + 0.45f * lit) * smooth(k * 3))); } m.ribbon(SOFT, false, 0, 0.5f); }
    }

    /** Needle: a compass opens in front of the hand, its needle spins, trembles and finds the target; it shoots out long and red, and in the target's back a rose opens whose four quarters send their own needles in. */
    @Override public void cast(MagicMesh m, float t, float dur, float L, float p, int kind) {
        float arrive = 0.42f * dur, go = clamp((t - 0.10f * dur) / (0.32f * dur)), h = clamp((t - arrive) / (dur - arrive)), open = ease(t / (0.10f * dur)), shut = smooth((t - 0.30f * dur) / (0.18f * dur)), x = 0.4f * p + (L - 0.4f * p) * go * (0.4f + 0.6f * go), l = 0.85f * p;
        if (shut < 1) compass(m, 0.35f * p, 0, 0, -1, 0.15f, 0, 0.42f * p * open * (1 - shut), 0, 9 * (1 - open) + 0.12f * sin(t * 2.2f), open, 1);
        if (h < 0.5f) { float weave = 0.22f * p * sin(go * TAU) * (1 - go), tilt = 0.22f * cos(go * TAU) * (1 - go), stay = 1 - smooth((h - 0.25f) / 0.25f); needle(m, x - (h > 0 ? 0 : 0.3f * p), weave, 0.5f * weave, 1, tilt, 0.5f * tilt, l * smooth(go * 8) * stay, 1); if (h <= 0 && go > 0) { m.halo(x + 0.4f * p, weave, 0.5f * weave, 0.2f * p, 0.6f * p, alpha(FORCE, 0.4f)); for (int k = 0; k < 3; k++) { float a = k * TAU / 3 + t * 0.4f, back = Math.min(x, 3.0f * p); m.streak(SOFT, false, x - 0.6f * p, weave + cos(a) * 0.10f * p, 0.5f * weave + sin(a) * 0.10f * p, -back, 0, 0, 0.06f * p, alpha(SUN, 0), alpha(SUN, 0.8f)); } } }
        if (go > 0 && h < 0.35f) for (int k = 0; k < 4; k++) { float a = k * TAU / 4 + 0.785f, c = cos(a), d = sin(a), w = 0.55f * p * smooth(go * 4); force(m, Math.max(0.3f * p, x - 2.8f * p), 0, 0, x + 0.5f * p, 0, 0, 0, c * w, d * w, 0.035f * p, frac(t * 0.16f), 1 - h * 2.8f); }
        if (h > 0) {
            m.light(L, 0, 0, 1.1f * p, FORCE, clamp(1 - h * 5)); float g = ease(h * 4), gone = smooth((h - 0.70f) / 0.28f), turn = 2.2f * (1 - ease(h * 2.4f)), r = 1.15f * p * g * (1 - gone); frame(-1, 0, 0);
            hoop(m, L + 0.42f * p, 0, 0, -1, 0, 0, r, 0.045f * p, 0.05f * p, 0, 30, DARK, BRASS, 1); frame(-1, 0, 0); band(m, L + 0.44f * p, 0, 0, 0.80f * r, 0.97f * r, m.some(30, 12), 1); ticks(m, L + 0.42f * p, 0, 0, 0.97f * r, turn, m.some(24, 8) / 8 * 8, 0, 1); rose(m, L + 0.42f * p, 0, 0, 0.92f * r, turn, g, 1);
            for (int k = 0; k < 4; k++) { float a = turn + k * TAU / 4, in = ease((h - 0.20f - 0.035f * k) * 6), q = p * mix(1.75f, 0.62f, in), c = cos(a), d = sin(a), y = D[4] * c + D[7] * d, z = D[5] * c + D[8] * d, sm = smooth((h - 0.08f) * 9) * (1 - gone); needle(m, L, y * q, z * q, 0.10f, -y, -z, 0.52f * p * sm, 1); if (in > 0.05f && in < 1) m.streak(SOFT, false, L, y * q, z * q, 0, y * p, z * p, 0.07f * p, alpha(SUN, 0), alpha(SUN, 0.8f)); }
            sparks(m, L, 0, 0, 1.5f * p, (h - 0.24f) * 1.7f, 14, 6, SUN, FORCE);
        }
    }

    /** The great dial: brass comes up out of the ground in a ring with its marks, the rose unfolds, and a needle as long as the place sweeps round until it stands still on one bearing, trembling; the lines of force bend from pole to pole over it. */
    @Override public void zone(MagicMesh m, float t, float dur, float r) {
        float over = clamp((t - dur + 9) / 9), left = 1 - smooth(over), in = ease(t / 9), s = 0.42f + 0.15f * r; if (left * in < 0.04f) return; float sink = 0.25f * s * (1 - in * left), turn = 1.6f * (1 - ease(t / 22)); int n = m.some(48, 18);
        hoop(m, 0, 0.09f * s - sink, 0, 0, 1, 0, r * 0.98f, 0.10f * s, 0.12f * s, 0, n, DARK, BRASS, 1); hoop(m, 0, 0.06f * s - sink, 0, 0, 1, 0, r * 0.80f, 0.035f * s, 0.07f * s, 0, n, DARK, SUN, 1);
        frame(0, 1, 0); int k0 = m.some(48, 16) / 8 * 8; if (sink < 0.05f * s) { band(m, 0, 0.035f, 0, 0.80f * r, 0.97f * r, n, 1); ticks(m, 0, 0.05f, 0, 0.955f * r, turn, k0, 0, 1); rose(m, 0, 0.02f, 0, 0.78f * r, turn, ease((t - 4) / 10) * left, 1); }
        for (int i = 0; i < 8; i++) { float a = turn + i * TAU / 8, g = ease((t - 6 - i) / 7) * left; frame(0, 1, 0); float c = cos(a), d = sin(a), x = D[3] * c + D[6] * d, z = D[5] * c + D[8] * d, l = s * (i % 2 == 0 ? 0.95f : 0.55f) * g; if (g > 0.05f) point3(m, x * r * 0.98f, 0.15f * s, z * r * 0.98f, 0, l, 0, 0.12f * s, 0.05f * s, 0.30f, 0.5f, 4, (float) Math.atan2(z, x), i == 0 ? REDD : DARK, i == 0 ? RED : BRASS, 1); }
        float find = clamp((t - 6) / 24), a = turn + 11 * (1 - ease(find)) + (find >= 1 ? 0.35f * sin(t * 0.045f) : 0) + 0.035f * sin(t * 1.9f) * smooth(find), c = cos(a), d = sin(a), dx = D[3] * c + D[6] * d, dz = D[5] * c + D[8] * d, y = s * (0.42f + 0.05f * sin(t * 0.12f)), g = ease((t - 3) / 8) * left; needle(m, 0, y, 0, dx, 0, dz, 0.72f * r * g, 1);
        for (int k = 0; k < 6; k++) { float side = k % 2 == 0 ? 1 : -1, wide = (0.30f + 0.28f * (k / 2)) * r, up = s * (0.25f + 0.55f * (k / 2)); force(m, dx * 0.72f * r * g, y, dz * 0.72f * r * g, -dx * 0.62f * r * g, y, -dz * 0.62f * r * g, -dz * wide * side, up, dx * wide * side, 0.045f * s, frac(t * 0.045f + k * 0.17f), smooth((t - 10) / 8) * left * (0.55f + 0.2f * sin(t * 0.2f + k))); }
        for (int i = 0, q = m.some(4, 2); i < q; i++) { float e = i * TAU / q + t * 0.018f, w = smooth((t - 8 - i) / 7) * left; compass(m, cos(e) * r * 0.90f, s * (1.25f + 0.10f * sin(t * 0.11f + i * 2)), sin(e) * r * 0.90f, -cos(e), 0.35f, -sin(e), 0.33f * s * w, 0, t * 0.15f + i + 0.5f * sin(t * 0.3f + i), 1, 1); }
    }

    /** Compass Rose: a ring with its marks jumps open round the body, eight needles swing out from wherever they pointed, stand still for a breath, and all fire at once. */
    @Override public void burst(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), aim = clamp(e / 0.28f), h = clamp((e - 0.28f) / 0.72f), foot = -0.95f * p, gone = smooth((h - 0.45f) / 0.5f), r = p * 1.05f * ease(aim * 1.6f) * (1 + 0.55f * ease(h * 1.5f)) * (1 - 0.3f * gone), turn = 1.8f * (1 - ease(aim)); m.light(0, 0, 0, 1.4f * p, FORCE, h > 0 ? clamp(1 - h * 5) : 0.25f * aim);
        hoop(m, 0, 0, 0, 0, 1, 0, r, 0.055f * p * (1 - gone), 0.075f * p * (1 - gone), 0, 40, DARK, BRASS, 1); hoop(m, 0, 0, 0, 0, 1, 0, r * 0.84f, 0.025f * p * (1 - gone), 0.04f * p * (1 - gone), 0, 40, DARK, SUN, 1); frame(0, 1, 0); if (gone < 0.6f) band(m, 0, 0, 0, 0.84f * r, 0.97f * r, m.some(40, 14), 1); if (gone < 0.6f) ticks(m, 0, 0, 0, 0.97f * r, turn, m.some(32, 8) / 8 * 8, 0.01f * p, 1);
        rose(m, 0, foot + 0.02f * p, 0, 2.1f * p, turn, ease((aim - 0.3f) * 1.4f) * (1 - gone), 1);
        for (int i = 0; i < 8; i++) { float a = turn + i * TAU / 8, c = cos(a), d = sin(a), x = D[3] * c + D[6] * d, z = D[5] * c + D[8] * d, wild = (1 - ease(aim)) * (rnd(i, 1) - 0.5f) * 5, cw = cos(wild), sw = sin(wild), g = clamp((h - 0.012f * i) / 0.62f), q = p * (0.95f - 0.18f * sin(PI * clamp(aim * 1.2f - 0.2f)) + 3.0f * ease(g) * (i % 2 == 0 ? 1 : 0.8f)), l = p * (i % 2 == 0 ? 0.62f : 0.46f) * smooth(aim * 3) * (1 - smooth((g - 0.70f) / 0.30f)), y = 0.10f * p * (i % 2 == 0 ? 1 : -1) * aim;
            needle(m, x * q, y, z * q, x * cw - z * sw, 0.25f * wild * (rnd(i, 2) - 0.5f), z * cw + x * sw, l, 1); if (g > 0 && g < 0.9f) m.streak(SOFT, false, x * (q - 0.3f * p), y, z * (q - 0.3f * p), -x * p * 1.5f, 0, -z * p * 1.5f, 0.09f * p, alpha(SUN, 0), alpha(SUN, 0.85f * (1 - g))); }
        for (int k = 0; k < 6; k++) { float a = turn + k * TAU / 6, c = cos(a), d = sin(a), w = p * (0.9f + 0.9f * ease(h * 1.6f)) * smooth(aim * 2); force(m, 0, 1.0f * p, 0, 0, -0.85f * p, 0, c * w, 0, d * w, 0.045f * p, frac(t * 0.12f + k * 0.2f), smooth(aim * 3) * (1 - smooth(h * 1.8f))); }
        sparks(m, 0, 0, 0, 2.3f * p, h * 1.6f, 22, 5, SUN, FORCE);
    }
}
