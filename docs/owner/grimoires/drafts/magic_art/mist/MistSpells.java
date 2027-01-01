package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Mist Magic, spell by spell: white fog with shaded blue edges, drops of pressed water, steam, doubles and a shape half seen. */
final class MistSpells extends MagicArt {
    private static final String[] PAGES = {"mist_veil", "mist_step", "mist_prison", "steam_ball", "mist_doubles", "mist_bullets", "concealing_fog", "dew_needles",
        "rolling_fog", "chilling_haze", "vapor_lance", "morning_mist", "mist_ambush", "mist_cloak", "sea_of_fog"};
    private static final int INK = 0xFF4E6A9C, LOW = 0xFF8499C0, MID = 0xFFC3D1E8, WHITE = 0xFFFBFDFF, DEEP = 0xFF2F63A8, WATER = 0xFFA9DCFF;
    private static final float TAU = 6.2831853f, PI = 3.1415927f;
    private static final int KIT = NAMES.length - 1;
    private static final PaintFigure DOUBLE = new PaintFigure("mist_double", KIT), WHALE = new PaintFigure("mist_whale", KIT);
    private static final float[] G = new float[10], PX = new float[40], PY = new float[40], PZ = new float[40], PW = new float[40], PA = new float[40];

    @Override String[] pages() { return PAGES; }

    // ------------------------------------------------------------------ pieces
    /** A billow of fog: half a ball turned to the eye with a white crown, a blue belly and a soft shaded rim, so it reads against a bright sky. 30 faces. */
    private static void billowf(MagicMesh m, float x, float y, float z, float r, float thick, int seed, float t, int dark, int light, int edge) {
        if (r < 0.02f) return;
        float d = len3(m.eye(0) - x, m.eye(1) - y, m.eye(2) - z);
        thick *= smooth((d - 1.1f * r) / (0.6f * r + 0.3f)) * smooth((d - 0.8f) / 2.2f);
        if (thick < 0.03f) return;
        m.facing(x, y, z, G);
        for (int row = 0; row < 4; row++) for (int k = 0; k <= 10; k++) {
            float a = k % 10 * TAU / 10 + seed, q = row == 0 ? 0 : row == 1 ? 0.55f : row == 2 ? 0.84f : 1.18f;
            float wob = 1 + 0.11f * sin(a * 3 + seed * 1.7f + t * 0.11f) + 0.11f * sin(a * 5 - seed - t * 0.07f) * (row < 2 ? 0.5f : 1), c = cos(a) * q * wob, s = sin(a) * q * wob, o = row == 0 ? 0.55f : row == 1 ? 0.40f : 0.1f;
            float up = G[4] * c + G[7] * s;
            int col = row >= 2 ? blend(edge, light, clamp(0.34f + 0.7f * up)) : blend(dark, light, clamp(0.66f + 0.55f * up - 0.12f * row));
            m.node(x + (G[3] * c + G[6] * s + G[0] * o * 0.5f) * r, Math.max(FlowSoft.floor, y + (up + G[1] * o * 0.5f) * r), z + (G[5] * c + G[8] * s + G[2] * o * 0.5f) * r, 0.5f, 0.5f,
                    alpha(col, row == 3 ? 0 : row == 2 ? thick * 0.56f : thick));
        }
        m.net(SOFT, false, 11);
    }

    private static void fog(MagicMesh m, float x, float y, float z, float r, float thick, int seed, float t) { billowf(m, x, y, z, r, thick, seed, t, LOW, WHITE, 0xFF6585BA); }

    /** A soft band through the first n of PX.. with a dark hem round a white middle. */
    private static void band(MagicMesh m, int n, int edge, int core, float left) {
        if (left < 0.03f) return;
        for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i < n; i++) m.point(PX[i], PY[i], PZ[i], PW[i] * (pass == 0 ? 1.45f : 0.75f), alpha(pass == 0 ? edge : core, left * PA[i]));
            m.ribbon(SOFT, false, 0, 0.5f);
        }
    }

    /** A drop of pressed water, facing along d (length 1), firm and faceted: 24 faces. */
    private static void drop(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float tail, float r, int dark, int light) {
        if (r < 0.012f) return;
        m.lamp(0.3f, 0.85f, 0.4f, 0.12f, dark);
        m.ring(-tail, 0.004f, light); m.ring(-tail * 0.45f, r * 0.55f, light); m.ring(0, r, light); m.ring(r * 0.75f, r * 0.72f, light); m.ring(r * 1.3f, 0.004f, light);
        m.turned(MOON, false, x, y, z, dx, dy, dz, 6, 0.01f, 0.01f, 0.45f, 0.45f, 0, LAMP);
    }

    /** A bead of water: a dark-rimmed dot, two faces. */
    private static void bead(MagicMesh m, float x, float y, float z, float r, float left) {
        if (left < 0.05f) return;
        m.sprite(SOFT, false, x, y, z, r * 1.7f, 0, alpha(DEEP, 0.9f * left));
        m.sprite(SOFT, false, x, y + r * 0.18f, z, r, 0, alpha(0xFFEAF7FF, left));
    }

    /** Water thrown from a point: drops that fly out and fall. */
    private static void splash(MagicMesh m, float x, float y, float z, float reach, float e, int many, float size) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, n = m.some(many, many / 3); i < n; i++) {
            float v = 0.55f + 0.55f * rnd(i, 5), q = reach * v * ease(e), dx = way(i, n, 0), dy = Math.abs(way(i, n, 1)) * 0.9f + 0.1f, dz = way(i, n, 2);
            float vy = dy - 1.6f * e, l = Math.max(0.01f, len3(dx, vy, dz));
            drop(m, x + dx * q, y + dy * q - reach * 0.8f * e * e, z + dz * q, dx / l, vy / l, dz / l, size * 3.2f * (1 - e * 0.5f), size * (1 - smooth((e - 0.6f) / 0.4f)), DEEP, WATER);
        }
    }

    /** A ring of pressure standing across x. */
    private static void airRing(MagicMesh m, float x, float y, float z, float r, float bar, float left) {
        if (left < 0.04f || r < 0.05f) return;
        for (int i = 0; i < 21; i++) { float a = i % 20 * TAU / 20; PX[i] = x; PY[i] = y + sin(a) * r; PZ[i] = z + cos(a) * r; PW[i] = bar; PA[i] = 1; }
        band(m, 21, 0xFF6E8FC8, WHITE, left);
    }

    private static float len3(float x, float y, float z) { return (float) Math.sqrt(x * x + y * y + z * z); }

    // ------------------------------------------------------------------ dispatch
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        switch (spell) {
            case 1 -> step(m, t, dur, len, p);
            case 3 -> steam(m, t, dur, len, p);
            case 5 -> bullets(m, t, dur, len, p);
            case 7 -> needles(m, t, dur, len, p);
            case 8 -> rolling(m, t, dur, len, p);
            case 10 -> lance(m, t, dur, len, p);
            case 12 -> ambush(m, t, dur, len, p);
            default -> { return false; }
        }
        return true;
    }

    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        switch (spell) {
            case 0 -> veil(m, t, dur, r);
            case 4 -> doubles(m, t, dur, r);
            case 6 -> concealing(m, t, dur, r);
            case 9 -> haze(m, t, dur, r);
            case 11 -> morning(m, t, dur, r);
            case 13 -> cloak(m, t, dur, r);
            case 14 -> sea(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }

    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        FlowSoft.floor = -1;
        switch (spell) {
            case 2 -> prison(m, t, dur, p);
            case 3 -> steamBurst(m, 0, 0, 0, t, dur, p);
            case 5 -> bulletHit(m, t, dur, p);
            case 7 -> dewHit(m, t, dur, p);
            default -> { return false; }
        }
        return true;
    }

    // ------------------------------------------------------------------ the spells
    /** Mist Veil: a veil of gauze bursts open over the head like a canopy and sweeps down and out to the edge, its hem rolling into fog. */
    private static void veil(MagicMesh m, float t, float dur, float r) {
        float open = ease(t / 11f), left = 1 - smooth((t - dur + 12) / 11f), lift = 1.4f * smooth((t - dur + 14) / 13f), top = 2.7f;
        int gores = 8, steps = m.some(9, 5);
        for (int g = 0; g < gores; g++) {
            float a0 = g * TAU / gores + 0.2f + t * 0.012f;
            for (int i = 0; i <= steps; i++) {
                float f = i / (float) steps * open, q = r * (0.34f + 0.66f * sin(f * PI / 2)), y = 0.05f + top * cos(f * PI / 2) * (1 - 0.15f * sin(f * PI)) + lift * f;
                float wave = 0.09f * sin(f * 9 - t * 0.4f + g);
                for (int k = 0; k < 4; k++) {
                    float u = k / 3f, a = a0 + (u - 0.5f) * TAU / gores * (0.30f + 0.52f * f) + wave;
                    float fold = k == 1 ? 0.12f : k == 2 ? -0.06f : 0;
                    float near = 0.12f + 0.88f * smooth((len3(m.eye(0) - cos(a) * q, m.eye(1) - y, m.eye(2) - sin(a) * q) - 2) / 3);
                    m.node(cos(a) * (q + fold), y + fold, sin(a) * (q + fold), 0.5f, 0.5f, alpha(k == 0 || k == 3 ? 0xFF6F8CC0 : k == 1 ? WHITE : MID, left * near * (k == 0 || k == 3 ? 0.68f : 0.44f) * smooth(i * 0.7f + 0.2f)));
                }
            }
            m.net(SOFT, false, 4);
            for (int e = -1; e <= 1; e += 2) {                                     // the two hems of the gore
                for (int i = 0; i <= steps; i++) {
                    float f = i / (float) steps * open, q = r * (0.34f + 0.66f * sin(f * PI / 2)), a = a0 + e * 0.5f * TAU / gores * (0.30f + 0.52f * f) + 0.09f * sin(f * 9 - t * 0.4f + g);
                    PX[i] = cos(a) * q; PY[i] = 0.05f + top * cos(f * PI / 2) * (1 - 0.15f * sin(f * PI)) + lift * f; PZ[i] = sin(a) * q; PW[i] = 0.05f; PA[i] = smooth(i * 0.8f) * (0.1f + 0.9f * smooth((len3(m.eye(0) - PX[i], m.eye(1) - PY[i], m.eye(2) - PZ[i]) - 2) / 3));
                }
                band(m, steps + 1, INK, WHITE, left);
            }
        }
        float edge = r * (0.34f + 0.66f * sin(open * PI / 2));
        for (int i = 0, n = m.some(22, 11); i < n; i++) {                                // the hem lands and rolls
            float a = i * TAU / n + t * 0.014f, q = edge * (0.98f + 0.08f * rnd(i, 2));
            fog(m, cos(a) * q, 0.3f + 0.15f * rnd(i, 3) + lift * 0.6f, sin(a) * q, (0.42f + 0.22f * rnd(i, 4)) * smooth((t - 5) / 6f), left, i, t);
        }
        if (t < 14) ripple(m, 0, 0.08f, 0, 0, 1, 0, r * 1.15f, t / 14f, WHITE);
    }

    /** Mist Step: you unravel into a tall corkscrew, skate low along the ground on a wake that curls to both sides, and wind out of it again. */
    private static void step(MagicMesh m, float t, float dur, float len, float p) {
        float go = ease(t / (dur * 0.42f)), left = 1 - smooth((t - dur * 0.65f) / (dur * 0.35f)), head = len * go, ground = -0.98f;
        for (int end = 0; end < 2; end++) {                                             // the two corkscrews
            float x = end == 0 ? 0 : len, born = end == 0 ? 0 : dur * 0.3f, e = clamp((t - born) / (dur * 0.6f)); if (e <= 0 || e >= 1) continue;
            float high = end == 0 ? 2.9f * ease(e * 2) : 2.6f * (1 - smooth(e) * 0.7f), wide = end == 0 ? 0.9f + 1.0f * ease(e) : 1.9f * (1 - ease(e)) + 0.8f;
            for (int k = 0; k < 2; k++) {
                for (int i = 0; i < 16; i++) { float f = i / 15f, a = k * PI + f * 7 + (end == 0 ? t * 0.55f : -t * 0.55f), q = wide * (0.55f + 0.45f * sin(PI * f)); PX[i] = x + cos(a) * q; PY[i] = ground + 0.1f + f * high; PZ[i] = sin(a) * q; PW[i] = 0.27f * sin(PI * (0.08f + 0.85f * f)); PA[i] = 1; }
                band(m, 16, INK, WHITE, 1 - smooth((e - 0.55f) / 0.45f));
            }
            for (int i = 0; i < 5; i++) { float a = i * 2.4f, q = 0.5f + 0.7f * e; fog(m, x + cos(a) * q, ground + 0.3f + 0.25f * (i % 3) * e, sin(a) * q, 0.45f * (0.7f + e), 0.9f * (1 - e), i + end * 7, t); }
        }
        float back = Math.min(head, 6);
        for (int e = -1; e <= 1; e += 2) {                                              // the wake
            for (int i = 0; i < 12; i++) { float f = i / 11f, x = head - back * (1 - f), spread = 0.3f + 2.0f * (1 - f); PX[i] = x; PY[i] = ground + 0.12f + 0.45f * sin(f * PI) * (1 - f) + 0.08f * sin(f * 14 - t); PZ[i] = e * spread; PW[i] = 0.16f + 0.34f * sin(PI * clamp(0.08f + 0.86f * f)); PA[i] = smooth(f * 3); }
            band(m, 12, INK, WHITE, left);
        }
        for (int i = 0, n = m.some(14, 7); i < n; i++) {
            float f = (i + 0.5f) / n, x = len * f, a = clamp((t - f * dur * 0.4f) / (dur * 0.55f)); if (a <= 0 || a >= 1) continue;
            fog(m, x, ground + 0.22f + 0.25f * a, (i % 2 * 2 - 1) * (0.35f + 0.9f * a), 0.45f + 0.4f * a, 1 - a * a, i, t);
        }
        for (int i = 1; i <= 3; i++) { float x = len * i / 3.5f, e = (t - dur * 0.14f * i) / (dur * 0.45f); ripple(m, x, ground + 0.06f, 0, 0, 1, 0, 1.2f, e, 0xFF7FA8E0); }
        if (t < dur * 0.45f) { fog(m, head, ground + 0.55f, 0, 0.5f, 1, 3, t); splash(m, head, ground + 0.2f, 0, 1.6f, frac(t / 5f), 8, 0.06f); }
    }

    /** Mist Prison: bars of pressed mist shoot up one after another round the foe, bend shut over its head and are bound by two rings of water. */
    private static void prison(MagicMesh m, float t, float dur, float p) {
        float R = 1.05f * p, top = 1.45f * p, end = smooth((t - dur + 9) / 8f), left = 1 - end; int bars = 10;
        for (int i = 0; i < bars; i++) {
            float g = ease((t - i * 0.45f) / 6f); if (g <= 0.02f || left <= 0.05f) continue;
            float a = i * TAU / bars + 0.15f + 0.02f * t;
            for (int j = 0; j < 8; j++) {
                float f = j / 7f * g, q = R * (f < 0.62f ? 1 + 0.10f * sin(f / 0.62f * PI) : (float) Math.cos((f - 0.62f) / 0.38f * PI / 2) * 0.92f + 0.08f);
                float y = -1 + (top + 1) * (f < 0.62f ? f / 0.62f * 0.78f : 0.78f + 0.22f * sin((f - 0.62f) / 0.38f * PI / 2));
                X[j] = cos(a) * q; Y[j] = y + end * 0.9f; Z[j] = sin(a) * q; W[j] = (0.12f - 0.04f * f) * p * left * (j == 7 ? 0.5f : 1);
            }
            stem(m, 8, 5, 0xFF5D7CB4, 0xFFF6FBFF, WHITE, 0, t);
        }
        float shut = smooth((t - 6) / 4f);
        if (shut > 0) {
            hoop(m, 0, -0.45f + end, 0, 0, 1, 0, R * 1.14f, 0.07f * p * left, 0.085f * p * left, t * 0.06f, 22, DEEP, WATER, shut);
            hoop(m, 0, -1 + (top + 1) * 0.66f + end, 0, 0, 1, 0, R * 1.14f, 0.07f * p * left, 0.085f * p * left, -t * 0.06f, 22, DEEP, WATER, shut);
            drop(m, 0, top + 0.12f * p + end, 0, 0, -1, 0, 0.55f * p, 0.24f * p * shut * left, DEEP, WATER);
        }
        ripple(m, 0, -0.95f, 0, 0, 1, 0, R * 2.2f, (t - 6) / 12f, WHITE);
        for (int i = 0, n = m.some(12, 6); i < n; i++) {                                  // the floor of fog, and what drifts off at the end
            float a = i * TAU / n - t * 0.03f, q = R * (1.05f + 0.2f * rnd(i, 2) + 0.6f * end);
            fog(m, cos(a) * q, -0.78f + end * (0.6f + rnd(i, 3)), sin(a) * q, 0.34f * p * (0.8f + 0.5f * rnd(i, 4)) * smooth(t / 5f), 0.95f * (1 - smooth((t - dur + 5) / 5f)), i, t);
        }
        for (int k = 0; k < 2; k++) {                                                      // two wisps that wind up round the one inside
            for (int i = 0; i < 14; i++) { float f = i / 13f, a = k * PI + f * 5 - t * 0.22f, q = R * 0.62f; PX[i] = cos(a) * q; PY[i] = -0.9f + f * 2.0f * p; PZ[i] = sin(a) * q; PW[i] = 0.09f * p * sin(PI * (0.1f + 0.8f * f)); PA[i] = sin(PI * f); }
            band(m, 14, LOW, WHITE, left * smooth((t - 5) / 6f) * 0.8f);
        }
    }

    /** A burst of scalding steam at x, y, z: a mushroom of hard cloud heaps, a ring, a plume and spray. */
    private static void steamBurst(MagicMesh m, float x, float y, float z, float t, float dur, float p) {
        float e = clamp(t / Math.max(1, dur)), grow = ease(e * 2.6f), left = 1 - smooth((e - 0.5f) / 0.5f), R = 2.3f * p;
        if (e < 0.4f) m.light(x, y, z, R * (0.6f + e), 0xFFFFE2B8, 0.8f * (1 - e / 0.4f));
        for (int i = 0, n = m.some(16, 8); i < n; i++) {
            float q = R * 0.75f * grow * (0.6f + 0.45f * rnd(i, 1)), dx = way(i, n, 0), dy = way(i, n, 1) * 0.6f + 0.15f, dz = way(i, n, 2);
            billowf(m, x + dx * q, y + dy * q + 0.9f * e * p, z + dz * q, R * (0.26f + 0.16f * rnd(i, 2)) * (0.45f + 0.55f * grow) * (1 + 0.35f * e), left, i, t, LOW, WHITE, 0xFF56698F);
        }
        for (int i = 0; i < 5; i++) { float f = i / 4f; billowf(m, x + 0.15f * sin(i * 2 + t * 0.2f), y + (0.3f + 2.3f * f * grow + 0.8f * e) * p, z, (0.35f + 0.4f * f) * p * grow, left * 0.95f, i + 20, t, MID, WHITE, LOW); }
        ripple(m, x, y - 0.2f, z, 0, 1, 0, R * 1.35f, e * 1.8f, WHITE);
        splash(m, x, y, z, R * 1.2f, e * 1.3f, 18, 0.09f * p);
    }

    /** Steam Ball: a boiling ball of steam with a hot heart rides on a corkscrew of vapour, shedding rings, and bursts into a cloud. */
    private static void steam(MagicMesh m, float t, float dur, float len, float p) {
        float speed = 1.4f, x = Math.min(len, 0.6f + speed * t), hitAt = Math.max(0, len - 0.6f) / speed, s = 1.2f * p;
        if (t >= hitAt) { float left = Math.max(6, dur - hitAt); steamBurst(m, len - 0.4f, 0, 0, t - hitAt, left, 1.25f * p); }
        else {
            float grow = 0.45f + 0.55f * smooth(t / 3f), side = 1.5f * p * (1 - smooth(x / 12f)), y = -0.3f * p * (1 - smooth(x / 12f));
            m.light(x, y, side, s * 1.7f * grow, 0xFFFFC890, 0.45f);
            for (int i = 0, n = m.some(9, 5); i < n; i++) {                               // the ball: heaps that boil round each other
                float a = i * 2.4f + t * 0.5f, b = way(i, n, 1);
                billowf(m, x + 0.55f * s * b * cos(t * 0.3f) , y + 0.55f * s * sin(a) * (1 - Math.abs(b) * 0.4f), side + 0.55f * s * cos(a) * (1 - Math.abs(b) * 0.4f), s * (0.55f + 0.2f * rnd(i, 3)) * grow, 1, i, t * 2, LOW, WHITE, 0xFF52668C);
            }
            drop(m, x + s * 0.2f, y, side, 1, 0, 0, s * 1.3f, s * 0.55f * grow, 0xFFD0763C, 0xFFFFEBC8);
            if (x > 2.5f) airRing(m, x, y, side, 1.75f * p * grow, 0.1f * p, 0.9f);
        }
        float tailEnd = Math.min(x, len), back = Math.min(tailEnd, 9);
        float fade = 1 - smooth((t - hitAt) / 7f);
        for (int k = 0; k < 2 && back > 0.5f; k++) {                                      // the two threads of vapour that wind behind it
            for (int i = 0; i < 18; i++) { float f = i / 17f, xx = tailEnd - back * (1 - f), a = k * PI + xx * 1.5f - t * 0.6f, q = s * (0.5f + 0.9f * (1 - f)); PX[i] = xx; PY[i] = sin(a) * q; PZ[i] = cos(a) * q + 0.55f * p * (1 - smooth(xx / 7f)) * f; PW[i] = s * (0.10f + 0.20f * f); PA[i] = smooth(f * 2.2f); }
            band(m, 18, LOW, WHITE, fade);
        }
        for (int e = -1; e <= 1; e += 2) for (int i = 0; i < 4 && t < hitAt + 3; i++) {   // two wings of boiling cloud thrown back and out from it
            float f = (i + 1) / 4f, xx = Math.max(1.2f, x - 2.4f * f), q = s * (0.9f + 1.9f * f) * smooth((t - i * 0.5f) / 3f), up = 0.5f * s * sin(t * 0.8f + i * 1.7f + e) * f - 0.2f * s;
            billowf(m, xx, up, 0.6f * p * (1 - smooth(xx / 12f)) + e * q, s * (0.62f - 0.3f * f), 0.95f, i * 3 + e, t * 2, LOW, WHITE, 0xFF52668C);
        }
        for (int e = -1; e <= 1 && back > 0.5f; e += 2) {                                // and the jets that feed them
            for (int i = 0; i < 14; i++) { float f = i / 13f, xx = Math.max(0.8f, tailEnd - Math.min(tailEnd, 7) * (1 - f)); PX[i] = xx; PY[i] = 0.25f * p * sin(f * 8 - t) * (1 - f); PZ[i] = e * (0.4f * p + 2.1f * p * (1 - f) * (1 - f) * smooth(tailEnd / 5)); PW[i] = s * (0.14f + 0.28f * sin(PI * clamp(f * 0.85f + 0.1f))); PA[i] = smooth(f * 2); }
            band(m, 14, INK, WHITE, fade * 0.9f);
        }
        for (int i = 0, n = m.some(10, 5); i < n; i++) {                                  // the steam it leaves
            float f = (i + 0.5f) / n, xx = 1.5f + (len - 1.5f) * f, age = (t - xx / speed) / 11f; if (age <= 0 || age >= 1) continue;
            billowf(m, xx, 0.5f * age * p + 0.25f * (rnd(i, 4) - 0.5f), 0.7f * (rnd(i, 5) - 0.5f) * p, s * (0.45f + 0.75f * age), 0.85f * (1 - age), i + 11, t, MID, WHITE, LOW);
        }
        for (int i = 0; i < 3; i++) {                                                    // it coughs rings of steam as it goes
            float xx = 1.6f + i * 5f; if (xx > len - 1) break; float age = (t - xx / speed) / 11f; if (age <= 0 || age >= 1) continue;
            for (int k = 0; k < 7; k++) { float a = k * TAU / 7 + i + age, q = p * (0.9f + 1.7f * ease(age)); billowf(m, xx, sin(a) * q * 0.8f, cos(a) * q, p * (0.3f + 0.25f * age), 1 - age * age, i * 7 + k, t, LOW, WHITE, 0xFF52668C); }
        }
    }

    /** Mist Doubles: four copies of you, built of fog, break from the spot and run four ways while the real one is gone. */
    private static void doubles(MagicMesh m, float t, float dur, float r) {
        float out = ease(t / (dur * 0.55f)), gone = smooth((t - dur + 11) / 10f), size = 1.95f / 32;
        for (int i = 0; i < 4; i++) {
            float a = i == 0 ? 0.62f : i == 1 ? -0.62f : i == 2 ? 2.25f : -2.25f, q = 0.25f + (r * 0.88f - 0.25f) * out, x = cos(a) * q, z = sin(a) * q;
            float run = sin(t * 0.85f + i * 1.7f) * 0.8f * (1 - 0.7f * smooth((t - dur * 0.5f) / 6f));
            PaintFigure.rest(); PaintFigure.bend(2, run, 0, 0); PaintFigure.bend(3, -run, 0, 0); PaintFigure.bend(4, -run, 0, 0); PaintFigure.bend(5, run, 0, 0); PaintFigure.bend(1, 0, 0.25f * sin(t * 0.13f + i), 0);
            float high = 2.2f * (1 - gone);
            if (t > 1.5f && high > 0.1f) DOUBLE.draw(m, x, 0.02f, z, size * (0.75f + 0.25f * smooth(t / 6f)), PI / 2 - a, run * 0.04f, -99, high, 0.3f, 0xFFD2DCF0);
            for (int k = 0; k < 4; k++) {                                                // fog boils at its feet and trails back to where you stood
                float f = k / 4f, qq = q * (1 - 0.6f * f);
                fog(m, cos(a) * qq + 0.12f * sin(k * 3 + t * 0.2f), 0.22f + 0.08f * sin(t * 0.25f + k + i), sin(a) * qq, 0.44f - 0.23f * f, (1 - f * 0.55f) * (1 - smooth((t - dur + 6) / 6f)), i * 5 + k, t);
            }
            if (gone > 0) for (int k = 0; k < 3; k++) fog(m, x + 0.3f * sin(k * 2.1f + i), high * 0.8f + 0.25f * k * gone, z + 0.3f * cos(k * 2.6f), 0.42f * (1 - 0.4f * gone), 1 - smooth((gone - 0.6f) / 0.4f), k + i, t);
        }
        float e = t / (dur * 0.5f);
        if (e < 1) {                                                                      // the pillar of mist where you were
            for (int k = 0; k < 3; k++) {
                for (int i = 0; i < 14; i++) { float f = i / 13f, a = k * TAU / 3 + f * 5 + t * 0.4f, q = 0.55f + 0.6f * e; PX[i] = cos(a) * q; PY[i] = f * 2.6f * ease(e * 2); PZ[i] = sin(a) * q; PW[i] = 0.13f * sin(PI * (0.1f + 0.8f * f)); PA[i] = 1; }
                band(m, 14, INK, WHITE, 1 - smooth((e - 0.5f) / 0.5f));
            }
            ripple(m, 0, 0.06f, 0, 0, 1, 0, r, e, 0xFF7FA8E0);
        }
    }

    /** Condensed Mist Bullets: mist is sucked into four hard drops of water that corkscrew in on the foe, each on its own white trail. */
    private static void bullets(MagicMesh m, float t, float dur, float len, float p) {
        float wind = 3, arrive = Math.max(wind + 3, dur * 0.84f), f = clamp((t - wind) / (arrive - wind)), go = f * f * 0.45f + f * 0.55f, s = 0.27f * p;
        for (int i = 0; i < 4; i++) {
            float a0 = i * PI / 2 + PI / 4, R = 1.45f * p * Math.min(1, 0.5f + len / 16f);
            if (t < wind + 1.5f) {                                                       // condensing
                float c = clamp(t / wind), q = R * (1.25f - 0.25f * c);
                for (int k = 0; k < 3; k++) { float a = a0 + k * 2.1f + t * 0.5f, qq = 0.75f * (1 - c) + 0.1f; fog(m, 0.9f + cos(a) * qq * 0.4f, sin(a0) * q * 0.75f + sin(a) * qq, cos(a0) * q + cos(a) * qq, 0.26f * p * (1 - 0.5f * c), 0.9f, i * 3 + k, t); }
            }
            if (go < 1) {
                for (int k = 0; k < 10; k++) {                                           // its trail, sampled back along the flight
                    float g = Math.max(0, go - 0.38f * (1 - k / 9f)), x = 0.9f + (len - 0.9f) * g, q = R * (1 - g * g) + 0.12f, a = a0 + g * 3.4f;
                    PX[k] = x; PY[k] = sin(a) * q * 0.75f; PZ[k] = cos(a) * q; PW[k] = s * 1.1f * k / 9f; PA[k] = k / 9f;
                }
                if (go > 0) band(m, 10, DEEP, WHITE, 1);
                float x = PX[9], y = PY[9], z = PZ[9], dx = x - PX[8], dy = y - PY[8], dz = z - PZ[8], l = len3(dx, dy, dz); if (l < 0.01f) { dx = 1; dy = dz = 0; l = 1; }
                drop(m, x, y, z, dx / l, dy / l, dz / l, s * 4.2f, s * 1.25f * smooth(t / wind + 0.2f), 0xFF1B4E9C, 0xFFBFE8FF);
                bead(m, x + dx / l * s * 0.3f, y + s * 0.6f, z, s * 0.3f, 1);
                for (int k = 0; k < 3; k++) { float g = Math.max(0, go - 0.13f * (k + 1)); if (g <= 0) continue; float q = R * (1 - g * g) + 0.35f, a = a0 + g * 3.4f + 0.5f; bead(m, 0.9f + (len - 0.9f) * g, sin(a) * q * 0.75f - 0.1f * k, cos(a) * q, s * 0.3f, 0.9f); }
            }
        }
        if (t < wind + 4) airRing(m, 0.9f, 0, 0, 1.5f * p * ease(t / 4f), 0.07f * p, 1 - clamp((t - wind) / 4f));
    }

    /** The bullet strikes: a crown of water leaps up with a hard splash. */
    private static void bulletHit(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), R = 1.75f * p, left = 1 - smooth((e - 0.55f) / 0.45f);
        if (e < 0.35f) m.light(0, 0, 0, R * (0.5f + e * 2), WATER, 0.7f * (1 - e / 0.35f));
        int n = m.some(11, 7);
        for (int i = 0; i < n; i++) {                                                     // the crown: long teeth of water thrown up and out
            float a = i * TAU / n + 0.3f, g = ease(e * 2.4f), up = (1.9f + 0.8f * (i % 2)) * p * sin(PI * clamp(e * 0.95f + 0.05f)), q = R * 0.55f * g + R * 0.25f * e;
            for (int j = 0; j < 7; j++) { float f = j / 6f, qq = R * 0.16f + q * f; PX[j] = cos(a) * qq; PY[j] = -0.85f + up * sin(f * PI * 0.62f); PZ[j] = sin(a) * qq; PW[j] = 0.20f * p * (1 - 0.75f * f); PA[j] = 1; }
            band(m, 7, DEEP, 0xFFD6F1FF, left);
            float l = Math.max(0.01f, len3(PX[6] - PX[5], PY[6] - PY[5], PZ[6] - PZ[5]));
            drop(m, PX[6], PY[6], PZ[6], (PX[6] - PX[5]) / l, (PY[6] - PY[5]) / l, (PZ[6] - PZ[5]) / l, 0.34f * p, 0.15f * p * left, DEEP, WATER);
        }
        drop(m, 0, -0.2f + 1.5f * p * ease(e * 2) - 1.4f * e * e, 0, 0, 1, 0, 1.3f * p * (1 - e), 0.30f * p * left, DEEP, WATER);
        splash(m, 0, 0, 0, R * 1.15f, e, 14, 0.085f * p);
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + e; fog(m, cos(a) * R * 0.7f * ease(e * 2), -0.65f + 0.4f * e, sin(a) * R * 0.7f * ease(e * 2), 0.5f * p * (0.6f + e), left, i, t); }
        ripple(m, 0, -0.93f, 0, 0, 1, 0, R * 1.5f, e * 1.5f, 0xFF6FA0E8);
    }

    /** Dew Needles: three beads of dew gather round your head and are drawn out into long glass-blue needles that fan away, shedding drops. */
    private static void needles(MagicMesh m, float t, float dur, float len, float p) {
        float wind = 3, go = clamp((t - wind) / (dur * 0.62f)), left = 1 - smooth((t - dur * 0.75f) / (dur * 0.25f)), s = p / 1.2f;
        float fling = 1 - smooth((t - 6) / 4f);
        if (fling > 0) { float q = (0.9f + 1.8f * ease(t / 6f)) * s, fx = 1.3f + t * 0.25f;
            for (int i = 0; i < 10; i++) { float a = i * TAU / 10 + 0.3f, ca = cos(a), sa = sin(a), l = (float) Math.sqrt(1 + 0.64f); drop(m, fx + 0.3f, sa * q, ca * q, 0.8f / l, sa / l, ca / l, (i % 2 == 0 ? 1.5f : 0.9f) * s, 0.24f * s * fling, 0xFF1F55A8, 0xFFD8F4FF); }
            airRing(m, 1.3f, 0, 0, q * 0.8f, 0.09f * s, fling); }
        for (int k = 0; k < 3; k++) {
            float az = k * 0.12f, pitch = Math.abs(k - 1) * 0.06f - 0.06f, dx = cos(az), dz = sin(az), sz = (k - 1) * 2.5f * s, sy = (k == 1 ? 1.9f : -0.05f) * s;     // the other two needles are 0.12 and 0.24 radians to the right of the first
            float d = 2.2f + (len - 2.2f) * go, near = 1 - smooth(d / 60f), x = dx * d, y = pitch * d + sy * near, z = dz * d + sz * near;
            if (t < wind + 2) {
                float c = clamp(t / wind);
                for (int i = 0; i < 5; i++) { float a = i * TAU / 5 + t * 0.6f + k, q = 0.7f * (1 - c) + 0.12f; bead(m, 2.2f, sy + sin(a) * q, sz + cos(a) * q, 0.11f * s, 1 - 0.4f * c); }
            }
            float d0 = 2.0f + (len - 2.0f) * Math.max(0, go - 0.55f);
            if (go > 0) {
                for (int i = 0; i < 12; i++) { float f = i / 11f, dd = d0 + (d - d0) * f, nn = 1 - smooth(dd / 60f); PX[i] = dx * dd; PY[i] = pitch * dd + sy * nn; PZ[i] = dz * dd + sz * nn; PW[i] = 0.62f * s * f; PA[i] = f; }
                band(m, 12, DEEP, 0xFFE9F8FF, left);
                for (int i = 0; i < 6; i++) { float dd = 1.5f + i * 2.9f; if (dd > d - 1) break; float nn = 1 - smooth(dd / 60f), age = clamp((t - wind - (dd / len) * dur * 0.62f) / 9f); float side = ((i + k) % 2 * 2 - 1) * (0.3f + 0.5f * age); if (t > wind + dd / len * dur * 0.62f) drop(m, dx * dd, pitch * dd + sy * nn - 0.9f * age * age, dz * dd + sz * nn + side, 0, -1, 0, 0.55f * s * (1 - age), 0.17f * s * (1 - age), 0xFF2A62B4, 0xFFD8F4FF); }
            }
            float n1 = 1 - smooth((d + 0.4f) / 60f), vx = dx * (d + 0.4f) - x, vy = pitch * (d + 0.4f) + sy * n1 - y, vz = dz * (d + 0.4f) + sz * n1 - z, l = len3(vx, vy, vz); vx /= l; vy /= l; vz /= l;
            float grow = smooth(t / (wind + 1)), r = 0.68f * s * left;
            if (go < 1) { drop(m, x, y, z, vx, vy, vz, 5.6f * s * grow, r, 0xFF1F55A8, 0xFFD8F4FF); drop(m, x, y, z, -vx, -vy, -vz, Math.min(2.4f * s * grow, d - 1.6f), r * 0.99f, 0xFF1F55A8, 0xFFD8F4FF);
                for (int j = 0; j < 3; j++) { float a = j * TAU / 3 + t * 0.5f + k, q = 1.15f * s; drop(m, x - 0.3f * s, y + sin(a) * q, z + cos(a) * q, vx, vy, vz, 2.2f * s * grow, 0.24f * s * left, 0xFF1F55A8, 0xFFBFE8FF); } m.sprite(SPARK, true, x + vx * 0.7f * s, y + vy * 0.7f * s, z + vz * 0.7f * s, 0.35f * s, t * 0.3f, alpha(0xFFFFFFFF, left)); }
        }
    }

    /** A needle of dew bursts: cold spikes of water stand out of the spot and shatter to drops. */
    private static void dewHit(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), g = ease(e * 3.2f), left = 1 - smooth((e - 0.5f) / 0.5f), R = 1.7f * p;
        if (e < 0.3f) m.light(0, 0, 0, R * 0.9f, WHITE, 0.7f * (1 - e / 0.3f));
        for (int i = 0, n = m.some(9, 6); i < n; i++) {
            float dx = way(i, n, 0), dy = way(i, n, 1) * 0.8f + 0.2f, dz = way(i, n, 2), l = len3(dx, dy, dz), v = R * g * (0.75f + 0.35f * rnd(i, 3)); dx /= l; dy /= l; dz /= l;
            float out = smooth((e - 0.45f) / 0.55f) * R * 0.7f;
            drop(m, dx * (v + out), dy * (v + out) - out * out * 0.3f, dz * (v + out), dx, dy, dz, v * 0.9f * (1 - smooth((e - 0.45f) / 0.4f)) + 0.2f, 0.13f * p * left, 0xFF2A62B4, 0xFFE4F8FF);
        }
        float stab = ease(e * 4) * left;                                                  // long needles stab up, the middle one high over a head
        if (stab > 0.03f) for (int i = 0; i < 7; i++) { float a = i * TAU / 6 + 0.5f, q = i == 6 ? 0 : 1.15f * p, high = (i == 6 ? 3.2f : 1.5f + 0.9f * rnd(i, 8)) * p * stab, lean = i == 6 ? 0 : 0.32f, dx = cos(a) * lean, dz = sin(a) * lean, l = len3(dx, 1, dz);
            drop(m, cos(a) * q + dx * high, -0.95f + high, sin(a) * q + dz * high, dx / l, 1 / l, dz / l, high * 0.92f, 0.24f * p * stab, 0xFF1F55A8, 0xFFD8F4FF); }
        ripple(m, 0, 0, 0, 1, 0.2f, 0.3f, R * 1.1f, e * 1.6f, 0xFF5F90D8);
        ripple(m, 0, -0.93f, 0, 0, 1, 0, R * 1.2f, e * 1.4f, 0xFF5F90D8);
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6; fog(m, cos(a) * R * 0.6f * g, -0.45f + 0.5f * sin(i * 2) * g, sin(a) * R * 0.6f * g, 0.45f * p * (0.6f + e), 0.85f * left, i, t); }
        for (int i = 0; i < 10; i++) { float a = i * 2.4f, b = e * R * (0.8f + 0.5f * rnd(i, 4)); bead(m, cos(a) * b * 0.8f, 0.5f * b * sin(i * 1.3f) - e * e * 1.2f, sin(a) * b * 0.8f, 0.07f * p, left); }
    }

    /** Rolling Fog: a great breaker of cold fog heaves up before you, curls over and rolls out across the whole cone, leaving a carpet behind. */
    private static void rolling(MagicMesh m, float t, float dur, float len, float p) {
        float go = clamp(t / (dur * 0.62f)), d = 0.9f + (len - 1.2f) * (go * (1.6f - 0.6f * go)), left = 1 - smooth((t - dur * 0.6f) / (dur * 0.4f)), ground = -1.55f;
        float high = (0.7f + 1.3f * ease(go * 1.8f)) * (1 - 0.45f * smooth((t - dur * 0.6f) / (dur * 0.4f))), spread = 0.95f;
        int n = m.some(20, 11);
        for (int i = 0; i <= n; i++) {                                                    // the body of the wave, its lip curled forward
            float u = i / (float) n * 2 - 1, a = u * spread, c = cos(a), s = sin(a), side = smooth((1 - Math.abs(u)) * 3.5f), h = high * (0.55f + 0.45f * side) * (1 + 0.12f * sin(u * 9 + t * 0.5f));
            for (int j = 0; j < 7; j++) {
                float back = j == 0 ? -1.9f : j == 1 ? -1.1f : j == 2 ? -0.55f : j == 3 ? -0.05f : j == 4 ? 0.42f : j == 5 ? 0.62f : 0.40f;
                float up = j == 0 ? 0 : j == 1 ? 0.45f : j == 2 ? 0.88f : j == 3 ? 1.03f : j == 4 ? 0.90f : j == 5 ? 0.58f : 0.45f;
                float q = Math.max(0.5f, d + back * (0.55f + 0.45f * go));
                int col = j == 0 ? LOW : j == 1 ? MID : j <= 4 ? WHITE : j == 5 ? MID : 0xFF5C7AAE;
                m.node(c * q, ground + h * up + 0.03f, s * q, 0.5f, 0.5f, alpha(col, left * side * (j == 0 ? 0 : j == 1 ? 0.65f : 0.93f)));
            }
        }
        m.net(SOFT, false, 7);
        for (int i = 0; i < 20; i++) {                                                    // the dark line under the lip
            float u = i / 19f * 2 - 1, a = u * spread, side = smooth((1 - Math.abs(u)) * 3.5f), h = high * (0.55f + 0.45f * side) * (1 + 0.12f * sin(u * 9 + t * 0.5f)), q = Math.max(0.5f, d + 0.55f * (0.55f + 0.45f * go));
            PX[i] = cos(a) * q; PY[i] = ground + h * 0.60f; PZ[i] = sin(a) * q; PW[i] = 0.11f * side; PA[i] = side;
        }
        band(m, 20, INK, LOW, left);
        for (int i = 0, k = m.some(17, 9); i < k; i++) {                                  // foam on the crest, rolling over
            float u = i / (k - 1f) * 2 - 1, a = u * spread * 0.95f, roll = t * 0.55f + i * 1.7f, q = d + 0.15f + 0.3f * cos(roll);
            billowf(m, cos(a) * q, ground + high * (0.92f + 0.22f * sin(roll)) * (1 - 0.3f * u * u), sin(a) * q, (0.26f + 0.2f * rnd(i, 3)) * (0.6f + go), left, i, t, MID, WHITE, 0xFF5C7AAE);
        }
        for (int i = 0, k = m.some(18, 8); i < k; i++) {                                  // what it leaves on the ground
            float a = (rnd(i, 4) - 0.5f) * 2 * spread, q = 1.2f + (d - 1.6f) * rnd(i, 5);
            if (q < d - 0.8f) fog(m, cos(a) * q, ground + 0.22f, sin(a) * q, 0.45f + 0.25f * rnd(i, 6), 0.85f * left, i + 30, t);
        }
        for (int i = 0, k = m.some(16, 8); i < k; i++) {                                   // frost flecks flung ahead
            float a = (rnd(i, 7) - 0.5f) * 2 * spread, q = d + 0.4f + 0.9f * rnd(i, 8);
            bead(m, cos(a) * q, ground + high * (0.2f + 0.9f * rnd(i, 9)), sin(a) * q, 0.06f, left);
        }
    }

    /** Chilling Haze: frost cracks out over the ground, spikes of rime stand up in a ring and a pale blue haze pours down onto them, full of ice flakes. */
    private static void haze(MagicMesh m, float t, float dur, float r) {
        float grow = ease(t / 9f), left = 1 - smooth((t - dur + 10) / 9f);
        int spikes = m.some(16, 9);
        for (int i = 0; i < spikes; i++) {                                                // the ring of rime
            float a = i * TAU / spikes + 0.1f, q = r * (0.93f + 0.08f * rnd(i, 1)), g = ease((t - 3 - 4 * rnd(i, 2)) / 6f) * left, h = (i % 2 == 0 ? 1.45f : 0.8f) * (0.8f + 0.4f * rnd(i, 3));
            float x = cos(a) * q, z = sin(a) * q;
            crystal(m, x, 0, z, cos(a) * h * 0.34f * g, h * g, sin(a) * h * 0.34f * g, 0.19f * g, i, 0xFF2F6FB6, 0xFFDDF6FF, 1);
            crystal(m, x - sin(a) * 0.3f, 0, z + cos(a) * 0.3f, (cos(a) * 0.1f - sin(a) * 0.45f) * h * g, h * 0.55f * g, (sin(a) * 0.1f + cos(a) * 0.45f) * h * g, 0.12f * g, i * 2, 0xFF2F6FB6, 0xFFDDF6FF, 1);
        }
        for (int i = 0; i < 9; i++) {                                                     // cracks of frost from your feet
            float a = i * TAU / 9 + 0.35f;
            for (int j = 0; j < 7; j++) { float f = j / 6f * grow, zig = (j % 2 * 2 - 1) * 0.16f * (j == 0 ? 0 : 1), q = 0.5f + (r - 0.5f) * f; PX[j] = cos(a) * q - sin(a) * zig; PY[j] = 0.05f; PZ[j] = sin(a) * q + cos(a) * zig; PW[j] = 0.11f * (1 - 0.6f * f); PA[j] = 1; }
            band(m, 7, 0xFF3F7FC0, 0xFFE8FAFF, left);
        }
        for (int i = 0, n = m.some(14, 7); i < n; i++) {                                  // the haze, sinking
            float a = i * TAU / n + t * 0.035f, fall = frac(t / 26f + rnd(i, 5)), q = r * (0.55f + 0.35f * rnd(i, 6));
            billowf(m, cos(a) * q, 2.5f - 2.2f * fall, sin(a) * q, r * 0.16f * (0.7f + 0.5f * fall), 0.72f * left * sin(PI * fall) * grow, i, t, 0xFF7FB2E4, 0xFFE6F8FF, 0xFF4C86C6);
        }
        for (int i = 0, n = m.some(30, 12); i < n; i++) {                                  // flakes: little six-armed stars
            float a = rnd(i, 7) * TAU + t * 0.03f, q = r * (0.25f + 0.75f * rnd(i, 8)), y = 0.1f + 2.6f * frac(rnd(i, 9) - t / 40f), x = cos(a) * q, z = sin(a) * q, sz = 0.10f * grow;
            for (int k = 0; k < 3; k++) { float b = k * PI / 3 + t * 0.1f + i; m.streak(SOFT, false, x - cos(b) * sz, y - sin(b) * sz, z, cos(b) * 2 * sz, sin(b) * 2 * sz, 0, 0.026f, alpha(0xFF3E78BE, left), alpha(0xFF9FD0FF, left)); }
        }
        ripple(m, 0, 0.09f, 0, 0, 1, 0, r * 1.12f, t / 13f, 0xFF9FD8FF);
    }

    /** Vapor Lance: steam spirals in to one point, hardens into a great white lance and is shot down the line, leaving a boiling column and rings of pressure. */
    private static void lance(MagicMesh m, float t, float dur, float len, float p) {
        float wind = dur * 0.16f, go = ease((t - wind) / (dur * 0.24f)), left = 1 - smooth((t - dur * 0.62f) / (dur * 0.38f)), s = p;
        float tip = 2.6f * s + (len - 2.6f * s) * go, off = 0.6f * s * (1 - smooth(go * 1.8f));
        if (t < wind + 2) {                                                               // the steam drawn in
            float c = clamp(t / wind);
            for (int k = 0; k < 4; k++) {
                for (int i = 0; i < 12; i++) { float f = i / 11f, q = 2.2f * s * (1 - f) * (1 - 0.6f * c), a = k * PI / 2 + f * 4 + t * 0.6f; PX[i] = 0.6f + 1.4f * f * s; PY[i] = -0.35f * s + sin(a) * q; PZ[i] = off + cos(a) * q; PW[i] = 0.16f * s * f; PA[i] = smooth(f * 3); }
                band(m, 12, LOW, WHITE, 1 - smooth((t - wind) / 2f));
            }
        }
        float grow = smooth(t / wind), L = 3.4f * s * grow, R = 0.36f * s * left, y = -0.35f * s * (1 - go);
        if (R > 0.02f) {
            drop(m, tip - 1.0f * s, y, off, 1, 0, 0, L, R, 0xFF8FB4E4, 0xFFFFFFFF);
            crystal(m, tip - 1.1f * s, y, off, 2.1f * s * grow, 0, 0, R * 1.25f, t * 0.4f, 0xFF5E92D0, 0xFFF4FCFF, left);
            for (int k = 0; k < 4; k++) { float a = k * PI / 2 + t * 0.35f; crystal(m, tip - 1.2f * s, y + sin(a) * R, off + cos(a) * R, -1.3f * s * grow, sin(a) * 0.55f * s, cos(a) * 0.55f * s, 0.10f * s, a, 0xFF3C6EB4, 0xFFD4EEFF, left); }
            m.light(tip + 0.5f * s, y, off, 0.8f * s, WHITE, 0.55f * left);
        }
        for (int i = 0, n = m.some(14, 7); i < n; i++) {                                  // the column it leaves
            float f = (i + 0.5f) / n, x = 1.2f + (len - 2) * f, born = wind + dur * 0.24f * f, age = clamp((t - born) / (dur - born)); if (x > tip - 1 || age <= 0) continue;
            float a = i * 2.4f + t * 0.1f, q = 0.25f * s + 0.55f * s * age;
            billowf(m, x, sin(a) * q * 0.7f, cos(a) * q, s * (0.4f + 0.55f * age), 0.9f * (1 - smooth((age - 0.35f) / 0.65f)), i, t, MID, WHITE, LOW);
        }
        for (int i = 0; i < 5; i++) {                                                     // the rings it punches through
            float x = 2.0f + i * (len - 3) / 4.6f, age = clamp((t - wind - dur * 0.05f * i) / (dur * 0.5f)); if (age <= 0 || age >= 1 || x > tip + 0.5f) continue;
            airRing(m, x, 0, 0, s * (0.8f + 1.5f * ease(age)), 0.19f * s * (1 - age * age), 1);
        }
        for (int k = 0; k < 2 && go > 0; k++) {                                            // the thin hiss of it: two threads wound round the path
            for (int i = 0; i < 24; i++) { float f = i / 23f, x = 0.8f + (tip - 1.6f) * f, a = k * PI + x * 1.3f - t * 0.7f, q = (0.35f + 0.35f * (1 - f)) * s; PX[i] = x; PY[i] = sin(a) * q; PZ[i] = cos(a) * q; PW[i] = 0.13f * s; PA[i] = smooth(f * 3); }
            band(m, 24, DEEP, 0xFFDDF2FF, left);
        }
        if (go > 0.9f) { float e = clamp((t - wind - dur * 0.22f) / (dur * 0.55f)); for (int i = 0; i < 7; i++) { float a = i * TAU / 7, q = 1.5f * s * ease(e); billowf(m, len - 0.5f, sin(a) * q * 0.8f, cos(a) * q, 0.55f * s * (0.5f + e), 1 - smooth(e), i + 30, t, LOW, WHITE, INK); } }
    }

    /** Morning Mist: a low rose-and-gold mist settles round your people under a faint rainbow and a rising sun; dew falls and little green hearts climb. */
    private static void morning(MagicMesh m, float t, float dur, float r) {
        float in = smooth(t / 10f), left = 1 - smooth((t - dur + 12) / 11f), on = in * left;
        for (int k = 0; k < 6; k++) {                                                      // long soft sheets of it, one behind another, drifting
            float q = r * (0.45f + 0.11f * k), a0 = k * 2.3f + t * 0.010f * (k % 2 == 0 ? 1 : -1), high = 0.75f + 0.1f * (k % 3);
            int col = k % 3 == 0 ? 0xFFF6C4BC : k % 3 == 1 ? 0xFFFBE0B0 : 0xFFE4CDEB;
            for (int i = 0; i < 20; i++) {
                float f = i / 19f, a = a0 + f * 3.8f, qq = q + 0.3f * sin(f * 9 + t * 0.08f + k), ends = sin(PI * f), up = high * (0.6f + 0.4f * ends + 0.25f * sin(f * 17 - t * 0.12f + k * 3)) * in;
                float x = cos(a) * qq, z = sin(a) * qq, thick = on * ends;
                m.node(x, 0.04f, z, 0.5f, 0.5f, alpha(col, 0)); m.node(x, up * 0.5f, z, 0.5f, 0.5f, alpha(col, thick * 0.55f)); m.node(x, up * 0.85f, z, 0.5f, 0.5f, alpha(0xFFFFFDF2, thick * 0.8f)); m.node(x, up, z, 0.5f, 0.5f, alpha(0xFFFFFDF2, 0));
            }
            m.net(SOFT, false, 4);
        }
        for (int i = 0, k = m.some(14, 7); i < k; i++) {
            float a = i * TAU / k - t * 0.01f, q = r * (0.82f + 0.2f * rnd(i, 1)), f = frac(rnd(i, 2) + t / 45f);
            billowf(m, cos(a) * q, 0.3f + 1.0f * f + 1.4f * (1 - in), sin(a) * q, r * 0.09f * (0.7f + 0.7f * f), 0.62f * on * sin(PI * f), i, t * 0.5f, 0xFFF3C9B8, 0xFFFFFBEA, 0xFFE0A89C);
        }
        float rise = ease(t / 16f), ax = r * 0.92f;                                        // the rainbow and the sun stand before you
        for (int c = 0; c < 5; c++) {
            int col = c == 0 ? 0xFFFF6F7A : c == 1 ? 0xFFFFAE52 : c == 2 ? 0xFFFFE867 : c == 3 ? 0xFF72DD8C : 0xFF6FA8FF;
            for (int i = 0; i < 24; i++) { float a = PI * i / 23f * rise, rr = r * (0.82f - 0.052f * c); PX[i] = ax; PY[i] = sin(a) * rr * 0.82f; PZ[i] = -cos(a) * rr; PW[i] = r * 0.028f; PA[i] = 0.85f * smooth(i * 0.3f) * (rise < 1 ? 1 : smooth((23 - i) * 0.3f)); m.point(PX[i], PY[i], PZ[i], PW[i], alpha(col, on * PA[i])); }
            m.ribbon(SOFT, false, 0, 0.5f);
        }
        float sy = -0.6f + 2.1f * rise;
        m.light(ax + 0.3f, sy, 0, r * 0.34f, 0xFFFFC860, 0.75f * on);
        m.sprite(SOFT, false, ax + 0.25f, sy, 0, r * 0.19f, 0, alpha(0xFFFFB63C, on)); m.sprite(SOFT, false, ax + 0.2f, sy, 0, r * 0.12f, 0, alpha(0xFFFFEFA0, on));
        for (int i = 0; i < 9; i++) { float a = PI * (i + 0.5f) / 9, q = r * 0.2f, l = r * (0.13f + 0.05f * sin(t * 0.3f + i * 2)); m.streak(SOFT, false, ax + 0.22f, sy + sin(a) * q, cos(a) * q, 0, sin(a) * l, cos(a) * l, r * 0.018f, alpha(0xFFFFC440, on), alpha(0xFFFFE890, 0)); }
        for (int i = 0, k = m.some(26, 12); i < k; i++) {                                  // dew falling
            float a = rnd(i, 4) * TAU, q = r * (0.2f + 0.75f * rnd(i, 5)), f = frac(rnd(i, 6) + t / 30f);
            if (len3(m.eye(0) - cos(a) * q, m.eye(1) - 3.2f * (1 - f), m.eye(2) - sin(a) * q) > 3)
            drop(m, cos(a) * q, 3.2f * (1 - f), sin(a) * q, 0, -1, 0, 0.22f, 0.055f * on, 0xFF4F86C8, 0xFFE8F8FF);
        }
        for (int i = 0, k = m.some(10, 5); i < k; i++) {                                   // hearts of the healing, pixel ones
            float a = i * TAU / k + 0.6f, q = r * (0.28f + 0.4f * rnd(i, 7)), f = frac(rnd(i, 8) + t / 34f);
            heart(m, cos(a) * q, 0.3f + 2.4f * f, sin(a) * q, 0.095f, on * sin(PI * f));
        }
        ripple(m, 0, 0.08f, 0, 0, 1, 0, r, t / 18f, 0xFFFFD98A);
    }

    private static final String HEART = ".##.##." + "#######" + "#######" + ".#####." + "..###.." + "...#...";

    /** A heart of little squares, seven wide. */
    private static void heart(MagicMesh m, float x, float y, float z, float px, float left) {
        left *= smooth((len3(m.eye(0) - x, m.eye(1) - y, m.eye(2) - z) - 3) / 2);
        if (left < 0.05f) return;
        m.facing(x, y, z, G);
        for (int row = 0; row < 6; row++) for (int c = 0; c < 7; c++) {
            if (HEART.charAt(row * 7 + c) != '#') continue;
            float u = (c - 3) * px, v = (2.5f - row) * px;
            int col = alpha(row == 1 && c == 1 ? 0xFFF2FFE8 : row < 3 ? 0xFF7BE87A : 0xFF2FAE55, left);
            for (int k = 0; k < 4; k++) { float a = u + (k & 1) * px - px / 2, b = v + (k >> 1) * px - px / 2; m.node(x + G[3] * a + G[6] * b, y + G[4] * a + G[7] * b, z + G[5] * a + G[8] * b, 0.5f, 0.5f, col); }
            m.net(SOFT, false, 2);
        }
    }

    /** Mist Ambush: you come apart where you stood, a serpent of mist whips to the foe cutting as it goes, and winds tight again behind it. */
    private static void ambush(MagicMesh m, float t, float dur, float len, float p) {
        float go = ease(t / (dur * 0.45f)), left = 1 - smooth((t - dur * 0.65f) / (dur * 0.35f)), head = len * go, ground = -1;
        float e0 = clamp(t / (dur * 0.6f));
        if (e0 < 1) {                                                                     // the body left behind bursts
            PaintFigure.rest();
            if (t < dur * 0.22f) DOUBLE.draw(m, 0, ground, 0, 1.9f / 32, PI / 2, 0, -99, 2.2f * (1 - t / (dur * 0.22f)), 0.4f, 0xFFFFFFFF);
            for (int i = 0; i < 9; i++) { float a = i * 2.4f, q = 0.25f + 1.2f * ease(e0); fog(m, cos(a) * q * 0.5f, ground + 0.3f + 0.22f * i + 0.4f * e0 * sin(i), sin(a) * q, 0.40f, 1 - e0, i, t); }
        }
        for (int k = 0; k < 3 && head > 0.4f; k++) {                                       // the serpent: three strands braided, swinging from side to side
            for (int i = 0; i < 24; i++) {
                float f = i / 23f, x = head * f, swing = sin(f * PI) * 1.5f * sin(f * 7.5f + 0.6f), a = k * TAU / 3 + x * 1.7f - t * 0.8f;
                PX[i] = x; PY[i] = -0.15f + 0.35f * sin(f * 9) * sin(f * PI) + 0.24f * sin(a); PZ[i] = swing + 0.24f * cos(a); PW[i] = 0.24f + 0.3f * f; PA[i] = smooth(f * 4 + 0.15f);
            }
            band(m, 24, k == 0 ? DEEP : INK, WHITE, left);
        }
        for (int i = 0, n = m.some(14, 7); i < n; i++) {
            float f = (i + 0.5f) / n, a = clamp((t - dur * 0.45f * f) / (dur * 0.55f)); if (a <= 0 || a >= 1) continue;
            fog(m, len * f, -0.3f + 0.3f * a, sin(f * PI) * 1.5f * sin(f * 7.5f + 0.6f), 0.55f + 0.45f * a, 0.9f * (1 - a), i + 12, t);
        }
        for (int i = 0; i < 3; i++) {                                                     // the cuts: crescents of hard mist
            float f = 0.28f + 0.29f * i, born = dur * 0.45f * f, a = (t - born) / (dur * 0.42f); if (a <= 0 || a >= 1) continue;
            float x = len * f, z = sin(f * PI) * 1.5f * sin(f * 7.5f + 0.6f), tilt = i == 1 ? -0.8f : 0.7f, sweep = ease(a * 2.2f), R = 2.0f * p;
            for (int j = 0; j < 14; j++) {
                float g = -2.0f + 3.8f * (j / 13f) * sweep, u = sin(g) * R, v = cos(g) * R * 0.45f;
                PX[j] = x + v; PY[j] = u * sin(tilt); PZ[j] = z + u * cos(tilt); PW[j] = 0.42f * p * sin(PI * clamp(j / 13f * 0.95f + 0.02f)) * (1 - 0.6f * a); PA[j] = 1;
            }
            band(m, 14, DEEP, 0xFFFFFFFF, 1 - smooth((a - 0.45f) / 0.55f));
        }
        float e1 = clamp((t - dur * 0.38f) / (dur * 0.62f));
        if (e1 > 0 && e1 < 1) {                                                           // and winds back into a body
            float R = 2.2f - 1.5f * ease(e1);
            for (int k = 0; k < 3; k++) {
                for (int i = 0; i < 18; i++) { float f = i / 17f, a = k * TAU / 3 + f * 3.6f + t * 0.5f; PX[i] = len + cos(a) * R; PY[i] = ground + 0.15f + 0.45f * k + 0.3f * f; PZ[i] = sin(a) * R; PW[i] = 0.14f * f; PA[i] = f; }
                band(m, 18, INK, WHITE, 1 - smooth((e1 - 0.6f) / 0.4f));
            }
            for (int i = 0; i < 8; i++) { float a = i * TAU / 8; fog(m, len + cos(a) * R * 0.85f, ground + 0.28f, sin(a) * R * 0.85f, 0.36f, 1 - e1, i + 40, t); }
            ripple(m, len, ground + 0.06f, 0, 0, 1, 0, 2.2f, e1, 0xFF7FA8E0);
        }
    }

    /** Mist Cloak: a long torn cape of mist pours from your shoulders and streams out behind, with quick threads about your heels. */
    private static void cloak(MagicMesh m, float t, float dur, float r) {
        float in = ease(t / 8f), left = 1 - smooth((t - dur + 12) / 11f), on = in * left;
        int cols = m.some(18, 12), rows = 6;
        for (int i = 0; i <= cols; i++) {                                                 // the cape: from one shoulder round the back to the other (+x is ahead)
            float u = i / (float) cols, v = u * 2 - 1, fold = sin(u * 31 + t * 0.25f), torn = (i % 3 == 0 ? 1.08f : i % 3 == 1 ? 0.92f : 0.68f) + 0.06f * rnd(i, 3);
            for (int j = 0; j <= rows; j++) {
                float f = j / (float) rows * in * torn, flap = sin(t * 0.5f - f * 6 + u * 4) * f;
                float x = -0.12f - 0.28f * (1 - v * v) - 0.85f * f * f * (1 - 0.35f * v * v) + 0.30f * v * v, z = v * (0.52f + 0.34f * f) + 0.07f * fold * f;
                float y = 1.50f - 0.10f * v * v - 1.38f * f + 0.22f * f * f * f + 0.10f * flap;
                int col = blend(blend(0xFF7890C2, 0xFFDCE7FA, clamp(0.55f + 0.4f * fold + 0.25f * (1 - f))), INK, j == rows ? 0.35f : j == 0 ? 0.2f : 0);
                m.node(x, y, z, 0.5f, 0.5f, alpha(col, left * (j == rows ? 0.8f : 0.94f) * (i == 0 || i == cols ? 0.55f : 1)));
            }
        }
        m.net(SOFT, false, rows + 1);
        for (int i = 0; i <= cols; i++) {                                                 // the torn hem, a dark ragged line
            float v = i / (float) cols * 2 - 1, fold = sin(i / (float) cols * 31 + t * 0.25f), f = in * ((i % 3 == 0 ? 1.08f : i % 3 == 1 ? 0.92f : 0.68f) + 0.06f * rnd(i, 3)), flap = sin(t * 0.5f - f * 6 + i / (float) cols * 4) * f;
            PX[i] = -0.12f - 0.28f * (1 - v * v) - 0.85f * f * f * (1 - 0.35f * v * v) + 0.30f * v * v; PY[i] = 1.50f - 0.10f * v * v - 1.38f * f + 0.22f * f * f * f + 0.10f * flap; PZ[i] = v * (0.52f + 0.34f * f) + 0.07f * fold * f; PW[i] = 0.05f; PA[i] = 1;
        }
        band(m, cols + 1, 0xFF344F84, 0xFFF4F9FF, on);
        for (int e = -1; e <= 1; e += 2) {                                                // its two edges, and the collar that holds it
            for (int j = 0; j < 9; j++) { float f = j / 8f * in * 0.9f; PX[j] = 0.18f - 0.55f * f * f; PY[j] = 1.40f - 1.38f * f + 0.22f * f * f * f; PZ[j] = e * (0.52f + 0.34f * f); PW[j] = 0.055f; PA[j] = 1; }
            band(m, 9, INK, WHITE, on);
        }
        for (int i = 0; i < 13; i++) { float v = i / 6f - 1; PX[i] = -0.12f - 0.30f * (1 - v * v) + 0.30f * v * v; PY[i] = 1.52f - 0.10f * v * v; PZ[i] = v * 0.58f; PW[i] = 0.11f; PA[i] = 1; }
        band(m, 13, INK, WHITE, on);
        for (int j = 0; j <= 4; j++) for (int i = 0; i <= 10; i++) {                       // the hood, its point thrown back
            float v = i / 5f - 1, g = j / 4f, a = v * 1.75f, q = (0.50f - 0.46f * g * g) * in, tip = smooth((g - 0.6f) / 0.4f) * (1 - Math.abs(v));
            m.node(0.16f - cos(a) * q - 0.10f * g - 0.45f * tip, 1.46f + 0.74f * g - 0.18f * g * g * Math.abs(v) - 0.14f * tip, sin(a) * q * 1.05f, 0.5f, 0.5f, alpha(j == 0 ? MID : blend(blend(MID, WHITE, 1 - Math.abs(v)), INK, i == 0 || i == 10 ? 0.7f : 0), left * 0.92f));
        }
        m.net(SOFT, false, 11);
        for (int e = -1; e <= 1; e += 2) {
            for (int j = 0; j < 9; j++) { float g = j / 8f, a = e * 1.75f, q = (0.50f - 0.46f * g * g) * in; PX[j] = 0.16f - cos(a) * q - 0.10f * g; PY[j] = 1.46f + 0.74f * g - 0.18f * g * g; PZ[j] = sin(a) * q * 1.05f; PW[j] = 0.05f; PA[j] = 1; }
            band(m, 9, INK, WHITE, on);
        }
        for (int k = 0; k < 5; k += 4) {                                                   // strands that tear off it and drift back
            float z = (k - 2) * 0.55f;
            for (int i = 0; i < 10; i++) { float f = i / 9f; PX[i] = -0.8f - 1.6f * f * in; PY[i] = 0.35f + 0.25f * (k % 2) + 0.16f * sin(f * 7 - t * 0.5f + k); PZ[i] = z * (1 + 0.5f * f); PW[i] = 0.09f * (1 - f) + 0.01f; PA[i] = 1 - f; }
            band(m, 10, LOW, WHITE, on);
        }
        for (int i = 0; i < 10; i++) { float age = frac(t / 11f + i * 0.37f); fog(m, -0.9f - 1.6f * age, 0.12f + 0.1f * age, (i % 2 * 2 - 1) * (0.8f + 0.5f * rnd(i, 2) + age), 0.16f + 0.18f * age, on * (1 - age), i, t); }
        for (int k = 0; k < 2; k++) for (int j = 0; j < 3; j++) {                         // the quick step: threads that whip about the heels
            float a0 = k * PI + j * 0.7f + t * 0.55f;
            for (int i = 0; i < 10; i++) { float f = i / 9f, a = a0 - 1.7f * (1 - f), q = 1.0f + 0.32f * j; PX[i] = cos(a) * q; PY[i] = 0.10f + 0.16f * j; PZ[i] = sin(a) * q; PW[i] = 0.09f * f; PA[i] = f; }
            band(m, 10, DEEP, 0xFFE6F6FF, on);
        }
        if (t < 14) ripple(m, 0, 0.06f, 0, 0, 1, 0, r * 1.2f, t / 14f, WHITE);
    }

    /** Concealing Fog: tall thunderhead banks of fog heap up all round you and churn as they walk with you; foes inside see only white. */
    private static void concealing(MagicMesh m, float t, float dur, float r) {
        float in = ease(t / 12f), left = 1 - smooth((t - dur + 13) / 12f);
        int banks = m.some(9, 6);
        for (int i = 0; i < banks; i++) {
            float a = i * TAU / banks + t * 0.011f, q = r * (0.86f + 0.08f * (i % 2)), h = (2.4f + 1.0f * (i % 2) + 0.4f * rnd(i, 1)) * in, c = cos(a), s = sin(a);
            for (int k = 0; k < 6; k++) {                                                 // a bank: wide at the foot, a rolling head
                float roll = t * 0.09f + k * 1.3f + i, f = k < 2 ? 0 : k < 4 ? 0.45f : k == 4 ? 0.72f : 0.95f, across = k == 0 ? -1 : k == 1 ? 1 : k == 2 ? -0.5f : k == 3 ? 0.6f : k == 4 ? -0.2f : 0.15f;
                float size = r * (k < 2 ? 0.20f : k < 4 ? 0.17f : k == 4 ? 0.14f : 0.11f), in2 = 0.18f * sin(roll);
                float aa = a + across * 0.19f;
                fog(m, cos(aa) * (q - in2), size * 0.55f + f * h * 0.85f + 0.2f * cos(roll), sin(aa) * (q - in2), size * (0.5f + 0.5f * in), 0.86f * left, i * 7 + k, t);
            }
        }
        for (int i = 0, n = m.some(12, 8); i < n; i++) {                                  // the low floor of it
            float a = i * 2.4f - t * 0.02f, q = r * (0.28f + 0.5f * rnd(i, 3));
            fog(m, cos(a) * q, 0.16f, sin(a) * q, r * 0.085f * (0.8f + 0.5f * rnd(i, 4)), 0.62f * left * in, i + 90, t);
        }
        for (int k = 0; k < 4; k++) {                                                     // long streaks that pass between the banks
            for (int i = 0; i < 16; i++) { float f = i / 15f, a = k * PI / 2 + f * 1.3f + t * 0.045f * (k % 2 == 0 ? 1 : -1), q = r * (0.72f + 0.04f * k); PX[i] = cos(a) * q; PY[i] = 0.7f + 0.55f * k + 0.2f * sin(f * 6 + t * 0.1f); PZ[i] = sin(a) * q; PW[i] = r * 0.04f * sin(PI * (0.04f + 0.92f * f)); PA[i] = sin(PI * f); }
            band(m, 16, LOW, WHITE, left * in);
        }
        ripple(m, 0, 0.1f, 0, 0, 1, 0, r * 1.05f, t / 16f, WHITE);
    }

    /** Sea of Fog: the ground is gone under a heaving grey-white sea; breakers run out across it, and a whale the size of a house surfaces and dives, half seen. */
    private static void sea(MagicMesh m, float t, float dur, float r) {
        float in = ease(t / 14f), left = 1 - smooth((t - dur + 14) / 13f), on = in * left, R = r * (0.35f + 0.65f * in);
        float wa = 0.55f + t * 0.028f, wq = r * 0.62f, cycle = clamp((t - 8) / Math.max(1, dur - 22)) * 2;      // two breaches
        float f = cycle >= 2 ? 1 : cycle - (int) cycle, jump = sin(PI * f);
        float wx = cos(wa + (cycle >= 1 ? 2.6f : 0)) * wq, wz = sin(wa + (cycle >= 1 ? 2.6f : 0)) * wq;
        if (t > 8 && cycle < 2 && left > 0.2f) {
            PaintFigure.rest(); float beat = sin(t * 0.3f); PaintFigure.bend(1, 0.2f * beat + 0.35f * f + 0.1f, 0, 0); PaintFigure.bend(2, 0.25f * beat + 0.3f * f + 0.15f, 0, 0.55f); PaintFigure.bend(3, 0.35f * smooth(1 - Math.abs(f - 0.5f) * 3), 0, 0);
            float ang = wa + (cycle >= 1 ? 2.6f : 0), size = r * 0.0112f, slide = (f - 0.5f) * r * 0.55f;
            float tx = -sin(ang), tz = cos(ang);                                          // it swims round the ring
            float x = wx + tx * slide, z = wz + tz * slide, y = -1.7f + 3.0f * jump * (r / 8);
            WHALE.draw(m, x, y, z, size, (float) Math.atan2(tx, tz), -(float) Math.cos(PI * f) * 0.6f, 0.05f, 99, 0.5f, 0xFFF0F4FC);
            float up = y + 15 * size + 0.1f, hx = x + tx * 18 * size, hz = z + tz * 18 * size;
            for (int i = 0; i < 5 && up > 0.5f; i++) {                                    // it blows: the sign of it, a forked fountain
                float g = frac(t / 7f + i * 0.2f), side = (i % 2 * 2 - 1) * (0.15f + 0.9f * g * g);
                float sx = hx - tz * side, sz2 = hz + tx * side, sy = up + 2.4f * g - 0.9f * g * g;
                drop(m, sx, sy, sz2, -tz * side * 0.3f, 1 - 1.2f * g, tx * side * 0.3f, 0.6f, 0.14f * (1 - g * 0.6f), 0xFF5B93D0, 0xFFF0FBFF);
                fog(m, sx, sy, sz2, 0.22f + 0.4f * g, 0.9f * left * (1 - g), i, t);
            }
            for (int i = 0; i < 9; i++) {                                                 // the sea broken where it goes in and out
                float a = i * TAU / 9, e = f < 0.5f ? f * 2 : (f - 0.5f) * 2, px = wx + tx * (f < 0.5f ? -r * 0.26f : r * 0.26f), pz = wz + tz * (f < 0.5f ? -r * 0.26f : r * 0.26f), qq = 0.4f + 1.7f * e;
                fog(m, px + cos(a) * qq, 0.55f + (i % 3) * 0.3f * sin(PI * e), pz + sin(a) * qq, 0.55f * (1 - 0.5f * e), left * (1 - e), i + 60, t);
                drop(m, px + cos(a) * qq * 0.8f, 0.8f + 2.0f * sin(PI * e) * (0.5f + 0.5f * rnd(i, 2)), pz + sin(a) * qq * 0.8f, cos(a) * 0.5f, (1 - 2 * e), sin(a) * 0.5f, 0.5f, 0.11f * (1 - e), DEEP, WATER);
            }
        }
        int sides = m.some(32, 18), rings = 11;
        for (int j = 0; j <= rings; j++) {                                                // the surface, waves running outward
            float u = j / (float) rings, q = 0.8f + (R - 0.8f) * u;
            for (int i = 0; i <= sides; i++) {
                float a = i % sides * TAU / sides, w = sin(q * 2.1f - t * 0.33f + 1.6f * sin(a * 3 + t * 0.02f) + a * 2);
                float y = 0.32f + 0.20f * u + (0.14f + 0.24f * u) * w * in;
                m.node(cos(a) * q, y, sin(a) * q, 0.5f, 0.5f, alpha(blend(0xFF506DB0, 0xFFF4F9FF, clamp(0.45f + 0.62f * w)), on * (j == 0 ? 0 : j == rings ? 0.45f : 0.80f)));
            }
        }
        m.net(SOFT, false, sides + 1);
        for (int c = 0; c < 3; c++) {                                                     // the white crests of three breakers
            float run = frac(t / 34f + c / 3f), q = 1.2f + (R - 1.2f) * run;
            for (int i = 0; i < 33; i++) { float a = i % 32 * TAU / 32, qq = q + 0.45f * sin(a * 5 + c * 2); PX[i] = cos(a) * qq; PY[i] = 0.55f + 0.55f * sin(PI * run) + 0.08f * sin(a * 9 + t * 0.3f); PZ[i] = sin(a) * qq; PW[i] = 0.16f * sin(PI * clamp(run)); PA[i] = 0.55f + 0.45f * sin(a * 3 + c + t * 0.08f); }
            band(m, 33, INK, WHITE, on * sin(PI * run));
        }
        for (int i = 0, n = m.some(24, 12); i < n; i++) {                                  // the shore of it
            float a = i * TAU / n + t * 0.008f, q = R * (0.98f + 0.05f * rnd(i, 3));
            fog(m, cos(a) * q, 0.55f + 0.3f * sin(t * 0.14f + i), sin(a) * q, r * 0.085f * (0.8f + 0.55f * rnd(i, 4)), 0.88f * on, i, t);
        }
    }
}
