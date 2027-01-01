package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowSolids.*;
import static com.newuniverse.nusmp.vfx.client.flow.FlowWet.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * Rill's own Painting pages, one drawing each. Casts look along +x (the target at len); zones lie on y 0; where a zone or burst has a front (the screen, the gallery, the menagerie) it is +x.
 */
final class PainterOwnSpells extends MagicArt {
    private static final String[] PAGES = {"color_splash", "ink_darts", "canvas_screen", "gloss_slide", "wet_paint", "vague_azur", "etincelle_rouge", "verdure_embrace", "pigment_storm", "gallery_of_giants", "painted_menagerie"};
    private static final int KIT = NAMES.length - 1, WHITE = 0xFFFFFFFF;
    private static final PaintFigure BUCKET = fig("bucket"), FILL = fig("fill"), DART = fig("dart"), EASEL = fig("easel"), LINEN = fig("linen"), SCENE0 = fig("scene0"), SCENE1 = fig("scene1"), SCENE2 = fig("scene2"), HEART = fig("heart"),
            FRAME = fig("frame"), GIANT = fig("giant"), HOUND = fig("hound"), WINGS = fig("wings"), HORNS = fig("horns"), ROLLER = fig("roller"), DRUM = fig("drum"), SIGN = fig("sign"), BLOOM = fig("bloom"), STALK = fig("stalk"), EYES = fig("eyes");
    private static PaintFigure fig(String n) { return new PaintFigure("painter_" + n, KIT); }
    /** pink, yellow, turquoise, green, violet, red: dark and light of each */
    private static final int[] LOW = {0xFFA0105A, 0xFFC07800, 0xFF00707E, 0xFF12703A, 0xFF4A1E96, 0xFF9A1008}, HIGH = {0xFFFF4CA8, 0xFFFFDC30, 0xFF30DCE8, 0xFF64E05C, 0xFFB070FF, 0xFFFF4A30};

    @Override String[] pages() { return PAGES; }

    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        switch (spell) {
            case 1 -> inkDart(m, t, dur, len, p);
            case 3 -> glossSlide(m, t, dur, len, p);
            case 5 -> azureWave(m, t, dur, len, p);
            case 6 -> spark(m, t, dur, len, p);
            default -> { return false; }
        }
        return true;
    }
    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        switch (spell) {
            case 0 -> bucketSplash(m, t, dur, r);
            case 4 -> wetPaint(m, t, dur, r);
            case 7 -> meadow(m, t, dur, r);
            case 8 -> pigmentStorm(m, t, dur, r);
            case 9 -> gallery(m, t, dur, r);
            case 10 -> menagerie(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }
    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        switch (spell) {
            case 1 -> inkBlot(m, t, dur, p);
            case 2 -> screen(m, t, dur, p);
            case 6 -> firework(m, t, dur, p);
            default -> { return false; }
        }
        return true;
    }

    // ------------------------------------------------------------------ shared
    private static void put(MagicMesh m, PaintFigure f, float x, float y, float z, float size, float yaw, float tip, int tone) { f.draw(m, x, y, z, size, yaw, tip, -99, 99, 0.1f, tone); }
    private static float back(float x) { return PaintGrand.back(x); }
    private static void splat(MagicMesh m, float x, float y, float z, float r, float turn, int color) { if (r > 0.05f) m.sign(PAINT_SPLASH, false, x, y, z, 0, 1, 0, r, turn, color); }
    /** A small four-pointed twinkle made of two crossed slivers, so that it is never a flat dot. */
    private static void twinkle(MagicMesh m, float x, float y, float z, float r, float turn, int color) {
        if (r < 0.02f) return;
        float dx = m.eye(2) - z, dz = x - m.eye(0), d = Math.max(1e-3f, len(dx, 0, dz)); dx /= d; dz /= d;
        for (int i = 0; i < 4; i++) { float a = turn + i * PI / 2, c = cos(a) * r, s = sin(a) * r; m.point(x, y, z, r * 0.22f, WHITE); m.point(x + dx * c, y + s, z + dz * c, 0.004f, color); m.ribbon(SOFT, false, 0, 0.5f); }
    }

    // ------------------------------------------------------------------ Colour Splash: a bucket of paint is slammed down and bursts in six fat tongues of colour
    private void bucketSplash(MagicMesh m, float t, float dur, float r) {
        float gone = smooth((t - dur + 7) / 7), k = r / 3.5f, e = ease((t - 1.5f) / 6), tail = smooth((t - 10) / (dur - 12));
        // the bucket: drops in tipped, hits, is thrown back up spinning
        float fall = clamp(t / 1.5f), hop = clamp((t - 1.5f) / (dur - 3)), by = fall < 1 ? mix(4.2f, 0.1f, fall * fall) : 0.1f + 5.0f * k * sin(PI * clamp(hop * 0.8f)), tip = fall < 1 ? 2.6f - fall * 0.5f : 2.1f + hop * 6;
        float bs = 0.135f * k * (1 - gone);
        if (bs > 0.01f) { put(m, BUCKET, 0, by + 1.0f * k, 0, bs, 0.6f + hop * 2, tip, WHITE); put(m, FILL, 0, by + 1.0f * k, 0, bs, 0.6f + hop * 2, tip, HIGH[0]); }
        if (t < 1.5f) { for (int i = 0; i < 6; i++) { float a = i * TAU / 6; m.streak(STREAK, false, cos(a) * 0.3f, by + 1.9f, sin(a) * 0.3f, 0, 2.2f, 0, 0.14f, HIGH[i], alpha(HIGH[i], 0)); } return; }
        // the splash: twelve spikes of paint, long and short by turns, each throwing its drop on ahead
        for (int i = 0; i < 12; i++) {
            float a = i * TAU / 12 + 0.35f, c = cos(a), s = sin(a), long_ = i % 2 == 0 ? 1 : 0.55f, far = r * (long_ > 0.9f ? 0.82f : 0.95f) * (0.85f + 0.3f * rnd(i, 1)), high = (long_ > 0.9f ? 3.6f + 1.0f * rnd(i, 2) : 1.5f + 0.8f * rnd(i, 2)) * k;
            float head = e * (0.9f + 0.1f * clamp((t - 7) / 10)), from = tail * head * 0.9f, drop = 3.0f * k * tail * tail;
            if (head - from < 0.04f) continue;
            int n = 9, col = (i / 2 + (i % 2) * 3) % 6;
            for (int j = 0; j < n; j++) {
                float u = j / (n - 1f), f = mix(from, head, u), d = far * f;
                X[j] = c * d; Z[j] = s * d; Y[j] = Math.max(0.08f, 0.1f + high * f * (2.1f - 1.1f * f) - drop * f);
                W[j] = k * long_ * (0.62f * (float) Math.pow(1 - u, 1.6f) + 0.10f + 0.20f * smooth((u - 0.7f) / 0.2f) * smooth((1.04f - u) / 0.14f) - (j == n - 1 ? 0.07f : 0)) * (1 - 0.8f * gone);
            }
            dye(LOW[col], HIGH[col], WHITE); rope(m, n, 7, 1);
            float go = ease((t - 4) / 9), d = far * (head + 0.34f * go), y = Math.max(0.1f, Y[n - 1] + (0.55f * go - drop * 0.4f) * k);
            glob(m, c * d, y, s * d, c * far, high * (0.3f - 0.9f * go), s * far, 0.23f * k * long_ * smooth(e * 2) * (1 - gone), 0.8f, t, i, 7, 1);
            if (i % 2 == 0) splat(m, c * far * 0.9f, 0.04f + 0.004f * i, s * far * 0.9f, r * 0.42f * ease((t - 5 - rnd(i, 4) * 2) / 4) * (1 - gone), i * 1.9f, HIGH[col]);
        }
        // the ragged ring at the foot, every colour running into the next
        float lip = ease((t - 1.5f) / 5) * (1 - smooth((t - 9) / (dur - 11)));
        if (lip > 0.03f) {
            int cols = m.some(48, 30);
            for (int j = 0; j <= 4; j++) for (int i = 0; i <= cols; i++) {
                int w = i % cols; float a = w * TAU / cols + 0.35f, f = j / 4f, tooth = w % 4 == 0 ? 1 : w % 2 == 0 ? 0.55f : 0.3f, d = r * (0.14f + 0.4f * f * (0.6f + 0.4f * e)), y = 0.04f + 1.5f * k * lip * f * f * (0.35f + tooth * f), x = cos(a) * d, z = sin(a) * d;
                dye(LOW[w * 6 / cols], HIGH[w * 6 / cols], WHITE);
                m.node(x, y, z, 0.4f, 0.4f, wet(m, x, y, z, m.eye(0) - x > 0 ? 0.6f : -0.6f, 0.5f, m.eye(2) - z > 0 ? 0.6f : -0.6f, 1));
            }
            m.net(MOON, false, cols + 1);
        }
        // the jet out of the middle, streaked with all the colours
        float jet = ease((t - 1.5f) / 5) * (1 - smooth((t - 8) / 9));
        if (jet > 0.04f) for (int i = 0; i < 6; i++) {
            float a = i * TAU / 6 + 0.9f, high = (2.2f + 1.3f * rnd(i, 8)) * k * ease((t - 1.5f) / 6);
            int n = 8; for (int j = 0; j < n; j++) { float u = j / (n - 1f), o = (0.25f + 0.55f * u * u) * k; X[j] = cos(a + u * 1.6f) * o; Z[j] = sin(a + u * 1.6f) * o; Y[j] = 0.05f + high * u; W[j] = k * (0.3f - 0.22f * u + (j == n - 1 ? 0.04f : 0)) * jet; }
            dye(LOW[i], HIGH[i], WHITE); rope(m, n, 6, 1); glob(m, X[n - 1], Y[n - 1] + 0.12f, Z[n - 1], 0, 1, 0, 0.19f * k * jet, 0.7f, t, i, 7, 1);
        }
        splat(m, 0, 0.07f, 0, r * 0.6f * e * (1 - gone), 0.4f, HIGH[0]); splat(m, 0, 0.09f, 0, r * 0.34f * e * (1 - gone), 2.4f, HIGH[1]);
        // the white heart of the blast, gone at once
        if (t < 8) { float f = clamp((t - 1.5f) / 6); m.halo(0, 1.1f * k, 0, 0.4f, 2.2f * k * (1 - f), alpha(0xFFFFF4FF, 0.8f * (1 - f))); ripple(m, 0, 0.15f, 0, 0, 1, 0, r * 1.05f, f, 0xFFFFFFFF); }
    }

    // ------------------------------------------------------------------ Ink Darts: a quill dart of black ink, a calligraphy line behind it
    private static final int INK = 0xFF050514, INKHI = 0xFF27339A, INKSHINE = 0xFF9CC4FF;
    private void inkDart(MagicMesh m, float t, float dur, float L, float p) {
        float head = Math.min(L, 3.6f + 1.75f * t), gone = smooth((t - dur + 4) / 4), k = p / 0.6f;
        float side = 1 - smooth(head / Math.max(4, L * 1.1f)), dy = 0.1f * side, dz = 0.4f + 1.3f * side;
        // the flick off the brush: a torn hoop of ink that opens beside the hand
        float f = clamp(t / 6);
        if (f < 1) {
            dye(INK, INKHI, INKSHINE);
            for (int s = 0; s < 3; s++) {
                int n = 9; for (int i = 0; i < n; i++) { float u = i / (n - 1f), a = s * TAU / 3 + u * 1.7f + f * 1.6f, o = (0.6f + 1.4f * ease(f)) * k; X[i] = 1.9f + 0.4f * f; Y[i] = sin(a) * o; Z[i] = cos(a) * o; W[i] = 0.3f * k * sin(PI * clamp(u * 0.85f + 0.1f)) * u * (1 - f); }
                rope(m, n, 6, 1); float a = s * TAU / 3 + 1.9f + f * 1.6f, o = (0.75f + 1.6f * ease(f)) * k; glob(m, 1.9f + 0.4f * f, sin(a) * o, cos(a) * o, 0, cos(a), -sin(a), 0.25f * k * (1 - f), 1.2f, t, s, 7, 1);
            }
        }
        if (t < 7) { float e = clamp(t / 7); m.sign(PAINT_SPLASH, false, 2.7f, 0, 1.1f * k, -1, 0, 0, 1.5f * k * back(t / 2.5f + 0.2f) * (1 - smooth((e - 0.5f) * 2)), 0.7f + e * 0.4f, 0xFF10123A); }
        // the line it writes: thick and thin like a pen's
        float tail = Math.max(0.9f, head - 9 + Math.max(0, t - L / 1.75f) * 2.4f);
        if (head - tail > 0.4f) {
            int n = 22; for (int i = 0; i < n; i++) { float u = i / (n - 1f), x = mix(tail, head - 0.9f * k, u), a = x * 1.35f - t * 0.2f, o = 0.55f * k * (1 - u * u); X[i] = x; Y[i] = dy + sin(a) * o; Z[i] = dz + cos(a) * o; W[i] = k * (0.1f + 0.45f * Math.abs(sin(x * 0.9f + 1))) * smooth(u * 2.5f) * (1 - gone); }
            dye(INK, INKHI, INKSHINE); rope(m, n, 6, 1);
            for (int i = 0, q = m.some(7, 3); i < q; i++) { float u = rnd(i, 3), x = mix(tail, head, u), a = i * 2.4f; glob(m, x, dy + sin(a) * 0.65f * k - 0.3f * (1 - u), dz + cos(a) * 0.65f * k, 1, -0.3f, 0, 0.09f * k * (1 - gone), 0.9f, t, i, 5, 1); }
        }
        PaintFigure.rest(); PaintFigure.bend(0, 0, 0, t * 0.55f);
        float s = 0.11f * k * (1 - gone) * (0.5f + 0.5f * ease(t / 3)); if (s > 0.008f) put(m, DART, head - 24 * s, dy, dz, s, PI / 2, 0, WHITE);
        if (head < L - 0.3f) { m.halo(head, dy, dz, 0.5f, 0.8f * k, alpha(0xFF6E8CFF, 0.45f)); for (int i = 0; i < 4; i++) { float a = i * PI / 2 + t * 0.55f + PI / 4; m.streak(STREAK, false, head - 1.2f * k, dy + sin(a) * 1.15f * k, dz + cos(a) * 1.15f * k, -2.6f * k, sin(a) * 0.15f, cos(a) * 0.15f, 0.13f * k, alpha(0xFF3A50D8, 1 - gone), alpha(0xFF10184A, 0)); } }
    }
    /** Where a dart strikes: a great blot is slapped flat on the air, the dart stands quivering in it, and it runs down. */
    private void inkBlot(MagicMesh m, float t, float dur, float p) {
        float open = back(t / 3.5f), gone = smooth((t - dur + 8) / 8), k = p * (1 - gone);
        if (k < 0.03f) return;
        float r = 1.5f * k * open;
        m.sign(PAINT_SPLASH, false, 0.12f, 0.05f, 0, -1, 0, 0, r * 1.15f, 2.3f, 0xFF3A50D8);
        m.sign(PAINT_SPLASH, false, 0.04f, 0, 0, -1, 0, 0, r, 0.5f, 0xFF0C0C2C);
        for (int a = -1; a <= 1; a += 2) m.sign(PAINT_SPLASH, false, 0, 0, 0, -0.6f, 0, 0.8f * a, r * 0.8f, 2 + a, 0xFF15184E);
        // the thick of it: fat fingers of ink thrown out from the middle, each ending in a bead
        dye(INK, INKHI, INKSHINE);
        for (int i = 0, n = m.some(9, 7); i < n; i++) {
            float a = i * TAU / n + 0.2f, l = k * open * (i % 2 == 0 ? 1.95f : 1.15f) * (0.85f + 0.3f * rnd(i, 4)), lean = (rnd(i, 5) - 0.5f) * 0.7f;
            for (int j = 0; j < 6; j++) { float f = j / 5f; X[j] = -0.08f + lean * f * f; Y[j] = sin(a) * l * f; Z[j] = cos(a) * l * f; W[j] = k * (0.34f * (1 - f) * (1 - f) + 0.075f); }
            rope(m, 6, 5, 1); glob(m, X[5], Y[5], Z[5], 0, sin(a), cos(a), 0.17f * k * open, 0.5f, t, i, 5, 1);
        }
        glob(m, -0.12f, 0, 0, -1, 0, 0, 0.5f * k * open, -0.3f, t * 1.5f, 2, 9, 1);
        float shake = sin(t * 2.6f) * 0.22f * (float) Math.exp(-t * 0.22f), sz = 0.058f * k;
        PaintFigure.rest(); PaintFigure.bend(0, shake, shake * 0.6f, 0.5f); put(m, DART, -0.3f - 20 * sz, 0, 0, sz, PI / 2, 0, WHITE);
        dye(INK, INKHI, INKSHINE);
        float run = ease((t - 2.5f) / 9);
        for (int i = 0; i < 4 && run > 0.05f; i++) {
            float z = (i - 1.5f) * 0.42f * p, len = (0.5f + 0.7f * rnd(i, 3)) * run * p * 1.5f;
            int n = 6; for (int j = 0; j < n; j++) { float f = j / (n - 1f); X[j] = -0.03f; Z[j] = z; Y[j] = Math.max(-0.95f, -0.3f * p - len * f); W[j] = (0.12f - 0.08f * sin(PI * f * 0.8f) + 0.04f * f * f) * k; }
            rope(m, n, 5, 1); glob(m, X[n - 1], Y[n - 1], Z[n - 1], 0, -1, 0, 0.13f * k, 0.3f, t, i, 5, 1);
        }
        for (int i = 0, n = m.some(7, 4); i < n; i++) { float a = i * TAU / n + 0.3f, g = ease(t / 8), q = (0.6f + (1.0f + 0.7f * rnd(i, 1)) * g) * p; glob(m, -0.1f - 0.3f * g * rnd(i, 2), sin(a) * q - 0.8f * g * g, cos(a) * q, 0, sin(a) - g, cos(a), (i % 3 == 0 ? 0.2f : 0.11f) * k, 1.3f, t, i, 5, 1); }
        splat(m, 0, -0.95f, 0, 1.5f * p * ease(t / 8) * (1 - gone), 1.3f, 0xFF12123A);
        float f = clamp(t / 6); if (f < 1) m.halo(0, 0, 0, 0.3f, 1.8f * p * (1 - f), alpha(0xFF7FA0FF, 0.7f));
    }

    // ------------------------------------------------------------------ Canvas Screen: a painted folding screen stands up before him; a golden heart rises from it
    private void screen(MagicMesh m, float t, float dur, float p) {
        float shut = smooth((t - dur + 7) / 7), k = p;
        for (int i = 0; i < 3; i++) {
            float up = back((t - i * 1.2f) / 5) * (1 - shut); if (up < 0.02f) continue;
            float a = (1 - i) * 0.62f, x = cos(a) * 2.0f * k, z = sin(a) * 2.0f * k, yaw = PI / 2 - a, s = 0.048f * k, y = -1.0f, tip = -(1 - up) * PI / 2;
            PaintFigure.rest(); put(m, EASEL, x, y, z, s, yaw, tip, WHITE);
            float paint = clamp((t - 4 - (2 - i) * 2.2f) / 5), edge = mix(4.5f, 27.5f, paint) * s;
            if (paint < 1) LINEN.draw(m, x, y, z, s, yaw, tip, edge, 99, 0.08f, WHITE);
            PaintFigure scene = i == 0 ? SCENE0 : i == 1 ? SCENE1 : SCENE2;
            if (paint > 0) scene.draw(m, x, y, z, s, yaw, tip, -9, edge, 0.08f, WHITE);
            if (paint > 0 && paint < 1) {      // the wet edge of the paint as it climbs
                float sx = -sin(a) * 0.45f * k, sz = cos(a) * 0.45f * k;
                m.point(x - sx, y + edge, z - sz, 0.09f, HIGH[i]); m.point(x, y + edge + 0.04f, z, 0.13f, WHITE); m.point(x + sx, y + edge, z + sz, 0.09f, HIGH[i]); m.ribbon(SOFT, false, 0, 0.5f);
            }
            splat(m, x, -0.96f + 0.003f * i, z, 0.85f * k * up, i * 2.0f, HIGH[i * 2]);
        }
        // the screen holds: a gleam runs over it and the heart of gold comes out
        float g = clamp((t - 12) / 9);
        if (g > 0 && g < 1) { float a = mix(1.0f, -1.0f, g); m.streak(STREAK, true, cos(a) * 1.93f * k, -1.0f, sin(a) * 1.93f * k, cos(a) * 0.1f, 1.7f, sin(a) * 0.1f, 0.2f, alpha(0xFFFFF0B0, 0.2f), alpha(0xFFFFFFFF, 0.9f * sin(PI * g))); }
        float h = back((t - 14) / 7) * (1 - smooth((t - dur + 6) / 6));
        if (h > 0.02f) {
            float y = 0.6f + 0.95f * ease((t - 14) / 18), x = 2.0f * k, beat = 1 + 0.12f * (float) Math.pow(Math.max(0, sin(t * 0.7f)), 3);
            m.halo(x, y, 0, 0.6f, 1.2f * h, alpha(0xFFFFD040, 0.6f)); PaintFigure.rest(); put(m, HEART, x, y, 0, 0.033f * h * beat * k, -PI / 2 + 0.35f * sin(t * 0.18f), 0, WHITE);
            for (int i = 0; i < 6; i++) { float a = i * TAU / 6 + t * 0.12f; twinkle(m, x, y + sin(a) * 0.75f, cos(a) * 0.75f, 0.14f * h, t * 0.1f, 0xFFFFE060); }
        }
    }

    // ------------------------------------------------------------------ Gloss Slide: a marbled, shining track poured along the ground, paint curling off both sides like a wake
    private static int marble(float x, float z, float t) {
        float v = x * 0.55f - t * 0.16f + 1.15f * sin(z * 2.6f + x * 0.9f) + 0.5f * sin(x * 2.3f - z * 4.0f);
        int i = Math.floorMod((int) Math.floor(v), 4); int[] HUES = MARBLE;
        return blend(HUES[i], HUES[(i + 1) & 3], smooth((v - (float) Math.floor(v) - 0.65f) / 0.35f));
    }
    private static final int[] MARBLE = {0xFF2A6CF0, 0xFF30D8E0, 0xFFF4F8FF, 0xFFF046A8};
    private void glossSlide(MagicMesh m, float t, float dur, float L, float p) {
        float head = L * ease(t / 3.5f), tail = L * smooth((t - 6) / (dur - 6)) * 0.9f, gone = smooth((t - dur + 4) / 4), k = p;
        if (head - tail > 0.3f) {
            int n = m.some(26, 10), across = 11;
            for (int i = 0; i <= n; i++) {
                float u = i / (float) n, x = mix(tail, head, u), end = smooth((x - tail) / 1.4f + 0.2f) * smooth((head - x) / 0.9f + 0.45f), w = 1.55f * k * (0.35f + 0.65f * end) * (1 - 0.5f * gone), bend = 0.5f * sin(x * 0.55f) * sin(PI * clamp(x / L)), rim = k * (1.15f + 0.5f * sin(x * 1.1f - t * 0.9f)) * end * (1 - gone);
                for (int j = 0; j < across; j++) { float v = j * 2f / (across - 1) - 1, q = v * v; m.node(x, -0.94f + rim * q * q, bend + v * w, 0.4f, 0.4f, blend(marble(x, v, t), j == 0 || j == across - 1 ? WHITE : 0xFF0C1E60, j == 0 || j == across - 1 ? 0.85f : 0.35f * q)); }
            }
            m.net(MOON, false, across);
            // the two rims, thick and shining, that run over into a curl at the front
            for (int s = -1; s <= 1; s += 2) {
                int q = 18; for (int i = 0; i < q; i++) { float u = i / (q - 1f), x = mix(tail, head, u), end = smooth((x - tail) / 1.4f + 0.2f) * smooth((head - x) / 0.9f + 0.45f), w = 1.55f * k * (0.35f + 0.65f * end) * (1 - 0.5f * gone), bend = 0.5f * sin(x * 0.55f) * sin(PI * clamp(x / L)), rim = k * (1.15f + 0.5f * sin(x * 1.1f - t * 0.9f)) * end * (1 - gone); X[i] = x; Y[i] = -0.92f + rim; Z[i] = bend + s * w; W[i] = (0.06f + 0.12f * sin(PI * clamp(u * 0.9f + 0.05f))) * k * (1 - gone); }
                dye(s < 0 ? 0xFF00808E : 0xFFB0146A, s < 0 ? 0xFF60F0F8 : 0xFFFF6CB8, WHITE); rope(m, q, 6, 1);
            }
            // the gloss: hard white gleams that race along it
            for (int i = 0, q = m.some(5, 3); i < q; i++) { float f = frac(t * 0.11f + i / (float) q), x = mix(tail, head, f), z = (rnd(i, 2) - 0.5f) * 1.5f * k; m.streak(STREAK, true, x - 1.3f, -0.82f, z, 1.9f, 0, 0, 0.11f, alpha(WHITE, 0), alpha(WHITE, 0.95f * (1 - gone))); }
            for (int i = 0; i < 3; i++) { float z = (i - 1) * 0.9f * k; m.streak(STREAK, false, mix(tail, head, 0.15f), i == 1 ? 0.6f : 0.15f, z, (head - tail) * 0.75f, 0, 0, 0.06f, alpha(0xFF9CE8FF, 0), alpha(WHITE, 0.9f * (1 - gone))); }
        }
        // the push off, and the spray where he stops
        for (int end = 0; end < 2; end++) {
            float e = clamp((t - end * 2.5f) / (dur - 3)); if (e <= 0 || e >= 1) continue;
            float x = end == 0 ? 0.6f : L - 0.4f;
            for (int i = 0, q = m.some(9, 5); i < q; i++) { float a = i * PI * 2 / q + 0.4f, side = sin(a), o = (0.5f + 2.2f * ease(e)) * k * (0.6f + 0.6f * rnd(i, end + 4)), y = -0.8f + (3.0f * e - 3.3f * e * e) * (0.5f + rnd(i, 7)) * k; int c = MARBLE[i & 3]; dye(blend(c, 0xFF000030, 0.35f), c, WHITE); glob(m, x + cos(a) * o * 0.5f, Math.max(-0.9f, y), side * o, cos(a), 2 - 4.5f * e, side, 0.2f * k * (1 - e), 0.9f, t, i, 6, 1); }
            ripple(m, x, -0.85f, 0, 0, 1, 0, 2.2f * k, e * 1.4f, 0xFFBFF4FF);
        }
    }

    // ------------------------------------------------------------------ Wet Paint: a roller lays fresh stripes, they stay sticky and pull at what stands in them
    private void wetPaint(MagicMesh m, float t, float dur, float r) {
        float gone = smooth((t - dur + 10) / 10), k = r / 4;
        for (int lane = 0; lane < 4; lane++) {
            float z = (lane - 1.5f) * r * 0.46f, half = (float) Math.sqrt(Math.max(0.2f, r * r - z * z * 0.9f)), way = lane % 2 == 0 ? 1 : -1, go = clamp((t - lane * 4f) / 11), x1 = mix(-half, half, ease(go));
            if (go <= 0) continue;
            int n = m.some(14, 7), across = 6;
            for (int i = 0; i <= n; i++) {
                float u = i / (float) n, x = mix(-half, x1, u);
                for (int j = 0; j < across; j++) {
                    float v = j / (across - 1f), edge = j == 0 || j == across - 1 ? 1 : 0, wob = 0.07f * sin(x * 3.1f + lane * 2 + j) * edge, zz = z + (v - 0.5f) * r * 0.5f * (1 - 0.3f * gone) + wob;
                    float gleam = smooth(1 - Math.abs(frac(x * way * 0.18f - t * 0.035f + lane * 0.3f + v * 0.25f) - 0.5f) * 9);
                    int c = blend(LOW[lane], HIGH[lane], 0.55f + 0.45f * ((j + lane) % 2) + (i == 0 || i == n ? -0.3f : 0));
                    m.node(x * way, 0.05f + 0.006f * lane + edge * 0.05f, zz, 0.4f, 0.4f, alpha(blend(c, WHITE, 0.75f * gleam), 1 - gone));
                }
            }
            m.net(MOON, false, across);
            splat(m, -half * way, 0.04f, z, 0.75f * k * (1 - gone), lane, HIGH[lane]);
            // the roller that lays it
            if (go < 1) {
                float x = x1 * way, s = 0.095f * k, yaw = way > 0 ? PI / 2 : -PI / 2;
                PaintFigure.rest(); put(m, ROLLER, x, 5 * s + 0.1f, z, s, yaw, 0, WHITE); PaintFigure.bend(1, x1 * 3.2f, 0, 0); put(m, DRUM, x, 5 * s + 0.1f, z, s, yaw, 0, HIGH[lane]);
                for (int i = 0; i < 6; i++) { float a = i * 1.1f + t; glob(m, x + way * 0.3f, 0.5f + 0.5f * Math.abs(sin(a)), z + (i - 2.5f) * 0.3f * k, way, 0.7f, 0, 0.11f * k, 0.8f, t, i, 5, 1); }
            }
        }
        // sticky strings drawn up out of it, thinning until they snap, over and over
        for (int i = 0, q = m.some(11, 5); i < q; i++) {
            float born = 14 + (i * 7) % 13, f = frac((t - born) / 17); if (t < born || gone > 0.9f) continue;
            int lane = i % 4; float z = (lane - 1.5f) * r * 0.46f + (rnd(i, 3) - 0.5f) * 0.5f, a = i * 2.4f, x = cos(a) * r * (0.25f + 0.6f * rnd(i, 4)), rise = (2.1f + 1.5f * rnd(i, 5)) * k * ease(f * 1.3f) * (1 - smooth((f - 0.8f) * 5)), lean = 0.3f * sin(a + t * 0.1f);
            int n = 8; for (int j = 0; j < n; j++) { float u = j / (n - 1f), pinch = 1 - 0.82f * sin(PI * u) * smooth(f * 1.4f); X[j] = x + lean * u * u; Z[j] = z + lean * 0.6f * u; Y[j] = 0.05f + rise * u; float v = (1 - u) * (1 - u); W[j] = k * (0.42f * v * v + 0.07f + 0.13f * u * u * u * u) * (0.5f + 0.5f * pinch) * (1 - gone); }
            dye(LOW[lane], HIGH[lane], WHITE); rope(m, n, 6, 1);
        }
        for (int i = 0, q = m.some(10, 4); i < q; i++) { float f = frac(t / 13 + rnd(i, 7)), a = i * 2.4f + 1, o = r * 0.8f * (float) Math.sqrt(rnd(i, 8)); if (t < 12) break; dye(LOW[i % 4], HIGH[i % 4], WHITE); glob(m, cos(a) * o, 0.06f, sin(a) * o, 0, 1, 0, 0.2f * k * sin(PI * f) * (1 - gone), 0, t, i, 7, 1); }
        float up = back((t - 5) / 6) * (1 - gone);
        if (up > 0.02f) { float x = r * 0.55f, z = -r * 0.88f; PaintFigure.rest(); put(m, SIGN, x, -1.3f * (1 - up), z, 0.062f * k, (float) Math.atan2(m.eye(0) - x, m.eye(2) - z), 0.04f * sin(t * 0.3f), WHITE); }
    }

    // ------------------------------------------------------------------ Vague d'Azur: a great painted wave with claws of foam, as in an old woodblock print
    /** The wave seen from the side: how far forward of its foot and how high, from the back to the tip of the lip. */
    private static final float[] CURL = {-2.7f, 0.02f, -2.0f, 0.45f, -1.5f, 1.2f, -0.95f, 2.3f, -0.45f, 3.2f, 0.25f, 3.85f, 1.15f, 3.95f, 1.95f, 3.45f, 2.3f, 2.6f, 1.85f, 1.9f};
    /** The inside of the curl, point for point under {@link #CURL}: what is between them is the wave's flank. */
    private static final float[] INNER = {-2.7f, 0, -2.0f, 0, -1.5f, 0, -0.95f, 0, -0.3f, 0, 0.55f, 0, 0.15f, 2.1f, 0.85f, 2.95f, 1.6f, 2.7f, 1.85f, 1.9f};
    private static final int DEEP = 0xFF0A1E6E, PRUSSIAN = 0xFF1240B4, AZURE = 0xFF2E86F0, SKY = 0xFF86D0FF, FOAM = 0xFFF6FBFF;
    private static float qx, qy;
    private static void curl(float[] line, float s, float grow, float crash) {
        float f = clamp(s) * (line.length / 2 - 1); int i = Math.min((int) f, line.length / 2 - 2); f -= i;
        qx = mix(line[i * 2], line[i * 2 + 2], f); qy = mix(line[i * 2 + 1], line[i * 2 + 3], f) * grow;
        float over = smooth((s - 0.4f) * 1.7f); qx += over * crash * 1.6f; qy *= 1 - crash * (0.45f + 0.4f * over);
    }
    /** A claw of foam: a tapering finger that curls forward, aside and down, from x y z, starting at this angle. */
    private static void claw(MagicMesh m, float x, float y, float z, float a0, float aside, float size, float left) {
        if (size < 0.03f || left < 0.04f) return;
        for (int q = 0; q < 7; q++) { float f = q / 6f, a = a0 + 2.9f * f * f, step = size * 0.21f; m.point(x, y, z, 0.26f * size * (1 - f) + 0.008f, alpha(q == 0 ? SKY : FOAM, left)); x += cos(a) * step * (1 - 0.6f * Math.abs(aside)); z += cos(a) * step * aside * 1.3f; y -= sin(a) * step - 0.04f * size; }
        m.ribbon(MOON, false, 0, 0.5f);
        stone(m, x, y - 0.1f * size, z, 0.1f * size * left, aside * 7, 2, SKY, FOAM);
    }
    private void azureWave(MagicMesh m, float t, float dur, float L, float p) {
        float arrive = 0.56f * dur, go = clamp(t / arrive), foot = mix(2.0f, L - 0.6f, go * (0.55f + 0.45f * go)), grow = back(0.35f + t / 6) * (0.75f + 0.25f * go), crash = ease((t - arrive) / (dur - arrive) * 1.5f), gone = smooth((t - dur + 4) / 4), k = p * 0.75f, ground = -1.5f, wide = 2.35f * k * (1 + 0.15f * crash);
        int cols = m.some(15, 8), rows = m.some(12, 8);
        if (gone < 0.99f) {
            for (int c = 0; c <= cols; c++) {
                float u = c * 2f / cols - 1, z = u * wide, body = 1 - 0.34f * u * u * u * u - 0.1f * u * u, lag = -0.9f * u * u;
                for (int r = 0; r <= rows; r++) {
                    float s = r / (float) rows; curl(CURL, s, grow * body * (0.93f + 0.07f * sin(u * 7 + t * 0.6f)) * k, crash);
                    // flat bands of print colour that run up the back of the wave
                    float band = u * 3.6f + 0.7f * sin(s * 5 + u * 2); float b = band - (float) Math.floor(band);
                    int col = b < 0.16f ? DEEP : b < 0.52f ? PRUSSIAN : b < 0.84f ? AZURE : SKY;
                    if (s > 0.84f - 0.09f * Math.abs(sin(u * 13))) col = FOAM; else if (s < 0.1f) col = AZURE;
                    m.node(foot + (qx + lag) * k, ground + qy + 0.03f, z, 0.4f, 0.4f, alpha(col, 1 - gone));
                }
            }
            m.net(MOON, false, rows + 1);
            // its two flanks, so that from the side it is a whole wave with a hollow under the lip
            for (int side = -1; side <= 1; side += 2) {
                float body = 1 - 0.34f - 0.1f, g = grow * body * (0.93f + 0.07f * sin(side * 7 + t * 0.6f)) * k;
                for (int r = 0; r <= rows; r++) {
                    float s = r / (float) rows; curl(CURL, s, g, crash); float ox = foot + (qx - 0.9f) * k, oy = ground + qy + 0.03f; curl(INNER, s, g, crash); float ix = foot + (qx - 0.9f) * k, iy = ground + qy + 0.03f;
                    m.node(ox, oy, side * wide, 0.4f, 0.4f, alpha(s > 0.78f ? FOAM : AZURE, 1 - gone)); m.node(mix(ox, ix, 0.4f), mix(oy, iy, 0.4f), side * wide, 0.4f, 0.4f, alpha(r % 3 == 0 ? SKY : PRUSSIAN, 1 - gone)); m.node(ix, iy, side * wide, 0.4f, 0.4f, alpha(DEEP, 1 - gone));
                }
                m.net(MOON, false, 3);
            }
            // white lines of the print that follow the water up its back and over
            for (int i = 0; i < 6; i++) {
                float u = -0.82f + i * 0.33f, body = 1 - 0.34f * u * u * u * u - 0.1f * u * u, lag = -0.9f * u * u, g = grow * body * (0.93f + 0.07f * sin(u * 7 + t * 0.6f)) * k, top = 0.55f + 0.25f * rnd(i, 6), start = 0.12f + 0.2f * rnd(i, 7);
                for (int j = 0; j < 9; j++) { float f = j / 8f, s = mix(start, top, f); curl(CURL, s, g, crash); m.point(foot + (qx + lag) * k - 0.07f, ground + qy + 0.1f, u * wide + 0.3f * sin(f * 3.4f + i) * (u < 0 ? -1 : 1), (0.02f + 0.11f * f * f) * k, alpha(blend(SKY, FOAM, f), 1 - gone)); }
                m.ribbon(MOON, false, 0, 0.5f);
                curl(CURL, top, g, crash); claw(m, foot + (qx + lag) * k - 0.1f, ground + qy + 0.1f, u * wide + 0.3f * sin(3.4f + i) * (u < 0 ? -1 : 1), -1.2f, u < 0 ? -0.85f : 0.85f, 0.75f * k, 1 - gone);
            }
            // the claws of foam: hanging from the lip, standing on the crest, and curling off both ends
            for (int i = 0, n = m.some(9, 5); i < n; i++) {
                float u = (i + 0.5f) * 2f / n - 1, body = 1 - 0.34f * u * u * u * u - 0.1f * u * u, lag = -0.9f * u * u, g = grow * body * (0.93f + 0.07f * sin(u * 7 + t * 0.6f)) * k;
                curl(CURL, 1, g, crash); float ex = foot + (qx + lag) * k, ey = ground + qy + 0.03f;
                for (int j = 0; j < 3; j++) claw(m, ex - 0.2f * j * k, ey + 0.3f * j * k, u * wide + (j - 1) * 0.22f, -0.4f - 0.55f * j + 0.25f * sin(t * 0.5f + i + j), (j - 1) * 0.3f, (1.05f - 0.22f * j) * k, 1 - gone);
                curl(CURL, 0.6f + 0.08f * (i % 2), g, crash);
                claw(m, foot + (qx + lag) * k, ground + qy, u * wide, -1.25f + 0.25f * sin(t * 0.6f + i * 2), (i % 2 == 0 ? 1 : -1) * 0.75f, (1.0f + 0.5f * (i % 2)) * k, 1 - gone);
                // white dots of spray flung ahead, as the prints draw them
                for (int d = 0, q = m.some(3, 1); d < q; d++) { float f = frac(t * 0.13f + rnd(i, d)); stone(m, ex + (0.2f + 1.5f * f) * k, ey + (0.9f * f - 1.2f * f * f + 0.25f * rnd(d, i)) * k, u * wide + 0.5f * sin(i * 2 + d), 0.1f * k * (1 - f) * (1 - gone), t * 0.4f + d, i, 0xFFA8D8FF, FOAM); }
            }
            for (int side = -1; side <= 1; side += 2) for (int j = 0; j < 4; j++) { float s = 0.35f + 0.17f * j; curl(CURL, s, grow * 0.56f * k, crash); claw(m, foot + (qx - 0.9f) * k, ground + qy, side * (wide + 0.04f), -1.1f + 0.3f * j, side * 0.35f, (0.7f + 0.15f * j) * k, 1 - gone); }
            // the second wave under it, a little behind
            for (int c = 0; c <= cols; c++) {
                float u = c * 2f / cols - 1, z = u * wide * 1.06f;
                for (int r = 0; r <= 5; r++) { float s = r / 5f * 0.92f; curl(CURL, s, grow * k * (0.3f + 0.08f * sin(u * 9 - t * 0.8f)), crash); m.node(foot + 1.25f * k + (qx - 0.5f * u * u) * k * 0.55f, ground + qy + 0.04f, z, 0.4f, 0.4f, alpha(r >= 4 ? FOAM : (c % 2 == 0 ? AZURE : PRUSSIAN), 1 - gone)); }
            }
            m.net(MOON, false, 6);
        }
        // what it has painted on the ground behind it
        int n = m.some(16, 8);
        for (int lane = -2; lane <= 2; lane++) {
            float from = 1.6f + (L - 1.6f) * smooth((t - arrive) / (dur - arrive)) * 0.8f, to = foot - 2.6f * k; if (to - from < 0.4f) continue;
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), x = mix(from, to, f); m.point(x, ground + 0.06f + 0.004f * lane, lane * 0.85f * k + 0.3f * sin(x * 1.4f - t * 0.4f + lane), 0.34f * k * sin(PI * clamp(f * 0.9f + 0.07f)), alpha((lane & 1) == 0 ? AZURE : PRUSSIAN, 1 - gone)); }
            m.blade(MOON, false, 0, 0.5f, 0, 0, 1);
        }
        if (t > arrive) {
            float e = clamp((t - arrive) / (dur - arrive));
            for (int i = 0, q = m.some(20, 9); i < q; i++) { float a = i * 2.4f, o = (0.6f + 2.8f * rnd(i, 3)) * ease(e) * k, y = ground + 0.3f + (4.2f * e - 4.0f * e * e) * (0.3f + rnd(i, 4)) * k; dye(i % 3 == 0 ? 0xFFB8DCF8 : DEEP, i % 3 == 0 ? FOAM : AZURE, WHITE); glob(m, L - 0.3f + cos(a) * o * 0.8f, y, sin(a) * o, cos(a), 2 - 4 * e, sin(a), 0.19f * k * (1 - e), 0.7f, t, i, 5, 1); }
            m.wave(L - 0.3f, ground + 0.12f, 0, 0, 1, 0, 3.4f * k, e, FOAM);
        }
    }

    // ------------------------------------------------------------------ Etincelle Rouge: a red spark with a burning painted line behind it
    private static final int RED = 0xFFE81810, DARKRED = 0xFF780404, FLARE = 0xFFFFC030;
    /** A spark: spikes of red paint round a white-hot seed, spinning. */
    private void star(MagicMesh m, float x, float y, float z, float r, float t) {
        if (r < 0.03f) return;
        for (int i = 0; i < 8; i++) {
            float a = i * TAU / 8 + t * 0.42f, l = r * (i % 2 == 0 ? 1.7f : 0.95f) * (1 + 0.16f * sin(t * 1.9f + i * 2)), c = cos(a), d = sin(a);
            m.point(x - 0.12f, y, z, r * 0.3f, 0xFFFFE8A0); m.point(x, y + d * l * 0.45f, z + c * l * 0.45f, r * 0.17f, i % 2 == 0 ? RED : FLARE); m.point(x, y + d * l, z + c * l, 0.006f, i % 2 == 0 ? DARKRED : RED);
            m.ribbon(MOON, false, 0, 0.5f);
        }
        thorn(m, x, y, z, r * 1.2f, 0, 0, r * 0.26f, RED, FLARE);
        m.halo(x, y, z, 0.4f, r * 1.9f, alpha(0xFFFF5A20, 0.65f)); m.light(x - 0.2f, y, z, r * 0.36f, 0xFFFFE080, 1);
    }
    private void spark(MagicMesh m, float t, float dur, float L, float p) {
        float head = Math.min(L, 1.0f + 1.6f * t), k = p, arrived = Math.max(0, t - (L - 1) / 1.6f), gone = smooth((t - dur + 5) / 5);
        float burnt = Math.max(0.9f, head - 11 + arrived * 0.7f), side = 1 - smooth(head / Math.max(4, L * 1.1f));
        // the painted line, zigzag, and the little fire that eats it from behind
        if (head - burnt > 0.3f && gone < 1) {
            int n = 20;
            for (int i = 0; i < n; i++) { float x = mix(burnt, head, i / (n - 1f)), q = x * 0.8f, zig = Math.abs(frac(q) * 2 - 1) * 2 - 1, zag = Math.abs(frac(q + 0.25f) * 2 - 1) * 2 - 1, o = 0.95f * k * smooth((x - 0.9f) / 2) * smooth((head - x) / 1.2f + 0.1f), aside = 0.3f + 2.0f * (1 - smooth(x / Math.max(4, L * 1.1f))); X[i] = x; Y[i] = zig * o; Z[i] = zag * o * 0.6f + aside; W[i] = 0.25f * k * (0.6f + 0.4f * i / (n - 1f)) * (1 - gone); }
            dye(DARKRED, RED, 0xFFFFB090); rope(m, n, 6, 1);
            m.halo(X[0], Y[0], Z[0], 0.2f, 0.7f * k, alpha(0xFFFFA020, 0.8f)); twinkle(m, X[0], Y[0], Z[0], 0.75f * k * (1 - gone), t * 0.9f, FLARE);
            for (int i = 0, q = m.some(14, 6); i < q; i++) { float f = frac(t * 0.14f + rnd(i, 1)), at = mix(burnt, head, rnd(i, 2)), a = i * 2.4f, o = (0.4f + 1.5f * f) * k; twinkle(m, at, sin(a) * o - 0.6f * f * f, cos(a) * o + 1.2f * (1 - smooth(at / Math.max(4, L * 0.9f))), 0.3f * k * (1 - f) * (1 - gone), a + t * 0.3f, i % 3 == 0 ? FLARE : RED); }
        }
        if (head < L - 0.2f) {                                                                      // the spark itself: a star with a comet's body of flame
            float z = 0.3f + 2.0f * side, from = Math.max(0.9f, head - 3.6f);
            if (head - from > 0.5f) { int n = 9; for (int i = 0; i < n; i++) { float u = i / (n - 1f); X[i] = mix(from, head, u); Y[i] = 0.18f * sin(u * 7 - t * 1.6f) * (1 - u); Z[i] = z + 0.18f * cos(u * 7 - t * 1.6f) * (1 - u); W[i] = k * (0.04f + 0.66f * u * u); } dye(DARKRED, RED, FLARE); rope(m, n, 7, 1); }
            star(m, head, 0, z, 1.5f * k * smooth(t / 2 + 0.3f), t);
        }
        // it crackles as it goes: little stars that pop round its path and stay behind a moment
        for (int i = 0, q = (int) ((L - 3) / 3.2f); i < q; i++) { float x = 3.6f + 3.2f * i, age = (t - (x - 1) / 1.6f) / 8, a = i * 2.4f + 0.5f; if (age > 0 && age < 1) star(m, x, sin(a) * 1.35f * k, cos(a) * 1.35f * k + 0.5f, 0.7f * k * sin(PI * clamp(age * 0.8f + 0.1f)) * (1 - gone), t + i); }
        // the strike that lights it: red dashes leap off the brush in a wide star
        float f = clamp(t / 5);
        if (f < 1) for (int i = 0; i < 10; i++) { float a = i * TAU / 10 + 0.3f, o = (0.5f + 1.4f * ease(f)) * k, l = 1.2f * k * (1 - f); m.streak(STREAK, false, 1.9f, sin(a) * o, cos(a) * o + 0.8f, 0.2f, sin(a) * l, cos(a) * l, 0.2f * k * (1 - f), RED, FLARE); }
    }
    /** Where it lands: a painted firework, red rays that droop with a star at each end, and the ground takes fire. */
    private void firework(MagicMesh m, float t, float dur, float p) {
        float open = ease(t / 6), gone = smooth((t - dur + 9) / 9), r = 3.0f * p, droop = smooth((t - 1) / (dur - 3));
        float f = clamp(t / 5); if (f < 1) { m.halo(0, 0.2f, 0, 0.3f, r * 1.1f * (1 - f * 0.6f), alpha(0xFFFF8030, 0.85f * (1 - f))); star(m, 0, 0.2f, 0, 1.1f * p * (1 - f), t * 3); }
        for (int i = 0, n = m.some(24, 12); i < n; i++) {
            float x = way(i, n, 0), y = way(i, n, 1), z = way(i, n, 2), l = r * (i % 2 == 0 ? 1.25f : 0.95f), tail = smooth((t - 4) / (dur - 7)) * 0.92f;
            if (y < -0.55f) y = -y * 0.5f;
            float ex = 0, ey = 0, ez = 0;
            for (int o = 0; o < 2; o++) {
                for (int j = 0; j < 8; j++) {
                    float u = mix(tail, 1, j / 7f), d = l * open * u, sag = 1.7f * p * droop * u * u * u;
                    ex = x * d; ey = 0.2f + y * d - sag; ez = z * d;
                    m.point(ex, ey, ez, p * (0.015f + 0.13f * j / 7f * (j == 7 ? 0.5f : 1)) * (o == 0 ? 1 : 0.34f) * (1 - gone), o == 0 ? blend(DARKRED, i % 3 == 0 ? 0xFFFF8818 : RED, j / 7f) : blend(RED, 0xFFFFF0B0, j / 7f));
                }
                m.ribbon(MOON, false, 0, 0.5f);
            }
            float flick = 0.7f + 0.3f * sin(t * 2.4f + i * 1.7f);
            twinkle(m, ex, ey, ez, 0.36f * p * flick * (1 - gone), i + t * 0.25f, i % 3 == 0 ? RED : FLARE);
        }
        for (int i = 0, n = m.some(14, 6); i < n; i++) { float born = 5 + rnd(i, 4) * (dur - 12), age = (t - born) / 4; if (age <= 0 || age >= 1) continue; float x = way(i, n, 0), y = way(i, n, 1), z = way(i, n, 2), d = r * (0.8f + 0.7f * rnd(i, 5)); twinkle(m, x * d, 0.2f + Math.abs(y) * d - 0.5f * p, z * d, 0.45f * p * sin(PI * age), i, FLARE); }
        float fire = smooth(t / 4) * (1 - gone);
        for (int i = 0, n = m.some(14, 7); i < n; i++) { float a = i * 2.4f, o = r * (0.3f + 0.75f * rnd(i, 6)); tongue(m, cos(a) * o, sin(a) * o, (0.8f + 0.7f * rnd(i, 7)) * p * fire, 0.28f * p, t, i, 0xFFC01808, FLARE); }
        splat(m, 0, -0.96f, 0, r * 0.9f * open * (1 - gone), 0.7f, DARKRED); splat(m, 0, -0.93f, 0, r * 0.5f * open * (1 - gone), 2.6f, RED);
        ripple(m, 0, -0.7f, 0, 0, 1, 0, r * 1.3f, t / 9, FLARE);
    }

    // ------------------------------------------------------------------ Verdure Embrace: a painted meadow spreads out and great leaves close over it like hands
    private static final int[] GRASS = {0xFF3E8A30, 0xFF55A83A, 0xFF6CC048, 0xFF4A9A52}, BLOOMS = {0xFFFF6AB0, 0xFFFFD830, 0xFFF4F8FF, 0xFFFF5030, 0xFF8CA8FF};
    private void meadow(MagicMesh m, float t, float dur, float r) {
        float gone = smooth((t - dur + 7) / 7), spread = ease(t / 9), k = r / 7;
        // the ground, painted in blocks as grass is
        float cell = r / 6.5f;
        for (int i = -7; i < 7; i++) for (int j = -7; j < 7; j++) {
            float x = (i + 0.5f) * cell, z = (j + 0.5f) * cell, d = (float) Math.sqrt(x * x + z * z) / r; if (d > 1.0f) continue;
            float on = smooth((spread - d) * 6 + 0.5f) * (1 - gone); if (on <= 0.02f) continue;
            float h = cell * 0.5f * on; int c = alpha(GRASS[(int) (rnd(i * 31 + j, 3) * 4)], on);
            for (int q = 0; q < 4; q++) m.node(x + (q % 2 == 0 ? -h : h), 0.04f, z + (q < 2 ? -h : h), 0.4f, 0.4f, c);
            m.net(MOON, false, 2);
        }
        for (int i = 0, n = m.some(44, 20); i < n; i++) { float a = i * 2.4f, d = (float) Math.sqrt((i + 0.5f) / n), up = back((t - d * 8) / 5) * (1 - gone); if (up > 0.02f) for (int b = -1; b <= 1; b++) thorn(m, cos(a) * d * r + b * 0.09f, 0.02f, sin(a) * d * r, b * 0.2f * up, (0.55f - 0.15f * b * b) * up * (0.7f + 0.6f * rnd(i, 4)), b * 0.08f, 0.07f, 0xFF286A24, 0xFF96E060); }
        for (int i = 0, n = m.some(12, 6); i < n; i++) { float a = i * 2.4f + 1, d = 0.26f + 0.66f * rnd(i, 5), up = back((t - 3 - d * 8) / 5) * (1 - gone); if (up < 0.02f) continue; float x = cos(a) * d * r, z = sin(a) * d * r, s = 0.07f * k * up, lean = 0.08f * sin(t * 0.25f + i); PaintFigure.rest(); put(m, STALK, x, 0, z, s, a, lean, WHITE); put(m, BLOOM, x, 0, z, s, a + 0.5f, lean, BLOOMS[i % 5]); }
        // the embrace: six great leaves rise at the rim and bend in over everyone
        for (int i = 0; i < 6; i++) {
            float a = i * TAU / 6 + 0.52f, up = ease((t - 2 - i * 0.6f) / 10), close = smooth((t - 9) / 13), c = cos(a), s = sin(a);
            if (up < 0.03f) continue;
            float root = r * 0.86f, high = 4.3f * k * (i % 2 == 0 ? 1 : 0.78f) * (1 - 0.8f * gone), x = root, y = 0.05f, ang = 1.85f - 0.3f * close;      // ang: 0 = outward and level, PI/2 = straight up, beyond = inward
            int n = 10; float step = high * 1.25f * up / (n - 1);
            for (int j = 0; j < n; j++) {
                float f = j / (n - 1f), w = k * 1.45f * (float) Math.pow(sin(PI * clamp(f * 0.9f + 0.06f)), 0.8f) * (1 - f * 0.35f) * up * (1 - gone);
                float px = c * x, pz = s * x, sx = -s, sz = c, cup = 0.34f * w;
                for (int q = -2; q <= 2; q++) {
                    float u = q / 2f, o = u * w * (q == -2 || q == 2 ? 1 + 0.1f * (j % 2) : 1), in = cup * u * u;
                    int col = q == 0 ? 0xFFD8F47C : blend(q < 0 ? 0xFF1E6A2A : 0xFF2C8434, q < 0 ? 0xFF4CB43C : 0xFF72D248, f + 0.25f * ((j + (q == -1 || q == 1 ? 0 : 1)) % 2));
                    m.node(px + sx * o - c * in, y, pz + sz * o - s * in, 0.4f, 0.4f, col);
                }
                ang += (0.075f + 0.14f * close) * (0.3f + f); x += cos(ang) * step; y += sin(ang) * step;
            }
            m.net(MOON, false, 5);
            twinkle(m, c * x, y, s * x, 0.3f * k * up * (1 - gone), t * 0.1f + i, 0xFFE8FF90);
        }
        // health rises out of it
        for (int i = 0, n = m.some(14, 7); i < n; i++) {
            float born = 4 + (i * 5) % 11, f = (t - born) / 15; if (f <= 0 || f >= 1) continue;
            float a = i * 2.4f, d = r * (i < 3 ? 0.14f : 0.2f + 0.65f * rnd(i, 8)), x = cos(a) * d, z = sin(a) * d, y = 0.2f + 2.6f * ease(f), s = 0.21f * k * smooth(f * 5) * smooth((1 - f) * 3);
            float sx = m.eye(2) - z, sz = x - m.eye(0), l = Math.max(1e-3f, len(sx, 0, sz)); sx /= l; sz /= l;
            box(m, x, y, z, sx * s, 0, sz * s, 0, s * 0.34f, 0, -sz * s * 0.3f, 0, sx * s * 0.3f, 0xFF18A048, 0xFFC8FFB0, 1); box(m, x, y, z, sx * s * 0.34f, 0, sz * s * 0.34f, 0, s, 0, -sz * s * 0.3f, 0, sx * s * 0.3f, 0xFF18A048, 0xFFC8FFB0, 1);
        }
        if (t < 12) { m.wave(0, 0.2f, 0, 0, 1, 0, r, t / 12, 0xFFD8FF9A); m.halo(0, 0.5f, 0, 1, 2.6f * k * (1 - t / 12), alpha(0xFFE8FFB0, 0.55f)); }
    }

    // ------------------------------------------------------------------ Pigment Storm: a whirl of dry powder colour, and powder bombs that go off at every beat of the harm
    private static final int[] PDARK = {0xFFB8146A, 0xFFD08000, 0xFF0880A8, 0xFF2A8A28, 0xFF5A24B0, 0xFFC02008}, PLIGHT = {0xFFFF78C0, 0xFFFFE850, 0xFF60E8FF, 0xFF9CF060, 0xFFC090FF, 0xFFFF7840};
    private void pigmentStorm(MagicMesh m, float t, float dur, float r) {
        float left = 1 - smooth((t - dur + 12) / 12), in = ease(t / 10), k = r / 6;
        FlowSoft.floor = 0;
        // long arms of wet paint that wind up and round in a whirlwind, thick and solid, each with a bead flung off its tip
        for (int a = 0; a < 12; a++) {
            int n = 14, c = a % 6;
            float high = (a % 3 == 0 ? 6.4f : a % 3 == 1 ? 4.4f : 2.4f) * k, wide = 0.26f + 0.09f * (a % 3);
            for (int i = 0; i < n; i++) { float f = i / (n - 1f), g = a * TAU / 12 * 5 + f * 2.7f + t * (0.2f + 0.03f * (a % 3)), o = r * (wide + (0.92f - wide) * f * (0.7f + 0.3f * rnd(a, 3)) + 0.05f * sin(f * 9 + a)) * in; X[i] = cos(g) * o; Z[i] = sin(g) * o; Y[i] = 0.2f + 0.35f * (a % 4) * k + high * f * (0.35f + 0.65f * f) * in + 0.25f * sin(t * 0.2f + a + f * 5); W[i] = k * (0.04f + 0.5f * sin(PI * clamp(f * 0.95f + 0.02f)) * f) * left * (a < 6 ? 1 : 0.7f); }
            dye(PDARK[c], PLIGHT[c], WHITE); rope(m, n, 4, 1);
            glob(m, X[n - 1], Y[n - 1], Z[n - 1], -Z[n - 1], 0.6f, X[n - 1], 0.2f * k * in * left, 1.2f, t, a, 5, 1);
        }
        // flakes of pigment tearing round
        for (int i = 0, n = m.some(48, 18); i < n; i++) {
            float o = r * (0.25f + 0.75f * rnd(i, 1)) * in, g = i * 2.4f + t * (0.30f - 0.17f * o / r), y = 0.2f + 5.8f * k * rnd(i, 2) * in + 0.4f * sin(t * 0.23f + i);
            float x = cos(g) * o, z = sin(g) * o;
            m.point(x, y, z, 0.11f * k * left, PLIGHT[i % 6]); float b = g - 0.16f - 0.05f * rnd(i, 3); m.point(cos(b) * o, y - 0.08f, sin(b) * o, 0.012f, alpha(PDARK[i % 6], 0.1f)); m.ribbon(MOON, false, 0, 0.5f);
            if (i % 3 == 0) stone(m, x, y, z, 0.11f * k * left, t * 0.6f + i, t * 0.4f, PDARK[i % 6], PLIGHT[i % 6]);
        }
        // a bomb of powder every ten ticks, where the harm beats
        for (int b = 0; b < (int) (dur / 10); b++) {
            float age = t - b * 10; if (age < 0) continue;
            float a = b * 2.4f + 0.6f, o = b % 4 == 0 ? r * 0.15f : r * (0.45f + 0.3f * rnd(b, 5)), x = cos(a) * o, z = sin(a) * o; int c = b % 6;
            splat(m, x, 0.03f + 0.005f * b, z, r * 0.36f * ease(age / 4) * left, b * 1.7f, alpha(PLIGHT[c], left));
            float e = age / 20; if (e >= 1) continue;
            float open = ease(e * 2.6f);
            for (int i = 0, n = m.some(9, 5); i < n; i++) {
                float g = i * TAU / n + b, up = i % 3 == 0 ? 1 : 0, d = (up > 0 ? 0.35f : 1.5f) * k * open, y = 0.45f + (up > 0 ? 3.6f * open : 0.5f * open + 0.3f * (i % 2)) * k + 0.6f * e;
                FlowSoft.puff(m, x + cos(g) * d, y, z + sin(g) * d, k * (0.55f + 0.65f * open) * (1 - 0.3f * e), PDARK[c], PLIGHT[c], 0.96f * (1 - e * e) * left, i + b, t);
            }
            for (int i = 0, n = m.some(10, 5); i < n; i++) { float g = i * 2.4f + b, v = (1.2f + 1.6f * rnd(i, 6)) * k * ease(e * 2), up = (1.0f + 2.4f * rnd(i, 7)) * k; if (e < 0.6f) m.streak(STREAK, false, x + cos(g) * v * 0.6f, 0.3f + up * ease(e * 2) * 0.6f, z + sin(g) * v * 0.6f, cos(g) * v * 0.7f, up * ease(e * 2) * 0.5f, sin(g) * v * 0.7f, 0.11f * k * (1 - e), alpha(PDARK[c], 1 - e), PLIGHT[(c + i % 2) % 6]); }
        }
        FlowSoft.floor = FlowSoft.AIR;
    }

    // ------------------------------------------------------------------ Gallery of Giants: gilded frames stand up, the painted giants climb out of them and stamp
    private static final int[] TONES = {0xFFFF5A40, 0xFF4A9CFF, 0xFFFFCC28, 0xFF48D078, 0xFFB468F8};
    private void gallery(MagicMesh m, float t, float dur, float r) {
        float gone = smooth((t - dur + 6) / 6), k = r / 7, stamp = 7;
        for (int i = 0; i < 5; i++) {
            float a = (i - 2) * 0.82f, c = cos(a), s = sin(a), up = back((t - Math.abs(i - 2) * 0.4f) / 3.5f);
            float fx = c * r * 1.05f, fz = s * r * 1.05f, fsize = 0.082f * k, yaw = -PI / 2 - a;      // its front looks to the middle
            PaintFigure.rest(); float sink = smooth((t - 13) / 8); if (sink < 0.99f) put(m, FRAME, fx, -7 * k * (1 - up) - 6 * k * sink, fz, fsize, yaw, 0, WHITE);
            float walk = ease((t - 1.5f) / (stamp - 1.5f)); if (t < 1.5f) continue;
            float d = mix(r * 1.1f, r * 0.7f, walk), x = c * d, z = s * d;
            // the leg goes up, then down hard; both fists with it
            float lift = smooth((t - 2) / 2.5f) * (1 - clamp((t - stamp + 1.6f) / 1.6f)), hit = smooth((t - stamp + 1.6f) / 1.6f), rest = smooth((t - stamp - 5) / 6);
            int leg = i % 2 == 0 ? 4 : 5;
            PaintFigure.rest(); PaintFigure.bend(leg, -1.35f * lift, 0, 0); PaintFigure.bend(0, -0.15f * lift + 0.42f * hit * (1 - rest), 0, 0); PaintFigure.bend(1, -0.3f * hit * (1 - rest), 0, 0);
            float arm = -2.7f * lift - 0.5f * hit * (1 - rest); PaintFigure.bend(2, arm, 0, 0.35f); PaintFigure.bend(3, arm, 0, -0.35f);
            float size = 0.118f * k, y = 1.6f * k * lift - 7 * k * gone, shake = t > stamp && t < stamp + 4 ? 0.12f * sin(t * 8) : 0;
            put(m, GIANT, x + shake, y, z, size, yaw, 0, TONES[i]);
            // the canvas splashes as he comes through it
            if (t < 9) { float e = clamp((t - 1.5f) / 6); ripple(m, c * r, 2.8f * k, s * r, c, 0, s, 2.4f * k, e, TONES[i]); }
            float since = t - stamp; if (since < 0) continue;
            float e = clamp(since / (dur - stamp)), px = c * (d - 0.9f * k), pz = s * (d - 0.9f * k);
            splat(m, px, 0.05f + 0.006f * i, pz, 2.4f * k * ease(since / 3) * (1 - gone), i * 1.3f, TONES[i]);
            m.sign(CRACK, false, px, 0.11f, pz, 0, 1, 0, 2.6f * k * ease(since / 3), i * 2.1f, alpha(0xFF180C10, 0.9f * (1 - gone)));
            ripple(m, px, 0.25f, pz, 0, 1, 0, 3.0f * k, since / 7, TONES[i]);
            dye(blend(TONES[i], 0xFF000000, 0.45f), TONES[i], WHITE);
            for (int j = 0, n = m.some(4, 2); j < n; j++) {
                float g = j * TAU / n + i, o = (0.8f + 1.6f * ease(e)) * k, h = (2.2f + 2.6f * rnd(j, i)) * k * sin(PI * clamp(e * 1.1f + 0.05f)); if (e >= 0.95f) break;
                float qx = px + cos(g) * o, qz = pz + sin(g) * o;
                for (int q = 0; q < 5; q++) { float f = q / 4f; X[q] = mix(px + cos(g) * 0.5f * k, qx, f); Z[q] = mix(pz + sin(g) * 0.5f * k, qz, f); Y[q] = h * (1.7f * f - 0.7f * f * f) * (0.4f + 0.6f * (1 - e)); W[q] = k * (0.24f - 0.14f * f) * (1 - e); }
                rope(m, 5, 5, 1); glob(m, X[4], Y[4], Z[4], cos(g), 1, sin(g), 0.24f * k * (1 - e), 0.6f, t, j, 6, 1);
            }
        }
        float since = t - stamp;
        if (since >= 0) {
            float e = clamp(since / 11);
            m.wave(0, 0.3f, 0, 0, 1, 0, r * 1.05f, e, 0xFFFFF4D0); m.wave(0, 0.8f, 0, 0, 1, 0, r * 0.75f, clamp((since - 1.5f) / 11), 0xFFFFC040);
            if (e < 1) { m.halo(0, 1.4f, 0, 0.6f, r * 0.55f * (1 - e), alpha(0xFFFFE8B0, 0.75f * (1 - e)));
                for (int i = 0, n = m.some(14, 7); i < n; i += 2) { float a = i * 2.4f, o = r * (0.15f + 0.6f * rnd(i, 9)) * (0.5f + 0.5f * ease(e)), h = (1.6f + 3.4f * rnd(i, 10)) * k * sin(PI * clamp(e * 0.9f + 0.06f)); PaintFigure.rest(); for (int q = 0; q < 3; q++) PaintFigure.bend(q, t * 0.3f + i, t * 0.2f, i); PaintGrand.chunk(m, i % 3, cos(a) * o, h, sin(a) * o, 0.05f * k * (1 - e * e)); } }
        }
    }

    // ------------------------------------------------------------------ Painted Menagerie: three canvases, and out of each one a beast leaps and turns in the air
    private void menagerie(MagicMesh m, float t, float dur, float r) {
        int paint = BLACK | tint, pale = blend(paint, WHITE, 0.38f), deep = blend(paint, BLACK, 0.5f);
        float leave = smooth((t - 21) / (dur - 21)), k = r / 2;
        for (int i = 0; i < 3; i++) {
            float a = i * TAU / 3 - PI / 2, c = cos(a), s = sin(a), up = back((t - i * 0.7f) / 4), ex = c * 3.3f * k, ez = s * 3.3f * k, yaw = -PI / 2 - a;
            float out = smooth((t - 7 - i * 0.7f) / 4), fall = smooth((t - 9 - i * 0.7f) / 9) * 1.45f;
            if (up > 0.02f && leave < 0.98f) {
                float es = 0.07f * k * (1 - leave);
                PaintFigure.rest(); put(m, EASEL, ex, -1.9f * (1 - up) * k, ez, es, yaw, -fall, WHITE); put(m, LINEN, ex, -1.9f * (1 - up) * k, ez, es, yaw, -fall, WHITE);
                // the shape swells on the canvas before it breaks out
                float swell = ease((t - 3 - i * 0.7f) / 5) * (1 - out);
                if (swell > 0.02f) { m.sign(PAINT_SPLASH, false, c * 3.2f * k, 16 * es, s * 3.2f * k, -c, 0, -s, 0.95f * k * swell, i * 2 + t * 0.15f, paint); dye(deep, pale, WHITE); glob(m, c * 3.15f * k, 16 * es, s * 3.15f * k, -c, 0.2f, -s, 0.42f * k * swell, 0.4f, t * 2, i, 8, 1); }
            }
            float go = clamp((t - 7 - i * 0.7f) / 11); if (go <= 0) continue;
            // the leap: out of the canvas, over, turning to face away from him, down on its mark
            float d = mix(3.2f, 2.0f, smooth(go)) * k, x = c * d, z = s * d, air = sin(PI * go), y = 1.0f * (1 - go) + 1.5f * air * k, byaw = yaw + PI * 0.74f * smooth((go - 0.35f) / 0.55f), pitch = go < 1 ? -0.5f * (1 - go * 2) * (air > 0.1f ? 1 : air * 10) : 0;
            float size = 0.058f * k * (0.55f + 0.45f * smooth(go * 3)), run = go < 1 ? air : 0; int tone = alpha(pale, 1 - leave);
            PaintFigure.rest(); PaintFigure.bend(0, pitch * 0.4f, 0, 0); PaintFigure.bend(1, -pitch * 0.5f, 0, 0); PaintFigure.bend(2, 0.55f * air + (go >= 1 ? 0.12f * sin(t) : 0), 0, 0); PaintFigure.bend(3, 0, 0.5f * sin(t * 0.5f + i), 0);
            PaintFigure.bend(4, -1.0f * run, 0, 0); PaintFigure.bend(5, -0.8f * run, 0, 0); PaintFigure.bend(6, 0.9f * run, 0, 0); PaintFigure.bend(7, 1.1f * run, 0, 0);
            if (leave < 0.97f) {
                put(m, HOUND, x, y, z, size, byaw, pitch * 0.6f, tone); put(m, EYES, x, y, z, size, byaw, pitch * 0.6f, alpha(WHITE, 1 - leave));
                if (i == 1) { PaintFigure.rest(); PaintFigure.bend(0, 0, 0, 0.3f + 0.6f * sin(t * 0.9f)); PaintFigure.bend(1, 0, 0, -0.3f - 0.6f * sin(t * 0.9f)); put(m, WINGS, x, y, z, size, byaw, pitch * 0.6f, tone); }
                if (i == 2) { PaintFigure.rest(); put(m, HORNS, x, y, z, size, byaw, pitch * 0.6f, alpha(WHITE, 1 - leave)); }
            }
            // the paint it drags out behind it
            if (go < 1) {
                int n = 8; for (int j = 0; j < n; j++) { float f = j / (n - 1f), g = Math.max(0, go - 0.42f * (1 - f)), q = mix(3.2f, 2.0f, smooth(g)) * k; X[j] = c * q; Z[j] = s * q; Y[j] = 1.0f * (1 - g) + 1.5f * sin(PI * g) * k + 0.55f; W[j] = 0.34f * k * f * (1 - smooth((go - 0.7f) / 0.3f)); }
                dye(deep, pale, WHITE); rope(m, n, 7, 1);
                for (int j = 0; j < 4; j++) { float f = frac(t * 0.14f + j * 0.25f); glob(m, x + (rnd(j, i) - 0.5f) * 1.4f, y + 0.6f - f * 1.2f, z + (rnd(j, i + 3) - 0.5f) * 1.4f, 0, -1, 0, 0.12f * k * (1 - f), 0.9f, t, j, 5, 1); }
            }
            float since = t - 18 - i * 0.7f;
            splat(m, c * 2.0f * k, 0.04f + 0.004f * i, s * 2.0f * k, 1.35f * k * ease(since / 3) * (1 - smooth((t - dur + 6) / 6)), i * 1.6f, paint);
            if (since > 0) { float e = clamp(since / 9); ripple(m, c * 2.0f * k, 0.15f, s * 2.0f * k, 0, 1, 0, 1.9f * k, e, pale); dye(deep, pale, WHITE); for (int j = 0, n = m.some(6, 3); j < n; j++) { float g = j * TAU / n + i, o = (0.6f + 1.0f * ease(e)) * k, h = (2.4f * e - 2.6f * e * e) * k * (1 + rnd(j, i)); if (e < 1) glob(m, c * 2 * k + cos(g) * o, Math.max(0.06f, h), s * 2 * k + sin(g) * o, cos(g), 1.5f - 3 * e, sin(g), 0.17f * k * (1 - e), 0.9f, t, j, 5, 1); } }
        }
    }
    private static final int BLACK = 0xFF000000;
}
