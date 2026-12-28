package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Bone Magic, one drawing for each spell: blocky white bones that grow, branch and end in points, ribs that close, and Zenon's sword that cuts space. Pale bone with grey violet shade, eerie, never wet. */
final class BoneSpells extends MagicArt {
    private static final String[] PAGES = {"bone_spear", "bone_armor", "ossuary", "rib_cage", "bone_rain", "demon_sword_dainsleif", "spatial_rupture", "bone_sprout", "bone_blade", "branching_bone",
            "bone_thicket", "bone_extension", "bone_wall", "splinter_burst", "bone_regrowth", "bone_forest", "bone_cage", "thousand_bone_grave"};
    private static final int BULLETS = 0, ARMOUR = 1, FANGS = 2, RIBS = 3, RAIN = 4, SWORD_ = 5, RUPTURE = 6, SPROUT = 7, BLADE = 8, BRANCH = 9, THICKET = 10, EXTEND = 11, WALL = 12, SPLINTER = 13, REGROW = 14, FOREST = 15, CAGE = 16, GRAVE = 17;
    private static final int BONE = 0xFFF4F1E6, SHADE = 0xFF6F6C7C, DARK = 0xFF2A2634, WHITE = 0xFFFFFFFF, DUST = 0xFF8A8078, PALE = 0xFFE6E0D2, DIRT = 0xFF221C1A, CLOD = 0xFF6E5C4C,
            VOID = 0xFF12061F, DEEP = 0xFF3A1C78, VIOLET = 0xFFA880FF, LILAC = 0xFFE9DCFF, WARM = 0xFFFFE6A0;
    private static final int KIT = NAMES.length - 1;
    private static final PaintFigure SPIKE = new PaintFigure("bone_spike", KIT), LONG = new PaintFigure("bone_long", KIT), FORK = new PaintFigure("bone_fork", KIT), RIB = new PaintFigure("bone_rib", KIT),
            VERT = new PaintFigure("bone_vert", KIT), SKULL = new PaintFigure("bone_skull", KIT), SWORD = new PaintFigure("bone_sword", KIT), DRILL = new PaintFigure("bone_drill", KIT),
            SEG = new PaintFigure("bone_seg", KIT), POINT = new PaintFigure("bone_point", KIT);

    @Override String[] pages() { return PAGES; }

    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        if (spell == BULLETS) bullets(m, t, dur, len);
        else if (spell == RIBS) ribCage(m, t, dur, len);
        else if (spell == SWORD_) dainsleif(m, t, dur);
        else if (spell == RUPTURE) rupture(m, t, dur, len);
        else if (spell == BLADE) blade(m, t, dur, len);
        else if (spell == BRANCH) branching(m, t, dur, len);
        else if (spell == EXTEND) extending(m, t, dur, len);
        else return false;
        return true;
    }

    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        if (spell == ARMOUR) armour(m, t, dur);
        else if (spell == FANGS) fangs(m, t, dur, r);
        else if (spell == RAIN) rain(m, t, dur, r);
        else if (spell == SPROUT) sprouts(m, t, dur, r);
        else if (spell == THICKET) thicket(m, t, dur, r);
        else if (spell == WALL) wall(m, t, dur);
        else if (spell == REGROW) regrowth(m, t, dur);
        else if (spell == FOREST) forest(m, t, dur, r);
        else if (spell == CAGE) cage(m, t, dur, r);
        else if (spell == GRAVE) grave(m, t, dur, r);
        else return false;
        return true;
    }

    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        if (spell == BULLETS) bored(m, t, dur, p);
        else if (spell == RUPTURE) shattered(m, t, dur, p);
        else if (spell == BRANCH) antler(m, t, dur, p);
        else if (spell == SPLINTER) splinters(m, t, dur, p);
        else return false;
        return true;
    }

    // ------------------------------------------------------------------ shared pieces
    /** A figure whose up is turned along d; {@code roll} turns it round its own length; only what is between {@code from} and {@code to} over y. */
    private static void put(MagicMesh m, PaintFigure f, float x, float y, float z, float dx, float dy, float dz, float size, float roll, float from) {
        float l = len(dx, dy, dz); if (size < 0.0015f || l < 1e-5f) return;
        PaintFigure.rest(); PaintFigure.bend(0, 0, roll, 0);
        f.draw(m, x, y, z, size, (float) Math.atan2(dx, dz), (float) Math.acos(Math.max(-1, Math.min(1, dy / l))), from, 99, 0.04f, 0xFFFFFFFF);
    }

    /** A fang that slides up out of the ground at y along d: {@code l} long, {@code g} 0..1 how far it is out. */
    private static void erupt(MagicMesh m, PaintFigure f, float tall, float x, float y, float z, float dx, float dy, float dz, float l, float g, float roll) {
        if (g < 0.03f) return;
        float n = Math.max(1e-4f, len(dx, dy, dz)), back = (1 - Math.min(1, g)) * l / n, oy = y - dy * back - 0.05f * l;
        put(m, f, x - dx * back, oy, z - dz * back, dx, dy, dz, l / tall, roll, y - oy - 0.03f);
    }

    /** A long jointed bone from a to b over the bow s: three lengths with knuckles and a point. {@code g} 0..1 how far it has grown out of a. */
    private static void reach(MagicMesh m, float ax, float ay, float az, float bx, float by, float bz, float sx, float sy, float sz, float g, float roll) {
        if (g < 0.04f) return; g = Math.min(1, g);
        float px = ax, py = ay, pz = az;
        for (int i = 1; i <= 4; i++) {
            float u = (i == 4 ? 1 : i * 0.22f) * g, b = 4 * u * (1 - u), x = mix(ax, bx, u) + sx * b, y = mix(ay, by, u) + sy * b, z = mix(az, bz, u) + sz * b, l = len(x - px, y - py, z - pz);
            put(m, i == 4 ? POINT : SEG, px, py, pz, x - px, y - py, z - pz, l / (i == 4 ? 21 : 31), roll + i * 1.3f, -99);
            px = x; py = y; pz = z;
        }
    }

    /** Ground broken open: cracks and clods thrown up, from the moment {@code from}. */
    private static void dig(MagicMesh m, float x, float y, float z, float r, float t, float from, int salt, float left) {
        float u = t - from; if (u < 0 || left < 0.04f) return;
        m.sign(CRACK, false, x, y + 0.03f, z, 0, 1, 0, r * ease(u / 3), salt * 1.7f, alpha(DIRT, left));
        float e = u / 12; if (e >= 1) return;
        for (int i = 0, n = m.some(5, 2); i < n; i++) { float a = i * 1.26f + salt, v = r * (0.4f + 0.7f * rnd(i, salt)) * (0.3f + e), h = r * ((1.6f + rnd(i, salt + 3)) * e - 2.2f * e * e); stone(m, x + cos(a) * v, y + Math.max(0.04f, h), z + sin(a) * v, r * (0.09f + 0.07f * rnd(i, salt + 5)) * (1 - e * e), a + u * 0.4f, u * 0.3f + i, DIRT, CLOD); }
    }

    /** Sharp chips of bone that spring from a point and fall; {@code e} 0..1. */
    private static void chips(MagicMesh m, float x, float y, float z, float reach, float e, int many, int salt) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, n = m.some(many, many / 3 + 1); i < n; i++) {
            float d = reach * ease(e) * (0.45f + 0.65f * rnd(i, salt)), dx = way(i, n, 0), dy = way(i, n, 1), dz = way(i, n, 2), s = reach * 0.11f * (0.6f + rnd(i, salt + 1)) * (1 - e * e), a = i * 2.1f + e * 7;
            point3(m, x + dx * d, y + dy * d + 0.35f * reach * e - reach * e * e, z + dz * d, s * 2 * cos(a), s * 2 * sin(a), s * sin(a * 0.7f), s * 0.55f, s * 0.6f, 0.3f, 0.7f, 4, a, SHADE, BONE, 1);
        }
    }

    /** Bone dust: low soft puffs that spread and thin. */
    private static void dust(MagicMesh m, float x, float y, float z, float r, float e, int many, float t) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, n = m.some(many, many / 2); i < n; i++) { float a = i * TAU / n + 0.3f, d = r * (0.35f + 0.65f * ease(e)); FlowSoft.puff(m, x + cos(a) * d, y + 0.15f * r * e, z + sin(a) * d, r * (0.22f + 0.2f * e), DUST, PALE, 0.55f * (1 - e) * smooth(e * 8), i, t); }
    }

    /** A wire cube of space: twelve thin edges. */
    private static void cube(MagicMesh m, float x, float y, float z, float h, float turn, float bar, int argb) {
        if (h < 0.03f || argb >>> 24 < 8) return;
        float a = cos(turn) * h, b = sin(turn) * h;
        for (int k = 0; k < 4; k++) {
            float px = k == 0 ? a - b : k == 1 ? -a - b : k == 2 ? b - a : a + b, pz = k == 0 ? a + b : k == 1 ? a - b : k == 2 ? -a - b : b - a;
            float qx = -pz, qz = px;
            line(m, x + px, y - h, z + pz, x + qx, y - h, z + qz, bar, argb); line(m, x + px, y + h, z + pz, x + qx, y + h, z + qz, bar, argb); line(m, x + px, y - h, z + pz, x + px, y + h, z + pz, bar, argb);
        }
    }

    /** One hard line of violet light with a dark sleeve, so that it shows before the sky. */
    private static void line(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float half, int argb) {
        m.point(x0, y0, z0, half * 2.2f, alpha(DEEP, (argb >>> 24) / 255f)); m.point(x1, y1, z1, half * 2.2f, alpha(DEEP, (argb >>> 24) / 255f)); m.ribbon(SOFT, false, 0, 0.5f);
        m.point(x0, y0, z0, half, argb); m.point(x1, y1, z1, half, argb); m.ribbon(RIBBON, false, 0, 0.5f);
    }

    /** A square frame of space standing across x. */
    private static void frame(MagicMesh m, float x, float y, float z, float h, float turn, float bar, float left) {
        if (left < 0.04f || h < 0.05f) return;
        for (int k = 0; k < 4; k++) { float a = turn + k * PI / 2, b = a + PI / 2; line(m, x, y + sin(a) * h, z + cos(a) * h, x, y + sin(b) * h, z + cos(b) * h, bar, alpha(k % 2 == 0 ? LILAC : VIOLET, left)); }
    }

    private static float out(float t, float dur, float ticks) { return 1 - smooth((t - dur + ticks) / ticks); }

    // ------------------------------------------------------------------ the spells
    /** Bone Bullets: a wide crown of teeth opens before him; five great spinning fragments leave its rim one after another and close in on the mark, each on a corkscrew. */
    private static void bullets(MagicMesh m, float t, float dur, float len) {
        float open = ease(t / 3) * (1 - smooth((t - 14) / 7));
        if (open > 0.03f) {
            m.sign(SOFT, false, 1.7f, 0, 0, 1, 0, 0, 0.8f * open, 0, alpha(DARK, 0.4f));
            for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = i * TAU / n + t * 0.12f, c = cos(a), s = sin(a), r = 1.0f + 0.8f * open; put(m, POINT, 1.8f, c * r, s * r, 0.45f, c, s, open * 1.25f / 21, a, -99); }
            m.wave(1.9f, 0, 0, 1, 0, 0, 3.0f, t / 9, alpha(BONE, 0.9f));
        }
        for (int k = 0; k < 5; k++) {
            float u = t - 1 - 2 * k; if (u < 0) continue;
            float x = 1.8f + 2.6f * u, a = k * TAU / 5 + 0.9f, q = mix(2.3f, 1.8f, clamp(x / len)), y = cos(a) * q * 0.8f, z = sin(a) * q, late = Math.max(0, x - len) / 34;
            if (late >= 1) continue;
            float head = x;
            if (x >= len) { chips(m, len, y, z, 2.6f, late * 2.5f, 8, k); m.light(len, y, z, 1.4f, BONE, clamp(1 - late * 6)); x = len; }
            else put(m, DRILL, x, y, z, 1, 0, 0, (3.8f + 2.0f * x / len) / 27, u * 1.5f + k, -99);
            float back = Math.max(1.6f, head - 15); if (x - back < 0.4f) continue;
            for (int o = 0; o < 2; o++) {
                for (int i = 0; i <= 12; i++) { float f = i / 12f, xx = mix(back, x - 0.8f, f), g = xx * 2.2f - t * 1.1f + o * PI + k, qq = mix(2.3f, 1.8f, clamp(xx / len)); m.point(xx, cos(a) * qq * 0.8f + cos(g) * 0.5f, sin(a) * qq + sin(g) * 0.5f, (0.3f + 0.18f * xx / len) * f, alpha(o == 0 ? BONE : SHADE, (0.3f + 0.7f * f) * (1 - late))); }
                m.ribbon(RIBBON, false, 0, 0.5f);
            }
            float qb = mix(2.3f, 1.8f, clamp(back / len)); m.streak(SOFT, true, back, cos(a) * qb * 0.8f, sin(a) * qb, x - back, y - cos(a) * qb * 0.8f, z - sin(a) * qb, 0.35f, alpha(PALE, 0), alpha(PALE, 0.55f * (1 - late)));
        }
    }

    /** Where bone bullets strike: three bore in flat from the sides and a great one drives down from above, spinning, inside a corkscrew of chips. */
    private static void bored(MagicMesh m, float t, float dur, float p) {
        float e = t / dur, left = out(t, dur, 4), in = ease(t / 4);
        for (int i = 0; i < 3; i++) { float a = i * TAU / 3 + 0.5f, c = cos(a), s = sin(a), d = p * (2.3f - 1.2f * in); put(m, DRILL, c * d, 0.1f * p, s * d, -c, -0.1f, -s, p * left / 14, t * 1.6f + i, -99); }
        put(m, DRILL, 0, p * (3.9f - 2.6f * in), 0, 0, -1, 0, p * left / 8, t * 1.9f, -99);
        chips(m, 0, 0.1f, 0, 2.8f * p, e, 20, 3);
        for (int o = 0; o < 2; o++) {
            for (int i = 0; i <= 18; i++) { float f = i / 18f, a = f * 11 - t * 1.2f + o * PI, r = p * (0.35f + 1.0f * f); m.point(cos(a) * r, p * (0.1f + 3.6f * f), sin(a) * r, 0.14f * p * sin(PI * Math.min(1, f + 0.05f)), alpha(o == 0 ? BONE : SHADE, left)); }
            m.ribbon(RIBBON, false, 0, 0.5f);
        }
        m.light(0, 0, 0, 1.6f * p, BONE, clamp(1 - e * 3));
        m.sprite(SPARK, true, 0, 0.2f * p, 0, 2.0f * p * (1 - e), t * 0.4f, alpha(WHITE, clamp(1 - e * 2)));
    }

    /** Bone Armor: fangs break out of the ground round him, great ribs rise into a shell and turn slowly; knuckled plates ride inside and the shell jabs outward. */
    private static void armour(MagicMesh m, float t, float dur) {
        float end = out(t, dur, 12), g = ease((t - 2) / 10) * end;
        dig(m, 0, 0, 0, 1.6f, t, 0, 2, out(t, 40, 14));
        for (int i = 0, n = m.some(8, 5); i < n; i++) { float a = i * TAU / n + 0.2f, c = cos(a), s = sin(a); erupt(m, SPIKE, 34, c * 1.7f, 0, s * 1.7f, c * 0.45f, 1, s * 0.45f, 1.25f, ease(t / 4) * out(t, 22, 8), a); }
        dust(m, 0, 0.1f, 0, 1.8f, t / 14, 8, t);
        for (int i = 0, n = m.some(6, 5); i < n; i++) {
            float a = i * TAU / n + t * 0.025f, c = cos(a), s = sin(a), breath = 1 + 0.02f * sin(t * 0.18f + i), q = 1.45f * breath, size = 0.046f, sink = (1 - g) * 1.5f + 0.42f * smooth((t - 24) / 14);
            put2(m, RIB, c * q, -sink, s * q, (float) Math.atan2(-c, -s), 0, size, sink);
            float jab = span(frac((t + i * 4) / 26f) * 26, 0, 2, 4, 8); if (t > 14 && jab > 0.03f) put(m, POINT, c * 1.5f, 0.75f, s * 1.5f, c, 0.1f, s, jab * end * 0.95f / 21, a, -99);
        }
        for (int i = 0, n = m.some(6, 4); i < n; i++) { float a = (i + 0.5f) * TAU / n - t * 0.04f, c = cos(a), s = sin(a), y = 0.95f + 0.08f * sin(t * 0.13f + i * 2); put2(m, VERT, c * 0.66f * g, y * g, s * 0.66f * g, (float) Math.atan2(-c, -s), 0, 0.028f * g, -99); }
        float on = span(t, 8, 12, 16, 24); if (on > 0.02f) m.wave(0, 0.06f, 0, 0, 1, 0, 2.4f, (t - 8) / 16, alpha(BONE, on));
        if (t > dur - 12) chips(m, 0, 0.9f, 0, 2.2f, (t - dur + 12) / 12, 18, 7);
    }

    /** A figure upright, its front turned by yaw, tipped by {@code tip}; what is under y + from is not there. */
    private static void put2(MagicMesh m, PaintFigure f, float x, float y, float z, float yaw, float tip, float size, float from) {
        if (size < 0.0015f) return;
        PaintFigure.rest(); f.draw(m, x, y, z, size, yaw, tip, from, 99, 0.04f, 0xFFFFFFFF);
    }

    /** Eternal Fangs: three waves of long jointed bones burst out of the body in every direction, the same ways the server throws them, with a hail of splinters. */
    private static void fangs(MagicMesh m, float t, float dur, float r) {
        int n = m.some(15, 11); float keep = out(t, dur, 8);
        for (int k = 0; k < n; k++) {
            int i = k * 24 / n; float born = (k * 3 / n) * 6, u = t - born; if (u < 0) continue;
            float tt = (i + 0.5f) / 24, dy = 0.04f + 0.8f * tt, flat = (float) Math.sqrt(1 - dy * dy), a = i * 2.399963f, dx = cos(a) * flat, dz = sin(a) * flat;
            float l = r * (0.7f + 0.3f * ((i * 7) % 5) / 4f), g = ease(u / 4.5f) * (1 - 0.75f * smooth((u - 15) / 8)) * keep, low = dx < -0.3f ? 0.3f : dx < 0.3f ? 0.85f : 1.4f, high = 0.7f + 1.1f * rnd(i, 4), side = (rnd(i, 5) - 0.5f) * 0.18f * l;
            reach(m, dx * 1.4f, 0.35f, dz * 1.4f, dx * l, 0.15f + 2.4f * dy * low, dz * l, -dz * side, high * low, dx * side, g, i);
        }
        for (int w = 0; w < 3; w++) {
            float u = t - w * 6; if (u < 0 || u > 11) continue;
            float e = u / 11;
            for (int i = 0, c = m.some(10, 5); i < c; i++) { float a = i * 2.39996f + w * 2, dy = 0.06f + 0.5f * rnd(i, w), d = 0.6f + r * ease(e) * (0.6f + 0.4f * rnd(i, w + 9)), l = 0.9f * (1 - e * e); point3(m, cos(a) * d, 0.6f + dy * d * 0.2f, sin(a) * d, cos(a) * l, dy * l * 0.2f, sin(a) * l, 0.12f * (1 - e), 0.1f, 0.3f, 1, 4, a, SHADE, BONE, 1); }
            m.wave(0, 0.08f, 0, 0, 1, 0, r, e, alpha(BONE, 0.75f));
            for (int i = 0, c = m.some(6, 4); i < c; i++) { float a = i * TAU / c + w * 0.55f, q = r * (0.35f + 0.27f * w), x = cos(a) * q, z = sin(a) * q, gi = ease((u - 1) / 3) * (1 - smooth((u - 7) / 4)); erupt(m, SPIKE, 34, x, 0, z, cos(a) * 0.5f, 1, sin(a) * 0.5f, 1.6f + 0.5f * w, gi, a); }
            m.light(0, 0.3f, 0, 1.6f, BONE, 0.8f * clamp(1 - u / 4));
        }
        m.sign(CRACK, false, 0, 0.03f, 0, 0, 1, 0, 3.2f * ease(t / 4), 0.7f, alpha(DIRT, keep));
    }

    /** Rib Cage: spikes race along the ground on both sides to the foe and a great cage grows round him: ribs close from a back bone, a skull looks down. */
    private static void ribCage(MagicMesh m, float t, float dur, float len) {
        float end = out(t, dur, 9), g = ease((t - 3) / 7) * end, shut = ease((t - 6) / 6) - 0.25f * smooth((t - dur + 9) / 9), y0 = -1;
        for (int i = 0, n = m.some(6, 4); i < n; i++) {
            float f = (i + 0.5f) / n, x = mix(1.8f, len - 1.6f, f), w = span(t, f * 4, f * 4 + 2, 12 + f * 4, 18 + f * 4); if (w < 0.05f) continue;
            float y = mix(-1.45f, y0, f);
            for (int s = -1; s <= 1; s += 2) erupt(m, POINT, 21, x, y, s * (0.7f + 0.9f * f), 0.3f, 1, s * 0.5f, 0.7f + 0.9f * f, w, i + s);
            dig(m, x, y, 0, 0.8f, t, f * 4, i + 3, w);
        }
        dig(m, len, y0, 0, 2.6f, t, 3, 9, end);
        if (g < 0.02f) return;
        float back = len + 0.85f;
        for (int i = 0; i < 6; i++) put2(m, VERT, back, y0 + 0.2f + 0.6f * i * g, 0, -PI / 2, 0, (0.086f - 0.003f * i) * g, -99);
        for (int i = 0; i < 4; i++) for (int s = -1; s <= 1; s += 2) {
            float y = y0 + 0.8f + 0.8f * i, gi = ease((t - 3 - i) / 7) * end, swing = (1 - clamp(shut)) * 0.85f * s;
            PaintFigure.rest(); PaintFigure.bend(0, 0, 0, -s * PI / 2);
            RIB.draw(m, back, y, s * 0.45f, (0.092f - 0.006f * i) * gi, -PI / 2 - swing, 0.38f, -99, 99, 0.04f, 0xFFFFFFFF);
        }
        for (int s = -1; s <= 1; s += 2) erupt(m, FORK, 34, len - 0.1f, y0, s * 2.9f, -0.1f, 1, s * 0.3f, 4.4f, g, s * 1.3f);
        float sk = ease((t - 9) / 5) * end; put2(m, SKULL, back - 0.15f, y0 + 4.5f + 0.05f * sin(t * 0.2f), 0, -PI / 2, 0.22f, 0.07f * sk, -99);
        for (int i = 0, n = m.some(8, 5); i < n; i++) { float a = i * TAU / n + 0.4f, c = cos(a), s = sin(a); erupt(m, POINT, 21, len + c * 1.8f, y0, s * 1.8f, -c * 0.25f, 1, -s * 0.25f, 0.9f + 0.4f * rnd(i, 2), ease((t - 5 - i * 0.3f) / 4) * end, a); }
        float snap = span(t, 11, 12, 13, 22); if (snap > 0.02f) { m.wave(len, y0 + 0.1f, 0, 0, 1, 0, 3.4f, (t - 11) / 11, alpha(BONE, snap)); chips(m, len - 0.6f, 0.4f, 0, 2.4f, (t - 11) / 11, 10, 5); }
        if (t > dur - 9) chips(m, len, 0.4f, 0, 2.6f, (t - dur + 9) / 9, 14, 8);
    }

    /** Bone Rain: a turning wheel of bones gathers in the sky and drops fangs that stick in the ground, over and over. */
    private static void rain(MagicMesh m, float t, float dur, float r) {
        float end = out(t, dur, 8), open = ease(t / 8) * end, top = 7.5f;
        for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = i * TAU / n + t * 0.05f, c = cos(a), s = sin(a), q = r * 0.55f * open; FlowSoft.puff(m, c * q, top + 0.5f, s * q, 1.25f * open, DARK, DUST, 0.6f, i, t); put(m, LONG, c * q, top, s * q, -s, 0.12f * sin(a * 3), c, 1.7f * open / 33, a, -99); }
        for (int i = 0, n = m.some(30, 12); i < n; i++) {
            float age = t - 2 - i * 14f / n; if (age < 0) continue;
            int round = (int) (age / 14), seed = i + round * 37; if (t - age % 14 + 9 > dur) continue;
            float u = age % 14, a = rnd(seed, 1) * TAU, q = r * (float) Math.sqrt(rnd(seed, 2)) * 0.96f, x = cos(a) * q, z = sin(a) * q, l = (i % 3 == 0 ? 2.7f : 1.9f);
            float lx = (rnd(seed, 3) - 0.5f) * 0.35f, lz = (rnd(seed, 4) - 0.5f) * 0.35f, fall = clamp(u / 6), y = top * (1 - fall * fall), tall = i % 3 == 0 ? 34 : 21; PaintFigure f = i % 3 == 0 ? SPIKE : POINT;
            float sink = smooth((u - 10) / 4) * l * 0.7f, stick = fall >= 1 ? l * 0.35f + sink : 0, oy = y + l - stick;
            put(m, f, x - lx * (y + l), oy, z - lz * (y + l), lx, -1, lz, l / tall, seed, -99 + (fall >= 1 ? 99 - oy + 0.02f : 0));
            if (fall < 1) m.streak(SOFT, false, x - lx * (y + 2), y + l * 0.7f, z - lz * (y + 2), -lx * 2.2f, 2.2f, -lz * 2.2f, 0.16f, alpha(WHITE, 0.6f), alpha(WHITE, 0));
            else { float e = (u - 6) / 7; if (e < 1) { m.sign(CRACK, false, x, 0.04f, z, 0, 1, 0, 0.75f, seed, alpha(DIRT, 1 - e)); if (i % 2 == 0) { chips(m, x, 0.15f, z, 0.9f, e * 1.6f, 5, seed); m.wave(x, 0.08f, z, 0, 1, 0, 0.9f, e * 1.5f, alpha(BONE, 0.7f)); } } }
        }
        for (int i = 0, n = m.some(12, 8); i < n; i++) { float a = i * TAU / n, c = cos(a), s = sin(a); erupt(m, POINT, 21, c * r, 0, s * r, -c * 0.3f, 1, -s * 0.3f, 0.6f, open, a); }
    }

    /** Demon Sword Dainsleif (the sword itself is a prop): three giant cuts, one falling to the left, one to the right, one level; where it passes space is torn open and cubes of it shear off. */
    private static void dainsleif(MagicMesh m, float t, float dur) {
        float start = span(t, 0, 2, 4, 8);
        frame(m, 1.9f, -0.1f, 0, 1.25f * ease(t / 3), t * 0.18f, 0.035f, start); frame(m, 1.9f, -0.1f, 0, 0.8f * ease(t / 3), -t * 0.27f, 0.028f, start);
        for (int k = 0; k < 3; k++) {
            float u = t - 3 - 6 * k; if (u < -1 || u > 11) continue;
            float tilt = k == 0 ? 0.95f : k == 1 ? -0.95f : 0.28f, pitch = k == 0 ? 0.55f : k == 1 ? -0.45f : 0.75f, sweep = smooth((u + 1) / 4), left = 1 - smooth((u - 5) / 6), from = 1.05f, to = from - 2.1f * sweep, R = 4.6f - 0.15f * k;
            int n = m.some(14, 9);
            for (int i = 0; i <= n; i++) {                                                            // the dark of the cut
                float f = i / (float) n, a = mix(from, to, f), w = sin(PI * Math.min(1, 0.04f + f * 0.96f)) * left, in = R - 0.25f - 1.35f * w;
                arc(m, in, a, tilt, pitch, alpha(DEEP, 0)); arc(m, in + 0.45f * w, a, tilt, pitch, alpha(DEEP, 0.75f * w)); arc(m, R - 0.3f, a, tilt, pitch, alpha(VOID, 0.96f * w)); arc(m, R, a, tilt, pitch, alpha(VIOLET, w));
            }
            m.net(SOFT, false, 4);
            for (int o = 0; o < 3; o++) {
                for (int i = 0; i <= n; i++) { float f = i / (float) n, a = mix(from, to, f), w = (float) Math.sqrt(Math.max(0, sin(PI * Math.min(1, 0.03f + f * 0.96f)))), q = o == 2 ? R - 1.3f * sin(PI * f) : R + (rnd(i, k + 3) - 0.5f) * 0.14f; m.point(cos(a) * q, lift(q, a, tilt, pitch), sin(a) * q * cos(tilt), (o == 0 ? 0.3f : o == 1 ? 0.09f : 0.045f) * w * (0.4f + 0.6f * left), alpha(o == 0 ? VIOLET : o == 1 ? LILAC : VIOLET, left * (o == 0 ? 0.6f : 1))); }
                m.ribbon(o == 0 ? SOFT : RIBBON, o == 1, 0, 0.5f);
            }
            float c = cos(to), s = sin(to), dx = c, dy = s * sin(tilt) + (c - 0.6f) * pitch, dz = s * cos(tilt);
            for (int i = 0, many = m.some(7, 4); i < many; i++) {
                float f = (i + 0.5f) / many; if (f > sweep) continue;
                float a = mix(from, 1.05f - 2.1f, f), e = clamp((u - f * 3) / 9), q = R + 0.2f + 1.1f * e * (0.3f + rnd(i, k)), x = cos(a) * q, y = lift(q, a, tilt, pitch) + (rnd(i, k + 7) - 0.5f) * 1.2f * e, z = sin(a) * q * cos(tilt), h = (0.08f + 0.1f * rnd(i, k + 2)) * (1 - e * e);
                stone(m, x, y, z, h, i + t * 0.3f, k + t * 0.2f, DEEP, VIOLET); if (i % 2 == 0) cube(m, x, y, z, h * 2.1f, t * 0.12f + i, 0.018f, alpha(LILAC, 1 - e));
            }
            float flash = span(u, -0.5f, 0.5f, 1, 3); if (flash > 0.02f) m.sprite(SPARK, true, dx * R, dy * R - 0.35f, dz * R, 1.1f * flash, u, alpha(LILAC, flash));
        }
    }
    private static void arc(MagicMesh m, float q, float a, float tilt, float pitch, int col) { m.node(cos(a) * q, lift(q, a, tilt, pitch), sin(a) * q * cos(tilt), 0.5f, 0.5f, col); }
    /** The height of a point of a cut: the plane leans, and the middle of the arc rises over its ends, so that it reads from behind. */
    private static float lift(float q, float a, float tilt, float pitch) { return q * (sin(a) * sin(tilt) + (cos(a) - 0.6f) * pitch) - 0.35f; }

    /** Spatial Rupture: a seam opens in the air, a tall crescent of cut space flies out of it and leaves the world torn behind, ringed with square frames. */
    private static void rupture(MagicMesh m, float t, float dur, float len) {
        float end = out(t, dur, 5), seam = span(t, 0, 3, 5, 10), x = 1.9f + 1.9f * Math.max(0, t - 4), head = Math.min(len, x);
        if (seam > 0.03f) { line(m, 1.9f, -3.0f * seam, -1.8f * seam, 1.9f, 3.0f * seam, 1.8f * seam, 0.14f * seam, alpha(LILAC, seam)); frame(m, 1.9f, 0, 0, 2.5f * ease(t / 4), t * 0.12f, 0.07f, seam); }
        if (t < 3.5f) return;
        float arrive = x >= len ? clamp((x - len) / 6) : 0, live = (1 - arrive) * end, grow = ease((t - 3.5f) / 2.5f);
        if (live > 0.03f) crescent(m, head, 0, 0, 3.4f * grow, 0.62f, live);
        float back = Math.max(2.2f, head - 13);
        if (head - back > 0.5f) {                                                                       // the tear it leaves
            int n = m.some(16, 9);
            for (int o = 0; o < 3; o++) {
                for (int i = 0; i <= n; i++) { float f = i / (float) n, xx = mix(back, head - 0.4f, f), j = (rnd((int) (xx * 1.4f), 4) - 0.5f), w = sin(PI * Math.min(1, f * 0.9f + 0.05f)) * end; m.point(xx, j * 2.2f, j * 1.6f, (o == 0 ? 1.0f : o == 1 ? 0.4f : 0.1f) * w, alpha(o == 0 ? DEEP : o == 1 ? VOID : LILAC, (o == 0 ? 0.6f : 1) * w)); }
                m.blade(o == 0 ? SOFT : RIBBON, false, 0, 0.5f, 0, 1, 0.35f);
            }
            for (int i = 0, many = m.some(12, 6); i < many; i++) {
                float xx = 2.6f + i * 1.7f; if (xx > head - 0.5f) continue;
                float e = clamp((t - 4 - (xx - 1.9f) / 1.9f) / 9), a = i * 2.4f + 1, q = 0.8f + 2.2f * ease(e), h = 0.27f * (1 - e * e) * end; if (h < 0.02f) continue;
                stone(m, xx, sin(a) * q, cos(a) * q, h, i + t * 0.3f, t * 0.2f + i, DEEP, VIOLET); cube(m, xx, sin(a) * q, cos(a) * q, h * 1.9f, t * 0.1f + i, 0.018f, alpha(VIOLET, 1 - e));
            }
        }
        for (int i = 0; i < 4; i++) { float xx = 3.2f + i * 4.6f; if (xx > head) break; float e = clamp((t - 4 - (xx - 1.9f) / 1.9f) / 8); frame(m, xx, 0, 0, 1.3f + 2.4f * ease(e), e * 1.3f + i * 0.5f, 0.08f * (1 - e), (1 - e) * end); }
        if (arrive > 0 && arrive < 1) { chips(m, len, 0, 0, 2.5f, arrive, 12, 6); m.light(len, 0, 0, 1.4f, VIOLET, 1 - arrive); }
    }

    /** The cut itself: a crescent of nothing, tips swept back, violet round its edge. */
    private static void crescent(MagicMesh m, float x, float y, float z, float h, float lean, float left) {
        int n = m.some(16, 10);
        for (int i = 0; i <= n; i++) {
            float s = i * 2f / n - 1, w = (1 - s * s), xx = x - 1.5f * s * s, yy = y + s * h, zz = z + s * h * lean, bulge = 1.5f * w;
            m.node(xx - 1.8f * w - 0.1f, yy, zz - bulge * 0.2f, 0.5f, 0.5f, alpha(DEEP, 0)); m.node(xx - 0.9f * w, yy, zz + bulge * 0.55f, 0.5f, 0.5f, alpha(VOID, 0.96f * left)); m.node(xx, yy, zz + bulge * 0.85f, 0.5f, 0.5f, alpha(VOID, left)); m.node(xx + 0.2f * w, yy, zz + bulge, 0.5f, 0.5f, alpha(VIOLET, left * w));
        }
        m.net(SOFT, false, 4);
        for (int o = 0; o < 3; o++) {
            for (int i = 0; i <= n; i++) { float s = i * 2f / n - 1, w = (1 - s * s), bulge = 1.5f * w, off = o == 2 ? -0.55f * w : 0; m.point(x - 1.5f * s * s + 0.2f * w + off, y + s * h, z + s * h * lean + bulge + off * 0.4f, (o == 0 ? 0.55f : o == 1 ? 0.18f : 0.08f) * (0.15f + 0.85f * w), alpha(o == 0 ? VIOLET : o == 1 ? LILAC : VIOLET, left * (o == 0 ? 0.65f : 1))); }
            m.ribbon(o == 0 ? SOFT : RIBBON, o == 1, 0, 0.5f);
        }
    }

    /** Where a flying cut dies: space cracks in a cross and a cube of it flies apart. */
    private static void shattered(MagicMesh m, float t, float dur, float p) {
        float e = t / dur, left = out(t, dur, 5), g = ease(t / 3);
        for (int k = -1; k <= 1; k += 2) { float a = 2.3f * p * g; line(m, -0.2f, -a, -a * k, 0.2f, a, a * k, 0.12f * p * left, alpha(LILAC, left)); }
        cube(m, 0, 0, 0, p * (0.5f + 1.5f * ease(e)), t * 0.1f, 0.05f * p, alpha(VIOLET, left)); cube(m, 0, 0, 0, p * (0.3f + 0.8f * ease(e)), -t * 0.17f, 0.04f * p, alpha(LILAC, left));
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float d = p * (0.4f + 2.2f * ease(e)) * (0.6f + 0.4f * rnd(i, 1)), h = 0.2f * p * (1 - e * e); stone(m, way(i, n, 0) * d, way(i, n, 1) * d, way(i, n, 2) * d, h, i + t * 0.4f, i + t * 0.25f, DEEP, VIOLET); }
        m.light(0, 0, 0, 1.5f * p, VIOLET, clamp(1 - e * 2.5f));
        m.sprite(SPARK, true, 0, 0, 0, 2.2f * p * (1 - e), 0.3f, alpha(LILAC, clamp(1 - e * 2)));
    }

    /** Bone Sprout: thick forked bones heave out of the ground one after another in a straight row, spikes splaying wide at their sides, and throw up what stands there. */
    private static void sprouts(MagicMesh m, float t, float dur, float r) {
        float end = out(t, dur, 6);
        for (int i = 0; i < 5; i++) {
            float x = mix(1.3f, r - 0.2f, i / 4f), z = (i % 2 == 0 ? -0.8f : 0.8f), u = t - i * 0.8f; if (u < 0) continue;
            float g = ease(u / 3.5f) * (1 - smooth((u - 14) / 7)) * end, tall = 3.0f + 0.65f * i, hop = 1 + 0.12f * span(u, 2, 4, 4, 7);
            dig(m, x, 0, z, 1.3f, t, i * 0.8f, i + 5, end);
            erupt(m, FORK, 34, x, 0, z, 0.22f, 1, z * 0.45f, tall * hop, g, 0.3f + i * 1.9f);
            for (int s = -1; s <= 1; s += 2) erupt(m, SPIKE, 34, x + 0.15f * s, 0, z + 0.7f * s, 0.3f, 1, 1.3f * s, 2.3f + 0.4f * rnd(i, s + 2), g, i + s);
            float e = u / 9; if (e < 1) for (int q = 0, n = m.some(4, 2); q < n; q++) { float a = q * 2.3f + i, px = x + 0.9f * cos(a), pz = z + 1.1f * sin(a); m.streak(SPARK, true, px, 0.4f + e * 4, pz, 0, 1.8f * (1 - e), 0, 0.11f, alpha(WHITE, 0), alpha(WHITE, 1 - e)); }
        }
        dust(m, r * 0.55f, 0.15f, 0, r * 0.45f, (t - 1) / 13, 6, t);
    }

    /** Bone Blade: a great sword grows out of a bone in his hand and cuts a wide pale arc from high on one side to low on the other. */
    private static void blade(MagicMesh m, float t, float dur, float len) {
        float grow = ease((t + 1) / 2), sweep = smooth((t - 1) / 5.5f), from = 1.3f, a = from - 2.6f * sweep, end = out(t, dur, 5), R = Math.max(3.6f, len + 0.6f), tilt = 0.55f, pitch = 0.45f;
        float fade = 1 - smooth((t - 8) / (dur - 8));
        if (sweep > 0.03f) {
            int n = m.some(14, 8);
            for (int i = 0; i <= n; i++) { float f = i / (float) n, b = mix(from, a, f), w = smooth(f * 1.4f) * fade; arc(m, 1.9f, b, tilt, pitch, alpha(SHADE, 0)); arc(m, R - 2.1f, b, tilt, pitch, alpha(SHADE, 0.65f * w)); arc(m, R - 0.35f, b, tilt, pitch, alpha(WHITE, 0.95f * w)); arc(m, R, b, tilt, pitch, alpha(BONE, 0.3f * w)); }
            m.net(SOFT, false, 4);
            for (int o = 0; o < 2; o++) { for (int i = 0; i <= n; i++) { float f = i / (float) n, b = mix(from, a, f), q = R - 0.25f - o * 1.35f; m.point(cos(b) * q, lift(q, b, tilt, pitch), sin(b) * q * cos(tilt), (0.17f - 0.08f * o) * smooth(f * 1.5f) * fade, alpha(o == 0 ? WHITE : DARK, fade)); } m.ribbon(RIBBON, false, 0, 0.5f); }
            for (int i = 0, many = m.some(9, 5); i < many; i++) { float f = (i + 0.5f) / many; if (f > sweep) continue; float b = mix(from, -1.3f, f), e = clamp((t - 2 - f * 5) / 9), q = R - 0.2f + 1.4f * e, s = 0.8f * (1 - e * e), z = sin(b) * q; point3(m, cos(b) * q, lift(q, b, tilt, pitch) + 0.7f * e - e * e, z * cos(tilt), cos(b) * s, sin(b) * sin(tilt) * s, sin(b) * cos(tilt) * s, 0.13f * (1 - e), 0.08f, 0.3f, 0.6f, 4, i + t, SHADE, BONE, 1); }
        }
        float c = cos(a), s = sin(a);
        put(m, SWORD, c * 1.6f, lift(1.6f, a, tilt, pitch), s * 1.6f * cos(tilt), c, s * sin(tilt) + (c - 0.6f) * pitch, s * cos(tilt), 0.058f * grow * end, 1.15f + tilt, -99);
    }

    /** Branching Bone: one thick bone leaves the hand, forks, forks again, and ends in four long points that fan out; twigs stand off every joint. */
    private static void branching(MagicMesh m, float t, float dur, float len) {
        float end = out(t, dur, 4), far = 1.5f + Math.max(0, t) * 2.7f;
        m.wave(1.7f, -0.3f, 0.6f, 1, 0, 0.1f, 1.7f, t / 8, alpha(BONE, 0.9f));
        float x0 = 1.6f, y0 = -0.55f, z0 = 1.0f, x1 = 4.8f, y1 = -0.1f, z1 = 0.7f, f = clamp((far - x0) / (x1 - x0));
        put(m, LONG, x0, y0, z0, x1 - x0, y1 - y0, z1 - z0, len(x1 - x0, y1 - y0, z1 - z0) * f * end / 31, t * 0.3f, -99);
        for (int k = -1; k <= 1; k += 2) put(m, LONG, x0, y0, z0, x1 - x0, y1 - y0 + 0.5f * k, z1 - z0 + 0.6f * k, len(x1 - x0, y1 - y0, z1 - z0) * f * 0.62f * end / 31, t * 0.3f + k, -99);
        if (far <= x1) { put(m, POINT, mix(x0, x1, f), mix(y0, y1, f), mix(z0, z1, f), 1, 0.1f, 0, 0.085f, t, -99); return; }
        put2(m, VERT, x1, y1, z1, PI / 2, 0, 0.07f * end, -99);
        for (int k = 0; k < 4; k++) {
            float off = (k - 1.5f) * 0.12f, ex = len, ey = Math.abs(off) * 8 + (k % 2 == 0 ? 2.4f : 0.2f), ez = off * len * 1.6f, px = x1, py = y1, pz = z1;
            int pieces = m.some(4, 3);
            for (int i = 1; i <= pieces; i++) {
                float u = i / (float) pieces, kink = i == pieces ? 0 : (i % 2 == 0 ? 0.5f : -0.5f) * (k % 2 == 0 ? 1 : -1), x = mix(x1, ex, u), y = mix(y1, ey, ease(u)) + kink * 0.8f, z = mix(z1, ez, ease(Math.min(1, u * 1.7f))) + kink;
                float g = clamp((far - px) / Math.max(0.1f, x - px)); if (g <= 0) break;
                float qx = mix(px, x, g), qy = mix(py, y, g), qz = mix(pz, z, g);
                boolean tip = i == pieces || g < 1;
                put(m, tip ? POINT : i < 3 ? LONG : SEG, px, py, pz, qx - px, qy - py, qz - pz, len(qx - px, qy - py, qz - pz) * end * (tip ? 1.15f / 21 : 1.0f / 31), k + i, -99);
                if (g >= 1 && i < pieces) { float side = (i + k) % 2 == 0 ? 1 : -1; put(m, POINT, x, y, z, 0.6f, 0.35f * side, (k < 2 ? -1 : 1) * 0.8f, (2.0f - 0.2f * i) * end * ease((far - x) / 4) / 21, i, -99); }
                px = x; py = y; pz = z;
            }
        }
        if (t > dur - 5) for (int k = 0; k < 4; k++) chips(m, len * 0.7f, 0, (k - 1.5f) * 0.08f * len, 1.6f, (t - dur + 5) / 5, 5, k);
    }

    /** Where a branch strikes: a great antler of bone splits out of the wound, far over the head. */
    private static void antler(MagicMesh m, float t, float dur, float p) {
        float g = ease(t / 3) * out(t, dur, 4), e = t / dur;
        put(m, FORK, 0, -0.9f, 0, 0.05f, 1, 0, 4.4f * p * g / 34, 0.4f, -99);
        for (int s = -1; s <= 1; s += 2) put(m, FORK, 0, -0.9f, 0, 0.1f * s, 1, 0.75f * s, 3.0f * p * g / 34, 1.9f * s, -99);
        for (int i = 0; i < 4; i++) { float a = i * TAU / 4 + 0.6f, c = cos(a), s = sin(a); put(m, POINT, 0, -0.1f, 0, c, 0.3f, s, 2.2f * p * g / 21, i, -99); }
        chips(m, 0, 0.3f, 0, 2.6f * p, e, 10, 4); m.light(0, 0, 0, 1.3f * p, BONE, clamp(1 - e * 3)); m.wave(0, -0.9f, 0, 0, 1, 0, 2.3f * p, e, alpha(PALE, 0.9f));
    }

    /** Bone Thicket: a low bed of crossed spikes spreads over the ground from the middle and jabs up again with every pulse. */
    private static void thicket(MagicMesh m, float t, float dur, float r) {
        float end = out(t, dur, 7);
        m.sign(SOFT, false, 0, 0.04f, 0, 0, 1, 0, r * 1.15f * ease(t / 8), 0, alpha(DARK, 0.7f * end));
        for (int i = 0, n = m.some(46, 20); i < n; i++) {
            float q = r * (float) Math.sqrt((i + 0.5f) / n), a = i * 2.39996f, x = cos(a) * q, z = sin(a) * q, born = 6 * q / r + rnd(i, 1);
            float pulse = span(frac((t - q * 1.3f) / 12f) * 12, 0, 1.5f, 3, 6), g = ease((t - born) / 4) * end, l = (0.85f + 0.65f * rnd(i, 2)) * (1 + 0.45f * pulse), lx = (rnd(i, 3) - 0.5f) * 1.6f, lz = (rnd(i, 4) - 0.5f) * 1.6f;
            if (i % 9 == 4) erupt(m, FORK, 34, x, 0, z, lx * 0.2f, 1, lz * 0.2f, l * 2.1f, g, a);
            else erupt(m, POINT, 21, x, 0, z, lx, 1, lz, l * 1.15f, g, a);
        }
        for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = i * TAU / n, c = cos(a), s = sin(a); dig(m, c * r * 0.75f, 0, s * r * 0.75f, 0.8f, t, 3, i + 2, end); }
        m.wave(0, 0.07f, 0, 0, 1, 0, r, t / 12, alpha(BONE, 0.8f));
        for (int w = 0; w < 4; w++) { float u = t - 12 * w - 12; if (u > 0 && u < 9) m.wave(0, 0.3f, 0, 0, 1, 0, r, u / 9, alpha(WHITE, 0.55f * end)); }
    }

    /** Extending Bone: long bones shoot out of the hand end to end, each joint popping spurs, to a great length; then they draw back. */
    private static void extending(MagicMesh m, float t, float dur, float len) {
        float out_ = ease(t / 4.5f) * (1 - smooth((t - dur + 7) / 6)), x0 = 1.6f, y0 = -0.6f, z0 = 1.0f, tip = x0 + (len - x0) * out_;
        m.wave(1.8f, -0.5f, 0.55f, 1, 0, 0, 2.0f, t / 7, alpha(BONE, 0.95f));
        for (int i = 0, n = m.some(7, 5); i < n; i++) { float a = i * TAU / n + 0.4f; put(m, POINT, x0 + 0.3f, y0 + 0.4f * cos(a), z0 + 0.4f * sin(a), 0.35f, cos(a), sin(a), ease(t / 2) * out(t, dur, 4) * 1.9f / 21, i, -99); }
        if (tip - x0 < 0.2f) return;
        float each = 2.6f;
        for (int i = 0; x0 + i * each < tip - 0.9f && i < 8; i++) {
            float a = x0 + i * each, b = Math.min(tip - 0.9f, a + each + 0.15f), f = (a - x0) / (len - x0), g = (b - x0) / (len - x0), ya = y0 * (1 - f), za = z0 * (1 - f), yb = y0 * (1 - g), zb = z0 * (1 - g);
            put(m, LONG, a, ya, za, b - a, yb - ya, zb - za, (b - a) / 27, i * 0.7f, -99);
            if (i == 0) continue;
            float hit = (a - x0) / (len - x0) * 2.2f, pop = ease((t - hit) / 3), e = clamp((t - hit) / 8);
            for (int s = -1; s <= 1; s += 2) put(m, i % 2 == 0 ? FORK : POINT, a, ya, za, 0.3f, i % 2 == 0 ? 0.75f : 0.1f * s, s, (2.2f + 0.45f * i) * pop * out_ / (i % 2 == 0 ? 34 : 21), i, -99);
            if (e < 1) m.wave(a, ya, za, 1, 0, 0, 1.25f, e, alpha(WHITE, 0.9f));
        }
        float f = (tip - x0) / (len - x0);
        put(m, SPIKE, tip - 1.5f, y0 * (1 - f) * 0.9f, z0 * (1 - f) * 0.9f, 1, -y0 * 0.05f, -z0 * 0.05f, 2.4f / 34, 0.4f, -99);
        m.streak(SOFT, true, x0, y0, z0, tip - x0, -y0 * f, -z0 * f, 0.2f, alpha(PALE, 0.05f), alpha(PALE, 0.35f * clamp(1 - t / 8)));
        float blow = span(t, 3.5f, 4.5f, 5, 12); if (blow > 0.02f) { chips(m, len, 0, 0, 2.4f, (t - 3.5f) / 10, 14, 2); m.sprite(SPARK, true, len, 0, 0, 1.5f * blow, t, alpha(WHITE, blow)); }
    }

    /** Ossuary Wall: fangs and ribs burst up along the line, grip the wall from both sides and crown it; a skull sits in the middle of it. Wall from z 0 to 4, three high. */
    private static void wall(MagicMesh m, float t, float dur) {
        float end = out(t, dur, 8), g = ease(t / 6) * end;
        for (int i = 0; i < 5; i++) dig(m, 0, 0, 0.2f + i * 0.9f, 1.0f, t, i * 0.6f, i + 1, out(t, 46, 14));
        dust(m, 0, 0.2f, 2, 2.6f, t / 16, 9, t);
        for (int s = -1; s <= 1; s += 2) {
            for (int i = 0; i < 4; i++) put2(m, RIB, s * 1.05f, -(1 - g) * 3.3f - 0.05f, 0.5f + i, -s * PI / 2, -0.06f, 0.096f - 0.006f * (i % 2), (1 - g) * 3.3f + 0.05f);
            for (int i = 0; i < 5; i++) erupt(m, SPIKE, 34, s * 0.9f, 0, i, s * 0.55f, 1, 0.1f * (i - 2), 1.1f + 0.5f * rnd(i, s + 3), ease((t - i * 0.5f) / 4) * end, i);
        }
        for (int i = 0; i < 9; i++) erupt(m, i % 2 == 0 ? SPIKE : POINT, i % 2 == 0 ? 34 : 21, 0, 2.9f, i * 0.5f, (rnd(i, 6) - 0.5f) * 0.4f, 1, (i - 4) * 0.08f, i % 2 == 0 ? 1.5f : 0.9f, ease((t - 4 - i * 0.3f) / 4) * end, i);
        for (int s = -1; s <= 1; s += 2) put2(m, SKULL, s * 1.0f, 2.0f * g, 2, s * PI / 2, 0.12f, 0.05f * g, -99);
        if (t > dur - 8) chips(m, 0, 1.5f, 2, 3, (t - dur + 8) / 8, 24, 3);
    }

    /** Splinter Burst: the body bristles, then a flat ring of splinters leaves it in every direction and stands in the ground all round. */
    private static void splinters(MagicMesh m, float t, float dur, float p) {
        float R = 2.5f * p, e = clamp((t - 3) / 8), end = out(t, dur, 7);
        for (int i = 0, n = m.some(12, 7); i < n; i++) { float a = i * TAU / n, c = cos(a), s = sin(a), dy = (i % 3 - 1) * 0.35f; put(m, POINT, c * 0.2f, -0.15f + dy * 0.3f, s * 0.2f, c, dy, s, ease(t / 2.5f) * (1 - smooth((t - 3) / 2)) * 1.3f / 21, a, -99); }
        if (t < 3) return;
        float d = 0.5f + (R - 0.5f) * ease(e);
        for (int i = 0, n = m.some(34, 16); i < n; i++) {
            float a = i * TAU / n + 0.1f, c = cos(a), s = sin(a), q = d * (0.72f + 0.28f * ((i * 3) % 4) / 3f), land = smooth((e - 0.6f) / 0.4f), y = mix(-0.15f + (rnd(i, 1) - 0.5f) * 0.5f, -0.75f, land), l = 0.95f + 0.45f * rnd(i, 2);
            put(m, i % 6 == 0 ? SPIKE : POINT, c * q, y, s * q, c, mix((rnd(i, 3) - 0.4f) * 0.3f, -0.45f, land), s, l * end / (i % 6 == 0 ? 34 : 21), a * 3 + t * (1 - land), -99);
        }
        if (e < 1) for (int i = 0, n = m.some(24, 12); i < n; i++) { float a = i * TAU / n, c = cos(a), s = sin(a), q = d * (1.02f + 0.1f * rnd(i, 4)); m.streak(SPARK, true, c * q * 0.6f, -0.2f + 0.3f * sin(i * 3), s * q * 0.6f, c * q * 0.4f, 0, s * q * 0.4f, 0.06f, alpha(WHITE, 0), alpha(WHITE, 1 - e)); }
        m.wave(0, -0.85f, 0, 0, 1, 0, R * 1.1f, e, alpha(BONE, 1 - 0.3f * e)); m.wave(0, -0.2f, 0, 0, 1, 0, R, (t - 3) / 6, alpha(WHITE, 0.6f));
        m.sign(CRACK, false, 0, -0.97f, 0, 0, 1, 0, R * 0.55f * ease(e), 1.3f, alpha(DIRT, end));
        dust(m, 0, -0.75f, 0, R * 0.9f, (t - 4) / 16, 12, t);
    }

    /** Bone Regrowth: his own bone climbs over him, vertebra by vertebra in two coils, small ribs knit across, and all of it sinks back in with a warm light. */
    private static void regrowth(MagicMesh m, float t, float dur) {
        float in = smooth((t - dur + 13) / 10), end = out(t, dur, 4);
        for (int k = 0; k < 2; k++) for (int i = 0, n = m.some(8, 5); i < n; i++) {
            float f = i / (n - 1f), g = ease((t - f * 11 - k) / 4) * end; if (g < 0.05f) continue;
            float a = k * PI + f * 4.6f + t * 0.06f, q = (0.95f - 0.35f * f) * (1 - 0.6f * in), c = cos(a), s = sin(a), y = 0.1f + 1.3f * f;
            put2(m, VERT, c * q, y, s * q, (float) Math.atan2(-c, -s), 0, 0.03f * g * (1 - 0.6f * in), -99);
            if (i % 2 == 1) reach(m, c * q, y, s * q, cos(a + 1.5f) * q * 0.85f, y + 0.05f, sin(a + 1.5f) * q * 0.85f, cos(a + 0.75f) * 0.22f, 0.05f, sin(a + 0.75f) * 0.22f, g * (1 - in), i);
        }
        dig(m, 0, 0, 0, 1.3f, t, 0, 4, out(t, dur, 8));
        float glow = span(t, dur - 13, dur - 8, dur - 7, dur);
        m.wave(0, 0.05f, 0, 0, 1, 0, 1.9f, t / 14, alpha(WARM, 0.9f));
        if (glow > 0.02f) { m.halo(0, 0.85f, 0, 0.7f, 2.1f * glow, alpha(WARM, 0.8f * glow)); m.wave(0, 0.7f, 0, 0, 1, 0, 2.4f, (t - dur + 13) / 13, alpha(WARM, glow)); }
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float e = frac((t - i * 1.7f) / 17f), a = i * 2.4f, q = 0.75f - 0.3f * e, x = cos(a) * q, z = sin(a) * q, y = 0.2f + 1.7f * e, w = sin(PI * e) * end * smooth(t / 6), h = 0.11f; m.streak(SPARK, true, x, y - h, z, 0, 2 * h, 0, 0.035f, alpha(WARM, w), alpha(WARM, w)); m.streak(SPARK, true, x - h * cos(a + 1.6f), y, z - h * sin(a + 1.6f), 2 * h * cos(a + 1.6f), 0, 2 * h * sin(a + 1.6f), 0.035f, alpha(WARM, w), alpha(WARM, w)); }
    }

    /** Bone Forest: a stand of tall bare trunks of bone, forked at the top, grows out of dark ground; with every pulse their side spikes stab across. */
    private static void forest(MagicMesh m, float t, float dur, float r) {
        float end = out(t, dur, 8);
        m.sign(SOFT, false, 0, 0.04f, 0, 0, 1, 0, r * 1.15f * ease(t / 8), 0, alpha(DARK, 0.6f * end));
        for (int i = 0, n = m.some(8, 6); i < n; i++) {
            float q = i == 0 ? r * 0.25f : r * (i < 3 ? 0.55f : 0.9f), a = i * 2.39996f, x = cos(a) * q, z = sin(a) * q, born = i * 0.7f, g = ease((t - born) / 8) * end, high = 4.0f + 2.0f * rnd(i, 1), lx = (rnd(i, 2) - 0.5f) * 0.25f, lz = (rnd(i, 3) - 0.5f) * 0.25f;
            dig(m, x, 0, z, 1.2f, t, born, i + 1, end); if (g < 0.03f) continue;
            float sink = (1 - g) * high, trunk = high * 0.55f;
            put(m, LONG, x - lx * sink, -sink, z - lz * sink, lx, 1, lz, trunk / 32, a, sink);
            float tx = x + lx * (trunk - sink), ty = trunk - 0.1f - sink, tz = z + lz * (trunk - sink);
            put(m, FORK, tx, ty, tz, lx * 1.5f, 1, lz * 1.5f, high * 0.55f / 34, a + 1.2f, -ty);
            float jab = span(frac((t - i * 1.1f) / 10f) * 10, 0, 1.5f, 3, 6) * (t > 9 ? 1 : 0);
            for (int s = -1; s <= 1; s += 2) put(m, POINT, x + lx * trunk * 0.5f, trunk * (s < 0 ? 0.45f : 0.8f) - sink, z + lz * trunk * 0.5f, s * cos(a + 1.3f), 0.35f, s * sin(a + 1.3f), (0.7f + 1.0f * jab) * g / 21, a, -99);
        }
        for (int i = 0, n = m.some(7, 5); i < n; i++) { float a = i * 2.39996f + 1, q = r * (float) Math.sqrt((i + 0.5f) / n); erupt(m, POINT, 21, cos(a) * q, 0, sin(a) * q, cos(a) * 0.4f, 1, sin(a) * 0.4f, 0.75f, ease((t - 2 - i * 0.3f) / 5) * end, a); }
        m.wave(0, 0.08f, 0, 0, 1, 0, r, t / 14, alpha(BONE, 0.9f));
        dust(m, 0, 0.2f, 0, r * 0.7f, t / 18, 7, t);
    }

    /** Bone Cage: giant ribs rise all round the place and curl over it to a ring of vertebrae at the top, with a hoop of spine round their middle. */
    private static void cage(MagicMesh m, float t, float dur, float r) {
        float end = out(t, dur, 9), size = r / 30f, shut = ease((t - 5) / 9);
        for (int i = 0, n = m.some(12, 9); i < n; i++) {
            float a = i * TAU / n + 0.15f, c = cos(a), s = sin(a), g = ease((t - i * 0.45f) / 8) * end, sink = (1 - g) * 29 * size;
            dig(m, c * r, 0, s * r, 1.1f, t, i * 0.45f, i + 2, end);
            put2(m, RIB, c * r, -sink, s * r, (float) Math.atan2(-c, -s), -0.28f * (1 - shut), size, sink);
        }
        float top = 25.5f * size, lid = ease((t - 9) / 6) * end;
        if (lid > 0.04f) {
            for (int i = 0, n = m.some(9, 6); i < n; i++) { float a = i * TAU / n + t * 0.02f, c = cos(a), s = sin(a); put2(m, VERT, c * r * 0.3f, top, s * r * 0.3f, (float) Math.atan2(-c, -s) + PI / 2, 0, 0.055f * r / 5 * lid, -99); }
            put2(m, SKULL, 0, top + 0.1f + 0.1f * sin(t * 0.15f), 0, t * 0.03f, 0.3f, 0.05f * r / 5 * lid, -99);
        }
        for (int i = 0, n = m.some(16, 10); i < n; i++) { float a = i * TAU / n + 0.2f, c = cos(a), s = sin(a), g = ease((t - 6 - i * 0.2f) / 6) * end; if (g > 0.05f) put(m, SEG, c * r * 1.0f, 1.0f, s * r * 1.0f, cos(a + TAU / n) - c, 0, sin(a + TAU / n) - s, TAU * r / n * g / 30, i, -99); }
        float snap = span(t, 12, 13, 15, 26); if (snap > 0.02f) m.wave(0, 0.1f, 0, 0, 1, 0, r * 1.15f, (t - 12) / 14, alpha(BONE, snap));
        dust(m, 0, 0.2f, 0, r * 0.95f, (t - 2) / 20, 12, t);
    }

    /** Thousand Bone Grave: a hill of bones heaves up with a giant skull on it, great tusks lean out of it, mound after mound bursts over the whole field and burial crosses of bone ring the edge. */
    private static void grave(MagicMesh m, float t, float dur, float r) {
        float end = out(t, dur, 9), g = ease(t / 14) * end, beat = span(frac(t / 10f) * 10, 0, 1.5f, 3, 8);
        m.sign(SOFT, false, 0, 0.04f, 0, 0, 1, 0, r * 1.15f * ease(t / 8), 0, alpha(DARK, 0.65f * end));
        dig(m, 0, 0.02f, 0, r * 0.6f, t, 0, 11, end);
        for (int i = 0, n = m.some(9, 7); i < n; i++) {
            float a = i * 2.39996f, q = 2.8f * (float) Math.sqrt((i + 0.5f) / n), c = cos(a), s = sin(a), high = 3.4f * (1 - q / 3.4f), born = i * 0.6f, gi = ease((t - born) / 6) * end;
            put(m, LONG, c * q, high * 0.35f * gi - (1 - gi), s * q, s + c * 0.6f, 0.35f + 0.5f * rnd(i, 1), -c + s * 0.6f, 2.8f * gi / 32, a, -99);
            if (i % 2 == 1) erupt(m, SPIKE, 34, c * q, high * 0.4f, s * q, c * 0.7f, 1, s * 0.7f, 2.8f, gi, a);
        }
        PaintFigure.rest(); PaintFigure.bend(1, 0.25f + 0.3f * beat, 0, 0);
        SKULL.draw(m, 0, 0.3f + 4.2f * g, 0, 0.19f * g, t * 0.022f, -0.1f, -99, 99, 0.04f, 0xFFFFFFFF);
        for (int i = 0; i < 5; i++) {                                                                   // five great tusks lean out of the hill
            float a = i * TAU / 5 + 0.3f, c = cos(a), s = sin(a), gi = ease((t - 6 - i) / 8) * end;
            erupt(m, SPIKE, 34, c * r * 0.45f, 0, s * r * 0.45f, c * 0.45f, 1, s * 0.45f, 7.0f, gi, a);
        }
        for (int w = 0; w < 9; w++) {
            float u = t - 2 - w * 12; if (u < 0 || u > 22) continue;
            float e = u / 22, gg = ease(u / 3) * (1 - smooth((e - 0.6f) / 0.4f)) * end;
            for (int j = 0; j < 2; j++) {
                float a = w * 2.2f + j * PI, q = r * (0.55f + 0.38f * rnd(w, j + 3)), x = cos(a) * q, z = sin(a) * q;
                dig(m, x, 0.03f, z, 1.7f, t, 2 + w * 12, w * 3 + j, gg);
                for (int k = 0, many = m.some(3, 2); k < many; k++) { float b = k * TAU / many + w, lx = cos(b) * 0.55f, lz = sin(b) * 0.55f; erupt(m, k == 0 ? SPIKE : POINT, k == 0 ? 34 : 21, x + lx * 0.5f, 0, z + lz * 0.5f, k == 0 ? 0 : lx, 1, k == 0 ? 0 : lz, k == 0 ? 3.6f : 2.1f, gg, b); }
                m.wave(x, 0.09f, z, 0, 1, 0, 2.4f, u / 9, alpha(BONE, 0.85f * end));
                if (j == 0) dust(m, x, 0.2f, z, 1.7f, u / 16, 3, t);
            }
        }
        for (int i = 0, n = m.some(7, 5); i < n; i++) {
            float a = i * TAU / n + 0.3f, c = cos(a), s = sin(a), x = c * r * 0.97f, z = s * r * 0.97f, gi = ease((t - 4 - i * 0.8f) / 7) * end, lean = (rnd(i, 8) - 0.5f) * 0.3f; if (gi < 0.04f) continue;
            float sink = (1 - gi) * 2.8f;
            put(m, LONG, x - lean * sink, -sink, z, lean, 1, 0, 2.8f / 32, a, sink);
            put(m, SEG, x + lean * 1.8f + s * 0.8f, 1.8f - sink, z - c * 0.8f, -s, 0.04f, c, 1.6f / 30, a, -99);
        }
        m.wave(0, 0.1f, 0, 0, 1, 0, r, frac(t / 10f), alpha(PALE, 0.55f * end));
    }
}
