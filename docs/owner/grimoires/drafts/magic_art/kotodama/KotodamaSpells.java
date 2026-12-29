package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

import static com.newuniverse.nusmp.vfx.client.flow.FlowParts.*;
import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.*;

/**
 * Kotodama Magic, one drawing for every word: black mana with violet edges. The word itself stands in the air in great blocky glyphs (an alphabet of our own),
 * and what was said happens at once. {@code cast}: the glyphs (the page's words effect, 3.8 blocks long) or a thing that flies; {@code zone} / {@code burst}: what the word does.
 */
final class KotodamaSpells extends MagicArt {
    private static final String[] PAGES = {"halt", "shatter", "heal", "underworld", "trident", "demon_swords", "seal", "reject", "fall", "reveal", "sleep", "petrify", "cower", "banish", "reverse", "drain"};
    private static final int HALT = 0, SHATTER = 1, HEAL = 2, SLUDGE = 3, TRIDENT = 4, SWORDS = 5, SEAL = 6, REJECT = 7, FALL = 8, REVEAL = 9, SLEEP = 10, PETRIFY = 11, COWER = 12, BANISH = 13, REVERSE = 14, DRAIN = 15;
    private static final int KIT = NAMES.length - 1;                       // the solid figures of this magic (magic_kit_draft.png)
    private static final PaintFigure FORK = new PaintFigure("kotodama_trident", KIT), BLADE = new PaintFigure("kotodama_sword", KIT), HAND = new PaintFigure("kotodama_hand", KIT),
            DREAD = new PaintFigure("kotodama_devil", KIT), EYE = new PaintFigure("kotodama_eye", KIT), LOCK = new PaintFigure("kotodama_lock", KIT), STAKE = new PaintFigure("kotodama_stake", KIT);
    private static final int INK = 0xFF07040D, DEEP = 0xFF1B0F33, DUSK = 0xFF34206A, VIOLET = 0xFF8A4CFF, BRIGHT = 0xFFB896FF, PALE = 0xFFE4D8FF, WHITE = 0xFFFFFFFF;
    private static final int STONE_D = 0xFF3A3842, STONE_L = 0xFFB4B0BC;

    /** Letters of each word, in the order of PAGES: Halt, Shatter, Heal, Devour, Trident, Swords, Seal, Reject, Fall, Reveal, Sleep, Petrify, Cower, Banish, Reverse, Drain. */
    private static final int[] LETTERS = {4, 7, 4, 6, 7, 6, 4, 6, 4, 6, 5, 7, 5, 6, 7, 5};
    /** Our own alphabet: each glyph is a few bars on a grid 5 wide and 7 high (x0, y0, x1, y1). */
    private static final int[][] GLYPHS = {
            {2,0,3,7, 0,6,5,7, 0,0,2,1, 4,3,5,5}, {0,0,1,7, 1,6,4,7, 4,4,5,6, 1,3,4,4, 4,0,5,2}, {0,5,5,6, 2,0,3,5, 0,0,1,3, 4,0,5,3, 2,6,3,7}, {0,0,5,1, 4,1,5,6, 1,6,5,7, 0,3,1,6, 2,3,4,4},
            {0,0,1,5, 4,2,5,7, 0,4,5,5, 2,6,3,7, 2,0,3,2}, {0,6,5,7, 0,0,1,6, 1,0,4,1, 3,2,5,3, 4,4,5,6}, {2,0,3,7, 0,4,2,5, 3,2,5,3, 0,6,1,7, 4,0,5,1}, {0,1,1,7, 1,0,2,1, 3,0,5,1, 4,1,5,7, 2,4,3,7},
            {0,6,5,7, 0,3,5,4, 0,0,5,1, 4,4,5,6, 0,1,1,3}, {0,0,1,7, 4,0,5,4, 1,4,4,5, 3,5,4,7, 2,1,3,2}, {1,6,4,7, 0,4,1,6, 4,4,5,6, 2,0,3,5, 0,1,5,2}, {0,0,1,4, 0,5,1,7, 1,3,5,4, 3,4,4,7, 4,0,5,2},
            {0,6,3,7, 4,5,5,7, 2,2,3,6, 0,0,5,1, 0,2,1,4}, {0,2,5,3, 1,3,2,7, 3,4,4,6, 2,0,3,2, 4,0,5,1}, {0,0,1,7, 1,6,5,7, 2,2,5,3, 4,0,5,2}, {4,0,5,7, 0,5,4,6, 0,2,1,5, 1,0,3,1, 2,3,3,4}};

    @Override String[] pages() { return PAGES; }

    @Override boolean cast(MagicMesh m, int spell, float t, float dur, float len, float p) {
        boolean said = Math.abs(len - 3.8f) < 0.07f && p > 0.42f;       // the words effect is always 3.8 long; anything else is what a word sends flying
        if (!said && spell == SHATTER) { if (p < 0.5f || len > 1.6f) homing(m, t, dur, len); }       // the burst round the speaker himself is the zone
        else if (!said && spell == SWORDS) demonSword(m, t, dur, len);
        else if (!said && spell == DRAIN) siphon(m, t, dur, len);
        else word(m, spell, t, dur, Math.max(0.9f, Math.min(1.6f, p)));
        return true;
    }

    @Override boolean zone(MagicMesh m, int spell, float t, float dur, float r) {
        switch (spell) {
            case HALT -> stakes(m, t, dur, r);
            case SHATTER -> glassDome(m, t, dur, r);
            case HEAL -> mend(m, t, dur, r);
            case SLUDGE -> underworld(m, t, dur, r);
            case TRIDENT -> rift(m, t, dur, r);
            case SWORDS -> skyTear(m, t, dur, r);
            case SEAL -> lockRing(m, t, dur, r);
            case REJECT -> strikeOut(m, t, dur, r);
            case FALL -> tablets(m, t, dur, r);
            case REVEAL -> greatEye(m, t, dur, r);
            case SLEEP -> lullaby(m, t, dur, r);
            case PETRIFY -> stoneWave(m, t, dur, r);
            case COWER -> dread(m, t, dur, r);
            case BANISH -> gale(m, t, dur, r);
            case REVERSE -> mirrors(m, t, dur, r);
            case DRAIN -> vortex(m, t, dur, r);
            default -> { return false; }
        }
        return true;
    }

    @Override boolean burst(MagicMesh m, int spell, float t, float dur, float p) {
        switch (spell) {
            case SEAL -> padlock(m, t, dur, p);
            case BANISH -> sendBack(m, t, dur, p);
            case HALT, SLEEP, PETRIFY, SWORDS, SLUDGE -> soulBreak(m, t, dur, p);
            default -> { return false; }
        }
        return true;
    }

    // ------------------------------------------------------------------ small things
    /** A block of black (or other) matter, turned round the upright axis. */
    private static void cube(MagicMesh m, float x, float y, float z, float h, float turn, int dark, int light, float left) {
        if (h < 0.012f || left < 0.04f) return;
        float c = cos(turn) * h, s = sin(turn) * h;
        FlowSolids.box(m, x, y, z, c, 0, s, 0, h, 0, -s, 0, c, dark, light, left);
    }

    /** A block of black mana with a violet core behind it: a mote of magicules. */
    private static void mote(MagicMesh m, float x, float y, float z, float h, float turn, boolean bright, float left) {
        if (left < 0.04f || h < 0.012f) return;
        cube(m, x, y, z, h, turn, bright ? VIOLET : INK, bright ? PALE : DUSK, left);
        m.halo(x, y, z, h * 1.6f, h * 2.6f, alpha(VIOLET, 0.55f * left));
    }

    /** A bar from a to b, square of half width h. */
    private static void bar(MagicMesh m, float x0, float y0, float z0, float x1, float y1, float z1, float h, int dark, int light, float left) {
        float dx = (x1 - x0) / 2, dy = (y1 - y0) / 2, dz = (z1 - z0) / 2;
        if (len(dx, dy, dz) < 0.02f || h < 0.008f) return;
        axes(dx, dy, dz);
        FlowSolids.box(m, x0 + dx, y0 + dy, z0 + dz, dx, dy, dz, F[3] * h, F[4] * h, F[5] * h, F[6] * h, F[7] * h, F[8] * h, dark, light, left);
    }

    /**
     * One glyph. Its right is (rx, 0, rz), cell {@code c} blocks; black bars in front, a violet plate behind each so the edge burns. {@code apart} pulls its bars from its middle,
     * {@code flat} squeezes it in width (a turning glyph).
     */
    private static void glyph(MagicMesh m, int id, float x, float y, float z, float rx, float rz, float c, float apart, float flat, int dark, int light, int rimD, int rimL, float left) {
        if (left < 0.04f || c < 0.012f) return;
        int[] g = GLYPHS[id & 15];
        float nx = rz, nz = -rx;                                            // away from the speaker
        for (int i = 0; i < g.length; i += 4) {
            float u = ((g[i] + g[i + 2]) * 0.5f - 2.5f) * c, v = ((g[i + 1] + g[i + 3]) * 0.5f - 3.5f) * c, hw = (g[i + 2] - g[i]) * 0.5f * c, hh = (g[i + 3] - g[i + 1]) * 0.5f * c;
            float au = u * (1 + apart) * flat, av = v * (1 + apart), bx = x + rx * au, by = y + av, bz = z + rz * au;
            float w = Math.max(0.01f, hw * Math.abs(flat));
            FlowSolids.box(m, bx, by, bz, rx * w, 0, rz * w, 0, hh, 0, nx * c * 0.55f, 0, nz * c * 0.55f, dark, light, left);
            float e = c * 0.34f;
            FlowSolids.box(m, bx + nx * c * 0.72f, by, bz + nz * c * 0.72f, rx * (w + e), 0, rz * (w + e), 0, hh + e, 0, nx * c * 0.16f, 0, nz * c * 0.16f, rimD, rimL, left);
        }
    }

    /** A ragged flat disc on the ground: dark in the middle, a burning lip. */
    private static void pool(MagicMesh m, float x, float y, float z, float r, float t, int seed, int heart, int edge, int lip, float left) {
        if (r < 0.06f || left < 0.04f) return;
        int n = m.some(36, 14);
        for (int k = 0; k <= 4; k++) for (int i = 0; i <= n; i++) {
            float a = TAU * (i % n) / n, f = k == 0 ? 0 : k == 1 ? 0.6f : k == 2 ? 0.88f : k == 3 ? 0.95f : 1f;
            float q = r * f * (1 + 0.10f * sin(a * 5 + seed + t * 0.05f) + 0.06f * sin(a * 11 + seed * 2 - t * 0.08f));
            int col = k == 3 ? lip : k == 4 ? edge : blend(heart, edge, f * f + 0.12f * sin(a * 3 + f * 8 - t * 0.15f));
            m.node(x + cos(a) * q, y + (k == 3 ? 0.06f : 0.03f), z + sin(a) * q, 0.4f, 0.4f, alpha(col, left));
        }
        m.net(MOON, false, n + 1);
    }

    /** A crooked line on the ground from the middle outwards: a crack or a vein. */
    private static void vein(MagicMesh m, float x, float y, float z, float a, float from, float to, float wide, int seed, int col, float left) {
        if (to - from < 0.1f || left < 0.04f) return;
        for (int i = 0; i <= 8; i++) {
            float f = i / 8f, q = mix(from, to, f), kink = i == 0 || i == 8 ? 0 : (rnd(i, seed) - 0.5f) * 0.9f + (i % 2 == 0 ? 0.25f : -0.25f);
            m.point(x + cos(a) * q - sin(a) * kink, y, z + sin(a) * q + cos(a) * kink, wide * (1 - 0.8f * f), alpha(col, left));
        }
        m.ribbon(FLAME, false, 2, seed * 0.13f);
    }

    /** A band lying round the y axis, for a flat ring that does not fade to nothing. */
    private static void band(MagicMesh m, float y, float r, float wide, float high, int col, float left) {
        if (r < 0.1f || left < 0.04f) return;
        int n = m.some(40, 16);
        for (int k = 0; k < 3; k++) for (int i = 0; i <= n; i++) {
            float a = TAU * (i % n) / n, q = r + (k - 1) * wide;
            m.node(cos(a) * q, y + (k == 1 ? high : 0), sin(a) * q, 0.4f, 0.4f, alpha(k == 1 ? col : INK, left));
        }
        m.net(MOON, false, n + 1);
    }

    /** Blocks thrown up from a point that fall back; e 0..1. */
    private static void debris(MagicMesh m, float x, float y, float z, float reach, float high, float size, float e, int many, int salt, int dark, int light) {
        if (e <= 0 || e >= 1) return;
        for (int i = 0, n = m.some(many, many / 3); i < n; i++) {
            float a = i * 2.39996f + salt, v = 0.4f + 0.7f * rnd(i, salt), d = reach * v * ease(e), h = y + high * (3f * v * e - 3.2f * e * e);
            cube(m, x + cos(a) * d, Math.max(size * 0.4f, h), z + sin(a) * d, size * (0.5f + rnd(i, salt + 3)) * (1 - e * e), a + e * 9, dark, light, 1);
        }
    }

    // ------------------------------------------------------------------ the spoken word
    /** The word in the air: glyphs slam in one after another on a bow before the speaker, above his sight, and then behave as what they say. */
    private void word(MagicMesh m, int spell, float t, float dur, float s) {
        int n = LETTERS[spell];
        float c = Math.min(0.115f * s, 4.8f / (n * 6.4f)), pitch = 6.4f * c, R = 3.4f, cx = 1.5f, cy = 1.25f;
        float gone = smooth((t - (dur - 6)) / 6f), end = 1 - gone;
        for (int k = 0; k < n; k++) {
            float born = spell == HALT ? 0 : k * 1.2f, q = t - born;
            if (q <= 0) continue;
            float a = (k - (n - 1) / 2f) * pitch / R, rx = -sin(a), rz = cos(a);
            float x = cx + R * (cos(a) - 1), y = cy, z = R * sin(a), slam = 1 + 1.3f * (1 - ease(q / 4f)), size = c * slam * (1 - 0.6f * gone);
            float apart = 0, flat = 1, left = 1, mid = (n - 1) / 2f, off = k - mid;    // every word also stands in its own shape
            int dark = INK, light = 0xFF22143C, rimD = 0xFF6E30E0, rimL = 0xFFA474FF;
            switch (spell) {
                case SHATTER -> { y += k % 2 == 0 ? 0.55f : -0.35f; float b = ease((t - 16) / 12f); apart = b * 1.5f; x += b * 0.9f * (rnd(k, 3) - 0.2f); y += b * (rnd(k, 5) - 0.6f) * 1.2f; size *= 1 - 0.5f * smooth((t - 24) / 12f); }
                case HEAL -> { dark = 0xFF8468C8; light = WHITE; rimD = 0xFF5A24B0; rimL = BRIGHT; float g = off / Math.max(1, mid) * 1.15f; x = cx; rx = 0; rz = 1; z = 1.9f * sin(g); y = cy - 0.75f + 1.6f * cos(g) + 0.012f * q + 0.08f * sin(t * 0.3f + k); }
                case SLUDGE -> y += 0.95f * (Math.abs(off) / Math.max(1, mid) - 0.7f) - 0.18f * smooth((t - 14) / 20f);
                case TRIDENT -> { float b = ease((t - 17) / 7f); x += 0.5f * b; }
                case REJECT -> { y += off * 0.34f; float b = ease((t - 16) / 5f); int side = k < n / 2 ? -1 : 1; y += side * 0.3f * b; x += 0.2f * b; rimD = 0xFF6A20C8; }
                case FALL -> { float down = smooth(q / 7f); x = cx; rx = 0; rz = 1; z = 1.9f; size *= 0.73f; y = cy - 1.0f + (n - 1 - k) * 8.1f * c * 0.73f; y += 1.5f * (1 - down * down); float d2 = clamp((t - 26 - k) / 8f); y -= 1.9f * d2 * d2; }
                case REVEAL -> { dark = 0xFFD8C8FF; light = WHITE; rimD = INK; rimL = DUSK; }
                case SLEEP -> { float b = smooth(q / 16f); y += b * (0.55f * sin(t * 0.13f + k * 1.6f) - 0.1f); rimD = 0xFF6650C0; rimL = 0xFFCDBCFF; dark = 0xFF1C1650; light = 0xFF4A3C98; }
                case PETRIFY -> { float b = smooth((t - 10 - k) / 6f); dark = blend(dark, STONE_D, b); light = blend(light, STONE_L, b); rimD = blend(rimD, 0xFF54505C, b); rimL = blend(rimL, 0xFFD8D4E0, b); }
                case COWER -> { float j = 0.06f + 0.05f * sin(t * 0.3f); x += j * sin(t * 5.3f + k * 2); y += j * sin(t * 6.7f + k * 3); z += j * sin(t * 4.1f + k); rimD = 0xFF7A0E78; rimL = 0xFFFF60A0; }
                case BANISH -> { float b = clamp((t - 17) / 15f); b *= b; float away = (k - (n - 1) / 2f); x += 3.2f * b; z += away * 0.9f * b; y += b * 0.8f; size *= 1 - 0.75f * b; }
                case REVERSE -> { flat = cos(PI * smooth((t - 14 - k * 0.6f) / 8f)); }
                case DRAIN -> { float b = smooth((t - 16 - k * 1.6f) / 18f), g = PI / 2 - TAU * k / n + t * 0.11f, rad = 1.3f * (1 - 0.85f * b); x = cx - 1.2f * b * b; rx = 0; rz = 1; z = rad * cos(g); y = cy + 0.45f + rad * sin(g); size *= 1 - 0.6f * b; }
                default -> { }
            }
            left *= end;
            glyph(m, spell * 5 + k * 3 + (spell + k * k) % 4, x, y, z, rx, rz, size, apart, flat, dark, light, rimD, rimL, left);
            float flash = 1 - clamp(q / 6f);
            if (flash > 0) m.halo(x, y, z, 0.3f, size * 9, alpha(BRIGHT, 0.9f * flash));
            m.sprite(SMOKE, false, x + 0.45f, y + 0.05f, z, size * 5.6f * (1 + 0.6f * gone), k * 2.1f + t * 0.03f, alpha(INK, 0.6f * smooth(q / 3f) * end));
            if (spell == SLUDGE && t > 9) {                                                       // the letters run down
                float g = smooth((t - 9 - k) / 18f) * end;
                for (int d = -1; d <= 1; d += 2) {
                    float ox = x + rx * d * 1.7f * c, oz = z + rz * d * 1.7f * c, lo = y - 3.2f * c - (0.3f + 0.7f * rnd(k + d, 9)) * g;
                    bar(m, ox, y - 3.2f * c, oz, ox, lo, oz, c * 0.45f, INK, DUSK, g);
                    cube(m, ox, lo, oz, c * 0.8f, t * 0.1f, INK, DEEP, g); m.halo(ox, lo, oz, c * 1.5f, c * 3, alpha(VIOLET, 0.6f * g));
                }
            }
            if (spell == SWORDS && t > 7) {                                                       // a blade hangs over every letter, then drops through it
                float come = ease((t - 7 - k) / 6f), drop = clamp((t - 24 - k * 0.7f) / 5f);
                PaintFigure.rest();
                BLADE.draw(m, x - 0.05f, y + 2.3f - 0.3f * come - 2.2f * drop * drop, z, c * 0.24f * come * end, atan(rx, rz), PI, -99, 99, .1f, WHITE);
            }
            if (spell == PETRIFY && t > 14) { float e = frac((t - 14) / 16f + k * 0.29f); cube(m, x + rx * (rnd(k, 1) - 0.5f) * 4 * c, y - 3.5f * c - e * e * 1.1f, z + rz * (rnd(k, 1) - 0.5f) * 4 * c, c * 0.6f * (1 - e), t * 0.2f + k, STONE_D, STONE_L, end); }
        }
        wordSign(m, spell, t, dur, n, c, pitch, R, cx, cy, end);
    }

    private static float atan(float rx, float rz) { return (float) Math.atan2(-rz, -rx) + PI / 2; }     // yaw that turns a figure's flat side along the glyph row

    /** What goes with each word, so no two read alike. */
    private void wordSign(MagicMesh m, int spell, float t, float dur, int n, float c, float pitch, float R, float cx, float cy, float end) {
        float half = n * pitch / 2 + 2 * c, in = ease(t / 5f);
        switch (spell) {
            case HALT -> {                                                                        // two iron brackets clamp the word, a bar above and below: nothing moves
                float slam = 1 + 1.2f * (1 - ease(t / 5f));
                for (int s = -1; s <= 1; s += 2) {
                    float a = s * (half + 2.2f * c) * slam / R, x = cx + R * (cos(a) - 1), z = R * sin(a);
                    bar(m, x, cy - 6 * c, z, x, cy + 6 * c, z, c * 0.9f, INK, DUSK, end);
                    for (int u = -1; u <= 1; u += 2) { float a2 = a - s * 2.6f * c / R; bar(m, x, cy + u * 6 * c, z, cx + R * (cos(a2) - 1), cy + u * 6 * c, R * sin(a2), c * 0.9f, VIOLET, PALE, end); }
                }
                for (int u = -1; u <= 1; u += 2) {
                    for (int i = 0; i <= 10; i++) { float a = (i / 5f - 1) * half / R; m.point(cx + R * (cos(a) - 1) + 0.12f, cy + u * (5.2f * c + 0.03f), R * sin(a), c * 0.9f * in, alpha(i % 2 == 0 ? VIOLET : DUSK, end)); }
                    m.ribbon(CHAIN, false, Math.round(half * 2 / (c * 5)), 0);
                }
            }
            case SHATTER -> {
                float e = (t - 16) / 16f;
                if (e > 0 && e < 1) for (int i = 0, k = m.some(26, 10); i < k; i++) {
                    float a = i * 2.39996f, q = (0.3f + 1.5f * rnd(i, 2)) * ease(e);
                    float z = (rnd(i, 4) - 0.5f) * 2 * half;
                    FlowSolids.point3(m, cx + sin(a) * q * 0.5f, cy + cos(a) * q, z + sin(a) * q, 0.05f, cos(a) * 0.45f, sin(a) * 0.45f, 0.11f * (1 - e), 0.07f * (1 - e), 0.3f, 0.25f, 3, a + t, i % 3 == 0 ? VIOLET : INK, i % 3 == 0 ? WHITE : DUSK, 1);
                }
                if (e > 0 && e < 0.4f) m.light(cx, cy, 0, 1.6f, BRIGHT, 1 - e / 0.4f);
                float crack = ease((t - 6) / 5f) * (1 - smooth((t - 18) / 8f));                    // one jagged crack right across it
                if (crack > 0) for (int o = 0; o < 2; o++) {
                    for (int i = 0; i <= 10; i++) { float z = (i / 5f - 1) * (half + 0.6f) * crack; m.point(cx - 0.45f - o * 0.02f, cy + (i % 2 == 0 ? 0.3f : -0.3f) + (rnd(i, 12) - 0.5f) * 0.5f, z, (o == 0 ? 0.17f : 0.06f) * end, alpha(o == 0 ? VIOLET : WHITE, end)); }
                    m.ribbon(SOFT, false, 0, 0.5f);
                }
            }
            case HEAL -> {
                for (int i = 0, k = m.some(9, 5); i < k; i++) {
                    float e = frac(t / 22f + rnd(i, 1)), z = (rnd(i, 2) - 0.5f) * 2.2f * half, y = cy - 0.9f + 2.2f * e, x = cx - 0.1f + 0.4f * rnd(i, 3), h = c * 1.1f * sin(PI * e) * end;
                    bar(m, x, y - h * 1.6f, z, x, y + h * 1.6f, z, h * 0.55f, BRIGHT, WHITE, end); bar(m, x, y, z - h * 1.6f, x, y, z + h * 1.6f, h * 0.55f, BRIGHT, WHITE, end);
                }
                m.halo(cx, cy, 0, 0.8f, half * 1.1f, alpha(PALE, 0.35f * in * end));
            }
            case TRIDENT -> {                                                                     // a great trident stands up through the word, then thrusts forward
                float g = ease((t - 3) / 8f), go = ease((t - 19) / 9f), x = cx + 0.4f + 1.8f * go, base = cy + 0.55f + 0.35f * go;
                if (g > 0) {
                    for (int u = -1; u <= 1; u++) {
                        float z = u * 0.95f, high = (u == 0 ? 2.3f : 1.7f) * g;
                        FlowSolids.point3(m, x, base, z, 0, high, 0, 0.3f * g, 0.13f, 0.55f, 0.55f, 4, PI / 4, INK, BRIGHT, end);
                        m.streak(SPARK, true, x, base + high * 0.5f, z, 0, high * 0.8f, 0, 0.16f, alpha(VIOLET, 0), alpha(BRIGHT, 0.8f * g * end));
                    }
                    bar(m, x, base, -1.1f * g, x, base, 1.1f * g, 0.17f * g, VIOLET, PALE, end);
                    bar(m, x, base - 2.1f * g, 0, x, base, 0, 0.14f * g, INK, VIOLET, end);
                }
            }
            case SEAL -> {                                                                        // chains cross the word and a lock bites them
                float g = ease((t - 6) / 8f);
                if (g > 0) for (int s = -1; s <= 1; s += 2) {
                    for (int i = 0; i <= 8; i++) { float f = i / 8f * g, a = (f * 2 - 1) * s * half / R; m.point(cx + R * (cos(a) - 1) - 0.22f, cy + (f * 2 - 1) * 6.5f * c, R * sin(a), c * 1.0f, alpha(BRIGHT, end)); }
                    m.ribbon(CHAIN, false, Math.round(half * 2 * g / (c * 6)), 0);
                }
                float lock = ease((t - 13) / 5f);
                if (lock > 0) { PaintFigure.rest(); LOCK.draw(m, cx - 0.32f, cy - 0.6f - 0.2f * lock, 0, 0.052f * (2 - lock) * end, -PI / 2, 0, -99, 99, .1f, WHITE); }
            }
            case REJECT -> {                                                                      // one stroke through it all
                float g = ease((t - 13) / 4f);
                if (g > 0) {
                    float x = cx - 0.45f, w = (0.2f - 0.12f * smooth((t - 22) / 12f)) * end;
                    for (int o = 0; o < 3; o++) {
                        for (int i = 0; i <= 8; i++) { float f = i / 8f * g, z = mix(-half - 0.5f, half + 0.5f, f); m.point(x + 0.05f * o, cy - 1.0f + 2.0f * f, z, w * (o == 0 ? 2.4f : o == 1 ? 1.2f : 0.4f) * (float) Math.sqrt(Math.max(0.02f, sin(PI * clamp(f * 0.96f + 0.02f)))), o == 0 ? alpha(VIOLET, 0.8f * end) : o == 1 ? INK : alpha(WHITE, end)); }
                        m.ribbon(RIBBON, false, 1, 0.3f);
                    }
                    sparks(m, x, cy, 0, 1.6f, clamp((t - 15) / 14f), 18);
                }
            }
            case FALL -> {
                for (int i = 0, k = m.some(14, 8); i < k; i++) {
                    float e = frac(t / 9f + rnd(i, 4)), z = 1.9f + (rnd(i, 5) - 0.5f) * 1.8f, x = cx + 0.1f + 0.3f * rnd(i, 6), y = cy + 2.6f - 4.0f * e;
                    m.streak(SPARK, false, x, y + 0.9f, z, 0, -0.9f, 0, 0.06f, alpha(DUSK, 0), alpha(i % 3 == 0 ? BRIGHT : VIOLET, sin(PI * e) * end * in));
                }
            }
            case REVEAL -> {                                                                      // light breaks out from behind the word
                float g = ease((t - 4) / 10f);
                for (int i = 0, k = m.some(18, 10); i < k; i++) {
                    float a = TAU * i / k + t * 0.02f, q = (i % 2 == 0 ? 3.9f : 2.4f) * g, x = cx + 0.55f;
                    m.point(x, cy, 0, 0.02f, alpha(WHITE, 0.9f * end)); m.point(x, cy + sin(a) * q * 0.62f, cos(a) * q, 0.3f, alpha(i % 2 == 0 ? BRIGHT : VIOLET, 0.0f));
                    m.ribbon(SOFT, true, 0, 0.5f);
                }
                m.halo(cx, cy, 0, 0.9f, 2.0f, alpha(PALE, 0.6f * g * end));
            }
            case SLEEP -> {
                for (int i = 0; i < 5; i++) {
                    float e = frac(t / 34f + i * 0.21f), z = half * 0.55f + 0.9f * e + 0.18f * sin(e * 9 + i), y = cy + 0.6f + 1.9f * e, h = c * (1.0f + 2.0f * e) * (1 - smooth((e - 0.8f) / 0.2f)) * end * in;
                    bar(m, cx - 0.5f, y + h, z - h, cx - 0.5f, y + h, z + h, h * 0.3f, 0xFF8A74E0, PALE, end); bar(m, cx - 0.5f, y + h, z + h, cx - 0.5f, y - h, z - h, h * 0.3f, 0xFF8A74E0, PALE, end); bar(m, cx - 0.5f, y - h, z - h, cx - 0.5f, y - h, z + h, h * 0.3f, 0xFF8A74E0, PALE, end);
                }
            }
            case COWER -> {                                                                       // two eyes open over the word
                float g = smooth((t - 6) / 6f) * end;
                for (int s = -1; s <= 1; s += 2) {
                    float z = s * 0.85f;
                    FlowSolids.point3(m, cx - 0.1f, cy + 1.05f, z - s * 0.5f, 0, 0.36f, s * 0.9f, 0.16f * g, 0.02f, 0.45f, 0.4f, 4, PI / 4, 0xFFC01858, 0xFFFFC0E0, g);
                    m.halo(cx - 0.1f, cy + 1.2f, z, 0.3f, 0.75f, alpha(0xFFE02070, 0.7f * g));
                }
                for (int u = -1; u <= 1; u += 2) {                                               // and two great horns rise from it
                    FlowSolids.point3(m, cx + 0.3f, cy + 0.5f, u * 1.1f, 0, 0.7f * g, u * 0.9f * g, 0.3f * g, 0.22f * g, 0.3f, 0.6f, 4, 0, INK, 0xFFA02870, end);
                    FlowSolids.point3(m, cx + 0.3f, cy + 1.15f, u * 1.9f, 0, 1.3f * g, u * 0.05f, 0.23f * g, 0.17f * g, 0.02f, 0.6f, 4, 0, INK, 0xFFA02870, end);
                }
                m.sprite(SMOKE, false, cx + 0.6f, cy + 0.9f, 0, 2.2f * g, t * 0.05f, alpha(INK, 0.85f * g));
            }
            case BANISH -> {                                                                      // chevrons of blocks that push outward to both sides
                for (int s = -1; s <= 1; s += 2) for (int i = 0; i < 3; i++) {
                    float g = span(t, 8 + i * 3, 12 + i * 3, dur - 7, dur), go = 0.35f * i + 0.5f * ease((t - 17) / 12f), z = s * (half + 0.25f + go), h = c * 2.6f;
                    float a = z / R, x = cx + R * (cos(a) - 1);
                    bar(m, x, cy + h, z - s * h * 0.8f, x, cy, z, c * 0.55f, VIOLET, PALE, g); bar(m, x, cy, z, x, cy - h, z - s * h * 0.8f, c * 0.55f, VIOLET, PALE, g);
                }
            }
            case REVERSE -> {                                                                     // two arrows that run round each other
                float g = span(t, 2, 10, dur - 7, dur);
                for (int s = 0; s < 2; s++) {
                    float a0 = t * 0.22f + s * PI;
                    for (int i = 0; i <= 10; i++) { float a = a0 - 2.3f + i * 0.23f; m.point(cx + sin(a) * 0.35f, cy + sin(a) * 1.0f, cos(a) * (half + 0.4f), 0.12f * g * (0.3f + 0.07f * i), alpha(i > 7 ? BRIGHT : VIOLET, g)); }
                    m.ribbon(RIBBON, false, 1, 0.2f);
                    float a = a0, da = 0.3f, y = cy + sin(a) * 1.0f, z = cos(a) * (half + 0.4f);
                    FlowSolids.point3(m, cx + sin(a) * 0.35f, y, z, 0, cos(a) * da, -sin(a) * (half + 0.4f) * da * 0.6f, 0.2f * g, 0.2f * g, 0.02f, 0.3f, 4, 0, VIOLET, PALE, g);
                }
            }
            case PETRIFY -> {                                                                     // stone teeth grow out of the word, above and below
                float g = ease((t - 9) / 8f);
                if (g > 0) for (int i = 0, k = 11; i < k; i++) {
                    float z = (i / 5f - 1) * (half + 0.2f), a = z / R, x = cx + R * (cos(a) - 1) + 0.15f, high = (0.55f + 0.9f * rnd(i, 13)) * g * (i % 2 == 0 ? 1 : 0.6f), lean = (rnd(i, 14) - 0.5f) * 0.4f;
                    FlowSolids.point3(m, x, cy + 0.45f, R * sin(a), 0, high, lean, 0.22f * g, 0.2f * g, 0.02f, 0.7f, 4, i, STONE_D, STONE_L, end);
                    FlowSolids.point3(m, x, cy - 0.45f, R * sin(a), 0, -high * 0.6f, -lean, 0.2f * g, 0.18f * g, 0.02f, 0.7f, 4, i, STONE_D, STONE_L, end);
                }
            }
            case DRAIN -> {
                float g = span(t, 14, 20, dur - 8, dur), wheel = span(t, 3, 9, dur - 8, dur);
                for (int arm = 0; arm < 3; arm++) {                                               // the letters ride a whirl that winds in
                    for (int i = 0; i <= 10; i++) { float f = i / 10f, a = t * 0.11f + arm * TAU / 3 + f * 3.4f, q = 2.2f * (1 - f) + 0.1f; m.point(cx + 0.35f, cy + 0.45f + sin(a) * q, cos(a) * q, 0.2f * sin(PI * (f * 0.9f + 0.05f)) * wheel, alpha(blend(VIOLET, INK, f), wheel)); }
                    m.ribbon(SOFT, false, 0, 0.5f);
                }
                for (int i = 0, k = m.some(16, 8); i < k; i++) {
                    float e = frac(t / 13f + rnd(i, 8)), z = (rnd(i, 9) - 0.5f) * 2 * half;
                    mote(m, mix(cx, -0.5f, e * e), mix(cy + (rnd(i, 10) - 0.5f), 0.1f, e), z * (1 - 0.8f * e), c * 0.55f * sin(PI * e), t * 0.3f + i, i % 3 == 0, g);
                }
            }
            default -> { }
        }
    }

    private static void sparks(MagicMesh m, float x, float y, float z, float reach, float e, int many) { FlowSolids.sparks(m, x, y, z, reach, e, many, 7, PALE, VIOLET); }

    // ------------------------------------------------------------------ Halt
    /** Eight great nails of word-iron slam down in a ring and are strung with chain; the wave they send out stops dead and hangs there. */
    private void stakes(MagicMesh m, float t, float dur, float r) {
        float end = 1 - smooth((t - (dur - 6)) / 6f), q = r * 0.62f;
        int n = m.some(8, 6);
        for (int i = 0; i < n; i++) {
            float a = TAU * (i + 0.5f) / n, x = cos(a) * q, z = sin(a) * q, fall = clamp(t / 6f - (i % 2) * 0.12f), y = 9 * (1 - fall * fall) - 0.35f;
            PaintFigure.rest();
            STAKE.draw(m, x, y - 4 * (1 - end), z, 0.105f, -a + PI / 2, 0, -99, 99, .1f, WHITE);
            if (fall < 1) m.streak(SPARK, true, x, y + 3.4f, z, 0, 4, 0, 0.5f, alpha(BRIGHT, 0.9f), alpha(VIOLET, 0));
            float hit = (t - 6) / 12f;
            if (hit > 0 && hit < 1) { m.wave(x, 0.08f, z, 0, 1, 0, 2.2f, hit, VIOLET); debris(m, x, 0, z, 1.4f, 1.3f, 0.14f, hit, 7, i, INK, DUSK); m.halo(x, 0.7f, z, 1, 1.8f, alpha(VIOLET, 1 - hit)); }
            for (int k = 0; k < 3; k++) vein(m, x, 0.035f, z, a + k * 2.1f, 0.3f, 2.1f * ease((t - 6) / 4f) * end, 0.1f, i * 7 + k, k == 0 ? VIOLET : INK, end);
        }
        float link = ease((t - 7) / 5f) * end;
        if (link > 0) for (int h = 0; h < 2; h++) {
            for (int i = 0; i <= n * 3; i++) {
                float a = TAU * (i / 3f + 0.5f) / n, f = i % 3 / 3f, sag = 0.3f * sin(PI * f);
                float ax = cos(TAU * (i / 3 + 0.5f) / n) * q, az = sin(TAU * (i / 3 + 0.5f) / n) * q, bx = cos(TAU * (i / 3 + 1.5f) / n) * q, bz = sin(TAU * (i / 3 + 1.5f) / n) * q;
                m.point(mix(ax, bx, f), (h == 0 ? 1.0f : 2.15f) - sag, mix(az, bz, f), 0.17f, alpha(h == 0 ? PALE : BRIGHT, link));
            }
            m.ribbon(CHAIN, false, Math.round(q * TAU / 1.0f), 0);
        }
        float out = ease((t - 6) / 7f);                                                           // the wave that is told to stop
        if (out > 0) {
            float o = r * out;
            band(m, 0.05f, o, 0.22f, 0.1f, VIOLET, end);
            for (int i = 0, k = m.some(16, 10); i < k; i++) {
                float a = TAU * i / k, x = cos(a) * o, z = sin(a) * o, dx = -sin(a) * o * PI / k * 0.62f, dz = cos(a) * o * PI / k * 0.62f, y = 0.9f + 0.55f * (i % 2);
                bar(m, x - dx, y, z - dz, x + dx, y, z + dz, 0.09f, VIOLET, PALE, end);
                cube(m, x, y + 0.45f, z, 0.11f, a, INK, DUSK, end); cube(m, x, y - 0.45f, z, 0.11f, a, INK, DUSK, end);
            }
        }
    }

    // ------------------------------------------------------------------ Shatter
    /** One attack: it breaks into black glass where it is, and its magicules fly home to the speaker. */
    private void homing(MagicMesh m, float t, float dur, float len) {
        float brk = clamp(t / 12f);
        if (brk < 1) {
            m.sprite(CRACK, true, 0, 0, 0, 2.4f * ease(t / 3f), 0.7f, alpha(PALE, 1 - brk));
            m.halo(0, 0, 0, 0.8f, 2.4f * (1 - brk), alpha(VIOLET, 0.9f));
            for (int i = 0, n = m.some(14, 7); i < n; i++) {
                float a = i * 2.39996f, u = 1 - 2 * (i + 0.5f) / n, w = (float) Math.sqrt(1 - u * u), dx = cos(a) * w, dz = sin(a) * w, d = (0.7f + 1.3f * rnd(i, 1)) * ease(brk);
                FlowSolids.point3(m, dx * d, u * d - 0.5f * brk * brk, dz * d, dx * 0.85f, u * 0.85f, dz * 0.85f, 0.28f * (1 - brk * brk), 0.14f, 0.35f, 0.25f, 3, a + t * 0.3f, i % 3 == 0 ? VIOLET : INK, i % 3 == 0 ? WHITE : DUSK, 1);
            }
        }
        float stop = Math.max(0, len - 1.6f);
        for (int i = 0, n = m.some(12, 6); i < n; i++) {
            float e = smooth((t - 4 - i * 0.7f) / (dur - 12));
            if (e <= 0 || e >= 1) continue;
            float x = stop * e, lift = sin(PI * e) * (0.7f + 0.9f * rnd(i, 2)), side = sin(PI * e) * (rnd(i, 3) - 0.5f) * 2.4f;
            mote(m, x, lift, side, 0.21f, t * 0.4f + i, i % 2 == 0, 1);
            float e0 = Math.max(0, e - 0.14f);
            m.streak(SPARK, true, stop * e0, sin(PI * e0) * (0.7f + 0.9f * rnd(i, 2)), sin(PI * e0) * (rnd(i, 3) - 0.5f) * 2.4f, x - stop * e0, lift - sin(PI * e0) * (0.7f + 0.9f * rnd(i, 2)), side - sin(PI * e0) * (rnd(i, 3) - 0.5f) * 2.4f, 0.12f, alpha(VIOLET, 0), alpha(BRIGHT, 0.8f));
        }
    }

    /** A pane of black glass with three corners. */
    private static void pane(MagicMesh m, float ax, float ay, float az, float bx, float by, float bz, float cx, float cy, float cz, int col, float left) {
        m.node(ax, ay, az, 0.4f, 0.4f, alpha(blend(col, WHITE, 0.25f), left)); m.node(bx, by, bz, 0.4f, 0.4f, alpha(col, left)); m.node(cx, cy, cz, 0.4f, 0.4f, alpha(col, left)); m.node(cx, cy, cz, 0.4f, 0.4f, alpha(col, left));
        m.net(SOFT, false, 2);
        m.point(ax, ay, az, 0.035f, alpha(PALE, left)); m.point(bx, by, bz, 0.035f, alpha(BRIGHT, left)); m.point(cx, cy, cz, 0.035f, alpha(VIOLET, left)); m.point(ax, ay, az, 0.035f, alpha(PALE, left));
        m.ribbon(RIBBON, false, 0, 0.5f);
    }

    /** Round the speaker: a dome of black glass is there for a blink, cracks and bursts outward; the pieces turn to motes and run back into him. */
    private void glassDome(MagicMesh m, float t, float dur, float r) {
        float R = Math.min(r, 3.3f), go = ease((t - 6) / 16f), melt = smooth((t - 15) / 8f);
        int rows = 3, around = m.some(12, 8);
        if (melt < 1) for (int j = 0; j < rows; j++) for (int i = 0; i < around; i++) {
            float a = TAU * (i + 0.5f * j) / around, b = 0.08f + j * 0.42f, wild = rnd(i + j * 17, 3), d = R * (0.85f + go * (0.6f + wild));
            float x = cos(a) * cos(b) * d, y = sin(b) * d, z = sin(a) * cos(b) * d, ux = -sin(a), uz = cos(a), vx = -cos(a) * sin(b), vy = cos(b), vz = -sin(a) * sin(b);
            float h = R * 0.19f * ease(t / 4f) * (1 - melt), tw = go * (wild - 0.5f) * 5, cs = cos(tw) * h, sn = sin(tw) * h;
            pane(m, x + ux * cs + vx * sn, y + uz * 0 + vy * sn, z + uz * cs + vz * sn, x - ux * cs * 0.8f + vx * cs, y + vy * cs, z - uz * cs * 0.8f + vz * cs, x - vx * cs - ux * sn, y - vy * cs, z - vz * cs - uz * sn, (i + j) % 3 == 0 ? DUSK : DEEP, 0.6f * (1 - melt));
        }
        if (t > 3 && t < 12) m.sigil(SIGIL_VOID, 0, 0.05f, 0, 0, 1, 0, R, t * 0.05f, 0, 1, (t - 8) / 4f, VIOLET, DUSK);
        float w = (t - 6) / 16f;
        if (w > 0 && w < 1) m.wave(0, 0.1f, 0, 0, 1, 0, R * 1.7f, w, VIOLET);
        for (int i = 0, n = m.some(36, 14); i < n; i++) {                                          // home again
            float e = smooth((t - 16 - 7 * rnd(i, 6)) / 13f);
            if (e <= 0 || e >= 1) continue;
            float a = i * 2.39996f + e * 1.8f, q = R * (1.5f - 1.25f * e * e), y = mix(0.3f + 2.6f * rnd(i, 7), 0.9f, e);
            mote(m, cos(a) * q, y, sin(a) * q, 0.14f * (1 - 0.5f * e), a + t * 0.2f, i % 2 == 0, 1);
        }
    }

    // ------------------------------------------------------------------ Heal
    /** Round a body: a pale word-ring on the ground, two ropes of little blocks that climb it, crosses rising, a halo that closes over the head. */
    private void mend(MagicMesh m, float t, float dur, float r) {
        float end = 1 - smooth((t - (dur - 7)) / 7f), in = ease(t / 6f);
        band(m, 0.04f, r * 1.15f * in, 0.14f, 0.09f, BRIGHT, end);
        for (int i = 0, n = 8; i < n; i++) { float a = TAU * i / n + t * 0.05f, q = r * 0.82f * in; glyph(m, i * 3 + 2, cos(a) * q, 0.3f, sin(a) * q, -sin(a), cos(a), 0.05f * end, 0, 1, 0xFF9A7CDC, WHITE, 0xFF5A24B0, BRIGHT, end); }
        for (int s = 0; s < 2; s++) for (int i = 0, n = m.some(13, 7); i < n; i++) {
            float e = i / (float) n, show = smooth((t - e * 14) / 4f) * end, a = s * PI + e * 7 + t * 0.2f, y = 0.15f + 2.6f * e;
            cube(m, cos(a) * r, y, sin(a) * r, 0.07f + 0.06f * e, a, s == 0 ? BRIGHT : VIOLET, WHITE, show);
            if (i % 2 == 0) m.halo(cos(a) * r, y, sin(a) * r, 0.3f, 0.42f, alpha(PALE, 0.6f * show));
        }
        for (int i = 0, n = m.some(10, 5); i < n; i++) {
            float e = frac(t / 20f + rnd(i, 1)), a = i * 2.39996f, q = r * (0.75f + 0.55f * rnd(i, 2)), x = cos(a) * q, z = sin(a) * q, y = 0.2f + 3.0f * e, h = 0.16f * sin(PI * e) * end, ux = -sin(a) * h, uz = cos(a) * h;
            bar(m, x, y - h, z, x, y + h, z, h * 0.34f, BRIGHT, WHITE, end); bar(m, x - ux, y, z - uz, x + ux, y, z + uz, h * 0.34f, BRIGHT, WHITE, end);
        }
        float crown = ease((t - 8) / 8f);
        if (crown > 0) { float y = 3.4f - 0.9f * crown; FlowSolids.hoop(m, 0, y, 0, 0, 1, 0, r * (1.1f - 0.55f * crown), 0.07f, 0.05f, t * 0.1f, 18, 0xFFB89CFF, WHITE, end); m.halo(0, y, 0, 0.6f, r, alpha(PALE, 0.55f * end)); }
        float up = span(t, 2, 8, 18, dur);
        if (up > 0) for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = TAU * i / n - t * 0.04f, x = cos(a) * r * 1.05f, z = sin(a) * r * 1.05f; m.streak(SOFT, true, x, 0, z, 0, 1.3f + 1.4f * rnd(i, 3), 0, 0.16f, alpha(BRIGHT, 0.75f * up), alpha(VIOLET, 0)); }
    }

    // ------------------------------------------------------------------ Devour
    /** The underworld wells up: a black flood with a burning edge eats the ground, veins run through it, bubbles swell, and hands of its matter reach up to grab. */
    private void underworld(MagicMesh m, float t, float dur, float r) {
        float end = 1 - smooth((t - (dur - 18)) / 18f), grow = ease(t / 34f), R = r * grow * (0.35f + 0.65f * end);
        pool(m, 0, 0.01f, 0, R, t, 3, 0xFF030106, 0xFF1E0C40, 0xFF9A5CFF, 1);
        pool(m, 0, 0.05f, 0, R * 0.52f, -t * 0.7f, 9, 0xFF000000, 0xFF0B0418, 0xFF44208C, end);
        for (int i = 0, n = m.some(9, 6); i < n; i++) vein(m, 0, 0.11f, 0, TAU * i / n + 0.2f * sin(i * 3f), 0.8f, R * (0.75f + 0.2f * rnd(i, 2)), 0.2f, i + 21, blend(0xFF3A1678, VIOLET, 0.5f + 0.5f * sin(t * 0.2f - i * 1.7f)), end);
        for (int i = 0, n = m.some(10, 6); i < n; i++) {                                           // bubbles
            float cyc = t / 26f + rnd(i, 4), e = frac(cyc); int k = (int) cyc;
            float a = rnd(i, 11 + k) * TAU, q = (float) Math.sqrt(rnd(i, 31 + k)) * R * 0.9f, s = (0.16f + 0.3f * rnd(i, 8)) * smooth(e / 0.8f) * end, x = cos(a) * q, z = sin(a) * q;
            if (e < 0.8f) { cube(m, x, s * 0.6f, z, s, a, 0xFF05020A, 0xFF1D0F38, 1); cube(m, x, s * 1.5f, z, s * 0.62f, a, 0xFF0C0618, 0xFF341C68, 1); }
            else debris(m, x, 0.2f, z, 0.8f, 1.0f, 0.1f, (e - 0.8f) * 5, 4, i, INK, VIOLET);
        }
        for (int i = 0, n = m.some(6, 4); i < n; i++) {                                            // hands that grope out of it
            float cyc = (t - 8 - i * 9) / 56f, e = frac(cyc);
            if (t < 8 + i * 9) continue;
            int k = (int) cyc;
            float a = TAU * (i + 0.35f * rnd(i, k + 1)) / n + k * 1.3f, q = Math.max(3.2f, R * (0.38f + 0.44f * rnd(i, k + 5))), up = smooth(e / 0.25f) * (1 - smooth((e - 0.78f) / 0.22f)) * end;
            if (q > R || up <= 0.02f) continue;
            float x = cos(a) * q, z = sin(a) * q, grab = 0.5f + 0.5f * sin(e * 16 + i), size = 0.09f + 0.03f * rnd(i, 3);
            PaintFigure.rest();
            PaintFigure.bend(1, 0.25f * sin(e * 9 + i), 0, 0.2f * sin(e * 7));
            for (int f = 0; f < 4; f++) { PaintFigure.bend(2 + f * 2, 0.15f + 0.6f * grab, 0, (f - 1.5f) * -0.09f); PaintFigure.bend(3 + f * 2, 0.2f + 0.8f * grab, 0, 0); }
            PaintFigure.bend(10, 0.5f * grab, 0, 0.4f * grab);
            HAND.draw(m, x, -40 * size * (1 - up), z, size, -a - PI / 2, 0.14f * sin(e * 6 + i), 0.02f, 99, .15f, WHITE);
            pool(m, x, 0.13f, z, 1.15f * smooth(up * 3), t * 2, i, 0xFF000000, 0xFF12072A, VIOLET, 1);
        }
        for (int i = 0, n = m.some(18, 8); i < n; i++) {                                           // what it takes rises as motes and crosses to its master
            float e = frac(t / 30f + rnd(i, 6)), a = i * 2.39996f, q = (float) Math.sqrt(rnd(i, 7)) * R * (1 - 0.6f * e);
            if (q > 1.6f) mote(m, cos(a) * q, 0.2f + 2.2f * e, sin(a) * q, 0.13f * sin(PI * e), a + t * 0.2f, i % 3 != 0, end * grow);
        }
        float w = t / 24f;
        if (w < 1) m.wave(0, 0.15f, 0, 0, 1, 0, r, w, VIOLET);
    }

    // ------------------------------------------------------------------ Trident
    /** To the right of the speaker the dark splits open from the ground up; the trident of the other world rises out of it, turns, and comes to his hand. */
    private void rift(MagicMesh m, float t, float dur, float s) {
        float end = 1 - smooth((t - (dur - 8)) / 8f), open = ease(t / 8f) * (1 - smooth((t - 22) / 10f));
        float X0 = 2.7f, Z0 = 2.4f;
        if (open > 0.02f) {                                                                        // the tear: a tall black eye with torn violet lips, its flat face to the speaker
            for (int o = 0; o < 3; o++) {
                for (int i = 0; i <= 14; i++) {
                    float f = i / 14f, jag = 0.10f * sin(i * 4.1f + t * 0.8f) + 0.07f * sin(i * 7.3f - t);
                    float half = (float) Math.sqrt(Math.max(0, sin(PI * f))) * open * (o == 0 ? 1.0f : o == 1 ? 0.76f : 0.5f);
                    m.point(X0 + 0.04f * (2 - o), 0.05f + 4.3f * f, Z0 + jag * (o == 2 ? 0.3f : 1), Math.max(0.005f, half), o == 0 ? VIOLET : o == 1 ? INK : 0xFF000000);
                }
                m.blade(SOFT, false, 0, 0.5f, 0, 0, 1);
            }
            for (int q = -1; q <= 1; q += 2) {
                for (int i = 0; i <= 14; i++) { float f = i / 14f, jag = 0.10f * sin(i * 4.1f + t * 0.8f) + 0.07f * sin(i * 7.3f - t); m.point(X0 - 0.02f, 0.05f + 4.3f * f, Z0 + jag + q * (float) Math.sqrt(Math.max(0, sin(PI * f))) * open * 0.9f, 0.07f * open, i % 2 == 0 ? PALE : VIOLET); }
                m.ribbon(RIBBON, false, 2, t * 0.04f);
            }
            for (int i = 0; i < 4; i++) FlowSolids.arc(m, X0, 0.8f + i * 0.85f, Z0 + (i % 2 == 0 ? 0.6f : -0.6f) * open, X0 - 0.2f, 0.4f + i * 1.0f + 0.5f * sin(t + i), Z0 + (i % 2 == 0 ? 1.7f : -1.5f) * open, 5, 0.3f, 0.04f, i + (int) (t / 2), 1, open, INK, VIOLET, PALE);
        }
        pool(m, X0, 0.02f, Z0, 1.5f * open, t, 5, 0xFF000000, 0xFF14082E, BRIGHT, open > 0.02f ? 1 : 0);
        float rise = ease((t - 4) / 14f), come = smooth((t - 24) / 10f);
        if (rise > 0) {
            float x = mix(X0 - 0.45f, 1.5f, come), z = mix(Z0, 1.5f, come), y = mix(-3.6f + 4.2f * rise, 0.1f, come), size = 0.054f * s * (1 - 0.35f * come);
            PaintFigure.rest();
            float spin = (1 - rise) * 9 + PI / 2;
            FORK.draw(m, x, y, z, size * end, -PI / 2 + spin - PI / 2, 0, 0.0f, 99, .2f, WHITE);
            float top = y + 66 * size;
            m.halo(x, top - 10 * size, z, 0.5f, 1.5f * rise, alpha(VIOLET, (0.45f + 0.2f * sin(t)) * end));
            for (int i = 0, n = m.some(14, 7); i < n; i++) {                                       // words of power drawn into it
                float e = frac(t / 14f + rnd(i, 1)), a = i * 2.39996f + t * 0.1f, q = 1.6f * (1 - e);
                if (t < dur - 12) mote(m, x + cos(a) * q * 0.7f, y + 0.4f + rnd(i, 2) * 2.6f, z + sin(a) * q, 0.07f * sin(PI * e), a, i % 2 == 0, rise);
            }
            float flash = 1 - Math.abs(t - 34) / 5f;
            if (flash > 0) { m.halo(x, y + 30 * size, z, 0.5f, 2.2f * flash, alpha(PALE, flash)); FlowSolids.ripple(m, x, 0.1f, z, 0, 1, 0, 2.4f, clamp((t - 33) / 8f), BRIGHT); }
        }
    }

    // ------------------------------------------------------------------ Swords
    /** High over the chosen ground the sky tears open in a long black wound; a ring of blade marks burns below it. */
    private void skyTear(MagicMesh m, float t, float dur, float r) {
        float end = 1 - smooth((t - (dur - 10)) / 10f), open = ease(t / 8f) * end, H = 12.5f, R = r * 0.95f;
        int n = m.some(30, 14);
        for (int k = 0; k <= 3; k++) for (int i = 0; i <= n; i++) {
            float a = TAU * (i % n) / n, f = k == 0 ? 0 : k == 1 ? 0.6f : k == 2 ? 0.9f : 1f, q = R * f * open * (1 + ((i % n) % 2 == 0 ? 0.22f : -0.08f) * (k >= 2 ? 1 : 0) + 0.07f * sin(a * 5 + t * 0.2f));
            m.node(cos(a) * q, H + (k == 0 ? 0.5f : 0.1f * sin(a * 3 + t * 0.1f)), sin(a) * q, 0.4f, 0.4f, k == 3 ? PALE : k == 2 ? VIOLET : k == 1 ? DEEP : 0xFF000000);
        }
        m.net(MOON, false, n + 1);
        for (int i = 0, k = m.some(9, 6); i < k; i++) {                                            // points of the blades already looking through
            float a = i * 2.39996f, q = R * 0.75f * (float) Math.sqrt((i + 0.5f) / k), x = cos(a) * q, z = sin(a) * q, peep = span(t, 3 + i, 9 + i, dur - 12, dur - 4) * (0.6f + 0.4f * sin(t * 0.25f + i));
            FlowSolids.point3(m, x, H, z, 0.1f, -3.8f * peep, 0, 0.5f * peep, 0.4f, 0.3f, 0.3f, 4, i, INK, BRIGHT, peep);
        }
        for (int i = 0; i < 6; i++) { float a = TAU * i / 6 + t * 0.04f; FlowSolids.arc(m, cos(a) * R * 0.95f * open, H, sin(a) * R * 0.95f * open, cos(a + 0.5f) * R * 1.45f * open, H - 1.6f, sin(a + 0.5f) * R * 1.45f * open, 6, 0.7f, 0.07f, i + (int) (t / 3), 1, open, INK, VIOLET, PALE); }
        pool(m, 0, 0.0f, 0, r * 0.75f * open, t * 0.5f, 7, 0xC0080410, 0xC0180A34, VIOLET, 0.75f);
        band(m, 0.06f, r * ease(t / 10f), 0.16f, 0.1f, VIOLET, end);
        for (int i = 0, k = m.some(10, 8); i < k; i++) {                                           // blade marks pointing inwards
            float a = TAU * i / k - t * 0.015f, q = r * ease(t / 10f);
            FlowSolids.point3(m, cos(a) * q * 1.18f, 0.12f, sin(a) * q * 1.18f, -cos(a) * q * 0.34f, 0, -sin(a) * q * 0.34f, 0.28f, 0.12f, 0.3f, 0.18f, 4, 0, INK, VIOLET, end);
        }
    }

    /** One demon sword, five blocks long: it drops point first out of the tear with a black wake, splits the ground and stands there until it crumbles. */
    private void demonSword(MagicMesh m, float t, float dur, float len) {
        float fall = clamp(t / 8f), f = fall * fall, size = 0.105f, L = 59 * size, tip = Math.max(0.5f, len) * f + 0.45f * fall * fall * fall;
        float crumble = smooth((t - 22) / Math.max(1, dur - 22));
        PaintFigure.rest();
        float shake = t > 8 ? 0.05f * sin(t * 4) * (1 - smooth((t - 8) / 6f)) : 0;
        BLADE.draw(m, tip - L, shake, 0, size, PI / 2, PI / 2, -99, 99, .1f, alpha(WHITE, 1 - crumble));
        if (fall < 1) {
            for (int o = 0; o < 2; o++) {
                for (int i = 0; i <= 6; i++) { float g = i / 6f; m.point(tip - L * 0.55f - 6.5f * (1 - g) * fall, 0.08f * sin(i * 2 + t), 0, (o == 0 ? 0.75f : 0.22f) * g, alpha(o == 0 ? INK : BRIGHT, g)); }
                m.ribbon(o == 0 ? FLAME : STREAK, o == 1, 1.2f, -t * 0.12f);
            }
            for (int i = 0; i < 4; i++) { float z = (rnd(i, 3) - 0.5f) * 1.3f, y = (rnd(i, 4) - 0.5f) * 1.3f; m.streak(SPARK, true, tip - 2 - 3 * rnd(i, 5), y, z, -2.5f * fall, 0, 0, 0.07f, alpha(PALE, 0.9f), alpha(VIOLET, 0)); }
        }
        m.halo(tip - L * 0.5f, 0, 0, 0.5f, 1.5f * (1 - crumble), alpha(VIOLET, 0.45f));
        float hit = (t - 8) / 10f;
        if (t >= 8) {
            float x = Math.max(0.5f, len) - 0.05f, o = ease(hit);
            if (hit < 1) {                                                                         // the ground is split: the blow is three blocks wide
                m.wave(x, 0, 0, -1, 0, 0, 3.4f, hit, VIOLET); m.halo(x - 0.3f, 0, 0, 1.2f, 3.2f * (1 - hit), alpha(BRIGHT, 1 - hit));
                for (int i = 0, n = m.some(10, 6); i < n; i++) { float a = TAU * i / n + 0.3f, d = 0.45f + 1.6f * o; FlowSolids.point3(m, x, sin(a) * d * 0.7f, cos(a) * d * 0.7f, -(1.3f + 1.3f * rnd(i, 1)) * (1 - hit), sin(a) * 1.3f, cos(a) * 1.3f, 0.34f * (1 - hit), 0.2f, 0.3f, 0.35f, 4, i, i % 2 == 0 ? VIOLET : INK, i % 2 == 0 ? WHITE : DUSK, 1); }
            }
            m.sign(CRACK, false, x, 0, 0, -1, 0, 0, 2.6f * ease(hit * 2), 0.4f, alpha(INK, 1 - crumble));
            m.sign(CRACK, true, x - 0.03f, 0, 0, -1, 0, 0, 2.6f * ease(hit * 2), 0.4f, alpha(VIOLET, 1 - crumble));
        }
        if (crumble > 0) for (int i = 0, n = m.some(14, 7); i < n; i++) mote(m, tip - L * rnd(i, 6) * 0.9f - crumble, (rnd(i, 7) - 0.5f) * (0.6f + 1.6f * crumble), (rnd(i, 8) - 0.5f) * (0.6f + 1.6f * crumble), 0.14f * (1 - crumble), i + t * 0.3f, i % 3 == 0, 1);
    }

    // ------------------------------------------------------------------ Seal
    /** A great lock is turned in the ground: two rings of black iron with shackles standing on them, chains laid across, and they snap inward and click shut. */
    private void lockRing(MagicMesh m, float t, float dur, float r) {
        float end = 1 - smooth((t - (dur - 7)) / 7f), snap = ease((t - 6) / 4f), R = r * (ease(t / 6f) * (1.12f - 0.22f * snap));
        band(m, 0.05f, R, 0.3f, 0.14f, VIOLET, end);
        band(m, 0.05f, R * 0.55f, 0.2f, 0.12f, DUSK, end);
        for (int i = 0; i < 8; i++) {
            float a = TAU * i / 8 + snap * PI / 8, x = cos(a) * R, z = sin(a) * R, up = ease((t - 2 - i * 0.6f) / 6f) * end;
            float drop = 1 - ease((t - 8) / 4f);
            if (up > 0.02f) lock(m, x, 0.2f, z, 0.12f * up, (float) Math.atan2(-x, -z), 0.8f * drop * up);
            m.halo(x, 1.1f, z, 1.0f, 1.8f, alpha(VIOLET, 0.5f * up));
            if (i % 2 == 0) {                                                                      // a chain from lock to the lock across
                float g = ease((t - 4) / 6f) * end;
                if (g > 0) { for (int k = 0; k <= 8; k++) { float f = k / 8f * 2 - 1; m.point(x * f, 0.22f + 0.02f * i, z * f, 0.13f, alpha(0xFFA894E0, g)); } m.ribbon(CHAIN, false, Math.round(R * 2 / 1.2f), 0); }
            }
            for (int k = 0; k < 2; k++) { float b = a + TAU / 16 + (k - 0.5f) * 0.2f, q = R * 0.78f; glyph(m, i * 2 + k * 5, cos(b) * q, 0.75f * up, sin(b) * q, -sin(b), cos(b), 0.13f * up, 0, 1, INK, 0xFF22143C, VIOLET, PALE, end); }
        }
        float click = (t - 10) / 10f;
        if (click > 0 && click < 1) { m.wave(0, 0.3f, 0, 0, 1, 0, r * 1.05f, click, BRIGHT); for (int i = 0; i < 8; i++) { float a = TAU * i / 8 + PI / 8; sparks(m, cos(a) * R, 1.4f, sin(a) * R, 1.3f, click, 8); } }
    }

    /** On a sealed foe: chains whip round him and a heavy lock drops and bites shut over his head. */
    private void padlock(MagicMesh m, float t, float dur, float p) {
        float s = Math.max(0.8f, Math.min(2f, p)), end = 1 - smooth((t - (dur - 5)) / 5f), grab = ease(t / 6f), drop = ease((t - 2) / 5f), shut = ease((t - 7) / 3f);
        for (int k = 0; k < 2; k++) {
            float tilt = k == 0 ? 0.55f : -0.55f, q = (2.8f - 1.35f * grab) * s * 0.95f;
            for (int i = 0; i <= 22; i++) { float a = TAU * i / 22 * grab + t * 0.08f * (k == 0 ? 1 : -1); m.point(cos(a) * q, sin(a) * q * tilt - 0.15f, sin(a) * q, 0.21f * s, alpha(PALE, end)); }
            m.ribbon(CHAIN, false, Math.round(q * TAU / 0.8f), 0);
        }
        float y = 1.15f * s + 2.2f * (1 - drop), size = 0.115f * s * end;
        lock(m, 0, y, 0, size, (float) Math.atan2(m.eye(0), m.eye(2)), 0.7f * s * (1 - shut));
        float hit = (t - 9) / 9f;
        if (hit > 0 && hit < 1) { FlowSolids.ripple(m, 0, y + 0.3f, 0, 0, 1, 0, 2.0f * s, hit, BRIGHT); sparks(m, 0, y + 0.3f, 0, 1.7f * s, hit, 16); m.halo(0, y + 0.4f, 0, 0.6f, 1.8f * s * (1 - hit), alpha(BRIGHT, 1 - hit)); }
        m.halo(0, y + 0.4f, 0, 0.9f, 1.3f * s, alpha(VIOLET, 0.55f * end * drop));
        band(m, -0.97f, 1.5f * s * grab, 0.14f, 0.08f, VIOLET, end);
    }

    /** The padlock turned by {@code yaw}, its shackle {@code open} blocks above its seat. */
    private static void lock(MagicMesh m, float x, float y, float z, float size, float yaw, float open) {
        PaintFigure.rest();
        PaintFigure.bend(0, 0, yaw, 0);
        PaintFigure.bend(1, 0, yaw, 0);
        LOCK.part(m, 0, x, y, z, size);
        LOCK.part(m, 1, x, y + open, z, size);
    }

    /** Soul Annihilation, when a word wears a spirit to nothing: the soul is pulled out as a black block, cracks and flies apart. */
    private void soulBreak(MagicMesh m, float t, float dur, float p) {
        float end = 1 - smooth((t - (dur - 8)) / 8f), up = ease(t / 8f), brk = (t - 9) / 14f, y = 0.2f + 1.5f * up, s = Math.max(1, Math.min(1.6f, p));
        if (brk < 0) {
            cube(m, 0, y, 0, 0.36f * s * up, t * 0.3f, INK, DUSK, 1);
            m.halo(0, y, 0, 0.4f * s, 1.3f * s, alpha(VIOLET, up));
            for (int i = 0; i < 4; i++) { float a = i * PI / 2 + t * 0.2f; m.streak(SPARK, true, cos(a) * 1.3f * s, y, sin(a) * 1.3f * s, -cos(a) * 0.8f * s, 0, -sin(a) * 0.8f * s, 0.09f, alpha(PALE, 0), alpha(PALE, up)); }
            return;
        }
        if (brk < 1) {
            m.sprite(CRACK, true, 0, y, 0, 2.2f * s * ease(brk * 2), 0.3f, alpha(PALE, 1 - brk));
            for (int i = 0, n = m.some(12, 7); i < n; i++) {
                float a = i * 2.39996f, u = 1 - 2 * (i + 0.5f) / n, w = (float) Math.sqrt(1 - u * u), dx = cos(a) * w, dz = sin(a) * w, d = s * (0.3f + 1.4f * ease(brk));
                FlowSolids.point3(m, dx * d, y + u * d, dz * d, dx * 0.6f * s, u * 0.6f * s, dz * 0.6f * s, 0.2f * s * (1 - brk * brk), 0.1f, 0.35f, 0.3f, 3, a + t * 0.3f, INK, i % 2 == 0 ? BRIGHT : DUSK, 1);
            }
            m.halo(0, y, 0, 0.5f, 2.2f * s * (1 - brk), alpha(BRIGHT, 1 - brk));
        }
        for (int i = 0, n = m.some(10, 6); i < n; i++) { float e = frac(t / 16f + rnd(i, 3)), a = i * 2.39996f; mote(m, cos(a) * s * (0.4f + 0.6f * e), y + 1.8f * e, sin(a) * s * (0.4f + 0.6f * e), 0.11f * sin(PI * e), a, i % 2 == 0, end); }
    }

    // ------------------------------------------------------------------ Reject
    /** The wards around are struck out: a huge cross of black light is stamped outwards from the speaker, and the pale walls and blessings in its way are torn up and burst. */
    private void strikeOut(MagicMesh m, float t, float dur, float r) {
        float end = 1 - smooth((t - (dur - 8)) / 8f), go = ease(t / 8f);
        for (int i = 0; i < 4; i++) {
            float a = PI / 4 + i * PI / 2, c = cos(a), s = sin(a), far = r * go;
            FlowSolids.point3(m, c * 1.2f, 0.12f, s * 1.2f, c * Math.max(0.1f, far - 1.2f), 0, s * Math.max(0.1f, far - 1.2f), 0.85f, 0.45f, 0.35f, 0.3f, 4, 0, INK, VIOLET, end);
            for (int o = 0; o < 2; o++) {                                                          // the flame of the stroke
                for (int k = 0; k <= 8; k++) { float f = k / 8f, q = mix(1.3f, far, f); m.point(c * q, 0.3f + o * 0.15f + (1.1f - 0.7f * o) * sin(PI * f) * (1 - smooth((t - 10) / 18f)), s * q, 0.33f * sin(PI * clamp(0.05f + 0.9f * f)) * (o == 0 ? 1 : 0.35f), alpha(o == 0 ? 0xFF4A18A8 : VIOLET, end)); }
                m.blade(o == 0 ? FLAME : RIBBON, false, 2, -t * 0.09f, 0, 1, 0);
            }
        }
        for (int i = 0, n = m.some(10, 6); i < n; i++) {                                           // wards: whole until the wave reaches them, then in pieces
            float a = TAU * (i + 0.15f) / n, q = r * 0.68f, x = cos(a) * q, z = sin(a) * q, ux = -sin(a), uz = cos(a), hit = clamp((t - 9 - i % 3) / 14f);
            if (t < 2) continue;
            float show = ease((t - 1) / 4f);
            for (int k = 0; k < 6; k++) {
                float b = TAU * k / 6, b2 = TAU * (k + 1) / 6, h = 1.15f * show, fly = ease(hit), mu = (cos(b) + cos(b2)) * 0.5f, mv = (sin(b) + sin(b2)) * 0.5f;
                float ox = ux * mu * fly * 2.2f + cos(a) * fly * (1 + 2 * rnd(k + i, 2)), oy = mv * fly * 2.0f + (1.5f * fly - 2.2f * fly * fly), oz = uz * mu * fly * 2.2f + sin(a) * fly * (1 + 2 * rnd(k + i, 2)), w = h * (1 - 0.6f * hit);
                pane(m, x + ox, 1.4f + oy, z + oz, x + ux * cos(b) * w + ox, 1.4f + sin(b) * w + oy, z + uz * cos(b) * w + oz, x + ux * cos(b2) * w + ox, 1.4f + sin(b2) * w + oy, z + uz * cos(b2) * w + oz, blend(0xFFF6D890, DEEP, smooth(hit * 2)), 0.7f * (1 - smooth((hit - 0.5f) * 2)));
            }
            for (int k = 0; k < 4; k++) {                                                          // blessings ripped away, going black as they rise
                float e = clamp((t - 10 - k * 2) / 18f);
                if (e > 0 && e < 1) cube(m, x + ux * (k - 1.5f) * 0.7f, 0.8f + 2.8f * e + 0.25f * k, z + uz * (k - 1.5f) * 0.7f, 0.3f * (1 - e * e), e * 12, blend(0xFFD8A020, INK, e * 1.6f), blend(0xFFFFF0B0, DUSK, e * 1.6f), 1);
            }
        }
        float w = (t - 3) / 16f;
        if (w > 0 && w < 1) m.wave(0, 0.2f, 0, 0, 1, 0, r, w, VIOLET);
    }

    // ------------------------------------------------------------------ Fall
    /** Six tablets of black stone, each carved with the word, come hammering down around; the ground breaks under them and everything overhead is driven down. */
    private void tablets(MagicMesh m, float t, float dur, float r) {
        float end = 1 - smooth((t - (dur - 7)) / 7f), q = r * 0.62f;
        int n = m.some(6, 5);
        for (int i = 0; i < n; i++) {
            float a = TAU * (i + 0.5f) / n, x = cos(a) * q, z = sin(a) * q, ux = -sin(a), uz = cos(a), nx = cos(a), nz = sin(a), fall = clamp((t - (i * 2 % n)) / 7f), y = 2.0f + 10 * (1 - fall * fall);
            float sink = 2.2f * smooth((t - (dur - 9)) / 9f);
            y -= sink;
            if (fall <= 0) continue;
            FlowSolids.box(m, x, y, z, ux * 1.25f, 0, uz * 1.25f, 0, 2.0f, 0, nx * 0.3f, 0, nz * 0.3f, 0xFF0E0A18, 0xFF453470, end);
            glyph(m, 40 + i, x - nx * 0.36f, y, z - nz * 0.36f, sin(a), -cos(a), 0.34f * end, 0, 1, VIOLET, PALE, 0xFF2A1060, 0xFF5A24B0, end);
            if (fall < 1) for (int k = -1; k <= 1; k++) m.streak(SPARK, true, x + ux * k, y + 2, z + uz * k, 0, 3.5f, 0, 0.3f, alpha(BRIGHT, 0.9f), alpha(VIOLET, 0));
            float hit = (t - 7 - (i * 2 % n)) / 13f;
            if (hit > 0) {
                for (int k = 0; k < 4; k++) vein(m, x, 0.06f, z, a + PI / 4 + k * PI / 2, 0.4f, 3.2f * ease(hit * 2.5f), 0.15f, i * 5 + k, k % 2 == 0 ? VIOLET : INK, end);
                if (hit < 1) {
                    debris(m, x, 0, z, 2.4f, 2.2f, 0.25f, hit, 10, i + 3, 0xFF2C2238, 0xFF7A6C90);
                    for (int k = 0; k < 4; k++) { float b = k * PI / 2 + i; m.sprite(SMOKE, false, x + cos(b) * 2.0f * ease(hit), 0.5f, z + sin(b) * 2.0f * ease(hit), 0.7f + 0.9f * hit, b, alpha(0xFF3A2E50, 0.75f * (1 - hit))); }
                    m.wave(x, 0.1f, z, 0, 1, 0, 3.0f, hit, VIOLET);
                }
            }
        }
        for (int i = 0, k = m.some(34, 16); i < k; i++) {                                          // the sky presses down
            float e = frac(t / 10f + rnd(i, 1)), a = i * 2.39996f, d = 2.2f + (r - 2.2f) * rnd(i, 2), y = 6.5f * (1 - e);
            m.streak(SPARK, false, cos(a) * d, y + 1.6f, sin(a) * d, 0, -1.6f, 0, 0.09f, alpha(DUSK, 0), alpha(i % 3 == 0 ? BRIGHT : VIOLET, end * sin(PI * e) * ease(t / 6f)));
        }
        float w = (t - 7) / 14f;
        if (w > 0 && w < 1) m.wave(0, 0.12f, 0, 0, 1, 0, r, w, VIOLET);
    }

    // ------------------------------------------------------------------ Reveal
    /** A great eye opens in the air ahead and looks down; its sight goes round the field like a lamp, and nothing in the light stays hidden. */
    private void greatEye(MagicMesh m, float t, float dur, float r) {
        float end = 1 - smooth((t - (dur - 8)) / 8f), open = ease(t / 9f) * end, x = 6.5f, y = 5.4f, size = 0.17f * open;
        float look = sin(t * 0.13f);
        if (open > 0.02f) {
            PaintFigure.rest();
            EYE.part(m, 0, x, y, 0, size);
            EYE.part(m, 0, x, y, 0, 0.0001f);
            PaintFigure.bend(1, 0, 0, 0);
            EYE.draw(m, x, y, 0, size, -PI / 2, 0, -99, 99, .1f, WHITE);
            m.halo(x, y, 0, 2.5f, 4.6f * open, alpha(VIOLET, 0.6f));
            for (int i = 0, n = m.some(16, 10); i < n; i++) {                                      // lashes of light
                float a = TAU * i / n + t * 0.02f, q0 = 2.9f * open, q1 = q0 + (i % 2 == 0 ? 1.7f : 0.9f) * open * (1 + 0.2f * sin(t * 0.5f + i));
                FlowSolids.point3(m, x + 0.4f, y + sin(a) * q0 * 0.78f, cos(a) * q0, 0, sin(a) * (q1 - q0), cos(a) * (q1 - q0), 0.2f * open, 0.1f, 0.3f, 0.3f, 4, 0, VIOLET, WHITE, 1);
            }
            float a = t * 0.17f - 1.2f, gx = cos(a) * r * 0.7f, gz = sin(a) * r * 0.7f;            // the lamp of its sight
            float beam = span(t, 6, 12, dur - 12, dur - 4);
            if (beam > 0.02f) {
                m.ring(0, 0.25f, alpha(PALE, 0.55f * beam));
                float dx = gx - (x - 0.6f), dy = -y, dz = gz, l = len(dx, dy, dz);
                m.ring(l * 0.5f, 1.1f, alpha(BRIGHT, 0.3f * beam)); m.ring(l, 2.3f, alpha(VIOLET, 0.12f * beam));
                m.turned(SOFT, false, x - 0.6f, y, 0, dx, dy, dz, 14, 1, 1, 0, 0, 0, CORE);
                pool(m, gx, 0.02f, gz, 2.3f, t, 2, 0x90F4ECFF, 0x70B896FF, PALE, beam);
                FlowSolids.ripple(m, gx, 0.15f, gz, 0, 1, 0, 3.0f, frac(t / 9f), WHITE);
            }
        }
        for (int k = 0; k < 2; k++) { float w = (t - 6 - k * 12) / 20f; if (w > 0 && w < 1) { m.wave(0, 0.1f, 0, 0, 1, 0, r, w, PALE); FlowSolids.ripple(m, 0, 0.2f, 0, 0, 1, 0, r * 1.05f, w, VIOLET); } }
        band(m, 0.04f, r * ease(t / 14f), 0.1f, 0.06f, PALE, end);
        for (int i = 0, n = m.some(14, 8); i < n; i++) {                                           // little eyes that open round the field: every hiding place is seen
            float a = i * 2.39996f, q = r * (0.4f + 0.55f * rnd(i, 5)), open2 = span(t, 8 + i, 12 + i, dur - 10, dur), ex = cos(a) * q, ez = sin(a) * q, ux = -sin(a) * 0.5f, uz = cos(a) * 0.5f, ey = 2.0f + 0.6f * rnd(i, 6);
            if (open2 <= 0.02f) continue;
            for (int s = -1; s <= 1; s += 2) { for (int k = 0; k <= 6; k++) { float f = k / 3f - 1; m.point(ex + ux * f * 1.4f, ey + s * 0.34f * open2 * (1 - f * f), ez + uz * f * 1.4f, 0.075f * open2, alpha(PALE, open2)); } m.ribbon(RIBBON, false, 1, 0.3f); }
            cube(m, ex, ey, ez, 0.17f * open2, a, VIOLET, PALE, open2); m.halo(ex, ey, ez, 0.4f, 0.8f, alpha(BRIGHT, 0.6f * open2));
        }
    }

    // ------------------------------------------------------------------ Sleep
    /** A heavy blocky crescent hangs ahead, a slow lavender mist rolls out along the ground and drowsy marks drift up from it. */
    private void lullaby(MagicMesh m, float t, float dur, float r) {
        float end = 1 - smooth((t - (dur - 12)) / 12f), in = ease(t / 14f), mx = 6.5f, my = 3.4f + 1.6f * in + 0.2f * sin(t * 0.08f), tip = 0.14f * sin(t * 0.06f);
        float u = 0.24f * in * end;
        for (int j = -8; j <= 8; j++) {                                                            // the crescent, in blocks: a disc with another bitten out of it
            float yy = j, outer = (float) Math.sqrt(Math.max(0, 72 - yy * yy)), bite = 72 * 0.72f - (yy - 1.2f) * (yy - 1.2f);
            float z0 = -outer, z1 = bite > 0 ? Math.min(outer, 3.6f - (float) Math.sqrt(bite)) : outer;
            if (z1 - z0 < 0.6f) continue;
            float zc = (z0 + z1) / 2, hz = (z1 - z0) / 2, cs = cos(tip), sn = sin(tip);
            float Y = yy * cs + zc * sn, Z = -yy * sn + zc * cs;
            FlowSolids.box(m, mx, my + Y * u, Z * u, 0.34f, 0, 0, 0, u * 0.5f * cs, -u * 0.5f * sn, 0, hz * u * sn, hz * u * cs, 0xFF6E58C8, 0xFFF0E8FF, 1);
        }
        m.halo(mx, my, -0.5f, 2.0f, 4.0f * in, alpha(0xFF9A80FF, 0.5f * end));
        for (int i = 0, n = m.some(36, 16); i < n; i++) {                                          // mist that rolls out
            float a = i * 2.39996f, go = ease((t - i % 7) / 30f), q = (1.6f + (r - 1.6f) * rnd(i, 1)) * go + 1.4f;
            m.sprite(SMOKE, false, cos(a + t * 0.008f) * q, 0.45f + 0.2f * sin(t * 0.1f + i), sin(a + t * 0.008f) * q, (1.6f + 1.1f * rnd(i, 2)) * go * (q < 2.6f ? 0.6f : 1), a, alpha(i % 3 == 0 ? 0xFF8470D0 : i % 3 == 1 ? 0xFF3C2C80 : 0xFFB4A4E8, 0.7f * end));
        }
        for (int k = 0; k < 3; k++) { float w = frac(t / 36f - k * 0.33f); if (t > k * 12 && w > 0.3f && w < 1) m.wave(0, 0.1f, 0, 0, 1, 0, r * 0.95f, w, 0x806650C0); }
        for (int i = 0, n = m.some(14, 8); i < n; i++) {                                           // the marks of sleep, small to large
            float e = frac(t / 34f + rnd(i, 3)), a = i * 2.39996f, q = 3.6f + (r - 3.6f) * rnd(i, 4), sway = 0.35f * sin(e * 8 + i);
            float x = cos(a) * q - sin(a) * sway, z = sin(a) * q + cos(a) * sway, y = 0.8f + 2.8f * e, h = (0.14f + 0.18f * e) * sin(PI * e) * end * in, ux = -sin(a) * h, uz = cos(a) * h;
            bar(m, x - ux, y + h, z - uz, x + ux, y + h, z + uz, h * 0.24f, 0xFF7A60D8, PALE, 1);
            bar(m, x + ux, y + h, z + uz, x - ux, y - h, z - uz, h * 0.24f, 0xFF7A60D8, PALE, 1);
            bar(m, x - ux, y - h, z - uz, x + ux, y - h, z + uz, h * 0.24f, 0xFF7A60D8, PALE, 1);
        }
        for (int i = 0; i < 9; i++) { float a = i * 2.1f + t * 0.03f, q = 2.2f + 1.6f * rnd(i, 9); m.sprite(SPARK, true, mx + 0.1f * sin(a), my + sin(a) * q, cos(a) * q * 1.3f, 0.2f * in * (0.5f + 0.5f * sin(t * 0.3f + i * 2)), 0, alpha(PALE, end)); }
    }

    // ------------------------------------------------------------------ Petrify
    /** Stone runs out from the speaker in a wave: jagged grey slabs burst up ring after ring, veined with violet, and hold everything in their grip. */
    private void stoneWave(MagicMesh m, float t, float dur, float r) {
        float end = 1 - smooth((t - (dur - 9)) / 9f);
        pool(m, 0, 0, 0, r * ease(t / 16f), 3, 4, 0xB048444E, 0xC0807C88, 0xFFC8C4D0, 0.8f * end);
        for (int i = 0, n = m.some(10, 6); i < n; i++) vein(m, 0, 0.08f, 0, TAU * i / n + 0.3f, 2.2f, r * ease(t / 14f), 0.07f, i + 50, i % 2 == 0 ? 0xFF6A30D0 : 0xFF16141C, end);
        for (int ring = 0; ring < 3; ring++) {
            float q = r * (0.34f + 0.3f * ring), born = 3 + ring * 5;
            int n = m.some(7 + ring * 3, 5 + ring * 2);
            for (int i = 0; i < n; i++) {
                float a = TAU * (i + 0.5f * ring + 0.25f * rnd(i, ring)) / n, x = cos(a) * q, z = sin(a) * q, up = ease((t - born - 2 * rnd(i, ring + 2)) / 4f) * end;
                if (up <= 0.02f) continue;
                float high = (1.5f + 0.5f * ring + 1.1f * rnd(i, ring + 5)) * up, lean = 0.45f, thick = 0.34f + 0.1f * ring;
                FlowSolids.point3(m, x, -0.1f, z, -cos(a) * lean * up, high, -sin(a) * lean * up, thick, thick * 0.9f, 0.45f, 0.8f, 5, a * 3, STONE_D, STONE_L, 1);
                FlowSolids.point3(m, x - sin(a) * 0.45f, -0.1f, z + cos(a) * 0.45f, -sin(a) * 0.5f * up, high * 0.55f, cos(a) * 0.5f * up, thick * 0.6f, thick * 0.55f, 0.45f, 0.8f, 4, a * 5, 0xFF302E38, 0xFF9C98A8, 1);
                for (int k = 0; k <= 3; k++) { float f = k / 3f; m.point(x - cos(a) * (lean * f * up + thick * 1.02f * (1 - f * 0.6f)), high * f * 0.72f + 0.1f, z - sin(a) * (lean * f * up + thick * 1.02f * (1 - f * 0.6f)), 0.045f * (1 - 0.5f * f), alpha(BRIGHT, up)); }
                m.ribbon(RIBBON, false, 1, i * 0.3f);
                float hit = (t - born) / 10f;
                if (hit > 0 && hit < 1) debris(m, x, 0, z, 1.0f, 1.1f, 0.11f, hit, 5, i + ring * 9, STONE_D, STONE_L);
            }
        }
        for (int i = 0, n = m.some(34, 14); i < n; i++) {                                          // broken stone lying on it
            float a = i * 2.39996f + 1, q = 2.2f + (r - 2.4f) * rnd(i, 12), up = ease((t - 2 - q * 1.2f) / 5f) * end, h = (0.1f + 0.2f * rnd(i, 13)) * up;
            cube(m, cos(a) * q, h * 0.5f, sin(a) * q, h, a * 2, 0xFF2E2C34, i % 3 == 0 ? STONE_L : 0xFF86828E, 1);
        }
        float w = (t - 2) / 18f;
        if (w > 0 && w < 1) { m.wave(0, 0.15f, 0, 0, 1, 0, r, w, 0xFFD8D4E0); for (int i = 0, n = m.some(16, 8); i < n; i++) { float a = TAU * i / n, q = r * ease(w); m.sprite(SMOKE, false, cos(a) * q, 0.6f, sin(a) * q, 0.9f + w, a, alpha(0xFF8C8894, 0.7f * (1 - w))); } }
        for (int i = 0, n = m.some(20, 8); i < n; i++) { float a = i * 2.39996f, q = 2 + (r - 2) * rnd(i, 7), e = frac(t / 28f + rnd(i, 8)); cube(m, cos(a) * q, 0.2f + 2.6f * e, sin(a) * q, 0.09f * sin(PI * e), a + t * 0.1f, STONE_D, STONE_L, end * ease(t / 12f)); }
    }

    // ------------------------------------------------------------------ Cower
    /** Terror takes shape: horned shadows with burning eyes rise out of black smoke in a ring and lean in over everyone, trembling. */
    private void dread(MagicMesh m, float t, float dur, float r) {
        float end = 1 - smooth((t - (dur - 10)) / 10f), q = r * 0.66f;
        pool(m, 0, 0, 0, r * ease(t / 12f), t, 11, 0x90060208, 0xC0160830, 0xFF9A1C90, 0.85f * end);
        for (int i = 0, n = m.some(16, 9); i < n; i++) vein(m, 0, 0.08f, 0, TAU * i / n + 0.1f * sin(t * 0.4f + i), 2.4f, r * (0.7f + 0.35f * rnd(i, 3)) * ease((t - 1) / 9f), 0.08f, i + 70, i % 3 == 0 ? 0xFF7A1A6A : INK, end);
        int n = m.some(5, 3);
        for (int i = 0; i < n; i++) {
            float a = TAU * i / n, shake = 0.05f * sin(t * 4.3f + i * 2), up = ease((t - i) / 12f) * end, x = cos(a) * q + shake, z = sin(a) * q + 0.05f * sin(t * 5.1f + i);
            if (up <= 0.02f) continue;
            float size = 0.115f * (0.85f + 0.15f * up), y = -36 * size * (1 - up) + 0.1f + 0.12f * sin(t * 0.3f + i);
            float yaw = (float) Math.atan2(-cos(a), -sin(a));
            PaintFigure.rest();
            PaintFigure.bend(0, 0.16f * smooth((t - 10) / 14f), 0, 0.05f * sin(t * 0.5f + i));
            PaintFigure.bend(1, 0.1f * sin(t * 0.9f + i), 0.12f * sin(t * 0.7f + i * 2), 0);
            DREAD.draw(m, x, y, z, size, yaw, 0, 0.05f, 99, .5f, 0xFFA88CC0);
            float ey = y + 28 * size, ux = -sin(a) * 3 * size, uz = cos(a) * 3 * size, fx = -cos(a) * 4.6f * size, fz = -sin(a) * 4.6f * size;
            for (int s = -1; s <= 1; s += 2) m.sprite(SOFT, true, x + ux * s + fx, ey, z + uz * s + fz, 0.34f * up, 0, alpha(0xFFFF40A0, 0.85f * up));
            for (int k = 0; k < 5; k++) { float b = k * TAU / 5 + t * 0.04f, rr = 0.5f + 0.6f * rnd(k, i); m.sprite(SMOKE, false, x + cos(b) * rr, 0.35f + 0.3f * rnd(k + 2, i), z + sin(b) * rr, 0.8f * up, b + t * 0.05f, alpha(k % 2 == 0 ? INK : 0xFF1A0824, 0.9f)); }
        }
        for (int k = 0; k < 3; k++) { float w = (t - k * 6) / 18f; if (w > 0 && w < 1) FlowSolids.ripple(m, 0, 0.5f + 0.3f * k, 0, 0, 1, 0, r, w, k % 2 == 0 ? 0xFF701878 : INK); }
    }

    // ------------------------------------------------------------------ Banish
    /** Begone: the dark draws in for a blink and bursts out as a wall of black wind with violet spearheads that sweeps everything away from the speaker. */
    private void gale(MagicMesh m, float t, float dur, float r) {
        float end = 1 - smooth((t - (dur - 8)) / 8f), draw = clamp(t / 5f), go = ease((t - 5) / 14f);
        if (t < 6) for (int i = 0, n = m.some(16, 8); i < n; i++) { float a = TAU * i / n, q = mix(r * 0.6f, 1.8f, draw); m.streak(SPARK, true, cos(a) * q, 0.6f, sin(a) * q, cos(a) * 1.8f, 0, sin(a) * 1.8f, 0.18f, alpha(BRIGHT, 0.5f + 0.5f * draw), alpha(VIOLET, 0)); }
        if (go <= 0) return;
        float q = mix(3.0f, r, go), fade = (1 - smooth((t - 18) / 12f)) * end, high = 3.6f * clamp(go * 2.2f) * (1 - 0.35f * go);
        int n = m.some(36, 18);
        for (int k = 0; k <= 4; k++) for (int i = 0; i <= n; i++) {                                // the wall, leaning outwards, its crest torn
            float a = TAU * (i % n) / n, f = k / 4f, lean = q - 1.0f * (1 - f * f), h = high * f * (k >= 3 ? 1 + 0.35f * ((i % n) % 2 == 0 ? 1 : -0.4f) : 1);
            m.node(cos(a) * lean, 0.05f + h, sin(a) * lean, 0.4f, 0.4f, alpha(k == 4 ? PALE : k == 3 ? VIOLET : k == 2 ? DUSK : INK, (k == 0 ? 0.5f : 1) * fade));
        }
        m.net(MOON, false, n + 1);
        for (int i = 0, k = m.some(12, 8); i < k; i++) {
            float a = TAU * (i + 0.5f) / k, c = cos(a), s = sin(a), y = 0.7f + 0.9f * (i % 2), o = q + 0.2f;
            FlowSolids.point3(m, c * o, y, s * o, c * 2.1f * end, 0, s * 2.1f * end, 0.42f * fade, 0.1f, 0.25f, 0.3f, 4, PI / 4, VIOLET, WHITE, fade);
            m.streak(SPARK, true, c * o, y, s * o, -c * 2.6f * (1 - go * 0.5f), 0, -s * 2.6f * (1 - go * 0.5f), 0.2f, alpha(BRIGHT, 0.8f * fade), alpha(VIOLET, 0));
        }
        debris(m, 0, 0.3f, 0, r * 1.25f, 3.4f, 0.36f, (t - 5) / (dur - 5), 30, 4, 0xFF140C24, 0xFF5C4290);
        band(m, 0.04f, q, 0.25f, 0.1f, VIOLET, fade);
        for (int i = 0, k = m.some(12, 8); i < k; i++) vein(m, 0, 0.07f, 0, TAU * i / k, 2.6f, q * 0.95f, 0.08f, i + 90, INK, fade);
    }

    /** A summoned thing is sent back where it came from: a black door opens under its feet, the dark winds down into it and it is gone. */
    private void sendBack(MagicMesh m, float t, float dur, float p) {
        float s = Math.max(0.9f, Math.min(2f, p)), end = 1 - smooth((t - (dur - 6)) / 6f), open = ease(t / 6f) * end;
        pool(m, 0, -0.98f, 0, 1.9f * s * open, t * 2, 8, 0xFF000000, 0xFF1A0A38, BRIGHT, 1);
        for (int k = 0; k < 4; k++) {
            for (int i = 0; i <= 14; i++) { float f = i / 14f, a = k * PI / 2 + f * 3.6f + t * 0.35f, q = 1.8f * s * open * (1 - 0.75f * f); m.point(cos(a) * q, -0.9f + 0.02f * k, sin(a) * q, 0.32f * s * (1 - f), alpha(f < 0.3f ? PALE : VIOLET, open)); }
            m.blade(RIBBON, false, 1, t * 0.1f, 0, 0, 1);
            for (int i = 0; i <= 14; i++) { float f = i / 14f, a = k * PI / 2 - f * 4 + t * 0.4f, q = s * (1.25f - 0.6f * sin(PI * f) * clamp((t - 6) / 10f)) * open; m.point(cos(a) * q, -0.9f + 3.2f * f * (1 - smooth((t - 8) / 14f) * 0.8f), sin(a) * q, 0.24f * s * sin(PI * clamp(0.05f + 0.9f * f)), alpha(k % 2 == 0 ? VIOLET : INK, end)); }
            m.ribbon(RIBBON, false, 2, -t * 0.08f);
        }
        for (int i = 0, n = m.some(16, 8); i < n; i++) {
            float e = clamp((t - 3 - 6 * rnd(i, 1)) / 12f);
            if (e <= 0 || e >= 1) continue;
            float a = i * 2.39996f + e * 5, q = s * (0.9f - 0.8f * e);
            mote(m, cos(a) * q, mix(1.2f * rnd(i, 2), -0.95f, e * e), sin(a) * q, 0.14f * s * (1 - e * 0.6f), a, i % 2 == 0, 1);
        }
        float shut = (t - (dur - 9)) / 9f;
        if (shut > 0 && shut < 1) { m.streak(SOFT, true, 0, -1, 0, 0, 4.5f * s * (1 - shut), 0, 0.5f * s * (1 - shut), alpha(PALE, 1 - shut), alpha(VIOLET, 0)); FlowSolids.ripple(m, 0, -0.9f, 0, 0, 1, 0, 2.6f * s, shut, BRIGHT); }
    }

    // ------------------------------------------------------------------ Reverse
    /** For as long as the word holds, four black mirrors circle the speaker, each with the word turned backwards, and two arrows run against each other round him. */
    private void mirrors(MagicMesh m, float t, float dur, float r) {
        float end = 1 - smooth((t - (dur - 10)) / 10f), in = ease(t / 7f), q = r * (1.7f - 0.9f * in);
        for (int i = 0; i < 4; i++) {
            float a = TAU * i / 4 + t * 0.045f, x = cos(a) * q, z = sin(a) * q, ux = -sin(a), uz = cos(a), y = 0.92f + 0.07f * sin(t * 0.12f + i * 2), w = 0.42f * in * end, h = 0.6f * in * end;
            if (w < 0.03f) continue;
            for (int k = 0; k <= 1; k++) for (int j = 0; j <= 1; j++) m.node(x + ux * w * (j * 2 - 1), y + h * (k * 2 - 1), z + uz * w * (j * 2 - 1), 0.4f, 0.4f, alpha(k == 1 ? 0xFF6A48C0 : DEEP, 0.38f));
            m.net(SOFT, false, 2);
            float gl = frac(t / 22f + i * 0.25f) * 2.6f - 1.3f;                                    // a glint that slides over the glass
            float g0 = clamp(gl - 0.3f) * 2 - 1, g1 = clamp(gl + 0.3f) * 2 - 1;
            if (g1 > g0 + 0.05f) m.streak(SOFT, false, x + ux * w * g0, y - h * 0.9f, z + uz * w * g0, ux * w * (g1 - g0), h * 1.8f, uz * w * (g1 - g0), 0.07f, alpha(PALE, 0.5f), alpha(WHITE, 0.5f));
            for (int s = -1; s <= 1; s += 2) {
                bar(m, x + ux * s * w, y - h, z + uz * s * w, x + ux * s * w, y + h, z + uz * s * w, 0.042f, VIOLET, PALE, end);
                bar(m, x - ux * w, y + s * h, z - uz * w, x + ux * w, y + s * h, z + uz * w, 0.042f, VIOLET, PALE, end);
                cube(m, x + ux * s * w, y + h + 0.06f, z + uz * s * w, 0.075f * end, a, INK, BRIGHT, end);
                cube(m, x + ux * s * w, y - h - 0.06f, z + uz * s * w, 0.075f * end, a, INK, BRIGHT, end);
            }
            glyph(m, 9 + i * 4, x, y, z, ux, uz, 0.065f * in, 0, -1, 0xFFB896FF, WHITE, 0xFF3A1478, VIOLET, 0.9f * end);
        }
        for (int s = 0; s < 2; s++) {                                                              // the arrows that send it back
            float dir = s == 0 ? 1 : -1, a0 = t * 0.11f * dir + s * PI, rr = q * (s == 0 ? 1.2f : 1.34f), y = s == 0 ? 0.2f : 0.42f;
            for (int i = 0; i <= 14; i++) { float a = a0 - dir * 2.2f * (1 - i / 14f); m.point(cos(a) * rr, y, sin(a) * rr, 0.04f + 0.14f * i / 14f, alpha(i > 10 ? BRIGHT : VIOLET, end * in)); }
            m.blade(RIBBON, false, 1, 0.25f, 0, 1, 0);
            FlowSolids.point3(m, cos(a0) * rr, y, sin(a0) * rr, -sin(a0) * dir * 0.8f, 0, cos(a0) * dir * 0.8f, 0.36f * end, 0.36f * end, 0.03f, 0.25f, 4, 0, VIOLET, PALE, in);
        }
        band(m, 0.04f, q * 1.05f, 0.08f, 0.05f, VIOLET, end * in);
        float w = t / 14f;
        if (w < 1) { m.wave(0, 0.2f, 0, 0, 1, 0, r * 1.6f, w, BRIGHT); m.halo(0, 0.2f, 0, 0.5f, r * (1 - w), alpha(PALE, 1 - w)); }
        for (int k = 0; k < 2; k++) { float e = frac(t / 30f + k * 0.5f); FlowSolids.ripple(m, 0, 0.1f, 0, 0, 1, 0, r * 1.4f, e, DUSK); }
    }

    // ------------------------------------------------------------------ Drain
    /** From a foe to the speaker: his magicules are dragged out of him in two twined ropes of black mana, blocks of it riding along. */
    private void siphon(MagicMesh m, float t, float dur, float len) {
        float stop = Math.max(0.6f, len - 1.5f), head = ease(t / 8f), tail = smooth((t - (dur - 10)) / 10f), end = 1 - smooth((t - (dur - 4)) / 4f);
        for (int s = 0; s < 2; s++) {
            int n = 20;
            for (int i = 0; i < n; i++) {
                float f = mix(tail, head, i / (n - 1f)), a = f * len * 1.1f - t * 0.45f + s * PI, wob = 0.55f * sin(PI * clamp(f * 0.94f + 0.03f));
                X[i] = stop * f; Y[i] = sin(a) * wob + 0.55f * sin(PI * f); Z[i] = cos(a) * wob;
                W[i] = (0.1f + 0.17f * (1 - f) + 0.06f * sin(f * 26 - t * 0.9f)) * end * (i == 0 || i == n - 1 ? 0.25f : 1);
            }
            FlowSolids.rimmed(m, n, 6, s == 0 ? INK : 0xFF2A1254, s == 0 ? VIOLET : BRIGHT, 1);
        }
        for (int i = 0, n = m.some(12, 6); i < n; i++) {
            float f = frac(t / 14f + i / (float) n);
            if (f < tail || f > head) continue;
            mote(m, stop * f, 0.55f * sin(PI * f) + 0.45f * sin(i * 3 + t * 0.4f) * sin(PI * f), 0.45f * cos(i * 5 + t * 0.4f) * sin(PI * f), 0.23f * (1 - 0.5f * f), t * 0.3f + i, i % 2 == 0, end);
        }
        float hit = t / 12f;                                                                       // the spirit is struck where it is taken
        if (hit < 1) {
            m.sprite(CRACK, true, 0, 0, 0, 1.7f * ease(t / 3f), 0.4f, alpha(PALE, 1 - hit));
            m.halo(0, 0, 0, 0.6f, 1.8f * (1 - hit), alpha(VIOLET, 1));
            for (int i = 0; i < 8; i++) { float a = TAU * i / 8, d = 0.5f + 1.1f * ease(hit); FlowSolids.point3(m, 0, sin(a) * d, cos(a) * d, 0, sin(a) * 0.8f * (1 - hit), cos(a) * 0.8f * (1 - hit), 0.15f * (1 - hit), 0.08f, 0.3f, 0.4f, 4, a, VIOLET, WHITE, 1); }
        }
    }

    /** Round the speaker: the ground turns into a slow maelstrom that runs inwards, and what was taken rises into him. */
    private void vortex(MagicMesh m, float t, float dur, float r) {
        float end = 1 - smooth((t - (dur - 8)) / 8f), in = ease(t / 8f), R = r * in;
        pool(m, 0, 0, 0, R * 0.9f, -t * 3, 6, 0x80000000, 0xC0160830, 0xFF6A30D0, 0.8f * end);
        for (int k = 0, n = m.some(6, 4); k < n; k++) {
            for (int i = 0; i <= 18; i++) { float f = i / 18f, a = TAU * k / n + f * 3.4f - t * 0.22f, q = 0.7f + (R - 0.7f) * (1 - f); m.point(cos(a) * q, 0.1f, sin(a) * q, 0.34f * sin(PI * clamp(f * 0.9f + 0.05f)), alpha(f > 0.75f ? VIOLET : f > 0.35f ? 0xFF4A1E9A : DUSK, end)); }
            m.blade(FLAME, false, 1.5f, -t * 0.12f, 0, 0, 1);
        }
        for (int i = 0, n = m.some(26, 12); i < n; i++) {
            float e = frac(t / 16f + rnd(i, 2)), a = i * 2.39996f + e * 3, q = mix(R, 0.85f, e * e);
            mote(m, cos(a) * q, 0.15f + 0.9f * e * e, sin(a) * q, 0.12f * sin(PI * e), a, i % 2 == 0, end * in);
        }
        for (int k = 0; k < 3; k++) { float w = frac(t / 15f + k / 3f); band(m, 0.08f, mix(R, 0.9f, w), 0.08f, 0.05f, BRIGHT, end * in * w); }
        for (int i = 0, n = m.some(8, 5); i < n; i++) { float a = TAU * i / n + t * 0.15f, e = frac(t / 18f + i * 0.13f); m.streak(SPARK, true, cos(a) * 1.2f, 0.1f + 1.4f * e, sin(a) * 1.2f, 0, 0.55f, 0, 0.08f, alpha(PALE, 0), alpha(PALE, sin(PI * e) * end * in)); }
    }
}
