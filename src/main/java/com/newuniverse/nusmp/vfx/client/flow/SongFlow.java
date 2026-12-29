package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Song Magic: brass and rose light. Five staff lines that flow through the air like a scarf, with solid notes that ride on them. */
final class SongFlow implements FlowTrio {
    private static final int BRASS = 0xFF8A5A1E, GOLD = 0xFFFFDF8E, WINE = 0xFF9A2F6C, ROSE = 0xFFFFB4E8, PALE = 0xFFFFF0FA, WHITE = 0xFFFFFFFF;
    private static final float[] KX = {0.02f, -0.26f, -0.27f, 0.02f, 0.38f, 0.46f, 0.18f, -0.28f, -0.60f, -0.58f, -0.28f, 0.10f, 0.32f, 0.26f, 0.06f, -0.12f, -0.12f, 0.00f, 0.13f, 0.22f, 0.12f, -0.14f, -0.30f, -0.16f}, KY = {-0.40f, -0.28f, 0.04f, 0.27f, 0.12f, -0.28f, -0.60f, -0.62f, -0.26f, 0.20f, 0.64f, 1.02f, 1.46f, 1.86f, 2.00f, 1.70f, 1.20f, 0.40f, -0.48f, -1.08f, -1.42f, -1.48f, -1.28f, -1.16f};

    /** A treble clef bent from one bar of brass, {@code half} its half height; {@code drawn} 0..1 writes it. About 150 faces. */
    private static void clef(MagicMesh m, float x, float y, float z, float half, float turn, float drawn, int dark, int light) {
        int n = Math.round(39 * clamp(drawn)); if (n < 2 || half < 0.03f) return;
        float c = cos(turn), d = sin(turn), k = half / 1.75f;
        for (int i = 0; i <= n; i++) {
            float q = i / 39f * (KX.length - 1), f; int a = Math.min(KX.length - 2, (int) q); f = q - a; int o = Math.max(0, a - 1), b = a + 1, e = Math.min(KX.length - 1, a + 2);
            float u = curve(KX[o], KX[a], KX[b], KX[e], f), v = curve(KY[o], KY[a], KY[b], KY[e], f), w = 0.10f * sin(q * 0.8f);
            X[i] = x + (u * c - w * d) * k; Z[i] = z + (u * d + w * c) * k; Y[i] = y + (v - 0.26f) * k; W[i] = k * (i == 0 || i == 39 ? 0.13f : 0.055f + 0.055f * Math.abs(sin(q * 0.55f + 0.4f)));
        }
        stem(m, n + 1, 5, dark, light, 0, 0, 0);
    }
    private static float curve(float a, float b, float c, float d, float f) { return b + 0.5f * f * (c - a + f * (2 * a - 5 * b + 4 * c - d + f * (3 * (b - c) + d - a))); }

    /** A solid note of the height {@code 2.6 s}: a slanted round head, a stem, and a flag, or a beam to a second one ({@code kind} 0 a quarter, 1 an eighth, 2 a pair). 35 to 70 faces. */
    private static void note(MagicMesh m, float x, float y, float z, float s, float turn, int kind, int dark, int light, float left) {
        if (s < 0.03f || left < 0.3f) return;
        float c = cos(turn), d = sin(turn);
        for (int k = 0; k < (kind == 2 ? 2 : 1); k++) {
            float o = kind == 2 ? (k - 0.5f) * 1.7f * s : 0, hx = x + o * c, hz = z + o * d, hy = y - s + (kind == 2 ? 0.22f * s * k : 0);
            for (int i = 0; i < 6; i++) { float g = PI * i / 5, a = -cos(g) * 0.56f * s; X[i] = hx + a * 0.92f * c; Y[i] = hy + a * 0.38f; Z[i] = hz + a * 0.92f * d; W[i] = Math.max(0.004f, 0.40f * s * sin(g)); }
            stem(m, 6, 8, dark, light, 0, 0, 0);
            float sx = hx + 0.46f * s * c, sz = hz + 0.46f * s * d, top = hy + 2.35f * s; X[0] = X[1] = sx; Z[0] = Z[1] = sz; Y[0] = hy; Y[1] = top; W[0] = W[1] = 0.075f * s; stem(m, 2, 4, dark, light, 0, 0, 0);
            if (kind == 1) { for (int i = 0; i <= 5; i++) { float f = i / 5f, u = 0.85f * s * sin(f * 2.2f), w = 0.24f * s * (1 - 0.85f * f); for (int e = 0; e < 2; e++) m.node(sx + u * c, top - 1.35f * s * f + (e == 0 ? w : -w), sz + u * d, 0.4f, 0.4f, blend(light, dark, 0.8f * f)); } m.net(MOON, false, 2); }
            if (kind == 2 && k == 0) { for (int i = 0; i < 2; i++) for (int e = 0; e < 5; e++) { float w = 0.09f * s * (e == 1 || e == 2 ? 1 : -1), v = 0.17f * s * (e == 0 || e == 1 || e == 4 ? 1 : -1), u = i * 1.7f * s; m.node(sx + u * c - w * d, top + 0.22f * s * i + v, sz + u * d + w * c, 0.4f, 0.4f, e == 0 || e == 1 || e == 4 ? light : dark); } m.net(MOON, false, 5); }
        }
    }

    /** One line of a staff through the points X, Y, Z: rose light round thin brass. */
    private static void line(MagicMesh m, int n, float half, float left) { for (int o = 0; o < 2; o++) { for (int i = 0; i < n; i++) m.point(LX[i], LY[i], LZ[i], half * (o == 0 ? 3.4f : 1), alpha(o == 0 ? WINE : GOLD, left * LW[i] * (o == 0 ? 0.42f : 1))); m.ribbon(o == 0 ? SOFT : RIBBON, false, 0, 0.5f); } }
    private static final int FINE = 56;
    private static final float[] LX = new float[FINE + 1], LY = new float[FINE + 1], LZ = new float[FINE + 1], LW = new float[FINE + 1], SEEN = new float[10];
    /** The turn at which a flat thing at a place shows you its broad side. */
    private static float towards(MagicMesh m, float x, float y, float z) { m.facing(x, y, z, SEEN); return (float) Math.atan2(SEEN[5], SEEN[3]); }

    /** The staff unrolls from the hand to the target in a slow wave; notes run along it and burst at its end. */
    @Override public void cast(MagicMesh m, float t, float dur, float L, float p, int kind) {
        float arrive = 0.6f * dur, go = clamp(t / arrive), h = t - arrive, head = L * go * (1.3f - 0.3f * go), left = 1 - smooth((t - 0.74f * dur) / (0.26f * dur)); if (left <= 0) return;
        int n = Math.min(FINE, m.some(30, 12));
        for (int k = 0; k < 5; k++) {
            for (int i = 0; i <= n; i++) { float f = i / (float) n, x = head * f, a = x * 0.95f - t * 0.33f, w = 0.35f * sin(a * 0.7f), v = (k - 2) * 0.15f * p * (0.25f + 0.75f * smooth(f * 5)); LX[i] = x; LY[i] = 0.22f * p * sin(a) * smooth(f * 4) + v * cos(w); LZ[i] = 0.16f * p * cos(a * 0.8f) * smooth(f * 4) + v * sin(w); LW[i] = clamp(f * 8); }
            line(m, n + 1, 0.022f * p, left);
        }
        for (int i = 0, c = m.some(6, 3); i < c; i++) {
            float x = head - (0.05f + i * 0.95f) * p, a = x * 0.95f - t * 0.33f; if (x < 0.2f || h > 0 && i == 0) continue;
            note(m, x, 0.22f * p * sin(a) + 0.10f * p * (i % 3 - 1), 0.16f * p * cos(a * 0.8f), p * (i == 0 ? 0.25f : 0.17f), 0.25f * sin(t * 0.3f + i), i == 0 ? 2 : i % 3, i % 2 == 0 ? WINE : BRASS, i % 2 == 0 ? ROSE : GOLD, left);
        }
        if (h < 0) m.halo(head, 0, 0, 0.5f, 1.0f * p, alpha(ROSE, 0.7f));
        else { float e = clamp(h / (dur - arrive)); m.light(L, 0, 0, 1.2f * p * (1 - e), ROSE, 1 - e); for (int o = 0; o < 3; o++) ripple(m, L, 0, 0, 1, 0, 0, (1.0f + 0.4f * o) * p, e * 1.5f - 0.16f * o, o == 1 ? GOLD : ROSE); for (int i = 0; i < 7; i++) { float a = i * TAU / 7, d = 1.25f * p * ease(e); note(m, L - 0.4f * d, cos(a) * d + 0.3f * p * e, sin(a) * d, 0.17f * p * (1 - 0.6f * e * e), a, i % 3, i % 2 == 0 ? WINE : BRASS, i % 2 == 0 ? ROSE : GOLD, 1 - e * e); } sparks(m, L, 0, 0, 1.4f * p, e, 14, 4, WHITE, ROSE); }
    }

    /** Choir Field: the staff circles the place like a low, singing wall, notes hop along it, a clef of brass stands over the middle and every beat rolls out as a ring. */
    @Override public void zone(MagicMesh m, float t, float dur, float r) {
        float in = smooth(t / 9), left = 1 - smooth((t - dur + 11) / 10), s = 0.55f + 0.13f * r; if (left <= 0) return;
        m.sign(SOFT, false, 0, 0.03f, 0, 0, 1, 0, r * 1.3f, 0, alpha(0xFF4A1436, 0.45f * in * left));
        int c = m.some(FINE, 24);
        for (int k = 0; k < 5; k++) {
            for (int i = 0; i <= c; i++) { float f = i / (float) c, a = TAU * f, w = r * (1 + 0.035f * sin(a * 5 + t * 0.10f + k * 0.35f)); LX[i] = cos(a) * w; LZ[i] = sin(a) * w; LY[i] = s * (0.45f + 0.22f * k + 0.16f * sin(a * 3 - t * 0.09f)); LW[i] = clamp((in * 1.15f - f) * 8); }
            line(m, c + 1, 0.024f * s, left);
        }
        for (int i = 0, n = m.some(14, 7); i < n; i++) { float a = i * TAU / n + t * 0.02f, hop = Math.abs(sin(t * 0.16f + i * 1.3f)), w = r * 1.0f; note(m, cos(a) * w, s * (0.95f + 0.22f * (i % 3 - 1) + 0.16f * sin(a * 3 - t * 0.09f) + 0.16f * hop), sin(a) * w, 0.24f * s * smooth((t - 0.6f * i) / 6), a + PI / 2, i % 3, i % 2 == 0 ? WINE : BRASS, i % 2 == 0 ? ROSE : GOLD, left); }
        m.halo(0, 3.2f * s, 0, 0.6f, 1.6f * s, alpha(ROSE, 0.55f * in * left)); clef(m, 0, 3.2f * s + 0.08f * s * sin(t * 0.1f), 0, 0.95f * s * left, towards(m, 0, 3.2f * s, 0) + 0.45f * sin(t * 0.07f), t / 14, BRASS, GOLD);
        for (int o = 0; o < 3; o++) { float f = frac(t / 26 + o / 3f), q = r * f; m.ring(0, Math.max(0.01f, q - 0.35f * s), alpha(ROSE, 0)); m.ring(0.13f * s, q, alpha(PALE, 0.85f * in * left * (1 - f) * smooth(f * 6))); m.ring(0, q + 0.10f * s, alpha(ROSE, 0)); m.turned(SOFT, false, 0, 0.05f, 0, 0, 1, 0, 32, 0, 0, 0.5f, 0.5f, 0, EVEN); }
        for (int i = 0, n = m.some(6, 3); i < n; i++) { float f = frac(t * 0.012f + i / (float) n), a = i * 2.4f + f * 3.5f, q = r * (0.62f - 0.3f * f); note(m, cos(a) * q, s * (0.4f + 2.7f * f), sin(a) * q, 0.19f * s * sin(PI * f), a, (i + 1) % 3, WINE, ROSE, left); }
        for (int i = 0, n = m.some(14, 6); i < n; i++) { float f = frac(t * 0.016f + rnd(i, 4)), a = i * 2.4f, q = r * rnd(i, 5); m.sprite(SPARK, true, cos(a) * q, 0.2f + 2.4f * s * f, sin(a) * q, 0.12f * s * sin(PI * f), a, alpha(i % 2 == 0 ? GOLD : ROSE, left)); }
    }

    /** Grand Finale: the staff whirls open, the notes fly out of it in arcs and the clef rises shining out of the middle. */
    @Override public void burst(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), k = ease(e * 1.6f), left = 1 - smooth((e - 0.62f) / 0.38f); int n = m.some(16, 8);
        m.light(0, 0, 0, 1.9f * p, ROSE, 1 - clamp(e * 3));
        int c = m.some(FINE, 24);
        for (int l = 0; l < 5; l++) { for (int i = 0; i <= c; i++) { float f = i / (float) c, a = TAU * 1.5f * f + e * 5, q = p * (0.35f + 1.75f * k * (0.45f + 0.55f * f)); LX[i] = cos(a) * q; LZ[i] = sin(a) * q; LY[i] = p * ((l - 2) * 0.14f + (0.5f - f) * 1.3f * k + 0.12f * sin(a * 3 + t * 0.2f)); LW[i] = clamp(f * 6) * clamp((1 - f) * 6); } line(m, c + 1, 0.020f * p, left * clamp(e * 8)); }
        for (int i = 0; i < n; i++) { float a = i * 2.39996f + 1.4f * k, q = p * (0.5f + 1.9f * k * (0.6f + 0.5f * rnd(i, 1))), y = p * (way(i, n, 1) * 0.9f * k + 2.4f * e * (0.9f - e) * (0.4f + rnd(i, 2))); note(m, cos(a) * q, y, sin(a) * q, p * (0.18f + 0.06f * rnd(i, 3)) * smooth(e * 9) * (1 - 0.7f * smooth((e - 0.6f) / 0.4f)), a + PI / 2 + e * 3, i % 3, i % 2 == 0 ? WINE : BRASS, i % 2 == 0 ? ROSE : GOLD, left); }
        clef(m, 0, p * (0.2f + 1.5f * ease(e * 1.8f)), 0, 0.85f * p * smooth(e * 6) * (1 - smooth((e - 0.75f) / 0.25f)), towards(m, 0, p, 0) - 0.5f + 0.8f * e, 1, BRASS, GOLD);
        for (int o = 0; o < 3; o++) ripple(m, 0, 0, 0, o == 1 ? 0.5f : 0, 1, o == 2 ? 0.5f : 0, (2.2f + 0.3f * o) * p, e * 1.7f - 0.12f * o, o == 1 ? GOLD : ROSE);
        sparks(m, 0, 0, 0, 2.4f * p, e * 1.4f, 26, 8, WHITE, GOLD);
    }
}
