package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Bone Magic, Zenon's: long thin grey bones, jointed like fingers and sharp at the end, that grow out of the caster's own body, stab from every side, close round him as a shield and slide back into him. */
final class BoneFlow implements FlowTrio {
    private static final int BONE = 0xFFF4F1E6, DARK = 0xFF6F6C7C, GROOVE = 0xFF4A4658, TIP = 0xFFFFFFFF;
    private static final float[] JX = new float[10], JY = new float[10], JZ = new float[10];

    /** A limb of {@code joints} straight bones on the way from a over the bow s to b; the last one is a long spike. {@code g} 0..1 how far it has come out of a: it slides out, it does not stretch. */
    private static void limb(MagicMesh m, float ax, float ay, float az, float bx, float by, float bz, float sx, float sy, float sz, float half, int joints, float g, int salt) {
        g = Math.min(1, g); if (g < 0.05f) return;
        boolean near = m.some(100, 20) > 30; int per = near ? 3 : 1, n = joints * per + (near ? 2 : 1), sides = m.some(6, 4); float px = 0.31f, py = 0.2f, pz = 0.93f, kink = 0.045f * len(bx - ax, by - ay, bz - az), sl = Math.max(1e-4f, len(sx, sy, sz));
        for (int j = 0; j <= joints; j++) {
            float f = j == joints ? 1 : j * 0.80f / (joints - 1f), u = Math.max(0, f - (1 - g)), b = 4 * u * (1 - u), o = j == 0 || j == joints ? 0 : (rnd(salt, j + 3) - 0.38f) * 2.2f * kink * smooth(u * 6);
            JX[j] = ax + (bx - ax) * u + sx * b + sx / sl * o; JY[j] = ay + (by - ay) * u + sy * b + sy / sl * o; JZ[j] = az + (bz - az) * u + sz * b + sz / sl * o;
        }
        for (int i = 0; i < n; i++) {
            int j = Math.min(joints - 1, i / per); float f = Math.min(1, (i - j * per) / (float) (j == joints - 1 ? n - 1 - j * per : per)); X[i] = mix(JX[j], JX[j + 1], f); Y[i] = mix(JY[j], JY[j + 1], f); Z[i] = mix(JZ[j], JZ[j + 1], f);
            float thin = 1 - 0.32f * j / joints; W[i] = half * (j == joints - 1 ? (f == 0 ? 1.35f : (1 - f) * 0.95f + 0.02f) * thin : thin * (!near ? 1 : i % 3 == 0 ? 1.45f : i % 3 == 1 ? 0.78f : 0.70f)); if (i == 0) W[i] = half * 0.6f;
        }
        for (int i = 0; i < n; i++) {
            int a = Math.max(0, i - 1), b = Math.min(n - 1, i + 1); float dx = X[b] - X[a], dy = Y[b] - Y[a], dz = Z[b] - Z[a], l = Math.max(1e-5f, len(dx, dy, dz)); dx /= l; dy /= l; dz /= l;
            float k = px * dx + py * dy + pz * dz; px -= k * dx; py -= k * dy; pz -= k * dz; l = Math.max(1e-5f, len(px, py, pz)); px /= l; py /= l; pz /= l; float qx = dy * pz - dz * py, qy = dz * px - dx * pz, qz = dx * py - dy * px; boolean spike = i >= (joints - 1) * per;
            for (int s = 0; s <= sides; s++) { float c = cos(TAU * s / sides), e = sin(TAU * s / sides), nx = px * c + qx * e, ny = py * c + qy * e, nz = pz * c + qz * e; int col = shade(DARK, spike && i > (joints - 1) * per ? TIP : BONE, nx, ny, nz); if (near && !spike && i % 3 != 0) col = blend(col, GROOVE, i % 3 == 1 ? 0.42f : 0.18f); m.node(X[i] + nx * W[i], Y[i] + ny * W[i], Z[i] + nz * W[i], 0.4f, 0.4f, col | 0xFF000000); }
        }
        m.net(MOON, false, sides + 1);
    }

    private static void spike(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float half, float turn) { if (len(dx, dy, dz) > 0.03f) point3(m, x, y, z, dx, dy, dz, half, half * 1.15f, 0.10f, 0.85f, 6, turn, DARK, BONE, 1); }
    /** Chips of bone and dust where a spike went in. */
    private static void chips(MagicMesh m, float x, float y, float z, float p, float e, int many, int salt) {
        if (e <= 0 || e >= 1) return; for (int i = 0, n = m.some(many, many / 3 + 1); i < n; i++) { float d = p * ease(e * 1.4f) * (0.5f + 0.7f * rnd(i, salt)), l = p * 0.17f * (0.6f + rnd(i, salt + 1)) * (1 - e * e), a = i * 2.1f + e * 9; spike(m, x + way(i, n, 0) * d, y + way(i, n, 1) * d + 0.5f * p * e - 1.6f * p * e * e, z + way(i, n, 2) * d, l * cos(a), l * sin(a), l * 0.4f, l * 0.24f, a); }
    }

    /** Eternal Fangs: a fan of jointed bones breaks out of the caster, bows wide and stabs through the target from every side; then they slide back into the body. */
    @Override public void cast(MagicMesh m, float t, float dur, float L, float p, int kind) {
        float arrive = 0.42f * dur, h = clamp((t - arrive) / (dur - arrive)), back = 1 - smooth((h - 0.42f) / 0.50f);
        for (int i = 0, n = m.some(10, 5); i < n; i++) {
            float a = i * TAU / n + 0.35f, c = cos(a), d = sin(a), g = h > 0 ? back : ease(t / arrive * (1.0f + 0.10f * rnd(i, 1)) - 0.10f * rnd(i, 1)), wide = p * (0.75f + 0.55f * rnd(i, 2)) + 0.05f * L, in = 0.42f * p, up = 0.35f * wide;
            limb(m, -0.10f * p, c * 0.16f * p, d * 0.16f * p, L + p * (0.15f + 0.45f * rnd(i, 3)), -c * in, -d * in, -0.05f * L, c * wide + up, d * wide, 0.068f * p, 7, g, i);
        }
        float g = ease(t / (0.30f * dur)) * (h > 0 ? back : 1);                                  // those that stay behind him, curling like a claw
        for (int i = 0, n = m.some(7, 3); i < n; i++) { float a = (i + 0.5f) * PI / n, c = cos(a), d = sin(a), w = 0.05f * sin(t * 0.5f + i); limb(m, -0.12f * p, 0, 0, p * (0.75f + w), p * (0.35f + 1.35f * d), p * (1.75f * c + w), -0.95f * p, p * 0.75f * d, p * 0.65f * c, 0.058f * p, 5, g, i + 20); }
        if (h > 0) {
            m.light(L, 0, 0, 0.9f * p, TIP, clamp(1 - h * 5)); chips(m, L, 0, 0, p, h * 1.3f, 12, 7);
            float grow = ease((h - 0.04f) * 7) * back; for (int i = 0, n = m.some(9, 4); i < n; i++) { float l = p * (0.65f + 0.4f * rnd(i, 5)) * grow; spike(m, L, 0, 0, way(i, n, 0) * l, way(i, n, 1) * l, way(i, n, 2) * l, 0.055f * p, i); }
        }
    }

    /** The bones come out of whoever stands in the middle, arch over and stab the ground all round, over and over, a cage of long fingers; in the end they are drawn back into him. */
    @Override public void zone(MagicMesh m, float t, float dur, float r) {
        float over = clamp((t - dur + 10) / 10), back = 1 - smooth(over), s = 0.42f + 0.15f * r, y0 = 1.05f;
        for (int i = 0, n = m.some(13, 8); i < n; i++) {
            float a = i * TAU / n, c = cos(a), d = sin(a), g = ease((t - 0.35f * (i * 4 % n)) / 7) * back, beat = frac(t * 0.030f + rnd(i, 1)), lift = beat > 0.80f ? sin((beat - 0.80f) / 0.20f * PI) : 0, q = r * (i % 3 == 2 ? 0.58f : 0.94f) * (1 + 0.05f * lift), high = 0.30f * r + 0.9f * s, side = 0.22f * r * (i % 2 == 0 ? 1 : 0.6f);
            limb(m, c * 0.12f, y0, d * 0.12f, c * q, 0.9f * s * lift - 0.06f, d * q, c * 0.12f * r - d * side, high, d * 0.12f * r + c * side, 0.078f * s, 6, g, i);
            if (g > 0.95f && beat < 0.16f) chips(m, c * q, 0.05f, d * q, 0.55f * s, beat / 0.16f, 4, i);
        }
        for (int i = 0, n = m.some(6, 3); i < n; i++) { float a = i * TAU / n + 0.4f, c = cos(a), d = sin(a), w = 0.12f * s * sin(t * 0.13f + i * 2), g = ease((t - 2 - i) / 8) * back; limb(m, 0, y0 + 0.2f, 0, c * r * 0.42f + w, y0 + 1.15f * s + 0.10f * r, d * r * 0.42f - w, -c * 0.10f * r, 0.75f * s + 0.10f * r, -d * 0.10f * r, 0.062f * s, 5, g, i + 30); }
    }

    /** Bones close round the body like the fingers of a fist, hold what comes, then snap open and stab outwards; they slide back in at the end. */
    @Override public void burst(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), g = ease(e * 7) * (1 - smooth((e - 0.68f) / 0.30f)), open = ease((e - 0.26f) * 9);
        for (int i = 0, n = m.some(14, 8); i < n; i++) {
            float a = i * 2.39996f, dy = 0.92f - 1.45f * (i + 0.5f) / n, flat = (float) Math.sqrt(Math.max(0.05f, 1 - dy * dy)), c = cos(a) * flat, d = sin(a) * flat, turn = a + 2.0f, l = p * (1.95f + 0.75f * rnd(i, 1)) * (dy < -0.2f ? 0.72f : 1);
            float cx = cos(turn) * 0.75f * p, cy = p * (0.95f - 1.7f * rnd(i, 2)), cz = sin(turn) * 0.75f * p, bx = mix(cx, c * l, open), by = mix(cy, dy * l, open), bz = mix(cz, d * l, open), hug = p * (1.25f - 1.0f * open);
            limb(m, 0, 0.05f * p, 0, bx, by, bz, c * hug, dy * hug * 0.8f + 0.12f * p, d * hug, 0.066f * p, 6, g, i);
        }
        if (open > 0) { m.light(0, 0, 0, 1.2f * p, TIP, 0.7f * clamp(1 - (e - 0.26f) * 7)); chips(m, 0, 0, 0, 1.7f * p, (e - 0.26f) * 2.2f, 14, 9); }
    }

    /** Worn: ribs that came out of his back lie round the chest, a collar of spikes on the shoulders, a belt of vertebrae; they settle as he breathes. */
    @Override public void armour(MagicMesh m, float t, float dur, float p) {
        float over = clamp((t - dur + 10) / 10), g = ease(t / 6) * (1 - smooth(over)), s = Math.min(1.12f, 0.8f + 0.22f * p), breath = 1 + 0.025f * sin(t * 0.16f);
        for (int row = 0; row < 4; row++) for (int k = 0; k < 4; k++) { float a = k * TAU / 4 + 0.4f + row * 0.35f, b = a + 1.35f, q = 0.47f * s * breath, y = (-0.18f + 0.17f * row) * s, w = 0.24f * s; limb(m, cos(a) * q, y, sin(a) * q, cos(b) * q, y - 0.10f * s, sin(b) * q, cos((a + b) / 2) * w, 0, sin((a + b) / 2) * w, 0.045f * s, 3, g, row * 4 + k); }
        for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = i * TAU / n, c = cos(a), d = sin(a), l = s * (0.30f + 0.16f * (i % 2)) * g; spike(m, c * 0.42f * s, 0.46f * s, d * 0.42f * s, c * l, 0.75f * l, d * l, 0.055f * s, a); rock(m, c * 0.46f * s, -0.32f * s, d * 0.46f * s, 0.085f * s * g, a, DARK, BONE); }
        if (over > 0) chips(m, 0, 0, 0, 0.9f, over, 8, 3);
    }
}
