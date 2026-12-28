package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.ThunderAwakening.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * Shadow Prowl. {@link #vanish}: her shadow spreads, rises round her like black water and she sinks into it; two gold eyes blink once more and it closes. {@link #edge}: while she is unseen her own eyes look out of the dark.
 * {@link #strike}: with her first blow the foe's own shadow gets up behind it, a great cat, and strikes too. No lightning: the second rank. No allocation per frame, no Minecraft class.
 */
final class ShadowProwl {
    static final float GONE = 13, TICKS = 24, HIT = 18;
    /** Set before {@link #strike}: how tall the foe is (1 = a person), half its width, how large the great cat can be here and how far behind the foe it has room; {@code mine} = seen with the foe's own eyes. */
    static float foe = 1, wide = 0.3f, big = 1.15f, back = 1.265f;
    static boolean mine;
    static float size(float foe) { return 0.55f + 0.6f * foe; }
    private static final float[] V = new float[10], H = new float[24];
    private ShadowProwl() {}

    /** How deep she is in her shadow, 0..1 (1 = all of her). */
    static float sunk(float t) { return smooth((t - 5) / (GONE - 5)); }

    // ------------------------------------------------------------------ into the shadow
    /** Black water on the ground: a round pool whose edge laps, a thin violet light along it. */
    private static void pool(MagicMesh m, float x, float z, float r, float on, float t, int salt) {
        if (r < 0.03f || on <= 0) return;
        int n = m.some(44, 18);
        for (int pass = 0; pass < 3; pass++) {
            for (int side = 0; side < 2; side++) for (int i = 0; i <= n; i++) {
                float a = TAU * i / n, lap = 1 + 0.10f * sin(a * 3 + t * 0.35f + salt) + 0.07f * sin(a * 7 - t * 0.5f), k = r * lap * (pass == 0 ? side == 0 ? 0 : 0.86f : pass == 1 ? side == 0 ? 0.86f : 1.02f : side == 0 ? 0.92f : 1.10f);
                m.node(x + cos(a) * k, 0.02f + 0.004f * pass, z + sin(a) * k, 0.5f, 0.5f, pass == 0 ? alpha(NIGHT, 0.97f * on) : pass == 1 ? alpha(NIGHT, side == 0 ? 0.97f * on : 0) : alpha(VIOLET, side == 0 ? 0.7f * on : 0));
            }
            m.net(SOFT, pass == 2, n + 1);
        }
    }
    static void vanish(MagicMesh m, float t, boolean own) {
        if (t < 0 || t >= TICKS) return;
        float shut = smooth((t - 18) / 5), r = 1.25f * ease(t / 5) * (1 - shut);
        pool(m, 0, 0, r, 1, t, 0);
        veil(m, t, own);
        for (int i = 0; i < 3; i++) if (t > 6 + 3 * i) m.wave(0, 0.05f, 0, 0, 1, 0, 1.0f + 0.35f * i, clamp((t - 6 - 3 * i) / 7), alpha(VIOLET, 0.55f));
        float open = span(t, 11, 13, 17.5f, 19) * (1 - 0.95f * span(t, 14.4f, 15, 15.1f, 15.8f));
        if (!own && open > 0.02f) { m.facing(0, 0.2f, 0, V); eyes(m, V[0] * 0.35f, 0.17f, V[2] * 0.35f, 0.19f, 0.105f, open, 1); }
        for (int i = 0, n = m.some(16, 6); i < n; i++) {                                            // drops thrown up as she goes under
            float q = (t - 8 - 4 * rnd(i, 1)) / 7; if (q <= 0 || q >= 1) continue;
            float a = TAU * rnd(i, 2), d = 0.35f + (0.5f + 0.6f * rnd(i, 3)) * q, y = (2.2f + 2 * rnd(i, 4)) * q * (1 - q);
            m.streak(SOFT, false, cos(a) * d, y + 0.03f, sin(a) * d, 0.09f * cos(a), 0.20f * (1 - 2 * q), 0.09f * sin(a), 0.05f, alpha(NIGHT, 0.3f), alpha(NIGHT, 0.95f));
        }
    }
    /** The water that comes up round her: folds that turn, higher here and lower there, and fall in on her. */
    private static void veil(MagicMesh m, float t, boolean own) {
        float up = ease((t - 1) / 6.5f), down = smooth((t - 7.5f) / 6), h = up * (1 - down);
        if (h < 0.02f) return;
        int n = m.some(30, 14), rows = 6;
        for (int pass = 0; pass < 2; pass++) {
            for (int j = 0; j < rows; j++) for (int i = 0; i <= n; i++) {
                float f = j / (rows - 1f), a = TAU * i / n, turn = a + 0.12f * t + 0.9f * f * up, tall = (own ? 2.6f : 2.15f) * h * (0.80f + 0.20f * sin(a * 4 + t * 0.25f) + 0.10f * sin(a * 9 - t * 0.4f)), fold = 1 + (0.09f - 0.03f * f) * sin(a * 6 + f * 3 - t * 0.3f), r = (0.98f - 0.42f * f * f * up - 0.25f * down) * fold;
                m.node(cos(turn) * r, 0.02f + tall * f, sin(turn) * r, 0.5f, 0.5f, pass == 0 ? alpha(NIGHT, (own ? 0.985f : 0.93f) * (f > 0.99f ? 0 : f > 0.75f ? 0.75f : 1)) : alpha(VIOLET, 0.5f * (f > 0.99f ? 0 : f > 0.75f ? 0.9f : f > 0.55f ? 0.35f : 0.04f) * (0.6f + 0.4f * sin(a * 6 + f * 3 - t * 0.3f))));
            }
            m.net(SOFT, pass == 1, n + 1);
        }
    }
    /** Two cat eyes: gold, a slit in the middle, slanted. {@link #V} holds the way to the viewer. */
    private static void eyes(MagicMesh m, float x, float y, float z, float apart, float half, float open, float on) {
        for (int s = -1; s <= 1; s += 2) {
            float ex = x + V[3] * apart * s + V[0] * 0.03f, ey = y + V[1] * 0.03f, ez = z + V[5] * apart * s + V[2] * 0.03f;
            m.sprite(SOFT, true, ex, ey, ez, half * 2.3f, 0, alpha(GOLD, 0.55f * on * open));
            for (int pass = 0; pass < 2; pass++) {
                for (int i = 0; i <= 8; i++) { float f = i / 4f - 1, w = pass == 0 ? half * f : 0, u = pass == 0 ? half * 0.35f * f * s : half * 0.62f * open * f; m.point(ex + V[3] * w + V[6] * u + V[0] * 0.02f * pass, ey + V[4] * w + V[7] * u + V[1] * 0.02f * pass, ez + V[5] * w + V[8] * u + V[2] * 0.02f * pass, pass == 0 ? half * 0.62f * open * (1 - f * f) + 0.001f : half * 0.13f * (1 - f * f), alpha(pass == 0 ? blend(GOLD, HOT, 0.15f) : NIGHT, on)); }
                m.ribbon(SOFT, false, 1, 0);
            }
        }
    }

    // ------------------------------------------------------------------ unseen
    /** Your own eyes while nobody sees you: the dark stands round your view and its fingers move. Stage: the middle of the view at 0, one block ahead (x right, y up); {@code wide}, {@code high}: half the view there. */
    static void edge(MagicMesh m, float x, float y, float z, float wide, float high, float t, float on) {
        if (on <= 0) return;
        int n = 80;
        for (int j = 0; j < 4; j++) for (int i = 0; i <= n; i++) {
            float a = TAU * i / n, reach = 0.10f * sin(a * 5 + t * 0.06f) + 0.08f * sin(a * 11 - t * 0.09f) + 0.04f * sin(a * 16 + t * 0.13f), k = j == 0 ? 0.80f - reach : j == 1 ? 0.98f - reach * 0.7f : j == 2 ? 1.18f : 1.7f;
            m.node(x + cos(a) * wide * k, y + sin(a) * high * k, z, 0.5f, 0.5f, alpha(NIGHT, on * (j == 0 ? 0 : j == 1 ? 0.42f : j == 2 ? 0.86f : 0.95f)));
        }
        m.net(SOFT, false, n + 1);
    }

    // ------------------------------------------------------------------ the first blow
    /** Half the outline of the great cat from the ground up: how high, how wide. */
    private static final float[][] CAT = {{0, 0.80f}, {0.25f, 0.66f}, {0.70f, 0.56f}, {1.15f, 0.52f}, {1.50f, 0.44f}, {1.72f, 0.33f}, {1.84f, 0.42f}, {2.02f, 0.50f}, {2.22f, 0.47f}, {2.38f, 0.34f}, {2.46f, 0.16f}};
    /** Stage: the foe's feet at 0, she who struck stands at -z. */
    static void strike(MagicMesh m, float t) {
        if (t < 0 || t >= HIT) return;
        float up = ease(t / 2.6f), down = smooth((t - 9) / 6), h = up * (1 - down);
        pool(m, 0, 0.56f * back, 1.5f * big * ease(t / 2) * (1 - smooth((t - 12) / 5)), 1, t, 3);
        if (h > 0.02f) {
            float cz = back;
            m.facing(0, 1.6f * big, cz, V);
            float bow = 0.16f * smooth((t - 2) / 1.5f), on = 1;
            m.sprite(SOFT, true, -V[0] * 0.4f, 1.3f * big * h, cz - V[2] * 0.4f, 2.0f * big, 0, alpha(VIOLET, 0.20f * h));
            for (int i = 0; i < CAT.length; i++) for (int s = -1; s <= 1; s++) spot(m, i, s, 1, h, bow, big, cz, t, alpha(NIGHT, (i == 0 ? 0.98f : 0.95f) * on));
            m.net(SOFT, false, 3);
            for (int s = -1; s <= 1; s += 2) {
                for (int j = 0; j < 2; j++) for (int i = 0; i < CAT.length; i++) spot(m, i, s, j == 0 ? 0.98f : 1.12f, h, bow, big, cz, t, alpha(j == 0 ? LILAC : VIOLET, j == 0 ? 0.55f * on : 0));
                m.net(SOFT, true, CAT.length);
                for (int k = 0; k < 2; k++) for (int j = 0; j < 2; j++) ear(m, s, k == 0 ? j == 0 ? 0.10f : 0.46f : 0.41f, k == 0 ? j == 0 ? 2.40f : 2.16f : 2.86f, h, bow, big, cz, alpha(NIGHT, 0.95f * on));
                m.net(SOFT, false, 2);
                for (int k = 0; k < 3; k++) { place(s * (k == 0 ? 0.10f : k == 1 ? 0.41f : 0.46f), k == 0 ? 2.40f : k == 1 ? 2.86f : 2.16f, h, bow, big, cz); m.point(X[0], Y[0], Z[0], 0.03f * big, alpha(LILAC, 0.7f * on)); }
                m.ribbon(STREAK, true, 1, 0);
            }
            place(0, 2.06f, h, bow, big, cz);
            eyes(m, X[0] + V[0] * 0.05f, Y[0], Z[0] + V[2] * 0.05f, 0.21f * big, 0.115f * big, smooth((t - 0.8f) / 1.2f) * (1 - smooth((t - 10) / 2)), 1);
            paw(m, t, h, big, cz, on);
        }
        if (!mine) rake(m, t);
        for (int i = 0, n = m.some(14, 5); i < n; i++) {
            float q = (t - 2.8f - 1.5f * rnd(i, 11)) / 7; if (q <= 0 || q >= 1) continue;
            float d = (0.2f + 1.3f * q * rnd(i, 13)) * big, a = -0.4f - 2.4f * rnd(i, 12);
            m.streak(SOFT, false, cos(a) * d, (1.1f + 0.5f * rnd(i, 14)) * foe + 1.6f * q - 3.1f * q * q, sin(a) * d * 0.6f, 0.12f * cos(a), 0.16f - 0.5f * q, 0.08f * sin(a), 0.06f, alpha(NIGHT, 0.3f), alpha(NIGHT, 1 - q * q));
        }
    }
    private static void place(float w, float y, float h, float bow, float big, float cz) { X[0] = V[3] * w * big; Y[0] = y * h * big; Z[0] = cz + V[5] * w * big - bow * y * y * 0.3f; }
    private static void spot(MagicMesh m, int i, int s, float far, float h, float bow, float big, float cz, float t, int c) {
        float loose = (1 - h) * 0.25f + 0.02f, w = CAT[i][1] * s * far * (1 + 0.5f * (1 - h) * (1 - i / 10f)) + loose * sin(i * 1.7f + t * 1.1f) * (i < 5 ? 1 : 0.4f);
        place(w, CAT[i][0], h, bow, big, cz); m.node(X[0], Y[0], Z[0], 0.5f, 0.5f, c);
    }
    private static void ear(MagicMesh m, int s, float w, float y, float h, float bow, float big, float cz, int c) { place(w * s, y, h, bow, big, cz); m.node(X[0] + V[0] * 0.01f, Y[0], Z[0] + V[2] * 0.01f, 0.5f, 0.5f, c); }
    /** Its right paw comes from high up, over the foe and down across it. */
    private static void paw(MagicMesh m, float t, float h, float big, float cz, float on) {
        float lift = smooth(t / 2), hit = smooth((t - 2) / 1.6f), back = smooth((t - 6.5f) / 4), rx = V[3], rz = V[5];
        float px = mix(mix(0.62f, 1.05f, lift), -0.62f, hit) * (1 - 0.4f * back), py = mix(mix(0.6f, 2.55f, lift), 0.75f, hit) - 0.5f * back, near = mix(cz, -wide - 0.12f, smooth(lift * 0.4f + hit * 1.2f)) * (1 - back) + cz * back;
        float ax = 0.44f, ay = 1.42f, mx = (ax + px) / 2 + 0.28f, my = (ay + py) / 2 + 0.42f * (1 - 0.6f * hit);
        for (int i = 0; i < 9; i++) {
            float f = i / 8f, g = 1 - f, w = g * g * ax + 2 * g * f * mx + f * f * px, y = g * g * ay + 2 * g * f * my + f * f * py;
            w *= 0.35f + 0.65f * h; X[i] = rx * w * big; Y[i] = y * h * big; Z[i] = mix(cz, near, f * f) + rz * w * big; H[i] = (0.20f - 0.07f * sin(PI * f) + 0.05f * f * f) * big;
        }
        limb(m, 9, on);
        float pr = 0.27f * big;                                                                     // a round paw with four toes
        for (int ring = 1; ring >= 0; ring--) for (int k = -1; k < 4; k++) {
            float tx = X[8] - X[7], ty = Y[8] - Y[7], tz = Z[8] - Z[7], l = 1 / Math.max(1e-4f, (float) Math.sqrt(tx * tx + ty * ty + tz * tz)), wx = ty * V[2] - tz * V[1], wy = tz * V[0] - tx * V[2], wz = tx * V[1] - ty * V[0], wl = 1 / Math.max(1e-4f, (float) Math.sqrt(wx * wx + wy * wy + wz * wz));
            float side = k < 0 ? 0 : (k - 1.5f) * 0.52f * pr, fore = k < 0 ? 0 : pr * (k == 0 || k == 3 ? 0.62f : 0.86f), r = k < 0 ? pr : 0.40f * pr, lift2 = 0.04f;
            float ox = X[8] + wx * wl * side + tx * l * fore, oy = Y[8] + wy * wl * side + ty * l * fore, oz = Z[8] + wz * wl * side + tz * l * fore;
                for (int j = 0; j < 2; j++) for (int i = 0; i <= 12; i++) { float a = TAU * i / 12, d = r * (ring == 0 ? j == 0 ? 0 : 1 : j == 0 ? 0.96f : 1.22f); m.node(ox + (V[3] * cos(a) + V[6] * sin(a)) * d + V[0] * lift2, oy + (V[4] * cos(a) + V[7] * sin(a)) * d + V[1] * lift2, oz + (V[5] * cos(a) + V[8] * sin(a)) * d + V[2] * lift2, 0.5f, 0.5f, ring == 0 ? alpha(NIGHT, on) : alpha(j == 0 ? LILAC : VIOLET, j == 0 ? 0.9f * on : 0)); }
                m.net(SOFT, false, 13);
        }
        float out = smooth((t - 1) / 1.2f) * (1 - smooth((t - 8) / 2));
        for (int k = -1; k <= 1 && out > 0; k++) {                                                  // three claws, curved
            float dx = X[8] - X[7], dy = Y[8] - Y[7], dz = Z[8] - Z[7], l = 1 / Math.max(1e-4f, (float) Math.sqrt(dx * dx + dy * dy + dz * dz)); dx *= l; dy *= l; dz *= l;
            float ox = X[8] + rx * dy * 0.13f * k * big, oy = Y[8] - dx * rx * 0.13f * k * big, oz = Z[8];
            for (int i = 0; i < 5; i++) { float f = i / 4f, s = 0.34f * f * out * big; m.point(ox + dx * s + V[0] * 0.05f, oy + dy * s - 0.10f * f * f * big, oz + dz * s + V[2] * 0.05f, 0.045f * (1 - f) * big + 0.003f, alpha(HOT, on)); }
            m.ribbon(SOFT, false, 1, 0);
        }
    }
    private static void limb(MagicMesh m, int n, float on) {
        for (int pass = 0; pass < 3; pass++) {
            for (int i = 0; i < n; i++) {
                int a = Math.max(0, i - 1), b = Math.min(n - 1, i + 1); float tx = X[b] - X[a], ty = Y[b] - Y[a], tz = Z[b] - Z[a], wx = ty * V[2] - tz * V[1], wy = tz * V[0] - tx * V[2], wz = tx * V[1] - ty * V[0], l = H[i] / Math.max(1e-4f, (float) Math.sqrt(wx * wx + wy * wy + wz * wz));
                float from = pass == 0 ? -1 : pass == 1 ? 0.95f : -0.95f, to = pass == 0 ? 1 : pass == 1 ? 1.35f : -1.35f, lit = 0.6f * on * clamp((i - 1) / 2f) * clamp(n - 1.6f - i), f = 0.03f;
                m.node(X[i] + wx * l * from + V[0] * f, Y[i] + wy * l * from + V[1] * f, Z[i] + wz * l * from + V[2] * f, 0.5f, 0.5f, pass == 0 ? alpha(NIGHT, on) : alpha(LILAC, lit)); m.node(X[i] + wx * l * to + V[0] * f, Y[i] + wy * l * to + V[1] * f, Z[i] + wz * l * to + V[2] * f, 0.5f, 0.5f, pass == 0 ? alpha(NIGHT, on) : alpha(VIOLET, 0));
            }
            m.net(SOFT, pass > 0, 2);
        }
    }
    /** What the paw leaves on the foe: three long cuts, white at first, then violet. */
    private static void rake(MagicMesh m, float t) {
        float to = ease((t - 2.4f) / 1.6f), on = 1 - smooth((t - 6) / 7);
        if (to <= 0 || on <= 0) return;
        m.facing(0, foe, -wide, V);
        float across = 0.95f * Math.max(foe, 1.6f * wide), deep = wide + 0.12f;
        for (int k = -1; k <= 1; k++) for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i <= 10; i++) {
                float f = to * i / 10, w = (0.62f - 1.24f * f) * across, y = (1.62f - 1.05f * f + 0.22f * k + 0.10f * sin(PI * f)) * foe;
                m.point(V[3] * w + V[0] * (deep + 0.02f * pass), y, V[5] * w + V[2] * (deep + 0.02f * pass), (pass == 0 ? 0.10f : 0.035f) * foe * sin(PI * clamp(0.04f + 0.93f * f / to)), pass == 0 ? alpha(VIOLET, 0.8f * on) : alpha(blend(HOT, LILAC, smooth((t - 5) / 6)), on));
            }
            m.ribbon(SOFT, true, 1, 0);
        }
    }
}
