package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/** Plant Magic, one drawing for every spell: the vines, petals and golden hearts of PlantFlow with blocky flowers, leaves and wood. */
final class PlantSpells extends MagicArt {
    private static final String[] PAGES = {"guidepost", "hundred_flowers", "yggdrasil", "briar_prison", "seed_bloom", "healing_bloom", "flower_sprite", "ivy_barrier", "petal_storm",
        "mimosa_magic_flower_cannon", "mimosa_dream_healing_cradle", "mimosa_princess_healing_robe", "mimosa_flower_princess_utopia", "magic_flower_bullet", "pollen_puff", "bloom_leap",
        "sunflower_beam", "wisteria_ward", "lullaby_blossom", "princess_healing_flower_garden"};
    private static final int STEM0 = 0xFF274A17, STEM1 = 0xFF86B848, LEAF0 = 0xFF2C6A20, LEAF1 = 0xFF9BD85A, DEEP = 0xFFD84A7C, PINK = 0xFFFFB0C6, PALE = 0xFFFFF0F2, HEART0 = 0xFFD8901C, HEART1 = 0xFFFFE88A, GOLD = 0xFFFFE070,
        BARK0 = 0xFF2E1A0A, BARK1 = 0xFF8A6030, MEND = 0xFF8CF06A, LILAC = 0xFFB89CFF, RED0 = 0xFF7A0C08, RED1 = 0xFFC41C14, RED2 = 0xFFFF6038;
    private static final int KIT = NAMES.length - 1;
    private static PaintFigure fig(String n) { return new PaintFigure("plant_" + n, KIT); }
    private static final PaintFigure POPPY = fig("poppy"), CORN = fig("corn"), DANDY = fig("dandy"), DAISY = fig("daisy"), TULIP = fig("tulip"), ALLIUM = fig("allium"), SUN = fig("sunface"), LEAVES = fig("leaves"),
        BLOOMLEAVES = fig("bloomleaves"), LOG = fig("log"), SIGN = fig("sign"), WIST = fig("wist"), BELL = fig("bell"), NOTE = fig("note"), ROSE = fig("rose"), SEED = fig("seed"), BUD = fig("bud");
    private static final PaintFigure[] MEADOW = {POPPY, CORN, DANDY, DAISY, TULIP, ALLIUM};
    private static final float[] PX = new float[20], PY = new float[20], PZ = new float[20], G = new float[10];
    @Override String[] pages() { return PAGES; }

    // ------------------------------------------------------------------ shared pieces
    /** A blocky figure; {@code s} blocks for a texture pixel. */
    private static void put(MagicMesh m, PaintFigure f, float x, float y, float z, float s, float yaw, float tip) { if (s < 0.003f) return; PaintFigure.rest(); f.draw(m, x, y, z, s, yaw, tip, -99, 99, 0.1f, 0xFFFFFFFF); }
    /** 1 until {@code out} ticks before the end, then down to 0 at the end. */
    private static float stay(float t, float dur, float out) { return 1 - smooth((t - dur + out) / out); }

    /** A leaf or petal from its foot along d, its face to n, cupped and curled up at the tip (PlantFlow's). 6 faces. */
    private static void blade(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float nx, float ny, float nz, float s, float wide, float curl, int foot, int dark, int light) {
        if (s < 0.02f) return; float ux = ny * dz - nz * dy, uy = nz * dx - nx * dz, uz = nx * dy - ny * dx, l = Math.max(1e-4f, len(ux, uy, uz)); ux /= l; uy /= l; uz /= l;
        for (int v = 0; v < 4; v++) for (int u = -1; u <= 1; u++) {
            float f = v / 3f, w = u * s * wide * (v == 0 ? 0.14f : v == 1 ? 0.82f : v == 2 ? 1 : 0.10f), al = s * (f * (1 - 0.18f * curl * f)), up = s * (curl * f * f * 0.75f + (u == 0 ? 0 : 0.22f * wide)); int c = shade(dark, light, nx + ux * u * 0.55f - dx * curl * f, ny + uy * u * 0.55f - dy * curl * f, nz + uz * u * 0.55f - dz * curl * f);
            m.node(x + dx * al + ux * w + nx * up, y + dy * al + uy * w + ny * up, z + dz * al + uz * w + nz * up, 0.4f, 0.4f, v == 0 ? foot : v == 1 ? blend(foot, c, 0.65f) : c);
        }
        m.net(MOON, false, 3);
    }
    private static void petal(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float nx, float ny, float nz, float s, float wide, float curl, int tip) { blade(m, x, y, z, dx, dy, dz, nx, ny, nz, s, wide, curl, DEEP, blend(DEEP, tip, 0.35f), tip); }
    private static void leaf(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float s) { blade(m, x, y, z, dx, dy, dz, -dy * dx, 1 - dy * dy, -dy * dz, s, 0.30f, -0.2f, LEAF0, LEAF0, LEAF1); }
    /** A petal that flies: turned by {@code a}, tumbling. */
    private static void loose(MagicMesh m, float x, float y, float z, float a, float s, int tip) { float c = cos(a), d = sin(a); petal(m, x, y, z, c, 0.35f * d, d, -0.35f * d * c, 0.94f, -0.35f * d * d, s, 0.38f, 0.4f, tip); }
    /** A vine through the first n points of PX, PY, PZ, {@code half} thick at the foot. */
    private static void vine(MagicMesh m, int n, float half, int sides, int dark, int light) {
        if (half < 0.008f) return; for (int i = 0; i < n; i++) { X[i] = PX[i]; Y[i] = PY[i]; Z[i] = PZ[i]; W[i] = half * (1 - 0.55f * i / (n - 1f)); } stem(m, n, sides, dark, light, 0, 0, 0);
    }
    /** Two or more stems wound round the line in PX, PY, PZ. */
    private static void braid(MagicMesh m, int n, int strands, float wide, float half, float wind, int sides) {
        for (int c = 0; c < strands; c++) {
            for (int i = 0; i < n; i++) { int o = Math.max(0, i - 1), q = Math.min(n - 1, i + 1); axes(PX[q] - PX[o], PY[q] - PY[o], PZ[q] - PZ[o]); float f = i / (n - 1f), a = c * TAU / strands + f * wind, w = wide * (0.45f + 0.55f * sin(PI * Math.min(1, f * 1.1f))); X[i] = PX[i] + (F[3] * cos(a) + F[6] * sin(a)) * w; Y[i] = PY[i] + (F[4] * cos(a) + F[7] * sin(a)) * w; Z[i] = PZ[i] + (F[5] * cos(a) + F[8] * sin(a)) * w; W[i] = half * (1 - 0.3f * f); }
            stem(m, n, sides, STEM0, STEM1, 0, 0, 0);
        }
    }
    /** A healing mark: a little plus of light green blocks. */
    private static void mend(MagicMesh m, float x, float y, float z, float h) {
        if (h < 0.012f) return; float w = h * 0.34f;
        box(m, x, y, z, h, 0, 0, 0, w, 0, 0, 0, w, 0xFF3FA83A, 0xFFDFFFB0, 1); box(m, x, y, z, w, 0, 0, 0, h, 0, 0, 0, w * 0.96f, 0xFF3FA83A, 0xFFDFFFB0, 1);
    }
    /** A ring that lies on a level and runs out. */
    private static void ring(MagicMesh m, float y, float r, float e, int argb) { ripple(m, 0, y, 0, 0, 1, 0, r, e, argb); }
    /** Motes of light that rise. */
    private static void motes(MagicMesh m, float y, float r, float high, int many, float size, float t, float on, int argb) {
        if (on <= 0.03f) return; for (int i = 0, n = m.some(many, many / 3); i < n; i++) { float f = frac(t * 0.014f * (0.7f + 0.6f * rnd(i, 41)) + rnd(i, 42)), a = i * 2.4f + 0.02f * t, q = r * (0.25f + 0.75f * (float) Math.sqrt(rnd(i, 43))); m.light(cos(a) * q, y + high * f, sin(a) * q, size * sin(PI * f), argb, on); }
    }
    /** At every cast: a few small blooms open round the feet. */
    private static boolean circle(MagicMesh m, float t, float dur, float r) {
        float left = stay(t, dur, 7);
        for (int i = 0, n = m.some(8, 5); i < n; i++) { float a = i * TAU / n + 0.4f, g = ease((t + 2 - 0.6f * i) / 6) * left; put(m, i % 2 == 0 ? DAISY : TULIP, cos(a) * r, 0, sin(a) * r, 0.036f * g, a, 0); leaf(m, cos(a + 0.35f) * r, 0.03f, sin(a + 0.35f) * r, cos(a), 0.35f, sin(a), 0.4f * g); }
        motes(m, 0.1f, r, 1.4f, 9, 0.09f, t, smooth(t / 4) * left, GOLD);
        return true;
    }

    // ------------------------------------------------------------------ casts
    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        switch (spell) {
            case 0 -> guidepost(m, t, dur, len);
            case 4 -> seed(m, t, dur, len, p);
            case 5 -> lob(m, t, dur, len);
            case 9 -> cannon(m, t, dur, len, p);
            case 13 -> bullet(m, t, dur, len, p);
            case 14 -> pollen(m, t, dur, len);
            case 16 -> sunflower(m, t, dur, len);
            default -> { return false; }
        }
        return true;
    }

    /** Magic Flower Guidepost: a wooden signpost with a lamp springs up beside you, a golden wisp runs ahead and white and yellow flowers open along the way it went. */
    private void guidepost(MagicMesh m, float t, float dur, float L) {
        if (L < 2) return; float left = stay(t, dur, 3), g = ease((t + 1) / 4) * left;
        put(m, SIGN, 2.3f, -1.6f, 2.0f, 0.1f * g, PI / 4, 0); m.light(2.3f, -1.6f + 30 * 0.1f * g, 2.0f, 0.9f * g, GOLD, 0.8f * g);
        float run = ease((t + 1) / 9), head = 1.2f + (L - 1.2f) * run;
        for (int o = 0; o < 2; o++) { for (int i = 0; i <= 14; i++) { float x = mix(1.0f, head, i / 14f); m.point(x, mix(-1.5f, -0.8f, x / L), 0.35f * sin(x * 1.1f), (o == 0 ? 0.55f : 0.16f) * left * (0.3f + 0.7f * i / 14f), alpha(o == 0 ? 0xFFFFB820 : 0xFFFFF8C8, left * (0.2f + 0.8f * i / 14f))); } m.ribbon(o == 0 ? SOFT : RIBBON, o == 1, 1, -t * 0.1f); }
        float hy = mix(-1.5f, -0.8f, head / L) + 0.45f + 0.15f * sin(t * 1.3f); m.light(head, hy, 0.35f * sin(head * 1.1f), 1.2f * left, GOLD, left); m.sprite(SPARK, true, head, hy, 0.35f * sin(head * 1.1f), 1.0f * left, t * 0.4f, 0xFFFFF6C0);
        int n = m.some(Math.min(22, 6 + (int) L), 8);
        for (int i = 0; i < n; i++) {
            float x = 1.3f + (L - 1.5f) * i / (n - 1f), side = i % 2 == 0 ? 1 : -1, z = 0.35f * sin(x * 1.1f) + side * (1.0f + 0.35f * rnd(i, 2)), o = ease((t + 1.5f - 9f * i / n) / 3) * left;
            put(m, i % 4 < 2 ? DAISY : DANDY, x, mix(-1.62f, -0.92f, x / L), z, 0.11f * o, i * 1.7f, side * 0.1f);
        }
        for (int i = 0, k = m.some(10, 5); i < k; i++) { float x = 1 + (head - 1) * rnd(i, 7); m.sprite(SPARK, true, x, mix(-1.2f, -0.4f, x / L) + 0.6f * frac(t * 0.05f + rnd(i, 8)), (rnd(i, 9) - 0.5f) * 1.6f, 0.14f * left, t * 0.2f + i, GOLD); }
    }

    /** Seed Bloom: a great seed with two leaf wings spins out, two young vines twisting behind it. */
    private void seed(MagicMesh m, float t, float dur, float L, float p) {
        float go = clamp(t / dur), lift = 0.05f + 1.4f * sin(PI * go), aside = 1.9f * (1 - go) * (1 - go);                         // thrown in a low arc from the shoulder
        float x = 2.4f + (L - 2.4f) * clamp(t / dur), left = stay(t, dur, 4), s = 0.2f * (p / 0.9f) * left;
        if (t < 7) { m.wave(2.0f, -0.1f, 0, 1, 0, 0, 2.2f, t / 7, 0xFFA8E060); for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + 0.3f; leaf(m, 2.0f, cos(a) * 0.6f - 0.15f, sin(a) * 0.6f, 0.25f, cos(a), sin(a), 1.3f * ease((t + 2) / 4) * (1 - smooth((t - 3) / 4))); } }
        PaintFigure.rest(); PaintFigure.bend(0, 0, 0, sin(t * 0.55f) * 0.8f); if (s > 0.003f) SEED.draw(m, x, lift, aside, s, PI / 2, 0, -99, 99, 0.1f, 0xFFFFFFFF);
        for (int i = 0; i < 5; i++) { float a = i * TAU / 5 - t * 0.8f, c = cos(a), d = sin(a); blade(m, x - 0.2f, lift + c * 0.8f, aside + d * 0.8f, -0.35f, c * 0.94f, d * 0.94f, 0.94f, c * 0.35f, d * 0.35f, 1.7f * ease((t + 2) / 5) * left, 0.42f, 0.2f, RED0, RED1, RED2); }
        float tail = Math.max(1.8f, x - 8.5f), flap = 0.5f + 0.35f * sin(t * 0.9f), grow = ease((t + 2) / 6) * left;
        for (int side = -1; side <= 1; side += 2) { float c = cos(flap), d = sin(flap); blade(m, x, lift + 0.05f, aside + side * 0.4f, -0.2f, d * 0.98f, side * c * 0.98f, -0.75f, c * 0.66f, -side * d * 0.66f, 3.3f * grow, 0.34f, -0.3f, LEAF0, LEAF0, LEAF1); }
        for (int c = 0; c < 2; c++) { for (int i = 0; i < 14; i++) { float f = i / 13f, u = mix(x - 0.5f, tail, f), a = u * 0.55f + c * PI + 0.35f; PX[i] = u; float g = go * (1 - f * 0.85f); PY[i] = 0.05f + 1.4f * sin(PI * g) + 1.35f * sin(PI * f * 0.75f) * sin(a); PZ[i] = (1 - g) * (1 - g) + 1.35f * sin(PI * f * 0.75f) * cos(a); } vine(m, 14, 0.2f * left, 4, STEM0, STEM1); }
        for (int i = 0, n = m.some(12, 6); i < n; i++) { float f = frac(i / (float) n + t * 0.09f), u = x - 0.4f - 5.5f * f; if (u < 0.8f) continue; float a = i * 2.4f; leaf(m, u, lift * (1 - 0.6f * f) + 1.5f * sin(PI * f) * sin(a), aside + 1.5f * sin(PI * f) * cos(a), -0.4f, sin(a), cos(a), 0.95f * (1 - 0.6f * f) * left); if (i % 3 == 0) box(m, u, lift - 0.2f - f * f * 1.6f, aside + sin(a) * f, 0.09f, 0, 0, 0, 0.09f, 0, 0, 0, 0.09f, BARK0, BARK1, left); }
        m.light(x + 1.2f, lift, aside, 1.4f * left, GOLD, 0.7f * left);
    }

    /** Healing Bloom, the throw: a closed bud lobbed in a high arc to the aimed point, shedding petals. */
    private void lob(MagicMesh m, float t, float dur, float L) {
        float f = clamp((t + 1) / dur), high = Math.min(3.2f, 0.28f * L + 0.6f), x = mix(1.8f, L, f), y = high * sin(PI * f), left = stay(t, dur, 2);
        PaintFigure.rest(); PaintFigure.bend(0, 0, 0, t * 0.5f); BUD.draw(m, x, y, 0, 0.19f * left, PI / 2, 0.9f * cos(PI * f), -99, 99, 0.1f, 0xFFFFFFFF);
        for (int o = 0; o < 2; o++) { for (int i = 0; i <= 12; i++) { float g = f * (0.3f + 0.7f * i / 12f); m.point(mix(1.8f, L, g), high * sin(PI * g), 0, (o == 0 ? 1.15f : 0.32f) * left * i / 12f, alpha(o == 0 ? DEEP : PALE, left * i / 12f)); } m.ribbon(o == 0 ? SOFT : STREAK, o == 1, 1, -t * 0.1f); }
        for (int i = 0, n = m.some(12, 6); i < n; i++) { float g = f * rnd(i, 11); if (L * g < 1) continue; float d = f - g; loose(m, mix(1.8f, L, g) + (rnd(i, 12) - 0.5f) * 0.6f, high * sin(PI * g) - d * 1.8f, (rnd(i, 13) - 0.5f) * 2.2f * (0.3f + d), i * 2 + t * 0.4f, 0.6f * left, i % 2 == 0 ? PINK : PALE); }
    }

    /** Magic Flower Cannon: a flower opens low on a thick braided stem and fires a solid beam of pink mana with two vines of light wound round it. */
    private void cannon(MagicMesh m, float t, float dur, float L, float p) {
        float u = Math.min(1.25f, p / 1.3f), left = stay(t, dur, 4), open = ease((t + 1) / 3), shot = clamp((t - 0.5f) / 2.5f), y = -1.15f;
        for (int i = 0; i < 8; i++) { float a = i * TAU / 8 + 0.2f, c = cos(a), s = sin(a), g = 1.25f * open; petal(m, -0.1f, y, 0, cos(g), c * sin(g), s * sin(g), sin(g), -c * cos(g), -s * cos(g), 1.35f * u * left, 0.38f, 0.3f, PINK); }
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + 0.6f, c = cos(a), s = sin(a), g = 0.75f * open; petal(m, 0.1f, y, 0, cos(g), c * sin(g), s * sin(g), sin(g), -c * cos(g), -s * cos(g), 0.85f * u * left, 0.38f, 0.2f, PALE); }
        for (int i = 0; i < 5; i++) { float a = i * TAU / 5, c = cos(a), s = sin(a); leaf(m, -0.25f, y, 0, 0.1f, c, s, 1.45f * u * left); }
        for (int i = 0; i < 9; i++) { float f = i / 8f; PX[i] = -0.2f - 0.9f * sin(PI * f) * 0.6f; PY[i] = -1.6f + (y + 1.6f) * f; PZ[i] = 0.5f * sin(PI * f); } braid(m, 9, 3, 0.13f * left, 0.1f * left, 5, 4);
        float charge = (1 - smooth((t - 3) / 3)) * left; m.light(0.3f, y, 0, 1.3f * charge, 0xFFFF90C0, charge);
        if (shot > 0) {
            float end = 0.3f + (L - 0.3f) * ease(shot), r = 0.7f * u * left * (1 + 0.12f * sin(t * 4));
            for (int o = 0; o < 3; o++) { float q = r * (o == 0 ? 1.35f : o == 1 ? 0.8f : 0.36f); m.ring(0, q * 0.35f, o == 0 ? 0x66FF4A90 : o == 1 ? 0xF0F0508C : 0xFFFFFFFF); m.ring(0.9f, q, o == 0 ? 0x66FF4A90 : o == 1 ? 0xF0FF80B4 : 0xFFFFF4F8); m.ring(end - 0.3f, q * (o == 0 ? 1.2f : 1), o == 0 ? 0x66FF4A90 : o == 1 ? 0xF0FF80B4 : 0xFFFFF4F8); m.ring(end, 0.02f, o == 0 ? 0x00FF4A90 : 0xFFFFFFFF); m.turned(o == 0 ? FLAME : STREAK, o == 2, 0, y, 0, 1, -y / Math.max(end, 1), 0, 10, 2, end * 0.12f, -t * 0.25f, t * 0.04f, 0.2f, EVEN); }
            for (int c = 0; c < 2; c++) { for (int i = 0; i <= 18; i++) { float f = i / 18f, x = 0.6f + (end - 0.6f) * f, a = x * 0.9f - t * 1.1f + c * PI; m.point(x, y * (1 - f) + (r + 0.95f * u) * sin(a), (r + 0.95f * u) * cos(a), 0.2f * left, c == 0 ? 0xFF7CD850 : 0xFFFFD860); } m.ribbon(RIBBON, false, 3, -t * 0.3f); }
            for (int i = 1; i <= 3; i++) if (i * 0.27f * L < end) ripple(m, i * 0.27f * L, y * (1 - i * 0.27f), 0, 1, 0, 0, 2.0f * u, clamp((t - 1 - i) / 9f), PINK);
            m.light(end, 0, 0, 1.6f * u * left, 0xFFFF90C0, left);
            for (int i = 0, n = m.some(16, 8); i < n; i++) { float f = frac(rnd(i, 14) + t * 0.11f), x = end * f; if (x < 1.5f) continue; float a = i * 2.4f + t * 0.3f, q = 1.3f * u + 0.7f * rnd(i, 15); loose(m, x, y * (1 - f) + sin(a) * q, cos(a) * q, a, 0.6f * u * left, i % 2 == 0 ? PINK : PALE); }
        }
    }

    /** Magic Flower Bullet: a tight bud fired spinning, a pop of five petals at the hand and two thin ribbons of pollen wound behind it. */
    private void bullet(MagicMesh m, float t, float dur, float L, float p) {
        float x = 2.4f + (L - 2.4f) * clamp(t / dur), left = stay(t, dur, 4), u = p / 0.9f, go = clamp(t / dur), by = 0.55f * sin(PI * go), bz = 2.2f * (1 - go) * (1 - go);    // it curves in from the shoulder
        if (t < 6) { float g = ease((t + 2) / 4), k = 1 - smooth((t - 2) / 4); for (int i = 0; i < 5; i++) { float a = i * TAU / 5 + PI / 2; petal(m, 2.1f, -0.1f, 0, 0.3f, sin(a), cos(a), 1, -0.3f * sin(a), -0.3f * cos(a), 1.35f * g * k * u, 0.4f, 0.2f, PALE); } m.light(2.1f, -0.1f, 0, k, GOLD, k); }
        PaintFigure.rest(); PaintFigure.bend(0, 0, 0, t * 1.4f); if (left > 0.05f) BUD.draw(m, x, by, bz, 0.2f * u * left, PI / 2, 0, -99, 99, 0.1f, 0xFFFFFFFF);
        for (int i = 0; i < 5; i++) { float a = i * TAU / 5 + t * 0.9f, c = cos(a), s = sin(a); petal(m, x, by + c * 0.65f, bz + s * 0.65f, -0.45f, c * 0.89f, s * 0.89f, 0.89f, c * 0.45f, s * 0.45f, 2.1f * u * left, 0.36f, 0.15f, PINK); }
        float tail = Math.max(1.8f, x - 6);
        for (int c = 0; c < 2; c++) { for (int i = 0; i <= 14; i++) { float f = i / 14f, v = mix(x - 0.5f, tail, f), a = v * 2.2f + c * PI; float g = go * (1 - 0.8f * f); m.point(v, 0.55f * sin(PI * g) + (0.6f + 1.0f * f) * sin(a), 1.5f * (1 - g) * (1 - g) + (0.6f + 1.0f * f) * cos(a), 0.3f * (1 - f) * left + 0.01f, alpha(c == 0 ? GOLD : 0xFFFF6CA0, (1 - 0.7f * f) * left)); } m.ribbon(RIBBON, false, 2, -t * 0.3f); }
        for (int i = 0, n = m.some(16, 8); i < n; i++) { float v = 2.4f + (L - 2.4f) * (i + 0.5f) / n, age = (x - v) / 9; if (age <= 0 || age >= 1) continue; float a = i * 2.4f, q = 0.6f + 1.6f * ease(age); loose(m, v, by * 0.6f + sin(a) * q, bz * 0.6f + cos(a) * q, a + t * 0.4f, 0.7f * u * (1 - age) * left, i % 2 == 0 ? PINK : PALE); }
        m.light(x + 0.8f, by, bz, 0.9f * u * left, 0xFFFF90C0, left);
    }

    /** Pollen Puff: a fat dandelion squeezes beside your hand and throws a wide yellow cloud of pollen and seed flecks. */
    private void pollen(MagicMesh m, float t, float dur, float L) {
        float left = stay(t, dur, 4), squeeze = 1 + 0.45f * sin(PI * clamp(t / 5));
        put(m, DANDY, 1.1f, -1.35f, 0.95f, 0.085f * squeeze * left, PI / 2, -0.55f);
        for (int i = 0, n = m.some(22, 11); i < n; i++) {
            float f = clamp((t + 1.5f - (i % 5) * 0.8f) / 10), a = way(i, n, 0) * 0.62f, e = way(i, n, 2) * 0.28f, d = 1.2f + (L - 1.2f) * ease(f) * (0.55f + 0.45f * rnd(i, 3));
            if (f <= 0) continue; FlowSoft.puff(m, d * cos(a), -0.45f + d * sin(e) * 0.7f, d * sin(a), (0.28f + 0.75f * f) * left, i % 3 == 0 ? 0xFF7A8A10 : 0xFFC89408, i % 3 == 0 ? 0xFFD8F060 : 0xFFFFE878, 0.95f, i, t);
        }
        for (int i = 0, n = m.some(40, 18); i < n; i++) {
            float f = frac(rnd(i, 21) + t * 0.07f), a = (rnd(i, 22) - 0.5f) * 1.4f, d = 1 + (L - 0.6f) * f * ease(t / 7 + 0.15f), q = 0.075f * left * (1 - 0.5f * f);
            box(m, d * cos(a), -0.45f + (rnd(i, 23) - 0.45f) * 1.9f * f - 0.3f * f * f, d * sin(a), q, 0, 0, 0, q, 0, 0, 0, q, i % 4 == 0 ? 0xFF6A8A10 : 0xFFC07A00, i % 4 == 0 ? 0xFFD0F070 : 0xFFFFF090, 1);
        }
    }

    /** Sunflower Beam: a tall sunflower beside you turns its face from you to your aim and pours a beam of gold. */
    private void sunflower(MagicMesh m, float t, float dur, float L) {
        float left = stay(t, dur, 4), g = ease((t + 1.5f) / 4), turn = ease((t - 0.5f) / 4.5f), hx = 1.7f, hy = 0.7f * g + 0.1f, hz = 1.9f, yaw = mix(-PI / 2, PI / 2, turn);
        for (int i = 0; i < 9; i++) { float f = i / 8f; PX[i] = hx - 0.45f - 0.25f * sin(PI * f); PY[i] = -1.65f + (hy + 1.65f) * f; PZ[i] = hz + 0.15f * sin(PI * f); } vine(m, 9, 0.17f * left, 5, STEM0, STEM1);
        leaf(m, hx - 0.6f, -0.9f, hz, 0.1f, 0.4f, 0.9f, 1.1f * g * left); leaf(m, hx - 0.6f, -0.55f, hz, -0.2f, 0.4f, -0.9f, 0.8f * g * left);
        put(m, SUN, hx, hy, hz, 0.095f * g * left, yaw, 0.1f);
        float shot = clamp((t - 4) / 3), fx = sin(yaw), fz = cos(yaw);
        float glow = smooth((t - 2) / 3) * left;
        for (int i = 0; i < 10; i++) { float a = i * TAU / 10 + t * 0.12f, q = 1.0f, w = 0.9f + 0.45f * (i % 2); m.streak(SPARK, true, hx + fz * cos(a) * q, hy + sin(a) * q, hz - fx * cos(a) * q, fz * cos(a) * w, sin(a) * w, -fx * cos(a) * w, 0.24f * glow, alpha(0xFFFFE060, glow), 0x00FFC020); }
        if (shot <= 0) return;
        float end = hx + (L - hx) * ease(shot), r = left * (1 + 0.1f * sin(t * 5));
        for (int o = 0; o < 3; o++) {
            for (int i = 0; i <= 20; i++) { float f = i / 20f, x = mix(hx + 0.3f, end, f), k = smooth((x - hx) / 14); m.point(x, mix(hy, 0, k), mix(hz, 0, k), (o == 0 ? 0.95f : o == 1 ? 0.55f : 0.2f) * r * (0.4f + 0.6f * smooth(f * 5)), o == 0 ? 0x80FFA810 : o == 1 ? 0xF8FFC62C : 0xFFFFFFF0); }
            m.ribbon(o == 0 ? SOFT : STREAK, o == 2, o == 0 ? 0 : L * 0.2f, -t * 0.4f);
        }
        for (int i = 0, n = m.some(16, 8); i < n; i++) { float f = frac(rnd(i, 6) + t * 0.08f), x = mix(hx, end, f), k = smooth((x - hx) / 14), a = i * 2.4f + t * 0.5f; m.sprite(SPARK, true, x, mix(hy, 0, k) + 0.9f * sin(a) * r, mix(hz, 0, k) + 0.9f * cos(a) * r, 0.2f * left, a, 0xFFFFE070); }
        m.light(end, 0, 0, 1.6f * r, 0xFFFFC020, left); m.sprite(SPARK, true, end, 0, 0, 1.5f * r, t * 0.2f, 0xFFFFF4C0);
    }

    // ------------------------------------------------------------------ zones
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        if (dur > 21.5f && dur < 22.5f && r < 1.8f) return circle(m, t, dur, r);          // the circle every cast opens under you
        switch (spell) {
            case 1 -> meadow(m, t, dur, r);
            case 2 -> worldTree(m, t, dur, r);
            case 3 -> prison(m, t, dur, r);
            case 5 -> lotus(m, t, dur, r);
            case 7 -> ivy(m, t, dur);
            case 8 -> storm(m, t, dur, r);
            case 12 -> utopia(m, t, dur, r);
            case 18 -> lullaby(m, t, dur, r);
            case 19 -> garden(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }

    /** Dream World of a Hundred Flowers: flowers of every colour open ring after ring, some float up as in a dream, thorn vines lash in from the rim. */
    private void meadow(MagicMesh m, float t, float dur, float r) {
        float left = stay(t, dur, 12);
        int n = m.some(30, 14);
        for (int i = 0; i < n; i++) { float a = i * 2.39996f, q = 1.9f + (r - 2.3f) * (float) Math.sqrt((i + 0.5f) / n), g = ease((t + 2 - q * 1.5f) / 7) * left; put(m, MEADOW[i % 6], cos(a) * q, 0, sin(a) * q, (0.085f + 0.035f * rnd(i, 1)) * g, a, 0.12f * sin(t * 0.07f + i)); if (i % 3 == 0) leaf(m, cos(a) * q, 0.04f, sin(a) * q, cos(a + 2), 0.2f, sin(a + 2), 0.8f * g); }
        for (int i = 0, k = m.some(7, 5); i < k; i++) { float a = i * TAU / k + t * 0.012f, q = r * (0.62f + 0.12f * (i % 2)), o = ease((t - 8 - i * 2) / 14) * left, y = 0.4f + (2.0f + 0.7f * (i % 3) * 0.5f + 0.2f * sin(t * 0.06f + i)) * o; put(m, MEADOW[(i + 2) % 6], cos(a) * q, y, sin(a) * q, 0.1f * o, t * 0.04f + i, 0.5f); m.halo(cos(a) * q, y + 0.9f, sin(a) * q, 0.4f, 0.8f, alpha(i % 2 == 0 ? 0xFFFF90D0 : 0xFF90C0FF, 0.55f * o)); }
        float beat = frac(t / 20), lash = sin(PI * clamp(beat * 2.2f)) * (t < 6 ? 0 : 1);
        for (int c = 0; c < 6; c++) {
            float a = c * TAU / 6 + 0.3f, g = ease((t - c) / 8) * left; if (g < 0.05f) continue; int k = 8;
            for (int i = 0; i < k; i++) { float f = i / (k - 1f), q = r * (1.0f - (0.08f + 0.22f * lash) * f * f), w = a + 0.35f * sin(f * 4 + t * 0.05f + c) * f; PX[i] = cos(w) * q; PY[i] = (2.3f * sin(f * 2.3f) - 0.8f * lash * f * f) * g; PZ[i] = sin(w) * q; }
            vine(m, k, 0.2f * g, 4, 0xFF1C3410, 0xFF5C8A30);
            for (int i = 1; i < k - 1; i++) thorn(m, PX[i], PY[i], PZ[i], -0.22f * cos(a) * g, (i % 2 == 0 ? 0.25f : -0.1f) * g, -0.22f * sin(a) * g, 0.07f, 0xFF3A1810, 0xFFD8B878);
        }
        ring(m, 0.12f, r, beat, c3((int) (t / 20)));
        for (int i = 0, k = m.some(26, 10); i < k; i++) { float f = frac(t * 0.01f + rnd(i, 3)), a = i * 2.4f, q = r * (float) Math.sqrt(rnd(i, 4)); m.light(cos(a) * q, 0.3f + 3 * f, sin(a) * q, 0.16f * sin(PI * f) * left, c3(i), 0.9f * smooth(t / 10)); }
    }
    private static int c3(int i) { return i % 3 == 0 ? 0xFFFF80C0 : i % 3 == 1 ? 0xFF80B8FF : 0xFFFFE070; }

    /** World Tree Yggdrasil: four trunks of log blocks climb round you and carry one crown of leaf blocks; great roots crawl out and curl up to hold. */
    private void worldTree(MagicMesh m, float t, float dur, float r) {
        float left = stay(t, dur, 12), g = ease((t + 1) / 14);
        for (int k = 0; k < 4; k++) {
            float a = PI / 4 + k * PI / 2;
            for (int i = 0; i < 9; i++) { float f = i / 8f, o = clamp(g * 9.5f - i), q = 4.7f - 3.0f * f * f + 0.12f * sin(i * 2 + k); put(m, LOG, cos(a + 0.25f * f) * q, 0.45f + 5.6f * f * g, sin(a + 0.25f * f) * q, (1.08f - 0.35f * f) / 16 * o * left, -a + 0.07f * i, 0); }
        }
        for (int i = 0, n = m.some(30, 16); i < n; i++) {
            float a = i * 2.39996f, q = 5.2f * (float) Math.sqrt((i + 0.3f) / n), o = ease((t - 7 - q * 1.3f) / 9) * left, y = 6.3f + 1.9f * (1 - q / 5.2f) + 0.7f * rnd(i, 2) - (i % 2) * 0.5f;
            put(m, i % 5 == 2 ? BLOOMLEAVES : LEAVES, cos(a) * q, y, sin(a) * q, (1.5f + 0.7f * rnd(i, 3)) / 16 * o, rnd(i, 4) * 0.6f, 0);
        }
        for (int k = 0; k < 8; k++) {
            float a = k * TAU / 8 + 0.15f, o = ease((t - 2 - k % 3) / 14); int n = 12;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f) * o, q = 3.6f + (r - 3.6f) * f, w = a + 0.2f * sin(f * 7 + k); PX[i] = cos(w) * q; PY[i] = (0.12f + 0.22f * Math.abs(sin(f * 8 + k)) + 1.7f * smooth((f - 0.78f) / 0.22f)) * left; PZ[i] = sin(w) * q; }
            vine(m, n, 0.42f * o * left, 5, BARK0, BARK1);
            leaf(m, PX[7], PY[7], PZ[7], cos(a + 1), 0.7f, sin(a + 1), 0.9f * o * left); leaf(m, PX[n - 1], PY[n - 1], PZ[n - 1], cos(a), 0.6f, sin(a), 0.7f * o * left);
        }
        ring(m, 0.15f, r, clamp(t / 24), MEND); ring(m, 0.15f, r, clamp((t - 20) / 24), GOLD);
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float a = i * 2.39996f + 1, q = 1.4f + 2.8f * rnd(i, 8), o = smooth((t - 12 - i) / 6) * left; m.light(cos(a) * q, 5.4f + 0.6f * rnd(i, 9), sin(a) * q, 0.55f * o, GOLD, o); }
        for (int i = 0, n = m.some(26, 10); i < n; i++) { float f = frac(t * 0.022f + rnd(i, 5)), a = i * 2.4f, q = 1.2f + (r - 3) * (float) Math.sqrt(rnd(i, 6)); mend(m, cos(a) * q, 5.5f * (1 - f), sin(a) * q, 0.13f * sin(PI * f) * smooth((t - 10) / 8) * left); }
    }

    /** Briar Prison: thorned briars shoot up round the place and weave shut into a cage hung with blue roses; it tightens with each bite. */
    private void prison(MagicMesh m, float t, float dur, float r) {
        float left = stay(t, dur, 10), g = ease((t + 1) / 7), pinch = 1 - 0.09f * sin(PI * clamp(frac(t / 20) * 3)), h = 3.7f * left;
        for (int k = 0; k < 12; k++) {
            float a = k * TAU / 12, way = k % 2 == 0 ? 1 : -1; int n = 10;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f) * g, q = r * (1 - 0.78f * f * f * f) * pinch, w = a + way * 1.15f * f; PX[i] = cos(w) * q; PY[i] = h * sin(f * PI / 2); PZ[i] = sin(w) * q; }
            vine(m, n, 0.21f * left, 5, 0xFF10200C, 0xFF46682A);
            for (int i = 1; i < n - 1; i++) { float w = (float) Math.atan2(PZ[i], PX[i]) + (i % 2 == 0 ? 0.5f : -0.5f) + (i % 3 == 0 ? PI : 0); thorn(m, PX[i], PY[i], PZ[i], cos(w) * 0.34f * left, (i % 2 == 0 ? 0.2f : -0.12f) * left, sin(w) * 0.34f * left, 0.08f * left, 0xFF33120C, 0xFFE0C088); }
        }
        for (int j = 0; j < 2; j++) { float y = (j == 0 ? 0.75f : 2.3f) * left, q = r * (j == 0 ? 1.02f : 0.86f) * pinch; for (int i = 0; i < 20; i++) { float a = i * TAU / 19 * ease((t - 2 - j * 2) / 8); PX[i] = cos(a) * q; PY[i] = y + 0.22f * sin(a * 5 + j * 2); PZ[i] = sin(a) * q; } for (int i = 0; i < 20; i++) { X[i] = PX[i]; Y[i] = PY[i]; Z[i] = PZ[i]; W[i] = 0.1f * left; } stem(m, 20, 4, 0xFF10200C, 0xFF46682A, 0, 0, 0); }
        for (int i = 0, n = m.some(7, 4); i < n; i++) { float a = i * TAU / n + 0.3f, f = 0.25f + 0.35f * (i % 2), q = r * (1 - 0.7f * f * f * f) * pinch, o = ease((t - 5 - i) / 6) * left; put(m, ROSE, cos(a) * q * 1.04f, h * sin(f * PI / 2), sin(a) * q * 1.04f, 0.072f * o, PI / 2 - a, 1.15f); }
        put(m, ROSE, 0, h * 0.99f, 0, 0.13f * ease((t - 7) / 6) * left, t * 0.01f, 0);
        for (int i = 0; i < 12; i++) { float a = i * TAU / 12 + 0.26f; leaf(m, cos(a) * r, 0.05f, sin(a) * r, cos(a), 0.25f, sin(a), 1.0f * g * left); }
        ring(m, 0.1f, r * 1.25f, clamp(t / 9), 0xFF6A9AFF);
        motes(m, 0.2f, r, h, 12, 0.13f, t, left, 0xFF80A8FF);
    }

    /** Healing Bloom: the ground round the great bud becomes one huge open lily, ring inside ring, that breathes a healing wave every second. */
    private void lotus(MagicMesh m, float t, float dur, float r) {
        float left = stay(t, dur, 14), beat = frac(t / 20), lift = sin(PI * clamp(beat * 2.5f));
        for (int ring = 0; ring < 3; ring++) {
            int n = m.some(ring == 0 ? 12 : ring == 1 ? 10 : 8, 6); float open = ease((t + 2 - ring * 3) / 14) * left, from = ring == 0 ? r * 0.56f : ring == 1 ? r * 0.34f : 1.0f, long_ = ring == 0 ? r * 0.5f : ring == 1 ? r * 0.4f : r * 0.28f;
            for (int i = 0; i < n; i++) { float a = (i + ring * 0.5f) * TAU / n, c = cos(a), s = sin(a); blade(m, c * from, 0.05f + 0.06f * ring, s * from, c, 0, s, 0, 1, 0, long_ * open, ring == 0 ? 0.26f : 0.3f, (ring == 0 ? 1.0f : ring == 1 ? 0.6f : 0.75f) + 0.25f * lift, ring == 2 ? HEART0 : DEEP, ring == 0 ? DEEP : blend(DEEP, PINK, 0.5f), ring == 0 ? PINK : ring == 1 ? PALE : 0xFFFFFFFF); }
        }
        for (int i = 0, n = m.some(12, 6); i < n; i++) { float a = i * TAU / n + 0.26f; leaf(m, cos(a) * r * 0.7f, 0.02f, sin(a) * r * 0.7f, cos(a), 0.12f, sin(a), r * 0.42f * ease((t - 4) / 12) * left); put(m, DAISY, cos(a) * r, 0, sin(a) * r, 0.07f * ease((t - 8 - i * 0.7f) / 8) * left, a, 0); }
        if (t > 3) { ring(m, 0.55f, r, beat * 1.25f, MEND); ring(m, 1.1f, r * 0.7f, beat * 1.25f - 0.15f, GOLD); }
        for (int i = 0, n = m.some(16, 8); i < n; i++) { float f = frac(beat + rnd(i, 2) * 0.35f), a = i * 2.39996f, q = 1.3f + (r - 1.6f) * (float) Math.sqrt(rnd(i, 3)); mend(m, cos(a) * q, 0.35f + 2.2f * f, sin(a) * q, 0.27f * sin(PI * f) * left * smooth(t / 8)); }
        motes(m, 0.2f, r * 0.9f, 2.6f, 20, 0.15f, t, left * smooth(t / 10), GOLD);
    }

    /** Ivy Barrier: flowering vines race up both faces of the leaf wall and knot over its top; where a shot would strike, a green ripple eats it. The wall runs along z. */
    private void ivy(MagicMesh m, float t, float dur) {
        float left = stay(t, dur, 10), g = ease((t + 1) / 9);
        for (int side = -1; side <= 1; side += 2) {
            float x = side * 0.62f;
            for (int k = 0; k < 6; k++) {
                float z = -2.5f + k; int n = 8;
                for (int i = 0; i < n; i++) { float f = i / (n - 1f) * g; PX[i] = x + side * 0.08f * sin(f * 9 + k); PY[i] = 3.15f * f * left; PZ[i] = z + 0.3f * sin(f * 7 + k * 2 + side); }
                vine(m, n, 0.17f * left, 4, STEM0, STEM1);
                leaf(m, x, 0.8f + 0.25f * (k % 2), z, side * 0.5f, 0.1f, (k % 2 == 0 ? 0.85f : -0.85f), 0.75f * g * left); leaf(m, x, 1.9f - 0.25f * (k % 2), z, side * 0.5f, 0.2f, (k % 2 == 0 ? -0.85f : 0.85f), 0.85f * g * left); leaf(m, x, 2.75f - 0.3f * (k % 2), z, side * 0.5f, -0.1f, (k % 2 == 0 ? 0.85f : -0.85f), 0.8f * g * left); leaf(m, x, 0.15f, z, side * 0.75f, 0.45f, (k % 2 == 0 ? -0.5f : 0.5f), 0.85f * g * left);
            }
            for (int i = 0, n = m.some(12, 8); i < n; i++) { float z = -2.45f + 4.9f * frac(i * 0.618f + 0.1f), y = 0.35f + 2.4f * frac(i * 0.385f + 0.2f + 0.3f * side), o = ease((t - 3 - y * 2) / 7) * left; put(m, i % 3 == 0 ? DAISY : i % 3 == 1 ? TULIP : ALLIUM, x + side * 0.1f, y - 0.3f * o, z, 0.075f * o, i, 0); }
        }
        for (int c = 0; c < 2; c++) { for (int i = 0; i < 20; i++) { float f = i / 19f, z = -2.7f + 5.4f * f; PX[i] = (c == 0 ? 0.45f : -0.45f) * cos(f * 14); PY[i] = (3.05f + 0.35f * Math.abs(sin(f * PI * 4 + c))) * left * ease((t - 4) / 7); PZ[i] = z; } for (int i = 0; i < 20; i++) { X[i] = PX[i]; Y[i] = PY[i]; Z[i] = PZ[i]; W[i] = 0.11f * left; } stem(m, 20, 4, STEM0, STEM1, 0, 0, 0); }
        for (int i = 0; i < 5; i++) put(m, TULIP, 0, 2.75f * left, -2 + i, 0.075f * ease((t - 9 - i) / 6) * left, i, 0);
        for (int i = 0; i < 3; i++) { float e = frac(t / 18 + i / 3f); int seed = (int) (t / 18 + i / 3f) * 3 + i; if (t > 6) ripple(m, -0.95f, 0.7f + 1.7f * rnd(seed, 1), -2 + 4 * rnd(seed, 2), 1, 0, 0, 1.2f * left, e, MEND); }
        for (int i = 0, n = m.some(18, 8); i < n; i++) { float f = frac(t * 0.013f + rnd(i, 3)), z = -2.6f + 5.2f * rnd(i, 4), x = (i % 2 == 0 ? 1 : -1) * (0.75f + 0.3f * rnd(i, 5)); loose(m, x, 3.1f * (1 - f), z + 0.3f * sin(t * 0.08f + i), i * 2 + t * 0.12f, 0.3f * sin(PI * f) * left, i % 2 == 0 ? PINK : PALE); }
    }

    /** Petal Storm: a turning wall of hundreds of petals round you, wide at the top, with streaks of pink wind through it. */
    private void storm(MagicMesh m, float t, float dur, float r) {
        float left = stay(t, dur, 14), g = ease((t + 2) / 12);
        for (int i = 0, n = m.some(190, 80); i < n; i++) {
            float h = 0.15f + 3.9f * rnd(i, 1) * rnd(i, 7) + 0.25f * sin(t * 0.09f + i), q = r * (0.62f + 0.38f * rnd(i, 2)) * (0.78f + 0.24f * h / 4) * (0.4f + 0.6f * g), a = rnd(i, 3) * TAU + t * (0.13f + 0.07f * rnd(i, 4)), c = cos(a), s = sin(a), tip = sin(t * 0.3f + i * 2);
            if (i % 9 == 0) leaf(m, c * q, h * g, s * q, -s, 0.3f * tip, c, 0.45f * left);
            else petal(m, c * q, h * g, s * q, -s, 0.35f * tip, c, c * 0.6f, 0.7f * tip + 0.4f, s * 0.6f, (0.22f + 0.2f * rnd(i, 5)) * left, 0.46f, 0.35f, i % 3 == 0 ? PALE : PINK);
        }
        for (int k = 0; k < 9; k++) {
            float a = k * 2.39996f + t * 0.18f, h = 0.3f + 3.3f * frac(k * 0.37f), q = r * (0.68f + 0.3f * frac(k * 0.61f)) * (0.4f + 0.6f * g);
            for (int i = 0; i <= 10; i++) { float f = i / 10f, w = a + 1.9f * f; m.point(cos(w) * q, h + 0.5f * f, sin(w) * q, (k % 3 == 0 ? 0.05f : 0.13f) * sin(PI * f) * f * left * 1.4f, alpha(k % 3 == 0 ? 0xFFFFFFFF : blend(0xFFC8306C, 0xFFFFC8DC, f * f), f)); }
            m.ribbon(RIBBON, k % 3 == 0, 1, -t * 0.1f);
        }
        ring(m, 0.1f, r * 1.05f, frac(t / 10), PINK);
    }

    /** Flower Princess Utopia: a flower palace rises, eight columns of vine with great blossoms, garland arches between them and one crowned bloom overhead raining gold. */
    private void utopia(MagicMesh m, float t, float dur, float r) {
        float left = stay(t, dur, 16), q = r * 0.86f, high = 3.6f;
        for (int k = 0; k < 8; k++) {
            float a = k * TAU / 8 + PI / 8, c = cos(a), s = sin(a), g = ease((t + 1 - k * 0.7f) / 14) * left, top = high * g; if (g < 0.03f) continue;
            for (int i = 0; i < 8; i++) { float f = i / 7f; PX[i] = c * q; PY[i] = top * f; PZ[i] = s * q; } braid(m, 8, 2, 0.24f * g, 0.15f * g, 9, 4);
            float o = ease((t - 9 - k * 0.7f) / 12);
            for (int i = 0; i < 6; i++) { float w = i * TAU / 6 + a, x = cos(w), z = sin(w), e = 0.25f + 1.0f * o; petal(m, c * q, top, s * q, x * sin(e), cos(e), z * sin(e), -x * cos(e), sin(e), -z * cos(e), 1.5f * g, 0.4f, 0.3f, k % 2 == 0 ? PINK : PALE); }
            m.light(c * q, top + 0.5f, s * q, 0.9f * o * left, GOLD, o * left);
            leaf(m, c * q, 0.05f, s * q, c, 0.3f, s, 1.4f * g); leaf(m, c * q, 0.05f, s * q, -s, 0.3f, c, 1.2f * g);
            float a2 = a + TAU / 8, o2 = ease((t - 12 - k * 0.7f) / 14);
            if (o2 > 0.03f) { for (int i = 0; i < 7; i++) { float f = i / 6f * o2; PX[i] = mix(c * q, cos(a2) * q, f); PY[i] = top + 1.25f * sin(PI * f) * left; PZ[i] = mix(s * q, sin(a2) * q, f); } vine(m, 7, 0.12f * left, 4, STEM0, STEM1); put(m, k % 2 == 0 ? ALLIUM : TULIP, PX[3], PY[3] - 0.45f, PZ[3], 0.075f * o2 * left, k, 0); }
        }
        float crown = ease((t - 8) / 16) * left, y = 7.2f;
        for (int ring = 0; ring < 2; ring++) for (int i = 0, n = ring == 0 ? 10 : 7; i < n; i++) { float w = (i + ring * 0.5f) * TAU / n + t * (ring == 0 ? 0.008f : -0.01f), x = cos(w), z = sin(w), e = (ring == 0 ? 1.85f : 2.4f); petal(m, 0, y, 0, x * sin(e), cos(e), z * sin(e), x * cos(e), -sin(e), z * cos(e), (ring == 0 ? 3.0f : 1.9f) * crown, 0.34f, -0.25f, ring == 0 ? PINK : PALE); }
        hoop(m, 0, y + 0.55f, 0, 0, 1, 0, 1.05f * crown, 0.09f, 0.13f, t * 0.02f, 24, 0xFFB87A10, 0xFFFFF090, crown);
        for (int i = 0; i < 8; i++) { float w = i * TAU / 8 + t * 0.02f, x = cos(w) * 1.05f * crown, z = sin(w) * 1.05f * crown; thorn(m, x, y + 0.65f, z, x * 0.12f, (i % 2 == 0 ? 0.85f : 0.55f) * crown, z * 0.12f, 0.16f * crown, 0xFFC88A10, 0xFFFFF6A8); }
        m.light(0, y - 0.4f, 0, 2.6f * crown, GOLD, 0.8f * crown);
        for (int i = 0; i < 8; i++) { float w = i * TAU / 8 + t * 0.006f; m.point(cos(w), y - 0.3f, sin(w), 0.12f, alpha(GOLD, 0.6f * crown)); m.point(cos(w) * r * 0.55f, 0.1f, sin(w) * r * 0.55f, 0.6f, alpha(GOLD, 0)); m.ribbon(SOFT, false, 0, 0.5f); }
        for (int i = 0, n = m.some(34, 14); i < n; i++) { float f = frac(t * 0.009f * (0.8f + 0.4f * rnd(i, 1)) + rnd(i, 2)), a = i * 2.39996f + f * 2, w = 0.6f + (r - 1) * (float) Math.sqrt(rnd(i, 3)) * (0.3f + 0.7f * f); loose(m, cos(a) * w, 6.8f * (1 - f), sin(a) * w, i + t * 0.08f, 0.45f * sin(PI * f) * crown, i % 3 == 0 ? GOLD : PINK); }
        for (int i = 0; i < 18; i++) { float a = i * TAU / 18; blade(m, cos(a) * r * 0.9f, 0.06f, sin(a) * r * 0.9f, cos(a), 0, sin(a), 0, 1, 0, 1.15f * ease((t - i * 0.3f) / 12) * left, 0.46f, 0.55f, DEEP, DEEP, i % 2 == 0 ? PINK : PALE); }
        ring(m, 0.15f, r, frac(t / 20), GOLD);
        motes(m, 0.2f, r, 3.5f, 20, 0.2f, t, left * smooth(t / 14), GOLD);
    }

    /** Lullaby Blossom: a curling stalk bends over the sleeper with a great bellflower that sways and sings; rings of sound sink over him and notes drift round. */
    private void lullaby(MagicMesh m, float t, float dur, float r) {
        float left = stay(t, dur, 10), g = ease((t + 2) / 8), u = r / 1.4f, sway = 0.22f * sin(t * 0.17f), top = 4.9f * g;
        for (int i = 0; i < 14; i++) { float f = i / 13f * g, a = f * PI * 0.62f; PX[i] = -0.55f * u * cos(f * f * PI / 2); PY[i] = (top + 0.45f) * sin(a * 0.8f + f * f * 0.65f); PZ[i] = -1.8f * u * cos(f * PI / 2); }
        braid(m, 14, 2, 0.16f * left, 0.16f * left, 8, 4);
        leaf(m, PX[3], PY[3], PZ[3], -0.8f, 0.3f, 0.5f, 1.9f * g * left); leaf(m, PX[6], PY[6], PZ[6], 0.2f, 0.2f, -1, 1.6f * g * left);
        float bx = PX[13], by = PY[13], bz = PZ[13];
        PaintFigure.rest(); PaintFigure.bend(0, sway * 0.6f, 0, sway); if (g * left > 0.05f) BELL.draw(m, bx, by + 0.05f, bz, 0.145f * g * left, t * 0.025f, 0, -99, 99, 0.1f, 0xFFFFFFFF);
        float mouth = by - 2.35f * g;
        m.light(bx, mouth + 0.2f, bz, 0.9f * g * left, LILAC, left);
        for (int i = 0; i < 3; i++) { float e = frac(t / 16 + i / 3f); if (t + 3 > i * 5.3f) ripple(m, bx * (1 - e), mix(mouth, 0.25f, e), bz * (1 - e), 0, 1, 0, (0.6f + 1.3f * e) * u * left, 0.12f + 0.75f * e, i == 1 ? 0xFFE0D0FF : LILAC); }
        for (int i = 0, n = m.some(7, 4); i < n; i++) { float f = frac(t * 0.022f + i / (float) n), a = i * 2.4f + t * 0.06f, q = (1.0f + 1.0f * f) * u, o = smooth(f * 6) * smooth((1 - f) * 4) * smooth((t + 1) / 6) * left; put(m, NOTE, cos(a) * q, mouth - 0.3f - 0.9f * f + 0.25f * sin(t * 0.14f + i), sin(a) * q, 0.1f * o, -a + PI / 2, 0.15f * sin(t * 0.2f + i)); }
        for (int i = 0; i < 10; i++) { float a = i * TAU / 10 + 0.2f; blade(m, cos(a) * r * 0.55f, 0.05f, sin(a) * r * 0.55f, cos(a), 0, sin(a), 0, 1, 0, 0.75f * u * ease((t - i * 0.4f) / 8) * left, 0.34f, 0.6f, 0xFF5A48B0, LILAC, 0xFFEAE4FF); }
        for (int i = 0, n = m.some(10, 5); i < n; i++) { float f = frac(t * 0.015f + rnd(i, 3)), a = i * 2.4f + f * 3; loose(m, cos(a) * r * 0.9f, mouth * (1 - f), sin(a) * r * 0.9f, a, 0.24f * sin(PI * f) * left, PALE); }
    }

    /** Princess Healing Flower Garden: a tidy round garden, hedge of leaf blocks, beds of tulips and daisies, paths of petals, and each second a wave of mending. */
    private void garden(MagicMesh m, float t, float dur, float r) {
        float left = stay(t, dur, 10), beat = frac(t / 20);
        for (int i = 0, n = m.some(32, 18); i < n; i++) { float a = i * TAU / n, g = ease((t + 2 - (i % 4)) / 7) * left; put(m, i % 4 == 0 ? BLOOMLEAVES : LEAVES, cos(a) * r, 0.34f * g, sin(a) * r, 0.042f * g, -a, 0); }
        for (int i = 0; i < 18; i++) { float a = i * TAU / 18 + 0.17f, g = ease((t - 1 - (i % 3)) / 8) * left; put(m, DAISY, cos(a) * r * 0.77f, 0, sin(a) * r * 0.77f, 0.085f * g, a, 0); }
        for (int i = 0; i < 12; i++) { float a = i * TAU / 12, g = ease((t + 1 - (i % 3)) / 8) * left; put(m, TULIP, cos(a) * r * 0.46f, 0, sin(a) * r * 0.46f, 0.082f * g, a, 0); }
        for (int k = 0; k < 6; k++) { float a = k * TAU / 6 + 0.26f, c = cos(a), s = sin(a); for (int j = 0; j < 4; j++) { float q = 1.3f + j * (r - 1.8f) / 4; blade(m, c * q, 0.05f, s * q, c, 0, s, 0, 1, 0, 1.0f * ease((t - j * 2) / 6) * left, 0.34f, 0.12f, 0xFFE8B8C8, 0xFFF0D8E0, 0xFFFFFFFF); } }
        ring(m, 0.3f, r, beat * 1.2f, MEND); ring(m, 0.9f, r * 0.62f, beat * 1.2f - 0.12f, 0xFFFFF0B0);
        for (int i = 0, n = m.some(16, 8); i < n; i++) { float f = clamp(beat * 1.5f - 0.5f * rnd(i, 1)), a = i * 2.39996f, q = 1.4f + (r - 2) * (float) Math.sqrt(rnd(i, 2)); mend(m, cos(a) * q, 0.6f + 2.2f * f, sin(a) * q, 0.2f * sin(PI * f) * left); }
        motes(m, 0.2f, r, 2.2f, 16, 0.14f, t, left * smooth(t / 10), 0xFFD8FFA0);
    }

    // ------------------------------------------------------------------ bursts
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        switch (spell) {
            case 0 -> arrived(m, t, dur, p / 0.6f);
            case 4 -> sprout(m, t, dur, p / 0.7f);
            case 6 -> sprite(m, t, dur, p / 0.9f);
            case 9 -> detonate(m, t, dur, p / 1.2f);
            case 10 -> cradle(m, t, dur, p / 1.2f);
            case 11 -> robe(m, t, dur, p / 1.4f);
            case 13 -> pop(m, t, dur, p / 0.6f);
            case 15 -> { if (dur < 15) spring(m, t, dur, p); else land(m, t, dur, p); }          // the take off runs 14 ticks, the landing 16
            case 17 -> wisteria(m, t, dur, p / 1.67f);
            default -> { return false; }
        }
        return true;
    }

    /** Guidepost, the mending: two strands of little flowers wind up round the one it led to, with marks of healing. */
    private void arrived(MagicMesh m, float t, float dur, float u) {
        float left = stay(t, dur, 6), up = ease((t + 2) / (dur * 0.6f));
        for (int c = 0; c < 2; c++) {
            for (int i = 0; i < 14; i++) { float f = i / 13f * up, a = c * PI + f * 6 + t * 0.12f, q = (1.5f - 0.35f * f) * u; PX[i] = cos(a) * q; PY[i] = -0.3f + 3.2f * f * u; PZ[i] = sin(a) * q; }
            vine(m, 14, 0.11f * u * left, 4, STEM0, STEM1);
            for (int i = 2; i < 14; i += 2) put(m, i % 4 == 2 ? DAISY : DANDY, PX[i], PY[i] - 0.25f, PZ[i], 0.085f * u * left * ease((t - i * 0.5f) / 5), i, 0);
        }
        for (int i = 0; i < 7; i++) { float f = clamp((t - i) / 14f), a = i * 2.39996f; mend(m, cos(a) * 1.0f * u, (0.4f + 3.2f * f) * u, sin(a) * 1.0f * u, 0.34f * u * sin(PI * f)); }
        ring(m, -0.22f, 2.2f * u, clamp(t / 14), GOLD); m.light(0, 0.8f * u, 0, 1.5f * u * left, GOLD, 0.7f * left);
        sparks(m, 0, 1.6f * u, 0, 1.6f * u, clamp((t - 8) / 14), 14, 3, GOLD, 0xFFFFFFF0);
    }

    /** Seed Bloom, where it lands: the seed splits, a giant poppy shoots up between two huge leaves, roots run out and the soil jumps. */
    private void sprout(MagicMesh m, float t, float dur, float u) {
        float left = stay(t, dur, 5), g = ease((t + 1) / 6), foot = -0.9f, R = 2.4f * u;
        float over = 1 + 0.18f * sin(PI * clamp((t - 3) / 6));
        put(m, POPPY, 0, foot, 0, 0.38f * u * g * over * left, t * 0.05f, -0.12f);
        float shut = mix(2.0f, 0.55f, ease((t - 1) / 9));
        for (int i = 0; i < 8; i++) { float a = i * TAU / 8 + 0.2f, c = cos(a), s = sin(a); blade(m, c * 0.35f, foot + 0.12f, s * 0.35f, c, 0, s, 0, 1, 0, R * (i % 2 == 0 ? 1.05f : 0.85f) * g * left, 0.4f, shut, RED0, RED1, RED2); }
        for (int s = -1; s <= 1; s += 2) blade(m, 0, foot + 0.05f, 0, s * 0.7f * cos(0.7f), 0.7f, s * 0.7f * sin(0.7f), -s * 0.5f, 0.75f, -s * 0.4f, R * 1.1f * g * left, 0.36f, -0.35f, LEAF0, LEAF0, LEAF1);
        for (int k = 0; k < 7; k++) { float a = k * TAU / 7 + 0.3f; int n = 8; for (int i = 0; i < n; i++) { float f = i / (n - 1f) * g, q = R * f, w = a + 0.3f * sin(f * 6 + k); PX[i] = cos(w) * q; PY[i] = foot + 0.08f + 0.2f * Math.abs(sin(f * 7)) + 0.6f * smooth((f - 0.7f) / 0.3f); PZ[i] = sin(w) * q; } vine(m, n, 0.16f * u * left, 4, BARK0, BARK1); leaf(m, PX[n - 1], PY[n - 1], PZ[n - 1], cos(a), 0.9f, sin(a), 0.55f * u * g * left); }
        float e = clamp(t / 16);
        for (int i = 0, n = m.some(14, 7); i < n; i++) { float a = i * 2.39996f, d = R * (0.4f + 0.7f * rnd(i, 1)) * ease(e), q = 0.13f * u * (1 - e * e); box(m, cos(a) * d, foot + 2.6f * e * (0.5f + rnd(i, 2)) - 3.0f * e * e, sin(a) * d, q * cos(t * 0.3f), 0, q * sin(t * 0.3f), 0, q, 0, -q * sin(t * 0.3f), 0, q * cos(t * 0.3f), i % 2 == 0 ? BARK0 : LEAF0, i % 2 == 0 ? BARK1 : LEAF1, 1); }
        ring(m, foot + 0.15f, R * 1.15f, clamp(t / 12), MEND); m.light(0, foot + 2.2f * u * g, 0, 1.2f * u * (1 - smooth(t / 10)), GOLD, 1);
    }

    /** Flower Sprite: a bud hangs in the air, spins and opens into a tiny fairy, a skirt of petals, a golden head and two pairs of glowing leaf wings. */
    private void sprite(MagicMesh m, float t, float dur, float u) {
        float left = stay(t, dur, 5), bud = 1 - smooth((t - 6) / 3), open = ease((t - 6) / 6);
        u *= 1.3f;
        PaintFigure.rest(); PaintFigure.bend(0, 0, 0, t * 0.8f); if (bud > 0.05f) BUD.draw(m, 0, 0.8f, 0, 0.13f * u * ease((t + 2) / 4) * bud, 0, PI / 2, -99, 99, 0.1f, 0xFFFFFFFF);
        float up = 0.9f;
        m.facing(0, up, 0, G);
        ripple(m, 0, up, 0, G[0], G[1], G[2], 2.2f * u, clamp((t + 1) / 10), GOLD);
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + t * 0.2f, c = cos(a), s = sin(a), e = mix(0.15f, 0.95f, open); petal(m, 0, up + 0.05f, 0, c * sin(e), -cos(e), s * sin(e), c * cos(e), sin(e), s * cos(e), 0.95f * u * open * left, 0.42f, 0.35f, i % 2 == 0 ? PINK : PALE); }
        FlowSoft.heap(m, 0, up + 0.2f, 0, 0.17f * u * open * left, 1, DEEP, PINK, 5);
        for (int i = 0; i < 5; i++) { float a = i * TAU / 5 + 0.3f; petal(m, 0, up + 0.72f * u, 0, cos(a) * 0.9f, 0.3f, sin(a) * 0.9f, 0, 1, 0, 0.4f * u * open * left, 0.45f, 0.4f, 0xFFFFFFFF); }
        if (open > 0.05f) {
            float flap = 0.35f * sin(t * 1.3f);
            for (int side = -1; side <= 1; side += 2) for (int pair = 0; pair < 2; pair++) {
                float a = (pair == 0 ? 0.55f : -0.45f) + flap * (pair == 0 ? 1 : 0.6f), L = (pair == 0 ? 2.1f : 1.4f) * u * open * left, c = cos(a) * side, s = sin(a);
                for (int v = 0; v < 5; v++) { float f = v / 4f, w = sin(PI * (0.08f + 0.87f * f)) * L * 0.28f, x = c * L * f, y = s * L * f; for (int k = -1; k <= 1; k++) { float wx = x - s * w * k * side, wy = y + c * w * k * side; m.node(G[3] * wx + G[6] * wy - G[0] * 0.15f, up + G[4] * wx + G[7] * wy - G[1] * 0.15f, G[5] * wx + G[8] * wy - G[2] * 0.15f, 0.5f, 0.5f, k == 0 ? alpha(0xFFE8FFB0, 0.95f) : alpha(0xFF66D060, 0.85f)); } }
                m.net(MOON, false, 3);
                m.point(0, up, 0, 0.02f, 0xFFF8FFE0); for (int v = 1; v < 5; v++) { float f = v / 4f, x = c * L * f, y = s * L * f; m.point(G[3] * x + G[6] * y, up + G[4] * x + G[7] * y, G[5] * x + G[8] * y, 0.035f * (1 - 0.6f * f), 0xFFF8FFE0); } m.ribbon(SOFT, true, 0, 0.5f);
            }
            FlowSoft.heap(m, 0, up + 0.58f * u, 0, 0.27f * u * open * left, 1, HEART0, HEART1, 2);
        }
        for (int i = 0, n = m.some(12, 6); i < n; i++) { float a = i * TAU / n + t * 0.28f, q = (0.45f + 0.9f * ease(t / 16)) * u; m.sprite(SPARK, true, cos(a) * q * 1.3f, up - 0.8f + 1.8f * frac(i * 0.37f + t * 0.035f), sin(a) * q * 1.3f, 0.24f * u * left, a, i % 2 == 0 ? GOLD : MEND); }
        m.light(0, up, 0, 1.4f * u * (1 - smooth((t - 8) / 8)), GOLD, 0.8f);
    }
    private static void heapHeart(MagicMesh m, float x, float y, float z, float h, float[] g) { FlowSoft.heap(m, x + g[0] * h * 0.5f, y + g[1] * h * 0.5f, z + g[2] * h * 0.5f, h, 1, HEART0, HEART1, 2); }

    /** Flower Cannon, the hit: the mana goes off as a star of pink crystal spears with rings and a spray of torn petals. */
    private void detonate(MagicMesh m, float t, float dur, float u) {
        float left = stay(t, dur, 8), g = ease((t + 1) / 4), R = 2.6f * u;
        for (int i = 0, n = m.some(12, 8); i < n; i++) { float x = way(i, n, 0), y = way(i, n, 1), z = way(i, n, 2), l = R * (0.75f + 0.5f * rnd(i, 1)) * g, d = 0.35f * u + R * 0.45f * clamp((t - 6) / 14); m.shard(x * d, y * d + 0.2f, z * d, x * l * left, y * l * left, z * l * left, 0.36f * u * left, t * 0.2f + i, i % 2 == 0 ? 0xF8E83878 : 0xF4FF98C4); }
        for (int k = 0; k < 2; k++) { m.ring(0, 0.9f * u * g * left, 0xE0FF5090); m.ring(0.01f, 0.01f, 0xFFFFFFFF); }
        FlowSoft.heap(m, 0, 0.2f, 0, 0.75f * u * g * left * (1 - 0.4f * clamp(t / dur)), 1, 0xFFE03C80, 0xFFFFE4F0, 3);
        m.light(0, 0.2f, 0, 2.6f * u * (1 - smooth(t / 14)), 0xFFFF80B8, 1);
        ripple(m, 0, 0.2f, 0, 1, 0, 0, 3.2f * u, clamp(t / 12), PALE); ripple(m, 0, 0.2f, 0, 0, 1, 0, 2.8f * u, clamp((t - 2) / 12), PINK); ripple(m, 0, 0.2f, 0, 0, 0, 1, 2.4f * u, clamp((t - 4) / 12), MEND);
        float e = clamp(t / dur);
        for (int i = 0, n = m.some(24, 10); i < n; i++) { float d = R * 1.4f * (0.4f + 0.7f * rnd(i, 31)) * ease(e * 1.4f); loose(m, way(i, n, 0) * d, 0.2f + way(i, n, 1) * d - 1.6f * e * e, way(i, n, 2) * d, i * 1.9f + e * 6, 0.55f * u * left, i % 3 == 0 ? PALE : PINK); }
    }

    /** Dream-Healing Flower Cradle: vines weave a cradle under them, tall white petals cup them, four waves of mending climb it. */
    private void cradle(MagicMesh m, float t, float dur, float u) {
        float left = stay(t, dur, 9), g = ease((t + 2) / 9), shut = smooth((t - 5) / 14) * (1 - smooth((t - dur + 12) / 10));
        for (int i = 0, n = 7; i < n; i++) { float a = i * TAU / n, c = cos(a), s = sin(a), e = mix(0.95f, 0.34f, shut); petal(m, c * 0.45f * u, -0.95f, s * 0.45f * u, c * sin(e), cos(e), s * sin(e), -c * cos(e), sin(e), -s * cos(e), 1.75f * u * g * left, 0.34f, 0.22f, PALE); }
        for (int k = 0; k < 8; k++) {
            float a = k * TAU / 8 + 0.39f, c = cos(a), s = sin(a); int n = 9;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f) * g, w = a + 0.6f * sin(f * 3) * (k % 2 == 0 ? 1 : -1), q = (0.35f + 1.05f * sin(PI * f * (0.55f + 0.33f * shut))) * u; PX[i] = cos(w) * q; PY[i] = -1.0f + 2.55f * f * f * 0.4f + 2.55f * f * 0.6f; PZ[i] = sin(w) * q; }
            vine(m, n, 0.085f * u * left, 4, STEM0, STEM1);
            put(m, k % 2 == 0 ? DAISY : TULIP, PX[n - 1], PY[n - 1] - 0.15f, PZ[n - 1], 0.045f * u * g * left, a, 0);
            leaf(m, c * 0.9f * u, -0.95f, s * 0.9f * u, c, 0.12f, s, 0.8f * u * g * left);
        }
        for (int j = 0; j < 2; j++) { float y = -0.75f + 0.33f * j, q = (0.95f + 0.2f * j) * u * g; for (int i = 0; i < 18; i++) { float a = i * TAU / 17 + j; X[i] = cos(a) * q; Y[i] = y + 0.09f * sin(i * 2.3f); Z[i] = sin(a) * q; W[i] = 0.1f * u * left; } stem(m, 18, 4, BARK0, BARK1, 0, 0, 0); }
        for (int i = 0; i < 4; i++) { float e = clamp((t + 1 - i * 10) / 12); if (e <= 0 || e >= 1) continue; float y = -0.9f + 2.7f * e, q = (1.6f - 0.3f * e) * u; for (int k = 0; k <= 20; k++) { float a = k * TAU / 20; m.point(cos(a) * q, y, sin(a) * q, 0.12f * sin(PI * e) * u, i % 2 == 0 ? MEND : GOLD); } m.ribbon(SOFT, false, 0, 0.5f); for (int k = 0; k < 5; k++) { float a = k * TAU / 5 + i; mend(m, cos(a) * q * 0.85f, y + 0.25f, sin(a) * q * 0.85f, 0.17f * u * sin(PI * e)); } }
        m.halo(0, 0.2f, 0, 0.8f, 1.8f * u, alpha(GOLD, 0.35f * g * left));
        motes(m, -0.8f, 1.2f * u, 2.6f, 14, 0.13f, t, left, GOLD);
    }

    /** Princess-Healing Flower Robe: petals fly in and lay themselves into a gown, a short cape and a wreath above the head. */
    private void robe(MagicMesh m, float t, float dur, float u) {
        float left = stay(t, dur, 12), sway = 0.05f * sin(t * 0.09f);
        for (int i = 0, n = m.some(20, 10); i < n; i++) { float f = clamp((t + 2 - i * 0.9f) / 16), a = i * 0.95f + t * 0.3f; if (f > 0 && f < 1) loose(m, cos(a) * 1.8f * u, -0.9f + 3.6f * f, sin(a) * 1.8f * u, a, 1.0f * u * sin(PI * f), i % 2 == 0 ? PINK : PALE); }
        float open = ease((t + 1) / 8) * (1 - smooth((t - 40) / 20));          // a great blossom opens underfoot as she is dressed
        for (int i = 0; i < 8; i++) { float w = i * TAU / 8 + 0.4f, c = cos(w), d = sin(w); blade(m, c * 0.5f * u, -0.92f, d * 0.5f * u, c, 0, d, 0, 1, 0, 2.1f * u * open, 0.38f, 0.7f, i % 2 == 0 ? DEEP : PINK, i % 2 == 0 ? DEEP : PINK, PALE); }
        for (int j = 0; j < 3; j++) for (int i = 0, n = m.some(10 + j, 7); i < n; i++) {
            float a = (i + j * 0.5f) * TAU / n, c = cos(a), s = sin(a), on = ease((t + 2 - j * 3 - (i % 4)) / 9), e = 2.55f - 0.1f * j + sway, q = (0.4f + 0.16f * j) * u, far = 1.6f * (1 - on), y = 0.12f - 0.3f * j;
            petal(m, c * (q + far) + s * far, y + far * 0.6f, s * (q + far) - c * far, c * sin(e), cos(e), s * sin(e), -c * cos(e), sin(e), -s * cos(e), (0.72f + 0.12f * j) * u * left * (0.4f + 0.6f * on), 0.36f, -0.3f, j == 0 ? PALE : j == 1 ? PINK : 0xFFFF86B0);
        }
        for (int i = 0; i < 8; i++) { float a = i * TAU / 8 + 0.2f, c = cos(a), s = sin(a), on = ease((t - 8 - i) / 8), e = 2.2f; petal(m, c * 0.26f * u, 0.66f, s * 0.26f * u, c * sin(e), cos(e), s * sin(e), -c * cos(e), sin(e), -s * cos(e), 0.5f * u * on * left, 0.42f, -0.25f, 0xFFFFFFFF); }
        hoop(m, 0, 0.1f, 0, 0, 1, 0, 0.38f * u, 0.04f, 0.07f, 0, 16, 0xFFB87A10, 0xFFFFF090, left * smooth((t - 6) / 5));
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + 0.5f; put(m, i % 2 == 0 ? TULIP : DAISY, cos(a) * 0.42f * u, -0.04f, sin(a) * 0.42f * u, 0.03f * u * ease((t - 10 - i) / 6) * left, a, 0); }
        float wreath = ease((t - 12) / 10) * left;
        for (int i = 0; i < 9; i++) { float a = i * TAU / 9 + t * 0.03f, x = cos(a) * 0.46f * u, z = sin(a) * 0.46f * u; put(m, i % 3 == 0 ? DANDY : i % 3 == 1 ? DAISY : TULIP, x, 1.12f + 0.04f * sin(t * 0.1f + i), z, 0.038f * u * wreath, a, 0); leaf(m, x, 1.3f, z, -sin(a), 0.05f, cos(a), 0.3f * wreath); }
        for (int i = 0, n = m.some(14, 7); i < n; i++) { float f = frac(t * 0.016f + rnd(i, 2)), a = i * 2.4f + t * 0.04f, q = (0.75f + 0.6f * rnd(i, 3)) * u; loose(m, cos(a) * q, 1.4f - 2.3f * f, sin(a) * q, a * 2, 0.26f * sin(PI * f) * left, i % 2 == 0 ? PINK : PALE); }
        ring(m, -0.85f, 1.8f * u, clamp(t / 16), PINK); ring(m, -0.85f, 1.5f * u, frac(t / 30), MEND);
        m.halo(0, 0, 0, 0.9f, 1.5f * u, alpha(0xFFFFA8CC, 0.4f * left * smooth(t / 8)));
    }

    /** Flower Bullet, the hit: the bud pops into one neat five-petalled blossom a block wide that faces you, then drops its petals. */
    private void pop(MagicMesh m, float t, float dur, float u) {
        float open = ease((t + 1) / 4), fall = clamp((t - 10) / (dur - 10)), R = 2.1f * u;
        m.facing(0, 0, 0, G);
        for (int i = 0; i < 5; i++) {
            float a = i * TAU / 5 + PI / 2 + 0.5f * (1 - open), c = cos(a), s = sin(a), dx = G[3] * c + G[6] * s, dy = G[4] * c + G[7] * s, dz = G[5] * c + G[8] * s, out = fall * 0.9f * u;
            petal(m, dx * out, dy * out - 1.2f * fall * fall, dz * out, dx, dy, dz, G[0], G[1], G[2], R * open * (1 - smooth((fall - 0.55f) / 0.45f)), 0.52f, 0.2f, PINK);
            leaf(m, 0, 0, 0, G[3] * cos(a + 0.63f) + G[6] * sin(a + 0.63f), G[4] * cos(a + 0.63f) + G[7] * sin(a + 0.63f), G[5] * cos(a + 0.63f) + G[8] * sin(a + 0.63f), R * 0.85f * open * (1 - fall));
        }
        for (int i = 0; i < 5; i++) { float a = i * TAU / 5 - PI / 2 + 0.5f - 0.8f * open, c = cos(a), s = sin(a); petal(m, G[0] * 0.3f, G[1] * 0.3f - 1.2f * fall * fall, G[2] * 0.3f, G[3] * c + G[6] * s, G[4] * c + G[7] * s, G[5] * c + G[8] * s, G[0], G[1], G[2], R * 0.6f * open * (1 - fall), 0.5f, 0.6f, 0xFFFFFFFF); }
        heapHeart(m, G[0] * 0.4f, G[1] * 0.4f, G[2] * 0.4f, 0.45f * u * open * (1 - fall), G);
        m.wave(0, 0, 0, G[0], G[1], G[2], 1.6f * u, clamp(t / 9), 0xFFFF90C0);
        sparks(m, 0, 0, 0, 1.7f * u, clamp(t / dur), 14, 9, GOLD, 0xFFFFF8D0);
    }

    /** Bloom Leap, the take off: a broad flower bursts open where you stood, three vines corkscrew up after you and petals are thrown high. */
    private void spring(MagicMesh m, float t, float dur, float p) {
        float left = stay(t, dur, 4), g = ease((t + 1.5f) / 4), foot = -1.0f, shut = smooth((t - 4) / 7);
        for (int i = 0; i < 9; i++) { float a = i * TAU / 9, c = cos(a), s = sin(a), e = mix(1.4f, 0.95f, shut); petal(m, c * 0.3f, foot + 0.08f, s * 0.3f, c * sin(e), cos(e), s * sin(e), -c * cos(e), sin(e), -s * cos(e), 1.9f * p * g * left, 0.34f, 0.3f, i % 2 == 0 ? PINK : PALE); leaf(m, 0, foot + 0.04f, 0, cos(a + 0.35f), 0.12f, sin(a + 0.35f), 2.1f * p * g * left); }
        float high = 3.6f * ease((t + 1) / 9) * p;
        for (int c = 0; c < 3; c++) { for (int i = 0; i < 14; i++) { float f = i / 13f, a = f * 6 + c * TAU / 3 + t * 0.35f, q = 1.35f - 0.6f * f; PX[i] = cos(a) * q; PY[i] = foot + high * f; PZ[i] = sin(a) * q; } vine(m, 14, 0.14f * left, 4, STEM0, STEM1); leaf(m, PX[9], PY[9], PZ[9], PX[9], 0.5f, PZ[9], 0.6f * left); put(m, TULIP, PX[13], PY[13] - 0.3f, PZ[13], 0.06f * g * left, c, 0); }
        for (int i = 0, n = m.some(24, 10); i < n; i++) { float f = rnd(i, 4) * ease(t / 8), a = i * 2.4f + t * 0.5f, q = 0.7f + 1.1f * rnd(i, 5); loose(m, cos(a) * q, foot + 0.3f + 3.6f * f, sin(a) * q, a, 0.5f * left, i % 3 == 0 ? PALE : PINK); }
        ring(m, foot + 0.15f, 3.0f * p, clamp(t / 10), MEND);
        for (int i = 0; i < 6; i++) { float a = i * TAU / 6, q = 0.6f + 1.8f * ease(t / 8); FlowSoft.puff(m, cos(a) * q, foot + 0.3f, sin(a) * q, 0.35f * left, 0xFF8A7A60, 0xFFD8C8A0, 0.6f * left, i, t); }
    }

    /** Bloom Leap, the landing: a crash of great leaves flat out to 3.5 blocks, vines whipping up in a crown with a blossom on each tip, and dust. */
    private void land(MagicMesh m, float t, float dur, float p) {
        float left = stay(t, dur, 5), g = ease((t + 1) / 5), foot = -0.9f, R = 3.5f * p;
        for (int i = 0; i < 12; i++) { float a = i * TAU / 12, c = cos(a), s = sin(a), q = 0.45f + 0.7f * g; blade(m, c * q, foot + 0.07f, s * q, c, 0, s, 0, 1, 0, (R - 0.9f) * g * left * (i % 2 == 0 ? 1.1f : 0.78f), 0.3f, 0.3f, LEAF0, LEAF0, LEAF1); }
        float up = ease((t - 1) / 5) * left;
        for (int i = 0; i < 8; i++) {
            float a = i * TAU / 8 + 0.3f, c = cos(a), s = sin(a), tall = (i % 2 == 0 ? 2.7f : 1.9f) * p;
            for (int k = 0; k < 8; k++) { float f = k / 7f * up, q = R * (0.3f + 0.6f * f + 0.12f * sin(f * 7)); PX[k] = cos(a + 0.25f * f) * q; PY[k] = foot + tall * sin(f * 1.9f); PZ[k] = sin(a + 0.25f * f) * q; }
            vine(m, 8, 0.19f * left, 4, STEM0, STEM1);
            if (up > 0.2f) for (int k = 0; k < 5; k++) { float w = k * TAU / 5 + t * 0.1f; petal(m, PX[7], PY[7], PZ[7], cos(w), 0.45f, sin(w), 0, 1, 0, 0.55f * up, 0.45f, 0.3f, i % 2 == 0 ? PINK : PALE); }
        }
        ring(m, foot + 0.2f, R * 1.1f, clamp(t / 11), MEND);
        for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = i * TAU / n, q = R * 0.85f * ease(t / 9); FlowSoft.puff(m, cos(a) * q, foot + 0.3f, sin(a) * q, 0.45f * left, 0xFF8A7A60, 0xFFD8C8A0, 0.7f * left, i, t); }
        float e = clamp(t / dur);
        for (int i = 0, n = m.some(20, 8); i < n; i++) { float a = i * 2.39996f, d = R * (0.3f + 0.6f * rnd(i, 1)) * ease(e); loose(m, cos(a) * d, foot + 3.4f * e * (0.3f + rnd(i, 2)) - 2.6f * e * e, sin(a) * d, i + t * 0.4f, 0.45f * left, i % 3 == 0 ? PALE : PINK); }
    }

    /** Wisteria Ward: a garland ring rises overhead and long purple clusters pour down from it in a curtain round all of you. */
    private void wisteria(MagicMesh m, float t, float dur, float u) {
        float left = stay(t, dur, 6), foot = -0.95f, high = foot + 4.1f, R = 2.8f * u;
        for (int i = 0; i < 20; i++) { float a = i * TAU / 19 * ease((t + 3) / 8); X[i] = cos(a) * R; Y[i] = high + 0.15f * sin(a * 6); Z[i] = sin(a) * R; W[i] = 0.14f * left; } stem(m, 20, 4, BARK0, BARK1, 0, 0, 0);
        for (int i = 0, n = m.some(11, 8); i < n; i++) {
            float a = i * TAU / n + 0.15f, o = ease((t + 1.5f - i * 0.45f) / 8) * left;
            put(m, WIST, cos(a) * R, high + 0.05f, sin(a) * R, (0.094f + 0.022f * (i % 2)) * o, -a, 0.09f * sin(t * 0.16f + i));
            leaf(m, cos(a + 0.28f) * R, high, sin(a + 0.28f) * R, cos(a + 0.28f), 0.5f, sin(a + 0.28f), 0.85f * o);
        }
        for (int k = 0; k <= 24; k++) { float a = k * TAU / 24 + t * 0.05f; m.point(cos(a) * R, foot + 0.12f, sin(a) * R, 0.16f * left, LILAC); } m.ribbon(SOFT, false, 0, 0.5f);
        m.ring(0, R * 1.04f, 0x00B89CFF); m.ring(1.5f, R * 1.02f, alpha(0x46B89CFF, left * smooth(t / 6))); m.ring(high - foot, R, 0x00B89CFF); m.turned(SOFT, false, 0, foot, 0, 0, 1, 0, 20, 1, 1, 0, 0, 0, EVEN);
        ring(m, foot + 0.2f, R * 1.2f, clamp(t / 14), LILAC); ring(m, high, R * 1.1f, clamp((t - 6) / 14), 0xFFEAE4FF);
        for (int i = 0, n = m.some(30, 12); i < n; i++) { float f = frac(t * 0.028f + rnd(i, 1)), a = i * 2.39996f, q = R * (0.6f + 0.45f * rnd(i, 2)); loose(m, cos(a) * q + 0.2f * sin(t * 0.1f + i), high - 3.9f * f, sin(a) * q, a + t * 0.15f, 0.24f * sin(PI * f) * left, i % 2 == 0 ? LILAC : 0xFF9A6AE0); }
    }
}
