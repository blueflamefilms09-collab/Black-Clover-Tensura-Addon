package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Ash Magic. Dry grey-white ash that lies, creeps and gets up again, embers under it. Zora's traps are scrawled seals nobody sees, and what comes out of them is a grin: two jaws of caked ash that snap shut. */
final class AshSpells extends MagicArt {
    private static final String[] PAGES = {"ash_snare_trap", "ash_snare_sprung", "counter_trap_magic", "counter_trap_answer", "revelation_of_the_cowardly", "revelation_sprung", "pitfall_trap", "pitfall_sprung", "mine_trap", "mine_sprung", "ash_absorbing_formation",
        "ash_bullets", "ash_bullets_hit", "ash_cloud", "ash_cloud_heap", "ash_cloud_heap_sprung", "ash_shroud", "ash_soldier_a", "ash_soldier_b", "cursed_ash", "cursed_ash_mark", "ash_lash", "ash_step",
        "smothering_ash", "ash_barricade", "cinder_rain", "cinder_rain_hit", "smoldering_ground", "ash_sentinels", "ash_storm", "ultimate_ash", "ultimate_ash_release"};
    private static final int BONE = 0xFFF4EFE6, PALE = 0xFFC9C2B8, GREY = 0xFF8D867D, DARK = 0xFF4B4641, SOOT = 0xFF1F1C1B, HOT = 0xFFFFC070, EMBER = 0xFFFF6A1C, COAL = 0xFFB02A08;
    private static final float TAU = 6.2832f;
    /** The sheet of this magic: crust, drift, stroke (upright strips), and on the right puff, chips, three long banks over one row of seams, grains. */
    private static final int ASH = picture("magic_own_ash"), PUFF = 0, GRAINS = 3, CHIPS = 10;
    private static float G, wx, wy, wz;
    /** Is what hangs in the air soft dust (the clouds), or the torn banks (the traps)? */
    private static boolean soft;
    static float hx = 0.8f, hy = -0.15f, hz = 0.3f;
    private static final float[] face = new float[10], q4 = new float[20];
    private static final PaintFigure JAWS = new PaintFigure("ash_jaws", picture("magic_kit_ash")), BROW = new PaintFigure("ash_brow", picture("magic_kit_ash")), CRUST = new PaintFigure("ash_crust", picture("magic_kit_ash")), CLOD = new PaintFigure("ash_clod", picture("magic_kit_ash")),
        SWORD = new PaintFigure("ash_soldier_a", picture("magic_kit_ash")), PIKE = new PaintFigure("ash_soldier_b", picture("magic_kit_ash")), HUSK = new PaintFigure("ash_husk", picture("magic_kit_ash")), CURSE = new PaintFigure("ash_curse", picture("magic_kit_ash")), GLOVE = new PaintFigure("ash_glove", picture("magic_kit_ash")), WALL = new PaintFigure("ash_wall", picture("magic_kit_ash")),
        BLADE = new PaintFigure("ash_guard_a", picture("magic_kit_ash")), SHIELD = new PaintFigure("ash_guard_b", picture("magic_kit_ash")), GIANT = new PaintFigure("ash_colossus", picture("magic_kit_ash"));
    /** What the soldier that is drawn next is doing: 0..1 walking, 0..1 a foe is near, ticks since its last blow. */
    static float walk, ready, struck = 99;
    private static final int[] c4 = new int[4], CHIP = {70, 66, 44, 178, 52, 28, 128, 138, 34, 208, 132, 36, 52, 176, 30, 150, 210, 40};      // where the six chips lie in their picture
    @Override String[] pages() { return PAGES; }
    /** A trap is two drawings under one page, told apart by how long they last: it is laid (40), and it goes off. */
    @Override float blow(int spell, float dur) { return switch (spell) { case 0, 6 -> dur > 60 ? 2 : -1; case 2 -> dur < 30 ? 4 : -1; case 8 -> dur > 30 ? -1 : 2; case 21 -> 2; case 30 -> dur > 60 ? -1 : 3; default -> -1; }; }

    @Override boolean caster(int spell) { return spell == 0 || spell == 6 || spell == 8; }
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        G = -1.5f; p /= 1.5f; soft = spell == 19 || spell == 23 || spell == 25;
        switch (spell) { case 3 -> answer(m, t, dur, len, p); case 2 -> { G = -1; answer(m, t, dur, len, p); } case 11 -> bullets(m, t, dur, len, p * 4.4f); case 19 -> cursed(m, t, dur, len, p * 5); case 21 -> lash(m, t, dur, len, p * 1.25f); case 22 -> { G = -1; step(m, t, dur, len, p * 1.5f); } case 23 -> smother(m, t, dur, len, p); case 25 -> rain(m, t, dur, len, p * 2.5f); default -> { return false; } }
        return true;
    }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        G = 0; soft = spell == 13 || spell == 16 || spell == 19 || spell == 27 || spell == 29;
        switch (spell) { case 0 -> { if (dur < 60) snare(m, t, dur, r / 2.6f); else sprung(m, t, dur, r / 2.6f, true); } case 6 -> { if (dur < 60) { snare(m, t, dur, r / 2.3f); trickle(m, t, dur, r / 2); } else pit(m, t, dur, r / 2.5f); } case 7 -> pit(m, t, dur, r / 2.5f); case 8 -> { if (dur > 30) { snare(m, t, dur, r / 2.6f); mound(m, t, dur, r / 1.8f); } else mine(m, t, dur, r / 3.5f); } case 9 -> mine(m, t, dur, r / 3.5f); case 10 -> formation(m, t, dur, r / 4);
            case 13 -> cloud(m, t, dur, r / 5); case 14 -> mound(m, t, dur, r); case 15 -> heapSprung(m, t, dur, r); case 16 -> shroud(m, t, dur, r); case 17 -> soldier(m, t, dur, SWORD, r, 801); case 18 -> soldier(m, t, dur, PIKE, r, 851); case 19 -> mark(m, t, dur, r); case 24 -> wall(m, t, dur, r); case 27 -> smolder(m, t, dur, r / 5); case 28 -> watch(m, t, dur, r / 3.5f); case 29 -> storm(m, t, dur, r / 6); case 30 -> { if (dur > 60) giant(m, t, dur, r / 19); else apocalypse(m, t, dur, r / 19); } case 31 -> apocalypse(m, t, dur, r / 19); case 1 -> sprung(m, t, dur, r / 2.6f, true); case 2 -> counter(m, t, dur, r / 4.5f); case 4 -> reveal(m, t, dur, r); case 5 -> sprung(m, t, dur, r, false); default -> { return false; } }
        return true;
    }
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) { G = -1.5f; soft = spell == 25; if (spell == 11) poof(m, t, dur, p / 0.12f); else if (spell == 25) hiss(m, t, dur, p / 0.35f); else return false; return true; }

    // ------------------------------------------------------------------ the ash
    /** From bone white (0) over grey to soot (1). */
    private static int ash(float k) { k = (0.10f + 0.90f * clamp(k)) * 4; return k < 1 ? blend(BONE, PALE, k) : k < 2 ? blend(PALE, GREY, k - 1) : k < 3 ? blend(GREY, DARK, k - 2) : blend(DARK, SOOT, k - 3); }
    /** Along a strip of the sheet: 0 crust, 1 drift, 2 stroke; {@code f} 0..1 goes there and back so that no seam shows. */
    private static float strip(int s, float f) { f = Math.abs(((f % 2) + 2) % 2 - 1); return 0.25f * s + 0.012f + 0.226f * f; }

    /** One of the four little pictures, always towards the eye; CHIPS + i is the chip i alone. */
    private static void card(MagicMesh m, int cell, float x, float y, float z, float half, float turn, int argb) {
        if (half < 0.01f || (argb >>> 24) < 5) return; m.facing(x, y, z, face); if (face[9] < 0.5f + half) return;
        float thin = 1, U = 0.875f, V = (cell + 0.5f) * 0.25f, W = 0.121f; if (cell >= CHIPS) { int k = 3 * ((cell - CHIPS) % 6); U = 0.75f + CHIP[k] / 1024f; V = 0.25f + CHIP[k + 1] / 1024f; W = CHIP[k + 2] / 1024f; half *= 0.60f; thin = 0.50f; }
        float c = cos(turn) * half, s = sin(turn) * half; c4[0] = c4[1] = c4[2] = c4[3] = argb;
        for (int i = 0; i < 4; i++) { float a = i == 0 || i == 3 ? -1 : 1, b = i < 2 ? -1 : 1, r = a * thin * c - b * s, u = a * thin * s + b * c; q4[i * 5] = x + face[3] * r + face[6] * u; q4[i * 5 + 1] = y + face[7] * u; q4[i * 5 + 2] = z + face[5] * r + face[8] * u; q4[i * 5 + 3] = U + W * a; q4[i * 5 + 4] = V - W * b; }
        m.face(ASH, false, q4, c4);
    }

    /** A long torn bank of ash, upright, its long side always across the view: flat below, frayed above. {@code v} 0..2 which one, 3 a row of broken seams (light). */
    private static void bank(MagicMesh m, int v, float x, float y, float z, float wide, float high, float tilt, int argb) {
        if (soft) { if (v == 3) glow(m, x, y, z, wide, argb); else billow(m, x, y, z, wide, high, argb); return; }
        if (wide < 0.05f || (argb >>> 24) < 5) return; m.facing(x, y, z, face); float near = smooth((face[9] - 0.8f) / 1.4f), l = Math.max(0.01f, (float) Math.hypot(face[3], face[5])), rx = face[3] / l, rz = face[5] / l, c = cos(tilt), s = sin(tilt); if (near < 0.03f) return;
        c4[0] = c4[1] = c4[2] = c4[3] = alpha(argb, near); boolean back = ((int) (wide * 997) & 1) == 0;
        for (int i = 0; i < 4; i++) { float a = i == 0 || i == 3 ? -1 : 1, b = i < 2 ? -1 : 1, r = a * wide * c - b * high * s, u = a * wide * s + b * high * c; q4[i * 5] = x + rx * r; q4[i * 5 + 1] = y + u; q4[i * 5 + 2] = z + rz * r; q4[i * 5 + 3] = 0.875f + 0.122f * (back ? -a : a); q4[i * 5 + 4] = 0.53125f + 0.0625f * v - 0.030f * b; }
        m.face(ASH, v == 3, q4, c4);
    }

    /** Drifting dust: a dark belly, a pale crown and a wisp between them, all soft, with grains hanging in it. As wide and high as a bank, but round in depth. */
    private static void billow(MagicMesh m, float x, float y, float z, float wide, float high, int argb) {
        if (wide < 0.05f || (argb >>> 24) < 5) return; m.facing(x, y, z, face); float near = smooth((face[9] - 0.6f) / 1.6f), on = (argb >>> 24) / 255f * near, q = frac(wide * 997), side = q < 0.5f ? 1 : -1, h = Math.max(high, 0.42f * wide), rx = face[3], rz = face[5]; if (on < 0.03f) return;
        puff(m, x, y - 0.22f * h, z, 1.10f * wide, 0.95f * h, alpha(blend(argb | 0xFF000000, SOOT, 0.22f), 0.70f * on));
        puff(m, x + 0.28f * side * wide * rx, y + 0.18f * h, z + 0.28f * side * wide * rz, 0.74f * wide, 0.84f * h, alpha(argb, 0.74f * on));
        puff(m, x - 0.34f * side * wide * rx, y + 0.02f * h, z - 0.34f * side * wide * rz, 0.60f * wide, 0.70f * h, alpha(blend(argb | 0xFF000000, BONE, 0.26f), 0.62f * on));
        if (q > 0.55f) card(m, GRAINS, x, y, z, Math.min(0.30f, 0.36f * wide), 9 * q, alpha(blend(argb | 0xFF000000, q > 0.78f ? BONE : SOOT, 0.25f), on * smooth(face[9] / 3 - 0.5f)));
    }
    /** One soft round of it, towards the eye. */
    private static void puff(MagicMesh m, float x, float y, float z, float w, float h, int argb) {
        m.facing(x, y, z, face); c4[0] = c4[1] = c4[2] = c4[3] = argb;
        for (int i = 0; i < 4; i++) { float a = i == 0 || i == 3 ? -1 : 1, b = i < 2 ? -1 : 1; q4[i * 5] = x + face[3] * a * w + face[6] * b * h; q4[i * 5 + 1] = y + face[7] * b * h; q4[i * 5 + 2] = z + face[5] * a * w + face[8] * b * h; q4[i * 5 + 3] = 0.5f + 0.5f * a; q4[i * 5 + 4] = 0.5f - 0.5f * b; }
        m.face(SOFT, false, q4, c4);
    }
    /** Fire deep in the dust: a dull glow with a few embers. */
    private static void glow(MagicMesh m, float x, float y, float z, float wide, int argb) {
        float on = (argb >>> 24) / 255f; m.sprite(SOFT, true, x, y, z, 0.8f * wide, 0, alpha(COAL, 0.55f * on)); for (int i = 0; i < 3; i++) { float a = 2.4f * i + 9 * frac(wide * 97), r = 0.5f * wide * (0.4f + 0.3f * i); m.sprite(SOFT, true, x + r * cos(a), y + 0.4f * r * sin(1.7f * a), z + r * sin(a), 0.045f + 0.012f * i, 0, alpha(i == 1 ? HOT : EMBER, on)); }
    }

    /** The same as dust, but in long torn banks that push out over the ground and lie down. {@code e} 0..1. */
    private static void roll(MagicMesh m, float x, float z, float e, float r, float high, int n, int salt) {
        if (e <= 0 || e >= 1) return; for (int i = 0; i < n; i++) { float a = TAU * (i + 0.8f * rnd(i, salt)) / n, q = r * ease(e * 1.4f) * (0.55f + 0.5f * rnd(i, salt + 1)), w = r * (0.16f + 0.14f * rnd(i, salt + 2)) * (0.5f + 0.5f * smooth(e * 3)), h = high * (0.5f + 0.7f * rnd(i, salt + 3)) * (1 - 0.65f * e); bank(m, i % 3, x + cos(a) * q, G + 0.55f * h, z + sin(a) * q, w, Math.min(0.6f * w, h), 0.12f * (rnd(i, salt + 4) - 0.5f), alpha(ash(0.10f + 0.60f * rnd(i, salt + 5)), smooth(e * 7) * (1 - smooth((e - 0.45f - 0.3f * rnd(i, salt + 6)) / 0.25f)))); }
    }

    /** Ground under ash out to r, crusted and uneven, its edge open. {@code tone} 0 pale .. 1 burnt. */
    private static void land(MagicMesh m, float r, float tone, float on, int salt) {
        if (r < 0.1f || on < 0.03f) return; for (int j = 0; j <= 6; j++) for (int i = 0; i <= 22; i++) { int c = i % 22; float f = j / 6f, a = TAU * i / 22, q = r * f * (j < 4 ? 1 : 0.74f + 0.30f * rnd(c + 40 * (j / 6), salt)); m.node(cos(a) * q, G + 0.02f + 0.10f * rnd(c + j * 9, salt + 1) * (1 - f), sin(a) * q, strip(0, 0.5f + 0.17f * r * cos(a) * f), 0.13f * r * sin(a) * f + 0.2f, alpha(ash(tone + 0.62f * (rnd(c * 3 + j, salt + 2) - 0.5f)), on * (j == 6 ? 0 : 1))); }
        m.net(ASH, false, 23); for (int i = 0, n = m.some(24, 11); i < n; i++) { float a = TAU * (i + 0.7f * rnd(i, salt + 3)) / n, q = r * (0.86f + 0.12f * rnd(i, salt + 4)), w = r * (0.15f + 0.08f * rnd(i, salt + 5)); bank(m, i % 3, cos(a) * q, G + 0.12f * w, sin(a) * q, w, 0.17f * w, 0, alpha(ash(tone + 0.5f * (rnd(i, salt + 6) - 0.6f)), on)); }
    }

    /** Dust that rolls away over the ground: thick and pale first, torn and dark later. */
    private static void dust(MagicMesh m, float x, float z, float e, float r, float high, int n, int salt) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0; i < n; i++) {
            float a = TAU * (i + rnd(i, salt)) / n, o = ease(e) * (0.45f + 0.75f * rnd(i, salt + 1)) * r, s = r * (0.13f + 0.11f * rnd(i, salt + 3)) * (0.7f + 0.9f * e), y = G + s * 0.55f + high * ease(e) * rnd(i, salt + 2) * (1 - 0.5f * e);
            if (soft && i % 4 != 3) billow(m, x + cos(a) * o, y, z + sin(a) * o, 1.2f * s, s, alpha(ash(0.16f + 0.34f * rnd(i, salt + 4) + 0.30f * e), 0.9f - 0.9f * smooth((e - 0.35f - 0.3f * rnd(i, salt + 5)) / 0.35f)));
            else card(m, i % 4 == 3 ? GRAINS : PUFF, x + cos(a) * o, y, z + sin(a) * o, s, i * 2.1f + e, alpha(ash(0.16f + 0.34f * rnd(i, salt + 4) + 0.30f * e), 0.9f - 0.9f * smooth((e - 0.35f - 0.3f * rnd(i, salt + 5)) / 0.35f)));
        }
    }

    /** Scraps of burnt ash thrown up, which then sink slowly from side to side; the edges of some still glow. */
    private static void chips(MagicMesh m, float t, float x, float y, float z, float e, float r, float high, float size, int n, int salt) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0; i < n; i++) {
            float a = TAU * rnd(i, salt), out = 1 - (1 - e) * (1 - e) * (1 - e), o = r * out * (0.3f + 0.9f * rnd(i, salt + 1)), py = y + high * (0.4f + 0.9f * rnd(i, salt + 2)) * (2.2f * out - 1.9f * e * e), sw = 0.25f * size * 6 * e * sin(t * 0.35f + i * 2); if (py < G + 0.04f) py = G + 0.04f;
            float px = x + cos(a) * o + sw, pz = z + sin(a) * o + sw * 0.6f, k = size * (0.6f + 0.8f * rnd(i, salt + 3)), on = 1 - smooth((e - 0.75f) / 0.25f);
            card(m, CHIPS + i, px, py, pz, k, i + t * 0.12f * (rnd(i, salt + 4) - 0.5f) * 4, alpha(ash(0.12f + 0.75f * rnd(i, salt + 5)), on));
            if (i % 2 == 0) m.streak(SOFT, true, px, py, pz, 0.02f, 0.07f, 0, 0.022f, alpha(COAL, 0), alpha(EMBER, on * (1 - e)));
        }
    }

    /** What hangs in the air near the one who looks on: chips and grains of ash at both sides of the view and low at its corners, nothing in the middle. {@code x, y, z} is where the magic is. */
    private static void air(MagicMesh m, float t, float x, float y, float z, float on, int salt) {
        if (on < 0.03f) return; m.facing(x, y, z, face); float fx = -face[0], fy = -face[1], fz = -face[2], sx = face[3], sz = face[5], ex = m.eye(0), ey = m.eye(1), ez = m.eye(2); if (face[9] < 0.8f) { fx = 1; fy = 0; fz = 0; sx = 0; sz = 1; }
        for (int i = 0; i < 5; i++) {                                            // single flakes, sinking
            float q = frac(t * (0.012f + 0.012f * rnd(i, salt)) + rnd(i, salt + 1)), d = i % 2 * 2 - 1, b = 2.0f + 0.8f * rnd(i, salt + 2), r = d * b * (0.70f + 0.18f * rnd(i, salt + 3)) + 0.12f * sin(t * 0.12f + i), u = 0.40f * b * (1 - 2 * q), a = on * smooth(q * 6) * smooth((1 - q) * 6);
            card(m, CHIPS + i, ex + fx * b + sx * r, ey + fy * b + u, ez + fz * b + sz * r, 0.08f + 0.08f * rnd(i, salt + 6), i + t * 0.05f, alpha(ash(0.15f + 0.4f * rnd(i, salt + 5)), 0.9f * a));
        }
        if (!soft) return;
        float near = 1 - smooth((Math.abs(ey - G - 1.55f) - 0.2f) / 0.15f);      // the low drift only for somebody who stands there, not for a camera above or below
        for (int i = 0; i < 6; i++) { float d = i % 2 * 2 - 1, b = 1.7f, r = d * (1.15f + 0.22f * (i / 2)), u = -0.58f - 0.06f * (i / 2) + 0.06f * sin(t * 0.07f + i); card(m, PUFF, ex + fx * b + sx * r, ey + fy * b + u, ez + fz * b + sz * r, 0.17f, i * 2 + t * 0.012f * d, alpha(ash(0.30f + 0.07f * i), 0.62f * on * near)); }
    }

    /** Ash that lies: a low, uneven heap with an open edge. */
    private static void heap(MagicMesh m, float x, float z, float r, float high, float tone, float on, int salt) {
        if (on < 0.03f || r < 0.05f) return;
        for (int j = 0; j <= 3; j++) for (int i = 0; i <= 13; i++) { int c = i % 13; float f = j / 3f, a = TAU * i / 13, R = r * f * (0.62f + 0.6f * rnd(c, salt)); m.node(x + cos(a) * R, G + 0.02f + high * (1 - f * f) * (0.7f + 0.5f * rnd(c + j * 5, salt + 1)), z + sin(a) * R, strip(0, 0.5f + 0.42f * cos(a) * f), 0.12f * r * sin(a) * f + rnd(1, salt), alpha(ash(tone + 0.3f * f * rnd(c, salt + 2)), on * (j == 3 ? 0 : 1))); }
        m.net(ASH, false, 14);
    }

    /** A finger drawn through ash on the ground from one place to another, {@code bow} blocks out of the straight, {@code drawn} of it done. */
    private static void drawn(MagicMesh m, float x0, float z0, float x1, float z1, float w, float bow, float drawn, float y, int tex, boolean light, int argb, int salt) {
        if (drawn < 0.03f) return; float dx = x1 - x0, dz = z1 - z0, l = Math.max(0.05f, (float) Math.sqrt(dx * dx + dz * dz)), nx = -dz / l, nz = dx / l; int n = 5;
        for (int i = 0; i <= n; i++) {
            float f = drawn * i / n, b = bow * 4 * f * (1 - f) + 0.05f * l * (rnd(i, salt) - 0.5f), k = w * (0.65f + 0.7f * rnd(i, salt + 1)) * (i == 0 ? 0.7f : i == n ? 0.45f : 1), x = x0 + dx * f + nx * b, z = z0 + dz * f + nz * b;
            for (int s = -1; s <= 1; s += 2) m.node(x + nx * k * s, G + y, z + nz * k * s, tex == ASH ? 0.5f + 0.125f + 0.122f * s : 0.5f + 0.5f * s, f * l * 0.45f + rnd(2, salt), argb);
        }
        m.net(tex, light, 2);
    }

    /** One stroke of a seal: soot under it, embers in it, pale ash heaped over them. */
    private static void stroke(MagicMesh m, float x0, float z0, float x1, float z1, float w, float bow, float k, float burn, float on, int salt) {
        drawn(m, x0, z0, x1, z1, w * 1.7f, bow, k, 0.018f, SOFT, false, alpha(SOOT, 0.95f * on), salt); drawn(m, x0, z0, x1, z1, w, bow, k, 0.030f, ASH, false, alpha(ash(0.10f + 0.25f * rnd(3, salt) + 0.55f * burn), on), salt);
        if (burn > 0.03f) drawn(m, x0, z0, x1, z1, w * 0.60f, bow, k, 0.036f, SOFT, true, alpha(blend(COAL, EMBER, burn * 0.7f), on * burn), salt);
    }

    /** Zora's seal, scrawled in haste: two crooked triangles that overshoot their corners, a hoop out of loose bows that never meet, a scribble in the middle. {@code k} how much of it is drawn. */
    private static void seal(MagicMesh m, float x, float z, float R, float k, float burn, float on, int salt) {
        int n = 15; float w = 0.085f * R;
        for (int i = 0; i < n && on > 0.03f; i++) {
            float d = clamp(k * (n + 2) / 2.2f - i * 0.44f); if (d <= 0) break; float a, b, r0, r1, bow = 0.05f * R * (rnd(i, salt) - 0.5f), hot = clamp(burn * (0.55f + 0.9f * rnd(i, salt + 9)));
            if (i < 6) { a = 0.4f + (i % 2) * 1.05f + TAU / 3 * (i / 2); b = a + TAU / 3 + 0.12f * (rnd(i, salt + 1) - 0.5f); r0 = R * (0.86f + 0.16f * rnd(i, salt + 2)); r1 = R * (0.90f + 0.18f * rnd(i, salt + 3)); }
            else if (i < 12) { a = 0.2f + TAU * (i - 6) / 6 + 0.15f * rnd(i, salt + 1); b = a + 0.72f + 0.30f * rnd(i, salt + 2); r0 = R * (1.12f + 0.09f * rnd(i, salt + 3)); r1 = R * (1.10f + 0.12f * rnd(i, salt + 4)); bow = -r0 * (1 - cos((b - a) / 2)); }
            else { a = 1.0f + 2.2f * (i - 12); b = a + 2.6f; r0 = R * 0.26f; r1 = R * (0.18f + 0.12f * rnd(i, salt + 2)); bow = 0.12f * R; }
            stroke(m, x + cos(a) * r0, z + sin(a) * r0, x + cos(b) * r1, z + sin(b) * r1, i < 6 ? w : 0.72f * w, bow, d, hot, on, salt + i * 11);
        }
    }

    /** The grin. {@code open} 0 = shut, teeth in teeth, 1 = as wide as it goes; {@code y} is the height of its corners. It opens towards +x, turned by {@code yaw}. {@code lump}: with the back of the head, for a mouth that comes out of the ground round somebody. */
    private static void jaws(MagicMesh m, float x, float y, float z, float r, float open, float yaw, boolean lump, float burn, float on) {
        if (on < 0.03f || r < 0.05f) return;
        PaintFigure.rest(); PaintFigure.bend(1, 0, 0, -0.75f * open); PaintFigure.bend(2, 0, 0, (lump ? 1.9f : 1.40f) * open);
        int tone = alpha(blend(0xFFFFFFFF, 0xFFFFE4D4, 0.3f * burn), on > 0.97f ? 1 : 0.9f * on * on);
        if (lump) BROW.draw(m, x, y, z, r / 16, yaw, 0, G - y, 99, 0.12f, tone); JAWS.draw(m, x, y, z, r / 16, yaw, 0, G - y, 99, 0.12f, tone);
        for (int i = 0; i < 3; i++) if (lump || open < 0.5f) m.light(x + 0.45f * r * cos(yaw), y + 0.1f * r, z - 0.45f * r * sin(yaw) + (i - 1) * 0.55f * r, 0.6f * r, EMBER, 0.55f * burn * on * (lump ? 1 : 1 - 2 * open));      // the throat
    }

    /** The trap circle as it lights up: two rings with scrawled signs between them and a square within, white with a violet breath. Only while it is being laid and while it goes off. */
    private static void lit(MagicMesh m, float R, float k, float on, int salt) {
        if (on < 0.03f || k <= 0) return; int pale = alpha(0xFFE9ECFF, on), haze = alpha(0xFF8C7CE0, 0.55f * on);
        m.sign(SOFT, true, 0, G + 0.05f, 0, 0, 1, 0, 1.45f * R, 0, haze);
        for (int c = 0; c < 2; c++) { int n = 12; float r = R * (c == 0 ? 1.02f : 0.82f); for (int i = 0; i < n; i++) { float d = clamp(k * (n + 2) - i); if (d <= 0) break; float a = TAU * i / n + c, b = a + TAU / n * 1.04f; drawn(m, cos(a) * r, sin(a) * r, cos(b) * r, sin(b) * r, (c == 0 ? 0.050f : 0.035f) * R, -r * (1 - cos((b - a) / 2)), d, 0.075f, ASH, true, pale, salt + i * 5 + c * 71); } }
        for (int i = 0; i < 4; i++) { float d = clamp(k * 5 - i), a = 0.3f + TAU * i / 4, b = a + TAU / 4, r = 0.80f * R; if (d > 0) drawn(m, cos(a) * r, sin(a) * r, cos(b) * r, sin(b) * r, 0.045f * R, 0, d, 0.08f, ASH, true, pale, salt + 151 + i * 5); }
        for (int i = 0, n = m.some(26, 14); i < n; i++) { if (k * n < i) break; float a = TAU * i / n, r0 = R * (0.86f + 0.03f * rnd(i, salt)), r1 = R * (0.95f + 0.03f * rnd(i, salt + 1)), b = a + 0.16f * (rnd(i, salt + 2) - 0.4f); drawn(m, cos(a) * r0, sin(a) * r0, cos(b) * r1, sin(b) * r1, 0.030f * R, 0.07f * R * (rnd(i, salt + 3) - 0.5f), 1, 0.08f, ASH, true, pale, salt + 191 + i * 3); }
    }

    /** Ash that climbs up whatever stands there and cakes on it, storey by storey; embers in the cracks. */
    private static void cake(MagicMesh m, float x, float z, float size, float grown, float burn, float on) {
        if (grown < 0.03f || on < 0.03f) return;
        PaintFigure.rest(); CRUST.draw(m, x, G, z, 0.0625f * size, 0.4f, 0, 0, 1.55f * size * grown, 0.22f, alpha(blend(0xFFFFFFFF, 0xFFFFD8C0, 0.3f * burn), on > 0.97f ? 1 : 0.9f * on * on));
    }

    /** Clods and broken teeth: heavy, they go up fast, drop and stay lying. */
    private static void clods(MagicMesh m, float x, float y, float z, float e, float r, float high, float size, int n, int salt) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0; i < n; i++) {
            float a = TAU * rnd(i, salt), q = Math.min(1, e * (1.3f + 0.7f * rnd(i, salt + 1))), o = r * (0.35f + 0.8f * rnd(i, salt + 2)) * (1 - (1 - q) * (1 - q)), py = y + 4 * high * (0.4f + 0.8f * rnd(i, salt + 3)) * q * (1 - q) + (G - y) * q * q, k = size * (0.6f + 0.9f * rnd(i, salt + 4)) * (1 - smooth((e - 0.82f) / 0.18f)); int j = i % 4;
            PaintFigure.bend(j, i + q * 8 * (rnd(i, salt + 5) - 0.4f), i * 2 + q * 5, q * 7 * (rnd(i, salt + 6) - 0.5f)); CLOD.part(m, j, x + cos(a) * o, Math.max(py, G + 0.04f), z + sin(a) * o, k);
        }
    }

    /** Ash torn outward round a place in a ragged crown, falling back by its own weight. */
    private static void crown(MagicMesh m, float x, float y, float z, float r0, float r1, float high, float e, int sides, int salt) {
        if (e <= 0 || e >= 1) return; float on = 1 - smooth((e - 0.45f) / 0.55f);
        for (int o = 0; o < 2; o++) {
            for (int j = 0; j <= 3; j++) for (int i = 0; i <= sides; i++) { int c = i % sides; float f = j / 3f, a = TAU * i / sides + salt + 0.2f * f * (rnd(c, salt) - 0.5f), R = r0 + (r1 * (0.55f + 0.7f * rnd(c, salt + o)) * (o == 0 ? 1 : 0.72f) - r0) * f, h = high * f * (0.35f + 1.0f * rnd(c, salt + 2 + o)) * (1 - e * e * f * 1.2f); m.node(x + cos(a) * R, Math.max(G + 0.03f, y + h), z + sin(a) * R, strip(1, i * 0.55f), f * 0.5f + o * 0.3f + rnd(c, salt + 6) * 0.1f, alpha(ash((o == 0 ? 0.45f : 0.10f) + 0.15f * f + 0.25f * e), on * (j == 0 ? 0.6f : 1 - 0.75f * f * f * f))); }
            m.net(ASH, false, sides + 1);
        }
    }

    // ------------------------------------------------------------------ Ash Snare Trap
    /** The trap is laid: ash creeps in over the ground from all sides, the seal writes itself, the ground closes over it. After that there is nothing but a little dust, and now and then a line that glows. */
    private static void snare(MagicMesh m, float t, float dur, float p) {
        float in = clamp(t / 9), hide = smooth((t - 13) / 5), end = smooth((t - dur + 10) / 10), blink = smooth(sin(t * 0.13f) * 3 - 1.9f) * hide; laid(m, t, p);
        if (SITE.caster && Math.abs(m.eye(0) - SITE.cx) + Math.abs(m.eye(2) - SITE.cz) < 1.2f) { blink = Math.max(blink, 0.7f * hide); for (int i = 0; i < 5; i++) { float a = 1.2566f * i + 0.02f * t; m.streak(SOFT, true, 1.75f * p * cos(a), G + 0.1f, 1.75f * p * sin(a), 0, 1.1f + 0.3f * sin(t * 0.2f + i), 0, 0.06f, alpha(EMBER, 0.9f * hide * (1 - end)), alpha(COAL, 0)); } }      // the one who laid it sees where it lies, the others only a glint
        for (int i = 0, n = m.some(11, 6); i < n && in < 1; i++) {               // creeping in, close to the ground
            float a = i * 2.4f, q = clamp(in * 1.5f - 0.5f * rnd(i, 11)), r = mix(3.9f + rnd(i, 12), 0.9f, q * q) * p, b = a + 0.35f * q, on = smooth(q * 5) * (1 - smooth((q - 0.75f) * 4));
            drawn(m, cos(a) * (r + 1.5f * p), sin(a) * (r + 1.5f * p), cos(b) * r, sin(b) * r, 0.26f * p, 0.3f * p * (rnd(i, 13) - 0.5f), 1, 0.05f, ASH, false, alpha(ash(0.05f + 0.3f * rnd(i, 14)), on), i * 7 + 15); if (i % 2 == 0) card(m, PUFF, cos(b) * r, G + 0.16f * p, sin(b) * r, 0.24f * p, i + t * 0.1f, alpha(ash(0.15f), 0.8f * on));
        }
        heap(m, 0, 0, 2.3f * p * smooth(in * 1.4f), 0.05f * p, 0.30f, (0.8f - 0.62f * hide) * (1 - end), 21);
        seal(m, 0, 0, 1.75f * p, smooth((t - 3) / 10), (1 - hide) * smooth((t - 7) / 3) + 0.75f * blink, (1 - hide * (1 - 0.55f * blink) * 0.93f) * (1 - end), 31); lit(m, 1.9f * p, smooth((t - 3) / 7), smooth((t - 3) / 3) * (1 - smooth((t - 12) / 5)), 35);
        for (int i = 0, n = m.some(6, 3); i < n; i++) { float q = frac(t * 0.018f + rnd(i, 41)), a = i * 2.4f + 0.6f * q; card(m, i % 2 == 0 ? CHIPS + i : PUFF, cos(a) * (0.6f + 1.4f * q) * p, G + (0.06f + 0.10f * sin(3.1416f * q)) * p, sin(a) * (0.6f + 1.4f * q) * p, 0.13f * p, i + t * 0.04f, alpha(ash(0.2f + 0.4f * rnd(i, 42)), smooth(q * 5) * (1 - q) * hide * (1 - end))); }
        air(m, t, 0, 0.5f, 0, smooth(t / 6) * (1 - 0.65f * hide) * (1 - end), 51);
    }

    /** The moment it is laid, to be seen from afar: ash comes down out of the air onto the place and splashes up all round. */
    private static void laid(MagicMesh m, float t, float p) {
        crown(m, 0, G, 0, 1.3f * p, 2.4f * p, 2.6f, t / 15, 13, 61); dust(m, 0, 0, t / 18, 3.2f * p, 0.9f, m.some(12, 6), 63);
        for (int i = 0, n = m.some(9, 5); i < n; i++) { float q = clamp((t + 2 - 0.7f * i) / 7), a = 2.4f * i, on = smooth(q * 5) * smooth((1 - q) * 5), y = 5.5f * (1 - q * q); billow(m, 0.6f * p * cos(a) * (0.4f + q), G + 0.4f + y, 0.6f * p * sin(a) * (0.4f + q), 0.55f, 0.80f, alpha(ash(0.10f + 0.5f * rnd(i, 65)), 0.9f * on)); m.streak(SOFT, true, 0.5f * cos(a + 1), G + 0.3f + y, 0.5f * sin(a + 1), 0, 0.9f, 0, 0.05f, alpha(COAL, 0), alpha(EMBER, on)); }
        chips(m, t, 0, G + 0.6f, 0, t / 24, 2.2f * p, 1.8f, 0.17f, m.some(10, 5), 67);
    }

    /** Somebody has stepped on it. The lines flare, two jaws of ash come up out of the ground and shut on them within two ticks, and ash climbs up and cakes. {@code hold}: it holds on and bites again; without it, one bite and gone (Revelation of the Cowardly). */
    private static void sprung(MagicMesh m, float t, float dur, float p, boolean hold) {
        float shut = ease(clamp((t - 0.5f) / 1.5f)), end = clamp((t - dur + 9) / 9), chew = 0; if (hold) for (int k = 1; k < 4; k++) { float d = t - 19 * k; if (d > -3 && d < 6 && t < dur - 10) chew = d < 0 ? 0.22f * smooth((d + 3) / 3) : 0.22f * (1 - ease(d / 1.2f)); }
        float r = (hold ? 2.15f : 1.7f) * p, e = t - 1.9f, burn = Math.max(clamp(1.3f - e / 14), hold ? 0.45f + 0.2f * sin(t * 0.25f) + chew : 0) * (1 - end), sink = end * end;
        heap(m, 0, 0, 2.5f * p, 0.10f * p, 0.25f, 1 - end, 61); seal(m, 0, 0, 1.75f * p, 1, clamp(1.4f - t / 9), 1 - smooth((t - 10) / 14), 31); lit(m, 3.3f * p, 1, 1 - smooth((t - 6) / 10), 35); m.sign(SOFT, true, 0, G + 0.045f, 0, 0, 1, 0, 3.0f * p, 0, alpha(COAL, 0.9f * clamp(1.2f - t / 8)));
        cake(m, 0, 0, 1.12f * p, hold ? smooth((t - 1.5f) / 7) : 0.7f * smooth((t - 2) / 4), burn, 1 - smooth(end * 1.3f));
        jaws(m, 0, G + 0.62f * r - 1.5f * r * (1 - smooth(t / 1.1f)) - 1.6f * r * sink, 0, r, Math.min(1, 1 - shut + chew + 0.35f * end), 2.90f, true, burn, 1 - smooth((end - 0.55f) / 0.4f));      // it grins at the one who laid it
        if (e > 0) {
            dust(m, 0, 0, e / 15, 3.9f * p, 0.7f * p, m.some(20, 9), 91); chips(m, t, 0, G + 1.2f * p, 0, e / 26, 2.6f * p, 1.7f * p, 0.20f * p, m.some(26, 11), 95); crown(m, 0, G, 0, 1.1f * p, (1.6f + 1.8f * ease(e / 7)) * p, 1.0f * p, e / 9, 15, 99);
            for (int k = 1; k < 4 && hold; k++) { float d = t - 19 * k; if (t < dur - 10) { dust(m, 0, 0, d / 9, 1.9f * p, 0.3f * p, m.some(7, 4), 101 + k * 6); chips(m, t, 0, G + 1.4f * p, 0, d / 16, 1.6f * p, 0.7f * p, 0.13f * p, m.some(4, 2), 103 + k * 6); } }
        }
        clods(m, 0, G + 0.3f * p, 0, e / 16, 2.9f * p, 1.1f * p, 0.030f * p, m.some(12, 6), 111); clods(m, 0, G + 1.3f * p, 0, end, 1.5f * p, 0.4f * p, 0.034f * p, m.some(9, 4), 113);
        if (end > 0) { dust(m, 0, 0, end * 0.8f, 2.6f * p, 0.8f * p, m.some(12, 6), 131); chips(m, t, 0, G + 1.0f * p, 0, end, 1.6f * p, 0.8f * p, 0.18f * p, m.some(8, 4), 133); }
        if (e < 5) m.light(0, G + 0.6f * p, 0, 1.7f * p, EMBER, 0.8f * (1 - clamp(e / 5))); air(m, t, 0, 1, 0, smooth(t / 3) * (1 - end), 141);
    }

    // ------------------------------------------------------------------ Pitfall Trap
    /** While it waits: the ash lid does not quite hold, in three places it trickles away into the ground. */
    private static void trickle(MagicMesh m, float t, float dur, float p) {
        float on = smooth((t - 12) / 5) * (1 - smooth((t - dur + 10) / 10));
        for (int i = 0; i < 3 && on > 0.03f; i++) {
            float a = i * 2.2f + 0.5f, x = 0.95f * p * cos(a), z = 0.95f * p * sin(a), q = frac(t * 0.05f + i * 0.37f); heap(m, x, z, 0.34f * p, 0, 0.95f, 0.75f * on, 501 + i);
            for (int k = 0; k < 4; k++) { float b = k * 1.7f + i, r = 0.55f * p * (1 - frac(q + k * 0.25f)); card(m, CHIPS + k, x + cos(b) * r, G + 0.05f, z + sin(b) * r, 0.05f * p, b + t * 0.1f, alpha(ash(0.2f), on * smooth(r * 6))); }
        }
    }

    /** The lid breaks in. Slabs tip over the edge into a black hole, the ash of the whole place runs after them, and all round the rim teeth come up and lean in over whoever sits in it: a mouth that lies in the ground. {@code dur} long it holds them by the legs; then it boils up and is level again. */
    private static void pit(MagicMesh m, float t, float dur, float p) {
        float open = ease(t / 2.2f), end = clamp((t - dur + 10) / 10), wide = open * (1 - smooth(end)), R = 2.35f * p * wide, on = 1 - smooth((end - 0.6f) / 0.4f);
        heap(m, 0, 0, 2.9f * p * open, 0, 0.30f, on, 511); heap(m, 0, 0, 1.22f * R, 0.01f, 0.80f, on, 513); heap(m, 0, 0, 1.12f * R, 0.02f, 1, on, 515); m.sign(SOFT, true, 0, G + 0.05f, 0, 0, 1, 0, 0.75f * R, 0, alpha(COAL, (0.55f + 0.2f * sin(t * 0.3f)) * on * wide));
        for (int i = 0, n = m.some(20, 9); i < n; i++) {                         // the ash runs in from outside, faster towards the edge, and over it
            float q = frac(t * 0.045f + rnd(i, 521)), a = i * 2.4f + 0.5f * q, r = mix(3.0f, 0.75f, q * q) * p, b = a + 0.10f, l = (0.4f + 1.1f * q) * p, v = smooth(q * 5) * smooth((1 - q) * 5) * wide;
            drawn(m, cos(a) * (r + l), sin(a) * (r + l), cos(b) * r, sin(b) * r, 0.16f * p, 0.1f, 1, 0.055f, ASH, false, alpha(ash(0.05f + 0.35f * rnd(i, 522)), 0.9f * v), i * 5 + 523);
        }
        for (int i = 0; i < 9; i++) {                                            // slabs of the lid, still hanging in it
            float a = TAU * (i + 0.5f * rnd(i, 531)) / 9, k = clamp((t - 0.35f * rnd(i, 532)) / (2 + 3 * rnd(i, 533))), r = mix(1.5f, 0.9f + 0.7f * rnd(i, 534), k) * p, th = (1.1f + 0.4f * rnd(i, 535)) * ease(k);
            PaintFigure.rest(); PaintFigure.bend(2, th, (float) Math.atan2(-cos(a), -sin(a)), 0); CLOD.part(m, 2, cos(a) * r, G + (0.10f - 0.32f * k * k - 0.8f * end) * p, sin(a) * r, 0.16f * p * (0.8f + 0.5f * rnd(i, 536)));
        }
        for (int i = 0; i < 13; i++) {                                           // the teeth round the rim, one is missing
            if (i == 4) continue; float a = TAU * (i + 0.45f * rnd(i, 541)) / 13, up = ease((t - 1.2f - 1.3f * rnd(i, 542)) / 1.8f) * (1 - smooth(end * 1.6f)), bite = 0.95f + 0.22f * smooth(sin(t * 0.33f) * 2), k = (0.11f + 0.08f * rnd(i, 543)) * p * (1.15f - 0.25f * cos(a + 3.14f)); if (up < 0.03f) continue;
            PaintFigure.rest(); PaintFigure.bend(3, bite * up + 0.25f * (rnd(i, 544) - 0.5f), (float) Math.atan2(-cos(a), -sin(a)), 0.3f * (rnd(i, 545) - 0.5f)); CLOD.part(m, 3, cos(a) * 2.25f * p, G + k * (1.5f * up - 2.6f * (1 - up)), sin(a) * 2.25f * p, k);
        }
        cake(m, 0, 0, 1.12f * p, 0.38f * smooth((t - 1) / 4), 0.5f, 1 - smooth(end * 1.3f));
        dust(m, 0, 0, t / 15, 3.6f * p, 0.8f * p, m.some(16, 8), 551); chips(m, t, 0, G + 0.3f, 0, t / 22, 2.4f * p, 1.4f * p, 0.18f * p, m.some(14, 7), 553); clods(m, 0, G + 0.2f, 0, t / 14, 2.6f * p, 0.8f * p, 0.05f * p, m.some(8, 4), 555);
        if (end > 0) { dust(m, 0, 0, end, 2.4f * p, 0.5f * p, m.some(12, 6), 561); chips(m, t, 0, G + 0.1f, 0, end, 1.6f * p, 0.6f * p, 0.14f * p, m.some(6, 3), 563); }
        air(m, t, 0, 1, 0, smooth(t / 3) * (1 - end), 571);
    }

    // ------------------------------------------------------------------ Mine Trap
    /** While it waits: a hump no higher than a molehill that breathes and smokes from its top. */
    private static void mound(MagicMesh m, float t, float dur, float p) {
        float on = smooth((t - 9) / 6) * (1 - smooth((t - dur + 10) / 10)), b = 0.5f + 0.5f * sin(t * 0.22f);
        heap(m, 0, 0, 1.0f * p, (0.20f + 0.05f * b) * p, 0.12f, on, 601); m.light(0, G + 0.2f * p, 0, 0.30f * p, COAL, 0.8f * b * on);
        for (int i = 0; i < 3; i++) { float q = frac(t * 0.022f + i / 3f); card(m, PUFF, 0.12f * sin(t * 0.06f + i * 2), G + (0.3f + 0.9f * q) * p, 0.10f * cos(t * 0.05f + i), (0.08f + 0.16f * q) * p, i * 2 + t * 0.03f, alpha(ash(0.15f + 0.3f * q), 0.7f * smooth(q * 5) * (1 - q) * on)); }
    }

    /** Stepped on: the grin comes up out of the hump, too big for its hole, laughs with its mouth wide open and bursts. Its teeth and lips fly over the whole place, a stalk of dirty ash with fire in it stands up and falls over itself. */
    private static void mine(MagicMesh m, float t, float dur, float p) {
        float bang = 1.8f, up = ease((t + 0.5f) / 1.2f), e = t - bang, b = clamp(e / (dur - bang)), r = 1.6f * p * (0.4f + 0.6f * up) * (1 + 0.35f * clamp(e / 0.7f)), late = 1 - smooth((b - 0.6f) / 0.4f);
        if (e < 1) jaws(m, 0, G + 0.55f * r - 1.4f * r * (1 - up), 0, r, 0.55f + 0.35f * clamp(e + 1), 2.90f, true, 1, 1 - 0.75f * clamp(e / 0.9f));
        if (e <= 0) return;
        heap(m, 0, 0, 3.3f * p * ease(e / 4), 0.03f, 0.75f, late, 611); m.sign(SOFT, true, 0, G + 0.05f, 0, 0, 1, 0, 2.6f * p, 0, alpha(COAL, 1 - smooth(b * 1.5f)));
        for (int i = 0; i < 11; i++) { float a = i * 2.4f + 0.3f, l = (2.2f + 1.7f * rnd(i, 621)) * p; stroke(m, 0.5f * cos(a), 0.5f * sin(a), l * cos(a + 0.12f), l * sin(a + 0.12f), 0.17f * p, 0.1f, ease(e / 3), clamp(1.3f - b * 1.8f), late, 622 + i * 7); }
        for (int o = 0; o < 3 && e < 17; o++) {                                  // the stalk: torn rags of ash that go up, spread and hang over
            float f0 = e / (13 + 2 * o), h = (5.2f - 1.0f * o) * p * ease(e / 5) * (1 - 0.35f * f0 * f0), on = 1 - smooth((f0 - 0.45f) / 0.55f);
            for (int j = 0; j <= 5; j++) for (int i = 0; i <= 10; i++) { int c = i % 10; float f = j / 5f, a = TAU * i / 10 + 0.25f * o + 0.5f * f * (rnd(c, 631) - 0.5f), R = p * (o == 2 ? 0.55f : 1) * (0.55f + 0.35f * (1 - f) + (0.4f + 1.9f * ease(e / 9)) * f * f * (0.6f + 0.7f * rnd(c, 632 + o))), y = h * (f - 0.42f * f * f * f * (0.4f + rnd(c, 635 + o)) * ease(e / 8)); m.node(cos(a) * R, G + 0.03f + y, sin(a) * R, strip(1, i * 0.45f + 0.2f * o), f * 0.9f - t * 0.06f + 0.3f * o, alpha(o == 2 ? blend(HOT, COAL, clamp(f + e / 7)) : ash((o == 0 ? 0.42f : 0.08f) + 0.4f * rnd(c * 5 + j, 638 + o)), on * (j == 5 ? 0 : 1 - 0.55f * f * rnd(c, 641)) * (o == 2 ? 1 - smooth(e / 7) : 1))); }
            m.net(o == 2 ? FLAME : ASH, o == 2, 11);
        }
        clods(m, 0, G + 0.6f * p, 0, e / 22, 4.4f * p, 2.6f * p, 0.085f * p, m.some(18, 9), 651); dust(m, 0, 0, e / 17, 5.0f * p, 1.1f * p, m.some(22, 10), 653); chips(m, t, 0, G + 1, 0, e / 24, 3.8f * p, 2.6f * p, 0.22f * p, m.some(22, 10), 655);
        m.light(0, G + 0.9f * p, 0, 2.6f * p, EMBER, 1 - clamp(e / 5)); air(m, t, 0, 1, 0, smooth(t / 3) * late, 657);
    }

    // ------------------------------------------------------------------ Ash Absorbing Formation
    /** A grin sits in the middle of a great seal and eats. All ash inside the ring crawls towards it in bent lanes, faster and faster; every {@code 20} ticks, when the server drains, it snaps shut, swallows and glows. Low rags of ash go round the rim: shots that come in are caught there. At the end it chokes on itself and falls in. */
    private static void formation(MagicMesh m, float t, float dur, float p) {
        float in = smooth(t / 9), end = clamp((t - dur + 12) / 12), on = 1 - smooth((end - 0.4f) / 0.6f), beat = t % 20, gulp = beat < 1 ? ease(beat) : 1 - smooth((beat - 3) / 6), r = 1.35f * p, live = in * (1 - end);
        heap(m, 0, 0, 4.1f * p * in, 0.05f, 0.48f, 0.8f * on, 701); seal(m, 0, 0, 3.4f * p, smooth(t / 8), (0.25f + 0.75f * gulp) * (1 - end), on, 703);
        for (int i = 0, n = m.some(26, 12); i < n; i++) {                        // the lanes: they all end in the mouth
            float v = 0.028f + 0.012f * rnd(i, 711), q = frac(t * v + rnd(i, 712)), a = i * 2.4f + 1.5f * q, d = mix(4.2f, 0.7f, q * q) * p, l = (0.5f + 1.3f * q) * p, b = a - 0.22f - 0.2f * q, a1 = smooth(q * 5) * smooth((1 - q) * 6) * live;
            drawn(m, cos(b) * (d + l), sin(b) * (d + l), cos(a) * d, sin(a) * d, 0.17f * p, 0.12f, 1, 0.06f + 0.10f * q, ASH, false, alpha(ash(0.05f + 0.35f * rnd(i, 713)), 0.95f * a1), i * 5 + 714); if (i % 3 == 0) m.streak(SOFT, true, cos(a) * d, G + 0.16f, sin(a) * d, -0.5f * cos(a), 0, -0.5f * sin(a), 0.05f, alpha(COAL, 0), alpha(EMBER, a1));
        }
        for (int o = 0; o < 2; o++) {                                            // the rim: rags, with gaps, that go round
            for (int j = 0; j <= 3; j++) for (int i = 0; i <= 26; i++) { int c = i % 26; float f = j / 3f, a = TAU * i / 26 - t * (0.030f + 0.012f * o), h = (0.45f + 1.0f * rnd(c, 721 + o)) * p * live, R = (4.05f - 0.25f * o - 0.35f * f * f) * p; m.node(cos(a + 0.12f * f) * R, G + 0.02f + h * f, sin(a + 0.12f * f) * R, strip(1, i * 0.5f), f * 0.5f + o * 0.3f - t * 0.02f, alpha(ash((o == 0 ? 0.50f : 0.12f) + 0.3f * rnd(c * 3 + j, 723)), live * (rnd(c, 725 + o) < 0.22f ? 0.12f : 1) * (j == 3 ? 0 : 1 - 0.3f * f))); }
            m.net(ASH, false, 27);
        }
        jaws(m, -0.35f * r, G + 0.60f * r - 1.5f * r * (1 - smooth((t - 3) / 5)) - 1.7f * r * end * end, 0, r * (1 + 0.10f * gulp), 0.62f * (1 - gulp) * (1 - 0.3f * end) + 0.05f * sin(t * 0.7f), 2.90f, true, 0.35f + 0.65f * gulp, on);
        if (t > 19 && end == 0) { dust(m, 0, 0, beat / 9, 1.9f * p, 0.4f * p, m.some(6, 3), 731); m.light(0, G + 0.9f * p, 0, 1.5f * p, EMBER, 0.7f * gulp); chips(m, t, -0.6f * p, G + 1.0f * p, 0, beat / 15, 1.5f * p, 0.7f * p, 0.12f * p, m.some(5, 3), 733); }
        dust(m, 0, 0, t / 14, 3.8f * p, 0.5f * p, m.some(14, 7), 741); if (end > 0) { dust(m, 0, 0, end, 3.2f * p, 0.9f * p, m.some(14, 7), 743); clods(m, 0, G + 0.9f * p, 0, end, 1.9f * p, 0.7f * p, 0.05f * p, m.some(10, 5), 745); }
        air(m, t, 0, 1, 0, live, 751);
    }

    // ------------------------------------------------------------------ Counter Trap Magic
    /** The seal under Zora's own feet. It is scratched there in one go, then the ash lies still over it and only its embers breathe; now and then the tips of the teeth come up and go down again. */
    private static void counter(MagicMesh m, float t, float dur, float p) {
        float k = smooth(t / 9), end = clamp((t - dur + 12) / 12), on = 1 - end, calm = smooth((t - 12) / 8), breath = 0.30f + 0.22f * sin(t * 0.16f), peep = (float) Math.pow(clamp(sin(t * 0.09f - 1.0f)), 3) * calm * on;
        heap(m, 0, 0, 4.4f * p * smooth(t / 10), 0.07f * p, 0.50f, 0.75f * on, 201);
        for (int i = 0, n = m.some(14, 7); i < n; i++) {                         // loose ash goes round it, close to the ground, as if something breathed below
            float q = frac(t * 0.011f + rnd(i, 211)), a = i * 2.4f + 1.1f * q, r = mix(5.3f, 2.2f, q) * p, v = smooth(q * 5) * smooth((1 - q) * 4) * smooth(t / 8) * on, b = a + 0.32f;
            drawn(m, cos(a) * r, sin(a) * r, cos(b) * (r - 0.2f * p), sin(b) * (r - 0.2f * p), 0.17f * p, 0.05f, 1, 0.045f + 0.03f * sin(3 * q), ASH, false, alpha(ash(0.22f + 0.4f * rnd(i, 212)), 0.8f * v), i * 5 + 213); if (i % 2 == 0) card(m, i % 4 == 0 ? CHIPS + i : PUFF, cos(b) * r, G + 0.14f * p, sin(b) * r, 0.17f * p, i + t * 0.05f, alpha(ash(0.2f + 0.3f * rnd(i, 214)), 0.8f * v));
        }
        seal(m, 0, 0, 3.75f * p, k, Math.max(1 - calm, breath) * on, on, 221); lit(m, 4.1f * p, smooth((t - 2) / 8), smooth((t - 2) / 3) * (1 - smooth((t - 11) / 6)), 225);
        if (peep > 0.05f) teeth(m, 4.0f * p, 0.8f * peep, 231);
        if (t < 14) { dust(m, 0, 0, t / 14, 3.6f * p, 0.4f * p, m.some(14, 7), 241); chips(m, t, 0, G + 0.1f, 0, t / 22, 2.8f * p, 0.9f * p, 0.14f * p, m.some(8, 4), 243); } if (end > 0) dust(m, 0, 0, end, 3.4f * p, 0.5f * p, m.some(12, 6), 245);
        air(m, t, 6, 1.2f, 0, smooth(t / 6) * on, 251);
    }
    /** Only the tips, standing out of the ground on a hoop. */
    private static void teeth(MagicMesh m, float r, float up, int salt) {
        for (int i = 0; i < 13; i++) { float a = TAU * (i + 0.5f * rnd(i, salt)) / 13, L = 0.62f * r * 0.36f * (0.5f + 0.8f * rnd(i, salt + 1)) * up, w = 0.075f * r, x = cos(a) * r, z = sin(a) * r;
            for (int v = 0; v < 4; v++) { float s = v == 0 || v == 3 ? -1 : 1, h = v < 2 ? 0 : 1; q4[v * 5] = x - sin(a) * w * s - cos(a) * 0.3f * L * h; q4[v * 5 + 1] = G + 0.02f + L * h; q4[v * 5 + 2] = z + cos(a) * w * s - sin(a) * 0.3f * L * h; q4[v * 5 + 3] = 0.875f + 0.11f * s; q4[v * 5 + 4] = 0.748f - 0.244f * h; c4[v] = ash(0.18f + 0.25f * rnd(i, salt + 2) + 0.35f * (1 - h)); } m.face(ASH, false, q4, c4); }
    }

    /** The answer. The grin comes up before him, bites the spell off that was meant for him, swells, and spits it back twice as big, wrapped in ash. Then it falls to dust. */
    private static void answer(MagicMesh m, float t, float dur, float len, float p) {
        float x0 = 2.6f, y0 = -1.05f, open = 3.6f, gone = clamp((t - 6.5f) / 6), th = t < 1.3f ? 1 : t < open ? (1 - ease((t - 1.3f) / 0.7f)) : ease((t - open) / 0.8f), swell = smooth((t - 2) / 1.4f) * (1 - smooth((t - open) / 1.2f)), up = ease((t + 0.4f) / 1.3f), burn = clamp(0.35f + swell - 0.4f * gone), r = 1.30f * p * (0.35f + 0.65f * up) * (1 + 0.12f * swell + 0.03f * sin(t * 9) * swell);
        // the stolen spell goes in
        if (t < 1.8f) { float x = mix(4.6f, x0 + 0.3f, t / 1.8f); m.streak(SOFT, true, x, y0 * t / 1.8f, 0, -0.8f, 0, 0, 0.42f * p, alpha(0xFF8A78C8, 0), alpha(0xFFE8E0FF, 1)); m.light(x, y0 * t / 1.8f, 0, 0.9f * p, 0xFFB8A8F0, 1); }
        float whole = 1 - smooth((gone - 0.05f) / 0.35f), my = y0 + 0.50f * p * th * th - 1.6f * p * (1 - up);      // shut it sits low, so that the middle of the view stays free
        jaws(m, x0 - 0.45f * r, my, 0, r, th, 0, false, burn, whole); lit(m, 4.1f * p * (1 + 0.12f * swell), 1, smooth(t / 1.5f) * (1 - smooth((t - 8) / 8)), 225);
        if (swell > 0) for (int i = 0; i < 12; i++) { float a = i * 2.4f, q = frac(t * 0.5f + rnd(i, 303)), R = r * (0.45f + 0.75f * q); m.streak(SOFT, true, x0 + 0.3f, my + sin(a) * R, cos(a) * R, 0.1f, 0.30f * r * sin(a), 0.30f * r * cos(a), 0.035f * p, alpha(EMBER, 0), alpha(i % 3 == 0 ? 0xFFE8E0FF : HOT, swell * (1 - q))); }      // it hardly fits: light squeezes out between the teeth
        clods(m, x0, y0, 0, gone, 1.7f * p, 0.5f * p, 0.036f * p, m.some(10, 5), 305); clods(m, x0, G, 0, t / 12, 1.8f * p, 0.7f * p, 0.028f * p, m.some(6, 3), 307);
        dust(m, x0, 0, t / 9, 2.4f * p, 0.4f * p, m.some(9, 5), 321); if (gone > 0) { dust(m, x0, 0, gone, 2.6f * p, 1.2f * p, m.some(11, 5), 323); chips(m, t, x0, y0, 0, gone, 1.8f * p, 0.7f * p, 0.17f * p, m.some(9, 5), 325); }
        // and comes back
        float fly = Math.max(1.6f, (len - x0) / 3.6f), k = (t - open - 0.1f) / fly, hit = open + 0.1f + fly, e = t - hit;
        if (k > 0 && e < 3) {
            float head = mix(x0 + 0.4f, len, Math.min(1, k)), y = mix(y0, 0, clamp(k * 2)), l = Math.min(head - x0, 5.2f * p) * (1 - clamp(e / 3)), w = 1.45f * p * smooth(0.35f + k);
            for (int o = 0; o < 3; o++) {                                        // ash wound about it, frayed behind
                for (int j = 0; j <= 5; j++) for (int i = 0; i <= 9; i++) { int c = i % 9; float f = j / 5f, a = TAU * i / 9 + 2.6f * f - t * 0.9f, R = w * (o == 0 ? 1.15f : o == 1 ? 0.85f : 0.72f) * (float) Math.pow(sin(3.1416f * clamp(0.10f + 0.72f * f)), 0.7f) * (0.7f + 0.6f * rnd(c * 3 + j, 331 + o)), L = l * (0.6f + 0.7f * rnd(c, 334 + o)); m.node(head + 0.55f * w - L * f, Math.max(G + 0.05f, y + cos(a) * R), sin(a) * R, strip(1, i * 0.45f), f * 0.8f + t * 0.10f + o * 0.3f, alpha(o == 0 ? ash(0.62f + 0.25f * f) : o == 1 ? ash(0.05f + 0.40f * f) : blend(0xFFE8E0FF, 0xFF8A6AC0, clamp(f * 2)), (o == 2 ? 0.9f : 1) * (1 - 0.8f * f * f) * (1 - clamp(e / 3)))); }
                m.net(o == 2 ? FLAME : ASH, o == 2, 10);
            }
            for (int i = 0; i < 7; i++) { float a = i * 2.4f - t * 0.9f, R = w * (0.75f + 0.35f * rnd(i, 344)), q = 0.15f + 0.9f * rnd(i, 345); PaintFigure.bend(i % 2 == 0 ? 3 : 1, a, t * 0.7f + i, 1.57f); CLOD.part(m, i % 2 == 0 ? 3 : 1, head - q * w, Math.max(G + 0.1f, y + cos(a) * R), sin(a) * R, 0.045f * p * (1 - clamp(e / 3))); }      // teeth it took along
            m.light(head, y, 0, 1.7f * p, 0xFFD9CCFF, 1 - clamp(e / 3)); for (int i = 0, n = m.some(8, 4); i < n; i++) { float q = frac(t * 0.21f + rnd(i, 341)), a = i * 2.4f, R = (0.5f + 0.9f * q) * p; card(m, i % 2 == 0 ? CHIPS + i : PUFF, head - l * q, Math.max(G + 0.1f, y + cos(a) * R), sin(a) * R, (0.18f + 0.22f * q) * p, i + t * 0.2f, alpha(ash(0.1f + 0.6f * rnd(i, 342)), (1 - q) * (1 - clamp(e / 3)))); }
        }
        if (e > 0) {
            float b = e / (dur - hit); dust(m, len, 0, e / 15, 4.2f * p, 2.0f * p, m.some(26, 11), 351); crown(m, len, G + 0.2f, 0, 0.5f * p, (1.0f + 2.6f * ease(e / 6)) * p, 2.3f * p, e / 9, 15, 353); chips(m, t, len, 0, 0, e / 18, 3.0f * p, 1.9f * p, 0.22f * p, m.some(24, 10), 355); heap(m, len, 0, 2.6f * p * ease(e / 4), 0.05f, 0.7f, 1 - smooth((b - 0.6f) / 0.4f), 357);
            clods(m, len, 0, 0, e / 17, 3.6f * p, 1.6f * p, 0.036f * p, m.some(14, 7), 359);
            for (int i = 0; i < 9; i++) { float a = 0.35f * (i - 4) + 0.2f * rnd(i, 361), l = (1.6f + 1.8f * rnd(i, 362)) * p; stroke(m, len + 0.4f * cos(a), 0.4f * sin(a), len + l * cos(a), l * sin(a), 0.13f * p, 0, ease(e / 3), clamp(1.2f - b * 1.7f), 1 - smooth((b - 0.6f) / 0.4f), 363 + i * 7); }      // scratches, all pointing away from Zora
            m.light(len, 0, 0, 2.2f * p, EMBER, 1 - clamp(e / 5));
        }
        air(m, t, 8, -0.2f, 0, smooth(t / 2) * (1 - smooth((t - dur + 7) / 7)), 371);
    }

    // ------------------------------------------------------------------ Revelation of the Cowardly
    /** A sweep of the hand, and a low front of ash rolls out over the ground. Where a trap lies the ash catches, its seal stands there in embers and it snaps its teeth once. Then the three seals crawl home to Zora and slip under his feet. */
    private static void reveal(MagicMesh m, float t, float dur, float r) {
        float out = ease(t / 15), R = mix(0.8f, r, out), on = 1 - smooth((t - 10) / 5.5f), end = smooth((t - dur + 7) / 7);
        for (int o = 0; o < 2 && on > 0; o++) {                                  // the front: a breaking roll, not a wall
            for (int j = 0; j <= 4; j++) for (int i = 0; i <= 32; i++) { int c = i % 32; float f = j / 4f, g = 0.55f + 0.75f * rnd(c, 401 + o), a = TAU * i / 32, h = (0.40f + 0.055f * r) * g * sin(3.1416f * Math.min(1, f * 1.25f)) * (o == 0 ? 1 : 0.7f) * smooth(t / 3), back = (1 - f) * (0.9f + 0.10f * r) * (o == 0 ? 1 : 0.7f), q = R * (0.93f + 0.09f * rnd(c, 403)) - back + 0.5f * f * g; m.node(cos(a) * q, G + 0.03f + h, sin(a) * q, strip(o == 0 ? 0 : 1, i * 0.8f), f * 0.45f + t * 0.03f, alpha(ash((o == 0 ? 0.42f : 0.10f) + 0.35f * rnd(c * 3 + j, 405) + 0.35f * (1 - f)), on * (j == 0 ? 0 : j == 1 ? 0.55f : 1))); }
            m.net(ASH, false, 33);
        }
        for (int i = 0, n = m.some(34, 14); i < n && on > 0; i++) { float a = TAU * (i + rnd(i, 411)) / n; card(m, i % 5 == 0 ? CHIPS + i : PUFF, cos(a) * (R - 0.6f * rnd(i, 415)), G + 0.30f + 0.8f * rnd(i, 412), sin(a) * (R - 0.6f * rnd(i, 415)), i % 5 == 0 ? 0.3f : 0.55f + 0.65f * rnd(i, 413), i + t * 0.15f, alpha(ash(0.10f + 0.45f * rnd(i, 414)), 0.9f * on)); }
        for (int i = 0, n = m.some(16, 8); i < n; i++) { float a = i * 2.4f, l = R * (0.35f + 0.5f * rnd(i, 421)), k = clamp(1.6f - (t - 4) / (10 + 14 * rnd(i, 422))); drawn(m, cos(a) * l * 0.55f, sin(a) * l * 0.55f, cos(a + 0.1f) * l, sin(a + 0.1f) * l, 0.13f, 0.9f * (rnd(i, 423) - 0.5f), 1, 0.04f, ASH, false, alpha(ash(0.35f + 0.4f * rnd(i, 424)), 0.7f * smooth(t / 3) * smooth(k)), i * 5 + 425); }      // what stays lying behind it
        for (int i = 0; i < 3; i++) {                                            // the hidden ones
            float a = (i - 1) * 0.62f + 0.12f, d = (0.30f + 0.11f * ((i * 2) % 3)) * r, seen = t - 15 * (1 - (float) Math.cbrt(Math.max(0, 1 - d / r))) - 1, home = smooth((t - 21 - 5 * i) / 9), l = mix(d, 0.2f, home * home), x = cos(a) * l, z = sin(a) * l, k = clamp(seen / 3), size = mix(1.25f, 0.42f, home);
            if (seen <= 0 || home >= 1) continue; heap(m, x, z, size * 1.6f, 0.08f, 0.45f, 0.8f * k, 431 + i); seal(m, x, z, size, 1, 1.0f - 0.2f * home, k, 441 + i * 40); m.sign(SOFT, true, x, G + 0.05f, z, 0, 1, 0, size * 2, 0, alpha(COAL, 0.75f * k)); if (seen < 8) chips(m, t, x, G + 0.1f, z, seen / 14, 0.9f, 0.9f, 0.13f, m.some(5, 3), 445 + i);
            float up = ease((t - 12.5f - 5 * i) / 2.2f) * (1 - smooth((t - 20 - 5 * i) / 3)), snap = ease((t - 16.2f - 5 * i) / 0.9f);      // and each one shows its teeth once, one after the other
            if (up > 0.03f) jaws(m, x, G + 0.70f * size - 1.7f * size * (1 - up), z, 1.1f * size, 0.75f * (1 - snap), 3.1416f - a, false, 1, 1);
            if (home > 0) for (int g = 0; g < 4; g++) { float q = l + 0.5f + 0.45f * g; if (q < d) card(m, PUFF, cos(a) * q, G + 0.16f, sin(a) * q, 0.24f + 0.05f * g, g + t * 0.1f, alpha(ash(0.1f + 0.12f * g), 0.8f - 0.18f * g)); }
            for (int g = 0; g < 4; g++) { float q = frac(t * 0.06f + 0.25f * g + i * 0.3f); m.streak(SOFT, true, x + 0.6f * size * cos(g * 2.1f), G + 1.3f * q, z + 0.6f * size * sin(g * 2.1f), 0.02f, 0.18f, 0, 0.025f, alpha(COAL, 0), alpha(EMBER, k * (1 - q))); }
        }
        if (t < 10) dust(m, 0, 0, t / 10, 2.6f, 0.4f, m.some(10, 5), 451); float ring = clamp((t - 29) / 9); if (ring > 0 && ring < 1) { seal(m, 0, 0, 0.9f, 1, 1 - ring, 1 - ring, 453); dust(m, 0, 0, ring, 1.6f, 0.2f, m.some(6, 3), 455); }
        air(m, t, 6, 1.2f, 0, smooth(t / 4) * (1 - end), 461);
    }

    // ================================================================== the basic pages: what is left after a fire. No seal, no grin
    /** Something that has kept its form and now falls in: from the top down, sinking, its pieces rolling away. The joints are bent before. {@code k} 0 whole .. 1 gone. */
    private static void fallIn(MagicMesh m, PaintFigure f, float x, float z, float yaw, float size, float up, float k, int salt) {
        if (k < 1) f.draw(m, x, G - 2.05f * size * (1 - up) - 0.35f * size * k * k, z, 0.0625f * size, yaw, -0.10f * k, 2.05f * size * (1 - up) + 0.35f * size * k * k, k <= 0 ? 99 : 2.5f * size * (1 - smooth(k * 0.95f)), 0.30f, k < 0.03f ? -1 : alpha(0xFFFFFFFF, 0.92f - 0.45f * k));
        if (k <= 0) return; float h = 2.0f * size * (1 - smooth(k * 0.95f));
        clods(m, x, G + 1.5f * size, z, k, 1.0f * size, 0.10f, 0.030f * size, m.some(9, 5), salt); chips(m, k * 20, x, G + h, z, k, 1.2f * size, 0.9f * size, 0.15f * size, m.some(9, 5), salt + 7); dust(m, x, z, k, 1.8f * size, 0.5f * size, m.some(8, 4), salt + 15); heap(m, x, z, 0.95f * size * smooth(k * 1.4f), 0.22f * size, 0.22f, 1 - smooth((k - 0.8f) / 0.2f), salt + 21);
        for (int i = 0; i < 9; i++) { float q = frac(k * 2.2f + rnd(i, salt + 23)), a = i * 2.4f; card(m, i % 3 == 0 ? GRAINS : PUFF, x + 0.32f * size * cos(a), G + h * (1 - q * q), z + 0.32f * size * sin(a), (0.14f + 0.14f * q) * size, i + q, alpha(ash(0.12f + 0.4f * rnd(i, salt + 24)), 0.9f * smooth(q * 6) * smooth((1 - q) * 3) * smooth((1 - k) * 5))); }      // it runs down inside itself
        m.light(x, G + 0.6f * h, z, 0.75f * size, EMBER, 0.8f * smooth(k * 6) * (1 - smooth(k * 1.6f)));
    }

    // ------------------------------------------------------------------ Ash Bullets
    /** Six cinders flung out of the open hand. They fall apart while they fly and drag long, sinking tails of ash; the fire shows where they break. */
    private static void bullets(MagicMesh m, float t, float dur, float len, float p) {
        for (int i = 0; i < 6; i++) {
            float d = 1.8f * t, sy = 0.10f * (rnd(i, 701) - 0.5f), sz = 0.15f * ((i % 3 - 1) * 0.50f + 0.25f * (rnd(i, 702) - 0.5f)), last = len - 1.5f * rnd(i, 703), on = 1 - smooth((d - last + 2) / 2); sy = (i / 3 - 0.5f) * 0.05f + 0.6f * sy + 0.012f * (i % 3 - 1); sz += 0.018f * (i / 3 - 0.5f) + 0.03f * (rnd(i, 704) - 0.5f); boolean own = Math.abs(m.eye(0)) < 1 && Math.abs(m.eye(2)) < 1;
            for (int j = 13; j >= 0; j--) {                                      // the tail: torn, broader and lower the older it is
                float x = Math.min(d, last) - 0.42f * j - 0.25f * rnd(j + i * 20, 705), old = (d - x) / 1.8f, a = smooth((x - (own ? 2.2f : 0.5f)) * 1.5f) * (1 - smooth(old / 8)) * (1 - smooth((t - dur + 3) / 3)); if (a < 0.03f) continue; float h = clamp(1 - x / 3);
                float y = x * sy + hy * h - 0.030f * old * old + 0.05f * old * (rnd(j, 706 + i) - 0.5f), z = x * sz + hz * h + 0.07f * old * (rnd(j, 707 + i) - 0.5f); card(m, j % 3 == 1 ? CHIPS + j + i : j % 3 == 2 ? GRAINS : PUFF, x, Math.max(G + 0.05f, y), z, p * (0.13f + 0.075f * old) * (j % 3 == 1 ? 0.8f : 1), j * 2 + i, alpha(ash(0.08f + 0.55f * rnd(j, 708 + i)), 0.95f * a));
            }
            float h = clamp(1 - d / 3), x = Math.max(0.55f, d), y = x * sy + hy * h, z = x * sz + hz * h, k = p * (own ? 0.040f : 0.055f) * (0.70f + 0.6f * rnd(i, 709)) * (1.15f - 0.45f * d / len) * on; if (on < 0.05f) continue;
            for (int s = -1; s <= 1; s += 2) m.streak(SOFT, false, x - 0.2f, y + 0.05f * s * p, z, -(0.8f + 2.4f * clamp(t / 2)) * p, 0, 0, 0.045f * p, alpha(SOOT, 0), alpha(SOOT, 0.85f * on));      // hard dark speed lines
            PaintFigure.bend(4, t * 1.3f + i, i * 2, t * 1.7f); CLOD.part(m, 4, x, y, z, 1.25f * k); PaintFigure.bend(1, t * 1.9f, i, 2); CLOD.part(m, 1, x - 0.16f * p, y + 0.06f * p, z, 0.7f * k);
            m.streak(SOFT, true, x - 0.02f, y, z, -0.55f * p, 0, 0, 0.055f * p, alpha(COAL, 0), alpha(EMBER, 0.9f * on)); m.light(x, y, z, 0.22f * p, EMBER, 0.6f * on);
        }
        float e = t / dur; for (int i = 0; i < 9; i++) { float a = i * 2.4f, o = 0.42f * ease(e * 1.5f); card(m, i % 3 == 0 ? CHIPS + i : PUFF, 0.75f + 0.8f * ease(e) * rnd(i, 711), hy - 0.9f * e * e + sin(a) * o * 0.6f, hz + cos(a) * o * 0.8f + 0.12f, 0.08f + 0.12f * e, a + e, alpha(ash(0.15f + 0.4f * rnd(i, 712)), 0.85f * (1 - smooth((e - 0.4f) / 0.6f)))); }      // what stays behind of the handful
        air(m, t, 6, 0, 0, smooth(t / 2) * (1 - smooth((t - dur + 4) / 4)), 713);
    }

    /** One of them strikes: a dry clap of ash, a dark star of splinters, a clod that breaks. */
    private static void poof(MagicMesh m, float t, float dur, float p) {
        float e = clamp((t + 0.6f) / dur), on = 1 - smooth((e - 0.35f) / 0.6f), o = ease(e * 1.6f);
        for (int i = 0; i < 11; i++) { float a = i * 2.4f, b = 1.6f * (rnd(i, 721) - 0.5f), c = cos(b), l = p * o * (0.35f + 0.45f * rnd(i, 722)); card(m, i % 4 == 3 ? GRAINS : PUFF, -0.25f * l + l * c * cos(a) * 0.5f, l * sin(b) - 0.7f * p * e * e, l * c * sin(a), p * (0.12f + 0.20f * e) * (0.7f + 0.6f * rnd(i, 723)), i + e, alpha(ash(0.08f + 0.5f * rnd(i, 724)), 0.95f * on)); }
        for (int i = 0; i < 9; i++) { float a = TAU * (i + 0.7f * rnd(i, 725)) / 9, l = p * (0.4f + 0.7f * rnd(i, 726)) * ease(e * 3); m.streak(SOFT, false, -0.1f, l * sin(a), l * cos(a), -0.12f * p, 0.30f * p * sin(a), 0.30f * p * cos(a), 0.022f * p, alpha(SOOT, 0), alpha(i % 3 == 0 ? BONE : SOOT, 1 - smooth(e * 2.6f))); }
        for (int i = 0; i < 5; i++) { float a = i * 1.3f + 0.4f, q = e * 1.1f; PaintFigure.bend(i % 4, i + e * 8, i * 2, e * 9); CLOD.part(m, i % 4, -0.5f * p * q, 0.5f * p * sin(a) * q + 0.4f * q - 1.9f * q * q, 0.6f * p * cos(a) * q, 0.022f * p * on); }
        m.light(0, 0, 0, 0.55f * p, EMBER, 1 - smooth(e * 3));
    }

    // ------------------------------------------------------------------ Ash Cloud
    /** The floor of ash jumps up all round, rolls out low and torn, hangs, and then does what ash does: it comes down and lies. Whoever stands in it looks out over it and through it, the others see only grey. */
    private static void cloud(MagicMesh m, float t, float dur, float p) {
        float out = ease(t / 9), down = smooth((t - dur + 34) / 30), gone = smooth((t - dur + 9) / 9); boolean in = Math.hypot(m.eye(0), m.eye(2)) < 4.3f * p && m.eye(1) < 2.4f;
        for (int i = 0, n = m.some(16, 9); i < n; i++) { float a = i * 2.4f, q = 4.4f * p * out * (float) Math.sqrt((i + 0.5f) / n); if (in && Math.hypot(cos(a) * q - m.eye(0), sin(a) * q - m.eye(2)) < 1.2) continue; billow(m, cos(a) * q, G + 0.22f * p, sin(a) * q, 1.35f * p, 0.42f * p, alpha(ash(0.55f + 0.35f * rnd(i, 731)), 1 - gone)); }
        for (int i = 0, n = m.some(64, 30); i < n; i++) {                        // the body of it: long torn banks over each other in four storeys, all dragged one way, like what rolls out of a falling house
            int k = i % 4; float q = frac(rnd(i, 741) + t * (0.004f + 0.0015f * k)), along = (q - 0.5f) * 6.8f, across = (rnd(i, 742) * 2 - 1) * 3.5f * (float) Math.sqrt(Math.max(0, 1 - along * along / 14)), full = clamp(1.05f - (along + 1.4f) * (along + 1.4f) / 26 - across * across / 20);
            float hw = (2.05f - 0.24f * k) * (0.70f + 0.55f * rnd(i, 743)) * p * (0.35f + 0.65f * out), hh = hw * (0.40f + 0.12f * rnd(i, 744)) * (1 - 0.5f * down), y = G + 0.55f * hh + (0.10f + 0.80f * k) * full * p * (1 + 0.7f * sin(3.14f * clamp(t / 9)) * rnd(i, 745)) * smooth(t / 5) * (1 - 0.9f * down) + 0.05f * sin(t * 0.07f + i * 3), x = (0.86f * along - 0.5f * across) * p * out, z = (0.5f * along + 0.86f * across) * p * out;
            float on = smooth(q * 7) * smooth((1 - q) * 7) * smooth(t * 1.5f - 0.6f * rnd(i, 746)) * (1 - smooth((down - 0.35f - 0.5f * rnd(i, 747)) / 0.25f)); if (on < 0.03f) continue; if (in) { float near = (float) Math.hypot(x - m.eye(0), z - m.eye(2)); hh *= 0.8f; y = Math.min(y, m.eye(1) - 0.75f * hh - 0.45f - 0.05f * near); }
            bank(m, i % 3, x, y, z, hw, hh, 0.10f * (rnd(i, 748) - 0.5f), alpha(ash(0.84f - 0.14f * k + 0.34f * (rnd(i, 749) - 0.5f)), on));
            if (i % 3 == 0) { float g = smooth(1.4f * sin(t * 0.11f + i * 1.7f) - 0.1f), l = Math.max(0.1f, (float) Math.hypot(m.eye(0) - x, m.eye(2) - z)); if (g > 0.03f) bank(m, 3, x + 0.10f * (m.eye(0) - x) / l, y - 0.12f * hh, z + 0.10f * (m.eye(2) - z) / l, (0.30f + 0.35f * rnd(i, 758)) * hw, 0.55f * hh, 0.25f * (rnd(i, 759) - 0.5f), alpha(blend(COAL, EMBER, 0.75f * g), 0.95f * g * on * (1 - down))); }      // a seam tears open and shuts again
            float f = frac(t * 0.05f + rnd(i, 750)); card(m, i % 2 == 0 ? GRAINS : CHIPS + i, x + 0.8f * hw * (rnd(i, 756) - 0.5f) + 0.3f * f, y - 0.7f * hh - 0.8f * f * f * p, z, (i % 2 == 0 ? 0.34f : 0.12f) * p, i, alpha(ash(0.30f + 0.4f * rnd(i, 757)), on * smooth(f * 5) * smooth((1 - f) * 3)));      // it drops out of its lower edge
        }
        for (int i = 0, n = m.some(46, 18); i < n; i++) {                        // flakes come down all the time, some still have fire in their edge
            float q = frac(t * (0.018f + 0.014f * rnd(i, 751)) + rnd(i, 752)), a = i * 2.4f, d = 4.6f * p * (float) Math.sqrt(rnd(i, 753)) * out, x = cos(a) * d + 0.25f * sin(t * 0.13f + i), z = sin(a) * d, y = G + (3.2f * (1 - q) + 0.05f) * p, on = smooth(q * 6) * smooth((1 - q) * 9) * smooth(t / 6) * (1 - gone);
            card(m, CHIPS + i, x, y, z, (0.08f + 0.10f * rnd(i, 754)) * p, i + t * 0.07f, alpha(ash(0.05f + 0.7f * rnd(i, 755)), on)); if (i % 5 == 0) m.streak(SOFT, true, x, y, z, 0.03f, 0.10f, 0, 0.025f, alpha(COAL, 0), alpha(EMBER, 0.8f * on));
        }
        crown(m, 0, G, 0, 0.8f * p, (1.4f + 3.8f * out) * p, 1.5f * p, t / 13, 17, 761); clods(m, 0, G + 0.3f, 0, t / 20, 3.4f * p, 1.1f * p, 0.045f * p, m.some(10, 5), 763); if (down > 0) roll(m, 0, 0, down, 5.0f * p, 0.7f * p, m.some(20, 9), 765);
        air(m, t, 6, 1.5f, 0, smooth(t / 4) * (1 - gone), 767);
    }

    /** The heap that stayed behind under the cloud, stepped into: it had fire in it. */
    private static void heapSprung(MagicMesh m, float t, float dur, float p) {
        float end = clamp((t - dur + 8) / 8), up = ease(t / 1.6f);
        heap(m, 0, 0, 2.3f * p * up, 0.10f, 0.6f, 1 - smooth(end), 771); m.sign(SOFT, true, 0, G + 0.05f, 0, 0, 1, 0, 2.4f * p, 0, alpha(COAL, 1 - smooth(t / 12)));
        for (int i = 0; i < 7; i++) { float a = i * 2.4f, l = (1.5f + 0.9f * rnd(i, 772)) * p; stroke(m, 0.3f * cos(a), 0.3f * sin(a), l * cos(a + 0.15f), l * sin(a + 0.15f), 0.13f * p, 0.1f, ease(t / 2), clamp(1.3f - t / 9), 1 - end, 773 + i * 5); }
        for (int i = 0; i < 9; i++) { float a = TAU * (i + 0.5f * rnd(i, 781)) / 9, k = (0.10f + 0.08f * rnd(i, 782)) * p, g = ease((t - 0.8f * rnd(i, 783)) / 1.4f) * (1 - smooth(end * 1.5f)); if (g < 0.05f) continue; PaintFigure.bend(1, 0.5f + 0.4f * rnd(i, 784), (float) Math.atan2(cos(a), sin(a)), 0.4f * (rnd(i, 785) - 0.5f)); CLOD.part(m, 1, 0.75f * p * cos(a), G + k * (2.6f * g - 2.4f * (1 - g)), 0.75f * p * sin(a), k); }      // charred stumps, splayed outwards
        cake(m, 0, 0, 1.12f * p, 0.7f * smooth((t - 0.5f) / 4), clamp(1.2f - t / 14), 1 - smooth(end * 1.3f)); crown(m, 0, G, 0, 0.5f * p, (0.9f + 1.6f * ease(t / 6)) * p, 1.7f * p, t / 11, 13, 787); clods(m, 0, G + 0.4f, 0, t / 17, 2.4f * p, 1.4f * p, 0.040f * p, m.some(10, 5), 789); chips(m, t, 0, G + 0.6f, 0, t / 21, 2.0f * p, 1.7f * p, 0.18f * p, m.some(12, 6), 791); roll(m, 0, 0, t / 16, 3.4f * p, 1.0f * p, m.some(14, 7), 793); m.light(0, G + 0.6f, 0, 1.5f * p, EMBER, 1 - clamp(t / 5)); air(m, t, 0, 1, 0, 1 - end, 795);
    }

    // ------------------------------------------------------------------ Ash Shroud
    /** The ash of the ground crawls to him and climbs him, falls off again, and the armour the mod already has is left standing. While it lasts he drags a long torn train of ash that keeps falling apart and growing back. */
    private static void shroud(MagicMesh m, float t, float dur, float p) {
        float end = smooth((t - dur + 14) / 14), sink = smooth((t - 7) / 7), g0 = G; boolean own = Math.hypot(m.eye(0), m.eye(2)) < 0.8f;
        if (sink < 1) { G = g0 + 1.25f * sink; lit(m, mix(1.7f, 0.25f, sink) * p, ease(t / 6), 1 - smooth((sink - 0.75f) / 0.25f), 901); G = g0; }      // the circle of the trap closes in, goes up him and sinks into his body
        m.light(0, G + 1.25f, 0, 1.0f * p, HOT, smooth((t - 10) / 3) * (1 - smooth((t - 14) / 8)));
        for (int i = 0, n = m.some(40, 20); i < n; i++) {                        // ash creeps in from all sides and winds up him, then a thin veil of it goes round him
            float q = frac(t * 0.030f + rnd(i, 911)), in = smooth(t / 9 - 0.5f * rnd(i, 912)), a = i * 2.4f + 2.6f * q + 0.05f * t, d = mix(3.0f, 0.72f + 0.30f * rnd(i, 913), in) * p, y = G + (0.12f + 2.0f * q * in), v = smooth(t * 0.5f) * smooth(q * 5) * smooth((1 - q) * 4) * (1 - end) * (t < 16 ? 1 : 0.62f); if (v < 0.03f || own && y > G + 1.0f && cos(a) > 0) continue;
            billow(m, cos(a) * d, y, sin(a) * d, (0.34f + 0.22f * rnd(i, 914)) * p, (0.24f + 0.10f * q) * p, alpha(ash(0.62f - 0.45f * rnd(i, 915)), v)); if (i % 3 == 0) card(m, CHIPS + i, 1.1f * cos(a) * d, y + 0.1f, 1.1f * sin(a) * d, 0.09f * p, i + t * 0.08f, alpha(ash(0.1f + 0.6f * rnd(i, 916)), v)); if (i % 5 == 0) m.sprite(SOFT, true, cos(a) * d, y, sin(a) * d, 0.05f, 0, alpha(EMBER, v));
        }
        if (t > 12) chips(m, t, 0, G + 1.1f, 0, (t - 12) / 22, 1.7f * p, 0.9f * p, 0.15f * p, m.some(12, 6), 933); if (end > 0) dust(m, 0, 0, end, 2.0f * p, 0.7f * p, m.some(10, 5), 937);
        air(m, t, 6, 1.5f, 0, smooth(t / 6) * (1 - end), 943);
    }

    // ------------------------------------------------------------------ Ash Soldiers
    /** One soldier: a heap swells, a burnt-out body gets up out of it with fire behind its ribs. It limps, it strikes, and at the end it remembers what it is and falls in. */
    private static void soldier(MagicMesh m, float t, float dur, PaintFigure f, float p, int salt) {
        float up = ease((t - 1) / 10), end = clamp((t - dur + 20) / 18), b = t * 0.62f + salt, hit = clamp(1 - (struck - 1.4f) / 13), blow = struck < 1.4f ? ease(struck / 1.4f) : 1;
        boolean pike = f == PIKE; float arm = mix(mix(-0.35f, pike ? -1.0f : -2.5f, ready), pike ? -1.45f : -0.45f, struck < 14.4f ? blow * smooth(hit * 1.4f) : 0), lunge = struck < 14.4f ? blow * smooth(hit * 1.4f) : 0, bow = (1 - up) * 1.1f + 0.7f * end;
        PaintFigure.rest(); PaintFigure.bend(1, 0.62f * walk * sin(b) - 0.35f * lunge, 0, 0); PaintFigure.bend(2, -0.50f * walk * sin(b) + 0.40f * lunge, 0, 0); PaintFigure.bend(3, 0.10f + 0.10f * walk + bow + 0.30f * lunge, (pike ? -0.25f : 0.30f) * ready * (1 - 2 * lunge), 0.05f * walk * sin(b)); PaintFigure.bend(4, 0.12f * sin(t * 0.09f + salt) - 0.6f * bow, 0.22f * sin(t * 0.05f + salt), pike ? 0.18f : -0.06f); PaintFigure.bend(5, arm - 0.10f * walk * sin(b), 0, pike ? 0.05f : 0.12f + 0.25f * ready); PaintFigure.bend(6, 0.45f * walk * sin(b) - 0.25f * ready, 0, -0.14f);
        fallIn(m, f, (pike ? 0.45f : 0.30f) * lunge * p, 0, 1.5708f, p, up, end, salt + 10);
        heap(m, 0, 0, (1.05f - 0.35f * walk) * p * smooth(t / 5) * (1 - end), (0.50f * (1 - smooth((t - 4) / 9)) + 0.05f) * p, 0.20f, 1 - end, salt + 31);
        for (int i = 0; i < 9; i++) { float q = frac(t * 0.035f + rnd(i, salt + 33)), a = i * 2.4f, y = G + (1.75f * (1 - q) + 0.05f) * p * up; card(m, i % 3 == 0 ? PUFF : CHIPS + i, (0.25f + 0.25f * q) * cos(a) - 0.5f * walk * q, y, (0.32f + 0.2f * q) * sin(a), 0.07f + 0.05f * rnd(i, salt + 34) + (i % 3 == 0 ? 0.08f * q : 0), i + t * 0.08f, alpha(ash(0.1f + 0.5f * rnd(i, salt + 35)), smooth(q * 6) * smooth((1 - q) * 4) * up * (1 - end))); }      // it never stops shedding
        dust(m, 0, 0, t / 15, 2.0f * p, 0.6f * p, m.some(11, 5), salt + 36); chips(m, t, 0, G + 0.5f, 0, t / 24, 1.2f * p, 1.3f * p, 0.14f * p, m.some(8, 4), salt + 38); clods(m, 0, G + 0.3f, 0, t / 18, 1.3f * p, 0.7f * p, 0.030f * p, m.some(6, 3), salt + 40);
        if (struck < 9) { float e = struck / 9, x = pike ? 2.15f : 1.55f, y = G + (pike ? 1.35f : 0.75f); for (int i = 0; i < 6; i++) { float a = i * 2.4f; card(m, i % 2 == 0 ? PUFF : CHIPS + i, x + 0.3f * ease(e) * cos(a), y + 0.45f * ease(e) * sin(a) - 0.5f * e * e, 0.40f - 0.5f * ease(e) * cos(a * 1.7f), 0.12f + 0.16f * e, i + e, alpha(ash(0.1f + 0.45f * rnd(i, salt + 42)), 0.9f * (1 - smooth(e)))); } m.light(x, y, 0.35f, 0.4f, COAL, 1 - smooth(e * 2.5f)); if (!pike && struck < 3.5f) for (int j = 0; j <= 7; j++) { float a = 1.45f - 2.0f * j / 7f * ease(struck / 1.2f); for (int s = 0; s < 2; s++) { float R = 1.45f - 0.55f * s * sin(3.14f * j / 7f); m.node(0.25f + R * cos(a), G + 1.25f + R * sin(a), 0.40f, strip(1, 0.1f + 0.35f * s), j * 0.12f, alpha(ash(0.75f - 0.6f * s), (1 - smooth((struck - 1) / 2.5f)) * smooth(j * 0.5f))); } if (j == 7) m.net(ASH, false, 2); } }
    }

    // ------------------------------------------------------------------ Cursed Ash
    /** Three pulls, at 1, 5 and 9: how hard he pulls now. */
    private static float pull(float t) { float g = 0; for (int k = 0; k < 3; k++) { float e = t - 1 - 4 * k; if (e > 0) g = Math.max(g, smooth(e / 0.8f) * (1 - smooth((e - 0.8f) / 2.7f))); } return g; }

    /** He closes his hand and pulls, three times: what is burnt off the foe comes to him as a broad scarf that bulges at every pull, and the hand that takes it turns to charcoal. */
    private static void cursed(MagicMesh m, float t, float dur, float len, float p) {
        float on = 1 - smooth((t - dur + 3) / 3), g = pull(t), ran = 0; for (int k = 0; k < 3; k++) ran += ease((t - 1 - 4 * k) / 3.2f); boolean own = Math.abs(m.eye(0)) < 1 && Math.abs(m.eye(2)) < 1; float bow = own ? 1.05f : 0.55f;
        for (int i = 0, n = m.some(44, 22); i < n; i++) {                        // the stream: dust torn out of the foe and drawn into the hand; every pull runs along it as a bulge
            float f = frac((i + 0.6f * rnd(i, 951)) / n + 0.045f * ran), arc = sin(3.14f * f), x = mix(len - 0.3f, hx + 0.05f, f), y = mix(0.10f, hy, f) - (0.50f - 0.35f * g) * arc * (own ? 1.2f : 0.6f) + 0.16f * sin(t * 0.6f + 9 * f + i), z = mix(0, hz, f) + bow * sin(3.14f * (own ? (float) Math.pow(f, 1.6f) : f)) + 0.14f * cos(7 * i), w = mix(0.95f, own ? 0.20f : 0.34f, f), v = on * clamp(t * 1.6f - 6 * f + 1.5f) * smooth(f * 9) * smooth((1 - f) * 9); if (v < 0.03f) continue;
            for (int k = 0; k < 3; k++) { float d = (f - (t - 1 - 4 * k) / 3.4f) * 5; w *= 1 + 0.6f * Math.max(0, 1 - d * d); }
            billow(m, x, y, z, w, 0.62f * w, alpha(ash((i % 2 == 0 ? 0.82f : 0.30f) + 0.30f * (rnd(i, 953) - 0.5f)), v)); if (i % 4 == 0) glow(m, x, y, z, 0.7f * w, alpha(EMBER, 0.9f * v));
        }
        for (int i = 0, n = m.some(48, 22); i < n; i++) {
            float q = clamp((t + 1.5f - 8 * rnd(i, 961)) / 6), k = q * q * (0.35f + 0.65f * q), a = i * 2.4f + 3 * q, w = 0.75f * (1 - 0.85f * k), x = mix(len - 0.25f, hx + 0.15f, k), y = mix(0.55f - 1.3f * rnd(i, 962), hy, k) - 0.30f * sin(3.14f * k) + 0.5f * sin(3.14f * q) * (1 - k) + w * 0.4f * sin(a), z = mix(0.7f * (rnd(i, 963) - 0.5f), hz, k) + bow * sin(3.14f * k) + w * 0.4f * cos(a), v = smooth(q * 6) * smooth((1 - q) * 7); if (v < 0.03f) continue;
            card(m, CHIPS + i, x, y, z, (0.24f - 0.14f * k) * (0.7f + 0.7f * rnd(i, 964)), a, alpha(ash(0.05f + 0.75f * rnd(i, 965)), v)); if (i % 2 == 0) m.streak(SOFT, true, x, y, z, 0.32f + 0.5f * k, 0.04f, -0.04f, 0.030f, alpha(COAL, 0), alpha(i % 4 == 0 ? HOT : EMBER, 0.9f * v));
        }
        float sx = own ? hx - 0.55f : 0.08f, sy = own ? hy - 0.75f : -0.24f, sz = own ? hz + 0.35f : 0.37f, dx = sx - hx, dy = sy - hy, dz = sz - hz, l = Math.max(0.1f, (float) Math.sqrt(dx * dx + dy * dy + dz * dz)), black = smooth((t - 1) / 5) * (1 - smooth((t - dur + 1.5f) / 1.5f));
        PaintFigure.bend(0, (float) Math.asin(dz / l), 0, (float) Math.atan2(-dx, dy)); if (black > 0.02f) GLOVE.part(m, 0, hx + dx / l * 0.05f, hy + dy / l * 0.05f, hz + dz / l * 0.05f, (own ? 0.050f : 0.053f) * mix(0.70f, 1.06f + 0.06f * g, black));      // coal closes over the hand
        m.light(hx, hy, hz, 0.42f, COAL, (0.4f + 0.6f * g) * on); for (int i = 0; i < 6; i++) { float q = frac(t * 0.13f + 0.17f * i); card(m, CHIPS + i, hx + 0.10f * cos(i * 2.4f), hy - 0.55f * q * q, hz + 0.14f * sin(i * 2.4f), 0.055f, i + 3 * q, alpha(ash(0.5f + 0.08f * i), on * black * (1 - q))); }
        air(m, t, 6, 0, 0, smooth(t / 3) * on, 967);
    }

    /** On the foe: grey from the feet up to the chin. At each pull the crust springs open and shows the fire under it, burnt paper peels off and curls upwards with fire in its edges, then the crust breaks and lies there. */
    private static void mark(MagicMesh m, float t, float dur, float p) {
        float grow = 0.40f + 0.60f * ease(t / 2.5f), breaks = clamp((t - 12.5f) / (dur - 12.5f)), g = pull(t), high = mix(0.7f, 1.95f, ease(t / 5.5f));
        heap(m, 0, 0, 1.6f * p * grow, 0.03f, 0.92f, 1 - smooth((breaks - 0.6f) / 0.4f), 971); for (int i = 0; i < 8; i++) { float a = i * 2.4f, l = (1.0f + 0.9f * rnd(i, 972)) * p; stroke(m, 0.2f * cos(a), 0.2f * sin(a), l * cos(a + 0.2f), l * sin(a + 0.2f), 0.10f * p, 0.12f, ease(t / 3), clamp(1.2f - t / 13), 1 - smooth((breaks - 0.5f) / 0.5f), 973 + i * 5); }
        cake(m, 0, 0, 1.22f * p, 1.1f * grow, clamp(1.1f - t / 16), 1 - smooth(breaks * 1.4f));
        if (breaks < 0.8f) { PaintFigure.rest(); PaintFigure.bend(1, 0.10f + 0.34f * g, 0, 0.05f * g); PaintFigure.bend(2, -0.10f - 0.34f * g, 0, -0.06f * g); CURSE.draw(m, 0, G, 0, 0.0655f * p, 0.25f, 0, 0, high * (1 - smooth(breaks * 1.4f)), 0.20f, breaks < 0.03f ? -1 : alpha(-1, 0.9f - 0.5f * breaks)); }      // up to the chin
        for (int k = 0; k < 3; k++) { float e = (t - 1.4f - 4 * k) / 9; chips(m, t, 0, G + (0.8f + 0.35f * k) * p, 0, e, 1.5f * p, 0.7f * p, 0.17f * p, m.some(8, 4), 985 + 7 * k); }
        m.light(0, G + 1.25f * p, 0, 1.1f * p, EMBER, 0.9f * g); m.sign(SOFT, true, 0, G + 0.05f, 0, 0, 1, 0, 1.9f * p, 0, alpha(COAL, g));
        for (int i = 0, n = m.some(30, 14); i < n; i++) {                        // burnt paper: it lifts at one edge, tears off, turns over and goes up
            float q = clamp((t + 2 - 10 * rnd(i, 981)) / 9), a = i * 2.4f + 1.4f * q, d = (0.38f + 0.75f * q * q) * p, y = G + (0.25f + 1.5f * rnd(i, 982) + 1.9f * q * q) * p, v = smooth(q * 8) * smooth((1 - q) * 4), s = (0.17f + 0.12f * rnd(i, 983)) * p * (1 - 0.35f * q); if (v < 0.03f) continue;
            card(m, CHIPS + i, d * cos(a) - 0.5f * q * q, y, d * sin(a), s * 1.14f, a + 2.5f * q, alpha(blend(EMBER, COAL, q), v)); card(m, CHIPS + i, d * cos(a) - 0.5f * q * q - 0.02f, y, d * sin(a), s, a + 2.5f * q, alpha(ash(0.95f - 0.80f * q * (0.5f + rnd(i, 984))), v));
        }
        if (breaks > 0) { clods(m, 0, G + 1.1f * p, 0, breaks, 1.4f * p, 0.3f * p, 0.036f * p, m.some(14, 7), 991); roll(m, 0, 0, breaks, 2.4f * p, 0.6f * p, m.some(12, 6), 993); }
        for (int i = 0, n = m.some(20, 10); i < n; i++) {                        // it stands in a pillar of its own ash, wider than itself
            float q = frac(t * 0.05f + rnd(i, 996)), a = i * 2.4f + 2.5f * q, d = (0.75f + 0.75f * rnd(i, 997)) * p * (1 - 0.35f * g), v = smooth(t / 3) * smooth(q * 5) * smooth((1 - q) * 3) * (1 - smooth((breaks - 0.5f) / 0.5f)); billow(m, cos(a) * d, G + (0.15f + 2.7f * q) * p, sin(a) * d, (0.45f + 0.35f * q) * p, (0.38f + 0.30f * q) * p, alpha(ash(0.88f - 0.6f * q * rnd(i, 998)), 0.8f * v)); if (i % 4 == 0) glow(m, cos(a) * d, G + (0.15f + 2.7f * q) * p, sin(a) * d, 0.5f * p, alpha(EMBER, v));
        }
        m.light(0, G + 1.0f * p, 0, 1.1f * p, COAL, 0.9f * (1 - smooth(t / 9))); roll(m, 0, 0, t / 12, 3.2f * p, 0.7f * p, m.some(12, 6), 995);
    }

    // ------------------------------------------------------------------ Ash Lash
    private static final float[] lx = new float[15], ly = new float[15], lz = new float[15];
    /** A rope of cinders, thrown over the shoulder onto the line he looks along. All the ash it carries falls out of its bow as a curtain; it cracks at the end, drops, and lies there as a drift. */
    private static void lash(MagicMesh m, float t, float dur, float len, float p) {
        int n = 14, from = Math.abs(m.eye(0)) < 1 && Math.abs(m.eye(2)) < 1 ? 3 : 0; float on = 1 - smooth((t - dur + 6) / 6), px = hx, py = hy, pz = hz;
        for (int i = 0; i <= n; i++) {                                           // the tip comes after the hand
            float s = i / (float) n, th = 1.75f * (1 - smooth((t + 0.5f - 0.75f * s) / 1.15f)) * (0.55f + 0.45f * s), g = Math.max(0, t - 3.0f - 1.6f * (1 - s)), q = 1 - s; if (i > 0) { px += len / n * cos(th) * (1 - (hx / len)); py += len / n * sin(th); }
            lx[i] = px; ly[i] = Math.max(G + 0.10f, py + hy * (q - 1) - 0.11f * g * g + 0.10f * sin(s * 9 - t * 1.4f) * smooth(t / 2) * (1 - smooth(t / 5)) * (1 - q)); lz[i] = hz * q * q + 0.10f * sin(s * 5 + 1) * smooth((t - 3) / 3);
        }
        float land = smooth((t - 6) / 4);
        for (int o = 0; o < 2; o++) {                                            // the curtain
            for (int j = 0; j <= 3; j++) for (int i = 0; i <= n; i++) { float f = j / 3f, s = i / (float) n, fall = (0.5f + 1.5f * rnd(i, 1001 + o)) * smooth((t + 0.6f) / 3.2f) * f * smooth(s * 3), y = Math.max(G + 0.04f, ly[i] - fall - 0.02f); m.node(lx[i] - 0.55f * f * (1 - land) * (0.6f + rnd(i, 1003)), y, lz[i] + (0.05f + 0.5f * f * land) * (o * 2 - 1) * (0.4f + rnd(i, 1005 + o)) - 0.35f * f * (1 - smooth(t / 2)), strip(1, i * 0.5f + o * 0.3f), f * 0.8f - t * 0.10f, alpha(ash((o == 0 ? 0.52f : 0.08f) + 0.30f * rnd(i * 3 + j, 1007)), on * smooth(s * 6) * (j == 3 ? 0 : 1 - 0.45f * f))); }
            m.net(ASH, false, n + 1);
        }
        float hold = 1 - smooth((t - 6.5f) / 4.5f);
        for (int o = 0; o < 2 && hold > 0.03f; o++) { for (int i = 0; i <= n; i++) { float s = i / (float) n, w = p * (0.20f - 0.12f * s) * (0.8f + 0.5f * rnd(i, 1011)) * (i < from ? 0.25f : 1); for (int k = -1; k <= 1; k += 2) m.node(lx[i], ly[i] + (o == 0 ? k * w : 0), lz[i] + (o == 1 ? k * w : 0), strip(0, 0.5f + 0.4f * k), s * 3, alpha(ash(0.62f + 0.3f * rnd(i, 1013)), hold)); } m.net(ASH, false, 2); }
        for (int i = 1; i <= n && hold > 0.03f; i++) { float s = i / (float) n, k = p * (i < from ? 0.030f : 0.074f - 0.036f * s) * (0.75f + 0.6f * rnd(i, 1015)) * hold; PaintFigure.bend(i % 3, i * 1.7f, i * 2.3f + t * 0.1f, i); CLOD.part(m, i % 3, lx[i], ly[i], lz[i], k); if (i < n) m.streak(SOFT, true, lx[i], ly[i], lz[i], lx[i + 1] - lx[i], ly[i + 1] - ly[i], lz[i + 1] - lz[i], 0.07f * p * (1.3f - s), alpha(COAL, 0.3f), alpha(EMBER, 0.95f * (1 - smooth((t - 2) / 4)))); }
        float e = t - 1.4f; if (e > 0) {                                          // the crack
            for (int i = 0; i < 12; i++) { float a = TAU * (i + 0.7f * rnd(i, 1021)) / 12, l = p * (0.35f + 1.0f * rnd(i, 1022)) * ease(e / 2.5f); m.streak(SOFT, false, len - 0.1f, l * sin(a), l * cos(a), 0.25f, 0.45f * p * sin(a), 0.45f * p * cos(a), 0.030f * p, alpha(SOOT, 0), alpha(i % 3 == 0 ? BONE : SOOT, 1 - smooth(e / 4))); }
            for (int i = 0; i < 12; i++) { float a = i * 2.4f, q = clamp(e / 12), l = p * (0.3f + 0.7f * rnd(i, 1023)) * ease(q * 1.8f); card(m, i % 4 == 3 ? GRAINS : PUFF, len + 0.3f * l * cos(a * 1.7f), l * sin(a) * 0.8f - 1.1f * q * q, l * cos(a), p * (0.14f + 0.24f * q), i + q, alpha(ash(0.08f + 0.5f * rnd(i, 1024)), 0.95f * (1 - smooth((q - 0.3f) / 0.65f)))); }
            clods(m, len, 0, 0, e / 13, 1.4f * p, 0.4f * p, 0.040f * p, m.some(9, 5), 1025); chips(m, t, len, 0.1f, 0, e / 15, 1.4f * p, 0.8f * p, 0.17f * p, m.some(10, 5), 1027); m.light(len, 0, 0, 0.9f * p, EMBER, 1 - clamp(e / 4)); }
        for (int i = 0; i < 7; i++) { float x = len * (0.20f + 0.125f * i + 0.07f * rnd(i, 1035)), k = smooth((t - 5 - 0.4f * (6 - i)) / 4); heap(m, x, 0.5f * (rnd(i, 1036) - 0.5f), (0.34f + 0.62f * rnd(i, 1037)) * p * k, (0.05f + 0.10f * rnd(i, 1038)) * p, 0.34f + 0.34f * rnd(i, 1039), on, 1031 + i); if (i > 4) continue; card(m, PUFF, x + 0.4f, G + 0.20f + 0.25f * k, 0.5f * (i % 2 * 2 - 1) * k, 0.34f * p * (0.5f + 0.5f * k), i + t * 0.05f, alpha(ash(0.15f + 0.08f * i), 0.8f * k * (1 - smooth((t - 9) / 6)))); }
        air(m, t, 6, 0, 0, smooth(t / 2) * on, 1041);
    }

    // ------------------------------------------------------------------ Ash Step
    /** He was never there: what stands at the old place is a hollow cast of him in the middle of a stride, and it falls in. Low ash and burning footprints run to where he is now, the last flakes settle on him. */
    private static void step(MagicMesh m, float t, float dur, float len, float p) {
        float on = 1 - smooth((t - dur + 4) / 4), run = ease(t / 4), k = clamp((t - 1.0f) / (dur - 1.5f));
        PaintFigure.rest(); PaintFigure.bend(1, -0.85f, 0, 0); PaintFigure.bend(2, 0.75f, 0, 0); PaintFigure.bend(3, 0.30f, 0, 0); PaintFigure.bend(4, -0.15f, 0, 0); PaintFigure.bend(5, 0.95f, 0, 0.1f); PaintFigure.bend(6, -1.05f, 0, -0.1f); fallIn(m, HUSK, 0, 0, 1.5708f, 0.94f, 1, k, 1101);
        for (int o = -1; o <= 1; o += 2) {                                       // two low torn waves beside the way, thrown up by the running and falling back
            for (int j = 0; j <= 3; j++) for (int i = 0; i <= 11; i++) { float f = j / 3f, s = i / 11f, age = clamp((t - 3.0f * s) / 6), h = (0.35f + 0.75f * rnd(i, 1111 + o)) * sin(3.14f * smooth(age)) * p * smooth(s * 6); m.node(0.3f + s * (len - 0.5f) - 0.8f * f, G + 0.03f + h * f, o * (0.30f + 0.45f * age + 0.35f * f * f * (0.5f + rnd(i, 1113))), strip(1, i * 0.5f), f * 0.6f - t * 0.08f, alpha(ash((o < 0 ? 0.40f : 0.10f) + 0.35f * rnd(i * 3 + j, 1115)), on * smooth((run * 1.15f - s) * 8) * (j == 3 ? 0 : 1 - 0.4f * f) * (i == 0 || i == 11 ? 0 : 1))); }
            m.net(ASH, false, 12);
        }
        for (int i = 0; i < 6; i++) { float x = 0.9f + i * (len - 1.5f) / 5.3f, z = 0.20f * (i % 2 * 2 - 1), s = smooth((run * len - x) * 1.5f), hot = 1 - smooth((t - 1 - 0.6f * i) / 7); heap(m, x, z, 0.42f * p * s, 0.02f, 0.9f, on, 1121 + i); m.sign(SOFT, true, x + 0.03f, G + 0.05f, z, 0, 1, 0, 0.34f * p * s, 0, alpha(blend(COAL, EMBER, hot), hot * on)); card(m, PUFF, x - 0.2f, G + 0.12f + 0.05f * t * s, z * 1.6f, (0.12f + 0.02f * t) * s, i + t * 0.1f, alpha(ash(0.12f + 0.07f * i), 0.8f * s * on)); }
        for (int i = 0, n = m.some(14, 7); i < n; i++) { float q = clamp(t / 5 - 0.35f * rnd(i, 1131)), x = q * (len + 1.2f * rnd(i, 1132)), z = 1.1f * (rnd(i, 1133) - 0.5f), a = smooth(q * 6) * smooth((1 - q) * 4); drawn(m, x - 1.9f * p, z, x, z * 0.8f, 0.13f * p, 0.15f, 1, 0.08f, ASH, false, alpha(ash(0.05f + 0.5f * rnd(i, 1134)), a), 1135 + i * 3); }
        for (int i = 0, n = m.some(22, 11); i < n; i++) {                        // the last of it catches up with him and settles
            float q = clamp((t + 1.5f - 3 * rnd(i, 1141)) / 6), a = i * 2.4f + 1.2f * q, d = mix(1.9f, 0.34f, smooth(q)), x = len - 1.3f * (1 - q) * (1 - q) + cos(a) * d, y = G + 0.15f + 1.6f * rnd(i, 1142) - 0.25f * q, z = sin(a) * d, v = smooth(q * 5) * smooth((1 - q) * 5); card(m, i % 3 == 0 ? PUFF : CHIPS + i, x, y, z, (i % 3 == 0 ? 0.20f : 0.13f) * p, a, alpha(ash(0.08f + 0.6f * rnd(i, 1143)), v)); if (i % 3 == 1) m.streak(SOFT, true, x, y, z, 0.12f * sin(a), 0.02f, -0.12f * cos(a), 0.028f, alpha(COAL, 0), alpha(EMBER, v));
        }
        for (int o = -1; o <= 1; o += 2) {                                       // what ran with him runs on, low at both sides
            float q = clamp(t / 15), wave = smooth(t / 1.5f) * (1 - smooth((q - 0.4f) / 0.6f)), go = 6.0f * ease(q); for (int j = 0; j <= 3; j++) for (int i = 0; i <= 6; i++) { float f = j / 3f, s = i / 6f; m.node(len - 0.6f + (0.8f + go) * s + 0.4f * f, G + 0.03f + (1.05f + 0.95f * rnd(i, 1161 + o)) * f * sin(3.14f * smooth(0.25f + 0.75f * q)) * p, o * (0.70f + 2.1f * s * (0.4f + 0.6f * q) + 0.3f * f), strip(1, i * 0.5f), f * 0.5f - t * 0.1f, alpha(ash((o < 0 ? 0.42f : 0.12f) + 0.3f * rnd(i * 3 + j, 1163)), wave * (j == 3 || i == 0 || i == 6 ? 0 : 1 - 0.4f * f))); }
            m.net(ASH, false, 7);
            for (int i = 0; i < 5; i++) { float r1 = rnd(i, 1165 + o), r2 = rnd(i, 1168 + o), g = clamp(t / (6 + 3 * r1) - 0.12f * i - (o > 0 ? 0.10f : 0)); card(m, (i + (o > 0 ? 1 : 0)) % 2 == 0 ? CHIPS + i : PUFF, len + 0.9f + (2.6f + 1.6f * r2) * g, G + 0.45f + 1.3f * r1 + 0.5f * g - 0.6f * g * g, o * (0.62f + 0.08f * i * r2 + 1.7f * g), (i + (o > 0 ? 1 : 0)) % 2 == 0 ? 0.08f + 0.08f * r2 : 0.12f + 0.14f * r1, i * 2.1f + o + (2 + 2 * r1) * g, alpha(ash(0.1f + 0.6f * r2), smooth(g * 6) * smooth((1 - g) * 3))); }
        }
        dust(m, len + 1.5f, 0, t / 16, 3.0f * p, 0.5f * p, m.some(16, 7), 1151); air(m, t, len + 6, 0, 0, smooth(t / 2) * on, 1153);
    }

    // ------------------------------------------------------------------ Smothering Ash
    /** He throws both arms open and a whole cloth of ash goes out over the ground in front of him, broad as the field, rears up, folds over whoever stands there and sinks down on them. */
    private static void smother(MagicMesh m, float t, float dur, float len, float p) {
        float go = ease(t / 6.5f), sink = smooth((t - 6.5f) / 5.5f), on = 1 - smooth((t - dur + 5) / 5), R = (len + 0.4f) * go; boolean own = Math.abs(m.eye(0)) < 1 && Math.abs(m.eye(2)) < 1;
        for (int i = 0, n = m.some(26, 14); i < n; i++) {                        // its dark belly, low over the ground
            float f = (i + 0.5f) / n, a = 1.9f * (rnd(i, 1201) - 0.5f), q = R * mix(0.25f, 0.98f, f); if (own && q < 1.6f) continue; float y = mix((-0.55f + 0.5f * f) * go, G + 0.25f, sink); if (own) y = Math.min(y, -0.75f - 0.08f * q); billow(m, cos(a) * q, y, sin(a) * q, (0.7f + 0.7f * f) * p, (0.40f + 0.30f * f) * p, alpha(ash(0.70f + 0.28f * rnd(i, 1205)), on * smooth(t * 0.9f - 0.3f * f)));
        }
        for (int i = 0, n = m.some(52, 26); i < n; i++) {                        // the cloud: rows of banks behind each other, low at him, rearing up in front and folding over
            int k = i % 4; float f = (k + 0.5f + 0.7f * (rnd(i, 1211) - 0.5f)) / 4, a = 1.95f * ((i / 4 + 0.8f * rnd(i, 1210)) / 13 - 0.5f), q = Math.max(0.5f, R * mix(0.22f, 1.02f, f) * (0.94f + 0.12f * rnd(i, 1218))), fall = smooth(sink * 1.7f - 0.7f * rnd(i, 1213)), w = (0.55f + 0.75f * f) * (0.8f + 0.6f * rnd(i, 1214)) * p * (0.4f + 0.6f * go), h = 0.42f * w * (1 - 0.35f * fall), y = mix(-0.55f + (0.15f + (own ? 1.35f : 1.55f) * (float) Math.pow(f, 1.2f) * (0.20f + 0.85f * rnd(i, 1212)) * (own ? 1 : 1 - 0.65f * a * a)) * go * p, G + 0.5f * h, fall); if (own) y = Math.min(y, -0.42f - 0.09f * q - 0.6f * h + 1.3f * smooth((q - 3.2f) / 2));
            bank(m, i % 3, cos(a) * q, y, sin(a) * q, w, h, 0.22f * (rnd(i, 1216) - 0.5f), alpha(ash(clamp(0.76f - 0.46f * f + 0.40f * (rnd(i, 1217) - 0.5f))), on * smooth(t * 0.9f - 0.3f * f) * (own ? smooth((q - 1.3f) / 1.2f) : 1)));
            if (i % 9 == 4) bank(m, 3, cos(a) * (q - 0.1f), y - 0.2f * h, sin(a) * (q - 0.1f), 0.4f * w, 0.5f * h, 0.2f, alpha(blend(COAL, EMBER, 0.5f), 0.9f * on * smooth((t - 2) / 2) * (1 - fall) * (own ? smooth((q - 1.6f) / 1.2f) : 1)));
        }
        for (int i = 0, n = m.some(26, 12); i < n; i++) { float q = clamp(t / 11 - 0.25f * rnd(i, 1221)), a = 2.1f * (rnd(i, 1222) - 0.5f), d = 0.6f + (len + 0.6f) * ease(q) * (0.5f + 0.5f * rnd(i, 1223)), y = -0.1f + 1.0f * sin(3.14f * q) * rnd(i, 1224) - 1.2f * q * q, v = smooth(q * 6) * smooth((1 - q) * 4); card(m, CHIPS + i, cos(a) * d, y, sin(a) * d, (0.10f + 0.11f * rnd(i, 1225)) * p, i + 4 * q, alpha(ash(0.05f + 0.8f * rnd(i, 1226)), v)); if (i % 4 == 0) m.streak(SOFT, true, cos(a) * d, y, sin(a) * d, -0.16f * cos(a), 0.03f, -0.16f * sin(a), 0.026f, alpha(COAL, 0), alpha(EMBER, v)); }
        for (int i = 0; i < 9; i++) { float a = 1.9f * (rnd(i, 1231) - 0.5f), d = len * (0.35f + 0.65f * rnd(i, 1232)), k = smooth((t - 6 - 2 * rnd(i, 1233)) / 4); bank(m, i % 3, cos(a) * d, G + 0.14f, sin(a) * d, (0.8f + 0.7f * rnd(i, 1234)) * p * k, 0.24f * k, 0, alpha(ash(0.2f + 0.5f * rnd(i, 1235)), on)); }
        air(m, t, 6, 0, 0, smooth(t / 2) * on, 1249);
    }

    // ------------------------------------------------------------------ Ash Barricade
    /** What is left of a burnt house wall gets up again: beams of charcoal, ash packed between them, the last fire in the joints. It trickles as long as it stands, then the beams give way and it falls in. The blocks of the server are inside it. */
    private static void wall(MagicMesh m, float t, float dur, float p) {
        float up = ease(t / 3.2f), end = clamp((t - dur + 20) / 19), h = 3.5f * p, to = end <= 0 ? 99 : 4.2f * p * (1 - smooth(end * 0.95f)), burn = 0.5f + 0.5f * sin(t * 0.11f);
        if (end < 1) { PaintFigure.rest(); PaintFigure.bend(1, 0.10f * end * sin(3), 0, 0.10f * smooth(end * 2)); float y = -h * 1.15f * (1 - up) - 0.8f * p * end * end; WALL.draw(m, 0, G + y, 2, 0.0625f * p, 1.5708f, 0, -y, to - y, 0.45f, end < 0.03f ? -1 : alpha(-1, 0.92f - 0.45f * end)); }
        for (int d = -1; d <= 1; d += 2) for (int i = 0; i < 4; i++) heap(m, d * (0.85f + 0.2f * rnd(i, 1301 + d)) * p, 2 + (i - 1.5f) * 1.25f * p, (0.75f + 0.45f * rnd(i, 1303 + d)) * p * smooth(t / 5) * (1 + 0.5f * end), (0.22f + 0.2f * rnd(i, 1305) + 0.25f * end) * p, 0.15f + 0.3f * rnd(i, 1307), 1 - smooth((end - 0.75f) / 0.25f), 1309 + i + 7 * d);
        for (int i = 0, n = m.some(22, 11); i < n; i++) {                        // it never stops trickling, out of the top and the joints
            float q = frac(t * (0.03f + 0.02f * rnd(i, 1321)) + rnd(i, 1322)), d = i % 2 * 2 - 1, z = 2 + 4.4f * (rnd(i, 1323) - 0.5f) * p, y0 = h * (i % 3 == 0 ? 0.98f : 0.25f + 0.6f * rnd(i, 1324)), y = G + y0 * (1 - q * q), v = smooth(q * 6) * smooth((1 - q) * 4) * up * (1 - end); card(m, i % 3 == 1 ? CHIPS + i : GRAINS, d * (0.85f + 0.16f * q) * p, y, z, (i % 3 == 1 ? 0.10f : 0.20f + 0.12f * q) * p, i + q, alpha(ash(0.08f + 0.4f * rnd(i, 1325)), v)); if (i % 4 == 0) m.streak(SOFT, true, d * 0.95f * p, y, z, 0, 0.14f, 0, 0.022f, alpha(COAL, 0), alpha(EMBER, v));
        }
        for (int i = 0; i < 6; i++) { float z = 2 + (i - 2.5f) * 0.72f * p, y = G + (0.8f + 1.9f * rnd(i, 1331)) * p; m.light((i % 2 * 2 - 1) * 0.9f * p, y, z, 0.42f * p, COAL, (0.35f + 0.35f * burn) * up * (1 - end)); }
        for (int i = 0; i < 8; i++) { float q = clamp(t / 7 - 0.12f * rnd(i, 1341)), d = i % 2 * 2 - 1; if (q > 0 && q < 1) bank(m, i % 3, (rnd(i, 1342) - 0.5f) * 2.4f * p, G + (0.35f + 0.9f * rnd(i, 1343)) * p, 2 + d * mix(4.6f, 1.2f, ease(q)) * p, 1.2f * p, 0.42f * p, 0, alpha(ash(0.2f + 0.5f * rnd(i, 1344)), smooth(q * 5) * smooth((1 - q) * 3))); }      // it is swept together from both sides
        roll(m, 0, 2, t / 16, 3.6f * p, 0.9f * p, m.some(14, 7), 1351); chips(m, t, 0, G + h, 2, t / 22, 2.2f * p, 0.9f * p, 0.17f * p, m.some(10, 5), 1353); if (end > 0) { for (int d = -1; d <= 1; d++) { roll(m, 0, 2 + d * 1.6f * p, end, 2.8f * p, 1.5f * p, m.some(9, 5), 1355 + d * 7); clods(m, 0, G + 1.8f * p, 2 + d * 1.6f * p, end, 1.7f * p, 0.3f * p, 0.050f * p, m.some(6, 3), 1371 + d); } m.light(0, G + h * (1 - end), 2, 1.8f * p, EMBER, 0.7f * smooth(end * 6) * (1 - smooth(end * 1.7f))); }
        air(m, t, 0, 1.5f, 2, smooth(t / 4) * (1 - end), 1379);
    }

    // ------------------------------------------------------------------ Cinder Rain
    /** A scoop of live cinders thrown up over the field in five tracks. Each drags a torn shelf of ash, and out of its lower edge the glow falls like rain and lies there hissing. */
    private static void rain(MagicMesh m, float t, float dur, float len, float p) {
        boolean own = Math.abs(m.eye(0)) < 1 && Math.abs(m.eye(2)) < 1; float on = 1 - smooth((t - dur + 5) / 5), d = Math.min(1.8f * t, len + 1), flown = 1 - smooth((1.8f * t - len + 2) / 2);
        for (int k = 2; k < 3; k++) {                                               // the server sends each of the five by itself
            float off = (k - 2) * 0.12f, l = (float) Math.sqrt(1 + off * off * 1.25f), ux = 1 / l, uy = Math.abs(off) * 0.5f / l, uz = off / l;
            for (int j = 0, n = m.some(9, 5); j < n; j++) {                      // the shelf: banks strung along the track, hanging lower the longer they hang
                float x = 1.2f + (len - 1.4f) * (j + 0.7f * rnd(j, 1401 + k)) / n, age = t - x / 1.8f; if (age < 0) continue; float w = (0.75f + 0.5f * rnd(j, 1402 + k)) * p * (0.4f + 0.6f * smooth(age / 3)), y = x * uy + hy * clamp(1 - x / 3) + 0.25f * (rnd(j, 1404 + k) - 0.5f) - 0.010f * age * age, v = smooth(age * 1.5f) * (1 - smooth((age - 7 - 3 * rnd(j, 1405 + k)) / 5)) * on * (own ? smooth((x - 2.6f) / 1.5f) * (Math.abs(off) < 0.05f ? 0.35f : 1) : 1);
                bank(m, (j + k) % 3, x * ux, y + (own ? 0.25f : 0), x * uz, w, 0.36f * w, 0.12f * (rnd(j, 1406 + k) - 0.5f), alpha(ash(0.20f + 0.55f * rnd(j, 1403 + k)), v)); if (j % 2 == k % 2) bank(m, 3, x * ux, y - 0.22f * w + (own ? 0.25f : 0), x * uz - 0.05f, 0.6f * w, 0.16f * w, 0, alpha(EMBER, v * (1 - smooth((age - 3) / 5))));
            }
            for (int i = 0, n = m.some(17, 8); i < n; i++) {                     // the rain
                float x = 1.6f + (len - 2.2f) * (i + rnd(i, 1411 + k)) / n, a = t - x / 1.8f - 2.5f * rnd(i, 1413 + k); if (a < 0) continue; float y0 = x * uy + hy * clamp(1 - x / 3) - 0.2f, y = y0 - 0.02f * a - 0.034f * a * a, z = x * uz + 0.5f * (rnd(i, 1415 + k) - 0.5f) * Math.min(a, 6) * 0.4f, X = x * ux + 0.10f * Math.min(a, 6), size = (0.8f + 1.1f * rnd(i, 1416)) * p, hot = 1 - smooth(a / 17);
                if (y > G + 0.06f) { float v = 0.16f + 0.11f * a; m.streak(SOFT, false, X, y, z, -0.12f, 2.0f * v, 0, 0.075f * size, alpha(SOOT, 0.95f * on), alpha(SOOT, 0)); m.streak(SOFT, true, X, y, z, -0.10f, 1.5f * v, 0, 0.060f * size, alpha(i % 3 == 0 ? HOT : EMBER, on), alpha(COAL, 0)); if (i % 2 == 0) card(m, CHIPS + i, X, y, z, 0.10f * size, i + a * 0.4f, alpha(ash(0.75f), on)); }
                else { m.sign(SOFT, false, X, G + 0.025f, z, 0, 1, 0, 0.26f * size, i, alpha(SOOT, 0.9f * on)); m.sign(SOFT, true, X, G + 0.04f, z, 0, 1, 0, 0.20f * size, i, alpha(blend(COAL, EMBER, hot), on * (0.35f + 0.65f * hot))); if (i % 3 == 0) bank(m, i / 3 % 3, X, G + 0.10f + 0.02f * Math.min(a, 14), z, 0.32f * size, 0.12f * size, 0, alpha(ash(0.15f + 0.4f * rnd(i, 1419)), 0.85f * on)); }
            }
            if (flown < 0.05f) continue; float h = clamp(1 - d / 3), x = Math.max(0.6f, d) * ux, y = d * uy + hy * h, z = d * uz + hz * h, q = (own ? 0.050f : 0.072f) * p * flown;      // the piece that hits: a glowing lump, half ash already
            PaintFigure.bend(4, t * 0.9f + k, k, t * 0.7f); CLOD.part(m, 4, x, y, z, q); m.light(x, y, z, 0.34f * p, EMBER, 0.9f * flown); m.streak(SOFT, true, x, y, z, -1.5f * clamp(t / 2) * p, 0, -1.5f * uz * clamp(t / 2) * p, 0.10f * p, alpha(COAL, 0), alpha(EMBER, flown)); for (int s = -1; s <= 1; s += 2) m.streak(SOFT, false, x, y + 0.11f * s * p, z, -2.4f * clamp(t / 2) * p, 0, -2.4f * uz * clamp(t / 2) * p, 0.035f * p, alpha(SOOT, 0), alpha(SOOT, 0.9f * flown));
        }
        for (int i = 0; i < 12; i++) { float q = clamp(t / 9 - 0.03f * i), a = 1.9f * (rnd(i, 1431) - 0.5f), r = 0.7f + 1.6f * ease(q); if (q > 0 && q < 1) card(m, i % 3 == 0 ? GRAINS : CHIPS + i, r * cos(a), hy - 0.1f + 0.9f * q * rnd(i, 1432) - 1.5f * q * q, hz * (1 - q) + r * sin(a), 0.10f + 0.14f * q, i + q, alpha(ash(0.1f + 0.5f * rnd(i, 1433)), 0.9f * smooth(q * 6) * smooth((1 - q) * 3) * (own ? smooth(Math.abs(a) * 2.5f) : 1))); }
        air(m, t, 6, 0, 0, smooth(t / 2) * on, 1439);
    }

    /** One of the five lumps breaks on something: glow sprays and drops, a small burnt ring stays. */
    private static void hiss(MagicMesh m, float t, float dur, float p) {
        poof(m, t, dur, 1.35f * p); float e = clamp((t + 0.6f) / dur);
        for (int i = 0; i < 14; i++) { float a = i * 2.4f, u = 0.3f + 0.9f * rnd(i, 1441), q = e * 1.5f, x = -0.5f * u * q, y = Math.max(G + 0.05f, 0.9f * sin(a) * u * q + 0.5f * q - 1.9f * q * q), z = 1.1f * cos(a) * u * q; m.streak(SOFT, true, x * p, y, z * p, 0.02f, 0.16f + 0.14f * q, 0, 0.035f * p, alpha(EMBER, 1 - e), alpha(COAL, 0)); }
    }

    // ------------------------------------------------------------------ Smoldering Ground
    /** The ground is burnt through: plates of ash lie on it, and every ten ticks the fire under them breathes in, lifts them, and shows in every crack. No flame anywhere. */
    private static void smolder(MagicMesh m, float t, float dur, float p) {
        float out = ease(t / 7), end = smooth((t - dur + 14) / 14), on = 1 - smooth((t - dur + 5) / 5), e = t % 10, heave = smooth(e / 1.3f) * (1 - smooth((e - 1.6f) / 7.5f)) * (1 - end), hot = (0.50f + 0.50f * heave) * smooth(t / 3) * (1 - end), R = 5 * p * out; int beat = (int) (t / 10);
        land(m, R, 0.74f - 0.2f * end, on, 1501); m.sign(SOFT, true, 0, G + 0.10f, 0, 0, 1, 0, 1.15f * R, 0, alpha(COAL, 0.65f * hot));
        for (int i = 0, n = m.some(19, 10); i < n; i++) { float a = i * 2.4f + 0.3f, l0 = R * (0.05f + 0.55f * rnd(i, 1511)), l1 = l0 + R * (0.25f + 0.30f * rnd(i, 1512)), b = a + 0.75f * (rnd(i, 1513) - 0.5f); l1 = Math.min(l1, 0.93f * R); stroke(m, cos(a) * l0, sin(a) * l0, cos(b) * l1, sin(b) * l1, (0.13f + 0.10f * rnd(i, 1514)) * p, 0.35f * (rnd(i, 1515) - 0.5f), out, clamp(hot * (0.7f + 0.6f * rnd(i, 1516))), on, 1517 + i * 5); }      // the cracks
        for (int i = 0, n = m.some(15, 8); i < n; i++) {                         // the plates
            float a = i * 2.4f, q = R * (float) Math.sqrt((i + 0.6f) / 15) * 0.86f, own = heave * (0.5f + 0.5f * rnd(i, 1521)) * (((i + beat) % 3) == 0 ? 1 : 0.25f), k = (0.085f + 0.035f * rnd(i, 1522)) * p * smooth(out * 1.6f - 0.6f * rnd(i, 1523)) * (1 - 0.35f * end) * on, x = cos(a) * q, z = sin(a) * q; if (k < 0.01f) continue;
            PaintFigure.bend(5, 0.10f * (rnd(i, 1524) - 0.5f) + 0.42f * own * sin(a + i), 1.9f * i, 0.10f * (rnd(i, 1525) - 0.5f) + 0.42f * own * cos(a + i)); CLOD.part(m, 5, x, G + 0.05f + 2.6f * k * own - 0.16f * p * end, z, k); if (own > 0.12f) m.light(x, G + 0.16f, z, 8 * k, EMBER, 0.9f * own);
        }
        for (int i = 0, n = m.some(26, 12); i < n; i++) {                        // the haze that lies over it and rises at its edge
            float q = R * (float) Math.sqrt((i + 0.5f) / n), a = i * 2.4f + 0.02f * t * (i % 2 == 0 ? 1 : -1), h = (0.30f + 0.55f * q / Math.max(0.1f, R)) * p * (1 + 0.5f * heave); billow(m, cos(a) * q, G + 0.6f * h, sin(a) * q, (0.75f + 0.45f * rnd(i, 1561)) * p, h, alpha(ash(0.45f + 0.5f * rnd(i, 1562)), 0.50f * on * smooth(t / 6) * (1 - 0.6f * end)));
        }
        for (int i = 0; i < 9; i++) {                                            // where it breathes out: ash is thrown up in rags and comes down again
            float a = i * 2.4f + beat * 1.9f, q = R * (0.25f + 0.62f * rnd(i + beat * 9, 1531)), x = cos(a) * q, z = sin(a) * q, v = smooth(e / 1.5f) * (1 - smooth((e - 4) / 5)) * (1 - end), h = (1.8f + 1.9f * rnd(i + beat, 1532)) * p * ease(e / 4) * (1 - 0.6f * smooth((e - 4) / 6)); if (v < 0.03f) continue;
            for (int s = 0; s < 3; s++) billow(m, x + 0.18f * sin(i + 2 * s + t * 0.3f), G + (0.16f + 0.32f * s) * h, z, (0.42f + 0.16f * s + 0.25f * rnd(i, 1533)) * p, (0.20f + 0.04f * s) * h, alpha(ash(0.72f - 0.22f * s + 0.3f * (rnd(i, 1534) - 0.5f)), v)); glow(m, x, G + 0.25f * h, z, 0.5f * p, alpha(EMBER, v)); for (int s = 0; s < 3; s++) m.streak(SOFT, true, x + 0.25f * (s - 1), G + h * (0.6f + 0.3f * s), z + 0.2f * (s % 2), 0.03f, 0.20f, 0, 0.028f, alpha(COAL, 0), alpha(EMBER, v)); card(m, CHIPS + i, x + 0.3f, G + 1.3f * h, z, 0.12f * p, i + e * 0.2f, alpha(ash(0.2f + 0.6f * rnd(i, 1535)), v));
        }
        roll(m, 0, 0, t / 14, 5.6f * p, 0.7f * p, m.some(14, 7), 1551); if (end > 0) roll(m, 0, 0, end, 5 * p, 0.5f * p, m.some(14, 7), 1553); air(m, t, 0, 1, 0, smooth(t / 5) * on, 1559);
    }

    // ------------------------------------------------------------------ Ash Sentinels
    /** Four robes of ash with nobody in them get up round him and stand with their backs to him: two with the long blade, two with half a door for a shield. They do not walk. By turns they strike whatever comes close, every ten ticks. */
    private static void watch(MagicMesh m, float t, float dur, float p) {
        float e = t % 10, on = 1 - smooth((t - dur + 4) / 4); int beat = (int) (t / 10);
        for (int i = 0; i < 4; i++) {
            float a = i < 2 ? (i == 0 ? -0.64f : 0.64f) : (i == 2 ? 2.42f : -2.42f), x = 2.15f * p * cos(a), z = 2.15f * p * sin(a), up = ease((t - 0.7f * i) / 7), k = clamp((t - dur + 17 - 1.5f * i) / 13); boolean blade = i == 0 || i == 2, mine = (beat + (blade ? 0 : 1)) % 2 == 0 && t > 8 && k <= 0;
            float back = mine ? 0 : smooth((e - 6) / 3.5f) * (k > 0 ? 0 : 1), hit = mine ? ease(e / 1.3f) * (1 - smooth((e - 3) / 6)) : 0; PaintFigure.rest(); PaintFigure.bend(3, 0.10f + 0.03f * sin(t * 0.08f + i) + 0.8f * k, 0.25f * sin(t * 0.045f + i * 2), 0); PaintFigure.bend(2, 0.05f + 0.42f * hit - 0.10f * back + 0.5f * k, blade ? 0.45f * back - 0.75f * hit : -0.30f * hit, 0.03f * sin(t * 0.06f + i));
            if (blade) { PaintFigure.bend(4, mix(mix(-1.0f, -2.3f, back), -0.55f, hit), 0, 0.10f + 0.30f * hit); PaintFigure.bend(5, -0.55f, 0.3f, -0.25f); } else { PaintFigure.bend(5, -0.12f - 0.55f * hit + 0.10f * back, 0.42f, -0.12f); PaintFigure.bend(4, mix(-0.5f, -1.7f, back) + 0.6f * hit, 0, 0.15f); }
            float reach = (blade ? 0.10f : 0.38f) * hit * p, X = x + cos(a) * reach, Z = z + sin(a) * reach; fallIn(m, blade ? BLADE : SHIELD, X, Z, 1.5708f - a, 1.06f * p, up, k, 1601 + i * 31); heap(m, x, z, (1.25f + 0.25f * hit) * p * smooth(t / 5), 0.16f * p, 0.12f + 0.1f * i, on * (1 - k), 1611 + i);
            for (int j = 0; j < 5; j++) { float q = frac(t * 0.04f + rnd(j, 1621 + i)), b = j * 2.4f; card(m, j % 2 == 0 ? GRAINS : CHIPS + j, X + 0.42f * p * cos(b), G + (1.7f - 1.6f * q) * p * up, Z + 0.42f * p * sin(b), (j % 2 == 0 ? 0.20f : 0.08f) * p, j + q, alpha(ash(0.1f + 0.4f * rnd(j, 1623)), smooth(q * 6) * smooth((1 - q) * 4) * (1 - k))); }
            if (mine) {                                                          // the blow: a hard dark cut or a slap of ash, out to where it reaches
                float g = e / 8, c = cos(a), s = sin(a); for (int j = 0; j < 6; j++) { float b = a + (j - 2.5f) * 0.20f, q = (2.7f + 1.1f * ease(g * 1.6f) + 0.3f * rnd(j, 1631)) * p; bank(m, j % 3, cos(b) * q, G + (blade ? 0.45f : 0.75f) * p + 0.35f * p * rnd(j, 1633) * (1 - g), sin(b) * q, (0.45f + 0.3f * g) * p, (0.26f + 0.10f * g) * p, 0.4f * (rnd(j, 1635) - 0.5f), alpha(ash(0.10f + 0.6f * rnd(j, 1637)), smooth(e * 1.5f) * (1 - smooth(g)))); }
                if (blade && e < 5) { float go = ease(e / 1.6f); for (int j = 0; j <= 8; j++) for (int o = 0; o < 2; o++) { float f = j / 8f * go, b = a + 1.25f - 2.3f * f, q = 1.05f + (0.55f + 0.65f * sin(3.14f * j / 8f)) * o; m.node(x + cos(b) * q * p, G + (1.55f - 1.0f * f) * p, z + sin(b) * q * p, strip(1, 0.1f + 0.5f * o), j * 0.16f, alpha(ash(0.95f - 0.80f * o), (1 - smooth((e - 1.8f) / 3)) * smooth(j * 0.7f))); } m.net(ASH, false, 2); }
                m.light(x + c * 1.1f * p, G + 0.9f * p, z + s * 1.1f * p, 0.5f * p, COAL, 0.8f * hit);
            }
        }
        float q = e / 9; if (t > 1 && on > 0.03f) for (int i = 0; i < 10; i++) { float a = TAU * (i + rnd(i + beat, 1641)) / 10, d = (1.5f + 2.0f * ease(q)) * p; bank(m, i % 3, cos(a) * d, G + 0.16f * p, sin(a) * d, (0.55f + 0.3f * rnd(i, 1642)) * p, 0.17f * p, 0, alpha(ash(0.2f + 0.4f * rnd(i, 1643)), 0.85f * on * smooth(q * 5) * (1 - smooth((q - 0.4f) / 0.6f)))); }      // the ring that is theirs
        air(m, t, 0, 1.5f, 0, smooth(t / 4) * on, 1649);
    }

    // ------------------------------------------------------------------ Ash Storm
    /** He turns once and the ash of the whole ground turns with him: three torn arms, like the strokes of a dry brush, tear outwards, hurl up what lies there, and drop it at the edge. */
    private static void storm(MagicMesh m, float t, float dur, float p) {
        float out = ease(t / 8), on = 1 - smooth((t - dur + 8) / 8), spin = 2.6f * ease(t / 14) * 1.6f + 0.06f * t, fall = smooth((t - 11) / 10); boolean in = Math.hypot(m.eye(0), m.eye(2)) < 2.2f;
        for (int i = 0, n = m.some(42, 20); i < n; i++) {                        // the dark foot of the three arms
            int k = i % 3; float s = (i / 3 + 0.6f * rnd(i, 1701)) / (n / 3f), a = TAU * k / 3 + spin - 2.3f * s, q = (1.1f + 5.0f * s) * mix(0.25f, 1, out) * p; billow(m, cos(a) * q, G + (0.35f + 0.55f * s * (1 - fall)) * p, sin(a) * q, (0.85f + 0.65f * s) * p, (0.45f + 0.75f * s * (1 - 0.6f * fall)) * p * (in ? 0.6f : 1), alpha(ash(0.66f + 0.32f * rnd(i, 1705)), on * smooth(t / 2) * smooth(s * 9 + 0.4f)));
        }
        for (int i = 0, n = m.some(75, 36); i < n; i++) {                        // and the arms themselves: banks over each other in storeys, the higher the further out, all of them tilted into the turn
            int k = i % 3, lay = i / 3 % 4; float s = (i / 12 + 0.8f * rnd(i, 1711)) / 6.3f, a = TAU * k / 3 + spin - 2.3f * s + 0.16f * (rnd(i, 1712) - 0.5f), q = (1.0f + 5.1f * s) * mix(0.3f, 1, out) * p + 0.22f * lay * p, w = (0.75f + 0.75f * s) * (0.8f + 0.5f * rnd(i, 1714)) * p, y = (0.22f + (0.30f + 0.62f * s) * lay * (0.8f + 0.5f * rnd(i, 1713))) * smooth(t / 3.5f) * (1 - 0.85f * fall) * p, v = on * smooth(t / 1.5f) * (1 - smooth((s - 0.9f) / 0.2f)); if (in) y = Math.min(y, 0.62f + 0.03f * q);
            float toward = m.eye(0) * -sin(a) + m.eye(2) * cos(a) > 0 ? 1 : -1; bank(m, i % 3, cos(a) * q, G + y + 0.12f, sin(a) * q, w, 0.40f * w, 0.24f * toward, alpha(ash(0.84f - 0.18f * lay + 0.34f * (rnd(i, 1715) - 0.5f)), v));
            if (i % 7 == 0) m.streak(SOFT, true, cos(a) * q, G + y + 0.3f, sin(a) * q, sin(a) * 1.5f * p, 0.05f, -cos(a) * 1.5f * p, 0.05f, alpha(EMBER, v), alpha(COAL, 0)); if (lay == 1 && i % 2 == 0) m.streak(SOFT, false, cos(a) * (q + 0.5f), G + y + 0.2f, sin(a) * (q + 0.5f), sin(a) * 2.6f * p, 0, -cos(a) * 2.6f * p, 0.06f, alpha(SOOT, 0.9f * v), alpha(SOOT, 0));
        }
        for (int i = 0, n = m.some(26, 12); i < n; i++) { float s = rnd(i, 1721), a = i * 2.4f + spin * 1.15f, q = (1.0f + 5.4f * s) * mix(0.3f, 1, out) * p, y = (0.3f + 3.0f * rnd(i, 1722)) * smooth(t / 5) * p - 2.2f * fall * p; if (in && y > 0.9f && y < 2.5f) y += 1.6f; card(m, CHIPS + i, cos(a) * q, Math.max(G + 0.04f, G + y), sin(a) * q, (0.10f + 0.14f * rnd(i, 1723)) * p, i + t * 0.3f, alpha(ash(0.05f + 0.85f * rnd(i, 1724)), on)); }
        for (int i = 0; i < 7; i++) { float a = i * 2.4f + spin, q = (1.5f + 4 * rnd(i, 1731)) * out * p; PaintFigure.bend(i % 3, t * 0.6f + i, i, t * 0.4f); CLOD.part(m, i % 3, cos(a) * q, G + (0.2f + 1.0f * rnd(i, 1732) * (1 - fall)) * p, sin(a) * q, 0.045f * p * on); }
        for (int i = 0; i < 9; i++) { float a = i * 2.4f + 0.7f, l = (2.2f + 3.2f * rnd(i, 1741)) * p * out; drawn(m, cos(a) * 0.5f * l, sin(a) * 0.5f * l, cos(a + 0.8f) * l, sin(a + 0.8f) * l, 0.20f * p, -0.5f, 1, 0.04f, ASH, false, alpha(ash(0.4f + 0.5f * rnd(i, 1742)), 0.85f * on), 1743 + i * 5); }      // what it scratched into the ground
        roll(m, 0, 0, t / 17, 7 * p, 1.1f * p, m.some(16, 8), 1753); air(m, t, 0, 1.5f, 0, smooth(t / 2) * on, 1759);
    }

    // ------------------------------------------------------------------ the ultimate: Cinder Apocalypse
    /** How the giant holds itself. {@code reach} 0 arms hanging .. 1 planted before it, {@code raise} 0..1 thrown up over its head, {@code bow} how far it leans over him. */
    private static void pose(float t, float reach, float raise, float bow, float nod) {
        PaintFigure.rest(); PaintFigure.bend(1, bow, 0.03f * sin(t * 0.05f), 0); PaintFigure.bend(2, nod, 0.10f * sin(t * 0.04f), 0);
        for (int s = -1; s <= 1; s += 2) { int j = s < 0 ? 3 : 5; PaintFigure.bend(j, mix(mix(-0.15f, -1.05f, reach), -2.75f, raise) - bow * (1 - raise) * 0.6f, 0, s * mix(0.30f, 0.12f, raise)); PaintFigure.bend(j + 1, mix(mix(-0.35f, 0.15f, reach), -0.45f, raise), 0, -s * 0.12f); }
    }

    /** Everything that ever burnt here comes back. It snows ash, the land turns grey, two black hands break out of the ground on either side of him, and behind him a giant of charred beams pulls itself up, with a hearth in its ribs. It bends over him, looks out over the field, and lifts both arms. */
    private static void giant(MagicMesh m, float t, float dur, float p) {
        float w = 190 * t / dur, grey = ease(w / 120), climb = smooth((w - 14) / 34), stand = smooth((w - 66) / 40), raise = smooth((w - 158) / 24), plant = smooth((w - 48) / 14), k = 0.185f * p, y = (-17.0f + 8.0f * climb + 7.7f * stand) * p, breath = 0.55f + 0.45f * sin(w * 0.11f);
        land(m, 18.5f * p * grey, 0.42f, 1, 1801);                              // the land under ash
        for (int i = 0, n = m.some(16, 8); i < n; i++) { float a = i * 2.4f + 0.5f, l = (5 + 12 * rnd(i, 1811)) * p, g = smooth((w - 60 - 30 * rnd(i, 1812)) / 40); if (g > 0.02f) stroke(m, cos(a) * l * 0.35f, sin(a) * l * 0.35f, cos(a + 0.15f) * l, sin(a + 0.15f) * l, 0.16f * p, 1.0f * (rnd(i, 1813) - 0.5f), g, g * (0.45f + 0.4f * breath), 1, 1814 + i * 5); }      // and the fire under the ash
        pose(w, plant * (1 - 0.0f * stand), Math.max(raise, 1 - smooth((w - 44) / 16)), mix(0.42f, 0.16f, stand) + 0.12f * smooth((w - 112) / 30) * (1 - raise) - 0.25f * raise, mix(0.55f, -0.42f, smooth((w - 84) / 24)) - 0.10f * raise);
        if (climb > 0.01f) GIANT.draw(m, -5.2f * p, G + y, 0, k, 1.5708f, 0, -y - 0.1f, 99, 0.5f, -1);
        float top = Math.max(0, y + 13 * p), cx = (-5.2f + 1.6f * stand) * p; m.light(cx + 1.8f * p, G + y + 7 * p, 0, 2.8f * p, EMBER, 0.75f * stand * breath); m.light(cx + 2.8f * p, G + y + 11.2f * p, 0, 1.2f * p, EMBER, smooth((w - 112) / 14));
        for (int s = -1; s <= 1; s += 2) { float e = (w - 16) / 22; heap(m, -4.6f * p, s * 4.2f * p, 2.6f * p * climb, 0.7f * p, 0.15f, 1, 1821 + s); if (e > 0 && e < 1) { crown(m, -4.6f * p, G, s * 4 * p, 0.8f * p, 2.6f * p, 2.6f * p, e, 13, 1823 + s); clods(m, -4.6f * p, G + 0.5f, s * 4 * p, e, 3 * p, 2.6f * p, 0.09f * p, m.some(7, 4), 1825 + s); } float h = (w - 61) / 16; if (h > 0 && h < 1) { roll(m, 4.0f * p, s * 5.0f * p, h, 4.2f * p, 1.6f * p, m.some(10, 5), 1827 + s); clods(m, 4.0f * p, G + 0.2f, s * 5.0f * p, h, 2.4f * p, 1.3f * p, 0.07f * p, m.some(6, 3), 1829 + s); } }
        heap(m, -5.4f * p, 0, 5.2f * p * climb, 1.3f * p, 0.30f, 1, 1831);
        for (int i = 0, n = m.some(24, 12); i < n; i++) {                        // ash runs off it in long banks as it gets up
            float q = frac(w * 0.022f + rnd(i, 1841)), s = i % 2 * 2 - 1, x = cx + (3 * rnd(i, 1842) - 1.5f) * p, z = s * (1 + 5.5f * rnd(i, 1843)) * p, h = top * (0.35f + 0.6f * rnd(i, 1844)) * (1 - q * q); bank(m, i % 3, x + 1.0f * q, G + h, z, (0.8f + 0.7f * q) * p, (0.55f + 0.5f * q) * p, 0, alpha(ash(0.10f + 0.5f * rnd(i, 1845)), 0.95f * climb * smooth(q * 5) * smooth((1 - q) * 4)));
        }
        for (int i = 0, n = m.some(14, 7); i < n; i++) { float a = TAU * (i + 0.6f * rnd(i, 1851)) / n - 0.006f * w, d = (17 - 4 * frac(w * 0.006f + rnd(i, 1852))) * p; bank(m, i % 3, cos(a) * d, G + 0.5f * p, sin(a) * d, (2.6f + 1.4f * rnd(i, 1853)) * p, (0.8f + 0.4f * rnd(i, 1854)) * p, 0, alpha(ash(0.25f + 0.45f * rnd(i, 1855)), 0.9f * smooth((w - 30) / 50))); }      // the rim of it creeps in
        for (int i = 0, n = m.some(26, 13); i < n; i++) {                        // and the sky closes: long black banks that turn slowly over it
            float a = i * 2.4f + 0.004f * w, d = (3 + 17 * (float) Math.sqrt(rnd(i, 1856))) * p, s = (4.0f + 3.0f * rnd(i, 1857)) * p; bank(m, i % 3, cos(a) * d - 2 * p, G + (16.2f + 2.6f * rnd(i, 1858)) * p, sin(a) * d, s, 0.26f * s, 0, alpha(ash(0.40f + 0.45f * rnd(i, 1859)), 0.95f * smooth((w - 20 - 50 * rnd(i, 1860)) / 30)));
        }
        for (int i = 0, n = m.some(56, 26); i < n; i++) {                        // the snow
            float q = frac(w * (0.008f + 0.006f * rnd(i, 1861)) + rnd(i, 1862)), a = i * 2.4f, d = 16 * p * (float) Math.sqrt(rnd(i, 1863)), x = cos(a) * d + 0.8f * sin(w * 0.05f + i), z = sin(a) * d, h = G + 11 * p * (1 - q), v = smooth(w / 12) * smooth(q * 6) * smooth((1 - q) * 12); card(m, CHIPS + i, x, h, z, (0.13f + 0.17f * rnd(i, 1864)) * p, i + w * 0.06f, alpha(ash(0.04f + 0.6f * rnd(i, 1865)), v)); if (i % 6 == 0) m.streak(SOFT, true, x, h, z, 0.04f, 0.18f, 0, 0.04f, alpha(COAL, 0), alpha(EMBER, v));
        }
        air(m, t, 6, 1.5f, 0, smooth(w / 15), 1869);
    }

    /** It throws itself down over him. Where it strikes it bursts, and it runs out over the land in three waves of ash, one behind the other, at 0, 10 and 20; the land lies burnt open behind them, and it goes on snowing. */
    private static void apocalypse(MagicMesh m, float t, float dur, float p) {
        float down = ease(t / 3.2f), end = smooth((t - dur + 14) / 14), gone = clamp((t - 1.2f) / 9), k = 0.185f * p; boolean in = Math.hypot(m.eye(0), m.eye(2)) < 3;
        if (gone < 1 && !(in && t > 0.5f)) { pose(0, 0.75f, 1 - down, mix(-0.09f, 0.95f, down), 0.25f * down); float y = (-1.3f - 4.5f * smooth((t - 1.5f) / 6)) * p; GIANT.draw(m, -5.2f * p, G + y, 0, k, 1.5708f, 0, -y - 0.1f, gone <= 0 ? 99 : 14 * p * (1 - smooth(gone * 0.95f)) - y, 1.6f * p, gone < 0.03f ? -1 : alpha(-1, 0.92f - 0.45f * gone)); }
        land(m, 18.5f * p, 0.42f + 0.40f * smooth(t / 14) - 0.35f * smooth((t - 24) / 20), 1 - end, 1801);
        for (int i = 0, n = m.some(16, 8); i < n; i++) { float a = i * 2.4f + 0.5f, l = (6 + 12 * rnd(i, 1811)) * p; stroke(m, cos(a) * l * 0.25f, sin(a) * l * 0.25f, cos(a + 0.15f) * l, sin(a + 0.15f) * l, 0.24f * p, 1.0f * (rnd(i, 1813) - 0.5f), 1, clamp(1.4f - t / 42) * (1 - end), 1 - end, 1814 + i * 5); }
        for (int o = 0; o < 3; o++) {                                            // the three waves
            float e = t - 10 * o; if (e <= -0.5f || e > 17) continue; float R = mix(1.5f, 19.5f, ease(e / 10.5f)) * p, v = 1 - smooth((e - 9) / 8), h = (4.8f - 0.7f * o) * p * (0.35f + 0.65f * smooth(e / 4)) * (1 - 0.65f * smooth((e - 10) / 7));
            for (int j = 0; j <= 4; j++) for (int i = 0; i <= 26; i++) { int c = i % 26; float f = j / 4f, g = rnd(c, 1901 + o), a = TAU * i / 26, q = R * (0.90f + 0.13f * g) - (1 - f) * 2.6f * p + 0.9f * p * f * f; float y = 0.62f * h * (0.75f + 0.3f * g) * sin(3.1416f * Math.min(1, 0.15f + f * 0.62f)); if (in && R < 7 * p) y = Math.min(y, m.eye(1) - G - 0.45f); m.node(cos(a) * q, G + 0.05f + y * Math.min(1, f * 4), sin(a) * q, strip(0, i * 0.8f), f * 0.5f + t * 0.03f, alpha(ash(0.50f + 0.40f * rnd(c * 3 + j, 1903 + o) - 0.12f * o), v * (j == 0 || j == 4 ? 0 : 1))); }
            m.net(ASH, false, 27);
            for (int i = 0, n = m.some(54, 24); i < n; i++) { int row = i % 3; float a = TAU * (i / 3 + 0.33f * row + 0.35f * rnd(i, 1911 + o)) / (n / 3), q = R * (0.93f + 0.05f * rnd(i, 1912 + o)) + 0.35f * row * p, s = (2.5f + 1.3f * rnd(i, 1913) - 0.35f * row) * p * (0.35f + 0.65f * smooth(e / 7)), y = (0.20f + 0.22f * row + 0.12f * rnd(i, 1914 + o)) * h; if (in && q < 7 * p) y = Math.min(y, m.eye(1) - G - 0.5f - 0.4f * s); bank(m, i % 3, cos(a) * q, G + y, sin(a) * q, s, Math.min(0.55f * s, 0.36f * h), 0, alpha(ash(0.80f - 0.22f * row + 0.34f * (rnd(i, 1915) - 0.5f)), v)); if (i % 6 == 1) bank(m, 3, cos(a) * (q + 0.3f * (in ? -1 : 1)), G + 0.8f * y, sin(a) * (q + 0.3f * (in ? -1 : 1)), 0.45f * s, 0.20f * s, 0, alpha(EMBER, 0.9f * v * smooth(e / 2))); }
        }
        crown(m, 0, G, 0, (in ? 3.4f : 1.2f) * p, (in ? 8 : 5.5f) * p, 6.5f * p, t / 15, 19, 1921); if (!in || t > 3.5f) clods(m, 0, G + 1, 0, t / 26, 11 * p, 5.5f * p, 0.14f * p, m.some(20, 10), 1923); chips(m, t, 0, G + 2, 0, t / 55, 14 * p, 7 * p, 0.42f * p, m.some(30, 14), 1925); m.light(0, G + 1, 0, 6 * p, EMBER, 1 - smooth(t / 7));
        for (int i = 0; i < 14; i++) { float a = TAU * (i + 0.7f * rnd(i, 1931)) / 14, l = 15 * p * ease(t / 6) * (0.4f + 0.6f * rnd(i, 1932)); m.streak(SOFT, false, cos(a) * l, G + 0.8f + 3.2f * rnd(i, 1933), sin(a) * l, 5 * p * cos(a), 0.5f, 5 * p * sin(a), 0.16f * p, alpha(SOOT, 0), alpha(i % 3 == 0 ? BONE : SOOT, 1 - smooth(t / 9))); }      // the blow itself
        for (int i = 0, n = m.some(40, 18); i < n; i++) { float q = frac(t * (0.010f + 0.007f * rnd(i, 1861)) + rnd(i, 1862)), a = i * 2.4f, d = 16 * p * (float) Math.sqrt(rnd(i, 1863)), v = smooth((t - 6) / 12) * smooth(q * 6) * smooth((1 - q) * 12) * (1 - end); card(m, CHIPS + i, cos(a) * d + 0.8f * sin(t * 0.05f + i), G + 10 * p * (1 - q), sin(a) * d, (0.13f + 0.17f * rnd(i, 1864)) * p, i + t * 0.06f, alpha(ash(0.04f + 0.6f * rnd(i, 1865)), v)); }
        air(m, t, 6, 1.5f, 0, smooth(t / 2) * (1 - end), 1949);
    }
}
