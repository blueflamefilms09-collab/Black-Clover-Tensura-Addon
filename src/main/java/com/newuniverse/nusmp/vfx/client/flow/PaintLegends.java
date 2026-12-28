package com.newuniverse.nusmp.vfx.client.flow;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.PaintGrand.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

/**
 * The spells of Painting Magic that paint a creature of legend: Souterrain Groundswell, Sirene's Game, Four-Headed Lindworm, Phantom Dragon Vouivre's Shout, Souterrain Giant and Twilight of Valhalla.
 * CAST frames look along +x; all but the sirens lie flat with y 0 = the ground, and the colour they are sent in carries where they aim ({@link com.newuniverse.nusmp.vfx.SpellLooks#aim}). No allocation; under the mesh limit (PaintSpellsTest).
 */
final class PaintLegends {
    private static final float PI = (float) Math.PI, TAU = PI * 2;
    private static final int WHITE = 0xFFFFFFFF, MUD = 0xFF5A3218, CLAY = 0xFFC79460, SEA = 0xFF38B4F6, FOAM = 0xFFDDF8FF, PLUM = 0xFF9C5CD0, SHOUT = 0xFFF0D4FF, GOLD = 0xFFFFD860, PALE = 0xFFFFF4C8;
    private static final int EARTH = 0, WATER = 1, GILT = 2, VIOLET = 3;      // the bands of FLOW_PAINTING
    private PaintLegends() {}

    /** The pitch of the look (degrees up) in the low byte, how far the shot goes (blocks) in the next. */
    static float pitch(int tint) { return ((tint & 255) - 90) * PI / 180; }
    static float reach(int tint) { return tint >> 8 & 255; }

    // ------------------------------------------------------------------ Souterrain Groundswell
    /** Riders on the wave: how far to the side, how high, how far forward (blocks, at full size), which way they lean. */
    private static final float[] RIDERS = {-1.7f, 2.45f, 0.5f, 0.9f, 0.3f, 2.95f, 0.9f, 0.5f, 2.0f, 2.35f, 0.4f, -0.9f, -0.7f, 1.75f, -0.9f, -0.7f, 1.2f, 1.55f, -1.0f, 0.8f, -2.7f, 1.6f, 0.2f, 1.1f};
    static void groundswell(MagicMesh m, float t, float dur, float L) {
        float way = 0.62f * dur, go = clamp(t / way), at = mix(2.6f, L, go * (0.65f + 0.35f * go)), up = back(t / 7), fall = smooth((t - way) / 7), gone = smooth((t - dur + 8) / 8), k = 1.42f * mix(0.5f, 1, smooth(t / (way * 0.65f))), size = 0.078f * k;
        for (int i = 0, n = m.some(9, 5); i < n; i++) { float x = 1.2f + (L - 1.2f) * i / (n - 1f), on = smooth((at - x) * 1.2f + 0.2f) * (1 - gone); if (on > 0.02f) splat(m, x, 0.04f + 0.004f * i, 0.5f * sin(i * 2.4f), (1.5f + 0.7f * rnd(i, 1)) * on, i * 1.7f, i % 2 == 0 ? 0xFF3A1E0E : 0xFF74451F, on); }      // the ground it has ploughed up
        float y = mix(-4.4f, 0, up) - 3.6f * fall, roll = 0.10f * sin(t * 0.55f) + 0.75f * fall;
        PaintFigure.rest(); PaintFigure.SWELL.draw(m, at, y, 0, size, PI / 2, roll, -y - 0.4f, 9, 0.3f, 0xFFDCCFC4);
        if (at > 5) { float in = smooth((at - 5) / 2.5f), low = -y + 3 * (1 - in); PaintFigure.SWELL.draw(m, at - 3.4f * k, -low, 0.5f, size * 0.66f, PI / 2 + 0.12f, roll + 0.1f * sin(t * 0.55f + 2), low - 0.4f, 9, 0.3f, 0xFFC4B4A8); }      // the swell that follows it
        for (int i = 0, n = m.some(6, 3); i < n; i++) {      // people of earth ride it, arms stretched out for the target
            int o = i * 4; float bob = 0.16f * sin(t * 0.8f + i * 2), z = RIDERS[o] * k, h = (RIDERS[o + 1] + bob) * k + y, x = at + (RIDERS[o + 2] + 1.2f * fall) * k, w = 0.25f * sin(t * 0.6f + i * 1.7f);
            PaintFigure.rest(); PaintFigure.bend(0, 0.35f + 0.6f * fall, 0, 0); PaintFigure.bend(1, -0.35f, 0.2f * w, 0); PaintFigure.bend(2, (i % 2 == 0 ? -2.5f : -1.7f) + w, 0, 0.1f); PaintFigure.bend(3, (i % 2 == 0 ? -1.6f : -2.4f) - w, 0, -0.1f);
            PaintFigure.RIDER.draw(m, x, h, z, 0.070f * k, PI / 2 - RIDERS[o + 3], 0, -h - 0.2f, 9, 0.3f, WHITE);
        }
        for (int i = 0, n = m.some(16, 6); i < n; i++) { float f = frac(t * 0.09f + rnd(i, 3)), z = (rnd(i, 4) - 0.5f) * 5.4f * k; m.sprite(SMOKE, false, at - 1.4f - 2.0f * f, 0.2f + 0.9f * f, z, (0.35f + 0.6f * f) * k, i + f, alpha(0xFFB79A78, 0.5f * (1 - f) * smooth(f * 6) * (1 - fall))); }
        for (int i = 0, n = m.some(14, 6); i < n; i++) { float f = frac(t * 0.11f + rnd(i, 5)), z = (rnd(i, 6) - 0.5f) * 5 * k; PaintFigure.rest(); for (int j = 0; j < 3; j++) PaintFigure.bend(j, t * 0.3f + i, t * 0.2f, i); if (fall < 0.1f && t > 3) chunk(m, i % 3, at + 0.8f - 1.2f * f, (1.2f + 1.8f * rnd(i, 7)) * k + 2.4f * f * (1 - f) * 2, z, 0.026f * sin(PI * f)); }      // clods thrown off the crest
        float hit = t - way; if (hit < 0) return;
        impact(m, L, 0, 0, 3.4f, hit, 0xFFFFA850, 0xFFFFF0D0); spatter(m, L, 0.7f, 0, 5.4f, clamp(hit / 13), 30, 4, MUD, CLAY); spatter(m, L, 1.4f, 0, 4.0f, clamp((hit - 1) / 12), 18, 7, 0xFF74451F, 0xFFEBC48C); rubble(m, L, 0.2f, 0, 5.4f, 4.4f, hit, 15, 14, 3); slabs(m, L, 0.1f, 0, 2.0f, 0.10f, back(hit / 4) * (1 - gone), 10, 4);
    }

    // ------------------------------------------------------------------ Sirene's Game
    static void sirens(MagicMesh m, float t, float dur, float L) {
        int n = m.some(5, 3); float way = 0.5f * dur, end = way + (n - 1) * 1.5f;
        for (int s = 0; s < n; s++) {
            float time = t - s * 1.5f, go = time / way; if (go <= 0) continue;
            float left = 1 - smooth((go - 0.92f) / 0.22f), size = 0.050f * (s == 0 ? 1.25f : 1);
            int c = 10; for (int i = 0; i < c; i++) { float f = i / (c - 1f), g = go - (1 - f) * 0.42f; path(s, g, L); X[i] = px; Y[i] = py; Z[i] = pz; W[i] = (0.10f + 0.34f * f) * (g > 0 ? 1 : 0.02f); }
            if (go < 1.4f) { stream(m, FLOW_PAINTING, WATER, c, 7, t * 1.6f + s * 5, clamp(1.4f - go) * 1.6f > 1 ? 1 : clamp(1.4f - go) * 1.6f); for (int i = 0; i < c; i++) W[i] *= 0.35f; stream(m, FLOW_PAINTING, WATER, c, 5, t * 2.3f + s, clamp((1.4f - go) * 2)); }
            if (left < 0.03f) continue;
            path(s, go + 0.04f, L); float ax = px, ay = py, az = pz; path(s, go, L); float dx = ax - px, dy = ay - py, dz = az - pz, flat = Math.max(1e-3f, (float) Math.sqrt(dx * dx + dz * dz)), yaw = (float) Math.atan2(dx, dz), tip = -(float) Math.atan2(dy, flat), wag = t * 0.75f + s * 1.9f;
            PaintFigure.rest(); PaintFigure.bend(0, 0, 0, 0.5f * sin(s * 2.1f + t * 0.12f)); PaintFigure.bend(1, -0.30f, 0.12f * sin(wag), 0); PaintFigure.bend(2, 0.10f * sin(wag), 0, 0); PaintFigure.bend(3, -0.10f * sin(wag + 1), 0, 0); for (int j = 0; j < 4; j++) PaintFigure.bend(4 + j, 0.30f * sin(wag - j * 0.9f), 0, 0);
            PaintFigure.SIREN.draw(m, px, py, pz, size * smooth(go * 3.5f + 0.1f), yaw, tip, -99, 99, 0.1f, alpha(WHITE, left));
            m.halo(px, py, pz, 0.8f, 1.5f, alpha(SEA, 0.30f * left)); m.sprite(SPARK, true, ax, ay, az, 0.35f, t * 0.2f, alpha(FOAM, 0.7f * left));
            for (int i = 0, q = m.some(7, 3); i < q; i++) { float f = frac(t * 0.08f + rnd(i, s)), a = i * 2.4f; path(s, go - f * 0.35f, L); m.sprite(SOFT, false, px, py + 0.5f * f * sin(a), pz + 0.5f * f * cos(a), 0.05f + 0.07f * rnd(i, 9), 0, alpha(FOAM, left * (1 - f))); }
        }
        float hit = t - way; if (hit < 0) return; float e = clamp(hit / 14), left = 1 - smooth((t - dur + 7) / 7);
        for (int k = 0; k < 3; k++) { float f = clamp((hit - k * 1.5f) / 13); if (f <= 0 || f >= 1) continue;      // one crown of water for each that strikes
            int around = m.some(14, 8); for (int i = 0; i <= 4; i++) for (int j = 0; j <= around; j++) { float a = j % around * TAU / around, g = i / 4f, r = (0.5f + (1.6f + 0.5f * k) * ease(f)) * (0.55f + 0.65f * g * g + 0.10f * sin(a * 5 + k)), h = (2.7f - 0.5f * k) * sin(PI * clamp(f * 1.1f)) * g * (1 + 0.22f * sin(a * 7 + k * 2)); m.node(L + cos(a) * r, -0.9f + h, sin(a) * r, 2f * j / around + k * 0.3f, (WATER + 0.12f + 0.8f * (1 - g)) / 4f, alpha(WHITE, (1 - f * f) * (1 - 0.35f * g))); }
            m.net(FLOW_PAINTING, false, around + 1);
        }
        spatter(m, L, 0, 0, 3.6f, e, 28, 3, SEA, FOAM); m.halo(L, 0, 0, 0.6f, 2.4f * (1 - clamp(hit / 7)), alpha(0xFFB8F0FF, 0.6f)); m.wave(L, -0.8f, 0, 0, 1, 0, 3.6f, clamp(hit / 10), FOAM); m.wave(L, -0.7f, 0, 0, 1, 0, 2.4f, clamp((hit - 4) / 10), SEA);
        for (int i = 0, q = m.some(14, 6); i < q; i++) { float a = i * 2.4f, f = clamp(hit / (9 + 6 * rnd(i, 1))), r = 2.6f * ease(f) * (0.4f + 0.7f * rnd(i, 2)); m.sprite(SMOKE, false, L + cos(a) * r, 0.2f + 1.4f * f * rnd(i, 3), sin(a) * r, 0.5f + 0.7f * f, a, alpha(0xFFD4F4FF, 0.45f * (1 - f) * left)); }
    }
    private static float px, py, pz;
    /** Where siren s is when {@code go} of her way is done: they leave the brush together, weave round one another and strike one spot. */
    private static void path(int s, float go, float L) { float g = Math.max(0, go), a = s * TAU / 5 + 0.6f + g * 3.4f, r = (s == 0 ? 0.9f : 2.3f) * sin(PI * clamp(0.16f + g * 0.84f)); px = 2.2f + (L - 2.2f) * g * (0.75f + 0.25f * Math.min(1, g)); py = cos(a) * r * 0.75f + 0.35f * sin(PI * clamp(g)); pz = sin(a) * r; }

    // ------------------------------------------------------------------ Four-Headed Lindworm
    /** Each neck: how far to the side, how far ahead, its size, how much it bows; then which element its head breathes. */
    private static final float[] NECKS = {-5.6f, 6.4f, 0.058f, 0.40f, -3.0f, 7.8f, 0.070f, 0.24f, 3.2f, 7.8f, 0.074f, 0.20f, 5.8f, 6.3f, 0.058f, 0.42f};
    private static final int[] TONES = {0xFFFFF0E0, 0xFFE4F6FF, 0xFFF4F6E8, 0xFFF4E4D0}, BREATHS = {0xFFFF8A24, 0xFF9CE4FF, 0xFFE8F2FF, 0xFFC79460};
    static void lindworm(MagicMesh m, float t, float dur, float L, int tint) {
        float up = back(t / 7), gone = smooth((t - dur + 8) / 8), pitch = pitch(tint), ct = cos(pitch), st = sin(pitch), k = L / 14; if (gone > 0.99f) return;
        for (int i = 0; i < 3; i++) splat(m, 6.9f * k, 0.04f + 0.01f * i, (i - 1) * 3.2f * k, (4.4f - 0.4f * i) * ease(t / 5) * k, i * 2 + 1, i == 1 ? 0xFF3F7549 : 0xFF16301F, 0.95f * (1 - gone));
        float sink = -4.5f * (1 - up) - 3.0f * gone;
        PaintFigure.rest(); PaintFigure.COIL.draw(m, 7.4f * k, sink * 0.4f - 0.75f * k, 0, 0.098f * k, PI / 2, 0, -sink * 0.4f - 0.1f, 9, 0.3f, WHITE);
        for (int h = 0; h < 4; h++) {
            int o = h * 4; float z = NECKS[o] * k, x = NECKS[o + 1] * k - 0.6f, size = NECKS[o + 2] * k, bow = NECKS[o + 3], open = smooth((t - 5 - h * 0.8f) / 3) * (1 - smooth((t - dur + 13) / 5)), w = t * 0.16f + h * 1.7f, y = 0.5f * k + sink * (1 + 0.2f * h), turn = NECKS[o] > 0 ? -0.85f : 0.85f; if (h == 1 || h == 2) turn *= 0.80f;
            float kick = open * 0.06f * sin(t * 1.9f + h), sum = 0; PaintFigure.rest();
            for (int i = 0; i < 6; i++) { float b = (i < 3 ? -bow : bow * 1.15f) + 0.05f * sin(w - i * 0.7f); PaintFigure.bend(i, b, 0, 0.05f * sin(w * 0.8f + i)); sum += b; }
            PaintFigure.bend(6, -sum - pitch + 0.10f - 0.30f * smooth((5 - t) / 3) + kick, 0, 0); PaintFigure.bend(7, 0.10f + 0.62f * open, 0, 0);
            PaintFigure.NECK.draw(m, x, y, z, size, PI / 2 - turn, 0, -y - 0.4f, mix(-1, 9, clamp(t / 6)) - y, 0.8f, TONES[h]);
            if (open < 0.03f) continue;
            // where the mouth is: along the bent neck, then out of the head
            float a = 0, fx = 0, fy = 0; for (int i = 0; i < 6; i++) { a += (i < 3 ? -bow : bow * 1.15f) + 0.05f * sin(w - i * 0.7f); fx += sin(a) * 10 * size; fy += cos(a) * 10 * size; }
            float mx = x + (fx + 22 * size * ct) * cos(turn), my = y + fy + 22 * size * st - 0.02f, mz = z + (fx + 22 * size * ct) * sin(turn), far = Math.max(2, L - mx + 1.5f), side = (h - 1.5f) * 2.1f * k - mz, grow = ease((t - 5 - h * 0.8f) / 7);
            int c = 9; for (int i = 0; i < c; i++) { float f = i / (c - 1f) * grow, q = f * far; X[i] = mx + q * ct; Y[i] = Math.max(0.35f, my + q * st - f * f * (my - 1.9f) * (1 - clamp(st * 3)) + 0.12f * sin(f * 8 - t * 0.7f + h)); Z[i] = mz + side * f * (1.25f - 0.25f * f) + 0.16f * sin(f * 7 - t * 0.6f + h * 2); W[i] = (0.28f + 1.55f * f) * k * open; }
            float ex = X[c - 1], ey = Y[c - 1], ez = Z[c - 1]; int hue = BREATHS[h];
            if (h == 3) { for (int i = 0, q = m.some(28, 12); i < q; i++) { float f = frac(t * 0.06f + rnd(i, 31)), g = f * (c - 1.01f), b = i * 2.4f, r = (0.15f + 1.1f * f) * k; int j = (int) g; g -= j; float x1 = mix(X[j], X[j + 1], g), y1 = mix(Y[j], Y[j + 1], g) + sin(b) * r, z1 = mix(Z[j], Z[j + 1], g) + cos(b) * r; if (i % 2 == 0) m.sprite(SMOKE, false, x1, y1, z1, (0.55f + 1.1f * f) * k, b + f, alpha(i % 4 == 0 ? 0xFFB79A78 : 0xFF74451F, 0.8f * open * sin(PI * clamp(f + 0.1f)))); else { PaintFigure.rest(); for (int v = 0; v < 3; v++) PaintFigure.bend(v, b + t * 0.2f, b * 0.7f, i); chunk(m, i % 4 == 1 ? 0 : 1, x1, y1, z1, (0.026f + 0.040f * rnd(i, 32)) * k * open * smooth(f * 6)); } } } else stream(m, h == 0 ? PaintGrand.FIRE : h == 1 ? PaintGrand.ICE : PaintGrand.WIND, c, t * 2.4f, open);
            m.halo(mx, my, mz, -0.4f, 0.9f * k * open * (1 + 0.15f * sin(t * 2 + h)), alpha(hue, 0.55f)); m.sprite(SPARK, true, mx, my, mz, 0.8f * k * open, t * 0.3f, alpha(WHITE, 0.55f * open));
            for (int i = 0, q = m.some(9, 4); i < q; i++) {
                float f = frac(t * 0.07f + rnd(i, h)), at = f * (c - 1); int j = Math.min(c - 2, (int) at); float g = at - j, b = i * 2.4f + t * 0.3f, r = (0.3f + 1.2f * f) * k, x1 = mix(X[j], X[j + 1], g), y1 = mix(Y[j], Y[j + 1], g) + sin(b) * r * 0.7f, z1 = mix(Z[j], Z[j + 1], g) + cos(b) * r, on = open * sin(PI * f);
                if (h == 0) m.sprite(LICK, true, x1, y1, z1, 0.55f * k * on + 0.1f, 0.4f * sin(b), alpha(i % 2 == 0 ? 0xFFFFC83A : 0xFFFF6A0C, on)); else if (h == 1) m.streak(STREAK, true, x1, y1, z1, 0.9f, 0.1f * sin(b), 0.1f, 0.13f * k, alpha(0xFF5CBCF8, 0.4f * on), alpha(WHITE, on));
                else if (h == 2) m.streak(STREAK, true, x1, y1, z1, 1.5f, 0.3f * cos(b), -0.4f * sin(b), 0.07f, alpha(WHITE, 0), alpha(0xFFE8F2FF, on)); else { PaintFigure.rest(); for (int v = 0; v < 3; v++) PaintFigure.bend(v, b, b * 0.7f, i); chunk(m, i % 2, x1, y1, z1, 0.030f * k * on); }
            }
            if (grow > 0.9f && ey < 2.4f) { float f = frac(t * 0.13f + h * 0.3f); m.wave(ex, 0.1f, ez, 0, 1, 0, 2.0f * k, f, alpha(hue, 0.8f * open)); m.sprite(h == 0 ? SMOKE : CLOUD, false, ex, 0.7f, ez, (0.8f + f) * k, t * 0.1f, alpha(h == 3 ? 0xFFB79A78 : h == 0 ? 0xFF8A5A3C : 0xFFE4F4FF, 0.5f * open * (1 - f))); }
        }
        dust(m, 5.4f * k, 0, 0, 5.0f * k, clamp(t / 16), 0xFFB4C4A0, 16); m.wave(5.4f * k, 0.1f, 0, 0, 1, 0, 6 * k, clamp(t / 9), 0xFFA6D08C); spatter(m, 5.4f * k, 0.4f, 0, 4.6f * k, clamp(t / 13), 24, 6, 0xFF275036, 0xFFA6D08C);
    }

    // ------------------------------------------------------------------ Phantom Dragon Vouivre's Shout
    /** She hangs in the air ahead and to the side of the one who paints her. */
    static void vouivre(MagicMesh m, float t, float dur, int tint) {
        float in = clamp(t / 5), gone = smooth((t - dur + 9) / 9), left = 1 - gone, pitch = pitch(tint), ct = cos(pitch), st = sin(pitch), far = Math.max(2, reach(tint)), x = 9.2f, z = -5.4f, flap = sin(t * 0.42f), y = 1.5f + 0.22f * flap - 1.5f * gone, size = 0.084f, shout = smooth(t / 3) * (1 - smooth((t - 20) / 6)), aim = -0.66f;
        rays(m, x + 1.5f, y + 4, z, 6.0f * ease(t / 6), t, 0xFFC9A0F0, 0.7f * left); m.halo(x + 0.6f, y + 3.6f, z, 1.8f, 4.4f * ease(t / 5), alpha(0xFFB070E8, 0.30f * left));
        for (int i = 0; i < 3; i++) splat(m, x + 0.4f * i, 0.04f + 0.01f * i, z + 0.7f * (i - 1), (2.8f - 0.5f * i) * ease(t / 5), i * 2, i == 1 ? 0xFFF4F2FA : 0xFF3A1E48, 0.9f * left);
        PaintFigure.rest(); PaintFigure.bend(0, 0.16f - 0.35f * pitch + 0.16f * shout, 0, 0.04f * flap); PaintFigure.bend(1, -0.12f - 0.55f * pitch - 0.25f * shout + 0.05f * sin(t * 2.2f) * shout, 0, 0);
        float beat = 0.46f * flap, tip = 0.42f * sin(t * 0.42f - 0.9f); PaintFigure.bend(2, 0, 0.32f - 0.2f * flap, beat); PaintFigure.bend(3, 0, 0.18f - 0.2f * tip, tip); PaintFigure.bend(4, 0, -0.32f + 0.2f * flap, -beat); PaintFigure.bend(5, 0, -0.18f + 0.2f * tip, -tip);
        PaintFigure.bend(6, 0.30f + 0.1f * flap, 0, 0); PaintFigure.bend(7, 0.55f - 0.1f * flap, 0, 0); for (int i = 0; i < 4; i++) PaintFigure.bend(8 + i, i == 0 ? -0.75f : 0.32f + 0.08f * sin(t * 0.25f - i), 0.18f + 0.16f * sin(t * 0.2f - i * 0.8f), 0);
        PaintFigure.VOUIVRE.draw(m, x, y, z, size, PI / 2 + aim, 0, -9, mix(-1.5f, 9, in), 0.9f, alpha(WHITE, left));
        // the shout: from her mouth to the line the brush points along, then on to where it strikes
        float mx = x + 1.0f, my = y + 4.9f + 0.5f * st, mz = z + 1.6f, head = Math.min(far, 2.2f * t + 2), tail = Math.max(0, 4.4f * (t - 17)); int c = m.some(14, 8);
        if (tail < head - 0.5f && left > 0.05f) {
            for (int i = 0; i < c; i++) { float f = i / (c - 1f), s = mix(tail, head, f), on = smooth(s / 13), sx = s * ct, sy = 1.62f + s * st; X[i] = mix(mx, Math.max(mx, sx), on); Y[i] = mix(my, sy, on); Z[i] = mix(mz, 0, on); W[i] = (0.22f + 0.75f * smooth(s / 12)) * (1 + 0.10f * sin(s * 1.4f - t * 1.6f)); }
            float ex = X[c - 1], ey = Y[c - 1], ez = Z[c - 1], dx = ex - X[c - 2], dy = ey - Y[c - 2], dz = ez - Z[c - 2], d = Math.max(1e-3f, (float) Math.sqrt(dx * dx + dy * dy + dz * dz));
            stream(m, FLOW_PAINTING, VIOLET, c, 9, t * 2.6f, shout + 0.15f); for (int i = 0; i < c; i++) W[i] *= 0.45f; stream(m, FLOW_PAINTING, VIOLET, c, 7, t * 3.6f, 1);
            for (int i = 0; i < c; i++) m.point(X[i], Y[i], Z[i], W[i] * 1.5f, alpha(0xFFFFF4FF, 1)); m.ribbon(SOFT, true, 1, 0);
            for (int i = 0, n = m.some(6, 3); i < n; i++) { float f = frac(t * 0.05f + i / (float) n), at = f * (c - 1.01f); int j = (int) at; float g = at - j; m.wave(mix(X[j], X[j + 1], g), mix(Y[j], Y[j + 1], g), mix(Z[j], Z[j + 1], g), dx / d, dy / d, dz / d, 0.7f + 1.9f * f, 0.35f + 0.4f * f, alpha(i % 2 == 0 ? SHOUT : PLUM, 0.9f)); }      // rings of sound that ride along it
            if (head < far) { m.halo(ex, ey, ez, 0, 1.7f, alpha(PLUM, 0.6f)); m.sprite(SPARK, true, ex, ey, ez, 1.7f, t * 0.3f, alpha(WHITE, 0.95f)); }
        }
        m.halo(mx, my, mz, -0.3f, 1.2f * shout, alpha(SHOUT, 0.6f)); m.sprite(SPARK, true, mx, my, mz, 1.3f * shout, -t * 0.2f, alpha(WHITE, 0.8f * shout));
        for (int i = 0, n = m.some(14, 6); i < n; i++) { float f = frac(t * 0.022f + rnd(i, 1)), a = i * 2.4f + f * 3; m.streak(LEAF, false, x + cos(a) * 3.2f * rnd(i, 2), y + 5.5f * (1 - f), z + sin(a) * 3.4f, 0.22f * cos(a * 2), -0.3f, 0.22f * sin(a * 2), 0.11f, alpha(i % 3 == 0 ? 0xFFB482C6 : WHITE, left * sin(PI * f)), alpha(WHITE, left * sin(PI * f))); }
        for (int k = 0; k < 2; k++) for (int j = 0; j < 2; j++) { int q = 12; for (int i = 0; i < q; i++) { float f = i / (q - 1f), a = t * 0.35f + k * PI + f * 3.4f; m.point(cos(a) * (0.9f + 0.25f * f), 0.12f + 0.5f * f, sin(a) * (0.9f + 0.25f * f), (j == 0 ? 0.13f : 0.04f) * sin(PI * f), alpha(j == 0 ? 0xFFD8C4F0 : WHITE, 0.8f * left)); } m.ribbon(RIBBON, j == 1, 1, 0); }      // the wind of her wings carries the painter
    }
    /** Where the shout strikes: a burst of violet and white sound, 3.5 blocks wide. */
    static void shoutBurst(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), r = 3.3f * p, open = ease(t / 6), left = 1 - e * e;
        m.halo(0, 0, 0, 0, r * 1.2f * (1 - clamp(t / 9)), alpha(SHOUT, 0.75f)); m.sprite(SPARK, true, 0, 0, 0, r * (1.2f - e), t * 0.1f, alpha(WHITE, left));
        for (int q = 0; q < 2; q++) { int rows = 6, n = m.some(16, 9); float o = r * open * (q == 0 ? 0.92f : 0.66f); for (int i = 0; i <= rows; i++) for (int k = 0; k <= n; k++) { float a = k % n * TAU / n, b = PI * i / rows, w = 1 + 0.12f * sin(a * 3 + b * 4 + t * 0.4f); m.node(cos(a) * sin(b) * o * w, cos(b) * o * w, sin(a) * sin(b) * o * w, 2f * k / n + t * 0.06f * (q == 0 ? 1 : -1), (VIOLET + (i % 2 == 0 ? 0.26f : 0.74f)) / 4f, alpha(WHITE, left * (q == 0 ? 0.75f : 1))); } m.net(FLOW_PAINTING, false, n + 1); }
        for (int i = 0, n = m.some(18, 9); i < n; i++) { float a = i * 2.4f, up = -0.9f + 1.8f * rnd(i, 1), c = (float) Math.sqrt(1 - up * up), l = r * (0.8f + 0.8f * rnd(i, 2)) * open; m.streak(STREAK, true, cos(a) * c * l * 0.4f, up * l * 0.4f, sin(a) * c * l * 0.4f, cos(a) * c * l, up * l, sin(a) * c * l, r * 0.06f, alpha(WHITE, left), alpha(PLUM, 0)); }
        m.wave(0, 0, 0, 0, 1, 0, r * 1.5f, clamp(t / 10), SHOUT); m.wave(0, 0, 0, 1, 0, 0, r * 1.3f, clamp((t - 2) / 10), PLUM); m.wave(0, 0, 0, 0, 0, 1, r * 1.3f, clamp((t - 3) / 10), WHITE); spatter(m, 0, 0, 0, r * 1.2f, e, 24, 5, 0xFF6A349E, 0xFFF0D4FF);
    }

    // ------------------------------------------------------------------ Souterrain Giant
    /** He rises behind the spot, his face to the one who called him, and brings both fists down on it at 20, 40 and 60 ticks. */
    static void earthGiant(MagicMesh m, float t, float dur, float L) {
        float in = back((t - 1) / 12), gone = smooth((t - dur + 10) / 10), size = 0.128f, back = 5.1f, x = L + back;
        for (int i = 0; i < 4; i++) splat(m, i < 2 ? L : x, 0.04f + 0.01f * i, 0, (i % 2 == 0 ? 4.6f : 3.0f) * ease(t / 7), i * 1.3f, i % 2 == 0 ? 0xFF3A1E0E : 0xFF74451F, 1 - gone);
        float beat = 0, since = 99; for (int k = 0; k < 3; k++) { float at = 20 + k * 20, d = t - at; float lift = smooth((d + 15) / 9), down = clamp((d + 3.5f) / 3.5f); if (d > -15 && d < 5) beat = d < 0 ? mix(0, 1, lift) - (down * down) * 2.0f * lift : -1; else if (d >= 5 && d < 12 || k == 2 && d >= 5) beat = -1 + smooth((d - 5) / 8); if (d >= 0) since = d; }
        // beat: 0 at rest, 1 fists over the head, -1 fists on the ground
        float high = clamp(beat), low = clamp(-beat), shake = since < 7 ? 0.10f * (1 - since / 7) : 0, y = 0.9f + mix(-8.5f, 0, in) - 7 * gone + 0.10f * sin(t * 0.1f);
        PaintFigure.rest(); PaintFigure.bend(0, 0.10f - 0.28f * high + 0.62f * low, 0.05f * sin(t * 0.08f) * (1 - low), 0); PaintFigure.bend(1, 0.10f + 0.12f * high - 0.30f * low, 0.12f * sin(t * 0.09f) * (1 - low), 0);
        for (int s = 1; s >= -1; s -= 2) { int j = s > 0 ? 2 : 5; PaintFigure.bend(j, -0.55f - 2.05f * high - 0.50f * low, 0, s * (0.42f - 0.30f * high - 0.62f * low)); PaintFigure.bend(j + 1, -0.75f - 0.35f * high + 0.45f * low, 0, s * -(0.30f + 0.28f * high)); }
        PaintFigure.EARTH_GIANT.draw(m, x + shake * sin(t * 9), y, shake * cos(t * 7), size, -PI / 2, 0, -y - 0.3f, 12, 0.6f, WHITE);
        slabs(m, x, 0.1f, 0, 2.7f, 0.125f, in * (1 - gone), 12, 4); spatter(m, x, 0.6f, 0, 5.4f, clamp(t / 16), 26, 4, MUD, CLAY); rubble(m, x, 0.2f, 0, 5.4f, 5.4f, t, 20, 14, 3); dust(m, x, 0, 0, 5.4f, clamp(t / 18), 0xFFB79A78, 14);
        for (int i = 0, n = m.some(12, 5); i < n; i++) { float f = frac(t * 0.05f + rnd(i, 11)), a = i * 2.4f; m.sprite(SOFT, false, x - 0.8f + cos(a) * 1.9f, mix(5.0f, 0.1f, f * f) + y - 0.9f, sin(a) * 2.7f, 0.15f, 0, alpha(MUD, (1 - gone) * in)); }      // it drips
        if (high > 0.05f) for (int s = -1; s <= 1; s += 2) for (int j = 0; j < 2; j++) { int q = 8; for (int i = 0; i < q; i++) { float f = i / (q - 1f), a = 2.4f - 1.1f * f * high; m.point(x + 1.0f - cos(a - 1.2f) * 2.4f, y + 4 + sin(a) * 4.6f, s * 1.5f, (j == 0 ? 0.42f : 0.12f) * sin(PI * f), alpha(j == 0 ? CLAY : 0xFFFFF0D0, 0.55f * high)); } m.ribbon(SOFT, false, 1, 0); }
        if (since < 20) { impact(m, L, 0, 0, 4.0f, since, 0xFFFFA850, 0xFFFFF0D0); spatter(m, L, 0.4f, 0, 5.0f, clamp(since / 14), 24, (int) t / 20, MUD, CLAY); rubble(m, L, 0.2f, 0, 5.0f, 3.6f, since, 15, 10, 6); slabs(m, L, 0.05f, 0, 3.3f, 0.10f, back2(since) * (1 - gone), 10, 9); }
    }
    private static float back2(float since) { return PaintGrand.back(since / 3) * (1 - smooth((since - 12) / 7)); }

    // ------------------------------------------------------------------ Twilight of Valhalla
    /** The hall is painted from the ground up in 1.5 s and one can see out between its pillars; at 60 ticks its blessing begins and it shines. {@code r} = how far the blessing reaches. */
    static void twilight(MagicMesh m, float t, float dur, float r) {
        float in = clamp(t / 30), left = 1 - smooth((t - dur + 16) / 16), size = r / 47, tall = 134 * size, wake = smooth((t - 58) / 8) * left, dawn = clamp((t - 60) / 24), top = (in < 1 ? tall * in : tall * 1.1f) * (left < 1 ? left * left : 1);
        m.sign(SIGIL_DAWN, true, 0, 0.05f, 0, 0, 1, 0, r * ease(t / 12), t * 0.008f, alpha(GOLD, (0.35f + 0.45f * wake) * left));
        for (int i = 0; i < 4; i++) splat(m, (i % 2 == 0 ? 1 : -1) * r * 0.8f * ease(t / 8), 0.03f + 0.005f * i, (i < 2 ? 1 : -1) * r * 0.8f * ease(t / 8), r * 0.42f * ease(t / 9), i * 1.7f, i % 2 == 0 ? 0xFF2F885A : 0xFFF2E8CA, 0.9f * left);
        PaintFigure.rest(); PaintFigure.HALL.draw(m, 0, 0, 0, size, 0, 0, -9, top, 1.2f, WHITE);
        if (in < 1) for (int i = 0; i < 4; i++) { float a = i * PI / 2, q = r * 0.92f; for (int j = 0; j < 6; j++) { float f = j / 5f; m.point(cos(a) * q - sin(a) * q * (2 * f - 1), top, sin(a) * q + cos(a) * q * (2 * f - 1), 0.30f, alpha(PALE, 0.9f)); } m.ribbon(SOFT, true, 1, 0); }      // the edge of the paint as it climbs
        int n = m.some(4, 2);
        for (int i = 0; i < n; i++) {      // shield-maidens, one before each side, facing outwards; they come down when the walls stand
            float here = smooth((t - 16 - i * 4) / 12) * left; if (here < 0.03f) continue;
            float a = i * PI / 2, q = r * 1.32f, w = t * 0.35f + i * 1.3f, y = 0.9f + 0.22f * sin(w * 0.5f) + 5.5f * (1 - here), x = sin(a) * q, z = cos(a) * q, flap = sin(w), ready = wake * 0.35f;
            PaintFigure.rest(); PaintFigure.bend(0, 0.08f, 0, 0); PaintFigure.bend(1, 0.22f + 0.05f * flap, 0, 0); PaintFigure.bend(2, 0, 0.25f * sin(t * 0.05f + i), 0); PaintFigure.bend(3, -0.30f - ready, 0, 0.12f); PaintFigure.bend(4, -0.55f, 0.55f, -0.10f); PaintFigure.bend(5, 0, -0.30f - 0.15f * flap, 0.30f * flap); PaintFigure.bend(6, 0, 0.30f + 0.15f * flap, -0.30f * flap);
            PaintFigure.MAIDEN.draw(m, x, y, z, 0.056f * r / 6, a, 0, -9, 9, 0.5f, alpha(WHITE, here)); m.halo(x, y + 2, z, 0.8f, 1.7f, alpha(GOLD, 0.28f * here));
        }
        for (int i = 0, c = m.some(28, 12); i < c; i++) { float a = i * 2.4f, q = r * (1.02f + 0.30f * rnd(i, 7)), up = PaintGrand.back((t - 14 - i * 0.5f) / 8) * left; if (up > 0.02f) m.sign(PAINT_SPLASH, false, cos(a) * q, 0.10f + 0.10f * rnd(i, 8), sin(a) * q, 0.3f * cos(a), 1, 0.3f * sin(a), (0.24f + 0.16f * rnd(i, 9)) * up, i, i % 4 == 0 ? 0xFF8CE6FF : i % 4 == 1 ? 0xFF2C6832 : 0xFF2A6CD8); }      // blue roses of paint at its foot
        for (int i = 0, c = m.some(18, 8); i < c; i++) { float f = frac(t * 0.008f + rnd(i, 3)), a = i * 2.4f + f, q = r * (0.4f + 1.3f * rnd(i, 4)), on = sin(PI * f) * left * smooth(t / 20); m.streak(LEAF, false, cos(a) * q, tall * 0.62f * (1 - f), sin(a) * q, 0.26f * cos(a * 3 + f * 9), -0.16f, 0.26f * sin(a * 3 + f * 9), 0.12f, alpha(WHITE, on), alpha(PALE, on)); }
        if (wake < 0.02f) return;
        m.halo(0, tall * 0.45f, 0, 2, r * 1.5f, alpha(GOLD, 0.16f * wake)); rays(m, 0, tall * 0.72f, 0, r * 1.7f, t, GOLD, 0.55f * wake);
        for (int i = 0, c = m.some(26, 10); i < c; i++) { float f = frac(t * 0.028f + rnd(i, 5)), a = i * 2.4f, q = r * (0.25f + 0.70f * rnd(i, 6)), y = 5.0f * f, on = sin(PI * f) * wake; m.streak(STREAK, true, cos(a) * q, y, sin(a) * q, 0, 0.7f, 0, 0.05f, alpha(GOLD, 0), alpha(PALE, on)); m.sprite(SPARK, true, cos(a) * q, y + 0.7f, sin(a) * q, 0.14f, 0, alpha(WHITE, on)); }      // its blessing rises through the floor
        if (dawn < 1) { m.wave(0, 0.2f, 0, 0, 1, 0, r * 1.9f, dawn, PALE); m.wave(0, 0.5f, 0, 0, 1, 0, r * 1.5f, clamp((t - 64) / 24), GOLD); m.halo(0, 3, 0, 1, r * 1.3f * (1 - dawn), alpha(PALE, 0.35f)); }
        sparks(m, 0, 0.2f, 0, r, tall * 0.7f, t, 20, PALE, wake);
    }
}
