package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Curse-Warding Magic: talismans, pixel rune signs of its own and black-red wards. Wine, crimson and bone; never violet, green or gold. */
final class CurseWardingSpells extends MagicArt {
    private static final String[] PAGES = {"curse_warding_strike", "hex_eater", "curse_cleanse", "rune_step", "malevolent_femcantation", "curse_transfer", "mirror_ward", "unbound_slave",
        "ward_circle", "decaying_world", "exploding_life", "undying_curse", "spell_severing_curse", "quickening_curse", "detonation_hex", "rune_field"};
    private static final int STRIKE = 0, EATER = 1, CLEANSE = 2, STEP = 3, CHANT = 4, TRANSFER = 5, MIRROR = 6, SLAVE = 7, CIRCLE = 8, DECAY = 9, EXPLODE = 10, UNDYING = 11, SEVER = 12, QUICK = 13, DETONATE = 14, FIELD = 15;
    private static final int KIT = NAMES.length - 1;
    private static final PaintFigure CHANTER = new PaintFigure("curse_warding_chanter", KIT), MAW = new PaintFigure("curse_warding_eater", KIT), SHEARS = new PaintFigure("curse_warding_shears", KIT),
        HEART = new PaintFigure("curse_warding_heart", KIT), CHARGE = new PaintFigure("curse_warding_charge", KIT), STONE = new PaintFigure("curse_warding_stone", KIT), BAR = new PaintFigure("curse_warding_bar", KIT), FRAME = new PaintFigure("curse_warding_frame", KIT);

    private static final int INK = 0xFF17060F, WINE = 0xFF5E0C28, CRIMSON = 0xFFD81440, ROSE = 0xFFFF6E8E, BONE = 0xFFF6ECD6, SHADE = 0xFFB09C7E, PALE = 0xFFFFDCE2;
    /** The rune signs of this magic, five rows of five pixels each, top row first. */
    private static final int[][] RUNE = {
        {0b10101, 0b01110, 0b00100, 0b00100, 0b01110}, {0b00100, 0b01010, 0b10101, 0b01010, 0b00100}, {0b11110, 0b00010, 0b01100, 0b01000, 0b01111}, {0b10001, 0b01010, 0b00100, 0b01110, 0b10101},
        {0b01110, 0b10001, 0b10101, 0b10001, 0b01010}, {0b10110, 0b00100, 0b11100, 0b00100, 0b00111}, {0b00100, 0b11111, 0b00100, 0b01010, 0b10001}, {0b11011, 0b01010, 0b00100, 0b01010, 0b11011}};
    private static final float[] V = new float[10];

    @Override String[] pages() { return PAGES; }

    // ------------------------------------------------------------------ parts
    /** A flat four-cornered piece with its middle at x y z and two half sides. */
    private static void pane(MagicMesh m, int tex, boolean add, float x, float y, float z, float ux, float uy, float uz, float vx, float vy, float vz, int c) {
        if (c >>> 24 < 4) return;
        m.node(x - ux - vx, y - uy - vy, z - uz - vz, .4f, .4f, c); m.node(x + ux - vx, y + uy - vy, z + uz - vz, .4f, .4f, c);
        m.node(x - ux + vx, y - uy + vy, z - uz + vz, .4f, .4f, c); m.node(x + ux + vx, y + uy + vy, z + uz + vz, .4f, .4f, c);
        m.net(tex, add, 2);
    }
    /** A hard straight bar between two points, turned to the eye. */
    private static void bar(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float half, int c) {
        float dx = x1 - x0, dy = y1 - y0, dz = z1 - z0, ex = m.eye(0) - x0, ey = m.eye(1) - y0, ez = m.eye(2) - z0, sx = dy * ez - dz * ey, sy = dz * ex - dx * ez, sz = dx * ey - dy * ex, k = half / Math.max(1e-5f, len(sx, sy, sz));
        pane(m, MOON, false, x0 + dx / 2, y0 + dy / 2, z0 + dz / 2, sx * k, sy * k, sz * k, dx / 2, dy / 2, dz / 2, c);
    }
    /** A soft line of two ends, for threads and streaks. */
    private static void thread(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float half, int c) {
        m.point(x0, y0, z0, half, c); m.point(x1, y1, z1, half, c); m.ribbon(RIBBON, false, 0, .5f);
    }
    /** One rune sign, its half size along u (right) and v (up). */
    private static void rune(MagicMesh m, int k, float x, float y, float z, float ux, float uy, float uz, float vx, float vy, float vz, int c) {
        if (c >>> 24 < 4) return;
        int[] g = RUNE[Math.floorMod(k, RUNE.length)];
        for (int j = 0; j < 5; j++) for (int i = 0; i < 5; i++) {
            if ((g[j] >> (4 - i) & 1) == 0) continue;
            int e = i; while (e < 4 && (g[j] >> (3 - e) & 1) != 0) e++;
            float a = ((i + e) * .5f - 2) * .4f, b = (2 - j) * .4f, w = (e - i + 1) * .2f;
            pane(m, MOON, false, x + ux * a + vx * b, y + uy * a + vy * b, z + uz * a + vz * b, ux * w, uy * w, uz * w, vx * .2f, vy * .2f, vz * .2f, c);
            i = e;
        }
    }
    /** A rune that faces you. */
    private static void sign(MagicMesh m, int k, float x, float y, float z, float h, float turn, int c) {
        m.facing(x, y, z, V); float cs = cos(turn) * h, sn = sin(turn) * h;
        rune(m, k, x, y, z, V[3] * cs + V[6] * sn, V[4] * cs + V[7] * sn, V[5] * cs + V[8] * sn, V[6] * cs - V[3] * sn, V[7] * cs - V[4] * sn, V[8] * cs - V[5] * sn, c);
    }
    /** A rune that faces you, on a dark square so that it reads before the sky. */
    private static void plaque(MagicMesh m, int k, float x, float y, float z, float h, int back, int c) {
        m.facing(x, y, z, V); float ux = V[3] * h, uz = V[5] * h, vx = V[6] * h, vy = V[7] * h, vz = V[8] * h;
        pane(m, MOON, false, x - V[0] * .03f, y - V[1] * .03f, z - V[2] * .03f, ux * 1.3f, 0, uz * 1.3f, vx * 1.3f, vy * 1.3f, vz * 1.3f, back);
        rune(m, k, x, y, z, ux, 0, uz, vx, vy, vz, c);
    }
    /** A rune lying on the ground, its top turned towards the angle a. */
    private static void floorRune(MagicMesh m, int k, float x, float y, float z, float h, float a, int c) { rune(m, k, x, y, z, -sin(a) * h, 0, cos(a) * h, cos(a) * h, 0, sin(a) * h, c); }
    /** A paper talisman: up is its long half side, side its short one. A rune, a dark head and foot. */
    private static void talisman(MagicMesh m, int k, float x, float y, float z, float ux, float uy, float uz, float sx, float sy, float sz, int paper, int ink) {
        if (paper >>> 24 < 4) return;
        float nx = sy * uz - sz * uy, ny = sz * ux - sx * uz, nz = sx * uy - sy * ux, l = .02f / Math.max(1e-5f, len(nx, ny, nz));
        if (nx * (m.eye(0) - x) + ny * (m.eye(1) - y) + nz * (m.eye(2) - z) < 0) { l = -l; sx = -sx; sy = -sy; sz = -sz; }
        nx *= l; ny *= l; nz *= l;
        pane(m, MOON, false, x, y, z, sx, sy, sz, ux, uy, uz, paper);
        for (int e = -1; e <= 1; e += 2) pane(m, MOON, false, x + nx + ux * .84f * e, y + ny + uy * .84f * e, z + nz + uz * .84f * e, sx * 1.12f, sy * 1.12f, sz * 1.12f, ux * .12f, uy * .12f, uz * .12f, alpha(e > 0 ? INK : WINE, (paper >>> 24) / 255f));
        float h = len(sx, sy, sz) * .82f, lu = h / Math.max(1e-5f, len(ux, uy, uz)), ls = h / Math.max(1e-5f, len(sx, sy, sz));
        rune(m, k, x + nx, y + ny, z + nz, sx * ls, sy * ls, sz * ls, ux * lu, uy * lu, uz * lu, ink);
    }
    /** A talisman that hangs upright and faces you, tilted by {@code turn}. */
    private static void slip(MagicMesh m, int k, float x, float y, float z, float w, float turn, int paper, int ink) {
        m.facing(x, y, z, V); float c = cos(turn), s = sin(turn), h = w * 1.9f;
        talisman(m, k, x, y, z, (V[6] * c - V[3] * s) * h, (V[7] * c - V[4] * s) * h, (V[8] * c - V[5] * s) * h, (V[3] * c + V[6] * s) * w, (V[4] * c + V[7] * s) * w, (V[5] * c + V[8] * s) * w, paper, ink);
    }
    /** A filled flat shape of {@code sides} corners between the half sides u and v, shaded from its middle to its rim: the body of a ward. */
    private static void disc(MagicMesh m, float x, float y, float z, float ux, float uy, float uz, float vx, float vy, float vz, int sides, float turn, int mid, int rim) {
        if (rim >>> 24 < 4) return;
        for (int i = 0; i <= sides; i++) { float a = turn + TAU * i / sides, c = cos(a), q = sin(a); m.node(x, y, z, .4f, .4f, mid); m.node(x + ux * c + vx * q, y + uy * c + vy * q, z + uz * c + vz * q, .4f, .4f, rim); }
        m.net(MOON, false, 2);
    }
    /** A ring of straight bars across the normal n (a unit vector): n sides, so four make a diamond. */
    private static void frame(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float r, int sides, float turn, float half, int c) {
        if (c >>> 24 < 4 || r < .02f) return;
        axes(nx, ny, nz); float ax = F[3], ay = F[4], az = F[5], bx = F[6], by = F[7], bz = F[8], px = 0, py = 0, pz = 0;
        for (int i = 0; i <= sides; i++) {
            float a = turn + TAU * i / sides, co = cos(a) * r, s = sin(a) * r, X0 = x + ax * co + bx * s, Y0 = y + ay * co + by * s, Z0 = z + az * co + bz * s;
            if (i > 0) bar(m, px, py, pz, X0, Y0, Z0, half, c);
            px = X0; py = Y0; pz = Z0;
        }
    }
    /** A soft band round a level circle. */
    private static void hoop2(MagicMesh m, float y, float r, float half, int c, int sides) {
        if (c >>> 24 < 4 || r < .05f) return;
        for (int i = 0; i <= sides; i++) { float a = TAU * i / sides; m.node(cos(a) * (r - half), y, sin(a) * (r - half), .4f, .4f, c); m.node(cos(a) * (r + half), y, sin(a) * (r + half), .4f, .4f, c); }
        m.net(MOON, false, 2);
    }
    private static void cube(MagicMesh m, float x, float y, float z, float h, float turn, int dark, int light) { stone(m, x, y, z, h, turn, turn * .7f, dark, light); }
    private static void figure(PaintFigure f, MagicMesh m, float x, float y, float z, float size, float yaw, float tip, float left) { if (left > .02f) f.draw(m, x, y, z, size, yaw, tip, -99, 99, .1f, alpha(0xFFFFFFFF, left)); }

    // ------------------------------------------------------------------ casts
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        switch (spell) {
            case STRIKE -> strikeCast(m, t, dur, len, p);
            case EATER -> eaterCast(m, t, dur, len, p);
            case STEP -> stepTrail(m, t, dur, len);
            case CHANT -> chantCast(m, t, dur, len);
            case TRANSFER -> transferCast(m, t, dur, len);
            case MIRROR -> mirrorCast(m, t, dur, len);
            case SLAVE -> slaveCast(m, t, dur, len);
            case EXPLODE -> explodeCast(m, t, dur, len);
            case SEVER -> severCast(m, t, dur, len);
            default -> { return false; }
        }
        return true;
    }

    /** Ward Strike: a diamond ward with a bone point, two talismans at its sides, a row of runes behind it. */
    private void strikeCast(MagicMesh m, float t, float dur, float len, float p) {
        float x = Math.max(1.7f, len * clamp(t / (dur * .75f))), a = span(t, 0, 1, dur - 4, dur), s = 1.5f * Math.max(.9f, p);
        float open = clamp(t / 7f);
        if (open < 1) {
            frame(m, 1.9f, 0, 0, 1, 0, 0, 1.2f + 1.3f * ease(open), 4, 0, .09f * (1 - open), alpha(BONE, 1 - open * open));
            frame(m, 1.9f, 0, 0, 1, 0, 0, .9f + 1.0f * ease(open), 4, PI / 4, .07f * (1 - open), alpha(CRIMSON, 1 - open * open));
            for (int i = 0; i < 4; i++) { float g = TAU * i / 4 + .785f, r = 1.1f + 1.4f * ease(open); slip(m, i, 1.9f, sin(g) * r * .8f, cos(g) * r, .2f, g - PI / 2, alpha(BONE, 1 - open), alpha(CRIMSON, 1 - open)); }
        }
        for (int i = 1; i <= 4; i++) {                                  // the line it pierces keeps a diamond for a moment
            float at = i * len / 4.6f, born = dur * .75f * at / len, q = span(t, born, born + 1, born + 3, born + 8);
            if (at > 1.8f && q > 0) frame(m, at, 0, 0, 1, 0, 0, (1.4f + .9f * ease((t - born) / 8)), 4, 0, .1f * q, alpha(i % 2 == 0 ? CRIMSON : BONE, q));
        }
        disc(m, x - .03f, 0, 0, 0, .9f * s, 0, 0, 0, .9f * s, 4, t * .25f, alpha(CRIMSON, a), alpha(WINE, a));
        frame(m, x, 0, 0, 1, 0, 0, .95f * s, 4, t * .25f, .11f, alpha(BONE, a));
        frame(m, x + .05f, 0, 0, 1, 0, 0, .66f * s, 4, t * .25f, .07f, alpha(CRIMSON, a));
        rune(m, 0, x, 0, 0, 0, 0, .34f * s, 0, .34f * s, 0, alpha(PALE, a));
        point3(m, x + .1f, 0, 0, 1.5f * s, 0, 0, .2f * s, .06f, .2f, 1, 4, t * .3f, WINE, BONE, a);
        for (int e = -1; e <= 1; e += 2) talisman(m, e < 0 ? 3 : 6, x - 1.1f, .2f, e * 1.25f * s, .9f, 0, e * .26f, -.07f * e, .44f, .07f, alpha(BONE, a), alpha(CRIMSON, a));
        for (int e = -1; e <= 1; e += 2) thread(m, x - .3f, .1f * e, e * .55f * s, Math.max(1.6f, x - 6), .3f * e, e * 1.0f, .09f, alpha(CRIMSON, a * .9f));
        thread(m, x, 0, 0, Math.max(1.6f, x - 8), 0, 0, .42f, alpha(INK, a * .55f));
        for (int i = 0, n = m.some(7, 4); i < n; i++) {
            float back = x - 1.0f - 1.05f * i; if (back < 1.8f) break;
            float wob = sin(t * .7f + i * 1.9f) * .4f, h = .3f * s * (1 - i * .08f);
            plaque(m, i + 1, back, wob, cos(t * .5f + i * 2.4f) * .9f, h, alpha(INK, a), alpha(i % 2 == 0 ? CRIMSON : ROSE, a));
        }
        m.light(x, 0, 0, .7f * s, CRIMSON, .6f * a);
    }

    /** Hex Eater: a black stone maw that flies and chews, red tongues streaming behind. */
    private void eaterCast(MagicMesh m, float t, float dur, float len, float p) {
        float x = Math.max(1.9f, len * clamp(t / (dur * .75f))), a = span(t, 0, 1.5f, dur - 3, dur);
        float open = clamp(t / 8f);
        if (open < 1) for (int e = -1; e <= 1; e += 2) {          // two great jaws of teeth open round the caster
            float lift = e * (.75f + 1.1f * ease(open)), f = 1 - open * open;
            for (int i = 0; i < 9; i++) { float z = (i - 4) * .46f, y = lift + e * (z * z) * -.14f; point3(m, 1.9f, y, z, 0, -e * (i % 2 == 0 ? .75f : .45f), 0, .16f, .14f, .1f, .8f, 4, .8f, SHADE, BONE, f); }
            for (int i = 0; i < 8; i++) { float z = (i - 4) * .46f, z1 = z + .46f; bar(m, 1.9f, lift - e * z * z * .14f, z, 1.9f, lift - e * z1 * z1 * .14f, z1, .16f, alpha(INK, f)); }
        }
        PaintFigure.rest(); float chew = Math.abs(sin(t * .9f));
        PaintFigure.bend(0, -.35f * chew, 0, 0); PaintFigure.bend(1, .7f * chew, 0, 0);
        figure(MAW, m, x, .3f, 0, .13f, PI / 2, 0, a);
        for (int k = -1; k <= 1; k++) {
            for (int i = 0; i <= 8; i++) { float f = i / 8f, X0 = x - .5f - f * Math.min(x - 1.8f, 7); m.point(X0, -.1f + sin(f * 9 - t * .8f + k * 2) * .6f * f, k * (.5f + 1.5f * f), .32f * (1 - f) + .02f, alpha(k == 0 ? CRIMSON : WINE, a * (1 - f * .7f))); }
            m.ribbon(RIBBON, false, 1, t * .1f);
        }
        for (int i = 0, n = m.some(6, 3); i < n; i++) { float g = t * .35f + i * TAU / 6, back = x - .4f - .25f * i; sign(m, i, Math.max(1.8f, back), sin(g) * 1.4f + .3f, cos(g) * 1.8f, .24f, 0, alpha(ROSE, a)); }
    }

    /** Rune Step: dark rune plates stamped along the way, binding threads snapping up over them. Drawn on the ground, one block under the start. */
    private void stepTrail(MagicMesh m, float t, float dur, float len) {
        float y = -.96f, end = span(t, 0, 1, dur - 10, dur);
        int n = Math.min(7, Math.max(2, Math.round(len / 1.35f))); float step = len / n;
        for (int i = 0; i < n; i++) {
            float born = i * .8f, a = span(t, born, born + 3, dur - 14 + i * .8f, dur - 4 + i * .5f);
            if (a <= 0) continue;
            float x = (i + .5f) * step, pop = 1 + .35f * (1 - ease((t - born) / 6));
            pane(m, MOON, false, x, y, 0, step * .42f * pop, 0, 0, 0, 0, .95f * pop, alpha(INK, a));
            frame(m, x, y + .01f, 0, 0, 1, 0, .78f * pop, 4, PI / 4, .06f, alpha(CRIMSON, a));
            floorRune(m, i, x, y + .03f, 0, .46f * pop, 0, alpha(BONE, a));
            for (int e = -1; e <= 1; e += 2) {
                float h = .55f + .12f * sin(t * .3f + i + e);
                slip(m, i + e + 2, x, y + h * a, e * 1.3f, .16f, e * .15f + sin(t * .25f + i) * .12f, alpha(i % 2 == 0 ? CRIMSON : WINE, a), alpha(BONE, a));
            }
            if (i % 2 == 0) {
                for (int k = 0; k <= 6; k++) { float f = k / 6f; m.point(x + sin(f * 6 + t * .2f + i) * .25f, y + sin(f * PI) * (.55f + .2f * sin(t * .4f + i)), (f - .5f) * 2.5f, .09f, alpha(CRIMSON, a)); }
                m.ribbon(RIBBON, false, 1, t * .08f);
            }
            float flash = span(t, born, born + 1, born + 3, born + 12);
            if (flash > 0) thread(m, x, y, 0, x, y + 2.2f * flash, 0, .45f * flash, alpha(ROSE, .7f * flash));
        }
        float gone = clamp(t / 14f);
        if (gone < 1) { frame(m, 0, y + .02f, 0, 0, 1, 0, .6f + 1.2f * ease(gone), 8, 0, .08f, alpha(BONE, 1 - gone)); for (int i = 0; i < 6; i++) { float g = TAU * i / 6; sign(m, i, cos(g) * (1.2f + gone), y + .3f + gone * 1.2f, sin(g) * (1.2f + gone), .2f, 0, alpha(CRIMSON, 1 - gone)); } }
        for (int i = 0; i < 6; i++) {                                   // the runner arrives: quick strokes round the legs
            float g = TAU * i / 6 + t * .5f, a = span(t, 4, 8, dur - 16, dur - 6);
            thread(m, len + cos(g) * 1.05f, y + .15f + (i % 3) * .2f, sin(g) * 1.05f, len + cos(g + .9f) * 1.05f, y + .15f + (i % 3) * .2f, sin(g + .9f) * 1.05f, .05f, alpha(PALE, a * end));
        }
    }

    /** Malevolent Femcantation: the chant leaves the lips as ring upon ring of signs. */
    private void chantCast(MagicMesh m, float t, float dur, float len) {
        for (int k = 0; k < 5; k++) {
            float f = (t - k * 2.2f) / (dur * .55f); if (f <= 0 || f >= 1.15f) continue;
            float x = 1.8f + (len - 1.8f) * Math.min(1, f), r = 1.5f + 1.1f * Math.min(1, f), a = span(f, 0, .08f, .85f, 1.15f);
            frame(m, x, 0, 0, 1, 0, 0, r + .26f, 16, 0, .045f, alpha(CRIMSON, a));
            frame(m, x, 0, 0, 1, 0, 0, r - .26f, 16, 0, .03f, alpha(INK, a));
            for (int i = 0, n = m.some(10, 6); i < n; i++) {
                float g = TAU * i / n + k * .4f + t * .06f * (k % 2 == 0 ? 1 : -1), cz = cos(g), sy = sin(g);
                rune(m, i + k, x, sy * r, cz * r, 0, .23f * cz, -.23f * sy, 0, .23f * sy, .23f * cz, alpha(k % 2 == 0 ? BONE : ROSE, a));
            }
        }
        float a = span(t, 0, 2, dur - 6, dur);
        for (int e = -1; e <= 1; e += 2) {
            for (int i = 0; i <= 14; i++) { float f = i / 14f, x = 1.8f + f * (len - 1.8f) * clamp(t / (dur * .55f)); m.point(x, e * sin(f * 22 - t * 1.1f) * .55f * sin(f * PI), e * .15f, .07f, alpha(e > 0 ? CRIMSON : INK, a)); }
            m.ribbon(RIBBON, false, 1, t * .05f);
        }
    }

    /** Curse Transfer: a twisted black cord arcs over to the foe and the curses ride it across as black slips. */
    private void transferCast(MagicMesh m, float t, float dur, float len) {
        float reach = ease(t / (dur * .5f)), a = span(t, 0, 2, dur - 5, dur), x0 = 1.2f;
        for (int e = -1; e <= 1; e += 2) for (int k = 0; k < 2; k++) {
            for (int i = 0; i <= 16; i++) { float f = i / 16f * reach, g = f * 18 - t * .7f + k * PI, x = x0 + (len - x0) * f, out = e * 2.0f * (1 - f) * (1 - f * f * .3f); m.point(x, sin(f * PI) * 1.6f + sin(g) * .24f, out + cos(g) * .24f, k == 0 ? .2f : .12f, alpha(k == 0 ? INK : CRIMSON, a)); }
            m.ribbon(RIBBON, false, 3, -t * .12f);
        }
        for (int i = 0, n = m.some(6, 4); i < n; i++) {
            float f = frac(t * .045f + i / (float) n); if (f > reach) continue;
            float x = x0 + (len - x0) * f, y = sin(f * PI) * 1.6f, side = (i % 2 == 0 ? 1 : -1) * (.15f + 2.0f * (1 - f) * (1 - f * f * .3f));
            slip(m, i, x, y + .55f, side, .34f, sin(t * .5f + i) * .5f - .4f, alpha(INK, a), alpha(i % 3 == 0 ? BONE : ROSE, a));
            thread(m, x, y, side * .85f, x, y + .4f, side, .05f, alpha(WINE, a));
        }
        float off = clamp(t / 9f);
        if (off < 1) for (int i = 0; i < 8; i++) { float g = TAU * i / 8 + off * 2, r = 2.0f * (1 - off) + .25f; plaque(m, i, x0 + .6f, sin(g) * r * .8f, cos(g) * r, .2f, alpha(INK, 1 - off * off), alpha(CRIMSON, 1 - off * off)); }
    }

    /** Mirror Ward answering: a mirror stands up beside the caster and throws the curse back as a doubled white lance. */
    private void mirrorCast(MagicMesh m, float t, float dur, float len) {
        float a = span(t, 0, 2, dur - 4, dur), shot = ease((t - 2) / (dur * .5f));
        mirror(m, 1.9f, .1f, 1.5f, -PI / 2 + .5f, .1f, a, t);
        mirror(m, 1.9f, .1f, -1.5f, -PI / 2 - .5f, .1f, a, t);
        if (shot > 0) for (int e = -1; e <= 1; e += 2) {
            float x0 = 2.0f, x = x0 + (len - x0) * shot;
            for (int i = 0; i <= 8; i++) { float f = i / 8f, k = i == 0 || i == 8 ? 0 : (i % 2 == 0 ? -.2f : .2f); m.point(x0 + (x - x0) * f, k, e * (1.5f * (1 - f * shot) + .05f), .26f, alpha(WINE, a)); }
            m.ribbon(RIBBON, false, 0, .5f);
            thread(m, x0, 0, e * 1.45f, x, 0, e * (1.5f * (1 - shot) + .05f), .11f, alpha(BONE, a));
            point3(m, x, 0, e * (1.5f * (1 - shot) + .05f), 1.2f, 0, -e * .22f, .26f, .05f, .25f, 1, 4, t, SHADE, BONE, a);
        }
        for (int i = 0, n = m.some(6, 3); i < n; i++) { float f = frac(t * .09f + i / 6f); if (f < shot) sign(m, i + 2, 2 + (len - 2) * f, .45f * (i % 2 == 0 ? 1 : -1), 0, .2f, 0, alpha(CRIMSON, a)); }
    }
    /** One mirror of the ward: the bone frame and the glass in it, its face turned by yaw. */
    private static void mirror(MagicMesh m, float x, float y, float z, float yaw, float size, float a, float t) {
        if (a <= .02f) return;
        figure(FRAME, m, x, y, z, size, yaw, 0, a);
        float rx = cos(yaw) * size * 5.3f, rz = -sin(yaw) * size * 5.3f, h = size * 8.6f;
        pane(m, SOFT, false, x, y, z, rx * 1.7f, 0, rz * 1.7f, 0, h * 1.7f, 0, alpha(0xFFDCE8F6, a * .55f));
        float g = frac(t * .03f + x + z) * 2 - 1;
        thread(m, x - rx * .8f, y + h * (g * .5f - .4f), z - rz * .8f, x + rx * .8f, y + h * (g * .5f + .5f), z + rz * .8f, size * 1.2f, alpha(0xFFFFFFFF, a * .8f));
    }

    /** Unbound Slave: five red puppet strings shoot out round the caster and close on the foe with a bone collar. */
    private void slaveCast(MagicMesh m, float t, float dur, float len) {
        float reach = ease(t / (dur * .5f)), a = span(t, 0, 1.5f, dur - 5, dur), x = 1.5f + (len - 1.5f) * reach;
        for (int k = 0; k < 5; k++) {
            float g = TAU * k / 5 + PI / 2, y0 = sin(g) * 1.5f, z0 = cos(g) * 1.8f;
            for (int i = 0; i <= 9; i++) { float f = i / 9f, q = 1 - f * reach * f; m.point(1.5f + (x - 1.5f) * f, y0 * q + sin(f * 14 - t * 1.3f + k) * .07f * (1 - reach * f), z0 * q, .08f, alpha(CRIMSON, a)); }
            m.ribbon(RIBBON, false, 0, .5f);
            thread(m, 1.5f, y0, z0, mix(1.5f, x, .5f), y0 * (1 - reach * .25f), z0 * (1 - reach * .25f), .13f, alpha(INK, a * .6f));
            slip(m, k, 1.6f, y0, z0, .17f, (float) Math.sin(t * .6f + k) * .3f, alpha(BONE, a * (1 - clamp((t - 8) / 6))), alpha(CRIMSON, a * (1 - clamp((t - 8) / 6))));
        }
        float wide = .5f + 1.0f * (1 - reach);
        frame(m, x, 0, 0, 1, 0, 0, wide, 8, t * .4f, .14f, alpha(BONE, a));
        frame(m, x + .12f, 0, 0, 1, 0, 0, wide * .72f, 8, -t * .4f, .07f, alpha(CRIMSON, a));
        for (int i = 0; i < 4; i++) { float g = TAU * i / 4 + t * .4f; point3(m, x, sin(g) * wide, cos(g) * wide, 0, -sin(g) * .45f, -cos(g) * .45f, .13f, .1f, .15f, 1, 4, 0, INK, BONE, a); }
    }

    /** Exploding Life: a knot of devil power, two rune circles round it, rammed into the foe. */
    private void explodeCast(MagicMesh m, float t, float dur, float len) {
        float x = Math.max(1.8f, len * clamp(t / (dur * .8f))), a = span(t, 0, 1.5f, dur - 2, dur);
        devilMass(m, x, 0, 0, .8f, t, a);
        for (int e = -1; e <= 1; e += 2) thread(m, x - .4f, .2f, e * 1.3f, Math.max(1.7f, x - 6), -.1f * e, e * .6f, .24f, alpha(e > 0 ? CRIMSON : WINE, a));
        runeRing(m, x, 0, 0, 1, .25f, 0, 1.7f, 10, t * .2f, .24f, alpha(CRIMSON, a), alpha(BONE, a));
        runeRing(m, x, 0, 0, .5f, 1, .3f, 1.3f, 8, -t * .25f, .18f, alpha(CRIMSON, a), alpha(ROSE, a));
        for (int i = 0; i < 4; i++) arc(m, x, 0, 0, Math.max(1.6f, x - 3.5f), sin(i * 2.2f + t) * .9f, cos(i * 2.2f + t) * 1.2f, 6, .4f, .03f, i + (int) t, 1, a, INK, CRIMSON, PALE);
        float open = clamp(t / 8f);
        if (open < 1) runeRing(m, 2.0f, 0, 0, 1, 0, 0, 1.2f + 1.1f * ease(open), 12, t * .1f, .2f, alpha(CRIMSON, 1 - open), alpha(BONE, 1 - open));
    }
    private static void devilMass(MagicMesh m, float x, float y, float z, float r, float t, float a) {
        if (a <= .05f) return;
        r *= Math.min(1, a * 1.5f);
        FlowSoft.heap(m, x, y, z, r, 1, 0xFF090207, 0xFF4A0A20, 3);
        for (int i = 0; i < 6; i++) { float g = TAU * i / 6 + t * .15f, e = i % 2 == 0 ? .7f : -.45f, dx = cos(g), dz = sin(g); thorn(m, x + dx * r * .8f, y + e * r * .8f, z + dz * r * .8f, dx * r * .9f, e * r, dz * r * .9f, r * .22f, INK, WINE); }
        m.facing(x, y, z, V);
        for (int e = -1; e <= 1; e += 2) pane(m, MOON, false, x + V[0] * r * 1.1f + V[3] * e * r * .34f + V[6] * r * .15f, y + V[1] * r * 1.1f + V[4] * e * r * .34f + V[7] * r * .15f, z + V[2] * r * 1.1f + V[5] * e * r * .34f + V[8] * r * .15f, V[3] * r * .19f, V[4] * r * .19f, V[5] * r * .19f, V[6] * r * .09f + V[3] * e * r * .06f, V[7] * r * .09f, V[8] * r * .09f + V[5] * e * r * .06f, alpha(ROSE, a));
        m.light(x, y, z, r * 1.7f, CRIMSON, .5f * a);
    }
    /** A magic circle: two bands and signs between them, across the normal n. */
    private static void runeRing(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float r, int signs, float turn, float h, int line, int mark) {
        float l = len(nx, ny, nz); nx /= l; ny /= l; nz /= l;
        frame(m, x, y, z, nx, ny, nz, r + h * 1.25f, 20, turn, h * .2f, line);
        frame(m, x, y, z, nx, ny, nz, r - h * 1.25f, 20, turn, h * .14f, line);
        axes(nx, ny, nz); float ax = F[3], ay = F[4], az = F[5], bx = F[6], by = F[7], bz = F[8];
        for (int i = 0, n = m.some(signs, 5); i < n; i++) {
            float g = turn + TAU * i / n, c = cos(g), s = sin(g), ox = ax * c + bx * s, oy = ay * c + by * s, oz = az * c + bz * s;
            rune(m, i, x + ox * r, y + oy * r, z + oz * r, (bx * c - ax * s) * h, (by * c - ay * s) * h, (bz * c - az * s) * h, ox * h, oy * h, oz * h, mark);
        }
    }

    /** Spell-Severing Curse: a pair of bone shears flies out, snapping, after a great crossing cut. */
    private void severCast(MagicMesh m, float t, float dur, float len) {
        float x = Math.max(2.6f, len * clamp(t / (dur * .75f))), a = span(t, 0, 1.5f, dur - 4, dur);
        float open = clamp(t / 9f);
        if (open < 1) for (int e = -1; e <= 1; e += 2) crescent(m, 2.0f, 0, 0, 2.3f, e * .75f, ease(open * 1.6f), .34f * (1 - open), 1 - open * open);
        for (int i = 1; i <= 3; i++) {
            float at = i * len / 3.7f, born = dur * .75f * at / len, q = span(t, born, born + 1, born + 3, born + 9);
            if (at > 2.4f && q > 0) { crescent(m, at, .2f, 0, 1.9f, .7f, 1, .22f * q, q); crescent(m, at, .2f, 0, 1.9f, -.7f, 1, .22f * q, q); }
        }
        PaintFigure.rest(); float snip = .55f * Math.abs(sin(t * .6f));
        PaintFigure.bend(1, 0, -snip, 0); PaintFigure.bend(2, 0, snip, 0);
        figure(SHEARS, m, x, .2f, 0, .12f, PI / 2, -1.15f, a);
        for (int e = -1; e <= 1; e += 2) {
            thread(m, x - .3f, .2f + e * snip, e * (1.1f + snip * 1.6f), Math.max(1.6f, x - 6), e * .1f, e * .25f, .2f, alpha(CRIMSON, a));
            thread(m, x - .3f, 1.0f, e * (1.3f + snip), Math.max(1.6f, x - 4.5f), -e * .4f, -e * 1.2f, .09f, alpha(BONE, a));
        }
        for (int i = 0, n = m.some(6, 3); i < n; i++) { float back = x - 1.6f - i * 1.3f; if (back < 1.8f) break; float fall = frac(t * .06f + i * .31f); float z = (i % 2 == 0 ? .7f : -.7f); bar(m, back, .4f - fall, z, back + .5f, .55f - fall * 1.3f, z * 1.15f, .045f, alpha(i % 3 == 0 ? BONE : CRIMSON, a * (1 - fall))); }
    }
    /** A curved cut in the plane facing +x: {@code lean} its slope, {@code grow} how far it has run. */
    private static void crescent(MagicMesh m, float x, float y, float z, float r, float lean, float grow, float wide, float a) {
        if (a <= .02f || wide <= 0) return;
        for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i <= 12; i++) {
                float f = i / 12f * clamp(grow), u = (f - .5f) * 2, w = sin(i / 12f * PI);
                m.point(x + pass * .02f - (1 - w) * .15f, y + u * r * sin(lean) + w * .5f * cos(lean), z + u * r * cos(lean) - w * .5f * sin(lean) * Math.signum(lean), wide * w * (pass == 0 ? 1 : .4f) + .01f, alpha(pass == 0 ? CRIMSON : BONE, a));
            }
            m.ribbon(RIBBON, false, 0, .5f);
        }
    }

    // ------------------------------------------------------------------ zones
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        switch (spell) {
            case CLEANSE -> cleanseZone(m, t, dur, r);
            case CHANT -> chantZone(m, t, dur, r);
            case MIRROR -> mirrorZone(m, t, dur, r);
            case SLAVE -> slaveZone(m, t, dur, r);
            case CIRCLE -> wardZone(m, t, dur, r);
            case DECAY -> decayZone(m, t, dur, r);
            case EXPLODE -> blastZone(m, t, dur, r);
            case UNDYING -> undyingZone(m, t, dur, r);
            case FIELD -> fieldZone(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }

    /** Curse Cleanse: a white breath rolls out; the black curses it passes under come off the ground, lift and turn white. */
    private void cleanseZone(MagicMesh m, float t, float dur, float r) {
        float f = ease(t / (dur * .7f)), w = .4f + (r - .4f) * f, a = span(t, 0, 2, dur - 8, dur);
        for (int i = 0; i <= 36; i++) { float g = TAU * i / 36, h = (1.1f + .45f * sin(g * 5 + t * .4f)) * (1 - f * .4f); m.node(cos(g) * (w - .3f), .05f, sin(g) * (w - .3f), .5f, .5f, alpha(BONE, a * .9f)); m.node(cos(g) * w, h, sin(g) * w, .5f, .5f, alpha(0xFFFFFFFF, 0)); }
        m.net(SOFT, false, 2);
        hoop2(m, .06f, w, .11f, alpha(BONE, a), 40);
        hoop2(m, .05f, Math.max(.2f, w - .45f), .05f, alpha(ROSE, a * .8f), 32);
        for (int i = 0, n = m.some(30, 12); i < n; i++) {
            float g = i * 2.39996f, q = 1.6f + (r - 2) * rnd(i, 3), up = clamp((w - q) / (r * .5f));
            float y = .08f + 3.0f * ease(up) * (.5f + rnd(i, 5)), x = cos(g) * q, z = sin(g) * q;
            if (up <= 0) floorRune(m, i, x, .06f, z, .36f, g, alpha(INK, a));
            else sign(m, i, x, y, z, .28f * (1 - .4f * up), up * 4 * (i % 2 == 0 ? 1 : -1), alpha(blend(CRIMSON, 0xFFFFFFFF, clamp(up * 1.5f - .2f)), a * (1 - clamp(up * 2 - 1.1f))));
            if (up > 0 && up < .7f) thread(m, x, y - .9f * up, z, x, y - .2f, z, .06f, alpha(BONE, a * (1 - up)));
        }
        for (int i = 0; i < 8; i++) { float g = TAU * i / 8 + t * .12f, q = 2.0f + .9f * f; slip(m, i, cos(g) * q, .3f + 1.3f * f * (.6f + .4f * sin(i * 3f)), sin(g) * q, .11f, sin(t * .3f + i) * .7f, alpha(BONE, a), alpha(CRIMSON, a)); }
    }

    /** Femcantation on the ground: the words roll outward as ring after ring of sound. */
    private void chantZone(MagicMesh m, float t, float dur, float r) {
        float a = span(t, 0, 3, dur - 8, dur);
        for (int k = 0; k < 3; k++) {
            float f = frac(t / 18f - k / 3f); if (t < k * 6) continue;
            float w = .5f + (r - .5f) * f, q = a * (1 - f * f * .8f);
            for (int i = 0; i <= 32; i++) { float g = TAU * i / 32, z = w + .17f * sin(g * 10 + k * 2); m.node(cos(g) * (z - .09f), .07f, sin(g) * (z - .09f), .4f, .4f, alpha(CRIMSON, q)); m.node(cos(g) * (z + .09f), .07f, sin(g) * (z + .09f), .4f, .4f, alpha(CRIMSON, q)); }
            m.net(MOON, false, 2);
            for (int i = 0; i <= 32; i++) { float g = TAU * i / 32, z = w + .17f * sin(g * 10 + k * 2), h = .35f + 1.2f * Math.abs(sin(g * 8 + t * .5f + k)); m.node(cos(g) * z, .07f, sin(g) * z, .5f, .5f, alpha(CRIMSON, q)); m.node(cos(g) * z, h * (1 - f * .5f), sin(g) * z, .5f, .5f, alpha(ROSE, 0)); }
            m.net(SOFT, false, 2);
            hoop2(m, .05f, w - .42f, .07f, alpha(INK, q), 24);
            for (int i = 0, n = m.some(10, 6); i < n; i++) { float g = TAU * i / n + k; floorRune(m, i + k, cos(g) * (w - .25f), .08f, sin(g) * (w - .25f), .2f, g, alpha(BONE, q)); }
        }
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float g = i * 2.39996f, q = 1 + (r - 1.4f) * rnd(i, 8), f = frac(t * .045f + rnd(i, 2)); sign(m, i, cos(g) * q + sin(t * .3f + i) * .2f, .2f + 2.4f * f, sin(g) * q, .3f, sin(t * .2f + i) * .6f, alpha(i % 2 == 0 ? INK : CRIMSON, a * (1 - f))); }
    }

    /** Mirror Ward: six mirrors wheel round the caster, chest low, over a ring of signs. */
    private void mirrorZone(MagicMesh m, float t, float dur, float r) {
        float a = span(t, 0, 4, dur - 10, dur), q = Math.min(r, 2.2f);
        for (int i = 0; i < 6; i++) {
            float in = ease((t - i * 1.5f) / 10), g = TAU * i / 6 + t * .045f, d = q * (.4f + .6f * in);
            mirror(m, cos(g) * d, .2f + .75f * in + .07f * sin(t * .1f + i), sin(g) * d, PI / 2 - g, .052f, a * clamp(in * 2), t + i * 9);
        }
        hoop2(m, .05f, q + .1f, .05f, alpha(BONE, a), 32);
        hoop2(m, .04f, q - .45f, .03f, alpha(CRIMSON, a), 28);
        for (int i = 0; i < 12; i++) { float g = TAU * i / 12 - t * .02f; floorRune(m, i, cos(g) * (q - .2f), .06f, sin(g) * (q - .2f), .17f, g, alpha(ROSE, a)); }
    }

    /** Unbound Slave on the foe: a control bar floats over its head, strings run to head and limbs, curse words circle its brow. */
    private void slaveZone(MagicMesh m, float t, float dur, float r) {
        float a = span(t, 0, 4, dur - 8, dur), in = ease(t / 8), jerk = sin(t * .45f) * sin(t * .17f);
        float y = 3.1f + 1.6f * (1 - in) + .12f * sin(t * .2f), yaw = t * .025f, tilt = .25f * jerk;
        PaintFigure.rest(); PaintFigure.bend(0, tilt * .6f, 0, tilt);
        figure(BAR, m, 0, y, 0, .14f, yaw, 0, a);
        float cx = cos(yaw), sx = sin(yaw);
        for (int k = 0; k < 6; k++) {
            float u = k < 2 ? (k == 0 ? -1.85f : 1.85f) : k < 4 ? (k == 2 ? -1.0f : 1.0f) : 0, v = k < 4 ? 0 : k == 4 ? -1.3f : 1.3f;
            float bx = u * cx + v * sx, bz = -u * sx + v * cx, by = y + u * tilt * .9f;
            float hy = k < 2 ? .95f + .5f * Math.max(0, jerk * (k == 0 ? 1 : -1)) : k < 4 ? 1.45f : k == 4 ? 1.95f : .65f, hx = k < 2 ? bx * .36f : k < 4 ? bx * .4f : 0, hz = k < 2 ? bz * .36f : k < 4 ? bz * .4f : 0;
            bar(m, bx, by - .15f, bz, hx, hy, hz, .045f, alpha(CRIMSON, a));
            if (k < 4) m.light(hx, hy, hz, .18f, ROSE, .6f * a);
        }
        runeRing(m, 0, 1.82f, 0, 0, 1, 0, .95f, 8, t * .12f, .17f, alpha(CRIMSON, a), alpha(BONE, a));
        hoop2(m, .05f, r * .8f, .1f, alpha(INK, a), 28);
        hoop2(m, .07f, r * .8f, .04f, alpha(CRIMSON, a), 28);
        for (int i = 0; i < 6; i++) { float g = TAU * i / 6; floorRune(m, i, cos(g) * r * .55f, .06f, sin(g) * r * .55f, .24f, g, alpha(WINE, a)); }
        float f = clamp(t / 14);
        if (f < 1) thread(m, 0, 0, 0, 0, y + 1.5f, 0, .9f * (1 - f), alpha(CRIMSON, .6f * (1 - f)));
    }

    /** Ward Circle: four ward stones on the rim, ropes of talismans between them, a written ring underfoot, a faint dome. */
    private void wardZone(MagicMesh m, float t, float dur, float r) {
        float a = span(t, 0, 5, dur - 14, dur), in = ease(t / 14);
        hoop2(m, .05f, r * in, .13f, alpha(BONE, a), 48);
        hoop2(m, .06f, r * in - .28f, .05f, alpha(CRIMSON, a), 48);
        hoop2(m, .05f, r * in * .74f, .07f, alpha(BONE, a * .9f), 40);
        for (int i = 0, n = m.some(20, 12); i < n; i++) { float g = TAU * i / n + t * .01f; floorRune(m, i, cos(g) * r * .85f * in, .07f, sin(g) * r * .85f * in, .34f, g, alpha(BONE, a)); }
        frame(m, 0, .06f, 0, 0, 1, 0, r * .5f * in, 4, t * .015f, .09f, alpha(CRIMSON, a));
        frame(m, 0, .06f, 0, 0, 1, 0, r * .5f * in, 4, t * .015f + PI / 4, .09f, alpha(BONE, a));
        floorRune(m, 4, 0, .08f, 0, r * .17f * in, t * .015f, alpha(CRIMSON, a));
        float rise = ease((t - 2) / 16);
        for (int i = 0; i < 4; i++) {
            float g = TAU * i / 4 + PI / 4, x = cos(g) * r * .94f, z = sin(g) * r * .94f;
            if (rise > 0) STONE.draw(m, x, -2.3f * (1 - rise), z, .092f, -PI / 2 - g, 0, 0, 99, .05f, alpha(0xFFFFFFFF, a));
            float g1 = g + TAU / 4, x1 = cos(g1) * r * .94f, z1 = sin(g1) * r * .94f, up = span(t, 14, 22, dur - 14, dur);
            float px = x, py = 2.0f, pz = z;
            for (int k = 1; k <= 8; k++) {
                float f = k / 8f, b = sin(f * PI) * .16f, X0 = mix(x, x1, f) * (1 + b), Y0 = 2.0f - .5f * sin(f * PI), Z0 = mix(z, z1, f) * (1 + b);
                bar(m, px, py, pz, X0, Y0, Z0, .045f, alpha(WINE, up));
                if (k % 2 == 0 && k < 8) slip(m, k / 2 + i, X0, Y0 - .38f, Z0, .17f, sin(t * .12f + k + i) * .18f, alpha(BONE, up), alpha(CRIMSON, up));
                px = X0; py = Y0; pz = Z0;
            }
            m.light(x, 2.3f * rise, z, .6f, ROSE, .5f * a);
        }
        for (int i = 0, n = m.some(18, 8); i < n; i++) { float g = i * 2.39996f, q = r * (.2f + .75f * rnd(i, 4)), f = frac(t * .018f + rnd(i, 9)); pane(m, MOON, false, cos(g) * q, f * 2.6f, sin(g) * q, .05f, 0, 0, 0, .05f, 0, alpha(i % 3 == 0 ? ROSE : BONE, a * (1 - f))); }
        for (int k = 0; k <= 5; k++) for (int i = 0; i <= 24; i++) { float e = k / 5f * PI / 2, g = TAU * i / 24; m.node(cos(g) * cos(e) * r * in, sin(e) * r * .7f * in, sin(g) * cos(e) * r * in, .5f, .5f, alpha(ROSE, a * (k == 0 ? .16f : k < 3 ? .09f : .03f))); }
        m.net(SOFT, false, 25);
    }

    /** Decaying World: strands of signs crawl out over rotting ground and rear up at their ends. */
    private void decayZone(MagicMesh m, float t, float dur, float r) {
        float a = span(t, 0, 4, dur - 16, dur), grow = ease(t / 26);
        for (int i = 0, n = m.some(130, 60); i < n; i++) {                       // the ground rots block by block
            float g = i * 2.39996f, q = r * (float) Math.sqrt((i + .5f) / n), h = (.13f + .2f * rnd(i, 6)) * smooth((r * grow - q) * .7f + .3f);
            if (h < .03f) continue;
            pane(m, MOON, false, cos(g) * q, .02f + (i % 7) * .002f, sin(g) * q, h, 0, 0, 0, 0, h, alpha(i % 5 == 0 ? WINE : i % 11 == 0 ? 0xFF3A2A22 : INK, a));
        }
        int strands = m.some(12, 7);
        for (int s = 0; s < strands; s++) {
            float base = TAU * s / strands + t * .006f, reach = r * (.72f + .28f * rnd(s, 2)) * grow;
            for (int pass = 0; pass < 2; pass++) {
                for (int i = 0; i <= 12; i++) { float f = i / 12f; strand(m, s, f, base, reach, t, V); m.point(V[0], V[1], V[2], (pass == 0 ? .1f : .036f) * (1 - f * .45f), alpha(pass == 0 ? INK : CRIMSON, a)); }
                m.ribbon(RIBBON, false, 4, -t * .06f);
            }
            for (int i = 0, n = m.some(5, 3); i < n; i++) {
                float f = frac(i / (float) n + t * .012f + s * .13f); strand(m, s, f, base, reach, t, V); float x = V[0], y = V[1] + .3f, z = V[2];
                sign(m, s + i, x, y, z, .16f * sin(f * PI) + .06f, sin(t * .1f + i) * .5f, alpha(i % 2 == 0 ? ROSE : BONE, a));
            }
            strand(m, s, 1, base, reach, t, V);
            float x = V[0], y = V[1], z = V[2];
            plaque(m, s, x, y + .25f, z, .18f, alpha(WINE, a), alpha(BONE, a));
        }
    }
    private static void strand(MagicMesh m, int s, float f, float base, float reach, float t, float[] out) {
        float g = base + .75f * sin(f * 3.4f + s * 1.7f - t * .05f) * f, q = 1.0f + (reach - 1.0f) * f;
        out[0] = cos(g) * q; out[2] = sin(g) * q;
        out[1] = .08f + .3f * (1 - f) + Math.abs(sin(f * 8 - t * .14f + s)) * .35f * f + 1.5f * smooth((f - .7f) / .3f) * (.6f + .4f * sin(t * .1f + s * 2));
    }

    /** Exploding Life, the ground: the shock runs out, the earth splits red. */
    private void blastZone(MagicMesh m, float t, float dur, float r) {
        float f = ease(t / 10), a = span(t, 0, 1, dur - 12, dur);
        for (int i = 0; i < 9; i++) {
            float g = TAU * i / 9 + rnd(i, 1) * .5f, px = 0, pz = 0;
            for (int k = 1; k <= 4; k++) {
                float q = r * f * k / 4f, w = g + (rnd(i * 5 + k, 2) - .5f) * .45f, x = cos(w) * q, z = sin(w) * q;
                bar(m, px, .04f, pz, x, .04f, z, .22f * (1 - k / 5f), alpha(INK, a)); bar(m, px, .06f, pz, x, .06f, z, .08f * (1 - k / 5f), alpha(CRIMSON, a));
                px = x; pz = z;
            }
        }
        float w = .5f + (r - .5f) * f, q = 1 - clamp(t / 16);
        hoop2(m, .12f, w, .3f * q, alpha(BONE, q), 40);
        hoop2(m, .1f, w - .5f * q, .25f * q, alpha(CRIMSON, q), 40);
        for (int i = 0, n = m.some(18, 8); i < n; i++) { float g = TAU * i / n; tongue(m, cos(g) * w * .95f, sin(g) * w * .95f, 1.8f * span(t, 1, 5, 12, 24) * (.5f + rnd(i, 3)), .35f, t, i, WINE, ROSE); }
        for (int i = 0, n = m.some(16, 8); i < n; i++) { float g = i * 2.39996f, e = clamp(t / 20), d = r * (.3f + .7f * rnd(i, 6)) * ease(e); if (e < 1) cube(m, cos(g) * d, .2f + sin(e * PI) * (1 + 2 * rnd(i, 7)), sin(g) * d, .14f + .1f * rnd(i, 8), t * .3f + i, INK, i % 3 == 0 ? CRIMSON : 0xFF6A4A52); }
    }

    /** Undying Curse: a serpent of bone bites its own tail round the caster; a heart beats over the head, tied down to it. */
    private void undyingZone(MagicMesh m, float t, float dur, float r) {
        float a = span(t, 0, 4, dur - 10, dur), in = ease(t / 10), q = 1.45f;
        int bones = m.some(24, 14);
        for (int i = 0; i < bones; i++) {
            float f = i / (float) bones, g = TAU * f + t * .09f, h = .07f + .11f * f;
            if (f > in) break;
            float x = cos(g) * q, z = sin(g) * q, tx = -sin(g), tz = cos(g), y = .3f + .06f * sin(f * 12 - t * .3f);
            box(m, x, y, z, tx * .16f, 0, tz * .16f, 0, h, 0, cos(g) * h, 0, sin(g) * h, SHADE, BONE, a);
            if (i % 3 == 1) thorn(m, x, y + h, z, -tx * .15f, .22f, -tz * .15f, .06f, SHADE, BONE);
        }
        float g = TAU * Math.min(in, 1) + t * .09f, hx = cos(g) * q, hz = sin(g) * q, tx = -sin(g), tz = cos(g);
        box(m, hx + tx * .12f, .36f, hz + tz * .12f, tx * .3f, 0, tz * .3f, 0, .2f, 0, cos(g) * .22f, 0, sin(g) * .22f, SHADE, BONE, a);
        for (int e = -1; e <= 1; e += 2) pane(m, MOON, false, hx + tx * .2f + cos(g) * .23f * e, .44f, hz + tz * .2f + sin(g) * .23f * e, tx * .07f, 0, tz * .07f, 0, .07f, 0, alpha(CRIMSON, a));
        float beat = t % 16, pump = 1 + .28f * span(beat, 0, 1, 1.5f, 4) + .18f * span(beat, 4, 5, 5.5f, 8), y = 2.95f + .08f * sin(t * .15f);
        float yaw = -PI / 2 + sin(t * .06f) * .5f;
        figure(HEART, m, 0, y, 0, .058f * pump * (.3f + .7f * in), yaw, 0, a);
        for (int k = 0; k < 3; k++) {
            float w = TAU * k / 3 - t * .04f;
            for (int i = 0; i <= 8; i++) { float f = i / 8f; m.point(cos(w + f * 2.2f) * q * (1 - f), .3f + (y - .45f) * f * in, sin(w + f * 2.2f) * q * (1 - f), .06f, alpha(f < .5f ? INK : CRIMSON, a * .9f)); }
            m.ribbon(RIBBON, false, 2, t * .1f);
        }
        float ring = beat / 14;
        if (ring < 1) frame(m, 0, y, 0, 0, 1, 0, .5f + 1.1f * ease(ring), 16, 0, .05f * (1 - ring), alpha(ROSE, a * (1 - ring)));
        for (int i = 0; i < 8; i++) { float w = TAU * i / 8 - t * .03f; floorRune(m, i, cos(w) * 1.95f, .05f, sin(w) * 1.95f, .24f, w, alpha(CRIMSON, a * in)); }
    }

    /** Rune Field: a floor of sign plates; red fire jumps from them by turns. */
    private void fieldZone(MagicMesh m, float t, float dur, float r) {
        float a = span(t, 0, 3, dur - 12, dur);
        hoop2(m, .05f, r, .1f, alpha(CRIMSON, a * clamp(t / 8)), 40);
        int n = m.some(19, 12);
        for (int i = 0; i < n; i++) {
            float q = i == 0 ? 0 : (i < 7 ? .42f : .8f) * r, g = i < 7 ? TAU * i / 6 : TAU * (i - 7) / 12 + .25f, x = cos(g) * q, z = sin(g) * q;
            float born = ease((t - q) / 6); if (born <= 0) continue;
            float beat = frac((t + i % 3 * 3.4f) / 10), hot = 1 - clamp(beat * 2.2f);
            float h = .62f * born * (1 + .12f * hot);
            pane(m, MOON, false, x, .03f + i * .0005f, z, h, 0, 0, 0, 0, h, alpha(INK, a));
            frame(m, x, .045f, z, 0, 1, 0, h * 1.32f, 4, PI / 4, .06f, alpha(hot > .3f ? ROSE : CRIMSON, a));
            floorRune(m, i, x, .07f, z, h * .7f, 0, alpha(hot > .5f ? BONE : hot > .15f ? ROSE : CRIMSON, a));
            if (t > 8 && i % 3 == (int) (t / 10) % 3) {
                float up = span(t % 10, 0, 2, 4, 10) * a;
                if (up > .05f) { tongue(m, x, z, 2.8f * up, .46f, t, i, WINE, CRIMSON); tongue(m, x + .2f, z - .15f, 1.7f * up, .28f, t, i + 5, CRIMSON, BONE); sign(m, i + 3, x, .4f + 1.8f * (t % 10) / 10, z, .26f, 0, alpha(BONE, up)); }
            }
        }
    }

    // ------------------------------------------------------------------ bursts
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        switch (spell) {
            case STRIKE -> strikeHit(m, t, dur, p);
            case EATER -> eaterHit(m, t, dur, p);
            case CLEANSE -> cleanseHit(m, t, dur, p);
            case CHANT -> chantHit(m, t, dur, p);
            case TRANSFER -> transferHit(m, t, dur, p);
            case MIRROR -> mirrorBurst(m, t, dur, p);
            case CIRCLE -> wardFlare(m, t, dur, p);
            case DECAY -> decayBurst(m, t, dur, p);
            case EXPLODE -> { if (dur < 16) swell(m, t, dur, p); else explosion(m, t, dur, p); }
            case UNDYING -> undyingBurst(m, t, dur, p);
            case SEVER -> severHit(m, t, dur, p);
            case QUICK -> quicken(m, t, dur, p);
            case DETONATE -> detonate(m, t, dur, p);
            default -> { return false; }
        }
        return true;
    }

    /** Ward Strike hits: a bone spike through the body and three diamond wards stamping out round it. */
    private void strikeHit(MagicMesh m, float t, float dur, float p) {
        float a = span(t, 0, 1, dur - 8, dur), f = ease(t / 8), s = Math.max(.8f, p);
        point3(m, -2.2f * s + 1.4f * s * f, 0, 0, 3.2f * s, 0, 0, .24f * s, .05f, .15f, 1, 4, .8f, SHADE, BONE, a);
        for (int i = 0; i < 3; i++) {
            float q = ease((t - i * 2) / 9); if (q <= 0) continue;
            float r = (.7f + (2.4f - i * .4f) * q) * s, turn = PI / 2 + (i == 1 ? PI / 4 : 0);
            disc(m, (i - 1) * .55f - .02f, .3f, 0, 0, 0, r, 0, r, 0, 4, turn, alpha(CRIMSON, 0), alpha(i == 1 ? CRIMSON : WINE, .6f * a * (1 - .5f * q)));
            frame(m, (i - 1) * .55f, .3f, 0, 1, 0, 0, r, 4, turn, .2f * (1 - .5f * q), alpha(i == 1 ? CRIMSON : BONE, a));
        }
        rune(m, 0, -.6f, .15f, 0, 0, 0, .5f * s * f, 0, .5f * s * f, 0, alpha(PALE, a));
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float g = TAU * i / n, q = (.6f + 2.0f * f) * s; plaque(m, i, sin(i * 3f) * .5f, .15f + sin(g) * q, cos(g) * q, .22f, alpha(INK, a), alpha(i % 2 == 0 ? CRIMSON : ROSE, a)); }
        sparks(m, 0, 0, 0, 2.6f * s, t / 12, m.some(16, 8), 5, BONE, CRIMSON);
        float q = 1 - clamp(t / 7);
        if (q > 0) { m.light(0, 0, 0, 1.8f * s, ROSE, q); thread(m, 0, -1, 0, 0, 3.0f * s, 0, .55f * q, alpha(CRIMSON, q)); }
    }

    /** Hex Eater bites: a maw as big as a cart shuts on the foe and tears the bright blessing out of it, back to the caster. */
    private void eaterHit(MagicMesh m, float t, float dur, float p) {
        float a = span(t, 0, 2, dur - 5, dur), shut = smooth((t - 8) / 3), s = Math.max(.9f, p);
        PaintFigure.rest(); float open = 1.15f * ease(t / 3) * (1 - shut) + .12f * Math.abs(sin(Math.max(0, t - 12) * .8f)) * (t > 12 ? 1 : 0);
        PaintFigure.bend(0, -open * .7f, 0, 0); PaintFigure.bend(1, open, 0, 0);
        float jolt = span(t, 10, 11, 12, 15) * .15f;
        figure(MAW, m, 0, .65f + jolt, 0, .22f * s * (.7f + .3f * ease(t / 5)), -PI / 2, 0, a);
        float bite = span(t, 10, 11, 12, 17);
        if (bite > 0) for (int i = 0; i < 10; i++) { float g = TAU * i / 10, q = 1.7f * s + 1.3f * (t - 10) / 7; thread(m, .1f, sin(g) * q * .55f + .3f, cos(g) * q * .55f, -.2f, sin(g) * q * 1.1f + .3f, cos(g) * q * 1.1f, .2f * bite, alpha(i % 2 == 0 ? CRIMSON : BONE, bite)); }
        for (int i = 0, n = m.some(9, 5); i < n; i++) {
            float e = clamp((t - 10 - i * .4f) / 8); if (e <= 0 || e >= 1) continue;
            float x = -4.5f * s * e, y = .3f + sin(e * PI) * (1.2f + rnd(i, 3)) , z = (rnd(i, 4) - .5f) * 2.6f * (1 - e * .6f);
            int c = i % 3 == 0 ? 0xFF7CF0FF : i % 3 == 1 ? 0xFFFFE066 : 0xFFFFFFFF;
            cube(m, x, y, z, .14f, t * .4f + i, blend(c, INK, .3f), c);
            thread(m, x, y, z, x + .9f, y - cos(e * PI) * .4f, z, .1f, alpha(c, .7f * (1 - e)));
        }
        hoop2(m, -.95f, (.6f + 1.8f * ease(t / 9)) * s, .13f * (1 - t / dur), alpha(CRIMSON, a), 28);
    }

    /** Curse Cleanse on an ally: black signs peel off the body and go white as they rise. */
    private void cleanseHit(MagicMesh m, float t, float dur, float p) {
        float a = span(t, 0, 1.5f, dur - 7, dur);
        for (int i = 0, n = m.some(12, 6); i < n; i++) {
            float e = clamp((t - i * .5f) / 12); if (e <= 0) continue;
            float g = i * 2.39996f + e * 2.5f, q = .45f + 1.1f * e;
            sign(m, i, cos(g) * q * 1.3f, -.7f + 3.6f * ease(e) * (.7f + .5f * rnd(i, 2)), sin(g) * q * 1.3f, .34f, e * 3, alpha(blend(CRIMSON, 0xFFFFFFFF, clamp(e * 1.6f - .25f)), a * (1 - clamp(e * 2 - 1.2f))));
        }
        for (int i = 0; i < 4; i++) { float g = TAU * i / 4 + .5f, h = frac(t / dur + i * .17f); cross(m, cos(g) * 1.4f, -.5f + 3.0f * h, sin(g) * 1.4f, .32f, alpha(i % 2 == 0 ? ROSE : BONE, a * (1 - h * h))); }
        float f = ease(t / 8);
        hoop2(m, -.95f, .3f + 2.2f * f, .16f, alpha(BONE, a), 28); hoop2(m, -.94f, .3f + 1.9f * f, .14f, alpha(CRIMSON, a), 28);
        for (int i = 0; i <= 16; i++) { float g = TAU * i / 16; m.node(cos(g) * 1.1f, -1, sin(g) * 1.1f, .5f, .5f, alpha(ROSE, .8f * a)); m.node(cos(g) * 1.9f, -1 + 4.0f * f, sin(g) * 1.9f, .5f, .5f, alpha(CRIMSON, 0)); }
        m.net(SOFT, false, 2);
        for (int i = 0, n = m.some(7, 4); i < n; i++) {
            float g = TAU * i / n + .2f, e = clamp((t - i * .5f) / 15), q = 1.1f + 1.1f * ease(e), al = a * (1 - e * e * e);
            slip(m, i, cos(g) * q, -.4f + 3.1f * ease(e) + .25f * (i % 2), sin(g) * q, .3f, sin(t * .3f + i) * .35f, alpha(BONE, al), alpha(CRIMSON, al));
        }
        float shine = span(t, 2, 6, 8, 18);
        if (shine > 0) { m.facing(0, 0, 0, V); for (int i = 0; i < 8; i++) { float g = TAU * i / 8, c = cos(g), s = sin(g), q = 1.3f + 1.2f * f, l = (i % 2 == 0 ? 1.7f : 1.0f) * shine;
            float dx = V[3] * c + V[6] * s, dy = V[4] * c + V[7] * s, dz = V[5] * c + V[8] * s;
            point3(m, dx * q, .4f + dy * q, dz * q, dx * l, dy * l, dz * l, .26f * shine, .1f, .25f, 1, 4, 0, ROSE, 0xFFFFFFFF, 1); } }
        hoop2(m, -.9f + 2.6f * clamp(t / 14), .85f, .07f * (1 - clamp(t / 14)), alpha(BONE, a), 24);
        for (int i = 0; i < 6; i++) { float g = TAU * i / 6; thread(m, cos(g) * .7f, -1, sin(g) * .7f, cos(g) * .9f, -1 + 3.4f * f, sin(g) * .9f, .1f * (1 - clamp(t / 16)), alpha(0xFFFFFFFF, a * .8f)); }
    }
    /** A blocky healing cross that faces you. */
    private static void cross(MagicMesh m, float x, float y, float z, float h, int c) {
        m.facing(x, y, z, V); float ux = V[3] * h, uz = V[5] * h, vx = V[6] * h, vy = V[7] * h, vz = V[8] * h;
        pane(m, MOON, false, x, y, z, ux, 0, uz, vx / 3, vy / 3, vz / 3, c); pane(m, MOON, false, x + V[0] * .005f, y + V[1] * .005f, z + V[2] * .005f, ux / 3, 0, uz / 3, vx, vy, vz, c);
    }

    /** Malevolent Femcantation: the veiled singer rises behind the foe and pours her words down on it. */
    private void chantHit(MagicMesh m, float t, float dur, float p) {
        float a = span(t, 0, 3, dur - 8, dur), up = ease(t / 9), s = .105f * Math.max(.9f, p);
        PaintFigure.rest();
        float sing = .42f + .18f * sin(t * 1.1f), lift = -.15f + .55f * ease(t / 14);
        PaintFigure.bend(2, sing, 0, 0); PaintFigure.bend(1, -.12f + .06f * sin(t * .3f), sin(t * .2f) * .12f, 0);
        PaintFigure.bend(3, 0, -lift * .5f, -lift); PaintFigure.bend(4, 0, lift * .5f, lift);
        float y = -1.6f + 2.7f * up + .1f * sin(t * .25f), x = 1.2f;
        figure(CHANTER, m, x, y, 0, s, -PI / 2, 0, a);
        float my = y + 23.5f * s;
        for (int k = 0; k < 4; k++) {
            float f = (t - 5 - k * 4) / 12; if (f <= 0 || f >= 1) continue;
            float cx = x - .4f - (x - .4f) * f, cy = my + (-.2f - my) * f, q = .4f + 2.0f * f, al = a * (1 - f * f);
            runeRing(m, cx, cy, 0, -.55f, 1, 0, q, 10, t * .1f + k, .21f, alpha(CRIMSON, al), alpha(BONE, al));
        }
        for (int i = 0; i < 6; i++) {
            float g = TAU * i / 6 + t * .09f;
            for (int k = 0; k <= 8; k++) { float f = k / 8f; m.point(x + cos(g + f * 3) * (.3f + 1.9f * f) - .3f, y + .9f - 2.4f * f * up, sin(g + f * 3) * (.3f + 1.9f * f), .14f * (1 - f) + .02f, alpha(i % 2 == 0 ? INK : WINE, a)); }
            m.ribbon(RIBBON, false, 1, t * .08f);
        }
        m.light(x, my, 0, 1.0f, CRIMSON, .5f * a);
    }

    /** Curse Transfer lands: the black slips fly in and slap onto the foe, a collar of them draws tight. */
    private void transferHit(MagicMesh m, float t, float dur, float p) {
        float a = span(t, 0, 1.5f, dur - 6, dur), in = ease(t / 8), s = 1.65f * Math.max(.9f, p);
        for (int i = 0, n = m.some(8, 5); i < n; i++) {
            float g = TAU * i / n + .3f, q = .55f + 2.1f * (1 - in), y = -.35f + (i % 3) * .45f + (1 - in) * sin(i * 2f);
            slip(m, i, cos(g) * q * s, y * s, sin(g) * q * s, .28f * s, (1 - in) * 3 + (i % 2 == 0 ? .2f : -.2f), alpha(INK, a), alpha(i % 2 == 0 ? ROSE : BONE, a));
            thread(m, cos(g) * q * s, y * s, sin(g) * q * s, cos(g) * (q + 1.6f * (1 - in)) * s, y * s, sin(g) * (q + 1.6f * (1 - in)) * s, .1f, alpha(WINE, a * (1 - in)));
        }
        for (int i = 0; i < 6; i++) { float e = frac(t / 16 + i / 6f); plaque(m, i, sin(i * 2.6f) * .35f, 1.2f + 2.8f * e, cos(i * 2.6f) * .35f, .34f * (1 - e * .4f), alpha(INK, a * in * (1 - e * e)), alpha(CRIMSON, a * in * (1 - e * e))); }
        hoop2(m, -.93f, .4f + 2.3f * ease(t / 10), .15f * (1 - t / dur), alpha(CRIMSON, a), 32);
        float tight = ease((t - 7) / 5);
        if (t > 7) { hoop2(m, .1f, (1.9f - 1.3f * tight) * s, .13f, alpha(INK, a), 24); hoop2(m, .12f, (1.9f - 1.3f * tight) * s, .05f, alpha(CRIMSON, a), 24); }
        float hit = span(t, 8, 10, 11, 17);
        if (hit > 0) {  for (int i = 0; i < 8; i++) { float g = TAU * i / 8; point3(m, cos(g) * .7f * s, .1f, sin(g) * .7f * s, cos(g) * 1.6f * hit, .3f * hit, sin(g) * 1.6f * hit, .12f * hit, .08f, .2f, 1, 3, 0, WINE, CRIMSON, 1); } m.light(0, .1f, 0, 1.6f, CRIMSON, hit); }
        for (int i = 0; i < 4; i++) { float e = clamp((t - 9 - i * 2) / 10); if (e > 0 && e < 1) plaque(m, i + 4, sin(i * 4f) * 1.1f, 1.2f + 2.0f * e, cos(i * 4f) * 1.1f, .28f * s, alpha(INK, a * (1 - e)), alpha(CRIMSON, a * (1 - e))); }
    }

    /** Mirror Ward raised: the glass flies together from all round, then the light snaps off it. */
    private void mirrorBurst(MagicMesh m, float t, float dur, float p) {
        float a = span(t, 0, 2, dur - 7, dur), in = ease(t / 9), s = Math.max(.9f, p);
        for (int i = 0; i < 6; i++) { float g = TAU * i / 6 + .2f + (1 - in) * 1.6f, q = (.7f + 1.6f * in) * s; mirror(m, cos(g) * q, -.05f + .25f * sin(i * 3f) * (1 - in), sin(g) * q, PI / 2 - g, .058f * s * (.5f + .5f * in), a, t + i * 7); }
        for (int i = 0, n = m.some(14, 8); i < n; i++) { float g = i * 2.39996f, q = 1.0f + 3.0f * ease(t / 16), e = -.4f + 2.4f * rnd(i, 3); point3(m, cos(g) * q, e, sin(g) * q, cos(g) * .5f, .1f, sin(g) * .5f, .09f, .02f, .3f, .5f, 3, t * .5f + i, 0xFF9FB4D8, 0xFFFFFFFF, a * (1 - clamp(t / 18))); }
        float snap = span(t, 8, 9, 10, 18);
        if (snap > 0) { frame(m, 0, -.9f, 0, 0, 1, 0, 1.8f + 1.8f * (t - 8) / 10, 6, 0, .09f * snap, alpha(BONE, snap)); m.light(0, .9f, 0, 1.4f * s, 0xFFD8E4FF, .8f * snap); }
        float cy = 2.3f + .1f * sin(t * .2f);
        frame(m, 0, cy, 0, 1, 0, 0, .7f * s * in, 4, PI / 2, .09f, alpha(BONE, a));
        rune(m, 7, 0, cy, 0, 0, 0, .3f * in, 0, .3f * in, 0, alpha(CRIMSON, a));
    }

    /** The Ward Circle flares: small = a shot turned back on a hex pane, large = a column of signs from the middle. */
    private void wardFlare(MagicMesh m, float t, float dur, float p) {
        float a = span(t, 0, 1, dur - 6, dur), f = ease(t / 6);
        if (p < .7f) {
            f *= 1.6f;
            m.facing(0, 0, 0, V);
            float r = .6f + .85f * f;
            disc(m, -V[0] * .04f, -V[1] * .04f, -V[2] * .04f, V[3] * r, V[4] * r, V[5] * r, V[6] * r, V[7] * r, V[8] * r, 6, t * .05f, alpha(WINE, .1f * a), alpha(CRIMSON, .7f * a));
            for (int i = 0; i < 6; i++) { float g = t * .05f + TAU * i / 6, c = cos(g), q = sin(g), dx = V[3] * c + V[6] * q, dy = V[4] * c + V[7] * q, dz = V[5] * c + V[8] * q; point3(m, dx * r, dy * r, dz * r, dx * .9f * f, dy * .9f * f, dz * .9f * f, .17f * a, .08f, .15f, 1, 4, 0, SHADE, BONE, a); }
            frame(m, 0, 0, 0, V[0], V[1], V[2], r, 6, t * .05f, .14f, alpha(BONE, a));
            frame(m, 0, 0, 0, V[0], V[1], V[2], .35f + .5f * f, 6, -t * .05f, .05f, alpha(CRIMSON, a));
            plaque(m, 1, V[0] * .05f, V[1] * .05f, V[2] * .05f, .42f, alpha(INK, a), alpha(BONE, a));
            sparks(m, 0, 0, 0, 1.3f, t / dur, m.some(10, 5), 2, BONE, CRIMSON);
            return;
        }
        float up = ease(t / 14);
        for (int i = 0, n = m.some(16, 8); i < n; i++) { float g = i * .8f + t * .14f, h = -.9f + 4.2f * up * i / n; sign(m, i, cos(g) * 1.9f, h, sin(g) * 1.9f, .36f, 0, alpha(i % 2 == 0 ? BONE : ROSE, a)); }
        for (int k = 0; k < 3; k++) hoop2(m, -.9f + (k * 1.4f + .2f) * up, 1.0f + .3f * sin(t * .2f + k), .06f, alpha(k == 1 ? CRIMSON : BONE, a), 32);
        thread(m, 0, -1, 0, 0, -1 + 5 * up, 0, .6f * a, alpha(PALE, .55f * a));
        slip(m, 4, 0, 2.0f + .9f * up, 0, .6f, 0, alpha(BONE, a), alpha(CRIMSON, a));
        hoop2(m, -.93f, .5f + 2.6f * f, .14f * (1 - t / dur), alpha(BONE, a), 40);
    }

    /** Decaying World opens: the strands lash out of the caster in every direction. */
    private void decayBurst(MagicMesh m, float t, float dur, float p) {
        float a = span(t, 0, 1.5f, dur - 10, dur), f = ease(t / 14);
        for (int s = 0, n = m.some(10, 6); s < n; s++) {
            float g = TAU * s / n + .2f, up = .15f + .45f * rnd(s, 3);
            for (int pass = 0; pass < 2; pass++) {
                for (int i = 0; i <= 10; i++) { float u = i / 10f * f, q = 1.7f + 3.4f * u, w = g + .5f * sin(u * 4 + s); m.point(cos(w) * q, -.9f + sin(u * PI) * up, sin(w) * q, (pass == 0 ? .09f : .033f) * (1 - u * .6f), alpha(pass == 0 ? INK : CRIMSON, a)); }
                m.ribbon(RIBBON, false, 3, -t * .08f);
            }
            for (int i = 1; i <= 3; i++) { float u = i / 3f * f, q = 1.7f + 3.4f * u, w = g + .5f * sin(u * 4 + s); plaque(m, s + i, cos(w) * q, -.9f + sin(u * PI) * up + .18f, sin(w) * q, .12f, alpha(INK, a), alpha(ROSE, a)); }
        }
        hoop2(m, -.92f, .6f + 4 * f, .25f * (1 - t / dur), alpha(WINE, a), 36);
    }

    /** Exploding Life building: two circles round the dark knot in the belly, the body swelling with light. */
    private void swell(MagicMesh m, float t, float dur, float p) {
        float k = clamp((p - .4f) / .48f), a = span(t, 0, 1, dur - 2, dur), beat = .5f + .5f * sin(t * 1.3f);
        runeRing(m, 0, 0, 0, 0, 1, 0, 1.3f + .9f * k + .07f * beat, 10, t * .15f + p * 9, .21f + .07f * k, alpha(CRIMSON, a), alpha(BONE, a));
        runeRing(m, 0, .2f, 0, 1, .35f, 0, 1.0f + .7f * k, 8, -t * .2f - p * 7, .18f, alpha(CRIMSON, a), alpha(ROSE, a));
        m.facing(0, 0, 0, V);
        float x = V[0] * .5f, y = V[1] * .5f, z = V[2] * .5f;
        if (k < .75f) devilMass(m, x, y, z, .2f + .18f * k, t, a);
        float r = .7f + 1.3f * k + .1f * beat;
        m.shell(SOFT, false, 0, 0, 0, r, t * .1f, alpha(blend(CRIMSON, 0xFFFFFFFF, k * .8f), a * (.55f + .4f * k)), RIM);
        for (int i = 0, n = m.some(5 + (int) (10 * k), 4); i < n; i++) {
            float dx = way(i, n, 0), dy = way(i, n, 1), dz = way(i, n, 2), l = (.8f + 2.8f * k) * (.6f + .4f * sin(t * 1.7f + i * 2));
            point3(m, dx * .35f, dy * .5f, dz * .35f, dx * (l + .5f), dy * (l + .5f), dz * (l + .5f), .09f + .06f * k, .03f, .2f, 1, 3, t, k > .5f ? ROSE : CRIMSON, k > .5f ? 0xFFFFFFFF : PALE, a);
        }
        m.light(x, y, z, .5f + 1.6f * k, blend(CRIMSON, 0xFFFFFFFF, k), a * (.3f + .7f * k));
        thread(m, 0, .8f, 0, 0, 2.2f + 3.0f * k, 0, .12f + .3f * k, alpha(blend(CRIMSON, PALE, k * .6f), a * .85f));
        for (int i = 0; i < 3; i++) hoop2(m, 1.3f + i * .8f * (.6f + k), .65f - i * .12f + .1f * beat, .05f, alpha(i == 1 ? BONE : CRIMSON, a * clamp(k * 3 - i + 1)), 18);
    }

    /** Exploding Life goes off: a white block of light, a red and black cube fireball boiling up, spikes, blocks thrown, two shock rings. */
    private void explosion(MagicMesh m, float t, float dur, float p) {
        float s = Math.max(.9f, p) / 1.4f, f = ease(t / 9), late = clamp((t - 10) / (dur - 10));
        float flash = span(t, 0, 1, 3, 9);
        if (flash > 0) { float h = (.6f + 1.4f * ease(t / 4)) * s; cube(m, 0, .3f, 0, h, .6f, alpha(ROSE, 1), 0xFFFFFFFF); cube(m, 0, .3f, 0, h * .85f, 1.4f, PALE, 0xFFFFFFFF); m.light(0, .3f, 0, 5.0f * s, PALE, flash); }
        float born = clamp((t - 2) / 5);
        for (int i = 0, n = m.some(48, 26); i < n && born > 0; i++) {
            float dx = way(i, n, 0), dy = Math.abs(way(i, n, 1)), dz = way(i, n, 2), in = .55f + .45f * rnd(i, 1), d = (.8f + 2.6f * f + .8f * late) * s * in;
            float h = (.32f + .38f * rnd(i, 2)) * s * born * (1 - late);
            int c = i % 5;
            cube(m, dx * d, -.3f + dy * d * 1.1f + 2.0f * late * late * in, dz * d, h, i * .9f + t * .06f, c < 2 ? INK : c == 2 ? 0xFF4A0618 : c == 3 ? 0xFF8A0828 : CRIMSON, c < 2 ? 0xFF4A1226 : c == 2 ? 0xFFA01034 : c == 3 ? CRIMSON : ROSE);
        }
        for (int i = 0, n = m.some(14, 8); i < n && born > 0; i++) {
            float g = i * 2.39996f, d = (.5f + 2.3f * f) * s * (.5f + .5f * rnd(i, 12));
            m.sprite(SMOKE, false, cos(g) * d, .2f + (.6f + 2.6f * rnd(i, 13)) * s * f + 1.4f * late, sin(g) * d, (.8f + .9f * rnd(i, 14)) * s * (.5f + f * .5f + late * .4f), g + t * .03f, alpha(i % 2 == 0 ? INK : 0xFF3A0616, born * (1 - late * late) * .85f));
            float fire = span(t, 2, 4, 10, 17);
            if (fire > 0 && i % 2 == 0) m.sprite(FLAME, true, cos(g) * d * .8f, .3f + 1.5f * rnd(i, 15) * f, sin(g) * d * .8f, 1.3f * s * f, g, alpha(i % 4 == 0 ? CRIMSON : ROSE, fire));
        }
        float blaze = span(t, 2, 5, 14, dur - 2);
        if (blaze > 0) for (int i = 0, n = m.some(14, 8); i < n; i++) {     // hooked tongues of black-red fire standing up out of the ground
            float g = i * 2.39996f + .7f, d = (.6f + 2.4f * f) * s * (.45f + .55f * rnd(i, 21)), high = (2.2f + 2.4f * rnd(i, 22)) * s * ease(t / 7) * blaze * (1 + .12f * sin(t * .9f + i)), c = cos(g), q = sin(g);
            thorn(m, c * d, -.9f, q * d, c * .9f - q * .5f, high, q * .9f + c * .5f, .42f * s * blaze, INK, CRIMSON);
            thorn(m, c * (d + .35f), -.9f, q * (d + .35f), c * .4f + q * .4f, high * .6f, q * .4f - c * .4f, .24f * s * blaze, CRIMSON, i % 2 == 0 ? ROSE : PALE);
        }
        float core = born * (1 - clamp((t - 14) / 10));
        if (core > .03f) for (int i = 0; i < 5; i++) cube(m, sin(i * 2.5f) * .5f * s, .4f + i * .7f * s * ease(t / 16), cos(i * 2.5f) * .5f * s, (i == 4 ? 1.2f : .8f) * s * core, t * .12f + i, i % 2 == 0 ? CRIMSON : ROSE, 0xFFFFF2F4);
        float spike = span(t, 1, 4, 9, 18);
        if (spike > 0) for (int i = 0, n = m.some(12, 7); i < n; i++) { float dx = way(i, n, 0), dy = way(i, n, 1) * .8f + .2f, dz = way(i, n, 2); point3(m, dx * s, dy * s, dz * s, dx * 4.6f * s * spike, dy * 4.6f * s * spike, dz * 4.6f * s * spike, .28f * s * spike, .15f, .1f, 1, 3, t, i % 2 == 0 ? CRIMSON : SHADE, i % 2 == 0 ? PALE : 0xFFFFFFFF, 1); }
        for (int i = 0, n = m.some(14, 8); i < n; i++) {
            float e = clamp(t / 22), dx = way(i, n, 0), dz = way(i, n, 2), d = 5.4f * s * ease(e) * (.6f + .5f * rnd(i, 9)), y = way(i, n, 1) * d * .6f + 1.6f * sin(e * PI) - 1.3f * e * e;
            if (t > 2 && e < 1) talisman(m, i, dx * d, Math.max(-.7f, y), dz * d, sin(t * .5f + i) * .45f, cos(t * .5f + i) * .45f, 0, cos(t * .5f + i) * .22f, -sin(t * .5f + i) * .22f, 0, alpha(i % 2 == 0 ? BONE : INK, 1 - e * e), alpha(CRIMSON, 1 - e * e));
        }
        float ring = clamp((t - 1) / 18);
        if (ring < 1) {
            runeRing(m, 0, 0, 0, 0, 1, 0, (1 + 4.4f * ease(ring)) * s, 12, t * .1f, .34f * (1 - ring * .6f), alpha(CRIMSON, 1 - ring), alpha(BONE, 1 - ring));
            runeRing(m, 0, .2f, 0, .8f, .35f, .5f, (.8f + 3.4f * ease(ring)) * s, 10, -t * .1f, .26f * (1 - ring * .6f), alpha(INK, 1 - ring), alpha(ROSE, 1 - ring));
        }
        sparks(m, 0, .3f, 0, 5.5f * s, t / 18, m.some(26, 10), 11, BONE, CRIMSON);
    }

    /** The Undying Curse spends itself: ribs of bone shut round the body, the heart swells, breaks and beats on. */
    private void undyingBurst(MagicMesh m, float t, float dur, float p) {
        float a = span(t, 0, 1, dur - 8, dur), in = ease(t / 6), out = ease((t - 16) / 10);
        for (int i = 0; i < 8; i++) {
            float g = TAU * i / 8 + PI / 8, q = 2.6f - 1.4f * in + 1.4f * out, px = 0, py = 0, pz = 0;
            for (int k = 0; k <= 6; k++) {
                float u = k / 6f, w = q * (.55f + .65f * sin(.35f + u * 2.4f)), y = -1 + 2.6f * u * in, x = cos(g) * w, z = sin(g) * w;
                if (k > 0) point3(m, px, py, pz, x - px, y - py, z - pz, .13f * (1 - u * .6f), .11f * (1 - u * .7f), .4f, 1, 4, .8f, SHADE, BONE, a);
                px = x; py = y; pz = z;
            }
        }
        float grow = ease(t / 8), crack = clamp((t - 9) / 8), y = 2.2f;
        PaintFigure.rest();
        figure(HEART, m, 0, y, 0, .085f * Math.max(.8f, p) * grow * (1 + .25f * span(t, 7, 9, 10, 13)), -PI / 2, 0, a);
        if (crack > 0 && crack < 1) {
            for (int i = 0, n = m.some(14, 8); i < n; i++) { float d = 2.4f * ease(crack); cube(m, way(i, n, 0) * d, y + way(i, n, 1) * d - crack * crack, way(i, n, 2) * d, .12f * (1 - crack), t * .4f + i, WINE, ROSE); }
            frame(m, 0, y, 0, 0, 1, 0, .5f + 2.3f * ease(crack), 20, 0, .12f * (1 - crack), alpha(ROSE, 1 - crack));
        }
        hoop2(m, -.93f, .4f + 2.4f * ease(t / 10), .14f * (1 - t / dur), alpha(CRIMSON, a), 32);
        float q = span(t, 7, 9, 10, 18);
        if (q > 0) m.light(0, y, 0, 2.0f, ROSE, q);
        for (int i = 0; i < 6; i++) { float g = TAU * i / 6, h = frac(t / 14 + i * .16f); cross(m, cos(g) * 1.3f, -.8f + 2.8f * h, sin(g) * 1.3f, .17f, alpha(ROSE, a * (1 - h) * clamp((t - 8) / 4))); }
    }

    /** The shears close on the foe's magic: its circle is cut through and the two halves fall apart. */
    private void severHit(MagicMesh m, float t, float dur, float p) {
        float a = span(t, 0, 1, dur - 5, dur), cut = ease((t - 6) / 9), s = Math.max(.9f, p);
        for (int e = -1; e <= 1; e += 2) {
            float oy = e * .8f * cut - cut * cut * .6f * (e < 0 ? 1 : -.2f), oz = e * .8f * cut, tip = e * .7f * cut, q = 2.0f * s;
            float px = 0, py = 0, pz = 0;
            for (int k = 0; k <= 10; k++) {
                float g = (e > 0 ? 0 : PI) + PI * k / 10 + .4f, y = .3f + oy + sin(g) * q, z = oz + cos(g) * q + sin(g) * tip;
                if (k > 0) { bar(m, 0, py, pz, 0, y, z, .1f, alpha(BONE, a)); bar(m, -.02f, .3f + oy + (py - .3f - oy) * .72f, oz + (pz - oz) * .72f, -.02f, .3f + oy + (y - .3f - oy) * .72f, oz + (z - oz) * .72f, .05f, alpha(CRIMSON, a)); }
                if (k % 2 == 1) rune(m, k, -.03f, .3f + oy + sin(g) * q * .86f, oz + cos(g) * q * .86f, 0, 0, .15f, 0, .15f, 0, alpha(PALE, a));
                px = 0; py = y; pz = z;
            }
        }
        PaintFigure.rest(); float snip = .75f * (1 - smooth((t - 4) / 3)) + .12f;
        PaintFigure.bend(1, 0, -snip, 0); PaintFigure.bend(2, 0, snip, 0);
        figure(SHEARS, m, -.7f, .35f, 0, .12f * s, PI / 2, -1.2f, a * (1 - clamp((t - 11) / 6)));
        float slash = span(t, 5, 7, 8, 15);
        if (slash > 0) { crescent(m, -.4f, .3f, 0, 2.6f * s, .5f, 1, .3f * slash, slash); crescent(m, -.45f, .3f, 0, 2.0f * s, -.6f, 1, .2f * slash, slash); m.light(0, .3f, 0, 1.6f, CRIMSON, slash); }
        sparks(m, 0, .3f, 0, 2.6f * s, (t - 6) / 12, m.some(14, 7), 8, BONE, CRIMSON);
        for (int i = 0; i < 5; i++) { float e = clamp((t - 7 - i) / 10); if (e > 0 && e < 1) sign(m, i + 1, -.2f, .3f - 1.2f * e * e + .4f * e, (i - 2) * .6f * (1 + e), .2f, e * 4, alpha(CRIMSON, a * (1 - e))); }
    }

    /** Quickening Curse: a racing heartbeat round the waist, stitches and red crosses running up the body, signs on both fists. */
    private void quicken(MagicMesh m, float t, float dur, float p) {
        float a = span(t, 0, 3, dur - 12, dur);
        float open = clamp(t / 14);
        if (open < 1) for (int i = 0; i < 10; i++) { float g = TAU * i / 10 + open, q = .7f + 1.8f * ease(open); slip(m, i, cos(g) * q, .1f + .4f * sin(g * 2), sin(g) * q, .18f, g, alpha(BONE, 1 - open), alpha(CRIMSON, 1 - open)); }
        for (int k = 0; k < 2; k++) {
            float y0 = k == 0 ? -.2f : -.7f, q = 1.05f - .1f * k;
            for (int i = 0; i <= 36; i++) {
                float f = i / 36f, g = TAU * f, u = frac(f * 2 - t * .06f * (k == 0 ? 1 : -1) + k * .5f), beat = u < .08f ? u / .08f * .42f : u < .16f ? .42f - (u - .08f) / .08f * .72f : u < .24f ? -.3f + (u - .16f) / .08f * .3f : 0;
                m.point(cos(g) * q, y0 + beat, sin(g) * q, .055f, alpha(k == 0 ? CRIMSON : ROSE, a));
            }
            m.ribbon(RIBBON, false, 0, .5f);
        }
        for (int i = 0, n = m.some(7, 4); i < n; i++) {
            float f = frac(t * .07f + i / (float) n), g = i * 2.39996f + t * .03f, x = cos(g) * .85f, z = sin(g) * .85f, y = -.9f + 1.35f * f, q = a * sin(f * PI);
            float sx = -sin(g) * .15f, sz = cos(g) * .15f;
            bar(m, x - sx, y - .15f, z - sz, x + sx, y + .15f, z + sz, .045f, alpha(BONE, q)); bar(m, x - sx, y + .15f, z - sz, x + sx, y - .15f, z + sz, .045f, alpha(BONE, q));
        }
        for (int i = 0; i < 5; i++) { float f = frac(t * .045f + i * .2f), g = TAU * i / 5 - t * .05f; cross(m, cos(g) * 1.3f, -.8f + 1.4f * f, sin(g) * 1.3f, .15f, alpha(ROSE, a * sin(f * PI))); }
        for (int e = -1; e <= 1; e += 2) {
            float x = .12f, y = -.22f, z = e * .55f;
            runeRing(m, x, y, z, 0, 1, .3f * e, .3f, 5, t * .25f * e, .07f, alpha(CRIMSON, a), alpha(BONE, a));
            tongue2(m, x, y - .1f, z, .7f, t, e, a);
        }
        hoop2(m, -.95f, 1.2f, .05f, alpha(CRIMSON, a * .8f), 28);
    }
    /** A short red flame that stands on a fist. */
    private static void tongue2(MagicMesh m, float x, float y, float z, float h, float t, int seed, float a) {
        for (int i = 0; i <= 5; i++) { float f = i / 5f; m.point(x - .1f * f, y + h * f, z + sin(t * .6f - f * 4 + seed) * .12f * f, .17f * (1 - f) + .01f, alpha(blend(WINE, ROSE, f), a * (1 - f * .6f))); }
        m.ribbon(FLAME, false, 1, t * .09f);
    }

    /** Detonation Hex: a charge block wrapped in talismans appears, blinks, and blows everything round it apart. */
    private void detonate(MagicMesh m, float t, float dur, float p) {
        float r = 3.0f * Math.max(1, p), a = span(t, 0, 1, dur - 8, dur), boom = 8;
        float g0 = -.35f;
        if (t < boom) {
            float in = ease(t / 4), swellUp = 1 + .35f * smooth((t - 5) / 3);
            figure(CHARGE, m, 0, .75f + .6f * (1 - in), 0, .1f * in * swellUp, t * .12f, 0, 1);
            if ((int) (t / 2) % 2 == 1) m.shell(SOFT, false, 0, .75f, 0, 1.25f * swellUp, 0, alpha(0xFFFFFFFF, .9f), CORE);
            for (int i = 0; i < 6; i++) { float g = TAU * i / 6 + t * .2f, q = 2.6f - 1.8f * t / boom; slip(m, i, cos(g) * q, .75f, sin(g) * q, .18f, 0, alpha(BONE, in), alpha(CRIMSON, in)); }
        }
        frame(m, 0, g0 + .05f, 0, 0, 1, 0, r * ease(t / boom), 6, t * .02f, .12f, alpha(CRIMSON, a));
        frame(m, 0, g0 + .04f, 0, 0, 1, 0, r * .7f * ease(t / boom), 6, -t * .02f, .08f, alpha(INK, a));
        for (int i = 0; i < 6; i++) { float g = TAU * i / 6 + PI / 6; floorRune(m, i, cos(g) * r * .7f, g0 + .08f, sin(g) * r * .7f, .34f * clamp(t / boom), g, alpha(BONE, a)); }
        if (t < boom) return;
        float e = clamp((t - boom) / (dur - boom)), f = ease((t - boom) / 7), flash = span(t, boom, boom + 1, boom + 2, boom + 6);
        if (flash > 0) { cube(m, 0, .75f, 0, .5f + .9f * f, .7f, ROSE, 0xFFFFFFFF); m.light(0, .75f, 0, 3.8f, ROSE, flash); }
        thread(m, 0, 0, 0, 0, 2 + 3.4f * f, 0, 1.0f * (1 - e), alpha(ROSE, (1 - e) * .8f));
        for (int i = 0, n = m.some(34, 18); i < n; i++) {
            float g = i * 2.39996f, d = (.5f + 2.4f * f) * (.35f + .65f * rnd(i, 1)), h = (.22f + .34f * rnd(i, 3)) * (1 - e);
            int c = i % 4;
            cube(m, cos(g) * d, .35f + rnd(i, 2) * 2.2f * f * (1 - d / 4) + 1.2f * e, sin(g) * d, h, i + t * .07f, c < 2 ? INK : c == 2 ? 0xFF7A0824 : CRIMSON, c < 2 ? 0xFF4A1226 : c == 2 ? ROSE : PALE);
        }
        for (int i = 0, n = m.some(18, 9); i < n; i++) {
            float g = i * 2.39996f + 1, d = r * ease(e * 1.3f) * (.5f + .7f * rnd(i, 4)), y = .6f + sin(Math.min(1, e * 1.2f) * PI) * (.8f + 2.0f * rnd(i, 5));
            cube(m, cos(g) * d, y * (1 - e * e * .7f), sin(g) * d, (.13f + .12f * rnd(i, 6)) * (1 - e * .6f), t * .4f + i, i % 2 == 0 ? WINE : SHADE, i % 2 == 0 ? CRIMSON : BONE);
        }
        for (int i = 0, n = m.some(10, 6); i < n; i++) { float g = TAU * i / n; point3(m, cos(g) * r * .75f * f, g0, sin(g) * r * .75f * f, cos(g) * .6f, 2.4f * span(t, boom, boom + 3, boom + 5, dur), sin(g) * .6f, .2f, .18f, .1f, 1, 3, 0, INK, CRIMSON, a); }
        frame(m, 0, .5f, 0, 0, 1, 0, .6f + r * f, 20, 0, .22f * (1 - e), alpha(BONE, 1 - e));
        sparks(m, 0, .75f, 0, r * 1.2f, e * 1.4f, m.some(18, 8), 4, BONE, CRIMSON);
    }
}
