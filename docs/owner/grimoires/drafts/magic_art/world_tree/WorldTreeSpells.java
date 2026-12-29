package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** World Tree Magic, William Vangeance's: pale blocky roots, boughs and whole trees with green-gold leaves, and the green mana that runs in them and is drunk. Grand and slow. */
final class WorldTreeSpells extends MagicArt {
    private static final String[] PAGES = {"mistilteinn_seed", "root_bind", "magic_tree_descent", "budding_of_yggdrasil", "william_magic_warding_ash", "william_great_tree_mistilteinn",
        "william_mistilteinn_blade", "dracaena_formation", "sapling_lance", "mana_root_sip", "mistilteinn_thorn_barrage", "branch_sweep", "canopy_shelter", "heartroot_mending",
        "warding_root_net", "spirit_light_tree", "root_eruption", "mana_drinking_field", "world_tree_awakening", "root_spring", "living_root_wall"};
    private static final int KIT = NAMES.length - 1;
    private static final PaintFigure ROOT = fig("root"), TRUNK = fig("trunk"), CROWN = fig("crown"), MISTLE = fig("mistle"), FROND = fig("frond"), DRAGON = fig("dracaena"),
        BLADE = fig("blade"), LANCE = fig("lance"), THORN = fig("thorn"), SEED = fig("seed"), BOUGH = fig("bough");
    private static PaintFigure fig(String n) { return new PaintFigure("world_tree_" + n, KIT); }

    private static final int SAP = 0xFF2FD67C, DEEP = 0xFF0C6B40, PALE = 0xFFE6FFE8, GOLD = 0xFFF2F58C, BUD = 0xFFFFD85A, BARKD = 0xFF4A3420, BARK = 0xFFD9BE90, MANA = 0xFF27C9A0, SOIL = 0xFF4A3018,
        MANGD = 0xFF241008, MANG = 0xFF8E5034, DEADWOOD = 0xFF3A2614, LIVEWOOD = 0xFFA87C4C;
    private static int tint = 0xFFFFFFFF;                                     // the colour a root is painted in: the spring and the wall are mangrove brown

    @Override String[] pages() { return PAGES; }

    // ------------------------------------------------------------------ pieces
    private static int tone(float left) { return alpha(0xFFFFFFFF, clamp(left)); }
    private static float back(float x) { x = clamp(x) - 1; return 1 + 2.2f * x * x * x + 1.2f * x * x; }

    /** A great root out of the ground at x, y, z: {@code g} 0..1 pushed up, {@code lean} at its foot and {@code curl} at every joint tip it over along yaw, {@code wave} makes it writhe. About 55 x size blocks long. */
    private static void root(MagicMesh m, float x, float y, float z, float yaw, float size, float g, float lean, float curl, float wave, float t, float left) {
        if (g <= 0.02f || left <= 0.02f) return;
        PaintFigure.rest();
        for (int i = 0; i < 5; i++) PaintFigure.bend(i, i == 0 ? lean : curl, 0, wave * sin(t * 0.13f + i * 1.25f + x + z * 0.7f));
        float sink = Math.max(0, 1 - g) * 50 * size;
        ROOT.draw(m, x, y - sink, z, size, yaw, 0, sink - 0.25f, 99, 0.15f, alpha(tint, clamp(left)));
    }
    /** A trunk (72 x size high) rising out of the ground, its upper half bent over along yaw by {@code bow}. */
    private static void trunk(MagicMesh m, float x, float y, float z, float yaw, float size, float g, float bow, float left) {
        if (g <= 0.02f || left <= 0.02f) return;
        PaintFigure.rest(); PaintFigure.bend(1, bow, 0, 0);
        float sink = Math.max(0, 1 - g) * 70 * size;
        TRUNK.draw(m, x, y - sink, z, size, yaw, 0, sink - 0.25f, 99, 0.2f, tone(left));
    }
    private static void block(MagicMesh m, PaintFigure f, float x, float y, float z, float size, float yaw, float tip, float left) {
        if (size <= 0.002f || left <= 0.02f) return;
        PaintFigure.rest(); f.draw(m, x, y, z, size, yaw, tip, -99, 99, 0.1f, tone(left));
    }
    private static void leaf(MagicMesh m, float x, float y, float z, float s, float turn, int c, float left) { m.sprite(LEAF, false, x, y, z, s, turn, alpha(c, left)); }
    /** Leaves that come down (or rise, speed below 0) in a round of radius r between y0 and y0 + high. */
    private static void leaves(MagicMesh m, float cx, float y0, float cz, float r, float high, int n, float t, float speed, float s, float left) {
        for (int i = 0, k = m.some(n, n / 3); i < k; i++) {
            float f = frac(rnd(i, 1) - t * speed * (0.7f + 0.6f * rnd(i, 2))), a = i * 2.4f + f * 3, q = r * (float) Math.sqrt(rnd(i, 3));
            leaf(m, cx + cos(a) * q, y0 + high * f, cz + sin(a) * q, s * (0.7f + 0.6f * rnd(i, 4)), t * 0.12f + i, i % 3 == 0 ? GOLD : i % 3 == 1 ? 0xFF86E060 : SAP, left * sin(PI * clamp(f)));
        }
    }
    /** Points of green light that rise in a round. */
    private static void motes(MagicMesh m, float cx, float y0, float cz, float r, float high, int n, float t, float s, int c, float left) {
        for (int i = 0, k = m.some(n, n / 3); i < k; i++) {
            float f = frac(rnd(i, 6) + t * 0.018f * (0.7f + 0.6f * rnd(i, 7))), a = i * 2.4f + f * 2, q = r * (float) Math.sqrt(rnd(i, 8));
            m.sprite(SPARK, false, cx + cos(a) * q, y0 + high * f, cz + sin(a) * q, s * (0.6f + 0.7f * rnd(i, 9)), 0, alpha(i % 3 == 0 ? PALE : c, left * sin(PI * f)));
        }
    }
    /** A ring of light flat on the ground. */
    private static void ring(MagicMesh m, float x, float y, float z, float r, float wide, int c, float left) {
        if (left <= 0.02f || r <= wide) return;
        m.ring(0, r - wide, alpha(c, 0)); m.ring(0, r, alpha(c, left)); m.ring(0, r + wide * 0.4f, alpha(c, 0));
        m.turned(SOFT, false, x, y, z, 0, 1, 0, 32, 0, 0, 0.5f, 0.5f, 0, EVEN);
    }
    private static void crack(MagicMesh m, float x, float z, float r, float left) { m.sign(CRACK, false, x, 0.04f, z, 0, 1, 0, r, 0.7f + x, alpha(0xFF2A1C0E, left)); }
    /** A bead of drunk mana: a dark green rim, a light heart. */
    private static void bead(MagicMesh m, float x, float y, float z, float s, int c, float left) {
        if (left <= 0.02f) return;
        m.sprite(SOFT, false, x, y, z, s * 1.7f, 0, alpha(DEEP, 0.85f * left)); m.sprite(SOFT, false, x, y, z, s * 1.15f, 0, alpha(c, left)); m.sprite(SPARK, true, x, y, z, s * 1.2f, 0.4f, alpha(PALE, left));
    }
    /** A thread of wood from x0 to x1 along the look line, its middle lifted and wound; {@code from}..{@code to} the part that has grown. */
    private static void thread(MagicMesh m, float x0, float x1, float lift, float coil, float turns, float phase, float from, float to, float half, float t, float glow, float bow) {
        if (to - from < 0.02f) return; int n = m.some(22, 10);
        for (int i = 0; i < n; i++) { float f = mix(from, to, i / (n - 1f)), a = f * turns * TAU + phase, q = coil * sin(PI * clamp(f * 1.1f));
            X[i] = mix(x0, x1, f); Y[i] = lift * sin(PI * f) + cos(a) * q; Z[i] = sin(a) * q + bow * sin(PI * f); W[i] = half * (0.55f + 0.45f * sin(PI * clamp(f * 0.9f + 0.05f))); }
        stem(m, n, 5, BARKD, BARK, SAP, glow, t);
    }

    // ------------------------------------------------------------------ casts
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        float e = clamp(t / dur), end = 1 - smooth((e - 0.78f) / 0.22f);
        switch (spell) {
            case 0: if (dur < 13) seedShot(m, t, dur, len, e); else drainHelix(m, t, len, e, end); return true;
            case 1: tether(m, t, len, e, end); return true;
            case 2: gift(m, t, len, e, end); return true;
            case 3: drainBuds(m, t, len, e, end); return true;
            case 5: harvest(m, t, len, e, end); return true;
            case 6: if (dur < 17) greatSword(m, t, dur, len, p); else sapHome(m, t, len, e, end); return true;
            case 8: lance(m, t, dur, len, e); return true;
            case 9: sip(m, t, len, e, end); return true;
            case 10: thorn(m, t, len, e); return true;
            case 11: sweep(m, t, len, e); return true;
            case 19: tint = 0xFFC08A62; spring(m, t, dur, len); tint = 0xFFFFFFFF; return true;
            default: return false;
        }
    }

    /** Mistilteinn Seed in flight: a big pod with a glowing seam, two rootlets winding behind it, a ring of leaves where it leaves the page. */
    private void seedShot(MagicMesh m, float t, float dur, float len, float e) {
        float x = 0.8f + (len - 0.8f) * e, s = 0.17f * smooth(t / 2), left = 1 - smooth((e - 0.9f) / 0.1f);
        PaintFigure.rest(); PaintFigure.bend(0, 0, 0, t * 0.55f); SEED.draw(m, x, 0, 0, s, PI / 2, 0, -99, 99, 0.1f, tone(left));
        for (int k = 0; k < 2; k++) thread(m, 1.2f, x - 0.8f, 0, 0.95f, 2.0f, k * PI - t * 0.6f, Math.max(0, e - 0.55f), 1, 0.09f, t, left, 0);
        m.wave(1.6f, 0, 0, 1, 0, 0, 2.4f, t / 7, SAP);
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float a = i * TAU / n + t * 0.2f, q = 0.5f + 1.5f * ease(t / 8); leaf(m, 1.6f + 0.3f * rnd(i, 2), cos(a) * q, sin(a) * q, 0.3f, a, i % 2 == 0 ? GOLD : SAP, 1 - smooth((t - 4) / 5)); }
        for (int i = 0; i < 6; i++) { float at = x - 0.9f - i * 1.3f; if (at > 0.5f) bead(m, at, 0.5f * cos(i * 2.2f + t), 0.5f * sin(i * 2.2f + t), 0.11f, SAP, left * (1 - i / 7f)); }
    }
    /** The drink of a bound foe: two strands of green beads that wind round each other from it (x 0) to the caster (len). */
    private void drainHelix(MagicMesh m, float t, float len, float e, float end) {
        float go = clamp(e * 1.8f);
        for (int k = 0; k < 2; k++) {
            for (int i = 0; i <= 20; i++) { float f = go * i / 20f, a = f * 9 + k * PI - t * 0.5f; m.point(len * f, 0.7f * sin(PI * f) + 0.45f * sin(a) * sin(PI * f), (1.6f + 0.45f * cos(a)) * sin(PI * f), 0.16f, alpha(SAP, end * smooth(i * 0.4f))); }
            m.ribbon(RIBBON, false, 2, -t * 0.08f);
            for (int i = 0; i < 6; i++) { float f = frac(i / 6f + t * 0.055f), a = f * 9 + k * PI - t * 0.5f; if (f < go) bead(m, len * f, 0.7f * sin(PI * f) + 0.45f * sin(a) * sin(PI * f), (1.6f + 0.45f * cos(a)) * sin(PI * f), 0.2f, MANA, end * smooth(f * 8)); }
        }
        m.halo(0, 0, 0, 0.5f + e, 0.9f + e, alpha(SAP, 0.7f * (1 - e)));
    }
    /** Budding of Yggdrasil's drink: golden buds drift from the bound foe (0) to the caster (len) on a high arc and open as they arrive. */
    private void drainBuds(MagicMesh m, float t, float len, float e, float end) {
        float go = clamp(e * 1.7f);
        for (int i = 0; i <= 18; i++) { float f = go * i / 18f; m.point(len * f, 1.5f * sin(PI * f), -1.2f * sin(PI * f), 0.13f, alpha(GOLD, end * 0.85f)); } m.ribbon(SOFT, false, 1, 0.5f);
        for (int i = 0; i < 5; i++) { float f = frac(i / 5f + t * 0.045f); if (f > go) continue; float x = len * f, y = 1.5f * sin(PI * f), z = -1.2f * sin(PI * f), open = 0.12f + 0.3f * f;
            for (int k = 0; k < 5; k++) { float a = k * TAU / 5 + t * 0.15f + i; leaf(m, x, y + sin(a) * open, z + cos(a) * open, 0.2f + 0.08f * f, a, BUD, end * smooth(f * 8)); }
            bead(m, x, y, z, 0.13f, GOLD, end * smooth(f * 8)); }
    }
    /** Root Bind's hold on a foe: one thick root from it to the caster's hand that the green light is pulled along. */
    private void tether(MagicMesh m, float t, float len, float e, float end) {
        float go = ease(e * 2.2f);
        thread(m, len, 0, -0.5f, 0.55f, 1.5f, 0, 0, go * end, 0.32f, t, end, 1.6f);
        thread(m, len, 0, -0.5f, 0.5f, 2.5f, 2.6f, 0, go * end, 0.08f, t, end, 1.6f);
        for (int i = 0; i < 3; i++) { float f = frac(i / 3f + t * 0.06f); if (f > 1 - go) bead(m, len * f, -0.5f * sin(PI * f) + 0.25f, 1.6f * sin(PI * f), 0.3f, SAP, end * sin(PI * f)); }
        leaves(m, len / 2, -0.8f, 1.5f, 1.2f, 1.6f, 8, t, 0.04f, 0.2f, end);
    }
    /** Magic Tree Descent's sharing: golden leaves stream down from the crown (x 0) to a friend (len) and close round them. */
    private void gift(MagicMesh m, float t, float len, float e, float end) {
        float go = clamp(e * 1.6f);
        for (int i = 0, n = m.some(26, 12); i < n; i++) { float f = frac(i / (float) n + t * 0.04f); if (f > go) continue; float a = i * 2.4f + t * 0.2f, q = 0.55f * sin(PI * f); leaf(m, len * f, 1.4f * sin(PI * f) + sin(a) * q, 1.5f * sin(PI * f) + cos(a) * q, 0.34f, a, i % 3 == 0 ? SAP : GOLD, end * smooth(f * 6)); }
        for (int i = 0; i <= 18; i++) { float f = go * i / 18f; m.point(len * f, 1.4f * sin(PI * f), 1.5f * sin(PI * f), 0.2f * sin(PI * clamp(f * 0.9f + 0.05f)), alpha(BUD, 0.8f * end)); }
        m.ribbon(SOFT, false, 1, 0.5f);
        float a = smooth((e - 0.55f) * 4) * end;
        for (int i = 0; i < 3; i++) m.halo(len, -0.6f + 0.6f * i * ease(e), 0, 0.55f, 0.95f, alpha(i == 1 ? GOLD : SAP, 0.8f * a));
    }
    /** Great Tree Mistilteinn takes the mana: a heavy braid of three threads from the foe (0) high over to the caster (len), white mistletoe berries of stolen mana riding it. */
    private void harvest(MagicMesh m, float t, float len, float e, float end) {
        float go = ease(e * 2.5f);
        for (int k = 0; k < 3; k++) thread(m, 0, len, 1.6f, 0.4f, 1.6f, k * TAU / 3 + t * 0.1f, 0, go * end, 0.11f, t, 0.8f * end, 1.8f);
        for (int i = 0; i < 8; i++) { float f = frac(i / 8f + t * 0.028f), y = 1.6f * sin(PI * f); if (f < go) { bead(m, len * f, y + 0.1f, 1.8f * sin(PI * f), 0.3f + 0.1f * sin(i * 2.1f), 0xFFF4FFE8, end * sin(PI * clamp(f * 1.1f))); leaf(m, len * f - 0.2f, y + 0.4f, 1.8f * sin(PI * f) + 0.2f, 0.32f, i + t * 0.1f, GOLD, end * sin(PI * f)); } }
        m.halo(0, 0, 0, 0.4f, 1.1f, alpha(SAP, 0.7f * end * (0.6f + 0.4f * sin(t * 0.5f))));
    }
    /** Mistilteinn Blade: a greatsword of pale world-tree wood, leaf-guarded, swung in a great arc from one shoulder over to the other; a green-white crescent follows its point out over the reach. */
    private void greatSword(MagicMesh m, float t, float dur, float len, float p) {
        float go = smooth((t - 1) / (dur * 0.68f)), a = mix(1.3f, -1.3f, go), side = mix(1.5f, -1.5f, go), left = 1 - smooth((t - dur + 3.5f) / 3.5f), s = 0.078f * back(t / 3) * len / 8, x = 2.6f + 2.0f * go, y = -1.2f;
        PaintFigure.rest(); PaintFigure.bend(0, 0, 0, a);
        BLADE.draw(m, x, y, side, s, PI / 2, 0.2f, -99, 99, 0.1f, tone(left));
        float from = mix(1.3f, -1.3f, smooth((t - 4) / (dur * 0.7f)));
        if (from - a > 0.05f) for (int k = 0; k < 3; k++) {
            int n = 18; float q = s * (k == 0 ? 62 : k == 1 ? 84 : 42);
            for (int i = 0; i <= n; i++) { float f = i / (float) n, b = mix(from, a, f); m.point(x + 0.4f + q * 0.28f * cos(b) + (k == 0 ? 0.3f : 0), y + q * cos(b) * 0.96f, side + q * sin(b), (k == 0 ? 0.95f : k == 1 ? 0.16f : 0.4f) * sin(PI * clamp(f * 0.93f)), alpha(k == 0 ? SAP : k == 1 ? PALE : GOLD, left * (k == 0 ? 0.8f : 0.9f) * f)); }
            m.ribbon(RIBBON, false, 1, -t * 0.1f);
        }
        float o = clamp((t - 4) / 6);                                                                                   // the cut itself flies on to the end of its reach
        if (o > 0 && o < 1) { for (int i = 0; i <= 14; i++) { float f = i / 14f, b = mix(-1.25f, 1.25f, f), far = mix(3.5f, len, ease(o)); m.point(far - 1.6f * (1 - cos(b)), 0.3f - 0.9f * sin(b), 2.6f * sin(b), 0.45f * sin(PI * clamp(f * 0.9f + 0.05f)), alpha(SAP, (1 - o) * 0.9f)); } m.ribbon(RIBBON, false, 1, 0.5f); }
        for (int i = 0, n = m.some(16, 6); i < n; i++) { float b = a + 0.14f * i, q = s * (35 + 50 * rnd(i, 3)); if (b < 1.3f) leaf(m, x + 0.5f * rnd(i, 5), y + q * cos(b) - 0.03f * i, side + q * sin(b), 0.24f, i + t * 0.3f, i % 2 == 0 ? GOLD : SAP, left * (1 - i / 18f)); }
    }
    /** The sap the blade cut runs home: fat drops from the wound (0) to the caster (len). */
    private void sapHome(MagicMesh m, float t, float len, float e, float end) {
        for (int i = 0, n = m.some(12, 6); i < n; i++) { float f = clamp(e * 1.9f - i * 0.075f); if (f <= 0 || f >= 1) continue; float y = 0.9f * sin(PI * f) * sin(i * 1.7f), z = 0.9f * sin(PI * f) * cos(i * 2.3f);
            float x = len * f * f * (3 - 2 * f); m.point(x - 0.9f, y, z, 0.02f, alpha(GOLD, 0)); m.point(x, y, z, 0.26f, alpha(GOLD, 0.9f)); m.ribbon(SOFT, false, 1, 0.5f); bead(m, x, y, z, 0.27f, BUD, end); leaf(m, x - 0.5f, y + 0.25f, z, 0.24f, i + t * 0.2f, SAP, end); }
    }
    /** Sapling Lance: a thick living lance, leaves swept back, two green streamers winding off it. */
    private void lance(MagicMesh m, float t, float dur, float len, float e) {
        float x = 1.6f + len * e, s = 0.17f * smooth(t / 3 + 0.15f), left = 1 - smooth((e - 0.93f) / 0.07f), side = 1.9f * (1 - 0.7f * e);
        PaintFigure.rest(); PaintFigure.bend(0, 0, 0, t * 0.4f); LANCE.draw(m, x, 0.1f, side, s, PI / 2 + 0.06f, 0, -99, 99, 0.1f, tone(left));
        for (int k = 0; k < 2; k++) { int n = 24; for (int i = 0; i <= n; i++) { float f = i / (float) n, at = x - 9 * (1 - f), a = at * 1.1f + k * PI, q = 0.7f + 1.0f * (1 - f); m.point(Math.max(0.8f, at), cos(a) * q, side + sin(a) * q, 0.36f * f, alpha(k == 0 ? SAP : GOLD, left * f)); } m.ribbon(RIBBON, false, 2, -t * 0.1f); }
        for (int i = 0, n = m.some(14, 7); i < n; i++) { float at = x - 0.8f - i * 0.7f, a = i * 2.4f + t * 0.25f, q = 0.5f + 0.09f * i; if (at > 1) leaf(m, at, cos(a) * q, side + sin(a) * q, 0.38f, a, i % 2 == 0 ? 0xFF86E060 : GOLD, left * (1 - i / 16f)); }
        m.wave(1.4f, 0, 0, 1, 0, 0, 2.2f, t / 8, GOLD);
        m.streak(SOFT, false, x + 2.2f, 0.1f, side, -6, 0, 0, 0.6f, alpha(PALE, 0.55f * left), alpha(SAP, 0));
    }
    /** Mana Root Sip: a thin root whips out from the hand (len) to the foe (0), winds round it, and fat drops of mana are sucked back along it. */
    private void sip(MagicMesh m, float t, float len, float e, float end) {
        float go = ease(e * 3), drink = clamp((e - 0.22f) * 1.6f);
        thread(m, len, 0.0f, -0.4f, 0.4f, 2.5f, t * 0.15f, 0, go * end, 0.19f, t, drink * end, 1.3f);
        if (go > 0.9f) {                                                                                                // the coil round the foe
            int n = 26; float c = smooth((e - 0.2f) * 4);
            for (int i = 0; i < n; i++) { float f = i / (n - 1f) * c, a = f * 14 + t * 0.12f; X[i] = cos(a) * 0.55f; Y[i] = -0.8f + 1.6f * f; Z[i] = sin(a) * 0.55f; W[i] = 0.16f * end * (1 - 0.5f * i / n); }
            if (c > 0.05f) stem(m, n, 5, BARKD, BARK, SAP, drink * end, t);
        }
        for (int i = 0; i < 3; i++) { float f = frac(i / 3f + t * 0.075f); if (drink > 0) bead(m, len * f, -0.4f * sin(PI * f) + 0.2f * cos(f * 8), 0.2f * sin(f * 8) + 1.3f * sin(PI * f), 0.36f * (1 - 0.4f * f), MANA, end * drink * sin(PI * clamp(f * 0.9f + 0.05f))); }
        m.halo(0, 0, 0, 0.6f, 1.2f, alpha(MANA, 0.7f * drink * end * (0.6f + 0.4f * sin(t * 0.9f))));
    }
    /** One thorn of the barrage: a barbed dart with white berries, a corkscrew of green light behind it. */
    private void thorn(MagicMesh m, float t, float len, float e) {
        float x = 1.2f + len * e, left = 1 - smooth((e - 0.85f) / 0.15f), side = 2.0f * (1 - e);
        PaintFigure.rest(); PaintFigure.bend(0, 0, 0, t * 0.7f); THORN.draw(m, x, 0, side, 0.23f * smooth(t / 2 + 0.3f), PI / 2, 0, -99, 99, 0.1f, tone(left));
        int n = 20; for (int i = 0; i <= n; i++) { float f = i / (float) n, at = x - 1 - 6 * (1 - f), a = at * 1.8f, q = 0.8f + 0.8f * (1 - f); m.point(Math.max(0.6f, at), cos(a) * q, side + sin(a) * q, 0.36f * f, alpha(SAP, left * f)); } m.ribbon(RIBBON, false, 2, -t * 0.1f);
        for (int i = 0; i < 4; i++) { float at = x - 1.8f - i * 1.1f; if (at > 0.6f) bead(m, at, 0.5f * sin(i * 3f + t), side + 0.5f * cos(i * 2f + t), 0.14f, 0xFFF4FFE8, left * (1 - i / 5f)); }
        m.wave(1.3f, 0, side, 1, 0, 0, 2.6f, t / 6, GOLD);
    }
    /** Branch Sweep: a whole bough with its leaf blocks swings across in front, bending like a whip, leaves torn loose behind it. */
    private void sweep(MagicMesh m, float t, float len, float e) {
        float go = smooth(e * 1.45f - 0.06f), a = mix(-1.5f, 1.3f, go), left = 1 - smooth((e - 0.76f) / 0.24f), grow = Math.max(0, back(t / 3)), lag = 0.55f * sin(PI * clamp(go));
        for (int k = 0; k < 3 && left > 0.05f; k++) {                                     // the bough and its two forks
            int n = k == 0 ? 14 : 7; float from = k == 0 ? 0 : k == 1 ? 0.42f : 0.66f, off = k == 0 ? 0 : k == 1 ? 0.42f : -0.36f;
            for (int i = 0; i < n; i++) {
                float f = i / (n - 1f), u = k == 0 ? f : from + f * 0.34f, b = a - lag * u * u + off * f, q = (1.1f + (len - 0.9f) * u) * grow;
                X[i] = cos(b) * q; Y[i] = -0.8f + 1.5f * sin(u * PI * 0.62f) + (k == 1 ? 0.9f * f : k == 2 ? 0.5f * f : 0) + 0.1f * sin(u * 13); Z[i] = sin(b) * q; W[i] = (k == 0 ? 0.46f - 0.3f * f : 0.2f - 0.11f * f) * left;
            }
            stem(m, n, 6, DEADWOOD, LIVEWOOD, SAP, 0.25f, t);
            block(m, CROWN, X[n - 1], Y[n - 1], Z[n - 1], (k == 0 ? 0.042f : 0.03f) * grow, -a + k, 0, left);
        }
        if (go > 0.05f) for (int k = 0; k < 2; k++) {
            float from = Math.max(-1.5f, a - 1.5f), r = len * (k == 0 ? 0.92f : 0.66f);
            for (int i = 0; i <= 16; i++) { float f = i / 16f, b = mix(from, a - 0.1f, f); m.point(cos(b) * r, -0.7f + 0.25f * k, sin(b) * r, (0.55f - 0.2f * k) * sin(PI * clamp(f * 0.92f)), alpha(k == 0 ? 0xFF5CC850 : GOLD, left * f * 0.8f)); }
            m.ribbon(RIBBON, false, 2, -t * 0.08f);
        }
        for (int i = 0, n = m.some(26, 10); i < n; i++) { float b = a - 0.07f * i - 0.1f, q = len * (0.55f + 0.5f * rnd(i, 3)); if (b > -1.5f) leaf(m, cos(b) * q, -0.9f + 1.4f * rnd(i, 4) - 0.02f * i, sin(b) * q, 0.32f, i + t * 0.25f, i % 3 == 0 ? GOLD : 0xFF86E060, left * (1 - i / 32f)); }
    }

    // ------------------------------------------------------------------ the spring and the wall
    /** Root Spring: a coil of root under your feet is pressed flat and lets go; a great root throws an arc to where you land and side roots kick out along the way. */
    private void spring(MagicMesh m, float t, float dur, float len) {
        float gone = smooth((t - dur + 9) / 9), floor = -1.5f;
        float press = smooth(t / 3), let = back((t - 3) / 3), high = mix(mix(1.1f, 0.4f, press), 1.7f, let) * (1 - smooth((t - 11) / 9)), coil = 1 - smooth((t - 13) / 8);
        if (coil > 0.02f) {                                                             // the spring
            int n = 39;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), a = f * 3.5f * TAU + t * 0.12f, q = (1.65f - 0.3f * f) * (1 + 0.18f * press - 0.18f * let); X[i] = cos(a) * q; Y[i] = floor + 0.15f + high * f; Z[i] = sin(a) * q; W[i] = 0.3f * coil * (1 - 0.55f * f); }
            stem(m, n, 5, MANGD, MANG, SAP, 0.6f * let * coil, t);
        }
        float go = ease((t - 3) / 5), from = smooth((t - 12) / 11);
        if (go - from > 0.03f) for (int k = 0; k < 2; k++) {                            // the two great roots of the leap, wound round each other
            int n = 30;
            for (int i = 0; i < n; i++) {
                float f = mix(from, go, i / (n - 1f)), a = f * 11 + k * PI, q = 0.55f;
                X[i] = (len - 0.7f) * f; Y[i] = floor + 2.3f * sin(PI * f) + q * cos(a); Z[i] = 1.3f * sin(PI * f) + q * sin(a); W[i] = (0.52f - 0.28f * f) * (1 - from * 0.6f);
            }
            stem(m, n, 5, MANGD, MANG, SAP, 0.3f * (1 - from), t + k * 9);
        }
        for (int k = 1; k <= 2; k++) for (int side = -1; side <= 1; side += 2) {        // roots that kick sideways: the shove
            float g = back((t - 2 - 1.6f * k) / 4) * (1 - smooth((t - 17 - k) / 8));
            root(m, (len - 1) * k / 2.7f, floor, side * 1.2f, side > 0 ? 0 : PI, 0.062f, g, 0.5f, 0.09f, 0.04f, t, 1);
        }
        float land = back((t - 6) / 4) * (1 - smooth((t - dur + 10) / 9));
        for (int i = 0; i < 7; i++) {                                                   // and they catch you: a nest of roots, lower than your eyes
            float a = i * TAU / 7 + 0.3f;
            root(m, len + cos(a) * 1.1f, floor, sin(a) * 1.1f, PI / 2 - a, 0.033f, land, 0.7f, 0.26f, 0.03f, t, 1);
        }
        m.sign(CRACK, false, 0, -0.98f, 0, 0, 1, 0, 2.2f * ease(t / 3), 0.7f, alpha(0xFF2A1C0E, 1 - gone));
        if (land > 0.02f) m.sign(CRACK, false, len, -0.98f, 0, 0, 1, 0, 1.9f * land, 2.3f, alpha(0xFF2A1C0E, 1 - gone));
        m.wave(0, -0.9f, 0, 0, 1, 0, 3.2f, (t - 3) / 10, SAP);
        for (int i = 0, n = m.some(34, 16); i < n; i++) {                               // leaves torn up by the leap
            float age = (t - 3 - 5 * rnd(i, 1)) / 14; if (age <= 0 || age >= 1) continue;
            float a = i * 2.4f, q = 0.5f + 2.2f * ease(age), at = i % 3 == 0 ? len : i % 3 == 1 ? 0 : len * rnd(i, 2);
            leaf(m, at + cos(a) * q, floor + 0.6f + 2.4f * sin(PI * age * 0.8f) * rnd(i, 3) + 0.4f, sin(a) * q, 0.25f, a + t * 0.3f, i % 2 == 0 ? GOLD : SAP, 1 - age * age);
        }
    }
    /** Living Root Wall: the ground splits along a line, roots shoot up slanting both ways and knit into a wall with thorns along its top; green sap runs up it while it lives. */
    private void rootWall(MagicMesh m, float t, float dur, float cz) {
        float gone = smooth((t - dur + 12) / 12), stay = 1 - gone, open = ease(t / 3);
        for (int i = 0; i < 4; i++) crack(m, 0, cz - 1.8f + 1.2f * i, 1.3f * open, stay);
        for (int face = -1; face <= 1; face += 2) {
            float x = face * 0.66f;
            for (int i = 0; i < 3; i++) for (int lean = -1; lean <= 1; lean += 2) {      // the lattice
                float z = cz + lean * (-2.0f + 1.15f * i), g = back((t - 2 - i * 0.7f) / 6) * stay;
                root(m, x + 0.07f * lean, 0, z, lean > 0 ? 0 : PI, 0.066f - 0.004f * (i % 2), g, 0.46f, 0.015f, 0.012f, t, 1);
            }
            for (int k = 0; k < 2; k++) {                                                // two bands that bind it
                if (face > 0 && m.eye(0) < 0 || face < 0 && m.eye(0) > 0) break;           // only on the side you see
                float go = ease((t - 6 - 2 * k) / 8); if (go <= 0.03f || stay <= 0.03f) continue;
                int n = 15;
                for (int i = 0; i < n; i++) { float f = go * i / (n - 1f), u = k == 0 ? f : 1 - f; X[i] = x * 1.2f + 0.1f * face * sin(u * 17); Y[i] = (k == 0 ? 0.75f : 2.05f) * stay + 0.22f * sin(u * 11 + k * 2); Z[i] = cz - 2.15f + 4.3f * u; W[i] = 0.14f * stay; }
                stem(m, n, 5, MANGD, MANG, SAP, 0.45f + 0.4f * sin(t * 0.14f + k * 3), t);
            }
        }
        float crown = back((t - 7) / 5) * stay;
        if (crown > 0.02f) for (int i = 0; i < 9; i++) {                                 // thorns along the top
            float z = cz - 2.0f + 0.5f * i, tall = (0.8f + 0.5f * rnd(i, 4)) * crown, lean = (rnd(i, 5) - 0.5f) * 0.7f;
            point3(m, (i % 2 == 0 ? 0.4f : -0.4f), 2.9f * stay, z, (rnd(i, 6) - 0.5f) * 0.8f, tall * 1.2f, lean, 0.2f, 0.2f, 0.15f, 1, 4, i, 0xFF2A1A0E, 0xFF7A5A38, 1);
        }
        for (int end = -1; end <= 1; end += 2) for (int i = 0; i < 2; i++)               // stilt roots at both ends
            root(m, (i * 2 - 1) * 0.4f, 0, cz + end * (2.0f + 0.1f * i % 2), end > 0 ? 0 : PI, 0.03f + 0.008f * (i % 2), back((t - 4 - i) / 5) * stay, 0.55f, 0.3f, 0.02f, t, 1);
        float leafy = ease((t - 8) / 10) * stay;
        for (int i = 0, n = m.some(40, 20); i < n; i++) {                                // leaf clumps in the weave and on the crest
            float z = cz - 2.1f + 4.2f * rnd(i, 1), y = i % 3 == 0 ? 3.0f + 0.3f * rnd(i, 2) : 0.4f + 2.5f * rnd(i, 2), x = i % 2 == 0 ? 0.82f : -0.82f;
            leaf(m, x, y * (1 - 0.5f * gone) + 0.03f * sin(t * 0.1f + i), z, 0.34f * leafy, i * 1.3f + 0.1f * sin(t * 0.08f + i), i % 4 == 0 ? GOLD : i % 4 == 1 ? 0xFF86E060 : SAP, leafy);
        }
        motes(m, 0, 0.2f, cz, 1.8f, 3.2f, 14, t, 0.16f, SAP, leafy);
        if (t < 14) m.wave(0, 0.08f, cz, 0, 1, 0, 3.2f, t / 14, SAP);
        if (gone > 0.02f) leaves(m, 0, 0, cz, 2.2f, 2.6f, 24, t, 0.05f, 0.34f, gone * (1 - gone) * 3);
    }

    // ------------------------------------------------------------------ zones
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        float end = 1 - smooth((t - dur + Math.min(12, dur * 0.25f)) / Math.min(12, dur * 0.25f));
        switch (spell) {
            case 0: sprout(m, t, dur, r, end); return true;
            case 20: tint = 0xFFAA6E4E; rootWall(m, t, dur, r); tint = 0xFFFFFFFF; return true;
            case 1: cage(m, t, dur, r, end); return true;
            case 2: descent(m, t, dur, r, end); return true;
            case 3: if (r < 2) snatch(m, t, dur, r, end); else budding(m, t, dur, r, end); return true;
            case 4: ash(m, t, dur, r, end); return true;
            case 5: mistilteinn(m, t, dur, r, end); return true;
            case 7: dracaena(m, t, dur, r, end); return true;
            case 12: canopy(m, t, dur, r, end); return true;
            case 13: heart(m, t, dur, r, end); return true;
            case 14: net(m, t, dur, r, end); return true;
            case 15: lightTree(m, t, dur, r, end); return true;
            case 16: eruption(m, t, dur, r, end); return true;
            case 17: drinkers(m, t, dur, r, end); return true;
            case 18: awakening(m, t, dur, r, end); return true;
            default: return false;
        }
    }
    private static float face(float a) { return (float) Math.atan2(-cos(a), -sin(a)); }      // the yaw that turns a piece standing at angle a towards the middle

    /** Mistilteinn Seed lands: roots burst out of the seed and curl in on the foe, and a young tree shoots up through them. */
    private void sprout(MagicMesh m, float t, float dur, float r, float end) {
        crack(m, 0, 0, r * 1.15f, end);
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + 0.5f, g = back((t - i * 0.4f) / 6); root(m, cos(a) * r * 0.62f, 0, sin(a) * r * 0.62f, face(a) + 0.35f, 0.052f, g, -0.45f, 0.36f, 0.1f, t, end); }
        float g = back((t - 4) / 10) * end;
        trunk(m, 0, 0, 0, 0, 0.038f, g, 0, end);
        block(m, CROWN, 0, 2.95f * g, 0, 0.055f * g, 0.4f, 0, end);
        ring(m, 0, 0.08f, 0, r * 1.6f * ease(t / 9), 0.6f, SAP, 1 - t / 14);
        motes(m, 0, 0, 0, r, 3.2f, 16, t, 0.11f, SAP, end);
        leaves(m, 0, 0.2f, 0, r * 1.3f, 3.6f, 14, t, 0.02f, 0.22f, end);
    }
    /** Root Bind: the ground splits and seven roots wind up round the foe into a cage higher than it is, the light climbing; at the end they drag and sink. */
    private void cage(MagicMesh m, float t, float dur, float r, float end) {
        crack(m, 0, 0, r, end);
        float tight = smooth((t - 8) / 8), yank = smooth((t - dur + 12) / 6);
        for (int i = 0; i < 7; i++) { float a = i * TAU / 7, q = r * (0.45f - 0.08f * tight); root(m, cos(a) * q, 0, sin(a) * q, face(a) + 0.9f, 0.060f + 0.008f * (i % 2), back((t - (i % 3)) / 7), -0.5f - 0.1f * yank, 0.20f + 0.14f * tight + 0.08f * yank, 0.05f * (1 - tight) + 0.02f, t, end); }
        for (int k = 0; k < 3; k++) { float f = frac(t / 10 + k / 3f); ring(m, 0, 0.15f + 2.6f * f, 0, r * (0.42f - 0.15f * f), 0.2f, SAP, end * sin(PI * f) * smooth(t / 8)); }
        for (int i = 0; i < 8; i++) { float a = i * 2.4f, d = r * (0.6f + 0.4f * rnd(i, 1)), h = t / 10; if (h < 1) m.sprite(SOFT, false, cos(a) * d * h, 0.2f + 2.4f * h - 2.4f * h * h, sin(a) * d * h, 0.22f * (1 - h), 0, alpha(SOIL, 1)); }
        motes(m, 0, 0, 0, r * 0.6f, 3.4f, 12, t, 0.1f, MANA, end * smooth(t / 12));
    }
    /** Magic Tree Descent: a ring opens in the sky, the great tree comes down out of it root first and strikes the ground; its roots run out to the rim, and for the whole time light is drunk along them and leaves come down. */
    private void descent(MagicMesh m, float t, float dur, float r, float end) {
        float come = clamp(t / 28), high = 11 * (1 - come * come), land = clamp((t - 28) / 16), tree = 1 - smooth((t - 75) / 30), open = smooth(t / 8) * (1 - smooth((t - 45) / 20));
        if (open > 0.02f) {                                                                                              // the gate in the sky
            m.sigil(SIGIL_NATURE, 0, 13.5f, 0, 0, -1, 0, 6f * open, t * 0.03f, 0.4f, t / 14, 0, SAP, GOLD);
            m.halo(0, 13.3f, 0, 3.0f * open, 6.5f * open, alpha(GOLD, 0.6f * open));
        }
        float g = smooth(t / 5);
        trunk(m, 0, high, 0, 0.6f, 0.128f * g, 1, 0, tree);
        block(m, CROWN, 0, high + 8.7f, 0, 0.24f * g, 0.2f, 0, tree);
        block(m, CROWN, 3.3f, high + 6.8f, 2.0f, 0.115f * g, 1.0f, 0, tree);
        block(m, CROWN, -2.8f, high + 7.2f, -2.6f, 0.115f * g, 2.0f, 0, tree);
        if (t < 40) { for (int i = 0; i < 6; i++) { float a = i * TAU / 6; m.streak(SOFT, false, cos(a) * 2, high + 9, sin(a) * 2, 0, Math.max(0, Math.min(6, 13.5f - high - 9)), 0, 0.3f, alpha(GOLD, 0.6f * (1 - come)), alpha(SAP, 0)); } }
        if (land > 0) {
            ring(m, 0, 0.1f, 0, r * 1.1f * ease(land), 1.4f, GOLD, 1 - land);
            crack(m, 0, 0, r * 0.55f * ease(land * 2), end);
            for (int i = 0; i < 9; i++) { float a = i * TAU / 9 + 0.2f; root(m, cos(a) * 1.0f, -0.2f, sin(a) * 1.0f, face(a) + PI, r * 0.0172f, ease(land * 1.4f - i * 0.03f), 1.02f, 0.20f + 0.03f * (i % 3), 0.10f, i * 3, end); }
        }
        float beat = frac(t / 20);
        if (t > 40) {
            for (int i = 0, n = m.some(18, 9); i < n; i++) { float a = i % 9 * TAU / 9 + 0.2f, f = frac(t / 30 + i * 0.137f), q = r * (1 - f) * 0.9f + 1; bead(m, cos(a) * q, 0.45f + 0.5f * sin(PI * (1 - f)), sin(a) * q, 0.17f, MANA, end * sin(PI * f)); }
            ring(m, 0, 0.07f, 0, r * (1 - beat * 0.75f), 0.5f, SAP, end * 0.7f * sin(PI * beat));
        }
        leaves(m, 0, 0.1f, 0, r * 0.85f, 8, 46, t, 0.006f, 0.3f, end * smooth((t - 30) / 20));
        motes(m, 0, 0, 0, r * 0.9f, 4.5f, 30, t, 0.14f, SAP, end * smooth((t - 30) / 20));
    }
    /** Budding of Yggdrasil: twelve vast roots heave up all round and arch in over the place, buds on them break into leaf and golden light rains down. */
    private void budding(MagicMesh m, float t, float dur, float r, float end) {
        float q = r * 0.8f, open = ease((t - 22) / 16);
        ring(m, 0, 0.08f, 0, q + 0.6f, 0.7f, SAP, end * smooth(t / 6));
        ring(m, 0, 0.1f, 0, r * ease(t / 14), 1.2f, GOLD, 1 - t / 22);
        for (int i = 0; i < 12; i++) {
            float a = i * TAU / 12, g = back((t - i % 4 * 2) / 18), x = cos(a) * q, z = sin(a) * q, s = r * (0.0115f + (i % 2) * 0.0032f);
            root(m, x, -0.3f, z, face(a), s, g, -0.18f, 0.25f + 0.05f * (i % 2), 0.05f, t, end);
            // where the root's upper joints are: along its arch
            float hx = cos(a) * (q - s * 22), hz = sin(a) * (q - s * 22), hy = s * 42 * g;
            if (i % 3 == 0) block(m, CROWN, cos(a) * (q - s * 36), s * 45, sin(a) * (q - s * 36), 0.1f * open, a, 0, end);
            float bloom = open * end;
            if (bloom > 0.02f && i % 3 != 0) { for (int k = 0; k < 5; k++) { float b = k * TAU / 5 + t * 0.02f; leaf(m, hx + cos(b) * 0.65f * bloom, hy + sin(b) * 0.65f * bloom, hz, 0.7f * bloom, PI / 2 + b, k % 2 == 0 ? BUD : 0xFFFFF2C0, end); } bead(m, hx, hy, hz, 0.3f * bloom, 0xFFFFFFE8, end); }
            bead(m, hx, hy, hz, 0.28f * smooth((t - 14) / 8) * (1 - 0.7f * open), BUD, end);
        }
        leaves(m, 0, 0.2f, 0, q, 7.5f, 44, t, 0.01f, 0.28f, end * smooth((t - 20) / 10));
        motes(m, 0, 0, 0, q, 6, 36, t, 0.16f, GOLD, end * smooth(t / 20));
        for (int i = 0; i < 4; i++) { float f = frac(t / 25 + i * 0.25f); ring(m, 0, 0.12f, 0, q * f, 0.45f, i % 2 == 0 ? SAP : GOLD, end * 0.6f * (1 - f) * smooth(f * 5)); }
    }
    /** A shot caught in the air: a knot of roots claps shut round it. */
    private void snatch(MagicMesh m, float t, float dur, float r, float end) {
        float g = ease(t / 5), shut = smooth((t - 3) / 5);
        for (int i = 0; i < 4; i++) { float a = i * TAU / 4 + 0.4f; root(m, cos(a) * 0.7f, -1.1f, sin(a) * 0.7f, face(a), 0.043f, g, -0.62f + 0.1f * shut, 0.30f + 0.14f * shut, 0, t, end); }
        m.halo(0, 0, 0, 0.3f, 0.9f, alpha(SAP, (1 - t / dur) * 0.9f)); sparks(m, 0, 0, 0, 1.4f, t / 12, 10, 3, PALE, SAP);
        leaves(m, 0, -0.8f, 0, 1.0f, 1.6f, 7, t, 0.03f, 0.2f, end);
    }
    /** Magic Warding Ash: three slender ash trunks and a great parasol of feathered ash leaves over the caster; its boughs lash out at what flies in. */
    private void ash(MagicMesh m, float t, float dur, float r, float end) {
        float g = back(t / 16);
        for (int i = 0; i < 3; i++) { float a = i * TAU / 3 + 0.55f; trunk(m, cos(a) * r * 0.95f, 0, sin(a) * r * 0.95f, face(a), 0.066f, g, 0.55f, end); }
        float open = back((t - 8) / 14) * end, y = 5.3f;
        if (open > 0.02f) for (int i = 0, n = 12; i < n; i++) {
            float a = i * TAU / n + t * 0.006f, lash = clamp(sin(t * 0.17f + i * 5 * TAU / n)), tip = 0.14f + 0.34f * (i % 2) - 0.3f * lash * lash;
            PaintFigure.rest(); PaintFigure.bend(1, 0.34f - 0.4f * lash * lash, 0, 0);
            FROND.draw(m, 0, y - 0.6f * (i % 2), 0, r * 0.026f * open * (i % 2 == 0 ? 1.15f : 0.95f), (float) Math.atan2(cos(a), sin(a)), tip, -99, 99, 0.1f, tone(end));
        }
        block(m, CROWN, 0, y - 0.4f, 0, 0.07f * open, 0.3f, 0, end);
        ring(m, 0, 0.08f, 0, r * 1.45f, 0.4f, 0xFFB8E8C0, end * 0.8f * smooth(t / 10));
        for (int i = 0; i < 3; i++) { float f = frac(t / 30 + i / 3f); ring(m, 0, y * (1 - f) + 0.1f, 0, r * (0.8f + 0.65f * f), 0.18f, PALE, end * 0.55f * sin(PI * f) * smooth((t - 14) / 10)); }
        leaves(m, 0, 0.2f, 0, r * 1.4f, 5, 26, t, 0.007f, 0.2f, end * smooth((t - 12) / 10));
        motes(m, 0, 0, 0, r, 4, 14, t, 0.09f, PALE, end);
    }
    /** Great Tree Mistilteinn: four braided trunks bow together over the caster into a vault hung with huge mistletoe, roots run out to the rim, and the drunk mana streams in along them and up. */
    private void mistilteinn(MagicMesh m, float t, float dur, float r, float end) {
        float g = ease(t / 26), q = r * 0.44f, last = smooth((t - 100) / 6);
        crack(m, 0, 0, r * 0.6f, end);
        ring(m, 0, 0.08f, 0, r * ease(t / 18), 0.7f, SAP, end);
        for (int i = 0; i < 4; i++) {
            float a = i * TAU / 4 + PI / 4;
            trunk(m, cos(a) * q, 0, sin(a) * q, face(a), 0.11f, g, 0.66f, end);
            float open = back((t - 20) / 14);
            block(m, MISTLE, cos(a) * q * 0.45f, 7.9f * g, sin(a) * q * 0.45f, 0.17f * open, a, 0.1f, end);
        }
        block(m, MISTLE, 0, 8.8f * g, 0, 0.21f * back((t - 26) / 14), t * 0.01f, 0, end);
        for (int i = 0; i < 5; i++) { float a = i * TAU / 5 + 0.15f; root(m, cos(a) * q * 1.05f, -0.2f, sin(a) * q * 1.05f, face(a) + PI, r * 0.0078f, ease((t - 6 - i) / 16), 1.12f, 0.17f - 0.45f * last * (i % 2), 0.12f, i * 2, end); }
        float fed = smooth((t - 16) / 10) * end;
        for (int i = 0, n = m.some(24, 14); i < n; i++) {
            float a = i % 5 * TAU / 5 + 0.15f, f = frac(t / 24 + i * 0.21f);
            if (f < 0.6f) { float d = mix(r, q, f / 0.6f); bead(m, cos(a) * d, 0.5f + 0.4f * sin(f * 21 + i), sin(a) * d, 0.2f, MANA, fed * smooth(f * 8)); }
            else { float u = (f - 0.6f) / 0.4f, b = i % 4 * TAU / 4 + PI / 4, d = q * (1 - 0.55f * u * u); bead(m, cos(b) * d, 0.5f + 7 * u * g, sin(b) * d, 0.17f, 0xFFF4FFE8, fed * (1 - u * u)); }
        }
        for (int i = 0; i < 10; i++) { float a = i * 2.4f, d = r * (0.12f + 0.28f * rnd(i, 3)), hang = 6.6f - 2.6f * rnd(i, 4), sway = 0.25f * sin(t * 0.07f + i), x = cos(a) * d + sway, z = sin(a) * d;      // berries on long stalks
            m.point(x - sway, 8.2f * g, z, 0.03f, alpha(0xFF8CD070, fed)); m.point(x, hang * g, z, 0.03f, alpha(0xFF8CD070, fed)); m.ribbon(SOFT, false, 1, 0.5f); bead(m, x, hang * g, z, 0.17f, 0xFFF4FFE8, fed); }
        float beat = frac(t / 20); ring(m, 0, 0.1f, 0, r * (1 - beat), 0.8f, GOLD, fed * 0.7f * sin(PI * beat));
        leaves(m, 0, 0.3f, 0, r * 0.7f, 8, 20, t, 0.008f, 0.3f, fed);
    }
    /** Dracaena Formation: a square array is written on the ground and six dragon trees burst up round its rim, their flat crowns like raised shields. */
    private void dracaena(MagicMesh m, float t, float dur, float r, float end) {
        float write = ease(t / 6);
        for (int k = 0; k < 2; k++) { float turn = PI / 4 * k + 0.2f; for (int i = 0; i < 4; i++) { float a = turn + i * PI / 2, b = a + PI / 2, q = r * 0.95f; m.point(cos(a) * q, 0.09f, sin(a) * q, 0.13f, alpha(k == 0 ? SAP : GOLD, end)); m.point(mix(cos(a), cos(b), write) * q, 0.09f, mix(sin(a), sin(b), write) * q, 0.13f, alpha(k == 0 ? SAP : GOLD, end)); m.ribbon(SOFT, false, 1, 0.5f); } }
        ring(m, 0, 0.07f, 0, r, 0.45f, PALE, end * write);
        for (int i = 0; i < 6; i++) {
            float a = i * TAU / 6 + 0.25f, g = back((t - 1 - i % 2 * 2) / 7), x = cos(a) * r * 0.86f, z = sin(a) * r * 0.86f, s = 0.082f * (0.88f + 0.22f * (i % 2)), sink = (1 - g) * 50 * s;
            PaintFigure.rest(); DRAGON.draw(m, x, -sink, z, s, a * 1.7f, 0, sink - 0.2f, 99, 0.15f, tone(end));
            crack(m, x, z, 1.5f, end * smooth(t / 3));
            float h = t / 11; if (h < 1) for (int k = 0; k < 3; k++) { float b = a + (k - 1) * 0.6f; m.sprite(SOFT, false, x + cos(b) * 1.6f * h, 0.2f + 3 * h - 3 * h * h, z + sin(b) * 1.6f * h, 0.3f * (1 - h), 0, alpha(SOIL, 1)); }
        }
        ring(m, 0, 0.12f, 0, r * 1.25f * ease(t / 10), 0.9f, SAP, 1 - t / 13);
        motes(m, 0, 0, 0, r, 5, 22, t, 0.13f, GOLD, end);
        leaves(m, 0, 0.5f, 0, r * 1.1f, 4.5f, 20, t, 0.02f, 0.25f, end * smooth((t - 4) / 5));
    }
    /** Canopy Shelter: branches reach in from four sides and unfold one thick roof of leaf blocks over everyone. */
    private void canopy(MagicMesh m, float t, float dur, float r, float end) {
        for (int i = 0; i < 4; i++) { float a = i * PI / 2 + 0.75f; root(m, cos(a) * r * 0.9f, 0, sin(a) * r * 0.9f, face(a), r * 0.013f, back(t / 9), -0.12f, 0.29f, 0.03f, t, end); }
        float g = back((t - 4) / 9);
        block(m, CROWN, 0, 4.1f, 0, 0.14f * g, 0.3f, 0, end);
        for (int i = 0; i < 7; i++) { float a = i * TAU / 7, open = back((t - 6 - i * 0.5f) / 9); block(m, CROWN, cos(a) * r * 0.55f * open, 4.4f, sin(a) * r * 0.55f * open, 0.095f * open, a, 0, end); }
        float lit = smooth((t - 8) / 6) * end;
        for (int i = 0; i < 9; i++) { float a = i * 2.4f, d = r * 0.6f * (float) Math.sqrt(rnd(i, 2)); m.streak(SOFT, false, cos(a) * d, 3.3f, sin(a) * d, 0, -3.2f, 0, 0.22f + 0.2f * rnd(i, 3), alpha(GOLD, 0.45f * lit), alpha(GOLD, 0)); }
        ring(m, 0, 0.08f, 0, r * ease(t / 10), 0.7f, GOLD, end);
        leaves(m, 0, 0.2f, 0, r * 0.8f, 4, 24, t, 0.012f, 0.22f, lit);
        motes(m, 0, 0, 0, r * 0.8f, 3.5f, 20, t, 0.12f, GOLD, lit);
    }
    /** Heartroot Mending: two thick roots rise and curve together into a heart over the caster, it beats twice, and each beat sends sap out through the ground that rises in drops. */
    private void heart(MagicMesh m, float t, float dur, float r, float end) {
        float g = back(t / 10), beat = 1 + 0.14f * (bump(t, 12) + bump(t, 19)), s = 0.046f * g * beat;
        float look = (float) Math.atan2(m.eye(0), m.eye(2));
        for (int side = -1; side <= 1; side += 2) {                                                                      // half a heart: out from the point, over, and down into the cleft
            PaintFigure.rest(); PaintFigure.bend(0, 0, 0, -side * 0.79f); PaintFigure.bend(1, 0, 0, side * 0.26f); PaintFigure.bend(2, 0, 0, side * 0.70f); PaintFigure.bend(3, 0, 0, side * 1.48f); PaintFigure.bend(4, 0, 0, side * 0.96f);
            ROOT.draw(m, side * 0.08f, 2.45f, 0, s * 1.35f, look, 0, -99, 99, 0.1f, tone(end));
        }
        m.halo(0, 3.5f, 0, 0.3f * beat, 1.6f * beat * g, alpha(SAP, 0.6f * end)); bead(m, 0, 3.45f, 0, 0.3f * beat * g, SAP, end);
        for (int i = 0; i < 7; i++) { float a = i * TAU / 7 + 0.3f; root(m, cos(a) * 1.2f, -0.25f, sin(a) * 1.2f, face(a) + PI, r * 0.0085f, ease((t - 2) / 12), 1.2f, 0.12f, 0.14f, i, end); }
        for (int k = 0; k < 2; k++) { float w = (t - 12 - k * 7) / 12; if (w > 0 && w < 1) ring(m, 0, 0.12f, 0, r * ease(w), 1.1f, k == 0 ? SAP : GOLD, (1 - w) * end); }
        for (int i = 0, n = m.some(30, 12); i < n; i++) { float a = i * 2.4f, d = r * 0.9f * (float) Math.sqrt(rnd(i, 4)), f = clamp((t - 8 - d * 1.2f - 4 * rnd(i, 5)) / 16); if (f > 0 && f < 1) { bead(m, cos(a) * d, 0.2f + 2.6f * f, sin(a) * d, 0.14f, i % 3 == 0 ? BUD : SAP, sin(PI * f) * end); m.streak(SOFT, false, cos(a) * d, 0.2f + 2.6f * f, sin(a) * d, 0, -0.8f, 0, 0.07f, alpha(SAP, (1 - f) * end), alpha(SAP, 0)); } }
    }
    private static float bump(float t, float at) { float d = (t - at) / 2.5f; return Math.max(0, 1 - d * d); }
    /** Warding Root Net: roots spring from the rim and bend flat over one another, two rings of creeper knit them, and the lattice clamps down with seals on its knots. */
    private void net(MagicMesh m, float t, float dur, float r, float end) {
        float g = back(t / 8), clamp = smooth((t - 9) / 5), high = 2.7f - 0.9f * clamp;
        crack(m, 0, 0, r, end);
        for (int i = 0; i < 8; i++) { float a = i * TAU / 8; root(m, cos(a) * r, 0, sin(a) * r, face(a) + (i % 2 == 0 ? 0.28f : -0.28f), r * 0.0205f, g, 0.12f + 0.2f * clamp, 0.32f, 0.015f, t, end); }
        float knit = ease((t - 5) / 7) * end;
        for (int k = 0; k < 2; k++) { int n = 33; float q = r * (k == 0 ? 0.7f : 0.36f), y = high * (k == 0 ? 0.82f : 1.12f);
            for (int i = 0; i < n; i++) { float a = i * TAU / 32 * knit; X[i] = cos(a) * q; Z[i] = sin(a) * q; Y[i] = y + 0.18f * sin(a * 8 + k * PI); W[i] = 0.13f * smooth(knit * 3); }
            if (knit > 0.05f) stem(m, n, 5, BARKD, BARK, SAP, end, t);
        }
        for (int i = 0; i < 8; i++) { float a = i * TAU / 8 + PI / 8, q = r * 0.7f, f = smooth((t - 8 - i * 0.4f) / 4) * end; m.sign(SIGIL_SEAL, false, cos(a) * q, high * 0.82f + 0.3f, sin(a) * q, cos(a) * 0.5f, 1, sin(a) * 0.5f, 0.55f * f, t * 0.06f, alpha(i % 2 == 0 ? GOLD : PALE, f)); }
        ring(m, 0, 0.08f, 0, r, 0.5f, GOLD, end * smooth(t / 4));
        bead(m, 0, high + 0.35f, 0, 0.35f * smooth((t - 9) / 4), BUD, end);
        motes(m, 0, 0, 0, r, 2.8f, 16, t, 0.1f, GOLD, knit);
    }
    /** Spirit Light Tree: a tree made of light over the caster; its shining boughs bow down to the ground all round, and every second a drop of shared mana runs down each. */
    private void lightTree(MagicMesh m, float t, float dur, float r, float end) {
        float g = ease(t / 18), top = 6.5f, q = r * 0.78f;
        for (int k = 0; k < 3; k++) { int n = 10; for (int i = 0; i <= n; i++) { float f = i / (float) n, a = f * 5 + k * TAU / 3 + t * 0.04f, w = 0.55f * (1 - f) + 0.12f; m.point(cos(a) * w, 2.7f + (top - 2.7f) * f * g, sin(a) * w, 0.42f * sin(PI * clamp(f * 0.8f + 0.1f)), alpha(k == 0 ? BUD : k == 1 ? SAP : PALE, end)); } m.ribbon(RIBBON, false, 1.5f, -t * 0.04f); }
        for (int i = 0; i < 8; i++) {
            float a = i * TAU / 8 + 0.2f, ca = cos(a), sa = sin(a), d = q * (i % 2 == 0 ? 1 : 0.72f), up = i % 2 == 0 ? 2.6f : 3.6f, reach = ease((t - 6 - i) / 16);
            if (reach < 0.04f) continue;
            for (int lay = 0; lay < 2; lay++) { for (int k = 0; k <= 12; k++) { float f = reach * k / 12f, w = d * f, y = top * g + up * sin(PI * f) * (1 - 0.3f * f) - (top - 1.3f) * f * f; m.point(ca * w, y, sa * w, (lay == 0 ? 0.42f : 0.13f) * (1 - 0.6f * f), alpha(lay == 0 ? (i % 2 == 0 ? 0xFFE8C840 : SAP) : PALE, end)); } m.ribbon(lay == 0 ? RIBBON : SOFT, lay == 1, 1, -t * 0.05f); }
            for (int k = 1; k < 4; k++) { float f = k / 4f * reach, w = d * f, y = top * g + up * sin(PI * f) * (1 - 0.3f * f) - (top - 1.3f) * f * f; int s = k % 2 == 0 ? 1 : -1;      // a twig off the bough, forked, with its leaves
                float tx = ca * (w + 0.7f) - sa * 1.3f * s, tz = sa * (w + 0.7f) + ca * 1.3f * s, ty = y + 0.9f - 0.3f * k;
                m.point(ca * w, y, sa * w, 0.13f, alpha(i % 2 == 0 ? BUD : SAP, end)); m.point((ca * w + tx) / 2, y + 0.65f, (sa * w + tz) / 2, 0.09f, alpha(i % 2 == 0 ? BUD : SAP, end)); m.point(tx, ty, tz, 0.02f, alpha(PALE, end)); m.ribbon(RIBBON, false, 1, -t * 0.05f);
                for (int j = 0; j < 3; j++) leaf(m, tx + 0.3f * cos(j * 2.1f + k), ty + 0.3f * sin(j * 2.1f + i), tz + 0.3f * sin(j * 2.1f + k), 0.32f, j * 2 + sin(t * 0.1f + k), j == 0 ? BUD : 0xFF9CF070, end); }
            for (int k = 0; k < 2; k++) { float f = (k == 0 ? 0.45f : 0.75f); if (reach < f) continue; float w = d * f, y = top * g + up * sin(PI * f) * (1 - 0.3f * f) - (top - 1.3f) * f * f, long_ = 2.2f - 0.6f * k, sw = 0.25f * sin(t * 0.09f + i + k * 2);      // weeping strands of leaves
                m.point(ca * w, y, sa * w, 0.06f, alpha(0xFF8CE060, end)); m.point(ca * w - sa * sw, y - long_, sa * w + ca * sw, 0.015f, alpha(BUD, end)); m.ribbon(SOFT, false, 1, 0.5f);
                for (int j = 1; j <= 4; j++) { float h = j / 4f; leaf(m, ca * w - sa * sw * h + (j % 2 == 0 ? 0.12f : -0.12f), y - long_ * h, sa * w + ca * sw * h, 0.2f, PI / 2 + (j % 2 == 0 ? 0.5f : -0.5f), j % 2 == 0 ? BUD : 0xFF86E060, end); } }
            bead(m, ca * d * reach, 1.3f + top * (g - 1) + (top - 1.3f) * (1 - reach * reach), sa * d * reach, 0.34f, BUD, end);
            float f = frac(t / 20); if (t > 20 && f < reach) { float w = d * f; bead(m, ca * w, top + up * sin(PI * f) * (1 - 0.3f * f) - (top - 1.3f) * f * f, sa * w, 0.3f, PALE, end); }
            float pulse = frac(t / 20 + 0.02f); ring(m, ca * d, 0.1f, sa * d, 1.3f * pulse + 0.2f, 0.2f, BUD, end * (1 - pulse) * smooth((t - 24) / 4));
        }
        m.halo(0, top * g, 0, 0.8f, 3.2f * g, alpha(BUD, 0.55f * end));
        ring(m, 0, 0.07f, 0, r * g, 0.6f, BUD, 0.7f * end);
        leaves(m, 0, 0.2f, 0, r * 0.8f, 6.5f, 34, t, 0.006f, 0.24f, end * g);
        motes(m, 0, 0, 0, r * 0.8f, 5, 26, t, 0.11f, GOLD, end);
    }
    /** Great Root Eruption: the ground bursts and great roots spear up and outward, throwing clods of earth. */
    private void eruption(MagicMesh m, float t, float dur, float r, float end) {
        crack(m, 0, 0, r * 1.05f, end);
        ring(m, 0, 0.2f, 0, r * 1.15f * ease(t / 9), 1.6f, 0xFFD8C090, 1 - t / 12);
        for (int i = 0; i < 11; i++) {
            float a = i * TAU / 11 + 0.15f * sin(i * 3.1f), q = r * (i % 2 == 0 ? 0.8f : 0.57f), g = back((t - i % 3 * 1.2f) / 5.5f) * (1 - 0.5f * smooth((t - dur + 7) / 7)), s = r * (0.0138f + 0.0035f * (i % 3 == 0 ? 1 : 0));
            root(m, cos(a) * q, -0.2f, sin(a) * q, face(a) + PI, s, g, 0.25f + 0.2f * (i % 2 == 0 ? 1 : 0), 0.06f * (i % 3) - 0.04f, 0.04f, t, end);
        }
        float h = t / 16;
        if (h < 1) for (int i = 0, n = m.some(26, 10); i < n; i++) { float a = i * 2.4f, v = 0.5f + 0.7f * rnd(i, 1), q = r * (0.35f + 0.8f * v * h), y = 0.3f + 11 * v * h - 10 * h * h; if (y > 0) rock(m, cos(a) * q, y, sin(a) * q, 0.25f * (0.5f + rnd(i, 2)) * (1 - 0.5f * h), i + h * 8, i % 4 == 0 ? 0xFF2C5A1C : 0xFF3A2410, i % 4 == 0 ? 0xFF7CC44C : 0xFF9A6C40); }
        for (int i = 0; i < 10; i++) { float a = i * TAU / 10, f = t / dur; m.sprite(SMOKE, false, cos(a) * r * (0.5f + 0.6f * ease(f)), 0.5f + f, sin(a) * r * (0.5f + 0.6f * ease(f)), 1.3f + f, i, alpha(0xFFB09870, 0.75f * (1 - f))); }
        motes(m, 0, 0, 0, r, 4, 20, t, 0.14f, SAP, end);
    }
    /** Mana-Drinking Field: a ring of thin feeder roots with fat bulbs sway round you; each second the bulbs swell and the drawn mana spirals down and in. */
    private void drinkers(MagicMesh m, float t, float dur, float r, float end) {
        float beat = frac(t / 20), swell = 1 + 0.5f * bump(beat * 20, 3), live = smooth(t / 10) * end;
        for (int k = 0; k < 4; k++) { for (int i = 0; i <= 20; i++) { float f = i / 20f, a = k * TAU / 4 + f * 3.6f + t * 0.05f, q = r * (1 - 0.85f * f); m.point(cos(a) * q, 0.1f, sin(a) * q, 0.3f * sin(PI * clamp(f * 0.85f + 0.1f)), alpha(k % 2 == 0 ? MANA : DEEP, 0.85f * live)); } m.ribbon(RIBBON, false, 2, -t * 0.06f); }
        ring(m, 0, 0.08f, 0, r, 0.45f, MANA, live);
        for (int i = 0; i < 10; i++) {
            float a = i * TAU / 10 + 0.3f, d = r * (i % 2 == 0 ? 0.86f : 0.56f), x = cos(a) * d, z = sin(a) * d, s = 0.038f + 0.007f * (i % 2), g = back((t - i) / 10), sway = sin(t * 0.09f + i * 2) * 0.12f;
            root(m, x, 0, z, face(a) + sway, s, g, 0.05f, 0.27f + sway * 0.4f, 0.14f, t + i * 9, end);
            float bx = cos(a) * (d - s * 34), bz = sin(a) * (d - s * 34), by = s * 33 * g;                                  // the bulb at its hanging mouth
            bead(m, bx, by, bz, 0.34f * swell * smooth((t - i - 6) / 6), MANA, end);
            for (int k = 0; k < 3; k++) { float f = frac(t / 16 + k / 3f + i * 0.13f); bead(m, mix(bx, 0, f * f), by * (1 - f) * (1 - f * 0.3f) + 0.3f, mix(bz, 0, f * f), 0.12f, k == 0 ? PALE : SAP, live * sin(PI * f)); }
        }
        if (beat < 0.7f && t > 8) ring(m, 0, 0.15f, 0, r * (1 - beat / 0.7f) + 0.2f, 0.9f, SAP, end * 0.85f * sin(PI * beat / 0.7f));
        motes(m, 0, 0, 0, r, 2.5f, 24, t, 0.1f, MANA, live);
    }
    /** World Tree Awakening: the world tree itself comes down to hang over the place; its colossal roots pour out of it to the rim and each second lift and strike the earth together. */
    private void awakening(MagicMesh m, float t, float dur, float r, float end) {
        float g = ease(t / 22), beat = frac(t / 20), slam = t > 15 ? bump(beat * 20, 2.5f) : 0;
        crack(m, 0, 0, r * 0.9f, end);
        float open = back((t - 12) / 18), sky = 4.6f + 5 * (1 - ease(t / 26)) + 0.2f * sin(t * 0.07f);                            // the tree itself, hanging in the sky over the place
        for (int i = 0; i < 7; i++) {
            float a = i * TAU / 7 + 0.2f, ca = cos(a), sa = sin(a), q = r * (0.8f + 0.12f * (i % 2)), down = ease((t - i % 4 * 2) / 20), lift = t > 15 ? (1 - slam) * (0.6f + 0.5f * sin(t * 0.09f + i * 1.7f)) : 0.8f;
            if (down < 0.03f || end < 0.05f) continue;
            for (int k = 0; k < 14; k++) { float f = k / 13f * down, w = 0.5f + (q - 0.5f) * sin(f * PI / 2), bend = 0.22f * sin(f * 9 + i * 2 + t * 0.05f) * f;
                X[k] = ca * w - sa * bend * 3; Y[k] = (sky + 0.8f) * (1 - f * f) + lift * f * f * f * f + 0.15f; Z[k] = sa * w + ca * bend * 3; W[k] = (0.62f - 0.42f * f) * end; }
            stem(m, 14, 6, DEADWOOD, LIVEWOOD, SAP, 0.3f + 0.6f * slam, t + i * 5);
            if (down > 0.97f) { crack(m, ca * q, sa * q, 1.4f + slam, end); m.halo(ca * q, 0.3f, sa * q, 0.2f, 1.6f * slam, alpha(GOLD, 0.8f * slam * end)); }
        }
        trunk(m, 0, sky, 0, 0.3f, 0.088f * smooth(t / 8), 1, 0, end);
        block(m, CROWN, 0, sky + 6.2f, 0, 0.27f * open, t * 0.004f, 0, end);
        for (int i = 0; i < 2; i++) { float a = i * PI + 0.9f; block(m, CROWN, cos(a) * r * 0.55f, sky + 4.6f, sin(a) * r * 0.55f, 0.15f * open, a, 0, end); }
        for (int i = 0; i < 4; i++) { float a = i * PI / 2 + 0.4f; PaintFigure.rest(); for (int j = 0; j < 5; j++) PaintFigure.bend(j, -0.28f + 0.06f * sin(t * 0.11f + i + j), 0, 0.08f * sin(t * 0.13f + j * 2 + i)); ROOT.draw(m, 0, sky + 0.6f, 0, 0.058f * open, a, PI - 0.5f, -99, 99, 0.1f, tone(end)); }      // its roots, hanging and stirring
        float lit = smooth((t - 18) / 10) * end;
        for (int i = 0; i < 5; i++) { float a = i * 2.4f + 0.3f, d = r * (0.3f + 0.5f * rnd(i, 5)); m.streak(SOFT, false, cos(a) * d, 9, sin(a) * d, 0, -8.9f, 0, 0.35f + 0.3f * rnd(i, 6) + 0.25f * slam, alpha(i % 2 == 0 ? PALE : GOLD, 0.2f * lit), alpha(SAP, 0.6f * lit)); ring(m, cos(a) * d, 0.1f, sin(a) * d, 1.1f + 0.3f * sin(t * 0.3f + i), 0.3f, GOLD, lit); }
        for (int k = 0; k < 2; k++) { float w = frac(t / 20 - k * 0.14f); if (t > 18 && w < 0.7f) ring(m, 0, 0.15f + 0.1f * k, 0, r * ease(w / 0.7f), 1.5f - k * 0.7f, k == 0 ? SAP : GOLD, end * (1 - w / 0.7f)); }
        sigilGround(m, r * 0.72f * g, t, end);
        leaves(m, 0, 0.3f, 0, r, 9, 44, t, 0.012f, 0.34f, lit);
        motes(m, 0, 0, 0, r, 7, 28, t, 0.18f, SAP, end * g);
    }
    private static void sigilGround(MagicMesh m, float half, float t, float left) { m.sign(SIGIL_NATURE, false, 0, 0.09f, 0, 0, 1, 0, half, t * 0.012f, alpha(SAP, 0.8f * left)); }

    // ------------------------------------------------------------------ bursts
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        float e = clamp(t / dur), end = 1 - smooth((e - 0.7f) / 0.3f);
        switch (spell) {
            case 6: splinter(m, t, e, end, p); return true;
            case 8: bloom(m, t, e, end, p); return true;
            case 10: burr(m, t, e, end, p); return true;
            default: return false;
        }
    }
    /** The blade bites: splinters of pale wood and a spray of sap and leaves. */
    private void splinter(MagicMesh m, float t, float e, float end, float p) {
        float o = ease(e * 2);
        for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = i * 2.4f, u = 0.2f + 0.7f * rnd(i, 1), d = 2.8f * p * o * (0.5f + 0.5f * rnd(i, 2)); thorn(m, cos(a) * d, u * d - 1.5f * e * e, sin(a) * d, cos(a), u, sin(a), 0.2f * p * end); }
        for (int k = -1; k <= 1; k += 2) m.streak(SOFT, false, -0.2f, -1.2f * p, -1.6f * k * p * o, 0.4f, 3.6f * p * o, 3.2f * k * p * o, 0.28f * p, alpha(PALE, 1 - smooth(e * 1.6f)), alpha(SAP, 0));     // the two edges of the cut, crossed
        m.wave(0, -0.9f, 0, 0, 1, 0, 3 * p, e * 1.4f, SAP); m.halo(0, 0, 0, 0.5f * p, 2.0f * p * o, alpha(GOLD, 0.8f * (1 - e)));
        sparks(m, 0, 0, 0, 3.0f * p, e * 1.2f, 18, 5, PALE, SAP);
        leaves(m, 0, -0.9f, 0, 2.2f * p, 2.8f * p, 18, t, 0.04f, 0.26f * p, end);
    }
    private static void thorn(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float half) { if (half > 0.01f) FlowParts.thorn(m, x, y, z, dx * half * 6, dy * half * 6, dz * half * 6, half, BARKD, BARK); }
    /** The lance takes root where it strikes: ash leaves fan out in every direction from a bright sapling heart, sap rings the ground. */
    private void bloom(MagicMesh m, float t, float e, float end, float p) {
        float o = back(t / 7);
        for (int i = 0, n = m.some(8, 6); i < n; i++) { float a = i * TAU / n + 0.2f; PaintFigure.rest(); PaintFigure.bend(1, -0.5f * o, 0, 0); FROND.draw(m, 0, -0.3f * p, 0, 0.08f * p * o, (float) Math.atan2(cos(a), sin(a)), 0.95f - 0.45f * (i % 2), -99, 99, 0.1f, tone(end)); }
        root(m, 0, -p, 0, 0, 0.072f * p, o, 0, 0, 0.05f, t, end);
        bead(m, 0, 0.3f, 0, 0.5f * p * o * (1 - 0.5f * e), BUD, end);
        m.wave(0, -0.9f, 0, 0, 1, 0, 2.8f * p, e * 1.6f, SAP); m.halo(0, 0.2f, 0, 0.5f, 2.4f * p * ease(e * 2), alpha(GOLD, 0.8f * (1 - e)));
        sparks(m, 0, 0.2f, 0, 2.8f * p, e * 1.3f, 16, 7, PALE, SAP);
        leaves(m, 0, -0.9f, 0, 2.0f * p, 3.0f * p, 14, t, 0.035f, 0.26f, end);
    }
    /** A thorn strikes home: a burr of barbs bursts out, a sprig of mistletoe clings where it hit. */
    private void burr(MagicMesh m, float t, float e, float end, float p) {
        float o = back(t / 5);
        for (int i = 0, n = m.some(9, 6); i < n; i++) { float ux = way(i, n, 0), uy = way(i, n, 1), uz = way(i, n, 2), d = 0.45f * p + 1.6f * p * ease(e * 2); thorn(m, ux * d, uy * d, uz * d, ux, uy, uz, 0.3f * p * o * end); }
        m.streak(SOFT, false, 0, 0.2f, 0, 0, 2.8f * p * o, 0, 0.3f * p, alpha(PALE, 0.85f * (1 - e)), alpha(SAP, 0)); m.halo(0, 0, 0, 0.3f * p, 1.7f * p * o, alpha(SAP, 0.85f * (1 - e)));
        block(m, MISTLE, 0, 0.1f, 0, 0.12f * p * o, t * 0.05f, 0, end);
        m.wave(0, 0, 0, 0, 1, 0, 1.8f * p, e * 1.5f, SAP);
        for (int i = 0; i < 6; i++) bead(m, way(i, 6, 0) * 2 * p * e, way(i, 6, 1) * p * e + 1.2f * e - 2 * e * e, way(i, 6, 2) * 2 * p * e, 0.11f, 0xFFF4FFE8, end);
        leaves(m, 0, -0.9f, 0, 1.3f * p, 2.0f * p, 8, t, 0.04f, 0.2f, end);
    }
}
