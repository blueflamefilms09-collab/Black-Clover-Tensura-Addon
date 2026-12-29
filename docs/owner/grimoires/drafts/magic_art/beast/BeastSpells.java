package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Beast Magic, one drawing for every spell: blocky animals of golden-brown mana, claws, horns, roars. */
final class BeastSpells extends MagicArt {
    private static final String[] PAGES = {"beast_charge", "lions_roar", "beast_form", "feral_claws", "pack_hunt", "spirit_beast_summon", "primal_beast_form", "bear_claw", "cheetah_charge",
            "rhinoceros_armor", "tiger_pounce", "hawk_eye", "holy_hunting", "bogeyman", "holy_howling"};
    private static final int CHARGE = 0, ROAR = 1, FORM = 2, FERAL = 3, PACK = 4, SPIRIT = 5, PRIMAL = 6, BEAR = 7, CHEETAH = 8, RHINO = 9, TIGER = 10, HAWK = 11, HUNT = 12, BOGEY = 13, HOWL = 14;
    private static final int KIT = NAMES.length - 1;
    private static final PaintFigure BULL = fig("bull"), LION = fig("lion"), WOLF = fig("wolf"), HOUND = fig("hound"), HOWLER = fig("howl"), PAW = fig("bearpaw"), CAT = fig("cheetah"), RHINO_FIG = fig("rhino"),
            STRIPED = fig("tiger"), BIRD = fig("hawk"), STAG = fig("stag"), GREAT = fig("primal"), BOGGLE = fig("bogey");
    private static PaintFigure fig(String n) { return new PaintFigure("beast_" + n, KIT); }

    private static final int DEEP = 0xFF6E2604, BROWN = 0xFF3A1A06, AMBER = 0xFFD9861E, GOLD = 0xFFFFC24A, CREAM = 0xFFFFF2C4, FLARE = 0xFFFF7A12, RED = 0xFFB01E0A, HOLY = 0xFFFFE9A0, HOLYDEEP = 0xFFB07C1C,
            DIRT = 0xFF4A2E18, SOIL = 0xFF9A7244, NIGHT = 0xFF10040C, DUSK = 0xFF3A141E;

    @Override String[] pages() { return PAGES; }

    // ---------------------------------------------------------------- shared pieces
    private static int fade(float left) { return alpha(0xFFFFFFFF, left); }

    /** A tongue of beast mana from a root along d: a firm dark body with a hot heart, waving. */
    private static void lick(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float half, float t, int seed, int deep, int hot, float left) {
        if (left < 0.04f || half < 0.01f) return;
        float l = len(dx, dy, dz) * 0.16f;
        for (int o = 0, n = deep == NIGHT ? 1 : 2; o < n; o++) {                        // shadow has no bright heart
            for (int i = 0; i <= 5; i++) {
                float f = i / 5f, w = sin(f * 4.5f - t * 0.6f + seed * 1.9f) * l * f, v = cos(f * 3.6f - t * 0.5f + seed) * l * f, q = half * (i == 0 ? 0.6f : 1.25f - 1.2f * f) * (o == 0 ? 1 : 0.45f);
                m.point(x + dx * f * (o == 0 ? 1 : 0.8f) + w, y + dy * f * (o == 0 ? 1 : 0.8f) + v * 0.5f, z + dz * f * (o == 0 ? 1 : 0.8f) + v, q, alpha(o == 0 ? blend(hot, deep, f) : blend(CREAM, hot, f), left * (o == 0 ? 0.95f : 1) * (1 - 0.5f * f)));
            }
            m.ribbon(o == 0 ? RIBBON : FLAME, o == 1, 0.9f, -t * 0.07f + seed * 0.3f);
        }
    }

    /** The track of one claw: a curved blade from a to b, bowed by s; dark at its edges, bright in the middle. {@code g} how far it has come. */
    private static void gash(MagicMesh m, float ax, float ay, float az, float bx, float by, float bz, float sx, float sy, float sz, float half, float g, float left, int edge, int mid) {
        g = clamp(g); if (g <= 0.03f || left < 0.04f) return;
        int n = m.some(9, 5);
        for (int i = 0; i <= n; i++) {
            float e = i / (float) n, f = e * g, b = 4 * f * (1 - f), tx = bx - ax + sx * 4 * (1 - 2 * f), ty = by - ay + sy * 4 * (1 - 2 * f), tz = bz - az + sz * 4 * (1 - 2 * f);
            float cx = ax + (bx - ax) * f + sx * b, cy = ay + (by - ay) * f + sy * b, cz = az + (bz - az) * f + sz * b, vx = m.eye(0) - cx, vy = m.eye(1) - cy, vz = m.eye(2) - cz;
            float ux = ty * vz - tz * vy, uy = tz * vx - tx * vz, uz = tx * vy - ty * vx, q = half * (float) Math.sin(PI * (0.06f + 0.9f * e)) * (0.35f + 0.65f * left) / Math.max(1e-4f, len(ux, uy, uz));
            for (int k = -2; k <= 2; k++) m.node(cx + ux * q * k * 0.5f, cy + uy * q * k * 0.5f, cz + uz * q * k * 0.5f, 0.4f, 0.4f, alpha(Math.abs(k) == 2 ? edge : k == 0 ? blend(mid, CREAM, 0.7f) : mid, smooth(left * 1.5f)));
        }
        m.net(MOON, false, 5);
    }

    /** A paw print: a broad pad and four toes, flat in the plane of the two half axes u (across) and v (forward, toes). */
    private static void print(MagicMesh m, float x, float y, float z, float ux, float uy, float uz, float vx, float vy, float vz, int col, float left) {
        if (left < 0.04f) return;
        for (int d = 0; d < 5; d++) {
            float cu = d == 0 ? 0 : (d - 2.5f) * 0.46f, cv = d == 0 ? -0.35f : d == 1 || d == 4 ? 0.25f : 0.55f, ru = d == 0 ? 0.62f : 0.2f, rv = d == 0 ? 0.46f : 0.27f;
            for (int i = 0, n = d == 0 ? 5 : 3; i <= n; i++) {
                float a = -PI / 2 + PI * i / n, c = cos(a) * ru, s = sin(a) * rv;
                for (int k = -1; k < 2; k += 2) m.node(x + ux * (cu + c * k) + vx * (cv + s), y + uy * (cu + c * k) + vy * (cv + s), z + uz * (cu + c * k) + vz * (cv + s), 0.4f, 0.4f, alpha(col, left));
            }
            m.net(MOON, false, 2);
        }
    }

    /** Clods thrown up from a ring. */
    private static void clods(MagicMesh m, float x, float y, float z, float reach, float e, int many, float size, int salt) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, n = m.some(many, many / 3); i < n; i++) {
            float a = i * 2.39996f + salt, d = reach * (0.35f + 0.65f * rnd(i, salt)) * ease(e), up = (0.5f + rnd(i, salt + 3)) * reach * 0.55f, s = size * (0.6f + rnd(i, salt + 5)) * (1 - smooth((e - 0.6f) / 0.4f));
            if (s < 0.02f) continue;
            stone(m, x + cos(a) * d, y + up * 4 * e * (1 - e), z + sin(a) * d, s, e * 7 + i, e * 5 + i, DIRT, i % 3 == 0 ? AMBER : SOIL);
        }
    }

    /** A running gait for a four-legged figure: legs on joints first..first+3 (front right, front left, back right, back left). */
    private static void gallop(int first, float phase, float wide) {
        for (int k = 0; k < 4; k++) PaintFigure.bend(first + k, wide * sin(phase + (k < 2 ? 0 : 2.6f) + (k % 2) * 0.5f), 0, 0);
    }

    // ---------------------------------------------------------------- casts
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        float e = clamp(t / dur);
        switch (spell) {
            case CHARGE -> charge(m, t, e, len);
            case ROAR -> roar(m, t, e, len);
            case FERAL -> feral(m, t, e, len);
            case BEAR -> bear(m, t, e, len);
            case CHEETAH -> cheetah(m, t, e, len);
            case TIGER -> pounce(m, t, e, len);
            case HUNT -> hunt(m, t, e, len);
            case HOWL -> howl(m, t, e, len);
            default -> { return false; }
        }
        return true;
    }

    /** Beast Charge: a great bull of mana lowers its horns and runs the whole way behind a bow of broken air, tearing the ground up on both sides, and tosses what stands at the end. */
    private static void charge(MagicMesh m, float t, float e, float len) {
        float go = clamp(e / 0.55f), x = 2.6f + (len + 0.2f) * go * (0.4f + 0.6f * go), left = 1 - smooth((e - 0.7f) / 0.28f), grow = ease(e * 9);
        float zb = 2.0f * (1 - smooth(go * 1.3f));                                           // it comes in from beside his shoulder
        PaintFigure.rest(); gallop(2, t * 1.5f, 0.8f); PaintFigure.bend(1, 0.2f + 0.1f * sin(t * 1.5f), 0, 0); PaintFigure.bend(0, 0.06f * sin(t * 1.5f + 1), 0, 0);
        BULL.draw(m, x, -1.0f + 0.16f * Math.abs(sin(t * 1.5f)), zb, 0.105f * grow, PI / 2 + 0.3f * (1 - go), 0, -99, 99, 0.1f, fade(left));
        m.halo(x, 0.5f, zb, 1.4f, 3.0f, alpha(FLARE, 0.55f * left));
        for (int s = -1; s < 2; s += 2) {
            gash(m, x + 2.2f, -0.85f, zb, x - 1.2f, -0.8f, zb + s * 2.6f, 0.8f, 0.15f, s * 0.5f, 0.24f * grow, grow, left, DEEP, GOLD);       // the ground broken ahead of the horns
            for (int i = 0, n = m.some(3, 2); i < n; i++) lick(m, x - 1.4f, -0.5f + 0.45f * i, zb + s * 0.9f, -2.4f, 0.0f, s * 0.25f, 0.24f, t, i + s, DEEP, GOLD, left);
            for (int i = 0, n = m.some(6, 4); i < n; i++) {                                    // hoof marks torn along the way
                float at = 1.0f + (len + 0.2f) * (i + 0.5f) / n; if (at > x) continue;
                print(m, at, -0.97f, s * (1.5f + 0.25f * (i % 2)), 0, 0, 0.42f * s, 0.5f, 0, 0, i % 2 == 0 ? GOLD : FLARE, 1 - smooth((e - 0.6f) / 0.4f));
                lick(m, at, -0.95f, s * 1.55f, -0.5f, 1.3f * (1 - smooth((x - at) / 7)), s * 0.4f, 0.24f, t, i, BROWN, AMBER, left);
            }
        }
        float h = (e - 0.48f) / 0.52f;
        if (h > 0 && h < 1) {
            clods(m, len + 0.4f, -0.9f, 0, 3.6f, h, 14, 0.2f, 3);
            ripple(m, len + 0.4f, -0.92f, 0, 0, 1, 0, 3.6f, h, GOLD);
            for (int s = -1; s < 2; s += 2) gash(m, len + 0.2f, -0.6f, s * 0.6f, len + 1.6f, 3.4f, s * 2.4f, 1.1f, -0.2f, 0, 0.3f, ease(h * 4), 1 - smooth((h - 0.35f) / 0.5f), DEEP, GOLD);      // the toss of the horns
        }
    }

    /** Lion's Roar: a lion's head with a mane like a sunburst breaks out before him and roars; bright arcs of sound run down the cone and the ground lifts under them. */
    private static void roar(MagicMesh m, float t, float e, float len) {
        float up = ease(e / 0.16f), left = 1 - smooth((e - 0.58f) / 0.34f), open = smooth((e - 0.14f) / 0.14f) * (1 - 0.3f * smooth((e - 0.75f) / 0.2f)), x = 3.5f + 0.9f * ease((e - 0.12f) / 0.3f), shake = 0.04f * open * sin(t * 4.1f);
        float zl = 2.5f, turn = 1.8f;                                                          // turned across the way he looks: the open jaws show
        PaintFigure.rest(); PaintFigure.bend(0, -0.14f * open + shake, shake, 0); PaintFigure.bend(1, 0.72f * open, 0, 0);
        LION.draw(m, x, -0.15f, zl, 0.067f * up, PI / 2 + turn, 0, -99, 99, 0.1f, fade(left));
        m.halo(x, 0, zl, 0.8f, 1.7f, alpha(FLARE, 0.4f * left * up));
        for (int i = 0; i < 4; i++) lick(m, x - 0.4f, -0.65f + 0.4f * i, zl + 0.65f, -0.5f, 0.1f * (i - 1), 0.75f, 0.16f, t, i, DEEP, GOLD, left * up);      // the mane streams back from the roar
        for (int i = 0; i < 4; i++) {                                                          // the roar itself: thick rings, widening down the cone
            float f = (e - 0.2f - 0.11f * i) / 0.42f; if (f <= 0 || f >= 1) continue;
            float at = x + 0.5f + Math.max(1.5f, len - x) * f * 1.05f, r = 0.8f + 2.6f * f, rz = 0.8f * (1 - f);
            hoop(m, at, 0.2f, rz, 1, 0, 0, r, 0.09f * (1 - 0.6f * f), 0.05f, i, 22, AMBER, CREAM, 1 - smooth((f - 0.6f) / 0.4f));
            ripple(m, at - 0.25f, 0.2f, rz, 1, 0, 0, r * 1.25f, 0.35f + 0.5f * f, alpha(FLARE, 1 - f));
        }
        float h = clamp((e - 0.25f) / 0.6f);
        if (h > 0 && h < 1) {
            for (int i = 0, n = m.some(14, 8); i < n; i++) { float a = (rnd(i, 4) - 0.5f) * 1.6f, d = 2.0f + (len - 1.5f) * rnd(i, 5), k = span(h, d / len * 0.5f, d / len * 0.5f + 0.15f, 0.7f, 1); stone(m, cos(a) * d, -1.4f + 1.1f * k * rnd(i, 6), sin(a) * d, 0.17f * k, i + h * 4, i, DIRT, SOIL); }
            for (int i = -1; i < 2; i++) gash(m, x, -1.42f, i * 0.4f, len, -1.42f, i * 3.0f, 0, 0.05f, 0, 0.16f, ease(h * 2.2f), 1 - smooth((h - 0.5f) / 0.5f), BROWN, AMBER);
        }
    }

    /** Feral Claws: two wild rakes cross in front of him, four hooked claws each, and the air keeps the eight wounds. */
    private static void feral(MagicMesh m, float t, float e, float len) {
        float fadeOut = 1 - smooth((e - 0.62f) / 0.38f);
        for (int s = -1; s < 2; s += 2) {
            float g = ease((e - (s > 0 ? 0.02f : 0.2f)) / 0.26f); if (g <= 0) continue;
            for (int i = 0; i < 4; i++) {
                float o = (i - 1.5f) * 0.65f, x = Math.min(len, 3.0f) + 0.25f * Math.abs(o) - (i % 2) * 0.12f;
                float ax = x - 0.5f, ay = 2.1f + o * 0.55f, az = s * (2.5f - o * 0.2f), bx = x + 0.3f, by = -1.45f + o * 0.55f, bz = -s * (1.7f + o * 0.2f);
                gash(m, ax, ay, az, bx, by, bz, 0.9f, 0.2f, s * 0.15f, 0.3f - 0.03f * Math.abs(o), g - 0.04f * i, fadeOut, RED, FLARE);
                if (g < 1) {                                                                      // the claw that writes it
                    float f = clamp(g - 0.04f * i), b = 4 * f * (1 - f), cx = mix(ax, bx, f) + 0.9f * b, cy = mix(ay, by, f) + 0.2f * b, cz = mix(az, bz, f);
                    point3(m, cx, cy, cz, (bx - ax) * 0.2f + 0.2f, (by - ay) * 0.2f, (bz - az) * 0.2f, 0.14f, 0.1f, 0.25f, 0.6f, 5, i, 0xFF9A8260, CREAM, 1);
                }
            }
        }
        m.halo(Math.min(len, 3.0f), 0.3f, 0, 1.0f, 2.2f, alpha(RED, 0.5f * span(e, 0, 0.2f, 0.5f, 1)));
        if (e > 0.25f) {
            float h = (e - 0.25f) / 0.75f;
            sparks(m, Math.min(len, 3.0f), 0.3f, 0, 2.8f, h, 26, 9, CREAM, RED);
            for (int i = 0, n = m.some(10, 5); i < n; i++) { float a = i * 2.4f, d = 0.6f + 2.2f * ease(h); lick(m, Math.min(len, 3.0f) + 0.4f * cos(a), 0.3f + d * sin(a) * 0.7f, d * cos(a), 0.3f, 0.6f * sin(a), 0.6f * cos(a), 0.12f * (1 - h), t, i, DEEP, FLARE, 1 - h); }
        }
    }

    /** Bear Claw: two great paws of a bear grow from his shoulders, are drawn back and clap forward with their long claws. */
    private static void bear(MagicMesh m, float t, float e, float len) {
        float up = ease(e / 0.18f), strike = ease((e - 0.26f) / 0.2f), left = 1 - smooth((e - 0.74f) / 0.26f);
        for (int s = -1; s < 2; s += 2) {
            float x = -0.3f - 0.35f * up * (1 - strike) + 1.0f * strike, y = -0.55f + 0.55f * up * (1 - strike) - 0.15f * strike, z = s * (1.85f - 0.1f * strike);
            float yaw = PI / 2 + s * (-0.45f * (1 - strike) + 0.45f * strike), tip = -0.7f * (1 - strike) + 0.1f * strike;
            PaintFigure.rest(); PaintFigure.bend(1, -0.35f * (1 - strike) + 0.2f * strike, 0, s * (0.5f - 0.9f * strike));
            PAW.draw(m, x, y, z, 0.082f * up * (1 + 0.2f * strike), yaw, tip, -99, 99, 0.1f, fade(left));
            m.halo(x + 1.6f, y, z * 0.9f, 0.9f, 1.4f, alpha(FLARE, 0.55f * left * up));
            for (int i = 0, n = m.some(4, 2); i < n; i++) lick(m, x + 0.5f + i * 0.45f, y + 0.4f, z + s * 0.25f, -0.9f, 0.9f - 0.15f * i, s * 0.45f, 0.2f, t, i + s * 5, DEEP, GOLD, left * up);
        }
    }

    /** Cheetah Charge: a spotted cheetah of mana stretches beside him and is at the far end in three bounds, leaving itself behind in the air and lines of speed. */
    private static void cheetah(MagicMesh m, float t, float e, float len) {
        float go = clamp(e / 0.52f), run = go * (0.55f + 0.45f * go), left = 1 - smooth((e - 0.66f) / 0.32f);
        for (int g = 1; g >= 0; g--) {
            float f = run - g * 0.34f; if (f < 0) continue;
            float x = 1.9f + (len + 0.6f) * f, z = 2.0f * (1 - smooth(f * 1.2f)) + 0.3f, bound = f * 9.4f;
            float k = g == 0 ? left : 0.3f * (1 - smooth((e - 0.4f) / 0.2f)); if (k < 0.08f) continue;
            PaintFigure.rest();
            PaintFigure.bend(3, -0.85f * cos(bound), 0, 0); PaintFigure.bend(4, -0.85f * cos(bound - 0.4f), 0, 0); PaintFigure.bend(5, 0.85f * cos(bound), 0, 0); PaintFigure.bend(6, 0.85f * cos(bound + 0.4f), 0, 0);
            PaintFigure.bend(0, 0.09f * sin(bound), 0, 0); PaintFigure.bend(1, -0.09f * sin(bound), 0, 0); PaintFigure.bend(7, 0.25f * sin(bound + 1), 0, 0);
            CAT.draw(m, x, -1.0f + 0.35f * Math.abs(sin(bound * 0.5f)), z, 0.108f, PI / 2 + 0.34f * (1 - f * 0.7f), 0, -99, 99, 0.1f, fade(k));
            if (g == 0) m.halo(x, 0.1f, z, 1.0f, 2.2f, alpha(FLARE, 0.45f * left));
        }
        for (int i = 0, n = m.some(12, 7); i < n; i++) {                                         // lines of speed on both sides
            int s = i % 2 == 0 ? 1 : -1; float y = -0.85f + 2.0f * rnd(i, 2), head = Math.min(len + 0.5f, (len + 2) * clamp(e * 2.3f - 0.2f * rnd(i, 3))), back = 1.5f + 3 * rnd(i, 4);
            if (head < 1.2f) continue;
            m.streak(RIBBON, false, Math.max(1.0f, head - back), y, s * (1.0f + 0.9f * rnd(i, 5)), Math.min(back, head - 1), 0, 0, 0.06f, alpha(AMBER, 0), alpha(i % 3 == 0 ? CREAM : GOLD, left));
        }
        for (int s = -1; s < 2; s += 2) for (int i = 0; i < 3; i++) {                               // the wake of its legs: long bright tracks
            float head = Math.min(len + 1, 1.5f + (len + 0.6f) * run), back = Math.max(1.0f, head - 6);
            gash(m, back, -0.8f + 0.75f * i, s * (1.5f + 0.3f * (i % 2)), head, -0.7f + 0.75f * i, s * (0.9f + 0.2f * i), 0, 0.15f, s * 0.35f, 0.11f, 1, left * span(e, 0, 0.1f, 0.45f, 0.8f), AMBER, GOLD);
        }
        for (int i = 0, n = m.some(7, 4); i < n; i++) { float at = 1.2f + (len - 1) * (i + 0.5f) / n; if (at < len * run + 1) print(m, at, -0.97f, (i % 2 == 0 ? 1.2f : -0.2f), 0, 0, 0.26f, 0.3f, 0, 0, GOLD, 1 - smooth((e - 0.55f) / 0.4f)); }
        if (e > 0.45f) { float h = (e - 0.45f) / 0.55f; ripple(m, len, -0.9f, 0, 0, 1, 0, 2.4f, h, GOLD); sparks(m, len + 0.4f, 0, 0, 2.2f, h, 16, 6, CREAM, AMBER); }
    }

    /** Tiger Pounce: a striped tiger springs from his shoulder in one high arc and comes down claws first where he lands. */
    private static void pounce(MagicMesh m, float t, float e, float len) {
        float f = clamp(e / 0.82f), left = 1 - smooth((e - 0.82f) / 0.18f);
        float x = 1.3f + (len + 0.3f) * f, y = mix(-1.1f, -1.7f, f) + 1.6f * 4 * f * (1 - f), z = 2.1f * (1 - smooth(f)), pitch = mix(-0.6f, 0.65f, smooth(f));
        PaintFigure.rest(); PaintFigure.bend(3, -1.3f + 0.3f * f, 0, 0.18f); PaintFigure.bend(4, -1.3f + 0.3f * f, 0, -0.18f); PaintFigure.bend(5, 1.0f - 0.9f * f, 0, 0); PaintFigure.bend(6, 1.0f - 0.9f * f, 0, 0); PaintFigure.bend(2, 0.6f, 0, 0); PaintFigure.bend(7, 0.3f * sin(t * 0.8f), 0, 0);
        STRIPED.draw(m, x, y, z, 0.1f, PI / 2 + 0.35f * (1 - f), pitch, -99, 99, 0.1f, fade(left));
        m.halo(x, y + 0.8f, z, 1.1f, 2.2f, alpha(FLARE, 0.5f * left));
        for (int i = 0, n = m.some(5, 3); i < n; i++) lick(m, x - 0.8f - 0.25f * i, y + 0.5f + 0.2f * i, z + (i - 2) * 0.35f, -1.8f, 0.5f - pitch * 0.5f, (i - 2) * 0.25f, 0.2f, t, i, DEEP, FLARE, left);
        if (e < 0.4f) print(m, 1.4f, -1.55f, 1.3f, 0, 0, 0.6f, 0.7f, 0, 0, FLARE, 1 - smooth((e - 0.2f) / 0.2f));
    }

    /** Holy Hunting: two white-gold hounds leap out on either side and close on the quarry from above; their fangs cross on it and the hunt's mark stands over it. */
    private static void hunt(MagicMesh m, float t, float e, float len) {
        float q = Math.max(2.0f, len - 1.5f), go = clamp(e / 0.42f), left = 1 - smooth((e - 0.6f) / 0.25f);
        for (int s = -1; s < 2; s += 2) for (int g = 1; g >= 0; g--) {
            float f = go * (0.45f + 0.55f * go) - g * 0.2f; if (f < 0 || g > 0 && go >= 1) continue;
            float x = mix(0.6f, q - 0.4f, f), z = s * (1.7f + 1.5f * 4 * f * (1 - f) - 0.9f * f), y = mix(-0.9f, -0.6f, f) + 1.3f * 4 * f * (1 - f);
            PaintFigure.rest(); PaintFigure.bend(3, -1.0f, 0, 0); PaintFigure.bend(4, -0.8f, 0, 0); PaintFigure.bend(5, 0.9f, 0, 0); PaintFigure.bend(6, 1.0f, 0, 0); PaintFigure.bend(2, 0.55f, 0, 0); PaintFigure.bend(7, 0.3f * sin(t + s), 0, 0);
            HOUND.draw(m, x, y, z, 0.1f, PI / 2 - s * 0.35f * f + s * 0.25f * (1 - f), mix(-0.4f, 0.45f, f), -99, 99, 0.1f, fade((g == 0 ? 1 : 0.35f) * left));
            if (g == 0) { m.halo(x, y + 0.7f, z, 0.8f, 1.3f, alpha(HOLYDEEP, 0.7f * left)); for (int i = 0; i < 2; i++) lick(m, x - 0.6f, y + 0.6f + 0.3f * i, z, -1.7f, 0.3f * i, s * 0.3f, 0.17f, t, i + s, HOLYDEEP, HOLY, left); }
        }
        float h = (e - 0.36f) / 0.64f;
        if (h > 0) {
            float k = 1 - smooth((h - 0.65f) / 0.35f), g = ease(h * 3.5f);
            for (int s = -1; s < 2; s += 2) for (int i = 0; i < 2; i++) gash(m, q - 0.4f, 2.0f - 0.5f * i, s * (1.6f - 0.2f * i), q + 0.2f, -0.9f - 0.3f * i, -s * (1.1f + 0.2f * i), -0.5f, 0.2f, 0, 0.17f, g - 0.1f * i, 1 - smooth((h - 0.3f) / 0.4f), HOLYDEEP, HOLY);
            float ry = 0.1f, r = 1.9f + 1.1f * (1 - ease(h * 3));                                  // the mark: a ring with four fangs pointing in
            hoop(m, q, ry, 0, 1, 0, 0, r, 0.13f, 0.06f, h * 2, 24, HOLYDEEP, CREAM, k);
            for (int i = 0; i < 4; i++) { float a = i * PI / 2 + h * 1.6f, c = cos(a), s = sin(a); point3(m, q, ry + c * (r + 0.85f), s * (r + 0.85f), 0, -c * 1.2f, -s * 1.2f, 0.3f, 0.04f, 0.2f, 0.45f, 4, a, HOLYDEEP, CREAM, k); }
            point3(m, q, 3.9f, 0, 0, -1.3f, 0, 0.55f, 0.02f, 0.3f, 1, 4, t * 0.2f, HOLYDEEP, CREAM, k); point3(m, q, 3.9f, 0, 0, 0.7f, 0, 0.55f, 0.02f, 0.02f, 1, 4, t * 0.2f, HOLYDEEP, CREAM, k);
            m.light(q, 0.1f, 0, 1.8f, HOLY, clamp(1 - h * 3)); ripple(m, q, -0.95f, 0, 0, 1, 0, 2.6f, h, HOLY);
        }
    }

    /** Holy Howling: a white-gold wolf's head throws itself back, howls, and the howl rolls out as tall crescents of sound to the end of the cone. */
    private static void howl(MagicMesh m, float t, float e, float len) {
        float up = ease(e / 0.14f), left = 1 - smooth((e - 0.72f) / 0.28f), open = smooth((e - 0.14f) / 0.14f), x = 2.6f, zw = 2.0f, turn = 1.15f, shake = 0.035f * sin(t * 3.3f) * open;
        PaintFigure.rest(); PaintFigure.bend(1, -0.2f - 0.7f * open + shake, shake, 0); PaintFigure.bend(2, 0.55f * open, 0, 0);
        HOWLER.draw(m, x, -1.5f, zw, 0.116f * (0.6f + 0.4f * up), PI / 2 + turn, 0, -99, -1.5f + 6 * up, 0.5f, fade(left));
        m.halo(x, 1.2f, zw, 1.4f, 3.0f, alpha(HOLYDEEP, 0.7f * left * up));
        for (int i = 0; i < 4; i++) {                                                             // the note goes up: rings over the muzzle
            float f = (e - 0.14f - 0.12f * i) / 0.4f; if (f <= 0 || f >= 1) continue;
            hoop(m, x + 0.7f + 0.4f * f, 2.1f + 2.2f * f, zw - 1.0f - 0.7f * f, 0.2f, 1, -0.45f, 0.35f + 1.5f * f, 0.09f * (1 - 0.5f * f), 0.04f, i, 20, HOLYDEEP, CREAM, 1 - smooth((f - 0.55f) / 0.45f));
        }
        for (int i = 0; i < 4; i++) lick(m, x - 0.9f + 0.45f * i, -1.45f, zw + 0.9f, -0.4f, (2.0f - 0.25f * i) * up, 0.7f, 0.24f, t, i, HOLYDEEP, HOLY, left);
        for (int i = 0; i < 6; i++) {                                                             // the howl: crescents ")))" wider and wider
            float f = (e - 0.24f - 0.085f * i) / 0.4f; if (f <= 0 || f >= 1) continue;
            float at = x + 1.3f + (len - x - 1.0f) * f, r = 1.2f + 3.6f * f, k = 1 - smooth((f - 0.65f) / 0.35f);
            for (int o = -1; o < 2; o++) {
                for (int j = 0; j <= 12; j++) { float a = -1.35f + 2.7f * j / 12; m.point(at - r * 0.45f * (1 - cos(a)) - Math.abs(o) * 0.18f, 0.2f + 0.75f * o * r * 0.75f, sin(a) * r * (o == 0 ? 1 : 0.62f), (0.05f + 0.13f * (1 - f)) * (o == 0 ? 1.4f : 0.8f) * sin(PI * (0.08f + 0.84f * j / 12f)), alpha(o == 0 ? CREAM : HOLY, k)); }
                m.ribbon(RIBBON, false, 1, 0.3f);
            }
            for (int j = 0; j <= 12; j++) { float a = -1.35f + 2.7f * j / 12; m.point(at - 0.3f - r * 0.45f * (1 - cos(a)), 0.2f, sin(a) * r, 0.5f * (1 - 0.5f * f) * sin(PI * (0.08f + 0.84f * j / 12f)), alpha(HOLYDEEP, 0.55f * k)); }
            m.ribbon(SOFT, false, 0, 0.5f);
        }
        float h = clamp((e - 0.3f) / 0.6f);
        if (h > 0 && h < 1) {
            for (int i = 0, n = m.some(16, 8); i < n; i++) { float a = (rnd(i, 1) - 0.5f) * 2.0f, d = 2.5f + (len - 3) * rnd(i, 2), k = span(h, d / len * 0.6f, d / len * 0.6f + 0.12f, 0.65f, 1); if (k > 0.02f) stone(m, cos(a) * d + k * 0.8f, -1.4f + 1.4f * k * rnd(i, 3), sin(a) * d, 0.2f * k, i + h * 5, i, DIRT, SOIL); }
            for (int s = -1; s < 2; s += 2) gash(m, x, -1.42f, s * 0.5f, len * 0.9f, -1.42f, s * 5.0f, 0, 0.05f, 0, 0.18f, ease(h * 2), 1 - smooth((h - 0.5f) / 0.5f), HOLYDEEP, HOLY);
        }
    }

    // ---------------------------------------------------------------- on the ground
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        float e = clamp(t / dur);
        switch (spell) {
            case SPIRIT -> spirit(m, t, e, r);
            case TIGER -> slam(m, t, e, r);
            case HAWK -> hawk(m, t, dur, r);
            case BOGEY -> bogeyman(m, t, e, r);
            default -> { return false; }
        }
        return true;
    }

    /** Spirit Beast: a great paw print burns itself into the ground, a den of flames stands up round it and two eyes open inside before the beast steps out. */
    private static void spirit(MagicMesh m, float t, float e, float r) {
        float in = ease(e / 0.18f), left = 1 - smooth((e - 0.72f) / 0.28f), s = r * in;
        print(m, 0, 0.07f, 0, 0, 0, s * 1.35f, s * 1.35f, 0, 0, DEEP, left);
        print(m, 0, 0.1f, 0, 0, 0, s * 1.05f, s * 1.05f, 0, 0, blend(GOLD, CREAM, clamp(1 - e * 3)), left);
        ripple(m, 0, 0.12f, 0, 0, 1, 0, r * 2.0f, e * 1.8f, GOLD);
        float flare = span(e, 0.08f, 0.3f, 0.65f, 0.95f);
        for (int i = 0, n = m.some(12, 8); i < n; i++) {                                          // the den: tongues that lean in over the middle
            float a = i * TAU / n, c = cos(a), d = sin(a), high = (1.4f + 1.0f * rnd(i, 3)) * flare;
            lick(m, c * r * 1.05f, 0.05f, d * r * 1.05f, -c * r * 0.35f, high * 1.2f, -d * r * 0.35f, 0.36f * flare, t, i, i % 2 == 0 ? RED : DEEP, i % 3 == 0 ? GOLD : FLARE, flare);
        }
        float ex = m.eye(0), ez = m.eye(2), el = Math.max(0.01f, len(ex, 0, ez)), fx = ex / el, fz = ez / el, ax = fz, az = -fx, rise = ease((e - 0.08f) / 0.3f), q = r * (0.55f + 0.45f * rise), py = 0.7f + 1.2f * rise, stand = span(e, 0.08f, 0.2f, 0.72f, 0.95f);
        for (int i = 0, n = m.some(17, 11); i < n; i++) {                                          // the mane: flames standing out all round a face, turned to whoever looks
            float a = i * TAU / n + 0.1f * sin(t * 0.2f), c = cos(a), d = sin(a), far = q * (i % 2 == 0 ? 1.0f : 0.68f) * (d < -0.5f ? 0.75f : 1);
            lick(m, ax * c * q * 0.42f - fx * 0.15f, py + d * q * 0.42f, az * c * q * 0.42f - fz * 0.15f, ax * c * far, d * far + 0.18f * q, az * c * far, 0.3f * q * stand, t, i, i % 2 == 0 ? RED : DEEP, i % 2 == 0 ? FLARE : GOLD, stand);
        }
        if (stand > 0.04f) {
            box(m, 0, py, 0, ax * q * 0.52f, 0, az * q * 0.52f, 0, q * 0.5f, 0, fx * q * 0.2f, 0, fz * q * 0.2f, DEEP, AMBER, stand);                                             // skull
            box(m, fx * q * 0.3f, py - q * 0.22f, fz * q * 0.3f, ax * q * 0.28f, 0, az * q * 0.28f, 0, q * 0.17f, 0, fx * q * 0.16f, 0, fz * q * 0.16f, AMBER, CREAM, stand);     // muzzle
            box(m, fx * q * 0.47f, py - q * 0.11f, fz * q * 0.47f, ax * q * 0.11f, 0, az * q * 0.11f, 0, q * 0.065f, 0, fx * q * 0.03f, 0, fz * q * 0.03f, NIGHT, BROWN, stand);   // nose
            for (int k = -1; k < 2; k += 2) {
                float bx = fx * q * 0.24f + ax * k * q * 0.25f, bz = fz * q * 0.24f + az * k * q * 0.25f;
                point3(m, bx, py + q * 0.1f, bz, ax * k * q * 0.24f, q * 0.11f, az * k * q * 0.24f, q * 0.085f * stand, 0.001f, 0.45f, 0.5f, 4, 0, CREAM, HOLY, stand);                   // eyes, slanting
                point3(m, bx, py + q * 0.21f, bz, ax * k * q * 0.3f, q * 0.14f, az * k * q * 0.3f, q * 0.075f * stand, 0.001f, 0.3f, 1, 4, 0, NIGHT, BROWN, stand);                          // brows
                point3(m, fx * q * 0.42f + ax * k * q * 0.15f, py - q * 0.36f, fz * q * 0.42f + az * k * q * 0.15f, 0, -q * 0.34f, 0, q * 0.06f * stand, 0.001f, 0.2f, 1, 4, 0, HOLYDEEP, CREAM, stand);   // fangs
                point3(m, ax * k * q * 0.42f, py + q * 0.38f, az * k * q * 0.42f, ax * k * q * 0.22f, q * 0.42f, az * k * q * 0.22f, q * 0.17f * stand, 0.001f, 0.3f, 1, 4, 0, DEEP, GOLD, stand);      // ears
                m.light(bx + fx * q * 0.1f, py + q * 0.14f, bz + fz * q * 0.1f, 0.4f, GOLD, stand);
            }
        }
        m.halo(0, py, 0, 1.0f, r * 1.7f, alpha(FLARE, 0.45f * stand));
        print(m, 0, 0.13f, 0, 0, 0, s * 0.8f, s * 0.8f, 0, 0, AMBER, left);
        sparks(m, 0, 1.0f, 0, r * 2.0f, clamp((e - 0.55f) / 0.45f), 24, 5, CREAM, FLARE);
        m.light(0, 0.4f, 0, r * 1.6f, FLARE, clamp(1 - e * 2.6f));
    }

    /** Where a tiger lands: its claws rip the ground in a star of stripes and two great rakes stand up out of it. */
    private static void slam(MagicMesh m, float t, float e, float r) {
        float g = ease(e / 0.22f), left = 1 - smooth((e - 0.55f) / 0.45f);
        float ex = m.eye(0), ez = m.eye(2), el = Math.max(0.01f, len(ex, 0, ez)), fx = -ex / el, fz = -ez / el, down = ease(e / 0.18f);
        for (int o = -1; o < 2; o += 2) for (int j = 0; j < 4; j++) {                                    // two paws, four claws each, raked down out of the air
            float off = (j - 1.5f) * 0.62f, inner = 0.45f * r, outer = 1.0f * r, high = 3.3f - 0.3f * Math.abs(j - 1.5f);
            float ax = -fz * o * inner + fx * off, az = fx * o * inner + fz * off, bx = -fz * o * outer + fx * off * 1.4f, bz = fx * o * outer + fz * off * 1.4f;
            gash(m, ax, high, az, bx, 0.05f, bz, -fz * o * 0.9f, 0.5f, fx * o * 0.9f, 0.22f, down - 0.03f * j, left, BROWN, FLARE);
            if (down >= 1) gash(m, bx, 0.08f, bz, bx * 1.25f - fz * o * 0.4f, 0.08f, bz * 1.25f + fx * o * 0.4f, 0, 0, 0, 0.13f, 1, left, BROWN, AMBER);
        }
        for (int i = 0; i < 7; i++) { float a = i * TAU / 7 + 0.4f; gash(m, cos(a) * 0.4f, 0.06f, sin(a) * 0.4f, cos(a + 0.2f) * r, 0.06f, sin(a + 0.2f) * r, -sin(a) * 0.3f, 0, cos(a) * 0.3f, 0.13f, g, left, DIRT, BROWN); }
        clods(m, 0, 0.1f, 0, r * 1.15f, e, 18, 0.14f, 7);
        ripple(m, 0, 0.15f, 0, 0, 1, 0, r * 1.2f, e * 1.3f, GOLD);
        m.light(0, 0.8f, 0, r * 0.8f, FLARE, clamp(1 - e * 3));
    }

    /** Hawk Eye: a hawk of mana beats up from him and wheels overhead, while its golden sight sweeps the ground out to the edge and rings what it finds. */
    private static void hawk(MagicMesh m, float t, float dur, float r) {
        float e = clamp(t / dur), rise = ease(e / 0.45f), left = 1 - smooth((e - 0.76f) / 0.24f), a = 1.6f * ease((e - 0.3f) / 0.7f), flap = sin(t * 0.62f);
        float x = 0.7f * sin(a * 2), z = 1.2f * sin(a * 1.4f), y = 1.4f + 2.2f * rise;
        PaintFigure.rest(); PaintFigure.bend(2, 0, 0, 0.55f * flap); PaintFigure.bend(3, 0, 0, 0.45f * sin(t * 0.62f - 0.8f)); PaintFigure.bend(4, 0, 0, -0.55f * flap); PaintFigure.bend(5, 0, 0, -0.45f * sin(t * 0.62f - 0.8f)); PaintFigure.bend(1, 0.15f, 0.3f * sin(t * 0.23f), 0);
        BIRD.draw(m, x, y - 0.18f * flap, z, 0.078f * (0.45f + 0.55f * rise), PI / 2, 0.12f, -99, 99, 0.1f, fade(left));
        m.halo(x, y, z, 0.8f, 2.4f, alpha(FLARE, 0.45f * left));
        for (int s = -1; s < 2; s += 2) lick(m, x - 0.6f, y - 0.1f, z + s * 1.7f, -1.4f, -0.5f, 0, 0.16f, t, s + 2, DEEP, GOLD, left);
        float sweep = e * 7.5f, reach = r * ease(e / 0.4f), k = span(e, 0.08f, 0.2f, 0.72f, 0.95f);
        for (int i = 0, n = m.some(12, 6); i < n; i++) {                                           // the sweeping fan of sight
            float b0 = sweep - 1.0f * i / n, b1 = sweep - 1.0f * (i + 1) / n, f = 1 - i / (float) n;
            m.node(0, 0.09f, 0, 0.5f, 0.5f, alpha(GOLD, 0.1f * k * f)); m.node(cos(b0) * reach, 0.09f, sin(b0) * reach, 0.5f, 0.5f, alpha(GOLD, 0.65f * k * f)); m.net(SOFT, false, 2);
            m.node(0, 0.09f, 0, 0.5f, 0.5f, alpha(GOLD, 0.1f * k * f)); m.node(cos(b1) * reach, 0.09f, sin(b1) * reach, 0.5f, 0.5f, alpha(GOLD, 0.65f * k * f)); m.net(SOFT, false, 2);
        }
        for (int i = 0; i < 2; i++) {
            float b = sweep - 0.3f * i;
            m.point(x + 0.5f, y - 0.15f, z, 0.04f, alpha(CREAM, k)); m.point(cos(b) * reach, 0.1f, sin(b) * reach, 0.14f, alpha(GOLD, 0.65f * k)); m.ribbon(RIBBON, false, 1, -t * 0.05f);
        }
        hoop(m, 0, 0.1f, 0, 0, 1, 0, Math.max(0.1f, reach), 0.06f, 0.04f, t * 0.03f, 40, AMBER, CREAM, k);
        for (int i = 0; i < 6; i++) {                                                              // the eyes' marks: a slit pupil in a diamond
            float b = i * TAU / 6 + 0.5f, d = r * (0.45f + 0.4f * rnd(i, 5)), in = span(e, 0.2f + 0.05f * i, 0.3f + 0.05f * i, 0.78f, 0.95f), q = 0.8f * (1 + 0.6f * (1 - in));
            if (in < 0.03f) continue;
            float px = cos(b) * d, pz = sin(b) * d, py = 1.4f + 0.15f * sin(t * 0.3f + i), sx = -sin(b), sz = cos(b);
            for (int s = -1; s < 2; s += 2) {
                for (int o = 0; o < 2; o++) {
                    for (int j = 0; j <= 6; j++) { float f = j / 6f * 2 - 1; m.point(px + sx * f * q * 1.35f, py + s * q * 0.7f * (1 - f * f), pz + sz * f * q * 1.35f, (o == 0 ? 0.19f : 0.08f) * in, alpha(o == 0 ? DEEP : GOLD, in)); }
                    m.ribbon(RIBBON, false, 1, 0.3f);
                }
            }
            point3(m, px, py, pz, 0, q * 0.55f, 0, 0.2f * in, 0.02f, 0.02f, 1, 4, b, BROWN, GOLD, in); point3(m, px, py, pz, 0, -q * 0.55f, 0, 0.2f * in, 0.02f, 0.02f, 1, 4, b, AMBER, CREAM, in);
        }
        sparks(m, 0, 1.6f, 0, 2.4f, clamp(e * 2.2f), 14, 2, CREAM, AMBER);
    }

    /** Bogeyman: something horned and far too large stands up over him, its hooked arms closing round the whole of the ground he claims. */
    private static void bogeyman(MagicMesh m, float t, float e, float r) {
        float up = ease(e / 0.24f), left = 1 - smooth((e - 0.76f) / 0.24f), sweep = ease((e - 0.25f) / 0.25f), s = r / 5f * 0.078f, gape = span(e, 0.2f, 0.34f, 0.7f, 0.85f);
        for (int i = 0, n = m.some(28, 16); i <= n; i++) { float a = i * TAU / n, c = cos(a), d = sin(a), w = r * (0.98f + 0.1f * sin(i * 2.7f + t * 0.3f)); m.node(c * w, 0.05f, d * w, 0.5f, 0.5f, alpha(NIGHT, 0.8f * left)); m.node(c * r * 0.45f * up, 0.05f, d * r * 0.45f * up, 0.5f, 0.5f, alpha(DUSK, 0.45f * left)); }
        m.net(SOFT, false, 2);
        hoop(m, 0, 0.09f, 0, 0, 1, 0, r * up, 0.06f, 0.03f, -t * 0.04f, 36, RED, FLARE, left);
        float y = -1.6f + 3.9f * up + 0.12f * sin(t * 0.3f);
        PaintFigure.rest();
        PaintFigure.bend(1, 0.12f * gape, 0.12f * sin(t * 0.2f), 0); PaintFigure.bend(2, 0.55f * gape, 0, 0);
        for (int k = 0; k < 2; k++) {                                                                // arms: thrown wide, then drawn down and round
            int j = k == 0 ? 3 : 6; float side = k == 0 ? 1 : -1;
            PaintFigure.bend(j, 0, side * (-0.15f - 0.3f * sweep), side * (0.55f - 0.7f * sweep)); PaintFigure.bend(j + 1, 0, side * (-0.3f * sweep), side * (0.3f - 0.95f * sweep)); PaintFigure.bend(j + 2, 0, 0, side * (-0.35f * sweep));
        }
        BOGGLE.draw(m, 2.4f, y, 0, s * (0.7f + 0.3f * up), -PI / 2, 0.12f * sweep, 1.2f, 99, 0.6f, fade(left));
        m.halo(2.9f, y + 2.4f, 0, 1.2f, 3.4f, alpha(RED, 0.5f * left * up));
        for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = i * 2.4f; lick(m, 2.4f + 0.5f * cos(a), y + 0.4f + 0.5f * (i % 3), 0.9f * sin(a), 0.5f * cos(a), -y - 0.3f, 1.4f * sin(a), 0.3f, t * 0.6f, i, NIGHT, DUSK, 0.85f * left * up); }
        for (int i = 0, n = m.some(12, 7); i < n; i++) {                                             // black claws of shadow rising at the rim
            float a = i * TAU / n + 0.2f, c = cos(a), d = sin(a), high = (1.1f + 0.8f * rnd(i, 1)) * span(e, 0.2f + 0.02f * i, 0.38f + 0.02f * i, 0.74f, 0.95f);
            if (high > 0.05f) point3(m, c * r * 0.95f, 0, d * r * 0.95f, -c * high * 0.45f, high, -d * high * 0.45f, 0.22f, 0.18f, 0.25f, 0.6f, 4, a, NIGHT, 0xFF8A2A14, 1);
        }
    }

    // ---------------------------------------------------------------- round a body
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        float e = clamp(t / dur);
        switch (spell) {
            case FORM -> stag(m, t, dur, p);
            case PACK -> pack(m, t, dur, p);
            case PRIMAL -> primal(m, t, e, p);
            case BEAR -> maul(m, t, e, p);
            case RHINO -> rhino(m, t, dur, p);
            default -> { return false; }
        }
        return true;
    }

    /** Beast Form: a stag of mana leaps up out of him; its antlers stay over his head and hoof prints of light run round his feet as long as the form lasts. */
    private static void stag(MagicMesh m, float t, float dur, float p) {
        float leap = clamp(t / 40), left = 1 - smooth((t - dur + 14) / 14), in = ease(t / 8), gone = smooth((leap - 0.68f) / 0.32f);
        if (gone < 1) {
            PaintFigure.rest(); PaintFigure.bend(1, -0.2f * leap, 0, 0); PaintFigure.bend(2, -1.1f, 0, 0); PaintFigure.bend(3, -0.7f, 0, 0); PaintFigure.bend(4, 0.5f + 0.3f * leap, 0, 0); PaintFigure.bend(5, 0.7f + 0.3f * leap, 0, 0);
            float y = -1.6f + 2.9f * ease(leap);
            STAG.draw(m, 0.5f + 0.9f * leap, y, 1.7f * (1 - smooth(leap)), 0.098f * p * in, PI / 2, -0.55f * (1 - leap), -99, 99, 0.1f, fade(1 - gone));
            m.halo(0.6f, y + 1.6f, 1.7f * (1 - smooth(leap)), 1.0f, 2.6f, alpha(FLARE, 0.6f * (1 - gone)));
            ripple(m, 0, -0.95f, 0, 0, 1, 0, 3.0f * p, leap, GOLD);
            for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = i * TAU / n; lick(m, cos(a) * 1.3f, -0.95f, sin(a) * 1.3f, cos(a) * 0.3f, 2.2f * (1 - gone), sin(a) * 0.3f, 0.2f, t, i, DEEP, GOLD, (1 - gone) * in); }
        }
        float crown = smooth((t - 22) / 14) * left, q = 2.2f * crown;
        for (int s = -1; s < 2 && crown > 0.03f; s += 2) {                                            // the antlers that stay
            float y = 1.12f + 0.04f * sin(t * 0.2f), bz = s * 0.22f;
            point3(m, 0, y, bz, -0.08f * q, 0.42f * q, s * 0.42f * q, 0.13f * q, 0.1f * q, 0.2f, 1, 5, 0, AMBER, CREAM, 1);
            point3(m, -0.08f * q, y + 0.4f * q, bz + s * 0.4f * q, 0, 0.62f * q, s * 0.2f * q, 0.11f * q, 0.09f * q, 0.2f, 1, 5, 0, AMBER, CREAM, 1);
            point3(m, -0.04f * q, y + 0.22f * q, bz + s * 0.22f * q, 0.38f * q, 0.36f * q, s * 0.06f, 0.085f * q, 0.07f * q, 0.2f, 1, 4, 0, AMBER, CREAM, 1);
            point3(m, -0.08f * q, y + 0.55f * q, bz + s * 0.45f * q, 0.1f, 0.14f * q, s * 0.5f * q, 0.08f * q, 0.06f * q, 0.2f, 1, 4, 0, AMBER, CREAM, 1);
            m.halo(0, y + 0.7f, bz + s * 0.7f, 0.6f, 1.1f, alpha(FLARE, 0.55f * crown));
        }
        for (int i = 0, n = m.some(8, 5); i < n; i++) {                                               // the wild air round his feet
            float a = -t * 0.11f + i * TAU / n, f = frac(t * 0.05f + rnd(i, 7)), d = 1.35f * p, k = in * left * sin(PI * f);
            lick(m, cos(a) * d, -0.95f + 0.7f * f, sin(a) * d, -sin(a) * 0.45f, 0.9f, cos(a) * 0.45f, 0.14f, t, i, DEEP, GOLD, k);
        }
        for (int i = 0; i < 4; i++) {                                                                  // hoof prints running round his feet
            float a = t * 0.16f + i * TAU / 4, c = cos(a), d = sin(a), k = in * left;
            print(m, c * 1.3f * p, -0.95f, d * 1.3f * p, c * 0.4f, 0, d * 0.4f, -d * 0.48f, 0, c * 0.48f, GOLD, k);
            for (int j = 0; j <= 7; j++) { float b = a - 0.95f * j / 7; m.point(cos(b) * 1.25f * p, -0.8f + 0.5f * j / 7, sin(b) * 1.25f * p, 0.09f * (1 - j / 8f), alpha(j < 2 ? CREAM : AMBER, k * (1 - j / 8f))); }
            m.ribbon(RIBBON, false, 1, -t * 0.05f);
        }
    }

    /** Pack Hunt: four wolves of mana race round him, and every half second one of them breaks out of the ring and snaps. */
    private static void pack(MagicMesh m, float t, float dur, float p) {
        float r = Math.min(8, 3 * p), in = ease(t / 14), left = 1 - smooth((t - dur + 16) / 16), turn = t * 0.135f;
        int beat = (int) (t / 10); float bite = (t % 10) / 10f;
        for (int i = 0; i < 4; i++) {
            boolean snaps = beat % 4 == i; float out = snaps ? sin(PI * bite) : 0, a = turn + i * TAU / 4, d = r * (0.64f + 0.4f * out), c = cos(a), s = sin(a), x = c * d, z = s * d;
            PaintFigure.rest(); float ph = t * 0.95f + i * 1.7f; gallop(3, ph, 0.85f); PaintFigure.bend(0, 0.1f * sin(ph + 1) - 0.3f * out, 0, 0); PaintFigure.bend(2, 0.25f + 0.65f * out, 0, 0); PaintFigure.bend(7, 0.3f * sin(ph), 0, 0);
            float y = -1.0f + 0.22f * Math.abs(sin(ph * 0.5f)) + 0.55f * out, yaw = -a - (snaps ? 0.9f * out : 0.05f);
            WOLF.draw(m, x, y, z, 0.056f * in, yaw, 0, -99, 99, 0.1f, fade(left));
            m.halo(x, y + 0.7f, z, 0.6f, 1.3f, alpha(FLARE, 0.4f * left * in));
            for (int j = 0; j <= 8; j++) { float b = a - 0.95f * j / 8; m.point(cos(b) * d, -0.35f + 0.1f * sin(b * 5), sin(b) * d, 0.26f * (1 - j / 9f) * in, alpha(j < 3 ? GOLD : DEEP, left * (1 - j / 9f) * 0.85f)); }
            m.ribbon(FLAME, false, 1.2f, -t * 0.08f);
            if (snaps && bite > 0.35f) {                                                                // the snap: jaws of light closing
                float g = (bite - 0.35f) / 0.65f, hx = c * (r * 1.1f), hz = s * (r * 1.1f);
                for (int j = -1; j < 2; j += 2) gash(m, hx - s * 0.9f, 0.15f + j * 0.85f, hz + c * 0.9f, hx + s * 0.9f, 0.15f + j * 0.85f, hz - c * 0.9f, c * 0.2f, -j * 0.55f, s * 0.2f, 0.16f, ease(g * 3), 1 - smooth((g - 0.5f) * 2), DEEP, CREAM);
            }
            float a2 = a - 0.5f; print(m, cos(a2) * r * 0.64f, -0.96f, sin(a2) * r * 0.64f, cos(a2) * 0.22f, 0, sin(a2) * 0.22f, -sin(a2) * 0.28f, 0, cos(a2) * 0.28f, AMBER, left * in);
        }
        ripple(m, 0, -0.93f, 0, 0, 1, 0, r, t / 22f, GOLD);
    }

    /** Primal Beast Form: the horned, sabre-toothed head of the great beast roars over him, fangs as tall as a man burst out of the ground, and it all sinks into his body. */
    private static void primal(MagicMesh m, float t, float e, float p) {
        float up = ease(e / 0.22f), sink = smooth((e - 0.68f) / 0.32f), left = 1 - sink * sink, roar = span(e, 0.18f, 0.32f, 0.62f, 0.75f), y = mix(0.4f, 1.7f, up) - 1.5f * sink;
        PaintFigure.rest(); PaintFigure.bend(1, -0.22f * roar + 0.04f * sin(t * 3.7f) * roar, 0, 0); PaintFigure.bend(2, 0.75f * roar, 0, 0);
        GREAT.draw(m, 0.2f, y, 0, 0.054f * p * (0.5f + 0.5f * up) * (1 - 0.65f * sink), PI / 2, 0, -99, 99, 0.1f, fade(left));
        m.halo(0.3f, y + 0.3f, 0, 1.2f, 2.8f, alpha(RED, 0.7f * left * up));
        for (int i = 0, n = m.some(7, 5); i < n; i++) {                                                   // the fangs from the ground, hooked over him
            float a = i * TAU / n + 0.45f, c = cos(a), s = sin(a), h = ease(e * 4.5f - 0.3f * rnd(i, 1)) * (1 - smooth((e - 0.7f) / 0.3f)), d = 1.85f * p;
            if (h < 0.05f) continue;
            point3(m, c * d, -1.0f, s * d, -c * 0.12f * h, 1.55f * h, -s * 0.12f * h, 0.24f * h, 0.2f * h, 0.2f, 1, 5, a, 0xFF8A5A2A, 0xFFF4E4BC, 1);
            point3(m, c * (d - 0.12f * h), -1.0f + 1.45f * h, s * (d - 0.12f * h), -c * 0.65f * h, 0.95f * h, -s * 0.65f * h, 0.18f * h, 0.14f * h, 0.15f, 0.5f, 5, a, 0xFF9A7A4A, CREAM, 1);
            lick(m, c * (d + 0.25f), -0.95f, s * (d + 0.25f), c * 0.2f, 2.1f * h, s * 0.2f, 0.3f, t, i, RED, FLARE, h);
        }
        for (int o = 0; o < 2; o++) {                                                                     // the burning tail whips round him once
            float head = e * 9 + o * 0.2f, k = span(e, 0.1f, 0.25f, 0.7f, 0.9f);
            for (int j = 0; j <= 16; j++) { float f = j / 16f, a = head - f * 3.6f, q = 1.35f * p; m.point(cos(a) * q, -0.55f + 0.9f * f * f, sin(a) * q, (o == 0 ? 0.28f : 0.12f) * sin(PI * (0.1f + 0.8f * f)), alpha(o == 0 ? blend(FLARE, RED, f) : blend(CREAM, GOLD, f), k)); }
            m.ribbon(o == 0 ? RIBBON : FLAME, o == 1, 1.2f, -t * 0.09f);
        }
        ripple(m, 0, -0.93f, 0, 0, 1, 0, 3.4f * p, e * 1.6f, FLARE);
        sparks(m, 0, 0.4f, 0, 2.6f * p, clamp((e - 0.7f) / 0.3f), 24, 4, CREAM, RED);
        m.light(0, 0.2f, 0, 2.0f, FLARE, span(e, 0.68f, 0.82f, 0.86f, 1));
    }

    /** Where the bear's blow lands: three deep cuts stand in the air, stone bursts from them. */
    private static void maul(MagicMesh m, float t, float e, float p) {
        float g = ease(e / 0.22f), left = 1 - smooth((e - 0.55f) / 0.45f), s = p / 0.9f;
        for (int i = 0; i < 3; i++) { float o = (i - 1) * 0.85f * s; gash(m, -0.3f, 2.6f * s + o * 0.4f, o + 1.6f * s, 0.2f, -0.9f + o * 0.4f, o - 1.6f * s, 0.7f, 0.4f, 0, 0.42f * s, g - 0.06f * i, left, RED, GOLD); }
        clods(m, 0.2f, -0.4f, 0, 3.4f * s, e, 16, 0.24f * s, 5);
        hoop(m, 0, 0.5f, 0, 1, 0, 0, 0.5f + 2.6f * s * ease(e * 2.2f), 0.16f * (1 - e), 0.07f, 0, 20, AMBER, CREAM, 1 - smooth((e - 0.25f) / 0.35f));
        m.light(0, 0.3f, 0, 1.8f * s, GOLD, clamp(1 - e * 3.5f));
    }

    /** Rhinoceros Armor: a rhinoceros of mana stamps down over him, pillar legs beside him and horn above; then thick plates of its hide turn round him while the armour holds. */
    private static void rhino(MagicMesh m, float t, float dur, float p) {
        float drop = clamp(t / 9), stamp = clamp((t - 9) / 24f), into = smooth((t - 28) / 16), left = 1 - smooth((t - dur + 14) / 14);
        if (into < 1) {                                                                                    // broadside: horn, hump and pillar legs are all seen
            float x = 3.6f * (1 - into), y = -1.0f + 2.6f * (1 - drop * drop) + 0.6f * into;
            PaintFigure.rest(); PaintFigure.bend(1, -0.25f * (1 - drop) + 0.4f * sin(PI * clamp((t - 12) / 16f)), 0, 0);
            RHINO_FIG.draw(m, x, y, -0.2f * (1 - into), 0.118f * p * (1 - 0.8f * into), 0, 0, -99, 99, 0.1f, fade(ease(t / 4) * clamp(1 - 1.7f * into)));
            m.halo(x, y + 1.3f, 0, 1.2f, 2.8f, alpha(AMBER, 0.55f * (1 - into)));
        }
        if (t >= 9) {
            ripple(m, 0, -0.93f, 0, 0, 1, 0, 3.6f * p, stamp, GOLD);
            clods(m, 0, -0.9f, 0, 3.6f * p, stamp, 10, 0.1f, 2);
            for (int i = 0; i < 7; i++) { float a = i * TAU / 7 + 0.3f; gash(m, cos(a) * 0.9f, -0.95f, sin(a) * 0.9f, cos(a + 0.15f) * 2.8f * p, -0.95f, sin(a + 0.15f) * 2.8f * p, -sin(a) * 0.25f, 0, cos(a) * 0.25f, 0.1f, ease(stamp * 3), 1 - smooth((stamp - 0.5f) * 2), BROWN, AMBER); }
        }
        float worn = smooth((t - 32) / 14) * left;
        if (worn < 0.03f) return;
        float breathe = 0.03f * sin(t * 0.13f), out = 0.9f * (1 - worn), k = worn;
        for (int o = -1; o < 2; o += 2) {                                                                // the shoulders: three layers of thick hide, a horn stud on each
            float z = o * (0.68f + out);
            for (int j = 0; j < 3; j++) {                                                                    // domed: each layer smaller and higher, its outer edge hanging
                float y = 0.14f + 0.17f * j + breathe - 0.05f * j, zz = z - o * 0.07f * j, wx = (0.5f - 0.11f * j) * k, wz = (0.34f - 0.07f * j) * k, h = 0.13f * k;
                box(m, 0, y, zz, wx, 0, 0, 0, h, o * h * 0.45f, 0, -wz * 0.45f, o * wz, 0xFF7A5C3A, j == 2 ? 0xFFF0D8A8 : 0xFFD0AC74, k);
                box(m, 0, y - 0.15f * k - 0.15f * wz, zz + o * wz * 0.9f, wx * 1.06f, 0, 0, 0, 0.035f * k, 0, 0, 0, 0.05f * k, BROWN, AMBER, k);
            }
            point3(m, 0, 0.6f + breathe, z + o * 0.06f, -0.12f, 0.36f * k, o * 0.3f * k, 0.13f * k, 0.11f * k, 0.2f, 0.8f, 5, o, 0xFF9A8260, CREAM, k);
            box(m, 0.05f, -0.45f, o * (0.55f + out), 0.26f * k, 0, 0, 0, 0.2f * k, 0, 0, 0, 0.07f * k, 0xFF4A3420, 0xFFA88456, k);      // hip plates
        }
        box(m, 0.05f, 1.22f + breathe + out, 0, 0.34f * k, 0.05f, 0, 0, 0.09f * k, 0, 0, 0, 0.3f * k, 0xFF7A5C3A, 0xFFE0C090, k);           // the brow over his head
        point3(m, 0.25f, 1.28f + breathe + out, 0, 0.45f * k, 0.3f * k, 0, 0.2f * k, 0.16f * k, 0.2f, 1, 5, 0, 0xFF9A8260, CREAM, 1);        // and the horn
        point3(m, 0.67f, 1.56f + breathe + out, 0, 0.08f * k, 0.55f * k, 0, 0.16f * k, 0.13f * k, 0.15f, 0.5f, 5, 0, 0xFFA89270, CREAM, 1);
        for (int o = -1; o < 2; o += 2) { point3(m, -0.15f, 1.3f + out, o * 0.24f, -0.05f, 0.34f * k, o * 0.16f * k, 0.09f * k, 0.05f * k, 0.3f, 0.5f, 4, 0, 0xFF6E5034, 0xFFD8BC8A, k); }
        m.halo(0, 0.5f, 0, 0.8f, 1.5f, alpha(AMBER, 0.3f * worn));
        hoop(m, 0, -0.92f, 0, 0, 1, 0, 1.3f * p, 0.05f, 0.025f, -t * 0.03f, 28, DEEP, GOLD, worn * (0.6f + 0.4f * sin(t * 0.18f)));
    }
}
