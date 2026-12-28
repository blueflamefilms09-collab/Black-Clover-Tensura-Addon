package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSoft.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Smoke Magic, after Lotus Whomalt: cauliflower clouds of soft rolling lobes with pale curls rolled up on them, curls and embers. One drawing for each spell. */
final class SmokeSpells extends MagicArt {
    private static final String[] PAGES = {"attribute_bolt", "attribute_cut", "attribute_field", "attribute_domain", "attribute_guard", "smoke_step", "coiling_serpent", "smoke_wave",
            "smoke_bomb", "hermits_thick_smoke", "smoke_double", "smoke_choking_fumes", "degenerate_kings_smoke_prison", "billowing_wall", "smoke_garden_of_usurpation"};
    private static final int KIT = NAMES.length - 1;
    private static final PaintFigure HEAD = new PaintFigure("smoke_head", KIT), SEG = new PaintFigure("smoke_seg", KIT), MAN = new PaintFigure("smoke_man", KIT),
            BOMB = new PaintFigure("smoke_bomb", KIT), SKULL = new PaintFigure("smoke_skull", KIT), CROWN = new PaintFigure("smoke_crown", KIT), LOTUS = new PaintFigure("smoke_lotus", KIT), PLATE = new PaintFigure("smoke_plate", KIT);
    private static final int DARK = 0xFF29262F, MID = 0xFF56515E, PALE = 0xFFC2BCCA, EMBER = 0xFFFF9A4A, HOT = 0xFFFFE2A8, WHITE = 0xFFFFFFFF;
    private static final int SICK_DARK = 0xFF2A2E12, SICK = 0xFF6A7424, SICK_PALE = 0xFFD2E070, PLUM_DARK = 0xFF24152F, PLUM = 0xFF6B4488, PLUM_PALE = 0xFFC9A6DC;

    @Override String[] pages() { return PAGES; }

    // ------------------------------------------------------------------ the smoke itself
    /** How much of a solid thing is left this close to the eye, so none of them fills the picture. */
    private static float near(MagicMesh m, float x, float y, float z, float r) { float d = len(m.eye(0) - x, m.eye(1) - y, m.eye(2) - z); return smooth((d - r - 1.4f) / (1.2f + r)); }

    private static void fig(MagicMesh m, PaintFigure f, float x, float y, float z, float size, float yaw, float tip, float left, int tone) {
        if (size < 0.003f || (left *= near(m, x, y, z, size * 8)) < 0.04f) return;
        f.draw(m, x, y, z, size, yaw, tip, -99, 99, 0.1f, alpha(tone, left));
    }
    /** The approved billow: a dark rolling body and a paler one that climbs over its lit side. */
    private static void billow(MagicMesh m, float x, float y, float z, float r, float thick, int dark, int mid, int pale, int seed, float t) {
        if (thick < 0.03f) return;
        puff(m, x, y, z, r * 1.18f, dark, blend(dark, pale, 0.55f), 0.97f * thick, seed, t);
        float a = seed * 2.4f + t * 0.05f, o = r * 0.36f; puff(m, x + cos(a) * o, y + o * 0.75f, z + sin(a) * o, r * 0.70f, mid, pale, 0.72f * thick, seed + 5, t);
    }
    private static void billow(MagicMesh m, float x, float y, float z, float r, float thick, int seed, float t) { billow(m, x, y, z, r, thick, DARK, MID, blend(MID, PALE, 0.35f + 0.5f * rnd(seed, 4)), seed, t); }

    private static final float[] SEE = new float[10];
    /** One rounded lobe of a cloud, at (right, up) of its middle as you look at it and {@code out} towards you. 16 faces. */
    private static void lobe(MagicMesh m, float x, float y, float z, float right, float up, float out, float r, int dark, int light, float thick, int seed, float t) {
        puff(m, x + SEE[3] * right + SEE[6] * up + SEE[0] * out, y + SEE[7] * up + SEE[1] * out, z + SEE[5] * right + SEE[8] * up + SEE[2] * out, r, dark, light, thick, seed, t);
    }

    /** A heart of smoke of the radius r: a dark body with two round knuckles on it. 48 faces. */
    private static void block(MagicMesh m, float x, float y, float z, float r, float left, int seed, float t) {
        if (left < 0.04f || r < 0.04f) return;
        m.facing(x, y, z, SEE);
        lobe(m, x, y, z, 0, 0, 0, r * 1.15f, DARK, MID, 0.96f * left, seed, t);
        lobe(m, x, y, z, -0.45f * r, 0.4f * r, 0.35f * r, r * 0.72f, DARK, PALE, 0.85f * left, seed + 4, t);
        lobe(m, x, y, z, 0.5f * r, -0.1f * r, 0.4f * r, r * 0.64f, DARK, blend(MID, PALE, 0.6f), 0.85f * left, seed + 7, t);
    }

    /** A cloud with a shape: a dark belly, a cauliflower of lit knuckles over it and a pale curl rolled up on its face. About 80 to 110 faces. */
    private static void heap(MagicMesh m, float x, float y, float z, float r, float left, int seed, float t) {
        if (left < 0.04f || r < 0.04f) return;
        m.facing(x, y, z, SEE); int lit = blend(MID, PALE, 0.45f + 0.5f * rnd(seed, 3));
        lobe(m, x, y, z, 0, -0.1f * r, 0, r * 1.15f, DARK, MID, 0.95f * left, seed + 3, t);
        for (int k = 0; k < 2; k++) {
            float a = 2.3f - 1.25f * k + 0.25f * sin(seed * 2.1f + k + t * 0.03f), q = r * (0.68f + 0.1f * sin(t * 0.09f + k * 2 + seed));
            lobe(m, x, y, z, cos(a) * q, sin(a) * q, 0.3f * r, r * (0.6f + 0.14f * rnd(seed + k, 5)), MID, lit, 0.9f * left, seed + 9 + k, t);
        }
        lobe(m, x, y, z, 0.35f * r, -0.42f * r, 0.45f * r, r * 0.55f, DARK, MID, 0.8f * left, seed + 17, t);
        if (seed % 3 == 0) swirl(m, x, y, z, r, seed, (seed & 2) == 0 ? 1 : -1, 0.9f * left, t);
    }

    /** The curl on a cloud's face: a pale spiral that winds in on itself. 44 faces. */
    private static void swirl(MagicMesh m, float x, float y, float z, float r, int seed, int hand, float left, float t) {
        int n = 12;
        for (int i = 0; i < n; i++) {
            float f = i / (n - 1f), a = seed + hand * (f * 7.6f + t * 0.06f), q = r * 0.68f * (1 - 0.8f * f), u = cos(a) * q - 0.1f * r, v = sin(a) * q + 0.08f * r, o = r * (0.55f + 0.3f * f);
            X[i] = x + SEE[3] * u + SEE[6] * v + SEE[0] * o; Y[i] = y + SEE[7] * v + SEE[1] * o; Z[i] = z + SEE[5] * u + SEE[8] * v + SEE[2] * o; W[i] = r * 0.13f * (1 - 0.5f * f); A[i] = smooth(f * 3);
        }
        tube(m, n, blend(MID, PALE, 0.5f), 0xFFE6E0EE, left);
    }

    /** A tendril that ends in a curl. */
    private static void curl(MagicMesh m, float x, float y, float z, float ox, float oy, float oz, float l, float w, float phase, float thick, int dark, int pale) {
        axes(ox, oy, oz); float ux = F[0], uy = F[1], uz = F[2], vx = F[6], vy = F[7], vz = F[8]; int n = 13; float px = x, py = y, pz = z;
        for (int i = 0; i < n; i++) { float f = i / (n - 1f), a = 0.5f * sin(phase + f * 3) + 5.6f * f * f * f, c = cos(a) * l / n * (1.35f - 0.75f * f), s = sin(a) * l / n * (1.35f - 0.75f * f); X[i] = px; Y[i] = py; Z[i] = pz; W[i] = w * (1 - 0.72f * f); A[i] = i == 0 ? 0 : 1 - 0.5f * f * f; px += ux * c + vx * s; py += uy * c + vy * s; pz += uz * c + vz * s; }
        tube(m, n, dark, pale, thick);
    }
    private static void curl(MagicMesh m, float x, float y, float z, float ox, float oy, float oz, float l, float w, float phase, float thick) { curl(m, x, y, z, ox, oy, oz, l, w, phase, thick, DARK, PALE); }

    /** One thick rolling arm of smoke along an arc round 0,0,0 from a0 to a1, so that a wall reads as one thing and not as lumps. 76 faces. */
    private static void roll(MagicMesh m, float a0, float a1, float R, float y, float w, float lump, float thick, float t) {
        int n = 20; for (int i = 0; i < n; i++) { float f = i / (n - 1f), a = mix(a0, a1, f), q = R + 0.14f * sin(f * 23 + t * 0.2f); X[i] = cos(a) * q; Y[i] = y + lump * sin(f * 19 - t * 0.3f); Z[i] = sin(a) * q; W[i] = w * (1 + 0.28f * sin(f * 31 - t * 0.17f)); A[i] = smooth(Math.min(i, n - 1 - i) / 2f + 0.25f); }
        tube(m, n, DARK, PALE, thick);
    }

    /** Embers that climb and flicker inside the smoke. */
    private static void embers(MagicMesh m, float x, float y, float z, float reach, float high, int n, int salt, float t, float left) {
        for (int i = 0, k = m.some(n, n / 3); i < k; i++) {
            float f = frac(rnd(i, salt) + t * (0.018f + 0.02f * rnd(i, salt + 1))), a = rnd(i, salt + 2) * TAU + t * 0.03f, q = reach * (float) Math.sqrt(rnd(i, salt + 3)), s = 0.045f + 0.05f * rnd(i, salt + 4);
            float on = left * sin(PI * f) * (0.6f + 0.4f * sin(t * 0.9f + i * 3)); if (on < 0.05f) continue;
            float px = x + cos(a) * q, py = y + high * f, pz = z + sin(a) * q; if (near(m, px, py, pz, 0.1f) < 0.5f) continue;
            m.sprite(SPARK, false, px, py, pz, s * 1.7f, t * 0.2f + i, alpha(0xFFC2400C, on)); m.sprite(SPARK, true, px, py, pz, s, t * 0.2f + i, alpha(HOT, on));
        }
    }

    /** What the book sends round the caster's feet at every cast of it: smoke that crawls out. */
    private static boolean footSmoke(MagicMesh m, float t, float dur, float r) {
        if (Math.abs(dur - 22) > 0.5f || r >= 1.3f) return false;
        float on = smooth(t / 3) * (1 - smooth((t - 12) / 9)), q = r * (0.6f + 0.6f * ease(t / dur));
        for (int i = 0, n = m.some(7, 4); i < n; i++) { float a = i * TAU / n + t * 0.05f; billow(m, cos(a) * q, 0.16f, sin(a) * q, 0.2f + 0.08f * rnd(i, 1), 0.75f * on, i, t); }
        return true;
    }

    // ------------------------------------------------------------------ casts
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float L, float p) {
        FlowSoft.floor = FlowSoft.AIR;
        switch (spell) {
            case 0 -> bullet(m, t, dur, L, p);
            case 5 -> step(m, t, dur, L);
            case 7 -> wave(m, t, dur, L, p);
            case 8 -> bombFlight(m, t, dur, L, p);
            case 11 -> fumes(m, t, dur, L, p);
            default -> { return false; }
        }
        return true;
    }

    /** Smoke Bullet: a ring of smoke jumps off the hand; a hard black slug with an ember nose bores forward, two rifled bands twisting off it. */
    private void bullet(MagicMesh m, float t, float dur, float L, float p) {
        float head = Math.min(L, L * t / dur), left = 1 - smooth((t - dur + 6) / 6), s = 0.75f * p;
        if (t < 11) {                                                                              // the muzzle ring, wider than the man
            float o = ease(t / 8), on = 1 - smooth((t - 4) / 7), R = 0.45f + 1.35f * o;
            for (int i = 0, n = m.some(11, 7); i < n; i++) { float a = i * TAU / n + t * 0.04f; billow(m, 2.1f + 0.5f * o, cos(a) * R, sin(a) * R, 0.27f + 0.1f * o, 0.95f * on, i + 40, t); }
            m.wave(1.9f, 0, 0, 1, 0, 0, 2.3f * p, t / 11, EMBER); m.light(0.9f, 0, 0, 0.5f, EMBER, on);
        }
        for (int i = 0, n = m.some(12, 8); i < n; i++) { float x = 2.6f + i * 1.25f; if (head > x) { float age = t - x * dur / L, side = i % 2 == 0 ? 1 : -1, out = 0.55f + 1.5f * ease(age / 8); billow(m, x, 0.2f + 0.5f * sin(i * 2.4f) + 0.04f * age, side * out, s * (0.75f + 0.06f * age), left * (1 - smooth((age - 6) / 8)), i + 60, t); if (i % 3 == 0) curl(m, x, 0.2f, side * out, -0.4f, 0.5f, side, 1.6f, 0.13f, i + t * 0.2f, left * (1 - smooth((age - 6) / 8))); } }
        for (int i = 0, n = m.some(8, 5); i < n; i++) { float x = head - 0.9f - i * 0.95f; if (x > 1.2f) billow(m, x, sin(i * 1.9f - t * 0.6f) * 0.22f * i * 0.5f, cos(i * 1.9f - t * 0.6f) * 0.22f * i * 0.5f, s * (0.78f - 0.04f * i), left * (1 - 0.09f * i), i, t); }
        for (int k = 0; k < 2; k++) {
            int n = 20; for (int i = 0; i < n; i++) { float f = i / (n - 1f), x = Math.max(0.9f, head - 7.5f * f), a = x * 1.35f - t * 0.5f + k * PI, q = s * (0.9f + 1.9f * f); X[i] = x; Y[i] = cos(a) * q; Z[i] = sin(a) * q; W[i] = 0.32f * p * (1 - 0.6f * f); A[i] = smooth(i / 2f) * (1 - 0.7f * f); }
            tube(m, n, DARK, PALE, left);
        }
        if (head > 1) {
            float x = head; block(m, x - 0.35f * s, 0, 0, 0.72f * s, left, 2, t);
            point3(m, x - 0.1f, 0, 0, 1.55f * p, 0, 0, 0.42f * p, 0.8f, 0.3f, 1, 7, t * 0.6f, 0xFF15121A, 0xFF8A849A, left);
            point3(m, x + 0.95f * p, 0, 0, 0.62f * p, 0, 0, 0.17f * p, 0.9f, 0.3f, 1, 6, t * 0.6f, 0xFFC2400C, 0xFFFFC24A, left);
            m.light(x + 1.3f * p, 0, 0, 0.45f * p, EMBER, 0.8f * left); embers(m, x - 1.5f, -0.5f, 0, 0.8f, 1.2f, 9, 3, t, left);
        }
    }

    /** Smoke Step: the caster comes apart into a running man of smoke; his shapes stay behind along the way, tied by one thick stream. */
    private void step(MagicMesh m, float t, float dur, float L) {
        float go = ease(t / 8), head = L * go, left = 1 - smooth((t - dur * 0.55f) / (dur * 0.45f));
        for (int i = 0; i < 4; i++) {                                                          // the after-images, the last one the runner
            float x = i < 3 ? L * (0.04f + 0.27f * i) : Math.max(0.2f, head - 0.4f); if (i < 3 && head < x) continue;
            float z = i == 3 ? 0 : (i % 2 == 0 ? 1.3f : -1.3f), a = left * (i < 3 ? 0.55f + 0.13f * i : 1) * (1 - smooth((t - 9 - i * 2) / 6));
            PaintFigure.rest(); PaintFigure.bend(4, -0.8f, 0, 0); PaintFigure.bend(5, 0.8f, 0, 0); PaintFigure.bend(2, 1.0f, 0, 0.3f); PaintFigure.bend(3, 1.0f, 0, -0.3f);
            fig(m, MAN, x, -1.0f, z, 0.07f, PI / 2, 0.42f, a, WHITE);
            billow(m, x - 0.3f, -0.75f, z, 0.45f, 0.9f * a, i + 5, t);
        }
        for (int k = 0; k < 2; k++) {
            int n = 18; for (int i = 0; i < n; i++) { float f = i / (n - 1f), x = head * f; X[i] = x; Y[i] = -0.35f - 0.3f * k + 0.3f * sin(x * 0.9f + k * 2 - t * 0.4f); Z[i] = (k == 0 ? 0.55f : -0.55f) * sin(x * 0.7f - t * 0.2f + k); W[i] = 0.42f * (0.3f + 0.7f * sin(PI * (0.08f + 0.84f * f))) * (1 + smooth((t - 8) / 8)); A[i] = smooth(i / 2f) * smooth((n - 1 - i) / 2f + 0.3f); }
            tube(m, n, DARK, PALE, 0.95f * left);
        }
        for (int i = 0, n = m.some(10, 6); i < n; i++) { float x = L * (i + 0.5f) / n; if (head < x) continue; float a = i * 2.4f; billow(m, x, -0.95f + 0.12f * t * 0.15f, sin(a) * 0.55f, 0.3f + 0.022f * t, 0.85f * left, i, t); if (i % 3 == 1) curl(m, x, -0.5f, sin(a) * 0.5f, -0.4f, 0.8f, sin(a), 1.4f, 0.13f, t * 0.15f + i, 0.8f * left); }
        if (t < 8) { m.wave(0.6f, 0, 0, 1, 0, 0, 2.0f, t / 8, PALE); }
        embers(m, L * 0.5f, -1, 0, Math.min(2, L * 0.3f), 1.8f, 10, 9, t, left);
    }

    /** Smoke Wave: a breaking wave of smoke as wide as the cone it hurts, its lumpy crest curling over as it rolls out. */
    private void wave(MagicMesh m, float t, float dur, float L, float p) {
        float go = ease(t / 9), d = 2.3f + (L - 2.3f) * go, left = 1 - smooth((t - dur * 0.6f) / (dur * 0.4f)), ground = -1.45f, half = 0.92f, grow = 0.55f + 0.75f * go;
        float tall = grow * Math.min(1.25f, L / 9);
        roll(m, -half, half, d - 0.2f, ground + 1.2f * tall, 0.85f * tall, 0.18f, 0.9f * left, t); roll(m, -half, half, d + 0.55f, ground + 2.35f * tall, 0.55f * tall, 0.3f, 0.95f * left, t + 9);
        for (int i = 0, n = m.some(7, 5); i < n; i++) {
            float f = i / (n - 1f) * 2 - 1, a = f * half, x = cos(a) * d, z = sin(a) * d, s = grow * (1 - 0.22f * f * f) * (0.9f + 0.2f * rnd(i, 1)) * Math.min(1.25f, L / 9);
            heap(m, x - 0.3f, ground + 0.55f * s, z, 0.85f * s, left, i, t);
            heap(m, x + 0.15f, ground + 1.55f * s + 0.18f * sin(t * 0.5f + i), z, 0.68f * s, left, i + 11, t);
            billow(m, x + 0.75f * s, ground + 1.75f * s, z, 0.55f * s, 0.9f * left, DARK, MID, PALE, i, t);                  // the lit lip that falls over
            if (i % 2 == 1) billow(m, x + 0.55f * s, ground + 0.4f * s, z, 0.7f * s, 0.9f * left, i + 20, t);
            if (i % 2 == 0) curl(m, x + 0.7f * s, ground + 2.0f * s, z, cos(a) * 0.9f, 0.45f, sin(a) * 0.9f, 1.5f * s, 0.15f * s, i + t * 0.2f, 0.9f * left);
            if (d > 4) billow(m, cos(a) * (d - 1.9f), ground + 0.35f, sin(a) * (d - 1.9f), 0.55f * s, 0.65f * left, i + 50, t);
        }
        embers(m, d, ground, 0, 1.0f, 2.6f, 8, 1, t, left); embers(m, cos(0.6f) * d, ground, sin(0.6f) * d, 1, 2.6f, 6, 4, t, left); embers(m, cos(0.6f) * d, ground, -sin(0.6f) * d, 1, 2.6f, 6, 7, t, left);
        if (t < 9) m.wave(1.6f, -0.2f, 0, 1, 0, 0, 2.2f, t / 9, PALE);
    }

    /** Smoke Bomb: a round black bomb with a brass cap tumbles through the air, its fuse spitting, a knotted rope of smoke behind it. */
    private void bombFlight(MagicMesh m, float t, float dur, float L, float p) {
        float x = Math.min(L, L * t / dur), s = 0.135f, end = 1 - smooth((t - dur + 4) / 4), y = 0.1f + 0.25f * sin(PI * clamp(x / L));
        if (t < 9) { float o = ease(t / 7), on = 1 - smooth((t - 3) / 6); for (int i = 0, n = m.some(8, 5); i < n; i++) { float a = i * TAU / n; billow(m, 2.0f, cos(a) * (0.5f + o), sin(a) * (0.5f + o), 0.3f, 0.9f * on, i + 30, t); } m.light(1, 0, 0, 0.55f, EMBER, on); }
        if (x > 0.8f) { PaintFigure.rest(); fig(m, BOMB, x, y, 0, s, t * 0.21f, t * 0.55f, end, WHITE); m.halo(x, y, 0, 0.9f, 1.4f, alpha(EMBER, 0.35f * end)); }
        for (int i = 0, n = m.some(10, 6); i < n; i++) { float bx = x - 1.6f - i * 1.3f, a2 = bx * 0.85f - t * 0.6f + (i % 2) * PI, q = 1.3f + 0.09f * i; if (bx > 1.6f) billow(m, bx, y + cos(a2) * q, sin(a2) * q, 0.42f - 0.01f * i, (0.95f - 0.06f * i) * (1 - smooth((t - dur + 5) / 5)), i + 70, t); }
        float fx = x - 0.7f, fy = y + 0.95f; if (end > 0.2f) sparks(m, fx, fy, 0, 1.3f, frac(t * 0.22f), m.some(8, 4), 5, HOT, 0xFFC2400C); if (end > 0.2f) sparks(m, fx - 1.2f, fy - 0.3f, 0, 1.0f, frac(t * 0.22f + 0.5f), m.some(6, 3), 8, HOT, 0xFFC2400C); m.light(fx, fy, 0, 0.3f, EMBER, 0.9f * end);
        for (int i = 0, n = m.some(13, 8); i < n; i++) { float bx = x - 1.1f - i * 1.15f; if (bx < 1.3f || end < 0.05f) continue; float a = i * 2.4f + bx * 0.3f; billow(m, bx, y + 0.5f * sin(a), (i % 2 == 0 ? 1.25f : -1.25f) + 0.2f * cos(a), 0.66f - 0.012f * i + 0.14f * (i % 2), (1 - 0.06f * i) * end, i, t); if (i % 4 == 1) curl(m, bx, y, 0.3f * cos(a), -0.3f, sin(a * 2), cos(a * 2), 1.7f, 0.13f, t * 0.2f + i, 0.85f * end); }
    }

    /** Choking Fumes: a gout of sick yellow-green reek that widens down the cone, skulls gaping in it, bubbles of venom popping. */
    private void fumes(MagicMesh m, float t, float dur, float L, float p) {
        float go = ease(t / 9), left = 1 - smooth((t - dur * 0.65f) / (dur * 0.35f)), far = L * go;
        for (int i = 0, n = m.some(20, 11); i < n; i++) {
            float f = (i + 0.5f) / n, x = 0.9f + (far - 0.9f) * f + 0.35f * sin(t * 0.2f + i), a = i * 2.39996f + t * 0.06f, q = f * 1.9f * (0.35f + 0.65f * rnd(i, 2)), r = 0.22f + 0.85f * f * (0.8f + 0.4f * rnd(i, 3));
            if (x > far + 0.3f) continue;
            billow(m, x, -0.15f - 0.55f * f + sin(a) * q * 0.55f, cos(a) * q, r, left, i % 3 == 0 ? DARK : SICK_DARK, i % 3 == 0 ? MID : SICK, i % 3 == 0 ? SICK : SICK_PALE, i, t);
        }
        for (int k = 0; k < 3; k++) {
            float f = k == 0 ? 0.92f : k == 1 ? 0.62f : 0.45f, on = smooth((t - 3 - 2 * k) / 5) * left, x = far * f, y = k == 0 ? 0.65f : 0.1f, z = k == 0 ? 0 : k == 1 ? 1.6f : -1.45f;
            PaintFigure.rest(); PaintFigure.bend(1, 0.35f + 0.25f * sin(t * 0.55f + k * 2), 0, 0);
            fig(m, SKULL, x + 0.3f * sin(t * 0.13f + k), y + 0.12f * sin(t * 0.2f + k * 3), z, (k == 0 ? 0.1f : 0.07f) * (0.6f + 0.4f * on), -PI / 2 + (k == 1 ? 0.45f : k == 2 ? -0.45f : 0), 0.08f * sin(t * 0.17f + k), on, WHITE);
        }
        for (int k = 0; k < 4; k++) { float a = k * TAU / 4 + 0.6f; curl(m, far * 0.6f, -0.3f + sin(a) * 0.8f, cos(a) * 1.0f, 0.7f, sin(a) * 0.6f, cos(a) * 0.8f, 2.0f * go, 0.16f, k * 2 + t * 0.14f, 0.85f * left, SICK_DARK, SICK_PALE); }
        for (int i = 0, n = m.some(16, 8); i < n; i++) { float f = frac(rnd(i, 7) + t * 0.05f), x = 1.2f + (far - 1) * rnd(i, 8), a = i * 2.4f; if (x > far) continue; float py = -0.8f + 1.6f * f, pz = sin(a) * x * 0.26f, on = left * sin(PI * f); m.sprite(SOFT, false, x, py, pz, 0.11f, 0, alpha(0xFF3A4408, on)); m.sprite(SPARK, true, x, py, pz, 0.09f, a, alpha(0xFFE8FF70, on)); }
        if (t < 7) m.light(0.9f, -0.1f, 0, 0.45f, 0xFFB8D830, 1 - t / 7);
    }

    // ------------------------------------------------------------------ on the ground
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        FlowSoft.floor = 0;
        if ((spell == 0 || spell == 2 || spell == 7 || spell >= 12) && footSmoke(m, t, dur, r)) return true;      // the pages whose own zone shares that shape
        switch (spell) {
            case 0 -> cloud(m, t, dur, r);
            case 1 -> serpent(m, t, dur);
            case 2 -> screen(m, t, dur, r);
            case 3 -> { if (r > 1.9f) clone(m, t, dur); else split(m, t, dur, r); }
            case 5 -> arrive(m, t, dur, r);
            case 6 -> coil(m, t, dur, r);
            case 7 -> drift(m, t, dur, r);
            case 9 -> hermit(m, t, dur, r);
            case 10 -> doubleWalk(m, t, dur, r);
            case 12 -> prison(m, t, dur, r);
            case 13 -> wall(m, t, dur, r);
            case 14 -> garden(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }

    /** What the bullet leaves: a loose smouldering cloud, low, with coals in it. */
    private void cloud(MagicMesh m, float t, float dur, float r) {
        float in = ease(t / 8), left = 1 - smooth((t - dur + 12) / 11);
        for (int i = 0, n = m.some(9, 5); i < n; i++) { float a = i * 2.39996f + t * 0.012f, q = r * (i == 0 ? 0 : 0.35f + 0.55f * rnd(i, 1)); billow(m, cos(a) * q * in, 0.3f + 0.45f * rnd(i, 2), sin(a) * q * in, (0.45f + 0.25f * rnd(i, 3)) * r / 2.2f, 0.8f * left * in, i, t); }
        for (int i = 0; i < 4; i++) { float a = i * TAU / 4 + 0.4f + t * 0.012f, q = r * 0.55f; block(m, cos(a) * q, 0.28f + 0.1f * sin(t * 0.08f + i), sin(a) * q, 0.34f * r / 2.2f * in, left, i, t); }
        for (int i = 0, n = m.some(5, 3); i < n; i++) { float a = i * TAU / n - t * 0.02f, f = frac(t * 0.022f + rnd(i, 6)); curl(m, cos(a) * r * 0.75f, 0.2f + f, sin(a) * r * 0.75f, -sin(a) * 0.4f, 1, cos(a) * 0.4f, 1.5f, 0.11f, i * 2 + t * 0.09f, 0.8f * left * sin(PI * f)); }
        embers(m, 0, 0.1f, 0, r * 0.9f, 1.6f, 18, 2, t, left);
    }

    /** Smoke Serpent: out of a gout of smoke a great serpent lunges, jaw wide, its plated body whipping behind it, and snaps shut at the end of its reach. */
    private void serpent(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - 15) / (dur - 15)), head = 0.85f * Math.min(t, 12) + 0.6f * smooth((t - 12) / 4);
        for (int i = 0, n = m.some(7, 4); i < n; i++) { float a = i * TAU / n, o = ease(t / 6); billow(m, 0.3f + 0.3f * cos(a) * o, 0.5f + 0.7f * o * Math.abs(sin(a)), cos(a) * 1.3f * o, 0.5f, 0.95f * (1 - smooth((t - 7) / 9)), i + 90, t); }
        PaintFigure.rest();
        for (int k = 1, n = m.some(17, 10); k <= n; k++) {
            float x = head - 0.62f * k - 0.7f; if (x < -0.3f) break;
            float ph = x * 0.8f - t * 0.35f, bend = smooth(k / 4f), z = side(x, t), y = 1.45f + 0.5f * cos(ph * 1.2f) * bend - 0.025f * k, dz = (side(x + 0.1f, t) - side(x - 0.1f, t)) * 5, s = 0.135f * (1 - 0.6f * k / (float) n) * smooth((x + 0.3f) / 1.2f);
            fig(m, SEG, x, y, z, s, atan2(1, dz), 0.3f * sin(ph * 1.2f), left, WHITE);
            if (k % 3 == 0) billow(m, x, y - 0.25f, z, 0.55f, 0.55f * left, k, t);
            if (k % 4 == 2) curl(m, x, y + 0.3f, z, -0.8f, 0.8f, sin(ph), 1.3f, 0.12f, k + t * 0.2f, 0.8f * left);
        }
        float open = t < 11 ? 0.75f * smooth(t / 5) : t < 14 ? 0.75f * (1 - smooth((t - 11) / 1.5f)) : 0.2f, on = smooth(t / 3) * left;
        PaintFigure.rest(); PaintFigure.bend(1, open, 0, 0);
        fig(m, HEAD, head, 1.6f, side(head, t), 0.175f, PI / 2, -0.06f, on, WHITE);
        m.light(head + 0.9f, 1.7f, side(head, t) + 0.8f, 0.3f, EMBER, 0.8f * on); m.light(head + 0.9f, 1.7f, side(head, t) - 0.8f, 0.3f, EMBER, 0.8f * on);
        for (int i = 0; i < 2; i++) billow(m, head - 1.0f - 0.7f * i, 0.55f, side(head, t) + (i == 0 ? 0.8f : -0.8f), 0.7f, 0.75f * left, i + 7, t);
        if (t >= 11.5f && t < 19) { float e = (t - 11.5f) / 7.5f; m.wave(head + 1.6f, 1.2f, side(head, t), 1, 0, 0, 2.6f, e, EMBER); sparks(m, head + 1.7f, 1.2f, side(head, t), 2.6f, e, m.some(16, 8), 4, HOT, 0xFFC2400C); }
        embers(m, head * 0.6f, 0.2f, 0, 1.6f, 1.8f, 12, 6, t, left);
    }

    /** Where the lunging serpent is, sideways, at this place: it swings out past the caster's shoulder and homes in. */
    private static float side(float x, float t) { return smooth(x / 2.5f) * (1.45f + 0.75f * sin(x * 0.95f - t * 0.45f)) * (1 - 0.45f * smooth((x - 7.5f) / 3)); }

    /** Smoke Screen: a thick bank of smoke heaped over the whole patch, dark under and lit on top, slowly turning, coals glowing inside. */
    private void screen(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 16) / 15), s = r / 4.5f;
        for (int i = 0, n = m.some(15, 9); i < n; i++) {
            int ring = i == 0 ? 0 : i < 6 ? 1 : 2; float g = ease((t - ring * 2.5f - 2 * rnd(i, 1)) / 9);
            float a = (ring == 1 ? (i - 1) * TAU / 5 : (i - 6) * TAU / 9 + 0.26f) + t * (ring == 1 ? -0.008f : 0.006f), q = r * (ring == 0 ? 0 : ring == 1 ? 0.42f : 0.8f) * (0.6f + 0.4f * g);
            float high = ring == 0 ? 1.7f : ring == 1 ? 1.25f + 0.5f * rnd(i, 2) : 0.75f + 0.35f * rnd(i, 2), y = s * (high * (0.4f + 0.6f * g) + 0.1f * sin(t * 0.07f + i * 2));
            heap(m, cos(a) * q, y, sin(a) * q, s * (1.3f + 0.35f * rnd(i, 3)) * g, left, i, t);
        }
        for (int i = 0, n = m.some(14, 8); i < n; i++) { float a = i * TAU / n - t * 0.01f; billow(m, cos(a) * r * 0.93f, 0.4f * s, sin(a) * r * 0.93f, 0.85f * s * ease(t / 10), 0.95f * left, i + 30, t); }
        for (int i = 0, n = m.some(4, 2); i < n; i++) { float a = i * 2.4f, q = r * 0.3f * (i % 3); billow(m, cos(a) * q, 2.55f * s * ease(t / 14) + 0.2f * sin(t * 0.05f + i), sin(a) * q, 0.95f * s, 0.85f * left, i + 60, t); }
        for (int i = 0, n = m.some(7, 4); i < n; i++) { float a = i * TAU / n + 0.3f, f = frac(t * 0.014f + rnd(i, 8)); curl(m, cos(a) * r * 0.7f, 1.6f * s + 1.2f * f, sin(a) * r * 0.7f, cos(a) * 0.6f, 1, sin(a) * 0.6f, 2.2f * s, 0.17f * s, i * 2 + t * 0.05f, 0.9f * left * sin(PI * f)); }
        embers(m, 0, 0.2f, 0, r, 3.4f * s, 30, 11, t, left);
    }

    /** Smoke Clones, one of the three: a whirl of smoke knits itself into a man with ember eyes, who then thins into the clone that stays. */
    private void clone(MagicMesh m, float t, float dur) {
        float g = ease(t / 9), left = 1 - smooth((t - dur * 0.68f) / (dur * 0.32f));
        for (int k = 0; k < 3; k++) {                                                          // the whirl that knits him
            int n = 16; for (int i = 0; i < n; i++) { float f = i / (n - 1f), a = k * TAU / 3 + f * 5.2f - t * 0.45f, q = mix(1.5f, 0.5f, g) * (1 - 0.3f * f); X[i] = cos(a) * q; Y[i] = 0.15f + 2.3f * f * g; Z[i] = sin(a) * q; W[i] = 0.24f * sin(PI * (0.08f + 0.84f * f)); A[i] = 1; }
            tube(m, n, DARK, PALE, 0.95f * (1 - smooth((t - 10) / 9)));
        }
        PaintFigure.rest(); PaintFigure.bend(2, -0.25f * g, 0, 0.55f + 0.7f * (1 - g)); PaintFigure.bend(3, -0.25f * g, 0, -0.55f - 0.7f * (1 - g)); PaintFigure.bend(4, 0, 0, 0.14f); PaintFigure.bend(5, 0, 0, -0.14f);
        fig(m, MAN, 0, 0.12f + 0.06f * sin(t * 0.2f), 0, 0.077f * (0.75f + 0.25f * g), atan2(m.eye(0), m.eye(2)), 0, smooth((t - 2) / 7) * left, WHITE);
        for (int i = 0, n = m.some(6, 4); i < n; i++) { float a = i * TAU / n + t * 0.04f; billow(m, cos(a) * 0.75f * g, 0.22f, sin(a) * 0.75f * g, 0.42f, 0.9f * g * left, i, t); }
        if (t < 12) m.wave(0, 0.1f, 0, 0, 1, 0, 1.7f, t / 12, PALE);
        embers(m, 0, 0.2f, 0, 0.9f, 2.2f, 8, 13, t, left);
    }

    /** Smoke Clones at the caster: he bursts into smoke and three arms of it race out to where the clones will stand. */
    private void split(MagicMesh m, float t, float dur, float r) {
        float go = ease(t / 8), left = 1 - smooth((t - dur * 0.45f) / (dur * 0.5f));
        for (int k = 0; k < 3; k++) {
            float a = -0.97f + k * TAU / 3, c = cos(a), s = sin(a), reach = 2.4f * go;
            int n = 14; for (int i = 0; i < n; i++) { float f = i / (n - 1f), q = reach * f, side = 0.45f * sin(PI * f) * sin(f * 5 - t * 0.3f); X[i] = c * q - s * side; Y[i] = 0.55f + 0.7f * sin(PI * f) * (1 - f * 0.4f); Z[i] = s * q + c * side; W[i] = 0.2f + 0.3f * f; A[i] = smooth(i / 3f); }
            tube(m, n, DARK, PALE, left);
            billow(m, c * reach, 0.65f, s * reach, 0.55f, left, k + 8, t);
        }
        for (int i = 0, n = m.some(9, 6); i < n; i++) { float a = i * TAU / n; billow(m, cos(a) * r * 0.75f * go, 0.25f, sin(a) * r * 0.75f * go, 0.4f, 0.9f * left, i + 20, t); }
        if (t < 10) m.wave(0, 0.2f, 0, 0, 1, 0, 3.4f, t / 10, PALE);
        embers(m, 0, 0.1f, 0, 1.4f, 1.8f, 12, 14, t, left);
    }

    /** Smoke Step's end: the stream pours back in and coils down round the caster's legs. */
    private void arrive(MagicMesh m, float t, float dur, float r) {
        float in = ease(t / 9), left = 1 - smooth((t - dur * 0.55f) / (dur * 0.45f));
        for (int k = 0; k < 3; k++) {
            int n = 18; for (int i = 0; i < n; i++) { float f = i / (n - 1f), a = k * TAU / 3 + f * 3.6f + t * 0.3f, q = mix(r * 1.5f, 0.55f, smooth(f * 0.5f + 0.5f * in)) * (1 - 0.15f * f); X[i] = cos(a) * q; Y[i] = 0.3f + 1.2f * f * f * in; Z[i] = sin(a) * q; W[i] = 0.46f * sin(PI * (0.1f + 0.8f * f)); A[i] = 1; }
            tube(m, n, DARK, PALE, left * smooth(t / 2));
        }
        for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = i * TAU / n - t * 0.05f, q = mix(r * 1.6f, r * 0.65f, in); billow(m, cos(a) * q, 0.34f, sin(a) * q, 0.5f + 0.2f * rnd(i, 1), left, i, t); }
        if (t < 11) m.wave(0, 0.1f, 0, 0, 1, 0, r * 2.0f, t / 11, PALE);
        embers(m, 0, 0.1f, 0, r, 1.4f, 10, 15, t, left);
    }

    /** Coiling Serpent: a serpent of smoke winds up round one foe, rears over its head and squeezes in beats. */
    private void coil(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 10) / 9), up = ease(t / 14), beat = frac(t / 10), sq = t > 12 ? sin(PI * clamp(beat * 2.6f)) : 0, q = r * (0.72f - 0.16f * sq) * (1 + 0.8f * (1 - up)), turns = 2.1f, s = r / 1.3f;
        int n = m.some(26, 16);
        PaintFigure.rest();
        for (int i = 0; i < n; i++) {
            float f = i / (n - 1f); if (f > up) break;
            float a = f * turns * TAU + t * 0.06f, taper = 0.45f + 0.55f * smooth(f * 2.2f), y = (0.22f + 1.85f * f) * s;
            fig(m, SEG, cos(a) * q, y, sin(a) * q, 0.066f * s * taper * (1 + 0.1f * sq), atan2(-sin(a), cos(a)), -0.14f, left, WHITE);
        }
        float a = up * turns * TAU + t * 0.06f, hx = cos(a) * q * 1.05f, hz = sin(a) * q * 1.05f, hy = (0.67f + 1.85f * up) * s;
        PaintFigure.rest(); PaintFigure.bend(1, 0.55f - 0.35f * sq, 0, 0);
        fig(m, HEAD, hx, hy, hz, 0.075f * s, atan2(-hx, -hz), 0.5f, left, WHITE);
        m.light(hx * 0.6f, hy + 0.1f, hz * 0.6f, 0.25f, EMBER, 0.7f * left);
        for (int i = 0, k = m.some(8, 5); i < k; i++) { float b = i * TAU / k - t * 0.03f; billow(m, cos(b) * r, 0.2f, sin(b) * r, 0.34f, 0.85f * left * up, i, t); }
        if (t > 12 && beat < 0.6f) m.wave(0, 1.1f, 0, 0, 1, 0, r * 2.0f, beat / 0.6f, 0xFF9C90B8);
        for (int i = 0; i < 4; i++) { float b = i * TAU / 4 + t * 0.06f, f = frac(t * 0.025f + i * 0.25f); curl(m, cos(b) * q, 0.4f + 1.5f * f, sin(b) * q, cos(b), 0.7f, sin(b), 1.0f, 0.1f, i + t * 0.14f, 0.85f * left * sin(PI * f)); }
        embers(m, 0, 0.2f, 0, r, 2.4f, 10, 16, t, left);
    }

    /** What the wave leaves behind: low fingers of smoke still crawling forward over the ground. */
    private void drift(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur * 0.45f) / (dur * 0.55f)), in = smooth(t / 5);
        for (int k = 0, n = m.some(7, 5); k < n; k++) {
            float z = (k / (n - 1f) - 0.5f) * r * 1.7f, x0 = -r * 0.5f + 0.35f * rnd(k, 1) + t * 0.03f;
            int c = 12; for (int i = 0; i < c; i++) { float f = i / (c - 1f); X[i] = x0 + r * 0.95f * f; Y[i] = 0.3f + 0.18f * sin(f * 7 - t * 0.2f + k); Z[i] = z * (0.7f + 0.55f * f) + 0.3f * sin(f * 5 + k - t * 0.1f); W[i] = 0.2f + 0.34f * f; A[i] = smooth(i / 4f); }
            tube(m, c, DARK, PALE, 0.9f * left * in);
            billow(m, x0 + r, 0.65f, z * 1.25f, 0.9f, 0.85f * left * in, k, t);
        }
        embers(m, 0, 0.1f, 0, r * 0.8f, 1.0f, 14, 17, t, left);
    }

    /** Hermit's Thick Smoke: great stems of smoke rise in a ring and bend together into a hermit's hut over him, a heavy bank round its foot. */
    private void hermit(MagicMesh m, float t, float dur, float r) {
        float up = ease(t / 14), left = 1 - smooth((t - dur + 14) / 13), s = r / 5f;
        for (int k = 0, n = m.some(9, 6); k < n; k++) {
            float a = k * TAU / n + 0.35f; int c = 16;
            for (int i = 0; i < c; i++) { float f = i / (c - 1f) * up, q = r * 0.62f * cos(f * PI / 2 * 0.93f) + 0.15f * sin(f * 9 + k - t * 0.15f), b = a + f * 1.25f + t * 0.008f; X[i] = cos(b) * q; Y[i] = 0.1f + 3.4f * s * sin(f * PI / 2); Z[i] = sin(b) * q; W[i] = s * (0.42f - 0.26f * f); A[i] = 0.75f * smooth(i / 3f + 0.3f); }
            tube(m, c, DARK, PALE, 0.93f * left);
        }
        for (int i = 0, n = m.some(14, 8); i < n; i++) {
            float a = i * TAU / n - t * 0.007f, q = r * (0.82f + 0.06f * sin(i * 3f)), g = ease((t - rnd(i, 1) * 4) / 10);
            heap(m, cos(a) * q * (0.5f + 0.5f * g), 0.3f * s + 0.15f * (i % 2), sin(a) * q * (0.5f + 0.5f * g), s * (0.7f + 0.26f * rnd(i, 2)) * g, left, i, t);
        }
        for (int k = 0; k < 2; k++) roll(m, k * PI - t * 0.012f, (k + 1) * PI - t * 0.012f, r * 0.82f * up, 0.35f * s, 0.62f * s * up, 0.12f, 0.9f * left, t + k * 5);
        for (int i = 0, n = m.some(6, 4); i < n; i++) { float a = i * TAU / n + t * 0.02f; billow(m, cos(a) * 1.0f * s, 3.2f * s * up, sin(a) * 1.2f * s, 0.68f * s, 0.85f * left * up, i + 50, t); }
        curl(m, 0, 3.6f * s * up, 0, 0.2f, 1, 0.1f, 2.2f * s, 0.22f * s, t * 0.1f, 0.95f * left * smooth((t - 10) / 6));
        if (t < 14) m.wave(0, 0.1f, 0, 0, 1, 0, r, t / 14, PALE);
        embers(m, 0, 0.2f, 0, r * 0.9f, 2.6f, 26, 18, t, left);
    }

    /** Smoke Double: a puff takes the caster's place and out of it strides a man of smoke, drawing every eye, until he comes apart. */
    private void doubleWalk(MagicMesh m, float t, float dur, float r) {
        float walk = clamp((t - 2) / (dur * 0.62f)), x = 3.6f * walk, z = 1.25f * smooth(walk * 2), end = dur * 0.7f, left = 1 - smooth((t - end) / (dur - end));
        for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = i * 2.39996f, o = ease(t / 6); billow(m, cos(a) * r * 0.75f * o, 0.25f + 0.9f * rnd(i, 1) * o, sin(a) * r * 0.75f * o, 0.5f, 1 - smooth((t - 6 - 6 * rnd(i, 2)) / 12), i, t); }
        float swing = 0.75f * sin(t * 0.55f) * (1 - smooth((t - end) / 4));
        PaintFigure.rest(); PaintFigure.bend(4, swing, 0, 0); PaintFigure.bend(5, -swing, 0, 0); PaintFigure.bend(2, -swing * 0.8f, 0, 0.12f); PaintFigure.bend(3, swing * 0.8f, 0, -0.12f);
        fig(m, MAN, x, 0.08f * Math.abs(cos(t * 0.55f)), z, 0.067f, atan2(1, 0.34f * (1 - walk)), 0.06f, smooth((t - 1) / 5) * left, WHITE);
        for (int i = 1; i <= 4; i++) { float back = x - 0.6f * i; if (back > 0.2f) billow(m, back, 0.3f + 0.2f * (i % 2), z * clamp(back / 2), 0.34f, (0.9f - 0.16f * i) * left, i + 30, t); }
        curl(m, x - 0.2f, 2.0f, z, -1, 0.5f, 0.2f, 1.2f, 0.13f, t * 0.2f, left * smooth(t / 5)); curl(m, x - 0.2f, 1.2f, z + 0.4f, -1, 0.2f, 0.7f, 1.1f, 0.11f, t * 0.2f + 2, left * smooth(t / 5));
        if (t > end) { float e = (t - end) / (dur - end); for (int i = 0, n = m.some(7, 4); i < n; i++) billow(m, x + way(i, n, 0) * 1.4f * ease(e), 1.1f + way(i, n, 1) * 1.3f * ease(e), z + way(i, n, 2) * 1.4f * ease(e), 0.5f, sin(PI * clamp(e * 0.9f + 0.1f)), i + 60, t); }
        if (t < 10) m.wave(0, 0.1f, 0, 0, 1, 0, 2.6f, t / 10, PALE);
        embers(m, x, 0.2f, z, 0.8f, 2.0f, 8, 19, t, left);
    }

    /** Degenerate King's Smoke Prison: walls of smoke heap up into a dome round the foe, bands race round it, and the king's ragged crown settles on top. */
    private void prison(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 9) / 8), s = r / 1.6f;
        for (int row = 0; row < 3; row++) for (int i = 0, n = m.some(row == 0 ? 7 : row == 1 ? 6 : 4, row == 2 ? 3 : 5); i < n; i++) {
            float g = ease((t - 3 * row - 2 * rnd(i, row)) / 8), a = (i + 0.5f * row) * TAU / n + t * (row % 2 == 0 ? 0.035f : -0.03f), q = r * (row == 0 ? 1.0f : row == 1 ? 0.93f : 0.55f) * (1 + 0.9f * (1 - g)), y = s * (row == 0 ? 0.5f : row == 1 ? 1.45f : 2.25f) * (0.3f + 0.7f * g);
            heap(m, cos(a) * q, y, sin(a) * q, s * (row == 2 ? 0.62f : 0.66f) * g, left, i + row * 9, t);
        }
        for (int k = 0; k < 3; k++) {
            int n = 20; for (int i = 0; i < n; i++) { float f = i / (n - 1f), a = k * TAU / 3 + f * 3.4f + t * 0.22f, h = 0.25f + 2.5f * frac(k / 3f + f * 0.3f), q = r * 1.45f * (1 - 0.14f * h); X[i] = cos(a) * q; Y[i] = s * (h + 0.2f * f); Z[i] = sin(a) * q; W[i] = 0.2f * s * sin(PI * (0.06f + 0.88f * f)); A[i] = 1; }
            tube(m, n, DARK, PALE, 0.95f * left * smooth((t - 6) / 6));
        }
        float shut = ease(t / 10), wide = r * (1.9f - 0.95f * shut);
        for (int k = 0; k < 2; k++) { roll(m, k * PI + t * 0.02f, (k + 1) * PI + t * 0.02f, wide, 0.55f * s, 0.6f * s * shut, 0.1f, 0.93f * left, t); roll(m, k * PI - t * 0.025f, (k + 1) * PI - t * 0.025f, wide * 0.86f, 1.55f * s, 0.55f * s * shut, 0.15f, 0.9f * left, t + 7); }
        float fall = ease((t - 6) / 10), cy = s * (2.85f + 2.2f * (1 - fall)) + 0.05f * sin(t * 0.15f);
        PaintFigure.rest(); fig(m, CROWN, 0, cy, 0, 0.064f * s, t * 0.05f, 0.07f * sin(t * 0.09f), smooth((t - 5) / 5) * left, WHITE);
        m.light(0, cy + 0.3f, 0, 0.5f * s, 0xFFB07CE0, 0.45f * left * fall);
        if (t > 15 && t < 25) m.wave(0, 0.1f, 0, 0, 1, 0, r * 2.4f, (t - 15) / 10, 0xFFB07CE0);
        embers(m, 0, 0.2f, 0, r * 1.2f, 3.0f * s, 16, 20, t, left);
    }

    /** Billowing Wall: a ring of smoke that keeps rolling over on itself round the caster, and throws a pulse along the ground every second. */
    private void wall(MagicMesh m, float t, float dur, float r) {
        float in = ease(t / 10), left = 1 - smooth((t - dur + 12) / 11), R = r * (0.45f + 0.55f * in);
        roll(m, t * 0.03f, t * 0.03f + TAU * 0.5f, R - 0.1f, 0.65f * in, 0.85f * in, 0.25f, 0.92f * left, t); roll(m, t * 0.03f + TAU * 0.5f, t * 0.03f + TAU, R - 0.1f, 0.65f * in, 0.85f * in, 0.25f, 0.92f * left, t + 5);
        roll(m, -t * 0.04f, -t * 0.04f + TAU * 0.5f, R, 1.12f * in, 0.4f * in, 0.3f, 0.85f * left, t + 11); roll(m, -t * 0.04f + TAU * 0.5f, -t * 0.04f + TAU, R, 1.12f * in, 0.4f * in, 0.3f, 0.85f * left, t + 16);
        for (int i = 0, n = m.some(12, 8); i < n; i++) {
            float a = i * TAU / n + t * 0.018f, f = t * 0.17f + i * 1.9f, out = R - 0.3f + 0.45f * cos(f), y = 0.68f + 0.45f * sin(f);
            heap(m, cos(a) * out, y * in, sin(a) * out, (0.55f + 0.12f * rnd(i, 1)) * in, left, i, t);
            float g = f + PI, o2 = R - 0.3f + 0.45f * cos(g); billow(m, cos(a + 0.17f) * o2, (0.68f + 0.45f * sin(g)) * in, sin(a + 0.17f) * o2, 0.62f * in, 0.95f * left, i + 30, t);
        }
        for (int i = 0, n = m.some(9, 5); i < n; i++) { float a = i * TAU / n - t * 0.012f, f = frac(t * 0.03f + rnd(i, 2)); curl(m, cos(a) * R, 1.3f * in, sin(a) * R, cos(a) * 0.9f, 0.65f, sin(a) * 0.9f, 1.6f, 0.17f, i + t * 0.12f, left * sin(PI * f)); }
        float beat = frac(t / 20); if (beat < 0.45f) m.wave(0, 0.12f, 0, 0, 1, 0, r * 1.15f, beat / 0.45f, 0xFFB9B0CE);
        embers(m, cos(t * 0.02f) * R * 0.2f, 0.2f, sin(t * 0.02f) * R * 0.2f, R, 2.0f, 30, 21, t, left);
    }

    /** Smoke Garden of Usurpation: lotuses of smoke push up out of a creeping purple haze, open, and breathe poison every second. */
    private void garden(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 16) / 15), s = r / 5f;
        for (int i = 0, n = m.some(6, 4); i < n; i++) {
            float a = i == 0 ? 0 : (i - 1) * TAU / (n - 1) + 0.5f, q = i == 0 ? 0 : r * (0.66f + 0.08f * sin(i * 4f)), x = cos(a) * q, z = sin(a) * q;
            float g = ease((t - (i == 0 ? 6 : 1.5f * i)) / 12), open = smooth((t - 12 - 2 * i) / 12), beat = frac((t - 2 * i) / 20), size = s * (i == 0 ? 0.17f : 0.115f + 0.02f * rnd(i, 1));
            PaintFigure.rest();
            for (int k = 0; k < 8; k++) { float b = k * PI / 4, th = (k % 2 == 0 ? 1.15f - 0.95f * open : 1.35f - 0.65f * open) + 0.08f * sin(t * 0.12f + k + i); PaintFigure.bend(k + 1, -cos(b) * th, 0, sin(b) * th); }
            fig(m, LOTUS, x, -0.15f - 2.4f * s * (1 - g), z, size, a + t * 0.004f, 0, smooth(g * 3) * left, WHITE);
            float top = 19 * size;
            m.light(x, top + 0.15f, z, 0.45f * s, EMBER, 0.55f * open * left);
            if (t > 18 && beat < 0.75f) { float e = beat / 0.75f; billow(m, x, top + 0.2f + 1.3f * e, z, (0.3f + 0.55f * e) * s, 0.85f * left * sin(PI * e), PLUM_DARK, PLUM, PLUM_PALE, i + 70, t); }
        }
        for (int i = 0, n = m.some(14, 8); i < n; i++) { float a = i * 2.39996f + t * 0.007f, q = r * (float) Math.sqrt((i + 0.5f) / n); billow(m, cos(a) * q, 0.14f, sin(a) * q, (0.55f + 0.25f * rnd(i, 3)) * s * ease(t / 10), 0.86f * left, PLUM_DARK, i % 2 == 0 ? PLUM : 0xFF4C5A30, i % 2 == 0 ? PLUM_PALE : SICK, i, t); }
        for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = i * TAU / n + 0.2f, f = frac(t * 0.015f + rnd(i, 4)); curl(m, cos(a) * r * 0.96f, 0.15f, sin(a) * r * 0.96f, -sin(a) * 0.5f, 0.9f, cos(a) * 0.5f, 1.9f * s, 0.15f * s, i + t * 0.08f, 0.9f * left * smooth(t / 8), PLUM_DARK, PLUM_PALE); }
        embers(m, 0, 0.3f, 0, r, 2.8f * s, 34, 22, t, left);
    }

    // ------------------------------------------------------------------ bursts
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        FlowSoft.floor = FlowSoft.AIR;
        switch (spell) {
            case 0 -> splash(m, t, dur, p);
            case 4 -> forge(m, t, dur, p);
            case 8 -> blast(m, t, dur, p);
            default -> { return false; }
        }
        return true;
    }

    /** The bullet bursts: a star of smoke jets, each ending in a curl, round a flash of coals. */
    private void splash(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), go = ease(t / 7), left = 1 - smooth((e - 0.5f) / 0.5f), R = 2.2f * p;
        for (int i = 0, n = m.some(10, 6); i < n; i++) {
            float dx = way(i, n, 0), dy = way(i, n, 1) * 0.6f + 0.4f, dz = way(i, n, 2);
            curl(m, dx * 0.35f, dy * 0.35f, dz * 0.35f, dx, dy, dz, R * 1.55f * go * (0.8f + 0.4f * rnd(i, 1)), 0.34f * p, i * 1.7f + t * 0.1f, left);
            if (i % 2 == 0) block(m, dx * R * go, dy * R * go - 0.8f * e * e, dz * R * go, 0.3f * p, left, i, t);
            billow(m, dx * R * 0.55f * go, dy * R * 0.5f * go + 0.3f * e, dz * R * 0.55f * go, (0.45f + 0.4f * go) * p, left, i, t);
        }
        block(m, 0, 0.2f * e, 0, 0.8f * p * go, left, 1, t);
        if (t < 8) { m.light(0, 0, 0, 1.6f * p, EMBER, 1 - t / 8); m.wave(0, 0, 0, 0, 1, 0, R * 1.5f, t / 8, EMBER); }
        sparks(m, 0, 0.2f, 0, R * 1.2f, clamp(t / 14), m.some(20, 9), 7, HOT, 0xFFC2400C); embers(m, 0, -0.3f, 0, R * 0.8f, 2.2f, 10, 23, t, left);
    }

    /** Smoke Armour: smoke winds up round the body, slabs of it, seamed with embers, fly in and slam home, and a ring of smoke jumps off. */
    private void forge(MagicMesh m, float t, float dur, float p) {
        FlowSoft.floor = -0.95f * p;
        float in = ease(t / 15), left = 1 - smooth((t - dur * 0.7f) / (dur * 0.3f));
        for (int k = 0; k < 3; k++) {
            int n = 20; for (int i = 0; i < n; i++) { float f = i / (n - 1f), a = k * TAU / 3 + f * 4.4f - t * 0.24f, q = p * mix(1.5f, 0.75f, in) * (1 - 0.12f * f); X[i] = cos(a) * q; Y[i] = p * (-0.95f + 1.8f * f * ease(t / 10)); Z[i] = sin(a) * q; W[i] = 0.24f * p * sin(PI * (0.08f + 0.84f * f)); A[i] = 1; }
            tube(m, n, DARK, PALE, 0.92f * left * (1 - smooth((t - 16) / 6)));
        }
        for (int i = 0; i < 6; i++) {
            float g = ease((t - 2 - i) / 9), gone = smooth((t - 17) / 5), a = i * TAU / 6 + (1 - g) * 2.6f + 0.3f, q = p * mix(2.4f, 0.55f, g), y = p * (i % 2 == 0 ? 0.35f : -0.15f) + (1 - g) * (i % 3 - 1) * 1.2f;
            if (g <= 0) continue;
            PaintFigure.rest(); fig(m, PLATE, cos(a) * q, y, sin(a) * q, 0.052f * p, atan2(cos(a), sin(a)), (1 - g) * 2, smooth(g * 4) * (1 - gone), WHITE);
            if (t >= 11 + i && t < 17 + i) m.light(cos(a) * q, y, sin(a) * q, 0.45f * p, EMBER, 0.8f * (1 - (t - 11 - i) / 6));
        }
        for (int i = 0, n = m.some(9, 6); i < n; i++) { float a = i * TAU / n + t * 0.03f, o = ease((t - 13) / 9); billow(m, cos(a) * p * (0.85f + 0.9f * o), -0.75f * p, sin(a) * p * (0.85f + 0.9f * o), 0.36f * p, 0.95f * left * smooth(t / 4), i, t); }
        if (t > 15) { float e = (t - 15) / (dur - 15); m.wave(0, -0.8f * p, 0, 0, 1, 0, 2.8f * p, e, PALE); m.wave(0, 0.1f, 0, 0, 1, 0, 1.9f * p, e, EMBER); for (int i = 0; i < 2; i++) curl(m, i == 0 ? 0.6f : -0.6f, 0.6f * p, 0, i == 0 ? 0.5f : -0.5f, 1, 0.2f, 1.5f * p * ease(e * 2), 0.14f * p, t * 0.2f + i, left); }
        embers(m, 0, -0.9f * p, 0, 1.3f * p, 2.2f * p, 14, 24, t, left);
    }

    /** The bomb bursts: a black flash, a ring of rolling smoke three blocks out, a column that swells into a cap, bits of casing flying. */
    private void blast(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), go = ease(t / 7), left = 1 - smooth((e - 0.55f) / 0.45f), R = 2.5f * p;
        for (int i = 0, n = m.some(10, 7); i < n; i++) { float a = i * TAU / n + 0.2f, q = R * 0.92f * go; heap(m, cos(a) * q, -0.3f + 0.35f * e, sin(a) * q, R * (0.17f + 0.09f * go), left, i, t); }
        roll(m, 0, PI, R * 0.86f * go, -0.2f, R * 0.26f * go, 0.12f, 0.9f * left, t); roll(m, PI, TAU, R * 0.86f * go, -0.2f, R * 0.26f * go, 0.12f, 0.9f * left, t + 5);
        for (int i = 0; i < 4; i++) { float g = ease((t - i) / 8); billow(m, 0.25f * sin(i * 2.4f), -0.4f + i * R * 0.34f * g, 0.25f * cos(i * 2.4f), R * 0.24f * g, left, i + 20, t); }
        float cap = ease((t - 3) / 10), cy = -0.4f + R * 1.45f * cap;
        heap(m, 0, cy, 0, R * 0.34f * cap, left, 33, t);
        for (int i = 0, n = m.some(7, 5); i < n; i++) { float a = i * TAU / n + t * 0.02f; billow(m, cos(a) * R * 0.45f * cap, cy - 0.15f, sin(a) * R * 0.45f * cap, R * 0.23f * cap, left, i + 40, t); if (i % 2 == 0) curl(m, cos(a) * R * 0.6f * cap, cy, sin(a) * R * 0.6f * cap, cos(a), -0.45f, sin(a), 1.6f * cap, 0.2f, i + t * 0.15f, left); }
        for (int i = 0, n = m.some(8, 5); i < n; i++) { float dx = way(i, n, 0), dz = way(i, n, 2), f = clamp(t / 16); PaintFigure.rest(); fig(m, PLATE, dx * R * 1.3f * f, 0.2f + 3.2f * f - 4.0f * f * f * (0.6f + rnd(i, 2)), dz * R * 1.3f * f, 0.026f * p, i + t * 0.6f, t * 0.8f + i, 1 - smooth((t - 11) / 5), WHITE); }
        if (t < 9) { m.light(0, 0.2f, 0, 2.0f * p, EMBER, 1 - t / 9); m.wave(0, -0.35f, 0, 0, 1, 0, R * 1.25f, t / 9, HOT); }
        sparks(m, 0, 0.3f, 0, R * 1.2f, clamp(t / 16), m.some(24, 10), 9, HOT, 0xFFC2400C); embers(m, 0, -0.3f, 0, R * 0.85f, 3.0f, 14, 25, t, left);
    }

    private static float atan2(float y, float x) { return (float) Math.atan2(y, x); }
}
