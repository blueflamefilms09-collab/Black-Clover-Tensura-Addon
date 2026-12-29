package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Shadow Magic, the pages everybody has ({@link ShadowPlain}): a deep pool, thorns, hands and doubles torn out of the caster's own shadow. Nacht's own pages, with his four devils, are in {@link ShadowNacht} and {@link ShadowEyes}. */
final class ShadowSpells extends MagicArt {
    private static final String[] PAGES = {"shadow_needles", "grasping_hands", "shadow_slip", "umbral_shroud", "doppelganger", "shadow_eruption", "veil_of_night", "shadow_double", "shadow_realm", "endless_night", "shadow_prison", "ultimate_shadow", "shadow_step", "shadow_travel", "shadow_bind", "heavens_shadow_second_sight", "walpurgis_night", "dark_hunting_ground", "atonement_monument", "unite_canis", "unite_equus", "unite_felis", "unite_gallus", "unite_canis_felis", "unite_canis_equus", "unite_gallus_call"};
    static final int KIT = picture("magic_kit_shadow");
    static final int INK = 0xFF060507, PALE = 0xFF33415E;
    static final float TAU = 6.2832f, UP = 1.5708f;
    static final PaintFigure BITS = ShadowPlain.f("sh_bits"), MAN = ShadowPlain.f("sh_man"), LORD = ShadowPlain.f("sh_lord"), HAND = ShadowPlain.f("sh_hand");
    @Override String[] pages() { return PAGES; }
    @Override float blow(int spell, float dur) { return switch (spell) { case 0 -> 4; case 1 -> dur > 20 ? 5 : -1; case 4 -> 8; case 5 -> 2; case 6 -> 9; case 10 -> 5; case 11 -> 40; case 14 -> 16; case 16 -> 90; case 18 -> dur > 55 ? 20 : -1; case 19, 20, 21, 22, 23, 24 -> 22.5f; default -> -1; }; }

    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) { switch (spell) { case 1 -> ShadowPlain.grasp(m, t, dur, r); case 3 -> ShadowPlain.shroud(m, t, dur); case 5 -> ShadowPlain.erupt(m, t, dur, r); case 8 -> ShadowPlain.realm(m, t, dur, r); case 9 -> ShadowPlain.night(m, t, dur, r); case 10 -> ShadowPlain.prison(m, t, dur, r); case 11 -> ShadowPlain.banquet(m, t, dur, r);
        case 12 -> ShadowEyes.garden(m, t, dur, r); case 13 -> ShadowNacht.gate(m, t, dur, r); case 14 -> ShadowEyes.kids(m, t, dur, r); case 15 -> ShadowEyes.sight(m, t, dur, r); case 16 -> ShadowNacht.walpurgis(m, t, dur, r); case 17 -> ShadowEyes.hunt(m, t, dur, r); case 18 -> ShadowNacht.tomb(m, t, dur, r); case 19, 20, 21, 22, 23, 24 -> ShadowNacht.unite(m, spell - 19, t, dur); case 25 -> ShadowEyes.foot(m, t, dur, r); default -> { return false; } } return true; }
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) { switch (spell) { case 0 -> ShadowPlain.needle(m, t, dur, len); case 2 -> ShadowPlain.slip(m, t, dur, len); case 4 -> ShadowPlain.doubles(m, t, dur, len); case 6 -> ShadowPlain.veil(m, t, dur, len); default -> { return false; } } return true; }
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) { switch (spell) { case 1 -> ShadowPlain.self(m, t, dur, 1); case 9 -> ShadowPlain.self(m, t, dur, 2); case 10 -> ShadowPlain.self(m, t, dur, 3); case 7 -> ShadowPlain.decoy(m, t, dur, p); case 18 -> ShadowNacht.call(m, t, dur, 2.5f * p); case 25 -> ShadowEyes.crow(m, t, dur, 2.5f * p); default -> { return false; } } return true; }

    // ------------------------------------------------------------------ the hand of this magic
    static final float[] SX = new float[16], SZ = new float[16], SW = new float[16];
    static int dots;
    /** The tick a form closes round its wearer. */
    static final float SHUT = 22.5f;
    /** The light in the smoke: dog, horse, cat, rooster. */
    static final int[] GLINT = {0xFF3FA9F5, 0xFFFF8A3A, 0xFFB8F06A, 0xFFFFB92E};
    static float len(float x, float y, float z) { return (float) Math.sqrt(x * x + y * y + z * z); }
    static void dot(float x, float z, float w) { SX[dots] = x; SZ[dots] = z; SW[dots++] = w; }
    /** The dots as one flat cut-out on the ground; the pale edge looks out on the side of the light only. */
    static void floor(MagicMesh m, float y, float edge) {
        for (int o = 0; o < 2; o++) {
            for (int i = 0; i < dots; i++) { int a = Math.max(0, i - 1), b = Math.min(dots - 1, i + 1); float dx = SX[b] - SX[a], dz = SZ[b] - SZ[a], k = SW[i] / Math.max(1e-4f, len(dx, 0, dz)), ox = o == 0 ? -edge : 0, oz = o == 0 ? -edge * 0.8f : 0; int c = o == 0 ? PALE : INK;
                m.node(SX[i] + ox - dz * k, y + o * 0.006f, SZ[i] + oz + dx * k, 0.5f, 0.5f, c); m.node(SX[i] + ox + dz * k, y + o * 0.006f, SZ[i] + oz - dx * k, 0.5f, 0.5f, c); }
            m.net(SOFT, false, 2);
        }
        dots = 0;
    }
    /** A long knife of shadow on the ground, from d0 to d1 in the direction a. */
    static void knife(MagicMesh m, float x, float y, float z, float a, float d0, float d1, float w, float bow) { if (d1 - d0 < 0.05f || w < 0.01f) return; for (int k = 0; k <= 4; k++) { float f = k / 4f, D = mix(d0, d1, f), b = a + bow * f * f; dot(x + cos(b) * D, z + sin(b) * D, w * (k == 0 ? 0.55f : k == 1 ? 1 : k == 4 ? 0 : 0.85f - 0.25f * k + 0.25f)); } floor(m, y, 0.035f); }
    /** The pool under a body: straight cuts, no two alike. */
    static void patch(MagicMesh m, float x, float y, float z, float R, int salt) { patch(m, INK, x, y, z, R, salt); }
    static void patch(MagicMesh m, int tone, float x, float y, float z, float R, int salt) {
        if (R < 0.05f) return;
        for (int o = 0; o < 2; o++) { for (int i = 0; i <= 15; i++) { int j = i % 15; float a = TAU * (j + 0.55f * rnd(j, salt)) / 15, w = R * (0.62f + 0.42f * rnd(j, salt + 1)) * (j % 4 == 0 ? 1.18f : 1), e = o == 0 ? 0.045f : 0; int c = o == 0 ? PALE : tone; m.node(x, y + o * 0.006f, z, 0.5f, 0.5f, c); m.node(x + cos(a) * w - e, y + o * 0.006f, z + sin(a) * w - e * 0.8f, 0.5f, 0.5f, c); } m.net(SOFT, false, 2); }
    }
    /** One loose scrap of shadow in the air: a sharp triangle with one pale side. */
    static void scrap(MagicMesh m, float x, float y, float z, float s, float a, float b) {
        if (s < 0.02f) return; float c = cos(a), d = sin(a), e = cos(b), f = sin(b), ux = c * e, uy = f, uz = d * e, vx = -c * f, vy = e, vz = -d * f;
        for (int o = 0; o < 2; o++) { float g = o == 0 ? 1.14f : 1, h = o == 0 ? 0.5f * s * 0.14f : 0, k = o * 0.004f; int q = o == 0 ? PALE : INK;
            m.node(x + (ux * 1.1f * g) * s - vx * h, y + uy * 1.1f * g * s - vy * h, z + uz * 1.1f * g * s - vz * h, 0.5f, 0.5f, q); m.node(x + (vx * 0.45f) * s, y + k + vy * 0.45f * s, z + vz * 0.45f * s, 0.5f, 0.5f, q);
            m.node(x - (ux * 0.2f + vx * 0.5f) * s * g, y - (uy * 0.2f + vy * 0.5f) * s * g, z - (uz * 0.2f + vz * 0.5f) * s * g, 0.5f, 0.5f, q); m.node(x - ux * 0.7f * s, y + k - uy * 0.7f * s, z - uz * 0.7f * s, 0.5f, 0.5f, q); m.net(SOFT, false, 2); }
    }
    static void bit(MagicMesh m, int kind, float x, float y, float z, float s, float a, float b) { if (s < 0.02f) return; PaintFigure.bend(kind, a, b, a * 0.6f); BITS.part(m, kind, x, y, z, s * 0.125f); }
    /** The turf hops up in a ring. */
    static void hop(MagicMesh m, float q, float x, float y, float z, float far, float high, int n, int salt) {
        float out = ease(q / 9), left = 1 - smooth((q - 4) / 6); if (q < 0 || left <= 0) return;
        for (int i = 0; i < n; i++) { float a = TAU * (i + 0.7f * rnd(i, salt)) / n, D = far * (0.35f + 0.65f * out) * (0.85f + 0.3f * rnd(i, salt + 1)), up = high * (0.3f + 0.8f * rnd(i, salt + 2)) * left * smooth(q); bit(m, rnd(i, salt + 3) < 0.65f ? 0 : 1, x + cos(a) * D, y - 0.22f + up, z + sin(a) * D, 0.5f, 0.9f * up * sin(a), i - 0.5f * up); }
    }
    /** Black smoke that rises off a shadow, in many depths, with sparks of the devil's light in it: a column as wide as R and as high as H. */
    static void smoke(MagicMesh m, float x, float y, float z, float R, float H, float t, int n, float k, int glint, int salt) {
        if (k < 0.02f) return;
        for (int i = 0; i < n; i++) {
            float b = frac(t * (0.018f + 0.012f * rnd(i, salt)) + rnd(i, salt + 1)), a = TAU * rnd(i, salt + 2) + 1.1f * b, D = R * (0.45f + 0.65f * rnd(i, salt + 3)) * (1 - 0.25f * b), on = smooth(b * 5) * smooth((1 - b) * 2.2f) * k, px = x + cos(a) * D, py = y + 0.1f + H * b * (0.5f + 0.5f * rnd(i, salt + 4)), pz = z + sin(a) * D;
            float near = clamp(len(px - m.eye(0), py - m.eye(1), pz - m.eye(2)) - 1.2f); m.sprite(SOFT, false, px, py, pz, R * (0.22f + 0.30f * rnd(i, salt + 5) + 0.25f * b), 6 * rnd(i, salt + 6) + 0.6f * b, alpha(0xFF08080F, 0.62f * on * near));
            if (i % 2 == 0) { float u = frac(b * 1.7f + rnd(i, salt + 7)), f = 0.045f + 0.05f * rnd(i, salt + 8); m.sprite(SPARK, true, px + 0.3f * R * sin(9 * u + i), y + 0.1f + H * u, pz + 0.3f * R * cos(7 * u + i), f, 4 * u, alpha(glint, on * smooth((1 - u) * 3) * near)); }
        }
    }
    /** The dark round about closes in: a wide ring of low blades of shadow that draws near and lets go. */
    static void gloom(MagicMesh m, float x, float y, float z, float R, float t, float k, int n) {
        if (k > 0.02f) for (int i = 0; i < 2 * n; i++) { float a = TAU * (i + 0.7f * rnd(i, 301)) / (2 * n) + 0.012f * t, D = R * (0.78f + 0.40f * rnd(i, 302)) * (1.35f - 0.35f * k), px = x + cos(a) * D, pz = z + sin(a) * D, near = clamp(len(px - m.eye(0), 0, pz - m.eye(2)) - 1.5f); ShadowNacht.spike(m, px, pz, a + 3.1416f + 0.5f * (rnd(i, 304) - 0.5f), Math.min(1.25f, 0.18f * R) * (0.35f + 0.75f * rnd(i, 303)) * (1 + 0.12f * sin(t * 0.3f + 2 * i)) * k * near); }
    }
    /** What lies under the ground is not drawn. */
    static void under(MagicMesh m, int first, float y) { for (int i = first; i < m.quads(); i++) { boolean over = false; for (int k = 0; k < 4; k++) over |= m.pos[i * 12 + k * 3 + 1] > y; if (!over) for (int k = 0; k < 4; k++) m.col[i * 4 + k] &= 0xFFFFFF; } }

    /** The ground of the night: three torn rings, a little lighter than the devils so that they stand out from it. */
    static void field(MagicMesh m, float R) {
        if (R < 0.4f) return;
        for (int k = -1; k < 3; k++) { for (int i = 0; i <= 18; i++) { int j = i % 18; float a = TAU * (j + 0.55f * rnd(j, 121)) / 18, w = R * (0.70f + 0.34f * rnd(j, 122)) * (j % 4 == 0 ? 1.14f : 1), in = k < 0 ? 0.96f : k == 0 ? 0.06f : k == 1 ? 0.24f : 0.55f, out = k < 0 ? 1.0f : k == 0 ? 0.24f : k == 1 ? 0.55f : 1, e = k < 0 ? 0.06f : 0, y = k < 0 ? 0.010f : 0.014f; int c = k < 0 ? PALE : k == 2 ? 0xFF14131E : k == 1 ? 0xFF0F0E17 : 0xFF0A0A11; m.node(cos(a) * w * in - e, y, sin(a) * w * in - e, 0.5f, 0.5f, c); m.node(cos(a) * w * out - e, y, sin(a) * w * out - e, 0.5f, 0.5f, c); } m.net(SOFT, false, 2); }
    }
}
