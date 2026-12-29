package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.SpellLooks;
import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

/** Pages whose drawing was too small, hidden or in the way for the one who casts them, as seen in the game: the finished drawing is made larger at the hit or moved out of their eyes. No face more, no allocation, render thread only. */
final class InView {
    private InView() {}

    /** Drawn faces {@code from} and on belong to this page. */
    static void fit(MagicMesh m, int from, String art, String page, int part, float t, float dur, float len) {
        boolean cast = part == SpellLooks.CAST, burst = part == SpellLooks.BURST;
        switch (page) {
            case "glass_strike" -> larger(m, from, len, cast ? 1.8f : 1.25f, cast);
            case "shard_volley" -> larger(m, from, len, cast ? 2.4f : 2.8f, cast);
            case "iron_strike" -> larger(m, from, len, cast ? 1.6f : 2.2f, cast);
            case "iron_sword_rain" -> { if (cast || burst) larger(m, from, len, 1.7f, cast); }
            case "silver_needles", "silver_wing_barrage" -> larger(m, from, len, cast ? 2.4f : 2.5f, cast);
            case "toxic_quicksilver" -> larger(m, from, len, cast ? 1.8f : 2.4f, cast);
            case "steel_shot", "steel_needle" -> larger(m, from, len, 2.2f, cast);
            case "twinkle_dart" -> { if (cast) larger(m, from, len, 1.7f, true); }
            case "star_seed", "black_star", "avidya_slash" -> larger(m, from, len, 1.4f, cast);
            case "langris_archangel_crash", "holy_water_assassination_bullet" -> { if (cast) larger(m, from, len, 1.7f, true); }
            case "cutting_breeze" -> larger(m, from, len, 1.4f, cast);
            case "thread_needle" -> larger(m, from, len, 1.9f, cast);
            case "restraining_steel" -> larger(m, from, 0, 1.5f, cast);
            case "demon_ice_body" -> { if (own(m)) { wider(m, from, 1.9f); steeper(m, from, -0.97f, 1.9f); OwnEye.calm(m, t, dur); } }
            case "thread_cocoon" -> { if (own(m)) denser(m, from, 2); }
            case "sound_boom" -> { if (cast) OwnEye.ahead(m, from, len, 2); }
            case "spirits_hushed_dance" -> { if (own(m)) steeper(m, from, 0.3f, 1.8f); }
            case "ultimate_glass", "ultimate_iron" -> { if (own(m)) steeper(m, from, 2, 0.55f); }
            case "ultimate_blood" -> { if (own(m)) steeper(m, from, 0, 0.6f); }
            case "dracaena_formation" -> slim(m, from);
            case "ultimate_ash" -> { if (own(m) && t < 66) open(m, from, 7); }
            case "body_strike" -> larger(m, from, len, cast ? 1.8f : 2.4f, cast);
            case "body_compression", "tendon_sever", "curse_warding_strike", "spell_severing_curse" -> larger(m, from, len, cast ? 2.4f : 2.2f, cast);
            case "bullet_fist", "needle_flick" -> larger(m, from, len, 2, cast);
            case "exploding_life" -> { if (cast || burst) larger(m, from, len, 1.8f, cast); }
            case "corpse_puppet_strings" -> { if (cast) larger(m, from, len, 1.7f, true); }
            case "corpse_swap" -> { if (own(m)) wider(m, from, 2.6f); else larger(m, from, 0, 1.7f, false); }
            case "leg_spring", "barrier_stairs", "blossom_spring", "spike_vault" -> ride(m, from, part);
            case "barrier_step", "mud_slide", "blink_switch" -> { if (cast) OwnEye.ahead(m, from, len, 2.4f); }
            case "rail_dash" -> { if (cast) OwnEye.ahead(m, from, len, 3.4f); }
            case "created_steed" -> { if (cast) OwnEye.ahead(m, from, len, 3); }
            case "rune_step" -> { if (OwnEye.arrived(m, len)) { denser(m, from, 3); steeper(m, from, -1.4f, 2.5f); } }
            case "quickening_curse", "corpse_reanimate", "blossom_blessing" -> { if (own(m)) around(m, from, 1.6f, 1.6f); }
            case "feather_mantle" -> { if (own(m)) larger(m, from, 0, 1.9f, false); }
            case "gel_skin", "soul_abductor", "true_soul_corpse" -> { if (own(m)) { around(m, from, 1.3f, 1.6f); denser(m, from, 1.8f); } }
            case "switching_place_swap" -> { if (!own(m) && m.eye(0) > 2 && m.eye(0) < 26 && Math.abs(m.eye(2)) < 0.9f) move(m, from, m.eye(0) + 3, 0, 0); }
            case "barrier_lattice", "switching_tangle_field" -> steeper(m, from, 0.1f, away(m));
            case "attribute_domain" -> { if (art.equals("permeation")) steeper(m, from, 0.1f, away(m)); }
            case "attribute_field" -> { switch (art) { case "soul_corpse", "switching", "air", "permeation" -> steeper(m, from, 0.1f, away(m)); default -> { } } }
            case "attribute_guard" -> { switch (art) { case "mud", "smoke" -> { if (own(m)) around(m, from, 1.4f, 1.6f); } default -> { } } }
            case "attribute_cut" -> { if (art.equals("scale")) larger(m, from, len, 1.6f, cast); }
            case "magic_slip" -> larger(m, from, 0, 1.4f, cast);
            default -> { }
        }
    }

    private static boolean own(MagicMesh m) { return Math.abs(m.eye(0)) < 0.9f && Math.abs(m.eye(2)) < 0.9f; }

    /** What is round the hit at x (a burst: 0) grows by k; from two blocks away on it goes back to its own size. Back toward the caster it grows less, and nothing goes under the ground. */
    private static void larger(MagicMesh m, int from, float x, float k, boolean cast) {
        if (!cast) x = 0;
        float g = cast ? -1.15f : -0.97f;
        for (int i = from * 12, n = m.quads() * 12; i < n; i += 3) {
            float a = m.pos[i] - x, b = m.pos[i + 1], c = m.pos[i + 2], d = (float) Math.sqrt(a * a + b * b + c * c);
            float s = 1 + (k - 1) * (1 - MagicMesh.smooth(MagicMesh.clamp((d - 2) / 4)));
            m.pos[i] = x + a * (cast && a < 0 ? 1 + (s - 1) * 0.3f : s); m.pos[i + 1] = b < 0 ? Math.max(b * s, Math.min(b, g)) : b * s; m.pos[i + 2] = c * s;
        }
    }
    /** What stands higher than y stands k times as far above it. */
    private static void steeper(MagicMesh m, int from, float y, float k) { for (int i = from * 12 + 1, n = m.quads() * 12; i < n; i += 3) if (m.pos[i] > y) m.pos[i] = y + (m.pos[i] - y) * k; }
    /** Pushes everything {@code by} blocks away from the middle. */
    private static void wider(MagicMesh m, int from, float by) { for (int i = from * 12, n = m.quads() * 12; i < n; i += 3) { float x = m.pos[i], z = m.pos[i + 2], d = (float) Math.sqrt(x * x + z * z); if (d > 0.05f) { m.pos[i] = x * (d + by) / d; m.pos[i + 2] = z * (d + by) / d; } } }
    /** Draws a tree in, trunk and roots, until its roots end before the feet of the one who looks. */
    private static void slim(MagicMesh m, int from) {
        float reach = 0.1f, e = (float) Math.sqrt(m.eye(0) * m.eye(0) + m.eye(2) * m.eye(2)); int n = m.quads() * 12;
        for (int i = from * 12; i < n; i += 3) if (m.pos[i + 1] < 1.5f) reach = Math.max(reach, m.pos[i] * m.pos[i] + m.pos[i + 2] * m.pos[i + 2]);
        float k = Math.max(0.35f, (e - 2.8f) / (float) Math.sqrt(reach)); if (k < 1) for (int i = from * 12; i < n; i += 3) { m.pos[i] *= k; m.pos[i + 2] *= k; }
    }
    /** Leaves out the firm faces over the ground that stand closer to the eye than {@code gap}. */
    private static void open(MagicMesh m, int from, float gap) {
        for (int q = from, n = m.quads(); q < n; q++) {
            if (!MagicMesh.firm(m.tex[q])) continue; int i = q * 12; float x = 0, y = 0, z = 0; for (int k = 0; k < 12; k += 3) { x += m.pos[i + k] / 4; y += m.pos[i + k + 1] / 4; z += m.pos[i + k + 2] / 4; }
            x -= m.eye(0); z -= m.eye(2); if (y > 0.4f && x * x + z * z < gap * gap) for (int k = 3; k < 12; k++) m.pos[i + k] = m.pos[i + k % 3];
        }
    }
    /** Twice as high from far away, its own height for who stands in it. */
    private static float away(MagicMesh m) { return 1 + 1.2f * MagicMesh.smooth(MagicMesh.clamp((m.eye(0) * m.eye(0) + m.eye(2) * m.eye(2) - 80) / 120)); }
    /** What lies round the own feet, far enough out and high enough to be seen from above it. */
    private static void around(MagicMesh m, int from, float by, float k) { wider(m, from, by); steeper(m, from, -0.97f, k); }
    private static void denser(MagicMesh m, int from, float k) { for (int i = from * 4, n = m.quads() * 4; i < n; i++) m.col[i] = m.col[i] & 0xFFFFFF | Math.min(255, (int) ((m.col[i] >>> 24) * k)) << 24; }
    private static void move(MagicMesh m, int from, float x, float y, float z) { for (int i = from * 12, n = m.quads() * 12; i < n; i += 3) { m.pos[i] += x; m.pos[i + 1] += y; m.pos[i + 2] += z; } }
    /** A leap: the drawing goes up with who flies out of it, round their feet. */
    private static void ride(MagicMesh m, int from, int part) {
        float x = m.eye(0), y = m.eye(1) - (part == SpellLooks.ZONE ? 1.62f : part == SpellLooks.BURST ? 0.62f : 0.12f), z = m.eye(2);
        if (Math.abs(z) > 0.9f || x < -0.9f || x > 14 || y > 16 || y < 0.3f && Math.abs(x) > 0.9f) return;
        wider(m, from, 1.2f); if (y > 0) move(m, from, x, y, z);
    }
}
