package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * Sword Magic: Licht's gold-white swords, steel summoned blades, sharp cuts of light and Jack's jade mantis blades. Every spell has its own sword trick. The swords are blocky Blender models
 * (models.py), blade along +y from the guard, flat face to the front.
 */
final class SwordSpells extends MagicArt {
    private static final String[] PAGES = {"flying_blade", "thousand_swords", "blade_domain", "summon_demon_dweller", "summon_demon_destroyer", "ripper_cut", "blade_flurry", "sword_step", "light_edge",
        "crescent_wave", "light_thrust", "blade_ward", "rising_cleave", "sword_storm", "skyfall_blades", "sovereign_blade"};
    private static final int ORIGIN = 0, BARRAGE = 1, EON = 2, DWELLER = 3, DESTROYER = 4, RIPPER = 5, FLURRY = 6, STEP = 7, EDGE = 8, WAVE = 9, THRUST = 10, WARD = 11, CLEAVE = 12, STORM = 13, SKYFALL = 14, SOVEREIGN = 15;
    private static final int KIT = NAMES.length - 1;
    private static final float PI = (float) Math.PI, TAU = 2 * PI;
    private static final PaintFigure LICHT = new PaintFigure("sword_licht", KIT), DWELL = new PaintFigure("sword_dweller", KIT), DESTROY = new PaintFigure("sword_destroyer", KIT), SHORT = new PaintFigure("sword_short", KIT),
        GREAT = new PaintFigure("sword_great", KIT), KING = new PaintFigure("sword_sovereign", KIT), MANTIS = new PaintFigure("sword_mantis", KIT), BOOK = new PaintFigure("sword_grimoire", KIT);

    private static final int WHITE = 0xFFFFFFFF, PALE = 0xFFFFF3BE, GOLD = 0xFFFFC832, AMBER = 0xFFE08A10, UMBER = 0xFF8A4A08;
    private static final int ICE = 0xFFE4F4FF, AZURE = 0xFF5AB0FF, NAVY = 0xFF17387A;
    private static final int MINT = 0xFFE6FFEE, JADE = 0xFF34DC74, PINE = 0xFF06502A;
    private static final int DIRT = 0xFF4A3524, CLAY = 0xFFB08D62;
    private static final float GROUND = -1.55f;                                    // below the eye, in a cast

    @Override String[] pages() { return PAGES; }

    // ------------------------------------------------------------------ parts
    /** A colour that thins out: {@code k} 1 = whole; under it the sheet's own pixel order lets the sword come apart. */
    private static int tone(float k, int rgb) { return (k >= 1 ? 255 : (int) (19 * clamp(k))) << 24 | rgb & 0xFFFFFF; }

    /** A sword with its guard at x y z, the blade along d; {@code spin} turns it about its own blade, {@code size} blocks a pixel. */
    private static void sword(MagicMesh m, PaintFigure f, float x, float y, float z, float dx, float dy, float dz, float spin, float size, int argb) {
        if (size <= 0.001f || argb >>> 24 == 0) return;
        float l = Math.max(1e-4f, (float) Math.sqrt(dx * dx + dy * dy + dz * dz));
        PaintFigure.rest(); PaintFigure.bend(0, 0, spin, 0);
        f.draw(m, x, y, z, size, (float) Math.atan2(dx, dz), (float) Math.acos(Math.max(-1, Math.min(1, dy / l))), -99, 99, 0.1f, argb);
    }

    /** A crescent of cutting force: its front at x y z, flying along f, its tips along u. A firm body from a white edge through {@code mid} into {@code deep}, in a soft rim of {@code deep}. */
    private static void crescent(MagicMesh m, float x, float y, float z, float fx, float fy, float fz, float ux, float uy, float uz, float r, float arc, float wide, int mid, int deep, float left) {
        if (left < 0.04f || wide < 0.02f || r < 0.05f) return;
        int n = m.some(18, 8);
        for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i <= n; i++) {
                float a = (i * 2f / n - 1) * arc, k = 1 - (a / arc) * (a / arc), q = r - (pass == 0 ? 0.45f : 0.02f) * wide * k, c = cos(a) * q - r, s = sin(a) * q;
                m.point(x + fx * c + ux * s, y + fy * c + uy * s, z + fz * c + uz * s, pass == 0 ? wide * (0.2f + 0.95f * k) : 0.02f + 0.07f * wide * k, alpha(pass == 0 ? deep : WHITE, left * (pass == 0 ? 0.55f * smooth(k * 2.5f) : 1)));
            }
            if (pass == 0) m.ribbon(SOFT, false, 0, 0.5f); else m.ribbon(RIBBON, true, 1, 0.2f);
        }
        for (int i = 0; i <= n; i++) {
            float a = (i * 2f / n - 1) * arc, k = (float) Math.pow(Math.max(0, 1 - (a / arc) * (a / arc)), 0.7f);
            for (int j = 0; j < 4; j++) {
                float q = r - wide * k * (j == 0 ? 0 : j == 1 ? 0.22f : j == 2 ? 0.55f : 1), c = cos(a) * q - r, s = sin(a) * q;
                m.node(x + fx * c + ux * s, y + fy * c + uy * s, z + fz * c + uz * s, 0.4f, 0.4f, alpha(j == 0 ? WHITE : j == 1 ? blend(WHITE, mid, 0.55f) : j == 2 ? mid : deep, left));
            }
        }
        m.net(MOON, false, 4);
    }

    /** A thin cut: a spindle from x y z, h both ways, white in a coloured rim. */
    private static void cut(MagicMesh m, float x, float y, float z, float hx, float hy, float hz, float wide, int glow, float left) {
        if (left < 0.04f || wide < 0.005f) return;
        for (int o = 0; o < 2; o++) {
            for (int i = 0; i <= 6; i++) { float f = i / 3f - 1; m.point(x + hx * f, y + hy * f, z + hz * f, wide * (o == 0 ? 2.4f : 0.8f) * (1 - f * f) + 0.004f, alpha(o == 0 ? glow : WHITE, left)); }
            m.ribbon(o == 0 ? SOFT : RIBBON, false, 0, 0.5f);
        }
    }

    /** A glint: a few thin needles of light across the view, the first upright. */
    private static void glint(MagicMesh m, float x, float y, float z, float r, float turn, int glow, float left) {
        if (left < 0.04f) return;
        for (int i = 0; i < 2; i++) { float a = turn + i * PI / 2, l = r * (i == 0 ? 1 : 0.7f); cut(m, x, y, z, 0, cos(a) * l, sin(a) * l, 0.07f * r, glow, left); }
        m.sprite(SOFT, true, x, y, z, 0.55f * r, 0, alpha(glow, 0.8f * left));
    }

    private static void chips(MagicMesh m, float x, float y, float z, float reach, float high, float e, int many, int salt, float s) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, n = m.some(many, many / 3); i < n; i++) {
            float a = i * 2.39996f, d = reach * (0.25f + 0.75f * rnd(i, salt)) * ease(e), up = high * (0.4f + 0.8f * rnd(i, salt + 1)) * 4 * e * (1 - e);
            rock(m, x + cos(a) * d, y + up, z + sin(a) * d, s * (0.6f + rnd(i, salt + 2)) * (1 - e * e), a + e * 7, DIRT, CLAY);
        }
    }

    // ------------------------------------------------------------------ casts
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        switch (spell) {
            case ORIGIN -> origin(m, t, dur, len, p / 2);
            case BARRAGE -> barrageCut(m, t, dur, len, p / 1.3f);
            case EON -> eon(m, t, dur, len, p / 2.6f);
            case RIPPER -> ripper(m, t, dur, len, p / 1.2f);
            case FLURRY -> flurry(m, t, dur, len, p);
            case STEP -> step(m, t, dur, len, p);
            case EDGE -> edge(m, t, dur, len, p / 0.9f);
            case WAVE -> wave(m, t, dur, len, p / 0.9f);
            case THRUST -> thrust(m, t, dur, len, p / 1.2f);
            case CLEAVE -> cleave(m, t, dur, len, p / 1.125f);
            case SOVEREIGN -> sovereign(m, t, dur, len, p / 1.2f);
            default -> { return false; }
        }
        return true;
    }

    /** Origin Flash: a white sword appears in the hand, one wide swing, and a crescent taller than a house tears down the lane and leaves the air cut open. */
    private void origin(MagicMesh m, float t, float dur, float L, float s) {
        float swing = smooth((t - 1.5f) / 3.5f), born = 3.2f, go = clamp((t - born) / (dur * 0.45f)), h = clamp((t - born - dur * 0.45f) / (dur - born - dur * 0.45f));
        float a = mix(0.75f, -2.0f, swing), left = 1 - smooth((t - dur * 0.55f) / (dur * 0.25f));       // the swing: from over the right shoulder across to the left knee
        float hx = 0.7f + 0.55f * sin(PI * swing), hy = mix(-0.15f, -0.75f, swing), hz = mix(1.15f, 0.35f, swing);
        float dx = 0.25f + 0.55f * sin(PI * swing), dy = cos(a), dz = -sin(a);
        sword(m, LICHT, hx, hy, hz, dx, dy, dz, 0, 0.043f * s * ease(t / 2), tone(left, WHITE));
        glint(m, hx, hy, hz, 0.7f * s, t, GOLD, 1 - smooth(t / 3.5f));
        if (swing > 0.02f && swing < 1) {                                       // the edge's trail
            for (int i = 0; i <= 12; i++) { float k = swing * i / 12, b = mix(0.75f, -2.0f, k), r = 1.7f * s; m.point(hx + 0.55f * sin(PI * k), mix(-0.15f, -0.75f, k) + cos(b) * r, mix(1.15f, 0.35f, k) - sin(b) * r, 0.45f * s * i / 12f, alpha(i > 9 ? WHITE : GOLD, i / 12f)); }
            m.ribbon(SOFT, false, 0, 0.5f);
        }
        if (go <= 0) return;
        float x = mix(2.2f, L + 0.4f, go) + 1.2f * ease(h), size = ease(go * 2.2f), thin = 1 - smooth(h * 2.2f), uy = 0.86f, uz = 0.51f;
        crescent(m, x, 1.6f, 0, 0.45f, 0.59f, -0.67f, 0, 0.75f, 0.66f, 3.8f * s * size, 1.25f, 2.3f * s * size * thin, GOLD, AMBER, thin);
        crescent(m, x - 1.3f * s, 1.6f, 0, 0.45f, 0.59f, -0.67f, 0, 0.75f, 0.66f, 2.9f * s * size, 1.1f, 0.85f * s * size * thin, PALE, GOLD, 0.8f * thin);
        if (t < born + 6) m.wave(2.2f, 0.1f, 0, 1, 0, 0, 3.0f * s, clamp((t - born) / 6), GOLD);
        float lane = 1 - smooth((t - dur * 0.75f) / (dur * 0.25f));             // what the lower tip ploughed
        cut(m, 0.5f * x + 0.6f, GROUND + 0.05f, -1.35f * s, 0.5f * x - 0.6f, 0, 0, 0.16f * s, AMBER, lane);
        for (int i = 0, n = m.some(10, 4); i < n; i++) { float f = (i + 0.5f) / n, at = x - f * 5 * s; if (at < 1 || thin <= 0) continue; float side = (rnd(i, 3) - 0.5f) * 1.8f; m.streak(STREAK, false, at, 0.25f + side * uy * 1.9f * s, side * uz * 1.9f * s, -(1 + 1.5f * rnd(i, 4)) * s, 0, 0, 0.07f * s, alpha(PALE, thin), alpha(GOLD, 0)); }
        chips(m, x - 0.6f, GROUND, -1.35f * s, 0.9f * s, 1.3f * s, clamp((t - born - 1) / 9), 6, 5, 0.13f * s);
        if (h <= 0) return;
        float open = ease(h * 3.5f), out = 1 - smooth((h - 0.45f) / 0.55f);
        cut(m, L, 0.2f, 0, 0, 3.0f * s * open * uy, 3.0f * s * open * uz, 0.32f * s * out, GOLD, out);           // the cut stays standing
        m.light(L, 0.2f, 0, 1.6f * s, 0xFFFFE9A0, clamp(1 - h * 3.5f));
        sparks(m, L, 0.2f, 0, 2.0f * s, clamp(h * 1.6f), 18, 5, WHITE, GOLD);
    }

    /** One of the barrage's five: an upright fin of light that runs the ground as it flies, so five fanned out read as five blades. */
    private void barrageCut(MagicMesh m, float t, float dur, float L, float s) {
        float k = t / dur, x = Math.max(2.0f, L * k), size = ease(t / 2.5f), left = 1 - smooth((k - 0.78f) / 0.22f);
        crescent(m, x, 0.9f, 0, 0.72f, 0, -0.69f, 0, 1, 0, 2.8f * s * size, 1.25f, 1.7f * s * size, GOLD, UMBER, left);
        if (x > 2.5f) crescent(m, x - 1.3f * s, 0.9f, 0, 0.72f, 0, -0.69f, 0, 1, 0, 2.0f * s * size, 1.15f, 0.7f * s * size, PALE, AMBER, 0.85f * left);
        cut(m, 0.5f * x + 0.5f, GROUND + 0.04f, 0, Math.max(0.2f, 0.5f * x - 0.5f), 0, 0, 0.11f * s, AMBER, left);
        for (int i = -1; i < 2; i += 2) m.streak(STREAK, false, x - 0.6f, 0.9f + i * 2.6f * s * size, 1.8f * s * size, -Math.min(x, 3.6f * s), 0, 0, 0.18f * s, alpha(PALE, left), alpha(GOLD, 0));
        glint(m, 2.0f, -0.1f, 0.45f, 1.4f * s, 0.6f, GOLD, 1 - smooth(t / 3));
        chips(m, x, GROUND, 0, 0.5f * s, 0.9f * s, clamp(k * 1.1f), 4, 8, 0.1f * s);
    }

    /** Conquering Eon: threads of the friends' magic pour into the raised Demon-Dweller, then one slash as wide as the sky carries all their colours down the field. */
    private void eon(MagicMesh m, float t, float dur, float L, float s) {
        float born = dur * 0.22f, go = clamp((t - born) / (dur * 0.55f)), fall = smooth((t - born + 1.5f) / 2.5f), gone = 1 - smooth((t - born - 3) / 4);
        float bx = 0.9f, by = -0.5f, bz = 1.6f, dx = mix(-0.1f, 0.95f, fall), dy = mix(1, -0.15f, fall), dz = mix(0.12f, -0.45f, fall);
        sword(m, DWELL, bx, by, bz, dx, dy, dz, 0, 0.068f * s * ease(t / 2), tone(gone, WHITE));
        for (int c = 0; c < 5; c++) {                                            // the magic drunk in
            int col = hue(c); float k = clamp(t / born), a = c * TAU / 5 + 1.1f, hy = by + (0.6f + 0.5f * c) * s;
            float show = gone * (1 - smooth((t - born) / 2));
            if (show <= 0.03f) continue;
            for (int i = 0; i <= 14; i++) { float f = i / 14f * ease(k * 1.4f), q = 3.4f * s * (1 - f), w = a + f * 3.6f + t * 0.15f; m.point(bx - q * 0.35f + cos(w) * q * 0.3f, mix(by + 1.4f, hy, f) + sin(w) * q * 0.7f, bz + cos(w) * q, 0.16f * s * (0.3f + f), alpha(col, show)); }
            m.ribbon(RIBBON, false, 1.2f, -t * 0.25f);
            m.sprite(SOFT, true, bx, hy, bz, 0.5f * s, 0, alpha(col, show * smooth(k * 2 - 0.6f)));
        }
        glint(m, bx, by + 3.0f * s, bz, 1.2f * s, 0.4f, PALE, span(t, born - 3, born - 1, born - 1, born + 1));
        if (go <= 0) return;
        float x = mix(3.0f, L, go * (1.4f - 0.4f * go)), size = ease(go * 3f), h = clamp((t - born - dur * 0.55f) / (dur - born - dur * 0.55f)), thin = 1 - smooth(h * 1.1f), uy = 0.77f, uz = 0.64f;
        crescent(m, x, 0.6f, 0, 0.45f, 0.57f, -0.69f, 0, uy, uz, 6.0f * s * size, 1.25f, 3.3f * s * size * thin, GOLD, 0xFF7A2A90, thin);
        for (int c = 0; c < 5; c++) {                                            // the drunk colours ride behind the white edge, one band each
            float back = (1.1f + 0.9f * c) * s;
            if (x - back > 1.2f) crescent(m, x - back, 0.6f, 0, 0.45f, 0.57f, -0.69f, 0, uy, uz, (5.6f - 0.55f * c) * s * size, 1.15f, 0.8f * s * size * thin, hue(c), hue(c), thin * (1 - 0.1f * c));
        }
        for (int i = -1; i < 2; i += 2) cut(m, 0.5f * x + 0.5f, GROUND + 0.05f, i * 3.0f * s, 0.5f * x - 0.5f, 0, 0, 0.24f * s, AMBER, thin);
        chips(m, x - 1, GROUND, 0, 3 * s, 2.2f * s, clamp((t - born - 1) / 11), 10, 9, 0.18f * s);
        sparks(m, x, 0.6f, 0, 3.4f * s, clamp(h * 1.5f), 24, 6, WHITE, GOLD);
    }
    private static int hue(int c) { return c == 0 ? 0xFFFF5038 : c == 1 ? 0xFF3C9CFF : c == 2 ? 0xFF3EE070 : c == 3 ? 0xFFC45CFF : 0xFF38E8E8; }

    /** Ripper Cut: two hooked mantis blades lash out from the arms in an X and the air ahead is left raked by their teeth. */
    private void ripper(MagicMesh m, float t, float dur, float L, float s) {
        float out = ease(t / (dur * 0.5f)), left = 1 - smooth((t - dur * 0.65f) / (dur * 0.35f));
        for (int side = -1; side < 2; side += 2) {
            float x = mix(0.9f, L * 0.72f, out), y = side > 0 ? mix(0.9f, -0.75f, out) : mix(-1.1f, 0.55f, out), z = side * mix(1.6f, -0.5f, out);
            sword(m, MANTIS, x, y, z, 0.75f, side > 0 ? 0.5f : -0.25f, -side * 0.55f * (out - 0.3f), side > 0 ? 0 : PI, 0.084f * s, tone(left, WHITE));
            sword(m, MANTIS, 0.75f, -0.85f, side * 0.95f, 0.45f, side > 0 ? 0.9f : 0.35f, side * 0.75f, side > 0 ? 0 : PI, 0.04f * s * ease(t / 2), tone(1 - smooth((t - 4) / 3), WHITE));     // the blades on the limbs
            float y0 = side > 0 ? 0.9f : -1.1f;
            for (int i = 0; i <= 10; i++) { float f = out * i / 10; m.point(mix(1.0f, L, f), mix(y0, -y0 * 0.75f, f) + 0.5f * s * sin(PI * f), side * mix(1.7f, -0.9f, f), 0.33f * s * sin(PI * clamp(i / 10f * 0.92f + 0.04f)), alpha(i > 7 ? MINT : JADE, left)); }
            m.ribbon(SOFT, false, 0, 0.5f);
        }
        float rake = smooth((t - dur * 0.3f) / (dur * 0.2f)), out2 = 1 - smooth((t - dur * 0.75f) / (dur * 0.25f));
        for (int i = -1; i < 2; i++) {                                           // three tooth marks at the far end
            cut(m, L * 0.9f, i * 0.55f * s, i * 0.55f * s, 0.25f, 1.6f * s * rake, -1.6f * s * rake, 0.14f * s, JADE, rake * out2);
        }
        sparks(m, L * 0.9f, 0, 0, 1.2f * s, clamp((t - dur * 0.45f) / (dur * 0.55f)), 9, 11, MINT, JADE);
    }

    /** Blade Flurry: a fan of small steel swords is dealt out and sweeps across the cone, each left, then right, leaving a lattice of cuts. */
    private void flurry(MagicMesh m, float t, float dur, float len, float p) {
        for (int i = 0; i < 6; i++) {
            float side = i % 2 == 0 ? 1 : -1, k = clamp((t - i * 0.9f) / 5.5f), e = smooth(k), fade = 1 - smooth((t - dur + 4) / 4);
            float a = side * mix(1.15f, -0.85f, e), r = len * (0.55f + 0.09f * i) * p, y = -0.75f + 0.29f * i + side * (0.55f - 1.1f * e) * 0.6f;
            float x = cos(a) * r, z = sin(a) * r, open = ease(t / 2.5f);
            if (open > 0) sword(m, SHORT, x * open, y, z * open, cos(a) * 0.8f + side * sin(a) * 0.6f, 0.25f * side, sin(a) * 0.8f - side * cos(a) * 0.6f, side * 0.5f, 0.056f * p, tone(fade, WHITE));
            if (k <= 0) continue;
            for (int j = 0; j <= 10; j++) {
                float f = e * j / 10f, b = side * mix(1.15f, -0.85f, f), q = r + 0.75f * p;
                m.point(cos(b) * q, -0.75f + 0.29f * i + side * (0.55f - 1.1f * f) * 0.6f, sin(b) * q, 0.21f * p * sin(PI * clamp(j / 10f * 0.9f + 0.07f)), alpha(j > 7 ? WHITE : blend(AZURE, ICE, j / 10f), fade));
            }
            m.ribbon(SOFT, false, 0, 0.5f);
        }
        float x = len * 0.92f, snap = smooth((t - 5) / 2), out = 1 - smooth((t - 9) / 5);
        for (int i = 0; i < 4; i++) cut(m, x + 0.15f * i, -0.3f + 0.35f * (i % 3), (i - 1.5f) * 0.75f * p, 0, (i % 2 == 0 ? 0.9f : -0.9f) * p * snap, 0.75f * p * snap, 0.055f * p, AZURE, snap * out);
        sparks(m, x, 0, 0, 1.5f * p, clamp((t - 6) / 8), 10, 2, WHITE, AZURE);
    }

    /** Sword Step: a gust of splinters where he stood, his lunging sword seen again and again along the path, then the cuts he made snap shut one after another. */
    private void step(MagicMesh m, float t, float dur, float L, float p) {
        float e = clamp(t / dur);
        for (int i = 0, n = m.some(9, 4); i < n && t < 7; i++) { float a = i * 2.4f, k = ease(t / 7); point3(m, cos(a) * 0.9f * k, -0.8f + 1.9f * rnd(i, 1), sin(a) * 0.9f * k, 0, 0.6f * p * (1 - k), 0, 0.09f * p * (1 - k), 0, 0.5f, 0.5f, 4, a, AZURE, WHITE, 1); }
        for (int i = 0; i < 4; i++) {                                             // the afterimages, oldest first to go
            float x = L * (0.08f + 0.23f * i), z = i % 2 == 0 ? 1.35f : -1.35f, at = i * 0.6f, keep = t < at ? 0 : 1 - smooth((t - at - 3 - i * 0.8f) / 4);
            if (keep <= 0) continue;
            sword(m, SHORT, x, -0.2f, z * p, 1, 0.05f, -z * 0.15f, PI / 2, 0.07f * p, tone(keep, i == 3 ? WHITE : 0x8FC0FF));
            m.streak(STREAK, false, x - 0.3f, -0.2f, z * p, -1.5f, 0, 0, 0.16f * p, alpha(AZURE, 0.9f * keep), alpha(NAVY, 0));
        }
        cut(m, L / 2, -0.35f, 0, L / 2, 0, 0, 0.1f * p, AZURE, 1 - smooth((e - 0.6f) / 0.4f));
        for (int i = 0; i < 4; i++) {
            float x = L * (0.2f + 0.24f * i), at = 2.5f + i * 1.3f, on = smooth((t - at) / 1.2f), out = 1 - smooth((t - at - 2.5f) / 3.5f);
            if (on <= 0) continue;
            float way = i % 2 == 0 ? 1 : -1, h = (1.45f - 0.08f * i) * p;
            cut(m, x, 0, 0, 0, h * ease(on), way * h * ease(on), 0.12f * p * (1 - 0.4f * smooth((t - at - 1) / 3)), AZURE, out);
            glint(m, x, 0, 0, 0.6f * p, 0.7f, ICE, on * (1 - smooth((t - at - 1) / 2)));
        }
    }

    /** Light Edge: one blade of pure light, no hilt, a broad leaf flying nose up and aslant, two threads winding behind it. */
    private void edge(MagicMesh m, float t, float dur, float L, float s) {
        float x = Math.max(2.2f, L * t / dur), born = ease(t / 2.5f), left = 1 - smooth((t - dur + 3) / 3), tail = Math.min(x, 6.5f * s), roll = t * 0.85f, k = 1.25f * s * born;
        float dx = 0.70f, dy = 0.45f, dz = -0.55f, wy = -0.77f, wz = -0.63f;                       // along the blade and across it
        for (int i = 0; i < 6; i++) {
            float u = (i == 0 ? -2.0f : i == 1 ? -1.4f : i == 2 ? -0.5f : i == 3 ? 0.6f : i == 4 ? 1.6f : 2.6f) * k, w = (i == 0 ? 0.02f : i == 1 ? 0.85f : i == 2 ? 0.72f : i == 3 ? 0.58f : i == 4 ? 0.38f : 0.01f) * k;
            w *= 1.25f;
            float px = x + dx * u, py = 0.7f + dy * u, pz = dz * u;
            m.node(px, py + wy * w, pz + wz * w, 0.4f, 0.4f, alpha(AMBER, left)); m.node(px, py + wy * w * 0.6f, pz + wz * w * 0.6f, 0.4f, 0.4f, alpha(0xFFFFE860, left));
            m.node(px, py, pz, 0.4f, 0.4f, alpha(WHITE, left)); m.node(px, py - wy * w * 0.6f, pz - wz * w * 0.6f, 0.4f, 0.4f, alpha(PALE, left)); m.node(px, py - wy * w, pz - wz * w, 0.4f, 0.4f, alpha(GOLD, left));
        }
        m.net(MOON, false, 5);
        cut(m, x + dx * 0.2f * k, 0.7f + dy * 0.2f * k, dz * 0.2f * k, dx * 2.4f * k, dy * 2.4f * k, dz * 2.4f * k, 0.16f * s, GOLD, left);     // the spine
        float back = x - 1.5f * s, half = 1.6f * s * born;
        for (int side = -1; side < 2; side += 2) {
            for (int i = 0; i <= 14; i++) { float f = i / 14f, a = roll - f * tail * 1.15f, r = half * 0.5f * (1 + 0.8f * f); m.point(back - f * tail, 0.2f + side * cos(a) * r, 0.3f + side * sin(a) * r, 0.22f * s * (1 - f) + 0.01f, alpha(blend(WHITE, GOLD, f * 1.6f), left * (1 - f * f))); }
            m.ribbon(RIBBON, false, 1, -t * 0.2f);
        }
        m.sprite(SOFT, true, x, 0.7f, 0, 1.2f * s, 0, alpha(0xFFFFF090, 0.6f * left));
        glint(m, x + dx * 2.6f * k, 0.7f + dy * 2.6f * k, dz * 2.6f * k, 1.4f * s * born, roll * 0.5f, GOLD, 0.9f * left);
        glint(m, 2.0f, -0.15f, 0.4f, 1.6f * s, 0.8f, PALE, 1 - smooth(t / 4));
    }

    /** Crescent Wave: a broad moon of cutting force lying across the path, horns up, its belly shaving the ground. */
    private void wave(MagicMesh m, float t, float dur, float L, float s) {
        float x = Math.max(1.6f, L * t / dur), size = ease(t / 3), left = 1 - smooth((t - dur + 3) / 3), R = 3.1f * s * size, y = -0.7f;
        crescent(m, x, y, 0, 0.55f, -0.835f, 0, 0, 0, 1, R, 1.3f, 1.55f * s * size, AZURE, NAVY, left);
        if (x > 2.6f) crescent(m, x - 1.6f * s, y + 0.1f, 0, 0.55f, -0.835f, 0, 0, 0, 1, R * 0.72f, 1.2f, 0.55f * s * size, ICE, AZURE, 0.9f * left);
        for (int i = -1; i < 2; i += 2) {                                        // the horns draw two threads
            m.streak(STREAK, false, x - 1.3f * s, y + 1.9f * s * size, i * R * 0.96f, -Math.min(x - 1.3f, 3.5f * s), 0.1f, 0, 0.12f * s, alpha(ICE, left), alpha(AZURE, 0));
        }
        cut(m, 0.5f * x + 0.4f, GROUND + 0.05f, 0, 0.5f * x - 0.4f, 0, 0, 0.28f * s, NAVY, left);
        for (int i = 0, k = m.some(10, 4); i < k; i++) { float f = frac(t / 7 + rnd(i, 4)), z = (i % 2 == 0 ? 1 : -1) * (0.3f + f * 1.6f * s + 0.6f * rnd(i, 5)); rock(m, x - 0.4f - f * 2.0f * s, GROUND + 4 * f * (1 - f) * 1.2f * s, z, 0.17f * s * (1 - f) * left, i + t * 0.5f, DIRT, CLAY); }
    }

    /** Light Thrust: a needle of light stabs nine blocks in an instant, and the air it pierces opens in square-cut diamonds. */
    private void thrust(MagicMesh m, float t, float dur, float L, float s) {
        float reach = mix(1.2f, L, ease(t / 2.5f)), out = 1 - smooth((t - dur * 0.6f) / (dur * 0.4f)), thin = 1 - 0.6f * smooth((t - 3) / (dur - 3));
        for (int o = 0; o < 3; o++) {
            for (int i = 0; i <= 16; i++) {
                float f = i / 16f, x = mix(0.5f, reach + 1.3f, f), near = 1 - smooth(x / 2.6f), w = (o == 0 ? 0.42f : o == 1 ? 0.19f : 0.08f) * s * thin * (float) Math.pow(Math.max(0, sin(PI * clamp(f * 0.86f + 0.1f))), 0.6f);
                m.point(x, -0.35f * near, 0.55f * near, i == 16 ? 0.004f : w, alpha(o == 0 ? AMBER : o == 1 ? GOLD : WHITE, out * (o == 0 ? 0.6f : 1)));
            }
            m.ribbon(o == 0 ? SOFT : RIBBON, false, o, -t * 0.3f);
        }
        for (int i = 0; i < 4; i++) {
            float x = 1.8f + (L - 2.4f) * i / 3f, age = t - i * 0.6f;
            if (age < 0 || x > reach + 0.5f) continue;
            float r = (0.35f + (0.95f + 0.15f * i) * ease(age / 8)) * s, left = 1 - smooth((age - 4) / (dur - 6));
            for (int j = 0; j <= 4; j++) { float a = j * PI / 2; m.point(x, cos(a) * r * 1.25f, sin(a) * r, 0.13f * s * left + 0.008f, alpha(j % 2 == 0 ? WHITE : GOLD, left)); }
            m.ribbon(RIBBON, false, 2, 0);
            for (int j = 0; j < 4; j++) { float a = j * PI / 2; point3(m, x, cos(a) * r * 1.25f, sin(a) * r, 0, cos(a) * 0.55f * r, sin(a) * 0.55f * r, 0.1f * s * left, 0, 0.3f, 0.35f, 4, 0, AMBER, PALE, left); }
        }
        glint(m, 0.8f, -0.3f, 0.6f, 1.0f * s, 0, GOLD, 1 - smooth(t / 4));
        glint(m, reach + 0.9f, 0, 0, 1.6f * s, 0.78f, GOLD, span(t, 1, 3, 6, dur - 4));
        sparks(m, L, 0, 0, 1.6f * s, clamp((t - 2) / (dur - 2)), 14, 13, WHITE, GOLD);
    }

    /** Rising Cleave: a great sword is dragged up from the ground, and a lip of force climbs away from it, lifting the earth with it. */
    private void cleave(MagicMesh m, float t, float dur, float L, float s) {
        float up = smooth((t - 0.5f) / 4.5f), a = mix(2.45f, 0.05f, up), keep = 1 - smooth((t - 7) / 4);
        float hx = 0.9f, hy = mix(-1.0f, 0.1f, up), hz = 1.25f, dx = sin(a), dy = cos(a);
        sword(m, GREAT, hx, hy, hz, dx, dy, 0.18f, PI / 2.6f, 0.045f * s * ease(t / 1.5f), tone(keep, WHITE));
        for (int i = 0; i <= 12; i++) { float k = up * i / 12, b = mix(2.45f, 0.05f, k), r = 1.6f * s; m.point(0.9f + sin(b) * r, mix(-1.0f, 0.1f, k) + cos(b) * r, hz + 0.18f * r, 0.42f * s * i / 12f, alpha(i > 9 ? WHITE : AZURE, i / 12f * keep)); }
        m.ribbon(SOFT, false, 0, 0.5f);
        float go = clamp((t - 2) / 8), h = clamp((t - 10) / (dur - 10)), x = mix(1.3f, L, ease(go)), y = mix(GROUND + 0.35f, 1.9f * s, ease(go)) + 0.5f * ease(h), R = mix(1.2f, 2.6f, ease(go)) * s, left = 1 - smooth(h);
        if (go <= 0) return;
        crescent(m, x, y + 0.5f * s, 0, 0.42f, 0.91f, 0, 0, 0, 1, R, 1.35f, 1.25f * s, ICE, AZURE, left);      // the climbing edge, horns down
        for (int i = -1; i < 2; i++) crescent(m, x - 0.9f * s, y - 0.75f * s, i * 1.25f * s, 0.42f, 0.91f, 0, 0, 0, 1, 0.75f * s, 1.3f, 0.3f * s, ICE, AZURE, 0.9f * left);
        for (int i = 0, k = m.some(11, 5); i < k; i++) {                         // what hangs under it, still rising
            float b = (i * 2f / (k - 1) - 1) * 1.1f, z = sin(b) * R, q = y - 1.0f * s * (1 - cos(b)) - 0.4f * s, high = (q - GROUND) * (0.45f + 0.55f * frac(rnd(i, 2) + t * 0.13f));
            if (high > 0.2f) m.streak(STREAK, false, x + (cos(b) - 1) * 0.6f - 0.3f * rnd(i, 3), q, z, 0, -high, 0, 0.1f * s, alpha(ICE, left), alpha(AZURE, 0));
        }
        cut(m, 0.5f * x + 0.4f, GROUND + 0.05f, 0, 0.5f * x - 0.4f, 0, 0, 0.2f * s, NAVY, 1 - smooth((t - 9) / 5));
        chips(m, x, GROUND, 0, 1.8f * s, 3.0f * s, clamp((t - 3) / (dur - 3)), 14, 21, 0.19f * s);
    }

    /** Sovereign Blade: a king's sword of light, long as the lane, rises over him and comes down flat along twenty blocks. */
    private void sovereign(MagicMesh m, float t, float dur, float L, float s) {
        float lift = ease(t / 2.2f), slam = clamp((t - 3) / 3), fall = slam * slam, keep = 1 - smooth((t - dur + 4) / 4), size = (L - 4.6f) / 94f * s;
        float a = mix(-0.22f, PI / 2, fall), x = mix(1.4f, 4.6f, fall), y = mix(2.3f + 0.3f * lift, GROUND + 0.75f * s, fall);
        sword(m, KING, x, y, 0, sin(a), cos(a), 0, 0.85f * fall, size * mix(0.55f, 1, lift) * mix(1.3f, 1, fall), tone(keep * ease(t / 1.2f), WHITE));
        if (t < 4) for (int i = 0, n = m.some(10, 5); i < n; i++) { float k = frac(t / 3 + rnd(i, 1)), z = (rnd(i, 2) - 0.5f) * 5; m.streak(STREAK, false, 1.2f, 0.5f + 4.5f * k, z, 0, 1.2f, 0, 0.07f, alpha(PALE, 0.9f), alpha(GOLD, 0)); }
        if (slam > 0.15f && slam < 1) { for (int i = 0; i <= 12; i++) { float b = mix(-0.22f, a, i / 12f), r = 9 * s; m.point(2 + sin(b) * r, mix(2.6f, y, i / 12f) + cos(b) * r, 0, 2.4f * s * i / 12f, alpha(GOLD, 0.7f * i / 12f)); } m.blade(SOFT, false, 0, 0.5f, 0, 0, 1); }
        float h = clamp((t - 6) / (dur - 6));
        if (t < 5.5f) return;
        float grow = ease((t - 5.5f) / 3), out = 1 - smooth((t - 13) / (dur - 13));
        for (int side = -1; side < 2; side += 2) {                               // the lane's two walls of light
            for (int i = 0; i <= 22; i++) {
                float f = i / 22f, xx = mix(2.5f, L + 0.5f, f), top = (2.0f + 2.6f * rnd(i + side * 40, 7) * (i % 2)) * s * grow * (0.3f + 0.7f * out) * (f < 0.06f || f > 0.97f ? 0.3f : 1);
                m.node(xx, GROUND, side * 1.6f * s, 0.5f, 0.5f, alpha(WHITE, out)); m.node(xx, GROUND + top * 0.4f, side * 2.0f * s, 0.5f, 0.5f, alpha(GOLD, out)); m.node(xx, GROUND + top, side * 2.8f * s, 0.5f, 0.5f, alpha(AMBER, 0.25f * out));
            }
            m.net(SOFT, false, 3);
            cut(m, (2 + L) / 2, GROUND + 0.12f, side * 1.6f * s, (L - 2) / 2, 0, 0, 0.14f * s, AMBER, out);
        }
        for (int i = 0; i < 5; i++) {                                            // pillars of light, pair after pair down the lane
            float k = ease((t - 5.5f - i * 0.7f) / 3), high = (4.2f + 0.8f * i) * s * k * (0.35f + 0.65f * out), xx = 5.0f + (L - 6) * i / 4f;
            if (high > 0.1f && out > 0.02f) for (int side = -1; side < 2; side += 2) point3(m, xx, GROUND, side * 2.15f * s, 0, high, side * 0.25f * high, 0.34f * s * out + 0.02f, 0.26f * s * out, 0.55f, 0.5f, 4, 0.78f, AMBER, WHITE, out);
        }
        for (int i = 0; i < 5; i++) chips(m, 3 + (L - 3) * i / 4f, GROUND, 0, 2.6f * s, 2.0f * s, clamp((t - 5.5f - i * 0.4f) / 9), 4, 30 + i, 0.22f * s);
        for (int i = 0, n = m.some(14, 6); i < n; i++) { float k = clamp(h * 1.3f - 0.2f * rnd(i, 8)), xx = 2 + (L - 2) * rnd(i, 9), z = (rnd(i, 10) - 0.5f) * 2.4f * s; if (k < 1) point3(m, xx, GROUND + 0.3f + 3.4f * s * ease(k) * rnd(i, 11), z, 0, 0.7f * s * (1 - k), 0, 0.14f * s * (1 - k), 0, 0.5f, 0.5f, 4, i, GOLD, WHITE, 1); }
        m.light(L, GROUND + 0.5f, 0, 2.4f * s, 0xFFFFE08A, clamp(1 - (t - 6) / 6));
    }

    // ------------------------------------------------------------------ zones
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        switch (spell) {
            case BARRAGE -> barrageStand(m, t, dur, r);
            case DWELLER -> dweller(m, t, dur, r / 1.5f);
            case DESTROYER -> destroyer(m, t, dur, r / 1.5f);
            case WARD -> ward(m, t, dur, r);
            case STORM -> storm(m, t, dur, r / 5);
            case SKYFALL -> skyfall(m, t, dur, r * 1.37f);
            default -> { return false; }
        }
        return true;
    }

    /** Barrage, round the caster: five of Licht's swords push up out of the ground, leaning outward, joined by a five-pointed star of cuts. */
    private void barrageStand(MagicMesh m, float t, float dur, float r) {
        float R = r * 0.82f, gone = 1 - smooth((t - dur + 6) / 6);
        for (int i = 0; i < 5; i++) {
            float a = i * TAU / 5 + 0.5f, c = cos(a), d = sin(a), at = i * 1.4f, up = ease((t - at) / 5);
            if (up <= 0) continue;
            float y = mix(-1.9f, 0.55f, up) + 0.9f * smooth((t - dur + 8) / 8);
            sword(m, LICHT, c * R, y, d * R, c * 0.22f, 1, d * 0.22f, -a, 0.047f, tone(gone, WHITE));
            m.streak(STREAK, false, c * R, 0, d * R, c * 0.6f, 3.6f * ease((t - at) / 3), d * 0.6f, 0.24f, alpha(GOLD, 0.8f * gone * (1 - smooth((t - at - 5) / 8))), alpha(PALE, 0));
            float b = (i + 2) * TAU / 5 + 0.5f, on = smooth((t - 6 - i) / 4);
            cut(m, c * R * (1 - on / 2) + cos(b) * R * on / 2, 0.06f, d * R * (1 - on / 2) + sin(b) * R * on / 2, (cos(b) - c) * R * on / 2, 0, (sin(b) - d) * R * on / 2, 0.09f, AMBER, on * gone);
            chips(m, c * R, 0, d * R, 0.8f, 0.9f, clamp((t - at) / 9), 4, 40 + i, 0.12f);
        }
        sparks(m, 0, 1.6f, 0, r, clamp((t - 12) / (dur - 12)), 14, 17, WHITE, GOLD);
    }

    /** Demon-Dweller drawn: the grimoire swings round him open, and the white sword climbs out of its pages and goes to his hand. */
    private void dweller(MagicMesh m, float t, float dur, float s) {
        float k = clamp(t / dur), a = 2.4f - 2.0f * smooth(k), open = ease(t / 6), give = smooth((t - dur * 0.68f) / (dur * 0.22f)), gone = 1 - smooth((t - dur + 4) / 4);
        float bx = cos(a) * 1.55f * s, bz = sin(a) * 1.55f * s, by = 0.6f + 0.3f * ease(t / 8);
        book(m, bx, by, bz, -cos(a), -sin(a), open, 0.043f * s, gone);
        float rise = ease((t - 4) / (dur * 0.42f));
        if (rise > 0) {                                                          // hilt first: out of the page, point last
            float y = by + 0.3f + 1.45f * rise * s, x = mix(bx * 0.94f, cos(a) * 0.62f * s, give), z = mix(bz * 0.94f, sin(a) * 0.62f * s, give), size = 0.046f * s;
            PaintFigure.rest();
            DWELL.draw(m, x, mix(y, 1.05f, give), z, size, -a - PI / 2, PI, give > 0 ? -99 : -(y - by - 0.3f), 99, 0.12f, tone(gone, WHITE));
            glint(m, x, mix(y, 1.05f, give) + 0.45f * s, z, 0.8f * s, 0.3f, GOLD, span(t, dur * 0.5f, dur * 0.56f, dur * 0.62f, dur * 0.8f));
        }
        for (int i = 0, n = m.some(6, 3); i < n; i++) {                           // light standing up from the open pages
            float f = (i - 2.5f) * 0.2f * s, on = span(t, 2, 5, dur * 0.55f, dur * 0.75f);
            m.streak(STREAK, false, bx - sin(a) * f, by, bz + cos(a) * f, -sin(a) * f * 0.8f, (1.2f + 0.8f * rnd(i, 1)) * s * on, cos(a) * f * 0.8f, 0.09f * s, alpha(GOLD, 0.85f * on), alpha(PALE, 0));
        }
        motes(m, 0, 0.1f, 0, 1.6f * s, 2.0f, clamp((t - 6) / (dur - 6)), 16, 3, GOLD);
    }

    /** An open book at x y z, its pages toward (fx, fz). */
    private void book(MagicMesh m, float x, float y, float z, float fx, float fz, float open, float size, float keep) {
        PaintFigure.rest();
        float fold = (1 - open) * 1.45f + 0.18f;
        PaintFigure.bend(1, 0, fold, 0); PaintFigure.bend(2, 0, -fold, 0);
        BOOK.draw(m, x, y, z, size, (float) Math.atan2(fx, fz), -0.35f, -99, 99, 0.1f, tone(keep, WHITE));
    }

    private static void motes(MagicMesh m, float x, float y, float z, float wide, float high, float e, int many, int salt, int colour) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, n = m.some(many, many / 3); i < n; i++) {
            float a = i * 2.39996f, q = wide * (0.35f + 0.65f * rnd(i, salt)), s = 0.075f * (0.5f + rnd(i, salt + 1)) * (1 - e * e);
            point3(m, x + cos(a) * q, y + high * (rnd(i, salt + 2) * 0.6f + 0.6f * ease(e)) - s, z + sin(a) * q, 0, 2.4f * s, 0, 0.7f * s, 0, 0.5f, 1, 4, a, colour, WHITE, 1);
        }
    }

    /** Demon-Destroyer drawn: loose pages whirl up round him and the white sword is put together between them, pommel to point; the clover lights and throws its four leaves of light over the ground. */
    private void destroyer(MagicMesh m, float t, float dur, float s) {
        float a = 0.5f + 1.1f * smooth(t / dur), made = smooth((t - 3) / (dur * 0.45f)), gone = 1 - smooth((t - dur + 4) / 4), give = smooth((t - dur * 0.75f) / (dur * 0.2f));
        float R = mix(1.6f, 1.15f, give) * s, x = cos(a) * R, z = sin(a) * R, size = 0.05f * s, y = 0.98f;
        float low = -20 * size, high = 45 * size;
        glint(m, x, y, z, 1.1f * s, t * 0.3f, GOLD, 1 - smooth((t - 3) / 5));
        for (int i = 0; i <= 24; i++) { float b = i * TAU / 24, q = R * ease(t / 3); m.point(cos(b) * q, 0.06f, sin(b) * q, 0.07f * s, alpha(i % 6 < 3 ? PALE : GOLD, 1 - smooth((t - dur * 0.4f) / (dur * 0.2f)))); }
        m.ribbon(RIBBON, false, 3, -t * 0.03f);
        if (made > 0) { PaintFigure.rest(); DESTROY.draw(m, x, y, z, size, -a - PI / 2, 0, -99, mix(low, high, made), 0.15f, tone(gone, WHITE)); }
        if (made > 0 && made < 1) cut(m, x, y + mix(low, high, made), z, -sin(a) * 0.55f * s, 0, cos(a) * 0.55f * s, 0.07f * s, GOLD, 1);
        for (int i = 0, n = m.some(16, 7); i < n; i++) {                          // the pages
            float k = clamp((t - i * 0.25f) / (dur * 0.62f));
            if (k <= 0 || k >= 1) continue;
            float b = i * 2.39996f + t * 0.42f, q = (1.3f - 0.9f * k) * s, py = 0.1f + 2.4f * frac(rnd(i, 5) + k * 0.7f), px = x + cos(b) * q, pz = z + sin(b) * q, w = 0.17f * s * sin(PI * k);
            float ux = -sin(b) * w, uz = cos(b) * w, tip = 0.6f * sin(t * 0.7f + i);
            m.node(px - ux, py - w * 1.2f, pz - uz, 0.4f, 0.4f, 0xFFFFF6D8); m.node(px + ux, py - w * 1.2f + tip * w, pz + uz, 0.4f, 0.4f, 0xFFE8D8A8);
            m.node(px - ux, py + w * 1.2f, pz - uz, 0.4f, 0.4f, 0xFFFFFFF4); m.node(px + ux, py + w * 1.2f + tip * w, pz + uz, 0.4f, 0.4f, 0xFFF6E8B8);
            m.net(MOON, false, 2);
        }
        float flash = span(t, dur * 0.5f, dur * 0.56f, dur * 0.62f, dur * 0.82f);
        glint(m, x, y - 1.2f * size, z, 1.3f * s, 0.78f, GOLD, flash);
        float wave = clamp((t - dur * 0.55f) / (dur * 0.35f));
        if (wave > 0 && wave < 1) for (int leaf = 0; leaf < 4; leaf++) {          // the clover on the ground, opening: what was laid on him is let go
            float c = leaf * PI / 2 + PI / 4, reach = 2.3f * s * ease(wave), left = 1 - smooth((wave - 0.4f) / 0.6f);
            for (int i = 0; i <= 12; i++) { float u = i / 12f * TAU, q = reach * (0.5f - 0.5f * cos(u)), side = reach * 0.42f * sin(u) * (1 - 0.25f * (float) Math.pow(0.5f - 0.5f * cos(u), 6)); m.point(cos(c) * q - sin(c) * side, 0.08f, sin(c) * q + cos(c) * side, 0.11f * s * left + 0.01f, alpha(i > 3 && i < 9 ? PALE : GOLD, left)); }
            m.ribbon(RIBBON, false, 1, 0);
        }
    }

    /** A sword made only of light: pale see-through body, bright edges; point down, its flat across (ux, uz). */
    private static void spectre(MagicMesh m, float x, float y, float z, float ux, float uz, float l, float left) {
        if (left < 0.04f) return;
        for (int i = 0; i < 4; i++) {
            float h = i == 0 ? 0 : i == 1 ? 0.2f : i == 2 ? 0.7f : 0.72f, w = (i == 0 ? 0.005f : i == 1 ? 0.19f : i == 2 ? 0.17f : 0.13f) * l, py = y + h * l;
            m.node(x - ux * w, py, z - uz * w, 0.4f, 0.4f, alpha(NAVY, left)); m.node(x - ux * w * 0.55f, py, z - uz * w * 0.55f, 0.4f, 0.4f, alpha(AZURE, left)); m.node(x, py, z, 0.4f, 0.4f, alpha(WHITE, left));
            m.node(x + ux * w * 0.55f, py, z + uz * w * 0.55f, 0.4f, 0.4f, alpha(AZURE, left)); m.node(x + ux * w, py, z + uz * w, 0.4f, 0.4f, alpha(NAVY, left));
        }
        m.net(MOON, false, 5);
        for (int side = -1; side < 2; side += 2) {
            m.point(x, y, z, 0.006f, alpha(NAVY, left)); m.point(x + side * ux * 0.19f * l, y + 0.2f * l, z + side * uz * 0.19f * l, 0.028f * l, alpha(NAVY, left)); m.point(x + side * ux * 0.14f * l, y + 0.71f * l, z + side * uz * 0.14f * l, 0.028f * l, alpha(NAVY, left));
            m.ribbon(RIBBON, false, 1, 0);
            m.point(x, y + 0.74f * l, z, 0.06f * l, alpha(AZURE, left)); m.point(x + side * ux * 0.28f * l, y + 0.7f * l, z + side * uz * 0.28f * l, 0.03f * l, alpha(NAVY, left)); m.ribbon(RIBBON, false, 1, 0);
        }
        m.point(x, y + 0.74f * l, z, 0.055f * l, alpha(AZURE, left)); m.point(x, y + l, z, 0.055f * l, alpha(NAVY, left)); m.ribbon(RIBBON, false, 1, 0);
    }

    /** Blade Ward: five blades of light stand guard round him, point down, turning slowly; now and then one lashes out. */
    private void ward(MagicMesh m, float t, float dur, float r) {
        float R = 1.3f * Math.max(1, r), in = ease(t / 9), gone = 1 - smooth((t - dur + 10) / 10);
        for (int i = 0; i < 5; i++) {
            float a = i * TAU / 5 + t * 0.075f, c = cos(a), d = sin(a), lash = span(frac((t - i * 8) / 40f) * 40, 0, 2, 3, 8) * (t > 9 ? 1 : 0), q = R * (mix(0.45f, 1, in) + 0.3f * lash), y = 0.14f + 0.08f * sin(t * 0.13f + i * 2) - 0.5f * (1 - in);
            spectre(m, c * q, y, d * q, -d, c, 1.4f, gone * in);
            for (int j = 0; j <= 7; j++) { float b = a - 0.95f * j / 7f; m.point(cos(b) * q, y + 0.7f, sin(b) * q, 0.085f * (1 - j / 7f) + 0.004f, alpha(AZURE, 0.75f * gone * (1 - j / 7f))); }
            m.ribbon(SOFT, false, 0, 0.5f);
            if (lash > 0.05f) cut(m, c * (q + 0.3f), y + 0.8f, d * (q + 0.3f), -d * 0.75f, 0.45f, c * 0.75f, 0.075f, AZURE, lash * gone);
        }
        for (int i = 0; i <= 30; i++) { float a = i * TAU / 30; m.point(cos(a) * R * in, 0.05f, sin(a) * R * in, 0.055f, alpha(i % 6 < 4 ? AZURE : ICE, 0.7f * gone)); }
        m.ribbon(RIBBON, false, 4, -t * 0.02f);
    }

    /** Sword Storm: a great wheel of swords, long ones outside and short ones inside turning the other way; every second they all stab outward together. */
    private void storm(MagicMesh m, float t, float dur, float s) {
        float in = ease(t / 10), gone = smooth((t - dur + 10) / 10), beat = frac((t + 5) / 20f) * 20, stab = t < 14 ? 0 : span(beat, 2, 5, 6, 11);
        for (int ring = 0; ring < 2; ring++) {
            int n = ring == 0 ? 7 : 5; float way = ring == 0 ? 1 : -1.35f, R = (ring == 0 ? 3.0f : 1.7f) * s * (in + (ring == 0 ? 0.2f : 0.1f) * stab + 0.35f * gone), y = ring == 0 ? 0.85f : 0.42f;
            for (int i = 0; i < n; i++) {
                float a = i * TAU / n + way * t * 0.17f, c = cos(a), d = sin(a), lead = way > 0 ? 1 : -1, yy = y + 0.14f * sin(t * 0.3f + i * 2.1f) + 1.6f * gone;
                float dx = c * 0.86f - d * 0.5f * lead, dz = d * 0.86f + c * 0.5f * lead;
                if (ring == 0) sword(m, GREAT, c * R, yy, d * R, dx, -0.06f, dz, 0.5f * lead, 0.033f * s, tone(1 - gone, WHITE));
                else sword(m, SHORT, c * R, yy, d * R, dx, 0.02f, dz, 0.5f * lead, 0.05f * s, tone(1 - gone, WHITE));
                float tip = R + (ring == 0 ? 1.45f : 0.95f) * s;
                for (int j = 0; j <= 9; j++) { float b = a + (ring == 0 ? 0.48f : 0.62f) * lead - way * 1.05f * j / 9f; m.point(cos(b) * tip, yy, sin(b) * tip, (ring == 0 ? 0.24f : 0.15f) * s * (1 - j / 9f) + 0.004f, alpha(blend(ICE, AZURE, j / 5f), in * (1 - gone) * (1 - j / 10f))); }
                m.ribbon(SOFT, false, 0, 0.5f);
                if (ring == 0 && stab > 0.05f) { float e = a + 0.45f * lead; cut(m, cos(e) * 4.2f * s, yy, sin(e) * 4.2f * s, -sin(e) * 0.9f * s, 0.55f * s, cos(e) * 0.9f * s, 0.11f * s, AZURE, stab * (1 - gone)); }
            }
        }
        float pulse = t < 14 ? clamp(t / 14) : beat / 20;
        for (int i = 0, n = m.some(14, 6); i < n && gone < 1; i++) { float a = i * TAU / n + t * 0.03f, q = (1.2f + 3.8f * ease(pulse)) * s; m.streak(STREAK, false, cos(a) * q, 0.08f, sin(a) * q, -cos(a) * 0.9f * s, 0, -sin(a) * 0.9f * s, 0.07f * s, alpha(ICE, 0.9f * (1 - pulse) * (1 - gone)), alpha(AZURE, 0)); }
    }

    // ------------------------------------------------------------------ bursts
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        switch (spell) {
            case EON -> verdict(m, t, dur, p / 1.5f);
            case EDGE -> edgeHit(m, t, dur, p * 2.7f);
            case WAVE -> breaker(m, t, dur, p / 0.83f);
            default -> { return false; }
        }
        return true;
    }

    /** Conquering Eon where it lands: the Demon-Dweller, grown tall as a tree, drives down point first and gives the drunk colours back in blades of light. */
    private void verdict(MagicMesh m, float t, float dur, float s) {
        float floor = -1, down = clamp(t / 4.5f), h = clamp((t - 4.5f) / (dur - 4.5f)), gone = 1 - smooth((h - 0.55f) / 0.45f), size = 0.135f * s;
        float y = floor + 44 * size + 8 * (1 - down * down) - 0.35f * ease(h * 6);
        sword(m, DWELL, 0, y, 0, 0.0001f, -1, 0, 0, size, tone(gone, WHITE));
        for (int i = 0, n = m.some(8, 4); i < n && down < 1; i++) { float a = i * TAU / n; m.streak(STREAK, false, cos(a) * 0.6f * s, y - 1, sin(a) * 0.6f * s, 0, 3.4f, 0, 0.09f * s, alpha(PALE, 0.9f), alpha(GOLD, 0)); }
        if (h <= 0) return;
        for (int i = 0; i < 10; i++) {                                           // the colours go out: spikes of them, two to each
            float a = i * TAU / 10 + 0.3f, k = ease((h - 0.02f * (i % 2)) * 3.2f), d = (0.8f + 2.0f * k) * s, left = 1 - smooth((h - 0.45f) / 0.5f), tall = (i % 2 == 0 ? 3.4f : 2.2f) * s * k * left;
            point3(m, cos(a) * d, floor, sin(a) * d, cos(a) * tall * 0.45f, tall, sin(a) * tall * 0.45f, 0.36f * s * left, 0.18f * s, 0.25f, 0.4f, 4, a, hue(i % 5), WHITE, left);
            cut(m, cos(a) * d * 0.6f, floor + 0.06f, sin(a) * d * 0.6f, cos(a) * d * 0.6f, 0, sin(a) * d * 0.6f, 0.12f * s, hue(i % 5), left);
        }
        m.light(0, 0.4f, 0, 2.6f * s, 0xFFFFF0B0, clamp(1 - h * 3.5f));
        cut(m, 0, floor + 3.5f, 0, 0, 3.8f * s, 0, 0.55f * s * (1 - smooth(h * 2.2f)), GOLD, 1 - smooth(h * 2.2f));
        chips(m, 0, floor, 0, 3.0f * s, 2.6f * s, clamp(h * 1.5f), 16, 50, 0.2f * s);
        motes(m, 0, floor, 0, 1.8f * s, 4.5f * s, clamp((h - 0.2f) / 0.8f), 24, 9, GOLD);
    }

    /** Light Edge strikes: two razor lines open crosswise through the body, the blade stands up out of it and breaks into splinters. */
    private void edgeHit(MagicMesh m, float t, float dur, float s) {
        float e = clamp(t / dur), open = ease(t / 2), left = 1 - smooth((e - 0.45f) / 0.45f), spread = 1 + 0.4f * smooth((t - 4) / 8);
        float o = s * open * spread;
        cut(m, 0, 0.4f, 0, 0.55f * o, 1.6f * o, -1.6f * o, 0.42f * s * left, GOLD, left);
        cut(m, 0, 0.4f, 0, -0.55f * o, 1.1f * o, 1.6f * o, 0.3f * s * left, AMBER, left);
        float up = ease(t / 3);
        if (left > 0.02f) point3(m, 0, -0.8f, 0, 0, 3.6f * s * up, 0, 0.36f * s * left, 0.12f * s * left, 0.3f, 0.35f, 4, 0.5f + t * 0.1f, AMBER, WHITE, left);
        for (int i = 0, n = m.some(14, 6); i < n; i++) {
            float x = way(i, n, 0), y = way(i, n, 1), z = way(i, n, 2), d = (0.3f + 1.6f * ease(e * 1.6f) * (0.6f + 0.5f * rnd(i, 2))) * s, l = (0.7f + 0.5f * rnd(i, 3)) * s * (1 - smooth((e - 0.45f) / 0.55f));
            if (l > 0.03f) point3(m, x * d, 0.3f + y * d - 1.3f * e * e, z * d, x * l, y * l, z * l, l * 0.2f, 0, 0.3f, 0.35f, 4, i + e * 5, GOLD, WHITE, 1);
        }
        glint(m, 0, 0.4f, 0, 2.2f * s, 0.55f, PALE, 1 - smooth(e * 2.6f));
        m.wave(0, -0.9f, 0, 0, 1, 0, 1.8f * s, clamp(e * 2.4f), GOLD);
    }

    /** Crescent Wave breaks: the moon splits into four that spin outward like a saw, to the two and a half blocks. */
    private void breaker(MagicMesh m, float t, float dur, float s) {
        float e = clamp(t / dur), k = ease(e * 2), left = 1 - smooth((e - 0.5f) / 0.5f), floor = -1;
        for (int i = 0; i < 4; i++) {
            float a = i * PI / 2 + 2.2f * k + 0.3f, c = cos(a), d = sin(a), R = (0.5f + 2.0f * k) * s, y = floor + 0.35f + (i % 2 == 0 ? 0.25f : 1.0f) * s * k;
            float fx = c * 0.85f - d * 0.52f, fz = d * 0.85f + c * 0.52f;                       // thrown outward and round
            crescent(m, c * R, y, d * R, fx, 0, fz, -fz * 0.82f, i % 2 == 0 ? 0.57f : -0.57f, fx * 0.82f, (0.6f + 0.8f * k) * s, 1.35f, 0.75f * s * (1 - 0.5f * e), i % 2 == 0 ? AZURE : ICE, i % 2 == 0 ? NAVY : AZURE, left);
            cut(m, c * R * 0.6f, floor + 0.05f, d * R * 0.6f, c * R * 0.5f, 0, d * R * 0.5f, 0.13f * s, NAVY, left);
        }
        float rise = ease(t / 4), high = 1 - smooth((e - 0.45f) / 0.45f);                        // the wave rears up over its mark
        crescent(m, 0, floor + 0.8f + 3.2f * s * rise, 0, 0, 1, 0, 0.45f, 0, 0.89f, 2.8f * s, 1.3f, 1.35f * s * high, AZURE, NAVY, high);
        crescent(m, 0, floor + 0.5f + 2.1f * s * rise, 0, 0, 1, 0, 0.89f, 0, -0.45f, 2.0f * s, 1.3f, 0.8f * s * high, ICE, AZURE, high);
        for (int i = 0, n = m.some(7, 4); i < n; i++) { float a = i * 2.39996f, q = 1.4f * s * rnd(i, 3), up = (0.9f + 1.0f * rnd(i, 4)) * s * ease(e * 2.4f); cut(m, cos(a) * q, floor + up * 0.8f, sin(a) * q, 0, up * 0.7f, 0, 0.09f * s, AZURE, left); }
        sparks(m, 0, 0.3f, 0, 2.5f * s, clamp(e * 1.5f), 14, 23, WHITE, AZURE);
        chips(m, 0, floor, 0, 2.4f * s, 1.2f * s, e, 10, 61, 0.14f * s);
    }

    /** Skyfall: a slit of night opens overhead, a sword drops out of it and stands in the earth, splitting it four ways. */
    private void skyfall(MagicMesh m, float t, float dur, float s) {
        float floor = 0, down = clamp(t / 2.6f), h = clamp((t - 2.6f) / (dur - 2.6f)), gone = 1 - smooth((t - dur + 6) / 6), size = 0.11f * s, sky = 6.4f * s;
        float tipAt = floor + mix(3.2f, -0.45f, down * down), y = tipAt + 45 * size;
        float open = span(t, -1, 1.2f, dur - 8, dur - 2);
        if (open > 0.02f) {                                                      // the rift
            for (int i = 0; i <= 8; i++) {                                       // the dark of it
                float f = i / 4f - 1, w = 0.55f * (1 - f * f) * open * s, jag = (i % 2 == 0 ? 0.16f : -0.16f) * s * (1 - f * f), px = f * 0.6f * s, pz = f * 2.1f * s * mix(0.4f, 1, open);
                m.node(px, sky + jag + w, pz, 0.4f, 0.4f, 0xFF3A1470); m.node(px, sky + jag, pz, 0.4f, 0.4f, 0xFF0C0418); m.node(px, sky + jag - w, pz, 0.4f, 0.4f, 0xFF3A1470);
            }
            m.net(MOON, false, 3);
            for (int lip = -1; lip < 2; lip += 2) {
                for (int i = 0; i <= 8; i++) { float f = i / 4f - 1, w = 0.6f * (1 - f * f) * open * s, jag = (i % 2 == 0 ? 0.16f : -0.16f) * s * (1 - f * f); m.point(f * 0.6f * s, sky + jag + lip * w, f * 2.1f * s * mix(0.4f, 1, open), 0.09f * s * (1 - f * f) + 0.01f, alpha(GOLD, open)); }
                m.ribbon(RIBBON, false, 1, t * 0.1f);
            }
            m.sprite(SOFT, true, 0, sky, 0, 1.5f * s * open, 0, alpha(0xFF7A3CD8, 0.5f * open));
        }
        float quiver = 0.07f * sin(t * 4) * (1 - smooth(h * 2.5f)) * (down >= 1 ? 1 : 0);
        sword(m, GREAT, 0, Math.min(y, sky - 0.5f), 0, quiver + 0.0001f, -1, 0, 0.55f, size, tone(gone * smooth(t / 1.2f), WHITE));
        if (down < 1) for (int i = -1; i < 2; i += 2) m.streak(STREAK, false, 0, y, i * 0.45f * s, 0, Math.max(0.2f, sky - y), 0, 0.15f * s, alpha(PALE, 0.95f), alpha(GOLD, 0));
        if (h <= 0) return;
        float k = ease(h * 4), left = 1 - smooth((h - 0.45f) / 0.55f), flare = 1 - smooth(h * 2);
        if (flare > 0.02f) cut(m, 0, floor + 3.0f * s, 0, 0, 3.4f * s, 0, 0.6f * s * flare, GOLD, flare);
        for (int i = 0; i < 4; i++) {                                            // the earth splits
            float a = i * PI / 2 + 0.4f, c = cos(a), d = sin(a);
            for (int pass = 0; pass < 2; pass++) {
                for (int j = 0; j <= 4; j++) { float f = j / 4f, q = 2.3f * s * k * f, kink = (j % 2 == 0 ? 0 : 0.28f) * s; m.point(c * q - d * kink, floor + 0.04f + 0.02f * pass, d * q + c * kink, (pass == 0 ? 0.21f : 0.07f) * s * (1 - f) + 0.008f, alpha(pass == 0 ? 0xFF1C1006 : GOLD, left)); }
                m.blade(RIBBON, false, 0, 0.5f, -d, 0, c);
            }
            if (left > 0.02f) point3(m, c * 0.55f * s, floor - 0.1f, d * 0.55f * s, c * 0.5f * s * k, 0.65f * s * k * left, d * 0.5f * s * k, 0.22f * s * left, 0.18f * s * left, 0.3f, 0.8f, 4, a, DIRT, CLAY, 1);
        }
        chips(m, 0, floor, 0, 2.2f * s, 1.7f * s, clamp(h * 1.6f), 12, 70, 0.17f * s);
        m.light(0, floor + 0.3f, 0, 1.6f * s, 0xFFFFE9A0, clamp(1 - h * 4));
        sparks(m, 0, floor + 0.2f, 0, 2.0f * s, clamp(h * 2), 10, 29, WHITE, GOLD);
    }
}
