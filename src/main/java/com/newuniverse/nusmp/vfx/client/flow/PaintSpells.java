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
        else if (look == SpellLooks.GIANT_ARM) PaintGrand.strongArm(m, t, dur, len);
        else if (look == SpellLooks.VALHALLA) PaintGrand.valhalla(m, t, dur, len);
        else if (look == SpellLooks.QUINTET) { if ((tint & 0xFFFFFF) == 0xFFF6C8) PaintGrand.quintetSword(m, t, dur, len); else PaintGrand.quintetStream(m, t, dur, len, p, tint & 0xFFFFFF); }
        else if (look == SpellLooks.GODS_GAME) PaintGrand.bent(m, t, dur, p);
        else if (look == SpellLooks.GROUNDSWELL) PaintLegends.groundswell(m, t, dur, len);
        else if (look == SpellLooks.SIRENS) PaintLegends.sirens(m, t, dur, len);
        else if (look == SpellLooks.LINDWORM) PaintLegends.lindworm(m, t, dur, len, tint);
        else if (look == SpellLooks.VOUIVRE) PaintLegends.vouivre(m, t, dur, tint);
        else if (look == SpellLooks.EARTH_GIANT) PaintLegends.earthGiant(m, t, dur, 0);      // sent from the spot he strikes, away from his painter
    }

    @Override public void zone(MagicMesh m, float t, float dur, float r) {
        if (look == SpellLooks.BRUSH) puddle(m, t, dur, r, 0);
        else if (look == SpellLooks.SPRING) spring(m, t, dur, r);
        else if (look == SpellLooks.TWILIGHT) PaintLegends.twilight(m, t, dur, r);
    }

    @Override public void burst(MagicMesh m, float t, float dur, float p) {
        if (look == SpellLooks.CAMO) camouflage(m, t, p);
        else if (look == SpellLooks.TEMPESTS) PaintGrand.tempests(m, t, dur, p);
        else if (look == SpellLooks.GODS_GAME) PaintGrand.godsGame(m, t, dur);
        else if (look == SpellLooks.VOUIVRE) PaintLegends.shoutBurst(m, t, dur, p);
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
