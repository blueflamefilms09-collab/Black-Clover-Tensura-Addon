package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.flow.FlowParts;
import com.newuniverse.nusmp.vfx.client.flow.FlowWet;
import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * The magic of the Runebound Scholar: gold ink, violet leather and parchment. Books, quill, brackets and castle are solid ({@link RuneboundModels}, from Blender), ink and light flow, and every page is a real bent sheet.
 * The caster's right hand is at -x, so whatever is to be read from their side runs towards -x. Nothing is allocated per frame. Render thread only.
 */
final class RuneboundMoves {
    private RuneboundMoves() {}

    static final java.util.Set<String> MOVES = java.util.Set.of("runebound_underline", "runebound_ink_blot", "runebound_bookmark", "runebound_in_brackets", "runebound_dust_jacket", "runebound_pop_up_chapter", "runebound_unwritten_page");

    static boolean draw(String move, MagicMesh m, float t) {
        switch (move) {
            case "runebound_underline" -> underline(m, t);
            case "runebound_ink_blot" -> blot(m, t);
            case "runebound_bookmark" -> bookmark(m, t);
            case "runebound_in_brackets" -> brackets(m, t);
            case "runebound_dust_jacket" -> jacket(m, t);
            case "runebound_pop_up_chapter" -> chapter(m, t);
            case "runebound_unwritten_page" -> page(m, t);
            default -> { return false; }
        }
        return true;
    }

    private static final float TAU = 6.2831853f, PI = 3.1415927f;
    private static final int KIT = KIT_RUNEBOUND, SIGN = SIGN_RUNEBOUND;
    private static final int INK = 0xFF2A1745, DEEP = 0xFF4A2C80, VIOLET = 0xFF8A5CE0, BROWN = 0xFF7A4A12, GOLD = 0xFFE8A52C, SUN = 0xFFFFCB55, PALE = 0xFFFFEDB8, PAPER = 0xFFFFFFFF;
    /** Cells of the painted sheet, as in kit/models.py: u, v, width, height. */
    private static final float[] WRITTEN = {16 / 128f, 64 / 128f, 48 / 128f, 48 / 128f}, BLANK = {64 / 128f, 64 / 128f, 48 / 128f, 48 / 128f}, SILKS = {96 / 128f, 32 / 128f, 16 / 128f, 32 / 128f}, CARD = {16 / 128f, 112 / 128f, 16 / 128f, 16 / 128f}, SCALE = {32 / 128f, 112 / 128f, 32 / 128f, 16 / 128f}, WING = {64 / 128f, 112 / 128f, 16 / 128f, 16 / 128f};

    // ------------------------------------------------------------------ shared pieces
    private static float u(float[] c, float f) { return c[0] + c[2] * (0.012f + 0.976f * clamp(f)); }
    private static float v(float[] c, float f) { return c[1] + c[3] * (0.012f + 0.976f * clamp(f)); }

    /** The colour of card or cloth whose surface looks along n; both sides are lit alike. */
    private static int lit(int argb, float nx, float ny, float nz) {
        float l = Math.max(1e-5f, (float) Math.sqrt(nx * nx + ny * ny + nz * nz)), k = 0.80f + 0.13f * Math.abs(ny / l) + 0.09f * (nx * 0.55f - nz * 0.83f) / l;
        return argb & 0xFF000000 | Math.min(255, (int) ((argb >> 16 & 255) * k)) << 16 | Math.min(255, (int) ((argb >> 8 & 255) * k)) << 8 | Math.min(255, (int) ((argb & 255) * k));
    }

    private static void thing(MagicMesh m, Props.Model d, float x, float y, float z, float ux, float uy, float uz, float sx, float sy, float sz, float scale, float turned, float gone) {
        Props.thing(m, KIT, d, x, y, z, ux, uy, uz, sx, sy, sz, scale, -99, 99, 0, turned, PALE, gone);
    }

    /** A puff of dust off old paper: grows, thins, goes. */
    private static void puff(MagicMesh m, float x, float y, float z, float half, float k, int seed, float on) {
        if (k <= 0 || k >= 1) return;
        m.sprite(SMOKE, false, x, y, z, half * (0.45f + 0.75f * ease(k)), seed * 1.7f + k * 0.8f, alpha(blend(0xFFF1E2BC, 0xFFA98E66, 0.25f + 0.5f * rnd(seed, 3)), on * 1.12f * smooth(k * 7) * (1 - k * k)));
    }

    // ------------------------------------------------------------------ the one rune
    /** Its strokes, x and y of four points each; the same as in kit/paint.py. */
    private static final float[][] RUNE = {{-.25f, .95f, .15f, .58f, -.32f, -.10f, -.12f, -.95f}, {-.16f, -.34f, -1.0f, -.62f, -1.0f, .46f, -.42f, .40f}, {-.10f, .28f, .52f, .78f, 1.02f, .10f, .42f, -.14f}, {.42f, -.14f, .02f, -.34f, .48f, -.98f, .95f, -.66f}, {.16f, .84f, .40f, 1.0f, .60f, .66f, .90f, .90f}};
    private static float qx, qy, qdx, qdy;
    private static void bend(int s, float u) {
        float[] p = RUNE[s]; float w = 1 - u, a = w * w * w, b = 3 * u * w * w, c = 3 * u * u * w, d = u * u * u, e = -3 * w * w, f = 3 * w * w - 6 * u * w, g = 6 * u * w - 3 * u * u, h = 3 * u * u;
        qx = a * p[0] + b * p[2] + c * p[4] + d * p[6]; qy = a * p[1] + b * p[3] + c * p[5] + d * p[7];
        qdx = e * p[0] + f * p[2] + g * p[4] + h * p[6]; qdy = e * p[1] + f * p[3] + g * p[5] + h * p[7];
        float l = Math.max(1e-5f, (float) Math.sqrt(qdx * qdx + qdy * qdy)); qdx /= l; qdy /= l;
    }
    /** Half the width of the stroke: a broad nib held at forty degrees. */
    private static float nib(float u) { return (0.022f + 0.080f * Math.abs(qdx * 0.77f + qdy * 0.64f)) * (0.35f + 0.65f * (float) Math.pow(sin(PI * clamp(u * 0.9f + 0.05f)), 0.6f)); }

    /** Where the rune lies: its middle, how far it has tipped over from standing (0) to lying (1.57), its size. */
    private static float ox, oy, oz, tipC, tipS, size;
    private static void lay(float x, float y, float z, float tip, float s) { ox = x; oy = y; oz = z; tipC = cos(tip); tipS = sin(tip); size = s; }
    /** Written on the page: what is laid follows the bend of the paper at this tick; negative: it lies flat. */
    private static float onPage = -1;
    private static void at(MagicMesh m, float x, float y, float out, float tu, float tv, int c) { if (onPage >= 0) { float X = ox - x * size, Y = oy + y * size; m.node(X, Y, leaf(X / WIDE, Y, onPage) - 0.09f - out, tu, tv, c); return; } m.node(ox - x * size, oy + y * size * tipC + out * tipS, oz + y * size * tipS - out * tipC, tu, tv, c); }

    /** The strokes themselves, as far as they are written ({@code k}[s] 0..1), lifted {@code out} off the page. */
    private static void strokes(MagicMesh m, int tex, boolean light, float out, float wide, int argb, float scroll) {
        for (int s = 0; s < 5; s++) {
            if (WROTE[s] <= 0) continue;
            int n = m.some(13, 8);
            for (int i = 0; i <= n; i++) {
                float f = i / (float) n * WROTE[s]; bend(s, f);
                float w = nib(f) * wide * (i == n && WROTE[s] < 1 ? 0.55f : 1), a = -qdy * w, b = qdx * w;
                at(m, qx + a, qy + b, out, light ? 0.04f : 0.3f, f * 1.3f + scroll, argb); at(m, qx - a, qy - b, out, light ? 0.96f : 0.6f, f * 1.3f + scroll, argb);
            }
            m.net(tex, light, 2);
        }
        if (WROTE[4] >= 1) { float w = 0.075f * wide; at(m, 0.30f, 0.24f + w * 1.35f, out, 0.5f, 0.3f, argb); at(m, 0.30f + w, 0.24f, out, 0.6f, 0.5f, argb); at(m, 0.30f - w, 0.24f, out, 0.4f, 0.5f, argb); at(m, 0.30f, 0.24f - w * 1.35f, out, 0.5f, 0.7f, argb); m.net(tex, light, 2); }
    }
    private static final float[] WROTE = new float[5];

    /** Light that stands up along the strokes, {@code h} high: the rune drawn upwards. First its firm-looking body in gold that thins to violet, then bright strands that run up in it. {@code left} 1 .. 0 how much is still there. */
    private static void walls(MagicMesh m, float t, float h, float left, boolean light) {
        for (int s = 0; s < 5; s++) {
            int n = m.some(11, 6), rows = light ? 3 : 4;
            for (int r = 0; r <= rows; r++) for (int i = 0; i <= n; i++) {
                float f = i / (float) n, g = r / (float) rows; bend(s, f);
                float tall = h * (0.74f + 0.16f * sin(f * 4 + s * 2.1f + t * 0.13f) + 0.10f * sin(f * 9 - t * 0.21f + s)), sway = 0.09f * g * sin(t * 0.17f + f * 5 + s), out = 1 + 0.10f * g;
                float on = left * (light ? 1 - g : 1 - g * g) * (0.45f + 0.55f * sin(PI * clamp(f * 0.94f + 0.03f)));
                int c = light ? blend(SUN, VIOLET, g * 1.5f) : blend(0xFFD98A18, DEEP, g * 1.25f);
                at(m, qx * out - qdy * sway, qy * out + qdx * sway, tall * g, f * 0.9f + s * 0.31f, light ? g * 0.7f - t * 0.05f : g * 0.5f - t * 0.02f, alpha(c, light ? 0.95f * on : on));
            }
            m.net(light ? STREAK : SMOKE, light, n + 1);
        }
    }

    /** The casting sigil written from its middle outwards ({@code front} 0..1 of its half width): on the page in ink, on the ground in light. {@code from}: nothing inside this ring. */
    private static void script(MagicMesh m, float half, float out, float from, float front, float round, int argb, boolean light) {
        int n = m.some(24, 16), rows = 4;
        for (int r = 0; r <= rows; r++) for (int i = 0; i <= n; i++) {
            float q = mix(from, 0.995f, r / (float) rows), a = TAU * i / n, x = cos(a) * q, y = sin(a) * q;
            at(m, x * half / size, y * half / size, out, 0.5f + 0.5f * x, 0.5f - 0.5f * y, alpha(argb, clamp((front - q) * 6) * clamp((round - i / (float) n) * 8)));
        }
        m.net(SIGN, light, n + 1);
    }

    // ------------------------------------------------------------------ The Unwritten Page
    private static final float CZ = 8, WIDE = 4.0f, HIGH = 10.6f, FOOT = 0.75f, WRITE = 6.35f, BACK = 2.7f;
    /** When each stroke is written. */
    private static final float[] FROM = {9.5f, 13.4f, 16.9f, 19.4f, 22.6f}, TO = {12.6f, 16.3f, 19.4f, 22.0f, 24.3f};
    /** How far the page lies back at a place across it: it is bent like the leaf of an open book and breathes a little. */
    private static float leaf(float f, float y, float t) { return CZ + BACK - 0.75f * f * f + 0.10f * sin(y * 0.8f - t * 0.13f) * (0.4f + f * f); }

    private static void page(MagicMesh m, float t) {
        if (t >= 82) return;
        m.hold(CZ);
        float top = FOOT + HIGH, wide = WIDE * ease(t / 4.5f), down = smooth((t - 3) / 7.5f), foot = top - HIGH * down, burn = clamp((t - 47) / 24);
        sheet(m, t, wide, foot, top, burn);
        for (int s = 0; s < 5; s++) WROTE[s] = smooth((t - FROM[s]) / (TO[s] - FROM[s])) * 0.35f + 0.65f * clamp((t - FROM[s]) / (TO[s] - FROM[s]));
        float still = smooth((t - 24.5f) / 3), fall = (t - 28) / 4;
        if (t < 30 && t > 8) {                                                   // the ink on the page; in the silence it begins to shine
            float left = 1 - smooth((t - 28) / 1.6f);
            lay(0, WRITE, leaf(0, WRITE, t) - 0.10f, 0, 2.05f); onPage = t;
            script(m, 3.45f, 0.02f, 0.585f, 1.2f, smooth((t - 10) / 14) * 1.15f, alpha(blend(0xFF3A2063, BROWN, still * 0.6f), 0.96f * left), false);
            if (left > 0.9f) { strokes(m, MOON, false, 0.03f, 1.22f, INK, 0); strokes(m, MOON, false, 0.07f, 0.72f, blend(0xFFC98A24, SUN, still), 0); }
            strokes(m, RIBBON, true, 0.10f, 2.2f, alpha(GOLD, 0.75f * still * left), t * 0.05f); onPage = -1;
        }
        quill(m, t);
        if (fall > 0 && fall < 1) {                                              // it comes off as a thing of light and falls into the ground
            float g = fall * fall; for (int k = 2; k >= 0; k--) { float q = Math.max(0, fall - 0.13f * k), e = q * q; lay(0, mix(WRITE, 0.10f, e) + 0.8f * sin(PI * q) , mix(CZ + BACK - 0.5f, CZ, smooth(q * 1.1f)), 1.5708f * smooth(q * 1.15f), mix(2.05f, 3.05f, q)); strokes(m, RIBBON, true, 0, k == 0 ? 2.5f : 1.9f, alpha(k == 0 ? GOLD : VIOLET, k == 0 ? 0.95f : 0.5f - 0.15f * k), t * 0.1f); }
            strokes(m, MOON, false, 0.03f, 1.25f, SUN, 0); strokes(m, MOON, false, 0.06f, 0.6f, 0xFFFFF6DC, 0);
            m.sign(SOFT, false, 0, 0.03f, CZ, 0, 1, 0, 4.2f * g, 0, alpha(INK, 0.75f * g));
        }
        if (t > 31.5f) ground(m, t);
        m.hold(-1);
    }

    /** The page with its two rolls. From tick 47 on it burns from the edge to the middle, along the clouds in the paper. */
    private static void sheet(MagicMesh m, float t, float wide, float foot, float top, float burn) {
        if (wide < 0.1f || burn >= 1) return;
        int cols = m.some(8, 6), rows = m.some(10, 7);
        if (top - foot > 0.2f) for (int back = 0; back < (burn > 0 ? 2 : 1); back++) {
            for (int r = 0; r <= rows; r++) for (int i = 0; i <= cols; i++) {
                float f = i * 2f / cols - 1, h = r / (float) rows, y = mix(foot, top, h), x = f * wide, z = leaf(f, y, t), rim = Math.min((1 - Math.abs(f)) * WIDE, Math.min(y - foot, top - y)), front = burn * 5.0f + 0.35f * sin(y * 1.9f + f * 5) * smooth(burn * 6) - 0.3f, left = burn <= 0 ? 1 : clamp((rim - front) * 1.6f + 0.02f);
                float hot = burn <= 0 ? 0 : clamp(1 - (rim - front) * 1.3f), nx = 0.30f * f, shade = 1 - 0.20f * f * f;
                if (back == 0) m.node(x, y, z, u(BLANK, 0.5f - 0.5f * f), v(BLANK, (top - y) / HIGH), alpha(lit(blend(blend(0xFFB9A070, PAPER, shade), 0xFF4A2414, hot * 0.95f), nx, 0, -1), left));
                else m.node(x, y, z - 0.05f, x * 0.35f, y * 0.35f - t * 0.05f, alpha(blend(GOLD, 0xFFFF6A1E, hot * 0.6f), 0.95f * clamp((rim - front) * 3 + 0.8f) * smooth((hot - 0.25f) * 2)));
            }
            m.net(back == 0 ? KIT : FLAME, back == 1, cols + 1);
        }
        float rolled = 1 - smooth(burn * 6);
        roll(m, t, wide, top + 0.10f, 0.34f, 1, rolled); roll(m, t, wide, foot - 0.12f, 0.34f + 0.5f * (1 - clamp((top - foot) / HIGH)), -1, rolled);
        if (burn > 0) for (int i = 0, n = m.some(19, 10); i < n; i++) {             // the fire that eats it: the billows of Half-Cold Half-Hot, small, along the edge of the hole
            float g = frac(i * 0.618f + 0.001f), a = TAU * g, k = frac(t * 0.075f + rnd(i, 5)), front = Math.min(4.2f, burn * 5.0f), hx = Math.max(0.1f, WIDE - front), hy = Math.max(0.3f, HIGH / 2 - front), c = cos(a), s = sin(a), e = 1 / Math.max(Math.abs(c), Math.abs(s));
            float x = c * e * hx, y = (foot + top) / 2 + s * e * hy + 0.9f * k, on = smooth(burn * 8) * (1 - smooth((burn - 0.75f) * 4)) * smooth(k * 6) * (1 - k);
            m.billow(HCHH_FIRE, false, x, y, leaf(x / WIDE, y, t) - 0.12f, 0.36f + 0.35f * k, i, 8, k, alpha(0xFFFFD9A0, on * 1.3f));
        }
        for (int i = 0, n = m.some(16, 8); burn > 0 && i < n; i++) { float b = 47 + 19f * i / n, k = (t - b) / 14; if (k <= 0 || k >= 1) continue; float a = i * 2.4f, x = cos(a) * WIDE * 0.8f * (1 - 0.6f * i / n), y = FOOT + HIGH * (0.5f + 0.42f * sin(a * 1.3f)) + 2.4f * k; m.sprite(SPARK, true, x + 0.4f * sin(t * 0.2f + i), y, CZ + BACK - 0.6f - k, 0.17f * (1 - k), i, alpha(SUN, 1 - k)); }
    }

    /** One rolled end of the page, a real roll with the winding seen at its ends. */
    private static void roll(MagicMesh m, float t, float wide, float y, float r, int way, float left) {
        if (left <= 0 || r <= 0.02f) return; int n = m.some(5, 3), sides = 9;
        for (int i = 0; i <= n; i++) for (int k = 0; k <= sides; k++) { float f = i * 2f / n - 1, a = TAU * k / sides * way, c = cos(a), s = sin(a), x = f * (wide + 0.16f), z = leaf(f, y, t) + 0.10f; m.node(x, y + s * r, z + c * r, u(CARD, 0.5f + 0.5f * f), v(CARD, k / (float) sides), alpha(lit(blend(PAPER, 0xFFB89A62, 0.35f - 0.35f * s), 0, s, -c), left)); }
        m.net(KIT, false, sides + 1);
        for (int e = -1; e <= 1; e += 2) for (int w = 0; w < 2; w++) { float q = r * (1 - 0.42f * w), x = e * (wide + 0.17f + 0.015f * w), z = leaf(1, y, t) + 0.10f; for (int k = 0; k <= sides; k++) { float a = TAU * k / sides; m.node(x, y, z, 0.4f, 0.4f, w == 0 ? 0xFFC9A05A : 0xFF8A6230); m.node(x, y + sin(a) * q, z + cos(a) * q, 0.4f, 0.4f, w == 0 ? 0xFFF3DDA8 : 0xFFD9B878); } m.net(MOON, false, 2); }
    }

    /** The golden quill, as long as a spear: it flies in, its nib follows the strokes, lifts in between, and goes up into light in the silence. */
    private static void quill(MagicMesh m, float t) {
        if (t < 4.5f || t > 34) return;
        lay(0, WRITE, leaf(0, WRITE, t) - 0.10f, 0, 2.05f);
        int s = 0; while (s < 4 && t > TO[s]) s++;
        float x, y, lift; bend(s, WROTE[s]); x = qx; y = qy; lift = 0;
        if (t < FROM[s]) { float g = s == 0 ? smooth((t - 4.5f) / (FROM[0] - 4.5f)) : smooth((t - TO[s - 1]) / (FROM[s] - TO[s - 1])); float bx = -1.6f, by = 2.4f; if (s > 0) { bend(s - 1, 1); bx = qx; by = qy; } bend(s, 0); x = mix(bx, qx, g); y = mix(by, qy, g); lift = s == 0 ? 3.2f * (1 - g) : 0.45f * sin(PI * g); }
        float up = smooth((t - 25) / 8), wob = 0.05f * sin(t * 1.3f) * (lift > 0.02f ? 0.4f : 1), X = ox - x * size, Y = oy + y * size + 2.6f * up, Z = leaf(X / WIDE, Math.min(FOOT + HIGH, Y), t) - 0.22f - lift - 0.8f * up;
        float ux = -0.42f + wob - 0.10f * x, uy = 0.80f, uz = -0.43f + 0.3f * up, l = (float) Math.sqrt(ux * ux + uy * uy + uz * uz); ux /= l; uy /= l; uz /= l;
        float sx = uy, sy = -ux, q = (float) Math.sqrt(sx * sx + sy * sy); sx /= q; sy /= q;
        thing(m, RuneboundModels.QUILL, X, Y, Z, ux, uy, uz, sx, sy, 0, 1.05f * smooth((t - 4.5f) / 3), smooth(up * 1.4f) * 0.9f, smooth((up - 0.35f) / 0.65f));
        if (t > FROM[0] && t < 25.5f && lift < 0.05f) { m.sprite(SPARK, true, X, Y, Z - 0.05f, 0.55f + 0.12f * sin(t * 2.1f), t * 0.2f, alpha(PALE, 0.95f)); m.halo(X, Y, Z, -0.2f, 0.9f, alpha(GOLD, 0.5f)); }
        for (int i = 0; i < 10; i++) { float k = frac(t * 0.09f + rnd(i, 1)), on = smooth((t - 6) / 4) * (1 - smooth((t - 30) / 4)); m.sprite(SPARK, true, X + ux * 5 * rnd(i, 2) + 0.3f * sin(i * 3f), Y + uy * 5 * rnd(i, 2) - 1.1f * k, Z + uz * 5 * rnd(i, 2), 0.10f * (1 - k), i, alpha(SUN, on * (1 - k))); }      // gold dust off its feather
    }

    /** What was written becomes true: the script runs over the ground from the middle outwards, and the rune stands up in light. */
    private static void ground(MagicMesh m, float t) {
        float e = t - 32, front = 0.35f + 0.75f * ease(e / 9), end = smooth((t - 60) / 20), shine = span(t, 31.5f, 33.5f, 58, 74), h = 8.2f * ease((e - 0.3f) / 7) + 0.04f * Math.max(0, e), left = 1 - smooth((t - 48) / 17);
        lay(0, 0.09f, CZ, 1.5708f, 3.05f);
        m.sign(SOFT, false, 0, 0.03f, CZ, 0, 1, 0, 7.6f * ease(e / 6 + 0.2f), 0, alpha(INK, 0.85f * (1 - end)));
        if (t < 56) { script(m, 6.5f, 0.02f, 0.585f, front, 2, alpha(0xFFC47A14, 1), false); script(m, 6.5f, 0.03f, 0.585f, front, 2, alpha(GOLD, 0.35f + 0.55f * span(t, 32, 35, 38, 50)), true); }
        else m.sigil(SIGN, 0, 0.11f, CZ, 0, 1, 0, 6.5f, 1.5708f, 0.03f, 1, smooth((t - 58) / 26), GOLD, alpha(GOLD, 0));      // the sigil flies apart as it burns out
        for (int s = 0; s < 5; s++) WROTE[s] = 1;
        if (t < 78) { float keep = 1 - smooth((t - 60) / 18); strokes(m, RIBBON, false, 0.03f, 2.3f, alpha(BROWN, 0.9f * keep), t * 0.03f); strokes(m, RIBBON, true, 0.05f, 2.0f, alpha(GOLD, 0.8f * keep), t * 0.04f); strokes(m, STREAK, true, 0.08f, 0.7f, alpha(PALE, 0.55f * keep), -t * 0.05f); }
        if (left > 0 && h > 0.05f) { walls(m, t, h, 0.85f * left, false); walls(m, t + 7, h, left, true); }
        float k = e / 9; if (k > 0 && k < 1) { m.wave(0, 0.12f, CZ, 0, 1, 0, 7.6f, k, GOLD); m.light(0, 1.2f, CZ, 3.4f * smooth(k * 6) * (1 - k), SUN, 0.8f * (1 - k)); }
        for (int j = 0; j < 3; j++) {                                            // three lines of the script come loose from the ring and stream away upwards
            float g = (e - 2 - 4 * j) / 26; if (g <= 0 || g >= 1) continue; int n = m.some(16, 9); float a0 = 0.5f + TAU * j / 3 + 0.9f * g, on = smooth(g * 5) * (1 - smooth((g - 0.5f) / 0.5f));
            for (int body = 1; body >= 0; body--) { for (int i = 0; i <= n; i++) {
                float f = i / (float) n, a = a0 + 1.75f * f, r = 6.0f - 1.3f * f * ease(g) + 0.25f * sin(f * 5 + t * 0.15f), y = 0.15f + ease(g) * (0.6f + 6.2f * f * f) + 0.22f * sin(f * 7 - t * 0.2f + j) * g, tip = 0.25f + 0.35f * sin(f * 4 + t * 0.1f + j), edge = smooth(f * 6) * smooth((1 - f) * 6);
                for (int q = 0; q < 2; q++) m.node(cos(a) * (r + 0.72f * tip * q), y + 0.72f * q, CZ + sin(a) * (r + 0.72f * tip * q), f * 3.2f - t * 0.012f, 1 - q, alpha(body == 1 ? j == 1 ? DEEP : 0xFFB06A10 : j == 1 ? VIOLET : GOLD, on * edge));
            } m.net(RUNES_SEAL, body == 0, 2); }
        }
        for (int i = 0, n = m.some(24, 12); i < n; i++) {                          // sparks that leave the strokes
            float b = 33 + 27 * rnd(i, 21), g = (t - b) / (12 + 6 * rnd(i, 22)); if (g <= 0 || g >= 1) continue; bend(i % 5, rnd(i, 23)); float y = 0.2f + (3 + 4 * rnd(i, 24)) * ease(g);
            m.streak(SPARK, true, -qx * size + 0.4f * sin(t * 0.15f + i), y, CZ + qy * size, 0, 0.5f * (1 - g), 0, 0.09f + 0.07f * rnd(i, 25), alpha(VIOLET, 1 - g), alpha(i % 3 == 0 ? PALE : SUN, 1 - g));
        }
    }

    // ------------------------------------------------------------------ paper, and the book on the arm
    /** The book on the left arm as it lies at rest: its middle, across the lines, along the spine, off the page. */
    private static final float BX = 0.585f, BY = 1.27f, BZ = 0.70f, AX = -0.961f, AY = -0.214f, AZ = 0.172f, SX = 0.248f, SY = -0.403f, SZ = 0.881f, NX = -0.119f, NY = 0.889f, NZ = 0.440f;

    /** A cover that hinges at a place: {@code d} the way it lies from there, {@code u} the way its spine edge runs, leather towards d x u. */
    private static void board(MagicMesh m, float x, float y, float z, float dx, float dy, float dz, float ux, float uy, float uz, float scale, float gone) { thing(m, RuneboundModels.COVER, x, y, z, ux, uy, uz, dx, dy, dz, scale, 0, gone); }

    /** The place of the nib between ticks, from a row of places measured on the pose. */
    private static float nx, ny, nz;
    private static void nibAt(float[] way, float f) { int n = way.length / 3 - 1; f = Math.max(0, Math.min(n - 0.001f, f)); int i = (int) f; f -= i; nx = mix(way[i * 3], way[i * 3 + 3], f); ny = mix(way[i * 3 + 1], way[i * 3 + 4], f); nz = mix(way[i * 3 + 2], way[i * 3 + 5], f); }

    private static void gold() { FlowWet.dye(0xFF8E520E, 0xFFFFBE3C, 0xFFFFF7D8); }
    private static void ink() { FlowWet.dye(0xFF080412, 0xFF3C2580, 0xFFFFE2A6); }

    // ------------------------------------------------------------------ Underline
    private static final float[] DIPPED = {0.45f, 1.27f, 0.64f, 0.45f, 1.27f, 0.64f, 0.23f, 1.32f, 0.78f, -0.31f, 1.45f, 0.83f, -0.70f, 1.45f, 0.66f, -0.76f, 1.42f, 0.63f, -0.63f, 1.28f, 0.83f, -0.23f, 0.60f, 0.80f, -0.23f, 0.60f, 0.80f};
    private static float lineX(float f) { return 0.24f * sin(f * 5.2f + 0.4f) * smooth(f * 3); }
    private static float lineW(float f) { return (0.90f + 0.05f * sin(f * 31)) * (float) Math.pow(sin(PI * clamp(0.03f + 0.95f * (float) Math.pow(f, 0.85f))), 1.15f) + 0.03f; }

    private static void underline(MagicMesh m, float t) {
        if (t >= 34) return;
        float glow = span(t, 1.5f, 4, 5, 8); if (glow > 0) { m.halo(BX - 0.1f, BY + 0.1f, BZ, 0.05f, 0.9f, alpha(GOLD, 0.8f * glow)); m.halo(BX - 0.1f, BY + 0.1f, BZ, 0.0f, 0.4f, alpha(PALE, 0.7f * glow)); }
        gold();
        if (t > 4 && t < 12) {                                                   // the drop on the nib: it swells, hangs, sways
            nibAt(DIPPED, t - 4); float r = 0.10f * smooth((t - 4) / 2.5f) * (1 - smooth((t - 10.4f) / 1.6f));
            m.halo(nx, ny - 0.08f, nz, 0.1f, 5 * r, alpha(GOLD, 0.75f)); FlowWet.glob(m, nx + 0.03f * sin(t * 1.4f), ny - 1.1f * r, nz, 0.25f * sin(t * 1.4f), -1, 0, r, 1.1f, t, 1, 9, 1);
        }
        float run = clamp((t - 9.6f) / 2.1f), dry = smooth((t - 16.5f) / 11); if (run <= 0) return;
        run = run * run * (3 - 2 * run); int n = m.some(20, 12);
        for (int i = 0; i <= n; i++) { float f = i / (float) n * run, z = 1.0f + 15.6f * f, w = (lineW(f) + 0.13f) * (i == n && run < 1 ? 0.1f : 1); for (int k = 0; k <= 2; k++) m.node(lineX(f) + (k - 1) * w * (1 - 0.7f * smooth((t - 23) / 10)), 0.035f, z, 0.1f + 0.4f * k, f * 5, alpha(k == 1 ? 0xFF4A2C80 : 0xFF1E0F38, 1 - smooth((t - 25) / 8))); } m.net(dry < 0.98f ? MOON : RIBBON, false, 3);
        if (dry < 1) { for (int i = 0; i <= n; i++) { float f = i / (float) n * run, w = lineW(f) * (1 - dry), q = i == n ? 0.02f : 1; for (int k = 0; k <= 5; k++) { float a = PI * k / 5, c = cos(a), y = sin(a), x = lineX(f) - c * w * q * (1 + 0.05f * sin(f * 60 + k)), rise = (0.05f + 0.20f * w * (1 - smooth((t - 12) / 5) * 0.6f)) * (0.85f + 0.15f * sin(f * 22 - t * 0.8f)); m.node(x, 0.04f + rise * y, 1.0f + 15.6f * f, 0.4f, 0.4f, FlowWet.wet(m, x, 0.1f, 1.0f + 15.6f * f, -c * 0.7f, 0.35f + y, 0.25f * cos(f * 22 - t * 0.8f), 1)); } } m.net(MOON, false, 6); }
        if (dry < 0.9f) { for (int i = 0; i <= n; i++) { float f = i / (float) n * run, w = lineW(f) * (1 - dry); for (int k = 0; k < 2; k++) m.node(lineX(f) - w * (0.50f - 0.42f * k) + 0.06f * sin(f * 18 - t * 0.5f), 0.07f + (0.05f + 0.20f * w) * (0.80f + 0.18f * k), 1.0f + 15.6f * f, k, f * 3.2f - t * 0.10f, alpha(PALE, 0.95f * (1 - dry))); } m.net(STREAK, false, 2); }      // the wet shine runs along it
        if (run < 1) { float z = 1.0f + 15.6f * run; FlowWet.glob(m, lineX(run), 0.35f, z, 0, 0.1f, 1, 0.42f, 1.6f, t, 2, 12, 1); m.halo(lineX(run), 0.4f, z, -0.2f, 1.5f, alpha(GOLD, 0.8f)); }      // the point of the pen, a wave of ink before it
        for (int i = 0, c = m.some(16, 8); i < c; i++) { float f = (i + 0.5f) / c, k = (t - 9.8f - 1.9f * f) / 9; if (k <= 0 || k >= 1) continue; float side = i % 2 == 0 ? 1 : -1, x = lineX(f) + side * (lineW(f) + 1.3f * k * (0.5f + rnd(i, 2))), y = 0.1f + (3.4f + 2 * rnd(i, 3)) * k * (1 - k); FlowWet.glob(m, x, y, 1 + 15.6f * f + 1.2f * k, side, 2 - 4 * k, 1, 0.10f * (1 - 0.6f * k), 0.9f, t, i, 5, 1); }
        // the light stands up: two leaves of fine script that open away from each other like a book
        float gone = smooth((t - 24) / 9);
        for (int side = -1; side <= 1; side += 2) {
            int c = m.some(20, 12);
            for (int layer = 0; layer < 2; layer++) {                            // a veil of gold behind the lines
                for (int i = 0; i <= c; i++) for (int k = 0; k <= 2; k++) { float f = i / (float) c, g = k / 2f, up = smooth((t - 12.2f - 3 * f) / 6), h = 3.1f * up * (0.35f + 0.65f * sin(PI * clamp(0.08f + 0.86f * f))); veil(m, f, g, side, h, t, layer == 0 ? 0.5f : f * 3, layer == 0 ? 0.5f : 0.9f * g - t * 0.03f, alpha(layer == 0 ? blend(0xFF9A5A10, 0xFF3A2063, g * 1.5f) : blend(GOLD, VIOLET, g * 1.2f), (layer == 0 ? 0.75f : 0.28f) * up * (1 - g) * (1 - gone) * smooth(f * 7) * smooth((1 - f) * 7))); }
                m.net(layer == 0 ? RIBBON : STREAK, layer == 1, 3);
            }
            for (int row = 0; row < 2; row++) for (int body = 1; body >= 0; body--) {
                for (int i = 0; i <= c; i++) for (int k = 0; k < 2; k++) {
                    float f = i / (float) c, up = smooth((t - 12.4f - 3 * f - 1.3f * row) / 5), tall = 0.35f + 0.65f * sin(PI * clamp(0.08f + 0.86f * f)), g = (row + 0.06f + 0.88f * k) / 2f, out = 1 - smooth((t - 22 - 2.5f * (1 - row) - 3 * f) / 6);
                    veil(m, f, g + 0.22f * (1 - out), side, 3.1f * tall * up, t, f * 2.6f + row * 0.37f - t * 0.006f, 1 - k, alpha(body == 1 ? blend(0xFFFFC040, 0xFFA97CFF, g * 1.2f) : blend(GOLD, VIOLET, g * 1.1f), (body == 1 ? 1 : 0.45f) * up * out * smooth(f * 9) * smooth((1 - f) * 9)));
                }
                m.net(RUNES_SEAL, body == 0, 2);
            }
        }
    }
    private static void veil(MagicMesh m, float f, float g, int side, float h, float t, float tu, float tv, int c) {
        m.node(lineX(f) + side * (0.10f + 0.95f * g * g * lineW(f) + 0.35f * g) + 0.16f * g * sin(f * 11 - t * 0.22f + side), 0.12f + h * g, 1.0f + 15.6f * f, tu, tv, c);
    }

    // ------------------------------------------------------------------ Ink Blot
    /** How far the blot reaches in a direction: fingers, some long, some short. */
    private static float finger(float a) { float p = 0.5f + 0.5f * cos(a * 5 + 0.7f), q = 0.5f + 0.5f * cos(a * 9 + 2.1f + 0.8f * sin(a)); return 0.56f + 0.26f * p * p * (0.75f + 0.25f * sin(a + 1)) + 0.20f * q * q * (0.65f + 0.35f * sin(a * 2 + 2)); }

    private static void blot(MagicMesh m, float t) {
        if (t >= 52) return;
        float in = smooth(t / 1.8f) * (1 - smooth((t - 9.5f) / 2.5f)), tip = smooth((t - 2) / 3) * (1 - smooth((t - 8) / 2)); ink();
        if (in > 0) {                                                            // the inkwell on the rim of the book, and the drop that creeps down the page
            float k = 1.15f * tip, c = cos(k), s = sin(k), e = 0.52f, x = BX + SX * e + NX * 0.05f, y = BY + SY * e + NY * 0.05f, z = BZ + SZ * e + NZ * 0.05f;
            thing(m, RuneboundModels.INKWELL, x, y, z, NX * c - SX * s, NY * c - SY * s, NZ * c - SZ * s, AX, AY, AZ, 0.48f * in, 0, 0);
            float g = smooth((t - 3.4f) / 4), back = smooth((t - 8) / 3); if (g > back) {
                for (int i = 0; i < 8; i++) { float f = mix(back, g, i / 7f), q = e - 0.12f - 0.85f * f, w = 0.05f * sin(f * 9); FlowParts.X[i] = BX + SX * q + AX * w + NX * 0.07f; FlowParts.Y[i] = BY + SY * q + AY * w + NY * 0.07f; FlowParts.Z[i] = BZ + SZ * q + AZ * w + NZ * 0.07f; FlowParts.W[i] = 0.028f + 0.045f * smooth(i / 7f * 3 - 2); } FlowWet.rope(m, 8, 5, 1);
            }
        }
        m.hold(CZ);
        float swell = ease((t - 3) / 8), fall = clamp((t - 12.6f) / 3.4f), y = mix(5.6f + 0.10f * sin(t * 0.9f), 0.7f, fall * fall);
        if (t > 3 && fall < 1) {                                                 // threads of ink are drawn together out of the air; a drop as big as a barrel hangs there
            for (int i = 0; i < 7; i++) { float k = (t - 3 - 0.7f * i) / 6; if (k <= 0 || k >= 1) continue; float a = i * 2.4f + 1.3f * k; for (int j = 0; j < 9; j++) { float f = clamp(k * 1.5f - 0.5f * j / 8f), r = (2.4f + 0.5f * (i % 3)) * (1 - f) * (0.45f + 0.55f * (1 - f)), b = a + 2.4f * f; FlowParts.X[j] = cos(b) * r; FlowParts.Z[j] = CZ + sin(b) * r; FlowParts.Y[j] = y - 2.6f * (1 - f) * (1 - f) + 0.7f * (1 - f) * sin(i * 1.9f + 3 * f); FlowParts.W[j] = 0.085f * sin(PI * clamp(j / 8f * 0.92f + 0.04f)) * smooth(k * 5); } FlowWet.rope(m, 9, 5, 1); }
            float hang = smooth((t - 9) / 3) * (1 - fall);
            FlowWet.glob(m, 0, y, CZ, 0, -1, 0, 1.18f * swell, 0.15f + 0.75f * hang + 0.9f * fall, t, 3, 18, 1); m.halo(0, y, CZ, 1.3f, 2.6f * swell, alpha(VIOLET, 0.55f));
            m.sign(SOFT, false, 0, 0.04f, CZ, 0, 1, 0, 1.2f + 1.4f * fall, 0, alpha(INK, swell * (0.35f + 0.5f * fall)));
        }
        float e = t - 16; if (e > 0) {
            float open = ease(e / 7), dry = smooth((e - 16) / 7), curl = clamp((e - 21) / 14), R = 5.0f * (0.25f + 0.75f * open) * (1 - 0.9f * curl * curl); int n = m.some(38, 24);
            m.sign(SOFT, false, 0, 0.03f, CZ, 0, 1, 0, 5.4f * open, 0, alpha(INK, 0.55f * (1 - curl)));
            if (curl < 1) for (int skin = 0; skin < 2; skin++) {
                if (skin == 1 && curl <= 0) break;                                // the under side is seen only when its edge comes up
                for (int r = 0; r <= 4; r++) for (int i = 0; i <= n; i++) {
                    float a = TAU * (i % n) / n, q = r == 0 ? 0 : r == 1 ? 0.42f : r == 2 ? 0.74f : r == 3 ? 0.93f : 1, o = finger(a) * R * q * (1 - 0.35f * curl * q), wave = 0.05f * sin(q * 12 - t * 0.7f) * (1 - open * 0.6f) * (1 - dry), lift = curl * 1.9f * q * q * q * (0.6f + 0.4f * sin(a * 5 + 1)), h = (r == 4 ? 0.02f : 0.07f + 0.10f * (1 - dry) * (r == 3 ? 1.3f : 1)) + wave + lift - (skin == 1 ? 0.04f : 0), c = cos(a), s = sin(a), slope = r >= 3 ? 1.1f : 0.10f;
                    int wet = FlowWet.wet(m, c * o, h, CZ + s * o, c * slope * (skin == 1 ? 1 : 1 - 2 * curl) + 0.3f * wave * 8 * c, skin == 1 ? -0.4f : 1, s * slope + 0.3f * wave * 8 * s, 1), flat = blend(0xFF33215C, r == 4 ? GOLD : 0xFF6B4FA0, r == 4 ? 0.75f : 0.35f + 0.3f * sin(a * 9 + r * 2));
                    m.node(c * o, h, CZ + s * o, 0.4f, 0.4f, blend(wet, flat, dry * 0.9f) | 0xFF000000);
                }
                m.net(MOON, false, n + 1);
            }
            ink(); splash(m, e / 9.5f);
            for (int k = 0, c = m.some(5, 4); k < c; k++) {                        // it climbs: tongues of ink that feel their way up what stands there
                float up = smooth((e - 5 - 0.7f * k) / 6) * (1 - smooth((e - 14 - 0.5f * k) / 7)); if (up < 0.03f) continue; float a = k * TAU / c + 0.5f, r = 1.0f + 0.55f * (k % 3), tall = (2.1f + 0.9f * rnd(k, 1)) * up;
                for (int j = 0; j < 11; j++) { float f = j / 10f, way = k % 2 == 0 ? 1 : -1, roll = 2.9f * f * f, b = a + way * (0.35f * f + 0.26f * sin(roll) * f + 0.07f * sin(f * 5 - t * 0.3f + k)), q = r + (1 - f) * (1 - f) * 0.55f - 0.30f * f; FlowParts.X[j] = cos(b) * q; FlowParts.Z[j] = CZ + sin(b) * q; FlowParts.Y[j] = 0.02f + tall * (float) Math.sqrt(f) * (0.62f + 0.38f * f) - 0.55f * up * f * f * (1 - cos(roll)) * 0.5f; FlowParts.W[j] = (0.30f * (1 - f) * (1 - f) * (1 - f) + 0.13f * (1 - 0.72f * f)) * smooth(up * 3); } FlowWet.rope(m, 11, 5, 1);
            }
            for (int i = 0, c = m.some(12, 6); i < c && curl > 0; i++) { float k = clamp((e - 21 - 8 * rnd(i, 1)) / 7), a = i * 2.4f, q = finger(a) * R * (0.8f + 0.5f * k); if (k <= 0 || k >= 1) continue; float h = 0.4f + 2.4f * k, w = 0.20f * (1 - k * k); spin(m, cos(a) * q, h, CZ + sin(a) * q, w, t * 0.35f + i, i % 3 == 0 ? GOLD : 0xFF4A3480); }      // flakes of the dry ink
        }
        m.hold(-1);
    }
    /** The crown the drop throws up: a wall with round lobes that leans out and thins, a bead on every lobe that lets go and falls. */
    private static void splash(MagicMesh m, float e) {
        if (e <= 0 || e >= 1) return; int teeth = 9, n = m.some(45, 27), rows = 4; float up = 2.7f * sin(PI * clamp(e * 0.98f + 0.05f)), r = 1.0f + 2.5f * ease(e * 1.3f), hold = 1 - smooth((e - 0.75f) / 0.25f);
        for (int i = 0; i <= rows; i++) for (int k = 0; k <= n; k++) {
            float f = i / (float) rows, a = TAU * (k % n) / n, lobe = (float) Math.sqrt(0.5f + 0.5f * cos(a * teeth)), h = up * f * (0.34f + 0.50f * lobe + 0.16f * sin(a * 2 + 1)), o = r * (1 - 0.30f * (1 - f) * (1 - f)) + 0.65f * f * f * up * 0.4f, c = cos(a), s = sin(a), x = c * o, z = CZ + s * o, nx = c, ny = -0.35f - 0.4f * f, nz = s;
            if (nx * (m.eye(0) - x) + ny * (m.eye(1) - h) + nz * (m.eye(2) - z) < 0) { nx = -nx; ny = -ny; nz = -nz; }
            float side = -0.7f * sin(a * teeth) * f; m.node(x, 0.05f + h * hold, z, 0.4f, 0.4f, FlowWet.wet(m, x, h, z, nx - s * side, ny + 0.2f, nz + c * side, 1));
        }
        m.net(MOON, false, n + 1);
        for (int i = 0; i < teeth; i++) { float a = TAU * i / teeth, c = cos(a), s = sin(a), k = clamp((e - 0.30f - 0.10f * rnd(i, 3)) / 0.62f), o = r + 0.26f * up + 2.0f * k * (0.6f + 0.6f * rnd(i, 4)), h = up * (0.84f + 0.16f * sin(a * 2 + 1)) * (1 - k) + (0.5f + rnd(i, 5)) * 3.4f * k * (1 - k) + 0.1f; FlowWet.glob(m, c * o, h, CZ + s * o, c, 1.6f - 4 * k, s, (0.20f + 0.10f * rnd(i, 6)) * smooth(e * 6) * (1 - smooth((k - 0.85f) / 0.15f)), 0.8f, i, i, 6, 1); }
    }
    /** A small stiff flake that tumbles. */
    private static void spin(MagicMesh m, float x, float y, float z, float w, float a, int c) {
        float cx = cos(a), sx = sin(a), cy = cos(a * 0.7f), sy = sin(a * 0.7f), ux = cx * w, uy = sx * w * cy, uz = sx * w * sy, vx = -sx * w * 0.8f, vy = cx * w * 0.8f * cy, vz = cx * w * 0.8f * sy, k = 0.75f + 0.25f * cx; int q = blend(0xFF120A28, c, k);
        m.node(x - ux, y - uy, z - uz, 0.4f, 0.4f, q); m.node(x - vx, y - vy, z - vz, 0.4f, 0.4f, q); m.node(x + vx, y + vy, z + vz, 0.4f, 0.4f, c); m.node(x + ux * 0.7f, y + uy * 0.7f, z + uz * 0.7f, 0.4f, 0.4f, c); m.net(MOON, false, 2);
    }

    // ------------------------------------------------------------------ Bookmark
    /** How far the caster has gone, as the game moves them. */
    private static float ran(float t) { float u = 1 - clamp((t - 7) / 9); return 8.6f * (1 - u * u); }

    /** A page as tall as a door that stands on the ground; it hinges at its outer edge. {@code up} how far it is unrolled, {@code open} the angle of its leaf, 0 = shut. */
    private static void door(MagicMesh m, float z, int side, float up, float open, float t, float left, int face) {
        if (up <= 0.02f || left <= 0) return; int rows = m.some(7, 5), cols = m.some(5, 3); float tall = 3.3f, wide = 1.75f, c = cos(open), s = sin(open);
        for (int r = 0; r <= rows; r++) for (int i = 0; i <= cols; i++) {
            float g = r / (float) rows, f = i / (float) cols, h = g * up, bow = 0.28f * sin(PI * f) + 0.05f * sin(g * 5 - t * 0.35f + side), roll = Math.max(0, g - 0.55f) * (1 - up) * 4.0f, d = wide * f, y = 0.03f + tall * h * (1 - 0.3f * roll * roll), out = bow + 0.8f * roll * roll;
            float x = side * (wide + 0.02f - d * c - out * s * 0.6f), w = z + d * s * face - out * face * (0.4f + 0.6f * c);
            m.node(x, y, w, u(WRITTEN, side > 0 ? 1 - f : f), v(WRITTEN, 1 - g), alpha(lit(blend(PAPER, 0xFFC7AC78, 0.45f * f * f + 0.2f * (1 - g)), side * s * 0.7f + (f - 0.5f) * side, 0.1f, -face * c), left));
        }
        m.net(KIT, false, cols + 1);
    }

    private static void bookmark(MagicMesh m, float t) {
        if (t >= 30) return;
        float d = ran(t);
        if (t > 0.3f && t < 4.5f) {                                              // a leaf of their own book is turned
            float k = smooth((t - 0.5f) / 3.2f), gone = smooth((t - 3.6f) / 0.8f), a = PI * k;
            for (int r = 0; r <= 1; r++) for (int i = 0; i <= 5; i++) { float f = i / 5f, b = a + 0.9f * sin(PI * k) * (0.5f - f), q = 0.74f * f, c = -cos(b), s = sin(b), e = (r - 0.5f) * 1.12f; m.node(BX - AX * -c * -q + SX * e + NX * (s * q + 0.09f), BY - AY * -c * -q + SY * e + NY * (s * q + 0.09f), BZ - AZ * -c * -q + SZ * e + NZ * (s * q + 0.09f), u(WRITTEN, f), v(WRITTEN, r), alpha(lit(PAPER, NX, NY, NZ), smooth(t * 2) * (1 - gone))); } m.net(KIT, false, 6);
        }
        float up = ease((t - 1.8f) / 4.2f), part = 0.42f * smooth((t - 4.6f) / 2.4f) + 0.95f * span(t, 6, 8.4f, 9, 13), sink = smooth((t - 15) / 7);
        if (t < 23) for (int s = -1; s <= 1; s += 2) door(m, 1.75f - d, s, up, part, t, 1 - sink, 1);
        float up2 = ease((t - 5.4f) / 3), part2 = 1.75f * smooth((t - 7.9f) / 3.8f), end = smooth((t - 21) / 8);
        for (int s = -1; s <= 1; s += 2) door(m, 7.4f - d, s, up2, part2, t + 9, 1 - end, 1);
        float light = span(t, 4, 7, 9, 13); if (light > 0) for (int i = 0; i < 2; i++) { int c = 4; for (int r = 0; r <= 4; r++) for (int k = 0; k <= c; k++) { float f = k / (float) c - 0.5f, g = r / 4f; m.node(f * (0.7f + 0.8f * light) * (1 + 0.5f * i), 0.05f + 3.0f * g * up, 1.85f + 0.12f * i - d, 0.5f + f, 0.05f + 0.9f * g, alpha(i == 0 ? PALE : GOLD, 0.5f * light * (1 - 2 * Math.abs(f)) * (1 - 0.6f * g))); } m.net(STREAK, true, c + 1); }      // light in the gap
        float hit = t - 7; if (hit > 0 && hit < 9) for (int i = 0, n = m.some(10, 5); i < n; i++) { float k = clamp(hit / (6 + 3 * rnd(i, 1))), a = PI * (i + 0.5f) / n; puff(m, cos(a) * (0.7f + 1.5f * ease(k)), 0.25f + 0.3f * rnd(i, 2) + 0.5f * k, 1.4f - d * 0.6f, 0.55f, k, i, 0.75f); }
        // the silk: it is pulled in between the pages, past them, and they go with it
        float pull = smooth((t - 4.6f) / 3.4f), tail = smooth((t - 12) / 11), head = mix(-1.0f, 2.7f, pull) - 0.9f * smooth((t - 15) / 6), far = Math.min(8.0f, 2.2f + d) * (1 - tail) + 0.4f; if (t > 4.6f && t < 29) {
            int n = m.some(26, 14); float gone = 1 - smooth((t - 23) / 5);
            for (int i = 0; i <= n; i++) {
                float f = i / (float) n, z = head - far * f, calm = 0.35f + 0.65f * smooth(f * 2.5f), side = beside(z) + 0.22f * sin(f * 5.5f - t * 0.42f) * calm, y = 1.28f + 0.36f * sin(f * 4.2f + 1 - t * 0.30f) * calm - 0.5f * smooth((t - 14) / 9) * f, a = 0.55f * sin(f * 6.5f - t * 0.33f), w = 0.36f * (0.7f + 0.3f * smooth(f * 5)), c = cos(a) * w, s = sin(a) * w;
                for (int k = -1; k <= 1; k++) m.node(side + s * k - 0.05f * (1 - k * k), y + c * k, z, u(SILKS, 0.5f + 0.5f * k), v(SILKS, 0) + SILKS[3] * tri(f * far * 0.36f), alpha(lit(blend(PAPER, 0xFF7A68A8, 0.35f + 0.35f * sin(f * 13 - t * 0.66f)), c, s, 0), gone));
            }
            m.net(KIT, false, 3);
            float sway = 0.35f * sin(t * 0.5f), x = beside(head) + 0.22f * sin(-t * 0.42f) * 0.35f, y = 1.28f + 0.36f * sin(1 - t * 0.30f) * 0.35f;
            thing(m, RuneboundModels.TASSEL, x, y, head + 0.95f, 0.15f * sway, 0.25f * sway, -1, 1, 0, 0.15f * sway, 0.95f * smooth((t - 4.6f) / 1.5f), 0, 1 - gone);
        }
        for (int i = 0, n = m.some(12, 6); i < n; i++) { float b = 7 + 8 * i / (float) n, k = (t - b) / 9; if (k <= 0 || k >= 1) continue; letter(m, (rnd(i, 1) - 0.5f) * 2.2f, 0.5f + 1.7f * rnd(i, 2) + 0.7f * k, ran(b) - d - 0.6f, 0.16f * (1 - 0.5f * k), i, 0.5f * sin(i + t * 0.1f), alpha(i % 3 == 0 ? VIOLET : GOLD, smooth(k * 5) * (1 - k))); }
    }
    /** The silk runs down the middle of the gap, and past the caster at their right hand. */
    private static float beside(float z) { return -0.70f * (float) Math.exp(-0.9f * z * z); }
    private static float tri(float x) { x = frac(x) * 2; return x > 1 ? 2 - x : x; }

    /** One small letter out of the band of script, upright, turned to you. */
    private static final float[] LOOK = new float[10];
    private static void letter(MagicMesh m, float x, float y, float z, float half, int which, float turn, int c) {
        if (c >>> 24 < 4) return; m.facing(x, y, z, LOOK); float a = (16.5f + 31.4f * (which % 5)) / 512f, co = cos(turn) * half, si = sin(turn) * half; int edge = alpha(0xFF3A2063, (c >>> 24) / 255f);
        for (int l = 0; l < 2; l++) { float g = l == 0 ? 1.18f : 1; for (int k = 0; k < 4; k++) { float r = (k % 2 == 0 ? -g : g) * 0.72f, u = (k < 2 ? g : -g), p = r * co - u * si, q = r * si + u * co; m.node(x + LOOK[3] * p + LOOK[6] * q + LOOK[0] * 0.03f * l, y + LOOK[4] * p + LOOK[7] * q + LOOK[1] * 0.03f * l, z + LOOK[5] * p + LOOK[8] * q + LOOK[2] * 0.03f * l, a + (k % 2 - 0.5f) * 0.048f, k < 2 ? 0.23f : 0.79f, l == 0 ? edge : c); } m.net(RUNES_SEAL, false, 2); }
    }

    // ------------------------------------------------------------------ In Brackets
    private static final float[] FOES = {0, 7, 3.2f, 9, -3, 10}, WROTE_AIR = {-0.50f, 1.43f, 1.01f, -0.45f, 1.54f, 1.00f, -0.41f, 1.65f, 0.98f, -0.45f, 1.59f, 1.00f, -0.49f, 1.53f, 1.00f, -0.45f, 1.45f, 1.02f, -0.40f, 1.37f, 1.03f, -0.35f, 1.53f, 1.03f, -0.28f, 1.68f, 0.99f, -0.24f, 1.62f, 1.01f, -0.19f, 1.57f, 1.02f, -0.21f, 1.51f, 1.03f, -0.22f, 1.46f, 1.04f, -0.26f, 1.42f, 1.05f, -0.30f, 1.38f, 1.04f};

    private static void brackets(MagicMesh m, float t) {
        if (t >= 38) return;
        if (t < 11.5f) for (int s = 0; s < 2; s++) {                             // two small curved strokes stand in the air before them
            float from = s == 0 ? 1.4f : 4.9f, done = clamp((t - from) / 2.9f), fly = smooth((t - 8.6f) / 2.6f), left = 1 - smooth((t - 9.4f) / 2); if (done <= 0) continue; int n = m.some(10, 6), way = s == 0 ? 1 : -1;
            for (int pass = 0; pass < 3; pass++) { for (int i = 0; i <= n; i++) { float f = i / (float) n * done, a = (f - 0.5f) * 2.2f, w = (0.010f + 0.026f * sin(PI * clamp(f * 0.94f + 0.03f))) * (pass == 0 ? 1.6f : pass == 1 ? 1 : 1.5f), big = 1 + 1.6f * fly, r = 0.36f * big, x = (s == 0 ? -0.24f : -0.44f) + way * (cos(a) * (r + w)) + way * 0.35f * fly, q = way * (r - w) * cos(a), y = 1.53f - sin(a) * r * 0.92f, z = 1.12f + 1.6f * fly + (m.eye(2) > 1.12f ? 0.03f : -0.03f) * pass; int c = alpha(pass == 0 ? 0xFF3A2063 : pass == 1 ? SUN : GOLD, left * (pass == 2 ? 0.75f : 1)); m.node(x, y, z, 0.1f, f, c); m.node((s == 0 ? -0.24f : -0.44f) + q + way * 0.35f * fly, y, z, 0.9f, f, c); } m.net(pass == 2 ? RIBBON : MOON, pass == 2, 2); }
            if (done < 1) { nibAt(WROTE_AIR, (t - 1) * 2); m.sprite(SPARK, true, nx, ny, nz + 0.05f, 0.22f, t, PALE); }
        }
        int n = m.places < 0 ? FOES.length / 2 : Math.max(0, Math.min(4, m.places)); boolean none = n == 0; if (none) n = 1;
        for (int i = 0; i < n; i++) {
            float x = none ? 0 : m.places < 0 ? FOES[i * 2] : m.place[i * 3], y = none || m.places < 0 ? 0 : m.place[i * 3 + 1], z = none ? 7 : m.places < 0 ? FOES[i * 2 + 1] : m.place[i * 3 + 2], l = Math.max(0.5f, (float) Math.sqrt(x * x + z * z)), rx = z / l, rz = -x / l, late = 0.35f * i;
            float grow = ease((t - 7.6f - late) / 2.6f), far = mix(1.55f, 2.35f, smooth((t - 9.4f - late) / 2.2f)), shut = clamp((t - 11.7f) / 1.3f), e = t - 13, gone = smooth((t - 25 - 0.8f * i) / 9); if (grow <= 0 || gone >= 1) continue;
            far = mix(far, 0.88f, shut * shut) + (e > 0 ? 0.42f * (float) Math.exp(-e * 0.55f) * Math.abs(sin(e * 1.05f)) + 0.012f * sin(t * 2.3f) * (1 - smooth(e / 12)) : 0) + 0.75f * smooth(gone * 1.4f);
            for (int s = -1; s <= 1; s += 2) { float tilt = 0.05f * s * (1 - shut) * sin(t * 0.3f + i) + 0.30f * s * gone; thing(m, RuneboundModels.BRACE, x + rx * far * -s, y + 0.02f + 0.25f * (1 - shut) + 0.9f * gone * gone, z + rz * far * -s, rx * tilt, 1, rz * tilt, rx * s, 0, rz * s, grow * (1 - gone * gone), 0.55f * (1 - grow) + 0.35f * span(t, 12.8f, 13, 13.4f, 17) + 0.65f * gone, 0); if (gone > 0) { m.halo(x - rx * far * s, y + 1.5f, z - rz * far * s, 0.5f, 1.5f * (1 - gone), alpha(VIOLET, 0.7f * sin(PI * gone))); for (int j = 0; j < 4; j++) { float g = clamp(gone * 1.5f - 0.12f * j); if (g > 0 && g < 1) letter(m, x - rx * (far + 0.25f * sin(j * 2.1f)) * s, y + 0.5f + 0.65f * j * (1 - gone) + 1.1f * g, z - rz * (far + 0.25f * sin(j * 2.1f)) * s, 0.19f * (1 - 0.4f * g), j + 5 + s, 0.8f * sin(j + g * 2), alpha(j % 2 == 0 ? SUN : VIOLET, sin(PI * g))); } } }
            if (t < 13) m.sign(SOFT, false, x, y + 0.04f, z, 0, 1, 0, 1.7f * grow, 0, alpha(INK, 0.6f * grow));
            if (e > 0) {
                float k = clamp(e / 7); if (k < 1) { m.light(x, y + 1.5f, z, 1.7f * smooth(k * 8) * (1 - k), SUN, 0.65f * (1 - k)); for (int s = -1; s <= 1; s += 2) m.sprite(SPARK, true, x, y + 1.5f + s * (1.2f + 0.5f * ease(k)), z, 0.8f * (1 - k), 0.3f, alpha(PALE, 1 - k)); }
                for (int j = 0, c = m.some(10, 5); j < c; j++) { float g = clamp((e - 0.6f * rnd(j, 1)) / (11 + 6 * rnd(j, 2))); if (g <= 0 || g >= 1) continue; float a = TAU * j / c + i, o = 0.3f + 2.1f * ease(g) * (0.6f + 0.5f * rnd(j, 3)), h = 1.5f + 1.5f * sin(a) * ease(g) + 0.9f * g * g; letter(m, x + rx * cos(a) * o, y + h, z + rz * cos(a) * o - 0.35f * (j % 2), 0.20f * (1 - 0.4f * g), j + i * 3, 1.2f * sin(j * 2.3f) * g, alpha(j % 3 == 0 ? VIOLET : j % 3 == 1 ? SUN : PALE, smooth(g * 8) * (1 - g * g))); }
            }
        }
    }

    // ------------------------------------------------------------------ Dust Jacket
    private static final float JZ = -1.05f, JX = 1.30f, JS = 0.95f;

    private static void jacket(MagicMesh m, float t) {
        if (t >= 50) return;
        if (t > 0.5f && t < 48.5f) {                                             // their own book, which is hidden meanwhile: clapped shut, held shut, opened again at the end
            float k = t < 20 ? clamp((t - 2.4f) / 2.2f) : 1 - smooth((t - 43) / 4.5f), a = PI * (1 - k * k), c = cos(a), s = sin(a), mid = 0.36f * (1 - smooth(a / PI)), hx = BX - AX * mid, hy = BY - AY * mid, hz = BZ - AZ * mid, sc = 0.262f, h = 0.55f, fat = 0.055f;
            float qx = AX * c + NX * s, qy = AY * c + NY * s, qz = AZ * c + NZ * s;
            board(m, hx - NX * fat + SX * h, hy - NY * fat + SY * h, hz - NZ * fat + SZ * h, AX, AY, AZ, -SX, -SY, -SZ, sc, 0);
            board(m, hx + NX * fat * (1 + c) * 0.5f - SX * h, hy + NY * fat * (1 + c) * 0.5f - SY * h, hz + NZ * fat * (1 + c) * 0.5f - SZ * h, qx, qy, qz, SX, SY, SZ, sc, 0);
            for (int p = 0; p < 2; p++) { float dx = p == 0 ? AX : qx, dy = p == 0 ? AY : qy, dz = p == 0 ? AZ : qz, ux = p == 0 ? NX : AX * s - NX * c, uy = p == 0 ? NY : AY * s - NY * c, uz = p == 0 ? NZ : AZ * s - NZ * c; for (int r = 0; r < 2; r++) for (int i = 0; i <= 3; i++) { float f = i / 3f, q = 0.72f * f, up = 0.02f + 0.05f * sin(PI * (0.15f + 0.8f * f)), e = (r - 0.5f) * 1.0f; m.node(hx + dx * q + ux * up + SX * e, hy + dy * q + uy * up + SY * e, hz + dz * q + uz * up + SZ * e, u(WRITTEN, f), v(WRITTEN, r), lit(PAPER, NX, NY, NZ)); } m.net(KIT, false, 4); }
            for (int i = 0, n = m.some(14, 7); i < n; i++) { float g = (t - 4.5f - 0.3f * rnd(i, 1)) / (8 + 5 * rnd(i, 2)), b = TAU * i / n, o = 0.35f + 1.5f * ease(g) * (0.6f + 0.6f * rnd(i, 4)); puff(m, hx + AX * 0.35f + cos(b) * o, hy + 0.05f + 0.6f * g * rnd(i, 3), hz + sin(b) * o * 0.9f, 0.40f, g, i, 0.85f); }
        }
        float rise = ease((t - 6) / 3.6f), shut = smooth((t - 9.2f) / 2.2f) * 0.55f + 0.45f * clamp((t - 11.2f) / 1.8f), jolt = t > 13 ? 0.07f * (float) Math.exp(-(t - 13) * 0.5f) * cos((t - 13) * 1.7f) : 0, over = clamp((t - 40.5f) / 5.5f), gone = smooth((t - 46) / 3.8f);
        if (rise > 0 && gone < 1) {
            float yaw = mix(1.75f, -0.14f + jolt, shut) + 0.9f * smooth(over * 1.6f), tip = 1.5f * over * over * over, y = -4.0f * JS * (1 - rise);
            float back = 1.45f * over * over * over, cb = cos(back), sb = sin(back), keep = 1 - gone;                    // the back of the book: one broad round of leather with five raised bands, parchment inside
            for (int skin = 0; skin < 2; skin++) { for (int i = 0; i <= 8; i++) for (int r = 0; r < 2; r++) { float b = PI * i / 8, ox = -cos(b) * (JX + 0.05f - 0.09f * skin), oz = -sin(b) * (0.62f - 0.09f * skin), h = r * 4 * JS; m.node(ox, y + h * cb - (-oz) * sb, JZ + oz * cb - h * sb, skin == 0 ? (1 + 46 * i / 8f) / 128f : u(BLANK, i / 8f), skin == 0 ? (63 - 62 * r) / 128f : v(BLANK, 1 - r), alpha(lit(skin == 0 ? PAPER : 0xFFD8C090, ox * (1 - 2 * skin), 0.2f, oz * (1 - 2 * skin)), keep)); } m.net(KIT, false, 2); }
            for (int j = 0; j < 5; j++) { float mid = (0.10f + 0.95f * j) * JS; for (int i = 0; i <= 8; i++) for (int r = 0; r < 4; r++) { float b = PI * i / 8, fatter = r == 0 || r == 3 ? 0.02f : 0.13f, ox = -cos(b) * (JX + 0.05f + fatter), oz = -sin(b) * (0.62f + fatter), h = mid + (r - 1.5f) * 0.085f; m.node(ox, y + h * cb + oz * sb, JZ + oz * cb - h * sb, (96.5f + 31 * tri(i / 8f)) / 128f, (17 + 14 * r / 3f) / 128f, alpha(lit(PAPER, ox, r < 2 ? -0.5f : 1.2f, oz * 1.6f), keep)); } m.net(KIT, false, 4); }
            for (int s = -1; s <= 1; s += 2) {
                float dx = s * sin(yaw), dz = cos(yaw), ox = s * cos(yaw), oz = -sin(yaw), ct = cos(tip), st = sin(tip);                   // d: away from the hinge, o: outwards. The cover topples outwards at the end
                float ux = ox * st, uy = ct, uz = oz * st, px = s * JX, pz = JZ;
                if (s < 0) thing(m, RuneboundModels.COVER, px, y, pz, ux, uy, uz, dx, 0, dz, JS, 0, gone); else thing(m, RuneboundModels.COVER, px + ux * 4 * JS, y + uy * 4 * JS, pz + uz * 4 * JS, -ux, -uy, -uz, dx, 0, dz, JS, 0, gone);
                float fold = smooth((t - 10.8f) / 2.2f) * (1 - smooth(over * 2.5f)), left = rise * (1 - gone); int n = 4;                      // the flaps of the jacket, folded in round the fore edge
                for (int r = 0; r <= 4; r++) for (int i = 0; i <= n; i++) { float f = i / (float) n, a = fold * 1.35f * smooth(f * 3), q = 3 * JS + 0.02f, g = 0.86f * f, e = q + g * cos(a) * 0.9f - 0.10f, in = -(0.02f + g * sin(a)), h = 0.10f + 3.6f * r / 4f; m.node(px + dx * e + ox * ct * in + ux * h, y + uy * h - st * in, pz + dz * e + oz * ct * in + uz * h, u(WRITTEN, s > 0 ? 1 - f : f), v(WRITTEN, 1 - r / 4f), alpha(lit(blend(PAPER, 0xFFB99C66, 0.35f * f), ox, 0, 1), left)); } m.net(KIT, false, n + 1);
            }
            float front = JZ + 3 * JS * cos(0.14f) + 0.16f, on = ease((t - 11.6f) / 1.4f), off = clamp((t - 40) / 6);
            if (on > 0 && off < 1) thing(m, RuneboundModels.CLASP, 0.9f * off, 1.0f - 2.2f * off * off + 1.2f * off, front + 1.6f * (1 - on) + 1.3f * off, 0.9f * off, 1, 0.6f * off, 1, -0.9f * off, 0, 1.15f, 0.6f * span(t, 12.8f, 13.2f, 13.5f, 18), smooth((off - 0.5f) * 2));
            float e = t - 13; if (e > 0 && e < 9) { m.halo(0, 2.1f, front + 0.3f, -0.1f, 1.5f * smooth(e * 2) * (1 - e / 9), alpha(SUN, 0.9f * (1 - e / 9))); m.sprite(SPARK, true, 0, 2.1f, front + 0.35f, 0.9f * (1 - e / 9), 0.4f, alpha(PALE, 1 - e / 9)); }
            for (int i = 0, n = m.some(18, 9); i < n; i++) { float a = TAU * i / n, g = (t - 6.4f - 1.5f * rnd(i, 1)) / 10, k = (t - 45.2f) / 4.7f; puff(m, sin(a) * (1.9f + 0.9f * g), 0.25f + 0.5f * g, 0.2f + cos(a) * (1.9f + 0.9f * g), 0.7f, g, i, 0.7f); if (k > 0) puff(m, sin(a) * (2.6f + 1.5f * k), 0.2f + 0.5f * k, cos(a) * (2.4f + 1.5f * k), 0.9f, k, i + 40, 0.8f); }
            float calm = span(t, 14, 19, 36, 41); if (calm > 0) for (int i = 0, n = m.some(9, 4); i < n; i++) { float k = frac(t * 0.03f + rnd(i, 7)), a = i * 2.4f; letter(m, 0.75f * sin(a), 1.2f + 3.6f * k, 0.3f + 0.7f * cos(a), 0.13f, i, 0.3f * sin(t * 0.1f + i), alpha(GOLD, calm * smooth(k * 5) * (1 - k))); }      // letters rise out of the shut book
        }
    }

    // ------------------------------------------------------------------ Pop-Up Chapter
    private static final float PW = 4.05f, PH = 5.4f, PS = 1.35f, FAT = 0.30f;
    private static final float[] PART = {0, -1.75f, 1.02f, 0, -2.55f, -1.35f, 1.12f, 0.6f, 2.55f, -1.35f, 1.12f, 0.6f, 0, 0.85f, 1.42f, 1.2f, -2.35f, 1.55f, 1.32f, 1.8f, 2.35f, 1.55f, 1.32f, 1.8f};      // x, z, scale, how late: gate house, front towers, keep, back towers

    private static void chapter(MagicMesh m, float t) {
        if (t >= 56) return;
        m.hold(CZ);
        float down = clamp((t - 2.6f) / 4.4f), open = smooth((t - 13.2f) / 4.2f) * (1 - clamp((t - 43.4f) / 2.6f) * clamp((t - 43.4f) / 2.6f)), a = PI * open, gone = smooth((t - 47.5f) / 8), drop = 7.0f * (1 - down * down), thud = t > 7 ? 0.10f * (float) Math.exp(-(t - 7) * 0.7f) * Math.abs(sin((t - 7) * 1.5f)) : 0, in = smooth((t - 1) / 2.5f), y = 0.10f + drop + thud, mid = 0.5f * PW * (1 - open), sc = PS * in, c = cos(a), s = sin(a);
        if (in <= 0) { m.hold(-1); return; }
        // it lies with its gutter along the way; +x is the half that stays, the other one is thrown over. Shut, the book is centred on the spot
        float hx = -mid, fat = FAT * in, w = PW * in, h = PH * in * 0.5f; m.sign(SOFT, false, 0, 0.03f, CZ, 0, 1, 0, (2.8f + 2.6f * open) * in * (0.4f + 0.6f * down), 0, alpha(INK, 0.75f * down * (1 - gone)));
        board(m, hx, y, CZ - h, 1, 0, 0, 0, 0, 1, sc, gone);
        float lift = 2 * fat * (1 + c) * 0.5f + 0.06f, dx = c, dy = s; board(m, hx, y + lift, CZ + h, dx, dy, 0, 0, 0, -1, sc, gone);
        thingSpine(m, hx, y + fat * (1 - open), h, a, sc, open, gone);
        for (int p = 0; p < 2; p++) {                                            // the two halves of its pages: they swell from the gutter, thick at the fore edge
            float ex = p == 0 ? 1 : dx, ey = p == 0 ? 0 : dy, ux = p == 0 ? 0 : dy, uy = p == 0 ? 1 : -dx, by = p == 0 ? 0.11f : lift; int n = m.some(7, 5);
            for (int r = 0; r <= 1; r++) for (int i = 0; i <= n; i++) { float f = i / (float) n, up = fat * (float) Math.pow(clamp(f * 5), 0.5f) * (0.92f + 0.10f * sin(PI * f)) + (p == 0 ? 0 : 0.11f), q = w * 0.95f * f; m.node(hx + ex * q + ux * up, y + by + ey * q + uy * up, CZ - (r - 0.5f) * 2 * h * 0.95f, u(WRITTEN, p == 0 ? 1 - f : f), v(WRITTEN, 1 - r), alpha(lit(blend(PAPER, 0xFFC4A772, 0.8f * (1 - clamp(f * 4))), ux, uy, 0), 1 - gone)); } m.net(KIT, false, n + 1);
            for (int e = -1; e <= 1; e += 2) { for (int i = 0; i <= n; i++) for (int r = 0; r < 2; r++) { float f = i / (float) n, up = r * fat * (float) Math.pow(clamp(f * 5), 0.5f) * (0.92f + 0.10f * sin(PI * f)) + (p == 0 ? 0 : 0.11f), q = w * 0.95f * f; m.node(hx + ex * q + ux * up, y + by + ey * q + uy * up, CZ + e * h * 0.95f, (112.5f + 15 * f) / 128f, (33 + 14 * r) / 128f, alpha(0xFFE2D6BC, 1 - gone)); } m.net(KIT, false, 2); }
            for (int i = 0; i < 2; i++) for (int r = 0; r < 2; r++) { float up = r * fat * 0.92f + (p == 0 ? 0 : 0.11f), q = w * 0.95f; m.node(hx + ex * q + ux * up, y + by + ey * q + uy * up, CZ + (i - 0.5f) * 2 * h * 0.95f, (112.5f + 15 * i) / 128f, (33 + 14 * r) / 128f, alpha(0xFFF2E6CC, 1 - gone)); } m.net(KIT, false, 2);
        }
        for (int i = 0, n = m.some(20, 10); i < n; i++) { float b = TAU * i / n, bx = cos(b), bz = sin(b), k = (t - 7) / 9, k2 = (t - 46) / 9, l = 1 / Math.max(Math.abs(bx) / 2.3f, Math.abs(bz) / 3.0f); puff(m, bx * (l + 1.5f * ease(k)), 0.25f + 0.5f * k, CZ + bz * (l + 1.5f * ease(k)), 0.85f, k, i, 0.8f); puff(m, bx * (l + 1.9f * ease(k2)), 0.4f + 0.8f * k2, CZ + bz * (l + 1.9f * ease(k2)), 1.0f, k2, i + 30, 0.9f); }
        float floor = y + 0.11f + fat * 0.9f, e = t - 15.6f;
        if (e > 0 && t < 45) {
            for (int i = 0; i < 6; i++) {                                       // every piece folds up out of the page round its own foot, flies past upright and springs back
                float x = PART[i * 4], z = PART[i * 4 + 1], k = clamp((e - 0.6f * PART[i * 4 + 3]) / 2.6f), back = clamp((t - 41.5f - 0.35f * (5 - i) * 0.5f) / 2.6f), up = back > 0 ? 1 - back * back : k < 1 ? k * k * (1 + 0.22f * k) / 1.0f : 1 + 0.22f * (float) Math.exp(-(e - 0.6f * PART[i * 4 + 3] - 2.6f) * 0.45f) * cos((e - 0.6f * PART[i * 4 + 3] - 2.6f) * 0.9f); if (k <= 0 || up <= 0.02f) continue;
                float g = 1.5708f * up, ps = PART[i * 4 + 2], side = x == 0 ? 0 : Math.signum(x), lean = 0.5f * (1 - Math.min(1, up)) * -side, py = floor;
                float vx = lean, vy = sin(g), vz = cos(g), l = (float) Math.sqrt(vx * vx + 1); vx /= l; vy /= l; vz /= l; float rx = -vy, ry = vx, q = Math.max(0.01f, (float) Math.sqrt(rx * rx + ry * ry)); rx /= q; ry /= q;
                thing(m, i == 0 ? RuneboundModels.GATEHOUSE : RuneboundModels.TOWER, x * (0.4f + 0.6f * Math.min(1, up)), py, CZ + z, vx, vy, vz, rx, ry, 0, ps, 0, 0);
                if (i > 0 && up > 0.3f) strut(m, x, floor, CZ + z, ps, Math.min(1, up), i);
            }
            dragon(m, t, floor);
        }
        m.hold(-1);
    }
    /** The spine under the open book, behind it when it is shut. */
    private static void thingSpine(MagicMesh m, float x, float y, float h, float a, float sc, float open, float gone) {
        float k = 1.5708f * open, c = cos(k), s = sin(k); thing(m, RuneboundModels.SPINE, x + 0.05f * open, y - 0.02f * open, CZ - h, 0, 0, 1, s, -c, 0, sc * 0.92f, 0, gone);
    }
    /** The white strips that pull a tower up: folded once, glued to the page and to the wall. */
    private static void strut(MagicMesh m, float x, float y, float z, float s, float up, int i) {
        float dir = x == 0 ? 0 : -Math.signum(x), dz = x == 0 ? -1 : 0;
        for (int k = 0; k < 3; k++) { float f = k / 2f, out = (0.5f + 0.95f * (1 - f)) * s, h = k == 0 ? 0.03f : k == 1 ? 0.62f * up * s : 0.95f * up * s, o = k == 1 ? out + 0.25f * s : out; for (int q = -1; q <= 1; q += 2) m.node(x + dir * o + (dz != 0 ? q * 0.16f * s : 0), y + h, z + dz * o + (dz == 0 ? q * 0.16f * s : 0), u(CARD, 0.5f + 0.4f * q), v(CARD, f), lit(PAPER, k == 1 ? dir : 0, 1, 0)); } m.net(KIT, false, 2);
    }

    /** The paper dragon: a neck pleated like a lantern grows up behind the keep, the head looks over it and snaps, two folded wings fan out. */
    private static void dragon(MagicMesh m, float t, float floor) {
        float up = ease((t - 20) / 7), back = smooth((t - 39) / 4.5f); up *= 1 - back; if (up < 0.03f) return;
        float look = 0.55f * sin((t - 24) * 0.17f) * smooth((t - 26) / 4), nod = 0.22f * sin(t * 0.23f), bite = span(t, 27, 29.5f, 31, 32.2f) + 0.55f * span(t, 34, 35, 35.5f, 36.5f); int rows = m.some(16, 9), sides = 6;
        float lx = 0, ly = 0, lz = 0;
        for (int r = 0; r <= rows; r++) { float f = r / (float) rows, w = (0.62f - 0.24f * f) * (r % 2 == 0 ? 1.12f : 0.86f) * smooth(up * 3), x = 1.5f * look * f * f, y = floor + up * (6.5f * f - 1.1f * f * f * f), z = CZ + 2.05f + 0.55f * sin(PI * f) * up - 1.55f * f * f * f * smooth((up - 0.74f) / 0.26f), ty = 1, tz = (0.55f * PI * cos(PI * f) - 4.65f * f * f) / 5.2f, l = (float) Math.sqrt(ty * ty + tz * tz); ty /= l; tz /= l; lx = x; ly = y; lz = z;
            for (int k = 0; k <= sides; k++) { float a = TAU * (k % sides) / sides + PI / 6, c = cos(a) * w, s = sin(a) * w; m.node(x + c, y - s * tz, z + s * ty, SCALE[0] + SCALE[2] * (0.02f + 0.96f * k / sides), SCALE[1] + SCALE[3] * (r % 2 == 0 ? 0.03f : 0.97f), lit(r % 2 == 0 ? PAPER : 0xFF9C8CB8, c, 0.3f, s)); } }
        m.net(KIT, false, sides + 1);
        float cy = cos(look), sy = sin(look), cn = cos(nod - 0.12f), sn = sin(nod - 0.12f), sc = 1.45f * smooth(up * 2);                 // the head looks along -z, back to who called it
        float zx = sy, zz = cy, ux = zx * -sn, uy = cn, uz = zz * -sn; thing(m, RuneboundModels.DRAGON, lx, ly - 0.45f, lz, ux, uy, uz, cy, 0, -sy, sc, 0, 0);
        float j = nod - 0.12f + 0.55f * bite, cj = cos(j), sj = sin(j); thing(m, RuneboundModels.JAW, lx - zx * cn * 0.30f * sc + ux * 0.16f * sc, ly - 0.45f - sn * 0.30f * sc + uy * 0.16f * sc, lz - zz * cn * 0.30f * sc + uz * 0.16f * sc, -zx * sj, cj, -zz * sj, cy, 0, -sy, sc * 0.95f, 0, 0);
        float fan = smooth((t - 23) / 5) * (1 - back), beat = 0.10f * sin(t * 0.3f); if (fan > 0.02f) for (int s = -1; s <= 1; s += 2) {
            int n = 8; for (int i = 0; i <= n; i++) { float f = i / (float) n, a = 0.25f + fan * (0.12f + 1.45f * f) + beat * f, r = (3.4f - 0.9f * f + (i % 2 == 0 ? 0.25f : -0.25f)) * (0.4f + 0.6f * fan), z = CZ + 2.35f + (i % 2 == 0 ? 0.16f : -0.16f); for (int k = 0; k <= 2; k++) { float g = k / 2f; m.node(s * (0.35f + sin(a) * r * g), floor + 1.9f * up + cos(a) * r * g + 0.5f * f * g, z + 0.35f * g, WING[0] + WING[2] * (i % 2 == 0 ? 0.03f : 0.97f), WING[1] + WING[3] * (0.05f + 0.92f * g), lit(i % 2 == 0 ? PAPER : 0xFFA394C0, 0, 0.2f, -1)); } } m.net(KIT, false, 3);
        }
        float roar = span(t, 28, 30, 31, 35); if (roar > 0) for (int i = 0, n = m.some(12, 6); i < n; i++) { float k = frac(t * 0.10f + i / (float) n), d = 0.9f * sc + 3.0f * k; m.billow(HCHH_FIRE, false, lx - zx * d + 0.35f * k * sin(i * 2.4f), ly - 0.1f - 0.9f * k + 0.35f * k * cos(i * 2.4f), lz - zz * d, 0.25f + 0.55f * k, i, 8, k, alpha(0xFFFFE0A8, 1.2f * roar * smooth(k * 6) * (1 - k))); }
    }
}
