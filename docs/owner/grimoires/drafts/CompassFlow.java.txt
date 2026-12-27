package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowWet.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Compass Magic, Kivn's: brass compasses with green faces and a golden star of eight points. It points the way: needles that never lose who they were sent after, and a dial that turns the spells of others round and sends them off along its needle. */
final class CompassFlow implements FlowTrio {
    private static final int DARK = 0xFF6E430C, BRASS = 0xFFFFD676, SUN = 0xFFFFFBE4, CREAMD = 0xFF174A36, CREAM = 0xFF55B48A, REDD = 0xFFC09038, RED = 0xFFFFF6CC, BLUED = 0xFF7A5A1C, BLUE = 0xFFE8D088, FORCE = 0xFFFFD45A, GLASS = 0xFF9CF2BE, FOE = 0xFFFF6A3A;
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
        for (int i = 0; i < n; i++) { float a = turn + i * TAU / n, c = cos(a), d = sin(a), l = r * (i % (n / 4) == 0 ? 0.15f : i % 2 == 0 ? 0.09f : 0.055f), w = r * (i % (n / 4) == 0 ? 0.018f : 0.010f); for (int k = 0; k < 4; k++) { float q = r - (k < 2 ? 0 : l), e = k % 2 == 0 ? -w : w, u = c * q - d * e, v = d * q + c * e; m.node(x + D[3] * u + D[6] * v + D[0] * high, y + D[4] * u + D[7] * v + D[1] * high, z + D[5] * u + D[8] * v + D[2] * high, 0.4f, 0.4f, alpha(i % (n / 4) == 0 ? SUN : BRASS, left)); } m.net(MOON, false, 2); }
    }
    /** A whole compass that looks along n: case, cream face, marks, rose, needle at the angle {@code point}, and a shine on its glass. */
    private static void compass(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float r, float turn, float point, float grow, float left) {
        if (r < 0.05f || left < 0.04f) return; frame(nx, ny, nz); boolean small = r < 0.40f; int n = m.some(small ? 14 : 28, 10); nx = D[0]; ny = D[1]; nz = D[2];
        hoop(m, x, y, z, nx, ny, nz, r, 0.065f * r, 0.065f * r, 0, n, DARK, BRASS, left); if (!small) hoop(m, x, y, z, nx, ny, nz, r * 0.86f, 0.025f * r, 0.05f * r, 0, n, DARK, SUN, left);
        for (int e = 0; e < 2; e++) { m.ring((e == 0 ? 0.004f : -0.07f) * r, 0.001f, alpha(e == 0 ? CREAM : BRASS, left)); m.ring((e == 0 ? 0.004f : -0.07f) * r, 0.55f * r, alpha(e == 0 ? CREAM : BRASS, left)); m.ring((e == 0 ? 0.004f : -0.07f) * r, 0.95f * r, alpha(e == 0 ? CREAMD : DARK, left)); m.turned(MOON, false, x, y, z, nx, ny, nz, n, 0, 0, 0.4f, 0.4f, 0, EVEN); }
        ticks(m, x, y, z, 0.83f * r, turn, m.some(small ? 8 : 24, 8) / 8 * 8, 0.018f * r, left); rose(m, x, y, z, 0.66f * r, turn, grow, left);
        float c = cos(point), d = sin(point); needle(m, x + nx * 0.13f * r, y + ny * 0.13f * r, z + nz * 0.13f * r, D[3] * c + D[6] * d, D[4] * c + D[7] * d, D[5] * c + D[8] * d, 0.74f * r, left);
    }
    /** A line of force from one place to another that bows out sideways. */
    private static void force(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float bx, float by, float bz, float half, float run, float left) {
        if (left < 0.04f) return; int n = m.some(14, 8); for (int o = 0; o < 2; o++) { for (int i = 0; i <= n; i++) { float f = i / (float) n, k = 4 * f * (1 - f), lit = clamp(1 - Math.abs(f - run) * 4); m.point(mix(x0, x1, f) + bx * k, mix(y0, y1, f) + by * k, mix(z0, z1, f) + bz * k, half * (o == 0 ? 2.8f : 1.25f) * (0.5f + 0.5f * k + 0.8f * lit), alpha(o == 0 ? DARK : blend(FORCE, SUN, lit), left * (o == 0 ? 0.30f : 0.55f + 0.45f * lit) * smooth(k * 3))); } m.ribbon(SOFT, false, 0, 0.5f); }
    }

    /** Useless North's shell: a see-through green ball round a needle, drawn out to a lens by {@code flat} (1 = round). d is the way it looks. */
    private static void shell(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float r, float flat, float left) {
        if (r < 0.03f || left < 0.04f) return; int n = 7; for (int i = 0; i <= n; i++) { float a = PI * i / n, edge = Math.abs(cos(a)); m.ring(-cos(a) * r * flat, Math.max(0.001f, sin(a) * r), alpha(blend(GLASS, SUN, 0.3f * edge), left * (0.20f + 0.16f * edge))); } m.turned(SOFT, false, x, y, z, dx, dy, dz, m.some(22, 10), 0, 0, 0.5f, 0.5f, 0, EVEN);
        hoop(m, x, y, z, dx, dy, dz, r, 0.030f * r, 0.030f * r, 0, 26, 0xFF2E8A5E, GLASS, left); m.halo(x, y, z, 0.5f * r, 1.5f * r, alpha(GLASS, 0.35f * left));
    }

    /** Useless North: a compass opens at the hand and its needle looks for the target. A needle in a green ball of glass leaves the wrong way, turns, and comes round on the target from the side; there the ball is drawn out to a lens, and the needle goes through. */
    @Override public void cast(MagicMesh m, float t, float dur, float L, float p, int kind) {
        float e = clamp(t / dur), go = clamp((e - 0.06f) / 0.36f), h = clamp((e - 0.42f) / 0.58f), shut = 1 - smooth((e - 0.62f) / 0.25f), side = (kind & 1) == 0 ? 1 : -1, find = smooth(e / 0.14f);
        compass(m, 0.30f, 0, 0, 1, 0, 0, 0.72f * p * ease(e * 9) * shut, 0, (1 - find) * 7 + 0.05f * sin(t * 1.7f) * (1 - h), ease(e * 7), 1);
        float x = way(go, L, 0, side, p), y = way(go, L, 1, side, p), z = way(go, L, 2, side, p), b = Math.min(1, go + 0.03f), a = b - 0.03f, dx = way(b, L, 0, side, p) - way(a, L, 0, side, p), dy = way(b, L, 1, side, p) - way(a, L, 1, side, p), dz = way(b, L, 2, side, p) - way(a, L, 2, side, p);
        float gone = smooth((h - 0.05f) / 0.6f); int n = m.some(30, 12); for (int o = 0; o < 2; o++) { for (int i = 0; i < n; i++) { float f = Math.max(0, go - 0.75f * (1 - i / (n - 1f)) * (1 - 0.6f * gone)), k = i / (n - 1f); m.point(way(f, L, 0, side, p), way(f, L, 1, side, p), way(f, L, 2, side, p), p * (o == 0 ? 0.13f : 0.045f) * (0.3f + 0.7f * k), alpha(o == 0 ? GLASS : SUN, (o == 0 ? 0.5f : 0.95f) * k * (1 - gone))); } m.ribbon(SOFT, o == 0, 0, 0.5f); }     // the way it came
        if (h <= 0) { shell(m, x, y, z, dx, dy, dz, 0.42f * p * smooth(go * 5), 1, 1); needle(m, x, y, z, dx, dy, dz, 0.50f * p * smooth(go * 5), 1); return; }
        float lens = smooth(h / 0.22f), left = 1 - smooth((h - 0.52f) / 0.38f), r = 1.05f * p * mix(0.4f, 1, lens), thrust = ease((h - 0.14f) / 0.12f); shell(m, L, 0, 0, dx, dy, dz, r, mix(1, 0.22f, lens), left); float q = 1 / Math.max(1e-4f, len(dx, dy, dz)); dx *= q; dy *= q; dz *= q;
        float at = p * mix(-0.9f, 0.55f, thrust); needle(m, L + dx * at, dy * at, dz * at, dx, dy, dz, 0.85f * p * left, 1); frame(dx, dy, dz); ticks(m, L, 0, 0, r * 0.97f, t * 0.03f, 24, 0.02f * p, left); if (h > 0.16f) { ripple(m, L + dx * 0.3f * p, dy * 0.3f * p, dz * 0.3f * p, dx, dy, dz, 1.7f * p, (h - 0.16f) * 1.8f, GLASS); sparks(m, L, 0, 0, 1.3f * p, (h - 0.16f) * 1.4f, 14, 3, SUN, GLASS); }
    }
    /** Where the needle is after {@code f} of its way: out to the side, then round on the target. */
    private static float way(float f, float L, int axis, float side, float p) { float bow = Math.min(0.42f * L, 2.6f * p), k = f * f * (3 - 2 * f); return axis == 0 ? L * (0.35f * f + 0.65f * f * f) + 0.10f * L * sin(PI * f) : axis == 1 ? 0.45f * bow * sin(PI * k) : side * bow * sin(PI * (float) Math.sqrt(k)) * (1 - 0.25f * f); }

    /** Another Atlas: a giant compass hangs over the place with its face down, a small one lies under it and shows the same; when the big needle turns the small one turns, and golden needles sink from the marks and put out what magic they meet. */
    @Override public void zone(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 9) / 9), in = ease(t / 9) * left, s = 0.42f + 0.13f * r, up = 1.9f + 0.70f * r, step = t / 26, turn = 0.785f * ((float) Math.floor(step) + ease(frac(step) * 2.6f)) + 0.05f * sin(t * 1.3f) * (1 - frac(step)); if (in < 0.04f) return;
        m.halo(0, up, 0, 0.6f, 1.3f * r * in, alpha(FORCE, 0.35f * in)); compass(m, 0, up, 0, 0.16f * cos(t * 0.03f), -1, 0.16f * sin(t * 0.03f), 0.96f * r * in, 0, turn, ease((t - 5) / 8), left);
        compass(m, 0, 0.10f * s, 0, 0, 1, 0, 0.36f * r * in, 0, -turn, ease((t - 5) / 8), left);
        // the two dials are bound to each other: lines of force from the tips of one star to the tips of the other
        for (int i = 0; i < 4; i++) { float a = i * TAU / 4, c = cos(a), d = sin(a), run = frac(t / 22 + i * 0.25f); force(m, c * 0.34f * r * in, 0.14f * s, d * 0.34f * r * in, c * 0.62f * r * in, up - 0.12f * r, d * 0.62f * r * in, c * 0.22f * r, 0, d * 0.22f * r, 0.030f * s, run, 0.75f * in); }
        for (int i = 0, n = m.some(24, 9); i < n; i++) { float f = frac(t / 38 + rnd(i, 1)), a = i * 2.39996f, q = r * (0.42f + 0.50f * rnd(i, 2)) * in, k = smooth(f * 6) * (1 - smooth((f - 0.80f) / 0.20f)) * left, y = mix(up - 0.2f * s, 0.35f * s, f * f), l = 0.36f * s * k, x = cos(a) * q, z = sin(a) * q; if (l < 0.03f) continue; point3(m, x, y, z, 0, -l, 0, 0.11f * l, 0.11f * l, 0.02f, 1, 4, i, DARK, SUN, 1); point3(m, x, y, z, 0, l * 0.7f, 0, 0.11f * l, 0.11f * l, 0.02f, 1, 4, i, DARK, BRASS, 1); m.streak(SOFT, true, x, y, z, 0, 1.6f * l, 0, 0.14f * l, alpha(FORCE, 0.8f * k), 0); if (f > 0.78f) ripple(m, x, 0.05f, z, 0, 1, 0, 0.6f * s, (f - 0.78f) / 0.22f, FORCE); }
    }

    /** Willful Compass: the dial jumps open, and whatever was coming is caught on its rim, runs round with the needle, and leaves again to the side the needle shows. */
    @Override public void burst(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), open = ease(e * 7), left = 1 - smooth((e - 0.80f) / 0.20f), y = -0.30f * p, r = 1.05f * p * open * (0.3f + 0.7f * left), turn = 0.5f + 5.2f * ease(clamp((e - 0.10f) / 0.62f)); if (left < 0.04f) return;
        compass(m, 0, y, 0, 0.10f, 1, 0.06f, r, 0.25f * turn, turn, ease(e * 5), left); m.halo(0, y, 0, 0.4f * p, 1.7f * p * open, alpha(FORCE, 0.4f * left)); int n = m.some(9, 5);
        for (int i = 0; i < n; i++) {
            float u = clamp((e - 0.02f - 0.022f * (i % 4)) / 0.72f), a0 = i * TAU / n + 0.4f * rnd(i, 1), high = (rnd(i, 2) - 0.25f) * 1.5f * p; if (u <= 0 || u >= 1) continue; int c = m.some(20, 8);
            for (int o = 0; o < 2; o++) { for (int k = 0; k < c; k++) { float g = k / (c - 1f), f = Math.max(0, u - 0.26f * (1 - g)), a = a0 + 2.5f * smooth((f - 0.24f) / 0.44f), q = p * (f < 0.34f ? mix(3.1f, 1.02f, smooth(f / 0.34f)) : f < 0.58f ? 1.02f : 1.02f + 2.6f * (f - 0.58f) / 0.42f), v = y + 0.16f * p + (f < 0.34f ? high * (1 - smooth(f / 0.34f)) : 0) + (f > 0.58f ? 0.9f * p * (f - 0.58f) : 0); int col = blend(FOE, FORCE, smooth((f - 0.28f) / 0.20f)); m.point(cos(a) * q, v, sin(a) * q, p * (o == 0 ? 0.17f : 0.065f) * (0.2f + g) * smooth((1 - g) * 5 + 0.04f), alpha(o == 0 ? col : blend(col, 0xFFFFFFFF, 0.65f), (o == 0 ? 0.65f : 1) * g * left * (1 - smooth((u - 0.88f) / 0.12f)))); } m.ribbon(SOFT, o == 0, 0, 0.5f); }
        }
        if (e > 0.30f) ripple(m, 0, y + 0.1f * p, 0, 0, 1, 0, 2.1f * p, (e - 0.30f) * 1.7f, FORCE);
    }
}
