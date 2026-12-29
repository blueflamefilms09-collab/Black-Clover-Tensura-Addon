package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;
import static com.newuniverse.nusmp.vfx.client.follower.magic.TreeBModels.*;

/**
 * The second eleven attacks of the World-Tree Guardian: a grove of old trees, a stag of living wood, a bough, thorns, a small cliff with waterfalls, an angry seed, a taproot, a whole tree, the river with its old things, a leaf full of
 * rain and the year ring of the hardest winter. Every one has its own things, modelled in Blender ({@link TreeBModels}) and painted on one sheet; round them flow leaves, earth, water and snow. Only Taproot Eruption opens with a sigil.
 * Nothing is allocated while drawing. Render thread only.
 */
final class TreeBMoves {
    private static final int WHITE = 0xFFFFFFFF, MOSS = 0xFF6E8F2E, LEAFY = 0xFF86C04A, LIME = 0xFFD2EA82, GOLD = 0xFFF0C75C, EARTH = 0xFF7A5534, DUST = 0xFFB89A72, DARK = 0xFF2E2016, DEEP = 0xFF1C7F9E, WATER = 0xFF4FC6DE, FOAM = 0xFFE4FBFF, FROST = 0xFFBFE6FA, SICK = 0xFFB4C43A;
    private static final int KIT = KIT_TREEB, MATTE = 0, METAL = 1, GLOW = 3, LEAFS = 4;
    private static final float TAU = 6.2832f, PI = 3.1416f;

    private TreeBMoves() {}

    static final java.util.Set<String> MOVES = java.util.Set.of("wtree_grove_without_axes", "wtree_antler_charge", "wtree_falling_bough", "wtree_thornwood_volley", "wtree_shoulder_falls", "wtree_grudge_seed", "wtree_taproot_eruption", "wtree_crownfall",
            "wtree_flood_of_ages", "wtree_first_rain", "wtree_ring_of_winter");

    static boolean draw(String move, MagicMesh m, float t) {
        now = t;
        switch (move) {
            case "wtree_grove_without_axes" -> grove(m, t);
            case "wtree_antler_charge" -> stag(m, t);
            case "wtree_falling_bough" -> bough(m, t);
            case "wtree_thornwood_volley" -> thorns(m, t);
            case "wtree_shoulder_falls" -> falls(m, t);
            case "wtree_grudge_seed" -> seed(m, t);
            case "wtree_taproot_eruption" -> taproot(m, t);
            case "wtree_crownfall" -> crownfall(m, t);
            case "wtree_flood_of_ages" -> flood(m, t);
            case "wtree_first_rain" -> rain(m, t);
            case "wtree_ring_of_winter" -> winter(m, t);
            default -> { return false; }
        }
        return true;
    }

    /** Rises over its height a little, then settles. */
    private static float back(float x) { x = clamp(x) - 1; return 1 + 2.4f * x * x * x + 1.4f * x * x; }

    // ------------------------------------------------------------------ Grove Without Axes
    private static final Props.Model[] TREES = {HOLLOW, OAK, BIRCH, WILLOW, YEW, OAK, WILLOW};
    /** Where each stands (angle, distance), its size and how much later it comes. */
    private static final float[] GROVE = {0.12f, 11.2f, 1.18f, 2, 1.02f, 11.0f, 1.15f, 5, 1.98f, 11.4f, 1.02f, 7, 2.78f, 10.8f, 1.20f, 3, 3.72f, 11.6f, 0.98f, 6, 4.60f, 11.0f, 1.10f, 0, 5.42f, 11.2f, 1.12f, 4};
    private static final float[] AXES = {1.9f, 4.6f, 0.5f, -3.4f, 5.6f, 2.2f, 5.6f, -1.6f, 4.0f, -4.6f, -2.8f, 1.2f, 1.0f, -5.4f, 5.4f};

    /** Rusty axes stand in the grass. Round them seven very old trees come up at the edge, each of another kind, lean in until their crowns touch, and the axes crumble into moss. Ferns and mist fill the ground; then all sinks back. */
    private static void grove(MagicMesh m, float t) {
        if (t <= 0 || t >= 90) return;
        float gone = clamp((t - 72) / 15);
        for (int k = 0; k < 7; k++) {
            float a = GROVE[k * 4], r = GROVE[k * 4 + 1], up = clamp((t - 3 - GROVE[k * 4 + 3]) / 17), g = back(up), out = smooth((gone * 1.35f - 0.05f * k)), x = sin(a) * r, z = cos(a) * r, lean = 0.13f * back((t - 22 - k * 0.4f) / 8) * (1 - out);
            if (up <= 0 || out >= 1) continue;
            float s = GROVE[k * 4 + 2];
            turn(x, -9.5f * s * (1 - g) - 5f * out, z, a + PI, lean + 0.02f * sin(t * 1.9f + k) * (1 - up) * 3, 0.012f * sin(t * 0.09f + k), s * (0.72f + 0.28f * g)); sway = 0.07f; seen = 1 - smooth((out - 0.35f) / 0.65f); light = MOSS; hot = 0.25f * out;
            show(m, TREES[k]);
            for (int i = 0; i < 3; i++) puff(m, x + 1.9f * sin(i * 2.1f + k), 0.5f, z + 1.9f * cos(i * 2.1f + k), 1.3f, (t - 3 - GROVE[k * 4 + 3] - i * 3.2f) / 15, k * 3 + i, DUST, 0.8f);
        }
        // the axes and the moss that takes them
        for (int k = 0; k < 5; k++) {
            float x = AXES[k * 3], z = AXES[k * 3 + 1], up = back((t - 0.4f * k) / 4), eaten = clamp((t - 14 - 2.2f * k) / 9), fade = smooth((gone - 0.1f) / 0.6f);
            if (t < 0.4f * k) continue;
            if (eaten < 1) { grow(x, 1.5f * up - 1.5f + 0.95f, z, sin(AXES[k * 3 + 2]) * 0.38f, -1, cos(AXES[k * 3 + 2]) * 0.38f, AXES[k * 3 + 2], 1.25f); hinge(0.35f, 1.42f, 0); oy -= 0.70f; seen = 1 - smooth(eaten * 1.1f - 0.1f); light = MOSS; hot = 0.9f * eaten; show(m, AXE); }
            if (eaten > 0 && fade < 1) { turn(x, 0.02f, z, k * 1.7f, 0, 0, 1.15f * back(eaten) * (1 - 0.6f * fade)); stretch(1.2f, 0.85f, 1.2f); seen = 1 - fade; show(m, MOUND); leaves(m, x, 0.8f, z, 1.0f, 1.0f, (t - 15 - 2.2f * k) / 16, 5, k + 60, 0.13f); }
        }
        for (int k = 0, n = m.some(16, 6); k < n; k++) {
            float a = k * 2.39996f, r = 3.2f + 5.6f * rnd(k, 5), up = back((t - 15 - 9 * rnd(k, 6)) / 8), s = (0.9f + 0.7f * rnd(k, 7)) * up * (1 - gone);
            if (t < 15 + 9 * rnd(k, 6) || s <= 0.05f) continue;
            turn(sin(a) * r, 0, cos(a) * r, k, 0, 0, s); sway = 0.04f; show(m, FERN);
        }
        // mist between the trunks, slow light that falls through the crowns
        float on = span(t, 12, 30, 66, 84);
        for (int k = 0, n = m.some(15, 7); k < n && on > 0; k++) { float a = TAU * k / n + t * 0.003f * (k % 2 == 0 ? 1 : -1), r = 6.5f + 3.6f * rnd(k, 8); m.sprite(SMOKE, false, sin(a) * r, 0.55f + 0.2f * sin(t * 0.06f + k), cos(a) * r, 1.9f + 0.6f * rnd(k, 9), k + t * 0.004f, alpha(0xFFC9DCB0, 0.50f * on)); }
        float beam = span(t, 27, 36, 64, 78);
        for (int k = 0; k < 5 && beam > 0; k++) { float a = 0.6f + k * 1.257f, x = sin(a) * 4.6f, z = cos(a) * 4.6f; m.point(x * 1.75f, 9.4f, z * 1.75f, 0.35f, alpha(LIME, 0)); m.point(x * 1.45f, 6.5f, z * 1.45f, 0.75f, alpha(LIME, 0.34f * beam)); m.point(x, 0.05f, z, 1.25f, alpha(LIME, 0.10f * beam)); m.ribbon(SOFT, true, 0, 0.5f); }
        // the stroke: the wood closes, and a gust of leaves runs in from the edge
        dust(m, 0, 0, 10.4f, 3.6f, 1.15f, (t - 25.5f) / 15, 22, 21, DUST);
        float e = (t - 25) / 26;
        if (e > 0 && e < 1) for (int k = 0, n = m.some(40, 16); k < n; k++) { float f = clamp(e * 1.4f - 0.4f * rnd(k, 31)), a = k * 2.39996f + 1.5f * f, r = mix(10.8f, 2.6f, ease(f)); if (f > 0 && f < 1) m.sprite(LEAF, false, sin(a) * r, 0.4f + 3.2f * rnd(k, 32) * (1 - f) + 0.5f * sin(f * 9 + k), cos(a) * r, 0.24f + 0.12f * rnd(k, 33), t * 0.3f + k, alpha(k % 4 == 0 ? GOLD : LEAFY, sin(PI * f))); }
    }

    // ------------------------------------------------------------------ Antler Charge
    private static final float RUN = 12;
    private static float ran(float t) { float u = 1 - clamp((t - 6.2f) / 11); return RUN * (1 - u * u); }

    /** The head of a great stag grows out of bark and leaves before him, bows its crown and runs down the lane; at the end it throws the antlers up. Behind it stay hoof prints in which moss and daisies stand. */
    private static void stag(MagicMesh m, float t) {
        if (t >= 38) return;
        float b = ran(t), born = back(t / 6.5f), run = span(t, 6, 8, 14, 18), low = smooth((t - 3.8f) / 3.4f) * (1 - smooth((t - 15.5f) / 3.4f)), toss = span(t, 16, 19.5f, 21, 27), out = clamp((t - 24) / 12), step = t * 1.05f;
        // the track
        for (int k = 0; k < 9; k++) {
            float d = 0.6f + 1.5f * k, at = 6.2f + 11 * (1 - (float) Math.sqrt(Math.max(0, 1 - Math.min(1, d / RUN)))), g = back((t - at) / 4), end = smooth((t - 25 - k * 0.7f) / 7), x = k % 2 == 0 ? 0.62f : -0.62f;
            if (t < at || d > RUN + 0.5f || end >= 1) continue;
            turn(x, 0.01f - 0.1f * end, d - b, 0, 0, 0, 1.75f * g * (1 - 0.3f * end)); seen = 1 - end; show(m, HOOF);
            puff(m, x, 0.35f, d - b, 0.75f, (t - at) / 9, k, DUST, 0.85f); if (k % 2 == 0) thrown(m, SOD, x, d - b, k * 1.9f, 0, 1.1f, 1.1f, (t - at) / 9, 0.34f, k);
        }
        // through the runner's own eyes it runs further ahead and lower, without its mane, so that he sees where he goes
        float own = 1 - smooth((len(m.eye(0), m.eye(1) - 1.6f, m.eye(2)) - 0.9f) / 0.9f);
        if (out < 1) {
            float s = 1.12f * born * (1 - 0.15f * own), y = 1.12f + 0.10f * sin(step * 2) * run + 0.35f * toss * (1 - own) - 0.45f * own, z = 2.35f + 0.45f * low + 1.9f * own;
            // his body is leaves and wind: a thick green mane that streams back round the runner
            float mane = born * (1 - smooth((t - 22) / 9));
            for (int j = 0; j < 7 && mane > 0.02f; j++) {
                float a = 0.5f + j * 0.87f, long_ = 2.2f + 2.6f * run + 0.5f * sin(j * 3);
                for (int q = 0; q <= 7; q++) { float f = q / 7f, r = 0.55f + 0.75f * sin(PI * Math.min(1, f * 0.8f)) + 0.10f * sin(t * 0.7f - f * 5 + j); m.point(sin(a) * r, y - 0.45f + cos(a) * r * 0.75f - 0.25f * f, z - 1.35f - long_ * f, (0.30f + 0.10f * (j % 3)) * (1 - 0.75f * f), alpha(j % 3 == 0 ? 0xFF3C6A24 : j % 3 == 1 ? 0xFF6B4A2A : LEAFY, mane * 0.95f * (1 - f * f))); }
                m.ribbon(j % 3 == 1 ? STREAK : LICK, false, 1, -t * 0.09f);
            }
            for (int k = 0, n = m.some(24, 8); k < n && mane > 0; k++) { float f = frac(rnd(k, 3) + t * (0.03f + 0.05f * run)), a = k * 2.4f, r = 1.1f + 0.7f * rnd(k, 4); m.sprite(LEAF, false, sin(a) * r, Math.max(0.2f, y - 0.3f + cos(a) * r * 0.8f - 0.4f * f), z - 1.0f - 4.6f * f * (0.35f + 0.65f * run), 0.17f + 0.09f * rnd(k, 5), t * 0.35f + k, alpha(k % 4 == 0 ? GOLD : LEAFY, mane * sin(PI * f))); }
            float pitch = 0.62f * low - 0.55f * toss - 0.18f * (1 - low) * (1 - toss) + 0.07f * sin(step * 2 + 0.8f) * run;
            for (int part = 0; part < 2; part++) {                       // the jaw drops while it throws its head up
                turn(0, y - 0.75f * (1 - born), z, 0.10f * sin(step) * run + 0.12f * toss * sin(t * 0.5f), pitch, 0.05f * sin(step) * run, s); hinge(0, -0.35f, -0.4f); if (part == 1) tilt(0, 0.02f, 0.45f, 0.42f * toss + 0.04f + 0.05f * sin(step) * run);
                sway = 0.045f; seen = 1 - smooth(out); light = MOSS; hot = 0.3f * out; show(m, STAG, part == 1 ? 0b10 : own > 0.3f ? 0b1101 : 0b11101);
            }
        }
        // the shove: air pressed off the antlers, earth before them
        for (int j = 0; j < 4 && run > 0; j++) { float s = j % 2 == 0 ? 1 : -1, h = j < 2 ? 2.7f : 1.2f; for (int q = 0; q <= 5; q++) { float f = q / 5f; m.point(s * (0.4f + 2.5f * f), h + 0.35f * f * (j < 2 ? 1 : -1), 4.3f - 3.4f * f * f, 0.10f + 0.16f * sin(PI * f), alpha(LIME, 0.5f * run * sin(PI * clamp(f + 0.12f)))); } m.ribbon(STREAK, true, 1, -t * 0.2f); }
        dust(m, 0, 2.6f, 0.4f, 3.0f, 0.75f, (t - 8) / 12, 12, 40, DUST);
        leaves(m, 0, 2.0f, 2.4f, 3.4f, 1.6f, (t - 17) / 20, 18, 44, 0.20f);
    }

    // ------------------------------------------------------------------ Falling Bough
    /** Where the old tree stands beside the spot, and the way from it to the spot. */
    private static final float EX = 3.9f, EZ = 1.7f, BX = -0.9167f, BZ = -0.3996f;
    /** An old tree grows up beside the spot, one heavy crooked bough reaches from its fork over the foes. It creaks, cracks at the fork, its leaves go down first, and the whole bough comes down flat on the spot, breaks in two and springs up; a nest with three eggs sails safely to the grass. Then the tree sinks. */
    private static void bough(MagicMesh m, float t) {
        if (t >= 46) return;
        final float Z = 8, S = 1.18f; m.hold(Z);
        float up = back(t / 7.5f), creak = span(t, 6, 8, 10, 12) * sin(t * 2.6f) * 0.03f, off = clamp((t - 10.8f) / 7.2f), end = smooth((t - 33) / 12), kick = t > 11 ? 0.07f * sin((t - 11) * 1.1f) * (float) Math.exp(-(t - 11) * 0.22f) : 0, low = -10.5f * (1 - up) - 10.5f * end * end;
        m.sign(SOFT, false, 0, 0.05f, Z, 0, 1, 0, 5.4f, 0, alpha(DARK, 0.60f * smooth(t / 6) * (1 - smooth((t - 22) / 9))));
        if (t < 0.4f) { m.hold(-1); return; }                                                                                  // all of it is still under the ground
        turn(EX, low, Z + EZ, (float) Math.atan2(-BZ, BX), 0, creak * 0.5f - kick, 1.06f); sway = 0.08f + 0.25f * Math.abs(kick) * 10; seen = 1 - smooth((end - 0.6f) / 0.4f); show(m, TreeBModels2.ELDER);
        float fy = low + 5.05f, fx = EX + BX * 1.25f, fz = Z + EZ + BZ * 1.25f;                                                 // the torn end of the fork
        if (end < 1) {
            float sag = 0.34f * smooth((t - 7.5f) / 3.3f), f = off * off, lift = t < 10.8f ? 0.30f - sag + creak : mix(-0.04f, -0.62f, sin(PI * off) * 0.9f) * (1 - off * off) + 0.06f * off, hit = t - 18, rock = hit > 0 ? 0.05f * sin(hit * 1.8f) * (float) Math.exp(-hit * 0.30f) : 0;
            float x = fx + BX * 0.55f * off, y = mix(fy, 0.42f, f), z = fz + BZ * 0.55f * off, spin = 1.2f + 0.9f * off, c = cos(lift + rock), s = sin(lift + rock);
            if (hit < 0.4f) { grow(x, y, z, BX * c, s, BZ * c, spin, S); sway = 0.05f + 0.25f * off; show(m, TreeBModels2.BOUGH, 0b111); }
            else {
                float j = clamp((hit - 0.4f) / 10), k = clamp((hit - 0.4f) / 13), hop = 4 * j * (1 - j);
                grow(x, y - 0.10f * clamp(hit / 3) - 0.8f * end, z, BX * c, s + 0.05f * hop, BZ * c, spin - 0.12f * j, S); seen = 1 - end; light = MOSS; hot = 0.35f * end; show(m, TreeBModels2.BOUGH, 0b1);
                float d = lift + rock + 0.55f * hop * (1 - 0.4f * j) + 0.02f, a = 0.42f * ease(j), bx = BX * cos(a) - BZ * sin(a), bz = BZ * cos(a) + BX * sin(a);       // the leafy half springs up at the break, turns aside and lies down
                grow(x + BX * 3.1f + 0.55f * bx * ease(j), y + 0.95f * hop - 0.8f * end, z + BZ * 3.1f + 0.55f * bz * ease(j), bx * cos(d), sin(d), bz * cos(d), spin + 0.5f * ease(j), S); hinge(-0.1f, 2.7f, 0); sway = 0.05f + 0.2f * hop; seen = 1 - end; light = MOSS; hot = 0.35f * end; show(m, TreeBModels2.BOUGH, 0b10);
                turn(-1.9f - 1.6f * k, mix(1.5f, 0.42f, k * k) + 7 * k * (1 - k), Z - 1.0f - 1.8f * k, 0.3f + 2 * k, 0, 0.35f * sin(k * 7) * (1 - k), S * 1.15f); hinge(-0.75f, 4.2f, 0.15f); seen = 1 - end; show(m, TreeBModels2.BOUGH, 0b100);
            }
        }
        // the crack at the fork, the blow below
        float c = (t - 9.8f) / 9; if (c > 0 && c < 1) { for (int k = 0; k < 6; k++) puff(m, fx + 0.9f * sin(k * 2.4f) * ease(c), fy + 0.2f - 1.2f * c * rnd(k, 3), fz + 0.9f * cos(k * 2.4f) * ease(c), 0.65f, c, k, 0xFFD8B47C, 0.8f); for (int k = 0; k < 7; k++) { float g = c * 1.1f; turn(fx + (0.4f + 1.5f * rnd(k, 1)) * sin(k * 0.9f) * g, fy + 2.2f * g - 6.5f * g * g, fz + (0.4f + 1.5f * rnd(k, 2)) * cos(k * 0.9f) * g, k + 5 * g, 6 * g, 3 * g, 1.2f * clamp((1.1f - g) * 5)); if (g < 1) show(m, CHIP); } }
        leaves(m, fx + BX * 3.5f, 4.6f, fz + BZ * 3.5f, 3.4f, 1.8f, (t - 9) / 22, 14, 11, 0.24f);
        dust(m, 0, Z, 0.9f, 5.0f, 1.25f, (t - 17.8f) / 15, 18, 5, DUST);
        leaves(m, 0, 0.9f, Z, 5.0f, 3.0f, (t - 18) / 26, 30, 17, 0.26f);
        for (int k = 0; k < 14; k++) thrown(m, k % 4 == 3 ? SOD : CHIP, 0, Z, k * 2.39996f, 0.8f, 2.2f + 2.8f * rnd(k, 7), 1.2f + 1.6f * rnd(k, 8), (t - 17.6f) / (9 + 4 * rnd(k, 9)), k % 4 == 3 ? 0.75f : 1.0f, k);
        for (int k = 0; k < 6; k++) puff(m, EX + 1.7f * sin(k * 1.05f), 0.4f, Z + EZ + 1.7f * cos(k * 1.05f), 0.95f, (t - (t < 20 ? 0.5f : 33) - 0.6f * k) / 11, k, DUST, 0.8f);
        for (int k = 0; k < 5; k++) thrown(m, SOD, EX, Z + EZ, k * 1.26f + 0.4f, 0.8f, 2.0f + 0.7f * rnd(k, 2), 1.0f, (t - 0.8f - 0.5f * k) / 10, 0.7f, k + 3);
        float r = (t - 18) / 5; if (r > 0 && r < 1) m.sprite(SPARK, true, 0, 0.8f, Z, 2.6f * (1 - r * r), 0.3f, alpha(GOLD, 1 - r));
        m.hold(-1);
    }
    // ------------------------------------------------------------------ Thornwood Volley
    private static final float[] FOUR = {-3.2f, 0, 8.0f, -0.9f, 0, 10.0f, 1.6f, 0, 9.0f, 3.8f, 0, 7.4f};
    /** The slits on the shield, and how far out their thorns wait. */
    private static final float[] SLITS = {0.62f, 1.92f, 1.10f, 1.36f, 1.86f, 0.98f, 0.50f, 1.02f, 1.18f, 1.40f, 0.98f, 1.02f};

    /** Four slits open in the bark of the shield. Out of each slides a thorn as long as an arm in its sleeve of bark, turns its point to a foe and is shot; where it sticks, a twig full of thorns grows out of it. */
    private static void thorns(MagicMesh m, float t) {
        if (t >= 48) return;
        int n = there(m, FOUR);
        for (int k = 0; k < 4; k++) {
            float open = back((t - 0.6f * k) / 4.5f), shut = smooth((t - 24 - 1.5f * k) / 7), x = SLITS[k * 3], y = SLITS[k * 3 + 1], z = SLITS[k * 3 + 2], a = 0.22f, away = 11 + 4 * k;
            boolean foe = n == 0 || k < n || n < 4;
            if (t > 0.6f * k && shut < 1) for (int part = 0; part < 3; part++) { turn(x, y, z, a, -0.08f, (k % 2 == 0 ? 0.22f : -0.22f), 0.50f * (1 - shut)); float wide = 0.10f + 0.16f * open * (1 - shut); if (part > 0) hinge(part == 1 ? -wide : wide, 0, 0); else stretch(0.35f + 1.1f * open, 1, 1); seen = 1 - shut; show(m, SLIT, 1 << part); }
            int i = n == 0 ? 0 : k % n;
            float tx = n == 0 ? (k - 1.5f) * 2.2f : spot(m, FOUR, i, 0) + (k >= n ? 0.18f : 0), ty = (n == 0 ? 0 : spot(m, FOUR, i, 1)) + 1.12f + (k >= n ? 0.3f : 0), tz = n == 0 ? 11 : spot(m, FOUR, i, 2) - 0.12f;
            // out of the bark, aside and round to its foe
            float slide = ease((t - 3 - k) / 6), aim = smooth((t - 6 - 1.4f * k) / 4.5f), hx = x + (x - 1.0f) * 1.5f * aim, hy = y + (y - 1.35f) * 0.75f * aim + 0.15f * aim, hz = z + 0.7f * slide + 0.55f * aim, dx = tx - hx, dy = ty - hy, dz = tz - hz, l = Math.max(0.5f, len(dx, dy, dz)); dx /= l; dy /= l; dz /= l;
            float fly = clamp((t - away) / 5), size = 1.02f, back_ = 0.5f * span(t, away - 3, away - 0.5f, away, away + 1);
            if (slide <= 0) continue;
            if (fly < 1) {
                float f = fly * fly * 0.35f + fly * 0.65f, bow = 0.55f * sin(PI * f), px = mix(hx, tx, f), py = mix(hy, ty, f) + bow, pz = mix(hz, tz, f), rx = mix(0.35f, dx, aim), ry = mix(0.1f, dy + (fly > 0 ? 0.55f * PI / l * cos(PI * f) : 0), aim), rz = mix(1, dz, aim);
                grow(px - rx * back_, py - ry * back_, pz - rz * back_, rx, ry, rz, t * 0.10f + fly * 9, size * (0.45f + 0.55f * slide)); hinge(0, fly > 0 ? 1.95f : 1.0f, 0); if (fly > 0) { ox += dx * 1.0f * (1 - fly); oy += dy * (1 - fly); oz += dz * (1 - fly); }
                hot = 0.5f * span(t, away - 3, away - 0.5f, away + 1, away + 3); light = 0xFFFFC070; show(m, THORN);
                if (fly > 0) for (int j = 0; j < 2; j++) { for (int s = 0; s <= 6; s++) { float g = Math.max(0, f - 0.42f * (1 - s / 6f)), u = s / 6f; m.point(mix(hx, tx, g), mix(hy, ty, g) + 0.55f * sin(PI * g), mix(hz, tz, g), (j == 0 ? 0.34f : 0.13f) * (0.3f + 0.7f * u), alpha(j == 0 ? 0xFF7E3A24 : GOLD, u * (j == 0 ? 0.85f : 1))); } m.ribbon(j == 0 ? LICK : STREAK, j == 1, 1, -t * 0.2f); }
            } else {
                float e = t - away - 5, end = smooth((e - 12) / 7), up = back(e / 5);
                if (end >= 1) continue;
                grow(tx, ty, tz, dx, dy, dz, k, size); hinge(0, 1.75f, 0); seen = 1 - end; light = MOSS; hot = 0.4f * end + 0.6f * (1 - clamp(e / 2)); show(m, THORN);
                for (int j = 0; j < 3; j++) { turn(tx - dx * 0.35f, ty - 0.2f, tz - dz * 0.35f, k + j * 2.1f, 0.15f, j == 0 ? 0.1f : j == 1 ? 1.15f : -1.05f, (j == 0 ? 1.25f : 0.95f) * back((e - j * 0.7f) / 5)); seen = 1 - end; sway = 0.03f; if (e > j * 0.7f) show(m, TWIG); }
                float h = e / 7; if (h < 1) { m.sprite(SPARK, true, tx, ty, tz, 1.2f * (1 - h), k, alpha(GOLD, 1 - h)); for (int j = 0; j < 5; j++) puff(m, tx + 0.6f * sin(j * 1.3f) * h, ty + 0.5f * cos(j * 1.3f) * h, tz, 0.42f, h, j + k, 0xFFA8744C, 0.8f); leaves(m, tx, ty - 0.4f, tz, 1.1f, 0.8f, h * 0.7f, 6, k * 9, 0.13f); }
            }
            float kick = (t - away) / 5; if (kick > 0 && kick < 1) for (int j = 0; j < 3; j++) puff(m, hx + 0.25f * sin(j * 2.1f), hy + 0.25f * cos(j * 2.1f), hz - 0.3f, 0.34f, kick, j + k * 4, DUST, 0.7f);
        }
    }

    // ------------------------------------------------------------------ Shoulder Falls
    private static final float[] THREE = {2.8f, 0, 3.4f, -1.2f, 0, 5.6f, 4.4f, 0, -0.6f};
    private static final float CX = -2.9f, CZ = -0.4f, CS = 1.08f;
    /** The way of the big fall over the three steps (y, z of the rock), then of the small one. */
    private static final float[] STEP_Y = {3.62f, 3.58f, 3.44f, 2.90f, 2.40f, 2.36f, 2.28f, 1.75f, 1.20f, 1.15f, 1.06f, 0.55f, 0.08f}, STEP_Z = {-0.75f, -0.05f, 0.20f, 0.32f, 0.36f, 0.72f, 0.98f, 1.10f, 1.14f, 1.72f, 2.02f, 2.16f, 2.20f};

    /** The little mossy cliff of his shoulder stands up beside him as a real rock, with its trees and crystals. Water swells on top, comes down three steps, runs through the grass to every friend and climbs over his wounds. */
    private static void falls(MagicMesh m, float t) {
        if (t <= 0 || t >= 66) return;
        float up = back(t / 9), end = smooth((t - 54) / 11), run = clamp((t - 7) / 9), dry = smooth((t - 48) / 9), yaw = 0.35f;
        if (end < 1) { turn(CX, -4.6f * (1 - up) - 3.2f * end, CZ, yaw, 0, 0.012f * sin(t * 2.2f) * (1 - clamp(t / 9)), CS); sway = 0.03f; seen = 1 - smooth((end - 0.4f) / 0.6f); show(m, CLIFF); }
        for (int k = 0; k < 9; k++) puff(m, CX + 2.2f * sin(k * 0.7f), 0.4f, CZ + 2.2f * cos(k * 0.7f), 0.95f, (t - 0.5f * k) / 13, k, DUST, 0.8f);
        turn(CX, -3.2f * end, CZ, yaw, 0, 0, CS);
        if (run > 0 && dry < 1) {
            float swell = 1 + 0.35f * span(t, 14, 20, 30, 44);
            water(m, t, 0, 0.62f * swell, run, dry, 0); water(m, t, 0.82f, 0.30f * swell, clamp(run * 1.5f - 0.5f), dry, 5); water(m, t, -0.78f, 0.24f * swell, clamp(run * 1.7f - 0.7f), dry, 5);
            float on = (1 - dry) * smooth((run - 0.8f) * 5);
            pool(m, t, wx(0, 2.75f), 0.05f, wz(0, 2.75f), 1.35f * ease((t - 14) / 7), on);
            for (int s = 0; s < 3; s++) for (int k = 0, n = m.some(4, 2); k < n; k++) { float y = s == 0 ? 2.45f : s == 1 ? 1.25f : 0.15f, z = s == 0 ? 0.45f : s == 1 ? 1.22f : 2.35f, on2 = (1 - dry) * smooth((run - 0.25f * (s + 1)) * 8), f = frac(t * 0.07f + k * 0.29f + s * 0.4f), x = (k - 1.5f) * 0.36f * swell; m.sprite(SMOKE, false, wx(x, z), y * CS + 0.12f + 0.35f * f, wz(x, z), 0.22f + 0.40f * f, k + t * 0.05f, alpha(FOAM, 0.85f * on2 * sin(PI * f))); }
        }
        int n = there(m, THREE);
        float go = clamp((t - 14) / 7);
        for (int k = 0; k < Math.max(1, n + 1); k++) {                                // the last one is himself
            boolean self = k >= n; float x = self ? 0 : spot(m, THREE, k, 0), y = self ? 0 : spot(m, THREE, k, 1), z = self ? 0 : spot(m, THREE, k, 2), sx = wx(0.2f, 3.0f), sz = wz(0.2f, 3.0f), l = Math.max(0.4f, len(x - sx, 0, z - sz)), nx = (z - sz) / l, nz = -(x - sx) / l;
            float f = ease(go * 1.15f), wet = (1 - smooth((t - 50) / 9)) * clamp(go * 6);
            if (wet > 0) for (int layer = 1; layer < 3; layer++) {
                for (int q = 0; q <= 7; q++) { float u = q / 7f * f, bend = (0.55f * sin(u * 5.5f + k * 2) + 0.12f * sin(u * 13 - t * 0.35f)) * sin(PI * u); m.point(mix(sx, x, u) + nx * bend, mix(0.07f, y + 0.07f, u) + 0.012f * layer, mix(sz, z, u) + nz * bend, (layer == 1 ? 0.46f : 0.30f) * (1 - 0.35f * u) * (q == 7 && f < 0.99f ? 0.6f : 1), alpha(layer == 1 ? WATER : FOAM, wet * (layer == 1 ? 0.95f : 0.65f) * (q == 7 ? 0.5f : 1))); }
                m.blade(layer == 2 ? RIBBON : SOFT, false, layer == 2 ? 2.2f : 0, layer == 2 ? -t * 0.09f : 0.5f, nx, 0, nz);
            }
            // it climbs: a sleeve of clear water from the feet to the chest, then only light
            float c = clamp((t - 19 - 0.8f * k) / 9), fade = 1 - smooth((t - 42 - k) / 10);
            if (c > 0 && fade > 0) {
                float h = 1.75f * ease(c); pool(m, t, x, y + 0.06f, z, 0.95f * ease(c * 2), fade);
                for (int layer = 0; layer < 2; layer++) { for (int q = 0; q <= 3; q++) { float u = q / 3f; m.ring(h * u, (0.66f - 0.12f * sin(PI * u) + 0.05f * sin(u * 7 - t * 0.4f)) * (q == 3 ? 0.92f : 1), alpha(layer == 0 ? WATER : FOAM, fade * (layer == 0 ? 0.62f : 0.9f) * (q == 3 ? 0.15f : 1))); } m.turned(layer == 0 ? SMOKE : RIBBON, false, x, y + 0.05f, z, 0, 1, 0, 6, 3, 1.2f, -t * 0.10f, t * 0.01f, 0.25f, layer == 0 ? EVEN : RIM); }
                for (int j = 0; j < 5; j++) { float g = frac(t * 0.06f + j * 0.2f + k * 0.13f), a = j * 1.257f + k; m.sprite(SPARK, true, x + 0.62f * sin(a), y + 0.2f + 1.9f * g, z + 0.62f * cos(a), 0.22f * sin(PI * g), t * 0.1f, alpha(WHITE, fade * c)); }
            }
            mend(m, x, y, z, (t - 21 - k) / 26, k * 7, 0xFF9BEFE0);
        }
    }
    /** A place on the front of the cliff, in the world. */
    private static float wx(float x, float z) { return ox + xx * x + zx * z; }
    private static float wz(float x, float z) { return oz + xz * x + zz * z; }
    /** One fall down the steps: a body of clear blue water and white strands that run down over it. {@code from} = the step it begins at. */
    private static void water(MagicMesh m, float t, float mid, float half, float run, float dry, int from) {
        int n = STEP_Y.length;
        for (int layer = 0; layer < (from == 0 ? 2 : 1); layer++) {
            for (int i = from; i < n; i++) {
                float f = (i - from) / (float) (n - 1 - from), there = clamp((run * 1.12f - f) * 9) * clamp((f - dry * 1.15f + 0.12f) * 9), w = half * (0.72f + 0.5f * f + 0.06f * sin(i * 2.1f + t * 0.3f)), lift = 0.05f + 0.035f * layer;
                for (int k = 0; k <= 4; k++) { float u = k / 2f - 1, x = mid + u * w, z = STEP_Z[i] + lift + 0.05f * (1 - u * u) + 0.02f * sin(k * 2 + i + t * 0.5f), y = STEP_Y[i] + lift; m.node(wx(x, z), oy + y * CS, wz(x, z), layer == 0 ? 0.5f : (u + 1) * 0.5f * Math.max(1, half * 2), layer == 0 ? 0.5f : f * 3 * (1 - from * 0.1f) - t * 0.11f, alpha(layer == 1 ? 0xFFE4F8FC : blend(k == 0 || k == 4 ? DEEP : WATER, FOAM, i == 3 || i == 7 || i == 11 ? 0.30f : 0.05f), there * (layer == 0 ? (k == 0 || k == 4 ? 0.75f : 0.96f) : (k == 0 || k == 4 ? 0.30f : 0.72f)))); }
            }
            m.net(layer == 0 ? SOFT : RIBBON, false, 5);
        }
    }
    /** A round sheet of water with a pale shore and a few lights that wander on it. */
    private static void pool(MagicMesh m, float t, float x, float y, float z, float r, float on) {
        if (r < 0.06f || on <= 0.02f) return;
        for (int i = 0; i <= 2; i++) for (int k = 0; k <= 10; k++) { float a = TAU * (k % 10) / 10, f = i == 0 ? 0 : i == 1 ? 0.82f : 1.0f, s = r * f * (1 + 0.07f * sin(a * 3 + 1) + 0.04f * sin(a * 5 + t * 0.08f)); dye(m, x + sin(a) * s, y, z + cos(a) * s, alpha(i == 1 ? blend(WATER, FOAM, 0.45f) : i == 2 ? FOAM : blend(DEEP, WATER, 0.45f), on * (i == 2 ? 0 : 0.92f))); }
        m.net(SOFT, false, 11);
        for (int k = 0; k < 1; k++) { float e = frac(t * 0.045f + k * 0.5f), a = r * e; m.ring(0, a * 0.86f, alpha(FOAM, 0)); m.ring(0, a, alpha(FOAM, 0.75f * on * (1 - e))); m.ring(0, a * 1.05f, alpha(FOAM, 0)); m.turned(SOFT, true, x, y + 0.02f, z, 0, 1, 0, 9, 0, 0, 0.5f, 0.5f, 0, EVEN); }
    }

    // ------------------------------------------------------------------ Grudge Seed
    /** A dark wrinkled seed with an angry face drops, screws itself into the ground, swells until its brows bulge, and tears its mouth open: creepers with hooked leaves run out over the ground and climb whoever stands there, sick spores rise. */
    private static void seed(MagicMesh m, float t) {
        if (t >= 58) return;
        final float Z = 8; m.hold(Z);
        float drop = clamp(t / 6.5f), dig = clamp((t - 6.5f) / 6), swell = smooth((t - 11.5f) / 9.5f), open = back((t - 21) / 3.2f) * (t > 21 ? 1 : 0), end = smooth((t - 45) / 12), shake = span(t, 14, 20, 21, 23) * 0.05f * sin(t * 5.3f);
        float s = Math.min(1, t / 2) * mix(0.62f, 1.75f, swell) * (1 - 0.45f * end) * (1 + 0.04f * sin(t * 0.8f) * swell), y = t < 6.5f ? mix(6.2f, 0.62f, drop * drop) : mix(0.62f, 0.18f, dig) + swell * 0.95f - 1.4f * end, yaw = PI - 0.5f + 6 * TAU * 0.35f * smooth(dig) + (t < 6.5f ? t * 0.15f - 0.975f : 0), turn_ = yaw - 0.35f * 6 * TAU * smooth(dig);
        // it looks back at whoever threw it
        m.sign(SOFT, false, 0, 0.04f, Z, 0, 1, 0, 1.0f + 3.6f * swell, 0, alpha(0xFF2B2A1C, 0.75f * smooth(t / 5) * (1 - end)));
        if (end < 1) for (int part = 0; part < 2; part++) {
            turn(shake, y, Z, dig < 1 ? yaw : turn_, 0.10f * sin(t * 0.5f) * (1 - drop), shake * 1.5f, s); if (part == 1) { hinge(0, 0, 0); float a = -0.95f * open * (1 - 0.25f * smooth((t - 30) / 10)); tilt(0, 0.05f, -0.75f, a); }
            seen = 1 - end; light = 0xFF6A7A2C; hot = 0.25f * swell; show(m, SEED, 1 << part);
        }
        for (int k = 0; k < 9; k++) thrown(m, SOD, 0, Z, k * 0.7f, 0.5f, 1.1f + 1.0f * rnd(k, 2), 0.8f + 0.6f * rnd(k, 3), (t - 6.4f - 0.5f * (k % 4)) / 8, 0.40f, k);
        dust(m, 0, Z, 0.3f, 2.0f, 0.7f, (t - 6.3f) / 11, 10, 3, DUST);
        // the creepers: flat along the ground first, then up round a body
        for (int k = 0; k < 8; k++) {
            float a = 0.25f + TAU * k / 8 + 0.22f * sin(k * 5), far = 2.4f + 1.5f * rnd(k, 5), g = ease((t - 21.5f - 0.35f * (k % 3)) / 8) * (1 - end), high = 1.5f + 0.9f * rnd(k, 6), side = k % 2 == 0 ? 1 : -1;
            if (g <= 0.02f) continue;
            for (int q = 0; q < KNOTS; q++) {
                float f = q / (KNOTS - 1f) * g, run = Math.min(1, f / 0.52f), climb = clamp((f - 0.46f) / 0.54f), w_ = 0.45f * sin(run * 5.2f + k * 2) * run * (1 - 0.6f * climb), coil = climb * 5.2f * side + t * 0.02f * side, cr = 0.42f * smooth(climb * 3) * (1 - 0.35f * climb), r = 0.5f + (far - 0.5f) * run;
                knot(sin(a) * r + cos(a) * w_ + (sin(a + coil) - 0f) * cr, 0.10f + high * climb * climb * (1.6f - 0.6f * climb) + 0.05f * sin(f * 20 + t * 0.25f), Z + cos(a) * r - sin(a) * w_ + cos(a + coil) * cr, (1.65f - 0.4f * f) * Math.min(1, g * 1.4f));
            }
            follow(); seen = 1 - smooth(end * 1.2f); show(m, CREEPER); kn = 0;
        }
        for (int j = 0; j < 3; j++) {                                              // three thick tongues of green sap out of the mouth
            float g = span(t, 21.5f, 26, 38, 46); if (g <= 0) break;
            float a = turn_ + (j - 1) * 0.75f; for (int q = 0; q <= 7; q++) { float f = q / 7f, r = 2.6f * f * g; m.point(sin(a) * (0.35f + r) + 0.15f * sin(t * 0.3f + f * 6 + j), y + 0.15f + (1.9f * f - 2.2f * f * f) * g, Z + cos(a) * (0.35f + r), 0.34f * (1 - 0.8f * f), alpha(j == 1 ? SICK : 0xFF6F8A2A, 0.9f * g)); } m.ribbon(LICK, false, 1, -t * 0.08f);
        }
        float glow = swell * (1 - end); m.sprite(SOFT, true, sin(turn_) * 1.1f, y + 0.5f, Z + cos(turn_) * 1.1f, 1.7f, 0, alpha(SICK, 0.38f * glow * (0.8f + 0.2f * sin(t * 0.7f))));
        for (int k = 0, n = m.some(26, 12); k < n && t > 21.5f; k++) { float f = (t - 21.5f - 9 * rnd(k, 11)) / 22, a = k * 2.39996f + f * 0.8f, r = 0.6f + 3.8f * rnd(k, 12) * ease(f * 1.4f); if (f <= 0 || f >= 1) continue; if (k % 3 == 0) m.sprite(SMOKE, false, sin(a) * r, 0.6f + 2.1f * f, Z + cos(a) * r, 0.8f + 0.9f * f, k + f, alpha(k % 2 == 0 ? 0xFFA6B048 : 0xFF6E8040, 0.62f * sin(PI * f) * (1 - end))); else m.sprite(SOFT, false, sin(a) * r, 0.4f + 2.9f * f, Z + cos(a) * r, 0.13f, 0, alpha(0xFFE4F06A, 0.98f * sin(PI * f) * (1 - end))); }
        // the grudge itself: pale green spirits slip out of the mouth and go round and round the spot
        for (int k = 0; k < 5; k++) {
            float age = t - 22.5f - 1.6f * k, on = smooth(age / 3) * (1 - end); if (on <= 0) continue;
            float run = age * 0.17f + k * 1.2566f, rad = 2.7f * ease(age / 9) + 0.25f * sin(k * 3 + t * 0.2f);
            for (int p = 0; p < 2; p++) { for (int q = 0; q <= 9; q++) { float f = q / 9f, a = run - 1.15f * f, r = Math.max(0.15f, rad * (1 - 0.18f * f)), h = 1.35f + 0.55f * sin(a * 2 + k) + 0.25f * f; m.point(sin(a) * r, h, Z + cos(a) * r, (p == 0 ? 0.62f : 0.30f) * (0.55f + 0.45f * smooth(f * 6)) * (1 - f) + 0.02f, alpha(p == 0 ? blend(SICK, 0xFF2E6A2A, f) : 0xFFF0FFC0, on * (p == 0 ? 0.75f : 0.6f) * (1 - f))); } m.ribbon(p == 0 ? SOFT : STREAK, true, p == 0 ? 0 : 1, p == 0 ? 0.5f : -t * 0.06f + k * 0.3f); }
            float hx = sin(run) * rad, hy = 1.35f + 0.55f * sin(run * 2 + k), hz = Z + cos(run) * rad; m.sprite(SOFT, true, hx, hy, hz, 0.55f, 0, alpha(0xFFD8F88A, 0.85f * on)); m.facing(hx, hy, hz, VIEW);
            for (int o = -1; o <= 1; o++) { float u = o * 0.15f, v = o == 0 ? -0.17f : 0.07f; m.sprite(SOFT, false, hx + VIEW[3] * u + VIEW[6] * v + VIEW[0] * 0.25f, hy + VIEW[4] * u + VIEW[7] * v + VIEW[1] * 0.25f, hz + VIEW[5] * u + VIEW[8] * v + VIEW[2] * 0.25f, o == 0 ? 0.15f : 0.12f, 0, alpha(0xFF10240A, on)); }
        }
        m.hold(-1);
    }
    /** Tips the thing round a hinge of its own that runs along its x axis. */
    private static void tilt(float x, float y, float z, float a) {
        float c = cos(a), s = sin(a), px = ox + xx * x + yx * y + zx * z, py = oy + xy * x + yy * y + zy * z, pz = oz + xz * x + yz * y + zz * z, ax = yx * c + zx * s, ay = yy * c + zy * s, az = yz * c + zz * s;
        zx = zx * c - yx * s; zy = zy * c - yy * s; zz = zz * c - yz * s; yx = ax; yy = ay; yz = az; ox = px; oy = py; oz = pz; hinge(x, y, z);
    }

    // ------------------------------------------------------------------ Taproot Eruption
    private static final float RX = 3.3f, RZ = -1.0f;
    /** The smaller roots: where, how big, when. */
    private static final float[] ROOTS = {5.6f, 4.6f, 1.25f, 1.5f, -5.0f, 5.4f, 1.10f, 2.5f, -7.4f, -0.8f, 1.40f, 0.8f, -3.0f, -6.0f, 1.20f, 3.2f, 3.6f, -7.2f, 1.05f, 2.0f, 8.4f, -1.6f, 0.95f, 3.8f};

    /** The nature sigil draws itself into the ground round him. Then the earth heaves and one enormous twisted taproot drives up through it like a drill, six more after it all round; sods and boulders fly. Turning back the other way they sink again. */
    private static void taproot(MagicMesh m, float t) {
        if (t >= 78) return;
        float drawn = clamp((t - 0.5f) / 19), broken = clamp((t - 25) / 10), quake = span(t, 15, 22, 26, 34);
        if (broken < 1) { m.sign(SOFT, true, 0, 0.03f, 0, 0, 1, 0, 6.6f * ease(t / 16), 0, alpha(0xFF3E8A3A, 0.40f * (1 - broken))); m.sigil(SIGN_TREEB, 0, 0.09f, 0, 0, 1, 0, 6.2f, t * 0.012f, 0.10f, drawn, broken, 0xFFF2CF62, 0xFFB6F07A); m.sigil(SIGN_TREEB, 0, 0.06f, 0, 0, 1, 0, 6.26f, t * 0.012f, 0.10f, drawn, broken, 0x90C98A2E, 0x804E9A3A); }
        // the ground bulges before it breaks
        for (int k = 0; k < 7; k++) {
            float x = k == 0 ? RX : ROOTS[k * 4 - 4], z = k == 0 ? RZ : ROOTS[k * 4 - 3], late = k == 0 ? 0 : ROOTS[k * 4 - 1], size = k == 0 ? 1.12f : ROOTS[k * 4 - 2], L = k == 0 ? 11.2f : 6.6f, at = 22 + late, up = clamp((t - at) / 7), g = back(up), down = smooth((t - 55 - (6 - k) * 0.7f) / 14), bulge = smooth((t - at + 9) / 9) * (1 - down), broad = k == 0 ? 2.1f : 1.25f;
            for (int j = 0, n = k == 0 ? 5 : 3; j < n && bulge > 0.02f; j++) { float a = TAU * j / n + k, r = broad * (0.72f + 0.45f * g * (up > 0 ? 1 : 0)); turn(x + sin(a) * r, 0.06f + 0.10f * bulge + 0.05f * quake * sin(t * 4 + j), z + cos(a) * r, j * 2.1f, -0.0f, 0, (k == 0 ? 1.25f : 0.80f) * bulge); float c = cos(a), s = sin(a), q_ = 0.42f * g * (up > 0 ? 1 : 0); yx += s * q_ * yy; yz += c * q_ * yy; show(m, SOD); }
            if (up > 0 && down < 1) {
                float spin = (k % 2 == 0 ? 1 : -1) * (5.5f * ease((t - at) / 11) - 5 * down) + k;
                turn(x, -L * size * (1 - g) - (L * size + 0.4f) * down, z, spin, 0.05f * sin(t * 0.07f + k) + (k == 0 ? 0 : 0.12f), 0.05f * cos(t * 0.08f + k), size);
                float shrink = 1 - 0.25f * down; stretch(shrink, 1, shrink); light = GOLD; hot = 0.25f * (1 - clamp((t - at) / 9)); show(m, k == 0 ? TAPROOT : k % 2 == 1 ? ROOT_A : ROOT_B);
                dust(m, x, z, broad * 0.5f, broad * 2.4f, k == 0 ? 1.6f : 0.85f, (t - at + 0.5f) / 15, k == 0 ? 10 : 4, k * 13, DUST);
                dust(m, x, z, broad * 0.4f, broad * 1.5f, 0.7f, (t - 57 - (6 - k) * 0.7f) / 13, 4, k * 17, DUST);
            }
            for (int j = 0, n = k == 0 ? 7 : 1 + k % 2; j < n; j++) thrown(m, j % 3 == 2 ? BOULDER : SOD, x, z, j * 2.39996f + k, broad * 0.6f, broad + (k == 0 ? 4.6f : 2.2f) * rnd(j, k + 3), (k == 0 ? 6.2f : 2.8f) * (0.45f + 0.55f * rnd(j, k + 9)), (t - at - 1.2f) / (15 + 5 * rnd(j, k)), (j % 3 == 2 ? 0.62f : 0.75f) * (k == 0 ? 1.15f : 0.8f), j + k * 3);
        }
        // earth that runs up the great root in long tongues, and the wind that lifts the foes
        float lift = span(t, 24, 28, 32, 44);
        for (int j = 0; j < 6 && lift > 0; j++) { float a = j * 1.047f, u = clamp((t - 23.5f) / 11); for (int q = 0; q <= 6; q++) { float f = q / 6f, r = 1.5f + 1.7f * f; m.point(RX + sin(a + f * 0.9f) * r, 0.2f + 7.0f * f * ease(u) - 3.5f * f * f * u, RZ + cos(a + f * 0.9f) * r, 0.55f * (1 - 0.7f * f), alpha(j % 2 == 0 ? EARTH : DUST, 0.95f * lift * (1 - f * f))); } m.ribbon(LICK, false, 1, -t * 0.07f); }
        leaves(m, 0, 1.0f, 0, 9.0f, 4.5f, (t - 26) / 34, 18, 71, 0.24f);
    }

    // ------------------------------------------------------------------ Crownfall
    private static final Props.Model[] HEAPS = {TreeBModels2.HEAP_A, TreeBModels2.HEAP_B, TreeBModels2.HEAP_C};
    /** The heaps of the crown. Standing: towards the spot, to the side, up. Lying: along the trunk and to the side, seen from the middle of the spot, and how high; then its size. */
    private static final float[] LEAFAGE = {0, 5.2f, 10.2f, -1.6f, 7.0f, 0.75f, 2.7f,  0, -5.2f, 10.4f, -1.2f, -7.2f, 0.75f, 2.8f,  4.6f, 2.9f, 9.6f, -5.0f, 4.1f, 0.6f, 2.4f,  4.6f, -2.9f, 9.9f, -4.8f, -4.0f, 0.7f, 2.5f,  -4.6f, 2.8f, 10.4f, -2.3f, 1.9f, 1.5f, 2.6f,  -4.6f, -2.8f, 10.1f, -1.2f, -2.8f, 1.7f, 2.6f,
        2.7f, 2.9f, 13.0f, 2.0f, 3.8f, 0.9f, 2.4f,  2.7f, -2.9f, 12.8f, 3.4f, -6.4f, 0.7f, 2.7f,  -2.9f, 2.5f, 13.3f, 2.4f, -1.2f, 1.9f, 2.7f,  -2.4f, -2.9f, 13.5f, 6.0f, -3.4f, 0.7f, 2.5f,  0, 0, 15.2f, 6.6f, 0.9f, 0.9f, 2.6f,  0.2f, 0, 11.3f, 0.4f, 0.4f, 1.2f, 2.6f};
    /** At the far edge of the spot a giant tree with a wide crown stands up, sways back, cracks at the foot and falls over the field. The crown bursts apart where it lands: its heaps of leaves lie over the whole spot, a wave of leaves and earth rolls to the edge of it; then moss grows over the trunk and all of it sinks. */
    private static void crownfall(MagicMesh m, float t) {
        if (t >= 84) return;
        final float Z = 8, DX = -0.86f, DZ = -0.51f, FAR = 12.6f, FX = -DX * FAR, FZ = Z - DZ * FAR, S = 1.22f, BREAK = 1.5f * S; m.hold(Z);
        float up = back((t - 1) / 14), over = clamp((t - 21) / 13), fall = 1.53f * (0.10f * over + 0.90f * (float) Math.pow(over, 2.6)), bounce = t > 34 ? 0.045f * Math.abs(sin((t - 34) * 0.55f)) * (float) Math.exp(-(t - 34) * 0.22f) : 0, sway_ = -0.09f * span(t, 14, 20, 21, 25), th = fall - bounce + sway_, end = smooth((t - 62) / 20), moss = smooth((t - 38) / 18), big = 0.6f + 0.4f * up;
        if (t > 1 && end < 1) {
            // its shadow lies ready on the whole spot
            float sh = span(t, 14, 29, 34, 40); m.sign(SOFT, false, 0, 0.05f, Z, 0, 1, 0, 11.5f * (0.55f + 0.45f * over), 0, alpha(DARK, 0.75f * sh));
            float sink = -17.0f * S * (1 - up) - 2.8f * end, c = cos(th), s = sin(th), slip = 0.9f * smooth(fall), bx = FX + DX * slip, by = sink + BREAK * big - 0.55f * smooth(fall / 1.5f), bz = FZ + DZ * slip;
            turn(FX, sink, FZ, 0.6f, 0, 0, S * big); seen = 1 - smooth((end - 0.45f) / 0.55f); light = MOSS; hot = 0.45f * moss; show(m, TREE, 0b1);
            grow(bx, by, bz, DX * s, c, DZ * s, 0.6f, S * big); hinge(0, 1.5f, 0); seen = 1 - smooth((end - 0.35f) / 0.65f); light = MOSS; hot = 0.75f * moss; show(m, TREE, 0b10);
            float L = 8.6f * S * big; if (th < 1.40f) { grow(bx + DX * s * L, by + c * L, bz + DZ * s * L, DX * s, c, DZ * s, 0.2f, S * big); show(m, TreeBModels2.LIMBS); }
            float lie = ease((t - 32.6f) / 5), jump = t > 33 ? 1.1f * Math.abs(sin((t - 33) * 0.5f)) * (float) Math.exp(-(t - 33) * 0.24f) : 0, wind = 0.10f + 0.30f * span(t, 24, 32, 34, 42);
            for (int k = 0; k < 12; k++) {                                       // as one crown while it stands and falls; when it strikes every heap flies to its own place and settles flat
                int o = k * 7; float d = LEAFAGE[o] * S * big, p = LEAFAGE[o + 1] * S * big, h = (LEAFAGE[o + 2] - 1.5f) * S * big, x = bx + DX * (s * h + c * d) - DZ * p, y = by + c * h - s * d, z = bz + DZ * (s * h + c * d) + DX * p, r = LEAFAGE[o + 6] * S * big;
                float X = DX * LEAFAGE[o + 3] - DZ * LEAFAGE[o + 4], Y = LEAFAGE[o + 5] * (1 + 0.5f * jump * rnd(k, 3)) + 0.7f * jump * rnd(k, 4) - 2.8f * end, W = Z + DZ * LEAFAGE[o + 3] + DX * LEAFAGE[o + 4];
                x = mix(x, X, lie); y = Math.max(mix(y, Y, lie), -9); z = mix(z, W, lie); float away = len(x, z, 0.01f), room = Math.max(0, r * 1.15f + 1.7f - away) * clamp((6 - y) / 3); x += x / away * room; z += z / away * room;   // never on the caster
                turn(x, y, z, k * 1.7f + 0.5f * lie, 0.10f * sin(k * 2.0f) + 0.45f * s * (1 - lie), 0, r); stretch(1 + 0.05f * lie, 1.25f - 0.12f * lie, 1 + 0.05f * lie); sway = wind; seen = 1 - smooth((end - 0.35f - 0.02f * k) / 0.5f); light = MOSS; hot = 0.10f * moss; show(m, HEAPS[k % 3]);
            }
        }
        for (int k = 0; k < 8; k++) puff(m, FX + 2.6f * sin(k * 0.8f), 0.6f, FZ + 2.6f * cos(k * 0.8f), 1.5f, (t - 1 - k * 1.3f) / 14, k, DUST, 0.85f);
        for (int k = 0; k < 9; k++) thrown(m, k % 3 == 0 ? BOULDER : SOD, FX, FZ, k * 0.7f, 1.4f, 2.8f + 1.6f * rnd(k, 1), 1.6f + rnd(k, 2), (t - 3 - k * 0.8f) / 12, 0.7f, k);
        float crack = (t - 20.5f) / 9; for (int k = 0; k < 8; k++) { thrown(m, CHIP, FX, FZ, k * 0.79f, 0.9f, 2.4f + rnd(k, 5), 2.2f, crack * 1.1f, 1.3f, k + 4); puff(m, FX + 1.2f * sin(k * 0.8f), 1.5f, FZ + 1.2f * cos(k * 0.8f), 0.8f, crack, k, 0xFFD8B47C, 0.8f); }
        for (int k = 0, n = m.some(16, 6); k < n; k++) { float f = (t - 21 - 12 * rnd(k, 21)) / 12, l = 9 + 7 * rnd(k, 22), a = 1.53f * (float) Math.pow(clamp((t - 21) / 13), 2.6); if (f > 0 && f < 1) m.sprite(LEAF, false, FX + DX * l * sin(a) + 4 * sin(k * 2.4f), Math.max(0.3f, l * cos(a) + 1.5f - 2 * f), FZ + DZ * l * sin(a) + 4 * cos(k * 2.4f), 0.34f, t * 0.3f + k, alpha(LEAFY, sin(PI * f))); }
        // the blow: a low wave of earth, and before it a wall of leaves, from the crown to the edge of the spot
        float e = (t - 33.4f) / 19;
        if (e > 0 && e < 1) {
            float front = mix(6.5f, 11.4f, ease(e * 1.3f)), on = smooth(e * 7) * (1 - smooth((e - 0.45f) / 0.55f));
            for (int k = 0, n = m.some(38, 18); k < n; k++) { float a = TAU * (k + 0.5f * rnd(k, 4)) / n, r = front - 1.0f * (k % 2) - 0.6f * rnd(k, 5), h = 1.25f + 0.55f * rnd(k, 6) + 0.6f * e; puff(m, sin(a) * r, 0.45f * h + 0.8f * e, Z + cos(a) * r, h, e, k, k % 3 == 0 ? 0xFF8E9A5C : DUST, 0.85f); }
            for (int k = 0, n = m.some(64, 24); k < n; k++) { float a = TAU * k / n + 0.2f * rnd(k, 7), g = rnd(k, 8), r = front + 0.5f - 2.2f * g, h = 0.35f + (2.6f - 1.4f * e) * sin(PI * clamp(e * 1.1f)) * rnd(k, 9) + 0.3f * sin(t * 0.7f + k); m.sprite(LEAF, false, sin(a) * r, Math.max(0.15f, h), Z + cos(a) * r, 0.34f + 0.22f * rnd(k, 10), t * 0.35f + k, alpha(k % 6 == 0 ? GOLD : k % 2 == 0 ? LEAFY : 0xFF4E8630, on)); }
        }
        leaves(m, 0, 2.2f, Z, 10f, 5.0f, (t - 33.5f) / 34, 44, 33, 0.36f);
        for (int k = 0, n = m.some(26, 10); k < n; k++) { float a = k * 2.39996f, r = 11 * (float) Math.sqrt((k + 5f) / (n + 5f)), on = smooth((t - 44 - 8 * rnd(k, 31)) / 5) * (1 - smooth((t - 66) / 12)); if (on > 0.02f) m.sign(LEAF, false, sin(a) * r, 0.07f + 0.01f * (k % 5), Z + cos(a) * r, 0.2f * sin(k), 1, 0.2f * cos(k), 0.42f, k * 1.3f, alpha(k % 4 == 0 ? GOLD : k % 2 == 0 ? LEAFY : 0xFF4E8630, on)); }      // what the wave leaves on the grass
        for (int k = 0; k < 12; k++) { float a = k * 2.4f, r = 5 + 3 * rnd(k, 14); thrown(m, k % 3 == 0 ? BOULDER : k % 3 == 1 ? SOD : CHIP, sin(a) * 1.5f, Z + cos(a) * 1.5f, a, 2.5f, r + 2.5f, 1.8f + 2.2f * rnd(k, 16), (t - 33.6f) / 14, k % 3 == 2 ? 1.5f : 0.9f, k + 9); }
        // moss, ferns and mushrooms on the fallen giant
        for (int k = 0; k < 7; k++) { float g = back((t - 42 - 1.4f * k) / 8) * (1 - end), l = 3.4f + 0.95f * k, side = (k % 2 == 0 ? 1 : -1) * 1.1f; if (t < 42 + 1.4f * k || g <= 0.05f) continue; turn(FX + DX * l - DZ * side, (k % 3 == 1 ? 1.45f : 0.02f) - end, FZ + DZ * l + DX * side * (k % 3 == 1 ? 0.2f : 1), k * 1.3f, 0, 0, (k % 3 == 2 ? 1.5f : 1.25f) * g); show(m, k % 3 == 0 ? FERN : k % 3 == 1 ? MOUND : MUSHROOM); }
        m.hold(-1);
    }
    // ------------------------------------------------------------------ Flood of Ages
    /** The wave seen from its side: how far behind (z) and how high, from its long back over the lip to its foot. */
    private static final float[] WZ = {-6.2f, -4.6f, -3.1f, -1.8f, -0.7f, 0.25f, 1.15f, 1.95f, 2.35f, 1.95f, 1.35f, 0.95f, 0.90f, 1.25f, 2.3f}, WY = {0.04f, 0.45f, 1.35f, 2.50f, 3.45f, 4.05f, 4.25f, 3.95f, 3.35f, 3.20f, 2.90f, 2.10f, 1.20f, 0.45f, 0.04f};
    private static float front(float t) { float u = clamp((t - 11) / 29); return 3.0f + 21.6f * (u * (1.35f - 0.35f * u)); }
    private static float tall(float t) { return back((t - 2) / 11) * (1 - smooth((t - 37) / 13)); }
    /** How much of the wave stands at x: it falls off to both sides, a little unevenly. */
    private static float crest(float x, float t) { float u = Math.min(1, Math.abs(x) / 6.4f); return (1 - u * u * u) * (1 + 0.08f * sin(x * 1.3f + t * 0.25f) + 0.05f * sin(x * 2.9f - t * 0.4f)); }

    /** The river of all years breaks out before him: it stands up as a wall with a curling lip, picks up what the ages have left in it, a longboat, a stone idol, a drifting trunk, a broken column, and runs down the lane. It sinks into wet ground where reeds stand. */
    private static void flood(MagicMesh m, float t) {
        if (t >= 78) return;
        float h = tall(t), z0 = front(t), wet = smooth((t - 10) / 8) * (1 - smooth((t - 62) / 14)), ez = m.eye(2);
        // the bed it leaves behind
        if (wet > 0) { for (int layer = 0; layer < 2; layer++) { for (int q = 0; q <= 8; q++) { float f = q / 8f, z = mix(1.0f, z0 - 1.5f, f); m.point(0.25f * sin(z * 0.6f), 0.05f + 0.015f * layer, z, (layer == 0 ? 6.0f : 5.0f) * (0.75f + 0.25f * f) * Math.min(1, 0.45f + z * 0.12f), alpha(layer == 0 ? 0xFF2A4A4C : WATER, wet * (q == 0 || q == 8 ? 0.1f : layer == 0 ? 0.85f : 0.50f * (1 - smooth((t - 42) / 16))))); } m.blade(layer == 0 ? SOFT : RIBBON, false, layer == 0 ? 0 : 3, layer == 0 ? 0.5f : -t * 0.05f, 1, 0, 0); } }
        // the things of the ages ride on its shoulder and in its face; when it has run dry they lie aground
        float bob = 0.12f * sin(t * 0.35f), rise = ease((t - 9) / 8), dry = smooth((t - 38) / 10), low = smooth((t - 62) / 13), wild = 1 - dry;
        if (rise > 0 && low < 1) {
            turn(-1.9f, mix(h * (3.75f + bob) * rise - 0.4f, 0.35f, dry) - 1.2f * low, z0 - 0.35f, 0.42f + 0.12f * sin(t * 0.2f) * wild + 0.35f * dry, (-0.30f + 0.10f * sin(t * 0.3f)) * wild, mix(0.16f * sin(t * 0.26f), 0.28f, dry), 1.12f * rise); sway = 0.05f * wild; seen = 1 - low; show(m, BOAT);
            turn(2.9f, mix(h * 2.55f * rise - 0.3f, 1.0f, dry) - low, z0 + 0.65f, (0.35f * sin(t * 0.15f) - 0.3f) * wild - 0.4f * dry, mix(0.35f + 0.18f * sin(t * 0.3f), -0.15f, dry), mix(0.45f + 0.35f * sin(t * 0.19f), 0.24f, dry), 1.10f * rise); hinge(0, 1.4f, 0); seen = 1 - low; show(m, IDOL);
            grow(4.9f, mix(h * 2.05f * rise, 0.4f, dry) - low, z0 - 0.2f, 0.9f, (0.35f + 0.15f * sin(t * 0.3f)) * wild, 0.35f, Math.min(t, 44) * 0.16f, 0.95f * rise); seen = 1 - low; show(m, LOG);
            grow(-4.9f, mix(h * 1.75f * rise, 0.45f, dry) - low, z0 + 0.55f, 0.45f, mix(0.8f, 0.08f, dry), 0.45f + 0.15f * sin(t * 0.25f) * wild, Math.min(t, 44) * 0.10f, rise); seen = 1 - low; show(m, COLUMN);
        }
        if (h > 0.02f) {
            float behind = clamp((z0 - 0.9f) / 6.2f);
            int cols = m.some(14, 8), rows = WZ.length; boolean before = ez > z0;
            for (int layer = 0; layer < 2; layer++) {
                for (int i = 0; i < rows; i++) {
                    int r = before ? i : rows - 1 - i;                          // what lies further from the eye comes first
                    for (int k = 0; k <= cols; k++) {
                        float x = (2f * k / cols - 1) * 6.4f, c = crest(x, t) * h, y = WY[r] * c, z = z0 + (WZ[r] < 0 ? WZ[r] * behind : WZ[r]) * (0.25f + 0.75f * Math.min(1, c)) - 0.045f * x * x + 0.10f * sin(x * 1.7f + r * 0.8f + t * 0.3f), lift = layer * 0.06f, deep = clamp(WY[r] / 4.3f);
                        int col = layer == 1 ? 0xFFE2F6FA : blend(blend(0xFF0E5E80, 0xFF2C9FBC, deep), 0xFF9FEAF0, clamp((deep - 0.70f) * 2.4f) * 0.75f); if (layer == 0 && r >= 9) col = blend(col, 0xFF0C4F70, r < 12 ? 0.45f : 0.15f);
                        float on = Math.min(1, c * 3) * (k == 0 || k == cols ? 0 : 1) * (r == 0 ? 0 : 1);
                        m.node(x, Math.max(0.03f, y + lift), z + (r >= 7 ? lift : -lift), layer == 0 ? 0.5f : k * 0.42f, layer == 0 ? 0.5f : r * 0.16f + t * 0.055f, alpha(col, on * (layer == 0 ? 0.97f : 0.22f + 0.56f * deep * deep)));
                    }
                }
                m.net(layer == 0 ? SOFT : RIBBON, false, cols + 1);
            }
            for (int k = 0, n = m.some(22, 10); k < n; k++) { float x = (2f * (k + 0.5f) / n - 1) * 5.8f, c = crest(x, t) * h, f = frac(t * 0.09f + rnd(k, 3)); m.sprite(SMOKE, false, x + 0.3f * sin(k), 3.75f * c - 0.9f * f, z0 + 2.2f - 0.045f * x * x + 0.55f * f, (0.42f + 0.45f * rnd(k, 4)) * Math.min(1, h * 1.4f), k + t * 0.06f, alpha(FOAM, 0.95f * sin(PI * clamp(f * 0.8f + 0.2f)))); }
            for (int k = 0, n = m.some(18, 8); k < n; k++) { float x = (2f * (k + 0.5f) / n - 1) * 6.0f, f = frac(t * 0.08f + rnd(k, 6)); m.sprite(SMOKE, false, x, 0.35f + 0.5f * f, z0 + 1.7f + 1.1f * f - 0.045f * x * x, (0.6f + 0.6f * f) * Math.min(1, h * 1.4f), k * 2 - t * 0.05f, alpha(k % 3 == 0 ? 0xFFB7E6EE : FOAM, 0.9f * sin(PI * clamp(f + 0.1f)))); }
            for (int k = 0, n = m.some(16, 6); k < n; k++) { float f = frac(t * 0.055f + rnd(k, 8)), x = (rnd(k, 9) * 2 - 1) * 5.5f; m.sprite(SOFT, true, x, (3.9f + 1.7f * f - 4.5f * f * f) * h, z0 + 1.8f + 2.4f * f, 0.09f + 0.07f * rnd(k, 10), 0, alpha(WHITE, 0.95f * (1 - f))); }
        }
        // the springs that open before it
        float gush = span(t, 0.5f, 5, 11, 16);
        for (int k = 0; k < 7 && gush > 0; k++) { float x = (k - 3) * 1.15f, f = clamp(t / 9 - 0.12f * Math.abs(k - 3)); for (int q = 0; q <= 5; q++) { float u = q / 5f; m.point(x * (1 + 0.35f * u), 3.4f * f * (u * 1.9f - 1.05f * u * u), 1.2f + 1.5f * u, 0.52f * (1 - 0.4f * u), alpha(q < 3 ? 0xFF2C9FBC : FOAM, gush * 0.95f * (1 - 0.5f * u))); } m.ribbon(LICK, false, 1, -t * 0.12f); }
        // what is left: the things aground, wet earth, reeds
        float left = smooth((t - 41) / 7), sink = smooth((t - 62) / 13);
        if (left > 0 && sink < 1) for (int k = 0; k < 11; k++) { float x = (k % 2 == 0 ? 1 : -1) * (2.2f + 3.6f * rnd(k, 21)), z = 4.5f + 1.75f * k, g = back((t - 40 - 0.6f * (10 - k)) / 8); if (t < 40 + 0.6f * (10 - k)) continue; turn(x, -0.3f * sink, z, k * 1.9f, 0.05f * sin(t * 0.12f + k), 0.06f * sin(t * 0.1f + k), 1.25f * g * (1 - 0.4f * sink)); sway = 0.03f; seen = 1 - sink; show(m, REEDS); }
    }

    // ------------------------------------------------------------------ First Rain
    private static final float[] RAINED = {3.4f, 0, 3.0f, -3.6f, 0, 3.6f, 4.0f, 0, -3.0f};
    private static final int[] BOW = {0xFFE86A72, 0xFFF2A65A, 0xFFF4DC6A, 0xFF7CCB7A, 0xFF62B4E4, 0xFF9A84D8};

    /** A great leaf uncurls high over him and fills like a bowl; it bends at the stem and tips, and the first rain of the world falls in big slow drops. Where they land flowers, mushrooms and grass come up under every friend, and a pale rainbow stands over them for a while. */
    private static void rain(MagicMesh m, float t) {
        if (t >= 84) return;
        float open = back(t / 11), wide = ease((t - 3) / 10), fill = smooth((t - 6) / 12), tip = smooth((t - 17) / 7), empty = smooth((t - 26) / 26), end = smooth((t - 58) / 12), y = 5.6f + 0.10f * sin(t * 0.12f), pitch = 0.62f * tip - 0.35f * end;
        if (end < 1) {
            turn(0, y + 1.4f * end, -0.4f, 0.35f, pitch, 0.05f * sin(t * 0.1f), 1.45f * (0.25f + 0.75f * open) * Math.min(1, t)); stretch(0.22f + 0.78f * wide, 1.35f - 0.35f * wide, 1); seen = 1 - end; show(m, GREAT_LEAF);
            float lvl = 0.92f * fill * (1 - empty);                             // the water stays level while the leaf tips
            if (lvl > 0.04f) {
                for (int layer = 0; layer < 2; layer++) {
                    for (int i = 0; i <= 7; i++) for (int k = 0; k <= 6; k++) { float v = i / 7f * 2 - 1, u = k / 3f - 1, r = (float) Math.sqrt(Math.max(0, 1 - v * v)), a = 1.85f * (0.35f + 0.65f * lvl), lx = u * r * 1.12f * (0.35f + 0.65f * lvl) * (1 - 0.35f * tip * Math.max(0, v)), lz = v * a * (1 - 0.18f * tip) + 0.55f * tip, ly = 0.88f * lvl + 0.04f * layer + 0.02f * sin(t * 0.3f + i * 1.3f + k) + 0.16f * tip * v; m.node(ox + xx * lx + yx * ly + zx * lz, oy + xy * lx + yy * ly + zy * lz, oz + xz * lx + yz * ly + zz * lz, layer == 0 ? 0.5f : k / 6f * 1.5f, layer == 0 ? 0.5f : i / 7f * 1.5f - t * 0.03f, alpha(layer == 0 ? blend(WATER, FOAM, 0.25f + 0.35f * Math.max(Math.abs(u), Math.abs(v))) : WHITE, layer == 0 ? 0.92f : 0.50f)); }
                    m.net(layer == 0 ? SOFT : RIBBON, false, 7);
                }
            }
            // the first water over the tip of the leaf
            float pour = span(t, 19, 23, 34, 46), px = ox + zx * 2.62f + yx * 0.9f, py = oy + zy * 2.62f + yy * 0.9f, pz = oz + zz * 2.62f + yz * 0.9f, len_ = clamp((t - 19) / 6);
            if (pour > 0) for (int layer = 0; layer < 2; layer++) { for (int q = 0; q <= 6; q++) { float f = q / 6f * len_; m.point(px + 0.9f * f * 0.34f, py - (py - 0.1f) * f * f, pz + 1.5f * f, (0.30f + 0.26f * f) * (1 - 0.25f * layer), alpha(layer == 0 ? WATER : 0xFFE4F8FC, pour * (layer == 0 ? 0.85f : 0.6f) * (q == 6 ? 0.3f : 1))); } m.ribbon(layer == 0 ? SOFT : RIBBON, false, layer == 0 ? 0 : 2, layer == 0 ? 0.5f : t * -0.14f); }
        }
        // the drops: big, few and slow
        int n = there(m, RAINED);
        float rain = span(t, 20, 23, 52, 60);
        for (int k = 0, c = m.some(16, 9); k < c && rain > 0; k++) {
            int who = k % 3 == 0 ? k / 3 % (n + 1) : -1; float period = 15 + 6 * rnd(k, 1), run = (t - 19.5f - (k < 5 ? 0 : 9 * rnd(k, 2))) / period; if (run < 0) continue;
            int cycle = (int) run; float f = run - cycle, a = (k + cycle * 7) * 2.39996f, r = who >= 0 ? 0.75f * rnd(k + cycle, 4) : 1.5f + 7.8f * (float) Math.sqrt(rnd(k + cycle * 3, 5)), gx = (who < 0 || who >= n ? 0 : spot(m, RAINED, who, 0)) + sin(a) * r, gy = who < 0 || who >= n ? 0 : spot(m, RAINED, who, 1), gz = (who < 0 || who >= n ? 0 : spot(m, RAINED, who, 2)) + cos(a) * r, fall = clamp(f / 0.72f);
            if (fall < 1) { turn(gx, gy + mix(7.2f, 0.3f, fall * (0.55f + 0.45f * fall)), gz, k, 0, 0, (0.85f + 0.45f * rnd(k, 6)) * smooth(fall * 6)); stretch(0.9f, 1.15f, 0.9f); light = FOAM; hot = 0.25f; show(m, DROP); m.sprite(SOFT, true, gx, oy, gz, 0.55f, 0, alpha(WATER, 0.45f * rain)); }
            else { float e = (f - 0.72f) / 0.28f; m.ring(0, 0.9f * e * 0.75f, alpha(FOAM, 0)); m.ring(0.03f, 0.9f * e, alpha(FOAM, 0.95f * (1 - e))); m.ring(0, 0.9f * e * 1.2f, alpha(WATER, 0)); m.turned(SOFT, false, gx, gy + 0.08f, gz, 0, 1, 0, 10, 0, 0, 0.5f, 0.5f, 0, EVEN); for (int j = 0; j < 3; j++) m.sprite(SOFT, false, gx + 0.5f * e * sin(j * 2.1f + k), gy + 0.1f + 2.0f * e * (1 - e), gz + 0.5f * e * cos(j * 2.1f + k), 0.10f, 0, alpha(0xFFA8ECF4, 1 - e)); }
        }
        // what grows under every friend, and under himself
        float wilt = smooth((t - 68) / 14);
        for (int k = 0; k <= n; k++) {
            float x = k >= n ? 0 : spot(m, RAINED, k, 0), y0 = k >= n ? 0 : spot(m, RAINED, k, 1), z = k >= n ? 0 : spot(m, RAINED, k, 2), first = 24 + 1.2f * k;
            float green = ease((t - first) / 10) * (1 - wilt); m.sign(SOFT, false, x, y0 + 0.04f, z, 0, 1, 0, 2.5f * green, 0, alpha(0xFF4FA03C, 0.80f * green));
            for (int j = 0, c = n > 2 && k < n ? 5 : 7; j < c; j++) {
                float at = first + 0.9f * j, g = back((t - at) / 7) * (1 - 0.7f * wilt), a = j * 0.898f + k, r = j % 2 == 0 ? 1.0f : 1.55f; if (t < at || wilt >= 1) continue;
                turn(x + sin(a) * r, y0 - 0.02f - 0.3f * wilt, z + cos(a) * r, a * 1.7f, 0.10f * sin(t * 0.09f + j), 0.10f * cos(t * 0.08f + j), (j % 4 == 0 ? 1.15f : j % 4 == 2 ? 1.15f : 1.0f) * g); sway = 0.02f; seen = 1 - wilt; show(m, j == 0 || j == 4 && k == n ? BLOSSOM : j == 2 ? MUSHROOM : TUSSOCK);
            }
            mend(m, x, y0, z, (t - first) / 36, k * 5, 0xFFA8F0D8);
        }
        // the rainbow turns with you, so it is always seen whole
        float bow = span(t, 30, 42, 60, 76);
        if (bow > 0) {
            m.facing(0, 2, 0, VIEW); float bx = -VIEW[0], bz = -VIEW[2], l = Math.max(1e-3f, len(bx, 0, bz)); bx = bx / l * 4.5f; bz = bz / l * 4.5f;
            float grown = smooth((t - 30) / 12); int segs = 14;
            for (int i = 0; i <= segs; i++) for (int k = 0; k <= 7; k++) { float a = PI * i / segs, r = 9.2f - 0.36f * k, on = clamp((grown * 1.2f - i / (float) segs) * 6) * smooth(sin(a) * 2.2f + 0.05f); dye(m, bx + VIEW[3] * cos(a) * r, sin(a) * r * 0.86f - 0.1f, bz + VIEW[5] * cos(a) * r, alpha(BOW[Math.max(0, Math.min(5, k - 1))], k == 0 || k == 7 ? 0 : 0.62f * bow * on)); }
            m.net(SOFT, false, 8);
        }
    }
    private static final float[] VIEW = new float[10];

    // ------------------------------------------------------------------ Ring of Winter
    private static final int FROSTY = 0xFFEAF6FF, COLD = 0xFF6FA8D8;
    /** The year ring of the hardest winter rises out of the ground, piece after piece from two sides until it closes: old wood white with frost, ice in its grain. Icicles grow inward from it, bare white saplings freeze upright inside, snow falls. Then it cracks and thaws. */
    private static void winter(MagicMesh m, float t) {
        if (t >= 84) return;
        float cold = smooth((t - 3) / 20), thaw = smooth((t - 62) / 18), on = cold * (1 - thaw);
        // the ground goes white from the edge inward
        for (int i = 0; i <= 5; i++) for (int k = 0; k <= 24; k++) { float a = TAU * (k % 24) / 24, r = i == 0 ? 0 : 9.3f * i / 5f, edge = clamp((cold * 1.7f - (1 - i / 5f)) * 2.2f); dye(m, sin(a) * r, 0.045f, cos(a) * r, alpha(blend(FROSTY, 0xFFA9CFEA, 0.5f + 0.5f * sin(k * 2.2f + i * 1.7f)), 0.86f * edge * (1 - thaw))); }
        m.net(SOFT, false, 25);
        for (int k = 0; k < 12; k++) {
            int away = Math.min(k, 11 - k); float at = 5 + 2.6f * away, g = back((t - at) / 6.5f), out = clamp((t - 62 - 5 * rnd(k, 1)) / 14), a = TAU * k / 12, jolt = span(t, 61 + 5 * rnd(k, 1), 62 + 5 * rnd(k, 1), 64, 72);
            if (t < at || out >= 1) continue;
            turn(0, -1.5f * (1 - g) - 1.3f * out * out + 0.02f * sin(t * 3 + k) * (1 - clamp((t - at) / 7)), 0, a, 0, 0, 1); hinge(0, 0, 0); if (out > 0) { ox += sin(a + 0.26f) * 0.25f * jolt; oz += cos(a + 0.26f) * 0.25f * jolt; oy += 0.12f * jolt * (k % 2 == 0 ? 1 : -1); } stretch(1, 1.55f, 1); seen = 1 - smooth((out - 0.25f) / 0.75f); light = WATER; hot = 0.35f * out; show(m, RING);
            float b = a + 0.26f; for (int j = 0; j < 2; j++) puff(m, sin(b + j * 0.2f) * 9.6f, 0.5f, cos(b + j * 0.2f) * 9.6f, 1.1f, (t - at - j * 2) / 12, k + j, FROSTY, 0.9f);
        }
        // icicles inward, in uneven groups
        for (int k = 0, n = m.some(34, 17); k < n; k++) {
            float a = TAU * (k + 0.35f * rnd(k, 3)) / n, at = 24 + 5 * rnd(k, 4), g = ease((t - at) / 5), out = smooth((t - 60 - 6 * rnd(k, 5)) / 8), y = 0.45f + 0.45f * rnd(k, 6), s = (0.8f + 1.0f * rnd(k, 7)) * g; if (g <= 0 || out >= 1) continue;
            grow(sin(a) * 8.95f, y - 0.6f * out, cos(a) * 8.95f, -sin(a), 0.30f + 0.35f * rnd(k, 8), -cos(a), k, s); seen = 1 - out; show(m, ICICLE);
        }
        for (int k = 0; k < 7; k++) {
            float a = 0.4f + k * 0.898f, r = k % 2 == 0 ? 6.4f : 4.3f, at = 21 + 1.6f * k, g = back((t - at) / 8), out = smooth((t - 60 - k) / 12); if (t < at || out >= 1) continue;
            turn(sin(a) * r, -0.4f * out, cos(a) * r, k * 1.3f, 0.05f * sin(k * 3), 0.05f * cos(k * 5), (1.25f + 0.4f * rnd(k, 9)) * g * (1 - 0.35f * out)); seen = 1 - out; light = 0xFF7A5A3C; hot = 0.5f * out; show(m, SAPLING);
        }
        // the breath of the ring: at the blow a low white wind runs in to the middle; snow stands in the air
        dust(m, 0, 0, 8.8f, 1.6f, 0.95f, (t - 25) / 17, 24, 9, FROSTY);
        float snow = span(t, 8, 22, 56, 70);
        for (int k = 0, n = m.some(44, 22); k < n && snow > 0; k++) { float f = frac(rnd(k, 11) + t * (0.011f + 0.006f * rnd(k, 12))), a = k * 2.39996f + 0.5f * sin(t * 0.04f + k), r = 9.0f * (float) Math.sqrt(rnd(k, 13)), s = snow * Math.min(1, f * 8) * Math.min(1, (1 - f) * 8); m.sprite(SOFT, false, sin(a) * r + 0.25f * sin(t * 0.1f + k), 6.2f * (1 - f) + 0.08f, cos(a) * r, 0.15f + 0.09f * rnd(k, 14), 0, alpha(WHITE, s)); }
        for (int k = 0, n = m.some(12, 6); k < n && on > 0; k++) { float a = TAU * k / n + t * 0.006f, r = 5.0f + 3.4f * rnd(k, 15); m.sprite(SMOKE, false, sin(a) * r, 0.35f, cos(a) * r, 1.5f, k + t * 0.005f, alpha(0xFFD6EAF8, 0.42f * on)); }
        float thin = span(t, 62, 70, 74, 83); if (thin > 0) for (int k = 0; k < 5; k++) pool(m, t, 5.5f * sin(k * 1.257f), 0.06f, 5.5f * cos(k * 1.257f), 1.4f * thin, thin);
    }

    // ------------------------------------------------------------------ where the next thing stands and what is done to it
    private static float ox, oy, oz, xx, xy, xz, yx, yy, yz, zx, zy, zz;
    /** How much of it is there (it crumbles pixel by pixel), how far it has turned to {@link #light}, how much its leaves move, how high the ground is, and the moment. */
    private static float seen, hot, sway, floor, now;
    private static int light;
    /** It follows the knots instead of standing straight. */
    private static boolean along;
    private static final float[] p = new float[3], w = new float[12];
    private static final int[] q = new int[4];

    /** It stands at x y z, turned by {@code yaw} (its front looks to sin, cos), then its nose goes down by {@code pitch}, then it rolls. */
    private static void turn(float x, float y, float z, float yaw, float pitch, float roll, float size) {
        float a = cos(yaw), b = sin(yaw), c = cos(pitch), d = sin(pitch), e = cos(roll), f = sin(roll);
        ox = x; oy = y; oz = z;
        xx = (a * e + b * d * f) * size; xy = c * f * size; xz = (-b * e + a * d * f) * size;
        yx = (-a * f + b * d * e) * size; yy = c * e * size; yz = (b * f + a * d * e) * size;
        zx = b * c * size; zy = -d * size; zz = a * c * size;
        seen = 1; hot = 0; sway = 0; floor = -99; light = WHITE; along = false;
    }
    /** It stands at x y z and its own y axis goes along the way given; {@code spin} turns it round that. */
    private static void grow(float x, float y, float z, float ux, float uy, float uz, float spin, float size) {
        float l = Math.max(1e-5f, len(ux, uy, uz)); ux /= l; uy /= l; uz /= l;
        float ax = uy, ay = -ux, az = 0; if (Math.abs(uz) < 0.9f) { l = Math.max(1e-4f, len(ax, ay, az)); } else { ax = 1; ay = 0; az = -ux / uz; l = len(ax, ay, az); }
        ax /= l; ay /= l; az /= l;
        float bx = ay * uz - az * uy, by = az * ux - ax * uz, bz = ax * uy - ay * ux, c = cos(spin), s = sin(spin);
        turn(x, y, z, 0, 0, 0, size);
        xx = (ax * c + bx * s) * size; xy = (ay * c + by * s) * size; xz = (az * c + bz * s) * size; yx = ux * size; yy = uy * size; yz = uz * size;
        zx = (bx * c - ax * s) * size; zy = (by * c - ay * s) * size; zz = (bz * c - az * s) * size;
    }
    /** Another size along each of its axes. */
    private static void stretch(float a, float b, float c) { xx *= a; xy *= a; xz *= a; yx *= b; yy *= b; yz *= b; zx *= c; zy *= c; zz *= c; }
    /** This point of the thing is what stands at the place given (the hinge it turns round). */
    private static void hinge(float x, float y, float z) { ox -= xx * x + yx * y + zx * z; oy -= xy * x + yy * y + zy * z; oz -= xz * x + yz * y + zz * z; }

    private static void put(Props.Model d, float x, float y, float z) {
        if (along) {
            float f = clamp(y / d.high) * (kn - 1.001f); int i = (int) f, a = i * 9, b = a + 9; f -= i;
            float s = mix(KR[i], KR[i + 1], f);
            p[0] = mix(KX[i], KX[i + 1], f) + (mix(KF[a + 3], KF[b + 3], f) * x + mix(KF[a + 6], KF[b + 6], f) * z) * s;
            p[1] = mix(KY[i], KY[i + 1], f) + (mix(KF[a + 4], KF[b + 4], f) * x + mix(KF[a + 7], KF[b + 7], f) * z) * s;
            p[2] = mix(KZ[i], KZ[i + 1], f) + (mix(KF[a + 5], KF[b + 5], f) * x + mix(KF[a + 8], KF[b + 8], f) * z) * s;
        } else { p[0] = ox + xx * x + yx * y + zx * z; p[1] = oy + xy * x + yy * y + zy * z; p[2] = oz + xz * x + yz * y + zz * z; }
    }

    private static void show(MagicMesh m, Props.Model d) { show(m, d, -1); }
    /** Draws a thing where it was put. {@code parts} = a bit for every part that is wanted. */
    private static void show(MagicMesh m, Props.Model d, int parts) {
        if (seen <= 0.02f) return;
        float ex = m.eye(0), ey = m.eye(1), ez = m.eye(2), left = seen >= 1 ? 1 : 0.33f * seen;
        for (int i = 0; i < d.faces; i++) {
            if ((parts >> d.part[i] & 1) == 0) continue;
            int kind = d.kind[i];
            for (int k = 0; k < 4; k++) {
                int a = i * 12 + k * 3; put(d, d.at[a], d.at[a + 1], d.at[a + 2]);
                float s = kind == LEAFS && sway > 0 ? sway * sin(now * 0.17f + d.at[a] * 1.3f + d.at[a + 2] * 0.9f + d.at[a + 1] * 0.5f) : 0;
                w[k * 3] = p[0] + s; w[k * 3 + 1] = Math.max(floor, p[1] + s * 0.4f); w[k * 3 + 2] = p[2] - s * 0.6f;
            }
            float ax = w[6] - w[0], ay = w[7] - w[1], az = w[8] - w[2], bx = w[9] - w[3], by = w[10] - w[4], bz = w[11] - w[5], nx = ay * bz - az * by, ny = az * bx - ax * bz, nz = ax * by - ay * bx, l = len(nx, ny, nz);
            if (l < 1e-7f) continue;
            nx /= l; ny /= l; nz /= l;
            float vx = ex - w[0], vy = ey - w[1], vz = ez - w[2];
            if (nx * vx + ny * vy + nz * vz <= 0) { if (kind != LEAFS) continue; nx = -nx; ny = -ny; nz = -nz; }
            float lit = kind == GLOW ? 1.1f : kind == LEAFS ? 0.94f + 0.10f * ny : 0.86f + 0.17f * ny + 0.17f * (nx * 0.55f - nz * 0.83f), shine = 0;
            if (kind == METAL) { float v = 1 / Math.max(1e-3f, len(vx, vy, vz)), hx = vx * v + 0.36f, hy = vy * v + 0.78f, hz = vz * v - 0.51f; shine = Math.max(0, (nx * hx + ny * hy + nz * hz) / Math.max(1e-4f, len(hx, hy, hz))); shine *= shine; shine *= shine; shine *= shine; shine *= 0.5f * shine; }
            int u = i * 8;
            for (int k = 0; k < 4; k++) {
                int c = d.col[i * 4 + k]; float dim = 1.25f * mix(lit, 1, 0.7f * hot);
                c = blend(c, light, hot * 0.8f); c = blend(c, WHITE, shine);
                q[k] = (int) (250 * left) << 24 | Math.min(255, (int) ((c >> 16 & 255) * dim)) << 16 | Math.min(255, (int) ((c >> 8 & 255) * dim)) << 8 | Math.min(255, (int) ((c & 255) * dim));
            }
            m.node(w[0], w[1], w[2], d.uv[u], d.uv[u + 1], q[0]); m.node(w[3], w[4], w[5], d.uv[u + 2], d.uv[u + 3], q[1]); m.node(w[9], w[10], w[11], d.uv[u + 6], d.uv[u + 7], q[3]); m.node(w[6], w[7], w[8], d.uv[u + 4], d.uv[u + 5], q[2]);
            m.net(KIT, false, 2);
        }
    }
    private static float len(float x, float y, float z) { return (float) Math.sqrt(x * x + y * y + z * z); }

    // ------------------------------------------------------------------ knots: the way a creeper takes
    private static final int KNOTS = 14;
    private static final float[] KX = new float[KNOTS], KY = new float[KNOTS], KZ = new float[KNOTS], KR = new float[KNOTS], KF = new float[KNOTS * 9];
    private static int kn;
    private static void knot(float x, float y, float z, float r) { if (kn < KNOTS) { KX[kn] = x; KY[kn] = y; KZ[kn] = z; KR[kn++] = r; } }
    /** Works out the way (0-2), the x side (3-5) and the z side (6-8) at every knot; the next {@link #show} follows them. */
    private static void follow() {
        float bx = 0.31f, by = 0.17f, bz = 0.93f;
        for (int i = 0; i < kn; i++) {
            int a = Math.max(0, i - 1), b = Math.min(kn - 1, i + 1), o = i * 9;
            float x = KX[b] - KX[a], y = KY[b] - KY[a], z = KZ[b] - KZ[a], l = Math.max(1e-5f, len(x, y, z)); x /= l; y /= l; z /= l;
            float d = bx * x + by * y + bz * z; bx -= d * x; by -= d * y; bz -= d * z; l = len(bx, by, bz);
            if (l < 0.02f) { bx = y; by = z; bz = x; d = bx * x + by * y + bz * z; bx -= d * x; by -= d * y; bz -= d * z; l = Math.max(1e-4f, len(bx, by, bz)); }
            bx /= l; by /= l; bz /= l;
            KF[o] = x; KF[o + 1] = y; KF[o + 2] = z; KF[o + 6] = bx; KF[o + 7] = by; KF[o + 8] = bz;
            KF[o + 3] = y * bz - z * by; KF[o + 4] = z * bx - x * bz; KF[o + 5] = x * by - y * bx;
        }
        turn(0, 0, 0, 0, 0, 0, 1); along = true;
    }

    // ------------------------------------------------------------------ earth, leaves, water, light
    /** A coordinate of the k-th friend or foe: the game's, or the example's. */
    private static float spot(MagicMesh m, float[] own, int k, int axis) { return m.places < 0 ? own[k * 3 + axis] : m.place[k * 3 + axis]; }
    private static int there(MagicMesh m, float[] own) { return m.places < 0 ? own.length / 3 : Math.min(4, m.places); }
    /** A puff of dust or spray that swells and thins out, {@code e} 0..1 its life. */
    private static void puff(MagicMesh m, float x, float y, float z, float half, float e, int salt, int argb, float on) {
        if (e <= 0 || e >= 1) return;
        m.sprite(SMOKE, false, x, y, z, half * (0.45f + 0.75f * ease(e)), salt * 1.9f + e * 0.7f, alpha(argb, on * smooth(e * 7) * (1 - smooth((e - 0.35f) / 0.65f))));
    }
    /** Dust that rolls outward along the ground from a blow. */
    private static void dust(MagicMesh m, float x, float z, float r0, float r1, float high, float e, int n, int salt, int argb) {
        if (e <= 0 || e >= 1) return;
        for (int k = 0, s = m.some(n, 6); k < s; k++) { float a = TAU * (k + rnd(k, salt)) / s, d = mix(r0, r1, ease(e) * (0.7f + 0.3f * rnd(k, salt + 1))), h = high * (0.6f + 0.8f * rnd(k, salt + 2)); puff(m, x + sin(a) * d, h * (0.35f + 0.5f * e), z + cos(a) * d, h, e, k + salt, blend(argb, WHITE, 0.18f * rnd(k, salt + 3)), 0.85f); }
    }
    /** Single leaves thrown up from a place that float down again. {@code e} 0..1. */
    private static void leaves(MagicMesh m, float x, float y, float z, float r, float up, float e, int n, int salt, float size) {
        if (e <= 0 || e >= 1) return;
        for (int k = 0, s = m.some(n, 5); k < s; k++) {
            float a = k * 2.39996f + salt, d = r * ease(e) * (0.35f + 0.65f * rnd(k, salt)), h = up * (0.4f + 0.6f * rnd(k, salt + 1)) * (1 - (2 * e - 0.55f) * (2 * e - 0.55f) / 2.1f) + 0.35f * sin(now * 0.3f + k);
            m.sprite(LEAF, false, x + sin(a) * d, Math.max(0.12f, y + h), z + cos(a) * d, size * (0.7f + 0.6f * rnd(k, salt + 2)), now * 0.12f * (k % 2 == 0 ? 1 : -1) + k, alpha(k % 5 == 0 ? GOLD : k % 2 == 0 ? LEAFY : 0xFF5C9634, 0.98f * smooth(e * 8) * (1 - smooth((e - 0.75f) * 4))));
        }
    }
    /** A clod or stone on its throw: from x y z outward to {@code far} and {@code up} high; {@code e} 0..1. */
    private static void thrown(MagicMesh m, Props.Model d, float x, float z, float a, float from, float far, float up, float e, float size, int salt) {
        if (e <= 0 || e >= 1.6f) return;
        float f = Math.min(1, e), r = mix(from, far, f), y = up * 4 * f * (1 - f) + 0.12f * size;
        turn(x + sin(a) * r, y, z + cos(a) * r, salt + 2.2f * f, 2.6f * f * (1 - 0.12f * (salt % 3)), 1.4f * f, size * smooth(e * 8)); seen = 1 - smooth((e - 1.05f) / 0.5f);
        show(m, d);
    }
    /** A soft shape without a picture in it, its corners in the order of a net. */
    private static void dye(MagicMesh m, float x, float y, float z, int argb) { m.node(x, y, z, 0.5f, 0.5f, argb); }
    /** Little lights that climb over somebody's body, and a soft shine round it. */
    private static void mend(MagicMesh m, float x, float y, float z, float e, int salt, int tint) {
        if (e <= 0 || e >= 1) return;
        float on = smooth(e * 6) * (1 - smooth((e - 0.6f) / 0.4f));
        m.sprite(SOFT, true, x, y + 1.0f, z, 1.3f, 0, alpha(tint, 0.30f * on));
        for (int k = 0, n = m.some(9, 5); k < n; k++) { float f = frac(e * 1.4f + rnd(k, salt)), a = k * 2.4f + salt + f * 1.2f, r = 0.42f, s = sin(PI * f) * on; m.sprite(k % 3 == 0 ? SPARK : SOFT, true, x + cos(a) * r, y + 0.1f + 2.0f * f, z + sin(a) * r, k % 3 == 0 ? 0.2f : 0.10f, a, alpha(k % 2 == 0 ? WHITE : tint, s)); }
    }
}
