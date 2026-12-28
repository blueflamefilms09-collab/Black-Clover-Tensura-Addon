package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** The other pages of the Dark grimoire, in the materials of DarkSpells (black that swallows the light, a thin violet edge): arms, afterimages, a lance, a mantle, a snare, a wave, a maw, a pit, a falling moon. */
final class DarkTwoSpells extends MagicArt {
    private static final String[] PAGES = {"shadow_embrace", "dark_cloaked_afterimage", "umbral_lance", "gloom_cloak", "void_snare", "dark_cloaked_crossing_slash", "midnight_wave", "devouring_shade",
            "crescent_barrage", "abyssal_pit", "eclipse_fall"};
    private static final int EMBRACE = 0, AFTER = 1, LANCE = 2, GLOOM = 3, SNARE = 4, CROSSING = 5, WAVE = 6, DEVOUR = 7, BARRAGE = 8, PIT = 9, ECLIPSE = 10;
    private static final int BLACK = 0xFF07040D, INK = 0xFF150B26, DEEP = 0xFF3A1C78, VIOLET = 0xFF9A5CFF, PALE = 0xFFE6D4FF, VOID = 0xFF0B0418;
    private static final int KIT = NAMES.length - 1;
    private static final PaintFigure HAND = new PaintFigure("dark2_hand", KIT), MAN = new PaintFigure("dark2_man", KIT), SPEAR = new PaintFigure("dark2_lance", KIT), MAW = new PaintFigure("dark2_maw", KIT), MOONBLOCKS = new PaintFigure("dark2_moon", KIT);
    private static final float[] SEE = new float[10];
    @Override String[] pages() { return PAGES; }

    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        switch (spell) {
            case AFTER -> afterimage(m, t, dur, len, p);
            case LANCE -> lance(m, t, dur, len, p);
            case SNARE -> snare(m, t, dur, len, p);
            case CROSSING -> crossing(m, t, dur, len, p);
            case WAVE -> midnight(m, t, dur, len, p);
            case DEVOUR -> devour(m, t, dur, len, p);
            case BARRAGE -> barrage(m, t, dur, len, p);
            default -> { return false; }
        }
        return true;
    }

    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        switch (spell) {
            case EMBRACE -> embrace(m, t, dur, r);
            case PIT -> pit(m, t, dur, r);
            case ECLIPSE -> eclipse(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }

    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        switch (spell) {
            case LANCE -> pinned(m, t, dur, p);
            case GLOOM -> mantle(m, t, dur, p);
            default -> { return false; }
        }
        return true;
    }

    // ------------------------------------------------------------------ shared pieces
    /** The edge of a blade of darkness along X, Y, Z (n points): a wide deep glow, a violet line, a pale hair. */
    private static void edge(MagicMesh m, int n, float half, float left) {
        if (left < 0.04f) return;
        for (int o = 0; o < 3; o++) {
            for (int i = 0; i < n; i++) { float f = i / (n - 1f); m.point(X[i], Y[i], Z[i], half * (o == 0 ? 3.2f : o == 1 ? 1 : 0.38f) * (0.12f + 0.88f * sin(PI * f)), alpha(o == 0 ? DEEP : o == 1 ? VIOLET : PALE, left * (o == 0 ? 0.65f : 1))); }
            m.ribbon(o == 0 ? SOFT : RIBBON, o == 2, o == 0 ? 0 : 2, 0.5f);
        }
    }

    /** A square flake of darkness, the debris of everything here. */
    private static void flake(MagicMesh m, float x, float y, float z, float s, float turn, int i) {
        stone(m, x, y, z, s, turn + i, turn * 1.3f + i * 2, BLACK, i % 3 == 0 ? 0xFF7A4AD8 : 0xFF241247);
    }

    /** A flat black blot on the ground with a soft edge. */
    private static void blot(MagicMesh m, float x, float y, float z, float half, float left) { m.sign(SOFT, false, x, y, z, 0, 1, 0, half, 0, alpha(BLACK, left)); }

    /** A thin ring flat on the ground. */
    private static void floorRing(MagicMesh m, float x, float y, float z, float r, float wide, int c, float left) {
        if (r < 0.05f || left < 0.03f) return;
        m.ring(0, Math.max(0.01f, r - wide), alpha(c, 0)); m.ring(0, r, alpha(c, left)); m.ring(0, r + wide * 0.4f, alpha(c, 0));
        m.turned(SOFT, false, x, y, z, 0, 1, 0, 30, 0, 0, 0.5f, 0.5f, 0, EVEN);
    }

    /** A straight razor cut from its middle: u its length, w across it (both unit). {@code drawn} 0..1 how far it has run. */
    private static void razor(MagicMesh m, float x, float y, float z, float ux, float uy, float uz, float wx, float wy, float wz, float half, float wide, float drawn, float left) {
        if (drawn <= 0.02f || left < 0.03f) return;
        int n = 8;
        for (int i = 0; i <= n; i++) {
            float f = i / (float) n * drawn, a = (2 * f - 1) * half, w = wide * (float) Math.pow(Math.max(0, sin(PI * f)), 0.7f), px = x + ux * a, py = y + uy * a, pz = z + uz * a;
            m.node(px - wx * w, py - wy * w, pz - wz * w, 0.4f, 0.4f, alpha(DEEP, left)); m.node(px, py, pz, 0.4f, 0.4f, alpha(BLACK, left)); m.node(px + wx * w, py + wy * w, pz + wz * w, 0.4f, 0.4f, alpha(INK, left));
        }
        m.net(MOON, false, 3);
        for (int side = -1; side <= 1; side += 2) {
            for (int i = 0; i <= n; i++) { float f = i / (float) n * drawn, a = (2 * f - 1) * half, w = wide * (float) Math.pow(Math.max(0, sin(PI * f)), 0.7f) * side; X[i] = x + ux * a + wx * w; Y[i] = y + uy * a + wy * w; Z[i] = z + uz * a + wz * w; }
            edge(m, n + 1, wide * 0.22f, left);
        }
    }

    // ------------------------------------------------------------------ Shadow Embrace: a void opens round you and great arms of darkness rise out of its rim and close over the field
    private static void embrace(MagicMesh m, float t, float dur, float r) {
        float come = ease(t / 8), left = 1 - smooth((t - dur + 10) / 10), on = come * left; if (on < 0.02f) return;
        float beat = t % 20, squeeze = beat < 8 ? sin(PI * beat / 8) : 0;                                    // it hurts every twenty ticks: the arms clench
        blot(m, 0, 0.02f, 0, r * 1.18f * come, 0.85f * on); blot(m, 0, 0.025f, 0, r * 0.7f * come, 0.9f * on);
        for (int o = 0; o < 2; o++) {                                                                       // the torn rim of the void
            for (int i = 0; i <= 40; i++) { float a = TAU * i / 40, q = r * come * (0.96f + 0.07f * rnd(i % 40, 3) + 0.02f * sin(t * 0.3f + i)); m.point(cos(a) * q, 0.07f, sin(a) * q, o == 0 ? 0.42f : 0.07f, alpha(o == 0 ? DEEP : VIOLET, on)); }
            m.ribbon(o == 0 ? SOFT : RIBBON, false, o == 0 ? 0 : 3, 0.5f);
        }
        int n = m.some(7, 5);
        float size = 0.105f * r / 7;
        for (int i = 0; i < n; i++) {
            float a = TAU * i / n + 0.12f, rise = ease((t - 0.7f * i) / 11) * left, close = ease((t - 8 - 0.5f * i) / 12);
            if (rise < 0.03f) continue;
            float q = r * 0.8f, x = cos(a) * q, z = sin(a) * q, sway = sin(t * 0.13f + i * 1.9f);
            PaintFigure.rest();
            PaintFigure.bend(0, 0, 0, 0.07f * sway);
            PaintFigure.bend(1, 0.1f + 0.45f * close + 0.18f * squeeze, 0, 0);
            PaintFigure.bend(2, -0.15f + 0.75f * close + 0.3f * squeeze + 0.06f * sway, 0, 0);
            PaintFigure.bend(3, 0.1f + 0.7f * close + 0.3f * squeeze, 0, 0);
            PaintFigure.bend(4, 0, 0, 0.35f - 0.5f * close);
            float tip = -0.08f + 0.3f * close + 0.1f * squeeze;
            HAND.draw(m, x, -5.4f * (size / 0.105f) * (1 - rise), z, size * (1 + 0.1f * rnd(i, 2)), (float) Math.atan2(-cos(a), -sin(a)), tip, 0.05f, 99, 0.25f, 0xFFFFFFFF);
            for (int o = 0; o < 2; o++) {                                                                   // the dark it stands in, licking up its wrist
                for (int j = 0; j <= 9; j++) { float f = j / 9f, b = a + (o == 0 ? 0.14f : -0.14f) * (1 - f) + 0.05f * sin(f * 7 - t * 0.5f + i), h = 2.3f * f * rise, d = q + (o == 0 ? 0.35f : -0.35f) * (1 - f) - 0.5f * f * close; m.point(cos(b) * d, h, sin(b) * d, (o == 0 ? 0.3f : 0.22f) * (1 - f), alpha(o == 0 ? DEEP : BLACK, on * (1 - f * f))); }
                m.ribbon(LICK, false, 1.3f, -t * 0.08f + i * 0.3f + o * 0.5f);
            }
            blot(m, x, 0.04f, z, 1.4f * rise, 0.9f * on);
        }
        for (int i = 0, k = m.some(30, 12); i < k; i++) {                                                   // the magicules drawn out of them
            float f = frac(t * 0.035f + rnd(i, 5)), a = i * 2.4f + f * 1.6f, q = r * (1 - f) * 0.95f + 0.8f, y = 0.15f + (0.4f + 1.1f * rnd(i, 6)) * sin(PI * f);
            m.streak(SPARK, true, cos(a) * q, y, sin(a) * q, cos(a) * 0.55f, -0.05f, sin(a) * 0.55f, 0.075f, alpha(PALE, on * sin(PI * f)), alpha(VIOLET, 0));
        }
        floorRing(m, 0, 0.09f, 0, mix(r, 1.0f, clamp(beat / 10)), 0.7f, VIOLET, on * (1 - clamp(beat / 10)));
    }

    // ------------------------------------------------------------------ Afterimage: three black swordsmen left standing along the cut, each breaking into flakes after the other
    private static void afterimage(MagicMesh m, float t, float dur, float len, float p) {
        float left = 1 - smooth((t - 0.75f * dur) / (0.25f * dur)), gy = -1;
        for (int i = 0; i < 3; i++) {
            float born = i * 0.7f; if (t < born) continue;
            float x = i == 0 ? 0.1f : len * (i == 1 ? 0.36f : 0.66f), z = (i == 0 ? -0.95f : i == 1 ? 1.1f : -0.8f) * p, gone = clamp((t - born - 0.38f * dur) / (0.45f * dur)), s = 0.0585f * p;
            PaintFigure.rest();
            if (i == 0) { PaintFigure.bend(2, 0.9f, 0, -0.35f); PaintFigure.bend(3, -0.7f, 0, 0.3f); PaintFigure.bend(4, -0.55f, 0, 0); PaintFigure.bend(5, 0.6f, 0, 0); }             // gathering: blade drawn back
            else if (i == 1) { PaintFigure.bend(2, 1.35f, 0, -0.9f); PaintFigure.bend(3, 0.5f, 0, 0.5f); PaintFigure.bend(4, 0.85f, 0, 0); PaintFigure.bend(5, -0.8f, 0, 0); }         // at full stride
            else { PaintFigure.bend(2, -1.45f, 0.5f, -0.15f); PaintFigure.bend(3, 0.8f, 0, 0.35f); PaintFigure.bend(4, -0.8f, 0, 0); PaintFigure.bend(5, 0.75f, 0, 0); }                 // the cut thrown through
            PaintFigure.bend(1, -0.25f, 0, 0);
            float from = gone * 2.4f * p - 0.3f;
            if (gone < 1) MAN.draw(m, x, gy, z, s, PI / 2, 0.22f + 0.1f * i, from, 99, 0.3f, 0xFFFFFFFF);
            for (int o = 0; o < 2; o++) {                                                                   // the smear it was pulled out of
                for (int j = 0; j <= 8; j++) { float f = j / 8f; m.point(x - (0.4f + 1.6f * f) * p, gy + (o == 0 ? 1.45f : 0.7f) * p, z + 0.1f * sin(f * 6 - t), (o == 0 ? 0.34f : 0.26f) * p * (1 - f), alpha(o == 0 ? DEEP : BLACK, (1 - gone) * (1 - f) * left)); }
                m.ribbon(LICK, false, 1.2f, -t * 0.15f + i * 0.4f + o * 0.5f);
            }
            for (int j = 0, n = m.some(16, 6); j < n && gone > 0; j++) {                                    // flakes lifting off where it breaks up
                float f = clamp(gone * 1.5f - 0.5f * rnd(j, i + 3)); if (f <= 0 || f >= 1) continue;
                flake(m, x - 0.9f * f * p + (rnd(j, 7) - 0.5f) * 0.6f, gy + 1.9f * p * rnd(j, i) + 0.8f * f, z + (rnd(j, 9) - 0.5f) * 0.9f * p, 0.085f * p * (1 - f), t * 0.3f, j);
            }
        }
        float go = ease(t / 3.5f), end = Math.max(0.6f, len - 0.4f), snap = smooth((t - 4) / 2) * (1 - smooth((t - 0.7f * dur) / (0.3f * dur)));
        for (int o = -1; o <= 1; o += 2) { for (int i = 0; i <= 12; i++) { float f = i / 12f; m.point(mix(-0.4f, end, f * go), -0.9f, o * 0.95f * p * (1 - 0.6f * f), 0.26f * p * sin(PI * clamp(f * 0.9f + 0.05f)), alpha(BLACK, left)); } m.ribbon(LICK, false, 2.5f, -t * 0.18f); }      // the ground scored by both feet
        for (int i = 0; i <= 14; i++) { float f = i / 14f; X[i] = mix(-0.3f, end, f * go); Y[i] = -0.1f + 0.12f * f; Z[i] = 0.05f; }
        edge(m, 15, 0.11f * p, left);                                                                       // the straight cut
        if (snap > 0) razor(m, len * 0.66f + 0.9f, -0.05f, 0, 0, 0.26f, 0.966f, 0, 0.966f, -0.26f, 2.4f * p, 0.2f * p * snap, ease((t - 4) / 2), snap);       // and where it lands, one cut across
        if (t < 4) m.halo(0.2f, -0.2f, -0.4f, 0.4f, 1.4f * p, alpha(VIOLET, 0.8f * (1 - t / 4)));
    }

    // ------------------------------------------------------------------ Umbral Lance: a long barbed spear of night thrown from the shoulder, four splinters circling its head
    private static void lance(MagicMesh m, float t, float dur, float len, float p) {
        float s = 0.125f * p, tip = Math.min(len, 2.6f + 1.6f * t), left = 1 - smooth((t - dur + 4) / 4), in = ease(t / 5);
        float x = tip - 29 * s, z = 0.95f * (1 - in), y = 1.3f * sin(PI * clamp(tip / len)) + 0.35f * in - 0.2f * clamp(tip / len);   // it flies high, over the caster's head, and comes down on the foe
        if (left > 0.3f) {
            PaintFigure.rest(); PaintFigure.bend(0, 0, 0, t * 0.55f);
            SPEAR.draw(m, x, y, z, s * ease(0.35f + t / 3), PI / 2, 0, -99, 99, 0.1f, 0xFFFFFFFF);
        }
        for (int i = 0; i < 4; i++) {                                                                       // splinters wheeling round the head: it reads from behind
            float a = i * TAU / 4 + t * 0.7f, q = 1.85f * p * in + 0.15f, cy = cos(a), cz = sin(a);
            point3(m, x + 1.2f * p, y + cy * q, z + cz * q, 1.3f * p, -cy * 0.28f, -cz * 0.28f, 0.24f * p * left, 0.18f * p * left, 0.2f, 0.45f, 4, a, VOID, DEEP, left);
            for (int j = 0; j <= 8; j++) { float f = j / 8f, b = a - f * 1.9f, back = f * Math.min(3.4f, x - 0.8f); m.point(x + 1.2f * p - back, y + cos(b) * q, z + sin(b) * q, 0.18f * p * (1 - f), alpha(j < 2 ? VIOLET : DEEP, left * (1 - f) * in)); }
            m.ribbon(RIBBON, false, 1.5f, -t * 0.1f);
        }
        for (int i = 0; i < 4; i++) {                                                                       // the head: four broad blades of darkness in a cross, seen whole from behind
            float a = i * TAU / 4 + 0.785f + t * 0.3f, cy = cos(a), cz = sin(a), q = 2.7f * p * in + 0.1f, hx = tip - 1.4f * p;
            point3(m, hx, y, z, -1.0f * p, cy * q, cz * q, 0.8f * p * left, 0.3f * p * left, 0.25f, 0.3f, 4, a, VOID, DEEP, left);
            X[0] = hx + 0.3f * p; Y[0] = y + cy * 0.3f * p; Z[0] = z + cz * 0.3f * p; X[1] = hx - 0.1f * p; Y[1] = y + cy * q * 0.6f; Z[1] = z + cz * q * 0.6f; X[2] = hx - 0.6f * p; Y[2] = y + cy * q; Z[2] = z + cz * q; edge(m, 3, 0.2f * p, left);
        }
        m.orb(MOON, false, tip - 1.5f * p, y, z, 0.6f * p * in * left, 0, BLACK, EVEN, 12); m.halo(tip - 1.5f * p, y, z, 0.6f * p, 1.9f * p, alpha(VIOLET, 0.7f * left * in));
        float back = Math.min(9, x - 1.0f);
        if (back > 0.5f) for (int o = 0; o < 2; o++) {                                                      // the banner of black it drags
            for (int i = 0; i <= 16; i++) { float f = i / 16f; m.point(x - 1.2f * p - back * f, y + 0.18f * f * sin(f * 11 - t * 1.3f + o * 3), z + 0.18f * f * cos(f * 9 - t + o), (o == 0 ? 0.85f : 0.5f) * p * (1 - f), alpha(o == 0 ? DEEP : BLACK, left * (1 - f * f))); }
            m.ribbon(LICK, false, 2.2f, -t * 0.2f + o * 0.4f);
        }
        for (int i = 0; i <= 14; i++) { float f = i / 14f; X[i] = tip - 2.2f * p - Math.max(0, back) * 0.6f * f; Y[i] = y; Z[i] = z; }
        if (back > 0.5f) edge(m, 15, 0.06f * p, left);
        for (int i = 0, n = (int) (len / 3.0f); i < n; i++) {                                                // the air torn open behind it: tall fins of black peel to both sides, a wake you can see from behind
            float at = 3.4f + i * 3.0f, age = (t - (at - 2.6f) / 1.6f) / 10; if (age <= 0 || age >= 1) continue;
            float out = (0.55f + 2.9f * ease(age)) * p, fade = 1 - age * age, tall = (0.7f + 1.0f * ease(age * 2)) * p;
            for (int side = -1; side <= 1; side += 2) {
                for (int j = 0; j <= 7; j++) { float f = j / 7f; X[j] = at + 1.4f - 2.2f * f * f; Y[j] = -1.25f + (1.25f + tall) * f; Z[j] = side * (out * (0.7f + 0.45f * sin(PI * f * 0.75f))); }
                for (int j = 0; j <= 7; j++) m.point(X[j], Y[j], Z[j], 0.46f * p * fade * sin(PI * (0.06f + 0.86f * j / 7f)), alpha(BLACK, fade));
                m.ribbon(LICK, false, 1, i * 0.37f);
                edge(m, 8, 0.11f * p, fade);
            }
        }
        for (int i = 0, n = m.some(16, 7); i < n; i++) { float born = i * 0.8f, age = (t - born) / 7; if (age <= 0 || age >= 1) continue; float at = Math.min(len, 1.6f * born); flake(m, at, (rnd(i, 3) - 0.5f) * 1.1f - 0.5f * age, (rnd(i, 4) - 0.5f) * 1.4f, 0.11f * p * (1 - age), t * 0.4f, i); }
        float e = t / 7;                                                                                    // the throw: the air bursts to both sides
        if (e < 1) {
            ripple(m, 2.2f, -0.05f, 0, 1, 0, 0, 2.5f * p, clamp(0.12f + e), VIOLET);
            for (int side = -1; side <= 1; side += 2) for (int k = 0; k < 3; k++) {
                float a = (k - 1) * 0.42f, q = (1.7f + 1.4f * ease(e)) * p * (k == 1 ? 1.15f : 0.8f), fade = 1 - e * e;
                point3(m, 1.9f, sin(a) * 0.5f, side * cos(a) * 0.5f, -0.5f * q * 0.4f, sin(a) * q, side * cos(a) * q, 0.17f * p * fade, 0.1f, 0.25f, 0.35f, 4, k, VOID, DEEP, fade);
            }
            m.halo(2.2f, 0, 0, 0.5f, 1.3f * p, alpha(VIOLET, 0.6f * (1 - e)));
        }
    }

    /** What the lance leaves: the spear driven down through the foe into its own shadow, coils of black round the legs holding it slow. */
    private static void pinned(MagicMesh m, float t, float dur, float p) {
        float s = p / 0.4f, e = t / dur, in = ease(t / 3), left = 1 - smooth((e - 0.7f) / 0.3f);
        float drop = 2.2f * (1 - in), tilt = 1.22f;
        if (left > 0.3f) {                                                                                  // tip in the ground, the tail high over the head
            PaintFigure.rest(); PaintFigure.bend(0, 0, 0, 0.6f);
            SPEAR.draw(m, -0.22f * s, 0.95f * s + drop, 0, 0.098f * s, 0.5f, tilt, -0.95f, 99, 0.15f, 0xFFFFFFFF);
        }
        blot(m, 0.3f * s, -0.93f, 0.15f * s, 1.9f * s * in, 0.95f * left);
        floorRing(m, 0, -0.9f, 0, 1.55f * s * in, 0.35f, VIOLET, left);
        for (int o = 0; o < 3; o++) {                                                                       // the coils that slow
            for (int pass = 0; pass < 2; pass++) {
                for (int i = 0; i <= 24; i++) { float f = i / 24f, a = o * TAU / 3 + f * 6.6f + t * 0.16f, q = (1.25f - 0.75f * ease((t - 2) / 5)) * s * (1 - 0.25f * f), h = -0.92f + f * 1.25f * s * ease((t - 1) / 5); m.point(cos(a) * q, h, sin(a) * q, (pass == 0 ? 0.13f : 0.085f) * s * sin(PI * (0.04f + 0.9f * f)), alpha(pass == 0 ? VIOLET : BLACK, left)); }
                m.ribbon(RIBBON, false, 3, -t * 0.08f);
            }
        }
        for (int i = 0, n = m.some(9, 6); i < n; i++) {                                                     // thorns of its shadow jump up round the pinned one
            float a = i * TAU / n + 0.2f, q = (0.95f + 0.35f * rnd(i, 4)) * s, hi = (0.9f + 0.9f * rnd(i, 6)) * s * ease((t - 1 - 0.3f * i) / 3) * (1 - 0.8f * smooth((e - 0.5f) / 0.5f));
            if (hi < 0.1f) continue;
            point3(m, cos(a) * q, -0.95f, sin(a) * q, cos(a) * hi * 0.4f, hi, sin(a) * hi * 0.4f, 0.19f * s * left, 0.22f * s * left, 0.15f, 0.5f, 4, a, VOID, DEEP, left);
        }
        float h = t / 7;
        if (h < 1) {
            m.facing(0, 0, 0, SEE);
            for (int i = 0; i < 8; i++) { float a = i * TAU / 8 + 0.4f, c = cos(a), d = sin(a), cx = SEE[3] * c + SEE[6] * d, cy = SEE[4] * c + SEE[7] * d, cz = SEE[5] * c + SEE[8] * d, q = (0.7f + 1.5f * ease(h) + 0.5f * (i % 2)) * s; point3(m, cx * 0.15f, cy * 0.15f, cz * 0.15f, cx * q, cy * q, cz * q, 0.14f * s * (1 - h), 0.1f * s, 0.2f, 0.35f, 4, i, VOID, DEEP, 1 - h * h); }
            m.light(0, 0, 0, 1.3f * s * (1 - h), VIOLET, 1 - h);
        }
        for (int i = 0, n = m.some(14, 6); i < n; i++) { float a = i * 2.4f, q = (0.4f + 1.6f * ease(e * 2)) * s * (0.5f + rnd(i, 2)), y = -0.9f + 3.4f * e * (1 - e) * (0.4f + rnd(i, 5)); flake(m, cos(a) * q, y, sin(a) * q, 0.1f * s * left * (1 - e), e * 9, i); }
    }

    // ------------------------------------------------------------------ Gloom Cloak: a ragged mantle of darkness falls from the shoulders and streams round the legs
    private static void mantle(MagicMesh m, float t, float dur, float p) {
        float come = ease(t / 9), left = 1 - smooth((t - dur + 12) / 12); if (left < 0.03f) return;
        float turn = t * 0.035f;
        for (int k = 0; k < 6; k++) {                                                                       // six lengths of cloak with gaps between, their hems torn: the body shows through
            float a0 = TAU * k / 6 + turn, far = 1 - come;
            for (int i = 0; i <= 5; i++) {
                float f = i / 5f, wave = sin(t * 0.2f + k * 2.1f - f * 3.6f) * f;
                for (int j = 0; j <= 4; j++) {
                    float u = j / 2f - 1, torn = i < 5 ? 0 : j % 2 == 0 ? 0.3f + 0.12f * rnd(k * 5 + j, 3) : -0.06f;
                    float a = a0 + u * (0.3f + 0.08f * f) - 0.4f * f * f - far * 2.6f * (1 - f) + 0.09f * wave, q = 0.34f + 0.2f * ease(f * 3) + (0.26f + far * 1.4f) * f * f + 0.08f * wave + 0.04f * (j % 2), y = 0.46f - (0.86f * f + torn) * come + 0.14f * f * f * (0.5f + 0.5f * sin(t * 0.15f + k));
                    if (i == 5) { X[j] = cos(a) * (q + 0.01f); Y[j] = y; Z[j] = sin(a) * (q + 0.01f); }
                    m.node(cos(a) * q, y, sin(a) * q, 0.4f, 0.4f, alpha(j % 2 == 1 ? INK : BLACK, left * (0.96f - 0.2f * f * f)));
                }
            }
            m.net(MOON, false, 5);
            for (int j = 0; j <= 4; j++) m.point(X[j], Y[j], Z[j], 0.03f, alpha(VIOLET, left * come)); m.ribbon(RIBBON, false, 1, 0.5f);
            for (int i = 0; i <= 6; i++) { float f = i / 6f, wave = sin(t * 0.2f + k * 2.1f - f * 3.6f) * f, a = a0 - (0.3f + 0.08f * f) - 0.4f * f * f - far * 2.6f * (1 - f) + 0.09f * wave, q = 0.35f + 0.2f * ease(f * 3) + (0.26f + far * 1.4f) * f * f + 0.08f * wave; m.point(cos(a) * q, 0.46f - 0.86f * f * come + 0.14f * f * f * (0.5f + 0.5f * sin(t * 0.15f + k)), sin(a) * q, 0.022f, alpha(DEEP, left * come)); }
            m.ribbon(RIBBON, false, 1, 0.5f);
        }
        for (int k = 0; k < 6; k++) {                                                                       // the high collar, under the eyes
            float a = TAU * k / 6 + turn + 0.4f;
            point3(m, cos(a) * 0.36f, 0.28f, sin(a) * 0.36f, cos(a) * 0.24f * come, 0.22f * come, sin(a) * 0.24f * come, 0.2f * left, 0.1f, 0.25f, 0.3f, 4, a, VOID, DEEP, left);
        }
        for (int o = 0; o < 3; o++) {                                                                       // quick: streaks racing round the shins
            float a0 = TAU * o / 3 + t * 0.42f;
            for (int i = 0; i <= 14; i++) { float f = i / 14f, a = a0 - f * 2.3f; m.point(cos(a) * 1.15f, -0.82f + 0.16f * o + 0.08f * sin(a * 2), sin(a) * 1.15f, 0.13f * (1 - f) * come, alpha(f < 0.2f ? VIOLET : BLACK, left * (1 - f))); }
            m.ribbon(LICK, false, 1.6f, -t * 0.12f);
        }
        for (int i = 0, n = m.some(9, 5); i < n; i++) { float a = TAU * i / n - t * 0.03f, q = 0.95f + 0.2f * rnd(i, 8), hi = (0.35f + 0.25f * sin(t * 0.19f + i * 2)) * come; for (int j = 0; j <= 5; j++) { float f = j / 5f; m.point(cos(a + 0.4f * f) * q, -0.93f + hi * f, sin(a + 0.4f * f) * q, 0.2f * (1 - f), alpha(f < 0.5f ? BLACK : DEEP, left * (1 - f * f))); } m.ribbon(LICK, false, 1, -t * 0.08f + i * 0.3f); }      // gloom licking at the ankles
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float k = frac(t * 0.028f + rnd(i, 4)), a = i * 2.4f - t * 0.05f; flake(m, cos(a) * (0.75f + 0.3f * rnd(i, 2)), -0.9f + 1.4f * k, sin(a) * (0.75f + 0.3f * rnd(i, 2)), 0.05f * left * come * sin(PI * k), t * 0.2f, i); }
        if (t < 10) { m.halo(0, -0.1f, 0, 0.6f, 1.7f, alpha(VIOLET, 0.7f * (1 - t / 10))); floorRing(m, 0, -0.93f, 0, 2.4f * p * ease(t / 9), 0.6f, VIOLET, 1 - t / 10); }
    }

    // ------------------------------------------------------------------ Void Snare: a black bead on a cord; barbed hoops snap shut round the foe and are strung taut to a tiny hole over its head
    private static void snare(MagicMesh m, float t, float dur, float len, float p) {
        float fly = ease(t / 4), left = 1 - smooth((t - dur + 6) / 6), head = mix(1.6f, len, fly);
        float cord = 1 - smooth((t - 5) / 9);
        if (cord > 0.03f) for (int o = 0; o < 3; o++) {                                                     // the cast: a cord thrown like a noose
            for (int i = 0; i <= 18; i++) { float f = i / 18f, a = o * PI + f * 12 - t * 1.2f, q = 0.32f * sin(PI * f) * (o == 2 ? 0 : 1); m.point(mix(0.7f, head, f), cos(a) * q - 0.25f * (1 - f), sin(a) * q, (o == 2 ? 0.1f : 0.055f) * cord, alpha(o == 2 ? BLACK : VIOLET, cord)); }
            m.ribbon(RIBBON, false, 3, -t * 0.1f);
        }
        if (t < 4.5f) { m.orb(MOON, false, head, 0, 0, 0.34f * p, 0, BLACK, EVEN, 12); m.halo(head, 0, 0, 0.3f, 1.0f * p, alpha(VIOLET, 0.9f)); ripple(m, 1.8f, 0, 0, 1, 0, 0, 1.6f, clamp(0.15f + t / 5), VIOLET); return; }
        float h = t - 4, shut = ease(h / 4), pulse = h % 15, grip = pulse < 5 ? sin(PI * pulse / 5) : 0, open = smooth((t - dur + 6) / 6);
        float top = 2.7f;
        for (int k = 0; k < 2; k++) {                                                                       // two barbed hoops, crossing
            float r = (mix(3.4f, 1.45f, shut) - 0.2f * grip + 1.2f * open) * p, y = (k == 0 ? 0.25f : -0.42f) * p, lean = (k == 0 ? 0.38f : -0.34f), a0 = h * (k == 0 ? 0.11f : -0.14f);
            float nx = sin(lean) * cos(a0 * 0.4f), ny = cos(lean), nz = sin(lean) * sin(a0 * 0.4f);
            hoop(m, len, y, 0, nx, ny, nz, r, 0.24f * p, 0.2f * p, a0, 24, VOID, 0xFF6A40C0, left);
            axes(nx, ny, nz);
            float ax = F[3], ay = F[4], az = F[5], bx = F[6], by = F[7], bz = F[8];
            for (int i = 0; i < 9; i++) { float a = a0 + TAU * i / 9, c = cos(a), d = sin(a), ox = ax * c + bx * d, oy = ay * c + by * d, oz = az * c + bz * d; point3(m, len + ox * r, y + oy * r, oz * r, -ox * 0.42f * p, -oy * 0.42f * p + (i % 2 == 0 ? 0.14f : -0.14f), -oz * 0.42f * p, 0.075f * p * left, 0.05f, 0.15f, 0.4f, 4, i, VOID, DEEP, left); }
            for (int i = 0; i <= 26; i++) { float a = a0 + TAU * i / 26, c = cos(a), d = sin(a), q = r + 0.1f * p; m.point(len + (ax * c + bx * d) * q, y + (ay * c + by * d) * q, (az * c + bz * d) * q, 0.035f * p, alpha(VIOLET, left)); }
            m.ribbon(RIBBON, false, 2, 0.5f);
        }
        float core = 1.05f * p * ease(h / 3) * left * (1 + 0.15f * grip);
        for (int i = 0; i < 4; i++) {                                                                       // four hooked stakes burst up wide and string the hole taut
            float a = TAU * i / 4 + 0.6f, c = cos(a), d = sin(a), q = 2.9f * p, x = len + c * q, z = d * q, g = shut, high = 2.5f * p * ease((h - i * 0.4f) / 3);
            float tx = len + c * (q - 0.55f), ty = -0.95f + high * 1.12f, tz = d * (q - 0.55f);
            point3(m, x, -0.95f, z, c * 0.12f, high, d * 0.12f, 0.55f * left, 0.6f * left, 0.2f, 0.75f, 4, a, VOID, DEEP, left);
            for (int j = 0; j <= 4; j++) m.point(x + c * (0.34f + 0.1f * j / 4f), -0.9f + high * j / 4f, z + d * (0.34f + 0.1f * j / 4f), 0.05f, alpha(VIOLET, left)); m.ribbon(RIBBON, false, 1, 0.5f);
            point3(m, x + c * 0.12f, -0.95f + high, z + d * 0.12f, tx - x - c * 0.12f, ty + 0.95f - high - 0.1f, tz - z - d * 0.12f, 0.13f * left, 0.09f, 0.15f, 0.5f, 4, a, VOID, DEEP, left);
            for (int o = 0; o < 2; o++) { m.point(len, top, 0, o == 0 ? 0.14f : 0.05f, alpha(o == 0 ? DEEP : VIOLET, left * g)); m.point(mix(len, tx, g), mix(top, ty, g), tz * g, o == 0 ? 0.14f : 0.05f, alpha(o == 0 ? DEEP : VIOLET, left * g)); m.ribbon(o == 0 ? SOFT : RIBBON, false, 0, 0.5f); }
            float run = frac(t * 0.07f + i * 0.25f); m.sprite(SPARK, true, mix(tx, len, run), mix(ty, top, run), tz * (1 - run), 0.17f, 0, alpha(PALE, left * g * sin(PI * run)));
        }
        if (core > 0.02f) {                                                                                 // the tiny black hole
            m.halo(len, top, 0, core, core * 3.4f, alpha(VIOLET, 0.85f * left));
            m.globe(MOON, false, len, top, 0, core, t * 0.1f, 0xFF020104, EVEN);
            hoop(m, len, top, 0, 0.3f, 1, 0.2f * sin(t * 0.1f), core * 1.75f, 0.02f, 0.008f, t * 0.3f, 20, 0xFF9A5CFF, 0xFFE6D4FF, left);
            for (int i = 0, n = m.some(10, 5); i < n; i++) { float k = frac(t * 0.06f + rnd(i, 2)), a = i * 2.4f + k * 2.5f, q = core + (1 - k) * 1.3f; m.streak(SPARK, true, len + cos(a) * q, top + sin(i * 1.7f) * q * 0.4f, sin(a) * q, -cos(a) * 0.35f * k, 0, -sin(a) * 0.35f * k, 0.055f, alpha(VIOLET, 0), alpha(PALE, left * k)); }
        }
        blot(m, len, -0.92f, 0, 1.9f * p * shut, 0.85f * left);
        if (h < 6) { m.light(len, 0, 0, 1.4f * (1 - h / 6), VIOLET, 1 - h / 6); floorRing(m, len, -0.88f, 0, 2.6f * ease(h / 6), 0.5f, VIOLET, 1 - h / 6); }
        if (open > 0) { m.facing(len, top, 0, SEE); ripple(m, len, top, 0, SEE[0], SEE[1], SEE[2], 1.6f, open, PALE); }
    }

    // ------------------------------------------------------------------ Crossing Slash: straight razor crosses flash one after another across the arc, then one great X
    private static final float[] CUT = {0.52f, 0.1f, -0.62f, 0.62f, 0, -0.55f,   0.7f, -0.25f, 0.62f, 0.66f, 1.2f, 0.55f,   0.94f, 0.2f, -0.2f, 0.55f, 2.4f, -0.12f,   0.86f, -0.4f, 0.36f, 0.56f, 3.3f, 0.3f,   0.74f, -0.1f, 0, 1.3f, 4.6f, 0};

    private static void crossing(MagicMesh m, float t, float dur, float len, float p) {
        float s = p / 1.25f;
        for (int k = 0; k < 5; k++) {                                                                       // each row: how far (of the reach), height, side, size, birth, turn of its plane
            int o = k * 6; float born = CUT[o + 4] * dur / 14, age = t - born; if (age <= 0) continue;
            float x = Math.max(1.9f, len * CUT[o]), y = -0.35f + CUT[o + 1], z = CUT[o + 2] * len * 0.55f, size = CUT[o + 3] * 2.4f * s, yaw = CUT[o + 5];
            float left = (1 - smooth((t - 0.72f * dur - k * 0.3f) / (0.24f * dur))) * (k < 4 ? 1 - 0.45f * smooth((age - 4) / 4) : 1);
            float sx = -sin(yaw), sz = cos(yaw), push = 0.5f * ease(age / 6);
            for (int b = -1; b <= 1; b += 2) {
                float a = b * (0.72f + 0.1f * rnd(k, 3)) + (rnd(k, 5) - 0.5f) * 0.3f, c = cos(a), d = sin(a), run = ease((age - (b > 0 ? 0.7f : 0)) / 1.6f);
                razor(m, x + push + 0.02f * b, y, z, sx * c, d, sz * c, -sx * d, c, -sz * d, size * (1 + 0.1f * ease(age / 8)), size * (k == 4 ? 0.15f : 0.14f) * (1 - 0.4f * smooth((age - 3) / 6)), run, left);
            }
            if (age < 5) { m.light(x - 0.1f, y, z, size * 0.55f * (1 - age / 5), VIOLET, 1 - age / 5); }
            for (int i = 0, n = m.some(6, 3); i < n; i++) { float e = clamp((age - 1.5f) / 8); if (e <= 0 || e >= 1) continue; float a = i * 2.4f + k; flake(m, x + push + 1.3f * e, y + sin(a) * size * (0.3f + 0.7f * e), z + cos(a) * size * (0.3f + 0.7f * e), 0.11f * s * (1 - e) * left, e * 8, i); }
        }
        for (int i = 0; i <= 16; i++) { float a = -1.05f + 2.1f * i / 16, q = Math.max(1.9f, len * 0.9f); X[i] = cos(a) * q; Y[i] = -1.45f; Z[i] = sin(a) * q; }      // the scar of the arc on the ground
        edge(m, (int) (17 * clamp(t / (0.45f * dur))) < 2 ? 2 : Math.min(17, (int) (17 * clamp(t / (0.45f * dur)))), 0.09f * s, 1 - smooth((t - 0.6f * dur) / (0.4f * dur)));
    }

    // ------------------------------------------------------------------ Midnight Wave: a breaker of night with an open curl and a clawed lip, stars caught in it, rolling down the lane
    private static final float[] SURF = {-2.4f, 0, -1.5f, 0.3f, -0.9f, 1.0f, -0.45f, 1.9f, 0.2f, 2.65f, 1.0f, 2.95f, 1.85f, 2.75f, 2.45f, 2.1f, 2.4f, 1.3f, 1.95f, 1.95f, 1.15f, 2.2f, 0.4f, 1.9f, 0.2f, 1.1f, 0.55f, 0.45f, 1.3f, 0};
    private static final int[] SEA = {BLACK, BLACK, BLACK, VOID, 0xFF1B0E3A, 0xFF2A1458, DEEP, 0xFF6438C0, PALE, VIOLET, VOID, BLACK, INK, DEEP, VIOLET};

    private static float surfX(int k, float u, float head, float grow, float s) { return head - 1.3f * u * u * s + SURF[k * 2] * grow * s * (1 - 0.25f * u * u); }
    private static float surfY(int k, float u, float grow, float s) { return -1.6f + SURF[k * 2 + 1] * (1 - 0.4f * u * u * u * u) * grow * s * 1.4f; }
    private static final int[] CHEEK_TOP = {0, 1, 2, 3, 3, 3, 4, 5, 6, 7}, CHEEK_LOW = {-1, -2, -3, 14, 13, 12, 11, 10, 9, 8};   // the profile closed into a flat end; below zero: a point on the ground
    private static float chop(int k, float u, float t) { return k < 3 || k > 10 ? 0 : 0.13f * sin(u * 9 - t * 0.9f) + 0.07f * sin(u * 17 + t * 0.6f); }

    private static void midnight(MagicMesh m, float t, float dur, float len, float p) {
        float s = p / 1.2f, go = clamp(t / (0.62f * dur)), head = mix(2.0f, len - 0.9f, go * (1.25f - 0.25f * go)), grow = ease(t / 4) * (1 - 0.92f * smooth((t - 0.7f * dur) / (0.3f * dur))), left = 1 - smooth((t - 0.82f * dur) / (0.18f * dur));
        float gy = -1.6f, half = 2.7f * s * (0.55f + 0.45f * ease(t / 6)); if (left < 0.03f) return;
        int rows = m.some(16, 8), cols = SURF.length / 2, n = 18;
        for (int i = 0; i <= rows; i++) {
            float u = 2f * i / rows - 1;
            for (int k = 0; k < cols; k++) {
                int c = SEA[k];
                m.node(surfX(k, u, head, grow, s), surfY(k, u, grow, s) + 0.02f + chop(k, u, t) * grow, u * half, 0.4f, 0.4f, alpha(c, left));
            }
        }
        m.net(MOON, false, cols);
        for (int side = -1; side <= 1; side += 2) {                                                         // its two ends, filled, each with the curl of a breaker drawn in light: you read it from the side
            float u = side;
            for (int i = 0; i < CHEEK_TOP.length; i++) {
                int hi = CHEEK_TOP[i], lo = CHEEK_LOW[i];
                m.node(surfX(hi, u, head, grow, s), surfY(hi, u, grow, s), u * half, 0.4f, 0.4f, alpha(i > 5 ? DEEP : INK, left));
                if (lo >= 0) m.node(surfX(lo, u, head, grow, s), surfY(lo, u, grow, s), u * half, 0.4f, 0.4f, alpha(VOID, left));
                else m.node(head - 1.3f * s + (lo == -1 ? -2.4f : lo == -2 ? -1.0f : 0.3f) * grow * s * 0.75f, gy, u * half, 0.4f, 0.4f, alpha(BLACK, left));
            }
            m.net(MOON, false, 2);
            for (int i = 0; i <= 20; i++) { float f = i / 20f, a = PI * 1.1f - f * PI * 2.9f, q = 1.25f * (1 - 0.82f * f); X[i] = head - 1.3f * s + (1.0f + cos(a) * q) * grow * s * 0.75f; Y[i] = gy + (1.6f + sin(a) * q) * grow * s * 0.69f; Z[i] = u * (half + 0.04f); }
            edge(m, 21, 0.11f * s, left * grow);
            for (int k = 0; k <= 8; k++) { X[k] = surfX(k, u, head, grow, s); Y[k] = surfY(k, u, grow, s) + chop(k, u, t) * grow; Z[k] = u * half * 1.02f; }
            edge(m, 9, 0.11f * s, left * grow);
        }
        for (int line = 0; line < 3; line++) {                                                              // foam running across its back in ragged bands, as on water
            int k = line + 1;
            for (int i = 0; i <= n; i++) { float u = 2f * i / n - 1, w = 0.5f + 0.5f * sin(i * (1.1f + 0.3f * line) - t * 0.9f + line * 2); X[i] = mix(surfX(k, u, head, grow, s), surfX(k + 1, u, head, grow, s), w * 0.8f) - 0.06f; Y[i] = mix(surfY(k, u, grow, s), surfY(k + 1, u, grow, s), w * 0.8f) + 0.09f; Z[i] = u * half; }
            edge(m, n + 1, (0.035f + 0.015f * line) * s, left * grow);
        }
        for (int i = 0; i <= n; i++) { float u = 2f * i / n - 1; X[i] = surfX(7, u, head, grow, s) + 0.04f; Y[i] = surfY(7, u, grow, s) + chop(7, u, t) * grow + 0.04f; Z[i] = u * half; }
        edge(m, n + 1, 0.17f * s, left * grow);
        for (int i = 0, k = m.some(11, 7); i < k; i++) {                                                    // the lip breaks into long hooked claws of foam
            float u = 1.85f * (i + 0.5f) / k - 0.925f, x = surfX(7, u, head, grow, s), y = surfY(7, u, grow, s) + chop(7, u, t) * grow, l = (0.75f + 0.65f * rnd(i, 3)) * s * grow * (1 + 0.15f * sin(t * 1.3f + i));
            point3(m, x, y + 0.1f, u * half, l * 0.75f, -l * 0.35f, u * 0.25f * l, 0.24f * s * left, 0.12f * s, 0.2f, 0.45f, 4, i, VIOLET, PALE, left * grow);
            point3(m, x + l * 0.75f, y + 0.1f - l * 0.35f, u * (half + 0.25f * l), l * 0.05f, -l * 0.75f, 0, 0.14f * s * left, 0.06f, 0.2f, 0.45f, 4, i, VIOLET, PALE, left * grow);
        }
        for (int i = 0, k = m.some(13, 7); i < k; i++) {                                                    // tongues of foam leaping off the top
            float u = 1.9f * (i + 0.5f) / k - 0.95f, x = surfX(4, u, head, grow, s), y = surfY(4, u, grow, s) + chop(4, u, t) * grow, l = (0.3f + 0.75f * rnd(i, 11)) * s * grow * (0.7f + 0.3f * sin(t * 1.5f + i * 2));
            point3(m, x, y - 0.1f, u * half, -l * 0.3f, l, u * 0.2f * l, 0.19f * s * left, 0.08f * s, 0.2f, 0.45f, 4, i, DEEP, VIOLET, left * grow);
        }
        for (int i = 0, k = m.some(26, 9); i < k; i++) {                                                    // the midnight sky caught in its back
            float u = rnd(i, 3) * 1.8f - 0.9f; int at = 1 + (int) (rnd(i, 5) * 3); float v = rnd(i, 8);
            m.sprite(SPARK, true, mix(surfX(at, u, head, grow, s), surfX(at + 1, u, head, grow, s), v) - 0.14f, mix(surfY(at, u, grow, s), surfY(at + 1, u, grow, s), v) + 0.1f, u * half, (0.1f + 0.19f * rnd(i, 7)) * s, 0, alpha(PALE, left * grow * (0.6f + 0.4f * sin(t * 1.1f + i * 2))));
        }
        for (int i = 0, k = m.some(24, 10); i < k; i++) {                                                   // spray thrown off the crest
            float f = frac(t * 0.11f + rnd(i, 2)), u = rnd(i, 4) * 2 - 1;
            flake(m, surfX(5, u, head, grow, s) + (0.6f + 1.6f * f) * s, surfY(5, u, grow, s) + (1.3f * f - 2.6f * f * f) * s, u * half * (1 + 0.25f * f), 0.14f * s * (1 - f) * left * grow, t * 0.4f, i);
        }
        for (int i = 0, fins = (int) ((len - 2) / 2.8f); i < fins; i++) {                                   // where it has passed the water stands up on both sides
            float at = 3.0f + i * 2.8f, age = (t - (at - 2.0f) / (len / (0.62f * dur))) / 9; if (age <= 0 || age >= 1) continue;
            float out = half * (0.75f + 0.55f * ease(age)), fade = 1 - age * age, tall = 2.6f * s * sin(PI * (0.15f + 0.75f * age));
            for (int side = -1; side <= 1; side += 2) {
                for (int j = 0; j <= 7; j++) { float f = j / 7f; X[j] = at + 1.2f - 1.8f * f * f; Y[j] = gy + tall * f; Z[j] = side * out * (0.9f + 0.3f * f); }
                for (int j = 0; j <= 7; j++) m.point(X[j], Y[j], Z[j], 0.55f * s * fade * sin(PI * (0.08f + 0.84f * j / 7f)), alpha(BLACK, fade));
                m.ribbon(LICK, false, 1, i * 0.37f);
                edge(m, 8, 0.11f * s, fade);
            }
        }
        if (t < 6) ripple(m, 2.2f, 0, 0, 1, 0, 0, 3.0f * s, clamp(0.15f + t / 6), VIOLET);
        float tail = Math.max(1.4f, head - 8);
        for (int k = -1; k <= 1; k++) {                                                                     // the night it leaves lying on the lane
            for (int i = 0; i <= 12; i++) { float f = i / 12f; m.point(mix(tail, head - 1.5f * grow, f), gy + 0.05f, k * half * 0.5f, 0.6f * s * (0.3f + 0.7f * f), alpha(k == 0 ? VOID : INK, left * f * 0.9f)); }
            m.blade(SOFT, false, 0, 0.5f, 0, 0, 1);
        }
        for (int i = 0, k = m.some(14, 6); i < k; i++) { float f = rnd(i, 9), x = mix(tail, head - 1.5f, f); m.sprite(SPARK, true, x, gy + 0.12f + 0.3f * rnd(i, 1), (rnd(i, 6) - 0.5f) * half * 1.6f, 0.09f, 0, alpha(PALE, left * f * (0.5f + 0.5f * sin(t + i * 3)))); }
    }

    // ------------------------------------------------------------------ Devouring Shade: the shadow of the blade runs out and rears up as a horned head that swallows their magic
    private static void devour(MagicMesh m, float t, float dur, float len, float p) {
        float k = dur / 14, tt = t / k, s = p / 1.5f;
        float rise = ease(tt / 3), sink = smooth((tt - 10.5f) / 3.5f), open = ease(tt / 3.2f) * (1 - smooth((tt - 4.8f) / 1.4f)), chew = tt > 7 && tt < 10.5f ? Math.max(0, sin((tt - 7) * 1.8f)) * 0.22f : 0;
        float left = 1 - smooth((tt - 12.5f) / 1.5f), gy = -1.6f;
        float hx = len + 0.2f - 1.0f * smooth((tt - 4) / 2) * (1 - sink), hy = mix(-4.2f, -0.3f, rise) - 3.4f * sink, size = 0.162f * s;
        for (int o = -1; o <= 1; o++) {                                                                     // the shadow running out from under the blade
            for (int i = 0; i <= 14; i++) { float f = i / 14f * ease(tt / 2.5f); m.point(mix(0.6f, len - 1.6f, f), gy + 0.05f + 0.01f * o, o * (0.15f + 0.9f * f * f) + 0.1f * sin(f * 9 - tt + o), (o == 0 ? 0.55f : 0.25f) * s * (0.25f + 0.75f * f), alpha(BLACK, left)); }
            m.blade(SOFT, false, 0, 0.5f, 0, 0, 1);
        }
        blot(m, len - 0.8f, gy + 0.08f, 0, 2.6f * s * rise, 0.95f * left);
        if (sink < 0.97f) for (int o = -1; o <= 1; o++) {                                                   // its neck, a column of smoke out of the ground behind it
            for (int i = 0; i <= 10; i++) { float f = i / 10f; m.point(mix(len + 2.6f, hx + 0.3f, ease(f)), mix(gy, hy, f * f) + 0.15f * sin(f * 8 - tt * 1.4f + o * 2), o * (1.3f - 0.5f * f) * s + 0.2f * sin(f * 6 + tt + o), (o == 0 ? 1.05f : 0.6f) * s * rise * (0.5f + 0.5f * f), alpha(o == 0 ? BLACK : DEEP, left * (1 - sink) * (o == 0 ? 1 : 0.8f))); }
            m.ribbon(LICK, false, 1.6f, -tt * 0.12f + o * 0.3f);
        }
        if (sink < 0.97f) {
            PaintFigure.rest();
            PaintFigure.bend(0, -0.6f * open - chew, 0, 0);
            PaintFigure.bend(1, 0.5f * open + chew * 0.4f, 0, 0);
            MAW.draw(m, hx, hy, 0, size, -PI / 2, 0.08f * sin(tt * 0.9f) * open, gy - hy, 99, 0.15f, 0xFFFFFFFF);
        }
        float front = hx - 2.55f * s;
        if (rise > 0.5f && sink < 0.6f) {                                                                   // a mane of black fire breaks its outline
            for (int i = 0, n = m.some(14, 8); i < n; i++) {
                float a = -0.5f + (PI + 1.0f) * i / (n - 1), c = cos(a), d = sin(a), l = (0.8f + 0.7f * rnd(i, 13)) * s * (0.8f + 0.2f * sin(tt * 2.3f + i));
                for (int j = 0; j <= 5; j++) { float f = j / 5f; m.point(hx + 0.2f + 1.3f * f * l, hy + 0.2f + d * (2.0f * s + 1.7f * l * f) + 0.2f * f * f, c * (2.1f * s + 2.0f * l * f) + 0.15f * f * sin(tt * 1.9f - f * 5 + i), 0.62f * s * (1 - f), alpha(i % 3 == 0 ? DEEP : BLACK, left * rise * (1 - sink))); }
                m.ribbon(LICK, false, 1, -tt * 0.14f + i * 0.3f);
            }
            m.light(hx - 0.7f * s, hy - 0.1f, 0, 1.5f * s * open, VIOLET, open * left * 0.8f);
        }
        if (rise > 0.6f && sink < 0.5f) {                                                                   // its eyes burn
            float cs = cos(-0.6f * open - chew), sn = sin(-0.6f * open - chew), ey = 11.4f * size, ez = 16.6f * size;
            for (int e = -1; e <= 1; e += 2) { float y = hy + ey * cs - ez * sn, d = ey * sn + ez * cs; m.sprite(SPARK, true, hx - d - 0.2f, y, e * 6 * size, 0.9f * s, 0, alpha(PALE, left)); m.light(hx - d - 0.25f, y, e * 6 * size, 0.8f * s, VIOLET, left); for (int j = 0; j <= 4; j++) { float f = j / 4f; m.point(hx - d - 0.2f, y + (f - 0.4f) * 0.7f * s, e * (6 * size + (f - 0.4f) * 1.7f * s), 0.13f * s * sin(PI * (0.1f + 0.8f * f)), alpha(PALE, left)); } m.ribbon(SOFT, true, 0, 0.5f); }
        }
        for (int i = 0, n = m.some(14, 7); i < n; i++) {                                                    // the magic torn off them and drawn into the mouth
            float f = clamp((tt - 0.6f - 2.4f * rnd(i, 2)) / 2.6f); if (f <= 0 || f >= 1) continue;
            int c = i % 3 == 0 ? 0xFFFFC53C : i % 3 == 1 ? 0xFF54E87A : 0xFF3AB8FF;
            float x0 = 1.8f + (len - 2.6f) * rnd(i, 3), z0 = (rnd(i, 4) - 0.5f) * 4.4f, y0 = -1.2f + 1.9f * rnd(i, 5);
            for (int j = 0; j <= 5; j++) { float g = clamp(f - j * 0.07f), q = g * g; m.point(mix(x0, front + 0.6f, q), mix(y0, hy, q) + 0.7f * sin(PI * g) * (rnd(i, 6) - 0.3f), mix(z0, 0, q), 0.15f * s * (1 - j / 6f), alpha(j == 0 ? blend(c, 0xFFFFFFFF, 0.5f) : c, left * (1 - j / 8f))); }
            m.ribbon(SOFT, false, 0, 0.5f);
            m.sprite(SPARK, true, mix(x0, front + 0.6f, f * f), mix(y0, hy, f * f) + 0.7f * sin(PI * f) * (rnd(i, 6) - 0.3f), mix(z0, 0, f * f), 0.14f * s, 0, c);
        }
        float shutting = (tt - 5.4f) / 4;
        if (shutting > 0 && shutting < 1) {                                                                 // the bite
            m.light(front + 0.5f, hy, 0, 2.0f * s * (1 - shutting), VIOLET, 1 - shutting);
            for (int i = 0, n = m.some(18, 8); i < n; i++) { float a = i * TAU / n, q = (1.0f + 2.4f * ease(shutting)) * s; flake(m, front + 0.4f + rnd(i, 3), hy + sin(a) * q, cos(a) * q, 0.15f * s * (1 - shutting), shutting * 7, i); }
            ripple(m, front + 0.3f, hy, 0, 1, 0, 0, 3.0f * s, shutting, VIOLET);
        }
        float back = (tt - 6.5f) / 6.5f;
        if (back > 0 && back < 1) for (int i = 0; i < 3; i++) {                                              // and what it took comes back to you
            float side = i - 1, f0 = ease(back * 1.35f - i * 0.1f);
            for (int o = 0; o < 2; o++) {
                for (int j = 0; j <= 10; j++) { float g = clamp(f0 - j * 0.045f); m.point(mix(front, 1.7f, g), mix(hy, -0.9f, g) + (0.5f + 0.3f * (i % 2)) * sin(PI * g), side * 1.8f * s * sin(PI * g), (o == 0 ? 0.19f : 0.07f) * (1 - j / 11f), alpha(o == 0 ? VIOLET : PALE, (1 - back * back) * (1 - j / 11f))); }
                m.ribbon(o == 0 ? SOFT : RIBBON, o == 1, o, 0.5f);
            }
        }
    }

    // ------------------------------------------------------------------ Crescent Barrage: five sickles of night leave in a wide fan, spin, and close on the mark from five sides
    private static void sickle(MagicMesh m, float x, float y, float z, float r, float turn, float left) {
        for (int i = 0; i <= 10; i++) {
            float f = i / 10f, a = turn + (f - 0.5f) * 3.9f, th = 0.62f * r * sin(PI * f), c = cos(a), s = sin(a), q = r - th, h = r - th * 0.45f;      // the disc it turns in leans back, so it has a face from the side too
            m.node(x + s * q * 0.7f, y + c * q, z + s * q * 0.75f, 0.4f, 0.4f, alpha(DEEP, left)); m.node(x + s * h * 0.7f + 0.1f * th, y + c * h, z + s * h * 0.75f, 0.4f, 0.4f, alpha(BLACK, left)); m.node(x + s * r * 0.7f, y + c * r, z + s * r * 0.75f, 0.4f, 0.4f, alpha(BLACK, left));
        }
        m.net(MOON, false, 3);
        for (int i = 0; i <= 10; i++) { float a = turn + (i / 10f - 0.5f) * 3.9f; X[i] = x - 0.02f + sin(a) * r * 0.71f; Y[i] = y + cos(a) * r * 1.02f; Z[i] = z + sin(a) * r * 0.77f; }
        edge(m, 11, 0.11f * r, left);
    }

    private static void barrage(MagicMesh m, float t, float dur, float len, float p) {
        float s = p / 0.6f, travel = Math.min(dur - 6, Math.max(5, len / 1.6f)), from = Math.min(1.8f, len * 0.3f);
        for (int k = 0; k < 5; k++) {
            float born = k * 0.45f, u = clamp((t - born) / travel), a = (k - 2) * 0.82f, oz = sin(a) * 3.3f * s, oy = cos(a) * 2.0f * s - 0.55f;
            if (t < born) continue;
            float done = clamp((t - born - travel) / 3), left = 1 - done;
            for (int o = 0; o < 2; o++) {                                                                   // the curve it cuts
                for (int i = 0; i <= 12; i++) {
                    float f = i / 12f, v = clamp(u - 0.42f * f), q = sin(PI * (float) Math.pow(v, 0.75f));
                    m.point(mix(from, len, v), oy * q - 0.25f * (1 - v), oz * q, (o == 0 ? 0.45f : 0.2f) * s * (1 - f), alpha(o == 0 ? DEEP : i < 3 ? VIOLET : BLACK, (1 - f) * (1 - smooth((t - born - travel) / 4)) * (o == 0 ? 0.75f : 1)));
                }
                m.ribbon(o == 0 ? SOFT : LICK, false, 1.4f, -t * 0.15f + k * 0.2f);
            }
            float q = sin(PI * (float) Math.pow(u, 0.75f));
            if (done <= 0) {
                sickle(m, mix(from, len, u), oy * q - 0.25f * (1 - u), oz * q, 1.55f * s * (0.55f + 0.45f * ease((t - born) / 3)), a + t * (k % 2 == 0 ? 1.25f : -1.25f), 1);
            } else {                                                                                        // it bites in and stays standing in the mark, and a long cut opens across it
                float after = clamp((t - born - travel) / Math.max(1, dur - born - travel)), stay = 1 - smooth((after - 0.55f) / 0.45f), b = a + 0.8f, c = cos(b), d = sin(b);
                if (stay > 0.05f) sickle(m, len - 0.25f - 0.05f * k, cos(a) * 0.8f * s, sin(a) * 0.95f * s, 1.25f * s, a, stay);
                if (done < 1) { razor(m, len - 0.3f - 0.06f * k, 0.15f, 0, 0, c, d, 0, -d, c, 2.6f * s, 0.34f * s * left, ease(done * 3), left); m.light(len - 0.2f, 0, 0, 1.3f * s * left, VIOLET, left); }
                for (int i = 0, n = m.some(4, 2); i < n && after < 1; i++) { float g = i * 1.6f + k * 2.4f, w = (0.4f + 1.5f * ease(after)) * s; flake(m, len - 0.3f - 0.8f * after, sin(g) * w, cos(g) * w, 0.13f * s * (1 - after), after * 8, i + k); }
            }
        }
        if (t < 4) { float e = t / 4; m.halo(from, -0.1f, 0, 0.5f, 1.4f * s, alpha(VIOLET, 0.7f * (1 - e))); ripple(m, from + 0.2f, -0.15f, 0, 1, 0, 0, 2.4f * s, clamp(0.2f + e * 0.8f), VIOLET); }
    }

    // ------------------------------------------------------------------ Abyssal Pit: the ground falls away into a shaft of blocks with no floor, and everything above is pulled down into it
    private static final int SIDES = 24;

    /** Where a point {@code deep} under the rim shows on the ground to your eye, held inside the mouth: the shaft is painted flat and still has depth. */
    private static void under(MagicMesh m, float x, float z, float deep, float lift, float limit, int c) {
        float ex = m.eye(0), ey = Math.max(0.4f, m.eye(1)), ez = m.eye(2), k = ey / (ey + deep), px = ex + (x - ex) * k, pz = ez + (z - ez) * k, d = (float) Math.sqrt(px * px + pz * pz);
        if (d > limit) { px *= limit / d; pz *= limit / d; }
        m.node(px, lift, pz, 0.4f, 0.4f, c);
    }

    private static float mouth(int i, float r) { return r * (0.86f + 0.16f * rnd(i % SIDES, 21) + (i % SIDES % 2 == 0 ? 0.04f : -0.03f)); }

    private static void pit(MagicMesh m, float t, float dur, float r) {
        float come = ease(t / 9), shut = smooth((t - dur + 9) / 9), R = r * come * (1 - shut); if (R < 0.15f) return;
        float beat = t % 10;
        for (int i = 0; i <= SIDES; i++) { float a = TAU * i / SIDES, q = mouth(i, R); m.node(cos(a) * q, 0.015f, sin(a) * q, 0.4f, 0.4f, 0xFF000000); m.node(0, 0.015f, 0, 0.4f, 0.4f, 0xFF000000); }
        m.net(MOON, false, 2);
        for (int level = 0; level < 6; level++) {                                                           // the walls: courses of blocks going down into nothing
            float d0 = level * 0.95f, d1 = d0 + 0.88f, fade = level / 5f;
            for (int i = 0; i < SIDES; i++) {
                float a0 = TAU * i / SIDES, a1 = TAU * (i + 1) / SIDES, q0 = mouth(i, R), q1 = mouth(i + 1, R), v = rnd(i * 7 + level, 5);
                int base = level == 0 ? (v < 0.5f ? 0xFF4A3220 : v < 0.8f ? 0xFF3A2618 : 0xFF5C4A30) : level == 1 ? (v < 0.5f ? 0xFF3C3448 : 0xFF2E2838) : v < 0.5f ? 0xFF3A1E72 : 0xFF2A1456;
                int c = blend(base, 0xFF000000, clamp(fade * fade * 1.1f));
                float lift = 0.022f + level * 0.002f, far = q0 * 0.997f;
                under(m, cos(a0) * q0, sin(a0) * q0, d0, lift, far, c); under(m, cos(a1) * q1, sin(a1) * q1, d0, lift, far, c); m.net(MOON, false, 1);
                under(m, cos(a0) * q0, sin(a0) * q0, d0, lift, far, c); under(m, cos(a0) * q0, sin(a0) * q0, d1, lift, far, blend(c, 0xFF000000, 0.25f));
                under(m, cos(a1) * q1, sin(a1) * q1, d0, lift, far, c); under(m, cos(a1) * q1, sin(a1) * q1, d1, lift, far, blend(c, 0xFF000000, 0.25f));
                m.net(MOON, false, 2);
            }
        }
        for (int o = 0; o < 2; o++) {                                                                       // the broken lip
            for (int i = 0; i <= SIDES; i++) { float a = TAU * i / SIDES, q = mouth(i, R); m.point(cos(a) * q, 0.07f, sin(a) * q, o == 0 ? 0.34f : 0.06f, alpha(o == 0 ? DEEP : VIOLET, come)); }
            m.ribbon(o == 0 ? SOFT : RIBBON, false, o == 0 ? 0 : 4, 0.5f);
        }
        for (int i = 0, n = m.some(22, 10); i < n; i++) {                                                   // the ground heaved up round the mouth
            float a = TAU * i / n + 0.15f * rnd(i, 4), q = mouth((int) (a / TAU * SIDES), R) + 0.25f + 0.3f * rnd(i, 5), sz = (0.2f + 0.2f * rnd(i, 6)) * come * (1 - shut);
            float shake = 0.04f * sin(t * 1.7f + i * 3);
            stone(m, cos(a) * q, sz * 0.5f + 0.25f * rnd(i, 7) * ease(t / 6) + shake, sin(a) * q, sz, a + 0.4f * rnd(i, 8), (rnd(i, 9) - 0.5f) * 0.9f, i % 3 == 0 ? 0xFF24451C : 0xFF33200F, i % 3 == 0 ? 0xFF6FAE48 : 0xFF8A6038);
        }
        for (int i = 0, n = m.some(30, 12); i < n; i++) {                                                   // everything dragged down
            float f = frac(t * 0.03f + rnd(i, 2)), a = i * 2.4f + f * 2.2f, q = R * (0.15f + 0.8f * rnd(i, 3)) * (1 - 0.75f * f * f), y = 3.6f * (1 - f * f) + 0.15f;
            m.streak(STREAK, false, cos(a) * q * 1.06f, y + 0.5f + 0.9f * f, sin(a) * q * 1.06f, -cos(a) * q * 0.06f, -0.5f - 0.9f * f, -sin(a) * q * 0.06f, 0.075f, alpha(DEEP, 0), alpha(i % 3 == 0 ? PALE : VIOLET, (1 - shut) * sin(PI * f)));
            if (i % 2 == 0) flake(m, cos(a) * q, y, sin(a) * q, (0.09f + 0.1f * rnd(i, 4)) * sin(PI * f) * (1 - shut), t * 0.25f, i);
        }
        for (int c = 0, n = m.some(9, 6); c < n; c++) {                                                     // tongues of the dark over the lip, curling in
            float a = TAU * c / n + 0.3f, up = ease((t - 3 - c * 0.6f) / 8) * (1 - shut), q = R * 0.93f, sway = sin(t * 0.21f + c * 2);
            for (int o = 0; o < 2; o++) {
                for (int i = 0; i <= 10; i++) { float f = i / 10f, b = a + 0.3f * f * sway, d = q * (1 - 0.34f * f * f), y = 2.1f * sin(f * 2.4f) * up * (0.75f + 0.45f * rnd(c, 2)) + 0.05f; m.point(cos(b) * d, y, sin(b) * d, (o == 0 ? 0.42f : 0.27f) * (1 - f), alpha(o == 0 ? DEEP : BLACK, up)); }
                m.ribbon(o == 0 ? SOFT : LICK, false, 1.3f, -t * 0.07f + c * 0.3f);
            }
        }
        floorRing(m, 0, 0.09f, 0, R * mix(1.05f, 0.1f, beat / 10), 0.6f, VIOLET, (1 - beat / 10) * come);        // the pull, every half second
        floorRing(m, 0, 0.09f, 0, R * mix(1.05f, 0.1f, frac(beat / 10 + 0.5f)), 0.35f, DEEP, (1 - frac(beat / 10 + 0.5f)) * come);
        if (t < 8) m.sign(CRACK, false, 0, 0.1f, 0, 0, 1, 0, r * 1.5f * ease(t / 5), 0.4f, alpha(VIOLET, 1 - t / 8));
    }

    // ------------------------------------------------------------------ Eclipse Fall: a black moon of blocks crowned with its corona drops on the spot and lays an eclipse on the ground
    private static void eclipse(MagicMesh m, float t, float dur, float r) {
        float k = dur / 24, tt = t / k, hit = 5, fall = clamp(tt / hit), h = tt - hit, left = 1 - smooth((tt - 18) / 6);
        float size = 0.14f * r / 6, y = h < 0 ? mix(9.5f, 1.5f, fall * fall) : 1.5f - 0.7f * ease(h / 2);
        blot(m, 0, 0.02f, 0, r * (h < 0 ? 0.35f + 0.5f * fall : 1.25f * ease(h / 3 + 0.5f)), 0.92f * left);
        float whole = h < 0 ? 1 : 1 - smooth((h - 3) / 3);
        if (whole > 0.03f) {
            m.facing(0, y, 0, SEE);
            float R = 13.5f * size;
            if (h < 3) m.halo(0, y, 0, R * 1.15f, R * 2.3f, alpha(VIOLET, 0.9f * whole));
            MOONBLOCKS.draw(m, 0, y, 0, size * (0.4f + 0.6f * ease(tt / 2)) * (0.55f + 0.45f * whole), 0.6f + tt * 0.05f, 0.25f, h < 0 ? -99 : -y, 99, 0.3f, 0xFFFFFFFF);
            for (int o = 0; o < 2; o++) {                                                                   // the corona
                for (int i = 0; i <= 32; i++) { float a = TAU * i / 32, q = R * (1.12f + (o == 0 ? 0.06f * rnd(i % 32, 3) : 0)), c = cos(a) * q, d = sin(a) * q; m.point(SEE[3] * c + SEE[6] * d, y + SEE[4] * c + SEE[7] * d, SEE[5] * c + SEE[8] * d, R * (o == 0 ? 0.22f : 0.055f), alpha(o == 0 ? VIOLET : PALE, whole)); }
                m.ribbon(o == 0 ? SOFT : RIBBON, o == 1, o == 0 ? 0 : 3, 0.5f);
            }
            for (int i = 0; i < 12; i++) { float a = TAU * i / 12 + tt * 0.06f, c = cos(a), d = sin(a), cx = SEE[3] * c + SEE[6] * d, cy = SEE[4] * c + SEE[7] * d, cz = SEE[5] * c + SEE[8] * d, l = R * (i % 2 == 0 ? 1.0f : 0.55f); m.streak(STREAK, false, cx * R * 1.15f, y + cy * R * 1.15f, cz * R * 1.15f, cx * l, cy * l, cz * l, R * 0.09f, alpha(PALE, whole), alpha(VIOLET, 0)); }
        }
        if (h < 0) {
            for (int i = 0; i < 5; i++) { float a = i * 2.4f, q = 1.1f * (0.4f + 0.6f * rnd(i, 2)); for (int o = 0; o <= 6; o++) { float f = o / 6f; m.point(cos(a) * q, y + 1.0f + 5.5f * f * fall, sin(a) * q, 0.3f * (1 - f), alpha(i % 2 == 0 ? BLACK : DEEP, 1 - f)); } m.ribbon(LICK, false, 1.2f, -tt * 0.2f); }
            floorRing(m, 0, 0.1f, 0, r * (1.1f - 0.35f * fall), 0.45f, VIOLET, fall);
            return;
        }
        float out = ease(h / 6);
        for (int i = 0; i <= 32; i++) { float a = TAU * i / 32, q = r * out * 0.93f; m.node(cos(a) * q, 0.05f, sin(a) * q, 0.4f, 0.4f, alpha(0xFF160A30, 0.9f * left)); m.node(cos(a) * q * 0.55f, 0.055f, sin(a) * q * 0.55f, 0.4f, 0.4f, alpha(0xFF020104, 0.96f * left)); m.node(0, 0.056f, 0, 0.4f, 0.4f, alpha(0xFF020104, 0.96f * left)); }
        m.net(MOON, false, 3);
        float shell = 1 - smooth((h - 3) / 8);
        if (shell > 0.03f) { m.shell(FLAME, false, 0, 0, 0, r * out, tt * 0.04f, alpha(BLACK, shell), RIM); m.shell(SOFT, false, 0, 0, 0, r * 1.03f * out, -tt * 0.05f, alpha(VIOLET, 0.75f * shell), RIM); }
        floorRing(m, 0, 0.1f, 0, r * out, 0.9f, VIOLET, left);                                              // the eclipse laid on the ground: black within, fire round it
        floorRing(m, 0, 0.11f, 0, r * out * 0.985f, 0.22f, PALE, left);
        for (int i = 0, n = m.some(34, 16); i < n; i++) {
            float a = TAU * i / n + 0.1f * rnd(i, 4), q = r * out * 0.99f, high = (0.9f + 1.5f * rnd(i, 5)) * (0.55f + 0.45f * sin(tt * 0.8f + i * 2)) * left * ease(h / 4);
            for (int o = 0; o <= 4; o++) { float f = o / 4f; m.point(cos(a) * (q + 0.5f * f), 0.1f + high * f, sin(a) * (q + 0.5f * f), 0.3f * (1 - f * 0.9f), alpha(i % 2 == 0 ? BLACK : f < 0.4f ? DEEP : VIOLET, left * (1 - f * f))); }
            m.ribbon(LICK, false, 1, -tt * 0.12f + i * 0.3f);
        }
        for (int i = 0, n = m.some(30, 12); i < n; i++) {                                                   // the moon broken back into its blocks
            float a = i * 2.4f, v = 0.3f + 0.7f * rnd(i, 7), e = clamp((h - 2) / 13), q = 0.9f + r * v * ease(e) * 0.85f, up = 0.3f + (6 + 5 * rnd(i, 8)) * e * (1 - e);
            if (h < 2.5f || e >= 1) continue;
            stone(m, cos(a) * q, up, sin(a) * q, (0.16f + 0.17f * rnd(i, 9)) * (1 - smooth((e - 0.7f) / 0.3f)), a + e * 8, e * 11 + i, 0xFF0C0816, 0xFF4A3478);
        }
        if (h < 6) { ripple(m, 0, 0.5f, 0, 0, 1, 0, r * 1.1f, clamp(h / 6), PALE); m.light(0, 1.0f, 0, 3.2f * (1 - h / 6), VIOLET, 1 - h / 6); }
    }
}
