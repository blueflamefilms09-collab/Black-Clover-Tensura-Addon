package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Barrier Magic: six-sided panes of glass, thick, in bevelled frames, that fly together, lock, and only break when they have done their work. */
final class BarrierFlow implements FlowTrio {
    private static final int DEEP = 0xFF1B5676, SKY = 0xFF6AD0FF, SILVER = 0xFFDDEBFF, WHITE = 0xFFFFFFFF;
    /** The frame of the pane being drawn: across, up (both of length 1), out. */
    private static float ax, ay, az, bx, by, bz, nx, ny, nz;

    /** Sets the frame of a pane that looks along n, with a corner turned by {@code turn} from straight up. */
    private static void look(float x, float y, float z, float turn) {
        float l = Math.max(1e-5f, len(x, y, z)); nx = x / l; ny = y / l; nz = z / l;
        float ux = Math.abs(ny) > 0.95f ? 1 : 0, uy = Math.abs(ny) > 0.95f ? 0 : 1, k = ux * nx + uy * ny, px = ux - k * nx, py = uy - k * ny, pz = -k * nz; l = Math.max(1e-5f, len(px, py, pz)); px /= l; py /= l; pz /= l;
        float qx = py * nz - pz * ny, qy = pz * nx - px * nz, qz = px * ny - py * nx, c = cos(turn), s = sin(turn);
        bx = px * c + qx * s; by = py * c + qy * s; bz = pz * c + qz * s; ax = qx * c - px * s; ay = qy * c - py * s; az = qz * c - pz * s;
    }

    /** One pane in the frame of {@link #look}: see-through glass with a sheen that wanders over it, and a thick bevelled rim. {@code glow} 0..1 lights it up. At most 20 faces. */
    private static void pane(MagicMesh m, float x, float y, float z, float r, float thick, float glow, float sheen, float left) {
        if (r < 0.03f || left < 0.03f) return;
        float ex = m.eye(0) - x, ey = m.eye(1) - y, ez = m.eye(2) - z, l = Math.max(1e-4f, len(ex, ey, ez)), face = (ex * nx + ey * ny + ez * nz) / l, side = face < 0 ? -1 : 1, edge = 1 - Math.abs(face);
        for (int h = 0; h < 2; h++) {
            for (int j = 0; j < 4; j++) {
                int k = h == 0 ? j : (j == 0 ? 0 : 6 - j); float a = k * TAU / 6, c = sin(a) * r * 0.86f, d = cos(a) * r * 0.86f, w = 0.5f + 0.5f * sin(d / r * 2.2f + c / r * 1.6f - sheen);
                w *= w; m.node(x + ax * c + bx * d, y + ay * c + by * d, z + az * c + bz * d, 0.5f, 0.5f, alpha(blend(blend(DEEP, SKY, 0.45f + 0.35f * edge), WHITE, clamp(0.55f * w + 0.75f * glow)), left * clamp(0.30f + 0.25f * edge + 0.28f * w + 0.45f * glow)));
                if (j == 1) { j = 2; k = h == 0 ? 3 : 3; a = k * TAU / 6; c = sin(a) * r * 0.86f; d = cos(a) * r * 0.86f; m.node(x + ax * c + bx * d, y + ay * c + by * d, z + az * c + bz * d, 0.5f, 0.5f, alpha(blend(DEEP, SKY, 0.55f + 0.35f * edge), left * clamp(0.34f + 0.25f * edge + 0.45f * glow))); k = h == 0 ? 2 : 4; a = k * TAU / 6; c = sin(a) * r * 0.86f; d = cos(a) * r * 0.86f; m.node(x + ax * c + bx * d, y + ay * c + by * d, z + az * c + bz * d, 0.5f, 0.5f, alpha(blend(DEEP, SKY, 0.45f + 0.35f * edge), left * clamp(0.30f + 0.25f * edge + 0.45f * glow))); break; }
            }
            m.net(SOFT, false, 2);
        }
        int rows = m.some(100, 20) < 45 ? 2 : 4;
        for (int i = 0; i < rows; i++) for (int k = 0; k <= 6; k++) {
            float a = (k % 6) * TAU / 6, c = sin(a), d = cos(a), q = r * (i == 0 || i == 1 && rows == 4 ? 1 : 0.84f), o = side * thick * (rows == 2 ? 1 : i == 0 || i == 3 ? -1 : i == 1 ? 0.75f : 1), s = rows == 4 && i == 3 ? -1 : 1, up = (ay * c + by * d) * s * (i == 2 ? 0.2f : 0.7f) + ny * side * 0.6f;
            int col = blend(blend(DEEP, SKY, clamp(0.62f + 0.5f * up)), rows == 4 && (i == 1 || i == 2) ? WHITE : SILVER, clamp((i == 0 || i == 3 ? 0.1f : 0.45f + 0.35f * up) + 0.6f * glow));
            m.node(x + (ax * c + bx * d) * q + nx * o, y + (ay * c + by * d) * q + ny * o, z + (az * c + bz * d) * q + nz * o, 0.4f, 0.4f, alpha(col, left));
        }
        m.net(MOON, false, 7);
    }

    /** The k-th of the six wedges of a pane that broke: a thick splinter that has moved by {@code off} and tumbles. */
    private static void wedge(MagicMesh m, float x, float y, float z, float r, float thick, int k, float spin, float left) {
        if (left < 0.04f) return;
        r *= left; left = clamp(left * 3);                                                       // it dwindles: a firm rim cannot fade
        float a = k * TAU / 6, b = a + TAU / 6, mid = a + TAU / 12, c = cos(spin), s = sin(spin), cu = sin(mid) * 0.55f, cv = cos(mid) * 0.55f;
        for (int i = 0; i < 3; i++) { float g = i == 1 ? a : b, u = (i == 0 ? 0 : sin(g)) - cu, v = (i == 0 ? 0 : cos(g)) - cv, w = u * s, q = u * c; X[i] = x + (ax * q + bx * v + nx * w) * r; Y[i] = y + (ay * q + by * v + ny * w) * r; Z[i] = z + (az * q + bz * v + nz * w) * r; }
        float tx = (nx * c - ax * s) * thick, ty = (ny * c - ay * s) * thick, tz = (nz * c - az * s) * thick, lit = 0.5f + 0.5f * sin(spin * 1.7f + k); int f = alpha(blend(DEEP, blend(SKY, WHITE, lit), 0.75f), 0.72f * left);
        m.node(X[0], Y[0], Z[0], 0.5f, 0.5f, f); m.node(X[1], Y[1], Z[1], 0.5f, 0.5f, alpha(blend(SKY, WHITE, lit), 0.72f * left)); m.node(X[2], Y[2], Z[2], 0.5f, 0.5f, f); m.node(X[2], Y[2], Z[2], 0.5f, 0.5f, f); m.net(SOFT, false, 2);
        for (int o = -1; o < 2; o += 2) for (int i = 0; i <= 3; i++) { int j = i % 3; m.node(X[j] + tx * o, Y[j] + ty * o, Z[j] + tz * o, 0.4f, 0.4f, alpha(blend(SKY, WHITE, i == 1 ? 1 : 0.35f + 0.4f * lit), left)); }
        m.net(MOON, false, 4);
    }

    /** Barrier Strike: panes line up before the hand like the rings of a barrel, a ram of glass shoots through them, and a wall of panes slams onto the target, holds, and breaks. */
    @Override public void cast(MagicMesh m, float t, float dur, float L, float p, int kind) {
        float arrive = 0.42f * dur, go = clamp((t - 0.06f * dur) / (0.36f * dur)), x = L * go * go * (1.5f - 0.5f * go), h = clamp((t - arrive) / (dur - arrive));
        int gates = m.some(Math.max(3, Math.min(6, Math.round(L / (1.3f * p)))), 3);
        for (int i = 0; i < gates; i++) {
            float f = (i + 0.7f) / (gates + 1.1f), at = L * f, born = ease((t - 0.03f * dur * i) / (0.16f * dur)), hit = clamp(1 - Math.abs(x - at) / (0.7f * p)), gone = 1 - smooth((t - arrive * (0.75f + f)) / (0.26f * dur)); if (born <= 0 || gone <= 0.03f) continue;
            look(1, 0, 0, (1 - born) * 2 + (i % 2 == 0 ? 1 : -1) * t * 0.05f); hexes(m, at, 0, 0, p * (0.50f + 0.05f * i) * born * (1 + 0.18f * hit), 0.035f * p, hit, gone);
        }
        if (h <= 0) {
            float l = Math.min(1.5f * p, 0.6f * L) * ease(t / (0.12f * dur)); crystal(m, x - l, 0, 0, l, 0, 0, 0.24f * p, t * 0.25f, DEEP, SILVER, 1); m.halo(x - 0.3f * l, 0, 0, 0.3f, 0.62f * p, alpha(SKY, 0.55f));
            for (int k = 0; k < 3; k++) { float a = k * TAU / 3 + t * 0.4f; m.streak(STREAK, true, x - 0.2f * l, cos(a) * 0.20f * p, sin(a) * 0.20f * p, -Math.min(x, 2.2f * p), 0, 0, 0.05f * p, alpha(WHITE, 0.8f), alpha(SKY, 0)); }
            return;
        }
        float lock = ease(h * 6), crack = clamp((h - 0.40f) / 0.60f), left = 1 - smooth((crack - 0.55f) / 0.45f), r = 0.40f * p;
        for (int i = 0; i < 7; i++) {                                                           // the wall: one pane and six round it
            float a = (i - 1) * TAU / 6 + TAU / 12, q = i == 0 ? 0 : r * 1.78f * (1 + 0.9f * (1 - lock)), cy = cos(a) * q, cz = sin(a) * q, back = i == 0 ? 0 : 0.16f * p; look(1, i == 0 ? 0 : -0.25f * cos(a), i == 0 ? 0 : -0.25f * sin(a), 0);
            if (crack <= 0) pane(m, L - 0.35f * p - back - 0.5f * p * (1 - lock), cy, cz, r * (0.4f + 0.6f * lock), 0.045f * p, clamp(1 - h * 5) + 0.5f * smooth((h - 0.25f) / 0.15f), t * 0.4f + i, 1);
            else for (int k = 0, step = m.some(6, 2) < 4 ? 2 : 1; k < 6; k += step) { float g = a + k, d = crack * p * (0.5f + 0.9f * rnd(i * 6 + k, 1)), mid = k * TAU / 6 + TAU / 12, u = sin(mid) * 0.55f * r, v = cos(mid) * 0.55f * r;
                wedge(m, L - 0.35f * p - back - d * 0.6f + ax * u + bx * v, cy + ay * u + by * v + (i == 0 ? 0 : cos(a) * d) + d * 0.3f - 1.7f * p * crack * crack, cz + az * u + bz * v + (i == 0 ? sin(g) * d * 0.5f : sin(a) * d), r, 0.03f * p, k, crack * (3 + 4 * rnd(i * 6 + k, 2)), left); }
        }
        if (h < 0.3f) { m.light(L - 0.4f * p, 0, 0, 1.2f * p, WHITE, 1 - h / 0.3f); ripple(m, L - 0.35f * p, 0, 0, 1, 0, 0, 1.9f * p, h / 0.3f, SKY); }
        if (crack > 0) sparks(m, L - 0.3f * p, 0, 0, 1.4f * p, crack, 12, 4, WHITE, SKY);
    }

    /** A pane with a hole in its middle: the frame of a gate and a smaller one inside. */
    private static void hexes(MagicMesh m, float x, float y, float z, float r, float thick, float glow, float left) {
        for (int o = 0; o < 2; o++) {
            float q0 = r * (o == 0 ? 1 : 0.62f), q1 = r * (o == 0 ? 0.80f : 0.53f); for (int i = 0; i < 4; i++) for (int k = 0; k <= 6; k++) {
                float a = (k % 6) * TAU / 6, c = sin(a), d = cos(a), q = i < 2 ? q0 : q1, w = (i == 0 || i == 3 ? 1 : -1) * thick * Math.signum(x - m.eye(0) + 1e-4f), up = (ay * c + by * d) * (i < 2 ? 0.7f : -0.7f); m.node(x + (ax * c + bx * d) * q + nx * w, y + (ay * c + by * d) * q + ny * w, z + (az * c + bz * d) * q + nz * w, 0.4f, 0.4f, alpha(blend(blend(DEEP, SKY, clamp(0.6f + 0.5f * up)), WHITE, clamp((i == 1 || i == 2 ? 0.55f + 0.3f * up : 0.1f) + 0.6f * glow)), left));
            }
            m.net(MOON, false, 7);
        }
        for (int i = 0; i < 2; i++) for (int k = 0; k <= 6; k++) { float a = (k % 6) * TAU / 6, c = sin(a) * r * (i == 0 ? 0.8f : 0.62f), d = cos(a) * r * (i == 0 ? 0.8f : 0.62f); m.node(x + ax * c + bx * d, y + ay * c + by * d, z + az * c + bz * d, 0.5f, 0.5f, alpha(blend(DEEP, SKY, 0.7f), (0.45f + 0.4f * glow) * left)); }
        m.net(SOFT, false, 7);
    }

    /** Voodoo Shangrila: pane after pane flies in, from the ground up, and locks into a dome; light climbs it row by row; at the end it breaks from the top and the splinters fall outside. */
    @Override public void zone(MagicMesh m, float t, float dur, float r) {
        float over = clamp((t - dur + 9) / 9), s = 0.42f + 0.15f * r, foot = smooth(t / 5) * (1 - smooth(over * 1.3f)); if (over >= 1) return;
        hoop(m, 0, 0.09f * s, 0, 0, 1, 0, r * 1.02f, 0.06f * s, 0.09f * s, 0, 36, DEEP, SILVER, foot);
        for (int row = 0; row < 4; row++) {
            int n = row == 0 ? 13 : row == 1 ? 11 : row == 2 ? 7 : 1; float up = (row == 3 ? 90 : 12 + 24.5f * row) * PI / 180, big = r * (row == 3 ? 0.30f : row == 2 ? 0.285f : 0.275f);
            for (int i = 0; i < n; i++) {
                float a = (i + 0.5f * (row % 2)) * TAU / n, in = ease((t - 1 - 2.2f * row - 0.22f * ((i * 5) % n)) / 5), c = cos(a) * cos(up), d = sin(a) * cos(up), e = sin(up); if (in <= 0) continue;
                float wave = clamp(1 - Math.abs(frac(t * 0.022f) * 6 - 1 - row) * 1.4f), fresh = in < 1 ? 1 - in : 0, crack = clamp(over * 1.5f - 0.16f * (3 - row) - 0.12f * rnd(i, row)); look(c, e, d, 0);
                if (crack <= 0) { float q = r * (1 + 0.55f * (1 - in)); pane(m, c * q, e * q + 0.02f, d * q, big * (0.3f + 0.7f * in), 0.035f * s, 0.65f * wave + 0.9f * fresh, t * 0.09f + i * 1.7f + row, smooth(in * 3)); }
                else for (int k = 0, step = m.some(6, 2) < 5 ? 3 : 1; k < 6; k += step) { float mid = k * TAU / 6 + TAU / 12, u = sin(mid) * 0.55f * big, v = cos(mid) * 0.55f * big, q = r + 0.8f * s * crack * (0.4f + rnd(i * 6 + k, 3)); wedge(m, c * q + ax * u + bx * v, Math.max(0.06f, e * q + ay * u + by * v - 3.2f * s * crack * crack), d * q + az * u + bz * v, big * (1 - 0.35f * crack), 0.03f * s, k, crack * (2 + 4 * rnd(k + i * 6, 4)), 1 - smooth((crack - 0.6f) / 0.4f)); }
            }
        }
        for (int i = 0, n = m.some(12, 5); i < n; i++) { float f = frac(t * 0.02f + rnd(i, 5)), a = i * 2.4f, q = r * (0.45f + 0.4f * rnd(i, 6)); m.light(cos(a) * q, r * 0.75f * f, sin(a) * q, 0.07f * s, SKY, foot * smooth(f * 5) * (1 - f)); }
    }

    /** The barrier holds and breaks: twelve panes snap together round the body, ring once, and burst into thick splinters. */
    @Override public void burst(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), in = ease(e * 7), crack = clamp((e - 0.30f) / 0.70f), left = 1 - smooth((crack - 0.55f) / 0.45f), r = 1.12f * p, big = 0.60f * p;
        for (int i = 0; i < 12; i++) {
            float up = i == 0 ? 1 : i == 11 ? -1 : i < 6 ? 0.4472f : -0.4472f, flat = (float) Math.sqrt(Math.max(0, 1 - up * up)), a = i * TAU / 5 + (i < 6 ? 0 : TAU / 10), c = cos(a) * flat, d = sin(a) * flat; look(c, up, d, 0);
            if (crack <= 0) { float q = r * (1 + 0.8f * (1 - in)); pane(m, c * q, up * q, d * q, big * (0.35f + 0.65f * in), 0.045f * p, clamp(1 - e * 9) + smooth((e - 0.2f) / 0.1f) * 0.8f, t * 0.35f + i, 1); }
            else for (int k = 0, step = m.some(6, 2) < 4 ? 2 : 1; k < 6; k += step) { float mid = k * TAU / 6 + TAU / 12, u = sin(mid) * 0.55f * big, v = cos(mid) * 0.55f * big, q = r + 1.5f * p * ease(crack) * (0.45f + 0.8f * rnd(i * 6 + k, 1)); wedge(m, c * q + ax * u + bx * v, up * q + ay * u + by * v - 1.5f * p * crack * crack, d * q + az * u + bz * v, big * 0.96f, 0.035f * p, k, crack * (3 + 5 * rnd(i * 6 + k, 2)), left); }
        }
        if (crack > 0) { m.light(0, 0, 0, 1.6f * p, WHITE, clamp(1 - crack * 4)); ripple(m, 0, 0, 0, 0, 1, 0, 2.6f * p, crack * 1.4f, SKY); sparks(m, 0, 0, 0, 2.1f * p, crack * 1.2f, 18, 5, WHITE, SKY); }
        else m.halo(0, 0, 0, r, 1.9f * p, alpha(SKY, 0.35f * in));
    }
}
