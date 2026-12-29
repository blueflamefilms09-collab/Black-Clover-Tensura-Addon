package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** What a cut is made of, and the ordinary cuts. The edge runs along the way of the hand in two or three ticks and leaves a hollow blade of light behind it, bent round the one who swings; white where it cuts, gold in the strands that trail, torn open from its tail. What it met stands open for a moment. */
class SlashSpells extends MagicArt {
    static final float TAU = 6.2832f, PI = 3.1416f;
    static final int OWN = picture("magic_own_slash"), SOIL = 0xFF3A2A1C, DUST = 0xFFCDBFA4;
    /** The light of a cut: hottest, pale, middle, deep, last ember. */
    static final int[] LIGHT = {0xFFFFFFFF, 0xFFFFF3C4, 0xFFFFC640, 0xFFF09A1C, 0xFF9C3408}, STEEL = {0xFFFFFFFF, 0xFFFBF7EC, 0xFFEBD9A6, 0xFFB79A5C, 0xFF6E5630};
    /** An edge with the night behind it: black, only its rim burns. */
    static final int[] NIGHT = {0xFFFFFFFF, 0xFFFFE08A, 0xFF24150A, 0xFF080403, 0xFF5A2408};
    static int[] ink = LIGHT;
    /** The height of the grass in the drawing: -1.465 when it hangs at his chest, a hair over 0 when it lies at his feet. */
    static float low = -1.465f; static boolean own;

    /** Slash Magic's pages; those of Sword Magic ({@link SwordSpells}) are drawn here too, under the numbers behind them. */
    private static final String[] PAGES = {"ultimate_slash", "rending_cut", "razor_flurry", "lunatic_slash", "ripper_dash", "adaptive_edge", "ripper_cut", "slash_wave", "cross_slash", "crescent_salvo", "severing_line", "blade_cyclone", "hamstring_cut", "reaper_field", "final_slash", "death_scythe", "forearm_blades", "edge_guard", "parrying_blades"};
    /** The pages from here on are no cuts at somebody: they stand round the one who casts them. */
    private static final int GUARDS = 16;
    static final int BLADE_FLURRY = 14, SWORD_STEP = 15, CRESCENT_WAVE = 16, RISING_CLEAVE = 17, FINAL = 18, SCYTHE = 19, ORIGIN_FLASH = 20, BARRAGE = 21, EON = 22, SOVEREIGN = 23;
    /** The reach each page is sent with in spell_arts.txt: a cast that got that far met nobody, so nothing is cut open. 99 = it is always sent to somebody. */
    private static final float[] REACH = {0, 4, 3, 10, 10, 99, 7, 24, 20, 20, 14, 5, 24, 0, 4, 6, 24, 4.5f, 20, 7, 16, 18, 28, 20};
    /** The tick of the blow, for the screen; -1 = the small ones, they would darken it all the time. */
    private static final float[] BLOW = {140, -1, -1, 20, 2, 8.5f, 13, -1, -1, 2, 1.5f, 2, 2, -1, -1, -1, 2, 1.5f, 2, 5, 2, 11, 6, 2};
    /** These cut on past whoever stands in the way, so they are sent twice: the cut itself, and as {@link #WOUND} what it leaves in the first body. */
    private static boolean on(int n) { return n == 4 || n == 10 || n == SWORD_STEP || n == FINAL || n >= ORIGIN_FLASH; }
    private static final float WOUND = 0.6f, WOUND_TICKS = 26;
    /** Is there somebody at the end of the cast? */
    static boolean met;

    @Override String[] pages() { return PAGES; }
    private static int number(int spell) { return spell < BLADE_FLURRY ? spell : spell - BLADE_FLURRY + FINAL; }
    @Override float blow(int spell, float dur) { return spell >= GUARDS ? -1 : blows(number(spell), dur); }
    /** The great cuts turn the world black and pale gold: the Ultimate's one stroke, Final Slash, the Death Scythe, and Licht's three. The packet of the wound alone never does. */
    @Override ScreenColours colours(int spell, float dur) { return spell >= GUARDS ? null : twoTones(number(spell), dur); }
    static ScreenColours twoTones(int n, float dur) {
        float at = n == 0 ? 139 : n == FINAL ? 1 : n == SCYTHE ? 4 : n == ORIGIN_FLASH ? 1.5f : n == BARRAGE ? 10.5f : n == EON ? 5.5f : -1;
        return at < 0 || at >= dur || dur <= WOUND_TICKS ? null : new ScreenColours(at, 14, 0x08070A, 0xFFEFC4);
    }
    static float blows(int n, float dur) { return on(n) && dur <= WOUND_TICKS || BLOW[n] >= dur ? -1 : BLOW[n]; }
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) { return spell < GUARDS && draw(m, number(spell), t, dur, len, p); }
    static boolean draw(MagicMesh m, int n, float t, float dur, float len, float p) {
        begin(m, -1.465f); if (t <= 0 || t >= dur) return true; boolean wound = on(n) && p <= WOUND; met = (wound || !on(n)) && len < REACH[n] - 0.05f;
        if (wound) wound(m, n, t, len); else if (n >= FINAL) great(m, n, t, dur, len); else page(m, n, t, dur, len); return true;
    }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) { begin(m, 0.015f); met = false; if (t > 0 && t < dur) { if (spell == 0) heaven(m, t, dur, r); else if (spell == GUARDS) arms(m, t, dur); else if (spell == GUARDS + 1) guard(m, t, dur); else if (spell == GUARDS + 2) { parry(m, t, dur); OwnEye.calm(m, t, dur); } else page(m, spell, t, dur, r); } return true; }
    /** What a cut that runs on leaves in the first body on its way, the moment it gets there. */
    private static void wound(MagicMesh m, int n, float t, float len) {
        if (!met) return; if (n == SOVEREIGN || n == SWORD_STEP) ink = STEEL; float[] c = n < FINAL ? CUTS[n][0] : GREAT[n - FINAL + 1][0]; float k = t - c[0], chest = low + 1.27f; aim(c);
        switch (n) {
            case 4, SWORD_STEP -> hit(m, len, chest, 0, 0.44f, k - len / 6.5f, 1, 200);
            case 10 -> hit(m, len, chest, 0, 0.42f, k - MEET - Math.max(0, len - c[4]) / 7, 1.1f, 300);
            case FINAL -> hit(m, len, chest, 0, 0.40f, k - 0.3f - (len - 2) / 7.5f, 1.6f, 430);
            case ORIGIN_FLASH -> hit(m, len, chest, 0, 0.42f, k - MEET - Math.max(0, len - c[4]) / 4.2f, 1.4f, 320);
            case BARRAGE -> { for (int i = 0; i < 5; i += 4) { c = GREAT[4][i]; aim(c); hit(m, len, chest + 0.02f * i, 0, 0.42f, t - c[0] - MEET - Math.max(0, len - c[4]) / 2.6f, i == 4 ? 1.3f : 0.6f, 900 + 40 * i); } }
            case EON -> hit(m, len, chest, 0, 0.42f, k - 0.5f - Math.max(0, len - 3) / 9, 1.7f, 430);
            default -> hit(m, len, chest, 0, 0.42f, k - 0.6f - Math.max(0, len - 3) / 7, 1.4f, 430);
        }
    }
    static void begin(MagicMesh m, float ground) { slim = false; low = ground; ink = LIGHT; own = Math.abs(m.eye(0)) < 1 && Math.abs(m.eye(2)) < 1 && Math.abs(m.eye(1) - low - 1.55f) < 0.6f; m.sprite(SOFT, false, 0, low - 0.14f, 0, 0.02f, 0, 0x10000000); }

    // ------------------------------------------------------------------ the plane of a swing
    static float cx, cy, cz, fx, fz, vx, vy, vz, nx, ny, nz, from, to, span;
    /** A swing round (x, y, z): it opens towards yaw, tilt is its way (0 level from right to left, up is positive, PI from left to right). */
    static void swing(float x, float y, float z, float yaw, float tilt, float a0, float a1, float ticks) { cx = x; cy = y; cz = z; fx = cos(yaw); fz = sin(yaw); vy = sin(tilt); vx = fz * cos(tilt); vz = -fx * cos(tilt); nx = -fz * vy; ny = fz * vx - fx * vz; nz = fx * vy; from = a0; to = a1; span = ticks; }
    static float reach(float a, float r) { float dy = sin(a) * vy; if (dy >= -0.05f) return r; float g = (cy - low) / -dy; if (g > r * 2 || g <= 0) return r; return r * g / (float) Math.pow(Math.pow(r, 7) + Math.pow(g, 7), 1 / 7f); }
    static float px, py, pz;
    /** A point of the swing: angle a (0 = straight ahead), r out from the middle, n off the plane. Where the ground is in the way it slides along it. */
    static void at(float a, float r, float n) { float c = cos(a) * r, s = sin(a) * r; px = cx + fx * c + vx * s + nx * n; py = Math.max(low, cy + vy * s + ny * n); pz = cz + fz * c + vz * s + nz * n; }
    /** Where the edge is k ticks after it set off, and when it is at a. */
    static float hand(float k) { return mix(from, to, 1 - (float) Math.pow(1 - clamp(k / span), 2.2f)); }
    static float when(float a) { return span * (1 - (float) Math.pow(1 - clamp((a - from) / (to - from)), 1 / 2.2f)); }

    /** The hollow blade of light between the angles a0 (tail) and a1 (edge): out = its cutting side, wide = how deep it is, dish = how far the inside lies off the plane, belly = half its thickness. gone 0..1 tears it open, from the tail. */
    static void body(MagicMesh m, float a0, float a1, float out, float wide, float dish, float belly, float gone, int edge, int inside, float strength, int cols, float peak) {
        if (a1 - a0 < 0.05f || gone >= 1) return;
        for (int i = 0; i <= cols; i++) {
            float f = i / (float) cols, a = mix(a0, a1, f), s = (float) Math.pow(Math.max(0, sin(PI * (0.015f + 0.97f * (float) Math.pow(f, peak)))), 0.75f), r = reach(a, out * (0.93f + 0.07f * s)), w = Math.min(r * 0.8f, wide * s), v = 0.04f + 0.92f * (a - from) / (to - from), al = strength * clamp(1.05f - gone * (1.9f - 1.0f * f)) * smooth(f * 5);
            for (int q = 0; q < 4; q++) { float d = q == 0 ? 0 : q == 1 ? 0.16f : q == 2 ? 0.52f : 1; at(a, r - w * d, dish * d * s + belly * s * sin(PI * (float) Math.sqrt(d))); m.node(px, py, pz, 0.008f + 0.98f * d, v, alpha(blend(edge, inside, d * 1.3f), al)); }
        }
        m.net(OWN, false, 4);
    }
    /** The line that cuts: a hair of white along the outside, and the breath of light round it. */
    static void razor(MagicMesh m, float a0, float a1, float out, float half, float gone, int cols, float peak) {
        if (a1 - a0 < 0.05f || gone >= 1) return;
        for (int pass = 0; pass < 2; pass++) { for (int i = 0; i <= cols; i++) { float f = i / (float) cols, a = mix(a0, a1, f), s = (float) Math.pow(Math.max(0, sin(PI * (0.01f + 0.98f * (float) Math.pow(f, peak + 0.35f)))), 0.6f), r = reach(a, out * (0.93f + 0.07f * s)), w = half * s * (1 - gone) * (pass == 0 ? 1 : 7);
                if (pass == 0) edgeOn(m, a, r, 0, w, ink[0]); else { at(a, r - 0.02f, 0); m.node(px, py, pz, 0.5f, 0.5f, alpha(ink[2], 0.55f * (1 - gone))); at(a, r + 1.6f * w, 0); m.node(px, py, pz, 0.98f, 0.5f, alpha(ink[3], 0.55f * (1 - gone))); } }
            m.net(SOFT, pass == 1, 2); }
    }
    /** Two corners of a line at the angle a that always shows its breadth. */
    static void edgeOn(MagicMesh m, float a, float r, float n, float w, int c) { at(a, r, n); float x = px, y = py, z = pz; at(a + 0.01f, r, n); wide(m, x, y, z, px - x, py - y, pz - z, w, c); }
    static void wide(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float w, int c) { float ex = m.eye(0) - x, ey = m.eye(1) - y, ez = m.eye(2) - z, ax = dy * ez - dz * ey, ay = dz * ex - dx * ez, az = dx * ey - dy * ex, l = Math.max(1e-5f, len(ax, ay, az)), k = w / l; m.node(x - ax * k, y - ay * k, z - az * k, .5f, .5f, c); m.node(x + ax * k, y + ay * k, z + az * k, .5f, .5f, c); }
    /** A needle of light from one place to another, thickest at a part of its way. */
    static void needle(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float w, float thick, int ends, int heart, boolean light) { for (int i = 0; i < 5; i++) { float f = i < 2 ? thick * i * 0.5f : i == 2 ? thick : i == 3 ? mix(thick, 1, 0.45f) : 1, s = i == 0 || i == 4 ? 0 : i == 2 ? 1 : 0.55f; wide(m, x + dx * f, y + dy * f, z + dz * f, dx, dy, dz, w * s, blend(ends, heart, s)); } m.net(SOFT, light, 2); }
    /** Air that the edge drags along: straight-drawn streaks behind it. None begins where the arm turned, there they would curl. */
    static void drag(MagicMesh m, float a1, float out, float gone, int many, int salt) {
        if (gone >= 1) return; for (int k = 0; k < many; k++) { float lead = a1 + 0.08f - 0.8f * rnd(k, salt + 1) * rnd(k, salt + 1), a0 = Math.max(from + 0.75f + 0.55f * rnd(k, salt), lead - 0.45f - 0.75f * rnd(k, salt + 5)), r0 = out * (0.70f + 0.40f * rnd(k, salt + 2)), n = 0.50f * (rnd(k, salt + 3) - 0.5f), w = (0.006f + 0.012f * rnd(k, salt + 4)) * (out < 4 ? 1 : out / 4) * (1 - gone); if (lead - a0 < 0.12f) continue;
            for (int i = 0; i < 7; i++) { float f = i / 6f, a = mix(a0, lead, f); edgeOn(m, a, reach(a, r0), n * f, w * sin(PI * Math.min(1, 0.02f + 0.96f * f * f)), k % 3 == 0 ? ink[0] : k % 3 == 1 ? ink[1] : ink[2]); } m.net(SOFT, false, 2); }
    }
    /** One whole swing, k ticks after the edge set off; rich 0..1 = how much of it is drawn; it is torn between the ticks tear and tear + 4. */
    static void stroke(MagicMesh m, float k, float out, float wide, float dish, float rich, float tear, int salt) {
        if (k <= 0 || k > tear + 5) return; float a1 = hand(k), grow = out * (1 + 0.07f * ease((k - span + 0.9f) / 4)), a0 = mix(from, to, 0.80f * smooth((k - 0.55f * span) / (tear + 2.6f))), gone = smooth((k - tear) / 4.2f), thick = 0.075f * wide; int cols = m.some(Math.round(mix(14, 36, rich)), 8);
        body(m, a0, a1, grow, wide, dish, -1.1f * thick, gone, ink[2], ink[3], 1, cols, 1.25f); if (rich > 0.3f) body(m, a0, a1, grow, wide, dish, 0.85f * thick, gone, ink[0], ink[2], 0.92f, cols, 1.25f);
        body(m, mix(a0, a1, 0.12f), a1, grow + 0.01f, 0.40f * wide, dish * 0.42f, 0.4f * thick, gone * 1.15f, ink[0], ink[0], 1, cols * 4 / 5, 1.25f);
        drag(m, a1 + 0.12f * clamp((k - span) / 3) * 3, grow, smooth((k - tear + 0.2f) / 3.5f), m.some(Math.round(16 * rich) + 2, 1), salt); razor(m, mix(a0, a1, 0.05f), a1, grow + 0.01f, 0.018f * wide, smooth((k - tear - 0.8f) / 3.8f), cols, 1.25f);
    }
    /** The edge at the hand or on the blade while it cuts; only others see it. */
    static void lead(MagicMesh m, float k, float out, float base) { float on = smooth((k + 1) / 1.2f) * (1 - smooth((k - span + 1.1f) / 0.6f)); if (own || on <= 0) return; float a1 = hand(k); at(a1, base, 0); float x = px, y = py, z = pz; at(a1, reach(a1, mix(base + 0.2f, out, smooth((k + 0.6f) / 1.1f))), 0); needle(m, x, y, z, px - x, py - y, pz - z, 0.075f * on, 0.25f, ink[3], ink[2], false); needle(m, x, y, z, px - x, py - y, pz - z, 0.040f * on, 0.25f, ink[1], ink[0], false); }

    // ------------------------------------------------------------------ what it leaves
    /** The moment it bites: light is torn out of the cut in uneven tongues, most of them the way the edge went. */
    static void bite(MagicMesh m, float x, float y, float z, float k, float big, int salt) {
        if (!met || k < 0 || k > 3.6f) return; float g = ease(k / 1.2f), end = 1 - smooth((k - 0.7f) / 2.9f);
        for (int i = 0; i < 3; i++) { float u = big * (0.55f * i - 0.35f); m.sprite(SOFT, true, x - 0.3f * fx + vx * u, y + vy * u, z - 0.3f * fz + vz * u, big * (0.75f - 0.15f * i) * end, 0, alpha(ink[2 + i % 2], 0.55f * end)); }
        for (int i = 0; i < 15; i++) {
            float u = big * 0.85f * (rnd(i, salt) - 0.5f), go = (i % 5 == 0 ? -0.55f : 1) * (0.35f + 1.5f * rnd(i, salt + 1) * rnd(i, salt + 1)) * big * g, off = big * 0.75f * (rnd(i, salt + 2) - 0.5f) * g * (0.4f + 0.6f * rnd(i, salt + 5)), back = 0.35f * big * rnd(i, salt + 3) * g, w = big * (0.018f + 0.050f * rnd(i, salt + 4)) * end; float s = 0.32f + 0.6f * back * smooth((k - 0.8f) / 2);
            needle(m, x + vx * u - s * fx, y + vy * u, z + vz * u - s * fz, vx * go + nx * off - fx * back, vy * go + ny * off, vz * go + nz * off - fz * back, w, 0.16f + 0.2f * rnd(i, salt + 6), i % 3 == 0 ? ink[3] : ink[2], i % 4 == 3 ? ink[1] : ink[0], false); }
        torn(m, x - 0.33f * fx, y, z - 0.33f * fz, big * 0.55f * (0.6f + 0.4f * g), big * 0.05f * end, ink[1], ink[0], salt + 7);
    }
    /** A strip of uneven breadth along the way of the cut, pointed at both ends. */
    static void torn(MagicMesh m, float x, float y, float z, float half, float w, int ends, int heart, int salt) { for (int i = 0; i < 15; i++) { float u = i / 7f - 1, tip = 1 - Math.abs(u), s = Math.min(1, 1.7f * tip) * (0.55f + 0.40f * rnd(i, salt) + (rnd(i, salt + 1) > 0.80f ? 0.45f : 0)), off = (i == 0 || i == 14 ? 0 : 0.45f * w * (rnd(i, salt + 2) - 0.5f) + 0.5f * w * sin(2.2f * u + salt)); wide(m, x + vx * half * u + nx * off, y + vy * half * u + ny * off, z + vz * half * u + nz * off, vx, vy, vz, w * s, blend(heart, ends, u * u)); } m.net(SOFT, false, 2); }
    /** What was cut stands open: hot torn lips, darkness between them and a last glow far inside. It never leaves the body, and it closes from both ends. */
    static void open(MagicMesh m, float x, float y, float z, float half, float k, float life, int salt) {
        if (!met || k <= 0 || k >= life) return; float on = ease(k / 0.9f), end = smooth((k - 0.45f * life) / (0.55f * life)), h = half * on * (1 - 0.6f * end), w = 0.14f * half * (0.35f + 0.65f * ease((k - 0.3f) / 1.6f)) * (1 - end); int hot = k < 2 ? ink[0] : blend(ink[0], ink[2], (k - 2) / 5), rim = blend(ink[3], ink[4], (k - 1) / (0.8f * life));
        torn(m, x, y, z, h, 1.45f * w + 0.004f, rim, rim, salt); torn(m, x - 0.004f * fx, y, z - 0.004f * fz, h * 0.97f, 1.18f * w + 0.003f, rim, hot, salt); torn(m, x - 0.008f * fx, y, z - 0.008f * fz, h * 0.93f, 0.90f * w, 0xFF0C0402, 0xFF050201, salt);
        float in = 0.30f * w; torn(m, x - 0.012f * fx - nx * in, y - ny * in, z - 0.012f * fz - nz * in, h * 0.66f, 0.13f * w, alpha(ink[4], 0.2f), alpha(blend(ink[3], ink[4], k / life), 1 - end), salt + 3);
    }
    /** Sparks that leave with the edge: hair-thin, drawn long in the way they fly, white, then gold, then a dying ember. */
    static void sparks(MagicMesh m, float x, float y, float z, float k, int many, int few, float speed, int salt) {
        if (!met || k <= 0 || k > 15) return; for (int i = 0, n = m.some(many, few); i < n; i++) { float life = 5 + 9 * rnd(i, salt) * rnd(i, salt + 6), q = k - 0.6f * rnd(i, salt + 1); if (q <= 0 || q >= life) continue; float v = speed * (0.25f + 1.05f * rnd(i, salt + 2)), sn = 0.50f * (rnd(i, salt + 4) - 0.5f), out = 0.5f * (rnd(i, salt + 3) - 0.4f), dx = vx + nx * sn + fx * out, dy = vy + ny * sn + 0.12f, dz = vz + nz * sn + fz * out, drag = (1 - (float) Math.exp(-0.30f * q)) / 0.30f, slow = v * (float) Math.exp(-0.30f * q), X0 = x + dx * v * drag, Y0 = y + dy * v * drag - 0.012f * q * q, Z0 = z + dz * v * drag, fy = dy * slow - 0.024f * q, l = (1.3f + 1.6f * rnd(i, salt + 5)) * Math.min(1, q); if (Y0 < low) continue; float old = q / life; int c = old < 0.25f ? blend(ink[0], ink[1], old * 4) : old < 0.55f ? blend(ink[1], ink[2], (old - 0.25f) / 0.3f) : old < 0.8f ? blend(ink[2], ink[3], (old - 0.55f) / 0.25f) : blend(ink[3], ink[4], (old - 0.8f) / 0.2f);
            needle(m, X0 - dx * slow * l, Math.max(low, Y0 - fy * l), Z0 - dz * slow * l, dx * slow * l, fy * l, dz * slow * l, (0.006f + 0.010f * rnd(i, salt + 7)) * (1 - 0.6f * old), 0.86f, blend(c, ink[4], 0.4f), c, false); }
    }
    /** All that a hit leaves in what stands at (x, y, z); half = how long the opening may be there (a little less than the half breadth of the body). */
    static void hit(MagicMesh m, float x, float y, float z, float half, float k, float big, int salt) { open(m, x - 0.262f * fx, y, z - 0.262f * fz, half, k, 7, salt); bite(m, x, y, z, k, big, salt + 10); sparks(m, x - 0.3f * fx, y, z - 0.3f * fz, k, Math.round(40 * Math.min(1, big)), Math.round(18 * Math.min(1, big)), 0.62f, salt + 20); }
    /** Where the edge went through the ground: a narrow dark cut with fire in it, and the earth thrown out along the way. */
    static void furrow(MagicMesh m, float k, float out, float shut) {
        float a0 = 9, a1 = -9; for (int i = 0; i <= 60; i++) { float a = mix(from, to, i / 60f); if (cy + sin(a) * vy * out < low) { a0 = Math.min(a0, a); a1 = Math.max(a1, a); } } if (a0 > a1) return; float front = Math.min(a1, hand(k)); if (front <= a0 + 0.02f || shut >= 1) return; float heat = 1 - smooth((k - 3) / 9);
        for (int pass = 0; pass < 2; pass++) { for (int i = 0; i <= 16; i++) { float f = i / 16f, a = mix(a0, front, f), s = (float) Math.pow(Math.max(0, sin(PI * (0.02f + 0.96f * f))), 0.6f) * (1 - shut); at(a, reach(a, out), 0); float j = 0.05f * (rnd(i, 41) - 0.5f), w = (pass == 0 ? 0.075f + 0.05f * rnd(i, 42) : 0.030f * heat) * s, y = low - 0.012f + 0.003f * pass; int c = pass == 0 ? SOIL : blend(ink[4], k < 2 ? ink[0] : ink[2], heat); m.node(px - w * fx - j * fz, y, pz - w * fz + j * fx, .5f, .5f, c); m.node(px + w * fx - j * fz, y, pz + w * fz + j * fx, .5f, .5f, c); } m.net(SOFT, false, 2); }
        for (int i = 0, n = m.some(26, 12); i < n; i++) { float a = mix(a0, a1, rnd(i, 43)), q = (k - when(a)) / (7 + 6 * rnd(i, 44)); if (q <= 0 || q >= 1) continue; at(a, reach(a, out), 0); float side = i % 2 == 0 ? 1 : -1, o = side * ease(q) * (0.4f + 0.9f * rnd(i, 45)), h = 0.9f * rnd(i, 46) * 4 * q * (1 - q);
            if (i % 3 > 0) m.sprite(SMOKE, false, px + fx * o, low + 0.15f + 0.45f * h + 0.3f * q, pz + fz * o, 0.16f + 0.40f * ease(q), i + side * q, alpha(DUST, 0.75f * smooth(q * 9) * (1 - q * q))); else needle(m, px + fx * o, low + 0.05f + h, pz + fz * o, 0.07f * side, 0.10f - 0.2f * q, 0.05f, 0.035f, 0.4f, SOIL, 0xFF7A5A3A, false); }
    }
    /** Wind of the blow over the grass: dust that runs away under the edge, and cut blades of grass. */
    static void gust(MagicMesh m, float k, float out, int many, int few, int salt) {
        for (int i = 0, n = m.some(many, few); i < n; i++) { float a = mix(Math.max(from, -1.35f), Math.min(to, 1.35f), rnd(i, salt)), q = (k - 0.4f - when(a)) / (7 + 6 * rnd(i, salt + 1)); if (q <= 0 || q >= 1) continue; float r = out * (0.75f + 0.35f * rnd(i, salt + 2)) + 1.6f * ease(q), side = 0.9f * ease(q), s = sin(a) * r + side * cos(a), X0 = cx + fx * cos(a) * r + vx * s, Z0 = cz + fz * cos(a) * r + vz * s;
            if (i % 5 < 2) m.sprite(SMOKE, false, X0, low + 0.16f + 0.35f * q, Z0, 0.18f + 0.42f * ease(q), i + q, alpha(DUST, 0.5f * smooth(q * 9) * (1 - q * q))); else { float h = 1.1f * rnd(i, salt + 3) * 3.4f * q * (1 - q), b = 6 * q + i; needle(m, X0, low + 0.04f + h, Z0, 0.16f * cos(b), 0.12f * sin(b * 1.7f), 0.16f * sin(b), 0.022f, 0.4f, 0xFF4E7A2A, 0xFF8FBE4C, false); } }
    }
    /** The cut that has left the arm: the same blade of light, it runs ahead and loses itself in strands that stay behind. pos = how far its front is, size = its half length. */
    static void thrown(MagicMesh m, float k, float x, float y, float z, float yaw, float tilt, float pos, float size, float wide, float left, float rich, int salt) {
        if (k <= 0 || left <= 0) return; float on = ease(k / 1.2f), R = size * 1.15f, half = 1.12f * (0.6f + 0.4f * on); float c = pos - R; swing(x + cos(yaw) * c, y, z + sin(yaw) * c, yaw, tilt, -1.25f, 1.25f, 1); float gone = 1 - left, wob = 0.10f * sin(k * 1.9f); int cols = m.some(Math.round(mix(12, 24, rich)), 6);
        body(m, -half, half + wob, R, wide, -0.25f * wide, -0.09f * wide, gone, ink[2], ink[3], 1, cols, 1); if (rich > 0.3f) body(m, -half, half + wob, R, wide, -0.25f * wide, 0.07f * wide, gone, ink[0], ink[2], 0.9f, cols, 1); body(m, -half * 0.9f, half * 0.9f, R + 0.01f, 0.36f * wide, -0.1f * wide, 0.03f, gone, ink[0], ink[0], 1, cols * 4 / 5, 1); razor(m, -half, half, R + 0.01f, 0.018f * wide, gone, cols, 1);
        for (int i = 0, n = m.some(Math.round(6 + 12 * rich), 3); i < n; i++) { float a = half * 1.7f * (rnd(i, salt) - 0.5f), age = (k * 0.7f + rnd(i, salt + 1)) % 1, l = (0.8f + 2.2f * rnd(i, salt + 2)) * Math.min(1, pos / 4) * (0.5f + age), back = 0.5f * wide + 2.0f * age * Math.min(1, pos / 4); at(a, R, 0); needle(m, px - fx * (back + l), py + ny * 0.05f, pz - fz * (back + l), fx * l, 0, fz * l, 0.020f * left * (1 - age), 0.8f, ink[3], i % 2 == 0 ? ink[0] : ink[2], false); }
    }
    /** A straight furrow under something that runs ahead: from x0 to its front. */
    static void trench(MagicMesh m, float yaw, float x0, float front, float w, float hot, float shut, int salt) {
        if (front - x0 < 0.1f || shut >= 1) return; float c = cos(yaw), s = sin(yaw); int cols = Math.min(24, 6 + (int) (front - x0));
        for (int pass = 0; pass < 2; pass++) { if (pass == 1 && hot <= 0.02f) break; for (int i = 0; i <= cols; i++) { float f = i / (float) cols, d = mix(x0, front, f), b = (pass == 0 ? w * (0.6f + 0.8f * rnd(i, salt)) : 0.32f * w * hot) * (float) Math.pow(Math.max(0, sin(PI * (0.01f + 0.98f * f))), 0.5f) * (1 - shut), j = 0.6f * w * (rnd(i, salt + 1) - 0.5f), y = low - 0.012f + 0.003f * pass; int col = pass == 0 ? w < 0.06f ? 0xFF4A3622 : 0xFF1C120B : blend(ink[4], ink[1], hot); m.node(c * d - s * (j - b), y, s * d + c * (j - b), .5f, .5f, col); m.node(c * d - s * (j + b), y, s * d + c * (j + b), .5f, .5f, col); } m.net(SOFT, false, 2); }
    }
    /** Dust and crumbs that a front running ahead throws to both sides. */
    static void plume(MagicMesh m, float yaw, float t, float speed, float x0, float x1, float big, int many, int few, int salt) {
        float c = cos(yaw), s = sin(yaw); for (int i = 0, n = m.some(many, few); i < n; i++) { float d = mix(x0, x1, (i + rnd(i, salt)) / n), q = (t - (d - x0) / speed) / (8 + 6 * rnd(i, salt + 1)); if (q <= 0 || q >= 1) continue; float side = i % 2 == 0 ? 1 : -1, o = side * (0.15f + ease(q) * (0.5f + 1.1f * rnd(i, salt + 2)) * big), h = big * (0.4f + 0.9f * rnd(i, salt + 3)) * 3 * q * (1 - q), X0 = c * (d + 0.6f * q) - s * o, Z0 = s * (d + 0.6f * q) + c * o;
            if (i % 3 > 0) m.sprite(SMOKE, false, X0, low + 0.12f + 0.4f * h + 0.35f * q * big, Z0, big * (0.16f + 0.42f * ease(q)), i + side * q, alpha(DUST, 0.7f * smooth(q * 9) * (1 - q * q))); else needle(m, X0, low + 0.05f + h, Z0, 0.10f * side, 0.12f - 0.24f * q, 0.06f, 0.040f * big, 0.4f, SOIL, i % 2 == 0 ? 0xFF7A5A3A : 0xFF6F9A3A, false); }
    }

    // ------------------------------------------------------------------ cuts that stand before the one who swings, across what they hit
    /** The stroke of his own arm is only a hair in his eyes: the cut that counts stands at the foe. */
    static boolean slim;
    static float before(float len) { return Math.max(1.6f, Math.min(len, 9) - 0.6f); }
    /** Lays the swing upright across the view: an arc of the length L whose middle lies at (x, y, z); mid = where on the round it lies (0 bulges to the right, a quarter turn up), way 1 or -1 mirrors it, half = how bent it is. */
    static void across(float x, float y, float z, float mid, float way, float half, float L, float ticks) { float r = L / (2 * sin(half)); swing(x, 0, 0, way * PI / 2, PI / 2, mid - half, mid + half, ticks); cy = y - r * sin(mid); cz = z - fz * r * cos(mid); }
    static float round(float half, float L) { return L / (2 * sin(half)); }
    static void slash(MagicMesh m, float x, float y, float z, float mid, float way, float half, float L, float wide, float k, float tear, float rich, int salt) { if (k <= 0 || k > tear + 5) return; across(x, y, z, mid, way, half, L, 1.5f); stroke(m, k, round(half, L), wide, -0.12f * wide, rich, tear, salt); }
    /** A dead straight line at the angle a, thin as a wire; it stands till snap and is gone in two ticks. */
    static void wire(MagicMesh m, float x, float y, float z, float a, float L, float w, float k, float snap) { if (k <= 0 || k > snap + 2) return; float l = L * ease(k / 1.3f), dy = sin(a) * l, dz = cos(a) * l, o = (1 + 1.8f * Math.max(0, 1 - k / 2)) * (1 - smooth((k - snap) / 2)); float y0 = Math.max(low + 0.02f, y - dy / 2), y1 = Math.max(low + 0.02f, y + dy / 2); needle(m, x, y0, z - dz / 2, 0, y1 - y0, dz, 2.0f * w * o, 0.5f, alpha(ink[3], 0.9f), ink[2], false); needle(m, x - 0.01f, y0, z - dz / 2, 0, y1 - y0, dz, w * o, 0.5f, ink[1], ink[0], false); }
    /** A tear that stays open where the cut was: black, its lips glow and go out. */
    static void rip(MagicMesh m, float x, float y, float z, float a, float L, float w, float k, float life, int salt) { if (k <= 0 || k >= life) return; float on = ease(k / 1.2f), end = smooth((k - 0.55f * life) / (0.45f * life)), h = 0.5f * L * on * (1 - 0.35f * end), b = w * (1 - end); vx = nx = 0; vy = sin(a); vz = cos(a); ny = vz; nz = -vy; int lip = blend(LIGHT[0], ink[2] == NIGHT[2] ? LIGHT[2] : ink[2], k / 4), rim = blend(LIGHT[2], LIGHT[4], k / life); torn(m, x, y, z, h, 1.7f * b + 0.006f, rim, rim, salt); torn(m, x - 0.01f, y, z, h * 0.98f, 1.3f * b, rim, lip, salt); torn(m, x - 0.02f, y, z, h * 0.95f, b, 0xFF0C0402, 0xFF050201, salt); }
    /** Teeth along the outside of the swing that is set now. */
    static void teeth(MagicMesh m, float a1, float r, float high, int many, float left) { for (int i = 0; i < many; i++) { float a = mix(from, to, (i + 0.4f) / many), b = mix(from, to, (i + 1.35f) / many), h = high * (0.7f + 0.5f * rnd(i, 91)) * (float) Math.sqrt(Math.max(0, sin(PI * (i + 0.8f) / many))) * left; if (b > a1 || h < 0.02f) continue; at(a, reach(a, r) - 0.06f, 0); m.node(px, py, pz, .5f, .5f, ink[2]); m.node(px, py, pz, .5f, .5f, ink[2]); at(b, reach(b, r) - 0.06f, 0); m.node(px, py, pz, .5f, .5f, ink[1]); at(b + 0.02f, reach(b, r) + h, 0); m.node(px, py, pz, .5f, .5f, ink[0]); m.net(SOFT, false, 2); } }

    // ------------------------------------------------------------------ the table of the ordinary cuts
    /** Per page and cut: tick at which the edge sets off, yaw, tilt, arm (0 right, 1 left), out, wide. The film moves his arms by the same table. */
    static final float[][][] CUTS = {
        {},
        {{0.6f, 0, -0.83f, 0, 3.6f, 1.75f}},
        {{0.4f, 0, 0.10f, 0, 3.0f, 1.1f}, {1.9f, 1.35f, 0.5f, 0, 3.0f, 1.1f}, {3.3f, 2.75f, -0.35f, 0, 3.1f, 1.1f}, {4.7f, 4.05f, 0.35f, 0, 3.0f, 1.1f}, {6.1f, 5.4f, -0.2f, 0, 3.2f, 1.3f}},
        {{1.2f, 0.12f, 0.5f, 0, 3.0f, 0.95f}, {3.2f, -0.16f, 3.55f, 1, 3.1f, 0.95f}, {5.2f, -0.1f, -0.65f, 0, 3.2f, 0.95f}, {7.2f, 0.14f, 2.45f, 1, 3.1f, 0.95f}, {9.2f, 0.05f, 0.05f, 0, 3.3f, 1.0f}, {11.2f, -0.08f, 3.9f, 1, 3.2f, 0.95f}, {13.2f, 0.18f, 0.85f, 0, 3.2f, 0.95f}, {15.2f, -0.18f, 3.0f, 1, 3.3f, 1.0f}, {17.2f, 0, -0.95f, 0, 3.4f, 1.05f}, {19.2f, 0, 3.98f, 1, 3.9f, 1.6f}},
        {{0.4f, 0, 0.10f, 0, 2.6f, 1.2f}},
        {{0.6f, 0, -0.75f, 0, 3.1f, 1.25f}, {4.2f, 0, 3.9f, 1, 3.1f, 1.25f}, {7.8f, 0, 0.10f, 0, 3.5f, 1.6f}},
        {{0.2f, -0.628f, -0.70f, 0, 3.0f, 1.15f}, {3.0f, -0.314f, 3.70f, 1, 3.05f, 1.15f}, {6.0f, 0, -0.70f, 0, 3.1f, 1.2f}, {9.0f, 0.314f, 3.70f, 1, 3.15f, 1.2f}, {12.0f, 0.628f, -0.80f, 0, 3.4f, 1.5f}},
        {{0.4f, 0, 0.35f, 0, 3.0f, 1.3f}},
        {{0.4f, 0, -0.72f, 0, 2.8f, 1.1f}, {3.0f, 0, 3.86f, 1, 2.8f, 1.1f}},
        {{0.3f, -0.24f, 0.20f, 0, 2.7f, 0.9f}, {1.5f, -0.12f, 3.3f, 1, 2.7f, 0.9f}, {2.7f, 0, 0.15f, 0, 2.7f, 0.9f}, {3.9f, 0.12f, 3.3f, 1, 2.7f, 0.9f}, {5.1f, 0.24f, 0.15f, 0, 2.7f, 0.9f}},
        {{0.4f, 0, -1.36f, 0, 3.3f, 1.2f}},
        {{0.4f, 0, 0.16f, 0, 4.2f, 1.5f}},
        {{0.4f, 0, -0.30f, 0, 2.9f, 1.1f}},
        {{0.2f, 0, -0.10f, 0, 3.9f, 1.3f}, {10, 1.9f, 0.05f, 0, 3.9f, 1.3f}, {20, 3.8f, -0.08f, 0, 3.9f, 1.3f}, {30, 5.7f, 0.05f, 0, 3.9f, 1.3f}, {40, 7.6f, -0.08f, 0, 3.9f, 1.3f}, {50, 9.5f, 0.05f, 0, 3.9f, 1.3f}},
        {{0.4f, 0.05f, 0.42f, 0, 3.0f, 1.1f}, {3.6f, -0.05f, 3.55f, 0, 3.0f, 1.1f}, {6.8f, 0, -0.95f, 0, 3.3f, 1.4f}},
        {{0.4f, 0, 0.16f, 0, 2.9f, 1.2f}},
        {{0.4f, 0, 0.30f, 0, 3.2f, 1.4f}},
        {{0.4f, 0, 1.36f, 0, 3.7f, 1.6f}}
    };
    static final float SPAN = 2.4f, FROM = -2.05f, TO = 1.85f;
    /** The first cut meets what stands in front of him this long after it set off. */
    static final float MEET = 0.75f;
    static void aim(float[] c) { swing(0, low + (own ? 1.245f : 1.345f), 0, c[1], c[2], FROM, TO, SPAN); }
    /** One line of the table: the swing with everything that belongs to it. */
    private static void cut(MagicMesh m, float[] c, float t, float rich, float shut, int salt) { float k = t - c[0]; if (k < -1.2f) return; aim(c); float broad = slim && own ? 0.22f * c[5] : c[5], dish = (own ? -0.40f : -0.19f) * broad; if (rich > 0.3f) gust(m, k, 0.9f * c[4], Math.round(44 * rich), Math.round(20 * rich), salt + 50); if (vy * vy > 0.2f) { furrow(m, k, c[4], shut); aim(c); } stroke(m, k, c[4], broad, dish, rich, 2.2f, salt); lead(m, k, c[4], 0.72f); }

    /** The blade of light leaves the swing at its middle and runs on to len, its furrow under it; there it bites. */
    private static void flies(MagicMesh m, float[] c, float t, float speed, float len, float size, float wide, float rich, float ditch, float shut, int salt) {
        float q = t - c[0] - MEET, pos = c[4] + speed * q, x = cos(c[1]), z = sin(c[1]); if (q <= 0) return; thrown(m, q + 0.4f, 0, low + 1.3f, 0, c[1], c[2], pos, size * (0.8f + 0.2f * ease(q / 4)), wide, 1 - smooth((pos - len + 0.4f) / (2.2f * speed)), rich, salt);
        if (ditch > 0) { trench(m, c[1], 2.6f, Math.min(len + 1, pos), ditch, 1 - smooth((q - 5) / 10), shut, salt + 40); } plume(m, c[1], q, speed, 2.6f, len + 1, 0.7f + 0.3f * size, Math.round(16 + 26 * rich), Math.round(8 + 10 * rich), salt + 50); if (Math.abs(c[1]) < 0.1f) { aim(c); hit(m, len, low + 1.27f, 0, 0.42f, q - (len - c[4]) / speed, 0.7f + 0.4f * rich, salt + 60); }
    }
    /** The way he ran with the edge held out: one long blade of light at his right side, drawn while he runs. */
    private static void lane(MagicMesh m, float k, float far, float y, float wide, int salt) {
        if (k <= 0 || k > 8) return; float head = far * ease(k / 1.7f) + 0.6f, tail = (far + 0.4f) * 0.85f * smooth((k - 1.2f) / 5), gone = smooth((k - 2.4f) / 4.4f); float side = own ? 1.05f : 0.95f;
        for (int pass = 0; pass < 3; pass++) { for (int i = 0; i <= 28; i++) { float f = i / 28f, x = mix(tail, head, f), s = (float) Math.pow(Math.max(0, sin(PI * (0.01f + 0.97f * (float) Math.pow(f, 1.4f)))), 0.7f), bow = 0.25f * sin(PI * f), al = clamp(1.05f - gone * (1.9f - f)) * smooth(f * 5); for (int q = 0; q < 4; q++) { float d = q == 0 ? 0 : q == 1 ? 0.16f : q == 2 ? 0.52f : 1; m.node(x, y + 0.18f * wide * d * s + (pass == 0 ? -0.10f : pass == 1 ? 0.08f : 0.04f) * s * sin(PI * (float) Math.sqrt(d)), side + bow - (pass == 2 ? 0.45f : 1) * wide * s * d, 0.004f + 0.49f * d, 0.04f + 0.92f * x / (far + 1), alpha(pass == 0 ? blend(ink[2], ink[3], d) : pass == 1 ? blend(ink[0], ink[2], d) : ink[0], al)); } } m.net(OWN, false, 4); }
        for (int i = 0; i < 22; i++) { float l = 1.5f + 3 * rnd(i, salt), x1 = head + (own ? 7 * rnd(i, salt + 4) : 0) - 0.75f * far * rnd(i, salt + 1) * rnd(i, salt + 1), a = TAU * rnd(i, salt + 2), R = 0.75f + 0.55f * rnd(i, salt + 3), x0 = Math.max(0.2f, x1 - l); if (x1 - x0 < 0.3f) continue; needle(m, x0, Math.max(low + 0.05f, y - 0.1f + R * 0.9f * sin(a)), R * cos(a), x1 - x0, 0, 0, 0.012f * (1 - gone), 0.8f, ink[3], i % 2 == 0 ? ink[0] : ink[2], false); }
    }
    /** Grass that falls behind a low cut: short green blades, thrown up a hand and lying down again. */
    private static void mown(MagicMesh m, float t, float speed, float x1, float half, int salt) { for (int i = 0, n = m.some(40, 18); i < n; i++) { float x = 2.4f + (x1 - 2.4f) * rnd(i, salt), q = (t - (x - 2.4f) / speed) / (8 + 6 * rnd(i, salt + 1)); if (q <= 0 || q >= 1) continue; float z = half * 2 * (rnd(i, salt + 2) - 0.5f), h = 3.4f * (0.15f + 0.5f * rnd(i, salt + 3)) * q * (1 - q), b = i + 7 * q; needle(m, x + 0.8f * q, low + 0.04f + h, z, 0.18f * cos(b), 0.12f * sin(b * 1.6f), 0.18f * sin(b), 0.024f, 0.4f, 0xFF4E7A2A, 0xFF8FBE4C, false); } }
    /** Earth torn up by a cut from below: clods and dust go up with the edge and come down again. */
    private static void spray(MagicMesh m, float k, float x0, float x1, int salt) { if (k <= 0) return; for (int i = 0, n = m.some(44, 20); i < n; i++) { float q = k - 1.2f * rnd(i, salt), v = 0.25f + 0.40f * rnd(i, salt + 1), h = v * q - 0.028f * q * q; if (q <= 0 || h < -0.1f) continue; float x = mix(x0, x1, rnd(i, salt + 2)) + 0.05f * q, z = 0.30f * (rnd(i, salt + 3) - 0.5f) * (1 + 0.5f * q), life = q / (v / 0.028f); if (i % 2 == 0) m.sprite(SMOKE, false, x, low + 0.15f + 0.7f * h, z, 0.18f + 0.5f * ease(life), i + 0.1f * q, alpha(DUST, 0.7f * smooth(q) * (1 - life * life))); else { float s = 0.03f + 0.045f * rnd(i, salt + 4), b = i + 0.5f * q; needle(m, x - s * cos(b), low + h - s * sin(b), z - s, 2 * s * cos(b), 2 * s * sin(b), 2 * s, 0.7f * s, 0.45f, SOIL, i % 4 == 1 ? 0xFF7A5A3A : 0xFF5F8A34, false); } } }

    private static void page(MagicMesh m, int spell, float t, float dur, float len) {
        float[][] c = CUTS[spell]; float shut = smooth((t - dur + 7) / 6), chest = low + 1.27f, X = before(len), Y = chest + 0.15f; if (spell > 13) ink = STEEL; slim = spell != 6 && spell != 17;
        switch (spell) {
            case 1 -> { cut(m, c[0], t, 1, shut, 60); for (int i = 0; i < 3; i++) { float o = 0.62f * (i - 1), k = t - 1.1f - 0.35f * i, L = i == 1 ? 4.6f : 3.7f; slash(m, X, Y + 0.7f * o, 0.75f * o, 0.72f, -1, 0.30f, L, 0.46f, k, 2.4f, 0.5f, 210 + 30 * i); rip(m, X + 0.04f, Y + 0.7f * o, 0.75f * o, 2.29f + 0.06f * (i - 1), 0.74f * L, 0.085f, k - 1.6f, 13, 310 + 9 * i); } aim(c[0]); hit(m, len, chest, 0, 0.42f, t - 0.6f - MEET, 1.1f, 200); }
            case 2 -> { for (int i = 0; i < 5; i++) if (!own) cut(m, c[i], t, i == 0 || i == 4 ? 0.6f : 0.4f, shut, 60 + 100 * i); for (int i = 0; i < 13; i++) { float k = t - 0.7f - 0.62f * i, a = 2.39996f * i + 0.5f * rnd(i, 701); wire(m, X + 0.03f * i, Y + 1.9f * (rnd(i, 702) - 0.40f), 3.4f * (rnd(i, 703) - 0.5f), a, 3.6f + 3.6f * rnd(i, 704), 0.020f + 0.016f * rnd(i, 705), k, 12.5f - 0.62f * i); if (i % 4 == 0) { swing(0, 0, 0, 0, a, FROM, TO, SPAN); sparks(m, X, Y, 0, k - 0.4f, 12, 6, 0.5f, 710 + 10 * i); } } aim(c[0]); hit(m, len, chest, 0, 0.42f, t - 0.4f - MEET, 0.7f, 800); aim(c[3]); hit(m, len, chest + 0.1f, 0, 0.40f, t - 12.6f, 0.9f, 840); }      // hairs of light on hairs of light, and all of them snap at once
            case 3 -> { for (int i = 0; i < 10; i++) cut(m, c[i], t, i == 9 ? 0.9f : 0.25f, shut, 60 + 100 * i); for (int i = 0; i < 10; i++) { ink = i % 3 == 1 ? NIGHT : LIGHT; slash(m, X, Y + 0.6f * (rnd(i, 1690) - 0.5f), 0.8f * (rnd(i, 1691) - 0.5f), 2.2f * i + 0.6f * rnd(i, 1692), i % 2 == 0 ? 1 : -1, 0.35f + 0.5f * rnd(i, 1693), i > 7 ? 5.6f : 2.6f + 1.8f * rnd(i, 1694), i > 7 ? 0.7f : 0.28f + 0.22f * rnd(i, 1695), t - c[i][0] - 0.6f, i > 7 ? 2.6f : 1.5f, i > 7 ? 0.6f : 0.2f, 1650 + 3 * i); } ink = LIGHT; for (int i = 0; i < 10; i++) { aim(c[i]); float k = t - c[i][0] - MEET, y = chest + 0.55f * (rnd(i, 1700) - 0.55f), z = 0.22f * (rnd(i, 1701) - 0.5f); if (k > 0) open(m, len - 0.262f, y, z, 0.24f + 0.14f * (i == 9 ? 1 : rnd(i, 1702)), k, 7, 1710 + 10 * i); if (i % 3 == 0 || i == 9) { bite(m, len, y, z, k, i == 9 ? 1.2f : 0.6f, 1810 + 10 * i); sparks(m, len - 0.3f, y, z, k, i == 9 ? 34 : 8, i == 9 ? 16 : 4, 0.6f, 1910 + 10 * i); } } }
            case 4, 15 -> { float far = Math.max(1.5f, len), k = t - c[0][0]; lane(m, k, far, chest, c[0][5], 60); swing(far, chest + 0.07f, 0, 0, c[0][2], FROM, TO, SPAN); stroke(m, k - 0.9f, c[0][4], c[0][5], -0.19f * c[0][5], own ? 0.5f : 0.9f, 2.2f, 160); gust(m, k - 0.9f, 2.4f, 20, 10, 170); plume(m, 0, k, 6, 0.4f, far, 1.2f, 30, 14, 180); if (k > 0.8f && k < 17) { float o = 1 - smooth((k - 9) / 8), x1 = spell == 4 ? far + 16 : far, side = own ? 0.95f : 0.85f; needle(m, 0.6f, chest - 0.15f, side, (x1 - 0.6f) * ease(k / 3), 0.1f, spell == 4 ? -0.5f * side : 0, 0.035f * o, 0.7f, ink[3], ink[2], false); needle(m, 0.6f, chest - 0.14f, side, (x1 - 0.6f) * ease(k / 3), 0.1f, spell == 4 ? -0.5f * side : 0, 0.014f * o, 0.7f, ink[1], ink[0], false); if (spell == 4 && len > 3) slash(m, far + 5, low + 1.1f, 0, PI / 2, 1, 0.22f, 9, 0.8f, k - 1, 3.5f, 0.6f, 190); } swing(0, 0, 0, 0, c[0][2], FROM, TO, SPAN); }
            case 5 -> { for (int i = 0; i < 3; i++) cut(m, c[i], t, i == 2 ? 0.9f : 0.5f, shut, 60 + 100 * i); for (int i = 0; i < 3; i++) { aim(c[i]); float k = t - c[i][0] - MEET, pos = c[i][4] + 5 * k; if (!own && len > 4 && k > 0 && pos < len + 6) thrown(m, k + 0.4f, 0, chest, 0, 0, c[i][2], Math.min(pos, len + 1), i == 2 ? 1.7f : 1.3f, i == 2 ? 1.2f : 0.9f, 1 - smooth((pos - len + 1) / 7), 0.2f, 560 + 100 * i); aim(c[i]); hit(m, len, chest - 0.05f, 0, i == 2 ? 0.44f : 0.36f, k - Math.max(0, len - c[i][4]) / 5, i == 2 ? 1.2f : 0.6f, 500 + 40 * i); } float k = t - 1.3f; wire(m, X, Y, 0, 0.72f, 6.2f, 0.035f, k, 3); k = t - 4.9f; slash(m, X, Y, 0, 0.55f, 1, 0.42f, 5.2f, 0.42f, k, 2.4f, 0.2f, 580); if (k > 0 && k < 6) { across(X, Y, 0, 0.55f, 1, 0.42f, 5.2f, 1.5f); teeth(m, hand(k), round(0.42f, 5.2f), 0.44f, 15, 1 - smooth((k - 2.2f) / 3)); } k = t - 8.5f; slash(m, X, Y, 0, PI / 2 + 0.12f, 1, 0.30f, 7.4f, 1.7f, k, 3, 0.75f, 590); rip(m, X + 0.05f, Y, 0, 0.12f, 5, 0.13f, k - 2.4f, 12, 595); }      // the edge is another one each time: a wire, a saw, a cleaver
            case 6 -> { for (int i = 0; i < 5; i++) { float k = t - c[i][0], q = k - MEET, go = c[i][4] + 2.6f * q; cut(m, c[i], t, i == 4 ? 0.7f : 0.35f, shut, 60 + 100 * i); if (q > 0) { if (go < 9.5f) thrown(m, q + 0.4f, 0, chest, 0, c[i][1], c[i][2], go, i == 4 ? 1.7f : 1.25f, i == 4 ? 1.2f : 0.85f, 1 - smooth((go - 5.2f) / 3.6f), i == 4 ? 0.6f : 0.25f, 110 + 100 * i); trench(m, c[i][1], i % 4 == 0 ? 2.4f : 3.4f, Math.min(7, go), i % 4 == 0 ? 0.10f : 0.05f, i % 4 == 0 ? 1 - smooth((q - 3) / 10) : 0, shut, 600 + i); plume(m, c[i][1], q, 2.6f, 2.4f, 7, 1, 10, 5, 610 + 10 * i); } } aim(c[2]); hit(m, len, chest, 0, 0.40f, t - c[2][0] - MEET - (len - c[2][4]) / 2.6f, 0.9f, 700); aim(c[4]); hit(m, len, chest + 0.05f, 0.02f, 0.44f, t - c[4][0] - 1.6f, 1.2f, 740); }
            case 7, 16 -> { cut(m, c[0], t, 0.9f, shut, 60); flies(m, c[0], t, 2.4f, len, spell == 7 ? 2.3f : 2.0f, spell == 7 ? 1.7f : 1.5f, own ? 0.3f : 0.9f, 0.13f, shut, 160); float k = t - 1.7f; if (spell == 7) slash(m, X, Y - 0.1f, 0, PI / 2, 1, 0.62f, 8.2f, 1.5f, k, 4.5f, 1, 190); else { slash(m, X, Y + 0.7f, 0.5f, -0.25f, 1, 1.12f, 4.8f, 1.35f, k, 6, 0.5f, 190); wire(m, X, low + 0.15f, 0, 0.02f, 6, 0.025f, k - 2, 8); } }
            case 8 -> { for (int i = 0; i < 2; i++) { cut(m, c[i], t, 0.6f, shut, 60 + 100 * i); flies(m, c[i], t, i == 0 ? 1.8f : 2.9f, len, 1.9f, 1.3f, own ? 0.2f : 0.3f, 0.08f, shut, 260 + 100 * i); float k = t - 1.2f - 2.6f * i, a = i == 0 ? 0.80f : 2.34f; slash(m, X, Y, 0, i == 0 ? 0.76f : 0.76f, i == 0 ? -1 : 1, 0.13f, 6.6f, 0.62f, k, 2.2f, 0.2f, 280 + 40 * i); rip(m, X + 0.03f * i, Y, 0, a + (i == 0 ? 1.52f : -1.52f), 4.6f, 0.11f, k - 1.6f, 17 - 2.6f * i, 290 + 40 * i); } }
            case 9 -> { for (int i = 0; i < 5; i++) { cut(m, c[i], t, 0.18f, shut, 60 + 100 * i); flies(m, c[i], t, 1.8f, i == 2 ? len : len + 1.5f, 1.35f, 0.95f, 0.12f, 0, shut, 600 + 100 * i); float a = 1.257f * i + 0.4f; slash(m, X, Y + 1.05f * sin(a), 1.7f * cos(a), a, 1, 1.25f, 2.5f, 0.62f, t - c[i][0] - 1.6f, 7.5f - 0.5f * i, 0.2f, 620 + 100 * i); } }
            case 10 -> { float q = t - c[0][0] - MEET, front = c[0][4] + 7 * q, end = Math.min(len, front), stay = 1 - smooth((q - 3) / 7); cut(m, c[0], t, 0.9f, shut, 60); if (q > 0) { if (front < len + 9) thrown(m, q + 0.6f, 0, low + 1.9f, 0, 0, -1.36f, Math.min(front, len + 0.5f), 2.1f, 1.5f, 1 - smooth((front - len + 3) / 9), 0.7f, 160); trench(m, 0, 1.8f, end, 0.12f, 1 - smooth((q - 5) / 12), shut, 200); plume(m, 0, q, 7, 2, len, 1.2f, 36, 16, 210); if (stay > 0) for (int i = 0; i < 3; i++) needle(m, 2, low + 0.7f + 0.75f * i, 0.12f * (i - 1), end - 2, 0.25f * i, 0, (0.030f - 0.006f * i) * stay, 0.7f, ink[3], blend(ink[2], ink[0], stay), false); } float k = t - 1.8f; rip(m, X, low + 4.6f, 0, PI / 2, 9.2f, 0.10f, k, 17, 230); if (k > 0 && k < 5) wire(m, X - 0.05f, low + 5.2f, 0, PI / 2, 10.4f, 0.05f, k, 2.5f); }
            case 11 -> { for (int i = 0; i < 3; i++) { float k = t - c[0][0] - 1.5f * i, R = 3.2f + 1.0f * i; swing(0, low + 0.7f + 0.75f * i, 0, 0.7f * i, 0.16f - 0.10f * i, -3.6f, 3.4f, 4.2f); stroke(m, k, R, 1.1f + 0.15f * i, -0.28f, 0.75f, 3.2f, 60 + 100 * i); if (i == 0) lead(m, k, 3, 0.72f); } for (int i = 0, n = m.some(54, 24); i < n; i++) { float q = (t - 0.8f - 5 * rnd(i, 401)) / (9 + 7 * rnd(i, 402)); if (q <= 0 || q >= 1) continue; float a = TAU * rnd(i, 403) - 3.4f * ease(q), R = 1.6f + 3.6f * rnd(i, 404) + 0.8f * q, y = low + 0.15f + 2.8f * q * rnd(i, 405); if (i % 3 == 0) m.sprite(SMOKE, false, cos(a) * R, y, sin(a) * R, 0.25f + 0.5f * q, i + q, alpha(DUST, 0.55f * smooth(q * 8) * (1 - q * q))); else needle(m, cos(a) * R, y, sin(a) * R, sin(a) * 0.35f, 0.08f, -cos(a) * 0.35f, 0.022f * (1 - q), 0.4f, 0xFF4E7A2A, i % 3 == 1 ? 0xFF8FBE4C : ink[2], false); } swing(0, chest, 0, 0, 0.12f, FROM, TO, SPAN); hit(m, len, chest, 0, 0.44f, t - c[0][0] - 1.6f, 1.1f, 500); for (int i = 0; i < 5; i++) { float k = t - 4 - 2.4f * i; if (k <= 0 || k > 10) continue; swing(0, low + 0.35f + 0.52f * i, 0, 1.3f * i, 0.10f * (i % 2 == 0 ? 1 : -1), -3.6f, 3.4f, 5); stroke(m, k, 4.2f - 0.35f * i, 0.42f, -0.05f, 0.35f, 4, 520 + 10 * i); } }
            case 12 -> { cut(m, c[0], t, 0.45f, shut, 60); float q = t - c[0][0] - MEET, pos = c[0][4] + 1.6f * q; if (q > 0) { swing(0, low + 0.42f, 0, 0, 0.03f, FROM, TO, SPAN); thrown(m, q + 0.4f, 0, low + 0.42f, 0, 0, 0.03f, pos, 1.6f, 1.1f, 1 - smooth((pos - len + 0.2f) / 4), 0.7f, 160); plume(m, 0, q, 1.6f, 2.4f, len + 1, 0.9f, 34, 16, 200); mown(m, q, 1.6f, len + 1, 1.5f, 300); } swing(0, 0, 0, 0, 0.03f, FROM, TO, SPAN); hit(m, len, low + 0.42f, 0, 0.21f, q - (len - c[0][4]) / 1.6f, 0.8f, 340); for (int i = 0; i < 2; i++) slash(m, X, low + 0.34f + 0.26f * i, 0.25f - 0.5f * i, PI / 2, i == 0 ? 1 : -1, 0.24f, 4.4f - 0.8f * i, 0.30f, t - 2.4f - 2.2f * i, 4, 0.5f, 350 + 20 * i); }
            case 13 -> { ink = NIGHT; for (int i = 0; i < 6; i++) { float k = t - c[i][0]; if (k < -1 || k > 11) continue; swing(0, low + 0.62f, 0, c[i][1], c[i][2], -3.7f, 3.2f, 3.4f); stroke(m, k, c[i][4], c[i][5], -0.24f, 0.8f, 5.5f, 60 + 100 * i); lead(m, k, c[i][4], 0.72f); gust(m, k, 3.4f, 50, 22, 700 + 10 * i); swing(0, 0, 0, 0, c[i][2], FROM, TO, SPAN); ink = LIGHT; hit(m, len - 0.6f, low + 0.62f + 0.12f * (i % 3), 0, 0.21f, k - 1.4f, 0.8f, 800 + 40 * i); ink = NIGHT; slash(m, X, low + 1.35f + 0.25f * (i % 3), 0.5f * (i % 3 - 1), (i % 2 == 0 ? 0.55f : 1.15f) + 0.25f * (i % 3), i % 2 == 0 ? 1 : -1, 0.95f, 3.9f + 0.5f * (i % 3), 0.95f, k - 0.2f, 6.5f, 0.3f, 840 + 40 * i); } }
            case 14 -> { for (int i = 0; i < 3; i++) cut(m, c[i], t, i == 2 ? 0.8f : 0.5f, shut, 60 + 100 * i); for (int i = 0; i < 3; i++) { aim(c[i]); hit(m, len, chest - 0.05f, 0, i == 2 ? 0.42f : 0.36f, t - c[i][0] - MEET, i == 2 ? 1.1f : 0.6f, 500 + 40 * i); float a = i == 0 ? 2.25f : i == 1 ? 0.89f : PI / 2, L = i == 2 ? 6 : 4.8f, k = t - c[i][0] - 0.8f; slash(m, X, low + 0.3f + 0.5f * L * sin(a), 0.5f * L * cos(a), a - PI / 2, i == 0 ? -1 : 1, 0.16f, L, i == 2 ? 0.75f : 0.36f, k, i == 2 ? 3.5f : 7.4f - 3 * i, i == 2 ? 0.7f : 0.3f, 560 + 20 * i); } }
            case 17 -> { float k = t - c[0][0]; cut(m, c[0], t, 1, shut, 60); trench(m, 0, 0.9f, Math.min(len + 0.4f, 0.9f + 6 * k), 0.16f, 1 - smooth((k - 3) / 10), shut, 200); spray(m, k - 0.5f, 1.2f, len, 230); aim(c[0]); hit(m, len, chest, 0, 0.42f, k - 0.9f, 1.2f, 300); }
            default -> {}
        }
    }

    // ------------------------------------------------------------------ the cuts that go through space
    private static final int DARK = 0xFF040203, WALL = 0xFF3A1C06;
    /** Ultimate: he cuts the air nineteen times while he gathers, then three great ones. */
    static final float WINDUP = 140; static final int STILL = 19;
    static float drawn(int i) { return 14 + 104 * (float) Math.pow(i / (STILL - 1f), 0.66f); }
    static final float[][][] GREAT = {new float[STILL + 3][], {{0.5f, 0, -1.22f, 2, 9.0f, 3.0f}}, {{3.77f, 0, -0.06f, 0, 7.2f, 2.9f}},
        {{0.5f, 0, -0.62f, 0, 4.2f, 2.0f}}, {{0.4f, -0.42f, -0.62f, 0, 3.8f, 1.5f}, {2.7f, 0.42f, 3.55f, 0, 3.8f, 1.5f}, {5.0f, -0.21f, 0.55f, 0, 3.8f, 1.5f}, {7.3f, 0.21f, 3.85f, 0, 3.8f, 1.5f}, {9.6f, 0, 0.10f, 0, 4.8f, 2.4f}},
        {{5.0f, 0, -1.36f, 2, 9.0f, 3.2f}}, {{0.6f, 0, -1.36f, 0, 6.5f, 2.4f}}};
    static { for (int i = 0; i < STILL; i++) { float way = i % 2 == 0 ? 0 : 3.1416f; GREAT[0][i] = new float[]{drawn(i), 0.9f * (rnd(i, 501) - 0.5f), way + (i % 2 == 0 ? 1 : -1) * 1.9f * (rnd(i, 502) - 0.42f), i % 2, 3.0f + 0.5f * rnd(i, 503), 0.9f}; }
        GREAT[0][STILL] = new float[]{139.3f, 0, -0.62f, 0, 15.5f, 4.2f}; GREAT[0][STILL + 1] = new float[]{149.3f, 0, 3.76f, 1, 15.5f, 4.2f}; GREAT[0][STILL + 2] = new float[]{159.3f, 0, 0.04f, 2, 16.5f, 5.0f}; }

    // ------------------------------------------------------------------ the wound
    private static float lx, ly, lz, ex, ey, ez, wx, wy, wz, dx, dy, dz; private static boolean straight;
    /** The wound lies on the swing that is set now, r out from its middle. */
    static void bent() { straight = false; }
    /** The wound stands along a line: from, to, the way it opens, the way it goes down. */
    static void line(float x0, float y0, float z0, float x1, float y1, float z1, float ax, float ay, float az, float bx, float by, float bz) { straight = true; lx = x0; ly = y0; lz = z0; ex = x1 - x0; ey = y1 - y0; ez = z1 - z0; wx = ax; wy = ay; wz = az; dx = bx; dy = by; dz = bz; }
    /** s along the wound 0..1 (between the angles a0 and a1 on a swing), w across it, d down into it. */
    private static void spot(float s, float a0, float a1, float r, float w, float d) { if (straight) { px = lx + ex * s + wx * w + dx * d; py = Math.max(low, ly + ey * s + wy * w + dy * d); pz = lz + ez * s + wz * w + dz * d; } else { float a = mix(a0, a1, s); at(a, reach(a, r) + d, w); } }
    /** on 0..1 how far it has run, open 0..1.3 how far it stands open, broad = half its breadth, deep = how far down it goes. */
    static void rift(MagicMesh m, float a0, float a1, float r, float on, float open, float broad, float deep, float t, int cols, int salt) {
        if (on <= 0.02f || open <= 0.01f) return; cols = m.some(cols, 5); float s0 = 0.5f - 0.5f * on, s1 = 0.5f + 0.5f * on; int lights = calmly ? 0 : cols * 2 / 3;
        for (int part = 0; part < 3; part++) {        // the dark with its walls, then the lips, then the light that spills over them
            for (int side = part == 0 ? 0 : -1; side < 2; side += part == 0 ? 2 : 2) { for (int i = 0; i <= cols; i++) { float f = i / (float) cols, u = 2 * f - 1, s = mix(s0, s1, f), body = (float) Math.pow(Math.max(0, 1 - u * u), 0.7f), w = broad * open * body, wl = w * jag(i, salt), wr = w * jag(i, salt + 1), lip = (0.05f * broad + 0.10f * w) * body;
                    if (part == 0) { spot(s, a0, a1, r, -wl, 0); m.node(px, py, pz, .5f, .5f, blend(ink[3], WALL, 0.45f)); spot(s, a0, a1, r, -0.70f * wl, 0.35f * deep * body); m.node(px, py, pz, .5f, .5f, WALL); spot(s, a0, a1, r, -0.30f * wl, deep * body); m.node(px, py, pz, .5f, .5f, DARK); spot(s, a0, a1, r, 0.34f * wr, deep * body); m.node(px, py, pz, .5f, .5f, DARK); spot(s, a0, a1, r, 0.74f * wr, 0.35f * deep * body); m.node(px, py, pz, .5f, .5f, DARK); spot(s, a0, a1, r, wr, 0); m.node(px, py, pz, .5f, .5f, WALL); }
                    else { float b = side * (side < 0 ? wl : wr), curl = 0.45f * broad * open * body * (0.3f + rnd(i / 2, salt + 4 + side)); if (part == 1) { spot(s, a0, a1, r, b - side * 0.35f * lip, 0.12f * deep * body); m.node(px, py, pz, .5f, .5f, ink[3]); spot(s, a0, a1, r, b, 0); m.node(px, py, pz, .5f, .5f, ink[0]); spot(s, a0, a1, r, b + side * lip, -0.4f * curl); m.node(px, py, pz, .5f, .5f, ink[0]); spot(s, a0, a1, r, b + side * 1.5f * lip, -curl); m.node(px, py, pz, .5f, .5f, ink[2]); }
                        else { spot(s, a0, a1, r, b, -0.02f); m.node(px, py, pz, .5f, .5f, alpha(ink[2], 0.42f)); spot(s, a0, a1, r, b + side * (3.2f * lip + 0.16f * broad * body), -curl); m.node(px, py, pz, .98f, .5f, alpha(ink[3], 0.42f)); } } }
                m.net(SOFT, part == 2, part == 0 ? 6 : part == 1 ? 4 : 2); } }
        // far lights and long thin streaks down in the dark
        for (int i = 0; i < lights; i++) { float s = mix(s0, s1, (i + rnd(i, salt + 8)) / lights), u = (s - 0.5f) * 2 / on, body = (float) Math.pow(Math.max(0, 1 - u * u), 0.7f), w = broad * open * body * 1.1f * (rnd(i, salt + 9) - 0.5f), d = deep * body * (0.25f + 0.6f * rnd(i, salt + 10)); float drift = 0.05f * sin(t * 0.2f + i); spot(s, a0, a1, r, w, d); float x = px, y = py, z = pz, b = 0.6f + 0.4f * sin(t * 0.9f + 2.1f * i); if (i % 3 == 0) { spot(Math.min(s1, s + 0.05f + 0.06f * rnd(i, salt + 11)), a0, a1, r, w * 0.8f + drift, d); needle(m, x, y, z, px - x, py - y, pz - z, 0.014f * broad + 0.008f, 0.6f, ink[4], ink[1], false); } else m.sprite(SOFT, true, x, y, z, (0.05f + 0.10f * rnd(i, salt + 12)) * (0.5f + 0.5f * broad), 0, alpha(i % 3 == 1 ? ink[0] : ink[2], body * b)); }
    }
    /** Torn in long pieces, a few of them much longer than the others. */
    static boolean calmly;
    static float jag(int i, int salt) { float a = rnd(i, salt), b = rnd(i / 3, salt + 2); if (calmly) return 0.62f + 0.40f * a; return 0.42f + 0.50f * a + (a > 0.78f ? 0.65f : 0) + 0.25f * b; }
    /** Pieces of the picture that break out of the lips: thin plates, bright on one edge, they turn and fall. */
    static void shards(MagicMesh m, float a0, float a1, float r, float k, float broad, int many, int salt) {
        if (k <= 0) return; many = m.some(many, 3); for (int i = 0; i < many; i++) { float life = 9 + 9 * rnd(i, salt), q = k / life; if (q >= 1) continue; float side = i % 2 == 0 ? 1 : -1, go = ease(q) * broad * (1.0f + 2.4f * rnd(i, salt + 1)); spot(0.1f + 0.8f * (i + rnd(i, salt + 2)) / many, a0, a1, r, side * (broad * 0.5f + go), -broad * 1.2f * ease(q) * rnd(i, salt + 3)); float y = py - 0.010f * k * k * rnd(i, salt + 4), h = broad * (0.08f + 0.20f * rnd(i, salt + 5)) * (1 - q * q), a = i + k * 0.35f * side, b = 0.7f * i + k * 0.22f; if (y < low) continue;
            float ux = cos(a), uy = sin(a), uz = 0.4f * sin(b), ox = -0.17f * sin(a) * cos(b), oy = 0.17f * cos(a) * cos(b), oz = 0.17f * sin(b); int c0 = blend(ink[0], ink[2], 0.5f + 0.5f * sin(b * 2)), c1 = blend(ink[1], ink[3], 0.5f - 0.5f * sin(b * 2));
            m.node(px - ux * h, y - uy * h, pz - uz * h, .5f, .5f, c0); m.node(px - ux * h, y - uy * h, pz - uz * h, .5f, .5f, c0); m.node(px + ox * h, y + oy * h, pz + oz * h, .5f, .5f, c0); m.node(px - ox * h * 0.6f, y - oy * h * 0.6f, pz - oz * h * 0.6f, .5f, .5f, c1); m.node(px + ux * 1.3f * h, y + uy * 1.3f * h, pz + uz * 1.3f * h, .5f, .5f, c1); m.node(px + ux * 1.3f * h, y + uy * 1.3f * h, pz + uz * 1.3f * h, .5f, .5f, c1); m.net(SOFT, false, 2); }
    }
    private static float jolt(float k) { return k < 0 ? 0 : 0.35f * (float) Math.exp(-0.45f * k) * cos(k * 2.6f); }
    /** Runs open in two ticks, a jolt, then it claps shut in two. */
    static float gape(float k, float shut) { return k <= 0 ? 0 : ease(k / 1.8f) * (1 + jolt(k - 1.2f)) * (1 - clamp((k - shut) / 2.2f) * clamp((k - shut) / 2.2f)); }
    /** The clap: light runs along the closed line, dust of light falls out of it. */
    private static void clap(MagicMesh m, float a0, float a1, float r, float k, float big, int many, int salt) {
        if (k <= 0 || k > 14) return; many = m.some(many, 2); float g = ease(k / 1.6f), end = 1 - smooth((k - 0.6f) / 3.4f); int cols = big < 1 ? 7 : 20; if (end > 0) for (int pass = 0; pass < 2; pass++) { for (int i = 0; i <= cols; i++) { float f = i / (float) cols; spot(f, a0, a1, r, 0, 0); float x = px, y = py, z = pz; spot(f + 0.01f, a0, a1, r, 0, 0); wide(m, x, y, z, px - x, py - y, pz - z, big * (pass == 0 ? 0.07f : 0.028f) * end * (0.5f + rnd(i, salt)) * (float) Math.pow(Math.max(0, sin(PI * f)), 0.4f) * smooth((g * 1.1f - Math.abs(2 * f - 1)) * 6), pass == 0 ? ink[2] : ink[0]); } m.net(SOFT, false, 2); }
        for (int i = 0; i < many; i++) { float life = 5 + 9 * rnd(i, salt + 1), q = k - 1.2f * rnd(i, salt + 2); if (q <= 0 || q >= life) continue; float side = i % 2 == 0 ? 1 : -1, v = big * (0.10f + 0.30f * rnd(i, salt + 3)), o = v * (1 - (float) Math.exp(-0.3f * q)) / 0.3f, sl = v * (float) Math.exp(-0.3f * q); float s = 0.06f + 0.88f * rnd(i, salt + 4); spot(s, a0, a1, r, side * o, -0.3f * o); float x = px, y = py - 0.006f * q * q, z = pz; spot(s, a0, a1, r, side * (o - 2.2f * sl), -0.3f * (o - 2.2f * sl)); if (y < low) continue; int c = blend(ink[0], ink[3], q / life); needle(m, px, Math.max(low, py - 0.006f * q * q), pz, x - px, y - py, z - pz, 0.012f * (0.6f + 0.4f * big) * (1 - q / life), 0.8f, ink[3], c, false); }
    }

    // ------------------------------------------------------------------ the pages
    private static void great(MagicMesh m, int n, float t, float dur, float len) { switch (n) { case FINAL -> last(m, t, dur, len); case SCYTHE -> scythe(m, t, dur, len); case ORIGIN_FLASH -> flash(m, t, dur, len); case BARRAGE -> barrage(m, t, dur, len); case EON -> eon(m, t, dur, len); default -> sovereign(m, t, dur, len); } }
    private static void sweep(MagicMesh m, float[] c, float t, float rich, float tear, int salt) { float k = t - c[0]; if (k < -1.2f) return; aim(c); stroke(m, k, c[4], c[5], (own ? -0.40f : -0.19f) * c[5], rich, tear, salt); lead(m, k, Math.min(c[4], 3.6f), 0.72f); }

    /** Dimension-Cleaving Heaven: every cut of the wind-up leaves a hair in the air; stillness; then the sky is cut twice across and once through, and all of it stands open until the third blow claps it shut. */
    private static void heaven(MagicMesh m, float t, float dur, float r) {
        float[][] c = GREAT[0]; float k = t - WINDUP, calm = smooth((t - 122) / 6) * (k < 0 ? 1 : 0), shut = smooth((t - dur + 12) / 11), chest = low + 1.27f;
        for (int i = 0; i < STILL; i++) { float q = t - c[i][0]; if (q <= -1.2f) continue; sweep(m, c[i], t, 0.28f, 1.2f, 60 + 40 * i); if (q > 0.3f && k < 24) hair(m, i, q, t, k, calm, r); }
        // what gathers: dust of light is drawn along the hairs to his hands while he stands still
        if (t > 20 && k < 0) for (int i = 0, n = m.some(26, 12); i < n; i++) { float per = 26 + 16 * rnd(i, 601), q = ((t + per * rnd(i, 602)) % per) / per, a = TAU * rnd(i, 603) + q * 1.5f, d = (1 - q * q) * (3 + 5 * rnd(i, 604)) + 0.4f, y = mix(low + 0.2f + 3.6f * rnd(i, 605), chest, q), g = smooth((t - 20) / 20) * sin(PI * q); needle(m, cos(a) * d, y, sin(a) * d, cos(a) * 0.5f * d * 0.3f - sin(a) * 0.25f, (y - chest) * 0.12f, sin(a) * d * 0.15f + cos(a) * 0.25f, 0.016f * g, 0.3f, ink[3], i % 2 == 0 ? ink[1] : ink[2], false); }
        if (k > -1.5f) {
            for (int j = 0; j < 3; j++) { float[] w = c[STILL + j]; float q = t - w[0]; if (q <= -1) continue; aim(w); if (j < 2) furrow(m, q, 9.5f, shut); sweep(m, w, t, own ? 0.6f : 0.75f, 1.9f, 900 + 40 * j); gust(m, q, 8, 26, 12, 1000 + 10 * j); }
            for (int j = 0; j < 2; j++) { float[] w = c[STILL + j]; float q = t - w[0] - 0.9f, open = gape(q, 21.3f - 10 * j) + (j == 0 ? 0.30f * Math.max(0, 1 - Math.abs(k - 10.6f) / 3) * (k > 10 ? 1 : 0) : 0); aim(w); bent(); float a0 = -1.15f, a1 = 0.30f, far = 12.5f - j; if (k < 23) { rift(m, a0, a1, far, ease(q / 1.6f), open, 1.25f - 0.15f * j, 3.4f, t, 22, 1100 + 30 * j); shards(m, a0, a1, far, q - 0.5f, 1.3f, 9, 1200 + 10 * j); } clap(m, a0, a1, far, t - w[0] - 24.0f + 10 * j, 2.2f, 22, 1300 + 10 * j); }
           
            for (int i = 0; i < 5; i++) { float a = -0.9f + 0.45f * i + 0.2f * (rnd(i, 1601) - 0.5f), x1 = 9 + 6 * rnd(i, 1602), f = 3 + 5.5f * Math.max(0, k - 0.3f * i); trench(m, a, 3 + rnd(i, 1603), Math.min(x1, f), 0.20f, 1 - smooth((k - 14) / 14), shut, 1610 + i); plume(m, a, k - 0.3f * i, 5.5f, 3, x1, 1.5f, 8, 4, 1620 + 5 * i); }
        }
    }
    /** A cut that hangs in the air as a hair; when the great one falls it gapes too, on the third blow it is gone. */
    private static void hair(MagicMesh m, int i, float q, float t, float k, float calm, float r) {
        float d = r * (0.22f + 0.60f * (float) Math.sqrt((i + 0.5f) / STILL)), tilt = GREAT[0][i][2]; swing(0, low + 1.6f + 2.6f * rnd(i, 511) * d / r, 0, 2.6f * (rnd(i, 512) - 0.5f), tilt, FROM, TO, SPAN); float half = (0.55f + 0.5f * rnd(i, 513)) * (i % 4 == 0 ? 1.0f : 0.62f), on = ease(q / 1.5f), late = 0.5f + 1.2f * rnd(i, 514);
        if (k > late) { bent(); float open = gape(k - late, 19.4f + rnd(i, 515)); if (i % 5 > 1) { clap(m, -half, half, d, k - late, 0.7f, 4, 1710 + 20 * i); return; } calmly = true; rift(m, -half, half, d, 1, open, 0.10f + 0.014f * d, 0.6f, t, 5, 1700 + 20 * i); calmly = false; clap(m, -half, half, d, k - late - 21.4f - rnd(i, 515), 0.6f, 3, 1710 + 20 * i); return; }
        float w = (0.006f + 0.0014f * d) * (1 + 1.6f * Math.max(0, 1 - q / 4)) * (1 + 0.5f * calm * sin(t * 2.3f + i)); for (int pass = 0; pass < 2; pass++) { int cols = k > 0 ? 8 : 12; for (int c = 0; c <= 2 * cols; c++) { float v = c / (float) cols - 1, u = v * on, s = (float) Math.sqrt(Math.max(0, 1 - v * v)); edgeOn(m, u * half, d, 0.02f * calm * sin(t * 3 + 6 * v), w * s * (pass == 0 ? 2.1f : 1), pass == 0 ? ink[3] : ink[0]); } m.net(SOFT, false, 2); }
    }

    /** Final Slash: both arms come down together, the edge runs out over the line in three ticks, and the line stands open from the ground to over the heads. */
    private static void last(MagicMesh m, float t, float dur, float len) {
        float[] c = GREAT[1][0]; float k = t - c[0], front = 2 + 7.5f * Math.max(0, k - 0.3f), end = Math.min(len, front), shut = smooth((t - dur + 9) / 8), chest = low + 1.27f;
        sweep(m, c, t, 1, 2.0f, 60); aim(c); gust(m, k, 5, 30, 14, 90);
        // the edge that runs on: it stands upright, leaning a little, and trails its own torn light
        float left = 1 - smooth((k - 1.9f) / 2.4f); if (k > 0.35f && left > 0) { for (int j = 0; j < (own ? 1 : 2); j++) { float p = Math.min(len + 1.5f, front) - 2.2f * j; if (p > 2) thrown(m, k - 0.3f - 0.2f * j, 0, low + 2.3f - 0.3f * j, 0, 0, -1.27f, p, 2.6f - 0.5f * j, 1.7f, left * (1 - 0.4f * j), 1 - 0.7f * j, 120 + 40 * j); } }
        standing(m, k - 1.9f, t, Math.min(16, Math.max(5, len - 0.5f)), 13, 1, 200);
        trench(m, 0, 1.6f, end, 0.30f, 1 - smooth((k - 8) / 14), shut, 400); plume(m, 0, k - 0.2f, 7.5f, 1.6f, len, 1.7f, 46, 20, 410);
    }

    /** Death Scythe: he turns once on his heel, the edge goes all the way round, and the ring it cut opens where it passed the foe. */
    private static void scythe(MagicMesh m, float t, float dur, float len) {
        float[] c = GREAT[2][0]; float k = t - c[0], shut = smooth((t - dur + 9) / 8), chest = low + 1.27f; ring(c); 
        gust(m, k, 6.2f, 70, 30, 90); stroke(m, k, 7.0f, 2.9f, own ? -0.55f : -0.5f, 1, 3.2f, 60); if (!own) { stroke(m, k - 0.35f, 5.2f, 1.5f, -0.35f, 0.2f, 2.6f, 100); lead(m, k, 4.2f, 0.72f); }
        bent(); float q = k - 1.5f; rift(m, -1.05f, 1.15f, 6.3f, ease(q / 1.6f), gape(q, 12), 0.42f, 1.4f, t, 24, 200); shards(m, -1.05f, 1.15f, 6.3f, q - 0.4f, 0.6f, 12, 230); clap(m, -1.05f, 1.15f, 6.3f, q - 14.2f, 1.2f, 20, 240);
        hit(m, len, chest - 0.05f, 0, 0.44f, t - 5, 1.2f, 300); reaper(m, t, before(len));
    }
    /** The scythe itself: a blade as long as the field is wide, black with a white edge, on a shaft of light. It rises over the foe, hangs, comes down through them and is still there while the world has turned its colours. */
    private static void reaper(MagicMesh m, float t, float x) {
        float on = ease((t - 0.2f) / 2), gone = smooth((t - 12) / 6), fall = ease((t - 3.4f) / 1.8f), a = mix(1.95f, 0.78f, fall) - 0.02f * t + 0.10f * (1 - on), L = 6.4f * on, y = low + mix(4.0f, 2.1f, fall), z = mix(-1.4f, 0.2f, fall); if (on < 0.05f || gone >= 1) return; int[] was = ink; ink = NIGHT; across(x, y, z, a, 1, 0.92f, L, 1); float r = round(0.92f, L), butt = from;
        body(m, from, to, r, 1.75f * on, 0.10f, -0.05f, gone, ink[2], ink[3], 1, 30, 0.62f); body(m, from + 0.03f, to - 0.02f, r + 0.01f, 0.30f * on, -0.03f, 0.03f, gone, ink[0], ink[1], 1, 30, 0.62f); razor(m, from, to, r + 0.02f, 0.045f, gone, 30, 0.62f);
        at(butt + 0.10f, r - 0.35f, 0); float x0 = px, y0 = py, z0 = pz, c = cos(a - 2.35f), s = sin(a - 2.35f), l = 5.2f * on; needle(m, x0 + 0.02f, y0 - 0.12f * l * s, z0 - 0.12f * l * c * fz, 0, Math.max(low - y0 + 0.1f, l * s), l * c * fz, 0.13f * (1 - gone), 0.15f, LIGHT[2], LIGHT[3], false); needle(m, x0, y0 - 0.12f * l * s, z0 - 0.12f * l * c * fz, 0, Math.max(low - y0 + 0.1f, l * s), l * c * fz, 0.07f * (1 - gone), 0.15f, NIGHT[3], NIGHT[2], false); ink = was;
    }
    static void ring(float[] c) { swing(0, low + 1.30f, 0, c[1], c[2], -3.9f, 3.0f, 3.9f); }

    /** Behind the foe the way of the edge stands open from the grass to high over the heads: one great wound on the swing that is set now, r away. */
    private static void standing(MagicMesh m, float q, float t, float r, float life, float big, int salt) { if (q <= 0) return; bent(); rift(m, -0.62f * big, 0.30f, r, ease(q / 1.6f), gape(q, life), 1.25f * big, 3.0f * big, t, 24, salt); shards(m, -0.62f * big, 0.30f, r, q - 0.4f, 1.2f * big, 16, salt + 100); clap(m, -0.62f * big, 0.30f, r, q - life - 2, 1.9f * big, 26, salt + 140); }
    /** Origin Flash: one cut out of the hand, and it grows as it runs. */
    private static void flash(MagicMesh m, float t, float dur, float len) {
        float[] c = GREAT[3][0]; float k = t - c[0], q = k - MEET, pos = c[4] + 4.2f * q, shut = smooth((t - dur + 8) / 7), chest = low + 1.27f; aim(c); gust(m, k, 3.8f, 40, 18, 90); furrow(m, k, c[4], shut); sweep(m, c, t, 1, 2.0f, 60);
        if (q > 0) { thrown(m, q + 0.4f, 0, low + 1.7f, 0, 0, c[2], Math.min(pos, len + 2), 2.4f + 1.6f * ease(q / 3), 2.3f, 1 - smooth((pos - len + 3) / 10), 1, 160); trench(m, 0, 2.6f, Math.min(len, pos), 0.24f, 1 - smooth((q - 6) / 12), shut, 200); plume(m, 0, q, 4.2f, 2.6f, len, 1.6f, 46, 20, 210); aim(c); bent(); float w = q - 1.2f; rift(m, -0.62f, 0.62f, 7.4f, ease(w / 1.5f), gape(w, 10.5f), 0.60f, 2.0f, t, 18, 240); shards(m, -0.62f, 0.62f, 7.4f, w - 0.4f, 0.7f, 10, 280); clap(m, -0.62f, 0.62f, 7.4f, w - 12.6f, 1.2f, 16, 290); }
    }
    /** Origin Flash Barrage: five cuts out of one hand, fanned out; the last one goes through space. */
    private static void barrage(MagicMesh m, float t, float dur, float len) {
        float shut = smooth((t - dur + 8) / 7), chest = low + 1.27f; for (int i = 0; i < 5; i++) { float[] c = GREAT[4][i]; float k = t - c[0], q = k - MEET, pos = c[4] + 2.6f * q; boolean end = i == 4; aim(c); if (end) gust(m, k, 4, 34, 16, 90); sweep(m, c, t, end ? 0.9f : 0.32f, end ? 2.1f : 1.5f, 60 + 100 * i); if (q <= 0) continue;
            float yaw = FAN[i]; if (pos < 30) thrown(m, q + 0.4f, 0, low + 1.5f, 0, yaw, c[2], Math.min(pos, 18), (end ? 2.6f : 1.8f) + 0.6f * ease(q / 4), end ? 1.8f : 1.15f, 1 - smooth((pos - 11) / 9), end ? 0.8f : 0.3f, 110 + 100 * i); trench(m, yaw, 2.8f, Math.min(14, pos), end ? 0.20f : 0.12f, 1 - smooth((q - 4) / 11), shut, 700 + i); plume(m, yaw, q, 2.6f, 2.8f, 14, end ? 1.4f : 1, end ? 26 : 12, end ? 12 : 6, 710 + 10 * i); }
        float[] c = GREAT[4][4]; aim(c); bent(); float w = t - c[0] - 1.6f; rift(m, -0.7f, 0.7f, 7.2f, ease(w / 1.5f), gape(w, 9.5f), 0.45f, 1.6f, t, 18, 800); shards(m, -0.7f, 0.7f, 7.2f, w - 0.4f, 0.6f, 8, 840); clap(m, -0.7f, 0.7f, 7.2f, w - 11.6f, 1.1f, 16, 850);
    }
    private static final float[] FAN = {-0.42f, 0.42f, -0.21f, 0.21f, 0};
    /** Conquering Eon: the light of his friends runs into the sword, it grows far over his head, and one cut goes from the sky to the end of the field. */
    private static void eon(MagicMesh m, float t, float dur, float len) {
        float[] c = GREAT[5][0]; float k = t - c[0], q = k - 0.5f, front = 3 + 9 * Math.max(0, q), shut = smooth((t - dur + 10) / 9), chest = low + 1.27f, grown = ease((t - 0.8f) / 4) * (1 - smooth((k - 2.2f) / 1.4f));
        // six lights from round him, each a bundle of threads that is drawn thin and goes into the blade
        if (k < 2) for (int i = 0; i < 6; i++) { float a = 0.7f + TAU * i / 6f + 0.4f * rnd(i, 501), R = 5 + 3 * rnd(i, 502), lift = own ? 3.6f : 3.2f, head = clamp((t - 0.25f * i) / 3.4f), tail = clamp((t - 2.0f - 0.25f * i) / 3.6f); if (head <= tail + 0.02f) continue; for (int j = 0; j < 3; j++) { for (int n = 0; n <= 14; n++) { float f = mix(tail, head, n / 14f), g = f * f * (3 - 2 * f), r1 = R * (1 - g) + 0.15f, b = a + 1.5f * g + 0.10f * (j - 1) * sin(PI * f), y = low + 0.5f + (lift - 0.5f + 0.5f * i % 2) * g + 1.3f * sin(PI * f) + 0.14f * (j - 1), x = cos(b) * r1, z = sin(b) * r1, f2 = Math.min(1, f + 0.02f), g2 = f2 * f2 * (3 - 2 * f2), r2 = R * (1 - g2) + 0.15f, b2 = a + 1.5f * g2; wide(m, x, y, z, cos(b2) * r2 - x, 0.05f, sin(b2) * r2 - z, (j == 1 ? 0.060f : 0.028f) * (float) Math.sqrt(Math.max(0, sin(PI * n / 14f))), n > 9 ? ink[0] : j == 1 ? ink[1] : ink[2]); } m.net(SOFT, false, 2); } }
        // the blade of light that the sword has become
        if (grown > 0.02f && !(own && k > -0.5f)) { aim(c); float a = k < 0 ? mix(-1.35f, FROM * 0.92f, smooth((t - 2.5f) / 2.2f)) : hand(k), L = 1.2f + 6.8f * grown; for (int pass = 0; pass < 4; pass++) { for (int i = 0; i <= 16; i++) { float f = i / 16f, r1 = 0.9f + L * f, form = grown * (float) Math.pow(clamp(f * 5), 0.7f) * (float) Math.pow(Math.max(0, 1 - Math.pow(f, 1.8f)), 0.75f) * (0.78f + 0.44f * rnd((int) (i * 2 + t * 4) % 97, 520 + pass)); at(a, Math.min(r1, reach(a, 99)), 0); float x = px, y = py, z = pz; at(a, r1 + 0.1f, 0); if (pass < 2) { float side = pass == 0 ? 1 : -1, sx = (y - m.eye(1)) * (pz - z) - (z - m.eye(2)) * (py - y), sy = (z - m.eye(2)) * (px - x) - (x - m.eye(0)) * (pz - z), sz = (x - m.eye(0)) * (py - y) - (y - m.eye(1)) * (px - x), l = side * 0.62f * form / Math.max(0.001f, len(sx, sy, sz)); m.node(x, y, z, .5f, .5f, alpha(ink[2], 0.8f)); m.node(x + sx * l, y + sy * l, z + sz * l, .98f, .5f, alpha(ink[3], 0.8f)); } else wide(m, x, y, z, px - x, py - y + 0.001f, pz - z, (pass == 2 ? 0.17f : 0.10f) * form, pass == 2 ? ink[1] : ink[0]); } m.net(SOFT, pass < 2, 2); }
          for (int i = 0; i < 12; i++) { float f = (rnd(i, 531) + 0.09f * t) % 1, r1 = 1 + L * f, l = 0.5f + 0.9f * rnd(i, 532), n = (rnd(i, 533) - 0.5f) * 0.7f * grown * (1 - f); at(a, r1, n); float x = px, y = py, z = pz; at(a, r1 + l, n * 0.4f); needle(m, x, y, z, px - x, py - y, pz - z, 0.022f * grown * sin(PI * f), 0.7f, ink[3], i % 2 == 0 ? ink[0] : ink[2], false); } }
        if (k > -1) { aim(c); sweep(m, c, t, own ? 0.7f : 1, 1.8f, 60); gust(m, k, 7, 40, 18, 90); }
        if (q > 0) { float left = 1 - smooth((q - 2.0f) / 2.8f); if (left > 0) thrown(m, q + 0.4f, 0, low + 3.0f, 0, 0, -1.36f, Math.min(front, len), 3.8f, 2.6f, left, 1, 160); standing(m, q - 1.3f, t, Math.min(17, Math.max(5, len - 0.5f)), 15, 1.3f, 200); trench(m, 0, 1.6f, Math.min(len, front), 0.42f, 1 - smooth((q - 8) / 16), shut, 400); plume(m, 0, q, 9, 1.6f, len, 2.2f, 56, 24, 410); }
    }
    /** Sovereign Blade: the same great downward cut of a plain swordsman, in steel; one wound, no helpers. */
    private static void sovereign(MagicMesh m, float t, float dur, float len) {
        ink = STEEL; float[] c = GREAT[6][0]; float k = t - c[0], q = k - 0.6f, front = 3 + 7 * Math.max(0, q), shut = smooth((t - dur + 9) / 8), chest = low + 1.27f; aim(c); gust(m, k, 5, 30, 14, 90); sweep(m, c, t, 1, 2.0f, 60); if (q <= 0) return;
        float left = 1 - smooth((q - 1.8f) / 2.4f); if (left > 0) thrown(m, q + 0.4f, 0, low + 2.2f, 0, 0, -1.40f, Math.min(front, len), 2.5f, 1.7f, left, 0.8f, 160); standing(m, q - 1.2f, t, Math.min(14, Math.max(5, len - 0.5f)), 11, 0.85f, 200);
        trench(m, 0, 1.6f, Math.min(len, front), 0.26f, 1 - smooth((q - 7) / 13), shut, 400); plume(m, 0, q, 7, 1.6f, len, 1.6f, 44, 20, 410);
    }

    // ------------------------------------------------------------------ the edges that stay with him
    /** Forearm Blades: the edge runs out of both forearms at once, a short cut to each side; the blades themselves are worn and stay as they are. */
    private static void arms(MagicMesh m, float t, float dur) {
        met = true; for (int s = -1; s < 2; s += 2) { float k = t - (s < 0 ? 0.4f : 1.6f); if (k < -1) continue;
            swing(0.10f, low + (own ? 0.95f : 1.12f), 0.36f * s, 0.55f * s, s > 0 ? 0.75f : 2.40f, -1.9f, 1.5f, 2.2f); stroke(m, k, 1.75f, 0.62f, -0.10f, 0.8f, 3.2f, 60 + 40 * (s + 1)); gust(m, k, 1.5f, 14, 7, 62 + 40 * (s + 1));
            sparks(m, 0.55f, low + 0.95f, 0.55f * s, k - 0.5f, 22, 10, 0.16f, 64 + 40 * (s + 1)); }
        met = false;
    }
    /** One edge that stands in the air: hollow like the cut, with the hair of white on its outside. */
    private static void still(MagicMesh m, float half, float out, float wide, float gone, int cols) { body(m, -half, half, out, wide, 0.25f * wide, -0.09f * wide, gone, ink[2], ink[3], 1, cols, 1); body(m, -half * 0.96f, half * 0.96f, out, 0.55f * wide, 0.10f * wide, 0.06f * wide, gone, ink[0], ink[2], 0.95f, cols, 1); razor(m, -half, half, out + 0.01f, 0.020f * wide, gone, cols, 1); }
    /** Edge Guard: four edges leave his hands and stand round him with their cutting side outwards; whoever hits him hits them. They go round slowly and at the end run outwards and tear. */
    private static void guard(MagicMesh m, float t, float dur) {
        int cols = m.some(14, 7); for (int i = 0; i < 4; i++) { float q = t - 0.8f * i, on = ease(q / 4), off = clamp((t - dur + 7) / 6), beat = 0.05f * sin(t * 0.16f + 1.57f * i), a = 1.57f * i + 0.055f * t + 1.4f * (1 - on), lean = own ? 0.12f * (i % 2 == 0 ? 1 : -1) : 1.05f * (i % 2 == 0 ? 1 : -1); if (q <= 0) continue;
            swing(0, low + (own ? 0.98f : 1.05f) + beat, 0, a, lean, -0.7f, 0.7f, 1); still(m, 0.62f * on, 0.55f + 0.85f * on + 0.9f * off * off, 0.42f * on, off, cols);
            for (int j = 0; j < 3; j++) { float w = 0.75f + 0.35f * j, back = 0.35f + 0.25f * rnd(j + 3 * i, 71); at(-w, 1.36f, 0.10f * (j - 1)); float x = px, y = py, z = pz; at(-w - back, 1.36f, 0.10f * (j - 1)); needle(m, x, y, z, px - x, py - y, pz - z, 0.012f * on * (1 - off), 0.2f, ink[3], ink[1], false); } }
    }
    /** Parrying Blades: his hands are too quick to be seen, only the edges are: a short cut every two ticks, to every side, a little further out than his arms reach. */
    private static void parry(MagicMesh m, float t, float dur) {
        int last = (int) ((dur - 7) / 2); for (int i = Math.max(0, (int) (t / 2) - 4); i <= last; i++) { float k = t - 0.4f - 2 * i; if (k <= 0) break; if (k > 7) continue; float a = own ? 1.5f * (rnd(i, 81) - 0.5f) : 2.4f * i + 0.5f * rnd(i, 81), tilt = (i % 2 == 0 ? 0 : PI) + 1.7f * (rnd(i, 82) - 0.5f), out = 2.0f + 0.7f * rnd(i, 83);
            swing(0, low + 1.15f + 0.5f * (rnd(i, 84) - 0.4f), 0, a, tilt, -1.05f, 0.85f, 1.6f); stroke(m, k, out, own ? 0.20f + 0.25f * rnd(i, 86) : 0.62f, -0.10f, 0.35f, 2.6f, 85 + 20 * i); if (i % 3 == 0) gust(m, k, out, 10, 5, 87 + 20 * i); }
    }
}
