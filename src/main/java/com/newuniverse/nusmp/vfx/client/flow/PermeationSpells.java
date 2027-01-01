package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.Veil.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Permeation Magic: a body turns to mist and passes through what is solid. See-through people and hands of cold mist, indigo in the shade and cyan in the light; whatever they pass gives way like water. */
final class PermeationSpells extends MagicArt {
    private static final String[] PAGES = {"attribute_bolt", "attribute_cut", "attribute_field", "attribute_domain", "attribute_guard", "phase_step", "phase_through", "permeating_strike", "ghost_zone", "magic_slip", "seeping_touch", "vanish_from_sight", "unseen_creation", "seepage_trap", "permeation_hollow_beam", "ultimate_permeation"};
    private static final int BOLT = 0, CUT = 1, FIELD = 2, DOMAIN = 3, GUARD = 4, STEP = 5, THROUGH = 6, STRIKE = 7, GHOST = 8, SLIP = 9, TOUCH = 10, VANISH = 11, UNSEEN = 12, TRAP = 13, BEAM = 14, ULTIMATE = 15;
    private static final int DEEP = 0xFF1C2478, SEA = 0xFF2C6FD0, CYAN = 0xFF35C8EE, PALE = 0xFFD2FAFF, VIOLET = 0xFF7A56E8, HAZE = 0xFF9CCBE8, NIGHT = 0xFF0C1040;
    private static final float HY = -0.34f, HZ = 0.36f;
    @Override String[] pages() { return PAGES; }
    @Override boolean turns(int spell) { return spell == GUARD || spell == VANISH || spell == STEP; }
    @Override float blow(int spell, float dur) { return spell == ULTIMATE && dur > 180 ? 130 : -1; }

    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        n = 0; switch (spell) { case BOLT -> bolt(m, t, dur, len); case CUT -> cut(m, t, dur, len); case STRIKE -> strike(m, t, dur, len); case TOUCH -> touch(m, t, dur, len); case UNSEEN -> soldier(m, t, dur, len); case TRAP -> trap(m, t, dur, len); case BEAM -> beam(m, t, dur, len); default -> { return false; } } return true;
    }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        n = 0; switch (spell) { case FIELD -> field(m, t, dur, r); case DOMAIN -> domain(m, t, dur, r); case GUARD -> { guard(m, t, dur); OwnEye.calm(m, t, dur); } case STEP -> { step(m, t, dur); OwnEye.calm(m, t, dur); } case GHOST -> ghosts(m, t, dur, r); case VANISH -> vanish(m, t, dur); case ULTIMATE -> all(m, t, dur, r); default -> { return false; } } return true;
    }
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        n = 0; switch (spell) { case BOLT -> knockedOut(m, t, dur, p, false); case STRIKE -> knockedOut(m, t, dur, p, true); case STEP -> through(m, t, dur, p); case THROUGH -> { wall(m, t, dur, p, Math.abs(m.eye(0)) < 0.9f && Math.abs(m.eye(2)) < 0.9f ? 3.2f : 0); }      // who comes out sees the opening before them
            case SLIP -> slip(m, t, dur, p); case UNSEEN -> slashes(m, t, dur, p); default -> { return false; } } return true;
    }

    /** Mist rolling over the ground in a ring from r0 to r1. */
    private static void bank(MagicMesh m, float y, float r0, float r1, int many, float size, float k, float t, int seed) { for (int i = 0, c = m.some(many, many / 2); i < c; i++) { float a = TAU * (i + rnd(i, seed)) / c + t * 0.01f * (i % 2 * 2 - 1), d = mix(r0, r1, rnd(i, seed + 1)); mist(m, cos(a) * d, y + size * (0.35f + 0.25f * rnd(i, seed + 2)), sin(a) * d, size * (0.8f + 0.5f * rnd(i, seed + 3)), i % 3 == 0 ? CYAN : i % 3 == 1 ? HAZE : SEA, k, i, t); } }
    /** The ghost of a body: it comes out of the mist from its knees up. */
    private static void ghost(MagicMesh m, float x, float y, float z, float yaw, float size, float walk, float reach, float k, float rise) { if (k < 0.03f) return; body(DEEP, k > 0 ? 0xFF8FEFFF : CYAN, k, y + rise * size, y + (rise + 0.8f) * size); person(m, x, y, z, yaw, size, walk, reach); }

    /** Bolt: a hand of mist flies ahead, its fingers open, dragging its long sleeve behind it. */
    private static void bolt(MagicMesh m, float t, float dur, float len) {
        float f = clamp((t + 0.6f) / Math.max(4, dur * 0.7f)), out = smooth((t - dur * 0.72f) / (dur * 0.28f)), x = mix(1.0f, len, f), y = mix(HY, 0, clamp(f * 3)), z = mix(HZ, 0, clamp(f * 3)), k = 1 - out;
        for (int s = 0; s < 3; s++) { for (int i = 0; i <= 14; i++) { float q = i / 14f, X = mix(Math.max(0.8f, x - 5), x - 0.2f, q), w = clamp(X / len * 3), a = X * 1.5f + s * TAU / 3 - t * 0.5f, r = 0.34f * (1 - 0.7f * q); to(X, mix(HY, 0, w) + cos(a) * r, mix(HZ, 0, w) + sin(a) * r, (0.10f + 0.20f * q) * (s == 0 ? 1.5f : 0.9f)); } flow(m, DEEP, s == 1 ? VIOLET : CYAN, PALE, 0, 0.85f * k, -t * 0.12f); }
        for (int i = 1; i < 7; i++) { float b = x - 0.75f * i; if (b > 1.6f) mist(m, b, y + 0.25f * sin(i * 2.3f), z + 0.25f * cos(i * 1.9f), 0.30f + 0.06f * i, i % 2 == 0 ? HAZE : SEA, 0.55f * k, i, t); }
        body(DEEP, 0xFFA6F4FF, 0.92f * k, -99, -98); hand(m, x, y, z, 1, 0, 0, 1.5f, 0.12f + 0.1f * sin(t), 0.7f); glow(m, x + 0.4f, y, z, 0.75f, CYAN, 0.55f * k);
    }
    /** The hit goes through: the ghost of the body is driven out of its back and comes apart; with the strike the whole arm comes out behind. */
    private static void knockedOut(MagicMesh m, float t, float dur, float p, boolean arm) {
        float s = Math.max(0.8f, Math.min(1.6f, p)), q = clamp((t + 0.8f) / dur), go = ease(q * 1.3f), k = 1 - smooth((q - 0.45f) / 0.55f);
        ghost(m, 0.35f + 1.9f * s * go, -0.95f + 0.25f * go, 0, PI, 1.05f + 0.12f * go, 0.5f, 0.5f + 0.3f * sin(t * 0.4f), 0.85f * k, 0.9f * q); if (!arm) ghost(m, 0.2f + 0.9f * s * go, -0.95f + 0.1f * go, 0, PI, 1.03f, 0.3f, 0.3f, 0.45f * k, 0.6f * q);
        if (arm) { body(DEEP, 0xFFA6F4FF, 0.95f * k, -99, -98); hand(m, mix(-0.8f, 1.5f * s, ease(q * 3)), 0.25f, 0, 1, 0, 0, 1.75f * s, smooth((q - 0.25f) * 5) * 0.8f, 1.5f * s); }
        for (int i = 0, c = m.some(16, 8); i < c; i++) { float a = TAU * rnd(i, 3), d = (0.25f + 0.5f * rnd(i, 4)) * s, g = ease(q * (1.1f + rnd(i, 5))); mist(m, 0.2f + g * s * (1.0f + 2.4f * rnd(i, 6)), 0.15f + sin(a) * d * (0.5f + g), cos(a) * d * (0.5f + g), (0.28f + 0.42f * g) * s, i % 3 == 0 ? CYAN : i % 3 == 1 ? HAZE : VIOLET, 0.75f * k, i, t); }
        for (int i = 0; i < 2; i++) { float o = clamp((t - i * 2.5f) / 11); ripple(m, -0.25f, 0.2f, 0, 1, 0, 0, (0.25f + 1.3f * ease(o)) * s, 0.16f * s, i == 0 ? PALE : CYAN, t < i * 2.5f ? 0 : 0.8f * (1 - o)); }
        sparks(m, 0.1f, 0.2f, 0, 1, 0, 0, t + 0.8f, 11, 14, 1.3f * s, 0.06f, PALE, CYAN, 11); glow(m, 0, 0.2f, 0, 1.2f * s, CYAN, 1 - clamp(t / 5));
    }
    /** Manifestation: a wide scythe of mist sweeps on, and two late copies of it follow. */
    private static void cut(MagicMesh m, float t, float dur, float len) {
        float f = clamp((t + 0.5f) / (dur * 0.62f)), k = 1 - smooth((t - dur * 0.55f) / (dur * 0.45f)), grow = 0.55f + 0.45f * ease(t / 3);
        for (int c = 0; c < 3; c++) { float b = f - 0.13f * c; if (b <= 0) continue; float x = mix(1.6f, len, b), H = (1.5f + 0.9f * b) * grow * (1 - 0.12f * c); for (int i = 0; i <= 18; i++) { float o = i / 9f - 1; to(x + 0.2f - 1.15f * o * o * H * 0.7f, -0.15f + 0.42f * o * H + 0.05f * sin(i * 1.7f + t), o * H, (c == 0 ? 0.34f : 0.24f) * (1 - o * o) + 0.02f); } flow(m, DEEP, c == 1 ? VIOLET : CYAN, PALE, (c == 0 ? 1 : 0.5f) * k, (c == 0 ? 1 : 0.5f) * k, t * 0.1f); }
        for (int i = 0, c = m.some(14, 7); i < c; i++) { float o = rnd(i, 1) * 2 - 1, x = mix(1.6f, len, f) - 0.7f - 1.8f * rnd(i, 2); if (x > 1.4f) mist(m, x, -0.15f + 0.42f * o * 1.7f, o * 1.9f, 0.32f + 0.3f * f, i % 2 == 0 ? HAZE : SEA, 0.6f * k, i, t); }
    }
    /** Field: the ground turns to deep water of mist; hands reach out of it, grope about and sink. */
    private static void field(MagicMesh m, float t, float dur, float r) {
        float out = 1 - smooth((t - dur + 12) / 12), in = ease((t + 1) / 9), R = r * in; pool(m, 0, 0, 0, R, DEEP, CYAN, 0.85f * out, t, 1); bank(m, 0, 0.55f * R, 1.02f * R, 22, 0.42f, 0.55f * out, t, 5);
        for (int i = 0, c = m.some(9, 5); i < c; i++) { float a = i * 2.4f + 0.5f, d = r * (0.42f + 0.45f * rnd(i, 7)), life = 24 + 8 * rnd(i, 8), q = frac((t + i * 7.3f) / life), up = smooth(q * 4) * (1 - smooth((q - 0.72f) / 0.28f)) * in * out; if (up < 0.04f) continue; float x = cos(a) * d, z = sin(a) * d, L = 1.15f * up, w = 0.28f * sin(t * 0.16f + i * 2); body(DEEP, 0xFF9BF0FF, 0.9f * Math.min(1, up * 2), 0, 0.45f); hand(m, x + w * 0.4f, L, z, w, 1, 0.22f * cos(t * 0.13f + i), 1.15f, 0.15f + 0.55f * smooth(sin(t * 0.25f + i) * 0.5f + 0.5f), L); ripple(m, x, 0.06f, z, 0, 1, 0, 0.25f + 0.35f * frac(t / 12f + i * 0.3f), 0.09f, PALE, 0.7f * (1 - frac(t / 12f + i * 0.3f)) * out); }
    }
    /** Domain: mist bursts out on all sides and ghosts run with it, straight through everything. */
    private static void domain(MagicMesh m, float t, float dur, float r) {
        float q = clamp((t + 1) / (dur * 0.95f)), go = ease(q * 1.2f), k = 1 - smooth((q - 0.6f) / 0.4f), R = r * go; swell(m, 0, 0, 0, R, 0.9f, 0.55f + 0.5f * (1 - q), SEA, PALE, 0.8f * k, 3); bank(m, 0, R * 0.6f, R, 26, 0.55f + 0.35f * q, 0.65f * k, t, 9); pool(m, 0, 0, 0, R * 0.85f, DEEP, SEA, 0.5f * k, t, 4);
        for (int i = 0, c = m.some(8, 5); i < c; i++) { float a = TAU * (i + 0.5f) / c, d = R * (0.80f + 0.12f * rnd(i, 2)); ghost(m, cos(a) * d, 0, sin(a) * d, a, 1.05f, t * 0.55f + i, 0.85f, 0.85f * k * smooth(t / 3), 0.25f); }
    }
    /** Guard: the body stands a little beside itself, in three late copies that never quite meet; blows find only mist. */
    private static void guard(MagicMesh m, float t, float dur) {
        float k = smooth((t + 1) / 6) * (1 - smooth((t - dur + 12) / 12)); boolean in = own(m); bank(m, 0, 0.7f, 1.3f, 9, 0.32f, 0.45f * k, t, 2);
        if (in) { edges(m, 1.55f, t, DEEP, CYAN, DEEP, VIOLET, PALE, 0.75f * k, 3); return; }
        for (int i = 0; i < 3; i++) { float a = t * 0.045f + TAU * i / 3, d = 0.34f + 0.12f * sin(t * 0.13f + i * 2), blink = 0.62f + 0.38f * sin(t * 0.21f + i * 2.1f); body(i == 1 ? 0xFF3A2A98 : DEEP, i == 1 ? 0xFFC0A8FF : 0xFF8FEFFF, 0.50f * k * blink, 0.1f, 0.9f); person(m, cos(a) * d, 0, sin(a) * d, 0, 1.06f, 0, 0); }
        for (int s = 0; s < 2; s++) { for (int i = 0; i <= 14; i++) { float f = i / 14f, a = t * 0.09f + s * PI + f * 4.4f; to(cos(a) * (0.95f - 0.25f * f), 0.1f + 2.0f * f, sin(a) * (0.95f - 0.25f * f), 0.13f * sin(PI * clamp(0.05f + 0.9f * f))); } flow(m, DEEP, s == 0 ? CYAN : VIOLET, PALE, 0.7f * k, 0.5f * k, -t * 0.06f); }
    }
    /** Phase Step: the body has become mist; its outline is left standing behind it step by step, and mist streams past. */
    private static void step(MagicMesh m, float t, float dur) {
        float k = 1 - smooth((t - dur + 14) / 14), in = smooth((t + 1) / 4); boolean own = own(m); bank(m, 0, 0.6f, 1.7f, 12, 0.40f, 0.5f * k * in, t, 4);
        if (own) { haze(m, 1.5f, t, SEA, HAZE, 0.8f * k * in, 5); float q = clamp(t / 16); ghost(m, 2.6f + 3.2f * ease(q), 0, 0.5f, 0, 1, t * 0.5f, 0, 0.75f * (1 - q), 0.2f + 0.9f * q); }
        else for (int i = 0; i < 4; i++) { float b = frac(t / 14f + i / 4f); ghost(m, -0.15f - 1.9f * b, 0, 0.12f * sin(i * 2.1f + t * 0.1f), 0, 1.03f + 0.08f * b, 0.6f * (i % 2 * 2 - 1), 0, 0.8f * (1 - b) * k * in, 0.2f + 1.0f * b); }
        for (int i = 0, c = m.some(12, 6); i < c; i++) { float q = frac(t / 11f + rnd(i, 1)), a = rnd(i, 2) * 2 - 1, z = (a < 0 ? -1 : 1) * (0.75f + 0.7f * Math.abs(a)); spark(m, 3.6f - 6 * q, 0.3f + 1.7f * rnd(i, 3), z, -1.1f, 0.05f, 0, 0.05f, i % 2 == 0 ? PALE : CYAN, 0.75f * k * in * sin(PI * q)); }
    }
    /** A blow goes straight through the misty body: it opens like smoke round it and closes again. */
    private static void through(MagicMesh m, float t, float dur, float p) {
        float q = clamp((t + 0.7f) / dur), k = 1 - smooth((q - 0.4f) / 0.6f), o = sin(PI * clamp(q * 1.4f)) * 0.30f; for (int s = -1; s < 2; s += 2) ghost(m, 0.12f * s, -0.95f, s * o, 0, 1.05f, 0, 0, 0.75f * k, 0.1f); if (own(m)) for (int i = 0; i < 8; i++) { float g = clamp(q * 1.6f - 0.08f * i); spark(m, 4.5f - 7 * g, -0.4f + 0.3f * i % 1.7f, (i % 2 * 2 - 1) * (1.5f + 0.12f * i), -1.6f, 0, 0, 0.09f, i % 3 == 0 ? VIOLET : CYAN, k); }
        for (int l = 0; l < 3; l++) { for (int i = 0; i <= 10; i++) { float f = i / 10f; to(mix(-2.6f, 2.8f, f * ease(q * 2)), 0.15f + 0.25f * (l - 1) * (1 - 0.6f * sin(PI * f)), 0.18f * sin(f * 6 + l * 2 + t * 0.4f), 0.13f * sin(PI * clamp(0.05f + 0.9f * f))); } flow(m, DEEP, l == 1 ? CYAN : VIOLET, PALE, 0.2f * k, k, -t * 0.1f); }
        for (int s = -1; s < 2; s += 2) ripple(m, 0.3f * s, 0.15f, 0, 1, 0, 0, 0.2f + 0.9f * ease(q), 0.14f, PALE, 0.8f * k); for (int i = 0; i < 9; i++) mist(m, (rnd(i, 1) - 0.3f) * 2.2f * ease(q), -0.4f + 1.3f * rnd(i, 2), (rnd(i, 3) - 0.5f) * 1.5f, 0.35f + 0.3f * q, i % 2 == 0 ? HAZE : CYAN, 0.6f * k, i, t);
    }
    /** Phase Through: what stands in the way turns to mist in the shape of a body, and a ghost walks out through it. */
    private static void wall(MagicMesh m, float t, float dur, float p, float x0) {
        float q = clamp((t + 1) / dur), open = ease(q * 3.2f), k = 1 - smooth((q - 0.62f) / 0.38f), H = 1.5f * open;
        for (int j = 0; j < 5; j++) for (int i = 0, c = 24; i <= c; i++) { float a = TAU * (i % c) / c, w = 1 + 0.09f * sin(a * 3 + t * 0.3f) + 0.06f * sin(a * 5 - t * 0.21f), d = (j == 0 ? 0.02f : j == 1 ? 0.55f : j == 2 ? 0.86f : j == 3 ? 1 : 1.28f) * w; float X = x0 + 0.10f * sin(d * 9 - t * 0.7f) * (j < 4 ? 1 : 0), Y = 0.15f + sin(a) * H * d * 0.86f, Z = cos(a) * 0.95f * open * d; m.node(X, Math.max(-0.93f, Y), Z, 0.5f, 0.5f, alpha(j < 2 ? NIGHT : j == 2 ? SEA : j == 3 ? PALE : CYAN, k * (j == 4 ? 0 : j < 2 ? 0.72f : j == 2 ? 0.70f : 0.85f) * near(m, X, Y, Z))); } m.net(SOFT, false, 25);
        ghost(m, x0 - 0.3f + 2.6f * q, -0.95f, 0, 0, 1.05f, t * 0.42f, 0, 0.9f * k, -0.2f + 0.7f * q); for (int i = 0; i < 2; i++) { float o = clamp((t - 2 - 4 * i) / 13); ripple(m, x0, 0.15f, 0, 1, 0, 0, 0.9f + 1.5f * ease(o), 0.20f, i == 0 ? CYAN : VIOLET, t < 2 + 4 * i ? 0 : 0.6f * (1 - o)); }
        for (int i = 0, c = m.some(16, 8); i < c; i++) { float a = TAU * (i + rnd(i, 1)) / c, g = 1 + 0.55f * q; mist(m, x0 + 0.15f * sin(i), 0.15f + sin(a) * 1.35f * open * g, cos(a) * 1.0f * open * g, 0.34f + 0.3f * q, i % 3 == 0 ? CYAN : i % 3 == 1 ? HAZE : VIOLET, 0.62f * k, i, t); }
    }
    /** Permeating Strike: the caster's arm leaves the arm of flesh behind and goes on, as long as the way. */
    private static void strike(MagicMesh m, float t, float dur, float len) {
        float q = clamp((t + 1) / (dur * 0.5f)), k = 1 - smooth((t - dur * 0.6f) / (dur * 0.4f)), x = mix(0.9f, Math.max(2, len) - 0.4f, ease(q)), y = mix(HY, 0.1f, q), z = mix(HZ, 0, q);
        body(DEEP, 0xFFA6F4FF, 0.95f * k, -99, -98); hand(m, x, y, z, 1, 0.06f, -0.05f, 1.7f, 0.95f, Math.max(0.3f, x - 1.4f));
        for (int s = 0; s < 3; s++) { for (int i = 0; i <= 12; i++) { float f = i / 12f, X = mix(0.8f, x + 0.5f, f), a = f * 5 + s * TAU / 3 + t * 0.6f, r = 0.32f + 0.35f * (1 - f); to(X, mix(HY, 0.1f, f) + cos(a) * r, mix(HZ, 0, f) + sin(a) * r, 0.14f * sin(PI * clamp(0.05f + 0.9f * f))); } flow(m, DEEP, s == 1 ? VIOLET : CYAN, PALE, 0.2f * k, 0.9f * k, -t * 0.12f); }
        for (int i = 0; i < 2; i++) { float o = clamp((t - i * 2) / 9); ripple(m, 1.9f + 0.4f * i, mix(HY, 0, 0.4f), HZ * 0.5f, 1, 0, 0, 0.3f + 1.2f * ease(o), 0.14f, PALE, t < i * 2 ? 0 : 0.65f * (1 - o)); }
    }
    /** Ghost Zone: a sea of mist in which ghosts stand up to the waist and drift round. */
    private static void ghosts(MagicMesh m, float t, float dur, float r) {
        float k = smooth((t + 1) / 8) * (1 - smooth((t - dur + 14) / 14)), R = r * (0.4f + 0.6f * ease(t / 12)); pool(m, 0, 0, 0, R, DEEP, SEA, 0.65f * k, t, 7); bank(m, 0, 1.2f, R, 30, 0.55f, 0.55f * k, t, 13); 
        for (int i = 0, c = m.some(6, 4); i < c; i++) { float a = TAU * i / c + 0.35f + t * 0.012f, d = R * (0.72f + 0.14f * sin(t * 0.05f + i * 2)), b = 0.6f + 0.4f * sin(t * 0.09f + i * 1.9f); ghost(m, cos(a) * d, -0.25f + 0.18f * sin(t * 0.08f + i), sin(a) * d, a + PI / 2, 1.1f, 0, 0.35f + 0.2f * sin(t * 0.1f + i), 0.8f * k * b, 0.75f); }
        for (int i = 0, c = m.some(14, 7); i < c; i++) { float a = TAU * rnd(i, 21), d = R * (0.45f + 0.5f * rnd(i, 22)), q = frac(t / 34f + rnd(i, 23)); glow(m, cos(a) * d, 0.2f + 2.2f * q, sin(a) * d, 0.16f, i % 2 == 0 ? CYAN : VIOLET, 0.8f * k * sin(PI * q)); }
    }
    /** Magic Slip: the spells of others run into the misty body and out of it again behind, without finding it. */
    private static void slip(MagicMesh m, float t, float dur, float p) {
        float q = clamp((t + 1) / dur), k = 1 - smooth((q - 0.65f) / 0.35f); ghost(m, 0, -0.95f, 0, PI, 1.05f, 0, 0.55f, 0.7f * k * smooth(t / 3 + 0.3f), 0.1f);
        for (int l = 0; l < 5; l++) { float g = clamp((t + 1.5f - l * 2.2f) / 13); if (g <= 0) continue; float a = l * 2.5f, o = 1 - smooth((g - 0.75f) * 4); for (int i = 0; i <= 14; i++) { float f = clamp(g * 1.5f - 0.5f * (1 - i / 14f)), s = f * 7.0f - 3.5f, b = (float) Math.exp(-s * s * 0.9f), r = 0.25f + 0.12f * l - 0.10f * b; to(3.5f - f * 7.0f, 0.1f + cos(a + s * 0.9f) * r * 1.6f, sin(a + s * 0.9f) * r * 1.6f, (0.10f + 0.10f * i / 14f)); } flow(m, 0xFF4A1670, 0xFFE05AC8, 0xFFFFE6FA, 0, 0.95f * o * k, -t * 0.1f); if (g > 0.35f) { float w = clamp((g - 0.35f) * 2); ripple(m, 0.25f, 0.1f + cos(a) * 0.3f, sin(a) * 0.3f, 1, 0, 0, 0.12f + 0.7f * ease(w), 0.12f, PALE, 0.9f * (1 - w)); } }
        for (int i = 0; i < 12; i++) mist(m, (rnd(i, 1) - 0.5f) * 1.3f - 0.8f * q, -0.8f + 1.9f * rnd(i, 2), (rnd(i, 3) - 0.5f) * 1.7f, 0.36f + 0.25f * q, i % 2 == 0 ? HAZE : CYAN, 0.55f * k, i, t);
    }
    /** Seeping Touch: an arm of mist creeps out along a winding way, and its hand sinks into the foe. */
    private static void touch(MagicMesh m, float t, float dur, float len) {
        float q = ease((t + 1) / (dur * 0.5f)), k = 1 - smooth((t - dur * 0.72f) / (dur * 0.28f)), x = mix(0.9f, len - 0.5f, q), a = t * 0.12f;
        for (int s = 0; s < 4; s++) { for (int i = 0; i <= 18; i++) { float f = i / 18f, X = mix(0.8f, x, f), g = X * 1.0f - a, w = 0.45f * sin(PI * clamp(X / len)); to(X, mix(HY, 0, X / len) + cos(g) * w + (s == 0 ? 0 : 0.2f * cos(f * 13 + s * 2.1f + t * 0.3f)), mix(HZ, 0, X / len) + sin(g) * w + (s == 0 ? 0 : 0.2f * sin(f * 13 + s * 2.1f + t * 0.3f)), s == 0 ? 0.30f : 0.10f); } flow(m, DEEP, s == 0 ? SEA : s == 1 ? VIOLET : CYAN, s == 0 ? CYAN : PALE, 0.5f * k, k, -t * 0.09f); }
        float g = x - a, w = 0.45f * sin(PI * clamp(x / len)), in = smooth((t - dur * 0.42f) / 5); body(DEEP, 0xFFA6F4FF, 0.95f * k, -99, -98); hand(m, x, mix(HY, 0, x / len) + cos(g) * w, mix(HZ, 0, x / len) + sin(g) * w, 1, 0, 0, 1.45f, 0.15f + 0.6f * in, 0.35f);
        if (in > 0) { for (int s = 0; s < 6; s++) { float b = TAU * s / 6 + 0.4f; for (int i = 0; i <= 8; i++) { float f = i / 8f * in; to(len + 0.15f * sin(f * 8 + s), sin(b + f) * 1.15f * f, cos(b + f) * 0.8f * f, 0.10f * (1 - 0.7f * i / 8f)); } flow(m, 0xFF2A1260, VIOLET, 0xFFE4D8FF, k, 0.4f * k, 0); } for (int i = 0; i < 2; i++) { float o = frac((t - i * 4) / 10f); ripple(m, len - 0.35f, 0, 0, 1, 0, 0, 0.2f + 1.0f * o, 0.13f, PALE, 0.7f * k * (1 - o)); } }
    }
    /** Vanish from Sight: from the feet up the body comes apart into mist, the mist blows away and nobody is there. */
    private static void vanish(MagicMesh m, float t, float dur) {
        float q = clamp((t + 1) / (dur * 0.8f)), k = 1 - smooth((t - dur * 0.7f) / (dur * 0.3f)); if (own(m)) { float c = sin(PI * clamp(q * 0.95f + 0.05f)); haze(m, 1.5f, t, CYAN, HAZE, c, 8); haze(m, 1.9f, t, SEA, HAZE, c, 28); }
        else { body(DEEP, 0xFFB4F6FF, 0.85f * (1 - smooth((q - 0.7f) / 0.3f)), 2.1f * q - 0.35f, 2.1f * q + 0.25f); person(m, 0, 0, 0, 0, 1.07f, 0, 0); }
        for (int i = 0, c = m.some(30, 14); i < c; i++) { float h = rnd(i, 1), e = clamp(q * 1.5f - h * 0.7f); if (e <= 0) continue; float a = TAU * rnd(i, 2) + e * 1.6f, d = 0.35f + 1.5f * e; mist(m, cos(a) * d, 0.1f + 1.8f * h + 0.8f * e, sin(a) * d, 0.24f + 0.34f * e, i % 3 == 0 ? CYAN : i % 3 == 1 ? HAZE : SEA, 0.75f * (1 - e) * k, i, t); if (i % 2 == 0) spark(m, cos(a) * d, 0.2f + 1.8f * h + 1.1f * e, sin(a) * d, 0.1f * cos(a), 0.35f, 0.1f * sin(a), 0.04f, PALE, (1 - e) * k); }
        for (int s = 0; s < 3; s++) { for (int i = 0; i <= 12; i++) { float f = i / 12f, a = s * TAU / 3 + f * 3.4f + t * 0.2f, d = 0.75f + 0.8f * f * q; to(cos(a) * d, 0.1f + 2.3f * f * q, sin(a) * d, 0.15f * sin(PI * clamp(0.05f + 0.9f * f))); } flow(m, DEEP, s == 1 ? VIOLET : CYAN, PALE, 0.8f * k, 0.2f * k, -t * 0.08f); }
    }
    /** Unseen Creation: a soldier nobody sees; only the mist he runs through shows him, sword first. */
    private static void soldier(MagicMesh m, float t, float dur, float len) {
        float q = clamp((t + 1) / (dur * 0.8f)), k = 1 - smooth((t - dur * 0.7f) / (dur * 0.3f)), x = mix(1.9f, len - 0.9f, q), z = 0.9f * (1 - q), y = -1.5f;
        for (int c = 0; c < 3; c++) { float X = x - 0.85f * c; if (X < 1.6f && c > 0) continue; ghost(m, X, y, z + 0.1f * c, 0, 1.18f, t * 0.8f - c * 0.5f, 0.75f, (c == 0 ? 0.95f : 0.35f / c) * k, 0.15f + 0.2f * c); }
        body(SEA, 0xFFF2FFFF, k, -99, -98); limb(m, x + 0.75f, y + 1.45f, z + 0.40f, 1, 0.35f, -0.1f, 1.7f, 0.11f, 0.04f, 0); limb(m, x + 0.75f, y + 1.45f, z + 0.40f, 0, 0.2f, 1, 0.22f, 0.07f, 0.07f, 0); limb(m, x + 0.75f, y + 1.45f, z + 0.40f, 0, -0.2f, -1, 0.22f, 0.07f, 0.07f, 0); glow(m, x + 2.2f, y + 2.0f, z + 0.25f, 0.5f, CYAN, 0.7f * k);
        for (int i = 0, c = m.some(14, 7); i < c; i++) { float b = x - 0.3f - 3.2f * rnd(i, 1); if (b > 1.4f) mist(m, b, y + 0.2f + 0.7f * rnd(i, 2), z + 0.8f * (rnd(i, 3) - 0.5f), 0.36f + 0.2f * rnd(i, 4), i % 2 == 0 ? HAZE : SEA, 0.55f * k, i, t); }
    }
    /** Where he strikes: three sweeps of a blade that is not there, one after the other. */
    private static void slashes(MagicMesh m, float t, float dur, float p) {
        float s = Math.max(0.9f, Math.min(2.2f, p * 0.7f)); for (int c = 0; c < 3; c++) { float e = t + 1 - c * dur * 0.15f; if (e <= 0) continue; float in = ease(e / 2.6f), k = 1 - smooth((e - dur * 0.25f) / (dur * 0.4f)), roll = c == 0 ? 0.7f : c == 1 ? -0.8f : 0.05f, cr = cos(roll), sr = sin(roll);
            for (int i = 0; i <= 16; i++) { float f = i / 16f, a = -1.35f + 2.7f * f * in, u = sin(a) * 1.35f * s, d = cos(a) * 0.9f * s; to(-d * 0.8f, 0.15f + u * sr, u * cr, 0.26f * s * sin(PI * clamp(0.02f + 0.96f * f))); } flow(m, NIGHT, c == 1 ? VIOLET : CYAN, 0xFFFFFFFF, 0.25f * k, k, 0.2f * c); if (e < 9) sparks(m, 0, 0.15f + 0.8f * s * sr * in, 0.8f * s * cr * in, 0, sr, cr, e, 9, 6, 0.8f * s, 0.05f, PALE, CYAN, 40 + c); }
        ghost(m, 0, -0.95f, 0, PI, 1.04f, 0, 0, 0.45f * (1 - clamp(t / dur * 1.3f)), 0.2f); for (int i = 0; i < 8; i++) mist(m, (rnd(i, 1) - 0.5f) * 2 * s, -0.5f + 1.4f * rnd(i, 2), (rnd(i, 3) - 0.5f) * 2 * s, 0.4f * s, i % 2 == 0 ? HAZE : SEA, 0.5f * (1 - clamp(t / dur)), i, t);
    }
    /** Seepage Trap: something runs along the ground, spreads into a pool under the foe, and four arms close round the legs. */
    private static void trap(MagicMesh m, float t, float dur, float len) {
        float G = -1.45f, q = ease((t + 1) / 9), out = 1 - smooth((t - dur + 10) / 10), x = mix(1.0f, len, q);
        for (int s = 0; s < 3; s++) { for (int i = 0; i <= 18; i++) { float f = i / 18f, X = mix(1.2f, x, f); to(X, G + 0.05f, 0.28f * sin(X * 1.3f + s * 2.1f) + (s - 1) * 0.12f, (s == 1 ? 0.26f : 0.13f) * (0.4f + 0.6f * f)); } flow(m, DEEP, s == 1 ? SEA : CYAN, PALE, 0.2f * out * (1 - smooth((t - 14) / 12)), out * (1 - 0.8f * smooth((t - 14) / 12)), -t * 0.12f); }
        float o = ease((t - 6) / 8), R = 2.1f * o; if (o <= 0) return; pool(m, len, G, 0, R, NIGHT, CYAN, 0.95f * out, t, 5); for (int i = 0; i < 2; i++) { float g = frac(t / 18f + i * 0.5f); ripple(m, len, G + 0.06f, 0, 0, 1, 0, R * g, 0.12f, PALE, 0.6f * (1 - g) * out); }
        for (int i = 0; i < 5; i++) { float a = TAU * i / 5 + 0.3f, g = ease((t - 9 - i * 0.9f) / 6) * out; if (g < 0.03f) continue; float cx = len + cos(a) * 1.05f, cz = sin(a) * 1.05f, L = (1.0f + 0.25f * (i % 2)) * g, pull = 0.55f + 0.08f * sin(t * 0.3f + i); body(DEEP, 0xFFA6F4FF, 0.95f * Math.min(1, g * 2), G, G + 0.35f); hand(m, cx - cos(a) * pull * L, G + L, cz - sin(a) * pull * L, -cos(a), 0.55f - 0.5f * g, -sin(a), 1.25f, 0.65f * g, 0.02f); limb(m, cx, G, cz, -cos(a) * pull, 1, -sin(a) * pull, far(pull, 1, 0) * L, 0.15f, 0.15f, a); }
        for (int i = 0, c = m.some(12, 6); i < c; i++) { float a = TAU * rnd(i, 1), d = R * (0.5f + 0.6f * rnd(i, 2)); mist(m, len + cos(a) * d, G + 0.2f + 0.25f * rnd(i, 3), sin(a) * d, 0.42f, i % 2 == 0 ? HAZE : SEA, 0.55f * out * o, i, t); }
    }
    /** Hollow Beam: a broad ray with nothing in it. One sees through its dark middle; only its skin runs and shines. */
    private static void beam(MagicMesh m, float t, float dur, float len) {
        float q = ease((t + 1) / 6), k = 1 - smooth((t - dur * 0.65f) / (dur * 0.35f)), x = mix(1.6f, len, q), w = (0.55f + 0.06f * sin(t * 1.3f)) * (0.35f + 0.65f * k) * Math.min(1, t / 2 + 0.4f), x0 = 1.2f, y0 = -0.24f, z0 = 0.25f;
        axes(x - x0, -y0, -z0); float ux = UX, uy = UY, uz = UZ, vx = VX, vy = VY, vz = VZ; int s = m.some(16, 10);
        for (int layer = 0; layer < 2; layer++) { for (int i = 0; i <= 12; i++) { float f = i / 12f, r = w * (0.35f + 0.65f * smooth(f * 5)) * (1 + 0.10f * sin(f * 24 - t * 1.4f)) * (layer == 0 ? 0.72f : 1), cx = mix(x0, x, f), cy = mix(y0, 0, f), cz = mix(z0, 0, f); for (int j = 0; j <= s; j++) { float a = TAU * j / s, c = cos(a), d = sin(a), nx = ux * c + vx * d, ny = uy * c + vy * d, nz = uz * c + vz * d, X = cx + nx * r, Y = cy + ny * r, Z = cz + nz * r, ex = m.eye(0) - X, ey = m.eye(1) - Y, ez = m.eye(2) - Z, g = Math.abs(nx * ex + ny * ey + nz * ez) / Math.max(0.01f, far(ex, ey, ez)), rim = 1 - g; m.node(X, Y, Z, 0.5f, 0.5f, alpha(layer == 0 ? NIGHT : blend(SEA, CYAN, rim * 1.3f), near(m, X, Y, Z) * k * (layer == 0 ? 0.42f : 0.18f + 0.75f * rim * rim))); } } m.net(SOFT, false, s + 1); }
        for (int l = 0; l < 4; l++) { for (int i = 0; i <= 18; i++) { float f = i / 18f, a = f * 9 + l * TAU / 4 - t * 0.55f, r = w * 1.12f; to(mix(x0, x, f) + 0, mix(y0, 0, f) + (uy * cos(a) + vy * sin(a)) * r, mix(z0, 0, f) + (uz * cos(a) + vz * sin(a)) * r, 0.085f); } flow(m, DEEP, l % 2 == 0 ? CYAN : VIOLET, PALE, 0.8f * k, k, -t * 0.15f); }
        for (int i = 0; i < 3; i++) { float o = frac(t / 7f + i / 3f); ripple(m, x - 0.05f, 0, 0, 1, 0, 0, w + 1.1f * o, 0.14f, i == 1 ? VIOLET : PALE, 0.75f * (1 - o) * k * q); } for (int i = 0; i < 8; i++) { float o = frac(t / 9f + rnd(i, 1)), a = TAU * rnd(i, 2); mist(m, x + 0.3f * o, sin(a) * (w + 0.7f * o), cos(a) * (w + 0.7f * o), 0.32f + 0.3f * o, i % 2 == 0 ? HAZE : CYAN, 0.6f * k * q * (1 - o), i, t); }
    }
    /** Phase Through All: tall ghosts rise out of the mist all round, stand still, and at the stroke walk inward together, through everything and through each other. */
    private static void all(MagicMesh m, float t, float dur, float r) {
        float hit = Math.min(130, dur * 0.59f), in = ease((t + 1) / (hit * 0.5f)), go = smooth((t - hit) / (hit * 0.13f)), k = 1 - smooth((t - hit * 1.35f) / (dur - hit * 1.35f)), up = smooth((t - hit * 0.12f) / (hit * 0.55f)), e = t - hit;
        pool(m, 0, 0, 0, r * in, NIGHT, SEA, 0.8f * k, t, 2); bank(m, 0, r * 0.35f * in, r * in, 34, 0.9f, 0.55f * k, t, 17); 
        for (int i = 0, c = m.some(9, 6); i < c; i++) { float a = TAU * (i + 0.5f) / c, d = r * (0.78f - 1.35f * go), S = 2.2f + 0.5f * (i % 3); ghost(m, cos(a) * d, -2.2f * S * (1 - up) * 0.55f, sin(a) * d, a + PI, S, go > 0 && go < 1 ? t * 0.45f + i : 0, 0.15f + 0.8f * go, (0.85f - 0.3f * go) * k * Math.min(1, up * 3), 0.35f); }
        for (int s = 0, c = m.some(9, 5); s < c; s++) { float a = TAU * s / c, w = smooth(t / 20) * k * (e < 0 ? 1 : 1 - clamp(e / 14)); for (int i = 0; i <= 14; i++) { float f = i / 14f, b = a + f * 1.5f + t * 0.02f, d = r * (0.98f - 0.42f * f) * in; to(cos(b) * d, 0.2f + (2.2f + 1.6f * sin(t * 0.05f + s)) * f, sin(b) * d, 0.30f * sin(PI * clamp(0.05f + 0.9f * f))); } flow(m, DEEP, s % 3 == 0 ? VIOLET : CYAN, PALE, 0.5f * w, 0.6f * w, -t * 0.04f); }
        if (e > 0) { for (int i = 0; i < 2; i++) { float o = clamp((e - 6 - i * 6) / 26); if (o > 0) swell(m, 0, 0, 0, r * 1.05f * ease(o), 1.6f, 1.9f * (1 - o), SEA, PALE, 0.9f * (1 - o), 5 + i); } sparks(m, 0, 1.2f, 0, 0, 0.4f, 0, e - 5, 30, 40, r * 0.5f, 0.12f, PALE, CYAN, 33); glow(m, 0, 1.4f, 0, 4, CYAN, sin(PI * clamp((e - 4) / 12))); }
    }
}
