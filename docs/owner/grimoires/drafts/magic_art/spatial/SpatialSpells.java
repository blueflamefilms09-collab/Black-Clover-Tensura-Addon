package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Spatial Magic, one drawing for every spell: Finral's gates (night bowls with another sky, rims a finger writes) and Langris' spheres that erase what they touch (thrown with a sweep of the hand). */
final class SpatialSpells extends MagicArt {
    private static final String[] PAGES = {"fallen_angel_wingbeat", "fallen_angel_gate", "space_cut", "unopening_red_room", "myriad_black", "door_of_fate", "domination",
        "langris_archangel_crash", "langris_archangel_annihilation", "langris_spatial_auto_guard", "archangel_shootdown", "archangel_destruction",
        "gate_strike", "gate_swap", "dimension_collapse", "crevice_men", "blackout", "rift_burst", "different_dimension_sphere", "rift_step"};
    private static final int KIT = NAMES.length - 1;
    private static final PaintFigure WING = new PaintFigure("spatial_wing", KIT), FEATHER = new PaintFigure("spatial_feather", KIT), FRAME = new PaintFigure("spatial_doorframe", KIT),
        LEAF_DOOR = new PaintFigure("spatial_doorleaf", KIT), WALL = new PaintFigure("spatial_redwall", KIT);
    private static final int NIGHT = 0xFF120A2E, DEEP = 0xFF3B2A86, LAV = 0xFFB088FF, PALE = 0xFFE9DDFF, WHITE = 0xFFFFFFFF, ROSE = 0xFFFF9EE0,
        CYAN = 0xFF5AE0F0, TIDE = 0xFF137A9E, BLACK = 0xFF07040F, RED = 0xFFFF2A3C, BLOOD = 0xFF8C0E1E, DAWN = 0xFFFFD9A0;
    private static final float[] S = new float[10];

    @Override String[] pages() { return PAGES; }

    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        switch (spell) {
            case 0 -> wingbeat(m, t, dur, len, p);
            case 1 -> gatePair(m, t, dur, p);
            case 2 -> spaceCut(m, t, dur, len, p);
            case 4 -> myriad(m, t, dur, len, p);
            case 5 -> door(m, t, dur, len, p);
            case 7 -> crash(m, t, dur, len, p);
            case 8 -> annihilation(m, t, dur, len, p);
            case 10 -> shootdown(m, t, dur, len, p);
            case 11 -> destruction(m, t, dur, len, p);
            case 12 -> strike(m, t, dur, len, p);
            case 13 -> swap(m, t, dur, len, p);
            case 15 -> crevice(m, t, dur, len, p);
            case 16 -> blackout(m, t, dur, len, p);
            case 19 -> riftStep(m, t, dur, len, p);
            default -> { return false; }
        }
        return true;
    }

    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        switch (spell) {
            case 3 -> redRoom(m, t, dur, r);
            case 9 -> autoGuard(m, t, dur, r);
            case 14 -> collapse(m, t, dur, r);
            case 18 -> dimensionSphere(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }

    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        switch (spell) {
            case 0 -> wingbeatGone(m, t, dur, p);
            case 6 -> domination(m, t, dur, p);
            case 7 -> crashEnd(m, t, dur, p);
            case 8 -> annihilationEnd(m, t, dur, p);
            case 10 -> shootdownEnd(m, t, dur, p);
            case 11 -> destructionEnd(m, t, dur, p);
            case 12 -> strikeCut(m, t, dur, p);
            case 14 -> collapseShut(m, t, dur, p);
            case 17 -> riftBurst(m, t, dur, p);
            default -> { return false; }
        }
        return true;
    }

    // ------------------------------------------------------------------ parts
    private static void line(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float half, int c, int tex, boolean light) {
        m.point(x0, y0, z0, half, c); m.point(x1, y1, z1, half, c); m.ribbon(tex, light, 0, 0.5f);
    }

    /** A flat face of one colour, see-through if the colour is. */
    private static void face(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float x2, float y2, float z2, float x3, float y3, float z3, int c, int c2) {
        m.node(x0, y0, z0, 0.5f, 0.5f, c); m.node(x1, y1, z1, 0.5f, 0.5f, c); m.node(x3, y3, z3, 0.5f, 0.5f, c2); m.node(x2, y2, z2, 0.5f, 0.5f, c2); m.net(SOFT, false, 2);
    }

    /** A solid cut through the first {@code n} points of X, Y, Z with the half widths W, turned to you: a heart of one colour between two bright lips. */
    private static void slab(MagicMesh m, int n, int heart, int lip, float left) {
        if (left < 0.04f) return;
        for (int i = 0; i < n; i++) {
            int a = Math.max(0, i - 1), b = Math.min(n - 1, i + 1);
            float dx = X[b] - X[a], dy = Y[b] - Y[a], dz = Z[b] - Z[a], vx = m.eye(0) - X[i], vy = m.eye(1) - Y[i], vz = m.eye(2) - Z[i];
            float sx = dy * vz - dz * vy, sy = dz * vx - dx * vz, sz = dx * vy - dy * vx, l = Math.max(1e-5f, len(sx, sy, sz)), w = W[i] / l; sx *= w; sy *= w; sz *= w;
            float x = X[i], y = Y[i], z = Z[i];
            m.node(x - sx * 1.28f, y - sy * 1.28f, z - sz * 1.28f, 0.5f, 0.5f, alpha(lip, 0.15f * left)); m.node(x - sx, y - sy, z - sz, 0.5f, 0.5f, alpha(lip, left)); m.node(x - sx * 0.6f, y - sy * 0.6f, z - sz * 0.6f, 0.5f, 0.5f, alpha(heart, left));
            m.node(x + sx * 0.6f, y + sy * 0.6f, z + sz * 0.6f, 0.5f, 0.5f, alpha(heart, left)); m.node(x + sx, y + sy, z + sz, 0.5f, 0.5f, alpha(lip, left)); m.node(x + sx * 1.28f, y + sy * 1.28f, z + sz * 1.28f, 0.5f, 0.5f, alpha(lip, 0.15f * left));
        }
        m.net(SOFT, false, 6);
    }

    /** A square of space lying across n, edges lit: the blocks that space breaks into here. */
    private static void square(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float half, float turn, int fill, int edge, float left) {
        if (left < 0.04f || half < 0.02f) return;
        axes(nx, ny, nz);
        for (int k = 0; k < 5; k++) {
            float a = turn + PI / 4 + k * PI / 2, u = cos(a) * half * 1.414f, v = sin(a) * half * 1.414f;
            X[k] = x + F[3] * u + F[6] * v; Y[k] = y + F[4] * u + F[7] * v; Z[k] = z + F[5] * u + F[8] * v;
        }
        if (fill >>> 24 > 2) face(m, X[0], Y[0], Z[0], X[1], Y[1], Z[1], X[2], Y[2], Z[2], X[3], Y[3], Z[3], alpha(fill, left), alpha(fill, left));
        for (int k = 0; k < 5; k++) m.point(X[k], Y[k], Z[k], Math.min(0.07f, half * 0.13f) + 0.008f, alpha(edge, left));
        m.ribbon(RIBBON, false, 0, 0.5f);
    }

    /** A firm cube of black matter or of broken ground. */
    private static void cube(MagicMesh m, float x, float y, float z, float h, float turn, int dark, int light, int edge) {
        if (h < 0.02f) return;
        float c = cos(turn) * h, s = sin(turn) * h;
        box(m, x, y, z, c, 0, s, 0, h, 0, -s, 0, c, dark, light, 1);
        if (edge >>> 24 > 2) { line(m, x + c - s, y + h, z + s + c, x - c - s, y + h, z - s + c, h * 0.09f, edge, RIBBON, false); line(m, x + c - s, y + h, z + s + c, x + c + s, y + h, z + s - c, h * 0.09f, edge, RIBBON, false); }
    }

    /** A circle of straight pieces across n: the hand draws it from {@code from} over {@code part} of the way round. */
    private static void hoopLine(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float rw, float rh, float from, float part, int n, float half, int c, int tex) {
        if (part <= 0.01f || c >>> 24 < 3) return;
        axes(nx, ny, nz); int k = Math.max(2, Math.round(n * part));
        for (int i = 0; i <= k; i++) { float a = from + TAU * part * i / k, u = cos(a) * rw, v = sin(a) * rh; m.point(x + F[3] * u + F[6] * v, y + F[4] * u + F[7] * v, z + F[5] * u + F[8] * v, half, c); }
        m.ribbon(tex, false, 0, 0.5f);
    }

    /** A gate across n (either way round): another night inside a rim of light. A finger of light writes the rim first ({@code drawn} 0..1), then the night opens. */
    private static void gate(MagicMesh m, float x, float y, float z, float nx, float nz, float w, float h, float t, float drawn, float left, int rim) {
        if (left < 0.03f || w < 0.05f) return;
        float l = Math.max(1e-4f, len(nx, 0, nz)); nx /= l; nz /= l; float sx = nz, sz = -nx;
        int n = Math.max(12, m.some(24, 12)); float open = smooth((drawn - 0.55f) / 0.45f);
        if (open > 0.02f) for (int pass = 0; pass < 2; pass++) {
            for (int k = 0; k < 4; k++) for (int i = 0; i <= n; i++) {
                float a = TAU * i / n, q = k == 0 ? 0.001f : k / 3f, c = cos(a) * q * w * open, d = sin(a) * q * h * open, g = a + t * 0.03f + (1 - q) * 2.2f, o = pass * 0.02f;
                m.node(x + sx * c + nx * o, y + d, z + sz * c + nz * o, pass == 0 ? 0.5f : 0.5f + 0.48f * q * cos(g), pass == 0 ? 0.5f : 0.5f + 0.48f * q * sin(g), alpha(pass == 0 ? blend(NIGHT, DEEP, q * q) : blend(WHITE, rim, q * 0.7f), left * (pass == 0 ? 0.97f : 0.7f)));
            }
            m.net(pass == 0 ? SOFT : GALAXY, pass == 1, n + 1);
        }
        float part = clamp(drawn / 0.6f);
        hoopLine(m, x, y, z, nx, 0, nz, w * 1.04f, h * 1.02f, PI / 2, part, n, w * 0.17f, alpha(rim, 0.55f * left), SOFT);
        hoopLine(m, x, y, z, nx, 0, nz, w, h, PI / 2, part, n, w * 0.06f, alpha(WHITE, left), RIBBON);
        if (open > 0.5f) for (int o = 0; o < 2; o++) {                                     // the rim is never still
            for (int i = 0; i <= n; i++) { float a = TAU * i / n, q = 1.09f + o * 0.08f + 0.05f * sin(a * (5 - o) + t * (o == 0 ? 0.45f : -0.33f)); m.point(x + sx * cos(a) * q * w, y + sin(a) * q * h, z + sz * cos(a) * q * w, w * 0.035f, alpha(o == 0 ? ROSE : rim, 0.85f * left * (open - 0.5f) * 2)); }
            m.ribbon(RIBBON, false, 0, 0.5f);
        }
        if (part > 0.01f && part < 1) { float a = PI / 2 + TAU * part; axes(nx, 0, nz); float u = cos(a) * w, v = sin(a) * h; m.sprite(SPARK, true, x + F[3] * u + F[6] * v, y + F[4] * u + F[7] * v, z + F[5] * u + F[8] * v, 0.35f + 0.2f * w, t * 0.4f, alpha(WHITE, left)); }   // the fingertip
    }

    /** A sphere that erases: black through and through, a hard cold outline, rings that shear off what is near, and pieces of the world falling into it. */
    private static void eraser(MagicMesh m, float x, float y, float z, float r, float t, int bites, float left) {
        if (left < 0.03f || r < 0.04f) return;
        r *= 0.35f + 0.65f * clamp(left * 1.6f);
        m.halo(x, y, z, r, r * 1.9f, alpha(CYAN, 0.28f * left));
        m.orb(MOON, false, x, y, z, r, t * 0.02f, BLACK, EVEN, r > 0.5f ? 14 : 10);
        m.orb(GALAXY, true, x, y, z, r * 1.015f, t * 0.04f, alpha(TIDE, 0.75f * left), EVEN, 10);
        m.facing(x, y, z, S);
        int n = r > 0.5f ? 20 : 12;
        for (int o = 0; o < 2; o++) {                                                       // the outline, faceted, turned to you
            float q = r * (o == 0 ? 1.07f : 1.02f);
            for (int i = 0; i <= n; i++) { float a = TAU * i / n + t * 0.03f, u = cos(a) * q, v = sin(a) * q; m.point(x + S[3] * u + S[6] * v + S[0] * r * 0.3f, y + S[7] * v + S[1] * r * 0.3f, z + S[5] * u + S[8] * v + S[2] * r * 0.3f, r * (o == 0 ? 0.17f : 0.045f), alpha(o == 0 ? CYAN : WHITE, left)); }
            m.ribbon(o == 0 ? SOFT : RIBBON, false, 0, 0.5f);
        }
        for (int k = 0; k < 2; k++) hoopLine(m, x, y, z, 0.55f * (k == 0 ? 1 : -1), 0.8f, 0.3f * sin(t * 0.11f + k * 2), r * (1.32f + 0.14f * k), r * (1.32f + 0.14f * k), t * (0.33f - 0.7f * k), 0.68f, 12, r * 0.05f + 0.008f, alpha(k == 0 ? WHITE : CYAN, 0.9f * left), RIBBON);
        for (int i = 0, c = m.some(bites, bites / 2); i < c; i++) {
            float f = frac(t * 0.09f + rnd(i, 4)), a = i * 2.39996f + t * 0.05f, q = r * mix(2.3f, 1.0f, f * f), v = 1 - 2 * (i + 0.5f) / c;
            square(m, x + cos(a) * q * (1 - 0.3f * Math.abs(v)), y + v * q * 0.8f, z + sin(a) * q * (1 - 0.3f * Math.abs(v)), S[0], S[1], S[2], r * 0.13f * (1 - f * f), a + t * 0.2f, NIGHT, CYAN, left * smooth(f * 5));
        }
    }

    /** The sweep of a hand: a blade of light round an arc across the line of sight, thin where it began. */
    private static void sweep(MagicMesh m, float x, float cy, float cz, float r, float a0, float a1, float go, float left, int c) {
        if (go <= 0 || left < 0.03f) return;
        float head = mix(a0, a1, go), tail = mix(a0, a1, clamp(go * 1.5f - 0.5f));
        for (int o = 0; o < 2; o++) {
            for (int i = 0; i <= 12; i++) { float f = i / 12f, a = mix(tail, head, f); m.point(x + 0.3f * sin(f * PI), cy + sin(a) * r, cz + cos(a) * r, (o == 0 ? 0.24f : 0.07f) * r * f, alpha(o == 0 ? c : WHITE, left * (o == 0 ? 0.75f : 1) * f)); }
            m.ribbon(o == 0 ? SOFT : RIBBON, false, 0, 0.5f);
        }
        if (go < 1) m.sprite(SPARK, true, x, cy + sin(head) * r, cz + cos(head) * r, 0.3f * r, go * 6, alpha(WHITE, left));
    }

    /** Two wings of space: {@code back} sweeps the tips behind (towards -x), {@code flap} lifts them. */
    private static void wings(MagicMesh m, float x, float y, float z, float gap, float size, float back, float flap, float left) {
        if (left < 0.04f || size < 0.004f) return;
        PaintFigure.rest(); PaintFigure.bend(0, 0, 0, flap * 0.55f); PaintFigure.bend(1, 0, 0, flap * 0.4f - 0.1f); PaintFigure.bend(2, 0, 0, flap * 0.6f - 0.1f);
        for (int s = -1; s < 2; s += 2) WING.draw(m, x, y, z + s * gap, size, -s * (PI / 2 + back), 0, -99, 99, 0.1f, alpha(WHITE, left));
    }

    private static void feathers(MagicMesh m, float x, float y, float z, float reach, float size, float e, int many, int salt) {
        if (e <= 0 || e >= 1) return;
        PaintFigure.rest();
        for (int i = 0, n = m.some(many, many / 2); i < n; i++) {
            float a = i * 2.39996f, u = rnd(i, salt) - 0.35f, d = reach * ease(e) * (0.45f + 0.55f * rnd(i, salt + 1));
            FEATHER.draw(m, x + cos(a) * d, y + u * d - 1.3f * e * e, z + sin(a) * d, size * (0.7f + 0.6f * rnd(i, salt + 2)), a + e * 5, sin(a + e * 7) * 1.4f, -99, 99, 0.1f, alpha(WHITE, 1 - e * e));
        }
    }

    // ------------------------------------------------------------------ Finral: the wingbeat
    /** A sphere of space beats two wings of space and flies at the foe; the wings close on it. */
    private static void wingbeat(MagicMesh m, float t, float dur, float len, float p) {
        float go = smooth((t - 2.5f) / (dur - 5)), x = mix(1.8f, len, go), y = 0.15f * sin(PI * go), born = ease(t / 2.5f), left = 1 - smooth((t - dur + 2) / 2);
        float r = 0.62f * p * born * left, shut = smooth((go - 0.82f) / 0.18f);
        hoopLine(m, 0.45f, 0, 0.45f, 1, 0, 0, 0.22f, 0.22f, t * 0.9f, clamp(t / 3) * (1 - smooth((t - 4) / 3)), 14, 0.02f, WHITE, RIBBON);        // the finger that draws it
        gate(m, x, y, 0, -1, 0, r, r, t, 1, left, LAV);
        m.halo(x, y, 0, 1, 1.5f * p * born, alpha(LAV, 0.4f * left));
        for (int k = 0; k < 2; k++) hoopLine(m, x, y, 0, 1, 0, 0, r * (1.35f + 0.2f * k), r * (1.35f + 0.2f * k), t * (0.5f - k), 0.6f, 14, 0.03f * p, alpha(k == 0 ? PALE : ROSE, left), RIBBON);
        wings(m, x - 0.1f, y, 0, 0.55f * r, 0.062f * p * born, 0.35f + 0.5f * go - 1.5f * shut, 0.6f * sin(t * 1.15f) * (1 - shut) + 0.15f, left);
        for (int k = -1; k < 2; k += 2) { for (int i = 0; i <= 10; i++) { float f = i / 10f, q = mix(Math.max(1.2f, x - 7), x, f); m.point(q, y + 0.3f * sin(q * 1.3f + k * 1.5f) * (1 - f), k * (0.45f * p + 0.25f * (1 - f)), 0.13f * p * f, alpha(LAV, left * f * born)); } m.ribbon(SOFT, false, 0, 0.5f); }
        feathers(m, x - 1.5f, y, 0, 2.2f * p, 0.055f * p, clamp((t - 4) / (dur - 4)), 8, 3);
        if (go > 0.98f) { ripple(m, len, 0, 0, 1, 0, 0, 2.2f * p, (t - dur + 3) / 4, PALE); sparks(m, len, 0, 0, 1.8f * p, (t - dur + 3) / 4, 14, 2, WHITE, LAV); }
    }

    /** Where the foe was, and where it lands: the wings fold round it, a gate swallows the floor, then they beat open and it is gone. */
    private static void wingbeatGone(MagicMesh m, float t, float dur, float p) {
        float shut = smooth(t / (0.3f * dur)), open = ease((t - 0.36f * dur) / (0.25f * dur)), left = 1 - smooth((t - 0.66f * dur) / (0.3f * dur));
        float back = mix(mix(-0.1f, -1.45f, shut), 0.15f, open), s = 0.064f * p * ease(t / 3);
        wings(m, -0.3f * (1 - open), -0.2f, 0, 0.55f * p, s, back, mix(0.55f, 0.1f, open) + (open > 0.9f ? 0.2f * sin(t) : 0), left);
        hoopLine(m, 0, -0.95f, 0, 0, 1, 0, 1.4f * p, 1.4f * p, t * 0.2f, clamp(t / 6), 16, 0.11f * p, alpha(LAV, left), SOFT);
        hoopLine(m, 0, -0.93f, 0, 0, 1, 0, 1.15f * p, 1.15f * p, -t * 0.3f, clamp(t / 8), 4, 0.05f * p, alpha(WHITE, left), RIBBON);
        m.sign(SOFT, false, 0, -0.97f, 0, 0, 1, 0, 1.5f * p * shut, 0, alpha(NIGHT, 0.8f * left));
        float u = (t - 0.36f * dur) / (0.45f * dur);
        if (u > 0) { ripple(m, 0, 0, 0, 0, 1, 0, 2.6f * p, u, PALE); feathers(m, 0, 0.3f, 0, 2.4f * p, 0.06f * p, u * 0.8f, 14, 11); sparks(m, 0, 0, 0, 2 * p, u, 16, 4, WHITE, LAV); }
        for (int k = 0; k < 3; k++) { float e = clamp((t - 2 * k) / (0.55f * dur)); if (e > 0 && e < 1) hoopLine(m, 0, mix(-0.95f, 2.0f, e), 0, 0, 1, 0, 0.8f * p * (1 - e * 0.6f), 0.8f * p * (1 - e * 0.6f), k + t * 0.4f, 0.8f, 14, 0.06f * p, alpha(k == 1 ? ROSE : PALE, 1 - e), RIBBON); }
    }

    // ------------------------------------------------------------------ Finral: the gate pair
    /** A standing gate with the wings of a fallen angel folding out of its sides; it stays as long as the gate is open. From the gate towards the caster. */
    private static void gatePair(MagicMesh m, float t, float dur, float p) {
        float drawn = clamp(t / 12), left = 1 - smooth((t - dur + 10) / 10), breathe = sin(t * 0.09f), spread = smooth((t - 8) / 10) * left;
        gate(m, 0, 1.55f * p, 0, 1, 0, 0.95f * p * left, 1.5f * p * left, t, drawn, left, LAV);
        wings(m, -0.12f, 1.75f * p, 0, 0.78f * p, 0.049f * p * (0.4f + 0.6f * spread), 0.12f + 0.1f * breathe, 0.18f + 0.14f * breathe, spread);
        m.sign(SOFT, false, 0, 0.03f, 0, 0, 1, 0, 1.6f * p * drawn, 0, alpha(NIGHT, 0.7f * left));
        for (int k = 0; k < 2; k++) hoopLine(m, 0, 0.06f + 0.02f * k, 0, 0, 1, 0, (1.1f + 0.3f * k) * p, (1.1f + 0.3f * k) * p, t * (0.03f - 0.07f * k), drawn, 4 + 4 * k, 0.04f, alpha(k == 0 ? PALE : LAV, left), RIBBON);
        for (int i = 0, n = m.some(10, 4); i < n; i++) { float f = frac(t * 0.018f + rnd(i, 2)), a = i * 2.39996f; square(m, cos(a) * (0.5f + rnd(i, 5)) * p, 0.1f + 3.2f * f * p, sin(a) * 1.5f * p, 1, 0, 0, 0.09f * p * sin(PI * f), a + t * 0.05f, NIGHT, LAV, left * smooth(t / 14)); }
        PaintFigure.rest();
        for (int i = 0, n = m.some(5, 2); i < n; i++) { float f = frac(t * 0.011f + i * 0.37f), a = i * 2.39996f + t * 0.02f; FEATHER.draw(m, 0.4f * sin(a), 3.4f * p * (1 - f), (i % 2 == 0 ? 1 : -1) * (1.3f + 0.7f * rnd(i, 3)) * p, 0.045f * p, a, sin(t * 0.1f + i) * 0.9f, -99, 99, 0.1f, alpha(WHITE, spread * sin(PI * f))); }
    }

    // ------------------------------------------------------------------ Finral: Rift Step
    private static final float SLANT = 0.55f;                                             // the tears stand aslant, so they are seen from the side too
    /** A crack torn in space across x: pointed at both ends, forked like glass, night and stars behind it, two white lips bent apart. */
    private static void tear(MagicMesh m, float x, float wide, float high, float t, float left) {
        if (left < 0.04f || wide < 0.02f) return;
        for (int i = 0; i <= 10; i++) {
            float v = i / 10f, bulge = sin(PI * v), mid = (i % 2 == 0 ? 0.13f : -0.12f) * bulge, w = wide * bulge * (i % 2 == 0 ? 0.82f : 1.45f);
            X[i] = x; Y[i] = -1 + high * v; Z[i] = mid - w * 0.5f; W[i] = mid + w * 0.5f;
        }
        for (int i = 0; i <= 10; i++) { float c = (Z[i] + W[i]) * 0.5f; m.node(x + SLANT * Z[i], Y[i], Z[i], 0.5f, 0.5f, alpha(DEEP, 0.97f * left)); m.node(x + SLANT * c, Y[i], c, 0.5f, 0.5f, alpha(NIGHT, 0.98f * left)); m.node(x + SLANT * W[i], Y[i], W[i], 0.5f, 0.5f, alpha(DEEP, 0.97f * left)); }
        m.net(SOFT, false, 3);
        for (int i = 0; i <= 10; i++) m.sprite(SPARK, true, x - 0.02f + SLANT * mix(Z[i], W[i], 0.2f + 0.6f * rnd(i, 7)), Y[i] + 0.1f, mix(Z[i], W[i], 0.2f + 0.6f * rnd(i, 7)), (i % 2 == 0 ? 0.22f : 0.12f) * sin(PI * i / 10f) * left, t * 0.2f + i, alpha(PALE, left));
        for (int s = -1; s < 2; s += 2) {
            for (int i = 0; i <= 10; i++) m.point(x - 0.03f + SLANT * (s < 0 ? Z[i] : W[i]), Y[i], s < 0 ? Z[i] : W[i], 0.02f + 0.13f * left * sin(PI * i / 10f), alpha(WHITE, left));
            m.ribbon(RIBBON, false, 0, 0.5f);
            for (int i = 0; i <= 10; i++) m.point(x - 0.25f + SLANT * (s < 0 ? Z[i] : W[i]), Y[i] + 0.12f, (s < 0 ? Z[i] : W[i]) + s * 0.3f * sin(PI * i / 10f), 0.02f + 0.07f * left * sin(PI * i / 10f), alpha(LAV, left));
            m.ribbon(RIBBON, false, 0, 0.5f);
            for (int e = 0; e < 3; e++) {                                                  // cracks running off into the air
                int i = 3 + e * 2; float z0 = s < 0 ? Z[i] : W[i], l = (0.5f + 0.5f * rnd(e, s + 3)) * wide;
                float cx = x + SLANT * z0; m.point(cx, Y[i], z0, 0.07f * left, alpha(PALE, left)); m.point(cx + SLANT * s * l * 0.6f, Y[i] + 0.3f - 0.2f * e, z0 + s * l * 0.6f, 0.045f * left, alpha(LAV, left)); m.point(cx + SLANT * s * l * 1.4f, Y[i] + 0.15f - 0.25f * e, z0 + s * l * 1.4f, 0.004f, alpha(LAV, 0));
                m.ribbon(RIBBON, false, 0, 0.5f);
            }
        }
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float a = i * 2.39996f, f = frac(t * 0.05f + rnd(i, 3)), q = (i % 2 == 0 ? 1 : -1) * wide * (0.9f + 1.1f * f); square(m, x - 0.05f, -0.6f + high * 0.8f * rnd(i, 1), q, 1, 0, 0, 0.14f * sin(PI * f) * left, a + t * 0.1f, NIGHT, i % 3 == 0 ? WHITE : LAV, left); }
    }

    /** One flat pane of a person left behind by the step. */
    private static void pane(MagicMesh m, float x, float y, float z, float hz, float hy, float lean, float left) {
        float a = x - SLANT * hz, b = x + SLANT * hz;
        face(m, a + lean, y, z - hz, b + lean, y, z + hz, b, y + hy, z + hz, a, y + hy, z - hz, alpha(NIGHT, left), alpha(DEEP, left));
        m.point(a + lean, y, z - hz, 0.06f, alpha(LAV, left)); m.point(a, y + hy, z - hz, 0.06f, alpha(LAV, left)); m.point(b, y + hy, z + hz, 0.06f, alpha(LAV, left)); m.point(b + lean, y, z + hz, 0.06f, alpha(LAV, left)); m.point(a + lean, y, z - hz, 0.06f, alpha(LAV, left));
        m.ribbon(RIBBON, false, 0, 0.5f);
    }

    /** Rift Step: a tear opens where you stood, your shape stays behind twice on the way, and you come out between the lips of a second tear that closes behind you. */
    private static void riftStep(MagicMesh m, float t, float dur, float len, float p) {
        float left = 1 - smooth((t - dur + 6) / 6);
        float first = ease((t + 1) / 4) * (1 - smooth((t - 9) / 7)), second = ease((t - 2) / 4) * (1 - smooth((t - dur + 9) / 8));
        tear(m, 0.15f, 1.15f * p * first, 4.0f * p, t, first);
        float exit = Math.max(0.3f, len - 1.1f);
        tear(m, exit, 1.3f * p * second, 4.0f * p, t + 5, second);
        for (int k = 1; k <= 3; k++) {                                                   // the shapes left behind
            float f = k / 4f, age = (t - 1 - 4 * f) / (dur * 0.6f);
            if (age < 0 || age >= 1) continue;
            float x = len * f, on = (1 - smooth((age - 0.6f) / 0.4f)) * left, z = (k % 2 == 0 ? -0.18f : 0.18f);
            pane(m, x, 0.55f, z, 0.32f, 0.64f, 0, on);                                    // head
            pane(m, x, -0.35f, z, 0.36f, 0.9f, -0.06f, on);                              // body
            pane(m, x + 0.05f, -1.0f, z - 0.2f, 0.17f, 0.68f, -0.45f, on); pane(m, x - 0.05f, -1.0f, z + 0.2f, 0.17f, 0.68f, 0.45f, on);      // legs in mid stride
            square(m, x, -0.96f, 0, 0, 1, 0, 0.8f * (1 + age), k * 0.5f + age * 2, alpha(NIGHT, 0.6f), LAV, on);
        }
        float go = ease(t / 4);                                                          // the folded way between: tiles of space light up one after another
        for (int i = 1; i <= 6; i++) {
            float f = i / 7f, age = (t - 4 * f) / 14; if (age < 0 || age >= 1) continue;
            square(m, len * f, -0.95f, (i % 2 == 0 ? 0.55f : -0.55f), 0, 1, 0, 0.5f * (1 - age * 0.5f), 0.785f + age, alpha(NIGHT, 0.85f), i % 2 == 0 ? WHITE : LAV, (1 - age) * left);
        }
        for (int i = 0, n = m.some(16, 8); i < n; i++) {                                  // splinters of space rushing through the fold
            float f = frac(i / (float) n + t * 0.09f) * go, a = i * 2.39996f, on = left * (1 - smooth((t - 9) / 8)) * sin(PI * clamp(f));
            if (on > 0.03f) line(m, len * f, 0.05f + sin(a) * 0.55f, cos(a) * 0.55f, len * f + 0.7f, 0.05f + sin(a) * 0.55f, cos(a) * 0.55f, 0.07f * on, alpha(i % 3 == 0 ? WHITE : LAV, on), RIBBON, false);
        }
        if (t > 3) {
            float e = (t - 3) / (dur - 6);
            ripple(m, len, -0.93f, 0, 0, 1, 0, 2.4f * p, e, PALE);
            for (int i = 0, n = m.some(12, 6); i < n; i++) { float a = i * 2.39996f, q = (0.8f + 1.8f * ease(e)) * p; if (e < 1) square(m, len + cos(a) * q, -0.7f + 1.6f * rnd(i, 4) * ease(e), sin(a) * q, cos(a), 0.3f, sin(a), 0.2f * (1 - e) * p, a + e * 5, NIGHT, i % 3 == 0 ? WHITE : LAV, 1 - e); }
        }
    }

    // ------------------------------------------------------------------ Finral: Spatial Cut
    /** A sweep of the hand folds space into a great slanted blade; it flies, the world slipping apart along its path, and leaves a seam that gapes where it lands. */
    private static void spaceCut(MagicMesh m, float t, float dur, float len, float p) {
        float go = smooth((t - 2) / (0.55f * dur)), x = mix(1.9f, len, go), born = ease(t / 2.5f), gone = 1 - smooth((t - 0.68f * dur) / (0.16f * dur));
        sweep(m, 1.8f, 0.1f, 0, 1.25f * p, 2.3f, -0.9f, clamp(t / 4), 1 - smooth((t - 4) / 3), LAV);
        if (gone > 0) for (int o = 0; o < 2; o++) {                                        // the blade: a crescent leaning 45 degrees, horns swept back, and its echo
            for (int i = 0; i <= 18; i++) {
                float f = i / 18f, a = mix(-1.45f, 1.45f, f), u = sin(a) * 2.1f * p * born, v = (cos(a) - 0.55f) * 1.7f * p * born;
                X[i] = x - (1 - cos(a)) * 1.6f * p - o * 0.9f * p; Y[i] = (u + v) * 0.70f; Z[i] = (u - v) * 0.70f; W[i] = (float) Math.pow(Math.max(0, sin(PI * f)), 0.8f) * p * (o == 0 ? 0.6f : 0.25f) * born + 0.01f;
            }
            slab(m, 19, o == 0 ? NIGHT : DEEP, o == 0 ? WHITE : LAV, gone * (o == 0 ? 1 : 0.6f));
        }
        for (int i = 0, n = m.some(12, 6); i < n; i++) {                                  // the two halves of the world slide past each other
            float f = (i + 0.5f) / n, q = mix(1.9f, x, f), age = clamp((t - 2 - 0.5f * dur * f) / (0.45f * dur)), side = i % 2 == 0 ? 1 : -1, slip = side * (0.25f + 0.8f * ease(age)) * p;
            if (q < len && go > 0.05f) square(m, q, -slip * 0.7f + 0.5f * p * (rnd(i, 7) - 0.5f), slip * 0.7f, 1, 0, 0, 0.19f * p * (1 - age), 0.78f, NIGHT, i % 3 == 0 ? WHITE : LAV, 1 - age);
        }
        if (go > 0.02f) line(m, 1.9f, 0, 0, x, 0, 0, 0.035f * p, alpha(WHITE, gone), RIBBON, false);
        float h = (t - 2 - 0.55f * dur) / (dur - 2 - 0.55f * dur);
        if (h > 0 && h < 1) {                                                              // the seam
            float open = sin(PI * Math.min(1, 0.15f + 0.85f * h)), s = 2.4f * p;
            for (int i = 0; i <= 12; i++) { float f = i / 12f, u = (f - 0.5f) * 2 * s, w = (float) Math.sin(PI * f); X[i] = len; Y[i] = u * 0.70f; Z[i] = u * 0.70f + 0.08f * sin(f * 17) * w; W[i] = w * open * p * 0.55f + 0.004f; }
            slab(m, 13, NIGHT, WHITE, 1 - h * h);
            sparks(m, len, 0, 0, 2 * p, h, 16, 6, WHITE, LAV);
        }
    }

    // ------------------------------------------------------------------ Finral/Galleo: Unopening Red Room
    /** Four red walls, each with a door that has no handle, slam in round the foe; a lid comes down; squares within squares run inward for as long as it holds. */
    private static void redRoom(MagicMesh m, float t, float dur, float r) {
        float out = clamp((t - dur + 10) / 10), high = 2 * r + 0.2f, size = (2 * r) / 48;
        PaintFigure.rest();
        for (int k = 0; k < 4; k++) {
            float a = k * PI / 2 + PI / 4 * 0, in = ease((t - k * 1.6f) / 5); if (in <= 0) continue;
            float d = r * (1 + 1.6f * (1 - in)) + 1.5f * out * out, cx = cos(a), cz = sin(a), y = -1.0f * out * out;
            WALL.draw(m, cx * d, y, cz * d, size, (float) Math.atan2(-cx, -cz), -0.0f, -99, 99, 0.1f, alpha(WHITE, 1 - out));
            float sx = -cz * r, sz = cx * r, glass = (0.30f + 0.08f * sin(t * 0.3f + k)) * in * (1 - out);
            face(m, cx * d + sx, y, cz * d + sz, cx * d - sx, y, cz * d - sz, cx * d - sx, y + high * 0.94f, cz * d - sz, cx * d + sx, y + high * 0.94f, cz * d + sz, alpha(BLOOD, glass * 1.3f), alpha(RED, glass * 0.6f));
            float hit = (t - k * 1.6f - 4) / 8; if (hit > 0 && hit < 1) { ripple(m, cx * r, 1.0f, cz * r, cx, 0, cz, 1.4f * r, hit, RED); sparks(m, cx * r, 0.2f, cz * r, r, hit, 8, k, DAWN, RED); }
        }
        float lid = ease((t - 6) / 6), top = mix(high + 3, high * 0.98f, lid) + 1.2f * out * out;
        if (lid > 0) {
            square(m, 0, top, 0, 0, 1, 0, r, PI / 4 * 0, alpha(BLOOD, 0.55f), RED, 1 - out);
            for (int k = 1; k < 3; k++) square(m, 0, top + 0.01f * k, 0, 0, 1, 0, r * (1 - 0.3f * k), k * PI / 4, 0, RED, 1 - out);
        }
        if (lid > 0) for (int k = 0; k < 3; k++) square(m, 0, high + 1.6f * r * lid, 0, -m.eye(0), 0, -m.eye(2), r * (0.8f - 0.25f * k), PI / 4 + (k % 2 == 0 ? 1 : -1) * t * 0.05f, k == 0 ? alpha(BLOOD, 0.85f) : 0, k == 2 ? DAWN : RED, lid * (1 - out));    // squares within squares, high over the room
        if (lid > 0) line(m, 0, top, 0, 0, high + 0.8f * r * lid, 0, 0.1f, alpha(RED, lid * (1 - out)), RIBBON, false);
        m.sign(SOFT, false, 0, 0.02f, 0, 0, 1, 0, r * 1.25f, 0, alpha(0xFF2A0208, 0.8f * (1 - out)));
        for (int k = 0; k < 3; k++) { float f = frac(t * 0.035f + k / 3f); square(m, 0, 0.05f + 0.01f * k, 0, 0, 1, 0, r * (1 - f), 0, 0, RED, smooth(t / 8) * (1 - out) * sin(PI * f)); }
        for (int k = 0; k < 4; k++) { float a = k * PI / 2 + PI / 4, x = cos(a) * r * 1.414f, z = sin(a) * r * 1.414f, e = ease((t - 7) / 6); if (e > 0) line(m, x, 0, z, x, high * e, z, 0.09f, alpha(RED, 1 - out), RIBBON, false); }
        if (out > 0) for (int i = 0, n = m.some(14, 6); i < n; i++) { float a = i * 2.39996f; square(m, cos(a) * (r + 2.2f * out), 0.3f + high * rnd(i, 2) - 1.5f * out * out, sin(a) * (r + 2.2f * out), cos(a), 0.3f, sin(a), 0.25f * (1 - out), a + out * 6, BLOOD, RED, 1 - out); }
    }

    // ------------------------------------------------------------------ Finral: Myriad Black (sent once for each of the five cuts)
    /** Black square doors open in the air round the caster, one spits a black cut down the line and it crosses itself there. */
    private static void myriad(MagicMesh m, float t, float dur, float len, float p) {
        int k = Math.max(0, Math.round((len - 4) / 2)); float side = k % 2 == 0 ? -1 : 1, left = 1 - smooth((t - dur + 3) / 3);
        float py = 0.2f + 0.55f * (k % 3), pz = side * (1.7f + 0.18f * k);
        for (int i = 0; i < 4; i++) {
            float o = ease((t - i * 0.6f) / 3) * left, x = 1.7f + 0.25f * i, y = py + (i == 0 ? 0 : i == 1 ? 2.0f : i == 2 ? -1.2f : 0.8f), z = pz + side * (i == 0 ? 0 : i == 1 ? -0.4f : i == 2 ? 1.4f : 2.5f);
            float h = (i == 0 ? 0.95f : i == 1 ? 0.65f : 0.5f) * p * o;
            square(m, x, y, z, 1, 0, 0, h, i * 0.5f + t * 0.04f, BLACK, WHITE, o);
            square(m, x - 0.02f, y, z, 1, 0, 0, h * 0.6f, t * 0.16f + i, DEEP, LAV, o);                       // the next door seen through this one
            square(m, x - 0.04f, y, z, 1, 0, 0, h * 0.28f, -t * 0.22f + i, BLACK, PALE, o);
            square(m, x + 0.03f, y, z, 1, 0, 0, h * 1.22f, i * 0.5f - t * 0.09f, 0, LAV, o * 0.8f);
        }
        float go = smooth((t - 1.5f) / 3.5f), head = go, tail = smooth((t - 3) / 4);
        if (go > 0 && tail < 1) {
            for (int i = 0; i <= 8; i++) { float f = mix(tail, head, i / 8f), v = i / 8f; X[i] = mix(1.7f, len, f); Y[i] = mix(py, 0, f); Z[i] = mix(pz, 0, f); W[i] = p * 0.3f * sin(PI * Math.min(0.999f, 0.12f + 0.82f * v)); }
            slab(m, 9, BLACK, PALE, left);
        }
        float h = (t - 4) / (dur - 4);
        if (h > 0 && h < 1) for (int s = -1; s < 2; s += 2) {                              // the X
            float open = ease(h * 3), r = 2.1f * p * open;
            for (int i = 0; i <= 8; i++) { float u = (i / 8f - 0.5f) * 2; X[i] = len + 0.03f * s; Y[i] = u * r * 0.72f; Z[i] = u * r * 0.72f * s; W[i] = (1 - u * u) * p * 0.34f * (1 - h * 0.6f) + 0.004f; }
            slab(m, 9, BLACK, WHITE, 1 - h * h);
            if (s > 0) for (int i = 0, n = m.some(6, 3); i < n; i++) { float a = i * 2.39996f + k; square(m, len - 0.2f, cos(a) * (0.4f + 1.2f * h) * p, sin(a) * (0.4f + 1.2f * h) * p, 1, 0, 0, 0.14f * p * (1 - h), a + h * 4, BLACK, PALE, 1 - h); }
        }
    }

    // ------------------------------------------------------------------ Finral: Door of Fate
    /** A carved double door rises out of the floor, swings open on the sky of home, draws you in, and shuts. From the door towards the caster. */
    private static void door(MagicMesh m, float t, float dur, float len, float p) {
        float s = 0.047f * p, rise = smooth(t / 12), out = clamp((t - dur + 9) / 9), swing = smooth((t - 14) / 12) * (1 - smooth((t - dur + 15) / 8));
        float sink = -68 * s * out * out;
        m.sign(SOFT, false, 0, 0.03f, 0, 0, 1, 0, 2.2f * p, 0, alpha(NIGHT, 0.7f * rise * (1 - out)));
        for (int k = 0; k < 2; k++) hoopLine(m, 0, 0.07f, 0, 0, 1, 0, (1.55f + 0.3f * k) * p, (1.55f + 0.3f * k) * p, t * (0.05f - 0.1f * k), clamp(t / 10), k == 0 ? 8 : 24, 0.05f, alpha(k == 0 ? DAWN : LAV, 1 - out), RIBBON);
        float up = 70 * s * rise;
        PaintFigure.rest();
        FRAME.draw(m, 0, sink, 0, s, PI / 2, 0, -0.05f, up, 0.25f, WHITE);
        for (int k = -1; k < 2; k += 2)                                                   // the leaves, hinged at the posts, swinging towards the caster
            LEAF_DOOR.draw(m, 0, sink, k * 14 * s, s, k < 0 ? -PI / 2 + swing * 1.9f : PI / 2 - swing * 1.9f, 0, -0.05f, up, 0.25f, WHITE);
        float light = swing * (1 - out), w = 13.6f * s, h = 45 * s;
        if (light > 0.02f) {                                                              // the sky behind the door
            face(m, -0.04f, 0, -w, -0.04f, 0, w, -0.04f, h, w, -0.04f, h, -w, alpha(0xFFFF9A6A, light), alpha(DEEP, light));
            face(m, 0, 0, -w, 0, 0, w, 0, h * 0.45f, w, 0, h * 0.45f, -w, alpha(WHITE, 0.95f * light), alpha(DAWN, 0));
            for (int i = 0, n = m.some(12, 6); i < n; i++) { float f = frac(t * 0.02f + rnd(i, 3)); square(m, 0.03f, h * (0.3f + 0.65f * f), w * 1.6f * (rnd(i, 5) - 0.5f), 1, 0, 0, 0.05f * p, 0.78f, WHITE, DAWN, light * sin(PI * f)); }
            m.halo(0, h * 0.5f, 0, 0.6f, 2.4f * p, alpha(DAWN, 0.4f * light));
            for (int i = 0, n = m.some(7, 4); i < n; i++) { float a = (i - (n - 1) * 0.5f) * 0.32f, q = 0.8f + 0.2f * sin(t * 0.15f + i * 2); line(m, 0.1f, h * 0.35f, w * 0.5f * a, 2.6f * p * q, 0.05f, sin(a) * 2.6f * p * q, 0.16f * p, alpha(DAWN, 0.28f * light), SOFT, false); }
            for (int i = 0, n = m.some(14, 6); i < n; i++) {                              // space drawn in from round the caster
                float f = frac(t * 0.045f + rnd(i, 7)), a = i * 2.39996f, q = 1 - f * f;
                float sx = len + cos(a) * 2.2f, sy = 0.3f + 2.2f * rnd(i, 8), sz = sin(a) * 2.2f;
                line(m, sx * q, mix(h * 0.5f, sy, q), sz * q, sx * Math.max(0, q - 0.14f), mix(h * 0.5f, sy, Math.max(0, q - 0.14f)), sz * Math.max(0, q - 0.14f), 0.045f, alpha(i % 3 == 0 ? WHITE : DAWN, light * smooth(f * 5)), RIBBON, false);
            }
        }
        float go = (t - 0.75f * dur) / 12;                                                // the step through
        if (go > 0 && go < 1) {
            for (int k = 0; k < 2; k++) hoopLine(m, len, 0.1f + 2.4f * ease(go) * (k + 1) / 2f, 0, 0, 1, 0, 1.4f + k, 1.4f + k, t * 0.3f, 1, 20, 0.12f * (1 - go), alpha(k == 0 ? DAWN : LAV, 1 - go), SOFT);
            ripple(m, len, 0.1f, 0, 0, 1, 0, 6, go, PALE);
            for (int i = 0, n = m.some(16, 8); i < n; i++) { float a = i * 2.39996f, q = 1.3f + 2.2f * rnd(i, 2); line(m, len + cos(a) * q, 3 * go * rnd(i, 4), sin(a) * q, len + cos(a) * q, 3 * go * rnd(i, 4) + 1.2f * (1 - go), sin(a) * q, 0.05f, alpha(DAWN, 1 - go), RIBBON, false); }
        }
        if (out > 0) sparks(m, 0, 1.4f * p, 0, 3 * p, out, 24, 9, WHITE, LAV);
    }

    // ------------------------------------------------------------------ Lily: Sacred Mana Domination
    /** A holy cage of space snaps shut round what is taken: two cubes turning against each other, a cross of light, nothing. */
    private static void domination(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), shut = smooth(e / 0.5f), crush = smooth((e - 0.6f) / 0.2f), left = 1 - smooth((e - 0.82f) / 0.18f);
        p = Math.max(0.8f, p);
        square(m, 0, mix(4.2f, 2.7f, shut), 0, -m.eye(0), 0, -m.eye(2), 0.75f * p, t * 0.15f, alpha(NIGHT, 0.9f), WHITE, left);        // the grasp, seen over heads
        line(m, 0, 1.2f * p, 0, 0, mix(4.2f, 2.7f, shut) - 0.75f * p, 0, 0.09f * p, alpha(LAV, left), RIBBON, false);
        for (int k = 0; k < 2; k++) {
            float h = 2.4f * p * mix(1.9f - 0.3f * k, 1.0f - 0.35f * k, shut) * (1 - 0.92f * crush), a = (k == 0 ? 1 : -1) * t * 0.22f + k * PI / 4, c = cos(a) * h, s = sin(a) * h;
            for (int y = -1; y < 2; y += 2) {
                for (int i = 0; i < 4; i++) {
                    float x0 = i == 0 ? c : i == 1 ? -s : i == 2 ? -c : s, z0 = i == 0 ? s : i == 1 ? c : i == 2 ? -s : -c, x1 = i == 0 ? -s : i == 1 ? -c : i == 2 ? s : c, z1 = i == 0 ? c : i == 1 ? -s : i == 2 ? -c : s;
                    line(m, x0, y * h * 0.8f, z0, x1, y * h * 0.8f, z1, 0.14f * p + 0.02f, alpha(k == 0 ? WHITE : LAV, 1 - crush * crush), RIBBON, false);
                    if (y > 0) { line(m, x0, -h * 0.8f, z0, x0, h * 0.8f, z0, 0.14f * p + 0.02f, alpha(k == 0 ? PALE : LAV, 1 - crush * crush), RIBBON, false); face(m, x0, -h * 0.8f, z0, x1, -h * 0.8f, z1, x1, h * 0.8f, z1, x0, h * 0.8f, z0, alpha(DEEP, 0.1f + 0.3f * shut * (1 - crush)), alpha(LAV, 0.12f * shut * (1 - crush))); }
                }
            }
        }
        if (crush > 0) {
            float f = clamp((e - 0.6f) / 0.4f), r = 4.2f * p * ease(f * 2);
            line(m, 0, -r * 0.8f, 0, 0, r * 1.2f, 0, 0.3f * p * (1 - f), alpha(DAWN, 1 - f * f), SOFT, false);
            line(m, 0, -r * 0.8f, 0, 0, r * 1.2f, 0, 0.08f * p * (1 - f), alpha(WHITE, 1 - f), RIBBON, false);
            m.facing(0, 0, 0, S);
            line(m, -S[3] * r * 0.6f, 0.45f * p, -S[5] * r * 0.6f, S[3] * r * 0.6f, 0.45f * p, S[5] * r * 0.6f, 0.22f * p * (1 - f), alpha(DAWN, 1 - f * f), SOFT, false);
            ripple(m, 0, 0, 0, 0, 1, 0, 3 * p, f, PALE); sparks(m, 0, 0, 0, 2.6f * p, f, 14, 8, WHITE, DAWN);
        }
        square(m, 0, -1.0f, 0, 0, 1, 0, 1.8f * p * shut, t * 0.1f, alpha(DEEP, 0.5f), LAV, left);
    }

    // ------------------------------------------------------------------ Langris: Archangel's Crash
    /** A sweep of the hand, and one great sphere drives down the line, leaving round holes cut out of the air behind it. */
    private static void crash(MagicMesh m, float t, float dur, float len, float p) {
        float go = smooth((t - 3) / (dur - 6)), born = ease(t / 3), left = 1 - smooth((t - dur + 3) / 3), r = 0.82f * p * born, x = mix(2.6f, len, go);
        sweep(m, 1.8f, 0, 0, 1.35f, 3.6f, -0.4f, clamp(t / 4), 1 - smooth((t - 4) / 3), CYAN);
        for (int i = 0, n = m.some(7, 4); i < n; i++) {                                   // what it has taken: clean circles
            float q = 3 + (len - 3) * i / n; if (q > x - r) continue;
            float age = clamp((t - 3 - (dur - 6) * i / n) / 9);
            hoopLine(m, q, 0, 0, 1, 0, 0, r * (1.05f - 0.25f * age), r * (1.05f - 0.25f * age), i, 1, 14, 0.14f * p * (1 - age) + 0.01f, alpha(CYAN, (1 - age) * left), SOFT);
            hoopLine(m, q, 0, 0, 1, 0, 0, r * (0.95f - 0.25f * age), r * (0.95f - 0.25f * age), i, 1, 14, 0.035f, alpha(NIGHT, (1 - age) * left), RIBBON);
        }
        if (go > 0.05f) for (int k = 0; k < 4; k++) { float a = k * PI / 2 + PI / 4; line(m, 2.4f, sin(a) * r * 0.95f, cos(a) * r * 0.95f, x - r * 0.4f, sin(a) * r * 0.95f, cos(a) * r * 0.95f, 0.05f * p, alpha(k % 2 == 0 ? WHITE : CYAN, 0.8f * left), RIBBON, false); }
        eraser(m, x, 0.05f, 0, r, t, 12, left);
        for (int i = 0; i < 2; i++) eraser(m, x - 0.7f * (i + 1) * p, (0.9f - 0.3f * i) * p * (i == 0 ? 1 : -1), (i == 0 ? -1 : 1) * 1.15f * p, 0.2f * p * born, t + i * 9, 0, left);
    }

    /** The end of the line: the sphere swells past the foe, then takes everything into one point. */
    private static void crashEnd(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), grow = ease(e / 0.3f), eat = smooth((e - 0.45f) / 0.3f), r = 1.45f * p * grow * (1 - eat);
        eraser(m, 0, 0.3f, 0, r, t, 16, 1 - smooth((e - 0.7f) / 0.1f));
        float shell = clamp((e - 0.3f) / 0.45f);
        for (int k = 0; k < 3; k++) if (shell > 0 && shell < 1) hoopLine(m, 0, 0.3f, 0, k == 0 ? 0 : k == 1 ? 1 : 0.4f, k == 0 ? 1 : 0.3f, k == 2 ? 1 : 0, 2.9f * p * (1 - ease(shell)) + 0.05f, 2.9f * p * (1 - ease(shell)) + 0.05f, t * 0.3f + k, 1, 16, 0.08f * p, alpha(k == 1 ? WHITE : CYAN, sin(PI * shell)), RIBBON);
        float h = (e - 0.7f) / 0.3f;
        if (h > 0) { m.light(0, 0.3f, 0, 1.8f * p * (1 - h), CYAN, 1 - h); ripple(m, 0, -0.9f, 0, 0, 1, 0, 3.2f * p, h, CYAN);
            for (int i = 0, n = m.some(16, 8); i < n; i++) square(m, way(i, n, 0) * 2.6f * p * ease(h), 0.3f + way(i, n, 1) * 2 * p * ease(h), way(i, n, 2) * 2.6f * p * ease(h), way(i, n, 0), 0.4f, way(i, n, 2), 0.2f * p * (1 - h), i + h * 5, NIGHT, CYAN, 1 - h); }
        m.sign(SOFT, false, 0, -0.96f, 0, 0, 1, 0, 2.2f * p * grow, 0, alpha(NIGHT, 0.6f * (1 - smooth((e - 0.6f) / 0.4f))));
    }

    // ------------------------------------------------------------------ Langris: Archangel's Annihilation (one stroke)
    /** A choir of spheres at the shoulders, a great sweep, and a scythe of erasing space as wide as a house rushes out with a train of spheres behind it. */
    private static void annihilation(MagicMesh m, float t, float dur, float len, float p) {
        float go = smooth((t - 2) / (dur - 4)), born = ease(t / 2.5f), left = 1 - smooth((t - dur + 3) / 3), x = mix(2.4f, len, go), w = 1.75f * p * born;
        sweep(m, 1.9f, 0.2f, 0, 1.6f, 3.4f, -0.2f, clamp(t / 4), 1 - smooth((t - 4) / 3), CYAN);
        for (int i = 0, n = m.some(4, 3); i < n; i++) { float a = PI * (0.08f + 0.84f * i / (n - 1f)), q = 2.0f + 0.3f * sin(t * 0.6f + i); eraser(m, 0.6f - 0.3f * go, sin(a) * q * 0.9f, cos(a) * q, 0.2f * born, t + i * 7, 0, left * (1 - smooth((t - 5) / 4))); }
        for (int o = 0; o < 2; o++) {                                                       // the scythe: a crescent lying almost flat, horns back, and its echo
            for (int i = 0; i <= 18; i++) { float f = i / 18f, a = mix(-1.4f, 1.4f, f); X[i] = x - (1 - cos(a)) * 1.7f * p - o * 1.3f * p; Y[i] = ((cos(a) - 0.55f) * 2.3f + sin(a) * 0.45f) * p * born; Z[i] = sin(a) * w * 1.4f * (1 - 0.18f * o); W[i] = (float) Math.pow(Math.max(0, sin(PI * f)), 0.9f) * p * (o == 0 ? 0.58f : 0.24f) * born + 0.01f; }
            slab(m, 19, o == 0 ? BLACK : NIGHT, o == 0 ? WHITE : CYAN, left * (o == 0 ? 1 : 0.7f));
        }
        for (int i = 0; i < 19; i++) { float a = mix(-1.4f, 1.4f, i / 18f); m.point(x + 0.2f - (1 - cos(a)) * 1.7f * p, ((cos(a) - 0.55f) * 2.3f + sin(a) * 0.45f) * p * born + 0.55f * p * cos(a), sin(a) * w * 1.4f, 0.09f * p * born * cos(a * 0.8f), alpha(CYAN, left)); } m.ribbon(RIBBON, false, 0, 0.5f);
        for (int i = 0; i < 3; i++) { float q = x - (1.4f + 1.7f * i) * p; if (q > 2.2f) eraser(m, q, 0.1f + 0.3f * sin(t * 0.9f + i * 2), 0.35f * cos(t * 0.9f + i * 2), (0.62f - 0.14f * i) * p, t + i * 13, i == 0 ? 4 : 0, left); }
        for (int k = -1; k < 2; k += 2) if (go > 0.05f) line(m, 2.4f, 0, k * w * 0.7f, x - 1.5f * p, 0, k * w * 1.25f, 0.06f * p, alpha(CYAN, left), RIBBON, false);
    }

    /** The finish: a sun of nothing with six spheres falling into it, then a star-shaped hole in the world. */
    private static void annihilationEnd(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), fall = smooth(e / 0.5f), grow = ease(e / 0.35f), eat = smooth((e - 0.52f) / 0.18f);
        eraser(m, 0, 0.8f, 0, 1.6f * p * grow * (1 - eat), t, 14, 1 - smooth((e - 0.65f) / 0.1f));
        for (int i = 0, n = m.some(6, 4); i < n; i++) { float a = i * TAU / n + 4 * fall, q = 3.2f * p * (1 - fall) + 0.3f; if (e < 0.52f) eraser(m, cos(a) * q, 0.8f + 1.2f * p * (1 - fall) * sin(a * 2), sin(a) * q, 0.3f * p, t + i * 5, 0, 1 - smooth((e - 0.4f) / 0.12f)); }
        float h = (e - 0.62f) / 0.38f;
        if (h > 0 && h < 1) {
            float r = 4.2f * p * ease(h * 2), k = 1 - h;
            for (int i = 0; i < 6; i++) {
                float ax = i < 2 ? 1 : 0, ay = i >= 2 && i < 4 ? 1 : 0, az = i >= 4 ? 1 : 0, s = i % 2 == 0 ? 1 : -1;
                for (int o = 0; o < 3; o++) { m.point(0, 0.8f, 0, p * (o == 0 ? 0.55f : o == 1 ? 0.34f : 0.24f) * k, alpha(o == 0 ? CYAN : o == 1 ? WHITE : BLACK, k * 1.5f)); m.point(ax * s * r, 0.8f + ay * s * r, az * s * r, 0.01f, alpha(o == 0 ? CYAN : o == 1 ? WHITE : BLACK, k)); m.ribbon(SOFT, false, 0, 0.5f); }
            }
            ripple(m, 0, -0.9f, 0, 0, 1, 0, 4.5f * p, h, CYAN); ripple(m, 0, 0.8f, 0, 0.3f, 0.4f, 0.85f, 3.6f * p, h * 1.3f, WHITE);
            for (int i = 0, n = m.some(18, 8); i < n; i++) square(m, way(i, n, 0) * 3.6f * p * ease(h), 0.8f + way(i, n, 1) * 2.4f * p * ease(h) - h * h, way(i, n, 2) * 3.6f * p * ease(h), way(i, n, 0), 0.4f, way(i, n, 2), 0.28f * p * k, i + h * 6, NIGHT, CYAN, k);
        }
        m.sign(SOFT, false, 0, -0.96f, 0, 0, 1, 0, 3 * p * grow, 0, alpha(NIGHT, 0.55f * (1 - smooth((e - 0.6f) / 0.4f))));
    }

    // ------------------------------------------------------------------ Langris: Spatial Auto-Guard
    /** Five small spheres circle you on their own; now and then one darts out to take something from the air. */
    private static void autoGuard(MagicMesh m, float t, float dur, float r) {
        float born = ease(t / 10), left = 1 - smooth((t - dur + 12) / 12), q = 1.35f * r;
        int n = m.some(5, 4);
        for (int i = 0; i < n; i++) {
            float a = i * TAU / n + t * 0.13f, beat = t / 26 + i * 0.37f, f = frac(beat), dart = i == (int) Math.floor(beat) % n || f < 0.3f ? (float) Math.pow(Math.max(0, sin(PI * clamp(f / 0.3f))), 2) : 0;
            float d = q * born + 2.2f * r * dart, y = 0.85f + 0.5f * sin(a * 2 + i * 1.3f) * (1 - dart);
            for (int k = 0; k <= 7; k++) { float b = a - (7 - k) * 0.13f, v = k / 7f; m.point(cos(b) * d, 0.85f + 0.5f * sin(b * 2 + i * 1.3f) * (1 - dart), sin(b) * d, 0.11f * v, alpha(CYAN, left * v * born)); } m.ribbon(SOFT, false, 0, 0.5f);
            eraser(m, cos(a) * d, y, sin(a) * d, 0.3f * born, t + i * 11, 3, left);
            if (dart > 0.35f) { line(m, cos(a) * q, y, sin(a) * q, cos(a) * d, y, sin(a) * d, 0.035f, alpha(CYAN, dart * left), RIBBON, false); square(m, cos(a) * (d + 0.5f), y, sin(a) * (d + 0.5f), cos(a), 0, sin(a), 0.35f * dart, t * 0.3f, NIGHT, CYAN, dart * left); }
        }
        hoopLine(m, 0, 0.05f, 0, 0, 1, 0, q * born, q * born, t * 0.04f, 1, 6, 0.05f, alpha(CYAN, 0.9f * left), RIBBON);
        hoopLine(m, 0, 0.04f, 0, 0, 1, 0, q * 1.18f * born, q * 1.18f * born, -t * 0.03f, 1, 6, 0.03f, alpha(WHITE, 0.7f * left), RIBBON);
        float s = t / 12; if (t < 12) { ripple(m, 0, 0.2f, 0, 0, 1, 0, 4 * r, s, CYAN); sparks(m, 0, 1, 0, 2.5f, s, 16, 3, WHITE, CYAN); }
    }

    // ------------------------------------------------------------------ Langris: Archangel Shootdown
    /** Three spheres wound round each other, shot down the line like one bullet, trailing three threads. */
    private static void shootdown(MagicMesh m, float t, float dur, float len, float p) {
        float x = mix(1.8f, len, t / dur), born = ease(t / 2), left = 1 - smooth((t - dur + 2) / 2);
        sweep(m, 1.8f, 0, 0, 1.2f, -2.2f, 1.2f, clamp(t / 3), 1 - smooth((t - 3) / 2), CYAN);
        for (int i = 0; i < 3; i++) {
            float a = i * TAU / 3 + t * 0.85f, q = (2.0f + 3.0f * t / dur) * p * born;
            for (int k = 0; k <= 10; k++) { float v = k / 10f, b = a - (10 - k) * 0.5f, s = mix(1.8f, x, v); m.point(s, sin(b) * q * (0.55f + 0.45f * v), cos(b) * q * (0.55f + 0.45f * v), (0.3f + 0.55f * v) * p, alpha(i == 0 ? WHITE : CYAN, left * (0.45f + 0.55f * v))); } m.ribbon(SOFT, false, 0, 0.5f);
            eraser(m, x, sin(a) * q, cos(a) * q, 1.05f * p * born, t + i * 8, 2, left);
        }
        hoopLine(m, x - 0.3f, 0, 0, 1, 0, 0, 2.0f * p * born, 2.0f * p * born, t * 0.5f, 1, 3, 0.09f, alpha(PALE, left), RIBBON);
        for (int i = 0; i < 4; i++) {                                                     // rings left hanging in the air, the first one round the hand
            float at = i * 4, age = (t - at) / 15; if (age <= 0 || age >= 1) continue;
            float q = mix(1.9f, len, at / dur), rr = p * (2.0f + 2.4f * ease(age));
            hoopLine(m, q, 0, 0, 1, 0, 0, rr, rr, i, 1, 16, 0.4f * p * (1 - age), alpha(CYAN, 1 - age * age), SOFT);
            hoopLine(m, q, 0, 0, 1, 0, 0, rr, rr, i, 1, 16, 0.11f * p * (1 - age), alpha(WHITE, 1 - age * age), RIBBON);
        }
    }

    /** It bursts: the three spring apart into a dome of erasing, and the gold of a blessing is pulled off the foe and unmade. */
    private static void shootdownEnd(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), out = ease(e / 0.4f), back = smooth((e - 0.6f) / 0.4f), r = p * out;
        for (int i = 0; i < 3; i++) { float a = i * TAU / 3 + t * 0.2f; eraser(m, cos(a) * r, 0.2f + (i == 0 ? 1.7f : 0.4f) * p * out, sin(a) * r, 0.6f * p * (1 - back), t + i * 6, 4, 1 - back); }
        line(m, 0, -0.9f, 0, 0, 2.3f * p * out, 0, 0.35f * p * (1 - back), alpha(CYAN, 1 - back), SOFT, false);
        for (int k = 0; k < 3; k++) hoopLine(m, 0, -0.9f + 1.5f * k * out, 0, 0, 1, 0, r * (1.25f - 0.2f * k * k * 0.6f), r * (1.25f - 0.2f * k * k * 0.6f), t * 0.1f * (k - 1), 1, 16, 0.05f * p * (1 - back) + 0.008f, alpha(k == 1 ? WHITE : CYAN, 1 - back), RIBBON);
        for (int i = 0, n = m.some(10, 5); i < n; i++) {                                  // the blessing, stripped
            float f = clamp((t - 3 - i * 0.5f) / (0.5f * dur)), a = i * 2.39996f; if (f <= 0 || f >= 1) continue;
            float q = mix(0.2f, 1.1f * p, ease(f));
            square(m, cos(a) * q, -0.3f + 2.3f * f, sin(a) * q, cos(a), 0, sin(a), 0.14f * (1 - f), a + f * 8, DAWN, f > 0.6f ? NIGHT : WHITE, 1 - f * f);
        }
        ripple(m, 0, -0.9f, 0, 0, 1, 0, 1.8f * p, e * 1.6f, CYAN);
        if (e < 0.3f) m.light(0, 0.1f, 0, 1.4f * p, CYAN, 1 - e / 0.3f);
    }

    // ------------------------------------------------------------------ Langris: Archangel Destruction (one of five seekers)
    /** A sphere with a halo climbs from the shoulder and falls on its foe. */
    private static void destruction(MagicMesh m, float t, float dur, float len, float p) {
        float go = smooth(t / (dur - 1)), born = ease(t / 2), left = 1 - smooth((t - dur + 2) / 2), high = 1.5f + 1.2f * rnd(Math.round(len * 7), 3), side = (rnd(Math.round(len * 13), 5) - 0.5f) * 2.5f;
        for (int k = 0; k <= 12; k++) { float v = k / 12f, f = Math.max(0, go - (1 - v) * 0.35f); m.point(mix(0.9f, len, f), sin(PI * f) * high + 0.3f * (1 - f), sin(PI * f) * side + 0.9f * (1 - f), 0.42f * v, alpha(k > 9 ? WHITE : CYAN, left * v * born)); }
        m.ribbon(SOFT, false, 0, 0.5f);
        float x = mix(0.9f, len, go), y = sin(PI * go) * high + 0.3f * (1 - go), z = sin(PI * go) * side + 0.9f * (1 - go), r = 1.3f * p * born * smooth(len(x - m.eye(0), y - m.eye(1), z - m.eye(2)) / 3);
        eraser(m, x, y, z, r, t, 3, left);
        hoopLine(m, x, y + r * 1.75f, z, 0.25f, 1, 0, r * 1.05f, r * 1.05f, t * 0.3f, 1, 12, r * 0.16f, alpha(DAWN, left), SOFT);                // the halo
        hoopLine(m, x, y + r * 1.75f, z, 0.25f, 1, 0, r * 1.05f, r * 1.05f, t * 0.3f, 1, 12, r * 0.06f, alpha(WHITE, left), RIBBON);
        for (int s = -1; s < 2; s += 2) for (int k = 0; k < 3; k++) line(m, x, y, z + s * r * 0.9f, x - r * (0.9f + 0.4f * k), y + r * (1.0f - 0.75f * k), z + s * r * (2.6f - 0.45f * k), r * 0.13f, alpha(k == 0 ? WHITE : CYAN, left), RIBBON, false);
    }

    private static void destructionEnd(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), k = Math.max(1.5f, p * 4f);
        eraser(m, 0, 0.1f, 0, k * 0.85f * ease(e / 0.25f) * (1 - 0.8f * smooth((e - 0.4f) / 0.55f)), t, 6, 1 - smooth((e - 0.82f) / 0.14f));
        float up = ease(e / 0.4f) * (1 - smooth((e - 0.8f) / 0.2f));
        line(m, 0, 0, 0, 0, k * 2.4f * ease(e / 0.4f), 0, 0.3f * up, alpha(CYAN, up), SOFT, false); line(m, 0, 0, 0, 0, k * 1.6f * ease(e / 0.4f), 0, 0.7f * up, alpha(CYAN, 0.5f * up), SOFT, false); line(m, 0, 0, 0, 0, k * 2.4f * ease(e / 0.4f), 0, 0.08f * up, alpha(WHITE, up), RIBBON, false);
        hoopLine(m, 0, 0.1f + 1.4f * e, 0, 0, 1, 0, k * (0.6f + e), k * (0.6f + e), 0, 1, 14, 0.09f * (1 - e), alpha(DAWN, 1 - e), SOFT);
        if (e < 0.75f) for (int i = 0; i < 4; i++) { float a = i * PI / 2 + PI / 4, f = e / 0.75f; square(m, cos(a) * k * (0.4f + 1.4f * ease(f)), 0.1f + sin(a) * k * (0.4f + 1.4f * ease(f)), 0, 0, 0, 1, 0.22f * (1 - f), f * 3, NIGHT, CYAN, 1 - f); }
        sparks(m, 0, 0.1f, 0, k * 1.6f, e, 10, 4, WHITE, CYAN);
    }

    // ------------------------------------------------------------------ Finral: Gate Strike
    /** A slit of a gate stands open behind the foe and a long blade of folded space lunges out of it, through and past. From the gate towards the foe. */
    private static void strike(MagicMesh m, float t, float dur, float len, float p) {
        float open = ease(t / 3), left = 1 - smooth((t - dur + 3) / 3), out = ease((t - 2) / 3) * (1 - 0.6f * smooth((t - 0.65f * dur) / (0.3f * dur)));
        gate(m, -0.1f, 0.1f, 0, 1, 0, 1.0f * p * open * left, 1.9f * p * open, t, 1, left, LAV);
        float tip = (len + 2.6f * p) * out;
        for (int i = 0; i <= 10; i++) { float f = i / 10f, w = f < 0.75f ? 0.65f + 0.35f * f / 0.75f : (1 - f) * 4; X[i] = tip * f; Y[i] = 0.04f * sin(f * 14 + t) * (1 - f); Z[i] = 0; W[i] = w * p * 0.4f + 0.004f; }
        slab(m, 11, NIGHT, WHITE, left);
        for (int i = 0; i <= 10; i++) { m.point(X[i], Y[i], Z[i], W[i] * 2.2f, alpha(LAV, 0.4f * left)); } m.ribbon(SOFT, false, 0, 0.5f);
        for (int s = -1; s < 2; s += 2) line(m, tip * 0.15f, s * 0.75f * p, 0, tip * 0.8f, s * 0.22f * p, 0, 0.04f, alpha(PALE, left * out), RIBBON, false);
        if (out > 0.5f) m.sprite(SPARK, true, tip, 0, 0, 0.8f * p * left, t * 0.3f, alpha(WHITE, left));
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float a = i * 2.39996f, f = clamp((t - 1 - i * 0.2f) / (0.7f * dur)), q = (1.1f + 1.3f * ease(f)) * p; if (f > 0 && f < 1) square(m, -0.1f + 0.5f * rnd(i, 2), 0.1f + sin(a) * q * 1.3f, cos(a) * q, 1, 0, 0, 0.16f * p * (1 - f), a + f * 4, NIGHT, LAV, 1 - f); }
    }

    /** The cut that comes through the body: one long slash across it, the halves a finger apart. */
    private static void strikeCut(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), run = ease(e / 0.18f), left = 1 - smooth((e - 0.65f) / 0.35f);
        m.facing(0, 0, 0, S);
        float r = 3.9f * p;
        for (int c = 0; c < 2; c++) {
            float du = c == 0 ? 0.65f : -0.65f, dv = c == 0 ? 0.76f : 0.76f, rr = c == 0 ? r : r * 0.8f, go = c == 0 ? run : ease((e - 0.12f) / 0.2f);
            if (go <= 0) continue;
            for (int i = 0; i <= 10; i++) { float f = i / 10f, u = mix(-rr, mix(-rr, rr, go), f); float w = Math.max(0, 1 - (u / rr) * (u / rr)); X[i] = S[3] * u * du + S[6] * u * dv + S[0] * 0.5f; Y[i] = 0.9f * p + S[7] * u * dv + S[1] * 0.5f; Z[i] = S[5] * u * du + S[8] * u * dv + S[2] * 0.5f; W[i] = w * p * 0.62f * (c == 0 ? 1 : 0.75f) + 0.004f; }
            slab(m, 11, NIGHT, WHITE, left);
        }
        float h = (e - 0.15f) / 0.7f;
        if (h > 0 && h < 1) { sparks(m, 0, 0, 0, 2.4f * p, h, 18, 7, WHITE, LAV);
            for (int i = 0, n = m.some(8, 4); i < n; i++) { float s = i % 2 == 0 ? 1 : -1, q = (rnd(i, 3) - 0.5f) * r; square(m, S[3] * (q * 0.8f - s * 0.6f * h * p * 2), q * 0.6f + s * 0.8f * h * p * 2 - h * h, S[5] * (q * 0.8f - s * 0.6f * h * p * 2), S[0], S[1], S[2], 0.2f * p * (1 - h), i + h * 6, NIGHT, PALE, 1 - h); } }
        if (e < 0.3f) m.light(0, 0, 0, 1.2f * p, PALE, 1 - e / 0.3f);
    }

    // ------------------------------------------------------------------ Finral: Gate Swap (sent from each to the other)
    /** A flat gate drops over one body from crown to feet and its likeness flies over in a wide arc to where the other stood, rising out of the floor there. Two casts make the crossing. */
    private static void swap(MagicMesh m, float t, float dur, float len, float p) {
        float e = clamp(t / dur), take = smooth(e / 0.35f), fly = smooth((e - 0.15f) / 0.55f), land = smooth((e - 0.6f) / 0.3f), left = 1 - smooth((e - 0.85f) / 0.15f);
        float r = 1.25f * p;
        if (e < 0.5f) {                                                                    // taken
            float y = mix(1.5f, -1.0f, take);
            swapRing(m, 0, y, r * (1 - smooth((e - 0.35f) / 0.15f)), t, 1);
        }
        if (e > 0.5f) swapRing(m, len, mix(-1.0f, 1.5f, land), r * ease((e - 0.5f) / 0.12f), -t, left);
        if (fly > 0 && left > 0) {                                                          // the way over
            for (int i = 0; i <= 20; i++) { float v = i / 20f, f = clamp(fly - (1 - v) * 0.6f), bend = sin(PI * f); X[i] = len * f; Y[i] = 2.0f * bend; Z[i] = 2.2f * bend; W[i] = 0.5f * p * v * (1 - 0.6f * smooth((e - 0.7f) / 0.3f)) + 0.005f; }
            slab(m, 21, DEEP, PALE, left);
            for (int i = 0; i <= 20; i++) m.point(X[i], Y[i], Z[i], W[i] * 2.4f, alpha(ROSE, 0.45f * left * i / 20f)); m.ribbon(SOFT, false, 0, 0.5f);
        }
        float b = sin(PI * fly);
        if (fly > 0 && fly < 1) { gate(m, len * fly, 2.0f * b, 2.2f * b, -1, 0, 0.75f * p, 1.35f * p, t, 1, 1, ROSE);
            for (int k = 1; k < 3; k++) { float f = clamp(fly - 0.09f * k), c = sin(PI * f); square(m, len * f, 2.0f * c, 2.2f * c, 1, 0, 0, 0.35f * p * (1 - 0.3f * k), t * 0.3f + k, NIGHT, LAV, 1 - 0.3f * k); } }
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float a = i * 2.39996f + t * 0.25f, f = frac(e * 2 + rnd(i, 2)); square(m, (i % 2 == 0 || e < 0.5f ? 0 : len) + cos(a) * r, -1 + 2.4f * f, sin(a) * r, cos(a), 0, sin(a), 0.11f * sin(PI * f), a, NIGHT, i % 3 == 0 ? ROSE : LAV, left); }
    }

    private static void swapRing(MagicMesh m, float x, float y, float r, float t, float left) {
        if (r < 0.05f || left < 0.03f) return;
        m.sign(SOFT, false, x, y, 0, 0, 1, 0, r * 1.15f, 0, alpha(NIGHT, 0.75f * left));
        hoopLine(m, x, y, 0, 0, 1, 0, r, r, t * 0.3f, 1, 16, 0.17f, alpha(LAV, left), SOFT);
        hoopLine(m, x, y, 0, 0, 1, 0, r, r, t * 0.3f, 1, 16, 0.05f, alpha(WHITE, left), RIBBON);
        hoopLine(m, x, y, 0, 0, 1, 0, r * 1.25f, r * 1.25f, -t * 0.2f, 0.7f, 4, 0.04f, alpha(ROSE, left), RIBBON);
        hoopLine(m, x, -0.97f, 0, 0, 1, 0, r * 1.2f, r * 1.2f, t * 0.1f, 1, 4, 0.04f, alpha(PALE, left), RIBBON);
    }

    // ------------------------------------------------------------------ Finral: Dimension Collapse
    /** A map of the floor in lines of light that sags into the middle, a cage of space folding down over it, blocks dragged along. */
    private static void collapse(MagicMesh m, float t, float dur, float r) {
        float born = ease(t / 8), pull = smooth((t - 6) / 36), left = 1 - smooth((t - 44) / 5);
        m.sign(SOFT, false, 0, 0.02f, 0, 0, 1, 0, r * born * 1.1f, 0, alpha(NIGHT, (0.45f + 0.35f * pull) * left));
        for (int axis = 0; axis < 2; axis++) for (int k = -3; k <= 3; k++) {              // the grid sags inward
            float a = k * r / 3.6f, half = (float) Math.sqrt(Math.max(0, r * r - a * a));
            for (int i = 0; i <= 12; i++) {
                float b = (i / 6f - 1) * half * born, x = axis == 0 ? a : b, z = axis == 0 ? b : a, d = len(x, z, 0) / r, q = 1 - pull * (1 - d * 0.55f) * 0.85f, tw = pull * pull * 1.6f * (1 - d), c = cos(tw), s = sin(tw);
                m.point((x * c - z * s) * q, 0.07f, (x * s + z * c) * q, 0.07f + 0.05f * pull, alpha((k & 1) == 0 ? LAV : PALE, left));
            }
            m.ribbon(RIBBON, false, 0, 0.5f);
        }
        float cage = mix(1.25f, 0.18f, pull) * r, a = pull * pull * 3, high = mix(0.9f * r, 0.35f, pull);
        for (int k = 0; k < 3; k++) {                                                       // three square frames folding down, each turned against the last
            float h = cage * (1 - 0.18f * k), y = high * k / 2 + 0.1f, turn = a * (k % 2 == 0 ? 1 : -1) + k * PI / 6;
            square(m, 0, y, 0, 0, 1, 0, h * 0.72f, turn, k == 2 ? alpha(DEEP, 0.5f) : 0, k == 1 ? WHITE : LAV, born * left);
            for (int i = 0; i < 4; i++) { float g = turn + PI / 4 + i * PI / 2, g2 = -a + PI / 4 + i * PI / 2 + (k + 1) * PI / 6; if (k < 2) { float h2 = cage * (1 - 0.18f * (k + 1)), y2 = high * (k + 1) / 2 + 0.1f; line(m, cos(g) * h, y, sin(g) * h, cos(g2) * h2, y2, sin(g2) * h2, 0.09f, alpha(DEEP, born * left), RIBBON, false); if (i % 2 == 0) face(m, cos(g) * h, y, sin(g) * h, cos(g + PI / 2) * h, y, sin(g + PI / 2) * h, cos(g2 + PI / 2) * h2, y2, sin(g2 + PI / 2) * h2, cos(g2) * h2, y2, sin(g2) * h2, alpha(NIGHT, 0.35f * born * left), alpha(LAV, 0.18f * born * left)); } }
        }
        for (int i = 0, n = m.some(28, 12); i < n; i++) {                                 // the world dragged in
            float ang = i * 2.39996f, start = rnd(i, 2) * 0.45f, f = clamp((t / 44 - start) / (1 - start)), q = r * (0.35f + 0.65f * rnd(i, 3)) * (1 - f * f), y = 0.2f + (0.3f + 2.2f * rnd(i, 4)) * sin(PI * Math.min(1, f * 0.8f + 0.1f)), tw = ang + 2.5f * f * f;
            if (f > 0 && f < 1) { cube(m, cos(tw) * q, y, sin(tw) * q, (0.09f + 0.13f * rnd(i, 5)) * (1 - 0.6f * f), tw + t * 0.1f, NIGHT, DEEP, i % 3 == 0 ? LAV : 0); line(m, cos(tw) * q, y, sin(tw) * q, cos(tw - 0.35f) * (q + 0.8f * f), y, sin(tw - 0.35f) * (q + 0.8f * f), 0.03f, alpha(PALE, f * left), RIBBON, false); }
        }
        eraserCore(m, 0, 1.0f, 0, 0.9f * smooth((t - 12) / 30) * left, t);
        for (int k = 0; k < 2; k++) { float f = frac(t / 16 + k * 0.5f); hoopLine(m, 0, 0.1f, 0, 0, 1, 0, r * (1 - f) * born, r * (1 - f) * born, k, 1, 4, 0.08f, alpha(LAV, sin(PI * f) * left), RIBBON); }
    }

    /** The dark knot everything is folded into: a gate seen from every side. */
    private static void eraserCore(MagicMesh m, float x, float y, float z, float r, float t) {
        if (r < 0.05f) return;
        m.halo(x, y, z, r, r * 2.2f, alpha(LAV, 0.4f));
        m.orb(MOON, false, x, y, z, r, t * 0.05f, NIGHT, EVEN, 8);
        m.orb(GALAXY, true, x, y, z, r * 1.02f, -t * 0.06f, alpha(PALE, 0.8f), EVEN, 8);
        for (int k = 0; k < 3; k++) hoopLine(m, x, y, z, sin(t * 0.1f + k * 2.1f), 0.7f, cos(t * 0.13f + k * 2.1f), r * 1.45f, r * 1.45f, t * 0.3f, 1, 4, 0.04f, alpha(k == 0 ? WHITE : LAV, 1), RIBBON);
    }

    /** The fold shuts: a black cube as tall as a tree snaps to nothing, white seams shoot out six ways, square rings run over the floor. */
    private static void collapseShut(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), in = smooth(e / 0.16f), h = clamp((e - 0.16f) / 0.6f);
        if (e < 0.17f) {
            float s = 1.9f * p * (1 - in * 0.93f);
            cube(m, 0, 0.6f, 0, s, t * 0.25f, BLACK, NIGHT, 0);
            for (int k = 0; k < 2; k++) square(m, 0, 0.6f, 0, k == 0 ? 0 : 1, k == 0 ? 1 : 0, 0, s * 1.5f, t * 0.2f, 0, k == 0 ? WHITE : LAV, 1);
        }
        if (h > 0 && h < 1) {
            float r = 2.3f * p * ease(h * 1.8f), k = 1 - h * h * h;
            for (int i = 0; i < 6; i++) {
                float ax = i < 2 ? 1 : 0, ay = i >= 2 && i < 4 ? 1 : 0, az = i >= 4 ? 1 : 0, s = i % 2 == 0 ? 1 : -1, rr = i == 2 ? r * 1.4f : i == 3 ? 1.5f : r;
                X[0] = 0; Y[0] = 0.6f; Z[0] = 0; W[0] = p * 0.36f * k; X[1] = ax * s * rr * 0.5f; Y[1] = 0.6f + ay * s * rr * 0.5f; Z[1] = az * s * rr * 0.5f; W[1] = p * 0.22f * k; X[2] = ax * s * rr; Y[2] = 0.6f + ay * s * rr; Z[2] = az * s * rr; W[2] = 0.01f;
                slab(m, 3, NIGHT, i % 2 == 0 ? WHITE : LAV, k * 1.6f);
            }
            for (int i = 0; i < 3; i++) { float f = clamp(h * 1.4f - 0.2f * i); if (f > 0 && f < 1) square(m, 0, -0.25f + 0.04f * i, 0, 0, 1, 0, 2.2f * p * ease(f), PI / 4 * i, 0, i == 1 ? WHITE : LAV, 1 - f); }
            for (int i = 0, n = m.some(26, 12); i < n; i++) { float d = 2.3f * p * ease(h) * (0.6f + 0.6f * rnd(i, 1)); cube(m, way(i, n, 0) * d, 0.6f + way(i, n, 1) * d * 0.8f - 2 * p * h * h, way(i, n, 2) * d, p * (0.05f + 0.07f * rnd(i, 2)) * (1 - h * h), i + h * 6, NIGHT, DEEP, i % 3 == 0 ? LAV : 0); }
            sparks(m, 0, 0.6f, 0, 2.5f * p, h, 24, 5, WHITE, LAV);
            m.light(0, 0.6f, 0, 1.6f * p, PALE, clamp(1 - h * 4));
        }
    }

    // ------------------------------------------------------------------ Crevice Men
    /** A crack runs out along the floor and opens like jaws: two jagged walls of night stand up on either side of the line. From the hand along the line. */
    private static void crevice(MagicMesh m, float t, float dur, float len, float p) {
        float run = ease(t / (0.35f * dur)), rise = ease((t - 1) / (0.3f * dur)), shut = smooth((t - 0.68f * dur) / (0.3f * dur)), left = 1 - smooth((t - dur + 3) / 3);
        float floor = -1.45f, end = mix(1.6f, len, run), w = 0.75f * p;
        for (int i = 0; i <= 14; i++) { float f = i / 14f; m.point(mix(1.2f, end, f), floor + 0.03f, 0.16f * sin(i * 7.3f), w * 0.9f * (1 - shut) * Math.min(1, 0.3f + 3 * (1 - f)), alpha(BLACK, left)); }
        m.blade(SOFT, false, 0, 0.5f, 0, 0, 1);
        int n = Math.max(8, m.some(14, 8));
        for (int s = -1; s < 2; s += 2) {
            for (int i = 0; i < n; i++) {                                                  // jagged teeth of wall
                float f = i / (float) n, x0 = mix(1.3f, len, f), x1 = mix(1.3f, len, (i + 1.15f) / n); if (x0 > end) continue;
                float grow = ease((t - 1 - 0.3f * dur * f) / 4) * (1 - shut), high = (1.5f + 1.7f * rnd(i + s * 40, 3)) * p * grow, lean = s * (0.55f + 0.7f * rnd(i + s * 9, 5)) * p * grow;
                if (high < 0.05f) continue;
                float z = s * w * (1 - shut) + 0.14f * sin(i * 7.3f), xm = mix(x0, x1, 0.3f + 0.4f * rnd(i + s, 8)), top = floor + high;
                face(m, x0, floor, z, x1, floor, z, xm + 0.15f, top, z + lean, xm - 0.15f, top - 0.25f * high, z + lean * 0.8f, alpha(BLACK, left), alpha(DEEP, 0.85f * left));
                line(m, x0, floor, z, xm - 0.15f, top - 0.25f * high, z + lean * 0.8f, 0.04f, alpha(LAV, left), RIBBON, false);
                line(m, xm - 0.15f, top - 0.25f * high, z + lean * 0.8f, xm + 0.15f, top, z + lean, 0.05f, alpha(WHITE, left), RIBBON, false);
                line(m, xm + 0.15f, top, z + lean, x1, floor, z, 0.04f, alpha(LAV, left), RIBBON, false);
            }
            for (int i = 0; i <= 12; i++) { float f = i / 12f; m.point(mix(1.2f, end, f), floor + 0.08f, s * w * (1 - shut) * 1.1f + 0.14f * sin(i * 7.3f), 0.09f, alpha(PALE, left)); } m.ribbon(RIBBON, false, 0, 0.5f);
        }
        for (int i = 0, c = m.some(18, 8); i < c; i++) {
            float f = (i + 0.5f) / c, age = clamp((t - 0.35f * dur * f) / (0.5f * dur)); if (age <= 0 || age >= 1) continue;
            cube(m, mix(1.8f, len, f), floor + 3.2f * p * age * (0.4f + rnd(i, 2)), (rnd(i, 4) - 0.5f) * 2.4f * p, 0.13f * p * (1 - age), i + age * 5, NIGHT, DEEP, LAV);
        }
        if (run > 0.02f && run < 0.999f) sparks(m, end, floor + 0.3f, 0, 1.4f * p, frac(t * 0.2f), 12, 2, WHITE, LAV);
        float h = (t - 0.68f * dur) / (0.32f * dur); if (h > 0) for (int k = 0; k < 3; k++) sparks(m, mix(3, len, k / 2.5f), floor + 1, 0, 1.6f * p, h, 8, k, WHITE, LAV);
    }

    // ------------------------------------------------------------------ Blackout (sent both ways: each end draws half the path)
    /** Black matter boils up in blocks, closes over the group like a lid, and breaks open again; a road of black squares runs to the middle of the way. */
    private static void blackout(MagicMesh m, float t, float dur, float len, float p) {
        float e = clamp(t / dur), up = ease(e / 0.3f), shut = smooth((e - 0.15f) / 0.2f), out = clamp((e - 0.48f) / 0.52f), R = 1.4f * p;
        m.sign(SOFT, false, 0, -0.96f, 0, 0, 1, 0, 2.6f * p * up, 0, alpha(BLACK, 0.95f * (1 - out * out)));
        int n = m.some(56, 24);
        for (int i = 0; i < n; i++) {
            float u = (i + 0.5f) / n, high = (float) Math.acos(1 - u) , a = i * 2.39996f + t * 0.09f;          // over a dome, from the floor up
            float ring = sin(high), yy = cos(high), rise = clamp(up * 1.6f - (1 - yy) * 0.2f - yy * 0.6f), d = R * (1 + 0.35f * (1 - shut)) + 1.5f * p * ease(out) * (0.5f + rnd(i, 2));
            float x = cos(a) * ring * d, z = sin(a) * ring * d, y = -1 + yy * d * 1.15f * rise - 2.2f * out * out * yy;
            float clear = smooth((len(x - m.eye(0), Math.max(-1, y) - m.eye(1), z - m.eye(2)) - 1.6f) / 1.8f);
            cube(m, x, Math.max(-1, y), z, 0.2f * p * ease(e * 8 - u) * (1 - out * out) * clear, a, BLACK, DEEP, i % 2 == 0 ? (i % 4 == 0 ? PALE : LAV) : 0);
        }
        if (e > 0.3f && out < 0.4f) { eraserCore(m, 0, 0.1f, 0, 0.7f * p * smooth((e - 0.3f) / 0.1f) * (1 - out * 2.5f), t); }
        float go = smooth((e - 0.2f) / 0.5f), half = len * 0.5f;
        for (int i = 0, c = m.some(14, 7); i < c; i++) {                                  // the road
            float f = (i + 0.5f) / c; if (f > go) continue; float age = clamp((e - 0.2f - 0.5f * f) / 0.4f);
            square(m, mix(1.6f, half, f), -0.9f, 0, 0, 1, 0, 0.42f * p * (1 - age), i * 0.5f + t * 0.1f, BLACK, i % 2 == 0 ? LAV : WHITE, 1 - age);
            if (i % 2 == 0) cube(m, mix(1.6f, half, f), -0.6f + 1.4f * age, 0.5f * sin(i * 2.1f), 0.13f * (1 - age), i + t * 0.2f, BLACK, NIGHT, LAV);
        }
        if (out > 0) { ripple(m, 0, -0.9f, 0, 0, 1, 0, 3.4f * p, out * 1.3f, LAV); sparks(m, 0, 0.3f, 0, 2.2f * p, out, 14, 3, PALE, LAV); }
    }

    // ------------------------------------------------------------------ Rift Burst
    /** The air breaks like a window: a jagged star-shaped hole onto the night, cracks running from it, then the whole of it is thrown outwards. */
    private static void riftBurst(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), open = ease(e / 0.22f), blow = clamp((e - 0.3f) / 0.7f), left = 1 - smooth((e - 0.45f) / 0.3f), R = 1.85f * p;
        m.facing(0, 0.3f, 0, S);
        float cy = 0.55f;
        int n = 14;
        for (int i = 0; i <= n; i++) {
            float a = TAU * (i % n) / n, q = R * open * ((i & 1) == 0 ? 1.0f + 0.55f * rnd(i % n, 3) : 0.38f + 0.2f * rnd(i % n, 4)), u = cos(a) * q, v = sin(a) * q;
            X[i] = S[3] * u + S[6] * v; Y[i] = cy + S[7] * v; Z[i] = S[5] * u + S[8] * v;
        }
        if (left > 0) {
            for (int i = 0; i < n; i++) face(m, 0, cy, 0, 0, cy, 0, X[i + 1], Y[i + 1], Z[i + 1], X[i], Y[i], Z[i], alpha(BLACK, left), alpha(NIGHT, left));
            for (int i = 0; i < n; i += 2) face(m, 0.4f * X[i], cy + 0.4f * (Y[i] - cy), 0.4f * Z[i], 0, cy, 0, 0, cy, 0, 0.4f * X[i + 1], cy + 0.4f * (Y[i + 1] - cy), 0.4f * Z[i + 1], alpha(DEEP, 0.7f * left), alpha(NIGHT, 0));
            for (int o = 0; o < 2; o++) { for (int i = 0; i <= n; i++) m.point(X[i], Y[i], Z[i], o == 0 ? 0.17f * p : 0.05f * p, alpha(o == 0 ? LAV : WHITE, left * (o == 0 ? 0.65f : 1))); m.ribbon(o == 0 ? SOFT : RIBBON, false, 0, 0.5f); }
        }
        for (int i = 0; i < n; i += 2) {                                                   // cracks run on from the points
            float q = 1 + 1.1f * ease(e / 0.35f), jx = X[i] * (1 + (q - 1) * 0.5f) + S[6] * 0.2f * sin(i), jy = cy + (Y[i] - cy) * (1 + (q - 1) * 0.5f) + 0.2f * cos(i);
            line(m, X[i], Y[i], Z[i], jx, jy, Z[i] * q, 0.04f * p, alpha(WHITE, left), RIBBON, false);
            line(m, jx, jy, Z[i] * q, X[i] * q, cy + (Y[i] - cy) * q, Z[i] * q, 0.025f * p, alpha(PALE, left), RIBBON, false);
        }
        if (blow > 0 && blow < 1) {
            for (int i = 0, c = m.some(26, 12); i < c; i++) {
                float d = 3 * p * ease(blow) * (0.55f + 0.55f * rnd(i, 1)) + 0.3f, x = way(i, c, 0) * d, y = cy + way(i, c, 1) * d * 0.75f - 1.5f * blow * blow, z = way(i, c, 2) * d, s = p * (0.2f + 0.26f * rnd(i, 2)) * (1 - blow * blow * blow), a = i + blow * 7;
                face(m, x + cos(a) * s * 1.6f, y + sin(a) * s * 1.6f, z, x - cos(a) * s, y + s * 0.4f, z + sin(a) * s, x, y - s, z - sin(a) * s * 0.6f, x, y - s, z - sin(a) * s * 0.6f, alpha(NIGHT, 1 - blow * blow * blow), alpha(DEEP, 1 - blow * blow * blow));
                line(m, x + cos(a) * s * 1.6f, y + sin(a) * s * 1.6f, z, x - cos(a) * s, y + s * 0.4f, z + sin(a) * s, 0.03f * p, alpha(i % 2 == 0 ? WHITE : LAV, 1 - blow * blow), RIBBON, false);
            }
            ripple(m, 0, -0.9f, 0, 0, 1, 0, 3.1f * p, blow, PALE); ripple(m, 0, cy, 0, S[0], S[1], S[2], 2.8f * p, blow * 1.2f, LAV);
            sparks(m, 0, cy, 0, 2.6f * p, blow, 20, 6, WHITE, LAV);
            m.light(0, cy, 0, 1.5f * p, LAV, clamp(1 - blow * 4));
        }
    }

    // ------------------------------------------------------------------ Different Dimension Sphere
    /** Two halves of a faceted globe close round one foe: inside it another sky, outside it pins of light; at the end it breaks into its facets. */
    private static void dimensionSphere(MagicMesh m, float t, float dur, float r) {
        float shut = ease(t / 9), out = clamp((t - dur + 9) / 9), left = 1 - out, cy = Math.max(1.0f, r * 0.75f), R = r * (1 + 0.5f * out);
        int across = 8, up = 5;
        float gap = (1 - shut) * r * 1.2f;
        for (int h = -1; h < 2; h += 2) for (int j = 0; j < up - 1; j++) for (int i = 0; i < across; i++) {   // facets of glass with the other sky behind them
            float g0 = PI / 2 * j / up, g1 = PI / 2 * (j + 1) / up, a0 = TAU * i / across + t * 0.02f * h, a1 = TAU * (i + 1) / across + t * 0.02f * h;
            float c0 = cos(g0) * R, c1 = cos(g1) * R, y0 = cy + h * (sin(g0) * R + gap), y1 = cy + h * (sin(g1) * R + gap), q = ((i + j) % 2 == 0 ? 0.72f : 0.5f) * left * (0.85f + 0.15f * sin(t * 0.25f + i + j));
            face(m, cos(a0) * c0, y0, sin(a0) * c0, cos(a1) * c0, y0, sin(a1) * c0, cos(a1) * c1, y1, sin(a1) * c1, cos(a0) * c1, y1, sin(a0) * c1, alpha(DEEP, q * 1.3f), alpha(LAV, q));
        }
        for (int h = -1; h < 2; h += 2) for (int i = 0; i < across; i++) {               // the ribs of the facets
            float a = TAU * i / across + t * 0.02f * h;
            for (int j = 0; j <= up; j++) { float g = PI / 2 * j / up; m.point(cos(a) * cos(g) * R * 1.01f + way(i, across, 0) * out * r, cy + h * (sin(g) * R + gap), sin(a) * cos(g) * R * 1.01f + way(i, across, 2) * out * r, 0.035f, alpha(i % 2 == 0 ? PALE : LAV, left)); }
            m.ribbon(RIBBON, false, 0, 0.5f);
        }
        for (int j = -2; j <= 2; j++) { float g = PI / 2 * j / up * 1.6f; hoopLine(m, 0, cy + sin(g) * R + (j < 0 ? -gap : gap), 0, 0, 1, 0, cos(g) * R * 1.01f, cos(g) * R * 1.01f, t * 0.02f * (j < 0 ? -1 : 1), 1, across, j == 0 ? 0.08f : 0.035f, alpha(j == 0 ? WHITE : LAV, left), RIBBON); }
        for (int i = 0, n = m.some(14, 7); i < n; i++) { float a = i * 2.39996f + t * 0.03f, v = rnd(i, 2) * 2 - 1, q = (float) Math.sqrt(1 - v * v) * R * 0.95f; m.sprite(SPARK, true, cos(a) * q, cy + v * R * 0.95f, sin(a) * q, 0.09f + 0.07f * sin(t * 0.3f + i), 0, alpha(WHITE, left * shut)); }
        for (int k = 0; k < 4; k++) {                                                    // four pins hold it
            float a = k * PI / 2 + t * 0.05f, q = r * 1.45f * (2 - shut), x = cos(a) * q, z = sin(a) * q;
            point3(m, x, cy, z, -cos(a) * 0.55f, 0, -sin(a) * 0.55f, 0.13f, 0.02f, 0.3f, 1, 4, t * 0.1f, DEEP, PALE, left);
            square(m, x * 1.06f, cy, z * 1.06f, cos(a), 0, sin(a), 0.17f, t * 0.12f, NIGHT, LAV, left);
        }
        m.sign(SOFT, false, 0, 0.03f, 0, 0, 1, 0, r * 1.3f * shut, 0, alpha(NIGHT, 0.7f * left));
        hoopLine(m, 0, 0.06f, 0, 0, 1, 0, r * 1.2f * shut, r * 1.2f * shut, -t * 0.04f, 1, 8, 0.05f, alpha(LAV, left), RIBBON);
        float top = cy + R + 1.3f * r;
        square(m, 0, top, 0, -m.eye(0), 0, -m.eye(2), 0.62f * r * shut, t * 0.04f + PI / 4, alpha(NIGHT, 0.95f), PALE, left);
        square(m, 0, top, 0, -m.eye(0), 0, -m.eye(2), 0.36f * r * shut, -t * 0.08f, alpha(DEEP, 0.9f), LAV, left);
        m.sprite(SPARK, true, 0, top, 0, 0.45f * r * shut, t * 0.2f, alpha(WHITE, left));
        line(m, 0, cy + R, 0, 0, top - 0.6f * r, 0, 0.09f, alpha(LAV, left * shut), RIBBON, false);
        float bang = (t - 8) / 9; if (bang > 0 && bang < 1) { ripple(m, 0, cy, 0, 0, 1, 0, 2.2f * r, bang, PALE); sparks(m, 0, cy, 0, 1.8f * r, bang, 14, 4, WHITE, LAV); }
        if (out > 0) for (int i = 0, n = m.some(22, 10); i < n; i++) { float d = r * (1 + 1.3f * ease(out)); square(m, way(i, n, 0) * d, cy + way(i, n, 1) * d - out * out, way(i, n, 2) * d, way(i, n, 0), way(i, n, 1), way(i, n, 2), 0.22f * (1 - out), i + out * 5, DEEP, PALE, 1 - out); }
    }
}
