package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Bone Magic: long white arms of bone, jointed like a spine, that grow in a blink, end in a curved claw and split into more bone where they strike; a pale violet light sits in the joints. */
final class BoneFlow implements FlowTrio {
    private static final int BONE = 0xFFFBF6E8, DARK = 0xFF9C90A4, GROOVE = 0xFF6B5F78, TIP = 0xFFFFFFFF, VIOLET = 0xFFB48CFF;

    /** An arm of bone on a curve from a to b, bowed out by s: {@code joints} pieces with a knob between two, and the last piece a claw that hooks towards h. {@code g} 0..1 how far it has grown. */
    private static void arm(MagicMesh m, float ax, float ay, float az, float bx, float by, float bz, float sx, float sy, float sz, float hx, float hy, float hz, float half, int joints, float g, float left) {
        if (g < 0.03f || left < 0.13f) return; float gone = 1 - left;
        int n = joints * 3 + 5, sides = m.some(7, 4); boolean near = m.some(100, 20) > 30; if (!near) n = joints + 4;
        float px = 0.31f, py = 0.2f, pz = 0.93f, claw = 0.74f, reach = len(bx - ax, by - ay, bz - az); half *= Math.min(1, 0.35f + g) * (near ? 1 - smooth((gone - 0.45f) / 0.42f) : left);
        for (int i = 0; i < n; i++) {
            int shaft = near ? joints * 3 : joints; float f = i < shaft ? claw * i / shaft : claw + (1 - claw) * (i - shaft) / (n - 1f - shaft), e = Math.max(0, f - claw) / (1 - claw), u = f * g, b = 4 * u * (1 - u), k = e * e * reach * 0.16f * g;
            X[i] = ax + (bx - ax) * u + sx * b + hx * k; Y[i] = ay + (by - ay) * u + sy * b + hy * k; Z[i] = az + (bz - az) * u + sz * b + hz * k;
            float thin = 1 - 0.38f * f; W[i] = half * (i >= shaft ? (i == shaft ? 1.12f : (1 - e) * (1 - 0.25f * e) * 0.92f + 0.01f) : thin * (!near ? 1 : i % 3 == 0 ? 1.42f : i % 3 == 1 ? 0.80f : 0.88f)); if (near && gone > 0) apart(i, n, gone, reach);
        }
        for (int i = 0; i < n; i++) {
            int a = Math.max(0, i - 1), b = Math.min(n - 1, i + 1), shaft = near ? joints * 3 : joints; float dx = X[b] - X[a], dy = Y[b] - Y[a], dz = Z[b] - Z[a], l = Math.max(1e-5f, len(dx, dy, dz)); dx /= l; dy /= l; dz /= l;
            float k = px * dx + py * dy + pz * dz; px -= k * dx; py -= k * dy; pz -= k * dz; l = Math.max(1e-5f, len(px, py, pz)); px /= l; py /= l; pz /= l; float qx = dy * pz - dz * py, qy = dz * px - dx * pz, qz = dx * py - dy * px;
            for (int s = 0; s <= sides; s++) { float c = cos(TAU * s / sides), e = sin(TAU * s / sides), nx = px * c + qx * e, ny = py * c + qy * e, nz = pz * c + qz * e; int col = shade(DARK, i > shaft + 1 ? TIP : BONE, nx, ny, nz); if (near && i < shaft && i % 3 == 1) col = blend(col, GROOVE, 0.55f); m.node(X[i] + nx * W[i], Y[i] + ny * W[i], Z[i] + nz * W[i], 0.4f, 0.4f, col | 0xFF000000); }
        }
        m.net(MOON, false, sides + 1);
    }

    /** Point i of an arm that breaks: it snaps at every joint and the pieces drop, each at its own pace. */
    private static void apart(int i, int n, float gone, float reach) { int piece = (i + 1) / 3; if (i % 3 == 1 && i < n - 4) W[i] *= Math.max(0, 1 - 4 * gone); Y[i] -= reach * 0.55f * gone * gone * (0.35f + 1.3f * rnd(piece, 9)); X[i] += reach * 0.10f * gone * (rnd(piece, 10) - 0.5f); Z[i] += reach * 0.10f * gone * (rnd(piece, 11) - 0.5f); }

    private static void spike(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float half, float turn) { if (len(dx, dy, dz) > 0.03f) point3(m, x, y, z, dx, dy, dz, half, half * 1.15f, 0.10f, 0.85f, 6, turn, DARK, BONE, 1); }

    /** A splinter that tumbles. */
    private static void splinter(MagicMesh m, float x, float y, float z, float l, float turn) { if (l > 0.02f) { float c = cos(turn), s = sin(turn); point3(m, x, y, z, c * l, s * l * 0.8f, s * c * l, l * 0.17f, l * 0.10f, 0.4f, 0.6f, 4, turn, DARK, BONE, 1); } }

    /** Bone Spear: three arms of bone shoot out of the hand, twisting round each other into one lance; where it strikes it splits into a crown of claws that close on the target; then it breaks into splinters. */
    @Override public void cast(MagicMesh m, float t, float dur, float L, float p, int kind) {
        float arrive = 0.42f * dur, go = clamp(t / arrive), h = clamp((t - arrive) / (dur - arrive)), x = L * go * (0.45f + 0.55f * go), split = ease((h - 0.03f) * 6), fall = smooth((h - 0.52f) / 0.42f), left = 1 - fall; int pieces = Math.max(3, Math.min(11, Math.round(L / (0.55f * p))));
        m.halo(0, 0, 0, 0.35f * p, 0.8f * p, alpha(VIOLET, 0.7f * (1 - h)));
        if (left > 0.13f && x > 0.08f) for (int k = 0; k < 3; k++) {                             // the lance: three strands of one drill
            int n = Math.min(38, pieces * 3 + 2), sides = m.some(7, 4); float a0 = k * TAU / 3 + t * 0.12f * (1 - split), px = 0, py = 1, pz = 0;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), at = x * f, near = clamp((x - at) / (0.9f * p)), a = a0 + at * 1.5f / p, q = 0.125f * p * (0.25f + 0.75f * near) * smooth(at * 5 / p); X[i] = at; Y[i] = cos(a) * q; Z[i] = sin(a) * q; W[i] = p * 0.105f * (1 - smooth((fall - 0.45f) / 0.42f)) * (0.10f + 0.90f * smooth(near)) * (i % 3 == 0 ? 1.40f : i % 3 == 1 ? 0.82f : 0.90f); if (fall > 0) apart(i, n + 9, fall, 1.6f * p); }
            for (int i = 0; i < n; i++) for (int s = 0; s <= sides; s++) { float c = cos(TAU * s / sides), e = sin(TAU * s / sides); int col = shade(DARK, BONE, 0.1f, c, e); if (i % 3 == 1) col = blend(col, GROOVE, 0.55f); m.node(X[i], Y[i] + c * W[i], Z[i] + e * W[i], 0.4f, 0.4f, col | 0xFF000000); } m.net(MOON, false, sides + 1);
        }
        if (h <= 0) { spike(m, x - 0.10f * p, 0, 0, 0.75f * p * smooth(go * 5), 0, 0, 0.13f * p, t * 0.5f); m.halo(x, 0, 0, 0.3f * p, 0.7f * p, alpha(VIOLET, 0.55f)); }
        for (int i = 0, n = m.some(9, 4); i < n; i++) { float f = (i + 0.7f) / n, b = clamp((x - L * f) / (0.8f * p)) * left; if (b <= 0.05f || L * f < 0.3f * p) continue; float a = i * 2.4f; spike(m, L * f, cos(a) * 0.12f * p, sin(a) * 0.12f * p, 0.26f * p * b, cos(a) * 0.38f * p * b, sin(a) * 0.38f * p * b, 0.055f * p, a); }
        if (h > 0) {
            m.light(L, 0, 0, 1.2f * p, VIOLET, clamp(1 - h * 4)); int n = m.some(9, 6);
            for (int i = 0; i < n; i++) { float a = i * TAU / n + 0.3f, c = cos(a), d = sin(a), far = 0.9f + 0.4f * rnd(i, 1), close = 0.55f * smooth((h - 0.12f) * 5); arm(m, L - 0.15f * p, 0, 0, L + 0.85f * p * far, c * p * (1.0f - close) * far, d * p * (1.0f - close) * far, -0.10f * p, c * 0.42f * p, d * 0.42f * p, 0.2f, -c * 1.3f, -d * 1.3f, 0.095f * p, 4, split, left); }
            crumble(m, L, 0, 0, p, h, fall, t); if (fall > 0) for (int i = 0, k = m.some(14, 5); i < k; i++) { float f = (i + 0.5f) / k; splinter(m, L * f, -1.0f * p * fall * fall * (0.6f + rnd(i, 4)), 0.4f * p * (rnd(i, 5) - 0.5f) * (1 + fall), 0.34f * p * (1 - fall * fall), i * 1.7f + t * 0.3f); }
        }
    }

    private static void crumble(MagicMesh m, float x, float y, float z, float p, float h, float fall, float t) { for (int i = 0, n = m.some(18, 6); i < n; i++) { float d = p * (0.3f + 1.4f * ease(h * 1.4f) * (0.6f + 0.6f * rnd(i, 7))); splinter(m, x + FlowSolids.way(i, n, 0) * d, y + FlowSolids.way(i, n, 1) * d + 0.5f * p * h - 1.7f * p * h * h, z + FlowSolids.way(i, n, 2) * d, p * (0.14f + 0.14f * rnd(i, 8)) * (1 - h * h), i * 2.1f + t * 0.35f); } }

    /** Bone Cage: great ribs break out of the ground round the rim and close above like the chest of a giant, held by a spine; claws of bone grow between them. */
    @Override public void zone(MagicMesh m, float t, float dur, float r) {
        float over = clamp((t - dur + 9) / 9), left = 1 - smooth(over), s = 0.42f + 0.15f * r, high = 2.0f * s + 0.28f * r; if (left <= 0.02f) return;
        m.halo(0, high * 0.9f, 0, 0.5f * s, 1.3f * s, alpha(VIOLET, 0.35f * left * smooth(t / 9)));
        int n = m.some(12, 8) / 2 * 2;
        for (int i = 0; i < n; i++) {                                                           // the ribs
            float a = (i + 0.5f) * TAU / n, g = ease((t - 0.5f * (i % 4)) / 8) * (1 - 0.9f * ease(over)), c = cos(a), d = sin(a), top = high * (1 + 0.03f * sin(t * 0.12f + i)), sway = 0.02f * r * sin(t * 0.15f + i * 1.3f), big = i % 2 == 0 ? 1 : 0.86f;
            arm(m, c * r, -0.12f, d * r, c * r * 0.10f + sway * d, top * big, d * r * 0.10f - sway * c, c * r * 0.34f, high * 0.20f, d * r * 0.34f, -c * 0.5f, -1.2f, -d * 0.5f, 0.155f * s * big, 6, g, 1);
            m.sprite(SOFT, true, c * r, 0.12f * s, d * r, 0.45f * s, 0, alpha(VIOLET, 0.45f * g));
        }
        for (int i = 0, k = m.some(28, 12); i < k; i++) {                                       // teeth of bone along the rim and a few inside
            boolean in = i % 5 == 4; float a = i * TAU / k + 0.07f, q = in ? r * (0.35f + 0.4f * rnd(i, 1)) : r * (0.96f + 0.10f * rnd(i, 1)), g = ease((t - 1 - 5 * rnd(i, 2)) / 5) * left, l = s * (in ? 0.45f : 0.55f + 0.65f * rnd(i, 3)) * g, c = cos(a), d = sin(a), out = in ? 0.15f : 0.45f; if (g < 0.05f) continue; spike(m, c * q, -0.04f, d * q, c * out * l + 0.2f * l * (rnd(i, 4) - 0.5f), l, d * out * l + 0.2f * l * (rnd(i, 5) - 0.5f), s * 0.105f, a);
        }
        for (int i = 0, k = m.some(9, 4); i < k; i++) { float f = i / (float) k; ring(m, high * 0.93f, f, s, t, left); }
        for (int i = 0, k = m.some(9, 4); i < k; i++) { float f = frac(t * 0.012f + rnd(i, 6)), a = i * 2.4f + 0.02f * t, q = r * (0.25f + 0.6f * rnd(i, 7)); splinter(m, cos(a) * q, high * 0.8f * f, sin(a) * q, s * 0.16f * smooth(f * 6) * (1 - smooth((f - 0.8f) / 0.2f)) * left, t * 0.05f + i * 2); }
    }
    /** One vertebra of the ring that holds the ribs at the top. */
    private static void ring(MagicMesh m, float y, float f, float s, float t, float left) { float a = f * TAU + 0.02f * t, g = ease((t - 5) / 6) * left, c = cos(a), d = sin(a), q = 0.62f * s; if (g < 0.05f) return; rock(m, c * q, y, d * q, 0.20f * s * g, a, DARK, BONE); spike(m, c * q * 1.2f, y, d * q * 1.2f, c * 0.22f * s * g, 0.30f * s * g, d * 0.22f * s * g, 0.06f * s * g, a); }

    /** Bone Burst: out of the point long arms of bone shoot to all sides in a blink, thickest first; they stand for a breath with their claws bent, then crack and fall as splinters. */
    @Override public void burst(MagicMesh m, float t, float dur, float p) {
        float h = clamp(t / dur), fall = smooth((h - 0.58f) / 0.40f), left = 1 - fall, sag = 0.7f * p * fall * fall;
        m.light(0, 0, 0, 2.0f * p, VIOLET, clamp(1 - h * 4)); m.sprite(SOFT, true, 0, 0.35f * p, 0, 1.35f * p, 0, alpha(VIOLET, 0.75f * left));
        for (int i = 0, n = m.some(13, 9); i < n; i++) {
            float dx = FlowSolids.way(i, n, 0), dy = FlowSolids.way(i, n, 1), dz = FlowSolids.way(i, n, 2); dy = dy * 0.75f + 0.18f; float l = p * (2.05f + 1.0f * rnd(i, 1)) * (dy < -0.25f ? 0.5f : 1), g = ease((h - 0.05f * rnd(i, 2)) * 7) * (1 + 0.08f * sin(clamp(h * 6) * PI)), turn = i * 1.9f, sx = cos(turn) * 0.13f * l, sy = 0.12f * l, sz = sin(turn) * 0.13f * l;
            arm(m, dx * 0.1f * p, dy * 0.1f * p, dz * 0.1f * p, dx * l, dy * l, dz * l, sx, sy, sz, -sx * 6 / l, -1.0f, -sz * 6 / l, p * (0.095f + 0.035f * rnd(i, 3)), 6, Math.min(1.06f, g), left);
        }
        for (int i = 0, n = m.some(11, 6); i < n; i++) { float dx = FlowSolids.way(i, n, 2), dy = FlowSolids.way(i, n, 0), dz = FlowSolids.way(i, n, 1), l = p * 0.62f * ease(h * 8) * left; spike(m, dx * 0.12f * p, dy * 0.12f * p - sag, dz * 0.12f * p, dx * l, dy * l, dz * l, 0.085f * p * left, i); }
        crumble(m, 0, 0, 0, p, h, fall, t);
    }
}
