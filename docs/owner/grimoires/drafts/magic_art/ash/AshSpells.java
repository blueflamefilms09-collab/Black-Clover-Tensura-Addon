package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Ash Magic, Zora's: grey ash with ember glints, trap circles that each have their own shape, ash insects, ash guards. */
final class AshSpells extends MagicArt {
    private static final String[] PAGES = {"ash_bullets", "ash_cloud", "ash_absorbing_formation", "revelation_of_the_cowardly", "ash_shroud", "ash_soldiers", "cursed_ash", "ash_snare_trap", "counter_trap_magic",
        "ash_lash", "pitfall_trap", "ash_step", "mine_trap", "smothering_ash", "ash_barricade", "cinder_rain", "smoldering_ground", "ash_sentinels", "ash_storm"};
    private static final int KIT = NAMES.length - 1;
    private static final PaintFigure MOTH = new PaintFigure("ash_moth", KIT), GUARD = new PaintFigure("ash_guard", KIT), MINE = new PaintFigure("ash_mine", KIT);
    private static final int SOOT = 0xFF1D1A22, DARK = 0xFF4A4551, ASH = 0xFF9C96A2, PALE = 0xFFF1EDF2, GLOW = 0xFFD9CCFF, SPELL = 0xFF63C8FF, WHITE = 0xFFFFFFFF;
    private static final int DEEP = 0xFF8A2406, EMBER = 0xFFFF6A14, HOT = 0xFFFFD87A, CURSE = 0xFF9A4CE0;
    /** A blocky person, in blocks from the middle of the body: x, y, z, half side. */
    private static final float[] BODY = {0, .80f, .13f, .13f, 0, .80f, -.13f, .13f, 0, .54f, .13f, .13f, 0, .54f, -.13f, .13f, 0, .27f, .12f, .12f, 0, .27f, -.12f, .12f, 0, .03f, .12f, .12f, 0, .03f, -.12f, .12f,
        0, -.21f, .12f, .12f, 0, -.21f, -.12f, .12f, 0, .27f, .37f, .11f, 0, .03f, .37f, .11f, 0, -.19f, .37f, .11f, 0, .27f, -.37f, .11f, 0, .03f, -.37f, .11f, 0, -.19f, -.37f, .11f,
        0, -.45f, .12f, .12f, 0, -.45f, -.12f, .12f, 0, -.69f, .12f, .12f, 0, -.69f, -.12f, .12f, 0, -.89f, .12f, .11f, 0, -.89f, -.12f, .11f};

    @Override String[] pages() { return PAGES; }

    // ================================================================ shared pieces
    /** A bit of ash: a small tumbling cube. */
    private static void bit(MagicMesh m, float x, float y, float z, float s, float turn, int col) { if (s > 0.008f) stone(m, x, y, z, s, turn, turn * 0.7f, blend(col, SOOT, 0.55f), col); }

    /** A heavy billow of ash: ragged smoke, dark under and pale over, thick with small tumbling blocks of it. About 36 faces. */
    private static void billow(MagicMesh m, float x, float y, float z, float r, float t, int seed, float left, int light) {
        if (r < 0.03f || left < 0.04f) return;
        int top = blend(ASH, light, 0.5f);
        for (int i = 0; i < 2; i++) { float a = seed * 2.9f + i * PI - t * 0.02f; m.sprite(CLOUD, false, x + 0.3f * r * cos(a), y - 0.15f * r + 0.3f * r * i, z + 0.3f * r * sin(a), r * (1.05f - 0.15f * i), a, alpha(blend(DARK, top, 0.6f * i), 0.62f * left)); }
        for (int i = 0; i < 3; i++) { float a = seed * 1.3f + i * 2.1f + t * 0.03f; m.sprite(SMOKE, false, x + 0.7f * r * cos(a), y + 0.3f * r * (i - 1), z + 0.7f * r * sin(a), r * 1.15f, -a, alpha(blend(DARK, top, 0.3f * i), 0.85f * left)); }
        for (int i = 0; i < 4; i++) { float a = seed * 1.7f + i * 1.6f + t * 0.05f; bit(m, x + (0.75f + 0.12f * i) * r * cos(a), y + 0.6f * r * sin(a * 1.6f + i), z + (0.75f + 0.12f * i) * r * sin(a), r * (0.22f - 0.03f * i) * left, a, i == 0 ? PALE : i == 2 ? DARK : ASH); }
    }

    /** Ash and embers flying apart from a place, {@code e} 0..1. */
    private static void flakes(MagicMesh m, float x, float y, float z, float reach, float e, int many, int salt) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, n = m.some(many, many / 3); i < n; i++) {
            float d = reach * ease(e * 1.2f) * (0.35f + 0.75f * rnd(i, salt)), s = reach * 0.03f * (0.7f + rnd(i, salt + 1)) * (1 - e * e), px = x + way(i, n, 0) * d, py = y + Math.abs(way(i, n, 1)) * d - 0.35f * reach * e * e, pz = z + way(i, n, 2) * d;
            if (i % 4 == 0) m.sprite(SPARK, true, px, py, pz, s * 2.6f, 0, alpha(EMBER, 1 - e)); else bit(m, px, py, pz, s, i + e * 9, i % 3 == 0 ? PALE : ASH);
        }
    }

    /** A flat ring on the ground between r0 and r1, its outer edge a little ragged by {@code jag}. */
    private static void band(MagicMesh m, float x, float y, float z, float r0, float r1, int n, float turn, float jag, int in, int out, float left) {
        if (left < 0.04f || r1 < 0.03f) return; n = m.some(n, 10);
        for (int i = 0; i <= n; i++) { float a = turn + TAU * (i % n) / n, c = cos(a), d = sin(a), q = r1 * (1 + jag * ((i % n) % 2 == 0 ? 1 : -0.4f)); m.node(x + c * r0, y, z + d * r0, 0.4f, 0.4f, alpha(in, left)); m.node(x + c * q, y, z + d * q, 0.4f, 0.4f, alpha(out, left)); }
        m.net(MOON, false, 2);
    }

    /** A rope lying or flying through the first n points of X, Y, Z / W: dark where it looks at you, pale at its edges. */
    private static void rope(MagicMesh m, int n, float left) { rimmed(m, n, 5, DARK, PALE, left); }

    /** A glowing seam along a line. */
    private static void seam(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float half, float on) {
        if (on <= 0.02f) return;
        m.point(x0, y0, z0, half * 0.3f, alpha(EMBER, on)); m.point((x0 + x1) / 2, y0 / 2 + y1 / 2, (z0 + z1) / 2, half, alpha(HOT, on)); m.point(x1, y1, z1, half * 0.3f, alpha(EMBER, on)); m.ribbon(SOFT, false, 0, 0.5f);
    }

    private static void moth(MagicMesh m, float x, float y, float z, float size, float yaw, float tip, float beat) {
        PaintFigure.rest(); PaintFigure.bend(1, 0, 0, 0.25f + 0.75f * sin(beat)); PaintFigure.bend(2, 0, 0, -0.25f - 0.75f * sin(beat));
        MOTH.draw(m, x, y, z, size, yaw, tip, -99, 99, 0.1f, 0xFFFFFFFF);
    }

    // ================================================================ casts
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        switch (spell) {
            case 0 -> bullets(m, t, dur, len, p);
            case 2 -> siphon(m, t, dur, len, p);
            case 6 -> swarm(m, t, dur, len, p);
            case 8 -> returned(m, t, dur, len, p);
            case 9 -> lash(m, t, dur, len, p);
            case 11 -> step(m, t, dur, len, p);
            case 13 -> smother(m, t, dur, len, p);
            case 15 -> cinders(m, t, dur, len, p);
            default -> { return false; }
        }
        return true;
    }

    /** Ash Bullets: a ring of ash bursts round the hand; six long bullets of packed ash, each with a hot seam, leave it as a wide ring and tear forward, their ash trails hanging in the air. */
    private void bullets(MagicMesh m, float t, float dur, float len, float p) {
        float e = t / dur, open = ease(t / 3), gone = 1 - smooth((e - 0.65f) / 0.35f);
        if (t < 9) {
            float k = 1 - t / 9;
            for (int i = 0; i < 6; i++) { float a = i * TAU / 6, q = (0.7f + 1.1f * open) * p; billow(m, 1.7f, sin(a) * q * 0.8f, cos(a) * q, 0.45f * p * open, t * 2, i, k, i % 2 == 0 ? PALE : ASH); thorn(m, 1.8f, sin(a) * q * 0.6f, cos(a) * q * 0.75f, 0.9f * p, sin(a) * q * 0.5f * k, cos(a) * q * 0.6f * k, 0.16f * p * k, DARK, PALE); }
            m.light(1.8f, 0, 0, 1.6f * p, EMBER, k);
        }
        for (int k = 0; k < 6; k++) {
            float a = k * TAU / 6 + 0.5f, spy = sin(a) * 0.05f, spz = cos(a) * 0.075f, lag = (k % 3) * 0.7f, d = 2.2f + 1.8f * Math.max(0, t - lag);
            float x = Math.min(d, len), y = sin(a) * 1.05f * p * ease(t / 2) + spy * x, z = cos(a) * 1.45f * p * ease(t / 2) + spz * x;
            float left = d < len ? 1 : clamp(1 - (d - len) / 4);
            if (left > 0.05f) {
                point3(m, x - 1.1f * p, y, z, 2.5f * p * left, spy * 2.5f, spz * 2.5f, 0.44f * p, 0.3f * p, 0.42f, 1, 5, k + t * 0.8f, SOOT, ASH, 1);
                for (int i = 0; i < 3; i++) { float g = k + i * 2.1f + t * 0.9f; bit(m, x - 0.4f * p, y + 0.55f * p * sin(g), z + 0.55f * p * cos(g), 0.14f * p * left, g, PALE); }
                seam(m, x - 0.6f * p, y + 0.25f * p, z, x + 0.7f * p, y + 0.11f * p, z, 0.11f * p, left);
                m.sprite(SOFT, true, x + 1.3f * p, y, z, 0.8f * p, 0, alpha(EMBER, 0.75f * left)); m.sprite(SPARK, true, x + 1.4f * p, y, z, 0.55f * p, t, alpha(HOT, left));
            }
            for (int i = 1; i <= 2; i++) {                                                              // puffs of it hang and swell where it passed
                float bx = i * 4.5f - 1.5f, age = t - lag - (bx - 2.2f) / 1.8f; if (bx > len - 1 || age < 0) continue;
                float g = ease(age / 8); billow(m, bx, sin(a) * (1.05f + 0.55f * g) * p + spy * bx, cos(a) * (1.45f + 0.75f * g) * p + spz * bx, (0.35f + 0.4f * g) * p, t, k + i * 7, gone, i == 1 ? ASH : PALE);
            }
            int c = 10; float wake = Math.min(x - 0.4f, 9);
            for (int i = 0; i < c; i++) { float f = i / (c - 1f), bx = x - 0.6f * p - wake * (1 - f), tw = (1 - f) * 0.35f * p, ph = k * 2 + bx * 1.6f - t * 0.9f, q = ease(t / 2); m.point(bx, sin(a) * 1.05f * p * q + spy * bx + tw * sin(ph), cos(a) * 1.45f * p * q + spz * bx + tw * cos(ph), p * (0.48f - 0.2f * f), alpha(blend(DARK, PALE, f * 0.8f), 0.95f * gone * smooth(f * 2.5f))); }
            m.ribbon(SMOKE, false, 2.5f, -t * 0.06f);
            for (int i = 1; i < 4; i++) { float bx = x - wake * i / 4f; if (bx > 0.8f) bit(m, bx, sin(a) * 1.05f * p + spy * bx - 0.35f * p * sin(i * 3 + k + t * 0.3f) - 0.3f * e, cos(a) * 1.45f * p + spz * bx + 0.35f * p * cos(i * 2 + k), 0.09f * p * gone, t * 0.4f + i + k, PALE); }
        }
    }

    /** A ring of ash standing across the line of flight. */
    private static void band2(MagicMesh m, float x, float y, float z, float r, float turn, float left, int n) {
        if (left < 0.04f) return; n = m.some(n, 10);
        for (int i = 0; i <= n; i++) { float a = turn + TAU * (i % n) / n, c = cos(a), d = sin(a), q = r * ((i % n) % 2 == 0 ? 1.14f : 0.96f); m.node(x, y + c * r * 0.78f, z + d * r * 0.78f, 0.4f, 0.4f, alpha(DARK, left)); m.node(x, y + c * q, z + d * q, 0.4f, 0.4f, alpha(PALE, left)); }
        m.net(MOON, false, 2);
    }

    /** Ash Absorbing Formation (the curse's way): two thick streams of cursed ash bow wide from the hands to the foe, clamp on it, and violet shards of its mana crawl back along them. */
    private void siphon(MagicMesh m, float t, float dur, float len, float p) {
        float e = t / dur, reach = ease(t / (0.3f * dur)), left = 1 - smooth((e - 0.78f) / 0.22f), tip = len * reach;
        for (int s = -1; s <= 1; s += 2) {
            int n = 20;
            for (int i = 0; i < n; i++) {
                float f = i / (n - 1f), x = 0.6f + (tip - 0.6f) * f, sw = sin(PI * f), ph = f * 9 - t * 0.55f + s;
                X[i] = x; Y[i] = -0.25f + 0.25f * f + 1.2f * p * sw + 0.3f * p * sw * sin(ph); Z[i] = s * (0.55f + 2.3f * p * sin(PI * (float) Math.sqrt(f))) * (1 - 0.55f * f * f * f) + 0.25f * p * sw * cos(ph);
                W[i] = p * (0.12f + 0.2f * sw) * left;
            }
            rimmed(m, n, 5, SOOT, blend(DARK, CURSE, 0.8f), left);
            for (int i = 0; i < n; i++) m.point(X[i], Y[i] + W[i] * 1.3f, Z[i], W[i] * 2.0f, alpha(blend(DARK, PALE, 0.55f), 0.6f * left));
            m.ribbon(SMOKE, false, 2.5f, t * 0.05f);
            for (int k = 0, b = m.some(5, 3); k < b; k++) { float f = 1 - frac(t * 0.045f + k / (float) b + s * 0.1f), j = f * (n - 1); int i = (int) j; if (i >= n - 1 || f > reach) continue; float u = j - i, x = mix(X[i], X[i + 1], u), y = mix(Y[i], Y[i + 1], u) + 0.3f * p, z = mix(Z[i], Z[i + 1], u); crystal(m, x + 0.3f, y, z, -0.75f * p, 0, 0, 0.19f * p, t * 0.3f + k, 0xFF5A1AA0, 0xFFE9C8FF, left); m.sprite(SOFT, true, x, y, z, 0.55f * p, 0, alpha(CURSE, 0.8f * left)); }
        }
        if (t < 8) band2(m, 0.9f, 0, 0, 0.5f + 0.22f * t, t * 0.3f, 1 - t / 8, 16);
        if (reach > 0.95f) { for (int k = 0; k < 6; k++) { float a = k * TAU / 6 + t * 0.12f, q = 1.5f * p * (1.15f - 0.35f * smooth((e - 0.3f) * 5)); thorn(m, len + 0.1f * sin(a), cos(a) * q, sin(a) * q, 0.1f, -cos(a) * q * 0.6f, -sin(a) * q * 0.6f, 0.2f * p * left, SOOT, CURSE); } m.light(len, 0, 0, 1.8f * p, CURSE, 0.9f * left); }
    }

    /** Cursed Ash: a swarm of ash moths pours out of the hand in a wide skein and descends on the one foe. */
    private void swarm(MagicMesh m, float t, float dur, float len, float p) {
        float e = t / dur;
        for (int k = 0, n = m.some(9, 6); k < n; k++) {
            float lag = 0.28f * rnd(k, 3), f = clamp((e - lag * 0.6f) / (0.82f - lag * 0.6f)); if (f <= 0 || e > 0.97f) continue;
            float a = k * 2.4f, sw = sin(PI * Math.min(1, f * 1.05f)), q = p * (0.6f + 1.6f * rnd(k, 1)) * sw + 0.4f, x = 0.6f + (len - 0.6f) * (f * f * 0.45f + f * 0.55f) - 0.15f, y = q * sin(a + f * 5) * 0.7f + 0.3f * sw, z = q * cos(a + f * 5);
            float s = 0.17f * p * (0.8f + 0.4f * rnd(k, 2)) * ease(f * 6);
            moth(m, x, y, z, s, PI / 2 + 0.5f * sin(a + f * 7), 0.15f * sin(t * 0.7f + k), t * 1.9f + k);
            int c = 5; for (int i = 0; i < c; i++) { float g = Math.max(0, f - 0.035f * (c - 1 - i)), sg = sin(PI * Math.min(1, g * 1.05f)), qg = p * (0.6f + 1.6f * rnd(k, 1)) * sg + 0.4f; m.point(0.6f + (len - 0.6f) * (g * g * 0.45f + g * 0.55f) - 0.6f, qg * sin(a + g * 5) * 0.7f + 0.3f * sg, qg * cos(a + g * 5), 0.4f * p * i / (c - 1f), alpha(k % 3 == 0 ? CURSE : DARK, 0.8f * i / (c - 1f))); }
            m.ribbon(SMOKE, false, 1, -t * 0.08f);
        }
        if (t < 6) { float k = 1 - t / 6; for (int i = 0; i < 6; i++) billow(m, 1, 0.5f * p * sin(i * 1.05f), 0.9f * p * cos(i * 1.05f), 0.32f * p, t, i, k, ASH); m.light(1, 0, 0, p, CURSE, k); }
    }

    /** Counter Trap Magic, the spell sent back: the trap's mouth opens toward the foe and spits out their own magic, twice as big and wound in his ash. */
    private void returned(MagicMesh m, float t, float dur, float len, float p) {
        float e = t / dur, go = clamp((e - 0.18f) / 0.55f), h = clamp((e - 0.73f) / 0.27f), open = ease(e * 7) * (1 - smooth((e - 0.45f) * 3));
        if (open > 0.05f) {
            float R = 1.7f * p * open;
            hoop(m, 0.9f, 0, 0, 1, 0, 0, R, 0.2f * p, 0.16f * p, t * 0.12f, 18, SOOT, ASH, open);
            for (int k = 0; k < 6; k++) { int n = 8; for (int i = 0; i < n; i++) { float f = i / (n - 1f), a = k * TAU / 6 - t * 0.3f + f * 2.2f, q = R * (1 - 0.6f * f); X[i] = 0.9f - 0.3f * f; Y[i] = cos(a) * q; Z[i] = sin(a) * q; W[i] = 0.14f * p * (1 - f) * open; } rope(m, n, open); }
            for (int k = 0; k < 9; k++) { float a = k * TAU / 9 + t * 0.12f; thorn(m, 0.9f, cos(a) * R, sin(a) * R, -0.1f, cos(a + 0.5f) * 0.55f * p * open, sin(a + 0.5f) * 0.55f * p * open, 0.13f * p * open, SOOT, PALE); }
        }
        float x = mix(1.1f, len, go * go * 0.4f + go * 0.6f), g = ease(e * 4) * (1 - h), r = 1.05f * p * g;
        if (r > 0.05f) {
            m.orb(MOON, false, x, 0, 0, r * 0.7f, t * 0.2f, SPELL, CORE, 10); m.orb(SOFT, false, x, 0, 0, r, t * 0.4f, alpha(0xFF1C6CE0, 0.8f), RIM, 12); m.sprite(SOFT, true, x, 0, 0, r * 0.55f, 0, WHITE); m.halo(x, 0, 0, r, 2.4f * r, alpha(SPELL, 0.7f));
            for (int k = 0; k < 3; k++) { int n = 14; for (int i = 0; i < n; i++) { float f = i / (n - 1f), a = k * TAU / 3 - t * 0.55f + f * 4.6f, q = r * (1.45f - 0.45f * f) + 0.05f * p, back = Math.min(x - 1.0f, 3.2f * p * go); X[i] = x + r * 0.7f - f * (r * 1.8f + back); Y[i] = cos(a) * q; Z[i] = sin(a) * q; W[i] = 0.16f * p * g * (1.05f - f); } rope(m, n, g); }
            for (int i = 0, n = m.some(7, 3); i < n; i++) { float f = (i + 1f) / (n + 1); billow(m, mix(1.1f, x, f), 0.25f * p * sin(i * 2.3f), 0.25f * p * cos(i * 2.9f), 0.35f * p * f, t, i, (1 - h) * f * clamp(go * 3), ASH); }
            for (int i = 0; i < 6; i++) { float a = i * 1.05f - t * 0.4f; seam(m, x, cos(a) * r, sin(a) * r, x - r * 2.2f, cos(a + 0.7f) * r * 1.9f, sin(a + 0.7f) * r * 1.9f, 0.05f * p, g); }
        }
        if (h > 0) { m.light(len, 0, 0, 1.6f * p, SPELL, 1 - h); flakes(m, len, 0, 0, 2.2f * p, h, 18, 3); }
    }

    /** Ash Lash: a whip of jointed ash coils far out to the side, cracks down the lane, and leaves a withered smear behind. */
    private void lash(MagicMesh m, float t, float dur, float len, float p) {
        float e = t / dur, out = ease(t / (0.32f * dur)), crack = smooth((e - 0.22f) / 0.22f), left = 1 - smooth((e - 0.72f) / 0.26f);
        int n = 34;
        for (int i = 0; i < n; i++) {
            float f = i / (n - 1f), sw = (float) Math.sin(PI * f);
            float coilX = 0.9f + 3.0f * f - 1.3f * sin(f * 5), coilY = -0.35f + 2.2f * sw + 0.7f * sin(f * 7), coilZ = (0.5f + 3.0f * sw * (1 - 0.3f * f) + 0.7f * sin(f * 9)) * p;
            float lineX = 0.6f + (len - 0.6f) * f, wave = 1 - 0.4f * smooth((e - 0.45f) * 4), s = sin(f * 8.5f - t * 0.55f) * sin(PI * Math.min(1, f * 1.1f));
            float lineY = -0.35f - 0.85f * f * f + 2.2f * p * sw * (1 - 0.6f * smooth((e - 0.4f) * 4)), lineZ = 0.35f * (1 - f) + 2.6f * p * s * wave;
            X[i] = mix(coilX * out, lineX, crack); Y[i] = mix(coilY * out, lineY, crack); Z[i] = mix(coilZ * out, lineZ, crack);
            W[i] = p * 0.55f * (1 - 0.75f * f) * Math.min(1, out * 1.3f) * Math.max(0, left);
        }
        rimmed(m, n, 5, DARK, PALE, left);
        for (int i = 1; i < n - 1; i += 2) {                                                             // the joints: blocks of ash threaded on it, with barbs
            float s = W[i] * 0.8f; if (s < 0.02f) continue;
            stone(m, X[i], Y[i], Z[i], s, i * 0.9f, i * 0.5f, SOOT, i % 4 == 1 ? PALE : ASH);
            if (i % 4 == 3) thorn(m, X[i], Y[i] + s * 0.8f, Z[i], -s * 1.6f, s * 2.0f, (i % 8 == 3 ? s : -s) * 1.2f, s * 0.6f, DARK, PALE);
        }
        for (int i = 2; i < n - 3; i += 6) seam(m, X[i], Y[i] + W[i] * 1.6f, Z[i], X[i + 3], Y[i + 3] + W[i + 3] * 1.6f, Z[i + 3], 0.08f * p, left);
        for (int i = 0; i < n; i++) m.point(X[i], Y[i] + 0.1f * p, Z[i], W[i] * 3.2f + 0.02f, alpha(blend(DARK, PALE, i / (n - 1f)), 0.5f * left * crack));
        m.ribbon(SMOKE, false, 2.5f, -t * 0.05f);
        float hit = (e - 0.42f) / 0.5f;
        if (hit > 0 && hit < 1) {
            float tx = len, ty = -1.2f, grow = ease(hit * 3);
            for (int k = 0; k < 9; k++) { float a = k * PI / 8, d = 2.6f * p * grow; point3(m, tx, ty + 0.3f, 0, cos(a * 2 + 0.4f) * d * 0.3f, sin(a) * d, cos(a) * d, 0.2f * p * (1 - hit), 0.02f, 0.4f, 1, 4, k, SOOT, PALE, 1); }
            for (int i = 0; i < 5; i++) billow(m, tx + 0.2f * sin(i * 2), ty + 0.4f + i * 0.6f * p * grow, 0.35f * sin(i * 3.3f), (1.05f - 0.1f * i) * p * grow, t, i, 1 - smooth((hit - 0.4f) / 0.6f), i % 2 == 0 ? PALE : ASH);
            m.light(tx, ty + 0.8f, 0, 2.6f * p, EMBER, clamp(1 - hit * 3)); m.light(tx, ty + 0.8f, 0, 1.3f * p, WHITE, clamp(1 - hit * 4));
            ripple(m, tx, ty + 0.05f, 0, 0, 1, 0, 2.8f * p, hit, PALE); flakes(m, tx, ty + 0.6f, 0, 2.8f * p, hit, 24, 7);
        }
        if (crack > 0.5f) for (int i = 0, c = m.some(9, 4); i < c; i++) { float f = (i + 0.5f) / c, x = 1.5f + (len - 1.5f) * f, rise = frac(t * 0.05f + i * 0.37f); billow(m, x, -1.3f + 0.5f * rise, 0.7f * sin(i * 3.1f), 0.36f * p * (0.6f + rise), t, i, (crack - 0.5f) * 2 * (1 - smooth((e - 0.65f) / 0.35f)), ASH); }
    }

    /** Ash Step: a person made of ash crumbles where you stood, a gust of ash runs ahead and builds him again. */
    private void step(MagicMesh m, float t, float dur, float len, float p) {
        float e = t / dur;
        for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i < BODY.length / 4; i++) {
                float y = BODY[i * 4 + 1], delay = (pass == 0 ? (0.8f - y) * 0.11f : (y + 0.9f) * 0.10f) + 0.09f * rnd(i, pass);
                float f = pass == 0 ? smooth((e - delay) / 0.4f) : 1 - smooth((e - 0.34f - delay) / 0.3f);
                if (pass == 0 && f >= 0.99f || pass == 1 && e < 0.2f + delay) continue;
                float a = i * 2.4f + pass, q = f * (0.6f + 1.0f * rnd(i, 4)) * p;
                float x = pass == 0 ? f * (1.0f + 2.2f * rnd(i, 2)) : len - f * (1.0f + 2.2f * rnd(i, 3)), by = y + q * 0.6f * sin(a), z = BODY[i * 4 + 2] * 1.25f + q * cos(a);
                float s = BODY[i * 4 + 3] * 1.14f * (1 - 0.55f * f) * (pass == 0 ? 1 : 1 - smooth((e - 0.85f) / 0.15f));
                stone(m, x, by, z, s, f * 6 + i * f, f * 4, SOOT, pass == 0 && i % 5 == 0 || i < 4 ? PALE : ASH);
            }
        }
        float go = ease(e / 0.55f), left = 1 - smooth((e - 0.55f) / 0.45f);
        for (int k = 0; k < 2; k++) {                                                                    // the gust: two fat coils of it, low and wide
            int n = 16;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), x = Math.max(0, go * len - (len * 0.85f) * (1 - f)), sw = sin(PI * Math.min(1, x / len)), a = k * PI + x * 0.35f - t * 0.2f; m.point(x, -0.45f + 0.5f * sw * sin(a) * p, 1.2f * sw * cos(a) * p, p * (0.1f + 0.5f * f) * left, alpha(blend(k == 0 ? DARK : ASH, PALE, f * 0.3f), 0.75f * left * smooth(f * 3))); }
            m.ribbon(SMOKE, false, 2.0f, -t * 0.08f);
        }
        for (int i = 0, c = m.some(9, 4); i < c; i++) { float f = (i + 0.5f) / c, x = len * f * go, puff = left * clamp((go - f) * 4 + 0.6f); billow(m, x, -0.65f + 0.2f * sin(i * 2), 0.75f * sin(i * 2.6f) * p, 0.38f * p * puff, t, i, puff, i % 2 == 0 ? PALE : ASH); }
        for (int i = 0, c = m.some(22, 8); i < c; i++) { float f = frac(rnd(i, 8) + e * 1.4f), x = len * f * go; bit(m, x, -0.8f + 2.0f * rnd(i, 9), (rnd(i, 10) - 0.5f) * 2.6f * p, 0.08f * left * p, t * 0.5f + i, i % 2 == 0 ? PALE : ASH); }
        for (int s = 0; s < 2; s++) { float x = s == 0 ? 0 : len, k = s == 0 ? e / 0.45f : (e - 0.45f) / 0.5f; if (k > 0 && k < 1) { ripple(m, x, -0.95f, 0, 0, 1, 0, 2.4f * p, k, PALE); m.sprite(SPARK, true, x, 0.68f, 0, 0.5f * (1 - k), k, alpha(EMBER, 1 - k)); } }
    }

    /** Smothering Ash: a heavy rolling front of ash, growing as it goes, with ember grit in it and jets of ash shooting on ahead into their faces. */
    private void smother(MagicMesh m, float t, float dur, float len, float p) {
        float e = t / dur, go = ease(e / 0.6f), left = 1 - smooth((e - 0.72f) / 0.28f), front = 1.2f + (len - 1.2f) * go;
        for (int i = 0, n = m.some(19, 9); i < n; i++) {
            float back = (i % 3) * 0.9f, x = front - back - 0.5f * rnd(i, 1); if (x < 1.3f) continue;
            float wide = 0.45f + 0.46f * x, a = i * 2.39996f + t * 0.07f, q = wide * (float) Math.sqrt(frac(i * 0.618f + 0.2f));
            billow(m, x, q * sin(a) * 0.65f + 0.25f, q * cos(a), (0.35f + 0.18f * x) * p * 0.62f, t * 2, i, left, i % 5 == 0 ? PALE : i % 2 == 0 ? DARK : ASH);
        }
        for (int k = 0; k < 8; k++) {
            int n = 9; float a = k * TAU / 8 + 0.4f;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), x = 0.8f + (front + 1.0f - 0.8f) * f, q = (0.35f + 0.46f * x) * sin(PI * 0.5f * f); m.point(x, 0.2f + sin(a + f * 2.5f - t * 0.1f) * q * 0.75f, cos(a + f * 2.5f - t * 0.1f) * q, p * (0.06f + 0.2f * f * (1 - f * 0.6f)), alpha(k % 2 == 0 ? DARK : ASH, 0.75f * left * smooth(f * 3) * (1 - 0.5f * f * f))); }
            m.ribbon(SMOKE, false, 2.0f, -t * 0.11f + k * 0.3f);
        }
        for (int i = 0, c = m.some(22, 8); i < c; i++) { float f = frac(rnd(i, 5) + e * 0.9f), x = 1.2f + (front - 0.6f) * f, wide = 0.35f + 0.5f * x; if (i % 4 == 0) m.sprite(SPARK, true, x, (rnd(i, 6) - 0.4f) * wide, (rnd(i, 7) - 0.5f) * wide * 2, 0.14f * p * left, t + i, alpha(EMBER, left)); else bit(m, x, (rnd(i, 6) - 0.4f) * wide, (rnd(i, 7) - 0.5f) * wide * 2, 0.08f * p * left, t * 0.4f + i, i % 3 == 0 ? PALE : DARK); }
        if (t < 6) m.light(1.2f, 0, 0, 1.3f, EMBER, 1 - t / 6);
    }

    /** Cinder Rain: a low cloud of ash gathers over the shoulders and five live cinders drop out of it, spraying forward on burning tails and dripping sparks. */
    private void cinders(MagicMesh m, float t, float dur, float len, float p) {
        float e = t / dur, cloud = ease(t / 3) * (1 - smooth((e - 0.55f) / 0.3f));
        for (int i = 0; i < 7; i++) { float z = (i - 3) * 0.55f * p; billow(m, 0.7f + 0.35f * (i % 2), 1.9f + 0.18f * sin(i * 2.1f), z, 0.52f * p * cloud, t, i, cloud, i % 2 == 0 ? ASH : DARK); if (i % 2 == 0) m.sprite(SOFT, true, 0.7f, 1.55f, z, 0.45f * p, 0, alpha(EMBER, 0.7f * cloud)); }
        for (int k = 0; k < 5; k++) {
            float off = (k - 2) * 0.12f, d = 1.8f * Math.max(0, t - 1 - Math.abs(k - 2) * 0.8f); if (d <= 0 || d > len + 5) continue;
            float x = Math.min(d, len), left = d < len ? 1 : clamp(1 - (d - len) / 5), drop = 1 - smooth(x / 8), y = 1.8f * p * drop + Math.abs(off) * 0.25f * x, z = off * x + (k - 2) * (0.3f + 0.5f * drop) * p, stay = 1 - smooth((e - 0.6f) / 0.4f);
            if (left > 0.05f) {
                rock(m, x, y, z, 0.42f * p * left, t * 0.7f + k, DEEP, HOT);
                m.sprite(SOFT, true, x, y, z, 1.0f * p * left, 0, alpha(EMBER, 0.75f * left)); m.sprite(SPARK, true, x, y, z, 0.62f * p * left, t * 0.3f + k, alpha(HOT, left));
            }
            int c = 10; float back = Math.min(x, 8f);
            for (int o = 0; o < 2; o++) { for (int i = 0; i < c; i++) { float f = i / (c - 1f), bx = x - back * (1 - f), dr = 1 - smooth(bx / 8); m.point(bx, 1.8f * p * (1 - smooth(bx / 8)) + Math.abs(off) * 0.25f * bx + (o == 1 ? 0.25f * p * (1 - f) : 0), off * bx + (k - 2) * (0.3f + 0.5f * dr) * p, p * (o == 0 ? 0.28f : 0.4f) * (o == 0 ? 0.3f + 0.7f * f : 1.1f - f * 0.5f), alpha(o == 0 ? blend(DEEP, HOT, f) : DARK, (o == 0 ? 0.95f : 0.7f * (1 - f)) * stay * smooth(f * 4))); } m.ribbon(o == 0 ? FLAME : SMOKE, false, 1.6f, -t * 0.09f); }
            for (int i = 0; i < 4; i++) { float f = frac(t * 0.09f + i * 0.27f + k * 0.13f), bx = x - back * f; if (bx < 0.3f) continue; float dr = 1 - smooth(bx / 8); m.streak(SPARK, true, bx, 1.8f * p * (1 - smooth(bx / 8)) + Math.abs(off) * 0.25f * bx - 1.6f * f, off * bx + (k - 2) * (0.3f + 0.5f * dr) * p, 0, -0.55f * p, 0, 0.11f * p, alpha(EMBER, 0), alpha(HOT, (1 - f) * stay)); }
        }
    }

    // ================================================================ zones
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        float over = clamp((t - dur + 10) / 10), open = ease(t / 8) * (1 - smooth(over));
        switch (spell) {
            case 1 -> cloud(m, t, dur, r);
            case 2 -> formation(m, t, r, open);
            case 7 -> snare(m, t, r, open);
            case 8 -> counter(m, t, r, open);
            case 10 -> pitfall(m, t, r, open);
            case 12 -> mine(m, t, r, open);
            case 14 -> wall(m, t, dur);
            case 16 -> smoulder(m, t, r, open);
            case 17 -> sentinels(m, t, r, open);
            case 18 -> storm(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }

    /** Ash Cloud: the ash bursts out from where you stood into a wall of billows all round; the middle is left clear, with the trap drawn small under it. */
    private void cloud(MagicMesh m, float t, float dur, float r) {
        float e = t / dur, out = ease(t / 9), left = 1 - smooth((e - 0.7f) / 0.3f);
        for (int ring = 0; ring < 3; ring++) for (int i = 0, n = m.some(ring == 0 ? 7 : ring == 1 ? 11 : 13, 5); i < n; i++) {
            float a = i * TAU / n + ring * 0.7f + t * (ring == 1 ? -0.008f : 0.01f), q = r * (ring == 0 ? 0.42f : ring == 1 ? 0.67f : 0.9f) * out, s = r * (ring == 0 ? 0.17f : ring == 1 ? 0.2f : 0.16f) * (0.85f + 0.3f * rnd(i, ring)) * ease((t - ring) / 6);
            boolean behind = cos(a) < -0.6f;      // the side you look from stays low
            float y = s * (0.6f + 0.25f * sin(t * 0.07f + i * 2)) * (behind ? 0.55f : 1) + (ring == 1 && i % 2 == 0 && !behind ? s * 0.9f * ease((t - 4) / 20) : 0);
            billow(m, cos(a) * q, y, sin(a) * q, s * (behind ? 0.7f : 1), t, i * 3 + ring, left, (i + ring) % 3 == 0 ? PALE : ASH);
        }
        for (int i = 0, n = m.some(30, 10); i < n; i++) { float a = i * 2.4f + t * 0.03f, q = r * (0.3f + 0.65f * rnd(i, 2)) * out, f = frac(rnd(i, 3) + t * 0.012f); bit(m, cos(a) * q, 0.1f + 2.6f * f, sin(a) * q, 0.05f * left * (1 - f * 0.5f), t * 0.15f + i, i % 4 == 0 ? PALE : ASH); }
        band(m, 0, 0.04f, 0, 1.0f * out, 1.18f * out, 20, -t * 0.03f, 0.08f, DARK, PALE, left);
        band(m, 0, 0.05f, 0, 0.42f, 0.55f, 14, t * 0.05f, 0, DARK, ASH, left);
        for (int k = 0; k < 4; k++) { float a = k * PI / 2 + t * 0.02f; seam(m, cos(a) * 0.5f, 0.07f, sin(a) * 0.5f, cos(a) * 1.05f, 0.07f, sin(a) * 1.05f, 0.07f, left * (0.6f + 0.4f * sin(t * 0.3f + k))); }
        if (t < 14) { ripple(m, 0, 0.1f, 0, 0, 1, 0, r, t / 14, PALE); flakes(m, 0, 0.5f, 0, r * 0.8f, t / 14, 24, 5); }
    }

    /** A drinking well of ash: a bowl that looks along n whose pale ridges wind into the dark hole in its middle (Zora's counter trap). */
    private static void well(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float r, float turn, float hot, float open, float deep, int arms) {
        if (open < 0.04f || r < 0.05f) return; axes(nx, ny, nz); float vx = F[3], vy = F[4], vz = F[5], wx = F[6], wy = F[7], wz = F[8]; nx = F[0]; ny = F[1]; nz = F[2]; r *= open; int n = m.some(arms * 7, arms * 3), rows = m.some(7, 4);
        int half = rows / 2; for (int part = 0; part < 2; part++) { for (int k = part == 0 ? 0 : half; k <= (part == 0 ? half : rows); k++) for (int i = 0; i <= n; i++) {
            float a = TAU * (i % n) / n, f = k / (float) rows, line = 0.5f + 0.5f * sin(arms * a + 11 * (float) Math.sqrt(f) - turn * 5), rag = k == rows && (i % n) % 2 == 0 ? 1.07f : 1, q = r * f * rag, up = r * (deep * (f * f - 1) + (k == 0 || k == rows ? 0 : 0.055f * line)), c = cos(a) * q, d = sin(a) * q;
            int col = blend(blend(SOOT, DARK, clamp(f * 1.4f)), blend(ASH, PALE, line), smooth((line - 0.35f) / 0.5f) * clamp(f * 3) * 0.95f); col = blend(col, GLOW, hot * clamp(1.1f - f) * line); if (k == 0) col = SOOT; if (k == rows) col = blend(SOOT, ASH, 0.3f + 0.4f * line);
            m.node(x + vx * c + wx * d + nx * up, y + vy * c + wy * d + ny * up, z + vz * c + wz * d + nz * up, 0.4f, 0.4f, col | 0xFF000000);
        }
        m.net(MOON, false, n + 1); }
    }

    /** Ash Absorbing Formation: a wide circle of cursed ash; fangs of it lean in from the rim, violet streams of mana are drawn to the middle and climb a turning funnel. */
    private void formation(MagicMesh m, float t, float r, float open) {
        band(m, 0, 0.04f, 0, r * 0.92f * open, r * open, 40, t * 0.01f, 0.035f, SOOT, ASH, open);
        band(m, 0, 0.05f, 0, r * 0.66f * open, r * 0.70f * open, 36, -t * 0.015f, 0, DARK, PALE, open);
        for (int i = 0, n = m.some(12, 8); i < n; i++) {                                                 // runes of the outer ring and the fangs over it
            float a = i * TAU / n + t * 0.01f, c = cos(a), d = sin(a), q = r * 0.81f * open;
            band(m, c * q, 0.06f, d * q, 0.05f * r, 0.09f * r, 4, a, 0, DARK, i % 2 == 0 ? CURSE : PALE, open);
            float up = r * (0.42f + 0.06f * sin(t * 0.14f + i * 2)) * ease((t - 3 - i * 0.5f) / 8) * open, b = i * TAU / n + PI / n + t * 0.01f, fx = cos(b) * r * 0.97f * open, fz = sin(b) * r * 0.97f * open;
            if (up > 0.05f) { point3(m, fx, 0, fz, -cos(b) * up * 0.25f, up, -sin(b) * up * 0.25f, 0.075f * r, 0.065f * r, 0.3f, 1, 5, b, SOOT, ASH, 1); thorn(m, fx - cos(b) * up * 0.24f, up * 0.95f, fz - sin(b) * up * 0.24f, -cos(b) * up * 0.45f, up * 0.12f, -sin(b) * up * 0.45f, 0.028f * r, DARK, PALE); }
        }
        for (int k = 0; k < 6; k++) {                                                                    // the streams that drink: from the rim, spiralling in and up
            int n = 14;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), q = r * 0.88f * (1 - f) * open + 0.25f, a = k * TAU / 6 + f * 3.0f + t * 0.03f; X[i] = cos(a) * q; Z[i] = sin(a) * q; Y[i] = 0.08f + 1.3f * f * f * f; W[i] = 0.048f * r * sin(PI * (0.1f + 0.8f * f)) * open; }
            rimmed(m, n, 4, SOOT, k % 2 == 0 ? CURSE : ASH, open);
            for (int o = 0; o < 2; o++) { float f = frac(t * 0.028f + o * 0.5f + k * 0.17f), j = f * (n - 1); int i = Math.min(n - 2, (int) j); float u = j - i, x = mix(X[i], X[i + 1], u), y = mix(Y[i], Y[i + 1], u) + 0.14f, z = mix(Z[i], Z[i + 1], u); bit(m, x, y, z, 0.085f * open, t * 0.3f + k, 0xFFD8A8FF); m.sprite(SOFT, true, x, y, z, 0.36f * open, 0, alpha(CURSE, 0.9f * open)); }
        }
        for (int k = 0; k < 4; k++) {                                                                    // the throat: a turning funnel of ash that drinks upward
            int n = 16;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), a = k * PI / 2 + f * 5.5f - t * 0.25f, q = (0.22f + 0.95f * f * f) * open; X[i] = cos(a) * q; Z[i] = sin(a) * q; Y[i] = 0.9f + 2.9f * f * open; W[i] = (0.07f + 0.17f * sin(PI * f)) * open; }
            rimmed(m, n, 4, SOOT, k % 2 == 0 ? CURSE : ASH, open);
            for (int i = 0; i < n; i++) m.point(X[i], Y[i], Z[i], W[i] * 2.4f, alpha(blend(DARK, k % 2 == 0 ? CURSE : PALE, 0.6f), 0.7f * open * (1 - 0.7f * i / (n - 1f)))); m.ribbon(SMOKE, false, 2, -t * 0.07f);
        }
        for (int i = 0; i < 3; i++) band(m, 0, 2.0f + 0.9f * i, 0, (0.5f + 0.3f * i) * open, (0.75f + 0.38f * i) * open, 14, t * (0.2f - 0.05f * i) + i, 0.22f, SOOT, blend(DARK, i % 2 == 0 ? CURSE : PALE, 0.8f), open);
        crystal(m, 0, 3.6f + 0.12f * sin(t * 0.1f), 0, 0, 0.75f * open, 0, 0.28f * open, t * 0.08f, 0xFF5A1AA0, 0xFFE9C8FF, open); crystal(m, 0, 3.6f + 0.12f * sin(t * 0.1f), 0, 0, -0.45f * open, 0, 0.28f * open, t * 0.08f, 0xFF5A1AA0, 0xFFE9C8FF, open);
        m.sprite(SOFT, true, 0, 3.7f, 0, 1.2f * open, 0, alpha(CURSE, 0.75f * open));
        m.light(0, 1.3f, 0, 1.1f, CURSE, 0.9f * open); m.light(0, 0.1f, 0, r * 0.55f, CURSE, 0.35f * open);
        for (int i = 0, n = m.some(14, 6); i < n; i++) { float f = frac(rnd(i, 1) + t * 0.02f), a = i * 2.4f + f * 4, q = r * 0.9f * (1 - f); bit(m, cos(a) * q, 0.2f + 2.0f * f * f, sin(a) * q, 0.06f * open * (1 - f * 0.4f), t * 0.2f + i, i % 3 == 0 ? PALE : ASH); }
    }

    /** Ash Snare Trap: a ring of four pegs round a coil of ash rope that lies in wait, its noose just lifting. */
    private void snare(MagicMesh m, float t, float r, float open) {
        band(m, 0, 0.03f, 0, r * 0.93f * open, r * open, 36, 0, 0, DARK, PALE, open);
        int n = 40;
        for (int c = 0; c < 2; c++) {                                                                     // the coil: two arms of rope from the middle outward
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), a = c * PI + f * TAU * 1.6f + t * 0.008f, q = r * (0.16f + 0.64f * f) * open; X[i] = cos(a) * q; Z[i] = sin(a) * q; Y[i] = 0.1f + 0.02f * sin(f * 30); W[i] = 0.22f * open; }
            rope(m, n, open);
        }
        float lift = 0.28f + 0.14f * sin(t * 0.14f);
        for (int i = 0; i < 24; i++) { float a = TAU * i / 23; X[i] = cos(a) * r * 0.28f * open; Z[i] = sin(a) * r * 0.28f * open; Y[i] = (0.12f + lift * (0.5f + 0.5f * cos(a))) * open; W[i] = 0.26f * open; }
        rope(m, 24, open);
        for (int k = 0; k < 4; k++) {
            float a = k * PI / 2 + PI / 4, x = cos(a) * r * 0.86f * open, z = sin(a) * r * 0.86f * open, up = ease((t - k * 2) / 8) * open;
            if (up < 0.05f) continue;
            box(m, x, 0.95f * up, z, 0.27f, 0, 0, 0, 0.95f * up, 0, 0, 0, 0.27f, SOOT, ASH, 1); box(m, x, 1.98f * up, z, 0.4f * up, 0, 0, 0, 0.13f, 0, 0, 0, 0.4f * up, DARK, PALE, 1);
            bit(m, x, 2.3f * up, z, 0.2f, t * 0.1f + k, EMBER); m.sprite(SOFT, true, x, 2.4f * up, z, 0.95f, 0, alpha(EMBER, 0.6f + 0.4f * sin(t * 0.25f + k * 2)));
            for (int i = 0; i < 7; i++) { float f = i / 6f; X[i] = x * (1 - 0.68f * f); Z[i] = z * (1 - 0.68f * f); Y[i] = mix(1.8f * up, 0.1f, f) - 0.35f * sin(PI * f); W[i] = 0.13f; }
            rope(m, 7, open);
        }
        for (int i = 0, c = m.some(8, 4); i < c; i++) { float f = frac(rnd(i, 2) + t * 0.01f), a = i * 2.4f; bit(m, cos(a) * r * 0.7f, 0.1f + 1.1f * f, sin(a) * r * 0.7f, 0.035f * open * (1 - f), t * 0.1f + i, PALE); }
    }

    /** Counter Trap Magic, waiting: the great whirl of ash lies under your feet; three upright mouths of it, one for each spell it can swallow, circle its rim. */
    private void counter(MagicMesh m, float t, float r, float open) {
        band(m, 0, 0.03f, 0, 0.02f, r * 0.97f * open, 36, 0, 0, 0xFF060509, 0xFF3E3A48, open);
        for (int k = 0; k < 8; k++) {
            int n = 16; for (int i = 0; i < n; i++) { float u = i / (n - 1f), a = k * TAU / 8 + 3.6f * u - t * 0.05f, q = r * 0.95f * (1 - 0.93f * u) * open; m.point(cos(a) * q, 0.07f, sin(a) * q, (0.2f * (1 - u) + 0.03f) * open, alpha(blend(PALE, DARK, u), open * smooth(u * 8))); }
            m.ribbon(MOON, false, 1, 0);
        }
        m.sprite(SOFT, true, 0, 0.1f, 0, 0.8f * open, 0, alpha(SPELL, (0.35f + 0.25f * sin(t * 0.14f)) * open));
        band(m, 0, 0.09f, 0, r * 0.99f * open, r * 1.06f * open, 44, -t * 0.012f, 0.04f, DARK, PALE, open);
        for (int k = 0; k < 3; k++) {
            float a = k * TAU / 3 + t * 0.022f + 0.5f, c = cos(a), d = sin(a), q = r * 0.86f, y = 3.3f + 0.2f * sin(t * 0.11f + k * 2), g = ease((t - 5 - k * 3) / 7) * open;
            if (g < 0.05f) continue;
            well(m, c * q, y, d * q, -c, -0.45f, -d, 0.8f * g, t * 0.14f + k, 0.8f, 1, 0.25f, 4);
            hoop(m, c * q, y, d * q, -c, -0.45f, -d, 0.9f * g, 0.07f, 0.05f, -t * 0.06f, 16, DARK, PALE, 1);
            m.sprite(SOFT, true, c * q * 0.96f, y - 0.1f, d * q * 0.96f, 0.6f * g, 0, alpha(SPELL, 0.6f * g));
            int n = 8; for (int i = 0; i < n; i++) { float f = i / (n - 1f); X[i] = c * q * (1 + 0.1f * sin(f * 3)); Z[i] = d * q * (1 + 0.1f * sin(f * 3)); Y[i] = 0.1f + (y - 0.7f) * f; m.point(X[i], Y[i], Z[i], (0.3f - 0.18f * f) * g, alpha(blend(DARK, PALE, f * 0.6f), 0.8f * g)); } m.ribbon(SMOKE, false, 2, -t * 0.07f);
        }
        for (int k = 0, n = m.some(5, 3); k < n; k++) {
            float f0 = frac(t * 0.016f + k / (float) n), g = smooth(f0 * 4) * (1 - smooth((f0 - 0.75f) * 4)) * open; if (g < 0.05f) continue; int c = 12;
            for (int i = 0; i < c; i++) { float f = i / (c - 1f), u = clamp(f0 * 0.75f + 0.42f * f), a = k * 2.4f + 5.2f * u, q = r * 0.92f * (1 - u); X[i] = cos(a) * q; Z[i] = sin(a) * q; Y[i] = 0.06f * r + 1.2f * sin(PI * clamp(u * 1.05f)) * (1 - u) + 0.05f; W[i] = 0.13f * g * sin(PI * clamp(0.1f + 0.85f * f)); }
            rope(m, c, g);
        }
    }

    /** Pitfall Trap, laid: a thin dusting of ash, and in it the cracks of a floor about to give way; little breaths of dust come up through them. */
    private void pitfall(MagicMesh m, float t, float r, float open) {
        band(m, 0, 0.02f, 0, 0.05f, r * 0.96f * open, 16, 0, 0.04f, 0xFF8A8078, 0xFF6E665E, open);
        band(m, 0, 0.03f, 0, r * 0.96f * open, r * 1.06f * open, 32, 0, 0.05f, DARK, PALE, open);
        for (int k = 0; k < 7; k++) {                                                                     // the cracks from the middle
            float a = k * TAU / 7 + 0.3f; int n = 6;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), b = a + (rnd(i, k) - 0.5f) * 0.55f * (i == 0 ? 0 : 1), q = r * 0.98f * f * open; X[i] = cos(b) * q; Z[i] = sin(b) * q; m.point(X[i], 0.05f, Z[i], 0.085f * (1.1f - f) * open, 0xFF120C10); }
            m.ribbon(MOON, false, 1, 0);
        }
        for (int ring = 1; ring <= 2; ring++) {
            int n = 14;
            for (int i = 0; i <= n; i++) { float a = TAU * (i % n) / n, q = r * (0.34f * ring) * (0.85f + 0.3f * rnd(i % n, ring + 3)) * open; m.point(cos(a) * q, 0.055f, sin(a) * q, 0.05f * open, 0xFF120C10); }
            m.ribbon(MOON, false, 1, 0);
        }
        float on = open * (0.5f + 0.5f * sin(t * 0.2f));
        for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = i * TAU / n + t * 0.02f, q = r * 0.98f * open, high = 0.7f + 0.9f * (i % 2) + 0.2f * sin(t * 0.15f + i * 2); stone(m, cos(a) * q, high, sin(a) * q, (0.2f + 0.12f * rnd(i, 6)) * open, t * 0.06f + i, i, SOOT, i % 3 == 0 ? PALE : ASH); seam(m, cos(a) * q, 0.06f, sin(a) * q, cos(a) * q, high - 0.2f, sin(a) * q, 0.05f, on); billow(m, cos(a + 0.3f) * q, 0.25f, sin(a + 0.3f) * q, 0.34f, t, i, 0.7f * open, PALE); }
        for (int k = 0; k < 7; k += 2) { float a = k * TAU / 7 + 0.3f; seam(m, cos(a) * 0.1f, 0.07f, sin(a) * 0.1f, cos(a) * r * 0.45f, 0.07f, sin(a) * r * 0.45f, 0.07f, on); }
        for (int i = 0, n = m.some(9, 4); i < n; i++) { float f = frac(t * 0.025f + i * 0.37f), a = i * 2.4f, q = r * (0.3f + 0.5f * rnd(i, 1)); m.sprite(CLOUD, false, cos(a) * q, 0.25f + 1.0f * f, sin(a) * q, (0.22f + 0.32f * f) * open, i + f, alpha(PALE, 0.75f * (1 - f) * open)); bit(m, cos(a) * q, 0.12f + 0.7f * f, sin(a) * q, 0.07f * (1 - f) * open, t * 0.2f, ASH); }
    }

    /** Mine Trap, armed: a squat charge of ash sits in the middle of its warning circle, its ember heart beating faster than a heart should. */
    private void mine(MagicMesh m, float t, float r, float open) {
        float beat = (float) Math.pow(0.5f + 0.5f * sin(t * 0.45f), 4), up = ease(t / 9) * open;
        PaintFigure.rest(); MINE.draw(m, 0, -0.5f * (1 - up), 0, 0.2f * Math.max(0.05f, up), t * 0.015f, 0, 0, 99, 0.05f, 0xFFFFFFFF);
        m.sprite(SOFT, true, 0, 1.75f * up, 0, (1.1f + 1.1f * beat) * up, 0, alpha(EMBER, 0.65f + 0.35f * beat)); m.sprite(SPARK, true, 0, 1.75f * up, 0, 1.4f * beat * up, t * 0.1f, alpha(HOT, beat));
        band(m, 0, 0.03f, 0, r * 0.93f * open, r * open, 36, 0, 0, DARK, ASH, open);
        for (int k = 0; k < 8; k++) {                                                                     // warning points that lean in at the mine, and lines to it
            float a = k * PI / 4 + t * 0.01f, c = cos(a), d = sin(a), q = r * 0.92f * open;
            for (int i = -1; i <= 1; i += 2) m.node(c * q - d * i * 0.18f, 0.05f, d * q + c * i * 0.18f, 0.4f, 0.4f, alpha(PALE, open));
            for (int i = 0; i < 2; i++) m.node(c * q * 0.66f, 0.05f, d * q * 0.66f, 0.4f, 0.4f, alpha(DARK, open)); m.net(MOON, false, 2);
            if (k % 2 == 0) seam(m, c * 0.6f, 0.06f, d * 0.6f, c * q * 0.66f, 0.06f, d * q * 0.66f, 0.05f, open * (0.3f + 0.7f * beat));
        }
        for (int k = 0; k < 8; k++) { float a = k * PI / 4 + PI / 8, c = cos(a), d = sin(a), q = r * 0.95f * open, high = (k % 2 == 0 ? 1.7f : 1.05f) * up; thorn(m, c * q, 0, d * q, -c * high * 0.35f, high, -d * high * 0.35f, 0.24f * up, SOOT, ASH); bit(m, c * (q - high * 0.37f), high * 1.08f, d * (q - high * 0.37f), 0.09f * (0.4f + beat) * up, t * 0.1f + k, EMBER); }
        ripple(m, 0, 0.08f, 0, 0, 1, 0, r * open, frac(t * 0.45f / TAU - 0.25f), EMBER);
        for (int i = 0, n = m.some(6, 3); i < n; i++) { float f = frac(rnd(i, 1) + t * 0.02f); m.sprite(SPARK, true, 0.35f * sin(i * 2.4f), 0.7f + f, 0.35f * cos(i * 2.4f), 0.09f * (1 - f) * up, 0, alpha(HOT, 1 - f)); }
    }

    /** Ash Barricade: ash runs up from the ground and packs into the wall (4 wide, 3 high, across the look): a grey skin with ember veins and a crest of spikes, until it all blows away. */
    private void wall(MagicMesh m, float t, float dur) {
        float end = clamp((t - dur + 16) / 16), rise = ease(t / 12);
        for (int i = 0; i < 4; i++) for (int j = 0; j < 3; j++) {
            float z = -1.5f + i, y = 0.5f + j, g = smooth((rise * 3.4f - j - 0.25f * rnd(i, j)) * 1.4f), gone = clamp(end * 2.2f - rnd(i, j + 5) - (2 - j) * 0.12f);
            float x = gone * gone * (1.5f + rnd(i, j)), yy = y + gone * (0.6f - gone * y), s = 0.515f * g * (1 - gone);
            if (s > 0.03f) for (int q = 0; q < 4; q++) { float h = s * 0.5f, qy = (q / 2 == 0 ? -h : h), qz = (q % 2 == 0 ? -h : h), thick = s * (0.93f + 0.14f * rnd(q + i * 4, j)); box(m, x, yy - 0.5f * (1 - g) + qy, z + gone * (rnd(i, j + 2) - 0.5f) * 2 + qz, thick, 0, 0, 0, h * 0.96f, 0, 0, 0, h * 0.96f, SOOT, blend(DARK, ASH, rnd(i * 3 + j + q * 17, 2)), 1); }
            if (gone > 0 && gone < 1) for (int k = 0; k < 4; k++) bit(m, x + gone * 2.5f * rnd(k, i + j), yy + (rnd(k, j + 3) - 0.3f) * gone * 2, z + (rnd(k, i + 7) - 0.5f) * (1 + gone * 2), 0.1f * (1 - gone), t * 0.3f + k, k % 2 == 0 ? PALE : ASH);
            if (s > 0.4f) for (int side = -1; side <= 1; side += 2) for (int k = 0; k < 3; k++) { float u = (rnd(i * 7 + k, j) - 0.5f) * 0.85f, v = (rnd(i, j * 5 + k) - 0.5f) * 0.85f, w = side * 0.53f; stone(m, x + w, yy + v, z + u, 0.07f + 0.06f * rnd(k, i), k, 0, SOOT, k == 0 ? PALE : ASH); }
        }
        float hot = rise * (1 - end) * (0.6f + 0.4f * sin(t * 0.15f));
        for (int side = -1; side <= 1; side += 2) for (int k = 0; k < 9; k++) { float y = 0.2f + 2.7f * rnd(k, side + 4), x = (rnd(k, side + 9) - 0.5f) * 0.8f; if (y < 3 * rise && end < 0.4f) stone(m, x, y, side * 2.03f, 0.08f + 0.09f * rnd(k, 2), k, 0, SOOT, k % 3 == 0 ? PALE : ASH); }
        for (int side = -1; side <= 1; side += 2) seam(m, -0.3f, 0.1f, side * 2.1f, 0.25f, 2.2f * rise, side * 2.1f, 0.09f, hot);
        for (int side = -1; side <= 1; side += 2) {                                                        // the veins: jagged seams up the faces
            for (int k = 0; k < 3; k++) { float z0 = -1.35f + k * 1.3f, y0 = 0.05f, w = side * 0.62f; for (int s = 0; s < 4; s++) { float z1 = z0 + (rnd(k * 5 + s, side + 3) - 0.5f) * 0.9f, y1 = y0 + 0.6f + 0.2f * rnd(s, k); if (y1 < 3 * rise) seam(m, w, y0, z0, w, y1, z1, 0.1f - s * 0.015f, hot); z0 = z1; y0 = y1; } }
        }
        for (int i = 0; i < 9; i++) { float z = -1.85f + i * 0.46f, h = (i % 2 == 0 ? 0.85f : 0.5f) * smooth((t - 9 - i % 3) / 6) * (1 - smooth(end * 2)); if (h > 0.04f) point3(m, 0, 2.95f, z, 0.12f * sin(i * 3f), h, 0.2f * sin(i * 1.7f), 0.2f, 0.16f, 0.25f, 0.8f, 5, i, SOOT, ASH, 1); }
        for (int i = 0; i < 8; i++) { float z = -2 + i * 0.57f, h = rise * (1 - end); FlowSoft.heap(m, (i % 2 == 0 ? 0.62f : -0.62f), 0.08f, z, 0.38f * h, 0.7f, SOOT, ASH, i); }
        if (t < 18) for (int i = 0, n = m.some(14, 7); i < n; i++) { float f = clamp(t / 16 - rnd(i, 1) * 0.3f), z = (rnd(i, 2) - 0.5f) * 4.2f, side = i % 2 == 0 ? 1 : -1; if (f > 0 && f < 1) billow(m, side * (1.3f - 0.7f * f), 3.2f * f * f, z, 0.45f * sin(PI * f), t, i, 1 - 0.3f * f, ASH); }
        if (t < 16) ripple(m, 0, 0.06f, 0, 0, 1, 0, 3, t / 16, PALE);
    }

    /** Smoldering Ground: a crust of hot grey ash broken into plates, fire showing in the seams, low flames and embers lifting off it. */
    private void smoulder(MagicMesh m, float t, float r, float open) {
        float q = r * open;
        band(m, 0, 0.02f, 0, 0.02f, q, 32, 0, 0.05f, 0xFF7A2208, 0xFF2A1410, open);
        for (int i = 0, n = 34; i < n; i++) {                                                             // the plates, and the fire between them
            float d = q * 0.94f * (float) Math.sqrt((i + 0.6f) / n), a = i * 2.39996f, x = cos(a) * d, z = sin(a) * d, s = r * 0.15f * (0.85f + 0.3f * rnd(i, 1)) * open, up = 0.07f + 0.07f * rnd(i, 2) + 0.02f * sin(t * 0.1f + i);
            int sides = 5; for (int k = 0; k <= sides; k++) { float g = a * 2 + TAU * (k % sides) / sides, w = 0.8f + 0.45f * rnd(i * 7 + k % sides, 3); m.node(x, up + 0.04f, z, 0.4f, 0.4f, blend(DARK, ASH, rnd(i, 4))); m.node(x + cos(g) * s * w, up, z + sin(g) * s * w, 0.4f, 0.4f, SOOT); }
            m.net(MOON, false, 2);
        }
        for (int i = 0, n = m.some(20, 8); i < n; i++) { float a = i * 2.4f + 1, d = q * 0.9f * (float) Math.sqrt(frac(i * 0.618f)), pulse = 0.5f + 0.5f * sin(t * 0.13f + i * 2.2f); tongue(m, cos(a) * d, sin(a) * d, (0.4f + 0.7f * pulse) * open, 0.2f + 0.1f * pulse, t, i, DEEP, HOT); if (i % 2 == 0) m.sprite(SOFT, true, cos(a) * d, 0.2f, sin(a) * d, 0.6f, 0, alpha(EMBER, 0.55f * pulse * open)); }
        for (int i = 0, n = m.some(26, 10); i < n; i++) { float f = frac(rnd(i, 5) + t * 0.018f), a = i * 2.4f + f, d = q * (float) Math.sqrt(rnd(i, 6)); if (i % 3 == 0) bit(m, cos(a) * d, 0.2f + 2.2f * f, sin(a) * d, 0.06f * (1 - f) * open, t * 0.2f + i, PALE); else m.sprite(SPARK, true, cos(a) * d, 0.1f + 2.4f * f, sin(a) * d, 0.11f * (1 - f) * open, 0, alpha(HOT, 1 - f)); }
        for (int i = 0, n = m.some(18, 9); i < n; i++) { float a = i * TAU / n + 0.2f; FlowSoft.heap(m, cos(a) * q, 0.04f, sin(a) * q, (0.22f + 0.1f * rnd(i, 7)) * open, 0.75f, SOOT, ASH, i); }
    }

    /** Ash Sentinels: four hooded guards of ash rise round you, pace their posts facing outward and jab their glaives at what comes near. */
    private void sentinels(MagicMesh m, float t, float r, float open) {
        float up = ease(t / 14) * open;
        band(m, 0, 0.03f, 0, r * 0.95f * open, r * open, 40, -t * 0.02f, 0.035f, DARK, PALE, open);
        for (int k = 0; k < 4; k++) {
            float a = k * PI / 2 + PI / 4 + 0.22f * sin(t * 0.05f), c = cos(a), d = sin(a), q = r * 0.93f, x = c * q, z = d * q, jab = (float) Math.pow(Math.max(0, sin(t * 0.314f + k * 1.6f)), 3), bob = 0.08f * sin(t * 0.2f + k);
            PaintFigure.rest(); PaintFigure.bend(2, -1.15f * jab - 0.1f, 0, 0.06f); PaintFigure.bend(3, -0.35f * jab, 0, -0.12f);
            GUARD.draw(m, x + c * 0.25f * jab, bob - 2.2f * (1 - up), z + d * 0.25f * jab, 0.052f, PI / 2 - a, 0.12f * jab, 0, 99, 0.12f, 0xFFFFFFFF);
            if (up > 0.03f) for (int i = 0; i < 4; i++) { float g = i * PI / 2 + t * 0.12f + k; m.sprite(CLOUD, false, x + 0.4f * cos(g), 0.18f + 0.1f * (i % 2), z + 0.4f * sin(g), 0.4f * open, g, alpha(i % 2 == 0 ? DARK : ASH, 0.85f * open)); }
            int n = 10; for (int i = 0; i < n; i++) { float f = i / (n - 1f), g = a - 1.2f * f; X[i] = cos(g) * q; Z[i] = sin(g) * q; m.point(X[i], 0.2f + 0.15f * sin(f * 9 + t * 0.3f), Z[i], 0.42f * (1 - f * 0.7f) * open, alpha(blend(DARK, ASH, f), 0.85f * (1 - f) * open)); }
            m.ribbon(SMOKE, false, 2, -t * 0.08f);
            if (jab > 0.4f) { float s = q + 1.0f; m.streak(SPARK, true, c * s, 1.5f, d * s, c * 0.8f * jab, -0.1f, d * 0.8f * jab, 0.09f, alpha(EMBER, 0), alpha(HOT, (jab - 0.4f) * 1.6f * open)); }
        }
        for (int i = 0, n = m.some(14, 6); i < n; i++) { float f = frac(rnd(i, 1) + t * 0.015f), a = i * 2.4f + t * 0.03f; bit(m, cos(a) * r * 0.85f, 0.1f + 1.8f * f, sin(a) * r * 0.85f, 0.045f * (1 - f) * open, t * 0.2f + i, i % 3 == 0 ? PALE : ASH); }
    }

    /** Ash Storm: all the ash round you whirls up into one great gust: spiral arms sweep out to the full ring, throwing blocks of packed ash, under a turning wall. */
    private void storm(MagicMesh m, float t, float dur, float r) {
        float e = t / dur, out = ease(e / 0.6f), left = 1 - smooth((e - 0.65f) / 0.35f), R = 1.4f + (r - 1.4f) * out, turn = t * 0.34f;
        for (int k = 0; k < 7; k++) {                                                                     // the arms of the gust
            int n = 18;
            for (int o = 0; o < 2; o++) { for (int i = 0; i < n; i++) { float f = i / (n - 1f), a = k * TAU / 7 + turn - 2.3f * f, q = 1.2f + (R - 1.2f) * f; X[i] = cos(a) * q; Z[i] = sin(a) * q; Y[i] = 0.25f + (o == 0 ? 0 : 0.35f) + 3.2f * f * f * f * (0.6f + 0.4f * rnd(k, 1)) * out; W[i] = (o == 0 ? 0.13f : 0.65f) * sin(PI * (0.06f + 0.9f * f)) * left * (0.5f + 0.5f * out) * (r / 6); }
                if (o == 0) { rimmed(m, n, 4, DARK, ASH, left); for (int i = 2; i < n - 1; i += 3) stone(m, X[i], Y[i] + W[i], Z[i], W[i] * 0.75f, i + turn * 2, k + i, SOOT, i % 2 == 1 ? PALE : ASH); } else { for (int i = 0; i < n; i++) m.point(X[i], Y[i], Z[i], W[i], alpha(k % 2 == 0 ? ASH : PALE, 0.75f * left)); m.ribbon(SMOKE, false, 2.5f, -t * 0.09f); } }
        }
        for (int i = 0, n = m.some(16, 8); i < n; i++) { float a = i * TAU / n + turn * 0.6f, y = 0.5f + 0.4f * sin(i * 2.1f + t * 0.2f); billow(m, cos(a) * R, y * out * (1 + 1.6f * (i % 3 / 2f)), sin(a) * R, 0.75f * (r / 6) * (0.5f + 0.5f * out), t * 2, i, left, i % 3 == 0 ? PALE : ASH); }
        for (int i = 0, n = m.some(34, 14); i < n; i++) { float a = i * 2.4f + turn * (0.7f + 0.5f * rnd(i, 2)), q = 1.3f + (R - 1.3f) * rnd(i, 3) * 1.08f, y = 0.15f + 2.4f * rnd(i, 4) * out; stone(m, cos(a) * q, y * 1.3f, sin(a) * q, (i % 5 == 0 ? 0.14f : 0.07f) * left, t * 0.4f + i, t * 0.3f, SOOT, i % 6 == 0 ? HOT : i % 2 == 0 ? ASH : PALE); }
        band(m, 0, 0.04f, 0, R * 0.93f, R * 1.02f, 40, turn, 0.05f, DARK, PALE, left);
        if (t < 12) { ripple(m, 0, 0.15f, 0, 0, 1, 0, r, t / 12, PALE); m.light(0, 0.2f, 0, 2.2f, EMBER, 1 - t / 12); }
    }

    // ================================================================ bursts
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        switch (spell) {
            case 0 -> splat(m, t, dur, p);
            case 3 -> revelation(m, t, dur, p);
            case 4 -> shroud(m, t, dur, p);
            case 5 -> rising(m, t, dur, p);
            case 6 -> feeding(m, t, dur, p);
            case 7 -> snared(m, t, dur, p);
            case 8 -> payback(m, t, dur, p);
            case 10 -> collapse(m, t, dur, p);
            case 12 -> blast(m, t, dur, p);
            case 15 -> cinderHit(m, t, dur, p);
            default -> { return false; }
        }
        return true;
    }

    /** A bullet strikes: a jagged blot of ash bursts over the face and hangs there a moment, blinding. */
    private void splat(MagicMesh m, float t, float dur, float p) {
        float e = t / dur, in = ease(e * 5), left = 1 - smooth((e - 0.6f) / 0.4f);
        p *= 1.4f;
        for (int i = 0; i < 11; i++) { float a = i * TAU / 11 + 0.3f, q = (1.2f + 0.8f * rnd(i, 1)) * p * in; thorn(m, 0, 0.55f, 0, q * cos(a) * 0.6f, q * sin(a), q * cos(a + 1.3f) * 1.1f, 0.24f * p * left, SOOT, i % 3 == 0 ? PALE : ASH); }
        for (int i = 0; i < 8; i++) { float a = i * TAU / 8; billow(m, 0.75f * p * in * cos(a), 0.7f + 0.55f * p * sin(a * 2) * in, 0.85f * p * in * sin(a), 0.62f * p * in, t, i, left, i % 2 == 0 ? PALE : ASH); }
        m.light(0, 0.55f, 0, 1.9f * p, EMBER, clamp(1 - e * 3.5f)); flakes(m, 0, 0.55f, 0, 2.4f * p, e, 20, 2);
        ripple(m, 0, -0.9f, 0, 0, 1, 0, 2.0f * p, e / 0.6f, PALE);
    }

    /** Revelation of the Cowardly: an eye of ash opens over your head and sees all that hides; three small trap seals circle you, waiting for the ones who strike. */
    private void revelation(MagicMesh m, float t, float dur, float p) {
        float e = t / dur, open = ease(e * 5), left = 1 - smooth((e - 0.8f) / 0.2f), y = 1.85f * p;
        float ex = m.eye(0), ey = m.eye(1) - y, ez = m.eye(2), l = Math.max(0.01f, len(ex, ey, ez)); ex /= l; ey /= l; ez /= l;
        float h = Math.max(0.01f, len(ex, 0, ez)), sx = ez / h, sz = -ex / h, slit = ease((t - 4) / 7) * left;
        for (int lid = -1; lid <= 1; lid += 2) {                                                          // the lids, and lashes of ash
            int n = 14;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f) * 2 - 1, q = 1.3f * p * open * f; X[i] = sx * q + ex * 0.35f * (1 - f * f); Z[i] = sz * q + ez * 0.35f * (1 - f * f); Y[i] = y + lid * (0.07f + 0.62f * (1 - f * f) * slit) * p; W[i] = 0.14f * p * (1 - 0.75f * f * f) * left; }
            rope(m, n, left);
            for (int i = 2; i < n - 2; i += 2) { float f = i / (n - 1f) * 2 - 1; thorn(m, X[i], Y[i], Z[i], sx * f * 0.35f * p, lid * 0.45f * p * open, sz * f * 0.35f * p, 0.07f * p * left, SOOT, ASH); }
        }
        if (slit > 0.05f) { eye(m, 0, y, 0, 0.5f * p * slit, ex, ey, ez, 0.2f + 0.6f * slit, EMBER, DEEP, left, t, false); m.halo(0, y, 0, 0.6f, 1.5f * p, alpha(HOT, 0.45f * left)); }
        for (int i = 0; i < 12; i++) { float a = i * TAU / 12 + t * 0.02f, d0 = 1.45f * p, d1 = d0 + (i % 2 == 0 ? 1.0f : 0.55f) * p * ease((t - 6) / 10); m.streak(SPARK, true, sx * cos(a) * d0, y + sin(a) * d0 * 0.75f, sz * cos(a) * d0, sx * cos(a) * (d1 - d0), sin(a) * (d1 - d0) * 0.75f, sz * cos(a) * (d1 - d0), 0.09f * p, alpha(HOT, 0.9f * left), alpha(EMBER, 0)); }
        for (int k = 0; k < 3; k++) {
            float a = k * TAU / 3 + t * 0.13f, q = 1.5f * p * open, x = cos(a) * q, z = sin(a) * q, yy = -0.35f - 0.55f * smooth((e - 0.65f) / 0.3f);
            band(m, x, yy, z, 0.34f * p, 0.52f * p, 12, -t * 0.2f, 0.12f, DARK, PALE, left);
            band(m, x, yy + 0.01f, z, 0.08f * p, 0.18f * p, 8, t * 0.2f, 0, EMBER, HOT, left);
            m.sprite(SOFT, true, x, yy + 0.15f, z, 0.45f * p, 0, alpha(EMBER, 0.7f * left));
            int n = 8; for (int i = 0; i < n; i++) { float f = i / (n - 1f), g = a - 1.5f * f; m.point(cos(g) * q, yy + 0.05f, sin(g) * q, 0.2f * p * (1 - f), alpha(ASH, 0.8f * (1 - f) * left)); } m.ribbon(SMOKE, false, 1.5f, -t * 0.08f);
        }
        ripple(m, 0, -0.9f, 0, 0, 1, 0, 3.2f * p, e / 0.5f, PALE); flakes(m, 0, y, 0, 1.8f * p, (e - 0.15f) / 0.85f, 14, 9);
    }

    /** Ash Shroud: a bare tree of ash grows up your back and spreads its branches; charred plates wheel up out of the ground and close round you, then turn slowly. */
    private void shroud(MagicMesh m, float t, float dur, float p) {
        float grow = ease(t / 16), left = 1 - smooth((t - dur + 12) / 12), e = t / dur;
        for (int side = -1; side <= 1; side += 2) {                                                       // a tree of ash at each shoulder
            int n = 9;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f); X[i] = -0.45f - 0.1f * sin(f * 2.5f); Y[i] = -0.95f + 2.6f * f * grow; Z[i] = side * (1.1f - 0.25f * sin(f * PI) + 0.3f * f * f) * p; W[i] = p * (0.17f - 0.11f * f) * left * Math.min(1, 0.2f + f * 3); }
            rimmed(m, n, 6, SOOT, DARK, left);
            for (int tier = 0; tier < 3; tier++) {                                                        // branches, each with an ember at its tip
                float g = ease((t - 5 - tier * 3) / 12) * left; if (g < 0.05f) continue;
                float y0 = (-0.1f + tier * 0.72f) * grow, z0 = side * (0.9f + 0.1f * tier) * p, reach = (1.5f - tier * 0.3f) * p, high = (0.5f + tier * 0.4f) * p, sway = 0.06f * sin(t * 0.08f + tier * 2 + side);
                int c = 8;
                for (int i = 0; i < c; i++) { float f = i / (c - 1f) * g; X[i] = -0.5f - 0.25f * f; Y[i] = y0 + high * (f * 0.4f + 0.8f * f * f) + sway * f; Z[i] = z0 + side * reach * (f - 0.15f * f * f); W[i] = p * 0.095f * (1 - 0.8f * i / (c - 1f)) * left; }
                rimmed(m, c, 5, SOOT, ASH, left);
                float tx = X[c - 1], ty = Y[c - 1], tz = Z[c - 1];
                thorn(m, X[3], Y[3], Z[3], -0.1f, 0.55f * p * g, side * 0.2f * p, 0.06f * p, SOOT, ASH); thorn(m, X[5], Y[5], Z[5], -0.1f, 0.15f * p * g, side * 0.45f * p, 0.05f * p, SOOT, ASH); thorn(m, tx, ty, tz, 0, 0.35f * p * g, side * 0.15f, 0.04f * p, DARK, PALE);
                bit(m, tx, ty + 0.34f * p * g, tz + side * 0.14f, 0.065f * p, t * 0.15f + tier, EMBER); m.sprite(SOFT, true, tx, ty + 0.34f * p * g, tz + side * 0.14f, 0.28f * p, 0, alpha(EMBER, 0.7f * g * (0.7f + 0.3f * sin(t * 0.2f + tier))));
            }
        }
        for (int i = 0; i < 6; i++) {                                                                     // the plates
            float up = ease((t - i) / 14), a = i * TAU / 6 + 2.6f * (1 - up) + t * 0.035f, q = (0.72f + 1.1f * (1 - up)) * p, y = -0.9f + (i % 2 == 0 ? 0.95f : 0.45f) * up, c = cos(a), d = sin(a);
            box(m, c * q, y, d * q, c * 0.07f * left, 0, d * 0.07f * left, -d * 0.24f * left, 0, c * 0.24f * left, 0, 0.3f * left, 0, SOOT, ASH, 1);
            box(m, c * q * 1.02f, y + 0.3f, d * q * 1.02f, c * 0.09f * left, 0, d * 0.09f * left, -d * 0.27f * left, 0, c * 0.27f * left, 0, 0.06f * left, 0, DARK, PALE, 1);
            seam(m, c * (q + 0.08f), y - 0.18f, d * (q + 0.08f), c * (q + 0.08f) - d * 0.08f, y + 0.18f, d * (q + 0.08f) + c * 0.08f, 0.04f, left);
        }
        for (int i = 0, c = m.some(14, 6); i < c; i++) { float f = frac(rnd(i, 1) + t * 0.02f), a = i * 2.4f; bit(m, -0.7f + cos(a) * 1.1f * p * rnd(i, 2), 1.7f - 2.6f * f, sin(a) * 1.4f * p, 0.04f * left * smooth(f * 5) * smooth((1 - f) * 5), t * 0.1f + i, i % 3 == 0 ? PALE : ASH); }
        if (t < 18) { ripple(m, 0, -0.9f, 0, 0, 1, 0, 2.4f * p, t / 18, PALE); for (int i = 0; i < 8; i++) { float a = i * PI / 4 + t * 0.2f, f = t / 18; billow(m, cos(a) * (1.3f - 0.6f * f) * p, -0.8f + 1.3f * f, sin(a) * (1.3f - 0.6f * f) * p, 0.3f * p * sin(PI * f), t, i, 1, ASH); } }
    }

    /** Ash Soldiers: two seals burn open ahead and ash climbs out of each, block on block, into a soldier with helm, sword and burning eyes; then the loose ash falls away from him. */
    private void rising(MagicMesh m, float t, float dur, float p) {
        float e = t / dur, left = 1 - smooth((e - 0.68f) / 0.32f);
        for (int s = -1; s <= 1; s += 2) {
            float z = s * 2.0f, open = ease(t / 6) * (1 - smooth((e - 0.75f) * 4));
            band(m, 0, -0.96f, z, 0.82f * open, 1.05f * open, 24, t * 0.08f * s, 0.07f, DARK, PALE, open);
            band(m, 0, -0.95f, z, 0.1f, 0.6f * open, 10, -t * 0.1f * s, 0.3f, EMBER, SOOT, open);
            for (int i = 0; i < BODY.length / 4; i++) {                                                   // feet first
                float y = BODY[i * 4 + 1], g = ease((e - (y + 0.9f) * 0.2f - 0.05f * rnd(i, s + 2)) / 0.2f), gone = smooth((e - 0.62f - (0.8f - y) * 0.1f) / 0.3f); if (g <= 0 || gone >= 1) continue;
                float a = i * 2.4f + s, q = (1 - g) * 0.9f + gone * (0.3f + rnd(i, 5));
                stone(m, cos(a) * q, -1 + (y + 1) * 1.6f * g - gone * (y + 0.9f) * 1.1f, z + BODY[i * 4 + 2] * 1.75f + sin(a) * q, BODY[i * 4 + 3] * 1.9f * (1 - gone), (1 - g) * 4, (1 - g + gone) * 3, SOOT, i % 6 == 0 ? PALE : ASH);
            }
            float g = ease((e - 0.36f) / 0.2f) * left;
            if (g > 0.05f) {
                box(m, 0, 2.37f, z, 0.32f * g, 0, 0, 0, 0.13f * g, 0, 0, 0, 0.35f * g, DARK, PALE, 1); box(m, 0, 2.58f, z, 0.24f * g, 0, 0, 0, 0.16f * g, 0, 0, 0, 0.07f * g, SOOT, ASH, 1);
                for (int eye = -1; eye <= 1; eye += 2) { bit(m, -0.24f, 2.09f, z + eye * 0.11f, 0.08f * g, 0, EMBER); m.sprite(SOFT, true, -0.34f, 2.09f, z + eye * 0.11f, 0.24f * g, 0, alpha(EMBER, g)); }
                float hz = z + s * 0.77f;
                point3(m, -0.14f, 0.75f, hz, -0.5f * g, 2.25f * g, s * 0.3f * g, 0.19f * g, 0.13f * g, 0.75f, 0.25f, 4, 0, DARK, PALE, 1); box(m, -0.14f, 0.75f, hz, 0.09f * g, 0, 0, 0, 0.07f * g, 0, 0, 0, 0.3f * g, SOOT, ASH, 1);
            }
            for (int k = 0; k < 3; k++) {
                int n = 12;
                for (int i = 0; i < n; i++) { float f = i / (n - 1f), a = k * TAU / 3 + f * 4.5f * s + t * 0.3f * s, q = (0.95f - 0.35f * f + 0.6f * (1 - left) * f); X[i] = cos(a) * q; Z[i] = z + sin(a) * q; Y[i] = -0.95f + 3.3f * f * ease(e / 0.45f); m.point(X[i], Y[i], Z[i], 0.3f * (1.1f - f) * left * open, alpha(k == 0 ? PALE : DARK, 0.8f * smooth(f * 3) * open)); }
                m.ribbon(SMOKE, false, 2, -t * 0.08f);
            }
            if (e < 0.4f) ripple(m, 0, -0.9f, z, 0, 1, 0, 1.8f, e / 0.4f, PALE);
            flakes(m, 0, -0.3f, z, 1.6f, (e - 0.6f) / 0.4f, 16, 4 + s);
        }
    }

    /** Cursed Ash, on the foe: the moths crawl and circle round it inside a cage of cursed ash, and violet shards of its mana are torn loose and carried up. */
    private void feeding(MagicMesh m, float t, float dur, float p) {
        float e = t / dur, in = ease(e * 5), left = 1 - smooth((e - 0.75f) / 0.25f);
        p *= 1.3f;
        for (int k = 0, n = m.some(8, 5); k < n; k++) {
            float a = k * 2.4f + t * 0.24f * (k % 2 == 0 ? 1 : -1), q = (1.15f + 0.45f * sin(t * 0.17f + k)) * p + (1 - in) * 1.2f + (1 - left) * 1.5f, y = -0.45f + 2.1f * frac(k * 0.37f) + 0.2f * sin(t * 0.25f + k * 2), dir = k % 2 == 0 ? 1 : -1;
            moth(m, cos(a) * q, y, sin(a) * q, 0.062f * p * (1 - 0.5f * (1 - left)), (float) Math.atan2(-sin(a) * dir, cos(a) * dir), 0.3f * sin(t * 0.3f + k), t * 2.1f + k);
        }
        for (int k = 0; k < 4; k++) {
            int n = 18;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f) * in, a = k * PI / 2 + f * 4 - t * 0.14f, q = p * (0.95f - 0.25f * sin(PI * f) - 0.5f * f * f * f); X[i] = cos(a) * q; Z[i] = sin(a) * q; Y[i] = -0.95f + 2.7f * f; W[i] = p * 0.17f * left * (0.3f + 0.7f * sin(PI * Math.min(1, i / (n - 1f) + 0.05f))); }
            rimmed(m, n, 4, SOOT, CURSE, left);
        }
        for (int i = 0, c = m.some(8, 4); i < c; i++) { float f = frac(t * 0.035f + i / (float) c), a = i * 2.4f + f * 3, q = (0.4f + 1.1f * f) * p, y = 0.6f + 2.4f * f; crystal(m, cos(a) * q, y, sin(a) * q, 0, 0.7f * p, 0, 0.18f * p, t * 0.2f + i, 0xFF5A1AA0, 0xFFE9C8FF, left * smooth(f * 5) * smooth((1 - f) * 4)); m.sprite(SOFT, true, cos(a) * q, y + 0.3f, sin(a) * q, 0.55f * p, 0, alpha(CURSE, 0.65f * left * (1 - f))); }
        band(m, 0, -0.95f, 0, 1.3f * p * in, 2.1f * p * in, 24, -t * 0.05f, 0.16f, SOOT, CURSE, left);
        m.halo(0, 0.4f, 0, 0.6f, 2.8f * p, alpha(CURSE, 0.6f * left)); if (e < 0.3f) flakes(m, 0, 0.2f, 0, 2.6f * p, e / 0.3f, 14, 6);
    }

    /** The snare springs: four ropes of ash whip up from the pegs, wrap the one inside from the legs to the chest and pull tight, knotted with embers. */
    private void snared(MagicMesh m, float t, float dur, float p) {
        float e = t / dur, shoot = ease(t / 7), tight = smooth((t - 6) / 7), left = 1 - smooth((e - 0.8f) / 0.2f), tug = 0.04f * sin(t * 0.9f) * clamp(1 - (t - 12) / 10);
        for (int k = 0; k < 4; k++) {
            float a0 = k * PI / 2 + PI / 4, px = cos(a0) * 1.7f * p, pz = sin(a0) * 1.7f * p, high = -0.4f + 0.7f * k;
            box(m, px, 0.0f, pz, 0.3f * left, 0, 0, 0, 1.0f * left, 0, 0, 0, 0.3f * left, SOOT, ASH, 1); bit(m, px, 1.3f, pz, 0.2f * left, t * 0.1f, EMBER);
            int n = 26, split = 9;
            for (int i = 0; i < n; i++) {
                if (i < split) { float f = i / (split - 1f); X[i] = mix(px, cos(a0) * (0.55f + 0.5f * (1 - tight)), f); Z[i] = mix(pz, sin(a0) * (0.55f + 0.5f * (1 - tight)), f); Y[i] = mix(0.05f, high, f) + 1.8f * sin(PI * f) * (1 - 0.6f * tight) + tug * sin(PI * f); }
                else { float f = (i - split + 1f) / (n - split), a = a0 + f * TAU * 1.15f, q = 0.42f + 0.6f * (1 - tight) + tug; X[i] = cos(a) * q; Z[i] = sin(a) * q; Y[i] = high + 0.34f * f; }
                W[i] = 0.2f * p * left;
            }
            rope(m, Math.max(2, (int) (n * shoot)), left);
            if (tight > 0.5f) { float a = a0 + TAU * 1.15f; bit(m, cos(a) * 0.47f, high + 0.34f, sin(a) * 0.47f, 0.11f * left, k, DARK); m.sprite(SPARK, true, cos(a) * 0.55f, high + 0.34f, sin(a) * 0.55f, 0.3f * p * clamp(1 - (t - 10) / 12) + 0.07f, t * 0.2f, alpha(HOT, left)); }
        }
        band(m, 0, -0.96f, 0, 1.9f * p, 2.05f * p, 40, 0, 0, DARK, PALE, left);
        if (t < 14) { ripple(m, 0, -0.9f, 0, 0, 1, 0, 2.6f * p, t / 14, PALE); m.light(0, 0.1f, 0, 1.6f * p, EMBER, 1 - t / 14); flakes(m, 0, -0.6f, 0, 2.3f * p, t / 14, 22, 3); }
        for (int i = 0, c = m.some(9, 4); i < c; i++) { float a = i * TAU / c + t * 0.03f; billow(m, cos(a) * 1.1f * p, -0.6f + 0.5f * ease(e * 2), sin(a) * 1.1f * p, 0.55f * p, t, i, left * clamp(1 - (t - 14) / 20), ASH); }
    }

    /** The returned spell bursts on its sender: a white-blue blast, a great cross of ash slashed through it, and the mouth of the trap snapping shut behind. */
    private void payback(MagicMesh m, float t, float dur, float p) {
        p *= 1.3f;
        float e = t / dur, out = ease(e * 3.5f), left = 1 - smooth((e - 0.45f) / 0.45f), ex = m.eye(0), ez = m.eye(2), h = Math.max(0.01f, len(ex, 0, ez)), sx = ez / h, sz = -ex / h;
        well(m, -ex / h * 0.6f, 0.2f, -ez / h * 0.6f, ex / h, 0, ez / h, 2.3f * p * out * (1 - smooth((e - 0.5f) * 3)), t * 0.45f, 0.9f, 1, 0.2f, 6);
        for (int s = -1; s <= 1; s += 2) {                                                                // the cross
            float g = ease((t - (s + 1) * 1.5f) / 5) * left;
            if (g < 0.05f) continue;
            point3(m, sx * -2.4f * p * g + ex / h * 0.5f, 0.2f - s * 1.9f * p * g, sz * -2.4f * p * g + ez / h * 0.5f, sx * 4.8f * p * g, s * 3.8f * p * g, sz * 4.8f * p * g, 0.26f * p * (1 - 0.6f * e) * left, 0.02f, 0.5f, 0.4f, 4, 0, SOOT, PALE, 1);
            seam(m, sx * -2.1f * p * g + ex / h * 0.8f, 0.2f - s * 1.65f * p * g, sz * -2.1f * p * g + ez / h * 0.8f, sx * 2.1f * p * g + ex / h * 0.8f, 0.2f + s * 1.65f * p * g, sz * 2.1f * p * g + ez / h * 0.8f, 0.13f * p, left);
        }
        m.light(0, 0.2f, 0, 2.8f * p, SPELL, clamp(1 - e * 2)); m.light(0, 0.2f, 0, 1.4f * p, WHITE, clamp(1 - e * 3));
        for (int i = 0; i < 10; i++) { float a = i * TAU / 10 + 0.2f, d = 2.2f * p * out; crystal(m, cos(a) * d * 0.6f, 0.2f + sin(a * 2 + i) * d * 0.35f, sin(a) * d * 0.6f, cos(a) * 0.9f * p * left, sin(a * 2 + i) * 0.45f * p, sin(a) * 0.9f * p * left, 0.13f * p * left, i, 0xFF1C6CB0, 0xFFD8F4FF, left); }
        ripple(m, 0, -0.9f, 0, 0, 1, 0, 3.2f * p, e / 0.6f, SPELL); ripple(m, 0, 0.2f, 0, ex, 0, ez, 2.6f * p, e / 0.5f, PALE);
        for (int i = 0, c = m.some(8, 4); i < c; i++) { float a = i * TAU / c; billow(m, cos(a) * 1.5f * p * out, -0.5f + 0.5f * e, sin(a) * 1.5f * p * out, 0.45f * p * out, t, i, left, i % 2 == 0 ? ASH : PALE); }
        flakes(m, 0, 0.2f, 0, 3.0f * p, e, 26, 8);
    }

    /** The pitfall gives way: a black pit, the broken edge standing up round it, grass blocks tumbling in and a column of ash thrown out of the dark. */
    private void collapse(MagicMesh m, float t, float dur, float p) {
        float e = t / dur, open = ease(t / 6) * (1 - smooth((e - 0.82f) / 0.18f)), R = 1.9f * p * open;
        band(m, 0, -0.95f, 0, 0.02f, R, 22, 0, 0.09f, 0xFF050306, 0xFF15101A, 1);
        band(m, 0, -0.94f, 0, R * 0.92f, R * 1.08f, 22, 0, 0.16f, DARK, ASH, open);
        for (int i = 0, n = m.some(13, 7); i < n; i++) {                                                 // the broken rim: slabs of ground tipped up
            float a = i * TAU / n, c = cos(a), d = sin(a), tip = 0.55f + 0.5f * rnd(i, 1), s = (0.55f + 0.25f * rnd(i, 2)) * p * open, x = c * (R + s * 0.4f), z = d * (R + s * 0.4f), y = -0.95f + s * 0.55f * sin(tip);
            float ux = -c * cos(tip), uy = sin(tip), uz = -d * cos(tip), vx = c * sin(tip), vy = cos(tip), vz = d * sin(tip);
            box(m, x, y, z, -d * s * 0.75f, 0, c * s * 0.75f, ux * s * 0.7f, uy * s * 0.7f, uz * s * 0.7f, vx * s * 0.28f, vy * s * 0.28f, vz * s * 0.28f, 0xFF2A1A10, 0xFF9A6E4A, 1);
            box(m, x + vx * s * 0.33f, y + vy * s * 0.33f, z + vz * s * 0.33f, -d * s * 0.76f, 0, c * s * 0.76f, ux * s * 0.71f, uy * s * 0.71f, uz * s * 0.71f, vx * s * 0.07f, vy * s * 0.07f, vz * s * 0.07f, 0xFF2E5418, 0xFF86C04A, 1);
        }
        for (int i = 0; i < 9; i++) {                                                                     // the blocks that fall in
            float f = clamp((t - i * 0.7f) / (dur * 0.6f)), a = i * 2.4f, q = R * (0.85f - 0.55f * f) * (0.5f + 0.5f * rnd(i, 3)), y = -0.75f + 2.3f * f * (1 - f) * (0.6f + rnd(i, 4)) - 0.7f * f * f * f, s = 0.36f * p * (1 - smooth((f - 0.6f) / 0.4f)) * clamp(t / 3);
            if (f <= 0 || s < 0.02f) continue;
            float c = cos(f * 5 + i), d = sin(f * 5 + i);
            box(m, cos(a) * q, y, sin(a) * q, c * s, d * s, 0, -d * s * 0.75f, c * s * 0.75f, 0, 0, 0, s, 0xFF2A1A10, 0xFF9A6E4A, 1);
            box(m, cos(a) * q - d * s * 0.9f, y + c * s * 0.9f, sin(a) * q, c * s * 1.02f, d * s * 1.02f, 0, -d * s * 0.2f, c * s * 0.2f, 0, 0, 0, s * 1.02f, 0xFF2E5418, 0xFF86C04A, 1);
        }
        float shoot = ease((t - 3) / 9), left = 1 - smooth((e - 0.5f) / 0.4f);
        for (int k = 0; k < 5; k++) {
            int n = 10; for (int i = 0; i < n; i++) { float f = i / (n - 1f), a = k * TAU / 5 + f * 3 + t * 0.2f, q = p * (0.4f + 1.1f * f * f); X[i] = cos(a) * q; Z[i] = sin(a) * q; Y[i] = -0.95f + 4.6f * p * f * shoot; W[i] = 0.6f * p * (1 - 0.7f * f) * left * shoot; }
            rimmed(m, n, 4, SOOT, ASH, left);
            for (int i = 0; i < n; i++) m.point(X[i], Y[i], Z[i], W[i] * 2.0f, alpha(PALE, 0.6f * left)); m.ribbon(SMOKE, false, 2, -t * 0.1f);
        }
        for (int i = 0, c = m.some(7, 4); i < c; i++) { float f = i / (c - 1f); billow(m, 0.3f * p * sin(i * 2.4f), -0.7f + 4.4f * p * f * shoot, 0.3f * p * cos(i * 2.4f), (0.7f + 0.9f * f) * p * shoot, t * 2, i, left, i % 2 == 0 ? PALE : ASH); }
        flakes(m, 0, -0.5f, 0, 2.6f * p, (e - 0.1f) / 0.8f, 24, 11);
    }

    /** The mine goes off: a white flash, a ball of fire and ash that climbs into a capped column, the ring of the blast and lumps flung out to its full reach. */
    private void blast(MagicMesh m, float t, float dur, float p) {
        float e = t / dur, out = ease(e * 2.8f), left = 1 - smooth((e - 0.6f) / 0.4f), R = 2.5f * p, up = ease(e * 1.6f);
        m.light(0, -0.3f, 0, 3.2f * p, EMBER, clamp(1 - e * 2.2f)); m.light(0, -0.3f, 0, 1.6f * p, WHITE, clamp(1 - e * 4));
        for (int i = 0, n = m.some(9, 5); i < n; i++) { float a = i * TAU / n, q = R * 0.32f * out, hot = clamp(1 - e * 1.7f - 0.15f * rnd(i, 1)); FlowSoft.lump(m, cos(a) * q, -0.55f + 0.4f * rnd(i, 2) + 0.4f * up, sin(a) * q, 0.5f * p * ease(e * 6) * left, hot, ASH, i, t); }
        for (int i = 0; i < 4; i++) FlowSoft.lump(m, 0.15f * sin(i * 2), -0.5f + i * 0.75f * p * up, 0.15f * cos(i * 2), (0.55f - 0.05f * i) * p * left * ease(e * 5), clamp(1 - e * 1.6f), DARK, i + 4, t);
        float top = -0.5f + 3.0f * p * up;
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float a = i * TAU / n + t * 0.05f, q = R * (0.22f + 0.24f * out); FlowSoft.lump(m, cos(a) * q, top - 0.2f * p * up, sin(a) * q, 0.45f * p * up * left, clamp(0.8f - e * 1.8f), ASH, i + 9, t * 2); }
        FlowSoft.lump(m, 0, top + 0.2f * p, 0, 0.75f * p * up * left, clamp(0.9f - e * 1.6f), DARK, 30, t);
        for (int i = 0, n = m.some(16, 8); i < n; i++) { float a = i * 2.4f + t * 0.06f, q = R * (0.15f + 0.35f * rnd(i, 7)) * out, y = top - 0.3f * p * up + 0.7f * p * (rnd(i, 8) - 0.4f); stone(m, cos(a) * q, y, sin(a) * q, 0.13f * p * up * left, t * 0.2f + i, i, i % 3 == 0 ? DEEP : SOOT, i % 3 == 0 ? (e < 0.5f ? HOT : ASH) : DARK); if (i % 2 == 0) m.sprite(CLOUD, false, cos(a) * q * 1.3f, y, sin(a) * q * 1.3f, 0.5f * p * up * left, a, alpha(DARK, 0.75f * left)); }
        for (int i = 0; i < 12; i++) { float a = i * TAU / 12 + 0.26f, d = R * 1.05f * out, y = -0.95f + (1.8f + 0.8f * rnd(i, 3)) * p * 4 * e * (1 - e) * (i % 3 == 0 ? 1.4f : 0.7f); stone(m, cos(a) * d, y, sin(a) * d, (0.1f + 0.08f * rnd(i, 4)) * p * left, t * 0.5f + i, t * 0.3f, SOOT, i % 4 == 0 ? HOT : ASH); int c = 5; for (int k = 0; k < c; k++) { float f = k / (c - 1f), ee = Math.max(0, e - 0.16f * (1 - f)), dd = R * 1.05f * ease(ee * 2.8f); m.point(cos(a) * dd, -0.95f + (1.8f + 0.8f * rnd(i, 3)) * p * 4 * ee * (1 - ee) * (i % 3 == 0 ? 1.4f : 0.7f), sin(a) * dd, 0.11f * p * f, alpha(i % 4 == 0 ? EMBER : ASH, 0.9f * f * left)); } m.ribbon(SMOKE, false, 1, 0); }
        for (int i = 0; i < 9; i++) { float a = i * TAU / 9, d = R * out; thorn(m, cos(a) * d * 0.55f, -0.95f, sin(a) * d * 0.55f, cos(a) * d * 0.45f, 0.5f * p * (1 - e), sin(a) * d * 0.45f, 0.22f * p * left, SOOT, ASH); }
        ripple(m, 0, -0.9f, 0, 0, 1, 0, R * 1.35f, e / 0.55f, HOT); band(m, 0, -0.96f, 0, 0.3f * p, R * 0.75f * out, 24, 0, 0.3f, 0xFF2E2832, 0xFF57505E, left);
        flakes(m, 0, -0.3f, 0, R * 1.3f, e, 28, 13);
    }

    /** A cinder lands: broken coal bursts out and a tuft of flame clings to whoever it hit. */
    private void cinderHit(MagicMesh m, float t, float dur, float p) {
        float e = t / dur, out = ease(e * 3), left = 1 - smooth((e - 0.6f) / 0.4f);
        m.light(0, 0, 0, 2.4f * p, EMBER, clamp(1 - e * 2)); m.light(0, 0, 0, 1.1f * p, HOT, clamp(1 - e * 3));
        for (int i = 0; i < 9; i++) { float a = i * TAU / 9, d = (1.2f + 0.7f * rnd(i, 1)) * p * out; rock(m, cos(a) * d, 0.2f + 1.2f * p * Math.abs(sin(a * 3)) * out - 1.3f * e * e, sin(a) * d, 0.24f * p * left, t * 0.6f + i, i % 2 == 0 ? DEEP : SOOT, i % 2 == 0 ? HOT : ASH); }
        for (int i = 0; i < 9; i++) { float a = i * TAU / 9 + 0.4f, q = (0.35f + 0.45f * (i % 3) / 2f) * p, high = (1.2f + 1.6f * rnd(i, 2)) * p * out; for (int k = 0; k <= 5; k++) { float f = k / 5f, lean = q * (1 + 0.9f * f * f) + 0.18f * f * sin(t * 0.8f - f * 4 + i); m.point(cos(a) * lean, -0.85f + high * f, sin(a) * lean, 0.34f * p * (0.55f + 1.3f * f - 1.85f * f * f) * left, alpha(blend(DEEP, HOT, f), 0.95f - 0.5f * f * f)); } m.ribbon(FLAME, false, 0.8f, t * 0.07f + i * 0.3f); }
        ripple(m, 0, -0.85f, 0, 0, 1, 0, 2.6f * p, e / 0.6f, HOT); band(m, 0, -0.95f, 0, 0.1f, 1.1f * p * out, 14, 0, 0.3f, DEEP, SOOT, left); flakes(m, 0, 0, 0, 2.4f * p, e, 16, 15);
    }
}
