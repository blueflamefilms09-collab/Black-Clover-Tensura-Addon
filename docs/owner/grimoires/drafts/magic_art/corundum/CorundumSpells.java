package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Corundum Magic: firm six-sided gems, ruby red and sapphire blue, that hit flat and hard; lavender raw corundum for the walls and the armour. */
final class CorundumSpells extends MagicArt {
    private static final String[] PAGES = {"corundum_strike", "ruby_shards", "sapphire_lance", "corundum_fracture", "hard_blast", "corundum_rush", "gem_wall",
            "gem_armour", "corundum_bastion", "ideal_closer", "star_corundum", "ideal_closer_fist", "ruby_flare", "sapphire_salve"};
    private static final int STRIKE = 0, SHARDS = 1, LANCE = 2, FRACTURE = 3, BLAST = 4, RUSH = 5, WALL = 6, SKIN = 7, BASTION = 8, CLOSER = 9, STAR = 10, FIST = 11, FLARE = 12, SALVE = 13;

    private static final int KIT = NAMES.length - 1;
    private static final PaintFigure TOWER = new PaintFigure("corundum_tower", KIT), RAMPART = new PaintFigure("corundum_rampart", KIT), CLOSER_F = new PaintFigure("corundum_closer", KIT);

    /** Each gem: deep, body, lit, shine. 0 ruby, 1 sapphire, 2 raw corundum. */
    private static final int[][] GEM = {{0xFF4A0418, 0xFFC21038, 0xFFFF4A66, 0xFFFFD4DC}, {0xFF081448, 0xFF1A48C4, 0xFF4E94FF, 0xFFD8EAFF}, {0xFF22223C, 0xFF6E70A0, 0xFFBEC2E2, 0xFFF4F4FF}};
    private static final int RUBY = 0, SAPPH = 1, STONE = 2, WHITE = 0xFFFFFFFF;
    private static final int[] CAP = {1, 0, 2, 5, 3, 4};

    @Override String[] pages() { return PAGES; }

    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float L, float p) {
        switch (spell) {
            case STRIKE -> slug(m, t, dur, L, p);
            case SHARDS -> needles(m, t, dur, L, p);
            case LANCE -> lance(m, t, dur, L, p);
            case FRACTURE -> wedge(m, t, dur, L, p);
            case RUSH -> rush(m, t, dur, L, p);
            case FIST -> punchLine(m, t, dur, L);
            default -> { return false; }
        }
        return true;
    }

    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        switch (spell) {
            case BLAST -> eruption(m, t, dur, r);
            case WALL -> wall(m, t, dur);
            case SKIN -> skin(m, t, dur);
            case BASTION -> { if (dur < 60) keep(m, t, dur, r); else bastion(m, t, dur, r); }
            case CLOSER -> { if (dur >= 90) closer(m, t, dur); else if (dur >= 30) closing(m, t, dur); else limbs(m, t, dur); }
            case STAR -> star(m, t, dur, r);
            case FIST -> shatterGround(m, t, dur, r);
            case FLARE -> flare(m, t, dur, r);
            case SALVE -> salve(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }

    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        switch (spell) {
            case STRIKE -> stamp(m, t, dur, p);
            case SHARDS -> pinned(m, t, dur, p);
            case FRACTURE -> cracked(m, t, dur, p);
            case FIST -> { if (dur >= 32) { if (t < 22) reticle(m, t); else knuckles(m, t - 22, dur - 22, 1.4f * p); } else if (dur > 23) gather(m, t, dur); else knuckles(m, t, dur, 1.3f * p); }
            default -> { return false; }
        }
        return true;
    }

    // ------------------------------------------------------------------ the material
    /** A six-sided gem from x,y,z along d: straight flanks, then a short point (or a flat blunt end). Each flank its own flat tone. About 10 faces. */
    private static void gem(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float half, float turn, int c, float left, boolean blunt) {
        float l = len(dx, dy, dz);
        if (half < 0.012f || l < 0.02f || left < 0.03f) return;
        axes(dx, dy, dz);
        float belly = blunt ? 1 : Math.max(0.55f, 1 - 1.3f * half / l), ex = m.eye(0) - x - dx * 0.5f, ey = m.eye(1) - y - dy * 0.5f, ez = m.eye(2) - z - dz * 0.5f;
        int[] g = GEM[c];
        for (int s = 0; s < 6; s++) {
            float a = turn + TAU * s / 6, b = turn + TAU * (s + 1) / 6, mid = (a + b) / 2, nu = cos(mid), nv = sin(mid), nx = F[3] * nu + F[6] * nv, ny = F[4] * nu + F[7] * nv, nz = F[5] * nu + F[8] * nv;
            if (nx * ex + ny * ey + nz * ez < -0.4f * l * Math.abs(F[0] * ex + F[1] * ey + F[2] * ez) / Math.max(0.1f, len(ex, ey, ez)) - half) continue;
            float lit = clamp(0.42f + 0.34f * (nx * 0.4f + ny * 0.8f + nz * 0.3f) + (s % 2 == 0 ? 0.24f : -0.06f));
            int low = alpha(blend(g[0], g[1], lit * 1.6f), left), high = alpha(blend(g[1], g[2], lit * 1.5f - 0.35f), left), tip = alpha(blend(g[2], g[3], lit * 0.8f), left);
            int rows = blunt ? 2 : 3;
            for (int k = 0; k < rows; k++) for (int e = 0; e < 2; e++) {
                float q = e == 0 ? a : b, r = k == 0 ? half * 0.86f : k == 1 ? half : 0, f = k == 0 ? 0 : k == 1 ? belly : 1, u = cos(q) * r, v = sin(q) * r;
                m.node(x + dx * f + F[3] * u + F[6] * v, y + dy * f + F[4] * u + F[7] * v, z + dz * f + F[5] * u + F[8] * v, 0.4f, 0.4f, k == 0 ? low : k == 1 ? high : tip);
            }
            m.net(MOON, false, 2);
            if (s % 2 == 0) {                                                          // the light that lies on every other edge
                float u = cos(a) * half * 1.02f, v = sin(a) * half * 1.02f, ux = F[3] * u + F[6] * v, uy = F[4] * u + F[7] * v, uz = F[5] * u + F[8] * v;
                m.point(x + ux * 0.86f, y + uy * 0.86f, z + uz * 0.86f, half * 0.05f, alpha(g[3], 0.5f * left));
                m.point(x + dx * belly + ux, y + dy * belly + uy, z + dz * belly + uz, half * 0.09f, alpha(g[3], left));
                m.ribbon(RIBBON, true, 0, 0.5f);
            }
        }
        float end = blunt ? 1 : 0;                                                     // the flat ends, the one that shows
        for (int k = 0; k < 2; k++) {
            float f = k == 0 ? 0 : end, r = k == 0 ? half * 0.86f : half, way = k == 0 ? -1 : 1;
            if (k == 1 && !blunt || way * (F[0] * (m.eye(0) - x - dx * f) + F[1] * (m.eye(1) - y - dy * f) + F[2] * (m.eye(2) - z - dz * f)) <= 0) continue;
            for (int n = 0; n < 6; n++) {                                          // two quads make the hexagon
                float a = turn + TAU * CAP[n] / 6, u = cos(a) * r, v = sin(a) * r;
                m.node(x + dx * f + F[3] * u + F[6] * v, y + dy * f + F[4] * u + F[7] * v, z + dz * f + F[5] * u + F[8] * v, 0.4f, 0.4f, alpha(CAP[n] == 0 ? blend(g[2], g[3], 0.5f) : CAP[n] > 2 ? g[1] : g[2], left));
            }
            m.net(MOON, false, 2);
        }
    }

    /** A small broken gem: pointed at both ends, turning. */
    private static void chip(MagicMesh m, float x, float y, float z, float s, float turn, int c, float left) {
        float a = cos(turn) * s, b = sin(turn * 1.3f) * s, d = sin(turn) * s;
        gem(m, x, y, z, a, b + s * 0.4f, d, s * 0.55f, turn, c, left, false); gem(m, x, y, z, -a * 0.6f, -b * 0.6f - s * 0.24f, -d * 0.6f, s * 0.55f, turn, c, left, false);
    }

    /** Chips thrown from a place in all directions that fall; {@code e} 0..1. */
    private static void spray(MagicMesh m, float x, float y, float z, float reach, float e, int many, int salt, float s, int c) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, n = m.some(many, many / 3); i < n; i++) {
            float d = reach * (0.45f + 0.75f * rnd(i, salt)) * ease(e);
            chip(m, x + way(i, n, 0) * d, y + way(i, n, 1) * d - reach * 0.9f * e * e, z + way(i, n, 2) * d, s * (0.6f + 0.8f * rnd(i, salt + 1)) * (1 - 0.5f * e), i * 2.1f + e * 7, c < 0 ? i % 2 : c, 1 - smooth((e - 0.7f) / 0.3f));
        }
    }

    /** A firm six-cornered ring across n with a glowing edge: the mark every gem blow leaves. */
    private static void hex(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float r, float wide, float turn, int c, float left) {
        if (r < 0.05f || left < 0.03f) return;
        axes(nx, ny, nz);
        for (int i = 0; i <= 6; i++) {
            float a = turn + TAU * i / 6, u = cos(a), v = sin(a), ox = F[3] * u + F[6] * v, oy = F[4] * u + F[7] * v, oz = F[5] * u + F[8] * v;
            m.node(x + ox * (r - wide), y + oy * (r - wide), z + oz * (r - wide), 0.4f, 0.4f, alpha(GEM[c][1], left)); m.node(x + ox * r, y + oy * r, z + oz * r, 0.4f, 0.4f, alpha(GEM[c][i % 2 == 0 ? 2 : 1], left));
        }
        m.net(MOON, false, 2);
        for (int i = 0; i <= 6; i++) { float a = turn + TAU * i / 6, u = cos(a) * r, v = sin(a) * r; m.point(x + F[3] * u + F[6] * v, y + F[4] * u + F[7] * v, z + F[5] * u + F[8] * v, Math.min(0.3f, wide * 0.55f), alpha(blend(GEM[c][2], GEM[c][3], 0.5f), left)); }
        m.ribbon(RIBBON, true, 3, 0.5f);
    }

    private static void glint(MagicMesh m, float x, float y, float z, float r, float spin, int c, float left) {
        if (r < 0.02f || left < 0.04f) return;
        m.sprite(SPARK, true, x, y, z, r, spin, alpha(GEM[c][3], left));
    }

    /** Small beside the eye, so that nothing of a ring round him blocks the view. */
    private static float clear(MagicMesh m, float x, float z) { return smooth((len(x - m.eye(0), z - m.eye(2), 0) - 1.4f) / 3.8f); }

    // ------------------------------------------------------------------ flying gems
    /** Corundum Strike: a blunt ruby ram as wide as a door among six smaller fists of gem; hex shocks and tumbling chips stay in its wake. */
    private void slug(MagicMesh m, float t, float dur, float L, float p) {
        float x = Math.min(L, L * t / dur + 1.3f + 2.4f * p), in = ease(t / 3), left = 1 - smooth((t - dur + 2) / 2), roll = t * 0.22f;
        if (t < 6) for (int i = 0; i < 4; i++) { float a = TAU * i / 4 + PI / 4, r = (0.6f + t * 0.35f) * p; gem(m, 1.3f, cos(a) * r, sin(a) * r, 0, cos(a) * 0.9f * p, sin(a) * 0.9f * p, 0.32f * p * (1 - t / 6), i, i % 2, 1, true); }      // the four blocks that stamp it out
        for (int i = 0, n = m.some(20, 10); i < n; i++) {                              // chips it sheds, falling beside the path
            float at = 2 + (L - 2) * i / n, age = t - at * dur / L;
            if (age <= 0 || age > 12) continue;
            chip(m, at, (rnd(i, 1) - 0.4f) * 1.4f * p - 0.02f * age * age, (i % 2 == 0 ? 1 : -1) * (1.2f + 0.5f * rnd(i, 2) + 0.1f * age) * p, 0.42f * p * (1 - age / 12), i + t * 0.4f, i % 3 == 0 ? 1 : 0, 1);
        }
        float tail = x - 1.6f;
        for (int k = 0; k < 6 && tail > 0.2f; k++) {
            float a = TAU * k / 6 + roll, r = 1.45f * p * in;
            m.point(x - 0.9f - tail, cos(a) * r * 1.5f, sin(a) * r * 1.5f, 0.3f * p, alpha(GEM[k % 2][1], 0.7f * left)); m.point(x - 0.9f, cos(a) * r, sin(a) * r, 0.48f * p, alpha(GEM[k % 2][2], left)); m.ribbon(RIBBON, false, 0.6f, -t * 0.1f);
            gem(m, x - 1.2f * p, cos(a) * r, sin(a) * r, 1.5f * p, cos(a) * 0.55f * p, sin(a) * 0.55f * p, 0.52f * p, k, k % 2, left, false);
        }
        for (int k = 0; k < 4; k++) {                                                   // the doors of gem it breaks open, left standing along its way
            float at = 1.6f + (L - 3) * k / 4f, age = (t - at * dur / L) / 9;
            if (at > x || age >= 1) continue;
            hex(m, at, 0, 0, 1, 0, 0, (1.3f + 1.3f * ease(age)) * p, 0.34f * p * (1 - age), k * 0.5f + age, k % 2, 1 - age * age);
        }
        gem(m, x - 1.9f * p, 0, 0, 2.2f * p, 0, 0, 1.05f * p * in, roll, RUBY, left, true);
        gem(m, x - 2.6f * p, 0, 0, 0.75f * p, 0, 0, 0.5f * p * in, -roll, SAPPH, left, true);
        m.halo(x, 0, 0, 0.9f, 2.0f * p, alpha(GEM[0][2], 0.35f * left));
        glint(m, x + 0.15f, 0.5f * p, 0.5f * p, 0.8f * p, t * 0.3f, RUBY, left);
    }

    /** Ruby Shards: one of the three, a long ruby needle with two splinters wide beside it, each dragging its fire. */
    private void needles(MagicMesh m, float t, float dur, float L, float p) {
        float s = p / 0.6f, x = Math.min(L, L * t / dur + 3.0f), left = 1 - smooth((t - dur + 2) / 2);
        if (t < 5) for (int i = 0; i < 6; i++) { float a = TAU * i / 6 + 0.3f, r = (0.5f + t * 0.32f) * s; gem(m, 1.2f, cos(a) * r, sin(a) * r, 0.1f, cos(a) * 0.9f * s, sin(a) * 0.9f * s, 0.14f * s, i, RUBY, 1 - t / 5, false); }
        for (int k = 0; k < 3; k++) {
            float side = k == 0 ? 0 : k == 1 ? 1 : -1, open = ease(t / 4), z = side * 1.45f * s * open, y = k == 0 ? 0.3f * s * open : -0.25f * s * open, back = k == 0 ? 0 : 0.9f, at = x - back, ln = Math.min(Math.max(0.1f, at - 1.3f), (k == 0 ? 2.6f : 1.9f) * s);
            if (at < 0.5f) continue;
            gem(m, at - ln, y, z, ln, 0, 0, (k == 0 ? 0.3f : 0.21f) * s, k + t * 0.25f, RUBY, left, false);
            float tail = Math.max(0, at - ln * 0.6f - 1.4f);
            for (int o = 0; o < 2 && tail > 0.1f; o++) {
                for (int i = 0; i <= 8; i++) { float f = i / 8f; m.point(at - ln * 0.6f - tail * (1 - f), y + sin(t * 0.9f + i + k + o * 2) * 0.16f * s * (1 - f) + (1 - f) * 0.2f, z, ((o == 0 ? 0.24f : 0.1f) + (o == 0 ? 0.4f : 0.2f) * f) * s, alpha(o == 0 ? blend(0xFFB00818, 0xFFF04010, f) : blend(0xFFFF7018, 0xFFFFE070, f * f), (0.35f + 0.65f * f) * left)); }
                m.ribbon(FLAME, false, 1.4f + tail * 0.12f, -t * 0.12f + k * 0.3f + o * 0.5f);
            }
            for (int i = 0; i < 3; i++) { float f = frac(t * 0.13f + i / 3f + k * 0.2f); if (tail > 1) m.sprite(SPARK, true, at - ln - tail * f, y + 0.5f * f * s, z + (rnd(i, k) - 0.5f) * 0.8f * s, 0.22f * s * (1 - f), i + t, alpha(0xFFFFB040, left)); }
            glint(m, at, y, z, 0.45f * s, t * 0.4f + k, RUBY, left);
        }
    }

    /** Sapphire Lance: one enormous hex lance out to the far end at once, a crown of sapphire blades at its root; then it breaks into lengths. */
    private void lance(MagicMesh m, float t, float dur, float L, float p) {
        float go = ease(t / 3), from = 1.8f, end = from + (L - from) * go, broke = clamp((t - 11) / (dur - 11)), left = 1 - smooth((broke - 0.45f) / 0.55f), r = 0.36f * p;
        if (t < 11) {
            gem(m, from, -0.1f, 0, end - from, 0.1f, 0, r, t * 0.08f, SAPPH, 1, false);
            gem(m, from, -0.1f, 0, -0.9f, 0, 0, r * 0.9f, t * 0.08f, SAPPH, 1, false);
            for (int i = 0; i < 4; i++) { float f = frac(t * 0.09f + i * 0.25f), x = from + (end - from) * f, a = i * 2.4f; chip(m, x, cos(a) * (0.7f + 0.3f * f) * p, sin(a) * (0.7f + 0.3f * f) * p, 0.2f * p * sin(PI * f), a + t * 0.2f, SAPPH, 1); }
            for (int i = 0; i < 4; i++) { float a = i * TAU / 4 + t * 0.2f; m.point(from, cos(a) * r, sin(a) * r, 0.02f, alpha(0xFFD8F0FF, 0)); m.point((from + end) / 2, cos(a + 3) * r * 1.9f, sin(a + 3) * r * 1.9f, 0.07f * p, alpha(0xFF9CD0FF, 0.9f)); m.point(end, cos(a + 6) * r * 0.6f, sin(a + 6) * r * 0.6f, 0.02f, WHITE); m.ribbon(RIBBON, true, 2, -t * 0.2f); }
        } else for (int i = 0, n = m.some(14, 7); i < n; i++) {
            float x = from + (end - from) * (i + 0.5f) / n, fall = broke * broke * (1 + 1.6f * rnd(i, 3));
            gem(m, x - 0.45f, -0.1f - fall + 0.3f * broke * (rnd(i, 4) - 0.3f), (rnd(i, 5) - 0.5f) * 1.5f * ease(broke), 0.95f, (rnd(i, 6) - 0.5f) * broke, (rnd(i, 7) - 0.5f) * broke, r * (1 - 0.3f * broke), i + broke * 3, SAPPH, left, i % 3 == 0);
        }
        float open = ease(t / 4) * (1 - smooth((broke - 0.3f) / 0.5f));                 // the crown round the grip, seen from behind the caster
        for (int i = 0; i < 6; i++) {
            float a = TAU * i / 6 + PI / 6 + t * 0.07f, q = (i % 2 == 0 ? 1.7f : 1.25f) * p * open, u = cos(a), v = sin(a);
            gem(m, from + 0.2f, -0.1f + u * r * 0.6f, v * r * 0.6f, 1.25f * p * open, u * q, v * q, 0.17f * p * open, i, SAPPH, 1, false);
        }
        if (t > 2 && t < 13) {                                                          // the far end punches
            float e = (t - 2) / 11;
            for (int i = 0; i < 8; i++) { float a = TAU * i / 8, o = ease(e * 1.6f), q = (0.3f + 1.7f * o) * p, ln = 1.0f * p * (1 - e); gem(m, L - 0.3f, sin(a) * q, cos(a) * q, -0.4f * ln, sin(a) * ln, cos(a) * ln, 0.2f * p * (1 - e), i, SAPPH, 1, false); }
            spray(m, L, 0, 0, 2.2f * p, e, 14, 9, 0.22f * p, SAPPH);
            m.light(L, 0, 0, 1.4f * p * (1 - e), GEM[1][2], 1 - e);
        }
    }

    /** Corundum Fracture: a great cutting wedge, ruby and sapphire blades crossed, spinning as it flies; white cracks tear the air behind it. */
    private void wedge(MagicMesh m, float t, float dur, float L, float p) {
        float x = Math.min(L, L * t / dur + 2.6f), left = 1 - smooth((t - dur + 2) / 2), in = ease(t / 3), roll = t * 0.55f + 0.6f, ln = Math.min(Math.max(0.3f, x - 0.5f), 2.6f * p);
        for (int k = 0; k < 4; k++) {
            float a = roll + PI / 2 * k, r = 1.9f * p * in, u = cos(a) * r, v = sin(a) * r; int c = k % 2;
            gem(m, x - ln * 0.4f, 0, 0, -ln * 0.4f, u * 1.2f, v * 1.2f, 0.52f * p, a, c, left, false);                  // the four flukes
            float back = Math.min(x - 1.6f, 6 * p);
            if (back > 0.3f) arc(m, x - ln * 0.8f, u * 0.9f, v * 0.9f, x - ln * 0.8f - back, u * 1.05f, v * 1.05f, 9, 0.8f * p, 0.06f * p, (int) (t / 3) * 3 + k, 1, left, GEM[c][0], GEM[c][2], WHITE);
        }
        gem(m, x - ln, 0, 0, ln, 0, 0, 0.7f * p * in, roll, RUBY, left, false);
        gem(m, x - ln, 0, 0, -1.1f * p, 0, 0, 0.7f * p * in, roll, SAPPH, left, false);
        float split = ease(t / 4);
        for (int i = 0; i < 7; i++) { float a = i * TAU / 7 + 0.35f, q = (1.5f + 0.9f * rnd(i, 31)) * p * split; arc(m, 1.8f, cos(a) * 0.5f, sin(a) * 0.5f, 2.1f, cos(a) * q, sin(a) * q, 6, 0.5f * p, 0.085f * p, i * 5 + (int) (t / 4), 1, left, GEM[i % 2][1], GEM[i % 2][2], WHITE); }
        if (t < 7) m.light(1.3f, 0, 0, 1.2f * p * (1 - t / 7), WHITE, 1 - t / 7);
        glint(m, x, 0, 0, 0.9f * p, roll, RUBY, left);
    }

    /** Corundum Rush: gem walls burst up along the path like a bow wave, and two broad plates plough ahead. */
    private void rush(MagicMesh m, float t, float dur, float L, float p) {
        float left = 1 - smooth((t - dur + 3) / 3);
        int n = m.some(Math.max(4, Math.round(L)), 4);
        for (int i = 0; i < n; i++) {
            float x = L * (i + 0.3f) / n, born = 4f * i / n, g = ease((t - born) / 3), old = clamp((t - born - 6) / 5);
            if (g <= 0) continue;
            for (int s = -1; s <= 1; s += 2) {
                float z = s * (0.95f + 0.25f * rnd(i + s, 2)), h = (1.3f + 0.9f * rnd(i * 2 + s, 3)) * g * (1 - 0.5f * old);
                gem(m, x, -1, z, -0.55f * g, h, s * 0.65f * g, 0.23f * g, i + s, i % 2 == 0 ? RUBY : SAPPH, left * (1 - smooth(old * 1.4f - 0.4f)), false);
                gem(m, x - 0.35f, -1, z * 0.82f, -0.2f * g, h * 0.45f, s * 0.2f * g, 0.14f * g, i, i % 2 == 0 ? SAPPH : RUBY, left * (1 - old), false);
            }
        }
        float go = ease(t / 5), x = L * go;
        for (int s = -1; s <= 1; s += 2) {                                             // the plates that plough, one at each side of him
            float z = s * 1.15f;
            gem(m, x + 0.2f, -0.45f, z, 1.5f, 0.1f, -s * 0.6f, 0.45f, PI / 6, s < 0 ? RUBY : SAPPH, left, false);
            gem(m, x + 0.2f, -0.45f, z, -0.6f, 0.05f, s * 0.25f, 0.45f, PI / 6, s < 0 ? RUBY : SAPPH, left, false);
            for (int k = 0; k < 2; k++) { m.point(Math.max(0, x - 4), -0.6f + k * 0.8f, z * 1.15f, 0.02f, 0); m.point(x, -0.5f + k * 0.7f, z, 0.11f, alpha(GEM[s < 0 ? 0 : 1][2], left)); m.ribbon(RIBBON, false, 1, -t * 0.2f); }
        }
        if (t < 9) spray(m, L + 1.2f, -0.3f, 0, 1.8f, t / 9, 10, 4, 0.16f, -1);
    }

    /** The fist's own blow line (sent by the gauntlet): a heavy triple streak of gem. */
    private void punchLine(MagicMesh m, float t, float dur, float L) {
        float go = ease(t / (0.6f * dur)), left = 1 - smooth((t - 0.6f * dur) / (0.4f * dur));
        for (int k = 0; k < 3; k++) {
            float z = (k - 1) * 0.6f, y = k == 1 ? 0.3f : -0.15f, x = L * go - (k == 1 ? 0 : 0.5f);
            if (x < 0.6f) continue;
            gem(m, Math.max(0.2f, x - 1.4f), y, z, Math.min(1.4f, x - 0.2f), 0, 0, 0.22f, k, k % 2, left, true);
            m.point(0.2f, y, z, 0.02f, 0); m.point(x, y, z, 0.18f, alpha(GEM[k % 2][2], left)); m.ribbon(RIBBON, false, 1, -t * 0.2f);
        }
    }

    // ------------------------------------------------------------------ what they leave where they hit
    /** Strike's hit: a flat six-sided stamp as big as a door, ruby fists punched outward from it. */
    private void stamp(MagicMesh m, float t, float dur, float p) {
        float e = t / dur, o = ease(t / 5), left = 1 - smooth((e - 0.6f) / 0.4f);
        hex(m, 0.45f, 0.2f, 0, 1, 0, 0, (0.6f + 1.2f * o) * p, (0.6f + 1.2f * o) * p * (0.55f + 0.4f * ease(e)), PI / 2, RUBY, left);     // the slab, behind the foe
        hex(m, 0.4f, 0.2f, 0, 1, 0, 0, (0.35f + 0.65f * o) * p, 0.3f * p * (1 - e), PI / 6, SAPPH, left);
        float rise = ease(t / 4) * (1 - smooth((e - 0.6f) / 0.4f));
        for (int i = 0; i < 7 && rise > 0.03f; i++) { float a = i * TAU / 7 + 0.2f, c = cos(a), q = sin(a), h = (2.0f + 1.4f * rnd(i, 21)) * p * rise; gem(m, c * 0.55f * p, -1, q * 0.55f * p, c * h * 0.45f, h, q * h * 0.45f, 0.26f * p * rise, i, i % 2, left, false); }
        hex(m, 0, 0, 0, 1, 0, 0, (0.4f + 1.1f * o) * p, 0.34f * p * (1 - 0.7f * e), PI / 2, RUBY, left);
        hex(m, -0.25f, 0, 0, 1, 0, 0, (0.3f + 0.85f * ease(t / 8)) * p, 0.16f * p * (1 - e), PI / 6, SAPPH, left);
        axes(1, 0, 0);
        for (int i = 0; i < 6; i++) {
            float a = TAU * i / 6 + PI / 2, u = cos(a), v = sin(a), y = F[4] * u + F[7] * v, z = F[5] * u + F[8] * v, r = (0.3f + 0.8f * o) * p, ln = 1.15f * p * ease(t / 3);
            gem(m, 0, y * r, z * r, -0.15f, y * ln, z * ln, 0.36f * p * (1 - 0.6f * e), i, i % 2, left, true);
            axes(1, 0, 0);
        }
        gem(m, -0.1f, 0, 0, -0.75f * p * o * (1 - e), 0, 0, 0.42f * p * (1 - e), t * 0.1f, RUBY, left, false);
        spray(m, -0.2f, 0, 0, 2.6f * p, e, 18, 5, 0.24f * p, -1);
        m.light(-0.3f, 0, 0, 1.5f * p * (1 - e), GEM[0][2], 1 - e);
    }

    /** The shards' hit: they stand out of the foe like a pincushion and the fire takes it. */
    private void pinned(MagicMesh m, float t, float dur, float p) {
        float e = t / dur, o = ease(t / 3), left = 1 - smooth((e - 0.7f) / 0.3f);
        for (int i = 0; i < 9; i++) {
            float a = i * 2.4f, u = 1 - (i + 0.5f) / 5.2f, s = (float) Math.sqrt(Math.max(0, 1 - u * u)), dx = -Math.abs(cos(a) * s) * 0.6f - 0.25f, dy = u, dz = sin(a) * s, r = 1.75f * p * o;
            gem(m, dx * r, dy * r, dz * r, -dx * r * 0.85f, -dy * r * 0.85f, -dz * r * 0.85f, 0.23f * p, i, RUBY, left, false);
        }
        for (int i = 0; i < 6; i++) { float a = TAU * i / 6, r = 0.85f * p; tongue(m, cos(a) * r, sin(a) * r, 1.7f * p * span(t, i * 0.4f, 4 + i * 0.4f, dur - 8, dur), 0.3f * p, t, i, 0xFFC22408, 0xFFFFB030); }
        if (t < 10) m.wave(-0.1f, 0, 0, 1, 0, 0, 2.3f * p, t / 10, 0xFFFF7020);
        sparks(m, 0, 0, 0, 1.8f * p, e, 14, 3, 0xFFFF9030, 0xFFFFE090);
    }

    /** Fracture's hit: a pale plate of defence stands, white cracks run through it and it falls apart. */
    private void cracked(MagicMesh m, float t, float dur, float p) {
        float e = t / dur, broke = clamp((t - 6) / (dur - 6)), left = 1 - smooth((broke - 0.5f) / 0.5f), R = 1.45f * p * ease(t / 3);
        for (int i = 0; i < 6; i++) {                                                   // the plate in six slices
            float a = TAU * i / 6 + PI / 6, mid = a + PI / 6, out = 1.6f * p * ease(broke) * (0.7f + 0.6f * rnd(i, 3)), oy = sin(mid) * out - 1.8f * broke * broke * p, oz = cos(mid) * out, turn = broke * (rnd(i, 4) - 0.5f) * 3, x = (rnd(i, 5) - 0.6f) * broke * p;
            float cy = sin(mid) * R * 0.6f, cz = cos(mid) * R * 0.6f, ct = cos(turn), st = sin(turn), gap = broke > 0 ? 0.93f : 1;
            for (int n = 0; n < 4; n++) {                                               // centre, first corner, last corner, the middle of the rim
                int k = n == 2 ? 3 : n == 3 ? 2 : n;
                float u = k == 0 ? cos(mid) * R * 0.04f : k == 1 ? cos(a) * R * gap : k == 2 ? cos(mid) * R * 0.95f : cos(a + TAU / 6) * R * gap, v = k == 0 ? sin(mid) * R * 0.04f : k == 1 ? sin(a) * R * gap : k == 2 ? sin(mid) * R * 0.95f : sin(a + TAU / 6) * R * gap;
                int[] g = GEM[i % 2];
                m.node(x - (k == 0 ? 0.3f * p : 0), cy + (u - cz) * st + (v - cy) * ct + oy, cz + (u - cz) * ct - (v - cy) * st + oz, 0.4f, 0.4f, alpha(k == 0 ? g[2] : k == 2 ? g[0] : g[1], left));
            }
            m.net(MOON, false, 2);
        }
        hex(m, -0.05f, 0, 0, 1, 0, 0, R * (1.08f + 0.5f * ease(broke)), 0.2f * p * (1 - broke), PI / 6, STONE, 1 - broke);
        float cut = ease(t / 5), gone = 1 - smooth((e - 0.65f) / 0.35f);
        for (int k = -1; k <= 1; k += 2) {                                              // the two blades of the wedge, down through the ward
            float len = 5.2f * p * cut, hy = 2.6f * p, hz = k * 2.0f * p;
            gem(m, -0.6f - 0.15f * k, hy, hz, 0, -len * 0.79f, -k * len * 0.61f, 0.36f * p, k, k < 0 ? RUBY : SAPPH, gone, false);
        }
        if (t > 2) for (int i = 0; i < 7; i++) { float a = i * 0.9f + 0.4f, q = 2.4f * p * ease((t - 2) / 4); arc(m, -0.45f, 0, 0, -0.45f, sin(a) * q * (0.7f + 0.5f * rnd(i, 8)), cos(a) * q, 7, 0.5f * p, 0.16f * p, i * 5, 1, 1 - smooth((e - 0.45f) / 0.3f), GEM[0][0], GEM[i % 2][1], WHITE); }
        spray(m, -0.3f, 0, 0, 2.2f * p, broke, 12, 6, 0.14f * p, STONE);
        if (t < 6) m.light(-0.4f, 0, 0, 1.6f * p * (1 - t / 6), WHITE, 1 - t / 6);
    }

    // ------------------------------------------------------------------ on the ground
    /** Hard Blast: a ruby and sapphire mass punches up out of the ground, the middle one taller than a man, rings of it outward to the edge. */
    private void eruption(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 7) / 7), sink = smooth((t - dur + 9) / 9);
        if (t < 5) hex(m, 0, 0.05f, 0, 0, 1, 0, r * (1.1f - 0.9f * t / 5), 0.22f, t * 0.2f, RUBY, 1);
        float o = ease((t - 2) / 9);
        if (t > 2) { hex(m, 0, 0.06f, 0, 0, 1, 0, r * o, 0.55f * (1 - 0.7f * o), 0, RUBY, left); hex(m, 0, 0.09f, 0, 0, 1, 0, r * 0.62f * o, 0.25f * (1 - 0.7f * o), PI / 6, SAPPH, left); }
        float up = ease((t - 2) / 3.5f);
        gem(m, 0, -0.1f - 2.5f * sink, 0, 0, (0.2f + 0.82f * up) * r * up, 0, 0.14f * r * up, 0.3f, RUBY, left, true);
        for (int i = 0; i < 6; i++) {
            float a = TAU * i / 6 + 0.5f, g = ease((t - 3) / 4), h = (0.46f + 0.2f * rnd(i, 1)) * r * g, q = 0.16f * r;
            gem(m, cos(a) * q, -0.1f - 1.8f * sink, sin(a) * q, cos(a) * h * 0.42f, h, sin(a) * h * 0.42f, 0.085f * r * g, i, i % 2 == 0 ? SAPPH : RUBY, left, i % 2 == 1);
        }
        for (int i = 0, n = m.some(14, 8); i < n; i++) {
            float a = TAU * i / n, q = r * (0.72f + 0.2f * rnd(i, 7)), g = ease((t - 5 - rnd(i, 8) * 2) / 3), h = (0.24f + 0.16f * rnd(i, 9)) * r * g;
            gem(m, cos(a) * q, -0.05f - 1.2f * sink, sin(a) * q, cos(a) * h * 0.5f, h, sin(a) * h * 0.5f, 0.055f * r * g, i * 1.3f, i % 2, left, false);
        }
        float e = clamp((t - 4) / (dur - 4));
        for (int i = 0, n = m.some(18, 8); i < n && t > 4; i++) { float a = i * 2.4f, q = r * (0.2f + 0.8f * rnd(i, 11)) * ease(e), h = 4.8f * (0.4f + rnd(i, 12)) * e - 5.5f * e * e; chip(m, cos(a) * q, 0.4f + Math.max(-0.3f, h), sin(a) * q, 0.2f * (1 - 0.4f * e), i + t * 0.3f, i % 2, left); }
        if (t > 2 && t < 14) { m.wave(0, 0.3f, 0, 0, 1, 0, r * 1.1f, (t - 2) / 12, 0xFFFF6A80); m.light(0, 1.4f, 0, 2.6f * (1 - (t - 2) / 12), GEM[0][2], 1 - (t - 2) / 12); }
    }

    /** Gem Wall: five thick pillars of gem stand up across the look (the game's wall blocks stand with them), then break. */
    private void wall(MagicMesh m, float t, float dur) {
        float broke = clamp((t - dur + 9) / 9), left = 1 - smooth((broke - 0.4f) / 0.6f);
        for (int i = 0; i < 5; i++) {
            float z = (i - 2) * 0.86f, g = ease((t - Math.abs(i - 2) * 0.9f) / 4), h = (i == 2 ? 3.8f : i % 2 == 1 ? 3.0f : 3.45f) * g;
            gem(m, broke * 0.6f * (rnd(i, 2) - 0.5f), -0.2f - 2.6f * broke * broke, z + (z * 0.4f) * broke, broke * (rnd(i, 3) - 0.5f), h, broke * (i - 2) * 0.5f, 0.5f * g, PI / 6 + i * 0.12f, i % 2 == 0 ? RUBY : SAPPH, left, false);
        }
        for (int i = 0; i < 6; i++) {                                                  // the low crystals at its foot, on both faces
            float z = (i - 2.5f) * 0.8f, g = ease((t - 3 - rnd(i, 4) * 3) / 4), side = i % 2 == 0 ? -1 : 1, h = (0.9f + 0.6f * rnd(i, 5)) * g;
            gem(m, side * 0.45f, -0.1f - broke, z, side * h * 0.55f, h, (rnd(i, 6) - 0.5f) * h * 0.6f, 0.22f * g, i, i % 2 == 0 ? SAPPH : RUBY, left, false);
        }
        if (t < 12) { spray(m, 0, 0.3f, 0, 2.4f, t / 12, 14, 2, 0.17f, -1); }
        float walk = frac(t / 26) * 6 - 3; glint(m, -0.6f, 1.8f + 0.8f * sin(t * 0.13f), walk, 0.45f * (1 - broke), t * 0.2f, SAPPH, left);
        if (broke > 0) spray(m, 0, 1.6f, 0, 2.6f, broke, 18, 8, 0.2f, -1);
    }

    /** One gem scale of the skin: a raised hexagon at the angle a, facing out. */
    private static void scale(MagicMesh m, float a, float r, float y, float s, int c, float left) {
        if (left < 0.03f || s < 0.02f) return;
        float nx = cos(a), nz = sin(a), x = nx * r, z = nz * r, ax = -nz, az = nx;
        if (nx * (m.eye(0) - x) + nz * (m.eye(2) - z) < 0) { c = c == RUBY ? RUBY : SAPPH; left *= 0.9f; }
        for (int h = 0; h < 2; h++) {                                                  // two halves of the hexagon, each with a lifted middle
            float way = h == 0 ? 1 : -1;
            m.node(x + nx * 0.09f * s * 3, y, z + nz * 0.09f * s * 3, 0.4f, 0.4f, alpha(GEM[c][h == 0 ? 3 : 2], left)); m.node(x + ax * s * way, y, z + az * s * way, 0.4f, 0.4f, alpha(GEM[c][2], left));
            m.node(x + nx * 0.09f * s * 3, y, z + nz * 0.09f * s * 3, 0.4f, 0.4f, alpha(GEM[c][h == 0 ? 2 : 1], left)); m.node(x + ax * s * 0.5f * way, y + 0.9f * s * way, z + az * s * 0.5f * way, 0.4f, 0.4f, alpha(GEM[c][1], left));
            m.node(x + nx * 0.09f * s * 3, y, z + nz * 0.09f * s * 3, 0.4f, 0.4f, alpha(GEM[c][1], left)); m.node(x - ax * s * 0.5f * way, y + 0.9f * s * way, z - az * s * 0.5f * way, 0.4f, 0.4f, alpha(GEM[c][1], left));
            m.node(x + nx * 0.09f * s * 3, y, z + nz * 0.09f * s * 3, 0.4f, 0.4f, alpha(GEM[c][0], left)); m.node(x - ax * s * way, y, z - az * s * way, 0.4f, 0.4f, alpha(GEM[c][1], left));
            m.net(MOON, false, 2);
        }
        for (int i = 0; i <= 6; i++) { float q = TAU * i / 6, u = cos(q) * s, v = sin(q) * s * 1.04f; m.point(x + ax * u, y + v, z + az * u, s * 0.08f, alpha(GEM[c][3], left)); }
        m.ribbon(RIBBON, true, 0, 0.5f);
    }

    /** Gem Armour: gem scales fly in and close round chest, hips and shins; they stay, turning slowly. Nothing above the chin. */
    private void skin(MagicMesh m, float t, float dur) {
        float left = 1 - smooth((t - dur + 10) / 10), settle = smooth((t - 16) / 20);
        for (int row = 0; row < 3; row++) {
            int n = m.some(row == 2 ? 4 : 6, 3);
            for (int i = 0; i < n; i++) {
                float g = ease((t - row * 2 - i * 0.5f) / 10), a = TAU * i / n + row * 0.5f + t * (row == 1 ? -0.025f : 0.025f) + (1 - g) * 2.4f, r = mix(3.0f, row == 2 ? 0.55f : row == 1 ? 0.6f : 0.72f, g), y = mix(2.4f - row, row == 0 ? 0.42f : row == 1 ? 0.86f : 1.3f, g);
                scale(m, a, r, y, mix(0.38f, row == 2 ? 0.25f : 0.23f, settle) * ease(t / 4), (i + row) % 2, left);
            }
        }
        float grow = ease((t - 10) / 8), side = t * 0.025f;
        for (int i = 0; i < 2 && grow > 0.03f; i++) {                                   // a cluster of gem standing off each shoulder
            float a = side + PI * i, c = cos(a), q = sin(a), x = c * 0.62f, z = q * 0.62f, see = left * clear(m, c * 1.5f, q * 1.5f);
            gem(m, x, 1.2f, z, c * 0.62f * grow, 0.62f * grow, q * 0.62f * grow, 0.2f * grow, i, i, left, false);
            for (int k = -1; k <= 1; k += 2) gem(m, x, 1.18f, z, (c - k * q * 0.7f) * 0.48f * grow, 0.24f * grow, (q + k * c * 0.7f) * 0.48f * grow, 0.13f * grow, k, 1 - i, left, false);
            m.halo(x + c * 0.5f, 1.6f, z + q * 0.5f, 0.12f, 0.55f * grow, alpha(GEM[i][2], 0.35f * see));
        }
        for (int i = 0; i < 6; i++) {                                                  // six stones that circle and catch the light
            float a = TAU * i / 6 - t * 0.06f, c = cos(a), q = sin(a), g = ease((t - 14 - i) / 8), y = 0.75f + 0.35f * sin(t * 0.11f + i * 2.1f), see = left * clear(m, c * 1.6f, q * 1.6f);
            if (g <= 0.03f) continue;
            gem(m, c * 1.35f, y, q * 1.35f, 0, 0.34f * g, 0, 0.14f * g, a, i % 2, left, false); gem(m, c * 1.35f, y, q * 1.35f, 0, -0.34f * g, 0, 0.14f * g, a, i % 2, left, false);
            glint(m, c * 1.35f, y + 0.3f, q * 1.35f, 0.28f * sin(PI * frac(t * 0.04f + i / 6f)), t * 0.1f, i % 2, see);
        }
        if (t < 22) { for (int i = 0; i < 8; i++) { float a = i * TAU / 8 + 0.2f, q = mix(3.2f, 0.7f, ease(t / 14)); if (t < 14) gem(m, cos(a) * q, 0.3f + 0.2f * (i % 4), sin(a) * q, cos(a) * 0.55f, 0.1f, sin(a) * 0.55f, 0.11f, i, i % 2, 1, false); } }
        hex(m, 0, 0.04f, 0, 0, 1, 0, 1.55f, 0.16f, t * 0.02f, SAPPH, left * settle); hex(m, 0, 0.05f, 0, 0, 1, 0, 1.1f, 0.09f, -t * 0.02f, RUBY, left * settle);
    }

    /** Corundum Bastion: a six-cornered fort of gem stands up, towers at the corners and ramparts between, the floor inlaid; it crumbles away at its end. */
    private void bastion(MagicMesh m, float t, float dur, float r) {
        float end = smooth((t - dur + 18) / 18), s = r / 80;
        PaintFigure.rest();
        hex(m, 0, 0.05f, 0, 0, 1, 0, r * ease(t / 7), 0.3f, 0, RUBY, 1 - end);
        hex(m, 0, 0.07f, 0, 0, 1, 0, r * 0.62f * ease((t - 3) / 7), 0.16f, PI / 6, SAPPH, 1 - end);
        for (int i = 0; i < 6; i++) {
            float a = TAU * i / 6, c = cos(a), q = sin(a), g = ease((t - i * 0.8f) / 9), am = a + TAU / 12, gm = ease((t - 6 - i * 0.6f) / 8), in = r * 0.866f;
            TOWER.draw(m, c * r, -3.6f * (1 - g) * r / 5 - 3.8f * end * r / 5, q * r, s, (float) Math.atan2(c, q), 0, 0, 99, 0.05f, 0xFFFFFFFF);
            RAMPART.draw(m, cos(am) * in, -1.6f * (1 - gm) - 1.8f * end * r / 5, sin(am) * in, s, (float) Math.atan2(-cos(am), -sin(am)), 0, 0, 99, 0.05f, 0xFFFFFFFF);
            m.point(0, 0.08f, 0, 0.02f, 0); m.point(c * r * 0.9f, 0.08f, q * r * 0.9f, 0.13f, alpha(GEM[i % 2][2], (1 - end) * smooth(t / 8))); m.ribbon(RIBBON, false, 3, -t * 0.03f);
            if (g > 0.95f) glint(m, c * r, 3.5f * r / 5, q * r, 0.55f * Math.max(0, sin(t * 0.16f + i * 2)), t * 0.05f, i % 2, 1 - end);
            if (t < 16 && i % 2 == 0) spray(m, c * r, 0.2f, q * r, 1.6f, t / 16, 3, i, 0.2f, i % 2);
            if (end > 0) spray(m, c * r, 1.8f, q * r, 2.2f, clamp((t - dur + 18) / 18), 3, 20 + i, 0.3f, i % 2);
        }
        for (int i = 0, n = m.some(6, 3); i < n; i++) { float f = frac(t * 0.02f + rnd(i, 3)), a = i * 2.4f, q = r * (0.2f + 0.65f * rnd(i, 4)); chip(m, cos(a) * q, 0.1f + 1.8f * f, sin(a) * q, 0.11f * sin(PI * f) * (1 - end), i + t * 0.1f, i % 2, 1); }
    }

    /** The bastion's beat: a six-cornered shock runs from the middle to the towers and gem teeth jump up in its path. */
    private void keep(MagicMesh m, float t, float dur, float r) {
        float e = t / dur, o = ease(e * 1.3f);
        hex(m, 0, 0.12f, 0, 0, 1, 0, r * o, 0.6f * (1 - e), 0, SAPPH, 1 - e * e);
        for (int i = 0, n = m.some(12, 6); i < n; i++) {
            float a = TAU * i / n + 0.26f, q = r * 0.62f, g = span(t, 2, 5, 9, dur), h = (0.9f + 0.6f * (i % 2)) * g;
            gem(m, cos(a) * q, -0.05f, sin(a) * q, cos(a) * h * 0.35f, h, sin(a) * h * 0.35f, 0.2f * g, i, i % 2, 1, false);
        }
        gem(m, 0, 3.2f - 0.3f * e, 0, 0, 0.9f * (1 - e), 0, 0.4f * (1 - e), t * 0.2f, RUBY, 1, false); gem(m, 0, 3.2f - 0.3f * e, 0, 0, -0.9f * (1 - e), 0, 0.4f * (1 - e), t * 0.2f, RUBY, 1, false);
        m.light(0, 3.2f, 0, 1.6f * (1 - e), GEM[0][2], 1 - e);
    }

    /** Ideal Closer: the giant body of raw corundum round its user, gems set in it, fists that punch by turns; +x is where he looked. */
    private void closer(MagicMesh m, float t, float dur) {
        float end = clamp((t - dur + 16) / 16), beat = frac(t / 20), punch = t > 24 ? smooth(beat / 0.18f) * (1 - smooth((beat - 0.3f) / 0.4f)) : 0, breathe = 0.05f * sin(t * 0.1f);
        boolean right = ((int) (t / 20)) % 2 == 0;
        int tone = alpha(WHITE, 1 - smooth(end * 1.2f - 0.2f));
        for (int j = 1; j <= 7; j++) {                                                  // one limb after another flies in and locks
            int top = j == 3 ? 2 : j == 5 ? 4 : j;                                      // an arm goes where its shoulder goes
            float g = ease((t - (top == 1 ? 12 : top >= 6 ? 0 : 5)) / 10), side = top == 2 || top == 6 ? -1 : top == 1 ? 0 : 1;
            float ox = (top == 1 ? 0 : -1.2f) * (1 - g), oy = (top == 1 ? 3.0f : top >= 6 ? -1.4f : 0.9f) * (1 - g) + (top >= 6 ? 0 : breathe) - end * end * (top == 1 ? 2.2f : 1.0f), oz = side * (2.6f * (1 - g) + 0.6f * ease(end));
            boolean arm = j == 3 || j == 5, mine = j == 3 ? right : !right;
            float hit = arm && mine ? punch : 0;
            if (t < (top == 1 ? 12 : top >= 6 ? 0 : 5)) continue;
            PaintFigure.rest(); PaintFigure.bend(j, 0, PI / 2, 0);                       // the front of the model is +z, ours is +x
            CLOSER_F.part(m, j, ox + 1.1f * hit, oy + 0.45f * hit, oz, 1f / 16);
        }
        if (tone != WHITE && end > 0) for (int i = 0; i < 4; i++) spray(m, (i - 1.5f) * 0.3f, 1.6f, i < 2 ? -1.4f : 1.4f, 2.2f, end, 8, 30 + i, 0.22f, i % 3);
        hex(m, 0, 0.05f, 0, 0, 1, 0, 2.3f, 0.12f, t * 0.015f, STONE, smooth(t / 10) * (1 - end));
        if (punch > 0.05f) { float z = right ? -1.65f : 1.65f; m.point(0.2f, 1.0f, z, 0.02f, 0); m.point(2.4f * punch, 1.1f, z, 0.35f * punch, alpha(GEM[right ? 0 : 1][2], 0.8f)); m.ribbon(RIBBON, false, 1, -t * 0.2f); }
        for (int i = 0, n = m.some(6, 3); i < n; i++) { float f = frac(t * 0.025f + i / 6f), a = i * 2.4f; glint(m, cos(a) * 1.5f, 0.4f + 2.6f * f, sin(a) * 1.7f, 0.3f * sin(PI * f) * (1 - end), t * 0.1f, i % 2, smooth(t / 20)); }
    }

    /** The Closer's closing: gems rush in from all round, the floor seals with hexagons. */
    private void closing(MagicMesh m, float t, float dur) {
        float e = t / dur;
        for (int i = 0, n = m.some(18, 9); i < n; i++) {
            float g = ease((t - rnd(i, 1) * 8) / 14), a = i * 2.4f, q = mix(5.0f, 1.2f, g), y = mix(rnd(i, 2) * 0.6f - 0.4f, 0.4f + 2.8f * rnd(i, 3), g), sz = (1 - smooth((g - 0.75f) / 0.25f)) * clear(m, cos(a) * q, sin(a) * q);
            if (sz > 0.03f && t > rnd(i, 1) * 8) gem(m, cos(a) * q, y, sin(a) * q, -cos(a) * 0.85f * sz, 0.2f * sz, -sin(a) * 0.85f * sz, 0.19f * sz, i, i % 3, 1, false);
        }
        hex(m, 0, 0.1f, 0, 0, 1, 0, mix(4.5f, 1.4f, ease(t / 14)), 0.25f * (1 - e), t * 0.08f, RUBY, 1 - e);
        hex(m, 0, 0.12f, 0, 0, 1, 0, mix(0.8f, 4.0f, ease((t - 14) / 16)), 0.3f * (1 - e), -t * 0.05f, SAPPH, (t > 14 ? 1 : 0) * (1 - e));
        if (t > 13 && t < 26) { float k = (t - 13) / 13; m.wave(0, 0.4f, 0, 0, 1, 0, 4.2f, k, 0xFFD8DCFF); spray(m, 0, 2.2f, 0, 2.8f, k, 14, 12, 0.18f, -1); }
    }

    /** A blow of the armour that lands: two great fists of gem drive out past the armour's reach and the floor shocks. */
    private void limbs(MagicMesh m, float t, float dur) {
        float e = t / dur, o = ease(t / 6), left = 1 - smooth((e - 0.6f) / 0.4f);
        for (int s = -1; s <= 1; s += 2) {
            float a = s * 0.75f, c = cos(a), q = sin(a), x = c * (1.6f + 2.0f * o), z = q * (1.6f + 2.0f * o);
            gem(m, x - c * 1.6f * o, 1.1f, z - q * 1.6f * o, c * 1.6f * o, 0, q * 1.6f * o, 0.62f, s, s < 0 ? RUBY : SAPPH, left, true);
            for (int k = -1; k <= 1; k++) gem(m, x - q * k * 0.38f, 1.45f, z + c * k * 0.38f, c * 0.55f, 0, q * 0.55f, 0.18f, k, STONE, left, true);
            m.wave(x + c * 0.5f, 1.1f, z + q * 0.5f, c, 0, q, 1.5f, e, GEM[s < 0 ? 0 : 1][2]);
        }
        m.wave(0, 0.15f, 0, 0, 1, 0, 3.6f, e, 0xFFD8DCFF);
    }

    /** Star Corundum: the star stone rises over the party, six rays of its star run down to the ground round them, light drips on all inside. */
    private void star(MagicMesh m, float t, float dur, float r) {
        float up = ease(t / 14), left = 1 - smooth((t - dur + 10) / 10), y = 0.6f + 3.2f * up, s = 1.05f * up * (1 + 0.06f * sin(t * 0.25f)), spin = t * 0.035f;
        gem(m, 0, y - 0.18f, 0, 0, s * 1.15f, 0, s, spin, SAPPH, left, false); gem(m, 0, y - 0.18f, 0, 0, -s * 0.95f, 0, s, spin, SAPPH, left, false);
        float fx = m.eye(0), fy = m.eye(1) - y, fz = m.eye(2), l = Math.max(0.1f, len(fx, fy, fz)); fx /= l; fy /= l; fz /= l; axes(fx, fy, fz);
        float ax = F[3], ay = F[4], az = F[5], bx = F[6], by = F[7], bz = F[8];
        for (int i = 0; i < 6; i++) {                                                  // the star that lives in the stone
            float a = TAU * i / 6 + 0.26f, u = cos(a), v = sin(a), q = 2.4f * up * (1 + 0.18f * sin(t * 0.4f + i * 2)), px = fx * 1.2f * s, py = y + fy * 1.2f * s, pz = fz * 1.2f * s;
            m.point(px, py, pz, 0.22f * up, alpha(WHITE, left)); m.point(px + (ax * u + bx * v) * q, py + (ay * u + by * v) * q, pz + (az * u + bz * v) * q, 0.01f, alpha(GEM[1][2], 0)); m.ribbon(RIBBON, true, 0, 0.5f);
        }
        m.halo(0, y, 0, 1.2f, 2.4f * up, alpha(0xFF3A7CFF, 0.45f * left));
        float o = ease((t - 6) / 16), wide = r * (0.6f + 0.4f * o);
        if (t > 9) {
            for (int k = 0; k < 2; k++) {
                for (int i = 0; i <= 3; i++) { float a = TAU * i / 3 + k * PI / 3; m.point(cos(a) * wide, 0.1f + 0.02f * k, sin(a) * wide, 0.2f, alpha(k == 0 ? GEM[1][2] : GEM[1][3], left)); }
                m.ribbon(RIBBON, false, 6, -t * 0.02f);
            }
            for (int i = 0; i < 6; i++) {
                float a = TAU * i / 6, x = cos(a) * wide, z = sin(a) * wide;
                m.point(0, y - s * 0.6f, 0, 0.05f, alpha(WHITE, 0.9f * left)); m.point(x * 0.55f, y * 0.7f, z * 0.55f, 0.14f, alpha(GEM[1][2], 0.85f * left)); m.point(x, 0.1f, z, 0.24f, alpha(GEM[1][3], 0.7f * left)); m.ribbon(RIBBON, false, 1.5f, -t * 0.06f);
                float g = ease((t - 16 - i) / 8), h = 1.2f * g;
                gem(m, x, -0.05f, z, 0, h, 0, 0.26f * g, i, i % 2 == 0 ? SAPPH : RUBY, left, false);
                glint(m, x, h + 0.3f, z, 0.5f * g * (0.6f + 0.4f * sin(t * 0.3f + i)), t * 0.1f, SAPPH, left);
            }
        }
        for (int i = 0, n = m.some(26, 10); i < n; i++) {
            float f = frac(t * 0.022f + rnd(i, 3)), a = i * 2.4f, q = r * (float) Math.sqrt(rnd(i, 4)) * o, sz = 0.19f * sin(PI * f) * left;
            if (t > 8) { m.streak(SPARK, true, cos(a) * q, 0.2f + 2.6f * f, sin(a) * q, 0, 0.5f, 0, sz * 0.5f, alpha(GEM[i % 3 == 0 ? 0 : 1][2], 0), alpha(GEM[i % 3 == 0 ? 0 : 1][3], left)); glint(m, cos(a) * q, 0.7f + 2.6f * f, sin(a) * q, sz, i, i % 3 == 0 ? RUBY : SAPPH, 1); }
        }
        if (t > 10 && t < 30) m.wave(0, 0.5f, 0, 0, 1, 0, r, (t - 10) / 20, 0xFF9CC8FF);
    }

    /** Ruby Flare: a great ruby flashes over his head, gem points and fire burst up all round him out to the edge of the burn. */
    private void flare(MagicMesh m, float t, float dur, float r) {
        float e = t / dur, left = 1 - smooth((e - 0.65f) / 0.35f), o = ease(t / 6), y = 3.0f, s = 0.6f * ease(t / 3) * (1 - 0.6f * smooth((t - 9) / 12));
        gem(m, 0, y, 0, 0, s * 1.2f, 0, s, t * 0.16f, RUBY, left, false); gem(m, 0, y, 0, 0, -s * 1.2f, 0, s, t * 0.16f, RUBY, left, false);
        for (int i = 0; i < 8; i++) {
            float a = TAU * i / 8 + t * 0.03f, q = (1.2f + 2.2f * ease(t / 7)) * (i % 2 == 0 ? 1 : 0.7f);
            m.point(0, y, 0, 0.2f * (1 - e), alpha(GEM[0][3], 1 - e)); m.point(cos(a) * q, y - 0.3f * q, sin(a) * q, 0.01f, alpha(GEM[0][2], 0)); m.ribbon(RIBBON, true, 0, 0.5f);
        }
        m.light(0, y, 0, 2.2f * (1 - e), 0xFFFF2040, 1 - e);
        for (int i = 0, n = m.some(12, 6); i < n; i++) {
            float a = TAU * i / n, q = r * 0.72f * (0.5f + 0.5f * o), g = ease((t - 2 - i % 3) / 3) * clear(m, cos(a) * q, sin(a) * q), h = (0.9f + 0.5f * (i % 2)) * g * (1 - smooth((e - 0.7f) / 0.3f));
            gem(m, cos(a) * q, -0.05f, sin(a) * q, cos(a) * h * 0.65f, h, sin(a) * h * 0.65f, 0.2f * g, i, RUBY, left, false);
        }
        for (int i = 0, n = m.some(18, 9); i < n; i++) { float a = TAU * i / n + 0.17f, q = r * ease(t / 8) * (0.94f + 0.1f * rnd(i, 2)); tongue(m, cos(a) * q, sin(a) * q, (1.1f + 0.8f * rnd(i, 3)) * span(t, 1, 5, dur - 10, dur) * clear(m, cos(a) * q, sin(a) * q), 0.4f, t, i, 0xFFC01018, 0xFFFF8A30); }
        spray(m, 0, y, 0, 2.6f, clamp((t - 8) / (dur - 8)), 16, 7, 0.17f, RUBY);
        if (t < 12) m.wave(0, 0.35f, 0, 0, 1, 0, r, t / 12, 0xFFFF5040);
    }

    /** Sapphire Salve: a calm sapphire wakes beside him where the grimoire is, slow blue rings go out over the ground and drops of light rise. */
    private void salve(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 10) / 10), g = ease(t / 6), y = 1.15f + 0.08f * sin(t * 0.2f), spin = t * 0.06f;
        gem(m, 0, y, 1.15f, 0, 0.8f * g, 0, 0.42f * g, spin, SAPPH, left, false); gem(m, 0, y, 1.15f, 0, -0.8f * g, 0, 0.42f * g, spin, SAPPH, left, false);
        for (int i = 0; i < 3; i++) { float a = spin * 2 + TAU * i / 3; chip(m, cos(a) * 0.85f, y + 0.2f * sin(a * 2), 1.15f + sin(a) * 0.85f, 0.2f * g, a, SAPPH, left); }
        float bloom = ease((t - 2) / 9), R = Math.min(3.0f, r * 0.45f);
        hex(m, 0, 0.05f, 0, 0, 1, 0, R * 1.25f * bloom, 0.13f, spin, SAPPH, left);
        for (int k = 0; k < 2; k++) { for (int i = 0; i <= 3; i++) { float a = spin + TAU * i / 3 + k * PI / 3; m.point(cos(a) * R * 1.15f * bloom, 0.09f, sin(a) * R * 1.15f * bloom, 0.09f, alpha(0xFFBFE0FF, left)); } m.ribbon(RIBBON, false, 0, 0.5f); }
        for (int i = 0, n = m.some(12, 6); i < n && bloom > 0.03f; i++) {
            float a = TAU * i / n + 0.26f, c = cos(a), q = sin(a), h = (i % 2 == 0 ? 1.15f : 0.75f) * bloom, lean = 0.35f + 0.55f * bloom, see = left * clear(m, c * R, q * R);
            gem(m, c * R * 0.62f, 0, q * R * 0.62f, c * h * lean, h * (1.25f - lean * 0.6f), q * h * lean, 0.18f * bloom * (0.5f + 0.5f * see), i, SAPPH, left, false);
        }
        m.halo(0, y, 1.15f, 0.5f, 1.4f * g, alpha(0xFF50A0FF, 0.55f * left));
        for (int k = 0; k < 3; k++) {
            float f = (t - k * 8) / 24;
            if (f <= 0 || f >= 1) continue;
            float q = r * ease(f) * 0.98f + 0.2f, hi = 1.1f * (1 - f) * left;
            m.ring(0, q * 0.86f, alpha(0xFF2A70E0, 0)); m.ring(0, q * 0.95f, alpha(0xFF3C88F0, (1 - smooth((f - 0.6f) / 0.4f)) * left)); m.ring(0, q, alpha(0xFFC4E4FF, 0));
            m.turned(SOFT, false, 0, 0.09f, 0, 0, 1, 0, 30, 0, 0, 0.5f, 0.5f, 0, EVEN);
            m.ring(0, q * 0.97f, alpha(0xFF2A70E0, 0.75f * (1 - f) * left)); m.ring(hi * 0.5f, q, alpha(0xFF6AB4FF, 0.5f * (1 - f) * left)); m.ring(hi, q * 1.01f, alpha(0xFF6AB4FF, 0));
            m.turned(SOFT, false, 0, 0.05f, 0, 0, 1, 0, 24, 0, 0, 0.5f, 0.5f, 0, EVEN);
        }
        for (int i = 0, n = m.some(16, 8); i < n; i++) {
            float a = i * 2.4f, q = 1.4f + (r - 1.4f) * ((i + 0.5f) / n), born = 3 + q * 2.0f, f = (t - born) / 22, s = 0.42f * sin(PI * clamp(f)) * left * clear(m, cos(a) * q, sin(a) * q);
            if (f <= 0 || f >= 1) continue;
            float x = cos(a) * q, z = sin(a) * q, h = 0.3f + 1.9f * f;
            gem(m, x, h, z, 0, s * 2.1f, 0, s, spin + i, SAPPH, 1, false); gem(m, x, h, z, 0, -s * 0.9f, 0, s, spin + i, SAPPH, 1, false);
            m.streak(SOFT, true, x, 0.05f, z, 0, h - 0.1f, 0, s * 1.3f, alpha(0xFF2A70E0, 0), alpha(0xFF80C0FF, 0.6f * left));
        }
        for (int i = 0; i < 5; i++) { float f = frac(t * 0.03f + i * 0.2f), a = i * 1.9f + t * 0.05f; glint(m, cos(a) * 0.7f, 0.2f + 2.0f * f, sin(a) * 0.7f, 0.22f * sin(PI * f), t * 0.08f, SAPPH, left); }
    }

    // ------------------------------------------------------------------ the Ideal Closer's gauntlet (the gauntlet itself is a prop of the game)
    /** Gem chips spiral together at his right hand, where the gauntlet forms. */
    private void gather(MagicMesh m, float t, float dur) {
        float e = t / dur, z = 1.9f;
        for (int i = 0, n = m.some(14, 7); i < n; i++) {
            float g = ease((t - i * 0.5f) / 12), a = i * 2.4f + t * 0.2f, q = mix(2.2f, 0.25f, g), s = 0.26f * (1 - smooth((e - 0.6f) / 0.4f)) * ease(t / 3);
            chip(m, sin(a) * q * 0.5f, cos(a) * q, z + sin(a * 1.3f) * q * 0.6f, s, a, i % 2, 1);
        }
        for (int k = 0; k < 2; k++) {                                                 // two threads of red and blue that wind in
            for (int i = 0; i <= 12; i++) { float f = i / 12f, a = t * 0.35f + k * PI + f * 4.0f, q = 1.5f * f * (1 - 0.7f * e); m.point(0.1f, cos(a) * q, z + sin(a) * q, 0.12f * (1 - f) + 0.02f, alpha(GEM[k][2], (1 - f) * (1 - e))); }
            m.ribbon(RIBBON, false, 1, -t * 0.1f);
        }
        m.light(0, 0, z, 1.0f * (1 - e), GEM[0][2], 1 - e);
    }

    /** Where the blow will fall: a turning six-cornered sight that closes in. */
    private void reticle(MagicMesh m, float t) {
        float g = ease(t / 22);
        for (int i = 0; i < 4; i++) {                                                 // four corner brackets close on the spot
            float a = TAU * i / 4 + PI / 4 + (1 - g) * 1.6f, q = mix(3.6f, 1.7f, g), x = cos(a) * q, z = sin(a) * q, a0 = a + PI * 0.75f, a1 = a - PI * 0.75f;
            m.point(x + cos(a0) * 0.8f, -0.9f, z + sin(a0) * 0.8f, 0.14f, alpha(GEM[i % 2][1], ease(t / 3))); m.point(x, -0.9f, z, 0.22f, alpha(GEM[i % 2][2], ease(t / 3))); m.point(x + cos(a1) * 0.8f, -0.9f, z + sin(a1) * 0.8f, 0.14f, alpha(GEM[i % 2][1], ease(t / 3)));
            m.ribbon(RIBBON, false, 0, 0.5f);
        }
        for (int i = 0; i < 3; i++) { float a = TAU * i / 3 + t * 0.12f, q = mix(2.8f, 1.4f, g); gem(m, cos(a) * q, 1.6f, sin(a) * q, -cos(a) * 0.6f, -1.1f, -sin(a) * 0.6f, 0.3f, i, i % 2, ease(t / 4), false); }
    }

    /** The punch lands: four great knuckles of gem drive through, a six-sided shock stands across the blow, the floor cracks. */
    private void knuckles(MagicMesh m, float t, float dur, float p) {
        float e = t / dur, o = ease(t / 4), left = 1 - smooth((e - 0.6f) / 0.4f), x = -1.6f + 2.0f * o;
        for (int i = 0; i < 4; i++) {
            float z = (i - 1.5f) * 0.66f * p, y = (i == 1 || i == 2 ? 0.3f : 0.05f) * p;
            gem(m, x - 1.0f * p, y, z, 1.45f * p, 0, z * 0.12f, 0.33f * p, PI / 6, i % 2 == 0 ? RUBY : SAPPH, left, true);
            gem(m, x - 1.0f * p, y, z, -0.8f * p * (1 - e), 0, z * 0.12f, 0.28f * p, PI / 6, STONE, left, false);
        }
        if (t < 11) { m.wave(0.55f, 0.1f, 0, 1, 0, 0, 2.0f * p, t / 11, 0xFFFF6070); if (t > 2) m.wave(0.75f, 0.1f, 0, 1, 0, 0, 1.3f * p, (t - 2) / 9, 0xFF80B8FF); }
        for (int i = 0; i < 6; i++) { float a = TAU * i / 6 + 0.4f, q = 2.6f * ease(t / 7) * p; arc(m, 0, -0.9f, 0, cos(a) * q, -0.9f, sin(a) * q, 6, 0.6f, 0.06f, i * 7, 1, left, GEM[0][0], GEM[1][2], WHITE); }
        spray(m, 0.6f, 0.1f, 0, 2.6f * p, e, 20, 15, 0.19f * p, -1);
        if (t < 8) m.light(0.4f, 0.2f, 0, 2.2f * p * (1 - t / 8), 0xFFFFC0D0, 1 - t / 8);
    }

    /** The hammer-fist's ground burst: the floor splits into slabs of gem that tip up outward in a ring. */
    private void shatterGround(MagicMesh m, float t, float dur, float r) {
        float e = t / dur, o = ease(t / 6), left = 1 - smooth((e - 0.6f) / 0.4f);
        for (int i = 0, n = m.some(9, 6); i < n; i++) {
            float a = TAU * i / n + 0.2f, c = cos(a), q = sin(a), in = r * 0.3f * o, out = r * o, lift = 1.0f * o * (1 - 0.5f * e);
            gem(m, c * in, -0.15f, q * in, c * (out - in), lift, q * (out - in), 0.34f * (1 - 0.4f * e), i, i % 2, left, false);
            arc(m, 0, 0.08f, 0, cos(a + 0.35f) * out * 1.1f, 0.08f, sin(a + 0.35f) * out * 1.1f, 6, 0.6f, 0.04f, i * 3, 1, left, GEM[0][0], GEM[1][2], WHITE);
        }
        if (t < 14) m.wave(0, 0.2f, 0, 0, 1, 0, r, t / 14, 0xFF80B8FF);
        spray(m, 0, 0.6f, 0, r * 1.1f, e, 14, 17, 0.26f, -1);
    }
}
