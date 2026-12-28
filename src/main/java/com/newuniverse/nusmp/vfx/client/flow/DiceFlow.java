package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowWet.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Dice Magic: ivory dice with rounded edges that tumble, bounce and settle, on green felt with a rim of wood, stacks of chips and a flash of gold when the throw is good. */
final class DiceFlow implements FlowTrio {
    private static final int IVORYD = 0xFFB08E5E, IVORY = 0xFFFFF9E8, PIP = 0xFF1C1220, RED = 0xFFD8242C, REDD = 0xFF7A1018, GOLDD = 0xFF94600E, GOLD = 0xFFFFD868, SUN = 0xFFFFFCE6, FELTD = 0xFF0C5636, FELT = 0xFF34A86C, WOODD = 0xFF4C2410, WOOD = 0xFFA8683A;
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
            for (int i = 0; i < many; i++) { float a, b; if (many % 2 == 1 && i == many - 1) a = b = 0; else { a = i % 2 == 0 ? -0.5f : 0.5f; b = i < 2 ? a : i < 4 ? -a : 0; if (many == 6 || many == 4 || many == 5) b = i < 2 ? -0.5f : i < 4 ? 0.5f : 0; } float e = many == 1 ? 0.30f : 0.165f, h = 1.014f;
                for (int k = 0; k < 4; k++) { float o = a + (k % 2 == 0 ? -e : e), q = b + (k < 2 ? -e : e); m.node(x + s * (nx * h + R[u] * o + R[v] * q), y + s * (ny * h + R[u + 1] * o + R[v + 1] * q), z + s * (nz * h + R[u + 2] * o + R[v + 2] * q), 0.4f, 0.4f, many == 1 && !red ? RED : pip); } m.net(MOON, false, 2); }
        }
    }
    /** A gaming chip, or a stack of {@code high} of them, that looks along n. */
    private static void chips(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float r, int high, int salt) {
        if (r < 0.02f) return; float h = 0.30f * r; int n = m.some(12, 6); boolean few = m.some(100, 0) < 45; if (few) { h *= high; high = 1; }
        for (int k = 0; k < high; k++) { int c = (k + salt) % 3 == 0 ? RED : (k + salt) % 3 == 1 ? 0xFF2A5AB8 : 0xFF1E8A54; m.ring(k * h, r, blend(c, 0xFF000000, 0.45f)); m.ring(k * h + 0.45f * h, r, c); m.ring(k * h + 0.5f * h, r, IVORY); m.ring(k * h + 0.95f * h, r, k == high - 1 ? SUN : IVORYD); if (k == high - 1) { m.ring(k * h + 0.95f * h, 0.70f * r, c); m.ring(k * h + 0.95f * h, 0.66f * r, IVORY); m.ring(k * h + 0.95f * h, 0.01f, IVORY); } m.turned(MOON, false, x, y, z, nx, ny, nz, n, 0, 0, 0.4f, 0.4f, 0, EVEN); }
    }

    /** Critical Roll: two dice tumble out of the hand; they spring off the target to both sides, grow, and clap together on it. */
    @Override public void cast(MagicMesh m, float t, float dur, float L, float p, int kind) {
        float arrive = 0.42f * dur, go = clamp(t / arrive), h = clamp((t - arrive) / (dur - arrive)), x = L * go * (0.6f + 0.4f * go);
        for (int k = -1; k <= 1; k += 2) {
            if (h <= 0) {
                float a = t * 0.55f + (k + 1) * PI / 2, y = 0.24f * p * cos(a), z = 0.30f * p * sin(a), s = 0.24f * p * smooth(go * 5); m.streak(SOFT, false, x, y, z, -Math.min(x, 2.6f * p), 0, 0, 0.20f * p, alpha(GOLD, 0), alpha(GOLD, 0.75f)); m.streak(SOFT, false, x, y, z, -Math.min(x, 1.8f * p), 0, 0, 0.07f * p, alpha(SUN, 0), alpha(SUN, 0.9f)); turn(0.4f, 0.3f * k, 1, -t * 0.9f + k); die(m, x, y, z, s, k > 0);
            } else {
                float out = ease(h / 0.22f), clap = clamp((h - 0.24f) / 0.10f), up = clamp((h - 0.36f) / 0.5f), gone = smooth((h - 0.70f) / 0.28f), s = p * mix(0.24f, 0.46f, out) * (1 - gone), z = k * p * (h < 0.24f ? mix(0.3f, 1.55f, out) : h < 0.36f ? mix(1.55f, 0.47f, clap * clap) : 0.47f + 0.75f * ease(up)), y = p * (0.35f * sin(PI * clamp(h / 0.3f)) + 1.5f * up - 2.1f * up * up); turn(1, 0.25f * k, 0.3f, (1 - out) * 6 * k + (h > 0.36f ? 5 * up * k : 0) + 0.25f * k); die(m, L, y, z, s, k > 0);
            }
        }
        if (h > 0.32f) { float g = (h - 0.32f) / 0.68f; m.light(L, 0, 0, 1.3f * p, GOLD, clamp(1 - g * 4)); ripple(m, L, 0, 0, 0, 0, 1, 1.9f * p, g * 1.7f, GOLD); sparks(m, L, 0, 0, 2.0f * p, g * 1.5f, 22, 3, SUN, GOLD);
            for (int i = 0, n = m.some(9, 4); i < n; i++) { float a = i * 2.4f, v = 0.7f + 0.6f * rnd(i, 3), y = p * (2.6f * v * g - 4.4f * g * g), q = p * (0.3f + 1.5f * v * g); chips(m, L + cos(a) * q, Math.max(-1.0f * p, y), sin(a) * q, sin(g * 9 + i), cos(g * 9 + i), 0.4f, 0.17f * p * (1 - smooth((g - 0.7f) / 0.3f)), 1, i); } }
    }

    /** Craps Table: green felt in a rim of wood with lines of gold; dice roll round on it, come to rest and roll again, between stacks of chips. */
    @Override public void zone(MagicMesh m, float t, float dur, float r) {
        float over = clamp((t - dur + 9) / 9), left = 1 - smooth(over), in = ease(t / 8) * left, s = 0.42f + 0.15f * r, top = 0.16f * s; if (in < 0.04f) return; int n = m.some(44, 16); float q = r * (0.35f + 0.65f * in), y = top * in;
        m.ring(y, 0.01f, FELT); m.ring(y, 0.55f * q, blend(FELTD, FELT, 0.75f)); m.ring(y, 0.93f * q, FELTD); m.turned(MOON, false, 0, 0, 0, 0, 1, 0, n, 0, 0, 0.4f, 0.4f, 0, EVEN);
        hoop(m, 0, 0.75f * y, 0, 0, 1, 0, 0.96f * q, 0.13f * s, 0.24f * s * in, 0, n, WOODD, WOOD, 1); hoop(m, 0, 1.0f * y + 0.14f * s * in, 0, 0, 1, 0, 0.96f * q, 0.05f * s, 0.13f * s * in, 0, n, GOLDD, GOLD, 1); hoop(m, 0, y, 0, 0, 1, 0, 0.56f * q, 0.030f * s, 0.030f * s, 0, n, GOLDD, SUN, 1);
        for (int i = 0; i < 8; i++) { float a = i * TAU / 8 + 0.2f, c = cos(a), d = sin(a); box(m, c * 0.735f * q, y + 0.01f * s, d * 0.735f * q, c * 0.165f * q, 0, d * 0.165f * q, 0, 0.022f * s, 0, -d * 0.028f * s, 0, c * 0.028f * s, GOLDD, SUN, 1); }
        for (int i = 0, k = m.some(8, 4); i < k; i++) { float a = i * TAU / k + 0.6f, g = ease((t - 4 - i) / 6) * left; chips(m, cos(a) * 0.86f * q, y, sin(a) * 0.86f * q, 0, 1, 0, 0.17f * s * g, 2 + (i * 5) % 4, i); }
        for (int i = 0, k = m.some(6, 3); i < k; i++) {
            float beat = t / 30 + i * 0.37f, ph = frac(beat), run = clamp(ph / 0.58f), step = (float) Math.floor(beat) + ease(run), a = i * TAU / k + step * 1.05f, w = q * (0.40f + 0.27f * (i % 2)), g = ease((t - 3 - i) / 6) * left, e = s * (0.21f + 0.03f * (i % 3)), hop = Math.abs(sin(run * PI * 3)) * (1 - run) * 1.5f * s, c = cos(a), d = sin(a), still = smooth((ph - 0.56f) / 0.08f) * (1 - smooth((ph - 0.86f) / 0.12f));
            turn(c, 0.25f * (1 - run), d, (1 - ease(run)) * 11); die(m, c * w, y + (0.99f + 0.35f * (1 - run)) * e * g + hop, d * w, e * g, i % 3 == 1); if (still > 0.05f) { m.halo(c * w, y + e, d * w, 0.4f * e, 2.4f * e, alpha(GOLD, 0.55f * still * g)); for (int j = 0; j < 3; j++) { float b = j * TAU / 3 + t * 0.1f; m.streak(SPARK, true, c * w + cos(b) * 1.5f * e, y + e * (1 + 2.0f * still), d * w + sin(b) * 1.5f * e, 0, e, 0, 0.25f * e, alpha(GOLD, 0.2f), alpha(SUN, 0.8f * still)); } }
        }
    }

    /** Double or Nothing: one great die spins up out of the ground, bursts into gold, and a whole handful of dice bounces away over the ground with the chips. */
    @Override public void burst(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), big = clamp(e / 0.24f), h = clamp((e - 0.22f) / 0.78f), foot = -0.95f * p;
        if (e < 0.26f) { turn(0.5f, 1, 0.3f, t * 0.9f); die(m, 0, foot + p * (0.4f + 0.75f * ease(big)), 0, 0.62f * p * ease(big * 1.4f) * (1 + 0.15f * smooth((e - 0.18f) / 0.06f)), false); m.halo(0, foot + 0.9f * p, 0, 0.5f * p, 1.5f * p * big, alpha(GOLD, 0.6f * big)); }
        if (h <= 0) return; m.light(0, 0, 0, 1.7f * p, GOLD, clamp(1 - h * 4)); ripple(m, 0, foot + 0.05f * p, 0, 0, 1, 0, 3.0f * p, h * 1.6f, GOLD); sparks(m, 0, 0, 0, 2.6f * p, h * 1.4f, 30, 5, SUN, GOLD); float gone = 1 - smooth((h - 0.78f) / 0.22f);
        for (int i = 0, n = m.some(11, 6); i < n; i++) { float a = i * TAU / n + 0.4f * rnd(i, 1), v = 0.65f + 0.5f * rnd(i, 2), run = clamp(h / (0.55f + 0.15f * v)), s = p * (0.20f + 0.09f * rnd(i, 3)) * gone * smooth(h * 9), q = p * (0.35f + 2.05f * v * ease(run)), c = cos(a), d = sin(a), hop = p * Math.abs(cos(run * PI * 2.5f)) * (1 - run) * (1 - run * 0.4f) * 1.35f; turn(d, 0.3f * (1 - run), -c, -(1 - ease(run)) * 13); die(m, c * q, foot + s * (1 + 0.35f * (1 - run)) + hop, d * q, s, i % 3 == 1); if (run < 0.7f) m.streak(SOFT, false, c * q, foot + s + hop, d * q, -c * p * (1 - run), -0.2f * p, -d * p * (1 - run), 0.13f * p, alpha(GOLD, 0), alpha(GOLD, 0.6f * (1 - run))); }
        for (int i = 0, n = m.some(14, 5); i < n; i++) { float a = i * 2.4f, v = 0.6f + 0.7f * rnd(i, 6), y = p * (0.3f + 3.2f * v * h - 5.4f * h * h), q = p * (0.3f + 1.7f * v * ease(h)); boolean down = y < foot + 0.06f * p; chips(m, cos(a) * q, Math.max(foot + 0.02f * p, y), sin(a) * q, down ? 0.05f : sin(h * 11 + i), down ? 1 : cos(h * 11 + i), down ? 0 : 0.4f, 0.16f * p * gone, 1, i); }
    }
}
