package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Fungus Magic: blocky Mr. Mushrooms in all his forms, square golden spores and white mycelium that spreads over the ground. Colours of the approved FungusFlow. */
final class FungusSpells extends MagicArt {
    private static final String[] PAGES = {"fungus_strike", "spore_burst", "mycelium_roots", "heavy_mr_mushroom", "running_mr_mushroom", "talking_mr_mushroom", "spore_armor", "mushroom_wall",
        "mycelium_mending", "spore_cloud", "towering_mr_mushroom", "mycelium_bloom", "mushroom_cap_bounce", "puffball_barrage", "deathcap_garden"};
    private static final int KIT = NAMES.length - 1;
    private static final PaintFigure RED = fig("red"), BROWN = fig("brown"), TAN = fig("tan"), GLOW = fig("glow"), DEATH = fig("death"), HEAVY = fig("heavy"), TALK = fig("talk"), RUNNER = fig("runner"),
        GIANT = fig("giant"), PUFF = fig("puff"), FLAP = fig("flap"), POD = fig("pod"), SHELF = fig("shelf"), SKULL = fig("skull"), MOREL = fig("morel");
    private static PaintFigure fig(String n) { return new PaintFigure("fungus_" + n, KIT); }
    /** How tall each figure is, in its own units. */
    private static final float RED_H = 19.5f, BROWN_H = 15, TAN_H = 16.2f, GLOW_H = 16.6f, DEATH_H = 22, HEAVY_H = 23.4f, TALK_H = 22.4f, GIANT_H = 40.8f, MOREL_H = 25.2f;

    private static final int MYC = 0xFFF4EFDC, MYC_D = 0xFFA89E7C, GOLD = 0xFFFFD860, GOLD_D = 0xFF9A6E14, OLIVE = 0xFFC8C24A, OLIVE_D = 0xFF56541A, PLUM = 0xFF5A4466, PLUM_D = 0xFF1A0E22,
        DIRT = 0xFF9A6E44, DIRT_D = 0xFF3E2816, TEAL = 0xFF7CFFD6, TEAL_D = 0xFF0E7A70, VENOM = 0xFFB6F04A, VIOLET = 0xFF8A4AA8;

    @Override String[] pages() { return PAGES; }

    // ------------------------------------------------------------------ shared pieces
    /** A still figure {@code s} blocks for a unit. */
    private static void put(MagicMesh m, PaintFigure f, float x, float y, float z, float s, float yaw, float tip) {
        if (s < 0.002f) return; PaintFigure.rest(); f.draw(m, x, y, z, s, yaw, tip, -99, 99, 0.1f, 0xFFFFFFFF);
    }
    /** A figure that is still partly in the ground: {@code sink} blocks of it lie under {@code y}. */
    private static void rise(MagicMesh m, PaintFigure f, float x, float y, float z, float s, float yaw, float tip, float sink) {
        if (s < 0.002f) return; PaintFigure.rest(); f.draw(m, x, y - sink, z, s, yaw, tip, sink - 0.02f, 99, 0.04f, 0xFFFFFFFF);
    }
    /** Grows fast past its size and settles. */
    private static float pop(float t) { if (t <= 0) return 0; if (t >= 1) return 1; float u = t - 1; return 1 + 2.7f * u * u * u + 1.7f * u * u; }
    /** The yaw that turns a figure's front from x, z to the one who looks. */
    private static float yawTo(MagicMesh m, float x, float z) { return (float) Math.atan2(m.eye(0) - x, m.eye(2) - z); }
    /** A square grain: a little cube, three faces of it seen. */
    private static void cube(MagicMesh m, float x, float y, float z, float h, float spin, int dark, int light) {
        if (h < 0.008f) return; float c = cos(spin) * h, s = sin(spin) * h; box(m, x, y, z, c, 0, s, 0, h, 0, -s, 0, c, dark, light, 1);
    }
    private static void glow(MagicMesh m, float x, float y, float z, float r, int c, float a) { if (a > 0.02f && r > 0.02f) m.sprite(SOFT, true, x, y, z, r, 0, alpha(c, a)); }
    /** Square spores that rise and circle in a round room of radius r. */
    private static void motes(MagicMesh m, float x, float y, float z, float r, float high, float size, int many, int salt, float t, float on, int dark, int light) {
        if (on <= 0.03f) return;
        for (int i = 0, n = m.some(many, many / 3); i < n; i++) {
            float f = frac(t * 0.022f * (0.6f + 0.8f * rnd(i, salt)) + rnd(i, salt + 1)), a = i * 2.39996f + salt + t * 0.02f, q = r * (0.2f + 0.8f * (float) Math.sqrt(rnd(i, salt + 2)));
            cube(m, x + cos(a) * q, y + high * f, z + sin(a) * q, size * (0.6f + 0.8f * rnd(i, salt + 3)) * sin(PI * f) * on, a + t * 0.1f, dark, light);
        }
    }
    private static void puff(MagicMesh m, float x, float y, float z, float r, int dark, int light, float thick, int seed, float t) { FlowSoft.puff(m, x, y, z, r, dark, light, thick, seed, t); }
    /** A flat soft band between two radii on the ground, bright on the side {@code b}. */
    private static void band(MagicMesh m, float x, float y, float z, float r0, float r1, int a, int b) {
        if (r1 <= 0.05f || (a >>> 24) + (b >>> 24) < 6) return; int n = m.some(30, 14);
        for (int i = 0; i <= n; i++) { float g = i * TAU / n; m.node(x + cos(g) * r0, y, z + sin(g) * r0, 0.5f, 0.5f, a); m.node(x + cos(g) * r1, y, z + sin(g) * r1, 0.5f, 0.5f, b); }
        m.net(SOFT, false, 2);
    }
    /** A wave on the ground that runs out to {@code r} as {@code e} goes 0..1: a bright front with a tail. */
    private static void wave(MagicMesh m, float x, float y, float z, float r, float e, int c, float on) {
        if (e <= 0 || e >= 1) return; float o = r * ease(e), w = 0.22f * r * (1 - 0.6f * e), a = on * (1 - e * e);
        band(m, x, y, z, Math.max(0, o - w), o, alpha(c, 0), alpha(c, a)); band(m, x, y, z, o, o + 0.18f * w + 0.06f, alpha(0xFFFFFFFF, a), alpha(c, 0));
    }
    /** A thread of mycelium over the ground: white, crooked, with two short side shoots; {@code g} how far it has grown. */
    private static void thread(MagicMesh m, float x0, float z0, float x1, float z1, float y, float g, float half, float wild, int seed, int dark, int light) {
        if (g <= 0.03f || half < 0.008f) return; g = Math.min(1, g);
        float dx = x1 - x0, dz = z1 - z0, l = Math.max(1e-3f, len(dx, dz, 0)), px = -dz / l, pz = dx / l; int n = 7;
        for (int o = 0; o < 2; o++) {
            for (int i = 0; i <= n; i++) { float f = i / (float) n * g, k = (rnd(i, seed) - 0.5f) * wild * sin(PI * Math.min(0.97f, f + 0.03f)) * 2;
                m.point(x0 + dx * f + px * k, y + 0.012f * o, z0 + dz * f + pz * k, half * (o == 0 ? 1.8f : 0.8f) * (1 - 0.75f * i / n), o == 0 ? dark : light); }
            m.ribbon(MOON, false, 0, 0.5f);
        }
        for (int s = 0; s < 2; s++) {
            float f = 0.3f + 0.35f * s; if (g < f) continue; int i = Math.round(f * n); float k = (rnd(i, seed) - 0.5f) * wild * sin(PI * Math.min(0.97f, f + 0.03f)) * 2, bx = x0 + dx * f + px * k, bz = z0 + dz * f + pz * k, side = s == 0 ? 1 : -1, q = l * 0.18f * clamp((g - f) * 4);
            m.point(bx, y + 0.01f, bz, half * 0.8f, light); m.point(bx + (px * side + dx / l * 0.7f) * q * 0.7f, y + 0.01f, bz + (pz * side + dz / l * 0.7f) * q * 0.7f, half * 0.55f, light); m.point(bx + (px * side * 0.9f + dx / l * 1.5f) * q, y + 0.01f, bz + (pz * side * 0.9f + dz / l * 1.5f) * q, 0.01f, MYC_D); m.ribbon(MOON, false, 0, 0.5f);
        }
    }
    /** Clods of earth thrown up round a spot; {@code e} 0..1. */
    private static void clods(MagicMesh m, float x, float ground, float z, float reach, float high, float size, float e, int many, int salt) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, n = m.some(many, many / 3); i < n; i++) {
            float a = i * 2.39996f + salt, d = reach * (0.35f + 0.65f * rnd(i, salt)) * ease(e), y = ground + high * (0.4f + 0.9f * rnd(i, salt + 1)) * 4 * e * (1 - e), s = size * (0.6f + 0.8f * rnd(i, salt + 2)) * (1 - e * e);
            cube(m, x + cos(a) * d, y + s, z + sin(a) * d, s, a + e * 6, DIRT_D, i % 3 == 0 ? 0xFF6CA83C : DIRT);
        }
    }
    /** A thick root of mycelium through the points (x, y, z) from the foot to the tip, bent over a middle one. */
    private static void root(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float x2, float y2, float z2, float g, float half, int core, int edge) {
        if (g <= 0.04f) return; int n = 7;
        for (int i = 0; i < n; i++) { float f = i / (n - 1f) * g, a = (1 - f) * (1 - f), b = 2 * f * (1 - f), c = f * f, k = 0.2f * sin(i * 2.7f + x0 * 3 + z0) * sin(PI * f); X[i] = a * x0 + b * x1 + c * x2 + k; Y[i] = a * y0 + b * y1 + c * y2 + k * 0.6f; Z[i] = a * z0 + b * z1 + c * z2; W[i] = half * (1 - 0.74f * i / (n - 1f)) * (1 + 0.38f * sin(i * 2.9f + x0)); }
        rimmed(m, n, 4, core, edge, 1);
    }

    // ------------------------------------------------------------------ the spells: casts
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        switch (spell) {
            case 0 -> strikeCast(m, t, dur, len, p);
            case 1 -> burstPodCast(m, t, dur, len, p);
            case 3 -> heavyCast(m, t, dur, len, p);
            case 4 -> runningCast(m, t, dur, len, p);
            case 9 -> cloudCast(m, t, dur, len, p);
            case 10 -> towerCast(m, t, dur, len, p);
            case 13 -> puffballCast(m, t, dur, len, p);
            default -> { return false; }
        }
        return true;
    }

    /** Spore Strike: a spiked husk thrown spinning, a double helix of spores winding wide behind it. */
    private void strikeCast(MagicMesh m, float t, float dur, float L, float p) {
        float u = clamp(t / dur), x = 1.3f + (L - 1.3f) * u, near = smooth(x / 3.5f), s = 3.1f * p * (0.35f + 0.65f * near);
        // the throw: a wheel of white threads with a square spore at each tip, wider than the thrower
        float e = t / 7; if (e < 1) for (int i = 0, n = m.some(10, 6); i < n; i++) {
            float a = i * TAU / n + 0.3f, r0 = 0.6f + 1.0f * ease(e), r1 = 1.1f + 1.8f * ease(e), w = 0.15f * (1 - e);
            m.point(0.9f, sin(a) * r0, cos(a) * r0, w, MYC_D); m.point(1.1f + e, sin(a + 0.25f) * r1, cos(a + 0.25f) * r1, w, MYC); m.ribbon(MOON, false, 0, 0.5f);
            cube(m, 1.1f + e, sin(a + 0.25f) * r1, cos(a + 0.25f) * r1, 0.22f * (1 - e), t, GOLD_D, GOLD);
        }
        PaintFigure.rest(); POD.draw(m, x, 0, 0, s / 14, t * 0.8f, t * 0.55f, -99, 99, 0.1f, 0xFFFFFFFF);
        glow(m, x, 0, 0, 0.9f * s, 0xFFC8A030, 0.35f);
        for (int k = 0; k < 2; k++) {
            int n = 14;
            for (int i = 0; i < n; i++) { float back = 0.4f + i * 0.42f, q = x - back; if (q < 0.5f) break; float a = back * 1.25f - t * 0.7f + k * PI, r = Math.min(1.9f, 0.45f + back * 0.34f) * near;
                m.point(q, sin(a) * r, cos(a) * r, 0.34f * (1 - i / (float) n), k == 0 ? MYC : OLIVE); }
            m.ribbon(MOON, false, 0, 0.5f);
        }
        for (int i = 0, n = m.some(20, 8); i < n; i++) { float back = 0.5f + i * 0.34f, q = x - back; if (q < 0.5f) break; float a = back * 1.25f - t * 0.7f + (i % 2) * PI, r = Math.min(2.0f, 0.5f + back * 0.36f) * near;
            cube(m, q, sin(a) * r, cos(a) * r, 0.27f * (1 - i / (float) n), a, i % 3 == 0 ? OLIVE_D : GOLD_D, i % 3 == 0 ? OLIVE : GOLD); }
    }

    /** Spore Burst: a fat warted puffball lobbed high, tumbling, leaving puffs of spores. */
    private void burstPodCast(MagicMesh m, float t, float dur, float L, float p) {
        float u = clamp(t / dur), x = 1.4f + (L - 1.4f) * u, y = 2.8f * p * sin(PI * u), near = smooth(x / 3.5f), s = 2.2f * p * (0.35f + 0.65f * near);
        if (t < 8) for (int i = 0, n = m.some(9, 5); i < n; i++) { float a = i * TAU / n, r = 0.7f + 1.0f * ease(t / 8); puff(m, 1.2f, sin(a) * r * 0.7f - 0.4f, cos(a) * r, 0.34f, OLIVE_D, OLIVE, 0.85f * (1 - t / 8), i, t); }
        PaintFigure.rest(); PUFF.draw(m, x, y - s * 0.5f, 0, s / 12.4f, t * 0.35f, sin(t * 0.5f) * 0.5f, -99, 99, 0.1f, 0xFFFFFFFF);
        for (int i = 1, n = m.some(10, 5); i <= n; i++) {
            float q = u - i * 0.035f, qx = 1.4f + (L - 1.4f) * q; if (q < 0.04f) break; float a = i * 2.4f;
            puff(m, qx, 2.8f * p * sin(PI * q) + 0.35f * sin(a), 0.6f * cos(a) * (1 + i * 0.2f), p * (0.45f + 0.09f * i), OLIVE_D, 0xFFE8DA7A, 0.9f * (1 - i / (n + 1f)), i, t);
            cube(m, qx, 2.8f * p * sin(PI * q) + 0.9f * sin(a * 1.7f) * p, 1.5f * cos(a * 1.3f) * p, 0.15f * (1 - i / (n + 1f)), a + t, GOLD_D, GOLD);
        }
    }

    /** Heavy Mr. Mushroom: a small black cap flung in a falling arc, dark spores dropping off it like stones. */
    private void heavyCast(MagicMesh m, float t, float dur, float L, float p) {
        float u = clamp(t / (dur - 1)), x = 1.4f + (L - 1.4f) * u, y = 2.6f * sin(PI * u * u * 0.85f + 0.15f * PI * u), near = smooth(x / 3), s = 2.1f * (0.4f + 0.6f * near);
        if (t < 7) for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = i * TAU / n + t * 0.2f, r = 2.2f - 1.2f * ease(t / 7); cube(m, 1.1f, sin(a) * r * 0.8f, cos(a) * r, 0.2f * (1 - t / 9), a, PLUM_D, PLUM); }
        PaintFigure.rest(); HEAVY.draw(m, x, y - s * 0.4f, 0, s / HEAVY_H, -PI / 2, u * TAU * 1.0f, -99, 99, 0.1f, 0xFFFFFFFF);
        for (int i = 1, n = m.some(16, 7); i <= n; i++) {
            float q = u - i * 0.045f; if (q < 0.02f) break; float a = i * 2.4f, qx = 1.4f + (L - 1.4f) * q, qy = 2.6f * sin(PI * q * q * 0.85f + 0.15f * PI * q) - 0.085f * i * i * 0.12f - 0.07f * i;
            cube(m, qx, qy + 0.35f * sin(a), 1.0f * cos(a), 0.26f * (1 - i / (n + 2f)), a + t * 0.3f, PLUM_D, i % 3 == 0 ? 0xFF8C6A9C : PLUM);
            if (i % 4 == 1) puff(m, qx, qy, 0.6f * sin(a * 2), 0.65f, PLUM_D, PLUM, 0.7f, i, t);
        }
    }

    /** Running Mr. Mushroom: the Russula sprints down the line with swinging arms and legs, dust and mycelium behind him. */
    private void runningCast(MagicMesh m, float t, float dur, float L, float p) {
        float go = clamp(t / (dur * 0.62f)), end = Math.max(1.5f, L - 1.3f), x = mix(Math.min(2.6f, end), end, smooth(go)), step = x * 2.3f + t * 0.4f, leave = 1 - smooth((t - dur + 6) / 5), s = 3.2f * pop(t / 4) * leave / 20, hop = 0.28f * Math.abs(sin(step)) * leave, y = -0.95f + hop;
        float swing = 0.95f * sin(step);
        PaintFigure.rest();
        PaintFigure.bend(1, swing, 0, 0.35f); PaintFigure.bend(3, -swing, 0, -0.35f);      // arms: left, right
        PaintFigure.bend(2, -swing, 0, 0); PaintFigure.bend(4, swing, 0, 0);
        RUNNER.draw(m, x, y, 0.75f * sin(PI * go) * (1 - go * 0.5f), s, PI / 2, 0.14f, -99, 99, 0.1f, 0xFFFFFFFF);
        if (t < 8) for (int i = 0, n = m.some(12, 6); i < n; i++) { float a = i * TAU / n, r = 0.8f + 1.3f * ease(t / 8); cube(m, 1.0f, -0.7f + Math.max(0, sin(a)) * r, cos(a) * r, 0.14f * (1 - t / 8), a, GOLD_D, GOLD); }
        for (int k = -1; k < 2; k += 2) thread(m, 0.4f, k * 0.45f, x - 0.5f, k * 0.45f, -0.96f, 1, 0.07f, 0.5f, k + 9, MYC_D, MYC);
        for (int i = 0, n = m.some(12, 6); i < n; i++) {
            float q = x - 0.6f - i * 0.55f; if (q < 0.4f) break; float side = i % 2 == 0 ? 1 : -1, a = 1 - i / (float) n;
            puff(m, q, -0.7f + 0.04f * i, side * (0.6f + 0.07f * i), 0.34f + 0.035f * i, 0xFF8A6C44, 0xFFF0DCB4, 0.9f * a * leave, i, t);
            cube(m, q + 0.2f, -0.6f + 1.3f * frac(i * 0.37f + t * 0.06f), side * (0.9f + 0.4f * rnd(i, 2)), 0.1f * a * leave, t + i, GOLD_D, GOLD);
        }
        if (leave < 1) motes(m, end, -0.9f, 0, 1.5f, 3, 0.11f, 20, 3, t * 3, sin(PI * (1 - leave)), GOLD_D, GOLD);
    }

    /** Spore Cloud: a great rolling grey-brown ball of spores bowled high to the spot, shedding billows to both sides. */
    private void cloudCast(MagicMesh m, float t, float dur, float L, float p) {
        float u = clamp(t / dur), x = 1.5f + (L - 1.5f) * u, near = smooth(x / 3.5f), r = (1.15f + 0.65f * u) * p * (0.4f + 0.6f * near), y = 1.4f * sin(PI * u), z = 1.3f * sin(PI * clamp(0.2f + 0.8f * u));
        if (t < 9) { m.wave(1.6f, 0, 0.8f, 1, 0, 0, 2.8f, t / 9f, 0xFFD8C088); for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = i * TAU / n, q = 1.0f + 1.4f * ease(t / 9f); puff(m, 1.6f, sin(a) * q * 0.7f, cos(a) * q, 0.45f, 0xFF3A2C18, 0xFFD8C498, 1 - t / 9f, i + 40, t); } }
        for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = i * TAU / n + t * 0.55f, q = r * (i % 3 == 0 ? 0.3f : 0.85f); puff(m, x + q * cos(a) * 0.8f, y + q * sin(a), z + q * 0.9f * sin(a * 2 + i), r * 0.72f, 0xFF352814, i % 3 == 0 ? 0xFFE4D4A8 : 0xFFB09A6C, 1, i, t); }
        for (int i = 0, n = m.some(18, 8); i < n; i++) { float back = i * 0.34f, qx = x - back + 0.3f; if (qx < 0.7f) break; float a = i * 2.4f - t * 0.6f, q = r * (1.25f + 0.05f * i);
            cube(m, qx, y + sin(a) * q, z + cos(a) * q, 0.24f * (1 - i / (float) n), a, 0xFF2E2418, i % 4 == 0 ? GOLD : 0xFF9C8A62);
            if (i % 3 == 1) puff(m, qx - 0.6f, y - 0.3f + 0.3f * sin(a), z + (i % 2 == 0 ? 1.0f : -1.0f) * r, r * 0.7f * (1 - i / (float) n), 0xFF352814, 0xFFC8B488, 0.85f, i + 3, t); }
    }

    /** Towering Mr. Mushroom, the seed: a glowing spore flung to the ground, a gold corkscrew after it. */
    private void towerCast(MagicMesh m, float t, float dur, float L, float p) {
        float u = clamp(t / dur), x = 1.4f + (L - 1.4f) * u, y = 1.8f * sin(PI * u), near = smooth(x / 3);
        PaintFigure.rest(); POD.draw(m, x, y, 0, 0.24f * (0.4f + 0.6f * near), t * 0.9f, t * 0.6f, -99, 99, 0.1f, 0xFFFFFFFF);
        if (t < 9) m.wave(1.4f, 0.2f, 0, 1, 0, 0, 2.8f, t / 9f, GOLD);
        glow(m, x, y, 0, 1.6f * near, GOLD, 0.6f);
        if (t < 7) for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = i * TAU / n, q = 0.8f + 1.4f * ease(t / 7); cube(m, 1.1f, sin(a) * q, cos(a) * q, 0.2f * (1 - t / 8), a + t * 0.2f, i % 2 == 0 ? DIRT_D : GOLD_D, i % 2 == 0 ? 0xFF6CA83C : GOLD); }
        for (int k = 0; k < 3; k++) { for (int i = 0; i < 9; i++) { float q = u - i * 0.035f; if (q < 0) break; float qx = 1.4f + (L - 1.4f) * q, a = i * 0.85f - t * 0.9f + k * TAU / 3, r = (0.6f + 0.24f * i) * near;
                m.point(qx, 1.8f * sin(PI * q) + sin(a) * r, cos(a) * r, 0.34f * (1 - i / 9f), k == 0 ? MYC : GOLD); }
            m.ribbon(MOON, false, 0, 0.5f); }
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float q = u - i * 0.05f; if (q < 0.03f) break; float a = i * 2.4f; cube(m, 1.4f + (L - 1.4f) * q, 1.8f * sin(PI * q) + 0.8f * sin(a), 0.8f * cos(a), 0.11f * (1 - i / 10f), a + t, GOLD_D, GOLD); }
    }

    /** Puffball Barrage: five warted puffballs thrown in a fan that closes on the foe. */
    private void puffballCast(MagicMesh m, float t, float dur, float L, float p) {
        for (int k = -2; k <= 2; k++) {
            float u = clamp((t - (k + 2) * 0.45f) / (dur - 2.2f)); if (u <= 0 || u >= 1) continue;
            float bow = sin(PI * Math.min(1, u * 1.05f)), x = 1.2f + (L - 1.2f) * u, z = k * 1.15f * bow + k * 0.25f, y = (1.45f - 0.35f * Math.abs(k)) * bow - 0.15f, s = 1.15f * smooth(0.35f + x / 3);
            PaintFigure.rest(); PUFF.draw(m, x, y - s * 0.5f, z, s / 12.4f, t * 0.6f + k, t * 0.5f, -99, 99, 0.1f, 0xFFFFFFFF);
            for (int i = 1; i <= 4; i++) { float q = u - i * 0.055f; if (q < 0.02f) break; float b = sin(PI * Math.min(1, q * 1.05f));
                puff(m, 1.2f + (L - 1.2f) * q, (1.45f - 0.35f * Math.abs(k)) * b - 0.15f, k * 1.15f * b + k * 0.25f, 0.48f - 0.06f * i, 0xFF8A9050, 0xFFF6F2D0, 0.85f - 0.16f * i, i + k * 5, t); }
        }
    }

    // ------------------------------------------------------------------ zones
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        switch (spell) {
            case 1 -> lingerZone(m, t, dur, r);
            case 2 -> rootsZone(m, t, dur, r);
            case 3 -> heavyZone(m, t, dur, r);
            case 4 -> trailZone(m, t, dur, r);
            case 5 -> talkZone(m, t, dur, r);
            case 6 -> armorZone(m, t, dur, r);
            case 7 -> wallZone(m, t, dur, r);
            case 8 -> mendZone(m, t, dur, r);
            case 9 -> cloudZone(m, t, dur, r);
            case 10 -> { if (dur < 50) heaveZone(m, t, dur, r); else giantZone(m, t, dur, r); }
            case 11 -> bloomZone(m, t, dur, r);
            case 14 -> gardenZone(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }

    /** What the puffball leaves: a low olive cloud over little puffballs that keep puffing. */
    private void lingerZone(MagicMesh m, float t, float dur, float r) {
        float on = smooth(t / 6) * (1 - smooth((t - dur + 12) / 12));
        for (int i = 0, n = m.some(14, 8); i < n; i++) { float a = i * 2.39996f + t * 0.018f, q = r * (0.25f + 0.72f * (float) Math.sqrt((i + 0.5f) / n)); puff(m, cos(a) * q, 0.45f + 0.55f * rnd(i, 1) + 0.12f * sin(t * 0.1f + i), sin(a) * q, r * (0.26f + 0.1f * rnd(i, 2)), 0xFF5E5A1C, 0xFFE6DA62, 0.72f * on, i, t); }
        for (int i = 0, n = m.some(8, 5); i < n; i++) {
            float a = i * TAU / n + 0.4f, q = r * (i % 2 == 0 ? 0.55f : 0.92f), beat = frac((t + i * 7) / 20f), s = (0.55f + 0.25f * rnd(i, 3)) * pop(t / 6 - i * 0.15f) * (1 - smooth((t - dur + 8) / 8)) * (1 + 0.18f * sin(PI * clamp(beat * 4)));
            put(m, PUFF, cos(a) * q, -0.05f, sin(a) * q, s / 12.4f, a, 0);
            if (beat < 0.6f) puff(m, cos(a) * q, s + 1.1f * beat, sin(a) * q, 0.18f + 0.4f * beat, OLIVE_D, 0xFFF4EA8C, on * (1 - beat / 0.6f), i + 20, t);
        }
        band(m, 0, 0.04f, 0, 0, r, alpha(0xFF7A7420, 0.45f * on), alpha(0xFF9A9430, 0.25f * on)); band(m, 0, 0.05f, 0, r * 0.93f, r, alpha(GOLD, 0), alpha(GOLD, 0.7f * on));
        motes(m, 0, 0.1f, 0, r, 1.9f, 0.075f, 34, 7, t, on, GOLD_D, GOLD);
    }

    /** Mycelium Roots: white threads race forward and throw up hooked roots that close over every ankle in the row. {@code L} the length of the row; it starts a quarter of it behind the middle. */
    private void rootsZone(MagicMesh m, float t, float dur, float L) {
        float x0 = -0.25f * L, back = 1 - smooth((t - dur + 9) / 8), run = ease(t / 12) * back, front = x0 + 0.8f + (L - 0.8f) * run;
        for (int k = -2; k <= 2; k++) {                                                                                  // the main roots, side by side along the row
            float z = k * 0.42f;
            thread(m, x0 + 0.5f, z * 0.3f, front - Math.abs(k) * 0.3f, z * 1.5f, 0.06f + 0.004f * k, 1, 0.075f * back + 0.01f, 1.1f, 31 + k, MYC_D, MYC);
        }
        for (int i = 0; i < 6; i++) {                                                                                    // pairs of hooks that close over the way
            float x = x0 + 1.5f + i * (L - 2.2f) / 5, g = ease((front - x) / 1.6f) * back, squeeze = 0.12f * Math.max(0, sin((t - i * 1.5f) * 0.62f)) * smooth((t - 18) / 6);
            if (g <= 0) continue;
            for (int side = -1; side <= 1; side += 2) {
                float xx = x + side * 0.22f, high = 1.7f + 1.6f * rnd(i * 2 + side + 1, 7), lean = (rnd(i * 2 + side + 1, 8) - 0.5f) * 1.5f, wide = 1.15f + 0.6f * rnd(i * 2 + side + 1, 9);
                root(m, xx - 0.2f, -0.05f, side * wide, xx + lean * 0.3f, high, side * wide * 0.95f, xx + lean, high * 0.42f - squeeze * 2, -side * (0.2f + squeeze), g, 0.25f, 0xFFF0E2B8, 0xFF6E5A34);
                if (g > 0.5f) put(m, i % 3 == 0 && side > 0 || i % 3 == 2 && side < 0 ? RED : i % 2 == 0 ? BROWN : TAN, 0.25f * (xx - 0.2f) + 0.5f * (xx + lean * 0.3f) + 0.25f * (xx + lean), 0.72f * high, side * wide * 0.68f, (0.5f + 0.3f * rnd(i, side + 3)) * pop((g - 0.5f) * 2) / RED_H, i + side, -side * 0.45f);
                root(m, xx + lean * 0.3f, high * 0.55f * g, side * wide * 0.8f, xx - lean * 0.2f, high * 0.95f, side * wide * 0.55f, xx - lean * 0.6f, high * 0.75f, side * 0.2f, ease((front - x - 0.8f) / 1.6f) * back, 0.085f, 0xFFF4EED8, 0xFF9A8A5C);
                root(m, xx + 0.45f, -0.05f, side * 1.05f, xx + 0.3f, 1.25f, side * 1.2f, xx + 0.1f, 0.75f, side * 0.25f, g, 0.13f, 0xFFF0E8CC, 0xFF8A7A50);
                cube(m, xx - 0.2f, 0.06f, side * wide, 0.17f * g, i, DIRT_D, DIRT); cube(m, xx + 0.45f, 0.04f, side * 1.05f, 0.11f * g, i * 2, DIRT_D, DIRT);
            }
            float a = pop((front - x - 0.8f) / 2) * back;
            put(m, i % 2 == 0 ? BROWN : RED, x + 0.6f, 0, (i % 2 == 0 ? 1.65f : -1.65f), (0.75f + 0.25f * rnd(i, 4)) * a / RED_H, i, 0);
            put(m, i % 2 == 0 ? TAN : BROWN, x - 0.1f, 0, (i % 2 == 0 ? -1.6f : 1.6f), 0.5f * a / TAN_H, i * 2, 0);
        }
        if (t < 14) { clods(m, front, 0, 0, 1.4f, 1.0f, 0.14f, frac(t / 7), 9, (int) (t / 7)); glow(m, front, 0.3f, 0, 1.0f, GOLD, 0.5f * (1 - t / 14)); }
        motes(m, x0 + L * 0.5f, 0.05f, 0, 1.4f, 1.6f, 0.07f, 18, 5, t, smooth((t - 8) / 8) * back, GOLD_D, GOLD);
    }

    /** Heavy Mr. Mushroom: the old black cap sits on the target's head, swells and presses down; threads pull from its rim into the ground and rings of weight drop round it. */
    private void heavyZone(MagicMesh m, float t, float dur, float r) {
        float g = clamp(t / dur), left = smooth((dur - t) / 4), in = pop(t / 8) * (0.7f + 0.3f * left), high = (1.35f + 1.75f * ease(g)) * in, y = 2.2f - 0.5f * smooth(g) + 0.04f * sin(t * 1.3f) * g, fat = high / HEAVY_H, rim = 0.5f * high;
        PaintFigure.rest(); HEAVY.draw(m, 0, y, 0, fat, yawTo(m, 0, 0), 0.05f * sin(t * 0.2f), -99, 99, 0.1f, 0xFFFFFFFF);
        float grip = smooth((t - 6) / 8) * left;
        for (int i = 0, n = m.some(7, 5); i < n; i++) { float a = i * TAU / n + 0.5f, q = r * (0.9f + 0.45f * g);
            root(m, cos(a) * rim * 0.95f, y + 0.55f * high, sin(a) * rim * 0.95f, cos(a) * q * 1.05f, y * 0.55f, sin(a) * q * 1.05f, cos(a) * q * 1.15f, 0, sin(a) * q * 1.15f, grip, 0.075f, 0xFF8E7A9C, 0xFF24142C); }
        for (int k = 0; k < 3; k++) { float f = frac(t / 18f + k / 3f); band(m, 0, y * (1 - f * f) + 0.06f, 0, r * (0.7f + 0.35f * f), r * (0.95f + 0.45f * f), alpha(PLUM_D, 0), alpha(PLUM, 0.8f * sin(PI * f) * smooth(t / 8) * left)); }
        for (int i = 0, n = m.some(9, 5); i < n; i++) { float a = i * TAU / n + 0.2f; thread(m, cos(a) * 0.3f, sin(a) * 0.3f, cos(a) * r * (1.1f + 0.7f * g), sin(a) * r * (1.1f + 0.7f * g), 0.05f, smooth(t / 14 - 0.05f * i), (0.04f + 0.05f * g) * left, 0.55f, 61 + i, PLUM_D, PLUM); }
        band(m, 0, 0.04f, 0, 0, r * (0.8f + 0.5f * g), alpha(PLUM_D, 0.55f * smooth(t / 8) * left), alpha(PLUM_D, 0.1f * left));
        for (int i = 0, n = m.some(14, 6); i < n; i++) { float a = i * 2.4f, f = frac(t * 0.05f + rnd(i, 3)), q = rim * (0.6f + 0.5f * rnd(i, 4)); cube(m, cos(a) * q, (y + 0.45f * high) * (1 - f * f), sin(a) * q, 0.1f * (1 - f) * smooth(t / 8), a, PLUM_D, PLUM); }
    }

    /** The mycelium trail the running one leaves: a white carpet of threads with his footprints and little ones popping up beside them. */
    private void trailZone(MagicMesh m, float t, float dur, float r) {
        float on = 1 - smooth((t - dur + 10) / 9), grow = smooth(t / 8);
        for (int k = -1; k < 2; k++) thread(m, -r, k * 0.4f, r, k * 0.55f, 0.05f + 0.006f * k, grow, 0.07f * on, 1.1f, 71 + k, MYC_D, MYC);
        for (int i = 0, n = Math.max(6, m.some(10, 6)); i < n; i++) {
            float x = -r + (i + 0.5f) * 2 * r / n, side = i % 2 == 0 ? 1 : -1, a = pop((t - i * 0.6f) / 6) * on;
            thread(m, x - r * 0.08f, side * 0.2f, x + r * 0.08f, side * 1.3f, 0.04f, a, 0.05f, 0.3f, 80 + i, MYC_D, MYC);
            put(m, i % 3 == 0 ? RED : i % 3 == 1 ? BROWN : TAN, x, 0, side * (1.15f + 0.2f * rnd(i, 1)), (0.9f + 0.6f * rnd(i, 2)) * a * (1 + 0.06f * sin(t * 0.3f + i)) / RED_H, i, 0);
            put(m, BROWN, x + 0.3f, 0, -side * (0.95f + 0.25f * rnd(i, 3)), 0.65f * a / BROWN_H, i * 3, 0);
            band(m, x, 0.07f, side * 0.45f, 0, 0.27f, alpha(0xFF3A2A14, 0.8f * a), alpha(0xFF3A2A14, 0));
        }
        for (int i = 0, n = m.some(26, 9); i < n; i++) { float f = frac(t * 0.025f * (0.6f + rnd(i, 4)) + rnd(i, 5)); cube(m, -r + 2 * r * rnd(i, 6), 1.5f * f, 2.4f * (rnd(i, 7) - 0.5f), 0.08f * sin(PI * f) * on * grow, i + t * 0.1f, GOLD_D, GOLD); }
    }

    /** Talking Mr. Mushroom listens: two pulses race out over the ground, and small ones pop up where they pass, each turned inwards with a mark over its head. */
    private void talkZone(MagicMesh m, float t, float dur, float r) {
        float on = 1 - smooth((t - dur + 10) / 9);
        for (int k = 0; k < 3; k++) wave(m, 0, 0.08f + 0.01f * k, 0, r, (t - 9 * k) / 26, k == 1 ? 0xFFFFF0C0 : GOLD, 0.95f);
        for (int i = 0, n = m.some(12, 8); i < n; i++) { float a = i * TAU / n + 0.2f; thread(m, cos(a) * 1.3f, sin(a) * 1.3f, cos(a) * r * 0.92f, sin(a) * r * 0.92f, 0.04f, smooth(t / 18) * on, 0.045f * on, 1.4f, 91 + i, MYC_D, MYC); }
        for (int i = 0, n = Math.max(7, m.some(11, 7)); i < n; i++) {
            float a = i * 2.39996f + 0.9f, q = r * (0.28f + 0.66f * (i + 0.5f) / n), born = 3 + q / r * 17, g = pop((t - born) / 6) * on, x = cos(a) * q, z = sin(a) * q;
            if (g <= 0) continue;
            put(m, i % 2 == 0 ? RED : BROWN, x, 0, z, (i % 2 == 0 ? 1.5f : 1.2f) * g / RED_H, (float) Math.atan2(-x, -z), 0);
            float mark = 2.35f + 0.12f * sin(t * 0.5f + i); box(m, x, mark + 0.18f, z, 0.11f * g, 0, 0, 0, 0.3f * g, 0, 0, 0, 0.11f * g, GOLD_D, 0xFFFFF0A0, 1); cube(m, x, mark - 0.33f, z, 0.12f * g, 0, GOLD_D, 0xFFFFF0A0); glow(m, x, mark, z, 0.7f * g, GOLD, 0.45f);
        }
        motes(m, 0, 0.1f, 0, r * 0.8f, 1.4f, 0.08f, 20, 9, t, on * smooth(t / 10), GOLD_D, GOLD);
    }

    /** Spore Armor: banded shelf fungi grown out round the body like plates, small caps at the feet and spores that circle. */
    private void armorZone(MagicMesh m, float t, float dur, float r) {
        float out = 1 - smooth((t - dur + 10) / 9), turn = t * 0.035f;
        for (int k = 0; k < 2; k++) for (int i = 0; i < 4; i++) {
            float a = i * TAU / 4 + (k == 0 ? turn : -turn) + k * PI / 4, g = pop((t - 3 - i - k * 2) / 7) * out, y = k == 0 ? 0.45f : 1.3f, q = k == 0 ? 0.82f : 0.68f, beat = 1 + 0.07f * sin(t * 0.22f + i + k * 2), x = sin(a) * q, z = cos(a) * q;
            put(m, SHELF, x, y + 0.03f * sin(t * 0.15f + i), z, (k == 0 ? 0.056f : 0.048f) * g * beat, a, 0.55f);
        }
        for (int i = 0, n = m.some(9, 6); i < n; i++) { float a = i * TAU / n + 0.2f, q = 1.15f + 0.25f * (i % 2), g = pop((t - i) / 8) * out, f = frac((t + i * 9) / 40f);
            put(m, i % 3 == 0 ? RED : i % 3 == 1 ? BROWN : TAN, sin(a) * q, 0, cos(a) * q, (0.34f + 0.26f * rnd(i, 1)) * g * (1 + 0.25f * sin(PI * clamp(f * 5))) / RED_H, a, 0);
            thread(m, sin(a) * 0.35f, cos(a) * 0.35f, sin(a) * r, cos(a) * r, 0.04f, smooth((t - i) / 14) * out, 0.035f, 0.35f, 101 + i, MYC_D, MYC);
            if (f < 0.3f && i % 2 == 0) puff(m, sin(a) * q, 0.4f + 1.2f * f, cos(a) * q, 0.18f + 0.6f * f, OLIVE_D, 0xFFF0E080, 0.7f * out * (1 - f / 0.3f), i, t); }
        for (int i = 0, n = m.some(24, 10); i < n; i++) { float a = i * TAU / n - t * 0.05f * (i % 2 == 0 ? 1 : 0.7f), q = r * (0.6f + 0.4f * rnd(i, 2)), y = 0.15f + 0.85f * rnd(i, 3) + 0.2f * sin(t * 0.13f + i);
            cube(m, cos(a) * q, y, sin(a) * q, 0.065f * smooth(t / 8) * out, a * 3, i % 3 == 0 ? OLIVE_D : GOLD_D, i % 3 == 0 ? OLIVE : GOLD); }
    }

    /** Mushroom Wall: giant caps and stems burst from the ground in a row across the way ({@code +x} is ahead), the middle one glaring out, and spit spores at whoever presses. */
    private void wallZone(MagicMesh m, float t, float dur, float r) {
        float out = smooth((t - dur + 14) / 13), w = r / 2.5f;
        for (int i = 0; i < 9; i++) {                                                                                   // five tall ones, apart and of unlike height, four low ones before them
            float z = (i < 5 ? (i - 2) * 1.55f : (i - 6.5f) * 1.25f) * w, x = i < 5 ? (i % 2 == 0 ? 0.45f : -0.45f) : 1.15f,
                h = i == 2 ? 2.7f : i == 1 ? 4.0f : i == 3 ? 3.5f : i == 0 ? 2.3f : i == 4 ? 2.0f : 0.95f + 0.35f * (i % 2), born = i < 5 ? Math.abs(i - 2) * 1.2f : 4 + (i - 5), g = (t - born) / 7, up = (g <= 0 ? 0 : pop(g)) * (1 - out);
            if (up <= 0.01f) continue;
            PaintFigure f = i == 1 || i == 3 ? TAN : i == 6 || i == 8 ? BROWN : RED;
            float units = f == BROWN ? BROWN_H : f == TAN ? TAN_H : RED_H;
            rise(m, f, x, 0, z, h / units, i * 1.7f, 0, h * (1 - Math.min(1, up)));
            if (i < 5) { if (i == 1 || i == 3) put(m, SHELF, x, h * 0.36f * up, z, 0.05f * up, PI / 2, -0.1f); clods(m, x + 0.3f, 0, z, 1.2f, 0.9f, 0.16f, (t - born) / 14, 5, i); }
        }
        float on = smooth((t - 10) / 8) * (1 - out);
        for (int i = 0, n = m.some(12, 6); i < n; i++) { float f = frac(t / 20f + rnd(i, 1) * 0.25f), z = (rnd(i, 2) - 0.5f) * 5 * w, y = 0.7f + 2.2f * rnd(i, 3);
            if (f < 0.55f) puff(m, 0.9f + 2.4f * ease(f / 0.55f), y - 0.5f * f, z, 0.22f + 0.55f * f, OLIVE_D, 0xFFF2E27A, 0.85f * on * (1 - f / 0.55f), i, t);
            cube(m, 0.9f + 2.8f * f, y + 0.3f - f, z + 0.4f * sin(i), 0.08f * on * (1 - f), i + t * 0.2f, GOLD_D, GOLD); }
        for (int i = 0; i < 5; i++) thread(m, 0, (i - 2) * 1.2f * w, 2.2f, (i - 2) * 1.5f * w, 0.05f, smooth((t - 6) / 12) * (1 - out), 0.06f, 0.7f, 111 + i, MYC_D, MYC);
    }

    /** Mycelium Mending: teal-white stitching runs out from the caster to all who stand near, small glowing caps lighting along it. */
    private void mendZone(MagicMesh m, float t, float dur, float r) {
        float out = 1 - smooth((t - dur + 12) / 11);
        for (int i = 0, n = m.some(9, 6); i < n; i++) {
            float a = i * TAU / n + 0.35f, g = ease(t / 18), bend = 0.45f * (i % 2 == 0 ? 1 : -1);
            for (int o = 0; o < 2; o++) {
                for (int k = 0; k <= 10; k++) { float f = k / 10f * g, aa = a + bend * sin(f * PI), q = 0.8f + (r - 0.8f) * f; m.point(cos(aa) * q, 0.09f + 0.01f * o + 0.1f * Math.abs(sin(f * 17)), sin(aa) * q, (o == 0 ? 0.07f : 0.03f) * out * (1 - 0.5f * f), o == 0 ? TEAL_D : 0xFFF2FFF8); }
                m.ribbon(MOON, false, 0, 0.5f);
            }
            for (int k = 1; k < 5; k++) { float f = k / 5f, aa = a + bend * sin(f * PI), q = 0.8f + (r - 0.8f) * f; if (g < f) break; float s = 0.22f * out * pop((g - f) * 5), c = cos(aa), d = sin(aa);      // a cross stitch
                for (int e = -1; e < 2; e += 2) { m.point(c * (q - s) - d * s * e, 0.14f, d * (q - s) + c * s * e, 0.05f, TEAL); m.point(c * (q + s) + d * s * e, 0.14f, d * (q + s) - c * s * e, 0.05f, 0xFFF2FFF8); m.ribbon(MOON, false, 0, 0.5f); } }
            float f = i % 2 == 0 ? 1 : 0.6f, aa = a + bend * sin(f * PI), q = 0.8f + (r - 0.8f) * f, s = pop((t - 6 - 9 * f) / 7) * out;
            put(m, GLOW, cos(aa) * q, 0, sin(aa) * q, (i % 2 == 0 ? 1.25f : 0.85f) * s / GLOW_H, i, 0); glow(m, cos(aa) * q, 0.9f * s, sin(aa) * q, 0.9f, TEAL, 0.35f * s);
        }
        wave(m, 0, 0.06f, 0, r, t / 22, TEAL, 0.9f); wave(m, 0, 0.07f, 0, r, (t - 12) / 22, 0xFFD8FFEA, 0.7f);
        motes(m, 0, 0.1f, 0, r * 0.85f, 2.0f, 0.075f, 30, 13, t, smooth(t / 8) * out, TEAL_D, 0xFFCFFFE8);
    }

    /** Spore Cloud: a great grey-brown bank of spores that boils and turns, dark grains in it and the magicules it drinks rising out. */
    /** The field of Spore Cloud: three tall morels pouring spores out of their pitted caps, a wall of billows rolling round the rim, a low dark floor. */
    private void cloudZone(MagicMesh m, float t, float dur, float r) {
        float on = smooth(t / 8) * (1 - smooth((t - dur + 20) / 19)), grow = 0.35f + 0.65f * ease(t / 16);
        band(m, 0, 0.04f, 0, 0, r * grow, alpha(0xFF241A0E, 0.7f * on), alpha(0xFF3A2C18, 0.45f * on)); band(m, 0, 0.05f, 0, r * grow * 0.9f, r * grow, alpha(0xFF8C7A50, 0), alpha(0xFFE0C888, 0.95f * on));
        for (int i = 0, n = m.some(14, 9); i < n; i++) {                                     // the rolling wall at the rim: it turns over on itself
            float a = i * TAU / n + t * 0.012f, roll = t * 0.14f + i * 1.7f, q = r * grow * 0.88f + 0.3f * cos(roll), y = 0.7f + 0.35f * sin(roll) + (i % 2) * 0.35f;
            puff(m, cos(a) * q, y, sin(a) * q, r * (0.23f + 0.05f * rnd(i, 2)) * grow, 0xFF352814, i % 2 == 0 ? 0xFFD8C69A : 0xFFA89066, 0.95f * on, i, t);
        }
        for (int i = 0, n = m.some(9, 6); i < n; i++) { float a = i * 2.39996f - t * 0.015f, q = r * grow * 0.55f * (float) Math.sqrt((i + 0.4f) / n); puff(m, cos(a) * q, 0.7f + 2.0f * rnd(i, 1), sin(a) * q, r * 0.22f * grow, 0xFF241C10, 0xFF8C7652, 0.7f * on, i + 30, t); }
        float sink = 1 - smooth((t - dur + 16) / 15);
        for (int k = 0; k < 3; k++) {                                                          // the three that breathe it out
            float a = k * TAU / 3 + 0.5f, q = r * 0.5f, x = cos(a) * q, z = sin(a) * q, high = (k == 0 ? 4.4f : 3.2f) * pop((t - k * 3) / 10) * sink;
            if (high <= 0.1f) continue;
            float beat = frac((t + k * 7) / 20f), squash = 1 + 0.1f * sin(PI * clamp(beat * 4));
            put(m, MOREL, x, 0, z, high * squash / MOREL_H, a, 0.1f);
            for (int i = 0; i < 2; i++) { float f = frac((t + k * 7) / 24f + i * 0.5f); puff(m, x + cos(a + i * 2) * 1.2f * f, high * (1 - 0.15f * f) + 0.3f + 1.0f * f, z + sin(a + i * 2) * 1.2f * f, 0.45f + 0.9f * f, 0xFF4A3820, 0xFFF0E0B0, on * (1 - f * f), i + k * 2 + 50, t); }
            for (int i = 0, n = m.some(12, 6); i < n; i++) {                                  // spores raining from the gills
                float b = i * TAU / n + k, f = frac(t / 18f + rnd(i, k + 4)), rr = high * (0.22f + 0.3f * f);
                cube(m, x + cos(b) * rr, high * 0.72f * (1 - f) + 0.15f, z + sin(b) * rr, (0.11f + 0.06f * rnd(i, 3)) * on * sin(PI * clamp(0.1f + 0.85f * f)), b + t * 0.1f, i % 3 == 0 ? GOLD_D : 0xFF201810, i % 3 == 0 ? GOLD : 0xFFC0A878);
            }
        }
        for (int i = 0, n = m.some(34, 14); i < n; i++) { float a = i * 2.4f + t * 0.03f * (0.5f + rnd(i, 3)), q = r * grow * (0.3f + 0.8f * (float) Math.sqrt(rnd(i, 4))), y = 0.25f + 3.2f * frac(rnd(i, 5) + t * 0.006f);
            cube(m, cos(a) * q, y, sin(a) * q, (0.09f + 0.08f * rnd(i, 6)) * on, a * 2, i % 6 == 0 ? GOLD_D : 0xFF201810, i % 6 == 0 ? GOLD : i % 2 == 0 ? 0xFF9A8458 : 0xFF4C3E28); }
        for (int i = 0, n = m.some(10, 4); i < n; i++) { float f = frac(t / 20f + i * 0.13f), a = i * 2.4f, q = r * 0.75f * (1 - 0.6f * f); m.streak(SPARK, true, cos(a) * q, 1.2f + 2.8f * f, sin(a) * q, 0, 0.55f * sin(PI * f), 0, 0.09f, alpha(0xFF8A6AE0, 0), alpha(0xFFB8A0FF, on * sin(PI * f))); }
    }

    /** Before the giant rises: the ground heaves in a dome, cracks glow and threads run in from all round. */
    private void heaveZone(MagicMesh m, float t, float dur, float r) {
        float g = clamp(t / dur), on = smooth(t / 5);
        for (int i = 0, n = m.some(14, 9); i < n; i++) { float a = i * TAU / n + 0.2f; thread(m, cos(a) * r * 1.15f, sin(a) * r * 1.15f, cos(a) * 0.5f, sin(a) * 0.5f, 0.05f, smooth(t / 14 - 0.015f * i), 0.09f * on, 0.9f, 121 + i, MYC_D, MYC); }
        wave(m, 0, 0.06f, 0, r, frac(t / 11f), GOLD, 0.6f * on); band(m, 0, 0.04f, 0, 0, r * 0.85f, alpha(0xFFFFC840, 0.55f * g), alpha(0xFF3E2816, 0.5f * on));
        profile(); float h = 1.15f * ease(g) * (1 + 0.06f * sin(t * 2.3f)); turn(0, 1.7f * on, DIRT_D, DIRT); turn(h * 0.55f, 1.35f * on, DIRT_D, DIRT); turn(h * 0.9f, 0.75f * on, DIRT_D, DIRT); turn(h, 0.05f, 0xFF5A8A30, 0xFF8AC24A); lathe(m, 0, 0, 0, 0, 1, 0, 8, 0.2f, 1);
        for (int i = 0, n = m.some(26, 12); i < n; i++) { float a = i * 2.39996f, q = r * (0.25f + 0.7f * rnd(i, 1)) * (1 - 0.3f * g), lift = Math.max(0, sin(t * (0.7f + rnd(i, 2)) + i)) * 0.55f * g, s = (0.14f + 0.18f * rnd(i, 3)) * on;
            cube(m, cos(a) * q, s * 0.6f + lift, sin(a) * q, s, a + lift, DIRT_D, i % 3 == 0 ? 0xFF6CA83C : DIRT); }
        if (g > 0.55f) { float k = smooth((g - 0.55f) / 0.45f), s = 6.6f / GIANT_H; rise(m, GIANT, 0, h * 0.4f, 0, s, yawTo(m, 0, 0), 0, 6.6f - 1.5f * k); }
        motes(m, 0, 0.2f, 0, r * 0.8f, 2.6f, 0.09f, 24, 17, t * 1.6f, on, GOLD_D, GOLD);
    }

    /** The giant king oyster: bursts up, plants his legs, and every second brings both arms down on everything round him. */
    private void giantZone(MagicMesh m, float t, float dur, float r) {
        float up = pop(t / 9), out = smooth((t - dur + 12) / 11), s = 6.6f / GIANT_H, sink = 6.6f * (Math.max(0, 1 - up) * 0.75f + out), over = Math.max(0, up - 1);
        float u = frac((t - 6) / 20f) * 20, raise = t < 6 - 8 ? 0 : u > 11 ? 1.25f * smooth((u - 11) / 7) : u < 2 ? mix(1.25f, -0.62f, u / 2) : -0.62f * (1 - smooth((u - 5) / 6));
        if (t < 6) raise = 1.25f * smooth(t / 4.5f);
        float yaw = yawTo(m, 0, 0), lean = raise < 0 ? -raise * 0.2f : -raise * 0.06f;
        PaintFigure.rest();
        PaintFigure.bend(1, 0, 0, raise); PaintFigure.bend(2, 0, 0, raise * 0.35f); PaintFigure.bend(4, 0, 0, -raise); PaintFigure.bend(5, 0, 0, -raise * 0.35f);
        GIANT.draw(m, 0, -sink + over, 0, s, yaw, lean, sink - over - 0.02f, 99, 0.04f, 0xFFFFFFFF);
        clods(m, 0, 0, 0, 3.4f, 2.4f, 0.3f, t / 16, 22, 3);
        float hit = t >= 6 ? clamp(u / 9) : 0;
        if (t >= 6 && u < 9 && out <= 0) {                                                                              // what his fists strike: a ring out to the edge of the blow, earth and dust where they land
            wave(m, 0, 0.09f, 0, r * 1.05f, hit, 0xFFF0D890, 1);
            for (int side = -1; side <= 1; side += 2) { float fx = cos(yaw) * side * 3.9f, fz = -sin(yaw) * side * 3.9f; clods(m, fx, 0, fz, 1.5f, 1.3f, 0.2f, hit, 9, side + 7);
                for (int i = 0; i < 4; i++) { float a = i * TAU / 4 + side; puff(m, fx + cos(a) * hit * 1.3f, 0.4f, fz + sin(a) * hit * 1.3f, 0.45f + 0.65f * hit, 0xFF8A6C44, 0xFFF4E4BC, 1 - hit, i + side * 5, t); } }
        }
        band(m, 0, 0.04f, 0, 0, r * 0.75f * up, alpha(0xFF3E2816, 0.5f * (1 - out)), alpha(0xFF3E2816, 0)); band(m, 0, 0.05f, 0, r * 0.95f, r, alpha(GOLD, 0), alpha(GOLD, 0.65f * (1 - out)));
        for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = i * TAU / n + 0.3f, q = r * (i % 2 == 0 ? 0.92f : 0.68f); put(m, i % 3 == 0 ? RED : i % 3 == 1 ? BROWN : TAN, cos(a) * q, 0, sin(a) * q, (0.6f + 0.7f * rnd(i, 1)) * pop((t - 4 - i) / 7) * (1 - out) / RED_H, -a, 0); }
        motes(m, 0, 0.5f, 0, r * 0.7f, 6.5f, 0.12f, 30, 19, t, smooth(t / 8) * (1 - out), GOLD_D, GOLD);
    }

    /** Mycelium Bloom: a whole forest of caps wakes round the caster, joined by glowing threads; every second its light runs out through them. */
    private void bloomZone(MagicMesh m, float t, float dur, float r) {
        float out = smooth((t - dur + 22) / 21), on = smooth(t / 14) * (1 - out);
        band(m, 0, 0.03f, 0, 1.4f, r, alpha(0xFF2E2038, 0.35f * on), alpha(0xFF2E2038, 0.2f * on)); band(m, 0, 0.05f, 0, r * 0.96f, r, alpha(TEAL, 0), alpha(TEAL, 0.8f * on));
        for (int i = 0, n = m.some(14, 9); i < n; i++) { float a = i * TAU / n + 0.1f; thread(m, cos(a) * 1.1f, sin(a) * 1.1f, cos(a + 0.2f) * r, sin(a + 0.2f) * r, 0.06f, smooth(t / 30 - 0.02f * i) * (1 - out), 0.048f, 1.8f, 131 + i, i % 3 == 0 ? TEAL_D : MYC_D, i % 3 == 0 ? 0xFFD8FFEA : MYC); }
        for (int i = 0, n = m.some(15, 11); i < n; i++) {
            float a = i * 2.39996f + 0.4f, f = (float) Math.sqrt((i + 0.5f) / n), q = 3.6f + (r * 0.95f - 3.6f) * f, x = cos(a) * q, z = sin(a) * q, h = (0.8f + 2.3f * f * (0.45f + 0.55f * rnd(i, 1)));
            float g = (t - 2 - 22 * f) / 9, up = g <= 0 ? 0 : pop(g) * (1 - out), br = 1 + 0.035f * sin(t * 0.12f + i);
            if (up <= 0.01f) continue;
            int kind = i % 5;
            PaintFigure fig = kind == 0 ? RED : kind == 1 ? GLOW : kind == 2 ? BROWN : kind == 3 ? TAN : RED;
            float units = kind == 1 ? GLOW_H : kind == 2 ? BROWN_H * 1.15f : kind == 3 ? TAN_H : RED_H;
            put(m, fig, x, 0, z, h * up * br / units, (float) Math.atan2(-x, -z), 0.04f * sin(t * 0.07f + i * 2));
            if (kind == 1) glow(m, x, h * 0.75f * up, z, h * 0.55f, TEAL, 0.3f * on);
            if (i % 3 == 0) put(m, BROWN, x + cos(a * 3) * 0.9f, 0, z + sin(a * 3) * 0.9f, 0.65f * up / BROWN_H, a * 2, 0);
        }
        for (int i = 0, n = m.some(7, 5); i < n; i++) { float a = i * TAU / n + 0.55f; put(m, GLOW, cos(a) * 2.7f, 0, sin(a) * 2.7f, 0.4f * pop((t - 3 - i) / 8) * (1 - out) / GLOW_H, a, 0); }
        if (t > 20) wave(m, 0, 0.1f, 0, r, frac(t / 20f), 0xFFB8FFE0, 0.85f * on);
        motes(m, 0, 0.2f, 0, r * 0.95f, 4.6f, 0.07f, 40, 23, t * 0.55f, on, GOLD_D, GOLD);
        motes(m, 0, 0.2f, 0, r * 0.7f, 3.0f, 0.06f, 16, 29, t * 0.55f, on, TEAL_D, 0xFFCFFFE8);
    }

    /** Deathcap Garden: a rot of olive deathcaps on poisoned black earth; each second they breathe a green-violet gas with skulls in it. */
    private void gardenZone(MagicMesh m, float t, float dur, float r) {
        float out = smooth((t - dur + 11) / 10), on = smooth(t / 6) * (1 - out);
        band(m, 0, 0.03f, 0, 0, r, alpha(0xFF160E1E, 0.72f * on), alpha(0xFF2A1836, 0.5f * on)); band(m, 0, 0.05f, 0, r * 0.93f, r, alpha(VENOM, 0), alpha(VENOM, 0.8f * on));
        for (int i = 0, n = m.some(11, 7); i < n; i++) { float a = i * TAU / n; thread(m, cos(a) * 0.3f, sin(a) * 0.3f, cos(a + 0.35f) * r * 0.95f, sin(a + 0.35f) * r * 0.95f, 0.06f, smooth(t / 12) * (1 - out), 0.07f, 1.1f, 141 + i, 0xFF46205A, i % 2 == 0 ? VENOM : VIOLET); }
        float beat = frac(t / 20f), swell = 1 + 0.1f * sin(PI * clamp(beat * 3));
        for (int i = 0, n = m.some(12, 9); i < n; i++) {
            float a = i * 2.39996f, f = (float) Math.sqrt((i + 0.5f) / n), q = r * 0.93f * f, x = cos(a) * q, z = sin(a) * q, h = i < 2 ? 2.6f - 0.4f * i : 0.8f + 1.1f * rnd(i, 1), up = pop((t - 6 * f - 1) / 6) * (1 - out);
            put(m, DEATH, x, 0, z, h * up * swell / DEATH_H, a * 3, 0.1f * (rnd(i, 2) - 0.5f));
            if (i % 3 == 1) put(m, DEATH, x + 0.5f * cos(a * 5), 0, z + 0.5f * sin(a * 5), 0.55f * up / DEATH_H, a, 0.18f);
        }
        for (int i = 0, n = m.some(14, 8); i < n; i++) { float a = i * 2.39996f + 1.3f, q = r * (float) Math.sqrt((i + 0.5f) / n) * 0.9f, f = frac(beat + 0.1f * rnd(i, 3));
            puff(m, cos(a) * q, 0.6f + 2.0f * f, sin(a) * q, 0.35f + 0.75f * f, i % 2 == 0 ? 0xFF2E4A10 : 0xFF2C1040, i % 2 == 0 ? 0xFFC2E85A : 0xFFB07AD0, 0.8f * on * sin(PI * Math.min(1, f * 1.15f)) * smooth((t - 6) / 6), i, t); }
        for (int i = 0; i < 4; i++) { float f = frac(t / 20f + 0.07f * i), a = i * TAU / 4 + 0.6f + 1.9f * (int) (t / 20), q = r * (0.25f + 0.55f * rnd(i, 4 + (int) (t / 20))), x = cos(a) * q, z = sin(a) * q, s = 0.085f * sin(PI * f) * on;
            put(m, SKULL, x, 1.6f + 2.0f * f, z, s, yawTo(m, x, z), 0); }
        motes(m, 0, 0.1f, 0, r * 0.95f, 2.2f, 0.08f, 26, 31, t, on, 0xFF3A5A10, VENOM);
    }

    // ------------------------------------------------------------------ bursts (0 = the middle of a body, the ground about one block lower)
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        float e = clamp(t / dur);
        switch (spell) {
            case 0 -> strikeBurst(m, t, e, p);
            case 1 -> splitBurst(m, t, e, p);
            case 3 -> { if (p < 0.85f) stickBurst(m, t, e); else if (p < 1.1f) sproutBurst(m, t, e); else crushBurst(m, t, e); }
            case 4 -> arriveBurst(m, t, e);
            case 5 -> talkBurst(m, t, dur, e);
            case 6 -> coatBurst(m, t, e);
            case 7 -> wallBurst(m, t, e);
            case 8 -> mendBurst(m, t, e);
            case 9 -> cloudBurst(m, t, e);
            case 10 -> { if (dur > 26) eruptBurst(m, t, e); else slamBurst(m, t, e); }
            case 11 -> { if (dur > 30) wakeBurst(m, t, e); else pulseBurst(m, t, e); }
            case 12 -> { if (dur < 15) launchBurst(m, t, e); else landBurst(m, t, e); }
            case 13 -> poofBurst(m, t, e, p);
            default -> { return false; }
        }
        return true;
    }

    /** The husk shatters on skin: spikes and shards fly, a yellow-olive splat of threads, and small caps sprout from where it struck. */
    private void strikeBurst(MagicMesh m, float t, float e, float p) {
        p *= 1.65f; float o = ease(e * 2.2f), fade = 1 - smooth((e - 0.6f) / 0.4f);
        put(m, RED, 0, 0.6f + 0.9f * pop(t / 5), 0, 3.0f * pop(t / 6) * fade / RED_H, yawTo(m, 0, 0), 0.15f);
        for (int i = 0, n = m.some(14, 8); i < n; i++) { float dx = way(i, n, 0), dy = way(i, n, 1), dz = way(i, n, 2), d = p * (0.3f + 1.7f * o);
            cube(m, dx * d, dy * d - 1.1f * e * e, dz * d, 0.2f * p * (1 - e), i + t, 0xFF2A170A, i % 3 == 0 ? 0xFFE88A26 : 0xFF8C5E30); }
        for (int i = 0, n = m.some(11, 7); i < n; i++) {
            float dx = way(i, n, 0), dy = way(i, n, 1), dz = way(i, n, 2), d = p * (1.0f + 0.9f * rnd(i, 1)) * o, half = 0.19f * p * fade;
            m.point(0, 0, 0, half * 1.6f, OLIVE_D); m.point(dx * d * 0.6f, dy * d * 0.6f, dz * d * 0.6f, half, OLIVE); m.point(dx * d, dy * d - 0.3f * e, dz * d, half * 0.35f, 0xFFF2E870); m.ribbon(MOON, false, 0, 0.5f);
            cube(m, dx * d, dy * d - 0.3f * e, dz * d, 0.13f * p * fade * (i % 2 == 0 ? 1 : 0.6f), i, OLIVE_D, 0xFFF2E870);
        }
        for (int i = 0; i < 5; i++) { float a = i * TAU / 5 + 0.4f, g = pop((t - 2 - i) / 5) * fade;
            put(m, i % 2 == 0 ? BROWN : RED, cos(a) * 0.55f * p, 0.15f + 0.45f * sin(i * 2.1f), sin(a) * 0.55f * p, (0.8f + 0.3f * (i % 2)) * p * g / RED_H, a, 0.55f); }
        if (e < 0.7f) for (int i = 0; i < 6; i++) { float a = i * TAU / 6; puff(m, cos(a) * p * 1.3f * o, 0.2f * sin(i), sin(a) * p * 1.3f * o, p * (0.3f + 0.5f * e), OLIVE_D, 0xFFF0E47A, 0.85f * (1 - e / 0.7f), i, t); }
        if (e < 0.35f) glow(m, 0, 0, 0, 1.6f * p * (0.4f + o), 0xFFE8C840, 0.7f * (1 - e / 0.35f));
    }

    /** The puffball splits: its skin peels open in six flaps and the spores shoot up and roll out to the edge of the cloud. */
    private void splitBurst(MagicMesh m, float t, float e, float p) {
        float open = ease(t / 6), fade = 1 - smooth((e - 0.72f) / 0.28f), s = 3.0f * p / 13 * (0.6f + 0.4f * pop(t / 5)) * fade, fold = mix(1.45f, -0.08f, open);
        for (int i = 0; i < 6; i++) put(m, FLAP, 0, -0.75f, 0, s, i * TAU / 6, -fold);
        clods(m, 0, -0.9f, 0, 2.2f, 1.2f, 0.16f, e * 1.6f, 9, 5);
        for (int i = 0, n = m.some(12, 7); i < n; i++) { float a = i * TAU / n, d = p * (0.3f + 2.3f * ease(e * 1.7f)) * (0.85f + 0.3f * rnd(i, 1)); puff(m, cos(a) * d, -0.45f + 0.35f * rnd(i, 2), sin(a) * d, p * (0.45f + 0.45f * e), 0xFF6A661E, 0xFFF0E46E, 0.95f * fade, i, t); }
        for (int i = 0, n = m.some(10, 6); i < n; i++) { float f = clamp(e * 2.2f - i * 0.07f), head = i > n / 2 ? 1 : 0.25f; puff(m, (0.3f + head) * sin(i * 2.4f) * p, -0.4f + p * 4.6f * ease(f) * (0.3f + 0.7f * i / n), (0.3f + head) * cos(i * 2.4f) * p, p * (0.75f + 0.8f * f), OLIVE_D, i % 2 == 0 ? 0xFFFFF4A0 : 0xFFC8BC3C, fade * smooth(f * 8), i + 30, t); }
        for (int i = 0, n = m.some(34, 14); i < n; i++) { float a = i * 2.39996f, u = rnd(i, 3), d = p * (0.3f + 2.2f * ease(e * 2) * (1 - 0.6f * u)), y = -0.6f + p * 4.8f * u * ease(e * 2.2f) - 1.6f * e * e;
            cube(m, cos(a) * d, y, sin(a) * d, 0.11f * p * fade, a + t * 0.2f, GOLD_D, i % 3 == 0 ? OLIVE : GOLD); }
        wave(m, 0, -0.9f, 0, 2.8f * p, e * 1.5f, GOLD, 0.9f);
        if (e < 0.3f) glow(m, 0, 0.3f, 0, 2.2f * p, GOLD, 0.7f * (1 - e / 0.3f));
    }

    /** Heavy spores strike and stick: dark grains fall in on the body from all round and a first black sprout shows. */
    private void stickBurst(MagicMesh m, float t, float e) {
        float in = ease(e * 2), fade = 1 - smooth((e - 0.7f) / 0.3f);
        for (int i = 0, n = m.some(26, 12); i < n; i++) { float dx = way(i, n, 0), dy = way(i, n, 1), dz = way(i, n, 2), d = mix(2.6f, 0.6f, in);
            cube(m, dx * d, dy * d * 1.0f, dz * d, 0.19f * fade * smooth(t / 3), i + t * 0.1f, PLUM_D, i % 4 == 0 ? 0xFFA882BC : PLUM); }
        for (int i = 0; i < 4; i++) { float a = i * TAU / 4 + 0.5f; puff(m, cos(a) * (2.0f - 1.2f * in), 0.3f * sin(i * 2), sin(a) * (2.0f - 1.2f * in), 0.8f, PLUM_D, PLUM, 0.8f * fade, i, t); }
        put(m, HEAVY, 0, 0.95f, 0, 1.5f * pop((t - 6) / 6) * fade / HEAVY_H, yawTo(m, 0, 0), 0);
        band(m, 0, -0.9f, 0, 0.6f, 2.4f - 0.6f * in, alpha(PLUM_D, 0), alpha(PLUM, 0.8f * fade));
    }

    /** The mushroom takes root: purple-dark mycelium winds up the body from the ground. */
    private void sproutBurst(MagicMesh m, float t, float e) {
        float g = ease(e * 1.8f), fade = 1 - smooth((e - 0.65f) / 0.35f);
        for (int k = 0, n = m.some(4, 3); k < n; k++) for (int o = 0; o < 2; o++) {
            for (int i = 0; i <= 10; i++) { float f = i / 10f * g, a = k * TAU / n + f * 4.4f + t * 0.03f, q = mix(2.1f, 0.6f, smooth(f * 1.6f)); m.point(cos(a) * q, -0.98f + 3.1f * f, sin(a) * q, (o == 0 ? 0.19f : 0.07f) * fade * (1 - 0.6f * f), o == 0 ? PLUM_D : 0xFFC8A8DC); }
            m.ribbon(MOON, false, 0, 0.5f);
        }
        for (int i = 0, n = m.some(6, 4); i < n; i++) { float a = i * TAU / n; put(m, HEAVY, cos(a) * 1.7f, -1, sin(a) * 1.7f, (0.8f + 0.5f * (i % 2)) * pop((t - 2 - i) / 5) * fade / HEAVY_H, (float) Math.atan2(cos(a), sin(a)), 0); }
        for (int i = 0; i < 7; i++) { float a = i * TAU / 7; puff(m, cos(a) * 1.7f * g, -0.6f, sin(a) * 1.7f * g, 0.5f, PLUM_D, PLUM, 0.75f * (1 - e), i, t); }
        clods(m, 0, -1, 0, 1.8f, 0.8f, 0.15f, e, 10, 2);
    }

    /** The end of the pin: the giant weight drops, flattens on the target and the ground breaks under it. */
    private void crushBurst(MagicMesh m, float t, float e) {
        float fall = clamp(t / 5), hit = clamp((t - 5) / 13), y = mix(3.6f, -0.35f, fall * fall), s = 3.4f / HEAVY_H, squash = t > 5 ? sin(PI * Math.min(1, (t - 5) / 6f)) : 0;
        if (e < 0.8f) { float gone = 1 - smooth((e - 0.6f) / 0.2f); PaintFigure.rest(); HEAVY.draw(m, 0, y - squash * 0.45f, 0, s * gone * (1 + 0.14f * squash), yawTo(m, 0, 0), 0, -99, 99, 0.1f, 0xFFFFFFFF); }
        if (t < 5) for (int i = 0; i < 6; i++) { float a = i * TAU / 6; m.point(cos(a) * 1.4f, y + 3.4f, sin(a) * 1.4f, 0.02f, alpha(PLUM, 0)); m.point(cos(a) * 1.4f, y + 1.4f, sin(a) * 1.4f, 0.1f, 0xFF9A74B0); m.ribbon(MOON, false, 0, 0.5f); }
        wave(m, 0, -0.9f, 0, 3.2f, hit, 0xFFC0A0D8, 1); wave(m, 0, -0.89f, 0, 2.2f, hit * 1.4f, PLUM, 1);
        band(m, 0, -0.93f, 0, 0, 2.0f * ease(hit * 3), alpha(PLUM_D, 0.8f * (1 - e)), alpha(PLUM_D, 0));
        for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = i * TAU / n + 0.2f; thread(m, cos(a) * 0.4f, sin(a) * 0.4f, cos(a) * 2.7f, sin(a) * 2.7f, -0.92f, smooth(hit * 3), 0.11f * (1 - e * e), 0.7f, 151 + i, PLUM_D, 0xFF8E6AA4); }
        clods(m, 0, -1, 0, 2.7f, 1.6f, 0.24f, hit, 22, 8);
        for (int i = 0, n = m.some(9, 5); i < n; i++) { float a = i * TAU / n; if (hit > 0) puff(m, cos(a) * 2.3f * ease(hit), -0.55f, sin(a) * 2.3f * ease(hit), 0.45f + 0.55f * hit, PLUM_D, 0xFFB090C4, 0.9f * (1 - hit), i, t); }
    }

    /** He arrives: a skid of dust, a ring of spores and little caps that hop up. */
    private void arriveBurst(MagicMesh m, float t, float e) {
        float o = ease(e * 1.6f), fade = 1 - smooth((e - 0.65f) / 0.35f);
        wave(m, 0, -0.92f, 0, 3.2f, e * 1.3f, 0xFFF4E4BC, 1);
        for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = i * TAU / n; puff(m, cos(a) * 1.6f * o, -0.65f, sin(a) * 1.6f * o, 0.35f + 0.4f * e, 0xFF8A6C44, 0xFFF0DCB4, 0.85f * (1 - e), i, t); }
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + 0.5f, d = 0.6f + 1.7f * o, hop = 2.0f * sin(PI * clamp(e * 1.7f - i * 0.04f));
            put(m, i % 2 == 0 ? RED : BROWN, cos(a) * d, -1 + hop, sin(a) * d, (0.85f + 0.3f * (i % 3)) * pop(t / 4) * fade / RED_H, a, 0.5f * sin(t * 0.6f + i)); }
        motes(m, 0, -0.8f, 0, 1.7f, 2.4f, 0.1f, 18, 37, t * 2.5f, fade, GOLD_D, GOLD);
    }

    /** Talking Mr. Mushroom himself, hovering at the shoulder, jaw going, his words leaving him in square dots and rings. {@code +x} is ahead. */
    private void talkBurst(MagicMesh m, float t, float dur, float e) {
        float in = pop(t / 5), fade = 1 - smooth((t - dur + 6) / 5), x = 1.0f, z = 1.75f, y = -0.45f + 0.09f * sin(t * 0.28f), s = 1.75f * in * fade / TALK_H, yaw = (float) Math.atan2(m.eye(0) - x - 2, m.eye(2) - z);
        float chat = Math.max(0, sin(t * 1.05f)) * (frac(t / 17f) < 0.8f ? 1 : 0);
        PaintFigure.rest(); PaintFigure.bend(1, 0.65f * chat, 0, 0);
        TALK.draw(m, x, y, z, s, yaw, 0.06f * sin(t * 0.5f), -99, 99, 0.1f, 0xFFFFFFFF);
        float fx = sin(yaw), fz = cos(yaw);
        for (int k = 0; k < 3; k++) {                                                                                  // what he says: square dots over his cap, one after another
            float g = pop((frac(t / 17f) * 17 - 2 - 3 * k) / 3) * fade; if (g <= 0) continue;
            cube(m, x + fz * (k - 1) * 0.34f, y + 2.05f + 0.06f * sin(t * 0.4f + k), z - fx * (k - 1) * 0.34f, 0.11f * g, yaw, 0xFFC8B890, 0xFFFFFFFF);
        }
        for (int k = 0; k < 3; k++) { float f = frac(t / 11f + k / 3f); if (t < 2) break; m.ring(0, 0.14f + 0.75f * f, alpha(GOLD, 0)); m.ring(0, 0.24f + 0.82f * f, alpha(0xFFFFE890, (1 - f) * fade)); m.ring(0, 0.34f + 0.89f * f, alpha(GOLD, 0));
            m.turned(SOFT, false, x + fx * (0.5f + 1.3f * f), y + 0.55f, z + fz * (0.5f + 1.3f * f), fx, 0, fz, 20, 0, 0, 0.5f, 0.5f, 0, EVEN); }
        for (int i = 0, n = m.some(14, 7); i < n; i++) { float a = i * TAU / n; cube(m, x + cos(a) * (0.6f + 1.2f * ease(t / 6)), y + 0.7f + sin(a) * (0.6f + 1.2f * ease(t / 6)), z, 0.1f * (1 - clamp(t / 8)), a, GOLD_D, GOLD); }
        motes(m, x, y, z, 1.0f, 1.8f, 0.07f, 12, 41, t * 2, fade, GOLD_D, GOLD);
    }

    /** The coat closes: shelf fungi fly in from all round and clamp on. */
    private void coatBurst(MagicMesh m, float t, float e) {
        float in = ease(e * 2.4f), fade = 1 - smooth((e - 0.45f) / 0.25f);
        for (int i = 0, n = m.some(10, 7); i < n; i++) { float a = i * TAU / n + e * 2, q = mix(2.8f, 0.7f, in), y = -0.5f + 0.9f * rnd(i, 1) + 1.2f * (1 - in) * (rnd(i, 2) - 0.3f);
            put(m, SHELF, sin(a) * q, y, cos(a) * q, 0.07f * fade, a, 0.2f);
            m.streak(SPARK, true, sin(a) * q, y, cos(a) * q, sin(a) * (1 - in) * 1.3f, 0, cos(a) * (1 - in) * 1.3f, 0.12f, alpha(GOLD, 0.9f * (1 - in)), alpha(GOLD, 0)); }
        wave(m, 0, -0.9f, 0, 3.0f, (e - 0.3f) * 1.5f, OLIVE, 1);
        for (int i = 0, n = m.some(9, 5); i < n; i++) { float a = i * TAU / n + 0.4f, g = clamp((e - 0.35f) * 1.7f); if (g > 0) puff(m, cos(a) * (0.7f + 1.6f * g), -0.55f, sin(a) * (0.7f + 1.6f * g), 0.3f + 0.35f * g, OLIVE_D, 0xFFF0E47A, 0.85f * (1 - g), i, t); }
    }

    /** The wall breaks out of the ground: earth and grass thrown along the whole row. {@code +x} is ahead. */
    private void wallBurst(MagicMesh m, float t, float e) {
        for (int k = -2; k <= 2; k++) {
            clods(m, 0.6f, -1, k * 1.2f, 1.9f, 2.4f, 0.16f, e * 1.1f - 0.03f * (k + 2), 9, k + 3);
            if (e < 0.8f) puff(m, 0.9f, -0.5f + e, k * 1.2f, 0.6f + 0.9f * e, 0xFF8A6C44, 0xFFF0DCB4, 0.9f * (1 - e / 0.8f), k + 9, t);
        }
        wave(m, 0, -0.9f, 0, 3.6f, e * 1.4f, 0xFFF4E4BC, 0.9f);
    }

    /** Stitched up: threads wind round the body from the feet, green crosses rise and dark poison is drawn out of it. */
    private void mendBurst(MagicMesh m, float t, float e) {
        float g = ease(e * 1.7f), fade = 1 - smooth((e - 0.7f) / 0.3f);
        for (int k = 0; k < 3; k++) for (int o = 0; o < 2; o++) {
            for (int i = 0; i <= 12; i++) { float f = i / 12f * g, a = k * TAU / 3 + f * 5.2f + t * 0.08f, q = 0.95f - 0.25f * sin(PI * f); m.point(cos(a) * q, -0.95f + 2.2f * f, sin(a) * q, (o == 0 ? 0.11f : 0.045f) * fade, o == 0 ? TEAL_D : 0xFFF2FFF8); }
            m.ribbon(MOON, false, 0, 0.5f);
        }
        for (int i = 0, n = m.some(6, 4); i < n; i++) {                                                                  // the crosses
            float a = i * TAU / n + 0.3f, f = clamp(e * 1.5f - 0.07f * i), x = cos(a) * 1.25f, z = sin(a) * 1.25f, y = 0.1f + 2.2f * f, s = 0.3f * sin(PI * f); if (s <= 0.02f) continue;
            float cx = cos(yawTo(m, x, z)), cz = -sin(yawTo(m, x, z));
            box(m, x, y, z, cx * s, 0, cz * s, 0, s * 0.34f, 0, -cz * s * 0.3f, 0, cx * s * 0.3f, 0xFF1E8A3A, 0xFF8CFF9A, 1); box(m, x, y, z, cx * s * 0.34f, 0, cz * s * 0.34f, 0, s, 0, -cz * s * 0.3f, 0, cx * s * 0.3f, 0xFF1E8A3A, 0xFF8CFF9A, 1);
        }
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float a = i * 2.4f, f = clamp(e * 1.6f - 0.04f * i), q = 0.3f + 1.4f * ease(f); if (f > 0 && f < 1) cube(m, cos(a) * q, 0.2f * sin(i) - 1.1f * f * f, sin(a) * q, 0.12f * (1 - f), a + t * 0.3f, 0xFF24082C, VIOLET); }
        for (int i = 0; i < 5; i++) { float a = i * TAU / 5; put(m, GLOW, cos(a) * 1.6f, -1, sin(a) * 1.6f, 0.75f * pop((t - i) / 5) * fade / GLOW_H, a, 0); }
        wave(m, 0, -0.9f, 0, 2.2f, e * 1.4f, TEAL, 1);
        glow(m, 0, 0, 0, 1.6f, TEAL, 0.3f * sin(PI * e));
    }

    /** The cloud heaves: a ring of spore puffs rolls out from its middle and a column goes up. */
    private void cloudBurst(MagicMesh m, float t, float e) {
        float o = ease(e * 1.4f), fade = 1 - smooth((e - 0.6f) / 0.4f);
        for (int i = 0, n = m.some(14, 8); i < n; i++) { float a = i * TAU / n; puff(m, cos(a) * 4.2f * o, -0.2f + 0.3f * sin(i * 2), sin(a) * 4.2f * o, 0.75f + 0.65f * e, 0xFF3A2C18, 0xFFD8C498, 0.95f * fade, i, t); }
        for (int i = 0, n = m.some(10, 6); i < n; i++) { float f = clamp(e * 1.8f - 0.06f * i); if (f > 0) puff(m, 0.5f * sin(i * 2.4f) * (1 + f), -0.6f + 5.0f * ease(f) * (0.35f + 0.65f * i / n), 0.5f * cos(i * 2.4f) * (1 + f), 0.7f + 1.0f * f, 0xFF352814, 0xFFE0CC9C, fade, i + 20, t); }
        for (int i = 0, n = m.some(36, 14); i < n; i++) { float a = i * 2.39996f, d = (0.5f + 3.8f * rnd(i, 1)) * o; cube(m, cos(a) * d, -0.8f + 4.6f * rnd(i, 2) * sin(PI * e), sin(a) * d, 0.15f * fade, a + t * 0.2f, 0xFF201810, i % 5 == 0 ? GOLD : 0xFF9A8458); }
        wave(m, 0, -0.9f, 0, 4.6f, e * 1.3f, 0xFFE0C888, 1);
    }

    /** The giant tears out of the ground: a crown of earth, a ring to the edge of the blow and spores flung high. */
    private void eruptBurst(MagicMesh m, float t, float e) {
        clods(m, 0, -1, 0, 5.2f, 3.8f, 0.27f, e * 1.05f, 34, 4); clods(m, 0, -1, 0, 2.6f, 5.6f, 0.2f, e * 1.2f, 16, 11);
        wave(m, 0, -0.9f, 0, 5.0f, e * 1.3f, 0xFFFFE8A0, 1); wave(m, 0, -0.88f, 0, 3.5f, e * 1.8f - 0.2f, GOLD, 1);
        for (int i = 0, n = m.some(14, 8); i < n; i++) { float a = i * TAU / n + 0.2f, d = 1.6f + 3.0f * ease(e * 1.5f); if (e < 0.85f) puff(m, cos(a) * d, -0.45f + 0.8f * e, sin(a) * d, 0.55f + 0.9f * e, 0xFF8A6C44, 0xFFF4E4BC, 0.95f * (1 - e / 0.85f), i, t); }
        for (int i = 0, n = m.some(12, 7); i < n; i++) { float a = i * TAU / n + 0.5f, f = clamp(e * 2.4f); m.streak(SPARK, true, cos(a) * 3.1f, -0.9f, sin(a) * 3.1f, cos(a) * 0.5f, 4.5f * ease(f), sin(a) * 0.5f, 0.22f * (1 - e), alpha(GOLD, 0), alpha(GOLD, 1 - e)); }
        for (int i = 0, n = m.some(9, 5); i < n; i++) { float f = clamp(e * 2 - 0.09f * i); if (f > 0) puff(m, 0.9f * sin(i * 2.4f), -0.5f + 6.0f * ease(f), 0.9f * cos(i * 2.4f), 0.8f + 0.9f * f, OLIVE_D, 0xFFF4EA8C, 1 - smooth((e - 0.5f) * 2), i + 40, t); }
        motes(m, 0, -0.5f, 0, 4.2f, 6.0f, 0.15f, 28, 43, t * 2.2f, 1 - smooth((e - 0.6f) / 0.4f), GOLD_D, GOLD);
    }

    /** One blow of his arms: the shock that runs out to four and a half blocks, with poison on it. */
    private void slamBurst(MagicMesh m, float t, float e) {
        wave(m, 0, -0.86f, 0, 4.8f, e, VENOM, 0.85f);
        for (int i = 0, n = m.some(12, 7); i < n; i++) { float a = i * TAU / n + 0.4f, d = 1.4f + 3.1f * ease(e); puff(m, cos(a) * d, -0.55f, sin(a) * d, 0.6f + 0.7f * e, 0xFF5E5A1C, 0xFFE8E06A, 0.95f * (1 - e), i, t); }
        clods(m, 0, -1, 0, 4.2f, 1.6f, 0.13f, e, 24, 6);
    }

    /** The forest floor wakes: a ring of light runs out over the whole ground and spears of spores go up in a circle. */
    private void wakeBurst(MagicMesh m, float t, float e) {
        float fade = 1 - smooth((e - 0.6f) / 0.4f);
        wave(m, 0, -0.85f, 0, 9.0f, e * 1.15f, 0xFFB8FFE0, 1); wave(m, 0, -0.83f, 0, 7.0f, e * 1.4f - 0.2f, GOLD, 1);
        for (int i = 0, n = m.some(16, 9); i < n; i++) { float a = i * TAU / n, d = 3.6f + (i % 2) * 1.6f, f = clamp(e * 2.6f - 0.04f * i); if (f <= 0) continue;
            float x = cos(a) * d, z = sin(a) * d; m.streak(SPARK, true, x, -1, z, 0, 4.6f * ease(f), 0, 0.3f * fade, alpha(i % 2 == 0 ? TEAL : GOLD, 0.2f), alpha(i % 2 == 0 ? TEAL : GOLD, fade));
            puff(m, x, -0.5f + 3.6f * f, z, 0.4f + 0.5f * f, GOLD_D, 0xFFFFF4A0, fade * (1 - f * 0.5f), i, t); }
        clods(m, 0, -1, 0, 6.0f, 1.3f, 0.17f, e * 1.3f, 22, 12);
        motes(m, 0, -0.8f, 0, 6.5f, 4.5f, 0.08f, 30, 47, t * 2, fade, GOLD_D, GOLD);
    }

    /** One breath of the forest: a soft ripple and a lift of spores, low so the eyes stay free. */
    private void pulseBurst(MagicMesh m, float t, float e) {
        float fade = 1 - smooth((e - 0.6f) / 0.4f);
        wave(m, 0, -0.86f, 0, 6.0f, e, GOLD, 0.8f);
        for (int i = 0, n = m.some(24, 10); i < n; i++) { float a = i * 2.39996f, d = 2.0f + 4.0f * rnd(i, 1); cube(m, cos(a) * d, -0.9f + 2.6f * e * (0.5f + rnd(i, 2)), sin(a) * d, 0.075f * sin(PI * e) * fade, a + t * 0.2f, GOLD_D, i % 3 == 0 ? TEAL : GOLD); }
    }

    /** A giant cap bursts up under the feet and springs: rings jump off it and spores blow out below. */
    private void launchBurst(MagicMesh m, float t, float e) {
        float up = pop(t / 3), spring = 0.55f * sin(t * 1.15f) * (1 - e), s = 4.2f / 19 * (0.55f + 0.45f * up) * (1 - smooth((e - 0.75f) / 0.25f)), top = -1 + 0.2f + (0.75f * up + spring), y = top - 19 * s, under = Math.max(0, -1 - y);
        PaintFigure.rest(); RED.draw(m, 0, y, 0, s, 0.5f, 0, under, 99, 0.05f, 0xFFFFFFFF);
        for (int k = 0; k < 3; k++) { float f = clamp(e * 1.8f - 0.22f * k); if (f > 0 && f < 1) band(m, 0, top + 0.3f + 1.6f * f + 0.1f * k, 0, 1.1f + 0.6f * f, 1.45f + 0.8f * f, alpha(0xFFFFF4C0, 0), alpha(0xFFFFE890, 1 - f)); }
        for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = i * TAU / n; puff(m, cos(a) * (1.4f + 1.3f * e), -0.75f, sin(a) * (1.4f + 1.3f * e), 0.35f + 0.4f * e, OLIVE_D, 0xFFF4EA8C, 0.9f * (1 - e), i, t); }
        clods(m, 0, -1, 0, 2.6f, 1.2f, 0.2f, e, 14, 15);
    }

    /** Where the leaper lands: the spores burst three and a half blocks wide, red cap chips and little caps thrown out with them. */
    private void landBurst(MagicMesh m, float t, float e) {
        float o = ease(e * 1.5f), fade = 1 - smooth((e - 0.6f) / 0.4f);
        wave(m, 0, -0.9f, 0, 3.8f, e * 1.2f, 0xFFFF9A70, 1);
        band(m, 0, -0.93f, 0, 0, 3.5f * o, alpha(0xFFB02818, 0.55f * fade), alpha(0xFFFFE890, 0.6f * fade));
        for (int i = 0, n = m.some(14, 8); i < n; i++) { float a = i * TAU / n, d = 0.5f + 2.9f * o; puff(m, cos(a) * d, -0.55f + 0.3f * e, sin(a) * d, 0.65f + 0.7f * e, OLIVE_D, 0xFFF8EC90, 0.95f * fade, i, t); }
        for (int i = 0, n = m.some(22, 10); i < n; i++) { float a = i * 2.39996f, d = (1.0f + 2.6f * rnd(i, 1)) * o, y = -0.8f + 3.4f * rnd(i, 2) * sin(PI * Math.min(1, e * 1.1f)); cube(m, cos(a) * d, y, sin(a) * d, 0.17f * (1 - e * e), a + t * 0.4f, i % 3 == 0 ? 0xFFC4B8A4 : 0xFF6E1414, i % 3 == 0 ? 0xFFFFFFFF : 0xFFE8402C); }
        for (int i = 0; i < 9; i++) { float a = i * TAU / 9 + 0.2f, d = 2.2f + 0.9f * (i % 2); put(m, RED, cos(a) * d, -1, sin(a) * d, (1.0f + 0.6f * rnd(i, 3)) * pop((t - 1 - i * 0.35f) / 4) * fade / RED_H, a, 0); }
    }

    /** A puffball pops on the foe: its warted skin flies apart and a cream and poison-green powder rolls out. */
    private void poofBurst(MagicMesh m, float t, float e, float p) {
        float o = ease(e * 1.9f), fade = 1 - smooth((e - 0.6f) / 0.4f);
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + 0.3f, d = p * 1.9f * o; put(m, FLAP, sin(a) * d, -0.1f + p * (i % 2 == 0 ? 1.0f : -0.5f) * sin(PI * e), cos(a) * d, p * 0.07f * (1 - e), a, -e * 6 - i); }
        for (int i = 0, n = m.some(11, 6); i < n; i++) { float dx = way(i, n, 0), dy = way(i, n, 1), dz = way(i, n, 2), d = p * (0.25f + 1.3f * o); puff(m, dx * d, dy * d * 0.8f + 0.2f, dz * d, p * (0.42f + 0.38f * e), i % 3 == 0 ? 0xFF4A6A14 : 0xFF9C9070, i % 3 == 0 ? 0xFFD4FF6A : 0xFFFFFBE8, 0.95f * fade, i, t); }
        for (int i = 0, n = m.some(18, 8); i < n; i++) { float dx = way(i, n, 0), dy = way(i, n, 1), dz = way(i, n, 2), d = p * (0.4f + 1.9f * o); cube(m, dx * d, dy * d - 0.9f * e * e, dz * d, 0.12f * p * (1 - e), i + t, 0xFF4A7A10, i % 2 == 0 ? VENOM : 0xFFFFF4D0); }
        if (e < 0.3f) glow(m, 0, 0, 0, 1.5f * p, 0xFFF4FFB0, 0.6f * (1 - e / 0.3f));
    }
}
