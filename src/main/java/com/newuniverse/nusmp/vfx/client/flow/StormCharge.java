package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.ThunderAwakening.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * Storm Charge: every charge is one more tail, of black lightning. The spark runs up from her feet into the root and the tail shoots out; they fan out behind her, stream back while she runs, and can be counted. Her next hit
 * lets them go: one after the other they lash over her shoulders into the foe. Stage: her feet at 0, she looks at +z; what stands in her own view is measured from her eye at 0. No allocation per frame, no Minecraft class.
 */
final class StormCharge {
    static final float GROW = 9, FADE = 10, LASH = 16;
    /** Set before {@link #draw}: 1 = her body lies flat (swimming, crawling, gliding); half of what you see one block ahead, sideways and up. */
    static float lie, viewX = 1.245f, viewY = 0.7f;
    /** Set before {@link #lash}: where the middle of the foe is, how far its skin is in front of that, how large it is (1 = a person). */
    static float foeY = 1.1f, foeZ = 2.1f, front = 0.3f, foe = 1;
    private static final int N = 18;
    private static final float NEAR = 0.7f;
    private static final float[] PX = new float[N], PY = new float[N], PZ = new float[N];
    private StormCharge() {}

    /** {@code n} tails, the last one won {@code t} ticks ago; {@code run} 0 = she stands, 1 = she sprints; {@code lost} >= 0: that many ticks since they fade. */
    static void draw(MagicMesh m, int n, float t, float run, float lost, float clock, boolean own) {
        if (n < 1 || lost >= FADE) return;
        float on = lost < 0 ? 1 : 1 - smooth(lost / FADE);
        for (int i = 0; i < n; i++) {
            float out = i == n - 1 ? ease((t - 3) / (GROW - 3)) : 1, crack = i == n - 1 ? 1 - smooth((t - 5) / 9) : 0;
            if (out <= 0.01f) continue;
            if (own) peek(i, n, clock); else rest(i, n, run, clock);
            tail(m, i, own ? 0.0215f : 0.072f, out * (0.35f + 0.65f * on), on, crack, clock, false);
        }
        if (t < 8) spark(m, t, own);
        if (!own) m.sprite(SOFT, true, 0, 0.85f, -0.35f, 0.45f + 0.06f * n, 0, alpha(VIOLET, 0.12f * on));
    }
    /** Behind her, a fan: back, then up, the tip curls over. */
    private static void rest(int i, int n, float run, float clock) {
        float fan = (i - (n - 1) / 2f) * Math.min(0.85f, 2.6f / n) * (1 - 0.6f * lie), back = 0.13f, up = 0, ds = 1.75f / (N - 1), sway = 0.16f + 0.05f * run;
        for (int k = 0; k < N; k++) {
            float f = k / (N - 1f), wag = sin(clock * sway - f * 3.2f + i * 2.1f) * f, th = (-0.25f + 3.3f * smooth(f * 1.25f) - 3.0f * f * f * f) * (1 - 0.60f * run) + 0.22f * wag * (1 + run); th = mix(th, -1.42f + 0.30f * f + 0.14f * wag, lie);
            PX[k] = sin(fan) * (0.95f * up + 0.42f * back) + 0.17f * wag * cos(clock * 0.09f + i); PY[k] = 0.74f + up * cos(fan * 0.7f) - 0.10f * run * f; PZ[k] = -back;
            back += cos(th) * ds; up += sin(th) * ds;
        }
    }
    /** Through her own eyes: the tips stand at the lower left edge, side by side. */
    private static void peek(int i, int n, float clock) {
        for (int k = 0; k < N; k++) {
            float f = k / (N - 1f), wag = sin(clock * 0.16f - f * 2.6f + i * 2.1f) * f;
            PX[k] = NEAR * viewX * (0.80f - i * Math.min(0.155f, 0.5f / n) + 0.057f * wag - 0.107f * f * f * f); PY[k] = NEAR * viewY * (0.42f * f - 1.08f); PZ[k] = NEAR;
        }
    }
    /** One tail along the points: glow, bright rough rim, black body, and the current that runs through it to the tip. */
    private static void tail(MagicMesh m, int i, float half, float out, float on, float crack, float clock, boolean slim) {
        int beat = (int) (clock / 2), n = m.some(N, 9);
        for (int pass = 0; pass < 3; pass++) {                                                     // the rim first, the black on top of it, then a thin glow
            for (int k = 0; k < n; k++) {
                float f = k / (n - 1f), g = f * out * (N - 1), tip = (float) Math.sqrt(Math.max(0, 1 - Math.pow(f, 7))), w = half * (0.62f + 0.38f * smooth(f * 2.2f)) * (slim ? 0.35f + 0.65f * f : 1) * tip, spike = 0.75f * rnd(k * 3 + i * 17, 41) + 0.75f * rnd(k * 3 + i * 17 + beat * 5, 42) - 0.45f;
                w = pass == 0 ? w * 1.22f + half * (0.22f + 0.42f * Math.max(0, spike) * tip) : pass == 1 ? w * (1 + 0.16f * spike) : w * 2.6f;
                m.point(at(PX, g), at(PY, g), at(PZ, g), w + 0.001f, pass == 0 ? alpha(blend(blend(VIOLET, LILAC, 0.75f * f), HOT, crack), on) : pass == 1 ? alpha(blend(NIGHT, 0xFF2A0F55, 0.55f * crack), on) : alpha(VIOLET, 0.20f * on));
            }
            m.ribbon(pass == 2 ? SOFT : RIBBON, pass == 2, 1, 0);
        }
        float p = frac(clock / 13 + i * 0.37f) * 1.5f;                                             // the current
        int c = 12;
        for (int k = 0; k < c; k++) { float g = k / (c - 1f) * out * (N - 1); X[k] = at(PX, g); Y[k] = at(PY, g); Z[k] = at(PZ, g); }
        crook(c, half * 0.9f, 500 + i * 7, clock, false);
        bolt(m, c, half * 0.42f, crack > 0.02f ? 0 : clamp(p - 0.45f), crack > 0.02f ? 1.1f : clamp(p), on, clock, i % 2 == 0 ? HOT : LILAC);
        float e = out * (N - 1), glow = 0.75f + 0.25f * sin(clock * 0.5f + i * 2);
        m.sprite(SOFT, true, at(PX, e), at(PY, e), at(PZ, e), half * (1.9f + 2.2f * crack) * glow, 0, alpha(blend(VIOLET, HOT, crack), 0.8f * on));
        m.sprite(SOFT, true, at(PX, e), at(PY, e), at(PZ, e), half * (0.55f + crack), 0, alpha(HOT, on));
    }
    private static float at(float[] a, float g) { int k = Math.min(N - 2, Math.max(0, (int) g)); return mix(a[k], a[k + 1], Math.min(1, g - k)); }
    /** What the run has rubbed out of the ground: two bolts climb from her feet round her legs into the root of the tail. */
    private static void spark(MagicMesh m, float t, boolean own) {
        for (int s = -1; s <= 1; s += 2) {
            for (int k = 0; k < 12; k++) { float f = k / 11f, a = (s > 0 ? 0 : PI) + s * 2.6f * f; X[k] = own ? NEAR * viewX * (0.82f - 0.16f * s * (1 - f)) : cos(a) * mix(0.55f, 0.16f, f); Y[k] = own ? NEAR * viewY * (0.55f * f - 1.5f) : mix(0.05f, 0.76f, f); Z[k] = own ? NEAR : sin(a) * mix(0.55f, 0.16f, f) - 0.10f * f; }
            crook(12, own ? 0.035f : 0.10f, 540 + s, t, true);
            bolt(m, 12, own ? 0.018f : 0.055f, clamp((t - 2.5f) / 3), clamp(t / 3), 1 - smooth((t - 4) / 3), t, s > 0 ? HOT : LILAC);
        }
        if (!own && t < 7) m.sign(SOFT, true, 0, 0.04f, 0, 0, 1, 0, 0.9f, 0, alpha(LILAC, 0.6f * (1 - t / 7)));
    }

    /** The hit: each tail rears up and lashes over a shoulder into the foe, a tick and a half after the one before. */
    static void lash(MagicMesh m, int n, float t, float clock, boolean own) {
        if (t < 0 || t >= LASH) return;
        lie = 0;
        for (int i = 0; i < n; i++) {
            float s = t - 1.6f * Math.min(i, 5), hit = clamp(s / 1.8f), gone = smooth((s - 3.2f) / 3.5f); if (gone >= 1) continue;
            float side = i % 3 == 0 ? -1 : i % 3 == 1 ? 1 : 0.12f, ty = foeY + foe * (i % 3 == 2 ? 0.38f : -0.10f - 0.12f * i), tx = side * 0.16f * foe;
            if (own) for (int k = 0; k < N; k++) PX[k] = PY[k] = PZ[k] = 0; else rest(i, n, 0, clock);
            for (int k = 0; k < N; k++) {
                float f = k / (N - 1f), g = 1 - f, x0 = own ? side * 0.95f : 0, y0 = own ? (i % 3 == 2 ? 2.35f : 1.05f) : 0.74f, z0 = own ? 0.55f : -0.13f, x1 = side * 1.0f, y1 = own ? y0 + 0.25f : 2.75f - 0.3f * Math.abs(side), z1 = own ? 1.1f : 0.15f;
                float bx = g * g * x0 + 2 * f * g * x1 + f * f * tx, by = g * g * y0 + 2 * f * g * y1 + f * f * ty, bz = g * g * z0 + 2 * f * g * z1 + f * f * foeZ, k2 = own ? 1 : smooth(hit * 1.6f);
                PX[k] = mix(PX[k], bx, k2); PY[k] = mix(PY[k], by, k2); PZ[k] = mix(PZ[k], bz, k2);
            }
            if (s < 0 && own) continue;
            tail(m, i, 0.080f, own ? clamp(0.2f + 0.8f * hit) : 1, 1 - gone, s < 0 ? 0 : 1 - 0.6f * smooth((s - 2) / 3), clock, own);
            if (s > 1.8f) burst(m, i, s - 1.8f, tx, ty);
        }
    }
    /** Where a tail goes in. */
    private static void burst(MagicMesh m, int i, float t, float x, float y) {
        if (t >= 7) return;
        float z = foeZ - front;
        m.light(x, y, z, 0.55f * foe, HOT, 1 - smooth(t / 3));
        m.wave(x, y, z, 0, 0, -1, 0.85f * foe, clamp(t / 6), alpha(i % 3 == 2 ? GOLD : LILAC, 0.8f));
        for (int j = 0, k = m.some(4, 2); j < k; j++) {
            float a = TAU * (j + 0.7f * rnd(j + i * 9, 61)) / k, far = (0.65f + 0.35f * rnd(j + i * 9, 62)) * foe;
            for (int q = 0; q < 8; q++) { float f = q / 7f; X[q] = x + cos(a) * far * f; Y[q] = y + sin(a) * far * f; Z[q] = z + 0.45f * foe * f * f; }
            crook(8, 0.10f * foe, 560 + j + i * 9, t, false);
            bolt(m, 8, 0.05f * foe, smooth((t - 2) / 4), clamp(t / 1.5f), 1 - smooth((t - 2) / 4), t, j % 2 == 0 ? HOT : LILAC);
        }
    }
}
