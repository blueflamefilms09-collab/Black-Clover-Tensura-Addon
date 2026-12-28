package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * Vortex Magic: deep teal water and air that turns and drags inwards: funnels with ribbed walls, whirlpools with a raised lip and a dark eye, thick wet arms with foam on
 * their leading edge, and torn blocks of the world carried round in them. Casts look along +x from the hand (ground 1.5 below), areas lie on y 0 round the middle.
 */
final class VortexSpells extends MagicArt {
    private static final String[] PAGES = {"attribute_bolt", "attribute_cut", "attribute_field", "attribute_domain", "attribute_guard", "vortex_step", "maelstrom_core", "spiral_gale",
        "eddy_bolt", "swirl_kick", "vortex_centrifuge", "vortex_undertow", "vortex_whirlpool_snare", "vortex_cyclone_lance", "vortex_maelstrom_ring"};
    private static final int ABYSS = 0xFF05142A, DEEP = 0xFF0B3756, BODY = 0xFF146C8C, TEAL = 0xFF37AEC6, PALE = 0xFF9BECF0, FOAM = 0xFFF2FFFF;
    private static final int KIT = NAMES.length - 1;
    private static final PaintFigure DEBRIS = new PaintFigure("vortex_debris", KIT);
    private static final float[] U = new float[3], V = new float[3], N = new float[3];

    @Override String[] pages() { return PAGES; }

    private static float now;

    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        now = t;
        switch (spell) {
            case 0 -> shot(m, t, dur, len, p);
            case 1 -> lance(m, t, dur, len, p);
            case 5 -> step(m, t, dur, len, p);
            case 7 -> gale(m, t, dur, len, p);
            case 8 -> eddy(m, t, dur, len, p);
            case 9 -> kick(m, t, dur, len, p);
            case 12 -> snare(m, t, dur, len, p);
            case 13 -> corkscrew(m, t, dur, len, p);
            default -> { return false; }
        }
        return true;
    }

    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        now = t;
        switch (spell) {
            case 2 -> whirlpool(m, t, dur, r);
            case 3 -> great(m, t, dur, r);
            case 4 -> mantle(m, t, dur, r);
            case 6 -> core(m, t, dur, r);
            case 10 -> centrifuge(m, t, dur, r);
            case 11 -> undertow(m, t, dur, r);
            case 14 -> ring(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }

    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        now = t;
        switch (spell) {
            case 0 -> implode(m, t, dur, p);
            case 8 -> hooks(m, t, dur, p);
            default -> { return false; }
        }
        return true;
    }

    // ------------------------------------------------------------------ pixel foam (water_tiles.py paints it into the kit sheet)
    private static final float[] CX = new float[64], CY = new float[64], CZ = new float[64], TX = new float[64], TY = new float[64], TZ = new float[64];

    /** A strip of broken foam standing from the points C to C + T, running along at {@code scroll}. */
    private static void crest(MagicMesh m, int n, float left, float scroll) {
        if (left < 0.06f || n < 2) return;
        float run = scroll;
        for (int i = 0; i < n; i++) {
            if (i > 0) run += Math.min(0.4f, 0.25f * len(CX[i] - CX[i - 1], CY[i] - CY[i - 1], CZ[i] - CZ[i - 1]));
            float w = run - 2 * (float) Math.floor(run / 2), u = 0.002f + 0.496f * (w > 1 ? 2 - w : w);
            m.node(CX[i], CY[i], CZ[i], u, 127.5f / 512, alpha(0xFFFFFFFF, left));
            m.node(CX[i] + TX[i], CY[i] + TY[i], CZ[i] + TZ[i], u, 64.5f / 512, alpha(0xFFFFFFFF, left));
        }
        m.net(KIT, false, 2);
    }

    /** A broken crest round n at radius r, {@code high} tall, leaning {@code lean} outward. */
    private static void rim(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float r, float high, float lean, float left, float scroll) {
        if (left < 0.06f || r < 0.3f || high < 0.04f) return;
        frameOf(nx, ny, nz);
        int n = m.some(Math.min(36, 12 + (int) (r * 6)), 10);
        for (int i = 0; i <= n; i++) {
            float a = TAU * i / n + scroll * 0.3f, c = cos(a), d = sin(a), h = high * (0.75f + 0.25f * sin(a * 5 - scroll * 3));
            float ox = U[0] * c + V[0] * d, oy = U[1] * c + V[1] * d, oz = U[2] * c + V[2] * d;
            CX[i] = x + ox * r; CY[i] = y + oy * r; CZ[i] = z + oz * r;
            TX[i] = N[0] * h + ox * h * lean; TY[i] = N[1] * h + oy * h * lean; TZ[i] = N[2] * h + oz * h * lean;
        }
        crest(m, n + 1, left, scroll);
    }

    // ------------------------------------------------------------------ the water itself
    private static void frameOf(float nx, float ny, float nz) {
        axes(nx, ny, nz);
        N[0] = F[0]; N[1] = F[1]; N[2] = F[2]; U[0] = F[3]; U[1] = F[4]; U[2] = F[5]; V[0] = F[6]; V[1] = F[7]; V[2] = F[8];
    }

    /** The angle round the last frame at which the eye stands. */
    private static float eyeAngle(MagicMesh m, float x, float y, float z) {
        float ex = m.eye(0) - x, ey = m.eye(1) - y, ez = m.eye(2) - z;
        return (float) Math.atan2(ex * V[0] + ey * V[1] + ez * V[2], ex * U[0] + ey * U[1] + ez * U[2]);
    }

    /** The colour across one arm of a whirl: a white lip, pale water behind it, then down into the dark. {@code ph} 0..1. */
    private static int arm(float ph) {
        return ph < 0.07f ? FOAM : ph < 0.2f ? blend(FOAM, TEAL, (ph - 0.07f) / 0.13f) : ph < 0.55f ? blend(TEAL, BODY, (ph - 0.2f) / 0.35f) : ph < 0.9f ? blend(BODY, DEEP, (ph - 0.55f) / 0.35f) : blend(DEEP, FOAM, (ph - 0.9f) / 0.1f);
    }

    /**
     * A whirl seen from above: a surface round n between r0 and r1 with {@code arms} spiral arms in it. {@code dip} sinks its middle below the rim, {@code lip} raises a wave
     * at its rim, {@code twist} how far the arms wind (turns), {@code spin} their turn. The far half is laid down first.
     */
    private static void disc(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float r0, float r1, float dip, float lip, int arms, float twist, float spin, float left, int rows, int cols) {
        if (left < 0.03f || r1 < 0.08f) return;
        frameOf(nx, ny, nz);
        rows = m.some(rows, 4); cols = m.some(cols, arms * 5);
        float back = eyeAngle(m, x, y, z) + PI;
        for (int half = 0; half < 2; half++) {
            float from = half == 0 ? back - PI / 2 : back + PI / 2;
            for (int j = 0; j <= rows; j++) {
                float q = j / (float) rows, r = r0 + (r1 - r0) * q, s = (q - 0.88f) / 0.1f, h = -dip * (1 - q) * (1 - q) + lip * (float) Math.exp(-s * s);
                for (int i = 0, n = cols / 2; i <= n; i++) {
                    float a = from + PI * i / n, ph = frac(a * arms / TAU + twist * q * arms - spin), c = cos(a) * r, d = sin(a) * r;
                    int col = blend(arm(ph), ABYSS, (1 - q) * (1 - q) * 0.9f);
                    if (lip > 0 && q > 0.86f && q < 0.97f) col = blend(col, FOAM, 0.55f);                       // the crest of the wave
                    float thin = ph > 0.55f && ph < 0.9f ? 0.72f : 1;
                    m.node(x + U[0] * c + V[0] * d + N[0] * h, y + U[1] * c + V[1] * d + N[1] * h, z + U[2] * c + V[2] * d + N[2] * h, 0.5f, 0.5f, alpha(col, left * thin * (1 - 0.45f * smooth((q - 0.9f) * 10))));
                }
                }
            m.net(SOFT, false, cols / 2 + 1);
        }
        if (r1 < 0.7f) return;
        float high = Math.min(0.75f, 0.08f + 0.11f * r1);
        rim(m, x + N[0] * lip * 0.8f, y + N[1] * lip * 0.8f, z + N[2] * lip * 0.8f, nx, ny, nz, r0 + (r1 - r0) * 0.9f, high, 0.35f, left, spin);
        if (r1 < 2) return;
        for (int k = 0; k < arms; k++) {
            int n = 7;
            for (int i = 0; i < n; i++) {
                float q = 0.2f + 0.68f * i / (n - 1f), r = r0 + (r1 - r0) * q, a = TAU * (k + 0.06f + spin) / arms - TAU * twist * q, h = -dip * (1 - q) * (1 - q) + 0.04f, c = cos(a), d = sin(a), up = high * 0.8f * sin(PI * (0.08f + 0.84f * i / (n - 1f)));
                float ox = U[0] * c + V[0] * d, oy = U[1] * c + V[1] * d, oz = U[2] * c + V[2] * d;
                CX[i] = x + ox * r + N[0] * h; CY[i] = y + oy * r + N[1] * h; CZ[i] = z + oz * r + N[2] * h; TX[i] = N[0] * up; TY[i] = N[1] * up; TZ[i] = N[2] * up;
            }
            crest(m, n, left, spin + k * 0.7f);
        }
    }

    /**
     * The wall of a funnel along n from radius r0 to r1 over {@code high}: ribbed with {@code arms} helical ridges that stand out of it, lit on one side, its far wall first.
     * {@code amp} how far the ridges stand out, {@code bend} > 1 flares it late. {@code floor} nothing goes under it.
     */
    private static void funnel(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float high, float r0, float r1, float bend, int arms, float twist, float spin, float amp, float floor, float left, int rows, int cols) {
        if (left < 0.03f || high < 0.08f) return;
        frameOf(nx, ny, nz);
        rows = m.some(rows, 5); cols = m.some(cols, arms * 4);
        float back = eyeAngle(m, x + N[0] * high * 0.5f, y + N[1] * high * 0.5f, z + N[2] * high * 0.5f) + PI;
        for (int half = 0; half < 2; half++) {
            float from = half == 0 ? back - PI / 2 : back + PI / 2;
            for (int j = 0; j <= rows; j++) {
                float h = j / (float) rows, base = r0 + (r1 - r0) * (float) Math.pow(h, bend);
                for (int i = 0, n = cols / 2; i <= n; i++) {
                    float a = from + PI * i / n, ph = frac(a * arms / TAU + twist * h - spin), ridge = sin(PI * clamp(ph / 0.55f)), r = base * (1 + amp * ridge), c = cos(a), d = sin(a);
                    float ox = U[0] * c + V[0] * d, oy = U[1] * c + V[1] * d, oz = U[2] * c + V[2] * d, lit = clamp(0.55f + 0.5f * (ox * 0.3f + oy * 0.7f - oz * 0.65f));
                    int col = arm(ph);
                    col = blend(blend(col, ABYSS, 0.62f), col, lit);
                    col = blend(col, FOAM, 0.85f * smooth((h - 0.86f) * 8));                                  // white water round its mouth
                    float a0 = left * (ph < 0.55f ? 0.97f : 0.74f) * smooth(h * 6 + 0.35f);
                    m.node(x + N[0] * high * h + ox * r, Math.max(floor, y + N[1] * high * h + oy * r), z + N[2] * high * h + oz * r, 0.5f, 0.5f, alpha(col, a0));
                }
            }
            m.net(SOFT, false, cols / 2 + 1);
        }
        if (high < 1.2f) return;
        for (int k = 0; k < arms; k++) {
            int n = 9;
            for (int i = 0; i < n; i++) {
                float h = 0.12f + 0.8f * i / (n - 1f), a = TAU * (k + 0.22f + spin - twist * h) / arms, r = (r0 + (r1 - r0) * (float) Math.pow(h, bend)) * (1 + amp) * 1.04f, c = cos(a), d = sin(a), up = high * 0.09f * sin(PI * (0.08f + 0.84f * i / (n - 1f)));
                CX[i] = x + N[0] * high * h + (U[0] * c + V[0] * d) * r; CY[i] = Math.max(floor, y + N[1] * high * h + (U[1] * c + V[1] * d) * r); CZ[i] = z + N[2] * high * h + (U[2] * c + V[2] * d) * r;
                TX[i] = N[0] * up; TY[i] = N[1] * up; TZ[i] = N[2] * up;
            }
            crest(m, n, left, spin * 2 + k);
        }
    }

    /**
     * A thick arm of running water through the first n points of X, Y, Z, W: a swollen, uneven skin with dark and white bands racing along it and spray torn off its back.
     */
    private static void rope(MagicMesh m, int n, float left, boolean foam) {
        if (left < 0.04f || n < 2) return;
        FlowWet.dye(DEEP, TEAL, FOAM);
        float px = 0.31f, py = 0.2f, pz = 0.93f; int sides = m.some(7, 4);
        for (int i = 0; i < n; i++) {
            int a = Math.max(0, i - 1), b = Math.min(n - 1, i + 1); float dx = X[b] - X[a], dy = Y[b] - Y[a], dz = Z[b] - Z[a], l = Math.max(1e-5f, len(dx, dy, dz)); dx /= l; dy /= l; dz /= l;
            float k = px * dx + py * dy + pz * dz; px -= k * dx; py -= k * dy; pz -= k * dz; l = Math.max(1e-5f, len(px, py, pz)); px /= l; py /= l; pz /= l; float qx = dy * pz - dz * py, qy = dz * px - dx * pz, qz = dx * py - dy * px;
            for (int e = 0; e <= sides; e++) {
                float g = TAU * e / sides, c = cos(g), d = sin(g), nx = px * c + qx * d, ny = py * c + qy * d, nz = pz * c + qz * d, w = W[i] * (1 + 0.22f * sin(i * 1.9f - now * 0.9f + (e % sides) * 1.8f));
                float x = X[i] + nx * w, y = Y[i] + ny * w, z = Z[i] + nz * w, ph = frac(i * 0.21f - now * 0.11f + (e % sides) / (float) sides);
                int col = FlowWet.wet(m, x, y, z, nx, ny, nz, left);
                if (ph < 0.16f) col = blend(col, alpha(FOAM, left), 0.85f); else if (ph > 0.55f) col = blend(col, alpha(ABYSS, left), 0.5f * smooth((ph - 0.55f) * 4));
                m.node(x, y, z, 0.4f, 0.4f, col);
            }
        }
        m.net(MOON, false, sides + 1);
        if (!foam) return;
        int step = n > 20 ? 2 : 1, c = 0;
        for (int i = 0; i < n; i += step) { CX[c] = X[i]; CY[c] = Y[i] + W[i] * 0.75f; CZ[c] = Z[i]; TX[c] = 0; TY[c] = W[i] * 1.5f; TZ[c] = 0; c++; }
        crest(m, c, left, -now * 0.06f);
        for (int i = 2; i < n - 1; i += 3) {                                                                           // beads of spray over its back
            float f = frac(now * 0.07f + i * 0.37f), lift = W[i] * (1.2f + 1.4f * f), side = sin(i * 2.7f) * W[i];
            m.sprite(SOFT, false, X[i] + side, Y[i] + lift, Z[i] - side, W[i] * 0.55f * (1 - f) + 0.02f, 0, alpha(FOAM, left));
        }
    }

    /** A flat tapered streak of moving water: clear at its tail, white at its head. */
    private static void streak(MagicMesh m, int n, float half, int tail, int head, float left) {
        if (left < 0.03f) return;
        for (int i = 0; i < n; i++) { float f = i / (n - 1f); m.point(X[i], Y[i], Z[i], half * (0.15f + 0.85f * f) * (i == n - 1 ? 0.25f : 1), alpha(blend(tail, head, f), left * smooth(f * 1.6f))); }
        m.ribbon(RIBBON, false, 1, 0.3f);
    }

    /** An arc of a ring round n, as a wet rope that is thick in the middle. */
    private static void arc(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float r, float from, float sweep, float thick, float left, int n) {
        if (left < 0.04f || r < 0.05f) return;
        frameOf(nx, ny, nz);
        n = m.some(n, 6);
        for (int i = 0; i < n; i++) {
            float f = i / (n - 1f), a = from + sweep * f, c = cos(a) * r, d = sin(a) * r;
            X[i] = x + U[0] * c + V[0] * d; Y[i] = y + U[1] * c + V[1] * d; Z[i] = z + U[2] * c + V[2] * d; W[i] = thick * (0.12f + 0.88f * (float) Math.pow(Math.max(0, sin(PI * Math.min(1, f * 0.9f + 0.05f))), 0.7f));
        }
        rope(m, n, left, true);
    }

    /** White water thrown off: droplets that spring out and fall. {@code e} 0..1, {@code up} how much of the throw is upward. */
    private static void spray(MagicMesh m, float x, float y, float z, float r0, float reach, float up, float e, int many, int salt, float size) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, n = m.some(many, many / 3); i < n; i++) {
            float a = i * 2.39996f + salt, q = r0 + reach * (0.5f + 0.7f * rnd(i, salt)) * ease(e), h = up * (0.4f + rnd(i, salt + 1)) * (e * 2.4f - 2.2f * e * e), dx = cos(a), dz = sin(a), l = size * 3 * (1 - e);
            m.streak(SOFT, false, x + dx * (q - l), y + h - up * 0.3f * (1 - e) * (1 - e), z + dz * (q - l), dx * l, up * 0.25f * (1 - 2 * e), dz * l, size * (1 - 0.6f * e), alpha(TEAL, 0.4f * (1 - e)), alpha(i % 3 == 0 ? FOAM : PALE, 1 - e * e));
        }
    }

    /** The leap after the pull: a sheet thrown up in a ring, banded, its torn teeth white. {@code e} 0..1. */
    private static void splash(MagicMesh m, float x, float y, float z, float reach, float high, float e, int teeth, float left) {
        if (e <= 0 || e >= 1 || left < 0.04f) return;
        int cols = m.some(teeth * 6, teeth * 3); float out = ease(e * 1.3f), up = high * sin(PI * clamp(e * 0.95f + 0.05f));
        for (int j = 0; j <= 4; j++) {
            float f = j / 4f;
            for (int i = 0; i <= cols; i++) {
                float a = TAU * (i % cols) / cols, tooth = (float) Math.pow(0.5f + 0.5f * cos(a * teeth), 2), q = reach * (0.35f + 0.65f * out) * (0.55f + 0.45f * f * f), h = up * (0.45f + 0.75f * tooth) * (f - 0.2f * f * f);
                int col = j == 4 ? blend(TEAL, FOAM, 0.35f + 0.65f * tooth) : blend(arm(frac(a * 9 / TAU + f * 0.8f - now * 0.05f)), ABYSS, 0.6f * (1 - f) + 0.22f * (1 - sin(a + 0.8f)));
                m.node(x + cos(a) * q, y + h, z + sin(a) * q, 0.5f, 0.5f, alpha(col, left * (j == 0 ? 0.6f : 0.95f)));
            }
        }
        m.net(SOFT, false, cols + 1);
        int many = Math.min(62, cols);
        for (int i = 0; i <= many; i++) {                                                                              // the torn teeth break into pixels at their tips
            float a = TAU * i / many, tooth = (float) Math.pow(0.5f + 0.5f * cos(a * teeth), 2), q = reach * (0.35f + 0.65f * out), h = up * (0.45f + 0.75f * tooth) * 0.8f;
            CX[i] = x + cos(a) * q; CY[i] = y + h - 0.12f; CZ[i] = z + sin(a) * q; TX[i] = cos(a) * 0.1f; TY[i] = 0.2f + 0.5f * tooth * (1 - e); TZ[i] = sin(a) * 0.1f;
        }
        crest(m, many + 1, left, e * 3);
        rim(m, x, y + 0.02f, z, 0, 1, 0, reach * (0.55f + 0.6f * out), high * 0.3f * (1 - e * e), 0.5f, left, e * 4);
        for (int i = 0; i < teeth; i++) { float a = i * TAU / teeth, q = reach * (0.5f + 0.75f * out); m.sprite(SOFT, false, x + cos(a) * q, y + up * (1.1f + 0.3f * rnd(i, 3)) - e * e * high, z + sin(a) * q, reach * 0.055f * (1 - e) + 0.03f, 0, alpha(FOAM, left)); }
    }

    /** One torn block of the world (grass, dirt, cobble, log, leaves, planks), tumbling; {@code half} half its edge in blocks. */
    private static void block(MagicMesh m, int kind, float x, float y, float z, float half, float turn) {
        if (half < 0.03f) return;
        int k = Math.floorMod(kind, 6);
        PaintFigure.rest(); PaintFigure.bend(k, turn * 0.7f, turn, turn * 0.4f);
        DEBRIS.part(m, k, x, y, z, half / 4);
    }

    // ------------------------------------------------------------------ Vortex Shot: a drill of spinning water that drags everything in where it bursts
    private static void shot(MagicMesh m, float t, float dur, float len, float p) {
        float k = clamp(t / dur), head = 1.8f + Math.max(0, len - 1.8f) * k, s = 1.65f * Math.min(1.5f, 0.55f + 0.45f * p), left = 1 - smooth((k - 0.93f) / 0.07f), spin = t * 0.16f;
        float back = Math.max(1.0f, head - 1.9f * s);
        funnel(m, head + 0.35f * s, 0, 0, -1, 0, 0, head + 0.35f * s - back, 0.08f, 1.15f * s, 0.8f, 3, 0.9f, -spin * 2.2f, 0.16f, -1.4f, left, 9, 30);
        disc(m, back + 0.1f, 0, 0, -1, 0, 0, 0.15f, 1.3f * s, 0, 0, 3, 0.35f, spin * 2.2f, left * 0.9f, 5, 30);        // the spiral you see from behind
        for (int w = 0; w < 3; w++) {                                                                                  // three thick tails winding after it
            int n = 14;
            for (int i = 0; i < n; i++) {
                float f = i / (n - 1f), x = Math.max(0.9f, back - 4.2f * f), a = w * TAU / 3 - t * 0.9f + f * 4.5f, q = s * (1.05f - 0.55f * f);
                X[i] = x; Y[i] = sin(a) * q; Z[i] = cos(a) * q; W[i] = 0.17f * s * (1 - f * 0.85f);
            }
            rope(m, n, left, true);
        }
        for (int w = 0; w < 2; w++) {                                                                                  // two wide wings of water swung round it
            arc(m, back, 0, 0, -1, 0.0f, 0, 2.0f * s, -t * 0.45f + w * PI, 2.2f, 0.2f * s, left, 14);
        }
        m.sprite(SOFT, true, head, 0, 0, 0.7f * s, 0, alpha(PALE, 0.55f * left));
        for (int i = 0; i < 4; i++) {                                                                                  // the air it has torn, turning behind it
            float x = 3.5f + i * 3.2f, age = (t - dur * (x - 1.8f) / Math.max(1, len - 1.8f)) / 9;
            if (x < back - 1 && age > 0 && age < 1) rim(m, x, 0, 0, -1, 0, 0, s * (0.8f + 0.9f * ease(age)), 0.55f * (1 - age), 0.8f, 1, age + i);
        }
        float go = t / 7;                                                                                              // it is torn out of the air before the hand
        if (go < 1) { disc(m, 1.9f, 0, 0, -1, 0, 0, 0.5f * s + go, 1.0f * s + 1.3f * go, 0, 0, 4, 0.4f, spin * 3, 0.85f * (1 - go), 3, 36); spray(m, 1.9f, 0, 0, 0.6f, 1.6f, 0.6f, go, 14, 3, 0.06f); }
    }

    /** Where the shot bursts: five arms sweep into the middle, then the water leaps out of it. */
    private static void implode(MagicMesh m, float t, float dur, float p) {
        float s = Math.max(0.4f, p), in = clamp(t / (0.4f * dur)), out = clamp((t - 0.38f * dur) / (0.62f * dur)), left = 1 - smooth((t - 0.72f * dur) / (0.28f * dur)), spin = t * 0.09f;
        float shrink = 1 - 0.75f * ease(in) + 0.75f * ease(out);
        disc(m, 0, -0.9f, 0, 0, 1, 0, 0.15f, 2.7f * s * shrink, 0.25f, 0.55f * s * (1 - out), 5, 0.3f, spin * 2, left, 7, 50);
        if (in < 1) disc(m, 0, 0.3f, 0, -1, 0, 0, 0.3f + 2.4f * s * (1 - ease(in)), 0.9f + 3.0f * s * (1 - ease(in)), 0, 0, 5, 0.35f, spin * 4, 0.85f * (1 - in * in), 3, 45);
        for (int w = 0; w < 5 && t < 0.62f * dur; w++) {                                                             // the pull: arms that close on the middle
            int n = 14; float reach = 4.8f * s * (1 - 0.8f * ease(in));
            for (int i = 0; i < n; i++) {
                float f = i / (n - 1f), q = reach * (1 - 0.85f * f), a = w * TAU / 5 + f * 2.6f + spin * 3;
                X[i] = cos(a) * (q + 0.15f); Y[i] = -0.6f + 2.2f * f * f * s + 0.5f * sin(PI * f); Z[i] = sin(a) * (q + 0.15f); W[i] = 0.4f * s * sin(PI * (0.18f + 0.76f * f));
            }
            rope(m, n, 1 - smooth((t - 0.45f * dur) / (0.17f * dur)), true);
        }
        if (out > 0) {
            funnel(m, 0, -0.95f, 0, 0, 1, 0, 4.8f * s * ease(out * 1.4f), 0.7f * s, (0.55f + 1.2f * out) * s, 2.2f, 3, 1.1f, spin * 3, 0.2f, -0.98f, left * 0.95f, 8, 24);
            splash(m, 0, -0.95f, 0, 3.0f * s, 3.0f * s, out, 8, left);
            spray(m, 0, -0.4f, 0, 0.4f, 2.8f * s, 2.0f * s, out, 26, 8, 0.08f * s);
        }
        if (in < 1) m.sprite(SOFT, true, 0, 0, 0, 1.1f * s * (1 - in), 0, alpha(PALE, 0.8f));
    }

    // ------------------------------------------------------------------ Spiral Lance: one long fluted drill that rakes back toward you
    private static void lance(MagicMesh m, float t, float dur, float len, float p) {
        float grow = ease(t / 4), tip = 2 + (len - 2) * grow, left = 1 - smooth((t - dur + 5) / 5), spin = t * 0.22f, s = Math.min(1.4f, 0.4f + 0.5f * p);
        float neck = Math.max(1.6f, tip - 4.2f * s);
        funnel(m, 1.4f, 0, 0, 1, 0, 0, neck - 1.4f, 0.12f * s, 0.5f * s, 1, 4, 3.2f, spin * 2, 0.35f, -1.4f, left, 22, 16);            // the twisted shaft
        funnel(m, neck - 0.25f, 0, 0, 1, 0, 0, tip - neck + 1.1f, 1.15f * s, 0.02f, 0.85f, 3, 1.7f, spin * 3, 0.3f, -1.4f, left, 12, 30);   // the head of the drill
        disc(m, neck - 0.3f, 0, 0, -1, 0, 0, 0.45f * s, 1.35f * s, 0, 0, 3, 0.3f, spin * 2, left * 0.9f, 3, 30);
        for (int k = 0; k < 4; k++) {                                                                                  // rings that run back along it: the pull
            float f = frac(k / 4f - t * 0.085f), x = 1.9f + (neck - 2.4f) * f;
            if (x > neck - 0.5f || neck < 3) continue;
            float r = (1.0f + 1.25f * f) * s, a = -spin * 4 + k * 1.7f, l = left * smooth(f * 7) * smooth((1 - f) * 7);
            arc(m, x, 0, 0, 1, 0, 0, r, a, 2.3f, 0.17f * s, l, 10); arc(m, x, 0, 0, 1, 0, 0, r, a + PI, 2.3f, 0.17f * s, l, 10);
        }
        float hit = (t - 4) / (dur - 4);
        if (hit > 0 && hit < 1) { disc(m, tip + 0.4f, 0, 0, -1, 0, 0, 0.5f + hit, 1.2f + 1.6f * ease(hit), 0, 0, 5, 0.3f, spin * 2, (1 - hit) * 0.9f, 3, 40); spray(m, len, -0.3f, 0, 0.3f, 2.4f, 1.3f, hit, 18, 5, 0.08f); }
        if (t < 6) disc(m, 1.8f, 0, 0, -1, 0, 0, 0.7f, 1.9f - 0.1f * t, 0, 0, 4, 0.3f, spin * 3, 0.8f * (1 - t / 6), 3, 36);
    }

    // ------------------------------------------------------------------ Vortex Step: you go, and three small whirlpools stay behind you
    private static void step(MagicMesh m, float t, float dur, float len, float p) {
        float run = ease(t / (dur * 0.5f)), at = len * run, left = 1 - smooth((t - 0.66f * dur) / (0.34f * dur)), spin = t * 0.2f, ground = -0.98f;
        for (int k = 0; k < 3; k++) {
            float x = len * (0.12f + 0.3f * k), born = (t - dur * 0.1f * k) / 3; if (born <= 0) continue;
            float g = ease(born), z = k == 1 ? -0.35f : 0.35f;
            disc(m, x, ground, z, 0, 1, 0, 0.1f, 1.55f * g, 0.2f, 0.4f, 3, 0.35f, spin * 2 + k, left, 5, 30);
            funnel(m, x, ground, z, 0, 1, 0, (1.7f - 0.2f * k) * g, 0.16f, 0.95f * g, 1.6f, 3, 1.1f, spin * 2.6f + k * 0.4f, 0.22f, ground, left, 9, 24);
            spray(m, x, ground + 0.3f, z, 0.5f, 1.2f, 0.9f, clamp((t - 2 - k) / (dur - 4)), 8, k, 0.06f);
        }
        float tail = Math.max(0, at - 9), stop = Math.max(tail, at - 1.7f);                                            // the corkscrew wake, short of where you now stand
        for (int w = 0; w < 2; w++) {
            int n = 26;
            for (int i = 0; i < n; i++) {
                float f = i / (n - 1f), x = tail + (stop - tail) * f, a = w * PI + x * 1.7f - t * 0.8f, q = 0.9f;
                X[i] = x; Y[i] = sin(a) * q * 0.8f; Z[i] = cos(a) * q; W[i] = 0.2f * sin(PI * (0.04f + 0.92f * f));
            }
            rope(m, n, left, true);
        }
        float there = (t - dur * 0.4f) / (dur * 0.6f);
        if (there > 0) disc(m, len, ground + 0.05f, 0, 0, 1, 0, 0.9f, 1.3f + 1.2f * ease(there), 0, 0, 4, 0.4f, spin * 3, 0.85f * (1 - there), 3, 36);
    }

    // ------------------------------------------------------------------ Spiral Gale: a funnel on its side that opens over the whole cone
    private static void gale(MagicMesh m, float t, float dur, float len, float p) {
        float grow = ease(t / (dur * 0.45f)), end = 1.4f + (len - 1.4f) * grow, left = 1 - smooth((t - 0.66f * dur) / (0.34f * dur)), spin = t * 0.19f, k = Math.min(1.5f, 0.5f + 0.5f * p);
        float mouth = 3.0f * k * (0.35f + 0.65f * grow);
        funnel(m, 1.2f, 0, 0, 1, 0, 0, end - 1.2f, 0.18f, mouth, 1.15f, 4, 1.15f, spin * 1.7f, 0.14f, -1.45f, left * 0.62f, 14, 40);
        for (int w = 0; w < 4; w++) {                                                                                  // thick bands of the gale winding out with it
            int n = 18;
            for (int i = 0; i < n; i++) {
                float f = i / (n - 1f), x = 1.2f + (end - 1.2f) * f, a = w * TAU / 4 - t * 0.55f + f * 3.6f, q = 0.2f + (mouth - 0.2f) * (float) Math.pow(f, 1.15f) * 1.06f;
                X[i] = x; Y[i] = Math.max(-1.35f, sin(a) * q); Z[i] = cos(a) * q; W[i] = (0.05f + 0.26f * f) * (i == n - 1 ? 0.3f : 1) * k;
            }
            rope(m, n, left * 0.95f, true);
        }
        for (int i = 0, n = m.some(10, 5); i < n; i++) {                                                               // what it throws up at the far end
            float a = i * 2.39996f, f = frac(t * 0.08f + rnd(i, 4)), q = mouth * (0.35f + 0.6f * rnd(i, 2));
            block(m, i, end - 0.6f - 1.5f * rnd(i, 7) + f, -1.1f + (1.0f + 2.6f * rnd(i, 3)) * f * grow, cos(a + spin * 2) * q, 0.2f * left * grow, t * 0.4f + i);
        }
        float lift = (t - dur * 0.3f) / (dur * 0.7f);
        if (lift > 0 && lift < 1) spray(m, end, -0.6f, 0, 0.5f, 2.6f, 2.6f, lift, 22, 11, 0.09f);
    }

    // ------------------------------------------------------------------ Eddy Bolt: a rolling wheel of water, hollow in the middle, shedding small eddies
    private static void eddy(MagicMesh m, float t, float dur, float len, float p) {
        float k = clamp(t / dur), x = 1.9f + Math.max(0, len - 1.9f) * k, s = 1.35f * Math.min(1.5f, 0.55f + 0.45f * p), left = 1 - smooth((k - 0.93f) / 0.07f), R = 1.3f * s, r = 0.5f * s, roll = t * 0.55f;
        int big = m.some(28, 16), small = m.some(9, 6);
        FlowWet.dye(DEEP, TEAL, FOAM);
        for (int i = 0; i <= big; i++) {
            float a = TAU * (i % big) / big, c = cos(a), d = sin(a);
            for (int j = 0; j <= small; j++) {
                float b = TAU * (j % small) / small, nx = sin(b), ny = c * cos(b), nz = d * cos(b), px = x + nx * r, py = c * R + ny * r, pz = d * R + nz * r;
                float ph = frac(a * 4 / TAU + (b - roll) / TAU);
                int col = FlowWet.wet(m, px, py, pz, nx, ny, nz, left);
                if (ph < 0.22f) col = blend(col, alpha(FOAM, left), 0.9f); else if (ph > 0.55f) col = blend(col, alpha(ABYSS, left), 0.45f);
                m.node(px, py, pz, 0.4f, 0.4f, col);
            }
        }
        m.net(MOON, false, small + 1);
        rim(m, x, 0, 0, -1, 0, 0, R + r * 0.7f, 0.6f * s, 0.9f, left, t * 0.25f);                                        // foam torn off the wheel
        disc(m, x, 0, 0, -1, 0, 0, 0.05f, R - r * 0.6f, 1.1f * s, 0, 3, 0.5f, -t * 0.2f, left * 0.9f, 5, 24);               // the still water turning the other way inside
        for (int i = 1; i <= 4; i++) {                                                                                 // the eddies it leaves behind, to this side and that
            float bx = x - 1.35f * i * s; if (bx < 1.0f) continue;
            float side = (i % 2 == 0 ? 1 : -1) * (1.0f + 0.35f * i) * s, q = s * (0.85f - 0.11f * i), a = i * 2.2f + t * 0.5f * (i % 2 == 0 ? 1 : -1);
            arc(m, bx, sin(i * 3.1f) * 0.25f, side, -1, 0, 0, q, a, 4.4f, 0.19f * s * (1 - 0.13f * i), left * (1 - 0.17f * i), 12);
        }
    }

    /** Where the eddy bursts: hooks of water reach past the foe and curl back the way the bolt came. */
    private static void hooks(MagicMesh m, float t, float dur, float p) {
        float s = Math.max(0.4f, p), go = ease(t / (dur * 0.4f)), back = smooth((t - dur * 0.3f) / (dur * 0.55f)), left = 1 - smooth((t - 0.7f * dur) / (0.3f * dur)), spin = t * 0.1f;
        for (int w = 0; w < 6; w++) {
            float side = w % 2 == 0 ? 1 : -1, y = (w / 2 - 1) * 0.75f, big = 1 - 0.14f * (w / 2);
            int n = 18;
            for (int i = 0; i < n; i++) {
                float f = i / (n - 1f) * go, a = f * 4.4f;                                                             // out to the side, round the far end, and home
                X[i] = sin(a) * 2.5f * s * big - 3.0f * s * f * back; Y[i] = y * s * (0.45f + 1.15f * f) * (1 - 0.3f * back) + 0.25f * sin(a + w); Z[i] = side * (1 - cos(a)) * 1.55f * s * big * (1 - 0.45f * back * f);
                W[i] = 0.24f * s * (float) Math.pow(Math.max(0, sin(PI * (0.04f + 0.94f * i / (n - 1f)))), 1.3f);
            }
            rope(m, n, left, true);
        }
        splash(m, 0, -0.95f, 0, 3.0f * s, 3.0f * s, clamp(t / dur), 7, left);
        funnel(m, 0, -0.9f, 0, 0, 1, 0, 3.6f * s * go * (1 - 0.4f * back), 0.2f, 0.85f * s, 1.8f, 3, 1.1f, spin * 4, 0.25f, -0.98f, left * 0.95f, 7, 22);   // the eddy stands up through the foe
        disc(m, 0.2f - 1.2f * back, -0.9f, 0, 0, 1, 0, 0.1f, 2.6f * s * go * (1 - 0.35f * back), 0.2f, 0.4f, 4, 0.35f, -spin * 2, left, 6, 40);
        disc(m, 0.6f - 1.4f * back, 0.1f, 0, -1, 0.15f, 0, 0.1f, 1.45f * s * go, 0.5f, 0, 3, 0.45f, spin * 3, left * (1 - back * 0.5f), 5, 30);
        spray(m, -0.5f, -0.2f, 0, 0.3f, 2.4f * s, 1.4f * s, t / dur, 20, 9, 0.07f);
    }

    // ------------------------------------------------------------------ Swirl Kick: a sweep of water from the leg that curls up at its end
    private static void kick(MagicMesh m, float t, float dur, float len, float p) {
        float swing = ease(t / (dur * 0.55f)), left = 1 - smooth((t - 0.62f * dur) / (0.38f * dur)), reach = Math.max(2, len) * Math.min(1.4f, 0.4f + 0.6f * p);
        float head = 2.0f - 3.9f * swing;                                                                              // the angle: from your right round to your left
        for (int layer = 0; layer < 2; layer++) {                                                                      // the blade of the kick: a broad crescent, white at its outer edge
            int n = 26;
            for (int i = 0; i <= n; i++) {
                float f = i / (float) n, a = Math.min(2.0f, head + 3.2f * (1 - f) * (0.45f + 0.55f * swing)), r = reach * (0.62f + 0.34f * sin(PI * f * 0.8f)) - layer * 0.8f, w = (1.55f - layer * 0.75f) * (float) Math.pow(Math.max(0, sin(PI * (f * 0.9f + 0.04f))), 0.8f);
                float y = -0.25f - 0.62f * sin(a) * (1 + 0.3f * layer) + layer * 0.3f, ph = frac(f * 7 - t * 0.2f);
                for (int e = 0; e < 5; e++) {
                    float q = r - w * (e == 0 ? -0.05f : e == 1 ? 0.12f : e == 2 ? 0.45f : e == 3 ? 0.75f : 1);
                    int col = e == 0 ? FOAM : e == 1 ? (ph < 0.5f ? FOAM : PALE) : e == 2 ? blend(TEAL, PALE, ph < 0.3f ? 0.7f : 0) : e == 3 ? BODY : ABYSS;
                    m.node(cos(a) * q, Math.max(-1.45f, y - e * 0.1f), sin(a) * q, 0.5f, 0.5f, alpha(col, left * (e == 4 ? 0.35f : 0.97f) * smooth(f * 3.5f)));
                }
            }
            m.net(SOFT, false, 5);
        }
        int n = 18;
        for (int i = 0; i < n; i++) {                                                                                  // the heavy water at its leading edge, curled up into a hook
            float f = i / (n - 1f), curl = smooth((f - 0.62f) / 0.38f), a = Math.min(2.0f, head + 2.6f * (1 - f) * swing) - 0.5f * curl * curl, r = reach * (0.62f + 0.34f * sin(PI * f * 0.8f)) - 1.0f * curl * curl;
            X[i] = cos(a) * r; Y[i] = Math.max(-1.3f, -0.25f - 0.62f * sin(a) + 0.55f * curl * curl * swing); Z[i] = sin(a) * r; W[i] = 0.22f * (float) Math.pow(Math.max(0, sin(PI * (0.05f + 0.9f * f))), 0.7f);
        }
        rope(m, n, left, true);
        float tip = clamp((t - dur * 0.25f) / (dur * 0.5f));                                                           // the whorl where the foot stops
        disc(m, cos(-1.2f) * reach * 0.8f, -1.4f, sin(-1.2f) * reach * 0.8f, 0, 1, 0, 0.1f, 1.5f * ease(tip), 0.2f, 0.5f, 3, 0.45f, -t * 0.14f, left * smooth(tip * 3), 5, 30);
        spray(m, cos(head) * reach * 0.9f, -0.25f - 0.62f * sin(head), sin(head) * reach * 0.9f, 0.1f, 1.8f, 1.8f, clamp((t - 2) / (dur - 2)), 22, 4, 0.1f);
    }

    // ------------------------------------------------------------------ Whirlpool Snare: a line thrown, then a tightening cage of water round the foe
    private static void snare(MagicMesh m, float t, float dur, float len, float p) {
        float throwIt = ease(t / 5), line = 1 - smooth((t - 10) / 8), left = 1 - smooth((t - dur + 9) / 9), in = ease((t - 4) / 10), spin = t * 0.09f;
        for (int w = 0; w < 2 && line > 0; w++) {
            int n = 24; float end = 1.2f + (len - 1.2f) * throwIt;
            for (int i = 0; i < n; i++) {
                float f = i / (n - 1f), x = 1.2f + (end - 1.2f) * f, a = w * PI + x * 1.5f - t * 1.1f, q = 0.2f + 0.35f * f;
                X[i] = x; Y[i] = sin(a) * q; Z[i] = cos(a) * q; W[i] = 0.07f + 0.08f * f;
            }
            rope(m, n, line, true);
        }
        if (t < 4) return;
        float ground = -1.0f, breathe = 1 + 0.06f * sin(t * 0.5f);
        disc(m, len, ground, 0, 0, 1, 0, 0.3f, 2.5f * in, 0.3f, 0.55f * in, 4, 0.35f, spin * 2, left, 6, 40);
        funnel(m, len, ground, 0, 0, 1, 0, 3.2f * in, 0.45f, 1.7f, 2.4f, 3, 1.2f, spin * 2.4f, 0.18f, ground, left * 0.5f, 12, 30);
        for (int k = 0; k < 4; k++) {                                                                                  // the four coils that bind
            float g = ease((t - 4 - k * 2) / 8); if (g <= 0) continue;
            float y = ground + 0.35f + 0.55f * k, r = (2.6f - 1.7f * g) * breathe * (0.85f + 0.09f * k), a = (k % 2 == 0 ? 1 : -1) * t * 0.26f + k * 1.7f, tilt = k % 2 == 0 ? 0.22f : -0.22f;
            arc(m, len, y, 0, tilt, 1, tilt * 0.5f, r, a, 4.6f, 0.19f, left, 18);
        }
        disc(m, len, ground + 3.2f * in, 0, 0, 1, 0, 0.8f, 2.2f * in, 0.3f, 0, 3, 0.4f, -spin * 3, left * 0.9f, 3, 30);
        spray(m, len, ground + 0.4f, 0, 1.2f, 1.2f, 1.4f, clamp((t - 6) / 14), 18, 6, 0.07f);
        spray(m, len, ground + 1.2f, 0, 0.6f, 1.6f, 0.8f, clamp((t - dur + 12) / 12), 18, 13, 0.07f);                   // it lets go
    }

    // ------------------------------------------------------------------ Cyclone Lance: a hollow corkscrew screwing out along the line, a cyclone at its nose
    private static void corkscrew(MagicMesh m, float t, float dur, float len, float p) {
        float grow = ease(t / (dur * 0.4f)), tip = 2 + (len - 2) * grow, left = 1 - smooth((t - 0.7f * dur) / (0.3f * dur)), spin = t * 0.2f, s = Math.min(1.4f, 0.4f + 0.5f * p);
        for (int w = 0; w < 2; w++) {
            int n = 38;
            for (int i = 0; i < n; i++) {
                float f = i / (n - 1f), x = 1.5f + (tip - 1.5f) * f, a = w * PI + x * 1.45f - t * 1.0f, q = (0.75f + 1.05f * f) * s;
                X[i] = x; Y[i] = Math.max(-1.3f, sin(a) * q); Z[i] = cos(a) * q; W[i] = (0.1f + 0.22f * f) * s * (i == n - 1 ? 0.2f : 1);
            }
            rope(m, n, left, true);
        }
        funnel(m, Math.max(1.5f, tip - 3.0f), 0, 0, 1, 0, 0, Math.min(3.2f, tip - 1.5f), 0.12f, 2.3f * s, 1.7f, 4, 1.0f, -spin * 2, 0.24f, -1.45f, left * 0.88f, 10, 36);
        for (int k = 0; k < 6; k++) {                                                                                  // the air on both sides wound in and back toward you
            float x = 2.5f + (len - 3.5f) * k / 5f, born = (t - dur * 0.12f - k * 0.5f) / (dur * 0.5f); if (born <= 0 || born >= 1 || x > tip) continue;
            float side = k % 2 == 0 ? 1 : -1;
            int n = 12;
            for (int i = 0; i < n; i++) {
                float f = i / (n - 1f) * ease(born), a = f * 2.6f;
                X[i] = x + 0.5f - 2.0f * f; Y[i] = -0.25f + 0.5f * sin(a * 1.3f + k); Z[i] = side * (3.6f * (1 - f) * (1 - f) + 0.8f) * s; W[i] = 0.16f * sin(PI * (0.04f + 0.9f * i / (n - 1f)));
            }
            rope(m, n, (1 - born * born) * left, false);
        }
        if (t < 6) disc(m, 1.9f, 0, 0, -1, 0, 0, 0.6f, 1.8f, 0, 0, 2, 0.5f, spin * 3, 0.85f * (1 - t / 6), 3, 30);
        spray(m, len, -0.2f, 0, 0.4f, 2.4f, 1.2f, clamp((t - dur * 0.4f) / (dur * 0.6f)), 16, 2, 0.08f);
    }

    // ------------------------------------------------------------------ Whirlpool: a basin of turning water with a raised wall and a dark eye
    private static void whirlpool(MagicMesh m, float t, float dur, float r) {
        float g = ease(t / 14), left = 1 - smooth((t - dur + 14) / 14), R = r * (0.35f + 0.65f * g), spin = t * 0.055f;
        disc(m, 0, 0.62f, 0, 0, 1, 0, 0.45f, R, 0.55f, 0.75f * g, 4, 0.34f, spin, left * 0.96f, 14, 68);
        outer(m, R, 1.37f * g, spin, left);
        for (int w = 0; w < 4; w++) {                                                                                  // four heavy arms riding the water down
            int n = 20;
            for (int i = 0; i < n; i++) {
                float f = i / (n - 1f), q = R * (0.9f - 0.72f * f), a = TAU * (w + spin) / 4 + f * 3.6f;
                X[i] = cos(a) * q; Y[i] = 0.62f - 0.45f * f * f + 0.25f * (1 - f); Z[i] = sin(a) * q; W[i] = 0.3f * sin(PI * (0.05f + 0.9f * f)) * g;
            }
            rope(m, n, left, true);
        }
        funnel(m, 0, 0.05f, 0, 0, 1, 0, 1.0f * g, 0.2f, 0.85f * g, 0.6f, 3, 0.8f, spin * 5, 0.2f, 0.02f, left, 6, 24);   // the eye
        for (int i = 0, n = m.some(10, 6); i < n; i++) {                                                               // the world it has torn up goes round and down
            float f = frac(t * 0.011f + i / 10f), q = R * (0.95f - 0.85f * f), a = i * 2.39996f + t * 0.07f + f * 5;
            block(m, i, cos(a) * q, 0.95f - 0.6f * f + 0.15f * sin(t * 0.2f + i), sin(a) * q, 0.34f * g * left * smooth(f * 8) * smooth((1 - f) * 5), t * 0.12f + i * 2);
        }
        for (int k = 0; k < 3; k++) spray(m, 0, 1.2f, 0, R * 0.86f, 0.9f, 0.9f, frac(t / 24 + k / 3f) * left, 18, k * 7, 0.09f);
        spray(m, 0, 0.4f, 0, 0.1f, R * 0.6f, 2.0f, t / 16, 22, 5, 0.1f);
    }

    /** The outer face of the wall of water round the basin, so that it has a body from the side. */
    private static void outer(MagicMesh m, float R, float high, float spin, float left) {
        if (left < 0.03f || high < 0.05f) return;
        int cols = m.some(56, 24); float back = (float) Math.atan2(-m.eye(2), -m.eye(0));
        for (int half = 0; half < 2; half++) {
            float from = half == 0 ? back - PI / 2 : back + PI / 2;
            for (int j = 0; j < 4; j++) {
                float h = j / 3f, q = R * (j == 0 ? 1.08f : j == 1 ? 1.01f : j == 2 ? 0.96f : 0.9f);
                for (int i = 0, n = cols / 2; i <= n; i++) {
                    float a = from + PI * i / n, ph = frac(a * 7 / TAU + h * 0.7f - spin * 2), y = high * (j == 0 ? 0 : j == 1 ? 0.55f : j == 2 ? 0.92f : 1) * (0.86f + 0.14f * sin(a * 7 - spin * 12));
                    m.node(cos(a) * q, y, sin(a) * q, 0.5f, 0.5f, alpha(j == 3 ? FOAM : blend(arm(ph), ABYSS, 0.35f * (1 - h)), left * (j == 0 ? 0.55f : 0.9f)));
                }
            }
            m.net(SOFT, false, cols / 2 + 1);
        }
        rim(m, 0, high * 0.86f, 0, 0, 1, 0, R * 0.95f, 0.3f + 0.08f * R, 0.3f, left, spin * 6);
    }

    // ------------------------------------------------------------------ Great Vortex: a broad ribbed waterspout that walks, lifts and throws
    private static void great(MagicMesh m, float t, float dur, float r) {
        float g = ease(t / 12), left = 1 - smooth((t - dur + 10) / 10), x = 0.3f * t, spin = t * 0.075f, w = r / 3.5f, high = 7.0f * g * w;
        float fling = smooth((t - dur + 16) / 14);
        disc(m, x, 0.05f, 0, 0, 1, 0, 0.5f, 3.6f * w * g, 0.25f, 0.45f, 4, 0.34f, spin * 2, left * 0.92f, 6, 48);
        funnel(m, x, 0.1f, 0, 0, 1, 0, high, 0.75f * w * g, 2.9f * w * (g + fling * 0.3f), 1.5f, 4, 1.9f, spin * 2.3f, 0.2f, 0.02f, left, 22, 40);
        for (int k = 0; k < 3; k++) {                                                                                  // heavy arms wound round the outside
            int n = 24;
            for (int i = 0; i < n; i++) {
                float f = i / (n - 1f), a = k * TAU / 3 + f * 5.2f - t * 0.33f, q = (1.15f + 2.3f * (float) Math.pow(f, 1.5f)) * w * g * (1 + 0.25f * fling);
                X[i] = x + cos(a) * q; Y[i] = 0.3f + high * 0.96f * f; Z[i] = sin(a) * q; W[i] = 0.3f * w * sin(PI * (0.05f + 0.9f * f));
            }
            rope(m, n, left, true);
        }
        disc(m, x, 0.1f + high, 0, 0, 1, 0, 1.6f * w * g, 3.6f * w * g, 0.7f, 0.3f, 5, 0.3f, spin * 2.3f, left * 0.9f, 4, 50);     // the white water round its mouth
        for (int i = 0, n = m.some(14, 7); i < n; i++) {
            float f = frac(t * 0.016f + i / 14f), a = i * 2.39996f - t * 0.2f, q = (1.5f + 2.2f * f) * w * (1 + 2.2f * fling * rnd(i, 3));
            block(m, i, x + cos(a) * q, 0.3f + high * 0.95f * f - 2 * fling * fling, sin(a) * q, 0.36f * g * left * smooth(f * 8), t * 0.15f + i);
        }
        for (int k = 0; k < 2; k++) spray(m, x, 0.3f, 0, 1.0f * w, 2.6f * w, 1.6f, frac(t / 18 + k / 2f) * left * g, 16, k * 5 + 1, 0.11f);
        if (fling > 0) spray(m, x, high * 0.5f, 0, 2.0f * w, 4.0f * w, 2.5f, fling * 0.99f, 30, 12, 0.14f);
    }

    // ------------------------------------------------------------------ Vortex Mantle: a robe of water round the legs, bands round the body, a whirl at each shoulder
    private static void mantle(MagicMesh m, float t, float dur, float r) {
        float g = ease(t / 10), left = 1 - smooth((t - dur + 14) / 14), spin = t * 0.05f, s = Math.max(0.6f, r);
        funnel(m, 0, 0.02f, 0, 0, 1, 0, 1.0f * g, 1.45f * s, 0.48f, 0.6f, 4, -0.9f, spin * 3, 0.22f, 0.02f, left * 0.7f, 7, 36);            // the robe
        disc(m, 0, 0.03f, 0, 0, 1, 0, 0.9f, 2.1f * s * g, 0, 0, 4, 0.4f, spin * 3, left * 0.75f, 3, 40);
        for (int k = 0; k < 3; k++) {
            float tilt = k == 0 ? 0.28f : k == 1 ? -0.34f : 0.14f, a = (k == 1 ? -1 : 1) * t * (0.19f + 0.03f * k) + k * 2.1f;
            arc(m, 0, 0.45f + 0.34f * k, 0, tilt, 1, -tilt * 0.6f, (1.45f - 0.14f * k) * s * g, a, 3.9f, 0.13f - 0.015f * k, left, 20);
        }
        for (int e = -1; e < 2; e += 2) {                                                                              // a small spout hangs spinning at each shoulder
            float z = e * 1.05f * g, y = 0.55f + 0.07f * sin(t * 0.15f + e);
            funnel(m, -0.35f, y, z, 0, 1, e * 0.12f, 0.7f * g, 0.03f, 0.48f * g, 1.3f, 3, 1.2f, e * t * 0.09f, 0.3f, 0.02f, left, 7, 18);
            disc(m, -0.35f, y + 0.69f * g, z + e * 0.08f, 0, 1, e * 0.12f, 0.04f, 0.56f * g, 0.2f, 0.08f, 3, 0.5f, e * t * 0.09f, left, 4, 21);
        }
        for (int k = 0; k < 3; k++) {                                                                                  // how far out it sweeps shots away
            float a = -t * 0.11f + k * TAU / 3;
            int n = 14;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), b = a + 1.3f * f; X[i] = cos(b) * 3.5f; Y[i] = 0.45f + 0.25f * sin(b * 2 + t * 0.1f); Z[i] = sin(b) * 3.5f; }
            streak(m, n, 0.14f, DEEP, PALE, left * g * 0.8f);
        }
        if (t < 16) { disc(m, 0, 0.1f, 0, 0, 1, 0, 0.8f, 1 + 2.6f * ease(t / 16), 0, 0, 5, 0.3f, spin * 4, 0.8f * (1 - t / 16), 3, 40); spray(m, 0, 0.3f, 0, 0.8f, 2.4f, 2.2f, t / 16, 24, 6, 0.08f); }
    }

    // ------------------------------------------------------------------ Maelstrom Core: a dark heart that winds the ground up into itself, then caves in and bursts
    private static void core(MagicMesh m, float t, float dur, float r) {
        float g = ease(t / 16), cave = smooth((t - dur + 26) / 14), boom = clamp((t - dur + 12) / 12), R = r * g * (1 - 0.82f * cave), y = 2.4f, spin = t * 0.06f;
        float pulse = 1 + 0.07f * sin(t * 0.45f), size = 1.7f * g * (1 - 0.6f * cave) * pulse;
        if (boom <= 0) {
            disc(m, 0, 0.04f, 0, 0, 1, 0, 0.3f, Math.min(4.6f * g, R), 0, 0.6f, 5, 0.34f, spin * 2, 0.92f, 5, 40);          // where it cuts
            funnel(m, 0, 0.05f, 0, 0, 1, 0, (y - 0.5f) * g * (1 - 0.5f * cave), 2.6f * g, 0.55f, 0.45f, 4, 1.4f, -spin * 4, 0.3f, 0.02f, 0.9f, 8, 28);       // the water it drinks up from under
            for (int k = 0; k < 5; k++) {                                                                              // five arms from the rim, rising into the core
                int n = 24;
                for (int i = 0; i < n; i++) {
                    float f = i / (n - 1f), q = R * (1 - f) * (1 - 0.25f * f) + 0.35f, a = k * TAU / 5 + f * 3.4f + spin + 0.8f * cave * f;
                    X[i] = cos(a) * q; Y[i] = 0.18f + (y - 0.3f) * (float) Math.pow(f, 3.2f); Z[i] = sin(a) * q; W[i] = (0.12f + 0.6f * f) * sin(PI * Math.min(1, 0.04f + 0.9f * f + 0.03f)) * g;
                }
                rope(m, n, 1, false);
            }
            for (int k = 0; k < 10; k++) {                                                                             // thin currents between them, hurrying in
                float f = frac(t * 0.03f + rnd(k, 2)), a0 = k * TAU / 10 + 0.3f;
                int n = 12;
                for (int i = 0; i < n; i++) { float ff = clamp(f - 0.2f + 0.2f * i / (n - 1f)), q = R * (1.0f - ff) + 0.4f, a = a0 + ff * 3.4f + spin; X[i] = cos(a) * q; Y[i] = 0.3f + 1.4f * ff * ff * ff; Z[i] = sin(a) * q; }
                streak(m, n, 0.2f, DEEP, FOAM, sin(PI * f) * g);
            }
            for (int i = 0, n = m.some(12, 8); i < n; i++) {
                float f = frac(t * 0.014f + i / 12f), q = R * (1 - f) + 0.5f, a = i * 2.39996f + f * 4.5f + spin;
                block(m, i, cos(a) * q, 0.45f + (y - 0.4f) * f * f * f, sin(a) * q, 0.36f * g * smooth(f * 10) * (1 - 0.75f * f * f), t * 0.13f + i * 1.7f);
            }
            m.orb(SOFT, false, 0, y, 0, 1.05f * size, 0, alpha(ABYSS, 1), EVEN, 14);                                   // the heart
            m.orb(SOFT, false, 0, y, 0, 0.62f * size, 0, alpha(ABYSS, 1), EVEN, 12);
            disc(m, 0, y, 0, 0.12f, 1, 0.05f, 0.5f * size, 1.9f * size, 0.45f, 0, 4, 0.34f, spin * 4, 0.95f, 4, 36);        // three spiral shells turning round it
            disc(m, 0, y, 0, 1, 0.25f, 0.35f, 0.6f * size, 1.45f * size, 0.3f, 0, 3, 0.4f, -spin * 5, 0.8f, 3, 30);
            arc(m, 0, y, 0, 0.3f, 0.5f, -1, 1.55f * size, t * 0.3f, 4.5f, 0.14f, 1, 20);
            arc(m, 0, y, 0, -1, 0.6f, 0.2f, 1.75f * size, -t * 0.24f, 3.8f, 0.12f, 1, 20);
            m.sprite(SOFT, true, 0, y, 0, 0.45f * size, 0, alpha(PALE, 1));
            m.sprite(SPARK, true, 0, y, 0, 1.3f * size, spin, alpha(FOAM, 0.9f));
        } else {
            float left = 1 - smooth((boom - 0.55f) / 0.45f), o = ease(boom);
            disc(m, 0, 0.1f, 0, 0, 1, 0, 1.0f * o * 4.5f * 0.5f, 0.8f + 4.2f * o, 0, 1.0f * (1 - boom), 6, 0.3f, spin * 3, left, 5, 60);
            funnel(m, 0, 0.1f, 0, 0, 1, 0, 6.0f * o, 0.5f + 0.5f * boom, 0.6f + 2.2f * o, 2.4f, 4, 1.2f, spin * 4, 0.25f, 0.02f, left, 12, 36);
            splash(m, 0, 0.05f, 0, 4.5f, 3.2f, boom, 10, left);
            spray(m, 0, y, 0, 0.5f, 5.0f, 3.0f, boom, 40, 3, 0.14f);
            m.sprite(SOFT, true, 0, y, 0, 3.5f * (1 - boom) + 0.2f, 0, alpha(PALE, 1 - boom));
        }
    }

    // ------------------------------------------------------------------ Centrifuge: you spin and everything is slung off you
    private static void centrifuge(MagicMesh m, float t, float dur, float r) {
        float out = ease(t / (dur * 0.6f)), left = 1 - smooth((t - 0.6f * dur) / (0.4f * dur)), R = r * (0.4f + 0.6f * out), spin = t * 0.19f;
        disc(m, 0, 0.35f, 0, 0, 1, 0, 0.75f, R, -0.2f, 0, 6, -0.16f, spin, left * 0.9f, 8, 60);
        for (int k = 0; k < 6; k++) {                                                                                  // arms that trail behind the turn and whip outward
            int n = 16; float a0 = k * TAU / 6 + spin * TAU / 6 * 1.6f;
            for (int i = 0; i < n; i++) {
                float f = i / (n - 1f), q = 0.7f + (R * 1.12f - 0.7f) * f, a = a0 - 1.7f * f * f;
                X[i] = cos(a) * q; Y[i] = 0.4f + 0.3f * f * f; Z[i] = sin(a) * q; W[i] = (0.05f + 0.13f * f) * (i == n - 1 ? 0.3f : 1);
            }
            rope(m, n, left, true);
            FlowWet.glob(m, X[n - 1] + cos(a0 - 1.7f) * 1.2f * out, Y[n - 1], Z[n - 1] + sin(a0 - 1.7f) * 1.2f * out, cos(a0 - 1.7f), 0, sin(a0 - 1.7f), 0.19f * left, 1.4f, t, k, 8, left);
        }
        for (int i = 0, n = m.some(12, 6); i < n; i++) {
            float a = i * 2.39996f - 1.2f * out, q = 0.8f + (r * 1.45f - 0.8f) * ease(t / dur) * (0.7f + 0.4f * rnd(i, 3));
            block(m, i, cos(a) * q, 0.45f + 0.6f * sin(PI * clamp(t / dur)) * rnd(i, 5), sin(a) * q, 0.13f * left, t * 0.5f + i);
        }
        float wave = t / dur;
        disc(m, 0, 0.06f, 0, 0, 1, 0, r * 0.75f * ease(wave), 0.6f + r * 1.15f * ease(wave), 0, 0.7f * (1 - wave), 8, 0.2f, spin, (1 - wave) * 0.9f, 3, 56);
        spray(m, 0, 0.7f, 0, r * 0.7f, r * 0.8f, 1.0f, t / dur, 30, 8, 0.09f);
    }

    // ------------------------------------------------------------------ Undertow: six breakers that run inward and close round you
    private static void undertow(MagicMesh m, float t, float dur, float r) {
        float in = t / (dur * 0.75f), k = smooth(in), R = r + (1.25f - r) * k * k, left = smooth(t / 2.5f) * (1 - smooth((t - 0.72f * dur) / (0.28f * dur))), swirl = k * 1.5f;
        float high = (2.1f - 1.05f * k) * ease(t / 4);
        disc(m, 0, 0.04f, 0, 0, 1, 0, 0.8f, r, 0, 0, 6, 0.3f, t * 0.09f, left * 0.66f, 5, 60);
        for (int w = 0; w < 6; w++) {
            float a0 = w * TAU / 6 + swirl;
            int n = m.some(14, 8);
            for (int i = 0; i <= n; i++) {                                                                             // the breaker: a wall that leans in and curls over
                float f = i / (float) n, a = a0 + (f - 0.5f) * 0.82f, h = high * (float) Math.pow(Math.max(0, sin(PI * (0.06f + 0.88f * f))), 0.6f) * (0.93f + 0.07f * sin(i * 1.1f - t * 0.8f + w)), c = cos(a), s = sin(a), q = R + 0.35f * (f - 0.5f);
                m.node(c * (q + 0.55f), 0.02f, s * (q + 0.55f), 0.5f, 0.5f, alpha(DEEP, left * 0.6f));
                m.node(c * (q + 0.16f), h * 0.6f, s * (q + 0.16f), 0.5f, 0.5f, alpha(i % 3 == 0 ? TEAL : i % 3 == 1 ? BODY : DEEP, left * 0.95f));
                m.node(c * (q - 0.1f), h, s * (q - 0.1f), 0.5f, 0.5f, alpha(TEAL, left));
                m.node(c * (q - 0.48f), h * 0.93f, s * (q - 0.48f), 0.5f, 0.5f, alpha(FOAM, left));
                m.node(c * (q - 0.62f), h * 0.6f, s * (q - 0.62f), 0.5f, 0.5f, alpha(FOAM, left * 0.55f));
            }
            m.net(SOFT, false, 5);
            for (int i = 0; i <= n; i++) {
                float f = i / (float) n, a = a0 + (f - 0.5f) * 0.82f, h = high * (float) Math.pow(Math.max(0, sin(PI * (0.06f + 0.88f * f))), 0.6f), q = R + 0.35f * (f - 0.5f) - 0.3f;
                CX[i] = cos(a) * q; CY[i] = h * 0.9f; CZ[i] = sin(a) * q; TX[i] = -cos(a) * 0.2f * h; TY[i] = 0.4f * h; TZ[i] = -sin(a) * 0.2f * h;
            }
            crest(m, n + 1, left, t * 0.04f + w);
            for (int i = 1; i < n; i += 2) {
                float f = i / (float) n, a = a0 + (f - 0.5f) * 0.82f, h = high * (float) Math.pow(Math.max(0, sin(PI * (0.06f + 0.88f * f))), 0.6f), q = R - 0.45f - 0.2f * frac(t * 0.13f + i * 0.31f);
                m.sprite(SOFT, false, cos(a) * q, h * (0.85f - 0.3f * frac(t * 0.13f + i * 0.31f)), sin(a) * q, 0.17f, 0, alpha(FOAM, left));
            }
            int j = 14;
            for (int i = 0; i < j; i++) {                                                                              // the current drawn in behind it
                float f = i / (j - 1f), a = a0 + 0.15f - 0.8f * (1 - f), q = R + 0.5f + (r + 1.2f - R) * (1 - f);
                X[i] = cos(a) * q; Y[i] = 0.12f + 0.25f * f; Z[i] = sin(a) * q;
            }
            streak(m, j, 0.3f, DEEP, PALE, left);
            block(m, w, cos(a0 + 0.5f) * (R + 0.5f), 0.35f + 0.2f * sin(t * 0.6f + w), sin(a0 + 0.5f) * (R + 0.5f), 0.24f * left, t * 0.3f + w);
            spray(m, cos(a0) * R, high * 0.8f, sin(a0) * R, 0, 0.7f, 0.8f, clamp((t - 3) / (dur - 6)), 6, w * 3, 0.07f);
        }
    }

    // ------------------------------------------------------------------ Maelstrom Ring: a river of water that circles you with its teeth turned inward
    private static void ring(MagicMesh m, float t, float dur, float r) {
        float g = ease(t / 10), left = 1 - smooth((t - dur + 10) / 10), R = r * 0.84f * (0.4f + 0.6f * g), flow = t * 0.11f;
        int cols = m.some(60, 30);
        float back = (float) Math.atan2(-m.eye(2), -m.eye(0));
        for (int half = 0; half < 2; half++) {                                                                         // the body of the river, far half first
            float from = half == 0 ? back - PI / 2 : back + PI / 2;
            for (int i = 0, n = cols / 2; i <= n; i++) {
                float a = from + PI * i / n, c = cos(a), s = sin(a), swell = 1 + 0.22f * sin(a * 7 - flow * 6);
                for (int j = 0; j <= 7; j++) {
                    float b = PI * j / 7, q = R + cos(b) * 0.65f, y = 0.05f + sin(b) * 0.48f * swell * g, ph = frac(a * 6 / TAU - flow + j * 0.09f);
                    int col = blend(blend(arm(ph), ABYSS, 0.5f), arm(ph), clamp(0.35f + 0.65f * sin(b) - 0.25f * cos(b)));
                    if (j == 3) col = blend(col, FOAM, 0.6f * smooth(sin(a * 7 - flow * 6)));
                    m.node(c * q, y, s * q, 0.5f, 0.5f, alpha(col, left * (j == 0 || j == 7 ? 0.45f : 0.96f)));
                }
            }
            m.net(SOFT, false, 8);
        }
        rim(m, 0, 0.42f * g, 0, 0, 1, 0, R + 0.15f, 0.55f * g, 0.25f, left, -flow);
        for (int k = 0; k < 8; k++) {                                                                                  // claws of water that rear up and hook inward
            int n = 12; float a0 = k * TAU / 8 + flow * 0.8f;
            for (int i = 0; i < n; i++) {
                float f = i / (n - 1f), a = a0 + 0.55f * f, q = R - 1.7f * f * f;
                X[i] = cos(a) * q; Y[i] = 0.3f + 0.85f * sin(PI * f * 0.82f) * g; Z[i] = sin(a) * q; W[i] = 0.2f * (1 - f * 0.9f) * g;
            }
            rope(m, n, left, true);
        }
        for (int i = 0, n = m.some(10, 5); i < n; i++) {
            float a = i * TAU / 10 + flow * 1.7f;
            block(m, i, cos(a) * (R + 0.25f), 0.75f + 0.2f * sin(t * 0.25f + i * 2), sin(a) * (R + 0.25f), 0.24f * g * left, t * 0.12f + i);
        }
        float pulse = frac(t / 10);                                                                                    // every pulse: a white ring that shuts on the middle
        disc(m, 0, 0.05f, 0, 0, 1, 0, Math.max(0.7f, R * (1 - 0.85f * pulse) - 0.6f), Math.max(1.3f, R * (1 - 0.85f * pulse)), 0, 0.2f, 6, 0.3f, flow * 2, left * g * 0.75f * (1 - pulse * pulse), 3, 48);
    }
}
