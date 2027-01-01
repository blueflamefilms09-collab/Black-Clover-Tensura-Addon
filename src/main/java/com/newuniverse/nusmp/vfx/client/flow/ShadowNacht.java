package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.ShadowPlain.f;
import static com.newuniverse.nusmp.vfx.client.flow.ShadowSpells.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Shadow Magic, the great pages of Nacht: his four devils stand up out of the shadow, each known by its mask (orange dog, violet horse, grey cat, red rooster), and close round him. */
final class ShadowNacht {
    private ShadowNacht() {}
    private static final PaintFigure[] SLAB = {f("sh_slab0"), f("sh_slab1"), f("sh_slab2"), f("sh_slab3")}, DEVIL = {f("wg_dog"), f("wg_horse"), f("wg_cat"), f("wg_cock")};
    private static final PaintFigure HOUND = f("sh_hound");

    // ------------------------------------------------------------------ Atonement Monument
    static final float SLAM = 20, FREE = 50;
    /** How deep the tomb has been driven in: three blows, each time it lifts a little first; then it is thrown out again. */
    static float deep(float t) { float d = 0.18f * clamp(t - SLAM); for (int i = 0; i < 3; i++) { float q = t - 28 - 8 * i; d += 0.62f * clamp(q / 1.3f + 1) * clamp(q / 1.3f + 1) - 0.14f * smooth((q + 5) / 3) * (1 - smooth(q + 1.3f)); } return d * (1 - ease((t - FREE + 1) / 2)); }

    /** On one foe: a paper-flat cross lies down round its feet, hands hold it, the four arms of the cross fold up and slam shut into a horned tomb, one devil's sign on each side. Three blows drive it into the ground; then the seal breaks and it falls apart into scraps. */
    static void tomb(MagicMesh m, float t, float dur, float r) {
        float S = 0.075f * r / 1.1f * 1.25f, half = 8.2f * S, down = deep(t), open = t - FREE, spill = t - FREE - 3.4f; int first = m.quads();
        if (spill < 0) for (int k = 0; k < 4; k++) {
            float grow = ease((t - 1.5f - 0.6f * k) / 5), s0 = 10.5f + 0.7f * k, u = clamp((t - s0) / (SLAM - 0.2f * (3 - k) - s0)), up = u * u * u * 0.94f + 0.06f * smooth((t - s0) / 2) * (1 - 0.0f * u) + (u < 0.6f && u > 0 ? 0.012f * sin(t * 5 + k) : 0), o = clamp((open - 0.4f * k) / 3); if (grow <= 0) continue;
            if (t > SLAM) up = 1.035f - 0.05f * (float) Math.exp(-(t - SLAM) * 0.8f) * Math.abs(cos((t - SLAM) * 1.6f)); if (open > 0) up *= 1 - o * o;
            float yaw = k * UP + 0.22f, tip = (1 - up) * UP; PaintFigure.rest(); PaintFigure.bend(1, 0, t < SLAM + 1.2f * k || open > 1.5f ? 3.1416f : 0, 0);
            SLAB[(k + 1) % 4].draw(m, sin(yaw) * half, 0.03f + 0.004f * k - down, cos(yaw) * half, S * grow, yaw, tip, -99, 99, 0.1f, 0xFFFFFFFF);
        }
        under(m, first, 0);
        smoke(m, 0, 0, 0, 1.15f * r, 3.6f, t, m.some(14, 6), smooth(t / 5) * (1 - smooth(open / 4)), 0xFF5C86C8, 371);
        // its own shadow, long over the grass; it grows as the slabs rise
        float tall = smooth((t - 14) / 6) * (1 - smooth(open / 3)), L = (40 * S - down) * 1.25f * tall; if (L > 0.3f) { float ux = 0.45f, uz = 0.89f; dot(0, 0, 9 * S); dot(ux * L * 0.5f, uz * L * 0.5f, 8.4f * S); dot(ux * L, uz * L, 7 * S); floor(m, 0.012f, 0.05f); for (int s = -1; s <= 1; s += 2) { float bx = ux * L - uz * s * 4.6f * S, bz = uz * L + ux * s * 4.6f * S, h = 0.30f * L; dot(bx - ux * 0.1f, bz - uz * 0.1f, 2 * S); dot(bx + ux * h * 0.6f - uz * s * 0.2f, bz + uz * h * 0.6f + ux * s * 0.2f, 1.4f * S); dot(bx + ux * h, bz + uz * h - 0.1f * s, 0); floor(m, 0.012f, 0.05f); } }
        if (t < SLAM - 1) for (int k = 0; k < 3; k++) {                                // hands out of the shadow hold it down
            float u = ease((t - 5.5f - 0.8f * k) / 3), a = 0.22f + UP * k * 1.33f + 0.78f, grip = smooth((t - 9 - 0.5f * k) / 3), sink = 1.6f * smooth((t - 14) / 5); if (u <= 0) continue; first = m.quads(); PaintFigure.rest(); PaintFigure.bend(0, 0.28f * grip, 0, 0); PaintFigure.bend(1, 0.5f * grip + 0.05f * sin(t * 2 + k), 0, 0); for (int f = 0; f < 4; f++) { PaintFigure.bend(2 + 2 * f, -0.3f + 1.0f * grip, 0, (1.5f - f) * 0.14f * (1 - grip)); PaintFigure.bend(3 + 2 * f, 0.2f + 0.9f * grip, 0, 0); } PaintFigure.bend(10, 0.7f * grip, 0, -0.3f * (1 - grip));
            HAND.draw(m, sin(a) * 1.05f * r, 0.03f - sink, cos(a) * 1.05f * r, 0.075f * r, a + 3.1416f, -(1 - u) * UP, -99, 99, 0.1f, 0xFFFFFFFF); under(m, first, 0); }
        for (int b = 0; b < 4; b++) {                                                   // the slam and the three blows
            float q = t - (b == 0 ? SLAM : 20 + 8 * b), k = b == 0 ? 1 : 0.7f; if (q < 0 || q > 9) continue;
            hop(m, q, 0, 0, 0, 2.0f * r * (0.8f + 0.2f * k), 0.75f * k, m.some(b == 0 ? 10 : 6, 4), 11 + b); float far = ease(q / 3), back = smooth((q - 3) / 5);
            for (int i = 0, n = m.some(b == 0 ? 11 : 7, 5); i < n; i++) knife(m, 0, 0.018f, 0, TAU * (i + 0.8f * rnd(i, 21 + b)) / n, mix(0.6f, 0.9f, far) * r, (0.8f + (1.0f + 1.9f * rnd(i, 25 + b)) * k * far * (1 - back)) * r, 0.17f * k * (1 - 0.6f * back), 0.25f * (rnd(i, 29) - 0.5f));
        }
        if (spill >= 0) {                                                               // the seal is broken: scraps fly up, land flat and are drawn back into the ground
            hop(m, spill, 0, 0, 0, 2.0f * r, 0.5f, m.some(7, 4), 41); float in = smooth((spill - 3) / 3.4f);
            for (int i = 0, n = m.some(34, 16); i < n; i++) { float a = 0.22f + UP * (i % 4) + 0.5f * (rnd(i, 42) - 0.5f), D = (0.7f + 2.6f * rnd(i, 43)) * r * (1 + 0.25f * ease(spill / 4)) * (1 - in), hi = Math.max(0.03f, (0.5f + 1.5f * rnd(i, 44)) * sin(3.1416f * clamp(spill / (3 + 1.5f * rnd(i, 45))))), flat = hi < 0.05f ? 0 : 1; scrap(m, sin(a) * D, hi, cos(a) * D, (0.22f + 0.40f * rnd(i, 46)) * r * (1 - in), i + spill * 0.4f * flat, flat * (spill * 0.8f + i)); }
            patch(m, 0, 0.016f, 0, 1.3f * r * (1 - in), 47); }
    }
    /** At the caster: their own shadow runs out in long blades to everyone round, and comes back. */
    static void call(MagicMesh m, float t, float dur, float r) {
        float out = ease((t - 3) / 5), back = smooth((t - 17) / 9), y = -0.965f; patch(m, 0, y, 0, 1.25f * smooth(t / 4) * (1 - smooth((t - 22) / 7)), 51); if (t < 3) return;
        for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = TAU * (i + 0.7f * rnd(i, 52)) / n; knife(m, 0, y + 0.002f, 0, a, 0.5f, 0.6f + (1.5f + 1.2f * rnd(i, 53)) * r * out * (1 - back), (0.16f + 0.20f * rnd(i, 54)) * (1 - 0.5f * back), 0.35f * (rnd(i, 55) - 0.5f)); }
        float up = ease((t - 6) / 3) * (1 - smooth((t - 18) / 6)); int first = m.quads();      // and where they end thorns stand up all round
        for (int i = 0, n = m.some(16, 10); i < n; i++) { float a = TAU * (i + 0.6f * rnd(i, 57)) / n, D = (1.7f + 0.9f * rnd(i, 58)) * r; spike(m, cos(a) * D, sin(a) * D, a, (1.5f + 1.7f * rnd(i, 59)) * up); }
        for (int i = first * 12 + 1; i < m.quads() * 12; i += 3) m.pos[i] += y;
        hop(m, t - 5, 0, y, 0, 1.4f, 0.4f, m.some(6, 3), 56);
    }

    /** One end of the way, the same at both: a tall horned shadow stands up out of the pool, its coat opens like a door, scraps fly, and it lies down again as a plain long shadow. */
    static void gate(MagicMesh m, float t, float dur, float r) {
        float k = r / 1.4f, up = clamp(t / 3), door = ease((t - 3) / 4), lie = clamp((t - 13) / 5), gone = smooth((t - 23) / 6), away = smooth((t - 22) / 7); int first = m.quads(); boolean own = len(m.eye(0), m.eye(1) - 1.6f, m.eye(2)) < 0.8f; up = 1 - (1 - up) * (1 - up) * (1 - up) * cos(up * 4.2f); lie *= lie;
        patch(m, 0, 0.012f, 0, 1.5f * k * ease(t / 4) * (1 - away), 61); smoke(m, 0, 0, 0, 1.3f * k, 3.4f, t, m.some(18, 8), smooth(t / 3) * (1 - away), 0xFF5C86C8, 361);
        if (!own && gone < 1) { PaintFigure.rest(); PaintFigure.bend(2, 0, -1.75f * door * (1 - lie), 0); PaintFigure.bend(3, 0, 1.75f * door * (1 - lie), 0); PaintFigure.bend(1, 0.12f * sin(t * 0.9f) * (1 - lie), 0, 0); LORD.draw(m, mix(-0.35f, 0, lie), 0.04f, 0, 0.066f * k * (1 - gone), UP, -(1 - up) * UP - lie * UP, -99, 99, 0.1f, 0xFFFFFFFF); under(m, first, 0); }
        for (int i = 0, n = m.some(9, 5); i < n; i++) knife(m, 0, 0.014f, 0, TAU * (i + 0.7f * rnd(i, 62)) / n, 0.7f * k, (0.8f + (0.8f + 1.5f * rnd(i, 63)) * ease(t / 4) * (1 - smooth((t - 9) / 9))) * k, 0.15f, 0.3f * (rnd(i, 64) - 0.5f));
        hop(m, t - 1, 0, 0, 0, 2.0f * k, 0.5f, m.some(9, 4), 65); float q = t - 3;
        if (q > 0 && q < 11) for (int i = 0, n = m.some(26, 12); i < n; i++) { int s = i % 2 == 0 ? 1 : -1; float o = ease(q / 6), a = (rnd(i, 66) - 0.4f) * 1.6f, D = 0.8f + (0.6f + 2.4f * rnd(i, 67)) * o, y = Math.max(0.03f, 0.4f + 2.6f * rnd(i, 68) + 0.12f * q - 0.05f * q * q); if (own && D < 1.5f) continue; scrap(m, 0.3f + sin(a) * D, y, s * cos(a) * D, (0.14f + 0.26f * rnd(i, 69)) * (1 - smooth((q - 6) / 5)), i + q * 0.3f, i + q * 0.5f); }
        if (own && t < 7) ShadowEyes.lip(m, 0, 0, mix(2.4f, -0.2f, smooth((t - 0.5f) / 5.5f)));
    }

    // ------------------------------------------------------------------ Unite Mode: Canis
    /** One hound of the pack: flat 1 = lies on the ground as a shadow, 0 = stands. */
    static void hound(MagicMesh m, float x, float z, float S, float yaw, float flat, float step, float jaw) {
        PaintFigure.rest(); float w = sin(step), v = sin(step + 1.3f); PaintFigure.bend(0, 0.06f * w, 0, flat * UP); PaintFigure.bend(1, -0.1f * w, 0, 0); PaintFigure.bend(2, jaw, 0, 0); PaintFigure.bend(3, -0.75f * w, 0, 0); PaintFigure.bend(4, 0.5f + 0.4f * w, 0, 0); PaintFigure.bend(5, -0.75f * v, 0, 0); PaintFigure.bend(6, 0.5f + 0.4f * v, 0, 0); PaintFigure.bend(7, 0.75f * v, 0, 0); PaintFigure.bend(8, 0.45f - 0.4f * v, 0, 0); PaintFigure.bend(9, 0.75f * w, 0, 0); PaintFigure.bend(10, 0.45f - 0.4f * w, 0, 0); PaintFigure.bend(11, 0.2f * v, 0.25f * w * (1 - flat), 0);
        HOUND.draw(m, x, 0.04f + 0.05f * Math.abs(w) * (1 - flat) - 14 * S * flat, z, S, yaw, 0, -99, 99, 0.1f, 0xFFFFFFFF);
    }
    /** The devil is shut round its wearer: the ground jumps, blades run out, scraps fly. */
    static void snap(MagicMesh m, float q, boolean own, float hard) {
        if (q > 0 && q < 12) {
            hop(m, q, 0, 0, 0, 2.6f * hard, 0.8f * hard, m.some(12, 6), 82); float o = ease(q / 3), back = smooth((q - 3) / 6);
            for (int i = 0, n = m.some(12, 6); i < n; i++) knife(m, 0, 0.02f, 0, TAU * (i + 0.8f * rnd(i, 83)) / n, 0.7f, 0.8f + (1.4f + 2.2f * rnd(i, 84)) * o * (1 - back), 0.2f * (1 - 0.6f * back), 0.3f * (rnd(i, 85) - 0.5f));
            for (int i = 0, n = m.some(22, 10); i < n; i++) { float a = TAU * rnd(i, 86), D = 0.7f + 2.2f * ease(q / 7) * rnd(i, 87), y = Math.max(0.03f, 0.6f + 1.6f * rnd(i, 88) + 0.15f * q - 0.03f * q * q); if (own && D < 1.5f) continue; scrap(m, cos(a) * D, y, sin(a) * D, (0.14f + 0.28f * rnd(i, 89)) * (1 - smooth((q - 5) / 6)), i + 0.3f * q, i + 0.4f * q); } }
    }
    /** n hounds of the pack round the feet. */
    static void pack(MagicMesh m, float t, float q, float end, int n) {
        for (int i = 0; i < n && q > 0; i++) {                                          // the pack: out of the feet, once round, then down again as shadows; one after the other stands up for a while
            float s = q - 1 - 1.2f * i, out = ease(s / 7), in = smooth(end / 8), a0 = TAU * i / n + 0.7f; if (s <= 0 || in >= 1) continue;
            float a = a0 + 0.085f * Math.min(s, 34) + 0.030f * Math.max(0, s - 34), D = (0.6f + (2.35f + 0.35f * (i % 2)) * out) * (1 - in), turn = (t * 0.0125f + i * 0.25f) % 1, up = s < 26 ? smooth((s - 1) / 3) : Math.max(1 - smooth((s - 26) / 4), smooth(turn / 0.06f) * (1 - smooth((turn - 0.30f) / 0.06f)) * smooth((s - 40) / 6)); up *= 1 - smooth(end / 3);
            if (i > 1 && s > 34 && up < 0.02f) continue; float fast = s < 34 ? 1.15f * s : 39 + 0.42f * (s - 34); hound(m, cos(a) * D, sin(a) * D, 0.058f * smooth(s / 2) * (1 - 0.6f * in), out < 0.9f && s < 7 ? UP - a : -a, 1 - up, fast + i, 0.25f + 0.2f * sin(t * 0.9f + i)); }
    }
    /** The end: everything comes off as scraps. */
    static void fall(MagicMesh m, float end) {
        if (end > 4 && end < 14) for (int i = 0, n = m.some(16, 8); i < n; i++) { float a = TAU * rnd(i, 91), k = (end - 4) / 10, D = (0.4f + 0.9f * rnd(i, 92)) * (1 - 0.6f * k); scrap(m, cos(a) * D, Math.max(0.03f, 1.7f * rnd(i, 93) * (1 - k * k * 1.6f)), sin(a) * D, 0.22f * (1 - smooth(k)), i + end * 0.2f, i + end * 0.3f); }
    }

    // ------------------------------------------------------------------ the other forms of Unite Mode
    /** One devil as a giant of flat paper. tip -1 = lies on its back behind its foot, 0 = stands, 1 = lies on its face; raise = arms out to the sides and up, reach = arms to the front. */
    static void devil(MagicMesh m, int kind, float x, float y, float z, float S, float yaw, float tip, float raise, float reach, float jaw) { devil(m, kind, x, y, z, S, yaw, tip, raise, reach, jaw, 0xFFFFFFFF); }
    private static void devil(MagicMesh m, int kind, float x, float y, float z, float S, float yaw, float tip, float raise, float reach, float jaw, int tone) {
        PaintFigure.rest(); PaintFigure.bend(1, 0.10f * reach, 0, 0); PaintFigure.bend(2, 0.5f * jaw, 0, 0); PaintFigure.bend(3, -reach, 0, -raise); PaintFigure.bend(5, -reach, 0, raise); PaintFigure.bend(4, -0.35f * reach, 0, 0.35f * raise); PaintFigure.bend(6, -0.35f * reach, 0, -0.35f * raise);
        PaintFigure.bend(7, 0.12f * sin(raise * 3), 0.25f * sin(raise * 5 + reach), 0); PaintFigure.bend(8, 0, 0.5f - 0.35f * raise, 0); PaintFigure.bend(9, 0, -0.5f + 0.35f * raise, 0);
        DEVIL[kind].draw(m, x, y, z, S, yaw, tip * UP, -99, 99, 0.1f, tone);
    }
    static final int[][] WHO = {{0}, {1}, {2}, {3}, {0, 2}, {0, 1}};
    /** Three parallel cuts of a cat's hand through the air in front of the body, from the side s. */
    static void cuts(MagicMesh m, float q, int s) {
        if (q <= 0 || q > 6) return; float far = ease(q / 1.6f), thin = 1 - smooth((q - 1.5f) / 4.5f);
        for (int k = 0; k < 3; k++) for (int o = 0; o < 2; o++) { for (int i = 0; i <= 6; i++) { float f = i / 6f * far, a = -1.15f + 2.3f * f, x = 0.55f + 0.85f * cos(a), z = s * (-1.5f + 3.0f * f), y = 2.5f - 0.36f * k - 1.7f * f, w = (0.10f - 0.018f * k) * sin(3.1416f * i / 6f) * thin; int c = o == 0 ? PALE : INK; float e = o == 0 ? 0.030f * thin * sin(3.1416f * i / 6f) : 0; m.node(x + o * 0.004f, y - w, z, 0.5f, 0.5f, c); m.node(x + o * 0.004f, y + w + e, z, 0.5f, 0.5f, c); } m.net(SOFT, false, 2); }
    }
    /** The devil's shadow lies behind the caster, stands up, does what is its own and shuts round them: the horse comes down with both hooves, the cat cuts across, the rooster folds its wings. Two devils come from both sides at once. */
    static void unite(MagicMesh m, int form, float t, float dur) {
        float end = t - (dur - 14), bite = SHUT, q = t - bite; boolean own = len(m.eye(0), m.eye(1) - 1.6f, m.eye(2)) < 0.7f, horse = form == 1 || form == 5; int[] who = WHO[form]; int two = who.length - 1;
        patch(m, 0, 0.012f, 0, (0.75f + 0.55f * smooth((t - 3) / 6) * (1 - 0.8f * smooth((q - 3) / 8))) * (horse ? 1.25f : 1) * smooth(t / 3) * (1 - smooth((end - 4) / 9)), 81 + form);
        float up = clamp((t - 8.5f) / 6), in = clamp((q + 2.4f) / 2.4f), left = q > 0 ? 1 - smooth(q / 1.6f) : 1, stay = smooth((q - 6) / 6) * (1 - smooth(end / 6)); up = 1 - (1 - up) * (1 - up) * (1 - up) * cos(up * 3.8f); in *= in;
        for (int k = 0; k <= two; k++) {
            int kind = who[k]; float sd = two == 0 ? 0 : k == 0 ? 1 : -1, act = smooth((t - 14.5f) / 3.5f), w = 0.06f * sin(t * 0.9f + k);
            if (left > 0.02f && t > 2 && !(own && (in > 0.7f || up < 0.8f && t > 8.5f))) {
                float S = (form == 0 ? 0.084f : 0.080f) * smooth((t - 2) / 5) * left * (1 - 0.35f * in * two), raise = (kind == 0 ? 0.7f : kind == 1 ? 2.35f : kind == 2 ? 1.35f : 1.55f) * act, reach = (kind == 3 ? 1.45f : 1.15f) * in; raise = mix(raise, kind == 2 ? -0.55f : kind == 3 ? -0.15f : 0.05f, in);
                int first = m.quads(); devil(m, kind, mix(-1.75f, -0.75f, in), 0.045f + 0.35f * Math.abs(w) * act, sd * mix(2.0f, 0.7f, in), S, UP + sd * mix(0.35f, 0.75f, in), -(1 - up) + 0.24f * in - (kind == 1 ? 0.12f * act * (1 - in) : 0), raise + w, reach, act); under(m, first, 0);
            }
            float cast = smooth((t - 9.5f) / 5) * (1 - smooth((q + 1.5f) / 3));              // and its shadow falls over the caster onto the ground ahead
            if (cast > 0.02f) devil(m, kind, 1.7f, 0.03f, sd * mix(1.5f, 0.9f, in), 0.070f * cast, -UP - sd * 0.20f * (1 - in), -1, kind == 1 ? 2.2f * act * (1 - in) : 0.9f + w, 0, 0, 0xFF0A0A10);
            if (stay > 0.02f) devil(m, kind, -0.15f, 0.045f + 0.01f * k, 0.1f * sd, 0.036f * stay, UP + (two == 0 ? 0.25f : sd * 0.55f) + 0.06f * sin(t * 0.09f + k), -1, 0.5f + 0.35f * sin(t * 0.13f + k), 0, 0, 0xFF16161E);
            if (kind == 2) { cuts(m, t - 20.3f, 1); cuts(m, t - 22.1f, -1); }
            if (q > 4 && kind == 1) { float b = (q - 4) % 30; if (b < 9 && end < 0) { hop(m, b, 0, 0, 0, 1.6f, 0.28f, m.some(6, 3), 101); for (int i = 0, n = m.some(8, 4); i < n; i++) knife(m, 0, 0.02f, 0, TAU * (i + 0.8f * rnd(i, 102)) / n, 0.6f, 0.7f + 1.5f * rnd(i, 103) * ease(b / 3) * (1 - smooth((b - 3) / 6)), 0.11f, 0.3f); } }    // the ground feels the weight
            if (q > 4 && kind == 2 && end < 6) for (int i = 0; i < 4; i++) {            // eyes open in the ground here and there and shut again
                float b = frac(t * 0.018f + i * 0.27f), turn = (float) Math.floor(t * 0.018f + i * 0.27f), a = TAU * rnd(i + (int) turn * 7, 104), D = 1.7f + 1.3f * rnd(i + (int) turn * 5, 105), open = smooth(b * 8) * (1 - smooth((b - 0.62f) / 0.12f)); if (open < 0.03f || b > 0.75f) continue; float ex = cos(a) * D, ez = sin(a) * D; patch(m, ex, 0.02f, ez, 0.42f * smooth(open * 2), 106 + i);
                for (int s = -1; s <= 1; s += 2) { float cx = ex - sin(a) * 0.15f * s, cz = ez + cos(a) * 0.15f * s, wx = -sin(a) * 0.11f, wz = cos(a) * 0.11f, hx = cos(a) * 0.055f * open, hz = sin(a) * 0.055f * open; m.node(cx - wx, 0.035f, cz - wz, 0.5f, 0.5f, 0xFFA6F06A); m.node(cx - hx, 0.035f, cz - hz, 0.5f, 0.5f, 0xFFA6F06A); m.node(cx + hx, 0.035f, cz + hz, 0.5f, 0.5f, 0xFFA6F06A); m.node(cx + wx, 0.035f, cz + wz, 0.5f, 0.5f, 0xFFA6F06A); m.net(SOFT, false, 2); } }
            if (q > 2 && kind == 3) for (int i = 0, n = m.some(12, 6); i < n; i++) {    // paper feathers sail down round the wearer
                float b = frac((q - 2) * 0.022f + rnd(i, 111)), a = TAU * rnd(i, 112) + b * 1.4f, D = 0.9f + 1.5f * rnd(i, 113); if (q < 40 && (q - 2) * 0.022f + rnd(i, 111) < 1 && q < 6) continue; if (own && cos(a) > 0.5f) continue; feather(m, cos(a) * D, 2.5f * (1 - b) + 0.03f, sin(a) * D, 0.42f * smooth(b * 6) * smooth((1 - b) * 6) * (1 - smooth(end / 8)), a + 0.6f * sin(b * 14 + i), 0.7f * cos(b * 14 + i)); }
        }
        float dark = smooth((t - 4) / 8) * (1 - smooth((q - 6) / 14)); gloom(m, 0, 0, 0, 6.2f, t, dark, m.some(14, 8));
        for (int k = 0; k <= two; k++) smoke(m, q > 0 ? 0 : -1.4f * (1 - in), 0, (two == 0 ? 0 : k == 0 ? 1 : -1) * mix(1.6f, 0, in), q > 0 ? 0.95f : 1.7f, q > 0 ? 2.3f : 4.4f, t + 40 * k, m.some(two == 0 ? 20 : 12, 6), q > 0 ? 0.75f * (1 - smooth(end / 10)) : smooth((t - 5) / 6), GLINT[who[k]], 311 + 20 * who[k]);
        snap(m, q, own, horse ? 1.35f : 1); if (who[0] == 0) pack(m, t, q, end, form == 0 ? 4 : 2); fall(m, end);
    }
    /** A long blade of a feather, cut from paper. */
    static void feather(MagicMesh m, float x, float y, float z, float l, float a, float b) {
        if (l < 0.03f) return; float ux = cos(a) * cos(b), uy = sin(b), uz = sin(a) * cos(b), vx = -sin(a), vz = cos(a);
        for (int o = 0; o < 2; o++) { for (int i = 0; i <= 3; i++) { float f = i / 3f - 0.5f, w = l * (i == 0 ? 0.03f : i == 1 ? 0.17f : i == 2 ? 0.15f : 0); m.node(x + ux * f * 2 * l - vx * (w + (o == 0 ? 0.02f : 0)), y + uy * f * 2 * l + o * 0.004f, z + uz * f * 2 * l - vz * (w + (o == 0 ? 0.02f : 0)), 0.5f, 0.5f, o == 0 ? PALE : INK); m.node(x + ux * f * 2 * l + vx * w, y + uy * f * 2 * l + o * 0.004f, z + uz * f * 2 * l + vz * w, 0.5f, 0.5f, o == 0 ? PALE : INK); } m.net(SOFT, false, 2); }
    }

    // ------------------------------------------------------------------ Walpurgis Night
    /** Where each devil stands: the middle in front stays free. */
    static final float[] PLACE = {0.60f, -0.60f, 2.30f, -2.30f};
    static final int[] TURN = {0, 3, 1, 2};
    /** The whole field turns to shadow and the four devils stand up out of it, one after the other. Every ten ticks one of them strikes; then all four strike together, fall on their faces over the field and tear. */
    static void walpurgis(MagicMesh m, float t, float dur, float r) {
        float R = 0.93f * r, S = 0.0108f * r, end = t - (dur - 12), grow = ease((t - 2) / 9), shrink = smooth((end - 3) / 8); boolean own = len(m.eye(0), m.eye(1) - 1.6f, m.eye(2)) < 0.7f;
        field(m, 1.06f * r * grow * (1 - shrink)); patch(m, 0, 0.022f, 0, 1.15f * smooth(t / 4) * (1 - shrink), 120);
        for (int k = 0; k < 4; k++) {
            int n = TURN[k]; float a = PLACE[k], c = cos(a), s = sin(a), born = 6 + 2.6f * n, up = clamp((t - born - 2) / 6); if (t < born || end > 4.2f) continue; up = 1 - (1 - up) * (1 - up) * (1 - up) * cos(up * 3.8f);
            float hit = -99; for (int p = 0; p < 7; p++) if (p < 4 ? p == n : p > 3) { float h = 30 + 10 * p; if (p > 4 && p < 6 && (n + p) % 2 == 0) continue; if (t > h - 7) hit = t - h; }
            float lift = hit > -7 && hit < 0 ? smooth((hit + 7) / 4) * (1 - clamp((hit + 1.6f) / 1.6f)) : 0, blow = hit > -1.6f && hit < 8 ? clamp((hit + 1.6f) / 1.6f) * (1 - smooth((hit - 2) / 6)) : 0, drop = clamp(end / 3.6f), sway = 0.05f * sin(t * 0.23f + 2 * k); drop *= drop;
            int first = m.quads(); devil(m, n, c * R, 0.05f, s * R, S * smooth((t - born) / 3), (float) Math.atan2(-c, -s), -(1 - up) + 0.02f * sway + 0.30f * blow - 0.07f * lift + (1 - 0.30f * blow) * drop, mix(0.35f + sway, n == 1 ? 2.35f : n == 3 ? 1.7f : 1.3f, lift) * (1 - blow) + 0.05f, 1.25f * blow, lift + 0.4f * blow); under(m, first, 0);
            if (hit >= 0 && hit < 10) { float x = c * 0.48f * r, z = s * 0.48f * r, o = ease(hit / 3), back = smooth((hit - 3) / 6); hop(m, hit, x, 0, z, 2.3f, 0.9f, m.some(6, 3), 122 + k); for (int i = 0, w = m.some(7, 4); i < w; i++) { float b = TAU * (i + 0.8f * rnd(i, 126 + k)) / w; spike(m, x + cos(b) * (0.5f + 0.9f * o), z + sin(b) * (0.5f + 0.9f * o), b, (0.7f + 1.4f * rnd(i, 130 + k)) * o * (1 - back)); } }
        }
        gloom(m, 0, 0, 0, 1.12f * r, t, grow * (1 - shrink), m.some(16, 9));
        for (int k = 0; k < 4; k++) smoke(m, cos(PLACE[k]) * R, 0, sin(PLACE[k]) * R, 0.24f * r, 0.62f * r, t + 31 * k, m.some(9, 4), smooth((t - 6 - 2.6f * TURN[k]) / 5) * (1 - shrink), GLINT[TURN[k]], 331 + 10 * k);
        snap(m, t - 18, own, 1);
        float all = t - 90; if (all > 0 && all < 9) { for (int i = 0, n = m.some(26, 12); i < n; i++) { float a = TAU * rnd(i, 141), D = (0.18f + 0.75f * rnd(i, 142)) * r, y = Math.max(0.04f, (0.6f + 2.2f * rnd(i, 143)) * sin(3.1416f * clamp(all / 7))); if (own && D < 1.8f) continue; scrap(m, cos(a) * D, y, sin(a) * D, (0.3f + 0.55f * rnd(i, 144)) * (1 - smooth((all - 4) / 5)), i + 0.3f * all, i + 0.4f * all); } hop(m, all, 0, 0, 0, 0.62f * r, 1.1f, m.some(12, 6), 145); }
    }
    /** A blade of shadow that stands out of the ground, leaning the way a: two flat faces and one pale edge. */
    static void spike(MagicMesh m, float x, float z, float a, float h) {
        if (h < 0.05f) return; float c = cos(a), s = sin(a), w = 0.10f + 0.10f * h;
        for (int o = 0; o < 2; o++) { float e = o == 0 ? 0.035f : 0; int col = o == 0 ? PALE : INK; m.node(x + s * (w + e), 0.02f, z - c * (w + e), 0.5f, 0.5f, col); m.node(x - s * w, 0.02f, z + c * w, 0.5f, 0.5f, col); m.node(x + c * 0.18f * h + s * (0.6f * w + e), 0.55f * h, z + s * 0.18f * h - c * (0.6f * w + e), 0.5f, 0.5f, col); m.node(x + c * 0.18f * h - s * 0.6f * w, 0.55f * h, z + s * 0.18f * h + c * 0.6f * w, 0.5f, 0.5f, col); m.node(x + c * 0.5f * h, h + e, z + s * 0.5f * h, 0.5f, 0.5f, col); m.node(x + c * 0.5f * h, h, z + s * 0.5f * h, 0.5f, 0.5f, col); m.net(SOFT, false, 2); }
    }
}
