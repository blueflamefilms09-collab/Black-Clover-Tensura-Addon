package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * Water Magic, one drawing for every spell: thick clear water from deep blue to white foam, a blocky sea dragon, the Valkyrie's lance.
 * Figures are Blender models on the magic's own sheet; the water wears its own height map (foam along the sides, caustic veins). No allocation, no Minecraft class.
 */
final class WaterSpells extends MagicArt {
    private static final String[] PAGES = {"waterball", "roar", "cradle", "aqua_javelin", "sea_dragons_nest", "sea_dragons_wrath", "tide_lance", "scale_mail", "torrent", "aqua_curtain",
        "cascade_destroyer", "holy_water_assassination_bullet", "point_blank_roar", "sea_dragon_god_vortex", "sea_dragon_god_tail", "riptide_undertow", "riptide_dash", "tidal_geyser"};
    private static final int BALL = 0, ROAR = 1, CRADLE = 2, JAVELIN = 3, NEST = 4, WRATH = 5, LANCE = 6, MAIL = 7, TORRENT = 8, CURTAIN = 9, CASCADE = 10, BULLET = 11, POINT = 12, VORTEX = 13, TAIL = 14, UNDERTOW = 15, DASH = 16, GEYSER = 17;
    private static final int OWN = NAMES.length - 2, KIT = NAMES.length - 1;
    private static final PaintFigure HEAD = new PaintFigure("water_head", KIT), SERPENT = new PaintFigure("water_serpent", KIT), SEG = new PaintFigure("water_seg", KIT),
        FLUKE = new PaintFigure("water_fluke", KIT), LANCE_FIG = new PaintFigure("water_lance", KIT), SCALE = new PaintFigure("water_scale", KIT);
    private static final int ABYSS = 0xFF07246E, DEEP = 0xFF0C47B4, SEA = 0xFF1C74DC, BLUE = 0xFF3AA4F2, PALE = 0xFF9ADCFF, FOAM = 0xFFF2FCFF, GOLD = 0xFFFFD45E;
    private static final float[] P = new float[3], D = new float[3];

    @Override String[] pages() { return PAGES; }

    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        FlowWet.dye(ABYSS, BLUE, FOAM);
        switch (spell) {
            case BALL -> waterball(m, t, dur, len, p);
            case ROAR -> roar(m, t, dur, len, p);
            case JAVELIN -> javelin(m, t, dur, len, p);
            case WRATH -> wrath(m, t, dur, len, p);
            case LANCE -> tideLance(m, t, dur, len, p);
            case TORRENT -> torrent(m, t, dur, len, p);
            case CASCADE -> cascade(m, t, dur, len, p);
            case BULLET -> bullet(m, t, dur, len, p);
            case POINT -> pointBlank(m, t, dur, len, p);
            case TAIL -> tail(m, t, dur, len, p);
            case UNDERTOW -> undertow(m, t, dur, len, p);
            case DASH -> dash(m, t, dur, len, p);
            default -> { return false; }
        }
        return true;
    }

    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        FlowWet.dye(ABYSS, BLUE, FOAM);
        switch (spell) {
            case CRADLE -> cradle(m, t, dur, r);
            case NEST -> nest(m, t, dur, r);
            case MAIL -> scaleMail(m, t, dur, r);
            case CURTAIN -> curtain(m, t, dur, r);
            case VORTEX -> vortex(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }

    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        FlowWet.dye(ABYSS, BLUE, FOAM);
        switch (spell) {
            case BALL -> bubbleBurst(m, t, dur, p);
            case ROAR -> roarCrash(m, t, dur, p);
            case JAVELIN -> pierce(m, t, dur, p);
            case WRATH -> fangs(m, t, dur, p);
            case LANCE -> plume(m, t, dur, p);
            case TORRENT -> breaker(m, t, dur, p);
            case CASCADE -> fall(m, t, dur, p);
            case BULLET -> holyCross(m, t, dur, p);
            case POINT -> blast(m, t, dur, p);
            case GEYSER -> geyser(m, t, dur, p);
            default -> { return false; }
        }
        return true;
    }

    // ================================================================ shared water
    /** A thick clear stream through the first n points of X, Y, Z with the half widths W; {@code a} is how solid it is. */
    private static void tube(MagicMesh m, int n, int sides, int color, float a, float scroll, float rep) {
        if (a < .02f || n < 2) return;
        float px = .31f, py = .2f, pz = .93f; sides = m.some(sides, 5);
        for (int i = 0; i < n; i++) {
            int u = Math.max(0, i - 1), v = Math.min(n - 1, i + 1); float dx = X[v] - X[u], dy = Y[v] - Y[u], dz = Z[v] - Z[u], l = Math.max(1e-5f, len(dx, dy, dz)); dx /= l; dy /= l; dz /= l;
            float k = px * dx + py * dy + pz * dz; px -= k * dx; py -= k * dy; pz -= k * dz; l = Math.max(1e-5f, len(px, py, pz)); px /= l; py /= l; pz /= l; float qx = dy * pz - dz * py, qy = dz * px - dx * pz, qz = dx * py - dy * px;
            for (int s = 0; s <= sides; s++) { float g = TAU * s / sides, c = cos(g), e = sin(g), w = W[i] * (1 + .12f * sin(g * 2 + i * 1.3f - scroll * 9)); m.node(X[i] + (px * c + qx * e) * w, Y[i] + (py * c + qy * e) * w, Z[i] + (pz * c + qz * e) * w, 2f * s / sides, i * rep - scroll, alpha(color, a)); }
        }
        m.net(OWN, false, sides + 1);
    }

    /** A flat band of water along the points of X, Y, Z (half widths W) that turns to you. */
    private static void band(MagicMesh m, int n, int color, float a, float scroll, float rep) {
        for (int i = 0; i < n; i++) m.point(X[i], Y[i], Z[i], W[i], alpha(color, a));
        m.ribbon(OWN, false, rep, -scroll);
    }

    /** A ring of water lying flat (or across n) from radius r0 to r1. */
    private static void ring(MagicMesh m, float x, float y, float z, float nx, float ny, float nz, float r0, float r1, int color, float a, float scroll) {
        if (a < .02f || r1 < .02f) return;
        axes(nx, ny, nz); int n = m.some(r1 > 2.5f ? 28 : 18, 10); float ax = F[3], ay = F[4], az = F[5], bx = F[6], by = F[7], bz = F[8];
        for (int i = 0; i <= n; i++) {
            float g = TAU * i / n, c = cos(g), s = sin(g), rr = r1 * (1 + .05f * sin(g * 7 + scroll * 4));
            m.node(x + (ax * c + bx * s) * r0, y + (ay * c + by * s) * r0, z + (az * c + bz * s) * r0, .45f + scroll * .1f, 3f * i / n, alpha(color, a * .55f));
            m.node(x + (ax * c + bx * s) * rr, y + (ay * c + by * s) * rr, z + (az * c + bz * s) * rr, 1f + scroll * .1f, 3f * i / n, alpha(blend(color, FOAM, .45f), a * .8f));
        }
        m.net(OWN, false, 2);
    }

    /** A wall of water standing on a ring that leaps up in teeth: {@code r} across, {@code h} high, leaning out by {@code flare}. */
    private static void crownWall(MagicMesh m, float x, float y, float z, float r, float h, float flare, int teeth, float spin, int color, float a) {
        if (a < .02f || h < .03f) return;
        int n = m.some(teeth * 4, teeth * 2);
        for (int j = 0; j < 4; j++) {
            float f = j / 3f;
            for (int i = 0; i <= n; i++) {
                float g = TAU * (i % n) / n + spin, tooth = .5f + .5f * cos((g - spin) * teeth), hh = h * f * (.56f + .44f * tooth), rr = r + flare * f * f;
                m.node(x + cos(g) * rr, y + hh, z + sin(g) * rr, teeth * (i / (float) n) * .5f, 1.1f - f * 1.0f - spin * .3f, alpha(blend(color, FOAM, f * f * f * .6f), a * (.9f - f * .2f)));
            }
        }
        m.net(OWN, false, n + 1);
    }

    /** The drops that leave the tips of a crown. */
    private static void tips(MagicMesh m, float x, float y, float z, float r, float h, float flare, int teeth, float spin, float a) {
        if (a < .02f || h < .25f) return;
        for (int i = 0, n = m.some(teeth, teeth / 2); i < n; i++) { float g = TAU * i / n + spin, o = r + flare * 1.25f; stone(m, x + cos(g) * o, y + h * (1.12f + .12f * rnd(i, 5)), z + sin(g) * o, Math.min(.12f, h * .075f) * a, g, i + h * 3, PALE, FOAM); }
    }

    /** Pixel drops: little blue and white cubes flung out in arcs. {@code e} 0..1. */
    private static void drops(MagicMesh m, float x, float y, float z, float reach, float high, float e, int count, int salt, float size) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, n = m.some(count, count / 3); i < n; i++) {
            float a = i * 2.4f + salt, v = .45f + .65f * rnd(i, salt), up = high * (.4f + .8f * rnd(i, salt + 1)), q = reach * v * ease(e), h = up * (3.2f * e - 3.4f * e * e), s = size * (.6f + .7f * rnd(i, salt + 2)) * (1 - e * e * .8f);
            boolean white = i % 3 == 0;
            stone(m, x + cos(a) * q, y + h, z + sin(a) * q, s, a + e * 6, e * 7 + i, white ? PALE : DEEP, white ? FOAM : BLUE);
        }
    }

    /** A clot of foam: a few white blocks that tumble. */
    private static void foam(MagicMesh m, float x, float y, float z, float r, float t, int salt, float s, int count) {
        for (int i = 0, n = m.some(count, count / 3); i < n; i++) {
            float a = i * 2.4f + salt + t * .25f, h = rnd(i, salt) * 2 - 1, q = r * (.6f + .4f * rnd(i, salt + 1)) * (float) Math.sqrt(1 - h * h * .8f);
            stone(m, x + cos(a) * q, y + h * r * .7f, z + sin(a) * q, s * (.6f + .6f * rnd(i, salt + 2)), a * 2, t * .3f + i, PALE, FOAM);
        }
    }

    /** White threads of spray, thrown from a point. */
    private static void spray(MagicMesh m, float x, float y, float z, float r, float e, int count, int salt, float half, float lift) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, n = m.some(count, count / 3); i < n; i++) {
            float a = i * 2.4f + salt, up = lift + rnd(i, salt) * .9f - .2f, l = r * (.5f + .7f * rnd(i, salt + 1)), q = l * ease(e), tail = l * .45f * (1 - e);
            float dx = cos(a), dz = sin(a);
            m.streak(STREAK, false, x + dx * q, y + up * q - 1.2f * e * e * r * .4f, z + dz * q, -dx * tail, -up * tail + e * r * .3f, -dz * tail, half, alpha(FOAM, 1 - e), alpha(BLUE, 0));
        }
    }

    /** A round body of water: clear skin, deep heart. */
    private static void orbOfWater(MagicMesh m, float x, float y, float z, float r, float t, float a) {
        if (r < .03f || a < .03f) return;
        m.globe(OWN, false, x, y, z, r * .72f, t * .03f, alpha(DEEP, a), EVEN);
        m.globe(OWN, false, x, y, z, r, -t * .05f, alpha(BLUE, a * .68f), EVEN);
        m.shell(FLAME, true, x, y, z, r * 1.06f, t * .06f, alpha(PALE, a * .5f), RIM);
        m.sprite(SPARK, true, x - .35f * r, y + .55f * r, z - .2f * r, r * .5f, 0, alpha(FOAM, a));
    }

    private static void figure(MagicMesh m, PaintFigure f, float x, float y, float z, float size, float dx, float dy, float dz) {
        f.draw(m, x, y, z, size, (float) Math.atan2(dx, dz), -(float) Math.atan2(dy, len(dx, 0, dz)), -99, 99, .1f, 0xFFFFFFFF);
    }

    // ================================================================ the sea dragon
    /** Where the dragon's way is at {@code s} blocks: an arc that snakes (roar) or a corkscrew (wrath). Into P. */
    private static void way(float s, float len, float t, boolean screw) {
        float env = smooth(s / 4f) * smooth((len - s) / 3.5f + .15f), arc = sin(PI * clamp(s / Math.max(1, len)));
        P[0] = s;
        if (screw) { float a = s * .85f - t * .45f; P[1] = sin(a) * 1.1f * env + .6f * arc; P[2] = cos(a) * 1.1f * env; }
        else { P[1] = 2.1f * arc + .5f * sin(s * .55f - t * .35f) * env; P[2] = 1.9f * sin(s * .42f - t * .3f) * env; }
    }
    private static void heading(float s, float len, float t, boolean screw) {
        way(s + .25f, len, t, screw); float x = P[0], y = P[1], z = P[2]; way(s - .25f, len, t, screw);
        D[0] = x - P[0]; D[1] = y - P[1]; D[2] = z - P[2];
    }

    /** Head at {@code at} blocks along its way, the body behind it: blocky lengths inside a thick skin of water, spray and foam off its back. */
    private static void dragon(MagicMesh m, PaintFigure head, float at, float len, float body, float size, float t, float jaw, float a, boolean screw, int skin) {
        if (size < .004f) return;
        float headBack = size * 26, neck = Math.max(1.8f, at - headBack), tail = Math.max(1.1f, neck - body);
        int n = m.some(screw ? 18 : 24, 10);
        for (int i = 0; i < n; i++) {
            float f = i / (n - 1f), s = mix(tail, neck + size * 8, f); way(s, len, t, screw); X[i] = P[0]; Y[i] = P[1]; Z[i] = P[2];
            W[i] = size * (screw ? 8.4f : 9.6f) * (.14f + .86f * (float) Math.pow(f, .55f));
        }
        tube(m, n, 8, skin, .66f * a, t * .1f, .22f);
        float step = size * 11.5f;
        for (int i = 0, segs = m.some(screw ? 10 : 14, 6); i < segs; i++) {
            float s = neck - step * (i + .2f); if (s < tail + step) break;
            float f = clamp((s - tail) / Math.max(.1f, neck - tail)), k = size * (.22f + .74f * (float) Math.pow(f, .55f)) * (screw ? .9f : 1f) * smooth(a * 1.6f);
            way(s, len, t, screw); float x = P[0], y = P[1], z = P[2]; heading(s, len, t, screw); SEG.draw(m, x, y, z, k, (float) Math.atan2(D[0], D[2]), -(float) Math.atan2(D[1], len(D[0], 0, D[2])), -99, 99, .1f, 0xFFFFFFFF);
        }
        way(neck, len, t, screw); float x = P[0], y = P[1], z = P[2]; heading(neck + .3f, len, t, screw);
        PaintFigure.rest(); PaintFigure.bend(1, jaw, 0, 0); figure(m, head, x, y, z, size * smooth(a * 1.6f), D[0], D[1], D[2]);
        PaintFigure.rest();
        for (int i = 0, q = m.some(16, 6); i < q; i++) {              // water torn off its back
            float f = frac(t * .07f + rnd(i, 3)), s = neck - (neck - tail) * rnd(i, 4) - f * 1.2f; if (s < .6f) continue;
            way(s, len, t, screw); float ang = i * 2.4f, q1 = size * (9 + 14 * f);
            stone(m, P[0], P[1] + sin(ang) * q1 + .3f * f, P[2] + cos(ang) * q1, size * (1.6f - 1.3f * f) * (i % 2 == 0 ? 1.2f : .9f), ang + t * .2f, t * .3f + i, i % 3 == 0 ? PALE : DEEP, i % 3 == 0 ? FOAM : BLUE);
        }
    }

    /** Sea Dragon's Roar: the great dragon bursts out of a ring of water, snakes to its prey with its jaws open and bites. */
    private static void roar(MagicMesh m, float t, float dur, float len, float p) {
        float hit = Math.max(6, dur - 6), k = clamp(t / hit), at = Math.min(len + .6f, mix(2.4f, len + .6f, k)), size = .084f * p * ease(.3f + t / 6f), a = 1 - smooth((t - hit) / (dur - hit));
        float jaw = t < hit ? .5f + .12f * sin(t * .6f) : mix(.62f, .02f, ease((t - hit) / 2));
        dragon(m, HEAD, at, len, Math.min(13, len * .85f), size, t, jaw, a, false, SEA);
        float o = clamp(t / 9);                                       // the gate it leaves from
        ring(m, 1.8f, 0, 0, 1, .06f, 0, .9f * p * o, 1.9f * p * ease(o), BLUE, 1 - o, t * .2f);
        ring(m, 2.6f, 0, 0, 1, .06f, 0, .5f * p * o, 1.2f * p * ease(o), PALE, 1 - o, -t * .2f);
        spray(m, 1.8f, 0, 0, 2.6f * p, clamp(t / 10), 14, 5, .09f, .2f);
    }

    /** Sea Dragon's Wrath (each of the three): a lean dark serpent that drills forward in a corkscrew. */
    private static void wrath(MagicMesh m, float t, float dur, float len, float p) {
        float hit = dur - 2, at = Math.min(len, mix(2.2f, len, clamp(t / hit))), size = .074f * p * ease(.3f + t / 5f), a = 1 - smooth((t - dur + 5) / 5);
        dragon(m, SERPENT, at, len, Math.min(8, len * .7f), size, t, .42f + .2f * sin(t * .9f), a, true, DEEP);
        for (int j = 0; j < 2; j++) {                                  // two thin whips of water wound the other way
            int n = m.some(16, 8); float head = Math.max(1, at - 1.4f), from = Math.max(1.6f, head - 6);
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), s = mix(from, head, f), ang = -s * 1.5f + t * .7f + j * PI, q = (.55f + .5f * (1 - f)) * p * .8f; way(s, len, t, true); X[i] = s; Y[i] = P[1] + sin(ang) * q; Z[i] = P[2] + cos(ang) * q; W[i] = .11f * p * f; }
            band(m, n, PALE, .9f * a, t * .2f, 2);
        }
        spray(m, 1.8f, 0, 0, 2f * p, clamp(t / 8), 8, 9, .07f, .1f);
    }

    /** Sea Dragon's Waterball: a small sea dragon wound round a ball of water; it swings out past the shoulder in a high curve and unwinds behind. */
    private static void waterball(MagicMesh m, float t, float dur, float len, float p) {
        float hit = Math.max(5, dur - 5), k = clamp(t / hit), x = mix(1.7f, len, k), r = .84f * p * ease(.35f + t / 5f), gone = smooth((t - hit) / 2), a = 1 - gone;
        float lift = 1.6f * sin(PI * k), side = 1.5f * (1 - k) + 1.1f * sin(PI * k);
        orbOfWater(m, x, lift, side, r * (1 + gone * .8f), t, a);
        int n = m.some(24, 12);
        for (int i = 0; i < n; i++) {                                   // the little dragon's body: two turns round the ball, then back along the way it came
            float f = i / (n - 1f), wrap = 1 - f, ang = f * 9f - t * .55f, q = r * (1.6f + .25f * wrap) * (1 - .45f * wrap * wrap), back = wrap * wrap * Math.min(3.2f, x - 1), bx = x + r * .5f - back - wrap * r * 1.2f, u = clamp((bx - 1.7f) / Math.max(1, len - 1.7f));
            X[i] = bx; Y[i] = 1.6f * sin(PI * u) + sin(ang) * q; Z[i] = 1.5f * (1 - u) + 1.1f * sin(PI * u) + cos(ang) * q; W[i] = r * (.1f + .46f * f);
        }
        tube(m, n, 7, PALE, .9f * a, t * .14f, .24f);
        float hx = X[n - 1], hy = Y[n - 1], hz = Z[n - 1];
        for (int i = 2; i < n - 2; i += 3) m.streak(STREAK, false, X[i], Y[i], Z[i], -.35f, (Y[i] - lift) * .8f + .15f, (Z[i] - side) * .8f, W[i] * .8f, alpha(FOAM, a), alpha(BLUE, 0));
        if (a > .1f) { PaintFigure.rest(); PaintFigure.bend(1, .45f + .25f * sin(t * .8f), 0, 0); figure(m, HEAD, hx, hy, hz, r * .075f * a, 1, (lift - hy) * .6f, (side - hz) * .6f); PaintFigure.rest(); }
        for (int i = 0, q = m.some(12, 5); i < q; i++) { float f = frac(t * .12f + rnd(i, 7)), bx = x - f * 2.6f; if (bx > 1.4f) stone(m, bx, lift + (rnd(i, 8) - .5f) * r * 2.6f - f * f * .5f, side + (rnd(i, 9) - .5f) * r * 2.6f, .11f * p * (1 - f) * a, i, t * .4f, DEEP, i % 2 == 0 ? FOAM : BLUE); }
        ring(m, 1.7f, 0, 1.2f, 1, 0, 0, .4f * p, 1.4f * p * ease(t / 6), PALE, 1 - clamp(t / 7), t * .2f);
        drops(m, x, 0, 0, 2.4f * p, 1.8f * p, clamp((t - hit) / (dur - hit)), 18, 3, .13f * p);
    }

    /** ...and where it lands the breath goes out of them: the ball bursts into a tall slap of bubbles inside a crown of water. */
    private static void bubbleBurst(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), a = 1 - smooth((e - .5f) / .5f), o = ease(t / 4);
        orbOfWater(m, 0, .1f, 0, 1.35f * p * ease(t / 3) * (1 - smooth((t - 3) / 5)), t, 1 - smooth((t - 2) / 6));
        for (int i = 0, n = m.some(9, 6); i < n; i++) {
            float g = i * 2.4f, q = p * (.6f + 1.4f * rnd(i, 3)) * ease(e * 1.8f), y = p * (rnd(i, 4) * 1.6f - .3f) + e * 2.4f * p * rnd(i, 5), r = p * (.22f + .3f * rnd(i, 6)) * o * (1 - smooth((e - .55f - .35f * rnd(i, 7)) * 5));
            if (r > .03f) { float bx = cos(g) * q, bz = sin(g) * q; m.globe(OWN, false, bx, y, bz, r, t * .1f + i, alpha(i % 3 == 0 ? SEA : BLUE, .8f), EVEN); m.sprite(SOFT, false, bx, y, bz, r * 1.2f, 0, alpha(PALE, .35f)); m.sprite(SPARK, true, bx - r * .3f, y + r * .5f, bz, r * .9f, 0, FOAM); }
        }
        crownWall(m, 0, -.95f, 0, .5f * p + 1.4f * p * ease(e * 1.3f), 2.1f * p * sin(PI * clamp(e * 1.1f + .05f)), .9f * p, 7, .2f, BLUE, a);
        tips(m, 0, -.95f, 0, .5f * p + 1.4f * p * ease(e * 1.3f), 2.1f * p * sin(PI * clamp(e * 1.1f + .05f)), .9f * p, 7, .2f, a);
        ring(m, 0, -.9f, 0, 0, 1, 0, 1.3f * p * ease(e), 2.6f * p * ease(e * 1.4f), SEA, a, e * 3);
        drops(m, 0, 0, 0, 2.6f * p, 2.2f * p, e, 18, 11, .12f * p);
        spray(m, 0, 0, 0, 2.8f * p, clamp(t / 8), 14, 2, .11f * p, .3f);
        m.halo(0, .2f, 0, .4f, 1.9f * p * (1 - clamp(t / 6)), alpha(FOAM, .8f));
    }

    /** Cascade Destroyer: four balls of water that pour up out of the hand and plunge down on the foes one after another. */
    private static void cascade(MagicMesh m, float t, float dur, float len, float p) {
        float fly = Math.max(6, dur - 8);
        for (int k = 0; k < 4; k++) {
            float local = t - k * 2; if (local < 0) { float c = smooth((t + 2 - k * .5f) / 3); orbOfWater(m, 1.7f, .2f + .25f * k, (k - 1.5f) * .55f, .16f * p * c * 1.6f, t, .9f); continue; }
            float f = clamp(local / fly), gone = smooth((local - fly) / 2);
            if (gone >= 1) continue;
            float side = (k - 1.5f) * 2.0f, high = 3.8f - Math.abs(k - 1.5f) * .7f;
            int n = m.some(10, 6);
            for (int i = 0; i < n; i++) {                               // its falling-water tail
                float g = Math.max(0, f - .34f * (1 - i / (n - 1f))), bend = sin(PI * g);
                X[i] = mix(1.6f, len, g); Y[i] = bend * high * (1 - .45f * g) + .1f; Z[i] = bend * side + (k - 1.5f) * .3f * (1 - g); W[i] = .58f * p * (.08f + .92f * i / (n - 1f));
            }
            tube(m, n, 7, k % 2 == 0 ? BLUE : SEA, .74f * (1 - gone), t * .2f, .3f);
            float x = X[n - 1], y = Y[n - 1], z = Z[n - 1];
            orbOfWater(m, x, y, z, .85f * p * smooth(local / 3 + .3f) * (1 - gone), t + k * 7, 1 - gone);
            foam(m, x - .2f, y, z, .55f * p, t, k * 13, .07f * p * (1 - gone), 4);
        }
    }

    /** ...each lands as a short waterfall out of the air. */
    private static void fall(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), a = 1 - smooth((e - .55f) / .45f), top = mix(4.6f, .8f, ease((t - 2) / (dur - 2))) * p, low = mix(3.6f * p, -.95f, ease(t / 3));
        int n = 8;
        for (int i = 0; i < n; i++) { float f = i / (n - 1f); X[i] = .08f * sin(f * 7 + t); Y[i] = mix(low, Math.max(low + .2f, top), f); Z[i] = .08f * cos(f * 6 + t * 1.3f); W[i] = p * (1.15f - .8f * f) * a; }
        tube(m, n, 9, BLUE, .85f * a, -t * .22f, .26f);
        foam(m, 0, top, 0, .6f * p, t, 9, .17f * p * a, 7);
        crownWall(m, 0, -.95f, 0, .85f * p + 1.3f * p * ease(e), 2.6f * p * sin(PI * clamp(e * 1.15f)), .7f * p, 7, 0, BLUE, a);
        tips(m, 0, -.95f, 0, .85f * p + 1.3f * p * ease(e), 2.6f * p * sin(PI * clamp(e * 1.15f)), .7f * p, 7, 0, a);
        ring(m, 0, -.93f, 0, 0, 1, 0, .8f * p * ease(e), 2.1f * p * ease(e * 1.3f), SEA, a, e * 3);
        drops(m, 0, -.6f, 0, 2.2f * p, 1.5f * p, e, 14, 5, .09f * p);
    }

    /** Aqua Javelin: a long needle of hard-pressed water; three thick streams corkscrew wide round it and heavy rings of pressure hang where it passed. */
    private static void javelin(MagicMesh m, float t, float dur, float len, float p) {
        float tip = Math.min(len, 4.6f + 2.4f * t), back = Math.max(1.4f, tip - 7f * p), a = 1 - smooth((t - dur + 3) / 3), r = .66f * p;
        int n = 9;
        for (int i = 0; i < n; i++) { float f = i / (n - 1f); X[i] = mix(back, tip - 1.4f * p, f); Y[i] = Z[i] = 0; W[i] = r * (.2f + .85f * f); }
        tube(m, n, 8, SEA, .95f * a, t * .3f, .3f);
        for (int i = 0; i < n; i++) W[i] *= .5f;
        tube(m, n, 5, FOAM, a, t * .5f, .2f);
        m.shard(tip - 1.5f * p, 0, 0, 2.4f * p, 0, 0, r * 1.9f, t * .5f, alpha(BLUE, a));
        m.shard(tip - .9f * p, 0, 0, 1.7f * p, 0, 0, r * .9f, -t, alpha(FOAM, a));
        for (int j = 0; j < 4; j++) {                                    // four barbs of water swept back off the head
            float g = j * PI / 2 + PI / 4 + t * .12f, c = cos(g), s = sin(g);
            m.point(tip - 1.1f * p, c * r * 1.1f, s * r * 1.1f, r * .8f, alpha(PALE, a)); m.point(tip - 2.4f * p, c * r * 2.7f, s * r * 2.7f, r * .7f, alpha(BLUE, a)); m.point(tip - 4.2f * p, c * r * 3.1f, s * r * 3.1f, .02f, alpha(DEEP, a * .4f)); m.ribbon(OWN, false, 1, -t * .2f);
        }
        for (int j = 0; j < 3; j++) {
            int q = m.some(20, 11);
            for (int i = 0; i < q; i++) { float f = i / (q - 1f), x = mix(1.6f, Math.max(2f, tip - 1.5f), f), g = x * .75f - t * 1.3f + j * TAU / 3, o = p * (2.1f - 1.2f * f) * (.5f + .5f * ease(t / 3)); X[i] = x; Y[i] = sin(g) * o; Z[i] = cos(g) * o; W[i] = .3f * p * sin(PI * clamp(f * .88f + .08f)) * a; }
            tube(m, q, 6, j == 0 ? PALE : j == 1 ? BLUE : SEA, .9f * a, t * .35f, .25f);
        }
        for (float x = 3.5f; x < tip - 1; x += 4.2f) { float age = (tip - x) / 2.6f, o = clamp(age / 7); ring(m, x, 0, 0, 1, 0, 0, p * (.5f + 1.1f * ease(o)), p * (1.1f + 1.6f * ease(o)), SEA, (1 - o * o * o) * a, t * .2f); ring(m, x + .1f, 0, 0, 1, 0, 0, p * (.3f + 1.0f * ease(o)), p * (.65f + 1.2f * ease(o)), DEEP, (1 - o * o) * a, -t * .2f); }
        spray(m, 1.7f, 0, 0, 2.6f * p, clamp(t / 8), 12, 4, .1f, 0);
        spray(m, tip - .6f, 0, 0, 1.6f * p, frac(t * .25f), 8, 8, .07f, 0);
    }

    /** ...through each body: the javelin bursts out of the back, a ragged cone of water torn open round it. */
    private static void pierce(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), a = 1 - smooth((e - .55f) / .45f), o = ease(t / 4);
        int teeth = 9, n = teeth * 2;
        for (int layer = 0; layer < 2; layer++) {
            float R = (layer == 0 ? 2.9f : 1.9f) * p * (.35f + .65f * ease(e * 1.8f)), fwd = (layer == 0 ? .7f : 1.7f) * p * o;
            for (int row = 0; row < 3; row++) for (int i = 0; i <= n; i++) {
                float g = TAU * (i % n) / n + layer * .35f, tooth = i % 2 == 0 ? 1.35f : .78f, q = R * (row == 0 ? .22f : row == 1 ? .66f : tooth * (.92f + .16f * rnd(i % n, layer))), x = row == 0 ? 0 : row == 1 ? fwd * .55f : fwd * (i % 2 == 0 ? 1.5f : .8f);
                m.node(x, sin(g) * q + .2f, cos(g) * q, i * .3f, 1.1f - row * .5f - e, alpha(row == 2 ? (layer == 0 ? PALE : FOAM) : row == 1 ? BLUE : DEEP, a * (row == 2 ? .95f : .85f)));
            }
            m.net(OWN, false, n + 1);
        }
        m.shard(-.6f * p, .2f, 0, 4.2f * p * ease(t / 3), 0, 0, .55f * p * (1 - e * .7f), t * .3f, alpha(SEA, a));
        m.shard(.4f * p, .2f, 0, 3.6f * p * ease(t / 3), 0, 0, .25f * p * (1 - e * .7f), -t * .3f, alpha(FOAM, a));
        for (int i = 0, k = m.some(10, 6); i < k; i++) { float g = TAU * i / k + .3f, l = p * (2.6f + 1.4f * rnd(i, 2)) * o; m.streak(STREAK, false, .3f, cos(g) * l * .4f + .2f, sin(g) * l * .4f, .5f, cos(g) * l * .65f, sin(g) * l * .65f, .2f * p * (1 - e), alpha(FOAM, a), alpha(BLUE, a * .6f)); }
        ring(m, 0, -.93f, 0, 0, 1, 0, .8f * p * ease(e), 2.2f * p * ease(e * 1.5f), BLUE, a, e * 3);
        drops(m, 0, .2f, 0, 3f * p, 1.8f * p, e, 16, 21, .16f * p);
    }

    /** Valkyrie Tide Lance: the knight's great lance in a sleeve of turning water; the sea splits into two walls behind it. */
    private static void tideLance(MagicMesh m, float t, float dur, float len, float p) {
        float tip = Math.min(len, 8.5f + 2.4f * t), a = 1 - smooth((t - dur + 4) / 4), size = .12f * p * ease(.35f + t / 4f), x = tip - 76 * size;
        float lx = Math.max(1.8f + 23 * size, x);
        PaintFigure.rest(); LANCE_FIG.draw(m, lx, 0, 0, size * (.35f + .65f * a), PI / 2, 0, -99, 99, .1f, 0xFFFFFFFF);
        int n = m.some(10, 6);
        for (int i = 0; i < n; i++) { float f = i / (n - 1f); X[i] = mix(Math.max(1.6f, lx - 3.2f), lx, f); Y[i] = .1f * sin(f * 9 - t) * (1 - f); Z[i] = .1f * cos(f * 8 - t) * (1 - f); W[i] = size * (1 + 7 * f); }
        tube(m, n, 10, BLUE, .72f * a, t * .25f, .2f);
        for (int j = 0; j < 2; j++) {
            int q = m.some(16, 10);
            for (int i = 0; i < q; i++) { float f = i / (q - 1f), g = f * 6 - t * .9f + j * PI, o = size * (15 - 4 * f); X[i] = Math.max(1.6f, lx - 3) + f * (3 + 9 * size); Y[i] = sin(g) * o; Z[i] = cos(g) * o; W[i] = size * 3.2f * sin(PI * clamp(f * .92f + .04f)); }
            band(m, q, j == 0 ? PALE : BLUE, a, t * .3f, 2);
        }
        m.streak(STREAK, false, lx + 44 * size, 0, 0, 34 * size, 0, 0, size * 3.5f, alpha(PALE, 0), alpha(FOAM, .9f * a));
        float end = Math.max(2.4f, lx);                                  // the split sea
        for (int side = -1; side <= 1; side += 2) {
            int cols = m.some(18, 10);
            for (int row = 0; row < 4; row++) {
                float f = row / 3f;
                for (int i = 0; i < cols; i++) {
                    float u = i / (cols - 1f), sx = mix(1.8f, end + .8f, u), age = (tip - sx) / 2.4f, rise = sin(PI * clamp(age / 9 + .12f)) * smooth(u * 4 + .2f), hh = (.4f + 2.2f * rise * (1 + .25f * sin(sx * 1.9f - t))) * p * (.25f + .75f * rise) * a, z = side * (1.5f + .24f * age + 1.2f * f * f * rise) * p;
                    m.node(sx, -1.45f + hh * f, z, sx * .28f - t * .1f, 1.02f - f * .9f, alpha(blend(SEA, FOAM, f * f), a * (.95f - .2f * f)));
                }
            }
            m.net(OWN, false, cols);
            for (int i = 0, q = m.some(9, 4); i < q; i++) { float u = frac(i * .37f + t * .04f), sx = mix(2.5f, end, u); stone(m, sx, -1.45f + (.5f + rnd(i, 2)) * p * sin(PI * clamp((tip - sx) / 24f + .1f)), side * (1.6f + .24f * (tip - sx) / 2.4f) * p, .15f * p * a, i + t * .3f, i, PALE, FOAM); }
        }
        ring(m, 2.2f, 0, 0, 1, 0, 0, 1.5f * p * ease(t / 5), 2.2f * p * ease(t / 5), BLUE, 1 - clamp(t / 7), t * .2f);
        m.sprite(SPARK, true, tip, 0, 0, 1.0f * p, t * .3f, alpha(PALE, a));
    }

    /** ...what it meets is carried off in a standing plume of the sea. */
    private static void plume(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), a = 1 - smooth((e - .55f) / .45f), h = 5.4f * p * ease(t / 5) * (1 - .35f * smooth((e - .5f) * 2));
        for (int j = -1; j <= 1; j++) {
            int n = 9;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f); X[i] = j * p * (.3f + 2.4f * f * f * ease(e * 2)); Y[i] = -1 + h * (j == 0 ? 1.1f : .78f) * f; Z[i] = -j * p * 1.6f * f * f * ease(e * 2) + sin(j * 2 + f * 5 - t * .5f) * .12f * p; W[i] = p * (j == 0 ? .7f : .48f) * (1 - .8f * f) * (1 + .3f * sin(f * 11 - t)) * a; }
            tube(m, n, 8, j == 0 ? BLUE : SEA, .82f * a, t * .25f, .25f);
            if (j == 0) foam(m, 0, -1 + h, 0, .7f * p, t, 7, .11f * p * a, 7);
        }
        crownWall(m, 0, -.95f, 0, .6f * p + 1.8f * p * ease(e * 1.3f), 3.2f * p * sin(PI * clamp(e * 1.1f)), .9f * p, 9, e, SEA, a);
        tips(m, 0, -.95f, 0, .6f * p + 1.8f * p * ease(e * 1.3f), 3.2f * p * sin(PI * clamp(e * 1.1f)), .9f * p, 9, e, a);
        ring(m, 0, -.93f, 0, 0, 1, 0, 1.5f * p * ease(e), 3.4f * p * ease(e * 1.2f), BLUE, a, e * 4);
        drops(m, 0, 0, 0, 3f * p, 2.6f * p, e, 20, 31, .11f * p);
        spray(m, 0, -.5f, 0, 3.4f * p, clamp(t / 10), 14, 6, .1f * p, .5f);
        m.halo(0, .2f, 0, .5f, 2f * p, alpha(PALE, .7f * (1 - clamp(t / 6))));
    }

    /** Holy Water Assassination Bullet: one great spinning bullet of white water with a gold cross of light about it; a hair-thin line and punched rings stay behind. */
    private static void bullet(MagicMesh m, float t, float dur, float len, float p) {
        float load = smooth(t / 2), tip = t < 1.5f ? 3.4f : Math.min(len, 3.4f + 2.4f * (t - 1.5f)), a = 1 - smooth((t - dur + 3) / 3), r = .9f * p * load, nose = 3.3f * p;
        float x = tip - nose;
        if (t < dur - 1) {
            float bx = Math.max(1.7f, x);
            m.ring(0, .01f, alpha(DEEP, a)); m.ring(.05f, r * .82f, alpha(DEEP, a)); m.ring(nose * .45f, r, alpha(BLUE, a)); m.ring(nose * .75f, r * .72f, alpha(PALE, a)); m.ring(nose, .01f, alpha(FOAM, a));
            m.turned(OWN, false, bx, 0, 0, 1, 0, 0, 12, 2, .9f, -t * .2f, t * .12f, .5f, EVEN);
            m.ring(0, r * .5f, alpha(SEA, a)); m.ring(nose * .5f, r * .55f, alpha(PALE, a)); m.ring(nose * .9f, .02f, alpha(FOAM, a));
            m.turned(FLAME, true, bx, 0, 0, 1, 0, 0, 8, 1, .8f, -t * .1f, 0, .3f, RIM);
            float cx = bx + nose * .28f;                                  // the cross: four gold points and a ring
            for (int i = 0; i < 4; i++) { float g = i * PI / 2 + PI / 2, l = r * (i == 2 ? 2.6f : 1.9f); m.shard(cx, cos(g) * r * .9f, sin(g) * r * .9f, 0, cos(g) * l, sin(g) * l, .24f * p * load, t * .4f, alpha(GOLD, a)); }
            FlowSolids.hoop(m, cx, 0, 0, 1, 0, 0, r * 1.7f, .09f * p, .09f * p, t * .25f, m.some(16, 8), 0xFFB07A18, 0xFFFFF0A8, a * load);
            m.halo(cx, 0, 0, .4f, 1.4f * p * load, alpha(GOLD, .45f * a));
        }
        if (tip > 3) {
            float from = 1.6f, to = Math.max(from + .1f, x);
            int n = m.some(16, 10);
            for (int i = 0; i < n; i++) { float f = i / (n - 1f); X[i] = mix(from, to, f); Y[i] = .1f * p * sin(X[i] * 1.6f - t * 2) * (1 - f); Z[i] = .1f * p * cos(X[i] * 1.6f - t * 2) * (1 - f); W[i] = p * (.08f + .42f * f * f) * a; }
            tube(m, n, 8, BLUE, .82f * a, t * .4f, .18f);
            m.streak(STREAK, false, from, 0, 0, to - from, 0, 0, .2f * p, alpha(PALE, a * .5f), alpha(FOAM, a));
            m.streak(SOFT, true, from, 0, 0, to - from, 0, 0, .55f * p, alpha(GOLD, 0), alpha(GOLD, .5f * a));
            for (float s = 4.5f; s < tip - 2; s += 4.5f) {
                float o = clamp((tip - s) / 2.4f / 12);
                ring(m, s, 0, 0, 1, 0, 0, p * (.25f + .9f * ease(o)), p * (.75f + 1.3f * ease(o)), SEA, (1 - o * o) * a, o);
                for (int i = 0; i < 4; i++) { float g = i * PI / 2 + PI / 4 + s, q = p * (.5f + .9f * ease(o)); stone(m, s, cos(g) * q, sin(g) * q, .13f * p * (1 - o), g, t * .2f, 0xFFB07A18, 0xFFFFE890); }
            }
        }
        if (t < 3) { m.sprite(SPARK, true, 2.6f, 0, 0, 1.2f * p * (1 - t / 3), t * .4f, GOLD); ring(m, 2.2f, 0, 0, 1, 0, 0, .9f * p * (1 - load * .6f), 1.3f * p * (1 - load * .5f), PALE, .9f, t); }
    }

    /** ...and where it ends: the sign of the cross in holy light, then clear water. */
    private static void holyCross(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), a = 1 - smooth((e - .5f) / .5f), o = ease(t / 4);
        for (int i = 0; i < 4; i++) {
            float g = i * PI / 2 + PI / 2, l = p * (i == 2 ? 3.8f : 2.7f) * o, w = .42f * p * (1 - e * .7f);
            m.shard(0, .5f, 0, 0, sin(g) * l, cos(g) * l, w, t * .15f, alpha(GOLD, a));
            m.shard(0, .5f, 0, 0, sin(g) * l * .72f, cos(g) * l * .72f, w * .45f, -t * .15f, alpha(FOAM, a));
            m.streak(SOFT, true, 0, .5f, 0, 0, sin(g) * l * 1.1f, cos(g) * l * 1.1f, w * 1.8f, alpha(GOLD, .7f * a), alpha(GOLD, 0));
        }
        m.halo(0, .5f, 0, .5f, 1.7f * p * (1 - e * .5f), alpha(GOLD, .55f * a));
        ring(m, 0, -.93f, 0, 0, 1, 0, .7f * p * ease(e), 2.0f * p * ease(e * 1.4f), BLUE, a, e * 3);
        FlowSolids.hoop(m, 0, -.88f, 0, 0, 1, 0, .4f + 1.4f * p * ease(e * 1.5f), .05f * p, .04f * p, e * 2, m.some(20, 10), 0xFFB07A18, 0xFFFFF0A8, a);
        crownWall(m, 0, -.95f, 0, .35f * p + .7f * p * ease(e), .9f * p * sin(PI * clamp(e * 1.3f)), .5f * p, 6, 0, BLUE, a);
        drops(m, 0, .3f, 0, 2.2f * p, 1.4f * p, e, 14, 41, .09f * p);
    }

    // ================================================================ point blank
    /** Point-Blank Roar: no flight. The dragon's open jaws are thrown out of the hand into the foe and snap. */
    private static void pointBlank(MagicMesh m, float t, float dur, float len, float p) {
        float go = ease(t / 3), a = 1 - smooth((t - dur + 2.5f) / 2.5f), size = .072f * p * (.45f + .55f * go), neck = mix(1.7f, Math.max(1.8f, len - size * 30), go);
        float jaw = t < 3 ? .95f : mix(.95f, .05f, ease((t - 3) / 1.6f));
        int n = 12;
        for (int i = 0; i < n; i++) { float f = i / (n - 1f); X[i] = mix(1.4f, neck + size * 10, f); Y[i] = .12f * sin(f * 9 - t * 2) * f; Z[i] = .12f * cos(f * 8 - t * 2) * f; W[i] = size * 10 * (.15f + .85f * f) * a; }
        tube(m, n, 10, SEA, .85f * a, t * .4f, .25f);
        for (int i = 0; i < n; i++) W[i] *= .55f;
        tube(m, n, 6, PALE, a, t * .7f, .2f);
        PaintFigure.rest(); PaintFigure.bend(1, jaw, 0, 0); HEAD.draw(m, neck, 0, 0, size * smooth(a * 2), PI / 2, -jaw * .22f, -99, 99, .1f, 0xFFFFFFFF); PaintFigure.rest();
        for (int i = 0, q = m.some(14, 7); i < q; i++) { float g = i * 2.4f, l = p * (1.2f + 1.4f * rnd(i, 2)); m.streak(STREAK, false, neck - .3f - t * .1f, cos(g) * l * .5f, sin(g) * l * .5f, -l * (1.1f + .4f * rnd(i, 3)), cos(g) * l * .45f, sin(g) * l * .45f, .09f * p, alpha(FOAM, a), alpha(BLUE, 0)); }
        ring(m, 1.8f, 0, 0, 1, 0, 0, .8f * p * go, 1.7f * p * ease(t / 6), BLUE, 1 - clamp(t / dur), t * .3f);
        if (t > 3) m.sprite(SPARK, true, neck + size * 36, 0, 0, 2.4f * p * (1 - clamp((t - 3) / 4)), .4f, FOAM);
    }

    /** ...a round blast of water driven into the body and out all sides. */
    private static void blast(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), a = 1 - smooth((e - .4f) / .6f), o = ease(t / 6), R = 2.6f * p;
        float rr = .5f + R * o;
        if (a > .02f) { for (int i = 0; i <= 7; i++) { float g = PI / 2 * i / 7; m.ring(sin(g) * rr * .8f, Math.max(.01f, cos(g) * rr), alpha(blend(SEA, PALE, i / 7f), a * (.72f - .2f * i / 7f))); } m.turned(OWN, false, 0, -1, 0, 0, 1, 0, 22, 6, 1.4f, -e * 2, e, .2f, EVEN); }
        m.halo(0, 0, 0, .6f, 2.6f * p * (1 - clamp(t / 7)), FOAM);
        for (int i = 0, n = m.some(12, 7); i < n; i++) {             // spouts of water driven out, falling as they go
            float g = i * 2.4f, up = .15f + rnd(i, 5) * .8f, l = R * (.8f + .6f * rnd(i, 6)) * ease(t / 6), from = R * .2f + R * .65f * e, dx = cos(g), dz = sin(g), k = 1 / len(1, up, 0);
            for (int j = 0; j < 6; j++) { float f = j / 5f, q = mix(from, Math.max(from, l), f); X[j] = dx * q * k; Y[j] = up * q * k - f * f * e * 1.6f * p; Z[j] = dz * q * k; W[j] = p * (.06f + .3f * f) * (1 - e * .7f) * (f > .9f ? .55f : 1); }
            tube(m, 6, 6, i % 3 == 0 ? PALE : BLUE, .9f * a, t * .3f, .3f);
        }
        ring(m, 0, -.92f, 0, 0, 1, 0, R * .8f * ease(e * 1.4f), R * 1.6f * ease(e * 1.4f) + .3f, BLUE, a, e * 3);
        m.sign(CRACK, false, 0, -.95f, 0, 0, 1, 0, R * .9f * ease(t / 3), .7f, alpha(0xFF08204A, .9f * (1 - smooth((e - .6f) * 2.5f))));
        drops(m, 0, 0, 0, R * 1.7f, R * .8f, e, 22, 51, .13f * p);
        spray(m, 0, 0, 0, R * 1.8f, clamp(t / 9), 18, 13, .11f * p, .15f);
    }

    /** The Roar arrives: the sea crashes down, the ground jumps. */
    private static void roarCrash(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), a = 1 - smooth((e - .55f) / .45f), R = 2.3f * p, up = sin(PI * clamp(e * .95f + .08f));
        m.sign(CRACK, false, 0, -.96f, 0, 0, 1, 0, R * 1.3f * ease(t / 3), .3f, alpha(0xFF0A1C3C, .92f * a));
        crownWall(m, 0, -.95f, 0, .5f * p + R * .8f * ease(e * 1.4f), 2.6f * p * up, 1.3f * p * ease(e), 9, .3f, BLUE, a);
        crownWall(m, 0, -.93f, 0, .3f * p + R * .45f * ease(e * 1.4f), 3.6f * p * up, .5f * p, 6, -.8f, SEA, a);
        tips(m, 0, -.95f, 0, .5f * p + R * .8f * ease(e * 1.4f), 2.6f * p * up, 1.3f * p * ease(e), 9, .3f, a);
        int n = 10;                                                    // the heart of it goes up and curls over
        for (int j = 0; j < 4; j++) {
            float g = j * PI / 2 + .5f, h = 4.6f * p * ease(t / 6), out = 2.2f * p * ease(e * 1.5f);
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), q = out * f * f + .2f * p; X[i] = cos(g + f) * q; Y[i] = -1 + h * (1.55f * f - .75f * f * f - .5f * e * e); Z[i] = sin(g + f) * q; W[i] = .46f * p * (1 - .65f * f) * a; }
            tube(m, n, 7, j % 2 == 0 ? BLUE : SEA, .86f * a, t * .2f, .24f);
            foam(m, X[n - 1], Y[n - 1], Z[n - 1], .4f * p, t, j * 9, .11f * p * a, 4);
        }
        for (int i = 0, q = m.some(12, 6); i < q; i++) { float g = i * TAU / 12 + .2f, o = R * (1.05f + .35f * rnd(i, 4)), hop = sin(PI * clamp(e * 1.6f - .1f * rnd(i, 5))) * (.5f + .8f * rnd(i, 6)) * p; FlowSolids.rock(m, cos(g) * o, -.95f + hop, sin(g) * o, (.22f + .16f * rnd(i, 7)) * p * (1 - smooth((e - .75f) * 4)), i + t * .15f, 0xFF2A2E3A, 0xFF7A7E8E); }
        ring(m, 0, -.92f, 0, 0, 1, 0, R * 1.2f * ease(e * 1.3f), R * 2.0f * ease(e * 1.3f) + .4f, BLUE, a, e * 4);
        m.wave(0, -.7f, 0, 0, 1, 0, R * 2.2f, clamp(t / 9), PALE);
        m.halo(0, .4f, 0, .6f, 2.8f * p * (1 - clamp(t / 7)), alpha(FOAM, .8f));
        drops(m, 0, 0, 0, R * 1.7f, 3.2f * p, e, 26, 61, .14f * p);
        spray(m, 0, -.3f, 0, R * 1.6f, clamp(t / 11), 18, 17, .12f * p, .6f);
    }

    /** The Wrath lands: three curved fangs of the sea close upward on the one it reached. */
    private static void fangs(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), a = 1 - smooth((e - .55f) / .45f), grow = ease(t / 4);
        for (int j = 0; j < 3; j++) {
            float g = j * TAU / 3 + .9f; int n = 11;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f) * grow, q = p * (2.6f - 2.4f * f * f); X[i] = cos(g + f * .9f) * q; Y[i] = -1 + 4.1f * p * (float) Math.sin(f * 1.9f); Z[i] = sin(g + f * .9f) * q; W[i] = .68f * p * (1 - i / (n - 1f)) * a + .01f; }
            tube(m, n, 7, DEEP, .9f * a, t * .2f, .3f);
            for (int i = 0; i < n; i++) { X[i] *= .82f; Z[i] *= .82f; W[i] *= .42f; }
            band(m, n, FOAM, a, t * .3f, 2);
        }
        ring(m, 0, -.92f, 0, 0, 1, 0, 1.3f * p * ease(e), 2.8f * p * ease(e * 1.3f) + .3f, SEA, a, e * 3);
        crownWall(m, 0, -.95f, 0, .5f * p + 1.2f * p * ease(e), 1.1f * p * sin(PI * clamp(e * 1.2f)), .9f * p, 8, -e, DEEP, a);
        drops(m, 0, 1.2f * p, 0, 2.4f * p, 1.4f * p, e, 16, 71, .12f * p);
        m.halo(0, .8f * p, 0, .5f, 1.6f * p * (1 - clamp((t - 2) / 7)), alpha(PALE, .8f));
    }

    // ================================================================ the torrent
    /** Sea Dragon's Torrent: a river let loose, three layers of rolling water that widen into a foaming front. */
    private static void torrent(MagicMesh m, float t, float dur, float len, float p) {
        float reach = mix(2.2f, len, ease(t / 6)), a = 1 - smooth((t - dur + 6) / 6), wide = len * .38f;
        for (int j = -2; j <= 2; j++) {
            int n = m.some(14, 9);
            for (int i = 0; i < n; i++) {
                float f = i / (n - 1f), x = mix(1.5f, reach - .2f * Math.abs(j), f), k = clamp((x - 1.5f) / Math.max(1, len - 1.5f)), roll = sin(x * 1.35f - t * 1.5f + j * 1.9f);
                X[i] = x; Y[i] = -.45f - .4f * k + .75f * roll * k + (j == 0 ? .35f * k : 0); Z[i] = j * wide * .48f * k + .18f * sin(x * .9f - t + j) * k;
                W[i] = (.12f + (j == 0 ? 1.0f : Math.abs(j) == 1 ? .85f : .55f) * k) * p * (1 + .2f * roll) * (.4f + .6f * a);
            }
            tube(m, n, 8, j == 0 ? BLUE : Math.abs(j) == 1 ? SEA : DEEP, .8f * a, t * .34f, .22f);
        }
        int cols = m.some(13, 8);                                       // the breaking front
        for (int row = 0; row < 5; row++) {
            float f = row / 4f;
            for (int i = 0; i < cols; i++) {
                float u = i / (cols - 1f) * 2 - 1, k = clamp((reach - 1.5f) / Math.max(1, len - 1.5f)), high = (3.1f - 1.5f * u * u) * p * k * (.85f + .15f * sin(u * 7 + t));
                float curl = f * f * f;
                m.node(reach - u * u * 1.4f * k - .9f * k + f * .9f * k + curl * .9f * k, -1.45f + high * (float) Math.sin(f * 2.15f), u * wide * 1.15f * k, u * 1.6f, 1.05f - f - t * .12f, alpha(blend(SEA, FOAM, f * f), a * .95f));
            }
        }
        m.net(OWN, false, cols);
        float k = clamp((reach - 1.5f) / Math.max(1, len - 1.5f));
        for (int i = 0, q = m.some(20, 8); i < q; i++) { float u = i / 19f * 2 - 1, h = rnd(i, 3); stone(m, reach + .2f + .5f * h + .4f * sin(t + i), -1.45f + (2.3f - u * u) * p * k * (.6f + .6f * h) * (float) Math.abs(sin(t * .25f + i)), u * wide * 1.15f * k, .12f * p * a * k, i + t * .4f, t * .3f + i, PALE, FOAM); }
        spray(m, reach, -.2f, 0, 3f * p, frac(t / 9f), 14, 23, .09f * p, .35f);
        for (int c = 0; c < 2; c++) {                                   // two crests rolling down the river
            float f = frac(t * .11f + c * .5f), x = mix(2.0f, reach - .8f, f), w = wide * clamp((x - 1.5f) / Math.max(1, len - 1.5f)) + .25f, high = (1.0f + 1.6f * f) * p * sin(PI * clamp(f * .9f + .05f));
            int q = m.some(12, 7);
            for (int row = 0; row < 4; row++) {
                float v = row / 3f;
                for (int i = 0; i < q; i++) { float u = i / (q - 1f) * 2 - 1; m.node(x - u * u * .8f + v * v * .9f, -1.2f + high * (1 - .45f * u * u) * (float) Math.sin(v * 2.3f), u * w, u * 1.3f + c * .4f, 1.05f - v - t * .08f, alpha(blend(BLUE, FOAM, v * v * .7f), a * .95f)); }
            }
            m.net(OWN, false, q);
        }
    }

    /** ...and where the river passes a wave heaves up higher than a man and falls over in foam. */
    private static void breaker(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), a = 1 - smooth((e - .55f) / .45f), up = sin(PI * clamp(e * .95f + .1f));
        for (int layer = 0; layer < 2; layer++) {
            float o = ease(e * 1.3f - layer * .12f + .12f);
            float r = p * (.5f + (2.0f - layer * .8f) * o);
            crownWall(m, 0, -.95f, 0, r, p * (2.3f + .9f * layer) * up, .9f * p * o, 6 - layer, layer * .7f + e, layer == 0 ? SEA : BLUE, a);
            tips(m, 0, -.95f, 0, r, p * (2.3f + .9f * layer) * up, .9f * p * o, 6 - layer, layer * .7f + e, a);
            ring(m, 0, -.92f + layer * .02f, 0, 0, 1, 0, r * .5f, r * 1.35f, BLUE, a * .85f, e * 3);
        }
        foam(m, 0, -.95f + 2.9f * p * up, 0, .9f * p, t, 3, .2f * p * a, 12);
        drops(m, 0, -.3f, 0, 2.8f * p, 2.0f * p, e, 16, 81, .14f * p);
        spray(m, 0, -.5f, 0, 2.6f * p, clamp(t / 10), 12, 19, .1f * p, .45f);
    }

    // ================================================================ round the caster
    /** Sea Dragon's Cradle: waves cupped round you like two hands, a hood of water rocking overhead, drops that hang still. */
    private static void cradle(MagicMesh m, float t, float dur, float r) {
        float in = ease(t / 8), a = smooth(t / 3) * (1 - smooth((t - dur + 14) / 14)), rock = .13f * sin(t * .09f), rr = r * (.55f + .45f * in);
        int cols = m.some(40, 24);
        for (int row = 0; row < 5; row++) {                             // the bowl: a high swell at both sides, low in front and behind
            float f = row / 4f;
            for (int i = 0; i <= cols; i++) {
                float g = TAU * (i % cols) / cols, side = sin(g) * sin(g), high = (.45f + 1.55f * side + .12f * sin(g * 5 + t * .2f)) * in, curl = f * f, q = rr * (1 - .06f * f - .2f * curl * side) + .25f * sin(PI * f), z = sin(g) * q;
                m.node(cos(g) * q, .03f + high * (float) Math.sin(f * 1.75f) + z / r * rock * r * .5f, z, i * 5f / cols, 1.05f - f * .95f + t * .012f, alpha(blend(SEA, FOAM, f * f * f), a * (.82f - .12f * f)));
            }
        }
        m.net(OWN, false, cols + 1);
        for (int k = 0; k < 3; k++) {                                   // the hood: three slow arcs over your head
            int n = m.some(18, 10); float x = (k - 1) * r * .5f, h = (k == 1 ? 3.4f : 2.9f) * (.6f + .4f * r / 4f) * in, half = rr * (k == 1 ? 1f : .82f);
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), g = PI * f, lean = rock * 2.2f * (k == 1 ? 1 : -.6f), y = sin(g) * h; X[i] = x + sin(g) * sin(t * .06f + k * 2) * .5f; Y[i] = 1.0f * sin(g) * 0 + .2f + y; Z[i] = cos(g) * half + y * lean; W[i] = (k == 1 ? .34f : .22f) * (.5f + .5f * sin(g)) * (r / 4f); }
            tube(m, n, 7, k == 1 ? BLUE : PALE, .66f * a, t * (k == 1 ? .08f : -.08f), .3f);
        }
        for (int i = 0, n = m.some(34, 14); i < n; i++) {               // drops that have forgotten how to fall
            float g = i * 2.4f, q = rr * (.45f + .45f * rnd(i, 2)), y = .4f + 2.6f * rnd(i, 3) + .09f * sin(t * .07f + i);
            stone(m, cos(g) * q, y * in, sin(g) * q, .06f * a, g + t * .02f, t * .015f + i, i % 3 == 0 ? PALE : DEEP, i % 3 == 0 ? FOAM : BLUE);
        }
        for (int i = 0, n = m.some(14, 6); i < n; i++) { float f = frac(t * .018f + rnd(i, 4)), g = i * 2.4f + 1, q = rr * (.35f + .5f * rnd(i, 5)); m.sprite(SPARK, true, cos(g) * q, .1f + f * 2.4f, sin(g) * q, .2f * sin(PI * f), g, alpha(0xFF9CFFE8, a)); }     // mending
        ring(m, 0, .03f, 0, 0, 1, 0, rr * .72f, rr * 1.04f, BLUE, a * .9f, t * .05f);
        float o = frac(t / 26f); ring(m, 0, .05f, 0, 0, 1, 0, rr * (1 - o) * .85f, rr * (1 - o) * .95f + .05f, PALE, a * sin(PI * o) * .8f, t * .1f);
    }

    /** A whirlpool lying on the dome: three arms wound round the point (ux, uy, uz). */
    private static void whirl(MagicMesh m, float ux, float uy, float uz, float R, float size, float spin, int color, float a) {
        axes(ux, uy, uz); float ax = F[3], ay = F[4], az = F[5], bx = F[6], by = F[7], bz = F[8], cx = F[0], cy = F[1], cz = F[2];
        for (int arm = 0; arm < 3; arm++) {
            int n = m.some(14, 8);
            for (int i = 0; i < n; i++) {
                float f = i / (n - 1f), ang = size * (.04f + .96f * f), g = spin + arm * TAU / 3 + f * 4.4f, s = (float) Math.sin(ang), c = (float) Math.cos(ang), cg = cos(g), sg = sin(g);
                X[i] = (cx * c + (ax * cg + bx * sg) * s) * R * 1.015f; Y[i] = (cy * c + (ay * cg + by * sg) * s) * R * 1.015f; Z[i] = (cz * c + (az * cg + bz * sg) * s) * R * 1.015f; W[i] = R * size * (.02f + .15f * sin(PI * clamp(f * .9f + .06f)));
                if (Y[i] < .05f) Y[i] = .05f;
            }
            band(m, n, color, a, spin * .5f, 1.6f);
        }
        m.sprite(SOFT, false, cx * R, Math.max(.05f, cy * R), cz * R, R * size * .12f, 0, alpha(ABYSS, a * .6f));
    }

    /** Sea Dragon's Nest: a high dome of water with great whirlpools turning on it. */
    private static void nest(MagicMesh m, float t, float dur, float r) {
        float up = ease(t / 12), a = smooth(t / 3) * (1 - smooth((t - dur + 16) / 16)), R = r * (.75f + .25f * up);
        for (int i = 0; i <= 8; i++) { float g = PI / 2 * i / 8 * up; m.ring(sin(g) * R, Math.max(.01f, cos(g) * R), alpha(blend(DEEP, BLUE, i / 8f), a * (.56f - .06f * i / 8f))); }
        m.turned(OWN, false, 0, 0, 0, 0, 1, 0, 30, 7, 2.2f, -t * .015f, t * .006f, .55f, EVEN);
        if (up > .95f) {
            for (int k = 0; k < 5; k++) { float g = k * TAU / 5 + t * .022f, lat = .42f; whirl(m, cos(g) * cos(lat), sin(lat), sin(g) * cos(lat), R, .46f, -t * .2f + k, k % 2 == 0 ? PALE : BLUE, a * .8f); }
            for (int k = 0; k < 2; k++) { float g = k * PI + .9f + t * .022f, lat = 1.05f; whirl(m, cos(g) * cos(lat), sin(lat), sin(g) * cos(lat), R, .36f, -t * .24f + k * 2, BLUE, a * .8f); }
        }
        ring(m, 0, .04f, 0, 0, 1, 0, R * .82f, R * 1.08f, BLUE, a, t * .06f);
        crownWall(m, 0, 0, 0, R, (.55f + .2f * sin(t * .25f)) * up, .3f, 18, t * .03f, BLUE, a);
        for (int i = 0, n = m.some(24, 10); i < n; i++) { float g = i * 2.4f + t * .05f, h = frac(t * .02f + rnd(i, 3)), c = (float) Math.cos(h * 1.45f); stone(m, cos(g) * c * R * 1.07f, (float) Math.sin(h * 1.45f) * R * 1.07f * up, sin(g) * c * R * 1.07f, .11f * a * sin(PI * h), g, t * .1f + i, PALE, FOAM); }
    }

    private static float come4(float t) { return ease((t - 3 * 2.2f) / 11); }

    /** Sea Dragon's Scale Mail: rows of water scales wheel in from the ground and lock round the body, then break away. */
    private static void scaleMail(MagicMesh m, float t, float dur, float r) {
        float a = 1 - smooth((t - dur + 8) / 8), fly = ease((t - dur + 12) / 12);
        PaintFigure.rest();
        for (int row = 0; row < 4; row++) {
            int n = m.some(9, 6);
            float come = ease((t - row * 2.2f) / 11); if (come <= 0) continue;
            float q = mix(r, row == 0 ? .66f : row == 1 ? .52f : row == 2 ? .66f : .82f, come) + 1.5f * fly, y = mix(0, .12f + .31f * row, come) + .25f * fly * row, spin = (1 - come) * (row % 2 == 0 ? 3f : -3f) + (row % 2) * PI / n;
            for (int i = 0; i < n; i++) {
                float g = TAU * i / n + spin, lock = come >= .99f ? 1 + .05f * sin(t * .5f - row * 1.3f) : 1;
                SCALE.draw(m, cos(g) * q * lock, y, sin(g) * q * lock, .033f * (.6f + .4f * come) * a, PI / 2 - g, -.34f - (1 - come) * 1.2f - fly, -99, 99, .1f, row % 2 == 0 ? 0xFF9CC4FF : 0xFFFFFFFF);
            }
        }
        float c = clamp((t - 14) / 7);
        ring(m, 0, .9f * c + .2f, 0, 0, 1, 0, .8f + .2f * c, 1.0f + .6f * c, PALE, (1 - c) * (c > 0 ? 1 : 0), t * .3f);
        if (t > 13 && t < 22) for (int i = 0, n = m.some(12, 6); i < n; i++) { float g = i * TAU / 12, f = (t - 13) / 9f; m.sprite(SPARK, true, cos(g) * .8f, .3f + 1.0f * f + .2f * rnd(i, 2), sin(g) * .8f, .24f * (1 - f), g, FOAM); }
        for (int j = 0; j < 3; j++) {                                   // water that carries them in
            int n = m.some(16, 8); float come = ease(t / 14);
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), g = j * TAU / 3 + f * 4 - t * .3f, q = mix(r * 1.15f, .9f, come * f); X[i] = cos(g) * q; Y[i] = .06f + 1.15f * f * come; Z[i] = sin(g) * q; W[i] = .14f * sin(PI * clamp(f * .9f + .05f)); }
            band(m, n, BLUE, 1 - smooth((t - 14) / 8), t * .3f, 2);
        }
        for (int side = -1; side <= 1 && come4(t) > .9f; side += 2) {      // the shoulder guards: a fan of bigger scales each side
            for (int i = 0; i < 3; i++) SCALE.draw(m, (i - 1) * .24f, 1.36f - Math.abs(i - 1) * .05f + .25f * fly, side * (.86f + 1.5f * fly), .034f * a, side > 0 ? 0 : PI, -1.05f - fly, -99, 99, .1f, 0xFFFFFFFF);
        }
        float o = ease(t / 18); ring(m, 0, .04f, 0, 0, 1, 0, 2.5f * r * o * .72f, 2.5f * r * o, BLUE, 1 - smooth((t - 7) / 9), t * .1f);     // the wash that mends the others
        ring(m, 0, .03f, 0, 0, 1, 0, .7f, r * .9f * o, SEA, a * .7f, t * .05f);
        drops(m, 0, .8f, 0, 2.6f, 1.2f, clamp((t - dur + 12) / 12), 14, 91, .08f);
    }

    /** Aqua Curtain: a round lip of water hangs over you and pours down in separate falls, pleated like a stage curtain, a splash at the foot of each; you see between them. */
    private static void curtain(MagicMesh m, float t, float dur, float r) {
        float R = Math.max(3.2f, r), drop = ease(t / 9), a = smooth(t / 2) * (1 - smooth((t - dur + 12) / 12)), H = 3.6f, gone = smooth((t - dur + 12) / 12);
        int falls = 8, cols = m.some(5, 3), rows = 5;
        for (int k = 0; k < falls; k++) {
            float from = TAU * k / falls + t * .012f, wide = TAU / falls * .38f, low = H * (1 - drop * (.92f + .08f * rnd(k, 2)));
            for (int row = 0; row <= rows; row++) {
                float f = row / (float) rows, y = mix(H, Math.max(0, low), f) * (1 - gone * f * .2f);
                for (int i = 0; i <= cols; i++) {
                    float u = i / (float) cols, g = from + wide * u * (1 + .35f * f * f) - wide * .17f * f * f, pleat = sin(u * PI * 3), q = R + .14f * pleat * (.4f + f) + .3f * f * f;
                    float edge = i == 0 || i == cols ? 1 : 0;
                    m.node(cos(g) * q, y, sin(g) * q, u * 1.4f + k * .3f, f * 1.5f - t * .13f, alpha(blend(blend(SEA, DEEP, .5f + .5f * pleat), FOAM, Math.max(edge * .6f, f > .85f ? .55f : row == 0 ? .3f : 0)), a * (.74f - .24f * (1 - Math.abs(2 * f - 1)) * (1 - edge))));
                }
            }
            m.net(OWN, false, cols + 1);
            if (drop > .8f) { float g = from + wide * .5f; crownWall(m, cos(g) * (R + .15f), 0, sin(g) * (R + .15f), .32f, .4f + .15f * sin(t * .9f + k), .22f, 5, t * .2f + k, BLUE, a); }
        }
        int n = Math.min(39, m.some(36, 18));                             // the rolled lip they pour from
        for (int i = 0; i <= n; i++) { float g = TAU * i / n; X[i] = cos(g) * R; Y[i] = H + .1f * sin(g * 9 + t * .4f); Z[i] = sin(g) * R; W[i] = .24f * ease(t / 5) * a; }
        tube(m, n + 1, 8, BLUE, .92f * a, t * .2f, .28f);
        for (int i = 0; i <= n; i++) { Y[i] += W[i] * .9f; W[i] *= .42f; }
        tube(m, n + 1, 5, PALE, a, -t * .3f, .3f);
        ring(m, 0, .04f, 0, 0, 1, 0, R * .82f, R + .9f + .2f * sin(t * .5f), BLUE, a * drop, t * .1f);
        for (int i = 0, q = m.some(20, 8); i < q; i++) { float f = frac(t * .07f + rnd(i, 3)), g = i * 2.4f; stone(m, cos(g) * (R + .35f + .7f * f), 2.6f * f * (1 - f) * (.5f + rnd(i, 4)), sin(g) * (R + .35f + .7f * f), .11f * a * (1 - f), g, t * .3f, PALE, FOAM); }
        float s = clamp(t / 14); ring(m, 0, .9f, 0, 0, 1, 0, .6f + 1.5f * s, .75f + 1.7f * s, PALE, (1 - s) * .8f, t * .2f);      // the fire is washed off
    }

    /** Sea Dragon God's Vortex: a great whirlpool that hauls everything to a black eye, the sea god's serpent circling in it. */
    private static void vortex(MagicMesh m, float t, float dur, float r) {
        float in = ease(t / 6), a = smooth(t / 2) * (1 - smooth((t - dur + 9) / 9)), R = r * (.5f + .5f * in), spin = t * .28f;
        int cols = m.some(36, 22), rows = 6;
        for (int row = 0; row <= rows; row++) {                         // the pit: high swell outside, falling to the eye
            float f = row / (float) rows, q = R * (.12f + .9f * f), y = .06f + 1.0f * in * (float) Math.pow(f, 2.2f) * (1 - smooth((f - .85f) * 6) * .5f);
            for (int i = 0; i <= cols; i++) {
                float g = TAU * (i % cols) / cols - spin * (1.6f - f) + f * 2.6f;
                m.node(cos(g) * q, y, sin(g) * q, 6f * i / cols, f * 1.4f + t * .09f, alpha(blend(ABYSS, BLUE, f * 1.2f), a * (.5f + .45f * (float) Math.sin(PI * clamp(f * .85f + .1f)))));
            }
        }
        m.net(OWN, false, cols + 1);
        for (int arm = 0; arm < 5; arm++) {                              // white arms winding in
            int n = m.some(20, 12);
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), q = R * (.12f + 1.05f * f), g = arm * TAU / 5 - spin + (1 - f) * 4.4f; X[i] = cos(g) * q; Y[i] = .16f + 1.05f * in * (float) Math.pow(f, 2.2f); Z[i] = sin(g) * q; W[i] = R * .085f * sin(PI * clamp(f * .92f + .02f)); }
            band(m, n, arm % 2 == 0 ? PALE : BLUE, a * .82f, t * .16f, 2.2f);
        }
        m.sprite(SOFT, false, 0, .2f, 0, R * .34f * in, 0, alpha(0xFF020A28, a));
        ring(m, 0, .1f, 0, 0, 1, 0, R * .1f, R * .22f, ABYSS, a, spin);
        for (int i = 0, n = m.some(24, 10); i < n; i++) { float f = 1 - frac(t * .045f + rnd(i, 3)), q = R * (.12f + 1.05f * f), g = i * 2.4f - spin * 1.3f + (1 - f) * 4.4f; stone(m, cos(g) * q, .25f + 1.1f * (float) Math.pow(f, 2.2f) + .15f * rnd(i, 4), sin(g) * q, .13f * a * smooth(f * 4), g, t * .3f + i, PALE, FOAM); }
        float head = -spin * .85f, sr = R * .82f, size = .085f * (R / 5f) * a;
        int body = m.some(20, 12);
        for (int i = 0; i < body; i++) { float f = i / (body - 1f), g = head - 3.4f * (1 - f) - .1f; X[i] = cos(g) * sr; Y[i] = .95f + .3f * sin(g * 3 + t * .1f); Z[i] = sin(g) * sr; W[i] = size * (1.5f + 6.5f * f); }
        tube(m, body, 7, BLUE, .75f * a, t * .2f, .22f);
        for (int i = 0, n = m.some(13, 8); i < n; i++) { float g = head - .23f * (i + 1), k = size * (1 - i * .058f); if (g < head - 3.6f) break; SEG.draw(m, cos(g) * sr, .95f + .3f * sin(g * 3 + t * .1f), sin(g) * sr, k * 1.15f, (float) Math.atan2(sin(g) , -cos(g)), 0, -99, 99, .1f, 0xFFFFFFFF); }
        PaintFigure.rest(); PaintFigure.bend(1, .5f, 0, 0); SERPENT.draw(m, cos(head) * sr, 1.2f + .3f * sin(head * 3 + t * .1f), sin(head) * sr, size * 1.25f, (float) Math.atan2(sin(head), -cos(head)), -.2f, -99, 99, .1f, 0xFFFFFFFF); PaintFigure.rest();
        crownWall(m, 0, 0, 0, R * 1.08f, .8f * sin(PI * clamp(t / 16f)), .7f, 14, -spin, SEA, a * (1 - clamp(t / 20)));
    }

    // ================================================================ tail, undertow, dash, geyser
    /** Sea Dragon God's Tail: a great scaled tail of water lashes round in front of you, a crescent wave thrown off it. */
    private static void tail(MagicMesh m, float t, float dur, float len, float p) {
        float sweep = ease(t / (dur * .65f)), ang = mix(-1.0f, 1.25f, sweep), a = 1 - smooth((t - dur + 5) / 5), L = Math.max(5f, len), R = L * .74f, size = .052f * (L / 7f) * smooth(a * 1.5f) * ease(.3f + t / 4);
        int n = m.some(15, 10);
        for (int i = 0; i < n; i++) {                                    // the thick end trails, the fin leads
            float f = i / (n - 1f), g = ang - (1 - f) * 1.75f, q = R + .9f * sin(f * 2.6f) * sweep - .5f * (1 - f) * (1 - f);
            X[i] = cos(g) * q; Y[i] = -1.05f + .9f * sin(f * 2.5f) * (.4f + .6f * sweep); Z[i] = sin(g) * q; W[i] = size * (10f - 6f * f) * (.3f + .7f * clamp(f * 5));
        }
        tube(m, n, 8, SEA, .62f * a, t * .2f, .24f);
        PaintFigure.rest();
        for (int i = 1; i < n - 1; i++) { float k = size * (1.12f - .62f * i / (n - 1f)) * clamp(i / 3f); SEG.draw(m, X[i], Y[i], Z[i], k, (float) Math.atan2(X[i + 1] - X[i - 1], Z[i + 1] - Z[i - 1]), 0, -99, 99, .1f, 0xFFFFFFFF); }
        FLUKE.draw(m, X[n - 1], Y[n - 1], Z[n - 1], size * 1.9f, (float) Math.atan2(X[n - 2] - X[n - 1], Z[n - 2] - Z[n - 1]) + PI, 0, -99, 99, .1f, 0xFFFFFFFF);
        int cols = m.some(24, 14);                                       // the wave it drags round
        for (int row = 0; row < 4; row++) {
            float f = row / 3f;
            for (int i = 0; i < cols; i++) {
                float u = i / (cols - 1f), g = mix(-1.45f, ang - .1f, u), high = (.25f + 1.6f * u * u) * (L / 7f) * (.7f + .3f * sin(u * 11 + t)), q = L * (.9f + .14f * sweep) + .9f * f * f + .25f * sin(u * 9);
                m.node(cos(g) * q, -1.45f + high * (float) Math.sin(f * 1.9f), sin(g) * q, u * 5, 1.05f - f, alpha(blend(SEA, FOAM, f * f * .8f), a * (.25f + .65f * u)));
            }
        }
        m.net(OWN, false, cols);
        for (int i = 0, q = m.some(18, 8); i < q; i++) { float u = rnd(i, 3), g = mix(-1.4f, ang, u), o = L * (1.05f + .3f * rnd(i, 4) * sweep); stone(m, cos(g) * o, -1.1f + 2.4f * u * rnd(i, 5) * a, sin(g) * o, .13f * a * u, i + t * .5f, t * .4f + i, PALE, FOAM); }
    }

    /** Riptide Undertow: two currents swing in wide from both sides, a whirlpool opens under the foe and ropes of water climb over his head. */
    private static void undertow(MagicMesh m, float t, float dur, float len, float p) {
        float a = 1 - smooth((t - dur + 10) / 10), run = ease(t / 7), ground = -1.0f, end = len - .2f;
        float cur = 1 - smooth((t - 15) / 12);                           // the racing currents, gone once it holds
        if (cur > .02f) for (int j = -1; j <= 1; j += 2) {
            int n = m.some(18, 10);
            for (int i = 0; i < n; i++) { float f = i / (n - 1f) * run, x = mix(1.5f, end, f), arc = sin(PI * clamp(f)); X[i] = x; Y[i] = mix(-.5f, ground - .2f, smooth(f * 3)) + 1.1f * arc * Math.abs(sin(x * .8f - t * .7f + j)); Z[i] = j * (.9f + 2.1f * arc) * p; W[i] = .5f * p * (.3f + .7f * sin(PI * clamp(f * .8f + .2f))) * cur; }
            tube(m, n, 7, j < 0 ? BLUE : SEA, .88f * cur, t * .4f, .25f);
            for (int i = 0; i < n; i++) { Y[i] += W[i] * .8f; W[i] *= .45f; }
            band(m, n, FOAM, cur, t * .5f, 2);
        }
        float hold = ease((t - 4) / 7); if (hold <= 0) return;
        float tug = 1 - .14f * (float) Math.pow(.5f + .5f * sin(t * .42f), 4);
        for (int j = 0; j < 3; j++) {                                    // three ropes of water winding up over him
            int n = m.some(22, 12);
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), g = j * TAU / 3 + f * 5.6f - t * .24f, q = mix(2.6f, .75f, smooth(f * 1.35f)) * tug * p; X[i] = len + cos(g) * q; Y[i] = ground - .3f + 3.6f * f * hold; Z[i] = sin(g) * q; W[i] = .4f * p * (1 - .62f * f) * a; }
            tube(m, n, 7, j == 1 ? PALE : BLUE, .92f * a, t * .3f, .25f);
        }
        foam(m, len, ground + 3.3f * hold, 0, .8f * p, t, 17, .18f * p * a, 8);
        float y = ground - .46f;
        for (int arm = 0; arm < 4; arm++) {                              // the whirl under him
            int n = m.some(14, 8);
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), q = (.3f + 3.4f * f) * p * hold, g = arm * PI / 2 + (1 - f) * 3.6f - t * .26f; X[i] = len + cos(g) * q; Y[i] = y + .1f + .6f * f * f; Z[i] = sin(g) * q; W[i] = .4f * p * sin(PI * clamp(f * .92f + .04f)) * a; }
            band(m, n, arm % 2 == 0 ? FOAM : BLUE, a, t * .2f, 2);
        }
        ring(m, len, y + .04f, 0, 0, 1, 0, .3f * p, 3.5f * p * hold, DEEP, a * .9f, t * .1f);
        for (int i = 0, q = m.some(12, 6); i < q; i++) { float f = 1 - frac(t * .05f + rnd(i, 3)), g = i * 2.4f - t * .2f; stone(m, len + cos(g) * 2.6f * f * p, y + .3f + 1.2f * rnd(i, 4) * f, sin(g) * 2.6f * f * p, .14f * a * hold, g, t * .3f, PALE, FOAM); }
        crownWall(m, len, y, 0, .5f * p + 2.2f * p * ease((t - 4) / 9), (.7f + 1.4f * (1 - smooth((t - 10) / 8))) * p * hold * a, .5f, 9, t * .1f, SEA, a * .9f);
    }

    /** Riptide Dash: the wave you ride: it races forward, rising on one side and curling over like a breaker, foam at its lip and a wake behind. */
    private static void dash(MagicMesh m, float t, float dur, float len, float p) {
        float go = ease(t / (dur * .55f)), at = mix(1.6f, len, go), a = 1 - smooth((t - dur + 5) / 5), g = -1.0f, sink = 1 - .65f * smooth((t - dur * .55f) / (dur * .45f));
        int cols = m.some(18, 11);
        float reach = Math.min(6f, at - 1);
        for (int row = 0; row < 8; row++) {                             // one great wave that rises on your left and curls over your head
            float f = row / 7f, ang = f * PI * .8f;
            for (int i = 0; i < cols; i++) {
                float u = i / (cols - 1f), R = 2.75f * p * sink * sin(PI * clamp(u * .65f + .25f)), x = at + .6f - u * reach - .5f * sin(ang);
                m.node(x, g + 1.45f * R * sin(ang) + .1f * sin(u * 13 - t * 2 + row) * f, -R * cos(ang) * (1 + .12f * f), u * 3 - t * .3f, 1.05f - f, alpha(blend(blend(DEEP, BLUE, f * 1.6f), FOAM, f * f * f), a * (.95f - .35f * u - .12f * sin(ang))));
            }
        }
        m.net(OWN, false, cols);
        for (int i = 0; i < cols; i++) { float u = i / (cols - 1f), R = 2.75f * p * sink * sin(PI * clamp(u * .65f + .25f)); X[i] = at + .6f - u * reach - .3f; Y[i] = g + 1.45f * R * sin(PI * .8f); Z[i] = -R * cos(PI * .8f) * 1.12f; W[i] = .42f * p * sink * (1 - .7f * u) * a; }
        tube(m, cols, 7, FOAM, .92f * a, t * .4f, .25f);                  // the lip that falls
        for (int k = 1; k < cols; k += cols / 3) foam(m, X[k], Y[k] - .2f, Z[k], .5f * p, t, 5 + k, .16f * p * a * sink, 5);
        crownWall(m, at - 1.2f, g, 1.5f * p, .8f * p, 1.3f * p * sink * a, .6f * p, 6, t * .25f, SEA, a);     // the spray off your right
        for (int j = -1; j <= 1; j++) {                                  // the wake
            int n = m.some(16, 9);
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), x = mix(Math.max(.8f, at - 8), at, f); X[i] = x; Y[i] = g + .05f + .14f * f * Math.abs(sin(x * 1.6f - t * 1.3f + j * 2)) * sink; Z[i] = j * .75f * p * (1 - .6f * f) + .2f * sin(x - t + j); W[i] = (j == 0 ? .65f : .3f) * p * (.15f + .85f * f); }
            band(m, n, j == 0 ? BLUE : PALE, a * .9f, t * .35f, 2.5f);
        }
        for (int i = 0, q = m.some(22, 9); i < q; i++) { float f = frac(t * .09f + rnd(i, 3)), side = i % 2 == 0 ? 1 : -1, x = at - f * 4; if (x < 1.4f) continue; stone(m, x, g + 2.2f * f * (1 - f) * (.5f + rnd(i, 4)) * sink * p, side * (.3f + 2.6f * f * (.5f + rnd(i, 5))) * p, .11f * a * (1 - f), i + t * .5f, t * .4f + i, PALE, FOAM); }
        spray(m, at + .4f, g + .5f * sink, 0, 1.8f * p, frac(t / 6f), 10, 33, .07f * p, .3f);
    }

    /** Tidal Geyser: the ground splits, a pillar of the sea shoots up, bursts in a head of foam and rains back. */
    private static void geyser(MagicMesh m, float t, float dur, float p) {
        float e = clamp(t / dur), a = 1 - smooth((e - .68f) / .32f), up = ease((t - 2) / 5), fall = smooth((e - .55f) / .45f), H = 6.8f * p * up * (1 - .45f * fall), g = -1f;
        m.sign(CRACK, false, 0, g + .04f, 0, 0, 1, 0, 2.6f * p * ease(t / 2.5f), 1.1f, alpha(0xFF082050, .95f * a));
        ring(m, 0, g + .07f, 0, 0, 1, 0, 1.0f * p * ease(e * 2), 3.0f * p * ease(t / 8) + .2f, SEA, a, e * 3);
        if (t < 4) crownWall(m, 0, g, 0, 1.1f * p, 1.2f * p * sin(PI * t / 4f), .5f, 8, 0, BLUE, 1);
        if (up > 0) {
            int n = 13;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f); X[i] = .12f * sin(f * 9 - t * 1.4f) * f; Y[i] = g + H * f; Z[i] = .12f * cos(f * 8 - t * 1.3f) * f; W[i] = p * (.95f - .25f * f + .55f * (float) Math.pow(1 - f, 6)) * (1 + .14f * sin(f * 17 - t * 1.8f)) * (1 - fall * .65f); }
            tube(m, n, 12, BLUE, .82f * a, t * .34f, .2f);
            for (int i = 0; i < n; i++) W[i] *= .55f;
            tube(m, n, 7, PALE, .7f * a, t * .55f, .17f);
            for (int j = 0; j < 6; j++) {                                // the head of it spills over
                float ang = j * TAU / 6 + .4f; int q = 7;
                for (int i = 0; i < q; i++) { float f = i / (q - 1f), o = (.2f + 1.9f * f) * p * ease((t - 4) / 7); X[i] = cos(ang) * o; Y[i] = g + H + (1.1f * f - 2.3f * f * f - 1.6f * f * fall) * p; Z[i] = sin(ang) * o; W[i] = .42f * p * (1 - .75f * f) * (1 - fall * .7f); }
                tube(m, q, 6, j % 2 == 0 ? BLUE : PALE, .85f * a * up, t * .3f, .3f);
            }
            foam(m, 0, g + H + .1f, 0, 1.0f * p * up, t, 3, .15f * p * a, 12);
            crownWall(m, 0, g, 0, 1.0f * p + .9f * p * ease(e), 1.6f * p * sin(PI * clamp(e * 1.2f)), .9f * p, 9, .2f, SEA, a);
        }
        for (int i = 0, n = m.some(20, 9); i < n; i++) {                 // rain
            float f = frac((t - 6) * .06f + rnd(i, 4)), ang = i * 2.4f, o = (1.0f + 1.6f * rnd(i, 5)) * p; if (t < 8) continue;
            m.streak(STREAK, false, cos(ang) * o, g + H * (1 - f * f), sin(ang) * o, 0, .7f, 0, .06f * p, alpha(FOAM, a), alpha(BLUE, 0));
        }
        drops(m, 0, g + .3f, 0, 2.8f * p, 2.4f * p, clamp(e * 1.3f), 18, 101, .12f * p);
    }
}
