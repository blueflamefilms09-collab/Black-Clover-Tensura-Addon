package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Poison Plant Magic: real toxic plants built from blocks (nightshade, foxglove, nettle, hemlock, pitcher, flytrap, thorn apple, monkshood, castor, aloe, bracken), deep purple and acid green. */
final class PoisonPlantSpells extends MagicArt {
    private static final String[] PAGES = {"attribute_bolt", "attribute_cut", "attribute_field", "attribute_domain", "attribute_guard", "trap_maw", "spore_burst", "antivenom_graft",
        "pitcher_swallow", "thorn_volley", "nightshade_dart", "stinging_nettle_whip", "venom_pod_burst", "foxglove_seize", "hemlock_haze"};
    private static final int KIT = NAMES.length - 1;
    private static final PaintFigure THORN = fig("thorn"), SPINE = fig("spine"), DART = fig("dart"), BELL = fig("bell"), BERRY = fig("berry"), FOXGLOVE = fig("foxglove"), HEMLOCK = fig("hemlock"),
        BUD = fig("bud"), LEAF = fig("nettleleaf"), PITCHER = fig("pitcher"), JAW = fig("jaw"), POD = fig("pod"), SEED = fig("seed"), HOOD = fig("hood"), CASTOR = fig("castor"),
        ALOE = fig("aloe"), FROND = fig("frond"), SPIRE = fig("spire"), UMBEL = fig("umbel"), BUSH = fig("bush");
    private static PaintFigure fig(String n) { return new PaintFigure("poison_plant_" + n, KIT); }

    private static final int VEN = 0xFF8E36C6, VEN_D = 0xFF260838, ACID = 0xFFB4F028, ACID_D = 0xFF356A06, PALE = 0xFFECFFA0, STEM = 0xFF5E8A30, STEM_D = 0xFF1C3010,
        LILAC = 0xFFE072CC, BERRY_C = 0xFF2A1A44, GOLD = 0xFFF0C440, GOLD_D = 0xFF8A5A10, DIRT = 0xFF9A6E44, DIRT_D = 0xFF3A2414, BONE = 0xFFF2F6DC;

    @Override String[] pages() { return PAGES; }

    // ------------------------------------------------------------------ shared pieces
    private static void put(MagicMesh m, PaintFigure f, float x, float y, float z, float s, float yaw, float tip) {
        if (s < 0.002f) return; PaintFigure.rest(); f.draw(m, x, y, z, s, yaw, tip, -99, 99, 0.1f, 0xFFFFFFFF);
    }
    /** A figure that flies along d, rolled about its own length. */
    private static void fly(MagicMesh m, PaintFigure f, float x, float y, float z, float dx, float dy, float dz, float s, float roll) {
        if (s < 0.002f) return; PaintFigure.rest(); PaintFigure.bend(0, 0, 0, roll); f.draw(m, x, y, z, s, (float) Math.atan2(dx, dz), -(float) Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)), -99, 99, 0.1f, 0xFFFFFFFF);
    }
    /** The joints first..first+n-1 lie round the middle; each leans out by a (in when a is below 0). */
    private static void open(int first, int n, float a) {
        for (int k = 0; k < n; k++) { float g = k * TAU / n; PaintFigure.bend(first + k, a * cos(g), 0, -a * sin(g)); }
    }
    /** Grows past its size and settles. */
    private static float pop(float t) { if (t <= 0) return 0; if (t >= 1) return 1; float u = t - 1; return 1 + 2.7f * u * u * u + 1.7f * u * u; }
    private static void cube(MagicMesh m, float x, float y, float z, float h, float spin, int dark, int light) {
        if (h < 0.008f) return; float c = cos(spin) * h, s = sin(spin) * h; box(m, x, y, z, c, 0, s, 0, h, 0, -s, 0, c, dark, light, 1);
    }
    private static void glow(MagicMesh m, float x, float y, float z, float r, int c, float a) { if (a > 0.02f && r > 0.02f) m.sprite(SOFT, true, x, y, z, r, 0, alpha(c, a)); }
    private static void gas(MagicMesh m, float ground, float x, float y, float z, float r, int dark, int light, float thick, int seed, float t) {
        FlowSoft.floor = ground; FlowSoft.puff(m, x, y, z, r, dark, light, thick, seed, t); FlowSoft.floor = FlowSoft.AIR;
    }
    /** A wet drop of venom, drawn out along v, with its white spot of sky. */
    private static void drop(MagicMesh m, float x, float y, float z, float vx, float vy, float vz, float r, float t, int seed, boolean purple) {
        if (r < 0.015f) return;
        FlowWet.dye(purple ? 0xFF2C0844 : 0xFF2F5A06, purple ? 0xFFA044DC : 0xFFA8E81E, 0xFFFAFFE0); FlowWet.glob(m, x, y, z, vx, vy, vz, r, 0.8f, t, seed, 7, 1);
    }
    /** Sap and shredded leaves thrown out of a plant that bursts: fat wet drops in a ring, torn leaves that turn as they fall, froth, and a ragged stain. */
    private static void splash(MagicMesh m, float x, float y, float z, float reach, float high, float e, int salt) {
        if (e <= 0 || e >= 1) return;
        float fade = 1 - smooth((e - 0.6f) / 0.4f), o = reach * (0.4f + 0.6f * ease(e * 2));
        band(m, x, y + 0.03f, z, 0, o * 0.8f, alpha(0xFF2F5A06, 0.85f * fade), alpha(0xFF4C8A0C, 0.7f * fade));
        band(m, x, y + 0.035f, z, o * 0.8f, o * 1.15f, alpha(0xFF3A0C58, 0.75f * fade), alpha(0xFF3A0C58, 0));
        for (int i = 0, n = m.some(10, 5); i < n; i++) {
            float a = i * TAU / n + salt + 0.4f * rnd(i, salt), d = reach * (0.5f + 0.7f * rnd(i, salt + 3)) * ease(e), up = high * (0.5f + rnd(i, salt + 4)) * 4 * e * (1 - e);
            drop(m, x + cos(a) * d, y + 0.15f + up, z + sin(a) * d, cos(a), 2 - 4 * e, sin(a), (0.1f + 0.1f * rnd(i, salt + 5)) * (1 - e * 0.7f) * Math.min(1.5f, reach), e * 20, i, i % 3 == 0);
        }
        for (int i = 0, n = m.some(18, 9); i < n; i++) {                                     // torn leaves
            float a = i * 2.39996f + salt, d = reach * (0.35f + 0.9f * rnd(i, salt)) * ease(e), up = high * (0.4f + 1.2f * rnd(i, salt + 1)) * 4 * e * (1 - e), turn = e * 9 + i, l = (0.35f + 0.3f * rnd(i, salt + 2)) * Math.min(1.4f, reach) * fade;
            petal(m, x + cos(a) * d, y + 0.1f + up, z + sin(a) * d, cos(turn) * l, sin(turn) * l, sin(a + turn) * l, l * 0.34f, i % 3 == 0 ? VEN_D : STEM_D, i % 3 == 0 ? VEN : i % 3 == 1 ? 0xFF6CC030 : ACID);
        }
        for (int i = 0, n = m.some(14, 7); i < n; i++) {                                     // froth
            float a = i * 2.39996f + salt * 2, d = reach * (0.3f + 0.75f * rnd(i, salt + 6)) * ease(e);
            cube(m, x + cos(a) * d, y + 0.07f + 0.1f * sin(PI * e) * rnd(i, salt + 7), z + sin(a) * d, (0.05f + 0.06f * rnd(i, salt + 8)) * fade, a, 0xFFB8E070, 0xFFF8FFE4);
        }
    }
    /** Clods of earth with a green top, thrown up; {@code e} 0..1. */
    private static void clods(MagicMesh m, float x, float ground, float z, float reach, float high, float size, float e, int many, int salt) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, n = m.some(many, many / 3); i < n; i++) {
            float a = i * 2.39996f + salt, d = reach * (0.35f + 0.65f * rnd(i, salt)) * ease(e), y = ground + high * (0.4f + 0.9f * rnd(i, salt + 1)) * 4 * e * (1 - e), s = size * (0.6f + 0.8f * rnd(i, salt + 2)) * (1 - e * e);
            cube(m, x + cos(a) * d, y + s, z + sin(a) * d, s, a + e * 6, DIRT_D, i % 3 == 0 ? 0xFF6CA83C : DIRT);
        }
    }
    /** Square motes (spores, pollen) that rise and circle in a round room. */
    private static void motes(MagicMesh m, float x, float y, float z, float r, float high, float size, int many, int salt, float t, float on, int dark, int light) {
        if (on <= 0.03f) return;
        for (int i = 0, n = m.some(many, many / 3); i < n; i++) {
            float f = frac(t * 0.022f * (0.6f + 0.8f * rnd(i, salt)) + rnd(i, salt + 1)), a = i * 2.39996f + salt + t * 0.02f, q = r * (0.2f + 0.8f * (float) Math.sqrt(rnd(i, salt + 2)));
            if (len(m.eye(0) - x - cos(a) * q, m.eye(1) - y - high * f, m.eye(2) - z - sin(a) * q) < 4.5f) continue;
            cube(m, x + cos(a) * q, y + high * f, z + sin(a) * q, size * (0.6f + 0.8f * rnd(i, salt + 3)) * sin(PI * f) * on, a + t * 0.1f, dark, light);
        }
    }
    private static void band(MagicMesh m, float x, float y, float z, float r0, float r1, int a, int b) {
        if (r1 <= 0.05f || (a >>> 24) + (b >>> 24) < 6) return; int n = m.some(30, 14);
        for (int i = 0; i <= n; i++) { float g = i * TAU / n; m.node(x + cos(g) * r0, y, z + sin(g) * r0, 0.5f, 0.5f, a); m.node(x + cos(g) * r1, y, z + sin(g) * r1, 0.5f, 0.5f, b); }
        m.net(SOFT, false, 2);
    }
    /** A wave on the ground that runs out to r: a bright front with a tail. */
    private static void wave(MagicMesh m, float x, float y, float z, float r, float e, int c, float on) {
        if (e <= 0 || e >= 1) return; float o = r * ease(e), w = 0.25f * r * (1 - 0.6f * e), a = on * (1 - e * e);
        band(m, x, y, z, Math.max(0, o - w), o, alpha(c, 0), alpha(c, a)); band(m, x, y, z, o, o + 0.15f * w + 0.06f, alpha(PALE, a), alpha(c, 0));
    }
    /** A creeping root over the ground with a line of venom in it; g how far it has grown. */
    private static void root(MagicMesh m, float x0, float z0, float x1, float z1, float y, float g, float half, float wild, int seed, int body, int vein) {
        if (g <= 0.03f || half < 0.008f) return; g = Math.min(1, g);
        float dx = x1 - x0, dz = z1 - z0, l = Math.max(1e-3f, len(dx, dz, 0)), px = -dz / l, pz = dx / l; int n = 7;
        for (int o = 0; o < 2; o++) {
            for (int i = 0; i <= n; i++) {
                float f = i / (float) n * g, k = (rnd(i, seed) - 0.5f) * wild * sin(PI * Math.min(0.97f, f + 0.03f)) * 2;
                m.point(x0 + dx * f + px * k, y + 0.014f * o, z0 + dz * f + pz * k, half * (o == 0 ? 1f : 0.3f) * (1 - 0.7f * i / n), o == 0 ? body : vein);
            }
            m.ribbon(MOON, false, 0, 0.5f);
        }
    }
    /** A flat leaf or petal of two points, standing in the plane given by its side. */
    private static void petal(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float half, int dark, int light) {
        if (half < 0.006f) return;
        float l = Math.max(1e-4f, len(dx, dy, dz)), sx = -dz / l, sz = dx / l, sy = 0.35f;
        m.point(x, y, z, half * 0.15f, dark); m.point(x + dx * 0.55f, y + dy * 0.55f, z + dz * 0.55f, half, light); m.point(x + dx, y + dy, z + dz, 0.004f, dark);
        m.blade(MOON, false, 0, 0.5f, sx, sy, sz);
    }

    // ------------------------------------------------------------------ casts
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        switch (spell) {
            case 0 -> thornCast(m, t, dur, len, p);
            case 2 -> bulbCast(m, t, dur, len, p);
            case 5 -> seedCast(m, t, dur, len);
            case 6 -> fernCast(m, t, dur, len);
            case 8 -> tendrilCast(m, t, dur, len);
            case 9 -> volleyCast(m, t, dur, len);
            case 10 -> dartCast(m, t, dur, len, p);
            case 11 -> nettleCast(m, t, dur, len);
            case 12 -> podLob(m, t, dur, len);
            case 13 -> { if (len >= 2.5f) foxglove(m, t, dur, len); }
            default -> { return false; }
        }
        return true;
    }

    /** Venom Thorn: a great hooked thorn, two vines wound round its flight, two broad poison leaves flung open beside the hand. */
    private void thornCast(MagicMesh m, float t, float dur, float L, float p) {
        float u = clamp(t / dur), x = 2.0f + (Math.max(3, L) - 2.0f) * u, near = smooth(x / 6), s = p * 0.092f * (0.6f + 0.4f * near);
        float e = t / 11;
        if (e < 1) {
            float g = pop(e * 1.8f) * (1 - smooth((e - 0.65f) / 0.35f));
            for (int side = -1; side <= 1; side += 2) {
                PaintFigure.rest(); CASTOR.draw(m, 1.6f, -0.55f, side * 0.95f, 0.06f * g, side * (1.1f - 0.4f * e), -0.55f, -99, 99, 0.1f, 0xFFFFFFFF);
                drop(m, 1.4f, 0.2f + 0.9f * e, side * (1.2f + 1.2f * e), 0, 1, side, 0.14f * (1 - e), t, side + 3, false);
            }
        }
        float off = (1 - smooth(u * 1.15f)) * 1.0f, hy = off * 0.9f, hz = off * 1.7f;
        fly(m, THORN, x, hy, hz, 1, -0.06f * off, -0.12f * off, s * 2.3f, t * 0.55f);
        glow(m, x + 1.5f, hy, hz, 1.6f * p, ACID, 0.45f);
        if (t < 9) for (int i = 0; i < 9; i++) { float a = i * TAU / 9, r = 1.0f + 2.0f * ease(t / 9); drop(m, 2.0f, sin(a) * r, cos(a) * r, 0, sin(a), cos(a), 0.26f * (1 - t / 9), t, i, i % 2 == 0); }
        for (int i = 0; i < 9; i++) {                                                          // hooked thorns sprout from the ground where it has passed, both sides
            float q = 2.2f + i * (Math.max(3, L) - 2) / 10f, born = dur * (q - 2) / Math.max(1, L - 2), a = (t - born) / 4; if (a <= 0) continue;
            float side = i % 2 == 0 ? 1 : -1, g = pop(a) * (1 - smooth((t - dur + 6) / 6)), z = side * (2.0f + 0.4f * rnd(i, 6));
            if (g <= 0.02f) continue;
            for (int k = 0; k < 3; k++) { float h = (2.5f - 0.7f * k) * g; thorn(m, q + 0.45f * k, -1.5f, z + side * 0.3f * k, 0.35f * h, h, side * (0.35f + 0.3f * k) * h, 0.24f * g, VEN_D, k == 1 ? ACID : VEN); }
            petal(m, q, -1.45f, z, -0.3f, 0.3f * g, side * 0.9f * g, 0.34f * g, STEM_D, 0xFF5CA030);
            cube(m, q - 0.4f, -1.4f, z - side * 0.3f, 0.11f * g, i, 0xFF2F5A06, ACID);
        }
        for (int k = 0; k < 2; k++) {                                                          // the two vines
            int n = 14, c = 0;
            for (int i = 0; i < n; i++) {
                float back = 0.5f + i * 0.5f, q = x - back; if (q < 0.4f) break;
                float a = back * 0.95f - t * 0.6f + k * PI, r = Math.min(2.3f, 0.6f + back * 0.45f) * (0.3f + 0.7f * near), o = off * clamp(1 - back / 8);
                X[c] = q; Y[c] = sin(a) * r + o * 0.9f; Z[c] = cos(a) * r + o * 1.7f; W[c] = 0.36f * p * (1 - i / (float) n) + 0.03f; c++;
            }
            if (c > 2) {
                stem(m, c, 4, k == 0 ? STEM_D : VEN_D, k == 0 ? STEM : VEN, 0, 0, t);
                for (int i = 2; i < c - 1; i += 3) petal(m, X[i], Y[i], Z[i], -0.5f, Y[i] * 0.7f, Z[i] * 0.7f, 0.62f * p * (1 - i / (float) c), STEM_D, k == 0 ? ACID : VEN);
            }
        }
        for (int i = 0; i < 5; i++) {
            float f = frac(t * 0.09f + i * 0.21f), q = x - 0.8f - 4.5f * f; if (q < 0.8f) continue;
            drop(m, q, -0.2f - 0.9f * f * f, (rnd(i, 3) - 0.5f) * 0.9f, 1, 1.4f * f, 0, 0.13f * p * (1 - f), t, i, i % 2 == 0);
        }
        m.point(Math.max(0.8f, x - 7), 0, 0, 0.02f, alpha(VEN, 0)); m.point(Math.max(0.8f, x - 0.6f), hy, hz, 0.6f * p, alpha(ACID, 0.55f)); m.ribbon(STREAK, true, 1, -t * 0.08f);
    }

    /** Miasma Bloom is carried out as a swollen seed pod that sails high and leaks gas. */
    private void bulbCast(MagicMesh m, float t, float dur, float L, float p) {
        float u = clamp(t / dur);
        for (int i = 6; i >= 1; i--) {
            float v = u - i * 0.075f; if (v < 0) continue;
            float x = 0.8f + (L - 0.8f) * v, y = 3.0f * sin(PI * v) - 0.4f * v;
            gas(m, -1.5f, x, y, (rnd(i, 5) - 0.5f) * 1.6f, 0.55f + 0.16f * i, i % 2 == 0 ? 0xFF260838 : 0xFF2C4A0A, i % 2 == 0 ? 0xFFA050CC : 0xFFB4E83C, 0.75f - i * 0.08f, i, t);
        }
        float x = 0.8f + (L - 0.8f) * u, y = 3.0f * sin(PI * u) - 0.4f * u, s = 0.125f * (0.4f + 0.6f * smooth(u * 3));
        PaintFigure.rest(); open(1, 4, 0.12f * sin(t * 1.3f)); POD.draw(m, x, y - 0.5f, 0, s, t * 0.55f, t * 0.35f, -99, 99, 0.1f, 0xFFFFFFFF);
        glow(m, x, y, 0, 1.5f, ACID, 0.35f);
        float e = t / 8; if (e < 1) for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + 0.5f; petal(m, 1.2f, sin(a) * 0.3f, cos(a) * 0.3f, 0.3f, sin(a) * (0.6f + 1.1f * ease(e)), cos(a) * (0.6f + 1.1f * ease(e)), 0.55f * (1 - e), VEN_D, VEN); }
    }

    /** A burr seed flung to where the trap will open, two leaves whirling behind it. */
    private void seedCast(MagicMesh m, float t, float dur, float L) {
        float u = clamp(t / dur), x = 1.6f + (L - 1.6f) * u, y = 2.6f * sin(PI * u) - 1.2f * u * u;
        fly(m, SEED, x, y, 0, 1, sin(t * 0.7f), cos(t * 0.7f), 0.45f * (0.4f + 0.6f * smooth(u * 4)), t * 0.9f);
        glow(m, x, y, 0, 2.0f, ACID, 0.4f);
        for (int k = 0; k < 2; k++) {
            float a = t * 1.1f + k * PI; petal(m, x, y, 0, -0.9f, sin(a) * 3.2f, cos(a) * 3.2f, 1.0f, STEM_D, k == 0 ? ACID : VEN);
        }
        for (int k = 0; k < 2; k++) {
            for (int i = 0; i < 10; i++) { float v = u - i * 0.04f; if (v <= 0) break; float a = i * 0.8f - t * 0.8f + k * PI, o = Math.min(1.8f, 0.3f * i); m.point(1.6f + (L - 1.6f) * v, 2.6f * sin(PI * v) - 1.2f * v * v + sin(a) * o, cos(a) * o, 0.5f * (1 - i / 10f), alpha(k == 0 ? ACID : VEN, 1 - i / 10f)); }
            m.ribbon(FLAME, false, 1, -t * 0.1f);
        }
    }

    /** Spore Burst: two bracken fronds uncurl beside you, lash forward and shake out a cone of rust-gold and green spores. */
    private void fernCast(MagicMesh m, float t, float dur, float L) {
        float out = ease(clamp(t / 6)), fade = 1 - smooth((t - dur * 0.62f) / (dur * 0.38f));
        float grow = pop(t / 4) * (1 - smooth((t - dur + 7) / 7));
        for (int side = -1; side <= 1; side += 2) {
            float curl = 0.75f * (1 - smooth(t / 7)), lash = 0.75f * smooth((t - 3) / 5) * (1 - smooth((t - 12) / 9));
            PaintFigure.rest(); for (int j = 1; j < 5; j++) PaintFigure.bend(j, curl + lash * 0.22f, 0, -side * (0.18f + 0.16f * lash));
            PaintFigure.bend(0, lash, 0, -side * (0.3f + 0.3f * lash));
            FROND.draw(m, 0.9f, -1.5f, side * 1.55f, 0.078f * grow, PI / 2 - side * 0.35f, 0, -99, 99, 0.1f, 0xFFFFFFFF);
        }
        float reach = Math.max(3, L) * out;
        for (int i = 0, n = m.some(26, 12); i < n; i++) {                                     // the cloud of spore smoke
            float f = 0.14f + 0.86f * frac(rnd(i, 7) + t * 0.008f), x = reach * f + 0.6f, w = x * 0.55f, a = i * 2.39996f, q = (float) Math.sqrt(rnd(i, 8)) * w;
            gas(m, -1.5f, x, -0.2f + sin(a) * q * 0.45f, cos(a) * q, (0.3f + 0.13f * x) * fade, i % 3 == 0 ? 0xFF2C4A0A : i % 3 == 1 ? 0xFF5A3A08 : 0xFF2C0A40, i % 3 == 0 ? 0xFFC0EC48 : i % 3 == 1 ? 0xFFE8B838 : 0xFF9C4EC8, 0.6f * fade, i, t);
        }
        for (int i = 0, n = m.some(110, 40); i < n; i++) {                                    // the square spores
            float f = frac(rnd(i, 9) + t * 0.02f * (0.5f + rnd(i, 10))), x = reach * f + 0.8f, a = i * 2.39996f + t * 0.06f, q = (float) Math.sqrt(rnd(i, 11)) * x * 0.6f;
            cube(m, x, -0.1f + sin(a) * q * 0.55f - 0.5f * f * (t / dur), cos(a) * q, (0.035f + 0.075f * rnd(i, 12)) * fade * smooth(x / 2), a + t * 0.2f, i % 3 == 0 ? ACID_D : GOLD_D, i % 3 == 0 ? PALE : GOLD);
        }
        float e = (t - 2) / 9; if (e > 0 && e < 1) for (int k = 0; k < 2; k++) {              // the fronts of the burst
            float x = 1 + (L - 1) * ease(e) - k * 1.3f; if (x > 0.8f) ripple(m, x, 0, 0, 1, 0, 0, x * 0.62f + 0.6f, 0.5f + 0.3f * e, alpha(k == 0 ? GOLD : ACID, 1 - e));
        }
    }

    /** The pitcher's tendrils: two coiled stalks that whip out from your sides and close on the foe. */
    private void tendrilCast(MagicMesh m, float t, float dur, float L) {
        float g = ease(clamp(t / (dur * 0.5f))), fade = 1 - smooth((t - dur * 0.7f) / (dur * 0.3f)); int n = 20;
        for (int side = -1; side <= 1; side += 2) {
            for (int i = 0; i < n; i++) {
                float f = i / (n - 1f) * g, x = 0.6f + (L - 0.6f) * f, a = f * 17 - t * 0.9f + side, r = 0.6f * sin(PI * f) * (1 - 0.4f * g) + 0.05f;
                float lasso = smooth((f - 0.82f) / 0.18f) * g;
                X[i] = x + 0.5f * sin(a * 1.6f) * lasso; Y[i] = sin(a) * r + (side > 0 ? 1.4f : -0.2f) * sin(PI * f) + 0.45f * sin(f * 40 + side) * lasso; Z[i] = cos(a) * r + side * 2.1f * sin(PI * f) + 0.8f * cos(f * 40) * lasso; W[i] = (0.27f - 0.15f * f) * fade * Math.min(1, 0.25f + f * 4) + 0.01f;
            }
            stem(m, n, 5, VEN_D, STEM, 0, 0, t);
            for (int i = 2; i < n - 2; i += 3) { float a = i * 2.3f; petal(m, X[i], Y[i], Z[i], -0.4f, sin(a) * 0.9f, cos(a) * 0.9f, 0.4f * fade, STEM_D, i % 2 == 0 ? ACID : 0xFF5CA030); }
            cube(m, X[n - 1], Y[n - 1], Z[n - 1], 0.3f * fade, t * 0.5f, VEN_D, 0xFFCC3466);
        }
    }

    /** Toxic Thorn Volley: a fan of five spines stands round you, then each one curves in on the mark. */
    private void volleyCast(MagicMesh m, float t, float dur, float L) {
        float hit = Math.max(6, Math.min(dur - 3, L / 1.4f));
        for (int k = 0; k < 5; k++) {
            float a = (k - 2) * 0.62f, sz = sin(a) * 3.2f, sy = cos(a) * 2.3f - 0.75f, u = clamp((t - 2 - k * 0.6f) / (hit - 2)), v = u * u * 0.4f + u * 0.6f;
            float x = 0.9f + (L - 0.9f) * v, bow = (1 - v) * (1 + 1.3f * v), y = sy * bow, z = sz * bow;
            float v2 = Math.min(1, v + 0.04f), b2 = (1 - v2) * (1 + 1.3f * v2), dx = (L - 0.9f) * (v2 - v), dy = sy * (b2 - bow), dz = sz * (b2 - bow);
            if (u <= 0) { dx = 0.7f; dy = sy * 0.5f; dz = sz * 0.5f; }
            float g = pop(t / 3) * (u >= 1 ? 1 - smooth((t - hit - k * 0.6f) / 3) : 1);
            fly(m, SPINE, x, y, z, dx, dy, dz, 0.14f * g, t * 0.9f + k);
            if (u > 0 && u < 1) {
                for (int i = 0; i < 6; i++) { float w = Math.max(0, v - i * 0.05f), bw = (1 - w) * (1 + 1.3f * w); m.point(0.9f + (L - 0.9f) * w, sy * bw, sz * bw, 0.42f * (1 - i / 6f) + 0.01f, alpha(k % 2 == 0 ? ACID : VEN, 0.9f - i * 0.14f)); }
                m.ribbon(FLAME, false, 1, -t * 0.12f);
            }
            float held = 1 - smooth((t - hit) / (dur - hit));
            if (u >= 1 && held > 0.05f) {
                for (int i = 0; i <= 9; i++) { float w = i / 9f, bw = (1 - w) * (1 + 1.3f * w); m.point(0.9f + (L - 0.9f) * w, sy * bw, sz * bw, 0.24f * held * (0.3f + 0.7f * sin(PI * w)), alpha(k % 2 == 0 ? ACID : VEN, held)); }
                m.ribbon(MOON, false, 0, 0.5f);
            }
            float e = t / 7; if (e < 1) { petal(m, 0.9f, sy, sz, -0.1f, (sy + 0.55f) * 0.55f, sz * 0.45f, 0.28f * (1 - e), STEM_D, ACID); glow(m, 0.9f, sy, sz, 0.5f * (1 - e), ACID, 0.6f); }
        }
    }

    /** Nightshade Dart: a purple star of a flower bursts at the hand, the dart drops petals and two ribbons of dark breath. */
    private void dartCast(MagicMesh m, float t, float dur, float L, float p) {
        float u = clamp(t / dur), x = 2.4f + (Math.max(3, L) - 2.4f) * u, s = p * 0.2f * (0.65f + 0.35f * smooth(x / 5)), off = 1 - smooth(u * 1.15f), hy = off * 0.8f, hz = -off * 1.8f;
        float e = t / 10;
        if (e < 1) {
            float g = pop(e * 2) * (1 - smooth((e - 0.6f) / 0.4f));
            PaintFigure.rest(); open(1, 5, -0.9f * (1 - ease(e * 1.6f))); BELL.draw(m, 2.7f, -0.1f, 0, 0.125f * g, PI / 2, PI / 2 - 0.15f, -99, 99, 0.1f, 0xFFFFFFFF);
            for (int i = 0; i < 4; i++) { float a = i * TAU / 4 + PI / 4, r = 0.8f + 1.5f * ease(e); put(m, BERRY, 2.4f, sin(a) * r, cos(a) * r, 0.055f * (1 - e * e), t * 0.3f, t * 0.2f); }
        }
        fly(m, DART, x, hy, hz, 1, -0.06f * off, 0.14f * off, s, t * 0.8f);
        glow(m, x + 2.8f, hy, hz, 1.0f, ACID, 0.55f);
        for (int i = 0; i < 3; i++) { float a = i * TAU / 3 + t * 0.45f; put(m, BERRY, Math.max(1.8f, x - 1.2f), hy + sin(a) * 1.7f, hz + cos(a) * 1.7f, 0.09f * pop(t / 3) * (1 - smooth((t - dur + 4) / 4)), t * 0.3f, a); }
        for (int k = 0; k < 2; k++) {
            for (int i = 0; i < 14; i++) {
                float back = 0.6f + i * 0.55f, q = x - back, a = back * 0.8f - t * 0.7f + k * PI, r = Math.min(1.6f, 0.4f + back * 0.3f) * smooth(x / 5), o = clamp(1 - back / 8); if (q < 0.5f) break;
                m.point(q, sin(a) * r + hy * o, cos(a) * r + hz * o, 0.56f * (1 - i / 14f), alpha(k == 0 ? 0xFF5A189A : 0xFF3A0E62, 1 - i / 14f));
            }
            m.ribbon(FLAME, false, 1.6f, -t * 0.1f);
        }
        for (int i = 0; i < 6; i++) {                                                          // nightshade flowers open in the air along its way, both sides
            float q = 3.2f + i * (Math.max(5, L) - 3) / 7f, born = dur * (q - 1.8f) / Math.max(1, L - 1.8f), a = t - born; if (a <= 0 || a > 12) continue;
            float side = i % 2 == 0 ? 1 : -1, y = -0.4f + 0.7f * (i % 3) - 0.02f * a * a * 0.3f, z = side * (2.4f + 0.09f * a);
            PaintFigure.rest(); open(1, 5, -1.1f * (1 - ease(a / 4)) + 0.2f * a / 12);
            BELL.draw(m, q, y, z, 0.17f * pop(a / 4) * (1 - smooth((a - 7) / 5)), PI / 2 + a * 0.15f, PI / 2 - 0.2f, -99, 99, 0.1f, 0xFFFFFFFF);
        }
        for (int i = 0, n = m.some(14, 6); i < n; i++) {                                      // petals that fall off behind
            float born = i / (float) n * u, q = 1.8f + (L - 1.8f) * born, age = (u - born) * dur; if (age <= 0 || age > 14) continue;
            float a = i * 2.39996f, r = 0.5f + 0.16f * age;
            petal(m, q, sin(a) * r - 0.006f * age * age, cos(a) * r, 0.6f * cos(age * 0.5f + i), 0.6f * sin(age * 0.5f + i), 0.3f, 0.34f * (1 - age / 14), VEN_D, i % 3 == 0 ? LILAC : VEN);
        }
    }

    /** Stinging Nettle Whip: a long nettle stem with its toothed leaves and hairs cracks round from your side down the line. */
    private void nettleCast(MagicMesh m, float t, float dur, float L) {
        float grow = ease(clamp(t / 5)), swing = 1 - 2.0f * ease(clamp((t - 1) / 8)), fade = 1 - smooth((t - dur * 0.62f) / (dur * 0.38f)), coil = 1 - smooth((t - 4) / 6);
        int n = 18;
        for (int i = 0; i < n; i++) {
            float f = i / (n - 1f), r = f * L * grow, bow = sin(PI * Math.min(1, f * 0.92f));
            X[i] = 0.5f + r - 0.6f * coil * sin(PI * f); Y[i] = -0.35f + 1.7f * bow * (0.35f + 0.65f * coil) + 0.35f * sin(f * 9 - t * 0.9f) * f * (1 - grow * 0.6f);
            Z[i] = 2.6f * bow * swing + 0.4f * sin(f * 7 - t * 0.8f) * f + 0.6f * (1 - f) * (1 - f); W[i] = (0.22f - 0.13f * f) * (0.3f + 0.7f * fade) * Math.min(1, 0.25f + f * 4);
        }
        stem(m, n, 4, STEM_D, STEM, 0, 0, t);
        for (int i = 1; i < n; i++) {                                                          // the stinging hairs
            float a = i * 2.1f; thorn(m, X[i], Y[i], Z[i], 0.12f, sin(a) * 0.34f * fade, cos(a) * 0.34f * fade, 0.03f * fade, 0xFF90A860, BONE);
        }
        for (int i = 3, k = 0; i < n - 1; i += 2, k++) {                                      // leaves in facing pairs, each pair a quarter turn from the last, smaller toward the tip
            float s = (0.105f - 0.0075f * k) * fade * clamp(grow * 2.2f - i / (float) n), dx = X[i + 1] - X[i - 1], dz = Z[i + 1] - Z[i - 1], l = Math.max(1e-3f, len(dx, dz, 0)), px = -dz / l, pz = dx / l;
            for (int side = -1; side <= 1; side += 2) {
                if (k % 2 == 0) fly(m, LEAF, X[i], Y[i], Z[i], dx / l * 0.5f, side * (1 - 0.25f * k / 7), dz / l * 0.5f, s, 1.0f + 0.15f * sin(t * 0.6f + i));
                else fly(m, LEAF, X[i], Y[i], Z[i], dx / l * 0.5f + side * px, -0.25f, dz / l * 0.5f + side * pz, s, side * 0.45f);
            }
        }
        float e = (t - 5) / 9;                                                                 // the crack at the tip
        if (e > 0 && e < 1) {
            float x = 0.5f + L * grow, y = Y[n - 1], z = Z[n - 1];
            sparks(m, x, y, z, 2.0f, e, m.some(20, 8), 3, PALE, ACID);
            for (int i = 0; i < 7; i++) { float a = i * TAU / 7, r = 0.3f + 1.5f * ease(e); thorn(m, x, y + sin(a) * r * 0.4f, z + cos(a) * r * 0.4f, 0, sin(a) * r * 0.6f, cos(a) * r * 0.6f, 0.11f * (1 - e), 0xFF8A2070, PALE); }
            glow(m, x, y, z, 1.3f * (1 - e), ACID, 0.6f);
        }
        float w = (t - 4) / (dur - 4);                                                         // the rash it leaves on the ground
        if (w > 0) for (int i = 0, c = m.some(30, 12); i < c; i++) {
            float x = 1 + rnd(i, 21) * (L - 1), z = (rnd(i, 22) - 0.5f) * 2.2f, h = 0.09f * pop(w * 6 - x / L * 2) * (1 - smooth((w - 0.6f) / 0.4f));
            cube(m, x, -1.5f + h * 0.4f, z, h, i, VEN_D, i % 3 == 0 ? ACID : 0xFFC03C90);
        }
    }

    /** The pod that carries Venom Pod Burst out: a quick green lob. */
    private void podLob(MagicMesh m, float t, float dur, float L) {
        float u = clamp(t / dur), x = 1.6f + (L - 1.6f) * u, y = 2.4f * sin(PI * u) - 1.3f * u * u + 0.5f * (1 - u), z = 1.5f * (1 - u), big = 0.4f + 0.6f * smooth(u * 4);
        PaintFigure.rest(); POD.draw(m, x, y - 1.1f * big, z, 0.21f * big, t * 0.9f, t * 0.7f, -99, 99, 0.1f, 0xFFFFFFFF);
        for (int k = 0; k < 3; k++) { float a = t * 0.9f + k * TAU / 3; petal(m, x, y, z, -0.7f, sin(a) * 2.2f * big, cos(a) * 2.2f * big, 0.55f * big, STEM_D, k == 0 ? VEN : ACID); }
        for (int i = 1; i < 7; i++) { float v = u - i * 0.06f; if (v > 0) drop(m, 1.6f + (L - 1.6f) * v, 2.4f * sin(PI * v) - 1.3f * v * v + 0.5f * (1 - v), 1.5f * (1 - v) + (rnd(i, 4) - 0.5f) * 3.0f, 1, 0.4f, 0, 0.5f * (1 - i / 8f), t, i, i % 2 == 0); }
        glow(m, x, y, z, 2.0f, ACID, 0.4f);
    }

    /** Foxglove Seize: a runner darts to the foe, foxglove spikes heave up round it and bow their bells over it, and a heart above beats slower and slower. */
    private void foxglove(MagicMesh m, float t, float dur, float L) {
        float fade = 1 - smooth((t - dur + 8) / 8), floor = -1.05f;
        float run = ease(clamp(t / 6)); int n = 14;
        for (int i = 0; i < n; i++) {
            float f = i / (n - 1f) * run; X[i] = 0.8f + (L - 0.8f) * f; Y[i] = floor - 0.35f * (1 - smooth(f * 5)) + 0.12f + 0.2f * sin(f * 19) * sin(PI * f); Z[i] = 0.7f * sin(f * 9) * sin(PI * f); W[i] = (0.11f - 0.04f * f) * fade + 0.008f;
        }
        stem(m, n, 4, STEM_D, STEM, 0, 0, t);
        for (int i = 2; i < n - 1; i += 2) petal(m, X[i], Y[i], Z[i], 0.2f, 0.12f, i % 4 == 0 ? 0.65f : -0.65f, 0.25f * fade, STEM_D, 0xFF5CA030);
        float g = pop((t - 4) / 8) * fade, bow = 0.62f * ease(clamp((t - 9) / 12));
        for (int k = 0; k < 4; k++) {
            float a = k * TAU / 4 + PI / 4, x = L + cos(a) * 1.55f, z = sin(a) * 1.55f, yaw = (float) Math.atan2(L - x, -z);
            PaintFigure.rest(); PaintFigure.bend(1, bow * 0.55f + 0.04f * sin(t * 0.4f + k), 0, 0); PaintFigure.bend(2, bow * 0.85f, 0, 0);
            FOXGLOVE.draw(m, x, floor, z, (k % 2 == 0 ? 0.082f : 0.074f) * g, yaw, 0.04f, -99, 99, 0.1f, 0xFFFFFFFF);
        }
        // the heart: each beat later than the last
        float beat = 0, when = 10, gap = 8; int beats = 0;
        while (when <= t && beats < 6) { beat = Math.max(beat, 1 - (t - when) / 7); beats++; when += gap; gap *= 1.35f; }
        float last = when - gap / 1.35f, sick = clamp((t - 10) / (dur * 0.6f));
        if (t > 8) heart(m, L, 2.45f, 0, 0.11f * (1 + 0.38f * clamp(beat)) * pop((t - 8) / 5) * fade, sick);
        if (beats > 0) { float e = (t - last) / 11; ripple(m, L, 2.45f, 0, 1, 0, 0, 1.7f, e, alpha(blend(0xFFFF3A6A, ACID, sick), fade)); ripple(m, L, floor + 0.05f, 0, 0, 1, 0, 2.2f, e, alpha(VEN, fade)); }
        motes(m, L, floor, 0, 1.5f, 2.2f, 0.06f, 24, 5, t, clamp((t - 8) / 8) * fade, VEN_D, LILAC);
    }
    /** A heart of pixels, turned to whoever looks; it goes from red to the green of the poison. */
    private void heart(MagicMesh m, float x, float y, float z, float h, float sick) {
        float ex = m.eye(0) - x, ez = m.eye(2) - z, l = Math.max(1e-4f, len(ex, ez, 0)); ex /= l; ez /= l;
        for (int row = 0; row < 6; row++) for (int col = 0; col < 7; col++) {
            int bits = row == 0 ? 0b0110110 : row == 1 ? 0b1111111 : row == 2 ? 0b1111111 : row == 3 ? 0b0111110 : row == 4 ? 0b0011100 : 0b0001000;
            if ((bits >> col & 1) == 0) continue;
            boolean shine = row == 1 && col == 1, low = row >= 4;
            int c = blend(shine ? 0xFFFFC8D4 : low ? 0xFFB01440 : 0xFFF0285A, shine ? PALE : low ? 0xFF4A8A08 : ACID, sick);
            float o = (col - 3) * h * 2, up = (2.5f - row) * h * 2;
            box(m, x + ez * o, y + up, z - ex * o, ez * h, 0, -ex * h, 0, h, 0, ex * h * 0.5f, 0, ez * h * 0.5f, blend(c, 0xFF200008, 0.3f), c, 1);
        }
    }

    // ------------------------------------------------------------------ on the ground
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        switch (spell) {
            case 1 -> { if (r < 4) vineGrip(m, t, dur, r); else vineLine(m, t, dur, r); }
            case 2 -> { if (r >= 2.5f) miasma(m, t, dur, r); }                                  // smaller: the little circle of a cast, not drawn
            case 3 -> { if (r >= 3) garden(m, t, dur, r); }
            case 5 -> maw(m, t, dur, r);
            case 7 -> { if (r >= 3) antivenom(m, t, dur, r); }
            case 8 -> { if (r >= 1.3f) pitcher(m, t, dur, r); }
            case 12 -> podBurst(m, t, dur, r);
            case 14 -> hemlockHaze(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }

    /** Burrowing Venom Vine: a ridge of earth races along the line and barbed vines lance out of it, higher the farther they go, bowing in from both sides. */
    private void vineLine(MagicMesh m, float t, float dur, float L) {
        float sink = smooth((t - dur + 9) / 9);
        for (int k = 0; k < 9; k++) {
            float f = (k + 0.6f) / 9, x = 1 + (L - 1) * f, born = f * 6, a = (t - born) / 5; if (a <= 0) continue;
            float side = k % 2 == 0 ? 1 : -1, g = pop(a) * (1 - sink), high = (2.0f + 2.6f * f) * g, z = side * (1.0f + 0.9f * f);
            clods(m, x, 0, z * 0.6f, 1.4f, 1.4f, 0.17f, (t - born) / 12, 9, k);
            root(m, x - 1.8f, -side * 0.35f, x + 0.4f, side * 0.35f, 0.03f, clamp(a * 2) * (1 - sink), 0.55f, 0.25f, k, DIRT_D, VEN);
            int n = 9;
            for (int i = 0; i < n; i++) {
                float q = i / (n - 1f);
                X[i] = x - 0.9f + (k % 3 == 2 ? 0.8f : 2.2f) * q * q + 0.12f * sin(q * 7 + k); Y[i] = -0.3f + high * (float) Math.pow(q, 0.8f) * (k % 3 == 2 ? 1.15f : 1);
                Z[i] = side * (0.15f + (z * side) * (k % 3 == 2 ? 0.5f : 1.25f) * q + 0.35f * sin(q * PI));
                W[i] = (0.38f - 0.3f * q) * (0.4f + 0.6f * g);
            }
            stem(m, n, 5, k % 3 == 0 ? STEM_D : VEN_D, k % 3 == 0 ? STEM : VEN, 0, 0, t);
            for (int i = 2; i < n - 1; i += 2) { float o = (i % 4 == 0 ? 1 : -1); thorn(m, X[i], Y[i], Z[i], -0.1f, 0.4f * g, o * 0.6f * g, 0.13f * g, ACID_D, PALE); }
            petal(m, X[4], Y[4], Z[4], -0.4f, 0.3f, side * 1.5f, 0.55f * g, STEM_D, 0xFF63B032);
            float dx = X[n - 1] - X[n - 2], dy = Y[n - 1] - Y[n - 2], dz = Z[n - 1] - Z[n - 2];
            thorn(m, X[n - 1], Y[n - 1], Z[n - 1], dx * 4, dy * 4, dz * 4, 0.19f * g, VEN_D, PALE);
            if (k % 2 == 1) { float e = (t - born - 3) / 12; if (e > 0 && e < 1) drop(m, X[n - 1] + 0.3f, Y[n - 1] - 1.6f * e * e, Z[n - 1], 0, -1, 0, 0.17f * (1 - e), t, k, false); }
        }
        float head = 1 + (L - 1) * clamp(t / 6);                                               // the thing that tunnels
        if (t < 9) for (int i = 0; i < 6; i++) { float x = head - i * 0.6f; if (x > 0.8f) cube(m, x, 0.15f, (rnd(i, (int) t) - 0.5f) * 0.6f, (0.3f - 0.035f * i) * (1 - smooth((t - 6) / 3)), i + t, DIRT_D, i % 2 == 0 ? 0xFF6CA83C : DIRT); }
        for (int i = 0, n = m.some(14, 6); i < n; i++) {
            float x = 1.2f + rnd(i, 31) * (L - 1.2f), a = (t - x / L * 6) / 14; if (a <= 0 || a >= 1) continue;
            gas(m, 0, x, 0.25f + 0.8f * a, (rnd(i, 32) - 0.5f) * 2.4f, 0.3f + 0.55f * a, 0xFF260838, i % 2 == 0 ? 0xFFA050CC : 0xFFA8DC30, 0.55f * sin(PI * a), i, t);
        }
    }

    /** What the burrowing vine does to a foe it passes under: three coils wring up round it and fling venom. */
    private void vineGrip(MagicMesh m, float t, float dur, float r) {
        float up = pop(t / 6), sink = smooth((t - dur + 7) / 7), g = up * (1 - sink); int n = 16; r *= 1.35f;
        for (int k = 0; k < 3; k++) {
            for (int i = 0; i < n; i++) {
                float q = i / (n - 1f), a = k * TAU / 3 + q * 5.2f + t * 0.09f, rad = r * (1.15f - 0.55f * q) * (1.15f - 0.35f * ease(t / 9));
                X[i] = cos(a) * rad; Y[i] = -0.2f + 3.7f * q * g; Z[i] = sin(a) * rad; W[i] = (0.28f - 0.2f * q) * (1 - 0.6f * sink);
            }
            stem(m, n, 5, k == 0 ? STEM_D : VEN_D, k == 0 ? STEM : VEN, 0, 0, t);
            for (int i = 2; i < n - 1; i += 3) thorn(m, X[i], Y[i], Z[i], X[i] * 0.45f, 0.18f, Z[i] * 0.45f, 0.12f * g, ACID_D, PALE);
            for (int i = 3; i < n - 3; i += 5) petal(m, X[i], Y[i], Z[i], X[i] * 0.7f, 0.25f, Z[i] * 0.7f, 0.4f * g, STEM_D, 0xFF63B032);
            thorn(m, X[n - 1], Y[n - 1], Z[n - 1], (X[n - 1] - X[n - 2]) * 2.5f, 0.45f * g, (Z[n - 1] - Z[n - 2]) * 2.5f, 0.1f * g, VEN_D, ACID);
        }
        clods(m, 0, 0, 0, r * 1.8f, 1.8f, 0.18f, t / 14, 16, 4);
        splash(m, 0, 0.02f, 0, r * 1.15f, 0.8f, (t - 2) / (dur - 4), 7);
        wave(m, 0, 0.05f, 0, r * 2, t / 12, ACID, 0.8f);
    }

    /** Miasma Bloom: broad nightshade petals unfold round the flower, bushes of it ring the ground, and every second it breathes a ring of gas out to the rim. */
    private void miasma(MagicMesh m, float t, float dur, float r) {
        float on = smooth(t / 12) * (1 - smooth((t - dur + 16) / 16)), wide = r / 4.5f;
        band(m, 0, 0.02f, 0, 0, r * 0.75f, alpha(0xFF200830, 0.75f * on), alpha(0xFF2C0C40, 0.55f * on));
        band(m, 0, 0.025f, 0, r * 0.75f, r, alpha(0xFF2C0C40, 0.55f * on), alpha(0xFF2C0C40, 0));
        band(m, 0, 0.03f, 0, r - 0.22f, r + 0.05f, alpha(ACID, 0), alpha(ACID, 0.8f * on));
        float breath = frac(t / 20f);
        PaintFigure.rest(); open(1, 5, -1.0f * (1 - ease(t / 12)) - 0.14f * sin(PI * clamp(breath * 2)));
        BELL.draw(m, 0, 0.08f, 0, 0.2f * wide * on, t * 0.012f, 0, -99, 99, 0.1f, 0xFFFFFFFF);
        for (int k = 0, nb = m.some(5, 4); k < nb; k++) {                                     // nightshade bushes on the rim
            float a = k * TAU / nb + 0.4f, x = cos(a) * r * 0.82f, z = sin(a) * r * 0.82f, g = pop((t - 3 - k) / 7) * (1 - smooth((t - dur + 16) / 16));
            put(m, BUSH, x, 0, z, 0.11f * g * wide, a + k, 0.05f * sin(t * 0.2f + k));
        }
        wave(m, 0, 0.09f, 0, r, breath * 1.25f, ACID, 0.7f * on);
        int n = m.some(12, 7);                                                                 // the breath: a ring of puffs that rolls out
        for (int i = 0; i < n; i++) {
            float a = i * TAU / n + (int) (t / 20) * 0.9f, q = 0.9f + (r - 1.4f) * ease(breath), x = cos(a) * q, z = sin(a) * q;
            gas(m, 0, x, 0.6f + 1.0f * breath, z, (0.6f + 0.8f * breath) * wide, 0xFF22063A, i % 3 == 0 ? 0xFFA8E030 : 0xFF9844C4, 0.8f * on * sin(PI * clamp(breath * 0.92f + 0.06f)), i, t);
        }
        for (int i = 0, c = m.some(10, 5); i < c; i++) {                                       // what hangs in the air
            float a = i * 2.39996f + t * 0.011f * (i % 2 == 0 ? 1 : -1), q = r * (0.25f + 0.65f * rnd(i, 41));
            gas(m, 0, cos(a) * q, 0.8f + 1.3f * rnd(i, 42) + 0.2f * sin(t * 0.07f + i), sin(a) * q, (0.9f + 0.5f * rnd(i, 43)) * wide, 0xFF1C0430, i % 4 == 0 ? 0xFF7CB020 : 0xFF6E2C9C, 0.45f * on, i + 20, t);
        }
        motes(m, 0, 0.1f, 0, r, 2.4f, 0.065f, 50, 8, t, on, ACID_D, PALE);
    }

    /** Toxic Garden: roots spread under you and a ring of tall poison flowers heaves up: foxglove, hemlock and nightshade, breathing spores every second. */
    private void garden(MagicMesh m, float t, float dur, float r) {
        float out = smooth((t - dur + 18) / 18), on = smooth(t / 10) * (1 - out);
        band(m, 0, 0.02f, 0, r * 0.45f, r * 0.9f, alpha(0xFF220A34, 0), alpha(0xFF220A34, 0.6f * on));
        band(m, 0, 0.025f, 0, r * 0.9f, r + 0.1f, alpha(0xFF220A34, 0.6f * on), alpha(0xFF220A34, 0));
        band(m, 0, 0.03f, 0, r - 0.18f, r + 0.06f, alpha(ACID, 0), alpha(ACID, 0.75f * on));
        for (int k = 0, n = m.some(10, 6); k < n; k++) {
            float a = k * TAU / n + 0.2f, b = a + 0.45f * (k % 2 == 0 ? 1 : -1);
            root(m, cos(a) * 2.6f, sin(a) * 2.6f, cos(b) * r * 0.93f, sin(b) * r * 0.93f, 0.05f, ease(t / 14) * (1 - out), 0.1f, 0.28f, k, 0xFF4A2A38, 0xFF6EA818);
        }
        float breath = frac(t / 20f);
        for (int k = 0, nt = m.some(7, 5); k < nt; k++) {                                     // the tall ring
            float a = k * TAU / nt + 0.31f, q = r * (0.86f + 0.08f * (k % 2)), x = cos(a) * q, z = sin(a) * q, g = pop((t - 2 - k % 5 * 1.6f) / 10) * (1 - out), sway = 0.06f * sin(t * 0.09f + k * 2);
            float yaw = (float) Math.atan2(-x, -z);
            if (k % 2 == 0) { PaintFigure.rest(); PaintFigure.bend(1, sway, 0, 0); PaintFigure.bend(2, sway * 1.5f + 0.05f * sin(PI * clamp(breath * 3)), 0, 0); SPIRE.draw(m, x, 0, z, 0.115f * g, yaw, 0, -99, 99, 0.1f, 0xFFFFFFFF); }
            else { PaintFigure.rest(); PaintFigure.bend(1, sway, 0, sway); UMBEL.draw(m, x, 0, z, 0.105f * g, yaw + k, 0, -99, 99, 0.1f, 0xFFFFFFFF); }
        }
        for (int k = 0, nb = m.some(3, 2); k < nb; k++) {                                     // the low inner beds, under the eye
            float a = k * TAU / nb + 0.9f, x = cos(a) * r * 0.36f, z = sin(a) * r * 0.36f, g = pop((t - 6 - k) / 8) * (1 - out);
            put(m, BUSH, x, 0, z, 0.062f * g, a * 3, 0.04f * sin(t * 0.13f + k));
        }
        wave(m, 0, 0.08f, 0, r * 1.05f, t / 14, ACID, 1);
        if (t > 14) wave(m, 0, 0.08f, 0, r, breath, VEN, 0.8f * on);
        for (int i = 0, n = m.some(12, 8); i < n; i++) {
            float a = i * TAU / n + (int) (t / 20) * 1.3f, q = r * (0.35f + 0.6f * ease(breath));
            gas(m, 0, cos(a) * q, 0.45f + 0.5f * breath, sin(a) * q, 0.55f + 0.7f * breath, 0xFF22063A, i % 3 == 0 ? 0xFFA8E030 : 0xFF9040BC, 0.55f * on * sin(PI * clamp(breath * 0.9f + 0.05f)), i, t);
        }
        motes(m, 0, 0.2f, 0, r, 3.2f, 0.09f, 34, 12, t, on, ACID_D, PALE);
    }

    /** Trap Maw: two giant toothed lobes burst up and clap shut where you aim; then small hungry heads keep gaping round the trap. */
    private void maw(MagicMesh m, float t, float dur, float r) {
        float out = smooth((t - dur + 12) / 12), wide = r / 2.4f;
        clods(m, 0, 0, 0, r * 1.4f, 2.4f, 0.24f, t / 18, 22, 2);
        band(m, 0, 0.02f, 0, 0, r, alpha(0xFF24081C, 0.7f * (1 - out) * smooth(t / 4)), alpha(0xFF24081C, 0));
        float big = pop(t / 7) * (1 - smooth((t - 24) / 9));
        if (big > 0.01f) {
            float gape = t < 9 ? 0.9f * ease(clamp(t / 6)) + 0.1f : t < 12 ? mix(1.0f, -0.12f, ease((t - 9) / 3)) : -0.12f + 0.05f * sin((t - 12) * 1.6f) * (1 - smooth((t - 12) / 8));
            for (int side = -1; side <= 1; side += 2) put(m, JAW, side * 0.66f * wide, 0, side * 0.76f * wide, 0.105f * big * wide, (side > 0 ? PI : 0) + 0.72f, -gape);
            float e = (t - 11) / 10;
            if (e > 0 && e < 1) { sparks(m, 0, 2.3f, 0, 2.6f, e, m.some(24, 10), 6, PALE, ACID); for (int i = 0; i < 8; i++) { float a = i * TAU / 8; drop(m, cos(a) * 2.4f * e, 2.4f + 1.6f * e - 4.2f * e * e, sin(a) * 2.4f * e, cos(a), 1 - 3 * e, sin(a), 0.17f * (1 - e), t, i, i % 2 == 0); } }
            wave(m, 0, 0.06f, 0, r * 1.5f, (t - 11) / 11, ACID, 1);
        }
        float live = smooth((t - 16) / 10) * (1 - out);
        if (live <= 0.01f) return;
        band(m, 0, 0.03f, 0, r - 0.12f, r + 0.04f, alpha(0xFFE03070, 0), alpha(0xFFE03070, 0.65f * live));
        for (int k = 0, n = m.some(4, 3); k < n; k++) {                                        // the little heads
            float a = k * TAU / n + 0.6f, x = cos(a) * r * 0.92f, z = sin(a) * r * 0.92f, turn = frac(t / 46f + k * 0.29f), gape = turn < 0.82f ? 0.85f * ease(clamp(turn * 2.4f)) : mix(0.85f, -0.1f, clamp((turn - 0.82f) * 14));
            float high = 0.55f * live, face = (float) Math.atan2(-x, -z), c = cos(face), s = sin(face);
            for (int i = 0; i < 5; i++) { float q = i / 4f; X[i] = x * (1 + 0.14f * sin(PI * q)); Y[i] = high * q; Z[i] = z * (1 + 0.14f * sin(PI * q)); W[i] = 0.08f - 0.02f * q; }
            stem(m, 5, 4, STEM_D, STEM, 0, 0, t);
            for (int side = -1; side <= 1; side += 2) put(m, BUD, x + side * s * 0.2f, high, z + side * c * 0.2f, 0.043f * live, face + (side > 0 ? PI : 0), -gape);
            petal(m, x, 0.06f, z, cos(a + 1.6f) * 0.9f, 0.1f, sin(a + 1.6f) * 0.9f, 0.28f * live, STEM_D, 0xFF5CA030);
            petal(m, x, 0.06f, z, cos(a - 1.3f) * 0.8f, 0.14f, sin(a - 1.3f) * 0.8f, 0.24f * live, STEM_D, ACID);
        }
        motes(m, 0, 0.1f, 0, r * 0.8f, 1.6f, 0.05f, 16, 14, t, live, VEN_D, 0xFFE860A0);
    }

    /** Antivenom Graft: a great aloe opens under you, grafting bands wind up round you, and a clean ring of gel and green crosses runs out to your friends. */
    private void antivenom(MagicMesh m, float t, float dur, float r) {
        float out = smooth((t - dur + 10) / 10), on = 1 - out;
        PaintFigure.rest(); open(1, 6, mix(-0.35f, 0.64f, ease(t / 14)) - 0.12f * out);
        ALOE.draw(m, 0, -0.1f, 0, 0.078f * pop(t / 9) * (1 - smooth((t - dur + 6) / 6)), 0.2f, 0, -99, 99, 0.1f, 0xFFFFFFFF);
        for (int k = 0; k < 2; k++) {                                                          // the graft: two bands that bind
            int n = 20; float g = ease(clamp((t - 4) / 16)), lift = smooth((t - 22) / (dur - 22));
            for (int i = 0; i < n; i++) { float q = i / (n - 1f) * g, a = q * 9 + k * PI + t * 0.14f, rad = 0.7f + 1.0f * lift; X[i] = cos(a) * rad; Y[i] = 0.4f + 0.95f * q + 0.85f * lift; Z[i] = sin(a) * rad; m.point(X[i], Y[i], Z[i], 0.085f * on * (1 - 0.3f * lift), k == 0 ? 0xFFF4FFE0 : 0xFF86E0A0); }
            if (g > 0.05f) m.blade(MOON, false, 0, 0.5f, 0, 1, 0);
            if (g > 0.2f) for (int i = 4; i < n; i += 5) petal(m, X[i], Y[i], Z[i], X[i] * 0.3f, 0.35f, Z[i] * 0.3f, 0.2f * on, 0xFF2A7A3A, ACID);
        }
        wave(m, 0, 0.08f, 0, r, t / 20, 0xFF8CF0B0, 1);
        wave(m, 0, 0.09f, 0, r, (t - 9) / 20, ACID, 0.8f);
        float ring = r * 0.96f * ease(clamp(t / 20));
        for (int i = 0, n = m.some(20, 10); i < n; i++) {                                     // healing shoots spring up where the ring passes
            float a = i * TAU / n + 0.5f, q = r * (i % 2 == 0 ? 0.92f : 0.66f), born = 20 * (i % 2 == 0 ? 0.62f : 0.38f), g = pop((t - born) / 7) * on;
            if (g <= 0.02f) continue;
            float x = cos(a) * q, z = sin(a) * q, c = cos(a + 1.57f), s = sin(a + 1.57f);
            petal(m, x, 0.03f, z, 0.1f * c, 1.15f * g, 0.1f * s, 0.16f * g, 0xFF2A7A3A, 0xFFB8FFC0);
            for (int side = -1; side <= 1; side += 2) petal(m, x, 0.03f, z, side * c * 0.6f * g, 0.6f * g, side * s * 0.6f * g, 0.22f * g, 0xFF1E7A52, ACID);
        }
        for (int i = 0, n = m.some(16, 9); i < n; i++) {                                       // beads of gel that hop out with the ring
            float a = i * TAU / n + 0.2f, hop = Math.abs(sin(t * 0.3f + i)) * 0.45f * on;
            FlowWet.dye(0xFF1E7A52, 0xFF9CF4C0, 0xFFFFFFF4); FlowWet.glob(m, cos(a) * ring, 0.22f + hop, sin(a) * ring, 0, 1, 0, 0.2f * on * smooth(t / 5), 0.3f, t, i, 6, 1);
        }
        for (int i = 0, n = m.some(14, 8); i < n; i++) {                                       // green crosses that rise
            float born = 4 + rnd(i, 51) * (dur * 0.5f), a = (t - born) / 22; if (a <= 0 || a >= 1) continue;
            float g = i * 2.39996f, q = 1.5f + 1.9f * rnd(i, 52), x = cos(g) * q, z = sin(g) * q, y = 0.4f + 2.0f * a, h = 0.07f * pop(a * 5) * (1 - smooth((a - 0.7f) / 0.3f));
            float ex = m.eye(0) - x, ez = m.eye(2) - z, l = Math.max(1e-4f, len(ex, ez, 0)); if (l < 4.5f) continue; ex /= l; ez /= l;
            box(m, x, y, z, ez * h * 3, 0, -ex * h * 3, 0, h, 0, ex * h, 0, ez * h, 0xFF2E9A48, 0xFFB8FFC0, 1);
            box(m, x, y, z, ez * h, 0, -ex * h, 0, h * 3, 0, ex * h * 0.9f, 0, ez * h * 0.9f, 0xFF2E9A48, 0xFFB8FFC0, 1);
        }
        for (int i = 0, n = m.some(34, 12); i < n; i++) {                                      // the venom is drawn up out and turns clean
            float a = frac(t * 0.028f + rnd(i, 61)), g = i * 2.39996f, q = 0.55f + 0.9f * rnd(i, 62) + a * 0.5f;
            int c = blend(0xFFA040E0, 0xFF9CFF90, smooth((a - 0.3f) * 4));
            cube(m, cos(g) * q, 0.3f + 2.4f * a, sin(g) * q, 0.07f * sin(PI * a) * on, g + t * 0.1f, blend(c, 0xFF10201A, 0.45f), c);
        }
        glow(m, 0, 0.3f, 0, 2.2f, 0xFF78E8A0, 0.3f * on);
    }

    /** Pitcher Swallow: a tall pitcher heaves up round the foe, sucks it down, claps its lid and digests, drawing the magic back to you (you stand at -x). */
    private void pitcher(MagicMesh m, float t, float dur, float r) {
        float out = smooth((t - dur + 8) / 8), k = r / 1.6f;
        clods(m, 0, 0, 0, 2.4f * k, 2.2f, 0.22f, t / 16, 20, 5);
        float shut = ease(clamp((t - 15) / 4)), gulp = t > 19 ? sin(PI * clamp(frac(t / 10f) * 2)) : 0, g = pop(t / 8) * (1 - out);
        float s = 0.066f * k * g * (1 + 0.075f * gulp), lip = 34 * 0.066f * k;
        PaintFigure.rest(); PaintFigure.bend(1, mix(-0.55f, 0.62f, shut) - 0.14f * gulp, 0, 0);
        PITCHER.draw(m, 0, -2.2f * (1 - ease(t / 7)) - 0.05f, 0, s, -PI / 2 + 0.05f * sin(t * 0.35f), 0, -99, 99, 0.1f, 0xFFFFFFFF);
        band(m, 0, 0.03f, 0, 0.7f * k, 2.0f * k, alpha(0xFF2A0C3C, 0.65f * (1 - out)), alpha(0xFF2A0C3C, 0));
        if (t > 4 && t < 19) for (int c = 0; c < 4; c++) {                                     // what it drinks in: lines that wind down into the mouth
            float a = (t - 4) / 15;
            for (int i = 0; i < 9; i++) { float q = i / 8f, h = frac(q * 0.5f + t * 0.07f), w = c * TAU / 4 + q * 3.4f + t * 0.45f, rad = (1.9f - 1.4f * q) * k; m.point(cos(w) * rad, lip + (1.55f - 1.5f * q) * k, sin(w) * rad, 0.11f * sin(PI * q) * k, alpha(c % 2 == 0 ? PALE : LILAC, sin(PI * a))); }
            m.ribbon(FLAME, false, 1.2f, -t * 0.12f);
        }
        float e = (t - 18) / 9; if (e > 0 && e < 1) { sparks(m, 0, lip, 0, 2.2f, e, m.some(18, 8), 9, PALE, ACID); FlowWet.dye(0xFF2F5A06, 0xFF9CDC18, 0xFFF8FFD0); FlowWet.crown(m, 0, lip, 0, 0, 1, 0, 1.1f * k, 0.7f, e, 7, 3, 1); }
        if (t > 19) {
            for (int i = 0, n = m.some(12, 6); i < n; i++) {                                   // bubbles of what it brews
                float a = frac(t * 0.045f + rnd(i, 71)), w = i * 2.39996f, q = 0.75f * rnd(i, 72) * k;
                drop(m, cos(w) * (q + a * 0.6f), lip + (0.15f + 1.5f * a) * k, sin(w) * (q + a * 0.6f), 0, 1, 0, (0.07f + 0.1f * rnd(i, 73)) * sin(PI * a) * (1 - out), t, i, i % 3 == 0);
            }
            for (int i = 0; i < 9; i++) {                                                      // magic drawn back to the caster
                float a = frac(t * 0.05f + i / 9f), x = -0.8f - 1.4f * a, y = 1.5f + 0.9f * sin(PI * a) + 0.25f * sin(i * 2.1f), z = 0.6f * sin(a * 9 + i * 2) * (1 - a);
                cube(m, x, y, z, 0.085f * sin(PI * a) * (1 - out), t * 0.2f + i, 0xFF14584A, 0xFF9CFFE0); glow(m, x, y, z, 0.3f * sin(PI * a), 0xFF60FFC0, 0.4f * (1 - out));
            }
            ripple(m, 0, 0.1f, 0, 0, 1, 0, 2.3f * k, frac(t / 10f), alpha(ACID, 1 - out));
        }
    }

    /** Venom Pod Burst: a thorn apple swells up, splits its four spiny valves and hurls venom and seeds. */
    private void podBurst(MagicMesh m, float t, float dur, float r) {
        float out = smooth((t - dur + 9) / 9);
        float split = ease(clamp((t - 2) / 4)), g = pop(t / 3.5f) * (1 - out);
        band(m, 0, 0.02f, 0, 0, r * 0.85f * ease(clamp(t / 7)), alpha(0xFF3A7008, 0.8f * (1 - out)), alpha(0xFF5A9A10, 0.55f * (1 - out)));
        band(m, 0, 0.025f, 0, r * 0.85f * ease(clamp(t / 7)), r * ease(clamp(t / 7)), alpha(0xFF2C0844, 0.7f * (1 - out)), alpha(0xFF2C0844, 0));
        PaintFigure.rest(); open(1, 4, 0.7f * split + 0.06f * sin(t * 2.2f) * (1 - split));
        POD.draw(m, 0, 0.35f, 0, 0.165f * g * (1 + 0.12f * sin(PI * clamp(t / 4))), 0.4f, 0, -99, 99, 0.1f, 0xFFFFFFFF);
        splash(m, 0, 0.02f, 0, r * 0.75f, 1.2f, (t - 2) / 19, 11);
        for (int i = 0, n = m.some(18, 9); i < n; i++) {                                       // fat drops of venom
            float e = (t - 2 - rnd(i, 81) * 2) / 16; if (e <= 0 || e >= 1) continue;
            float a = i * 2.39996f, q = r * (0.45f + 0.7f * rnd(i, 82)) * ease(e), h = 2.0f + 2.6f * rnd(i, 83), y = 1.0f + h * e * (1 - e) * 3 - 1.2f * e * e;
            drop(m, cos(a) * q, y, sin(a) * q, cos(a), 2 - 4 * e, sin(a), (0.14f + 0.13f * rnd(i, 84)) * (1 - e * 0.6f), t, i, i % 3 == 0);
        }
        for (int i = 0, n = m.some(9, 5); i < n; i++) {                                        // the spiny seeds
            float e = clamp((t - 3) / 11), a = i * TAU / n + 0.3f, q = r * (0.75f + 0.25f * rnd(i, 85)) * ease(e), y = Math.max(0.17f, 1.0f + 2.4f * e - 3.6f * e * e * (1 + 0.3f * rnd(i, 86)));
            if (t > 3) fly(m, SEED, cos(a) * q, y, sin(a) * q, cos(a), 0.3f, sin(a), 0.055f * (1 - out), e * 9 + i);
        }
        wave(m, 0, 0.08f, 0, r * 1.05f, (t - 2) / 10, ACID, 1);
        for (int i = 0, n = m.some(12, 7); i < n; i++) {
            float a = i * TAU / n + 0.2f, e = clamp((t - 3) / (dur - 3)), q = r * (0.62f + 0.34f * ease(e));
            gas(m, 0, cos(a) * q, 0.6f + 1.5f * e, sin(a) * q, 0.65f + 1.0f * e, 0xFF22063A, i % 2 == 0 ? 0xFFA0D828 : 0xFF9440C0, 0.7f * sin(PI * clamp(e * 0.9f + 0.05f)), i, t);
        }
    }

    /** Hemlock Haze: tall white umbels of hemlock stand in a pale sickly fog and shake their spores down every second. */
    private void hemlockHaze(MagicMesh m, float t, float dur, float r) {
        float out = smooth((t - dur + 14) / 14), on = smooth(t / 10) * (1 - out), breath = frac(t / 20f);
        band(m, 0, 0.02f, 0, 0, r * 0.8f, alpha(0xFF33401C, 0.7f * on), alpha(0xFF33401C, 0.5f * on));
        band(m, 0, 0.025f, 0, r * 0.8f, r, alpha(0xFF33401C, 0.5f * on), alpha(0xFF33401C, 0));
        band(m, 0, 0.03f, 0, r - 0.2f, r + 0.05f, alpha(0xFFE8F4D0, 0), alpha(0xFFE8F4D0, 0.8f * on));
        for (int k = 0, n = m.some(4, 3); k < n; k++) {                                        // the big plants
            float a = k * TAU / n + 0.5f, x = cos(a) * r * 0.68f, z = sin(a) * r * 0.68f, g = pop((t - 2 - k * 1.4f) / 10) * (1 - out), sway = 0.07f * sin(t * 0.08f + k * 2.1f) + 0.1f * sin(PI * clamp(breath * 3));
            PaintFigure.rest(); PaintFigure.bend(1, sway, 0, 0.5f * sway);
            HEMLOCK.draw(m, x, 0, z, 0.112f * g * (1 + 0.08f * (k % 2)), a * 2.3f, 0, -99, 99, 0.1f, 0xFFFFFFFF);
            float e = clamp(breath * 1.2f);                                                    // spores shaken from the crown
            for (int i = 0; i < 5; i++) { float w = i * 2.39996f, q = (0.3f + 1.5f * rnd(i, k)) * ease(e); cube(m, x + cos(w) * q, 3.3f * g - 2.8f * e * e * (0.5f + 0.5f * rnd(i, k + 9)), z + sin(w) * q, 0.065f * on * (1 - e * e), w, 0xFF9AB070, 0xFFFFFFF0); }
        }
        for (int k = 0, n = m.some(3, 2); k < n; k++) { float a = k * TAU / n + 1.3f; put(m, UMBEL, cos(a) * r * 0.32f, 0, sin(a) * r * 0.32f, 0.055f * pop((t - 8 - k) / 8) * (1 - out), a, 0.08f * sin(t * 0.11f + k)); }
        wave(m, 0, 0.08f, 0, r, breath, 0xFFD8F0A8, 0.9f * on);
        for (int i = 0, n = m.some(24, 14); i < n; i++) {                                      // the haze
            float a = i * 2.39996f + t * 0.008f * (i % 2 == 0 ? 1 : -1), q = r * (float) Math.sqrt((i + 0.6f) / n) * 0.92f;
            gas(m, 0, cos(a) * q, 0.75f + 0.75f * rnd(i, 91) + 0.25f * sin(t * 0.06f + i), sin(a) * q, 1.05f + 0.6f * rnd(i, 92) + 0.15f * sin(PI * breath),
                i % 4 == 0 ? 0xFF34104A : 0xFF4A5A28, i % 4 == 0 ? 0xFFB070D0 : i % 4 == 2 ? 0xFFC4E460 : 0xFFF0F4D8, 0.42f * on, i, t);
        }
        motes(m, 0, 0.1f, 0, r, 3.0f, 0.075f, 28, 18, t, on, 0xFF8AA068, 0xFFFDFFF0);
    }

    // ------------------------------------------------------------------ round a body
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        switch (spell) {
            case 0 -> thornHit(m, t, dur, p);
            case 4 -> armour(m, t, dur, p);
            case 9 -> spineHit(m, t, dur, p);
            case 10 -> nightshadeHit(m, t, dur, p);
            default -> { return false; }
        }
        return true;
    }

    /** Where the thorn stops: hooked thorns burst out all round and venom leaps up. */
    private void thornHit(MagicMesh m, float t, float dur, float p) {
        float g = pop(t / 4) * (1 - smooth((t - dur + 6) / 6)), reach = 1.55f * p;
        for (int k = 0; k < 7; k++) {
            float a = k * TAU / 7 + 0.3f, el = k % 2 == 0 ? 0.62f : 0.1f, dx = cos(a) * cos(el), dy = sin(el), dz = sin(a) * cos(el), q = reach * (0.4f + 0.55f * ease(t / 6));
            if (k % 3 == 1) fly(m, THORN, dx * q, dy * q - 0.15f, dz * q, dx, dy, dz, 0.052f * p * g, 0);
            else fly(m, SPINE, dx * q, dy * q - 0.15f, dz * q, dx, dy, dz, 0.075f * p * g, 0);
        }
        fly(m, THORN, 0, reach * (0.7f + 0.55f * ease(t / 6)), 0, 0.02f, 1, 0.02f, 0.066f * p * g, t * 0.12f);
        splash(m, 0, -0.95f, 0, reach * 1.3f, 1.2f * p, t / (dur - 2), 3);
        for (int i = 0; i < 10; i++) {                                                         // thorns heave out of the ground round the foe
            float a = i * TAU / 10, q = reach * 1.15f, h = (i % 2 == 0 ? 1.5f : 0.9f) * p * pop((t - 1 - i % 3) / 4) * (1 - smooth((t - dur + 7) / 7));
            if (h > 0.02f) thorn(m, cos(a) * q, -1.0f, sin(a) * q, cos(a) * h * 0.55f, h, sin(a) * h * 0.55f, 0.2f * p * h / (1.5f * p), VEN_D, i % 2 == 0 ? VEN : ACID);
        }
        wave(m, 0, -0.92f, 0, reach * 2, t / 11, ACID, 1);
        sparks(m, 0, 0.2f, 0, reach * 2, t / 13, m.some(18, 8), 2, PALE, VEN);
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6, e = t / dur; gas(m, -1, cos(a) * reach * (0.6f + ease(e)), -0.3f + e, sin(a) * reach * (0.6f + ease(e)), 0.45f * p * (0.5f + e), 0xFF22063A, i % 2 == 0 ? 0xFF9C46C8 : 0xFF98D424, 0.6f * (1 - e), i, t); }
        glow(m, 0, 0.1f, 0, 2.2f * p * (1 - smooth(t / 7)), ACID, 0.7f);
    }

    /** Venomflora Armor: broad castor leaves lunge in from four sides and clap round you, a monkshood helm settles over your head, and a collar of venom spines wheels round your waist. */
    private void armour(MagicMesh m, float t, float dur, float p) {
        float out = smooth((t - dur + 12) / 12), k = p / 0.7f, clap = ease(clamp(t / 6)), settle = smooth((t - 18) / 14);
        for (int i = 0; i < 4; i++) {                                                          // the four leaves: they stand up to clap shut, then fold down into a broad collar at your waist
            float a = i * TAU / 4 + PI / 4, q = mix(3.3f, 0.5f, clap), x = sin(a) * q * k, z = cos(a) * q * k;
            float tip = mix(mix(-0.4f, -1.45f, clap), 0.22f, settle);
            put(m, CASTOR, x, mix(-0.85f, -0.12f, settle), z, mix(0.062f, 0.054f, settle) * k * pop(t / 3) * (1 - out), a, tip);
        }
        float drop = ease(clamp((t - 6) / 7));
        for (int i = 0; i < 3; i++) {
            float a = i * TAU / 3 + t * 0.03f;
            put(m, HOOD, sin(a) * 0.48f * k, mix(2.9f, 1.05f, drop) + 0.05f * sin(t * 0.14f + i * 2), cos(a) * 0.48f * k, 0.03f * k * pop((t - 5) / 6) * (1 - out), a, -0.1f);
            petal(m, sin(a + 1) * 0.42f, mix(2.9f, 1.05f, drop), cos(a + 1) * 0.42f, sin(a + 1.6f) * 0.3f, 0.12f, cos(a + 1.6f) * 0.3f, 0.12f * (1 - out) * pop((t - 5) / 6), STEM_D, ACID);
        }
        for (int i = 0, n = m.some(6, 4); i < n; i++) {                                        // the barbs that answer a blow
            float a = i * TAU / n + t * 0.075f, q = (0.95f + 0.25f * sin(PI * clamp((t - 6) / 8))) * k, g = pop((t - 7) / 6) * (1 - out);
            fly(m, SPINE, sin(a) * q, mix(-0.28f, -0.62f, settle) + 0.09f * sin(t * 0.2f + i * 1.7f), cos(a) * q, sin(a), -0.08f, cos(a), 0.042f * g * k, t * 0.05f);
        }
        for (int c = 0; c < 2; c++) {                                                          // the vine that stitches the plates
            for (int i = 0; i < 17; i++) { float q = i / 16f, a = q * 7 + c * PI - t * 0.1f, rad = (0.66f + 0.15f * settle) * k; m.point(cos(a) * rad, -0.95f + 1.25f * q * ease(clamp((t - 3) / 9)), sin(a) * rad, 0.07f * (1 - out) * (1 - q * 0.6f), c == 0 ? ACID : VEN); }
            m.ribbon(MOON, false, 0, 0.5f);
        }
        float e = t / 14; wave(m, 0, -0.96f, 0, 2.6f * k, e, ACID, 1);
        sparks(m, 0, 0.1f, 0, 2.2f, (t - 5) / 10, m.some(22, 9), 4, PALE, ACID);
        band(m, 0, -0.95f, 0, 0.75f * k, 1.2f * k, alpha(VEN, 0.6f * (1 - out) * smooth(t / 8)), alpha(VEN, 0));
        for (int i = 0; i < 8; i++) {                                                          // venom that drips off the leaves
            float a = frac(t * 0.035f + rnd(i, 95)), w = i * TAU / 8, q = (0.8f + 0.15f * settle) * k;
            drop(m, cos(w) * q, 0.15f - 1.1f * a * a, sin(w) * q, 0, -1, 0, 0.07f * sin(PI * a) * (1 - out) * smooth((t - 8) / 8), t, i, i % 3 == 0);
        }
    }

    /** One spine of the volley driving home. */
    private void spineHit(MagicMesh m, float t, float dur, float p) {
        float g = pop(t / 3) * (1 - smooth((t - dur + 6) / 6)); p *= 1.55f;
        for (int k = 0; k < 4; k++) {
            float a = k * TAU / 4 + 0.6f, el = k % 2 == 0 ? 0.7f : 0.25f, dx = cos(a) * cos(el), dy = sin(el), dz = sin(a) * cos(el), q = mix(2.4f, 0.75f, ease(t / 4)) * p / 1.4f;
            fly(m, SPINE, dx * q, dy * q, dz * q, -dx, -dy, -dz, 0.095f * p / 1.4f * g, 0);
        }
        splash(m, 0, -0.95f, 0, 1.05f * p, 0.8f, (t - 2) / (dur - 4), 5);
        float e = (t - 2) / 10; wave(m, 0, -0.92f, 0, 1.5f * p, e, ACID, 1);
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6, r = 0.3f + 1.6f * ease(t / 9); thorn(m, cos(a) * r * 0.4f, 0.1f + sin(a) * r * 0.4f, 0, cos(a) * r, sin(a) * r, 0, 0.11f * (1 - smooth(t / 10)), VEN_D, PALE); }
        for (int i = 0; i < 4; i++) { float a = i * TAU / 4; gas(m, -1, cos(a) * 1.2f * ease(t / dur), 0.1f + t / dur, sin(a) * 1.2f * ease(t / dur), 0.5f, 0xFF22063A, 0xFF9C46C8, 0.55f * (1 - t / dur), i, t); }
    }

    /** Nightshade takes: a great purple star flower opens round the foe and its black berries burst outward. */
    private void nightshadeHit(MagicMesh m, float t, float dur, float p) {
        float g = pop(t / 5) * (1 - smooth((t - dur + 6) / 6)), k = p / 1.15f;
        PaintFigure.rest(); open(1, 5, mix(-1.35f, -0.22f, ease(t / 7)));
        BELL.draw(m, 0, -0.85f, 0, 0.17f * g * k, t * 0.04f, 0, -99, 99, 0.1f, 0xFFFFFFFF);
        PaintFigure.rest(); open(1, 5, mix(-1.2f, 0.1f, ease((t - 2) / 7)));
        float high = 1.75f * k, ex = m.eye(0), ez = m.eye(2);
        BELL.draw(m, 0, high, 0, 0.09f * g * k, (float) Math.atan2(ex, ez), PI / 2 - 0.35f, -99, 99, 0.1f, 0xFFFFFFFF);
        for (int i = 0; i < 6; i++) {
            float e = clamp((t - 2) / 12), a = i * TAU / 6 + 0.4f, q = 2.1f * k * ease(e), y = -0.2f + 2.4f * e - 3.0f * e * e;
            if (t > 2 && e < 1) put(m, BERRY, cos(a) * q, y, sin(a) * q, 0.07f * k * (1 - e * e), e * 7 + i, e * 5);
        }
        for (int i = 0; i < 10; i++) { float e = (t - 1) / 14; if (e <= 0 || e >= 1) continue; float a = i * 2.39996f, q = (0.5f + 1.6f * ease(e)) * k; drop(m, cos(a) * q, 0.1f + 2.2f * e * (1 - e) * (0.4f + rnd(i, 4)) - 0.8f * e * e, sin(a) * q, cos(a), 1 - 3 * e, sin(a), 0.15f * (1 - e), t, i, true); }
        wave(m, 0, -0.92f, 0, 2.6f * k, t / 11, VEN, 1);
        sparks(m, 0, 0.3f, 0, 2.6f * k, t / 12, m.some(16, 8), 8, PALE, LILAC);
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6, e = t / dur; gas(m, -1, cos(a) * (0.7f + ease(e)) * k, -0.2f + e, sin(a) * (0.7f + ease(e)) * k, 0.45f + 0.4f * e, 0xFF1A0430, 0xFF7A30B0, 0.6f * (1 - e), i, t); }
        glow(m, 0, 0.2f, 0, 2.0f * (1 - smooth(t / 7)), LILAC, 0.6f);
    }
}
