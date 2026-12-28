package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowWet.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Dice Magic: the die is thrown, everybody waits, and the eyes that lie on top decide. White dice with black eyes and one red one, in violet magic; as many lights come out of a die as it shows eyes. */
final class DiceFlow implements FlowTrio {
    private static final int IVORYD = 0xFF9A8FB8, IVORY = 0xFFFFFFFF, PIP = 0xFF1C1220, RED = 0xFFD8242C, REDD = 0xFF7A1018, GOLD = 0xFFFFD868, SUN = 0xFFFFFCE6, VIOLET = 0xFFA050FF, LILAC = 0xFFE0C0FF, NIGHT = 0xFF3A1470;
    private static final float[] R = new float[9], G = {-1, -0.82f, 0.82f, 1};

    /** Sets the way the next die lies: turned by a round the axis. Its six looks along +y. */
    private static void turn(float ax, float ay, float az, float a) {
        float l = Math.max(1e-4f, len(ax, ay, az)), c = cos(a), s = sin(a), k = 1 - c; ax /= l; ay /= l; az /= l;
        R[0] = c + ax * ax * k; R[1] = ay * ax * k + az * s; R[2] = az * ax * k - ay * s; R[3] = ax * ay * k - az * s; R[4] = c + ay * ay * k; R[5] = az * ay * k + ax * s; R[6] = ax * az * k + ay * s; R[7] = ay * az * k - ax * s; R[8] = c + az * az * k;
    }
    /** A die, {@code s} half its side. */
    private static void die(MagicMesh m, float x, float y, float z, float s, boolean red) {
        if (s < 0.02f) return; boolean plain = m.some(100, 0) < 30; int dark = red ? REDD : IVORYD, light = red ? 0xFFF0504C : IVORY, pip = red ? SUN : PIP;
        for (int f = 0; f < 6; f++) {
            int g = f / 2 * 3, u = (g + 3) % 9, v = (g + 6) % 9; float d = f % 2 == 0 ? 1 : -1, nx = R[g] * d, ny = R[g + 1] * d, nz = R[g + 2] * d;
            if (nx * (m.eye(0) - x - nx * s) + ny * (m.eye(1) - y - ny * s) + nz * (m.eye(2) - z - nz * s) < 0) continue; int w = plain ? 2 : 4;
            for (int i = 0; i < w; i++) for (int k = 0; k < w; k++) {
                float a = plain ? i * 2 - 1 : G[i], b = plain ? k * 2 - 1 : G[k]; boolean ea = !plain && (i == 0 || i == 3), eb = !plain && (k == 0 || k == 3); float h = ea && eb ? 0.86f : ea || eb ? 0.93f : 1, p = ea && eb ? 0.86f : ea ? 0.93f : Math.abs(a), q = ea && eb ? 0.86f : eb ? 0.93f : Math.abs(b), sa = Math.signum(a) * p, sb = Math.signum(b) * q, ta = ea ? Math.signum(a) : 0, tb = eb ? Math.signum(b) : 0;
                int c = shade(dark, light, (nx + R[u] * ta + R[v] * tb) * (ea && eb ? 0.58f : ea || eb ? 0.71f : 1), (ny + R[u + 1] * ta + R[v + 1] * tb) * (ea && eb ? 0.58f : ea || eb ? 0.71f : 1), (nz + R[u + 2] * ta + R[v + 2] * tb) * (ea && eb ? 0.58f : ea || eb ? 0.71f : 1));
                m.node(x + s * (nx * h + R[u] * sa + R[v] * sb), y + s * (ny * h + R[u + 1] * sa + R[v + 1] * sb), z + s * (nz * h + R[u + 2] * sa + R[v + 2] * sb), 0.4f, 0.4f, c);
            }
            m.net(MOON, false, w); int many = f == 2 ? 6 : f == 3 ? 1 : f == 0 ? 2 : f == 1 ? 5 : f == 4 ? 3 : 4;
            for (int i = 0; i < many; i++) { float a, b; if (many % 2 == 1 && i == many - 1) a = b = 0; else { a = i % 2 == 0 ? -0.5f : 0.5f; b = i < 2 ? a : i < 4 ? -a : 0; if (many == 6 || many == 4 || many == 5) b = i < 2 ? -0.5f : i < 4 ? 0.5f : 0; } float e = many == 1 ? 0.34f : 0.19f, h = 1.014f;
                for (int k = 0; k < 4; k++) { float o = a + (k % 2 == 0 ? -e : e), q = b + (k < 2 ? -e : e); m.node(x + s * (nx * h + R[u] * o + R[v] * q), y + s * (ny * h + R[u + 1] * o + R[v + 1] * q), z + s * (nz * h + R[u + 2] * o + R[v + 2] * q), 0.4f, 0.4f, many == 1 && !red ? RED : pip); } m.net(MOON, false, 2); }
        }
    }
    /** The die lies with the face {@code n} (1 to 6) on top, turned by {@code yaw}, and still has {@code roll} to go round the level axis ax, az. */
    private static void lie(int n, float yaw, float ax, float az, float roll) {
        // where the sides that show 6, 1 | 2, 5 | 3, 4 look: each pair is one row of R
        float c = cos(yaw), s = sin(yaw); int up = n == 6 || n == 1 ? 1 : n == 2 || n == 5 ? 0 : 2; float d = n == 6 || n == 2 || n == 3 ? 1 : -1;
        for (int g = 0; g < 3; g++) { int k = (g - up + 3) % 3; float x = k == 1 ? c * d : k == 2 ? s : 0, y = k == 0 ? d : 0, z = k == 1 ? -s * d : k == 2 ? c : 0; float cr = cos(roll), sr = sin(roll), dot = (x * ax + z * az) * (1 - cr); R[g * 3] = x * cr + -az * y * sr + ax * dot; R[g * 3 + 1] = y * cr + (az * x - ax * z) * sr; R[g * 3 + 2] = z * cr + ax * y * sr + az * dot; }
    }
    /** The place of the i-th of n eyes, in halves of a side: 0 across, 1 along. */
    private static float eyeAt(int i, int n, int axis) { if (n % 2 == 1 && i == n - 1) return 0; float a = i % 2 == 0 ? -0.5f : 0.5f, b = i < 2 ? a : i < 4 ? -a : 0; if (n >= 4) b = i < 2 ? -0.5f : i < 4 ? 0.5f : 0; return axis == 0 ? a : b; }

    /** The answer: a ring of violet light runs round the die that lies still, and one light rises out of it for every eye it shows. {@code g} 0..1. */
    private static void answer(MagicMesh m, float x, float y, float z, float s, int n, float g, float t) {
        if (g <= 0 || g >= 1) return; float on = smooth(g * 6) * (1 - smooth((g - 0.75f) / 0.25f)); m.halo(x, y, z, 0.6f * s, 2.9f * s * on, alpha(n == 6 ? GOLD : VIOLET, 0.75f)); hoop(m, x, y - 0.93f * s, z, 0, 1, 0, 1.95f * s * ease(g * 3), 0.045f * s, 0.03f * s, t * 0.05f, 26, NIGHT, n == 6 ? GOLD : VIOLET, on);
        for (int i = 0; i < n; i++) { float f = clamp((g - 0.05f * i) / 0.75f), up = ease(f), a = i * TAU / n + 2.2f * up, q = s * (0.35f + 0.85f * up), r = 0.20f * s * smooth(f * 6) * (1 - smooth((f - 0.75f) / 0.25f)), px = x + cos(a) * q, py = y + s * (1 + 2.6f * up), pz = z + sin(a) * q; if (r < 0.01f) continue; m.orb(MOON, false, px, py, pz, r, 0, n == 6 ? SUN : LILAC, EVEN, 9); m.halo(px, py, pz, r, 2.6f * r, alpha(n == 6 ? GOLD : VIOLET, 0.9f)); m.streak(SOFT, true, px, py, pz, -cos(a) * 0.3f * s, -1.1f * s * (1 - f), -sin(a) * 0.3f * s, 0.7f * r, alpha(VIOLET, 0), alpha(n == 6 ? GOLD : VIOLET, 0.9f)); }
    }
    /** What the die shows when no roll was sent along. */
    private static int eyes(int kind, int k) { int n = kind >> 3 * k & 7; return n >= 1 && n <= 6 ? n : k == 0 ? 6 : 3; }

    /** Two dice leave the hand in an arc, bounce twice before the target, roll out and lie still; then the eyes on top light up, rise and go over to the target. {@code kind}: the two rolls, three bits each. */
    @Override public void cast(MagicMesh m, float t, float dur, float L, float p, int kind) {
        float e = clamp(t / dur), go = clamp(e / 0.42f), foot = -0.98f, s = 0.36f * p * (0.7f + 0.3f * smooth(go * 4)) * (1 - smooth((e - 0.88f) / 0.12f)), rest = Math.max(0.5f * L, L - 1.5f * p - 0.3f);
        for (int k = 0; k < 2; k++) {
            int n = eyes(kind, k); float side = (k == 0 ? -1 : 1) * p, f = clamp(go * 1.05f - 0.05f * k), run = ease(f) * 0.5f + f * 0.5f, x = rest * run + 0.45f * k * p * run, z = side * mix(0.12f, 0.62f, run), hop = f < 0.55f ? (1 - f / 0.55f) * 0.98f + 1.25f * 4 * (f / 0.55f) * (1 - f / 0.55f) * p : f < 0.84f ? 0.48f * p * 4 * ((f - 0.55f) / 0.29f) * (1 - (f - 0.55f) / 0.29f) : 0.12f * p * sin(PI * (f - 0.84f) / 0.16f), y = foot + s + Math.max(0, hop);
            if (go < 1) { float w = (1 - f) * 0.9f; m.streak(SOFT, true, x, y, z, -Math.min(x, 2.2f * p) * w, 0.35f * p * w, 0, 0.36f * p, alpha(VIOLET, 0), alpha(VIOLET, 0.75f * w)); }
            lie(n, 0.5f + 0.7f * k, 0.25f * side, -0.97f, 11 * (1 - f) * (1 - f)); die(m, x, y, z, s, k == 1); float g = clamp((e - 0.42f) / 0.50f); answer(m, x, y, z, s, n, g, t);
            for (int i = 0; i < n; i++) { float a = clamp((g - 0.38f - 0.05f * i) / 0.30f); if (a <= 0 || a >= 1) continue; float b = a * a, w = (rnd(i, k) - 0.5f) * 1.2f * p, px = mix(x, L, b), py = mix(y + 3.2f * s, 0, b) + 0.35f * p * sin(PI * a), pz = mix(z, 0, b) + w * sin(PI * a); m.orb(MOON, false, px, py, pz, 0.085f * p, 0, n == 6 ? SUN : LILAC, EVEN, 8); m.halo(px, py, pz, 0.1f, 0.30f * p, alpha(n == 6 ? GOLD : VIOLET, 1)); m.streak(SOFT, true, px, py, pz, (x - L) * 0.16f, 0.2f * p, 0, 0.10f * p, alpha(VIOLET, 0), alpha(n == 6 ? GOLD : VIOLET, 0.9f)); }
        }
    }

    /** The table of fate: a ring of violet light with six fields; six dice roll round on it one after another, lie still, and show what the next ones of you get. */
    @Override public void zone(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 9) / 9), s = 0.30f + 0.062f * r, in = ease(t / 9) * left; if (in < 0.04f) return; float q = r * in;
        m.sprite(SOFT, true, 0, 0.25f * s, 0, 1.1f * r, 0, alpha(VIOLET, 0.35f * in)); hoop(m, 0, 0.05f, 0, 0, 1, 0, q, 0.075f * s, 0.05f * s, 0, 48, NIGHT, LILAC, 1); hoop(m, 0, 0.05f, 0, 0, 1, 0, 0.42f * q, 0.05f * s, 0.04f * s, 0, 36, NIGHT, VIOLET, 1);
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + 0.52f, c = cos(a), d = sin(a); box(m, c * 0.71f * q, 0.05f, d * 0.71f * q, c * 0.29f * q, 0, d * 0.29f * q, 0, 0.035f * s, 0, -d * 0.04f * s, 0, c * 0.04f * s, NIGHT, VIOLET, 1); }
        for (int i = 0, k = m.some(6, 3); i < k; i++) {
            float beat = Math.max(0, t / 34 - i * 0.018f), ph = frac(beat), run = clamp(ph / 0.45f); int no = (int) Math.floor(beat), n = 1 + (int) (rnd(no, 40 + i) * 5.999f); float from = i * TAU / 6 + no * TAU / 6, a = from + TAU / 6 * ease(run), w = q * 0.71f, g = ease((t - 4 - 1.2f * i) / 6) * left, h = 1.15f * s * g, c = cos(a), d = sin(a), hop = run < 0.6f ? 2.3f * s * 4 * (run / 0.6f) * (1 - run / 0.6f) : 0.6f * s * sin(PI * (run - 0.6f) / 0.4f);
            if (g < 0.05f) continue; lie(n, -a, -c, -d, 9 * (1 - run) * (1 - run)); die(m, c * w, 0.07f + h + Math.max(0, hop), d * w, h, i == 2 || i == 5); answer(m, c * w, 0.07f + h, d * w, h, n, clamp((ph - 0.45f) / 0.52f), t);
        }
    }

    /** A handful of luck: dice jump out of a ring of violet light, turn in the air, drop and lie still round the middle, and each lights up with what it shows. Nothing goes off. */
    @Override public void burst(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), foot = -0.95f * p, gone = 1 - smooth((e - 0.86f) / 0.14f); hoop(m, 0, foot + 0.05f * p, 0, 0, 1, 0, 0.75f * p * ease(e * 6), 0.05f * p, 0.03f * p, t * 0.08f, 30, NIGHT, LILAC, 1 - smooth((e - 0.45f) / 0.3f)); m.light(0, foot + 0.2f * p, 0, 1.1f * p, VIOLET, clamp(1 - e * 2.4f));
        for (int i = 0, n = m.some(7, 4); i < n; i++) {
            float f = clamp((e - 0.025f * i) / 0.44f), a = i * TAU / n + 0.5f * rnd(i, 1), q = p * (0.95f + 0.75f * rnd(i, 2)) * (0.25f + 0.75f * ease(f)), s = p * (0.23f + 0.06f * rnd(i, 3)) * smooth(f * 8) * gone, u = clamp(f / 0.68f), hop = p * (f < 0.68f ? (1.9f + 0.7f * rnd(i, 4)) * 4 * u * (1 - u) : 0.30f * sin(PI * (f - 0.68f) / 0.32f)), c = cos(a), d = sin(a); int no = 1 + (int) (rnd(i, 7) * 5.999f); if (s < 0.02f) continue;
            lie(no, 2.4f * i, d, -c, 13 * (1 - f) * (1 - f)); die(m, c * q, foot + s + hop, d * q, s, i % 3 == 2); if (f < 1) m.streak(SOFT, true, c * q, foot + s + hop, d * q, -c * 0.7f * p * (1 - f), (f < 0.34f ? -1 : 1) * 0.6f * p, -d * 0.7f * p * (1 - f), 0.22f * p, alpha(VIOLET, 0), alpha(VIOLET, 0.8f * (1 - f))); answer(m, c * q, foot + s, d * q, s, no, clamp((e - 0.47f - 0.02f * i) / 0.42f), t);
        }
    }
}
