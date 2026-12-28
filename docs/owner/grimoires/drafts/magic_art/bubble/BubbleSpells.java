package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowWet.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Bubble Magic, one drawing for every spell: rainbow soap with a hard bright rim and a window of light, white foam, pops, and bath fun. */
final class BubbleSpells extends MagicArt {
    private static final String[] PAGES = {"bubble_strike", "bubble_barrage", "foam_blind", "bubble_trap", "bubble_burst", "bubble_ride", "bubble_barrier", "bubble_skin",
            "bubble_refresher", "bubble_mines", "great_bubble", "rainbow_cocoon", "soap_slide", "bubble_whirl", "bubble_bath"};
    private static final int STRIKE = 0, BARRAGE = 1, FOAM = 2, TRAP = 3, BURST = 4, RIDE = 5, BARRIER = 6, SKIN = 7, REFRESH = 8, MINES = 9, GREAT = 10, COCOON = 11, SLIDE = 12, WHIRL = 13, BATH = 14;
    private static final int SKY = 0xFFBFE6FF, WHITE = 0xFFFFFFFF, ROSE = 0xFFFF78D0, AQUA = 0xFF38D4FF, GOLD = 0xFFFFDC48, VIOLET = 0xFF9C6CFF, DEEP = 0xFF1E58B8, FOAMD = 0xFF86AEDA, MINT = 0xFF70F0B0;
    private static final int[] RAINBOW = {0xFFFF3C50, 0xFFFF9020, 0xFFFFE030, 0xFF38DC60, 0xFF28D4FF, 0xFF3C6CFF, 0xFFA850FF};
    private static final int KIT = NAMES.length - 1;
    private static final PaintFigure SHELL = new PaintFigure("bubble_shell", KIT), DUCK = new PaintFigure("bubble_duck", KIT), SOAP = new PaintFigure("bubble_soap", KIT);
    private static final float[] G = new float[10];

    @Override String[] pages() { return PAGES; }

    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        switch (spell) {
            case STRIKE -> strike(m, t, dur, len, p);
            case BARRAGE -> barrage(m, t, dur, len, p);
            case FOAM -> foamSpray(m, t, dur, len);
            case TRAP -> flick(m, t, dur, len, p);
            case SLIDE -> slide(m, t, dur, len);
            default -> { return false; }
        }
        return true;
    }

    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        switch (spell) {
            case TRAP -> trapHold(m, t, dur, r);
            case BURST -> swell(m, t, dur, r);
            case RIDE -> mount(m, t, dur);
            case BARRIER -> barrier(m, t, dur, r);
            case SKIN -> skin(m, t, dur);
            case REFRESH -> shell(m, t, dur, r);
            case MINES -> mine(m, t, dur, r);
            case GREAT -> { if (r >= 3) dome(m, t, dur, r); else wrap(m, t, dur, r); }
            case COCOON -> { if (r >= 4) tide(m, t, dur, r); else cocoon(m, t, dur, r); }
            case WHIRL -> whirl(m, t, dur, r);
            case BATH -> bath(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }

    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        switch (spell) {
            case STRIKE -> softPop(m, t, dur, p);
            case BARRAGE -> liftPop(m, t, dur, p);
            case TRAP -> sharpPop(m, t, dur, p);
            case BURST -> erupt(m, t, dur, p);
            case RIDE -> takeOff(m, t, dur);
            case BARRIER -> seal(m, t, dur);
            case REFRESH -> soothe(m, t, dur, p);
            case MINES -> mineBlast(m, t, dur, p);
            case GREAT -> { if (dur > 27) bigBurst(m, t, dur); else smallBurst(m, t, dur, p); }
            case COCOON -> { if (p >= 1.2f) rainbowSplash(m, t, dur); else rainbowSeal(m, t, dur); }
            default -> { return false; }
        }
        return true;
    }

    // ------------------------------------------------------------------ soap
    /** The colour that runs over the skin, {@code h} round and round. */
    private static int hue(float h) {
        float v = frac(h) * 4; int q = (int) v; float f = smooth(v - q);
        return q == 0 ? blend(AQUA, ROSE, f) : q == 1 ? blend(ROSE, GOLD, f) : q == 2 ? blend(GOLD, VIOLET, f) : blend(VIOLET, AQUA, f);
    }

    /** The skin of one bubble: clear in the middle, coloured to the rim, trembling; a window of light in it. */
    private static void skinOf(MagicMesh m, float x, float y, float z, float r, float high, float t, int seed, int sides, float left) {
        int n = m.some(sides, 6), rows = Math.max(4, n * 2 / 3);
        for (int k = 0; k <= rows; k++) for (int i = 0; i <= n; i++) {
            float a = PI * k / rows, b = TAU * (i % n) / n, c = -cos(a), s = sin(a), wob = 1 + 0.035f * sin(b * 2 + t * 0.45f + seed) * s + 0.025f * sin(a * 3 - t * 0.38f + seed * 2), u = cos(b) * s, w = sin(b) * s, px = x + u * r * wob, py = y + c * r * high * wob, pz = z + w * r * wob;
            float ex = m.eye(0) - px, ey = m.eye(1) - py, ez = m.eye(2) - pz, l = Math.max(1e-4f, len(ex, ey, ez)), rim = 1 - Math.abs(u * ex + c * ey + w * ez) / l;
            int col = blend(hue(0.5f * c + 0.35f * sin(b + t * 0.05f + seed) + 0.9f * rim + t * 0.012f + seed * 0.37f), WHITE, 0.10f + 0.35f * rim * rim * rim);
            m.node(px, py, pz, 0.5f, 0.5f, alpha(col, left * clamp(0.17f + 0.83f * rim * rim)));
        }
        m.net(SOFT, false, n + 1);
        m.facing(x, y, z, G);
        for (int k = 0; k < (sides > 9 ? 2 : 1); k++) {                                        // the window: upper left, its faint twin low on the other side
            for (int i = 0; i <= 6; i++) {
                float f = i / 6f, a = (k == 0 ? 1.9f : -1.0f) + 1.15f * f, u = cos(a) * 0.70f, v = sin(a) * 0.70f, o = 0.72f;
                m.point(x + (G[3] * u + G[6] * v + G[0] * o) * r, y + (G[4] * u + G[7] * v + G[1] * o) * r * high, z + (G[5] * u + G[8] * v + G[2] * o) * r, 0.11f * r * sin(PI * (0.10f + 0.8f * f)), alpha(WHITE, left * (k == 0 ? 1 : 0.55f)));
            }
            m.ribbon(SOFT, false, 0, 0.5f);
        }
        m.sprite(SPARK, true, x + (-G[3] * 0.42f + G[6] * 0.46f + G[0] * 0.78f) * r, y + (-G[4] * 0.42f + G[7] * 0.46f + G[1] * 0.78f) * r * high, z + (-G[5] * 0.42f + G[8] * 0.46f + G[2] * 0.78f) * r, 0.34f * r, 0.4f, alpha(WHITE, 0.95f * left));
    }

    /** Its hard outline, the thing that reads from far off: a band of running colour with a thin blue edge outside it. Never below {@code floor}. */
    private static void outline(MagicMesh m, float x, float y, float z, float r, float high, float wide, float t, int seed, float floor, float left) {
        if (r < 0.03f || left < 0.04f) return;
        m.facing(x, y, z, G); int n = Math.max(10, m.some(r < 0.3f ? 12 : r < 1.6f ? 20 : 30, 10));
        for (int o = 0; o < 2; o++) {
            float q = o == 0 ? r * 1.02f + wide * 0.75f : r * 0.99f;
            for (int i = 0; i <= n; i++) {
                float a = -PI / 2 + TAU * (i % n) / n, u = cos(a) * q, v = sin(a) * q;
                if (y + (G[4] * u + G[7] * v) * high < floor) continue;
                m.point(x + G[3] * u + G[6] * v, y + (G[4] * u + G[7] * v) * high, z + G[5] * u + G[8] * v, o == 0 ? wide * 0.45f : wide, alpha(o == 0 ? DEEP : blend(hue(i / (float) n * 1.5f + t * 0.02f + seed * 0.31f), WHITE, 0.25f), left * (o == 0 ? 0.8f : 1)));
            }
            m.ribbon(RIBBON, false, 0, 0.5f);
        }
    }

    /** A whole bubble. One that drifts right up to the eye thins away, so it never covers the view. */
    private static void bubble(MagicMesh m, float x, float y, float z, float r, float high, float t, int seed, int sides, float left) {
        m.facing(x, y, z, G);
        left *= smooth((G[9] - r - 0.6f) / 1.6f);
        if (r < 0.03f || left < 0.04f) return;
        skinOf(m, x, y, z, r, high, t, seed, sides, left);
        outline(m, x, y, z, r, high, 0.022f + 0.05f * Math.min(r, 1.6f), t, seed, -99, left);
    }

    /** A small one, cheap: a ring, a thin fill and a point of light. About 12 faces. */
    private static void mini(MagicMesh m, float x, float y, float z, float r, float t, int seed, float left) {
        if (r < 0.02f || left < 0.04f) return;
        m.facing(x, y, z, G); int n = r > 0.2f ? 14 : 9;
        left *= smooth((G[9] - 1.5f) / 2.5f);                                                   // one right at the eye would cover the view
        if (left < 0.04f) return;
        for (int i = 0; i <= n; i++) {
            float a = TAU * (i % n) / n, u = cos(a) * r, v = sin(a) * r;
            m.point(x + G[3] * u + G[6] * v, y + G[4] * u + G[7] * v, z + G[5] * u + G[8] * v, r * 0.19f, alpha(blend(hue(i / (float) n + seed * 0.29f + t * 0.015f), DEEP, 0.12f + 0.2f * (a > 4 && a < 5.3f ? 1 : 0)), left));
        }
        m.ribbon(RIBBON, false, 0, 0.5f);
        m.sprite(SOFT, false, x, y, z, r * 1.05f, 0, alpha(SKY, 0.38f * left));
        m.sprite(SPARK, true, x + (-G[3] + G[6]) * 0.36f * r, y + (-G[4] + G[7]) * 0.36f * r, z + (-G[5] + G[8]) * 0.36f * r, r * 0.6f, 0, alpha(WHITE, left));
    }

    /** A heap of foam: white lumps that swell and sink. */
    private static void foam(MagicMesh m, float x, float y, float z, float s, int lumps, int seed, float t, float left) {
        if (s < 0.03f) return;
        dye(FOAMD, WHITE, WHITE);
        for (int i = 0; i < lumps; i++) {
            float a = i * 2.4f + seed, q = s * (i == 0 ? 0 : 0.8f + 0.3f * rnd(i, seed)), r = s * (i == 0 ? 0.85f : 0.45f + 0.28f * rnd(i, seed + 1)) * (1 + 0.08f * sin(t * 0.3f + i * 2));
            glob(m, x + cos(a) * q, y + r * 0.35f + (i % 3 == 2 ? 0.5f * s : 0), z + sin(a) * q, 0, 1, 0, r, 0, 0, i, i == 0 ? 8 : 6, left);
        }
    }

    /** A crown of suds: lumps thrown out and up in a ring, small ones round each, falling back. {@code e} 0..1. */
    private static void suds(MagicMesh m, float y, float reach, float high, float e, int many, int salt, float t) {
        if (e <= 0 || e >= 1) return;
        dye(FOAMD, WHITE, WHITE);
        for (int i = 0, n = m.some(many, many / 2); i < n; i++) {
            float a = i * TAU / n + 0.3f * rnd(i, salt), k = 0.6f + 0.4f * rnd(i, salt + 1), o = reach * (0.3f + 0.7f * ease(e * 1.4f)) * (0.75f + 0.25f * k), h = y + high * k * sin(PI * clamp(e * 0.95f + 0.03f)), R = Math.min(0.22f, reach * 0.085f) * (0.7f + 0.6f * rnd(i, salt + 2)) * (1 - smooth((e - 0.55f) / 0.45f)) * smooth(e * 10);
            if (R < 0.03f) continue;
            float x = cos(a) * o, z = sin(a) * o, lean = 1.2f - 2.4f * e;
            glob(m, x, h, z, cos(a), lean, sin(a), R, 0.4f, t, i, 6, 1);                            // a clot of froth: one lump, two small ones, a bubble on it
            glob(m, x - sin(a) * R * 1.3f, h - R * 0.3f, z + cos(a) * R * 1.3f, cos(a), lean, sin(a), R * 0.68f, 0.2f, t, i + 3, 5, 1);
            glob(m, x * 0.86f, y + (h - y) * 0.65f, z * 0.86f, cos(a), lean, sin(a), R * 0.6f, 0.8f, t, i + 5, 5, 1);
            mini(m, x * 1.06f, h + R * 1.4f, z * 1.06f, R * 1.05f, t, i, 1);
        }
    }

    /** The skin tears: rags of it curl away, drops fly, sparks. {@code e} 0..1. */
    private static void pop(MagicMesh m, float x, float y, float z, float r, float e, int many, int seed) {
        if (e <= 0 || e >= 1) return;
        sparks(m, x, y, z, r * 1.6f, e, many, seed, WHITE, AQUA);
        dye(0xFF4CA8E0, 0xFFE4F8FF, WHITE);
        for (int i = 0, n = m.some(many, many / 3); i < n; i++) {
            float v = r * (1 + 0.9f * ease(e) * (0.5f + rnd(i, seed))), dx = way(i, n, 0), dy = way(i, n, 1), dz = way(i, n, 2);
            glob(m, x + dx * v, y + dy * v - 1.2f * r * e * e, z + dz * v, dx, dy - 2.5f * e, dz, r * (0.05f + 0.06f * rnd(i, seed + 1)) * (1 - e * e), 0.6f, 0, i, 5, 1);
        }
        for (int i = 0, n = m.some(9, 4); i < n; i++) {
            float a = i * TAU / n + seed, v = r * (0.95f + 0.55f * ease(e)), up = 0.75f * sin(i * 2.1f);
            for (int k = 0; k <= 8; k++) {
                float f = k / 8f, b = a + (f - 0.5f) * 1.0f * (1 - 0.4f * e), s = (float) Math.sqrt(1 - up * up);
                m.point(x + cos(b) * s * v, y + (up + 0.10f * sin(f * 3 + i)) * v - r * e * e, z + sin(b) * s * v, r * 0.17f * sin(PI * f) * (1 - e), alpha(blend(hue(i * 0.23f), WHITE, 0.35f), (1 - e)));
            }
            m.ribbon(RIBBON, false, 0, 0.5f);
        }
    }

    /** A flat ring of running colour round the axis along x (in a flight) or y (on the ground). */
    private static void ring(MagicMesh m, float x, float y, float z, boolean upright, float r, float wide, float t, float turn, float left) {
        if (r < 0.04f || left < 0.04f) return;
        int n = Math.max(12, m.some(r > 2.5f ? 40 : 24, 12));
        for (int o = 0; o < 2; o++) {
            float q = o == 0 ? r + wide : r;
            for (int i = 0; i <= n; i++) {
                float a = TAU * (i % n) / n, c = cos(a) * q, s = sin(a) * q;
                m.point(upright ? x : x + c, upright ? y + c : y, z + s, o == 0 ? wide * 0.55f : wide, alpha(o == 0 ? DEEP : blend(hue(i / (float) n * 2 + turn + t * 0.02f), WHITE, 0.3f), left * (o == 0 ? 0.75f : 1)));
            }
            m.ribbon(RIBBON, false, 0, 0.5f);
        }
    }

    /** A thick line of running colour between two points, thin at its tail. */
    private static void trail(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float wide, int col, float left) {
        for (int i = 0; i <= 4; i++) { float f = i / 4f; m.point(mix(x0, x1, f), mix(y0, y1, f), mix(z0, z1, f), wide * (0.15f + 0.85f * f), alpha(col, left * f)); }
        m.ribbon(RIBBON, false, 0, 0.5f);
    }

    // ------------------------------------------------------------------ Bubble Strike
    /** One hard bubble shot like a fist: a puff of breath at the hand, rings torn into the air behind it, two small ones spinning round it. */
    private static void strike(MagicMesh m, float t, float dur, float len, float p) {
        float go = clamp(t / (dur * 0.93f)), x = 1.2f + (len - 1.2f) * go, r = 1.05f * p * (0.45f + 0.55f * ease(t / 3)), end = 1 - smooth((t - dur + 1.5f) / 1.5f);
        for (int i = 0; i < 3; i++) { float e = (t - i * 1.1f) / 8; if (e > 0 && e < 1) ring(m, 1.5f + i * 0.5f, 0, 0, true, (0.7f + (1.3f + 0.5f * i) * ease(e)) * p, 0.20f * p * (1 - 0.7f * e), t, i * 0.3f, 1 - e * e); }
        for (int i = 1; i <= 5; i++) { float xi = 1.2f + (len - 1.2f) * i / 6f, e = (t - dur * 0.93f * i / 6f) / 9; if (e > 0 && e < 1) ring(m, xi, 0, 0, true, (0.9f + 1.4f * ease(e)) * p, 0.28f * p * (1 - 0.5f * e), t, i * 0.21f, (1 - e * e * e * e) * end); }
        float tail = Math.min(x - 0.8f, 5f);
        for (int s = 0; s < 3; s++) {
            for (int i = 0; i <= 14; i++) { float f = i / 14f, xx = x - (1 - f) * tail, a = xx * 1.6f + s * TAU / 3 - t * 0.5f, q = p * (0.35f + 0.75f * f); m.point(xx, sin(a) * q, cos(a) * q, 0.24f * p * f, alpha(hue(s * 0.33f + f * 0.4f), end * smooth(f * 3))); }
            m.ribbon(RIBBON, false, 0, 0.5f);
        }
        bubble(m, x, 0, 0, r, 1 + 0.07f * sin(t * 2.2f), t, 3, 16, end);
        ring(m, x + r * 0.95f, 0, 0, true, r * 0.6f, 0.12f * p, t, 0.5f, 0.9f * end);       // the bow wave
        for (int i = 0; i < 2; i++) { float a = t * 0.45f + i * PI; bubble(m, x - 0.5f * p, cos(a) * 2.1f * p, sin(a) * 2.1f * p, 0.55f * p * smooth(t / 3), 1, t, i + 5, 10, end);
            trail(m, x - 0.5f * p - Math.min(x - 1, 3.5f), cos(a - 1) * 1.8f * p, sin(a - 1) * 1.8f * p, x - 0.9f * p, cos(a) * 2.1f * p, sin(a) * 2.1f * p, 0.16f * p, hue(i * 0.5f), end); }
        for (int i = 0, n = m.some(9, 5); i < n; i++) { float f = (i + 0.5f) / n, age = (t - dur * 0.93f * f) / 8; if (age > 0 && age < 1) { float a = i * 2.4f; mini(m, 1.2f + (len - 1.2f) * f, sin(a) * (0.8f + 0.9f * age) * p + 0.6f * age, cos(a) * (1.0f + 0.9f * age) * p, (0.18f + 0.16f * rnd(i, 1)) * p, t, i, (1 - age * age) * end); } }
    }
    /** The soft pop at the end of its flight. */
    private static void softPop(MagicMesh m, float t, float dur, float p) {
        float e = t / dur, k = 3.2f * p, up = 0.45f * k * ease(e * 2);
        m.light(0, 0, 0, k, SKY, clamp(1 - e * 4));
        if (e < 0.16f) bubble(m, 0, 0, 0, k * (0.45f + 3 * e), 1, t, 3, 14, 1);
        else {
            float h = (e - 0.16f) / 0.84f;
            pop(m, 0, 0, 0, k * 0.8f, h * 1.3f, 16, 4);
            outline(m, 0, up, 0, k * (0.95f + 0.75f * ease(h)), 1, 0.3f * (1 - h) + 0.03f, t, 2, -99, clamp((1 - h) * 1.6f));
            for (int i = 0, n = m.some(10, 5); i < n; i++) { float v = k * (0.3f + 0.8f * ease(h)) * (0.7f + 0.5f * rnd(i, 2)); mini(m, way(i, n, 0) * v, way(i, n, 1) * v * 0.7f + 1.1f * h, way(i, n, 2) * v, k * (0.09f + 0.09f * rnd(i, 3)) * smooth(h * 6), t, i, 1 - smooth((h - 0.6f) / 0.4f)); }
            for (int i = 0; i < 3; i++) { float a = i * TAU / 3 + 0.5f; bubble(m, cos(a) * 0.55f * k, up + (0.7f + 0.45f * i) * k * ease(h), sin(a) * 0.55f * k, (0.28f - 0.04f * i) * k * smooth(h * 4), 1, t, i + 8, 9, 1 - smooth((h - 0.7f) / 0.3f)); }
        }
    }

    // ------------------------------------------------------------------ Bubble Barrage
    /** Blown through a big gold wand ring: a gust of bubbles bursts out round the caster, three fat ones tumble out in a widening clutch. Five of these make the fan. */
    private static void barrage(MagicMesh m, float t, float dur, float len, float p) {
        float s = p / 0.6f, x = 1.0f + (len - 1.0f) * clamp(t / dur), end = 1 - smooth((t - dur + 2) / 2);
        if (t < 10) {
            float e = t / 10, left = 1 - smooth((e - 0.6f) / 0.4f), R = 1.55f * s * ease(t / 2);
            hoop(m, 1.7f, 0, 0, 1, 0, 0, R, 0.17f, 0.17f, 0, 22, 0xFFE09418, 0xFFFFF4A8, left);
            ring(m, 1.7f, 0, 0, true, R * 0.84f, 0.13f, t, 0, left);                              // the soap film in it
            ring(m, 1.9f + e, 0, 0, true, (1.4f + 1.8f * ease(e)) * s, 0.2f * (1 - 0.7f * e), t, 0.3f, 1 - e * e);
            for (int i = 0, n = m.some(10, 5); i < n; i++) { float a = i * TAU / n + 0.3f, q = (1.0f + (1.9f + 0.7f * (i % 2)) * ease(e)) * s; mini(m, 1.6f + 2.5f * e, cos(a) * q, sin(a) * q, (0.30f + 0.18f * rnd(i, 4)) * s * smooth(t / 2), t, i, 1 - e * e * e); }
        }
        for (int i = 0; i < 3; i++) {
            float a = t * 0.4f + i * TAU / 3, o = (0.45f + 1.55f * smooth(t / 5)) * s, xx = x - i * 0.5f;
            float R = (0.86f - 0.09f * i) * s * (0.5f + 0.5f * smooth(t / 3));
            if (xx > 0.8f) { bubble(m, xx, cos(a) * o, sin(a) * o, R, 1 + 0.08f * sin(t * 1.8f + i * 2), t, i * 3 + 1, 9, end); outline(m, xx, cos(a) * o, sin(a) * o, R, 1, 0.17f * s * smooth(t / 5), t, i * 3 + 1, -99, end); }
        }
        for (int i = 0, n = m.some(14, 7); i < n; i++) { float f = (i + 0.6f) / (n + 1), age = (t - dur * f) / 9, a = i * 2.3f, q = (0.9f + 1.5f * ease(age)) * s; if (age > 0 && age < 1) mini(m, 1.0f + (len - 1.0f) * f, sin(a) * q + 0.5f * age, cos(a) * q, (0.26f + 0.2f * rnd(i, 2)) * s, t, i, 1 - age * age * age); }
        if (x > 2) for (int k = 0; k < 3; k++) { float a = t * 0.4f + k * TAU / 3; trail(m, Math.max(1, x - 9f), cos(a) * 0.8f * s, sin(a) * 0.8f * s, x - 0.4f, cos(a) * 2.0f * s, sin(a) * 2.0f * s, 0.34f * s, k == 0 ? ROSE : k == 1 ? AQUA : GOLD, end); }
    }
    /** A small pop that lifts: three bubbles carry upward off the one that was hit. */
    private static void liftPop(MagicMesh m, float t, float dur, float p) {
        float e = t / dur, k = p / 0.35f;
        m.light(0, 0, 0, 1.8f * k, SKY, clamp(1 - e * 4));
        pop(m, 0, 0, 0, 1.25f * k, e * 1.5f, 12, 7);
        outline(m, 0, 0, 0, (0.6f + 1.2f * ease(e * 2)) * k, 1, 0.18f * (1 - e), t, 1, -99, clamp(1 - e * 1.8f));
        if (e < 0.75f) ring(m, 0, -0.7f, 0, false, (0.4f + 1.9f * ease(e * 1.4f)) * k, 0.2f * (1 - e), t, 0, 1 - e / 0.75f);
        for (int i = 0; i < 3; i++) {
            float g = clamp((e - 0.04f * i) / (0.8f + 0.06f * i)), a = i * TAU / 3 + e * 3, q = (1.1f + 0.9f * e) * k, y = (-0.3f + 2.4f * ease(g) + 0.45f * i * g) * k, x = cos(a) * q, z = sin(a) * q;
            if (g < 1) { trail(m, x * 0.55f, y - 2.2f * k * g, z * 0.55f, x, y - 0.6f * k, z, 0.22f * k, hue(i * 0.33f), 1 - g); bubble(m, x, y, z, (0.74f - 0.1f * i) * k * smooth(g * 6), 1, t, i + 2, 9, 1); }
            else sparks(m, x, y, z, 1.9f * k, (e - 0.84f) / 0.16f, 6, i, WHITE, AQUA);
        }
        for (int i = 0, n = m.some(8, 4); i < n; i++) { float a = i * 2.4f, q = (0.6f + 1.2f * ease(e)) * k; mini(m, cos(a) * q, (way(i, n, 1) * 0.7f + 0.9f * e) * k, sin(a) * q, 0.18f * k * smooth(e * 8), t, i, 1 - smooth((e - 0.6f) / 0.4f)); }
    }

    // ------------------------------------------------------------------ Foam Blind
    /** A thick wave of soap suds sprayed in a cone: heaps of white lumps that roll out, swell and settle, with glossy bubbles riding on them. */
    private static void foamSpray(MagicMesh m, float t, float dur, float len) {
        float end = smooth((t - dur + 8) / 8);
        for (int i = 0, n = m.some(18, 10); i < n; i++) {
            float side = ((i % 6) - 2.5f) / 2.5f + (rnd(i, 1) - 0.5f) * 0.25f, f = 0.2f + 0.8f * frac(i * 0.381f + 0.1f), g = ease((t - 3.5f * f + 2) / 9);
            float a = side * 0.66f, d = 1.2f + (len - 1.2f) * f * g, x = cos(a) * d, z = sin(a) * d, y = -0.55f + (rnd(i, 2) - 0.5f) * 0.9f * f * 2 * g - 0.9f * smooth((t - 9) / (dur - 9)) * f;
            float r = (0.18f + 0.46f * f) * smooth(t / 3 + 0.2f - f * 0.5f) * (1 - 0.85f * end) * (0.8f + 0.4f * rnd(i, 3));
            if (g <= 0 || r < 0.05f) continue;
            dye(FOAMD, WHITE, WHITE);
            glob(m, x, y, z, cos(a), 0.2f * sin(t * 0.4f + i), sin(a), r, 0.25f * (1 - g), t * 0.5f, i, 7, 1);
            for (int k = 0; k < 2; k++) { float b = k * PI + i * 1.3f; glob(m, x + cos(b) * r * 0.85f * sin(a), y + sin(b) * r * 0.7f, z - cos(b) * r * 0.85f * cos(a), 0, 1, 0, r * (0.60f - 0.08f * k), 0, t * 0.5f, i + k + 1, 5, 1); }
            mini(m, x - cos(a) * r * 0.5f + 0.15f, y + r * 1.05f, z - sin(a) * r * 0.5f + (rnd(i, 4) - 0.5f) * r, r * 0.68f, t, i, 1 - end);
            if (i % 2 == 0) mini(m, x - cos(a) * r, y - r * 0.2f, z - sin(a) * r + (rnd(i, 8) - 0.5f) * r * 2, r * 0.42f, t, i + 2, 1 - end);
        }
        dye(FOAMD, WHITE, WHITE);
        for (int i = 0, n = m.some(18, 8); i < n; i++) {                                     // froth between the heaps
            float a = (rnd(i, 11) - 0.5f) * 1.25f, g = ease((t - 0.2f * i) / 8), d = 1.2f + (len - 1.6f) * (0.1f + 0.9f * rnd(i, 12)) * g, r = 0.24f * smooth(t / 4) * (1 - 0.85f * end) * (0.6f + rnd(i, 13));
            if (g > 0) glob(m, cos(a) * d, -0.75f - 0.6f * smooth((t - 9) / (dur - 9)) * rnd(i, 12), sin(a) * d, cos(a), 0, sin(a), r, 0.5f * (1 - g), t * 0.5f, i + 9, 5, 1);
        }
        for (int i = 0, n = m.some(16, 8); i < n; i++) {                                     // spray flying ahead of the suds
            float a = (rnd(i, 5) - 0.5f) * 1.5f, g = clamp((t - 0.25f * i) / 13), d = 1.3f + (len + 0.3f) * ease(g);
            if (g > 0 && g < 1) mini(m, cos(a) * d, -0.2f + (rnd(i, 6) - 0.4f) * 1.8f * g - 0.6f * g * g, sin(a) * d, 0.12f + 0.18f * rnd(i, 7), t, i + 3, 1 - g * g);
        }
        for (int k = 0; k < 5; k++) { float a = (k - 2) * 0.32f, g = ease(t / 8), d1 = 1.2f + (len - 1.4f) * g; if (t < 9) trail(m, cos(a) * 1.2f, -0.55f, sin(a) * 1.2f, cos(a) * d1, -0.55f, sin(a) * d1, 0.3f, WHITE, 1 - t / 9); }
    }

    // ------------------------------------------------------------------ Bubble Trap
    /** The bubble flicked at the one to be caught, two ribbons winding round its flight. */
    private static void flick(MagicMesh m, float t, float dur, float len, float p) {
        float x = 1.1f + (len - 1.1f) * clamp(t / (dur * 0.9f)), end = 1 - smooth((t - dur + 1.5f) / 1.5f);
        ring(m, 1.4f, 0, 0, true, (0.6f + 1.3f * ease(t / 6)) * p, 0.17f * (1 - clamp(t / 7)), t, 0, 1 - clamp(t / 7));
        for (int s = 0; s < 2; s++) {
            for (int i = 0; i <= 20; i++) { float f = i / 20f, xx = mix(1, x, f), a = xx * 2.1f + s * PI - t * 0.8f, q = 1.35f * p * sin(PI * (0.08f + 0.84f * f)); m.point(xx, sin(a) * q, cos(a) * q, 0.18f * p, alpha(s == 0 ? AQUA : ROSE, end * smooth(f * 4))); }
            m.ribbon(RIBBON, false, 0, 0.5f);
        }
        bubble(m, x, 0, 0, 0.75f * p, 1, t, 4, 12, end);
        for (int i = 0; i < 2; i++) { float a = t * 0.6f + i * PI; mini(m, x - 0.8f, cos(a) * 1.3f * p, sin(a) * 1.3f * p, 0.28f * p, t, i + 2, end); }
    }
    /** It closes round one body from below; two bands of colour cross over it and turn like the rings of a cage, foam hangs under it. */
    private static void trapHold(MagicMesh m, float t, float dur, float r) {
        float R = Math.max(1.3f, r * 1.1f), cy = 1.0f, grow = ease(t / 7), end = 1 - smooth((t - dur + 2) / 2), quick = smooth((t - dur + 14) / 12);
        float wob = 1 + 0.025f * sin(t * 0.5f) + 0.05f * quick * sin(t * 2.3f), rr = R * (0.45f + 0.55f * grow) * wob;
        if (t < 10) { float y = 2.3f * R * ease(t / 8), q = R * (float) Math.sqrt(Math.max(0.04f, y / R * (2 - y / R))); ring(m, 0, cy - R + y, 0, false, q * 1.1f, 0.16f, t, 0, 1 - smooth((t - 7) / 3)); }
        bubble(m, 0, cy, 0, rr, 1.04f, t, 9, 18, end);
        for (int k = 0; k < 2; k++) {                                                        // the cage
            float spin = t * (k == 0 ? 0.13f : -0.10f) + k * 1.7f, tilt = k == 0 ? 0.62f : -0.62f, ca = cos(spin), sa = sin(spin);
            for (int i = 0; i <= 28; i++) {
                float a = TAU * i / 28, u = cos(a) * rr * 1.14f, v = sin(a) * rr * 1.14f, px = u * ca - v * cos(tilt) * sa, pz = u * sa + v * cos(tilt) * ca, py = v * sin(tilt);
                m.point(px, cy + py, pz, 0.13f * (1 + quick * 0.5f), alpha(blend(k == 0 ? VIOLET : AQUA, WHITE, 0.35f * (0.5f + 0.5f * sin(a * 3 + t * 0.4f))), end * smooth((t - 4) / 5)));
            }
            m.ribbon(RIBBON, false, 0, 0.5f);
        }
        for (int i = 0, n = m.some(6, 4); i < n; i++) { float a = i * TAU / n - t * 0.09f; foam(m, cos(a) * 0.55f * R, cy - R * 1.08f + 0.06f * sin(t * 0.3f + i * 2), sin(a) * 0.55f * R, 0.21f * grow * end, 1, i, t, 1); }
        for (int i = 0, n = m.some(6, 3); i < n; i++) { float f = frac(t * 0.022f + i / (float) n), a = i * 2.4f + f * 3; mini(m, cos(a) * rr * 0.75f, cy - R * 0.7f + f * R * 1.4f, sin(a) * rr * 0.75f, 0.13f * sin(PI * f), t, i, end); }
    }
    /** The hard pop that lets it fall: a star of white spikes, the skin in rags, water raining down. */
    private static void sharpPop(MagicMesh m, float t, float dur, float p) {
        float e = t / dur, k = p;
        m.light(0, 0, 0, 2.2f * k, WHITE, clamp(1 - e * 4));
        float fade = 1 - smooth((e - 0.3f) / 0.35f);
        if (fade > 0) for (int i = 0, n = m.some(14, 8); i < n; i++) {                     // the star of the pop
            float g = ease(e * 2.6f), a0 = k * (0.7f + 1.4f * g), a1 = k * (1.5f + 1.6f * g + (i % 2) * 0.6f), dx = way(i, n, 0), dy = way(i, n, 1) * 0.8f, dz = way(i, n, 2), mid = (a0 + a1) / 2;
            m.point(dx * a0, dy * a0, dz * a0, 0.02f, alpha(AQUA, fade)); m.point(dx * mid, dy * mid, dz * mid, 0.17f * k * (1 - e), alpha(WHITE, fade)); m.point(dx * a1, dy * a1, dz * a1, 0.02f, alpha(blend(AQUA, DEEP, 0.4f), fade));
            m.ribbon(RIBBON, false, 0, 0.5f);
        }
        pop(m, 0, 0, 0, 1.3f * k, e * 1.3f, 22, 9);
        float up = ease(e * 2), thin = 1 - smooth((e - 0.35f) / 0.5f);
        if (thin > 0) for (int i = 0, n = m.some(5, 3); i < n; i++) {                        // the spout: what it held shoots up over the spot
            float a = i * TAU / n + 0.6f, high = (3.4f + 1.2f * (i % 2)) * k * up;
            for (int j = 0; j <= 7; j++) { float f = j / 7f, q = (0.2f + 1.2f * f * f) * k; m.point(cos(a) * q, f * high, sin(a) * q, 0.3f * k * sin(PI * (0.15f + 0.75f * f)) * thin, alpha(blend(i % 2 == 0 ? AQUA : DEEP, WHITE, 0.55f * f), thin)); }
            m.ribbon(RIBBON, false, 0, 0.5f);
            mini(m, cos(a) * 1.4f * k, high + 0.35f * k, sin(a) * 1.4f * k, 0.34f * k * smooth(e * 8), t, i, thin);
        }
        ring(m, 0, -0.8f, 0, false, (0.7f + 2.0f * ease(e * 1.6f)) * k, 0.24f * (1 - e), t, 0.4f, 1 - smooth((e - 0.4f) / 0.5f));
        for (int i = 0, n = m.some(7, 4); i < n; i++) { float a = i * 2.4f + 1, q = k * (0.8f + 1.0f * ease(e)); mini(m, cos(a) * q, (-0.3f + 0.25f * i) * k + 1.3f * e, sin(a) * q, 0.24f * k * smooth(e * 8), t, i, 1 - smooth((e - 0.7f) / 0.3f)); }
        outline(m, 0, 0, 0, k * (1.2f + 1.2f * ease(e)), 0.85f, 0.14f * (1 - e), t, 1, -99, clamp((1 - e) * 1.4f));
        dye(0xFF3C8CD0, 0xFFD8F2FF, WHITE);
        for (int i = 0, n = m.some(16, 7); i < n; i++) { float a = i * 2.4f, q = k * (0.25f + 1.1f * rnd(i, 2)) * (0.6f + 0.6f * e), y = 0.6f * k * rnd(i, 3) - 4.2f * e * e * (0.5f + 0.7f * rnd(i, 4)); glob(m, cos(a) * q, y, sin(a) * q, 0, -1, 0, 0.13f * k * (1 - e * e), 1.6f * e, 0, i, 5, 1); }
    }

    // ------------------------------------------------------------------ Bubble Burst
    /** Bubbles swell out of puddles of foam under their feet all over the aimed ground, pop, and throw jets upward. */
    private static void swell(MagicMesh m, float t, float dur, float r) {
        float e = t / dur;
        ring(m, 0, 0.08f, 0, false, r * ease(t / 4), 0.13f, t, 0, 1 - smooth((e - 0.6f) / 0.4f));
        for (int i = 0, n = m.some(9, 6); i < n; i++) {
            float a = i * TAU / 8 + 0.3f, q = i == 8 ? 0 : r * (i % 2 == 0 ? 0.76f : 0.50f), x = cos(a) * q, z = sin(a) * q, t0 = (i % 3) * 0.9f, R = r * (0.17f + 0.07f * rnd(i, 1)), tp = t0 + 5;
            foam(m, x, 0, z, R * 0.65f * smooth((t - t0) / 2) * (1 - smooth((e - 0.7f) / 0.3f)), 1, i, t, 1);
            if (t < tp) { float g = ease((t - t0) / 5); if (g > 0) bubble(m, x, R * g * 0.8f, z, R * (0.3f + 0.9f * g), 1, t, i, 8, 1); }
            else {
                float g = clamp((t - tp) / (dur - tp));
                trail(m, x, 0.1f, z, x, 0.6f + 2.8f * ease(g), z, 0.16f * (1 - g), blend(SKY, hue(i * 0.13f), 0.5f), 1 - g * g);
                sparks(m, x, R * 0.8f, z, R * 2.2f, g * 1.6f, 8, i, WHITE, AQUA);
                for (int k = 0; k < 2; k++) { float aa = a + k * 3 + g * 2; mini(m, x + cos(aa) * 0.35f * k, 0.5f + (2.6f - k) * ease(g), z + sin(aa) * 0.35f * k, R * (0.55f - 0.18f * k), t, i + k, 1 - smooth((g - 0.7f) / 0.3f)); }
            }
        }
    }
    /** The blast that throws them up: a crown of suds, a ring out to the edge, and a tall column of bubbles racing into the air. */
    private static void erupt(MagicMesh m, float t, float dur, float p) {
        float e = t / dur, foot = -0.95f; boolean small = p < 0.8f;                        // the small one comes once for every foe in the air
        ring(m, 0, foot + 0.1f, 0, false, 4 * p * ease(e * 2), 0.20f * p * (1 - e), t, 0, clamp((1 - e) * 1.4f));
        suds(m, foot, 2.6f * p, 1.7f * p, e * 1.4f, small ? 5 : 11, 3, t);
        if (e < 0.16f) bubble(m, 0, foot + p, 0, p * (0.6f + 5 * e), 1, t, 2, small ? 10 : 14, 1); else pop(m, 0, foot + p, 0, 1.5f * p, (e - 0.16f) * 1.9f, small ? 6 : 15, 3);
        for (int i = 0, n = m.some(small ? 8 : 16, 8); i < n; i++) {
            float d = 0.02f * (i % 6), g = clamp((e - d) / (0.62f + 0.3f * rnd(i, 1))), a = i * 2.4f + e * 2, q = p * (0.35f + 1.45f * rnd(i, 2)) * (0.55f + 0.6f * ease(g)), y = foot + p * (0.3f + 4.6f * (0.35f + 0.65f * rnd(i, 3))) * ease(g), R = p * (0.17f + 0.30f * rnd(i, 4)) * smooth(g * 6);
            if (e <= d) continue;
            if (g < 1) { if (i % 3 == 0) bubble(m, cos(a) * q, y, sin(a) * q, R * 1.15f, 1 + 0.12f * (1 - g), t, i, 9, 1); else mini(m, cos(a) * q, y, sin(a) * q, R, t, i, 1); }
            else sparks(m, cos(a) * q, y, sin(a) * q, 2.4f * R, (e - d - 0.62f - 0.3f * rnd(i, 1)) / 0.12f, 6, i, WHITE, AQUA);
        }
        for (int k = 0, n = m.some(small ? 3 : 6, 3); k < n; k++) { float a = k * TAU / n + 0.5f; if (e < 0.6f) trail(m, cos(a) * 0.8f * p, foot, sin(a) * 0.8f * p, cos(a) * 1.2f * p, foot + 4.8f * p * ease(e * 1.7f), sin(a) * 1.2f * p, 0.17f * p * (1 - e), blend(WHITE, hue(k * 0.17f), 0.55f), 1 - e / 0.6f); }
    }

    // ------------------------------------------------------------------ Bubble Ride
    /** The bubble he rides: a big one under his feet, two smaller at his sides, a string of little ones left behind below. All of it under the eyes. */
    private static void mount(MagicMesh m, float t, float dur) {
        float g = ease(t / 5), out = smooth((t - dur + 6) / 6), end = 1 - out;
        if (out < 0.02f) {
            bubble(m, 0, -0.45f * g, 0, 1.05f * g, 0.80f + 0.05f * sin(t * 0.4f), t, 6, 18, 1);
            for (int k = -1; k <= 1; k += 2) bubble(m, 0.1f * sin(t * 0.2f), 0.10f + 0.12f * sin(t * 0.25f + k), k * 1.35f * g, 0.42f * g, 1, t, k + 8, 10, 1);
        } else pop(m, 0, -0.45f, 0, 1.1f, out, 14, 5);
        ring(m, 0, -0.15f, 0, false, 1.2f * g, 0.14f, t, 0, end);
        for (int i = 0, n = m.some(16, 7); i < n; i++) { float f = frac(t * (0.045f + 0.02f * rnd(i, 1)) + rnd(i, 2)), a = i * 2.4f, q = 0.45f + 1.3f * f; mini(m, cos(a) * q, -0.3f - 2.4f * f, sin(a) * q, (0.10f + 0.14f * rnd(i, 3)) * sin(PI * clamp(f * 1.1f)), t, i, end * g); }
    }
    /** The push off the ground: suds blown out flat and jets driven down. */
    private static void takeOff(MagicMesh m, float t, float dur) {
        float e = t / dur, foot = -0.95f;
        suds(m, foot + 0.1f, 2.0f, 0.8f, e * 1.2f, 12, 2, t);
        ring(m, 0, foot + 0.1f, 0, false, 2.6f * ease(e * 1.5f), 0.17f * (1 - e), t, 0, 1 - e);
        for (int k = 0; k < 6; k++) { float a = k * TAU / 6; if (e < 0.5f) trail(m, cos(a) * 0.5f, 0.8f, sin(a) * 0.5f, cos(a) * (0.8f + 1.4f * e), foot + 0.1f, sin(a) * (0.8f + 1.4f * e), 0.16f * (1 - 2 * e), blend(SKY, WHITE, 0.5f), 1 - e * 2); }
        for (int i = 0, n = m.some(14, 6); i < n; i++) { float a = i * 2.4f, q = 0.5f + 2.0f * ease(e) * (0.6f + 0.6f * rnd(i, 1)); mini(m, cos(a) * q, foot + 0.15f + 1.2f * rnd(i, 2) * sin(PI * e), sin(a) * q, 0.13f + 0.13f * rnd(i, 3), t, i, 1 - e * e); }
    }

    // ------------------------------------------------------------------ Bubble Barrier
    /** One great thin wall of soap round him and four full bubbles riding on it: one for each blow it will take. */
    private static void barrier(MagicMesh m, float t, float dur, float r) {
        float g = ease(t / 10), out = smooth((t - dur + 10) / 10), R = 0.85f * r * g, cy = 1.0f;
        if (out > 0.02f) { pop(m, 0, cy, 0, R, out, 18, 6); return; }
        skinOf(m, 0, cy, 0, R, 1.02f, t * 0.5f, 11, 20, 0.85f);
        outline(m, 0, cy, 0, R, 1.02f, 0.075f, t, 2, 0.02f, 1);
        ring(m, 0, 0.07f, 0, false, R * 0.78f, 0.075f, t, 0, 0.9f);
        for (int k = 0; k < 4; k++) {
            float a = k * PI / 2 + t * 0.075f, y = cy + 0.34f * sin(t * 0.11f + k * PI / 2), x = cos(a) * R * 1.02f, z = sin(a) * R * 1.02f;
            bubble(m, x, y, z, 0.34f * g, 1, t, k * 5 + 1, 10, 1);
        }
    }
    /** The wall springing shut: a band of suds sweeps from the ground over his head. */
    private static void seal(MagicMesh m, float t, float dur) {
        float e = t / dur, up = ease(e * 2.2f);
        if (e < 0.6f) for (int i = 0, n = m.some(16, 8); i < n; i++) {                          // suds spiralling up round him
            float a = i * TAU * 2 / n + e * 5, f = up * (i + 1) / n, y = -0.95f + 2.8f * f, q = 1.7f * (float) Math.sqrt(Math.max(0.1f, 1 - (y - 0.1f) * (y - 0.1f) / 3.6f));
            foam(m, cos(a) * q, y - 0.1f, sin(a) * q, 0.23f * (1 - e * 1.6f), 1, i, t, 1);
            if (i % 2 == 0) mini(m, cos(a + 0.3f) * q, y + 0.15f, sin(a + 0.3f) * q, 0.2f, t, i, 1 - e);
        }
        ring(m, 0, -0.85f, 0, false, 3.0f * ease(e * 1.4f), 0.2f * (1 - e), t, 0.4f, 1 - e);
        for (int i = 0, n = m.some(14, 6); i < n; i++) { float v = 1.7f + 1.5f * ease(e); mini(m, way(i, n, 0) * v, way(i, n, 1) * v + 0.2f, way(i, n, 2) * v, 0.24f * smooth(e * 6), t, i, 1 - smooth((e - 0.5f) / 0.5f)); }
    }

    // ------------------------------------------------------------------ Bubble Skin
    /** His own skin turns to soap: a close film in the shape of a body, small bubbles stuck all over it, two springy ones at the heels. */
    private static void skin(MagicMesh m, float t, float dur) {
        float g = ease(t / 8), end = smooth(t / 3) * (1 - smooth((t - dur + 12) / 12));
        float sweep = clamp(t / 12) * 2.2f;
        skinOf(m, 0, 0.98f, 0, 0.66f * (1 + 0.05f * sin(t * 0.3f)), 1.6f, t, 5, 16, 0.75f * end * g);
        outline(m, 0, 0.98f, 0, 0.66f, 1.6f, 0.055f, t, 5, 0.02f, end * g);
        for (int i = 0, n = m.some(20, 10); i < n; i++) {
            float y = 0.12f + 1.42f * frac(i * 0.618f), h = (y - 0.98f) / 1.08f, q = 0.66f * (float) Math.sqrt(Math.max(0.08f, 1 - h * h)), a = i * 2.4f + t * 0.018f;
            if (sweep < y) continue;
            mini(m, cos(a) * q, y + 0.04f * sin(t * 0.2f + i), sin(a) * q, (0.09f + 0.12f * rnd(i, 1)) * (1 + 0.12f * sin(t * 0.4f + i * 3)), t, i, end);
        }
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float f = frac(t * 0.02f + rnd(i, 2)), a = i * 2.4f + f, q = 1.0f + 0.5f * f; mini(m, cos(a) * q, 0.1f + 2.4f * f, sin(a) * q, (0.09f + 0.11f * rnd(i, 3)) * sin(PI * f), t, i + 4, end); }
        for (int k = -1; k <= 1; k += 2) bubble(m, 0, 0.20f + 0.07f * sin(t * 0.5f + k), k * 0.55f, 0.24f * g, 0.85f, t, k + 3, 9, end);
    }

    // ------------------------------------------------------------------ Bubble Refresher
    /** A great scallop opens under them, its lid standing on the far side, heaped with soft bubbles; small green crosses of healing rise from it. */
    private static void shell(MagicMesh m, float t, float dur, float r) {
        float g = ease(t / 10), out = smooth((t - dur + 12) / 12), end = 1 - out, size = r * 1.32f / 41, hx = 0.68f * r;
        if (g * end > 0.05f) {
            PaintFigure.rest();
            float inside = 1 - smooth((len(m.eye(0), 0, m.eye(2)) - r) / 2);
            SHELL.draw(m, hx, -0.18f - 0.22f * inside, 0, size * (1 - 0.18f * inside) * g * (1 - 0.6f * out), -PI / 2, 0, -99, 99, .1f, 0xFFFFFFFF);
            float open = ease((t - 5) / 14) * (1 - out), near = 1 - smooth((len(m.eye(0), 0, m.eye(2)) - 1.5f) / 2.5f);   // for one standing in it the lid falls further back, out of his view
            SHELL.draw(m, hx + 0.05f * r, 0.08f, 0, size * 0.68f * g * (1 - 0.6f * out), -PI / 2, -(PI / 2 + 0.12f + 1.0f * near) * open, -99, 99, .1f, 0xFFFFFFFF);
            if (open > 0.3f) bubble(m, hx - 0.55f, 0.55f, 0, 0.36f * g * end, 1, t, 31, 12, 1);                    // the pearl of it
        }
        ring(m, 0, 0.06f, 0, false, r * g, 0.09f, t, 0, 0.9f * end);
        for (int i = 0, n = m.some(5, 3); i < n; i++) {                                      // big ones that swell out of the bed
            float f = frac(t * (0.0075f + 0.004f * rnd(i, 1)) + rnd(i, 2)), a = i * 2.4f + 0.8f, q = r * (0.35f + 0.55f * rnd(i, 3)), R = (0.28f + 0.22f * rnd(i, 4)) * smooth(f * 4) * g;
            if (f < 0.92f) bubble(m, cos(a) * q, R + 1.3f * f * f, sin(a) * q, R, 1, t, i, 9, end); else sparks(m, cos(a) * q, R + 1.1f, sin(a) * q, 2 * R, (f - 0.92f) / 0.08f, 6, i, WHITE, ROSE);
        }
        for (int i = 0, n = m.some(22, 12); i < n; i++) {
            float f = frac(t * (0.010f + 0.008f * rnd(i, 5)) + rnd(i, 6)), a = i * 2.39996f, q = r * 0.95f * (float) Math.sqrt((i + 0.5f) / n), top = q < 1.6f ? 0.9f : 2.3f;
            mini(m, cos(a) * q + 0.1f * sin(t * 0.1f + i), 0.35f + top * f * f, sin(a) * q, (0.11f + 0.17f * rnd(i, 7)) * smooth(f * 5) * g, t, i, end * (1 - smooth((f - 0.85f) / 0.15f)));
        }
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float a = i * TAU / n + 0.2f; foam(m, cos(a) * r * 0.92f, 0, sin(a) * r * 0.92f, 0.34f * g * end, 1, i, t, 1); }
        for (int i = 0, n = m.some(6, 3); i < n; i++) { float f = frac(t * 0.018f + i / (float) n), a = i * 2.4f + 1.1f, q = r * (0.3f + 0.4f * rnd(i, 8)); cross(m, cos(a) * q, 0.5f + 1.8f * f, sin(a) * q, 0.26f * sin(PI * f), end * g); }
    }
    /** The mark of healing: a green cross with a white heart. */
    private static void cross(MagicMesh m, float x, float y, float z, float s, float left) {
        if (s < 0.04f || left < 0.04f) return;
        m.facing(x, y, z, G);
        for (int o = 0; o < 2; o++) {
            float q = o == 0 ? s : s * 0.82f, w = o == 0 ? s * 0.48f : s * 0.24f; int c = o == 0 ? 0xFF0E8C50 : blend(MINT, WHITE, 0.55f);
            m.point(x - G[3] * q, y, z - G[5] * q, w, alpha(c, left)); m.point(x + G[3] * q, y, z + G[5] * q, w, alpha(c, left)); m.ribbon(RIBBON, false, 0, 0.5f);
            m.point(x - G[6] * q, y - G[7] * q, z - G[8] * q, w, alpha(c, left)); m.point(x + G[6] * q, y + G[7] * q, z + G[8] * q, w, alpha(c, left)); m.ribbon(RIBBON, false, 0, 0.5f);
        }
    }
    /** The first wash of healing: rings lifting off the bed, bubbles and crosses climbing. */
    private static void soothe(MagicMesh m, float t, float dur, float p) {
        float e = t / dur, foot = -0.95f, k = p * 1.3f;
        m.light(0, 0, 0, 1.8f * k, 0xFFB0FFD8, 0.7f * clamp(1 - e * 3));
        for (int i = 0; i < 3; i++) { float g = clamp((e - 0.12f * i) / 0.7f); if (g > 0 && g < 1) ring(m, 0, foot + 0.1f + 2.4f * g, 0, false, k * (1.9f - 0.7f * g), 0.12f, t, i * 0.3f, sin(PI * g)); }
        for (int i = 0, n = m.some(18, 8); i < n; i++) { float a = i * 2.4f + e * 4, q = k * (0.5f + 1.4f * rnd(i, 1)); mini(m, cos(a) * q, foot + 3.0f * ease(e) * (0.3f + 0.7f * rnd(i, 2)), sin(a) * q, (0.10f + 0.16f * rnd(i, 3)) * smooth(e * 6), t, i, 1 - smooth((e - 0.65f) / 0.35f)); }
        for (int i = 0; i < 4; i++) { float a = i * PI / 2 + 0.7f; cross(m, cos(a) * 1.3f * k, foot + 0.4f + 2.0f * ease(e), sin(a) * 1.3f * k, 0.30f * sin(PI * clamp(e * 1.1f)), 1); }
    }

    // ------------------------------------------------------------------ Bubble Mines
    /** A waiting one: a bubble on a nest of suds with a dark spiked heart in it, and a faint ring where it will be set off. */
    private static void mine(MagicMesh m, float t, float dur, float r) {
        float s = r / 0.9f, g = ease(t / 8), end = 1 - smooth((t - dur + 8) / 8), beat = smooth(sin(t * 0.21f) * 3 - 2), y = 0.95f * s + 0.07f * sin(t * 0.13f), R = 0.85f * s * g * (1 + 0.05f * beat) * (0.3f + 0.7f * end);
        for (int i = 0, n = m.some(5, 3); i < n; i++) { float a = i * TAU / n + 0.3f; foam(m, cos(a) * 0.68f * s, 0, sin(a) * 0.68f * s, 0.30f * s * g * end, 1, i, t, 1); }
        if (end < 0.05f || R < 0.05f) return;
        float core = R * 0.36f, turn = t * 0.05f;
        for (int i = 0; i < 10; i++) { float dx = way(i, 10, 0), dy = way(i, 10, 1), dz = way(i, 10, 2), c = cos(turn), sn = sin(turn), X0 = dx * c - dz * sn, Z0 = dx * sn + dz * c; thorn(m, X0 * core * 0.7f, y + dy * core * 0.7f, Z0 * core * 0.7f, X0 * core * 1.15f, dy * core * 1.15f, Z0 * core * 1.15f, core * 0.28f, 0xFF10103A, 0xFF5A58B0); }
        m.orb(MOON, false, 0, y, 0, core, turn, blend(0xFF241C60, 0xFFD83070, beat), EVEN, 8);
        m.sprite(SPARK, true, -0.1f * core, y + 0.5f * core, 0, core * (0.7f + 1.1f * beat), 0, alpha(blend(SKY, ROSE, beat), 0.95f));
        bubble(m, 0, y, 0, R, 1, t, 7, 13, end);
        float w = frac(t / 30);
        ring(m, 0, 0.05f, 0, false, 0.5f * s + 1.0f * w, 0.05f, t, 0, g * end * (1 - w));
        ring(m, 0, 0.04f, 0, false, 1.5f * s * g, 0.07f, t, 0.5f, 0.7f * end);
        for (int i = 0; i < 2; i++) { float a = t * 0.07f + i * PI; mini(m, cos(a) * R * 1.35f, y + 0.25f * sin(t * 0.11f + i), sin(a) * R * 1.35f, 0.12f * s * g, t, i, end); }
    }
    /** It goes off: the bubble blows up to three men wide and tears, a tall crown of suds, the dark heart in shards. */
    private static void mineBlast(MagicMesh m, float t, float dur, float p) {
        float e = t / dur, foot = -0.6f, k = p;
        m.light(0, 0, 0, 2.6f * k, WHITE, clamp(1 - e * 4));
        if (e < 0.2f) bubble(m, 0, 0.1f, 0, k * (0.7f + 7 * e), 1, t, 7, 14, 1);
        else pop(m, 0, 0.1f, 0, 2.0f * k, (e - 0.2f) * 1.5f, 9, 12);
        suds(m, foot, 2.7f * k, 2.4f * k, e * 1.1f, 7, 5, t);
        if (e < 0.75f) for (int i = 0; i < 5; i++) { float a = i * TAU / 5, o = i == 0 ? 0 : 0.42f * k, h = (i == 0 ? 4.0f : 2.7f + 0.3f * (i % 2)) * k * ease(e * 2.2f); trail(m, cos(a) * o * 0.4f, foot, sin(a) * o * 0.4f, cos(a) * o, foot + h, sin(a) * o, (i == 0 ? 0.30f : 0.16f) * k * (1 - e), i % 2 == 0 ? WHITE : blend(AQUA, WHITE, 0.3f), 1 - e / 0.75f); }
        ring(m, 0, foot + 0.1f, 0, false, 2.4f * k * ease(e * 2.2f), 0.20f * (1 - e), t, 0, 1 - e);
        for (int i = 0; i < 8; i++) if (e < 0.6f) { float v = k * (0.4f + 4.2f * ease(e)), dx = way(i, 8, 0), dy = Math.abs(way(i, 8, 1)), dz = way(i, 8, 2); thorn(m, dx * v, dy * v - 2 * e * e, dz * v, dx * 0.5f, dy * 0.5f, dz * 0.5f, 0.12f * (1 - e), 0xFF10103A, 0xFF6A58B8); }
        for (int i = 0, n = m.some(6, 4); i < n; i++) { float a = i * 2.4f, q = k * (0.6f + 1.8f * ease(e) * rnd(i, 1)); mini(m, cos(a) * q, foot + 3.6f * ease(e * 1.2f) * (0.35f + 0.65f * rnd(i, 2)), sin(a) * q, (0.14f + 0.17f * rnd(i, 3)) * smooth(e * 5), t, i, 1 - smooth((e - 0.6f) / 0.4f)); }
    }

    // ------------------------------------------------------------------ Great Bubble
    /** The great one: foam wells up along the whole rim, a house-high skin rises out of it and shuts overhead, small ones climb inside it. */
    private static void dome(MagicMesh m, float t, float dur, float r) {
        float end = Math.min(8, dur * 0.3f), over = clamp((t - dur + end) / end), up = ease(t / 10), high = 0.80f, s = 0.42f + 0.15f * r, shake = 1 + 0.02f * smooth((t - dur + 20) / 12) * sin(t * 2.1f), R = r * (0.75f + 0.25f * up) * shake;
        for (int i = 0, c = m.some(16, 9); i < c; i++) { float a = i * TAU / c + 0.15f * rnd(i, 3), g = smooth((t - 0.2f * i) / 5) * (1 - smooth(over)); foam(m, cos(a) * r, 0, sin(a) * r, Math.min(0.40f * s, r * 0.13f) * (0.7f + 0.5f * rnd(i, 4)) * g, i % 2 == 0 ? 2 : 1, i, t, 1); }
        if (over <= 0.02f) {
            half(m, R, high * up + 0.02f, t, smooth(t / 5));
            outline(m, 0, 0, 0, R, high * up, 0.19f, t, 4, 0.05f, smooth(t / 5));
            ring(m, 0, 0.09f, 0, false, R, 0.14f, t, 0, smooth(t / 4));
            for (int k = 0; k < 2; k++) {                                                    // great bent panes of light on it
                m.facing(0, R * high * 0.4f, 0, G); float base = (float) Math.atan2(G[2], G[0]) + (k == 0 ? 0.75f : -0.9f);
                for (int i = 0; i <= 10; i++) { float f = i / 10f, v = (k == 0 ? 0.30f : 0.16f) + 0.55f * f, b = base + 0.35f * (1 - f), q = (float) Math.sqrt(1 - v * v); m.point(cos(b) * q * R * 0.99f, v * R * high * up, sin(b) * q * R * 0.99f, R * (k == 0 ? 0.055f : 0.03f) * sin(PI * (0.08f + 0.84f * f)), alpha(WHITE, k == 0 ? 0.9f : 0.55f)); }
                m.ribbon(SOFT, false, 0, 0.5f);
            }
        } else pop(m, 0, 0.35f * r * high, 0, r * 0.9f, over, 24, 8);
        for (int i = 0, n = m.some(15, 7); i < n; i++) {                                     // they climb, touch the skin and are gone
            float f = frac(t * (0.012f + 0.007f * rnd(i, 1)) + rnd(i, 2)), a = i * 2.4f + 1.2f * f, q = r * (0.2f + 0.65f * rnd(i, 5)), roof = r * high * (float) Math.sqrt(Math.max(0, 1 - q * q / (r * r))), b = s * (0.12f + 0.24f * rnd(i, 6)) * smooth(f * 7) * (1 - smooth(over * 3)) * smooth(t / 8);
            if (b < 0.03f) continue;
            float y = f / 0.93f * Math.max(0.2f, roof - b);
            if (f >= 0.93f) sparks(m, cos(a) * q, Math.max(0.2f, roof - b), sin(a) * q, 2.2f * b, (f - 0.93f) / 0.07f, 6, i, WHITE, AQUA);
            else if (i % 4 == 0) bubble(m, cos(a) * q, y, sin(a) * q, b * 1.2f, 1, t, i, 9, 1); else mini(m, cos(a) * q, y, sin(a) * q, b, t, i, 1);
        }
    }
    /** The upper half of a huge skin, faint in the middle so those inside and behind stay seen. */
    private static void half(MagicMesh m, float r, float high, float t, float left) {
        int n = m.some(28, 14), rows = Math.max(5, n / 3);
        for (int k = 0; k <= rows; k++) for (int i = 0; i <= n; i++) {
            float a = PI / 2 * k / rows, b = TAU * (i % n) / n, u = cos(b) * cos(a), v = sin(a), w = sin(b) * cos(a), wob = 1 + 0.02f * sin(b * 3 + t * 0.4f) * cos(a) + 0.012f * sin(a * 5 - t * 0.33f), px = u * r * wob, py = v * r * high * wob, pz = w * r * wob;
            float ex = m.eye(0) - px, ey = m.eye(1) - py, ez = m.eye(2) - pz, rim = 1 - Math.abs(u * ex + v * ey + w * ez) / Math.max(1e-4f, len(ex, ey, ez));
            m.node(px, py, pz, 0.5f, 0.5f, alpha(hue(0.6f * v + 0.25f * sin(b * 2 + t * 0.05f) + 0.8f * rim + t * 0.012f), left * clamp(0.11f + 0.62f * rim * rim)));
        }
        m.net(SOFT, false, n + 1);
    }
    /** Each one it holds floats in a bubble of their own. */
    private static void wrap(MagicMesh m, float t, float dur, float r) {
        float R = Math.max(1.05f, r), g = ease(t / 8), end = 1 - smooth((t - dur + 3) / 3);
        bubble(m, 0, 1.0f, 0, R * (0.4f + 0.6f * g) * (1 + 0.025f * sin(t * 0.45f)), 1.04f, t, 13, 14, end);
        for (int i = 0; i < 3; i++) { float a = t * 0.1f + i * TAU / 3; mini(m, cos(a) * R * 1.15f, 0.4f + 0.55f * i, sin(a) * R * 1.15f, 0.15f * g, t, i, end); }
    }
    /** The great bubble bursts: rags as big as a wall, a crown of suds, a ring past the rim and a shower of bubbles flung out and up. */
    private static void bigBurst(MagicMesh m, float t, float dur) {
        float e = t / dur, foot = -0.95f;
        m.light(0, 1, 0, 6f, SKY, clamp(1 - e * 4));
        if (e < 0.12f) bubble(m, 0, 0.6f, 0, 2.5f + 16 * e, 0.85f, t, 2, 22, 1); else pop(m, 0, 0.6f, 0, 4.3f, (e - 0.12f) * 1.5f, 16, 8);
        suds(m, foot, 5.0f, 2.8f, e * 1.15f, 13, 4, t);
        for (int k = 0; k < 2; k++) ring(m, 0, foot + 0.12f + 0.05f * k, 0, false, (6.4f - 1.6f * k) * ease(e * (1.8f - 0.5f * k)), 0.30f * (1 - e), t, k * 0.4f, clamp((1 - e) * 1.5f));
        for (int i = 0, n = m.some(15, 8); i < n; i++) {
            float a = i * 2.4f, g = ease(e * 1.3f), q = 1.2f + 5.0f * g * (0.35f + 0.65f * rnd(i, 1)), y = foot + 0.6f + 5.0f * rnd(i, 2) * g - 1.0f * e * e, R = (0.20f + 0.30f * rnd(i, 3)) * smooth(e * 6), fade = 1 - smooth((e - 0.65f) / 0.35f);
            if (i % 5 == 0) bubble(m, cos(a) * q, y, sin(a) * q, R * 1.4f * fade, 1, t, i, 9, fade); else mini(m, cos(a) * q, y, sin(a) * q, R, t, i, fade);
        }
    }
    /** And each small one bursts round its captive. */
    private static void smallBurst(MagicMesh m, float t, float dur, float p) {
        float e = t / dur;
        m.light(0, 0, 0, 1.8f, SKY, clamp(1 - e * 4));
        pop(m, 0, 0, 0, 1.5f, e * 1.3f, 16, 13);
        outline(m, 0, 0, 0, 0.9f + 1.3f * ease(e), 1, 0.16f * (1 - e), t, 3, -99, clamp(1.4f * (1 - e)));
        for (int i = 0, n = m.some(9, 5); i < n; i++) { float a = i * 2.4f, q = 0.7f + 1.3f * ease(e); mini(m, cos(a) * q, way(i, n, 1) * 0.8f + 1.4f * e, sin(a) * q, 0.30f * smooth(e * 6), t, i, 1 - smooth((e - 0.6f) / 0.4f)); }
    }

    // ------------------------------------------------------------------ Rainbow Cocoon
    /** A standing rainbow over the ground, seven bands, its feet at {@code a} on either side of the angle. */
    private static void rainbow(MagicMesh m, float cx, float y0, float cz, float ux, float uz, float rad, float high, float band, float grown, float left) {
        if (left < 0.04f || grown <= 0.02f) return;
        for (int c = 0; c < 7; c++) {
            float q = rad - band * 1.7f * c;
            for (int i = 0; i <= 14; i++) { float a = PI * i / 14 * grown; m.point(cx + ux * cos(a) * q, y0 + sin(a) * q * high, cz + uz * cos(a) * q, band, alpha(RAINBOW[c], left)); }
            m.ribbon(RIBBON, false, 0, 0.5f);
        }
    }
    /** Seven rings, one colour each, running outward over the ground. */
    private static void spectrum(MagicMesh m, float y, float r, float band, float left) {
        if (r < 0.3f || left < 0.04f) return;
        int n = Math.max(14, m.some(36, 14));
        for (int c = 0; c < 7; c++) {
            float q = r - band * 1.9f * c; if (q < 0.2f) continue;
            for (int i = 0; i <= n; i++) { float a = TAU * (i % n) / n; m.point(cos(a) * q, y, sin(a) * q, band, alpha(RAINBOW[c], left)); }
            m.ribbon(RIBBON, false, 0, 0.5f);
        }
    }
    /** The clean tide over the whole field: the colours run out along the ground and four rainbows stand up round its edge. */
    private static void tide(MagicMesh m, float t, float dur, float r) {
        float g = ease(t / 12), end = 1 - smooth((t - dur + 10) / 10);
        spectrum(m, 0.07f, r * g, 0.14f, end);
        for (int k = 0; k < 4; k++) { float a = k * PI / 2 + PI / 4; rainbow(m, cos(a) * r * 0.82f, 0, sin(a) * r * 0.82f, -sin(a), cos(a), 2.6f, 1.1f, 0.12f, ease((t - 2 - k) / 14), end); }
        for (int i = 0, n = m.some(30, 14); i < n; i++) { float a = i * 2.39996f, q = r * 0.97f * (float) Math.sqrt((i + 0.5f) / n) * g, f = frac(t * 0.022f + rnd(i, 1)); mini(m, cos(a) * q, 0.2f + 2.2f * f, sin(a) * q, (0.11f + 0.18f * rnd(i, 2)) * sin(PI * f), t, i, end); }
    }
    /** The cocoon: an egg of clean water banded in the seven colours, eight little bubbles round it for the eight blows it will take. */
    private static void cocoon(MagicMesh m, float t, float dur, float r) {
        float g = ease(t / 9), out = smooth((t - dur + 10) / 10), R = 1.30f * g, cy = 1.05f, high = 1.12f;
        if (out > 0.02f) { pop(m, 0, cy, 0, 1.35f, out, 20, 14); spectrum(m, 0.1f, 1.0f + 2 * out, 0.06f, 1 - out); return; }
        skinOf(m, 0, cy, 0, R, high, t * 0.5f, 17, 18, 0.7f);
        float inside = len(m.eye(0), 0, m.eye(2)) < R ? 0.3f : 1;                            // from within, the bands above the waist thin out
        for (int c = 0; c < 7; c++) {
            float lat = 0.92f - c * 0.30f, q = cos(lat) * R * 1.02f, y = cy + sin(lat) * R * high * 1.02f, up = clamp(t / 7 - c * 0.12f);
            if (up <= 0) continue;
            for (int i = 0; i <= 24; i++) { float a = TAU * i / 24 + t * 0.05f; float ex = m.eye(0) - cos(a) * q, ez = m.eye(2) - sin(a) * q, side = (cos(a) * ex + sin(a) * ez) / Math.max(0.1f, len(ex, 0, ez)); m.point(cos(a) * q, y + 0.055f * sin(a * 3 + t * 0.2f + c), sin(a) * q, 0.095f * g, alpha(RAINBOW[c], up * (side > 0 ? 0.68f : 1) * (lat > 0 ? inside : 1))); }
            m.ribbon(RIBBON, false, 0, 0.5f);
        }
        outline(m, 0, cy, 0, R * 1.06f, high, 0.07f, t, 6, 0.03f, g);
        for (int i = 0; i < 8; i++) { float a = i * TAU / 8 - t * 0.06f; mini(m, cos(a) * 1.75f * g, 0.55f + (i % 2) * 0.75f + 0.12f * sin(t * 0.2f + i), sin(a) * 1.75f * g, 0.22f * g, t, i, 1); }
        ring(m, 0, 0.07f, 0, false, 1.9f * g, 0.1f, t, 0, 0.9f);
    }
    /** The cocoon's blast from the mage: a ring of all seven colours thrown past the enemies, two rainbows crossed overhead, bubbles carrying up. */
    private static void rainbowSplash(MagicMesh m, float t, float dur) {
        float e = t / dur, foot = -0.95f, end = 1 - smooth((e - 0.65f) / 0.35f);
        m.light(0, 0, 0, 2.4f, WHITE, clamp(1 - e * 4));
        spectrum(m, foot + 0.1f, 5.6f * ease(e * 1.6f), 0.15f, end);
        for (int c = 0; c < 7; c++) { float q = 4.8f * ease(e * 1.5f - 0.03f * c), y = foot + 0.2f + (6 - c) * 0.21f * ease(e * 3); int n = m.some(36, 16); if (q < 0.5f) continue; for (int i = 0; i <= n; i++) { float a = TAU * (i % n) / n; m.point(cos(a) * q, y, sin(a) * q, 0.11f, alpha(RAINBOW[c], end)); } m.ribbon(RIBBON, false, 0, 0.5f); }
        suds(m, foot, 3.6f, 0.9f, e * 1.15f, 14, 6, t);
        for (int i = 0, n = m.some(24, 10); i < n; i++) { float a = i * 2.4f, q = 1.0f + 3.6f * ease(e) * (0.45f + 0.55f * rnd(i, 1)); mini(m, cos(a) * q, foot + 0.4f + 4.4f * ease(e) * rnd(i, 2), sin(a) * q, (0.10f + 0.12f * rnd(i, 3)) * smooth(e * 6), t, i, end); }
    }
    /** Round each friend: the seven colours climb over them and close. */
    private static void rainbowSeal(MagicMesh m, float t, float dur) {
        float e = t / dur, foot = -0.95f;
        m.light(0, 0, 0, 1.6f, WHITE, 0.8f * clamp(1 - e * 3));
        for (int c = 0; c < 7; c++) { float g = clamp((e - 0.05f * c) / 0.55f); if (g <= 0 || g >= 1) continue; float y = foot + 2.3f * ease(g), q = 1.05f * (float) Math.sqrt(Math.max(0.1f, 1 - (y - 0.1f) * (y - 0.1f) / 1.9f)); for (int i = 0; i <= 18; i++) { float a = TAU * i / 18; m.point(cos(a) * q, y, sin(a) * q, 0.09f, alpha(RAINBOW[c], smooth((1 - g) * 4))); } m.ribbon(RIBBON, false, 0, 0.5f); }
        if (e > 0.35f) { bubble(m, 0, 0.05f, 0, 1.2f, 1.05f, t, 19, 12, smooth((e - 0.35f) / 0.15f) * (1 - smooth((e - 0.8f) / 0.2f))); }
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float a = i * 2.4f; mini(m, cos(a) * 1.4f, foot + 2.6f * ease(e) * rnd(i, 1), sin(a) * 1.4f, 0.16f * sin(PI * e), t, i, 1); }
    }

    // ------------------------------------------------------------------ Soap Slide
    /** A wet road of soap on the ground, striped in colour with suds along both edges; a pink bar of bath soap shoots down it, bubbles pop up behind. */
    private static void slide(MagicMesh m, float t, float dur, float len) {
        float g = ease(t / 6), x1 = 0.2f + len * g, end = 1 - smooth((t - dur + 10) / 10), y = -0.95f;
        for (int i = 0; i <= 12; i++) { float x = x1 * i / 12f, w = 1.0f + 0.12f * sin(x * 2.1f); m.node(x, y, -w, 0.5f, 0.5f, alpha(AQUA, 0.0f)); m.node(x, y, -w * 0.7f, 0.5f, 0.5f, alpha(blend(SKY, ROSE, 0.25f), 0.85f * end)); m.node(x, y + 0.02f, 0, 0.5f, 0.5f, alpha(blend(SKY, WHITE, 0.3f), 0.75f * end)); m.node(x, y, w * 0.7f, 0.5f, 0.5f, alpha(blend(SKY, VIOLET, 0.25f), 0.85f * end)); m.node(x, y, w, 0.5f, 0.5f, alpha(AQUA, 0.0f)); }
        m.net(SOFT, false, 5);
        for (int s = -1; s <= 1; s++) {
            for (int i = 0; i <= 24; i++) { float x = x1 * i / 24f; m.point(x, y + 0.05f, s * 0.55f + 0.15f * sin(x * 1.7f + s * 2 - t * 0.25f), s == 0 ? 0.11f : 0.15f, alpha(hue(x * 0.14f + s * 0.3f - t * 0.03f), end)); }
            m.blade(RIBBON, false, 0, 0.5f, 0, 0, 1);
        }
        for (int i = 0, n = m.some(14, 8); i < n; i++) { float x = len * (i + 0.5f) / n, grow = smooth((x1 - x) * 2) * end; if (grow > 0.05f) foam(m, x, y, (i % 2 == 0 ? 1.0f : -1.0f), 0.34f * grow * (0.8f + 0.4f * rnd(i, 1)), 2, i, t, 1); }
        for (int i = 0, n = m.some(18, 8); i < n; i++) { float x = len * (i + 0.5f) / n, born = 6 * (i + 0.5f) / n, f = (t - born) / 14, z = (rnd(i, 2) - 0.5f) * 2.2f; if (f > 0 && f < 1) mini(m, x, y + 0.2f + 1.7f * f, z, (0.13f + 0.15f * rnd(i, 3)) * smooth(f * 6), t, i, end * (1 - smooth((f - 0.7f) / 0.3f))); }
        for (int i = 1; i <= 3; i++) { float e = (t - i * 1.4f) / 9; if (e > 0 && e < 1) ring(m, len * i / 4f, -0.2f, 0, true, 0.75f + 0.55f * e, 0.09f * (1 - e), t, i * 0.3f, 1 - e); }
        float big = 0.105f * (1 - smooth((t - 14) / 8));
        if (big > 0.02f) { PaintFigure.rest(); float x = 0.6f + (len - 0.6f) * ease(t / 9); SOAP.draw(m, x, y + 0.06f, 0, big, PI / 2 + t * 0.30f * (1 - smooth(t / 12)), 0, -99, 99, .1f, 0xFFFFFFFF); }
        if (t < 10) for (int k = 0; k < 4; k++) { float z = (k - 1.5f) * 0.55f, x = len * ease(t / 9); trail(m, Math.max(0, x - 4), -0.3f + 0.25f * (k % 2), z, x - 0.5f, -0.3f + 0.25f * (k % 2), z, 0.09f, WHITE, 1 - t / 10); }
    }

    // ------------------------------------------------------------------ Bubble Whirl
    /** Three arms of bubbles sweep round and inward over the aimed ground and climb into one twisting column at the middle. */
    private static void whirl(MagicMesh m, float t, float dur, float r) {
        float g = ease(t / 6), end = 1 - smooth((t - dur + 7) / 7), pull = 1 - 0.25f * smooth(t / dur), turn = t * 0.30f;
        for (int k = 0; k < 3; k++) {
            for (int o = 0; o < 2; o++) {
                for (int i = 0; i <= 24; i++) { float f = i / 24f, a = k * TAU / 3 + f * 4.4f - turn, q = r * (1 - 0.8f * f) * pull * g + 0.1f, y = 0.12f + 5.4f * f * f * (0.4f + 0.6f * f);
                    m.point(cos(a) * q, y, sin(a) * q, (o == 0 ? 0.75f : 0.34f) * (0.25f + 0.75f * sin(PI * (0.1f + 0.8f * f))), alpha(o == 0 ? blend(DEEP, hue(k * 0.33f), 0.45f) : blend(hue(k * 0.33f + f), WHITE, 0.45f), end * (o == 0 ? 0.55f : 1) * smooth(f * 5))); }
                m.ribbon(RIBBON, false, 0, 0.5f);
            }
            for (int i = 0; i < 6; i++) {
                float f = frac(t * 0.028f + i / 6f + k * 0.11f), a = k * TAU / 3 + f * 4.4f - turn + 0.25f, q = r * (1 - 0.8f * f) * pull * g + 0.15f, y = 0.45f + 5.4f * f * f * (0.4f + 0.6f * f), R = r * (0.17f - 0.05f * f) * sin(PI * clamp(f * 1.05f + 0.02f)) * g;
                if (i % 2 == 0) bubble(m, cos(a) * q, y, sin(a) * q, R * 1.2f, 1, t, i + k * 7, 9, end); else mini(m, cos(a) * q, y, sin(a) * q, R, t, i + k, end);
            }
        }
        for (int i = 0, n = m.some(14, 7); i < n; i++) { float f = frac(t * 0.05f + rnd(i, 1)), a = i * 2.4f + turn * 1.6f, q = 0.3f + 0.75f * rnd(i, 2) + 0.7f * f * f; mini(m, cos(a) * q, 0.3f + 6.2f * f, sin(a) * q, (0.22f + 0.26f * rnd(i, 3)) * sin(PI * f) * g, t, i, end); }
        for (int i = 0; i < 2; i++) { float w = frac(t / 14 + i * 0.5f); ring(m, 0, 0.07f, 0, false, r * (1 - w) + 0.3f, 0.11f, t, i * 0.4f, sin(PI * w) * end); }
        foam(m, 0, 0, 0, 0.42f * g * end, 4, 3, t, 1);
    }

    // ------------------------------------------------------------------ Bubble Bath
    /** Bath time for the whole party: warm water over the ground, banks of suds, yellow ducks bobbing, steam and bubbles. */
    private static void bath(MagicMesh m, float t, float dur, float r) {
        float g = ease(t / 10), end = 1 - smooth((t - dur + 9) / 9), R = r * g;
        for (int k = 0; k <= 4; k++) for (int i = 0; i <= 28; i++) { float f = k / 4f, a = TAU * (i % 28) / 28, q = R * f * (1 + 0.025f * sin(a * 7 + t * 0.3f)); m.node(cos(a) * q, 0.06f, sin(a) * q, 0.5f, 0.5f, alpha(blend(0xFF52C8F4, 0xFFFFB4E0, 0.5f + 0.5f * sin(a * 3 + f * 5 - t * 0.15f)), end * (0.34f + 0.3f * f))); }
        m.net(SOFT, false, 29);
        ring(m, 0, 0.1f, 0, false, R, 0.16f, t, 0, end);
        for (int i = 0; i < 2; i++) { float w = frac(t / 26 + i * 0.5f); ring(m, 0, 0.08f, 0, false, R * (0.2f + 0.75f * w), 0.05f, t, 0.3f, (1 - w) * 0.8f * end); }
        for (int i = 0, n = m.some(13, 8); i < n; i++) {                                    // banks of suds round the rim
            float a = i * TAU / n + 0.2f * rnd(i, 1), q = R * (0.90f + 0.08f * rnd(i, 2)), s = (0.48f + 0.26f * rnd(i, 3)) * smooth((t - 0.3f * i) / 6) * end;
            foam(m, cos(a) * q, 0, sin(a) * q, s * 1.15f, i % 3 == 0 ? 3 : 2, i, t, 1);
        }
        for (int i = 0, n = m.some(6, 3); i < n; i++) { float a = i * TAU / n + 1.2f, q = R * (i % 2 == 0 ? 0.34f : 0.55f); foam(m, cos(a) * q, 0, sin(a) * q, 0.3f * g * end, 1, i + 20, t, 1); }
        for (int i = 0; i < 5; i++) {
            float a = i * TAU / 5 + 0.45f + t * 0.012f, q = r * (i % 2 == 0 ? 0.62f : 0.44f), bob = sin(t * 0.22f + i * 2), in = smooth((t - 3 - i) / 6);
            float big = 0.056f * in * end * (1 + 0.18f * sin(PI * clamp((t - 3 - i) / 8)));
            if (big > 0.01f) { PaintFigure.rest(); DUCK.draw(m, cos(a) * q, 0.08f + 0.07f * bob, sin(a) * q, big, -a + 0.9f * sin(t * 0.05f + i * 2.2f), 0.07f * cos(t * 0.22f + i), -99, 99, .1f, 0xFFFFFFFF); }
        }
        for (int i = 0, n = m.some(16, 10); i < n; i++) { float f = frac(t * (0.016f + 0.012f * rnd(i, 4)) + rnd(i, 5)), a = i * 2.39996f, q = R * 0.94f * (float) Math.sqrt((i + 0.5f) / n); mini(m, cos(a) * q, 0.25f + (q < 0.6f * R ? 1.1f : 2.0f) * f, sin(a) * q, (0.11f + 0.15f * rnd(i, 6)) * smooth(f * 6) * g, t, i, end * (1 - smooth((f - 0.8f) / 0.2f))); }
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float f = frac(t * 0.02f + i / (float) n), a = i * 2.4f, q = R * (0.35f + 0.5f * rnd(i, 7)), x = cos(a) * q, y = 0.5f + 1.9f * f, z = sin(a) * q; FlowSoft.puff(m, x, y, z, (0.35f + 0.6f * f) * g, 0xFFF4C8E4, 0xFFFFFFFF, 0.6f * sin(PI * f) * end * smooth((len(x - m.eye(0), y - m.eye(1), z - m.eye(2)) - 2) / 3), i, t); }
    }
}
