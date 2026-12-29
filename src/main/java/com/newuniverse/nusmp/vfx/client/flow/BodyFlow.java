package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Body Magic: it turns a body against itself. Cords of muscle and pale tendon seize the target, clench with its heartbeat and leave it cramped and weak. */
final class BodyFlow implements FlowTrio {
    private static final int DEEP = 0xFF4A0D12, RAW = 0xFFC2362F, LIT = 0xFFF07A62, TENDON = 0xFFB99A80, PALE = 0xFFF6E6D2, STAIN = 0xFF2A0508;

    /** 0..1..0 twice in a row, like a heart: lub, dub. */
    private static float heart(float t) { float b = t % 20; return Math.max(clamp(1 - Math.abs(b - 3) / 2.5f), 0.7f * clamp(1 - Math.abs(b - 8) / 2.5f)); }

    /** The first n points as one cord: a red bundle that swells between pale ends, or a thin tendon. {@code run} = where a swelling travels, 0..1. */
    private static void cord(MagicMesh m, int n, float half, boolean tendon, float run, float hard) {
        if (n < 3 || half < 0.004f) return;
        for (int i = 0; i < n; i++) { float f = i / (n - 1f), end = clamp(Math.min(f, 1 - f) * 5); W[i] = half * (tendon ? 0.45f : 0.55f + 0.45f * sin(f * 11 + 1)) * (0.15f + 0.85f * end) * (1 + 0.7f * clamp(1 - Math.abs(f - run) * 6)); }
        if (tendon) stem(m, n, 5, TENDON, PALE, PALE, 0, 0);
        else stem(m, n, 6, blend(DEEP, STAIN, hard * 0.6f), blend(LIT, RAW, 0.25f + hard * 0.5f), LIT, 0, 0);
    }

    /** Three cords leave the hand twisted into one, whip round the target from the legs to the shoulders and pull tight, beat by beat. */
    @Override public void cast(MagicMesh m, float t, float dur, float L, float p, int kind) {
        float arrive = 0.34f * dur, head = clamp(t / arrive), hit = clamp((t - arrive * 0.9f) / (0.20f * dur)), let = smooth((t - 0.50f * dur) / (0.16f * dur)), end = smooth((t - 0.86f * dur) / (0.14f * dur)), beat = heart(t * 1.6f);
        int far = m.some(18, 9), round = m.some(26, 13);
        for (int k = 0; k < 3; k++) {
            boolean tendon = k == 2; float a0 = k * TAU / 3, from = L * let, to = L * ease(head) - 0.30f * p;
            if (to > from + 0.1f) {
                for (int i = 0; i < far; i++) { float f = i / (far - 1f), x = mix(from, to, f), a = a0 + x * 1.9f - t * 0.25f, r = p * 0.13f * (0.4f + sin(PI * clamp(f * 1.1f))); X[i] = x; Y[i] = cos(a) * r; Z[i] = sin(a) * r; }
                cord(m, far, 0.085f * p, tendon, (t * 0.09f + k * 0.3f) % 1.3f, 0);
            }
            if (hit > 0 && end < 1) {
                float r = p * (0.80f - 0.20f * smooth(hit) - 0.05f * beat) , up = 1.35f * smooth(hit);
                for (int i = 0; i < round; i++) { float f = i / (round - 1f), a = PI + a0 + f * hit * TAU * 1.6f * (k == 1 ? -1 : 1), y = -0.75f + up * f + 0.10f * sin(f * 9 + k); X[i] = L + cos(a) * r * (1 + 0.5f * end); Y[i] = y - 0.5f * end; Z[i] = sin(a) * r * (1 + 0.5f * end); }
                cord(m, round, 0.095f * p * (1 - end) * (1 + 0.25f * beat), tendon, (t * 0.07f + k * 0.4f) % 1.3f, hit * 0.8f);
            }
        }
        if (hit > 0 && hit < 1) { ripple(m, L, 0, 0, 1, 0.1f, 0, 1.3f * p, hit, LIT); sparks(m, L, 0, 0, 0.9f * p, hit, 9, 3, PALE, RAW); }
    }

    /** Cords grow out of the ground from the middle, creep to the edge and stand up there as hooks that grab at legs; a heartbeat runs outward through them. */
    @Override public void zone(MagicMesh m, float t, float dur, float r) {
        float in = ease(t / 9), left = 1 - smooth((t - dur + 8) / 8), s = 0.42f + 0.15f * r, beat = heart(t); if (left <= 0) return;
        m.sign(SOFT, false, 0, 0.03f, 0, 0, 1, 0, r * 1.2f, 0, alpha(STAIN, 0.60f * in * left));
        int arms = m.some(11, 6), n = m.some(19, 10);
        for (int k = 0; k < arms; k++) {
            float a = k * TAU / arms + 0.2f * rnd(k, 1), len = r * in * (0.80f + 0.22f * rnd(k, 2)), bend = (rnd(k, 3) - 0.5f) * 0.9f, hook = s * (0.95f + 0.4f * rnd(k, 5)) * left * smooth((t - 6) / 7), curl = 0.10f * sin(t * 0.16f + k * 2);
            for (int i = 0; i < n; i++) {
                float f = i / (n - 1f), g = clamp(f / 0.55f), h = clamp((f - 0.50f) / 0.50f), q = len * g + s * 0.22f * sin(PI * h) - s * 0.45f * h * h, b = a + bend * g * g + 0.10f * sin(g * 7 + k) + curl * h;
                X[i] = cos(b) * q; Z[i] = sin(b) * q; Y[i] = 0.06f + 0.07f * s * sin(PI * g) + hook * sin(h * h * 2.1f);
            }
            cord(m, n, 0.105f * s * (0.35f + 0.65f * left), k % 3 == 2, (t % 20) / 14f, 0.2f);
        }
        float b = clamp((t % 20 - 2) / 12f); if (b > 0 && b < 1) ripple(m, 0, 0.10f, 0, 0, 1, 0, r * 1.05f, b, alpha(LIT, left));
    }

    /** Bands of muscle close round a body from the legs to the neck, clench twice, then tear and drop as short fibres. */
    @Override public void burst(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), shut = ease(e / 0.22f), tear = clamp((e - 0.66f) / 0.34f), beat = Math.max(clamp(1 - Math.abs(e - 0.34f) * 14), 0.8f * clamp(1 - Math.abs(e - 0.50f) * 14)); int n = m.some(15, 9);
        for (int k = 0; k < 7; k++) {
            float at = clamp(shut * 1.6f - 0.6f * k / 6f); if (at <= 0) continue; float y0 = p * (-0.66f + 0.20f * k), a0 = k * 2.4f + t * 0.03f, r = p * (0.95f - 0.47f * at - 0.07f * beat), tilt = (k % 2 == 0 ? 1 : -1) * (0.75f + 0.35f * rnd(k, 1));
            for (int half = 0; half < (tear > 0 ? 2 : 1); half++) {
                float span = TAU * 0.96f * at * (tear > 0 ? 0.46f * (1 - 0.5f * tear) : 1), start = a0 + half * PI, out = 1 + 1.1f * ease(tear), drop = 1.5f * p * tear * tear;
                for (int i = 0; i < n; i++) { float f = i / (n - 1f), a = start + span * f; X[i] = cos(a) * r * out; Z[i] = sin(a) * r * out; Y[i] = y0 + tilt * p * 0.34f * cos(a - k * 0.9f) - drop + 0.3f * p * tear * (1 - tear) * 2; }
                cord(m, n, p * (k % 3 == 1 ? 0.06f : 0.088f) * (1 + 0.35f * beat) * (1 - smooth((tear - 0.35f) / 0.65f)), k % 3 == 1, (e * 3 + k * 0.2f) % 1.3f, at * 0.6f);
            }
        }
        for (int i = 0; i < 2; i++) { float b = clamp((e - 0.32f - 0.16f * i) / 0.22f); if (b > 0 && b < 1) ripple(m, 0, 0, 0, 0, 1, 0, 1.7f * p, b, LIT); }
        if (tear > 0) sparks(m, 0, 0, 0, 1.6f * p, tear, 14, 5, PALE, RAW);
    }
}
