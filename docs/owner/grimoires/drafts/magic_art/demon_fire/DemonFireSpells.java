package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Demon Fire Magic: fire of the abyss, black at the heart and burning violet only at its edge, with horns, fangs and eyes that open. */
final class DemonFireSpells extends MagicArt {
    private static final String[] PAGES = {"demon_fire_strike", "black_flame_bullets", "soul_scorch", "ignition_blast", "black_flame_pillar", "hellfire_wave", "flame_step", "flame_body",
        "black_flame_twister", "black_flame_veil", "demon_fire_apocalypse", "cinder_rebirth", "cinder_lash", "soul_brand", "inferno_gate"};
    private static final int KIT = NAMES.length - 1;
    private static final PaintFigure IMP = new PaintFigure("demon_fire_imp", KIT), SKULL = new PaintFigure("demon_fire_skull", KIT), HAND = new PaintFigure("demon_fire_hand", KIT),
        SOUL = new PaintFigure("demon_fire_soul", KIT), GATE = new PaintFigure("demon_fire_gate", KIT), BRAND = new PaintFigure("demon_fire_brand", KIT);
    private static final int INK = 0xFF08030E, DUSK = 0xFF1E0A32, DEEP = 0xFF46107A, VIOLET = 0xFF8A2AD0, ORCHID = 0xFFC052FF, LILAC = 0xFFEBD2FF, ROSE = 0xFFFF38A8, HORN = 0xFF0C0612, HORNLIT = 0xFF4C2C6E, WHITE = 0xFFFFFFFF;
    private static final float TAU = PI * 2;
    private static final float[] E = new float[10];
    @Override String[] pages() { return PAGES; }

    private static float back(float x) { x = clamp(x) - 1; return 1 + 2.7f * x * x * x + 1.7f * x * x; }

    // ------------------------------------------------------------------ the black flame
    /** One flame of the abyss from its foot along d: a violet rim round a black body. 2 faces. */
    private static void lick(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float half, float a, float t, int seed) {
        if (a < .03f || half < .01f) return;
        float w = .55f * half * sin(t * .9f + seed * 2.1f), s = 1 + .16f * sin(t * .7f + seed * 1.3f), X1 = x + dx * s + w, Y1 = y + dy * s, Z1 = z + dz * s - w * .6f;
        m.streak(LICK, false, X1, Y1, Z1, x - X1, y - Y1, z - Z1, half * 1.34f, alpha(DEEP, a), alpha(VIOLET, a));
        float ax = mix(x, X1, .83f), ay = mix(y, Y1, .83f), az = mix(z, Z1, .83f);
        m.streak(LICK, false, ax, ay, az, x - ax, y - ay, z - az, half * 1.02f, alpha(INK, a), alpha(INK, a));
    }
    /** A rope of black flame through the first n points of X, Y, Z, W: violet rim, black body, a black heart. 3 bands. */
    private static void flow(MagicMesh m, int n, float a, float scroll) {
        if (a < .03f || n < 2) return;
        for (int o = 0; o < 3; o++) {
            for (int i = 0; i < n; i++) {
                float w = W[i] * (o == 0 ? 1.3f : o == 1 ? .95f : .45f);
                m.point(X[i], Y[i], Z[i], w * (o < 2 ? 1 + .2f * sin(i * 2.3f + scroll * 9 + o) : 1), alpha(o == 0 ? VIOLET : INK, a * (i == 0 || i == n - 1 ? .25f : 1)));
            }
            m.ribbon(o == 2 ? RIBBON : FLAME, false, o == 2 ? 1.2f : 2.4f, -scroll * (1 + o * .4f) + o * .31f);
        }
    }
    /** A ring of black flames; {@code swirl} drags them round, {@code out} leans them outward. */
    private static void ringFire(MagicMesh m, float cx, float y, float cz, float r, int n, float high, float half, float spin, float swirl, float out, float a, float t, int salt) {
        for (int i = 0; i < n; i++) {
            float g = spin + i * TAU / n, c = cos(g), s = sin(g), h = high * (.65f + .7f * rnd(i, salt)) * (.82f + .18f * sin(t * .45f + i * 2.3f));
            lick(m, cx + c * r, y, cz + s * r, (c * out - s * swirl) * h, h, (s * out + c * swirl) * h, half, a, t, i + salt);
        }
    }
    /** A curved horn: black, ridged by its own light, from its foot along d, hooking by (bx,by,bz) at the tip. */
    private static void horn(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float bx, float by, float bz, float half, float t) {
        for (int i = 0; i < 7; i++) {
            float f = i / 6f, b = f * f;
            X[i] = x + dx * f + bx * b; Y[i] = y + dy * f + by * b; Z[i] = z + dz * f + bz * b; W[i] = half * (1 - f) * (i % 2 == 0 ? 1.08f : .9f) + .012f;
        }
        stem(m, 7, 5, HORN, HORNLIT, VIOLET, .4f, t);
        m.streak(SPARK, true, X[5], Y[5], Z[5], X[6] - X[5], Y[6] - Y[5], Z[6] - Z[5], half * .45f, alpha(ORCHID, 0), ORCHID);
    }
    /** An almond eye that faces you and opens: black lids with a violet edge, a burning iris and a slit. {@code half} half its width, {@code open} 0..1. */
    private static void eye(MagicMesh m, float x, float y, float z, float half, float open, float a) {
        if (a < .05f || half < .03f) return;
        m.facing(x, y, z, E);
        for (int k = 0; k < 3; k++) {
            float w = half * (k == 0 ? 1.34f : k == 1 ? 1.16f : .9f), h = half * (k == 0 ? .2f + .55f * open : k == 1 ? .12f + .46f * open : .02f + .38f * open), near = .03f * k * half;
            for (int row = 0; row < 3; row++) for (int i = 0; i <= 8; i++) {
                float u = i / 4f - 1, v = (row - 1) * h * (float) Math.pow(Math.max(0, 1 - u * u), .8) , lift = .2f * half * u * u;
                int c = k == 0 ? (row == 1 ? INK : VIOLET) : k == 1 ? INK : row == 1 ? 0xFFFFE6FF : ROSE;
                m.node(x + E[3] * u * w + E[6] * (v + lift) + E[0] * near, y + E[4] * u * w + E[7] * (v + lift) + E[1] * near, z + E[5] * u * w + E[8] * (v + lift) + E[2] * near, .4f, .4f, alpha(c, a));
            }
            m.net(MOON, false, 9);
        }
        float n = .1f * half;
        for (int row = 0; row < 5; row++) { float v = (row / 2f - 1) * half * .36f * open, w = half * .11f * (1 - .9f * Math.abs(row / 2f - 1));
            for (int s = -1; s <= 1; s += 2) m.node(x + E[3] * s * w + E[6] * v + E[0] * n, y + E[4] * s * w + E[7] * v + E[1] * n, z + E[5] * s * w + E[8] * v + E[2] * n, .4f, .4f, alpha(INK, a)); }
        m.net(MOON, false, 2);
        m.sprite(SOFT, true, x + E[0] * n * 3, y + E[1] * n * 3, z + E[2] * n * 3, half * 1.7f, 0, alpha(VIOLET, .28f * a * open));
    }
    /** Burnt ground: a black patch with glowing violet cracks. */
    private static void scorch(MagicMesh m, float x, float y, float z, float r, float a, float turn) {
        m.sign(SOFT, false, x, y + .02f, z, 0, 1, 0, r * 1.25f, 0, alpha(INK, .8f * a)); m.sign(SOFT, false, x, y + .025f, z, 0, 1, 0, r * .8f, 0, alpha(INK, .85f * a));
        m.sign(CRACK, false, x, y + .035f, z, 0, 1, 0, r, turn, alpha(INK, a)); m.sign(CRACK, true, x, y + .05f, z, 0, 1, 0, r * .92f, turn, alpha(ORCHID, .9f * a));
    }
    /** A flat ring of black with a violet lip running outward. */
    private static void shock(MagicMesh m, float x, float y, float z, float r, float e) {
        if (e <= 0 || e >= 1) return;
        m.wave(x, y, z, 0, 1, 0, r * 1.12f, e, ORCHID);
        ripple(m, x, y + .04f, z, 0, 1, 0, r, e, INK);
    }
    /** A spike of black with a violet glint, used where fire turns solid. */
    private static void spike(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float half, float a) {
        if (a < .05f || half < .01f) return;
        thorn(m, x, y, z, dx, dy, dz, half, INK, DEEP);
        m.streak(SPARK, true, x + dx * .55f, y + dy * .55f, z + dz * .55f, dx * .62f, dy * .62f, dz * .62f, half * .5f, alpha(VIOLET, 0), alpha(ORCHID, a));
    }
    /** 0 right before the eye, 1 from two and a half blocks on: what stands round the caster never walls off the view. */
    private static float near(MagicMesh m, float x, float z) { return .12f + .88f * smooth((FlowParts.len(x - m.eye(0), 0, z - m.eye(2)) - 1.2f) / 2.2f); }
    /** A small flare where the demon burn bites again. */
    private static void flicker(MagicMesh m, float t, float dur) {
        float a = span(t, 0, 2, dur * .5f, dur);
        for (int i = 0; i < 5; i++) { float g = i * TAU / 5; lick(m, cos(g) * .3f, -.6f + .1f * t, sin(g) * .3f, cos(g) * .25f, .9f, sin(g) * .25f, .2f, a, t, i); }
    }

    // ------------------------------------------------------------------ the parts
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        switch (spell) {
            case 0 -> lance(m, t, dur, len, p);
            case 1 -> bullet(m, t, dur, len);
            case 2 -> soulHand(m, t, dur, len);
            case 3 -> fuse(m, t, dur, len);
            case 5 -> wave(m, t, dur, len);
            case 6 -> step(m, t, dur, len);
            case 12 -> tailLash(m, t, dur, len);
            case 13 -> brandFly(m, t, dur, len);
            default -> { return false; }
        }
        return true;
    }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        switch (spell) {
            case 4 -> pillar(m, t, dur, r);
            case 6 -> hoofFire(m, t, dur, r);
            case 7 -> body(m, t, dur, r);
            case 8 -> twister(m, t, dur, r);
            case 9 -> veil(m, t, dur, r);
            case 10 -> abyss(m, t, dur, r);
            case 11 -> ashRing(m, t, dur, r);
            case 14 -> gate(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        switch (spell) {
            case 0 -> impale(m, t, dur, p);
            case 1 -> bite(m, t, dur);
            case 2 -> soulPluck(m, t, dur, p);
            case 3 -> detonate(m, t, dur, p);
            case 7 -> kindle(m, t, dur);
            case 10 -> fall(m, t, dur, p);
            case 11 -> rebirth(m, t, dur);
            case 13 -> stamp(m, t, dur, p);
            default -> { return false; }
        }
        return true;
    }

    // ------------------------------------------------------------------ Demon Flame Strike: a barbed lance of black fire bursts out of a torn rift
    private void lance(MagicMesh m, float t, float dur, float len, float p) {
        float a = 1 - smooth((t - dur + 4) / 4), x = 2.2f + (len - 2.2f) * clamp((t - 1) / (dur * .72f)), grow = back(t / 3), far = 1 + Math.min(1, x / 18);
        // the rift it leaves from: two great flame horns curling out to the sides
        float r = (1 - smooth((t - 6) / 7)) * a;
        if (r > .03f) for (int s = -1; s <= 1; s += 2) {
            for (int i = 0; i < 10; i++) { float f = i / 9f, g = -1.2f + 2.9f * f; X[i] = 2.1f + .3f * f; Y[i] = -.2f + sin(g) * 1.7f * grow * (s > 0 ? 1 : .8f); Z[i] = s * (.5f + cos(g) * 1.9f * grow); W[i] = .34f * (1 - f) * r + .02f; }
            flow(m, 10, r, t * .08f + s);
            for (int i = 2; i < 9; i += 2) lick(m, X[i], Y[i], Z[i], -.4f, (Y[i] + .2f) * .45f, Z[i] * .5f, .2f * r, r, t, i + s);
        }
        if (a < .03f) return;
        float h = .6f * p * far;
        point3(m, x - 2.4f, 0, 0, 3.8f + far * .4f, 0, 0, h, h * .5f, .6f, 1, 6, t * .5f, INK, DUSK, 1);
        for (int k = 0; k < 4; k++) {   // barbs raked back from the head
            float g = t * .5f + k * TAU / 4 + .4f, c = cos(g), d = sin(g);
            horn(m, x - .6f, c * h * .6f, d * h * .6f, -.7f, c * 1.1f * far, d * 1.1f * far, -1.1f, -c * .1f, -d * .1f, .2f * far, t);
        }
        float tail = Math.min(x - 1.4f, 9);
        for (int k = 0; k < 3; k++) {   // three braids of fire that wind behind it
            for (int i = 0; i < 12; i++) { float f = i / 11f, g = t * -.9f + k * TAU / 3 + f * 6.5f, q = (.3f + 1.5f * f) * far; X[i] = x - .4f - tail * f; Y[i] = cos(g) * q; Z[i] = sin(g) * q; W[i] = (.34f * (1 - f) + .05f) * far; }
            flow(m, 12, a, t * .11f + k * .3f);
        }
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float g = i * 2.4f + t * .3f, c = cos(g), d = sin(g), bx = x - 1 - (i % 5) * .5f; lick(m, bx, c * .35f, d * .35f, -2.1f, c * 1.2f, d * 1.2f, .3f, a, t, i); }
        for (int k = 0; k < 3; k++) {   // the air it tears stays open behind it: rings of thorns along the path
            float at = len * (.22f + .24f * k), age = t - 1 - dur * .72f * (at - 2.2f) / (len - 2.2f), q = span(age, 0, 1, 9, 14);
            if (q < .05f) continue;
            float R = 1.5f + .85f * k + .5f * ease(age / 8);
            m.wave(at, 0, 0, 1, 0, 0, R * 1.1f, clamp(age / 9), VIOLET);
            for (int i = 0, n = m.some(8, 6); i < n; i++) { float g = i * TAU / n + k * .4f, c = cos(g), d = sin(g); lick(m, at, c * R * .7f, d * R * .7f, -.4f, c * R * .6f, d * R * .6f, .24f + .07f * k, q, t, i + k); }
        }
        m.sprite(SPARK, true, x + 1.45f, 0, 0, .7f * far, t * .7f, alpha(LILAC, a));
        sparks(m, x - 1.5f, 0, 0, 2.2f, frac(t * .14f), m.some(10, 4), 3, LILAC, VIOLET);
    }
    /** Where it pierces: horns of black fire punch up out of the ground through the middle. */
    private void impale(MagicMesh m, float t, float dur, float p) {
        float R = 2.5f * p, a = 1 - smooth((t - dur + 6) / 6), up = back(t / 4);
        for (int q = -1; q <= 1; q += 2) { m.facing(0, 0, 0, E); for (int i = 0; i < 9; i++) { float f = i / 8f, u = q * (f * 2 - 1) * R * 1.05f; X[i] = E[3] * u; Y[i] = .2f + (f * 2 - 1) * R * .55f; Z[i] = E[5] * u; W[i] = .34f * sin(PI * f) * up * (1 - smooth((t - 4) / 7)); } flow(m, 9, 1 - smooth((t - 6) / 6), t * .1f); }
        scorch(m, 0, -1, 0, R * .8f, a, .4f);
        shock(m, 0, -.92f, 0, R * 1.1f, t / 9);
        for (int i = 0; i < 5; i++) {
            float g = i * TAU / 5 + .3f, c = cos(g), s = sin(g), h = (i % 2 == 0 ? 3.9f : 2.9f) * p * up * (.4f + .6f * a);
            lick(m, c * R * .62f, -1.1f, s * R * .62f, -c * R * .55f, h, -s * R * .55f, .42f * p, a, t, i);
            lick(m, c * R * .55f, -1, s * R * .55f, c * .7f * p, 1.4f * p * up, s * .7f * p, .28f * p, a, t, i + 5);
        }
        ringFire(m, 0, -1, 0, R * .95f, m.some(14, 8), 1.6f * up, .34f, .3f, .2f, .7f, a, t, 21);
        sparks(m, 0, 0, 0, R * 1.3f, t / 12, m.some(16, 6), 5, LILAC, VIOLET);
    }

    // ------------------------------------------------------------------ Black Flame Bullets: horned imp skulls spat out with snapping jaws
    private void bullet(MagicMesh m, float t, float dur, float len) {
        float a = 1 - smooth((t - dur + 2) / 2), q = clamp(t / (dur * .9f)), x = 1.6f + (len - 1.6f) * q, far = 1 + Math.min(.8f, x / 18), side = 1.7f * (1 - q * q), y = .35f * (1 - q * q), s = .125f * far * (.55f + .45f * back(t / 2.5f));
        float f = 1 - smooth((t - 2) / 5);   // muzzle: a star of thorns at the shoulder
        if (f > .03f) {
            for (int i = 0; i < 10; i++) { float g = i * TAU / 10 + .2f, c = cos(g), d = sin(g), L = (i % 2 == 0 ? 1.8f : 1.1f) * (.5f + .5f * ease(t / 3)); lick(m, 1.8f, .3f + c * .25f, 1.6f + d * .25f, .5f, c * L, d * L, .28f * f, f, t, i); }
            m.wave(1.8f, .3f, 1.6f, 1, 0, 0, 1.6f, t / 6, ORCHID);
        }
        for (int k = 0; k < 2; k++) {        // smoke rings coughed out along its way
            float u = .28f + .3f * k, at = 1.6f + (len - 1.6f) * u, age = t - dur * .9f * u, v = span(age, 0, 1, 3, 7);
            if (v > .05f) hoop(m, at, .35f * (1 - u * u), 1.7f * (1 - u * u), 1, 0, 0, .7f + .25f * k + .09f * age, .1f * v, .06f, t * .2f, 12, INK, VIOLET, v);
        }
        if (a < .03f) return;
        float tail = Math.min(x - 1.3f, 6);
        for (int i = 0; i < 9; i++) { float g = i / 8f, xx = x - .3f - tail * g, u = clamp((xx - 1.6f) / (len - 1.6f)); X[i] = xx; Y[i] = .35f * (1 - u * u) + .2f * sin(i * 1.7f - t * 1.8f) * g; Z[i] = 1.7f * (1 - u * u); W[i] = (.55f * (1 - g) + .04f) * far; }
        flow(m, 9, a, t * .13f);
        for (int i = 0, n = m.some(9, 6); i < n; i++) { float g = i * TAU / n + t * .25f, c = cos(g), d = sin(g); lick(m, x - .2f, y + c * .5f * far, side + d * .5f * far, -1.5f, c * 1.1f * far, d * 1.1f * far, .32f * far, a, t, i); }
        PaintFigure.rest(); PaintFigure.bend(1, .28f + .26f * sin(t * 2.2f), 0, 0);
        IMP.draw(m, x, y - .05f, side, s, PI / 2, 0, -99, 99, .1f, alpha(WHITE, a));
        m.sprite(SOFT, true, x + .7f, y, side, .7f * far, 0, alpha(VIOLET, .45f * a));
    }
    /** The hit: two rows of fangs snap shut over the foe. */
    private void bite(MagicMesh m, float t, float dur) {
        float a = 1 - smooth((t - dur + 6) / 6), shut = smooth((t - 1) / 4), gap = 2.2f * (1 - shut) + .3f, R = 1.85f;
        m.facing(0, 0, 0, E);
        float rx = E[3], rz = E[5];
        for (int s = -1; s <= 1; s += 2) {
            for (int i = 0; i < 9; i++) { float u = i / 4f - 1, c = (float) Math.sqrt(Math.max(0, 1 - u * u * .85f)); X[i] = rx * u * R; Y[i] = .2f + s * (gap * .5f + .95f * c); Z[i] = rz * u * R; W[i] = .34f * c + .05f; }
            flow(m, 9, a, t * .08f * s);
            for (int i = 1; i < 8; i++) { float u = i / 4f - 1, c = (float) Math.sqrt(Math.max(0, 1 - u * u * .85f)), l = (i == 2 || i == 6 ? .95f : .55f);
                thorn(m, rx * u * R, .2f + s * (gap * .5f + .95f * c - .2f), rz * u * R, 0, -s * l, 0, .17f, 0xFF9A86B0, 0xFFF4EAFF); }
            for (int i = 0; i < 5; i++) { float u = i / 2f - 1; lick(m, rx * u * R * .9f, .2f + s * (gap * .5f + 1), rz * u * R * .9f, rx * u * .5f, s * .9f, rz * u * .5f, .26f, a, t, i + s); }
        }
        if (t > 4) { sparks(m, 0, .2f, 0, 2.2f, (t - 4) / 9, m.some(18, 8), 7, LILAC, VIOLET); shock(m, 0, -.9f, 0, 1.8f, (t - 4) / 9); }
        m.halo(0, .2f, 0, .4f, 1.6f, alpha(VIOLET, .6f * a * shut));
    }

    // ------------------------------------------------------------------ Soul Scorch: a clawed demon hand reaches out on a braided black thread and tears the soul up
    private void soulHand(MagicMesh m, float t, float dur, float len) {
        float a = 1 - smooth((t - dur + 4) / 4), q = ease(t / (dur * .65f)), x = 1.8f + (len - 2.3f) * q, grip = smooth((t - dur * .55f) / (dur * .2f));
        float open = back(t / 4), side = mix(2.7f, .6f, smooth((t - dur * .62f) / (dur * .25f))), far = 1 + Math.min(.6f, x / 30);
        m.sigil(SIGIL_ECLIPSE, 1.9f, 0, 0, 1, 0, 0, 1.3f * open, t * .09f, .12f, t / 4, smooth((t - 3) / 6), VIOLET, ORCHID);
        if (a < .03f) return;
        for (int k = -1; k <= 1; k += 2) {
            for (int i = 0; i < 20; i++) { float f = i / 19f, g = f * len * .7f - t * .8f + k, wide = .45f * sin(PI * f); X[i] = 1.2f + (x - 1.9f) * f; Y[i] = cos(g) * wide - .15f * (1 - f); Z[i] = k * (.3f + (side + .5f * sin(PI * f) - .3f) * f) + sin(g) * wide * .6f; W[i] = .24f; }
            flow(m, 20, a, t * .12f + k * .25f);
            PaintFigure.rest();
            for (int i = 0; i < 4; i++) { PaintFigure.bend(1 + i * 2, -.55f + .75f * grip, (i - 1.5f) * -.18f * (1 - grip), 0); PaintFigure.bend(2 + i * 2, -.1f + .95f * grip, 0, 0); }
            PaintFigure.bend(9, .4f * grip, -.4f + .6f * grip, 0); PaintFigure.bend(10, .5f * grip, -.4f * grip, 0);
            HAND.draw(m, x, .2f, k * side, .135f * far * (.6f + .4f * open), PI / 2 + k * .3f * grip, 0, -99, 99, .1f, alpha(WHITE, a));
            for (int i = 0, n = m.some(6, 3); i < n; i++) { float g = i * TAU / n + t * .2f + k, c = cos(g), d = sin(g); lick(m, x - .9f, c * .5f, k * side + d * .5f, -1.6f, c * .9f, d * .9f, .24f, a, t, i + k); }
        }
        sparks(m, x + 1, 0, 0, 1.6f, frac(t * .12f), m.some(10, 4), 9, LILAC, ORCHID);
    }
    /** The soul is torn up out of the body and burns, an eye watching over it. */
    private void soulPluck(MagicMesh m, float t, float dur, float p) {
        if (p < .5f) { flicker(m, t, dur); return; }
        float a = 1 - smooth((t - dur + 5) / 5), up = ease(t / (dur * .7f)), y = -.7f + 1.8f * up, s = .062f;
        scorch(m, 0, -1, 0, 1.9f, a, 1.2f);
        for (int i = 0; i < 9; i++) { float g = i * TAU / 9 + t * .05f; lick(m, cos(g) * 1.35f, -1, sin(g) * 1.35f, -cos(g) * .8f, 1.3f + .5f * rnd(i, 3), -sin(g) * .8f, .34f, a, t, i); }
        PaintFigure.rest(); PaintFigure.bend(1, -.45f, 0, .25f * sin(t * 1.3f)); PaintFigure.bend(2, -.3f, 0, 2.2f + .3f * sin(t * 1.7f)); PaintFigure.bend(3, -.3f, 0, -2.2f - .3f * sin(t * 1.5f + 1)); PaintFigure.bend(4, .25f * sin(t), 0, .12f); PaintFigure.bend(5, -.25f * sin(t), 0, -.12f);
        m.facing(0, y + 1, 0, E);
        SOUL.draw(m, 0, y, 0, s, (float) Math.atan2(E[0], E[2]), 0, -99, 99, .1f, alpha(WHITE, a * (1 - .3f * up)));
        for (int k = 0; k < 2; k++) {
            for (int i = 0; i < 16; i++) { float f = i / 15f, g = f * 9 + t * .6f + k * PI; X[i] = cos(g) * (.75f - .3f * f); Y[i] = -1 + (y + 1.5f) * f; Z[i] = sin(g) * (.75f - .3f * f); W[i] = .19f * (1 - .6f * f); }
            flow(m, 16, a, t * .1f + k);
        }
        m.facing(0, .5f, 0, E);
        float rx = E[3], rz = E[5], shut = ease(t / 8);
        for (int q = -1; q <= 1; q += 2) {                                             // two claws close on it from both sides
            float d = 2.6f - 1.3f * shut;
            PaintFigure.rest();
            for (int i = 0; i < 4; i++) { PaintFigure.bend(1 + i * 2, -.2f + .5f * shut, 0, 0); PaintFigure.bend(2 + i * 2, .7f * shut, 0, 0); }
            HAND.draw(m, rx * q * d, -.3f + .9f * shut, rz * q * d, .1f, (float) Math.atan2(-rx * q, -rz * q), -.9f, -99, 99, .1f, alpha(WHITE, a));
            for (int i = 0; i < 6; i++) { float f = i / 5f; X[i] = rx * q * (d + 1.2f * f); Y[i] = -.3f + .9f * shut - 1.2f * f * f; Z[i] = rz * q * (d + 1.2f * f); W[i] = .32f * (1 - .4f * f) * a; }
            flow(m, 6, a, t * .1f);
        }
        eye(m, 0, 2.3f, 0, .95f * back(t / 6), smooth((t - 3) / 5) * a, a);
        m.halo(0, y + 1, 0, .5f, 1.7f, alpha(LILAC, .4f * a));
    }

    // ------------------------------------------------------------------ Ignition Blast: a cracked black core with its fuse burning, then a sun of thorns
    private void core(MagicMesh m, float x, float y, float z, float r, float t, float a) {
        stone(m, x, y, z, r * .52f, t * .35f, t * .22f, INK, 0xFF3A2050); stone(m, x, y, z, r * .48f, t * .35f + .8f, t * .22f + .75f, INK, DUSK); stone(m, x, y, z, r * .43f, t * .35f + 1.6f, t * .22f - .7f, INK, 0xFF34184A);
        for (int i = 0; i < 12; i++) { float u = way(i, 12, 0), v = way(i, 12, 1), w = way(i, 12, 2), c = cos(t * .25f), d = sin(t * .25f); spike(m, x + (u * c - w * d) * r * .4f, y + v * r * .4f, z + (u * d + w * c) * r * .4f, (u * c - w * d) * r * 1.3f, v * r * 1.3f, (u * d + w * c) * r * 1.3f, r * .2f, a); }
        m.sign(CRACK, true, x - r, y, z, -1, 0, 0, r * 1.05f, t * .3f, alpha(ORCHID, a)); m.halo(x, y, z, r * .5f, r * 2.4f, alpha(VIOLET, a * (.6f + .3f * sin(t * 2.4f))));
    }
    private void fuse(MagicMesh m, float t, float dur, float len) {
        float a = 1 - smooth((t - dur + 2) / 2), x = 1.9f + (len - 1.9f) * clamp(t / (dur * .92f)), r = 1.15f * (.4f + .6f * back(t / 4)) * (1 + Math.min(.6f, x / 30));
        float f = 1 - smooth((t - 3) / 6);
        if (f > .03f) { m.wave(1.9f, 0, 0, 1, 0, 0, 2.2f, t / 9, VIOLET); for (int i = 0; i < 10; i++) { float g = i * TAU / 10; lick(m, 1.8f, cos(g) * 1.5f, sin(g) * 1.5f, .2f, -cos(g) * .9f, -sin(g) * .9f, .2f * f, f, t, i); } }
        if (a < .03f) return;
        for (int k = 0; k < 3; k++) {
            float u = .2f + .25f * k, at = 1.9f + (len - 1.9f) * u, age = t - dur * .92f * u - 1, q = span(age, 0, 1, 4, 8);
            if (q < .05f) continue;
            float y = k == 1 ? .9f : .2f, z = (k - 1) * 1.8f, R = 1.1f + .2f * k;
            for (int i = 0, n = m.some(10, 6); i < n; i++) { float g = i * TAU / n + k, c = cos(g), d = sin(g), L = R * (i % 2 == 0 ? 1.2f : .65f) * ease(age / 3); lick(m, at, y + c * L * .2f, z + d * L * .2f, 0, c * L, d * L, .24f, q, t, i); }
            m.wave(at, y, z, 1, 0, 0, R * 1.5f, clamp(age / 7), ORCHID); m.sprite(SPARK, true, at, y, z, R * .5f, age * .5f, alpha(LILAC, q));
        }
        core(m, x, 0, 0, r, t, a);
        float tail = Math.min(x - 1.2f, 7);
        for (int i = 0; i < 28; i++) { float g = i / 27f, w = i * .34f - t * .7f + .9f * sin(i * .8f - t), q = (.3f + 1.6f * sin(PI * Math.min(1, g * 1.2f))) * (.75f + .25f * sin(i * 1.9f)); X[i] = x - tail * g; Y[i] = cos(w) * q; Z[i] = sin(w) * q; W[i] = .2f * (1 - .5f * g); }
        flow(m, 28, a, t * .1f);
        int at = 8;                                                              // the spark that eats the fuse
        float sx = X[at], sy = Y[at], sz = Z[at];
        m.sprite(SPARK, true, sx, sy, sz, .75f, t * 1.3f, alpha(LILAC, a)); m.sprite(SPARK, true, sx, sy, sz, .45f, -t * 2, alpha(ROSE, a)); sparks(m, sx, sy, sz, 1.1f, frac(t * .3f), m.some(12, 5), (int) t, LILAC, ROSE);
        for (int i = 0; i < 5; i++) { float g = i * TAU / 5 + t * .4f; spike(m, x, cos(g) * r * .5f, sin(g) * r * .5f, -.5f, cos(g) * 1.2f, sin(g) * 1.2f, .22f, a); lick(m, x - .2f, cos(g + .6f) * r * .6f, sin(g + .6f) * r * .6f, -1.6f, cos(g + .6f), sin(g + .6f), .3f, a, t, i); }
    }
    private void detonate(MagicMesh m, float t, float dur, float p) {
        if (p < .6f) { flicker(m, t, dur); return; }
        float R = 2.5f * p, a = 1 - smooth((t - dur * .55f) / (dur * .45f)), e = ease((t - 2.5f) / 6);
        if (t < 3) {                                                              // the breath in
            float in = 1 - t / 3;
            core(m, 0, .2f, 0, .5f + .5f * (1 - in), t, 1);
            for (int i = 0; i < 14; i++) { float x = way(i, 14, 0), y = way(i, 14, 1), z = way(i, 14, 2), d = .8f + R * .6f * in; m.streak(SPARK, true, x * d, .2f + y * d, z * d, -x * .9f, -y * .9f, -z * .9f, .16f, alpha(VIOLET, 0), LILAC); }
            return;
        }
        scorch(m, 0, -1, 0, R, a, 0);
        shock(m, 0, -.9f, 0, R * 1.15f, (t - 3) / 9);
        m.halo(0, .2f, 0, .6f, R * 1.1f * e, alpha(VIOLET, .75f * (1 - smooth((t - 3) / 9))));
        for (int i = 0, n = m.some(18, 10); i < n; i++) {                          // the thorns of the sun
            float x = way(i, n, 0), y = way(i, n, 1), z = way(i, n, 2); if (y < -.45f) y = -y * .4f;
            float L = R * (i % 3 == 0 ? 1.05f : .72f) * e, d = R * .12f;
            spike(m, x * d, .2f + y * d, z * d, x * L, y * L, z * L, .3f * p * a, a);
            lick(m, x * d * 2, .2f + y * d * 2, z * d * 2, x * L * .8f, y * L * .8f + .5f, z * L * .8f, .3f * p, a, t, i);
        }
        for (int i = 0, n = m.some(9, 5); i < n; i++) { float g = i * 2.4f; FlowSoft.puff(m, cos(g) * R * .36f * e, -.3f + 1.1f * rnd(i, 4) + t * .04f, sin(g) * R * .36f * e, .5f * p * e + .1f, INK, DUSK, .85f * a, i, t); }
        core(m, 0, .2f, 0, 1.5f * p * e * (1 - smooth((t - 6) / 7)), t, 1 - smooth((t - 6) / 7));
        for (int i = 0; i < 8; i++) { float g = i * TAU / 8 + .4f, d = R * (.3f + .8f * e); stone(m, cos(g) * d, -.6f + 2.2f * sin(PI * clamp((t - 3) / 14)) * rnd(i, 8), sin(g) * d, .16f * a, t * .5f + i, t * .3f, INK, 0xFF4A3A58); }
        sparks(m, 0, .2f, 0, R * 1.4f, (t - 3) / 14, m.some(20, 8), 11, LILAC, VIOLET);
    }

    // ------------------------------------------------------------------ Pillar of Black Flame: the ground blackens, horns rise, then a column that holds up the sky
    private void pillar(MagicMesh m, float t, float dur, float r) {
        float a = 1 - smooth((t - dur + 6) / 6), warn = smooth(t / 14), up = ease((t - 18) / 4);
        scorch(m, 0, 0, 0, r * (.4f + .6f * warn), warn * a, t * .02f);
        ripple(m, 0, .08f, 0, 0, 1, 0, r * 1.05f, clamp(1 - frac(t / 9)), ORCHID);
        for (int i = 0; i < 4; i++) {                                              // four horns push up out of the dark
            float g = i * TAU / 4 + .78f, c = cos(g), s = sin(g), h = (1 * warn + 1.9f * up) * a;
            horn(m, c * r * .95f, -.1f, s * r * .95f, c * .55f, h, s * .55f, -c * (.5f + .8f * up), .5f * up, -s * (.5f + .8f * up), .36f * warn, t);
        }
        if (t < 19) {
            for (int i = 0, n = m.some(12, 6); i < n; i++) { float g = i * TAU / n + t * .09f, d = r * (1.1f - .85f * warn * rnd(i, 2)); lick(m, cos(g) * d, 0, sin(g) * d, -cos(g) * .5f, .5f + 2.2f * warn * warn, -sin(g) * .5f, .28f, warn, t, i); }
            return;
        }
        float H = 10.5f * up, R = r * .6f;
        for (int i = 0; i <= 8; i++) { float f = i / 8f; m.ring(H * f, R * (1.15f - .35f * sin(PI * Math.min(1, f * 1.2f)) + .5f * f * f * f) * a, alpha(VIOLET, a)); }
        m.turned(FLAME, false, 0, 0, 0, 0, 1, 0, 16, 4, 3, -t * .12f, 0, .35f, EVEN);
        for (int i = 0; i <= 8; i++) { float f = i / 8f; m.ring(H * f, R * (.85f - .25f * sin(PI * Math.min(1, f * 1.2f)) + .35f * f * f * f) * a, alpha(INK, a)); }
        m.turned(FLAME, false, 0, 0, 0, 0, 1, 0, 14, 3, 2.4f, -t * .17f, .2f, .35f, EVEN);
        for (int k = 0; k < 4; k++) {
            for (int i = 0; i < 16; i++) { float f = i / 15f, g = k * TAU / 4 + f * 5.5f - t * .5f, q = R * (.95f + .3f * f * f); X[i] = cos(g) * q; Y[i] = H * f; Z[i] = sin(g) * q; W[i] = (.34f - .12f * f) * a; }
            flow(m, 16, a, t * .14f + k * .25f);
        }
        for (int i = 0; i < 9; i++) {                                              // the crown where it meets the sky: fire spread flat under it
            float g = i * TAU / 9 + t * .03f, c = cos(g), s = sin(g);
            for (int q = 0; q < 6; q++) { float f = q / 5f; X[q] = c * (R * .6f + 3.4f * f * up); Y[q] = H - 1.2f + 1.3f * (float) Math.sqrt(f) + .2f * sin(t * .4f + i + f * 4); Z[q] = s * (R * .6f + 3.4f * f * up); W[q] = .55f * (1 - f) * a + .03f; }
            flow(m, 6, a, t * .09f + i * .11f);
        }
        ringFire(m, 0, 0, 0, R * 1.2f, m.some(12, 6), 2.1f * up, .42f, t * .08f, .5f, .5f, a, t, 3);
        shock(m, 0, .1f, 0, r * 1.5f, (t - 18) / 8);
        for (int i = 0; i < 6; i++) { float g = i * TAU / 6 + t * .12f, h = frac(t * .06f + rnd(i, 7)); stone(m, cos(g) * R * 1.7f, h * H * .7f, sin(g) * R * 1.7f, .17f * a, t * .4f + i, i, INK, 0xFF4A3A58); }
    }

    // ------------------------------------------------------------------ Hellfire Wave: a curling breaker of black fire with skulls riding its crest
    private void wave(MagicMesh m, float t, float dur, float len) {
        float a = 1 - smooth((t - dur + 7) / 7), x = .9f + (len - .9f) * ease(t / 14), rise = back(t / 5) * (.45f + .55f * a), H = 3.2f * rise, wide = 1.6f + 2.2f * smooth(t / 9), floor = -.9f;
        if (a < .03f) return;
        int n = m.some(12, 8);
        for (int row = 0; row < 6; row++) for (int i = 0; i <= n; i++) {          // the body of the breaker: foot, back, crest, lip curling over
            float u = 2f * i / n - 1, sag = 1 - .35f * u * u * u * u, f = row / 5f, ripple = .18f * sin(i * 1.9f + t * .9f);
            float px = row == 0 ? -1.3f : row == 1 ? -.55f : row == 2 ? -.05f : row == 3 ? .55f : row == 4 ? 1.1f : 1.15f, py = row == 0 ? 0 : row == 1 ? .42f : row == 2 ? .82f : row == 3 ? 1 : row == 4 ? .86f : .55f;
            int c = row == 0 ? INK : row == 1 ? INK : row == 2 ? DUSK : row == 3 ? INK : row == 4 ? DEEP : ORCHID;
            m.node(x + px - .9f * u * u + ripple * f, floor + py * H * sag + ripple * f * f, u * wide, f, i * .4f, alpha(c, a));
        }
        m.net(MOON, false, n + 1);
        for (int i = 0, k = m.some(15, 9); i < k; i++) {                            // its mane of flame
            float u = 2f * i / (k - 1) - 1, sag = 1 - .35f * u * u * u * u, bx = x - .9f * u * u;
            lick(m, bx + .5f, floor + H * sag, u * wide, -1.3f, 1.1f + .7f * rnd(i, 1), u * .8f, .48f * rise, a, t, i);
            lick(m, bx + 1.1f, floor + H * .7f * sag, u * wide, .55f, -.65f, u * .1f, .24f * rise, a, t, i + 40);
            lick(m, bx - .7f, floor, u * wide, -1, .8f + .9f * rnd(i, 2), 0, .34f, a, t, i + 80);
        }
        for (int i = 0, k = m.some(9, 6); i < k; i++) {                             // tongues climbing its back
            float u = 2f * i / (k - 1) - 1, sag = 1 - .35f * u * u * u * u, f = frac(t * .09f + rnd(i, 9)), bx = x - .9f * u * u;
            for (int j = 0; j < 7; j++) { float g = j / 6f, v = g * (.35f + .65f * f); X[j] = bx - 1.45f + 1.8f * v; Y[j] = floor + H * sag * sin(v * 1.9f) + .06f; Z[j] = u * wide + .22f * sin(g * 6 + i - t * .7f); W[j] = .17f * sin(PI * (g * .85f + .1f)) * rise; }
            flow(m, 7, a, t * .14f + i * .2f);
        }
        for (int s = -1; s <= 1; s += 2) {
            horn(m, x - .9f, floor + H * .55f, s * wide, .2f, 1.5f * rise, s * 1.1f, .8f, .5f, -s * .2f, .42f * a, t);
            PaintFigure.rest(); PaintFigure.bend(1, .45f + .25f * sin(t * 1.4f + s), 0, 0);
            IMP.draw(m, x + .4f, floor + H * .98f + .12f * sin(t + s), s * wide * .45f, .14f * rise, PI / 2, -.1f, -99, 99, .1f, alpha(WHITE, a));
        }
        float left = x - 1.3f;                                                      // the burning wake it leaves
        for (int i = 0, k = m.some(16, 8); i < k; i++) {
            float bx = 1.2f + left * rnd(i, 5), bz = (rnd(i, 6) - .5f) * 2 * wide; if (bx > left) continue;
            lick(m, bx, floor, bz, -.2f, .5f + .7f * rnd(i, 7), bz * .1f, .22f, a, t, i);
            if (i % 2 == 0) m.sign(CRACK, true, bx, floor + .04f, bz, 0, 1, 0, .9f, i, alpha(VIOLET, a));
        }
        sparks(m, x + 1, floor + H * .7f, 0, 3, frac(t * .09f), m.some(14, 6), 13, LILAC, VIOLET);
    }

    // ------------------------------------------------------------------ Flame Step: the caster burns forward as horned shades, and leaves burning hoofprints
    private void step(MagicMesh m, float t, float dur, float len) {
        float a = 1 - smooth((t - dur + 5) / 5), lead = ease(t / 6) * (len - 1.5f);
        for (int k = 0; k < 4; k++) {
            float x = 1.6f + (len - 3.6f) * k / 3f, born = k * 1.3f, q = span(t, born, born + 1.5f, born + 5, born + 10);
            if (q < .05f) continue;
            PaintFigure.rest(); PaintFigure.bend(2, .9f, 0, .25f); PaintFigure.bend(3, -.9f, 0, -.25f); PaintFigure.bend(4, .7f, 0, 0); PaintFigure.bend(5, -.7f, 0, 0); PaintFigure.bend(1, -.35f, 0, 0);
            SOUL.draw(m, x, -1, 0, .062f, PI / 2, 0, -99, 99, .1f, alpha(0xFF1C0C28, q));
            for (int s = -1; s <= 1; s += 2) { horn(m, x + .42f, .85f, s * .2f, .1f, .45f, s * .4f, -.55f, .15f, 0, .1f, t); lick(m, x, .35f, s * .45f, -1.7f, .5f, s * .5f, .3f, q, t, k + s); }
            lick(m, x + .2f, .9f, 0, -1.6f, .9f, 0, .34f, q, t, k + 9); lick(m, x, -.2f, 0, -2, .2f, 0, .4f, q, t, k + 19);
            eye(m, x + .1f, 1.55f, 0, .34f, q, q);
        }
        for (int k = 0; k < 3; k++) {                                              // the road of fire behind the leading shade
            for (int i = 0; i < 16; i++) { float f = i / 15f, xx = .5f + Math.max(.2f, lead - .5f) * f; X[i] = xx; Y[i] = -.75f + k * .55f + .3f * sin(xx * 1.4f + k * 2 - t * .8f); Z[i] = (k - 1) * 1.05f * sin(PI * f) + .2f * sin(xx + k); W[i] = (.14f + .24f * f) * a; }
            flow(m, 16, a * (1 - smooth((t - 9) / 6)), t * .15f + k * .3f);
        }
        float f = 1 - smooth((t - 4) / 6);
        if (f > .03f) { ringFire(m, .9f, -1, 0, 1.3f, m.some(10, 6), 1.5f, .3f, 0, .3f, .8f, f, t, 5); m.wave(.9f, -.9f, 0, 0, 1, 0, 2.4f, t / 9, ORCHID); }
        sparks(m, lead, 0, 0, 2.3f, (t - 5) / 10, m.some(14, 6), 3, LILAC, VIOLET);
    }
    private void hoof(MagicMesh m, float x, float z, float s, float a) {      // a cloven print: two black toes rimmed with violet
        for (int q = -1; q <= 1; q += 2) for (int o = 0; o < 2; o++) {
            for (int i = 0; i <= 6; i++) { float f = i / 6f, w = (float) Math.sqrt(Math.max(0, sin(PI * (.08f + .84f * f)))) * (1 - .55f * f) * s * (o == 0 ? .34f : .22f);
                float cx = x + (f - .45f) * s, cz = z + q * s * (.3f - .12f * f * f);
                m.node(cx, .06f + o * .02f, cz - w, .4f, .4f, alpha(o == 0 ? ORCHID : INK, a)); m.node(cx, .06f + o * .02f, cz + w, .4f, .4f, alpha(o == 0 ? ORCHID : INK, a)); }
            m.net(MOON, false, 2);
        }
    }
    private void hoofFire(MagicMesh m, float t, float dur, float r) {
        float a = span(t, 0, 3, dur - 10, dur);
        scorch(m, 0, 0, 0, r, a, .8f);
        hoof(m, -.6f, -.45f, 1.25f, a); hoof(m, .7f, .5f, 1.25f, a);
        ringFire(m, 0, 0, 0, r * .9f, m.some(10, 6), 1.5f * a + .2f, .27f, .4f, .25f, .2f, a, t, 2);
        for (int i = 0; i < 3; i++) { float g = i * 2.1f + .5f; lick(m, cos(g) * r * .3f, 0, sin(g) * r * .3f, 0, 1.7f * a, 0, .3f, a, t, i + 7); }
    }

    // ------------------------------------------------------------------ Flame Body: the body turns to flame, crowned with horns; everything near burns
    private void kindle(MagicMesh m, float t, float dur) {
        float a = 1 - smooth((t - dur + 8) / 8), up = ease(t / 8);
        shock(m, 0, -.92f, 0, 3.2f, t / 11);
        for (int i = 0; i < 16; i++) { float g = i * TAU / 16, q = 1.7f + .8f * up; lick(m, cos(g) * q, -1, sin(g) * q, cos(g) * .5f, (1.3f + 1f * rnd(i, 2)) * up, sin(g) * .5f, .3f, a * near(m, cos(g) * q, sin(g) * q), t, i); }
        flameWings(m, t, back((t - 3) / 9), a * smooth((t - 2) / 3));
        float fall = 1 - ease(t / 9);
        for (int s = -1; s <= 1; s += 2) horn(m, 0, 2.1f + 2.5f * fall, s * .2f, 0, .35f, s * .75f, 0, .65f, -s * .1f, .17f * a, t);      // the crown comes down on the head
        scorch(m, 0, -1, 0, 2.6f, a, .3f);
    }
    /** Two great wings of black flame off the shoulders, spread across your sight; not drawn for the one who wears them. */
    private void flameWings(MagicMesh m, float t, float open, float a) {
        float ex = m.eye(0), ez = m.eye(2), far = FlowParts.len(ex, 0, ez);
        if (far < 1.6f || a < .03f) return;
        float rx = ez / far, rz = -ex / far, bx = -ex / far * .35f, bz = -ez / far * .35f, beat = .18f * sin(t * .22f);
        for (int q = -1; q <= 1; q += 2) {
            for (int i = 0; i < 8; i++) { float f = i / 7f, u = q * (.25f + 2.7f * f * open); X[i] = rx * u + bx; Y[i] = 1.3f + (1.35f + beat) * sin(f * 2.1f) * open; Z[i] = rz * u + bz; W[i] = (.2f * (1 - f) + .05f) * a; }
            flow(m, 8, a, t * .1f + q);
            for (int k = 1; k < 8; k++) {
                float f = k / 7f, u = q * (.25f + 2.7f * f * open), y = 1.3f + (1.35f + beat) * sin(f * 2.1f) * open, out = q * (.15f + .9f * f), L = (1.05f + .7f * sin(f * PI)) * open * (k % 2 == 0 ? .8f : 1);
                lick(m, rx * u + bx, y, rz * u + bz, rx * out * L * .7f, -L, rz * out * L * .7f, .27f, a, t, k + q * 9);
            }
            horn(m, rx * q * (.25f + 2.7f * open) + bx, 1.3f + (1.35f + beat) * .86f * open, rz * q * (.25f + 2.7f * open) + bz, rx * q * .5f, .55f, rz * q * .5f, 0, -.1f, 0, .09f * a, t);
        }
    }

    private void body(MagicMesh m, float t, float dur, float r) {
        float a = span(t, 0, 6, dur - 12, dur);
        for (int i = 0, n = m.some(10, 6); i < n; i++) {                            // fire that runs up the body
            float g = i * 2.39996f, f = frac(t * .055f + rnd(i, 4)), y = .05f + 1.25f * f, q = .48f;
            lick(m, cos(g) * q, y, sin(g) * q, cos(g) * .22f, .55f * (1 - f) + .25f, sin(g) * .22f, .15f * (1 - .5f * f), a * smooth(f * 5) * (1 - smooth((f - .6f) / .4f)), t, i);
        }
        flameWings(m, t, 1, a);
        for (int s = -1; s <= 1; s += 2) horn(m, 0, 2.08f, s * .2f, 0, .3f, s * .62f, 0, .55f, -s * .1f, .14f * a, t);      // the crown of horns
        for (int s = -1; s <= 1; s += 2) horn(m, s * .18f, 2.08f, 0, s * .4f, .25f, 0, 0, .35f, 0, .09f * a, t);
        for (int i = 0; i < 7; i++) { float g = i * TAU / 7 - t * .14f; lick(m, cos(g) * .42f, 2.12f, sin(g) * .42f, cos(g) * .12f, .42f, sin(g) * .12f, .1f, a, t, i); }
        float beat = frac(t / 10);
        ripple(m, 0, .06f, 0, 0, 1, 0, r, beat, ORCHID);
        m.sign(CRACK, true, 0, .03f, 0, 0, 1, 0, r, t * .01f, alpha(VIOLET, .55f * a));
        ringFire(m, 0, 0, 0, r * .96f, m.some(22, 12), .95f, .25f, t * .05f, .55f, .1f, a, t, 6);
        for (int i = 0; i < 6; i++) { float g = i * TAU / 6 + t * .07f, f = frac(t * .04f + rnd(i, 9)); stone(m, cos(g) * r * .75f, f * 2.2f, sin(g) * r * .75f, .08f * (1 - f) * a, t * .5f + i, i, INK, DEEP); }
    }

    // ------------------------------------------------------------------ Black Flame Twister: a funnel with a fanged mouth that eats the air
    private void twister(MagicMesh m, float t, float dur, float r) {
        float a = span(t, 0, 10, dur - 12, dur), up = ease(t / 14), H = 8.5f * up;
        scorch(m, 0, 0, 0, r * .75f, a, t * .05f);
        for (int k = 0; k < 6; k++) {                                              // the ground dragged in
            for (int i = 0; i < 9; i++) { float f = i / 8f, g = k * TAU / 6 - t * .16f + f * 2.6f, q = r * (1 - .78f * f); X[i] = cos(g) * q; Y[i] = .12f + .35f * f * f; Z[i] = sin(g) * q; W[i] = (.06f + .26f * sin(PI * f)) * a; }
            flow(m, 9, a, t * .14f + k * .17f);
        }
        for (int i = 0; i <= 7; i++) { float f = i / 7f; m.ring(H * f, (.75f + 2.9f * f * f) * a, alpha(INK, .95f * a)); }
        m.turned(FLAME, false, .25f * sin(t * .1f), 0, .25f * cos(t * .13f), 0, 1, 0, 16, 3, 2.2f, -t * .09f, t * .07f, .7f, EVEN);
        for (int k = 0; k < 6; k++) {                                              // bands of fire that wind up it
            for (int i = 0; i < 18; i++) { float f = i / 17f, g = k * TAU / 6 + f * 6.8f - t * .42f, q = .95f + 3.4f * f * f + .2f * sin(f * 9 - t * .4f + k); X[i] = cos(g) * q; Y[i] = H * f; Z[i] = sin(g) * q; W[i] = (.18f + .34f * f) * a; }
            flow(m, 18, a, t * .13f + k * .2f);
        }
        float bite = .85f + .15f * sin(t * .5f);
        hoop(m, 0, H, 0, 0, 1, 0, 4.4f * up * a, .32f, .22f, t * .1f, 18, HORN, HORNLIT, a);      // the mouth at the top
        for (int i = 0, n = m.some(14, 8); i < n; i++) {
            float g = i * TAU / n + t * .1f, c = cos(g), s = sin(g), q = 4.4f * up, l = (i % 2 == 0 ? 1.8f : 1.1f) * bite;
            thorn(m, c * q, H, s * q, -c * l * .8f, l * .7f, -s * l * .8f, .22f * a, 0xFF9A86B0, 0xFFF4EAFF);
            lick(m, c * (q + .15f), H, s * (q + .15f), c * 1.1f - s * .9f, .9f, s * 1.1f + c * .9f, .4f, a, t, i);
        }
        m.facing(0, H * .68f, 0, E);
        float ex = E[3], ez = E[5], fx = E[0], fz = E[2], d = 2.6f * a;
        for (int s = -1; s <= 1; s += 2) eye(m, ex * s * 1.05f + fx * d, H * .68f, ez * s * 1.05f + fz * d, .9f * up, smooth((t - 16 - s * 2) / 6) * a, a);
        ringFire(m, 0, 0, 0, 1.2f, m.some(10, 5), 1.6f * up, .36f, -t * .3f, 1, .3f, a, t, 8);
        for (int i = 0, n = m.some(12, 6); i < n; i++) { float f = frac(t * .024f + rnd(i, 3)), g = i * 2.4f - t * (.3f + .1f * rnd(i, 4)), q = mix(r, 1, smooth(f * 1.6f)) * (f < .6f ? 1 : 1 + (f - .6f) * 1.8f); stone(m, cos(g) * q, .2f + H * f * f, sin(g) * q, .2f * a * sin(PI * f) + .03f, t * .4f + i, t * .3f, INK, 0xFF4A3A58); }
        ripple(m, 0, .1f, 0, 0, 1, 0, r, 1 - frac(t / 10), ORCHID);
    }

    // ------------------------------------------------------------------ Veil of Black Flame: a ring wall of fire with eyes opening in it
    private void veil(MagicMesh m, float t, float dur, float r) {
        float a = span(t, 0, 6, dur - 12, dur), up = back(t / 9);
        m.sign(CRACK, true, 0, .03f, 0, 0, 1, 0, r * 1.15f, t * .008f, alpha(VIOLET, .5f * a));
        for (int o = 0; o < 2; o++) {
            for (int i = 0; i <= 3; i++) { float f = i / 3f; m.ring(f * 1.35f * up, r * (1 - .06f * f) + o * .06f, alpha(o == 0 ? VIOLET : INK, a * (i == 3 ? .15f : o == 0 ? .8f : 1))); }
            m.turned(FLAME, false, 0, 0, 0, 0, 1, 0, 24, 8, 1.2f, -t * (.06f + .03f * o), o * .1f, .1f, EVEN);
        }
        for (int i = 0, n = m.some(30, 18); i < n; i++) {                            // the picket of pointed flames
            float g = i * TAU / n + t * .012f, c = cos(g), s = sin(g), k = near(m, c * r, s * r), h = (i % 2 == 0 ? 2.1f : 1.4f) * up * (.88f + .12f * sin(t * .5f + i * 2.1f)) * (.4f + .6f * k);
            lick(m, c * r, .1f, s * r, -s * .22f, h, c * .22f, .36f, a * k, t, i);
        }
        for (int i = 0; i < 6; i++) { float g = i * TAU / 6 + .26f; if (near(m, cos(g) * r, sin(g) * r) < .6f) continue; horn(m, cos(g) * r, 0, sin(g) * r, cos(g) * .5f, 1.9f * up, sin(g) * .5f, -cos(g) * .9f, .5f, -sin(g) * .9f, .26f * a, t); }
        for (int i = 0; i < 4; i++) {
            float g = i * TAU / 4 + .1f + t * .012f, open = smooth((t - 8 - i * 3) / 5) * (1 - span(frac(t / 47 + i * .27f), .9f, .93f, .93f, .96f)) * a;
            eye(m, cos(g) * (r + .12f), 1.15f, sin(g) * (r + .12f), .58f, open, a * smooth((near(m, cos(g) * r, sin(g) * r) - .5f) * 2.5f));
        }
        ripple(m, 0, .08f, 0, 0, 1, 0, r * 1.25f, frac(t / 12), INK);
    }

    // ------------------------------------------------------------------ Demon Fire Apocalypse: the abyss opens as a great eye in the sky; its fire falls in pillars
    private void abyss(MagicMesh m, float t, float dur, float r) {
        float a = span(t, 0, 8, dur - 12, dur), y = 10;
        scorch(m, 0, 0, 0, r * .75f * smooth(t / 14), .8f * a, .2f);
        ripple(m, 0, .1f, 0, 0, 1, 0, r, smooth(t / 16) * .999f, ORCHID);
        ringFire(m, 0, 0, 0, r, m.some(30, 16), 1.5f, .42f, t * .03f, .7f, 0, a, t, 4);
        float R = 5.2f * smooth(t / 12) * a;
        m.sign(SOFT, false, 0, y + .5f, 0, 0, 1, 0, R * 1.6f, 0, alpha(INK, .9f * a));                  // the wound in the sky
        m.sigil(SIGIL_VOID, 0, y + .3f, 0, 0, 1, 0, R * 1.15f, t * .05f, .1f, t / 14, 0, VIOLET, ORCHID);
        for (int i = 0, n = m.some(24, 14); i < n; i++) {
            float g = i * TAU / n + t * .04f, c = cos(g), s = sin(g);
            lick(m, c * R, y, s * R, c * 1.6f - s * 1.4f, -.3f + .6f * rnd(i, 1), s * 1.6f + c * 1.4f, .75f, a, t, i);
        }
        for (int i = 0; i < 8; i++) { float g = i * TAU / 8 + .4f, c = cos(g), s = sin(g); horn(m, c * R, y, s * R, c * 1.3f, -1.2f, s * 1.3f, -c * 1.3f, -1.9f, -s * 1.3f, .55f * a, t); }
        eye(m, 0, y - .7f, 0, 4 * smooth(t / 10) * a, smooth((t - 8) / 10) * a, a);
        for (int i = 0, n = m.some(16, 8); i < n; i++) {                            // black fire dripping
            float g = i * 2.4f, q = r * .9f * (float) Math.sqrt(rnd(i, 2)), f = frac(t * .05f + rnd(i, 3));
            lick(m, cos(g) * q, y * (1 - f), sin(g) * q, 0, 2.2f, 0, .2f, a * smooth((t - 14) / 5) * sin(PI * f), t, i);
        }
    }
    /** One pillar of the apocalypse: a skull of black fire plunges and bursts into a column. */
    private void fall(MagicMesh m, float t, float dur, float p) {
        if (p < .6f) { flicker(m, t, dur); return; }
        float a = 1 - smooth((t - dur * .6f) / (dur * .4f)), R = 2.5f * p;
        if (t < 3.5f) {
            float y = 11 * (1 - t / 3.5f);
            PaintFigure.rest(); PaintFigure.bend(1, .5f, 0, 0); m.facing(0, y, 0, E);
            SKULL.draw(m, 0, y - .6f, 0, .09f * p, (float) Math.atan2(E[0], E[2]), .5f, -99, 99, .1f, WHITE);
            for (int i = 0, n = m.some(9, 5); i < n; i++) { float g = i * TAU / n; lick(m, cos(g) * .5f, y + .4f, sin(g) * .5f, cos(g) * .5f, 3.6f, sin(g) * .5f, .45f, 1, t, i); }
            ripple(m, 0, -.9f, 0, 0, 1, 0, R, 1 - t / 3.6f, ORCHID);
            return;
        }
        float e = t - 3.5f, up = ease(e / 3), H = 8 * up;
        scorch(m, 0, -1, 0, R, a, rnd((int) p, 3));
        shock(m, 0, -.9f, 0, R * 1.2f, e / 8);
        for (int i = 0; i < 7; i++) {                                              // tongues that stand straight up, one inside the other
            float g = i * TAU / 7, d = i == 0 ? 0 : .75f * p, h = H * (i == 0 ? 1.15f : .5f + .35f * rnd(i, 3)) * (.9f + .1f * sin(t * .9f + i));
            lick(m, cos(g) * d, -1, sin(g) * d, cos(g) * .35f, h, sin(g) * .35f, (i == 0 ? 1.25f : .65f) * p, a, t, i);
        }
        PaintFigure.rest(); PaintFigure.bend(1, .65f + .15f * sin(t), 0, 0); m.facing(0, 0, 0, E);
        SKULL.draw(m, E[0] * .9f, -.55f, E[2] * .9f, .1f * p * (.8f + .2f * a), (float) Math.atan2(E[0], E[2]), -.25f, -99, 99, .1f, alpha(WHITE, a));
        for (int i = 0, n = m.some(9, 6); i < n; i++) { float g = i * TAU / n, c = cos(g), s = sin(g), d = R * (.4f + .45f * up); lick(m, c * d, -1, s * d, c * .9f, 1.6f + rnd(i, 4), s * .9f, .5f, a, t, i); }
        for (int i = 0; i < 4; i++) { float g = i * TAU / 4 + .8f; spike(m, cos(g) * .9f, -1, sin(g) * .9f, cos(g) * 1.3f, 1.7f * up, sin(g) * 1.3f, .3f * a, a); }
        m.halo(0, 0, 0, .7f, R, alpha(VIOLET, .8f * (1 - smooth(e / 6))));
        sparks(m, 0, -.3f, 0, R * 1.5f, e / 12, m.some(10, 5), 17, LILAC, VIOLET);
    }

    // ------------------------------------------------------------------ Cinder Rebirth: a ring of black fire blows outward and devil wings unfold from the ash
    private void ashRing(MagicMesh m, float t, float dur, float r) {
        float a = 1 - smooth((t - dur * .55f) / (dur * .45f)), R = .8f + (r - .8f) * ease(t / 11);
        scorch(m, 0, 0, 0, r * .8f * ease(t / 8), a, 2);
        for (int i = 0, n = m.some(34, 18); i < n; i++) {
            float g = i * TAU / n, c = cos(g), s = sin(g), h = (1.2f + 1.3f * rnd(i, 2)) * smooth(t / 3);
            lick(m, c * R, 0, s * R, c * 1.1f, h, s * 1.1f, .5f, a * near(m, c * R, s * R), t, i);
            if (i % 3 == 0) spike(m, c * (R + .2f), 0, s * (R + .2f), c * 1.3f, .8f, s * 1.3f, .2f * a, a);
        }
        shock(m, 0, .1f, 0, r * 1.1f, t / 13);
        for (int i = 0, n = m.some(24, 10); i < n; i++) {                            // ash that drifts
            float g = i * 2.4f, q = R * (.35f + .65f * rnd(i, 5)), y = .2f + 3.4f * frac(t * .022f + rnd(i, 6));
            m.sprite(SPARK, i % 3 != 0, cos(g + t * .05f) * q, y, sin(g + t * .05f) * q, .13f * a, t * .3f + i, alpha(i % 3 == 0 ? 0xFF9A90A8 : ORCHID, a));
        }
    }
    private void rebirth(MagicMesh m, float t, float dur) {
        float a = 1 - smooth((t - dur + 8) / 8), rise = ease(t / 14), bx = 2.6f, y = -.6f + 2.2f * rise, wing = smooth((t - 4) / 8), beat = .3f * sin((t - 14) * .42f) * wing;
        shock(m, 0, -.9f, 0, 3.6f, t / 10);
        scorch(m, 0, -1, 0, 2.8f, a, .2f);
        for (int i = 0, n = m.some(12, 7); i < n; i++) { float g = i * 2.4f, d = 1.2f + 2.4f * ease(t / 9); stone(m, cos(g) * d, -.9f + 1.1f * sin(PI * clamp(t / 12)) * rnd(i, 2), sin(g) * d, .14f * near(m, cos(g) * d, sin(g) * d) * (1 - smooth((t - 9) / 6)), t * .2f + i, i, INK, DUSK); }
        for (int k = 0; k < 3; k++) {                                                // the tail: three ropes from the ash up into the body
            for (int i = 0; i < 16; i++) { float f = i / 15f, g = k * TAU / 3 + f * 5 - t * .3f, q = 1.25f * (1 - f) * f * 2 + .12f; X[i] = bx * f + cos(g) * q; Y[i] = -1 + (y + .6f) * f; Z[i] = sin(g) * q * 1.4f; W[i] = (.06f + .26f * f) * rise; }
            flow(m, 16, a, t * .1f + k * .3f);
        }
        float s = .5f + .5f * back(t / 9);
        lick(m, bx, y - .9f * s, 0, 0, 2.4f * s, 0, .8f * s, a, t, 1);             // breast
        for (int q = -1; q <= 1; q += 2) {                                          // wings raised high, feathers of fire hanging from them
            for (int i = 0; i < 9; i++) { float f = i / 8f; X[i] = bx - .6f * f; Y[i] = y + .2f + (1.7f * sin(f * 2.2f) + beat * 2.4f * f) * wing; Z[i] = q * (.3f + 3.9f * f * wing); W[i] = (.34f * (1 - f) + .07f) * s; }
            flow(m, 9, a, t * .12f + q);
            for (int k = 1; k <= 8; k++) {
                float f = k / 8f, yy = y + .2f + (1.7f * sin(f * 2.2f) + beat * 2.4f * f) * wing, z = q * (.3f + 3.9f * f * wing), L = (1.2f + 1.1f * sin(f * 2.6f)) * wing * (k % 2 == 0 ? .75f : 1);
                lick(m, bx - .6f * f, yy, z, -.2f, -L, q * L * (.1f + .9f * f), .34f, a, t, k + q * 9);
            }
            lick(m, bx - .6f, y + .2f + (1.4f + beat * 2.4f) * wing, q * (.3f + 3.9f * wing), -.3f, 1.3f * wing, q * .9f, .2f, a, t, q);
        }
        float hy = y + 1.7f * s;                                                     // head: hooked beak, crest of horns, two eyes
        for (int i = 0; i < 6; i++) { float f = i / 5f; X[i] = bx + .5f * f * f; Y[i] = y + .9f * s + (hy - y - .9f * s) * f; Z[i] = 0; W[i] = (.36f - .1f * f) * s; }
        flow(m, 6, a, t * .1f);
        lick(m, bx + .3f, hy, 0, 1.3f * s, -.35f * s, 0, .36f * s, a, t, 3);
        for (int i = -1; i <= 1; i++) lick(m, bx + .3f, hy + .1f, i * .12f, -1.1f, (1.2f - .3f * Math.abs(i)) * s, i * .9f * s, .2f * s, a, t, i + 7);
        for (int q = -1; q <= 1; q += 2) { horn(m, bx + .3f, hy + .15f, q * .2f, -.1f, .5f * s, q * .6f * s, -.6f, .3f, q * .1f, .15f * a * s, t); m.sprite(SPARK, true, bx + .1f, hy + .05f, q * .3f, .42f * s, 0, alpha(ROSE, a * smooth((t - 6) / 4))); }
        m.halo(bx + .4f, y + .6f, 0, .6f, 2.6f * s, alpha(VIOLET, .4f * a));
        for (int i = 0, n = m.some(20, 8); i < n; i++) { float f = frac(t * .03f + rnd(i, 4)), g = i * 2.4f, q = .5f + 2.2f * rnd(i, 5); m.sprite(SPARK, true, cos(g) * q, -1 + 4.5f * f, sin(g) * q, .24f * sin(PI * f) * a, t * .2f + i, LILAC); }
    }

    // ------------------------------------------------------------------ Cinder Lash: a devil's barbed tail of black fire cracks across the cone
    private void tailLash(MagicMesh m, float t, float dur, float len) {
        float a = 1 - smooth((t - dur + 5) / 5);
        if (a < .03f) return;
        for (int i = 0; i < 20; i++) {
            float f = i / 19f, lag = t - f * 4.2f, g = -1.25f + 2.3f * smooth((lag - .5f) / 7) + .22f * sin(f * 7 - t * .9f) * (1 - smooth((t - 9) / 5)), q = .8f + (len - .8f) * f * (.55f + .45f * smooth(t / 5));
            X[i] = cos(g) * q; Z[i] = sin(g) * q; Y[i] = -.45f * (1 - f) + .65f * sin(PI * f) - .2f * f; W[i] = (.3f * (1 - .5f * f) + .05f) * a;
        }
        float tx = X[19], ty = Y[19], tz = Z[19], dx = tx - X[17], dy = ty - Y[17], dz = tz - Z[17], l = Math.max(.01f, FlowParts.len(dx, dy, dz)); dx /= l; dy /= l; dz /= l;
        for (int i = 3; i < 18; i += 2) { float ux = X[i + 1] - X[i - 1], uz = Z[i + 1] - Z[i - 1], k = Math.max(.01f, FlowParts.len(ux, 0, uz)); spike(m, X[i], Y[i] + .1f, Z[i], (uz / k) * .35f, .6f - .012f * i, -(ux / k) * .35f, .16f * a, a); }
        flow(m, 20, a, t * .14f);
        for (int i = 2; i < 20; i += 2) lick(m, X[i], Y[i], Z[i], -X[i] * .06f + sin(i + t) * .2f, .5f, -Z[i] * .06f - .35f, .2f * a, a, t, i);
        // the spade at the tip, flat so it reads from behind and above
        float sx = -dz, sz = dx;
        for (int o = 0; o < 2; o++) {
            float s = o == 0 ? 1.75f : 1.45f;
            for (int i = 0; i <= 6; i++) { float f = i / 6f, w = (i == 0 ? .12f : i == 1 ? .62f : i == 2 ? .72f : i == 3 ? .52f : i == 4 ? .3f : i == 5 ? .14f : 0) * s, d = f * 1.7f * s - .25f * s - (i == 1 ? .28f : 0);
                for (int k = -1; k <= 1; k++) m.node(tx + dx * (i == 1 && k != 0 ? d : f * 1.7f * s - .2f * s) + sx * w * k, ty + (k == 0 ? .16f - .03f * o : .02f * o) + dy * f, tz + dz * (i == 1 && k != 0 ? d : f * 1.7f * s - .2f * s) + sz * w * k, .4f, .4f, alpha(o == 0 ? ORCHID : k == 0 ? DUSK : INK, a)); }
            m.net(MOON, false, 3);
        }
        for (int k = 0; k < 2; k++) {                                              // the smear it leaves in the air
            for (int i = 0; i < 14; i++) { float f = i / 13f, q = len * (k == 0 ? .92f : .66f), g = mix(-1.25f, -1.25f + 2.3f * smooth((t - 3.7f) / 7), f); X[i] = cos(g) * q; Z[i] = sin(g) * q; Y[i] = -.3f + .35f * k; W[i] = (.05f + .38f * f) * a; }
            flow(m, 14, a * (1 - smooth((t - 8) / 6)) * smooth((t - 2) / 3), t * .1f + k);
        }
        if (t > 6 && t < 14) { m.sprite(SPARK, true, tx + dx * 1.4f, ty, tz + dz * 1.4f, 1.1f * (1 - (t - 6) / 8), t, LILAC); sparks(m, tx, ty, tz, 2, (t - 6) / 9, m.some(14, 6), 2, LILAC, ROSE); }
    }

    // ------------------------------------------------------------------ Soul Brand: a horned seal of black iron flies out and is stamped down on what it hits
    private void brandFly(MagicMesh m, float t, float dur, float len) {
        float a = 1 - smooth((t - dur + 2) / 2), x = 2.3f + (len - 2.3f) * clamp((t - 2) / (dur * .9f - 2)), far = 1 + Math.min(.8f, x / 24), s = .105f * far * (.3f + .7f * back(t / 4)), y = .35f;
        float f = 1 - smooth((t - 3) / 7);
        if (f > .03f) m.sigil(SIGIL_ECLIPSE, 2.2f, y, 0, 1, 0, 0, 2.1f * back(t / 4), t * .1f, .1f, t / 3, smooth((t - 4) / 7), VIOLET, ORCHID);
        if (a < .03f) return;
        for (int i = 0, n = m.some(16, 10); i < n; i++) { float g = i * TAU / n + t * .15f, c = cos(g), d = sin(g); lick(m, x - .15f, y + c * 1.05f * far, d * 1.05f * far, -1.9f, (c * .8f - d * .5f) * far, (d * .8f + c * .5f) * far, .3f * far, a, t, i); }
        PaintFigure.rest();
        BRAND.draw(m, x, y, 0, s, PI / 2, 0, -99, 99, .1f, alpha(WHITE, a));
        for (int k = 0; k < 2 && x > 3.8f; k++) {
            float g = t * .45f + k * PI, R = 2.1f * far * back(t / 6), by = y + sin(g) * R * .55f, bz = cos(g) * R;
            BRAND.draw(m, x - 1.2f, by, bz, s * .42f, PI / 2, 0, -99, 99, .1f, alpha(WHITE, a));
            for (int i = 0; i < 9; i++) { float u = i / 8f, h = g - u * 2.2f; X[i] = x - 1.3f - u * 2.4f; Y[i] = y + sin(h) * R * .55f; Z[i] = cos(h) * R; W[i] = .2f * (1 - u) + .02f; }
            flow(m, 9, a * clamp((x - 3) / 3), t * .13f + k);
        }
        for (int k = 0; k < 2; k++) {
            float tail = Math.min(x - 1.6f, 8);
            for (int i = 0; i < 12; i++) { float g = i / 11f; X[i] = x - .5f - tail * g; Y[i] = y + 1.1f + .2f * sin(i * .9f - t) * g; Z[i] = (k * 2 - 1) * (.85f + .5f * g); W[i] = .24f * (1 - g) + .03f; }
            flow(m, 12, a, t * .13f + k);
        }
        eye(m, x - 1.1f, y, 0, .5f, smooth((t - 3) / 4) * a, a);
        sparks(m, x - .5f, y, 0, 2.2f, frac(t * .11f), m.some(12, 5), 19, LILAC, ROSE);
    }
    private void brandMark(MagicMesh m, float y, float r, float a, float t) {      // the seal burned into the ground: ring, horns, slit
        for (int k = 0; k < 2; k++) {
            for (int i = 0; i <= 26; i++) { float g = i * TAU / 26, q = r * (k == 0 ? .78f : .5f); X[i] = cos(g) * q; Y[i] = y + .06f * k; Z[i] = sin(g) * q; W[i] = r * (k == 0 ? .09f : .045f); }
            for (int i = 0; i <= 26; i++) m.point(X[i], Y[i], Z[i], W[i] * 1.6f, alpha(VIOLET, a));
            m.ribbon(FLAME, false, 6, t * .05f);
            for (int i = 0; i <= 26; i++) m.point(X[i], Y[i] + .02f, Z[i], W[i] * .9f, alpha(INK, a));
            m.ribbon(FLAME, false, 6, t * .05f + .3f);
            for (int i = 0; i <= 26; i++) m.point(X[i], Y[i] + .04f, Z[i], W[i] * .22f, alpha(ROSE, a));
            m.ribbon(RIBBON, true, 3, t * .08f);
        }
        for (int s = -1; s <= 1; s += 2) {
            horn(m, r * .5f, y + .1f, s * r * .55f, r * .35f, .25f, s * r * .45f, r * .4f, .2f, -s * r * .2f, r * .12f * a, t);
            for (int o = 0; o < 2; o++) { m.point(-r * .72f, y + .1f + o * .02f, s * r * .45f, .03f, alpha(o == 0 ? VIOLET : INK, a)); m.point(0, y + .1f + o * .02f, 0, r * (o == 0 ? .11f : .06f), alpha(o == 0 ? VIOLET : INK, a)); m.point(r * .72f, y + .1f + o * .02f, s * r * .45f, .03f, alpha(o == 0 ? VIOLET : INK, a)); m.ribbon(RIBBON, false, 1, 0); }
        }
    }
    private void stamp(MagicMesh m, float t, float dur, float p) {
        if (p < .6f) { flicker(m, t, dur); return; }
        float a = 1 - smooth((t - dur + 6) / 6), R = 2.5f * p, down = clamp(t / 4), y = mix(3.6f, -.55f, down * down);
        float lift = smooth((t - 7) / 6);
        if (t < 13) { PaintFigure.rest(); BRAND.draw(m, 0, y + 2.4f * lift, 0, .13f * p, 0, PI / 2, -99, 99, .1f, alpha(WHITE, 1 - smooth((t - 9) / 4))); }
        if (t < 4) { for (int i = 0; i < 8; i++) { float g = i * TAU / 8; lick(m, cos(g) * R * .5f, y, sin(g) * R * .5f, 0, 2, 0, .3f, 1, t, i); } return; }
        scorch(m, 0, -1, 0, R, a, .9f);
        brandMark(m, -.9f, R, a, t);
        shock(m, 0, -.85f, 0, R * 1.2f, (t - 4) / 9);
        float burn = a * (1 - .4f * smooth((t - 9) / 8));
        ringFire(m, 0, -1, 0, R * .8f, m.some(18, 10), 2.4f * back((t - 4) / 5), .4f, .1f, .25f, .15f, burn, t, 12);
        float own = smooth((t - 6) / 4) * a;                                        // and the same mark rises burning over the head
        if (own > .03f) {
            float hy = 1.2f + 1.3f * back((t - 6) / 7), br = .085f * p * (.7f + .3f * own);
            m.facing(0, hy, 0, E);
            PaintFigure.rest(); BRAND.draw(m, 0, hy, 0, br, (float) Math.atan2(E[0], E[2]), 0, -99, 99, .1f, alpha(WHITE, own));
            for (int i = 0, n = m.some(11, 7); i < n; i++) { float g = i * TAU / n + t * .04f, c = cos(g), d = sin(g), q = br * 11; lick(m, E[3] * c * q, hy + d * q, E[5] * c * q, E[3] * c * .5f, d * .5f + .55f, E[5] * c * .5f, .17f * p, own, t, i); }
            m.halo(0, hy, 0, .2f, br * 17, alpha(ROSE, .35f * own));
        }
        for (int i = 0, n = m.some(7, 4); i < n; i++) { float g = i * 2.4f; FlowSoft.puff(m, cos(g) * R * .5f, -.6f + (t - 4) * .1f * (.5f + rnd(i, 2)), sin(g) * R * .5f, .4f + .03f * t, INK, DUSK, .6f * a, i, t); }
        sparks(m, 0, -.6f, 0, R * 1.4f, (t - 4) / 11, m.some(20, 8), 23, LILAC, ROSE);
    }

    // ------------------------------------------------------------------ Inferno Gate: a horned gate rises, its doors swing open and the abyss pours out
    private void gate(MagicMesh m, float t, float dur, float r) {
        float a = span(t, 0, 4, dur - 12, dur), up = ease(t / 12), s = .13f, sink = (1 - up) * -6.5f + (1 - smooth((dur - t) / 10)) * -3, open = back((t - 12) / 10);
        scorch(m, 0, 0, 0, r, a, 1.5f);
        ringFire(m, 0, 0, 0, r, m.some(30, 16), 1.1f, .3f, -t * .03f, .6f, .1f, a, t, 9);
        PaintFigure.rest(); PaintFigure.bend(1, 0, 1.9f * open, 0); PaintFigure.bend(2, 0, -1.9f * open, 0);
        GATE.draw(m, 0, sink, 0, s, -PI / 2, 0, -.01f, 99, .2f, alpha(WHITE, a));
        float w = 1.83f, h = 4.5f;
        if (t > 10) {
            float q = smooth((t - 10) / 8) * a;
            for (int layer = 0; layer < 2; layer++) {                              // the doorway: black, rimmed violet
                for (int i = 0; i <= 8; i++) { float v = i / 8f, ww = w * (v < .65f ? 1 : (float) Math.sqrt(Math.max(.05f, 1 - (v - .65f) * (v - .65f) / .14f))) * (layer == 0 ? 1 : .84f), x = .05f - layer * .04f;
                    m.node(x, v * h * (layer == 0 ? 1 : .94f) + sink, -ww, .4f, .4f, alpha(layer == 0 ? ORCHID : DUSK, q)); m.node(x, v * h + sink, 0, .4f, .4f, alpha(layer == 0 ? VIOLET : INK, q)); m.node(x, v * h * (layer == 0 ? 1 : .94f) + sink, ww, .4f, .4f, alpha(layer == 0 ? ORCHID : DUSK, q)); }
                m.net(MOON, false, 3);
            }
            m.sign(GALAXY, true, -.08f, 2.25f + sink, 0, -1, 0, 0, 1.75f, -t * .12f, alpha(VIOLET, .85f * q));
            eye(m, -.2f, 2.7f, 0, .95f, smooth((t - 18) / 6) * (1 - span(frac(t / 41), .9f, .93f, .93f, .96f)) * a, q);
            for (int k = 0; k < 7; k++) {                                          // tongues that pour out of the gate, both ways
                for (int side = -1; side <= 1; side += 2) {
                    float z = (k - 3) * .42f, reach = r * (.55f + .45f * rnd(k, side + 3)) * (.75f + .25f * sin(t * .31f + k * 1.7f + side)) * smooth((t - 14 - k % 3) / 10);
                    for (int i = 0; i < 10; i++) { float f = i / 9f; X[i] = side * (.1f + reach * f); Y[i] = .25f + (1.4f + .7f * rnd(k, 5)) * (1 - f) * (1 - f) + .25f * sin(f * 7 - t * .6f + k) * f; Z[i] = z * (1 + f * 1.8f) + .25f * sin(f * 5 - t * .4f + k * 2) * f; W[i] = (.3f * (1 - f) + .08f) * a; }
                    if (side < 0 || k % 2 == 0) flow(m, 10, q, t * .1f + k * .13f);
                }
            }
        }
        for (int q = -1; q <= 1; q += 2) { float z = q * 2.5f; lick(m, 0, 6.2f + sink, z, 0, 1.8f, q * .5f, .38f, a, t, q); lick(m, 0, 4f + sink, q * 3.1f, -.2f, 1.2f, q * .7f, .26f, a, t, q + 9); }
        float beat = frac((t - 2) / 20);
        shock(m, 0, .1f, 0, r, beat * 1.6f);
    }
}
