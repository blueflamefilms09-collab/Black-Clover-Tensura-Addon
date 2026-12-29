package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Star Magic: solid gold stars, constellation lines, falling stars and blocky star things; dark stars for the Atrum pages, black ones for the anti-magic. */
final class StarSpells extends MagicArt {
    private static final String[] PAGES = {"starfall", "constellation", "comet", "star_shield", "supernova", "quartile_flagellum", "star_conjunction", "never_never_land", "star_beam", "orbit_barrage",
        "stardust_field", "meteor_swarm", "star_seed", "quartile_scutum", "quartile_hasta", "black_neverland", "quintile_atrum_scutum", "quintile_atrum_hasta", "quintile_atrum_flagellum", "star_shot", "twinkle_dart", "star_chain"};
    private static final int KIT = NAMES.length - 1;
    private static final PaintFigure GOLD_STAR = new PaintFigure("star_gold", KIT), NIGHT_STAR = new PaintFigure("star_night", KIT), ANTI_STAR = new PaintFigure("star_anti", KIT), IMP = new PaintFigure("star_imp", KIT),
        ROCK = new PaintFigure("star_rock", KIT), EMBER = new PaintFigure("star_ember", KIT), TIP = new PaintFigure("star_tip", KIT), TIPN = new PaintFigure("star_tipn", KIT), MOON_FIG = new PaintFigure("star_moon", KIT);
    private static final int WHITE_ = 0xFFFFFDF0, PALE = 0xFFFFF0A0, GOLD = 0xFFFFC62E, DEEP = 0xFFB86A06, ORANGE = 0xFFFF7A18, RED = 0xFFD8241C, NAVY = 0xFF150E46, BLUE = 0xFF3E6CF0, SKY = 0xFF8CD0FF,
        VIOLET = 0xFF9A5CFF, LILAC = 0xFFD8BCFF, INK = 0xFF07040E, MINT = 0xFF54E8B0;

    @Override String[] pages() { return PAGES; }

    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        switch (spell) {
            case 1 -> constellation(m, t, dur, len);
            case 2 -> comet(m, t, dur, len);
            case 5 -> whip(m, t, dur, len, false);
            case 6 -> conjunction(m, t, dur, len);
            case 8 -> beam(m, t, dur, len);
            case 9 -> orbit(m, t, dur, len);
            case 12 -> seed(m, t, dur, len);
            case 13 -> scutum(m, t, dur, len, p, 4);
            case 14 -> hasta(m, t, dur, len, false);
            case 16 -> scutum(m, t, dur, len, p, 5);
            case 17 -> hasta(m, t, dur, len, true);
            case 18 -> whip(m, t, dur, len, true);
            case 19 -> starShot(m, t, dur, len);
            case 20 -> twinkle(m, t, dur, len);
            case 21 -> starChain(m, t, dur, len);
            default -> { return false; }
        }
        return true;
    }

    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        switch (spell) {
            case 0 -> starfall(m, t, dur, r);
            case 4 -> supernova(m, t, dur, r);
            case 7 -> neverland(m, t, dur, r);
            case 10 -> stardust(m, t, dur, r);
            case 11 -> meteor(m, t, dur, r);
            case 15 -> black(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }

    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        switch (spell) {
            case 1 -> map(m, t, dur, p);
            case 2 -> cometHit(m, t, dur, p);
            case 3 -> shield(m, t, dur, p);
            case 9 -> pop(m, t, dur, p);
            case 19 -> shotHit(m, t, dur, p);
            case 20 -> twinkleMark(m, t, dur, p);
            default -> { return false; }
        }
        return true;
    }

    // ------------------------------------------------------------------ shared pieces
    /** A blocky model that turns its face to you; {@code spin} rolls it, {@code s} = blocks per model unit (a star is 24 units across). */
    private static void fig(MagicMesh m, PaintFigure f, float x, float y, float z, float s, float spin) {
        if (s <= 0.002f) return;
        float dx = m.eye(0) - x, dy = m.eye(1) - y, dz = m.eye(2) - z, h = len(dx, dz, 0);
        PaintFigure.rest(); PaintFigure.bend(0, 0, 0, spin);
        f.draw(m, x, y, z, s, (float) Math.atan2(dx, dz), -(float) Math.atan2(dy, h), -99, 99, .1f, 0xFFFFFFFF);
    }

    /** A small solid star with a raised middle, turned to you. */
    private static void pip(MagicMesh m, float x, float y, float z, float r, float spin, int dark, int light, int edge) {
        if (r <= 0.02f) return;
        star(m, x, y, z, m.eye(0) - x, m.eye(1) - y, m.eye(2) - z, r, spin, dark, light, edge);
    }

    /** A constellation line: a dark rim, a solid coloured rod and a thin bright heart. */
    private static void line(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float w, int rim, int body, int core, float a) {
        if (a <= 0.02f || w <= 0.004f) return;
        m.point(x0, y0, z0, w * 2.2f, alpha(rim, 0.6f * a)); m.point(x1, y1, z1, w * 2.2f, alpha(rim, 0.6f * a)); m.ribbon(SOFT, false, 0, 0.5f);
        m.point(x0, y0, z0, w, alpha(body, a)); m.point(x1, y1, z1, w, alpha(body, a)); m.ribbon(RIBBON, false, 0, 0.5f);
        m.point(x0, y0, z0, w * 0.4f, alpha(core, a)); m.point(x1, y1, z1, w * 0.4f, alpha(core, a)); m.ribbon(RIBBON, true, 0, 0.5f);
    }

    /** An anti-magic rod: black in the middle, its edge burning. */
    private static void rod(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float w, int edge, float a) {
        line(m, x0, y0, z0, x1, y1, z1, w, edge, edge, 0, a);
        m.point(x0, y0, z0, w * .6f, alpha(INK, a)); m.point(x1, y1, z1, w * .6f, alpha(INK, a)); m.ribbon(RIBBON, false, 0, .5f);
    }

    /** A flat five-pointed star lying across a direction: a mark on the ground, a sheet of light. */
    private static void flat(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float r, float spin, int mid, int tip, boolean glow) {
        if (r <= 0.02f) return;
        axes(nx, ny, nz);
        for (int i = 0; i < 5; i++) {
            float a = spin + TAU * i / 5;
            m.node(x, y, z, .5f, .5f, mid);
            corner(m, x, y, z, a - TAU / 10, r * 0.4f, mid);
            corner(m, x, y, z, a + TAU / 10, r * 0.4f, mid);
            corner(m, x, y, z, a, r, tip);
            m.net(MOON, glow, 2);
        }
    }
    private static void corner(MagicMesh m, float x, float y, float z, float a, float r, int c) { float u = cos(a) * r, v = sin(a) * r; m.node(x + F[3] * u + F[6] * v, y + F[4] * u + F[7] * v, z + F[5] * u + F[8] * v, .5f + .4f * cos(a), .5f + .4f * sin(a), c); }

    /** The edge of a five-pointed star on the ground: dark rim, bright heart. */
    private static void outline(MagicMesh m, float y, float r, float spin, float w, int rim, int body, int core, float a) {
        for (int i = 0; i < 10; i++) {
            float g = -spin + TAU * i / 10, h = -spin + TAU * (i + 1) / 10, q = i % 2 == 0 ? r : r * .4f, o = i % 2 == 0 ? r * .4f : r;
            line(m, cos(g) * q, y, sin(g) * q, cos(h) * o, y, sin(h) * o, w, rim, body, core, a);
        }
    }

    /** A see-through pane between four corners. */
    private static void pane(MagicMesh m, float ax, float ay, float az, float bx, float by, float bz, float cx, float cy, float cz, float dx, float dy, float dz, int c, int d) {
        m.node(ax, ay, az, .5f, .5f, c); m.node(bx, by, bz, .5f, .5f, c); m.node(dx, dy, dz, .5f, .5f, d); m.node(cx, cy, cz, .5f, .5f, d); m.net(SOFT, false, 2);      // the middle of the soft blot: one even colour that may be thin
    }

    // ------------------------------------------------------------------ the three single shots
    /** Star Shot, one for each of the fan: a wide spinning gold star with two ribbons screwing round its path and little stars dropping behind. */
    private void starShot(MagicMesh m, float t, float dur, float len) {
        float x = Math.min(len, 1.8f + 1.8f * t), on = 1 - smooth((t - dur + 4) / 4), born = ease((t + 1) / 3);
        float k = t / 7;
        if (k < 1) flat(m, 1.9f, 0, 0, 1, 0, 0, 2.3f * ease(t / 3), t * .12f, alpha(PALE, .85f * (1 - k)), alpha(DEEP, .7f * (1 - k)), false);      // the star it leaves the page through
        if (on <= 0) return;
        float back = Math.min(x - 1.6f, 7f);
        if (back > .3f) {
            for (int o = 0; o < 2; o++) {
                for (int i = 0; i <= 8; i++) { float f = i / 8f; m.point(x - back * f, 0, 0, (o == 0 ? .62f : .22f) * (1 - f * .9f), alpha(o == 0 ? blend(GOLD, DEEP, f) : WHITE_, (o == 0 ? .8f : 1) * on * (1 - f))); }
                m.ribbon(o == 0 ? FLAME : RIBBON, o == 1, 1.2f, -t * .11f);
            }
            for (int s = 0; s < 2; s++) {
                for (int i = 0; i <= 14; i++) { float f = i / 14f, a = (x - back * f) * 1.3f + s * PI, q = 1.25f * sin(PI * clamp(f * .85f + .08f)); m.point(x - back * f, sin(a) * q, cos(a) * q, .16f * (1 - f), alpha(s == 0 ? PALE : GOLD, on * (1 - f * .7f))); }
                m.ribbon(RIBBON, false, 0, .5f);
            }
        }
        for (int s = -1; s < 2; s += 2) {                                              // two wings of light that run in from both sides to the head
            for (int o = 0; o < 2; o++) {
                for (int i = 0; i <= 12; i++) { float f = i / 12f, at = mix(1.9f, x, f); m.point(at, .45f * sin(PI * f), s * 2.6f * sin(PI * (float) Math.sqrt(f)) * born, (o == 0 ? .42f : .11f) * sin(PI * clamp(f * .9f + .05f)), alpha(o == 0 ? blend(ORANGE, GOLD, f * 1.5f) : WHITE_, (o == 0 ? .75f : 1) * on * (1 - smooth((t - 9) / 4)))); }
                m.ribbon(o == 0 ? FLAME : RIBBON, o == 1, 1.5f, -t * .12f);
            }
            float f = clamp(t / 9), at = mix(1.9f, x, f);
            pip(m, at, .45f * sin(PI * f), s * 2.6f * sin(PI * (float) Math.sqrt(f)), .5f * (1 - smooth((t - 9) / 4)), t * .5f * s, DEEP, GOLD, PALE);
        }
        for (int i = 0, n = m.some(7, 3); i < n; i++) {
            float at = x - 1.1f - i * 1.05f - frac(t * .2f) * .5f; if (at < 1.4f) continue;
            float a = i * 2.4f + t * .25f, q = .35f + .13f * i;
            pip(m, at, cos(a) * q - .03f * i * i, sin(a) * q, .3f * (1 - i / 9f) * on, a, DEEP, GOLD, PALE);
        }
        fig(m, GOLD_STAR, x, 0, 0, .085f * born * on, t * .6f);
        m.sprite(SPARK, true, x, 0, 0, 1.3f * born, -t * .1f, alpha(PALE, .7f * on));
    }

    /** Where a Star Shot strikes: one great star stands in the air over the foe, then breaks into its five points. */
    private void shotHit(MagicMesh m, float t, float dur, float p) {
        float nx = m.eye(0), ny = m.eye(1), nz = m.eye(2), grow = ease(t / 3), burst = smooth((t - 8) / (dur - 9)), on = 1 - smooth((t - dur + 7) / 7);
        float r = 2.6f * p * grow * (1 - burst);
        if (r > .05f) {
            star(m, 0, .25f, 0, nx, ny - .25f, nz, r, .15f * t - .6f, DEEP, GOLD, PALE);
            star(m, 0, .25f, 0, nx, ny - .25f, nz, r * .5f, -.2f * t, GOLD, PALE, WHITE_);
        }
        m.sprite(SPARK, true, 0, .25f, 0, 3.2f * p * (1 - smooth(t / 8)), .4f, WHITE_);
        for (int i = 0; i < 5; i++) {                                                     // the five points fly out whole
            float a = TAU * i / 5 + .3f, d = (.9f + 2.6f * ease((t - 4) / (dur - 6))) * p, s = sin(a), c = cos(a), y = .25f + s * d - 1.4f * burst * burst;
            if (t > 4) { thorn(m, 0, y, c * d, 0, s * 1.5f * p * on, c * 1.5f * p * on, .42f * p * on, DEEP, PALE); pip(m, 0, y - s * .3f, c * d - c * .3f, .5f * p * on, a + t * .5f, DEEP, GOLD, WHITE_); }
            m.point(0, .25f, 0, .02f, alpha(GOLD, 0)); m.point(0, y, c * d, .2f * p * on, alpha(GOLD, on * (1 - burst))); m.ribbon(SOFT, false, 0, .5f);
        }
        m.halo(0, .25f, 0, .5f * p, 1.9f * p, alpha(GOLD, .6f * on));
    }

    /** A four-pointed twinkle lying across the look line. */
    private static void glint4(MagicMesh m, float x, float y, float z, float r, float turn, int dark, int light) {
        if (r <= .03f) return;
        for (int i = 0; i < 4; i++) { float a = turn + i * PI / 2, l = i % 2 == 0 ? r : r * .66f, c = cos(a), d = sin(a); thorn(m, x, y, z, 0, c * l, d * l, l * .17f, dark, light); }
        m.sprite(SPARK, true, x, y, z, r * .9f, turn * .5f, alpha(WHITE_, .9f));
    }

    /** Twinkle Dart: one long white-blue needle of light with four fins; twinkles flash where it has passed. */
    private void twinkle(MagicMesh m, float t, float dur, float len) {
        float x = Math.max(1.8f, len * t / dur), on = 1 - smooth((t - dur + 4) / 4), born = ease((t + 1) / 3);
        float k = t / 8;
        if (k < 1) glint4(m, 1.8f, 0, 0, 2.8f * ease(t / 2) * (1 - k * k), .25f * k, BLUE, WHITE_);
        for (int i = 0, n = m.some(8, 4); i < n; i++) {
            float at = 2.6f + i * 2.1f, age = (t - at * dur / len) / 13;
            if (age <= 0 || age >= 1 || at > x) continue;
            float side = i % 2 == 0 ? 1 : -1, q = 1.0f + 1.0f * rnd(i, 4);
            glint4(m, at, .9f * (rnd(i, 5) - .3f), side * q, 1.35f * sin(PI * age), age, BLUE, i % 2 == 0 ? SKY : PALE);
        }
        if (on <= 0) return;
        float s = born * on, back = Math.min(x - 1.5f, 8f);
        if (back > .3f) for (int o = 0; o < 2; o++) {
            for (int i = 0; i <= 8; i++) { float f = i / 8f; m.point(x - back * f, 0, 0, (o == 0 ? .34f : .1f) * (1 - f), alpha(o == 0 ? SKY : WHITE_, (o == 0 ? .75f : 1) * on * (1 - f))); }
            m.ribbon(o == 0 ? SOFT : RIBBON, o == 1, 0, .5f);
        }
        for (int w = -1; w < 2; w += 2) {                                             // two fine threads that leave the hand wide apart and meet in the dart
            for (int i = 0; i <= 10; i++) { float f = i / 10f; m.point(mix(1.9f, x, f), 0, w * 2.5f * sin(PI * (float) Math.sqrt(f)) * born, .34f * sin(PI * clamp(f * .9f + .05f)), alpha(blend(BLUE, WHITE_, f), on * (1 - smooth((t - 10) / 6)))); }
            m.ribbon(RIBBON, false, 0, .5f);
        }
        point3(m, x, 0, 0, 3.2f * s, 0, 0, .44f * s, .7f, .15f, 1, 4, t * .3f, BLUE, WHITE_, 1);
        point3(m, x, 0, 0, -2.2f * s, 0, 0, .44f * s, .7f, .15f, 1, 4, t * .3f, BLUE, SKY, 1);
        for (int i = 0; i < 4; i++) { float a = t * .3f + i * PI / 2, c = cos(a), d = sin(a); point3(m, x - .2f, c * .18f, d * .18f, -.8f * s, c * 2.8f * s, d * 2.8f * s, .42f * s, .6f, .25f, .35f, 4, a, BLUE, PALE, 1); }
        glint4(m, x + .1f, 0, 0, 1.9f * s, t * .22f, BLUE, WHITE_);
        m.sprite(SPARK, true, x + .2f, 0, 0, (2.0f + .7f * sin(t * 1.9f)) * s, .5f, alpha(WHITE_, .9f * on));
    }

    /** The mark it leaves: four diamonds close on the foe and a tall twinkle hangs over its head while it glows. */
    private void twinkleMark(MagicMesh m, float t, float dur, float p) {
        float on = 1 - smooth((t - dur + 6) / 6), close = ease(t / 7), d = mix(3.4f, 1.7f, close) * p;
        m.sprite(SPARK, true, 0, 0, 0, 3.4f * p * (1 - smooth(t / 9)), .1f, WHITE_);
        m.wave(0, -.9f, 0, 0, 1, 0, 2.4f * p, clamp(t / 12), SKY);
        for (int i = 0; i < 4; i++) {
            float a = i * PI / 2 + PI / 4 + t * .06f, c = cos(a), s = sin(a), x = c * d, z = s * d, l = 1.2f * p * on;
            point3(m, x, 0, z, -c * l, 0, -s * l, .38f * p * on, .04f, .3f, .6f, 4, 0, BLUE, PALE, on);
            point3(m, x, 0, z, c * l * .55f, 0, s * l * .55f, .38f * p * on, .04f, .3f, .6f, 4, 0, BLUE, SKY, on);
        }
        float hi = 2.6f * p + .08f * sin(t * .5f), big = (2.5f + .3f * sin(t * .9f)) * p * close * on;
        line(m, 0, .9f, 0, 0, hi - big * .5f, 0, .09f * on, NAVY, SKY, WHITE_, close);
        m.facing(0, hi, 0, MARK);
        for (int i = 0; i < 4; i++) {
            float a = i * PI / 2, l = i % 2 == 0 ? big : big * .62f, c = cos(a), s = sin(a);
            thorn(m, 0, hi, 0, MARK[3] * s * l + MARK[6] * c * l, MARK[7] * c * l, MARK[5] * s * l + MARK[8] * c * l, l * .17f, BLUE, WHITE_);
        }
        m.sprite(SPARK, true, 0, hi, 0, big * 1.2f, .7f, alpha(WHITE_, on));
        m.halo(0, hi, 0, .3f, 1.3f * p, alpha(SKY, .7f * on));
        for (int i = 0, n = m.some(6, 3); i < n; i++) { float f = frac(t / 13 + i * .37f), a = i * 2.4f; pip(m, cos(a) * d * .8f, -.7f + 2f * f, sin(a) * d * .8f, .17f * sin(PI * f) * on, a + t * .2f, BLUE, SKY, WHITE_); }
    }
    private static final float[] MARK = new float[10];

    /** Star Chain: links of gold with stars strung on them swing out to the foe, wind round it and are pinned by five stars. */
    private void starChain(MagicMesh m, float t, float dur, float len) {
        float go = ease((t + .5f) / 5), end = 1 - smooth((t - dur + 7) / 7), tight = smooth((t - 5) / 7), pinch = 1 + .08f * sin(t * .7f) * tight;
        int n = 17;
        for (int i = 0; i < n; i++) {
            float f = go * i / (n - 1f), swing = sin(PI * f);
            X[i] = mix(.7f, len, f); Y[i] = mix(-.45f, -.1f, f) + swing * mix(2.4f, 1.5f, tight) + .4f * swing * sin(f * 6 - t * .5f) * (1 - tight); Z[i] = mix(.55f, 0, f) + swing * mix(2.8f, 1.7f, tight);
        }
        chain(m, n, 1.9f, m.some(30, 14), 0xFF8A4A04, GOLD, WHITE_, frac(t / 14), .1f, end);
        for (int i = 1; i <= 4; i++) {
            float f = i / 5f; if (f > go) continue;
            int k = Math.round(f / go * (n - 1));
            float x = X[k], y = Y[k], z = Z[k], r = (.85f + .1f * sin(t * .6f + i)) * end;
            pip(m, x, y, z, r, t * .2f + i, DEEP, GOLD, PALE); m.sprite(SPARK, true, x, y, z, r * 2, i, alpha(PALE, .5f * end));
        }
        if (t < 3) return;
        float wrap = ease((t - 3) / 6), rad = mix(1.7f, .72f, tight) * pinch;
        int k = 23;
        for (int i = 0; i < k; i++) {
            float f = wrap * i / (k - 1f), a = f * TAU * 2.4f + PI / 2 + t * .04f;
            X[i] = len + cos(a) * rad; Y[i] = -1.0f + 1.7f * f + .1f * sin(a); Z[i] = sin(a) * rad;
        }
        chain(m, k, 1.5f, m.some(36, 16), 0xFF8A4A04, GOLD, WHITE_, frac(t / 11), .15f, end);
        float fly = 1 - ease((t - 5) / 5), lock = clamp((t - 9) / 9);
        for (int i = 0; i < 5; i++) {                                                  // the five pins
            float a = TAU * i / 5 + .5f, q = rad * 1.12f + 2.2f * fly, x = len + cos(a) * q, z = sin(a) * q, y = -.55f + .28f * i + 1.2f * fly;
            fig(m, GOLD_STAR, x, y, z, .044f * ease((t - 4) / 3) * end, t * .15f * fly + i);
            m.sprite(SPARK, true, x, y, z, 1.6f * (1 - lock) * smooth((t - 9) / 2), i, alpha(WHITE_, end));
        }
        float high = ease((t - 7) / 5) * end;                                          // the seal over the foe's head, seen past your own
        if (high > .02f) {
            line(m, len, .7f, 0, len, 2.9f, 0, .1f, DEEP, GOLD, WHITE_, high);
            fig(m, GOLD_STAR, len, 2.9f, 0, .12f * high, t * .1f);
            m.sprite(SPARK, true, len, 2.9f, 0, 2.4f * high, -t * .1f, alpha(PALE, .6f * end));
        }
        m.sign(SOFT, false, len, -1.45f, 0, 0, 1, 0, 1.9f * wrap, 0, alpha(NAVY, .5f * end));
        flat(m, len, -1.42f, 0, 0, 1, 0, 1.7f * ease((t - 8) / 5), t * .03f, alpha(PALE, .7f * end), alpha(GOLD, .5f * end), false);
        m.halo(len, 0, 0, .6f, 2.0f, alpha(GOLD, .45f * end * tight));
    }

    // ------------------------------------------------------------------ the old book
    /** Starfall: gold stars drop slantwise out of the sky, each with a long tail, and stamp a star into the ground. */
    private void starfall(MagicMesh m, float t, float dur, float r) {
        float on = 1 - smooth((t - dur + 5) / 5);
        m.sign(SOFT, false, 0, .03f, 0, 0, 1, 0, r * 1.2f, 0, alpha(NAVY, .4f * on * smooth(t / 3 + .3f)));
        for (int i = 0; i < 5; i++) {
            float a = i * 2.4f + 1.1f, q = r * (0.25f + 0.17f * i), x = cos(a) * q, z = sin(a) * q, land = 5 + i * 2.8f, u = (t - land + 6) / 6;
            if (u < 0) continue;
            if (u < 1) {
                float f = u * u * 0.4f + u * 0.6f, sx = x + 3.2f, sy = 9.5f, px = mix(sx, x, f), py = mix(sy, 0.7f, f);
                float dx = (sx - x), dy = sy - 0.7f, l = len(dx, dy, 0); dx /= l; dy /= l;
                for (int o = 0; o < 3; o++) {
                    float w = o == 0 ? 1.15f : o == 1 ? .55f : .18f, tl = o == 0 ? 3.8f : o == 1 ? 5f : 3f;
                    m.point(px, py, z, w, alpha(o == 0 ? DEEP : o == 1 ? GOLD : WHITE_, o == 0 ? .7f : .95f)); m.point(px + dx * tl, py + dy * tl, z, .02f, alpha(o == 0 ? NAVY : GOLD, 0));
                    m.ribbon(o == 0 ? FLAME : RIBBON, o == 2, 1, -t * .12f);
                }
                fig(m, GOLD_STAR, px, py, z, .105f, t * .55f + i);
                m.sprite(SPARK, true, px, py, z, 1.5f, t * .1f, alpha(PALE, .8f));
            } else {
                float h = t - land, k = clamp(h / 9), left = (1 - smooth((h - 6) / 8)) * on;
                if (left <= 0) continue;
                flat(m, x, .06f, z, 0, 1, 0, 2.1f * ease(h / 3), i * 1.3f, alpha(PALE, left), alpha(DEEP, left), false);
                flat(m, x, .09f, z, 0, 1, 0, 1.1f * ease(h / 3), i * 1.3f, alpha(WHITE_, left), alpha(GOLD, left), false);
                fig(m, GOLD_STAR, x, .7f + 1.5f * ease(h / 5), z, .095f * left * (1 - .4f * k), h * .2f);
                m.wave(x, .15f, z, 0, 1, 0, 2.2f, k, GOLD);
                m.sprite(SPARK, true, x, .8f, z, 3f * (1 - k), 0, alpha(WHITE_, 1 - k));
                for (int s = 0, n = m.some(5, 3); s < n; s++) { float g = s * 1.26f + i, d = 1.9f * ease(k); pip(m, x + cos(g) * d, .3f + 4.8f * k * (1 - k), z + sin(g) * d, .36f * (1 - k), g + t * .4f, DEEP, GOLD, PALE); }
            }
        }
    }

    /** Constellation: a star figure draws itself from the hand to the foe, star by star, lines between them. */
    private void constellation(MagicMesh m, float t, float dur, float len) {
        float on = 1 - smooth((t - dur + 5) / 5), px = 1.6f, py = 0, pz = -.5f;
        for (int k = 0; k <= 6; k++) {
            float f = k / 6f, x = k == 0 ? 1.6f : mix(1.6f, len, f), z = k == 6 ? 0 : (k % 2 == 0 ? -1 : 1) * (1.5f + .7f * rnd(k, 3)), y = k == 6 ? 0 : (k % 3 == 0 ? -.3f : k % 3 == 1 ? 1.1f : .4f);
            if (k == 0) z = -1.2f;
            float born = k * 1.15f, g = clamp(t - born + 1);
            if (k > 0) { float e = clamp((t - born + 1.2f) / 1.4f); if (e > 0) line(m, px, py, pz, mix(px, x, e), mix(py, y, e), mix(pz, z, e), .16f * (on * .5f + .5f), NAVY, BLUE, WHITE_, on); }
            if (g > 0) {
                float r = (k == 6 ? 1.1f : k % 3 == 1 ? .75f : .5f) * on * (1 + .8f * clamp(1 - (t - born) / 3));
                m.halo(x, y, z, .4f, r * 1.6f, alpha(BLUE, .7f * on));
                pip(m, x, y, z, r, t * .12f + k, DEEP, GOLD, WHITE_);
                m.sprite(SPARK, true, x, y, z, r * 1.5f, t * .05f + k, alpha(WHITE_, .7f * on));
            }
            px = x; py = y; pz = z;
        }
    }

    /** The end of a constellation: a five-star sign snaps shut round the foe and bursts apart. */
    private void map(MagicMesh m, float t, float dur, float p) {
        float grow = ease(t / 5), fly = smooth((t - 9) / (dur - 9)), r = 2.4f * p * grow * (1 + .6f * fly), a = 1 - fly;
        for (int i = 0; i < 5; i++) {
            float g = TAU * i / 5 + 1.571f + t * .03f, h = TAU * (i + 2) / 5 + 1.571f + t * .03f;
            line(m, 0, .8f + sin(g) * r, cos(g) * r, 0, .8f + sin(h) * r, cos(h) * r, .32f, NAVY, BLUE, WHITE_, a);
            pip(m, 0, .8f + sin(g) * r, cos(g) * r, .65f * p * a, g, DEEP, GOLD, WHITE_);
        }
        m.sprite(SPARK, true, 0, 0, 0, 2.2f * p * clamp(1 - t / 8), 0, WHITE_);
        flat(m, -.05f, .8f, 0, 1, 0, 0, r * .55f, -t * .05f, alpha(PALE, .9f * a), alpha(DEEP, a), true);
    }

    /** Comet: a great lump of star rock wrapped in blue-white light, dragging three tails; ice rings at the hand. */
    private void comet(MagicMesh m, float t, float dur, float len) {
        float x = len * t / dur, on = 1 - smooth((t - dur + 4) / 4), side = 1 - ease(t / (dur * .9f)), oy = 1.9f * side, oz = -2.1f * side;
        for (int i = 0; i < 2; i++) { float k = clamp((t - i * 2) / 9); if (k < 1) ripple(m, 1.8f + i, oy * .5f, oz * .5f, 1, 0, 0, 3f - .6f * i, k, i == 0 ? SKY : WHITE_); }
        if (on <= 0) return;
        float back = Math.min(x - 1.2f, 9f), cx = Math.max(x, 1.6f);
        for (int o = 0; o < 3 && back > .3f; o++) {
            for (int s = o == 1 ? -1 : 1, q = -1; q <= 1; q += 2) {
                for (int i = 0; i <= 7; i++) { float f = i / 7f, spread = o == 0 ? 0 : (o == 1 ? 3f : 1.5f) * q * f; m.point(cx - back * f * (o == 0 ? 1.1f : 1), oy + (o == 2 ? spread : spread * .25f) + .12f * sin(f * 9 - t + o) * f + .5f * side * f, oz + (o == 1 ? spread : spread * .2f) - .5f * side * f, (o == 0 ? 1.5f : .5f) * (1 - f * .8f), alpha(blend(o == 0 ? SKY : WHITE_, BLUE, f * 1.6f), on * (1 - f) * (o == 0 ? .95f : .9f))); }
                m.ribbon(o == 0 ? FLAME : RIBBON, o != 0, 1.3f, -t * .1f);
                if (o == 0) break;
            }
        }
        float s = .10f * Math.min(1, .35f + t / 4) * on;
        m.halo(cx, oy, oz, 1, 2.8f, alpha(BLUE, .9f * on));
        PaintFigure.rest(); PaintFigure.bend(0, 0, 0, t * .35f);
        ROCK.draw(m, cx, oy, oz, s * 1.45f, PI / 2, 0, -99, 99, .1f, 0xFFFFFFFF);
        m.ring(1.3f, .05f, alpha(WHITE_, .9f * on)); m.ring(.6f, 1.25f, alpha(SKY, .8f * on)); m.ring(-.8f, 1.45f, alpha(BLUE, .5f * on)); m.ring(-2.6f, .7f, alpha(BLUE, 0));
        m.turned(FLAME, true, cx, oy, oz, 1, 0, 0, 12, 3, 1, t * .12f, t * .05f, .3f, RIM);
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float k = frac(t * .09f + rnd(i, 5)), a = i * 2.4f, q = .5f + 1.6f * k; float bx = cx - 5 * k; if (bx > 1.5f) pip(m, bx, oy + cos(a) * q * 1.5f, oz + sin(a) * q * 1.5f, .34f * (1 - k) * on, a + t * .3f, BLUE, SKY, WHITE_); }
    }

    /** The comet breaks: a crown of blue crystal stands out of the hit, rock flies, a wide ring runs off. */
    private void cometHit(MagicMesh m, float t, float dur, float p) {
        float r = 3 * p, k = t / dur, grow = ease(t / 4), fade = 1 - smooth((t - 10) / (dur - 10));
        m.sign(CRACK, false, 0, -.95f, 0, 0, 1, 0, r, 0, alpha(NAVY, fade));
        flat(m, 0, -.9f, 0, 0, 1, 0, r * .95f * grow, .3f, alpha(WHITE_, .9f * fade), alpha(BLUE, .8f * fade), false);
        m.wave(0, -.7f, 0, 0, 1, 0, r * 1.3f, clamp(t / 11), SKY); m.wave(0, .1f, 0, 0, 1, 0, r, clamp((t - 2) / 11), WHITE_);
        for (int i = 0; i < 9; i++) {
            float a = i * .698f, out = i % 2 == 0 ? .9f : .45f, h = (i % 2 == 0 ? 1.7f : 2.8f) * p * grow * fade + .05f, q = r * (i % 2 == 0 ? .55f : .22f);
            float x = cos(a) * q, z = sin(a) * q;
            point3(m, x, -1, z, cos(a) * out * h * .6f, h, sin(a) * out * h * .6f, .24f * p * fade + .01f, .5f, 1.1f, 1, 5, a, 0xFF10248C, 0xFF5AB4FF, fade);
            pip(m, x + cos(a) * out * h * .6f, -1 + h, z + sin(a) * out * h * .6f, .32f * p * fade, t * .3f + i, BLUE, SKY, WHITE_);
        }
        for (int i = 0, n = m.some(8, 4); i < n; i++) { float a = i * 2.4f, d = r * 1.2f * ease(k), y = -.4f + (7 + 2 * rnd(i, 2)) * k * (1 - k); stone(m, cos(a) * d, y, sin(a) * d, .26f * p * fade, t * .3f + i, i, 0xFF20264A, 0xFF7C8CC8); }
        m.light(0, 0, 0, 3 * p * (1 - k), BLUE, 1 - k);
        m.sprite(SPARK, true, 0, .4f, 0, 4.5f * p * clamp(1 - t / 9), .4f, WHITE_);
    }

    /** Star Shield: a cage of hard starlight turns round the body, five gold stars on its belt, thorns of light pointing out. */
    private void shield(MagicMesh m, float t, float dur, float p) {
        float in = ease(t / 9), on = in * (1 - smooth((t - dur + 10) / 10)), r = 1.95f * (0.4f + 0.6f * in) * (1 + 1.2f * smooth((t - dur + 10) / 10));
        if (on <= 0.01f) return;
        float spin = t * .055f + 3 * (1 - in);
        for (int i = 0; i < 3; i++) {                                                  // the crown, seen over the head
            float a = -spin * 1.6f + TAU * i / 3, b = a + TAU / 3;
            line(m, cos(a) * 1.3f, 2.0f, sin(a) * 1.3f, cos(b) * 1.3f, 2.0f, sin(b) * 1.3f, .05f, DEEP, GOLD, WHITE_, on);
            fig(m, GOLD_STAR, cos(a) * 1.3f, 2.0f, sin(a) * 1.3f, .05f * on, t * .1f + i);
        }
        flat(m, 0, -.97f, 0, 0, 1, 0, r * 1.15f, -spin * .5f, alpha(PALE, .25f * on), alpha(GOLD, .8f * on), false);
        for (int i = 0; i < 5; i++) {
            float a = spin + TAU * i / 5, b = a + TAU / 5, mid = a + TAU / 10;
            float x = cos(a) * r, z = sin(a) * r, x2 = cos(b) * r, z2 = sin(b) * r, mx = cos(mid) * r * .97f, mz = sin(mid) * r * .97f, y = -.2f + .08f * sin(t * .2f + i), y2 = -.2f + .08f * sin(t * .2f + i + 1);
            pane(m, x, y, z, x2, y2, z2, mx, -.92f, mz, x, -.92f, z, alpha(GOLD, .34f * on), alpha(PALE, .08f * on));
            line(m, x, y, z, x2, y2, z2, .05f, DEEP, GOLD, WHITE_, on);
            line(m, x, y, z, mx, -.92f, mz, .035f, DEEP, GOLD, WHITE_, on);
            line(m, mx, -.92f, mz, x2, y2, z2, .035f, DEEP, GOLD, WHITE_, on);
            fig(m, GOLD_STAR, x, y + .12f, z, .055f * on, t * .08f + i);
            pip(m, mx, -.85f, mz, .2f * on, t * .1f, DEEP, GOLD, WHITE_);
            thorn(m, x * 1.18f, y, z * 1.18f, cos(a) * .65f * on, 0, sin(a) * .65f * on, .12f * on, DEEP, PALE);
            float k = frac(t * .045f + i * .2f);
            m.sprite(SPARK, true, mx * .95f, -.9f + 1.5f * k, mz * .95f, .2f * on * (1 - k), k * 4, PALE);
        }
    }

    /** Supernova: every light rushes in, then the star goes off - a white-gold five-pointed blast over the whole ground and a shell of spikes. */
    private void supernova(MagicMesh m, float t, float dur, float r) {
        float fade = 1 - smooth((t - 14) / (dur - 14));
        if (t < 6) {
            float k = t / 6;
            for (int i = 0, n = m.some(14, 8); i < n; i++) {
                float a = i * TAU / n + rnd(i, 4), q = mix(r * .9f, 2.1f, k * k), y = .3f + 2.4f * rnd(i, 6);
                m.streak(RIBBON, true, cos(a) * q, mix(y, 1.3f, k), sin(a) * q, cos(a) * 2.6f, (y - 1.3f) * .4f, sin(a) * 2.6f, .2f, PALE, alpha(GOLD, 0));
                pip(m, cos(a) * q, mix(y, 1.3f, k), sin(a) * q, .35f, a + t, DEEP, GOLD, WHITE_);
            }
            float q = mix(r, 2.2f, k * k);
            ripple(m, 0, .1f, 0, 0, 1, 0, q * 1.1f, .4f, GOLD);
            return;
        }
        float h = t - 6, e = ease(h / 8), R = r * (.3f + .7f * e);
        flat(m, 0, .05f, 0, 0, 1, 0, R * 1.08f, h * .02f, alpha(GOLD, .1f * fade), alpha(RED, .35f * fade), false);
        outline(m, .12f, R * 1.08f, h * .02f, .11f, 0xFF7A1204, ORANGE, PALE, fade);
        flat(m, 0, .09f, 0, 0, 1, 0, R * .6f, h * .02f + TAU / 10, alpha(PALE, .35f * fade), alpha(ORANGE, .5f * fade), false);
        outline(m, .18f, R * .6f, h * .02f + TAU / 10, .09f, 0xFF8A3A04, GOLD, WHITE_, fade);
        m.wave(0, .3f, 0, 0, 1, 0, r * 1.15f, clamp(h / 12), GOLD); m.wave(0, .6f, 0, 0, 1, 0, r, clamp((h - 1) / 12), PALE);
        for (int i = 0, n = m.some(12, 8); i < n; i++) {                               // the crown of spikes that runs out
            float a = i * TAU / n + .26f, q = R * (i % 2 == 0 ? .92f : .68f), high = (i % 2 == 0 ? 3.2f : 2.2f) * e * fade + .02f, x = cos(a) * q, z = sin(a) * q;
            point3(m, x, 0, z, cos(a) * high * .7f, high, sin(a) * high * .7f, .24f * fade + .01f, 1.2f, .75f, 1, 4, a, 0xFFC0380A, 0xFFFFD24A, fade);
            float tx = x + cos(a) * high * .7f, tz = z + sin(a) * high * .7f;
            m.streak(RIBBON, true, x, .2f, z, tx - x, high - .2f, tz - z, .09f, alpha(GOLD, 0), alpha(WHITE_, fade));
            pip(m, tx, high, tz, .5f * fade, i + h * .25f, DEEP, GOLD, WHITE_);
        }
        for (int i = 0, n = m.some(16, 8); i < n; i++) {                               // rays out of the heart
            float a = i * 2.4f, up = .45f + .5f * rnd(i, 9), d = R * (.6f + .25f * rnd(i, 8)), dx = cos(a) * (1 - up * .4f), dz = sin(a) * (1 - up * .4f), from = Math.max(3f, d * .55f);
            m.streak(RIBBON, true, dx * from, 1.1f + up * from, dz * from, dx * (d - from), up * (d - from), dz * (d - from), .16f * fade, alpha(ORANGE, 0), alpha(PALE, fade));
            pip(m, dx * d, 1.1f + up * d, dz * d, .5f * fade, a + h * .3f, ORANGE, GOLD, WHITE_);
        }
        float shell = R * .9f, sa = .35f * fade * (1 - .6f * e);
        for (int i = 0; i <= 5; i++) { float g = 1.5708f * i / 5; m.ring(sin(g) * shell, Math.max(.01f, cos(g) * shell), alpha(blend(ORANGE, PALE, i / 5f), sa)); }
        m.turned(FLAME, true, 0, 0, 0, 0, 1, 0, 24, 6, 1, -h * .05f, h * .02f, .2f, RIM);
        if (h < 4) m.sprite(SPARK, true, 0, .5f, 0, r * .7f * (1 - h / 4), .5f, WHITE_);
    }

    // ------------------------------------------------------------------ the new pages
    /** Quartile Flagellum (and Atrum): a rope of starlight that joins the stars and cracks like a whip, three lashes. */
    private void whip(MagicMesh m, float t, float dur, float len, boolean dark) {
        float reach = ease((t + 1) / 4), on = 1 - smooth((t - dur + 4) / 4);
        if (on <= 0) return;
        int rim = dark ? INK : DEEP, body = dark ? VIOLET : GOLD, core = dark ? LILAC : WHITE_;
        for (int ghost = 2; ghost >= 1; ghost--) {                                   // where it was a moment ago: the sweep of the lash
            float a = on * (ghost == 1 ? .5f : .25f), u = t - ghost * 1.2f;
            for (int i = 0; i <= 14; i++) { float f = i / 14f * reach; m.point(f * len, wy(f, u, len), wz(f, u, len), (dark ? .42f : .32f) * sin(PI * clamp(.05f + .9f * f)), alpha(dark ? VIOLET : PALE, a * (.3f + .7f * f))); }
            m.ribbon(dark ? FLAME : SOFT, false, dark ? 2 : 0, dark ? -t * .1f : .5f);
        }
        for (int o = 0; o < 3; o++) {
            for (int i = 0; i <= 18; i++) {
                float f = i / 18f * reach, w = (dark ? .34f : .27f) * (1.15f - .7f * f);
                m.point(f * len, wy(f, t, len), wz(f, t, len), w * (o == 0 ? 2f : o == 1 ? 1 : .38f) * clamp(f * 8 + .1f), alpha(o == 0 ? rim : o == 1 ? body : core, on * (o == 0 ? .8f : 1)));
            }
            m.ribbon(o == 0 ? SOFT : RIBBON, o == 2, 0, .5f);
        }
        for (int k = 1; k <= 4; k++) {                                                 // the stars it runs through
            float f = k / 4f * reach, x = f * len, y = wy(f, t, len), z = wz(f, t, len), r = (k == 4 ? 1.2f : .85f) * on;
            if (x < 1.5f) continue;
            if (dark) { fig(m, NIGHT_STAR, x, y, z, r * .075f, t * .5f + k); for (int s = 0; s < 3; s++) { float g = t * .5f + k + s * 2.1f; thorn(m, x, y, z, 0, sin(g) * r * 1.5f, cos(g) * r * 1.5f, .13f * on, INK, VIOLET); } }
            else { pip(m, x, y, z, r, t * .4f + k, DEEP, GOLD, WHITE_); m.sprite(SPARK, true, x, y, z, r * 1.6f, t * .1f, alpha(PALE, .7f * on)); }
        }
        float x = reach * len, y = wy(reach, t, len), z = wz(reach, t, len);
        for (int s = 1; s <= 3; s++) {                                                 // the crack at the tip, one for each lash
            float k = (t - 4 * s) / 4;
            if (k >= 0 && k < 1) { ripple(m, x, y, z, 1, 0, 0, 2.2f, k, body); m.sprite(SPARK, true, x, y, z, 2.6f * (1 - k), s, core); }
        }
    }
    private static float wz(float f, float t, float len) { return sin(PI * f) * Math.min(3f, len * .4f) * cos(t * .52f + f * 3.4f) + .5f * sin(f * 11 - t * .9f) * f * (1 - f); }
    private static float wy(float f, float t, float len) { return sin(PI * f) * (1.2f + 1.3f * sin(t * .52f + f * 4.2f)) - .35f * (1 - f); }

    /** Conjunction: the star you hung pours a column of light down where you arrive; a thin star chart links the two places. */
    private void conjunction(MagicMesh m, float t, float dur, float len) {
        float out = 1 - smooth((t - dur + 7) / 7);
        float dep = clamp(t / 10);                                                     // the place you left: a star that closes on the ground
        if (dep < 1) {
            flat(m, 0, -.97f, 0, 0, 1, 0, 2.6f * (1 - dep * .6f), t * .25f, alpha(PALE, 1 - dep), alpha(BLUE, .9f * (1 - dep)), false);
            for (int i = 0; i < 5; i++) { float a = TAU * i / 5 + t * .25f, q = 2.2f * (1 - dep); pip(m, cos(a) * q, -.8f + 2.4f * dep, sin(a) * q, .3f * (1 - dep), a, BLUE, SKY, WHITE_); }
        }
        float px = 0, py = -.2f, pz = 0, a = 1 - smooth((t - 8) / 8);
        for (int k = 1; k <= 3; k++) {
            float x = len * k / 3f, z = k == 3 ? 0 : k == 1 ? 1.6f : -1.4f, y = k == 3 ? 2.8f : k == 1 ? .9f : 1.8f;
            line(m, px, py, pz, x, y, z, .07f, NAVY, BLUE, WHITE_, a);
            if (k < 3) pip(m, x, y, z, .55f * a, t * .2f, DEEP, GOLD, WHITE_);
            px = x; py = y; pz = z;
        }
        float top = 3.4f, drop = ease(t / 4);
        fig(m, GOLD_STAR, len, top, 0, .085f * out * (1 + .4f * clamp(1 - t / 4)), t * .3f);
        m.sprite(SPARK, true, len, top, 0, 2.6f * out, t * .05f, alpha(PALE, .8f));
        float w = 1.7f * out * (1 - .35f * smooth((t - 4) / 10));
        m.ring(0, w * .35f, alpha(PALE, .9f * out)); m.ring(-(top + 1) * drop * .5f, w, alpha(GOLD, .6f * out)); m.ring(-(top + 1) * drop, w * 1.15f, alpha(SKY, .5f * out));
        m.turned(STREAK, true, len, top, 0, 0, 1, 0, 14, 3, 1, -t * .12f, t * .04f, .15f, RIM);
        for (int i = 0; i < 5; i++) {
            float g = TAU * i / 5 + t * .09f, x = len + cos(g) * 1.6f, z = sin(g) * 1.6f;
            line(m, len + cos(g) * .25f, top, sin(g) * .25f, x, top - (top + 1) * drop, z, .09f * out, DEEP, GOLD, WHITE_, out);
        }
        float k = clamp((t - 2) / 8);
        flat(m, len, -.96f, 0, 0, 1, 0, 2.4f * ease(k), -t * .08f, alpha(WHITE_, .8f * out), alpha(GOLD, .9f * out), false);
        m.wave(len, -.8f, 0, 0, 1, 0, 3, clamp((t - 3) / 11), GOLD);
        for (int i = 0, n = m.some(8, 4); i < n; i++) { float q = frac(t * .08f + rnd(i, 3)), g = i * 2.4f + t * .1f; m.sprite(SPARK, true, len + cos(g) * 1.3f, -1 + 4 * q, sin(g) * 1.3f, .25f * (1 - q) * out, g, PALE); }
    }

    /** Never Never Land: a dream of night over the field - a blocky moon, stars hung on threads, a star chart on the ground and mint winds turning. */
    private void neverland(MagicMesh m, float t, float dur, float r) {
        float in = ease(t / 9), on = in * (1 - smooth((t - dur + 9) / 9)), R = r * (.35f + .65f * in);
        if (on <= 0.01f) return;
        m.sign(SOFT, false, 0, .03f, 0, 0, 1, 0, R * 1.15f, 0, alpha(NAVY, .55f * on));
        m.sign(SIGIL_HEAVEN, false, 0, .07f, 0, 0, 1, 0, R, t * .012f, alpha(MINT, .9f * on));
        m.sign(SIGIL_STAR, false, 0, .09f, 0, 0, 1, 0, R * .62f, -t * .02f, alpha(PALE, .85f * on));
        for (int i = 0; i < 8; i++) {
            float a = TAU * i / 8 + t * .012f, b = a + TAU / 8;
            line(m, cos(a) * R, .15f, sin(a) * R, cos(b) * R, .15f, sin(b) * R, .06f, NAVY, BLUE, WHITE_, on);
            fig(m, GOLD_STAR, cos(a) * R, 1.0f + .25f * sin(t * .2f + i * 2), sin(a) * R, .04f * on, t * .06f + i);
        }
        for (int i = 0; i < 4; i++) {                                                  // the winds
            for (int o = 0; o < 2; o++) {
                for (int q = 0; q <= 12; q++) { float f = q / 12f, a = t * .11f + i * 1.571f + f * 2.6f, rr = R * (.95f - .6f * f); m.point(cos(a) * rr, .15f + 4f * f * f * in, sin(a) * rr, (o == 0 ? .3f : .08f) * sin(PI * clamp(.05f + .93f * f)), alpha(o == 0 ? MINT : WHITE_, on * (o == 0 ? .65f : .85f))); }
                m.ribbon(o == 0 ? FLAME : RIBBON, o == 1, 2, -t * .08f);
            }
        }
        for (int i = 0, n = m.some(12, 8); i < n; i++) {                              // stars on threads
            float a = i * 2.4f + .7f, q = R * (.25f + .65f * rnd(i, 13)), y = 2.3f + 2.4f * rnd(i, 14) + .3f * sin(t * .18f + i), x = cos(a) * q, z = sin(a) * q;
            m.point(x, y, z, .025f, alpha(SKY, on * .8f)); m.point(x, y + 2.2f, z, .012f, alpha(SKY, 0)); m.ribbon(RIBBON, false, 0, .5f);
            pip(m, x, y, z, (.3f + .3f * rnd(i, 15)) * on, .25f * sin(t * .15f + i), DEEP, i % 3 == 0 ? SKY : GOLD, WHITE_);
        }
        fig(m, MOON_FIG, 0, 4.6f - .8f * in + .15f * sin(t * .1f), 0, .125f * on, -.35f + .12f * sin(t * .07f));
        m.halo(0, 3.9f, 0, .6f, 3f, alpha(PALE, .4f * on));
    }

    /** Star Beam: a hard five-sided bar of gold light, star-shaped rings running down it, a star sign at the mouth. */
    private void beam(MagicMesh m, float t, float dur, float len) {
        float reach = mix(2, len, ease((t - 1) / 4)), on = 1 - smooth((t - dur + 6) / 6), w = on * (.75f + .25f * clamp(1 - (t - 4) / 4)) * ease(t / 3);
        float mouth = ease(t / 3) * on, spin = t * .22f;
        for (int i = 0; i < 5; i++) {
            float a = spin + TAU * i / 5, b = spin + TAU * (i + 2) / 5;
            line(m, 1.9f, sin(a) * 1.5f * mouth, cos(a) * 1.5f * mouth, 1.9f, sin(b) * 1.5f * mouth, cos(b) * 1.5f * mouth, .12f, DEEP, GOLD, WHITE_, on);
        }
        if (t < 1 || w <= 0.02f) return;
        for (int o = 0; o < 2; o++) {
            float rr = (o == 0 ? .85f : .5f) * w;
            m.ring(0, .02f, alpha(PALE, on)); m.ring(1f, rr, alpha(o == 0 ? GOLD : WHITE_, o == 0 ? .85f : 1)); m.ring(reach - 2.1f, rr, alpha(o == 0 ? GOLD : WHITE_, o == 0 ? .85f : 1)); m.ring(reach - 1.9f, .02f, alpha(PALE, .5f * on));
            m.turned(o == 0 ? MOON : RIBBON, o != 0, 1.9f, 0, 0, 1, 0, 0, 5, 1, 3, -t * .2f, t * .05f * (o == 0 ? 1 : -1), .3f, o == 0 ? RIM : EVEN);
        }
        for (int k = 0; k < 2; k++) {
            for (int i = 0; i <= 14; i++) { float f = i / 14f, x = mix(1.9f, reach, f), a = x * .85f - t * .9f + k * PI; m.point(x, sin(a) * 1.6f * w, cos(a) * 1.6f * w, .2f * w, alpha(SKY, on)); }
            m.ribbon(RIBBON, true, 0, .5f);
        }
        for (int i = 0, n = m.some(5, 3); i < n; i++) {                                // the star rings that travel
            float f = frac(t * .09f + i / (float) n), x = mix(2.5f, reach, f);
            flat(m, x, 0, 0, 1, 0, 0, (2.1f - .3f * f) * w, t * .1f + i, alpha(PALE, .1f * on), alpha(GOLD, .9f * on), false);
        }
        fig(m, GOLD_STAR, reach, 0, 0, .1f * on * ease((t - 3) / 3), t * .3f);
        m.sprite(SPARK, true, reach, 0, 0, 3f * on, -t * .1f, alpha(PALE, .9f));
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float a = i * 2.4f, k = frac(t * .13f + rnd(i, 2)); m.streak(SPARK, true, reach, sin(a) * k * 2, cos(a) * k * 2, -.3f, sin(a) * .6f, cos(a) * .6f, .1f * (1 - k) * on, alpha(GOLD, 0), PALE); }
    }

    /** Orbit Barrage: a little star creature leaves the orbit at your shoulder and corkscrews into its own foe. */
    private void orbit(MagicMesh m, float t, float dur, float len) {
        float f = (float) Math.pow(clamp(t / (dur - 2)), 1.3), on = 1 - smooth((t - dur + 3) / 3);
        float k = clamp(t / 8);
        if (k < 1) {                                                                  // the orbit it leaves
            for (int i = 0; i <= 24; i++) { float a = TAU * i / 24; m.point(1.2f + .35f * cos(a), .1f + .55f * sin(a), 2.5f * cos(a), .12f, alpha(GOLD, 1 - k)); }
            m.ribbon(RIBBON, false, 0, .5f);
        }
        float phase = len * 1.7f;
        for (int o = 0; o < 2; o++) {
            for (int i = 0; i <= 10; i++) { float g = f - (1 - i / 10f) * Math.min(f, .42f), rr = 2.5f * (1 - g * g), a = phase + g * 6; m.point(1.2f + (len - 1.2f) * g, rr * sin(a) * .65f, rr * cos(a), (o == 0 ? .42f : .12f) * (i / 10f), alpha(o == 0 ? BLUE : WHITE_, on * (i / 10f))); }
            m.ribbon(o == 0 ? SOFT : RIBBON, false, 0, .5f);
        }
        float rr = 2.5f * (1 - f * f), a = phase + f * 6, x = 1.2f + (len - 1.2f) * f, y = rr * sin(a) * .65f, z = rr * cos(a);
        m.halo(x, y, z, .5f, 1.6f, alpha(GOLD, .8f * on));
        fig(m, IMP, x, y, z, .1f * on * Math.min(1, .4f + t / 3), .5f * sin(t * .9f + len));
        for (int i = 0; i < 3; i++) { float g = t * .7f + i * 2.1f; pip(m, x + cos(g) * .2f, y + sin(g) * .95f, z + cos(g) * .95f, .17f * on, g, DEEP, GOLD, WHITE_); }
    }

    /** The little star bursts: two crossed orbit rings close round the foe and throw off small stars. */
    private void pop(MagicMesh m, float t, float dur, float p) {
        float k = t / dur, a = 1 - smooth((t - 8) / (dur - 8)), out = ease(t / 5);
        m.halo(0, 0, 0, .4f * p, 2.2f * p, alpha(GOLD, a));
        m.sprite(SPARK, true, 0, 0, 0, 2.5f * p * clamp(1 - t / 7), .3f, WHITE_);
        for (int i = 0; i < 9; i++) {
            float g = TAU * i / 9 + .3f, d = (.4f + 1.1f * out) * p, long_ = (i % 2 == 0 ? 1.3f : .7f) * p * a;
            thorn(m, 0, sin(g) * d, cos(g) * d, 0, sin(g) * long_, cos(g) * long_, .17f * p * a, i % 2 == 0 ? DEEP : BLUE, i % 2 == 0 ? PALE : SKY);
        }
        fig(m, IMP, -.2f, (.3f + 1.6f * ease(k)) * p, 0, .13f * p * (1 - smooth((t - dur + 6) / 6)), t * .6f);
        for (int i = 0; i < 5; i++) { float g = TAU * i / 5 + t * .1f, d = 2.4f * p * ease(k); pip(m, cos(g) * d * .5f, sin(g * 2) * .6f + .4f * d * (1 - k), sin(g) * d, .45f * p * (1 - k), g + t * .5f, DEEP, GOLD, WHITE_); }
    }

    /** Stardust Field: a turning galaxy opens overhead and sifts glittering dust down onto a violet star-pool. */
    private void stardust(MagicMesh m, float t, float dur, float r) {
        float on = ease((t + 1) / 4) * (1 - smooth((t - dur + 6) / 6)), high = 5.2f;
        m.sign(SOFT, false, 0, .03f, 0, 0, 1, 0, r * 1.2f, 0, alpha(NAVY, .6f * on));
        m.sign(GALAXY, false, 0, .07f, 0, 0, 1, 0, r, -t * .03f, alpha(VIOLET, .95f * on));
        m.sign(SOFT, false, 0, high + .1f, 0, 0, -1, 0, r, 0, alpha(NAVY, .8f * on));
        m.sign(GALAXY, false, 0, high, 0, 0, -1, 0, r * .95f, t * .05f, alpha(LILAC, on));
        m.sign(GALAXY, true, 0, high - .15f, 0, 0, -1, 0, r * .6f, t * .09f, alpha(PALE, .8f * on));
        for (int o = 0; o < 2; o++) { m.ring(0, r * (1 - o * .03f), alpha(o == 0 ? VIOLET : SKY, on)); m.ring(.3f, r * (1.02f - o * .03f), alpha(VIOLET, 0)); m.turned(RIBBON, o == 1, 0, .05f, 0, 0, 1, 0, 24, 1, 1, 0, t * .02f, 0, EVEN); }
        for (int i = 0, n = m.some(10, 6); i < n; i++) {                               // falling veils of dust
            float a = i * 2.4f, q = r * (.2f + .75f * rnd(i, 21)), x = cos(a) * q, z = sin(a) * q, k = frac(rnd(i, 22) + t * .035f);
            m.point(x, high - high * k, z, .03f, alpha(PALE, on)); m.point(x + .3f, high - high * k + 2.2f, z, .28f, alpha(VIOLET, 0)); m.ribbon(SOFT, false, 0, .5f);
            pip(m, x, high - high * k, z, .3f * on, k * 6 + i, i % 2 == 0 ? DEEP : BLUE, i % 2 == 0 ? GOLD : SKY, WHITE_);
        }
        for (int i = 0, n = m.some(36, 14); i < n; i++) {                              // the dust itself
            float k = frac(rnd(i, 31) + t * (.02f + .02f * rnd(i, 32))), a = i * 2.4f + k * 1.5f, q = r * (float) Math.sqrt(rnd(i, 33));
            stone(m, cos(a) * q, high * (1 - k), sin(a) * q, (.055f + .05f * rnd(i, 34)) * on, t * .4f + i, i, i % 3 == 0 ? BLUE : DEEP, i % 3 == 0 ? LILAC : PALE);
            if (i % 3 == 0) m.sprite(SPARK, true, cos(a) * q, high * (1 - k), sin(a) * q, .24f * on * (.5f + .5f * sin(t + i)), 0, WHITE_);
        }
    }

    /** Meteor Swarm, one strike: the trail of fire still hangs in the air, the star rock sits in a burning crater, stones and smoke fly. */
    private void meteor(MagicMesh m, float t, float dur, float r) {
        float k = t / dur, fade = 1 - smooth((t - dur + 7) / 7), up = ease(t / 3);
        float tail = 1 - smooth(t / 14);
        for (int o = 0; o < 2 && tail > 0; o++) { m.point(0, .5f, 0, (o == 0 ? 1.2f : .45f), alpha(o == 0 ? RED : PALE, tail)); m.point(3, 5.5f, 0, (o == 0 ? .8f : .25f), alpha(o == 0 ? ORANGE : GOLD, .8f * tail)); m.point(6, 10.5f, 0, .05f, alpha(RED, 0)); m.ribbon(o == 0 ? FLAME : RIBBON, o == 1, 2, -t * .15f); }
        m.sign(SOFT, false, 0, .03f, 0, 0, 1, 0, r * 1.25f, 0, alpha(INK, .75f * fade));
        m.sign(CRACK, false, 0, .06f, 0, 0, 1, 0, r * 1.25f, .7f, alpha(INK, fade));
        flat(m, 0, .09f, 0, 0, 1, 0, r * up, .2f, alpha(PALE, fade * (1 - k)), alpha(RED, .9f * fade), false);
        for (int i = 0; i < 9; i++) { float a = i * .698f, q = r * .8f * up; stone(m, cos(a) * q, .15f + .2f * (i % 2), sin(a) * q, (.2f + .1f * (i % 3)) * fade * up, a, .5f, 0xFF241820, 0xFF8A5A4C); }
        if (fade > 0) { PaintFigure.rest(); EMBER.draw(m, 0, mix(1.4f, .7f, ease(t / 6)), 0, .1f * fade * up, t * .02f + .5f, .7f, -99, 99, .1f, 0xFFFFFFFF); }
        for (int i = 0, n = m.some(6, 4); i < n; i++) { float a = i * 2.4f + .5f, q = r * .5f; tongue(m, cos(a) * q, sin(a) * q, (3.8f - .3f * i) * up * fade, .75f, t, i * 5, i % 2 == 0 ? GOLD : ORANGE, RED); }
        for (int i = 0, n = m.some(9, 5); i < n; i++) { float a = i * 2.4f, d = r * 1.6f * ease(k), y = .3f + (8 + 4 * rnd(i, 3)) * k * (1 - k); stone(m, cos(a) * d, y, sin(a) * d, .15f * (1 - k), t * .5f + i, i, 0xFF241820, 0xFFC87848); m.streak(SPARK, true, cos(a) * d, y, sin(a) * d, -cos(a) * .7f, -.8f * (1 - 2 * k), -sin(a) * .7f, .12f * (1 - k), ORANGE, alpha(RED, 0)); }
        for (int i = 0, n = m.some(7, 4); i < n; i++) { float a = i * .9f, q = r * (.3f + .8f * ease(k)); m.billow(SMOKE, false, cos(a) * q, .5f + 1.4f * k, sin(a) * q, .9f + .6f * k, i, 1, 0, alpha(0xFF3A2A30, .6f * smooth(t / 3) * fade)); }
        m.wave(0, .25f, 0, 0, 1, 0, r * 1.4f, clamp(t / 10), ORANGE);
        if (t < 6) m.sprite(SPARK, true, 0, .9f, 0, r * 1.5f * (1 - t / 6), .3f, PALE);
    }

    /** Star Seed: a spark flies to the spot and unfolds into a hung star with four long rays and a thread to the ground. */
    private void seed(MagicMesh m, float t, float dur, float len) {
        float fly = ease(t / 8), x = mix(1.9f, len, fly), y = mix(-.2f, 1.9f, fly) + 1.4f * sin(PI * fly), z = -2.4f * sin(PI * fly);
        if (t < 10) {
            for (int o = 0; o < 2; o++) {
                for (int i = 0; i <= 10; i++) { float g = ease((t - (10 - i) * .45f) / 8), gx = mix(1.9f, len, g), gy = mix(-.2f, 1.2f, g) + 1.4f * sin(PI * g); m.point(gx, gy, -2.4f * sin(PI * g), (o == 0 ? .7f : .2f) * i / 10f, alpha(o == 0 ? BLUE : WHITE_, (i / 10f) * (1 - smooth((t - 7) / 3)))); }
                m.ribbon(o == 0 ? SOFT : RIBBON, o == 1, 0, .5f);
            }
        }
        float open = ease((t - 7) / 5), out = 1 - smooth((t - dur + 2) / 2), pop = 1 + .6f * span(t, 7, 9, 9, 13);
        m.halo(x, y, z, .5f, 2.4f, alpha(GOLD, .7f * out));
        fig(m, GOLD_STAR, x, y, z, (.04f + .075f * open) * pop * (.4f + .6f * out), open * 1.25f);
        if (open <= 0) return;
        for (int i = 0; i < 4; i++) { float a = i * 1.5708f, q = (i % 2 == 0 ? 4.2f : 3f) * open; line(m, x, y + sin(a) * .9f * open, cos(a) * .9f * open, x, y + sin(a) * q, cos(a) * q, .09f, DEEP, GOLD, WHITE_, out); }
        for (int i = 0; i < 4; i++) { float a = i * 1.5708f + t * .2f; pip(m, x + cos(a) * .4f, y + sin(a) * 2f * open, cos(a) * 2f * open, .34f * open * out, a, DEEP, GOLD, WHITE_); }
        line(m, x, y - 1, 0, x, -1.5f, 0, .06f, NAVY, SKY, WHITE_, .8f * open * out);
        flat(m, x, -1.46f, 0, 0, 1, 0, 2f * open, t * .1f, alpha(PALE, .5f * out), alpha(GOLD, .8f * out), false);
        float k = clamp((t - 8) / 7);
        if (t > 8 && k < 1) ripple(m, x, y, 0, 1, 0, 0, 2.8f, k, GOLD);
    }

    /** Quartile Scutum: four stars stand as corners of a wall of starlight. Quintile: Atrum Scutum: five dark stars, a pentagram in a night pane. */
    private void scutum(MagicMesh m, float t, float dur, float len, float p, int n) {
        boolean dark = n == 5;
        float W = (dark ? 4f : 3f) * p, H = (dark ? 3f : 2.5f) * p, go = ease(t / 8), brk = smooth((t - dur + 9) / 9), on = 1 - brk, draw = clamp((t - 5) / 8);
        int rim = dark ? INK : DEEP, body = dark ? VIOLET : GOLD, core = dark ? LILAC : WHITE_;
        for (int i = 0; i < n; i++) {
            int j = (i + 1) % n, k = (i + 2) % n;
            float z = cz(i, n) * W, y = cy(i, n) * H, z2 = cz(j, n) * W, y2 = cy(j, n) * H, z3 = cz(k, n) * W, y3 = cy(k, n) * H;
            float x = mix(2.6f, len, go), sz = z * (.6f + .4f * go), sy = y * (.6f + .4f * go);
            pane(m, len, y * draw, z * draw, len, y2 * draw, z2 * draw, len, 0, 0, len, 0, 0, alpha(dark ? NAVY : GOLD, (dark ? .6f : .18f) * draw * on), alpha(dark ? INK : PALE, (dark ? .4f : .06f) * draw * on));
            line(m, len, y, z, len, mix(y, y2, draw), mix(z, z2, draw), .11f, rim, body, core, on * clamp(t - 5));
            if (dark) line(m, len - .05f, y * .96f, z * .96f, len - .05f, mix(y, y3, draw) * .96f, mix(z, z3, draw) * .96f, .065f, INK, VIOLET, LILAC, on * clamp(t - 7));
            else {
                line(m, len - .05f, y * .48f, z * .48f, len - .05f, y2 * .48f, z2 * .48f, .06f, rim, body, core, on * draw);
                line(m, len - .03f, y * .48f * draw, z * .48f * draw, len - .03f, y * .93f, z * .93f, .045f, rim, body, core, on * draw);
            }
            fig(m, dark ? NIGHT_STAR : GOLD_STAR, x, sy + brk * sy * .5f, sz + brk * sz * .5f, (dark ? .09f : .082f) * on * (1 + .5f * span(t, 7, 9, 9, 14)), t * .04f + i);
            m.sprite(SPARK, true, x - .2f, sy, sz, .9f * on * (.7f + .3f * sin(t * .3f + i * 2)), 0, alpha(core, .7f));
            for (int q = 0; q < 2 && brk > 0; q++) { float f = (q + 1) / 3f; pip(m, len + brk * (rnd(i * 2 + q, 3) - .5f) * 2, mix(y, y2, f) - brk * brk * 3, mix(z, z2, f) * (1 + brk * .5f), .3f * (1 - brk), brk * 9 + i, rim, body, core); }
        }
        float c = ease((t - 9) / 6) * on;
        if (dark) { fig(m, NIGHT_STAR, len - .15f, 0, 0, .12f * c, -t * .03f); flat(m, len - .1f, 0, 0, 1, 0, 0, 2.3f * p * c, 1.571f, alpha(VIOLET, .55f * c), alpha(LILAC, .8f * c), false); }
        else { pip(m, len - .15f, 0, 0, 1.3f * p * c, 0, DEEP, GOLD, WHITE_); ripple(m, len - .1f, 0, 0, 1, 0, 0, 3f * p, frac(t * .04f), GOLD); }
        float flash = clamp(1 - Math.abs(t - 13) / 5);
        if (flash > 0) m.sprite(SPARK, true, len - .3f, 0, 0, 3.5f * p * flash, .4f, alpha(core, flash));
    }
    private static float cz(int i, int n) { return n == 4 ? (i == 0 || i == 3 ? -1 : 1) : sin(TAU * i / 5); }
    private static float cy(int i, int n) { return n == 4 ? (i < 2 ? 1 : -1) : cos(TAU * i / 5) * 1.05f + .05f; }

    /** Quartile Hasta: four stars square up, fold into one point and throw a great spear of light. Atrum: five dark stars and a black, violet-burning lance. */
    private void hasta(MagicMesh m, float t, float dur, float len, boolean dark) {
        int n = dark ? 5 : 4, rim = dark ? INK : DEEP, body = dark ? VIOLET : GOLD, core = dark ? LILAC : WHITE_;
        float wide = dark ? 1.3f : 1f, gather = clamp(t / 3), on = 1 - smooth((t - dur + 5) / 5);
        float q = 2.6f * (1 - .55f * gather), starOn = 1 - smooth((t - 4) / 5);
        for (int i = 0; i < n && starOn > 0; i++) {                                   // the stars that give their light
            float a = TAU * i / n + .785f + t * .12f, b = TAU * (i + (dark ? 2 : 1)) / n + .785f + t * .12f, y = sin(a) * q, z = cos(a) * q;
            line(m, 1.7f, y, z, 1.7f, sin(b) * q, cos(b) * q, .05f, rim, body, core, starOn);
            line(m, 1.7f, y, z, 2.8f, 0, 0, .04f, rim, body, core, starOn * gather);
            fig(m, dark ? NIGHT_STAR : GOLD_STAR, 1.7f, y, z, .055f * starOn, t * .3f + i);
        }
        if (t < 2) { m.sprite(SPARK, true, 2.6f, 0, 0, 1.4f * gather, t, core); return; }
        float boom = clamp((t - 2) / 8);
        if (boom < 1) { flat(m, 2.6f, 0, 0, 1, 0, 0, (1.6f + 2.2f * ease(boom)) * wide, t * .12f, alpha(core, 0), alpha(body, .85f * (1 - boom)), false); ripple(m, 2.6f, 0, 0, 1, 0, 0, 3.6f * wide, boom, core); }
        float go = ease((t - 2) / 5), head = mix(3f, len - 3.6f * wide, go), w = on * wide;
        for (int o = 0; o < 3; o++) {                                                  // the laser tail
            for (int i = 0; i <= 8; i++) { float f = i / 8f, x = mix(2.2f, head, f); m.point(x, 0, 0, (o == 0 ? 1.0f : o == 1 ? .42f : .14f) * w * (.25f + .75f * f), alpha(o == 0 ? (dark ? INK : ORANGE) : o == 1 ? body : core, on * (.35f + .65f * f) * (o == 0 ? .75f : 1))); }
            m.ribbon(o == 0 ? FLAME : RIBBON, o == 2, 3, -t * .2f);
        }
        for (int k = 0; k < (dark ? 3 : 2); k++) {
            for (int i = 0; i <= 18; i++) { float f = i / 18f, x = mix(2.2f, head, f), a = x * (dark ? .55f : .7f) - t * .8f + k * TAU / (dark ? 3 : 2); m.point(x, sin(a) * 1.25f * w * sin(PI * clamp(f * .9f + .05f)), cos(a) * 1.25f * w * sin(PI * clamp(f * .9f + .05f)), .09f * w, alpha(core, on * f)); }
            m.ribbon(RIBBON, !dark, 0, .5f);
        }
        for (int i = 1; i <= 4; i++) {                                                 // the rings it punches through the air
            float x = len * i / 4.6f, k = clamp((t - 2 - i * 1.1f) / 8);
            if (head >= x && k > 0 && k < 1) { ripple(m, x, 0, 0, 1, 0, 0, 2.4f * wide, k, body); flat(m, x, 0, 0, 1, 0, 0, (1.1f + 1.2f * k) * wide, i + .3f, alpha(core, .05f), alpha(body, .8f * (1 - k)), false); }
        }
        m.halo(head + 1.4f * wide, 0, 0, .8f, 2.3f * wide, alpha(dark ? VIOLET : GOLD, .8f * on));
        PaintFigure.rest(); PaintFigure.bend(0, 0, 0, -PI / 2);
        (dark ? TIPN : TIP).draw(m, head, 0, 0, (dark ? .17f : .14f) * on, 0, t * .45f, -99, 99, .1f, 0xFFFFFFFF);
        float hit = clamp((t - 7) / 5);
        if (t > 7) {
            flat(m, len, 0, 0, 1, 0, 0, 2.6f * wide * ease(hit * 2), t * .1f, alpha(core, .7f * on), alpha(body, on), false);
            m.sprite(SPARK, true, len - .2f, 0, 0, 3.4f * wide * on, -t * .1f, alpha(core, .9f));
        }
    }

    /** Black Neverland: six black anti-magic stars lock into a dome, black chords edged in red; the red fades when the anti-magic is spent. */
    private void black(MagicMesh m, float t, float dur, float r) {
        float in = ease(t / 8), gone = smooth((t - dur + 8) / 8), on = 1 - gone, anti = 1 - smooth((t - .76f * dur) / 6), R = r * (.3f + .7f * in);
        if (on <= 0.01f) return;
        int hot = blend(BLUE, RED, anti) | 0xFF000000;
        m.sign(SOFT, false, 0, .03f, 0, 0, 1, 0, R * 1.1f, 0, alpha(INK, .75f * on));
        m.sign(SIGIL_STAR, false, 0, .06f, 0, 0, 1, 0, R * .98f, t * .01f, alpha(hot, on));
        float H = R * .85f, spin = t * .012f;
        for (int i = 0; i < 6; i++) {                                                  // five round the rim at half height, the sixth on top
            float a = TAU * i / 5 + spin, b = a + TAU / 5, x = i == 5 ? 0 : cos(a) * R * .86f, z = i == 5 ? 0 : sin(a) * R * .86f, y = i == 5 ? H : H * .5f;
            if (i < 5) {
                float x2 = cos(b) * R * .86f, z2 = sin(b) * R * .86f, mx = cos(a + TAU / 10) * R, mz = sin(a + TAU / 10) * R;
                float draw = clamp((t - 4) / 7);
                rod(m, x, y, z, mix(x, x2, draw), y, mix(z, z2, draw), .24f, hot, on * draw);
                rod(m, x, y, z, x * (1 - draw), mix(y, H, draw), z * (1 - draw), .24f, hot, on * draw);
                rod(m, x, y, z, mix(x, mx, draw), mix(y, .1f, draw), mix(z, mz, draw), .2f, hot, on * draw);
                rod(m, x2, y, z2, mix(x2, mx, draw), mix(y, .1f, draw), mix(z2, mz, draw), .2f, hot, on * draw);
                pane(m, x, y, z, x2, y, z2, 0, H, 0, 0, H, 0, alpha(INK, .16f * draw * on), alpha(INK, .05f * draw * on));
                pane(m, x, y, z, x2, y, z2, mx, .1f, mz, mx, .1f, mz, alpha(INK, .15f * draw * on), alpha(INK, .55f * draw * on));
            }
            float land = clamp((t - i) / 6);
            fig(m, ANTI_STAR, x, y + 7 * (1 - ease(land)) , z, .15f * on * clamp(land * 3), t * .05f * (i % 2 == 0 ? 1 : -1) + i);
            m.halo(x, y, z, .6f, 2.2f, alpha(hot, .55f * on));
        }
        m.wave(0, .2f, 0, 0, 1, 0, r * 1.05f, clamp((t - 6) / 14), hot);
        for (int i = 0, n = m.some(20, 10); i < n; i++) {                              // flecks of black anti-magic climbing
            float k = frac(rnd(i, 41) + t * .03f), a = i * 2.4f, q = R * (.25f + .7f * rnd(i, 42));
            stone(m, cos(a) * q, k * H, sin(a) * q, .13f * on * sin(PI * k), t * .2f + i, i, i % 3 == 0 ? hot : INK, i % 3 == 0 ? hot : 0xFF2A1C30);
        }
    }
}
