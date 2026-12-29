package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSoft.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Sandstone Magic: cut yellow stone in layered bands and chiselled reliefs, desert temple inlays of orange and blue. */
final class SandstoneSpells extends MagicArt {
    private static final String[] PAGES = {"attribute_bolt", "attribute_cut", "attribute_field", "attribute_domain", "attribute_guard", "sandstone_prison", "sandstone_slabs", "sandstone_sphinx",
        "grit_slash", "sandstone_hurl", "sandstone_leap", "rock_fall", "sandstone_shell", "quarry_sweep", "rock_storm", "ultimate_sandstone"};
    private static final int KIT = picture("magic_kit_sandstone"), GRAIN = picture("magic_own_sandstone");
    private static final PaintFigure BLOCK = fig("block"), CUBE = fig("cube"), CHUNK = fig("chunk"), STELE = fig("stele"), DART = fig("dart"), DRUM = fig("drum"), CAPITAL = fig("capital"), PYLON = fig("pylon"),
        OBELISK = fig("obelisk"), WALL = fig("wall"), CELL = fig("cell"), LID = fig("lid"), TILE = fig("tile"), SUN = fig("tile_sun"), TEMPLE = fig("tile_temple"), QUARRY = fig("quarry"),
        PLATE = fig("plate"), BAND = fig("band"), TASSET = fig("tasset"), PAULDRON = fig("pauldron"), SHELL = fig("shellseg");
    private static PaintFigure fig(String name) { return new PaintFigure("sandstone_" + name, KIT); }

    private static final int WHITE = 0xFFFFFFFF, DARK = 0xFF6E4A22, OCHRE = 0xFFBE8C48, TAN = 0xFFE0BE78, PALE = 0xFFFFEFBE, GOLD = 0xFFFFC23C, BLUE = 0xFF3F7FD6, ORANGE = 0xFFD86E2A,
        DUSTD = 0xFFA5814C, DUSTL = 0xFFEFD9A2;

    @Override String[] pages() { return PAGES; }
    @Override float blow(int spell, float dur) { return spell == 15 && dur > 180 + 20 ? 180 : -1; }
    static float dark(float t, float hit, float most) { float e = t - hit; return e < 0 || e > 8 ? 0 : most * smooth(e / 1.2f) * (1 - smooth((e - 2.5f) / 5.5f)); }

    // ------------------------------------------------------------------ parts
    /** A figure with its foot (or, for the loose stones, its middle) at x y z; {@code s} blocks for 16 pixels; {@code left} below 1 crumbles it pixel by pixel. */
    private static void put(MagicMesh m, PaintFigure f, float x, float y, float z, float s, float yaw, float tip, float left) {
        if (s < 0.03f || left < 0.03f) return;
        PaintFigure.rest(); f.draw(m, x, y, z, s / 16, yaw, tip, -99, 99, 0.1f, alpha(WHITE, left));
    }

    /** A loose stone that tumbles about its middle. */
    private static void toss(MagicMesh m, PaintFigure f, float x, float y, float z, float s, float rx, float ry, float rz, float left) {
        if (s < 0.03f || left < 0.03f) return;
        float ex = x - m.eye(0), ey = y - m.eye(1), ez = z - m.eye(2); s *= smooth(((float) Math.sqrt(ex * ex + ey * ey + ez * ez) - 2.6f) / 2.8f); if (s < 0.03f) return;      // nothing tumbles in the face, it grows as it leaves
        PaintFigure.rest(); PaintFigure.bend(0, rx, ry, rz); f.draw(m, x, y, z, s / 16, 0, 0, -99, 99, 0.1f, alpha(WHITE, left));
    }

    /** A standing figure that pushes up out of the ground: {@code up} 0..1 how much of its {@code high} pixels is out. */
    private static void rise(MagicMesh m, PaintFigure f, float x, float ground, float z, float s, float yaw, float tip, float up, float high, float left) {
        if (up < 0.02f || s < 0.03f || left < 0.03f) return;
        float sunk = (1 - up) * high * s / 16;
        PaintFigure.rest(); f.draw(m, x, ground - sunk, z, s / 16, yaw, tip, sunk - 0.02f, 99, 0.05f, alpha(WHITE, left));
    }

    /** A flat square frame lying on the ground: the plan of a temple. */
    private static void square(MagicMesh m, float x, float y, float z, float half, float wide, int colour, float turn, float left) {
        if (half < 0.05f || left < 0.04f) return;
        float in = Math.max(0, half - wide) * 1.41421f, out = half * 1.41421f;
        for (int i = 0; i < 4; i++) {
            float a = turn + i * PI / 2 + PI / 4, b = a + PI / 2; int c = alpha(i % 2 == 0 ? colour : blend(colour, DARK, 0.18f), left);
            m.node(x + cos(a) * in, y, z + sin(a) * in, 0.4f, 0.4f, c); m.node(x + cos(a) * out, y, z + sin(a) * out, 0.4f, 0.4f, c);
            m.node(x + cos(b) * in, y, z + sin(b) * in, 0.4f, 0.4f, c); m.node(x + cos(b) * out, y, z + sin(b) * out, 0.4f, 0.4f, c);
            m.net(MOON, false, 2);
        }
    }

    /** The same standing across the line of flight. */
    private static void gate(MagicMesh m, float x, float y, float z, float half, float wide, int colour, float turn, float left) {
        if (half < 0.05f || left < 0.04f) return;
        float in = Math.max(0, half - wide) * 1.41421f, out = half * 1.41421f;
        for (int i = 0; i < 4; i++) {
            float a = turn + i * PI / 2 + PI / 4, b = a + PI / 2; int c = alpha(i % 2 == 0 ? colour : blend(colour, DARK, 0.3f), left);
            m.node(x, y + sin(a) * in, z + cos(a) * in, 0.4f, 0.4f, c); m.node(x, y + sin(a) * out, z + cos(a) * out, 0.4f, 0.4f, c);
            m.node(x, y + sin(b) * in, z + cos(b) * in, 0.4f, 0.4f, c); m.node(x, y + sin(b) * out, z + cos(b) * out, 0.4f, 0.4f, c);
            m.net(MOON, false, 2);
        }
    }

    /** A flat quad on the ground between two points, {@code w} half wide: cracks and grooves. */
    private static void strip(MagicMesh m, float x0, float z0, float x1, float z1, float y, float w, int colour, float left) {
        float dx = x1 - x0, dz = z1 - z0, l = Math.max(1e-4f, len(dx, 0, dz)), sx = -dz / l * w, sz = dx / l * w; int c = alpha(colour, left);
        m.node(x0 - sx, y, z0 - sz, 0.4f, 0.4f, c); m.node(x0 + sx, y, z0 + sz, 0.4f, 0.4f, c); m.node(x1 - sx * 0.3f, y, z1 - sz * 0.3f, 0.4f, 0.4f, c); m.node(x1 + sx * 0.3f, y, z1 + sz * 0.3f, 0.4f, 0.4f, c); m.net(MOON, false, 2);
    }

    /** A ribbon of grit through the first n points of X, Y, Z with half widths W; it thins to nothing at the tail (point 0). */
    private static void stream(MagicMesh m, int n, int tail, int head, float thick, float scroll) {
        if (thick < 0.03f) return;
        float len = 0;
        for (int i = 1; i < n; i++) len += len(X[i] - X[i - 1], Y[i] - Y[i - 1], Z[i] - Z[i - 1]);
        for (int i = 0; i < n; i++) { float f = i / (n - 1f); m.point(X[i], Y[i], Z[i], W[i], alpha(blend(tail, head, f), thick * Math.min(1, 0.35f + f * 1.4f))); }
        m.ribbon(GRAIN, false, Math.max(0.5f, len * 0.22f), scroll);
    }

    /** A straight jet of grit from a foot towards dx dy dz, sagging by {@code sag} at its end. */
    private static void jet(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float wide, float sag, float thick, float scroll) {
        for (int k = 0; k < 6; k++) { float f = k / 5f; X[k] = x + dx * f; Y[k] = y + dy * f - sag * f * f; Z[k] = z + dz * f; W[k] = wide * (0.25f + 0.75f * f); }
        stream(m, 6, TAN, PALE, thick, scroll);
    }

    /** A band of grit that runs round the upright axis: from angle a0 over {@code sweep} radians, {@code high} up and climbing by {@code climb}. */
    private static void whirl(MagicMesh m, float x, float y, float z, float r, float a0, float sweep, float climb, float wide, int tail, int head, float thick, float scroll) {
        for (int k = 0; k < 14; k++) { float f = k / 13f, a = a0 + sweep * f; X[k] = x + cos(a) * r; Y[k] = y + climb * f; Z[k] = z + sin(a) * r; W[k] = wide * (0.3f + 0.7f * sin(PI * (0.15f + 0.75f * f))); }
        stream(m, 14, tail, head, thick, scroll);
    }

    private static void dust(MagicMesh m, float x, float y, float z, float r, float thick, int seed, float t, float ground) {
        floor = ground; puff(m, x, y, z, r, DUSTD, DUSTL, thick, seed, t); floor = AIR;
    }

    /** Broken stones thrown out of a blow: {@code h} 0..1 their life. */
    private static void rubble(MagicMesh m, float x, float y, float z, float reach, float high, float size, float h, int many, int salt, float ground) {
        if (h <= 0 || h >= 1) return;
        float left = 1 - smooth((h - 0.65f) / 0.35f);
        for (int i = 0, n = m.some(many, many / 2); i < n; i++) {
            float a = i * 2.39996f + salt, v = 0.45f + 0.75f * rnd(i + salt, 3), d = reach * v * ease(h * 1.3f), py = Math.max(ground + 0.1f, y + high * (0.5f + rnd(i + salt, 5)) * h * 3.6f * (1 - h));
            toss(m, i % 3 == 0 ? CUBE : CHUNK, x + cos(a) * d, py, z + sin(a) * d, size * (0.6f + 0.8f * rnd(i, salt + 2)), h * 7 * v, i, h * 5, left);
        }
    }

    /** The seal under the caster's feet as a page is cast: two squares turned against each other, a small sun between. */
    private static void seal(MagicMesh m, float y, float r, float t, float dur) {
        float g = ease(t / 4), left = 1 - smooth((t - dur + 5) / 5);
        square(m, 0, y + 0.03f, 0, r * g, 0.13f * r, ORANGE, t * 0.06f, left); square(m, 0, y + 0.04f, 0, r * g, 0.13f * r, TAN, PI / 4 - t * 0.06f, left);
        square(m, 0, y + 0.05f, 0, 0.55f * r * g, 0.1f * r, BLUE, PI / 4 + t * 0.1f, left); square(m, 0, y + 0.06f, 0, 0.3f * r * g, 0.3f * r * g, GOLD, -t * 0.1f, left);
        for (int i = 0, n = m.some(4, 4); i < n; i++) { float a = i * PI / 2 + t * 0.06f, k = clamp(t / dur); toss(m, CUBE, cos(a) * r, y + 0.1f + 0.9f * k, sin(a) * r, 0.2f * (1 - k), t * 0.3f, a, t * 0.2f, left); }
    }

    // ------------------------------------------------------------------ casts
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        switch (spell) {
            case 0 -> bolt(m, t, dur, len, p);
            case 5 -> prison(m, t, dur, len);
            case 8 -> { if (len > 2) slash(m, t, dur, len); }      // the seal of the cast comes this way too, straight up from the feet: nothing for it
            case 9 -> hurl(m, t, dur, len, p);
            default -> { return false; }
        }
        return true;
    }

    /** Sandstone Bolt: a little banded obelisk with a gold point drills through the air inside a turning square of grit. */
    private void bolt(MagicMesh m, float t, float dur, float len, float p) {
        float f = clamp(t / dur), x = 1.6f + (len - 1.6f) * f, s = p * 1.35f * (0.5f + 0.5f * ease(t / 2.5f)), left = 1 - smooth((t - dur + 2) / 2);
        if (t < 7) { float k = t / 7; gate(m, 1.8f, 0, 0, 0.5f + 1.5f * ease(k), 0.22f * (1 - k), ORANGE, k * 1.2f, 1 - k * k); gate(m, 2.1f, 0, 0, 0.35f + 1.05f * ease(k), 0.18f * (1 - k), PALE, PI / 4 - k, 1 - k * k);
            for (int i = 0, n = m.some(8, 4); i < n; i++) { float a = i * TAU / n + 0.3f, d = 0.5f + 1.3f * ease(k); toss(m, CUBE, 1.8f, sin(a) * d, cos(a) * d, 0.28f * (1 - k), a + k * 6, i, k * 8, 1); } }
        PaintFigure.rest(); PaintFigure.bend(0, 0, 0, t * 0.7f); DART.draw(m, x, 0, 0, s / 16, PI / 2, 0, -99, 99, 0.1f, alpha(WHITE, left));
        for (int i = 0; i < 4; i++) { float a = i * PI / 2 - t * 0.55f, q = 1.15f * p; toss(m, CUBE, x - 0.5f * s, sin(a) * q, cos(a) * q, 0.34f * p, a, t * 0.4f, a, left); }
        for (int i = 0; i < 2; i++) gate(m, x - 0.6f * s, 0, 0, 1.15f * p, 0.1f, i == 0 ? TAN : ORANGE, t * 0.4f + i * PI / 4, left);
        float wing = sin(PI * clamp(f * 0.92f + 0.08f));
        for (int e = -1; e <= 1; e += 2) {                                                               // two lesser points fly wide of it and close on the mark
            float wx = Math.max(1.6f, x - 0.9f), wz = e * 1.9f * wing * p, wy = 0.25f * wing;
            PaintFigure.rest(); PaintFigure.bend(0, 0, 0, -e * t * 0.9f); DART.draw(m, wx, wy, wz, s * 0.55f / 16, PI / 2 - e * 0.45f * cos(PI * f) * wing, 0, -99, 99, 0.1f, alpha(WHITE, left));
            float back = Math.max(1.4f, wx - 2.6f);
            if (wx - back > 0.3f) { for (int k = 0; k < 6; k++) { float g = k / 5f, q = back + (wx - 0.5f - back) * g, fq = clamp((q - 0.9f) / Math.max(1, len - 0.9f)); X[k] = q; Y[k] = wy * g; Z[k] = e * 1.9f * sin(PI * clamp(fq * 0.92f + 0.08f)) * p; W[k] = 0.05f + 0.22f * g; } stream(m, 6, OCHRE, PALE, left, t * 0.2f); }
        }
        float tail = Math.max(1.3f, x - 6.5f);
        if (x - tail < 0.3f) return;
        for (int side = 0; side < 2; side++) {
            for (int k = 0; k < 10; k++) { float g = k / 9f, q = tail + (x - 0.9f - tail) * g, a = q * 0.9f - t * 0.55f + side * PI; X[k] = q; Y[k] = sin(a) * 1.15f * p * (1.3f - 0.6f * g); Z[k] = cos(a) * 1.15f * p * (1.3f - 0.6f * g); W[k] = 0.1f + 0.36f * p * g; }
            stream(m, 10, OCHRE, PALE, left, t * 0.14f);
        }
        for (int k = 1; k <= 2; k++) { float q = x - k * 2.4f; if (q > 1.6f) gate(m, q, 0, 0, 1.15f * p * (1 + 0.2f * k), 0.1f, k == 1 ? TAN : ORANGE, t * 0.3f + k, left * (1 - 0.3f * k)); }
    }

    /** Variable Hardness Prison: a carved block leaves the grimoire, breaks into grit, pours onto the foe and sets into a cell that squeezes tighter. */
    private void prison(MagicMesh m, float t, float dur, float len) {
        if (t < 10) {                                                                                  // the block, off the shoulder, and its grit on the way
            float fly = ease(t / 10), bx = 1.9f + (len - 1.9f) * fly * fly, bz = 2.0f * (1 - fly), by = 0.25f + 1.7f * sin(PI * fly);
            toss(m, BLOCK, bx, by, bz, 1.8f * ease(t / 3), 0.12f, t * 0.22f, 0.1f, 1 - smooth((t - 5) / 5));
            if (t < 6) square(m, bx, by - 0.9f, bz, 1.2f, 0.12f, ORANGE, t * 0.2f, 1 - t / 6);
        }
        if (t > 3 && t < 16) for (int s = 0; s < 3; s++) {
            float head = ease((t - 3) / 9), tail = ease((t - 7) / 9);
            for (int k = 0; k < 10; k++) { float g = tail + (head - tail) * k / 9f, a = s * TAU / 3 + g * 7; X[k] = 1.9f + (len - 1.9f) * g; Y[k] = 0.25f + 1.7f * sin(PI * g) + sin(a) * 0.55f * (1 - g * 0.5f); Z[k] = 2.0f * (1 - g) + cos(a) * 0.55f; W[k] = 0.32f * (0.4f + sin(PI * k / 9f)); }
            stream(m, 10, OCHRE, PALE, 1, t * 0.2f + s * 0.3f);
        }
    }

    /** The cell itself on its ground {@code G}, {@code k} = the scale of the cage it stands for; it crumbles in its last sixteen ticks, when the hold is over. */
    private void cell(MagicMesh m, float t, float dur, float k, float G) {
        float form = smooth((t - 9) / 5), gone = clamp((t - dur + 16) / 16);
        if (form <= 0) return;
        float age = t - 14, pulse = age < 0 ? 0 : frac(age / 10), squeeze = age < 0 || gone > 0 ? 0 : (1 - smooth(pulse * 3)), s = 1.05f * k * (1 - 0.045f * squeeze);
        float open = (1 - form) * 2.2f + 1.5f * gone * gone, half = 14.6f * s / 16 + open, sink = 2.4f * k * gone * gone;
        for (int i = 0; i < 4; i++) {
            float a = i * PI / 2, x = sin(a) * half, z = cos(a) * half;
            rise(m, CELL, x, G - sink * (0.5f + 0.5f * rnd(i, 3)), z, s, a, -0.5f * gone, 1, 36, 1 - smooth((gone - 0.55f) / 0.45f));
        }
        float roof = G + 36 * s / 16 + (1 - smooth((t - 10) / 4)) * 2.2f - 2.1f * k * gone * gone;
        put(m, LID, 0, roof - 0.02f, 0, s, 0, 0.25f * gone, 1 - smooth((gone - 0.5f) / 0.5f));
        square(m, 0, G + 0.03f, 0, 1.95f * k * form * (1 - 0.3f * gone), 0.14f, ORANGE, 0, 1 - gone);
        square(m, 0, G + 0.04f, 0, 1.95f * k * form * (1 - 0.3f * gone), 0.1f, BLUE, PI / 4, 1 - gone);
        for (int i = 0; i < 4; i++) {                                                                  // the four jaws of the temple: they stand off and bite inwards with every pulse
            float a = i * PI / 2 + PI / 4, q = (2.35f - 0.45f * squeeze + 0.8f * gone) * k;
            rise(m, PYLON, sin(a) * q, G - 3.6f * k * gone * gone, cos(a) * q, 0.92f * k, a + PI, 0.1f + 0.14f * squeeze - 0.6f * gone, ease((t - 11 - i) / 6), 55, 1 - smooth((gone - 0.55f) / 0.45f));
            if (squeeze > 0.05f) strip(m, sin(a) * q, cos(a) * q, 0, 0, G + 0.02f, 0.2f, GOLD, squeeze);
        }
        if (age >= 0 && gone <= 0) {                                                                   // the stone hardens in pulses: gold seams climb it and close in
            float up = G + 0.15f + 2.3f * k * ease(pulse), a = 1 - smooth((pulse - 0.6f) / 0.4f);
            square(m, 0, up, 0, 17.6f / 16 * s + 0.03f, 0.1f, GOLD, 0, a);
            square(m, 0, G + 0.06f, 0, (1.2f + 1.4f * (1 - ease(pulse))) * k, 0.1f, GOLD, 0, 0.9f * ease(pulse * 2) * a);
            for (int i = 0; i < 4; i++) {                                                              // grit runs off the roof, and chips burst from the corners
                float c = i * PI / 2 + PI / 4, cx = cos(c) * 1.45f * s, cz = sin(c) * 1.45f * s;
                jet(m, cos(c) * 1.05f * k, roof, sin(c) * 1.05f * k, cos(c) * 0.55f, -0.4f, sin(c) * 0.55f, 0.2f, roof - G - 0.5f, 0.85f, -t * 0.13f + i);
                if (pulse < 0.5f) toss(m, CHUNK, cx + cos(c) * pulse, G + 1.1f + 0.5f * pulse - 2 * pulse * pulse, cz + sin(c) * pulse, 0.3f * (1 - pulse * 2), t * 0.4f, i, t, 1);
            }
        }
        if (t < 24) rubble(m, 0, G + 0.2f, 0, 2.2f, 0.6f, 0.32f, (t - 13) / 11, 9, 4, G);
        if (gone > 0) { rubble(m, 0, G + 1.2f, 0, 2.4f, 0.4f, 0.55f, gone, 12, 9, G); for (int i = 0, n = m.some(6, 3); i < n; i++) { float a = i * TAU / n; dust(m, cos(a) * (1 + gone), G + 0.4f, sin(a) * (1 + gone), 0.7f + gone, 0.8f * (1 - gone), i, t, G); } }
    }

    /** Grit Slash: a broad crescent blade of banded grit, toothed with stone, swung across the whole front. */
    private void slash(MagicMesh m, float t, float dur, float len) {
        float sweep = ease(t / (0.6f * dur)), fade = 1 - smooth((t - 0.6f * dur) / (0.4f * dur)), R = len * (0.55f + 0.45f * ease(t / (0.45f * dur))), lead = -1.15f + 2.3f * sweep, back = -1.15f;
        float span = lead - back;
        if (span < 0.05f) return;
        int n = 15;
        for (int band = 0; band < 3; band++) {                                                          // three courses of stone: dark, ochre, pale edge
            float r0 = band == 0 ? 0.56f : band == 1 ? 0.72f : 0.89f, r1 = band == 0 ? 0.72f : band == 1 ? 0.89f : 1.0f; int c = band == 0 ? DARK : band == 1 ? OCHRE : PALE;
            for (int i = 0; i < n; i++) {
                float f = i / (n - 1f), a = back + span * f, fat = sin(PI * Math.min(1, f * 0.93f + 0.02f)), mid = 0.86f, y = cutY(a) + (band == 1 ? 0.04f : 0), q0 = mid + (r0 - mid) * (0.25f + 0.75f * fat), q1 = mid + (r1 - mid) * (0.25f + 0.75f * fat), al = fade * smooth(f * 2.2f);
                m.node(cos(a) * R * q0, y + (q0 - mid) * R * 0.9f, sin(a) * R * q0, 0.4f, 0.4f, alpha(c, al)); m.node(cos(a) * R * q1, y + (q1 - mid) * R * 0.9f, sin(a) * R * q1, 0.4f, 0.4f, alpha(c, al));
            }
            m.net(MOON, false, 2);
        }
        for (int i = 0, k = m.some(9, 5); i < k; i++) {                                                  // teeth of cut stone on the edge
            float f = (i + 0.7f) / k, a = back + span * f, y = cutY(a) + R * 0.11f, q = R * 0.95f, dx = cos(a + 0.45f), dz = sin(a + 0.45f), s = (0.45f + 0.6f * f) * fade * len / 4.5f;
            point3(m, cos(a) * q, y, sin(a) * q, dx * s * 1.7f, s * 0.6f, dz * s * 1.7f, s * 0.42f, s * 0.2f, 0.3f, 0.5f, 4, a, OCHRE, PALE, 1);
        }
        for (int s = 0; s < 3; s++) { float q = R * (0.62f + 0.22f * s);
            for (int k = 0; k < 10; k++) { float g = k / 9f, a = back + span * g; X[k] = cos(a) * q; Y[k] = cutY(a) - 0.45f + 0.45f * s; Z[k] = sin(a) * q; W[k] = 0.08f + 0.35f * g; }
            stream(m, 10, OCHRE, PALE, fade, t * 0.2f + s * 0.4f); }
        for (int i = 0, k = m.some(12, 6); i < k; i++) { float f = (i + 0.5f) / k, a = back + span * f, age = t - 0.6f * dur * f; if (age <= 0) continue; float q = R + 0.12f * age * (0.5f + rnd(i, 2));
            toss(m, CUBE, cos(a) * q, cutY(a) + (rnd(i, 3) - 0.5f) - 0.01f * age * age, sin(a) * q, 0.26f * fade, age * 0.7f, i, age * 0.5f, 1); }
        if (t > 3) for (int i = 0, k = m.some(6, 3); i < k; i++) { float a = -1 + 2f * i / (k - 1), q = R * 1.03f; dust(m, cos(a) * q, cutY(a) - 0.1f, sin(a) * q, 0.55f + 0.4f * (t / dur), 0.8f * fade, i, t, -1.6f); }
    }

    private static float cutY(float a) { return -0.45f - 0.85f * a / 1.15f; }      // high on the left, low on the right

    /** The lump's throw: off the right shoulder and lobbed over your head into the line. */
    private static float lobY(float x, float len) { float f = clamp((x - 1.9f) / Math.max(1, len - 1.9f)); return 0.5f * (1 - f) + 2.2f * sin(PI * f); }
    private static float lobZ(float x, float len) { float f = clamp((x - 1.9f) / Math.max(1, len - 1.9f)); return 2.0f * (1 - f) * (float) Math.sqrt(1 - f); }

    /** Sandstone Hurl: a great lump of banded rock lobbed in an arc, tumbling, with splinters circling it. */
    private void hurl(MagicMesh m, float t, float dur, float len, float p) {
        float f = clamp(t / dur), x = 1.9f + (len - 1.9f) * f, s = p * 2.6f * (0.45f + 0.55f * ease(t / 2.5f)), left = 1 - smooth((t - dur + 2) / 2);
        float y = lobY(x, len), z = lobZ(x, len);
        if (t < 8) { float k = t / 8; for (int i = 0, n = m.some(9, 5); i < n; i++) { float a = i * TAU / n - 0.6f, d = 0.6f + 2.2f * ease(k); toss(m, CHUNK, 1.9f, sin(a) * d * 0.8f - 1.2f * k * k, cos(a) * d, 0.8f * (1 - k), k * 5 + i, a, k * 3, 1); }
            for (int i = 0; i < 2; i++) dust(m, 2.4f, -1.1f, (i * 2 - 1) * (1.5f + k), 0.5f + 0.5f * k, 0.8f * (1 - k), i, t, -1.6f); }
        toss(m, CHUNK, x, y + 0.06f * sin(t * 1.3f), z, s, t * 0.55f, t * 0.3f, t * 0.2f, left);
        for (int i = 0; i < 5; i++) { float a = i * TAU / 5 + t * 0.5f, q = 2.0f * p, at = Math.max(1.7f, x - 0.4f - 0.25f * i); toss(m, i == 0 ? CUBE : CHUNK, at, lobY(at, len) + sin(a) * q, lobZ(at, len) + cos(a) * q, 0.85f * p, a * 2, i, a, left); }
        for (int side = 0; side < 2; side++) {                                                          // two tails of grit that trace the arc
            float tail = Math.max(1.6f, x - 7);
            if (x - tail < 0.3f) break;
            for (int k = 0; k < 10; k++) { float g = k / 9f, q = tail + (x - 0.5f - tail) * g; X[k] = q; Y[k] = lobY(q, len) + (side - 0.5f) * 0.3f; Z[k] = lobZ(q, len) + (side - 0.5f) * 2.2f * p * (1 - 0.4f * g); W[k] = 0.08f + 0.55f * p * g; }
            stream(m, 10, OCHRE, PALE, left, t * 0.14f + side * 0.4f);
        }
        for (int i = 1, n = m.some(6, 3); i <= n; i++) { float q = x - i * 1.1f; if (q < 1.6f) break; dust(m, q, lobY(q, len) + 0.15f * sin(i * 2.3f + t), lobZ(q, len) + 0.25f * sin(i * 3.1f - t), p * (0.65f + 0.12f * i), 0.75f * (1 - i / (n + 1f)) * left, i, t, AIR); }
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float g = frac(t * 0.13f + i * 0.37f), q = x - g * 4.5f; if (q > 1.5f) toss(m, CUBE, q, lobY(q, len) + (rnd(i, 1) - 0.5f) * 1.2f - 1.2f * g * g, lobZ(q, len) + (rnd(i, 2) - 0.5f) * 1.8f, 0.28f * (1 - g), t + i, i, t * 0.5f, left); }
    }

    // ------------------------------------------------------------------ on the ground
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        switch (spell) {
            case 1 -> manifest(m, t, dur);
            case 2 -> field(m, t, dur, r);
            case 3 -> domain(m, t, dur, r);
            case 4 -> guard(m, t, dur);
            case 5 -> cell(m, t, dur, r, 0);
            case 6 -> slabs(m, t, dur);
            case 11 -> rockFall(m, t, dur, r);
            case 12 -> shell(m, t, dur);
            case 13 -> quarry(m, t, dur);
            case 14 -> storm(m, t, dur, r);
            case 15 -> ultimate(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }

    /** Sandstone Manifestation: eight carved slabs break the ground one after another, each taller than the last (every 1.2 blocks, every 2 ticks). */
    private void manifest(MagicMesh m, float t, float dur) {
        for (int k = 1; k <= 8; k++) {
            float at = k * 2 - 1.5f, x = k * 1.2f, age = t - at; if (age < -1) continue;
            float side = k % 2 == 0 ? 1 : -1, z = side * (0.55f + 0.08f * k), up = ease((age + 1) / 3), out = clamp((t - dur + 12 - k * 0.4f) / 9), s = 0.45f + 0.19f * k, jump = 0.22f * sin(PI * clamp((age - 1) / 4));
            strip(m, x - 1.3f, k == 1 ? 0 : -side * (0.38f + 0.07f * k), x, z, 0.03f, 0.13f, DARK, 1 - smooth((t - dur + 8) / 8));
            rise(m, STELE, x, -out * 1.2f + jump * up, z + side * 0.25f, s, -PI / 2 + side * 0.42f, -0.16f, up * (1 - out * out), 35, 1 - smooth((out - 0.6f) / 0.4f));
            rise(m, STELE, x + 0.35f, -out * 0.9f + jump * up * 0.6f, -z - side * 0.2f, s * 0.68f, -PI / 2 - side * 0.6f, -0.28f, up * (1 - out * out), 35, 1 - smooth((out - 0.6f) / 0.4f));
            rise(m, CHUNK, x - 0.2f, 0.1f, z + side * 0.75f * s, 0.55f * s, k, 0, up * (1 - out), 10, 1);
            rise(m, CHUNK, x + 0.15f, 0.08f, z - side * 0.6f * s, 0.45f * s, k * 2, 0, up * (1 - out), 10, 1);
            if (age < 9 && age > -0.5f) { float h = (age + 0.5f) / 9.5f; square(m, x, 0.05f, z, 0.5f + 0.95f * ease(h), 0.14f * (1 - h), PALE, PI / 4, 1 - h);
                rubble(m, x, 0.15f, z, 1.6f, 0.5f * s, 0.26f, h, 5, k * 7, 0);
                for (int i = -1; i <= 1; i += 2) { jet(m, x, 0.1f, i * 0.5f, 0.3f, (1.2f + 0.2f * k) * ease(h * 2), i * (1.4f + 0.14f * k) * ease(h * 2), 0.4f, 1.3f * h, 1 - h, h * 3);
                    dust(m, x, 0.3f + 0.9f * h, i * (1.2f + 0.1f * k + 0.7f * h), 0.5f + 0.4f * h, 0.8f * (1 - h), k + i, t, 0); } }
        }
    }

    /** Sandstone Field: a sunken temple floor whose rings of tiles turn against each other; every 16 ticks they buck and spit grit. */
    private void field(MagicMesh m, float t, float dur, float r) {
        float grow = ease(t / 8), end = smooth((t - dur + 10) / 10), pulse = frac(t / 16), lift = 1 - end;
        square(m, 0, 0.02f, 0, r * 0.72f * grow, r * 0.72f * grow, 0xFF9C7234, t * 0.004f, lift);
        square(m, 0, 0.025f, 0, r * 0.72f * grow, r * 0.72f * grow, 0xFF8E672F, PI / 4 + t * 0.004f, lift);
        put(m, SUN, 0, -0.12f * end + 0.06f * sin(PI * clamp(pulse * 3)), 0, 2.0f * grow, t * 0.02f, 0, lift);
        for (int ring = 0; ring < 2; ring++) {
            int n = ring == 0 ? 8 : 14; float q = r * (ring == 0 ? 0.45f : 0.82f) * grow, way = ring == 0 ? -1 : 1, s = r * (ring == 0 ? 0.30f : 0.31f), jolt = sin(PI * clamp((pulse - 0.1f * ring) * 3.2f));
            for (int i = 0; i < n; i++) {
                float a = i * TAU / n + way * t * 0.022f / (ring + 1), bob = 0.07f * sin(t * 0.25f + i * 2.1f), up = -0.06f + bob + jolt * (0.18f + 0.3f * rnd(i + ring * 20, 4));
                put(m, (i + ring) % 2 == 0 ? TEMPLE : TILE, cos(a) * q, up - 0.3f * end, sin(a) * q, s * grow, -a, jolt * 0.22f * (rnd(i, 5) - 0.5f) * 3, lift);
            }
        }
        for (int i = 0; i < 4; i++) {                                                                  // the broken gateposts of the floor
            float a = i * PI / 2 + PI / 4; rise(m, OBELISK, cos(a) * r, 0, sin(a) * r, 0.75f + 0.09f * r, -a, 0, ease((t - i) / 7) * lift, 53, 1);
        }
        for (int i = 0, n = m.some(4, 3); i < n; i++) whirl(m, 0, 0.3f + 0.12f * i, 0, r * (0.3f + 0.2f * i), t * (i % 2 == 0 ? 0.13f : -0.1f) + i * 2, 2.6f, 0.25f, 0.32f, OCHRE, PALE, grow * lift, t * 0.1f + i);
        for (int i = 0, n = m.some(9, 5); i < n; i++) {                                                 // the beat of the hurt: spouts of grit at eye height
            float a = i * 2.4f + (int) (t / 16) * 1.7f, q = r * (0.2f + 0.72f * rnd(i + (int) (t / 16) * 9, 7)), x = cos(a) * q, z = sin(a) * q, h = clamp(pulse * 2), high = 2.1f * ease(h);
            if (h >= 1 || t > dur - 8) continue;
            jet(m, x, 0.05f, z, 0.25f * cos(a), high, 0.25f * sin(a), 0.42f * (1 - h * 0.5f), 0.4f * h, 1 - h, t * 0.3f);
            dust(m, x, high, z, 0.4f + 0.45f * h, 0.75f * (1 - h), i, t, 0);
            toss(m, CUBE, x + 0.6f * h * cos(a), 0.2f + 2.0f * h * (1 - h) * 2, z + 0.6f * h * sin(a), 0.28f * (1 - h), t, i, t * 0.6f, 1);
        }
    }

    /** Sandstone Domain: temple walls slam up in a ring round the caster and fling a storm of grit outwards. */
    private void domain(MagicMesh m, float t, float dur, float r) {
        float out = clamp((t - dur + 14) / 14), wave = ease(t / 9);
        for (int i = 0; i < 4; i++) { float d = clamp((t - i * 2) / 10); if (d > 0 && d < 1) square(m, 0, 0.05f + 0.01f * i, 0, 1.2f + (r - 1) * ease(d), 0.45f * (1 - d) + 0.06f, i % 2 == 0 ? PALE : ORANGE, i * PI / 4, 1 - d * d); }
        for (int i = 0; i < 4; i++) { float a = i * PI / 2 + t * 0.01f; strip(m, cos(a) * 1.3f, sin(a) * 1.3f, cos(a) * r * wave, sin(a) * r * wave, 0.035f, 0.2f, DARK, 1 - out); }
        for (int i = 0; i < 12; i++) {
            float a = i * TAU / 12 + 0.13f, at = 1 + (i % 3), up = ease((t - at) / 4), q = r * 0.86f + 0.5f * ease((t - at) / 10);
            boolean big = i % 2 == 0;
            rise(m, big ? PYLON : STELE, cos(a) * q, -1.8f * out * out, sin(a) * q, big ? 1.15f : 1.55f, PI * 1.5f - a, -0.2f - 0.3f * out, up, big ? 55 : 35, 1 - smooth((out - 0.55f) / 0.45f));
        }
        float h = clamp((t - 2) / (dur - 2)), thick = smooth((t - 1) / 3) * (1 - out);
        for (int i = 0, n = m.some(9, 5); i < n; i++) { float a = i * TAU / n + t * 0.16f, q = r * (0.45f + 0.6f * ease(t / 14) + 0.1f * (i % 3 - 1));
            whirl(m, 0, 0.25f + (i % 3) * 0.85f, 0, q, a, 1.5f, 0.6f, 0.55f + 0.15f * (i % 3), OCHRE, PALE, thick, t * 0.2f + i); }
        for (int i = 0, n = m.some(12, 7); i < n; i++) { float a = i * TAU / n + t * 0.05f, q = r * (0.3f + 0.75f * ease(t / 16)); dust(m, cos(a) * q, 0.6f + 0.5f * (i % 2), sin(a) * q, 0.8f + 1.0f * ease(h * 1.5f), 0.75f * thick, i, t, 0); }
        for (int i = 0, n = m.some(16, 8); i < n; i++) { float a = i * 2.4f, d = clamp((t - 1) / (dur - 4)), q = 1.6f + (r - 1) * ease(d * 1.4f) * (0.6f + 0.6f * rnd(i, 1)), y = 0.4f + 3.2f * rnd(i, 2) * sin(PI * clamp(d * 1.1f));
            toss(m, i % 3 == 0 ? CUBE : CHUNK, cos(a + d) * q, y, sin(a + d) * q, 0.3f + 0.35f * rnd(i, 3), t * 0.3f + i, i, t * 0.2f, 1 - out); }
    }

    /** Sandstone Guard, the Dune Plate: courses of plates fly in and lock over the body from the shins up; they burst away at the end. */
    private void guard(MagicMesh m, float t, float dur) {
        float go = clamp((t - dur + 12) / 12), spin = t * 0.025f;
        for (int row = 0; row < 4; row++) {
            int n = row == 3 ? 4 : row == 2 ? 8 : row == 1 ? 6 : 5; float y = row == 0 ? 0.24f : row == 1 ? 0.66f : row == 2 ? 1.06f : 1.34f, q = row == 0 ? 0.36f : row == 1 ? 0.55f : row == 2 ? 0.55f : 0.76f;
            for (int i = 0; i < n; i++) {
                float come = t - 1 - row * 5 - i * 0.55f; if (come < 0) continue;
                float in = ease(come / 6), a = i * TAU / n + row * 0.45f + (row % 2 == 0 ? spin : -spin) + (row == 3 ? PI / 4 : 0), far = q + 1.6f * (1 - in) + 2.2f * ease(go) * (0.6f + rnd(i + row * 9, 2)), yy = y * (0.4f + 0.6f * in) - 1.6f * go * go * y + 0.5f * go * rnd(i, row);
                float x = sin(a) * far, z = cos(a) * far, left = 1 - smooth((go - 0.5f) / 0.5f);
                if (row == 3) put(m, PAULDRON, x, yy, z, 1.05f, a - PI / 2, -0.0f + go * 5, left);
                else if (row == 1) put(m, TASSET, x, yy - 0.1f, z, 1.1f, a, -0.42f + go * 6, left);
                else put(m, row == 2 && i % 2 == 0 ? PLATE : BAND, x, yy, z, row == 2 ? 1.2f : 0.85f, a, go * 6 * (rnd(i, 7) - 0.3f), left);
                if (come > 4 && come < 8) sparks(m, x * 1.1f, yy, z * 1.1f, 0.35f, (come - 4) / 4, 3, i, PALE, GOLD);
            }
        }
        for (int i = 0; i < 2; i++) { float a = 1 - smooth(go * 3), in = ease((t - 12 - i * 6) / 6); if (in > 0 && a > 0) square(m, 0, i == 0 ? 0.43f : 0.9f, 0, (i == 0 ? 0.4f : 0.5f) * in, 0.07f, GOLD, spin * (i == 0 ? -1 : 1), a); }      // the belts
        if (t < 26) { float k = t / 26; square(m, 0, 0.04f, 0, 1.5f, 0.12f, ORANGE, t * 0.05f, 1 - k); square(m, 0, 0.05f, 0, 1.5f, 0.1f, BLUE, PI / 4 - t * 0.05f, 1 - k);
            for (int i = 0, n = m.some(4, 3); i < n; i++) whirl(m, 0, 0.1f + 0.25f * i, 0, 1.25f - 0.12f * i, t * 0.4f + i * 1.7f, 2.4f, 0.55f, 0.22f, OCHRE, PALE, 1 - k, t * 0.2f); }
        float beat = frac(t / 40); if (t > 28 && go <= 0 && beat < 0.3f) square(m, 0, 0.1f + 4.5f * beat, 0, 0.72f, 0.06f, GOLD, spin * 2, 1 - beat / 0.3f);
        if (go > 0) { square(m, 0, 0.05f, 0, 0.6f + 2.4f * ease(go), 0.2f * (1 - go), PALE, 0, 1 - go); for (int i = 0, n = m.some(6, 3); i < n; i++) { float a = i * TAU / n; dust(m, cos(a) * (0.8f + 1.4f * go), 0.45f, sin(a) * (0.8f + 1.4f * go), 0.4f + 0.4f * go, 0.7f * (1 - go), i, t, 0); } }
    }

    /** Sandstone Slabs: a carved temple wall five wide and three high surges up where the blocks stand, a gatepost at each end. */
    private void slabs(MagicMesh m, float t, float dur) {
        float end = clamp((t - dur + 12) / 12), X0 = 2.5f;
        float ex = m.eye(0), ez = m.eye(2), see = clamp(((float) Math.sqrt(ex * ex + ez * ez) - 1) / 1.5f);      // 0 = whoever raised them still stands there: the two in the middle stay low
        for (int i = 0; i < 5; i++) {
            int off = i - 2; float at = Math.abs(off) * 2.2f, up = ease((t - at) / 6), z = 0.5f + off, jump = 0.18f * sin(PI * clamp((t - at - 5) / 5)), low = Math.abs(z) < 1 ? see : 1;
            rise(m, WALL, X0, jump - 3.3f * end * end * (0.7f + 0.3f * rnd(i, 2)), z, 1.02f, -PI / 2, 0, up * (0.28f + 0.72f * low), 49, 1 - smooth((end - 0.6f) / 0.4f));
            float h = (t - at - 1) / 12;
            if (h > 0 && h < 1) { if (low >= 1) dust(m, X0 - 0.9f, 0.35f + h, z, 0.45f + 0.5f * h, 0.85f * (1 - h), i, t, 0); dust(m, X0 + 0.9f, 0.35f + h, z, 0.45f + 0.5f * h, 0.85f * (1 - h), i + 9, t, 0); rubble(m, X0, 0.3f, z, 1.6f, 0.9f, 0.3f, h, 4, i * 5, 0); }
        }
        for (int e = -1; e <= 1; e += 2) rise(m, OBELISK, X0, -3.2f * end, 0.5f + e * 3.05f, 1.2f, -PI / 2, 0, ease((t - 6) / 8), 53, 1 - smooth((end - 0.6f) / 0.4f));
        strip(m, X0 - 1.05f, -2.6f, X0 - 1.05f, 3.6f, 0.03f, 0.1f, ORANGE, 1 - end);
        if (t < 18) square(m, X0, 0.05f, 0.5f, 1 + 3 * ease(t / 18), 0.12f, PALE, 0, 1 - t / 18);
        if (end > 0) { rubble(m, X0, 1.5f, -0.7f, 2, 0.3f, 0.5f, end, 8, 2, 0); rubble(m, X0, 1.5f, 1.7f, 2, 0.3f, 0.5f, end, 8, 5, 0); }
    }

    /** Rock Fall: the plan of the blow is marked on the ground, then column drums, capitals and blocks of a fallen temple come down on it (tick 24). */
    private void rockFall(MagicMesh m, float t, float dur, float r) {
        final float HIT = 24;
        float warn = ease(t / 7), end = clamp((t - dur + 12) / 12), left = 1 - end;
        float blink = t < HIT ? 0.75f + 0.25f * sin(t * t * 0.045f) : 1 - smooth((t - HIT) / 8);
        square(m, 0, 0.03f, 0, r * 0.8f * warn, 0.55f, ORANGE, 0, blink); square(m, 0, 0.04f, 0, r * 0.8f * warn, 0.4f, ORANGE, PI / 4, blink);
        for (int i = 0; i < 4; i++) { float a = i * PI / 2, q = r * 0.9f; rise(m, OBELISK, cos(a) * q, -2.6f * end, sin(a) * q, 0.8f, -a, 0, ease((t - i) / 6) * (1 - smooth((t - HIT - 6) / 10)), 53, 1); }
        if (t < HIT) { float k = t / HIT; square(m, 0, 0.05f, 0, r * (1 - 0.75f * k), 0.16f, PALE, k * 2, 1); square(m, 0, 0.055f, 0, r * 0.22f * warn, 0.1f, GOLD, PI / 4 - k * 3, 1); }
        for (int i = 0; i < 9; i++) {
            float a = i * 2.39996f, q = i == 0 ? 0 : r * (0.28f + 0.62f * rnd(i, 3)), x = cos(a) * q, z = sin(a) * q, s = i == 0 ? 3.0f : 1.35f + 0.8f * rnd(i, 4), land = HIT + (i == 0 ? 0 : 3 * rnd(i, 5) - 1), fall = clamp((t - (land - 14)) / 14);
            if (fall <= 0) continue;
            PaintFigure f = i == 0 || i % 4 == 2 ? BLOCK : i % 4 == 1 ? DRUM : i % 4 == 3 ? CAPITAL : CHUNK;
            float y = 11 * (1 - fall * fall) + 0.28f * s - end * end * 1.5f * s, rest = smooth((t - land) / 4), lean = (rnd(i, 6) - 0.5f);
            toss(m, f, x, y, z, s * (t > land ? 1 : 0.6f + 0.4f * fall), (1 - fall) * 4 * lean + 0.35f * lean, a + (1 - fall) * 2, (1 - fall) * 3 + 0.3f * lean * rest, 1 - smooth((end - 0.5f) / 0.5f));
            if (t < land) { square(m, x, 0.06f, z, s * 0.5f * fall, s * 0.5f * fall, 0xFF5A4020, a, 0.55f * fall); jet(m, x, y + 2.6f, z, 0, -2.3f, 0, 0.3f * s, 0, 0.7f * fall, t * 0.4f); }
            else { float h = (t - land) / 14; if (h < 1) { dust(m, x + cos(a) * h, 0.4f + 0.8f * h, z + sin(a) * h, s * (0.4f + 0.55f * h), 0.85f * (1 - h), i, t, 0); if (i % 2 == 0) rubble(m, x, 0.2f, z, 1.8f, 0.9f, 0.3f, h, 5, i, 0); } }
        }
        float h = (t - HIT) / 16;
        if (h > 0 && h < 1) {
            square(m, 0, 0.08f, 0, 1 + (r + 0.3f) * ease(h), 0.55f * (1 - h), PALE, 0, 1 - h); square(m, 0, 0.09f, 0, 1 + r * ease(h), 0.4f * (1 - h), TAN, PI / 4, 1 - h);
            for (int i = 0; i < 4; i++) dust(m, 0.3f * sin(i * 2f), 1.2f + i * 1.1f * ease(h * 1.7f), 0.3f * cos(i * 2f), 0.9f + 0.2f * i + h, 0.85f * (1 - h), i + 50, t, 0);
            for (int i = 0, n = m.some(6, 4); i < n; i++) { float a = i * TAU / n; jet(m, 0, 0.2f, 0, cos(a) * r * ease(h * 1.5f), 3.4f * ease(h * 2), sin(a) * r * ease(h * 1.5f), 0.6f * (1 - h), 3.2f * h, 1 - h, h * 3); }
            for (int i = 0, n = m.some(8, 4); i < n; i++) { float a = i * TAU / n + 0.2f, q = r * (0.5f + 0.55f * ease(h)); dust(m, cos(a) * q, 0.45f + h, sin(a) * q, 0.6f + 0.9f * h, 0.8f * (1 - h), i + 30, t, 0); }
        }
        if (t > HIT) for (int i = 0; i < 8; i++) { float a = i * TAU / 8 + 0.3f; strip(m, cos(a) * 0.5f, sin(a) * 0.5f, cos(a + 0.12f) * r * 0.95f, sin(a + 0.12f) * r * 0.95f, 0.025f, 0.14f, DARK, left); }
    }

    /** Sandstone Shell: petals of banded stone grow up round the body and lean shut into a dome bristling with spikes. */
    private void shell(MagicMesh m, float t, float dur) {
        float out = clamp((t - dur + 16) / 16), spin = t * 0.008f;
        for (int i = 0; i < 8; i++) {
            float a = i * TAU / 8 + spin, up = ease((t - 2 - (i % 4) * 1.5f) / 9), q = 0.93f + 0.5f * (1 - up) + 1.1f * out * out, breathe = 0.02f * sin(t * 0.15f + i);
            float x = sin(a) * q, z = cos(a) * q;
            rise(m, SHELL, x, -0.5f * out * out, z, 1.06f + breathe, a, 0.7f * out * (i % 2 == 0 ? 1 : 0.6f), up, 19, 1 - smooth((out - 0.5f) / 0.5f));
            if (up > 0.95f && out < 0.3f) {                                                             // thorns: spikes of cut stone, out of every other petal
                float pop = ease((t - 14 - i) / 4);
                if (i % 2 == 0) spike(m, sin(a) * (q + 0.05f), 0.55f, cos(a) * (q + 0.05f), sin(a), 0.25f, cos(a), 0.9f * pop);
                else spike(m, sin(a) * (q - 0.12f), 0.93f, cos(a) * (q - 0.12f), sin(a), 0.65f, cos(a), 0.66f * pop);
            }
        }
        if (t < 22) { float k = t / 22; for (int i = 0, n = m.some(6, 4); i < n; i++) whirl(m, 0, 0.05f, 0, 1.55f - 0.55f * ease(k), i * TAU / n + t * 0.45f, 2.0f, 0.5f + 0.9f * k, 0.3f, OCHRE, PALE, 1 - smooth((k - 0.6f) / 0.4f), t * 0.25f); }
        square(m, 0, 0.03f, 0, 1.55f * ease(t / 8) * (1 - 0.4f * out), 0.1f, ORANGE, spin, 1 - out);
        float beat = frac(t / 30); if (t > 22 && out <= 0 && beat < 0.4f) square(m, 0, 0.1f + 2.6f * beat, 0, 1.12f - 0.5f * beat, 0.07f, GOLD, spin, 1 - beat / 0.4f);
        if (t > 14 && t < 26) sparks(m, 0, 1.0f, 0, 1.4f, (t - 14) / 12, 12, 5, PALE, GOLD);
        if (out > 0) { rubble(m, 0, 0.7f, 0, 2.0f, 0.5f, 0.32f, out, 12, 8, 0); for (int i = 0, n = m.some(5, 3); i < n; i++) { float a = i * TAU / n; dust(m, cos(a) * 1.4f, 0.35f, sin(a) * 1.4f, 0.5f + 0.4f * out, 0.75f * (1 - out), i, t, 0); } }
    }

    private static void spike(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float l) {
        if (l < 0.05f) return;
        point3(m, x, y, z, dx * l, dy * l, dz * l, l * 0.24f, l * 0.2f, 0.12f, 1, 4, 0.8f, 0xFF8A5A24, PALE, 1);
    }

    /** Quarry Sweep: a slab as wide as a cart, fresh from the quarry, ploughs twelve blocks of ground and shoves the rubble aside. */
    private void quarry(MagicMesh m, float t, float dur) {
        float go = clamp((t - 1) / 14), x = 2.4f + 9.6f * go * (1.5f - 0.5f * go), br = clamp((t - 18) / (dur - 18)), jit = go < 1 ? 0.06f * sin(t * 4) : 0, up = ease((t + 1) / 3);
        float fade = 1 - smooth((t - dur + 8) / 8);
        for (int e = -1; e <= 1; e += 2) { strip(m, 1.2f, e * 1.45f, x, e * 1.45f, 0.03f, 0.22f, DARK, fade); strip(m, 1.2f, e * 1.85f, x, e * 1.85f, 0.035f, 0.07f, TAN, fade); }
        strip(m, 1.2f, 0, x, 0, 0.025f, 0.5f, 0xFF9C7640, fade * 0.9f);
        if (br < 1) rise(m, QUARRY, x + 0.5f * br, jit - 2.2f * br * br, 0, 1.12f, -PI / 2, 0.22f * go * (1 - smooth(go * 1.2f - 0.2f)) - 0.05f, up, 36, 1 - smooth((br - 0.45f) / 0.55f));
        if (br < 1) for (int e = -1; e <= 1; e += 2) {                                                   // two more blocks of the same cut riding behind its shoulders
            rise(m, BLOCK, x - 0.75f + 0.3f * br, jit + 0.5f - 2.4f * br * br, e * 1.05f, 1.15f, -PI / 2 + e * 0.3f, 0.2f * e * br, up, 8, 1 - smooth((br - 0.45f) / 0.55f));
        }
        for (int i = 0, n = m.some(16, 8); i < n; i++) {                                                // what is pushed aside, both ways
            float f = (i + 0.5f) / n, born = 1 + 13 * f, age = t - born; if (age < 0 || age > 14) continue;
            float bx = 2.4f + 9.6f * f, e = i % 2 == 0 ? 1 : -1, z = e * (1.7f + 0.17f * age * (0.6f + rnd(i, 2))), y = Math.max(0.15f, 0.3f + 0.3f * age * (0.5f + rnd(i, 3)) - 0.035f * age * age);
            toss(m, i % 3 == 0 ? CUBE : CHUNK, bx + 0.05f * age, y, z, 0.3f + 0.35f * rnd(i, 4), age * 0.5f, i, age * 0.4f, 1 - smooth((age - 9) / 5));
            dust(m, bx, 0.35f + 0.03f * age, e * (1.6f + 0.08f * age), 0.45f + 0.06f * age, 0.8f * (1 - age / 14), i, t, 0);
        }
        if (go > 0 && br < 0.5f) {
            for (int i = 0, n = m.some(5, 3); i < n; i++) { float z = (i - (n - 1) / 2f) * 0.75f; dust(m, x + 0.55f, 0.3f, z, 0.55f, 0.85f * (1 - br * 2), i + 20, t, 0); }
            for (int e = -1; e <= 1; e += 2) { for (int k = 0; k < 8; k++) { float f = k / 7f; X[k] = x + 0.5f - 4.5f * (1 - f); Y[k] = 0.25f + 0.55f * f; Z[k] = e * (3.0f - 1.2f * f); Y[k] = 0.25f + 1.5f * f; W[k] = 0.2f + 0.7f * f; } stream(m, 8, OCHRE, PALE, fade, t * 0.3f);
                jet(m, x + 0.3f, 0.2f, e * 1.6f, -0.6f, 2.2f, e * 1.8f, 0.55f, 0.9f, 1 - br * 2, t * 0.3f); }
        }
        if (br > 0) rubble(m, x, 1.0f, 0, 3.0f, 0.5f, 0.6f, br, 12, 6, 0);
    }

    /** Rock Storm: a whirlwind of temple stones, three tiers of them, grinding round the whole marked ground. */
    private void storm(MagicMesh m, float t, float dur, float r) {
        float grow = ease(t / 10), end = clamp((t - dur + 12) / 12), beat = frac(t / 10);
        square(m, 0, 0.03f, 0, r * 0.74f * grow, 0.2f, ORANGE, t * 0.07f, 1 - end); square(m, 0, 0.04f, 0, r * 0.74f * grow, 0.2f, TAN, PI / 4 + t * 0.07f, 1 - end);
        square(m, 0, 0.05f, 0, r * 0.3f * grow, 0.14f, BLUE, -t * 0.1f, 1 - end);
        if (beat < 0.6f && t > 8 && t < dur - 8) square(m, 0, 0.07f, 0, 1.5f + (r - 1.5f) * ease(beat / 0.6f), 0.14f, PALE, t * 0.07f, 1 - beat / 0.6f);
        for (int i = 0, n = m.some(30, 16); i < n; i++) {
            int tier = i % 3; float q = r * (tier == 0 ? 0.95f : tier == 1 ? 0.66f : 0.42f) * (0.9f + 0.2f * rnd(i, 1)), a = i * 2.39996f + t * (0.13f + 0.04f * tier);
            float y = (tier == 0 ? 0.7f : tier == 1 ? 2.4f : 4.1f) + 0.35f * sin(t * 0.22f + i), up = ease((t - i * 0.2f) / 9), fall = clamp(end * 1.3f - 0.3f * rnd(i, 2));
            y = 0.3f + (y - 0.3f) * up * (1 - fall * fall); q *= 0.4f + 0.6f * up + 0.2f * end;
            PaintFigure f = i % 5 == 0 ? BLOCK : i % 5 == 1 ? DRUM : i % 5 == 2 ? CUBE : CHUNK;
            toss(m, f, cos(a) * q, y, sin(a) * q, (0.6f + 0.55f * rnd(i, 3)) * (0.5f + 0.5f * up), t * 0.16f + i, a, t * 0.11f + i * 2, 1 - smooth((end - 0.6f) / 0.4f));
        }
        for (int i = 0, n = m.some(12, 7); i < n; i++) {
            int tier = i % 3; float q = r * (tier == 0 ? 0.88f : tier == 1 ? 0.62f : 0.4f), y = tier == 0 ? 0.3f : tier == 1 ? 1.8f : 3.4f;
            whirl(m, 0, y + 0.3f * (i / 3), 0, q + 0.25f * (i / 3 % 2), t * (0.16f + 0.04f * tier) + i * 1.9f, 1.8f, 0.8f, 0.45f, OCHRE, PALE, grow * (1 - end), t * 0.2f + i);
        }
        for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = i * TAU / n + t * 0.09f, q = r * 0.85f; dust(m, cos(a) * q, 0.55f, sin(a) * q, 0.9f, 0.6f * grow * (1 - end), i, t, 0); }
    }

    // ------------------------------------------------------------------ blows
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        boolean cast = dur == 16;                                                                       // the burst a page sends at the caster's feet as it is cast
        switch (spell) {
            case 0 -> { if (cast) seal(m, -1, 1.1f, t, dur); else boltHit(m, t, dur, p * 3.1f); }
            case 7 -> {                                                                                // told apart by their length: the guardian forms (22), an old one falls (26), it claws (18)
                if (cast) seal(m, -1, 1.2f, t, dur); else if (dur == 22) sphinxRise(m, t, dur); else if (dur == 26) sphinxFall(m, t, dur); else claws(m, t, dur, p);
            }
            case 5 -> cell(m, 84 + 16 * clamp(t / dur), 100, p, -1);                                       // opened early
            case 9 -> { if (cast) seal(m, -1, 1.1f, t, dur); else hurlHit(m, t, dur, p * 3.5f); }
            case 10 -> { if (dur <= 16) launch(m, t, dur); else if (dur != 20) landing(m, t, dur); }       // taking off (16), landing (24); the blow sent with the landing (20) adds nothing
            default -> { return false; }
        }
        return true;
    }

    /** The bolt breaks: an eight-pointed temple star flashes on the ground, four jets of grit cross over the foe, the obelisk flies apart. */
    private void boltHit(MagicMesh m, float t, float dur, float R) {
        float h = clamp(t / dur), g = ease(t / 4), left = 1 - smooth((h - 0.55f) / 0.45f);
        square(m, 0, -0.95f, 0, R * 1.05f * g, 0.3f * (1 - h) + 0.05f, ORANGE, 0, left); square(m, 0, -0.94f, 0, R * 1.05f * g, 0.3f * (1 - h) + 0.05f, PALE, PI / 4, left);
        if (t < 12) { float k = t / 12; gate2(m, 0, 0.2f, 0, R * (0.5f + 1.1f * ease(k)), 0.42f * (1 - k), PALE, k, 1 - k * k); }
        for (int e = -1; e <= 1; e += 2) rise(m, STELE, 0.2f * e, -1 - 1.6f * (1 - left), e * R * 0.92f, 1.3f, PI / 2 * (1 + e), -0.3f, ease(t / 3), 35, left);      // two fangs of stone snap up either side
        for (int i = 0; i < 6; i++) {                                                                   // shards of the point, up and out
            float a = i * TAU / 6 + 0.4f, d = R * ease(h * 1.6f), up = 0.5f + 0.9f * rnd(i, 2), x = cos(a) * d, z = sin(a) * d, y = Math.max(-0.8f, R * up * h * 3.2f * (1 - h * 0.85f) - 0.2f);
            point3(m, x, y, z, cos(a + h * 7) * 0.75f, 0.5f - h, sin(a + h * 7) * 0.75f, 0.24f * left, 0.14f * left, 0.3f, 0.6f, 4, h * 9, OCHRE, PALE, left);
        }
        for (int i = 0; i < 4; i++) { float a = i * PI / 2 + PI / 4; jet(m, 0, -0.2f, 0, cos(a) * R * 1.25f * g, R * 1.25f * g, sin(a) * R * 1.25f * g, R * 0.32f * (1 - h), R * 0.5f * h, left, h * 2.5f); }
        jet(m, 0, -0.5f, 0, 0.1f, R * 1.8f * g, 0, R * 0.25f * (1 - h), 0, left, h * 3);
        rubble(m, 0, 0.1f, 0, R * 1.2f, R * 0.35f, 0.34f, h, 9, 11, -1);
        for (int i = 0, n = m.some(6, 3); i < n; i++) { float a = i * TAU / n; dust(m, cos(a) * R * 0.55f * g, -0.4f + 1.2f * h * (i % 2), sin(a) * R * 0.55f * g, R * (0.3f + 0.25f * h), 0.85f * left, i, t, -1); }
    }

    private static void gate2(MagicMesh m, float x, float y, float z, float half, float wide, int colour, float turn, float left) {
        gate(m, x, y, z, half, wide, colour, turn, left); square(m, x, y, z, half * 0.9f, wide, colour, turn, left);
    }

    /** The lump bursts: plates of the ground heave up in a ring round a crater, a tall cloud of grit goes up over it. */
    private void hurlHit(MagicMesh m, float t, float dur, float R) {
        float h = clamp(t / dur), g = ease(t / 4), left = 1 - smooth((h - 0.65f) / 0.35f);
        square(m, 0, -0.97f, 0, R * 0.62f * g, R * 0.62f * g, 0xFF7A5628, 0.3f, 0.8f * left); square(m, 0, -0.96f, 0, R * 0.62f * g, R * 0.62f * g, 0xFF6E4C22, 0.3f + PI / 4, 0.8f * left);
        for (int i = 0; i < 9; i++) {                                                                   // the rim of the crater
            float a = i * TAU / 9, q = R * (0.55f + 0.35f * g), x = cos(a) * q, z = sin(a) * q, s = R * (0.42f + 0.16f * rnd(i, 1));
            rise(m, STELE, x, -1 - 0.8f * (1 - left), z, s, PI * 1.5f - a, -0.75f, g, 35, left);
        }
        ripple(m, 0, -0.85f, 0, 0, 1, 0, R * 1.35f, h * 1.6f, PALE);
        if (t < 6) for (int i = 0, n = m.some(6, 4); i < n; i++) { float a = i * TAU / n + 0.3f; jet(m, 0, -0.6f, 0, cos(a) * R * 1.2f * g, R * 0.9f * g, sin(a) * R * 1.2f * g, R * 0.2f, 0.4f, 1 - t / 6, t * 0.3f); }
        for (int i = 0; i < 4; i++) dust(m, 0.2f * sin(i * 3f), -0.5f + i * 0.55f * ease(h * 2), 0.2f * cos(i * 3f), R * (0.28f + 0.09f * i) * (0.5f + ease(h * 2.5f) * 0.6f), 0.9f * left, i, t, -1);
        for (int i = 0, n = m.some(7, 4); i < n; i++) { float a = i * TAU / n + 0.8f; dust(m, cos(a) * R * (0.5f + 0.5f * ease(h)), -0.6f, sin(a) * R * (0.5f + 0.5f * ease(h)), R * (0.25f + 0.2f * h), 0.75f * left, i + 8, t, -1); }
        rubble(m, 0, -0.2f, 0, R * 1.35f, R * 0.9f, 0.55f, h, 14, 4, -1);
        for (int i = 0; i < 3; i++) toss(m, i == 0 ? CUBE : CHUNK, (i - 1) * 1.1f * g, -0.5f + (i == 0 ? 3.6f : 2.5f) * sin(PI * clamp(h * 1.1f)), (i - 1) * 0.9f * g, (i == 0 ? 1.3f : 1.0f) * left, t * 0.3f + i, i, t * 0.2f, 1);   // the heart of the lump leaps high
    }

    /** Sandstone Leap, taking off: a block of temple stone thrusts up from under the feet and throws its rider forward (+x). */
    private void launch(MagicMesh m, float t, float dur) {
        float h = clamp(t / dur), up = ease(t / 4), left = 1 - smooth((h - 0.6f) / 0.4f);
        PaintFigure.rest(); float sunk = (1 - up) * 2.4f, lean = 0.55f;                                   // a pillar aslant, pushing the way you go
        float cx = -0.9f + 0.9f * up;
        WALL.draw(m, cx, -1.05f - sunk - 1.2f * (1 - left), 0, 0.6f / 16, PI / 2, lean, sunk - 0.02f, 99, 0.05f, alpha(WHITE, left));
        square(m, 0, -0.97f, 0, 0.7f + 2.0f * ease(h * 1.6f), 0.28f * (1 - h), PALE, PI / 4, 1 - h); square(m, 0, -0.96f, 0, 0.6f + 1.4f * ease(h * 1.6f), 0.2f * (1 - h), ORANGE, 0, 1 - h);
        for (int i = -1; i <= 1; i += 2) { rise(m, CHUNK, -0.2f, -0.85f, i * 0.95f, 1.1f, i, 0, up * left, 8, 1); jet(m, -0.3f, -0.8f, i * 0.7f, -1.4f * up, 1.7f * up, i * 0.9f * up, 0.35f, 1.3f * h, left, h * 3); }
        rubble(m, -0.4f, -0.7f, 0, 2.0f, 0.5f, 0.3f, h, 9, 2, -1);
        for (int i = 0, n = m.some(6, 3); i < n; i++) { float a = i * TAU / n; dust(m, cos(a) * (0.6f + h), -0.65f, sin(a) * (0.6f + h), 0.45f + 0.4f * h, 0.85f * left, i, t, -1); }
    }

    /** Sandstone Leap, coming down: squares of the ground flip up one outside the other to three blocks out. */
    private void landing(MagicMesh m, float t, float dur) {
        float h = clamp(t / dur), left = 1 - smooth((h - 0.65f) / 0.35f);
        for (int ring = 0; ring < 2; ring++) {
            float age = t - ring * 2.5f; if (age < 0) continue;
            float q = ring == 0 ? 1.5f : 2.9f, g = ease(age / 4), flip = sin(PI * clamp(age / 9)); int n = ring == 0 ? 6 : 10;
            for (int i = 0; i < n; i++) { float a = i * TAU / n + ring * 0.3f; put(m, i % 2 == 0 ? TEMPLE : TILE, cos(a) * q, -1 + 0.6f * flip - 0.5f * (1 - left), sin(a) * q, (ring == 0 ? 1.05f : 1.3f) * g, -a, 0.3f, left);
                if (flip > 0.2f) rise(m, CHUNK, cos(a) * (q + 0.35f), -0.95f, sin(a) * (q + 0.35f), 0.9f, a, 0, flip * left, 8, 1); }
        }
        for (int i = 0; i < 3; i++) { float d = clamp((t - i * 2) / 12); if (d > 0 && d < 1) square(m, 0, -0.95f + 0.01f * i, 0, 0.6f + 2.9f * ease(d), 0.4f * (1 - d) + 0.04f, i == 1 ? ORANGE : PALE, 0, 1 - d * d); }
        rubble(m, 0, -0.6f, 0, 2.6f, 0.75f, 0.42f, h, 12, 5, -1);
        for (int i = 0, n = m.some(9, 5); i < n; i++) { float a = i * TAU / n, q = 1.0f + 2.0f * ease(h * 1.4f); dust(m, cos(a) * q, -0.55f + 0.5f * h, sin(a) * q, 0.55f + 0.55f * h, 0.85f * left, i, t, -1); }
        if (t < 9) for (int i = 0, n = m.some(4, 4); i < n; i++) { float a = i * PI / 2 + PI / 4; jet(m, cos(a) * 2.0f, -0.8f, sin(a) * 2.0f, cos(a) * 1.0f, 2.4f * ease(t / 4), sin(a) * 1.0f, 0.4f, 0.8f * t / 9, 1 - t / 9, t * 0.3f); }
    }

    /** Sandstone Sphinx: where the guardian takes form, a dais of temple inlay opens and a great sphinx of banded stone heaves out of the ground, then its outer shell pours off. */
    private void sphinxRise(MagicMesh m, float t, float dur) {
        final float G = -1;
        float shed = clamp((t - 16) / 6), g = ease(t / 4);
        square(m, 0, G + 0.03f, 0, 2.6f * g, 0.3f, ORANGE, 0, 1 - shed); square(m, 0, G + 0.04f, 0, 2.3f * g, 0.16f, BLUE, 0, 1 - shed); square(m, 0, G + 0.05f, 0, 1.9f * g, 0.18f, PALE, PI / 4 + t * 0.04f, 1 - shed);
        for (int e = -1; e <= 1; e += 2) rise(m, OBELISK, 2.3f, G - 2.6f * shed * shed, e * 2.7f, 0.85f, 0, 0, ease(t / 6), 53, 1 - smooth((shed - 0.6f) / 0.4f));
        if (t < 11) for (int i = 0, n = m.some(4, 3); i < n; i++) whirl(m, 0, G + 0.1f, 0, 3.0f - 0.1f * i, i * TAU / n + t * 0.55f, 1.7f, 0.5f + 0.25f * i, 0.34f, OCHRE, PALE, g * (1 - smooth((t - 5) / 4)), t * 0.25f);
        if (t > 1 && t < 17) { float h = (t - 1) / 16; rubble(m, 0, G + 0.2f, 0, 2.7f, 0.8f, 0.34f, h, 10, 3, G); for (int i = 0, n = m.some(7, 4); i < n; i++) { float a = i * TAU / n; dust(m, cos(a) * 1.7f, G + 0.35f, sin(a) * 1.7f, 0.5f + 0.5f * h, 0.8f * (1 - h), i, t, G); } }
        if (t > 8 && t < 18) { float h = (t - 8) / 10; square(m, 0, G + 0.07f, 0, 1.9f + 2.2f * ease(h), 0.2f * (1 - h), GOLD, 0, 1 - h); sparks(m, -1.2f, G + 3.2f, 0, 1.3f, h, 10, 7, PALE, GOLD); }
        if (shed > 0) pour(m, t, shed, G);
    }

    /** What falls off a stone guardian: streams of grit and the dust where they land. */
    private void pour(MagicMesh m, float t, float h, float G) {
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float a = i * 2.4f, q = 0.5f + 0.7f * rnd(i, 3), px = cos(a) * q, pz = sin(a) * q * 0.8f;
            jet(m, px, G + 2.0f * (1 - h * 0.5f) * (0.5f + 0.5f * rnd(i, 4)), pz, cos(a) * 0.5f, -0.3f, sin(a) * 0.5f, 0.28f, 1.2f * h, 1 - h, t * 0.3f);
            if (i % 2 == 0) dust(m, px + cos(a) * h, G + 0.3f, pz + sin(a) * h, 0.5f + 0.5f * h, 0.75f * (1 - h), i, t, G); }
    }

    /** An earlier sphinx goes back into the ground as a heap of its own stones. */
    private void sphinxFall(MagicMesh m, float t, float dur) {
        float h = clamp(t / dur);
        rubble(m, 0, 0.1f, 0, 2.2f, 0.45f, 0.55f, h, 16, 6, -1);
        pour(m, t, h, -1);
        square(m, 0, -0.97f, 0, 0.6f + 1.8f * ease(h), 0.2f * (1 - h), PALE, PI / 4, 1 - h);
    }

    /** The sphinx's paw lands: three raking gashes of gold-edged grit across the foe. */
    private void claws(MagicMesh m, float t, float dur, float p) {
        float h = clamp(t / dur), g = ease(t / 4), s = 1.7f + p;
        for (int i = -1; i <= 1; i++) {
            for (int k = 0; k < 8; k++) { float f = k / 7f * g; X[k] = 0.3f * sin(PI * f) + i * 0.6f; Y[k] = s * (0.9f - 1.7f * f) + i * 0.1f; Z[k] = s * (-0.65f + 1.3f * f) + i * 0.7f; W[k] = 0.08f + 0.3f * sin(PI * clamp(k / 7f * 0.9f + 0.05f)) * (1 - h); }
            for (int k = 0; k < 8; k++) m.point(X[k], Y[k], Z[k], W[k], alpha(k < 4 ? GOLD : PALE, 1 - smooth((h - 0.5f) * 2)));
            m.ribbon(MOON, false, 0.1f, 0.4f);
            for (int k = 0; k < 8; k++) { X[k] -= 0.02f; W[k] *= 2.6f; }
            stream(m, 8, OCHRE, TAN, 1 - h, t * 0.2f);
        }
        for (int i = 0, n = m.some(4, 3); i < n; i++) { float a = i * TAU / n; dust(m, cos(a) * s * 0.6f * g, 0.35f + 0.4f * sin(a), sin(a) * s * 0.6f * g, 0.35f + 0.35f * h, 0.8f * (1 - h), i, t, -1); }
        sparks(m, 0, 0.2f, 0, s, h, 10, 2, PALE, GOLD);
    }
    // ------------------------------------------------------------------ Ultimate: Pharaoh's Tomb Collapse
    /** A tomb builds itself round the field (0..150): walls and obelisks rise, a stepped roof gathers overhead; at about 180 the roof drops and the whole tomb caves in. */
    private void ultimate(MagicMesh m, float t, float dur, float r) {
        float fall = 180 - 7, drop = clamp((t - fall) / 7), age = t - 180, end = clamp((t - 180 - 14) / (dur - 180 - 15)), mark = 1 - smooth((t - 180) / 20), R = r * 0.8f;
        square(m, 0, 0.03f, 0, R * ease(t / 30), 0.22f, ORANGE, 0, mark); square(m, 0, 0.05f, 0, R * 0.82f * ease(t / 30), 0.12f, BLUE, 0, mark); square(m, 0, 0.07f, 0, R * 0.6f * ease(t / 40), 0.12f, GOLD, PI / 4, mark);
        for (int i = 0; i < 8; i++) {                                     // walls on the four sides, two to a side
            float a = (i / 2) * PI / 2, side = i % 2 == 0 ? -1 : 1, x = cos(a) * R - sin(a) * side * R * 0.45f, z = sin(a) * R + cos(a) * side * R * 0.45f, up = ease((t - 16 - i * 9) / 30);
            rise(m, WALL, x, 0, z, 2.4f, PI / 2 - a, 0.5f * smooth(age / 9) * (i % 3 == 0 ? -1 : 1), up * (1 - smooth(end * 1.3f - 0.04f * i)), 49, 1);
            if (up > 0 && up < 1) dust(m, x, 0.4f, z, 1.6f, 0.8f * (1 - up), i, t, 0);
        }
        for (int i = 0; i < 4; i++) { float a = i * PI / 2 + PI / 4, x = cos(a) * R * 1.3f, z = sin(a) * R * 1.3f, up = ease((t - 70 - i * 10) / 34);
            rise(m, OBELISK, x, 0, z, 2.2f, a, 0.35f * smooth((age - 3) / 10), up * (1 - smooth(end * 1.3f)), 53, 1); }
        for (int k = 0; k < 4; k++) {                                     // the stepped roof, tier by tier
            float g = ease((t - 50 - k * 24) / 30); if (g <= 0) continue; float half = R * (0.55f - 0.14f * k), high = mix(8.5f + 1.7f * k + 8 * (1 - g), 0.5f + 0.9f * k, drop * drop); int n = k == 3 ? 1 : 8 - 2 * k;
            for (int i = 0; i < n; i++) { float a = i * 2 * PI / n + k * 0.4f, d = k == 3 ? 0 : half, x = cos(a) * d, z = sin(a) * d; if (Math.abs(m.eye(0) - x) < 3 && Math.abs(m.eye(2) - z) < 3 && drop > 0) continue;
                if (age < 0) put(m, k == 3 ? CAPITAL : i % 2 == 0 ? BLOCK : LID, x, high, z, k == 3 ? 2.6f : 2.2f * g, -a, 0, 1);
                else toss(m, i % 2 == 0 ? BLOCK : CHUNK, x * (1 + age * 0.02f), Math.max(0.3f, high - age * 0.02f * age), z * (1 + age * 0.02f), 2.0f * (1 - smooth(end)), age * 0.06f * (i % 3 - 1), i, age * 0.05f, 1); }
        }
        if (age >= 0) {
            float h = age / 24;
            seal(m, 0.02f, r * 0.7f * ease(age / 5), age, dur - 180);
            for (int i = 0; i < 10; i++) { float a = i * 2 * PI / 10, q = r * (0.3f + 0.6f * ease(h)); dust(m, cos(a) * q, 0.8f, sin(a) * q, 1.6f + 2.0f * clamp(h), 0.95f * (1 - clamp(h)), i + 20, t, 0); }
            rubble(m, 0, 0.6f, 0, r * 1.1f, 4.0f, 1.3f, h, 26, 9, 0);
            rubble(m, 0, 1.0f, 0, r * 0.7f, 3.0f, 0.9f, end, 14, 31, 0);
        }
    }
}
