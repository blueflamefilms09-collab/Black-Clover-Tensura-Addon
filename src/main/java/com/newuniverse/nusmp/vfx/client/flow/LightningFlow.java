package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Lightning Magic after Luck: arcs that find a new way every two ticks, balls of thunder, strikes from above. A dark blue sleeve keeps them blue by day. */
final class LightningFlow implements FlowTrio {
    private static final int DEEP = 0xFF0E3CC8, BLUE = 0xFF46B4FF, CYAN = 0xFFA8F0FF, WHITE = 0xFFFFFFFF;

    private static void arc(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, int n, float wild, float half, int seed, float upTo, float on) { FlowSolids.arc(m, x0, y0, z0, x1, y1, z1, n, wild, half, seed, upTo, on, DEEP, BLUE, WHITE); }

    /** A ball of thunder: a white heart in a blue shell, arcs jumping over it. */
    private static void ball(MagicMesh m, float x, float y, float z, float r, float t, int seed, int arcs, float on) {
        if (r < 0.02f || on < 0.03f) return;
        m.halo(x, y, z, 0.2f, 2.6f * r, alpha(BLUE, 0.6f * on)); m.orb(SOFT, false, x, y, z, r, 0, alpha(DEEP, 0.8f * on), EVEN, 14); m.orb(FLAME, true, x, y, z, r * 1.02f, t * 0.1f, alpha(CYAN, on), RIM, 14); m.sprite(SOFT, true, x, y, z, r * 0.85f, 0, alpha(WHITE, on));
        int roll = (int) (t / 2);
        for (int i = 0; i < arcs; i++) { float a = rnd(i + roll * 7, seed) * TAU, b = a + 1.2f + rnd(i + roll * 5, seed + 1), u = rnd(i + roll * 3, seed + 2) * 2 - 1; arc(m, x + cos(a) * r, y + u * r, z + sin(a) * r, x + cos(b) * r * 1.5f, y + (u * 0.4f + 0.6f * (rnd(roll + i, 9) - 0.5f) * 2) * r * 1.4f, z + sin(b) * r * 1.5f, 5, 0.35f * r, 0.05f * r, seed + roll * 13 + i, 1, on); }
    }

    /** A bolt that leaps to the target, splits on its way, and bites into what it hits. */
    @Override public void cast(MagicMesh m, float t, float dur, float L, float p, int kind) {
        float arrive = Math.min(4, 0.3f * dur), go = clamp(t / arrive), h = t - arrive, left = 1 - smooth((t - 0.55f * dur) / (0.45f * dur)); int roll = (int) (t / 2), bends = Math.max(12, Math.min(34, Math.round(L * 2 / clamp(0.6f + 0.2f * p)))); if (left <= 0) return;
        float flick = h < 0 ? 1 : (roll % 3 == 2 ? 0.55f : 1) * left, wild = Math.min(0.45f * p, 0.06f * L + 0.10f);
        arc(m, 0, 0, 0, L, 0, 0, bends, wild, 0.052f * p, roll * 31 + 3, go, flick);
        for (int o = 0; o < 2; o++) arc(m, 0, 0, 0, L, 0, 0, bends * 4 / 5, wild * 1.6f, 0.022f * p, roll * 17 + 50 + o, go, 0.8f * flick);
        for (int b = 0, n = m.some(5, 2); b < n; b++) { float f = 0.12f + 0.8f * rnd(b + roll, 71); if (f > go) continue; float a = rnd(b + roll, 72) * TAU, q = p * (0.6f + 0.9f * rnd(b + roll, 73)); arc(m, L * f, 0, 0, Math.min(L * f + 0.9f * q, L * 1.02f), cos(a) * q, sin(a) * q, 8, 0.16f * q, 0.024f * p, roll * 11 + b, 1, 0.9f * flick); }
        ball(m, 0, 0, 0, 0.20f * p * clamp(1 - t / (0.5f * dur)), t, 3, 2, 1);
        if (h < 0) ball(m, L * go, 0, 0, 0.17f * p, t, 9, 2, 1);
        else {
            float e = clamp(h / (0.7f * dur)); m.light(L, 0, 0, 1.3f * p * (1 - e), BLUE, 1 - e);
            for (int i = 0, n = m.some(8, 4); i < n; i++) { float q = p * (0.55f + 0.5f * rnd(i + roll, 81)); arc(m, L, 0, 0, L + way(i, n, 0) * q * 0.7f, way(i, n, 1) * q, way(i, n, 2) * q, 5, 0.16f * q, 0.022f * p, roll * 7 + i, 1, (1 - e) * flick); }
            sparks(m, L, 0, 0, 1.2f * p, e, 16, 5, WHITE, BLUE); ripple(m, L, 0, 0, 1, 0, 0, 1.2f * p, clamp(e * 1.8f), BLUE);
        }
    }

    /** A field of thunder: balls hang along the rim and throw arcs to each other; every few ticks one comes down inside and runs out over the ground. */
    @Override public void zone(MagicMesh m, float t, float dur, float r) {
        float come = smooth(t / 7), left = 1 - smooth((t - dur + 8) / 8), on = come * left; if (on <= 0.03f) return;
        m.sign(SOFT, false, 0, 0.03f, 0, 0, 1, 0, r * 1.5f, 0, alpha(0xFF061030, 0.65f * on));
        int n = m.some(8, 5), roll = (int) (t / 2);
        for (int i = 0; i < n; i++) { float a = TAU * i / n + t * 0.02f, b = TAU * (i + 1) / n + t * 0.02f, y0 = 0.75f + 0.25f * sin(t * 0.13f + i * 2), y1 = 0.75f + 0.25f * sin(t * 0.13f + (i + 1) % n * 2); ball(m, cos(a) * r, y0, sin(a) * r, 0.17f + 0.02f * r, t, 20 + i, 1, on); if ((roll + i) % 4 != 0) arc(m, cos(a) * r, y0, sin(a) * r, cos(b) * r, y1, sin(b) * r, 9, 0.10f * r, 0.030f, roll * 19 + i, 1, on); if ((roll + i) % 3 == 0) arc(m, cos(a) * r, y0, sin(a) * r, cos(a + 0.2f) * r * 0.9f, 0.05f, sin(a + 0.2f) * r * 0.9f, 5, 0.14f, 0.022f, roll * 23 + i, 1, on); }
        for (int i = 0, k = m.some(6, 3); i < k; i++) { int s = roll / 2 * 13 + i; float a = rnd(s, 41) * TAU, q = r * 0.85f * rnd(s, 42), l = r * (0.35f + 0.35f * rnd(s, 43)), b = rnd(s, 44) * TAU, x = cos(a) * q + cos(b) * l, z = sin(a) * q + sin(b) * l, o = len(x, 0, z), in = o > r ? r / o : 1; arc(m, cos(a) * q, 0.07f, sin(a) * q, x * in, 0.07f, z * in, 9, 0.09f * r, 0.024f, s, 1, on * (roll % 2 == 0 ? 1 : 0.55f)); }   // they run over the ground
        for (int k = 0; k < 3; k++) {                                                      // three that take turns coming down
            float beat = 12, u = t - 4 - k * 4; if (u < 0) continue; int nr = (int) (u / beat); float w = u - nr * beat, a = rnd(nr * 3 + k, 31) * TAU, q = r * 0.78f * (float) Math.sqrt(rnd(nr * 3 + k, 32)), x = cos(a) * q, z = sin(a) * q, g = clamp(1.25f - w / 7) * left; if (g < 0.04f) continue;
            int s = nr * 5 + k * 3 + (int) (w / 2) * 41; arc(m, x + 1.2f * (rnd(nr, 33) - 0.5f), 8, z + 1.2f * (rnd(nr, 34) - 0.5f), x, 0.05f, z, 16, 0.55f, 0.075f, s, clamp(w / 1.2f), g);
            if (w > 1) { for (int i = 0; i < 5; i++) { float b = i * 1.26f + nr, l = 0.35f * r * (0.6f + 0.6f * rnd(i + nr, 35)); arc(m, x, 0.08f, z, x + cos(b) * l, 0.08f, z + sin(b) * l, 6, 0.14f * l, 0.026f, s + i, clamp((w - 1) / 2), g); } m.light(x, 0.3f, z, 1.1f * g, BLUE, g); sparks(m, x, 0.1f, z, 1.1f, clamp((w - 1) / 9), 10, nr, WHITE, BLUE); ripple(m, x, 0.07f, z, 0, 1, 0, 1.3f, clamp((w - 1) / 7), BLUE); }
        }
    }

    /** A ball of thunder that bursts: arcs in every direction, then the last ones crawl about where it was. */
    @Override public void burst(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), left = 1 - smooth((e - 0.35f) / 0.65f), go = clamp(e * 6); int roll = (int) (t / 2), n = m.some(13, 6);
        ball(m, 0, 0, 0, 0.62f * p * (e < 0.15f ? 0.5f + e * 3.3f : 1 - smooth((e - 0.15f) / 0.35f)), t, 40, 4, 1);
        for (int i = 0; i < n; i++) { if (e > 0.4f && (i + roll) % 3 != 0) continue; float q = p * (1.5f + 1.1f * rnd(i + roll, 51)) * (1 - 0.35f * e), dx = way(i, n, 0), dy = way(i, n, 1), dz = way(i, n, 2); arc(m, dx * 0.2f * p, dy * 0.2f * p, dz * 0.2f * p, dx * q, dy * q * 0.8f, dz * q, 9, 0.22f * p, 0.042f * p, roll * 29 + i, go, left); if (i % 2 == 0) arc(m, dx * q * 0.55f, dy * q * 0.44f, dz * q * 0.55f, dx * q * 0.8f + dz * 0.5f * p, dy * q * 0.7f + 0.3f * p, dz * q * 0.8f - dx * 0.5f * p, 5, 0.14f * p, 0.022f * p, roll * 3 + i, go, left); }
        ripple(m, 0, 0, 0, 0, 1, 0, 2.8f * p, clamp(e * 1.7f), BLUE); sparks(m, 0, 0, 0, 2.4f * p, e, 26, 7, WHITE, BLUE); m.light(0, 0, 0, 1.7f * p * (1 - e) * (1 - e), BLUE, 1 - e);
    }
}
