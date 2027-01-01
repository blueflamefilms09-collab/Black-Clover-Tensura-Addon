package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSoft.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * Shadow Magic, spell by spell: matt black that lies flat and creeps, a thin violet line along it, blocky devil beasts that stand out of it.
 * The hands are those of {@link ShadowFlow}. Zones stand on the ground; the worn ones (the unions) are turned so that +x is where the caster looked.
 */
final class ShadowSpells extends MagicArt {
    private static final String[] PAGES = {"shadow_step", "shadow_bind", "shadow_realm", "heavens_shadow_second_sight", "unite_canis", "unite_gallus", "unite_canis_felis", "shadow_travel",
        "unite_gallus_call", "dark_hunting_ground", "atonement_monument", "grasping_hands", "doppelganger", "shadow_eruption", "shadow_double", "unite_canis_equus", "endless_night", "shadow_prison", "walpurgis_night", "shadow_needles", "shadow_slip", "umbral_shroud", "veil_of_night"};
    private static final int STEP = 0, BIND = 1, REALM = 2, SIGHT = 3, CANIS = 4, GALLUS = 5, FELIS = 6, TRAVEL = 7, CALL = 8, HUNT = 9, MONUMENT = 10, GRASP = 11, DOPPEL = 12, ERUPT = 13, DOUBLE = 14, EQUUS = 15, NIGHTFALL = 16, PRISON = 17, WALPURGIS = 18, NEEDLES = 19, SLIP = 20, SHROUD = 21, VEIL = 22;
    private static final int BLACK = 0xFF0B0812, EDGE = 0xFF7E5CD8, PALE = 0xFFE2D2FF, RIM = 0xFF3A2866, HAZE0 = 0xFF0E0A18, HAZE1 = 0xFF342552, ORANGE = 0xFFFF9020, RED = 0xFFC8201C;
    private static final int KIT = NAMES.length - 1;
    private static final PaintFigure HOUND = new PaintFigure("shadow_hound", KIT), DOG = new PaintFigure("shadow_gimodelo", KIT), ROOSTER = new PaintFigure("shadow_walgner", KIT), CAT = new PaintFigure("shadow_plumede", KIT),
        HORSE = new PaintFigure("shadow_slotos", KIT), MAN = new PaintFigure("shadow_man", KIT), WINGS = new PaintFigure("shadow_wings", KIT), SHIELD = new PaintFigure("shadow_shield", KIT), TOMB = new PaintFigure("shadow_tomb", KIT);

    @Override String[] pages() { return PAGES; }

    // ------------------------------------------------------------------ the shadow itself
    /** A flat living shadow: black, its edge lapping and reaching out in points, a violet line along it. */
    private static void pool(MagicMesh m, float x, float y, float z, float r, float on, float t, int salt) {
        if (r < 0.05f || on <= 0.02f) return;
        int n = m.some(Math.min(56, 26 + (int) (r * 5)), 20);
        int rings = r > 4 ? 3 : 1;
        for (int pass = 0; pass < rings + 2; pass++) {
            for (int side = 0; side < 2; side++) for (int i = 0; i <= n; i++) {
                float a = TAU * (i % n) / n, s = sin(a * 7 + salt - t * 0.21f), lap = 1 + 0.07f * sin(a * 3 + t * 0.19f + salt) + 0.16f * s * s * s * s * sin(a * 2 + salt * 3 + t * 0.07f), k = r * lap * (pass < rings ? 0.86f * (pass + side) / rings : pass == rings ? side == 0 ? 0.86f : 0.97f : side == 0 ? 0.97f : 1.05f);
                m.node(x + cos(a) * k, y + 0.02f + (pass < rings ? 0 : 0.004f * (pass - rings + 1)), z + sin(a) * k, 0.5f, 0.5f, pass <= rings ? alpha(BLACK, (pass == rings && side == 1 ? 0.9f : 0.96f) * on) : alpha(EDGE, side == 0 ? 0.85f * on : 0));
            }
            m.net(SOFT, false, n + 1);
        }
    }
    /** A feeler of shadow that crawls along the ground from a to b, thinner to its point. */
    private static void creeper(MagicMesh m, float ax, float az, float bx, float bz, float half, float grow, float t, int salt, float on) {
        if (grow <= 0.03f || on <= 0.02f) return;
        float dx = bx - ax, dz = bz - az, l = Math.max(0.01f, len(dx, 0, dz)), sx = -dz / l, sz = dx / l; int n = m.some(12, 7);
        for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i <= n; i++) {
                float f = i / (float) n * grow, w = sin(f * 7 + t * 0.22f + salt) * 0.11f * l * f, h = half * (1 - 0.9f * i / n) * (pass == 0 ? 1.45f : 1);
                m.point(ax + dx * f + sx * w, 0.035f + 0.01f * pass, az + dz * f + sz * w, h, alpha(pass == 0 ? EDGE : BLACK, (pass == 0 ? 0.75f : 1) * on));
            }
            m.blade(SOFT, false, 0, 0.5f, sx, 0, sz);
        }
    }
    /** A hand at the end of an arm: palm at x y z, fingers along d, the palm looking along g. {@code shut} 0 spread .. 1 closed. */
    private static void hand(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float gx, float gy, float gz, float s, float shut, int sides, float left) {
        float l = Math.max(1e-4f, len(dx, dy, dz)); dx /= l; dy /= l; dz /= l; l = gx * dx + gy * dy + gz * dz; gx -= l * dx; gy -= l * dy; gz -= l * dz; l = len(gx, gy, gz); if (l < 1e-3f) { gx = -dy; gy = dx; gz = 0; l = Math.max(1e-3f, len(gx, gy, gz)); } gx /= l; gy /= l; gz /= l; float sx = dy * gz - dz * gy, sy = dz * gx - dx * gz, sz = dx * gy - dy * gx;
        for (int j = 0; j < 4; j++) { float f = j / 3f; X[j] = x + dx * (f - 0.35f) * s * 0.9f; Y[j] = y + dy * (f - 0.35f) * s * 0.9f; Z[j] = z + dz * (f - 0.35f) * s * 0.9f; W[j] = s * (j == 0 ? 0.20f : j == 3 ? 0.24f : 0.34f); } rimmed(m, 4, sides, BLACK, RIM, left);
        for (int i = 0; i < 5; i++) {
            boolean thumb = i == 4; float u = thumb ? 0.55f : (i - 1.5f) * 0.36f, sp = thumb ? 1.0f : (i - 1.5f) * 0.26f * (1 - 0.6f * shut), lg = s * (thumb ? 0.75f : i == 0 || i == 3 ? 0.98f : 1.15f), px = x + (dx * (thumb ? 0.0f : 0.5f) + sx * u * 0.62f) * s, py = y + (dy * (thumb ? 0.0f : 0.5f) + sy * u * 0.62f) * s, pz = z + (dz * (thumb ? 0.0f : 0.5f) + sz * u * 0.62f) * s;
            for (int j = 0; j < 4; j++) { X[j] = px; Y[j] = py; Z[j] = pz; W[j] = s * (j == 0 ? 0.14f : j == 1 ? 0.125f : j == 2 ? 0.10f : 0.012f); float a = (0.25f + 1.25f * shut) * (0.35f + 0.62f * j) - 0.15f, c = cos(a), d = sin(a), cs = cos(sp), ss = sin(sp); px += ((dx * cs + sx * ss) * c + gx * d) * lg * 0.36f; py += ((dy * cs + sy * ss) * c + gy * d) * lg * 0.36f; pz += ((dz * cs + sz * ss) * c + gz * d) * lg * 0.36f; }
            rimmed(m, 4, Math.max(4, sides - 3), BLACK, RIM, left);
        }
    }
    /** An arm that grows out of the ground at b, bends by way of c and ends in a hand at e, whose palm looks at p. */
    private static void arm(MagicMesh m, float bx, float by, float bz, float cx, float cy, float cz, float ex, float ey, float ez, float px, float py, float pz, float g, float s, float big, float shut, int sides) {
        if (g < 0.04f) return;
        for (int j = 0; j < 8; j++) { float f = j / 7f * g, u = 1 - f, a = u * u, b = 2 * u * f, c = f * f; X[j] = bx * a + cx * b + ex * c; Y[j] = by * a + cy * b + ey * c; Z[j] = bz * a + cz * b + ez * c; W[j] = s * (0.55f - 0.25f * j / 7f) * (1 + 0.07f * sin(j * 1.9f)); }
        float hx = X[7], hy = Y[7], hz = Z[7], ux = hx - X[6], uy = hy - Y[6], uz = hz - Z[6];
        rimmed(m, 8, sides, BLACK, RIM, 1); hand(m, hx, hy, hz, ux, uy, uz, px - hx, py - hy, pz - hz, big * (0.5f + 0.5f * g), shut, sides, 1);
    }
    private static final float[] V = new float[10];
    /** A slit eye that looks at you: the great one of Second Sight. */
    private static void eye(MagicMesh m, float x, float y, float z, float half, float open, int iris, float on) {
        if (open <= 0.04f || on <= 0.02f) return;
        m.facing(x, y, z, V);
        for (int pass = 0; pass < 3; pass++) {
            for (int i = 0; i <= 8; i++) {
                float f = i / 4f - 1, a = half * f * (pass == 0 ? 1.28f : 1), lift = 0.01f * (pass + 1);
                if (pass < 2) m.point(x + V[3] * a + V[0] * lift, y + V[1] * lift, z + V[5] * a + V[2] * lift, half * (pass == 0 ? 0.74f : 0.50f) * open * (1 - f * f) + 0.002f, alpha(pass == 0 ? BLACK : iris, on));
                else m.point(x + V[6] * half * 0.46f * open * f + V[0] * lift, y + V[7] * half * 0.46f * open * f + V[1] * lift, z + V[8] * half * 0.46f * open * f + V[2] * lift, half * 0.15f * (1 - f * f) + 0.001f, alpha(BLACK, on));
            }
            m.ribbon(SOFT, false, 0, 0.5f);
        }
    }
    /** An eye in the dark as the creatures of the game have them: a short bar of light with a bright middle. */
    private static void glint(MagicMesh m, float x, float y, float z, float half, float open, int rim, int core, float on) {
        if (open <= 0.1f || on <= 0.02f) return;
        m.facing(x, y, z, V);
        float rx = V[3], rz = V[5], ux = V[6], uy = V[7], uz = V[8], fx = V[0], fy = V[1], fz = V[2], h = half * 0.32f * open;
        box(m, x, y, z, rx * half, 0, rz * half, ux * h, uy * h, uz * h, fx * 0.02f, fy * 0.02f, fz * 0.02f, rim, rim, on);
        box(m, x + fx * 0.04f, y + fy * 0.04f, z + fz * 0.04f, rx * half * 0.42f, 0, rz * half * 0.42f, ux * h * 0.8f, uy * h * 0.8f, uz * h * 0.8f, fx * 0.01f, fy * 0.01f, fz * 0.01f, core, core, on);
    }
    /** A cube of an eye on the end of a stalk: it looks at whoever looks at it. */
    private static void cubeEye(MagicMesh m, float x, float y, float z, float half, float open, float on) {
        if (open <= 0.1f || on <= 0.02f) return;
        m.facing(x, y, z, V);
        float l = Math.max(1e-4f, len(V[0], 0, V[2])), fx = V[0] / l, fz = V[2] / l, rx = -fz, rz = fx, h = half * open;
        box(m, x, y, z, rx * h, 0, rz * h, 0, h, 0, fx * h, 0, fz * h, 0xFF140E26, 0xFF35265E, on);
        for (int k = 0; k < 3; k++) { float d = h * (1.02f + 0.04f * k), w = h * (k == 0 ? 0.74f : k == 1 ? 0.38f : 0.13f), t = h * (k == 0 ? 0.50f : k == 1 ? 0.50f : 0.34f) * open; int c = k == 0 ? PALE : k == 1 ? 0xFF8A5CE8 : BLACK; box(m, x + fx * d, y, z + fz * d, rx * w, 0, rz * w, 0, t, 0, fx * 0.01f, 0, fz * 0.01f, c, c, on); }
    }
    /** An eye that lies open on the ground, looking up. */
    private static void floorEye(MagicMesh m, float x, float z, float half, float yaw, float open, float on) {
        if (open <= 0.04f || on <= 0.02f) return;
        float c = cos(yaw), s = sin(yaw);
        for (int pass = 0; pass < 3; pass++) {
            for (int i = 0; i <= 8; i++) {
                float f = i / 4f - 1;
                if (pass < 2) m.point(x + c * half * f * (pass == 0 ? 1.3f : 1), 0.06f + 0.008f * pass, z + s * half * f * (pass == 0 ? 1.3f : 1), half * (pass == 0 ? 0.72f : 0.48f) * open * (1 - f * f) + 0.003f, alpha(pass == 0 ? RIM : PALE, on));
                else m.point(x - s * half * 0.45f * open * f, 0.08f, z + c * half * 0.45f * open * f, half * 0.30f * (1 - f * f) + 0.001f, alpha(BLACK, on));
            }
            m.blade(SOFT, false, 0, 0.5f, pass < 2 ? -s : c, 0, pass < 2 ? c : s);
        }
    }
    /** A figure that stands up out of the ground at y: {@code g} how much of it is out, {@code high} its height in its own pixels. */
    private static void rise(MagicMesh m, PaintFigure f, float x, float y, float z, float size, float yaw, float g, float high, float on) {
        if (g <= 0.02f || on <= 0.02f) return;
        float sunk = high * size * (1 - g);
        f.draw(m, x, y - sunk, z, size, yaw, 0, sunk - 0.05f, 99, 0.08f, alpha(0xFFFFFFFF, on));
    }
    /** A devil: it stands out of its shadow, the jaw {@code gape} open. */
    private static void devil(MagicMesh m, PaintFigure f, float x, float y, float z, float size, float yaw, float g, float gape, float nod, float on) {
        PaintFigure.rest(); PaintFigure.bend(1, nod, 0, 0); PaintFigure.bend(2, gape, 0, 0);
        rise(m, f, x, y, z, size, yaw, g, 33, on);
    }
    /** A hound of shadow at a run. */
    private static void hound(MagicMesh m, float x, float y, float z, float size, float yaw, float tip, float run, float gape, float on) {
        if (on <= 0.02f) return;
        float a = 0.8f * sin(run), b = 0.8f * sin(run + 1.7f);
        PaintFigure.rest(); PaintFigure.bend(2, gape, 0, 0); PaintFigure.bend(3, a, 0, 0); PaintFigure.bend(4, b, 0, 0); PaintFigure.bend(5, -a, 0, 0); PaintFigure.bend(6, -b, 0, 0); PaintFigure.bend(7, 0.3f * sin(run * 0.5f) + 0.3f, 0.3f * sin(run * 0.7f), 0);
        HOUND.draw(m, x, y, z, size, yaw, tip, -99, 99, 0.1f, alpha(0xFFFFFFFF, on));
    }
    /** A shadow of a person. {@code pose}: how the arms and legs are bent. */
    private static void man(MagicMesh m, float x, float y, float z, float size, float yaw, float armR, float armL, float leg, float g, float on) {
        PaintFigure.rest(); PaintFigure.bend(2, armR, 0, -0.08f); PaintFigure.bend(3, armL, 0, 0.08f); PaintFigure.bend(4, leg, 0, 0); PaintFigure.bend(5, -leg, 0, 0);
        rise(m, MAN, x, y, z, size, yaw, g, 36, on);
    }
    /** Low black smoke round a ring. */
    private static void smoke(MagicMesh m, float r, float y, float big, float thick, float t, int many, int salt) {
        for (int i = 0, n = m.some(many, many / 2); i < n; i++) { float a = i * 2.39996f + salt + t * 0.012f; puff(m, cos(a) * r, y + 0.15f * sin(t * 0.13f + i), sin(a) * r, big * (0.75f + 0.5f * rnd(i, salt)), HAZE0, HAZE1, thick, i + salt, t); }
    }
    /** A ring of black that runs out along the ground, with a ragged violet rim. */
    private static void shock(MagicMesh m, float y, float r, float open, int edge) {
        if (open <= 0 || open >= 1) return;
        float o = r * ease(open); int n = m.some(36, 18);
        for (int pass = 0; pass < 2; pass++) {
            for (int side = 0; side < 2; side++) for (int i = 0; i <= n; i++) {
                float a = TAU * (i % n) / n, jag = 1 + 0.02f * ((i % n) % 2 * 2 - 1), k = o * jag * (side == 0 ? pass == 0 ? 0.80f : 0.975f : pass == 0 ? 0.975f : 1.015f);
                m.node(cos(a) * k, y + 0.05f + 0.005f * pass, sin(a) * k, 0.5f, 0.5f, pass == 0 ? alpha(BLACK, (side == 0 ? 0 : 0.95f) * (1 - open * open)) : alpha(edge, (side == 0 ? 0.8f : 0.3f) * (1 - open)));
            }
            m.net(SOFT, false, n + 1);
        }
    }

    // ------------------------------------------------------------------ cast
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        if (spell == DOPPEL) { doppel(m, t, dur, len); return true; }
        if (spell == NEEDLES) { needles(m, t, dur, len); return true; }
        if (spell == SLIP) { slip(m, t, dur, len); return true; }
        if (spell == VEIL) { veil(m, t, dur, len); return true; }
        return false;
    }
    /** Doppelganger: the shadow shoots along the ground, two of the caster stand up out of it on both sides of the foe and cut as one, mirrored. */
    private void doppel(MagicMesh m, float t, float dur, float len) {
        float end = 1 - smooth((t - dur + 6) / 6), go = ease(t / (0.3f * dur)), at = Math.max(1, len - 1.5f);
        for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i <= 14; i++) { float f = i / 14f * go, w = (pass == 0 ? 1.35f : 1) * 0.55f * sin(PI * clamp(0.1f + 0.8f * i / 14f)); m.point(len * f, -0.95f + 0.008f * pass, 0.18f * sin(f * 9 - t * 0.6f), w, alpha(pass == 0 ? EDGE : BLACK, (pass == 0 ? 0.7f : 0.96f) * end)); }
            m.blade(SOFT, false, 0, 0.5f, 0, 0, 1);
        }
        float g = ease((t - 3) / 4) * (1 - smooth((t - dur + 9) / 8)), swing = smooth((t - 0.38f * dur) / 3);
        for (int s = -1; s <= 1; s += 2) {
            float z = 1.35f * s * (1 - 0.35f * swing);
            pool(m, at, -1, 1.35f * s, 0.8f * ease(t / 4), end, t, s + 3);
            man(m, at, -0.98f, z, 0.07f, s > 0 ? PI : 0, -2.9f + 2.5f * swing, 0.5f, 0.5f, g, end);
        }
        float c = clamp((t - 0.38f * dur) / (0.5f * dur));
        if (c > 0 && c < 1) for (int s = -1; s <= 1; s += 2) for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i <= 10; i++) { float f = i / 10f * clamp(c * 3.5f), y = -0.8f + 3.6f * f, z = s * (2.1f - 4.2f * f); m.point(at + s * 0.12f + 0.45f * sin(PI * f), y, z, (pass == 0 ? 0.7f : 0.46f) * sin(PI * clamp(i / 10f)) * (1 - 0.5f * c), alpha(pass == 0 ? PALE : BLACK, 1 - smooth((c - 0.7f) * 3.3f))); }
            m.blade(SOFT, false, 0, 0.5f, 0, 0.62f, 0.78f * s);
        }
        pool(m, 0, -0.99f, 0, 1.1f * ease(t / 3), end * (1 - smooth((t - 8) / 8)), t * 2, 2);
    }
    /** Shadow Double: his shadow runs out to the side, a second of him stands up in it, walks off where all can see and runs back into the ground. */
    private void decoy(MagicMesh m, float t, float dur) {
        float end = 1 - smooth((t - dur + 6) / 6), open = ease(t / 5), walk = smooth((t - 9) / (dur - 18)), melt = smooth((t - dur + 11) / 9);
        float x = 2.3f + 2.4f * walk, z = 1.5f + 1.3f * walk;
        creeper(m, 0, 0, 2.3f, 1.5f, 0.42f, open, t, 3, end * (1 - walk));
        for (int i = 0; i < 4; i++) { float a = i * 1.7f; creeper(m, 0, 0, 1.6f * cos(a + 2.2f), 1.6f * sin(a + 2.2f), 0.2f, open * (1 - 0.6f * walk), t, i, end); }
        float g = ease((t - 2) / 6) * (1 - melt), step = 0.7f * sin(t * 0.55f) * walk * (1 - melt);
        pool(m, x, 0, z, 1.0f * open * (1 + 0.5f * melt), end, t, 7);
        man(m, x, 0.02f, z, 0.062f, 0.5f * PI - 0.5f, -step, step, step, g, 1);
        for (int i = 0, n = m.some(9, 5); i < n; i++) { float f = frac(t / 14 + i * 0.381f), a = i * 2.4f; puff(m, x + 0.5f * cos(a), 0.2f + 1.8f * f * g, z + 0.5f * sin(a), 0.22f * (1 - f), HAZE0, HAZE1, 0.8f * end, i, t); }
    }

    // ------------------------------------------------------------------ needles, slip, shroud, veil
    /** A needle of shadow with its point at x y z, flying along d: matte black with two violet edges. */
    private static void needle(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float l, float half, float on) {
        if (on <= 0.02f || l <= 0.05f) return;
        float n = Math.max(1e-4f, len(dx, dy, dz)); dx /= n; dy /= n; dz /= n;
        float bx = x - dx * l, by = y - dy * l, bz = z - dz * l;
        point3(m, bx, by, bz, dx * l, dy * l, dz * l, half, 0.02f, 0.72f, 1, 4, 0.785f, BLACK, RIM, on);
        for (int e = -1; e <= 1; e += 2) {
            m.point(bx, by, bz, 0.01f, alpha(EDGE, 0));
            m.point(bx + dx * l * 0.72f, by + dy * l * 0.72f + e * half * 1.12f, bz + dz * l * 0.72f, 0.045f, alpha(EDGE, on));
            m.point(x + dx * 0.1f, y + dy * 0.1f, z + dz * 0.1f, 0.025f, alpha(PALE, on));
            m.ribbon(SOFT, false, 0, 0.5f);
        }
    }
    /** Shadow Needles (one of the three): a pool opens at your feet, needles stand up out of it and fly in from both sides to meet the great one. */
    private void needles(MagicMesh m, float t, float dur, float len) {
        float end = 1 - smooth((t - dur + 4) / 4), head = Math.min(len, 1.9f + 1.8f * t);
        pool(m, 0.4f, -1.48f, 0, 1.9f * ease((t + 1) / 3), 1 - smooth((t - 7) / 6), t, 5);
        for (int s = -1; s <= 1; s += 2) {                                             // the wind-up: a stand of needles each side of you
            float up = ease((t + 1) / 2) * (1 - smooth((t - 4) / 3));
            for (int i = 0; i < 3; i++) needle(m, 0.3f + 0.5f * i, -1.45f + (1.5f + 0.35f * (i % 2)) * up, s * (1.15f + 0.3f * i), 0.25f, 1, s * 0.2f, 1.5f * up, 0.11f, up);
        }
        shock(m, -1.47f, 3.0f, (t + 1) / 9, EDGE);
        if (end <= 0) return;
        float hy = 0.4f * ease((t + 1) / 3) * (1 - clamp(head / len)) + 1.7f * sin(PI * clamp(head / len));
        for (int i = 0; i < 4; i++) { float a = i * TAU / 4 + t * 0.55f, q = 1.5f * (1 - 0.5f * smooth((head - len + 3) / 3)); needle(m, head - 0.8f, hy + q * sin(a), q * cos(a), 1, 0, 0, 1.9f, 0.16f, end); }
        for (int o = 0; o < 2; o++) {                                                  // the broad thread of shadow it drags
            for (int i = 0; i <= 10; i++) { float f = i / 10f, x = mix(Math.max(0.8f, head - 7), head - 1, f); m.point(x, hy + 0.14f * sin(x * 2.1f - t * 0.9f) * (1 - f), 0.1f * cos(x * 1.7f - t * 0.7f) * (1 - f), (o == 0 ? 0.55f : 0.3f) * f, alpha(o == 0 ? EDGE : BLACK, (o == 0 ? 0.7f : 0.97f) * end)); }
            m.ribbon(SOFT, false, 0, 0.5f);
        }
        needle(m, head, hy, 0, 1, 0, 0, 3.6f, 0.55f, end);
        for (int s = -1; s <= 1; s += 2) for (int k = 0; k < 2; k++) {
            float x = Math.min(len, head - 0.9f - k * 1.3f); if (x < 0.8f) continue;
            float f = x / len, y = mix(k == 0 ? -0.9f : 0.9f, k == 0 ? -0.2f : 0.2f, f * f), z = s * mix(k == 0 ? 2.4f : 3.0f, 0.2f, f * f);
            float x2 = x + 0.5f, f2 = x2 / len, dy = mix(k == 0 ? -0.9f : 0.9f, k == 0 ? -0.2f : 0.2f, f2 * f2) - y, dz = s * mix(k == 0 ? 2.4f : 3.0f, 0.2f, f2 * f2) - z;
            for (int o = 0; o < 2; o++) { for (int i = 0; i <= 6; i++) { float g = i / 6f, xx = Math.max(0.4f, x - 3.5f * (1 - g)), ff = xx / len; m.point(xx, mix(k == 0 ? -0.9f : 0.9f, k == 0 ? -0.2f : 0.2f, ff * ff), s * mix(k == 0 ? 2.4f : 3.0f, 0.2f, ff * ff), (o == 0 ? 0.26f : 0.15f) * g, alpha(o == 0 ? EDGE : BLACK, (o == 0 ? 0.6f : 0.97f) * end)); }
            m.ribbon(SOFT, false, 0, 0.5f); }
            needle(m, x, y, z, 0.5f, dy, dz, 2.3f, 0.26f, end);
        }
    }
    /** Where the needles land: they drive in from all round and above and stand in the foe like pins in a doll, a pool under it. */
    private void pins(MagicMesh m, float t, float dur, float p) {
        float end = 1 - smooth((t - dur + 7) / 7), floor = -1;
        pool(m, 0, floor + 0.01f, 0, 1.9f * p * ease(t / 3), end, t, 23);
        for (int i = 0; i < 7; i++) {
            float a = i * TAU / 7 + 0.35f, c = cos(a), d = sin(a), high = i % 2 == 0 ? 1.9f : 0.9f, go = ease((t - (i % 3) * 0.7f) / 3);
            if (go <= 0) continue;
            float q = mix(3.6f, 0.2f, go) * p, y = 0.1f + high * mix(1.6f, 0.25f, go) * p, l = (2.7f + 0.5f * (i % 2)) * p * (1 - 0.5f * smooth((t - dur + 7) / 7));
            needle(m, c * q, y - (1 - end) * 0.6f, d * q, -c, -high * 0.6f, -d, l, 0.17f * p, end);
        }
        for (int i = 0; i < 6; i++) {                                                  // and the pool bristles back up
            float a = i * TAU / 6, c = cos(a), d = sin(a), up = ease((t - 2) / 3) * end;
            needle(m, c * 1.7f * p, floor + (1.0f + 0.5f * (i % 2)) * p * up, d * 1.7f * p, c * 0.45f, 1, d * 0.45f, 1.3f * p * up, 0.13f * p, up);
        }
        shock(m, floor, 2.4f * p, t / 10, EDGE);
    }
    /** Shadow Slip: you sink into your own shadow, it races along the ground with a fin standing out of it, and you rise from it where it stops. */
    private void slip(MagicMesh m, float t, float dur, float len) {
        float end = 1 - smooth((t - dur + 7) / 7), floor = -1, sink = smooth((t - 1) / 5), go = smooth((t - 3) / 7), head = len * go;
        pool(m, 0, floor, 0, 1.7f * ease((t + 1) / 3) * (1 - 0.6f * smooth((t - 9) / 6)), 1 - smooth((t - 11) / 6), t, 4);
        if (sink < 1) man(m, 0, floor + 0.02f, 0, 0.062f, PI * 0.5f, -0.5f, 0.5f, 0.2f, 1 - sink, 1);
        for (int i = 0; i < 6; i++) {                                                  // tongues of shadow that pull him under
            float a = i * TAU / 6 + 0.4f, up = sin(PI * clamp((t - i % 2) / 8f)), c = cos(a), d = sin(a);
            if (up > 0.05f) needle(m, c * 0.45f, floor + 1.8f * up, d * 0.45f, -c * 0.6f, 0.5f, -d * 0.6f, 1.9f * up, 0.16f, 1);
        }
        for (int o = 0; o < 2; o++) for (int s = -1; s <= 1; s++) {                   // the wake: one broad road and two ripples that spread
            float tail = Math.max(0, head - 7);
            for (int i = 0; i <= 14; i++) { float f = i / 14f, x = mix(tail, head, f), w = s == 0 ? 0.95f * sin(PI * clamp(0.1f + 0.82f * f)) : 0.24f * sin(PI * clamp(f)), z = s * (2.5f - 1.7f * f) + 0.12f * sin(x * 2.4f - t * 1.3f); m.point(x, floor + 0.035f + 0.01f * o + (s != 0 ? 0.02f : 0), z, (o == 0 ? 1.4f : 1) * w, alpha(o == 0 ? EDGE : BLACK, (o == 0 ? 0.8f : 0.97f) * end * (1 - smooth((t - 12) / 8)))); }
            m.blade(SOFT, false, 0, 0.5f, 0, 0, 1);
        }
        float swim = smooth((t - 3) / 2) * (1 - smooth((t - 10) / 3));
        if (swim > 0.02f) for (int k = 0; k < 5; k++) {                               // fins: the great one in front, two pairs spreading behind it
            int side = k == 0 ? 0 : k % 2 == 1 ? 1 : -1, row = (k + 1) / 2;
            float x = Math.max(0, head - row * 1.3f), z = side * (0.5f + 0.7f * row), h = (2.9f - 0.6f * row) * swim;
            point3(m, x, floor, z, -0.8f * h, h, side * 0.25f * h, 0.36f * h / 1.7f, 0.36f, 0.2f, 0.3f, 4, 0, BLACK, RIM, 1);
            m.point(x + 0.34f * h, floor + 0.05f, z, 0.07f, alpha(EDGE, 1)); m.point(x - 0.2f * h, floor + 0.62f * h, z + side * 0.15f * h, 0.07f, alpha(EDGE, 1)); m.point(x - 0.8f * h, floor + h, z + side * 0.25f * h, 0.015f, alpha(PALE, 1)); m.ribbon(SOFT, false, 0, 0.5f);
        }
        float there = ease((t - 9) / 3);
        if (there <= 0) return;
        pool(m, len, floor + 0.005f, 0, 2.7f * there, end, t, 6);
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + 0.1f, c = cos(a), d = sin(a), up = ease((t - 9 - i % 2) / 3) * end; needle(m, len + c * 2.5f, floor + (2.6f + 0.8f * (i % 2)) * up, d * 2.5f, c * 0.3f, 1, d * 0.3f, 2.8f * up, 0.3f, up); }
        float peel = smooth((t - 16) / (dur - 18));                                    // the shadow he wore peels down off him, petal by petal
        for (int i = 0; i < 8; i++) {
            float a = i * TAU / 8 + 0.2f, c = cos(a), d = sin(a), top = 3.0f * there * (1 - peel);
            for (int j = 0; j <= 6; j++) { float v = j / 6f, q = 1.55f + 1.1f * peel * v * v + 0.35f * sin(PI * v), y = floor + top * v - 0.3f * peel * v * v; m.point(len + c * q, Math.max(floor + 0.04f, y), d * q, 0.56f * (1 - v * 0.85f), alpha(j >= 5 ? PALE : j == 4 ? EDGE : BLACK, end)); }
            m.blade(SOFT, false, 0, 0.5f, -d, 0, c);
        }
        float run = (t - 10) / 10;                                                     // the splash he comes up with
        if (run > 0 && run < 1) for (int pass = 0; pass < 2; pass++) {
            float q = 3.6f * ease(run);
            for (int i = 0; i <= 28; i++) { float w = TAU * i / 28, k = q * (i % 2 == 0 ? 1 : 0.9f); m.point(len + cos(w) * k, floor + 0.05f + 0.01f * pass, sin(w) * k, (pass == 0 ? 0.34f : 0.17f) * (1 - run), alpha(pass == 0 ? BLACK : EDGE, 1 - run * run)); }
            m.blade(SOFT, false, 0, 0.5f, 0, 0, 1);
        }
    }
    /** Umbral Shroud (on you, +x = where you look): cloth of shadow climbs round you from behind, a hood stands over your head, a long scarf streams out, and it all crumbles: you are gone. */
    private void shroud(MagicMesh m, float t, float dur) {
        float on = 1 - smooth((t - 22) / 8), up = ease((t + 1) / 9);
        pool(m, 0, 0, 0, 1.6f * ease((t + 1) / 3), 1 - smooth((t - 24) / 8), t, 9);
        if (on > 0) {
            int n = 20;                                                                // the cloak: one heavy cloth round your back and sides, the front left open
            for (int row = 0; row < 5; row++) for (int i = 0; i <= n; i++) {
                float v = row / 4f, a = PI + (i / (float) n - 0.5f) * 4.1f, mid = 1 - Math.abs(i / (float) n - 0.5f) * 2, fold = sin(i * 1.7f + t * 0.4f);
                float top = (1.1f + 0.55f * mid * mid) * up, q = 1.35f - 0.65f * (float) Math.sqrt(v) + 0.16f * fold * (1.1f - v), y = 0.05f + top * v * (row == 4 && i % 2 == 0 ? 1.22f : 1);
                m.node(cos(a) * q, y, sin(a) * q, 0.5f, 0.5f, alpha(blend(BLACK, RIM, clamp(0.5f + 0.6f * fold)), 0.97f * on));
            }
            m.net(SOFT, false, n + 1);
            for (int lip = 0; lip < 2; lip++) {
                for (int i = 0; i <= n; i++) {
                    float v = lip, a = PI + (i / (float) n - 0.5f) * 4.1f, mid = 1 - Math.abs(i / (float) n - 0.5f) * 2, fold = sin(i * 1.7f + t * 0.4f);
                    float top = (1.1f + 0.55f * mid * mid) * up, q = 1.35f - 0.65f * v + 0.16f * fold * (1.1f - v), y = 0.05f + top * v * (lip == 1 && i % 2 == 0 ? 1.22f : 1);
                    m.point(cos(a) * q, y + 0.02f, sin(a) * q, 0.055f, alpha(EDGE, on));
                }
                m.ribbon(SOFT, false, 0, 0.5f);
            }
            float hood = ease((t - 3) / 5) * on;                                       // the hood standing over your head, two eyes burning under its peak
            if (hood > 0.03f) {
                for (int row = 0; row < 4; row++) for (int i = 0; i <= 10; i++) {
                    float a = -0.5f + i / 10f * (PI + 1.0f), v = row / 3f, rad = (0.82f - 0.6f * v * v) * hood, x = -0.95f + 0.85f * v + (row == 3 ? 0.1f : 0);
                    m.node(x - 0.3f * (1 - sin(clamp(a / PI) * PI)) * v, 1.75f + rad * sin(a) + 0.35f * v * hood, rad * cos(a) * 1.05f, 0.5f, 0.5f, alpha(blend(BLACK, RIM, 0.15f + 0.6f * v * clamp(sin(a))), 0.98f * on));
                }
                m.net(SOFT, false, 11);
                for (int i = 0; i <= 10; i++) { float a = -0.5f + i / 10f * (PI + 1.0f), rad = 0.22f * hood; m.point(0, 2.1f * 1 + rad * sin(a) * 1.0f - 0.0f, rad * cos(a), 0.01f, alpha(EDGE, 0)); }
                for (int i = 0; i <= 10; i++) { float a = -0.5f + i / 10f * (PI + 1.0f), rad = 0.82f * hood; m.point(-0.95f, 1.75f + rad * sin(a), rad * cos(a) * 1.05f, 0.06f, alpha(EDGE, on)); }
                m.ribbon(SOFT, false, 0, 0.5f);
                for (int e = -1; e <= 1; e += 2) { m.point(-0.55f, 2.2f, e * 0.52f, 0.015f, alpha(PALE, 0)); m.point(-0.5f, 2.3f, e * 0.33f, 0.085f * hood, alpha(PALE, on)); m.point(-0.55f, 2.19f, e * 0.09f, 0.02f, alpha(EDGE, on)); m.ribbon(SOFT, false, 0, 0.5f); }
            }
            for (int e = -1; e <= 1; e += 2) {                                         // the two ends of the scarf
                for (int i = 0; i <= 9; i++) { float f = i / 9f, x = -1.0f - 2.1f * f * ease(t / 10); X[i] = x; Y[i] = 1.45f + 0.45f * e * f + 0.25f * sin(f * 7 - t * 0.7f + e) * f; Z[i] = e * (0.35f + 0.55f * f) + 0.18f * cos(f * 6 - t * 0.6f) * f; W[i] = 0.17f * (1 - f) * on + 0.005f; }
                for (int pass = 0; pass < 2; pass++) { for (int i = 0; i <= 9; i++) m.point(X[i], Y[i], Z[i], W[i] * (pass == 0 ? 1.3f : 1), alpha(pass == 0 ? EDGE : BLACK, on)); m.ribbon(RIBBON, false, 0, 0.5f); }
            }
        }
        for (int i = 0, n = m.some(26, 14); i < n; i++) {                              // what it crumbles into
            float age = (t - 18 - 6 * rnd(i, 2)) / 10; if (age <= 0 || age >= 1) continue;
            float a = PI + (rnd(i, 3) - 0.5f) * 3.6f, q = 0.9f + 1.2f * age, x = cos(a) * q - 0.6f * age, y = 0.2f + 2.2f * rnd(i, 4) - 0.6f * age, z = sin(a) * q, h = 0.17f * (1 - age);
            box(m, x, y, z, h, 0, 0, 0, h * cos(age * 6 + i), h * sin(age * 6 + i), 0, -h * sin(age * 6 + i), h * cos(age * 6 + i), BLACK, RIM, 1 - age * age);
        }
        smoke(m, 1.15f, 0.2f, 0.4f, 0.75f * (1 - smooth((t - 22) / 10)) * ease(t / 4), t, 7, 3);
    }
    /** Veil of Night: a curtain of darkness is flung from your hand and sweeps out over everything before you; a great shut eye is on it. */
    private void veil(MagicMesh m, float t, float dur, float len) {
        float on = 1 - smooth((t - dur + 8) / 8), out = ease((t + 1) / 11), fall = smooth((t - dur + 11) / 11), rr = 1.8f + (len - 1.8f) * out;
        float floor = -1.45f, far = clamp((rr - 1.8f) / 4), top = mix(-0.25f, 1.7f, far) * (1 - fall) + (floor + 0.1f) * fall;
        int n = 24;
        for (int row = 0; row < 4; row++) for (int i = 0; i <= n; i++) {
            float a = (i / (float) n * 2 - 1) * 1.05f, fold = sin(i * 1.55f + t * 0.45f), v = row / 3f, h = top + (i % 4 == 0 ? 0.55f : i % 2 == 0 ? 0.1f : -0.2f) * (1 - fall);
            float q = rr + 0.32f * fold * (0.4f + v) - 0.5f * v * v * far, y = floor + (h - floor) * v, side = smooth((1 - Math.abs(a) / 1.05f) * 4);
            m.node(cos(a) * q, y, sin(a) * q, 0.5f, 0.5f, alpha(blend(BLACK, HAZE1, clamp(0.35f + 0.65f * fold) * (0.25f + 0.55f * v)), (row == 0 ? 0.9f : 0.97f) * on * (0.3f + 0.7f * side)));
        }
        m.net(SOFT, false, n + 1);
        for (int lip = 0; lip < 2; lip++) {                                            // the violet hems
            for (int i = 0; i <= n; i++) {
                float a = (i / (float) n * 2 - 1) * 1.05f, fold = sin(i * 1.55f + t * 0.45f), v = lip == 0 ? 1 : 0, h = top + (i % 4 == 0 ? 0.55f : i % 2 == 0 ? 0.1f : -0.2f) * (1 - fall);
                float q = rr + 0.32f * fold * (0.4f + v) - 0.5f * v * v * far;
                m.point(cos(a) * q, floor + (h - floor) * v + 0.03f, sin(a) * q, lip == 0 ? 0.1f : 0.07f, alpha(lip == 0 ? PALE : EDGE, on));
            }
            m.ribbon(SOFT, false, 0, 0.5f);
        }
        float eye = smooth((t - 4) / 4) * on * (1 - fall), size = 1.15f * far + 0.2f, y = mix(floor, top, 0.68f);
        if (eye > 0.03f) for (int s = -1; s <= 1; s += 2) {                            // two great eyes shutting on it: a lid and five lashes each
            float cz = s * 0.37f * rr, x = rr * cos(0.38f) - 0.7f;
            for (int i = 0; i <= 10; i++) { float f = i / 5f - 1; m.point(x, y - 0.3f * size * (1 - f * f), cz + f * size, (0.04f + 0.15f * (1 - f * f)) * eye, alpha(PALE, eye)); }
            m.ribbon(SOFT, false, 0, 0.5f);
            for (int i = -2; i <= 2; i++) {
                float f = i * 0.36f, yy = y - 0.3f * size * (1 - f * f);
                m.point(x, yy, cz + f * size, 0.11f * eye, alpha(PALE, eye)); m.point(x, yy - 0.45f * size, cz + f * size * 1.45f, 0.02f, alpha(EDGE, eye)); m.ribbon(SOFT, false, 0, 0.5f);
            }
        }
        for (int i = 0; i < 7; i++) {                                                  // feelers on the ground from your feet to the curtain
            float a = (i / 3f - 1) * 1.05f, c = cos(a), d = sin(a);
            for (int pass = 0; pass < 2; pass++) { for (int j = 0; j <= 8; j++) { float f = j / 8f, q = 0.5f + (rr - 0.3f) * f, w = 0.25f * sin(f * 8 + i + t * 0.3f) * f; m.point(c * q - d * w, floor + 0.03f + 0.01f * pass, d * q + c * w, (pass == 0 ? 0.42f : 0.3f) * (0.35f + 0.65f * f), alpha(pass == 0 ? EDGE : BLACK, on)); } m.blade(SOFT, false, 0, 0.5f, -d, 0, c); }
        }
        for (int i = 0, k = m.some(14, 7); i < k; i++) { float a = (rnd(i, 8) * 2 - 1) * 1.1f, q = rr - 0.4f - 1.2f * frac(t / 12 + rnd(i, 9)); if (q > 1.8f) puff(m, cos(a) * q, floor + 0.3f, sin(a) * q, 0.45f, HAZE0, HAZE1, 0.8f * on, i, t); }
    }

    // ------------------------------------------------------------------ zone
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        float end = 1 - smooth((t - dur + 8) / 8);
        switch (spell) {
            case STEP -> garden(m, t, dur, r, end);
            case SHROUD -> shroud(m, t, dur);
            case DOUBLE -> decoy(m, t, dur);
            case BIND -> playground(m, t, dur, r, end);
            case REALM -> realm(m, t, dur, r, end);
            case SIGHT -> sight(m, t, dur, r, end);
            case CANIS, GALLUS, FELIS, EQUUS -> union(m, spell, t, dur, end);
            case TRAVEL -> door(m, t, dur, r, end);
            case CALL -> talons(m, t, dur, r, end);
            case HUNT -> hunt(m, t, dur, r, end);
            case MONUMENT -> monument(m, t, dur, r, end);
            case GRASP -> grasp(m, t, dur, r, end);
            case ERUPT -> eruption(m, t, dur, r, end);
            case NIGHTFALL -> night(m, t, dur, r, end);
            case PRISON -> prison(m, t, dur, r, end);
            case WALPURGIS -> walpurgis(m, t, dur, r, end);
            default -> { return false; }
        }
        return true;
    }
    /** Dark Garden Invitation: black grass springs up, arms curl over from all sides like a great flower, close, and drag down into the floor. */
    private void garden(MagicMesh m, float t, float dur, float r, float end) {
        float open = ease(t / (0.18f * dur)), shut = smooth((t - 0.34f * dur) / (0.22f * dur)), drag = smooth((t - 0.62f * dur) / (0.24f * dur));
        pool(m, 0, 0, 0, r * 1.05f * open, end, t, 1);
        for (int i = 0, n = m.some(9, 5); i < n; i++) { float a = i * TAU / n + 0.4f; creeper(m, cos(a) * r * 0.7f, sin(a) * r * 0.7f, cos(a) * r * 1.75f, sin(a) * r * 1.75f, 0.2f, open, t, i, end); }
        for (int i = 0, n = m.some(16, 8); i < n; i++) {
            float a = i * TAU / n + 0.2f, q = r * (0.92f + 0.2f * rnd(i, 3)), hi = (0.35f + 0.45f * rnd(i, 4)) * open * end, lean = 0.3f * sin(t * 0.12f + i), c = cos(a), d = sin(a);
            for (int pass = 0; pass < 2; pass++) { for (int j = 0; j < 4; j++) { float f = j / 3f; m.point(c * (q - lean * f * f) - d * 0.12f * f * f * (i % 2 * 2 - 1), hi * f, d * (q - lean * f * f) + c * 0.12f * f * f * (i % 2 * 2 - 1), (pass == 0 ? 0.10f : 0.062f) * (1 - f * 0.95f), pass == 0 ? EDGE : BLACK); } m.ribbon(SOFT, false, 0, 0.5f); }
        }
        float g = ease((t - 1) / (0.28f * dur)) * (1 - drag * drag);
        for (int i = 0; i < 5; i++) {
            float a = i * TAU / 5 + 0.25f, c = cos(a), d = sin(a), high = (i % 2 == 0 ? 2.5f : 1.9f) * (1 - 0.95f * drag), in = mix(1.75f, 0.7f, shut) * (1 - 0.6f * drag);
            arm(m, c * r * 0.92f, -0.1f, d * r * 0.92f, c * r * mix(1.05f, 1.2f, shut), high * mix(0.6f, 1.45f, shut), d * r * mix(1.05f, 1.2f, shut), c * in, mix(high, high * 0.66f, shut), d * in, 0, 0.3f, 0, g, 0.40f, 0.95f, 0.04f + 0.55f * shut, m.some(7, 5));
        }
        smoke(m, r * 0.85f, 0.25f, 0.55f, 0.55f * open * end, t, 7, 3);
    }
    /** Kids' Playground: little shadows of him climb out of the pool, run in a ring about the ones inside, then all pile on and hold. */
    private void playground(MagicMesh m, float t, float dur, float r, float end) {
        float open = ease(t / 9), pile = smooth((t - 0.42f * dur) / 8), sink = smooth((t - dur + 14) / 12);
        pool(m, 0, 0, 0, r * open, end, t, 2);
        for (int i = 0; i < 7; i++) {
            float a0 = i * TAU / 7, a = a0 + 0.085f * Math.min(t, 0.42f * dur) + 0.03f * t * (1 - pile), q = mix(mix(r * 0.95f, r * 0.62f, smooth((t - 8) / (0.3f * dur))), 0.85f, pile), c = cos(a), d = sin(a);
            float g = ease((t - 0.7f * i) / 9) * (1 - sink), hop = Math.abs(sin(t * 0.5f + i * 1.9f)) * (0.45f * (1 - pile) + 0.06f) * clamp((t - 9) / 4) + (i % 3 == 0 ? 0.7f : 0) * pile * (1 - sink);
            float yaw = atan2(-c, -d) + mix(-1.25f, 0, pile), run = sin(t * 0.8f + i * 2) * (1 - pile);
            man(m, c * q, hop, d * q, 0.052f + 0.004f * (i % 3), yaw, mix(run * 1.3f, -1.9f - 0.3f * sin(t * 0.6f + i), pile), mix(-run * 1.3f, -1.5f + 0.3f * sin(t * 0.7f + i), pile), run, g, 1);
            creeper(m, 0, 0, c * q, d * q, 0.16f, open, t, i, end * 0.9f);
        }
        float hold = ease((t - 0.4f * dur) / 8) * (1 - sink);
        for (int i = 0; i < 4; i++) { float a = i * TAU / 4 + 0.45f, c = cos(a), d = sin(a); arm(m, c * 1.3f, -0.1f, d * 1.3f, c * 1.6f, 1.1f, d * 1.6f, c * 0.45f, 0.8f, d * 0.45f, 0, 0.7f, 0, hold, 0.3f, 0.5f, 0.75f, m.some(7, 5)); }
        smoke(m, r * 0.9f, 0.2f, 0.55f, 0.5f * open * end, t, 11, 5);
    }
    /** Shadow Realm: the floor turns to living shadow; veins crawl out through it, its rim stands up in ragged tongues and eyes open all over. */
    private void realm(MagicMesh m, float t, float dur, float r, float end) {
        float open = ease(t / (0.2f * dur));
        pool(m, 0, 0, 0, r * open, end * 0.94f, t, 4);
        for (int i = 0, n = m.some(13, 8); i < n; i++) {
            float a = i * TAU / n + 0.3f * sin(i * 3.1f), q = r * (1.05f + 0.22f * sin(t * 0.07f + i * 2.3f));
            creeper(m, cos(a + 0.7f) * r * 0.25f, sin(a + 0.7f) * r * 0.25f, cos(a) * q, sin(a) * q, 0.24f, open, t * 0.8f, i * 2, end);
        }
        for (int i = 0, n = m.some(30, 16); i < n; i++) {                             // the rim stands up in tongues that curl inwards
            float a = i * TAU / n, w = 0.5f + 0.5f * sin(t * 0.11f + i * 2.7f), hi = (0.5f + 1.0f * w * rnd(i, 8) + 0.35f * (i % 3 == 0 ? 1 : 0)) * open * end, c = cos(a), d = sin(a), q = r * open * 0.98f;
            for (int pass = 0; pass < 2; pass++) { for (int j = 0; j < 5; j++) { float f = j / 4f, in = 0.55f * f * f * hi, sw = 0.18f * sin(t * 0.14f + i + f * 3) * f; m.point(c * (q - in) - d * sw, hi * sin(f * 1.9f), d * (q - in) + c * sw, (pass == 0 ? 0.30f : 0.23f) * (1 - f * 0.97f), pass == 0 ? alpha(EDGE, 0.8f) : BLACK); } m.ribbon(SOFT, false, 0, 0.5f); }
        }
        for (int i = 0, n = m.some(14, 8); i < n; i++) {
            float a = i * 2.39996f, q = r * (0.3f + 0.62f * frac(i * 0.618f)), blink = 1 - span(frac(t / 37 + i * 0.29f), 0.8f, 0.84f, 0.86f, 0.9f), o = ease((t - 8 - i * 1.6f) / 6) * blink * end, s = 0.12f + 0.09f * rnd(i, 6), c = cos(a), d = sin(a);
            m.facing(c * q, 0.4f, d * q, V); float ax = V[3], az = V[5];
            for (int k = -1; k <= 1; k += 2) glint(m, c * q + ax * s * 1.5f * k, 0.3f + s, d * q + az * s * 1.5f * k, s, o, 0xFF8A5CE8, PALE, 1);
        }
        for (int i = 0, n = m.some(5, 3); i < n; i++) { float a = i * 2.1f + 1, q = r * 0.62f, b = frac(t / 26 + i * 0.37f); heap(m, cos(a) * q, 0, sin(a) * q, 0.55f * sin(PI * b) * open * end, 0.8f, BLACK, 0xFF2A1F44, i); }
        smoke(m, r * 0.8f, 0.2f, 0.65f, 0.45f * open * end, t, 13, 1);
    }
    /** Heaven's Shadow Second Sight: one great eye looks out of the floor and one over his head; veins run out and open an eye wherever they end. */
    private void sight(MagicMesh m, float t, float dur, float r, float end) {
        float open = ease(t / (0.14f * dur)), lids = 1 - span(t, 0.55f * dur, 0.58f * dur, 0.6f * dur, 0.64f * dur);
        pool(m, 0, 0, 0, 1.7f * open, end, t, 6);
        floorEye(m, 0, 0, 1.35f * open, 0.5f * PI, open * lids, end);
        for (int i = 0, n = m.some(9, 6); i < n; i++) {
            float a = i * TAU / n + 0.35f, q = r * (0.62f + 0.38f * frac(i * 0.618f)), g = ease((t - 2) / (0.3f * dur)), c = cos(a), d = sin(a), o = ease((t - 0.2f * dur - i) / 5) * end;
            creeper(m, c * 1.2f, d * 1.2f, c * q, d * q, 0.16f, g, t, i, end);
            pool(m, c * q, 0, d * q, 0.62f * o, end, t, i);
            floorEye(m, c * q, d * q, 0.44f, a + 0.5f * PI, o, end);
            if (o > 0.1f) { for (int j = 0; j < 4; j++) { float f = j / 3f; X[j] = c * q; Y[j] = 0.95f * f * o; Z[j] = d * q; W[j] = 0.13f * (1 - 0.5f * f); } rimmed(m, 4, 5, BLACK, RIM, end); cubeEye(m, c * q, 1.25f * o, d * q, 0.31f, o, end); }
        }
        float o = ease((t - 3) / 7) * end, bob = 0.06f * sin(t * 0.2f);
        greatEye(m, 3.1f + bob, o, o * lids);
        shock(m, 0, r * 1.2f, t / (0.5f * dur), EDGE);
        shock(m, 0, r * 1.2f, (t - 0.28f * dur) / (0.5f * dur), EDGE);
    }
    /** The great eye over his head: thick black lids with lashes of shadow, a pale ball, a violet iris that looks about. */
    private static void greatEye(MagicMesh m, float y, float on, float open) {
        if (on <= 0.05f) return;
        m.facing(0, y, 0, V); float cx = V[3], cz = V[5], fx = V[0], fz = V[2], w = 1.35f * on, h = 0.78f * open + 0.04f, look = 0.3f * sin(y * 40);
        eye(m, fx * 0.02f, y, fz * 0.02f, w * 0.98f, open, PALE, 1);
        for (int k = 0; k < 2; k++) { for (int j = 0; j < 7; j++) { float a = PI * j / 6, u = cos(a) * w; X[j] = cx * u + fx * 0.22f * sin(a); Y[j] = y + (k == 0 ? h : -h * 0.8f) * sin(a) * 0.9f; Z[j] = cz * u + fz * 0.22f * sin(a); W[j] = (0.05f + 0.15f * sin(a)) * on; } rimmed(m, 7, 6, BLACK, RIM, 1); }
        for (int pass = 0; pass < 2; pass++) { for (int j = 0; j < 5; j++) { float u = j / 2f - 1, half = (pass == 0 ? 0.34f : 0.10f) * w * (1 - u * u * 0.85f), v = u * h * 0.62f * (pass == 0 ? 1 : 0.9f); m.point(cx * look + fx * (0.3f + 0.03f * pass), y + v, cz * look + fz * (0.3f + 0.03f * pass), half, pass == 0 ? 0xFF7A48E0 : BLACK); } m.blade(SOFT, false, 0, 0.5f, cx, 0, cz); }
        for (int i = 0; i < 5; i++) { float a = PI * (0.2f + 0.15f * i), u = cos(a) * w; for (int j = 0; j < 3; j++) { float f = j / 2f; X[j] = cx * u * (1 + 0.35f * f); Y[j] = y + h * sin(a) * 0.9f + 0.6f * f * on; Z[j] = cz * u * (1 + 0.35f * f); W[j] = 0.09f * (1 - 0.95f * f) * on; } rimmed(m, 3, 4, BLACK, RIM, 1); }
    }
    /** Shadow Travel: a door of shadow stands up out of the floor, dark and moving inside, and runs back into it. */
    private void door(MagicMesh m, float t, float dur, float r, float end) {
        float g = ease(t / (0.22f * dur)) * (1 - smooth((t - 0.68f * dur) / (0.28f * dur))), w = r * 0.95f, h = 2.8f * g;
        pool(m, 0, 0, 0, r * 1.35f * ease(t / 4), end, t, 8);
        for (int i = 0; i < 3; i++) { float k = (i - 1) * 0.55f; creeper(m, 0, k, 2.6f, k * 2.2f, 0.2f, ease(t / 6), t, i, end); creeper(m, 0, k, -2.6f, k * 2.2f, 0.2f, ease(t / 6), t, i + 3, end); }
        if (h < 0.08f) return;
        int n = m.some(24, 14);
        for (int face = -1; face <= 1; face += 2) for (int pass = 0; pass < 2; pass++) {
            for (int side = 0; side < 2; side++) for (int i = 0; i <= n; i++) {                                  // the frame: two posts and a pointed arch
                float f = i / (float) n * 2 - 1, q = Math.abs(f), leg = 0.68f, u = clamp((q - 0.0f) / (1 - leg)), arch = clamp((1 - q) / (1 - leg));
                float out = side == 0 ? pass == 0 ? 0 : 0.82f : 1, ragged = side == 1 ? 0.10f * sin(i * 2.9f + t * 0.5f) + 0.07f * sin(i * 5.3f - t * 0.4f) : 0, rim = pass == 1 && side == 1 ? 1.09f : 1;
                float z, y; if (q > leg) { float v = (q - leg) / (1 - leg); z = Math.signum(f) * w * (1 + out * 0.55f); y = h * (1 - v) * (0.72f + 0.02f * out); } else { float v = q / leg; z = Math.signum(f) * w * v * (1 + out * 0.55f); y = h * (mix(1.0f, 0.72f, v * v) + out * 0.26f * (1 - 0.6f * v)); }
                m.node(face * 0.14f - face * 0.004f * pass, y * (side == 1 ? rim : 1) + ragged, z * (side == 1 ? rim : 1) + ragged * Math.signum(f), 0.5f, 0.5f, pass == 0 ? BLACK : alpha(EDGE, side == 0 ? 0 : 0.5f));
            }
            if (pass == 0) m.net(MOON, false, n + 1); else m.net(SOFT, false, n + 1);
        }
        for (int i = 0; i <= 10; i++) for (int j = 0; j <= 6; j++) {                                              // the dark that moves inside
            float u = i / 10f * 2 - 1, v = j / 6f, y = h * v * mix(1.0f, 0.72f, u * u);
            m.node(0.12f * sin(y * 3 - t * 0.5f + u * 2), y, u * w, 0.5f, 0.5f, alpha(blend(BLACK, 0xFF3A2870, 0.5f + 0.5f * sin(u * 4 + v * 6 - t * 0.6f)), 0.86f * (1 - 0.35f * v)));
            if (i == 10 && j == 6) break;
        }
        m.net(SOFT, false, 7);
        for (int i = 0, k = m.some(8, 4); i < k; i++) { float f = frac(t / 16 + i * 0.381f), s = i % 2 * 2 - 1; puff(m, s * (0.2f + 0.7f * f), h * f * 0.8f, (rnd(i, 3) - 0.5f) * 2 * w, 0.28f * (1 - f) * g, HAZE0, HAZE1, 0.85f, i, t); }
    }
    /** Walgner's Call, on the one who heard it: a rooster's claw of shadow grips the floor under him, black feathers reel round his head. */
    private void talons(MagicMesh m, float t, float dur, float r, float end) {
        float g = ease(t / 5);
        pool(m, 0, 0, 0, r * 0.9f * g, end, t, 9);
        float drop = (1 - ease(t / 6)) * 3.0f, ankle = 2.5f + drop;                    // Walgner's foot stamps down on the foe
        for (int j = 0; j < 5; j++) { float f = j / 4f; X[j] = -0.5f * f; Y[j] = ankle + 3.0f * f; Z[j] = 0; W[j] = (j % 2 == 0 ? 0.40f : 0.32f) * (1 + 0.5f * f * f) * g; }
        rimmed(m, 5, 7, 0xFF4A2A08, ORANGE, end);
        for (int k = 0; k < 4; k++) {
            float a = k == 3 ? PI : (k - 1) * 0.95f, c = cos(a), d = sin(a), l = r * (k == 3 ? 1.5f : 2.0f);
            creeper(m, 0, 0, c * l * 1.3f, d * l * 1.3f, 0.34f, g, 0, k * 4, end);
            for (int j = 0; j < 6; j++) { float f = j / 5f; X[j] = c * l * f; Y[j] = ankle + 0.7f * sin(PI * f) - 1.6f * f * f; Z[j] = d * l * f; W[j] = 0.36f * (1 - 0.45f * f) * (j % 2 == 0 ? 1.2f : 0.8f) * g; }
            float hx = X[5], hy = Y[5], hz = Z[5]; rimmed(m, 6, 6, 0xFF4A2A08, ORANGE, end);
            point3(m, hx, hy, hz, -c * 0.45f * g, -1.3f * g, -d * 0.45f * g, 0.24f * g, 0.02f, 0.3f, 1, 5, k, BLACK, RED, end);
        }
        for (int i = 0; i < 5; i++) {
            float a = i * TAU / 5 + t * 0.24f, c = cos(a), d = sin(a), y = 3.9f + drop + 0.14f * sin(t * 0.3f + i * 2), q = 1.1f;
            for (int pass = 0; pass < 2; pass++) { for (int j = 0; j < 5; j++) { float f = j / 4f, b = a - 0.75f * f; m.point(cos(b) * q, y + 0.12f * f, sin(b) * q, (pass == 0 ? 0.24f : 0.16f) * sin(PI * clamp(0.1f + 0.85f * f)) * g, pass == 0 ? alpha(RED, end) : alpha(BLACK, end)); } m.blade(SOFT, false, 0, 0.5f, 0, 1, 0); }
        }
    }
    /** Dark Prison Hunting Ground: a ragged wall of shadow closes the world off; inside it the pack prowls and springs, and eyes watch from the wall. */
    private void hunt(MagicMesh m, float t, float dur, float r, float end) {
        float open = ease(t / 12), up = ease((t - 2) / 16) * end;
        pool(m, 0, 0, 0, r * open, end * 0.9f, t, 10);
        int n = m.some(48, 32);
        for (int j = 0; j < 4; j++) for (int i = 0; i <= n; i++) {
            float a = TAU * (i % n) / n, c = cos(a), d = sin(a), q = wallAt(j, a, r * open, t);
            float near = c * (m.eye(0) - c * q) + d * (m.eye(2) - d * q) > 0 ? 0.14f : 0.97f;          // the side towards a watcher outside stays thin
            m.node(c * q, wallHigh(j, i % n, a, t, up), d * q, 0.5f, 0.5f, alpha(j == 0 ? 0xFF2E1F55 : j == 1 ? 0xFF22163F : 0xFF05030A, near));
        }
        m.net(SOFT, false, n + 1);
        for (int k = 0; k < 4; k++) {
            for (int i = k * n / 4; i <= (k + 1) * n / 4; i++) { float a = TAU * (i % n) / n, q = wallAt(3, a, r * open, t), c = cos(a), d = sin(a); m.point(c * q, wallHigh(3, i % n, a, t, up), d * q, 0.06f, alpha(EDGE, c * (m.eye(0) - c * q) + d * (m.eye(2) - d * q) > 0 ? 0.3f * end : end)); }
            m.ribbon(SOFT, false, 0, 0.5f);
        }
        for (int i = 0, k = m.some(14, 8); i < k; i++) {                                          // veins that creep up the wall
            float a = i * TAU / k + 0.1f;
            for (int j = 0; j < 4; j++) { float f = j / 3f, b = a + 0.07f * sin(j * 2.1f + i + t * 0.1f), q = wallAt(j, b, r * open, t) * 0.975f, c = cos(b), d = sin(b); m.point(c * q, wallHigh(0, 0, a, t, up) + f * 3.6f * up, d * q, 0.11f * (1 - 0.9f * f), alpha(EDGE, c * (m.eye(0) - c * q) + d * (m.eye(2) - d * q) > 0 ? 0 : 0.7f * end)); }
            m.ribbon(SOFT, false, 0, 0.5f);
        }
        for (int i = 0, k = m.some(9, 5); i < k; i++) {
            float a = i * TAU / k + 0.3f, q = r * 0.9f, c = cos(a), d = sin(a), y = 1.3f + 1.5f * rnd(i, 3), o = ease((t - 14 - i * 2) / 5) * (1 - span(frac(t / 29 + i * 0.23f), 0.8f, 0.84f, 0.86f, 0.9f)) * end;
            m.facing(c * q, y, d * q, V); float ax = V[3], az = V[5];
            for (int s = -1; s <= 1; s += 2) glint(m, c * q + ax * 0.34f * s, y, d * q + az * 0.34f * s, 0.22f, o, ORANGE, 0xFFFFE080, 1);
        }
        for (int i = 0; i < 5; i++) {
            float a = i * TAU / 5 + t * 0.055f * (i % 2 == 0 ? 1 : 0.8f), phase = frac((t - 16 - i * 7) / 42f), leap = t > 16 + i * 7 ? span(phase, 0, 0.22f, 0.22f, 0.44f) : 0, q = mix(r * 0.62f, 2.4f, leap), c = cos(a), d = sin(a);
            float g = ease((t - 4 - i * 2) / 10) * end, ahead = atan2(-d, c), in = atan2(-c, -d);
            hound(m, c * q, 1.3f * leap, d * q, 0.066f, leap > 0.05f ? phase < 0.22f ? in : in + PI : ahead, -0.5f * leap * (phase < 0.22f ? 1 : -0.5f), t * 0.85f + i * 2, 0.15f + 0.6f * leap, g);
        }
        smoke(m, r * 0.86f, 0.4f, 1.0f, 0.55f * open * end, t, 14, 7);
        shock(m, 0, r, t / 14, EDGE);
    }
    private static float wallAt(int j, float a, float r, float t) { float f = j / 3f; return r * (1.0f - 0.22f * f * f) + 0.18f * sin(a * 9 + f * 4 - t * 0.25f); }
    private static float wallHigh(int j, int i, float a, float t, float up) { float tall = 5.0f * up * (0.85f + 0.15f * sin(a * 5 + t * 0.14f)); return tall * (j == 3 ? i % 4 == 0 ? 1.35f : i % 2 == 0 ? 0.98f : 0.70f : j * 0.29f); }
    /** Monument of Atonement: a black tomb rises round the foe and another comes down on it from above; together they sink into the empty world. */
    private void monument(MagicMesh m, float t, float dur, float r, float end) {
        float open = ease(t / 6), up = ease((t - 2) / 10), fall = clamp((t - 5) / 9), sink = smooth((t - dur + 20) / 17);
        fall *= fall;
        pool(m, 0, 0, 0, 2.2f * r * open, end, t, 11);
        float size = 0.064f * Math.min(1.3f, r / 1.2f);
        rise(m, TOMB, 0, -sink * 3.1f, 0, size, 0, up * (1 - 0.85f * sink), 39, 1);
        if (t > 4) {
            float y = mix(7.8f, 4.6f, fall) - sink * 4.8f;
            TOMB.draw(m, 0, y, 0, size * 1.05f, 0.5f * PI, PI, -y - 0.05f, 99, 0.1f, alpha(0xFFFFFFFF, end));
        }
        for (int i = 0; i < 4; i++) {
            float a = i * TAU / 4 + PI / 4, c = cos(a), d = sin(a);
            arm(m, c * 1.6f, -0.1f, d * 1.6f, c * 2.0f, 1.3f, d * 2.0f, c * 0.75f, 1.1f * (1 - sink), d * 0.75f, 0, 0.6f, 0, ease((t - 10) / 8) * (1 - sink), 0.3f, 0.5f, 0.8f, m.some(6, 4));
        }
        sparks(m, 0, 1.2f, 0, 2.4f * r, (t - 14) / 14, 12, 6, PALE, EDGE);
        smoke(m, 1.5f * r, 0.3f, 0.6f, 0.65f * smooth((t - 13) / 5) * end, t, 8, 4);
    }
    /** Grasping Hands: his own shadow stretches out, two great hands rise from it and close round him. */
    private void grasp(MagicMesh m, float t, float dur, float r, float end) {
        float open = ease(t / 6), g = ease((t - 1) / 9) * (1 - smooth((t - dur + 10) / 9)), shut = smooth((t - 7) / 6), squeeze = 1 - 0.1f * shut * Math.max(0, sin(t * 0.35f));
        pool(m, 0, 0, 0, 1.5f * r * open, end, t, 12);
        for (int s = -1; s <= 1; s += 2) {
            float c = 0.62f * s, d = 0.79f * s, far = r * mix(1.25f, 0.82f, shut) * squeeze, size = 1.55f * Math.min(1.2f, r / 1.4f), in = mix(-0.25f, 0.12f, shut);
            pool(m, c * r * 1.5f, 0.01f, d * r * 1.5f, 0.95f * open, end, t, s + 13);
            if (g <= 0.04f) continue;
            for (int j = 0; j < 7; j++) { float f = j / 6f, q = mix(r * 1.55f, far, f * f); X[j] = c * q; Y[j] = -0.2f + 1.5f * sin(f * 1.6f) * g; Z[j] = d * q; W[j] = size * (0.29f - 0.12f * f); }
            float wx = X[6], wy = Y[6], wz = Z[6]; rimmed(m, 7, m.some(9, 6), BLACK, RIM, 1);
            hand(m, wx, wy + 0.2f * size * g, wz, -c * in, 1, -d * in, -c, -0.1f, -d, size * (0.5f + 0.5f * g), 0.05f + 0.55f * shut, m.some(9, 6), 1);
        }
        for (int i = 0; i < 4; i++) { float a = i * TAU / 4, c = cos(a), d = sin(a); creeper(m, c * r * 0.6f, d * r * 0.6f, c * r * 2.3f, d * r * 2.3f, 0.26f, open, t, i, end); }
        sparks(m, 0, 1.0f, 0, 1.5f * r, (t - 12) / 10, 10, 2, PALE, EDGE);
        smoke(m, r, 0.25f, 0.45f, 0.55f * open * end, t, 7, 6);
    }
    /** Shadow Eruption: the pool boils and throws up a forest of black hands straight into the air. */
    private void eruption(MagicMesh m, float t, float dur, float r, float end) {
        float open = ease(t / 4), out = ease((t - 3) / 6), back = smooth((t - 0.66f * dur) / (0.3f * dur)), g = out * (1 - back);
        pool(m, 0, 0, 0, r * open, end, t * 2, 13);
        for (int i = 0; i < 10; i++) {
            boolean outer = i >= 4; float a = outer ? (i - 4) * TAU / 6 + PI / 6 : i * TAU / 4 + 0.75f, q = r * (outer ? 0.88f : 0.46f), c = cos(a), d = sin(a), high = (outer ? 3.6f : 2.6f) * (0.8f + 0.35f * rnd(i, 5)), lean = 0.75f * sin(i * 2.3f);
            arm(m, c * q * 0.85f, -0.2f, d * q * 0.85f, c * q * 0.8f - d * lean, high * 0.7f, d * q * 0.8f + c * lean, c * q * 1.15f, high * g + 0.1f, d * q * 1.15f, c * q * 3, high, d * q * 3, g, 0.30f, 0.74f, 0.04f + 0.5f * back, m.some(6, 4));
        }
        for (int i = 0, n = m.some(20, 10); i < n; i++) {
            float q = clamp((t - 3 - 4 * rnd(i, 1)) / (0.7f * dur)); if (q <= 0 || q >= 1) continue;
            float a = i * 2.39996f, d = r * (0.2f + 0.9f * rnd(i, 3)) * (0.6f + 0.6f * q), y = (10 + 6 * rnd(i, 2)) * q * (1 - q), s = 0.11f + 0.10f * rnd(i, 4), c = cos(t * 0.4f + i), e = sin(t * 0.4f + i);
            box(m, cos(a) * d, y + s, sin(a) * d, c * s, e * s, 0, -e * s, c * s, 0, 0, 0, s, BLACK, 0xFF4A3878, 1 - q * q);
        }
        shock(m, 0, r * 1.25f, (t - 2) / 12, EDGE);
        shock(m, 0, r * 0.8f, (t - 7) / 12, PALE);
        smoke(m, r * 0.7f, 0.4f, 0.7f, 0.45f * out * end, t, 12, 9);
    }
    /** Endless Night: a lid of night stands over the place, stars in it, its ragged hem hanging to a floor of shadow. */
    private void night(MagicMesh m, float t, float dur, float r, float end) {
        float open = ease(t / 14), h = 4.3f;
        pool(m, 0, 0, 0, r * open, end * 0.92f, t, 14);
        int n = m.some(44, 26);
        for (int j = 0; j < 5; j++) for (int i = 0; i <= n; i++) {                           // the dome: from its crown to a ragged hem
            float a = TAU * (i % n) / n, f = j / 4f, q = r * open * sin(f * 1.45f), turn = a + 0.008f * t + 0.5f * f;
            m.node(cos(turn) * q, hem(j, i % n, t, h) * (0.4f + 0.6f * open), sin(turn) * q, 0.5f, 0.5f, alpha(blend(0xFF030208, 0xFF140E2C, 0.5f + 0.5f * sin(a * 3 + f * 5 - t * 0.09f)), (0.98f - 0.08f * f) * end));
        }
        m.net(SOFT, false, n + 1);
        for (int k = 0; k < 4; k++) {                                                           // the line along the hem, a quarter of the way round at a time
            for (int i = k * n / 4; i <= (k + 1) * n / 4; i++) { float turn = TAU * (i % n) / n + 0.008f * t + 0.5f, q = r * open * sin(1.45f); m.point(cos(turn) * q, hem(4, i % n, t, h) * (0.4f + 0.6f * open), sin(turn) * q, 0.07f, alpha(EDGE, end)); }
            m.ribbon(SOFT, false, 0, 0.5f);
        }
        for (int i = 0, k = m.some(34, 18); i < k; i++) {
            float a = i * 2.39996f + t * 0.008f, f = 0.12f + 0.8f * frac(i * 0.618f), q = r * open * sin(f * 1.45f) * 0.95f, y = h + 1.5f * cos(f * 1.6f) - 0.25f, tw = 0.55f + 0.45f * sin(t * 0.3f + i * 2.2f), s = (i % 7 == 0 ? 0.34f : 0.17f) * tw * end * open;
            m.sprite(SPARK, true, cos(a) * q, y, sin(a) * q, s, 0, alpha(PALE, end));
        }
        for (int i = 0, k = m.some(14, 8); i < k; i++) {                                      // the night runs down to the floor
            float a = i * TAU / k + 0.1f, q = r * open * 0.98f, c = cos(a), d = sin(a), g = ease((t - 6 - i % 4 * 3) / 10) * end;
            for (int j = 0; j < 7; j++) { float f = j / 6f, sw = 0.22f * sin(t * 0.13f + i + f * 4); m.point(c * (q + sw * f), (h - 0.6f) * (1 - f * g), d * (q + sw * f), (0.34f - 0.22f * sin(PI * f)) * open, alpha(BLACK, 0.92f * end * (1 - 0.3f * f))); }
            m.ribbon(SOFT, false, 0, 0.5f);
        }
        for (int i = 0, k = m.some(16, 8); i < k; i++) { float f = frac(t / 34 + i * 0.381f), a = i * 2.4f, q = r * 0.75f * frac(i * 0.618f); puff(m, cos(a) * q, 0.2f + 2.4f * f, sin(a) * q, 0.4f * sin(PI * f) * open, HAZE0, 0xFF4A3380, 0.6f * end, i, t); }
    }
    /** How high the dome of night stands: {@code j} 4 is its ragged hem. */
    private static float hem(int j, int i, float t, float h) { return h + 1.5f * cos(j * 0.4f) - (j == 4 ? (i % 2 == 0 ? 1.5f : 0.3f) * (1 + 0.5f * sin(t * 0.12f + i)) : 0); }
    /** Shadow Prison: the shadows stand up solid; square black bars round the ground, two bands about them, spikes that nail the shadows down. */
    private void prison(MagicMesh m, float t, float dur, float r, float end) {
        float open = ease(t / 4), g = ease((t - 1) / 5) * (1 - smooth((t - dur + 7) / 6)), slam = smooth((t - 4) / 3);
        pool(m, 0, 0, 0, r * 1.04f * open, end * 0.9f, t * 0.4f, 15);
        int n = 16;
        for (int i = 0; i < n; i++) {                                                          // the bars
            float a = i * TAU / n, c = cos(a), d = sin(a), h = (i % 2 == 0 ? 1.75f : 1.45f) * g, w = 0.13f;
            if (h < 0.05f) continue;
            box(m, c * r, h, d * r, c * w, 0, d * w, 0, h, 0, -d * w, 0, c * w, BLACK, 0xFF2E2150, 1);
            box(m, c * r, 2 * h + 0.2f * g, d * r, c * w * 0.5f, 0, d * w * 0.5f, 0, 0.2f * g, 0, -d * w * 0.5f, 0, c * w * 0.5f, 0xFF3A2A66, EDGE, 1);
            float b = a + TAU / n, mx = (c + cos(b)) * 0.5f * r, mz = (d + sin(b)) * 0.5f * r, hx = (cos(b) - c) * 0.5f * r, hz = (sin(b) - d) * 0.5f * r, l = Math.max(1e-4f, len(hx, 0, hz));
            for (int k = 0; k < 2; k++) box(m, mx, (k == 0 ? 0.8f : 2.45f) * g * slam, mz, hx, 0, hz, 0, 0.09f, 0, -hz / l * 0.09f, 0, hx / l * 0.09f, BLACK, 0xFF3A2A6E, slam);
        }
        float pin = ease((t - 5) / 5) * (1 - smooth((t - dur + 7) / 6));
        for (int i = 0; i < 6; i++) {                                                          // the nails, and the shadows they hold
            float a = i * TAU / 6 + 0.4f, q = r * (i % 2 == 0 ? 0.62f : 0.36f), c = cos(a), d = sin(a), x = c * q, z = d * q, l = 1.7f, down = mix(3.5f, 0.5f, pin * pin);
            pool(m, x, 0.03f, z, 0.75f * pin, end, t * 0.3f, i);
            creeper(m, x, z, c * r, d * r, 0.2f, open, 0, i, end);
            if (pin <= 0.02f) continue;
            float ux = c * 0.35f, uz = d * 0.35f, k = 1 / len(ux, 1, uz), vx = ux * k, vy = k, vz = uz * k, sx = -d, sz = c, tx = vy * sz, ty = vz * sx - vx * sz, tz = -vy * sx;
            box(m, x + vx * down, down * vy, z + vz * down, sx * 0.12f, 0, sz * 0.12f, vx * l * 0.5f, vy * l * 0.5f, vz * l * 0.5f, tx * 0.12f, ty * 0.12f, tz * 0.12f, BLACK, 0xFF46328A, end);
            box(m, x + vx * (down + l * 0.55f), vy * (down + l * 0.55f), z + vz * (down + l * 0.55f), sx * 0.34f, 0, sz * 0.34f, vx * 0.11f, vy * 0.11f, vz * 0.11f, tx * 0.34f, ty * 0.34f, tz * 0.34f, 0xFF2A1E50, EDGE, end);
        }
        shock(m, 0, r * 1.2f, (t - 5) / 10, PALE);
        smoke(m, r, 0.25f, 0.55f, 0.5f * open * end, t, 12, 11);
    }
    /** Walpurgis Night: the four devils stand out of one great shadow at the four quarters, and the ground beats every half second. */
    private void walpurgis(MagicMesh m, float t, float dur, float r, float end) {
        float open = ease(t / 14), beat = frac(t / 10), g = ease((t - 4) / 18) * (1 - smooth((t - dur + 16) / 15)), hit = (1 - beat) * (1 - beat);
        pool(m, 0, 0, 0, r * open, end * 0.93f, t, 16);
        for (int i = 0, n = m.some(6, 5); i < n; i++) { float a = i * TAU / n + t * 0.012f; creeper(m, cos(a) * 1.2f, sin(a) * 1.2f, cos(a + 1.1f) * r, sin(a + 1.1f) * r, 0.34f, open, t, i, end); }
        float q = r * 0.82f;
        for (int i = 0; i < 4; i++) {
            float a = i * TAU / 4 + PI / 4, c = cos(a), d = sin(a), rr = ease((t - 4 - 3 * i) / 14) * (1 - smooth((t - dur + 16) / 15));
            PaintFigure f = i == 0 ? DOG : i == 1 ? ROOSTER : i == 2 ? CAT : HORSE;
            pool(m, c * q, 0.02f, d * q, 2.3f * ease((t - 2 - 3 * i) / 8), end, t, i + 17);
            devil(m, f, c * q, 0, d * q, 0.135f * (1 + 0.04f * hit), atan2(-c, -d), rr, 0.12f + 0.55f * hit, -0.15f * hit, 1);
            float b = a + PI / 4, cb = cos(b), db = sin(b);
            arm(m, cb * r * 0.9f, -0.2f, db * r * 0.9f, cb * r * 0.98f, 2.0f, db * r * 0.98f, cb * r * (0.72f - 0.08f * hit), 0.9f + 0.9f * (1 - hit), db * r * (0.72f - 0.08f * hit), 0, 0.3f, 0, g, 0.7f, 1.35f, 0.15f + 0.6f * hit, m.some(5, 4));
        }
        if (t < dur - 10) { shock(m, 0, r, beat, beat < 0.5f ? PALE : EDGE); shock(m, 0.01f, r * 0.55f, beat * 1.3f, EDGE); }
        for (int i = 0, n = m.some(14, 8); i < n; i++) {
            float f = frac(t / 30 + i * 0.381f), a = i * 2.39996f, q2 = r * (0.3f + 0.65f * frac(i * 0.618f)), h = (0.07f + 0.13f * rnd(i, 4)) * sin(PI * f) * open * end, c = cos(t * 0.12f + i), d = sin(t * 0.12f + i);
            if (h > 0.02f) box(m, cos(a) * q2, 3.6f * f, sin(a) * q2, c * h, 0, d * h, 0, h, 0, -d * h, 0, c * h, BLACK, 0xFF4A3880, 1);
        }
        smoke(m, r * 0.95f, 0.4f, 1.2f, 0.5f * open * end, t, 8, 13);
    }

    // ------------------------------------------------------------------ the unions: the devil comes, then stays by him
    private void union(MagicMesh m, int spell, float t, float dur, float end) {
        float come = 46, g = ease((t - 3) / 11) * (1 - smooth((t - come + 9) / 9)), open = ease(t / 6), flash = 1 - smooth((t - come + 6) / 10), gape = 0.65f * span(t, 14, 19, 30, 36), fade = end;
        pool(m, 0, 0, 0, (1.9f * open) * flash + 0.85f * (1 - flash), (0.94f * flash + 0.6f * (1 - flash)) * fade, t, spell);
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + 0.3f; creeper(m, cos(a) * 0.6f, sin(a) * 0.6f, cos(a) * 2.9f, sin(a) * 2.9f, 0.24f, open * (0.3f + 0.7f * flash), t, i, fade * (0.3f + 0.7f * flash)); }
        shock(m, 0, 3.6f, (t - 12) / 12, spell == GALLUS ? RED : PALE);
        if (t < come) for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = i * TAU / n + t * 0.2f, f = frac(t / 18 + i * 0.381f); puff(m, cos(a) * 1.1f, 2.6f * f, sin(a) * 1.1f, 0.38f * (1 - f) * open, HAZE0, HAZE1, 0.8f * flash, i, t); }
        boolean two = spell == FELIS || spell == EQUUS;
        if (g > 0.02f) for (int s = two ? -1 : 0; s <= (two ? 1 : 0); s += 2) {                 // the devil looms over him, on a neck of shadow
            PaintFigure f = spell == GALLUS ? ROOSTER : spell == FELIS ? s < 0 ? DOG : CAT : spell == EQUUS ? s < 0 ? DOG : HORSE : DOG;
            float x = 1.9f, z = two ? 1.5f * s : 0, y = two ? 2.6f : 2.75f, size = two ? 0.062f : 0.078f;
            for (int j = 0; j < 7; j++) { float u = j / 6f; X[j] = mix(2.4f, x, u) + 0.55f * sin(PI * u); Y[j] = y * u * (0.55f + 0.45f * g) + 0.05f; Z[j] = z * u * u + 0.12f * sin(t * 0.3f + j) * u; W[j] = (0.09f + 0.09f * (1 - u) + 0.11f * u * u) * g; }
            rimmed(m, 7, m.some(8, 5), BLACK, RIM, 1);
            devil(m, f, x, y * (0.75f + 0.25f * g), z, size * g, 0.5f * PI - (two ? 1.15f * s : -1.25f), 1, gape * (spell == GALLUS ? 1 + 0.35f * sin(t * 1.3f) : 1), -0.2f * gape, 1);
        }
        if (spell == CANIS || spell == FELIS) {                                                // the pack keeps running round him
            int n = spell == CANIS ? 2 : 1;
            for (int i = 0; i < n; i++) {
                float a = t * 0.115f + i * TAU / n, leap = 1 - smooth((t - 8) / 16), q = mix(2.1f, 0.6f, leap), c = cos(a), d = sin(a);
                hound(m, c * q, 0.6f * sin(PI * clamp((t - 6) / 18)), d * q, 0.052f, atan2(-d, c), 0, t * 0.9f + i * 3, 0.2f, ease((t - 6) / 6) * fade);
            }
        }
        if (spell == GALLUS) {                                                                 // Walgner's wings on his back
            float wide = ease((t - 6) / 10), beat = sin(t * (t < come ? 0.3f : 0.13f)), shrink = 1 - 0.28f * smooth((t - come) / 10);
            PaintFigure.rest();
            PaintFigure.bend(1, 0, -0.25f - 0.22f * beat, mix(-1.2f, 0.08f + 0.14f * beat, wide)); PaintFigure.bend(2, 0, -0.2f * beat, mix(-0.9f, 0.1f * beat, wide));
            PaintFigure.bend(3, 0, 0.25f + 0.22f * beat, mix(1.2f, -0.08f - 0.14f * beat, wide)); PaintFigure.bend(4, 0, 0.2f * beat, mix(0.9f, -0.1f * beat, wide));
            WINGS.draw(m, -0.36f, 1.3f, 0, 0.068f * shrink, 0.5f * PI, 0, -1.3f, 99, 0.1f, alpha(0xFFFFFFFF, fade * ease((t - 5) / 5)));
            for (int i = 0, n = m.some(t < come ? 14 : 4, 3); i < n; i++) {                   // feathers that drift down
                float f = frac(t / 34 + i * 0.381f), a = i * 2.4f + t * 0.02f, q = 0.9f + 1.4f * rnd(i, 2), x = cos(a) * q, z = sin(a) * q, y = 3.0f * (1 - f), sw = 0.5f * sin(t * 0.18f + i);
                for (int j = 0; j < 5; j++) { float u = j / 4f - 0.5f; m.point(x + u * 0.42f * cos(sw), y + u * 0.42f * sin(sw), z, 0.085f * sin(PI * clamp(0.08f + 0.84f * (u + 0.5f))), alpha(j == 0 ? RED : BLACK, sin(PI * f) * fade)); }
                m.ribbon(SOFT, false, 0, 0.5f);
            }
        }
        if (spell == FELIS) {                                                                  // Plumede's tail
            float tg = ease((t - 8) / 12) * fade, px = -0.2f, py = 0.72f, pz = 0;
            for (int j = 0; j < 9 && tg > 0.05f; j++) {
                float u = (j + 1) / 9f, sw = 0.25f * sin(t * 0.14f - u * 3) * u;
                float nx = -0.2f - 0.55f * sin(u * 2.6f), ny = 0.72f - 0.3f * sin(u * PI) + 1.5f * u * u, nz = (1.25f * sin(u * 1.9f) + sw) * tg, h = (0.11f - 0.005f * j) * tg;
                float ax = (nx - px) * 0.56f, ay = (ny - py) * 0.56f, az = (nz - pz) * 0.56f, l = Math.max(1e-4f, len(ax, ay, az)), sl = Math.max(1e-4f, len(az, 0, ax)), sx = az / sl, sz = -ax / sl;
                box(m, (px + nx) * 0.5f, (py + ny) * 0.5f, (pz + nz) * 0.5f, sx * h, 0, sz * h, ax, ay, az, (ay * sz) / l * h, (az * sx - ax * sz) / l * h, (-ay * sx) / l * h, BLACK, j == 8 ? 0xFF4A3680 : 0xFF2E2250, fade);
                px = nx; py = ny; pz = nz;
            }
        }
        if (spell == EQUUS) {                                                                  // Slotos' shields at both arms, hoof marks under him
            float sg = ease((t - 12) / 10);
            for (int s = -1; s <= 1; s += 2) {
                float z = s * mix(2.2f, 1.05f, sg), y = 0.62f + 0.07f * sin(t * 0.12f + s);
                SHIELD.draw(m, 0.15f, y, z, 0.072f, 0.5f * PI - 0.7f * s, 0, -99, 99, 0.1f, alpha(0xFFFFFFFF, sg * fade));
            }
            float stamp = frac(t / 16);
            for (int i = 0; i < 4; i++) {
                float a = i * TAU / 4 + PI / 4 + (int) (t / 64) * 0.7f, x = cos(a) * 1.5f, z = sin(a) * 1.5f, o = ease((t - 8 - i * 4) / 4) * fade;
                for (int pass = 0; pass < 2; pass++) { for (int j = 0; j <= 10; j++) { float b = a + PI * 0.28f + j / 10f * PI * 1.44f; m.point(x + cos(b) * 0.36f, 0.06f + 0.008f * pass, z + sin(b) * 0.36f, (pass == 0 ? 0.13f : 0.075f) * o, alpha(pass == 0 ? EDGE : BLACK, o)); } m.blade(SOFT, false, 0, 0.5f, cos(a), 0, sin(a)); }
            }
            shock(m, 0, 2.4f, stamp, EDGE);
        }
        smoke(m, 1.0f, 0.22f, 0.34f, 0.5f * fade * open, t, 5, spell);
    }

    // ------------------------------------------------------------------ burst
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        if (spell == CALL) { crow(m, t, dur, p); return true; }
        if (spell == NEEDLES) { pins(m, t, dur, p); return true; }
        if (spell == MONUMENT) { graves(m, t, dur, p); return true; }
        return false;
    }
    /** Walgner's Call: the rooster mask rears up over his head and crows; jagged rings of the cry run out. In the game the middle of this burst is 2 over his feet. */
    private void crow(MagicMesh m, float t, float dur, float p) {
        float end = 1 - smooth((t - dur + 6) / 6), reach = 2.5f * p, floor = -2, g = ease(t / 5) * (1 - smooth((t - dur + 7) / 7)), cry = span(t, 4, 6, dur - 8, dur - 4);
        pool(m, 0, floor, 0, 1.6f * ease(t / 3), end, t, 18);
        for (int j = 0; j < 6; j++) { float u = j / 5f; X[j] = 2.3f + 0.4f * sin(PI * u) - 0.6f * u; Y[j] = floor + (0.75f - floor) * u * (0.55f + 0.45f * g); Z[j] = 0; W[j] = (0.19f - 0.03f * u) * g; }
        rimmed(m, 6, m.some(8, 5), BLACK, RED, 1);
        devil(m, ROOSTER, 1.7f, 0.1f + 0.6f * g, 0, 0.076f * g, 0.5f * PI + 1.25f, 1, cry * (0.6f + 0.25f * sin(t * 2.4f)), -0.4f * cry, 1);
        for (int k = 0; k < 3; k++) {
            float o = (t - 4 - 4 * k) / (dur - 12); if (o <= 0 || o >= 1) continue;
            shock(m, floor + 0.02f * k, reach, o, RED);
            float q = reach * ease(o); int n = m.some(48, 24);
            for (int pass = 0; pass < 2; pass++) { for (int side = 0; side < 2; side++) for (int i = 0; i <= n; i++) { float a = TAU * (i % n) / n, z = (i % n) % 2 == 0 ? 0.26f : -0.26f, h = (side == 0 ? -1 : 1) * (pass == 0 ? 0.20f : 0.07f) * (1 - o * 0.6f); m.node(cos(a) * q, floor + 0.45f + z * 0.7f + h, sin(a) * q, 0.5f, 0.5f, alpha(pass == 0 ? BLACK : RED, (1 - o * o) * (pass == 0 ? 0.9f : 1))); } m.net(SOFT, false, n + 1); }
        }
        sparks(m, 2.2f, 1.7f, 0, 2.4f, (t - 5) / 12, 14, 4, 0xFFFFD0C0, RED);
    }
    /** The ground at Monument of Atonement: shadows race out from him and small black tombstones stand up along them. */
    private void graves(MagicMesh m, float t, float dur, float p) {
        float end = 1 - smooth((t - dur + 9) / 9), reach = 2.5f * p, floor = -1;
        pool(m, 0, floor, 0, 1.8f * ease(t / 4), end, t, 19);
        for (int i = 0; i < 9; i++) {
            float a = i * TAU / 9 + 0.2f, c = cos(a), d = sin(a), go = ease(t / (0.45f * dur)), q = reach * (i % 2 == 0 ? 0.92f : 0.7f);
            for (int pass = 0; pass < 2; pass++) {
                for (int j = 0; j <= 8; j++) { float f = j / 8f * go, w = sin(f * 9 + i) * 0.22f * f; m.point(c * q * f - d * w, floor + 0.035f + 0.01f * pass, d * q * f + c * w, (pass == 0 ? 0.30f : 0.20f) * (1 - 0.7f * j / 8f), alpha(pass == 0 ? EDGE : BLACK, end)); }
                m.blade(SOFT, false, 0, 0.5f, -d, 0, c);
            }
            rise(m, TOMB, c * q, floor, d * q, 0.042f, atan2(-c, -d), ease((t - 0.3f * dur - i % 3) / 5), 39, end);
        }
        shock(m, floor, reach * 1.05f, t / (0.7f * dur), PALE);
    }

    private static float atan2(float y, float x) { return (float) Math.atan2(y, x); }
}
