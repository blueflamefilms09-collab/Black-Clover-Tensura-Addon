package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSoft.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Stone Magic: hewn and carved stone. Cut bricks, chiselled reliefs, moss in the joints, pale blue runes, granite lances, statues. */
final class StoneSpells extends MagicArt {
    private static final String[] PAGES = {"attribute_bolt", "attribute_cut", "attribute_field", "attribute_domain", "attribute_guard", "stone_sentinel", "stone_wall",
        "pebble_shot", "stone_fist", "stone_skin", "granite_lance", "pillar_burst", "boulder_drop", "quarry_collapse", "colossus_stampede", "ultimate_stone"};
    private static final int KIT = picture("magic_kit_stone_magic");
    private static final PaintFigure BRICK = fig("brick"), MOSSB = fig("mossblock"), CARVED = fig("carved"), RUNEB = fig("runeblock"), CHIP = fig("chip"), PEBBLE = fig("pebble"), PANEL = fig("panel"),
        BOLT = fig("bolt"), SLAB = fig("slab"), FLAG = fig("flag"), FIST = fig("fist"), TABLET = fig("tablet"), CHEST = fig("chest"), PAULDRON = fig("pauldron"), TASSET = fig("tasset"),
        MERLON = fig("merlon"), SKIN = fig("skin"), SHIELD = fig("shield"), HAMMER = fig("hammer"), BUTTRESS = fig("buttress"), LANCE = fig("lance"), PILLAR = fig("pillar"), BOULDER = fig("boulder"),
        STEP = fig("step"), COLOSSUS = fig("colossus");
    private static PaintFigure fig(String name) { return new PaintFigure("stone_" + name, KIT); }

    private static final int WHITE = 0xFFFFFFFF, INK = 0xFF2E3038, DEEPS = 0xFF5B5D66, GREY = 0xFF8F9299, PALE = 0xFFD6DAE0, RUNE = 0xFF8FE4FF, RUNED = 0xFF2E7FA8,
        DUSTD = 0xFF6C6E76, DUSTL = 0xFFC6C8CE, GRAN = 0xFFB49288;

    @Override String[] pages() { return PAGES; }
    @Override boolean turns(int spell) { return spell == 4 || spell == 9; }
    @Override float blow(int spell, float dur) { return spell == 15 && dur > 190 ? 170 : -1; }
    static float dark(float t, float hit, float most) { float e = t - hit; return e < 0 || e > 8 ? 0 : most * smooth(e / 1.2f) * (1 - smooth((e - 2.5f) / 5.5f)); }

    // ------------------------------------------------------------------ parts
    /** A figure with its foot (the loose blocks: their middle) at x y z; {@code s} blocks for 16 pixels; {@code left} below 1 crumbles it pixel by pixel. */
    private static void put(MagicMesh m, PaintFigure f, float x, float y, float z, float s, float yaw, float tip, float left) {
        if (s < 0.03f || left < 0.03f) return;
        PaintFigure.rest(); f.draw(m, x, y, z, s / 16, yaw, tip, -99, 99, 0.1f, alpha(WHITE, left));
    }

    /** A loose block that tumbles about its middle. */
    private static void toss(MagicMesh m, PaintFigure f, float x, float y, float z, float s, float rx, float ry, float rz, float left) {
        if (s < 0.03f || left < 0.03f) return;
        PaintFigure.rest(); PaintFigure.bend(0, rx, ry, rz); f.draw(m, x, y, z, s / 16, 0, 0, -99, 99, 0.1f, alpha(WHITE, left));
    }

    /** A standing figure that pushes up out of the ground: {@code up} 0..1 how much of its {@code high} pixels is out; {@code roll} leans it sideways. */
    private static void rise(MagicMesh m, PaintFigure f, float x, float ground, float z, float s, float yaw, float tip, float roll, float up, float high, float left) {
        if (up < 0.02f || s < 0.03f || left < 0.03f) return;
        float sunk = (1 - up) * high * s / 16;
        PaintFigure.rest(); PaintFigure.bend(0, 0, 0, roll); f.draw(m, x, ground - sunk, z, s / 16, yaw, tip, sunk - 0.04f, 99, 0.05f, alpha(WHITE, left));
    }

    private static void dust(MagicMesh m, float x, float y, float z, float r, float thick, int seed, float t, float ground) {
        if (thick < 0.03f || r < 0.05f) return;
        floor = ground; puff(m, x, y, z, r, DUSTD, DUSTL, thick, seed, t); floor = AIR;
    }

    /** A flat strip on the ground between two places, {@code w} half wide: grooves, cracks, rune lines. */
    private static void strip(MagicMesh m, float x0, float z0, float x1, float z1, float y, float w, int colour, float left) {
        if (left < 0.04f || w < 0.005f) return;
        float dx = x1 - x0, dz = z1 - z0, l = Math.max(1e-4f, (float) Math.sqrt(dx * dx + dz * dz)), sx = -dz / l * w, sz = dx / l * w; int c = alpha(colour, left);
        m.node(x0 - sx, y, z0 - sz, 0.4f, 0.4f, c); m.node(x0 + sx, y, z0 + sz, 0.4f, 0.4f, c); m.node(x1 - sx, y, z1 - sz, 0.4f, 0.4f, c); m.node(x1 + sx, y, z1 + sz, 0.4f, 0.4f, c); m.net(MOON, false, 2);
    }

    /** A square frame on the ground, turned by {@code turn}. */
    private static void square(MagicMesh m, float x, float y, float z, float half, float w, int colour, float turn, float left) {
        if (half < 0.05f) return;
        for (int i = 0; i < 4; i++) {
            float a = turn + i * PI / 2 + PI / 4, b = a + PI / 2, r = half * 1.41421f;
            strip(m, x + cos(a) * r, z + sin(a) * r, x + cos(b) * r, z + sin(b) * r, y + i * 0.002f, w, colour, left);
        }
    }

    /** A carved line through the air: a dark cut with a pale blue light in it. */
    private static void rune(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float w, float left) {
        float dx = x1 - x0, dy = y1 - y0, dz = z1 - z0, ex = m.eye(0) - x0, ey = m.eye(1) - y0, ez = m.eye(2) - z0, f = clamp((ex * dx + ey * dy + ez * dz) / Math.max(1e-4f, dx * dx + dy * dy + dz * dz));
        ex -= f * dx; ey -= f * dy; ez -= f * dz; float near = clamp((float) Math.sqrt(ex * ex + ey * ey + ez * ez) / 7); w *= Math.max(0.12f, near); left *= 0.35f + 0.65f * near;      // a line close to the eye stays a hair
        if (left < 0.04f) return;
        m.point(x0, y0, z0, w * 1.5f, alpha(RUNED, left)); m.point(x1, y1, z1, w * 1.5f, alpha(RUNED, left)); m.ribbon(MOON, false, 0, 0);
        m.point(x0, y0, z0, w, alpha(RUNE, left)); m.point(x1, y1, z1, w, alpha(WHITE, left)); m.ribbon(RIBBON, true, 1, 0);
    }

    /** A cracked patch of ground: dark forked lines running out from the middle. */
    private static void crack(MagicMesh m, float x, float y, float z, float r, int arms, int salt, float open, float left) {
        for (int i = 0, n = m.some(arms, 4); i < n; i++) {
            float a = i * 2 * PI / n + rnd(i, salt) * 0.6f, b = a + (rnd(i, salt + 1) - 0.5f) * 0.9f, q = r * (0.7f + 0.5f * rnd(i, salt + 2)) * open;
            float x1 = x + cos(a) * q * 0.55f, z1 = z + sin(a) * q * 0.55f;
            strip(m, x, z, x1, z1, y + i * 0.001f, 0.09f, INK, left); strip(m, x1, z1, x1 + cos(b) * q * 0.5f, z1 + sin(b) * q * 0.5f, y + i * 0.001f, 0.05f, INK, left);
        }
    }

    /** Cut blocks and chips thrown out of a blow: {@code h} 0..1 their life. */
    private static void rubble(MagicMesh m, float x, float y, float z, float reach, float high, float size, float h, int many, int salt, float ground) {
        if (h <= 0 || h >= 1) return;
        float left = 1 - smooth((h - 0.65f) / 0.35f);
        for (int i = 0, n = m.some(many, many / 2); i < n; i++) {
            float a = i * 2.39996f + salt, v = 0.45f + 0.7f * rnd(i + salt, 3), d = reach * v * ease(h * 1.3f), py = Math.max(ground + size * 0.3f, y + high * (0.4f + rnd(i + salt, 5)) * h * 3.6f * (1 - h));
            toss(m, i % 4 == 0 ? BRICK : i % 4 == 2 ? PEBBLE : CHIP, x + cos(a) * d, py, z + sin(a) * d, size * (0.7f + 0.7f * rnd(i, salt + 2)), h * 7 * v, i, h * 5, left);
        }
    }

    /** The mason's mark under the caster as a page is cast: eight flagstones set in a square, a rune at each corner. */
    private static void seal(MagicMesh m, float y, float t, float dur, float big) {
        float g = ease(t / 3.5f), left = 1 - smooth((t - dur + 5) / 5), r = 1.15f * big;
        square(m, 0, y + 0.02f, 0, r * g * 1.22f, 0.07f, INK, 0, left);
        for (int i = 0; i < 8; i++) {
            float a = i * PI / 4, k = 1 / Math.max(Math.abs(cos(a)), Math.abs(sin(a))), pop = sin(PI * clamp((t - i * 0.4f) / 6));
            put(m, i % 2 == 0 ? RUNEB : BRICK, cos(a) * r * k * g, y - 0.15f + 0.45f * pop, sin(a) * r * k * g, 0.42f * big, 0, 0, left);
        }
        square(m, 0, y + 0.05f, 0, r * g * 0.62f, 0.05f, RUNE, t * 0.04f, left);
    }

    // ------------------------------------------------------------------ casts
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        switch (spell) {
            case 0 -> bolt(m, t, dur, len, p);
            case 7 -> pebble(m, t, dur, len, p);
            case 8 -> fist(m, t, dur, len, p);
            default -> { return false; }
        }
        return true;
    }

    /** Is the picture seen by the one it stands round? */
    private static boolean own(MagicMesh m) { return Math.abs(m.eye(0)) < 0.9f && Math.abs(m.eye(2)) < 0.8f; }

    /** Stone Bolt: a dressed stone quarrel with chiselled collars flies out through a bursting arch of bricks, rune stones wheeling wide round it and a twisted course of bricks left behind. */
    private void bolt(MagicMesh m, float t, float dur, float len, float p) {
        float s = 1.7f * clamp(p * 1.1f), head = Math.min(len, 2.6f + 1.8f * t), left = 1 - smooth((t - dur + 4) / 4); boolean own = own(m); float near = own ? 1 - smooth((t - 1) / 5) : 0, grow = (0.55f + 0.45f * ease(t / 3)) * (1 - 0.6f * near);
        PaintFigure.rest(); PaintFigure.bend(0, 0, 0, t * 0.22f); BOLT.draw(m, head - 0.9f, -0.8f * near, 0.5f * near, s * grow / 16, PI / 2, 0, -99, 99, 0.1f, alpha(WHITE, left));
        for (int k = 0; k < 2; k++) {                                     // the wheeling rune stones and their pale trails
            float a = t * 0.55f + k * PI, r = 1.7f * grow; if (near > 0.6f) break;
            toss(m, RUNEB, head - 1.3f, sin(a) * r, cos(a) * r, 0.66f, a, t * 0.3f, a, left);
            for (int i = 0; i < 8; i++) { float back = i * 0.6f, b = a - back * 0.5f; m.point(Math.max(1.4f, head - 1.3f - back), sin(b) * r, cos(b) * r, 0.26f * (1 - i / 8f), alpha(i < 2 ? WHITE : RUNE, left * (1 - i / 8f))); }
            m.ribbon(RIBBON, false, 1, -t * 0.1f);
        }
        for (int i = 0, n = m.some(14, 8); i < n; i++) {                   // the course of bricks it drags out of the air, twisting apart behind it
            float x = head - 2.6f - i * 0.75f, a = i * 1.35f - t * 0.25f, r = 0.85f + i * 0.1f;
            if (x > (own ? 6 : 2.0f)) toss(m, i % 3 == 0 ? CARVED : BRICK, x, sin(a) * r, cos(a) * r * 1.3f, 0.62f * (1 - i / 24f), a, i, a * 0.5f, left * (1 - smooth((i - 8) / 6f)));
        }
        float tail = Math.max(1.4f, head - 9);                             // the grit it grinds off behind it
        for (int i = 0; i < 6; i++) { float f = i / 5f; m.point(tail + (head - 1.8f - tail) * f, 0.1f * sin(f * 9 - t), 0, 0.2f + 0.7f * f, alpha(blend(DEEPS, PALE, f), left * f * 0.85f)); }
        m.ribbon(SMOKE, false, 2, -t * 0.12f);
        float burst = clamp(t / 10), open = ease(burst);                   // the arch of bricks the bolt breaks out through
        if (burst < 1) for (int i = 0; i < 12; i++) {
            float side = (i % 3 - 1) * 0.72f, r = 1.15f + 1.3f * open;
            int q = i / 3; float y = q == 0 ? r : q == 2 ? -r : side * (1 + open), z = q == 1 ? r : q == 3 ? -r : side * (1 + open);
            toss(m, i % 3 == 1 ? CARVED : BRICK, 2.2f + burst * 0.8f, y, z, 0.75f * (1 - 0.5f * burst), burst * 2 * (q - 1.5f), burst * 3, i % 3 * burst, 1 - smooth((burst - 0.6f) / 0.4f));
        }
    }

    /** Pebble Shot: a rounded river stone, spinning, with two smaller ones chasing it, flicked off through a ring of chips. */
    private void pebble(MagicMesh m, float t, float dur, float len, float p) {
        float head = Math.min(len, 2.0f + 1.8f * t), left = 1 - smooth((t - dur + 3) / 3), s = 2.2f * clamp(p * 1.7f) * (0.6f + 0.4f * ease(t / 2.5f));
        toss(m, PEBBLE, head, 0.04f * sin(t), 0, s, t * 0.55f, t * 0.4f, t * 0.3f, left);
        float tail = Math.max(1.3f, head - 6);
        for (int k = -1; k <= 1; k++) {                                    // three speed lines
            m.point(tail + 1.2f * Math.abs(k), k * 0.5f, k * 0.55f, 0.01f, alpha(PALE, 0)); m.point(head - 0.4f, k * 0.5f, k * 0.55f, k == 0 ? 0.45f : 0.13f, alpha(k == 0 ? GREY : PALE, left * 0.9f)); m.ribbon(RIBBON, false, 1, -t * 0.1f);
        }
        for (int i = 0; i < 2; i++) {                                      // the two that chase it
            float x = head - 1.2f - i * 0.8f, a = t * 0.5f + i * PI;
            if (x > 1.4f) toss(m, PEBBLE, x, sin(a) * 1.3f, cos(a) * 1.3f, s * (0.6f - 0.1f * i), a, i, a, left);
        }
        float fl = clamp(t / 12);
        for (int i = 0; i < 6; i++) {                                      // the ring of chips it leaves the hand through
            float a = i * PI / 3 + 0.4f, r = 0.8f + 1.0f * ease(fl);
            toss(m, CHIP, 1.7f + 2.5f * fl, sin(a) * r, cos(a) * r, 0.65f * (1 - 0.3f * fl), fl * 4 + i, i, fl * 3, left);
        }
    }

    /** Stone Fist: chips climb to the hand; a great mason's fist swings in from the shoulder, hits and throws stone outward in a square. Below two blocks it is the climbing chips alone. */
    private void fist(MagicMesh m, float t, float dur, float len, float p) {
        float left = 1 - smooth((t - dur + 4) / 4);
        if (len < 1.8f) {                                                  // the cast mark: stones climbing from the feet to the hand
            for (int i = 0, n = m.some(10, 5); i < n; i++) { float ph = clamp(t / 10f - i * 0.04f), a = i * 2.4f + t * 0.3f, r = 0.85f * (1 - 0.6f * ph); toss(m, i % 2 == 0 ? CHIP : BRICK, len * ph, cos(a) * r, sin(a) * r, 0.34f * sin(PI * Math.min(0.9f, ph + 0.1f)), a, i, t * 0.2f, left); }
            return;
        }
        float go = ease(t / 4.5f), x = mix(1.8f, len - 0.4f, go), side = 0.95f + 1.3f * (1 - go), y = -0.6f * (1 - go), s = 0.65f + 0.55f * go;
        float shake = t > 4.5f && t < 8 ? 0.08f * sin(t * 8) : 0;
        PaintFigure.rest(); PaintFigure.bend(0, 0.1f * (1 - go), -0.45f * (1 - go), 0.18f - 0.5f * (1 - go)); FIST.draw(m, x, y + shake, side, s / 16, PI / 2 + 0.7f, 0, -99, 99, 0.1f, alpha(WHITE, left));
        for (int k = 0; k < 3; k++) {                                      // the sweep of the swing
            float off = (k - 1) * 0.75f;
            for (int i = 0; i < 7; i++) { float f = go * i / 6, g = ease(f * 1.05f); m.point(mix(1.6f, len - 2.0f, g), -0.6f * (1 - g) + off, 0.95f + 1.3f * (1 - g), 0.03f + 0.3f * i / 6, alpha(blend(DEEPS, WHITE, i / 6f), (i / 6f) * left * (1 - smooth((t - 6) / 5)))); }
            m.ribbon(RIBBON, false, 1, 0);
        }
        float hit = clamp((t - 3.5f) / 10);
        if (hit > 0 && hit < 1) {
            float o = ease(hit), fade = 1 - smooth((hit - 0.55f) / 0.45f);
            for (int i = 0; i < 16; i++) {                                 // a square of bricks blown outward, standing across the blow
                int q = i / 4; float u = (i % 4 - 1.5f) / 2f, half = 1.1f + 1.6f * o, a = q * PI / 2 + PI / 4 * o, c = cos(a), sn = sin(a);
                toss(m, i % 4 == 0 ? CARVED : BRICK, len + 1.0f + 1.8f * o, (sn + c * u) * half, (c - sn * u) * half + 0.6f, 0.42f * (1 - 0.45f * hit), 0, o * 2, a, fade);
            }
            for (int i = 0, n = m.some(10, 5); i < n; i++) {               // and chips flying on ahead
                float a = i * 2.4f, r = (0.3f + 1.0f * rnd(i, 3)) * o, d = 3.4f * o * (0.5f + rnd(i, 7));
                toss(m, CHIP, len + d * 0.7f, sin(a) * r - 1.2f * hit * hit, cos(a) * r, 0.42f * (1 - 0.5f * hit), t * 0.4f + i, i, t * 0.3f, fade);
            }
            dust(m, len + 0.4f, 0, 0, 0.7f + 1.6f * o, 0.85f * fade, 31, t, AIR);
        }
    }

    // ------------------------------------------------------------------ zones
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        switch (spell) {
            case 1 -> slabs(m, t, dur, r);
            case 2 -> field(m, t, dur, r);
            case 3 -> domain(m, t, dur, r);
            case 4 -> guard(m, t, dur);
            case 6 -> wall(m, t, dur);
            case 9 -> { skin(m, t, dur); OwnEye.worn(m, 0, t, dur); }
            case 10 -> lances(m, t, dur, r);
            case 12 -> drop(m, t, dur, r);
            case 13 -> quarry(m, t, dur, r);
            case 14 -> stampede(m, t, dur, r);
            case 15 -> monoliths(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }

    /** Stone Manifestation: chiselled slabs shoved out of the ground one after another along the line, each taller than the last, leaning away. */
    private void slabs(MagicMesh m, float t, float dur, float r) {
        float out = 1 - smooth((t - dur + 9) / 9);
        for (int k = 1; k <= 8; k++) {
            float x = 1.0f + (r - 1.0f) * k / 8f, born = k * 2f, up = ease((t - born) / 3.5f) * (1 - 0.8f * smooth((t - dur + 9 - k * 0.3f) / 8));
            if (t < born - 1.5f) continue;
            float z = (k % 2 == 0 ? 1 : -1) * (1.1f + 0.07f * k), s = 0.75f + 0.13f * k, over = 1 + 0.12f * sin(PI * clamp((t - born - 2) / 5));
            crack(m, x, 0.02f, z, 1.0f + 0.05f * k, 5, k, ease((t - born + 1.5f) / 3), out);
            rise(m, SLAB, x + 0.6f, 0, -z * 0.55f, s * 0.6f, -PI / 2, -0.4f, k % 2 == 0 ? -0.3f : 0.3f, up, 42, out);
            rise(m, SLAB, x, 0, z, s * over, -PI / 2, -0.24f, k % 2 == 0 ? 0.12f : -0.12f, up, 42, out);
            float d = clamp((t - born) / 9);
            if (d > 0 && d < 1) { dust(m, x, 0.25f, z + 0.7f, 0.45f + d, 0.85f * (1 - d), k, t, 0); dust(m, x, 0.25f, z - 0.7f, 0.45f + d, 0.85f * (1 - d), k + 40, t, 0); }
            rubble(m, x, 0.2f, z, 1.6f, 1.3f, 0.3f, (t - born) / 11, 4, k * 3, 0);
        }
        rune(m, 0.8f, 0.07f, 0, r * clamp(t / 16f), 0.07f, 0, 0.07f, 1 - smooth((t - 18) / 8));
    }

    /** Stone Field: a paved floor whose stones pump up like pistons in rings, with rune tablets leaning in round the rim to hold what stands inside. */
    private void field(MagicMesh m, float t, float dur, float r) {
        float grow = ease(t / 6), out = 1 - smooth((t - dur + 9) / 9);
        for (int i = -3; i <= 3; i++) {                                    // the mortar grid
            float q = i * r / 3.5f, h = (float) Math.sqrt(Math.max(0, r * r - q * q)) * grow;
            strip(m, q, -h, q, h, 0.02f, 0.045f, INK, out); strip(m, -h, q, h, q, 0.025f, 0.045f, INK, out);
        }
        float beat = (t % 16) / 16f;
        for (int ring = 0, n = 0; ring < 3; ring++) {
            int in = ring == 0 ? 1 : ring == 1 ? 6 : 10;
            for (int i = 0; i < in; i++, n++) {
                float a = i * 2 * PI / in + ring * 0.31f, d = r * (ring == 0 ? 0 : ring == 1 ? 0.37f : 0.7f) * grow;
                float push = ease(clamp((beat - ring * 0.14f) * 5)) * (1 - smooth((beat - 0.35f - ring * 0.14f) * 2.4f));
                float up = ease((t - ring * 2) / 4) * (0.28f + 0.72f * push) * out;
                rise(m, FLAG, cos(a) * d, 0, sin(a) * d, (ring == 0 ? 1.35f : 0.95f) * (0.9f + 0.2f * rnd(n, 2)), a, 0, 0, up, 23, out);
            }
        }
        for (int i = 0, n = m.some(8, 6); i < n; i++) {                    // the rim tablets, leaning inward
            float a = i * 2 * PI / n + 0.39f, up = ease((t - 2 - i * 0.6f) / 5) * out;
            float yaw = (float) Math.atan2(-cos(a), -sin(a));
            rise(m, TABLET, cos(a) * r, 0, sin(a) * r, 1.45f, yaw, 0.22f, 0, up, 33, out);
            float b = a + 2 * PI / n;
            rune(m, cos(a) * r * 0.91f, 1.95f * up, sin(a) * r * 0.91f, cos(b) * r * 0.91f, 1.95f * up, sin(b) * r * 0.93f, 0.035f + 0.035f * (1 - beat), out * clamp((t - 8) / 5));
        }
        for (int i = 0, n = m.some(6, 3); i < n; i++) { float a = i * 2 * PI / n + (int) (t / 16); dust(m, cos(a) * r * 0.55f, 0.2f, sin(a) * r * 0.55f, 0.4f + beat * 1.1f, 0.6f * (1 - beat) * out, i, t, 0); }
    }

    /** Stone Domain: a wall of bricks bursts outward round the caster, then four sealing tablets drop from above and are chained with runes: nothing inside may cast. */
    private void domain(MagicMesh m, float t, float dur, float r) {
        float out = 1 - smooth((t - dur + 8) / 8), wave = ease(t / 12), rr = 1.6f + (r - 1.6f) * wave, tumble = clamp((t - 11) / 12);
        for (int i = 0, n = m.some(22, 14); i < n; i++) {                  // the shockwave of stone, two courses high
            float a = i * 2 * PI / n, c = cos(a), s = sin(a), hop = sin(PI * clamp(t / 14)) * 0.5f, yaw = (float) Math.atan2(c, s);
            for (int k = 0; k < 2; k++) {
                float q = rr + k * 0.22f + tumble * (0.6f + rnd(i, k)) * 1.1f, y = 0.4f + k * 0.75f * (1 - 0.7f * tumble) + hop * 0.4f * (1 + k) - tumble * tumble * 0.4f;
                toss(m, k == 1 ? (i % 4 == 0 ? RUNEB : BRICK) : (i % 3 == 0 ? MOSSB : BRICK), c * q, y, s * q, (k == 0 ? 0.9f : 0.75f) * (1 - 0.35f * tumble), tumble * (k * 2 + 1), yaw, tumble * (i % 2 == 0 ? 2 : -2), 1 - smooth((t - 17) / 8));
            }
        }
        float w = clamp(t / 16);
        square(m, 0, 0.06f, 0, r * wave, 0.14f, DEEPS, PI / 4, 1 - w); square(m, 0, 0.08f, 0, r * wave * 0.95f, 0.1f, PALE, 0, 1 - w);
        for (int i = 0; i < 4; i++) {                                      // the sealing tablets drop one after another
            float a = i * PI / 2 + PI / 4, c = cos(a), s = sin(a), d = r * 0.7f, born = 5 + i * 1.2f, fall = clamp((t - born) / 4), y = 7 * (1 - fall * fall);
            if (t < born) continue;
            put(m, TABLET, c * d, y, s * d, 2.0f, (float) Math.atan2(-c, -s), 0, out);
            crack(m, c * d, 0.04f, s * d, 2.0f, 7, i + 11, ease((t - born - 4) / 3), out);
            float land = clamp((t - born - 4) / 9);
            if (land > 0 && land < 1) { dust(m, c * d, 0.3f, s * d, 0.6f + 2 * land, 0.9f * (1 - land), i + 3, t, 0); rubble(m, c * d, 0.2f, s * d, 1.8f, 1.2f, 0.35f, land, 5, i * 7, 0); }
        }
        float seal = clamp((t - 13) / 4) * out, d = r * 0.7f * 0.7071f;
        for (int i = 0; i < 4; i++) {                                      // the chain of runes between their heads, and the lock on the floor
            float x0 = i == 0 || i == 3 ? d : -d, z0 = i < 2 ? d : -d, x1 = i == 0 || i == 1 ? -d : d, z1 = i == 1 || i == 2 ? -d : d;
            rune(m, x0, 3.1f, z0, x1, 3.1f, z1, 0.045f, seal); 
            if (i % 2 == 0) { float mx = (x0 + x1) / 2, mz = (z0 + z1) / 2; toss(m, RUNEB, mx, 3.1f, mz, 0.65f, 0, t * 0.2f, PI / 4, seal); }
        }
        square(m, 0, 0.1f, 0, r * 0.3f, 0.05f, RUNE, t * 0.05f, seal);
    }

    /** Stone Guard: dressed blocks fly in and set themselves over the body course by course, three rune tablets wheel behind; at the end it all shatters outward. Eyes stay free. */
    private void guard(MagicMesh m, float t, float dur) {
        float burst = clamp((t - dur + 10) / 10), q = ease(burst), left = 1 - smooth((burst - 0.5f) / 0.5f);
        square(m, 0, 0.03f, 0, 1.1f * ease(t / 6), 0.06f, INK, 0, left); square(m, 0, 0.05f, 0, 0.85f * ease(t / 6), 0.05f, RUNE, PI / 4, left * (1 - 0.6f * smooth((t - 24) / 12)));
        for (int i = 0; i < 4; i++) {                                      // greaves, belt, chest and shoulders, one course after another
            float a = i * PI / 2, c = cos(a), s = sin(a), yaw = (float) Math.atan2(c, s);
            course(m, BRICK, c, s, 0.24f, 0.38f, 0.42f, yaw, t, 1 + i * 0.8f, q, left);
            course(m, TASSET, c, s, 0.37f, 0.78f, 0.95f, yaw, t, 6 + i * 0.8f, q, left);
            course(m, CHEST, c, s, 0.34f, 1.14f, 0.98f, yaw, t, 11 + i * 0.8f, q, left);
        }
        for (int i = 0; i < 2; i++) { float a = i * PI + PI / 2; course(m, PAULDRON, cos(a), sin(a), 0.62f, 1.06f, 0.95f, a, t, 17 + i, q, left); }
        for (int i = 0; i < 6; i++) { float a = i * PI / 3; course(m, MERLON, cos(a), sin(a), 0.72f, 0.02f, 0.34f, (float) Math.atan2(cos(a), sin(a)), t, 20 + i * 0.6f, q, left); }
        for (int i = 0; i < 3; i++) {                                      // the tablets
            float a = t * 0.045f + i * 2 * PI / 3 + PI, born = 18 + i * 3, d = 1.55f + 2.0f * q, up = ease((t - born) / 7);
            if (t < born) continue;
            put(m, TABLET, cos(a) * d, -0.55f + 0.6f * up + 0.08f * sin(t * 0.12f + i * 2), sin(a) * d, 0.72f, (float) Math.atan2(cos(a), sin(a)), burst * 2, left * up);
            rune(m, cos(a) * d, 0.02f, sin(a) * d, cos(a + 0.5f) * d * 0.99f, 0.02f, sin(a + 0.5f) * d * 0.99f, 0.03f, left * up * 0.9f);
        }
        float flash = clamp((t - 22) / 10);
        if (flash > 0 && flash < 1) square(m, 0, 1.7f * flash, 0, 0.75f, 0.06f, RUNE, t * 0.1f, 1 - flash);
        if (burst > 0) rubble(m, 0, 1.0f, 0, 3.2f, 1.3f, 0.36f, burst * 0.95f, 14, 7, 0);
    }

    /** One stone of the armour: flies in from far out, sets itself at its place, and is blown off at the end. */
    private static void course(MagicMesh m, PaintFigure f, float c, float s, float d, float y, float size, float yaw, float t, float born, float q, float left) {
        if (t < born) return;
        float in = ease((t - born) / 6), far = d + 2.2f * (1 - in) + 2.6f * q;
        toss(m, f, c * far, y - 0.6f * (1 - in) + q * 0.6f - q * q, s * far, size * (0.6f + 0.4f * in), q * 3 + (1 - in) * 2, yaw + (1 - in) * 2.5f, q * 2, left);
    }

    /** Stone Wall: courses of bricks slam together from both sides into the raised wall, which is crowned with merlons and held by a mossy buttress at each end. */
    private void wall(MagicMesh m, float t, float dur) {
        float fall = clamp((t - dur + 14) / 14), left = 1 - smooth((fall - 0.55f) / 0.45f), x = 2.5f;
        for (int h = 0; h < 4; h++) for (int w = -3; w < 3; w++) {         // courses slam in from both faces; the page's own temporary bricks stand where they meet
            float born = h * 1.4f + (w + 3) * 0.25f, in = ease((t - born) / 5);
            if (t < born || t > born + 9) continue;
            for (int k = own(m) ? 1 : -1; k <= 1; k += 2) put(m, PANEL, x + k * (0.6f + 2.2f * (1 - in)), h + 0.5f - (1 - in) * 0.8f, w + 0.5f, 0.9f, PI / 2, k * (1 - in), 1 - smooth((t - born - 5) / 4));
        }
        for (int i = 0; i < 5; i++) {
            float z = -2.4f + i * 1.2f, in = ease((t - 8 - i * 0.7f) / 4);
            if (t < 8) continue;
            put(m, MERLON, x, 4.0f + 1.5f * (1 - in) - fall * fall * 4.2f, z, 0.68f, 0, fall * (i % 2 == 0 ? 1.4f : -1.4f), left * in);
        }
        for (int k = -1; k <= 1; k += 2) {
            rise(m, BUTTRESS, x, -fall * fall * 2, k * 3.6f, 0.98f, PI / 2, 0, k * fall * 0.35f, ease(t / 9), 80, left);
            put(m, MOSSB, x - 0.7f, 0.12f - fall, k * 3.0f, 0.5f, 0.4f * k, 0, left * clamp((t - 6) / 3));
        }
        for (int k = 0; k < 2; k++) {                                      // the rune course along its face, and the foot groove
            float g = ease((t - 9 - k * 2) / 8) * left * (1 - fall);
            rune(m, x - 1.03f, 1.4f + k * 1.7f, -3 * g, x - 1.03f, 1.4f + k * 1.7f, 3 * g, 0.03f, g * (0.7f + 0.3f * sin(t * 0.12f + k)) * (1 - smooth((t - 40) / 20)));
        }
        float lit = ease((t - 12) / 8) * left * (1 - fall) * (own(m) ? 1 - 0.75f * smooth((t - 30) / 15) : 1);                // the mason's mark lit on its face
        for (int i = 0; i < 4; i++) { float a = i * PI / 2, b = a + PI / 2; rune(m, x - 1.04f, 2.25f + 0.62f * sin(a), 0.62f * cos(a), x - 1.04f, 2.25f + 0.62f * sin(b), 0.62f * cos(b), 0.045f * lit, lit); }
        strip(m, x - 0.95f, -4.3f, x - 0.95f, 4.3f, 0.03f, 0.09f, INK, left); strip(m, x + 0.95f, -4.3f, x + 0.95f, 4.3f, 0.031f, 0.09f, INK, left);
        for (int i = 0; i < 6; i++) { float d = clamp((t - i * 0.6f) / 14); if (d < 1) dust(m, x - 0.6f, 0.3f, -3 + i * 1.2f, 0.5f + 1.3f * d, 0.85f * (1 - d), i, t, 0); if (fall > 0) dust(m, x, 0.5f, -3 + i * 1.2f, 0.4f + 1.6f * fall, 0.8f * sin(PI * fall), i + 9, t, 0); }
        rubble(m, x - 0.4f, 0.2f, 0, 3.6f, 1.2f, 0.3f, t / 14f, 8, 3, 0);
    }

    /** The plates that stay once the skin has set: angle round the body, height, out from the middle, size. */
    private static final float[][] KEPT = {{PI / 2, 1.42f, 0.47f, 1.3f}, {-PI / 2, 1.42f, 0.47f, 1.3f}, {0, 1.08f, 0.24f, 1.15f}, {PI, 1.08f, 0.24f, 1.3f}, {PI / 2, 0.8f, 0.46f, 0.85f}, {-PI / 2, 0.8f, 0.46f, 0.85f}, {PI / 2, 0.3f, 0.22f, 0.85f}, {-PI / 2, 0.3f, 0.22f, 0.85f}};

    /** Stone Skin: small stone scales creep up the body from the feet and sink into the skin; shoulders, chest, fists and shins are left in stone. */
    private void skin(MagicMesh m, float t, float dur) {
        float end = clamp((t - dur + 10) / 10), left = 1 - smooth((end - 0.4f) / 0.6f);
        float shimmer = (t - 40) % 40 < 7 && t > 40 ? sin(PI * ((t - 40) % 40) / 7) : 0;
        for (int row = 0; row < 4; row++) for (int i = 0; i < 5; i++) {                                 // the creeping wave, gone once it has passed
            float a = i * TAU / 5 + row * 0.62f, born = row * 3.4f + i * 0.4f, sink = smooth((t - born - 8) / 7), y = 0.2f + row * 0.34f;
            float show = Math.max(ease((t - born) / 4) * (1 - sink), shimmer * (row == 2 ? 0.6f : 0));
            if (show < 0.05f || t < born) continue;
            float d = 0.42f + 0.6f * (1 - ease((t - born) / 4)) * (1 - sink);
            put(m, SKIN, cos(a) * d, y, sin(a) * d, 0.85f * show, (float) Math.atan2(cos(a), sin(a)), 0, left);
        }
        for (int i = 0; i < KEPT.length; i++) {
            float[] k = KEPT[i];
            float born = 4 + k[1] * 8, show = ease((t - born) / 5);
            if (show < 0.05f) continue;
            float d = k[2] + 0.8f * (1 - show) + 1.2f * end + 0.04f * shimmer;
            float s = k[3] * (0.4f + 0.6f * show);
            put(m, SKIN, cos(k[0]) * d, k[1], sin(k[0]) * d, s, (float) Math.atan2(cos(k[0]), sin(k[0])), end * 2, left);
            if (Math.abs(sin(k[0])) > 0.5f) for (int f = -1; f <= 1; f += 2)                            // the side pieces are whole blocks: a face before and behind too
                put(m, SKIN, f * s * 0.2f, k[1], sin(k[0]) * d, s, f * PI / 2, 0, left);
        }
        float g = ease(t / 6), ground = left * (1 - smooth((t - 30) / 16));
        if (ground > 0.02f) {
            for (int i = 0; i < 5; i++) { float a = i * TAU / 5 + 0.2f, d = (0.95f + 0.2f * rnd(i, 3)) * g; toss(m, CHIP, cos(a) * d, 0.05f, sin(a) * d, 0.22f, 0, i * 2.1f, 0, ground); }
            crack(m, 0, 0.02f, 0, 1.3f, 6, 5, g, ground);
        }
        square(m, 0, 0.03f, 0, 0.85f * g, 0.07f, PALE, PI / 4, left * 0.9f); square(m, 0, 0.02f, 0, 0.98f * g, 0.08f, INK, PI / 4, left);
        float k = clamp((t - 24) / 9);
        if (k > 0 && k < 1) { square(m, 0, 0.1f + 1.8f * k, 0, 0.7f, 0.08f, PALE, k * 2, 1 - k); dust(m, 0, 0.3f, 0, 0.5f + 1.2f * k, 0.6f * (1 - k), 8, t, 0); }
    }

    /** Granite Lance: a row of speckled granite spears rips forward out of the ground, leaning into the line, and flings chips high. */
    private void lances(MagicMesh m, float t, float dur, float r) {
        float out = 1 - smooth((t - dur + 7) / 7), sinkAll = smooth((t - dur + 10) / 10);
        int n = m.some(9, 6);
        float px = 1.2f, pz = 0; boolean own = own(m);
        for (int k = 0; k < n; k++) {
            float f = (k + 1f) / n, x = 1.8f + (r - 1.8f) * f, born = k * 8f / n, z = (k % 2 == 0 ? 1 : -1) * (0.85f + 0.35f * rnd(k, 3) + (own ? 1.5f * (1 - f) : 0)), up = ease((t - born) / 3) * (1 - 0.85f * sinkAll);
            if (t < born) break;
            float s = (own ? 0.7f + 1.0f * f : 1.15f + 0.9f * f) * (1 + 0.15f * sin(PI * clamp((t - born - 2) / 5)));
            strip(m, px, pz, x, z, 0.025f + k * 0.001f, 0.14f, INK, out); px = x; pz = z;
            rise(m, LANCE, x, 0, z, s, PI / 2, 0.42f, k % 2 == 0 ? -0.3f : 0.3f, up, 53, out);
            if (k % 3 == 1) rise(m, LANCE, x - 0.6f, 0, -z * 1.8f, s * 0.55f, PI / 2, 0.55f, k % 2 == 1 ? 0.5f : -0.5f, up, 53, out);
            float d = clamp((t - born) / 10);
            if (d < 1) dust(m, x, 0.25f, z, 0.45f + 1.1f * d, 0.85f * (1 - d), k, t, 0);
            for (int i = 0; i < 2; i++) {                                  // what it tosses
                float h = clamp((t - born) / 17);
                if (h < 1) toss(m, CHIP, x + i * 0.7f, 0.3f + (3.0f + rnd(k, i)) * h * 2.4f * (1.3f - h), z + (i == 0 ? 1 : -1) * (0.6f + h * 1.4f), 0.5f + 0.15f * i, t * 0.5f + k, i, t * 0.4f, 1 - smooth((h - 0.6f) / 0.4f));
            }
        }
        float w = clamp(t / 10);
        if (w < 1) for (int k = -1; k <= 1; k += 2) { m.point(1.2f, 0.4f, k * 1.4f, 0.02f, alpha(GRAN, 0)); m.point(r * ease(w), 0.5f, k * 1.1f, 0.22f, alpha(blend(GRAN, WHITE, 0.4f), 1 - w)); m.ribbon(RIBBON, false, 1, 0); }
    }

    /** Boulder Drop (before it lands): the shadow widens on the ground inside a closing chiselled square while a carved keystone falls out of the sky. */
    private void drop(MagicMesh m, float t, float dur, float r) {
        float fall = clamp(t / 20f), grow = 0.35f + 0.65f * fall, left = 1 - smooth((t - 19.5f) / 2);
        float half = r * grow * 1.15f;                                     // the shadow: one soft dark round
        int dim = alpha(0xFF101014, (0.45f + 0.5f * fall) * left);
        m.node(-half, 0.022f, -half, 0, 0, dim); m.node(-half, 0.022f, half, 0, 1, dim); m.node(half, 0.022f, -half, 1, 0, dim); m.node(half, 0.022f, half, 1, 1, dim); m.net(SOFT, false, 2); half *= 0.65f;
        m.node(-half, 0.026f, -half, 0, 0, dim); m.node(-half, 0.026f, half, 0, 1, dim); m.node(half, 0.026f, -half, 1, 0, dim); m.node(half, 0.026f, half, 1, 1, dim); m.net(SOFT, false, 2);
        float close = r * (1.55f - 0.55f * ease(t / 18f));
        square(m, 0, 0.05f, 0, close * 0.8f, 0.12f, RUNE, t * 0.07f, left); square(m, 0, 0.06f, 0, close * 0.8f, 0.12f, PALE, PI / 4 - t * 0.07f, left);
        for (int i = 0; i < 4; i++) { float a = i * PI / 2 + t * 0.07f + PI / 4; rise(m, TABLET, cos(a) * close, 0, sin(a) * close, 0.62f, (float) Math.atan2(cos(a), sin(a)), 0, 0, ease(t / 6), 33, left); }
        if (t < 20) {
            float y = 1.7f + 13 * (1 - fall * fall);
            PaintFigure.rest(); PaintFigure.bend(0, t * 0.09f, t * 0.06f, 0.3f); BOULDER.draw(m, 0, y, 0, 1.18f / 16 * clamp(0.5f + t / 6), 0, 0, -99, 99, 0.1f, WHITE);
            for (int i = 0; i < 6; i++) {                                  // the wind of the fall
                float a = i * PI / 3, q = 1.4f + 0.4f * rnd(i, 2);
                m.point(cos(a) * q, y + 0.6f, sin(a) * q, 0.14f, alpha(PALE, 0.8f * fall)); m.point(cos(a) * q * 0.7f, y + 2.5f + 3.5f * fall, sin(a) * q * 0.7f, 0.01f, alpha(GREY, 0)); m.ribbon(RIBBON, false, 1, -t * 0.1f);
                toss(m, CHIP, cos(a + 0.5f) * 1.9f, y + 1.2f + i % 3 * 0.9f, sin(a + 0.5f) * 1.9f, 0.5f, t * 0.3f + i, i, t * 0.2f, 1);
            }
        }
    }

    /** Quarry Collapse: the floor splits into a stepped pit, its rim of cut stone tipping inward, while dressed blocks keep caving down on it. */
    private void quarry(MagicMesh m, float t, float dur, float r) {
        float grow = ease(t / 7), out = 1 - smooth((t - dur + 10) / 10);
        for (int k = 0; k < 3; k++) {                                      // the terraces: squares, each darker than the last
            float half = r * grow * (0.72f - 0.22f * k), turn = 0.12f * k; int c = k == 0 ? 0xFF4A4C54 : k == 1 ? 0xFF33353C : 0xFF1B1C22;
            for (int i = 0; i < 4; i++) { float a = turn + i * PI / 2 + PI / 4, q = half * 1.41421f; m.node(0, 0.015f + 0.008f * k, 0, 0.4f, 0.4f, alpha(c, out)); m.node(cos(a) * q, 0.015f + 0.008f * k, sin(a) * q, 0.4f, 0.4f, alpha(c, out)); m.node(0, 0.015f + 0.008f * k, 0, 0.4f, 0.4f, alpha(c, out)); m.node(cos(a + PI / 2) * q, 0.015f + 0.008f * k, sin(a + PI / 2) * q, 0.4f, 0.4f, alpha(c, out)); m.net(MOON, false, 2); }
            square(m, 0, 0.045f + 0.008f * k, 0, half, 0.08f, k == 0 ? PALE : GREY, turn, out);
        }
        crack(m, 0, 0.07f, 0, r * 1.02f, 11, 3, grow, out);
        for (int i = 0, n = m.some(14, 9); i < n; i++) {                   // the rim blocks, tipping into the pit
            float a = i * 2 * PI / n, d = r * 0.92f * grow, tilt = -ease((t - 4 - (i % 4) * 2) / 9) * (0.25f + 0.35f * rnd(i, 6));
            rise(m, STEP, cos(a) * d, -0.1f, sin(a) * d, 0.95f, (float) Math.atan2(cos(a), sin(a)), tilt, (rnd(i, 2) - 0.5f) * 0.3f, ease((t - i * 0.25f) / 5) * out, 15, out);
        }
        for (int i = 0, n = m.some(16, 9); i < n; i++) {                   // the caving stone, over and over
            float period = 13 + 6 * rnd(i, 1), age = (t + i * 5.3f) % period, born = t - age;
            if (born < 0 || born > dur - 16) continue;
            int salt = i + (int) (born / period) * 17;
            float a = rnd(salt, 3) * 2 * PI, d = r * 0.85f * (float) Math.sqrt(rnd(salt, 4)), x = cos(a) * d, z = sin(a) * d, f = age / 9f;
            if (f < 1) {
                float y = 0.5f + 8 * (1 - f * f);
                toss(m, i % 3 == 0 ? CARVED : i % 3 == 1 ? BRICK : MOSSB, x, y, z, 0.85f + 0.55f * rnd(salt, 5), age * 0.14f + salt, salt, age * 0.1f, out);
                m.point(x, y + 0.4f, z, 0.2f, alpha(DUSTL, 0.55f * out)); m.point(x, Math.min(9, y + 2.6f), z, 0.02f, alpha(DUSTL, 0)); m.ribbon(SMOKE, false, 1, -t * 0.1f);
                strip(m, x - 0.45f * f, z, x + 0.45f * f, z, 0.075f, 0.45f * f, INK, out);
            } else {
                float h = (age - 9) / Math.max(1, period - 9);
                rubble(m, x, 0.15f, z, 1.3f, 0.9f, 0.34f, h, 4, salt, 0);
                dust(m, x, 0.35f, z, 0.5f + 1.2f * h, 0.9f * (1 - h) * out, salt, t, 0);
            }
        }
        float beat = (t % 10) / 10f;
        square(m, 0, 0.09f, 0, r * (0.2f + 0.85f * beat) * grow, 0.1f * (1 - beat), PALE, 0, (1 - beat) * out);
    }

    /** Colossus Stampede: three stone giants break out of the ground and charge down the lane, the middle one leading, then pound the earth and crumble. */
    private void stampede(MagicMesh m, float t, float dur, float r) {
        float out = 1 - smooth((t - dur + 9) / 9);
        float from = own(m) ? 10 : 5.5f; r *= 1.57f;                       // a zone is drawn at most 14 wide: the lane it hurts is 22
        for (int k = 0; k < 3; k++) {
            int side = k == 0 ? 0 : k == 1 ? 1 : -1;
            float born = k == 0 ? 0 : 1.6f + 0.6f * k, f = clamp((t - born) / 17), go = smooth(f) * 0.6f + ease(f) * 0.4f, x = from + (r - from - (k == 0 ? 0 : 3.0f)) * go, z = side * 3.6f;
            if (t < born) continue;
            float s = k == 0 ? 1.5f : 1.05f, run = f < 1 ? 1 - smooth((f - 0.8f) / 0.2f) : 0, step = (t - born) * 0.95f + k * 2, slam = smooth((t - born - 17) / 3), crumble = smooth((t - dur + 12) / 12);
            float up = ease((t - born) / 2.5f) * (1 - 0.7f * crumble), bob = Math.abs(sin(step)) * 0.45f * run;
            PaintFigure.rest();
            PaintFigure.bend(1, -0.15f * run, 0, 0); PaintFigure.bend(2, -sin(step) * 0.9f * run - 2.3f * slam * (1 - smooth((t - born - 20) / 2.5f)) - 0.5f * slam, 0, -0.12f);
            PaintFigure.bend(3, sin(step) * 0.9f * run - 2.3f * slam * (1 - smooth((t - born - 20) / 2.5f)) - 0.5f * slam, 0, 0.12f);
            PaintFigure.bend(4, sin(step) * 0.75f * run, 0, 0); PaintFigure.bend(5, -sin(step) * 0.75f * run, 0, 0);
            float sunk = (1 - up) * 70 * s / 16;
            COLOSSUS.draw(m, x, bob - sunk, z, s / 16, PI / 2, 0.2f * run + 0.12f * slam, sunk - bob - 0.05f, 99, 0.05f, alpha(WHITE, out));
            for (int i = 0; i < 6; i++) {                                  // its footprints and the dust it kicks up
                float back = x - 1.8f - i * 2.4f;
                if (back < 3.5f) break;
                float fz = z + (i % 2 == 0 ? 0.6f : -0.6f) * s;
                square(m, back, 0.03f, fz, 0.42f * s, 0.14f * s, INK, 0, out);
                float age = clamp((go * r - i * 1.0f) / (r * 0.7f)) * clamp((t - born - 3) / 12);
                if (i < 4) dust(m, back, 0.4f, fz, (0.6f + i * 0.35f) * s, 0.75f * (1 - i / 5f) * (1 - smooth((t - born - 14) / 14)), k * 9 + i, t, 0);
            }
            if (f < 1) for (int i = 0; i < 2; i++) { float zz = z + (i == 0 ? 1.7f : -1.7f) * s; m.point(Math.max(2.5f, x - 7), 2.2f * s, zz, 0.02f, alpha(PALE, 0)); m.point(x - 0.6f, 2.6f * s, zz, 0.16f * s, alpha(PALE, 0.85f * run)); m.ribbon(RIBBON, false, 1, -t * 0.15f); }
            float land = clamp((t - born - 19) / 10);
            if (land > 0 && land < 1) {
                crack(m, x + 1.4f * s, 0.05f, z, 3.0f * s, 8, k + 20, ease(land * 3), out);
                rubble(m, x + 1.2f * s, 0.3f, z, 3.0f * s, 1.5f, 0.55f * s, land, k == 0 ? 12 : 6, k * 13, 0);
                dust(m, x + 1.4f * s, 0.6f, z, (0.8f + 2.0f * land) * s, 0.85f * (1 - land), k + 70, t, 0);
            }
            if (crumble > 0) rubble(m, x, 2.0f * s, z, 2.4f, 0.8f, 0.7f * s, crumble * 0.9f, 7, k + 31, 0);
        }
        rubble(m, 5.5f, 0.2f, 0, 2.8f, 1.5f, 0.45f, t / 16f, 8, 41, 0);
    }

    // ------------------------------------------------------------------ bursts
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        if (dur > 15 && dur < 17 && spell != 11) { seal(m, -1, t, dur, clamp(p * 1.6f)); return true; }      // the cast mark every page sends
        switch (spell) {
            case 0 -> boltHit(m, t, dur, p);
            case 5 -> { if (dur < 15) parry(m, t, dur); else if (dur > 19 && dur < 21) boltHit(m, t, dur, p); else sentinel(m, t, dur, p); }      // 14 a shot turned back, 20 the hammer
            case 7 -> pebbleHit(m, t, dur, p);
            case 11 -> pillars(m, t, dur, p);
            case 12 -> landing(m, t, dur, p);
            default -> { return false; }
        }
        return true;
    }

    /** The bolt breaks into cut blocks, a chiselled keystone is struck up out of it and four leaning stones clamp the feet: the slow. */
    private void boltHit(MagicMesh m, float t, float dur, float p) {
        float h = t / dur, o = ease(t / 6), left = 1 - smooth((h - 0.65f) / 0.35f), big = Math.max(1, p * 1.7f);
        for (int i = 0, n = m.some(18, 10); i < n; i++) {
            float a = i * 2.39996f, up = -0.3f + 1.4f * rnd(i, 3), d = (0.6f + 2.2f * rnd(i, 5)) * o * big;
            toss(m, i % 4 == 0 ? CARVED : i % 2 == 0 ? BRICK : CHIP, cos(a) * d, up * d * 0.9f + 0.3f - 1.6f * h * h, sin(a) * d, 0.85f * big * (1 - 0.55f * h), h * 8 + i, i, h * 6, left);
        }
        float pop = ease(t / 7), y = 0.4f + 2.3f * pop * big - 1.4f * smooth((t - 9) / 8);      // the keystone struck out of it, high over the head
        toss(m, CARVED, 0, y, 0, 1.3f * big * (1 - smooth((h - 0.6f) / 0.4f)), t * 0.2f, t * 0.35f, PI / 4, left);
        for (int i = 0; i < 4; i++) {                                      // the clamping stones
            float a = i * PI / 2 + PI / 4, d = 1.7f * big - 0.6f * ease((t - 4) / 5), up = ease((t - 2) / 4) * (1 - smooth((h - 0.75f) / 0.25f));
            rise(m, TABLET, cos(a) * d, -1, sin(a) * d, 1.05f * big, (float) Math.atan2(-cos(a), -sin(a)), 0.34f, 0, up, 33, 1);
        }
        square(m, 0, -0.96f, 0, 2.4f * o * big, 0.16f, INK, PI / 4, left); square(m, 0, -0.95f, 0, 1.8f * o * big, 0.09f, RUNE, 0, left);
        dust(m, 0, 0, 0, (0.7f + 1.6f * o) * big, 0.75f * (1 - h), 4, t, -1);
    }

    /** The pebble flies apart: sharp splinters of stone stand out of the hit for a moment and chips scatter. */
    private void parry(MagicMesh m, float t, float dur) {
        float h = t / dur, o = ease(t / 6), left = 1 - smooth((h - 0.6f) / 0.4f);
        for (int i = 0, n = m.some(8, 5); i < n; i++) { float a = i * 2 * PI / n, d = 0.3f + 1.0f * o; toss(m, i % 2 == 0 ? CHIP : PEBBLE, cos(a) * d, (rnd(i, 3) - 0.3f) * d, sin(a) * d, 0.55f * (1 - 0.5f * h), h * 8, i, h * 5, left); }
        square(m, 0, 0, 0, 0.3f + 0.8f * o, 0.07f, RUNE, PI / 4 + h, left);
    }

    private void pebbleHit(MagicMesh m, float t, float dur, float p) {
        float h = t / dur, o = ease(t / 4), left = 1 - smooth((h - 0.6f) / 0.4f), w = 1 - smooth((t - 6) / 8);
        for (int i = 0; i < 9; i++) {                                      // splinters pointing out of the blow
            float a = i * 2.39996f, up = -0.2f + 1.1f * rnd(i, 8), dx = cos(a), dz = sin(a), in = 0.25f + 0.9f * o, q = (0.9f + 0.8f * rnd(i, 2)) * o;
            if (w > 0.05f) point3(m, dx * in, up * in, dz * in, dx * q, up * q, dz * q, 0.19f * w, 0.25f, 0.6f, 0.8f, 4, i, i % 2 == 0 ? DEEPS : GREY, PALE, w);
        }
        for (int i = 0, n = m.some(10, 6); i < n; i++) {
            float a = i * 2.39996f + 1, d = (0.7f + 1.8f * rnd(i, 5)) * ease(t / 7);
            toss(m, i % 3 == 0 ? PEBBLE : CHIP, cos(a) * d, (rnd(i, 3) - 0.2f) * d - 1.6f * h * h, sin(a) * d, 0.72f * (1 - 0.5f * h), h * 9 + i, i, h * 6, left);
        }
        dust(m, 0, 0, 0, 0.6f + 1.0f * o, 0.8f * (1 - h), 6, t, -1);
        square(m, 0, -0.96f, 0, 1.5f * o, 0.09f, GREY, h, left);
    }

    /** Stone Sentinel taking form (22 ticks) or an earlier one falling (26): blocks wheel in over a chiselled plinth, a great tower shield and crossed hammers flare above. */
    private void sentinel(MagicMesh m, float t, float dur, float p) {
        float h = t / dur, s = clamp(p * 0.8f) + 0.15f, left = 1 - smooth((h - 0.75f) / 0.25f);
        if (dur > 24) {                                                    // the old one goes back to rubble
            rubble(m, 0, 0.6f, 0, 3.0f, 1.1f, 0.85f, h * 0.95f, 16, 5, -1); crack(m, 0, -0.97f, 0, 2.6f, 9, 2, ease(t / 5), left);
            for (int i = 0; i < 4; i++) dust(m, cos(i * PI / 2) * 0.9f, -0.3f, sin(i * PI / 2) * 0.9f, 0.8f + 1.8f * h, 0.85f * (1 - h), i, t, -1);
            return;
        }
        for (int i = 0; i < 4; i++) {                                      // the four corner stacks that shoot up and close on it
            float a = i * PI / 2 + PI / 4, d = 1.3f + 1.4f * (1 - ease(t / 7)), up = ease((t - i) / 5) * (1 - smooth((h - 0.7f) / 0.3f));
            rise(m, SLAB, cos(a) * d * s * 1.3f, -1, sin(a) * d * s * 1.3f, 0.85f * s, (float) Math.atan2(cos(a), sin(a)), -0.12f, 0, up, 42, left);
        }
        for (int i = 0, n = m.some(14, 8); i < n; i++) {                   // the courses that wheel in to build it
            float f = clamp((t - i * 0.5f) / 9), a = i * 2.4f + (1 - f) * 3.5f, d = 2.8f * (1 - ease(f)) + 0.45f, y = -0.7f + (i % 7) * 0.45f * s + (1 - f) * 0.8f;
            if (t > i * 0.5f && f < 1) toss(m, i % 3 == 0 ? CARVED : i % 3 == 1 ? BRICK : MOSSB, cos(a) * d, y, sin(a) * d, 0.75f * s, a, a * 0.5f, f * 3, 1);
        }
        float c = ease((t - 5) / 5), y = 2.2f * s - 0.3f + 0.9f * c, big = 1.5f * s;
        if (t > 5) {                                                       // the crest, facing the caster
            PaintFigure.rest(); PaintFigure.bend(0, 0, 0, 0.75f); HAMMER.draw(m, 0.3f, y + 0.75f * big, 0, big * c / 16, -PI / 2, 0, -99, 99, 0.1f, alpha(WHITE, left));
            PaintFigure.rest(); PaintFigure.bend(0, 0, 0, -0.75f); HAMMER.draw(m, 0.25f, y + 0.75f * big, 0, big * c / 16, -PI / 2, 0, -99, 99, 0.1f, alpha(WHITE, left));
            put(m, SHIELD, -0.1f, y, 0, big * c, -PI / 2, 0, left);
            float ray = clamp((t - 9) / 9);
            if (ray < 1) for (int i = 0; i < 8; i++) { float a = i * PI / 4 + PI / 8, q0 = 1.2f * big + 1.0f * ray, q1 = q0 + 0.8f * (1 - ray); toss(m, CHIP, 0.3f, y + 0.8f * big + sin(a) * q1, cos(a) * q1, 0.5f * (1 - ray), ray * 4, i, ray * 3, 1); rune(m, 0.3f, y + 0.8f * big + sin(a) * q0 * 0.8f, cos(a) * q0 * 0.8f, 0.3f, y + 0.8f * big + sin(a) * q1 * 0.9f, cos(a) * q1 * 0.9f, 0.06f * (1 - ray), 1 - ray); }
        }
        float o = ease(t / 9);
        square(m, 0, -0.96f, 0, 2.3f * o * s, 0.13f, INK, 0, left); square(m, 0, -0.94f, 0, 1.9f * o * s, 0.08f, RUNE, PI / 4, left);
        dust(m, 0, -0.55f, 0, 1.0f + 1.8f * h, 0.55f * (1 - h), 12, t, -1);
    }

    /** Pillar Burst: a great column shoots up where you aimed, six more round it, the floor splitting; they break down again. */
    private void pillars(MagicMesh m, float t, float dur, float p) {
        if (dur < 17) { seal(m, -1, t, dur, 1); return; }
        float h = t / dur, end = smooth((t - dur + 10) / 10), left = 1 - smooth((end - 0.5f) / 0.5f), reach = 3.0f * p;
        crack(m, 0, -0.97f, 0, reach * 1.25f, 12, 9, ease(t / 4), left);
        square(m, 0, -0.95f, 0, reach * ease(t / 6), 0.14f, PALE, PI / 4, 1 - smooth(h * 1.8f));
        for (int i = 0; i < 7; i++) {
            float a = i * PI / 3 + 0.5f, d = i == 6 ? 0 : reach * (i % 2 == 0 ? 0.92f : 0.7f), born = i == 6 ? 0 : 1 + i * 0.55f, x = cos(a) * d, z = sin(a) * d;
            if (t < born) continue;
            float up = ease((t - born) / 4) * (1 + 0.1f * sin(PI * clamp((t - born - 3) / 6))) * (1 - 0.9f * end), s = i == 6 ? 1.2f : i % 2 == 0 ? 0.82f : 0.64f;
            rise(m, PILLAR, x, -1, z, s, a, i == 6 ? 0 : 0.08f, (rnd(i, 4) - 0.5f) * 0.16f, up, 67, left);
            float d2 = clamp((t - born) / 11);
            if (d2 < 1) dust(m, x, -0.65f, z, 0.5f + 1.3f * d2, 0.9f * (1 - d2), i, t, -1);
            if (t - born < 9 && i % 2 == 0) { m.point(x + 0.9f * s, -1, z, 0.16f, alpha(PALE, 0.85f * (1 - (t - born) / 9))); m.point(x + 0.9f * s, -1 + 4.5f * s * up + 0.8f, z, 0.01f, alpha(PALE, 0)); m.ribbon(RIBBON, false, 1, 0); }
        }
        rubble(m, 0, -0.6f, 0, reach * 1.2f, 2.4f, 0.55f, t / 20f, 14, 3, -1);
        if (end > 0) rubble(m, 0, 0.8f, 0, reach, 0.5f, 0.6f, end * 0.9f, 12, 17, -1);
    }

    /** Boulder Drop landing: the keystone buries itself, splits and throws up a ring of heaved flags. The smaller impact after it is its dust. */
    private void landing(MagicMesh m, float t, float dur, float p) {
        float h = t / dur, left = 1 - smooth((h - 0.7f) / 0.3f);
        if (dur < 22) { for (int i = 0; i < 5; i++) dust(m, cos(i * 1.26f) * 2.8f, -0.5f, sin(i * 1.26f) * 2.8f, 0.9f + 1.5f * h, 0.85f * (1 - h), i + 20, t, -1); rubble(m, 0, -0.4f, 0, 3.6f, 1.8f, 0.45f, h * 0.95f, 8, 53, -1); return; }
        float reach = 3.0f * p, o = ease(t / 7), split = smooth((t - 9) / 6);
        if (split < 1) { PaintFigure.rest(); PaintFigure.bend(0, 0.25f, 0.6f, 0.3f); BOULDER.draw(m, 0, 0.25f - 0.6f * ease(t / 3), 0, 1.18f / 16, 0, 0, -99, 99, 0.1f, alpha(WHITE, 1 - split)); }
        if (t > 9) rubble(m, 0, 0, 0, reach * 0.9f, 1.3f, 1.0f, (t - 9) / (dur - 9), 12, 11, -1);
        for (int i = 0, n = m.some(10, 8); i < n; i++) {                   // the floor heaves up round it
            float a = i * 2 * PI / n + 0.2f, d = reach * o;
            rise(m, SLAB, cos(a) * d, -1.15f, sin(a) * d, 0.7f, (float) Math.atan2(cos(a), sin(a)), 0.75f, (rnd(i, 1) - 0.5f) * 0.5f, ease(t / 4) * (1 - smooth((h - 0.6f) / 0.4f)), 30, left);
            dust(m, cos(a) * reach * (0.6f + 0.7f * o), -0.6f, sin(a) * reach * (0.6f + 0.7f * o), 0.6f + 1.2f * o, 0.8f * (1 - h), i, t, -1);
        }
        crack(m, 0, -0.97f, 0, reach * 1.35f, 12, 21, ease(t / 3), left);
        square(m, 0, -0.95f, 0, reach * 1.3f * o, 0.22f * (1 - h), PALE, PI / 4, 1 - smooth(h * 2)); square(m, 0, -0.93f, 0, reach * 1.1f * o, 0.14f * (1 - h), RUNE, 0, 1 - smooth(h * 1.6f));
        rubble(m, 0, -0.5f, 0, reach * 1.25f, 2.6f, 0.55f, t / 18f, 14, 29, -1);
    }
    /** Ultimate, Monolith Rain: every place is marked with a mason's square and cut blocks gather high above (0..160); the monoliths drop and strike at 170, stand, then break. */
    private void monoliths(MagicMesh m, float t, float dur, float r) {
        float end = clamp((t - 196) / (dur - 198)), left = 1 - smooth((end - 0.55f) / 0.45f), mark = 1 - smooth((t - 176) / 20);
        square(m, 0, 0.03f, 0, r * 0.75f * ease(t / 30), 0.16f, PALE, t * 0.006f, mark); square(m, 0, 0.05f, 0, r * 0.62f * ease(t / 30), 0.09f, RUNE, -t * 0.01f, mark);
        for (int i = 0; i < 11; i++) {
            boolean outer = i >= 4; float a = outer ? (i - 4) * 2 * PI / 7 + 0.45f : i * PI / 2 + PI / 4, d = r * (outer ? 0.86f : 0.42f), x = cos(a) * d, z = sin(a) * d, s = outer ? 1.6f : 2.3f;
            float born = 8 + i * 9, g = ease((t - born) / 10), at = 162 + (outer ? 3 : 0) + i % 3, drop = clamp((t - at) / 6), y = 0.0f + 26 * (1 - drop * drop), hit = t - at - 6;
            square(m, x, 0.06f + i * 0.001f, z, 1.5f * g, 0.14f, INK, a, mark); square(m, x, 0.09f + i * 0.001f, z, 1.1f * g, 0.07f, RUNE, a + t * 0.05f, mark);
            if (t < at) { float high = 9 + 2 * sin(i * 2.1f + t * 0.05f); toss(m, i % 2 == 0 ? CARVED : RUNEB, x, high * g, z, 2.2f * g * (1 + 0.4f * smooth((t - 120) / 40)), t * 0.04f + i, t * 0.06f, i, 1); toss(m, BRICK, x + cos(t * 0.12f + i) * 1.4f, high * g - 0.8f, z + sin(t * 0.12f + i) * 1.4f, 1.1f * g, t * 0.1f, i, t * 0.07f, 1);
                rune(m, x, 0.1f, z, x, 1.5f + 2.5f * smooth((t - 100) / 60), z, 0.05f, g * 0.8f); }
            if (t < at || left < 0.03f) continue;
            if (hit <= 0) put(m, PILLAR, x, y - 0.6f, z, s, a, (rnd(i, 7) - 0.5f) * 0.18f, 1); else rise(m, PILLAR, x, 0, z, s, a, (rnd(i, 7) - 0.5f) * 0.18f, (rnd(i, 4) - 0.5f) * 0.14f, 1 - smooth(end * 1.2f - rnd(i, 8) * 0.2f), 67, 1);
            if (hit > 0) { crack(m, x, 0.04f, z, 3.2f, 7, i, ease(hit / 4), left); dust(m, x, 0.4f, z, 1.0f + hit * 0.12f, clamp(1 - hit / 22), i + 40, t, 0); rubble(m, x, 0.3f, z, 3.0f, 2.0f, 0.55f, hit / 22, 5, i * 3, 0); }
            if (end > 0) rubble(m, x, 1.5f * s * (1 - end), z, 2.6f, 1.4f, 1.0f, end, 5, i + 60, 0);
        }
    }
}
