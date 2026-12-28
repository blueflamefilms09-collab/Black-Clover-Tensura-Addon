package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.SpellLooks;
import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowWet.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * One drawing for one Painting spell ({@link SpellLooks}), each looking like what the spell does. {@link #tint} is the colour the spell was sent in.
 * No allocation; the figures are the largest, under the mesh limit (PaintSpellsTest).
 */
final class PaintSpells implements FlowTrio {
    private static final int WHITE = 0xFFFFFFFF, BLACK = 0xFF000000, ICED = 0xFF3C8FD0, ICE = 0xFFC8F4FF, HOTD = 0xFFC2400C, HOT = 0xFFFFB02E;
    private final int look;
    int tint;

    PaintSpells(int look) { this.look = look; }

    private int low() { return blend(BLACK | tint, BLACK, 0.45f); }
    private int high() { return blend(BLACK | tint, WHITE, 0.18f); }

    @Override public void cast(MagicMesh m, float t, float dur, float len, float p, int kind) {
        if (look == SpellLooks.BRUSH) brushStroke(m, t, dur, len, p);
        else if (look == SpellLooks.SPRING) paintThrown(m, t, dur, len, p);
        else if (look == SpellLooks.HEAT_ICE) heatIce(m, t, dur, len, p);
        else if (look == SpellLooks.GIANT_ARM) giantArm(m, t, dur, len);
        else if (look == SpellLooks.VALHALLA) valhalla(m, t, dur, len);
        else if (look == SpellLooks.QUINTET) quintet(m, t, dur, len, p);
        else if (look == SpellLooks.GODS_GAME) { float e = clamp(t / dur); dye(low(), high(), WHITE); crown(m, 0, 0, 0, 1, 0, 0, 1.0f * p, 0.6f * p, e, 7, 5, 1); splatter(m, 0, 0, 0, e, p, 2); }
    }

    @Override public void zone(MagicMesh m, float t, float dur, float r) {
        if (look == SpellLooks.BRUSH) puddle(m, t, dur, r, 0);
        else if (look == SpellLooks.SPRING) spring(m, t, dur, r);
    }

    @Override public void burst(MagicMesh m, float t, float dur, float p) {
        if (look == SpellLooks.CAMO) camouflage(m, t, p);
        else if (look == SpellLooks.TEMPESTS) tempests(m, t, dur, p);
        else if (look == SpellLooks.GODS_GAME) godsGame(m, t, dur, p);
    }

    /** Brushstroke: a brush as long as an arm sweeps once and leaves one thick wet stroke to where it lands. */
    private void brushStroke(MagicMesh m, float t, float dur, float L, float p) {
        float head = L * ease(t / (0.5f * dur)), tail = L * smooth((t - 0.45f * dur) / (0.55f * dur)), swing = ease(t / (0.3f * dur)), away = smooth((t - 0.35f * dur) / (0.2f * dur));
        int low = low(), high = high(), n = m.some(20, 8);
        if (away < 1) { float a = mix(-1.3f, 1.0f, swing); brush(m, 0.7f * p, 0.7f * p * sin(a), 0.6f * p * cos(a), -0.6f, 0.6f - 0.6f * a, 0.4f, 1.7f * p * (1 - away), low, high); }
        for (int k = 0; k < 2; k++) {
            if (head - tail < 0.15f) break;
            for (int i = 0; i < n; i++) {
                float f = i / (n - 1f), at = mix(tail, head, f), s = at / Math.max(0.1f, L);
                X[i] = at; Y[i] = 0.55f * p * sin(s * PI) * 0.6f - 0.10f * k; Z[i] = 0.30f * p * sin(s * 5.5f) + 0.16f * p * k;
                W[i] = p * (0.58f - 0.34f * k) * smooth(f * 3 + 0.15f) * (1 - 0.35f * smooth((f - 0.8f) * 5));
                float roll = 1.3f * s - 0.6f; PaintingFlow.A[i] = 0.1f; PaintingFlow.B[i] = cos(roll); PaintingFlow.C[i] = sin(roll);
            }
            PaintingFlow.stroke(m, n, k == 0 ? low : blend(low, BLACK, 0.5f), k == 0 ? high : low, 3 + k);
        }
        dye(low, high, WHITE);
        if (head < L - 0.05f) glob(m, head, 0.33f * p * sin(head / L * PI), 0.30f * p * sin(head / L * 5.5f), 1, 0, 0, 0.34f * p, 0.9f, t, 4, 10, 1);
        else { float e = clamp((t - 0.45f * dur) / (0.55f * dur)); crown(m, L - 0.1f, 0, 0, -1, 0.15f, 0, 1.5f * p, 0.8f * p, e, 7, 5, 1); splatter(m, L, 0, 0, e, p, 0); }
    }

    /** Spring of Restriction, the throw: a thin line of paint lobbed from the palette to the ground under the target. */
    private void paintThrown(MagicMesh m, float t, float dur, float L, float p) {
        float head = L * clamp(t / (0.4f * dur)), tail = L * smooth((t - 0.35f * dur) / (0.6f * dur)); int low = low(), high = high(), n = m.some(16, 7);
        if (head - tail < 0.1f) return;
        for (int i = 0; i < n; i++) { float f = i / (n - 1f), at = mix(tail, head, f), s = at / Math.max(0.1f, L); FlowParts.X[i] = at; Y[i] = 1.3f * sin(s * PI); Z[i] = 0; W[i] = 0.34f * p * smooth(f * 2 + 0.2f); PaintingFlow.A[i] = 0; PaintingFlow.B[i] = 0.7f; PaintingFlow.C[i] = 0.7f; }
        PaintingFlow.stroke(m, n, low, high, 9);
        dye(low, high, WHITE); glob(m, head, 1.3f * sin(head / Math.max(0.1f, L) * PI), 0, 1, -0.3f, 0, 0.22f * p, 0.7f, t, 2, 9, 1);
    }

    /** Paint lying on the ground: a lobed pool with a raised wet rim and rings of darker and lighter paint turning in it. {@code turn} radians a tick. */
    private void puddle(MagicMesh m, float t, float dur, float r, float turn) {
        float in = ease(t / 6), left = 1 - smooth((t - dur + 10) / 10), q = r * in * (0.6f + 0.4f * left); if (q < 0.1f) return;
        int low = low(), high = high(), n = m.some(40, 16), rows = m.some(8, 4);
        for (int i = 0; i <= rows; i++) for (int k = 0; k <= n; k++) {
            float f = i / (float) rows, a = TAU * (k % n) / n, edge = 1 + (0.13f * sin(a * 5 + 1) + 0.08f * sin(a * 9 + 2)) * f * f, o = q * f * edge;
            float band = 0.5f + 0.5f * sin(f * 11 - a * 2 - t * turn * 3), y = 0.03f + 0.16f * sin(Math.min(1, f * 1.08f) * PI) * f * f * left + 0.02f * band;
            m.node(cos(a) * o, y, sin(a) * o, 0.4f, 0.4f, f > 0.96f ? blend(low, BLACK, 0.3f) : blend(low, high, band * (0.35f + 0.65f * f)) | BLACK);
        }
        m.net(MOON, false, n + 1);
        dye(low, high, WHITE);
        for (int i = 0, c = m.some(6, 3); i < c; i++) { float f = frac(t / 22 + rnd(i, 1)), a = i * 2.4f, o = q * (0.25f + 0.6f * rnd(i, 2)); glob(m, cos(a) * o, 0.06f + 0.10f * sin(f * PI), sin(a) * o, 0, 1, 0, 0.14f * sin(f * PI) * left, 0.1f, t, i, 7, 1); }
    }

    /** Spring of Restriction: the spring wells up, its paint climbs round the body in thick coils, then sets to lacquer and holds. */
    private void spring(MagicMesh m, float t, float dur, float r) {
        puddle(m, t, dur, r, t < dur * 0.5f ? 0.12f : 0);
        float left = 1 - smooth((t - dur + 10) / 10), up = ease((t - 3) / 14) * left, set = smooth((t - 0.5f * dur) / 5), live = Math.min(t, 0.5f * dur);
        if (up < 0.03f) return;
        int low = low(), high = blend(high(), WHITE, 0.35f * set), n = m.some(18, 8);
        hoop(m, 0, 0.16f, 0, 0, 1, 0, 0.95f * up, 0.14f, 0.14f, live * 0.1f, 24, low, high, left);
        for (int k = 0; k < 4; k++) {
            for (int i = 0; i < n; i++) {
                float f = i / (n - 1f), a = k * TAU / 4 + f * 4.2f + live * 0.09f, o = 0.92f - 0.34f * smooth(f * 2) + 0.05f * sin(f * 9 + k - live * 0.4f);
                X[i] = cos(a) * o; Z[i] = sin(a) * o; Y[i] = 0.08f + up * f * (1.45f + 0.22f * k);
                W[i] = (0.30f - 0.20f * f) * smooth(up * 3); PaintingFlow.A[i] = cos(a) * 0.3f; PaintingFlow.B[i] = 1; PaintingFlow.C[i] = sin(a) * 0.3f;
            }
            PaintingFlow.stroke(m, n, low, high, 20 + k);
            dye(low, high, WHITE); glob(m, X[n - 1], Y[n - 1], Z[n - 1], 0, 1, 0, 0.11f * up, 0.5f, live, k, 8, 1);
        }
        for (int i = 0, c = m.some(10, 4); i < c && set < 1; i++) { float f = frac(t / 14 + rnd(i, 3)), a = i * 2.4f, o = 1.1f + 0.5f * f; glob(m, cos(a) * o, 1.2f * sin(f * PI) * (1 - set), sin(a) * o, cos(a), 1 - 2 * f, sin(a), 0.09f * (1 - set), 0.4f, t, i, 6, 1); }
        if (set > 0) { ripple(m, 0, 0.2f, 0, 0, 1, 0, r, (t - 0.5f * dur) / 14, high); m.light(0, 1.0f, 0, 1.1f, high, 0.7f * set * (1 - set) * 4); }
    }

    /** Camouflage: broad strokes in the colours round him paint him away from the feet up, then nothing is left to see. Drawn for the first two seconds only. */
    private void camouflage(MagicMesh m, float t, float p) {
        if (t > 40) return;
        int own = BLACK | tint;
        int[] dark = {blend(own, BLACK, 0.45f), 0xFF2E6B33, blend(own, BLACK, 0.2f), 0xFF5A8FC8, 0xFF3F7A2E, 0xFF6C4A2A}, light = {own, 0xFF7CC25A, blend(own, WHITE, 0.3f), 0xFFBFE4FF, 0xFFB6D96A, 0xFFB89060};      // shortcut: two small arrays a frame for two seconds; make them fields if a profile ever shows it
        for (int k = 0; k < 6; k++) {
            float g = ease((t - 2.5f * k) / 9), thin = 1 - smooth((t - 16 - 2.5f * k) / 10); if (g <= 0 || thin <= 0.03f) continue;
            int n = m.some(20, 9); float y = p * (-0.85f + 0.36f * k), a0 = k * 2.3f, way = k % 2 == 0 ? 1 : -1;
            for (int i = 0; i < n; i++) {
                float f = i / (n - 1f), a = a0 + way * f * 5.6f * g, o = p * (0.62f + 0.05f * sin(f * 7 + k));
                X[i] = cos(a) * o; Z[i] = sin(a) * o; Y[i] = y + p * 0.22f * (f - 0.5f);
                W[i] = p * 0.23f * thin * smooth(f * 4 + 0.2f) * (1 - 0.4f * smooth((f - 0.75f) * 4)); PaintingFlow.A[i] = -cos(a) * 0.15f; PaintingFlow.B[i] = 1; PaintingFlow.C[i] = -sin(a) * 0.15f;
            }
            PaintingFlow.stroke(m, n, dark[k], light[k], 30 + k);
            if (g < 1) { float a = a0 + way * 5.6f * g; brush(m, cos(a) * p * 0.62f, y + p * 0.11f, sin(a) * p * 0.62f, cos(a), 0.55f, sin(a), 1.1f * p, dark[k], light[k]); }
        }
        float e = clamp((t - 24) / 14); if (e > 0) splatter(m, 0, 0, 0, e, 0.6f * p, 1);
    }

    /** Invasion of Heat-Infused Ice: a painted circle pours ice that glows with heat inside, and it closes over the target in a shell of pale crystals that steam. */
    private void heatIce(MagicMesh m, float t, float dur, float L, float p) {
        float gone = smooth((t - dur + 8) / 8), pour = ease(t / 10), end = smooth((t - 16) / 12), turn = t * 0.14f;
        float open = ease(t / 5) * (1 - end), cr = 0.62f * p;
        if (open > 0.03f) {
            hoop(m, 0.7f, 0, 0, 1, 0, 0, cr * open, 0.05f, 0.05f, turn, 28, HOTD, HOT, 1);
            hoop(m, 0.7f, 0, 0, 1, 0, 0, cr * 0.62f * open, 0.035f, 0.035f, -turn, 24, ICED, ICE, 1);
            for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + turn; point3(m, 0.7f, cos(a) * cr * 0.2f * open, sin(a) * cr * 0.2f * open, 0, cos(a) * cr * open, sin(a) * cr * open, 0.07f * open, 0.02f, 0.45f, 0.5f, 4, 0, ICED, WHITE, 1); }
            m.light(0.75f, 0, 0, 0.8f * p, HOT, 0.8f * open);
        }
        float head = mix(0.7f, L, pour), tail = mix(0.7f, L, end);
        if (head - tail > 0.2f) {
            int n = m.some(18, 8);
            for (int pass = 0; pass < 2; pass++) {
                for (int i = 0; i < n; i++) { float f = i / (n - 1f), at = mix(tail, head, f), a = at * 2.1f - t * 0.8f; X[i] = at; Y[i] = cos(a) * 0.12f * p * (1 - f * 0.6f); Z[i] = sin(a) * 0.12f * p * (1 - f * 0.6f); W[i] = p * (pass == 0 ? 0.13f : 0.40f) * smooth(f * 4 + 0.3f) * (0.8f + 0.2f * sin(at * 6 - t)); FlowSoft.A[i] = 1; }
                FlowSoft.tube(m, n, pass == 0 ? HOTD : ICED, pass == 0 ? HOT : ICE, pass == 0 ? 1f : 0.75f);
            }
            for (int i = 0, c = m.some(14, 6); i < c; i++) { float f = frac(t * 0.09f + rnd(i, 1)), at = mix(tail, head, f), a = i * 2.4f + t * 0.3f, o = p * (0.28f + 0.16f * rnd(i, 2)); crystal(m, at, cos(a) * o, sin(a) * o, 0.5f, cos(a) * 0.12f, sin(a) * 0.12f, 0.07f * p, t * 0.4f + i, ICED, WHITE, 1); }
        }
        float shut = ease((t - 9) / 9); if (shut <= 0) return;
        for (int i = 0, c = m.some(12, 7); i < c; i++) {
            float a = i * TAU / c + 0.2f * rnd(i, 4), big = i % 2 == 0 ? 1 : 0.62f, o = 0.70f - 0.10f * big, high = (1.6f + 0.8f * rnd(i, 5)) * big * shut * (1 - 0.6f * gone);
            crystal(m, L + cos(a) * o, -0.95f + high * 0.5f, sin(a) * o, -cos(a) * 0.34f * high, high * 0.5f, -sin(a) * 0.34f * high, 0.30f * big * (1 - gone), a, ICED, ICE, 1);
            if (i % 2 == 0) m.light(L + cos(a) * o * 0.7f, -0.6f, sin(a) * o * 0.7f, 0.45f, HOT, (0.55f + 0.25f * sin(t * 0.3f + i)) * shut * (1 - gone));
        }
        hoop(m, L, -0.92f, 0, 0, 1, 0, 1.15f * shut, 0.09f, 0.05f, 0, 28, ICED, WHITE, 1 - gone);
        ripple(m, L, -0.9f, 0, 0, 1, 0, 2.1f, (t - 10) / 14, ICE);
        for (int i = 0, c = m.some(7, 3); i < c; i++) { float f = frac(t / 24 + rnd(i, 8)), a = i * 2.4f; FlowSoft.puff(m, L + cos(a) * 0.55f, -0.4f + 1.8f * f, sin(a) * 0.55f, 0.18f + 0.30f * f, 0xFFB8C8D8, 0xFFFFF4E8, 0.55f * (1 - f) * shut * (1 - gone), i, t); }
    }

    /** A painted limb or body part: a thick rope of paint through two points, {@code r0} and {@code r1} thick. */
    private static void limb(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float r0, float r1, int dark, int light) {
        for (int i = 0; i < 5; i++) { float f = i / 4f; X[i] = mix(x0, x1, f); Y[i] = mix(y0, y1, f); Z[i] = mix(z0, z1, f); W[i] = mix(r0, r1, f) * (1 + 0.22f * sin(f * PI)); }
        dye(dark, light, WHITE); rope(m, 5, 8, 1);
    }

    private static void ball(MagicMesh m, float x, float y, float z, float r, int dark, int light, float t) { dye(dark, light, WHITE); glob(m, x, y, z, 0, 1, 0, r, 0.05f, t * 0.3f, 1, 9, 1); }

    /** Souterrain Giant's Strong Arm: the earth breaks, a painted giant's head and shoulders rise, and its arm drives a fist up under the target. */
    private void giantArm(MagicMesh m, float t, float dur, float L) {
        int first = m.quads();
        float out = smooth((t - dur + 9) / 9), rise = ease(t / 8) * (1 - out), punch = ease((t - 4) / 7) * (1 - out);
        int dark = 0xFF5A3A1E, light = 0xFFC9975A, rim = 0xFF8A6236;
        ripple(m, L, 0.05f, 0, 0, 1, 0, 3.0f, t / 12, light);
        hoop(m, L, 0.05f, 0, 0, 1, 0, 1.0f + 0.3f * rise, 0.22f, 0.12f, 0, 20, dark, rim, 1 - out);
        for (int i = 0, c = m.some(9, 5); i < c; i++) { float a = i * 2.4f, q = 1.0f + 0.5f * rnd(i, 1); rock(m, L + cos(a) * q * rise, 0.15f + 0.5f * sin(PI * clamp(t / 14 + rnd(i, 2) * 0.3f)) * rnd(i, 3), sin(a) * q * rise, 0.22f * (1 - out), a + t * 0.1f, dark, light); }
        if (rise > 0.03f) {      // the giant himself, waist deep behind the target
            float x = L + 1.9f, h = rise * 2.3f - 0.9f;
            limb(m, x, -0.8f, 0, x - 0.1f, h, 0, 0.75f * rise, 0.95f * rise, dark, light);
            limb(m, x - 0.1f, h, -1.0f * rise, x - 0.1f, h, 1.0f * rise, 0.42f * rise, 0.42f * rise, dark, light);
            ball(m, x - 0.25f, h + 0.9f * rise, 0, 0.48f * rise, dark, light, t);
            for (int s = -1; s <= 1; s += 2) m.light(x - 0.7f, h + 0.98f * rise, s * 0.17f, 0.16f, 0xFFFFE9A6, rise);
            limb(m, x - 0.1f, h, -1.0f, x - 0.5f, -0.3f, -1.5f, 0.34f * rise, 0.30f * rise, dark, light);
        }
        if (punch > 0.03f) {
            float top = 3.1f * punch - 0.6f, ex = L + 0.7f - 0.7f * punch;
            limb(m, L + 1.8f, 0.9f * rise, 0.9f, L + 0.9f, -0.2f, 0.4f, 0.36f, 0.34f, dark, light);
            limb(m, L + 0.9f, -0.5f, 0.3f, ex, top, 0, 0.34f, 0.46f, dark, light);
            ball(m, ex, top + 0.45f, 0, 0.62f * (1 - out), dark, light, t);
            for (int k = 0; k < 4; k++) ball(m, ex - 0.42f, top + 0.75f - 0.2f * k, 0.05f, 0.17f * (1 - out), dark, light, t);
            ball(m, ex - 0.2f, top + 0.3f, -0.52f, 0.2f * (1 - out), dark, light, t);
            ripple(m, ex, top + 0.9f, 0, 0, 1, 0, 1.7f, (t - 9) / 8, 0xFFFFF0D0);
        }
        grow(m, first, L, 0, 0, 1.4f);
    }

    /** The figure drawn since face {@code first}, made {@code k} times as large from the spot it stands on. */
    private static void grow(MagicMesh m, int first, float x, float y, float z, float k) {
        for (int i = first * 12, n = m.quads() * 12; i < n; i += 3) { m.pos[i] = x + (m.pos[i] - x) * k; m.pos[i + 1] = y + (m.pos[i + 1] - y) * k; m.pos[i + 2] = z + (m.pos[i + 2] - z) * k; }
    }

    /** Deux Tempêtes of Fire and Ice: two twisters of paint, one burning and one freezing, ride round the caster where the spell hurts. */
    private void tempests(MagicMesh m, float t, float dur, float p) {
        float in = ease(t / 10), left = 1 - smooth((t - dur + 12) / 12), up = in * left, R = 3.3f * p; if (up < 0.04f) return;
        for (int k = 0; k < 2; k++) {
            float a = t * 0.024f + k * PI, cx = cos(a) * R, cz = sin(a) * R;
            int low = k == 0 ? 0xFFA01A08 : ICED, high = k == 0 ? 0xFFFF8A1E : 0xFFE8FBFF;
            ripple(m, cx, -0.95f, cz, 0, 1, 0, 2.6f, frac(t / 16), high);
            for (int s = 0; s < 3; s++) {
                int n = m.some(20, 9);
                for (int i = 0; i < n; i++) {
                    float f = i / (n - 1f), turn = f * 8.5f + s * TAU / 3 + t * 0.45f * (k == 0 ? 1 : -1), o = (0.22f + 0.95f * f) * up;
                    X[i] = cx + cos(turn) * o; Y[i] = -0.95f + 3.6f * f * up; Z[i] = cz + sin(turn) * o;
                    W[i] = (0.10f + 0.26f * f) * smooth(f * 5 + 0.2f) * (1 - smooth((f - 0.85f) * 7)) * up; PaintingFlow.A[i] = 0; PaintingFlow.B[i] = 1; PaintingFlow.C[i] = 0;
                }
                PaintingFlow.stroke(m, n, low, high, 40 + k * 3 + s);
            }
            for (int i = 0, c = m.some(8, 4); i < c; i++) {
                float f = frac(t / 18 + rnd(i, k + 1)), turn = i * 2.4f + t * 0.3f, o = (0.5f + 1.0f * f) * up, x = cx + cos(turn) * o, y = -0.9f + 3.6f * f, z = cz + sin(turn) * o;
                if (k == 0) point3(m, x, y, z, 0, 0.42f * (1 - f), 0, 0.09f * (1 - f), 0.02f, 0.35f, 1, 5, turn, 0xFFD23A08, 0xFFFFE27A, 1);
                else crystal(m, x, y, z, -sin(turn) * 0.16f, 0.06f, cos(turn) * 0.16f, 0.09f * (1 - f * 0.5f), turn, ICED, WHITE, 1);
            }
            m.light(cx, 0.6f, cz, 1.6f * up, k == 0 ? HOT : ICE, 0.45f * up);
        }
    }

    /** God's Game: a great bearded figure painted in gold rises at his back, and the strokes that turn round him bend every shot away. */
    private void godsGame(MagicMesh m, float t, float dur, float p) {
        float in = ease(t / 12), left = 1 - smooth((t - dur + 12) / 12), up = in * left; if (up < 0.04f) return;
        int dark = 0xFF9A6A10, light = 0xFFFFDC6A, white = 0xFFFFF6E0, shade = 0xFFC8B890;
        float z = -1.9f, sway = 0.05f * sin(t * 0.06f), h = -1 + 3.3f * up;
        limb(m, 0, -1, z, sway, h - 0.3f, z, 1.0f * up, 0.55f * up, dark, light);
        limb(m, -1.05f * up, h - 0.15f, z, 1.05f * up, h - 0.15f, z, 0.34f * up, 0.34f * up, dark, light);
        ball(m, sway, h + 0.65f * up, z, 0.46f * up, 0xFF8A5A30, 0xFFE8B888, t);
        for (int s = -2; s <= 2; s++) limb(m, sway + 0.14f * s, h + 0.48f * up, z + 0.38f, sway + 0.20f * s, h - (0.55f - 0.13f * Math.abs(s)) * up, z + 0.62f, 0.15f * up, 0.02f, shade, white);
        for (int s = -1; s <= 1; s += 2) {
            limb(m, s * 0.3f, h + 0.78f * up, z + 0.4f, s * 0.08f, h + 0.66f * up, z + 0.5f, 0.07f * up, 0.05f * up, shade, white);
            limb(m, s * 1.0f * up, h - 0.15f, z, s * 1.55f * up, h - 0.85f, z + 0.6f, 0.30f * up, 0.22f * up, dark, light);
            limb(m, s * 1.55f * up, h - 0.85f, z + 0.6f, s * 1.25f * up, h - 0.35f, z + 1.4f, 0.22f * up, 0.17f * up, dark, light);
            ball(m, s * 1.22f * up, h - 0.22f, z + 1.55f, 0.24f * up, 0xFF8A5A30, 0xFFE8B888, t);
        }
        hoop(m, sway, h + 0.75f * up, z - 0.35f, 0, 0, 1, 0.95f * up, 0.09f * up, 0.09f * up, t * 0.04f, 32, dark, white, 1);
        for (int i = 0; i < 8; i++) { float a = i * TAU / 8 + t * 0.02f; point3(m, sway + cos(a) * 1.05f * up, h + 0.75f * up + sin(a) * 1.05f * up, z - 0.35f, cos(a) * 0.5f, sin(a) * 0.5f, 0, 0.08f * up, 0.02f, 0.3f, 0.4f, 4, 0, dark, white, 1); }
        for (int k = 0; k < 3; k++) {      // the bend in the world a shot follows
            int n = m.some(16, 8);
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), a = k * TAU / 3 + t * 0.09f + f * 1.6f; X[i] = cos(a) * 1.9f; Z[i] = sin(a) * 1.9f; Y[i] = -0.3f + 0.55f * k + 0.3f * sin(a * 2); W[i] = 0.17f * sin(f * PI) * up; PaintingFlow.A[i] = 0; PaintingFlow.B[i] = 1; PaintingFlow.C[i] = 0; }
            PaintingFlow.stroke(m, n, dark, white, 50 + k);
        }
        m.light(sway, h + 0.3f, z, 1.8f * up, 0xFFFFE9A6, 0.35f * up);
    }

    /** Master of Valhalla: the painted giant with the winged helmet and spear stands up behind him and calls tornadoes that tear down the path ahead. */
    private void valhalla(MagicMesh m, float t, float dur, float L) {
        float in = ease(t / 10), left = 1 - smooth((t - dur + 12) / 12), up = in * left; if (up < 0.04f) return;
        int steel = 0xFF54607A, pale = 0xFFD8E4F8, gold = 0xFF9A6A10, shine = 0xFFFFDC6A, skin = 0xFF8A5A30, skinl = 0xFFE8B888, beard = 0xFF8A8478, white = 0xFFFFF6E0;
        int first = m.quads();
        float x = -2.6f, lift = ease((t - 6) / 10), h = 3.2f * up;
        for (int s = -1; s <= 1; s += 2) limb(m, x, -0.1f, s * 0.6f, x, h - 1.0f * up, s * 0.35f, 0.30f * up, 0.42f * up, steel, pale);
        limb(m, x, h - 1.1f * up, 0, x + 0.15f, h + 0.4f * up, 0, 0.62f * up, 0.90f * up, steel, pale);
        hoop(m, x, h - 1.0f * up, 0, 0, 1, 0, 0.66f * up, 0.10f, 0.12f, 0, 20, gold, shine, 1);
        ball(m, x + 0.4f, h + 1.15f * up, 0, 0.46f * up, skin, skinl, t);
        for (int s = -2; s <= 2; s++) limb(m, x + 0.72f, h + 0.98f * up, s * 0.14f, x + 0.95f, h + (0.05f + 0.14f * Math.abs(s)) * up, s * 0.2f, 0.16f * up, 0.02f, beard, white);
        ball(m, x + 0.38f, h + 1.45f * up, 0, 0.47f * up, gold, shine, t);
        for (int s = -1; s <= 1; s += 2) {
            for (int f = 0; f < 4; f++) point3(m, x + 0.3f, h + (1.45f + 0.04f * f) * up, s * 0.42f * up, -0.15f * f, (0.75f - 0.13f * f) * up, s * (0.55f + 0.12f * f) * up, 0.12f * up, 0.02f, 0.45f, 0.3f, 4, 0, 0xFF8FA0C0, white, 1);
            ball(m, x + 0.1f, h + 0.4f * up, s * 0.95f * up, 0.38f * up, gold, shine, t);
        }
        limb(m, x + 0.1f, h + 0.3f * up, -0.95f * up, x + 0.7f, h - 0.3f + 1.4f * lift, -1.7f * up, 0.30f * up, 0.24f * up, skin, skinl);      // the free hand, raised to call the wind
        ball(m, x + 0.72f, h - 0.15f + 1.4f * lift, -1.75f * up, 0.28f * up, skin, skinl, t);
        limb(m, x + 0.1f, h + 0.3f * up, 0.95f * up, x + 0.9f, h - 0.2f, 1.5f * up, 0.30f * up, 0.24f * up, skin, skinl);
        ball(m, x + 0.92f, h - 0.2f, 1.5f * up, 0.28f * up, skin, skinl, t);
        limb(m, x + 0.9f, 0, 1.5f * up, x + 0.9f, h + 2.1f * up, 1.5f * up, 0.09f * up, 0.09f * up, 0xFF5A2C12, 0xFFC98A4C);
        point3(m, x + 0.9f, h + 2.0f * up, 1.5f * up, 0, 1.1f * up, 0, 0.28f * up, 0.05f, 0.3f, 0.4f, 6, 0, steel, white, 1);
        grow(m, first, x, 0, 0, 1.45f);
        float go = clamp((t - 8) / 18); if (go <= 0) return;
        for (int k = -1; k <= 1; k++) {
            float cx = mix(0.5f, L * (k == 0 ? 1 : 0.85f), ease(go)), cz = k * 2.6f + 0.4f * sin(t * 0.3f + k * 2), rise = smooth(go * 4) * left;
            for (int s = 0; s < 2; s++) {
                int n = m.some(16, 8);
                for (int i = 0; i < n; i++) { float f = i / (n - 1f), a = f * 8 + s * PI + t * 0.6f + k, o = (0.3f + 1.35f * f) * rise; X[i] = cx + cos(a) * o; Y[i] = 5.0f * f * rise; Z[i] = cz + sin(a) * o; W[i] = (0.14f + 0.40f * f) * sin(clamp(f * 0.9f + 0.05f) * PI) * rise; PaintingFlow.A[i] = 0; PaintingFlow.B[i] = 1; PaintingFlow.C[i] = 0; }
                PaintingFlow.stroke(m, n, s == 0 ? gold : steel, s == 0 ? white : pale, 60 + k * 2 + s);
            }
            ripple(m, cx, 0.05f, cz, 0, 1, 0, 1.8f, frac(t / 9 + 0.3f * k), shine);
        }
    }

    /** Elemental Quintet: each of the five strokes is its element, and above them the great sword of light they swirl round. */
    private void quintet(MagicMesh m, float t, float dur, float L, float p) {
        float go = ease(t / (0.45f * dur)), gone = smooth((t - 0.65f * dur) / (0.35f * dur)), head = L * go, tail = L * gone;
        int c = tint & 0xFFFFFF;
        if (c == 0xFFF6C8) { sword(m, t, dur, L); return; }
        if (head - tail < 0.1f) return;
        int low = low(), high = blend(BLACK | tint, WHITE, 0.35f), n = m.some(20, 9);
        boolean wind = c == 0x7CF0B0, bolt = c == 0xFFE65A;
        for (int s = 0; s < (wind ? 3 : 1) && !bolt; s++) {
            for (int i = 0; i < n; i++) {
                float f = i / (n - 1f), at = mix(tail, head, f), a = at * (wind ? 2.4f : 1.6f) - t * 0.6f + s * TAU / 3, o = wind ? 0.34f * p : c == 0x4AA8FF ? 0.28f * p : 0.08f * p;
                X[i] = at; Y[i] = cos(a) * o; Z[i] = sin(a) * o; W[i] = p * (wind ? 0.11f : 0.34f) * smooth(f * 3 + 0.2f); PaintingFlow.A[i] = 0; PaintingFlow.B[i] = cos(a * 0.5f); PaintingFlow.C[i] = sin(a * 0.5f);
            }
            PaintingFlow.stroke(m, n, low, high, 70 + s);
        }
        if (bolt) for (int s = 0; s < 3; s++) FlowParts.bolt(m, tail, 0, 0, head, 0, 0, 0.55f * p, (s == 0 ? 0.16f : 0.07f) * p, (int) (t / 2) + s * 7, 1, low, 0xFFFFFFF0);
        for (int i = 0, k = m.some(12, 5); i < k && !wind && !bolt; i++) {
            float f = frac(rnd(i, 3) + t * 0.05f), at = mix(tail, head, f), a = i * 2.4f + t * 0.4f, o = (0.3f + 0.35f * rnd(i, 4)) * p, y = cos(a) * o, z = sin(a) * o;
            if (c == 0xFF5A3A) point3(m, at, y, z, -0.55f * p, 0.25f * p, 0, 0.13f * p, 0.02f, 0.3f, 1, 5, a, 0xFFD23A08, 0xFFFFE27A, 1);
            else if (c == 0xB0864A) rock(m, at, y, z, 0.17f * p, a, 0xFF5A3A1E, 0xFFC9975A);
            else { dye(low, high, WHITE); glob(m, at, y, z, 1, 0, 0, 0.11f * p, 0.8f, t, i, 7, 1); }
        }
        float e = clamp((t - 0.45f * dur) / (0.55f * dur)); if (e > 0) { dye(low, high, WHITE); crown(m, L, 0, 0, -1, 0.1f, 0, 1.2f * p, 0.7f * p, e, 6, c & 7, 1); splatter(m, L, 0, 0, e, p, c & 7); }
    }

    /** The great sword of the Light user: it forms, then flies point first, the streams of the other four twisting round it. */
    private void sword(MagicMesh m, float t, float dur, float L) {
        float form = ease(t / 8), fly = smooth((t - 0.4f * dur) / (0.3f * dur)), left = 1 - smooth((t - 0.82f * dur) / (0.18f * dur)); if (left < 0.04f) return;
        float tipx = mix(Math.min(3.6f, L), L + 0.4f, fly), back = tipx - 4.4f * form;
        int dark = 0xFFC89A20, light = 0xFFFFFBE0;
        point3(m, back, 0, 0, tipx - back, 0, 0, 0.62f * left, 0.45f, 0.25f, 0.24f, 6, 0, dark, light, 1);
        point3(m, back + 0.1f, 0, -1.3f * left, 0, 0, 2.6f * left, 0.24f * left, 0.12f, 0.5f, 1, 6, 0, dark, light, 1);
        point3(m, back, 0, 0, -1.2f * form, 0, 0, 0.17f * left, 0.12f, 0.4f, 1, 6, 0, 0xFF8A5A14, 0xFFFFDC7A, 1);
        m.light(mix(back, tipx, 0.5f), 0, 0, 1.8f * left, light, 0.7f * left);
        int[] high = {0xFFFF5A3A, 0xFF4AA8FF, 0xFF7CF0B0, 0xFFB0864A};      // shortcut: a small array a frame for a second or two; make it a field if a profile shows it
        for (int k = 0; k < 4; k++) {
            int n = m.some(16, 8);
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), a = f * 7 + k * TAU / 4 + t * 0.35f, o = 1.25f - 0.45f * f; X[i] = mix(back - 1.0f, tipx, f); Y[i] = cos(a) * o; Z[i] = sin(a) * o; W[i] = 0.10f * sin(clamp(f * 0.85f + 0.08f) * PI) * form * left; PaintingFlow.A[i] = 0; PaintingFlow.B[i] = -sin(a); PaintingFlow.C[i] = cos(a); }
            PaintingFlow.stroke(m, n, blend(high[k], BLACK, 0.4f), blend(high[k], WHITE, 0.3f), 80 + k);
        }
        if (fly >= 1) ripple(m, L, 0, 0, 1, 0, 0, 2.2f, (t - 0.7f * dur) / (0.3f * dur), light);
    }

    /** Drops flung out of a hit, {@code e} 0..1 of their fall. */
    private void splatter(MagicMesh m, float x, float y, float z, float e, float p, int salt) {
        if (e <= 0 || e >= 1) return;
        dye(low(), high(), WHITE);
        for (int i = 0, n = m.some(10, 4); i < n; i++) { float a = i * 2.4f, v = 0.5f + 0.9f * rnd(i, salt + 3), o = p * 1.7f * v * ease(e), up = p * (1.6f * rnd(i, salt + 4) * e - 2.0f * e * e); glob(m, x + cos(a) * o, y + up, z + sin(a) * o, cos(a), 1 - 3 * e, sin(a), 0.11f * p * (1 - e), 0.5f, 0, i, 6, 1); }
    }

    /** A brush from the tip of its hair along d, {@code l} long, its hair full of paint of this colour. */
    private static void brush(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float l, int low, int high) {
        if (l < 0.05f) return; float k = 1 / Math.max(1e-4f, len(dx, dy, dz)); dx *= k * l; dy *= k * l; dz *= k * l;
        point3(m, x + dx * 0.30f, y + dy * 0.30f, z + dz * 0.30f, -dx * 0.32f, -dy * 0.32f, -dz * 0.32f, 0.105f * l, 0.062f * l, 0.38f, 1, m.some(8, 5), 0, low, high, 1);
        point3(m, x + dx * 0.27f, y + dy * 0.27f, z + dz * 0.27f, dx * 0.17f, dy * 0.17f, dz * 0.17f, 0.070f * l, 0.062f * l, 0.5f, 1, 7, 0, 0xFF8A5A14, 0xFFFFDC7A, 1);
        point3(m, x + dx * 0.42f, y + dy * 0.42f, z + dz * 0.42f, dx * 0.58f, dy * 0.58f, dz * 0.58f, 0.048f * l, 0.030f * l, 0.3f, 1, 6, 0, 0xFF5A2C12, 0xFFC98A4C, 1);
    }
}
