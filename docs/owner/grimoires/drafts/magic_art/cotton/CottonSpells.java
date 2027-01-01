package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Cotton and Food Magic: blocky sheep, heaps of wool, warm food and the glutton's wolf. */
final class CottonSpells extends MagicArt {
    private static final String[] PAGES = {"sleeping_sheep_strike", "sheep_cook", "sheep_bondage", "cotton_cloud", "gourmets_bite", "gluttons_banquet", "fluffy_sheep_cushion", "cotton_ball_toss", "lamb_charge",
        "wool_volley", "cotton_spring", "cotton_candy_snack", "wool_wall", "drowsy_wool_mist", "warm_wool_blanket", "sheep_stampede", "cotton_meadow", "sleepy_sheep_parade"};
    private static final int KIT = NAMES.length - 1;
    private static final PaintFigure SHEEP = fig("sheep"), SLEEPER = fig("sleeper"), LAMB = fig("lamb"), BOXER = fig("boxer"), FIST = fig("fist"), WOLF_UP = fig("wolfup"), WOLF_LO = fig("wolflo"), JAWS = fig("jaws"),
        FORK = fig("fork"), KNIFE = fig("knife"), TUFT = fig("tuft"), ROAST = fig("roast"), BREAD = fig("bread"), SOUP = fig("soup"), RICE = fig("rice"), HEART = fig("heart"), CANDY = fig("candy"), CANDY_B = fig("candyb"),
        ZED = fig("zed"), YARN = fig("yarn"), BOLL = fig("boll"), CLOUDLET = fig("cloudlet"), MOON_FIG = fig("moon"), PAGE = fig("page"), QUILT = fig("quilt"), BIGHEAD = fig("bighead"), PEEK = fig("peek"), PATCH = fig("patch");
    private static PaintFigure fig(String n) { return new PaintFigure("cotton_" + n, KIT); }

    private static final int WOOL_D = 0xFFC9BBA8, WOOL_L = 0xFFFFFBEF, WARM = 0xFFFFE6B8, PINK = 0xFFFF9CC4, SKYB = 0xFF8FD2FF, GOLD = 0xFFFFC840, GREEN = 0xFF8CE060, MANA = 0xFF48AEFF;

    @Override String[] pages() { return PAGES; }

    // ------------------------------------------------------------------ shared pieces
    private static void put(MagicMesh m, PaintFigure f, float x, float y, float z, float s, float yaw, float tip) {
        if (s > 0.0015f) f.draw(m, x, y, z, s, yaw, tip, -99, 99, 0.1f, 0xFFFFFFFF);
    }
    /** A small piece turned about its own middle. */
    private static void bit(MagicMesh m, PaintFigure f, float x, float y, float z, float s, float yaw, float tip, float roll) {
        PaintFigure.rest(); PaintFigure.bend(0, 0, 0, roll); put(m, f, x, y, z, s, yaw, tip);
    }
    /** A sheep on its legs: {@code gait} the swing of the legs, {@code head} its nod. */
    private static void sheep(MagicMesh m, PaintFigure f, float x, float y, float z, float s, float yaw, float phase, float gait, float head, float tip) {
        PaintFigure.rest(); float a = gait * sin(phase);
        PaintFigure.bend(1, head, 0, 0); PaintFigure.bend(2, a, 0, 0); PaintFigure.bend(3, -a, 0, 0); PaintFigure.bend(4, -a, 0, 0); PaintFigure.bend(5, a, 0, 0);
        put(m, f, x, y, z, s, yaw, tip);
    }
    /** A round pop: it grows fast past its size and settles. */
    private static float pop(float t) { if (t <= 0) return 0; if (t >= 1) return 1; float u = t - 1; return 1 + 2.7f * u * u * u + 1.7f * u * u; }
    /** Cubes of wool that burst from a place and fall. */
    private static void tufts(MagicMesh m, float x, float y, float z, float reach, float e, int many, int salt, float size) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, n = m.some(many, 3); i < n; i++) {
            float a = i * 2.39996f + salt, up = rnd(i, salt), d = reach * (0.5f + 0.6f * rnd(i, salt + 3)) * ease(e);
            bit(m, TUFT, x + cos(a) * d, y + d * (up - 0.25f) * 0.9f - reach * 0.6f * e * e, z + sin(a) * d, size * (0.6f + 0.6f * rnd(i, salt + 5)) * (1 - e * e), a + e * 5, e * 4, e * 3 + i);
        }
    }
    /** A soft wall of wool fluff round a ring. */
    private static void puffring(MagicMesh m, float x, float y, float z, float r, float size, float thick, int many, float t) {
        if (thick <= 0.02f) return;
        for (int i = 0, n = m.some(many, 5); i < n; i++) { float a = i * TAU / n; FlowSoft.puff(m, x + cos(a) * r, y, z + sin(a) * r, size * (0.8f + 0.35f * rnd(i, 7)), WOOL_D, WOOL_L, thick, i, t); }
    }
    /** Little four-point glints. */
    private static void glint(MagicMesh m, float x, float y, float z, float r, int c) {
        if (r < 0.02f) return;
        m.sprite(SPARK, true, x, y, z, r, 0, c); m.sprite(SOFT, true, x, y, z, r * 0.6f, 0, alpha(c, 0.6f));
    }
    /** A band that winds round a place: the thread of a spell. */
    private static void thread(MagicMesh m, float x, float y, float z, float r, float high, float turns, float from, float to, float half, int c, float on) {
        if (on <= 0.02f || to - from < 0.02f) return;
        int n = Math.max(8, m.some(30, 8));
        for (int i = 0; i <= n; i++) { float f = mix(from, to, i / (float) n), a = f * turns * TAU; m.point(x + cos(a) * r, y + high * f, z + sin(a) * r, half * (0.35f + 0.65f * sin(PI * i / n)), alpha(c, on)); }
        m.ribbon(RIBBON, false, 3, 0);
    }
    /** A pixel Z that drifts up and sways. */
    private static void zed(MagicMesh m, float x, float y, float z, float s, float t, int i) {
        bit(m, ZED, x + 0.18f * sin(t * 0.25f + i * 2), y, z, s, -PI / 2, 0, 0.25f * sin(t * 0.2f + i));
    }

    // ------------------------------------------------------------------ casts
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        FlowSoft.floor = FlowSoft.AIR;
        switch (spell) {
            case 0 -> strikeTrail(m, t, dur, len);
            case 4 -> bite(m, t, dur, len);
            case 5 -> banquet(m, t, dur);
            case 7 -> fistToss(m, t, dur, len, p);
            case 8 -> lamb(m, t, dur, len);
            case 9 -> yarn(m, t, dur, len);
            case 10 -> spring(m, t, dur, len);
            case 12 -> wall(m, t, dur, len);
            case 15 -> stampede(m, t, dur, len);
            case 17 -> parade(m, t, dur, len);
            default -> { return false; }
        }
        return true;
    }

    /** Sleeping Sheep Strike, on its way: a launch of wool, the arc the sheep leaps along marked in fluff, stars and Z's. The sheep itself is a living one. */
    private void strikeTrail(MagicMesh m, float t, float dur, float len) {
        float end = Math.max(2.5f, len);
        float e = t / 10f; if (e < 1) { m.wave(1.6f, -1.45f, 0, 0, 1, 0, 3.2f, e, WARM); puffring(m, 1.6f, -1.1f, 0, 0.5f + 2.0f * ease(e), 0.85f, 1 - e, 10, t); tufts(m, 1.6f, -0.6f, 0, 2.8f, e, 14, 3, 0.08f); }
        for (int i = 0; i < 4; i++) {                                                   // counting sheep: they hop the way with you, two a side
            float born = i * 2.2f, u = clamp((t - born) / (dur - born - 1)); if (t < born) continue;
            float side = i % 2 == 0 ? 1 : -1, x = mix(1.7f + (i / 2) * 1.6f, end - 0.6f - (1 - i / 2) * 1.6f, u), hops = Math.abs(sin(u * PI * 3)), gone = smooth((t - dur + 4) / 4f);
            float in = pop((t - born) / 3f) * (1 - gone);
            sheep(m, SHEEP, x, -1.35f + 1.5f * hops, side * 2.4f, 0.062f * in, PI / 2, t * 1.3f, 0.8f, -0.1f, -0.35f * cos(u * PI * 3) * (sin(u * PI * 3) >= 0 ? 1 : -1));
            if (hops < 0.35f) FlowSoft.puff(m, x - 0.2f, -1.25f, side * 2.4f, 0.55f, WOOL_D, WOOL_L, 0.85f * (1 - gone), i + 20, t);
            zed(m, x - 0.3f, 0.9f + 1.5f * hops, side * 2.6f, 0.085f * in, t, i);
        }
        float now = smooth((t - 8) / 14f);
        for (int i = 0; i < 12; i++) {
            float f = (i + 0.5f) / 12; if (f > now) break;
            float age = t - 8 - f * 14, gone = clamp(1 - age / 11f), x = mix(1.6f, end, f), y = mix(-0.72f, -1.4f, f) + sin(f * PI) * 2.2f, side = (i % 2 == 0 ? 1 : -1) * (0.55f + 0.7f * sin(f * PI));
            FlowSoft.puff(m, x, y - 0.1f, side * 0.45f, 0.85f * (0.45f + 0.55f * gone), WOOL_D, WOOL_L, gone, i, t);
            bit(m, TUFT, x, y + 0.2f, -side, 0.07f * gone, t * 0.3f + i, t * 0.2f, i);
            if (i % 2 == 0) glint(m, x, y + 0.8f, side, 0.65f * gone, GOLD);
            if (i % 3 == 1) zed(m, x, y + 1.0f + age * 0.05f, side, 0.06f * gone + 0.012f, t, i);
        }
        for (int i = 0; i < 2; i++) thread(m, mix(1.6f, end, now), mix(-0.72f, -1.4f, now) + sin(now * PI) * 2.2f - 0.2f, 0, 0.35f + 0.95f * now, 0.6f, 0.8f, i * 0.5f, i * 0.5f + 0.45f, 0.14f, i == 0 ? PINK : WOOL_L, span(t, 7, 9, 19, 23));
    }


    /** Gourmet's Bite: two rows of fangs chomp on the foe, a great fork and knife cross into it, and the fork lifts out a shining mouthful of mana. */
    private void bite(MagicMesh m, float t, float dur, float len) {
        float x = len, open = 1 - smooth((t - 2) / 2.5f) + 0.5f * span(t, 6, 8, 9, 11), teeth = pop(t / 2f) * (1 - smooth((t - 11) / 3f));
        if (teeth > 0.02f) { PaintFigure.rest(); PaintFigure.bend(1, -0.75f * open, 0, 0); PaintFigure.bend(2, 0.75f * open, 0, 0); put(m, JAWS, x, 0.1f, 0, 0.135f * teeth, PI / 2, 0); }
        float in = ease((t - 1) / 3f), out = smooth((t - 13) / 6f), s = 0.094f * pop(t / 3f) * (1 - out);
        float kz = mix(3.8f, 2.05f, in) + out * 1.2f, ky = mix(2.9f, 1.35f, in) + out;
        bit(m, KNIFE, x, ky, kz, s, PI / 2, 0, -2.25f);
        float lift = smooth((t - 7) / 9f);
        float fz = -mix(mix(3.8f, 2.05f, in), 0.5f, lift), fy = mix(mix(2.9f, 1.35f, in), 1.7f, lift);
        bit(m, FORK, x - lift * 0.8f, fy, fz, s, PI / 2, 0, mix(2.25f, 0.35f, lift));
        float got = span(t, 6, 9, 17, 20);
        if (got > 0.02f) {                                                  // the mouthful: a cube of blue mana on the tines
            float mx = x - lift * 1.2f, my = mix(0.1f, 3.5f, lift), h = 0.45f * got;
            box(m, mx, my, fz * lift * 1.3f, h, h * 0.5f, 0, -h * 0.5f, h, 0, 0, 0, h, 0xFF1462D8, 0xFFB4EAFF, 1);
            m.halo(mx, my, fz * lift * 1.3f, 0.5f, 1.1f * got, alpha(MANA, 0.7f));
            for (int i = 0; i < 8; i++) { float f = frac(t * 0.09f + i * 0.127f), a = i * 2.4f; glint(m, mix(x, mx, f) + cos(a) * 0.7f * (1 - f), mix(0, my, f) + sin(a) * 0.7f * (1 - f), sin(a * 2) * 0.6f * (1 - f) + fz * lift * f, 0.3f * got * sin(PI * f), MANA); }
        }
        float hit = (t - 4) / 8f;
        if (hit > 0 && hit < 1) { m.wave(x, 0, 0, 1, 0, 0, 2.6f, hit, 0xFFFF8A60); sparks(m, x, 0, 0, 2.4f, hit, 18, 5, WARM, 0xFFD03048); tufts(m, x, 0, 0, 1.8f, hit, 6, 9, 0.04f); }
    }

    /** Glutton's Banquet: the sheep's wool tears open and the great wolf's mouth gapes round your sight, drinks in everything before it and snaps shut. */
    private void banquet(MagicMesh m, float t, float dur) {
        float grow = pop(t / 8f), shut = smooth((t - 23.5f) / 2.5f), gone = smooth((t - 31) / 8f);
        float open = (1 - shut) * (0.5f + 0.5f * smooth((t - 2) / 7f)), pant = 0.05f * sin(t * 0.7f) * open, chew = t > 26 ? 0.09f * Math.abs(sin((t - 26) * 0.75f)) * (1 - gone) : 0;
        float s = 0.112f * grow * (1 - 0.85f * gone), gap = 0.95f * open + chew, x = 2.2f * shut - 0.6f * gone;
        PaintFigure.rest(); PaintFigure.bend(0, -0.3f * open - pant, 0, 0); put(m, WOLF_UP, x, gap, 0, s, PI / 2, 0);
        PaintFigure.rest(); PaintFigure.bend(0, 0.33f * open + pant, 0, 0); put(m, WOLF_LO, x, -gap * 1.05f, 0, s, PI / 2, 0);
        float tear = t / 10f;
        if (tear < 1) { tufts(m, x, 0, 0, 4.2f, tear, 26, 11, 0.09f); m.wave(x, 0, 0, 1, 0, 0, 3.6f, tear, WARM); }
        float suck = span(t, 5, 10, 21, 25);
        for (int i = 0, n = m.some(16, 7); i < n && suck > 0.02f; i++) {       // everything before it streams into the mouth
            float f = frac(t * 0.085f + rnd(i, 2)), a = i * 2.39996f, r = mix(3.4f, 0.25f, f * f), sx = mix(6.5f, 1.2f, f);
            m.streak(STREAK, true, sx, sin(a) * r * 0.75f, cos(a) * r, -1.3f, -sin(a) * r * 0.18f, -cos(a) * r * 0.18f, 0.09f, alpha(MANA, 0), alpha(i % 3 == 0 ? PINK : i % 3 == 1 ? WARM : MANA, suck));
            if (i % 3 == 0) bit(m, i % 2 == 0 ? RICE : BREAD, sx + 0.4f, sin(a) * r * 0.75f, cos(a) * r, 0.03f * suck, t * 0.3f + i, t * 0.2f, i);
        }
        float snap = (t - 25) / 9f;
        if (snap > 0 && snap < 1) {
            m.wave(x + 1.8f, 0, 0, 1, 0, 0, 4.2f, snap, WARM); m.wave(x + 2.2f, -1.4f, 0, 0, 1, 0, 3.5f, snap, WARM);
            sparks(m, x + 2.6f, 0, 0, 3.5f, snap, 26, 8, WARM, 0xFFD02038);
            for (int i = 0; i < 7; i++) { float a = i * 0.9f; bit(m, i % 3 == 0 ? ROAST : i % 3 == 1 ? BREAD : RICE, x + 2.6f + cos(a * 3) * 0.6f, sin(a) * (0.6f + 2.4f * ease(snap)) - 1.6f * snap * snap, cos(a) * (1.0f + 2.6f * ease(snap)), 0.05f * (1 - snap), a + snap * 6, snap * 5, a); }
        }
        float eat = span(t, 27, 30, 35, 40);
        for (int i = 0; i < 10 && eat > 0.02f; i++) { float f = frac((t - 27) * 0.09f + i * 0.1f), a = i * 2.2f; glint(m, mix(x + 0.6f, -2.4f, f), sin(a) * (0.4f + 1.3f * sin(PI * f)), cos(a) * (0.6f + 1.5f * sin(PI * f)), 0.32f * eat, MANA); }
    }

    /** Cotton Ball Toss: a fat fist of wool flies out spinning, knuckles first, shedding fluff. */
    private void fistToss(MagicMesh m, float t, float dur, float len, float p) {
        float x = 2.4f + (len - 2.4f) * clamp(t / dur), near = 1 - smooth((x - 2) / 5f), z = 1.7f * near, y = -0.3f * near;
        float s = 0.108f * pop(t / 2.5f) * (1 - 0.45f * near) * (1 - smooth((t - dur + 2) / 2f));
        bit(m, FIST, x, y, z, s, PI / 2 + 0.3f, 0.12f * sin(t * 1.3f), 0.25f * sin(t * 0.9f));
        float launch = t / 6f;
        if (launch < 1) { m.wave(1.4f, 0, 0, 1, 0, 0, 2.3f, launch, WARM); puffring(m, 1.4f, -0.3f, 0, 0.5f + 1.1f * ease(launch), 0.5f, 0.9f * (1 - launch), 8, t); }
        for (int i = 1; i <= 6; i++) { float bx = x - i * 1.3f; if (bx < 1.2f) break; float k = 1 - i / 7.5f + 0.15f; FlowSoft.puff(m, bx, y + 0.18f * sin(i * 2.6f + t * 0.3f), z + 0.25f * cos(i * 2.2f), 0.52f * k, WOOL_D, WOOL_L, k, i, t); if (i % 2 == 1) bit(m, TUFT, bx, y + 0.8f * sin(i * 2.1f + t * 0.4f), z + 0.8f * cos(i * 2.1f + t * 0.4f), 0.03f * k, t * 0.3f, t * 0.2f, i); }
        for (int i = 0; i < 3; i++) { float a = i * TAU / 3 + t * 0.55f; for (int q = 0; q <= 6; q++) { float f = q / 6f, b = Math.max(0.7f, x - 3.4f * (1 - f)); m.point(b, y + sin(a - (1 - f) * 2) * 1.4f, z + cos(a - (1 - f) * 2) * 1.4f, 0.17f * f, alpha(i == 0 ? PINK : WOOL_L, f)); } m.ribbon(RIBBON, false, 2, 0); }
    }

    /** Lamb Charge: a round lamb with great golden horns gallops ahead with its head down, dust and wool flying. */
    private void lamb(MagicMesh m, float t, float dur, float len) {
        float k = ease(t / (dur * 0.8f)), x = mix(1.2f, len + 2.2f, k), ground = -1, hop = 0.28f * Math.abs(sin(t * 1.3f)), end = smooth((t - dur + 3) / 3f);
        float s = 0.092f * pop(t / 2.5f) * (1 - end);
        sheep(m, LAMB, x, ground + hop, 0, s, PI / 2, t * 1.6f, 0.9f, 0.32f, 0.18f + 0.1f * sin(t * 1.3f));
        for (int i = 0; i < 9; i++) {
            float bx = x - 1.3f - i * 0.8f; if (bx < 0.6f) break; float g = (1 - i / 9f) * (1 - end);
            FlowSoft.floor = ground;
            FlowSoft.puff(m, bx, ground + 0.25f, (i % 2 == 0 ? 1.1f : -1.1f), 0.85f * g + 0.15f, 0xFF9A8A70, 0xFFE8DCC0, g, i, t);
            if (i % 2 == 0) bit(m, TUFT, bx, ground + 0.8f + 0.5f * rnd(i, 3), (i % 4 == 0 ? -1.6f : 1.6f), 0.075f * g, t * 0.4f + i, t * 0.3f, i);
        }
        FlowSoft.floor = FlowSoft.AIR;
        for (int i = -1; i <= 1; i += 2) for (int j = 0; j < 2; j++) m.streak(STREAK, true, x + 0.3f, ground + 0.45f + 0.5f * j, i * (1.5f + 0.35f * j), -3.4f - j, 0.2f, i * 0.45f, 0.16f, alpha(WARM, 1 - end), alpha(WARM, 0));
        float go = t / 8f; if (go < 1) { m.wave(1.4f, ground + 1.0f, 0, 1, 0, 0, 2.8f, go, GOLD); m.wave(1.0f, ground + 0.08f, 0, 0, 1, 0, 2.6f, go, WARM); }
        float head = x + 0.95f;
        if (t > 2 && t < dur - 2) { m.wave(head, ground + 1.0f, 0, 1, 0, 0, 2.4f, frac(t / 4f), WARM); glint(m, head + 0.1f, ground + 1.8f, 1.2f, 0.8f, GOLD); glint(m, head + 0.1f, ground + 1.8f, -1.2f, 0.8f, GOLD); }
        float boom = (t - 8) / 8f; if (boom > 0 && boom < 1) { m.wave(len, ground + 0.1f, 0, 0, 1, 0, 2.6f, boom, WARM); tufts(m, len + 1, ground + 0.7f, 0, 2.2f, boom, 10, 6, 0.05f); }
    }

    /** Wool Volley: a ball of yarn with its loose end spiralling out behind, bound for its foe. */
    private void yarn(MagicMesh m, float t, float dur, float len) {
        float k = clamp(t / dur), x = 1.8f + (len - 1.8f) * k, end = smooth((t - dur + 2) / 2f);
        float a = t * 0.85f, r = 2.1f * sin(PI * clamp(k * 0.92f + 0.04f)), y = sin(a) * r * 0.6f, z = cos(a) * r;
        bit(m, YARN, x, y, z, 0.19f * pop(t / 2f) * (0.6f + 0.4f * clamp(k * 3)) * (1 - end), t * 0.7f, t * 0.9f, t * 0.5f);
        if (k < 0.3f) { m.wave(2.2f, 0, 0, 1, 0, 0, 2.6f, k / 0.3f, PINK); m.wave(2.6f, 0, 0, 1, 0, 0, 1.7f, k / 0.3f, SKYB); tufts(m, 2.2f, 0, 0, 2.4f, k / 0.3f, 7, 5, 0.06f); }
        int n = Math.max(8, m.some(26, 8));
        for (int strand = 0; strand < 2; strand++) {
            for (int i = 0; i <= n; i++) {
                float f = i / (float) n, u = clamp(t - 6 * (1 - f)) <= 0 ? 0 : Math.max(0, t - 6 * (1 - f)), kk = u / dur, b = u * 0.85f + strand * 2.4f * (1 - f), rr = 2.1f * sin(PI * clamp(kk * 0.92f + 0.04f)) + 0.35f * (1 - f) * strand;
                m.point(1.8f + (len - 1.8f) * kk, sin(b) * rr * 0.6f, cos(b) * rr, strand == 0 ? 0.3f * (0.3f + f) : 0.16f, alpha(strand == 0 ? PINK : SKYB, f * (1 - end)));
            }
            m.ribbon(RIBBON, false, 4, 0);
        }
        for (int i = 1; i <= 3; i++) { float bx = x - i * 0.9f; if (bx > 2) FlowSoft.puff(m, bx, y * 0.8f, z * 0.8f, 0.55f * (1 - i / 4f), WOOL_D, WOOL_L, 0.85f * (1 - end), i, t); }
    }

    /** Cotton Spring: a sheep flattens behind you and flings a great coil of wool under your leap. The coil stays low so it never hides the way ahead. */
    private void spring(MagicMesh m, float t, float dur, float len) {
        float squash = span(t, 0, 2, 2.5f, 5), rec = smooth((t - 15) / 8f), gone = smooth((t - dur + 7) / 7f);
        float go = pop((t - 3) / 9f) * (1 - rec), reach = Math.max(3.5f, len);
        sheep(m, SHEEP, -1.3f, -0.3f * squash + 0.3f * span(t, 6, 10, 14, 20), 0, 0.058f * pop(t / 2f) * (1 - gone), PI / 2, t, 0.2f, -0.3f * span(t, 3, 6, 14, 20), -0.25f * span(t, 3, 6, 14, 20));
        if (go > 0.05f) {
            int n = 36; float turns = 6.5f;
            for (int i = 0; i < n; i++) {
                float f = i / (n - 1f), a = f * turns * TAU, r = 0.46f - 0.08f * f, cx = -0.7f + (reach + 0.7f) * f * go, cy = 0.55f + 0.25f * sin(f * PI) * go;
                X[i] = cx + cos(a) * r * 0.5f; Y[i] = cy + sin(a) * r; Z[i] = cos(a) * r; W[i] = 0.14f * (1 - gone);
            }
            stem(m, n, 5, 0xFFC4B49C, 0xFFFFFAEC, 0, 0, t);
            bit(m, PATCH, -0.7f + (reach + 0.7f) * go, 0.55f, 0, 0.038f * (1 - gone), t * 0.2f, 0.2f, 0);
        }
        float e = (t - 3) / 9f;
        if (e > 0 && e < 1) { m.wave(0, 0.05f, 0, 0, 1, 0, 3.2f, e, WARM); FlowSoft.floor = 0; puffring(m, 0, 0.2f, 0, 1.2f + 1.5f * ease(e), 0.6f, 1 - e, 10, t); FlowSoft.floor = FlowSoft.AIR; sparks(m, -1.2f, 0.8f, 0, 2, e, 14, 4, WARM, GOLD); }
        float boing = (t - 15) / 10f;
        if (boing > 0 && boing < 1) { tufts(m, reach * 0.8f, 0.8f, 0, 2.2f, boing, 12, 7, 0.055f); m.wave(reach * 0.5f, 0.6f, 0, 1, 0.2f, 0, 1.8f, boing, WOOL_L); }
    }

    /** Wool Wall: blocks of fluff thump down into a wall, and three sheep peek over its top while it stands. */
    private void wall(MagicMesh m, float t, float dur, float len) {
        for (int w = 0; w < 4; w++) for (int h = 0; h < 3; h++) {
            float at = h * 2 + (w % 2) * 1.2f, u = (t - at) / 5f, x = (w + 0.5f) * len / 4;
            if (u > 0 && u < 1.4f) bit(m, TUFT, x, h + 0.5f + 3 * (1 - clamp(u)) * (1 - clamp(u)), 0.35f * (w % 2 == h % 2 ? 1 : -1) * (1 - clamp(u)), 0.1f * (1 - smooth((u - 1) / 0.4f)), (1 - clamp(u)) * 3, (1 - clamp(u)) * 2, 0);
            float e = (t - at - 4) / 9f;
            if (e > 0 && e < 1) { FlowSoft.floor = 0; FlowSoft.puff(m, x, h + 0.4f, 0.75f, 0.35f + 0.45f * ease(e), WOOL_D, WOOL_L, 1 - e, w * 3 + h, t); FlowSoft.puff(m, x, h + 0.4f, -0.75f, 0.35f + 0.45f * ease(e), WOOL_D, WOOL_L, 1 - e, w * 3 + h + 1, t); FlowSoft.floor = FlowSoft.AIR; }
        }
        float down = smooth((t - dur + 10) / 10f);
        for (int i = 0; i < 6; i++) for (int side = -1; side <= 1; side += 2) {          // curls of wool standing out of both faces of the wall
            float at = 3 + (i % 3) * 2 + (i / 3) * 1.5f, up = pop((t - at) / 6f) * (1 - down);
            if (up > 0.02f) bit(m, PATCH, (i % 3 + 0.5f) * len / 3 + (i / 3 == 1 ? 0.3f : -0.2f), 0.75f + (i / 3) * 1.5f, side * 0.52f, 0.043f * up, i * 1.3f * side, side * PI / 2, 0);
        }
        float boom = (t - 4) / 10f; if (boom > 0 && boom < 1) { m.wave(len / 2, 0.05f, 0, 0, 1, 0, 3.6f, boom, WARM); tufts(m, len / 2, 0.5f, 0, 3, boom, 10, 2, 0.05f); }
        for (int i = 0; i < 3; i++) {
            float up = pop((t - 12 - i * 4) / 7f) * (1 - down), x = len * (0.18f + 0.32f * i), bob = 0.06f * sin(t * 0.13f + i * 2);
            if (up <= 0.02f) continue;
            float look = i == 1 ? sin(t * 0.05f) * 0.5f : (i == 0 ? 0 : PI) + sin(t * 0.07f + i) * 0.6f;
            bit(m, PEEK, x, 2.95f + 0.1f * up + bob, 0, 0.062f * up, look, 0, 0.12f * sin(t * 0.09f + i));
        }
        float fin = (t - dur + 9) / 9f; if (fin > 0) tufts(m, len / 2, 2.2f, 0, 2.6f, fin, 14, 5, 0.07f);
    }

    /** Sheep Stampede: a whole flock thunders out three wide, a great ram at its head, in a cloud of its own dust. */
    private void stampede(MagicMesh m, float t, float dur, float len) {
        float ground = -1.6f, end = smooth((t - dur + 6) / 6f), run = clamp(t / (dur * 0.85f));
        FlowSoft.floor = ground;
        for (int i = 0; i < 7; i++) {
            float lane = i == 0 ? 0 : (i % 2 == 0 ? 1 : -1) * (i < 3 ? 1.5f : i < 5 ? 0.7f : 1.7f), from = i == 0 ? 4.4f : 4.0f - i * 0.4f, x = from + (len - 4.2f) * run;
            float ph = t * 1.5f + i * 2.1f, hop = 0.45f * Math.abs(sin(ph * 0.7f)), s = (i == 0 ? 0.095f : 0.07f + 0.009f * rnd(i, 4)) * pop((t - i * 0.4f) / 3f) * (1 - end);
            sheep(m, i == 0 ? LAMB : SHEEP, x, ground + hop, lane, s, PI / 2 + 0.06f * sin(t * 0.3f + i), ph, 0.95f, i == 0 ? 0.35f : 0.12f * sin(ph), 0.14f * sin(ph * 0.7f + 1));
            FlowSoft.puff(m, x - 1.2f, ground + 0.35f, lane, 0.75f * (1 - end), 0xFF8C7C62, 0xFFE4D8BC, 0.9f * (1 - end), i, t);
        }
        for (int i = 0; i < 11; i++) { float x = 0.8f + i * (len - 2) / 11f, age = t - i * 2.1f; if (age < 0) continue; float g = clamp(1 - age / 20f) * (1 - end); FlowSoft.puff(m, x, ground + 0.4f + age * 0.05f, (i % 2 == 0 ? 2.0f : -2.0f), 0.6f + 0.045f * age, 0xFF8C7C62, 0xFFF0E6CC, g, i + 9, t); }
        FlowSoft.floor = FlowSoft.AIR;
        float e = t / 9f; if (e < 1) { m.wave(1.5f, ground + 0.05f, 0, 0, 1, 0, 3.6f, e, WARM); tufts(m, 2, -0.8f, 0, 3f, e, 6, 4, 0.08f); }
        float head = 4.4f + (len - 4.2f) * run;
        for (int i = -1; i <= 1; i += 2) m.streak(STREAK, true, head, ground + 2.0f, i * 1.6f, -3.5f, 0, 0, 0.13f, alpha(WARM, 1 - end), alpha(WARM, 0));
        float hit = (t - dur * 0.6f) / 10f; if (hit > 0 && hit < 1) { m.wave(len, ground + 0.6f, 0, 1, 0, 0, 3.2f, hit, WARM); sparks(m, len, ground + 1.2f, 0, 3f, hit, 16, 6, WARM, GOLD); tufts(m, len, ground + 1, 0, 3f, hit, 4, 8, 0.09f); }
    }


    /** Sleepy Sheep Parade: a page opens, a great sheep in its nightcap steps out of it and sleepwalks to its foe in falling confetti. */
    private void parade(MagicMesh m, float t, float dur, float len) {
        float k = clamp(t / dur), x = 3.6f + (len - 3.6f) * k * k * (0.6f + 0.4f * k), up = ease(t / 3.5f), end = smooth((t - dur + 1.5f) / 1.5f);
        float open = pop(t / 2.5f) * (1 - smooth((t - 8) / 5f));
        if (open > 0.02f) { bit(m, PAGE, 3.6f, -1.25f, 0, 0.1f * open, -PI / 2, 0.65f, 0); m.wave(3.6f, -1.15f, 0, 0.3f, 1, 0, 2.2f, clamp(t / 9f), GOLD); }
        float y = mix(-1.6f, -0.95f, up) + 0.2f * Math.abs(sin(t * 0.8f)), s = 0.1f * (0.35f + 0.65f * pop(t / 4f)) * (1 - end);
        sheep(m, SLEEPER, x, y, 0, s, PI / 2, t * 0.8f, 0.55f, 0.16f + 0.12f * sin(t * 0.4f), 0.06f * sin(t * 0.8f));
        for (int i = 0; i < 9; i++) {                                                     // confetti of the march
            float bx = x - 0.4f - i * 0.55f; if (bx < 3) break; float a = i * 2.4f + t * 0.25f, g = (1 - i / 10f) * (1 - end);
            m.sprite(MOON, false, bx, y + 1.3f + sin(a) * 1.3f, cos(a) * 1.7f, 0.13f * g, t * 0.4f + i, i % 4 == 0 ? PINK : i % 4 == 1 ? GOLD : i % 4 == 2 ? SKYB : GREEN);
        }
        for (int i = 0; i < 3; i++) { float bx = x - 0.7f - i * 1.0f; if (bx > 3) zed(m, bx, y + 2.6f + i * 0.3f, i % 2 == 0 ? 0.9f : -0.9f, 0.056f * (1 - end) * (1 - i * 0.18f), t, i); }
        for (int i = 0; i < 3; i++) FlowSoft.puff(m, x - 0.5f - i * 0.8f, y + 0.05f, (i - 1) * 0.3f, 0.45f * (1 - i * 0.2f), WOOL_D, WOOL_L, 0.9f * (1 - end), i, t);
    }

    // ------------------------------------------------------------------ zones
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        FlowSoft.floor = 0;
        switch (spell) {
            case 1 -> feast(m, t, dur);
            case 3 -> updraft(m, t, dur);
            case 6 -> cushion(m, t, dur, r);
            case 11 -> candy(m, t, dur, r);
            case 13 -> mist(m, t, dur, r);
            case 14 -> blanket(m, t, dur, r);
            case 16 -> meadow(m, t, dur, r);
            default -> { FlowSoft.floor = FlowSoft.AIR; return false; }
        }
        FlowSoft.floor = FlowSoft.AIR;
        return true;
    }

    /** A dish of the feast by its number. */
    private static PaintFigure dish(int i) { return i % 4 == 0 ? ROAST : i % 4 == 1 ? BREAD : i % 4 == 2 ? SOUP : RICE; }

    /** Sheep Cook, round the living chefs: a checked tablecloth unrolls, dishes land on it and float up to the eaters, with steam and hearts. */
    private void feast(MagicMesh m, float t, float dur) {
        float fade = 1 - smooth((t - dur + 12) / 12f), lay = ease(t / 10f);
        for (int band = 0; band < 2; band++) for (int i = 0; i < 28; i++) {           // the cloth: red and cream checks
            if ((i + 0.5f) / 28f > lay) continue;
            float a0 = i * TAU / 28, a1 = (i + 1) * TAU / 28, r0 = 2.3f + band * 0.85f, r1 = r0 + 0.85f * fade;
            int c = (i + band) % 2 == 0 ? 0xFFC83440 : 0xFFFFF0D8;
            m.node(cos(a0) * r0, 0.05f, sin(a0) * r0, 0.3f, 0.3f, c); m.node(cos(a1) * r0, 0.05f, sin(a1) * r0, 0.3f, 0.3f, c); m.node(cos(a0) * r1, 0.05f, sin(a0) * r1, 0.3f, 0.3f, c); m.node(cos(a1) * r1, 0.05f, sin(a1) * r1, 0.3f, 0.3f, c);
            m.net(MOON, false, 2);
        }
        for (int i = 0, n = m.some(10, 5); i < n; i++) {                               // dishes on the cloth
            float a = i * TAU / n + 0.2f, u = (t - 6 - i * 1.5f) / 9f; if (u <= 0) continue;
            float drop = 1 - clamp(u), x = cos(a) * 3.15f, z = sin(a) * 3.15f;
            bit(m, dish(i), x, 0.45f + 3.2f * drop * drop, z, 0.064f * fade * clamp(u * 3), a + drop * 6, 0, 0);
            if (u > 1) for (int q = 0; q < 2; q++) { float f = frac(t * 0.035f + i * 0.37f + q * 0.5f); FlowSoft.puff(m, x + 0.15f * sin(f * 6 + i), 0.9f + 1.5f * f, z, 0.14f + 0.22f * f, 0xFFD8D4D0, 0xFFFFFFFF, 0.7f * (1 - f) * fade, i + q, t); }
            else if (u > 0.9f) glint(m, x, 0.3f, z, 0.6f, WARM);
        }
        for (int i = 0, n = m.some(6, 3); i < n; i++) {                                // bites that fly to the hungry
            float u = frac((t - 26 - i * 9) / 46f); if (t < 26 + i * 9 || t - 26 - i * 9 > 68) continue;
            float a = i * 2.39996f + u * 2.2f, rr = mix(5.5f, 1.4f, smooth(u)), h = 0.5f + 2.3f * sin(PI * u * 0.75f);
            bit(m, dish(i + 1), cos(a) * rr, h, sin(a) * rr, 0.05f * sin(PI * clamp(u)) * fade + 0.012f * fade, t * 0.12f + i, 0.3f * sin(t * 0.2f), 0.3f * sin(t * 0.15f + i));
            thread(m, cos(a) * rr, h - 0.6f, sin(a) * rr, 0.3f, 0.6f, 1.2f, 0, 1, 0.05f, GOLD, (1 - u) * fade);
        }
        for (int i = 0, n = m.some(10, 4); i < n; i++) {                               // hearts and mending light
            float u = frac((t - 18 - i * 5.3f) / 38f); if (t < 18 + i * 5.3f) continue;
            float a = i * 2.39996f, rr = 1.9f + 2.8f * rnd(i, 4);
            bit(m, HEART, cos(a) * rr, 0.5f + 2.2f * u, sin(a) * rr, 0.042f * pop(u * 5) * (1 - smooth((u - 0.7f) / 0.3f)) * fade, -a - PI / 2 + 0.4f * sin(t * 0.2f + i), 0, 0);
            glint(m, cos(a + 1.3f) * rr, 0.3f + 2.4f * u, sin(a + 1.3f) * rr, 0.22f * sin(PI * u) * fade, GREEN);
        }
        float e = t / 12f; if (e < 1) { m.wave(0, 0.06f, 0, 0, 1, 0, 7, e, WARM); puffring(m, 0, 0.3f, 0, 2 + 2.5f * ease(e), 0.8f, 1 - e, 14, t); }
    }

    /** Cotton Cloud, under you: wool wells up, smiling little clouds circle and rise, and ribbons of wind lift. */
    private void updraft(MagicMesh m, float t, float dur) {
        float fade = 1 - smooth((t - dur + 12) / 12f), rise = ease(t / 30f);
        float e = t / 14f; if (e < 1) { m.wave(0, 0.06f, 0, 0, 1, 0, 5, e, WOOL_L); puffring(m, 0, 0.35f, 0, 1.0f + 3.2f * ease(e), 0.9f, 1 - e, 14, t); tufts(m, 0, 0.6f, 0, 4, e, 16, 2, 0.08f); }
        for (int i = 0, n = m.some(6, 3); i < n; i++) {
            float a = i * TAU / n + t * 0.055f, rr = 2.9f + 0.3f * sin(i * 3f), y = 0.2f + 0.75f * rise + 0.25f * sin(t * 0.14f + i * 2);
            float s = 0.048f * pop((t - i * 2) / 8f) * fade * (i % 2 == 0 ? 1 : 0.75f);
            bit(m, CLOUDLET, cos(a) * rr, y, sin(a) * rr, s, PI / 2 - a, 0, 0.14f * sin(t * 0.14f + i * 2 + 1));
            FlowSoft.puff(m, cos(a - 0.35f) * rr, y - 0.15f, sin(a - 0.35f) * rr, 0.36f, WOOL_D, WOOL_L, 0.8f * fade * clamp(t / 10f), i, t);
        }
        for (int k = 0; k < 5; k++) {                                                  // the lift
            float at = frac(t * 0.028f + k * 0.2f);
            thread(m, 0, -0.1f, 0, 2.1f - 0.3f * at, 2.6f, 0.7f, Math.max(0, at - 0.3f + k * 0.0f), at, 0.09f, k % 2 == 0 ? WOOL_L : SKYB, fade * sin(PI * at));
        }
        for (int i = 0, n = m.some(16, 6); i < n; i++) {
            float u = frac(t * 0.022f + rnd(i, 1)), a = i * 2.39996f, rr = 1.6f + 2.4f * rnd(i, 2);
            m.streak(STREAK, true, cos(a) * rr, 3.2f * u, sin(a) * rr, 0, 0.8f, 0, 0.055f, alpha(SKYB, 0), alpha(0xFFFFFFFF, sin(PI * u) * fade));
            if (i % 3 == 0) bit(m, TUFT, cos(a + 0.4f) * rr, 3.0f * frac(u + 0.3f), sin(a + 0.4f) * rr, 0.028f * sin(PI * frac(u + 0.3f)) * fade, t * 0.1f, t * 0.07f, i);
        }
    }

    /** Fluffy Sheep Cushion: an enormous sleeping sheep spreads under everyone; its wool is the bed and the bounce throws foes back. */
    private void cushion(MagicMesh m, float t, float dur, float r) {
        float fade = 1 - smooth((t - dur + 10) / 10f), up = pop(t / 9f) * fade, boing = 1 + 0.12f * sin(t * 0.65f) * clamp(1 - t / 34f);
        for (int i = 0, n = m.some(8, 5); i < n; i++) {                                 // the wool body, open in the middle where you stand
            float a = PI * 0.30f + (i + 0.5f) / n * PI * 1.40f, rr = r * (0.58f + 0.05f * (i % 2));
            bit(m, PATCH, cos(a) * rr, 0.02f - 0.3f * (1 - boing), sin(a) * rr, r * 0.0165f * up * boing, -a + i, 0, 0);
        }
        bit(m, PATCH, -r * 0.82f, 0.45f, 0, r * 0.019f * up * boing, 0.4f, 0, 0);
        bit(m, TUFT, -r * 1.02f, 0.6f + 0.12f * sin(t * 0.5f), 0, r * 0.016f * up, t * 0.05f, 0.3f, 0.2f * sin(t * 0.3f));
        float nod = 0.07f * sin(t * 0.11f);
        bit(m, BIGHEAD, r * 0.90f, 0.45f * up - 0.2f - 0.25f * (1 - boing), 0, r * 0.012f * up, -PI / 2, nod, 0);
        for (int i = -1; i <= 1; i += 2) bit(m, PATCH, r * 0.55f, -0.05f, i * r * 0.55f, r * 0.012f * up * boing, i * 1.2f, 0, 0);
        FlowSoft.puff(m, r * 0.5f, 0.2f, r * 0.2f, 0.8f * up, WOOL_D, WOOL_L, 0.9f * fade, 3, t); FlowSoft.puff(m, r * 0.5f, 0.2f, -r * 0.2f, 0.8f * up, WOOL_D, WOOL_L, 0.9f * fade, 4, t);
        puffring(m, 0, 0.1f, 0, r * 0.32f, 0.7f * up, 0.75f * fade, 10, t * 0.5f);
        for (int w = 0; w < 2; w++) {                                                    // the bounce that pushes them off
            float e = (t - 4 - w * 7) / 14f; if (e <= 0 || e >= 1) continue;
            m.wave(0, 0.3f + w * 0.5f, 0, 0, 1, 0, r * 1.25f, e, w == 0 ? WARM : PINK);
            puffring(m, 0, 0.4f, 0, r * 1.1f * ease(e), 0.8f, 1 - e, 12, t);
        }
        float e = t / 16f; if (e < 1) tufts(m, 0, 2.0f, 0, r * 0.9f, e, 11, 4, 0.055f);
        for (int i = 0; i < 4; i++) { float u = frac(t / 36f + i * 0.25f); zed(m, r * 0.8f - 1.0f, 3.2f + 1.8f * u, (i % 2 == 0 ? 1.3f : -0.4f) + u, 0.05f * (0.5f + u) * sin(PI * u) * fade * clamp(t / 14f), t, i); }
        for (int i = 0, n = m.some(6, 3); i < n; i++) { float u = frac(t * 0.02f + rnd(i, 5)), a = i * 2.39996f, rr = 2.6f + (r - 2) * rnd(i, 6); bit(m, TUFT, cos(a) * rr + 0.3f * sin(u * 8 + i), 3.6f * (1 - u) + 0.3f, sin(a) * rr, 0.028f * sin(PI * u) * fade, u * 5 + i, u * 3, i); }
    }

    /** Cotton Candy Snack: sticks of pink and blue spun sugar pop up round you, sugar threads winding between them. */
    private void candy(MagicMesh m, float t, float dur, float r) {
        float fade = 1 - smooth((t - dur + 9) / 9f);
        for (int i = 0, n = m.some(8, 4); i < n; i++) {
            float a = i * TAU / n + t * 0.035f, rr = r * 0.72f, up = pop((t - i) / 8f), hop = 0.18f * Math.abs(sin(t * 0.22f + i * 1.7f));
            float near = 0.25f + 0.75f * smooth((len(cos(a) * rr - m.eye(0), 0, sin(a) * rr - m.eye(2)) - 1.3f) / 2.6f);
            bit(m, i % 2 == 0 ? CANDY : CANDY_B, cos(a) * rr, (0.62f * up + hop) * near, sin(a) * rr, 0.034f * up * fade * near, t * 0.09f + i, 0, 0.18f * sin(t * 0.17f + i));
            glint(m, cos(a) * rr, (1.3f + hop) * near, sin(a) * rr, 0.22f * near * fade * Math.abs(sin(t * 0.3f + i)), i % 2 == 0 ? PINK : SKYB);
        }
        for (int k = 0; k < 6; k++) {
            float at = clamp(t / 16f), a = k / 6f;
            thread(m, 0, 0.06f + (k % 3) * 0.08f, 0, r * (0.45f + 0.09f * (k % 3)), 0.1f, 1, a + t * 0.02f * (k % 2 == 0 ? 1 : -1), a + t * 0.02f * (k % 2 == 0 ? 1 : -1) + 0.28f * at, 0.13f, k % 2 == 0 ? PINK : SKYB, fade);
        }
        for (int i = 0, n = m.some(6, 3); i < n; i++) { float u = frac((t - i * 4) / 26f); if (t < i * 4) continue; float a = i * 2.39996f, rr = 1.6f + (i % 3) * 0.5f; bit(m, HEART, cos(a) * rr, 0.5f + 1.6f * u, sin(a) * rr, 0.028f * sin(PI * u) * fade, -a - PI / 2 + 0.4f * sin(t * 0.2f + i), 0, 0); }
        for (int i = 0, n = m.some(10, 4); i < n; i++) { float u = frac(t * 0.03f + rnd(i, 3)), a = i * 2.39996f, rr = 1.2f + (r - 1) * rnd(i, 4); FlowSoft.puff(m, cos(a) * rr, 0.15f + 0.8f * u, sin(a) * rr, 0.18f * sin(PI * u), i % 2 == 0 ? 0xFFF07AAA : 0xFF62B4F0, i % 2 == 0 ? 0xFFFFD4E8 : 0xFFDAF2FF, fade, i, t); }
        float e = t / 10f; if (e < 1) { m.wave(0, 0.06f, 0, 0, 1, 0, r * 1.1f, e, PINK); sparks(m, 0, 1, 0, r, e, 14, 2, WOOL_L, PINK); }
    }

    /** Drowsy Wool Mist: a lilac night of drifting fluff settles under a sleeping crescent moon. */
    private void mist(MagicMesh m, float t, float dur, float r) {
        float fade = 1 - smooth((t - dur + 14) / 14f), come = ease(t / 12f);
        for (int i = 0, n = m.some(20, 9); i < n; i++) {
            float ring = i < n * 0.62f ? 0.82f : 0.4f, a = i * 2.39996f + t * 0.008f * (i % 2 == 0 ? 1 : -1), rr = r * ring * (0.85f + 0.25f * rnd(i, 1)) * come;
            FlowSoft.puff(m, cos(a) * rr, 0.45f + 0.9f * rnd(i, 2) * rnd(i, 2) + 0.1f * sin(t * 0.1f + i), sin(a) * rr, (0.85f + 0.45f * rnd(i, 3)) * come, i % 3 == 0 ? 0xFF7A62B8 : 0xFF9C90C8, i % 3 == 0 ? 0xFFDCCCFF : 0xFFF6F0FF, 0.92f * fade, i, t);
        }
        for (int i = 0, n = m.some(22, 10); i < n; i++) {                                // flakes of wool drifting down
            float u = frac(t * 0.017f + rnd(i, 4)), a = i * 2.39996f, rr = r * (float) Math.sqrt(rnd(i, 5)) * 0.95f;
            bit(m, TUFT, cos(a) * rr + 0.45f * sin(u * 7 + i), 3.3f * (1 - u) + 0.15f, sin(a) * rr + 0.45f * cos(u * 6 + i), (0.03f + 0.022f * rnd(i, 6)) * fade * clamp(u * 6) * come, u * 4 + i, u * 2, u * 3 + i);
        }
        float moon = pop((t - 5) / 10f) * fade;
        if (moon > 0.02f) {
            float y = 4.4f + 0.15f * sin(t * 0.09f);
            bit(m, MOON_FIG, 0, y, 0, 0.16f * moon, (float) Math.atan2(m.eye(0), m.eye(2)), 0, 0.12f * sin(t * 0.06f));
            m.halo(0, y, 0, 0.8f, 2.2f * moon, alpha(0xFFFFE890, 0.45f));
            for (int i = 0; i < 7; i++) { float a = i * TAU / 7 + 0.3f; glint(m, cos(a) * 2.1f, y + 0.7f * sin(i * 2.1f), sin(a) * 2.1f, 0.4f * fade * (0.5f + 0.5f * sin(t * 0.35f + i * 2)), 0xFFFFF0A0); }
        }
        float e = t / 12f; if (e < 1) { m.wave(0, 0.06f, 0, 0, 1, 0, r, e, 0xFFB49CFF); }
    }

    /** Warm Wool Blanket: one great patchwork quilt rises from the ground round everyone and folds inward, its woolly hem on top, a hearth glow inside. */
    private void blanket(MagicMesh m, float t, float dur, float r) {
        float fade = 1 - smooth((t - dur + 12) / 12f), lay = ease(t / 10f), rise = smooth((t - 4) / 16f), snug = 0.05f * sin(t * 0.2f) * smooth((t - 22) / 8f);
        int around = 24;
        for (int row = 0; row < 3; row++) for (int i = 0; i < around; i++) {             // the patches, each a little its own shade, a gap of cream stitches between
            int c = QUILT_COLOURS[(i * 3 + row * 2 + i / 5) % QUILT_COLOURS.length];
            for (int q = 0; q < 4; q++) {
                int a = i + (q & 1), v = row + q / 2;
                float u = (a + ((q & 1) == 0 ? 0.04f : -0.04f)) * TAU / around, f = (v + (q < 2 ? 0.04f : -0.04f)) / 3f;
                m.node(cos(u) * quiltR(f, u, rise, lay, snug, t), quiltY(f, u, rise) * fade + 0.04f, sin(u) * quiltR(f, u, rise, lay, snug, t), 0.3f, 0.3f, blend(0xFF5A1C18, c, 0.55f + 0.45f * f + 0.14f * cos(u)));
            }
            m.net(MOON, false, 2);
        }
        for (int i = 0; i < around; i++) {                                               // the fluffy hem
            float u = (i + 0.5f) * TAU / around;
            FlowSoft.heap(m, cos(u) * quiltR(1, u, rise, lay, snug, t), quiltY(1, u, rise) * fade + 0.07f, sin(u) * quiltR(1, u, rise, lay, snug, t), 0.27f * fade * lay, 0.8f, 0xFFD8C8A8, 0xFFFFFCF0, i);
        }
        for (int i = 0, n = m.some(8, 4); i < n; i++) {                                 // corners of it sent out to the allies
            float a = i * TAU / n, u = ease((t - 6 - i * 0.6f) / 16f); if (u <= 0.02f) continue;
            float rr = mix(2.8f, r * 0.85f, u);
            bit(m, QUILT, cos(a) * rr, 0.14f + 1.5f * sin(PI * u), sin(a) * rr, 0.055f * fade, -a - PI / 2 + (1 - u) * 5, -PI / 2 + 0.8f * sin(PI * u), 0);
        }
        float warm = span(t, 8, 20, dur - 14, dur);
        if (warm > 0.02f) {
            for (int i = 0, n = m.some(12, 5); i < n; i++) { float u = frac(t * 0.022f + rnd(i, 1)), a = i * 2.39996f, rr = 1.2f + 3.6f * rnd(i, 2); glint(m, cos(a) * rr, 0.2f + 2.8f * u, sin(a) * rr, 0.3f * sin(PI * u) * warm, i % 3 == 0 ? GREEN : GOLD); }
            for (int i = 0, n = m.some(8, 4); i < n; i++) { float u = frac((t - 12 - i * 4) / 30f); if (t < 12 + i * 4) continue; float a = i * 2.39996f + 0.7f, rr = 2.0f + (i % 3) * 0.9f; bit(m, HEART, cos(a) * rr, 1.2f + 2.0f * u, sin(a) * rr, 0.055f * sin(PI * u) * warm, -a - PI / 2 + 0.4f * sin(t * 0.2f + i), 0, 0); }
        }
        float e = (t - 2) / 16f; if (e > 0 && e < 1) { m.wave(0, 0.08f, 0, 0, 1, 0, r, e, 0xFFFFB060); puffring(m, 0, 0.3f, 0, 1.5f + (r - 2) * ease(e), 0.75f, 1 - e, 12, t); }
    }
    private static final int[] QUILT_COLOURS = {0xFFD03A3E, 0xFFF08A2A, 0xFFF8CC48, 0xFFFFF0D4, 0xFFEC6C8C, 0xFFB8283C};
    /** Where the quilt stands at the height {@code f} 0..1 of it: first flat on the ground outward, then up and curled in at the top. */
    private static float quiltR(float f, float u, float rise, float lay, float snug, float t) { return (mix(2.0f + 1.5f * f, 2.75f - 0.85f * f * f, rise) + 0.14f * sin(u * 6 + f * 2) * f + snug * f) * (0.35f + 0.65f * lay); }
    private static float quiltY(float f, float u, float rise) { return rise * (1.15f * f - 0.2f * f * f + 0.08f * sin(u * 6) * f); }


    /** Cotton Meadow: a soft white carpet spreads, cotton plants sprout all over it, little sheep graze and healing motes rise. */
    private void meadow(MagicMesh m, float t, float dur, float r) {
        float fade = 1 - smooth((t - dur + 14) / 14f), spread = ease(t / 14f);
        for (int ring = 0; ring < 3; ring++) {                                           // the carpet of fluff
            for (int i = 0; i <= 28; i++) {
                float a = i % 28 * TAU / 28, edge = 1 + 0.06f * sin(a * 7) + 0.04f * sin(a * 3 + 1);
                for (int k = 0; k < 2; k++) {
                    float q = (ring + k) / 3f, rr = r * q * edge * spread;
                    m.node(cos(a) * rr, 0.07f, sin(a) * rr, 0.5f, 0.5f, alpha((ring + k) % 2 == 0 ? 0xFFFFFCF4 : 0xFFF2ECDA, (q > 0.99f ? 0.1f : 0.75f) * fade));
                }
            }
            m.net(SOFT, false, 2);
        }
        for (int i = 0, n = m.some(14, 8); i < n; i++) {                                 // the bolls, sown in a sunflower's turn
            float a = i * 2.39996f, rr = r * (float) Math.sqrt((i + 1.6f) / (n + 1.6f)) * 0.92f, up = pop((t - rr * 1.6f) / 9f) * fade, s = 0.064f + 0.018f * rnd(i, 1);
            bit(m, BOLL, cos(a) * rr, 12 * s * up, sin(a) * rr, s * up, a * 3, 0, 0.14f * sin(t * 0.11f + i));
        }
        puffring(m, 0, 0.18f, 0, r * spread, 0.75f * fade, 0.85f * fade, 18, t * 0.4f);
        for (int i = 0; i < 3; i++) {
            float a = i * TAU / 3 + 0.6f + t * 0.006f, rr = r * 0.55f, up = pop((t - 12 - i * 4) / 8f) * fade;
            float graze = 0.3f + 0.35f * sin(t * 0.14f + i * 2.1f);
            sheep(m, SHEEP, cos(a) * rr, 0, sin(a) * rr, 0.064f * up, -a, t * 0.2f, 0.12f, graze, 0);
        }
        for (int i = 0, n = m.some(16, 7); i < n; i++) {
            float u = frac(t * 0.025f + rnd(i, 2)), a = i * 2.39996f + 1, rr = r * 0.9f * rnd(i, 3), x = cos(a) * rr, z = sin(a) * rr, y = 0.6f + 2.4f * u, g = 0.18f * sin(PI * u) * fade * clamp(t / 10f);
            if (g > 0.01f) { box(m, x, y, z, g * 1.4f, 0, 0, 0, g * 0.45f, 0, 0, 0, g * 0.45f, 0xFF2E9A30, 0xFFB8FF80, 1); box(m, x, y, z, g * 0.45f, 0, 0, 0, g * 1.4f, 0, 0, 0, g * 0.45f, 0xFF2E9A30, 0xFFB8FF80, 1); }     // a green plus
        }
        float pulse = frac(t / 20f); m.wave(0, 0.14f, 0, 0, 1, 0, r, pulse, alpha(GREEN, 0.9f * fade));
    }


    // ------------------------------------------------------------------ bursts
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        FlowSoft.floor = -1;
        switch (spell) {
            case 0 -> boxer(m, t, dur);
            case 2 -> bondage(m, t, dur);
            case 7 -> pof(m, t, dur, p);
            case 9 -> unravel(m, t, dur, p);
            case 17 -> lull(m, t, dur, p);
            default -> { FlowSoft.floor = FlowSoft.AIR; return false; }
        }
        FlowSoft.floor = FlowSoft.AIR;
        return true;
    }

    /** Sleeping Sheep Strike, the blow: a giant sheep heaves up behind the foe, lands a left and a right, and leaves it snoring. */
    private void boxer(MagicMesh m, float t, float dur) {
        float x = 2.7f, rise = pop((t - 9) / 9f), gone = smooth((t - dur + 12) / 9f);
        if (rise > 0.02f && gone < 0.98f) {
            float a = span(t, 15, 19, 20, 20.5f), a2 = span(t, 20, 22, 25, 30), b = span(t, 23, 27, 28, 28.5f), b2 = span(t, 28, 30, 33, 39), doze = smooth((t - 38) / 8f);
            PaintFigure.rest();
            PaintFigure.bend(0, 0.16f * (a2 + b2) - 0.1f * (a + b) + 0.04f * sin(t * 0.4f), -0.42f * a2 + 0.42f * b2, 0);
            PaintFigure.bend(1, 0.5f * doze, 0, 0.35f * doze);
            PaintFigure.bend(2, mix(mix(mix(-0.55f, 0.5f, a), -1.5f, a2), -0.1f, doze), 0, 0.22f * (1 - a2)); PaintFigure.bend(3, mix(mix(-1.5f, -1.9f, a), -0.05f, a2) * (1 - doze), 0, 0);
            PaintFigure.bend(4, mix(mix(mix(-0.55f, 0.5f, b), -1.5f, b2), -0.1f, doze), 0, -0.22f * (1 - b2)); PaintFigure.bend(5, mix(mix(-1.5f, -1.9f, b), -0.05f, b2) * (1 - doze), 0, 0);
            float lunge = 0.45f * Math.max(a2, b2);
            put(m, BOXER, x - lunge, -1 - 4f * (1 - rise) - 1.2f * gone, 0, 0.13f * (1 - 0.6f * gone), -PI / 2, 0.04f);
        }
        float gather = span(t, 0, 5, 20, 30);
        puffring(m, x, -0.55f, 0, 1.25f, 0.85f * (0.5f + 0.5f * clamp(t / 9f)), gather, 11, t);
        if (t < 10) { m.wave(x, -0.95f, 0, 0, 1, 0, 2.6f, t / 10f, WARM); m.wave(0, -0.95f, 0, 0, 1, 0, 1.4f, t / 10f, PINK); tufts(m, x, -0.5f, 0, 2.2f, t / 12f, 8, 3, 0.05f); }
        for (int i = 0; i < 2; i++) {                                                    // the blows land: a star of light and flying wool
            float e = (t - (i == 0 ? 21.5f : 29.5f)) / 7f; if (e <= 0 || e >= 1) continue;
            float z = i == 0 ? 0.3f : -0.3f;
            star(m, -0.3f, 0.8f, z * 2, m.eye(0), m.eye(1) - 0.8f, m.eye(2), 2.1f * pop(e * 3) * (1 - smooth((e - 0.5f) / 0.5f)), i * 0.6f + e, 0xFFE89020, 0xFFFFE860, 0xFFFFFFF0);
            m.wave(0, 0.7f, z, 1, 0, 0, 3.4f, e, WARM); m.wave(0, -0.9f, 0, 0, 1, 0, 3.0f, e, WARM);
            sparks(m, 0, 0.8f, z, 3f, e, 20, 4 + i, WARM, GOLD); tufts(m, 0, 0.6f, z, 2.8f, e, 8, 6 + i, 0.05f);
        }
        for (int i = 0; i < 4; i++) {                                                    // asleep
            float u = (t - 33 - i * 4.5f) / 20f; if (u <= 0 || u >= 1) continue;
            zed(m, -0.2f, 1.6f + 3f * u, (i % 2 == 0 ? 0.7f : -0.6f) * (1 + u), (0.05f + 0.07f * u) * sin(PI * Math.min(1, u * 0.9f + 0.1f)), t, i);
        }
        float e = (t - dur + 12) / 12f; if (e > 0) { tufts(m, x, 0.8f, 0, 3, e, 20, 9, 0.09f); puffring(m, x, 0.3f, 0, 0.5f + 1.6f * ease(e), 1.0f, 1 - e, 9, t); }
    }

    /** Sheep Bondage: two little sheep haul ropes of wool that lash round the foe into a fat cocoon. */
    private void bondage(MagicMesh m, float t, float dur) {
        float fade = 1 - smooth((t - dur + 10) / 10f), wind = smooth((t - 17) / 9f), cinch = 1 + 0.1f * sin(t * 0.55f) * smooth((t - 28) / 4f);
        for (int side = -1; side <= 1; side += 2) {
            float in = pop((t - (side < 0 ? 2 : 4)) / 7f) * fade, lean = span(t, 25, 29, dur - 14, dur - 8), strain = 0.08f * sin(t * 0.8f + side) * lean;
            float sz = side * 3.2f;
            sheep(m, SHEEP, 0, -1, sz + side * strain, 0.095f * in, side < 0 ? 0 : PI, t * 0.9f, 0.35f * lean, -0.2f * lean, -0.3f * lean);
            float thrown = smooth((t - 9 - (side < 0 ? 0 : 1)) / 9f);
            if (thrown > 0.02f && in > 0.02f) {                                              // the rope from the sheep's mouth to the foe
                int n = 12;
                for (int i = 0; i < n; i++) { float f = i / (n - 1f) * thrown; X[i] = 0.1f * sin(f * 9 + t * 0.3f) * (1 - wind); Y[i] = mix(-0.25f, side < 0 ? -0.55f : 0.45f, f) + sin(PI * f) * (0.9f * (1 - wind)) - 0.05f * sin(PI * f); Z[i] = mix(sz - side * 0.6f, side * 0.6f, f); W[i] = 0.13f * fade; }
                stem(m, n, 5, 0xFFB9A88E, 0xFFFFFAEA, 0, 0, t);
            }
        }
        if (wind > 0.02f) {
            for (int k = 0; k < 2; k++) {                                                    // two coils, one wound each way
                int n = 34;
                for (int i = 0; i < n; i++) {
                    float f = i / (n - 1f), a = (k == 0 ? 1 : -1) * f * 3.3f * TAU * 1f + k * PI + t * 0.02f, fat = 0.98f + 0.32f * sin(PI * f);
                    X[i] = cos(a) * fat / cinch; Y[i] = -0.9f + 2.8f * f * wind; Z[i] = sin(a) * fat / cinch; W[i] = (0.25f + 0.05f * k) * (0.5f + 0.5f * sin(PI * clamp(f * 0.9f + 0.05f))) * fade;
                }
                stem(m, n, 5, k == 0 ? 0xFFC4B49C : 0xFFD88AA4, k == 0 ? 0xFFFFFCF0 : 0xFFFFD8E4, 0, 0, t);
            }
            for (int i = 0; i < 7; i++) { float u = pop((t - 22 - i) / 6f), a = i * 2.4f; bit(m, TUFT, cos(a) * 1.2f, -0.75f + 2.45f * i / 6f, sin(a) * 1.2f, 0.085f * u * fade / cinch, a, 0.3f, i); }
            bit(m, PATCH, 0, 2.0f, 0, 0.07f * pop((t - 27) / 7f) * fade, t * 0.04f, 0.1f, 0);
            float bow = pop((t - 24) / 6f) * fade;                                          // the bow that ties it off: two loops and two tails over the foe's head
            for (int side = -1; side <= 1; side += 2) if (bow > 0.03f) { int n = 14;
                for (int i = 0; i < n; i++) { float f = i / (n - 1f), a = f * TAU; X[i] = 0; Y[i] = 2.2f + sin(a) * 0.55f * bow; Z[i] = side * (1 - cos(a)) * 0.75f * bow; W[i] = (0.11f + 0.06f * sin(PI * f)) * bow; }
                stem(m, n, 5, 0xFFC45A80, 0xFFFFC4D8, 0, 0, t);
                for (int i = 0; i < n; i++) { float f = i / (n - 1f); X[i] = 0.1f; Y[i] = 2.2f + (0.7f * f - 1.3f * f * f) * bow; Z[i] = side * (0.2f + 1.5f * f) * bow; W[i] = 0.12f * (1 - 0.6f * f) * bow; }
                stem(m, n, 5, 0xFFC45A80, 0xFFFFC4D8, 0, 0, t); }
        }
        float e = (t - 22) / 10f; if (e > 0 && e < 1) { m.wave(0, -0.9f, 0, 0, 1, 0, 2.8f, e, PINK); m.wave(0, 0.2f, 0, 0, 1, 0, 2.0f, e, WARM); sparks(m, 0, 0.3f, 0, 2.4f, e, 18, 3, WOOL_L, PINK); }
        float cute = span(t, 29, 33, dur - 14, dur - 8);
        for (int i = 0; i < 3; i++) { float u = frac((t - 30) / 26f + i / 3f); if (t > 30 && cute > 0.02f) bit(m, HEART, 0.2f * sin(u * 6 + i), 1.8f + 1.2f * u, (i - 1) * 0.5f, 0.032f * sin(PI * u) * cute, -PI / 2 + sin(t * 0.1f + i), 0, 0); }
        float end = (t - dur + 10) / 10f; if (end > 0) { tufts(m, 0, 0.2f, 0, 2.6f, end, 18, 8, 0.07f); puffring(m, 0, 0.1f, 0, 0.6f + end, 0.75f, 1 - end, 8, t); }
    }

    /** Cotton Ball Toss, the hit: the fist bursts into a great POF of wool. */
    private void pof(MagicMesh m, float t, float dur, float p) {
        float e = t / dur, R = 1.9f * p;
        float punch = 1 - smooth((t - 2) / 4f);
        if (punch > 0.02f) bit(m, FIST, -0.2f, 0.1f, 0, 0.09f * p * punch * (1 + 0.2f * t), PI / 2, 0, t * 0.3f);
        star(m, -0.3f, 0.4f, 0, m.eye(0), m.eye(1) - 0.4f, m.eye(2), R * 1.15f * pop(t / 4f) * (1 - smooth((t - 6) / 5f)), 0.3f + e * 0.6f, 0xFFF09840, 0xFFFFE890, 0xFFFFFFF4);
        float o = ease(clamp(e * 1.4f)), left = 1 - smooth((e - 0.55f) / 0.45f);
        for (int i = 0, n = m.some(12, 7); i < n; i++) {
            float a = i * TAU / n, up = 0.55f + 0.95f * o * (0.4f + 0.6f * rnd(i, 3));
            FlowSoft.puff(m, cos(a) * R * 0.85f * o, sin(a * 2) * 0.3f + up * o, sin(a) * R * 0.85f * o, R * 0.34f * (0.6f + 0.4f * o), WOOL_D, WOOL_L, left, i, t);
        }
        FlowSoft.puff(m, 0, 0.4f + o, 0, R * 0.55f * o, WOOL_D, WOOL_L, left, 30, t); FlowSoft.puff(m, 0, 0.2f + 2.1f * o, 0, R * 0.34f * o, WOOL_D, WOOL_L, left, 31, t);
        tufts(m, 0, 0.3f, 0, R * 1.6f, e, 20, 5, 0.062f * p);
        m.wave(0, -0.9f, 0, 0, 1, 0, R * 1.4f, e, WARM); m.wave(0, 0.2f, 0, 1, 0, 0, R * 1.2f, clamp(e * 1.6f), PINK); sparks(m, 0, 0.4f, 0, R * 1.3f, e, 16, 2, WOOL_L, GOLD);
    }

    /** Wool Volley, the hit: the ball unwinds in loops that whip round the foe. */
    private void unravel(MagicMesh m, float t, float dur, float p) {
        float e = t / dur, o = ease(clamp(e * 1.6f)), left = 1 - smooth((e - 0.6f) / 0.4f);
        for (int k = 0; k < 4; k++) {
            int n = Math.max(8, m.some(20, 8)); float tilt = k * 0.8f + 0.4f;
            for (int i = 0; i <= n; i++) {
                float f = i / (float) n, a = f * TAU * 0.85f + k * 1.6f + e * (k % 2 == 0 ? 5 : -5), rr = p * (0.45f + 0.75f * o);
                m.point(cos(a) * rr, sin(a) * rr * sin(tilt) * 0.8f + (k - 1.5f) * 0.18f, sin(a) * rr * cos(tilt), 0.17f * p * sin(PI * f) + 0.012f, alpha(k % 2 == 0 ? PINK : SKYB, left));
            }
            m.ribbon(RIBBON, false, 3, 0);
        }
        for (int k = 0; k < 2; k++) { int n = Math.max(12, m.some(32, 12));
            for (int i = 0; i <= n; i++) { float f = i / (float) n, a = f * 2.6f * TAU + k * PI + t * 0.35f, rr = p * (1.15f - 0.65f * f); m.point(cos(a) * rr, -0.9f + 3.6f * o * f, sin(a) * rr, (k == 0 ? 0.13f : 0.09f) * p * left + 0.008f, alpha(k == 0 ? PINK : SKYB, left)); }
            m.ribbon(RIBBON, false, 3, 0); }
        bit(m, YARN, 0, -0.6f + 3.7f * o - 0.7f * e * e, 0, 0.11f * p * (1 - e * e) * ease(t / 2f), t * 0.6f, t * 0.8f, t * 0.4f);
        for (int i = 0, n = m.some(6, 3); i < n; i++) { float a = i * TAU / 6; FlowSoft.puff(m, cos(a) * o * p, 0.2f + 0.5f * o, sin(a) * o * p, 0.4f * p, WOOL_D, WOOL_L, left, i, t); }
        sparks(m, 0, 0.3f, 0, 1.8f * p, e, 10, 3, WOOL_L, PINK); m.wave(0, -0.9f, 0, 0, 1, 0, 1.8f * p, e, PINK);
    }

    /** Sleepy Sheep Parade, the hit: a soft heap, a tower of great Z's and a ring of counting stars over the foe's head. */
    private void lull(MagicMesh m, float t, float dur, float p) {
        float e = t / dur, o = ease(clamp(e * 2.5f)), left = 1 - smooth((e - 0.65f) / 0.35f);
        for (int i = 0, n = m.some(8, 5); i < n; i++) { float a = i * TAU / n; FlowSoft.puff(m, cos(a) * o * p * 1.2f, -0.35f + 0.3f * o, sin(a) * o * p * 1.2f, 0.85f * p, 0xFF8470C0, 0xFFF0E8FF, left, i, t); }
        for (int i = 0; i < 4; i++) {
            float u = clamp(e * 1.6f - i * 0.16f), a = i * 1.9f + t * 0.22f;
            if (u > 0 && u < 1) zed(m, cos(a) * 0.5f, 1.6f + 3.3f * u, sin(a) * 0.5f + (i % 2 == 0 ? 0.55f : -0.55f), (0.07f + 0.05f * u) * p * sin(PI * Math.min(1, u * 0.8f + 0.2f)), t, i);
        }
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + t * 0.25f; star(m, cos(a) * 1.55f * p * o, 2.0f + 0.25f * sin(a * 2), sin(a) * 1.55f * p * o, -1, 0, 0, 0.45f * p * left * clamp(t / 3f), t * 0.2f, 0xFF8A50D0, 0xFFFFE458, 0xFFFFFFE0); }
        tufts(m, 0, 0.4f, 0, 2.6f * p, e, 10, 6, 0.065f); m.wave(0, -0.9f, 0, 0, 1, 0, 2.2f * p, e, 0xFFC0A8FF); m.wave(0, 0.4f, 0, 1, 0, 0, 2.0f * p, clamp(e * 1.8f), 0xFFC0A8FF);
    }
}
